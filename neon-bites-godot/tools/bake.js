/* Paints the few pictures that need the browser's canvas (night sky, neon tubes, logo) into img/. */
const {chromium}=require('playwright'),fs=require('fs'),R='/home/user/neon-bites';(async()=>{const b=await chromium.launch({args:['--allow-file-access-from-files']}),p=await b.newPage({viewport:{width:960,height:540}});
const src=fs.readFileSync(R+'/js/neon.js','utf8'),s=src.replace(/return \{\s*P,/,'return { paintSky, paintTubes, P,');if(s===src)throw Error('neon.js changed: cannot reach paintSky');
await p.route('**/js/neon.js',r=>r.fulfill({body:s,contentType:'text/javascript'}));await p.goto('file://'+R+'/index.html');await p.waitForFunction(()=>App.screen!=='loading');await p.waitForTimeout(500);
const o=await p.evaluate(async()=>{await document.fonts.ready;const out={};out.night_sky=Neon.paintSky(Art.img('beach')).toDataURL('image/webp',.94);out.night_tubes=Neon.paintTubes().toDataURL('image/webp',.95);
const mk=f=>{const c=document.createElement('canvas');c.width=960;c.height=600;const x=c.getContext('2d');x.scale(2,2);x.translate(240,100);f(x);return c.toDataURL('image/webp',.95)};
out.logo=mk(x=>GUI.logo(x,0,0,3.7));out.logo_shine=mk(x=>{x.rotate(-0.055);x.textAlign='center';x.textBaseline='middle';x.font='104px "Lilita One"';x.fillStyle='#fff';x.fillText('NEON',0,0);x.fillText('BITES',0,92)});return out});
for(const k in o)fs.writeFileSync('/home/user/neon-bites-godot/img/'+k+'.webp',Buffer.from(o[k].split(',')[1],'base64'));await b.close()})();
