// UI-only components: data in, events out through data-action.
function bubble(b,selected=false){
 const c=b.courseCount,a=b.activityCount,cls=c>0?"course":a>0?"activity":"";
 const title=[b.name,...(c>0?[c]:[]),...(a>0?[a]:[])].join(" · ");
 return '<button class="bubble '+cls+(selected?' selected':'')+'" style="left:'+b.x+'%;top:'+b.y+'%" data-action="select" data-id="'+b.id+'" aria-label="'+b.name+'，'+c+'门课程，'+a+'个活动">'+title+'</button>';
}
function detail(b,tab="课程"){
 const items=tab==="课程"?b.courses:tab==="活动"?b.activities:[b.description];
 return '<section class="detail panel" style="left:'+Math.min(81,Math.max(19,b.x))+'%;top:'+(Math.max(48,b.y-7))+'%"><div class="top"><h2>'+b.name+'</h2><button data-action="close" aria-label="关闭详情">×</button></div><small>'+b.description+'</small><nav>'+["课程","活动","信息"].map(t=>'<button class="'+(t===tab?'active':'')+'" data-action="tab" data-id="'+t+'">'+t+'</button>').join("")+'</nav>'+ (items.length?items.map(t=>'<article>'+t+'</article>').join(""):'<p>暂无内容</p>')+'<button class="primary" data-action="enter">进入</button></section>';
}
function timeline(minute,live){
 const ticks=axisTicks(minute);
 return '<section class="timeline panel"><div class="status"><b>今日无事</b><small>12月6日 · 周日</small><small>'+(live?'当前时刻':'查看时刻')+'</small></div><div class="axis"><div class="ticks"></div><div class="axisline"></div><div class="ticklabels">'+ticks+'</div><div class="lessons">'+axisLessons(minute)+'</div><div class="indicator"><b>'+timeText(minute)+'</b></div><input type="range" min="0" max="1439" value="'+minute+'" aria-label="查看时间" data-action="time"></div><div class="actions"><button data-action="now">此时</button><button class="primary" data-action="course">此课</button></div></section>';
}
function bar(memory=false){
 return '<section class="bar panel"><div class="brand"><img class="logo" src="brand-mark.svg" alt="此课图标"><strong>燕园</strong><span class="weather">☁ 2°</span></div><nav><button disabled>搜索</button><button disabled>图层</button><button data-action="memory">'+(memory?'地图':'回忆')+'</button><button data-action="reset">复位</button><button data-action="tool" data-id="账户">账户</button></nav></section>';
}
function mapPanel(mode,bs,selected,tab){
 const art='<svg viewBox="0 0 1000 500" preserveAspectRatio="none" aria-label="校园示意底图"><rect width="1000" height="500" fill="#e5e9da"/><path d="M0 55H1000M0 205H1000M0 375H1000M180 0V500M470 0V500M740 0V500" stroke="#f9f7ee" stroke-width="24"/><ellipse cx="488" cy="115" rx="116" ry="67" fill="#92b9d1" stroke="#7ea2bd" stroke-width="2"/><g fill="#d6d2c4" stroke="#a9a69b" stroke-width="2">'+[[70,78,80,70],[230,70,110,70],[645,70,92,45],[755,80,120,68],[90,260,85,75],[270,270,95,90],[510,245,100,64],[575,170,92,84],[650,325,95,64],[800,270,94,85],[220,410,90,54],[520,405,110,60],[830,410,95,55]].map(([x,y,w,h])=>'<rect x="'+x+'" y="'+y+'" width="'+w+'" height="'+h+'" rx="3"/>').join("")+'</g></svg>';
 return '<div class="map '+(mode==="3D"?'mode3d':'')+'">'+art+bs.map(b=>bubble(b,b.id===selected)).join("")+(selected?detail(bs.find(b=>b.id===selected),tab):'')+'</div>';
}
