"""Builds the store videos of one language from the screen recordings in docs/store-assets/video-raw/<lang>/.

    python build_video.py en
    python build_video.py tr

Makes three files (needs ffmpeg and Pillow):
  1. video/alt/brainscroll_rough-cut_<lang>.mp4: the recordings cut, sped up, with a clean status bar (9:41, full signal) instead of
     the red recording pill, joined with short cross fades. This is the footage both of the other videos use.
  2. video/app-preview/brainscroll_app-preview_<lang>_886x1920.mp4: the App Store app preview (vertical), the recording in a rounded card
     on a colored background with a headline and the mascot.
  3. video/search-card/brainscroll_search-card_<lang>_1920x1280.mp4: the 3:2 card for the product page header / search results (iOS 27+).
The mascot pictures are in tools/mascot (drawn by shared/src/jvmTest/.../StoreVideoArtTest.kt).
"""
import os, subprocess, sys, math, tempfile
import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter

LANG = sys.argv[1] if len(sys.argv) > 1 else 'en'
HERE = os.path.dirname(os.path.abspath(__file__))
STORE = os.path.dirname(HERE)
ROOT = os.path.dirname(os.path.dirname(STORE))
RAW = os.environ.get('BS_RAW') or os.path.join(STORE, 'video-raw', LANG)
MASCOT = os.path.join(HERE, 'mascot')
FONT = os.path.join(ROOT, 'shared', 'src', 'commonMain', 'composeResources', 'font', 'nunito_bold.ttf')
OUTBASE = os.environ.get('BS_OUT') or os.path.join(STORE, 'video')
OUT_ROUGH = os.path.join(OUTBASE, 'alt', f'brainscroll_rough-cut_{LANG}.mp4')
OUT_PREVIEW = os.path.join(OUTBASE, 'app-preview', f'brainscroll_app-preview_{LANG}_886x1920.mp4')
OUT_CARD = os.path.join(OUTBASE, 'search-card', f'brainscroll_search-card_{LANG}_1920x1280.mp4')
WORK = tempfile.mkdtemp(prefix='bs-video-')
for p in (OUT_ROUGH, OUT_PREVIEW, OUT_CARD):
    os.makedirs(os.path.dirname(p), exist_ok=True)

FPS, XF = 30, 0.3
INK = (20, 17, 10, 255)

# The six scenes: feed, feed editor, daily puzzle, hint, difficulty, ranks. Each is a list of (start, end, speed) of the recording.
SCENE_TABLE = {
    'en': [
        [(0.0, 8.7, 2.5), (8.7, 10.2, 1.0), (10.2, 11.5, 1.0)],
        [(0.3, 9.2, 2.0)],
        [(0.0, 1.0, 1.0), (1.0, 15.0, 4.0), (15.0, 17.0, 1.0)],
        [(0.7, 7.5, 1.25)],
        [(0.8, 7.9, 2.0)],
        [(0.0, 7.5, 1.8)],
    ],
    'tr': [
        [(0.0, 7.0, 2.0), (7.0, 8.7, 1.0), (8.7, 9.7, 1.0)],
        [(0.0, 6.5, 1.5)],
        [(0.0, 1.0, 1.0), (1.0, 12.0, 3.5), (12.0, 14.0, 1.0)],
        [(0.8, 7.0, 1.25)],
        [(0.0, 4.9, 1.4)],
        [(0.0, 6.5, 1.8)],
    ],
}
CLIPS = ['01_feed', '02_games', '03_daily', '04_hint', '05_level', '06_ranks']

# What each scene lasts in the video (seconds): the lengths of the hand-cut English version.
TARGET = [6.3, 4.4, 6.5, 5.4, 3.6, 4.2]
# The end of the feed scene and of the daily puzzle scene (the result card) stays at normal speed.
TAIL = {0: 1.5, 2: 2.0}


def clip_seconds(name):
    out = subprocess.run(['ffprobe', '-v', 'error', '-show_entries', 'format=duration', '-of', 'csv=p=0', os.path.join(RAW, name + '.mp4')],
                         capture_output=True, text=True, check=True).stdout
    return float(out.strip())


def auto_scenes():
    """Cuts every recording from 0.3 s to 0.2 s before its end and speeds it up to the length of the same scene of the English video."""
    scenes = []
    for k, name in enumerate(CLIPS):
        a, b = 0.3, clip_seconds(name) - 0.2
        tail = TAIL.get(k, 0.0)
        if tail:
            scenes.append([(a, round(b - tail, 2), max(1.0, round((b - a - tail) / (TARGET[k] - tail), 2))), (round(b - tail, 2), round(b, 2), 1.0)])
        else:
            scenes.append([(a, round(b, 2), max(1.0, round((b - a) / TARGET[k], 2)))])
    return scenes


SCENES = SCENE_TABLE.get(LANG) or auto_scenes()

HEAD = {
    'en': ['Less doomscroll,\nmore brainscroll.', '37 games.\nOne endless feed.', "Same puzzle.\nWho's fastest?", 'Stuck? Get a hint\nthat explains.',
           'Easy, medium or\nbrain-melting?', 'Beat your friends.\nKeep your streak.'],
    'tr': ['Daha az doomscroll,\ndaha çok brainscroll.', '37 oyun.\nTek bitmeyen akış.', 'Aynı bulmaca.\nEn hızlı kim?', 'Takıldın mı? İpucu\nnedenini de anlatır.',
           'Kolay mı, orta mı,\nbeyin eriten mi?', 'Arkadaşlarını geç.\nSerini koru.'],
    'es': ['Menos doomscroll,\nmás brainscroll.', '37 juegos.\nUn feed sin fin.', 'El mismo puzle.\n¿Quién es más rápido?', '¿Atascado? Una pista\nque explica el porqué.',
           '¿Fácil, medio o\nque derrite el cerebro?', 'Gana a tus amigos.\nMantén tu racha.'],
    'fr': ['Moins de doomscroll,\nplus de brainscroll.', '37 jeux.\nUn feed sans fin.', 'Même puzzle.\nQui est le plus rapide ?', 'Bloqué ? Un indice\nqui explique pourquoi.',
           'Facile, moyen ou\ncerveau en fusion ?', 'Bats tes amis.\nGarde ta série.'],
    'pt': ['Menos doomscroll,\nmais brainscroll.', '37 jogos.\nUm feed sem fim.', 'O mesmo desafio.\nQuem é mais rápido?', 'Travou? Uma dica\nque explica o porquê.',
           'Fácil, médio ou\nderrete-cérebro?', 'Vença seus amigos.\nMantenha a sequência.'],
    'de': ['Weniger Doomscroll,\nmehr Brainscroll.', '37 Spiele.\nEin endloser Feed.', 'Dasselbe Rätsel.\nWer ist am schnellsten?', 'Festgefahren? Ein Tipp,\nder erklärt, warum.',
           'Leicht, mittel oder\nhirnschmelzend?', 'Schlag deine Freunde.\nHalte deine Serie.'],
    'it': ['Meno doomscroll,\npiù brainscroll.', '37 giochi.\nUn feed senza fine.', 'Stesso puzzle.\nChi è il più veloce?', 'Bloccato? Un indizio\nche spiega il perché.',
           'Facile, medio o\ncervello in tilt?', 'Batti i tuoi amici.\nMantieni la serie.'],
}[LANG]
COLORS = [
    ((255, 210, 63), (255, 159, 28)), ((132, 245, 200), (31, 191, 143)), ((185, 160, 255), (123, 77, 255)),
    ((134, 216, 255), (46, 139, 255)), ((255, 154, 138), (255, 77, 109)), ((255, 163, 227), (230, 77, 181)),
]
POSE = ['wave', 'open', 'point', 'idea', 'flex', 'cheer']
HEADS = ['head', 'headJoy', 'headSurprised', 'headIdea', 'headMedium', 'headJoy']

DURS = [sum((b - a) / s for a, b, s in sc) for sc in SCENES]
OFFS = [0.0]
_acc = DURS[0]
for i in range(1, len(DURS)):
    OFFS.append(_acc - XF)
    _acc = OFFS[-1] + DURS[i]
TOTAL = _acc


def smooth(x):
    x = max(0.0, min(1.0, x))
    return x * x * (3 - 2 * x)


def run(cmd):
    subprocess.run(cmd, check=True)


# ---------------------------------------------------------------------------------------------------------------- 1. the rough cut

def status_bar_png():
    S, W, H = 4, 828, 100
    im = Image.new('RGBA', (W * S, H * S), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    white = (255, 255, 255, 255)
    f = ImageFont.truetype(r'C:\Windows\Fonts\arialbd.ttf', 36 * S)
    d.text((118 * S, 52 * S), '9:41', font=f, fill=white, anchor='mm')
    x = 618
    for i, h in enumerate((10, 16, 22, 28)):
        d.rounded_rectangle(((x + i * 13) * S, (68 - h) * S, (x + i * 13 + 8) * S, 68 * S), radius=2 * S, fill=white)
    cx, cy = 712, 70
    for r in (30, 20):
        d.arc(((cx - r) * S, (cy - r) * S, (cx + r) * S, (cy + r) * S), 225, 315, fill=white, width=6 * S)
    d.ellipse(((cx - 5) * S, (cy - 12) * S, (cx + 5) * S, (cy - 2) * S), fill=white)
    d.rounded_rectangle((752 * S, 40 * S, 800 * S, 68 * S), radius=8 * S, outline=(255, 255, 255, 150), width=3 * S)
    d.rounded_rectangle((757 * S, 45 * S, 795 * S, 63 * S), radius=4 * S, fill=white)
    d.rounded_rectangle((803 * S, 49 * S, 807 * S, 59 * S), radius=2 * S, fill=(255, 255, 255, 150))
    p = os.path.join(WORK, 'statusbar.png')
    im.resize((W, H), Image.LANCZOS).save(p)
    return p


def build_rough():
    clips = [os.path.join(RAW, c + '.mp4') for c in CLIPS]
    inputs = []
    for c in clips:
        inputs += ['-i', c]
    inputs += ['-framerate', str(FPS), '-loop', '1', '-t', '60', '-i', status_bar_png()]
    sb = len(clips)
    pieces = sum(len(s) for s in SCENES)
    parts = [f'[{sb}:v]split={pieces}' + ''.join(f'[sb{i}]' for i in range(pieces))]
    for si, sc in enumerate(SCENES):
        parts.append(f'[{si}:v]split={len(sc)}' + ''.join(f'[c{si}_{j}]' for j in range(len(sc))))
    pi, labels_all = 0, []
    for si, sc in enumerate(SCENES):
        labels = []
        for j, (a, b, sp) in enumerate(sc):
            # the status bar of the recording (the red pill) is replaced: the row under it is stretched up, then a clean bar goes on top
            parts.append(
                f'[c{si}_{j}]trim=start={a}:end={b},setpts=(PTS-STARTPTS)/{sp},fps={FPS},split=2[t{pi}a][t{pi}b];'
                f'[t{pi}b]crop=828:2:0:96,scale=828:100:flags=neighbor[f{pi}];[t{pi}a][f{pi}]overlay=0:0[g{pi}];'
                f'[g{pi}][sb{pi}]overlay=0:0:shortest=1,scale=886:1920:flags=lanczos,setsar=1,format=yuv420p[p{pi}]')
            labels.append(f'[p{pi}]')
            pi += 1
        if len(labels) > 1:
            parts.append(''.join(labels) + f'concat=n={len(labels)}:v=1:a=0,fps={FPS},settb=1/{FPS}[s{si}]')
        else:
            parts.append(f'{labels[0]}fps={FPS},settb=1/{FPS}[s{si}]')
        labels_all.append(f'[s{si}]')
    cur, acc = labels_all[0], DURS[0]
    for i in range(1, len(SCENES)):
        off = acc - XF
        parts.append(f'{cur}{labels_all[i]}xfade=transition=fade:duration={XF}:offset={off:.3f}[x{i}]')
        cur, acc = f'[x{i}]', off + DURS[i]
    fc = os.path.join(WORK, 'fc.txt')
    open(fc, 'w').write(';'.join(parts))
    run(['ffmpeg', '-v', 'error', '-y'] + inputs + ['-f', 'lavfi', '-t', f'{TOTAL:.3f}', '-i', 'anullsrc=r=48000:cl=stereo', '-/filter_complex', fc,
         '-map', cur, '-map', f'{sb + 1}:a', '-c:v', 'libx264', '-preset', 'slow', '-profile:v', 'high', '-level', '4.2', '-b:v', '11M', '-maxrate', '12M',
         '-bufsize', '24M', '-r', str(FPS), '-pix_fmt', 'yuv420p', '-c:a', 'aac', '-b:a', '256k', '-ar', '48000', '-movflags', '+faststart',
         '-t', f'{TOTAL:.3f}', OUT_ROUGH])


# ---------------------------------------------------------------------------------------------------------------- shared helpers

def gradient(w, h, top, bot, circles):
    a = np.linspace(0, 1, h)[:, None, None]
    t, b = np.array(top, float)[None, None, :], np.array(bot, float)[None, None, :]
    g = (t + (b - t) * a) * np.ones((1, w, 1))
    im = Image.fromarray(g.astype(np.uint8), 'RGB').convert('RGBA')
    ov = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    d = ImageDraw.Draw(ov)
    for box, alpha in circles:
        d.ellipse(box, fill=(255, 255, 255, alpha))
    return Image.alpha_composite(im, ov)


def fit(lines, maxw, size):
    while True:
        f = ImageFont.truetype(FONT, size)
        if max(f.getlength(l) for l in lines) <= maxw or size < 40:
            return f, size
        size -= 2


def mascot(name):
    return Image.open(os.path.join(MASCOT, f'mascot_{name}.png')).convert('RGBA')


def encode_process(w, h, out, bitrate, level='4.2'):
    return subprocess.Popen(
        ['ffmpeg', '-v', 'warning', '-y', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-s', f'{w}x{h}', '-r', str(FPS), '-i', '-',
         '-f', 'lavfi', '-t', f'{TOTAL:.3f}', '-i', 'anullsrc=r=48000:cl=stereo', '-c:v', 'libx264', '-preset', 'slow', '-profile:v', 'high',
         '-level', level, '-b:v', bitrate, '-maxrate', '12M', '-bufsize', '24M', '-pix_fmt', 'yuv420p', '-c:a', 'aac', '-b:a', '256k',
         '-ar', '48000', '-shortest', '-movflags', '+faststart', out], stdin=subprocess.PIPE)


def blend_layers(base, k, t, bgs, fgs):
    """Background and text of scene k with the cross fade to the previous one; returns (base_with_bg, draw_text_function)."""
    a = smooth((t - OFFS[k]) / XF) if k > 0 else 1.0
    bg = Image.blend(bgs[k - 1], bgs[k], a) if (k > 0 and a < 1) else bgs[k].copy()

    def text(img):
        def layer(kk, op, ts):
            lay = fgs[kk]
            dy = int((1 - smooth(ts / 0.5)) * 26)
            out = Image.new('RGBA', lay.size, (0, 0, 0, 0))
            out.alpha_composite(lay, (0, dy))
            if op < 1:
                out.putalpha(out.getchannel('A').point(lambda v: int(v * op)))
            return out
        if k > 0 and a < 1:
            img.alpha_composite(layer(k - 1, 1 - a, 99))
        img.alpha_composite(layer(k, a if k > 0 else 1.0, t - OFFS[k]))
    return bg, text


def scene_of(t):
    return max(i for i in range(6) if t >= OFFS[i] - 1e-9)


# ---------------------------------------------------------------------------------------------------------------- 2. the app preview

def build_preview():
    W, H = 886, 1920
    FW = 720
    FH = int(FW * 1920 / 886)
    FX, FY, RAD = (W - FW) // 2, H - FH, 58
    bgs = [gradient(W, H, a, b, [((W * 0.55, -H * 0.04, W * 1.35, H * 0.2), 40), ((-W * 0.4, H * 0.3, W * 0.25, H * 0.5), 28)]) for a, b in COLORS]
    fgs = []
    for k in range(6):
        im = Image.new('RGBA', (W, H), (0, 0, 0, 0))
        d = ImageDraw.Draw(im)
        lines = HEAD[k].split('\n')
        f, size = fit(lines, 700, 88)
        gap = int(size * 1.06)
        for i, t in enumerate(lines):
            d.text((W // 2, 52 + gap * i), t, font=f, fill=INK, anchor='ma', stroke_width=max(2, size // 36), stroke_fill=INK)
        h = mascot(HEADS[k])
        h = h.crop(h.getchannel('A').getbbox())
        h = h.resize((int(h.width * 124 / h.height), 124), Image.LANCZOS).rotate(8, expand=True, resample=Image.BICUBIC)
        im.alpha_composite(h, (W - h.width - 48, FY - h.height + 36))
        fgs.append(im)
    mask = Image.new('L', (FW, FH), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, FW - 1, FH + 2 * RAD), radius=RAD, fill=255)
    shadow = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    ImageDraw.Draw(shadow).rounded_rectangle((FX - 2, FY + 8, FX + FW + 2, FY + FH + 2 * RAD), radius=RAD, fill=(30, 15, 0, 110))
    shadow = shadow.filter(ImageFilter.GaussianBlur(26))
    dec = subprocess.Popen(['ffmpeg', '-v', 'error', '-i', OUT_ROUGH, '-vf', f'scale={FW}:{FH}:flags=lanczos', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-'],
                           stdout=subprocess.PIPE)
    enc = encode_process(W, H, OUT_PREVIEW, '10M')
    n = 0
    while True:
        buf = dec.stdout.read(FW * FH * 3)
        if len(buf) < FW * FH * 3:
            break
        t = n / FPS
        k = scene_of(t)
        base, text = blend_layers(None, k, t, bgs, fgs)
        base.alpha_composite(shadow)
        foot = Image.frombuffer('RGB', (FW, FH), buf, 'raw', 'RGB', 0, 1).convert('RGBA')
        foot.putalpha(mask.crop((0, 0, FW, FH)))
        base.alpha_composite(foot, (FX, FY))
        text(base)
        enc.stdin.write(base.convert('RGB').tobytes())
        n += 1
    enc.stdin.close(); enc.wait(); dec.wait()


# ---------------------------------------------------------------------------------------------------------------- 3. the 3:2 card

def build_card():
    W, H = 1920, 1280
    SW = 560
    SH = int(SW * 1920 / 886)
    BEZ, PX, PY = 18, 1150, 100
    SCX, SCY = PX + BEZ, PY + BEZ
    bgs = [gradient(W, H, a, b, [((W * 0.52, -H * 0.35, W * 1.1, H * 0.75), 38), ((-W * 0.12, H * 0.62, W * 0.3, H * 1.3), 30)]) for a, b in COLORS]
    fgs = []
    logo = mascot('head')
    logo = logo.crop(logo.getchannel('A').getbbox())
    logo = logo.resize((int(logo.width * 84 / logo.height), 84), Image.LANCZOS)
    for k in range(6):
        im = Image.new('RGBA', (W, H), (0, 0, 0, 0))
        d = ImageDraw.Draw(im)
        im.alpha_composite(logo, (104, 82))
        d.text((222, 124), 'BrainScroll', font=ImageFont.truetype(FONT, 56), fill=INK, anchor='lm', stroke_width=2, stroke_fill=INK)
        lines = HEAD[k].split('\n')
        f, size = fit(lines, 960, 146)
        gap = int(size * 1.08)
        for i, t in enumerate(lines):
            d.text((100, 260 + i * gap), t, font=f, fill=INK, anchor='la', stroke_width=max(3, size // 34), stroke_fill=INK)
        p = mascot(POSE[k])
        p = p.resize((int(p.width * 720 / p.height), 720), Image.LANCZOS)
        im.alpha_composite(p, (90, H - 720 - 8))
        fgs.append(im)
    shadow = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    ImageDraw.Draw(shadow).rounded_rectangle((PX + 8, PY + 34, PX + SW + 2 * BEZ + 8, PY + SH + 2 * BEZ + 34), radius=96, fill=(40, 20, 0, 120))
    shadow = shadow.filter(ImageFilter.GaussianBlur(36))
    bezel = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(bezel)
    d.rounded_rectangle((PX, PY, PX + SW + 2 * BEZ, PY + SH + 2 * BEZ), radius=92, fill=(176, 178, 182, 255))
    d.rounded_rectangle((PX + 4, PY + 4, PX + SW + 2 * BEZ - 4, PY + SH + 2 * BEZ - 4), radius=88, fill=(12, 12, 14, 255))
    hole = Image.new('L', (W, H), 255)
    ImageDraw.Draw(hole).rounded_rectangle((SCX, SCY, SCX + SW, SCY + SH), radius=72, fill=0)
    bezel.putalpha(Image.fromarray(np.minimum(np.array(bezel.getchannel('A')), np.array(hole))))
    ix = SCX + SW // 2
    ImageDraw.Draw(bezel).rounded_rectangle((ix - 62, SCY + 16, ix + 62, SCY + 52), radius=18, fill=(8, 8, 10, 255))
    fmask = Image.new('L', (SW, SH), 0)
    ImageDraw.Draw(fmask).rounded_rectangle((0, 0, SW - 1, SH - 1), radius=72, fill=255)
    dec = subprocess.Popen(['ffmpeg', '-v', 'error', '-i', OUT_ROUGH, '-vf', f'scale={SW}:{SH}:flags=lanczos', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-'],
                           stdout=subprocess.PIPE)
    enc = encode_process(W, H, OUT_CARD, '9M', '5.0')
    n = 0
    while True:
        buf = dec.stdout.read(SW * SH * 3)
        if len(buf) < SW * SH * 3:
            break
        t = n / FPS
        k = scene_of(t)
        base, text = blend_layers(None, k, t, bgs, fgs)
        base.alpha_composite(shadow)
        foot = Image.frombuffer('RGB', (SW, SH), buf, 'raw', 'RGB', 0, 1).convert('RGBA')
        foot.putalpha(fmask)
        base.alpha_composite(foot, (SCX, SCY))
        base.alpha_composite(bezel)
        text(base)
        enc.stdin.write(base.convert('RGB').tobytes())
        n += 1
    enc.stdin.close(); enc.wait(); dec.wait()


if __name__ == '__main__':
    print('scenes', [round(d, 2) for d in DURS], 'total', round(TOTAL, 2), flush=True)
    assert TOTAL <= 30, 'an app preview is at most 30 seconds'
    build_rough(); print('rough cut done', flush=True)
    build_preview(); print('app preview done', flush=True)
    build_card(); print('search card done', flush=True)
