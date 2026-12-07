"""Generate a wholly fictional, deterministic offline demo. No business-data input."""
import json
from pathlib import Path
from collections import Counter
ROOT=Path(__file__).resolve().parents[1]
COURSES=[
("第一教学楼","数学", "数学分析|高等代数|解析几何|概率论|数理统计|离散数学|常微分方程|数值分析|复变函数|实变函数"),
("第二教学楼（李兆基楼）","通识", "逻辑与思辨|科学史|艺术鉴赏|世界文明|城市文化|学术写作|公共表达|社会调查|批判性阅读|设计思维"),
("第三教学楼（刘卿楼）","计算机", "程序设计|数据结构|算法导论|计算机网络|操作系统|数据库原理|软件工程|机器学习|计算机视觉|人机交互"),
("第四教学楼","工程", "工程数学|电路分析|数字电路|模拟电路|信号处理|自动控制|嵌入式系统|测量技术|工程设计|系统建模"),
("理科教学楼（黄廷方楼）","物理", "力学|热学|电磁学|光学|量子力学|统计物理|固体物理|原子物理|计算物理|现代光学"),
("化学北楼","化学", "无机化学|有机化学|分析化学|物理化学|高分子化学|材料化学|仪器分析|化学实验|分子结构|化学信息学"),
("生命科学学院大楼","生命", "细胞生物学|遗传学|生物化学|分子生物学|生态学|发育生物学|微生物学|生物信息学|神经科学|进化生物学"),
("地学楼","地学", "地球科学导论|地质学|地球化学|地球物理|矿物学|遥感原理|地理信息系统|气候科学|自然地理|地球系统"),
("经济学院","经济", "微观经济学|宏观经济学|计量经济学|国际经济学|金融学|公共经济学|劳动经济学|发展经济学|行为经济学|产业经济学"),
("光华管理学院2号楼","管理", "管理学|市场营销|组织行为|财务管理|会计基础|运营管理|战略管理|创业管理|商务分析|项目管理"),
("国际关系学院","国际", "国际关系导论|外交史|国际政治经济|比较政治|全球治理|国际组织|区域研究|安全研究|国际谈判|国际发展"),
("法学院（凯原楼）","法律", "法理学|宪法学|民法学|刑法学|行政法学|国际法|商法|知识产权|法律写作|证据法"),
("文史楼","人文", "中国古代史|世界近代史|史学方法|文学理论|现代文学|古典文献|文化史|比较文学|叙事研究|思想史"),
("教育学院","教育", "教育学原理|教育心理学|课程设计|教育评价|学习科学|教育技术|教育社会学|教育政策|教学方法|教育研究"),
("环境科学与工程学院","环境", "环境科学导论|环境化学|环境工程|环境监测|大气污染控制|水处理原理|固废处理|环境政策|可持续发展|能源与环境")]
EVENTS=[
("百周年纪念讲堂","艺术", "校园室内乐|学生戏剧展演|合唱交流|电影赏析|民乐分享"),
("图书馆","阅读", "经典共读|文献检索工作坊|新书交流|研究笔记|数字资源体验"),
("英杰交流中心","交流", "跨学科论坛|研究生圆桌|青年创新分享|校友职业交流|学术海报展示"),
("新太阳学生中心","社团", "社团开放日|摄影交流|志愿服务说明|校园创意集市|桌游交流"),
("理科教学楼（黄廷方楼）","科学", "光学实验分享|物理学讨论|科学可视化|量子技术导读|科研方法交流"),
("生命科学学院大楼","生命", "生命科学讲座|生物影像展示|生态科普|细胞研究分享|实验设计讨论"),
("经济学院","经济", "经济热点圆桌|金融入门分享|产业研究交流|公共政策午餐会|数据分析工作坊"),
("邱德拔体育馆","体育", "校园羽毛球交流|体能训练|篮球友谊赛|运动健康讲座|趣味运动会"),
("赛克勒考古与艺术博物馆","博物", "馆藏导览|考古知识分享|艺术观察|文化遗产讨论|博物馆教育体验"),
("微纳电子大厦","技术", "芯片技术分享|电子设计交流|智能硬件体验|微纳制造导读|工程创新讨论"),
("教育学院","教育", "学习方法工作坊|教学设计分享|教育技术交流|阅读与成长|青年教育论坛"),
("国际关系学院","国际", "国际文化交流|模拟谈判体验|全球议题讨论|跨文化沟通|区域文化分享")]
SLOTS=[(480,590),(600,710),(650,760),(780,890),(900,1010),(1140,1250)]
items=[]
for g,(building,subject,names) in enumerate(COURSES):
 for i,title in enumerate(names.split("|")):
  day=(i+g)%5
  # One concurrent course per building on demo Monday; other slots dispersed.
  slot=1 if day==0 and i<5 else (i+g*2)%len(SLOTS)
  a,b=SLOTS[slot]
  items.append(dict(id=f"C{g*10+i+1:03d}",building=building,title=title,activity=False,day=day,start=a,end=b,room=f"演示教室 {i+1:02d}"))
for g,(building,subject,names) in enumerate(EVENTS):
 for i,title in enumerate(names.split("|")):
  day=(i+g)%7
  a,b=SLOTS[(i+g)%len(SLOTS)]
  if day==0 and g in (0,4,6,7):a,b=620,740
  items.append(dict(id=f"A{g*5+i+1:03d}",building=building,title=title,activity=True,day=day,start=a,end=b,room="演示场地"))
valid=Counter(x['name'] for x in json.loads((ROOT/'app/src/main/assets/campus/yanyuan-flat-buildings.json').read_text(encoding='utf8'))['buildings'])
assert all(valid[r['building']]==1 for r in items)
assert len({r['id'] for r in items})==210
assert len({r['title'] for r in items if not r['activity']})==150
assert sum(r['activity'] for r in items)==60
assert all(0<=r['day']<=6 and 0<=r['start']<r['end']<=1440 for r in items)
active=[r for r in items if r['day']==0 and r['start']<=650<r['end']]
assert any(r['activity'] for r in active) and any(not r['activity'] for r in active)
assert any({r['activity'] for r in active if r['building']==b}=={False,True} for b in {r['building'] for r in active})
output=ROOT/'app/src/debug/assets/campus/demo-schedule.json';output.parent.mkdir(parents=True,exist_ok=True)
output.write_text(json.dumps(dict(schema=1,synthetic=True,courseCount=150,activityCount=60,defaultDay=0,defaultMinute=650,items=items),ensure_ascii=False,indent=2),encoding='utf8')
print('Demo records:',len(items),'buildings:',len({r['building'] for r in items}),'default active:',len(active),'buildings:',len({r['building'] for r in active}),'bytes:',output.stat().st_size)
