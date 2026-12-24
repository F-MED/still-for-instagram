(() => {
  "use strict";
  const defaults = {
    reelLimit:true, minutes:15, countLimit:true, count:10, inboxOnly:false,
    reminders:true, interval:30, people:false, retention:7
  };
  const ranges = {minutes:1440, count:9999, interval:1440, retention:30};
  function settings(raw={}) {
    const result={...defaults};
    for(const key in defaults) {
      const v=raw[key];
      if(key in ranges) {
        if(Number.isInteger(v) && v>=1 && v<=ranges[key]) result[key]=v;
      } else if(typeof v==="boolean") result[key]=v;
    }
    return result;
  }
  function day(t) {
    const d=new Date(t);
    return [d.getFullYear(), d.getMonth()+1, d.getDate()].join("-");
  }
  function state(s,now) {
    s=s||{};
    s.cfg=settings(s.cfg);
    if(s.day!==day(now)) Object.assign(s,{day:day(now),app:0,watch:0,plays:0,
      last:0,subject:"",running:false,admitted:false,ack:0});
    const cutoff=now-s.cfg.retention*86400000;
    s.events=(s.events||[]).filter(e=>e.at>cutoff).slice(-500);
    return s;
  }
  const kinds=["Like","Comment","Follow","Mention","Reply","Tag"];
  function addPeople(s,items,now) {
    if(!s.cfg.people || !Array.isArray(items)) return;
    const seen=new Set(s.events.map(e=>e.id));
    for(const e of items.slice(0,80)) {
      if(typeof e?.user!=="string" || !/^[a-z0-9_.]{1,30}$/i.test(e.user)
        || !kinds.includes(e.kind) || typeof e.id!=="string" || !/^[a-z0-9]{1,16}$/.test(e.id)
        || seen.has(e.id)) continue;
      seen.add(e.id);
      s.events.push({id:e.id,at:now,user:e.user.toLowerCase(),kind:e.kind});
    }
    s.events=s.events.slice(-500);
  }
  function step(raw,m={},now=Date.now()) {
    const s=state(raw,now);
    if(m.type==="edit") {
      const before=s.cfg;
      s.cfg=settings({...before,...m.patch});
      if(s.cfg.interval!==before.interval || s.cfg.reminders!==before.reminders) s.ack=0;
      if(s.cfg.count<before.count && s.plays>s.cfg.count) s.admitted=false;
      state(s,now);
    }
    if(m.type==="clear") {s.events=[]; s.cfg.people=false;}
    if(m.type==="ack") s.ack=Math.floor(s.app/(s.cfg.interval*60000));
    const c=s.cfg;
    let block="",warn=false;
    if(m.type==="stop" && (!m.client || s.client===m.client)) {s.last=0;s.running=false;}
    if(m.type==="tick" && m.active) {
      const dt=s.last && s.client===m.client ? Math.max(0,Math.min(1800,now-s.last)) : 0;
      s.app+=dt;
      if(s.running) s.watch+=dt;
      s.last=now;
      s.client=m.client;
      const subject=m.key ? m.client+"|"+String(m.key).slice(0,80) : "";
      if(s.subject!==subject) { s.subject=subject;s.admitted=false; }
      if(subject) {
        if(c.inboxOnly && m.received!==true) block="inbox";
        else if(c.reelLimit && s.watch>=c.minutes*60000) block="time";
        else if(c.countLimit && !s.admitted && s.plays>=c.count) block="count";
      }
      warn=!block && c.reminders && Math.floor(s.app/(c.interval*60000))>s.ack;
      s.running=!!(subject && m.playing && !block && !warn);
      if(s.running && !s.admitted) {s.plays++;s.admitted=true;}
      addPeople(s,m.items,now);
    }
    return {s,view:{cfg:c,block,warn,app:s.app,watch:s.watch,plays:s.plays}};
  }
  globalThis.StillCore={step,defaults,settings,kinds};
})();
