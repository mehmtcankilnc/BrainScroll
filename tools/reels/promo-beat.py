#!/usr/bin/env python3
"""Ritim denemeleri (yeni tanıtım videosu için). Tamamen sentezlenmiş, lisans sorunu yok.
usage: promo-beat.py outdir
96 bpm: bir "bar" = 2,5 sn = bir oyun. Zaman çizelgesi: giriş 1,25 sn (2 vuruş), 7 oyun x 2,5 sn, kapanış kartı ~3,75 sn.
Üç farklı karakter (a, b, c). Oyun geçişlerine hafif "kaydır" sesi konur ki gerçek videodaki hissi duyasın.
"""
import sys

import numpy as np
import soundfile as sf
from scipy.signal import butter, lfilter

from synth import SR, hz, pluck, chime, reverb, whoosh

BPM = 96
BEAT = 60.0 / BPM
BAR = 4 * BEAT                     # 2,5 sn
INTRO = 2 * BEAT                   # 1,25 sn
GAMES = 7
END = INTRO + GAMES * BAR          # kapanış kartı başlangıcı = 18,75 sn
TOTAL = END + 4.4
rng = np.random.default_rng(11)


def add(y, at, x, gain=1.0):
    i = int(at * SR)
    if i >= len(y):
        return
    j = min(len(x), len(y) - i)
    y[i:i + j] += x[:j] * gain


def lp(x, cut):
    b, a = butter(2, cut / (SR / 2), 'low')
    return lfilter(b, a, x)


def hp(x, cut):
    b, a = butter(2, cut / (SR / 2), 'high')
    return lfilter(b, a, x)


def kick(vel=1.0, long=0.22):
    t = np.arange(int(long * SR)) / SR
    f = 45 + 95 * np.exp(-t * 28)
    ph = 2 * np.pi * np.cumsum(f) / SR
    y = np.sin(ph) * np.exp(-t * 13) + 0.25 * np.sin(2 * np.pi * 900 * t) * np.exp(-t * 90)
    return y * vel


def clap(vel=1.0):
    out = np.zeros(int(0.22 * SR))
    for k, d in enumerate((0.0, 0.011, 0.023)):
        n = int(0.09 * SR)
        x = hp(lp(rng.standard_normal(n), 3800), 1200) * np.exp(-np.arange(n) / (0.018 * SR))
        add(out, d, x, 0.9 if k < 2 else 1.1)
    return out * 0.6 * vel


def hat(vel=1.0, open_=False):
    n = int((0.16 if open_ else 0.045) * SR)
    x = hp(rng.standard_normal(n), 7000) * np.exp(-np.arange(n) / ((0.05 if open_ else 0.011) * SR))
    return x * 0.28 * vel


def bass(midi, dur, tone=0.5):
    t = np.arange(int(dur * SR)) / SR
    f = hz(midi)
    saw = 2 * ((f * t) % 1) - 1
    y = lp(0.55 * saw + 0.8 * np.sin(2 * np.pi * f * t), 520 + 500 * tone) * np.exp(-t * 3.2) * np.minimum(1, t / 0.004)
    return y * 0.55


def keys(midi, dur):          # elektrik piyano benzeri
    t = np.arange(int(dur * SR)) / SR
    f = hz(midi)
    y = np.sin(2 * np.pi * f * t) * np.exp(-3.5 * t) + 0.45 * np.sin(2 * np.pi * f * 2 * t) * np.exp(-6 * t) + 0.12 * np.sin(2 * np.pi * f * 7.01 * t) * np.exp(-30 * t)
    return y * np.minimum(1, t / 0.004) * 0.5


def stab(midis, dur):         # kısa sentezleyici vuruşu
    t = np.arange(int(dur * SR)) / SR
    y = np.zeros_like(t)
    for m in midis:
        f = hz(m)
        y += (2 * ((f * t) % 1) - 1) + (2 * ((f * 1.007 * t) % 1) - 1)
    return lp(y, 2400) * np.exp(-t * 9) * 0.13


def riser(dur):
    n = int(dur * SR)
    t = np.arange(n) / SR
    f = 300 * (2 ** (t / dur * 3))
    ph = 2 * np.pi * np.cumsum(f) / SR
    y = (np.sin(ph) + 0.3 * rng.standard_normal(n) * (t / dur)) * (t / dur) ** 1.6
    return y * 0.35


def sw(at, y, gain=0.5):
    add(y, at, whoosh(0.32, True)[: int(0.32 * SR)], gain)


# i - VI - III - VII (la minör) ya da I - vi - IV - V (majör): her bar bir akor
MAJ = [(0, [0, 4, 7]), (-3, [0, 3, 7]), (-7, [0, 4, 7]), (-5, [0, 4, 7])]
MIN = [(0, [0, 3, 7]), (-4, [0, 4, 7]), (3, [0, 4, 7]), (-2, [0, 4, 7])]


def finish(y, name, out, wet=0.25, peak=0.85):
    y = reverb(y, wet)
    f = int(0.02 * SR)
    y[:f] *= np.linspace(0, 1, f)
    fo = int(1.4 * SR)
    y[-fo:] *= np.linspace(1, 0, fo)
    y = np.tanh(y * 1.2)
    y = y / (np.max(np.abs(y)) + 1e-9) * peak
    sf.write(f'{out}/{name}.wav', np.stack([y, y], axis=1).astype(np.float32), SR)


def swipes(y):
    for k in range(GAMES):
        sw(INTRO + k * BAR + BAR - 0.18, y, 0.35)          # oyun bitişinde kaydırma


def end_card(y, root, chord):
    add(y, END, chime(root + 12, 1.6) * 0.5)
    for k, s in enumerate(chord):
        add(y, END + 0.04 * k, chime(root + 12 + s, 2.2) * 0.3)


def track_a(out):              # "pluck pop": marimba çalgısı, yumuşak davul (uygulamanın kendi sesi gibi)
    y = np.zeros(int(TOTAL * SR))
    root = 60
    add(y, 0, riser(INTRO), 0.8)
    for b in range(GAMES):
        t0 = INTRO + b * BAR
        shift, tones = MAJ[b % 4]
        add(y, t0, kick(0.9))
        add(y, t0 + 2 * BEAT, kick(0.75))
        add(y, t0 + BEAT, clap(0.7))
        add(y, t0 + 3 * BEAT, clap(0.7))
        for s in range(8):
            add(y, t0 + s * BEAT / 2, hat(0.9 if s % 2 == 0 else 0.5))
        add(y, t0, bass(root + shift - 24, BEAT * 1.8))
        add(y, t0 + 2 * BEAT, bass(root + shift - 24 + (7 if b % 2 else 0), BEAT * 1.6))
        pattern = [0, 1, 2, 1, 0, 2, 1, 2]
        for s in range(8):
            semis = tones[pattern[s]] + (12 if s % 4 == 2 else 24)
            add(y, t0 + s * BEAT / 2, pluck(root + shift + semis, 0.55), 0.19 * (0.8 + 0.2 * rng.random()))
    swipes(y)
    add(y, END, kick(1.0))
    end_card(y, root, [4, 7, 12])
    finish(y, 'a_pluck-pop', out)


def track_b(out):              # "chill groove": swing, elektrik piyano, hafif lo-fi
    y = np.zeros(int(TOTAL * SR))
    root = 57
    sw_ = 0.16                 # swing payı
    add(y, 0, riser(INTRO), 0.6)
    for b in range(GAMES):
        t0 = INTRO + b * BAR
        shift, tones = MIN[b % 4]
        add(y, t0, kick(0.85))
        add(y, t0 + 1.5 * BEAT + BEAT * sw_, kick(0.55))
        add(y, t0 + 2.5 * BEAT, kick(0.7))
        add(y, t0 + BEAT, clap(0.55))
        add(y, t0 + 3 * BEAT, clap(0.55))
        for s in range(8):
            off = (BEAT / 2) * s + (BEAT * sw_ / 2 if s % 2 else 0)
            add(y, t0 + off, hat(0.75 if s % 2 == 0 else 0.4))
        add(y, t0 + 2 * BEAT - BEAT * 0.5, hat(0.7, True))
        add(y, t0, bass(root + shift - 24, BEAT * 1.3, 0.2))
        add(y, t0 + 1.5 * BEAT, bass(root + shift - 24, BEAT * 0.9, 0.2))
        add(y, t0 + 2.5 * BEAT, bass(root + shift - 17, BEAT * 1.1, 0.2))
        for k, s in enumerate(tones):
            add(y, t0, keys(root + shift + s, BEAT * 3), 0.17)
            add(y, t0 + 1.5 * BEAT + BEAT * sw_, keys(root + shift + s + 12, BEAT * 1.4), 0.13)
        add(y, t0 + 3 * BEAT + BEAT / 2, keys(root + shift + tones[2] + 12, BEAT), 0.12)
    swipes(y)
    add(y, END, kick(0.9))
    end_card(y, root, [3, 7, 12])
    finish(y, 'b_chill-groove', out, 0.35)


def track_c(out):              # "driven": her vuruşta bas davul, sentezleyici vuruşları, enerjik
    y = np.zeros(int(TOTAL * SR))
    root = 55
    add(y, 0, riser(INTRO), 1.0)
    add(y, INTRO - 0.02, kick(1.2))
    for b in range(GAMES):
        t0 = INTRO + b * BAR
        shift, tones = MIN[b % 4]
        for k in range(4):
            add(y, t0 + k * BEAT, kick(1.0 if k % 2 == 0 else 0.85))
        add(y, t0 + BEAT, clap(0.85))
        add(y, t0 + 3 * BEAT, clap(0.85))
        for s in range(16):
            add(y, t0 + s * BEAT / 4, hat(0.8 if s % 4 == 2 else 0.35, s % 8 == 6))
        for k in range(4):
            add(y, t0 + k * BEAT + BEAT / 2, bass(root + shift - 24, BEAT * 0.45, 0.8))
        for st in (0.0, 0.75, 1.5, 2.25, 2.75):
            add(y, t0 + st * BEAT, stab([root + shift + s + 12 for s in tones], BEAT * 0.6))
        for s in range(0, 8, 2):
            add(y, t0 + s * BEAT / 2, pluck(root + shift + tones[(s // 2) % 3] + 36, 0.3), 0.1)
    swipes(y)
    add(y, END - 0.02, kick(1.2))
    add(y, END, clap(0.9))
    end_card(y, root, [3, 7, 12])
    finish(y, 'c_driven', out, 0.2)


if __name__ == '__main__':
    out = sys.argv[1]
    for f in (track_a, track_b, track_c):
        f(out)
    print('ok', TOTAL, 's')
