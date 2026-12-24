(() => {
  "use strict";
  const $=id=>document.getElementById(id);
  const mobile=!!window.StillNative;
  if(!mobile && chrome.extension.getViews({type:"popup"}).includes(window)) document.body.classList.add("popup");
  let state=null,lastWrite=0,view,eraseArmed=false,transact;
  if(mobile) {
    try{state=JSON.parse(StillNative.load());}catch{}
    transact=function(msg) {
      const res=StillCore.step(state,{...msg,client:1});
      state=res.s;
      if(msg.type!=="tick" || Date.now()-lastWrite>2000 || msg.items?.length) {
        StillNative.save(JSON.stringify(state));lastWrite=Date.now();
      }
      return {...res.view,events:state.events};
    };
    window.mobileTick=msg=>{
      if(msg.action==="ack") transact({type:"ack"});
      if(msg.action==="panel") StillNative.controls();
      const result=transact(msg);
      delete result.events;
      return result;
    };
    window.mobileStop=()=>render(transact({type:"stop"}));
    window.mobileRefresh=()=>render(transact({type:"get"}));
    window.readCfg=()=>state.cfg;
  }
  async function request(msg){
    try {
      const res=mobile ? transact(msg) : await chrome.runtime.sendMessage(msg);
      if(!res?.cfg) throw Error("Storage unavailable");
      render(res);
      $("status").textContent="";
    } catch { $("status").textContent="Couldn’t save changes. Reopen Still and try again."; }
  }
  function open(path) {
    if(mobile) StillNative.open(path);
    else chrome.tabs.create({url:"https://www.instagram.com"+(path||"/")});
  }
  $("open").onclick=()=>open("");
  $("notices").onclick=()=>open("/accounts/activity/");
  $("scope").textContent=mobile?"Only Instagram opened in Still counts toward these limits.":"Limits apply to Instagram in this Chrome profile.";
  $("erase").onclick=()=>{
    if(eraseArmed) {
      request({type:"clear"});eraseArmed=false;$("erase").textContent="Clear history";
    } else {
      eraseArmed=true;$("erase").textContent="Delete & turn off";
      setTimeout(()=>{eraseArmed=false;$("erase").textContent="Clear history";},4500);
    }
  };
  function tab(people) {
    $("today").setAttribute("aria-pressed",!people);
    $("people").setAttribute("aria-pressed",people);
    $("daily").hidden=people;$("insights").hidden=!people;
    request({type:"get"});
  }
  $("today").onclick=()=>tab(false);$("people").onclick=()=>tab(true);
  const rows=[
    ["reelLimit","Reels time","Daily playback","minutes","min",1440,'<circle cx="12" cy="13" r="8"/><path d="M12 13l3-4M9 2h6m-3 0v3m6 2 2-2"/>'],
    ["countLimit","Reel count","Daily maximum","count","Reels",9999,'<rect x="3" y="3" width="18" height="18" rx="5"/><path d="M3 9h18M8 3l4 6m2-6 4 6m-8 3 5 3-5 3z"/>'],
    ["inboxOnly","Only Reels sent to me","From incoming DMs",null,null,0,'<path d="m21 3-7 18-4-8-8-4zM10 13 21 3"/>'],
    ["reminders","Break reminder","Every","interval","min",1440,'<path d="M5 10a7 7 0 1 1 14 0c0 4 2 5 2 7H3c0-2 2-3 2-7M10 20q2 3 4 0"/>'],
    ["people","Interaction history","Keep for","retention","days",30,'<circle cx="9" cy="8" r="4"/><path d="M2 21v-2a7 6 0 0 1 14 0v2M16 4a4 4 0 0 1 0 8m2 2q4 1 4 7"/>']
  ];
  for(const [toggle,title,hint,prop,unit,max,icon] of rows) {
    const row=document.createElement("div");
    const extra=prop?'<div class="pill"><input inputmode="numeric" type="number" min="1" max="'+max+'" id="'+prop+'" aria-label="'+title+' in '+unit+'"><span>'+unit+'</span></div>':"";
    row.className="row";
    row.innerHTML='<div class="symbol"><svg viewBox="0 0 24 24">'+icon+'</svg></div><div class="copy"><label for="'+toggle+'">'+title+'</label><div class="hint">'+(toggle==="reminders"?"Repeat interval":toggle==="people"?"Keep history":hint)+'</div></div><div class="field">'+extra+'</div><button class="switch" role="switch" aria-label="'+title+'" aria-checked="false" id="'+(toggle==="people"?"capture":toggle)+'"></button>';
    $(toggle==="people"?"tracking":"controls").append(row);
    const sw=row.querySelector("button");
    row.querySelector("label").htmlFor=sw.id;
    sw.onclick=()=>request({type:"edit",patch:{[toggle]:!view.cfg[toggle]}});
    if(prop){
      const input=$(prop);
      input.onfocus=()=>input.select();
      input.oninput=()=>{
        const n=input.valueAsNumber;
        if(Number.isInteger(n) && n>=1 && n<=max) request({type:"edit",patch:{[prop]:n}});
      };
      input.onblur=()=>{
        const n=Math.min(max,Math.max(1,Math.round(input.valueAsNumber || view.cfg[prop])));
        input.value=n;request({type:"edit",patch:{[prop]:n}});
      };
      input.onkeydown=e=>{if(e.key==="Enter")input.blur();};
    }
  }
  for(const kind of StillCore.kinds) $("filter").add(new Option(kind,kind));
  $("filter").onchange=()=>renderPeople(view);
  function renderPeople(v) {
    const list=$("list"),filter=$("filter").value,groups=new Map();
    list.replaceChildren();
    for(const e of v.events||[]) {
      if(filter && filter!==e.kind)continue;
      const group=groups.get(e.user)||{count:0,counts:{}};
      group.count++;group.counts[e.kind]=(group.counts[e.kind]||0)+1;
      group.at=e.at;groups.set(e.user,group);
    }
    if(!groups.size) {
      const p=document.createElement("p");p.className="empty";
      p.textContent=!v.cfg.people?"Turn on interaction history to start.":filter?"No matching actions yet.":"No interactions recorded yet. Open Notifications in Instagram and scroll through the activity you want to include.";
      list.append(p);
    }
    for(const [user,g] of [...groups].sort((a,b)=>b[1].count-a[1].count || b[1].at-a[1].at)){
      const div=document.createElement("div");div.className="person";
      div.innerHTML="<div><button></button><span></span><span></span></div><strong></strong>";
      div.querySelector("button").textContent="@"+user;
      div.querySelector("button").onclick=()=>open("/"+user+"/");
      div.querySelector("span").textContent=Object.entries(g.counts).map(([k,n])=>k+" × "+n).join(" · ");
      div.querySelectorAll("span")[1].textContent="Last recorded "+new Date(g.at).toLocaleDateString();
      div.querySelector("strong").textContent=g.count;
      list.append(div);
    }
  }
  function render(v) {
    view=v;
    const minutes=Math.floor(v.app/60000),hours=Math.floor(minutes/60);
    $("spent").innerHTML=minutes===0 && v.app>=1000 ? Math.floor(v.app/1000)+"<small>s</small>":
      (hours?hours+"<small>h</small> ":"")+minutes%60+"<small>m</small>";
    $("watch").textContent=v.watch>=60000?Math.floor(v.watch/60000)+"m":Math.floor(v.watch/1000)+"s";
    $("plays").textContent=v.plays;
    for(const [toggle,,,prop] of rows) {
      $(toggle==="people"?"capture":toggle).setAttribute("aria-checked",v.cfg[toggle]);
      if(prop){
        if(document.activeElement!==$(prop)) $(prop).value=v.cfg[prop];
        $(prop).disabled=!v.cfg[toggle];
      }
    }
    if(!$("insights").hidden) renderPeople(v);
  }
  request({type:"get"});
  if(!mobile) window.addEventListener("focus",()=>request({type:"get"}));
})();
