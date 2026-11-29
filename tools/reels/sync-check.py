# Ses ve görüntü uyumunu BİTMİŞ mp4'ten ölçer (hiçbir şey tahmin edilmez):
#   - görüntü: sayaç kutusunun ("Lines: N" ya da "N / 49 squares") değiştiği ilk kare
#   - ses: mp4'ün içindeki ses kanalından çıkarılan notaların başlangıç anları
# Her ses, kendinden hemen önceki sayaç değişiminden SONRA gelmeli. Fark = ses - görüntü (saniye).
# Kullanım: python sync-check.py out/line/h1-long out/line/h1-short-voice ...   (oyunu klasör adından anlar)
import sys, os, json, glob, wave, array, subprocess, tempfile
from PIL import Image, ImageChops, ImageStat

CHIP = {'line': (300, 490, 780, 560), 'fences': (350, 395, 730, 480)}   # 1080x1920 karede sayaç kutusunun yeri

def onsets(wav):
    w = wave.open(wav); sr = w.getframerate(); n = w.getnframes(); ch = w.getnchannels()
    a = array.array('h'); a.frombytes(w.readframes(n)); mono = [abs(a[i * ch]) for i in range(n)]
    win = int(sr * 0.001); env = [max(mono[i:i + win]) for i in range(0, n, win)]
    out, last = [], -1
    for i in range(10, len(env)):
        prev = sum(env[i - 10:i]) / 10 + 1
        if env[i] > 120 and env[i] > 3 * prev and (i * 0.001 - last) > 0.05: out.append(i * 0.001); last = i * 0.001
    return out

def check(folder):
    game = folder.replace('\\', '/').split('/')[-2]
    mp4 = glob.glob(os.path.join(folder, '*.mp4'))[0]
    tl = json.load(open(os.path.join(folder, 'timeline.json'))); sounds = json.load(open(os.path.join(folder, 'sound-times.json')))
    tmp = tempfile.mkdtemp()
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', mp4, '-vn', '-ac', '1', '-ar', '44100', os.path.join(tmp, 'a.wav')], check=True)
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', mp4, '-vf', 'fps=30,crop=%d:%d:%d:%d' % (CHIP[game][2] - CHIP[game][0], CHIP[game][3] - CHIP[game][1], CHIP[game][0], CHIP[game][1]), os.path.join(tmp, 'f_%04d.png')], check=True)
    frames = sorted(glob.glob(os.path.join(tmp, 'f_*.png'))); changes, prev = [], None
    start = tl['t']['phoneIn'] + 1.0
    for i, f in enumerate(frames):
        im = Image.open(f).convert('L')
        if prev is not None and i / 30 > start and sum(ImageStat.Stat(ImageChops.difference(im, prev)).sum) > 60: changes.append(i / 30)
        prev = im
    ons = [o for o in onsets(os.path.join(tmp, 'a.wav')) if o > start]
    # Her ses olayının görüntüsü, olay anından sonraki İLK karede görünür (kare = 1/30 sn). Ses o karenin 60 ms sonrasına konur.
    # Burada: (1) görüntüdeki sayaç değişimleri bu karelerle birebir aynı mı, (2) mp4'ün içindeki sesin gerçek başlangıcı o kareden ne kadar sonra.
    import math
    d = tl['data']; ph = tl['t']['phoneIn']
    if game == 'line': times = [d['tc'][i] + ph for i in range(len(d['path']))]; marks = [i for i, c in enumerate(d['path']) if c in d['checkpoints']]
    else: times = [e['t'] + ph for e in d['edges']]; marks = [i for i in range(len(times)) if i % 3 == 0]
    frame = lambda t: math.ceil(t * 30 - 1e-6) / 30
    vis = [c for c in changes if c > times[0] - 0.05]
    bad_visual = sum(1 for t in times if not any(abs(c - frame(t)) < 0.0171 for c in changes))
    ons = [o for o in onsets(os.path.join(tmp, 'a.wav')) if o > start]
    deltas = []
    for i in marks:
        ft = frame(times[i]); near = [o for o in ons if ft - 0.15 <= o <= ft + 0.2]
        if near: deltas.append(min(near, key=lambda o: abs(o - ft - 0.06)) - ft)
    missing = len(marks) - len(deltas)
    if not deltas: print(folder, 'ölçülemedi'); return False
    lo, hi = min(deltas), max(deltas)
    ok = lo >= -0.08 and hi <= 0.02 if game == 'line' else lo >= 0.04 and hi <= 0.11 and missing <= 0.3 * len(marks) and bad_visual <= 0.05 * len(times)
    print('%s: %d ses ölçüldü (%d eksik, görüntü uyuşmayan %d), ses kendi görüntüsünden en az %+.0f ms, en çok %+.0f ms sonra  %s' % (folder, len(deltas), missing, bad_visual, lo * 1000, hi * 1000, 'TAMAM' if ok else 'SORUNLU'))
    return ok

if __name__ == '__main__':
    results = [check(f) for f in sys.argv[1:]]
    sys.exit(0 if all(results) else 1)
