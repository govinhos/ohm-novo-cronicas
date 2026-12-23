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


ARMAS = {
    "golpe_espada_viagem": lambda: balanco(0.30, 700, 4200, 0.0, 0.08), "impacto_espada_viagem": lambda: impacto(0.34, 150, ((1870, 0.16), (3110, 0.10)), 0.55),
    "golpe_espada_treino": lambda: balanco(0.24, 500, 2600), "impacto_espada_treino": lambda: impacto(0.24, 190, ((620, 0.25), (1010, 0.12)), 0.35, (500, 2400), 0.03),
    "golpe_lanca_patrulha": lambda: balanco(0.22, 900, 3400, 0.10), "impacto_lanca_patrulha": lambda: impacto(0.26, 170, ((480, 0.20), (2250, 0.10)), 0.6, (1200, 4200), 0.04),
    "golpe_dentes_vau": lambda: balanco(0.15, 1800, 7800, 0.0, 0.05, 0.07), "impacto_dentes_vau": lambda: impacto(0.18, 260, ((3350, 0.18), (4980, 0.10)), 0.6, (2200, 8000), 0.03),
    "golpe_decima_batida": lambda: balanco(0.62, 90, 900, 0.55), "impacto_decima_batida": lambda: impacto(0.80, 52, ((174, 0.35), (263, 0.18)), 0.45, (200, 1800), 0.22),
    "golpe_farol_submerso": lambda: balanco(0.34, 1100, 5200, 0.06, 0.14), "impacto_farol_submerso": lambda: impacto(0.42, 165, ((1480, 0.20), (2790, 0.16), (4370, 0.08)), 0.4, cauda=0.12),
    "golpe_horizonte_partido": lambda: balanco(0.36, 900, 5600, 0.0, 0.12), "impacto_horizonte_partido": lambda: impacto(0.32, 175, ((2210, 0.18), (3470, 0.10)), 0.65, (1500, 6500)),
    "golpe_fio_vigilia": lambda: balanco(0.28, 1200, 4800, 0.08, 0.10), "impacto_fio_vigilia": lambda: impacto(0.38, 135, ((1540, 0.20), (2630, 0.12)), 0.6, cauda=0.10),
    "golpe_costela_acude": lambda: balanco(0.55, 150, 1500, 0.40), "impacto_costela_acude": lambda: impacto(0.55, 74, ((310, 0.28), (505, 0.16)), 0.6, (300, 2600), 0.09),
    "golpe_lua_cobre": lambda: balanco(0.46, 500, 3000, 0.12, 0.16), "impacto_lua_cobre": lambda: impacto(0.50, 120, ((730, 0.24), (1190, 0.18), (1960, 0.10)), 0.5, cauda=0.16),
    "golpe_punhos_fundidor": lambda: balanco(0.16, 250, 1600, 0.25), "impacto_punhos_fundidor": lambda: impacto(0.30, 98, ((410, 0.22), (655, 0.10)), 0.7, (400, 3000), 0.05),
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

if __name__ == "__main__":
    path = G.OUT.parent / "sounds.json"
    js = json.loads(path.read_text(encoding="utf-8"))
    only = set(sys.argv[1:])  # nomes na linha de comando: gera só esses, sem regravar os demais
    for name, fn in NEW.items():
        if only and name not in only:
            continue
        G.write(name, fn())
        js[name] = {"sounds": [{"name": f"ohm:{name}"}], "subtitle": f"ohm.som.{name}"}
    path.write_text(json.dumps(js, indent=1), encoding="utf-8")
    print("ok", len(NEW))
