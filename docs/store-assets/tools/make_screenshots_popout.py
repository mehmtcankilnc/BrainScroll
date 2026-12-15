import os
from PIL import Image, ImageDraw, ImageFilter

SRC = r'C:\Projects\BrainScroll\shared\build\store-shots'
DST = r'C:\Projects\BrainScroll\docs\store-assets\screenshots'

# name -> (source box in the 1320x2868 picture, scale, centre of the zoomed card)
POPS = {
    '1_hero.png': [],
    '1_hero_word.png': [],
    '1_hero_topic.png': [],
    '2_games.png': [('2_games.png', (150, 1750, 1170, 2470), 1.2, (660, 2192))],
    '3_daily.png': [('3_daily.png', (180, 1160, 1140, 1790), 1.22, (660, 1500))],
    '4_hint.png': [('4_hint.png', (180, 962, 1140, 1090), 1.32, (660, 1030))],
    '5_difficulty.png': [
        ('5_difficulty_easy.png', (450, 1590, 870, 2020), 0.9, (230, 1700)),
        ('5_difficulty_hard.png', (450, 1590, 870, 2020), 0.9, (1090, 1700)),
    ],
    '6_ranks.png': [],
    # the streak tiles sit lower since the friends card is above them (1.1)
    '7_streak.png': [('7_streak.png', (150, 1690, 1170, 2085), 1.19, (660, 1869))],
}


def pop(img, src, box, s, centre):
    crop = src.crop(box).convert('RGBA')
    w, h = int(crop.width * s), int(crop.height * s)
    crop = crop.resize((w, h), Image.LANCZOS)
    r = 52
    b = 8
    card = Image.new('RGBA', (w + 2 * b, h + 2 * b), (255, 255, 255, 255))
    mask_in = Image.new('L', (w, h), 0)
    ImageDraw.Draw(mask_in).rounded_rectangle((0, 0, w - 1, h - 1), radius=r - b, fill=255)
    card.paste(crop, (b, b), mask_in)
    mask = Image.new('L', card.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, card.width - 1, card.height - 1), radius=r, fill=255)
    card.putalpha(mask)
    x = centre[0] - card.width // 2
    y = centre[1] - card.height // 2
    base = img.convert('RGBA')
    sh = Image.new('RGBA', base.size, (0, 0, 0, 0))
    shape = Image.new('RGBA', card.size, (30, 15, 0, 150))
    shape.putalpha(mask.point(lambda v: v * 150 // 255))
    sh.paste(shape, (x + 10, y + 36), shape)
    sh = sh.filter(ImageFilter.GaussianBlur(36))
    base.alpha_composite(sh)
    base.alpha_composite(card, (x, y))
    return base.convert('RGB')


import sys

# python make_screenshots_popout.py [lang ...]   (no language: en and tr; the other languages are named on purpose)
for lang in (sys.argv[1:] or ('en', 'tr')):
    out = os.path.join(DST, lang)
    os.makedirs(out, exist_ok=True)
    for name, pops in POPS.items():
        if not os.path.exists(os.path.join(SRC, lang, name)):
            continue  # a spare picture that was not made for this language
        img = Image.open(os.path.join(SRC, lang, name)).convert('RGB')
        assert img.size == (1320, 2868), img.size
        for srcname, box, sc, c in pops:
            if srcname == '4_hint.png' and lang not in ('en', 'tr'):
                # the hint sentence of the other languages is longer: three lines, not two
                box = (box[0], box[1], box[2], 1138)
            src = Image.open(os.path.join(SRC, lang, srcname)).convert('RGB')
            img = pop(img, src, box, sc, c)
        res = img.resize((1206, 2622), Image.LANCZOS)
        res.save(os.path.join(out, '0' + name), 'PNG')
        chk = Image.open(os.path.join(out, '0' + name))
        print(lang, name, chk.size, chk.mode)
