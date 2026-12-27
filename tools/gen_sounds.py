#!/usr/bin/env python3
"""Sintetiza os sons autorais do OHM (numpy) e converte para OGG Vorbis (ffmpeg).

Uso: python3 tools/gen_sounds.py   (escreve em src/main/resources/assets/ohm/sounds + sounds.json)
Nada é amostrado de terceiros: tudo nasce de osciladores, ruído e filtros simples.
"""
import json
import pathlib
import subprocess
import sys
import tempfile
import wave

import numpy as np

SR = 32000
ROOT = pathlib.Path(__file__).resolve().parent.parent
OUT = ROOT / "src/main/resources/assets/ohm/sounds"
rng = np.random.default_rng(1307)


def t(d):
    return np.arange(int(SR * d)) / SR


def env(n, a=0.01, r=0.2, shape=1.0):
    e = np.ones(n)
    na, nr = int(SR * a), int(SR * r)
    if na > 0:
        e[:na] = np.linspace(0, 1, na)
    if nr > 0:
        e[-nr:] *= np.linspace(1, 0, nr) ** shape
    return e


def lowpass(x, cut):
    k = np.exp(-2 * np.pi * cut / SR)
    y = np.zeros_like(x)
    acc = 0.0
    for i, v in enumerate(x):
        acc = (1 - k) * v + k * acc
        y[i] = acc
    return y


def lp_fast(x, cut):
    # passa-baixas por média móvel encadeada (rápido, suficiente para ruído)
    w = max(1, int(SR / cut / 2))
    k = np.ones(w) / w
    return np.convolve(np.convolve(x, k, "same"), k, "same")


def hp_fast(x, cut):
    return x - lp_fast(x, cut)


def noise(d):
    return rng.standard_normal(int(SR * d))


def pluck(freq, d, decay=0.996):
    n = int(SR * d)
    p = max(2, int(SR / freq))
    buf = rng.uniform(-1, 1, p)
    out = np.zeros(n)
    for i in range(n):
        out[i] = buf[i % p]
        buf[i % p] = decay * 0.5 * (buf[i % p] + buf[(i + 1) % p])
    return out


def place(dst, src, at):
    i = int(SR * at)
    j = min(len(dst), i + len(src))
    if i < len(dst):
        dst[i:j] += src[: j - i]


def norm(x, peak=0.9):
    m = np.max(np.abs(x)) or 1
    return x / m * peak


def reverb(x, room=0.35, decay=0.45):
    out = np.copy(x)
    for delay, g in [(0.029, 0.6), (0.037, 0.55), (0.041, 0.5), (0.053, 0.45), (0.067, 0.4), (0.083, 0.33)]:
        d = int(SR * delay * (1 + room))
        y = np.zeros(len(x) + d * 8)
        y[: len(x)] += x
        for k in range(1, 8):
            y[d * k: d * k + len(x)] += x * (g * decay) ** k
        out += y[: len(x)] * 0.35
    return out


# ------------------------------------------------------------------ sons
def wagon_wheels():
    d = 1.1
    x = lp_fast(noise(d), 180) * 2.2
    for at in (0.05, 0.42, 0.78):
        c = hp_fast(noise(0.05), 900) * env(int(SR * 0.05), 0.001, 0.045, 2) * 0.6
        place(x, c, at)
    return x * env(len(x), 0.05, 0.2)


def hooves():
    x = np.zeros(int(SR * 0.65))
    for at, f in ((0.02, 140), (0.3, 120)):
        tt = t(0.12)
        clop = np.sin(2 * np.pi * f * tt) * np.exp(-tt * 35) + lp_fast(noise(0.12), 1200) * np.exp(-tt * 50) * 0.8
        place(x, clop, at)
    return x


def wagon_creak():
    tt = t(0.9)
    f = 95 + 25 * np.sin(2 * np.pi * 1.3 * tt) + rng.normal(0, 3, len(tt)).cumsum() * 0.02
    ph = 2 * np.pi * np.cumsum(f) / SR
    saw = (ph / np.pi % 2) - 1
    x = lp_fast(saw, 900) * (0.6 + 0.4 * np.sin(2 * np.pi * 7 * tt) ** 2)
    return x * env(len(x), 0.15, 0.35)


def forest_night():
    d = 10.0
    wind = lp_fast(noise(d), 120) * (0.6 + 0.4 * np.sin(2 * np.pi * 0.08 * t(d)))
    x = wind * 1.6
    for _ in range(26):
        at = rng.uniform(0, d - 0.4)
        f = rng.uniform(3800, 5200)
        tt = t(0.25)
        chirp = np.sin(2 * np.pi * f * tt) * (np.sin(2 * np.pi * 38 * tt) > 0) * env(len(tt), 0.01, 0.08)
        place(x, chirp * 0.08, at)
    for at in (2.3, 7.1):  # pio distante de ave noturna
        tt = t(0.6)
        hoot = np.sin(2 * np.pi * (380 - 40 * tt) * tt) * env(len(tt), 0.08, 0.4)
        place(x, reverb(hoot) * 0.12, at)
    return x * env(len(x), 1.0, 1.5)


SCALE = [146.83, 174.61, 196.0, 220.0, 261.63, 293.66, 349.23, 392.0]  # ré menor pentatônico (com sexta)


def motif_wagon():
    d = 9.0
    tt = t(d)
    drone = (np.sin(2 * np.pi * 73.42 * tt) + 0.5 * np.sin(2 * np.pi * 110 * tt)) * 0.18 * env(len(tt), 2.0, 3.0)
    x = drone
    notes = [(0.6, 4), (1.2, 2), (1.8, 3), (2.4, 1), (3.6, 4), (4.2, 5), (4.8, 3), (6.0, 2), (6.6, 1), (7.2, 0)]
    for at, n in notes:
        place(x, pluck(SCALE[n], 2.0, 0.9965) * 0.5, at)
    return reverb(x, 0.6, 0.55)


def stars_fade():
    d = 6.0
    x = np.zeros(int(SR * d))
    for i in range(14):
        at = i * 0.32
        f = 2600 * (0.92 ** i)
        tt = t(1.2)
        ch = np.sin(2 * np.pi * f * tt) * np.exp(-tt * 4) * (0.5 - i * 0.025)
        place(x, ch, at)
    swell = lp_fast(noise(d), 300) * np.linspace(0, 1, int(SR * d)) ** 2 * 0.0
    return reverb(x + swell, 0.8, 0.6) * env(len(x), 0.01, 1.5)


def signal():
    d = 5.5
    tt = t(d)
    f = 55 * (1 + tt / d * 0.5)
    ph = 2 * np.pi * np.cumsum(f) / SR
    low = np.sin(ph) + 0.4 * np.sin(2 * ph) + 0.2 * np.sin(3.01 * ph)
    shimmer = np.sin(2 * np.pi * 1320 * tt + 3 * np.sin(2 * np.pi * 5 * tt)) * 0.15 * (tt / d)
    x = (low * 0.6 + shimmer) * env(len(tt), 1.5, 1.5)
    return reverb(x, 0.9, 0.5)


def crash():
    d = 2.8
    x = lp_fast(noise(d), 600) * np.exp(-t(d) * 2.5) * 2
    tt = t(0.6)
    place(x, np.sin(2 * np.pi * 48 * tt) * np.exp(-tt * 6) * 1.5, 0.0)
    for _ in range(10):
        c = hp_fast(noise(0.08), 1500) * env(int(SR * 0.08), 0.001, 0.07, 2)
        place(x, c * rng.uniform(0.3, 0.8), rng.uniform(0.02, 1.6))
    return reverb(x, 0.3, 0.4)


def tinnitus():
    tt = t(4.5)
    x = np.sin(2 * np.pi * 4200 * tt) * 0.25 * env(len(tt), 0.3, 3.5, 2)
    return x + lp_fast(noise(4.5), 200) * 0.2 * env(len(tt), 0.01, 3.0)


def ui_tick():
    tt = t(0.06)
    return np.sin(2 * np.pi * 1800 * tt) * np.exp(-tt * 90) + hp_fast(noise(0.06), 3000) * np.exp(-tt * 140) * 0.3


def ui_confirm():
    x = np.zeros(int(SR * 1.2))
    place(x, pluck(392.0, 1.0, 0.997) * 0.6, 0)
    place(x, pluck(587.33, 1.0, 0.997) * 0.6, 0.12)
    return reverb(x, 0.4, 0.5)


def sword_swing():
    d = 0.35
    tt = t(d)
    n = noise(d)
    sweep = np.array([0.0])
    x = hp_fast(lp_fast(n, 2500), 600) * np.sin(np.pi * tt / d) ** 2
    return x


def sword_hit():
    tt = t(0.6)
    ring = sum(np.sin(2 * np.pi * f * tt) * a for f, a in ((1870, 0.4), (2730, 0.25), (3920, 0.15))) * np.exp(-tt * 9)
    thump = lp_fast(noise(0.6), 500) * np.exp(-tt * 40) * 1.5
    return ring + thump


def resonance_charge():
    tt = t(0.5)
    f = 660 + 440 * tt / 0.5
    ph = 2 * np.pi * np.cumsum(f) / SR
    return (np.sin(ph) + 0.3 * np.sin(2 * ph)) * env(len(tt), 0.01, 0.3)


def resonance_cut():
    d = 1.2
    tt = t(d)
    whoosh = hp_fast(lp_fast(noise(d), 3000), 400) * np.exp(-tt * 6) * 0.8
    ring = sum(np.sin(2 * np.pi * f * tt) * a for f, a in ((523.25, 0.5), (783.99, 0.35), (1046.5, 0.25))) * np.exp(-tt * 3)
    return reverb(whoosh + ring, 0.5, 0.5)


def posture_break():
    d = 1.4
    tt = t(d)
    glass = sum(np.sin(2 * np.pi * rng.uniform(2000, 6000) * tt) * np.exp(-tt * rng.uniform(5, 12)) for _ in range(10)) * 0.15
    thump = np.sin(2 * np.pi * 70 * tt) * np.exp(-tt * 8)
    return reverb(glass + thump + hp_fast(noise(d), 2500) * np.exp(-tt * 20) * 0.5, 0.4, 0.4)


def crawler_click():
    x = np.zeros(int(SR * 0.35))
    for at in (0.0, 0.14):
        c = hp_fast(noise(0.03), 1800) * env(int(SR * 0.03), 0.001, 0.028, 3)
        tt = t(0.03)
        c += np.sin(2 * np.pi * 900 * tt) * np.exp(-tt * 200) * 0.6
        place(x, c, at)
    return x


def crawler_rumble():
    d = 1.3
    tt = t(d)
    x = (np.sin(2 * np.pi * 42 * tt) + 0.5 * np.sin(2 * np.pi * 63 * tt)) * (0.5 + 0.5 * np.sin(2 * np.pi * 11 * tt))
    x += lp_fast(noise(d), 150) * 1.5
    return x * env(len(tt), 0.6, 0.3)


def crawler_crack():
    d = 1.0
    x = np.zeros(int(SR * d))
    for _ in range(7):
        c = hp_fast(noise(0.04), 1200) * env(int(SR * 0.04), 0.001, 0.035, 2)
        place(x, c * rng.uniform(0.4, 1), rng.uniform(0, 0.8))
    tt = t(d)
    return x + np.sin(2 * np.pi * 85 * tt) * np.exp(-tt * 3) * 0.4


def crawler_step():
    tt = t(0.12)
    return hp_fast(noise(0.12), 700) * np.exp(-tt * 45) + np.sin(2 * np.pi * 300 * tt) * np.exp(-tt * 60) * 0.4


def crawler_hurt():
    d = 0.5
    tt = t(d)
    f = 900 - 500 * tt / d
    ph = 2 * np.pi * np.cumsum(f) / SR
    return ((ph / np.pi % 2) - 1) * 0.5 * env(len(tt), 0.01, 0.25) + hp_fast(noise(d), 2000) * np.exp(-tt * 10) * 0.4


def crawler_death():
    d = 1.6
    tt = t(d)
    f = 500 * np.exp(-tt * 1.5)
    ph = 2 * np.pi * np.cumsum(f) / SR
    x = ((ph / np.pi % 2) - 1) * 0.4 * env(len(tt), 0.01, 0.8)
    for _ in range(12):
        c = hp_fast(noise(0.03), 1500) * env(int(SR * 0.03), 0.001, 0.028, 2)
        place(x, c * 0.5, rng.uniform(0.2, 1.4))
    return x


def crawler_stun():
    d = 1.5
    tt = t(d)
    thud = lp_fast(noise(d), 300) * np.exp(-tt * 12) * 2 + np.sin(2 * np.pi * 55 * tt) * np.exp(-tt * 7)
    ring = np.sin(2 * np.pi * 1210 * tt) * np.exp(-tt * 2.5) * 0.25
    return thud + ring


def devourer_roar():
    d = 3.2
    tt = t(d)
    f = 70 + 25 * np.sin(np.pi * tt / d)
    ph = 2 * np.pi * np.cumsum(f) / SR
    saw = (ph / np.pi % 2) - 1
    breath = lp_fast(noise(d), 900)
    x = (lp_fast(saw, 700) * 1.2 + breath * 1.5) * (0.7 + 0.3 * np.sin(2 * np.pi * 23 * tt))
    return reverb(x * env(len(tt), 0.4, 1.2), 0.9, 0.55)


def devourer_pulse():
    d = 2.6
    tt = t(d)
    boom = np.sin(2 * np.pi * (60 - 25 * tt / d) * tt) * np.exp(-tt * 1.8) * 1.4
    wave = hp_fast(noise(d), 300) * np.exp(-((tt - 0.3) ** 2) / 0.05) * 0.6
    ring = np.sin(2 * np.pi * 880 * tt) * np.exp(-tt * 2) * 0.15
    return reverb(boom + wave + ring, 0.8, 0.5)


def quake():
    d = 2.2
    tt = t(d)
    return (lp_fast(noise(d), 90) * 3 + np.sin(2 * np.pi * 33 * tt) * 0.4) * env(len(tt), 0.3, 1.0)


# ------------------------------------------------------------------ vozes (balbucio de RPG pixelado, sem palavras)
VOWELS = [(730, 1090), (530, 1840), (270, 2290), (570, 840), (440, 1020)]


def syllable(f0, d, vowel, rough=0.0, air=0.0, glide=0.0):
    tt = t(d)
    f = f0 * (1 + glide * tt / d) * (1 + 0.012 * np.sin(2 * np.pi * 5.5 * tt))
    if rough:
        f = f * (1 + rough * lp_fast(noise(d), 60) * 0.08)
    ph = 2 * np.pi * np.cumsum(f) / SR
    f1, f2 = VOWELS[vowel]
    x = np.zeros_like(tt)
    for h in range(1, 28):
        fh = f0 * h
        if fh > 5000:
            break
        a = np.exp(-((fh - f1) / 160) ** 2) + 0.6 * np.exp(-((fh - f2) / 220) ** 2) + 0.15 / h
        x += a * np.sin(h * ph)
    if air:
        x += air * hp_fast(noise(d), 1800) * 0.6
    return x * env(len(tt), 0.008, min(0.025, d * 0.5), 1.5)


def voice(f0, notes, question=False, rough=0.0, air=0.0, seed=0):
    r = np.random.default_rng(seed)
    total = sum(n[0] for n in notes) + 0.012 * len(notes) + 0.05
    out = np.zeros(int(SR * total))
    at = 0.0
    for i, (d, semis) in enumerate(notes):
        last = i == len(notes) - 1
        g = 0.18 if (question and last) else (-0.04 if last else 0.0)
        f = f0 * 2 ** (semis / 12)
        place(out, syllable(f, d, int(r.integers(0, 5)), rough, air, g) * (0.85 if last else 1.0), at)
        at += d + 0.012
    return reverb(out, 0.15, 0.25)


VOICES = {  # nome: (f0, aspereza, ar)
    "hale": (108, 0.9, 0.05), "tess": (158, 0.2, 0.03), "tessa": (236, 0.0, 0.35),
    "grave": (115, 0.3, 0.05), "media": (172, 0.1, 0.08), "aguda": (252, 0.0, 0.2),
    "iven": (93, 0.45, 0.14),  # 0.10.36: baixa, seca, com ar
}


def voice_variants(name, question):
    f0, rough, air = VOICES[name]
    r = np.random.default_rng(sum(map(ord, name)) + (7 if question else 0))
    outs = []
    for k in range(4):
        n = int(r.integers(2, 5))
        notes = [(float(r.uniform(0.045, 0.08)), float(r.choice([-2, 0, 0, 2, 3, -1]))) for _ in range(n)]
        outs.append(voice(f0, notes, question, rough, air, seed=k + 31 * len(name)))
    return outs


SOUNDS = {
    "wagon_wheels": (wagon_wheels, False), "hooves": (hooves, False), "wagon_creak": (wagon_creak, False),
    "forest_night": (forest_night, True), "motif_wagon": (motif_wagon, True), "stars_fade": (stars_fade, False),
    "signal": (signal, False), "crash": (crash, False), "tinnitus": (tinnitus, False), "ui_tick": (ui_tick, False),
    "ui_confirm": (ui_confirm, False), "sword_swing": (sword_swing, False), "sword_hit": (sword_hit, False),
    "resonance_charge": (resonance_charge, False), "resonance_cut": (resonance_cut, False),
    "posture_break": (posture_break, False), "crawler_click": (crawler_click, False),
    "crawler_rumble": (crawler_rumble, False), "crawler_crack": (crawler_crack, False),
    "crawler_step": (crawler_step, False), "crawler_hurt": (crawler_hurt, False), "crawler_death": (crawler_death, False),
    "crawler_stun": (crawler_stun, False), "devourer_roar": (devourer_roar, False),
    "devourer_pulse": (devourer_pulse, False), "quake": (quake, False),
}


def write(name, x):
    x = norm(np.nan_to_num(x), 0.85)
    pcm = (x * 32767).astype(np.int16)
    with tempfile.TemporaryDirectory() as td:
        wav = pathlib.Path(td) / "a.wav"
        with wave.open(str(wav), "wb") as w:
            w.setnchannels(1)
            w.setsampwidth(2)
            w.setframerate(SR)
            w.writeframes(pcm.tobytes())
        OUT.mkdir(parents=True, exist_ok=True)
        subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", str(wav), "-c:a", "libvorbis", "-q:a", "4",
                        str(OUT / f"{name}.ogg")], check=True)


if __name__ == "__main__":
    # python3 tools/gen_sounds.py vozes iven: só essas vozes, sem regravar o resto
    some = sys.argv[2:] if sys.argv[1:2] == ["vozes"] else None
    js = json.loads((OUT.parent / "sounds.json").read_text(encoding="utf-8")) if some else {}
    for name, (fn, stream) in SOUNDS.items() if not some else ():
        write(name, fn())
        entry = {"name": f"ohm:{name}"}
        if stream:
            entry["stream"] = True
        js[name] = {"sounds": [entry], "subtitle": f"ohm.som.{name}"}
    for v in some or VOICES:
        for q in (False, True):
            ev = f"voz_{v}" + ("_q" if q else "")
            files = []
            for k, x in enumerate(voice_variants(v, q)):
                write(f"{ev}_{k}", x)
                files.append({"name": f"ohm:{ev}_{k}", "volume": 0.55})
                # Um evento por amostra: a fala encadeia grupos sem repetir o mesmo em seguida.
                js[f"{ev}_{k}"] = {"sounds": [{"name": f"ohm:{ev}_{k}", "volume": 0.55}]}
            js[ev] = {"sounds": files}
    (OUT.parent / "sounds.json").write_text(json.dumps(js, indent=1), encoding="utf-8")
    print("ok", len(js))
