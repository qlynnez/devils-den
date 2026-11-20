# -*- coding: utf-8 -*-
"""A PELE DA CRIATURA por código (a V1, pacote 2, 20/11/2026; a lista da V1, V1.22).

*** O QUE FAZ ***

Escreve as texturas da criatura da Alpha jogável em `mods/criaturas/src/main/resources/assets/devilsden_criaturas/textures/entity/criatura/`,
todas de 128 x 128 (o tamanho da UV da biblioteca de peças, o doc 21, 2.4), em CINZA: a cor sai da tinta de cada passada no jogo
(`corpo/Pele.java`: o cinza x a tinta nominal 0,25 dá o sRGB de 18 a 39, a pele do Trailer 3).

- `pele_1.png` a `pele_4.png`, a BASE (a 1ª passada, sempre): o fosco (o cinza de 112 a 156, um ruído fino de 2 a 8 texels) e a MANCHA ÚMIDA
  como o tom mais escuro (o cinza de 72 a 90): manchas pequenas e escorridos para baixo, nunca a mancha grande igual (a lição
  a-mancha-grande-vira-pele-de-onca: a maior mancha ligada, 4 vizinhos, fica em 64 texels ou menos). A proporção do molhado cresce da 1 à 4
  (~10 a ~28%: "a proporção seca e molhada").
- `umida_1.png` a `umida_4.png`, a CAMADA ÚMIDA (a 2ª passada, só de perto; transparente fora dela): os escorridos mais escuros que a base
  (o cinza de 56 a 68) e, na ponta de alguns, o brilho (o cinza de 190 a 240): o úmido "pegando a luz" que o jogo sem shader consegue (o
  brilho de verdade, o especular, só com o shader: a G2).

Tudo é determinístico (as sementes fixas por textura): o arquivo do mod é o que o gerador escreve.

*** COMO RODAR ***

    python lab/gera_pele_criatura.py              escreve as 8 texturas e diz as medidas
    python lab/gera_pele_criatura.py --conferir   o arquivo do mod está em dia? (sai com 1 se não)
    python lab/gera_pele_criatura.py --previa     também a prancha para os olhos (fora do Git e do OneDrive)

A prancha: `C:\\Users\\pedro\\.devilsden-build\\previas\\criaturas\\pele_v1p2.png` (as 8 texturas x a tinta nominal, ampliadas).
O teste do jogo (`TexturasDaPeleTest`) confere as mesmas medidas nos arquivos do mod.
"""
import argparse
import os
import sys
from collections import deque

import numpy as np
from PIL import Image

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:  # noqa: BLE001
    pass

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PASTA = os.path.join(RAIZ, "mods", "criaturas", "src", "main", "resources", "assets", "devilsden_criaturas", "textures", "entity", "criatura")
PREVIAS = r"C:\Users\pedro\.devilsden-build\previas\criaturas"
LADO = 128

# as faixas do cinza (as mesmas do corpo/Pele.java e do TexturasDaPeleTest)
CINZA_MIN, CINZA_MAX = 72, 156
FOSCO = (112, 156)
UMIDO = (72, 90)
ESCORRIDO = (56, 68)
BRILHO = (190, 240)
MANCHA_MAX = 64          # a maior mancha ligada (4 vizinhos), em texels
TINTA_NOMINAL = 0.25

# a proporção do molhado (a base) e a densidade da camada úmida, da 1 à 4
MOLHADO = [0.10, 0.16, 0.22, 0.28]
ESCORRIDOS = [70, 110, 150, 190]


def ruido(rng, escala):
    """O ruído de valor: uma grade aleatória a cada 'escala' texels, interpolada (bilinear, sem emenda: a grade dá a volta)."""
    n = LADO // escala
    g = rng.random((n, n))
    y, x = np.mgrid[0:LADO, 0:LADO] / float(escala)
    x0, y0 = np.floor(x).astype(int), np.floor(y).astype(int)
    fx, fy = x - x0, y - y0
    fx, fy = fx * fx * (3 - 2 * fx), fy * fy * (3 - 2 * fy)
    a, b = g[y0 % n, x0 % n], g[y0 % n, (x0 + 1) % n]
    c, d = g[(y0 + 1) % n, x0 % n], g[(y0 + 1) % n, (x0 + 1) % n]
    return (a * (1 - fx) + b * fx) * (1 - fy) + (c * (1 - fx) + d * fx) * fy


def maior_mancha(mascara):
    """O tamanho da maior região ligada (4 vizinhos) da máscara."""
    vista = np.zeros_like(mascara, dtype=bool)
    maior = 0
    alto, largo = mascara.shape
    for y0, x0 in zip(*np.nonzero(mascara)):
        if vista[y0, x0]:
            continue
        fila, n = deque([(y0, x0)]), 0
        vista[y0, x0] = True
        while fila:
            y, x = fila.popleft()
            n += 1
            for dy, dx in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                yy, xx = y + dy, x + dx
                if 0 <= yy < alto and 0 <= xx < largo and mascara[yy, xx] and not vista[yy, xx]:
                    vista[yy, xx] = True
                    fila.append((yy, xx))
        maior = max(maior, n)
    return maior


def cabe(mascara, novos):
    """A mancha nova não liga com as outras numa região maior que MANCHA_MAX?"""
    teste = mascara.copy()
    for y, x in novos:
        teste[y, x] = True
    ys, xs = zip(*novos)
    y0, y1 = max(0, min(ys) - MANCHA_MAX), min(LADO, max(ys) + MANCHA_MAX + 1)
    x0, x1 = max(0, min(xs) - MANCHA_MAX), min(LADO, max(xs) + MANCHA_MAX + 1)
    return maior_mancha(teste[y0:y1, x0:x1]) <= MANCHA_MAX


def centro(rng, densidade):
    """Um lugar sorteado pela densidade (o molhado se junta em regiões: uma parte da pele fica seca, outra encharcada; nunca o mesmo
    salpicado igual pela pele toda)."""
    while True:
        cy, cx = rng.integers(0, LADO, 2)
        if rng.random() < densidade[cy, cx]:
            return int(cy), int(cx)


def mancha(rng, densidade):
    """Uma mancha pequena e torta (o raio de 0,5 a 2,3 texels; ~30% um poro de 1 texel) e, às vezes, o escorrido para baixo (o v cresce:
    para baixo no osso de pé)."""
    cy, cx = centro(rng, densidade)
    if rng.random() < 0.3:
        return [(cy, cx)]
    r = rng.uniform(0.5, 2.3)
    texels = []
    for dy in range(-3, 4):
        for dx in range(-3, 4):
            torto = 1.0 + 0.45 * (rng.random() - 0.5)
            if (dy * dy) / 1.3 + dx * dx <= (r * torto) ** 2:
                texels.append(((cy + dy) % LADO, (cx + dx) % LADO))
    if rng.random() < 0.45:
        x = (cx + int(rng.integers(-1, 2))) % LADO
        for k in range(1, int(rng.integers(3, 9))):
            texels.append(((cy + int(r) + k) % LADO, x))
    return list(dict.fromkeys(texels))


def base(k):
    rng = np.random.default_rng(20261120 + 101 * k)
    fosco = 0.5 * ruido(rng, 8) + 0.3 * ruido(rng, 4) + 0.2 * ruido(rng, 2)
    fosco = (fosco - fosco.min()) / (fosco.max() - fosco.min())
    cinza = FOSCO[0] + (FOSCO[1] - FOSCO[0]) * fosco + rng.normal(0.0, 3.0, (LADO, LADO))
    cinza = np.clip(cinza, FOSCO[0], FOSCO[1])
    umido = np.zeros((LADO, LADO), dtype=bool)
    alvo = MOLHADO[k - 1] * LADO * LADO
    densidade = ruido(rng, 32)
    densidade = ((densidade - densidade.min()) / (densidade.max() - densidade.min())) ** 1.5
    tentativas = 0
    while umido.sum() < alvo and tentativas < 20000:
        tentativas += 1
        novos = [t for t in mancha(rng, densidade) if not umido[t]]
        if novos and cabe(umido, novos):
            for t in novos:
                umido[t] = True
    # o tom do molhado: o mais escuro no meio da região encharcada, o mais claro nas beiradas e no poro solto
    tom = UMIDO[0] + (UMIDO[1] - UMIDO[0]) * (0.5 * (1.0 - densidade) + 0.3 * ruido(rng, 2) + 0.2 * rng.random((LADO, LADO)))
    cinza = np.where(umido, tom, cinza)
    return np.round(cinza).astype(np.uint8), umido


def umida(k):
    rng = np.random.default_rng(20261121 + 211 * k)
    escuro = np.zeros((LADO, LADO), dtype=bool)
    brilho = np.zeros((LADO, LADO), dtype=bool)
    ocupado = np.zeros((LADO, LADO), dtype=bool)
    densidade = ruido(rng, 32)
    densidade = ((densidade - densidade.min()) / (densidade.max() - densidade.min())) ** 1.5
    feitos, tentativas = 0, 0
    while feitos < ESCORRIDOS[k - 1] and tentativas < 20000:
        tentativas += 1
        y, x = centro(rng, densidade)
        comprimento = int(rng.integers(3, 11))
        largo = 2 if rng.random() < 0.25 else 1
        novos = [((y + i) % LADO, (x + j) % LADO) for i in range(comprimento) for j in range(largo if i < 2 else 1)]
        if any(ocupado[t] for t in novos) or not cabe(ocupado, novos):
            continue
        for t in novos:
            ocupado[t] = escuro[t] = True
        # o brilho na ponta de cima (a gota que pega a luz), em ~40% dos escorridos, e às vezes no meio
        if rng.random() < 0.4:
            escuro[novos[0]] = False
            brilho[novos[0]] = True
        if comprimento > 6 and rng.random() < 0.25:
            t = novos[len(novos) // 2]
            escuro[t] = False
            brilho[t] = True
        feitos += 1
    rgba = np.zeros((LADO, LADO, 4), dtype=np.uint8)
    tom_escuro = rng.integers(ESCORRIDO[0], ESCORRIDO[1] + 1, (LADO, LADO))
    tom_brilho = rng.integers(BRILHO[0], BRILHO[1] + 1, (LADO, LADO))
    for c in range(3):
        rgba[..., c] = np.where(escuro, tom_escuro, np.where(brilho, tom_brilho, 0))
    rgba[..., 3] = np.where(escuro | brilho, 255, 0)
    return rgba, escuro, brilho


def imagens():
    """{nome do arquivo: (a imagem RGBA, as medidas)}"""
    saida = {}
    for k in range(1, 5):
        cinza, umido = base(k)
        rgba = np.dstack([cinza, cinza, cinza, np.full_like(cinza, 255)])
        saida[f"pele_{k}.png"] = (rgba, {"molhado": float(umido.mean()), "maior mancha": maior_mancha(umido),
                                         "cinza": (int(cinza.min()), int(cinza.max()))})
    for k in range(1, 5):
        rgba, escuro, brilho = umida(k)
        cobre = escuro | brilho
        saida[f"umida_{k}.png"] = (rgba, {"cobre": float(cobre.mean()), "brilho": float(brilho.mean()), "maior mancha": maior_mancha(cobre)})
    return saida


def previa(saida):
    os.makedirs(PREVIAS, exist_ok=True)
    amp = 3
    quadros = []
    for nome, (rgba, _m) in saida.items():
        rgb = rgba[..., :3].astype(float) * TINTA_NOMINAL
        if nome.startswith("umida"):
            fundo = np.full((LADO, LADO, 3), 120.0 * TINTA_NOMINAL)
            a = rgba[..., 3:4] / 255.0
            rgb = rgb * a + fundo * (1 - a)
        # a tinta nominal dá o preto do jogo; a prancha clareia x 4 para o olho ver a forma das manchas
        img = Image.fromarray(np.clip(rgb * 4, 0, 255).astype(np.uint8)).resize((LADO * amp, LADO * amp), Image.NEAREST)
        quadros.append(img)
    prancha = Image.new("RGB", (4 * LADO * amp + 5 * 8, 2 * LADO * amp + 3 * 8), (60, 60, 60))
    for i, q in enumerate(quadros):
        prancha.paste(q, (8 + (i % 4) * (LADO * amp + 8), 8 + (i // 4) * (LADO * amp + 8)))
    caminho = os.path.join(PREVIAS, "pele_v1p2.png")
    prancha.save(caminho)
    return caminho


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--conferir", action="store_true")
    ap.add_argument("--previa", action="store_true")
    args = ap.parse_args()
    saida = imagens()
    if args.conferir:
        ruins = []
        for nome, (rgba, _m) in saida.items():
            caminho = os.path.join(PASTA, nome)
            if not os.path.exists(caminho) or not np.array_equal(np.asarray(Image.open(caminho).convert("RGBA")), rgba):
                ruins.append(nome)
        if ruins:
            print("FORA DE DIA:", ", ".join(ruins), "(rode python lab/gera_pele_criatura.py)")
            sys.exit(1)
        print(f"as {len(saida)} texturas da pele estão em dia")
        return
    os.makedirs(PASTA, exist_ok=True)
    for nome, (rgba, medidas) in saida.items():
        Image.fromarray(rgba, "RGBA").save(os.path.join(PASTA, nome), optimize=True)
        texto = ", ".join(f"{k} {v:.3f}" if isinstance(v, float) else f"{k} {v}" for k, v in medidas.items())
        print(f"{nome}: {texto}")
    if args.previa:
        print("a prancha:", previa(saida))


if __name__ == "__main__":
    main()
