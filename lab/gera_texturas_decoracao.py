# -*- coding: utf-8 -*-
"""GERA AS TEXTURAS DA DECORAÇÃO (o mod devilsden_decoracao, a 1ª leva: 15/10/2026) por código: 16 x 16, cada uma em duas versões, a
de sempre (já velha: a poeira, os riscos) e a GASTA (o estado "gasto" e o "tombado" dos móveis: a ferrugem no metal, o plástico
amarelado e rachado, a madeira cinza e lascada, o tecido manchado e rasgado, a prateleira quase vazia, o vidro trincado).

*** AS REGRAS ***
- Arte nossa, do zero (nada copiado nem recolorido da Mojang); semente fixa por textura (rodar de novo dá o mesmo PNG).
- Nenhuma palavra, letra, número nem logo: as caixas da prateleira são retângulos de cor, a tela é apagada, o quadro branco só tem
  manchas, a papelada não tem texto.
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
}

# as texturas com o vazado (o cliente as põe no RenderType.cutout; o modelo também)
RECORTE = {"garrafas", "vidro", "papel", "grade", "caixote", "planta_seca", "corrente"}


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
