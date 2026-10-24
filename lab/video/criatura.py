# -*- coding: utf-8 -*-
"""A CRIATURA DO VÍRUS NOTURNO do Trailer 3 (22/10/2026; o roteiro: docs/video/trailer-03-fora-das-cidades.md, as seções 4 e 5; a lore:
docs/lore/02-o-virus-noturno.md). O jeito do lab/video/soldado.py: o corpo em blocos (a mesma escala de pixel do jogador do jogo), o
material por código, o esqueleto e as ações nomeadas, tudo salvo em trailer-03\\blend\\criatura.blend. Arte nossa.

A PROPOSTA APROVADA: toda preta, fosca e úmida (o albedo ~0,01 a 0,02, a aspereza média, um verniz leve), mais alta que o soldado quando
se ergue (~2,4 m) mas quase sempre rastejando em seis apoios; 5 braços compridos com juntas demais (o 6º cresce nas formas B e C), o
tronco quebrado, a cabeça girada, massas assimétricas. Sem olhos.

Dentro do Blender:

    import criatura as CR
    arm = CR.criar(colecao)                 # o esqueleto com o corpo; os pés na origem, olhando para -Y (como o soldado)
    CR.forma(arm, "b")                      # o volume que muda: "a", "b" ou "c" (as chaves de forma; com quadro=, anima o crescer)
    CR.visao_noturna(arm, True)             # o vazio na visão noturna (a propriedade dd_vn = 1 no corpo: preto absoluto, sem brilho)
    CR.pose(arm, "rastejar")                # uma pose de POSES (ou um dicionário no mesmo formato)
    arm.animation_data.action = bpy.data.actions["criatura_rastejar"]   # as ações nomeadas (ACOES abaixo)
    mao = CR.criar_mao(colecao)             # a mão do close da porta (os planos 24 e 25), com a ação criatura_agarrar_porta

Pela linha de comando:

    python lab/video/criatura.py folha      # gera o .blend e a folha de conferência (EEVEE, 30 %): trailer-03\\conferencia\\criatura_folha.png

OS EIXOS e as POSES seguem o soldado: x para a esquerda da criatura, y para trás, z para cima; (rx, ry, rz) em graus nos eixos do corpo,
na ordem Y, X, Z, em relação ao pai (rx positivo inclina para a frente o osso que sobe; no osso que desce, rx negativo leva a ponta para a
frente). Os 4 braços grandes e as 2 pernas são de IK: a pose diz onde a mão e o pé ficam (os "alvos", em pixels do corpo, no espaço do
esqueleto); os ossos das juntas se dobram sozinhos (o zigue-zague das juntas demais). O tronco, o pescoço, a cabeça, a mandíbula e os
2 braços pequenos da barriga são de FK.
"""
import math
import os
import subprocess
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
VIDEO = r"C:\Users\pedro\.devilsden-build-video\video"
PASTA = os.path.join(VIDEO, "trailer-03")
BLENDER = r"C:\Program Files\Blender Foundation\Blender 5.2\blender.exe"
BLEND = os.path.join(PASTA, "blend", "criatura.blend")

PX = 0.9375 / 16.0            # o pixel do corpo (o mesmo do soldado)
QX = PX / 4.0                 # o pixel da mão do close: 4 vezes mais fino

# ------------------------------------------------------------------------------------------- o esqueleto do corpo
# (nome, pai, cabeça, cauda) em pixels do corpo, de pé e reto; as juntas dos braços em zigue-zague (o y alterna), para o IK dobrar
OSSOS = [
    ("raiz", None, (0, 0, 0), (0, -6, 0)),
    ("quadril", "raiz", (0, 0, 15), (0, 0, 17)),
    ("tronco_a", "quadril", (0, 0, 15), (0, 0, 23)),
    ("tronco_b", "tronco_a", (0, 0, 23), (0, 0, 31)),
    ("pescoco_a", "tronco_b", (0, 0, 31), (0, 0, 34)),
    ("pescoco_b", "pescoco_a", (0, 0, 34), (0, 0, 36)),
    ("cabeca", "pescoco_b", (0, 0, 36), (0, 0, 43)),
    ("mandibula", "cabeca", (0, 1, 37), (0, -3, 36)),
    # as pernas: o joelho da esquerda dobra para trás (o avesso), o da direita para a frente
    ("coxa_e", "quadril", (3, 0, 15), (3, 0.9, 8)), ("canela_e", "coxa_e", (3, 0.9, 8), (3, 0, 1.2)), ("pe_e", "canela_e", (3, 0, 1.2), (3, -3, 0.6)),
    ("coxa_d", "quadril", (-3, 0, 15), (-3, -0.9, 8)), ("canela_d", "coxa_d", (-3, -0.9, 8), (-3, 0, 1.2)), ("pe_d", "canela_d", (-3, 0, 1.2), (-3, -3, 0.6)),
    # (23/10/2026) o braço a meio crescer: um toco grosso que brota do lado direito do peito, com os brotos dos dedos (FK; a pose o mexe)
    ("broto_1", "tronco_b", (-6.6, 0.6, 27.6), (-10.6, 0.6, 27.6)), ("broto_2", "broto_1", (-10.6, 0.6, 27.6), (-13.0, 0.6, 27.6)),
]
# os braços: (nome, pai, ombro, as juntas (x, y, z) até o punho, a espessura, os dedos, o comprimento do dedo)
BRACOS = [
    ("a_e", "tronco_b", (6, 0, 30), [(6.3, -0.9, 24), (6.6, 0.9, 18), (6.6, -0.8, 13), (6.8, 0, 9)], 2.4, 5, 4.5),
    ("a_d", "tronco_b", (-6, 0, 30), [(-6.2, -0.8, 24.5), (-6.4, 0.9, 19), (-6.4, -0.7, 14), (-6.5, 0, 10)], 2.1, 6, 4.0),
    ("b_e", "tronco_a", (4, 3, 22), [(5, 3.9, 16), (5.4, 2.2, 10), (5.8, 3.8, 5), (6, 3, 1.5)], 1.7, 4, 5.0),
    ("b_d", "tronco_a", (-4, 3, 21), [(-5, 3.8, 15), (-5.3, 2.3, 9.5), (-5.6, 3.7, 5), (-5.8, 3, 1.8)], 1.6, 5, 4.5),
    ("c_d", "tronco_a", (-2.5, -2.5, 19), [(-3, -3.2, 16), (-3.2, -2.6, 13.5), (-3.3, -3.0, 11.5)], 1.1, 3, 2.0),
    ("c_e", "tronco_a", (2.5, -2.5, 20), [(3, -3.1, 17.5), (3.2, -2.7, 15.5), (3.3, -3.0, 13.5)], 0.9, 3, 1.6),   # o 6º: só nas formas B e C
]
IK = ["a_e", "a_d", "b_e", "b_d"]
PERNAS = ["e", "d"]


def _ossos_todos():
    """Os ossos do corpo, os dos braços (segmentos 1..n e a mão) e os alvos de IK (sem deformar: as cópias da mão e do pé)."""
    lista = list(OSSOS)
    for nome, pai, ombro, juntas, _esp, _nd, _ld in BRACOS:
        pontos = [ombro] + juntas
        for i in range(len(juntas)):
            lista.append((f"braco_{nome}_{i + 1}", pai if i == 0 else f"braco_{nome}_{i}", pontos[i], pontos[i + 1]))
        p = pontos[-1]
        lista.append((f"mao_{nome}", f"braco_{nome}_{len(juntas)}", p, (p[0], p[1], p[2] - 3)))
    for nome in IK:
        b = next(o for o in lista if o[0] == f"mao_{nome}")
        lista.append((f"alvo_{nome}", "raiz", b[2], b[3]))
    for l in PERNAS:
        b = next(o for o in lista if o[0] == f"pe_{l}")
        lista.append((f"alvo_pe_{l}", "raiz", b[2], b[3]))
    return lista


# ------------------------------------------------------------------------------------------- os blocos do corpo
# (osso, caixa na forma A, caixa na B, caixa na C); None = o bloco não existe naquela forma (encolhido no meio da caixa de outra forma)
def _t(osso, c):
    return (osso, c, c, c)


def _blocos():
    B = [
        # as pernas e os pés (a esquerda mais grossa, com um caroço; a direita fina)
        _t("coxa_e", (1.1, -1.6, 8, 4.9, 2.2, 15.6)), ("coxa_e", (4.6, -1, 10, 5.8, 1.4, 13.5), (4.6, -1.5, 9, 6.6, 1.8, 14), None),
        _t("canela_e", (1.6, -1.2, 1.2, 4.4, 1.8, 8.6)), _t("pe_e", (1.3, -4.2, 0, 4.7, 1.2, 1.6)),
        _t("coxa_d", (-4.4, -2.2, 8, -1.6, 1.2, 15.6)), _t("canela_d", (-4.1, -1.8, 1.2, -1.9, 0.9, 8.6)), _t("pe_d", (-4.6, -3.8, 0, -1.4, 1, 1.4)),
        # a bacia e o tronco de baixo (a espinha que sai das costas; a massa que cresce de um lado ou do outro); (23/10/2026) mais grossos
        _t("quadril", (-5.4, -2.8, 13.0, 5.6, 3.0, 17.4)),
        _t("tronco_a", (-5.2, -3.4, 16.2, 4.8, 3.4, 23.8)), _t("tronco_a", (-1, 3.2, 16.8, 1.1, 4.4, 23.2)),
        ("tronco_a", None, (4.2, -1.8, 17.5, 7, 2.4, 22.8), (4.2, -1, 18, 5.6, 1.8, 21)),
        ("tronco_a", (-5.8, -1.2, 18, -4.4, 1.6, 20.6), None, (-8, -2, 16.6, -4.4, 3, 22.4)),
        # o peito largo e torto, a corcova (muda de lado na forma C), a quebra das costas, as costelas para fora
        _t("tronco_b", (-6.8, -3.9, 23.0, 7.2, 3.7, 31.4)),
        ("tronco_b", (-7.4, -1.2, 27, -3, 4.4, 32.8), (-8.2, -1.6, 26, -2.6, 5, 33.6), None),
        ("tronco_b", None, None, (2.6, -1.2, 27.4, 7.8, 4.6, 33.4)),
        _t("tronco_b", (-1.6, 3, 21.8, 1.6, 5.2, 25.2)),
        ("tronco_b", (-6.9, -3.6, 24, -5.2, -0.4, 26.4), (-7.2, -3.8, 23.6, -5, 0, 27), (-6.9, -3.6, 24, -5.2, -0.4, 26.4)),
        ("tronco_b", None, (5.6, -3.6, 23.4, 7.4, 0.6, 25.8), (5.4, -3.2, 24, 6.8, 0, 25.4)),
        # o pescoço comprido e a cabeça sem olhos (caroços dos dois lados), a mandíbula pendurada
        _t("pescoco_a", (-1.8, -1.6, 30.6, 1.9, 1.9, 34.3)), _t("pescoco_b", (-1.5, -1.4, 33.9, 1.6, 1.6, 36.4)),
        _t("cabeca", (-3, -3, 36.2, 3.1, 3, 43)),
        ("cabeca", (2.6, -1.2, 39.8, 4.6, 2.6, 43.6), (2.6, -1.6, 39, 5.4, 3, 44.4), (2.6, -1, 40.4, 4, 2, 43.2)),
        ("cabeca", (-3.8, -0.4, 37, -2.6, 2.6, 40.2), None, (-4.6, -1, 36.6, -2.6, 3.2, 41)),
        _t("mandibula", (-2.6, -3.6, 34.2, 2.4, 0.8, 36.4)),
    ]
    # os braços: cada segmento um bloco do comprimento da junta à junta, com o nó da junta (um bloco mais grosso) no fim
    for nome, _pai, ombro, juntas, esp, nd, ld in BRACOS:
        so_bc = nome == "c_e"
        pontos = [ombro] + juntas
        for i in range(len(juntas)):
            (x0, y0, z0), (x1, y1, z1) = pontos[i], pontos[i + 1]
            e = esp * (1 - 0.08 * i) / 2
            cx, cy = (x0 + x1) / 2, (y0 + y1) / 2
            seg = (cx - e, cy - e, min(z0, z1) - 0.2, cx + e, cy + e, max(z0, z1) + 0.2)
            no = (x1 - e - 0.35, y1 - e - 0.35, z1 - 0.6, x1 + e + 0.35, y1 + e + 0.35, z1 + 0.6)
            osso = f"braco_{nome}_{i + 1}"
            B.append((osso, None, seg, seg) if so_bc else _t(osso, seg))
            if i < len(juntas) - 1:
                B.append((osso, None, no, no) if so_bc else _t(osso, no))
        # a mão: a palma e os dedos compridos e finos, abertos em leque
        px_, py_, pz_ = pontos[-1]
        palma = (px_ - esp * 0.75, py_ - esp * 0.45, pz_ - 2.2, px_ + esp * 0.75, py_ + esp * 0.45, pz_ + 0.2)
        B.append((f"mao_{nome}", None, palma, palma) if so_bc else _t(f"mao_{nome}", palma))
        for k in range(nd):
            dx = (k - (nd - 1) / 2) * (esp * 1.5 / max(nd - 1, 1))
            dl = ld * (0.8 + 0.4 * ((k * 37) % 5) / 4)
            d = 0.32 if nome[0] in "ab" else 0.22
            dedo = (px_ + dx - d, py_ - d - 0.3, pz_ - 2.2 - dl, px_ + dx + d, py_ + d - 0.3, pz_ - 2.1)
            B.append((f"mao_{nome}", None, dedo, dedo) if so_bc else _t(f"mao_{nome}", dedo))
    return B + _massas()


def _cresce(c, k):
    """A caixa c crescida (ou encolhida) k vezes em volta do meio dela."""
    m = [(c[i] + c[i + 3]) / 2 for i in range(3)]
    return tuple(m[i % 3] + (c[i] - m[i % 3]) * k for i in range(6))


def _massas():
    """(23/10/2026, o acerto do agente principal: o corpo "magro e limpo demais" para um vírus que gera material biológico) os tumores
    grandes, a espinha quebrada saltando das costas, os caroços dos braços e das pernas, os caroços pequenos sorteados (semente fixa) e
    o braço a meio crescer. Na forma A menores; na B e na C maiores ou noutro lugar (o volume que muda)."""
    import random
    M = [
        # o tumor do ombro esquerdo, por cima das costas (o maior), e o caroço em cima dele
        ("tronco_b", (3.6, 1.6, 28.6, 8.0, 6.0, 32.8), (2.8, 1.2, 27.6, 9.0, 7.0, 34.0), (3.2, 1.4, 28.0, 8.6, 6.6, 33.4)),
        ("tronco_b", (5.8, 3.8, 32.2, 7.6, 5.8, 34.0), (6.2, 4.6, 33.4, 8.6, 7.0, 35.6), (5.8, 3.8, 32.6, 7.8, 6.2, 34.6)),
        # a massa do flanco direito, a barriga estufada e o caroço do quadril
        ("tronco_a", (-7.6, -1.4, 17.0, -4.6, 2.8, 21.4), (-8.6, -1.8, 16.4, -4.4, 3.4, 22.4), (-8.0, -1.6, 16.8, -4.6, 3.0, 21.8)),
        ("tronco_a", (-3.0, -5.0, 17.2, 2.2, -3.0, 20.8), (-3.4, -5.6, 16.8, 2.8, -3.0, 21.4), (-3.0, -5.0, 17.2, 2.2, -3.0, 20.8)),
        ("quadril", (3.8, 1.2, 12.6, 6.8, 4.6, 16.2), (3.6, 1.0, 12.0, 7.6, 5.4, 16.8), (3.8, 1.2, 12.6, 6.8, 4.6, 16.2)),
        # a quebra das costas: as vértebras saltadas na junta do tronco, desalinhadas, e os espinhos tortos ao longo da espinha
        _t("tronco_a", (-3.0, 3.0, 21.4, 2.0, 6.0, 24.6)), _t("tronco_a", (1.0, 3.2, 22.6, 3.4, 5.4, 25.0)),
        _t("tronco_a", (-1.8, 3.2, 17.4, -0.2, 4.8, 18.6)), _t("tronco_a", (-0.8, 3.2, 19.2, 0.8, 5.2, 20.4)),
        _t("tronco_b", (-1.4, 3.4, 25.0, 0.4, 5.2, 26.2)), _t("tronco_b", (0.2, 3.4, 26.8, 2.0, 5.8, 28.0)),
        _t("tronco_b", (-0.6, 3.4, 28.8, 1.0, 5.0, 29.8)), _t("tronco_b", (0.8, 3.4, 30.4, 2.4, 4.8, 31.4)),
        # o pescoço e a cabeça: o caroço do pescoço, o crescimento da nuca, o caroço da cara
        ("pescoco_a", (1.6, -1.0, 31.0, 3.8, 1.6, 33.6), (1.6, -1.4, 30.6, 4.4, 2.0, 34.2), (1.6, -1.0, 31.0, 3.8, 1.6, 33.6)),
        ("cabeca", (-2.4, 2.8, 40.4, 0.6, 4.6, 42.8), (-2.8, 2.8, 40.0, 1.0, 5.4, 43.4), (-2.4, 2.8, 40.4, 0.6, 4.6, 42.8)),
        _t("cabeca", (0.4, -4.0, 37.4, 2.8, -2.8, 39.8)),
        # os caroços dos braços e das pernas (do lado de fora de cada segmento)
        _t("braco_a_e_1", (7.2, -1.4, 25.6, 8.8, 0.4, 28.0)), _t("braco_a_e_3", (7.2, -1.6, 11.2, 8.4, 0.0, 13.6)),
        _t("braco_a_d_2", (-8.4, -0.6, 20.0, -6.8, 1.4, 22.6)), _t("braco_b_e_1", (4.0, 4.0, 17.4, 5.8, 5.6, 19.8)),
        _t("braco_b_d_2", (-6.6, 2.4, 11.0, -5.2, 4.2, 13.4)), _t("coxa_d", (-5.2, 0.4, 9.2, -3.4, 2.6, 12.6)),
        _t("canela_e", (4.2, -1.6, 3.0, 5.4, 0.2, 5.4)),
        # o braço a meio crescer (o toco, o caroço dele e os brotos dos dedos; o 3º broto só na B e na C)
        ("broto_1", (-10.4, -0.9, 26.0, -6.4, 2.1, 29.2), (-10.8, -1.3, 25.6, -6.2, 2.5, 29.6), (-10.6, -1.1, 25.8, -6.3, 2.3, 29.4)),
        _t("broto_1", (-9.2, -0.2, 29.0, -7.4, 1.8, 30.2)),
        ("broto_2", (-12.6, -0.5, 26.4, -10.2, 1.7, 28.8), (-13.4, -0.7, 26.0, -10.2, 1.9, 29.2), (-13.0, -0.6, 26.2, -10.2, 1.8, 29.0)),
        ("broto_2", (-13.4, 0.0, 26.6, -12.4, 0.8, 27.3), (-14.6, -0.2, 26.4, -13.2, 0.8, 27.4), (-14.0, -0.1, 26.5, -12.8, 0.8, 27.4)),
        ("broto_2", (-13.2, 0.9, 27.6, -12.4, 1.6, 28.3), (-14.4, 0.9, 27.6, -13.2, 1.9, 28.6), (-13.8, 0.9, 27.6, -12.8, 1.8, 28.4)),
        ("broto_2", None, (-14.0, 0.2, 28.4, -13.2, 1.1, 29.2), (-13.6, 0.2, 28.4, -12.8, 1.0, 29.0)),
    ]
    # os caroços pequenos sorteados na superfície do tronco, da bacia e da cabeça (meio enterrados); na B e na C, 1,35 vezes maiores
    rng = random.Random(23)
    sup = {"tronco_a": (-5.2, -3.4, 16.2, 4.8, 3.4, 23.8), "tronco_b": (-6.8, -3.9, 23.0, 7.2, 3.7, 31.4),
           "quadril": (-5.4, -2.8, 13.0, 5.6, 3.0, 17.4), "cabeca": (-3, -3, 36.2, 3.1, 3, 43)}
    for i in range(26):
        osso = rng.choice(["tronco_a", "tronco_b", "tronco_b", "quadril", "cabeca"])
        x0, y0, z0, x1, y1, z1 = sup[osso]
        s = rng.uniform(0.7, 1.9)
        eixo, lado = rng.choice([0, 1, 1, 0]), rng.choice([0, 1])
        c = [rng.uniform(x0 + s, x1 - s), rng.uniform(y0 + s, y1 - s), rng.uniform(z0 + s, z1 - s)]
        c[eixo] = (x0, y0)[eixo] if lado == 0 else (x1, y1)[eixo]
        caixa = (c[0] - s / 2, c[1] - s / 2, c[2] - s / 2 * rng.uniform(0.8, 1.4), c[0] + s / 2, c[1] + s / 2, c[2] + s / 2 * rng.uniform(0.8, 1.4))
        M.append((osso, caixa if i % 4 else None, _cresce(caixa, 1.35), _cresce(caixa, 1.2 if i % 3 else 1.45)))
    return M


# ------------------------------------------------------------------------------------------- a geometria e o material
def _bpy():
    import bpy
    return bpy


def _caixa(c, u):
    """Os 24 vértices (4 por face), as 6 faces viradas para fora e a UV de cada canto (1 texel por pixel do modelo)."""
    x0, y0, z0, x1, y1, z1 = c
    cantos = {
        "frente": [(x0, y0, z1), (x1, y0, z1), (x1, y0, z0), (x0, y0, z0)],
        "tras": [(x1, y1, z1), (x0, y1, z1), (x0, y1, z0), (x1, y1, z0)],
        "esq": [(x1, y0, z1), (x1, y1, z1), (x1, y1, z0), (x1, y0, z0)],
        "dir": [(x0, y1, z1), (x0, y0, z1), (x0, y0, z0), (x0, y1, z0)],
        "cima": [(x0, y1, z1), (x1, y1, z1), (x1, y0, z1), (x0, y0, z1)],
        "baixo": [(x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0)],
    }
    verts, faces, uvs = [], [], []
    for nome, (tl, tr, br, bl) in cantos.items():
        i = len(verts)
        vs = [tl, bl, br, tr]
        verts += [tuple(v * u for v in p) for p in vs]
        for p in vs:
            if nome in ("esq", "dir"):
                uvs.append((p[1] / 32.0, p[2] / 32.0))
            elif nome in ("frente", "tras"):
                uvs.append((p[0] / 32.0, p[2] / 32.0))
            else:
                uvs.append((p[0] / 32.0, p[1] / 32.0))
        faces.append((i, i + 1, i + 2, i + 3))
    return verts, faces, uvs


def _transf(T, p):
    """O ponto p (no espaço local do bloco) levado ao espaço do esqueleto: T = (origem, R) com R em linhas (3 x 3)."""
    o, R = T
    return tuple(o[k] + R[k][0] * p[0] + R[k][1] * p[1] + R[k][2] * p[2] for k in range(3))


def _malha(nome, blocos, u, material):
    """A malha com os blocos [(osso, A, B, C)] ou [(osso, A, B, C, T)]: a forma A na base e as chaves de forma forma_b e forma_c; um
    grupo de vértices por osso. T (23/10/2026, os dedos em leque da mão) gira e leva o bloco: as caixas são dadas no espaço local."""
    bpy = _bpy()
    va, vb, vc, faces, uvs, grupos = [], [], [], [], [], {}
    for bloco in blocos:
        osso, formas, T = bloco[0], list(bloco[1:4]), (bloco[4] if len(bloco) > 4 else None)
        ref = next(f for f in formas if f is not None)
        meio = ((ref[0] + ref[3]) / 2, (ref[1] + ref[4]) / 2, (ref[2] + ref[5]) / 2)
        vs = []
        for f in formas:
            c = f if f is not None else (meio[0], meio[1], meio[2], meio[0], meio[1], meio[2])
            vv, ff, uu = _caixa(c, 1.0)
            if T is not None:
                vv = [_transf(T, p) for p in vv]
            vs.append(([tuple(x * u for x in p) for p in vv], ff, uu))
        base = len(va)
        va += vs[0][0]
        vb += vs[1][0]
        vc += vs[2][0]
        faces += [tuple(base + k for k in f) for f in _caixa(ref, u)[1]]
        uvs += _caixa(ref, u)[2]
        grupos.setdefault(osso, []).extend(range(base, base + 24))
    me = bpy.data.meshes.new(nome)
    me.from_pydata(va, [], faces)
    camada = me.uv_layers.new(name="UVMap")
    for poly in me.polygons:
        for li in poly.loop_indices:
            camada.data[li].uv = uvs[me.loops[li].vertex_index]
    me.materials.append(material)
    me.update()
    ob = bpy.data.objects.new(nome, me)
    for osso, idx in grupos.items():
        ob.vertex_groups.new(name=osso).add(idx, 1.0, "REPLACE")
    if va != vb or va != vc:
        ob.shape_key_add(name="Basis", from_mix=False)
        for nk, vk in (("forma_b", vb), ("forma_c", vc)):
            kb = ob.shape_key_add(name=nk, from_mix=False)
            kb.data.foreach_set("co", [c for v in vk for c in v])
    ob["dd_vn"] = 0.0
    return ob


def _mancha(semente=7, n=32):
    """O mapa de 32 x 32 das manchas úmidas (0 = o fosco mais claro, 1 = o molhado mais escuro e brilhante), por código."""
    import numpy as np
    rng = np.random.default_rng(semente)
    m = np.zeros((n, n), np.float32)
    for _ in range(26):
        cx, cy, r = rng.integers(0, n), rng.integers(0, n), rng.uniform(1.5, 5)
        yy, xx = np.mgrid[0:n, 0:n]
        dx = np.minimum(abs(xx - cx), n - abs(xx - cx))
        dy = np.minimum(abs(yy - cy), n - abs(yy - cy))
        m += np.clip(1 - np.hypot(dx, dy) / r, 0, 1) * rng.uniform(0.4, 1)
    m = m / m.max() * 0.8 + rng.uniform(0, 0.2, (n, n))
    return np.clip(m, 0, 1).astype(np.float32)


def material():
    """A pele: preto quase absoluto (o albedo de 0,007 a 0,02, linear), a aspereza de 0,66 (fosco) a 0,44 (molhado), o especular 0,22 e o verniz 0,12; e o
    vazio da visão noturna, pela propriedade dd_vn do objeto (0 = a pele; 1 = preto absoluto, sem reflexo nenhum)."""
    import numpy as np
    bpy = _bpy()
    m = bpy.data.materials.get("DD_criatura_pele")
    if m:
        return m
    mm = _mancha()
    im = bpy.data.images.new("DD_criatura_mancha", 32, 32, alpha=True)
    im.colorspace_settings.name = "Non-Color"             # ⛑ o espaço de cor antes dos pixels (o aprendizado do soldado)
    rgba = np.concatenate([np.repeat(mm[..., None], 3, -1), np.ones((32, 32, 1), np.float32)], -1)
    im.pixels.foreach_set(rgba.reshape(-1))
    im.pack()
    m = bpy.data.materials.new("DD_criatura_pele")
    m.use_nodes = True
    nt = m.node_tree
    nt.nodes.clear()

    def no(tipo, x, y):
        n = nt.nodes.new(tipo)
        n.location = (x, y)
        return n

    out = no("ShaderNodeOutputMaterial", 900, 0)
    mix = no("ShaderNodeMixShader", 700, 0)
    bsdf = no("ShaderNodeBsdfPrincipled", 400, 100)
    vazio = no("ShaderNodeEmission", 400, -300)
    vazio.inputs["Color"].default_value = (0, 0, 0, 1)
    vazio.inputs["Strength"].default_value = 0.0
    vn = no("ShaderNodeAttribute", 400, 300)
    vn.attribute_type = "OBJECT"
    vn.attribute_name = "dd_vn"
    tex = no("ShaderNodeTexImage", -400, 0)
    tex.image = im
    tex.interpolation = "Closest"
    cor = no("ShaderNodeValToRGB", -100, 200)
    cor.color_ramp.elements[0].color = (0.020, 0.018, 0.017, 1)
    cor.color_ramp.elements[1].color = (0.007, 0.0065, 0.006, 1)
    asp = no("ShaderNodeMapRange", -100, -100)
    asp.inputs["To Min"].default_value = 0.66
    asp.inputs["To Max"].default_value = 0.44
    bump = no("ShaderNodeBump", 100, -300)
    bump.inputs["Strength"].default_value = 0.25
    bump.inputs["Distance"].default_value = 0.006
    nt.links.new(tex.outputs["Color"], cor.inputs["Fac"])
    nt.links.new(tex.outputs["Color"], asp.inputs["Value"])
    nt.links.new(tex.outputs["Color"], bump.inputs["Height"])
    nt.links.new(cor.outputs["Color"], bsdf.inputs["Base Color"])
    nt.links.new(asp.outputs["Result"], bsdf.inputs["Roughness"])
    nt.links.new(bump.outputs["Normal"], bsdf.inputs["Normal"])
    bsdf.inputs["Coat Weight"].default_value = 0.12
    bsdf.inputs["Specular IOR Level"].default_value = 0.22   # ⛑ 22/10/2026: com 0,5 e o verniz 0,3 ela saía cinza no estúdio
    bsdf.inputs["Coat Roughness"].default_value = 0.2
    nt.links.new(vn.outputs["Fac"], mix.inputs["Fac"])
    nt.links.new(bsdf.outputs[0], mix.inputs[1])
    nt.links.new(vazio.outputs[0], mix.inputs[2])
    nt.links.new(mix.outputs[0], out.inputs["Surface"])
    return m


def _esqueleto(nome, ossos, u, col):
    bpy = _bpy()
    dados = bpy.data.armatures.new(nome)
    dados.display_type = "STICK"
    arm = bpy.data.objects.new(nome, dados)
    col.objects.link(arm)
    vl = bpy.context.view_layer
    for o in list(vl.objects):
        if o is not None:
            o.select_set(False)
    vl.objects.active = arm
    arm.select_set(True)
    bpy.ops.object.mode_set(mode="EDIT")
    eb = {}
    for n, pai, cab, cau in ossos:
        b = dados.edit_bones.new(n)
        b.head = tuple(v * u for v in cab)
        b.tail = tuple(v * u for v in cau)
        b.roll = 0.0
        if pai:
            b.parent = eb[pai]
            b.use_connect = False
        b.use_deform = not (n == "raiz" or n.startswith("alvo"))
        eb[n] = b
    bpy.ops.object.mode_set(mode="OBJECT")
    for pb in arm.pose.bones:
        pb.rotation_mode = "QUATERNION"
    return arm


def criar(colecao=None, nome="DD_criatura"):
    """A criatura: o esqueleto (o objeto devolvido; os pés na origem, olhando para -Y), o corpo (filho dele, com as chaves de forma) e o
    IK dos 4 braços grandes e das 2 pernas (as mãos e os pés copiam a rotação dos alvos)."""
    bpy = _bpy()
    col = colecao or bpy.context.scene.collection
    arm = _esqueleto(nome, _ossos_todos(), PX, col)
    corpo = _malha(nome + "_corpo", _blocos(), PX, material())
    col.objects.link(corpo)
    corpo.parent = arm
    mod = corpo.modifiers.new("Esqueleto", "ARMATURE")
    mod.object = arm
    arm["dd_corpo"] = corpo.name
    cadeias = [(f"braco_{n}_4", f"alvo_{n}", f"mao_{n}", 4) for n in IK] + [(f"canela_{l}", f"alvo_pe_{l}", f"pe_{l}", 2) for l in PERNAS]
    for osso, alvo, ponta, n in cadeias:
        c = arm.pose.bones[osso].constraints.new("IK")
        c.target, c.subtarget, c.chain_count = arm, alvo, n
        r = arm.pose.bones[ponta].constraints.new("COPY_ROTATION")
        r.target, r.subtarget = arm, alvo
    pose(arm, "de_pe")
    return arm


def forma(arm, f, quadro=None):
    """O volume que muda: "a" (5 braços), "b" (o 6º braço, a massa na esquerda) ou "c" (a corcova trocada de lado, a massa na direita)."""
    bpy = _bpy()
    ob = bpy.data.objects[arm["dd_corpo"]]
    for k in ("forma_b", "forma_c"):
        kb = ob.data.shape_keys.key_blocks[k]
        kb.value = 1.0 if k == "forma_" + f else 0.0
        if quadro is not None:
            kb.keyframe_insert("value", frame=quadro)


def visao_noturna(ob, ligada=True, quadro=None):
    """Na visão noturna a criatura é um vazio (o infravermelho não volta): dd_vn = 1 no corpo (ou na mão)."""
    bpy = _bpy()
    alvo = bpy.data.objects[ob["dd_corpo"]] if "dd_corpo" in ob else ob
    alvo["dd_vn"] = 1.0 if ligada else 0.0
    if quadro is not None:
        alvo.keyframe_insert('["dd_vn"]', frame=quadro)


# ======================================================================================== as poses e as ações do corpo
def _q(arm, osso, graus):
    """A rotação (rx, ry, rz) em graus nos eixos do corpo, na ordem Y, X, Z, levada para o espaço do osso (o jeito do soldado)."""
    from mathutils import Euler
    R = Euler([math.radians(g) for g in graus], "YXZ").to_matrix()
    M = arm.data.bones[osso].matrix_local.to_3x3()
    return (M.inverted() @ R @ M).to_quaternion()


def pose(arm, p, quadro=None):
    """Põe a pose (o nome em POSES ou o dicionário: os ossos de FK, "quadril_loc" em pixels, "alvos" {a_e, a_d, b_e, b_d, pe_e, pe_d:
    (x, y, z) em pixels no espaço do esqueleto} e "alvos_rot") e, com o quadro, grava a chave de todos os ossos."""
    from mathutils import Vector
    if isinstance(p, str):
        p = POSES[p]
    alvos, rots = p.get("alvos", {}), p.get("alvos_rot", {})
    for pb in arm.pose.bones:
        n = pb.name
        if n == "raiz":
            continue
        b = arm.data.bones[n]
        Mi = b.matrix_local.to_3x3().inverted()
        if n.startswith("alvo_"):
            k = n[5:]
            pb.location = Mi @ (Vector(alvos[k]) * PX - b.head_local) if k in alvos else Vector((0, 0, 0))
            pb.rotation_quaternion = _q(arm, n, rots.get(k, (0, 0, 0)))
        else:
            pb.rotation_quaternion = _q(arm, n, p.get(n, (0, 0, 0)))
            if n == "quadril":
                pb.location = Mi @ (Vector(p.get("quadril_loc", (0, 0, 0))) * PX)
        if quadro is not None:
            pb.keyframe_insert("rotation_quaternion", frame=quadro, group=n)
            if n == "quadril" or n.startswith("alvo_"):
                pb.keyframe_insert("location", frame=quadro, group=n)
    return arm


def _s(u, k=1.0, f=0.0):
    return math.sin(2 * math.pi * (k * u + f))


# o passo em seis apoios: a fase de cada apoio (a ordem errada, sem simetria), a casa (x, y) de cada um e o meio passo S
FASE = {"a_e": 0.0, "b_d": 0.17, "pe_d": 0.34, "a_d": 0.5, "b_e": 0.67, "pe_e": 0.84}
CASA = {"a_e": (10, -24), "a_d": (-10, -23), "b_e": (15, -9), "b_d": (-15, -10), "pe_e": (6, 6), "pe_d": (-6, 5)}
S = 4.0          # o passo inteiro é 2S = 8 px (0,47 m) por volta: a cena move a raiz 2S*PX por volta, para o apoio não escorregar
VOLTA = 20       # os quadros de uma volta do rastejar


def _apoios(u, chao=0.0):
    al, rot = {}, {}
    for k, fase in FASE.items():
        w = (u + fase) % 1.0
        hx, hy = CASA[k]
        z0 = chao + (1.2 if k.startswith("pe") else 0.7)
        if w < 0.65:
            y, z, ang = hy - S + 2 * S * (w / 0.65), z0, 0.0
        else:
            v = (w - 0.65) / 0.35
            y, z, ang = hy + S - 2 * S * (1 - math.cos(math.pi * v)) / 2, z0 + 3.5 * math.sin(math.pi * v), math.sin(math.pi * v)
        al[k] = (hx, y, z)
        rot[k] = (25 * ang, 0, 0) if k.startswith("pe") else (-85 + 45 * ang, 0, 0)
    return al, rot


def p_rastejar(u=0.0):
    """O rastejar em seis apoios (u = a fase da volta, de 0 a 1): a bacia baixa, o tronco deitado e quebrado de lado, o pescoço erguido,
    a cabeça deitada de lado, os braços da barriga se debatendo."""
    al, rot = _apoios(u)
    return {
        "quadril_loc": (0.6 * _s(u), 0, -6 + 0.6 * _s(u, 2)), "quadril": (8, 0, 6 * _s(u)),
        "tronco_a": (72 + 3 * _s(u, 1, 0.25), 0, 4 * _s(u)), "tronco_b": (38, 28, 24 + 5 * _s(u)),
        "pescoco_a": (-55, -8, 0), "pescoco_b": (-28, 6, 12 + 6 * _s(u, 2)), "cabeca": (10, 100, 25 + 4 * _s(u, 3)),
        "mandibula": (22 + 6 * _s(u, 3), 0, 0),
        "braco_b_e_1": (0, -110, 0), "braco_b_d_1": (0, 110, 0),
        "braco_c_d_1": (-50 + 15 * _s(u, 2), 30, 0), "braco_c_d_2": (-30, 0, 20 * _s(u, 3)), "braco_c_d_3": (-40 + 20 * _s(u, 4), 0, 0),
        "braco_c_e_1": (-45 + 15 * _s(u, 2, 0.3), -25, 0), "braco_c_e_2": (-35, 0, -15 * _s(u, 3)), "braco_c_e_3": (-50, 0, 0),
        "broto_1": (0, -30 + 10 * _s(u, 3), 15), "broto_2": (0, -25, 12 * _s(u, 2, 0.4)),
        "alvos": al, "alvos_rot": rot,
    }


def p_teto(u=0.0):
    """O andar no teto: o mesmo passo, o objeto virado de cabeça para baixo na cena (180 graus em Y, a raiz encostada no teto); o corpo
    pendurado (mais longe do teto), o pescoço caído e a cabeça virada para quem está embaixo."""
    p = p_rastejar(u)
    p.update({"quadril_loc": (0, 0, -3 + 0.8 * _s(u, 2)), "tronco_a": (68, 0, 6 * _s(u)), "pescoco_a": (-85, 0, 0),
              "pescoco_b": (-20, 0, 30), "cabeca": (0, 160, 10 + 6 * _s(u, 2)), "mandibula": (35, 0, 0)})
    return p


def p_de_pe():
    """Erguida (a escala: ~2,4 m): o tronco dobrado de lado, a cabeça de cabeça para baixo, os braços compridos pendurados e dobrados."""
    return {"quadril": (-4, 0, 0), "tronco_a": (12, -10, 0), "tronco_b": (30, 38, 30), "pescoco_a": (-15, -30, 0),
            "pescoco_b": (10, -25, 20), "cabeca": (0, 150, 10), "mandibula": (35, 0, 0),
            "braco_b_e_1": (0, -100, 0), "braco_b_d_1": (0, 100, 0), "braco_c_d_1": (-30, 20, 0), "braco_c_e_1": (-60, -30, 0),
            "broto_1": (0, -40, 25), "broto_2": (0, -30, 20),
            "alvos": {"a_e": (11, -7, 12), "a_d": (-9, -5, 9), "b_e": (15, -2, 17), "b_d": (-16, 0, 14),
                      "pe_e": (4, -1, 1.2), "pe_d": (-4, -0.5, 1.2)},
            "alvos_rot": {"a_e": (-20, 0, 30), "a_d": (10, 0, -20)}}


def _mistura(p, **mud):
    q = dict(p)
    q.update(mud)
    return q


def _acao_cabeca():
    """O tranco da cabeça (o plano 13: os dois golpes do ataque duplo): parada, gira de uma vez, passa do ponto, volta; duas vezes."""
    c = p_rastejar(0.0)
    chaves = []
    for f, cab in ((1, (10, 100, 25)), (8, (10, 100, 27)), (10, (12, 104, 108)), (11, (10, 100, 118)), (13, (10, 100, 105)),
                   (19, (11, 101, 107)), (21, (-15, 165, 160)), (22, (-20, 172, 170)), (24, (-15, 165, 158)), (32, (-14, 166, 160))):
        chaves.append((f, _mistura(c, cabeca=cab, mandibula=(40 if f in (11, 22) else 20, 0, 0))))
    return chaves


def _acao_terra():
    """O sair da terra (o plano 17): as mãos rompem o chão primeiro, uma de cada vez, e o corpo se puxa para fora."""
    fim = p_rastejar(0.0)
    al0 = {k: (v[0] * 0.6, v[1] * 0.6, -10) for k, v in fim["alvos"].items()}
    base = _mistura(fim, quadril_loc=(0, 0, -28), alvos=al0)
    chaves = [(1, base)]
    a1 = dict(al0, a_e=(9, -20, 3))
    chaves.append((10, _mistura(base, quadril_loc=(0, 0, -27), alvos=a1)))
    a2 = dict(a1, a_e=fim["alvos"]["a_e"], a_d=(-9, -19, 3))
    chaves.append((16, _mistura(base, quadril_loc=(0, 0, -24), alvos=a2)))
    a3 = dict(a2, a_d=fim["alvos"]["a_d"], b_e=(13, -8, 3), b_d=(-13, -9, 2))
    chaves.append((22, _mistura(base, quadril_loc=(0, 0, -20), alvos=a3)))
    a4 = dict(a3, b_e=fim["alvos"]["b_e"], b_d=fim["alvos"]["b_d"])
    chaves.append((30, _mistura(fim, quadril_loc=(0, 0, -16), alvos=a4, pescoco_a=(-20, 0, 0), cabeca=(40, 60, 0))))
    a5 = dict(a4, pe_e=(6, 6, -2), pe_d=(-6, 5, -3))
    chaves.append((42, _mistura(fim, quadril_loc=(0, 0, -9), alvos=a5, cabeca=(20, 90, 40))))
    chaves.append((48, _mistura(fim, quadril_loc=(0, 0, -7))))
    chaves.append((60, fim))
    return chaves


def _acao_bote():
    """O bote (o plano 36, o único quadro de frente): junta o corpo, a cabeça endireita para a câmera (em -Y) e salta, os braços
    abertos para a frente, a boca escancarada."""
    # (23/10/2026, o acerto: "simétrico demais, parece uma mesa") cada braço num ângulo, a cabeça girada, o tronco torto e torcido
    c = p_rastejar(0.0)
    junta = _mistura(c, quadril_loc=(1, 3, -9), quadril=(8, -6, 10), tronco_a=(80, 6, -8), tronco_b=(34, 22, 14), pescoco_a=(-66, 10, 0),
                     pescoco_b=(-14, -12, 8), cabeca=(6, 55, 20), mandibula=(10, 0, 0),
                     alvos=dict(c["alvos"], a_e=(9, -15, 0.7), a_d=(-7, -12, 0.7), b_e=(13, -5, 0.7), b_d=(-12, -7, 0.7)))
    salto = _mistura(junta, quadril_loc=(2, -22, 6), quadril=(4, -4, 12), tronco_a=(58, 8, -14), tronco_b=(16, 20, 18),
                     pescoco_a=(-40, 14, 0), pescoco_b=(-24, -10, 10), cabeca=(-8, 70, 28), mandibula=(62, 0, 0), broto_1=(0, 10, 50),
                     alvos={"a_e": (15, -50, 27), "a_d": (-9, -42, 11), "b_e": (22, -26, 6), "b_d": (-15, -36, 22),
                            "pe_e": (5, 8, 2), "pe_d": (-6, 6, 1.4)},
                     alvos_rot={"a_e": (-165, 10, 40), "a_d": (-115, 0, -55), "b_d": (-140, 0, -20)})
    voo = _mistura(salto, quadril_loc=(3, -40, 9),
                   alvos={"a_e": (18, -66, 25), "a_d": (-11, -58, 9), "b_e": (24, -42, 4), "b_d": (-17, -52, 20),
                          "pe_e": (5, -12, 8), "pe_d": (-6, -14, 6)})
    pouso = _mistura(voo, quadril_loc=(3, -52, 4), mandibula=(45, 0, 0), cabeca=(-10, 60, 20),
                     alvos={"a_e": (14, -74, 3), "a_d": (-13, -68, 2), "b_e": (20, -56, 2), "b_d": (-15, -62, 3),
                            "pe_e": (5, -36, 2), "pe_d": (-6, -34, 2)})
    return [(1, c), (7, junta), (12, salto), (16, voo), (24, pouso)]


def _acao_recuo():
    """Recuar da luz: o feixe a pega, ela se encolhe para trás, cobre a cabeça com os braços, torce a cabeça para longe e treme."""
    c = p_rastejar(0.0)
    enc = _mistura(c, quadril_loc=(0, 8, -8), tronco_a=(85, 0, 0), tronco_b=(60, 40, 50), pescoco_a=(-10, 0, 0), pescoco_b=(30, 0, 40),
                   cabeca=(20, 140, 90), mandibula=(0, 0, 0),
                   alvos={"a_e": (6, -18, 8), "a_d": (-6, -17, 9), "b_e": (10, 2, 18), "b_d": (-10, 3, 17), "pe_e": (5, 9, 1.2),
                          "pe_d": (-5, 9, 1.2)}, alvos_rot={"a_e": (-120, 0, 60), "a_d": (-120, 0, -60)})
    chaves = [(1, c), (6, enc)]
    for i, f in enumerate(range(8, 37, 2)):
        t = 1 if i % 2 else -1
        y = 8 + 6 * (f - 8) / 28
        chaves.append((f, _mistura(enc, quadril_loc=(0.4 * t, y, -8), tronco_b=(60 + 3 * t, 40, 50 - 4 * t),
                                   cabeca=(20 + 4 * t, 140, 90 + 6 * t))))
    return chaves


POSES = {"de_pe": p_de_pe(), "rastejar": p_rastejar(0.0), "rastejar_meio": p_rastejar(0.5), "teto": p_teto(0.0)}
ACOES = {
    "criatura_rastejar": lambda: [(1 + i, p_rastejar(i / VOLTA)) for i in range(0, VOLTA + 1, 2)],
    "criatura_andar_no_teto": lambda: [(1 + i, p_teto(i / VOLTA)) for i in range(0, VOLTA + 1, 2)],
    "criatura_girar_cabeca": _acao_cabeca,
    "criatura_sair_da_terra": _acao_terra,
    "criatura_bote": _acao_bote,
    "criatura_recuar_da_luz": _acao_recuo,
}


def usar_acao(ob, nome):
    """Liga a ação nomeada ao esqueleto (com o slot dela: o Blender 5 guarda a animação por slot)."""
    bpy = _bpy()
    ob.animation_data_create()
    act = bpy.data.actions[nome]
    ob.animation_data.action = act
    if getattr(act, "slots", None) and len(act.slots) and ob.animation_data.action_slot is None:
        ob.animation_data.action_slot = act.slots[0]
    return act


def acoes(arm):
    bpy = _bpy()
    arm.animation_data_create()
    for nome, gerar in ACOES.items():
        act = bpy.data.actions.get(nome) or bpy.data.actions.new(nome)
        act.use_fake_user = True
        arm.animation_data.action = act
        for f, p in gerar():
            pose(arm, p, f)
    arm.animation_data.action = None
    pose(arm, "de_pe")
    return list(ACOES)


# ======================================================================================== a mão do close da porta (os planos 24 e 25)
# (refeita em 23/10/2026: a 1ª lia como "uma escada de barras empilhadas") Em pixels finos (QX = 1/4 do pixel do corpo, ~1,5 cm). O punho
# na origem; a palma se apoia na face de FORA da porta (y -2, o lado do escuro), as costas da mão para +Y; o antebraço vai para -X e se
# afasta da porta (o escuro). 7 dedos em LEQUE (cada um num ângulo, de tamanhos e grossuras diferentes, com 4 a 5 falanges e a unha)
# passam da borda vertical da porta (x 15,9) e se dobram em volta dela para a face de DENTRO (-Y, a da câmera): a dobra é sempre em
# volta do eixo vertical (Z), o da borda; cada dedo dobra 90 graus no canto de fora e 90 no de dentro e deita na face de dentro, ainda
# no ângulo do leque. Os nós das juntas saltam para as costas do dedo (+Y): depois da dobra, ficam virados para a câmera. A unha é a
# última falange, fina e com a ponta virada para a madeira.
PORTA = {"borda_x": 15.9, "fora_y": -2.0, "dentro_y": -4.9}
ESP_PORTA = PORTA["fora_y"] - PORTA["dentro_y"]          # 2,9 QX = 4,25 cm
# (z da base, x da base, o ângulo no plano XZ em graus (+ = para cima), a grossura, as falanges deitadas na face de dentro, a unha)
# ⛑ 23/10/2026: com as bases afastadas (3,5 QX) e os dedos deitados retos na face, a 2ª mão ainda lia como barras; as bases agora se
# encostam (os nós lado a lado, como numa mão) e cada dedo faz um ARCO na face de dentro (o _agarra)
DEDOS = [
    (-7.4, 11.0, -14, 1.9, [4.6, 3.6], 2.2),
    (-4.9, 11.8, -8, 2.3, [5.8, 4.6, 3.2], 2.8),
    (-2.3, 12.4, -3, 2.6, [6.6, 5.2, 3.8], 3.0),
    (0.4, 12.7, 2, 2.7, [7.2, 5.8, 4.2], 3.4),
    (3.1, 12.4, 7, 2.5, [6.2, 5.0, 3.4], 3.0),
    (5.7, 11.8, 13, 2.2, [5.2, 4.0], 2.6),
    (8.4, 10.6, 22, 1.6, [3.6, 2.6], 2.0),
]
# a ordem em que os dedos chegam à borda (fora de ordem); o quanto a falange de dentro se levanta da madeira (o arco), em graus
ORDEM = [3, 2, 4, 5, 1, 6, 0]
ARCO = [18, 26, 31, 28, 24, 20, 14]


def _dedo(i):
    """Os comprimentos das falanges do dedo i (a 1ª até o canto de fora, a 2ª atravessa a espessura, as de dentro e a unha), a direção
    (cos, sen) e a base."""
    z0, x0, ang, t, dentro, unha = DEDOS[i]
    a = math.radians(ang)
    L1 = (PORTA["borda_x"] + t / 2 - x0) / math.cos(a)
    L2 = (ESP_PORTA + t) / math.cos(a)
    return [L1, L2] + list(dentro) + [unha], (math.cos(a), math.sin(a)), (x0, PORTA["fora_y"] + t / 2, z0), t


def _T(base, cs):
    """O bloco no espaço do dedo (x' ao longo dele, y' = Y, z' de lado) levado ao espaço da mão."""
    c, s = cs
    return (base, ((c, 0.0, -s), (0.0, 1.0, 0.0), (s, 0.0, c)))


def _ossos_mao():
    lista = [("raiz", None, (0, 0, 0), (0, -6, 0)), ("palma", "raiz", (-2, 0, 0), (12, 0, 0)),
             ("antebraco", "raiz", (-2, 0, 0), (-44, 0, 0))]
    for i in range(len(DEDOS)):
        ls, (c, s), b, _t2 = _dedo(i)
        acc = 0.0
        for j, l in enumerate(ls):
            p0 = (b[0] + c * acc, b[1], b[2] + s * acc)
            p1 = (b[0] + c * (acc + l), b[1], b[2] + s * (acc + l))
            lista.append((f"dedo_{i + 1}_{j + 1}", "palma" if j == 0 else f"dedo_{i + 1}_{j}", p0, p1))
            acc += l
    return lista


def _blocos_mao():
    import random
    rng = random.Random(7)
    B = [
        # o antebraço (mais grosso longe do punho, com os caroços e o tendão), por cima do nível das costas da mão
        _t("antebraco", (-20, -1.4, -4.4, -1.5, 3.8, 4.0)), _t("antebraco", (-44, -1.8, -5.2, -19, 4.6, 4.6)),
        _t("antebraco", (-31, 4.2, -2.6, -21, 5.8, 2.8)), _t("antebraco", (-15, 3.4, 0.6, -8, 4.8, 4.2)),
        _t("antebraco", (-40, -1.0, -6.6, -27, 3.0, -4.8)), _t("antebraco", (-12, -1.2, -5.6, -4, 2.4, -3.8)),
        # a palma em três massas (a de baixo mais larga, onde o leque abre), as costas da mão levantadas e os caroços
        _t("palma", (-3.0, -2.0, -9.0, 8.5, 1.5, 8.6)), _t("palma", (5.5, -2.0, -9.4, 12.6, 1.2, 10.2)),
        _t("palma", (1.0, 1.2, -6.5, 7.5, 2.4, 5.0)), _t("palma", (2.5, 1.8, 2.0, 4.6, 3.2, 4.4)),
        _t("palma", (-1.0, 1.4, -5.2, 1.4, 2.8, -2.8)), _t("palma", (6.6, 1.6, -8.4, 8.2, 2.8, -6.6)),
        _t("palma", (-4.0, -1.4, -5.0, 0.5, 3.2, 4.4)),
    ]
    for i in range(len(DEDOS)):
        ls, cs, b, t = _dedo(i)
        # o tendão das costas da mão, do punho até a base do dedo, e o nó grande da base
        dx, dz = b[0] - 1.5, b[2] * 0.65
        lt = math.hypot(dx, dz)
        B.append(("palma", (0, 1.25, -0.35, lt, 2.25, 0.35), (0, 1.25, -0.35, lt, 2.25, 0.35), (0, 1.25, -0.35, lt, 2.25, 0.35),
                  _T((0.5, 0.0, b[2] * 0.35), (dx / lt, dz / lt))))
        nb = (-1.6, -t / 2 + 0.2, -t / 2 - 0.5, 0.9, t / 2 + 1.2, t / 2 + 0.5)
        B.append(("palma", nb, nb, nb, _T(b, cs)))
        acc = 0.0
        for j, l in enumerate(ls):
            osso = f"dedo_{i + 1}_{j + 1}"
            ultima = j == len(ls) - 1
            if ultima:
                # a unha: fina, e a ponta virada para o lado da palma (depois da dobra, para dentro da madeira)
                u1 = (acc - 0.2, -0.32 * t, -0.3 * t, acc + l, 0.28 * t, 0.3 * t)
                u2 = (acc + l - 0.2, -0.38 * t, -0.16 * t, acc + l + 0.9, -0.04 * t, 0.16 * t)
                B += [(osso, u1, u1, u1, _T(b, cs)), (osso, u2, u2, u2, _T(b, cs))]
            else:
                e = t * (1 - 0.09 * j) / 2
                f = (acc - 0.3, -e, -e * 0.9, acc + l + 0.15, e, e * 0.9)
                B.append((osso, f, f, f, _T(b, cs)))
                if j < len(ls) - 2:
                    # o nó da junta: mais grosso e saltado para as costas do dedo
                    n = (acc + l - 0.8, -e + 0.1, -e - 0.32, acc + l + 0.8, e + 0.75, e + 0.32)
                    B.append((osso, n, n, n, _T(b, cs)))
                if j >= 2 and rng.random() < 0.6:
                    # um caroço de tendão nas costas da falange (o dedo não é liso)
                    p = acc + rng.uniform(0.25, 0.6) * l
                    s2 = rng.uniform(0.45, 0.8)
                    k = (p - s2, e - 0.1, -s2 * 0.7, p + s2, e + 0.55, s2 * 0.7)
                    B.append((osso, k, k, k, _T(b, cs)))
            acc += l
    return B


def material_umido():
    """A pele molhada da mão (o close dos planos 24 e 25: o brilho úmido que pega a última luz da fogueira): a mesma cor quase preta, a
    aspereza baixa (0,34 a 0,2), o especular 0,5 e o verniz forte e liso (0,7; 0,05); o vazio da visão noturna igual ao do corpo."""
    bpy = _bpy()
    m = bpy.data.materials.get("DD_criatura_pele_umida")
    if m:
        return m
    m = material().copy()
    m.name = "DD_criatura_pele_umida"
    nt = m.node_tree
    bsdf = next(n for n in nt.nodes if n.bl_idname == "ShaderNodeBsdfPrincipled")
    asp = next(n for n in nt.nodes if n.bl_idname == "ShaderNodeMapRange")
    asp.inputs["To Min"].default_value = 0.34
    asp.inputs["To Max"].default_value = 0.20
    bsdf.inputs["Specular IOR Level"].default_value = 0.5
    bsdf.inputs["Coat Weight"].default_value = 0.7
    bsdf.inputs["Coat Roughness"].default_value = 0.05
    bump = next(n for n in nt.nodes if n.bl_idname == "ShaderNodeBump")
    bump.inputs["Strength"].default_value = 0.4
    return m


def criar_mao(colecao=None, nome="DD_criatura_mao"):
    """A mão à parte do close: o esqueleto (o objeto devolvido) e a malha em blocos finos, com a pele molhada."""
    bpy = _bpy()
    col = colecao or bpy.context.scene.collection
    arm = _esqueleto(nome, _ossos_mao(), QX, col)
    malha = _malha(nome + "_malha", _blocos_mao(), QX, material_umido())
    col.objects.link(malha)
    malha.parent = arm
    malha.modifiers.new("Esqueleto", "ARMATURE").object = arm
    arm["dd_corpo"] = malha.name
    pose_mao(arm, [_aberto(i) for i in range(len(DEDOS))])
    return arm


def _aberto(i, k=0.0):
    """O dedo i aberto (antes de chegar à borda): reto e um pouco levantado da porta, procurando (k = o tempo, para o tremor)."""
    n = len(_dedo(i)[0])
    return [-10 - 3 * (i % 3) + 5 * math.sin(0.9 * k + i)] + [4 + 2 * (i % 2) + 4 * math.sin(1.3 * k + 2 * i)] + [3] * (n - 3) + [0]


def _agarra(i):
    """O dedo i em volta da borda: deitado na face de fora, 90 graus no canto de fora; no canto de dentro dobra MENOS que 90 (a 1ª
    falange de dentro se levanta da madeira, ARCO graus, para a câmera) e as seguintes se curvam de volta até a unha cravar (a curva
    'c' achada por bisseção: a ponta termina 0,25 QX dentro da face). O 7º (o pequeno de cima) fica pela metade, apoiado no canto."""
    ls = _dedo(i)[0][2:]
    if i == 6:
        return [2, 88, 52] + [24] * (len(ls) - 1)
    fi = ARCO[i]

    def y(c):
        return sum(l * math.sin(math.radians(fi - k * c)) for k, l in enumerate(ls))
    a, b = 0.0, 89.0
    for _ in range(40):
        m = (a + b) / 2
        a, b = (m, b) if y(m) > -0.25 else (a, m)
    c = (a + b) / 2
    return [0, 90, 90 - fi] + [c] * (len(ls) - 1)


def _aperta(i):
    """O aperto (somado ao _agarra): o arco sobe (o nó do meio mais perto da câmera) e as pontas afundam mais na madeira."""
    n = len(_dedo(i)[0])
    return [0, 2, -6] + [6] * (n - 4) + [12]


def pose_mao(arm, curvas, raiz_x=0.0, quadro=None, tremor=0.0, k=0, antebraco=(0, 12, -25)):
    """curvas: uma lista por dedo com os graus de cada falange (positivo = dobra para -Y, em volta da borda); raiz_x em QX (negativo = a
    mão mais para trás, os dedos ainda atrás da borda); o antebraço girado para longe da porta (o escuro)."""
    from mathutils import Vector
    for i, js in enumerate(curvas):
        for j, g in enumerate(js):
            n = f"dedo_{i + 1}_{j + 1}"
            t = tremor * math.sin(1.7 * k + i * 2.1 + j * 1.3) if j >= 2 else 0.0
            arm.pose.bones[n].rotation_quaternion = _q(arm, n, (0, 0, -(g + t)))
            if quadro is not None:
                arm.pose.bones[n].keyframe_insert("rotation_quaternion", frame=quadro, group=n)
    pa = arm.pose.bones["antebraco"]
    pa.rotation_quaternion = _q(arm, "antebraco", antebraco)
    pr = arm.pose.bones["raiz"]
    pr.location = arm.data.bones["raiz"].matrix_local.to_3x3().inverted() @ (Vector((raiz_x, 0, 0)) * QX)
    if quadro is not None:
        pa.keyframe_insert("rotation_quaternion", frame=quadro, group="antebraco")
        pr.keyframe_insert("location", frame=quadro, group="raiz")


def _liso(a):
    a = min(max(a, 0.0), 1.0)
    return a * a * (3 - 2 * a)


QUADROS_MAO = 64


def acao_mao(arm, inicio=1, nome="criatura_agarrar_porta"):
    """criatura_agarrar_porta (64 quadros, a partir de 'inicio'): a mão avança do escuro (1 a 8) com os dedos abertos procurando; os
    dedos chegam à borda um a um, fora de ordem (do 8 ao ~37), e se curvam em volta dela; do 38 ao 46 apertam (as unhas cravam); até o
    64 tremem, e o dedo pequeno de cima solta e volta (50 a 56)."""
    bpy = _bpy()
    arm.animation_data_create()
    act = bpy.data.actions.get(nome) or bpy.data.actions.new(nome)
    act.use_fake_user = True
    arm.animation_data.action = act
    if getattr(act, "slots", None) and len(act.slots) and arm.animation_data.action_slot is None:
        arm.animation_data.action_slot = act.slots[0]
    for f in range(1, QUADROS_MAO + 1):
        curvas = []
        for i in range(len(DEDOS)):
            t0 = 8 + 3.3 * ORDEM.index(i)
            a = _liso((f - t0) / 9.0)
            ab, ag, ap = _aberto(i, f / 3.0), _agarra(i), _aperta(i)
            sq = _liso((f - 38) / 8.0)
            js = [ab[j] + (ag[j] - ab[j]) * a + ap[j] * sq * a for j in range(len(ab))]
            if i == 6 and 50 <= f <= 56:
                solta = math.sin(math.pi * (f - 50) / 6)
                js = [g - 35 * solta if j >= 1 else g for j, g in enumerate(js)]
            curvas.append(js)
        rx = -7 + 7 * _liso((f - 1) / 7.0) - 0.6 * _liso((f - 38) / 8.0)
        tr = 1.8 * _liso((f - 40) / 6.0)
        pose_mao(arm, curvas, raiz_x=rx, quadro=inicio - 1 + f, tremor=tr, k=f)
    arm.animation_data.action = None
    pose_mao(arm, [_agarra(i) for i in range(len(DEDOS))])
    return act.name


def construir(blend=BLEND):
    """O .blend da criatura: o corpo com as ações, a mão com a dela; nada de estúdio."""
    bpy = _bpy()
    for ob in list(bpy.data.objects):
        bpy.data.objects.remove(ob, do_unlink=True)
    col = bpy.data.collections.new("DD_criatura")
    bpy.context.scene.collection.children.link(col)
    arm = criar(col)
    feitas = acoes(arm)
    mao = criar_mao(col)
    mao.location = (3, 0, 1)
    feitas.append(acao_mao(mao))
    os.makedirs(os.path.dirname(blend), exist_ok=True)
    bpy.ops.wm.save_as_mainfile(filepath=blend, compress=True)
    corpo = bpy.data.objects[arm["dd_corpo"]]
    print("SALVO", blend, "ossos", len(arm.data.bones), "blocos", len(corpo.data.polygons) // 6, "acoes", feitas, flush=True)
    return arm, mao



# ======================================================================================== a conferência do movimento (sem render)
def checar_movimento(arm):
    """Para cada ação do corpo, quadro a quadro: a normal do plano de dobra de cada junta dos 4 braços de IK e das pernas (se ela vira
    de um quadro para o outro, o braço "virou") e o maior passo de uma junta por quadro. Devolve {ação: (viradas, maior passo em cm)}."""
    bpy = _bpy()
    from mathutils import Vector
    sc = bpy.context.scene
    cadeias = {n: [f"braco_{n}_{k}" for k in range(1, 5)] for n in IK}
    cadeias.update({f"perna_{l}": [f"coxa_{l}", f"canela_{l}"] for l in PERNAS})
    saida = {}
    for nome in ACOES:
        usar_acao(arm, nome)
        f0, f1 = (int(v) for v in bpy.data.actions[nome].frame_range)
        antes, viradas, maior = {}, [], (0.0, "", 0)
        for f in range(f0, f1 + 1):
            sc.frame_set(f)
            for cad, ossos in cadeias.items():
                pts = [arm.matrix_world @ arm.pose.bones[o].head for o in ossos] + [arm.matrix_world @ arm.pose.bones[ossos[-1]].tail]
                normais = []
                for k in range(1, len(pts) - 1):
                    nrm = (pts[k] - pts[k - 1]).cross(pts[k + 1] - pts[k])
                    normais.append(nrm.normalized() if nrm.length > 1e-5 else Vector((0, 0, 0)))
                if cad in antes:
                    pp, nn = antes[cad]
                    for k, (a, b) in enumerate(zip(nn, normais)):
                        if a.length and b.length and a.dot(b) < -0.3:
                            viradas.append(f"{cad}/junta{k + 1}@{f}")
                    for k, (a, b) in enumerate(zip(pp, pts)):
                        d = (b - a).length
                        if d > maior[0]:
                            maior = (d, f"{cad}/{k}", f)
                antes[cad] = (pts, normais)
        saida[nome] = (viradas, round(maior[0] * 100, 1), maior[1], maior[2])
        print("MOV", nome, "viradas:", len(viradas), viradas[:6], "maior passo:", round(maior[0] * 100, 1), "cm", maior[1], "q", maior[2],
              flush=True)
    arm.animation_data.action = None
    return saida


# ======================================================================================== a folha de conferência (em baixa)
# (rótulo, a pose ou (ação, quadro) ou o quadro da mão, a forma, a câmera (posição, alvo), o modo)
FOLHA = [
    ("de pé, forma A", "de_pe", "a", ((-3.4, -4.8, 1.9), (0, 0, 1.15)), ""),
    ("de pé, forma C (o volume mudou)", "de_pe", "c", ((3.0, -4.9, 1.9), (0, 0, 1.15)), ""),
    ("forma B ao lado do soldado (1,88 m)", "de_pe", "b", ((-1.9, -6.2, 1.5), (0.75, 0, 1.1)), "soldado"),
    ("de costas: a espinha e as massas", "de_pe", "b", ((2.6, 4.2, 2.0), (0, 0, 1.25)), ""),
    ("no teto, vista de baixo", ("criatura_andar_no_teto", 1), "a", ((-2.2, -3.4, 0.5), (0, -0.6, 2.2)), "teto"),
    ("visão noturna: o vazio", "de_pe", "a", ((-3.4, -4.8, 1.9), (0, 0, 1.15)), "vn"),
    ("saindo da terra (q 30)", ("criatura_sair_da_terra", 30), "b", ((-2.6, -3.8, 1.5), (0, -0.5, 0.2)), ""),
    ("o bote de frente (q 12)", ("criatura_bote", 12), "a", ((0.4, -6.4, 1.3), (0, -1.6, 0.8)), ""),
    ("no escuro, só a lanterna", ("criatura_rastejar", 1), "a", ((-2.6, -4.6, 1.5), (0, -0.6, 0.4)), "escuro"),
    ("a mão chegando (q 14)", 14, "a", ((0.60, -0.62, 1.12), (0.17, -0.05, 1.03)), "mao"),
    ("a mão agarrada (q 36)", 36, "a", ((0.60, -0.62, 1.12), (0.17, -0.05, 1.03)), "mao"),
    ("a mão apertando (q 52)", 52, "a", ((0.46, -0.44, 1.07), (0.17, -0.05, 1.03)), "mao"),
    ("a mão pela fresta (q 52)", 52, "a", ((0.78, 0.42, 1.16), (0.12, 0.02, 1.02)), "mao"),
    ("a mão de longe (q 52)", 52, "a", ((1.25, -1.30, 1.30), (0.10, -0.05, 1.03)), "mao"),
]
# o movimento: 3 quadros (o começo, o meio e o fim) de cada ação, na mesma câmera
MOVIMENTO = [
    ("rastejar", "criatura_rastejar", (1, 11, 21), ((-4.8, -1.4, 1.1), (0, -0.6, 0.45))),
    ("no teto", "criatura_andar_no_teto", (1, 11, 21), ((-3.6, -2.4, 0.6), (0, -0.6, 2.1))),
    ("o tranco da cabeça", "criatura_girar_cabeca", (1, 11, 22), ((-1.8, -3.6, 1.3), (0, -1.0, 0.6))),
    ("saindo da terra", "criatura_sair_da_terra", (1, 30, 60), ((-2.6, -3.8, 1.5), (0, -0.5, 0.2))),
    ("o bote", "criatura_bote", (1, 12, 24), ((-2.0, -7.6, 1.6), (0, -1.8, 0.7))),
    ("recua da luz", "criatura_recuar_da_luz", (1, 6, 36), ((-2.8, -3.9, 1.5), (0, -0.4, 0.5))),
]


def _itens_da_folha():
    out = list(FOLHA)
    for rot, acao, qs, cam in MOVIMENTO:
        for q in qs:
            out.append((f"{rot} (q {q})", (acao, q), "a", cam, "teto" if "teto" in acao else ""))
    return out


def folha_no_blender(saida_pasta):
    bpy = _bpy()
    sys.path.insert(0, AQUI)
    import soldado as SD
    arm, mao = construir()
    mov = checar_movimento(arm)
    sc = bpy.context.scene
    col = bpy.data.collections["DD_criatura"]
    sold = SD.criar(col)
    SD.pose(sold, "em_pe_alerta")
    SD.itens(sold, lanterna=True)
    sold.location = (1.5, 0, 0)
    cam = SD._estudio(sc)
    cam.data.lens = 35
    luzes = [o for o in sc.objects if o.type == "LIGHT"]
    w0 = sc.world.node_tree.nodes["Background"].inputs[1].default_value
    sl = bpy.data.lights.new("DD_lanterna", "SPOT")
    sl.energy, sl.spot_size, sl.spot_blend = 900, math.radians(24), 0.35
    lant = bpy.data.objects.new("DD_lanterna", sl)
    sc.collection.objects.link(lant)
    lant.location = (-2.3, -4.7, 1.4)
    SD._mirar(lant, (0.7, -0.1, 0.3))
    # a luz da fogueira para a mão (baixa, quente, de lado) e o teto
    fl = bpy.data.lights.new("DD_fogo_teste", "POINT")
    fl.energy, fl.color, fl.shadow_soft_size = 45, (1.0, 0.42, 0.13), 0.08
    fogo = bpy.data.objects.new("DD_fogo_teste", fl)
    sc.collection.objects.link(fogo)
    fogo.location = (0.95, -1.05, 0.62)
    tme = bpy.data.meshes.new("DD_teto")
    tme.from_pydata([(-3, -4, 2.7), (3, -4, 2.7), (3, 3, 2.7), (-3, 3, 2.7)], [], [(0, 1, 2, 3)])
    tme.materials.append(bpy.data.materials["DD_estudio_chao"])
    teto = bpy.data.objects.new("DD_teto", tme)
    sc.collection.objects.link(teto)
    # a porta de teste no espaço da mão (a borda, a espessura e as faces da PORTA)
    porta = bpy.data.meshes.new("DD_porta_teste")
    x1, y0, y1 = PORTA["borda_x"] * QX, PORTA["dentro_y"] * QX, PORTA["fora_y"] * QX
    porta.from_pydata([(a, b, c) for a in (-0.7, x1) for b in (y0, y1) for c in (-0.7, 0.7)], [],
                      [(0, 1, 3, 2), (4, 6, 7, 5), (0, 4, 5, 1), (2, 3, 7, 6), (0, 2, 6, 4), (1, 5, 7, 3)])
    mp = bpy.data.materials.new("DD_porta_madeira")
    mp.use_nodes = True
    pb = next(n for n in mp.node_tree.nodes if n.bl_idname == "ShaderNodeBsdfPrincipled")
    pb.inputs["Base Color"].default_value = (0.16, 0.085, 0.04, 1)
    pb.inputs["Roughness"].default_value = 0.7
    porta.materials.append(mp)
    pob = bpy.data.objects.new("DD_porta_teste", porta)
    sc.collection.objects.link(pob)
    pob.parent = mao
    sc.render.engine = "BLENDER_EEVEE"
    sc.eevee.taa_render_samples = 16
    sc.render.resolution_x = sc.render.resolution_y = 1600
    sc.render.resolution_percentage = 30
    sc.view_settings.view_transform = "AgX"
    os.makedirs(saida_pasta, exist_ok=True)
    for i, (rot, p, f, (pos, alvo), modo) in enumerate(_itens_da_folha()):
        arm.animation_data_create()
        arm.animation_data.action = None
        if isinstance(p, tuple):
            usar_acao(arm, p[0])
            sc.frame_set(p[1])
        elif isinstance(p, str):
            sc.frame_set(1)
            pose(arm, p)
        forma(arm, f)
        visao_noturna(arm, modo == "vn")
        if modo == "teto":
            arm.rotation_euler = (0, math.pi, 0)
            arm.location = (0, 0, 2.7)
        else:
            arm.rotation_euler = (0, 0, 0)
            arm.location = (0, 0, 0)
        teto.hide_render = modo != "teto"
        for o in (sold, *sold.children):
            o.hide_render = modo != "soldado" or (o.name.endswith("pe_de_cabra"))
        for o in (arm, *arm.children):
            o.hide_render = modo == "mao"
        for o in (mao, *mao.children):
            o.hide_render = modo != "mao"
        if modo == "mao":
            mao.location = (0, 0, 1.0)
            usar_acao(mao, "criatura_agarrar_porta")
            sc.frame_set(p)
        for l in luzes:
            l.hide_render = modo in ("escuro", "mao")
        lant.hide_render = modo != "escuro"
        fogo.hide_render = modo != "mao"
        sc.world.node_tree.nodes["Background"].inputs[1].default_value = 0.0 if modo == "escuro" else (0.04 if modo == "mao" else w0)
        bpy.data.objects["DD_parede"].hide_render = modo in ("escuro", "mao") or pos[1] > 0.3
        bpy.data.objects["DD_chao"].hide_render = modo == "mao"
        cam.data.lens = 50 if modo == "mao" else 35
        cam.location = pos
        SD._mirar(cam, alvo)
        bpy.context.view_layer.update()
        sc.render.filepath = os.path.join(saida_pasta, f"quadro_{i:02d}.png")
        bpy.ops.render.render(write_still=True)
        print("QUADRO OK", i, rot, flush=True)
    import json
    with open(os.path.join(saida_pasta, "movimento.json"), "w", encoding="utf-8") as fh:
        json.dump(mov, fh, ensure_ascii=False, indent=1)


def folha():
    import json
    from PIL import Image, ImageDraw, ImageFont
    pasta = os.path.join(PASTA, "conferencia", "criatura")
    r = subprocess.run([BLENDER, "-b", "--factory-startup", "-P", os.path.abspath(__file__), "--", "folha", pasta],
                       capture_output=True, text=True, encoding="utf-8", errors="replace")
    print("\n".join(l for l in (r.stdout + r.stderr).splitlines() if any(k in l for k in ("QUADRO OK", "SALVO", "MOV", "rror", "Traceback", "line "))))
    itens = _itens_da_folha()
    lado, cols, topo = 260, 8, 22
    linhas = (len(itens) + cols - 1) // cols
    im = Image.new("RGB", (cols * lado, linhas * (lado + topo) + 64), (18, 18, 18))
    d = ImageDraw.Draw(im)
    try:
        fonte, fonte_t = ImageFont.truetype(r"C:\Windows\Fonts\arial.ttf", 13), ImageFont.truetype(r"C:\Windows\Fonts\arialbd.ttf", 18)
    except OSError:
        fonte = fonte_t = ImageFont.load_default()
    d.text((10, 8), "Trailer 3 · a criatura (o acerto de 23/10/2026: as massas, o braço a meio crescer, o bote torto, a mão nova) · "
           "EEVEE 30 %", fill=(255, 220, 0), font=fonte_t)
    try:
        mov = json.load(open(os.path.join(pasta, "movimento.json"), encoding="utf-8"))
        txt = "o movimento conferido quadro a quadro (as viradas do IK; o maior passo de uma junta): " + "; ".join(
            f"{k.replace('criatura_', '')} {len(v[0])} / {v[1]} cm" for k, v in mov.items())
    except (OSError, ValueError):
        txt = ""
    d.text((10, 36), txt, fill=(200, 200, 200), font=fonte)
    for i, item in enumerate(itens):
        q = os.path.join(pasta, f"quadro_{i:02d}.png")
        x, y = (i % cols) * lado, 64 + (i // cols) * (lado + topo)
        if os.path.exists(q):
            im.paste(Image.open(q).convert("RGB").resize((lado, lado)), (x, y + topo))
        d.text((x + 5, y + 4), item[0], fill=(230, 230, 230), font=fonte)
    saida = os.path.join(PASTA, "conferencia", "criatura_folha.png")
    im.save(saida)
    print("folha:", saida)


if __name__ == "__main__":
    if "bpy" in sys.modules and "--" in sys.argv:
        args = sys.argv[sys.argv.index("--") + 1:]
        if args and args[0] == "construir":
            construir()
        elif args and args[0] == "folha":
            folha_no_blender(args[1])
    elif "bpy" not in sys.modules:
        if sys.argv[1:2] == ["folha"]:
            folha()
        elif sys.argv[1:2] == ["construir"]:
            r = subprocess.run([BLENDER, "-b", "--factory-startup", "-P", os.path.abspath(__file__), "--", "construir"],
                               capture_output=True, text=True, encoding="utf-8", errors="replace")
            print("\n".join(l for l in (r.stdout + r.stderr).splitlines() if any(k in l for k in ("SALVO", "Error", "rror", "Traceback", "line "))))
        else:
            print(__doc__)
