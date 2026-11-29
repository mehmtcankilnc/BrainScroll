// Voice audition page: lists the voices of your ElevenLabs account and plays the reel's real lines in each one.
//   node eleven-audition.mjs        then open http://localhost:5178
// A line is only made (and paid for) when you press play, and it is cached in out/voice-cache/audition. "Bunu seç" writes eleven.json.
import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';
import { createHash } from 'node:crypto';
import { here } from './lib.mjs';

const PORT = 5178;
const LINES = [
  ['Hook', 'Can you fix this in five turns?'],
  ['Sonuç', 'Five turns, seven seconds. Beat my time.'],
  ['Kapanış', 'BrainScroll. Brain games of every kind. One feed.'],
];
let key = process.env.ELEVENLABS_API_KEY;
const keyFile = path.join(here, '.elevenlabs-key');
if (!key && fs.existsSync(keyFile)) key = fs.readFileSync(keyFile, 'utf8').split(/\r?\n/)[0].trim();
if (!key) throw new Error('No key: put it in tools/reels/.elevenlabs-key');
const cacheDir = path.join(here, 'out', 'voice-cache', 'audition');
fs.mkdirSync(cacheDir, { recursive: true });
const cfgFile = path.join(here, 'eleven.json');
const readCfg = () => ({ voiceId: '', model: 'eleven_multilingual_v2', stability: 0.4, similarity: 0.75, style: 0.35, speed: 1.0, ...(fs.existsSync(cfgFile) ? JSON.parse(fs.readFileSync(cfgFile, 'utf8')) : {}) });

async function voices() {
  const res = await fetch('https://api.elevenlabs.io/v1/voices', { headers: { 'xi-api-key': key } });
  if (!res.ok) { const t = await res.text(); const e = new Error(`ElevenLabs ${res.status}: ${t.slice(0, 200)}`); e.status = res.status; throw e; }
  return (await res.json()).voices.map((v) => ({ id: v.voice_id, name: v.name, labels: v.labels || {}, description: v.description || '', category: v.category || '' }));
}
async function speak(voiceId, text, st) {
  const c = readCfg(), s = { stability: st.stability ?? c.stability, style: st.style ?? c.style };
  const hash = createHash('sha1').update(JSON.stringify([voiceId, text, c.model, s.stability, c.similarity, s.style, c.speed])).digest('hex').slice(0, 16);
  const f = path.join(cacheDir, hash + '.mp3');
  if (!fs.existsSync(f)) {
    const res = await fetch(`https://api.elevenlabs.io/v1/text-to-speech/${voiceId}?output_format=mp3_44100_128`, {
      method: 'POST', headers: { 'xi-api-key': key, 'Content-Type': 'application/json' },
      body: JSON.stringify({ text, model_id: c.model, voice_settings: { stability: s.stability, similarity_boost: c.similarity, style: s.style, use_speaker_boost: true, speed: c.speed } }),
    });
    if (!res.ok) throw new Error(`ElevenLabs ${res.status}: ${(await res.text()).slice(0, 200)}`);
    fs.writeFileSync(f, Buffer.from(await res.arrayBuffer()));
  }
  return f;
}
const body = (req) => new Promise((res) => { const a = []; req.on('data', (c) => a.push(c)); req.on('end', () => res(Buffer.concat(a).toString('utf8'))); });

const PAGE = `<!doctype html><html lang="tr"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Ses seçici</title>
<style>
:root{--bg:#f5f6f8;--card:#fff;--ink:#14171f;--mute:#6a7280;--line:#e3e6ec;--acc:#6d4aff}
@media(prefers-color-scheme:dark){:root{--bg:#0f1218;--card:#181c25;--ink:#eef0f5;--mute:#8b93a4;--line:#272c38}}
*{box-sizing:border-box}body{margin:0;background:var(--bg);color:var(--ink);font:14px/1.45 system-ui,"Segoe UI",sans-serif}
main{max-width:980px;margin:0 auto;padding:22px}h1{font-size:20px;margin:0 0 4px}.sub{color:var(--mute);margin:0 0 16px}
.bar{display:flex;gap:14px;flex-wrap:wrap;align-items:center;background:var(--card);border:1px solid var(--line);border-radius:12px;padding:12px 14px;margin-bottom:16px}
.bar label{font-size:12px;color:var(--mute);font-weight:600}.bar input[type=range]{width:150px}
.grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(300px,1fr));gap:14px}
.card{background:var(--card);border:1px solid var(--line);border-radius:12px;padding:14px}.card.on{border-color:var(--acc);box-shadow:0 0 0 2px color-mix(in srgb,var(--acc) 30%,transparent)}
.card h3{margin:0 0 2px;font-size:16px}.tags{color:var(--mute);font-size:12px;min-height:18px;margin-bottom:8px}
.line{display:flex;align-items:center;gap:8px;margin:6px 0}.line button{border:1px solid var(--line);background:var(--bg);color:var(--ink);border-radius:8px;padding:5px 10px;cursor:pointer;font:inherit;min-width:74px}
.line button.busy{opacity:.55}.line span{color:var(--mute);font-size:12px}
.pick{margin-top:10px;width:100%;border:0;background:var(--acc);color:#fff;border-radius:8px;padding:8px;font:inherit;font-weight:600;cursor:pointer}
.msg{color:var(--mute);padding:20px}.err{color:#d6454b}
</style></head><body><main>
<h1>Ses seçici</h1><p class="sub">Her sesin yanındaki düğmelere basıp reelin gerçek cümlelerini dinle. Sadece bastığın cümle üretilir (kredi harcar), bir kez üretilen cümle saklanır.</p>
<div class="bar"><label>Canlılık (düşük = daha hareketli)<br><input id="st" type="range" min="0.15" max="0.8" step="0.05" value="0.4"> <b id="stv">0.40</b></label>
<label>Duygu / vurgu<br><input id="sy" type="range" min="0" max="0.8" step="0.05" value="0.35"> <b id="syv">0.35</b></label>
<label><input id="f" type="checkbox" checked> Yalnızca kadın sesleri</label><span id="cur"></span></div>
<div id="out" class="msg">Sesler yükleniyor...</div></main>
<script>
const LINES=${JSON.stringify(LINES)};let V=[],cur='',audio=null;
const $=id=>document.getElementById(id);
const st=()=>+$('st').value,sy=()=>+$('sy').value;
$('st').oninput=()=>$('stv').textContent=st().toFixed(2);$('sy').oninput=()=>$('syv').textContent=sy().toFixed(2);$('f').onchange=draw;
async function init(){
  try{const r=await fetch('/api/voices');const j=await r.json();if(!r.ok)throw new Error(j.error);V=j.voices;cur=j.current;draw();}
  catch(e){$('out').innerHTML='<span class="err">'+e.message+'</span>'+(/permission|401|missing/i.test(e.message)?'<br>ElevenLabs anahtarına <b>Voices: Read</b> iznini aç (API Keys sayfasında anahtarı düzenle), sonra sayfayı yenile.':'');}
}
function draw(){
  const only=$('f').checked,list=V.filter(v=>!only||/female/i.test(v.labels.gender||''));
  $('cur').textContent=cur?'Seçili ses kimliği: '+cur:'';
  $('out').className=list.length?'grid':'msg';
  $('out').innerHTML=list.length?list.map(v=>'<div class="card'+(v.id===cur?' on':'')+'"><h3>'+v.name+'</h3><div class="tags">'+[v.labels.gender,v.labels.accent,v.labels.age,v.labels.descriptive||v.labels.description,v.labels.use_case].filter(Boolean).join(' · ')+'</div>'
   +LINES.map((l,i)=>'<div class="line"><button data-v="'+v.id+'" data-i="'+i+'">▶ '+l[0]+'</button><span>'+l[1]+'</span></div>').join('')
   +'<button class="pick" data-pick="'+v.id+'">'+(v.id===cur?'Seçili ✓':'Bunu seç')+'</button></div>').join(''):'Gösterilecek ses yok (kadın filtresini kapat).';
}
document.addEventListener('click',async e=>{
  const b=e.target.closest('button');if(!b)return;
  if(b.dataset.pick){await fetch('/api/choose',{method:'POST',body:JSON.stringify({voiceId:b.dataset.pick,stability:st(),style:sy()})});cur=b.dataset.pick;draw();return;}
  if(b.dataset.v){if(audio)audio.pause();b.classList.add('busy');const t=b.textContent;b.textContent='...';
    try{audio=new Audio('/audio?v='+b.dataset.v+'&i='+b.dataset.i+'&st='+st()+'&sy='+sy());await audio.play();}catch(err){alert('Üretilemedi: '+err.message);}
    b.textContent=t;b.classList.remove('busy');}
});
init();
</script></body></html>`;

http.createServer(async (req, res) => {
  try {
    const u = new URL(req.url, 'http://localhost');
    if (u.pathname === '/') { res.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8' }); return res.end(PAGE); }
    if (u.pathname === '/api/voices') {
      try { const list = await voices(); res.writeHead(200, { 'Content-Type': 'application/json' }); return res.end(JSON.stringify({ voices: list, current: readCfg().voiceId })); }
      catch (e) { res.writeHead(e.status === 401 ? 401 : 500, { 'Content-Type': 'application/json' }); return res.end(JSON.stringify({ error: e.message })); }
    }
    if (u.pathname === '/audio') {
      const i = Number(u.searchParams.get('i')), v = u.searchParams.get('v') || '';
      if (!/^[A-Za-z0-9]{10,40}$/.test(v) || !LINES[i]) { res.writeHead(400); return res.end('bad'); }
      const f = await speak(v, LINES[i][1], { stability: Number(u.searchParams.get('st')), style: Number(u.searchParams.get('sy')) });
      res.writeHead(200, { 'Content-Type': 'audio/mpeg' }); return res.end(fs.readFileSync(f));
    }
    if (u.pathname === '/api/choose' && req.method === 'POST') {
      const j = JSON.parse(await body(req));
      if (!/^[A-Za-z0-9]{10,40}$/.test(j.voiceId || '')) { res.writeHead(400); return res.end('bad'); }
      const c = readCfg(); c.voiceId = j.voiceId; if (j.stability >= 0 && j.stability <= 1) c.stability = j.stability; if (j.style >= 0 && j.style <= 1) c.style = j.style;
      fs.writeFileSync(cfgFile, JSON.stringify(c, null, 2) + '\n');
      res.writeHead(200, { 'Content-Type': 'application/json' }); return res.end('{"ok":true}');
    }
    res.writeHead(404); res.end('yok');
  } catch (e) { res.writeHead(500, { 'Content-Type': 'text/plain; charset=utf-8' }); res.end(String(e.message || e)); }
}).listen(PORT, '127.0.0.1', () => console.log(`Ses seçici: http://localhost:${PORT}`));
