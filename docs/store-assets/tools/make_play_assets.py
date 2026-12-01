"""Draws the Google Play graphics: the feature graphic (1024 x 500) and the app icon (512 x 512).

    python make_play_assets.py en      (or tr)

The feature graphic is the same design as the App Store header (make_header.py): drawn at 4x and scaled down so the edges stay sharp.
The icon is docs/store-assets/profile-photo-1024.png scaled to 512 x 512 (Play rounds the corners itself).
Writes docs/store-assets/play/feature-graphic_<lang>_1024x500.png and app-icon_512x512.png (RGB, no alpha).
"""
import os, sys, tempfile
from PIL import Image

sys.argv = sys.argv[:2] if len(sys.argv) > 1 else [sys.argv[0], 'en']
import make_header as mh

PLAY = os.path.join(mh.STORE, 'play')
YOUTUBE = os.path.join(mh.STORE, 'youtube')
os.makedirs(PLAY, exist_ok=True)


def feature():
    big = os.path.join(tempfile.gettempdir(), f'feature_big_{mh.LANG}.png')
    w, h = 4096, 2000
    safe_w, safe_h = 1900, 820  # the mascot and the headline stay in the middle: Play can lay its video play button over the centre
    mh.make(w, h, ((w - safe_w) // 2, (h - safe_h) // 2, safe_w, safe_h), big, 1.0)
    out = os.path.join(PLAY, f'feature-graphic_{mh.LANG}_1024x500.png')
    Image.open(big).convert('RGB').resize((1024, 500), Image.LANCZOS).save(out, 'PNG')
    print(out)


def youtube_banner():
    """YouTube channel banner, 2048 x 1152. Only the centre strip of 1235 x 338 shows on every device (TV and desktop show more), so the mascot and the headline sit side by side inside it."""
    big = os.path.join(tempfile.gettempdir(), f'yt_big_{mh.LANG}.png')
    w, h = 4096, 2304
    safe_w, safe_h = 2150, 560  # a margin inside the 2470 x 676 strip (1235 x 338 at 2x)
    mh.make(w, h, ((w - safe_w) // 2, (h - safe_h) // 2, safe_w, safe_h), big, 1.0)
    img = Image.open(big).convert('RGB').resize((2048, 1152), Image.LANCZOS)
    os.makedirs(YOUTUBE, exist_ok=True)
    out = os.path.join(YOUTUBE, f'youtube-banner_{mh.LANG}_2048x1152.png')
    img.save(out, 'PNG')
    print(out)


def icon():
    src = Image.open(os.path.join(mh.STORE, 'profile-photo-1024.png')).convert('RGB')
    out = os.path.join(PLAY, 'app-icon_512x512.png')
    src.resize((512, 512), Image.LANCZOS).save(out, 'PNG')
    print(out)


if __name__ == '__main__':
    feature()
    youtube_banner()
    icon()
