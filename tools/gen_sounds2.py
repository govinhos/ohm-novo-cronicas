#!/usr/bin/env python3
"""Sons novos da 0.6.1 (doc GPT 006, seção 4): estrela, carroça, Sílex e Devorador.

Uso: python3 tools/gen_sounds2.py
Reaproveita os utilitários de gen_sounds.py e MESCLA as entradas novas no sounds.json existente
(não regrava os sons antigos). Tudo é sintetizado: osciladores, ruído e filtros por FFT.
"""
import json
import sys
import pathlib

import numpy as np

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import gen_sounds as G  # noqa: E402

SR = G.SR
rng = np.random.default_rng(2061)


def band(x, lo, hi):
    """Passa-faixa por FFT (rápido, sem laço em Python)."""
    f = np.fft.rfft(x)
    fr = np.fft.rfftfreq(len(x), 1 / SR)
    m = ((fr >= lo) & (fr <= hi)).astype(float)
    # bordas suaves para não tocar sino
    edge = 0.15
    m += np.clip(1 - (lo - fr) / (lo * edge + 1), 0, 1) * (fr < lo)
    m += np.clip(1 - (fr - hi) / (hi * edge + 1), 0, 1) * (fr > hi)
    return np.fft.irfft(f * m, len(x))


def noise(d):
    return rng.standard_normal(int(SR * d))


def t(d):
    return np.arange(int(SR * d)) / SR


def env(n, a=0.01, r=0.2, shape=1.0):
    return G.env(n, a, r, shape)


def place(dst, src, at):
    i = int(at * SR)
    j = min(len(dst), i + len(src))
    if i < len(dst):
        dst[i:j] += src[: j - i]
    return dst


def thump(f0, d, drop=0.5, noise_amt=0.3):
    tt = t(d)
    f = f0 * (1 - drop * tt / d)
    ph = 2 * np.pi * np.cumsum(f) / SR
    x = np.sin(ph) * np.exp(-tt * 9 / d)
    x += band(noise(d), 60, 900) * noise_amt * np.exp(-tt * 18 / d)
    return x


def crack(d=0.12, lo=900, hi=6000):
    x = band(noise(d), lo, hi)
    return x * np.exp(-t(d) * 40)


# ------------------------------------------------------------------ estrela e carroça
def star_whistle():
    # Assobio que desce e atravessa o céu: o jogo anda o som junto com o núcleo; aqui só o timbre.
    d = 3.6
    tt = t(d)
    f = 2400 * np.exp(-tt * 0.55) + 380
    ph = 2 * np.pi * np.cumsum(f) / SR
    tone = np.sin(ph) * 0.35 + np.sin(ph * 1.5) * 0.08
    hiss = band(noise(d), 1800, 7000) * 0.35
    x = (tone + hiss) * env(len(tt), 0.6, 0.5) * (0.4 + 0.6 * tt / d)
    return x


def thunder_far():
    d = 4.2
    x = band(noise(d), 30, 260) * np.exp(-t(d) * 0.9)
    for k in range(5):
        at = 0.05 + k * 0.35 + rng.random() * 0.2
        place(x, band(noise(0.6), 40, 420) * np.exp(-t(0.6) * 6) * (1.3 - k * 0.2), at)
    return G.reverb(x * env(len(x), 0.25, 1.5), 0.5, 0.5)


def wave_rumble():
    # Ronco que cresce enquanto a onda se aproxima (3 s) e corta seco: o impacto vem de outro som.
    d = 3.0
    tt = t(d)
    x = band(noise(d), 25, 180) * (tt / d) ** 1.6
    x += np.sin(2 * np.pi * (38 + 10 * tt) * tt) * 0.25 * (tt / d) ** 2
    x += band(noise(d), 300, 1400) * 0.18 * (tt / d) ** 3  # folhas e cascalho na frente da onda
    x *= env(len(tt), 0.3, 0.05)
    return x


def axle_snap():
    x = np.zeros(int(SR * 0.7))
    place(x, crack(0.08, 1500, 7000) * 1.4, 0.0)
    place(x, thump(140, 0.35, 0.6, 0.6), 0.02)
    place(x, band(noise(0.4), 400, 2500) * np.exp(-t(0.4) * 10) * 0.5, 0.05)
    return x


def wood_impact():
    x = np.zeros(int(SR * 1.6))
    for k, (f0, at, a) in enumerate([(90, 0.0, 1.0), (130, 0.09, 0.7), (75, 0.22, 0.6), (160, 0.4, 0.3)]):
        place(x, thump(f0, 0.5, 0.5, 0.8) * a, at)
        place(x, crack(0.1, 700, 4000) * a * 0.6, at + 0.005)
    return G.reverb(x, 0.3, 0.4)


def canvas_flap():
    d = 0.9
    x = band(noise(d), 120, 1600)
    x *= (0.5 + 0.5 * np.sin(2 * np.pi * 6 * t(d)) ** 8) * env(int(SR * d), 0.05, 0.4)
    return x * 0.8


def axle_creak():
    d = 1.1
    tt = t(d)
    f = 420 + 90 * np.sin(2 * np.pi * 1.3 * tt)
    saw = (np.cumsum(f) / SR) % 1.0 - 0.5
    grit = (rng.random(len(tt)) < 0.02) * 1.0
    x = band(saw * (0.6 + grit), 300, 3000) * env(len(tt), 0.15, 0.4)
    return x


def hoof_l():
    x = thump(180, 0.16, 0.4, 0.9)
    return place(x, crack(0.04, 1500, 5000) * 0.4, 0.0)


def hoof_r():
    x = thump(150, 0.16, 0.4, 0.9)
    return place(x, crack(0.04, 1200, 4000) * 0.4, 0.0)


# ------------------------------------------------------------------ Sílex
def crawler_scratch():
    d = 1.6
    x = np.zeros(int(SR * d))
    for k in range(26):
        at = rng.random() * (d - 0.1)
        place(x, band(noise(0.06), 200, 1600) * np.exp(-t(0.06) * 50) * (0.4 + rng.random()), at)
    x = band(x, 80, 1400)  # abafado pela terra
    x += band(noise(d), 40, 160) * 0.25
    return x * env(len(x), 0.2, 0.3)


def crystal_tinkle():
    d = 1.0
    x = np.zeros(int(SR * d))
    for k in range(7):
        f = 2400 + rng.random() * 2600
        at = k * 0.07 + rng.random() * 0.05
        tt = t(0.5)
        place(x, (np.sin(2 * np.pi * f * tt) + 0.4 * np.sin(2 * np.pi * f * 2.76 * tt)) * np.exp(-tt * 9) * 0.5, at)
    return x


def gravel_burst():
    d = 0.9
    x = np.zeros(int(SR * d))
    for k in range(40):
        at = rng.random() * 0.6 * (rng.random())
        place(x, band(noise(0.03), 900, 6000) * np.exp(-t(0.03) * 80) * (0.3 + rng.random()), at)
    place(x, thump(70, 0.5, 0.3, 1.0) * 0.6, 0.0)
    return x


def crawler_warn():
    # Aviso da mordida: estalo de mandíbula duplo + chiado curto (0,8 s antes do golpe).
    x = np.zeros(int(SR * 0.6))
    place(x, crack(0.05, 1800, 6000), 0.0)
    place(x, crack(0.05, 1500, 5000), 0.12)
    place(x, band(noise(0.35), 2500, 7000) * env(int(SR * 0.35), 0.1, 0.2) * 0.5, 0.18)
    return x


def crawler_charge_hit():
    x = np.zeros(int(SR * 0.9))
    place(x, thump(95, 0.5, 0.5, 1.0), 0.0)
    place(x, crack(0.12, 600, 3500) * 0.9, 0.005)
    place(x, crystal_tinkle()[: int(SR * 0.5)] * 0.35, 0.03)
    return x


# ------------------------------------------------------------------ Devorador
def devourer_step():
    x = thump(48, 0.7, 0.4, 0.9)
    x += band(noise(0.7), 300, 1600) * np.exp(-t(0.7) * 9) * 0.3  # cascalho
    return x


def root_snap():
    x = np.zeros(int(SR * 0.8))
    for k in range(4):
        place(x, crack(0.07, 600, 3500) * (1 - k * 0.2), k * 0.09 + rng.random() * 0.03)
    place(x, band(noise(0.5), 150, 900) * np.exp(-t(0.5) * 7) * 0.4, 0.02)
    return x


def slab_fall():
    x = np.zeros(int(SR * 1.2))
    place(x, band(noise(0.3), 400, 2000) * np.linspace(0.1, 0.6, int(SR * 0.3)), 0.0)  # arrasto
    place(x, thump(60, 0.8, 0.5, 1.2), 0.3)
    place(x, crack(0.15, 500, 3000) * 0.7, 0.3)
    return G.reverb(x, 0.25, 0.35)


def devourer_inhale():
    d = 1.3
    tt = t(d)
    x = band(noise(d), 200, 1400) * (tt / d) ** 1.2 * env(len(tt), 0.05, 0.15)
    x += np.sin(2 * np.pi * (60 + 30 * tt / d) * tt) * 0.2 * (tt / d)
    return x


def claw_whoosh():
    d = 0.5
    tt = t(d)
    x = band(noise(d), 300, 3000) * np.sin(np.pi * tt / d) ** 3
    return x


def ground_slam():
    x = np.zeros(int(SR * 1.6))
    place(x, thump(42, 1.0, 0.5, 1.3), 0.0)
    place(x, crack(0.2, 400, 2600), 0.0)
    place(x, gravel_burst() * 0.5, 0.05)
    return G.reverb(x, 0.4, 0.45)


def pillar_hit():
    # Golpe na pedra: mais agudo, com ressonância curta da rocha.
    x = np.zeros(int(SR * 1.2))
    place(x, thump(110, 0.5, 0.3, 0.6), 0.0)
    place(x, crack(0.12, 1200, 7000) * 1.2, 0.0)
    tt = t(0.8)
    place(x, (np.sin(2 * np.pi * 310 * tt) + 0.5 * np.sin(2 * np.pi * 690 * tt)) * np.exp(-tt * 7) * 0.35, 0.01)
    return x


def pulse_muffled():
    # O pulso ouvido atrás da pedra: só a parte grave chega.
    d = 1.4
    x = band(noise(d), 25, 220) * np.exp(-t(d) * 3)
    x += np.sin(2 * np.pi * 55 * t(d)) * np.exp(-t(d) * 4) * 0.6
    return x


def death_echo():
    # Último eco que falha: três tentativas de pulso, cada vez mais curtas e desafinadas, e o silêncio.
    x = np.zeros(int(SR * 3.2))
    for k, (at, f, a) in enumerate([(0.0, 220, 0.9), (0.9, 196, 0.6), (1.6, 174, 0.35)]):
        d = 0.8 - k * 0.2
        tt = t(d)
        wob = np.sin(2 * np.pi * f * (1 + 0.04 * np.sin(2 * np.pi * (5 + k * 3) * tt)) * tt)
        place(x, wob * np.exp(-tt * (4 + k * 3)) * a, at)
        place(x, band(noise(d), 1500, 5000) * np.exp(-tt * 12) * a * 0.3, at)
    place(x, band(noise(1.0), 30, 120) * np.exp(-t(1.0) * 2) * 0.5, 2.0)
    return G.reverb(x, 0.6, 0.55)


def roar_full():
    # Rugido com inspiração, ataque e cauda de eco (versão única da emergência).
    x = np.zeros(int(SR * 4.0))
    place(x, devourer_inhale() * 0.8, 0.0)
    d = 1.6
    tt = t(d)
    f = 70 + 40 * np.exp(-tt * 2)
    ph = 2 * np.pi * np.cumsum(f) / SR
    body = np.sign(np.sin(ph)) * 0.3 + np.sin(ph * 2.01) * 0.3
    body = band(body + band(noise(d), 100, 1800) * 0.6, 40, 2400) * env(len(tt), 0.04, 0.8)
    place(x, body, 1.25)
    place(x, band(body, 200, 1200) * 0.35, 2.2)
    place(x, band(body, 200, 900) * 0.15, 2.9)
    return x


def cricket():
    # 0.6.2 (doc 008 §4): um grilo só, três trinados curtos (~4,6 kHz) com pausa; o coro vem do forest_night.
    x = np.zeros(int(SR * 1.1))
    for k in range(3):
        d = 0.09
        tt = t(d)
        chirp = np.sin(2 * np.pi * 4600 * tt) * (0.6 + 0.4 * np.sin(2 * np.pi * 45 * tt))
        place(x, chirp * env(len(tt), 0.01, 0.03) * 0.5, 0.05 + k * 0.16)
    return x


NEW = {
    "star_whistle": star_whistle, "thunder_far": thunder_far, "wave_rumble": wave_rumble,
    "axle_snap": axle_snap, "wood_impact": wood_impact, "canvas_flap": canvas_flap,
    "axle_creak": axle_creak, "hoof_l": hoof_l, "hoof_r": hoof_r,
    "crawler_scratch": crawler_scratch, "crystal_tinkle": crystal_tinkle, "gravel_burst": gravel_burst,
    "crawler_warn": crawler_warn, "crawler_charge_hit": crawler_charge_hit,
    "devourer_step": devourer_step, "root_snap": root_snap, "slab_fall": slab_fall,
    "devourer_inhale": devourer_inhale, "claw_whoosh": claw_whoosh, "ground_slam": ground_slam,
    "pillar_hit": pillar_hit, "pulse_muffled": pulse_muffled, "death_echo": death_echo,
    "roar_full": roar_full, "cricket": cricket,
}

if __name__ == "__main__":
    path = G.OUT.parent / "sounds.json"
    js = json.loads(path.read_text(encoding="utf-8"))
    for name, fn in NEW.items():
        G.write(name, fn())
        js[name] = {"sounds": [{"name": f"ohm:{name}"}], "subtitle": f"ohm.som.{name}"}
    path.write_text(json.dumps(js, indent=1), encoding="utf-8")
    print("ok", len(NEW))
