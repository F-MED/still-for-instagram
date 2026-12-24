(() => {
  "use strict";
  let cfg,busy=false,stopped=false;
  const send=m=>chrome.runtime.sendMessage(m);
  function stop(){
    if(!stopped && chrome.runtime?.id) send({type:"stop"}).catch(()=>{});
    stopped=true;
    if(cfg && (cfg.inboxOnly||cfg.reelLimit||cfg.countLimit))
      document.querySelectorAll("video").forEach(v=>v.pause());
  }
  async function update(){
    if(!window.StillPage || busy || !chrome.runtime?.id) return;
    if(document.hidden || !document.hasFocus()) {stop();return;}
    stopped=false;busy=true;
    try{
      if(!cfg) cfg=(await send({type:"get"})).cfg;
      const msg=StillPage.sample(cfg,true);
      if(msg.action) await send({type:msg.action});
      const result=await send(msg);
      if(result?.cfg) {cfg=result.cfg;StillPage.apply(result,msg.key);}
    } catch {cfg=null;}
    finally {busy=false;}
  }
  window.addEventListener("pagehide",stop);
  for(const ev of ["focus","pageshow","popstate","blur"]) window.addEventListener(ev,update);
  for(const ev of ["visibilitychange","playing","loadedmetadata","DOMContentLoaded"]) document.addEventListener(ev,update,true);
  setInterval(update,450);update();
})();
