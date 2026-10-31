# -*- coding: utf-8 -*-
"""GERA OS BLOCOS MIÚDOS DA FRENTE 2C (a decoração parte 3, a onda 2, 30/10/2026; mod Carros): as texturas (por código, 16 x 16), os modelos de
bloco, os blockstates, os nomes e a tag da picareta dos seis BlocoMiudo novos (a FORMA de 0 a 2, a COR de 0 a 3, a FACING; o molde é o
lab/gera_destrocos.py, da mala e da chapa retorcida de hoje). Arte NOSSA, do zero; sem letra, sem marca, sem número.

- `mala_de_bordo` (a lista §3.5, `mala_rigida`, AE 22): a mala rígida de rodinhas pequena (0,55 x 0,35 x 0,23 m: 9 x 6 x 4 px), o casco com as
  nervuras, as 4 rodinhas, o puxador telescópico; as formas: de pé com o puxador ERGUIDO (até 15 px), de pé com ele recolhido, deitada; as
  cores: a preta, o grafite, o azul-marinho e a vermelha (a rara);
- `mala_grande` (a mesma linha): a grande (0,75 x 0,5 x 0,3 m: 12 x 8 x 5 px); as formas: de pé, deitada, ABERTA COMO CONCHA (as duas metades,
  as fitas em X, a roupa dobrada); as cores: a preta, a prata, a EMBRULHADA no filme verde e a rosa (a rara);
- `bolsa_de_viagem` (a lista §3.5, AE 23): a bolsa mole de lona (10 x 5 x 5 px, as alças); as formas: cheia, murcha, aberta com a roupa
  saindo; as cores: a preta, a marinho, a esportiva vermelha com a faixa e a SACOLA XADREZ (o vermelho, o azul e o branco desbotados);
- `carrinho_de_bordo` (a lista §3.5, AE 38): o carrinho de serviço de bordo (5 x 13 px e 16 de alto), o alumínio com os rebites, a trava
  vermelha, o pedal, as rodinhas; as formas: de pé fechado, de pé com a porta aberta (as prateleiras vazias), tombado com as gavetinhas e os
  copinhos espalhados; as cores: o alumínio, o amassado, o cinza e o sujo de areia;
- `desencarcerador` (a lista §3.2, EM 26; "mora no Carros, como a mala"): as ferramentas hidráulicas de resgate; as formas: o ALARGADOR (a
  pinça expansora com as garras de aço), o CORTADOR (o tesourão de lâminas curvas), o CONJUNTO (a motobomba na armação de tubo, ligada às
  duas pelas mangueiras); as cores do equipamento de resgate: o amarelo, o laranja, o amarelo desbotado e o vermelho;
- `bolsa_de_resgate` (a lista §3.4, `socorro_na_marquise`, SA 37): a mochila de resgate de lona (8 x 6 x 5 px, os bolsos, as fitas pretas),
  VAZIA; as formas: fechada, aberta com os bolsos abertos, tombada de lado; as cores: a laranja, a vermelha, a laranja desbotada e a azul.

A decoração empresta os blocos (o terminal, a restituição, a fila: a 2A; a garagem do quartel), como empresta a mala de hoje.

    python lab/gera_miudos_2c.py
"""
import json
import os
import zlib

import numpy as np
from PIL import Image

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DESTINO = os.path.join(RAIZ, "mods", "carros", "src", "main", "resources")
ASSETS = os.path.join(DESTINO, "assets", "devilsden_carros")
TEXTURAS = os.path.join(ASSETS, "textures", "block")
TAG = os.path.join(DESTINO, "data", "minecraft", "tags", "blocks", "mineable", "pickaxe.json")
NS = "devilsden_carros:"
FACINGS = {"north": 0, "east": 90, "south": 180, "west": 270}
ESCRITOS = []

# o bloco: as formas (os nomes dos modelos, de 0 a 2), as cores (o nome e o pedido da textura de cada uma, de 0 a 3) e os nomes do jogo
BLOCOS = {
    "mala_de_bordo": (("de_pe_erguida", "de_pe", "deitada"),
                      (("preta", "casco", (44, 44, 46)), ("grafite", "casco", (78, 80, 84)), ("marinho", "casco", (40, 54, 84)),
                       ("vermelha", "casco", (134, 44, 40))),
                      ("Mala de bordo", "Carry-on suitcase")),
    "mala_grande": (("de_pe", "deitada", "aberta"),
                    (("preta", "casco", (44, 44, 46)), ("prata", "casco", (150, 152, 154)), ("embrulhada", "filme", (40, 44, 46)),
                     ("rosa", "casco", (176, 120, 136))),
                    ("Mala grande", "Large suitcase")),
    "bolsa_de_viagem": (("cheia", "murcha", "aberta"),
                        (("preta", "lona", (42, 42, 42)), ("marinho", "lona", (36, 48, 78)), ("esportiva", "esportiva", (150, 42, 38)),
                         ("xadrez", "xadrez", (0, 0, 0))),
                        ("Bolsa de viagem", "Travel bag")),
    "carrinho_de_bordo": (("fechado", "aberto", "tombado"),
                          (("aluminio", "aluminio", (160, 162, 162)), ("amassado", "amassado", (150, 152, 152)), ("cinza", "aluminio", (112, 114, 116)),
                           ("areia", "areia", (158, 156, 150))),
                          ("Carrinho de bordo", "Airline trolley")),
    "desencarcerador": (("alargador", "cortador", "conjunto"),
                        (("amarelo", "ferramenta", (222, 182, 40)), ("laranja", "ferramenta", (222, 112, 30)),
                         ("amarelo_desbotado", "ferramenta", (196, 170, 92)), ("vermelho", "ferramenta", (196, 60, 40))),
                        ("Desencarcerador", "Hydraulic rescue tool")),
    "bolsa_de_resgate": (("fechada", "aberta", "tombada"),
                         (("laranja", "resgate", (204, 98, 36)), ("vermelha", "resgate", (164, 40, 36)),
                          ("laranja_desbotada", "resgate", (178, 120, 82)), ("azul", "resgate", (44, 72, 128))),
                         ("Bolsa de resgate", "Rescue bag")),
}
# os que pedem a picareta (o metal); as malas e as bolsas saem com a mão
DE_METAL = ("carrinho_de_bordo", "desencarcerador")


def escrever(pasta, nome, obj):
    os.makedirs(pasta, exist_ok=True)
    with open(os.path.join(pasta, nome + ".json"), "w", encoding="utf-8", newline="\n") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")
    ESCRITOS.append(nome)


def tex(nome):
    return NS + "block/" + nome


def salvar(arr, nome):
    os.makedirs(TEXTURAS, exist_ok=True)
    Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8), "RGBA").save(os.path.join(TEXTURAS, nome + ".png"), optimize=True)


def rng(nome):
    return np.random.default_rng(zlib.crc32(("miudos2c/" + nome).encode("utf-8")))


# ======================================================================================================== as texturas


def base(nome, cor, grao=12):
    r = rng(nome)
    t = np.zeros((16, 16, 4), float)
    c = np.array(cor, float)
    desbote = r.random((16, 16)) * 0.10
    ruido = (r.random((16, 16)) - 0.5) * grao
    for k in range(3):
        t[..., k] = c[k] * (1.0 + desbote) + ruido
    t[..., 3] = 255
    return t, r


def poeira(t, r, frac=0.08, cor=(150, 144, 132)):
    p = r.random((16, 16)) < frac
    t[p, :3] = t[p, :3] * 0.5 + np.array(cor) * 0.5


def textura(nome, estilo, cor):
    t, r = base(nome, cor)
    escuro = np.array(cor, float) * 0.55
    if estilo == "casco":
        # o casco rígido: as nervuras verticais (o relevo de 1 px: a linha clara e a escura), o zíper do meio, os riscos
        for x in range(1, 16, 3):
            t[:, x, :3] = np.clip(t[:, x, :3] * 1.18, 0, 255)
            t[:, (x + 1) % 16, :3] = t[:, (x + 1) % 16, :3] * 0.82
        for _ in range(5):
            y, x0, n = int(r.integers(16)), int(r.integers(12)), int(r.integers(2, 5))
            t[y, x0:x0 + n, :3] = np.clip(t[y, x0:x0 + n, :3] + 40, 0, 255)
        poeira(t, r, 0.05)
    elif estilo == "filme":
        # a mala embrulhada no filme verde: o casco escuro por baixo e o plástico verde translúcido em faixas cruzadas, brilhando
        verde = np.array((92, 150, 96), float)
        for y in range(16):
            for x in range(16):
                faixa = ((x + y) // 3) % 2 == 0 or ((x - y) // 4) % 3 == 0
                a = 0.75 if faixa else 0.55
                t[y, x, :3] = t[y, x, :3] * (1 - a) + verde * a
        brilho = r.random((16, 16)) < 0.08
        t[brilho, :3] = (176, 214, 176)
    elif estilo == "lona":
        # a lona: a trama (a linha de cima e a de baixo alternadas), o zíper em cima, a costura das alças
        for y in range(16):
            for x in range(16):
                if (x + y) % 2 == 0:
                    t[y, x, :3] = t[y, x, :3] * 0.94
        dobra = r.random((16, 16)) < 0.06
        t[dobra, :3] = t[dobra, :3] * 0.8
        poeira(t, r, 0.07)
    elif estilo == "esportiva":
        t[...] = textura(nome + "_l", "lona", cor)
        t[9:11, :, :3] = (196, 194, 186)
    elif estilo == "xadrez":
        # a sacola xadrez: o xadrez de vermelho, azul e branco desbotados (as listras de 3 px que se cruzam)
        cores = [np.array(c, float) for c in ((176, 52, 46), (214, 210, 198), (52, 74, 150))]
        for y in range(16):
            for x in range(16):
                a = cores[(x // 5) % 3]
                b = cores[(y // 5) % 3]
                t[y, x, :3] = (a * 0.55 + b * 0.45) + (r.random(3) - 0.5) * 10
                if x % 5 == 4 or y % 5 == 4:
                    t[y, x, :3] = t[y, x, :3] * 0.7
        poeira(t, r, 0.05)
    elif estilo in ("aluminio", "amassado", "areia"):
        # o alumínio escovado (as listras horizontais), os rebites na beira, a trava vermelha
        for y in range(16):
            t[y, :, :3] = t[y, :, :3] * (0.94 + 0.06 * ((y * 7) % 3) / 2)
        for x in range(1, 16, 4):
            t[1, x, :3] = (96, 96, 96)
            t[14, x, :3] = (96, 96, 96)
        t[6:9, 13:15, :3] = (150, 40, 34)
        if estilo == "amassado":
            for _ in range(4):
                y, x = int(r.integers(2, 14)), int(r.integers(2, 13))
                t[y:y + 2, x:x + 3, :3] = t[y:y + 2, x:x + 3, :3] * 0.72
        if estilo == "areia":
            poeira(t, r, 0.30, (170, 150, 112))
            t[11:, :, :3] = t[11:, :, :3] * 0.6 + np.array((170, 150, 112)) * 0.4
    elif estilo == "ferramenta":
        # o metal pintado da ferramenta (o desbote, as lascas mostrando o aço)
        lascas = r.random((16, 16)) < 0.07
        t[lascas, :3] = (120, 120, 116)
        poeira(t, r, 0.05)
    elif estilo == "resgate":
        # a lona da bolsa de resgate: a faixa refletiva cinza, as fitas pretas, o zíper
        t[6:8, :, :3] = (176, 176, 170)
        for x in (3, 12):
            t[:, x, :3] = (30, 30, 30)
        t[1, 1:15, :3] = (34, 34, 34)
        poeira(t, r, 0.05)
    return t


def texturas_comuns():
    """As texturas que todas as formas usam: o plástico preto (as rodinhas, as alças), o alumínio do puxador, o aço das garras, a mangueira
    preta, a roupa (a da mala de hoje: mala_roupa, do lab/gera_destrocos.py), o escuro de dentro e os copinhos."""
    t, r = base("preto", (32, 32, 32), 8)
    salvar(t, "m2c_preto")
    t, r = base("puxador", (170, 172, 174), 10)
    t[:, ::4, :3] = t[:, ::4, :3] * 0.8
    salvar(t, "m2c_puxador")
    t, r = base("aco", (118, 120, 120), 14)
    salvar(t, "m2c_aco")
    t, r = base("dentro", (46, 44, 42), 10)
    salvar(t, "m2c_dentro")
    t, r = base("copinhos", (220, 218, 210), 10)
    for _ in range(10):
        y, x = int(r.integers(16)), int(r.integers(16))
        t[y, x, :3] = (190, 60, 50)
    salvar(t, "m2c_copinhos")


# ========================================================================================================== os modelos


def caixa(de, ate, textura, faces=("north", "south", "east", "west", "up", "down"), rot=None):
    """Um elemento: a UV de cada face é a do tamanho dela (a textura é um retalho do material)."""
    e = {"from": [round(v, 3) for v in de], "to": [round(v, 3) for v in ate], "faces": {}}
    for f in faces:
        if f in ("north", "south"):
            u = [de[0], 16 - ate[1], ate[0], 16 - de[1]]
        elif f in ("east", "west"):
            u = [de[2], 16 - ate[1], ate[2], 16 - de[1]]
        else:
            u = [de[0], de[2], ate[0], ate[2]]
        e["faces"][f] = {"uv": [round(min(16.0, max(0.0, v)), 3) for v in u], "texture": textura}
    if rot:
        e["rotation"] = rot
    return e


def rodinhas(x0, x1, z0, z1):
    return [caixa((x, 0, z), (x + 1, 1, z + 1), "#preto") for x in (x0, x1 - 1) for z in (z0, z1 - 1)]


# ----- a mala de bordo e a grande: o CASCO DURO retangular, as quinas pretas, as 4 rodinhas, a alça de cima e o PUXADOR TELESCÓPICO.
# ⛑ 30/10/2026 (a revisão do integrador: "virou uma bolha redonda"): maiores no bloco (a de bordo 7 x 10,5 x 4,5 px, a grande 9 x 13,5 x
# 5,5) e com o que faz ler mala: as quinas, as rodinhas por baixo, a alça e as duas hastes do puxador; o casco sem a faixa do meio
def mala_de_pe(w, h, d, puxador):
    x0, z0 = 8 - w / 2, 8 - d / 2
    x1, z1 = x0 + w, z0 + d
    els = [caixa((x0, 1, z0), (x1, 1 + h, z1), "#casco")]
    # as quinas de baixo e de cima (o plástico preto, um pouco para fora do casco)
    for x in (x0 - 0.25, x1 - 1.25):
        for z in (z0 - 0.25, z1 - 1.25):
            els.append(caixa((x, 1, z), (x + 1.5, 2.2, z + 1.5), "#preto"))
            els.append(caixa((x, h - 0.2, z), (x + 1.5, 1 + h, z + 1.5), "#preto"))
    # as 4 rodinhas debaixo das quinas
    for x in (x0 + 0.2, x1 - 1.2):
        for z in (z0 + 0.2, z1 - 1.2):
            els.append(caixa((x, 0, z), (x + 1, 1, z + 1), "#preto"))
    # a alça de cima (o meio do tampo) e a do lado
    els.append(caixa((8 - 1.5, 1 + h, 8 - 0.5), (8 + 1.5, 1.8 + h, 8 + 0.5), "#preto"))
    els.append(caixa((x1, 1 + h * 0.45, 8 - 1.2), (x1 + 0.6, 1 + h * 0.45 + 1, 8 + 1.2), "#preto"))
    # o puxador telescópico atrás: as duas hastes e a pega (erguido: em cima da mala; recolhido: só a pega rente ao tampo)
    zp = z1 - 1.1
    alto = 1 + h + (4.2 if puxador else 0)
    if puxador:
        for x in (x0 + 1.2, x1 - 2.0):
            els.append(caixa((x, 1 + h, zp), (x + 0.8, alto, zp + 0.8), "#puxador"))
    els.append(caixa((x0 + 1, alto, zp - 0.1), (x1 - 1, alto + 0.9, zp + 0.9), "#preto"))
    return els


def mala_deitada(w, h, d):
    # deitada de costas: o comprimento (h) em z, a largura (w) em x, a grossura (d) em y; as rodinhas na ponta de baixo, o puxador na de cima
    x0, z0 = 8 - w / 2, 8 - h / 2
    x1, z1 = x0 + w, z0 + h
    els = [caixa((x0, 0, z0), (x1, d, z1), "#casco")]
    for x in (x0 - 0.25, x1 - 1.25):
        for z in (z0 - 0.25, z1 - 1.25):
            els.append(caixa((x, 0, z), (x + 1.5, 1.2, z + 1.5), "#preto"))
    # as rodinhas na ponta (para fora do casco, deitadas)
    for x in (x0 + 0.2, x1 - 1.2):
        for y in (0.3, d - 1.3):
            els.append(caixa((x, y, z0 - 1), (x + 1, y + 1, z0), "#preto"))
    # o puxador recolhido na outra ponta e a alça no tampo (agora em cima)
    els.append(caixa((x0 + 1, d - 1.6, z1), (x1 - 1, d - 0.7, z1 + 0.9), "#preto"))
    els.append(caixa((8 - 1.5, d, 8 - 0.5), (8 + 1.5, d + 0.8, 8 + 0.5), "#preto"))
    return els


def mala_aberta():
    # as duas metades do casco abertas como concha, lado a lado, a roupa dobrada dentro, as fitas em X na metade de cima
    els = [caixa((2, 0, 2), (14, 2.5, 8), "#casco"), caixa((2.5, 2.5, 2.5), (13.5, 3, 7.5), "#roupa", faces=("north", "south", "east", "west", "up")),
           caixa((2, 0, 8.5), (14, 2, 14.5), "#casco")]
    els.append(caixa((2.5, 2, 9), (13.5, 2.3, 9.6), "#preto", rot={"origin": [8, 2, 11.5], "axis": "y", "angle": 22.5}))
    els.append(caixa((2.5, 2, 13.4), (13.5, 2.3, 14), "#preto", rot={"origin": [8, 2, 11.5], "axis": "y", "angle": -22.5}))
    els.append(caixa((14.2, 0, 3), (15.8, 0.6, 10), "#roupa", faces=("north", "south", "east", "west", "up")))
    return els


# ----- a bolsa de viagem: a BOLSA MOLE de lona (o corpo arredondado em três camadas, as pontas franzidas, o zíper em cima, as duas alças em
# arco unidas pela pega); a murcha, achatada com as alças caídas; a aberta, com o zíper aberto e a roupa saindo. ⛑ 30/10/2026 (a revisão do
# integrador: "parece uma pilha de lajes listradas"): o volume mole e as alças; a lona sem as listras; a sacola xadrez no xadrez grande
def bolsa(forma):
    if forma == "murcha":
        els = [caixa((2.5, 0, 5), (13.5, 1.5, 11), "#bolsa"), caixa((3, 1.5, 5.5), (13, 2.8, 10.5), "#bolsa"),
               caixa((2, 0.2, 5.8), (2.5, 2.2, 10.2), "#bolsa"), caixa((13.5, 0.2, 5.8), (14, 2.2, 10.2), "#bolsa")]
        # as alças caídas de lado, no chão, e o zíper
        els += [caixa((5, 0, 11), (11, 0.5, 12.5), "#preto"), caixa((5.5, 2.8, 7.6), (10.5, 3.2, 8.4), "#preto")]
        return els
    alto = 6.0 if forma == "cheia" else 4.5
    els = [caixa((3, 0, 6), (13, 1, 10), "#bolsa"), caixa((3, 1, 5), (13, alto - 1, 11), "#bolsa"),
           caixa((3, alto - 1, 6), (13, alto, 10), "#bolsa"),
           # as pontas franzidas (a lona recolhida nas cabeceiras)
           caixa((2.3, 0.6, 5.8), (3, alto - 0.6, 10.2), "#bolsa"), caixa((13, 0.6, 5.8), (13.7, alto - 0.6, 10.2), "#bolsa")]
    if forma == "cheia":
        # o zíper fechado ao comprido do tampo e as alças em arco (de um lado ao outro), unidas pela pega no meio
        els.append(caixa((3.5, alto, 7.8), (12.5, alto + 0.2, 8.2), "#preto"))
        for x in (5.5, 9.7):
            els.append(caixa((x, alto - 1.5, 4.6), (x + 0.8, alto + 2.2, 5.2), "#preto"))
            els.append(caixa((x, alto - 1.5, 10.8), (x + 0.8, alto + 2.2, 11.4), "#preto"))
            els.append(caixa((x, alto + 2.2, 4.6), (x + 0.8, alto + 2.8, 11.4), "#preto"))
        els.append(caixa((5.3, alto + 2.0, 7.2), (10.7, alto + 3.0, 8.8), "#preto"))
    else:
        # aberta: o vão escuro do zíper aberto, a roupa saindo pela boca e caída no chão do lado, as alças caídas
        els.append(caixa((4, alto, 6.5), (12, alto + 0.1, 9.5), "#dentro", faces=("up",)))
        els.append(caixa((5, alto, 7), (10, alto + 1.2, 9.6), "#roupa", faces=("north", "south", "east", "west", "up")))
        els.append(caixa((6, 0, 11), (13, 1, 14.5), "#roupa", faces=("north", "south", "east", "west", "up")))
        for x in (5.5, 9.7):
            els.append(caixa((x, 0, 3.5), (x + 0.8, 0.5, 6), "#preto"))
    return els


# ----- o carrinho de bordo (5 x 13 px, 16 de alto)
def carrinho(forma):
    if forma == "tombado":
        # deitado de lado (o comprimento em z, o alto em x), a porta aberta no chão, as gavetinhas e os copinhos espalhados
        els = [caixa((1, 0.5, 1.5), (14, 5.5, 14.5), "#carrinho")]
        els += [caixa((14, 0, 3), (15.5, 3, 7), "#carrinho"), caixa((13.5, 0, 9), (15.5, 2.5, 12.5), "#carrinho")]
        for (x, z) in ((3, 0.2), (7, 15), (11, 0.4), (1, 15.2)):
            els.append(caixa((x, 0, z), (x + 1, 1.2, z + 0.6), "#copinhos"))
        return els
    els = [caixa((5.5, 1, 1.5), (10.5, 16, 14.5), "#carrinho")] + rodinhas(5.5, 10.5, 1.5, 14.5)
    els.append(caixa((6, 0.2, 14.5), (10, 1, 15.3), "#preto"))
    if forma == "aberto":
        # a porta da frente (no lado de z 1,5) girada para fora e as prateleiras vazias à mostra
        els.append(caixa((5.8, 1.2, 1.4), (10.2, 15.8, 1.5), "#dentro"))
        els.append(caixa((10.5, 1.5, -1), (11, 15.5, 1.5), "#carrinho", rot={"origin": [10.5, 8, 1.5], "axis": "y", "angle": -45}))
        for y in (5, 9, 13):
            els.append(caixa((6, y, 1.6), (10, y + 0.4, 3), "#aco"))
    return els


# ----- o desencarcerador: as ferramentas hidráulicas de resgate nas cores de equipamento (o corpo amarelo, laranja ou vermelho, a tampa e as
# alças pretas, o aço das garras e das lâminas, as mangueiras pretas com os engates de aço). ⛑ 30/10/2026 (a revisão do integrador: "parece
# um estojo escuro com barras"): o EXPANSOR (as duas garras abertas em V com os dentes), o CORTADOR (as duas lâminas curvas da tesoura) e a
# BOMBA na armação de tubo com as duas mangueiras enroladas no chão
def _corpo_da_ferramenta(els, x0, x1):
    # o cilindro do corpo (em degraus: o meio mais alto), a tampa preta de trás, a alça em arco por cima e as mangueiras saindo de trás
    els += [caixa((x0, 0, 6.5), (x1, 3, 9.5), "#ferramenta"), caixa((x0, 3, 7), (x1, 3.6, 9), "#ferramenta"),
            caixa((x0 - 1.4, 0.3, 6.8), (x0, 3.2, 9.2), "#preto")]
    for x in (x0 + 1.2, x1 - 2.2):
        els.append(caixa((x, 3.6, 7.6), (x + 0.8, 5.6, 8.4), "#preto"))
    els.append(caixa((x0 + 1.2, 5.6, 7.6), (x1 - 1.4, 6.3, 8.4), "#preto"))
    els += [caixa((0, 0, 7), (x0 - 2.2, 0.8, 7.8), "#preto"), caixa((0, 0, 8.4), (x0 - 2.2, 0.8, 9.2), "#preto"),
            caixa((x0 - 2.2, 0.4, 6.9), (x0 - 1.4, 1.6, 9.3), "#aco")]


def desencarcerador(forma):
    els = []
    if forma == "alargador":
        _corpo_da_ferramenta(els, 4, 10)
        # o garfo de aço na ponta e as duas garras abertas em V (giradas 22,5 graus), com os dentes pretos nas pontas
        els.append(caixa((10, 0.4, 7.2), (11.5, 2.6, 8.8), "#aco"))
        els.append(caixa((11.5, 0.6, 7.6), (16, 2.2, 8.4), "#aco", rot={"origin": [11.5, 1.4, 8], "axis": "y", "angle": 22.5}))
        els.append(caixa((11.5, 0.6, 7.6), (16, 2.2, 8.4), "#aco", rot={"origin": [11.5, 1.4, 8], "axis": "y", "angle": -22.5}))
        els.append(caixa((14.6, 0.4, 4.9), (15.8, 2.4, 6.1), "#preto"))
        els.append(caixa((14.6, 0.4, 9.9), (15.8, 2.4, 11.1), "#preto"))
    elif forma == "cortador":
        _corpo_da_ferramenta(els, 3, 9)
        # as duas lâminas curvas da tesoura (cada uma em duas partes: a raiz que abre e a ponta voltada para dentro), entreabertas
        els.append(caixa((9, 0.4, 7.2), (10.5, 2.6, 8.8), "#aco"))
        for lado, ang in ((1, 22.5), (-1, -22.5)):
            els.append(caixa((10.5, 0.8, 7.6), (14, 2.0, 8.4), "#aco", rot={"origin": [10.5, 1.4, 8], "axis": "y", "angle": ang}))
            z = 8 + lado * 1.6
            els.append(caixa((13.2, 0.8, z - 0.4), (15.6, 2.0, z + 0.4), "#aco", rot={"origin": [13.2, 1.4, z], "axis": "y", "angle": -ang}))
    else:
        # a bomba: o corpo na cor do conjunto, o tanque em cima com o tampão, o motor preto; a armação de tubo (as quatro pernas e os
        # corrimões); as duas mangueiras saindo dela e enroladas no chão do lado (as voltas em quadro), o engate de aço
        els += [caixa((2, 1.2, 2), (8, 5, 7), "#ferramenta"), caixa((2.5, 5, 2.5), (7.5, 6.6, 6.5), "#ferramenta"),
                caixa((5.5, 6.6, 3.5), (6.5, 7.2, 4.5), "#preto"), caixa((2.5, 1.2, 7), (6, 4, 7.6), "#preto")]
        for x in (1.4, 8):
            for z in (1.4, 7):
                els.append(caixa((x, 0, z), (x + 0.6, 6.0, z + 0.6), "#aco"))
        els += [caixa((1.4, 6.0, 1.4), (8.6, 6.6, 2.0), "#aco"), caixa((1.4, 6.0, 7), (8.6, 6.6, 7.6), "#aco")]
        for k, (a, b) in enumerate(((9, 15), (10.2, 13.8))):
            y = 0.8 * k
            els += [caixa((a, y, a), (b, y + 0.8, a + 0.8), "#preto"), caixa((a, y, b - 0.8), (b, y + 0.8, b), "#preto"),
                    caixa((a, y, a + 0.8), (a + 0.8, y + 0.8, b - 0.8), "#preto"),
                    caixa((b - 0.8, y, a + 0.8), (b, y + 0.8, b - 0.8), "#preto")]
        els += [caixa((8, 0, 8.8), (10.2, 0.8, 9.6), "#preto"), caixa((7.2, 0, 8.6), (8, 1, 9.8), "#aco")]
    return els


# ----- a bolsa de resgate (8 x 6 x 5)
def bolsa_de_resgate(forma):
    if forma == "tombada":
        return [caixa((4, 0, 4.5), (12, 5, 10.5), "#resgate", rot={"origin": [8, 0, 8], "axis": "y", "angle": 22.5}),
                caixa((6, 0, 10.5), (11, 0.6, 13), "#resgate")]
    els = [caixa((4, 0, 5.5), (12, 6, 10.5), "#resgate")]
    if forma == "aberta":
        # a tampa aberta para trás e os bolsos dos lados abertos (o escuro de dentro), vazia
        els.append(caixa((4.2, 5.8, 5.7), (11.8, 6.0, 10.3), "#dentro", faces=("up",)))
        els.append(caixa((4, 0, 10.5), (12, 0.8, 15), "#resgate"))
        for x in (3, 12):
            els.append(caixa((x, 1, 6.5), (x + 1, 4, 9.5), "#dentro"))
    else:
        els.append(caixa((6, 6, 7.5), (10, 7, 8.5), "#preto"))
    return els


def formas(bloco):
    if bloco == "mala_de_bordo":
        return {"de_pe_erguida": mala_de_pe(7, 10.5, 4.5, True), "de_pe": mala_de_pe(7, 10.5, 4.5, False),
                "deitada": mala_deitada(7, 10.5, 4.5)}
    if bloco == "mala_grande":
        return {"de_pe": mala_de_pe(9, 13.5, 5.5, False), "deitada": mala_deitada(9, 13, 5.5), "aberta": mala_aberta()}
    if bloco == "bolsa_de_viagem":
        return {f: bolsa(f) for f in ("cheia", "murcha", "aberta")}
    if bloco == "carrinho_de_bordo":
        return {f: carrinho(f) for f in ("fechado", "aberto", "tombado")}
    if bloco == "desencarcerador":
        return {f: desencarcerador(f) for f in ("alargador", "cortador", "conjunto")}
    return {f: bolsa_de_resgate(f) for f in ("fechada", "aberta", "tombada")}


# a chave da textura do material de cada bloco (o "#casco" das malas, o "#bolsa"...)
CHAVE = {"mala_de_bordo": "casco", "mala_grande": "casco", "bolsa_de_viagem": "bolsa", "carrinho_de_bordo": "carrinho",
         "desencarcerador": "ferramenta", "bolsa_de_resgate": "resgate"}


def gerar():
    texturas_comuns()
    pasta_m = os.path.join(ASSETS, "models", "block")
    pasta_bs = os.path.join(ASSETS, "blockstates")
    comuns = {"preto": tex("m2c_preto"), "puxador": tex("m2c_puxador"), "aco": tex("m2c_aco"), "dentro": tex("m2c_dentro"),
              "copinhos": tex("m2c_copinhos"), "roupa": tex("mala_roupa")}
    for bloco, (nomes_formas, cores, _) in BLOCOS.items():
        for nome_cor, estilo, cor in cores:
            salvar(textura(f"{bloco}_{nome_cor}", estilo, cor), f"{bloco}_{nome_cor}")
        fs = formas(bloco)
        variantes = {}
        for i, forma in enumerate(nomes_formas):
            escrever(pasta_m, f"{bloco}_{forma}", {"parent": "minecraft:block/block", "textures": {"particle": "#" + CHAVE[bloco]},
                                                     "elements": fs[forma]})
            for j, (nome_cor, _, _) in enumerate(cores):
                t = dict(comuns)
                t[CHAVE[bloco]] = tex(f"{bloco}_{nome_cor}")
                escrever(pasta_m, f"{bloco}_{forma}_{nome_cor}", {"parent": NS + f"block/{bloco}_{forma}", "textures": t})
                for facing, y in FACINGS.items():
                    v = {"model": NS + f"block/{bloco}_{forma}_{nome_cor}"}
                    if y:
                        v["y"] = y
                    variantes[f"cor={j},facing={facing},forma={i}"] = v
        escrever(pasta_bs, bloco, {"variants": variantes})


def nomes_e_tag():
    for arquivo, i in (("pt_br.json", 0), ("en_us.json", 1)):
        caminho = os.path.join(ASSETS, "lang", arquivo)
        dados = json.load(open(caminho, encoding="utf-8"))
        for bloco, (_, _, nomes) in BLOCOS.items():
            dados.setdefault("block.devilsden_carros." + bloco, nomes[i])
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(dados, f, indent=2, ensure_ascii=False)
            f.write("\n")
    tag = json.load(open(TAG, encoding="utf-8"))
    for bloco in DE_METAL:
        if NS + bloco not in tag["values"]:
            tag["values"].append(NS + bloco)
    with open(TAG, "w", encoding="utf-8", newline="\n") as f:
        json.dump(tag, f, indent=2, ensure_ascii=False)
        f.write("\n")


def conferir():
    erros = []
    for bloco in BLOCOS:
        bs = json.load(open(os.path.join(ASSETS, "blockstates", bloco + ".json"), encoding="utf-8"))["variants"]
        for i in range(3):
            for j in range(4):
                for facing in FACINGS:
                    k = f"cor={j},facing={facing},forma={i}"
                    if k not in bs:
                        erros.append(f"{bloco}: falta o estado {k}")
                        continue
                    nome = bs[k]["model"].split("block/")[1]
                    caminho = os.path.join(ASSETS, "models", "block", nome + ".json")
                    if not os.path.exists(caminho):
                        erros.append(f"{bloco}: o modelo {nome} não existe")
                        continue
                    for t in json.load(open(caminho, encoding="utf-8")).get("textures", {}).values():
                        if t.startswith(NS) and not os.path.exists(os.path.join(TEXTURAS, t.split("block/")[1] + ".png")):
                            erros.append(f"{bloco}: a textura {t} não existe")
    print("conferência:", "ok" if not erros else erros[:10])
    return not erros


def previa(destino):
    """A prévia das 18 formas (na cor 0), de cima e de lado, ampliadas: o agente lê o PNG."""
    from PIL import ImageDraw
    import math
    pasta_m = os.path.join(ASSETS, "models", "block")
    tiles = []
    for bloco, (nomes_formas, cores, _) in BLOCOS.items():
        for forma in nomes_formas:
            for j in (0, 3):
                els = json.load(open(os.path.join(pasta_m, f"{bloco}_{forma}.json"), encoding="utf-8"))["elements"]
                img = Image.new("RGB", (160, 160), (226, 224, 220))
                d = ImageDraw.Draw(img)
                tx = np.array(Image.open(os.path.join(TEXTURAS, f"{bloco}_{cores[j][0]}.png")).convert("RGB"))
                cor = tuple(int(v) for v in tx.reshape(-1, 3).mean(0))
                # a vista de 3/4: x para a direita, z para baixo e para a esquerda, y para cima
                for e in sorted(els, key=lambda e: (e["from"][1], e["from"][2])):
                    x0, y0, z0 = e["from"]
                    x1, y1, z1 = e["to"]
                    def p(x, y, z):
                        return (20 + x * 6 + z * 2.4, 120 - y * 6 + z * 2.4)
                    topo = [p(x0, y1, z0), p(x1, y1, z0), p(x1, y1, z1), p(x0, y1, z1)]
                    frente = [p(x0, y0, z1), p(x1, y0, z1), p(x1, y1, z1), p(x0, y1, z1)]
                    tex_ = list(e["faces"].values())[0]["texture"]
                    c = cor if tex_ == "#" + CHAVE[bloco] else (40, 40, 40) if tex_ == "#preto" else (150, 150, 150) if tex_ in ("#aco", "#puxador") else (120, 110, 100)
                    d.polygon(frente, fill=tuple(int(v * 0.8) for v in c), outline=(0, 0, 0))
                    d.polygon(topo, fill=c, outline=(0, 0, 0))
                d.text((4, 4), f"{bloco[:10]} {forma[:9]} {j}", fill=(0, 0, 0))
                tiles.append(img)
    cols = 6
    linhas = math.ceil(len(tiles) / cols)
    folha = Image.new("RGB", (cols * 160, linhas * 160), (200, 200, 200))
    for k, t in enumerate(tiles):
        folha.paste(t, ((k % cols) * 160, (k // cols) * 160))
    folha.save(destino)
    print("prévia:", destino)


if __name__ == "__main__":
    import sys
    gerar()
    nomes_e_tag()
    ok = conferir()
    if os.environ.get("DEVILSDEN_PREVIAS"):
        previa(os.path.join(os.environ["DEVILSDEN_PREVIAS"], "miudos_2c.png"))
    print(f"{len(ESCRITOS)} JSON escritos")
    raise SystemExit(0 if ok else 1)
