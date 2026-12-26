"""Corpo de treino das animações do OHM (0.10.0): poses em medidas de gente, resolvidas para o esqueleto do Epic Fight.

As animações são autorais: nada aqui lê ou copia arquivo do Epic Fight. Só o tamanho dos ossos e a pose de repouso do
bípede entram, como medida de encaixe (REPOUSO).

Espaço do corpo: x para a direita, y para a frente, z para cima, em blocos, com a origem no chão onde o golpe começou.
O deslocamento horizontal do quadril (px, py) move o jogador de verdade; os pés são dados no mesmo espaço, então um pé
que não muda de valor fica plantado enquanto o corpo passa por cima dele.
"""
import json
import math
from pathlib import Path

import numpy as np

FPS = 30
# junta: (pai, matriz local de repouso 3x4)
_a, _b = 0.952114, 0.305743
REPOUSO = {
    "Root": (None, [[1, 0, 0, 0], [0, 0, -1, 0], [0, 1, 0, 0.763972]]),
    "Thigh_R": ("Root", [[1, 0, 0, 0.125], [0, -1, 0, -0.002831], [0, 0, -1, 0]]),
    "Leg_R": ("Thigh_R", [[1, 0, 0, 0], [0, 1, 0, 0.37472], [0, 0, 1, 0]]),
    "Knee_R": ("Thigh_R", [[1, 0, 0, 0], [0, 0, -1, 0.37472], [0, 1, 0, 0]]),
    "Thigh_L": ("Root", [[1, 0, 0, -0.125], [0, -1, 0, -0.002831], [0, 0, -1, 0]]),
    "Leg_L": ("Thigh_L", [[1, 0, 0, 0], [0, 1, 0, 0.37472], [0, 0, 1, 0]]),
    "Knee_L": ("Thigh_L", [[1, 0, 0, 0], [0, 0, -1, 0.37472], [0, 1, 0, 0]]),
    "Torso": ("Root", [[1, 0, 0, 0], [0, 1, 0, 0.05], [0, 0, 1, 0]]),
    "Chest": ("Torso", [[1, 0, 0, 0], [0, 1, 0, 0.3], [0, 0, 1, 0]]),
    "Head": ("Chest", [[1, 0, 0, 0], [0, 1, 0, 0.4], [0, 0, 1, 0]]),
    "Shoulder_R": ("Chest", [[0, _a, _b, 0], [0, -_b, _a, 0.4], [1, 0, 0, 0]]),
    "Arm_R": ("Shoulder_R", [[0, 0, -1, 0], [_a, _b, 0, 0.39386], [_b, -_a, 0, 0]]),
    "Hand_R": ("Arm_R", [[1, 0, 0, 0], [0, 0.993938, 0.109947, 0.3], [0, -0.109947, 0.993938, 0]]),
    "Tool_R": ("Hand_R", [[1, 0, 0, 0], [0, -0.999836, 0.018122, 0.272858], [0, -0.018122, -0.999836, 0]]),
    "Elbow_R": ("Arm_R", [[-1, 0, 0, 0], [0, 0, -1, 0.3], [0, -1, 0, 0]]),
    "Shoulder_L": ("Chest", [[0, -_a, -_b, 0], [0, -_b, _a, 0.4], [-1, 0, 0, 0]]),
    "Arm_L": ("Shoulder_L", [[0, 0, 1, 0], [-_a, _b, 0, 0.39386], [-_b, -_a, 0, 0]]),
    "Hand_L": ("Arm_L", [[1, 0, 0, 0], [0, 0.993938, 0.109947, 0.3], [0, -0.109947, 0.993938, 0]]),
    "Tool_L": ("Hand_L", [[1, 0, 0, 0], [0, -0.999836, 0.018122, 0.272858], [0, -0.018122, -0.999836, 0]]),
    "Elbow_L": ("Arm_L", [[-1, 0, 0, 0], [0, 0, -1, 0.3], [0, -1, 0, 0]]),
}
REST = {k: (p, np.vstack([np.array(m, float), [0, 0, 0, 1]])) for k, (p, m) in REPOUSO.items()}
R0 = REST["Root"][1][:3, :3]
BRACO, ANTE, PERNA = 0.3, 0.272858, 0.37472

# Parâmetros da pose e valor de partida. Ângulos em graus; giro e azimute positivos = para a direita.
BASE = dict(
    px=0, py=0, z=0.70, yaw=0, lean=4, tilt=0,          # quadril: posição, giro, inclinação à frente e para a direita
    cyaw=0, clean=4, ctilt=0,                            # peito além do quadril
    spin=0,                                              # gira o corpo inteiro (mãos e pés juntos): voltas completas
    flip=0, roll=0,                                      # 0.10.15, só no ar: cambalhota à frente e tombo para a direita, em volta do quadril
    rfx=0.17, rfy=-0.18, rfz=0, rft=25,                  # pé direito: lugar, altura e ponta para fora
    lfx=-0.17, lfy=0.20, lfz=0, lft=-10,
    az=35, el=-30, r=0.52, baz=5, bel=35, cut=0,         # mão direita (em volta do peito) e lâmina
    laz=-30, lel=-35, lr=0.42, lbaz=-5, lbel=35, lcut=180,  # mão esquerda livre e a segunda lâmina
    grip=0, off=-0.3,                                    # mão esquerda na haste: quanto e onde (blocos, + = para a ponta)
    look=1, nod=0, relbow=0, lelbow=0,                   # cabeça no alvo; cotovelos: 0 para baixo e fora, 1 erguidos
)
NOMES = list(BASE)


def rx(d): c, s = math.cos(math.radians(d)), math.sin(math.radians(d)); return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
def ry(d): c, s = math.cos(math.radians(d)), math.sin(math.radians(d)); return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
def rz(d): c, s = math.cos(math.radians(d)), math.sin(math.radians(d)); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])
def tilt(yaw, lean, side): return rz(-yaw) @ rx(-lean) @ ry(side)
def unit(v): return v / max(1e-9, np.linalg.norm(v))


def way(az, el):
    """Direção por azimute (0 = frente, + = direita) e elevação; a elevação pode passar de 90 (lâmina atrás da cabeça)."""
    a, e = math.radians(az), math.radians(el)
    return np.array([math.sin(a) * math.cos(e), math.cos(a) * math.cos(e), math.sin(e)])


def tangents(az, el):
    a, e = math.radians(az), math.radians(el)
    left = np.array([-math.cos(a), math.sin(a), 0.0])
    up = np.array([-math.sin(a) * math.sin(e), -math.cos(a) * math.sin(e), math.cos(e)])
    return left, up


def blade(az, el, cut):
    """Giro da mão com a lâmina em −z e o fio em −y. cut: 0 corta para a esquerda, 90 para cima, 180 direita, −90 para baixo."""
    d = way(az, el)
    left, up = tangents(az, el)
    edge = math.cos(math.radians(cut)) * left + math.sin(math.radians(cut)) * up
    z, y = -d, -edge
    return np.column_stack([np.cross(y, z), y, z])


def pchip(ts, vs, x):
    """Interpolação cúbica sem ultrapassar os quadros-chave: pausa fica parada e passagem não freia."""
    n = len(ts)
    if n == 1: return vs[0]
    h = [ts[i + 1] - ts[i] for i in range(n - 1)]
    d = [(vs[i + 1] - vs[i]) / h[i] for i in range(n - 1)]
    m = [0.0] * n
    for i in range(1, n - 1):
        if d[i - 1] * d[i] > 0:
            a, b = 2 * h[i] + h[i - 1], h[i] + 2 * h[i - 1]
            m[i] = (a + b) / (a / d[i - 1] + b / d[i])
    x = min(max(x, ts[0]), ts[-1])
    i = max(0, min(n - 2, next((k for k in range(n - 1) if x <= ts[k + 1]), n - 2)))
    t = (x - ts[i]) / h[i]
    return ((2 * t**3 - 3 * t**2 + 1) * vs[i] + (t**3 - 2 * t**2 + t) * h[i] * m[i]
            + (-2 * t**3 + 3 * t**2) * vs[i + 1] + (t**3 - t**2) * h[i] * m[i + 1])


def bone2(a, b, l1, l2, pole):
    """Dois ossos de a até b, com a dobra para o lado de pole. Devolve direção do primeiro, lado da dobra, ângulo e sobra."""
    v = b - a
    far = np.linalg.norm(v)
    d = min(max(far, abs(l1 - l2) + 0.02), l1 + l2 - 1e-4)
    axis = unit(v)
    side = pole - axis * (pole @ axis)
    if np.linalg.norm(side) < 1e-4: side = np.cross(axis, [1, 0, 0])
    side = unit(side)
    ca = (l1 * l1 + d * d - l2 * l2) / (2 * l1 * d)
    sa = math.sqrt(max(0, 1 - ca * ca))
    first = axis * ca + side * sa
    bend = math.degrees(math.acos(max(-1, min(1, (d * d - l1 * l1 - l2 * l2) / (2 * l1 * l2)))))
    return first, unit(side - first * (side @ first)), bend, max(0, far - d)


def frame(R, t):
    m = np.eye(4)
    m[:3, :3], m[:3, 3] = R, t
    return m


# O quadril puxa o peito, o peito puxa o braço; a mão livre e a cabeça chegam depois. A mão da arma e o deslocamento (px, py) ficam no tempo
# das chaves, então o instante do contato continua sendo o que o golpe declara.
CADEIA = dict(yaw=0.045, lean=0.04, tilt=0.04, z=0.02, cyaw=0.022, clean=0.018, ctilt=0.018, laz=-0.035, lel=-0.035, lr=-0.03, lelbow=-0.03, nod=-0.04)


class Clip:
    """Quadros-chave de um golpe. Cada chave só diz o que muda em relação à anterior."""

    def __init__(self, base=None):
        self.start = dict(BASE, **(base or {}))
        self.keys = []
        self.windows = []  # (início, fim) do contato: ali o fio segue a direção do corte
        self.thrust = False
        self.feet = {}     # trilha própria de cada pé: um passo não depende dos quadros-chave do corpo

    def _foot(self, foot):
        return self.feet.setdefault(foot, [(0.0, [self.start[foot + c] for c in "xyzt"])])

    def mirror(self):
        """O mesmo golpe para o outro lado. Só para armas em par: as mãos trocam de papel."""
        def flip(v):
            o = dict(v)
            for k in ("px", "yaw", "tilt", "cyaw", "ctilt", "spin", "roll"): o[k] = -v[k]
            for a, b, sign in (("az", "laz", -1), ("el", "lel", 1), ("r", "lr", 1), ("baz", "lbaz", -1), ("bel", "lbel", 1), ("relbow", "lelbow", 1),
                               ("rfx", "lfx", -1), ("rfy", "lfy", 1), ("rfz", "lfz", 1), ("rft", "lft", -1)):
                o[a], o[b] = sign * v[b], sign * v[a]
            o["cut"], o["lcut"] = 180 - v["lcut"], 180 - v["cut"]
            return o
        c = Clip()
        c.start, c.keys = flip(self.start), [(t, flip(v)) for t, v in self.keys]
        c.feet = {{"rf": "lf", "lf": "rf"}[f]: [(t, [-v[0], v[1], v[2], -v[3]]) for t, v in tr] for f, tr in self.feet.items()}
        c.dual, c.thrust, c.cadeia = self.dual, self.thrust, self.cadeia
        return c

    def step(self, foot, t0, t1, x, y, toe=None, lift=0.12):
        """Um passo: o pé ("rf" ou "lf") sai do chão em t0 e pisa em t1 no lugar (x, y)."""
        tr = self._foot(foot)
        t, v = tr[-1]
        toe = v[3] if toe is None else toe
        if t0 > t + 1e-3: tr.append((t0, list(v)))
        mid = [(v[0] + x) / 2, (v[1] + y) / 2, max(v[2], lift), (v[3] + toe) / 2]
        tr.append(((t0 + t1) / 2, mid))
        tr.append((t1, [x, y, 0, toe]))
        return self

    def rest(self, t, **kw):
        """Volta à guarda de partida no lugar em que o golpe acabou, recolhendo os pés."""
        last = self.end
        x, y = self.keys[-1][1]["px"], self.keys[-1][1]["py"]
        turns, over, side = (round(self.keys[-1][1][k] / 360) * 360 for k in ("spin", "flip", "roll"))
        for foot in ("rf", "lf"):
            v = self._foot(foot)[-1]
            gx, gy = self.start[foot + "x"] + x, self.start[foot + "y"] + y
            if math.hypot(v[1][0] - gx, v[1][1] - gy) > 0.08:
                a = max(v[0], last)
                b = (a + t) / 2
                self.step(foot, *((a, b) if foot == "rf" else (b, t)), gx, gy, self.start[foot + "t"], 0.06)
        return self.key(t, **dict(self.start, px=x, py=y, spin=turns, flip=over, roll=side, **kw))

    def key(self, t, **kw):
        prev = self.keys[-1][1] if self.keys else self.start
        bad = set(kw) - set(BASE)
        if bad: raise KeyError(bad)
        self.keys.append((t, dict(prev, **kw)))
        return self

    @property
    def end(self): return self.keys[-1][0]

    cadeia = {}  # corpo em cadeia (0.10.11): parâmetro -> segundos de avanço (+) ou atraso (−) em relação à mão da arma

    def at(self, t):
        ts = [k[0] for k in self.keys]
        solta = min(1, max(0, t / 0.08))  # no primeiro instante todas as partes saem juntas da pose de partida
        p = {n: pchip(ts, [k[1][n] for k in self.keys], t + self.cadeia.get(n, 0) * solta) for n in NOMES}
        for foot, tr in self.feet.items():
            for i, c in enumerate("xyzt"): p[foot + c] = pchip([k[0] for k in tr], [k[1][i] for k in tr], t)
        return p

    def solve(self, p):
        """Matrizes globais de todas as juntas e as medidas de conferência. O quadril desce o que faltar para os pés alcançarem."""
        g, slip = self._pose(p)
        need = max(slip["peR"], slip["peL"])
        if need > 0.004:
            lo, hi = 0.0, max(0.0, p["z"] - 0.46)
            for _ in range(7):
                mid = (lo + hi) / 2
                s = self._pose(dict(p, z=p["z"] - mid))[1]
                if max(s["peR"], s["peL"]) > 0.004: lo = mid
                else: hi = mid
            g, slip = self._pose(dict(p, z=p["z"] - hi))
        return g, slip

    def _pose(self, p):
        F = rx(-p["flip"]) @ ry(p["roll"])
        S, air = rz(-p["spin"]) @ F, bool(p["flip"] or p["roll"])
        root = np.array([p["px"], p["py"], p["z"]])
        hip = S @ tilt(p["yaw"], p["lean"], p["tilt"])
        half = tilt(p["cyaw"] / 2, p["clean"] / 2, p["ctilt"] / 2)
        g = {"Root": frame(hip @ R0, root)}

        def child(name, rot=None):
            par, loc = REST[name]
            m = g[par] @ loc
            if rot is not None: m[:3, :3] = rot
            g[name] = m
            return m
        torso = hip @ half
        child("Torso", torso @ R0)
        chest = torso @ half
        child("Chest", chest @ R0)
        # cabeça: olha para a frente do golpe até onde o pescoço deixa
        fwd = chest @ np.array([0, 1, 0])
        if air: fwd = rz(-p["spin"]) @ S.T @ fwd  # de ponta-cabeça, o pescoço segue o corpo e não o horizonte
        body = math.degrees(math.atan2(fwd[0], fwd[1]))
        turn = max(-65, min(65, (-body + 180) % 360 - 180)) * p["look"]
        level = -math.degrees(math.asin(max(-1, min(1, fwd[2]))))
        child("Head", chest @ rz(-turn) @ rx(level * 0.85 * p["look"] - p["nod"]) @ R0)

        centre = g["Chest"][:3, 3] + chest @ np.array([0, 0, 0.28])
        hold = S @ blade(p["baz"], p["bel"], p["cut"])
        hand = centre + S @ way(p["az"], p["el"]) * p["r"]
        shaft = -hold[:, 2]
        free = centre + S @ way(p["laz"], p["lel"]) * p["lr"]
        slip = {}
        for _ in range(4 if p["grip"] > 0.5 else 1):
            for s, sign, goal, lift in (("R", 1, hand, p["relbow"]), ("L", -1, None, p["lelbow"])):
                child("Shoulder_" + s)
                at = child("Arm_" + s)[:3, 3].copy()
                if goal is None: goal = free * (1 - p["grip"]) + self._slide(g["Tool_R"][:3, 3], shaft, p["off"], at) * p["grip"]
                pole = chest @ (np.array([sign * 0.55, -0.35, -0.8]) * (1 - lift) + np.array([sign * 0.95, -0.25, 0.35]) * lift)
                y, out, bend, slip[s] = bone2(at, goal, BRACO, ANTE, pole)
                z = -out
                arm = np.column_stack([np.cross(y, z), y, z])
                g["Arm_" + s][:3, :3] = arm
                child("Hand_" + s, arm @ rx(bend))
                tool = child("Tool_" + s)
                if s == "R": tool[:3, :3] = hold
                elif self.dual: tool[:3, :3] = S @ blade(p["lbaz"], p["lbel"], p["lcut"])
                elif p["grip"] > 0.5: tool[:3, :3] = hold
                child("Elbow_" + s)[:3, 3] = at + y * (BRACO + 0.0017 * max(0, bend))
            if slip["L"] < 0.01: break
            hand = g["Tool_R"][:3, 3] + unit(g["Arm_L"][:3, 3] - goal) * slip["L"] * p["grip"]  # as duas mãos no cabo: a arma vem para perto
        for s, k, sign in (("R", "rf", 1), ("L", "lf", -1)):
            at = child("Thigh_" + s)[:3, 3].copy()
            foot = S @ np.array([p[k + "x"], p[k + "y"], 0]) if p["spin"] else np.array([p[k + "x"], p[k + "y"], 0.0])
            if p["spin"]:  # numa volta os pés giram em torno do quadril
                o = np.array([p["px"], p["py"], 0])
                foot = o + S @ (np.array([p[k + "x"], p[k + "y"], 0]) - o)
            foot = foot + [0, 0, p[k + "z"]]
            pole = S @ way(p[k + "t"], 0) + [0, 0, 0.1]
            if air:  # na cambalhota os pés dão a volta com o quadril
                foot = root + S @ (np.array([p[k + "x"], p[k + "y"], p[k + "z"]]) - root)
                pole = S @ (way(p[k + "t"], 0) + [0, 0, 0.1])
            y, out, bend, slip["pe" + s] = bone2(at, foot, PERNA, PERNA, pole)
            leg = np.column_stack([np.cross(y, out), y, out])
            g["Thigh_" + s][:3, :3] = leg
            child("Leg_" + s, leg @ rx(-bend))
            child("Knee_" + s)[:3, 3] = at + y * (PERNA + 0.0013 * max(0, bend - 20))
        return g, slip

    dual = False
    shaft_range = (-0.5, -0.11)  # trecho da haste em que a mão esquerda pode correr

    def _slide(self, hand, shaft, want, shoulder):
        """A mão esquerda corre pela haste até onde o braço alcança, o mais perto possível do lugar pedido."""
        lo, hi = self.shaft_range
        reach = BRACO + ANTE - 0.012
        b = (hand - shoulder) @ shaft
        c = (hand - shoulder) @ (hand - shoulder) - reach * reach
        disc = b * b - c
        at = min(max(want, lo), hi)
        if disc <= 0: at = min(max(-b, lo), hi)
        else:
            r = math.sqrt(disc)
            at = min(max(min(max(at, -b - r), -b + r), lo), hi)
        return hand + shaft * at

    def bake(self):
        """Amostra o golpe e alinha o fio com a direção real do corte dentro de cada janela de contato."""
        n = max(2, round(self.end * FPS) + 1)
        ts = [self.end * i / (n - 1) for i in range(n)]
        poses = [self.at(t) for t in ts]
        if not self.thrust and self.windows:
            for hand, naz, nel, ncut in (("R", "baz", "bel", "cut"),) + ((("L", "lbaz", "lbel", "lcut"),) if self.dual else ()):
                marks = []
                for a, b, *who in self.windows:
                    if who and hand not in who[0]: continue
                    for t in np.linspace(a, b, 5):
                        tip = []
                        for dt in (-0.012, 0.012):
                            g, _ = self.solve(self.at(t + dt))
                            tip.append((g["Tool_" + hand] @ np.array([0, 0, -1.1, 1]))[:3])
                        q = self.at(t)
                        v = (rz(-q["spin"]) @ rx(-q["flip"]) @ ry(q["roll"])).T @ (tip[1] - tip[0])
                        left, up = tangents(q[naz], q[nel])
                        marks.append((t, math.degrees(math.atan2(v @ up, v @ left))))
                if not marks: continue
                un = [marks[0]]
                for t, c in marks[1:]:
                    last = un[-1][1]
                    un.append((t, last + (c - last + 180) % 360 - 180))
                uts = []
                for t, c in un:
                    if not uts or t > uts[-1][0] + 1e-4: uts.append((t, c))
                for t, p in zip(ts, poses): p[ncut] = pchip([u[0] for u in uts], [u[1] for u in uts], t)
        out = [self.solve(p) for p in poses]
        return ts, [o[0] for o in out], [o[1] for o in out], poses

    def tracks(self):
        """Matrizes locais por junta, sem os quadros que a interpolação reta já reproduz."""
        ts, gs, _, _ = self.bake()
        res = []
        for name, (par, _) in REST.items():
            loc = [g[name] if par is None else np.linalg.inv(g[par]) @ g[name] for g in gs]
            keep = [0]
            while keep[-1] < len(ts) - 1:
                i, j = keep[-1], keep[-1] + 1
                while j + 1 < len(ts) and all(
                        np.abs(loc[k] - (loc[i] + (loc[j + 1] - loc[i]) * (k - i) / (j + 1 - i))).max() < 0.003 for k in range(i + 1, j + 1)): j += 1
                keep.append(j)
            res.append({"name": name, "time": [round(ts[k], 4) for k in keep],
                        "transform": [[round(float(v), 5) + 0.0 for v in loc[k].flatten()] for k in keep]})
        return res


def check(name, clip):
    """Conferência por conta: mão que não alcança, pé que solta, ponta no chão e o caminho da lâmina no contato."""
    ts, gs, slips, poses = clip.bake()
    notes = []
    worst = {k: max((s[k], t) for s, t in zip(slips, ts)) for k in slips[0]}
    for k, lim in (("R", 0.20), ("L", 0.20), ("peR", 0.15), ("peL", 0.15)):
        v, t = worst[k]
        if v > lim: notes.append(f"{k} solta {v:.2f} em {t:.2f}")
    low = min(((g["Tool_R"] @ np.array([0, 0, -1.2, 1]))[2], t) for g, t in zip(gs, ts))
    if low[0] < -0.12: notes.append(f"ponta no chão {low[0]:.2f} em {low[1]:.2f}")
    if clip.start["grip"]:
        off = max((s["L"], t) for s, t in zip(slips, ts))
        if off[0] > 0.02: notes.append(f"esquerda fora do cabo {off[0]:.2f} em {off[1]:.2f}")
    for hand in ("R", "L") if clip.dual else ("R",):
        inside, jump, fold = (9, 0), (0, 0), (0, 0)
        last = None
        for g, t in zip(gs, ts):
            to, chest = g["Tool_" + hand], g["Chest"]
            inv = np.linalg.inv(chest)
            for d in np.linspace(0, 1.0, 8):
                q = (inv @ to @ np.array([0, 0, -d, 1]))[:3]          # espaço do peito: x lado, y altura, z para trás
                if -0.35 < q[1] < 0.35: inside = min(inside, (max(abs(q[0]) - 0.25, abs(q[2]) - 0.125), t))
                h = (np.linalg.inv(g["Head"]) @ to @ np.array([0, 0, -d, 1]))[:3]
                if 0 < h[1] < 0.5: inside = min(inside, (max(abs(h[0]) - 0.25, abs(h[2]) - 0.25), t))
            d = -to[:3, 2]
            if last is not None: jump = max(jump, (math.degrees(math.acos(max(-1, min(1, d @ last)))), t))
            last = d
            fold = max(fold, (math.degrees(math.acos(max(-1, min(1, -d @ -g["Hand_" + hand][:3, 1])))), t))
        if inside[0] < -0.02: notes.append(f"lâmina {hand} no corpo {inside[0]:.2f} em {inside[1]:.2f}")
        if jump[0] > 62: notes.append(f"lâmina {hand} salta {jump[0]:.0f} graus em {jump[1]:.2f}")
        if fold[0] < 0: notes.append("")
    path = []
    for a, b, *who in clip.windows:
        hand = who[0][0] if who else "R"
        pts = []
        for t in (a, (a + b) / 2, b):
            i = min(range(len(ts)), key=lambda k: abs(ts[k] - t))
            pts.append((gs[i]["Tool_" + hand] @ np.array([0, 0, -1.1, 1]))[:3] - [poses[i]["px"], poses[i]["py"], 0])
        path.append(hand + " " + " > ".join("(%.1f,%.1f,%.1f)" % tuple(p) for p in pts))
    return notes, path


def write(path, clip, command, props=None):
    data = {"constructor": {"invocation_command": command, **({"properties": props} if props else {})}, "animation": clip.tracks()}
    path = Path(path)
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, separators=(",", ":")), encoding="utf-8")
