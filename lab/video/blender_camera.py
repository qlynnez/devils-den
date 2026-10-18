# -*- coding: utf-8 -*-
"""A câmera em primeira pessoa dos vídeos (17/10/2026): alguém andando pelo mundo destruído, sem o personagem aparecer.

Roda DENTRO do Blender, junto do lab/video/blender_mundo.py e do lab/video/blender_cena.py.

    caminhar(sc, cam, mundo_obj, centro, pontos, olhar, f0, f1, ...)

- pontos: a trilha em coordenadas do JOGO, [(x, z), ...] ou [(x, y, z), ...] (y = os pés; sem y, o chão da malha, suavizado:
  a câmera sobe o degrau de um bloco aos poucos, como o jogador);
- olhar: o que a câmera olha ao longo do plano: [(t, yaw, pitch), ...] com t de 0 a 1 (o yaw e o pitch do jogo), ou
  [(t, (x, y, z)), ...] (um ponto do jogo para encarar);
- o passo: o balanço vertical e o lateral na cadência do andar, e o tremor da mão (ruído suave nos três giros).
Tudo vira quadro-chave por quadro (o render em segundo plano não depende de driver nem de modificador).
"""
import math

import bpy
import numpy as np
from mathutils import Euler

import blender_cena as BC
import blender_mundo as BM


def _catmull(pts, n):
    """n pontos ao longo da curva de Catmull-Rom pelos pontos (com a velocidade constante pelo comprimento)."""
    P = np.asarray(pts, float)
    if len(P) == 1:
        return np.repeat(P, n, axis=0)
    P = np.vstack([P[0] * 2 - P[1], P, P[-1] * 2 - P[-2]])
    densa = []
    for i in range(1, len(P) - 2):
        p0, p1, p2, p3 = P[i - 1], P[i], P[i + 1], P[i + 2]
        for t in np.linspace(0, 1, 60, endpoint=False):
            t2, t3 = t * t, t * t * t
            densa.append(0.5 * ((2 * p1) + (-p0 + p2) * t + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t2 + (-p0 + 3 * p1 - 3 * p2 + p3) * t3))
    densa.append(P[-2])
    densa = np.array(densa)
    seg = np.linalg.norm(np.diff(densa, axis=0), axis=1)
    s = np.concatenate([[0], np.cumsum(seg)])
    alvo = np.linspace(0, s[-1], n)
    return np.stack([np.interp(alvo, s, densa[:, k]) for k in range(densa.shape[1])], 1), s[-1]


def _ruido(n, fps, freq, semente):
    """Um ruído suave (a soma de senos com fase sorteada), de -1 a 1, n quadros."""
    rng = np.random.default_rng(semente)
    t = np.arange(n) / fps
    r = np.zeros(n)
    for k in range(4):
        f = freq * (1.7 ** k) * rng.uniform(0.8, 1.2)
        r += math.pow(0.55, k) * np.sin(2 * math.pi * f * t + rng.uniform(0, 2 * math.pi))
    return r / 1.8


def _interp_olhar(olhar, u, centro, posicoes):
    """O yaw e o pitch (graus, do jogo) em cada quadro: pela tabela (t, yaw, pitch) ou encarando um ponto (t, (x, y, z))."""
    yaws, pitches = [], []
    ts = [o[0] for o in olhar]
    for i, t in enumerate(u):
        k = int(np.searchsorted(ts, t, side="right")) - 1
        k = max(0, min(k, len(olhar) - 1))
        k2 = min(k + 1, len(olhar) - 1)
        a = 0.0 if k2 == k else (t - ts[k]) / max(1e-9, ts[k2] - ts[k])
        a = a * a * (3 - 2 * a)                     # suave na chegada e na saída
        def yp(o, p):
            if len(o) == 3:
                return o[1], o[2]
            x, y, z = o[1]
            dx, dy, dz = x - p[0], y - (p[1] + BC.OLHO), z - p[2]
            yaw = math.degrees(math.atan2(-dx, dz))
            pitch = -math.degrees(math.atan2(dy, math.hypot(dx, dz)))
            return yaw, pitch
        y1, p1 = yp(olhar[k], posicoes[i])
        y2, p2 = yp(olhar[k2], posicoes[i])
        dy = (y2 - y1 + 180) % 360 - 180          # o caminho curto entre os dois yaws
        yaws.append(y1 + dy * a)
        pitches.append(p1 + (p2 - p1) * a)
    return np.unwrap(np.radians(yaws)), np.radians(pitches)


def caminhar(sc, cam, mundo_obj, centro, pontos, olhar, f0, f1, cadencia=1.75, balanco=0.045, lateral=0.025, tremor=0.35,
             semente=1, suaviza_chao=6, olho=BC.OLHO, abaixo_de=None):
    n = f1 - f0 + 1
    fps = sc.render.fps
    pontos = [tuple(p) for p in pontos]
    # (x, z), ou (x, y, z) com y = os pés; y None em algum ponto: a trilha inteira anda no chão da malha
    tem_y = len(pontos[0]) == 3 and all(p[1] is not None for p in pontos)
    xz = [(p[0], p[-1]) for p in pontos]
    trilha, comprimento = _catmull(xz, n)
    if tem_y:
        ys, _ = _catmull([(p[1],) for p in pontos], n)
        ys = ys[:, 0]
    else:
        ys = [BC.chao(mundo_obj, x, z, centro, abaixo_de=abaixo_de) for x, z in trilha]
        if any(y is None for y in ys):
            raise ValueError(f"a trilha passa fora da malha do mundo (sem chão em {sum(y is None for y in ys)} quadros)")
        ys = np.array(ys, float)
        # o pé sobe o degrau aos poucos: a média móvel (para os dois lados) do chão
        k = max(1, suaviza_chao)
        ys = np.convolve(np.pad(ys, (k, k), mode="edge"), np.ones(2 * k + 1) / (2 * k + 1), mode="valid")
    posicoes = [(trilha[i, 0], ys[i], trilha[i, 1]) for i in range(n)]
    u = np.linspace(0, 1, n)
    yaw, pitch = _interp_olhar(olhar, u, centro, posicoes)
    # o passo: a cadência em passos por segundo, proporcional à velocidade (parado, sem balanço)
    velocidade = comprimento / max(1e-6, n / fps)
    fase = np.cumsum(np.full(n, 2 * math.pi * cadencia / fps * min(1.0, velocidade / 1.4)))
    sobe = balanco * min(1.0, velocidade / 1.4) * (np.abs(np.sin(fase / 2)) * 2 - 1)
    lado = lateral * min(1.0, velocidade / 1.4) * np.sin(fase / 2)
    tr = math.radians(tremor)
    ry, rp, rr = _ruido(n, fps, 0.6, semente) * tr, _ruido(n, fps, 0.5, semente + 7) * tr, _ruido(n, fps, 0.4, semente + 13) * tr * 0.6
    cam.animation_data_clear()
    for i in range(n):
        x, y, z = posicoes[i]
        bx, by, bz = BM.jogo_para_blender(x, y + olho + sobe[i], z, centro)
        # o lado do passo: perpendicular ao olhar, no plano (a frente do yaw y no Blender é (-sen y, -cos y); o lado, (-cos y, sen y))
        yw = yaw[i] + ry[i]
        bx += -lado[i] * math.cos(yw)
        by += lado[i] * math.sin(yw)
        cam.location = (bx, by, bz)
        cam.rotation_euler = Euler((math.pi / 2 - (pitch[i] + rp[i]), rr[i], math.pi - yw), "XYZ")
        cam.keyframe_insert("location", frame=f0 + i)
        cam.keyframe_insert("rotation_euler", frame=f0 + i)
    return {"quadros": n, "metros": round(float(comprimento), 1), "m_por_s": round(float(velocidade), 2)}


def parada(sc, cam, centro, x, y, z, yaw, pitch, f0, f1, respira=0.012, tremor=0.25, semente=3, olho=BC.OLHO):
    """A câmera parada na mão (a respiração e o tremor), olhando pelo yaw e pelo pitch do jogo."""
    n = f1 - f0 + 1
    fps = sc.render.fps
    t = np.arange(n) / fps
    sobe = respira * np.sin(2 * math.pi * 0.25 * t)
    tr = math.radians(tremor)
    ry, rp = _ruido(n, fps, 0.5, semente) * tr, _ruido(n, fps, 0.45, semente + 5) * tr
    cam.animation_data_clear()
    for i in range(n):
        cam.location = BM.jogo_para_blender(x, y + olho + sobe[i], z, centro)
        cam.rotation_euler = Euler((math.radians(90 - pitch) - rp[i], 0, math.radians(180 - yaw) - ry[i]), "XYZ")
        cam.keyframe_insert("location", frame=f0 + i)
        cam.keyframe_insert("rotation_euler", frame=f0 + i)
    return {"quadros": n}
