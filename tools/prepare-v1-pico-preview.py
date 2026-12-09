"""Offline single-LOD PICO runtime GLB from the verified V1 source (no Meshopt).
Preserves source positions, per-instance colors, and tabletop projection. Uses float32 RGBA
vertex colors because the PICO 6.3 Assimp loader does not dequantize normalized U8 COLOR_0.
Does not overwrite V1 or the earlier preview artifact.
"""
import json, struct, pathlib, mmap, collections, hashlib, math, sys
import numpy as np
source=pathlib.Path(sys.argv[1]); out=pathlib.Path(sys.argv[2]); frame=json.loads(pathlib.Path(sys.argv[3]).read_text(encoding='utf-8'))
fp=source.open('rb'); raw=mmap.mmap(fp.fileno(),0,access=mmap.ACCESS_READ)
magic,version,total=struct.unpack_from('<4sII',raw,0); assert magic==b'glTF' and version==2 and total==len(raw)
n,t=struct.unpack_from('<II',raw,12); g=json.loads(raw[20:20+n]); binstart=28+n
assert 'EXT_meshopt_compression' not in g.get('extensionsRequired',[])
assert not any('children' in node and any(k in node for k in ('translation','rotation','scale','matrix')) for node in g['nodes'])
types={5120:'i1',5121:'u1',5122:'<i2',5123:'<u2',5125:'<u4',5126:'<f4'}; dims={'SCALAR':1,'VEC2':2,'VEC3':3,'VEC4':4}
def read(i, normalize=True):
 a=g['accessors'][i]; v=g['bufferViews'][a['bufferView']]; dt=np.dtype(types[a['componentType']]); k=dims[a['type']]
 x=np.ndarray((a['count'],k),dtype=dt,buffer=raw,offset=binstart+v.get('byteOffset',0)+a.get('byteOffset',0),strides=(v.get('byteStride',k*dt.itemsize),dt.itemsize))
 if normalize and a.get('normalized'):
  x=x.astype(np.float32)/np.iinfo(dt).max
  if dt.kind=='i':x=np.maximum(x,-1)
 return x
nodes=[x for x in g['nodes'] if 'mesh' in x]
levels={}
for x in nodes:
 e=x.get('extras',{}); k=(e.get('tile'),e.get('category')); levels[k]=min(levels.get(k,9),e.get('lod',2))
chosen=[x for x in nodes if x.get('extras',{}).get('lod',2)==levels[(x.get('extras',{}).get('tile'),x.get('extras',{}).get('category'))] or x.get('extras',{}).get('modelVersion')=='pass12']
west,south,east,north=frame['arrivalBounds']; sy=frame['usefulDepth']/(north-south)/111034.47884251377
sx=frame['usefulDepth']/(north-south)*math.cos(math.radians((south+north)/2))/85403.82148988487
tx=(116.304-(west+east)/2)*math.cos(math.radians((south+north)/2))*frame['usefulDepth']/(north-south)
tz=((south+north)/2-39.992)*frame['usefulDepth']/(north-south)
scale=np.array([sx,sy,sy],np.float32); offset=np.array([tx,0,tz],np.float32)
scene={'asset':{'version':'2.0','generator':'CIKE Space V1 far LOD preview'},'scene':0,'scenes':[{'nodes':[0]}],'nodes':[{'name':'Yanyuan V1 preview','children':[]}],'buffers':[],'bufferViews':[],'accessors':[],'meshes':[],'materials':[]}
chunks=[]; cursor=0
def accessor(a, typ, component, target, bounds=False,normalized=False):
 global cursor
 a=np.ascontiguousarray(a); b=a.tobytes(); idx=len(scene['bufferViews']); scene['bufferViews'].append({'buffer':0,'byteOffset':cursor,'byteLength':len(b),'target':target}); chunks.append(b); pad=(-len(b))%4
 if pad:chunks.append(b'\0'*pad)
 cursor+=len(b)+pad
 ac={'bufferView':idx,'componentType':component,'count':len(a),'type':typ}
 if bounds:ac.update(min=a.min(axis=0).reshape(-1).tolist(),max=a.max(axis=0).reshape(-1).tolist())
 if normalized:ac['normalized']=True
 scene['accessors'].append(ac);return len(scene['accessors'])-1
# Merge per material into bounded batches. Vertex colors preserve instance tint.
batches={}; counts=collections.Counter(); matmap={}
def emit(key):
 b=batches.pop(key,None)
 if not b:return
 ps,ns,cs,is_,nv=b
 p=np.concatenate(ps).astype('<f4'); n=np.concatenate(ns).astype('<f4'); c=np.concatenate(cs).astype('<f4'); ind=np.concatenate(is_).astype('<u4')
 mi=key
 if mi not in matmap:
  m=dict(g['materials'][mi]);m.pop('extensions',None)
  matmap[mi]=len(scene['materials']); scene['materials'].append(m)
 attrs={'POSITION':accessor(p,'VEC3',5126,34962,True),'NORMAL':accessor(n,'VEC3',5126,34962),'COLOR_0':accessor(c,'VEC4',5126,34962)}
 mesh=len(scene['meshes']); scene['meshes'].append({'primitives':[{'attributes':attrs,'indices':accessor(ind,'SCALAR',5125,34963),'material':matmap[mi],'mode':4}]})
 scene['nodes'][0]['children'].append(len(scene['nodes']));scene['nodes'].append({'mesh':mesh,'name':f'Material {mi} batch {mesh}'})
 counts['vertices']+=len(p);counts['triangles']+=len(ind)//3
def rotate(q,v):
 u=q[:3]; s=q[3]; return v+2*np.cross(u,np.cross(u,v)+s*v)
def add(mi,p,n,c,idx):
 b=batches.get(mi)
 if b and b[4]+len(p)>180000:emit(mi);b=None
 if b is None:b=[[],[],[],[],0];batches[mi]=b
 b[0].append(p);b[1].append(n);b[2].append(c);b[3].append(idx+b[4]);b[4]+=len(p)
def simplify(p,n,c,idx,budget):
 if len(idx)//3<=budget:return p,n,c,idx
 extent=np.maximum(p.max(axis=0)-p.min(axis=0),1e-8)
 unit=(p-p.min(axis=0))/extent
 best=None
 for grid in (16,12,8,6,4,3,2,1):
  cell=np.minimum((unit*grid).astype(np.int32),grid)
  _,inv=np.unique(cell,axis=0,return_inverse=True);inv=inv.reshape(-1); k=int(inv.max())+1
  if k<3:continue
  tri=inv[idx].reshape(-1,3);tri=tri[(tri[:,0]!=tri[:,1])&(tri[:,1]!=tri[:,2])&(tri[:,0]!=tri[:,2])]
  if not len(tri):continue
  _,keep=np.unique(np.sort(tri,axis=1),axis=0,return_index=True);tri=tri[np.sort(keep)]
  best=(inv,k,tri)
  if len(tri)<=budget:break
 if best is None:return p,n,c,idx
 inv,k,tri=best
 count=np.bincount(inv,minlength=k).astype(np.float32)
 def avg(v):return np.stack([np.bincount(inv,weights=v[:,i],minlength=k)/count for i in range(v.shape[1])],axis=1).astype(np.float32)
 pp,nn,cc=avg(p),avg(n),avg(c)
 nn/=np.maximum(np.linalg.norm(nn,axis=1,keepdims=True),1e-8)
 return pp,nn,cc,tri.reshape(-1).astype(np.uint32)
for node in chosen:
 inst=node.get('extensions',{}).get('EXT_mesh_gpu_instancing',{}).get('attributes')
 if inst:
  trans=read(inst['TRANSLATION']);rot=read(inst['ROTATION']);sc=read(inst['SCALE']);colors=read(inst['_COLOR_0']) if '_COLOR_0' in inst else np.ones((len(trans),3))
 else:
  trans=np.array([node.get('translation',[0,0,0])],np.float32);rot=np.array([node.get('rotation',[0,0,0,1])],np.float32);sc=np.array([node.get('scale',[1,1,1])],np.float32);colors=np.ones((1,3))
 counts['instances']+=len(trans)
 for pr in g['meshes'][node['mesh']]['primitives']:
  a=pr['attributes']; p=read(a['POSITION']).astype(np.float32); n=read(a['NORMAL']).astype(np.float32) if 'NORMAL' in a else np.tile([0,1,0],(len(p),1)).astype(np.float32)
  idx=read(pr['indices'],False).reshape(-1).astype(np.uint32) if 'indices' in pr else np.arange(len(p),dtype=np.uint32)
  assert pr.get('mode',4)==4 and len(idx)%3==0
  vcolor=read(a['COLOR_0'])[:,:3] if 'COLOR_0' in a else np.ones((len(p),3),np.float32)
  cat=node.get('extras',{}).get('category')
  budget=24 if cat=='vegetation' else 40 if cat in ('building','other','landscape') else 60
  if len(trans)==1:budget=160 if cat=='building' else 350
  if cat=='terrain':budget=2000
  if node.get('extras',{}).get('modelVersion')=='pass12':budget=2000
  p,n,vcolor,idx=simplify(p,n,vcolor,idx,budget)
  decode=np.array(pr.get('extras',{}).get('positionDecode',{}).get('size',[1,1,1]),np.float32)
  for i in range(len(trans)):
   pp=(rotate(rot[i],p*sc[i])+trans[i])*scale+offset
   normal_scale=np.maximum(np.abs(sc[i]/decode),1e-8)
   nn=rotate(rot[i],n/normal_scale); nn/=np.maximum(np.linalg.norm(nn,axis=1,keepdims=True),1e-8)
   rgb=np.clip(vcolor*colors[i,:3],0,1).astype(np.float32)
   cc=np.concatenate((rgb,np.ones((len(rgb),1),np.float32)),axis=1)
   add(pr.get('material',0),pp.astype(np.float32),nn.astype(np.float32),cc,idx)
for key in list(batches):emit(key)
scene['buffers']=[{'byteLength':cursor}]
jb=json.dumps(scene,separators=(',',':')).encode();jb+=b' '*((-len(jb))%4)
out.parent.mkdir(parents=True,exist_ok=True)
with out.open('wb') as f:
 f.write(struct.pack('<4sII',b'glTF',2,12+8+len(jb)+8+cursor));f.write(struct.pack('<II',len(jb),0x4e4f534a));f.write(jb);f.write(struct.pack('<II',cursor,0x004e4942))
 for b in chunks:f.write(b)
report={'source':str(source),'sourceSha256':hashlib.file_digest(source.open('rb'),'sha256').hexdigest(),'output':str(out),'bytes':out.stat().st_size,'chosenNodes':len(chosen),'drawBatches':len(scene['meshes']),'scale':scale.tolist(),'offset':offset.tolist(),**counts,'note':'single far LOD per category/tile with full fallback and pass12; test derivative; no required extensions'}
print(json.dumps(report,ensure_ascii=False));out.with_suffix('.json').write_text(json.dumps(report,indent=2),encoding='utf-8')
