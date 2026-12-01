"""Draws the product page header (3840 x 1646, 21:9) and the universal header/search asset (5244 x 2950, 16:9) of the App Store.

    python make_header.py en      (or tr)

Writes docs/store-assets/header/brainscroll_header_<lang>_3840x1646.png and brainscroll_header-universal_<lang>_5244x2950.png (RGB, no alpha).
The game pictures are in tools/thumbs (drawn big by StoreThumbsExportTest), the mascot in tools/mascot.
Apple's "art safe area" (where the key art must stay) is the centre of the picture: 1646 x 661 for the header, 1402 x 962 for the universal one.
"""
import os, sys, math, random
import numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter

LANG = sys.argv[1] if len(sys.argv) > 1 else 'en'
HERE = os.path.dirname(os.path.abspath(__file__))
STORE = os.path.dirname(HERE)
ROOT = os.path.dirname(os.path.dirname(STORE))
FONT = os.path.join(ROOT, 'shared', 'src', 'commonMain', 'composeResources', 'font', 'nunito_bold.ttf')
OUTD = os.path.join(STORE, 'header')
os.makedirs(OUTD, exist_ok=True)
INK = (20, 17, 10, 255)
LINES = {
    'en': ('Less doomscroll,', 'more brainscroll.'),
    'tr': ('Daha az doomscroll,', 'daha çok brainscroll.'),
    'es': ('Menos doomscroll,', 'más brainscroll.'),
    'fr': ('Moins de doomscroll,', 'plus de brainscroll.'),
    'pt': ('Menos doomscroll,', 'mais brainscroll.'),
    'de': ('Weniger Doomscroll,', 'mehr Brainscroll.'),
    'it': ('Meno doomscroll,', 'più brainscroll.'),
}[LANG]

# the pictures of nine games (the same ones as in the feed editor, drawn big by StoreThumbsExportTest)
GAMES = ['tubes', 'blockout', 'colorflow', 'codebreaker', 'rectangles', 'cubefold', 'fruitmath', 'word_' + LANG, 'memory']


def cards():
    return [Image.open(os.path.join(HERE, 'thumbs', f'thumb_{g}.png')).convert('RGBA') for g in GAMES]


def background(w, h):
    a = np.linspace(0, 1, h)[:, None, None]
    top, bot = np.array((255, 217, 92), float)[None, None, :], np.array((255, 168, 38), float)[None, None, :]
    g = (top + (bot - top) * a) * np.ones((1, w, 1))
    im = Image.fromarray(g.astype(np.uint8), 'RGB').convert('RGBA')
    ov = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    d = ImageDraw.Draw(ov)
    d.ellipse((w * 0.30, -h * 0.55, w * 0.80, h * 0.75), fill=(255, 255, 255, 46))
    d.ellipse((-w * 0.12, h * 0.45, w * 0.22, h * 1.4), fill=(255, 255, 255, 30))
    d.ellipse((w * 0.80, h * 0.35, w * 1.15, h * 1.3), fill=(255, 255, 255, 30))
    return Image.alpha_composite(im, ov)


def place_tile(canvas, tile, cx, cy, width, angle):
    t = tile.resize((width, int(tile.height * width / tile.width)), Image.LANCZOS)
    pad = int(width * 0.18)
    sh = Image.new('RGBA', (t.width + 2 * pad, t.height + 2 * pad), (0, 0, 0, 0))
    shape = Image.new('RGBA', t.size, (60, 30, 0, 120))
    shape.putalpha(t.getchannel('A').point(lambda v: v * 120 // 255))
    sh.alpha_composite(shape, (pad, pad + int(width * 0.04)))
    sh = sh.filter(ImageFilter.GaussianBlur(width * 0.045))
    sh.alpha_composite(t, (pad, pad))
    sh = sh.rotate(angle, expand=True, resample=Image.BICUBIC)
    canvas.alpha_composite(sh, (int(cx - sh.width / 2), int(cy - sh.height / 2)))


def make(w, h, safe, out, scale):
    """safe is (x, y, width, height) of the art safe area; scale sizes the content to it."""
    sx, sy, sw, sh_ = safe
    canvas = background(w, h)
    tiles = cards()
    # game cards around the safe area, some cut by the edge of the picture (positions as fractions of the picture)
    spots = [
        (0.06, 0.20, 0.115, -9, 0), (0.17, 0.62, 0.105, 7, 1), (0.05, 0.90, 0.11, -5, 2), (0.20, 0.10, 0.09, 6, 3),
        (0.94, 0.18, 0.115, 8, 4), (0.84, 0.66, 0.105, -7, 5), (0.96, 0.84, 0.11, 6, 6), (0.80, 0.08, 0.09, -6, 7),
        (0.27, 0.95, 0.085, 5, 8),
    ]
    for fx, fy, fw, ang, idx in spots:
        place_tile(canvas, tiles[idx], fx * w, fy * h, int(fw * 1.2 * w), ang)
    # the mascot and the headline, centred in the safe area: side by side in a wide one, stacked in a tall one
    m = Image.open(os.path.join(HERE, 'mascot', 'mascot_cheer.png')).convert('RGBA')
    m = m.crop(m.getchannel('A').getbbox())
    stacked = sw / sh_ < 2.0
    if stacked:
        mh = int(sh_ * 0.56)
        size = int(sh_ * 0.15)
    else:
        mh = int(sh_ * 0.84)
        size = int(sh_ * 0.24)
    m = m.resize((int(m.width * mh / m.height), mh), Image.LANCZOS)
    f = ImageFont.truetype(FONT, size)
    avail = sw if stacked else sw - m.width - int(sw * 0.05)
    while max(f.getlength(l) for l in LINES) > avail:
        size -= 4
        f = ImageFont.truetype(FONT, size)
    tw = max(f.getlength(l) for l in LINES)
    gap = int(size * 1.08)
    if stacked:
        gh = mh + int(sh_ * 0.04) + gap * 2
        gx, gy = sx + (sw - m.width) // 2, sy + (sh_ - gh) // 2
        bx0, by0, bx1, by1 = sx, gy, sx + sw, gy + gh
    else:
        group_w = m.width + int(sw * 0.04) + int(tw)
        gx, gy = sx + (sw - group_w) // 2, sy + (sh_ - mh) // 2
        bx0, by0, bx1, by1 = gx, gy, gx + group_w, gy + mh
    # a soft light patch behind the group so it stays readable over the cards
    glow = Image.new('RGBA', (w, h), (255, 230, 140, 0))
    ImageDraw.Draw(glow).rounded_rectangle((bx0 - sw * 0.06, by0 - sh_ * 0.14, bx1 + sw * 0.06, by1 + sh_ * 0.14), radius=int(sh_ * 0.3), fill=(255, 232, 150, 150))
    canvas.alpha_composite(glow.filter(ImageFilter.GaussianBlur(sh_ * 0.12)))
    canvas.alpha_composite(m, (gx, gy))
    d = ImageDraw.Draw(canvas)
    for i, t in enumerate(LINES):
        if stacked:
            d.text((sx + sw // 2, gy + mh + int(sh_ * 0.04) + gap * i), t, font=f, fill=INK, anchor='ma', stroke_width=max(3, size // 34), stroke_fill=INK)
        else:
            tx = gx + m.width + int(sw * 0.04)
            d.text((tx, gy + mh // 2 - gap + gap * i + gap // 2), t, font=f, fill=INK, anchor='lm', stroke_width=max(3, size // 34), stroke_fill=INK)
    canvas.convert('RGB').save(out, 'PNG')
    print(out, canvas.size)


if __name__ == '__main__':
    make(3840, 1646, (1097, 493, 1646, 661), os.path.join(OUTD, f'brainscroll_header_{LANG}_3840x1646.png'), 1.0)
    make(5244, 2950, (1921, 660, 1402, 962), os.path.join(OUTD, f'brainscroll_header-universal_{LANG}_5244x2950.png'), 1.0)
