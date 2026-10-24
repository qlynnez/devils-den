# -*- coding: utf-8 -*-
"""O TRAILER 3, a fuga (os planos 26 a 36; 23/10/2026, o lote 4 da produção; o roteiro: docs/video/trailer-03-fora-das-cidades.md, a
seção 5; o diário: C:\\Users\\pedro\\.devilsden-build-video\\video\\trailer-03\\producao.md).

    python lab/video/trailer03_fuga.py montar predio      # os planos 26 a 34 (a torre)  -> <trailer-03>\\blend\\fuga_predio.blend
    python lab/video/trailer03_fuga.py montar ermo        # os planos 35 e 36 (a linha)  -> <trailer-03>\\blend\\fuga_ermo.blend
    python lab/video/trailer03_fuga.py conferir predio|ermo [QUADROS]   # quadros em baixa (25 %, 16 amostras)
    python lab/video/trailer03_fuga.py folha              # conferencia\\lote4.png (3 quadros de cada plano)

O LUGAR (lido nos dados pelo `fatia`, 23/10/2026): o 2º andar da torre (o chão em y 69, o teto em 72). A FAIXA NORTE (z -4614 a -4612,
x -2760 a -2734) é o corredor: a fachada norte (o peitoril em 69, o vidro em 70 e 71) de um lado e a fila de pilares (z -4611, x -2757,
-2753, -2741, -2737) e o núcleo (x -2749 a -2744) do outro; o leste dela tem uma fileira de entulho em z -4613/-4612, e a faixa LIVRE é
a de z -4614 (1 m, junto da fachada). No caminho: as cadeiras 3 e 5 (x -2751 e -2750, z -4614) e o grupo de 6 mesas (x -2752 a -2750,
z -4613 e -4612). O núcleo: as paredes em x -2749 e -2744 e z -4611 e -4606; o lance que DESCE ao térreo corre em z -4610, de x -2745
(y 68) a -2748 (y 65), para o oeste; o vão OESTE (x -2749, z -4610 e -4609, 2 x 2) recebe a porta de aço (cinema). O térreo (y 65) abre
para a rua pela fachada leste (x -2733), quase toda sem vidro em z -4610 a -4607: ali vai a porta de vidro do saguão (cinema).
O ARQUIVO DE AÇO: o 3 (o inteiro, de (-2737, -4604)) foi posto no corredor, em (-2747, -4613) (cinema: o corredor não tem arquivo).

OS PLANOS (t = m; os quadros pelo trailer03.TEMPOS): 26 (1228 a 1309) a 1ª pessoa: a porta bate, ele levanta, pega a lanterna, chuta a
fogueira (a lenha na física, as brasas voando) e corre para o vão entre o pilar e o quadro branco; 27 (1310 a 1391) o corredor: derruba o
arquivo, joga as duas cadeiras para trás, arrasta a mesa (a física de verdade, ASSADA em chaves: o cache da simulação vira quadros-
chave); 28 (1392 a 1426) o cinema baixo, de trás: os móveis e ele virando a esquina; 29 (1427 a 1432) a VN: os braços da criatura
dobrando a esquina por cima dos móveis; 30 (1433 a 1501) a porta de aço: passa, bate, os dois golpes (a deformação nas chaves de forma);
31 (1502 a 1551) o PRETO (sc["dd_pretos"]: a fila pula); 32 (1552 a 1581) a escada: a lanterna volta, desce; 33 (1582 a 1607) a VN de
cima: a criatura no teto do poço, em cima dele; 34 (1608 a 1662) o saguão: estoura a porta de vidro, a rua, a lanterna falha; 35 (1663 a
1708) o ermo da linha: a lanterna morre (1663 a 1670), o preto (1671 a 1679), a VN de trás (1680 a 1708); 36 (1709 a 1721) o bote, de
frente. As peças comuns vêm do lab/video/trailer03.py; a sala e o fogo, do lab/video/trailer03_fogueira.py (sem mudar a cena aprovada).
"""
import json
import math
import os
import random
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)
import trailer03 as T  # noqa: E402

PASTA = T.PASTA
BLEND = {"predio": os.path.join(PASTA, "blend", "fuga_predio.blend"), "ermo": os.path.join(PASTA, "blend", "fuga_ermo.blend")}
NPZ = {"predio": os.path.join(PASTA, "mundo", "escritorio", "escritorio.npz"), "ermo": os.path.join(PASTA, "mundo", "linha", "linha.npz")}
CENTROS = {"predio": (-2748, 65, -4608), "ermo": (-1356, 65, -3756)}
PLANOS = {"predio": [26, 27, 28, 29, 30, 31, 32, 33, 34], "ermo": [35, 36]}
PRETOS = {"predio": {"31": list(T.quadros(31))}, "ermo": {"35": [1671, 1679]}}
CONFERIR = {26: [1229, 1250, 1268, 1290], 27: [1320, 1334, 1352, 1372, 1386], 28: [1394, 1408, 1424], 29: [1428, 1432],
            30: [1445, 1464, 1470, 1478, 1497], 32: [1558, 1570, 1580], 33: [1586, 1596, 1606], 34: [1620, 1638, 1641, 1655],
            35: [1665, 1688, 1706], 36: [1710, 1716, 1720]}
FOLHA = {26: [1229, 1268, 1290], 27: [1334, 1352, 1372], 28: [1394, 1408, 1424], 29: [1428, 1430, 1432], 30: [1464, 1478, 1497],
         32: [1558, 1570, 1580], 33: [1586, 1596, 1606], 34: [1620, 1641, 1655], 35: [1665, 1688, 1706], 36: [1710, 1716, 1720]}
LOC = "predio"


def b(p):
    return T.para_blender(p, CENTROS[LOC])


def batida(k):
    """O quadro da batida k (21,165 + k x 0,857143 s; daqui em diante t = m)."""
    return (21.165 + k * 0.857143) * T.FPS


# ======================================================================================== os caminhos (Catmull-Rom: a corrida sem paradas)
def _hermite(pts, f):
    n = len(pts)
    if f <= pts[0][0]:
        return pts[0][1]
    if f >= pts[-1][0]:
        return pts[-1][1]
    for i in range(n - 1):
        (f0, v0), (f1, v1) = pts[i], pts[i + 1]
        if f0 <= f <= f1:
            def tg(j):
                a, c = max(j - 1, 0), min(j + 1, n - 1)
                return (pts[c][1] - pts[a][1]) / (pts[c][0] - pts[a][0])
            h, u = f1 - f0, (f - f0) / (f1 - f0)
            return ((2 * u ** 3 - 3 * u ** 2 + 1) * v0 + (u ** 3 - 2 * u ** 2 + u) * h * tg(i) + (-2 * u ** 3 + 3 * u ** 2) * v1
                    + (u ** 3 - u ** 2) * h * tg(i + 1))
    return pts[-1][1]


def val(K, f, i):
    return _hermite([(k[0], k[i]) for k in K], f)


def camera_no_caminho(cam, K, tremor=0.0, semente=1, passo=None, solavancos=()):
    """K = [(quadro, x, y do olho, z, rumo, inclinação, giro)] no jogo (rumo 0 = norte, 90 = leste; graus); o balanço do passo
    (quadros por passo, metros) e os solavancos [(quadro, graus)] (o susto, a pancada)."""
    from mathutils import Euler
    for f in range(K[0][0], K[-1][0] + 1):
        x, y, z, ru, pi, ro = (val(K, f, i) for i in range(1, 7))
        if passo:
            y += passo[1] * (abs(math.sin(math.pi * f / passo[0])) - 0.5)
        for fs, g in solavancos:
            if fs <= f < fs + 8:
                d = math.exp(-(f - fs) / 2.2) * math.sin((f - fs) * 2.1 + 0.5)
                pi += g * d
                ro += 0.6 * g * d
        ru += tremor * T.ruido(f, semente)
        pi += tremor * T.ruido(f, semente + 2)
        ro += 0.5 * tremor * T.ruido(f, semente + 4)
        cam.location = b((x, y, z))
        cam.rotation_euler = Euler((math.radians(90 + pi), math.radians(ro), math.radians(-ru)), "XYZ")
        cam.keyframe_insert("location", frame=f)
        cam.keyframe_insert("rotation_euler", frame=f)


def corpo_no_caminho(arm, K, f0, f1, altura_olho=1.62, rumo=None):
    """O esqueleto (o soldado ou a criatura, que olham para -Y) pelo caminho: os pés = o olho - altura_olho; o rumo pela tangente."""
    for f in range(f0, f1 + 1):
        x, y, z = val(K, f, 1), val(K, f, 2) - altura_olho, val(K, f, 3)
        if rumo is None:
            dx, dz = val(K, f + 1, 1) - val(K, f - 1, 1), val(K, f + 1, 3) - val(K, f - 1, 3)
            ru = math.degrees(math.atan2(dx, -dz)) if abs(dx) + abs(dz) > 1e-4 else val(K, f, 4)
        else:
            ru = rumo
        arm.location = b((x, y, z))
        arm.rotation_euler = (0.0, 0.0, math.radians(180.0 - ru))
        arm.keyframe_insert("location", frame=f)
        arm.keyframe_insert("rotation_euler", frame=f)


# ======================================================================================== os caminhos de cada plano (o jogo)
# (quadro, x, y do OLHO, z, rumo, inclinação, giro)
# (⛑ 23/10/2026, o lote 4b: com o rumo -15 a porta que bate ficava fora do quadro, à esquerda: ela está no rumo ~-37 visto dele)
K26 = [(1228, -2742.50, 70.00, -4607.05, -36, 2, 0), (1231, -2742.47, 70.04, -4606.98, -33, 8, 3),
       (1236, -2742.45, 70.30, -4606.92, -30, -4, -3), (1242, -2742.42, 70.50, -4606.88, -24, -9, 2),
       (1248, -2742.42, 70.58, -4606.90, -20, -11, 0), (1254, -2742.45, 70.58, -4606.95, 14, -46, -4),
       (1262, -2742.48, 70.55, -4606.98, 22, -50, -2), (1269, -2742.40, 70.48, -4607.05, 16, -48, 6),
       (1274, -2742.20, 70.56, -4607.35, 40, -14, -6), (1282, -2741.25, 70.62, -4608.55, 40, -6, -2),
       (1290, -2739.70, 70.62, -4609.95, 18, -6, 2), (1296, -2739.45, 70.72, -4611.30, 0, -6, 0),
       (1302, -2739.70, 70.78, -4612.75, -35, -5, -6), (1306, -2740.30, 70.66, -4613.45, -75, -4, -3),
       (1309, -2740.85, 70.62, -4613.50, -86, -5, 0)]
K27 = [(1310, -2741.05, 70.62, -4613.50, -88, -5, 0), (1316, -2742.20, 70.62, -4613.50, -92, -6, 0),
       (1320, -2743.10, 70.60, -4613.50, -100, -9, -2), (1326, -2744.90, 70.60, -4613.52, -112, -14, -3),
       # (o lote 4b) puxa o arquivo ao passar (1329 a 1336) e olha para trás por cima do ombro esquerdo enquanto ele cai (o arquivo
       # fica atrás, no rumo ~-250); o giro de volta é um chicote (1342 a 1345)
       (1330, -2746.20, 70.60, -4613.55, -160, -16, -2), (1333, -2747.05, 70.60, -4613.55, -205, -16, 5),
       (1336, -2747.85, 70.62, -4613.52, -238, -20, 4), (1339, -2748.55, 70.62, -4613.50, -248, -22, 0),
       (1342, -2749.10, 70.62, -4613.50, -190, -12, -3),
       (1345, -2749.40, 70.58, -4613.50, -95, -16, 0), (1348, -2749.60, 70.65, -4613.45, -70, -8, 4),
       (1351, -2749.80, 70.65, -4613.42, -10, -6, 8), (1353, -2749.95, 70.60, -4613.45, 15, -10, 4),
       (1356, -2750.25, 70.60, -4613.50, -70, -12, -4), (1359, -2750.75, 70.62, -4613.50, -60, -8, 6),
       (1362, -2751.40, 70.62, -4613.50, -95, -6, 0), (1366, -2752.20, 70.62, -4613.50, -110, -10, 0),
       (1369, -2752.90, 70.60, -4613.45, -140, -18, -3), (1372, -2753.50, 70.60, -4613.40, -165, -16, -4),
       # (o lote 4b) a esquina ficou para o 28: no fim do 27 ele ainda está na faixa livre, começando a virar
       (1376, -2754.10, 70.62, -4613.35, -120, -10, 2), (1381, -2754.65, 70.62, -4613.40, -96, -6, 0),
       (1386, -2755.05, 70.62, -4613.35, -105, -6, -2), (1391, -2755.35, 70.62, -4613.30, -125, -5, -3)]
# o caminho dele (o corpo) do 26 ao 28: o olho do 26 e do 27 e a volta na esquina (o 28)
# (o lote 4b) no 28 ele ainda está na esquina (vira entre o 1392 e o ~1402, no vão entre os pilares de x -2757 e -2753) e some atrás
# das mesas; o 30 o pega de novo em x -2754,4 (o 29 corta no meio)
K_CORPO = [k for k in K26 if k[0] >= 1270] + K27 + [(1396, -2755.45, 70.62, -4612.55, 175, 0, 0),
                                                     (1401, -2755.30, 70.62, -4611.75, 175, 0, 0),
                                                     (1406, -2755.00, 70.62, -4610.95, 160, 0, 0),
                                                     (1412, -2754.60, 70.62, -4610.10, 120, 0, 0),
                                                     (1419, -2753.80, 70.62, -4609.55, 100, 0, 0),
                                                     (1426, -2752.00, 70.62, -4609.20, 92, 0, 0)]
K30 = [(1433, -2754.40, 70.62, -4609.60, 100, -3, 0), (1440, -2753.00, 70.65, -4609.30, 95, -4, 0),
       (1447, -2751.40, 70.60, -4608.90, 92, -5, 0), (1454, -2749.65, 70.62, -4608.55, 90, -4, 0),
       (1457, -2748.45, 70.60, -4608.50, 98, -4, 0), (1459, -2747.65, 70.58, -4608.45, 150, -6, 4),
       (1462, -2747.30, 70.58, -4608.45, 230, -4, 2), (1465, -2747.20, 70.58, -4608.42, 262, -6, 0),
       # (o lote 4b) depois de bater a porta ele recua só um passo e fica de frente para a folha (em z -4607,8 ela saía do quadro)
       (1468, -2747.25, 70.56, -4608.45, 270, -4, 0), (1473, -2747.35, 70.58, -4608.40, 272, -2, 0),
       (1490, -2747.40, 70.58, -4608.35, 268, -2, 0), (1501, -2747.40, 70.58, -4608.35, 270, -4, 0)]
K32 = [(1552, -2744.40, 70.60, -4609.50, -90, -36, 0), (1556, -2744.90, 70.25, -4609.52, -91, -42, -3),
       (1561, -2745.65, 69.55, -4609.48, -89, -44, 2), (1566, -2746.40, 68.85, -4609.50, -90, -42, -2),
       (1571, -2747.15, 68.10, -4609.52, -92, -36, 3), (1576, -2747.85, 67.40, -4609.50, -95, -26, 0),
       (1581, -2748.45, 66.85, -4609.45, -110, -15, -4)]
K33_SOLDADO = [(1582, -2747.00, 68.02, -4609.50, -90, 0, 0), (1587, -2747.85, 67.10, -4609.50, -90, 0, 0),
               (1592, -2748.45, 66.62, -4609.45, -110, 0, 0), (1598, -2748.50, 66.62, -4608.60, 180, 0, 0),
               (1607, -2748.30, 66.62, -4607.40, 175, 0, 0)]
K34 = [(1608, -2740.10, 66.62, -4609.30, 90, -7, 0), (1614, -2738.75, 66.72, -4609.32, 88, -6, 2),
       (1620, -2737.45, 66.80, -4609.38, 90, -5, -2), (1626, -2736.15, 66.82, -4609.42, 91, -4, 1),
       (1632, -2734.85, 66.85, -4609.45, 90, -3, 0), (1636, -2733.75, 66.70, -4609.48, 89, -2, 4),
       (1639, -2733.05, 66.60, -4609.50, 86, 0, 8), (1642, -2732.35, 66.62, -4609.45, 95, -4, -3),
       (1647, -2731.20, 66.62, -4609.40, 100, -6, 0), (1652, -2730.00, 66.62, -4609.60, 110, -10, 2),
       (1657, -2728.80, 66.62, -4610.00, 115, -8, -2), (1662, -2727.60, 66.60, -4610.50, 112, -6, 0)]

# as poses novas do braço da 1ª pessoa (o espaço da câmera: x à direita, y para cima, -z para a frente; o giro em graus)
POSES_BRACO = {
    "lant_ergue": ((0.16, -0.24, -0.30), (36, 10, -6)), "lant_mira": ((0.13, -0.20, -0.33), (30, 12, -4)),
    "lant_lado": ((0.26, -0.26, -0.24), (20, -10, -12)), "lant_corre_a": ((0.17, -0.25, -0.32), (24, 8, -6)),
    "lant_corre_b": ((0.19, -0.21, -0.30), (32, 12, -4)),
    "corre_a": ((0.24, -0.42, -0.26), (30, 8, -8)), "corre_b": ((0.27, -0.55, -0.20), (6, 4, -8)),
    "alcancar_esq": ((0.04, -0.20, -0.36), (28, 42, 8)), "puxar_esq": ((0.22, -0.26, -0.18), (24, 8, -14)),
    "alcancar_baixo": ((0.12, -0.30, -0.36), (-4, 10, -4)), "erguer": ((0.14, -0.18, -0.30), (48, 12, -6)),
    "arremesso": ((0.44, -0.30, -0.02), (64, -30, -30)), "puxar_tras": ((0.32, -0.30, 0.02), (10, 0, -22)),
    "empurrar_a": ((0.22, -0.22, -0.36), (14, -16, -4)), "empurrar_b": ((0.16, -0.20, -0.52), (12, -4, 0)),
}


# ======================================================================================== as peças
def _mat(nome, cor, asp=0.6, metal=0.0, emissao=None, forca=0.0):
    return T.mat_simples(nome, cor, asp, metal, emissao, forca)


def lanterna_modelo(col, nome):
    """A lanterna nossa (o corpo de borracha preta, a cabeça de metal, a lente): o eixo em -Z, a lente na ponta (z -0,105)."""
    corpo = _mat("DD_lanterna_borracha", (0.018, 0.018, 0.02), 0.7)
    metal = _mat("DD_lanterna_metal", (0.25, 0.25, 0.26), 0.35, 1.0)
    ob = T.caixas(nome, [((0, 0, 0.0), (0.034, 0.034, 0.15), 0), ((0, 0, -0.085), (0.048, 0.048, 0.04), 1),
                         ((0, 0, 0.078), (0.03, 0.03, 0.01), 1)], col, None, mats=[corpo, metal])
    lente = T.caixa(nome + "_lente", (0.04, 0.04, 0.004), col, _mat("DD_lanterna_lente", (0.9, 0.88, 0.8), 0.1, 0.0,
                                                                    (1.0, 0.95, 0.85), 0.0))
    lente.parent = ob
    lente.location = (0, 0, -0.106)
    return ob, lente


def _vis(ob, faixas, f0=1220, f1=1730):
    T.chave_vis(ob, faixas, f0, f1)


def _rumo_para(de, para):
    return math.degrees(math.atan2(para[0] - de[0], -(para[2] - de[2])))


def _primeira_pessoa(col, cam, nome, faixa, w_nucleo, w_esp, poeira=0.012, lugar=(-0.15, -0.17, -0.05), giro=(3.0, -5.0, 0.0)):
    import braco as BR
    BR.POSES.update(POSES_BRACO)
    br = BR.criar(cam, nome=f"DD_braco_{nome}")
    luz = T.lanterna(col, cam, nome, w_nucleo, w_esp, lugar=lugar, giro=giro)
    po = T.poeira_na_camera(col, cam, nome, poeira)
    for o in [br, po] + luz:
        _vis(o, [faixa])
    return br, luz, po


def _corrida_braco(f0, f1, a="corre_a", c="corre_b", passo=8):
    return [(f, a if ((f - f0) // passo) % 2 == 0 else c) for f in range(f0, f1 + 1, passo)]


# ---------------------------------------------------------------------------------------- o fogo continuado e o chute (26)
def fogo_e_chute(col, pecas):
    """A fogueira (do lab/video/trailer03_fogueira.py) segue até o chute (1269): as três luzes tremulando; no chute a chama e a fumaça
    morrem, as brasas da base voam (40 grãos nossos, a balística quadro a quadro com o quique no chão e na parede do núcleo) e as
    fagulhas riscam; a luz vai com as brasas para a porta e morre até o 1309. A lenha voa pela física (o rb())."""
    bpy = T._bpy()
    import trailer03_fogueira as TF
    ob = bpy.data.objects
    luz, luz2, luzb = ob["DD_fogo_luz"], ob["DD_fogo_luz_2"], ob["DD_brasa_luz"]
    chama, fumaca, brasas = ob["DD_fogo_chama"], ob["DD_fogo_fumaca"], ob["DD_fogo_brasas"]
    fx, fy, fz = b(TF.FOGO)
    rng = random.Random(26)
    # as brasas que voam (o lugar e o brilho a cada quadro)
    mb = TF.mat_brasas()
    voo = []
    for k in range(40):
        s = rng.uniform(0.01, 0.028)
        o = T.caixa(f"DD_brasa_voa_{k}", (s, s * rng.uniform(0.7, 1.4), s * 0.7), col, mb)
        r, a = 0.15 * math.sqrt(rng.random()), rng.uniform(0, 2 * math.pi)
        p = [fx + r * math.cos(a), fy + r * math.sin(a), fz + 0.02 + rng.uniform(0, 0.06)]
        dirx, diry = -0.74 + rng.uniform(-0.45, 0.45), 0.67 + rng.uniform(-0.45, 0.45)   # para o noroeste (a porta)
        v = rng.uniform(1.6, 4.6)
        vel = [dirx * v, diry * v, rng.uniform(0.8, 3.2)]
        voo.append((o, p, vel, rng.uniform(0.6, 1.0), rng.uniform(0, 50)))
        _vis(o, [(1269, 1309)])
    g, sub = 9.81, 4
    dt = 1.0 / T.FPS / sub
    for f in range(1268, 1310):
        for o, p, vel, forca, sem in voo:
            if f > 1269:
                for _ in range(sub):
                    vel[2] -= g * dt
                    for i in range(3):
                        p[i] += vel[i] * dt
                    if p[2] < fz + 0.006:                       # o chão: quica e arrasta
                        p[2], vel[2] = fz + 0.006, -vel[2] * 0.28
                        vel[0] *= 0.62
                        vel[1] *= 0.62
                    if 4.0 < p[0] < 5.0 and not (0.0 <= p[1] <= 2.0):   # a parede leste do núcleo (x -2743), salvo o vão da porta
                        p[0], vel[0] = 5.0, -vel[0] * 0.3
            o.location = p
            o.keyframe_insert("location", frame=f)
            o["dd_brasa"] = forca * max(0.22, 1.0 - (f - 1269) / 55.0) * (0.8 + 0.2 * T.ruido(f * 2.0, sem))
            o.keyframe_insert('["dd_brasa"]', frame=f)
    # as luzes do fogo: seguem o tremor até o chute, um clarão no chute, e a principal vai com o miolo das brasas
    for f in range(1241, 1312):
        i = TF._curva(TF.INTENSIDADE, f)
        t, t2 = TF._tremula(f), TF._tremula2(f)
        if f <= 1268:
            k, k2 = 1.0, 1.0
            lugar = (fx + 0.025 * TF._ruido(f, 2.2), fy + 0.025 * TF._ruido(f, 5.5), fz + 0.22 + 0.08 * i)
        else:
            u = (f - 1269) / 40.0
            k = (1.7 if f <= 1271 else 1.0) * max(0.0, 1.0 - u) ** 1.4
            k2 = 1.6 if f <= 1271 else 0.0
            cx = sum(v[1][0] for v in voo) / len(voo)
            cy = sum(v[1][1] for v in voo) / len(voo)
            lugar = (cx, cy, fz + 0.12)
        if f > 1309:
            k = k2 = 0.0
        luz.data.energy = 125.0 * i * t * k
        luz2.data.energy = 65.0 * i * t2 * k2
        luzb.data.energy = 16.0 * (0.9 + 0.1 * t) * (k if f > 1268 else 1.0)
        for d in (luz.data, luz2.data, luzb.data):
            d.keyframe_insert("energy", frame=f)
        luz.location = lugar
        luz.keyframe_insert("location", frame=f)
        chama["dd_fogo"] = i * (0.6 * t + 0.4 * t2) * (1.8 if 1269 <= f <= 1271 else 1.0)
        chama.keyframe_insert('["dd_fogo"]', frame=f)
    for o, faixa in ((chama, (1220, 1273)), (fumaca, (1220, 1290)), (brasas, (1220, 1268))):
        _vis(o, [faixa])
    for f, s in ((1268, 1.0), (1270, 1.35), (1273, 0.2)):
        chama.scale = (0.44 * s, 0.44 * s, 0.8 * (2.0 - s if s > 1 else s))
        chama.keyframe_insert("scale", frame=f)
    # as fagulhas do chute: riscos rápidos para o noroeste e para cima
    mf = _mat("DD_fagulha_chute", (1, 0.5, 0.1), 0.5, 0.0, (1.0, 0.45, 0.1), 60.0)
    for k in range(18):
        o = T.caixa(f"DD_fagulha_chute_{k}", (0.004, 0.004, 0.004), col, mf)
        p = [fx + rng.uniform(-0.1, 0.1), fy + rng.uniform(-0.1, 0.1), fz + 0.1]
        vel = [-0.7 * rng.uniform(2, 6) + rng.uniform(-1.5, 1.5), 0.7 * rng.uniform(2, 6) + rng.uniform(-1.5, 1.5), rng.uniform(1.5, 4.5)]
        vida = rng.randint(6, 16)
        for f in range(1269, 1269 + vida + 1):
            o.location = [p[0] + vel[0] * (f - 1269) / 24, p[1] + vel[1] * (f - 1269) / 24,
                          p[2] + vel[2] * (f - 1269) / 24 - 4.9 * ((f - 1269) / 24) ** 2]
            o.keyframe_insert("location", frame=f)
        _vis(o, [(1269, 1269 + vida)])
    # a lenha esfria
    for nome, (o, *_r) in pecas.items():
        for f, v in ((1241, 0.26), (1269, 0.4), (1300, 0.14)):
            o["dd_brasa"] = v
            o.keyframe_insert('["dd_brasa"]', frame=f)


def perna_do_chute(col, cam_corpo):
    """A perna direita da 1ª pessoa (a coxa, a canela, a bota e a joelheira do soldado, a pele dele): presa ao quadril, um vazio
    filho do 'corpo' (que segue a câmera só no lugar e no rumo); o chute varre da direita para a esquerda (1262 a 1272)."""
    bpy = T._bpy()
    import soldado as SD
    rgb, asp, rede = SD.textura(11)
    mat = SD._material("DD_perna_pele", SD._imagem("DD_perna_pele", rgb), SD._imagem("DD_perna_aspereza", asp, nao_cor=True))
    PX = SD.PX
    quadril = bpy.data.objects.new("DD_quadril_p26", None)
    col.objects.link(quadril)
    quadril.parent = cam_corpo
    quadril.location = (0.12, -0.04, -0.80)
    joelho = bpy.data.objects.new("DD_joelho_p26", None)
    col.objects.link(joelho)
    joelho.parent = quadril
    joelho.location = (0, 0, -6 * PX)
    partes = {n: (o, c) for n, o, c, _t, _tp in SD.PARTES}
    for nome, pai, pecas, dz in (("coxa", quadril, ["coxa_d"], 12), ("canela", joelho, ["canela_d", "bota_d", "joelheira_d"], 6)):
        ob = SD._malha(f"DD_perna_{nome}", [(n, partes[n][0], partes[n][1]) for n in pecas], rede, mat)
        col.objects.link(ob)
        ob.vertex_groups.clear()
        for v in ob.data.vertices:
            v.co.x += 2 * PX
            v.co.z -= dz * PX
        ob.parent = pai
        ob.rotation_euler = (0, 0, math.pi)
        _vis(ob, [(1259, 1274)])
    for f, (qx, qz, jx) in ((1259, (-25, -30, 70)), (1263, (-10, -32, 85)), (1266, (35, -10, 40)), (1269, (68, 22, 8)),
                            (1271, (58, 36, 12)), (1274, (10, 20, 40))):
        quadril.rotation_euler = (math.radians(qx), 0, math.radians(qz))
        quadril.keyframe_insert("rotation_euler", frame=f)
        joelho.rotation_euler = (math.radians(-jx), 0, 0)
        joelho.keyframe_insert("rotation_euler", frame=f)


# ---------------------------------------------------------------------------------------- a física (os corpos rígidos, assada em chaves)
def _rb(ob, tipo="ACTIVE", massa=1.0, forma="CONVEX_HULL", atrito=0.6, quique=0.08, cinematico=False):
    bpy = T._bpy()
    with bpy.context.temp_override(object=ob, active_object=ob, selected_objects=[ob], selected_editable_objects=[ob]):
        bpy.ops.rigidbody.object_add(type=tipo)
    r = ob.rigid_body
    r.collision_shape = forma
    r.mass, r.friction, r.restitution = massa, atrito, quique
    r.use_margin, r.collision_margin = True, 0.004
    r.linear_damping, r.angular_damping = 0.08, 0.3
    r.kinematic = cinematico
    return r


def _colisor(col, nome, x0, z0, x1, z1, y0, y1):
    """Um colisor parado (invisível) na caixa do jogo [x0, x1] x [z0, z1] x [y0, y1]."""
    o = T.caixa(nome, (x1 - x0, z1 - z0, y1 - y0), col)
    o.location = b(((x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2))
    o.hide_render = True
    o.display_type = "WIRE"
    _rb(o, "PASSIVE", forma="BOX", atrito=0.7)
    return o


def _chave_matriz(ob, f, M, ant=None):
    ob.matrix_world = M
    e = M.to_euler("XYZ", ant) if ant is not None else M.to_euler("XYZ")
    ob.rotation_euler = e
    ob.keyframe_insert("location", frame=f)
    ob.keyframe_insert("rotation_euler", frame=f)
    return e


def _cinematico(ob, chaves, solta):
    """O móvel levado pela mão (cinemático) pelas chaves [(quadro, matriz)], solto (dinâmico) no quadro 'solta': o Bullet guarda a
    velocidade do último passo cinemático, e ele segue voando."""
    ant = None
    for f, M in chaves:
        ant = _chave_matriz(ob, f, M, ant)
    ob.rigid_body.kinematic = True
    ob.rigid_body.keyframe_insert("kinematic", frame=chaves[0][0])
    ob.rigid_body.keyframe_insert("kinematic", frame=solta - 1)
    ob.rigid_body.kinematic = False
    ob.rigid_body.keyframe_insert("kinematic", frame=solta)
    for fc in T.curvas_de(ob.animation_data):
        if "kinematic" in fc.data_path:
            for kp in fc.keyframe_points:
                kp.interpolation = "CONSTANT"


def _tirar_curvas(ob, caminhos):
    ad = ob.animation_data
    if not ad or not ad.action:
        return
    act = ad.action
    try:
        lst = act.fcurves
        for fc in [fc for fc in lst if fc.data_path in caminhos]:
            lst.remove(fc)
        return
    except AttributeError:
        pass
    for layer in act.layers:
        for strip in layer.strips:
            for bag in strip.channelbags:
                for fc in [fc for fc in bag.fcurves if fc.data_path in caminhos]:
                    bag.fcurves.remove(fc)


def _palheta(cc, nome, tam, chaves, colisao):
    """A mão (ou o pé) na física: uma caixa cinemática invisível pelas chaves [(quadro, lugar no Blender)]."""
    o = T.caixa(nome, tam, cc)
    o.hide_render = True
    _rb(o, "ACTIVE", forma="BOX", atrito=0.9)
    o.rigid_body.kinematic = True
    o.rigid_body.collision_collections = colisao
    for f, p in chaves:
        o.location = p
        o.keyframe_insert("location", frame=f)
    return o


def _girar_em(M, ponto, eixo, graus, desloca=(0, 0, 0)):
    from mathutils import Matrix, Vector
    p = Vector(ponto)
    return Matrix.Translation(Vector(desloca)) @ Matrix.Translation(p) @ Matrix.Rotation(math.radians(graus), 4, eixo) @ \
        Matrix.Translation(-p) @ M


def arquivo_cai(arq, f_puxa=1329, f_solta=1336):
    """O arquivo de aço tomba para o corredor (o norte, +Y), girando na quina de baixo da frente (23/10/2026, o lote 4b). O modelo do
    jogo é quase um cubo (0,75 x 0,94 x 0,86 m: o ponto de tombar a ~42,6 graus): no Bullet a mão nunca o passava desse ponto. Aqui a
    MÃO o puxa até 5 graus além do ponto (um tranco que desacelera, f_puxa a f_solta) e a GRAVIDADE faz o resto, integrada quadro a
    quadro (a caixa girando na quina: θ'' = 3g/(2D) sen(θ - θc), D a diagonal); ele bate de cara no chão, quica ~6 graus e assenta;
    um giro de ~9 graus em volta da vertical durante a queda (o puxão vem de lado). Do corredor (1 m) ele toma ~0,8 m deitado."""
    bpy = T._bpy()
    from mathutils import Matrix, Vector
    bpy.context.view_layer.update()
    arq.rotation_mode = "XYZ"
    M0 = arq.matrix_world.copy()
    bb = [M0 @ Vector(c) for c in arq.bound_box]
    x0, x1 = min(v.x for v in bb), max(v.x for v in bb)
    y0, y1 = min(v.y for v in bb), max(v.y for v in bb)
    z0, z1 = min(v.z for v in bb), max(v.z for v in bb)
    h, d = z1 - z0, y1 - y0
    piv = Vector(((x0 + x1) / 2, y1, z0))
    tc = math.atan2(d, h)
    D = math.hypot(h, d)
    k = 3 * 9.81 / (2 * D)
    t1 = tc + math.radians(5.0)
    n = f_solta - f_puxa
    ang = {}
    for f in range(f_puxa, f_solta + 1):                    # o tranco: rápido no começo, desacelerando (1,2u - 0,2u²)
        u = (f - f_puxa) / n
        ang[f] = t1 * (1.2 * u - 0.2 * u * u)
    w = t1 * 0.8 / (n / T.FPS)                              # a velocidade com que a mão o larga (rad/s)
    th, f, sub, quicou = t1, f_solta, 24, 0
    dt = 1.0 / T.FPS / sub
    while f < f_solta + 40:
        for _ in range(sub):
            w += k * math.sin(th - tc) * dt
            th += w * dt
            if th >= math.pi / 2:                           # bate de cara no chão: devolve um pouco (o aço pesado quica pouco)
                th = math.pi / 2
                w = -w * (0.22 if quicou == 0 else 0.12)
                quicou += 1
                if quicou > 2:
                    w = 0.0
        f += 1
        ang[f] = th
        if quicou > 2 or (quicou and abs(w) < 0.05 and th > math.pi / 2 - 0.002):
            break
    f_fim = max(ang)
    ant = None
    print("ARQUIVO", "h %.2f d %.2f" % (h, d), "tombar %.1f graus" % math.degrees(tc), "solta %d" % f_solta, "deita %d" % f_fim,
          flush=True)
    for f in range(f_puxa - 1, f_fim + 1):
        a = ang.get(f, 0.0)
        giro = math.radians(9.0) * T.suave((f - f_puxa) / max(1, f_fim - f_puxa))
        M = (Matrix.Translation(piv) @ Matrix.Rotation(giro, 4, "Z") @ Matrix.Rotation(-a, 4, "X") @ Matrix.Translation(-piv) @ M0)
        ant = _chave_matriz(arq, f, M, ant)
    return f_fim


def mesa_tomba(mesa, gravado, f_solta=1377, f_bate=1401, f_fim=1440):
    """(o lote 5c, 24/10/2026) A MESA 2 tomba no corredor no começo do 28 (o roteiro: "os móveis caindo no corredor"; no 4b o Bullet
    a deixava DE PÉ na faixa livre e o 28 não tinha nada caindo). O puxão do 27 (solta no 1376) a levanta na quina de baixo do OESTE;
    ela sobe freando, passa do ponto de tombar devagar (balança na quina) e a gravidade a deita no corredor, para o oeste (ao norte
    está a fachada, colada), integrada quadro a quadro como o arquivo (a caixa girando na quina: θ'' = 3g/(2D) sen(θ - θc)); a força
    do puxão é a que a faz bater no chão no quadro 'f_bate' (a busca abaixo); quica e assenta. Deitada de lado, ela toma x -2753,4 a
    -2752,2 da faixa livre (por cima dos papéis do chão). O 27 não a vê depois do 1376 (ele olha para a frente)."""
    from mathutils import Matrix, Vector
    M0 = dict(gravado[mesa.name])[f_solta]
    bb = [M0 @ Vector(c) for c in mesa.bound_box]
    x0, x1 = min(v.x for v in bb), max(v.x for v in bb)
    y0, y1 = min(v.y for v in bb), max(v.y for v in bb)
    z0, z1 = min(v.z for v in bb), max(v.z for v in bb)
    h, w = z1 - z0, x1 - x0
    piv = Vector((x0, (y0 + y1) / 2, z0))
    tc = math.atan2(w, h)
    k = 3 * 9.81 / (2 * math.hypot(w, h))

    def cai(w0):
        ang, th, om, f, quicou, bate = {f_solta: 0.0}, 0.0, w0, f_solta, 0, None
        sub = 24
        dt = 1.0 / T.FPS / sub
        while f < f_solta + 70:
            for _ in range(sub):
                om += k * math.sin(th - tc) * dt
                th += om * dt
                if th <= 0.0:                                 # voltou (o puxão fraco): não tomba
                    return None, None
                if th >= math.pi / 2:                         # bate de lado no chão: devolve pouco
                    th = math.pi / 2
                    bate = bate or f + 1
                    om = -om * (0.25 if quicou == 0 else 0.12)
                    quicou += 1
                    if quicou > 2:
                        om = 0.0
            f += 1
            ang[f] = th
            if quicou > 2 or (quicou and abs(om) < 0.05 and th > math.pi / 2 - 0.002):
                return ang, bate
        return ang, bate

    melhor = None
    for i in range(2000):                                     # a força do puxão que a faz bater em f_bate
        ang, bate = cai(1.5 + 0.0005 * i)
        if bate is not None and (melhor is None or abs(bate - f_bate) < abs(melhor[1] - f_bate)):
            melhor = (ang, bate, 1.5 + 0.0005 * i)
    ang, bate, w0 = melhor
    f_ultimo = max(ang)
    print("MESA", "h %.2f w %.2f" % (h, w), "tombar %.1f graus" % math.degrees(tc), "puxão %.3f rad/s" % w0, "bate %d" % bate,
          "assenta %d" % f_ultimo, flush=True)
    ant = None                                                # a continuidade dos ângulos com as chaves assadas (o borrão)
    for f, M in gravado[mesa.name]:
        if f >= f_solta:
            break
        ant = M.to_euler("XYZ", ant) if ant is not None else M.to_euler("XYZ")
    for f in range(f_solta, f_fim + 1):
        a = ang.get(f, ang[f_ultimo]) if f <= f_ultimo else ang[f_ultimo]
        M = Matrix.Translation(piv) @ Matrix.Rotation(-a, 4, "Y") @ Matrix.Translation(-piv) @ M0
        ant = _chave_matriz(mesa, f, M, ant)
    return bate


def fisica(sc, col, sep, pecas):
    """A física do 26 ao 28: a lenha chutada (o chute é um colisor cinemático na bota), o arquivo puxado, as duas cadeiras jogadas,
    a mesa arrastada; o corpo dele é um colisor cinemático que segue o caminho. Simula do 1250 ao 1440 e ASSA em chaves (o cache
    gravado em quadros-chave): o render sai sempre igual."""
    bpy = T._bpy()
    from mathutils import Matrix, Vector
    import trailer03_fogueira as TF
    with bpy.context.temp_override(scene=sc):
        bpy.ops.rigidbody.world_add()
    w = sc.rigidbody_world
    w.substeps_per_frame, w.solver_iterations = 20, 30
    w.point_cache.frame_start, w.point_cache.frame_end = 1250, 1440
    cc = bpy.data.collections.new("DD_colisores")
    sc.collection.children.link(cc)
    # o mundo parado: o chão, a fachada norte, o núcleo, os pilares e a parede leste do núcleo (a sala)
    _colisor(cc, "DD_col_chao", -2762, -4615, -2733, -4601, 68.0, 69.0)
    _colisor(cc, "DD_col_fachada", -2762, -4616, -2733, -4614, 69.0, 72.0)
    _colisor(cc, "DD_col_nucleo_n", -2749, -4611, -2743, -4610, 69.0, 72.0)
    _colisor(cc, "DD_col_nucleo_l_n", -2744, -4610, -2743, -4609.9, 69.0, 72.0)
    _colisor(cc, "DD_col_nucleo_l_s", -2744, -4608, -2743, -4606, 69.0, 72.0)
    for x in (-2757, -2753, -2741, -2737):
        _colisor(cc, f"DD_col_pilar_{x}", x, -4611, x + 1, -4610, 69.0, 72.0)
    _colisor(cc, "DD_col_pilar_sala", -2741, -4607, -2740, -4606, 69.0, 72.0)
    # os móveis que ficam (passivos) e os que se mexem
    obs = bpy.data.objects
    for r in ("mesa_de_escritorio_3", "mesa_de_escritorio_4", "mesa_de_escritorio_5", "mesa_de_escritorio_6",
              "mesa_de_escritorio_7", "cadeira_giratoria_4", "cadeira_giratoria_6"):
        _rb(obs[sep[r]], "PASSIVE", forma="CONVEX_HULL")
    arq, c5, c3, mesa = (obs[sep[r]] for r in ("arquivo_de_aco_3", "cadeira_giratoria_5", "cadeira_giratoria_3", "mesa_de_escritorio_2"))
    bpy.context.view_layer.update()
    for o in (arq, c5, c3, mesa):
        bb = [o.matrix_world @ Vector(c) for c in o.bound_box]
        print("MOVEL", o.name, [round(min(v[i] for v in bb), 2) for i in range(3)], [round(max(v[i] for v in bb), 2) for i in range(3)],
              flush=True)
    for c in (c5, c3):
        _rb(c, massa=9.0, atrito=0.95, quique=0.12)
        c.rigid_body.linear_damping, c.rigid_body.angular_damping = 0.7, 0.8
    _rb(mesa, massa=34.0, atrito=0.55)
    # a lenha: cinemática (o desenho da fogueira) até o chute, depois dinâmica; a bota a varre
    lenha = [o for n, (o, _m, _c, le) in pecas.items() if le]
    for o in lenha:
        _rb(o, massa=0.35, forma="BOX", atrito=0.5, quique=0.2)
        o.rigid_body.kinematic = True
        o.rigid_body.keyframe_insert("kinematic", frame=1250)
        o.rigid_body.keyframe_insert("kinematic", frame=1266)
        o.rigid_body.kinematic = False
        o.rigid_body.keyframe_insert("kinematic", frame=1267)
        for fc in T.curvas_de(o.animation_data):
            if "kinematic" in fc.data_path:
                for kp in fc.keyframe_points:
                    kp.interpolation = "CONSTANT"
    fx, fy, fz = b(TF.FOGO)
    bota = T.caixa("DD_col_bota", (0.13, 0.30, 0.14), cc)
    bota.hide_render = True
    _rb(bota, "ACTIVE", forma="BOX")
    bota.rigid_body.kinematic = True
    for f, (dx, dy, dz) in ((1250, (0.9, -0.9, 0.6)), (1264, (0.55, -0.45, 0.35)), (1267, (0.22, -0.18, 0.12)),
                            (1269, (-0.12, 0.14, 0.10)), (1271, (-0.4, 0.45, 0.25)), (1276, (-0.5, 0.6, 1.2)), (1440, (-0.5, 0.6, 1.2))):
        bota.location = (fx + dx, fy + dy, fz + dz)
        bota.rotation_euler = (0, 0, math.radians(-45))
        bota.keyframe_insert("location", frame=f)
        bota.keyframe_insert("rotation_euler", frame=f)
    # o corpo dele (cinemático) pelo caminho
    corpo = T.caixa("DD_col_corpo", (0.42, 0.42, 1.7), cc)
    corpo.hide_render = True
    _rb(corpo, "ACTIVE", forma="BOX")
    corpo.rigid_body.kinematic = True
    for f in range(1250, 1441):
        if f < 1274:
            x, z = val(K26, f, 1), val(K26, f, 3)
        else:
            x, z = val(K_CORPO, f, 1), val(K_CORPO, f, 3)
        corpo.location = b((x, 69.0 + 0.86, z))
        corpo.keyframe_insert("location", frame=f)
    so1, so2, ambos = [True] + [False] * 19, [False, True] + [False] * 18, [True, True] + [False] * 18
    for o in bpy.data.objects:
        if o.rigid_body:
            o.rigid_body.collision_collections = ambos
    for o in lenha + [bota, c5, c3, mesa]:               # os móveis caem atrás dele: não esbarram no corpo (que já passou)
        o.rigid_body.collision_collections = so1
    corpo.rigid_body.collision_collections = so2
    # o ARQUIVO cai pela mão (a queda calculada no arquivo_cai, fora da física: ⛑ no Bullet ele nunca passava do ponto de tombar)
    arquivo_cai(arq)
    # a CADEIRA 5: erguida e jogada para trás (o leste), por cima do ombro direito; solta no 1351 (o arco segue no voo)
    bpy.context.view_layer.update()
    M5 = c5.matrix_world.copy()
    p5 = M5.translation.copy()
    def leva(M, d, gx=0.0, gy=0.0, gz=0.0):
        R = Matrix.Rotation(math.radians(gz), 4, "Z") @ Matrix.Rotation(math.radians(gy), 4, "Y") @ Matrix.Rotation(math.radians(gx), 4, "X")
        t = M.translation.copy()
        return Matrix.Translation(t + Vector(d)) @ R @ Matrix.Translation(-t) @ M
    _cinematico(c5, [(1250, M5), (1345, M5), (1347, leva(M5, (-0.05, -0.05, 0.4), gy=-10)), (1349, leva(M5, (0.15, -0.08, 0.75), gy=-35, gz=20)),
                     (1350, leva(M5, (0.24, -0.09, 0.80), gy=-46, gz=26))], 1351)
    # a CADEIRA 3: um safanão de costas, sem olhar (1356 a 1359)
    M3 = c3.matrix_world.copy()
    _cinematico(c3, [(1250, M3), (1355, M3), (1357, leva(M3, (0.08, 0.0, 0.4), gx=15)), (1358, leva(M3, (0.16, -0.03, 0.5), gx=26, gz=-20))],
                1359)
    # a MESA 2: puxada pela quina para o corredor (desliza, gira e levanta de um lado), solta inclinada para tombar no corredor
    Mm = mesa.matrix_world.copy()
    bb = [Mm @ Vector(c) for c in mesa.bound_box]
    canto = (min(v.x for v in bb), min(v.y for v in bb), min(v.z for v in bb))
    meio = (sum(v.x for v in bb) / 8, sum(v.y for v in bb) / 8, min(v.z for v in bb))
    def mesa_em(dx, dy, giro, incl):
        M = Matrix.Translation(Vector((dx, dy, 0))) @ _girar_em(Mm, meio, "Z", giro)
        bb2 = [M @ Vector(c) for c in mesa.bound_box]
        return _girar_em(M, (0, max(v.y for v in bb2), min(v.z for v in bb2)), "X", -incl)
    # (⛑ inclinada a 51 graus ela atravessava a fachada e explodia: a mesa tem 1,19 m e o corredor livre 1 m) a palheta a puxa para o
    # corredor, girando pela quina de oeste
    ys = min(v.y for v in bb)
    _palheta(cc, "DD_col_mao_mesa", (0.35, 0.06, 0.5), [(1250, (meio[0] + 0.15, ys - 0.05, 4.45)), (1367, (meio[0] + 0.15, ys - 0.05, 4.45)),
                                                       (1370, (meio[0] + 0.1, ys + 0.3, 4.45)), (1373, (meio[0] - 0.05, ys + 0.75, 4.45)),
                                                       (1375, (meio[0] - 0.1, ys + 0.85, 5.6)), (1440, (meio[0] - 0.1, ys + 0.85, 6.6))], so1)
    # simula e assa: grava a matriz de cada quadro, tira os corpos rígidos e escreve as chaves
    moveis = [c5, c3, mesa] + lenha
    gravado = {o.name: [] for o in moveis}
    for f in range(1250, 1441):
        sc.frame_set(f)
        for o in moveis:
            gravado[o.name].append((f, o.matrix_world.copy()))
    for o in moveis:
        print("FISICA", o.name, "fim", [round(v, 2) for v in gravado[o.name][-1][1].translation], flush=True)
    with bpy.context.temp_override(scene=sc):
        bpy.ops.rigidbody.world_remove()
    for o in list(cc.objects):
        bpy.data.objects.remove(o, do_unlink=True)
    for o in moveis:
        _tirar_curvas(o, ("location", "rotation_euler", "rigid_body.kinematic", "scale"))
        o.rotation_mode = "XYZ"
        ant = None
        for f, M in gravado[o.name]:
            ant = _chave_matriz(o, f, M, ant)
    # (o lote 5c) a mesa, que o Bullet deixava de pé, tomba no começo do 28 (as chaves do 1377 em diante são da queda)
    mesa_tomba(mesa, gravado)
    return gravado


# ---------------------------------------------------------------------------------------- a porta de aço (30)
def _np():
    import numpy as np
    return np


def _suave2(rng, h, w, passo):
    np = _np()
    g = rng.random((h // passo + 2, w // passo + 2))
    yy, xx = np.mgrid[0:h, 0:w] / passo
    y0, x0 = yy.astype(int), xx.astype(int)
    fy, fx = yy - y0, xx - x0
    return (g[y0, x0] * (1 - fx) * (1 - fy) + g[y0, x0 + 1] * fx * (1 - fy) + g[y0 + 1, x0] * (1 - fx) * fy + g[y0 + 1, x0 + 1] * fx * fy)


DOIS = ["01110", "10001", "00001", "00010", "00100", "01000", "11111"]


def textura_aco(semente, w=96, h=192, numero=True):
    """O aço pintado e velho (por código): a tinta verde-acinzentada, as lascas no metal nu, a ferrugem com o halo e os escorridos, a
    sujeira embaixo, a costura da borda e o "2" do andar em estêncil gasto. Devolve a cor, a aspereza, o metal e o relevo."""
    np = _np()
    rng = np.random.default_rng(semente)
    base = np.array([58, 68, 62], np.float32)
    v = 0.88 + 0.22 * _suave2(rng, h, w, 24) + 0.06 * _suave2(rng, h, w, 4)
    cor = base[None, None, :] * v[..., None]
    yy, xx = np.mgrid[0:h, 0:w]
    borda = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    lasca = (_suave2(rng, h, w, 6) + 0.35 * (borda < 5) + 0.25 * (yy > h * 0.82)) > 1.02
    lasca |= rng.random((h, w)) > 0.996
    halo = np.zeros((h, w), bool)
    for dy in (-1, 0, 1):
        for dx in (-1, 0, 1):
            halo |= np.roll(np.roll(lasca, dy, 0), dx, 1)
    ferr = np.array([112, 54, 26], np.float32)
    cor[halo & ~lasca] = cor[halo & ~lasca] * 0.5 + ferr * 0.5
    nu = lasca & (rng.random((h, w)) > 0.45)
    cor[lasca] = ferr * (0.7 + 0.3 * rng.random((int(lasca.sum()), 1)))
    cor[nu] = np.array([118, 116, 110], np.float32)
    for _ in range(9):                                       # os escorridos de ferrugem
        x, y0 = rng.integers(3, w - 3), rng.integers(0, h // 3)
        comp = rng.integers(h // 5, h // 2)
        for y in range(y0, min(h, y0 + comp)):
            a = 0.55 * (1 - (y - y0) / comp)
            cor[y, x] = cor[y, x] * (1 - a) + ferr * a
    suj = np.clip((yy - h * 0.7) / (h * 0.3), 0, 1)[..., None]
    cor = cor * (1 - 0.45 * suj) + np.array([60, 48, 36], np.float32) * 0.45 * suj
    cor[borda < 2] *= 0.7
    if numero:                                                # o "2" do andar, em estêncil
        e = 5
        x0, y0 = w // 2 - 2 * e - e // 2, int(h * 0.2)
        for j, linha in enumerate(DOIS):
            for i, c in enumerate(linha):
                if c == "1":
                    m = rng.random((e, e)) > 0.18
                    bloco = cor[y0 + j * e:y0 + (j + 1) * e, x0 + i * e:x0 + (i + 1) * e]
                    bloco[m] = np.array([176, 172, 156], np.float32)
    asp = np.where(lasca, np.where(nu, 90, 230), 130 + 30 * _suave2(rng, h, w, 8)).astype(np.uint8)
    asp[halo & ~lasca] = 200
    metal = np.where(nu, 230, 0).astype(np.uint8)
    relevo = np.where(lasca, 0, 255).astype(np.uint8)
    return np.clip(cor, 0, 255).astype(np.uint8), asp, metal, relevo


def mat_aco(nome, semente, numero=True):
    rgb, asp, metal, relevo = textura_aco(semente, numero=numero)
    m, nt = T.mat_novo(nome)
    out = T.no(nt, "ShaderNodeOutputMaterial", 600, 0)
    bs = T.no(nt, "ShaderNodeBsdfPrincipled", 300, 0)
    uv = T.no(nt, "ShaderNodeUVMap", -700, 0)
    ims = {}
    for k, (dado, nc) in {"cor": (rgb, False), "asp": (asp, True), "metal": (metal, True), "relevo": (relevo, True)}.items():
        t = T.no(nt, "ShaderNodeTexImage", -400, {"cor": 300, "asp": 0, "metal": -250, "relevo": -500}[k])
        t.image = T.imagem(f"{nome}_{k}", dado, nao_cor=nc)
        t.interpolation = "Linear"
        nt.links.new(uv.outputs["UV"], t.inputs["Vector"])
        ims[k] = t
    nt.links.new(ims["cor"].outputs["Color"], bs.inputs["Base Color"])
    nt.links.new(ims["asp"].outputs["Color"], bs.inputs["Roughness"])
    nt.links.new(ims["metal"].outputs["Color"], bs.inputs["Metallic"])
    bump = T.no(nt, "ShaderNodeBump", 0, -500)
    bump.inputs["Strength"].default_value = 0.35
    bump.inputs["Distance"].default_value = 0.0015
    nt.links.new(ims["relevo"].outputs["Color"], bump.inputs["Height"])
    nt.links.new(bump.outputs["Normal"], bs.inputs["Normal"])
    nt.links.new(bs.outputs[0], out.inputs["Surface"])
    return m


def _chapa(nome, larg, alt, esp, nu, nv, col, mat):
    """A chapa em grade (para a deformação): y de -larg a 0 (a dobradiça em y 0), z de 0 a alt, x de -esp/2 a esp/2; a UV na face."""
    bpy = T._bpy()
    vs, fs, uvs = [], [], []
    for lado, x in ((0, esp / 2), (1, -esp / 2)):
        for j in range(nv + 1):
            for i in range(nu + 1):
                vs.append((x, -larg * i / nu, alt * j / nv))
                uvs.append((i / nu, j / nv))
    n1 = (nu + 1) * (nv + 1)
    ix = lambda lado, i, j: lado * n1 + j * (nu + 1) + i  # noqa: E731
    for j in range(nv):
        for i in range(nu):
            fs.append((ix(0, i, j), ix(0, i + 1, j), ix(0, i + 1, j + 1), ix(0, i, j + 1)))
            fs.append((ix(1, i, j), ix(1, i, j + 1), ix(1, i + 1, j + 1), ix(1, i + 1, j)))
    for i in range(nu):
        fs.append((ix(0, i, 0), ix(1, i, 0), ix(1, i + 1, 0), ix(0, i + 1, 0)))
        fs.append((ix(0, i, nv), ix(0, i + 1, nv), ix(1, i + 1, nv), ix(1, i, nv)))
    for j in range(nv):
        fs.append((ix(0, 0, j), ix(0, 0, j + 1), ix(1, 0, j + 1), ix(1, 0, j)))
        fs.append((ix(0, nu, j), ix(1, nu, j), ix(1, nu, j + 1), ix(0, nu, j + 1)))
    me = bpy.data.meshes.new(nome)
    me.from_pydata(vs, [], fs)
    camada = me.uv_layers.new(name="UVMap")
    for poly in me.polygons:
        for li in poly.loop_indices:
            camada.data[li].uv = uvs[me.loops[li].vertex_index]
    me.materials.append(mat)
    for p in me.polygons:
        p.use_smooth = True
    ob = bpy.data.objects.new(nome, me)
    col.objects.link(ob)
    return ob


def porta_de_aco(col):
    """A porta de aço NOSSA no vão oeste do núcleo (x -2749, z -4610 a -4608, y 69 a 71): o batente, o painel fixo da metade norte e a
    folha da metade sul, que abre para DENTRO do núcleo (a dobradiça no meio do vão, z -4609), com a barra antipânico; as chaves de
    forma 'golpe_1' e 'golpe_2' (a chapa empurrada para dentro pelos golpes de fora, a quina de cima da borda solta entortada)."""
    bpy = T._bpy()
    from mathutils import Vector
    m_folha, m_painel = mat_aco("DD_aco_folha", 41), mat_aco("DD_aco_painel", 43, numero=False)
    m_bat = _mat("DD_aco_batente", (0.045, 0.05, 0.047), 0.5, 0.6)
    xp = -2748.5
    for nome, (x0, z0, x1, z1, y0, y1) in (("DD_batente_s", (xp - 0.06, -4608.05, xp + 0.06, -4608.0, 69.0, 71.0)),
                                            ("DD_batente_n", (xp - 0.06, -4610.0, xp + 0.06, -4609.95, 69.0, 71.0)),
                                            ("DD_batente_cima", (xp - 0.06, -4610.0, xp + 0.06, -4608.0, 70.95, 71.0)),
                                            ("DD_batente_meio", (xp - 0.035, -4609.012, xp + 0.035, -4608.995, 69.0, 70.95))):
        o = T.caixa(nome, (x1 - x0, z1 - z0, y1 - y0), col, m_bat)
        o.location = b(((x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2))
    painel = _chapa("DD_porta_aco_painel", 0.935, 1.94, 0.045, 1, 1, col, m_painel)
    painel.location = b((xp, 69.005, -4609.97))
    painel.rotation_euler = (0, 0, math.pi)
    dob = bpy.data.objects.new("DD_porta_aco_dobradica", None)
    col.objects.link(dob)
    dob.location = b((xp, 69.005, -4609.0))
    folha = _chapa("DD_porta_aco_folha", 0.935, 1.94, 0.045, 22, 44, col, m_folha)
    folha.parent = dob
    folha.location = (0, -0.008, 0)
    barra = T.caixas("DD_porta_aco_barra", [((0.06, -0.47, 1.0), (0.03, 0.78, 0.045)), ((0.035, -0.1, 1.0), (0.05, 0.05, 0.08)),
                                            ((0.035, -0.84, 1.0), (0.05, 0.05, 0.08))], col, _mat("DD_aco_barra", (0.32, 0.31, 0.29), 0.3, 1.0))
    barra.parent = dob
    for k, z in enumerate((0.25, 1.0, 1.75)):
        o = T.caixa(f"DD_porta_aco_dobradica_{k}", (0.06, 0.03, 0.12), col, m_bat)
        o.parent = dob
        o.location = (0, 0.005, z)
    # as chaves de forma (no espaço da folha: x para dentro do núcleo; y de 0 (a dobradiça) a -0,935 (a borda solta); z de 0 a 1,94)
    folha.shape_key_add(name="Basis")
    for nome, centro, prof, raio in (("golpe_1", (-0.45, 1.22), 0.075, 0.14), ("golpe_2", (-0.62, 0.86), 0.10, 0.12)):
        kb = folha.shape_key_add(name=nome, from_mix=False)
        for i, v in enumerate(folha.data.vertices):
            y, z = v.co.y, v.co.z
            r2 = (y - centro[0]) ** 2 + (z - centro[1]) ** 2
            d = prof * math.exp(-r2 / (2 * raio * raio)) + 0.3 * prof * math.exp(-r2 / (2 * 0.38 * 0.38))
            d += 0.012 * math.sin(math.pi * -y / 0.935) * math.sin(math.pi * z / 1.94)
            if nome == "golpe_2":                               # a quina de cima da borda solta entorta para dentro
                d += 0.13 * max(0.0, (-y - 0.45) / 0.49) ** 2 * max(0.0, (z - 1.1) / 0.84) ** 2
            kb.data[i].co = v.co + Vector((d, 0, 0))
    return dob, folha


# ---------------------------------------------------------------------------------------- a porta de vidro do saguão (34)
def porta_de_vidro(col):
    """A fachada leste do térreo (x -2733, z -4610 a -4608; cinema: o vão está aberto): o caixilho de alumínio escuro, as duas folhas
    de vidro que abrem para fora (a do norte estoura no 1639: abre num tranco e o vidro se parte em 20 cacos) e a bandeira de cima."""
    bpy = T._bpy()
    rng = random.Random(34)
    alu = _mat("DD_aluminio", (0.05, 0.045, 0.04), 0.4, 1.0)
    vid, nt = T.mat_novo("DD_vidro_saguao")
    out = T.no(nt, "ShaderNodeOutputMaterial", 400, 0)
    bs = T.no(nt, "ShaderNodeBsdfPrincipled", 100, 0)
    bs.inputs["Base Color"].default_value = (0.75, 0.8, 0.78, 1)
    bs.inputs["Roughness"].default_value = 0.08
    bs.inputs["Transmission Weight"].default_value = 0.9
    bs.inputs["Alpha"].default_value = 0.35
    nt.links.new(bs.outputs[0], out.inputs["Surface"])
    xp = -2732.6
    for nome, (z0, z1, y0, y1) in (("n", (-4610.0, -4609.94, 65.0, 68.0)), ("s", (-4608.06, -4608.0, 65.0, 68.0)),
                                    ("travessa", (-4610.0, -4608.0, 67.2, 67.27)), ("topo", (-4610.0, -4608.0, 67.94, 68.0))):
        o = T.caixa(f"DD_caixilho_{nome}", (0.08, z1 - z0, y1 - y0), col, alu)
        o.location = b((xp, (y0 + y1) / 2, (z0 + z1) / 2))
    band = T.caixa("DD_bandeira", (0.01, 2.0, 0.67), col, vid)
    band.location = b((xp, 67.6, -4609.0))
    folhas = {}
    for lado, zh, sinal in (("n", -4609.94, 1), ("s", -4608.06, -1)):
        dob = bpy.data.objects.new(f"DD_saguao_dobradica_{lado}", None)
        col.objects.link(dob)
        dob.location = b((xp, 65.0, zh))
        perfil = T.caixas(f"DD_saguao_folha_{lado}", [((0, -sinal * 0.04, 1.1), (0.05, 0.06, 2.2)), ((0, -sinal * 0.91, 1.1), (0.05, 0.06, 2.2)),
                                                       ((0, -sinal * 0.475, 0.05), (0.05, 0.93, 0.1)), ((0, -sinal * 0.475, 2.17), (0.05, 0.93, 0.06)),
                                                       ((0.04, -sinal * 0.78, 1.05), (0.03, 0.03, 0.5))], col, alu)
        perfil.parent = dob
        vidro = T.caixa(f"DD_saguao_vidro_{lado}", (0.008, 0.81, 2.0), col, vid)
        vidro.parent = dob
        vidro.location = (0, -sinal * 0.475, 1.1)
        folhas[lado] = (dob, vidro, sinal)
    dob, vidro, sinal = folhas["n"]
    for f, a in ((1600, 0), (1638, 0), (1640, 78), (1641, 104), (1643, 92), (1646, 98), (1652, 95)):
        dob.rotation_euler = (0, 0, math.radians(-sinal * a))
        dob.keyframe_insert("rotation_euler", frame=f)
    _vis(vidro, [(1220, 1638)])
    # os cacos: a placa partida em 4 x 5 pedaços tortos, que voam para fora (o leste) e caem na calçada (y 65)
    import bpy as _b  # noqa: F401
    cx, cy, cz = b((xp, 66.1, -4609.475))
    for i in range(4):
        for j in range(5):
            w, h = 0.81 / 4 * rng.uniform(0.7, 1.15), 2.0 / 5 * rng.uniform(0.6, 1.1)
            o = T.caixa(f"DD_caco_{i}_{j}", (0.008, w, h), col, vid)
            p = [cx + 0.02, cy + (i - 1.5) * 0.2, cz + (j - 2) * 0.4]
            vel = [rng.uniform(1.5, 4.0), rng.uniform(-0.8, 0.8), rng.uniform(-0.2, 1.4)]
            giro = [rng.uniform(-14, 14) for _ in range(3)]
            rot = [0.0, 0.0, 0.0]
            for f in range(1638, 1663):
                if f > 1639:
                    for _ in range(4):
                        vel[2] -= 9.81 / 96
                        for k in range(3):
                            p[k] += vel[k] / 96
                            rot[k] += giro[k] / 96
                        if p[2] < 0.01:
                            p[2], vel = 0.01, [vel[0] * 0.3, vel[1] * 0.3, 0.0]
                            giro = [g * 0.2 for g in giro]
                o.location = p
                o.rotation_euler = rot
                o.keyframe_insert("location", frame=f)
                o.keyframe_insert("rotation_euler", frame=f)
            _vis(o, [(1639, 1730)])
    return folhas


# ---------------------------------------------------------------------------------------- o soldado e a criatura
def soldado_corpo(col, nome="DD_soldado"):
    """O soldado inteiro (o lab/video/soldado.py) com a lanterna acesa na mão esquerda (a luz presa ao osso, na lente)."""
    import soldado as SD
    from mathutils import Matrix
    arm = SD.criar(col, nome=nome)
    SD.itens(arm, lanterna=True, pe_de_cabra=False)
    osso = arm.data.bones["mao_e"]
    pai = arm.matrix_world @ osso.matrix_local @ Matrix.Translation((0, osso.length, 0))
    luzes = T.lanterna(col, arm, nome, 90.0, 20.0, lugar=(0, 0, 0), giro=(0, 0, 0), osso="mao_e")
    for l in luzes:
        l.matrix_parent_inverse = Matrix.Identity(4)
        l.matrix_basis = pai.inverted() @ Matrix.Translation((6 * SD.PX, 0.0, 5.9 * SD.PX))
    return arm, luzes


def soldado_correndo(arm, K, f0, f1, braco_lanterna=True):
    import soldado as SD
    corpo_no_caminho(arm, K, f0, f1)
    SD.ciclo(arm, "correr", f0, f1)
    if braco_lanterna:                     # a lanterna apontada para a frente (o braço esquerdo firme)
        for pb in ("braco_e", "antebraco_e"):
            pass


def criatura_corpo(col, nome, forma="c"):
    import criatura as CR
    arm = CR.criar(col, nome=nome)
    CR.forma(arm, forma)
    CR.visao_noturna(arm, True)
    arm.animation_data_create()
    arm.animation_data.action = T._bpy().data.actions.new(nome + "_acao")
    return arm


def criatura_rastejando(arm, pontos, f0, f1, teto=False, passo_px=None):
    """A criatura pelo caminho [(quadro, x, y da raiz, z)] (o jogo) no rastejar (ou no teto, de cabeça para baixo: 180 graus em Y), a
    fase da volta pelo chão percorrido (o apoio não escorrega: uma volta = 2S px)."""
    import criatura as CR
    S = CR.S if passo_px is None else passo_px
    CR.S = S
    dist, ant = 0.0, None
    for f in range(f0, f1 + 1):
        x, y, z = (_hermite([(p[0], p[i]) for p in pontos], f) for i in (1, 2, 3))
        xn, zn = (_hermite([(p[0], p[i]) for p in pontos], f + 1) for i in (1, 3))
        if ant:
            dist += math.hypot(x - ant[0], z - ant[1])
        ant = (x, z)
        ru = math.degrees(math.atan2(xn - x, -(zn - z)))
        arm.location = b((x, y, z))
        arm.rotation_euler = (0.0, math.pi if teto else 0.0, math.radians(180.0 - ru))
        arm.keyframe_insert("location", frame=f)
        arm.keyframe_insert("rotation_euler", frame=f)
        u = (dist / (2 * S * CR.PX)) % 1.0
        CR.pose(arm, CR.p_teto(u) if teto else CR.p_rastejar(u), f)
    CR.S = 4.0


# ======================================================================================== a montagem da torre (26 a 34)
def montar_predio():
    global LOC
    LOC = "predio"
    bpy = T._bpy()
    import blender_mundo as BM
    import braco as BR
    import criatura as CR
    import trailer03_fogueira as TF
    from mathutils import Vector
    sc = bpy.context.scene
    sc.name = "DD_fuga_predio"
    for o in list(bpy.data.objects):
        bpy.data.objects.remove(o, do_unlink=True)
    sc.render.fps = T.FPS
    res = BM.carregar(NPZ["predio"], colecao="escritorio", centro=CENTROS["predio"])
    sep = res["separados"]
    col = bpy.data.collections.new("DD_fuga")
    sc.collection.children.link(col)
    f0, f1 = 1220, 1730
    _w, lua = T.noite(sc, col, lua=0.045, lua_azimute=320.0, lua_elevacao=24.0, f_ini=f0, f_fim=f1)
    # (o lote 4b) o 28 é cinema: o luar mais forte só nele entra pelas janelas do norte e desenha o corredor (com 0,045 ele era preto)
    for f, e in ((f0, 0.045), (T.quadros(28)[0], 0.5), (T.quadros(28)[1] + 1, 0.045)):
        lua.data.energy = e
        lua.data.keyframe_insert("energy", frame=f)
    T.interpolar(lua.data, "CONSTANT")
    T.chao_longe(col, 63.0 - 65.0)
    # o arquivo 3 vai para o corredor (cinema)
    arq = bpy.data.objects[sep["arquivo_de_aco_3"]]
    arq.location = arq.location + Vector(b((-2747, 69, -4613))) - Vector(b((-2737, 69, -4604)))
    # a sala da fogueira (as funções da cena aprovada) e o fogo seguindo até o chute
    dob, folha = TF.porta(col)
    for f, a in ((1220, 26.5), (1228, 26.5), (1230, 70.0), (1232, 96.0), (1234, 92.0), (1236, 95.0)):
        dob.rotation_euler = (0, 0, math.radians(-90 + a))
        dob.keyframe_insert("rotation_euler", frame=f)
    pecas = TF.cadeira_e_lenha(col)
    TF.animar_cadeira(pecas)
    TF.fogo(col)
    fogo_e_chute(col, pecas)
    # (o lote 5c, a resolução cheia do 32 e do 33) a lenha chutada (com a brasa nas rachaduras) voa pela porta do núcleo e o colisor
    # do chão (inteiro, por cima do vão da escada) a deixava FLUTUANDO em y 69 sobre o poço: o 32 e o 33 viam riscos de brasa no ar.
    # Depois do 26 ninguém mais olha a sala: a lenha sai de cena no fim dele (as chaves da física ficam iguais)
    for _n, (o, *_r) in pecas.items():
        if _r[-1]:
            _vis(o, [(1220, T.quadros(26)[1])])
    # ------------------------------------------------------------ 26: a 1ª pessoa (a lanterna na mão direita)
    f26, f27, f28, f29, f30, f32, f33, f34 = (T.quadros(n) for n in (26, 27, 28, 29, 30, 32, 33, 34))
    cam26 = T.camera(col, "DD_cam_p26", 22)
    camera_no_caminho(cam26, K26, tremor=0.35, semente=26, passo=(7, 0.05), solavancos=((1229, 5), (1269, 4)))
    T.marcar(sc, "p26_fogueira", f26[0], cam26)
    BR.POSES.update(POSES_BRACO)
    br26 = BR.criar(cam26, nome="DD_braco_p26")
    BR.animar(br26, [(f26[0], "fora"), (1238, "fora"), (1243, "lant_ergue"), (1248, "lant_mira"), (1262, "lant_mira"), (1266, "lant_lado"),
                     (1272, "lant_corre_a")] + _corrida_braco(1276, f26[1], "lant_corre_a", "lant_corre_b", 6))
    lt, lente = lanterna_modelo(col, "DD_lanterna_p26")
    lt.parent = br26
    lt.location, lt.scale = (0, 0, -0.78), (2, 2, 2)
    # (⛑ o lote 4b: a luz em z -0,06 ficava DENTRO do corpo da lanterna (a cabeça vai a -0,105) e a malha a apagava: no 26 não havia
    # feixe; agora sai 6 mm à frente da lente; 70 + 16 W estourariam o chão a 1 m)
    luz26 = T.lanterna(col, lt, "p26", 30.0, 10.0, lugar=(0, 0, -0.112), giro=(0, 0, 0))
    T.acender(luz26, [(f0, 0.0), (1248, 1.0), (f26[1] + 1, 0.0)])
    lente.data.materials[0] = _mat("DD_lanterna_lente_acesa", (0.9, 0.88, 0.8), 0.1, 0.0, (1.0, 0.95, 0.85), 40.0)
    po26 = T.poeira_na_camera(col, cam26, "p26", 0.01)
    for o in [br26, lt, lente, po26] + luz26:
        _vis(o, [f26])
    chao_l, _l = lanterna_modelo(col, "DD_lanterna_chao")
    chao_l.location = b((TF.SOLDADO[0] + 0.22, 69.03, TF.SOLDADO[2] + 0.38))
    chao_l.rotation_euler = (math.radians(90), 0, math.radians(70))
    _vis(chao_l, [(f0, 1240)])
    _vis(_l, [(f0, 1240)])
    corpo26 = bpy.data.objects.new("DD_corpo_p26", None)
    col.objects.link(corpo26)
    for f in range(f26[0], f26[1] + 1):
        corpo26.location = b((val(K26, f, 1), val(K26, f, 2), val(K26, f, 3)))
        corpo26.rotation_euler = (0, 0, math.radians(-val(K26, f, 4)))
        corpo26.keyframe_insert("location", frame=f)
        corpo26.keyframe_insert("rotation_euler", frame=f)
    perna_do_chute(col, corpo26)
    T.foco(cam26, 2.8, [(f26[0], 1.6), (1250, 1.7), (1256, 1.05), (1270, 1.0), (1276, 3.0), (f26[1], 4.0)])
    # ------------------------------------------------------------ 27: o corredor (a lanterna na esquerda; o braço direito livre)
    cam27 = T.camera(col, "DD_cam_p27", 22)
    camera_no_caminho(cam27, K27, tremor=0.4, semente=27, passo=(7, 0.055), solavancos=((1335, 3), (1356, 2)))
    T.marcar(sc, "p27_corredor", f27[0], cam27)
    br27, luz27, po27 = _primeira_pessoa(col, cam27, "p27", f27, 40.0, 12.0, 0.012)   # (⛑ 110 + 22 W estouravam a parede e a cadeira)
    # (o lote 5c, a resolução cheia do 1338) o arquivo caindo só lia no disco do núcleo (um ponto quente; o resto preto): na queda o
    # núcleo desce a 26 W e o espalhado sobe a 26 W (o arquivo inteiro, o chão e a parede no halo), em rampas de 3 quadros
    for luz, chaves in ((luz27[0], ((f27[0], 40.0), (1326, 40.0), (1329, 26.0), (1342, 26.0), (1345, 40.0))),
                        (luz27[1], ((f27[0], 12.0), (1326, 12.0), (1329, 26.0), (1342, 26.0), (1345, 12.0)))):
        for f, wt in chaves:
            luz.data.energy = wt
            luz.data.keyframe_insert("energy", frame=f)
        T.interpolar(luz.data, "LINEAR")
    BR.animar(br27, _corrida_braco(f27[0], 1322) + [(1326, "alcancar_esq"), (1330, "alcancar_esq"), (1333, "puxar_esq"),
                                                     (1338, "corre_a"), (1342, "corre_b"), (1345, "alcancar_baixo"), (1348, "erguer"),
                                                     (1351, "arremesso"), (1354, "corre_b"), (1356, "alcancar_baixo"), (1358, "arremesso"),
                                                     (1362, "corre_a"), (1366, "corre_b"), (1369, "alcancar_esq"), (1372, "puxar_tras"),
                                                     (1376, "soltar")] + _corrida_braco(1380, f27[1]))
    T.ciscos(col, "corredor", b((-2748.0, 70.4, -4613.2)), (16.0, 2.6, 2.4), n=700, semente=27, f_ini=f26[0], f_fim=f28[1])
    T.foco(cam27, 2.8, [(f27[0], 5.0), (1326, 1.4), (1334, 1.6), (1345, 1.1), (1353, 2.2), (1362, 4.0), (1369, 1.3), (1376, 3.0), (f27[1], 4.0)])
    # ------------------------------------------------------------ a física (26 a 28), assada em chaves
    fisica(sc, col, sep, pecas)
    # ------------------------------------------------------------ 28: o cinema baixo, de trás
    sold, luz_s = soldado_corpo(col)
    soldado_correndo(sold, K_CORPO, f28[0] - 1, f28[1])
    corpo_s = bpy.data.objects[sold["dd_corpo"]]
    lan_s = bpy.data.objects.get(sold.get("dd_lanterna", ""))
    cam28 = T.camera(col, "DD_cam_p28", 20)
    # (o lote 4b) a câmera saiu de dentro do arquivo caído (x -2747 a -2746): fica a leste dele, na altura do joelho, e o arquivo
    # deitado entra no pé do quadro
    # (2ª rodada) de x -2745,5 o arquivo deitado a 0,5 m tomava o pé do quadro e a mesa (1,19 m) escondia a esquina: a câmera foi
    # para trás das cadeiras (x -2747,6), na altura do peito, olhando a fila de móveis (as cadeiras, a mesa) e ele na esquina
    # (3ª rodada) a mesa 2 ficou DE PÉ na faixa livre (1,19 m com o monitor): de 1,15 m ela escondia a esquina; a 1,45 m ele aparece
    # dos joelhos para cima, a mesa e as cadeiras no meio do caminho (⚑ o roteiro pede "baixa": a mesa de pé não deixa)
    # (o lote 5c) o 28 era o plano mais fraco: escuro, ele pequeno a 8 m e nada caindo. Agora a câmera é BAIXA de verdade (0,47 m),
    # no vão que a mesa 2 deixou no grupo de mesas (x -2752 a -2751, z -4613 a -4612: as mesas 3 e 4 dos lados emolduram), a 3,9 m
    # dele e de trás; a lente de 20 mm; a mesa 2 tomba no corredor do lado direito do quadro (bate no 1401, o tranco na câmera) e a
    # câmera vira com ele na esquina (1401 a 1412) até ele sumir atrás do pilar; o ar com poeira (0,006) desenha os raios do luar das
    # janelas e o feixe da lanterna dele
    K28 = [(f28[0], -2751.62, 69.47, -4612.45, -72, 2, 0), (1401, -2751.64, 69.47, -4612.45, -77, 1, 0),
           (1412, -2751.70, 69.47, -4612.45, -112, 0, 0), (f28[1], -2751.72, 69.47, -4612.45, -124, 0, 0)]
    camera_no_caminho(cam28, K28, tremor=0.2, semente=28, solavancos=((1401, 1.2),))
    T.marcar(sc, "p28_cinema", f28[0], cam28)
    T.foco(cam28, 2.4, [(f28[0], 3.9), (1401, 3.8), (1412, 3.6), (f28[1], 3.4)])
    po28 = T.poeira_na_camera(col, cam28, "p28", 0.018)
    _vis(po28, [f28])
    # ------------------------------------------------------------ 29: a VN, a criatura dobrando a esquina por cima dos móveis
    cr29 = criatura_corpo(col, "DD_criatura_p29", "c")
    for f, (x, y, z, ru), al in ((f29[0], (-2752.55, 69.45, -4612.95, -128), {"a_e": (10, -30, 10), "a_d": (-6, -26, 20)}),
                                 (f29[1], (-2752.9, 69.45, -4612.6, -132), {"a_e": (12, -38, 8), "a_d": (-4, -33, 22)})):
        cr29.location = b((x, y, z))
        cr29.rotation_euler = (0, 0, math.radians(180 - ru))
        cr29.keyframe_insert("location", frame=f)
        cr29.keyframe_insert("rotation_euler", frame=f)
        p = CR.p_rastejar(0.3 if f == f29[0] else 0.55)
        p["alvos"] = dict(p["alvos"], **al)
        CR.pose(cr29, p, f)
    cam29 = T.camera(col, "DD_cam_p29", 32)
    T.trilha(cam29, [(f29[0], (-2747.6, 70.75, -4613.45), (-2753.6, 69.95, -4611.6)),
                     (f29[1], (-2747.7, 70.74, -4613.45), (-2753.7, 69.95, -4611.55))], CENTROS["predio"], tremor=0.25, semente=29)
    T.marcar(sc, "p29_vn", f29[0], cam29)
    ir29 = T.visao_noturna(col, cam29, "p29", 90.0)
    ir29.rotation_euler = (math.radians(-8.0), 0.0, 0.0)          # (o lote 5c) o teto a 1,2 m da lente estourava: o IR 8 graus abaixo
    T.foco(cam29, 5.6, [(f29[0], 6.0)])
    # ------------------------------------------------------------ 30: a porta de aço
    dob_a, folha_a = porta_de_aco(col)
    for f, a in ((f0, 90.0), (1462, 90.0), (1465, 62.0), (1467, 18.0), (1468, 0.0), (1469, 2.5), (1470, 0.4), (1471, 1.2), (1473, 0.0),
                 (1474, 0.0), (1475, 0.9), (1477, 0.1), (1494, 0.0), (1495, 1.3), (1497, 0.3), (f1, 0.3)):
        dob_a.rotation_euler = (0, 0, math.radians(a))
        dob_a.keyframe_insert("rotation_euler", frame=f)
    kbs = folha_a.data.shape_keys.key_blocks
    for nome, chaves in (("golpe_1", ((1474, 0.0), (1475, 1.12), (1476, 0.9), (1478, 1.0))),
                         ("golpe_2", ((1494, 0.0), (1495, 1.15), (1496, 0.94), (1498, 1.0)))):
        for f, v in chaves:
            kbs[nome].value = v
            kbs[nome].keyframe_insert("value", frame=f)
    cam30 = T.camera(col, "DD_cam_p30", 22)
    camera_no_caminho(cam30, K30, tremor=0.35, semente=30, passo=(7, 0.05), solavancos=((1468, 3), (1475, 6), (1495, 8)))
    T.marcar(sc, "p30_porta_de_aco", f30[0], cam30)
    br30, luz30, po30 = _primeira_pessoa(col, cam30, "p30", (f30[0], 1551), 26.0, 9.0, 0.012)   # (⛑ 60 + 18 W: a folha a 1 m estourava)
    BR.animar(br30, _corrida_braco(f30[0], 1456) + [(1460, "fora"), (1463, "empurrar_a"), (1466, "empurrar_b"), (1469, "empurrar_b"),
                                                     (1473, "soltar"), (f30[1], "fora")])
    T.acender(luz30, [(f0, 0.0), (f30[0], 1.0), (1475, 0.35), (1476, 1.0), (1495, 0.2), (1496, 1.0), (1497, 0.0), (1498, 0.7), (1499, 0.0),
                      (1500, 0.4), (1501, 0.0), (1502, 0.0)])
    T.foco(cam30, 3.2, [(f30[0], 4.0), (1454, 2.0), (1462, 1.0), (1468, 1.4), (f30[1], 1.5)])
    # ------------------------------------------------------------ 31: o preto (a lanterna morta; a fila pula)
    # ------------------------------------------------------------ 32: a escada, a lanterna volta
    cam32 = T.camera(col, "DD_cam_p32", 22)
    camera_no_caminho(cam32, K32, tremor=0.45, semente=32, passo=(4, 0.06))
    T.marcar(sc, "p32_escada", f32[0], cam32)
    # (o lote 5c) com o feixe na linha da lente (22 + 14 W) o disco caía na parede do patamar e os degraus não liam: o jeito do 14b
    # (o 5b): a lanterna 18 graus abaixo da lente (quem desce correndo ilumina os degraus da frente), 30 + 9 W, a exposição 0,6
    br32, luz32, po32 = _primeira_pessoa(col, cam32, "p32", f32, 45.0, 14.0, 0.012, giro=(-18.0, -5.0, 0.0))
    BR.animar(br32, [(f32[0], "fora"), (f32[1], "fora")])
    T.acender(luz32, [(f0, 0.0), (f32[0], 0.0), (1554, 0.3), (1555, 0.0), (1557, 1.0), (f32[1] + 1, 0.0)])
    T.foco(cam32, 4.0, [(f32[0], 2.5), (f32[1], 2.0)])
    # ------------------------------------------------------------ 33: a VN de cima; a criatura no teto do poço
    soldado_correndo(sold, K33_SOLDADO, f33[0] - 1, f33[1])
    cr33 = criatura_corpo(col, "DD_criatura_p33", "b")
    # (o lote 4b) com a criatura a 0,9 m da lente e a câmera olhando a -54 graus ela era só uma faixa preta no alto do quadro: agora
    # ela anda 1,5 a 3,6 m à frente, no teto, e a câmera de 16 mm olha a -40 graus (ela no terço de cima, ele embaixo)
    criatura_rastejando(cr33, [(f33[0] - 1, -2745.9, 72.0, -4609.55), (f33[1], -2748.0, 72.0, -4609.6)], f33[0] - 1, f33[1], teto=True)
    cam33 = T.camera(col, "DD_cam_p33", 16)
    T.trilha(cam33, [(f33[0], (-2744.35, 71.62, -4609.15), (-2748.3, 68.3, -4609.4)),
                     (f33[1], (-2744.4, 71.6, -4609.15), (-2748.5, 67.7, -4609.1))], CENTROS["predio"], tremor=0.2, semente=33)
    T.marcar(sc, "p33_vn_teto", f33[0], cam33)
    ir33 = T.visao_noturna(col, cam33, "p33", 18.0)
    # (o lote 5c) a parede do núcleo colada à lente (o terço esquerdo do quadro) estourava e o poço ficava escuro (p50 38, p90 151):
    # o cone do IR fecha (110 -> 80 graus) e vira 14 graus para a direita e 8 para baixo, para dentro do poço
    ir33.data.spot_size = math.radians(60.0)
    ir33.rotation_euler = (math.radians(-22.0), math.radians(-10.0), 0.0)
    T.foco(cam33, 5.6, [(f33[0], 3.0)])
    # ------------------------------------------------------------ 34: o saguão, a porta de vidro, a rua
    porta_de_vidro(col)
    cam34 = T.camera(col, "DD_cam_p34", 22)
    camera_no_caminho(cam34, K34, tremor=0.45, semente=34, passo=(7, 0.06), solavancos=((1639, 7),))
    T.marcar(sc, "p34_saguao", f34[0], cam34)
    br34, luz34, po34 = _primeira_pessoa(col, cam34, "p34", f34, 45.0, 14.0, 0.01)   # (⛑ 120 + 22 W: o vidro a 1 m virava um disco)
    BR.animar(br34, _corrida_braco(f34[0], 1632) + [(1636, "corre_b"), (1638, "golpe"), (1641, "soltar")] + _corrida_braco(1645, f34[1]))
    T.acender(luz34, [(f0, 0.0), (f34[0], 1.0), (1645, 0.1), (1646, 1.0), (1650, 0.0), (1651, 0.6), (1652, 0.0), (1654, 0.9), (1656, 0.3),
                      (1658, 0.0), (1660, 0.8), (1661, 0.15), (f34[1] + 1, 0.0)])
    T.foco(cam34, 3.2, [(f34[0], 5.0), (1636, 1.2), (1641, 4.0), (f34[1], 6.0)])
    # ------------------------------------------------------------ quem aparece em cada plano
    for o in [sold, corpo_s] + ([lan_s] if lan_s else []) + luz_s:
        _vis(o, [(f28[0] - 1, f28[1]), (f33[0] - 1, f33[1])])
    for o in [cr29] + list(cr29.children):
        _vis(o, [f29])
    for o in [cr33] + list(cr33.children):
        _vis(o, [(f33[0] - 1, f33[1])])
    _vis(ir29, [f29])
    _vis(ir33, [f33])
    # a exposição de cada plano (a VN em 3,4; o preto do 31 bem abaixo)
    # (o lote 4b) a exposição acompanha a distância do que o feixe acha (o jeito do posto): perto (o arquivo, a cadeira, a mesa, a
    # porta de aço, o vidro) ela desce; no corredor aberto ela sobe
    # (o lote 5c) A REGRA DA NOITE (trailer03.HARMONIA), medida nos quadros: a VN do 29 (p90 182 -> a faixa 105 a 131: 3,4 -> 2,8);
    # o que o feixe acha na 1ª pessoa de dentro com o p99 96 a 141 (o 27 na queda do arquivo -0,4 -> -0,2; o 30 0,0 -> 0,3; o 32 0,2
    # -> 0,6, o jeito do 14b; o saguão do 34, o feixe a 5 a 7 m, 0,9 -> 1,7); a RUA do 34 com o céu da 1ª pessoa de fora (24 a 33: a
    # câmera se acostuma ao escuro enquanto a lanterna falha, 1,0 -> 2,4 do 1641 ao 1656), que o 35 continua
    T.exposicao(sc, [(f0, 0.9), (f26[0], 0.9), (1248, -0.2), (1269, -0.2), (1274, -0.2, "rampa"), (1282, 0.4),
                     (f27[0], 0.4), (1322, 0.4, "rampa"), (1329, 0.0), (1336, 0.0, "rampa"), (1342, 0.2, "rampa"), (1347, -0.6),
                     (1352, -0.6, "rampa"), (1356, -0.4, "rampa"), (1361, 0.3, "rampa"), (1367, -0.3), (1374, -0.3, "rampa"),
                     (1380, 0.4), (f28[0], 3.2), (f29[0], 2.1), (f30[0], 0.8), (1452, 0.8, "rampa"), (1460, 0.3), (1502, -8.0),
                     (f32[0], 2.4), (f33[0], 3.9), (f34[0], 2.0), (1628, 2.0, "rampa"), (1636, 0.2), (1641, 1.0, "rampa"),
                     (1656, 2.4), (f34[1], 2.4)])
    sc.camera = cam26
    T.preparar_cena(sc, PLANOS["predio"], "fuga_predio")
    sc["dd_pretos"] = json.dumps(PRETOS["predio"])
    vis = conferir_visao(sc, [(cam28, 1395, [("ele na esquina", (-2755.4, 70.2, -4613.0))]),
                              (cam28, 1404, [("ele virando", (-2755.2, 70.2, -4611.5)), ("a mesa deitada", (-2752.9, 69.3, -4613.5))]),
                              (cam29, 1430, [("a criatura", (-2753.2, 69.9, -4612.5))]),
                              (cam30, 1478, [("a folha", (-2748.5, 70.25, -4608.5))]),
                              (cam33, 1590, [("ele na escada", (-2748.0, 66.6, -4609.5)), ("a criatura", (-2746.6, 71.5, -4609.55))]),
                              (cam34, 1636, [("a porta", (-2732.6, 66.3, -4609.5))])])
    os.makedirs(os.path.dirname(BLEND["predio"]), exist_ok=True)
    bpy.ops.wm.save_as_mainfile(filepath=BLEND["predio"], compress=True)
    print("MONTADA", BLEND["predio"], "faces do mundo", res["faces"], "quadros", sc.frame_start, sc.frame_end, flush=True)
    for linha in vis:
        print("VISAO", linha, flush=True)


# ======================================================================================== a montagem do ermo (35 e 36)
def montar_ermo():
    global LOC
    LOC = "ermo"
    bpy = T._bpy()
    import blender_mundo as BM
    import braco as BR
    import criatura as CR
    import trailer03_intro as TI
    sc = bpy.context.scene
    sc.name = "DD_fuga_ermo"
    for o in list(bpy.data.objects):
        bpy.data.objects.remove(o, do_unlink=True)
    sc.render.fps = T.FPS
    res = BM.carregar(NPZ["ermo"], colecao="linha", centro=CENTROS["ermo"])
    col = bpy.data.collections.new("DD_fuga_ermo")
    sc.collection.children.link(col)
    f35, f36 = T.quadros(35), T.quadros(36)
    f0, f1 = 1655, 1730
    _w, lua = T.noite(sc, col, lua=0.1, lua_azimute=330.0, lua_elevacao=16.0, f_ini=f0, f_fim=f1)
    for f, e in ((f0, 0.1), (1680, 0.35)):                      # a VN amplifica o ambiente: o luar mais forte só nela
        lua.data.energy = e
        lua.data.keyframe_insert("energy", frame=f)
    T.interpolar(lua.data, "CONSTANT")
    T.chao_longe(col, 62.0 - 65.0)
    ch = lambda x, z: TI.chao("linha", x, z)  # noqa: E731
    x = -1356.3
    # 35a: a 1ª pessoa no ermo, a lanterna morrendo
    K35 = [(1663, x, ch(x, -3748.0) + 1.62, -3748.0, 0, -12, 0), (1667, x + 0.05, ch(x, -3748.9) + 1.62, -3748.9, 4, -14, 3),
           (1670, x, ch(x, -3749.6) + 1.62, -3749.6, -3, -12, -2)]
    cam35 = T.camera(col, "DD_cam_p35", 22, longe=2500)
    camera_no_caminho(cam35, K35, tremor=0.5, semente=35, passo=(7, 0.06))
    T.marcar(sc, "p35_lanterna_morre", f35[0], cam35)
    br35, luz35, po35 = _primeira_pessoa(col, cam35, "p35", (f35[0], 1670), 60.0, 14.0, 0.008)
    BR.animar(br35, _corrida_braco(f35[0], 1670))
    T.acender(luz35, [(f0, 0.0), (f35[0], 0.6), (1664, 0.0), (1665, 0.9), (1666, 0.0), (1668, 0.4), (1669, 0.0), (1671, 0.0)])
    # 35c: a VN de trás: ele correndo, ela atrás, muito perto, em seis apoios
    sold, luz_s = soldado_corpo(col)
    T.acender(luz_s, [(f0, 0.0)])
    zs = [(-3752.6, 1679), (-3758.9, 1709)]
    Ks = [(f, x + 0.1, ch(x, z) + 1.62, z, 0, 0, 0) for z, f in zs]
    soldado_correndo(sold, Ks, 1679, 1709)
    cr = criatura_corpo(col, "DD_criatura_p35", "b")
    pts = [(1679, x - 0.15, ch(x, -3750.3), -3750.3), (1708, x - 0.1, ch(x, -3756.9), -3756.9)]
    criatura_rastejando(cr, pts, 1679, 1708, passo_px=10.0)
    cam35v = T.camera(col, "DD_cam_p35_vn", 28, longe=2500)
    # (o lote 4b) em x - 0,6 a câmera encostava no degrau de terra da coluna -1358 (1 m mais alto), que estourava de branco
    T.trilha(cam35v, [(1680, (x + 0.2, ch(x, -3747.4) + 1.3, -3747.4), (x, ch(x, -3756) + 0.8, -3756.0)),
                      (f35[1], (x + 0.25, ch(x, -3753.2) + 1.3, -3753.2), (x, ch(x, -3762) + 0.8, -3762.0))], CENTROS["ermo"], tremor=0.6,
             semente=351, passo_olho=(8, 0.05))
    T.marcar(sc, "p35_vn", 1680, cam35v)
    ir35 = T.visao_noturna(col, cam35v, "p35", 120.0)
    T.foco(cam35v, 4.0, [(1680, 4.0), (f35[1], 4.0)])
    # 36: o bote de frente (o único quadro de frente)
    cr36 = criatura_corpo(col, "DD_criatura_p36", "b")
    # (o lote 4b) em x -1356,3 a câmera ficava no chão de baixo (64) e o degrau de 1 m (z -3759) tapava a criatura: na coluna de x
    # -1356 o chão é plano (65) de z -3748 a -3760; ele virou para trás e a vê saltar, o olho a 1,5 m
    x = -1355.3
    zc = -3756.4
    cr36.location = b((x, ch(x, zc), zc))
    cr36.rotation_euler = (0, 0, math.radians(180.0))           # de frente para o norte (a câmera): a junta (7) no 1709, o salto no 1714
    import copy
    for f, p in CR._acao_bote():
        CR.pose(cr36, copy.deepcopy(p), 1702 + f)
    cam36 = T.camera(col, "DD_cam_p36", 24, longe=2500)
    zcam = zc - 3.5
    # ele recua meio passo e cai para trás: a câmera desce, o horizonte entorta (o "torto") e o tremor cresce no salto
    T.trilha(cam36, [(f36[0], (x + 0.2, ch(x, zcam) + 1.5, zcam), (x, ch(x, zc) + 0.55, zc)),
                     (1714, (x + 0.24, ch(x, zcam) + 1.45, zcam - 0.1), (x - 0.05, ch(x, zc) + 0.7, zc - 0.4)),
                     (f36[1], (x + 0.32, ch(x, zcam) + 1.2, zcam - 0.3), (x - 0.1, ch(x, zc) + 1.0, zc - 1.2))], CENTROS["ermo"],
             tremor=0.8, semente=36, giro=[(f36[0], 0.0), (1714, -3.0), (f36[1], -16.0)])
    T.marcar(sc, "p36_bote", f36[0], cam36)
    ir36 = T.visao_noturna(col, cam36, "p36", 120.0)
    T.foco(cam36, 4.0, [(f36[0], 3.4), (f36[1], 1.2)])
    for o in [sold, bpy.data.objects[sold["dd_corpo"]]] + luz_s:
        _vis(o, [(1679, f35[1])], f0, f1)
    lan = bpy.data.objects.get(sold.get("dd_lanterna", ""))
    if lan:
        _vis(lan, [(1679, f35[1])], f0, f1)
    for o in [cr] + list(cr.children):
        _vis(o, [(1679, f35[1])], f0, f1)
    for o in [cr36] + list(cr36.children):
        _vis(o, [(f36[0] - 1, f36[1])], f0, f1)
    _vis(ir35, [(1680, f35[1])], f0, f1)
    _vis(ir36, [f36], f0, f1)
    # (o lote 5c) a regra da noite: o 35 de 1ª pessoa com o céu da 1ª pessoa de fora (24 a 33; o fim do 34 está em 2,4) e as VN com
    # o p90 105 a 131 (medidas a 100 %: o 35 com 3,4 dava p50 102 e p90 155; o 36, p90 189)
    T.exposicao(sc, [(f0, 2.2), (f35[0], 2.2), (1671, -8.0), (1680, 2.8), (f36[0], 1.9)])
    sc.camera = cam35
    T.preparar_cena(sc, PLANOS["ermo"], "fuga_ermo")
    sc["dd_pretos"] = json.dumps(PRETOS["ermo"])
    x35 = -1356.3
    vis = conferir_visao(sc, [(cam35v, 1695, [("a criatura", (x35, ch(x35, -3754) + 0.5, -3754.0)), ("ele", (x35, ch(x35, -3756) + 1.2, -3756.0))]),
                              (cam36, 1712, [("a criatura", (x, ch(x, zc) + 0.6, zc))])])
    bpy.ops.wm.save_as_mainfile(filepath=BLEND["ermo"], compress=True)
    print("MONTADA", BLEND["ermo"], "faces do mundo", res["faces"], "quadros", sc.frame_start, sc.frame_end, flush=True)
    for linha in vis:
        print("VISAO", linha, flush=True)


def conferir_visao(sc, pedidos):
    """O raio de cada câmera até os pontos pedidos (do jogo): o que bate antes aparece."""
    bpy = T._bpy()
    from mathutils import Vector
    out = []
    for cam, f, alvos in pedidos:
        sc.frame_set(f)
        dg = bpy.context.evaluated_depsgraph_get()
        o = cam.matrix_world.translation.copy()
        for nome, p in alvos:
            d = Vector(b(p)) - o
            ini, achou = o.copy(), None
            for _ in range(16):
                resta = d.length - (ini - o).length - 0.3
                if resta <= 0:
                    break
                ok, onde, _n, _i, ob, _m = sc.ray_cast(dg, ini, d.normalized(), distance=resta)
                if not ok:
                    break
                if ob.name.startswith(("DD_ar", "DD_poeira", "DD_ciscos", "DD_fogo")):
                    ini = onde + d.normalized() * 0.002
                    continue
                achou = (ob.name, (onde - o).length)
                break
            out.append(f"{cam.name} q{f}: {nome} a {d.length:.1f} m: " + (f"BATE em {achou[0]} a {achou[1]:.1f} m" if achou else "livre"))
    return out


# ======================================================================================== conferir e a folha (fora do Blender)
def conferir(loc, quadros=None):
    pasta = os.path.join(PASTA, "conferencia", "lote4")
    todos = quadros or [f for n in PLANOS[loc] for f in CONFERIR.get(n, [])]
    for l in T.renderizar(BLEND[loc], todos, pasta):
        print(l, flush=True)


def folha():
    pasta = os.path.join(PASTA, "conferencia", "lote4")
    itens = []
    for n in sorted(FOLHA):
        itens += [(n, f, os.path.join(pasta, f"q{f}.png")) for f in FOLHA[n]]
        if n == 30:
            itens += [(31, 1502, os.path.join(pasta, "preto.png"))] * 3
    if not os.path.exists(os.path.join(pasta, "preto.png")):
        from PIL import Image
        os.makedirs(pasta, exist_ok=True)
        Image.new("RGB", (270, 480), (0, 0, 0)).save(os.path.join(pasta, "preto.png"))
    return T.folha_conferencia(itens, os.path.join(PASTA, "conferencia", "lote4.png"),
                               "Trailer 3 · lote 4 · a fuga (26 a 36) · em baixa (25 %, 16 amostras) · o 31 é preto (a fila pula)",
                               vn=(29, 33, 35, 36))


# ======================================================================================== a medida: UM quadro final por plano (o lote 4b)
# (o momento que mais importa de cada plano; o 31 é preto e a fila pula)
MEDIR = {"predio": [(26, 1269), (27, 1338), (28, 1397), (29, 1430), (30, 1476), (32, 1560), (33, 1596), (34, 1640)],
         "ermo": [(35, 1698), (36, 1716)]}


def medir_no_blender(pares, pasta):
    import time
    bpy = T._bpy()
    sc = bpy.context.scene
    os.makedirs(pasta, exist_ok=True)
    sc.render.use_overwrite, sc.render.use_placeholder = True, False
    for n, f in pares:
        T.motor(sc, "eevee", por_cento=100)
        sc.frame_set(f)
        marc = [m for m in sc.timeline_markers if m.frame <= f and m.camera]
        sc.camera = max(marc, key=lambda m: m.frame).camera
        sc.render.filepath = os.path.join(pasta, f"fuga_p{n}_q{f}_eevee.png")
        t0 = time.time()
        bpy.ops.render.render(write_still=True)
        print(f"MEDIDA plano {n} quadro {f} eevee {sc.eevee.taa_render_samples} amostras {sc.render.resolution_x}x"
              f"{sc.render.resolution_y}: {time.time() - t0:.1f} s ({sc.render.filepath})", flush=True)


def medir(loc, so=None):
    """Um Blender por quadro (⛑ 23/10/2026: na mesma sessão, depois do 1º quadro em 100 % os outros saíam PRETOS em ~1 s)."""
    import time
    pasta = os.path.join(PASTA, "medida")
    saida = ""
    for n, f in MEDIR[loc]:
        if so and n not in so:
            continue
        saida += T.rodar_no_blender(os.path.abspath(__file__), "medir", f"{n},{f}", pasta, blend=BLEND[loc])
    linhas = [l for l in saida.splitlines() if any(k in l for k in ("MEDIDA", "rror", "Traceback"))]
    with open(os.path.join(pasta, "fuga_tempos.txt"), "a", encoding="utf-8") as fh:
        for l in linhas:
            if l.startswith("MEDIDA"):
                fh.write(time.strftime("%d/%m/%Y %H:%M ") + l + "\n")
    print("\n".join(linhas))


def qa():
    """A folha dos quadros finais reduzidos: conferencia\\qa_26a36.png."""
    # (o lote 5c) a medida que vale é a da fila (`python lab/video/fila_render_t3.py medir 26 27 28 29 30 32 33 34 35 36`: um Blender
    # por quadro, os tempos no tempos_t3.json, os quadros em conferencia\qa_26a36\); a folha sai de lá (`fila_render_t3.py folha fuga`)
    import fila_render_t3 as F
    F.folha(26, 36, F.FOLHA_FUGA)
    return F.FOLHA_FUGA


if __name__ == "__main__":
    if "bpy" in sys.modules and "--" in sys.argv:
        args = sys.argv[sys.argv.index("--") + 1:]
        if args[:1] == ["medir"]:
            medir_no_blender([tuple(int(v) for v in p.split(",")) for p in args[1].split(";")], args[2])
        elif args[:2] == ["montar", "predio"]:
            montar_predio()
        elif args[:2] == ["montar", "ermo"]:
            montar_ermo()
    else:
        pedido = sys.argv[1:]
        if pedido[:1] == ["montar"]:
            saida = T.rodar_no_blender(os.path.abspath(__file__), "montar", pedido[1])
            print("\n".join(l for l in saida.splitlines() if any(k in l for k in ("MONTADA", "VISAO", "MOVEL", "FISICA", "ARQUIVO", "MESA", "rror",
                                                                                     "Traceback", "line "))))
        elif pedido[:1] == ["conferir"]:
            conferir(pedido[1], [int(x) for x in pedido[2:]] or None)
        elif pedido[:1] == ["folha"]:
            print("folha:", folha())
        elif pedido[:1] == ["medir"]:
            medir(pedido[1], [int(x) for x in pedido[2:]] or None)
        elif pedido[:1] == ["qa"]:
            print("qa:", qa())
        else:
            print(__doc__)
