# -*- coding: utf-8 -*-
"""O SOLDADO INTEIRO do Trailer 3 (22/10/2026; o roteiro: docs/video/trailer-03-fora-das-cidades.md, as seções 3 e 9): o corpo em blocos
nas proporções do jogador do jogo, a pele NOSSA feita por código (a farda camuflada do braço do lab/video/braco.py, o colete, o capacete,
a mochila, o cinto, as joelheiras, as botas e as luvas), o esqueleto e as poses-base que o roteiro pede. Arte nossa: nada da pele da
Mojang ([[arte-texturas-e-modelos]]).

Dentro do Blender (o jeito do braco.py):

    import soldado as SD
    arm = SD.criar(colecao)                           # o esqueleto com o corpo e os itens; os pés na origem, olhando para -Y
    SD.pose(arm, "sentado")                           # uma pose da lista POSES (ou um dicionário no mesmo formato)
    SD.animar(arm, [(1, "sentado"), (10, "levanta_pulo"), (17, "em_pe_alerta")])
    SD.ciclo(arm, "andar", 1, 120)                    # o passo (ou "correr") repetido do quadro 1 ao 120
    SD.itens(arm, lanterna=True, pe_de_cabra=False)   # o que a mão segura

Pela linha de comando (fora do Blender), a folha das poses para o dono conferir, em baixa:

    python lab/video/soldado.py folha                 # renderiza cada pose (EEVEE, 25 %) e monta trailer-03\\conferencia\\soldado_poses.png

AS MEDIDAS: as do jogador do jogo (a cabeça de 8 x 8 x 8 pixels, o tronco de 8 x 12 x 4, os braços e as pernas de 4 x 12 x 4), na escala
em que o jogo desenha o jogador (0,9375: 1,875 m de altura; o olho a ~1,64 m). Os braços e as pernas têm DUAS peças cada (o braço e o
antebraço, a coxa e a canela, de 6 pixels), para dobrar o cotovelo e o joelho: a peça de baixo é 0,06 px mais fina e sobe 1 px para dentro
da de cima, e o dobrado não abre fresta. Cada peça é uma caixa rígida presa a um osso (o peso 1, como o modelo do jogo).

OS EIXOS (o "corpo"): x para a ESQUERDA do soldado, y para TRÁS, z para cima; ele olha para -Y. Os ossos: raiz (no chão, entre os pés; é
quem a cena move e gira), quadril (o centro: a pose o desce para sentar), tronco, cabeca, braco_e/_d, antebraco_e/_d, mao_e/_d (onde os
itens se prendem), coxa_e/_d, canela_e/_d (e = esquerda, d = direita).

AS POSES: cada osso leva (rx, ry, rz) em graus, nos eixos do corpo, aplicados na ordem Y, X, Z ("YXZ") em relação ao pai:
- o X balança para a frente e para trás: no membro que desce (o braço, a perna), o X NEGATIVO leva a ponta para a FRENTE (o braço
  levantado, a coxa do sentado), o positivo para trás (o joelho dobrado é X positivo na canela, o cotovelo é X negativo no antebraço);
  no osso que sobe (o tronco, a cabeça), o X positivo inclina para a frente (a cabeça olhando para baixo);
- o Y abre para o lado: no braço esquerdo, Y negativo afasta a mão do corpo; no direito, Y positivo;
- o Z gira em volta da vertical: positivo vira para a esquerda (a cabeça que olha para a esquerda é Z positivo).
O "quadril_loc" é o deslocamento do quadril em pixels do corpo (x, y, z): o sentado desce 10.
"""
import math
import os
import subprocess
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
VIDEO = r"C:\Users\pedro\.devilsden-build-video\video"
PASTA = os.path.join(VIDEO, "trailer-03")
PYTHON = r"C:\Users\pedro\AppData\Local\Programs\Python\Python314\python.exe"
BLENDER = r"C:\Program Files\Blender Foundation\Blender 5.2\blender.exe"

PX = 0.9375 / 16.0            # um pixel do modelo do jogador, em metros (o jogo desenha o jogador na escala 0,9375)

# as cores (sRGB, 0 a 255); a farda é a do braço da primeira pessoa (lab/video/braco.py), para os planos casarem
MATA = [(74, 84, 52), (52, 61, 37), (92, 74, 51), (28, 28, 22)]
PUNHO = (44, 52, 32)
LUVA = (30, 26, 22)
LUVA_CLARA = (52, 45, 38)
COSTURA = (70, 62, 50)
PELE = (160, 114, 84)
PELE_SOMBRA = (134, 94, 68)
PELE_LUZ = (178, 132, 100)
BARBA = (104, 80, 62)
CABELO = (40, 32, 24)
OLHO_BRANCO = (214, 208, 194)
IRIS = (58, 44, 32)
BOCA = (92, 58, 48)
COLETE = [(86, 80, 56), (74, 69, 48), (98, 91, 64)]
FITA = (60, 57, 40)
FIVELA = (104, 102, 94)
MOCHILA = [(76, 80, 52), (66, 70, 45), (86, 89, 60)]
ALCA = (44, 46, 32)
ROLO = (98, 90, 66)
BOTA = (36, 30, 26)
BOTA_GASTA = (54, 46, 40)
SOLA = (20, 18, 16)
CADARCO = (66, 58, 48)
POEIRA = (112, 100, 80)
JOELHEIRA = (38, 38, 34)
CINTO = (42, 40, 31)
METAL = (62, 62, 60)
METAL_CLARO = (118, 118, 112)
LENTE = (226, 224, 206)
FERRO_VERMELHO = (104, 32, 26)
FERRO = (70, 66, 62)

# a aspereza por material (0 a 1)
ASP = {"pano": 0.92, "colete": 0.86, "couro": 0.55, "pele": 0.62, "metal": 0.38, "capacete": 0.78, "lente": 0.08}

# ------------------------------------------------------------------------------------------- as peças
# (nome, osso, caixa em pixels do corpo (x0, y0, z0, x1, y1, z1), textura (largura, altura, profundidade) em texels, pintor)
# a largura conta em x, a altura em z, a profundidade em y; a caixa pode ser um pouco maior que a textura (as camadas de fora)
E, D = "e", "d"


def _membros():
    out = []
    for lado, s in ((E, 1), (D, -1)):
        bx = (4.0, 8.0) if s > 0 else (-8.0, -4.0)
        lx = (0.0, 4.0) if s > 0 else (-4.0, 0.0)
        out += [
            (f"braco_{lado}", f"braco_{lado}", (bx[0], -2, 18, bx[1], 2, 24), (4, 6, 4), "braco"),
            (f"antebraco_{lado}", f"antebraco_{lado}", (bx[0] + 0.06, -1.94, 12, bx[1] - 0.06, 1.94, 19), (4, 7, 4), "antebraco"),
            (f"coxa_{lado}", f"coxa_{lado}", (lx[0], -2, 6, lx[1], 2, 12), (4, 6, 4), "coxa"),
            (f"canela_{lado}", f"canela_{lado}", (lx[0] + 0.06, -1.94, 0, lx[1] - 0.06, 1.94, 7), (4, 7, 4), "canela"),
            (f"bota_{lado}", f"canela_{lado}", (lx[0] - 0.22, -2.45, -0.01, lx[1] + 0.22, 2.2, 3.3), (4, 3, 5), "bota"),
            (f"joelheira_{lado}", f"canela_{lado}", (lx[0] + 0.45, -2.42, 4.7, lx[1] - 0.45, -1.9, 7.4), (3, 3, 1), "joelheira"),
        ]
    return out


PARTES = [
    ("cabeca", "cabeca", (-4, -4, 24, 4, 4, 32), (8, 8, 8), "cabeca"),
    ("capacete", "cabeca", (-4.65, -4.65, 28.7, 4.65, 4.65, 33.1), (9, 4, 9), "capacete"),
    ("capacete_nuca", "cabeca", (-4.62, 1.2, 27.0, 4.62, 4.62, 28.8), (9, 2, 3), "capacete_nuca"),
    ("suporte", "cabeca", (-1.0, -5.3, 30.4, 1.0, -4.6, 32.0), (2, 2, 1), "suporte"),
    ("tronco", "tronco", (-4, -2, 12, 4, 2, 24), (8, 12, 4), "tronco"),
    ("colete", "tronco", (-4.5, -2.6, 13.6, 4.5, 2.6, 23.3), (9, 10, 5), "colete"),
    ("bolsos", "tronco", (-3.6, -3.35, 14.8, 3.6, -2.55, 18.4), (7, 4, 1), "bolsos"),
    ("cinto", "tronco", (-4.32, -2.32, 11.85, 4.32, 2.32, 13.65), (9, 2, 5), "cinto"),
    ("mochila", "tronco", (-3.5, 2.55, 14.0, 3.5, 5.95, 22.6), (7, 9, 3), "mochila"),
    ("rolo", "tronco", (-4.1, 2.9, 22.6, 4.1, 5.7, 24.7), (8, 2, 3), "rolo"),
] + _membros()

# os itens: presos ao osso da mão, ao longo do antebraço (a lanterna aponta para onde o antebraço aponta; o pé de cabra também)
ITENS = {
    "lanterna": ("mao_e", [
        ("lanterna_corpo", (5.0, -1.0, 7.6, 7.0, 1.0, 13.8), (2, 6, 2), "lanterna"),
        ("lanterna_cabeca", (4.55, -1.45, 6.0, 7.45, 1.45, 7.7), (3, 2, 3), "lanterna_cabeca"),
    ]),
    # o pé de cabra (~0,65 m) seguro perto da ponta reta (escondida no punho); o gancho embaixo, virado para a frente
    "pe_de_cabra": ("mao_d", [
        ("pe_de_cabra_barra", (-6.5, -0.5, 3.0, -5.5, 0.5, 14.0), (1, 11, 1), "barra"),
        ("pe_de_cabra_gancho", (-6.5, -2.4, 2.0, -5.5, 0.5, 3.0), (1, 1, 3), "barra"),
        ("pe_de_cabra_ponta", (-6.5, -2.4, 3.0, -5.5, -1.6, 4.2), (1, 1, 1), "barra_ponta"),
    ]),
}

# os ossos: (nome, pai, cabeça, cauda) em pixels do corpo
OSSOS = [
    ("raiz", None, (0, 0, 0), (0, -6, 0)),
    ("quadril", "raiz", (0, 0, 12), (0, 0, 14)),
    ("tronco", "quadril", (0, 0, 12), (0, 0, 24)),
    ("cabeca", "tronco", (0, 0, 24), (0, 0, 32)),
    ("braco_e", "tronco", (6, 0, 22), (6, 0, 18)),
    ("antebraco_e", "braco_e", (6, 0, 18), (6, 0, 12)),
    ("mao_e", "antebraco_e", (6, 0, 12), (6, 0, 10)),
    ("braco_d", "tronco", (-6, 0, 22), (-6, 0, 18)),
    ("antebraco_d", "braco_d", (-6, 0, 18), (-6, 0, 12)),
    ("mao_d", "antebraco_d", (-6, 0, 12), (-6, 0, 10)),
    ("coxa_e", "quadril", (2, 0, 12), (2, 0, 6)),
    ("canela_e", "coxa_e", (2, 0, 6), (2, 0, 0)),
    ("coxa_d", "quadril", (-2, 0, 12), (-2, 0, 6)),
    ("canela_d", "coxa_d", (-2, 0, 6), (-2, 0, 0)),
]
# a mão segura o item 1 px acima do fim do antebraço; o osso da mão nasce no punho e desce
OSSOS = [(n, p, c, t) for n, p, c, t in OSSOS]

# ------------------------------------------------------------------------------------------- as poses
# os graus de cada osso (rx, ry, rz) e o quadril_loc em pixels; o que falta fica em zero
POSES = {
    "em_pe": {"braco_e": (0, -4, 0), "braco_d": (0, 4, 0), "antebraco_e": (-6, 0, 0), "antebraco_d": (-6, 0, 0)},
    "em_pe_alerta": {"quadril_loc": (0, 0, -0.8), "tronco": (8, 0, 0), "cabeca": (-6, 0, 0),
                     "coxa_e": (-16, -3, 0), "canela_e": (22, 0, 0), "coxa_d": (-6, 3, 0), "canela_d": (16, 0, 0),
                     "braco_e": (-50, -6, 0), "antebraco_e": (-38, 0, 0), "braco_d": (-24, 6, 0), "antebraco_d": (-34, 0, 0)},
    # o passo cauteloso: a lanterna firme na frente (a mão esquerda), o braço direito balançando pouco
    "andar_a": {"quadril_loc": (0, 0, -0.4), "tronco": (4, 0, 4), "cabeca": (-3, 0, -4),
                "coxa_e": (-24, 0, 0), "canela_e": (6, 0, 0), "coxa_d": (16, 0, 0), "canela_d": (22, 0, 0),
                "braco_e": (-38, -4, 0), "antebraco_e": (-40, 0, 0), "braco_d": (-14, 4, 0), "antebraco_d": (-14, 0, 0)},
    "andar_b": {"quadril_loc": (0, 0, 0.25), "tronco": (3, 0, 0), "cabeca": (-3, 0, 0),
                "coxa_e": (-2, 0, 0), "canela_e": (4, 0, 0), "coxa_d": (-14, 0, 0), "canela_d": (38, 0, 0),
                "braco_e": (-38, -4, 0), "antebraco_e": (-40, 0, 0), "braco_d": (0, 4, 0), "antebraco_d": (-10, 0, 0)},
    # a corrida: o tronco inclinado, os braços (e o feixe) balançando
    "correr_a": {"quadril_loc": (0, 0, -0.8), "tronco": (16, 0, 6), "cabeca": (-12, 0, -5),
                 "coxa_e": (-40, 0, 0), "canela_e": (20, 0, 0), "coxa_d": (30, 0, 0), "canela_d": (60, 0, 0),
                 "braco_e": (40, -6, 0), "antebraco_e": (-60, 0, 0), "braco_d": (-50, 6, 0), "antebraco_d": (-80, 0, 0)},
    "correr_b": {"quadril_loc": (0, 0, 1.2), "tronco": (16, 0, 0), "cabeca": (-12, 0, 0),
                 "coxa_e": (10, 0, 0), "canela_e": (75, 0, 0), "coxa_d": (-55, 0, 0), "canela_d": (70, 0, 0),
                 "braco_e": (0, -6, 0), "antebraco_e": (-70, 0, 0), "braco_d": (-10, 6, 0), "antebraco_d": (-80, 0, 0)},
    # no chão, de costas para a parede, os joelhos para cima, os antebraços nos joelhos, cansado
    "sentado": {"quadril_loc": (0, 0, -10), "tronco": (-8, 0, 0), "cabeca": (14, 0, 0),
                "coxa_e": (-110, -8, 0), "canela_e": (62, 0, 0), "coxa_d": (-110, 8, 0), "canela_d": (62, 0, 0),
                "braco_e": (-30, -14, 0), "antebraco_e": (-55, 0, 0), "braco_d": (-30, 14, 0), "antebraco_d": (-55, 0, 0)},
    "olha_esquerda": {"quadril_loc": (0, 0, -10), "tronco": (-8, 0, 12), "cabeca": (0, 0, 72),
                      "coxa_e": (-110, -8, 0), "canela_e": (62, 0, 0), "coxa_d": (-110, 8, 0), "canela_d": (62, 0, 0),
                      "braco_e": (-30, -14, 0), "antebraco_e": (-55, 0, 0), "braco_d": (-26, 18, 0), "antebraco_d": (-40, 0, 0)},
    # o meio do pulo para levantar: agachado num pé, a mão direita empurrando o chão, a lanterna na frente
    "levanta_pulo": {"quadril_loc": (0, -1.5, -4.5), "tronco": (40, 0, 0), "cabeca": (-25, 0, 0),
                     "coxa_e": (-100, -6, 0), "canela_e": (115, 0, 0), "coxa_d": (-40, 6, 0), "canela_d": (95, 0, 0),
                     "braco_d": (-10, 20, 0), "antebraco_d": (-15, 0, 0), "braco_e": (-70, -10, 0), "antebraco_e": (-30, 0, 0)},
    # jogar um móvel para trás, correndo: o tronco torcido para a direita, o braço direito arremessando para trás
    "joga_prep": {"quadril_loc": (0, 0, -0.8), "tronco": (14, 0, 22), "cabeca": (-6, 0, -18),
                  "coxa_e": (-30, 0, 0), "canela_e": (30, 0, 0), "coxa_d": (20, 0, 0), "canela_d": (50, 0, 0),
                  "braco_d": (-35, 35, 0), "antebraco_d": (-25, 0, 0), "braco_e": (-50, -6, 0), "antebraco_e": (-40, 0, 0)},
    "joga_movel": {"quadril_loc": (0, 0, -0.6), "tronco": (10, 0, -38), "cabeca": (0, 0, 30),
                   "coxa_e": (-35, 0, 0), "canela_e": (25, 0, 0), "coxa_d": (25, 0, 0), "canela_d": (45, 0, 0),
                   "braco_d": (60, 25, 0), "antebraco_d": (-20, 0, 0), "braco_e": (-55, -8, 0), "antebraco_e": (-35, 0, 0)},
    # forçar o armário: as duas mãos no pé de cabra, o corpo puxando para trás (o "a" é o encaixe, inclinado para a frente)
    "pe_de_cabra_a": {"quadril_loc": (0, -0.4, -0.8), "tronco": (12, 0, -6), "cabeca": (8, 0, 6),
                      "coxa_e": (-28, -4, 0), "canela_e": (24, 0, 0), "coxa_d": (18, 6, 0), "canela_d": (14, 0, 0),
                      "braco_d": (-85, 6, 0), "antebraco_d": (-20, 0, 0), "braco_e": (-88, -16, 0), "antebraco_e": (-14, 0, 0)},
    "pe_de_cabra": {"quadril_loc": (0, 0.6, -1.2), "tronco": (-6, 0, -10), "cabeca": (12, 0, 8),
                    "coxa_e": (-28, -4, 0), "canela_e": (24, 0, 0), "coxa_d": (18, 6, 0), "canela_d": (14, 0, 0),
                    "braco_d": (-72, 6, 0), "antebraco_d": (-38, 0, 0), "braco_e": (-80, -18, 0), "antebraco_e": (-28, 0, 0)},
    # bater a porta: o braço direito aberto empurrando a folha, o corpo virando, a lanterna na outra mão
    "bate_prep": {"quadril_loc": (0, 0, -0.6), "tronco": (8, 0, -12), "cabeca": (0, 0, -35),
                  "coxa_e": (-30, 0, 0), "canela_e": (20, 0, 0), "coxa_d": (20, 0, 0), "canela_d": (40, 0, 0),
                  "braco_d": (25, 45, -30), "antebraco_d": (-30, 0, 0), "braco_e": (-50, -8, 0), "antebraco_e": (-35, 0, 0)},
    "bate_porta": {"quadril_loc": (0, 0, -0.6), "tronco": (6, 0, -28), "cabeca": (0, 0, -20),
                   "coxa_e": (-30, 0, 0), "canela_e": (20, 0, 0), "coxa_d": (20, 0, 0), "canela_d": (40, 0, 0),
                   "braco_d": (0, 75, 25), "antebraco_d": (-10, 0, 0), "braco_e": (-50, -8, 0), "antebraco_e": (-35, 0, 0)},
}


def espelhar(p, manter=()):
    """A pose do outro lado: troca o esquerdo e o direito e inverte o Y e o Z (o 'manter' guarda ossos como estão: a lanterna)."""
    out = {}
    for k, v in p.items():
        if k == "quadril_loc":
            out[k] = (-v[0], v[1], v[2])
            continue
        if k in manter:
            out[k] = v
            continue
        alvo = k[:-2] + ("_d" if k.endswith("_e") else "_e") if k.endswith(("_e", "_d")) else k
        if alvo in manter:
            continue
        out[alvo] = (v[0], -v[1], -v[2])
    for k in manter:
        if k in p:
            out[k] = p[k]
    return out


POSES["andar_c"] = espelhar(POSES["andar_a"], manter=("braco_e", "antebraco_e"))
POSES["andar_d"] = espelhar(POSES["andar_b"], manter=("braco_e", "antebraco_e"))
POSES["correr_c"] = espelhar(POSES["correr_a"])
POSES["correr_d"] = espelhar(POSES["correr_b"])

# os ciclos (a ordem das chaves e o número de quadros de uma volta, a 24 por segundo) e as ações nomeadas que a criar() deixa prontas
CICLOS = {"andar": (["andar_a", "andar_b", "andar_c", "andar_d"], 28), "correr": (["correr_a", "correr_b", "correr_c", "correr_d"], 16)}
ACOES = {
    "soldado_sentar": [(1, "em_pe"), (14, "sentado")],
    "soldado_olhar_esquerda": [(1, "sentado"), (12, "sentado"), (30, "olha_esquerda")],
    "soldado_levantar_pulo": [(1, "olha_esquerda"), (6, "sentado"), (11, "levanta_pulo"), (17, "em_pe_alerta")],
    "soldado_jogar_movel": [(1, "correr_a"), (6, "joga_prep"), (11, "joga_movel"), (19, "correr_c")],
    "soldado_pe_de_cabra": [(1, "pe_de_cabra_a"), (12, "pe_de_cabra"), (18, "pe_de_cabra_a"), (28, "pe_de_cabra")],
    "soldado_bater_porta": [(1, "correr_a"), (5, "bate_prep"), (9, "bate_porta"), (18, "em_pe_alerta")],
}


# ======================================================================================== a pele (fora do Blender também)
def _camuflagem(rng, h, w, manchas=None, tons=MATA, raio=(1, 3)):
    """O padrão de mata do braco.py: manchas sorteadas, mais grossas que um pixel, em quatro tons."""
    import numpy as np
    base = rng.integers(0, 2, size=(h, w))
    for _ in range(manchas or max(4, h * w // 18)):
        cx, cy, r = rng.integers(0, w), rng.integers(0, h), rng.integers(raio[0], raio[1])
        cor = rng.integers(0, len(tons))
        yy, xx = np.ogrid[:h, :w]
        base[((xx - cx) ** 2 + (yy - cy) ** 2 * 0.6) <= r * r] = cor
    im = np.zeros((h, w, 3), np.uint8)
    for i, c in enumerate(tons):
        im[base == i] = c
    return im


def _faces_da_rede(w, h, d):
    """Os retângulos (coluna, linha, largura, altura) de cada face na rede da caixa (o jeito do jogo: em cima, o topo e o fundo; na
    faixa de baixo, a direita, a frente, a esquerda e as costas, em volta da caixa)."""
    return {"cima": (d, 0, w, d), "baixo": (d + w, 0, w, d), "dir": (0, d, d, h), "frente": (d, d, w, h),
            "esq": (d + w, d, d, h), "tras": (2 * d + w, d, w, h)}


def _pintar(tipo, w, h, d, rng):
    """A rede de uma peça (linhas de cima para baixo): a cor (RGB) e a aspereza."""
    import numpy as np
    W, H = 2 * d + 2 * w, d + h
    f = _faces_da_rede(w, h, d)
    cor = np.zeros((H, W, 3), np.uint8)
    asp = np.full((H, W), ASP["pano"], np.float32)

    def face(nome):
        c, l, ww, hh = f[nome]
        return slice(l, l + hh), slice(c, c + ww)

    def pinta(nome, arr, a=None):
        s = face(nome)
        cor[s] = arr
        if a is not None:
            asp[s] = a

    if tipo in ("braco", "antebraco", "coxa", "canela", "tronco"):
        cor[:] = _camuflagem(rng, H, W)
        if tipo == "antebraco":
            # o punho da manga e a luva (as 3 linhas de baixo dos lados), a costura e o nó dos dedos, como o braco.py
            for nome in ("dir", "frente", "esq", "tras"):
                rs, cs = face(nome)
                lin = list(range(rs.start, rs.stop))
                cor[lin[-4], cs] = PUNHO
                cor[lin[-3]:lin[-1] + 1, cs] = LUVA
                asp[lin[-3]:lin[-1] + 1, cs] = ASP["couro"]
                cor[lin[-3], cs.start:cs.stop:2] = COSTURA
                cor[lin[-1], cs.start + 1:cs.stop:2] = LUVA_CLARA
            pinta("baixo", LUVA, ASP["couro"])
            rs, cs = face("baixo")
            cor[rs.start + 1, cs.start + 1:cs.start + 3] = LUVA_CLARA
        if tipo == "tronco":
            # a gola da camiseta por baixo (o pescoço) e o vinco do meio
            rs, cs = face("frente")
            cor[rs.start, cs.start + 2:cs.stop - 2] = MATA[3]
            rs, cs = face("cima")
            cor[rs.start + 1:rs.stop - 1, cs.start + 2:cs.stop - 2] = PELE_SOMBRA
        if tipo == "canela":
            # a poeira do ermo na barra da calça
            for nome in ("dir", "frente", "esq", "tras"):
                rs, cs = face(nome)
                fim = rs.stop - 1
                m = rng.random(cs.stop - cs.start) < 0.5
                cor[fim, cs][m] = POEIRA
    elif tipo == "cabeca":
        cor[:] = PELE
        asp[:] = ASP["pele"]
        # o cabelo curto (o topo, as costas e o alto dos lados: o capacete cobre quase tudo)
        pinta("cima", CABELO, 0.8)
        rs, cs = face("tras")
        cor[rs.start:rs.start + 6, cs] = CABELO
        for nome in ("dir", "esq"):
            rs, cs = face(nome)
            cor[rs.start:rs.start + 3, cs] = CABELO
            # a orelha e a costeleta
            meio = cs.start + (cs.stop - cs.start) // 2
            cor[rs.start + 3, meio - 1:meio + 1] = PELE_SOMBRA
            cor[rs.start + 4, meio - 1] = PELE_SOMBRA
            # a barba por fazer embaixo
            cor[rs.start + 6:rs.stop, cs] = BARBA
            # a jugular do capacete (a fita escura descendo do lado)
            cor[rs.start + 3:rs.stop, cs.start + 4 if nome == "dir" else cs.start + 3] = FITA
        rs, cs = face("frente")
        r0, c0 = rs.start, cs.start
        rosto = np.array([PELE] * 64, np.uint8).reshape(8, 8, 3)
        rosto[0:2, :] = CABELO
        rosto[2, :] = PELE_SOMBRA                                      # a sombra da aba do capacete na testa
        rosto[3, 1:3] = CABELO
        rosto[3, 5:7] = CABELO                                          # as sobrancelhas
        rosto[4, :] = [PELE, OLHO_BRANCO, IRIS, PELE_SOMBRA, PELE_SOMBRA, IRIS, OLHO_BRANCO, PELE]
        rosto[5, 3:5] = PELE_SOMBRA                                     # o nariz
        rosto[5, 0] = rosto[5, 7] = PELE_SOMBRA
        rosto[6, 1:7] = BARBA
        rosto[6, 3:5] = BOCA
        rosto[7, 1:7] = BARBA
        rosto[4:8, 0] = FITA                                            # a jugular
        rosto[4:8, 7] = FITA
        cor[r0:r0 + 8, c0:c0 + 8] = rosto
        rs, cs = face("baixo")
        cor[rs, cs] = BARBA
    elif tipo in ("capacete", "capacete_nuca"):
        cor[:] = _camuflagem(rng, H, W, raio=(1, 4))
        asp[:] = ASP["capacete"]
        if tipo == "capacete":
            # a faixa elástica em volta (a 2ª linha de cima dos lados) e a borda de baixo mais escura
            for nome in ("dir", "frente", "esq", "tras"):
                rs, cs = face(nome)
                cor[rs.start + 1, cs] = FITA
                cor[rs.stop - 1, cs] = (cor[rs.stop - 1, cs] * 0.7).astype(np.uint8)
            rs, cs = face("frente")
            cor[rs.start + 1, cs.start + 2:cs.start + 4] = (110, 104, 70)       # o gato na faixa (o pano dobrado)
            rs, cs = face("baixo")
            cor[rs, cs] = MATA[3]
    elif tipo == "suporte":
        cor[:] = METAL
        asp[:] = ASP["metal"]
        rs, cs = face("frente")
        cor[rs.start, cs] = METAL_CLARO
    elif tipo in ("colete", "bolsos"):
        tons = np.array(COLETE, np.uint8)
        cor[:] = tons[rng.integers(0, 3, size=(H, W))]
        asp[:] = ASP["colete"]
        if tipo == "colete":
            # as fitas do MOLLE (linhas mais escuras a cada duas) na frente, nas costas e nos lados
            for nome in ("dir", "frente", "esq", "tras"):
                rs, cs = face(nome)
                for r in range(rs.start + 4, rs.stop - 1, 2):
                    cor[r, cs] = FITA
            # as alças do ombro (no topo) e a fivela do lado
            rs, cs = face("cima")
            cor[rs, cs.start + 1:cs.start + 3] = FITA
            cor[rs, cs.stop - 3:cs.stop - 1] = FITA
            for nome in ("dir", "esq"):
                rs, cs = face(nome)
                cor[rs.start + 6, cs.start + 2] = FIVELA
            # o painel do peito (sem nenhuma letra) e o rádio no ombro esquerdo
            rs, cs = face("frente")
            cor[rs.start + 1:rs.start + 3, cs.start + 2:cs.stop - 2] = COLETE[2]
            cor[rs.start + 1, cs.stop - 2] = METAL
        else:
            # três porta-carregadores: a tampa clara em cima, a divisa escura entre eles
            rs, cs = face("frente")
            for k in range(3):
                c = cs.start + k * 2 + (1 if k else 0)
                cor[rs.start, c:c + 2] = COLETE[2]
                cor[rs.start + 1, c:c + 2] = FIVELA if k == 1 else COLETE[2]
            for c in (cs.start + 2, cs.start + 4):
                cor[rs, c] = FITA
    elif tipo in ("mochila", "rolo"):
        tons = np.array(MOCHILA if tipo == "mochila" else [ROLO, (88, 80, 58), (108, 98, 72)], np.uint8)
        cor[:] = tons[rng.integers(0, 3, size=(H, W))]
        asp[:] = ASP["colete"]
        if tipo == "mochila":
            rs, cs = face("tras")
            cor[rs.start:rs.start + 3, cs] = MOCHILA[2]                     # a tampa
            cor[rs.start + 2, cs] = ALCA
            cor[rs, cs.start + 1] = ALCA                                    # as correias de compressão
            cor[rs, cs.stop - 2] = ALCA
            cor[rs.start + 3, cs.start + 1] = FIVELA
            cor[rs.start + 3, cs.stop - 2] = FIVELA
            cor[rs.start + 5:rs.start + 8, cs.start + 2:cs.stop - 2] = MOCHILA[1]   # o bolso de fora
            cor[rs.start + 5, cs.start + 2:cs.stop - 2] = ALCA
            rs, cs = face("frente")
            cor[rs, cs.start + 1] = ALCA                                    # as alças (o lado do corpo)
            cor[rs, cs.stop - 2] = ALCA
        else:
            for nome in ("dir", "frente", "esq", "tras", "cima", "baixo"):
                rs, cs = face(nome)
                if nome in ("frente", "tras", "cima", "baixo"):
                    cor[rs, cs.start + 1] = ALCA
                    cor[rs, cs.stop - 2] = ALCA
            for nome in ("dir", "esq"):
                rs, cs = face(nome)
                cor[rs, cs] = (88, 80, 58)
                cor[rs.start + (rs.stop - rs.start) // 2, cs.start + (cs.stop - cs.start) // 2] = (70, 64, 46)   # o rolo visto da ponta
    elif tipo == "cinto":
        cor[:] = CINTO
        asp[:] = ASP["colete"]
        rs, cs = face("frente")
        meio = cs.start + (cs.stop - cs.start) // 2
        cor[rs, meio - 1:meio + 1] = FIVELA
        asp[rs, meio - 1:meio + 1] = ASP["metal"]
        rs, cs = face("esq")
        cor[rs, cs.start + 1:cs.start + 4] = COLETE[0]                       # o cantil e a bolsinha do lado
    elif tipo == "bota":
        cor[:] = BOTA
        asp[:] = ASP["couro"]
        g = rng.random((H, W)) < 0.18
        cor[g] = BOTA_GASTA
        pinta("baixo", SOLA, 0.9)
        for nome in ("dir", "frente", "esq", "tras"):
            rs, cs = face(nome)
            cor[rs.stop - 1, cs] = SOLA
            m = rng.random(cs.stop - cs.start) < 0.45
            cor[rs.stop - 2, cs][m] = POEIRA
        rs, cs = face("frente")
        cor[rs.start, cs.start + 1:cs.stop - 1] = CADARCO
        cor[rs.start + 1, cs.start + 2] = CADARCO
        rs, cs = face("cima")
        cor[rs.start:rs.start + 2, cs.start + 1:cs.stop - 1] = CADARCO
    elif tipo == "joelheira":
        cor[:] = JOELHEIRA
        asp[:] = 0.7
        rs, cs = face("frente")
        cor[rs.start + 1, cs] = (52, 52, 46)
    elif tipo in ("lanterna", "lanterna_cabeca"):
        cor[:] = METAL
        asp[:] = ASP["metal"]
        if tipo == "lanterna":
            for nome in ("dir", "frente", "esq", "tras"):
                rs, cs = face(nome)
                cor[rs.start + 1:rs.start + 4, cs] = (40, 40, 38)           # a borracha da empunhadura
                cor[rs.start + 2, cs] = (30, 30, 28)
            rs, cs = face("frente")
            cor[rs.start + 1, cs.start] = (120, 40, 30)                     # o botão
        else:
            rs, cs = face("baixo")                                          # a lente: a ponta de baixo (ao longo do antebraço)
            cor[rs, cs] = LENTE
            asp[rs, cs] = ASP["lente"]
            cor[rs.start + 1, cs.start + 1] = (250, 248, 232)
    elif tipo in ("barra", "barra_ponta"):
        cor[:] = FERRO_VERMELHO if tipo == "barra" else FERRO
        asp[:] = 0.5
        if tipo == "barra":
            g = rng.random((H, W)) < 0.25
            cor[g] = (80, 30, 24)                                           # a tinta descascada
            g = rng.random((H, W)) < 0.12
            cor[g] = FERRO
    return cor, asp


def textura(semente=11):
    """O atlas da pele, 128 x 128: as redes de todas as peças e dos itens, empacotadas em prateleiras. Devolve (rgb, aspereza, rede):
    rede[nome] = (coluna, linha, w, h, d) da rede da peça no atlas (linhas de cima para baixo)."""
    import numpy as np
    rng = np.random.default_rng(semente)
    todas = [(n, tex, tipo) for n, _o, _c, tex, tipo in PARTES]
    for _osso, lista in ITENS.values():
        todas += [(n, tex, tipo) for n, _c, tex, tipo in lista]
    L = 128
    rgb = np.zeros((L, L, 3), np.uint8)
    rgb[:] = (24, 24, 22)                       # o que sobra do atlas: neutro (se a UV vazar, não aparece rosa)
    asp = np.full((L, L), 0.9, np.float32)
    rede = {}
    x = y = alto = 0
    for nome, (w, h, d), tipo in sorted(todas, key=lambda t: -(t[1][2] + t[1][1])):
        W, H = 2 * d + 2 * w, d + h
        if x + W > L:
            x, y, alto = 0, y + alto + 1, 0
        if y + H > L:
            raise ValueError("o atlas da pele não coube em 128 x 128")
        cor, a = _pintar(tipo, w, h, d, rng)
        rgb[y:y + H, x:x + W] = cor
        asp[y:y + H, x:x + W] = a
        rede[nome] = (x, y, w, h, d)
        x += W + 1
        alto = max(alto, H)
    return rgb, asp, rede


# ======================================================================================== dentro do Blender
def _bpy():
    import bpy
    return bpy


def _imagem(nome, rgb, nao_cor=False):
    import numpy as np
    bpy = _bpy()
    h, w = rgb.shape[:2]
    im = bpy.data.images.get(nome) or bpy.data.images.new(nome, w, h, alpha=True)
    if im.size[0] != w or im.size[1] != h:
        im.scale(w, h)
    if rgb.ndim == 2:
        rgba = np.concatenate([np.repeat(rgb[..., None], 3, -1), np.ones((h, w, 1), np.float32)], -1)
    else:
        rgba = np.concatenate([rgb.astype(np.float32) / 255.0, np.ones((h, w, 1), np.float32)], -1)
    # ⛑ 22/10/2026: o espaço de cor ANTES dos pixels: trocado depois, a imagem gerada volta a ser a preta (a aspereza toda 0 deixou as
    # faces de espelho, brancas de reflexo do chão)
    if nao_cor:
        im.colorspace_settings.name = "Non-Color"
    im.pixels.foreach_set(rgba[::-1].astype(np.float32).reshape(-1))
    im.pack()
    return im


def _material(nome, im_cor, im_asp):
    bpy = _bpy()
    m = bpy.data.materials.get(nome) or bpy.data.materials.new(nome)
    m.use_nodes = True
    nt = m.node_tree
    nt.nodes.clear()

    def no(tipo, x, y):
        n = nt.nodes.new(tipo)
        n.location = (x, y)
        return n

    out = no("ShaderNodeOutputMaterial", 700, 0)
    bsdf = no("ShaderNodeBsdfPrincipled", 400, 0)
    tex = no("ShaderNodeTexImage", -300, 150)
    tex.image = im_cor
    tex.interpolation = "Closest"
    ta = no("ShaderNodeTexImage", -300, -150)
    ta.image = im_asp
    ta.interpolation = "Closest"
    nt.links.new(tex.outputs["Color"], bsdf.inputs["Base Color"])
    nt.links.new(ta.outputs["Color"], bsdf.inputs["Roughness"])
    # o relevo do pixel pelo brilho (o mesmo do blender_mundo.py, mais leve: é pano)
    lum = no("ShaderNodeRGBToBW", 0, -300)
    nt.links.new(tex.outputs["Color"], lum.inputs[0])
    bump = no("ShaderNodeBump", 200, -300)
    bump.inputs["Strength"].default_value = 0.18
    bump.inputs["Distance"].default_value = 0.004
    nt.links.new(lum.outputs[0], bump.inputs["Height"])
    nt.links.new(bump.outputs[0], bsdf.inputs["Normal"])
    nt.links.new(bsdf.outputs[0], out.inputs["Surface"])
    return m


def _caixa(x0, y0, z0, x1, y1, z1, rede_peca, L=128):
    """Os 24 vértices (4 por face, cada face com os seus), as 6 faces e a UV de cada canto, com a face virada para fora."""
    c, l, w, h, d = rede_peca
    f = _faces_da_rede(w, h, d)
    # os cantos de cada face: em cima à esquerda, em cima à direita, embaixo à direita, embaixo à esquerda (vistos de fora)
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
        fc, fl, fw, fh = f[nome]
        u0, u1 = (c + fc) / L, (c + fc + fw) / L
        v0, v1 = 1 - (l + fl) / L, 1 - (l + fl + fh) / L
        i = len(verts)
        # a ordem que dá a normal para fora: em cima à esquerda, embaixo à esquerda, embaixo à direita, em cima à direita
        verts += [tl, bl, br, tr]
        uvs += [(u0, v0), (u0, v1), (u1, v1), (u1, v0)]
        faces.append((i, i + 1, i + 2, i + 3))
    return verts, faces, uvs


def _malha(nome, pecas, rede, material):
    """Uma malha com as caixas pedidas [(nome, osso, caixa)], com um grupo de vértices por osso (o peso 1)."""
    bpy = _bpy()
    verts, faces, uvs, grupos = [], [], [], {}
    for pn, osso, (x0, y0, z0, x1, y1, z1) in pecas:
        v, f, uv = _caixa(x0 * PX, y0 * PX, z0 * PX, x1 * PX, y1 * PX, z1 * PX, rede[pn])
        base = len(verts)
        verts += v
        faces += [tuple(base + k for k in fc) for fc in f]
        uvs += uv
        grupos.setdefault(osso, []).extend(range(base, base + len(v)))
    me = bpy.data.meshes.new(nome)
    me.from_pydata(verts, [], faces)
    camada = me.uv_layers.new(name="UVMap")
    for poly in me.polygons:
        for li in poly.loop_indices:
            camada.data[li].uv = uvs[me.loops[li].vertex_index]
    me.materials.append(material)
    me.update()
    ob = bpy.data.objects.new(nome, me)
    for osso, idx in grupos.items():
        vg = ob.vertex_groups.new(name=osso)
        vg.add(idx, 1.0, "REPLACE")
    return ob


def criar(colecao=None, nome="DD_soldado", semente=11, com_itens=True):
    """O soldado: o esqueleto (o objeto devolvido; os pés na origem, olhando para -Y), o corpo (filho dele, com o modificador de
    esqueleto) e os itens presos às mãos (a lanterna na esquerda, o pé de cabra na direita; escondidos até a cena pedir)."""
    bpy = _bpy()
    from mathutils import Matrix
    col = colecao or bpy.context.scene.collection
    rgb, asp, rede = textura(semente)
    mat = _material(nome + "_pele", _imagem(nome + "_pele", rgb), _imagem(nome + "_aspereza", asp, nao_cor=True))
    # o esqueleto
    dados = bpy.data.armatures.new(nome)
    dados.display_type = "STICK"
    arm = bpy.data.objects.new(nome, dados)
    col.objects.link(arm)
    vl = bpy.context.view_layer
    for o in list(vl.objects):
        if o is not None:                                  # o objeto apagado há pouco ainda aparece como None na lista
            o.select_set(False)
    vl.objects.active = arm
    arm.select_set(True)
    bpy.ops.object.mode_set(mode="EDIT")
    eb = {}
    for n, pai, cab, cau in OSSOS:
        b = dados.edit_bones.new(n)
        b.head = tuple(v * PX for v in cab)
        b.tail = tuple(v * PX for v in cau)
        b.roll = 0.0
        if pai:
            b.parent = eb[pai]
            b.use_connect = False
        b.use_deform = n not in ("raiz", "quadril", "mao_e", "mao_d")
        eb[n] = b
    bpy.ops.object.mode_set(mode="OBJECT")
    for pb in arm.pose.bones:
        pb.rotation_mode = "QUATERNION"
    # o corpo
    corpo = _malha(nome + "_corpo", [(n, o, c) for n, o, c, _t, _tp in PARTES], rede, mat)
    col.objects.link(corpo)
    corpo.parent = arm
    mod = corpo.modifiers.new("Esqueleto", "ARMATURE")
    mod.object = arm
    arm["dd_corpo"] = corpo.name
    # os itens: cada um um objeto preso ao osso da mão (o osso como pai), no lugar da pose de descanso
    if com_itens:
        for item, (osso, pecas) in ITENS.items():
            ob = _malha(f"{nome}_{item}", [(n, osso, c) for n, c, _t, _tp in pecas], rede, mat)
            col.objects.link(ob)
            ob.vertex_groups.clear()
            b = dados.bones[osso]
            pai = arm.matrix_world @ b.matrix_local @ Matrix.Translation((0, b.length, 0))
            ob.parent = arm
            ob.parent_type = "BONE"
            ob.parent_bone = osso
            ob.matrix_parent_inverse = Matrix.Identity(4)
            ob.matrix_basis = pai.inverted()
            ob.hide_render = True
            ob.hide_viewport = True
            arm[f"dd_{item}"] = ob.name
    pose(arm, "em_pe")
    return arm


def _q(arm, osso, graus):
    """A rotação (rx, ry, rz) em graus nos eixos do corpo, na ordem Y, X, Z, levada para o espaço do osso."""
    from mathutils import Euler
    rx, ry, rz = (math.radians(g) for g in graus)
    R = Euler((rx, ry, rz), "YXZ").to_matrix()
    M = arm.data.bones[osso].matrix_local.to_3x3()
    return (M.inverted() @ R @ M).to_quaternion()


def pose(arm, p, quadro=None):
    """Põe a pose (o nome em POSES ou o dicionário) e, com o quadro, grava a chave de todos os ossos."""
    from mathutils import Vector
    if isinstance(p, str):
        p = POSES[p]
    for pb in arm.pose.bones:
        if pb.name == "raiz":
            continue
        pb.rotation_quaternion = _q(arm, pb.name, p.get(pb.name, (0.0, 0.0, 0.0)))
        if pb.name == "quadril":
            d = Vector(p.get("quadril_loc", (0.0, 0.0, 0.0))) * PX
            pb.location = arm.data.bones["quadril"].matrix_local.to_3x3().inverted() @ d
        if quadro is not None:
            pb.keyframe_insert("rotation_quaternion", frame=quadro, group=pb.name)
            if pb.name == "quadril":
                pb.keyframe_insert("location", frame=quadro, group=pb.name)
    return arm


def animar(arm, chaves):
    """As poses nos quadros pedidos [(quadro, pose), ...], com a curva suave do Blender entre elas (o jeito do braco.py)."""
    for quadro, p in chaves:
        pose(arm, p, quadro)
    return arm


def ciclo(arm, nome, f0, f1, fase=0):
    """O ciclo (andar ou correr) repetido do quadro f0 ao f1; 'fase' (0 a 3) começa noutra chave (o pé trocado)."""
    chaves, volta = CICLOS[nome]
    passo = volta / len(chaves)
    k, f = fase, float(f0)
    while f <= f1 + 0.01:
        pose(arm, chaves[k % len(chaves)], int(round(f)))
        k += 1
        f += passo
    return arm


def itens(arm, lanterna=True, pe_de_cabra=False):
    """O que as mãos seguram (os itens nascem escondidos)."""
    bpy = _bpy()
    for item, vis in (("lanterna", lanterna), ("pe_de_cabra", pe_de_cabra)):
        ob = bpy.data.objects.get(arm.get(f"dd_{item}", ""))
        if ob:
            ob.hide_render = not vis
            ob.hide_viewport = not vis


def acoes(arm):
    """As ações nomeadas (o andar e o correr de uma volta; o sentar, o olhar, o levantar, o jogar o móvel, o pé de cabra e o bater
    a porta), guardadas no .blend para as cenas dos lotes seguintes; o esqueleto fica sem ação no fim."""
    bpy = _bpy()
    arm.animation_data_create()
    feitas = []
    pedidos = dict(ACOES)
    for nome, (chaves, volta) in CICLOS.items():
        passo = volta / len(chaves)
        pedidos["soldado_" + nome] = [(1 + int(round(i * passo)), c) for i, c in enumerate(chaves)] + [(1 + volta, chaves[0])]
    for nome, chaves in pedidos.items():
        act = bpy.data.actions.get(nome) or bpy.data.actions.new(nome)
        act.use_fake_user = True
        arm.animation_data.action = act
        animar(arm, chaves)
        feitas.append(nome)
    arm.animation_data.action = None
    pose(arm, "em_pe")
    return feitas


# ======================================================================================== a folha das poses
FOLHA = [("em_pe", "em pé (frente)", None), ("em_pe", "em pé (costas)", "costas"), ("andar_a", "andar", None),
         ("correr_a", "correr", None), ("sentado", "sentado no chão, de costas para a parede", "parede"),
         ("olha_esquerda", "vira a cabeça para a esquerda", "parede"), ("levanta_pulo", "levanta num pulo", None),
         ("joga_movel", "joga um móvel para trás", "costas3"), ("pe_de_cabra", "força o armário com o pé de cabra", "lado"),
         ("bate_porta", "bate a porta", "costas3"), ("em_pe_alerta", "em pé, alerta, com a lanterna", None)]


def _estudio(sc):
    """O fundo neutro: o chão, a parede de trás, três luzes de área e o mundo cinza; a câmera de 50 mm."""
    bpy = _bpy()
    w = bpy.data.worlds.new("DD_estudio")
    w.use_nodes = True
    bg = next(n for n in w.node_tree.nodes if n.bl_idname == "ShaderNodeBackground")
    bg.inputs[0].default_value = (0.20, 0.21, 0.22, 1)
    bg.inputs[1].default_value = 0.6
    sc.world = w
    m = bpy.data.materials.new("DD_estudio_chao")
    m.use_nodes = True
    b = next(n for n in m.node_tree.nodes if n.bl_idname == "ShaderNodeBsdfPrincipled")
    b.inputs["Base Color"].default_value = (0.13, 0.125, 0.12, 1)
    b.inputs["Roughness"].default_value = 0.9
    for nome, loc, esc in (("chao", (0, 0, 0), (4, 4, 1)), ("parede", (0, 0.40, 2), (4, 1, 2))):
        me = bpy.data.meshes.new("DD_" + nome)
        if nome == "chao":
            me.from_pydata([(-1, -1, 0), (1, -1, 0), (1, 1, 0), (-1, 1, 0)], [], [(0, 1, 2, 3)])
        else:
            me.from_pydata([(-1, 0, -1), (-1, 0, 1), (1, 0, 1), (1, 0, -1)], [], [(0, 1, 2, 3)])
        me.materials.append(m)
        ob = bpy.data.objects.new("DD_" + nome, me)
        ob.location = loc
        ob.scale = esc
        sc.collection.objects.link(ob)
    for nome, loc, en, tam in (("chave", (-2.0, -2.4, 3.0), 420, 1.6), ("preenche", (2.6, -1.6, 1.6), 140, 2.0),
                               ("recorte", (0.8, 2.4, 2.8), 220, 1.0)):
        ld = bpy.data.lights.new("DD_" + nome, "AREA")
        ld.energy = en
        ld.size = tam
        lo = bpy.data.objects.new("DD_" + nome, ld)
        lo.location = loc
        sc.collection.objects.link(lo)
        _mirar(lo, (0, 0, 0.9))
    cd = bpy.data.cameras.new("DD_camera")
    cd.lens = 50
    cam = bpy.data.objects.new("DD_camera", cd)
    sc.collection.objects.link(cam)
    sc.camera = cam
    return cam


def _mirar(ob, alvo):
    from mathutils import Vector
    d = Vector(alvo) - ob.location
    ob.rotation_euler = d.to_track_quat("-Z", "Y").to_euler()


def _vista(cam, tipo):
    """A câmera de cada quadro da folha: 3/4 de frente (o padrão), de costas, de lado ou de 3/4 de costas; a parede sai da frente quando
    a vista é de trás."""
    vistas = {None: ((-1.9, -3.2, 1.35), (0, 0, 0.86)), "costas": ((1.6, 3.4, 1.4), (0, 0, 0.88)),
              "parede": ((-1.6, -2.7, 0.95), (0, 0.05, 0.45)), "lado": ((-3.5, -0.9, 1.3), (0, -0.2, 0.9)),
              "costas3": ((2.0, 2.9, 1.5), (0, 0, 0.84))}
    pos, alvo = vistas[tipo]
    cam.location = pos
    _mirar(cam, alvo)


def folha_no_blender(saida_pasta, blend):
    """Dentro do Blender (-b --factory-startup): o soldado no estúdio, cada pose da FOLHA renderizada em baixa, e o .blend salvo com o
    soldado e as ações (sem o estúdio)."""
    bpy = _bpy()
    sc = bpy.context.scene
    for ob in list(bpy.data.objects):
        bpy.data.objects.remove(ob, do_unlink=True)
    col = bpy.data.collections.new("DD_soldado")
    sc.collection.children.link(col)
    arm = criar(col)
    feitas = acoes(arm)
    os.makedirs(os.path.dirname(blend), exist_ok=True)
    bpy.ops.wm.save_as_mainfile(filepath=blend, compress=True)
    print("SALVO", blend, feitas, flush=True)
    cam = _estudio(sc)
    sc.render.engine = "BLENDER_EEVEE"
    sc.eevee.taa_render_samples = 16
    sc.render.resolution_x = sc.render.resolution_y = 1600
    sc.render.resolution_percentage = 25
    sc.view_settings.view_transform = "AgX"
    parede = bpy.data.objects["DD_parede"]
    os.makedirs(saida_pasta, exist_ok=True)
    for i, (p, rotulo, vista) in enumerate(FOLHA):
        pose(arm, p)
        itens(arm, lanterna=p not in ("pe_de_cabra",), pe_de_cabra=p == "pe_de_cabra")
        # a parede fica atrás do soldado só no sentado (as costas encostadas); nas vistas de trás ela sai
        parede.hide_render = vista not in ("parede",)
        _vista(cam, vista)
        bpy.context.view_layer.update()
        sc.render.filepath = os.path.join(saida_pasta, f"pose_{i:02d}.png")
        bpy.ops.render.render(write_still=True)
        print("POSE OK", i, p, flush=True)


def folha():
    """Fora do Blender: roda o Blender (em segundo plano) e monta a folha com os rótulos e a pele ampliada."""
    from PIL import Image, ImageDraw, ImageFont
    pasta = os.path.join(PASTA, "conferencia", "soldado")
    blend = os.path.join(PASTA, "blend", "soldado.blend")
    cmd = [BLENDER, "-b", "--factory-startup", "-P", os.path.abspath(__file__), "--", "folha", pasta, blend]
    r = subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8", errors="replace")
    linhas = [l for l in r.stdout.splitlines() + r.stderr.splitlines() if any(k in l for k in ("POSE OK", "SALVO", "Error", "Traceback", "rror:"))]
    print("\n".join(linhas))
    if r.returncode:
        print(r.stdout[-3000:], r.stderr[-3000:])
    quadros = [os.path.join(pasta, f"pose_{i:02d}.png") for i in range(len(FOLHA))]
    quadros = [q for q in quadros if os.path.exists(q)]
    if not quadros:
        return
    lado = 400
    cols = 4
    n = len(quadros) + 1
    linhas_ = (n + cols - 1) // cols
    topo = 26
    im = Image.new("RGB", (cols * lado, linhas_ * (lado + topo) + 40), (18, 18, 18))
    d = ImageDraw.Draw(im)
    try:
        fonte = ImageFont.truetype(r"C:\Windows\Fonts\arial.ttf", 15)
        fonte_t = ImageFont.truetype(r"C:\Windows\Fonts\arialbd.ttf", 18)
    except OSError:
        fonte = fonte_t = ImageFont.load_default()
    d.text((10, 10), "Trailer 3 · o soldado em blocos (a pele nossa, por código) · as poses-base · conferência em baixa (EEVEE, 25 %)",
           fill=(255, 220, 0), font=fonte_t)
    for i, q in enumerate(quadros + ["pele"]):
        x, y = (i % cols) * lado, 40 + (i // cols) * (lado + topo)
        if q == "pele":
            rgb, _a, _r = textura()
            pele = Image.fromarray(rgb).resize((lado - 40, lado - 40), Image.NEAREST)
            im.paste(pele, (x + 20, y + topo + 20))
            d.text((x + 6, y + 4), "a pele (o atlas de 128 x 128, ampliado)", fill=(230, 230, 230), font=fonte)
            continue
        im.paste(Image.open(q).convert("RGB").resize((lado, lado)), (x, y + topo))
        d.text((x + 6, y + 4), FOLHA[i][1], fill=(230, 230, 230), font=fonte)
    saida = os.path.join(PASTA, "conferencia", "soldado_poses.png")
    im.save(saida)
    print("folha:", saida)


if __name__ == "__main__":
    if "bpy" in sys.modules and "--" in sys.argv:
        args = sys.argv[sys.argv.index("--") + 1:]
        if args and args[0] == "folha":
            folha_no_blender(args[1], args[2])
    elif "bpy" not in sys.modules:
        if sys.argv[1:2] == ["folha"]:
            folha()
        else:
            print(__doc__)
