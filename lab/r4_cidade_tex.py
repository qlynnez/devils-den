# -*- coding: utf-8 -*-
"""As TEXTURAS dos blocos da cidade da frente 4R (o lab/gera_4r.py as chama): a teresa, a escada, a mangueira e a corda da torre, a porta
giratoria, a gaiola de botijoes, a tabela de basquete, a cabine da policia, a pista de skate, o letreiro do posto de saude. Por codigo,
nada da Mojang; o tinto do cliente nas cinzas (a gaiola, a corda, a faixa da farda)."""
import math

import numpy as np

import gera_rua as g
from r4_base import chapa, opaca, rng, salvar, vazia

FONTE = {
    "U": ["1001", "1001", "1001", "1001", "1001", "1001", "0110"],
    "B": ["1110", "1001", "1001", "1110", "1001", "1001", "1110"],
    "S": ["0111", "1000", "1000", "0110", "0001", "0001", "1110"],
}


def letras(t, texto, x0, y0, cor, passo=5):
    for k, ch in enumerate(texto):
        for y, linha in enumerate(FONTE[ch]):
            for x, v in enumerate(linha):
                if v == "1":
                    t[y0 + y, x0 + k * passo + x, :3] = cor
                    t[y0 + y, x0 + k * passo + x, 3] = 255


def pano(nome, cor, listras=None):
    """O pano do lencol e do cobertor: a trama de 1 px, o encardido e as dobras (listras: as cores do colchao listrado)."""
    r = rng("pano/" + nome)
    t = vazia()
    for y in range(16):
        for x in range(16):
            c = np.array(cor if listras is None else listras[(x // 2) % len(listras)], float)
            c = c * (0.92 + 0.08 * ((x + y) % 2)) + (r.random() - 0.5) * 10
            if r.random() < 0.12:
                c = c * 0.8 + np.array((120, 110, 92)) * 0.2
            if y % 5 == 0 and r.random() < 0.6:
                c = c * 0.86
            t[y, x, :3] = c
            t[y, x, 3] = 255
    return t


def borda(t, cor, l=1):
    for k in range(l):
        t[k, :, :3] = cor
        t[15 - k, :, :3] = cor
        t[:, k, :3] = cor
        t[:, 15 - k, :3] = cor
    return t


def texturas():
    # a teresa: o lencol branco encardido, o cobertor azul desbotado, o colchao listrado (o azul e o branco do beliche de hoje)
    salvar(pano("lencol", (214, 208, 190)), "teresa_lencol")
    salvar(pano("cobertor", (98, 124, 156)), "teresa_cobertor")
    salvar(pano("colchao", None, [(196, 196, 186), (196, 196, 186), (70, 98, 150)]), "teresa_colchao")
    salvar(pano("no", (176, 168, 150)), "teresa_no")
    t = vazia()
    for k in range(16):
        y = int(8 + 6 * math.sin(k * 0.8))
        for dy in (0, 1):
            if 0 <= y + dy < 16:
                t[y + dy, k] = (150, 150, 146, 255)
    salvar(t, "concertina_ponta")
    # a escada: o aluminio, a madeira com a ponta vermelha
    salvar(chapa("aluminio", (178, 182, 184), 8, 0.06, 0.05), "aluminio")
    t = chapa("madeira_da_escada", (150, 112, 70), 14, 0.10)
    for y in range(16):
        t[y, :, :3] = t[y, :, :3] * (0.9 + 0.1 * ((y // 3) % 2))
    salvar(t, "madeira_da_escada")
    salvar(chapa("ponta_vermelha", (178, 44, 36), 10, 0.10), "ponta_vermelha")
    # a mangueira de lona (o bege encardido com a costura) e o engate de latao
    t = chapa("mangueira", (206, 196, 168), 8, 0.12)
    t[:, 7, :3] = t[:, 7, :3] * 0.82
    salvar(t, "mangueira")
    salvar(chapa("latao", (176, 140, 60), 14, 0.10, 0.05), "latao")
    # a corda (a trama em cinza claro: o tinto da cor) e o mosquetao
    t = vazia()
    r = rng("corda")
    for y in range(16):
        for x in range(16):
            v = (200 if (x + y) % 3 else 160) + (r.random() - 0.5) * 18
            t[y, x] = (v, v, v, 255)
    salvar(t, "corda")
    salvar(chapa("mosquetao", (150, 152, 156), 10, 0.05, 0.05), "mosquetao")
    # a porta giratoria: o inox escovado, o vidro fume (inteiro, trincado, estilhacado: so os cacos no caixilho), a borracha
    t = chapa("inox", (176, 178, 180), 6, 0.04, 0.05)
    for y in range(0, 16, 3):
        t[y, :, :3] = t[y, :, :3] * 0.94
    salvar(t, "inox")
    salvar(chapa("inox_amassado", (148, 150, 152), 24, 0.12, 0.12), "inox_amassado")
    for nome, quebra in (("vidro_fume", 0), ("vidro_trincado", 1), ("vidro_estilhacado", 2)):
        t = vazia()
        r = rng(nome)
        t[:, :] = (62, 74, 78, 110 if quebra < 2 else 0)
        if quebra == 1:
            for _ in range(3):
                x, y = 8 + int(r.integers(-3, 4)), 8 + int(r.integers(-3, 4))
                for _s in range(12):
                    ang = r.random() * 6.28
                    for d in range(1, 9):
                        px, py = int(x + math.cos(ang) * d), int(y + math.sin(ang) * d)
                        if 0 <= px < 16 and 0 <= py < 16:
                            t[py, px] = (200, 210, 214, 230)
        if quebra == 2:
            for x in range(16):
                for y in (0, 1, 14, 15):
                    if r.random() < 0.7:
                        t[y, x] = (96, 110, 116, 200)
            for y in range(16):
                for x in (0, 1, 14, 15):
                    if r.random() < 0.6:
                        t[y, x] = (96, 110, 116, 200)
            for _ in range(10):
                x, y = int(r.integers(2, 14)), int(r.integers(0, 4))
                t[y, x] = (176, 192, 198, 230)
        salvar(t, nome)
    salvar(chapa("borracha", (36, 36, 38), 6, 0.08), "borracha")
    # a gaiola: a grade de barras (o recorte; o tinto), a chapa da base, o botijao (o aco azul e o cinza), o cadeado
    t = vazia()
    for y in range(16):
        for x in range(16):
            if x % 4 == 0 or y % 4 == 0:
                v = 214 + (x * 7 + y * 3) % 20
                t[y, x] = (v, v, v, 255)
    salvar(t, "grade_da_gaiola")
    salvar(chapa("chapa_da_gaiola", (206, 206, 202), 12, 0.15, 0.15), "chapa_da_gaiola")
    salvar(chapa("botijao_azul", (54, 96, 150), 10, 0.10), "botijao_azul")
    salvar(chapa("botijao_cinza", (120, 124, 126), 10, 0.10), "botijao_cinza")
    salvar(chapa("ferro_escuro", (60, 60, 62), 10, 0.08), "ferro_escuro")
    # a tabela: o compensado branco rachado, o acrilico encardido, a chapa furada; o quadrado pintado; o aro; o poste; a rede de corrente
    for nome, base, furo in (("tabela_compensado", (222, 220, 210), False), ("tabela_acrilico", (192, 204, 198), False),
                             ("tabela_chapa", (150, 154, 156), True)):
        t = chapa(nome, base, 10, 0.18, 0.08)
        r = rng(nome + "/linhas")
        for x in range(4, 12):
            t[6, x, :3] = (36, 36, 36)
            t[12, x, :3] = (36, 36, 36)
        for y in range(6, 13):
            t[y, 4, :3] = (36, 36, 36)
            t[y, 11, :3] = (36, 36, 36)
        borda(t, (36, 36, 36))
        if nome == "tabela_compensado":
            y = 3
            for x in range(16):
                y = max(1, min(14, y + int(r.integers(-1, 2))))
                t[y, x, :3] = t[y, x, :3] * 0.55
        if furo:
            for y in range(1, 15, 2):
                for x in range(1, 15, 2):
                    if t[y, x, 0] > 60:
                        t[y, x, 3] = 0
        salvar(t, nome)
    salvar(chapa("aro_laranja", (214, 96, 36), 10, 0.10), "aro_laranja")
    salvar(chapa("poste_da_tabela", (130, 136, 140), 10, 0.10, 0.10), "poste_da_tabela")
    t = vazia()
    for y in range(16):
        for x in range(16):
            if (x + y) % 4 == 0 or (x - y) % 4 == 0:
                t[y, x] = (156, 156, 152, 255)
    salvar(t, "rede_de_corrente")
    # a cabine da policia: a chapa branca com as juntas, a faixa (o tinto: a cor da farda), a porta de aco, o teto, a estrela, as lentes
    t = chapa("cabine", (226, 226, 222), 8, 0.10, 0.10)
    t[:, 0, :3] = t[:, 0, :3] * 0.82
    salvar(t, "cabine")
    t = vazia()
    t[:, :] = (205, 205, 205, 255)
    t[0, :, :3] = (244, 244, 244)
    t[15, :, :3] = (244, 244, 244)
    salvar(t, "faixa_da_farda")
    salvar(chapa("porta_da_cabine", (146, 152, 156), 10, 0.10, 0.10), "porta_da_cabine")
    salvar(chapa("teto_da_cabine", (210, 210, 206), 10, 0.20, 0.0), "teto_da_cabine")
    t = chapa("estrela", (226, 226, 222), 6, 0.06, 0.0)
    # a estrela de cinco pontas cheia (o poligono dos 10 vertices: as pontas em 7 e os vales em 2,9 do meio)
    vertices = []
    for k in range(10):
        a = -math.pi / 2 + k * math.pi / 5
        rr = 7.0 if k % 2 == 0 else 2.9
        vertices.append((7.5 + math.cos(a) * rr, 8.2 + math.sin(a) * rr))
    for y in range(16):
        for x in range(16):
            px, py, dentro = x + 0.5, y + 0.5, False
            for i in range(10):
                (x1, y1), (x2, y2) = vertices[i], vertices[(i + 1) % 10]
                if (y1 > py) != (y2 > py) and px < (x2 - x1) * (py - y1) / (y2 - y1) + x1:
                    dentro = not dentro
            if dentro:
                t[y, x, :3] = (200, 164, 52)
    borda(t, (40, 60, 120))
    salvar(t, "estrela_da_cabine")
    salvar(chapa("lente_vermelha", (120, 30, 30), 10, 0.06, 0.0), "lente_vermelha")
    salvar(chapa("lente_azul", (34, 52, 110), 10, 0.06, 0.0), "lente_azul")
    # a pista de skate: o concreto liso, o coping (o aco e o enferrujado), a areia
    salvar(chapa("concreto_da_pista", (176, 174, 168), 10, 0.10, 0.04, poeira=(140, 132, 118)), "concreto_da_pista")
    salvar(chapa("coping", (156, 160, 164), 8, 0.05, 0.05), "coping")
    salvar(chapa("coping_ferrugem", (126, 86, 56), 16, 0.20, 0.05), "coping_ferrugem")
    t = chapa("areia_da_pista", (196, 176, 130), 18, 0.15, 0.0)
    r = rng("ondas")
    for x in range(16):
        y = int(4 + 3 * math.sin(x * 0.7 + r.random()))
        t[y, x, :3] = t[y, x, :3] * 0.9
        t[(y + 7) % 16, x, :3] = t[(y + 7) % 16, x, :3] * 0.92
    salvar(t, "areia_da_pista")
    # o letreiro do posto: o pictograma (a casinha com a cruz vermelha) e o "UBS"; o desbotado
    azul = (40, 110, 168)
    for desbotado in (0, 1):
        t = borda(chapa("posto_fundo", (232, 232, 226), 6, 0.06, 0.0), azul)
        casa = [(x, y) for x in range(3, 13) for y in range(7, 14) if x in (3, 12) or y == 13]
        casa += [(8 - k, 2 + k) for k in range(6)] + [(7 + k, 2 + k) for k in range(6)]
        for x, y in casa:
            t[y, x, :3] = azul
        for x in range(6, 10):
            for y in range(9, 11):
                t[y, x, :3] = (200, 40, 40)
        for x in range(7, 9):
            for y in range(8, 12):
                t[y, x, :3] = (200, 40, 40)
        if desbotado:
            t = opaca(g.desbotar(t[..., :3], 0.4, "posto0"))
            for y in range(9, 16):
                for x in range(25 - y, 16):
                    t[y, x, :3] = t[y, x, :3] * 0.55 + np.array((120, 110, 96)) * 0.45
        salvar(t, "letreiro_posto_0_%d" % desbotado)
        t = borda(chapa("posto_fundo", (232, 232, 226), 6, 0.06, 0.0), azul)
        letras(t, "UBS", 1, 5, azul)
        if desbotado:
            t = opaca(g.desbotar(t[..., :3], 0.4, "posto1"))
        salvar(t, "letreiro_posto_1_%d" % desbotado)
    salvar(chapa("painel_branco", (228, 228, 222), 8, 0.08, 0.06), "painel_branco")
