# -*- coding: utf-8 -*-
"""GERA AS TEXTURAS DA DECORAÇÃO (o mod devilsden_decoracao, a 1ª leva: 15/10/2026) por código: 16 x 16, cada uma em duas versões, a
de sempre (já velha: a poeira, os riscos) e a GASTA (o estado "gasto" e o "tombado" dos móveis: a ferrugem no metal, o plástico
amarelado e rachado, a madeira cinza e lascada, o tecido manchado e rasgado, a prateleira quase vazia, o vidro trincado).

*** AS REGRAS ***
- Arte nossa, do zero (nada copiado nem recolorido da Mojang); semente fixa por textura (rodar de novo dá o mesmo PNG).
- Nenhuma palavra nem letra (o nome de marca nunca escrito): as caixas da prateleira são retângulos de cor, a tela é apagada, o quadro
  branco só tem manchas, a papelada não tem texto. Desde 18/10/2026 (o dono, a memória sem-restricoes-inventadas), os números pintados e
  pichados valem em qualquer lugar (e o STOP), e o objeto que lembra uma marca sem o nome escrito também.
- Sem água, sem fogo: o galão do bebedouro está vazio, nada aceso.
- As de recorte (o vidro, a grade do carrinho, a papelada, a planta seca, as garrafas, a corrente, o caixote) usam o alfa 0 ou 255
  (o RenderType.cutout do cliente).

Os nomes saem em MATERIAIS (o nome -> o gerador); o lab/gera_decoracao.py usa a lista para escrever os modelos e confere que toda
textura citada existe.

    python lab/gera_texturas_decoracao.py            escreve os PNG do mod
    python lab/gera_texturas_decoracao.py --previa   também uma prévia ampliada (todas, a de sempre em cima da gasta) na pasta TEMP
"""
import os
import sys
import zlib

import numpy as np
from PIL import Image

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TEXTURAS = os.path.join(RAIZ, "mods", "decoracao", "src", "main", "resources", "assets", "devilsden_decoracao", "textures", "block")
N = 16


def rng(nome):
    return np.random.default_rng(zlib.crc32(("decoracao/" + nome).encode("utf-8")))


def base(cor, r, grao=10.0):
    t = np.zeros((N, N, 4), float)
    c = np.array(cor, float)
    ruido = (r.random((N, N)) - 0.5) * grao
    for k in range(3):
        t[..., k] = c[k] + ruido
    t[..., 3] = 255
    return t


def manchas(t, r, quantas, cor, raio=(1, 3), forca=0.6):
    """Manchas redondas (a sujeira, a ferrugem, o amarelado), misturadas com a cor de baixo."""
    c = np.array(cor, float)
    yy, xx = np.mgrid[0:N, 0:N]
    for _ in range(quantas):
        cy, cx = r.integers(N), r.integers(N)
        rr = r.uniform(*raio)
        d = np.sqrt(np.minimum(abs(yy - cy), N - abs(yy - cy)) ** 2 + np.minimum(abs(xx - cx), N - abs(xx - cx)) ** 2)
        peso = np.clip(1 - d / rr, 0, 1) * forca * (0.6 + 0.4 * r.random((N, N)))
        for k in range(3):
            t[..., k] = t[..., k] * (1 - peso) + c[k] * peso
    return t


def riscos(t, r, quantos, delta):
    for _ in range(quantos):
        y, x = r.integers(N), r.integers(N)
        comp = r.integers(2, 6)
        horizontal = r.random() < 0.6
        for i in range(comp):
            yy, xx = (y, (x + i) % N) if horizontal else ((y + i) % N, x)
            t[yy, xx, :3] = np.clip(t[yy, xx, :3] + delta, 0, 255)
    return t


def rachaduras(t, r, quantas, cor):
    for _ in range(quantas):
        y, x = r.integers(N), r.integers(N)
        for _ in range(r.integers(4, 9)):
            t[y % N, x % N, :3] = cor
            y += r.integers(-1, 2)
            x += r.choice((-1, 1))
    return t


def poeira(t, r, fracao, cor=(150, 144, 132)):
    m = r.random((N, N)) < fracao
    t[m, :3] = t[m, :3] * 0.5 + np.array(cor, float) * 0.5
    return t


def fim(t):
    t[..., :3] = np.clip(t[..., :3], 0, 255)
    return t


# ================================================================================================= os tipos de material


def metal(cor):
    def gerar(nome, gasto):
        r = rng(nome + ("_g" if gasto else ""))
        t = base(cor, r, 8)
        riscos(t, r, 5, 22)
        poeira(t, r, 0.06)
        if gasto:
            manchas(t, r, 6, (112, 62, 34), (1.5, 3.5), 0.75)     # a ferrugem
            manchas(t, r, 3, (70, 42, 26), (1, 2), 0.7)
            riscos(t, r, 4, -30)                                     # os amassados
            poeira(t, r, 0.12)
        return fim(t)
    return gerar


def plastico(cor):
    def gerar(nome, gasto):
        r = rng(nome + ("_g" if gasto else ""))
        t = base(cor, r, 6)
        poeira(t, r, 0.05)
        manchas(t, r, 2, (120, 110, 90), (1, 3), 0.25)
        if gasto:
            manchas(t, r, 5, (150, 130, 80), (2, 5), 0.35)          # o amarelado do sol
            manchas(t, r, 4, (70, 64, 56), (1, 2.5), 0.5)            # a graxa e a sujeira
            rachaduras(t, r, 2, np.clip(np.array(cor, float) * 0.45, 0, 255))
            poeira(t, r, 0.1)
        return fim(t)
    return gerar


def madeira(cor):
    def gerar(nome, gasto):
        r = rng(nome + ("_g" if gasto else ""))
        t = base(cor, r, 6)
        for y in range(N):                                           # o veio, deitado
            t[y, :, :3] *= 0.92 + 0.12 * np.sin(y * 1.7 + r.random() * 3) * (0.5 + 0.5 * r.random())
        for _ in range(4):
            y = r.integers(N)
            t[y, :, :3] *= 0.85
        poeira(t, r, 0.05)
        if gasto:
            cinza = np.array((120, 112, 100), float)
            t[..., :3] = t[..., :3] * 0.6 + cinza * 0.4              # a madeira cinza do tempo
            rachaduras(t, r, 3, (50, 40, 30))
            manchas(t, r, 3, (60, 50, 40), (1, 3), 0.5)
        return fim(t)
    return gerar


def tecido(cor):
    def gerar(nome, gasto):
        r = rng(nome + ("_g" if gasto else ""))
        t = base(cor, r, 10)
        for y in range(N):
            for x in range(N):
                if (x + y) % 2 == 0:
                    t[y, x, :3] *= 0.92                              # a trama
        poeira(t, r, 0.06)
        if gasto:
            manchas(t, r, 5, (80, 66, 50), (1.5, 3.5), 0.55)         # as manchas
            for _ in range(2):                                        # o rasgo (o enchimento claro aparece)
                y, x = r.integers(1, N - 3), r.integers(1, N - 4)
                t[y:y + 2, x:x + 3, :3] = (190, 180, 150)
            poeira(t, r, 0.1)
        return fim(t)
    return gerar


def concreto(cor):
    def gerar(nome, gasto):
        r = rng(nome + ("_g" if gasto else ""))
        t = base(cor, r, 16)
        poeira(t, r, 0.08, (110, 104, 96))
        if gasto:
            rachaduras(t, r, 3, (70, 68, 64))
            manchas(t, r, 4, (80, 74, 64), (1.5, 4), 0.45)
        return fim(t)
    return gerar


# ================================================================================================= os de desenho


def tela(nome, gasto):
    """A tela apagada (o monitor, a copiadora): o preto azulado, o reflexo em diagonal; a gasta trincada."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((26, 30, 34), r, 6)
    for i in range(N):
        for j in range(3):
            x = (i + j + 3) % N
            t[i, x, :3] += 14
    poeira(t, r, 0.08, (90, 90, 86))
    if gasto:
        y, x = 6, 7
        for _ in range(14):
            t[y % N, x % N, :3] = (150, 154, 156)
            y += r.integers(-1, 2)
            x += r.integers(-1, 2)
        rachaduras(t, r, 2, (120, 124, 126))
    return fim(t)


def _caixinhas(nome, gasto, cores, fundo, altura_prateleira, alturas, larguras):
    """A frente da prateleira: as tábuas a cada 'altura_prateleira' px e, em cima de cada uma, caixinhas de cor (sem letra nenhuma).
    A gasta: quase vazia (umas caídas deitadas)."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base(fundo, r, 6)
    cheia = 0.25 if gasto else 0.85
    for topo in range(0, N - altura_prateleira + 1, altura_prateleira):
        piso = topo + altura_prateleira - 1
        x = 0
        while x < N:
            w = int(r.choice(larguras))
            h = int(r.choice(alturas))
            if r.random() < cheia:
                c = np.array(cores[r.integers(len(cores))], float) * (0.75 + 0.25 * r.random())
                h2 = h if not (gasto and r.random() < 0.4) else 1
                y0 = max(topo, piso - h2)
                t[y0:piso, x:min(N, x + w), :3] = c
                t[y0, x:min(N, x + w), :3] = np.clip(c * 1.2, 0, 255)       # a luz em cima
            x += w + (1 if r.random() < 0.5 else 0)
        t[piso, :, :3] = (150, 150, 146) if not gasto else (120, 104, 84)  # a tábua
    poeira(t, r, 0.05 if not gasto else 0.12)
    return fim(t)


def produtos(nome, gasto):
    return _caixinhas(nome, gasto, [(170, 50, 40), (60, 100, 160), (210, 180, 60), (80, 140, 70), (220, 220, 210), (200, 110, 40)],
                      (54, 52, 50), 8, (3, 4, 5, 6), (2, 3, 3, 4))


def remedios(nome, gasto):
    return _caixinhas(nome, gasto, [(225, 225, 220), (210, 214, 220), (230, 220, 200), (120, 170, 200), (200, 120, 120),
                                    (140, 190, 140)], (200, 200, 196), 5, (2, 3, 3), (1, 2, 2, 3))


def garrafas(nome, gasto):
    """As garrafas de pé dentro da geladeira (recorte): os gargalos, o vidro marrom, o verde e o transparente; a gasta quase vazia, umas
    quebradas (o caco)."""
    r = rng(nome + ("_g" if gasto else ""))
    t = np.zeros((N, N, 4), float)
    cheia = 0.3 if gasto else 0.8
    for topo in (0, 8):
        piso = topo + 7
        t[piso, :, :3] = (170, 170, 168)
        t[piso, :, 3] = 255
        for x in range(0, N, 2):
            if r.random() > cheia:
                continue
            cor = [(90, 50, 20), (40, 90, 40), (170, 180, 170), (120, 60, 30)][r.integers(4)]
            alta = 6 if not (gasto and r.random() < 0.3) else 2
            t[piso - alta:piso, x, :3] = cor
            t[piso - alta:piso, x, 3] = 255
            t[piso - alta, x, :3] = np.clip(np.array(cor) * 1.4, 0, 255)
    return fim(t)


def vidro(nome, gasto):
    """O vidro sujo (recorte): o caixilho de alumínio na beira, as marcas da sujeira escorrida; o resto vazado. O gasto: trincado e com
    um pedaço faltando no caixilho."""
    r = rng(nome + ("_g" if gasto else ""))
    t = np.zeros((N, N, 4), float)
    for x in range(N):
        if r.random() < (0.12 if not gasto else 0.25):
            comp = r.integers(2, 7)
            y0 = r.integers(0, N - comp)
            t[y0:y0 + comp, x, :3] = (150, 150, 140)
            t[y0:y0 + comp, x, 3] = 255
    for i in range(N):
        for (y, x) in ((0, i), (N - 1, i), (i, 0), (i, N - 1)):
            t[y, x, :3] = (150, 152, 154)
            t[y, x, 3] = 255
    if gasto:
        y, x = 3, 4
        for _ in range(16):
            t[y % N, x % N, :3] = (200, 204, 206)
            t[y % N, x % N, 3] = 255
            y += 1
            x += r.integers(-1, 2)
    return fim(t)


def papel(nome, gasto):
    """A papelada no chão (recorte): as folhas soltas, umas tortas, o amarelado; sem texto (as linhas cinza são só a sombra da dobra)."""
    r = rng(nome + ("_g" if gasto else ""))
    t = np.zeros((N, N, 4), float)
    for _ in range(5 if not gasto else 7):
        w, h = r.integers(3, 6), r.integers(4, 7)
        y0, x0 = r.integers(0, N - h), r.integers(0, N - w)
        amarelo = r.uniform(0, 0.5 if not gasto else 1.0)
        cor = np.array((226, 224, 214), float) * (1 - amarelo) + np.array((196, 176, 120), float) * amarelo
        t[y0:y0 + h, x0:x0 + w, :3] = cor + (r.random((h, w, 1)) - 0.5) * 10
        t[y0:y0 + h, x0:x0 + w, 3] = 255
        t[y0 + h - 1, x0:x0 + w, :3] = cor * 0.8
    if gasto:
        manchas(t, r, 3, (110, 90, 60), (1, 2), 0.5)
    return fim(t)


def folhas_soltas(nome, gasto):
    """As FOLHAS SOLTAS no chão (a parte 2, 17/10/2026; recorte): duas ou três folhas inteiras, tortas e longe uma da outra (a papelada de
    hoje é o monte); o amarelado e a dobra; sem texto (a linha cinza é só a sombra da dobra)."""
    r = rng(nome + ("_g" if gasto else ""))
    t = np.zeros((N, N, 4), float)
    for k in range(3 if not gasto else 2):
        w, h = int(r.integers(4, 6)), int(r.integers(5, 7))
        y0 = int(r.integers(0, N - h))
        x0 = int((k * 5 + r.integers(0, 3)) % (N - w))
        amarelo = r.uniform(0.1, 0.4 if not gasto else 0.9)
        cor = np.array((230, 228, 218), float) * (1 - amarelo) + np.array((200, 180, 122), float) * amarelo
        t[y0:y0 + h, x0:x0 + w, :3] = cor + (r.random((h, w, 1)) - 0.5) * 8
        t[y0:y0 + h, x0:x0 + w, 3] = 255
        dobra = y0 + int(r.integers(1, h - 1))
        t[dobra, x0:x0 + w, :3] = cor * 0.84
    if gasto:
        manchas(t, r, 2, (120, 96, 62), (1, 2), 0.5)
    return fim(t)


def resma(nome, gasto):
    """O papel EMPILHADO (a parte 2: a pilha na mesa, a bandeja da impressora, as folhas na gaveta revirada): o branco com as linhas finas
    das folhas na horizontal (de lado) e a borda mais escura; o gasto amarelado e úmido nas pontas. Nenhuma letra."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((226, 224, 216), r, 6)
    for y in range(0, N, 2):
        t[y, :, :3] *= 0.9 + 0.04 * r.random()
    t[:, 0, :3] *= 0.86
    t[:, 15, :3] *= 0.86
    poeira(t, r, 0.05, (170, 164, 150))
    if gasto:
        manchas(t, r, 5, (196, 172, 112), (1.5, 3.5), 0.55)
        manchas(t, r, 2, (110, 96, 70), (1, 2), 0.45)
    return fim(t)


def quadro(nome, gasto):
    """O quadro branco: o branco gasto com as manchas do apagador (nada escrito) e a moldura de alumínio."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((222, 222, 216), r, 5)
    manchas(t, r, 4, (180, 186, 196), (2, 4), 0.35)
    if gasto:
        manchas(t, r, 6, (150, 130, 100), (1.5, 3.5), 0.45)
        rachaduras(t, r, 1, (120, 118, 112))
    for i in range(N):
        for (y, x) in ((0, i), (N - 1, i), (i, 0), (i, N - 1)):
            t[y, x, :3] = (160, 162, 164)
    return fim(t)


def tabuleiro(nome, gasto):
    """O tampo da mesa de jogos de concreto: o tabuleiro de quadrados de 2 px (o escuro e o claro), gasto pelo tempo."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((156, 152, 144), r, 14)
    for y in range(N):
        for x in range(N):
            if ((x // 2) + (y // 2)) % 2 == 0:
                t[y, x, :3] *= 0.68
    poeira(t, r, 0.1 if not gasto else 0.22, (130, 124, 112))
    if gasto:
        rachaduras(t, r, 2, (80, 78, 74))
    return fim(t)


def esteira(nome, gasto):
    r = rng(nome + ("_g" if gasto else ""))
    t = base((34, 34, 36), r, 6)
    for y in range(0, N, 3):
        t[y, :, :3] += 12
    if gasto:
        rachaduras(t, r, 2, (70, 66, 60))
        poeira(t, r, 0.15)
    return fim(t)


def grade(nome, gasto):
    """A grade de arame do carrinho e da cesta (recorte): o cromado riscado; a gasta enferrujada, com arames partidos."""
    r = rng(nome + ("_g" if gasto else ""))
    t = np.zeros((N, N, 4), float)
    cor = np.array((168, 170, 172) if not gasto else (120, 84, 56), float)
    for i in range(N):
        for k in (0, 3, 6, 9, 12, 15):
            for (y, x) in ((k, i), (i, k)):
                if gasto and r.random() < 0.08:
                    continue
                t[y, x, :3] = cor * (0.85 + 0.3 * r.random())
                t[y, x, 3] = 255
    return fim(t)


def caixote(nome, gasto):
    """O caixote de feira e o engradado (recorte): as ripas de madeira com a fresta entre elas."""
    r = rng(nome + ("_g" if gasto else ""))
    t = np.zeros((N, N, 4), float)
    cor = np.array((176, 146, 100) if not gasto else (128, 116, 98), float)
    for y in range(N):
        if y % 4 == 3:
            continue
        if gasto and r.random() < 0.12:
            continue
        for x in range(N):
            t[y, x, :3] = cor * (0.85 + 0.25 * r.random())
            t[y, x, 3] = 255
    for x in (0, N - 1):
        t[:, x, :3] = cor * 0.7
        t[:, x, 3] = 255
    return fim(t)


def planta_seca(nome, gasto):
    """A planta do vaso, morta (recorte): os galhos marrons e umas folhas secas penduradas."""
    r = rng(nome + ("_g" if gasto else ""))
    t = np.zeros((N, N, 4), float)
    for _ in range(4):
        x = r.integers(3, 13)
        for y in range(N - 1, r.integers(2, 8), -1):
            t[y, x % N, :3] = (90, 66, 44)
            t[y, x % N, 3] = 255
            if r.random() < 0.3:
                x += r.choice((-1, 1))
    for _ in range(14 if not gasto else 5):
        y, x = r.integers(1, 12), r.integers(1, 15)
        t[y, x, :3] = [(150, 120, 60), (120, 96, 50), (160, 140, 90)][r.integers(3)]
        t[y, x, 3] = 255
    return fim(t)


def corrente(nome, gasto):
    """A corrente do balanço (recorte): os elos de ferro."""
    r = rng(nome + ("_g" if gasto else ""))
    t = np.zeros((N, N, 4), float)
    cor = np.array((120, 120, 122) if not gasto else (116, 76, 50), float)
    for y in range(N):
        for x in (7, 8):
            if (y % 4 == 0 and x == 7) or (y % 4 == 2 and x == 8) or y % 2 == 1:
                t[y, x, :3] = cor * (0.8 + 0.3 * r.random())
                t[y, x, 3] = 255
    return fim(t)


def galao(nome, gasto):
    """O galão do bebedouro, VAZIO (sem água: o azul pálido do plástico e a marca seca da linha que a água deixou)."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((150, 176, 190), r, 8)
    t[10, :, :3] = (120, 140, 150)
    poeira(t, r, 0.1, (170, 166, 150))
    if gasto:
        manchas(t, r, 4, (140, 130, 100), (2, 4), 0.4)
        rachaduras(t, r, 1, (100, 110, 116))
    return fim(t)


# ================================================================================================= os de desenho da 2ª leva (15/10/2026)


def quadro_negro(nome, gasto):
    """O quadro-negro (o verde-escuro da escola): o pó do giz apagado em manchas e a moldura de madeira; nada escrito (nem um risco
    que pareça letra: só as manchas largas do apagador)."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((42, 70, 54), r, 6)
    manchas(t, r, 5, (120, 136, 124), (2, 4.5), 0.3)
    if gasto:
        manchas(t, r, 5, (70, 60, 44), (1.5, 3.5), 0.45)
        rachaduras(t, r, 2, (24, 34, 28))
    for i in range(N):
        for (y, x) in ((0, i), (N - 1, i), (i, 0), (i, N - 1)):
            t[y, x, :3] = (120, 88, 56) if not gasto else (110, 100, 86)
    return fim(t)


def livros(nome, gasto):
    """A frente da estante: as lombadas de cor, de alturas diferentes, sem título nenhum (só a faixa mais escura de uma ou outra); a
    gasta com os buracos dos que caíram e os tombados deitados."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((70, 50, 34), r, 6)
    cores = [(120, 40, 36), (40, 60, 100), (60, 90, 50), (150, 120, 70), (90, 70, 110), (170, 160, 140), (40, 40, 44)]
    for topo in (0, 8):
        piso = topo + 7
        x = 0
        while x < N:
            w = int(r.choice((1, 1, 2)))
            if r.random() < (0.9 if not gasto else 0.45):
                c = np.array(cores[r.integers(len(cores))], float) * (0.7 + 0.3 * r.random())
                h = int(r.integers(4, 7)) if not (gasto and r.random() < 0.3) else 1
                t[piso - h:piso, x:min(N, x + w), :3] = c
                if r.random() < 0.4:
                    t[piso - h + 1, x:min(N, x + w), :3] = c * 0.6
            x += w
        t[piso, :, :3] = (98, 70, 46) if not gasto else (110, 100, 86)
    poeira(t, r, 0.05 if not gasto else 0.14)
    return fim(t)


def roupas(nome, gasto):
    """As roupas penduradas na arara (recorte): as peças de cor, de comprimentos diferentes, penduradas da barra; a gasta rala, umas
    caídas, desbotadas."""
    r = rng(nome + ("_g" if gasto else ""))
    t = np.zeros((N, N, 4), float)
    cores = [(150, 40, 40), (40, 60, 120), (200, 190, 160), (60, 100, 60), (30, 30, 34), (180, 120, 60), (120, 80, 130)]
    for x in range(0, N, 2):
        if r.random() > (0.85 if not gasto else 0.4):
            continue
        c = np.array(cores[r.integers(len(cores))], float)
        if gasto:
            c = c * 0.6 + np.array((150, 140, 120), float) * 0.4
        comp = int(r.integers(8, 15))
        t[1:1 + comp, x:x + 2, :3] = c * (0.85 + 0.2 * r.random((comp, 1, 1)))
        t[1:1 + comp, x:x + 2, 3] = 255
        t[1, x:x + 2, :3] = c * 1.15
    t[0, :, :3] = (150, 150, 150)
    t[0, :, 3] = 255
    return fim(t)


def lixo(nome, gasto):
    """O lixo espalhado no chão (recorte): os papéis amassados, as latas achatadas, os pedaços de plástico; sem rótulo, sem letra."""
    r = rng(nome + ("_g" if gasto else ""))
    t = np.zeros((N, N, 4), float)
    pecas = [(214, 210, 196), (190, 170, 120), (150, 150, 156), (120, 40, 36), (40, 70, 120), (60, 60, 60), (170, 150, 110)]
    for _ in range(10 if not gasto else 14):
        w, h = r.integers(1, 4), r.integers(1, 3)
        y0, x0 = r.integers(0, N - h), r.integers(0, N - w)
        c = np.array(pecas[r.integers(len(pecas))], float) * (0.75 + 0.3 * r.random())
        t[y0:y0 + h, x0:x0 + w, :3] = c
        t[y0:y0 + h, x0:x0 + w, 3] = 255
    return fim(t)


def cacos(nome, gasto):
    """As garrafas quebradas no chão (recorte): os cacos de vidro marrom, verde e claro, um gargalo inteiro."""
    r = rng(nome + ("_g" if gasto else ""))
    t = np.zeros((N, N, 4), float)
    for _ in range(16 if not gasto else 22):
        y, x = r.integers(N), r.integers(N)
        c = [(90, 50, 20), (40, 90, 40), (170, 180, 170), (120, 60, 30)][r.integers(4)]
        t[y, x, :3] = np.array(c, float) * (0.8 + 0.4 * r.random())
        t[y, x, 3] = 255
        if r.random() < 0.4:
            t[y, (x + 1) % N, :3] = c
            t[y, (x + 1) % N, 3] = 255
    for x in range(5, 9):                                             # o gargalo deitado
        t[11, x, :3] = (40, 90, 40)
        t[11, x, 3] = 255
    return fim(t)


def papelao(nome, gasto):
    """O papelão da caixa: o pardo com as ondas da dobra e a fita (sem letra, sem marca); o gasto molhado de chuva ácida e rasgado."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((170, 132, 86), r, 8)
    for x in range(0, N, 3):
        t[:, x, :3] *= 0.94
    t[7:9, :, :3] = (150, 140, 110)
    if gasto:
        manchas(t, r, 6, (110, 86, 56), (1.5, 4), 0.5)          # só as manchas (o risco cruzado parecia um sinal)
    return fim(t)


def saco(nome, gasto, cor=(30, 30, 32)):
    """O saco de lixo preto (e, desde a atualização de variação, 17/10/2026, o verde-escuro e o azul-acinzentado: as três cores do saco):
    o brilho do plástico nas dobras; o gasto rasgado, o lixo aparecendo."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base(cor, r, 6)
    for _ in range(5):
        y, x = r.integers(N), r.integers(N)
        for i in range(r.integers(3, 7)):
            t[(y + i) % N, (x + i // 2) % N, :3] += 34
    poeira(t, r, 0.06, (120, 114, 100))
    if gasto:
        for _ in range(2):
            y, x = r.integers(2, N - 4), r.integers(2, N - 4)
            t[y:y + 2, x:x + 3, :3] = [(190, 170, 120), (120, 40, 36), (200, 196, 186)][r.integers(3)]
        poeira(t, r, 0.12, (130, 120, 100))
    return fim(t)


def pneu(nome, gasto):
    """A banda do pneu (a arte comum do pneu, o plano da variação §9.7, 17/10/2026): a borracha cinza de pó e de sol (não preta: a
    luminância média da face de lado fica acima de 70) com os sulcos na diagonal; o gasto careca, rachado, com a poeira nos sulcos."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((82, 79, 73), r, 6)
    for y in range(N):
        for x in range(N):
            if (x + y * 2) % 5 == 0 and (not gasto or r.random() < 0.45):
                t[y, x, :3] = (52, 50, 47)
    poeira(t, r, 0.10 if not gasto else 0.22, (138, 128, 112))
    if gasto:
        rachaduras(t, r, 2, (60, 57, 52))
    return fim(t)


def pneu_flanco(nome, gasto):
    """O flanco do pneu (a arte comum, §9.7): o cinza de pó e de sol ~(84, 80, 73), o anel do talão mais escuro e o vão do aro no meio
    (o escuro de dentro); a poeira por cima; nenhuma pseudo-letra (conferir com --escala 10). ⛑ 17/10/2026 (o conserto da autoauditoria
    2A; a meta da §9.7, a face ≥ 70 de luminância): o flanco e o talão mais claros (a face media 63; agora ~75)."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((86, 82, 75), r, 6)
    for y in range(N):
        for x in range(N):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d < 3.2:
                t[y, x, :3] = (34, 33, 31)
            elif d < 4.4:
                t[y, x, :3] = (66, 63, 58)
            elif d > 7.2:
                t[y, x, :3] = t[y, x, :3] * 0.88
    poeira(t, r, 0.12 if not gasto else 0.24, (140, 130, 114))
    if gasto:
        rachaduras(t, r, 1, (56, 53, 49))
    return fim(t)


def sacola(nome, gasto):
    """A sacola plástica (o saquinho murcho): o branco sujo com as dobras cinza, sem marca; a gasta amarelada e furada."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((212, 208, 196), r, 10)
    for _ in range(6):
        y, x = r.integers(N), r.integers(N)
        for i in range(r.integers(3, 7)):
            t[(y + i) % N, (x + i // 2) % N, :3] *= 0.8
    poeira(t, r, 0.06, (150, 140, 120))
    if gasto:
        manchas(t, r, 4, (180, 160, 110), (1.5, 3.5), 0.45)
        for _ in range(3):
            y, x = r.integers(2, N - 2), r.integers(2, N - 2)
            t[y, x, :3] = (90, 80, 70)
    return fim(t)


def lixo_da_sacola(nome, gasto):
    """O que saiu da sacola rasgada (recorte): a casca, o papel amassado, a embalagem lisa sem rótulo, de 1 a 3 px, perto do meio."""
    r = rng(nome + ("_g" if gasto else ""))
    t = np.zeros((N, N, 4), float)
    pecas = [(150, 118, 60), (218, 214, 202), (190, 170, 120), (60, 120, 160), (170, 60, 52), (96, 120, 66)]
    for _ in range(8 if not gasto else 11):
        w, h = r.integers(1, 4), r.integers(1, 3)
        y0, x0 = r.integers(3, N - 3 - h), r.integers(3, N - 3 - w)
        t[y0:y0 + h, x0:x0 + w, :3] = np.array(pecas[r.integers(len(pecas))], float) * (0.8 + 0.25 * r.random())
        t[y0:y0 + h, x0:x0 + w, 3] = 255
    return fim(t)


def jornal(nome, gasto):
    """A folha de jornal no chão: o cinza claro com as COLUNAS em blocos de cinza (nunca linhas finas que leiam letra: a lição do ícone
    pequeno), a dobra; a gasta amarelada e manchada de chuva ácida."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((206, 204, 196), r, 6)
    for x0 in (1, 6, 11):
        for y0 in range(1, N - 1, 5):
            alto = r.integers(2, 5)
            t[y0:y0 + alto, x0:x0 + 4, :3] = t[y0:y0 + alto, x0:x0 + 4, :3] * 0.82
    t[:, 8, :3] *= 0.9
    if gasto:
        manchas(t, r, 6, (192, 172, 116), (2, 5), 0.5)
        manchas(t, r, 2, (120, 104, 80), (1, 2), 0.5)
    return fim(t)


def vidro_de_garrafa(cor):
    def gerar(nome, gasto):
        """O vidro da garrafa (opaco no modelo: o brilho em linha clara), o marrom ou o verde, sem rótulo; o gasto com o pó."""
        r = rng(nome + ("_g" if gasto else ""))
        t = base(cor, r, 8)
        t[2:4, :, :3] = np.clip(t[2:4, :, :3] * 1.7, 0, 255)
        poeira(t, r, 0.08 if not gasto else 0.25, (150, 140, 120))
        return fim(t)
    return gerar


def cacos_de_janela(nome, gasto):
    """Os cacos do vidro de janela no chão (recorte): os pedaços angulosos claros, azul-acinzentados, de 1 a 3 px (as GARRAFAS_QUEBRADAS
    são os cacos de garrafa, marrom e verde)."""
    r = rng(nome + ("_g" if gasto else ""))
    t = np.zeros((N, N, 4), float)
    for _ in range(12 if not gasto else 17):
        y, x = r.integers(N), r.integers(N)
        c = np.array((196, 212, 214), float) * (0.85 + 0.2 * r.random())
        tam = r.integers(1, 4)
        for i in range(tam):
            for j in range(tam - i):
                t[(y + i) % N, (x + j) % N, :3] = c * (1.06 if i == 0 else 1.0)
                t[(y + i) % N, (x + j) % N, 3] = 255
    return fim(t)


def fogao_topo(nome, gasto):
    """O tampo do fogão: o esmalte branco e as quatro bocas de ferro (apagadas, frias); o gasto com a ferrugem e a gordura velha."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((216, 214, 206), r, 5)
    for cy, cx in ((4, 4), (4, 11), (11, 4), (11, 11)):
        for y in range(cy - 2, cy + 2):
            for x in range(cx - 2, cx + 2):
                t[y, x, :3] = (36, 36, 38)
        t[cy - 1:cy + 1, cx - 1:cx + 1, :3] = (70, 70, 72)
    if gasto:
        manchas(t, r, 5, (120, 70, 36), (1, 3), 0.6)
        manchas(t, r, 3, (90, 80, 56), (2, 3.5), 0.4)
    return fim(t)


def degraus(nome, gasto):
    """Os degraus da escada rolante parada: o alumínio com os frisos e a faixa amarela da beira (gasta)."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((140, 142, 146), r, 6)
    for x in range(0, N, 2):
        t[:, x, :3] *= 0.75
    t[0:2, :, :3] = (186, 160, 50) if not gasto else (140, 120, 60)
    poeira(t, r, 0.08 if not gasto else 0.2)
    if gasto:
        manchas(t, r, 4, (112, 62, 34), (1, 3), 0.6)
    return fim(t)


def azulejo(nome, gasto):
    """O azulejo branco do banheiro e da cozinha: os quadrados de 4 px com o rejunte cinza; o gasto encardido e trincado."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((222, 222, 216), r, 5)
    for i in range(N):
        for k in (0, 4, 8, 12):
            t[i, k, :3] = (150, 150, 146)
            t[k, i, :3] = (150, 150, 146)
    if gasto:
        manchas(t, r, 5, (150, 140, 100), (1.5, 3.5), 0.4)
        rachaduras(t, r, 2, (110, 108, 100))
    return fim(t)


# ------------------------------------------------------------------------------------- a 3ª leva (16/10/2026)


def veneziana(cor):
    """A porta do armário de vestiário (o dos bombeiros, o de armas): o metal pintado com as frestas de ventilação no alto (as linhas
    escuras, sem letra nem número); a gasta descascada e enferrujada."""
    base_metal = metal(cor)

    def gerar(nome, gasto):
        t = base_metal(nome, gasto)
        for y in (2, 4, 6):
            t[y, 3:13, :3] = np.clip(np.array(cor, float) * 0.35, 0, 255)
        t[:, 0, :3] *= 0.7
        t[:, 15, :3] *= 0.7
        return fim(t)
    return gerar


def lona(nome, gasto):
    """A mangueira de incêndio enrolada, SECA: a lona trançada (o vermelho desbotado), as voltas marcadas a cada 3 px; a gasta
    esbranquiçada de sol e rachada."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((156, 62, 52), r, 8)
    for y in range(N):
        for x in range(N):
            if (x + 2 * y) % 3 == 0:
                t[y, x, :3] *= 0.86
    for y in (0, 3, 6, 9, 12, 15):
        t[y, :, :3] *= 0.7
    poeira(t, r, 0.08)
    if gasto:
        manchas(t, r, 6, (190, 170, 150), (1.5, 4), 0.5)
        rachaduras(t, r, 2, (90, 50, 44))
    return fim(t)


def tambor(nome, gasto):
    """O tambor de 200 litros (vazio, a tampa fechada): a chapa azul com os dois aros salientes, sem rótulo; o gasto com a ferrugem
    escorrida dos aros."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((48, 78, 128), r, 8)
    for y in (4, 5, 10, 11):
        t[y, :, :3] *= 0.72 if y in (5, 11) else 1.15
    riscos(t, r, 5, 20)
    poeira(t, r, 0.06)
    if gasto:
        manchas(t, r, 7, (112, 62, 34), (1.5, 3.5), 0.75)
        for x in r.integers(0, N, 4):
            t[6:16, x, :3] = t[6:16, x, :3] * 0.5 + np.array((110, 60, 30), float) * 0.5
    return fim(t)


# ================================================================================================= a 4ª leva (16/10/2026)


def pacotes(nome, gasto):
    """Os pacotes da gôndola, vistos de frente ou de lado (o desenho enche a altura toda: qualquer fatia lê como uma fileira de pacotes,
    sem tábua no meio): as caixinhas de cor de larguras e alturas diferentes, sem letra; a gasta quase vazia (o fundo escuro aparece,
    umas caídas)."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((46, 44, 42), r, 5)
    cores = [(170, 50, 40), (60, 100, 160), (210, 180, 60), (80, 140, 70), (220, 220, 210), (200, 110, 40), (120, 80, 100)]
    cheia = 0.25 if gasto else 0.85
    x = 0
    while x < N:
        w = int(r.choice((2, 2, 3, 3, 4)))
        if r.random() < cheia:
            c = np.array(cores[r.integers(len(cores))], float) * (0.75 + 0.2 * r.random())
            c = c * 0.75 + np.array((120, 112, 100), float) * 0.25                  # o desbotado
            topo = int(r.integers(0, 4)) if not (gasto and r.random() < 0.4) else int(r.integers(9, 14))
            t[topo:N, x:min(N, x + w), :3] = c
            t[topo, x:min(N, x + w), :3] = np.clip(c * 1.25, 0, 255)
            t[topo:N, min(N, x + w) - 1, :3] = c * 0.7
        x += w
    poeira(t, r, 0.05 if not gasto else 0.14)
    return fim(t)


def painel_de_botoes(nome, gasto):
    """O painel da sala de controle, APAGADO: o cinza com os botões quadrados (as cores foscas, nenhum aceso), as chaves e os mostradores
    redondos (o branco sujo com o ponteiro parado); sem letra nem número. O gasto: os botões arrancados (o buraco escuro) e a ferrugem."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((98, 102, 104), r, 6)
    for cx, cy in ((4, 4), (11, 4)):
        for y in range(cy - 2, cy + 3):
            for x in range(cx - 2, cx + 3):
                if (x - cx) ** 2 + (y - cy) ** 2 <= 5:
                    t[y, x, :3] = (196, 192, 178)
        t[cy - 2:cy + 3, cx - 3, :3] *= 0.7
        t[cy, cx - 1:cx + 2, :3] = (40, 40, 40)
        t[cy - 1, cx + 1, :3] = (40, 40, 40)
    for y in (9, 12):
        for x in range(2, 15, 3):
            cor = [(120, 50, 44), (60, 90, 60), (150, 130, 60), (60, 70, 100)][r.integers(4)]
            if gasto and r.random() < 0.4:
                cor = (24, 24, 24)
            t[y:y + 2, x:x + 2, :3] = cor
    t[15, :, :3] *= 0.7
    poeira(t, r, 0.06)
    if gasto:
        manchas(t, r, 4, (112, 62, 34), (1, 2.5), 0.6)
        poeira(t, r, 0.1)
    return fim(t)


def mangueira(nome, gasto):
    """A frente do rolo da mangueira (recorte): a espiral da lona (as voltas claras e as frestas escuras) no círculo de raio 6,5 em
    volta do ponto (8; 9,5) da textura, que é o meio do rolo no modelo; fora do círculo, vazado."""
    r = rng(nome + ("_g" if gasto else ""))
    t = np.zeros((N, N, 4), float)
    cor = np.array((150, 60, 50), float) if not gasto else np.array((176, 120, 104), float)
    for y in range(N):
        for x in range(N):
            dx = x + 0.5 - 8
            dy = y + 0.5 - 9.5
            d = (dx * dx + dy * dy) ** 0.5
            if d > 6.6:
                continue
            ang = np.arctan2(dy, dx) / (2 * np.pi)
            volta = (d / 1.6 + ang) % 1.0
            c = cor * (0.6 if volta < 0.25 else 0.95 + 0.1 * r.random())
            if d < 1.4:
                c = np.array((60, 40, 36), float)
            t[y, x, :3] = c
            t[y, x, 3] = 255
    if gasto:
        for _ in range(5):
            y, x = r.integers(4, 15), r.integers(2, 14)
            if t[y, x, 3] > 0:
                t[y, x, :3] = (200, 190, 170)
    return fim(t)


def maquina_frente(nome, gasto):
    """A frente da máquina de lavar: o esmalte branco, a faixa do painel em cima com os botões redondos (sem letra) e o lugar da porta
    (o aro escuro, a porta é a caixa da frente); o gasto amarelado e com a ferrugem na beira de baixo."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((216, 216, 210), r, 5)
    t[0:4, :, :3] = (190, 190, 186)
    for x in (3, 6):
        t[1:3, x:x + 2, :3] = (60, 60, 62)
    t[1:3, 10:14, :3] = (40, 44, 48)
    t[4, :, :3] *= 0.8
    poeira(t, r, 0.05)
    if gasto:
        manchas(t, r, 5, (170, 150, 90), (2, 4), 0.35)
        manchas(t, r, 3, (112, 62, 34), (1, 2), 0.6)
        t[14:16, :, :3] = t[14:16, :, :3] * 0.6 + np.array((112, 62, 34), float) * 0.4
    return fim(t)


def porta_da_maquina(nome, gasto):
    """A porta redonda da máquina (no pedaço 3,5..12,5 x 4,5..13,5 da textura, onde o modelo a pega): o aro cromado e o vidro escuro
    VAZIO (sem água, sem roupa); o gasto com o vidro trincado."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((200, 200, 196), r, 5)
    for y in range(N):
        for x in range(N):
            d = ((x + 0.5 - 8) ** 2 + (y + 0.5 - 9) ** 2) ** 0.5
            if d <= 3.2:
                t[y, x, :3] = (36, 42, 46) if (x + y) % 5 else (60, 68, 72)
            elif d <= 4.4:
                t[y, x, :3] = (168, 170, 174)
    if gasto:
        y, x = 8, 7
        for _ in range(7):
            if 0 <= y < N and 0 <= x < N:
                t[y, x, :3] = (150, 154, 156)
            y += r.integers(-1, 2)
            x += 1
    return fim(t)


def vime(nome, gasto):
    """O vime trançado do cesto: as tiras de palha cruzadas; o gasto acinzentado e com as tiras partidas."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((170, 136, 86), r, 8)
    for y in range(N):
        for x in range(N):
            if (x // 2 + y // 2) % 2 == 0:
                t[y, x, :3] *= 0.8
    poeira(t, r, 0.05)
    if gasto:
        t[..., :3] = t[..., :3] * 0.7 + np.array((120, 112, 100), float) * 0.3
        rachaduras(t, r, 3, (70, 56, 40))
    return fim(t)


def couro(nome, gasto):
    """O couro sintético preto da cadeira (o brilho em listras); o gasto rachado e descascado (o tecido claro aparece)."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((42, 36, 34), r, 6)
    for y in range(0, N, 4):
        t[y, :, :3] += 12
    poeira(t, r, 0.05)
    if gasto:
        rachaduras(t, r, 4, (110, 100, 88))
        for _ in range(3):
            y, x = r.integers(1, N - 3), r.integers(1, N - 4)
            t[y:y + 2, x:x + 3, :3] = (170, 156, 130)
    return fim(t)


def espelho(nome, gasto):
    """O espelho do cabeleireiro: o vidro prateado e sujo (o reflexo é só o cinza manchado, nada desenhado), a moldura cromada; o gasto
    trincado e com a prata descascada (as manchas escuras)."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((150, 160, 166), r, 6)
    for i in range(N):
        for j in range(4):
            t[i, (i + j + 2) % N, :3] += 18
    manchas(t, r, 4, (110, 104, 92), (1.5, 3.5), 0.35)
    t[0, :, :3] = t[15, :, :3] = (176, 178, 182)
    t[:, 0, :3] = t[:, 15, :3] = (176, 178, 182)
    if gasto:
        manchas(t, r, 6, (60, 56, 50), (1, 2.5), 0.7)
        rachaduras(t, r, 3, (210, 214, 216))
    return fim(t)


def quadro_abstrato(nome, gasto):
    """A tela do quadro: as manchas de cor em campos borrados (nada que se reconheça: nem rosto, nem paisagem, nem letra), a moldura
    escura na beira; o gasto desbotado, mofado e com o rasgo."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((170, 150, 120), r, 8)
    for cor in ((120, 60, 50), (60, 80, 110), (180, 150, 70), (80, 100, 70)):
        manchas(t, r, 2, cor, (2.5, 5), 0.7)
    t[0, :, :3] = t[15, :, :3] = (70, 50, 34)
    t[:, 0, :3] = t[:, 15, :3] = (70, 50, 34)
    if gasto:
        t[1:15, 1:15, :3] = t[1:15, 1:15, :3] * 0.6 + np.array((170, 166, 150), float) * 0.4
        manchas(t, r, 4, (70, 80, 60), (1, 2.5), 0.6)
        t[6:9, 9:11, :3] = (40, 34, 30)
    return fim(t)


def cortina(nome, gasto):
    """A cortina rasgada (recorte): o pano desbotado com as pregas de pé, a barra de baixo esfiapada e os buracos (vazados); a gasta
    ainda mais rasgada (as tiras soltas)."""
    r = rng(nome + ("_g" if gasto else ""))
    t = base((150, 118, 96), r, 8)
    for x in range(N):
        t[:, x, :3] *= 0.85 if x % 3 == 0 else 1.0
    poeira(t, r, 0.1)
    manchas(t, r, 3, (110, 96, 80), (1.5, 3), 0.4)
    buracos = 3 if not gasto else 7
    for _ in range(buracos):
        y, x = r.integers(1, N - 3), r.integers(0, N - 2)
        t[y:y + int(r.integers(1, 3)), x:x + int(r.integers(1, 3)), 3] = 0
    for x in range(N):
        fio = int(r.integers(0, 3 if not gasto else 7))
        if fio:
            t[N - fio:N, x, 3] = 0
    t[..., 3] = np.where(t[..., 3] > 0, 255, 0)
    return fim(t)


# ================================================================================================= a lista

MATERIAIS = {
    # os metais
    "aco_cinza": metal((108, 110, 112)),
    "aco_bege": metal((172, 162, 136)),
    "aco_branco": metal((206, 206, 200)),
    "aco_vermelho": metal((146, 42, 38)),
    "aco_verde": metal((52, 96, 62)),
    "aco_azul": metal((52, 86, 132)),
    "cromado": metal((166, 168, 172)),
    "ferro_escuro": metal((62, 62, 64)),
    # os plásticos
    "plastico_preto": plastico((40, 40, 42)),
    "plastico_azul": plastico((44, 82, 138)),
    "plastico_bege": plastico((196, 186, 160)),
    "plastico_branco": plastico((218, 218, 212)),
    "plastico_laranja": plastico((196, 108, 42)),
    "plastico_vermelho": plastico((166, 44, 40)),
    "plastico_amarelo": plastico((206, 168, 44)),
    "plastico_verde": plastico((60, 120, 70)),
    "borracha": plastico((30, 30, 30)),
    # as madeiras
    "madeira_clara": madeira((176, 146, 108)),
    "madeira_escura": madeira((98, 70, 46)),
    # os tecidos
    "tecido_cinza": tecido((90, 92, 98)),
    "tecido_azul": tecido((52, 70, 108)),
    "colchao": tecido((88, 138, 146)),
    # o concreto
    "concreto": concreto((152, 150, 144)),
    "concreto_escuro": concreto((112, 110, 106)),
    # os de desenho
    "tela": tela,
    "produtos": produtos,
    "remedios": remedios,
    "garrafas": garrafas,
    "vidro": vidro,
    "papel": papel,
    "quadro": quadro,
    "tabuleiro": tabuleiro,
    "esteira": esteira,
    "grade": grade,
    "caixote": caixote,
    "planta_seca": planta_seca,
    "corrente": corrente,
    "galao": galao,
    # ---------------------------------------------------------------- a 2ª leva (15/10/2026)
    "latao": metal((150, 120, 64)),
    "louca": plastico((230, 230, 226)),
    "manequim": plastico((206, 200, 190)),
    "madeira_media": madeira((136, 100, 66)),
    "tecido_marrom": tecido((110, 76, 52)),
    "tecido_bege": tecido((176, 160, 130)),
    "tecido_vermelho": tecido((128, 40, 38)),
    "feltro": tecido((42, 98, 60)),
    "toalha": tecido((214, 208, 190)),
    "colchao_listrado": tecido((170, 176, 190)),
    "tapete": tecido((120, 56, 46)),
    "quadro_negro": quadro_negro,
    "livros": livros,
    "roupas": roupas,
    "lixo": lixo,
    "cacos": cacos,
    "papelao": papelao,
    "saco": saco,
    "pneu": pneu,
    "fogao_topo": fogao_topo,
    "degraus": degraus,
    "azulejo": azulejo,
    # a 3ª leva (16/10/2026)
    "aco_laranja": metal((188, 104, 40)),
    "veneziana_vermelha": veneziana((150, 40, 34)),
    "veneziana_verde": veneziana((62, 84, 66)),
    "lona": lona,
    "tambor": tambor,
    # a 4ª leva (16/10/2026)
    "pacotes": pacotes,
    "painel_de_botoes": painel_de_botoes,
    "mangueira": mangueira,
    "maquina_frente": maquina_frente,
    "porta_da_maquina": porta_da_maquina,
    "vime": vime,
    "couro": couro,
    "espelho": espelho,
    "quadro_abstrato": quadro_abstrato,
    "ceramica": plastico((168, 96, 64)),
    "cortina": cortina,
    # a atualização de variação (a frente 1L, 17/10/2026): o flanco do pneu (a arte comum, §9.7) e o lixo novo das ruas
    "pneu_flanco": pneu_flanco,
    "sacola": sacola,
    "lixo_da_sacola": lixo_da_sacola,
    "jornal": jornal,
    "pet": plastico((176, 214, 206)),
    "pet_tampa": plastico((40, 96, 160)),
    "vidro_marrom": vidro_de_garrafa((92, 54, 24)),
    "vidro_verde": vidro_de_garrafa((44, 96, 46)),
    "lata": metal((168, 170, 174)),
    "lata_vermelha": metal((150, 46, 42)),
    "cacos_de_janela": cacos_de_janela,
    "saco_verde": lambda nome, gasto: saco(nome, gasto, (34, 58, 40)),
    "saco_azul": lambda nome, gasto: saco(nome, gasto, (50, 60, 76)),
    # a parte 2 da decoração (a frente 2D, 17/10/2026): as folhas soltas no chão e o papel empilhado
    "folhas_soltas": folhas_soltas,
    "resma": resma,
}

# a decoração parte 3 (o commit de reserva da onda 1 da decoração parte 3, 18/10/2026): as texturas de cada família, no módulo dela (o prefixo d3d_ da 1D, d3f_
# da 1F); cada frente mexe só no seu
import decoracao3_dentro  # noqa: E402
import decoracao3_fora  # noqa: E402
import decoracao3_saude  # noqa: E402 (a onda 2, a frente 2S, 30/10/2026)
import decoracao3_2a  # noqa: E402 (a onda 2, a frente 2A, 31/10/2026)
import decoracao3_3i  # noqa: E402 (a onda 3, a frente 3I, 05/11/2026)
import decoracao3_3d  # noqa: E402 (a onda 3, a frente 3D, 05/11/2026)
import decoracao3_4a  # noqa: E402 (a onda 4, a frente 4A, 06 e 10/11/2026)
import decoracao3_4s  # noqa: E402 (a onda 4, a frente 4S, 12/11/2026)
import decoracao3_4d  # noqa: E402 (a onda 4, a frente 4D, 13/11/2026)
for _familia in (decoracao3_dentro, decoracao3_fora, decoracao3_saude, decoracao3_2a, decoracao3_3i, decoracao3_3d, decoracao3_4a,
                 decoracao3_4s, decoracao3_4d):
    MATERIAIS.update(_familia.materiais(sys.modules[__name__]))

# as texturas com o vazado (o cliente as põe no RenderType.cutout; o modelo também)
RECORTE = {"garrafas", "vidro", "papel", "grade", "caixote", "planta_seca", "corrente", "roupas", "lixo", "cacos", "mangueira", "cortina",
           "lixo_da_sacola", "cacos_de_janela", "folhas_soltas"}


def gerar(previa=False):
    os.makedirs(TEXTURAS, exist_ok=True)
    feitas = []
    for nome, fazer in MATERIAIS.items():
        for gasto in (False, True):
            arr = fazer(nome, gasto)
            arquivo = nome + ("_gasto" if gasto else "")
            Image.fromarray(arr.astype(np.uint8), "RGBA").save(os.path.join(TEXTURAS, arquivo + ".png"), optimize=True)
            feitas.append((arquivo, arr))
    if previa:
        colunas = len(MATERIAIS)
        img = Image.new("RGBA", (colunas * 17 * 6, 2 * 17 * 6), (60, 60, 60, 255))
        for i, (arquivo, arr) in enumerate(feitas):
            im = Image.fromarray(arr.astype(np.uint8), "RGBA").resize((96, 96), Image.NEAREST)
            img.paste(im, ((i // 2) * 102, (i % 2) * 102), im)
        saida = os.path.join(os.environ.get("TEMP", "."), "previa_texturas_decoracao.png")
        img.save(saida)
        print(saida)
    return [f for f, _ in feitas]


if __name__ == "__main__":
    nomes = gerar("--previa" in sys.argv)
    print(f"{len(nomes)} texturas de 16 x 16 em {TEXTURAS}")
