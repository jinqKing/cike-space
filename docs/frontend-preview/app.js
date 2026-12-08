const views=[["all","总览"],["marker","气泡"],["detail","详情"],["timeline","时间轴"],["bar","Bar"]];
const state={view:"all",selected:"science",tab:"课程",minute:mockNow,live:true,mode:"2D",tool:null,has3d:false,memory:false,layerOpen:false,showCourses:true,showActivities:true,searchOpen:false,query:""};
const root=document.querySelector("#preview");
function render(){
 document.querySelector("#views").innerHTML=views.map(([id,label])=>'<button class="'+(id===state.view?'active':'')+'" data-action="view" data-id="'+id+'">'+label+'</button>').join("");
 const bs=buildings.map(b=>countsAt(b,state.minute)).map(b=>({...b,courseCount:state.showCourses?b.courseCount:0,activityCount:state.showActivities?b.activityCount:0})).filter(b=>b.courseCount>0||b.activityCount>0);
 const tool=state.tool?'<div class="panel sheet"><button data-action="dismiss">关闭</button>'+state.tool+' · 仅演示入口，未接入真实数据</div>':"";
 const layers=state.layerOpen?layerPanel(state.showCourses,state.showActivities):"";
 const search=state.searchOpen?searchPanel(state.query):"";
 if(state.view==="all"){root.className="stage";root.innerHTML=mapPanel(state.mode,bs,state.selected,state.tab)+timeline(state.minute,state.live)+bar(state.memory)+layers+search+tool;return}
 root.className="demo";
 if(state.view==="marker"){root.innerHTML='<div class="samples">'+buildings.map(b=>bubble(b,b.id===state.selected)).join("")+'</div><div class="hint">中性、课程红、仅活动棕、混合红；点击查看</div>'+(state.selected?detail(buildings.find(b=>b.id===state.selected),state.tab):"")}
 if(state.view==="detail"){root.innerHTML=state.selected?detail(buildings.find(b=>b.id===state.selected),state.tab):'<button data-action="select" data-id="science">选择建筑</button>'}
 if(state.view==="timeline"){root.innerHTML=timeline(state.minute,state.live)+'<div class="hint">滑动时间轴；此时返回示例当前时间，此课跳到示例课节</div>'}
 if(state.view==="bar"){root.innerHTML=bar(state.memory)+layers+search+tool+'<div class="hint">图标来自此课正式品牌资源</div>'}
}
document.addEventListener("click",e=>{const b=e.target.closest("button[data-action]");if(!b||b.disabled)return;const a=b.dataset.action,id=b.dataset.id;
 switch(a){case"view":state.view=id;break;case"select":state.selected=id;state.tab="课程";break;case"close":state.selected=null;break;case"tab":state.tab=id;break;case"now":state.minute=mockNow;state.live=true;break;case"course":state.minute=mockCourse;state.live=false;break;case"mode":state.mode=id;break;case"memory":state.memory=!state.memory;state.tool=state.memory?"回忆图库":null;break;case"layers":state.layerOpen=!state.layerOpen;state.searchOpen=false;break;case"search":state.searchOpen=true;state.layerOpen=false;state.tool=null;state.memory=false;state.query="";break;case"dismiss-search":state.searchOpen=false;break;case"search-select":state.selected=id;state.tab="课程";state.searchOpen=false;break;case"dismiss-layers":state.layerOpen=false;break;case"reset":state.selected=null;state.mode="2D";state.layerOpen=false;break;case"tool":state.tool=id;break;case"dismiss":if(state.tool==="回忆图库")state.memory=false;state.tool=null;break;case"enter":state.tool="进入建筑";state.view="all";break;case"availability":state.has3d=!state.has3d;if(!state.has3d)state.mode="2D";break;}render()});
root.addEventListener("input",e=>{if(e.target.dataset.action==="building-query"){state.query=e.target.value;document.querySelector("#building-results").innerHTML=searchRows(buildings.filter(b=>b.name.includes(state.query.trim())));return}if(e.target.dataset.action!=="time")return;state.minute=Number(e.target.value);state.live=false;const old=e.target;const axis=old.closest(".axis");axis.querySelector(".indicator b").textContent=timeText(state.minute);axis.querySelector(".ticklabels").innerHTML=axisTicks(state.minute);axis.querySelector(".lessons").innerHTML=axisLessons(state.minute);});
root.addEventListener("change",e=>{
 if(e.target.dataset.action==="time"){render();return}
 if(e.target.dataset.action==="layer-courses"){state.showCourses=e.target.checked;render();return}
 if(e.target.dataset.action==="layer-activities"){state.showActivities=e.target.checked;render()}
});
render();
