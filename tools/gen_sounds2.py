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


# ------------------------------------------------------------------ 0.7.2 (doc 017): a viagem sem falas
def pluck(f0, d, bright=0.5):
    """Corda dedilhada por harmônicos que se apagam em tempos diferentes (rápido, sem laço por amostra)."""
    tt = t(d)
    x = np.zeros(len(tt))
    for h in range(1, 9):
        x += np.sin(2 * np.pi * f0 * h * (1 + 0.0004 * h * h) * tt) * np.exp(-tt * (1.6 + 1.5 * h)) * bright ** (h - 1)
    return x * np.clip(tt / 0.004, 0, 1)


def road_strings():
    # Cordas dedilhadas suaves em ré menor com nona: um acompanhamento de estrada, sem tema heroico.
    x = np.zeros(int(SR * 6.0))
    notes = [146.8, 220.0, 293.7, 329.6, 293.7, 220.0, 130.8, 196.0, 261.6, 329.6, 293.7, 196.0]
    for i, f in enumerate(notes):
        place(x, pluck(f, 2.4) * (0.42 if i % 6 == 0 else 0.3), 0.05 + i * 0.36)
    return G.reverb(x, 0.4, 0.35)


def tense_strings():
    # Arcos graves que pulsam e aceleram; por cima, uma nota aguda que sobe sem resolver. O jogo corta no contato.
    d = 24.0
    tt = t(d)
    x = np.zeros(len(tt))
    ph = np.cumsum(np.minimum(1.6 + 0.62 * tt, 6.5)) / SR            # pulsos por segundo, crescendo
    pulse = (0.35 + 0.65 * np.exp(-3.2 * (ph % 1.0)))
    for f, g in ((55.0, 0.5), (58.27, 0.32), (82.4, 0.28), (110.0, 0.18)):
        vib = 1 + 0.003 * np.sin(2 * np.pi * 5.1 * tt + f)
        p2 = 2 * np.pi * np.cumsum(f * vib) / SR
        saw = sum(np.sin(p2 * h) / h for h in range(1, 7))
        x += saw * g
    x = band(x, 40, 1400) * pulse * np.clip(0.4 + tt / 6, 0, 1)
    f = 440 * 2 ** (np.minimum(tt, 9) / 9 * 1.1)
    p3 = 2 * np.pi * np.cumsum(f * (1 + 0.004 * np.sin(2 * np.pi * 6 * tt))) / SR
    x += (np.sin(p3) + 0.4 * np.sin(2 * p3)) * 0.16 * np.clip((tt - 1.0) / 5, 0, 1)
    return x * np.clip(tt / 0.25, 0, 1) * np.clip((d - tt) / 1.0, 0, 1) * 0.6


def bird_call():
    x = np.zeros(int(SR * 1.2))
    for k, (f, at) in enumerate(((2600, 0.02), (3100, 0.17), (2450, 0.42), (2900, 0.55))):
        d = 0.11
        tt = t(d)
        ff = f + 500 * np.sin(np.pi * tt / d)
        place(x, np.sin(2 * np.pi * np.cumsum(ff) / SR) * env(len(tt), 0.015, 0.05) * 0.32, at)
    return G.reverb(x, 0.5, 0.3)


def birds_flee():
    # Um bando deixa a copa: dezenas de batidas de asa fora de fase, folhas, três gritos curtos.
    x = np.zeros(int(SR * 2.6))
    for i in range(70):
        at = 0.02 + abs(rng.normal(0, 0.55))
        d = 0.05 + rng.random() * 0.03
        flap = band(noise(d), 250 + rng.random() * 300, 2600) * np.hanning(int(SR * d))[: int(SR * d)]
        place(x, flap * 0.35 * np.exp(-at * 0.9), at)
    place(x, band(noise(1.4), 2500, 8000) * env(int(SR * 1.4), 0.05, 1.0) * 0.10, 0.0)
    for f, at in ((1900, 0.08), (2200, 0.30), (1750, 0.62)):
        d = 0.13
        tt = t(d)
        place(x, np.sign(np.sin(2 * np.pi * (f - 2200 * tt) * tt)) * env(len(tt), 0.01, 0.06) * 0.10, at)
    return x


def high_wind():
    d = 5.0
    tt = t(d)
    n = noise(d)
    x = band(n, 180, 700) * (0.6 + 0.4 * np.sin(2 * np.pi * 0.31 * tt)) + band(n, 900, 1500) * 0.25 * (0.5 + 0.5 * np.sin(2 * np.pi * 0.47 * tt + 1))
    return x * env(len(tt), 0.35, 1.2) * 0.8


def city_murmur():
    # 0.9.0: vozes sem palavra, longe: ruído em formantes de vogal, em sílabas de tamanhos diferentes, e louça ao fundo.
    d = 8.0
    out = np.zeros(int(SR * d))
    for k in range(46):
        n = 0.10 + rng.random() * 0.16
        f1, f2 = rng.choice([(420, 1100), (560, 950), (330, 1900), (480, 1500)])
        s = band(noise(n), f1 * 0.85, f1 * 1.15) + 0.5 * band(noise(n), f2 * 0.9, f2 * 1.1)
        tt = t(n)
        s *= 0.6 + 0.4 * np.sign(np.sin(2 * np.pi * (95 + rng.random() * 110) * tt))
        place(out, s * env(len(s), 0.03, 0.06) * (0.15 + 0.35 * rng.random()), rng.random() * (d - 0.4))
    for k in range(5):
        c = crack(0.10, 1800, 4200) * 0.10
        place(out, c, rng.random() * (d - 0.3))
    return band(out, 150, 2600) * env(len(out), 0.9, 1.4) * 0.8


def support_ready():
    """Abertura do apoio (0.9.1): um fio de lâmina saindo da bainha, curto e seco, sem nota musical."""
    d = 0.42
    out = band(noise(d), 3200, 9000) * env(int(SR * d), 0.03, 0.10) * 0.35
    n = len(out)
    tt = t(d)[:n]
    for f, a, dec in ((2480, 0.30, 0.10), (3910, 0.22, 0.07), (5630, 0.12, 0.05)):
        out[:n] += a * np.sin(2 * np.pi * f * tt) * np.exp(-tt / dec)
    return out * 0.8


def balanco(d, lo, hi, peso=0.0, assobio=0.0, dois=0.0):
    """0.10.1: o ar cortado por uma arma. d: duração; lo/hi: faixa (lâmina fina é alta e estreita); peso: corpo grave;
    assobio: fio que canta; dois: atraso da segunda lâmina."""
    x = np.zeros(int(SR * (d + dois + 0.05)))
    n = int(SR * d)
    tt = t(d)[:n]
    w = band(noise(d), lo, hi)[:n] * np.sin(np.pi * tt / d) ** 3
    if peso:
        w += peso * np.sin(2 * np.pi * (95 - 40 * tt / d) * tt) * np.sin(np.pi * tt / d) ** 2
    if assobio:
        w += assobio * np.sin(2 * np.pi * np.cumsum(hi * (0.45 + 0.2 * np.sin(np.pi * tt / d))) / SR) * np.sin(np.pi * tt / d) ** 4
    place(x, w, 0)
    if dois:
        place(x, w * 0.8, dois)
    return x * 0.8


def impacto(d, corpo, notas=(), estalo=0.5, faixa=(900, 5200), cauda=0.08):
    """O contato. corpo: frequência do baque; notas: (Hz, força) do material, fora de harmonia para não virar sino."""
    n = int(SR * d)
    tt = t(d)[:n]
    x = np.zeros(n)
    place(x, thump(corpo, min(d, 0.35), 0.5, 0.35), 0)
    place(x, crack(0.09, *faixa) * estalo, 0)
    for f, a in notas:
        x += a * np.sin(2 * np.pi * f * tt) * np.exp(-tt / cauda)
    return x * 0.85


def laminas_cruzam():
    # Mergulho: as duas adagas raspam uma na outra na saída. Só toca no acerto.
    x = np.zeros(int(SR * 0.5))
    place(x, band(noise(0.16), 3000, 9500) * env(int(SR * 0.16), 0.02, 0.10) * 0.6, 0)
    place(x, impacto(0.35, 210, ((2730, 0.35), (4120, 0.25), (6350, 0.14)), 0.4, cauda=0.06), 0.09)
    return x


def martelo_eco():
    # Reverberação: a segunda batida vem de dentro do chão, sem estalo.
    x = np.zeros(int(SR * 1.1))
    place(x, thump(48, 0.8, 0.4, 0.15), 0)
    return band(G.reverb(x, 0.5, 0.4), 28, 420)


def lente_feixe():
    # Refração: o vidro estica e recolhe.
    d = 0.6
    tt = t(d)
    f = 900 + 900 * np.sin(np.pi * np.minimum(1, tt / 0.45))
    x = np.sin(2 * np.pi * np.cumsum(f) / SR) * 0.22 + np.sin(2 * np.pi * np.cumsum(f * 1.51) / SR) * 0.12
    return (x + band(noise(d), 4000, 9000) * 0.10) * env(len(tt), 0.05, 0.35)


def onda_volta():
    # Outra Margem: a mesma passagem de ar, ao contrário.
    x = balanco(0.42, 350, 2400, 0.15, 0.10)[::-1].copy()
    return x * env(len(x), 0.03, 0.08)


# ---------------------------------------------------------------- 0.10.4 (doc 026): cada arma física com a própria matéria
def modos(d, notas, bate=0.0):
    """Peça que soa: (Hz, força, cauda em s). Cada modo entra com um toque de altura que cai, como metal batido de verdade."""
    tt = t(d)
    x = np.zeros(len(tt))
    for f, a, c in notas:
        fase = 2 * np.pi * (f * tt + f * 0.012 * 0.02 * (1 - np.exp(-tt / 0.02)))
        x += a * np.sin(fase) * np.exp(-tt / c)
        if bate: x += a * 0.6 * np.sin(fase * (1 + bate)) * np.exp(-tt / c)
    return x * np.minimum(1, tt / 0.0015)


def graos(d, n, lo, hi, ate, id=1):
    """Lascas, areia, fibra: estalos curtos espalhados depois do contato, cada vez mais fracos."""
    r = np.random.default_rng(id)
    x = np.zeros(int(SR * d))
    for q in np.sort(r.random(n) ** 1.6) * ate:
        k = 0.006 + 0.014 * r.random()
        place(x, band(noise(k + 0.02), lo, hi) * env(int(SR * (k + 0.02)), 0.001, k) * (1 - q / ate * 0.8), q)
    return x


def ar_arma(d, lo, hi, pico=0.5, peso=0.0, canta=(), corpo=()):
    """A passagem da arma. O ar abre a faixa até o instante do contato ({pico}) e fecha depressa; canta: (Hz, força) do fio ou do
    vazado; corpo: modos da própria arma flexionando, bem baixos."""
    n = int(SR * d)
    tt = t(d)[:n]
    k = np.clip(tt / (d * pico), 0, 1) ** 2 * np.clip((d - tt) / (d * (1 - pico)), 0, 1) ** 1.4
    agudo, grave = band(noise(d), (lo + hi) / 2, hi)[:n], band(noise(d), lo, (lo + hi) / 2)[:n]
    w = agudo * k ** 1.5 + grave * k * 0.9
    if peso: w = w + peso * np.sin(2 * np.pi * np.cumsum(62 + 55 * k) / SR) * k
    for f, a in canta: w = w + a * np.sin(2 * np.pi * np.cumsum(f * (0.86 + 0.2 * k)) / SR) * k ** 2
    x = np.zeros(int(SR * (d + 0.18)))
    place(x, w, 0)
    if corpo: place(x, modos(0.18, corpo), d * pico)
    return x * 0.8


def toque(d, grave, notas, estalo=(0.5, 900, 5200), lascas=None, sala=0.0, bate=0.0):
    """O contato em três tempos: estalo, peso e a matéria que fica soando."""
    x = np.zeros(int(SR * d))
    place(x, crack(0.05, estalo[1], estalo[2]) * estalo[0], 0)
    place(x, thump(grave, min(d, 0.40), 0.45, 0.25), 0.004)
    place(x, modos(d - 0.01, notas, bate), 0.006)
    if lascas: place(x, graos(d, *lascas), 0.012)
    return G.reverb(x, 0.3, sala) if sala else x


def junta(*partes):
    d = max(at + len(p) / SR for p, at in partes)
    x = np.zeros(int(SR * d) + 1)
    for p, at in partes: place(x, p, at)
    return x


def par(x, atraso, tom=1.12):
    """Segunda lâmina: a mesma peça um pouco mais aguda e baixa, sem dobrar o volume."""
    y = np.interp(np.arange(0, len(x) - 1, tom), np.arange(len(x)), x)
    return junta((x * 0.75, 0), (y * 0.5, atraso))


ARMAS = {
    # fio fino com inscrição que responde
    "golpe_espada_viagem": lambda: ar_arma(0.28, 900, 5200, 0.55, 0, ((2350, 0.05),), ((1870, 0.05, 0.10),)),
    "impacto_espada_viagem": lambda: toque(0.46, 140, ((1870, 0.20, 0.16), (3110, 0.12, 0.10), (4630, 0.06, 0.06)), (0.65, 1400, 7200), bate=0.004),
    # madeira seca no ar, batida oca no corpo
    "golpe_espada_treino": lambda: ar_arma(0.24, 380, 2300, 0.5, 0.05, (), ((410, 0.10, 0.03),)),
    "impacto_espada_treino": lambda: toque(0.28, 175, ((410, 0.42, 0.045), (655, 0.26, 0.035), (1080, 0.10, 0.02)), (0.45, 500, 2600), (7, 900, 3200, 0.10, 3)),
    # ar estreito, haste que flexiona, ponta de metal
    "golpe_lanca_patrulha": lambda: ar_arma(0.21, 1300, 3900, 0.62, 0, (), ((128, 0.30, 0.05), (212, 0.16, 0.04))),
    "impacto_lanca_patrulha": lambda: toque(0.34, 165, ((2650, 0.20, 0.07), (3980, 0.09, 0.05), (230, 0.22, 0.05)), (0.75, 1800, 5200)),
    # dois timbres curtos
    "golpe_dentes_vau": lambda: par(ar_arma(0.13, 2200, 8200, 0.5, 0, ((3900, 0.04),)), 0.065),
    "impacto_dentes_vau": lambda: par(toque(0.17, 250, ((3350, 0.20, 0.035), (4980, 0.11, 0.025)), (0.7, 2600, 9000)), 0.045),
    # pedra grave, sino depois
    "golpe_decima_batida": lambda: ar_arma(0.62, 60, 720, 0.62, 0.75, (), ((174, 0.10, 0.16),)),
    "impacto_decima_batida": lambda: junta((toque(0.75, 46, ((92, 0.45, 0.14),), (0.55, 160, 1500), (16, 240, 1900, 0.32, 5)), 0), (modos(0.9, ((174, 0.30, 0.32), (263, 0.20, 0.24), (417, 0.10, 0.16)), 0.006), 0.07)),
    # vidro molhado e estalo de pressão
    "golpe_farol_submerso": lambda: ar_arma(0.33, 1000, 5600, 0.6, 0.05, ((1480, 0.09), (2235, 0.05)), ((1480, 0.06, 0.12),)),
    "impacto_farol_submerso": lambda: junta((toque(0.50, 150, ((1480, 0.24, 0.17), (2790, 0.18, 0.13), (4370, 0.09, 0.08)), (0.5, 2600, 9000), bate=0.007), 0), (band(noise(0.10), 300, 1400) * env(int(SR * 0.10), 0.02, 0.06) * 0.5, 0.03)),
    # assobio longo; a volta (onda_volta) é o inverso dele
    "golpe_horizonte_partido": lambda: ar_arma(0.38, 1100, 6400, 0.45, 0, ((2210, 0.12), (3330, 0.05))),
    "impacto_horizonte_partido": lambda: toque(0.38, 170, ((2210, 0.20, 0.13), (3470, 0.13, 0.09), (5200, 0.05, 0.05)), (0.7, 1800, 7800), bate=0.003),
    # latão que encaixa: dois toques secos e uma nota limpa
    "golpe_fio_vigilia": lambda: ar_arma(0.28, 1200, 5000, 0.55, 0.04, ((1540, 0.06),)),
    "impacto_fio_vigilia": lambda: junta((toque(0.42, 130, ((1540, 0.24, 0.15), (2630, 0.14, 0.10)), (0.6, 1200, 6000)), 0), (modos(0.12, ((980, 0.30, 0.02), (2050, 0.18, 0.015))), 0.045)),
    # ar grave e choque de laje
    "golpe_costela_acude": lambda: ar_arma(0.55, 90, 1100, 0.6, 0.55, (), ((118, 0.16, 0.10),)),
    "impacto_costela_acude": lambda: toque(0.66, 62, ((205, 0.34, 0.10), (310, 0.24, 0.08), (505, 0.12, 0.05)), (0.7, 260, 2600), (18, 500, 3600, 0.30, 9), 0.10),
    # cobre ressoante e o toque do anel
    "golpe_lua_cobre": lambda: ar_arma(0.46, 420, 2900, 0.55, 0.12, ((730, 0.10), (1190, 0.05))),
    "impacto_lua_cobre": lambda: junta((toque(0.62, 112, ((730, 0.28, 0.24), (1190, 0.20, 0.18), (1960, 0.10, 0.10)), (0.5, 900, 5200), bate=0.008), 0), (modos(0.25, ((2540, 0.13, 0.08), (3820, 0.07, 0.05))), 0.10)),
    # couro nos leves; a prensa toca no fecho
    "golpe_punhos_fundidor": lambda: ar_arma(0.15, 220, 1500, 0.5, 0.30),
    "impacto_punhos_fundidor": lambda: toque(0.30, 92, ((280, 0.26, 0.035), (410, 0.16, 0.05)), (0.75, 300, 2200)),
    "prensa": lambda: junta((toque(0.55, 66, ((410, 0.30, 0.13), (655, 0.20, 0.10), (1310, 0.10, 0.06)), (0.7, 400, 4200)), 0), (toque(0.35, 80, ((655, 0.20, 0.08),), (0.5, 600, 4800)), 0.06)),
    "latao_encaixe": lambda: junta((modos(0.10, ((980, 0.5, 0.018), (2050, 0.3, 0.012))), 0), (modos(0.34, ((1540, 0.35, 0.10), (2630, 0.2, 0.07)), 0.005), 0.05)),
    "laje_arrasto": lambda: band(noise(0.55), 140, 1500) * env(int(SR * 0.55), 0.12, 0.25)[: len(t(0.55))] * 0.6 + graos(0.55, 26, 400, 3000, 0.45, 12)[: len(t(0.55))] * 0.7,
    "anel_cobre": lambda: par(modos(0.55, ((2540, 0.30, 0.14), (3820, 0.18, 0.10), (730, 0.16, 0.16)), 0.006), 0.13, 1.03),
    # armas de treino: mesma passagem, matéria da Guilda
    "golpe_adagas_treino": lambda: par(ar_arma(0.13, 900, 4200, 0.5), 0.065), "impacto_adagas_treino": lambda: par(toque(0.16, 230, ((900, 0.30, 0.025), (1500, 0.14, 0.018)), (0.5, 900, 4200)), 0.045),
    "golpe_martelo_pratica": lambda: ar_arma(0.58, 80, 800, 0.62, 0.5), "impacto_martelo_pratica": lambda: toque(0.45, 64, ((150, 0.40, 0.07), (240, 0.24, 0.05)), (0.5, 250, 1500), (10, 400, 1800, 0.18, 21)),
    "golpe_montante_treino": lambda: ar_arma(0.52, 140, 1300, 0.6, 0.35), "impacto_montante_treino": lambda: toque(0.44, 82, ((330, 0.30, 0.07), (560, 0.18, 0.06), (1270, 0.10, 0.08)), (0.6, 350, 2800)),
    "golpe_lamina_treino": lambda: ar_arma(0.34, 700, 3900, 0.45), "impacto_lamina_treino": lambda: toque(0.26, 180, ((760, 0.26, 0.04), (1230, 0.16, 0.03)), (0.55, 800, 3800)),
    "golpe_foice_treino": lambda: ar_arma(0.44, 380, 2400, 0.55, 0.10), "impacto_foice_treino": lambda: toque(0.34, 125, ((520, 0.26, 0.06), (1420, 0.14, 0.07)), (0.5, 600, 3400)),
    "golpe_manoplas_treino": lambda: ar_arma(0.14, 200, 1100, 0.5, 0.25), "impacto_manoplas_treino": lambda: toque(0.20, 98, ((210, 0.24, 0.03),), (0.7, 200, 1400)),
    # colossais: mais massa e mais tempo, não mais volume
    "golpe_decima_batida_colossal": lambda: ar_arma(0.86, 40, 560, 0.66, 0.95, (), ((131, 0.14, 0.22),)),
    "impacto_decima_batida_colossal": lambda: junta((toque(1.0, 36, ((69, 0.55, 0.20),), (0.55, 120, 1200), (26, 180, 1600, 0.45, 31), 0.12), 0), (modos(1.3, ((131, 0.34, 0.48), (197, 0.22, 0.36), (313, 0.10, 0.22)), 0.006), 0.10)),
    "golpe_costela_acude_colossal": lambda: ar_arma(0.80, 60, 820, 0.64, 0.80, (), ((88, 0.20, 0.16),)),
    "impacto_costela_acude_colossal": lambda: junta((toque(0.9, 48, ((155, 0.38, 0.15), (236, 0.26, 0.11)), (0.7, 200, 2100), (28, 380, 3000, 0.45, 33), 0.12), 0), (modos(0.10, ((880, 0.18, 0.012),)), 0.12), (modos(0.10, ((840, 0.13, 0.012),)), 0.17)),
    "golpe_lua_cobre_colossal": lambda: ar_arma(0.70, 260, 2100, 0.58, 0.28, ((520, 0.12), (850, 0.06))),
    "impacto_lua_cobre_colossal": lambda: junta((toque(0.95, 84, ((520, 0.32, 0.36), (850, 0.22, 0.26), (1400, 0.10, 0.15)), (0.5, 600, 4200), bate=0.008), 0), (modos(0.40, ((1810, 0.16, 0.12), (2720, 0.09, 0.08))), 0.14)),
    # arco: madeira que tensiona, corda, ponta que entra. Três sons separados
    "arco_tensao": lambda: graos(0.70, 22, 260, 1500, 0.62, 41)[: len(t(0.70))] * 0.7 + modos(0.70, ((96, 0.20, 0.30), (143, 0.12, 0.25))) * np.minimum(1, t(0.70) / 0.3),
    "golpe_arco_mata": lambda: junta((modos(0.30, ((196, 0.55, 0.07), (392, 0.28, 0.05), (588, 0.12, 0.03)), 0.01), 0), (ar_arma(0.22, 1500, 6500, 0.25), 0.02)),
    "impacto_arco_mata": lambda: toque(0.26, 190, ((520, 0.30, 0.035), (860, 0.18, 0.025)), (0.75, 1400, 5600), (6, 900, 3800, 0.08, 43)),
    "arco_fenda": lambda: junta((toque(0.34, 150, ((610, 0.34, 0.05), (1330, 0.20, 0.04)), (0.9, 1100, 7000), (16, 1200, 6200, 0.20, 45)), 0), (crack(0.10, 700, 4200) * 0.7, 0.05)),
    # Aethr com arma física (os três catalisadores não ganham camada nenhuma)
    "aethr_eixo": lambda: G.reverb(junta((crack(0.05, 3200, 9800) * 0.6, 0), (modos(0.36, ((2960, 0.30, 0.06), (4410, 0.22, 0.05), (6230, 0.12, 0.03)), 0.009), 0.01)), 0.2, 0.15),
    "aethr_peso": lambda: junta((thump(44, 0.55, 0.35, 0.10), 0), (modos(0.8, ((88, 0.40, 0.25), (132, 0.20, 0.20)), 0.01), 0.02)),
    "aethr_ancora": lambda: G.reverb(modos(0.7, ((587, 0.30, 0.20), (880, 0.18, 0.16), (1318, 0.08, 0.12)), 0.004), 0.3, 0.2),
    "aethr_retorno": lambda: G.reverb(np.sin(2 * np.pi * np.cumsum(587 * (1 + 0.5 * np.clip(t(0.42) / 0.25, 0, 1) ** 2)) / SR) * env(len(t(0.42)), 0.16, 0.18) * 0.5 + band(noise(0.42), 700, 4200) * env(len(t(0.42)), 0.20, 0.12) * 0.35, 0.3, 0.2),
    # 0.10.5 (doc 027): cada Manifestação tem matéria própria. Aethr é vidro e massa, Orun é brasa, água e raiz, Nhar é fibra e placa
    "aethr_corte": lambda: G.reverb(junta((ar_arma(0.30, 2200, 9500, 0.35, 0, ((2960, 0.12), (4410, 0.07))), 0), (crack(0.05, 3600, 10000) * 0.7, 0.05), (modos(0.40, ((1480, 0.22, 0.12), (2960, 0.18, 0.09), (4410, 0.09, 0.05)), 0.008), 0.06)), 0.25, 0.16),
    "aethr_poco": lambda: G.reverb(junta((np.sin(2 * np.pi * np.cumsum(150 * np.exp(-t(0.6) * 3.2) + 38) / SR) * env(len(t(0.6)), 0.05, 0.25) * 0.7, 0), (band(noise(0.45), 90, 900)[::-1] * env(int(SR * 0.45), 0.30, 0.10)[: len(t(0.45))] * 0.4, 0), (modos(0.6, ((66, 0.35, 0.25), (99, 0.18, 0.2)), 0.01), 0.30)), 0.3, 0.18),
    "orun_brasa": lambda: junta((band(noise(0.55), 180, 1500) * env(int(SR * 0.55), 0.08, 0.30)[: len(t(0.55))] * 0.55, 0), (graos(0.55, 24, 900, 5200, 0.45, 61)[: len(t(0.55))] * 0.6, 0), (modos(0.35, ((220, 0.22, 0.12), (330, 0.12, 0.10))), 0.04)),
    "orun_acende": lambda: junta((thump(88, 0.30, 0.45, 0.25) * 0.8, 0), (band(noise(0.42), 260, 3400) * env(int(SR * 0.42), 0.02, 0.28)[: len(t(0.42))] * 0.6, 0.01), (graos(0.40, 20, 1200, 6500, 0.30, 63)[: len(t(0.40))] * 0.6, 0.03)),
    "orun_raiz": lambda: junta((graos(0.60, 34, 220, 1700, 0.42, 65)[: len(t(0.60))] * 0.9, 0), (modos(0.55, ((131, 0.30, 0.14), (196, 0.20, 0.12), (262, 0.10, 0.09)), 0.02), 0.06), (band(noise(0.30), 1600, 5200) * env(int(SR * 0.30), 0.10, 0.12)[: len(t(0.30))] * 0.22, 0.16)),
    "orun_vapor": lambda: G.reverb(junta((thump(58, 0.45, 0.4, 0.2) * 0.7, 0), (band(noise(0.95), 1100, 7200) * env(int(SR * 0.95), 0.05, 0.60)[: len(t(0.95))] * 0.55, 0.02), (modos(0.6, ((392, 0.10, 0.22), (588, 0.06, 0.18)), 0.01), 0.10)), 0.35, 0.18),
    "nhar_garra": lambda: junta((ar_arma(0.24, 500, 3400, 0.45, 0.25), 0), (toque(0.26, 105, ((310, 0.26, 0.04), (470, 0.16, 0.03)), (0.7, 700, 3800), (8, 800, 3600, 0.10, 67)), 0.07)),
    "nhar_fibra": lambda: junta((graos(0.36, 18, 180, 900, 0.30, 69)[: len(t(0.36))] * 0.8, 0), (np.sin(2 * np.pi * np.cumsum(70 + 160 * np.clip(t(0.34) / 0.30, 0, 1) ** 2) / SR) * env(len(t(0.34)), 0.18, 0.08) * 0.45, 0), (thump(120, 0.16, 0.5, 0.3) * 0.5, 0.28)),
    "nhar_placa": lambda: junta(*[(toque(0.16, 150 - 18 * i, ((540 - 60 * i, 0.30, 0.03), (900 - 90 * i, 0.16, 0.02)), (0.6, 600, 3600)) * (0.7 + 0.1 * i), 0.055 * i) for i in range(4)]),
    "nhar_muda": lambda: G.reverb(junta((graos(0.32, 26, 300, 2600, 0.26, 71)[: len(t(0.32))] * 0.9, 0), (crack(0.12, 400, 4200) * 0.9, 0.24), (thump(52, 0.50, 0.4, 0.25), 0.25), (modos(0.7, ((98, 0.26, 0.25), (147, 0.18, 0.2), (233, 0.08, 0.14)), 0.008), 0.27)), 0.25, 0.16),
    "laminas_cruzam": laminas_cruzam, "martelo_eco": martelo_eco, "lente_feixe": lente_feixe, "onda_volta": onda_volta,
}

# ---------------------------------------------------------------- 0.10.3 (doc 025): vidro e papel
def vidro(f0, d, brilho=1.0, cauda=0.18, bate=0.004):
    """Vidro tocado: modos de uma peça livre, fora de harmonia, com dois tons vizinhos que batem."""
    tt = t(d)
    x = np.zeros(len(tt))
    for k, (m, a) in enumerate(((1, 1.0), (2.76, 0.62), (5.40, 0.34), (8.93, 0.16))):
        f = f0 * m
        if f > 11000:
            continue
        dec = np.exp(-tt / (cauda / (1 + 0.55 * k)))
        x += a * (brilho ** k) * (np.sin(2 * np.pi * f * tt) + 0.5 * np.sin(2 * np.pi * f * (1 + bate) * tt)) * dec
    x[: int(SR * 0.002)] *= np.linspace(0, 1, int(SR * 0.002))
    return x * 0.5


def cacos(d, n, lo=2300, hi=6200, ate=0.35):
    x = np.zeros(int(SR * d))
    for _ in range(n):
        at = ate * rng.random() ** 1.7
        place(x, vidro(lo + (hi - lo) * rng.random(), 0.22, 0.7, 0.03 + 0.05 * rng.random()) * (0.55 - 0.9 * at if at < 0.5 else 0.1), at)
    return x


def papel(d, lo=1100, hi=7600, dobras=5, corpo=0.0):
    """Folha que se move: chiado partido em estalos curtos, como a fibra cedendo."""
    n = int(SR * d)
    tt = t(d)[:n]
    g = np.zeros(n)
    for k in range(dobras):
        c = d * (0.12 + 0.76 * (k + 0.6 * rng.random()) / dobras)
        g += (0.5 + 0.5 * rng.random()) * np.exp(-((tt - c) / (0.012 + 0.02 * rng.random())) ** 2)
    x = band(noise(d), lo, hi)[:n] * (0.22 * np.sin(np.pi * tt / d) ** 1.5 + g)
    if corpo:
        x += corpo * band(noise(d), 130, 520)[:n] * np.sin(np.pi * tt / d) ** 2
    return x


def m_faisca():
    x = np.zeros(int(SR * 0.42))
    place(x, vidro(1480, 0.4, 0.9, 0.10), 0)
    place(x, balanco(0.16, 2600, 8800) * 0.5, 0)
    return x


def m_faisca_contato():
    x = np.zeros(int(SR * 0.6))
    place(x, crack(0.05, 2200, 9500) * 0.9, 0)
    place(x, thump(210, 0.14, 0.5, 0.2) * 0.8, 0)
    place(x, vidro(1960, 0.5, 0.95, 0.09) * 0.8, 0.004)
    place(x, cacos(0.5, 7, ate=0.14), 0.03)
    return x


def m_prisma_preparo():
    # O cristal cresce: tons que sobem e se apertam, com um fio de ar.
    d = 0.75
    tt = t(d)
    x = np.zeros(len(tt))
    for k, f in enumerate((415, 622, 932, 1398)):
        ph = 2 * np.pi * np.cumsum(f * (1 + 0.5 * (tt / d) ** 2)) / SR
        x += np.sin(ph) * np.clip((tt - 0.09 * k) / 0.25, 0, 1) * 0.22 * (0.85 + 0.15 * np.sin(2 * np.pi * (7 + 3 * k) * tt))
    x += band(noise(d), 3500, 9000) * 0.10 * (tt / d) ** 2
    return x * env(len(tt), 0.05, 0.16)


def m_prisma_fixa():
    x = np.zeros(int(SR * 0.7))
    place(x, crack(0.03, 1800, 7000) * 0.5, 0)
    place(x, vidro(1108, 0.65, 0.9, 0.24), 0.002)
    place(x, vidro(1662, 0.5, 0.8, 0.16) * 0.6, 0.05)
    return x


def m_prisma_feixe():
    # Ataque imediato, corpo grave e o segundo trecho um passo depois, meio tom acima: ouve-se a luz dobrar.
    d = 0.95
    x = np.zeros(int(SR * d))
    place(x, thump(120, 0.28, 0.55, 0.2) * 1.0, 0)
    place(x, crack(0.05, 1500, 9000) * 0.7, 0)
    for at, f0, a in ((0.0, 740, 1.0), (0.075, 1108, 0.9)):
        n = d - at
        tt = t(n)
        ph = 2 * np.pi * np.cumsum(f0 * (1.35 - 0.35 * np.minimum(1, tt / 0.09))) / SR
        s = np.sin(ph + 2.2 * np.sin(ph * 2.01) * np.exp(-tt / 0.16)) * np.exp(-tt / 0.17)
        place(x, s * a * 0.6, at)
        place(x, vidro(f0 * 2, min(0.6, n), 0.95, 0.14) * 0.5 * a, at)
    return G.reverb(x, 0.35, 0.18)


def m_prisma_contato():
    x = np.zeros(int(SR * 1.0))
    place(x, thump(82, 0.32, 0.5, 0.35) * 1.25, 0)
    place(x, crack(0.08, 1400, 9000) * 1.0, 0)
    place(x, vidro(1245, 0.7, 1.0, 0.13) * 0.7, 0.003)
    place(x, cacos(0.9, 18, ate=0.42), 0.02)
    return x


def m_prisma_dissipa():
    x = np.zeros(int(SR * 0.8))
    place(x, cacos(0.75, 9, 1700, 3800, 0.4) * 0.8, 0)
    place(x, (vidro(880, 0.6, 0.6, 0.16) * 0.5)[::-1][: int(SR * 0.25)] * 0.4, 0)
    return x


def m_folha():
    x = np.zeros(int(SR * 0.4))
    place(x, papel(0.12, 1400, 7000, 2) * 1.2, 0)
    place(x, balanco(0.28, 1300, 6400, 0.0, 0.05), 0.05)
    return x


def m_folha_corte():
    x = np.zeros(int(SR * 0.42))
    place(x, band(noise(0.07), 2600, 10500) * env(int(SR * 0.07), 0.002, 0.05) * 0.9, 0)
    place(x, thump(190, 0.13, 0.5, 0.3) * 0.9, 0.012)
    place(x, papel(0.26, 1500, 6500, 4) * 0.7, 0.05)
    return x


def m_folha_solta():
    return papel(0.6, 900, 5200, 6) * env(int(SR * 0.6), 0.03, 0.4)


def m_selo_preparo():
    x = np.zeros(int(SR * 0.6))
    place(x, papel(0.5, 700, 5600, 5, 0.25), 0)
    place(x, thump(150, 0.10, 0.4, 0.3) * 0.35, 0)
    return x


def m_selo_escreve():
    # Pena: riscos curtos que apressam e terminam num ponto.
    x = np.zeros(int(SR * 0.62))
    at = 0.0
    for k in range(8):
        dk = 0.075 - 0.005 * k
        s = band(noise(dk), 1900 + 180 * k, 5600 + 250 * k)
        place(x, s * np.sin(np.pi * np.arange(len(s)) / len(s)) ** 0.7 * 0.7, at)
        at += dk * 0.92
    place(x, thump(230, 0.09, 0.4, 0.4) * 0.8, at)
    return x


def m_selo_arma():
    x = np.zeros(int(SR * 0.8))
    for at, f in ((0, 392), (0.05, 587)):
        tt = t(0.7)
        place(x, (np.sin(2 * np.pi * f * tt) + 0.3 * np.sin(2 * np.pi * f * 2.01 * tt)) * np.exp(-tt / 0.18) * 0.5, at)
    place(x, papel(0.2, 1500, 6000, 2) * 0.5, 0)
    return x


def m_selo_fecha():
    # As folhas sobem (0,15 s, três ticks) e o livro bate: a batida cai no tick do contato.
    x = np.zeros(int(SR * 1.0))
    sobe = papel(0.17, 500, 6800, 3, 0.4)
    place(x, sobe * np.linspace(0.3, 1.0, len(sobe)), 0)
    place(x, thump(68, 0.36, 0.45, 0.5) * 1.5, 0.15)
    place(x, crack(0.05, 350, 3200) * 1.1, 0.15)
    place(x, thump(140, 0.16, 0.5, 0.6) * 0.8, 0.152)
    place(x, papel(0.45, 900, 5200, 5) * 0.45, 0.22)
    return G.reverb(x, 0.3, 0.12)


MAGIAS = {"magia_" + f.__name__[2:]: f for f in (
    m_faisca, m_faisca_contato, m_prisma_preparo, m_prisma_fixa, m_prisma_feixe, m_prisma_contato, m_prisma_dissipa,
    m_folha, m_folha_corte, m_folha_solta, m_selo_preparo, m_selo_escreve, m_selo_arma, m_selo_fecha)}

NEW = {
    **ARMAS, **MAGIAS,
    "support_ready": support_ready,
    "city_murmur": city_murmur,
    "road_strings": road_strings, "tense_strings": tense_strings, "bird_call": bird_call,
    "birds_flee": birds_flee, "high_wind": high_wind,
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

# ---------------------------------------------------------------- 0.10.6 (doc 028): uma voz por técnica das trilhas
# Aethr: vidro, massa e tempo invertido. Orun: fogo, água, madeira e vapor. Nhar: fibra, osso e garganta. Supremas têm preparo, corpo e cauda.
def sobe(f0, f1, d, a=0.05, r=0.15, curva=1.6):
    tt = t(d)
    return np.sin(2 * np.pi * np.cumsum(f0 + (f1 - f0) * (tt / d) ** curva) / SR) * env(len(tt), a, r)


def sopro(lo, hi, d, a, r): return band(noise(d), lo, hi) * env(int(SR * d), a, r)[: int(SR * d)]
def volta(x): return x[::-1].copy()


def gota(f, d=0.14):
    tt = t(d)
    return np.sin(2 * np.pi * np.cumsum(f * (1 + 0.9 * (tt / d))) / SR) * np.exp(-tt / 0.035)


def chuva(d, n, lo=520, hi=1500):
    x = np.zeros(int(SR * d) + int(SR * 0.15))
    for _ in range(n): place(x, gota(lo + (hi - lo) * rng.random()) * (0.2 + 0.4 * rng.random()), d * rng.random())
    return x


def rosna(f, d, sobe_=0.0, aspero=27):
    """Garganta grande: dente de serra filtrado, com a aspereza batendo devagar."""
    tt = t(d)
    ph = np.cumsum(f * (1 + sobe_ * np.sin(np.pi * tt / d))) / SR
    x = band(2 * (ph % 1) - 1, f * 0.8, 1300) * (0.6 + 0.4 * np.sin(2 * np.pi * aspero * tt + 2 * np.sin(2 * np.pi * 3 * tt)))
    return (x + 0.35 * band(noise(d), 200, 1500) * np.abs(np.sin(np.pi * aspero * tt))) * env(len(tt), d * 0.25, d * 0.45)


def bate(f=62): return junta((thump(f, 0.16, 0.45, 0.10), 0), (thump(f * 0.82, 0.18, 0.45, 0.08) * 0.7, 0.13))
def osso(f, d=0.12): return toque(d, f * 0.5, ((f, 0.34, 0.022), (f * 1.72, 0.20, 0.016), (f * 2.9, 0.08, 0.010)), (0.6, 900, 4200))


TRILHAS = {
    # Aethr
    "poder_aethr_4": lambda: junta((volta(vidro(1760, 0.24, 0.7, 0.07)) * 0.7, 0), (sopro(1200, 6500, 0.22, 0.03, 0.14) * 0.5, 0.16), (vidro(2350, 0.25, 0.6, 0.06) * 0.5, 0.24)),
    "poder_aethr_5": lambda: junta((sobe(520, 130, 0.36, 0.02, 0.2) * 0.45, 0), (ar_arma(0.34, 700, 4200, 0.4, 0.2, ((1480, 0.08),)), 0.05)),
    "poder_aethr_6": lambda: G.reverb(junta((sobe(294, 880, 0.55, 0.12, 0.3) * 0.32, 0), (sobe(440, 1320, 0.5, 0.15, 0.3) * 0.16, 0.05), (sopro(2400, 8800, 0.5, 0.2, 0.25) * 0.22, 0)), 0.35, 0.2),
    "poder_aethr_7": lambda: junta((modos(0.5, ((1175, 0.22, 0.10), (1760, 0.10, 0.07))), 0), (sobe(220, 55, 0.4, 0.05, 0.12) * 0.5, 0.08), (thump(48, 0.45, 0.3, 0.15) * 0.9, 0.42)),
    "poder_aethr_8": lambda: G.reverb(junta((modos(0.4, ((392, 0.36, 0.13), (784, 0.16, 0.08)), 0.01), 0), (volta(modos(0.32, ((587, 0.26, 0.10), (1175, 0.12, 0.06)))), 0.14)), 0.25, 0.16),
    "poder_aethr_9": lambda: G.reverb(junta(*[(modos(0.5, ((f, 0.24, 0.16), (f * 2, 0.08, 0.10)), 0.004), 0.07 * i) for i, f in enumerate((440, 523, 659, 880))]), 0.35, 0.2),
    "poder_aethr_10": lambda: junta((crack(0.05, 3000, 9800) * 0.6, 0), (vidro(1318, 0.5, 1.0, 0.14) * 0.8, 0.01), (vidro(1976, 0.4, 0.8, 0.10) * 0.5, 0.12)),
    "poder_aethr_11": lambda: junta((modos(0.55, ((110, 0.42, 0.2), (165, 0.20, 0.16)), 0.012), 0), (modos(0.4, ((1318, 0.20, 0.12),), 0.01), 0.22), (thump(56, 0.30, 0.4, 0.1) * 0.6, 0.24)),
    "poder_aethr_12": lambda: junta((modos(0.6, ((330, 0.40, 0.20), (662, 0.24, 0.14), (1325, 0.12, 0.09), (2650, 0.05, 0.05)), 0.006), 0), (sobe(330, 494, 0.35, 0.1, 0.1) * 0.25, 0.08)),
    "poder_aethr_13": lambda: G.reverb(junta((volta(cacos(0.45, 14, 1600, 5200)) * 0.8, 0), *[(vidro(f, 0.8, 0.9, 0.28) * 0.6, 0.34 + 0.13 * i) for i, f in enumerate((784, 988, 1318))], (modos(1.0, ((98, 0.30, 0.4), (147, 0.18, 0.3)), 0.008), 0.34)), 0.5, 0.25),
    "poder_aethr_13_dobra": lambda: G.reverb(junta((vidro(1568, 0.5, 1.0, 0.12), 0), (sobe(700, 2100, 0.16, 0.01, 0.08) * 0.4, 0), (cacos(0.4, 9, ate=0.18) * 0.8, 0.05)), 0.3, 0.18),
    "poder_aethr_14": lambda: G.reverb(junta((graos(1.6, 60, 120, 1300, 1.1, 81) * 0.8, 0), (sobe(34, 92, 2.0, 0.4, 0.5, 1.2) * 0.75, 0), (sobe(68, 277, 1.9, 0.6, 0.4, 2.0) * 0.28, 0.1), (volta(modos(1.4, ((196, 0.3, 0.4), (294, 0.2, 0.3), (587, 0.08, 0.2)))) * 0.7, 0.6)), 0.5, 0.2),
    "poder_aethr_14_queda": lambda: G.reverb(junta((thump(34, 1.1, 0.4, 0.4) * 1.2, 0.06), (crack(0.16, 160, 3000) * 1.0, 0.05), (graos(1.2, 70, 160, 2400, 0.7, 82) * 0.9, 0.08), (cacos(0.8, 16, 1300, 4200, 0.5) * 0.5, 0.10), (modos(1.2, ((65, 0.5, 0.4), (98, 0.3, 0.3)), 0.01), 0.07)), 0.5, 0.2),
    "poder_aethr_15": lambda: G.reverb(junta(*[(modos(1.0, ((f, 0.22, 0.34), (f * 2.01, 0.08, 0.2)), 0.003), 0.11 * i) for i, f in enumerate((659, 988, 784, 1318, 1175))], (sobe(82, 123, 1.1, 0.3, 0.5) * 0.35, 0)), 0.6, 0.28),
    "poder_aethr_15_volta": lambda: G.reverb(junta((volta(modos(0.5, ((659, 0.3, 0.2), (988, 0.2, 0.16), (1318, 0.1, 0.12)))), 0), (crack(0.05, 2600, 9000) * 0.7, 0.48), (vidro(1318, 0.6, 0.9, 0.18) * 0.7, 0.49), (thump(70, 0.3, 0.4, 0.15) * 0.8, 0.48)), 0.4, 0.22),
    # Orun
    "poder_orun_4": lambda: junta(*[((crack(0.04, 1400, 7600) * 0.7 + 0) * (1 - 0.2 * i), 0.12 * i) for i in range(4)], *[(sopro(400, 2600, 0.10, 0.01, 0.08) * 0.4, 0.12 * i) for i in range(4)]),
    "poder_orun_5": lambda: junta((modos(0.35, ((523, 0.20, 0.10), (1570, 0.10, 0.06))), 0), (sopro(2400, 9500, 0.75, 0.03, 0.6) * 0.75, 0.10), (chuva(0.4, 7, 300, 700) * 0.6, 0.12)),
    "poder_orun_6": lambda: junta((toque(0.16, 160, ((330, 0.3, 0.03),), (0.4, 400, 2200)), 0), (graos(0.45, 18, 320, 2100, 0.36, 83) * 0.6, 0.06), (sobe(196, 392, 0.4, 0.15, 0.2) * 0.22, 0.10)),
    "poder_orun_7": lambda: junta((graos(0.55, 40, 180, 1500, 0.42, 84) * 0.9, 0), *[(toque(0.15, 130 - 10 * i, ((240 + 50 * i, 0.34, 0.03),), (0.5, 300, 1900)), 0.10 + 0.09 * i) for i in range(4)]),
    "poder_orun_7_racha": lambda: junta((crack(0.12, 260, 3200) * 1.0, 0), (toque(0.4, 88, ((210, 0.4, 0.06), (365, 0.2, 0.04)), (0.8, 300, 2800), (22, 500, 3000, 0.24, 85)), 0.01)),
    "poder_orun_8": lambda: G.reverb(junta((sopro(500, 3000, 0.30, 0.08, 0.2) * 0.4, 0), (chuva(0.7, 26), 0.10), (modos(0.7, ((880, 0.08, 0.2), (1318, 0.05, 0.16)), 0.003), 0.1)), 0.3, 0.18),
    "poder_orun_9": lambda: junta((thump(74, 0.30, 0.5, 0.3) * 0.9, 0), (sopro(700, 6400, 0.55, 0.015, 0.45) * 0.85, 0.01)),
    "poder_orun_10": lambda: junta((ar_arma(0.40, 260, 3000, 0.4, 0.3), 0), (sopro(180, 1300, 0.6, 0.12, 0.35) * 0.6, 0.10), (graos(0.6, 34, 1100, 6400, 0.5, 86) * 0.6, 0.14)),
    "poder_orun_11": lambda: junta((graos(0.75, 44, 200, 1500, 0.62, 87) * 0.85, 0), *[(modos(0.4, ((f, 0.24, 0.12),), 0.008), 0.12 + 0.12 * i) for i, f in enumerate((147, 196, 247, 294))]),
    "poder_orun_12": lambda: junta((sobe(900, 2600, 0.8, 0.3, 0.1) * 0.10, 0), (sopro(1500, 7800, 0.8, 0.6, 0.1) * 0.55, 0), (sobe(48, 120, 0.8, 0.3, 0.1) * 0.5, 0), (modos(0.10, ((1200, 0.3, 0.02),)), 0.76)),
    "poder_orun_12_solta": lambda: G.reverb(junta((thump(50, 0.7, 0.45, 0.4) * 1.1, 0), (sopro(500, 8800, 0.95, 0.01, 0.8) * 0.95, 0.005), (sobe(1900, 700, 0.5, 0.02, 0.4) * 0.10, 0.02)), 0.35, 0.16),
    "poder_orun_13": lambda: G.reverb(junta((sopro(120, 1500, 1.3, 0.7, 0.5) * 0.8, 0), (graos(1.2, 50, 900, 6000, 1.0, 88) * 0.6, 0.1), *[(modos(1.0, ((f, 0.26, 0.35), (f * 2, 0.10, 0.22)), 0.006), 0.42 + 0.08 * i) for i, f in enumerate((131, 196, 262, 330))]), 0.5, 0.2),
    "poder_orun_13_impacto": lambda: G.reverb(junta((thump(52, 0.6, 0.45, 0.4) * 1.1, 0), (sopro(200, 4200, 0.8, 0.01, 0.65) * 0.8, 0.01), (graos(0.8, 44, 1200, 7000, 0.6, 89) * 0.7, 0.04), (modos(0.6, ((196, 0.3, 0.2), (294, 0.2, 0.16)), 0.008), 0.02)), 0.4, 0.18),
    "poder_orun_14": lambda: G.reverb(junta((graos(1.6, 100, 110, 1300, 1.3, 90) * 1.0, 0), *[(toque(0.35, 70 - 3 * i, ((165 + 24 * i, 0.4, 0.08),), (0.6, 220, 1700)), 0.12 + 0.15 * i) for i in range(6)], (sopro(1800, 6800, 1.0, 0.5, 0.45) * 0.28, 0.6), (modos(1.4, ((98, 0.26, 0.5), (147, 0.18, 0.4)), 0.01), 0.3)), 0.5, 0.22),
    "poder_orun_15": lambda: G.reverb(junta((sopro(90, 900, 1.9, 0.8, 0.9) * 1.1, 0), (sopro(900, 6800, 1.6, 0.8, 0.7) * 0.6, 0.25), (chuva(1.4, 30), 0.5), (sobe(42, 84, 1.2, 0.5, 0.3) * 0.7, 0), (graos(1.0, 30, 1000, 5200, 0.8, 91) * 0.45, 0.8)), 0.5, 0.2),
    # Nhar
    "poder_nhar_4": lambda: junta(*[(ar_arma(0.13, 900, 5200, 0.4, 0.1) * 0.8, 0.045 * i) for i in range(3)], (rosna(92, 0.22) * 0.5, 0)),
    "poder_nhar_5": lambda: junta((graos(0.55, 30, 160, 900, 0.5, 92) * 0.8, 0), (sobe(62, 196, 0.6, 0.35, 0.06, 1.3) * 0.5, 0)),
    "poder_nhar_6": lambda: junta(*[(osso(760 - 70 * i) * (0.5 + 0.12 * i), 0.045 * i) for i in range(5)]),
    "poder_nhar_7": lambda: junta((sopro(700, 5200, 0.38, 0.22, 0.05) * 0.8, 0), (graos(0.36, 40, 500, 3800, 0.32, 93) * 0.8, 0), (crack(0.08, 500, 4200) * 0.8, 0.34), (thump(95, 0.2, 0.5, 0.3) * 0.6, 0.35)),
    "poder_nhar_8": lambda: junta((rosna(78, 0.34, 0.5) * 0.9, 0), (thump(80, 0.2, 0.5, 0.4), 0.12), (ar_arma(0.26, 300, 2600, 0.3, 0.3), 0.12)),
    "poder_nhar_9": lambda: junta((thump(58, 0.35, 0.4, 0.4), 0), (thump(54, 0.4, 0.4, 0.4), 0.13), (osso(420, 0.2), 0.14), (graos(0.4, 24, 260, 1900, 0.3, 94) * 0.6, 0.15)),
    "poder_nhar_10": lambda: junta((bate(66), 0), (bate(74) * 1.1, 0.36)),
    "poder_nhar_11": lambda: junta((osso(520), 0), (osso(430), 0.06), (graos(0.4, 24, 170, 900, 0.36, 95) * 0.7, 0.08), (sobe(70, 130, 0.4, 0.2, 0.05) * 0.35, 0.08)),
    "poder_nhar_12": lambda: junta((graos(0.30, 24, 500, 3200, 0.26, 96) * 0.8, 0), (osso(600), 0.12), (volta(osso(480, 0.18)), 0.22), (rosna(110, 0.26) * 0.45, 0.2)),
    "poder_nhar_13": lambda: G.reverb(junta((rosna(48, 0.5, 0.2, 19) * 0.7, 0), (rosna(72, 1.1, 0.8, 31) * 1.3, 0.40), (rosna(109, 1.0, 0.7, 37) * 0.6, 0.44), (thump(46, 0.5, 0.4, 0.3) * 0.8, 0.42), (bate(60), 0.05)), 0.5, 0.22),
    "poder_nhar_13_fecho": lambda: G.reverb(junta((crack(0.10, 300, 5200) * 1.1, 0), (osso(300, 0.3) * 1.2, 0), (osso(240, 0.3) * 1.1, 0.03), (thump(50, 0.6, 0.45, 0.4) * 1.1, 0.01), (rosna(66, 0.6, 0.3, 29) * 0.8, 0.08)), 0.4, 0.18),
    "poder_nhar_14": lambda: G.reverb(junta(*[(osso(420 - 42 * i, 0.22) * (0.7 + 0.1 * i), 0.10 + 0.09 * i) for i in range(6)], (thump(42, 0.8, 0.35, 0.3) * 1.1, 0.62), (graos(0.8, 46, 180, 1500, 0.6, 97) * 0.8, 0.05), (modos(1.0, ((82, 0.4, 0.35), (123, 0.24, 0.28)), 0.012), 0.62)), 0.45, 0.2),
    "poder_nhar_14_racha": lambda: junta((crack(0.14, 240, 3600) * 1.0, 0), (toque(0.5, 70, ((280, 0.4, 0.06), (470, 0.22, 0.04)), (0.7, 260, 2800), (26, 420, 3000, 0.32, 98)), 0), (modos(0.5, ((123, 0.3, 0.16),), 0.01), 0.02)),
    "poder_nhar_15": lambda: G.reverb(junta((bate(52), 0), (bate(56) * 1.1, 0.34), (graos(0.9, 70, 180, 2200, 0.8, 99) * 0.9, 0.2), *[(osso(360 - 30 * i, 0.2), 0.55 + 0.05 * i) for i in range(5)], (rosna(55, 1.4, 0.9, 23) * 1.4, 0.72), (rosna(83, 1.3, 0.8, 29) * 0.7, 0.76), (thump(36, 0.9, 0.35, 0.3) * 1.1, 0.72)), 0.55, 0.25),
    "poder_nhar_15_vira": lambda: G.reverb(junta((graos(0.34, 40, 300, 3000, 0.3, 100) * 0.9, 0), (crack(0.10, 300, 4200), 0.28), (rosna(64, 0.7, 0.6, 27), 0.28), (osso(330, 0.25), 0.29)), 0.3, 0.16),
    "poder_nhar_15_resposta": lambda: G.reverb(junta((thump(40, 0.8, 0.4, 0.4) * 1.2, 0), (crack(0.12, 220, 4600) * 1.1, 0), (osso(260, 0.3) * 1.1, 0.01), (rosna(58, 0.9, 0.5, 25), 0.06), (modos(0.8, ((73, 0.4, 0.3), (110, 0.26, 0.24)), 0.012), 0.02)), 0.4, 0.2),
    # comuns
    "impeto": lambda: G.reverb(junta(*[(modos(0.8, ((f, 0.22, 0.26), (f * 1.5, 0.10, 0.18)), 0.005), 0.10 * i) for i, f in enumerate((196, 294, 392))], (thump(60, 0.3, 0.3, 0.05) * 0.5, 0.2)), 0.4, 0.2),
    "pacto": lambda: G.reverb(junta((modos(0.8, ((294, 0.28, 0.25), (440, 0.24, 0.22), (587, 0.12, 0.18)), 0.005), 0), (modos(0.7, ((370, 0.24, 0.22), (740, 0.10, 0.15)), 0.005), 0.09), (thump(64, 0.35, 0.4, 0.2) * 0.8, 0), (crack(0.05, 900, 6000) * 0.5, 0)), 0.4, 0.2),
    "pacto_trio": lambda: G.reverb(junta(*[(modos(1.3, ((f, 0.26, 0.45), (f * 2, 0.10, 0.3)), 0.006), 0.12 * i) for i, f in enumerate((147, 220, 294, 440))], (thump(40, 0.9, 0.4, 0.35) * 1.1, 0.36), (sopro(600, 6000, 0.8, 0.02, 0.6) * 0.45, 0.36), (rosna(73, 0.8, 0.4, 25) * 0.6, 0.36), (vidro(1175, 0.8, 0.8, 0.22) * 0.5, 0.36)), 0.55, 0.25),
}
NEW.update(TRILHAS)


# ---------------------------------------------------------------- 0.10.7 (doc 029): matérias novas, tempo, membros e o Avesso
# Água: gotas e corpo grave que ondula. Terra: grão e pancada surda. Vento: só ar que canta. Gelo: vidro curto e seco. Avesso: papel e pena, sem nota afinada.
def onda(d, lo=140, hi=1500, cresce=0.4):
    """Massa de água que chega: grave que ondula por baixo, chiado que abre na quebra."""
    tt = t(d)
    x = band(noise(d), lo, hi) * (0.65 + 0.35 * np.sin(2 * np.pi * 7 * tt + 3 * tt / d)) * env(len(tt), d * cresce, d * (0.9 - cresce))
    return x + band(noise(d), 1800, 7200) * env(len(tt), d * (cresce + 0.12), d * 0.4) * 0.45


def assobio(f, d, f1=None):
    """Vento num vão: faixa estreita que sobe e desce."""
    tt = t(d)
    f1 = f1 or f * 1.35
    curva = f + (f1 - f) * np.sin(np.pi * tt / d)
    return (np.sin(2 * np.pi * np.cumsum(curva * (1 + 0.006 * np.sin(2 * np.pi * 9 * tt))) / SR) * 0.14 + band(noise(d), f * 0.8, f1 * 2.4) * 0.6) * env(len(tt), d * 0.35, d * 0.5)


def pena(d, n, id=1, forte=0.7):
    """Pena no papel: riscos curtos, cada um com o arranque mais áspero que o fim."""
    r, x = np.random.default_rng(id), np.zeros(int(SR * d) + int(SR * 0.12))
    for i in range(n):
        q = 0.05 + 0.05 * r.random()
        place(x, band(noise(q), 1500 + 900 * r.random(), 5200 + 1800 * r.random()) * env(int(SR * q), 0.006, q * 0.7)[: int(SR * q)] * forte * (0.6 + 0.4 * r.random()), d * (i + 0.3 * r.random()) / n)
    return x


def rasgo(d, id=1): return junta((graos(d, int(90 * d) + 12, 900, 6800, d * 0.9, id) * 0.9, 0), (band(noise(d), 1400, 7600) * env(int(SR * d), d * 0.5, d * 0.35)[: int(SR * d)] * 0.5, 0))
def tique(f=1900): return modos(0.06, ((f, 0.32, 0.010), (f * 1.62, 0.16, 0.008)))


NOVAS = {
    # Aethr: o relógio que engasga, a passagem, a queda
    "poder_aethr_16": lambda: G.reverb(junta(*[(tique(2100 - 260 * i) * (1 - 0.12 * i), 0.07 * i + 0.018 * i * i) for i in range(5)], (sobe(420, 140, 0.5, 0.05, 0.2, 0.6) * 0.3, 0.05)), 0.3, 0.16),
    "poder_aethr_16_para": lambda: junta((volta(ar_arma(0.26, 900, 6200, 0.4, 0.2)) * 0.9, 0), (tique(1500), 0.262), (tique(1500) * 0.45, 0.50), (modos(0.45, ((1482, 0.05, 0.12), (1487, 0.05, 0.12)), 0.004), 0.265)), # a viagem é cortada no meio; depois, quase silêncio
    "poder_aethr_16_solta": lambda: junta((tique(2400), 0), (crack(0.05, 2600, 9800) * 1.0, 0.03), (sobe(140, 620, 0.10, 0.01, 0.04) * 0.35, 0.02), (ar_arma(0.24, 1400, 8200, 0.25, 0.2), 0.04)), # só o estalo; o grave é do contato (aethr_contato)
    "poder_aethr_17": lambda: G.reverb(junta((crack(0.05, 2600, 9000) * 0.6, 0), (sobe(196, 392, 0.55, 0.1, 0.3, 0.7) * 0.32, 0), (sobe(199, 590, 0.55, 0.15, 0.3, 0.8) * 0.16, 0.02), (sopro(300, 2400, 0.5, 0.2, 0.25) * 0.45, 0.02)), 0.4, 0.22),
    "poder_aethr_17_sai": lambda: G.reverb(junta((sopro(400, 5200, 0.14, 0.12, 0.02) * 0.8, 0), (crack(0.05, 3000, 9600) * 0.8, 0.14), (ar_arma(0.24, 1200, 7600, 0.2, 0.3), 0.14), (modos(0.5, ((784, 0.24, 0.12), (1175, 0.14, 0.09))), 0.14)), 0.35, 0.18),
    "poder_aethr_18": lambda: G.reverb(junta((sobe(110, 41, 0.9, 0.1, 0.4, 0.6) * 0.75, 0), (volta(graos(0.8, 44, 140, 1200, 0.7, 111)) * 0.7, 0), (modos(0.9, ((82, 0.3, 0.35), (123, 0.16, 0.28)), 0.01), 0.10)), 0.35, 0.18),
    "poder_aethr_18_cai": lambda: G.reverb(junta((sobe(260, 60, 0.16, 0.01, 0.05) * 0.6, 0), (thump(38, 0.8, 0.45, 0.4) * 1.2, 0.13), (crack(0.12, 200, 3200) * 0.9, 0.13), (graos(0.7, 40, 200, 2200, 0.5, 112) * 0.8, 0.15)), 0.35, 0.16),
    "poder_aethr_19": lambda: G.reverb(junta(*[(modos(1.5, ((f, 0.20, 0.5), (f * 1.003, 0.16, 0.5)), 0.003), 0.16 * i) for i, f in enumerate((220, 330, 494))], *[(tique(1700) * 0.8, 0.30 * i) for i in range(4)], (sobe(55, 82, 1.4, 0.5, 0.5) * 0.5, 0)), 0.5, 0.26),
    "poder_aethr_19_devolve": lambda: G.reverb(junta((volta(modos(0.35, ((988, 0.3, 0.14), (1318, 0.2, 0.12)))), 0), (thump(42, 0.8, 0.45, 0.35) * 1.1, 0.32), (crack(0.09, 1800, 9600), 0.32), *[(vidro(f, 0.7, 0.9, 0.2) * 0.5, 0.33 + 0.05 * i) for i, f in enumerate((988, 784, 659))]), 0.4, 0.2),
    # Orun: as quatro matérias, colhidas e no golpe
    "orun_agua": lambda: junta((onda(0.5, 160, 1300, 0.3) * 0.7, 0), (chuva(0.35, 9, 340, 900) * 0.8, 0.06)),
    "orun_terra": lambda: junta((toque(0.28, 84, ((170, 0.34, 0.05), (265, 0.16, 0.03)), (0.6, 240, 1700)), 0), (graos(0.42, 34, 160, 1400, 0.34, 121) * 0.9, 0.02)),
    "orun_ar": lambda: junta((assobio(620, 0.46, 1050) * 0.9, 0), (sopro(500, 5200, 0.42, 0.14, 0.24) * 0.45, 0)),
    "orun_gelo": lambda: G.reverb(junta((crack(0.05, 2600, 9400) * 0.8, 0), *[(vidro(f, 0.16, 0.8, 0.035) * 0.7, 0.022 * i) for i, f in enumerate((2637, 3322, 2217, 3951))], (graos(0.28, 18, 2200, 8200, 0.22, 122) * 0.5, 0.02)), 0.2, 0.12),
    "poder_orun_17": lambda: junta((sopro(260, 3600, 0.5, 0.06, 0.4) * 0.8, 0), (graos(0.55, 34, 1100, 6800, 0.5, 123) * 0.6, 0), (ar_arma(0.3, 400, 3200, 0.3, 0.3), 0)),
    "poder_orun_18": lambda: junta((onda(0.85, 110, 1300, 0.35) * 1.0, 0), (thump(62, 0.35, 0.4, 0.3) * 0.7, 0.34), (chuva(0.5, 14, 420, 1300) * 0.8, 0.38)),
    "poder_orun_19": lambda: junta((thump(58, 0.4, 0.4, 0.4) * 1.0, 0), (graos(0.6, 60, 140, 1500, 0.45, 124) * 1.0, 0.01), (toque(0.35, 76, ((150, 0.36, 0.07), (228, 0.18, 0.05)), (0.7, 220, 1800)), 0.10)),
    "poder_orun_20": lambda: junta((assobio(480, 0.6, 1250) * 1.0, 0), (sopro(700, 7600, 0.45, 0.04, 0.36) * 0.6, 0.02)),
    "poder_orun_21": lambda: G.reverb(junta((sobe(700, 2300, 0.26, 0.1, 0.02) * 0.14, 0), (sopro(1500, 7800, 0.28, 0.24, 0.02) * 0.5, 0), (thump(60, 0.5, 0.45, 0.4) * 1.0, 0.27), (sopro(420, 9200, 0.7, 0.008, 0.6) * 1.0, 0.27)), 0.25, 0.14),
    "poder_orun_22": lambda: G.reverb(junta((onda(0.3, 200, 1600, 0.4) * 0.5, 0), *[(vidro(1568 + 210 * i, 0.2, 0.8, 0.05) * 0.5, 0.10 + 0.045 * i) for i in range(8)], (graos(0.5, 34, 1900, 8200, 0.42, 125) * 0.6, 0.10)), 0.25, 0.14),
    "poder_orun_22_parte": lambda: G.reverb(junta((crack(0.10, 1500, 9600) * 1.1, 0), (cacos(0.7, 26, 1800, 6400) * 1.0, 0.01), (thump(90, 0.2, 0.5, 0.3) * 0.6, 0)), 0.3, 0.15),
    "poder_orun_23": lambda: junta((thump(70, 0.3, 0.6, 0.5) * 0.9, 0), *[(gota(110 + 24 * i, 0.22) * 0.9, 0.08 + 0.10 * i) for i in range(5)], (graos(0.6, 26, 120, 700, 0.5, 126) * 0.9, 0.04)),
    "poder_orun_24": lambda: junta((sopro(160, 1300, 0.6, 0.05, 0.45) * 0.9, 0), (toque(0.45, 72, ((190, 0.34, 0.09), (301, 0.2, 0.06)), (0.9, 260, 2600)), 0.04), (graos(0.6, 40, 900, 5200, 0.5, 127) * 0.6, 0.08), (sopro(2600, 9200, 0.5, 0.02, 0.45) * 0.35, 0.16)),
    "poder_orun_25": lambda: junta((sobe(70, 168, 0.8, 0.25, 0.35) * 0.45, 0), (sopro(180, 2200, 0.85, 0.3, 0.45) * 0.8, 0), (assobio(330, 0.7, 700) * 0.6, 0.12)),
    "poder_orun_26": lambda: junta(*[(sopro(1900, 8800, 0.22, 0.07, 0.12) * 0.8, 0.16 * i) for i in range(3)], (graos(0.6, 90, 1500, 7800, 0.55, 128) * 0.7, 0), (assobio(540, 0.55, 860) * 0.4, 0)),
    "poder_orun_27": lambda: G.reverb(junta((onda(1.2, 90, 1300, 0.45) * 1.0, 0), (sobe(49, 98, 1.0, 0.4, 0.4) * 0.6, 0), (chuva(0.8, 20, 380, 1200), 0.4)), 0.4, 0.2),
    "poder_orun_27_1": lambda: G.reverb(junta((sopro(600, 7200, 0.95, 0.35, 0.5) * 0.8, 0), (sobe(120, 300, 0.8, 0.3, 0.3) * 0.25, 0), (chuva(0.5, 10, 300, 700) * 0.6, 0)), 0.3, 0.18),
    "poder_orun_27_2": lambda: G.reverb(junta((thump(44, 0.9, 0.3, 0.35) * 0.7, 0), (chuva(1.1, 60, 700, 2300) * 0.9, 0.08), (sopro(2200, 8200, 1.0, 0.2, 0.6) * 0.4, 0.08)), 0.35, 0.2),
    "poder_orun_27_3": lambda: G.reverb(junta((volta(cacos(0.5, 22, 2100, 7000)) * 0.9, 0), (crack(0.08, 2200, 9600) * 0.9, 0.46), (modos(0.7, ((1175, 0.16, 0.2), (1760, 0.12, 0.16), (2637, 0.06, 0.1)), 0.004), 0.46)), 0.35, 0.18),
    "poder_orun_27_4": lambda: G.reverb(junta((crack(0.14, 700, 9800) * 1.2, 0), (thump(40, 0.9, 0.45, 0.4) * 1.2, 0), (cacos(1.0, 44, 1500, 6800) * 1.1, 0.02), (onda(0.8, 120, 1500, 0.1) * 0.6, 0.05)), 0.4, 0.18),
    # Nhar: osso que nasce, caixa que fecha, bicho morto que volta por um instante
    "poder_nhar_16": lambda: junta((graos(0.5, 40, 200, 1500, 0.44, 131) * 0.9, 0), *[(osso(360 + 60 * i, 0.16), 0.16 + 0.10 * i) for i in range(4)], (rosna(74, 0.5) * 0.4, 0.05)),
    "poder_nhar_16_golpe": lambda: junta((osso(520, 0.14) * 0.8, 0), (ar_arma(0.2, 600, 4600, 0.4, 0.3), 0.01), (toque(0.2, 98, ((290, 0.34, 0.035),), (0.8, 600, 3600)), 0.08)),
    "poder_nhar_17": lambda: junta(*[(osso(300 + 46 * i, 0.16) * (0.7 + 0.06 * i), 0.055 * i) for i in range(5)], (graos(0.4, 26, 180, 1200, 0.34, 132) * 0.7, 0)),
    "poder_nhar_17_fecha": lambda: G.reverb(junta((ar_arma(0.16, 300, 2600, 0.7, 0.2) * 0.7, 0), *[(osso(f, 0.24) * 1.1, 0.12 + 0.012 * i) for i, f in enumerate((250, 330, 410, 200))], (crack(0.10, 400, 5200), 0.12), (thump(54, 0.4, 0.45, 0.35) * 0.9, 0.12)), 0.25, 0.14),
    "poder_nhar_18": lambda: G.reverb(junta((volta(graos(0.45, 30, 260, 2200, 0.4, 133)) * 0.8, 0), (rosna(56, 0.55, 0.3, 21) * 0.6, 0.06), (osso(340, 0.2), 0.38)), 0.35, 0.2),
    "poder_nhar_18_1": lambda: G.reverb(junta((rosna(62, 0.5, 0.5, 34) * 1.1, 0), *[(thump(72, 0.14, 0.5, 0.4) * (0.6 + 0.1 * i), 0.14 + 0.09 * i) for i in range(4)], (toque(0.3, 70, ((230, 0.34, 0.05),), (0.9, 400, 3000)), 0.52)), 0.3, 0.16),
    "poder_nhar_18_2": lambda: G.reverb(junta(*[(osso(700 - 50 * i, 0.10) * 0.6, 0.035 * i) for i in range(7)], (rosna(150, 0.35, 0.6, 46) * 0.6, 0.04), (graos(0.3, 26, 700, 4600, 0.24, 134) * 0.8, 0.44), (thump(80, 0.25, 0.5, 0.4), 0.44)), 0.3, 0.16),
    "poder_nhar_18_3": lambda: G.reverb(junta((sobe(520, 880, 0.24, 0.05, 0.12) * 0.24, 0), (rosna(210, 0.26, 0.5, 52) * 0.4, 0), (ar_arma(0.3, 1200, 8200, 0.4, 0.2), 0.18), (ar_arma(0.3, 1000, 7200, 0.4, 0.2), 0.46), (osso(620, 0.2) * 0.7, 0.30)), 0.3, 0.18),
    "poder_nhar_19": lambda: G.reverb(junta((bate(48), 0), (rosna(41, 1.2, 0.5, 17) * 1.0, 0.15), (graos(1.1, 80, 170, 1900, 1.0, 135) * 0.9, 0.1), *[(osso(280 + 34 * i, 0.22), 0.45 + 0.08 * i) for i in range(6)], (modos(1.2, ((65, 0.3, 0.5), (98, 0.18, 0.4)), 0.012), 0.6)), 0.45, 0.24),
    "poder_nhar_19_casca": lambda: G.reverb(junta((osso(390, 0.16), 0), (ar_arma(0.24, 500, 3800, 0.4, 0.25), 0.05), (toque(0.24, 88, ((260, 0.32, 0.04), (415, 0.16, 0.03)), (0.8, 500, 3300)), 0.15)), 0.3, 0.2),
    # Avesso: papel, pena e silêncio
    "avesso_papel": lambda: junta((papel(0.30, 1000, 7400, 5, 0.2) * 0.9, 0), (toque(0.10, 170, ((420, 0.16, 0.02),), (0.3, 500, 2600)), 0.05)),
    "avesso_tinta": lambda: junta((pena(0.30, 4, 141), 0), (gota(160, 0.18) * 0.7, 0.20)),
    "poder_avesso_16": lambda: junta((papel(0.35, 900, 7000, 4, 0.2) * 0.7, 0), (pena(0.45, 6, 142), 0.14)),
    "poder_avesso_16_assina": lambda: junta((pena(0.6, 9, 143, 0.9), 0), (thump(120, 0.12, 0.4, 0.4) * 0.7, 0.62)),
    "poder_avesso_16_cobra": lambda: G.reverb(junta((volta(pena(0.25, 5, 144)) * 0.9, 0), (rasgo(0.32, 145), 0.22), (thump(56, 0.45, 0.45, 0.4) * 1.0, 0.24)), 0.25, 0.14),
    "poder_avesso_17": lambda: junta((pena(0.5, 3, 146, 0.9), 0), (modos(0.4, ((311, 0.14, 0.10), (329, 0.14, 0.10)), 0.006), 0.34)),
    "poder_avesso_17_nome": lambda: G.reverb(junta((thump(104, 0.16, 0.4, 0.5), 0), (pena(0.3, 3, 147, 1.0), 0.08), (volta(modos(0.35, ((311, 0.2, 0.12), (466, 0.12, 0.1)))) * 0.8, 0.10), (crack(0.08, 700, 5200) * 0.8, 0.44)), 0.35, 0.18),
    "poder_avesso_18": lambda: junta((papel(0.55, 700, 6800, 7, 0.4) * 1.0, 0), (thump(82, 0.2, 0.4, 0.3) * 0.6, 0.30)),
    "poder_avesso_18_rasga": lambda: G.reverb(junta((rasgo(0.34, 148) * 1.2, 0), (thump(60, 0.4, 0.45, 0.4) * 1.0, 0.05), (papel(0.5, 1200, 8000, 9) * 0.7, 0.20)), 0.25, 0.14),
    "poder_avesso_19": lambda: junta((volta(papel(0.4, 1000, 7000, 5)) * 0.8, 0), (sobe(300, 90, 0.4, 0.02, 0.3, 0.5) * 0.3, 0.05)),
    "poder_avesso_19_guarda": lambda: junta((volta(sopro(700, 6000, 0.16, 0.01, 0.14)) * 0.6, 0), (toque(0.10, 200, ((640, 0.2, 0.02),), (0.5, 900, 4200)), 0.15)),
    "poder_avesso_19_gasta": lambda: G.reverb(junta((papel(0.18, 1400, 8200, 3) * 0.9, 0), (ar_arma(0.26, 900, 6800, 0.35, 0.35), 0.04), (thump(74, 0.3, 0.45, 0.3) * 0.8, 0.12)), 0.25, 0.14),
    "poder_avesso_20": lambda: G.reverb(junta((pena(0.35, 4, 149, 0.8), 0), (modos(0.7, ((233, 0.2, 0.24), (247, 0.18, 0.24)), 0.008), 0.22)), 0.35, 0.2),
    "poder_avesso_20_fala": lambda: G.reverb(junta((rosna(128, 0.22, -0.2, 40) * 0.45, 0), (rosna(150, 0.18, 0.2, 40) * 0.40, 0.18), (pena(0.2, 3, 150, 0.9), 0.02), (crack(0.07, 900, 6200) * 0.8, 0.34)), 0.45, 0.24),
    "poder_avesso_21": lambda: G.reverb(junta((pena(0.9, 14, 151, 0.9), 0), (thump(50, 0.5, 0.35, 0.3) * 0.9, 0.86), (modos(0.7, ((155, 0.24, 0.24), (164, 0.2, 0.24)), 0.01), 0.86)), 0.3, 0.18),
    "poder_avesso_21_caca": lambda: junta((rasgo(0.42, 152), 0), (ar_arma(0.3, 300, 3400, 0.7, 0.3), 0.02), (thump(66, 0.3, 0.5, 0.4), 0.26)),
    "poder_avesso_22": lambda: G.reverb(junta((thump(36, 1.0, 0.35, 0.3) * 1.0, 0), *[(papel(0.35, 900, 7600, 5) * 0.8, 0.12 * i) for i in range(7)], (volta(modos(1.0, ((155, 0.24, 0.4), (164, 0.22, 0.4), (311, 0.1, 0.3)))) * 0.9, 0.1), (crack(0.08, 600, 6200), 1.08)), 0.45, 0.24),
    "poder_avesso_22_vale": lambda: G.reverb(junta((papel(0.3, 1000, 8000, 6) * 0.8, 0), (thump(98, 0.16, 0.4, 0.5) * 0.9, 0.18), (thump(98, 0.16, 0.4, 0.5) * 0.9, 0.32), (modos(0.6, ((233, 0.2, 0.2), (349, 0.14, 0.18)), 0.006), 0.32)), 0.3, 0.18),
    "poder_avesso_23": lambda: junta((pena(0.18, 3, 153), 0), (volta(vidro(1318, 0.2, 0.6, 0.06)) * 0.6, 0.06), (sopro(1100, 6200, 0.2, 0.02, 0.14) * 0.5, 0.18)),
    "poder_avesso_24": lambda: junta((pena(0.18, 3, 154), 0), (thump(90, 0.24, 0.45, 0.25) * 0.6, 0.12), (sopro(280, 3200, 0.36, 0.02, 0.26) * 0.7, 0.12), (graos(0.36, 18, 1200, 6400, 0.3, 155) * 0.5, 0.14)),
    "poder_avesso_25": lambda: junta((pena(0.18, 3, 156), 0), *[(osso(440 - 50 * i, 0.14) * 0.8, 0.12 + 0.05 * i) for i in range(4)]),
}
NEW.update(NOVAS)

# 0.10.8 (doc 030): resposta do corpo atingido, contato separado do trajeto, tendão e encaixe de Nhar, e as três vozes do Avesso
NOVAS = {
    # quem levou: não entrou (morto), segurou (raspa), quebrou (racha e desaba). Nenhum se confunde com o aparo do jogador
    "golpe_imune": lambda: junta((thump(150, 0.10, 0.6, 0.2) * 0.8, 0), (modos(0.09, ((410, 0.22, 0.014), (655, 0.10, 0.010))), 0.002)),
    "golpe_cede": lambda: junta((toque(0.18, 120, ((350, 0.24, 0.03), (590, 0.14, 0.02)), (0.7, 700, 3400)) * 0.9, 0), (graos(0.24, 22, 900, 4200, 0.2, 161) * 0.7, 0.03), (sobe(300, 170, 0.2, 0.01, 0.12) * 0.12, 0.02)),
    "golpe_quebra": lambda: G.reverb(junta((crack(0.10, 900, 9000) * 1.1, 0), (thump(58, 0.5, 0.45, 0.35) * 1.1, 0.02), *[(toque(0.22, 110 - 14 * i, ((300 - 36 * i, 0.3, 0.05), (505 - 50 * i, 0.16, 0.03)), (0.8, 500, 3600)) * (0.9 - 0.16 * i), 0.07 + 0.075 * i + 0.01 * i * i) for i in range(4)], (graos(0.5, 34, 300, 3000, 0.4, 162) * 0.8, 0.06)), 0.3, 0.14),
    # colossal: só o que a massa acrescenta por baixo da matéria da arma: ar empurrado, baque curto e o pó que assenta
    "colosso_peso": lambda: junta((sopro(60, 420, 0.10, 0.08, 0.02) * 0.8, 0), (thump(41, 0.5, 0.42, 0.25) * 1.25, 0.05), (thump(82, 0.18, 0.5, 0.35) * 0.7, 0.05), (graos(0.55, 36, 130, 1200, 0.45, 163) * 0.6, 0.12)),
    "aethr_contato": lambda: junta((thump(47, 0.55, 0.38, 0.12) * 1.1, 0), (modos(0.4, ((94, 0.24, 0.12), (141, 0.12, 0.08)), 0.01), 0.01), (crack(0.03, 3000, 9000) * 0.35, 0)),
    "orun_choque": lambda: junta((thump(74, 0.28, 0.5, 0.45) * 1.0, 0), (graos(0.3, 26, 260, 2600, 0.22, 164) * 0.8, 0.01), (sopro(180, 1500, 0.24, 0.01, 0.18) * 0.5, 0.01)),
    "orun_fusao": lambda: junta((sobe(180, 420, 0.24, 0.12, 0.06) * 0.2, 0), (chuva(0.26, 16, 500, 1700) * 0.7, 0), (sopro(900, 6400, 0.28, 0.20, 0.05) * 0.6, 0), (toque(0.12, 130, ((330, 0.24, 0.03),), (0.5, 600, 3200)), 0.25)),
    "nhar_tendao": lambda: junta((graos(0.22, 16, 160, 760, 0.18, 165) * 0.8, 0), (sobe(88, 210, 0.20, 0.10, 0.04) * 0.42, 0), (thump(170, 0.07, 0.5, 0.4) * 0.6, 0.20)),
    "nhar_encaixe": lambda: junta(*[(osso(330 + 52 * i, 0.12) * (0.6 + 0.12 * i), 0.05 * i) for i in range(4)], (toque(0.14, 160, ((460, 0.3, 0.03),), (0.9, 700, 3600)), 0.23)),
    "nhar_apara": lambda: junta((toque(0.24, 96, ((265, 0.4, 0.06), (430, 0.22, 0.04), (700, 0.1, 0.02)), (0.7, 500, 3000)), 0), (osso(240, 0.2) * 0.7, 0.02), (graos(0.16, 8, 180, 800, 0.12, 166) * 0.6, 0.05)),
    # Avesso: assinar é pena; cumprir é carimbo e página que fecha; expirar é tinta que escorre, sem baque nenhum
    "avesso_cumpre": lambda: G.reverb(junta((thump(112, 0.14, 0.4, 0.45) * 0.9, 0), (papel(0.22, 1200, 7600, 3) * 0.7, 0.06), (modos(0.6, ((349, 0.16, 0.2), (523, 0.12, 0.17), (698, 0.06, 0.12)), 0.004), 0.05)), 0.3, 0.16),
    "avesso_expira": lambda: junta((volta(pena(0.3, 3, 167, 0.6)) * 0.7, 0), *[(gota(230 - 34 * i, 0.16) * (0.5 - 0.1 * i), 0.18 + 0.15 * i) for i in range(3)], (sobe(262, 196, 0.5, 0.05, 0.35) * 0.08, 0.05)),
}
NEW.update(NOVAS)

# 0.10.9 (doc 031): Décima Batida e Lua de Cobre. A mão fecha e a madeira range; o ar pesa na queda; o chão responde curto e depois grave; o eco sem ninguém é só terra. Na foice, haste que tensiona e cobre curto
NOVAS = {
    "madeira_tensa": lambda: junta((graos(0.26, 11, 240, 900, 0.22, 171) * 0.8, 0), (sobe(112, 148, 0.24, 0.06, 0.10) * 0.26, 0.01), (toque(0.09, 190, ((380, 0.2, 0.02), (610, 0.1, 0.014)), (0.4, 400, 1900)), 0)),
    "marreta_queda": lambda: junta((sopro(48, 520, 0.30, 0.20, 0.06) * 1.1, 0), (sobe(96, 52, 0.26, 0.10, 0.08) * 0.3, 0.02)),
    "marreta_chao": lambda: G.reverb(junta((crack(0.05, 700, 6200) * 0.9, 0), (toque(0.16, 128, ((330, 0.34, 0.03), (545, 0.18, 0.02)), (0.9, 500, 3000)), 0.004), (thump(38, 0.9, 0.42, 0.3) * 1.35, 0.045), (thump(76, 0.24, 0.5, 0.35) * 0.7, 0.05), (graos(0.7, 48, 140, 1700, 0.55, 172) * 0.8, 0.10)), 0.28, 0.12),
    "eco_chao": lambda: G.reverb(junta((thump(50, 0.55, 0.36, 0.2) * 0.9, 0), (graos(0.6, 40, 120, 800, 0.45, 173) * 0.9, 0.03), (modos(0.5, ((92, 0.16, 0.16),), 0.03), 0.02)), 0.4, 0.2),
    "foice_cabo": lambda: junta((graos(0.16, 9, 420, 1500, 0.13, 174) * 0.6, 0), (sobe(190, 330, 0.20, 0.10, 0.05) * 0.16, 0), (sopro(1500, 7200, 0.24, 0.16, 0.04) * 0.45, 0)),
    "foice_prende": lambda: junta((toque(0.10, 210, ((880, 0.26, 0.05), (1320, 0.14, 0.035), (2210, 0.06, 0.02)), (0.5, 1400, 6000)), 0), (sobe(240, 170, 0.20, 0.02, 0.12) * 0.18, 0.05), (graos(0.18, 10, 380, 1400, 0.14, 175) * 0.6, 0.06)),
}
NEW.update(NOVAS)


# 0.10.14: Aethr e Nhar do novo combate e o G refeito. Espaço rasga e fecha; massa é grave que não acaba; tempo é um relógio que atrasa e
# para; gravidade sobe calada e cai inteira. Em Nhar, todo som é osso, carne ou garganta. Os do G dizem a matéria da arma
NOVAS = {
    "poder_aethr_20": lambda: G.reverb(junta((volta(ar_arma(0.22, 900, 8200, 0.5, 0.2)) * 0.8, 0), (crack(0.10, 1400, 9000) * 0.9, 0.16), (sobe(1320, 210, 0.5, 0.01, 0.36) * 0.30, 0.17), (sobe(96, 41, 0.7, 0.01, 0.5) * 0.7, 0.17), (vidro(2100, 0.5, 0.6) * 0.18, 0.2), (volta(crack(0.16, 600, 7000)) * 0.6, 0.68), (toque(0.4, 62, ((740, 0.22, 0.12), (1110, 0.12, 0.09)), (0.9, 1200, 8000)), 0.84)), 0.45, 0.22),
    "poder_aethr_21": lambda: G.reverb(junta((sobe(180, 34, 1.4, 0.3, 0.6) * 0.9, 0), (modos(2.3, ((41, 0.6, 1.1), (61.5, 0.36, 0.9), (82.6, 0.16, 0.8)), 0.013), 0.1), *[(volta(sopro(120, 1500, 0.5, 0.10, 0.32)) * (0.7 + 0.2 * i), 0.18 + 0.7 * i) for i in range(2)], (graos(1.9, 90, 160, 1900, 1.8, 201) * 0.55, 0.1), (sobe(70, 430, 0.5, 0.36, 0.06) * 0.3, 1.78), (crack(0.10, 300, 5200) * 0.9, 2.32), (thump(34, 1.1, 0.4, 0.35) * 1.6, 2.33), (graos(0.9, 60, 120, 1500, 0.7, 202) * 0.9, 2.42)), 0.4, 0.2),
    "poder_aethr_22": lambda: G.reverb(junta(*[(modos(0.16, ((1480 - 90 * i, 0.34, 0.03), (2230 - 130 * i, 0.16, 0.02))), 0.03 * i * i) for i in range(5)], (sobe(620, 88, 0.8, 0.02, 0.4) * 0.34, 0.06), (thump(52, 0.7, 0.4, 0.2) * 1.0, 0.5), (modos(1.6, ((196, 0.20, 0.9), (293, 0.12, 0.8), (440, 0.07, 0.7)), 0.004), 0.5)), 0.55, 0.3),
    "poder_aethr_23": lambda: G.reverb(junta((sobe(46, 190, 1.1, 0.3, 0.3) * 0.6, 0), (graos(1.0, 80, 150, 1700, 0.9, 203)[::-1].copy() * 0.8, 0), (sopro(90, 900, 1.1, 0.6, 0.3) * 0.7, 0.05), (modos(0.7, ((330, 0.12, 0.4), (495, 0.08, 0.3)), 0.006), 0.7), (sobe(520, 60, 0.26, 0.02, 0.05) * 0.5, 1.24), (crack(0.12, 260, 5600) * 1.1, 1.46), (thump(36, 1.1, 0.4, 0.4) * 1.6, 1.47), (graos(0.9, 80, 130, 1900, 0.7, 204), 1.52)), 0.4, 0.2),
    "aethr4_volta": lambda: G.reverb(junta((sobe(210, 1500, 0.24, 0.16, 0.05) * 0.34, 0), (volta(crack(0.16, 900, 8600)) * 0.9, 0.02), (ar_arma(0.22, 1200, 9200, 0.4, 0.2), 0.16), (toque(0.35, 74, ((880, 0.2, 0.1), (1320, 0.1, 0.07)), (0.8, 1500, 8800)), 0.2)), 0.4, 0.2),
    "aethr4_cai": lambda: G.reverb(junta((crack(0.12, 240, 5200) * 1.1, 0), (thump(33, 1.2, 0.4, 0.4) * 1.6, 0), (graos(0.9, 80, 130, 1700, 0.75, 205), 0.05), (modos(0.9, ((66, 0.3, 0.4), (99, 0.16, 0.3)), 0.012), 0.02)), 0.4, 0.2),
    "aethr4_corre": lambda: G.reverb(junta((crack(0.12, 2200, 9600) * 0.8, 0), (cacos(0.6, 26) * 0.6, 0.02), (sobe(88, 640, 0.3, 0.2, 0.06) * 0.3, 0), *[(modos(0.10, ((1700 + 160 * i, 0.3, 0.02),)), 0.05 * i) for i in range(6)], (thump(58, 0.6, 0.45, 0.25), 0.3)), 0.4, 0.22),
    "poder_nhar_20": lambda: G.reverb(junta((rosna(92, 0.5, 0.7, 211) * 0.8, 0), *[(junta((ar_arma(0.2, 500 - 60 * i, 5200, 0.45, 0.4), 0), (osso(460 - 70 * i, 0.16) * 0.8, 0.06), (graos(0.16, 14, 500, 3800, 0.12, 212 + i) * 0.7, 0.07)) * (0.85 + 0.15 * i), (0.0, 0.30, 0.65)[i]) for i in range(3)], (thump(60, 0.5, 0.45, 0.35) * 1.0, 0.72)), 0.3, 0.14),
    "poder_nhar_21": lambda: G.reverb(junta(*[(osso(520 - 34 * i, 0.2) * (0.6 + 0.07 * i), 0.045 * i) for i in range(8)], (graos(0.7, 50, 180, 2100, 0.6, 215), 0), (crack(0.12, 260, 4800), 0.0), (thump(44, 0.8, 0.4, 0.4) * 1.3, 0.01), (rosna(66, 0.9, 0.8, 216) * 0.8, 0.12)), 0.35, 0.18),
    "poder_nhar_22": lambda: G.reverb(junta(*[(toque(0.22, 110 - 12 * i, ((300 - 30 * i, 0.4, 0.05), (470 - 40 * i, 0.2, 0.035)), (0.8, 400, 3200)) * (0.7 + 0.15 * i), 0.09 * i) for i in range(4)], (modos(0.6, ((138, 0.3, 0.2), (207, 0.16, 0.14)), 0.01), 0.36), (rosna(58, 0.6, 0.4, 217) * 0.5, 0.3)), 0.3, 0.14),
    "poder_nhar_23": lambda: G.reverb(junta((graos(0.8, 60, 120, 1300, 0.7, 218), 0), (sobe(98, 73, 1.6, 0.4, 0.8) * 0.3, 0), *[(rosna(84 + 9 * i, 0.8, 0.5, 219 + i) * 0.35, 0.1 + 0.12 * i) for i in range(5)], *[(thump(64, 0.16, 0.5, 0.4) * (0.5 + 0.08 * i), 0.62 + 0.125 * i) for i in range(8)], *[(osso(340 + 30 * (i % 3), 0.12) * 0.4, 0.68 + 0.125 * i) for i in range(8)]), 0.45, 0.26),
    "poder_nhar_24": lambda: G.reverb(junta((thump(34, 1.2, 0.35, 0.45) * 1.7, 0), (crack(0.14, 200, 4600), 0), (rosna(48, 2.0, 1.0, 225) * 1.5, 0.02), (rosna(73, 1.8, 0.9, 226) * 1.0, 0.05), (rosna(112, 1.3, 0.8, 227) * 0.6, 0.1), (sopro(160, 2600, 1.5, 0.1, 1.1) * 0.6, 0.05), (graos(1.0, 60, 140, 2000, 0.8, 228) * 0.8, 0.05)), 0.5, 0.28),
    "nhar4_rasga": lambda: G.reverb(junta(*[(thump(50, 0.24, 0.5, 0.3) * (0.7 + 0.1 * i), t0) for i, t0 in enumerate((0, 0.32, 0.6, 0.84, 1.02))], (graos(1.15, 90, 200, 2400, 1.1, 229)[::-1].copy() * 0.9, 0), *[(osso(620 - 42 * i, 0.16) * (0.4 + 0.06 * i), 0.18 + 0.095 * i) for i in range(10)], (sobe(44, 118, 1.15, 0.9, 0.04) * 0.5, 0)), 0.3, 0.16),
    "nhar4_talho": lambda: junta((ar_arma(0.24, 220, 3600, 0.5, 0.7), 0.08), (rosna(104, 0.26, 0.7, 230) * 0.5, 0.05), (osso(300, 0.18) * 0.6, 0.24), (toque(0.24, 84, ((240, 0.36, 0.05),), (0.8, 500, 3600)), 0.25)),
    "nhar4_salto": lambda: G.reverb(junta((rosna(86, 0.4, 0.9, 231) * 0.9, 0), (sopro(140, 1500, 0.4, 0.3, 0.08) * 0.7, 0.05), (crack(0.10, 260, 4600), 0.48), (thump(40, 0.8, 0.42, 0.4) * 1.5, 0.48), (graos(0.6, 50, 140, 1800, 0.5, 232), 0.52)), 0.3, 0.14),
    "nhar4_quatro": lambda: G.reverb(junta(*[(osso(f, 0.2), 0.02 * i) for i, f in enumerate((420, 330, 500, 270))], (ar_arma(0.2, 400, 4200, 0.6, 0.4), 0), (crack(0.10, 300, 5000), 0.23), (thump(46, 0.6, 0.42, 0.4) * 1.3, 0.23), (graos(0.4, 30, 180, 2200, 0.32, 233) * 0.8, 0.26)), 0.3, 0.14),
    "nhar4_estoura": lambda: G.reverb(junta((crack(0.14, 260, 6800) * 1.2, 0), (thump(40, 0.9, 0.42, 0.4) * 1.5, 0), *[(osso(700 - 48 * i, 0.12) * 0.7, 0.025 * i) for i in range(9)], (graos(0.8, 70, 300, 4200, 0.7, 234), 0.03), (rosna(70, 0.5, 0.7, 235) * 0.6, 0.02)), 0.35, 0.18),
    "nhar4_mortos": lambda: G.reverb(junta((crack(0.12, 240, 4400), 0), (thump(42, 0.8, 0.42, 0.4) * 1.4, 0), *[(osso(480 - 26 * i, 0.14) * 0.6, 0.03 * i) for i in range(8)], *[(rosna(92 + 14 * i, 0.7, 0.5, 236 + i) * 0.4, 0.05) for i in range(3)], (graos(0.8, 60, 160, 2200, 0.7, 239), 0.1)), 0.45, 0.24),
    "nhar4_volta": lambda: G.reverb(junta((volta(graos(0.6, 60, 260, 2600, 0.5, 240)) * 0.8, 0), (rosna(60, 0.7, 0.4, 241) * 0.5, 0), (sopro(300, 2400, 0.8, 0.2, 0.5) * 0.4, 0.1), (thump(56, 0.4, 0.5, 0.2) * 0.6, 0.5)), 0.4, 0.22),
    "g4_lamina": lambda: G.reverb(junta((ar_arma(0.3, 900, 9200, 0.5, 0.25, ((1840, 0.10), (2760, 0.06))), 0), (toque(0.5, 92, ((1240, 0.26, 0.16), (1870, 0.16, 0.12), (2790, 0.08, 0.08)), (0.8, 1600, 8600)), 0.16)), 0.35, 0.16),
    "g4_haste": lambda: G.reverb(junta((sobe(160, 420, 0.16, 0.12, 0.03) * 0.3, 0), (ar_arma(0.22, 1200, 9600, 0.6, 0.2, ((2100, 0.08),)), 0.02), (toque(0.36, 110, ((960, 0.2, 0.1), (1510, 0.12, 0.08)), (0.8, 1400, 8000)), 0.14), (sopro(300, 3800, 0.4, 0.03, 0.34) * 0.5, 0.15)), 0.3, 0.14),
    "g4_peso": lambda: G.reverb(junta((sopro(60, 700, 0.24, 0.18, 0.05) * 1.0, 0), (crack(0.10, 300, 5200), 0.2), (thump(34, 1.2, 0.4, 0.35) * 1.7, 0.2), (toque(0.2, 120, ((300, 0.34, 0.05), (480, 0.18, 0.03)), (0.8, 400, 2800)), 0.2), (graos(1.0, 80, 130, 1800, 0.85, 242), 0.24), (modos(0.9, ((58, 0.3, 0.4), (87, 0.16, 0.3)), 0.02), 0.22)), 0.35, 0.18),
    "g4_cobre": lambda: G.reverb(junta((ar_arma(0.34, 500, 6200, 0.55, 0.35), 0), (toque(0.9, 82, ((660, 0.34, 0.4), (993, 0.2, 0.32), (1487, 0.12, 0.22), (2210, 0.06, 0.14)), (0.7, 1200, 7000), None, 0.0, 0.004), 0.18)), 0.45, 0.24),
    "g4_farol": lambda: G.reverb(junta((sobe(196, 784, 0.34, 0.26, 0.06) * 0.24, 0), (vidro(1180, 0.9, 0.9) * 0.4, 0.3), (thump(66, 0.5, 0.45, 0.25), 0.3), (sopro(240, 2600, 0.8, 0.05, 0.6) * 0.5, 0.3)), 0.5, 0.28),
    "g4_punho": lambda: G.reverb(junta((toque(0.3, 88, ((410, 0.4, 0.09), (640, 0.24, 0.06), (980, 0.1, 0.04)), (0.9, 700, 4800)), 0), (toque(0.5, 58, ((330, 0.4, 0.14), (512, 0.2, 0.1)), (1.0, 500, 5200)), 0.11), (sopro(400, 5200, 0.5, 0.02, 0.44) * 0.6, 0.12), (graos(0.5, 34, 1200, 7600, 0.42, 243) * 0.6, 0.13)), 0.3, 0.14),
}
NEW.update(NOVAS)

# 0.10.15 (orientação 034): cada contato diz a matéria e o peso; o ar tem subida, giro, queda e pouso; Aethr ganha a respiração antes de soltar.
NOVAS = {
    # contato: um estalo curto, o corpo que recebe e só depois a arma soando. Nada de cauda longa, porque estes se repetem
    "toque5_lamina": lambda: junta((crack(0.05, 2200, 9800) * 0.9, 0), (sopro(500, 3600, 0.09, 0.004, 0.07) * 0.8, 0.004), (thump(96, 0.16, 0.5, 0.3) * 0.9, 0.006), (modos(0.26, ((1870, 0.10, 0.07), (2930, 0.06, 0.05)), 0.004), 0.012)),
    "toque5_haste": lambda: junta((crack(0.04, 1500, 8200), 0), (thump(128, 0.12, 0.6, 0.2) * 1.0, 0.003), (sopro(260, 1900, 0.10, 0.01, 0.08) * 0.8, 0.012), (osso(620, 0.10) * 0.5, 0.008)),
    "toque5_peso": lambda: junta((crack(0.07, 260, 4200) * 1.0, 0), (thump(38, 0.62, 0.42, 0.25) * 1.5, 0.004), (thump(88, 0.2, 0.5, 0.4) * 0.9, 0.004), (osso(230, 0.16) * 0.6, 0.02), (graos(0.5, 34, 140, 1500, 0.38, 501) * 0.7, 0.05)),
    "toque5_foice": lambda: junta((crack(0.05, 1800, 8800) * 0.7, 0), (volta(sopro(700, 4200, 0.12, 0.02, 0.06)) * 0.9, 0), (toque(0.22, 118, ((820, 0.20, 0.06), (1235, 0.10, 0.05)), (0.4, 1300, 6000)), 0.02), (sopro(240, 1400, 0.16, 0.03, 0.12) * 0.7, 0.06)), # prende e puxa
    "toque5_punho": lambda: junta((crack(0.05, 700, 5200), 0), (thump(84, 0.22, 0.5, 0.35) * 1.2, 0.003), (toque(0.14, 160, ((410, 0.26, 0.05), (655, 0.12, 0.04)), (0.4, 700, 3800)) * 0.7, 0.01)),
    # no ar
    "ar5_lanca": lambda: G.reverb(junta((graos(0.26, 26, 160, 2000, 0.22, 502) * 0.8, 0), (sobe(48, 170, 0.36, 0.2, 0.12) * 0.7, 0.04), (ar_arma(0.36, 300, 5200, 0.6, 0.5), 0.10)), 0.2, 0.10),
    "ar5_salto": lambda: junta((thump(58, 0.22, 0.4, 0.45) * 1.0, 0), (graos(0.24, 16, 200, 1900, 0.16, 503) * 0.6, 0.01), (sopro(180, 2600, 0.42, 0.10, 0.28) * 0.8, 0.05)),
    "ar5_giro": lambda: junta((sopro(220, 1700, 0.22, 0.09, 0.12) * 0.7, 0), (sopro(420, 3400, 0.18, 0.07, 0.10) * 0.6, 0.14)),
    "ar5_mergulho": lambda: junta((sopro(160, 900, 0.30, 0.22, 0.06) * 0.5, 0), (ar_arma(0.62, 240, 4600, 0.75, 0.6), 0.22), (sobe(210, 62, 0.6, 0.12, 0.2) * 0.4, 0.24)),
    "ar5_pouso_peso": lambda: G.reverb(junta((crack(0.10, 200, 4600) * 1.2, 0), (thump(31, 1.1, 0.4, 0.35) * 1.8, 0), (thump(66, 0.3, 0.5, 0.5) * 1.0, 0.01), (graos(0.9, 70, 120, 2100, 0.7, 504) * 0.9, 0.05), (osso(180, 0.2) * 0.6, 0.09)), 0.3, 0.14),
    "ar5_pouso_foice": lambda: G.reverb(junta((crack(0.06, 1200, 7600) * 0.8, 0), (thump(62, 0.34, 0.45, 0.35) * 1.2, 0.004), (ar_arma(0.34, 700, 7200, 0.25, 0.2), 0.01), (toque(0.5, 96, ((610, 0.22, 0.2), (915, 0.12, 0.16)), (0.4, 1100, 6000)) * 0.7, 0.05), (graos(0.5, 30, 260, 2600, 0.4, 505) * 0.7, 0.05)), 0.3, 0.14),
    # Aethr
    "aethr5_concentra": lambda: G.reverb(junta((volta(modos(0.5, ((588, 0.22, 0.16), (882, 0.14, 0.12), (1470, 0.06, 0.08)))) * 0.8, 0), (sobe(240, 1180, 0.44, 0.34, 0.03, 2.2) * 0.20, 0.02), (volta(sopro(900, 6400, 0.4, 0.02, 0.34)) * 0.35, 0.05)), 0.25, 0.12),
    "aethr5_traco": lambda: G.reverb(junta((volta(vidro(1500, 0.10, 0.8, 0.05)) * 0.6, 0), (crack(0.04, 2600, 9800) * 0.8, 0.08), (vidro(1240, 0.4, 0.8, 0.14) * 0.6, 0.085), (thump(84, 0.16, 0.5, 0.2) * 0.7, 0.085)), 0.25, 0.14),
    "aethr5_ceu": lambda: G.reverb(junta((crack(0.14, 180, 2600) * 0.7, 0.10), (graos(1.4, 46, 200, 2600, 1.2, 506) * 0.5, 0.1), (cacos(1.0, 14, 900, 3200, 0.8) * 0.5, 0.15), (modos(1.9, ((73.4, 0.40, 1.0), (110, 0.24, 0.9), (220, 0.08, 0.7), (554, 0.04, 0.6)), 0.006), 0.12), (sopro(80, 620, 1.7, 1.0, 0.5) * 0.8, 0.1)), 0.6, 0.3),
    "aethr5_firmamento": lambda: G.reverb(junta((crack(0.14, 220, 7600) * 1.3, 0), (thump(28, 1.6, 0.4, 0.3) * 2.0, 0), (thump(56, 0.5, 0.5, 0.5) * 1.1, 0.01), (graos(1.5, 110, 110, 2200, 1.2, 507) * 0.9, 0.06), (cacos(1.4, 34, 1100, 5200, 1.0) * 0.7, 0.10), (modos(1.8, ((55, 0.4, 0.8), (82.4, 0.22, 0.7), (164.8, 0.08, 0.5)), 0.01), 0.03)), 0.6, 0.3),
}
NEW.update(NOVAS)


# 0.10.16 (orientação 035): a sequência no ar. O Shunpo tem partida (tranco e poeira), a voz do poder por cima e chegada (o ar que freia); a queda
# conjunta tem um impacto só, com corpo, pedra e a pedra que torna a cair. Nada soa no meio do caminho: o corpo não está lá
NOVAS = {
    "ar6_sobe": lambda: junta((sobe(70, 230, 0.42, 0.10, 0.26) * 0.55, 0), (sopro(200, 2200, 0.5, 0.08, 0.38) * 0.7, 0), (graos(0.4, 18, 300, 2400, 0.3, 601) * 0.5, 0.02)),
    "ar6_parte": lambda: junta((sobe(140, 64, 0.10, 0.03, 0.05) * 0.4, 0), (thump(70, 0.24, 0.5, 0.45) * 1.1, 0.08), (crack(0.05, 500, 5200) * 0.7, 0.08), (volta(sopro(700, 6800, 0.20, 0.03, 0.15)) * 0.9, 0.05), (graos(0.32, 26, 260, 2600, 0.22, 602) * 0.7, 0.10)),
    "ar6_chega": lambda: junta((volta(sopro(500, 5600, 0.12, 0.01, 0.10)) * 0.9, 0), (sopro(160, 1300, 0.20, 0.01, 0.16) * 0.9, 0.11), (modos(0.24, ((1240, 0.08, 0.07), (1870, 0.05, 0.05)), 0.004), 0.12)),
    "ar6_fenda": lambda: G.reverb(junta((volta(vidro(1320, 0.16, 0.7, 0.06)) * 0.5, 0), (crack(0.08, 1800, 9400) * 0.7, 0.10), (sobe(980, 180, 0.3, 0.01, 0.22) * 0.22, 0.10), (modos(0.5, ((588, 0.10, 0.16), (882, 0.06, 0.12)), 0.004), 0.12)), 0.3, 0.16),
    "ar6_vento": lambda: junta((sopro(260, 2100, 0.22, 0.12, 0.08) * 0.9, 0), (sopro(520, 3900, 0.24, 0.10, 0.12) * 0.8, 0.12), (sobe(320, 760, 0.26, 0.12, 0.10) * 0.12, 0.05)),
    "ar6_sombra": lambda: junta((rosna(74, 0.34, 0.5, 603) * 0.5, 0), (volta(graos(0.3, 26, 180, 1500, 0.26, 604)) * 0.8, 0), (sopro(90, 700, 0.36, 0.05, 0.28) * 0.8, 0.10)),
    "ar6_impacto_peso": lambda: G.reverb(junta((crack(0.12, 180, 5200) * 1.3, 0), (thump(27, 1.4, 0.4, 0.35) * 2.0, 0), (thump(58, 0.4, 0.5, 0.5) * 1.2, 0.01), (osso(170, 0.22) * 0.7, 0.012), (graos(1.2, 95, 110, 2300, 0.9, 605) * 1.0, 0.05), *[(toque(0.18, 118 - 16 * i, ((290 - 34 * i, 0.3, 0.04), (470 - 44 * i, 0.16, 0.03)), (0.8, 400, 3000)) * (0.6 - 0.12 * i), 0.34 + 0.13 * i) for i in range(3)]), 0.35, 0.16),
    "ar6_impacto_foice": lambda: G.reverb(junta((crack(0.08, 900, 7800) * 1.0, 0), (thump(40, 0.8, 0.42, 0.35) * 1.6, 0), (toque(0.6, 92, ((590, 0.24, 0.24), (885, 0.13, 0.18), (1330, 0.06, 0.12)), (0.6, 1000, 6400)) * 0.8, 0.015), (ar_arma(0.4, 600, 6800, 0.3, 0.2) * 0.8, 0.03), (graos(0.8, 52, 220, 2600, 0.6, 606) * 0.8, 0.05)), 0.32, 0.15),
}
NEW.update(NOVAS)


# 0.10.17 (orientação 036): a criatura rompe o combo. Matéria que trava e um sopro curto para fora: nem o aparo de quem joga, nem a postura que quebra
NOVAS = {
    "ar7_rompe": lambda: junta((volta(graos(0.10, 12, 300, 2200, 0.08, 701)) * 0.7, 0), (crack(0.05, 380, 3600) * 0.8, 0.08), (toque(0.24, 132, ((372, 0.30, 0.06), (558, 0.16, 0.05)), (0.4, 500, 2800)), 0.082), (sopro(240, 1900, 0.22, 0.02, 0.18) * 0.8, 0.09)),
}
NEW.update(NOVAS)


# 0.10.18 (orientação 037): a Marreta e a Foice Colossais em camadas que não se repetem. O Epic Fight toca a passagem (golpe_) quando a janela
# abre e a ressonância (impacto_) no contato; o estilo põe por cima só o estalo (toque8_). O pico do ar fica logo no começo do arquivo, junto da
# lâmina. Uma lista de sons são variações do mesmo nome: o jogo sorteia uma por vez
def peso_ar(k): return lambda: junta((ar_arma(0.40, 34, 420 + 60 * k, 0.22, 1.0, (), ((88 + 6 * k, 0.10, 0.12),)), 0), (sopro(70, 300, 0.34, 0.05, 0.26) * 0.7, 0.04))
def peso_metal(k):  # sem estalo: massa, metal grave desafinado e um rabo curto
    f = 104 + 7 * k
    return lambda: G.reverb(junta((thump(34 + 2 * k, 0.55, 0.42, 0.20) * 1.4, 0), (modos(0.72, ((f, 0.36, 0.24), (f * 1.51, 0.22, 0.18), (f * 2.37, 0.12, 0.11), (f * 3.9, 0.05, 0.06)), 0.007), 0.012), (graos(0.34, 16, 130, 1300, 0.26, 810 + k) * 0.5, 0.05)), 0.16, 0.10)
def peso_toque(k): return lambda: junta((crack(0.045, 240 + 60 * k, 3600) * 1.1, 0), (thump(82 + 8 * k, 0.13, 0.5, 0.4) * 1.0, 0.002), (osso(210 + 26 * k, 0.09) * 0.5, 0.008))
def foice_ar(k): return lambda: junta((ar_arma(0.26, 1500 + 160 * k, 8600, 0.26, 0.0, ((1480 + 120 * k, 0.05),)), 0), (sopro(2600, 9000, 0.16, 0.02, 0.13) * 0.35, 0.05))
def foice_metal(k):  # o corte já passou: o metal volta, agudo, e apaga
    f = 1180 + 90 * k
    return lambda: junta((modos(0.42, ((f, 0.20, 0.13), (f * 1.52, 0.13, 0.10), (f * 2.41, 0.06, 0.06)), 0.005), 0.035), (volta(sopro(1800, 7600, 0.12, 0.02, 0.08)) * 0.45, 0.05), (thump(128, 0.10, 0.5, 0.25) * 0.4, 0))
def foice_toque(k): return lambda: junta((crack(0.026, 2600 + 240 * k, 10500) * 1.0, 0), (sopro(900 + 120 * k, 5200, 0.07, 0.003, 0.05) * 0.9, 0.003), (thump(150, 0.07, 0.5, 0.2) * 0.45, 0.002))
NOVAS = {
    "golpe_decima_batida_colossal": [peso_ar(k) for k in range(3)], "impacto_decima_batida_colossal": [peso_metal(k) for k in range(3)], "toque8_peso": [peso_toque(k) for k in range(3)],
    "golpe_lua_cobre_colossal": [foice_ar(k) for k in range(4)], "impacto_lua_cobre_colossal": [foice_metal(k) for k in range(4)], "toque8_foice": [foice_toque(k) for k in range(4)],
    # quem fecha a sequência: mais fundo na Marreta, dois fios na Foice
    "toque8_peso_fim": lambda: G.reverb(junta((crack(0.08, 180, 4400) * 1.3, 0), (thump(29, 0.72, 0.42, 0.3) * 1.8, 0.002), (thump(70, 0.22, 0.5, 0.45) * 1.0, 0.004), (osso(170, 0.16) * 0.6, 0.02), (graos(0.4, 30, 130, 1700, 0.3, 820) * 0.6, 0.06)), 0.2, 0.12),
    "toque8_foice_fim": lambda: junta((crack(0.03, 2200, 10500), 0), (sopro(800, 5200, 0.09, 0.003, 0.07), 0.003), (thump(96, 0.16, 0.5, 0.3) * 0.8, 0.002), (crack(0.024, 3200, 11000) * 0.6, 0.085), (modos(0.5, ((980, 0.16, 0.17), (1475, 0.10, 0.12)), 0.005), 0.09)),
    # no ar: a arma se arma antes do corte, e a queda tem voz própria até o chão, que é outro som
    "ar8_arma_peso": lambda: junta((sopro(50, 360, 0.26, 0.17, 0.07) * 1.0, 0), (sobe(58, 92, 0.24, 0.12, 0.08) * 0.35, 0)),
    "ar8_arma_foice": lambda: junta((sopro(1100, 5200, 0.18, 0.12, 0.05) * 0.8, 0), (modos(0.16, ((1620, 0.07, 0.05),)), 0.10)),
    "ar8_desce_peso": lambda: junta((sopro(60, 520, 0.62, 0.46, 0.12) * 1.1, 0), (sobe(128, 44, 0.60, 0.18, 0.14) * 0.6, 0.02), (graos(0.3, 10, 160, 900, 0.24, 830) * 0.3, 0.1)),
    "ar8_desce_foice": lambda: junta((sopro(900, 6800, 0.56, 0.42, 0.10) * 0.9, 0), (sobe(720, 1650, 0.50, 0.30, 0.12) * 0.10, 0.04), (sopro(200, 900, 0.5, 0.36, 0.10) * 0.4, 0)),
}
NEW.update(NOVAS)


# 0.10.19 (orientação 038): a matéria de quem apanha, por cima do contato da arma. Pedra estala e solta grão; metal responde curto e desafinado.
def toque_pedra(k): return lambda: junta((crack(0.05, 380 + 70 * k, 4200) * 1.0, 0), (osso(250 + 40 * k, 0.07) * 0.6, 0.004), (graos(0.26, 15, 240, 2300, 0.18, 910 + k) * 0.5, 0.02))
def toque_metal(k):
    f = 560 + 70 * k
    return lambda: junta((crack(0.02, 1500, 8200) * 0.7, 0), (modos(0.34, ((f, 0.24, 0.10), (f * 1.47, 0.16, 0.08), (f * 2.63, 0.09, 0.05), (f * 4.1, 0.04, 0.03)), 0.003), 0.001), (thump(140, 0.08, 0.5, 0.25) * 0.4, 0))
NOVAS = {"toque9_pedra": [toque_pedra(k) for k in range(3)], "toque9_metal": [toque_metal(k) for k in range(3)]}
NEW.update(NOVAS)


# 0.10.20 (orientação 039): carne e pano abafam, sem estalo; o corpo que cai do alto; e o desfecho, que segue o gesto (Marreta: raspa, sobe, assenta no
# ombro a 1,1 s; Foice: o metal acorda na subida e um só corte de ar a 0,94 s)
def toque_carne(k): return lambda: junta((thump(96 + 10 * k, 0.12, 0.45, 0.25) * 0.9, 0), (sopro(180 + 40 * k, 1100, 0.10, 0.004, 0.08) * 0.8, 0.002), (graos(0.12, 9, 160, 900, 0.09, 920 + k) * 0.35, 0.008))
NOVAS = {
    "toque20_carne": [toque_carne(k) for k in range(3)],
    "queda20_corpo": lambda: junta((thump(52, 0.42, 0.45, 0.35) * 1.4, 0), (osso(150, 0.12) * 0.4, 0.01), (graos(0.5, 34, 130, 1500, 0.4, 930) * 0.7, 0.02), (thump(74, 0.16, 0.5, 0.3) * 0.5, 0.13)),
    "desfecho20_peso": lambda: junta((graos(0.36, 26, 140, 1300, 0.28, 931) * 0.6, 0.24), (sopro(60, 420, 0.50, 0.34, 0.12) * 0.7, 0.52), (thump(66, 0.24, 0.45, 0.3) * 1.0, 1.10), (modos(0.5, ((118, 0.20, 0.20), (178, 0.12, 0.15), (280, 0.06, 0.09)), 0.006), 1.11)),
    "desfecho20_foice": lambda: junta((modos(0.6, ((1180, 0.05, 0.22), (1794, 0.03, 0.17)), 0.05), 0.42), (sopro(300, 1700, 0.40, 0.28, 0.10) * 0.4, 0.50), (ar_arma(0.26, 1500, 8200, 0.26, 0.0, ((1480, 0.05),)) * 0.9, 0.86), (modos(0.7, ((980, 0.10, 0.26), (1490, 0.06, 0.20), (2360, 0.03, 0.12)), 0.004), 0.95)),
}
NEW.update(NOVAS)


# 0.10.21 (orientação 040): a Espada Grande é madeira grossa, osso e ferro: chapa que empurra ar, bate cheia e range. Entre o metal surdo da Marreta e o
# agudo da Foice. O desfecho segue o gesto: a folha assenta, sai do chão a 0,8 s e cai no ombro a 1,32 s
def folha_ar(k): return lambda: junta((ar_arma(0.36, 90 + 14 * k, 1250 + 120 * k, 0.24, 0.6, (), ((132 + 9 * k, 0.12, 0.10), (208 + 12 * k, 0.05, 0.07))), 0), (sopro(240, 900, 0.30, 0.06, 0.22) * 0.5, 0.05))
def folha_corpo(k):
    f = 168 + 11 * k
    return lambda: G.reverb(junta((thump(52 + 3 * k, 0.34, 0.42, 0.25) * 1.2, 0), (modos(0.50, ((f, 0.32, 0.13), (f * 1.58, 0.20, 0.09), (f * 2.74, 0.10, 0.05), (f * 5.1, 0.03, 0.05)), 0.004), 0.010), (graos(0.28, 18, 260, 2600, 0.20, 1010 + k) * 0.5, 0.04)), 0.14, 0.08)
def folha_toque(k): return lambda: junta((crack(0.040, 520 + 90 * k, 5600) * 1.0, 0), (osso(290 + 34 * k, 0.10) * 0.8, 0.003), (thump(104 + 9 * k, 0.12, 0.5, 0.35) * 0.9, 0.002))
NOVAS = {
    "golpe_costela_acude_colossal": [folha_ar(k) for k in range(3)], "impacto_costela_acude_colossal": [folha_corpo(k) for k in range(3)], "toque21_folha": [folha_toque(k) for k in range(3)],
    "toque21_folha_fim": lambda: G.reverb(junta((crack(0.06, 380, 5200) * 1.2, 0), (thump(43, 0.50, 0.42, 0.3) * 1.6, 0.002), (osso(214, 0.18) * 0.9, 0.006), (modos(0.6, ((151, 0.26, 0.18), (243, 0.15, 0.12), (402, 0.07, 0.08)), 0.005), 0.02), (graos(0.36, 26, 220, 2400, 0.28, 1020) * 0.6, 0.06)), 0.18, 0.10),
    "ar8_arma_folha": lambda: junta((sopro(130, 760, 0.22, 0.14, 0.06) * 0.9, 0), (modos(0.18, ((196, 0.10, 0.06), (311, 0.05, 0.04))), 0.04)),
    "ar8_desce_folha": lambda: junta((sopro(120, 1300, 0.60, 0.45, 0.11) * 1.0, 0), (sobe(236, 88, 0.56, 0.20, 0.12) * 0.32, 0.02), (graos(0.36, 14, 300, 1500, 0.30, 1021) * 0.25, 0.08)),
    "ar5_pouso_folha": lambda: G.reverb(junta((crack(0.08, 420, 5600) * 1.1, 0), (thump(42, 0.7, 0.42, 0.35) * 1.6, 0), (osso(196, 0.18) * 0.9, 0.008), (graos(0.7, 52, 200, 2500, 0.55, 1022) * 0.8, 0.05)), 0.28, 0.13),
    "ar6_impacto_folha": lambda: G.reverb(junta((crack(0.10, 320, 6000) * 1.2, 0), (thump(33, 1.1, 0.4, 0.35) * 1.8, 0), (osso(172, 0.24) * 1.0, 0.010), (modos(0.9, ((126, 0.24, 0.30), (201, 0.14, 0.22), (338, 0.07, 0.14)), 0.006), 0.02), (graos(1.0, 74, 160, 2500, 0.75, 1023) * 0.9, 0.05), (sopro(500, 2600, 0.7, 0.10, 0.55) * 0.35, 0.16)), 0.33, 0.15),
    "desfecho21_folha": lambda: junta((modos(0.4, ((168, 0.08, 0.14), (266, 0.05, 0.10)), 0.02), 0.42), (graos(0.24, 18, 240, 1900, 0.18, 1024) * 0.5, 0.80), (sopro(140, 800, 0.40, 0.26, 0.10) * 0.55, 0.90), (thump(88, 0.18, 0.45, 0.3) * 0.9, 1.32), (osso(236, 0.12) * 0.5, 1.322)),
}
NEW.update(NOVAS)


# 0.10.22 (orientação 041): Horizonte Partido. Um fio só, muito fino, que ao passar se parte em duas notas vizinhas; quase sem grave. O som comum da lâmina
# (golpe_ e impacto_horizonte_partido) é também o da campanha e não muda: estes entram só no combate novo.
def linha(d, f, k=0): return modos(d, ((f, 0.10, 0.16), (f * 1.059, 0.09, 0.20), (f * 2.41, 0.03, 0.07)), 0.006) * (1 - 0.08 * k)
def corte_linha(k): return lambda: junta((sopro(2400 + 260 * k, 10500, 0.17, 0.10, 0.05) * 0.9, 0.06), (sopro(700, 2600, 0.14, 0.08, 0.05) * 0.35, 0.07), (linha(0.55, 1960 + 150 * k), 0.17))
def corte_toque(k): return lambda: junta((crack(0.018, 3600 + 300 * k, 11500) * 0.9, 0), (sopro(1500 + 160 * k, 7200, 0.06, 0.002, 0.045) * 0.8, 0.002), (thump(190, 0.05, 0.5, 0.15) * 0.3, 0.001), (linha(0.34, 2350 + 170 * k, 2) * 0.7, 0.03))
NOVAS = {
    "corte22_linha": [corte_linha(k) for k in range(4)], "toque22_corte": [corte_toque(k) for k in range(4)],
    "corte22_espera": [lambda: junta((modos(0.10, ((3100, 0.10, 0.02), (4650, 0.05, 0.015)), 0.001), 0.13), (sopro(3000, 11000, 0.16, 0.10, 0.045) * 1.1, 0.33), (sopro(420, 1800, 0.18, 0.10, 0.07) * 0.5, 0.33), (linha(0.9, 1480) * 1.3, 0.45)),
                       lambda: junta((modos(0.10, ((2900, 0.10, 0.02), (4400, 0.05, 0.015)), 0.001), 0.13), (sopro(2800, 10500, 0.16, 0.10, 0.045) * 1.1, 0.33), (sopro(400, 1700, 0.18, 0.10, 0.07) * 0.5, 0.33), (linha(0.9, 1560) * 1.3, 0.45))],
    "toque22_corte_fim": lambda: junta((crack(0.022, 3200, 11500), 0), (sopro(1100, 6800, 0.08, 0.002, 0.06) * 0.9, 0.002), (thump(130, 0.10, 0.5, 0.2) * 0.6, 0.002), (crack(0.016, 4200, 12000) * 0.7, 0.07), (linha(0.8, 1720) * 1.1, 0.075)),
    "ar8_arma_corte": lambda: junta((sopro(1800, 7600, 0.13, 0.08, 0.04) * 0.6, 0), (modos(0.10, ((2700, 0.05, 0.03),), 0.002), 0.07)),
    "ar8_desce_corte": lambda: junta((sopro(1500, 9200, 0.54, 0.42, 0.09) * 0.8, 0), (sobe(1960, 980, 0.50, 0.26, 0.12) * 0.09, 0.03), (sobe(2075, 1040, 0.50, 0.26, 0.12) * 0.08, 0.03)),
    "ar5_pouso_corte": lambda: G.reverb(junta((crack(0.035, 2200, 9800) * 0.8, 0), (thump(92, 0.20, 0.45, 0.3) * 0.8, 0.002), (sopro(1600, 9000, 0.22, 0.05, 0.14) * 0.6, 0.02), (linha(0.7, 1640), 0.05), (graos(0.3, 16, 500, 3600, 0.22, 1101) * 0.45, 0.04)), 0.24, 0.12),
    "ar6_impacto_corte": lambda: G.reverb(junta((crack(0.05, 1700, 9800) * 1.0, 0), (thump(64, 0.46, 0.42, 0.3) * 1.2, 0), (linha(1.2, 1240) * 1.4, 0.012), (linha(1.1, 1240 / 1.335) * 1.1, 0.10), (graos(0.6, 34, 320, 3200, 0.42, 1102) * 0.6, 0.05)), 0.30, 0.15),
    "desfecho22_corte": lambda: junta((sopro(500, 2600, 0.34, 0.22, 0.10) * 0.3, 0.20), (sopro(2200, 9800, 0.14, 0.08, 0.05) * 0.8, 0.62), (linha(0.7, 1960) * 0.7, 0.70), (sopro(2600, 8200, 0.40, 0.30, 0.08) * 0.28, 1.20), (modos(0.14, ((1750, 0.14, 0.03), (2630, 0.07, 0.02)), 0.001), 1.66)),
}
NEW.update(NOVAS)

# 0.10.23 (orientação 042): o enlace. A habilidade sai pela arma no primeiro golpe que acerta: som curto, seco no começo e com a matéria só no fim, porque o contato
# da arma já soa no mesmo instante. Nenhum passa de um segundo.
NOVAS = {
    "enlace23_fogo": [(lambda k: lambda: junta((sopro(260, 1500 + 200 * k, 0.34, 0.05, 0.24) * 0.9, 0.07), (thump(96, 0.16, 0.5, 0.3) * 0.6, 0.12), (graos(0.32, 14, 900, 5200, 0.26, 1201 + k) * 0.5, 0.12)))(k) for k in range(2)],
    "enlace23_agua": [(lambda k: lambda: junta((sopro(320, 1300, 0.36, 0.20, 0.12) * 0.8, 0.03), (sobe(300 + 40 * k, 620, 0.18, 0.02, 0.12) * 0.22, 0.16), (sopro(1400, 5200, 0.22, 0.03, 0.16) * 0.45, 0.20)))(k) for k in range(2)],
    "enlace23_terra": [(lambda k: lambda: junta((thump(70 - 6 * k, 0.34, 0.45, 0.4) * 1.1, 0.13), (crack(0.07, 420, 2400) * 0.9, 0.13), (graos(0.5, 24, 240, 1800, 0.36, 1211 + k) * 0.7, 0.17)))(k) for k in range(2)],
    "enlace23_ar": [(lambda k: lambda: junta((sopro(1100, 5200 + 400 * k, 0.12, 0.04, 0.06) * 0.8, 0.06), (sopro(1500, 6800 + 400 * k, 0.14, 0.04, 0.08) * 0.8, 0.21)))(k) for k in range(2)],
    "enlace23_aethr": [(lambda k: lambda: junta((modos(0.10, ((1240, 0.12, 0.02), (1860, 0.06, 0.015)), 0.001), 0.02), (volta(sopro(700, 3600, 0.20, 0.03, 0.15)) * 0.5, 0.10), (thump(58, 0.22, 0.3, 0.15) * 0.8, 0.29), (modos(0.6, ((620 + 40 * k, 0.12, 0.22), (931 + 60 * k, 0.07, 0.18)), 0.004), 0.29)))(k) for k in range(2)],
    "enlace23_nhar": [(lambda k: lambda: junta((graos(0.22, 18, 700, 3800, 0.18, 1221 + k) * 0.8, 0.06), (crack(0.05, 600, 3000) * 0.8, 0.14), (sobe(150 - 14 * k, 84, 0.34, 0.03, 0.24) * 0.35, 0.13), (sopro(280, 1100, 0.30, 0.06, 0.20) * 0.5, 0.14)))(k) for k in range(2)],
}
NEW.update(NOVAS)


# 0.10.24 (orientação 043): Lança de Patrulha e Punhos do Fundidor. A Lança é freixo e ferro: o ar fino que a ponta abre, o furo seco e a madeira que vibra
# depois. Os Punhos são corpo e metal quente: pano que estala, pancada cheia e uma brasa que chia. O arremesso tem cinco tempos: solta, crava, parede,
# volta e mão. O desfecho da Lança sacode a ponta a 0,76 s e deita a haste no ombro a 1,24 s; o dos Punhos bate uma
# manopla na outra a 1,2 s
def freixo(d, f, k=0): return modos(d, ((f, 0.20, 0.09), (f * 2.02, 0.10, 0.06), (f * 3.35, 0.05, 0.035)), 0.003) * (1 - 0.06 * k)
def haste_ar(k): return lambda: junta((sopro(1500 + 220 * k, 8200, 0.13, 0.09, 0.035) * 0.85, 0.03), (sopro(420, 1500, 0.12, 0.08, 0.035) * 0.35, 0.04), (freixo(0.18, 310 + 24 * k, k) * 0.5, 0.15))
def haste_toque(k): return lambda: junta((crack(0.016, 2400 + 260 * k, 9800) * 0.9, 0), (thump(150 + 12 * k, 0.07, 0.5, 0.3) * 0.7, 0.001), (sopro(900, 3600, 0.05, 0.002, 0.04) * 0.6, 0.003), (freixo(0.26, 268 + 22 * k, k) * 0.9, 0.014))
def punho_ar(k): return lambda: junta((sopro(240 + 40 * k, 1700, 0.15, 0.09, 0.05) * 0.9, 0.02), (crack(0.022, 700, 3400) * 0.25, 0.13), (graos(0.10, 7, 500, 2600, 0.07, 1301 + k) * 0.3, 0.05))
def punho_toque(k): return lambda: junta((crack(0.030, 300 + 70 * k, 3800) * 0.9, 0), (thump(96 + 9 * k, 0.14, 0.5, 0.35) * 1.2, 0.001), (modos(0.16, ((410 + 26 * k, 0.16, 0.04), (655 + 30 * k, 0.09, 0.03)), 0.003), 0.004), (sopro(1800, 6800, 0.14, 0.01, 0.11) * 0.22, 0.03))
NOVAS = {
    "haste24_ar": [haste_ar(k) for k in range(4)], "toque24_haste": [haste_toque(k) for k in range(4)],
    "toque24_haste_fim": lambda: G.reverb(junta((crack(0.024, 1900, 9200) * 1.1, 0), (thump(78, 0.20, 0.5, 0.35) * 1.2, 0.001), (osso(240, 0.10) * 0.5, 0.006), (freixo(0.55, 208) * 1.4, 0.016), (sopro(700, 4200, 0.18, 0.02, 0.14) * 0.5, 0.05)), 0.2, 0.08),
    "ar8_arma_haste": lambda: junta((sopro(900, 4800, 0.14, 0.09, 0.04) * 0.6, 0), (freixo(0.12, 340) * 0.5, 0.05)),
    "ar8_desce_haste": lambda: junta((sopro(1200, 7600, 0.54, 0.43, 0.08) * 0.8, 0), (sobe(560, 1380, 0.50, 0.30, 0.10) * 0.10, 0.03), (sopro(180, 800, 0.5, 0.36, 0.10) * 0.3, 0)),
    "ar5_pouso_haste": lambda: G.reverb(junta((crack(0.045, 900, 7600) * 0.9, 0), (thump(68, 0.34, 0.45, 0.3) * 1.1, 0.001), (freixo(0.5, 186) * 1.3, 0.012), (graos(0.45, 26, 260, 2800, 0.34, 1311) * 0.6, 0.04)), 0.24, 0.10),
    "ar6_impacto_haste": lambda: G.reverb(junta((crack(0.07, 700, 8200) * 1.1, 0), (thump(46, 0.7, 0.42, 0.32) * 1.5, 0), (freixo(0.8, 152) * 1.6, 0.012), (graos(0.8, 52, 180, 2500, 0.6, 1312) * 0.8, 0.05)), 0.30, 0.14),
    "desfecho24_haste": lambda: junta((graos(0.14, 10, 260, 1700, 0.10, 1313) * 0.5, 0.20), (sopro(900, 5600, 0.17, 0.10, 0.05) * 0.8, 0.65), (freixo(0.16, 300) * 0.6, 0.77), (sopro(400, 1900, 0.26, 0.16, 0.08) * 0.3, 1.02), (thump(110, 0.14, 0.45, 0.3) * 0.6, 1.24), (freixo(0.4, 214) * 0.9, 1.245)),
    "punho24_ar": [punho_ar(k) for k in range(4)], "toque24_punho": [punho_toque(k) for k in range(5)],
    "toque24_punho_fim": lambda: G.reverb(junta((crack(0.05, 240, 4200) * 1.2, 0), (thump(48, 0.42, 0.45, 0.35) * 1.8, 0.001), (thump(104, 0.16, 0.5, 0.4) * 1.0, 0.003), (modos(0.42, ((292, 0.26, 0.10), (468, 0.16, 0.07), (771, 0.08, 0.05)), 0.004), 0.008), (sopro(1500, 7200, 0.30, 0.02, 0.24) * 0.35, 0.05)), 0.2, 0.09),
    "ar8_arma_punho": lambda: junta((sopro(260, 1500, 0.13, 0.08, 0.04) * 0.8, 0), (graos(0.08, 6, 600, 2600, 0.05, 1321) * 0.3, 0.03)),
    "ar8_desce_punho": lambda: junta((sopro(110, 1100, 0.56, 0.44, 0.10) * 1.0, 0), (sobe(210, 74, 0.54, 0.20, 0.12) * 0.40, 0.02), (sopro(1600, 6200, 0.50, 0.38, 0.10) * 0.25, 0.04)),
    "ar5_pouso_punho": lambda: G.reverb(junta((crack(0.09, 260, 4600) * 1.2, 0), (thump(40, 0.6, 0.42, 0.35) * 1.7, 0), (thump(86, 0.2, 0.5, 0.4) * 0.9, 0.05), (graos(0.7, 48, 150, 2200, 0.52, 1322) * 0.8, 0.04)), 0.26, 0.12),
    "ar6_impacto_punho": lambda: G.reverb(junta((crack(0.10, 220, 5000) * 1.3, 0), (thump(32, 1.0, 0.4, 0.35) * 1.9, 0), (thump(70, 0.3, 0.5, 0.45) * 1.0, 0.07), (modos(0.7, ((233, 0.22, 0.18), (372, 0.13, 0.13), (610, 0.06, 0.08)), 0.005), 0.01), (graos(1.0, 78, 120, 2300, 0.75, 1323) * 0.9, 0.05)), 0.32, 0.15),
    "desfecho24_punho": lambda: junta((sopro(200, 1000, 0.34, 0.14, 0.18) * 0.4, 0.14), (graos(0.12, 8, 300, 1700, 0.09, 1324) * 0.3, 0.60), (graos(0.12, 8, 300, 1700, 0.09, 1325) * 0.3, 0.82), (crack(0.028, 420, 4200) * 0.8, 1.19), (thump(98, 0.16, 0.5, 0.35) * 1.0, 1.19), (modos(0.5, ((404, 0.20, 0.15), (642, 0.12, 0.10)), 0.004), 1.194), (sopro(1500, 5200, 0.42, 0.10, 0.30) * 0.25, 1.28)),
    "lanca24_solta": lambda: junta((sopro(300, 2400, 0.16, 0.10, 0.05) * 1.0, 0), (sopro(1400, 9200, 0.30, 0.06, 0.22) * 0.9, 0.10), (freixo(0.34, 262) * 1.0, 0.13), (sobe(920, 480, 0.30, 0.03, 0.24) * 0.10, 0.12)),
    "lanca24_crava": [(lambda k: lambda: G.reverb(junta((crack(0.030, 1600, 9000) * 1.1, 0), (thump(58 - 4 * k, 0.34, 0.45, 0.35) * 1.7, 0.001), (osso(196 + 18 * k, 0.16) * 0.8, 0.008), (freixo(0.7, 172 + 12 * k) * 1.6, 0.02), (graos(0.18, 12, 220, 1500, 0.14, 1331 + k) * 0.5, 0.02)), 0.18, 0.08))(k) for k in range(2)],
    "lanca24_parede": lambda: G.reverb(junta((crack(0.08, 420, 6400) * 1.2, 0), (thump(38, 0.6, 0.42, 0.35) * 1.8, 0), (freixo(0.9, 148) * 1.8, 0.014), (graos(0.7, 46, 200, 2600, 0.5, 1333) * 0.9, 0.03)), 0.28, 0.13),
    "lanca24_volta": lambda: junta((graos(0.10, 9, 300, 1900, 0.07, 1334) * 0.6, 0), (crack(0.02, 900, 5200) * 0.5, 0.05), *[(sopro(700 + 90 * i, 3600, 0.10, 0.05, 0.04) * 0.6, 0.08 + 0.085 * i) for i in range(5)]),
    "lanca24_mao": lambda: junta((crack(0.018, 600, 3600) * 0.7, 0), (thump(118, 0.10, 0.5, 0.3) * 0.8, 0.001), (freixo(0.30, 232) * 1.0, 0.006)),
}
NEW.update(NOVAS)


# 0.10.25 (orientação 044): o choque do aparo. Um estalo seco primeiro, a voz da arma que defendeu logo atrás e caudas curtas, para dois aparos seguidos não
# virarem uma massa só. O grave e a bota são camadas à parte: só entram no peso certo
def aparo_aco(k): return lambda: junta((crack(0.012, 2600 + 300 * k, 11000) * 1.1, 0), (modos(0.34, ((1480 + 90 * k, 0.20, 0.07), (2310 + 140 * k, 0.13, 0.055), (3720 + 170 * k, 0.07, 0.035)), 0.001), 0.002), (sopro(3200, 9000, 0.12, 0.004, 0.10) * 0.35, 0.012), (thump(170, 0.06, 0.5, 0.3) * 0.6, 0.001))
def aparo_haste(k): return lambda: junta((crack(0.020, 1300 + 200 * k, 7200) * 1.0, 0), (freixo(0.30, 330 + 30 * k) * 1.8, 0.002), (thump(140, 0.08, 0.5, 0.3) * 0.7, 0.001), (modos(0.18, ((1220 + 60 * k, 0.09, 0.05), (1905 + 80 * k, 0.05, 0.03)), 0.001), 0.004))
def aparo_peso(k): return lambda: junta((crack(0.034, 620 + 80 * k, 5600) * 1.2, 0), (thump(74 + 6 * k, 0.24, 0.45, 0.35) * 1.5, 0.001), (modos(0.48, ((418 + 24 * k, 0.22, 0.12), (689 + 30 * k, 0.14, 0.09), (1130 + 50 * k, 0.07, 0.05)), 0.002), 0.004))
def aparo_punho(k): return lambda: junta((crack(0.022, 480 + 90 * k, 5200) * 1.1, 0), (thump(116 + 8 * k, 0.12, 0.5, 0.35) * 1.2, 0.001), (modos(0.24, ((612 + 40 * k, 0.17, 0.06), (980 + 50 * k, 0.10, 0.045)), 0.002), 0.003))
def aparo_arcano(k): return lambda: junta((crack(0.010, 3400, 12000) * 0.7, 0), (modos(0.42, ((1047 + 60 * k, 0.17, 0.12), (1571 + 90 * k, 0.11, 0.09), (2637 + 120 * k, 0.05, 0.05)), 0.002), 0.002), (volta(sopro(900, 4200, 0.12, 0.02, 0.09)) * 0.5, 0.004), (thump(104, 0.14, 0.4, 0.2) * 0.7, 0.002))
def aparo_papel(k): return lambda: junta((crack(0.026, 900 + 160 * k, 6200) * 0.9, 0), (graos(0.16, 16, 1400, 7600, 0.12, 1401 + k) * 0.8, 0.006), (sopro(1100, 5200, 0.16, 0.01, 0.13) * 0.5, 0.01), (thump(128, 0.10, 0.5, 0.3) * 0.8, 0.001))
def aparo_arco(k): return lambda: junta((crack(0.016, 1100 + 180 * k, 6800) * 0.9, 0), (freixo(0.24, 262 + 26 * k) * 1.6, 0.002), (modos(0.30, ((196 + 12 * k, 0.16, 0.12), (394 + 20 * k, 0.07, 0.07)), 0.006), 0.012))
NOVAS = {
    "aparo25_aco": [aparo_aco(k) for k in range(4)], "aparo25_haste": [aparo_haste(k) for k in range(3)], "aparo25_peso": [aparo_peso(k) for k in range(3)],
    "aparo25_punho": [aparo_punho(k) for k in range(3)], "aparo25_arcano": [aparo_arcano(k) for k in range(3)], "aparo25_papel": [aparo_papel(k) for k in range(3)], "aparo25_arco": [aparo_arco(k) for k in range(3)],
    "aparo25_grave": [(lambda k: lambda: junta((thump(46 - 3 * k, 0.42, 0.42, 0.25) * 1.7, 0), (sopro(120, 520, 0.24, 0.02, 0.20) * 0.6, 0.01)))(k) for k in range(2)],
    "aparo25_bota": [(lambda k: lambda: junta((sopro(340, 2200, 0.30, 0.06, 0.20) * 0.6, 0.05), (graos(0.30, 20, 300, 2600, 0.24, 1421 + k) * 0.7, 0.05)))(k) for k in range(3)],
}
NEW.update(NOVAS)


# ---- 0.10.26 (045): as segundas fases. Bronze rachado, madeira e água, cobre que vibra, terra que morde.
def bronze(d, f, k=0): return modos(d, ((f, 0.22, 0.22), (f * 1.19, 0.12, 0.17), (f * 2.02, 0.12, 0.12), (f * 2.74, 0.07, 0.08), (f * 4.1, 0.03, 0.04)), 0.003) * (1 - 0.06 * k)
def rachado(d, f): return junta((bronze(d, f), 0), (bronze(d * 0.7, f * 1.035) * 0.8, 0.004), (graos(d * 0.5, 26, 900, 4200, d * 0.4, 1501) * 0.35, 0.01))
def elos(d, n, id=1): return junta(*[(modos(0.09, ((1350 + 420 * ((i * 7 + id) % 5) / 5, 0.14, 0.02), (2700 + 300 * (i % 3), 0.07, 0.012)), 0.001) * 0.7, d * i / n) for i in range(n)], (graos(d, n, 500, 3200, d * 0.7, 1510 + id) * 0.4, 0))
def madeira(k, id=1): return junta((crack(0.05, 260 + 60 * k, 4200) * 1.1, 0), (freixo(0.34, 128 + 14 * k) * 1.7, 0.004), (graos(0.36, 20, 240, 2600, 0.26, 1520 + id) * 0.7, 0.02))
def respingo(d, id=1): return junta((sopro(700, 5200, d, 0.03, d * 0.7) * 0.7, 0), (graos(d, int(40 * d) + 8, 900, 5400, d * 0.7, 1530 + id) * 0.5, 0.02))
def cobre(d, f): return modos(d, ((f, 0.16, 0.12), (f * 1.51, 0.12, 0.09), (f * 2.33, 0.07, 0.06), (f * 3.9, 0.04, 0.03)), 0.002)
def faisca(d, id=1): return junta((graos(d, int(90 * d) + 10, 2200, 11000, d * 0.7, 1540 + id) * 1.0, 0), (crack(0.02, 2600, 12000) * 0.7, 0), (rosna(98, d, 0.0, 60) * 0.35, 0))
def terra(d, id=1): return junta((graos(d, int(70 * d) + 10, 130, 1500, d * 0.6, 1550 + id) * 1.0, 0), (sopro(70, 420, d, d * 0.4, d * 0.4) * 0.7, 0))
NOVAS = {
    "chefe26_fissura": [(lambda k: lambda: junta((crack(0.05, 340 + 50 * k, 5200) * 1.2, 0), (thump(62, 0.26, 0.45, 0.3) * 1.2, 0.002), (graos(0.40, 22, 260, 2400, 0.3, 1500 + k) * 0.7, 0.03)))(k) for k in range(2)],
    "badalo26_trava": lambda: G.reverb(junta((crack(0.03, 900, 8200) * 1.1, 0), (bronze(0.5, 392) * 1.0, 0.002), (elos(0.4, 6, 2) * 0.8, 0.10), (thump(84, 0.18, 0.45, 0.3) * 1.0, 0.34)), 0.24, 0.10),
    "badalo26_solta": lambda: G.reverb(junta((elos(0.44, 16, 1) * 1.1, 0), (sobe(300, 90, 0.40, 0.05, 0.10) * 0.3, 0.02), (thump(34, 0.9, 0.42, 0.35) * 2.0, 0.45), (rachado(1.7, 98) * 1.3, 0.45), (graos(0.8, 50, 150, 2300, 0.55, 1502) * 0.8, 0.47), (thump(46, 0.4, 0.42, 0.3) * 1.0, 0.72)), 0.34, 0.16),
    "badalo26_corrente": [(lambda k: lambda: junta((elos(0.62, 11, k + 3) * 0.9, 0), (sopro(120, 700, 0.6, 0.45, 0.10) * 0.5, 0), (freixo(0.3, 84 + 6 * k) * 0.6, 0.3)))(k) for k in range(2)],
    "badalo26_pendulo": [(lambda k: lambda: G.reverb(junta((sopro(60, 900, 0.62, 0.22, 0.32) * 1.5, 0), (sobe(150, 66, 0.5, 0.16, 0.2) * 0.5, 0), (bronze(1.1, 82 + 5 * k) * 0.7, 0.10), (graos(0.5, 34, 200, 1800, 0.3, 1504 + k) * 0.5, 0.06)), 0.26, 0.12))(k) for k in range(2)],
    "badalo26_chao": lambda: G.reverb(junta((crack(0.06, 260, 4600) * 1.1, 0), (thump(38, 0.7, 0.42, 0.35) * 1.8, 0), (rachado(1.2, 131) * 1.1, 0.002), (graos(0.6, 40, 180, 2400, 0.4, 1506) * 0.7, 0.03)), 0.30, 0.14),
    "badalo26_fenda": lambda: junta((bronze(0.34, 523) * 1.1, 0), (crack(0.014, 1800, 9000) * 0.6, 0), (sopro(300, 1200, 0.16, 0.03, 0.1) * 0.3, 0.02)),
    "badalo26_boca": lambda: G.reverb(junta((crack(0.04, 500, 7000) * 1.2, 0), (thump(56, 0.4, 0.45, 0.35) * 1.6, 0.001), (bronze(0.9, 174) * 1.2, 0.002), (volta(sopro(160, 1400, 0.22, 0.03, 0.16)) * 0.7, 0)), 0.24, 0.10),
    "badalo26_rachado": lambda: G.reverb(junta((thump(44, 0.6, 0.42, 0.3) * 1.3, 0), (rachado(2.2, 110) * 1.6, 0), (sopro(70, 380, 1.1, 0.05, 0.9) * 0.6, 0.02)), 0.40, 0.20),
    "badalo26_fim": lambda: G.reverb(junta((rachado(2.6, 73) * 1.4, 0), (elos(0.7, 9, 5) * 0.7, 0.4), (thump(34, 0.9, 0.42, 0.3) * 1.5, 0.9)), 0.42, 0.22),
    "roda26_parte": lambda: G.reverb(junta((freixo(0.4, 98) * 1.2, 0), (madeira(0, 1) * 1.4, 0.40), (thump(42, 0.6, 0.42, 0.35) * 1.7, 0.42), (madeira(1, 2) * 0.8, 0.58), (respingo(0.7, 1) * 0.8, 0.46)), 0.26, 0.12),
    "roda26_solta": lambda: junta(*[(graos(0.20, 16, 220, 2100, 0.12, 1560 + i) * (0.7 + 0.15 * i), 0.10 + 0.36 * i) for i in range(4)], (freixo(1.2, 92) * 0.8, 0.05), (sobe(58, 120, 1.3, 0.9, 0.2) * 0.35, 0.1)),
    "roda26_sulco": lambda: G.reverb(junta((madeira(1, 3) * 1.1, 0), (thump(50, 0.46, 0.42, 0.35) * 1.5, 0), (graos(0.60, 60, 160, 2600, 0.3, 1565) * 1.0, 0.02), (respingo(0.5, 2) * 0.6, 0.05)), 0.20, 0.10),
    "roda26_volta": lambda: junta((graos(0.75, 76, 160, 2400, 0.5, 1566) * 1.0, 0), (rosna(52, 0.75, 0.3, 19) * 0.6, 0), (freixo(0.5, 116) * 0.9, 0.05), (sopro(160, 1300, 0.7, 0.42, 0.2) * 0.6, 0)),
    "roda26_vapor": lambda: junta((sopro(1800, 9500, 1.1, 0.05, 0.9) * 0.9, 0), (respingo(0.6, 3) * 0.8, 0), (freixo(0.4, 76) * 0.6, 0.3)),
    "roda26_encaixe": lambda: G.reverb(junta((madeira(2, 4) * 1.5, 0), (thump(46, 0.6, 0.42, 0.35) * 1.8, 0.001), (freixo(0.8, 104) * 1.6, 0.05), (madeira(0, 5) * 0.7, 0.26)), 0.24, 0.12),
    "roda26_recolhe": lambda: junta((madeira(1, 6) * 0.9, 0), (thump(66, 0.24, 0.45, 0.3) * 1.0, 0.002), (respingo(0.3, 4) * 0.4, 0.04)),
    "roda26_eixo": lambda: junta((freixo(0.7, 138) * 1.1, 0), (graos(0.5, 18, 300, 1900, 0.3, 1567) * 0.5, 0.1), (sobe(70, 150, 0.9, 0.7, 0.12) * 0.35, 0.1)),
    "roda26_estoca": lambda: junta((sopro(500, 5200, 0.16, 0.06, 0.08) * 1.1, 0), (crack(0.03, 500, 5600) * 1.0, 0.05), (thump(78, 0.22, 0.45, 0.35) * 1.4, 0.05), (freixo(0.34, 176) * 1.4, 0.055)),
    "dorso26_muda": lambda: G.reverb(junta((graos(0.45, 34, 700, 5200, 0.36, 1570) * 0.8, 0), (cobre(1.0, 233) * 1.2, 0.44), (crack(0.05, 500, 7600) * 1.2, 0.44), (thump(60, 0.36, 0.42, 0.35) * 1.4, 0.45), (cobre(0.7, 311) * 0.9, 0.64), (cobre(0.7, 277) * 0.9, 0.70)), 0.24, 0.12),
    "dorso26_vibra": [(lambda k: lambda: junta((cobre(0.26, 392 + 20 * k) * 0.9, 0), (faisca(0.14, k) * 0.35, 0.02), (rosna(104, 0.22, 0.0, 48) * 0.3, 0)))(k) for k in range(2)],
    "dorso26_arco": lambda: G.reverb(junta((faisca(0.34, 3) * 1.2, 0), (crack(0.05, 900, 12000) * 1.3, 0), (thump(70, 0.30, 0.45, 0.3) * 1.3, 0.002), (cobre(0.8, 262) * 0.8, 0.01)), 0.22, 0.10),
    "dorso26_ricochete": lambda: junta((cobre(0.8, 208) * 1.3, 0), (crack(0.04, 700, 7200) * 1.1, 0), (thump(68, 0.30, 0.45, 0.35) * 1.5, 0.001), (graos(0.34, 26, 240, 2600, 0.24, 1572) * 0.8, 0.04)),
    "dorso26_esfria": lambda: junta((sopro(2000, 9800, 0.8, 0.03, 0.7) * 0.8, 0), (cobre(0.5, 185) * 0.7, 0), (respingo(0.4, 6) * 0.6, 0)),
    "dorso26_tomba": lambda: junta((cobre(0.7, 220) * 1.1, 0), (thump(74, 0.24, 0.45, 0.35) * 1.2, 0.002), (cobre(0.4, 294) * 0.6, 0.22), (graos(0.3, 18, 260, 2200, 0.2, 1573) * 0.6, 0.2)),
    "dorso26_testa": lambda: junta((crack(0.04, 420, 5600) * 1.1, 0), (thump(82, 0.24, 0.45, 0.35) * 1.5, 0.001), (cobre(0.4, 330) * 0.9, 0.003), (osso(188, 0.14) * 0.8, 0.004)),
    "devora26_cascalho": lambda: junta((terra(1.15, 1) * 1.0, 0), (sobe(38, 66, 1.1, 0.8, 0.12) * 0.5, 0)),
    "devora26_boca": lambda: G.reverb(junta((crack(0.06, 220, 4400) * 1.2, 0), (thump(42, 0.6, 0.42, 0.35) * 1.8, 0), (osso(150, 0.18) * 1.0, 0.003), (terra(0.6, 2) * 0.9, 0.04)), 0.24, 0.12),
    "devora26_costura": lambda: junta((rasgo(0.42, 4) * 0.7, 0.05), (terra(0.55, 3) * 1.0, 0), (crack(0.05, 260, 3800) * 0.8, 0)),
    "devora26_garra": lambda: junta((sopro(260, 2600, 0.24, 0.10, 0.12) * 1.1, 0), (crack(0.04, 700, 6800) * 1.0, 0.08), (thump(62, 0.34, 0.45, 0.35) * 1.5, 0.08), (osso(214, 0.12) * 0.8, 0.085), (terra(0.4, 4) * 0.7, 0.1)),
}
NEW.update(NOVAS)

# 0.10.27: chefes. Peso grave que chega antes do estalo, cauda de sala depois dele, e uma voz para cada um.
NOVAS = {
    "chefe27_queda": [(lambda k: lambda: G.reverb(junta((thump(30 + 3 * k, 1.0, 0.42, 0.30) * 2.3, 0), (crack(0.07, 180 + 40 * k, 3600) * 1.2, 0.002), (terra(0.9, 11 + k) * 1.0, 0.03), (graos(1.0, 34, 160, 2000, 0.8, 1600 + k) * 0.6, 0.12), (sopro(50, 260, 1.0, 0.02, 0.9) * 0.6, 0.01)), 0.42, 0.22))(k) for k in range(3)],
    "chefe27_salto": [(lambda k: lambda: junta((thump(52, 0.34, 0.45, 0.35) * 1.5, 0), (terra(0.4, 14 + k) * 0.8, 0), (sopro(60, 620, 0.66, 0.30, 0.30) * 1.3, 0.04), (sobe(44, 96, 0.5, 0.08, 0.3) * 0.4, 0.02)))(k) for k in range(2)],
    "chefe27_passo": [(lambda k: lambda: junta((thump(60 + 6 * k, 0.20, 0.45, 0.35) * 1.3, 0), (sopro(110, 1100, 0.30, 0.10, 0.18) * 1.0, 0.01), (terra(0.28, 16 + k) * 0.7, 0.02)))(k) for k in range(2)],
    "chefe27_lanca": [(lambda k: lambda: junta((crack(0.03, 420 + 80 * k, 5200) * 0.9, 0), (sopro(220, 2400, 0.34, 0.08, 0.24) * 1.1, 0.01), (thump(84, 0.16, 0.45, 0.3) * 0.9, 0)))(k) for k in range(2)],
    "badalo27_voz": lambda: G.reverb(junta((volta(rachado(1.0, 87)) * 1.0, 0), (rosna(46, 1.1, 0.35, 13) * 1.1, 0.15), (bronze(1.3, 116) * 0.6, 0.9), (elos(0.5, 8, 21) * 0.4, 0.3)), 0.46, 0.24),
    "roda27_voz": lambda: G.reverb(junta((rosna(66, 0.9, 0.5, 31) * 1.2, 0.06), (freixo(0.7, 74) * 1.1, 0), (respingo(0.7, 21) * 0.6, 0.1), (tique(1200) * 0.9, 0.62), (tique(1050) * 0.9, 0.70), (tique(1320) * 0.9, 0.77)), 0.24, 0.12),
    "dorso27_voz": lambda: G.reverb(junta((rosna(54, 1.0, 0.25, 41) * 1.2, 0), (cobre(0.9, 147) * 0.8, 0.05), (graos(0.8, 60, 900, 6200, 0.7, 1610) * 0.5, 0.1), (sopro(600, 3000, 0.5, 0.1, 0.35) * 0.4, 0.6)), 0.26, 0.12),
    # O Devorador não tem voz própria: devolve, torta e duas vezes, a que ouviu.
    "devora27_voz": [(lambda k: lambda: G.reverb(junta((rosna(38 + 5 * k, 1.1, 0.6, 17) * 1.4, 0), (rosna(77 + 9 * k, 0.9, 0.45, 23) * 0.7, 0.05), (rosna(41 + 5 * k, 0.8, -0.3, 29) * 0.5, 0.62), (sopro(300, 2600, 0.9, 0.3, 0.5) * 0.35, 0.1), (tique(700) * 0.6, 0.98), (tique(620) * 0.5, 1.06)), 0.44, 0.22))(k) for k in range(2)],
    "devora27_engasgo": lambda: junta((osso(130, 0.16) * 1.1, 0), (terra(0.5, 22) * 0.9, 0.03), (rosna(58, 0.55, 0.9, 11) * 1.1, 0.30), (gota(180, 0.16) * 0.7, 0.44), (gota(140, 0.18) * 0.7, 0.60)),
    "devora27_cuspe": [(lambda k: lambda: junta((thump(92 + 10 * k, 0.16, 0.45, 0.4) * 1.2, 0), (sopro(180, 1900, 0.28, 0.02, 0.24) * 1.1, 0), (graos(0.3, 22, 300, 2600, 0.2, 1620 + k) * 0.7, 0.01), (rosna(88, 0.24, -0.4, 37) * 0.6, 0)))(k) for k in range(3)],
    "devora27_cauda": lambda: junta((graos(0.36, 26, 500, 3800, 0.34, 1630) * 0.8, 0), (sopro(90, 1300, 0.5, 0.34, 0.14) * 1.4, 0.05), (osso(240, 0.09) * 0.6, 0.12), (osso(290, 0.09) * 0.6, 0.20), (osso(350, 0.09) * 0.6, 0.27)),
    "devora27_coro": lambda: G.reverb(junta((rosna(41, 2.1, 0.7, 9) * 1.2, 0), (rosna(49, 1.9, 0.5, 13) * 0.9, 0.18), (rosna(62, 1.7, 0.4, 17) * 0.7, 0.36), (modos(1.8, ((196, 0.10, 0.6), (207.6, 0.10, 0.6), (293.7, 0.06, 0.5)), 0.4) * 0.8, 0.3), (thump(34, 0.9, 0.42, 0.3) * 1.6, 1.38), (terra(0.8, 23) * 0.8, 1.40)), 0.50, 0.26),
    "devora27_cava": lambda: G.reverb(junta((crack(0.06, 200, 3600) * 1.1, 0), (terra(1.5, 24) * 1.3, 0), (sobe(70, 30, 1.4, 0.05, 0.8) * 0.8, 0), (graos(1.3, 90, 140, 1700, 1.1, 1640) * 0.9, 0.05)), 0.22, 0.12),
    # O choque do aparo ganhou o chão que faltava: um grave que desce depois do metal, e a sala que responde.
    "aparo25_grave": [(lambda k: lambda: G.reverb(junta((thump(38 - 2 * k, 0.95, 0.40, 0.25) * 2.2, 0), (sobe(74, 30, 0.7, 0.01, 0.5) * 0.8, 0.005), (crack(0.04, 240, 3000) * 0.8, 0), (sopro(70, 420, 0.8, 0.02, 0.7) * 0.7, 0.03)), 0.40, 0.20))(k) for k in range(2)],
}
NEW.update(NOVAS)

# 0.10.28: Iven. Tudo leve e perto: aço fino, pano pesado, sola na pedra. Nada de grave de colosso.
def fio(d, f): return modos(d, ((f, 0.10, d * 0.45), (f * 1.52, 0.09, d * 0.34), (f * 2.31, 0.06, d * 0.22), (f * 3.87, 0.03, d * 0.12)), 0.001)
NOVAS = {
    "iven_corte": [(lambda k: lambda: junta((sopro(900 + 120 * k, 8200, 0.20, 0.06, 0.11) * 1.2, 0), (sopro(260, 1500, 0.22, 0.07, 0.12) * 0.6, 0), (fio(0.22, 2350 + 170 * k) * 0.35, 0.05)))(k) for k in range(3)],
    "iven_aco": [(lambda k: lambda: junta((fio(0.40, 1760 + 130 * k) * 0.7, 0.02), (graos(0.16, 16, 2600, 9500, 0.12, 1660 + k) * 0.5, 0), (sopro(500, 2600, 0.18, 0.05, 0.10) * 0.4, 0)))(k) for k in range(2)],
    "iven_tinido": [(lambda k: lambda: junta((crack(0.010, 2200, 12000) * 1.0, 0), (fio(0.55, 2080 + 210 * k) * 1.3, 0.001), (thump(120, 0.10, 0.45, 0.35) * 0.7, 0), (graos(0.18, 14, 3000, 11000, 0.14, 1664 + k) * 0.5, 0.004)))(k) for k in range(2)],
    "iven_pano": [(lambda k: lambda: junta((sopro(180, 1700, 0.34, 0.09, 0.20) * 1.1, 0), (crack(0.03, 300, 2600) * 0.8, 0.11), (graos(0.30, 24, 400, 3200, 0.24, 1668 + k) * 0.5, 0.05)))(k) for k in range(2)],
    "iven_passo": [(lambda k: lambda: junta((thump(118 + 12 * k, 0.09, 0.45, 0.3) * 0.9, 0), (graos(0.14, 14, 700, 4800, 0.10, 1672 + k) * 0.8, 0.004), (sopro(220, 1500, 0.20, 0.05, 0.12) * 0.5, 0.01)))(k) for k in range(2)],
    "iven_crava": lambda: G.reverb(junta((crack(0.03, 600, 7600) * 1.2, 0), (thump(72, 0.26, 0.45, 0.35) * 1.4, 0), (fio(0.9, 1480) * 1.1, 0.004), (graos(0.34, 22, 300, 2800, 0.26, 1676) * 0.7, 0.02)), 0.18, 0.08),
    "iven_bilhete": [(lambda k: lambda: junta((fio(0.16, 3300 + 240 * k) * 0.8, 0), (sopro(2400, 9800, 0.16, 0.02, 0.12) * 0.7, 0), (tique(2100) * 0.5, 0)))(k) for k in range(2)],
}
NEW.update(NOVAS)

# 0.10.30: a onda aparada estala e se abre; cada colosso tem o seu passo rápido; os quatro elementos têm um segundo tempo, mais pesado que o primeiro.
def estouro(f, d=0.5): return junta((thump(f, d, 0.42, 0.3) * 1.7, 0), (crack(0.035, 260, 5200) * 0.9, 0), (sobe(f * 1.7, f * 0.8, d * 0.8, 0.01, d * 0.5) * 0.6, 0.004))
NOVAS = {
    "aparo30_onda": [(lambda k: lambda: G.reverb(junta((crack(0.014, 2400 + 260 * k, 11500) * 1.1, 0), (estouro(58 - 3 * k, 0.55) * 1.0, 0.002), (modos(0.7, ((1180 + 70 * k, 0.20, 0.22), (1770 + 90 * k, 0.12, 0.16), (2960, 0.06, 0.09)), 0.001) * 1.1, 0.002), (sopro(320, 5200, 0.42, 0.015, 0.36) * 1.0, 0.012)), 0.30, 0.14))(k) for k in range(3)],
    "onda30_chega": lambda: junta((sopro(90, 1500, 0.62, 0.46, 0.12) * 1.3, 0), (sobe(52, 118, 0.6, 0.42, 0.12) * 0.7, 0), (graos(0.55, 36, 160, 1500, 0.5, 1700) * 0.7, 0.03)),
    "passo30_bronze": [(lambda k: lambda: junta((thump(50 + 4 * k, 0.30, 0.45, 0.35) * 1.5, 0), (rachado(0.7, 118 + 9 * k) * 0.45, 0.01), (sopro(90, 1200, 0.42, 0.14, 0.24) * 1.2, 0.02), (elos(0.35, 6, 31 + k) * 0.4, 0.10)))(k) for k in range(2)],
    "passo30_cobre": [(lambda k: lambda: junta((thump(66 + 6 * k, 0.20, 0.45, 0.35) * 1.3, 0), (cobre(0.30, 196 + 18 * k) * 0.5, 0.005), (graos(0.36, 40, 1100, 6200, 0.3, 1702 + k) * 0.6, 0), (sopro(130, 1500, 0.32, 0.09, 0.2) * 1.0, 0.01)))(k) for k in range(2)],
    "passo30_casca": [(lambda k: lambda: junta(*[(osso(210 + 34 * ((i * 3 + k) % 4), 0.07) * 0.8, 0.055 * i) for i in range(5)], (respingo(0.4, 41 + k) * 0.6, 0.02), (thump(74, 0.18, 0.45, 0.35) * 1.0, 0), (sopro(110, 1300, 0.34, 0.10, 0.2) * 1.0, 0.02)))(k) for k in range(2)],
    # Orun. Primeiro tempo: curto e já com corpo. Fogo lambe, água arrasta, pedra morde, ar assobia.
    "poder_orun_17": lambda: junta((thump(76, 0.22, 0.45, 0.35) * 1.1, 0), (sopro(180, 4200, 0.62, 0.03, 0.5) * 1.2, 0), (graos(0.7, 64, 900, 7200, 0.6, 1710) * 0.7, 0.01), (sopro(60, 360, 0.7, 0.05, 0.55) * 0.9, 0.02)),
    "poder_orun_18": lambda: junta((sobe(64, 104, 0.34, 0.12, 0.2) * 0.7, 0), (onda(0.9, 90, 1700, 0.20) * 1.3, 0), (thump(58, 0.34, 0.42, 0.3) * 1.0, 0.20), (respingo(0.6, 43) * 0.9, 0.18), (chuva(0.5, 16, 420, 1500) * 0.6, 0.34)),
    "poder_orun_19": lambda: junta((estouro(48, 0.5) * 1.0, 0), (terra(0.7, 45) * 1.1, 0.01), (toque(0.4, 70, ((132, 0.40, 0.08), (204, 0.20, 0.06)), (0.8, 200, 1900)) * 1.0, 0.06), (graos(0.6, 44, 180, 2200, 0.45, 1712) * 0.8, 0.03)),
    "poder_orun_20": lambda: junta((assobio(420, 0.45, 1500) * 1.0, 0), (sopro(500, 8200, 0.42, 0.03, 0.34) * 1.0, 0), (sopro(90, 700, 0.4, 0.03, 0.3) * 0.8, 0.01), (crack(0.016, 1500, 8000) * 0.5, 0)),
    # Segundo tempo: o mesmo elemento responde ao segundo toque.
    "orun30_elo": [(lambda k: lambda: G.reverb(modos(0.7, ((523 * 1.125 ** (2 * k), 0.13, 0.24), (784 * 1.125 ** (2 * k), 0.09, 0.18), (1568 * 1.125 ** (2 * k), 0.03, 0.08)), 0.004), 0.3, 0.16))(k) for k in range(3)],
    "orun30_irrompe": lambda: G.reverb(junta((estouro(42, 0.75) * 1.2, 0), (sopro(120, 5200, 0.95, 0.03, 0.8) * 1.3, 0), (graos(0.95, 90, 700, 7000, 0.8, 1714) * 0.8, 0.02), (sopro(50, 300, 1.0, 0.06, 0.8) * 1.0, 0.03)), 0.26, 0.12),
    "orun30_rebenta": lambda: G.reverb(junta((thump(52, 0.5, 0.42, 0.3) * 1.5, 0.05), (onda(1.1, 70, 2100, 0.12) * 1.4, 0), (respingo(0.9, 47) * 1.1, 0.04), (chuva(0.9, 30, 420, 1700) * 0.7, 0.30)), 0.24, 0.12),
    "orun30_placas": [(lambda k: lambda: junta((crack(0.05, 220 + 40 * k, 4400) * 1.2, 0), (estouro(54 + 5 * k, 0.4) * 0.9, 0.004), (terra(0.6, 49 + k) * 1.0, 0.02), (sopro(110, 1700, 0.4, 0.04, 0.32) * 0.9, 0.02), (osso(160, 0.12) * 0.7, 0.09)))(k) for k in range(2)],
    "orun30_estoca": lambda: junta((sopro(700, 9800, 0.26, 0.05, 0.18) * 1.3, 0), (assobio(760, 0.3, 2100) * 0.8, 0), (crack(0.02, 1900, 11000) * 1.0, 0.055), (thump(98, 0.2, 0.45, 0.35) * 1.0, 0.055), (sopro(90, 900, 0.36, 0.02, 0.3) * 0.7, 0.06)),
    "orun30_quatro": lambda: G.reverb(junta(*[(modos(1.0, ((f, 0.12, 0.34), (f * 1.5, 0.07, 0.24), (f * 3.01, 0.025, 0.10)), 0.004), 0.07 * i) for i, f in enumerate((294, 392, 494, 587))], (sobe(48, 96, 0.8, 0.3, 0.45) * 0.8, 0), (sopro(200, 3400, 0.8, 0.30, 0.45) * 0.6, 0)), 0.4, 0.2),
    # Comum às três vias: o instante em que o poder sai do corpo. Só peso e ar, para o timbre do poder vir por cima.
    "manifesta30_solta": [(lambda k: lambda: junta((thump(46 + 5 * k, 0.34, 0.42, 0.3) * 1.5, 0), (sobe(120, 52, 0.26, 0.01, 0.2) * 0.6, 0), (sopro(140 + 40 * k, 2400, 0.24, 0.02, 0.2) * 0.7, 0)))(k) for k in range(3)],
}
NEW.update(NOVAS)


# 0.10.31: a entrada do Último Badalo e a sala que muda. Longe, um toque abafado; perto, pedra, corrente e um bronze que não cabe na sala.
NOVAS = {
    "badalo31_longe": lambda: G.reverb(junta((modos(2.6, ((92, 0.30, 1.1), (147, 0.16, 0.8), (221, 0.09, 0.5)), 0.02), 0), (sopro(40, 260, 2.2, 0.5, 1.5) * 0.5, 0)), 0.6, 0.45),
    "badalo31_fenda": lambda: G.reverb(junta((crack(0.09, 160, 3800) * 1.2, 0), (terra(1.3, 61) * 1.2, 0.03), (graos(1.5, 90, 150, 2600, 1.2, 1801) * 0.8, 0.08), (sobe(38, 74, 1.4, 0.7, 0.6) * 0.9, 0), (sopro(900, 7800, 1.3, 0.35, 0.9) * 0.5, 0.05)), 0.35, 0.22),
    "badalo31_queda": lambda: G.reverb(junta((estouro(34, 1.1) * 1.6, 0), (thump(27, 1.3, 0.42, 0.25) * 1.5, 0.01), (terra(1.5, 63) * 1.2, 0.02), (rachado(2.2, 96) * 0.8, 0.02), (elos(0.9, 14, 65) * 0.6, 0.12), (graos(1.4, 80, 180, 3400, 1.1, 1803) * 0.7, 0.1)), 0.4, 0.25),
    "badalo31_mundo": lambda: G.reverb(junta((sobe(30, 96, 1.7, 0.9, 0.7) * 1.0, 0), (sopro(60, 1300, 1.8, 0.5, 1.2) * 1.2, 0), (graos(1.8, 120, 220, 4200, 1.6, 1805) * 0.8, 0.05)), 0.35, 0.2),
    "badalo31_nome": lambda: G.reverb(junta((bronze(3.0, 73) * 1.2, 0), (bronze(2.6, 110) * 0.6, 0.02), (thump(41, 0.8, 0.42, 0.3) * 1.3, 0)), 0.55, 0.4),
    "badalo31_fala": [(lambda k: lambda: G.reverb(junta(*[(modos(0.5, ((f, 0.22, 0.20), (f * 1.52, 0.10, 0.14), (f * 2.7, 0.04, 0.07)), 0.03), 0.23 * i) for i, f in enumerate(((78, 70, 82, 62, 66), (74, 84, 68, 72, 58))[k])], (sopro(70, 420, 1.3, 0.2, 0.8) * 0.8, 0)), 0.4, 0.25))(k) for k in range(2)],
    "badalo31_pilar": lambda: junta((terra(1.1, 67) * 1.2, 0), (graos(1.2, 70, 140, 1900, 1.1, 1807) * 0.8, 0.02), (thump(49, 0.4, 0.42, 0.3) * 1.0, 0.0), (sobe(44, 58, 1.0, 0.3, 0.4) * 0.6, 0)),
}
NEW.update(NOVAS)

# 0.10.33: o segundo tempo do G. Cada um começa no gesto e bate no contato dele (combat/Encore, KITS): o tempo de cada camada é tick / 20.
NOVAS = {
    "g32_tempo": lambda: junta((tique(1760) * 0.9, 0), (tique(2640) * 0.4, 0.012)),
    "g32_compasso": lambda: junta((modos(0.6, ((880, 0.16, 0.20), (1320, 0.10, 0.16), (2640, 0.03, 0.08)), 0.002) * 1.0, 0), (thump(96, 0.16, 0.45, 0.3) * 0.8, 0)),
    "g32_corda": lambda: G.reverb(junta((sopro(500, 6200, 0.24, 0.12, 0.10) * 1.0, 0.20), (fio(0.7, 990) * 1.0, 0.35), (thump(92, 0.18, 0.45, 0.3) * 0.9, 0.35), (modos(1.0, ((495, 0.18, 0.40), (742, 0.12, 0.30), (1485, 0.05, 0.16)), 0.006) * 1.2, 0.50)), 0.24, 0.12),
    "g32_roda": lambda: junta((freixo(0.4, 150) * 0.8, 0.05), (sopro(160, 2600, 0.42, 0.24, 0.16) * 1.4, 0.22), (graos(0.40, 34, 260, 2800, 0.3, 1720) * 0.9, 0.40), (thump(82, 0.20, 0.45, 0.35) * 0.9, 0.41)),
    "g32_corrente": lambda: junta((onda(0.6, 160, 2600, 0.24) * 1.1, 0), (respingo(0.4, 51) * 0.9, 0.14), (sopro(900, 8600, 0.18, 0.07, 0.10) * 1.0, 0.18), (sopro(1100, 9200, 0.16, 0.06, 0.09) * 0.9, 0.28), (fio(0.24, 2300) * 0.5, 0.20)),
    "g32_arranca": lambda: G.reverb(junta((freixo(0.6, 86) * 0.9, 0.10), (terra(0.6, 61) * 0.8, 0.05), (crack(0.06, 200, 4200) * 1.3, 0.60), (thump(44, 0.6, 0.42, 0.32) * 2.0, 0.60), *[(junta((crack(0.05, 220 + 40 * i, 3800) * 0.9, 0), (terra(0.4, 62 + i) * 0.9, 0), (thump(58 + 4 * i, 0.24, 0.45, 0.35) * 1.1, 0)), 0.65 + 0.05 * i) for i in range(1, 5)], (graos(0.9, 60, 160, 2400, 0.8, 1722) * 0.8, 0.75)), 0.24, 0.12),
    "g32_lente": lambda: junta((vidro(1180, 0.7) * 0.6, 0.04), (sopro(700, 7600, 0.62, 0.30, 0.26) * 0.8, 0.30), (sobe(180, 420, 0.7, 0.3, 0.3) * 0.4, 0.28), (modos(0.9, ((1174, 0.12, 0.30), (1568, 0.08, 0.24), (2349, 0.04, 0.14)), 0.01) * 0.9, 0.35)),
    "g32_margem": lambda: junta((sopro(300, 9000, 0.22, 0.05, 0.14) * 1.4, 0.08), (thump(76, 0.18, 0.45, 0.3) * 0.8, 0.08), (fio(0.5, 1660) * 0.4, 0.20), (tique(1500) * 0.9, 0.62), (freixo(0.12, 420) * 0.5, 0.63)),
    "g32_vela": lambda: G.reverb(junta((sopro(120, 3400, 0.9, 0.28, 0.5) * 1.2, 0.02), (graos(0.7, 40, 1800, 8800, 0.6, 1724) * 0.4, 0.30), (modos(1.0, ((659, 0.14, 0.36), (988, 0.10, 0.28), (1976, 0.03, 0.12)), 0.008) * 1.0, 0.29), (thump(70, 0.28, 0.45, 0.3) * 1.0, 0.30)), 0.28, 0.14),
    "g32_represa": lambda: G.reverb(junta((freixo(0.5, 78) * 0.9, 0.04), (onda(1.3, 70, 1900, 0.34) * 1.4, 0.05), (thump(48, 0.5, 0.42, 0.32) * 1.9, 0.45), (respingo(0.8, 53) * 1.1, 0.46), (chuva(0.8, 24, 420, 1500) * 0.6, 0.70)), 0.24, 0.12),
    "g32_colheita": lambda: G.reverb(junta((cobre(0.6, 174) * 0.6, 0.06), (sopro(200, 5200, 0.42, 0.28, 0.12) * 1.4, 0.10), (cobre(1.2, 131) * 1.3, 0.45), (crack(0.03, 500, 7000) * 1.0, 0.45), (thump(58, 0.4, 0.42, 0.32) * 1.5, 0.45), (terra(0.4, 67) * 0.7, 0.48)), 0.26, 0.12),
    "g32_rasgo": lambda: junta((freixo(0.4, 196) * 0.8, 0), (sobe(120, 300, 0.26, 0.2, 0.05) * 0.4, 0), (rasgo(0.4, 7) * 1.1, 0.24), (sopro(700, 7600, 0.24, 0.04, 0.18) * 0.9, 0.25), (thump(86, 0.2, 0.45, 0.35) * 0.9, 0.25)),
}
NEW.update(NOVAS)


# 0.10.33: Dentes do Vau. Duas lâminas curtas: um fio de ar por mão, aço fino e pouca água. Nada grave, a não ser na queda. O desfecho passa uma lâmina na
# outra de 0,46 a 0,74 s e as recolhe a 1,16 s
def dente_ar(k): return lambda: junta((sopro(2200 + 240 * k, 9600, 0.09, 0.05, 0.03) * 0.8, 0.02), (sopro(2600 + 240 * k, 10200, 0.08, 0.04, 0.03) * 0.6, 0.09), (respingo(0.14, 60 + k) * 0.18, 0.08))
def dente_toque(k): return lambda: junta((crack(0.012, 3000 + 280 * k, 11000) * 0.9, 0), (sopro(1300, 5200, 0.045, 0.002, 0.035) * 0.8, 0.001), (thump(170 + 14 * k, 0.05, 0.5, 0.2) * 0.4, 0.001), (fio(0.16, 2650 + 190 * k) * 0.35, 0.008))
NOVAS = {
    "dente33_ar": [dente_ar(k) for k in range(4)], "toque33_dente": [dente_toque(k) for k in range(5)],
    "toque33_dente_fim": lambda: junta((crack(0.018, 2400, 10500) * 1.1, 0), (thump(120, 0.09, 0.5, 0.25) * 0.8, 0.001), (sopro(900, 5600, 0.08, 0.002, 0.06) * 0.9, 0.002), (crack(0.012, 3800, 11500) * 0.8, 0.05), (fio(0.42, 1980) * 0.7, 0.052), (respingo(0.24, 66) * 0.35, 0.05)),
    "ar8_arma_dente": lambda: junta((sopro(2000, 9200, 0.10, 0.06, 0.03) * 0.6, 0), (fio(0.12, 2900) * 0.2, 0.05)),
    "ar8_desce_dente": lambda: junta((sopro(1700, 9400, 0.52, 0.42, 0.08) * 0.8, 0), (sobe(1500, 760, 0.48, 0.28, 0.10) * 0.08, 0.03), (sopro(260, 1100, 0.5, 0.38, 0.09) * 0.25, 0)),
    "ar5_pouso_dente": lambda: G.reverb(junta((crack(0.030, 1600, 9000) * 0.9, 0), (thump(84, 0.22, 0.45, 0.3) * 0.9, 0.001), (sopro(900, 5200, 0.30, 0.04, 0.22) * 0.5, 0.03), (respingo(0.36, 67) * 0.5, 0.04)), 0.22, 0.09),
    "ar6_impacto_dente": lambda: G.reverb(junta((crack(0.045, 1300, 9400) * 1.1, 0), (thump(58, 0.5, 0.42, 0.3) * 1.3, 0), (fio(0.6, 1480) * 0.8, 0.010), (fio(0.5, 1980) * 0.5, 0.045), (graos(0.5, 30, 260, 3000, 0.36, 1733) * 0.6, 0.04)), 0.28, 0.12),
    "desfecho33_dente": lambda: junta((sopro(3200, 9800, 0.30, 0.20, 0.08) * 0.35, 0.46), (fio(0.7, 2240) * 0.6, 0.70), (sopro(1500, 6200, 0.14, 0.08, 0.05) * 0.4, 1.04), (crack(0.010, 1800, 6500) * 0.5, 1.15), (modos(0.10, ((880, 0.12, 0.02), (1320, 0.06, 0.015)), 0.001), 1.16)),
}
NEW.update(NOVAS)


# 0.10.34: entrada dos outros chefes, a queda de todos e o golpe final. Cada um na matéria dele: água funda, cobre rolando, aço fino.
NOVAS = {
    "roda34_longe": lambda: G.reverb(junta((onda(2.4, 50, 900, 0.45) * 0.9, 0), (freixo(1.0, 62) * 0.8, 0.7), (respingo(1.0, 81) * 0.3, 1.0)), 0.6, 0.4),
    "roda34_fenda": lambda: G.reverb(junta((terra(1.3, 83) * 1.1, 0), (onda(1.6, 60, 1500, 0.6) * 1.2, 0.05), (respingo(1.2, 84) * 0.9, 0.25), (sobe(34, 66, 1.4, 0.7, 0.6) * 0.9, 0)), 0.35, 0.22),
    "roda34_queda": lambda: G.reverb(junta((estouro(38, 1.0) * 1.5, 0), (respingo(1.6, 85) * 1.6, 0.01), (onda(1.6, 60, 2400, 0.15) * 1.4, 0.02), (freixo(0.8, 58) * 1.0, 0.05), (chuva(1.4, 60, 420, 1600) * 0.6, 0.35)), 0.4, 0.25),
    "roda34_nome": lambda: G.reverb(junta((freixo(1.8, 49) * 1.5, 0), (cobre(2.0, 98) * 0.7, 0.03), (thump(39, 0.8, 0.42, 0.3) * 1.3, 0), (onda(1.8, 60, 800, 0.4) * 0.6, 0.1)), 0.5, 0.36),
    "dorso34_longe": lambda: G.reverb(junta((terra(2.2, 87) * 0.8, 0), *[(thump(46 + 3 * i, 0.22, 0.45, 0.3) * (0.5 + 0.14 * i), 0.5 * i) for i in range(4)], (elos(1.8, 12, 88) * 0.25, 0.2)), 0.6, 0.4),
    "dorso34_fenda": lambda: G.reverb(junta((crack(0.10, 150, 3400) * 1.2, 0), (terra(1.5, 89) * 1.4, 0.03), (graos(1.6, 110, 140, 2400, 1.3, 1821) * 0.9, 0.06), (cobre(0.9, 118) * 0.6, 0.30)), 0.32, 0.2),
    "dorso34_queda": lambda: G.reverb(junta((estouro(36, 1.0) * 1.6, 0), (cobre(1.8, 104) * 1.3, 0.01), (elos(0.8, 18, 90) * 0.8, 0.05), (terra(1.2, 91) * 1.1, 0.03), (graos(1.2, 70, 180, 3200, 0.9, 1823) * 0.7, 0.1)), 0.38, 0.22),
    "dorso34_nome": lambda: G.reverb(junta((cobre(2.6, 78) * 1.5, 0), (cobre(2.2, 117) * 0.7, 0.02), (thump(42, 0.8, 0.42, 0.3) * 1.3, 0)), 0.52, 0.38),
    "iven34_longe": lambda: G.reverb(junta((fio(2.2, 1175) * 0.6, 0.2), (sopro(120, 900, 2.2, 0.7, 1.3) * 0.7, 0)), 0.65, 0.5),
    "iven34_fenda": lambda: G.reverb(junta((sopro(700, 9200, 1.2, 0.5, 0.6) * 1.0, 0), (rasgo(0.9, 11) * 0.9, 0.1), (crack(0.05, 240, 4400) * 0.9, 0.05), (graos(1.2, 60, 200, 3000, 0.9, 1825) * 0.6, 0.12)), 0.4, 0.28),
    "iven34_queda": lambda: G.reverb(junta((crack(0.03, 900, 8600) * 1.1, 0), (thump(54, 0.6, 0.42, 0.3) * 1.5, 0), (fio(1.4, 880) * 0.8, 0.02), (sopro(300, 4200, 0.7, 0.04, 0.5) * 0.9, 0.02), (graos(0.6, 34, 240, 3000, 0.5, 1827) * 0.6, 0.06)), 0.4, 0.26),
    "iven34_nome": lambda: G.reverb(junta((fio(2.6, 740) * 1.1, 0), (fio(2.2, 1110) * 0.6, 0.05), (thump(48, 0.7, 0.42, 0.3) * 1.1, 0)), 0.55, 0.42),
    "chefe34_golpe": lambda: G.reverb(junta((crack(0.05, 200, 5600) * 1.3, 0), (estouro(40, 0.9) * 1.6, 0.002), (thump(30, 1.2, 0.42, 0.25) * 1.2, 0.01), (sopro(60, 700, 1.4, 0.05, 1.2) * 0.8, 0.06)), 0.42, 0.3),
    "chefe34_quebra": lambda: G.reverb(junta((crack(0.08, 260, 7200) * 1.4, 0), (crack(0.04, 700, 9000) * 0.9, 0.09), (graos(1.0, 60, 300, 5200, 0.7, 1829) * 0.8, 0.05), (thump(44, 0.9, 0.42, 0.3) * 1.6, 0), (sobe(96, 40, 1.4, 0.05, 1.0) * 0.8, 0.05)), 0.4, 0.28),
    "chefe34_cede": lambda: G.reverb(junta((sobe(82, 31, 1.6, 0.3, 0.8) * 1.0, 0), (freixo(0.9, 70) * 0.7, 0.2), (sopro(80, 620, 1.7, 0.6, 0.9) * 1.0, 0), (graos(1.4, 40, 200, 2200, 1.1, 1831) * 0.5, 0.2)), 0.35, 0.22),
    "chefe34_tomba": lambda: G.reverb(junta((estouro(31, 1.3) * 1.7, 0), (terra(1.6, 93) * 1.3, 0.02), (thump(26, 1.4, 0.42, 0.25) * 1.3, 0.01), (graos(1.6, 90, 160, 2800, 1.3, 1833) * 0.7, 0.12)), 0.42, 0.28),
    "chefe34_silencio": lambda: G.reverb(junta((sopro(60, 480, 2.4, 0.6, 1.7) * 0.6, 0), (modos(2.4, ((110, 0.20, 1.0), (165, 0.12, 0.8), (220, 0.06, 0.6)), 0.05) * 0.8, 0.1)), 0.6, 0.5),
    "mina34_pilar": lambda: G.reverb(junta((crack(0.07, 220, 4800) * 1.2, 0), (cobre(1.0, 132) * 1.0, 0.01), (terra(1.2, 95) * 1.3, 0.05), (graos(1.2, 80, 180, 2800, 1.0, 1835) * 0.9, 0.05), (thump(50, 0.5, 0.42, 0.3) * 1.3, 0)), 0.32, 0.18),
}
NEW.update(NOVAS)


# 0.10.36 (orientação 055): beber a poção. Couro e vidro, rolha, um gole de cada vez, o ar que volta.
NOVAS = {
    "pocao36_tira": lambda: junta((sopro(500, 3200, 0.16, 0.05, 0.08) * 0.6, 0), (modos(0.10, ((2650, 0.10, 0.020), (4120, 0.05, 0.012))) * 0.5, 0.10)),
    "pocao36_rolha": lambda: junta((sobe(240, 760, 0.07, 0.02, 0.03) * 0.9, 0), (crack(0.012, 500, 3600) * 0.8, 0.045), (modos(0.14, ((1180, 0.12, 0.030), (2360, 0.06, 0.018))) * 0.6, 0.05)),
    "pocao36_gole": [lambda k=k: junta((sobe(150 + 14 * k, 420 + 30 * k, 0.10, 0.03, 0.04) * 0.9, 0), (sopro(260, 1300, 0.10, 0.03, 0.05) * 0.5, 0.01), (sobe(330 + 20 * k, 170, 0.07, 0.02, 0.03) * 0.5, 0.10)) for k in range(3)],
    "pocao36_alivio": lambda: junta((sopro(600, 3000, 0.42, 0.06, 0.26) * 0.5, 0), (modos(0.10, ((2380, 0.10, 0.020), (3700, 0.05, 0.012))) * 0.5, 0.20), (sopro(400, 2600, 0.14, 0.04, 0.07) * 0.5, 0.26)),
}
NEW.update(NOVAS)


# 0.10.37 (orientação 056): Espada de Viagem, Fio da Vigília, Farol Submerso e o arco sem tensão. A Espada é aço simples que canta um pouco; a Vigília corta seco e a
# chama responde depois; o Farol é haste grossa e um vidro que tine por dentro. Desfechos no tempo dos gestos (tools/blender/gestos_*.py).
def via_ar(k): return lambda: junta((sopro(1200 + 180 * k, 7600, 0.15, 0.08, 0.05) * 0.85, 0.02), (fio(0.18, 1560 + 130 * k) * 0.14, 0.08))
def via_toque(k): return lambda: junta((crack(0.018, 2000 + 240 * k, 9600) * 0.95, 0), (thump(132 + 12 * k, 0.07, 0.5, 0.2) * 0.55, 0.001), (sopro(900, 4600, 0.07, 0.002, 0.05) * 0.8, 0.002), (fio(0.24, 1680 + 120 * k) * 0.42, 0.010))
def pavio(d, id=1): return junta((sopro(220, 1500, d, 0.05, d * 0.7) * 0.55, 0), (graos(d, int(36 * d) + 4, 1400, 6200, d * 0.8, 1900 + id) * 0.28, 0.03))
def vela_ar(k): return lambda: junta((sopro(700 + 90 * k, 6400, 0.16, 0.10, 0.04) * 0.95, 0.02), (pavio(0.34, k) * 0.5, 0.13))
def vela_toque(k): return lambda: junta((crack(0.022, 1200 + 160 * k, 8200) * 1.05, 0), (thump(92 + 8 * k, 0.12, 0.45, 0.25) * 0.9, 0.001), (fio(0.34, 980 + 70 * k) * 0.40, 0.008), (pavio(0.26, 10 + k) * 0.7, 0.04))
def farol_ar(k): return lambda: junta((sopro(300 + 40 * k, 3200, 0.22, 0.12, 0.07) * 0.95, 0.01), (modos(0.22, ((1210 + 60 * k, 0.05, 0.05), (1830 + 80 * k, 0.03, 0.04)), 0.004) * 0.45, 0.10))
def farol_toque(k): return lambda: junta((crack(0.024, 900 + 130 * k, 7000) * 1.0, 0), (thump(104 + 9 * k, 0.10, 0.48, 0.25) * 0.8, 0.001), (freixo(0.24, 236 + 18 * k) * 0.55, 0.003), (vidro(1420 + 90 * k, 0.26, 0.8) * 0.22, 0.012))
NOVAS = {
    "via37_ar": [via_ar(k) for k in range(4)], "toque37_via": [via_toque(k) for k in range(5)],
    "toque37_via_fim": lambda: junta((crack(0.030, 1300, 9000) * 1.1, 0), (thump(86, 0.16, 0.45, 0.3) * 1.1, 0.001), (sopro(600, 5200, 0.14, 0.003, 0.10) * 0.9, 0.003), (fio(0.7, 1310) * 0.7, 0.010), (fio(0.5, 1965) * 0.35, 0.030)),
    "ar8_arma_via": lambda: junta((sopro(900, 6400, 0.14, 0.09, 0.04) * 0.6, 0), (fio(0.2, 1740) * 0.18, 0.06)),
    "ar8_desce_via": lambda: junta((sopro(900, 7600, 0.52, 0.42, 0.08) * 0.85, 0), (sobe(980, 460, 0.48, 0.28, 0.10) * 0.10, 0.03)),
    "ar5_pouso_via": lambda: G.reverb(junta((crack(0.032, 1000, 7600) * 0.95, 0), (thump(74, 0.28, 0.45, 0.3) * 1.1, 0.001), (terra(0.34, 101) * 0.6, 0.02), (fio(0.5, 1310) * 0.4, 0.01)), 0.22, 0.09),
    "ar6_impacto_via": lambda: G.reverb(junta((crack(0.05, 800, 8600) * 1.15, 0), (thump(54, 0.55, 0.42, 0.3) * 1.4, 0), (fio(0.8, 1170) * 0.8, 0.012), (graos(0.5, 34, 240, 2800, 0.36, 1905) * 0.6, 0.04)), 0.28, 0.12),
    "desfecho37_via": lambda: junta((sopro(1100, 6800, 0.24, 0.14, 0.08) * 0.4, 0.26), (sopro(2600, 9200, 0.32, 0.12, 0.16) * 0.28, 0.62), (sopro(1800, 7200, 0.12, 0.07, 0.04) * 0.35, 1.06), (modos(0.14, ((760, 0.14, 0.03), (1180, 0.07, 0.02)), 0.001) * 0.7, 1.18)),
    "vela37_ar": [vela_ar(k) for k in range(4)], "toque37_vela": [vela_toque(k) for k in range(5)],
    "toque37_vela_fim": lambda: G.reverb(junta((crack(0.040, 700, 8600) * 1.2, 0), (thump(60, 0.34, 0.42, 0.3) * 1.4, 0.001), (fio(0.9, 740) * 0.7, 0.010), (pavio(0.7, 20) * 1.1, 0.06)), 0.24, 0.10),
    "ar8_arma_vela": lambda: junta((sopro(420, 3600, 0.18, 0.12, 0.05) * 0.6, 0), (pavio(0.22, 21) * 0.5, 0.04)),
    "ar8_desce_vela": lambda: junta((sopro(420, 6200, 0.52, 0.42, 0.08) * 0.95, 0), (pavio(0.5, 22) * 0.6, 0.02), (sobe(620, 280, 0.48, 0.28, 0.10) * 0.10, 0.03)),
    "ar5_pouso_vela": lambda: G.reverb(junta((crack(0.040, 600, 6800) * 1.0, 0), (thump(58, 0.36, 0.45, 0.3) * 1.3, 0.001), (terra(0.4, 102) * 0.7, 0.02), (pavio(0.6, 23) * 0.9, 0.06)), 0.24, 0.11),
    "ar6_impacto_vela": lambda: G.reverb(junta((crack(0.06, 520, 8000) * 1.2, 0), (thump(46, 0.65, 0.42, 0.3) * 1.5, 0), (fio(1.0, 660) * 0.7, 0.012), (pavio(0.8, 24) * 1.2, 0.05)), 0.32, 0.15),
    "desfecho37_vela": lambda: junta((sopro(600, 5200, 0.26, 0.16, 0.08) * 0.35, 0.20), (pavio(0.42, 25) * 0.4, 0.46), (sopro(420, 2600, 0.26, 0.05, 0.18) * 0.7, 0.94), (thump(118, 0.10, 0.45, 0.25) * 0.5, 1.46), (modos(0.12, ((540, 0.14, 0.03), (830, 0.07, 0.02)), 0.001) * 0.7, 1.46)),
    "farol37_ar": [farol_ar(k) for k in range(4)], "toque37_farol": [farol_toque(k) for k in range(5)],
    "toque37_farol_fim": lambda: G.reverb(junta((crack(0.040, 700, 8000) * 1.15, 0), (thump(68, 0.26, 0.42, 0.3) * 1.3, 0.001), (freixo(0.4, 188) * 0.7, 0.004), (vidro(1180, 0.8, 1.0) * 0.38, 0.014), (vidro(1770, 0.6, 0.8) * 0.18, 0.05)), 0.26, 0.11),
    "ar8_arma_farol": lambda: junta((sopro(320, 2800, 0.18, 0.12, 0.05) * 0.6, 0), (vidro(1510, 0.22, 0.8) * 0.14, 0.05)),
    "ar8_desce_farol": lambda: junta((sopro(320, 5200, 0.52, 0.42, 0.08) * 0.95, 0), (sobe(1240, 640, 0.48, 0.28, 0.10) * 0.10, 0.03)),
    "ar5_pouso_farol": lambda: G.reverb(junta((crack(0.040, 620, 6400) * 1.0, 0), (thump(64, 0.32, 0.45, 0.3) * 1.2, 0.001), (terra(0.4, 103) * 0.7, 0.02), (vidro(1290, 0.6, 0.9) * 0.24, 0.02)), 0.26, 0.12),
    "ar6_impacto_farol": lambda: G.reverb(junta((crack(0.06, 560, 8000) * 1.2, 0), (thump(48, 0.6, 0.42, 0.3) * 1.45, 0), (vidro(980, 1.0, 1.0) * 0.42, 0.014), (onda(0.9, 90, 1600, 0.2) * 0.5, 0.05)), 0.34, 0.16),
    "desfecho37_farol": lambda: junta((sopro(360, 3400, 0.24, 0.14, 0.08) * 0.4, 0.32), (thump(118, 0.12, 0.45, 0.25) * 0.9, 0.56), (freixo(0.24, 210) * 0.7, 0.56), (vidro(1060, 0.7, 0.8) * 0.20, 0.57), (vidro(1410, 0.4, 0.8) * 0.10, 1.52)),
    "coronha37_ar": lambda: junta((sopro(420, 3600, 0.13, 0.08, 0.04) * 0.8, 0.02), (freixo(0.12, 260) * 0.15, 0.08)),
    "toque37_coronha": lambda: junta((crack(0.026, 700, 5600) * 1.1, 0), (thump(112, 0.10, 0.48, 0.25) * 1.0, 0.001), (freixo(0.30, 224) * 0.9, 0.002), (modos(0.4, ((143, 0.10, 0.14), (214, 0.05, 0.10))) * 0.5, 0.01)),
    "arco37_exata": lambda: junta((modos(0.45, ((392, 0.16, 0.16), (587, 0.10, 0.12), (1174, 0.04, 0.07))) * 0.9, 0), (crack(0.008, 2200, 8000) * 0.4, 0)),
}
NEW.update(NOVAS)

# 0.10.39 (orientação 058): Ezran. Cada elemento tem um som que junta força e outro que a solta; os dois são da mesma matéria.
def brasa(d, id=1): return junta((sopro(140, 1500, d, d * 0.3, d * 0.5) * 0.9, 0), (graos(d, int(46 * d) + 8, 500, 5200, d * 0.9, 1950 + id) * 0.7, 0))
def trovao(d, id=1): return junta((faisca(min(0.5, d), id) * 1.1, 0), (thump(44, d, 0.42, 0.3) * 1.3, 0.03), (graos(d, int(40 * d) + 8, 60, 700, d * 0.9, 1970 + id) * 0.9, 0.08))
NOVAS = {
    "ezran39_longe": lambda: G.reverb(junta((sopro(90, 700, 2.4, 1.2, 0.9) * 0.9, 0), (fio(2.2, 294) * 0.6, 0.2), (fio(2.0, 441) * 0.4, 0.5), (graos(2.0, 40, 300, 3000, 1.9, 1981) * 0.4, 0.2)), 0.65, 0.5),
    "ezran39_fenda": lambda: G.reverb(junta((brasa(1.0, 1) * 0.8, 0), (vidro(880, 1.0, 1.0) * 0.5, 0.25), (terra(1.0, 1982) * 0.8, 0.5), (trovao(1.2, 2) * 0.8, 0.8)), 0.42, 0.3),
    "ezran39_queda": lambda: G.reverb(junta((estouro(44, 1.1) * 1.4, 0), (brasa(0.8, 3) * 0.7, 0.03), (vidro(660, 1.2, 1.0) * 0.5, 0.03), (trovao(1.4, 4) * 0.8, 0.06)), 0.42, 0.28),
    "ezran39_nome": lambda: G.reverb(junta((fio(2.6, 220) * 1.0, 0), (fio(2.4, 330) * 0.7, 0.08), (fio(2.2, 495) * 0.5, 0.16), (thump(46, 0.8, 0.42, 0.3) * 1.2, 0)), 0.6, 0.45),
    "ezran_fogo_arma": lambda: junta((sopro(120, 1900, 0.7, 0.5, 0.15) * 1.0, 0), (graos(0.7, 40, 700, 5600, 0.7, 1983) * 0.6, 0)),
    "ezran_fogo": [(lambda k: lambda: G.reverb(junta((brasa(0.8, 5 + k) * 1.3, 0), (estouro(62 + 5 * k, 0.4) * 0.9, 0), (sopro(500, 6500, 0.5, 0.02, 0.4) * 0.7, 0.01)), 0.26, 0.12))(k) for k in range(3)],
    "ezran_gelo_arma": lambda: junta((vidro(1480, 0.6, 0.8) * 0.4, 0.05), (graos(0.6, 34, 2400, 9800, 0.55, 1984) * 0.7, 0), (sopro(1600, 8800, 0.6, 0.4, 0.15) * 0.4, 0)),
    "ezran_gelo": [(lambda k: lambda: G.reverb(junta((crack(0.04, 1400 + 200 * k, 10500) * 1.1, 0), (vidro(1040 + 120 * k, 0.8, 1.0) * 0.55, 0.004), (graos(0.6, 44, 1800, 9600, 0.45, 1985 + k) * 0.8, 0.02), (thump(88, 0.2, 0.45, 0.3) * 0.7, 0)), 0.3, 0.14))(k) for k in range(3)],
    "ezran_terra_arma": lambda: junta((terra(0.8, 1990) * 1.1, 0), (sobe(46, 88, 0.8, 0.5, 0.15) * 0.8, 0)),
    "ezran_terra": [(lambda k: lambda: G.reverb(junta((estouro(46 + 4 * k, 0.7) * 1.3, 0), (terra(0.8, 1991 + k) * 1.2, 0.02), (graos(0.9, 40, 160, 1900, 0.6, 1994 + k) * 0.8, 0.06)), 0.3, 0.15))(k) for k in range(3)],
    "ezran_raio_arma": lambda: junta((faisca(0.6, 11) * 0.8, 0), (sobe(180, 920, 0.6, 0.4, 0.1) * 0.25, 0), (sopro(2200, 9800, 0.6, 0.45, 0.1) * 0.5, 0)),
    "ezran_raio": [(lambda k: lambda: G.reverb(junta((crack(0.05, 1000, 12000) * 1.4, 0), (trovao(0.9, 12 + k) * 1.2, 0)), 0.36, 0.2))(k) for k in range(3)],
    "ezran_vapor": lambda: G.reverb(junta((sopro(1200, 9800, 0.9, 0.04, 0.75) * 1.0, 0), (sopro(200, 1600, 0.8, 0.1, 0.6) * 0.7, 0.02)), 0.3, 0.15),
    "ezran_manto": lambda: G.reverb(junta((sopro(260, 2600, 0.7, 0.25, 0.35) * 0.9, 0), (fio(1.2, 392) * 0.4, 0.15), (fio(1.0, 588) * 0.3, 0.25)), 0.4, 0.25),
    "ezran_voo": lambda: G.reverb(junta((sopro(90, 1400, 1.2, 0.5, 0.6) * 1.2, 0), (sobe(60, 190, 1.0, 0.4, 0.4) * 0.6, 0)), 0.35, 0.2),
    "ezran_passo": lambda: junta((sopro(300, 3600, 0.32, 0.08, 0.2) * 1.0, 0), (sopro(80, 500, 0.35, 0.1, 0.2) * 0.6, 0)),
    "ezran_pancada": lambda: G.reverb(junta((estouro(50, 0.7) * 1.4, 0), (graos(0.7, 34, 180, 2600, 0.5, 1998) * 0.7, 0.04)), 0.28, 0.14),
    "ezran_invoca": lambda: G.reverb(junta((fio(1.4, 262) * 0.7, 0), (fio(1.2, 392) * 0.5, 0.12), (terra(0.9, 1999) * 0.7, 0.05), (sobe(90, 260, 0.8, 0.4, 0.3) * 0.5, 0)), 0.45, 0.3),
    "ezran_uniao": lambda: G.reverb(junta((sobe(55, 220, 1.3, 0.9, 0.2) * 0.9, 0), (fio(1.6, 220) * 0.6, 0.1), (fio(1.4, 277) * 0.5, 0.25), (fio(1.3, 330) * 0.5, 0.4), (fio(1.2, 440) * 0.5, 0.55), (estouro(40, 0.9) * 1.1, 1.0)), 0.5, 0.35),
    "ezran_volta": lambda: G.reverb(junta((crack(0.05, 1200, 9800) * 1.2, 0), (fio(0.9, 660) * 0.9, 0.005), (estouro(58, 0.6) * 1.1, 0.01)), 0.32, 0.18),
    "ezran_ferido": [(lambda k: lambda: junta((sopro(300 + 60 * k, 2400, 0.22, 0.03, 0.16) * 0.8, 0), (fio(0.3, 330 + 40 * k) * 0.4, 0.01)))(k) for k in range(2)],
}
NEW.update(NOVAS)


# 0.10.38 (orientação 057): Sabre do Véu. Aço fino e pano: a lâmina quase não soa ao passar, o tecido estala atrás dela, e o fio que ficou se fecha num som só.
def pano(d, k=0): return junta((sopro(200 + 40 * k, 1900, d, d * 0.25, d * 0.5) * 0.9, 0), (crack(0.022, 320, 2600) * 0.5, d * 0.35))
def veu_ar(k): return lambda: junta((sopro(1500 + 200 * k, 8400, 0.12, 0.06, 0.04) * 0.75, 0.02), (pano(0.22, k) * 0.55, 0.07))
def veu_toque(k): return lambda: junta((crack(0.014, 2300 + 220 * k, 10400) * 0.95, 0), (thump(126 + 10 * k, 0.07, 0.5, 0.2) * 0.55, 0.001), (fio(0.22, 2050 + 130 * k) * 0.42, 0.006), (pano(0.18, k) * 0.5, 0.02))
NOVAS = {
    "golpe_sabre_veu": lambda: ar_arma(0.34, 1300, 7200, 0.42, 0, ((2540, 0.08),)),
    "impacto_sabre_veu": lambda: toque(0.32, 176, ((2050, 0.18, 0.10), (3120, 0.11, 0.07), (4700, 0.05, 0.04)), (0.6, 1700, 7600), bate=0.003),
    "veu38_ar": [veu_ar(k) for k in range(4)], "toque38_veu": [veu_toque(k) for k in range(5)],
    "toque38_veu_fim": lambda: junta((crack(0.030, 1500, 9800) * 1.1, 0), (thump(84, 0.18, 0.45, 0.3) * 1.1, 0.001), (fio(0.6, 1640) * 0.6, 0.008), (pano(0.36, 1) * 0.8, 0.04)),
    "veu38_fecha": lambda: junta((volta(sopro(1800, 9000, 0.12, 0.02, 0.08)) * 0.6, 0), (crack(0.020, 2600, 11000) * 1.0, 0.11), (fio(0.5, 2460) * 0.55, 0.112), (pano(0.24, 2) * 0.5, 0.13)),
    "ar8_arma_veu": lambda: junta((pano(0.20, 1) * 0.8, 0), (fio(0.2, 2050) * 0.14, 0.06)),
    "ar8_desce_veu": lambda: junta((sopro(700, 7800, 0.52, 0.42, 0.08) * 0.8, 0), (pano(0.46, 0) * 0.7, 0.03)),
    "ar5_pouso_veu": lambda: G.reverb(junta((crack(0.028, 1300, 8200) * 1.0, 0), (thump(72, 0.26, 0.45, 0.3) * 1.1, 0.001), (terra(0.3, 104) * 0.5, 0.02), (pano(0.5, 1) * 0.8, 0.08)), 0.20, 0.08),
    "ar6_impacto_veu": lambda: G.reverb(junta((crack(0.05, 900, 9200) * 1.15, 0), (thump(54, 0.5, 0.42, 0.3) * 1.35, 0), (fio(0.8, 1530) * 0.7, 0.012), (pano(0.6, 0) * 0.9, 0.10)), 0.28, 0.12),
    "desfecho38_veu": lambda: junta((pano(0.3, 1) * 0.35, 0.24), (sopro(2600, 9200, 0.40, 0.2, 0.18) * 0.3, 0.60), (sopro(1100, 6800, 0.14, 0.08, 0.05) * 0.4, 0.94), (pano(0.34, 2) * 0.35, 1.18), (modos(0.14, ((820, 0.14, 0.03), (1260, 0.07, 0.02)), 0.001) * 0.7, 2.0)),
}
NEW.update(NOVAS)


# 0.10.47 (orientação 066): Aethr. A Singularidade e a Inversão não trazem mais o fim dentro do som de abertura, porque agora quem fecha é o jogador.
NOVAS = {
    "poder_aethr_21": lambda: G.reverb(junta((sobe(210, 36, 1.0, 0.2, 0.5) * 0.9, 0), (modos(4.8, ((41, 0.6, 2.4), (61.5, 0.36, 2.0), (82.6, 0.16, 1.7)), 0.013), 0.1), *[(volta(sopro(120, 1500, 0.5, 0.10, 0.32)) * (0.4 + 0.07 * i), 0.35 + 0.7 * i) for i in range(6)], (graos(4.2, 150, 160, 1900, 3.6, 4701) * 0.45, 0.2), (sobe(38, 74, 4.4, 3.4, 0.5) * 0.5, 0.3)), 0.4, 0.2),
    "poder_aethr_23": lambda: G.reverb(junta((sobe(46, 210, 0.9, 0.3, 0.3) * 0.7, 0), (graos(1.0, 80, 150, 1700, 0.9, 203)[::-1].copy() * 0.8, 0), (sopro(90, 900, 1.1, 0.6, 0.3) * 0.7, 0.05), (modos(2.2, ((330, 0.10, 1.2), (495, 0.07, 1.0), (165, 0.12, 1.4)), 0.006), 0.5)), 0.45, 0.25),
    "aethr47_instante": lambda: G.reverb(junta((crack(0.05, 1800, 9800) * 1.0, 0), (thump(38, 1.1, 0.4, 0.25) * 1.5, 0.01), (sobe(980, 92, 0.9, 0.01, 0.6) * 0.42, 0.02), (vidro(1960, 1.2, 0.7) * 0.22, 0.03), (thump(34, 0.6, 0.4, 0.2) * 0.8, 0.55)), 0.6, 0.34),
    "aethr47_engole": lambda: junta((volta(sopro(300, 5200, 0.22, 0.03, 0.18)) * 0.9, 0), (thump(58, 0.3, 0.4, 0.2) * 1.0, 0.2)),
    "aethr47_desaba": lambda: G.reverb(junta((volta(crack(0.16, 300, 5200)) * 0.8, 0), (crack(0.14, 200, 7200) * 1.3, 0.15), (thump(29, 1.6, 0.4, 0.35) * 2.0, 0.15), (thump(58, 0.5, 0.5, 0.5) * 1.0, 0.16), (graos(1.2, 90, 120, 1700, 0.9, 4702) * 0.9, 0.22), (sobe(420, 44, 0.7, 0.01, 0.5) * 0.5, 0.15)), 0.45, 0.26),
    "aethr47_solta": lambda: junta((sobe(620, 48, 0.24, 0.02, 0.05) * 0.8, 0), (sopro(200, 3200, 0.22, 0.16, 0.04) * 0.8, 0)),
}
NEW.update(NOVAS)


# 0.10.51 (orientação 069): brechas. A ruptura abre e só depois desaba; no embate as duas forças param uma na outra; o flanco é um talho rente; retomar vida é quase um fôlego.
NOVAS = {
    "ruptura51": lambda: G.reverb(junta((volta(sopro(300, 5200, 0.14, 0.02, 0.10)) * 0.6, 0), (crack(0.06, 700, 10400) * 1.3, 0.10), (thump(46, 0.5, 0.45, 0.4) * 1.5, 0.10), (crack(0.10, 220, 5200) * 1.1, 0.34), (thump(30, 1.2, 0.4, 0.35) * 1.8, 0.34), (graos(0.9, 60, 160, 2400, 0.7, 511) * 0.8, 0.37), (fio(1.1, 740) * 0.35, 0.36)), 0.3, 0.18),
    "embate51": lambda: G.reverb(junta((crack(0.035, 1600, 11200) * 1.3, 0), (thump(62, 0.45, 0.45, 0.35) * 1.5, 0.001), (fio(1.2, 880) * 0.7, 0.006), (fio(1.0, 1174) * 0.4, 0.012), (volta(sopro(200, 3600, 0.30, 0.04, 0.22)) * 0.5, 0.14)), 0.32, 0.18),
    "flanco51": lambda: junta((sopro(1200, 8200, 0.16, 0.05, 0.08) * 0.8, 0), (crack(0.020, 1700, 9800) * 1.0, 0.04), (thump(92, 0.16, 0.45, 0.3) * 0.9, 0.041), (fio(0.35, 1560) * 0.4, 0.05)),
    "retoma51": lambda: junta((sobe(330, 494, 0.22, 0.08, 0.10) * 0.35, 0), (sopro(500, 2600, 0.24, 0.08, 0.14) * 0.35, 0)),
}
NEW.update(NOVAS)


# 0.10.54 (orientação 071): a ruptura de cada arma. Todas têm um só golpe grave; o que muda é a matéria que o acompanha e a cauda.
NOVAS = {
    "ruptura54_marreta": lambda: G.reverb(junta((estouro(34, 1.0) * 1.5, 0), (crack(0.10, 160, 4200) * 1.2, 0), (terra(1.3, 540) * 1.0, 0.04), (thump(27, 1.2, 0.4, 0.2) * 1.4, 0.02)), 0.45, 0.24),
    "ruptura54_foice": lambda: G.reverb(junta((volta(sopro(500, 6200, 0.16, 0.02, 0.12)) * 0.7, 0), (crack(0.05, 700, 9000) * 1.2, 0.10), (modos(1.5, ((392, 0.16, 0.9), (612, 0.11, 0.7), (985, 0.07, 0.5)), 0.005) * 0.9, 0.105), (thump(52, 0.5, 0.45, 0.3) * 1.4, 0.10)), 0.4, 0.2),
    "ruptura54_folha": lambda: G.reverb(junta((thump(40, 0.9, 0.42, 0.4) * 1.8, 0), (crack(0.08, 220, 3800) * 1.2, 0), (sopro(90, 1300, 0.8, 0.03, 0.6) * 0.9, 0.03), (modos(0.9, ((128, 0.2, 0.5), (203, 0.12, 0.4)), 0.002) * 0.9, 0.004)), 0.4, 0.2),
    "ruptura54_linha": lambda: G.reverb(junta((crack(0.016, 2600, 11500) * 1.1, 0), (sopro(2400, 10800, 0.40, 0.01, 0.34) * 0.6, 0.004), (fio(1.4, 1318) * 0.55, 0.01), (thump(60, 0.3, 0.45, 0.2) * 0.8, 0.002)), 0.45, 0.26),
    "ruptura54_haste": lambda: G.reverb(junta((crack(0.028, 1100, 8200) * 1.2, 0), (thump(74, 0.35, 0.45, 0.35) * 1.5, 0.001), (modos(0.5, ((186, 0.24, 0.16), (402, 0.14, 0.11), (731, 0.08, 0.07)), 0.001) * 1.0, 0.002), (sopro(400, 3600, 0.3, 0.02, 0.24) * 0.6, 0.02)), 0.28, 0.12),
    "ruptura54_punho": lambda: G.reverb(junta((thump(58, 0.45, 0.5, 0.5) * 2.0, 0), (crack(0.05, 260, 3400) * 1.0, 0), (modos(0.8, ((233, 0.16, 0.4), (349, 0.1, 0.3)), 0.002) * 0.7, 0.004)), 0.24, 0.1),
    "ruptura54_dente": lambda: junta(*[(crack(0.014, 1900 + 160 * k, 10200) * (0.6 + 0.08 * k), 0.028 * k) for k in range(5)], (thump(96, 0.22, 0.45, 0.3) * 1.2, 0.14), (fio(0.5, 1760) * 0.5, 0.145), (crack(0.03, 1200, 9800) * 1.1, 0.14)),
    "ruptura54_via": lambda: G.reverb(junta((sopro(1200, 8200, 0.12, 0.05, 0.05) * 0.7, 0), (crack(0.024, 1700, 9900) * 1.2, 0.06), (thump(80, 0.28, 0.45, 0.3) * 1.2, 0.061), (fio(0.9, 1174) * 0.6, 0.065), (fio(0.8, 1760) * 0.35, 0.12)), 0.3, 0.14),
    "ruptura54_vela": lambda: G.reverb(junta((crack(0.022, 1500, 10400) * 1.2, 0), (thump(46, 0.7, 0.42, 0.25) * 1.4, 0.001), (vidro(988, 1.8, 0.6) * 0.45, 0.01), (vidro(1482, 1.5, 0.5) * 0.22, 0.09)), 0.55, 0.32),
    "ruptura54_farol": lambda: G.reverb(junta((crack(0.03, 1300, 9000) * 1.1, 0), (thump(66, 0.4, 0.45, 0.3) * 1.3, 0.001), (vidro(1244, 1.1, 0.8) * 0.5, 0.004), (graos(0.7, 46, 2600, 9000, 0.4, 5401) * 0.6, 0.02)), 0.4, 0.2),
    "ruptura54_veu": lambda: G.reverb(junta((pano(0.34, 1) * 1.0, 0), (crack(0.022, 1900, 10400) * 1.1, 0.05), (fio(0.7, 1640) * 0.5, 0.055), (thump(78, 0.24, 0.45, 0.3) * 1.1, 0.051), (pano(0.5, 0) * 0.7, 0.16)), 0.3, 0.14),
    "ruptura54_arco": lambda: G.reverb(junta((crack(0.05, 420, 6200) * 1.3, 0), (graos(0.5, 38, 500, 4200, 0.3, 5402) * 0.9, 0.01), (thump(88, 0.24, 0.45, 0.3) * 1.2, 0.001)), 0.3, 0.14),
    "ruptura54_magia": lambda: G.reverb(junta((volta(sopro(700, 6800, 0.14, 0.02, 0.10)) * 0.7, 0), (crack(0.04, 1000, 9600) * 1.1, 0.09), (thump(54, 0.6, 0.42, 0.25) * 1.2, 0.09), (modos(1.6, ((440, 0.12, 0.9), (660, 0.09, 0.8), (1108, 0.05, 0.5)), 0.006) * 0.8, 0.10)), 0.45, 0.26),
    "fere54": [(lambda k: lambda: junta((crack(0.018, 1200 + 200 * k, 8600) * 0.9, 0), (thump(104 + 9 * k, 0.12, 0.45, 0.3) * 1.0, 0.001)))(k) for k in range(3)],
    "eco54": [(lambda k: lambda: junta((volta(sopro(600, 4800, 0.08, 0.02, 0.05)) * 0.5, 0), (crack(0.02, 900 + 150 * k, 7200) * 0.7, 0.06), (thump(70 + 8 * k, 0.24, 0.45, 0.3) * 1.0, 0.06)))(k) for k in range(3)],
}
NEW.update(NOVAS)


if __name__ == "__main__":
    path = G.OUT.parent / "sounds.json"
    js = json.loads(path.read_text(encoding="utf-8"))
    only = set(TRILHAS) if sys.argv[1:] == ["trilhas"] else set(NOVAS) if sys.argv[1:] == ["novas"] else set(sys.argv[1:])  # nomes na linha de comando: gera só esses, sem regravar os demais
    for name, fn in NEW.items():
        if only and name not in only:
            continue
        files = [name] + [f"{name}_{k + 1}" for k in range(1, len(fn))] if isinstance(fn, list) else [name]
        for file, make in zip(files, fn if isinstance(fn, list) else [fn]):
            G.write(file, make())
        js[name] = {"sounds": [{"name": f"ohm:{file}"} for file in files], "subtitle": f"ohm.som.{name}"}
    path.write_text(json.dumps(js, indent=1), encoding="utf-8")
    print("ok", len(NEW))
