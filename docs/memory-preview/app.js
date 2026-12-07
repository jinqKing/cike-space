const s={view:"all",mode:"campus",gallery:true,filter:"全部",selected:null,group:null,photo:true,moving:false,sheet:null,transition:false,location:null,returnGallery:true};
const root=document.querySelector("#preview");
let timer=null;
function items(){let list=s.group?memories.filter(m=>m.point===s.group):memories.slice();if(s.filter==="附近")list=list.filter(m=>m.point===s.location);if(s.filter==="时间")list.sort((a,b)=>b.date.localeCompare(a.date));if(s.filter==="地点")list.sort((a,b)=>(a.point||"z").localeCompare(b.point||"z"));return list}
function render(){
 document.querySelector("#views").innerHTML=[["all","完整流程"],["gallery","图库"],["markers","地图标记"],["bar","沉浸 Bar"]].map(([id,t])=>'<button data-a="view" data-id="'+id+'" class="'+(id===s.view?"active":"")+'">'+t+'</button>').join("");
 const m=memories.find(x=>x.id===s.selected);
 if(s.view==="gallery"){root.innerHTML='<div class="scene isolated">'+gallery(items(),s)+'</div>';return}
 if(s.view==="bar"){root.innerHTML='<div class="scene isolated">'+bar({...s,mode:"immersive"})+'<p>六项控件保留，按阶段启用。点击后回到完整流程体验。</p></div>';return}
 const mode=s.view==="markers"?"campus":s.mode;
 root.innerHTML='<div class="scene '+(s.transition?"transition":"")+'">'+landscape(mode,m)+(mode==="campus"?(s.gallery||s.view==="markers"?markers(s):""):'<div class="worldNote">'+(m?.point?"真实尺度校园示意":"通用照片空间示意")+'</div>'+photo(m,s))+(s.gallery?gallery(items(),s):"")+(s.sheet?'<section class="sheet panel"><b>'+s.sheet+'</b><p>当前是交互示意；原生能力由对应阶段实现。</p>'+(s.sheet==="照片"?'<button data-a="photo">'+(s.photo?"隐藏原片":"显示原片")+'</button>':'')+' <button data-a="closeSheet">关闭</button></section>':"")+(s.moving&&mode==="immersive"?'<button class="moving" data-a="move">确认移动至此处</button>':"")+bar({...s,mode})+(s.transition?'<div class="notice panel">空间过渡中… <button data-a="cancel">取消</button></div>':"")+'</div>';
}
function travel(target){
 if(s.transition)return;
 const m=memories.find(x=>x.id===target);if(!m)return;
 const same=s.mode==="immersive"&&m.point!==null&&s.location===m.point;
 if(s.mode==="campus")s.returnGallery=s.gallery;
 s.view="all";s.sheet=null;s.group=null;
 if(same){s.selected=m.id;s.gallery=false;render();return}
 s.transition=true;render();timer=setTimeout(()=>{s.mode="immersive";s.selected=m.id;s.location=m.point;s.gallery=false;s.filter="全部";s.transition=false;render()},900);
}
function back(){if(s.transition)return;s.transition=true;render();timer=setTimeout(()=>{s.mode="campus";s.gallery=s.returnGallery;s.filter="全部";s.group=null;s.transition=false;s.moving=false;s.sheet=null;render()},900)}
document.addEventListener("click",e=>{const b=e.target.closest("button[data-a]");if(!b)return;const a=b.dataset.a,id=b.dataset.id;if(s.transition&&a!=="cancel")return;
 switch(a){case"view":s.view=id;break;case"gallery":if(s.view==="gallery"){s.view="all";s.gallery=false}else{s.gallery=!s.gallery}s.group=null;break;case"filter":s.filter=id;s.group=null;break;case"group":s.gallery=true;s.filter="全部";s.group=id;break;case"enter":travel(id);return;case"bar":
 if(s.view==="bar"){s.view="all";s.mode="immersive";s.selected=s.selected||"lake";s.location=memories.find(m=>m.id===s.selected)?.point||null;s.gallery=false}
 if(id==="沙盘"){back();return}if(id==="图库"||id==="回忆"){s.gallery=!s.gallery;s.group=null;s.filter="全部"}else if(id==="漫游"){s.moving=!s.moving}else if(id==="定位"){if(s.selected&&memories.find(m=>m.id===s.selected)?.point){travel(s.selected);return}else s.sheet="该照片未定位"}else{s.sheet=id}break;
 case"photo":s.photo=!s.photo;break;case"move":s.moving=false;s.sheet="已移动（示意）";s.location="walk";break;case"import":s.sheet="导入照片（系统选择器待接入）";break;case"closeSheet":s.sheet=null;break;case"cancel":clearTimeout(timer);s.transition=false;break;
 }render()});
render();
