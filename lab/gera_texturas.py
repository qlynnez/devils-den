# -*- coding: utf-8 -*-
"""GERA as texturas 16x16 do Devils Den por codigo (pixel art com ruido e paleta).

*** REGRAS (memoria arte-texturas-e-modelos) ***

- Arte NOSSA, do zero: nada copiado nem recolorido da Mojang.
- Cada textura tem semente fixa: rodar de novo da' o mesmo PNG (o Git so' muda quando a arte muda).
- Toda textura e' "tileavel": as bordas casam, porque o ruido da' a volta (sem emenda visivel).
- O dono aprova pela foto DENTRO do jogo. A previa ampliada (--previa) e' so' para o agente.

    python lab/gera_texturas.py              escreve os PNG do mod
    python lab/gera_texturas.py --previa     tambem salva uma previa ampliada (3x3, 8x) no scratchpad
"""
import os
import sys

import numpy as np
from PIL import Image

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TEXTURAS = {
    "devilsden_terra": os.path.join(RAIZ, "mods", "terra", "src", "main", "resources", "assets",
                                    "devilsden_terra", "textures", "block"),
}
ITENS = {
    "devilsden_terra": os.path.join(RAIZ, "mods", "terra", "src", "main", "resources", "assets",
                                    "devilsden_terra", "textures", "item"),
}
N = 16


def hexa(c):
    return np.array([int(c[1:3], 16), int(c[3:5], 16), int(c[5:7], 16)], dtype=float)


def ruido(rng, celulas):
    """Ruido suave que da' a volta (tileavel): grade aleatoria celulas x celulas, interpolada."""
    grade = rng.random((celulas, celulas))
    passo = N / celulas
    saida = np.zeros((N, N))
    for y in range(N):
        for x in range(N):
            gx, gy = x / passo, y / passo
            x0, y0 = int(gx) % celulas, int(gy) % celulas
            x1, y1 = (x0 + 1) % celulas, (y0 + 1) % celulas
            fx, fy = gx - int(gx), gy - int(gy)
            fx, fy = fx * fx * (3 - 2 * fx), fy * fy * (3 - 2 * fy)
            a = grade[y0, x0] * (1 - fx) + grade[y0, x1] * fx
            b = grade[y1, x0] * (1 - fx) + grade[y1, x1] * fx
            saida[y, x] = a * (1 - fy) + b * fy
    return saida


def paleta(valores, cores):
    """Leva valores 0..1 para a rampa de cores (escura -> clara), em degraus de pixel art."""
    cores = [hexa(c) for c in cores]
    idx = np.clip((valores * len(cores)).astype(int), 0, len(cores) - 1)
    img = np.zeros((N, N, 3))
    for i, c in enumerate(cores):
        img[idx == i] = c
    return img


def normalizar(v):
    return (v - v.min()) / (v.max() - v.min() + 1e-9)


def salvar(img, mod, nome):
    os.makedirs(TEXTURAS[mod], exist_ok=True)
    caminho = os.path.join(TEXTURAS[mod], nome + ".png")
    Image.fromarray(np.clip(img, 0, 255).astype(np.uint8), "RGB").save(caminho)
    return caminho


# ---------------------------------------------------------------------------------- as texturas
def areia_queimada():
    """Areia escura, queimada pela explosao: cinza-marrom, pontos de carvao e, raros, graos de vidro
    esverdeado (a areia que derrete num teste nuclear vira um vidro verde, a trinitita)."""
    # ⛑ 03/10/2026 — a 1ª versão (ruído grosso, marrom escuro) parecia TERRA. Areia pede grão fino
    # (mais peso no ruído pixel a pixel) e tom mais claro; o "queimado" vem de manchas largas escuras.
    rng = np.random.default_rng(1001)
    grao = rng.random((N, N))
    mancha = ruido(rng, 4)
    v = normalizar(0.45 * grao + 0.20 * ruido(rng, 8) + 0.35 * mancha)
    img = paleta(v, ["#5E5344", "#71644F", "#85775F", "#968770", "#A6977D"])
    img[mancha < 0.28] *= 0.82
    sorteio = rng.random((N, N))
    img[sorteio < 0.045] = hexa("#2F2924")
    img[(sorteio > 0.978) & (sorteio < 0.99)] = hexa("#5B774F")
    img[sorteio >= 0.99] = hexa("#82A26E")
    return img


def tronco_morto_lado():
    """Casca seca e cinzenta, com veios verticais e rachaduras."""
    rng = np.random.default_rng(2002)
    colunas = ruido(rng, 8)[0:1, :].repeat(N, axis=0)
    veio = normalizar(0.65 * colunas + 0.25 * ruido(rng, 2) + 0.10 * rng.random((N, N)))
    img = paleta(veio, ["#4A423B", "#5B524A", "#6E655B", "#82786C"])
    for _ in range(3):
        x = int(rng.integers(0, N))
        y0 = int(rng.integers(0, N))
        comprimento = int(rng.integers(4, 10))
        for k in range(comprimento):
            img[(y0 + k) % N, x] = hexa("#2E2925")
    return img


def tronco_morto_topo():
    """O corte do tronco: aneis claros e escuros, casca na borda, uma rachadura do centro para fora."""
    rng = np.random.default_rng(2003)
    yy, xx = np.mgrid[0:N, 0:N]
    d = np.sqrt((xx - 7.5) ** 2 + (yy - 7.5) ** 2) + 0.6 * ruido(rng, 4)
    aneis = (np.floor(d * 0.9) % 2).astype(int)
    img = np.where(aneis[..., None] == 0, hexa("#8C8172"), hexa("#766C5F"))
    img[d < 1.6] = hexa("#5E554B")
    img[d > 6.9] = hexa("#5B524A")
    img[(xx == 0) | (yy == 0) | (xx == N - 1) | (yy == N - 1)] = hexa("#4A423B")
    for k in range(2, 7):
        img[8, 8 + k] = hexa("#3A332D")
    return img


def tabuas_mortas():
    """Quatro tabuas horizontais de madeira desbotada, com emendas desencontradas."""
    rng = np.random.default_rng(3004)
    img = np.zeros((N, N, 3))
    cores = ["#6E6459", "#7C7166", "#8A7F72"]
    for t in range(4):
        y0 = t * 4
        veio = normalizar(ruido(rng, 4)[y0:y0 + 4] + 0.35 * rng.random((4, N)))
        tom = rng.uniform(-8, 8)
        img[y0:y0 + 4] = paleta(np.vstack([veio] * 4)[:N], cores)[0:4] + tom
        img[y0 + 3] = hexa("#4F473F")
        emenda = int(rng.integers(2, N - 2))
        img[y0:y0 + 3, emenda] = hexa("#5A5148")
    return img


def rocha_destruida():
    """Parece granito (pedido do dono, 03/10/2026), porem cinza: manchas medias de cinza claro e
    escuro, pintas e algumas rachaduras finas. Mais 'quebrada' que a pedra, mais lisa que o pedregulho."""
    rng = np.random.default_rng(4005)
    v = normalizar(0.45 * ruido(rng, 8) + 0.30 * ruido(rng, 4) + 0.25 * rng.random((N, N)))
    img = paleta(v, ["#5E5E5C", "#6E6E6B", "#7D7D79", "#8C8C87", "#9C9C96"])
    pintas = rng.random((N, N))
    img[pintas < 0.06] = hexa("#4A4A48")
    img[pintas > 0.95] = hexa("#B0B0A8")
    for _ in range(2):
        x, y = int(rng.integers(0, N)), int(rng.integers(0, N))
        for _ in range(int(rng.integers(4, 8))):
            img[y % N, x % N] = hexa("#3E3E3C")
            x += int(rng.integers(-1, 2))
            y += 1
    return img


# ------------------------------------------------------------------------- o magma radioativo
def _magma_quadro(rng_base, tamanho, desloc_y, fase):
    """Um quadro do magma: ruido que da' a volta, deslocado (para correr) e pulsando (fase)."""
    global N
    salvo, N = N, tamanho
    try:
        a = ruido(np.random.default_rng(rng_base), 4)
        b = ruido(np.random.default_rng(rng_base + 1), 8)
    finally:
        N = salvo
    v = 0.6 * np.roll(a, desloc_y, axis=0) + 0.4 * np.roll(b, -desloc_y // 2, axis=1)
    v = normalizar(v) * (0.85 + 0.15 * np.sin(fase))
    cores = [hexa(c) for c in ["#2A0A3A", "#4B1268", "#7A1FA2", "#B23CE0", "#E07BFF", "#F6C8FF"]]
    idx = np.clip((v * len(cores)).astype(int), 0, len(cores) - 1)
    img = np.zeros((tamanho, tamanho, 3))
    for i, c in enumerate(cores):
        img[idx == i] = c
    return img


def magma_radioativo_parado():
    """Lava roxa e incandescente (a cor da radiacao aqui), borbulhando devagar: 20 quadros 16x16."""
    return np.vstack([_magma_quadro(6006, 16, k // 2, 2 * np.pi * k / 20) for k in range(20)])


def magma_radioativo_correndo():
    """O mesmo magma descendo: 16 quadros 32x32 (texturas de fluido correndo tem o dobro do tamanho)."""
    return np.vstack([_magma_quadro(6008, 32, 2 * k, 2 * np.pi * k / 16) for k in range(16)])


# --------------------------------------------------------------------- o liquido dentro do balde
# ⚑ O balde em si e' o do jogo, referenciado pelo nome no modelo do item (nao copiado). Esta camada
# so' pinta o liquido na boca do balde. As posicoes (linhas 2 a 5, colunas 3 a 12, 32 pixels) foram
# tiradas da diferenca entre o balde vazio e o de agua do jogo, em 03/10/2026; nenhum pixel deles vem para ca'.
BOCA_DO_BALDE = ["....######......", "..##########....", "..##########....", "....######......"]


def liquido_no_balde(clara, media, escura):
    img = np.zeros((N, N, 4))
    for i, linha in enumerate(BOCA_DO_BALDE):
        y = 2 + i
        for x, ch in enumerate(linha):
            if ch == "#":
                xx = x + 1
                cor = clara if (i == 0 or xx < 6) else (escura if i == 3 else media)
                img[y, xx, :3] = hexa(cor)
                img[y, xx, 3] = 255
    return img


GERADORES = [
    ("devilsden_terra", "areia_queimada", areia_queimada),
    ("devilsden_terra", "tronco_morto", tronco_morto_lado),
    ("devilsden_terra", "tronco_morto_topo", tronco_morto_topo),
    ("devilsden_terra", "tabuas_mortas", tabuas_mortas),
    ("devilsden_terra", "rocha_destruida", rocha_destruida),
]
ANIMADAS = [  # (mod, nome, gerador, ticks por quadro)
    ("devilsden_terra", "magma_radioativo_still", magma_radioativo_parado, 3),
    ("devilsden_terra", "magma_radioativo_flow", magma_radioativo_correndo, 2),
]
ITENS_GERADOS = [
    ("devilsden_terra", "liquido_balde_contaminada", lambda: liquido_no_balde("#8C8A4A", "#6B6A30", "#4E4D22")),
    ("devilsden_terra", "liquido_balde_radioativa", lambda: liquido_no_balde("#A8FF8A", "#58E03C", "#3A9E26")),
    ("devilsden_terra", "liquido_balde_magma", lambda: liquido_no_balde("#F6C8FF", "#B23CE0", "#7A1FA2")),
]


def previa(imagens, destino):
    """Cada textura repetida 3x3 (para ver se emenda) e ampliada 8x, lado a lado."""
    lado = N * 3 * 8
    folha = Image.new("RGB", (len(imagens) * (lado + 8), lado), (32, 32, 32))
    for i, img in enumerate(imagens):
        bloco = Image.fromarray(np.clip(np.tile(img, (3, 3, 1)), 0, 255).astype(np.uint8), "RGB")
        folha.paste(bloco.resize((lado, lado), Image.NEAREST), (i * (lado + 8), 0))
    folha.save(destino)
    return destino


if __name__ == "__main__":
    feitas = []
    for mod, nome, gerar in GERADORES:
        img = gerar()
        print(f"  {salvar(img, mod, nome)}")
        feitas.append(img)
    for mod, nome, gerar, ticks in ANIMADAS:
        caminho = salvar(gerar(), mod, nome)
        with open(caminho + ".mcmeta", "w", encoding="utf-8", newline="\n") as f:
            f.write('{\n  "animation": {\n    "frametime": %d\n  }\n}\n' % ticks)
        print(f"  {caminho} (+ .mcmeta, animada)")
    for mod, nome, gerar in ITENS_GERADOS:
        os.makedirs(ITENS[mod], exist_ok=True)
        caminho = os.path.join(ITENS[mod], nome + ".png")
        Image.fromarray(np.clip(gerar(), 0, 255).astype(np.uint8), "RGBA").save(caminho)
        print(f"  {caminho}")
    if "--previa" in sys.argv:
        destino = os.path.join(os.environ.get("TEMP", RAIZ), "devilsden_previa_texturas.png")
        print(f"  previa: {previa(feitas, destino)}")
