importScripts("core.js");
let queue=Promise.resolve();
const store=chrome.storage.local;
if(store.setAccessLevel) store.setAccessLevel({accessLevel:"TRUSTED_CONTEXTS"});
chrome.runtime.onMessage.addListener((msg,sender,respond)=>{
  const fromPage=!!sender.tab && /^https:\/\/(www\.)?instagram\.com\//.test(sender.url||"");
  if(fromPage && !["tick","ack","stop","get","panel"].includes(msg.type)) return;
  if(msg.type==="panel") {
    chrome.tabs.create({url:chrome.runtime.getURL("index.html")});
    respond({});return;
  }
  queue=queue.then(async()=>{
    const {data}=await store.get("data");
    const req={...msg,client:sender.tab?.id||0};
    const {s,view}=StillCore.step(data,req);
    if(msg.type!=="get") await store.set({data:s});
    respond(fromPage?view:{...view,events:s.events});
  }).catch(error=>{console.error(error);respond({error:true});});
  return true;
});
