// Shared preview fixtures. All values are mock; no external requests.
const buildings=[
 {id:"science",name:"理科教学楼",x:32,y:61,courseCount:2,activityCount:1,description:"教学 · 5 层",courses:["抽象代数 · 理教309","等离子体物理实验基础 · 理教111"],activities:["校园学术交流"]},
 {id:"second",name:"第二教学楼",x:67,y:72,courseCount:1,activityCount:0,description:"教学楼",courses:["高等数学 C（一）"],activities:[]},
 {id:"hall",name:"百年讲堂",x:62,y:43,courseCount:0,activityCount:2,description:"文化场馆",courses:[],activities:["校园讲座","校园展览"]},
 {id:"chem",name:"老化学楼",x:80,y:24,courseCount:0,activityCount:0,description:"教学楼",courses:[],activities:[]}
];
const mockNow=15*60+41, mockCourse=15*60+10;
function countsAt(b,minute){return {...b,courseCount:minute>=900&&minute<960?b.courseCount:0,activityCount:minute>=900&&minute<990?b.activityCount:0}}
function timeText(m){return String(Math.floor(m/60)).padStart(2,"0")+":"+String(m%60).padStart(2,"0")}
// A 150-minute window moves under a stationary center indicator.
function axisPosition(m,center){return 50+(m-center)*100/150}
function axisTicks(center){
 const start=Math.max(0,Math.ceil((center-75)/30)*30);
 const ticks=[];
 for(let m=start;m<=Math.min(1439,center+75);m+=30){
  ticks.push('<span class="ticklabel" style="left:'+axisPosition(m,center)+'%">'+timeText(m)+'</span>');
 }
 return ticks.join("");
}
function axisLessons(center){
 const lessons=[[910,960,"第7节"],[970,1020,"第8节"]];
 return lessons.filter(([a,b])=>b>=center-75&&a<=center+75).map(([a,b,label])=>{
  const mid=(Math.max(a,center-75)+Math.min(b,center+75))/2;
  return '<div class="lesson" style="left:'+axisPosition(mid,center)+'%">'+label+' '+timeText(a)+'–'+timeText(b)+'</div>';
 }).join("");
}
