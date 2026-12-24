(() => {
  "use strict";
  if(window.top!==window || window.StillPage || !/^https:\/\/(www\.)?instagram\.com$/.test(location.origin)) return;
  const reel=path=>path.match(/^\/(?:[^/]+\/)?reels?\/([a-z0-9_-]+)(?:\/|$)/i)?.[1]||"";
  const thread=()=>/^\/direct\/t\/[^/]+/.test(location.pathname);
  const hash=str=>{
    let h=2166136261;
    for(let i=0;i<str.length;i++) h=Math.imul(h^str.charCodeAt(i),16777619);
    return (h>>>0).toString(36);
  };
  const visible=el=>{
    const r=el.getBoundingClientRect();
    return Math.max(0,Math.min(innerWidth,r.right)-Math.max(0,r.left))*
      Math.max(0,Math.min(innerHeight,r.bottom)-Math.max(0,r.top));
  };
  function incoming(card) {
    if(!thread() || !card || card.closest("nav,header,footer,[contenteditable=true]")) return false;
    const row=card.closest('[role="row"],li,[data-message-id],[data-direction],[data-sender]');
    const lane=card.closest('[role="grid"],[role="log"],[role="list"],[aria-label*="Messages" i],main');
    const label=[row?.ariaLabel,card.ariaLabel,row?.dataset.direction,row?.dataset.sender].join(" ");
    if(/outgoing|sent by you|you sent|você enviou|enviaste|\bself\b/i.test(label)) return false;
    if(/incoming|received from|sent by (?!you)|recebido de/i.test(label)) return true;
    if(!row && !lane) return false;
    const box=card.getBoundingClientRect();
    const bounds=(row && row.clientWidth>box.width+50?row:lane)?.getBoundingClientRect();
    if(!bounds || box.width<12 || box.width>bounds.width*.92) return false;
    const leftGap=box.left-bounds.left,rightGap=bounds.right-box.right;
    return document.dir==="rtl" ? rightGap+18<leftGap : leftGap+18<rightGap;
  }
  const ticket="still.incoming.v1";
  let pending=null,approved="",approvedMedia="",lastRoute="",lastKey="",currentVideo=null;
  try {
    pending=JSON.parse(sessionStorage.getItem(ticket));
    sessionStorage.removeItem(ticket);
  } catch {}
  document.addEventListener("click",e=>{
    if(!e.isTrusted || !thread() || !(e.target instanceof Element)) return;
    pending=null;
    try{sessionStorage.removeItem(ticket);}catch{}
    const link=e.target.closest("a[href]");
    let code="";
    if(link) {
      if(!/^https:\/\/(www\.)?instagram\.com$/.test(link.origin)) return;
      code=reel(link.pathname);
      if(!code) return;
    }
    const card=link || e.target.closest('[role="button"],button,video,img');
    if(!card || !incoming(card)) return;
    if(!code && !/reel/i.test([card.ariaLabel,card.innerText,card.alt,
      card.querySelector('img[alt*="reel" i],svg[aria-label*="reel" i]')?.outerHTML].join(" "))) return;
    pending={code,expires:Date.now()+6500};
    try{sessionStorage.setItem(ticket,JSON.stringify(pending));}catch{}
    if(link && code && link.target==="_blank") link.target="_self";
  },true);
  function inspect() {
    const path=location.pathname,code=reel(path);
    const isReel=!!code || /^\/reels?\/?$/.test(path);
    const route=code?"r:"+code:path;
    if(route!==lastRoute) {
      approved=approvedMedia="";
      if(isReel && pending && pending.expires>=Date.now() && (!pending.code||pending.code===code)) approved=route;
      if(!thread()) {
        pending=null;
        try{sessionStorage.removeItem(ticket);}catch{}
      }
      lastRoute=route;
    }
    let video=null,area=0;
    if(!/^\/(stories|accounts|challenge|live)\//.test(path)) {
      for(const el of document.querySelectorAll("video")) {
        const a=visible(el);
        if(a>area && a>=Math.min(6000,el.clientWidth*el.clientHeight*.25) && !el.ended) {
          area=a;video=el;
        }
      }
    }
    const media=video?.currentSrc || video?.src || video?.poster || "";
    const article=video?.closest("article");
    const linked=reel(video?.closest("a[href]")?.pathname||"") ||
      reel(article?.querySelector('a[href*="/reel/"]')?.pathname||"");
    let key=code ? "r:"+code : linked?"r:"+linked:media?"v:"+hash(media):isReel?"shelf":"";
    if(video && !key) key="v:"+hash(path+Array.from(document.querySelectorAll("video")).indexOf(video));
    let received=false;
    if(approved && approved===route) {
      if(media && !approvedMedia) approvedMedia=media;
      if(media && approvedMedia!==media) approved="";
      received=!!approved && (!linked || linked===code);
    } else if(thread() && video) received=incoming(video.closest('a,[role="button"]')||video);
    if(!isReel && !video) key="";
    return {video,key,received,playing:!!(video && !video.paused && !video.ended && video.readyState>=2)};
  }

  const patterns=[
    ["Mention",/mentioned you|mencionou voc[eê]|te mencion[oó]/i],
    ["Tag",/tagged you|marcou voc[eê]|te etiquet[oó]/i],
    ["Reply",/replied to (?:you|your)|respondeu (?:a|ao|à|seu|sua)|respondi[oó] a tu/i],
    ["Like",/liked your|curtiu (?:sua|seu|o seu|a sua)|le gusta tu|les gusta tu/i],
    ["Comment",/commented(?: on your|:)|comentou(?: em| na| no|:)|coment[oó](?: en|:)/i],
    ["Follow",/started following you|followed you|começou a seguir voc[eê]|empez[oó] a seguirte/i]
  ];
  function notices() {
    const area=/^\/(accounts\/activity|notifications|activity)(\/|$)/.test(location.pathname);
    const title=[...document.querySelectorAll('h1,h2,h3,[role="heading"],span[dir="auto"],div[role="dialog"]>span')].find(n=>
      n.childElementCount===0 && /^(Notifications|Notificações|Notificaciones)$/i.test(n.textContent.trim()) && visible(n));
    if(!area && !title) return [];
    const found=[];
    for(const link of document.querySelectorAll('a[href^="/"],a[href^="https://www.instagram.com/"]')) {
      if(link.closest("article,nav,header,footer") || !visible(link)) continue;
      const user=link.pathname.match(/^\/([a-z0-9_.]{1,30})\/?$/i)?.[1];
      if(!user || /^(accounts|reels|explore|direct|stories|notifications|activity)$/i.test(user)) continue;
      let row=link;
      for(let i=0;i<7 && row;i++,row=row.parentElement) {
        const txt=(row.innerText||"").replace(/\s+/g," ").trim();
        if(txt.length>500 || row.querySelectorAll("time").length>1) break;
        const pattern=patterns.find(([,rx])=>rx.test(txt));
        if(!pattern) continue;
        const prefix=txt.slice(0,txt.search(pattern[1])).toLowerCase();
        if(!prefix.includes(user.toLowerCase()) || prefix.length>120) break;
        const stamp=row.querySelector("time")?.dateTime||"";
        const ref=row.querySelector('a[href*="/p/"],a[href*="/reel/"]')?.pathname||"";
        const clean=txt.replace(/\s+\d+\s*(?:s|m|h|d|w|sem|min|wk|mo|dias?|horas?|days?|hours?)\b.*$/i,"");
        found.push({user,kind:pattern[0],id:hash(user+pattern[0]+(stamp||ref||clean))});
        break;
      }
    }
    return found;
  }
  let host,root,mode="",action="",nextScan=0,resume=null,guardStyle,compact=false;
  function shield(on) {
    if(!document.documentElement) return;
    if(!guardStyle) {
      guardStyle=document.createElement("style");
      guardStyle.textContent="video{visibility:hidden!important}";
    }
    if(on && !guardStyle.isConnected) document.documentElement.appendChild(guardStyle);
    if(!on) guardStyle.remove();
  }
  function pause() {
    for(const v of document.querySelectorAll("video")) if(!v.paused) v.pause();
  }
  function overlay(reason,minutes) {
    const inline=!!reason && reason!=="warn" && !reel(location.pathname) && !/^\/reels?\/?$/.test(location.pathname);
    if(mode===reason && compact===inline && (!reason||host?.isConnected)) return;
    compact=inline;
    if(mode==="warn" && !reason && resume && resume===currentVideo && resume.isConnected) resume.play().catch(()=>{});
    resume=null;
    mode=reason;host?.remove();
    if(!reason || !document.documentElement) return;
    if(reason==="warn" && currentVideo && !currentVideo.paused) resume=currentVideo;
    host=document.createElement("div");
    host.style.cssText="all:initial!important;position:fixed!important;inset:0!important;z-index:2147483647!important;display:block!important";
    root=host.attachShadow({mode:"closed"});
    const warning=reason==="warn";
    const copy={
      inbox:["Shared Reels only","Open a Reel from an incoming message. If Still can’t verify the share, it stays blocked."],
      count:["You’ve reached your Reel limit","Your daily count resets at midnight. Your messages are still available."],
      time:["Your Reels time is up","You’ve used today’s viewing time. Your allowance resets at midnight."],
      warn:["Time for a break?","You’ve spent "+minutes+" minutes on Instagram today. Take a moment to decide whether to continue."]
    }[reason];
    if(inline){
      host.style.setProperty("pointer-events","none","important");
      root.innerHTML='<style>button{pointer-events:auto;position:absolute;bottom:78px;left:50%;transform:translateX(-50%);max-width:90%;width:max-content;padding:12px 18px;border:1px solid #ffffff55;border-radius:22px;background:#114d47;color:white;font:600 14px system-ui;box-shadow:0 3px 12px #0003;cursor:pointer}</style><button></button>';
      const button=root.querySelector("button");
      button.textContent=copy[0]+" · Controls";
      button.onclick=()=>{action="panel";};
      document.documentElement.appendChild(host);
      return;
    }
    root.innerHTML='<style>*{box-sizing:border-box}section{position:absolute;inset:0;display:grid;place-items:center;background:#092f32ed;font:15px/1.5 system-ui;color:#153f3d;padding:20px}main{background:#faf9f2;text-align:center;padding:30px 22px;border-radius:24px;max-width:370px}strong{font-size:18px;letter-spacing:-.6px}i{color:#d35834}h2{letter-spacing:-.8px;line-height:1.15;margin:20px 0 10px}p{color:#4c6262;margin:0 0 24px}button{font:600 15px system-ui;color:white;background:#116256;padding:13px;border:0;border-radius:15px;cursor:pointer;width:100%}button+button{margin-top:6px;background:transparent;color:#165048}</style><section><main role="dialog" aria-modal="true"><strong><i>◒</i> Still</strong><h2></h2><p></p><button></button><button>Adjust controls</button></main></section>';
    root.querySelector("h2").textContent=copy[0];root.querySelector("p").textContent=copy[1];
    const [go,edit]=root.querySelectorAll("button");
    go.textContent=warning?"Continue for now":"Go to messages";
    go.onclick=()=>{if(warning) action="ack";else location.assign("https://www.instagram.com/direct/inbox/");};
    edit.onclick=()=>{action="panel";};
    document.documentElement.appendChild(host);go.focus({preventScroll:true});
  }
  document.addEventListener("play",e=>{
    if(mode && e.target instanceof HTMLVideoElement) e.target.pause();
  },true);
  function sample(cfg,active) {
    const {video,key,received,playing}=inspect();
    currentVideo=video;
    if(key!==lastKey && key && (cfg.inboxOnly||cfg.countLimit||cfg.reelLimit)) shield(true);
    lastKey=key;
    const send=action;action="";
    let items=[];
    if(active && cfg.people && Date.now()>nextScan) {items=notices();nextScan=Date.now()+2500;}
    return {type:"tick",active,key,received,playing,items,action:send};
  }
  function apply(v,key) {
    if(key!==lastKey || !v || v.error) return;
    overlay(v.block || (v.warn?"warn":""),Math.floor(v.app/60000));
    shield(!!mode);
    if(mode) pause();
  }
  if(/^\/reels?\//.test(location.pathname)) shield(true);
  window.StillPage={sample,apply};
})();
