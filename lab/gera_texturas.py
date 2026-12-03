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
    "devilsden_ruinas": os.path.join(RAIZ, "mods", "ruinas", "src", "main", "resources", "assets",
                                     "devilsden_ruinas", "textures", "block"),
}
ITENS = {
    "devilsden_terra": os.path.join(RAIZ, "mods", "terra", "src", "main", "resources", "assets",
                                    "devilsden_terra", "textures", "item"),
}
# A Atmosfera: as particulas das tempestades e a textura da chuva. A chuva do jogo e' substituida
# pela NOSSA (o mod traz assets/minecraft/textures/environment/rain.png): desenho nosso, do zero.
ATMOSFERA = os.path.join(RAIZ, "mods", "atmosfera", "src", "main", "resources", "assets")
PARTICULAS = os.path.join(ATMOSFERA, "devilsden_atmosfera", "textures", "particle")
CHUVA = os.path.join(ATMOSFERA, "minecraft", "textures", "environment", "rain.png")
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
    """Salva RGB, ou RGBA quando a imagem tem 4 canais (o fogo tem partes transparentes)."""
    os.makedirs(TEXTURAS[mod], exist_ok=True)
    caminho = os.path.join(TEXTURAS[mod], nome + ".png")
    Image.fromarray(np.clip(img, 0, 255).astype(np.uint8), "RGBA" if img.shape[2] == 4 else "RGB").save(caminho)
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


def obsidiana_dos_bosses():
    """A obsidiana dos bosses (o Topo do Nether, etapa 5, 03/12/2026; a especificacao 05-etapa5, 2.3): rocha vulcanica quase negra,
    com fissuras de brasa apagada que dao a volta (o vermelho do ceu do ermo, 140,74,63, escurecido) e um miolo mais claro em poucos
    pixels. A diferenca para a obsidiana do jogo e' a LUMINANCIA (o dono e' daltonico): fissuras claras sobre fundo escuro, nunca so'
    o matiz. As regras por numero estao no lab/test_obsidiana_dos_bosses.py. Arte nossa, do zero (nada copiado da Mojang)."""
    rng = np.random.default_rng(4011)
    v = normalizar(0.45 * ruido(rng, 8) + 0.30 * ruido(rng, 4) + 0.25 * rng.random((N, N)))
    img = paleta(v ** 1.25, ["#120D10", "#1A1216", "#21171B", "#2A1D20", "#332326"])
    tons = [hexa("#5C2E28"), hexa("#7A3C33"), hexa("#96503F")]
    miolo = hexa("#B8735A")
    fissura = np.zeros((N, N), dtype=int)  # 0 fora; 1, 2, 3 o tom (o maior vence)
    meios = []

    def caminhar(x, y, dx, dy, passos):
        trilha = []
        for _ in range(passos):
            trilha.append((x % N, y % N))
            r = rng.random()
            if r < 0.30:  # vira um pouco (o passo segue de 1 pixel, entre os 8 vizinhos)
                dx, dy = (dx + int(rng.integers(-1, 2))), (dy + int(rng.integers(-1, 2)))
                dx, dy = max(-1, min(1, dx)), max(-1, min(1, dy))
                if dx == 0 and dy == 0:
                    dx = 1
            x, y = x + dx, y + dy
        return trilha

    for q in range(4):  # uma fissura por quarto do bloco (nada se amontoa num canto)
        x, y = (q % 2) * 8 + int(rng.integers(1, 7)), (q // 2) * 8 + int(rng.integers(1, 7))
        dx, dy = [(1, 0), (0, 1), (1, 1), (1, -1)][int(rng.integers(0, 4))]
        trilha = caminhar(x, y, dx, dy, int(rng.integers(10, 15)))
        n = len(trilha)
        for i, (px, py) in enumerate(trilha):
            meio = 1.0 - abs(i - (n - 1) / 2) / ((n - 1) / 2)  # 0 nas pontas, 1 no meio
            fissura[py, px] = max(fissura[py, px], 1 + int(meio * 2.2))
        meios.append(trilha[n // 2])
        # o ramo: sai de um ponto do meio, para o lado
        bx, by = trilha[int(rng.integers(n // 3, 2 * n // 3 + 1))]
        ramo = caminhar(bx, by, int(rng.integers(-1, 2)) or 1, int(rng.integers(-1, 2)), int(rng.integers(3, 5)))
        for i, (px, py) in enumerate(ramo):
            fissura[py, px] = max(fissura[py, px], 2 if i == 0 else 1)
    for t in (1, 2, 3):
        img[fissura == t] = tons[t - 1]
    for (px, py) in meios[:4]:
        img[py, px] = miolo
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


# ---------------------------------------------------------------------------- o bioma vulcanico
def escoria_radioativa():
    """Rocha vulcanica quase preta com veios verdes que brilham: o material radioativo onde queima o
    fogo verde (pedido do dono, 03/10/2026). Os veios sao as cristas de um ruido (onde ele passa
    pelo meio), entao formam linhas finas e emendam nas bordas como o resto."""
    # ⛑ 03/10/2026 — com as cristas de um ruido so', os veios cobriam o bloco num padrao de colmeia,
    # verde demais e repetido. Misturar duas escalas quebra a regularidade; limites mais altos afinam.
    rng = np.random.default_rng(7007)
    v = normalizar(0.55 * ruido(rng, 8) + 0.25 * ruido(rng, 4) + 0.20 * rng.random((N, N)))
    img = paleta(v, ["#1D1F20", "#26292A", "#303335", "#3B3F41"])
    crista = 1 - np.abs(2 * normalizar(0.7 * ruido(rng, 4) + 0.3 * ruido(rng, 8)) - 1)
    img[crista > 0.88] = hexa("#1B5E2A")
    img[crista > 0.93] = hexa("#2FCB45")
    img[crista > 0.975] = hexa("#8CFF7A")
    pintas = rng.random((N, N))
    img[pintas > 0.99] = hexa("#5CFF6A")
    return img


def _ruido_alto(rng, celulas_x, celulas_y, largura, altura):
    """Ruido suave que da' a volta, num retangulo (o fogo anima subindo por uma faixa alta)."""
    grade = rng.random((celulas_y, celulas_x))
    saida = np.zeros((altura, largura))
    for y in range(altura):
        for x in range(largura):
            gx, gy = x * celulas_x / largura, y * celulas_y / altura
            x0, y0 = int(gx) % celulas_x, int(gy) % celulas_y
            x1, y1 = (x0 + 1) % celulas_x, (y0 + 1) % celulas_y
            fx, fy = gx - int(gx), gy - int(gy)
            fx, fy = fx * fx * (3 - 2 * fx), fy * fy * (3 - 2 * fy)
            a = grade[y0, x0] * (1 - fx) + grade[y0, x1] * fx
            b = grade[y1, x0] * (1 - fx) + grade[y1, x1] * fx
            saida[y, x] = a * (1 - fy) + b * fy
    return saida


def fogo_radioativo(semente):
    """O fogo verde, animado: 32 quadros 16x16, como o fogo do jogo (mesmo formato, arte nossa).
    Um ruido que da' a volta numa faixa de 64 de altura sobe 2 pixels por quadro: depois de 32
    quadros volta ao comeco, e a animacao emenda sem pulo. O ruido vira chama onde passa de um
    limite (mais forte embaixo, sumindo no alto), com o miolo quase branco e a borda verde-escura."""
    # ⛑ 03/10/2026 — com o perfil (y/16)^0.85, a chama so' ocupava o terco de baixo do bloco. O fogo
    # do jogo sobe quase ate' o alto: o perfil agora comeca em 0.35 e as celulas do ruido sao
    # mais altas que largas (linguas de fogo em pe').
    rng = np.random.default_rng(semente)
    faixa = 0.65 * _ruido_alto(rng, 6, 6, N, 64) + 0.35 * _ruido_alto(rng, 12, 12, N, 64)
    altura = 0.35 + 0.65 * ((np.arange(N) + 1) / N) ** 0.7     # fraco no alto, forte embaixo
    cores = [("#0E5A1C", 0.42), ("#1E9E2E", 0.53), ("#4EE04A", 0.66), ("#A8FF7A", 0.80), ("#E8FFD0", 0.95)]
    quadros = []
    for k in range(32):
        v = np.roll(faixa, -2 * k, axis=0)[0:N] * altura[:, None] * 1.3
        img = np.zeros((N, N, 4))
        for cor, limite in cores:
            img[v >= limite, :3] = hexa(cor)
            img[v >= limite, 3] = 255
        quadros.append(img)
    return np.vstack(quadros)


# --------------------------------------------------------------------------- a atmosfera (M2)
def particula(semente, cores, raio, alfa):
    """Uma particula 8x8: uma mancha de raio ~'raio' com borda irregular e transparencia 'alfa'."""
    rng = np.random.default_rng(semente)
    yy, xx = np.mgrid[0:8, 0:8]
    d = np.sqrt((xx - 3.5 + rng.uniform(-0.6, 0.6)) ** 2 + (yy - 3.5 + rng.uniform(-0.6, 0.6)) ** 2)
    d = d + rng.uniform(-0.5, 0.5, (8, 8))
    img = np.zeros((8, 8, 4))
    dentro = d <= raio
    escolha = rng.integers(0, len(cores), (8, 8))
    for i, c in enumerate(cores):
        img[dentro & (escolha == i), :3] = hexa(c)
    img[dentro, 3] = alfa * np.clip(1.2 - d[dentro] / (raio + 0.01), 0.35, 1.0)
    return img


def chuva_acida():
    """A chuva ácida: riscos finos verde-amarelados (64x256, como a textura de chuva do jogo, que
    o jogo faz descer). Cada risco tem cabeça mais forte e cauda que some."""
    rng = np.random.default_rng(9301)
    img = np.zeros((256, 64, 4))
    for _ in range(170):
        x = int(rng.integers(0, 64))
        y = int(rng.integers(0, 256))
        comprimento = int(rng.integers(4, 12))
        cor = hexa(["#B9F25A", "#9EDB45", "#D8FF8C"][int(rng.integers(0, 3))])
        for k in range(comprimento):
            img[(y + k) % 256, x, :3] = cor
            img[(y + k) % 256, x, 3] = 210 * (0.35 + 0.65 * k / comprimento)
    return img


PARTICULAS_GERADAS = [
    ("areia_0", lambda: particula(9401, ["#C9A27E", "#B08A62", "#D8B78F"], 1.3, 230)),
    ("areia_1", lambda: particula(9402, ["#C9A27E", "#B08A62", "#D8B78F"], 1.8, 230)),
    ("areia_2", lambda: particula(9403, ["#BC9A74", "#A27F5A", "#D0AE86"], 1.0, 230)),
    ("poeira_0", lambda: particula(9411, ["#8E8C86", "#9C9A94", "#7E7C77"], 3.0, 130)),
    ("poeira_1", lambda: particula(9412, ["#8E8C86", "#9C9A94", "#7E7C77"], 3.6, 110)),
    ("poeira_2", lambda: particula(9413, ["#85837E", "#96948E"], 2.6, 140)),
    ("cinza_0", lambda: particula(9421, ["#2A2725", "#3A3633", "#1E1C1B"], 1.5, 235)),
    ("cinza_1", lambda: particula(9422, ["#2A2725", "#3A3633", "#4A4541"], 2.0, 225)),
    ("cinza_2", lambda: particula(9423, ["#1E1C1B", "#2A2725"], 1.2, 240)),
]


# ----------------------------------------------------------------------- a ferrovia (M4A1a)
# A bitola larga do dono (07/10/2026). As faixas de UV de cada textura sao as de GeometriaDoTrilho.uv (mods/ruinas):
# o dormente e o trilho usam linhas da textura, nao o quadrado inteiro. Sementes 9501 a 9512.
def _pedras(rng, quantas, tons, contorno):
    """Brita angulosa (tileavel): cada pixel e' da pedra cujo centro esta' mais perto, dando a volta no bloco; cada
    pedra tem um tom; a borda de baixo de cada pedra e' a sombra (o contorno escuro) e a de cima, o brilho."""
    # ⛑ 07/10/2026 — com o contorno em toda a volta (onde duas pedras quase empatam), pedras de 2-3 px viravam metade
    # contorno: a brita ficava escura e manchada. A sombra so' embaixo deixa o volume e um terco escuro.
    centros = rng.random((quantas, 2)) * N
    cor = rng.integers(0, len(tons), quantas)
    luz = rng.uniform(-8, 8, quantas)
    grao = rng.uniform(-6, 6, (N, N))
    dona = np.zeros((N, N), dtype=int)
    for y in range(N):
        for x in range(N):
            d = (centros - (x + 0.5, y + 0.5) + N / 2) % N - N / 2
            dona[y, x] = int(np.argmin(np.hypot(d[:, 0], d[:, 1])))
    img = np.zeros((N, N, 3))
    for y in range(N):
        for x in range(N):
            a = dona[y, x]
            img[y, x] = hexa(tons[cor[a]]) + luz[a] + grao[y, x]
            if dona[(y + 1) % N, x] != a:
                img[y, x] = hexa(contorno) + grao[y, x] * 0.5
            elif dona[(y - 1) % N, x] != a:
                img[y, x] += 14
    return img


def lastro():
    """A brita da via: pedras angulosas de 2 a 3 px, cinza (do escuro ao claro), contorno escuro e uns pontos de
    ferrugem (o po' do trilho que a chuva leva para o lastro)."""
    # ⛑ 07/10/2026 — a 1a versao (cinco tons do #4F4C48 ao #9E978C) virou camuflagem na previa 3x3: as pedras
    # claras grandes faziam um desenho que se repetia. Tons mais perto uns dos outros.
    rng = np.random.default_rng(9501)
    img = _pedras(rng, 30, ["#5E5A55", "#6A665F", "#77726A", "#847E75", "#8F897F"], "#3A3632")
    sorteio = rng.random((N, N))
    img[sorteio < 0.03] = hexa("#6B4A33")
    return img


def cascalho():
    """O cascalho da berma: mais fino e mais marrom que o lastro, com terra entre as pedrinhas."""
    rng = np.random.default_rng(9502)
    img = _pedras(rng, 52, ["#5A5045", "#6B6053", "#7D7262", "#8E8372"], "#40382F")
    terra = normalizar(0.6 * ruido(rng, 4) + 0.4 * rng.random((N, N)))
    img[terra > 0.72] = paleta(normalizar(rng.random((N, N))), ["#4A3F33", "#55493B"])[terra > 0.72]
    return img


def _veio(rng, linhas, tons):
    """Linhas de madeira com o veio ao comprido (ruido esticado em u)."""
    v = normalizar(0.55 * np.repeat(rng.random((N, 1)), N, axis=1) + 0.30 * ruido(rng, 4) + 0.15 * rng.random((N, N)))
    return paleta(v, tons)[:linhas]


def dormente_madeira():
    """O dormente de madeira (faixas de UV): linhas 0-3 o topo (o veio comprido, duas rachaduras e as placas escuras
    onde passam os trilhos, em u 3 e 12), linha 4 o lado; linhas 6-9 o topo podre (escuro, cinza, a borda comida) e 10
    o lado podre. A madeira velha e' cinza-marrom, com o creosoto escuro."""
    # ⛑ 07/10/2026 — a 1a versao (do #3B2E25 ao #7A6450, o creosoto novo) sumia no lastro na previa vista de cima: o
    # dormente velho e' cinza-marrom, desbotado pelo sol.
    rng = np.random.default_rng(9503)
    tons = ["#4E4034", "#5C4C3E", "#6A5847", "#786551", "#86725C"]
    img = np.zeros((N, N, 3))
    img[:] = _veio(rng, N, tons)
    # as rachaduras ao comprido, finas e fora do meio (no meio, todo dormente ganhava a mesma risca escura)
    for y, x0 in ((1, int(rng.integers(5, 8))), (2, int(rng.integers(9, 11)))):
        img[y, x0:x0 + int(rng.integers(2, 4))] = hexa("#463A2F")
    for x in (2, 3, 12, 13):                                        # a placa de apoio do trilho, de aco enferrujado
        img[0:4, x] = hexa("#3A2A22" if x in (2, 13) else "#5E3A24")
    img[4] = _veio(rng, 1, ["#3A2E25", "#45372C", "#504033"])[0]
    img[5] = img[4]
    podre = _veio(rng, 5, ["#3A322B", "#463C33", "#52473C", "#5E5245"])
    img[6:11] = podre
    for x in range(N):                                              # a borda comida do topo podre
        if rng.random() < 0.35:
            img[6 if rng.random() < 0.5 else 9, x] = hexa("#17120F")
    # ⛑ 08/10/2026 — o lado podre quase preto (#1E1814 a #332A22) parecia defeito de luz nas fotos da via continua: mais
    # escuro que o lado bom, mas ainda madeira
    img[10] = _veio(rng, 1, ["#2E241C", "#382C22", "#43352A"])[0]
    img[11:] = _veio(rng, 5, tons)
    return img


def dormente_concreto():
    """O dormente de concreto (o mesmo arranjo do de madeira): cinza claro, os grampos escuros enferrujados em u 3 e
    12, o meio mais estreito (mais escuro); nas linhas 6-10, o trincado."""
    rng = np.random.default_rng(9504)
    v = normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 8))
    img = paleta(v, ["#7E7B74", "#8A8780", "#97948C", "#A8A59C"])
    img[0:4, 6:10] *= 0.86                                          # o meio afinado (a sombra da cintura)
    img[6:10, 6:10] *= 0.86
    for x in (2, 3, 12, 13):                                        # o grampo (o clipe que prende o trilho)
        for y in (0, 3, 6, 9):
            img[y, x] = hexa("#4A3A30")
        img[1:3, x] = hexa("#5E3A24")
        img[7:9, x] = hexa("#5E3A24")
    img[4] = img[4] * 0.78
    img[5] = img[4]
    img[10] = img[10] * 0.78
    for _ in range(2):                                              # as trincas do trincado
        x = int(rng.integers(1, 15))
        for y in range(6, 11):
            img[y, x % N] = hexa("#4C4A45")
            x += int(rng.integers(-1, 2))
    img[6:10, 0] = hexa("#5C5A54")                                  # a ponta lascada
    img[9, 14:16] = hexa("#5C5A54")
    return img


def trilho():
    """O trilho enferrujado (faixas de UV): linhas 0-1 o boleto visto de cima (ferrugem, um fio mais claro no meio,
    gasto pelas rodas antes do fim), 2-3 a alma escura (o lado; o sulco da passagem usa a linha 2), 4-5 a ponta (o
    perfil em I). O resto, ferrugem."""
    rng = np.random.default_rng(9505)
    img = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 8)), ["#4E3020", "#5E3A26", "#6C432B", "#7A4C31"])
    # ⛑ 07/10/2026 — o boleto na cor da alma (do #6C432B ao #86563A) nao se destacava do dormente na previa: o topo
    # do trilho e' a ferrugem mais clara, onde a roda gastou antes do fim.
    img[0] = paleta(normalizar(rng.random((N, N))), ["#7A4C31", "#8A5838", "#9A6440", "#A56C46"])[0]
    img[1] = paleta(normalizar(rng.random((N, N))), ["#6C432B", "#7A4C31", "#86563A"])[1]
    img[2] = paleta(normalizar(rng.random((N, N))), ["#241914", "#2E211A", "#382820"])[2]
    img[3] = paleta(normalizar(rng.random((N, N))), ["#2E211A", "#3A2A20", "#4A3226"])[3]
    img[4:6, 0:2] = hexa("#2A1E17")                                 # o perfil em I: o boleto, a alma e o patim
    img[4, 0:2] = hexa("#6C432B")
    img[5, 0:2] = hexa("#4E3020")
    return img


def passagem():
    """O painel da passagem de nivel: borracha escura com estrias finas, em placas de 8 texels separadas por juntas
    escuras, e as travas (os parafusos) de concreto claro nos cantos."""
    rng = np.random.default_rng(9506)
    v = normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4))
    img = paleta(v, ["#2C2C2E", "#333335", "#3A3A3C", "#424244"])
    for y in range(N):
        if y % 2 == 1:
            img[y] += 6                                             # as estrias da borracha
    img[:, (0, 8)] = hexa("#1C1C1E")                                # as juntas
    img[(0, 8), :] = hexa("#1C1C1E")
    for x in (2, 6, 10, 14):
        for y in (2, 6, 10, 14):
            if rng.random() < 0.8:
                img[y, x] = hexa("#6E6C68")
    return img


def _barra_diagonal(img, rng, sobe=True):
    """A barra de aco enferrujada de canto a canto (3 px), com rebites: emenda na diagonal do bloco vizinho."""
    tons = paleta(normalizar(rng.random((N, N))), ["#4A3426", "#5A3E2C", "#6B4832", "#7A5236"])
    for y in range(N):
        for x in range(N):
            d = (x + y - (N - 1)) if sobe else (x - y)
            if abs(d) <= 1:
                img[y, x, :3] = tons[y, x]
                img[y, x, 3] = 255
                if d == 0 and (x % 5 == 2):
                    img[y, x, :3] = hexa("#8A6A4E")                 # o rebite
    return img


def trelica():
    """O painel da trelica (RGBA, recorte): a barra que SOBE, de baixo a esquerda para cima a direita; o resto e' vao."""
    rng = np.random.default_rng(9507)
    return _barra_diagonal(np.zeros((N, N, 4)), rng, True)


def trelica_cruz():
    """A cruz da trelica (RGBA): as duas barras."""
    rng = np.random.default_rng(9508)
    img = _barra_diagonal(np.zeros((N, N, 4)), rng, True)
    return _barra_diagonal(img, rng, False)


def para_choque():
    """O para-choque da via (faixas de UV): em cima a esquerda (12 x 6) a frente da viga, listrada em diagonal de
    vermelho e branco desbotados; embaixo dela (12 x 4) o topo da viga; a direita (4 x 12) o lado do poste com os
    parafusos e (4 x 4) o topo dele; o resto, aco enferrujado."""
    rng = np.random.default_rng(9509)
    img = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 8)), ["#3E3B38", "#4A4540", "#55504A"])
    img = _ferrugem(img, rng, 0.5, ("#5E3A24", "#74462A", "#8A5530"))
    for y in range(6):
        for x in range(12):
            listra = ((x + y) // 3) % 2 == 0
            img[y, x] = hexa("#8E3B32" if listra else "#CFC8B8") + rng.uniform(-12, 8)
    sujeira = rng.random((6, 12)) < 0.18
    img[0:6, 0:12][sujeira] = hexa("#6B4A33")
    img[0, 0:12] *= 0.8
    img[5, 0:12] *= 0.8
    for y in (2, 9):
        img[y, 13] = hexa("#7A706A")
        img[y, 14] = hexa("#7A706A")
    return img


def geradores_da_ferrovia():
    """As entradas (mod, nome, gerador) para a lista GERADORES."""
    m = "devilsden_ruinas"
    return [(m, "lastro", lastro), (m, "cascalho", cascalho), (m, "dormente_madeira", dormente_madeira),
            (m, "dormente_concreto", dormente_concreto), (m, "trilho", trilho), (m, "passagem", passagem),
            (m, "trelica", trelica), (m, "trelica_cruz", trelica_cruz), (m, "para_choque", para_choque)]


# --------------------------------------------------------------------------- o metro (M4A1c)
# O metro das metropoles grandes: a via e' a da ferrovia (o trilho, o lastro, o para-choque); aqui so' o que o metro pede de
# novo. Sementes 9701 a 9709 (livres: 9705, 9706 e de 9710 em diante). A luminaria de teto usa faixas de UV
# (lab/gera_metro.py). A placa do metro e' so' o simbolo (a frente de um trem), sem letra nenhuma: o estilo "sem pais".
CORES_DO_AZULEJO = {"branco": ["#B7B4AB", "#C1BEB5", "#CAC7BE", "#D2CFC6"],
                    "creme": ["#B6A988", "#C0B391", "#C9BC9A", "#D1C4A2"],
                    "cinza": ["#878A89", "#919493", "#9B9E9D", "#A4A7A6"]}


def _azulejo(semente, cor, rachado):
    """O azulejo de metro: ladrilhos de 7 x 3 px em fiada corrida (a de baixo deslocada meio ladrilho), o rejunte escuro de
    1 px, o brilho do esmalte no canto de cima de cada peca, a sujeira em manchas e escorrida. Rachado: uma peca caida
    (aparece o reboco de baixo, pardo) e as trincas finas."""
    # ⛑ 07/10/2026 — com duas pecas caidas em fiadas vizinhas, a previa 3x3 mostrava uma "barra" diagonal repetida.
    rng = np.random.default_rng(semente)
    img = paleta(normalizar(0.5 * rng.random((N, N)) + 0.5 * ruido(rng, 4)), CORES_DO_AZULEJO[cor])
    rejunte = hexa("#57534C")
    for y in range(N):
        fila = y // 4
        for x in range(N):
            if y % 4 == 3 or (x + 4 * (fila % 2)) % 8 == 7:
                img[y, x] = rejunte + rng.uniform(-6, 6)
    for fila in range(4):
        for k in range(2):
            x0 = (8 * k + 4 * (fila % 2)) % N
            img[4 * fila, x0] = np.minimum(img[4 * fila, x0] + 24, 255)
            img[4 * fila, (x0 + 1) % N] = np.minimum(img[4 * fila, (x0 + 1) % N] + 12, 255)
    sujo = ruido(rng, 4)
    img[sujo < 0.3] *= 0.88
    img = _escorrido(img, rng, 3, 0.9)
    if rachado:
        pecas = [(f, k) for f in range(4) for k in range(2)]
        reboco = paleta(normalizar(rng.random((N, N))), ["#5E554A", "#6A6054", "#766B5E"])
        for i in rng.choice(len(pecas), 1, replace=False):
            f, k = pecas[i]
            x0 = (8 * k + 4 * (f % 2)) % N
            for y in range(4 * f, 4 * f + 3):
                for dx in range(7):
                    img[y, (x0 + dx) % N] = reboco[y, (x0 + dx) % N]
        img = _rachaduras(img, rng, 2, "#4A463F")
    return img


def _aduela(semente, rachada):
    """A aduela do tubo: o concreto pre-moldado (mais liso e escuro que o da ponte), a junta do anel na esquerda (a cada
    bloco) e a junta entre as aduelas no meio, os nichos dos parafusos com a ferrugem escorrida, e a infiltracao (as manchas
    escuras e o branco do salitre). Rachada: as trincas e o canto lascado."""
    rng = np.random.default_rng(semente)
    v = normalizar(0.45 * rng.random((N, N)) + 0.35 * ruido(rng, 8) + 0.20 * ruido(rng, 4))
    img = paleta(v, ["#75736C", "#7F7D76", "#89877F", "#929088"])
    junta = hexa("#3C3A36")
    # ⛑ 07/10/2026 — com a junta das aduelas inteira no meio, a previa 3x3 era um quadriculado de ladrilho: desencontrada
    img[:, 0] = junta
    img[7, 0:9] = junta
    img[15, 8:16] = junta
    for y, x in ((3, 2), (11, 2), (5, 9), (9, 13)):
        img[y:y + 2, x:x + 2] = hexa("#2B2A27")
        for k in range(2, int(rng.integers(3, 6))):
            if y + k < N:
                img[y + k, x] = img[y + k, x] * 0.7 + hexa("#6E452C") * 0.3
    mancha = ruido(rng, 4)
    img[mancha < 0.25] *= 0.86
    sal = (mancha > 0.8) & (rng.random((N, N)) < 0.5)
    img[sal] = img[sal] * 0.6 + hexa("#C8C6BC") * 0.4
    if rachada:
        img = _rachaduras(img, rng, 2, "#3E3C37")
        for y in range(10, 16):
            for x in range(12 + (15 - y) // 2, N):
                img[y, x] = img[y, x] * 0.78
    return img


def borda_da_plataforma():
    """O topo da borda da plataforma: o piso tatil de alerta, amarelo desbotado, com os botoes (2 x 2 px, o brilho em cima
    e a sombra embaixo) em grade de 4; alguns arrancados, a sujeira dos passos."""
    rng = np.random.default_rng(9707)
    img = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), ["#9C8638", "#A88F3E", "#B39944", "#BDA24B"])
    for by in range(4):
        for bx in range(4):
            if rng.random() < 0.12:
                continue
            # ⛑ 07/10/2026 — os botoes quase sumiam na previa: o brilho mais claro e a sombra mais escura
            y, x = 4 * by + 1, 4 * bx + 1
            img[y, x] = hexa("#E2CE78")
            img[y, x + 1] = hexa("#D4BE64")
            img[y + 1, x] = hexa("#9A8434")
            img[y + 1, x + 1] = hexa("#6A5A24")
            img[y + 2, x + 1] = img[y + 2, x + 1] * 0.85
    sujo = ruido(rng, 4)
    img[sujo < 0.35] = img[sujo < 0.35] * 0.8 + hexa("#5E574A") * 0.2
    return _envelhecer(img, rng, 0.04, 0.12)


def luminaria_de_teto():
    """A calha da luminaria de teto (faixas de UV, as de lab/gera_metro.py): linhas 0-5 o difusor visto de baixo (o plastico
    amarelado, as sombras das duas lampadas, a trinca e o buraco), 6-11 a chapa da calha (cinza, os parafusos, a ferrugem) e
    12-15 as pontas, mais escuras."""
    rng = np.random.default_rng(9708)
    img = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), ["#55585B", "#5F6265", "#696C6F", "#73767A"])
    img = _ferrugem(img, rng, 0.75)
    difusor = paleta(normalizar(0.7 * rng.random((N, N)) + 0.3 * ruido(rng, 4)), ["#A9A596", "#B4B0A1", "#BEBAAB"])
    img[0:6] = difusor[0:6]
    img[0, :] = img[5, :] = hexa("#4C4F52")
    img[2, 1:15] *= 0.82
    img[3, 1:15] *= 0.82
    x = int(rng.integers(3, 9))
    for y in range(1, 5):
        img[y, x] = hexa("#6E6A5E")
        x += int(rng.integers(0, 2))
    img[1:4, 11:14] = hexa("#202224")
    img[8, ::5] = hexa("#3A3C3E")
    img[12:16] *= 0.78
    return img


# O simbolo da placa do metro (12 x 12, no meio do bloco): a frente de um trem. ' ' e' o fundo; '#' o contorno claro,
# 'b' a chapa da frente, 'w' a janela larga, 'o' os farois. Sem letra (o estilo "sem pais").
FRENTE_DO_TREM = [
    "   ######   ",
    "  #bbbbbb#  ",
    " #bbbbbbbb# ",
    "#bwwwwwwwwb#",
    "#bwwwwwwwwb#",
    "#bwwwwwwwwb#",
    "#bbbbbbbbbb#",
    "#bbbbbbbbbb#",
    "#boobbbboob#",
    "#boobbbboob#",
    " #bbbbbbbb# ",
    "  ##    ##  ",
]


def placa_do_metro():
    """A placa do metro: a moldura de metal escuro com ferrugem (a do letreiro), o fundo azul-escuro e a frente do trem no
    meio, tudo desbotado e sujo."""
    rng = np.random.default_rng(9709)
    img = paleta(normalizar(0.7 * rng.random((N, N)) + 0.3 * ruido(rng, 4)), ["#1F3048", "#243651", "#2A3D59"])
    cores = {"#": "#D3CFC3", "b": "#5B6A7E", "w": "#151B24", "o": "#E0CF86"}
    for y, linha in enumerate(FRENTE_DO_TREM):
        for x, ch in enumerate(linha):
            if ch != " ":
                img[2 + y, 2 + x] = hexa(cores[ch]) + rng.uniform(-8, 8)
    moldura = paleta(normalizar(rng.random((N, N))), ["#34312E", "#3E3A36", "#48433E"])
    borda = np.zeros((N, N), dtype=bool)
    borda[0, :] = borda[N - 1, :] = borda[:, 0] = borda[:, N - 1] = True
    img[borda] = moldura[borda]
    img[borda & (rng.random((N, N)) < 0.25)] = hexa("#6E452C")
    img = _escorrido(img, rng, 2, 0.86)
    return _envelhecer(img, rng, 0.05, 0.12)


def geradores_do_metro():
    """As entradas (mod, nome, gerador) do metro para a lista GERADORES."""
    m = "devilsden_ruinas"
    lista = []
    for i, cor in enumerate(("branco", "creme", "cinza")):
        lista.append((m, f"azulejo_{cor}", lambda c=cor, i=i: _azulejo(9701 + i, c, False)))
        lista.append((m, f"azulejo_{cor}_rachado", lambda c=cor, i=i: _azulejo(9701 + i, c, True)))
    lista += [(m, "aduela", lambda: _aduela(9704, False)), (m, "aduela_rachada", lambda: _aduela(9704, True)),
              (m, "borda_da_plataforma", borda_da_plataforma), (m, "luminaria_de_teto", luminaria_de_teto),
              (m, "placa_do_metro", placa_do_metro)]
    return lista


# ------------------------------------------------------------------------- as rodovias (M3a)
def _rachaduras(img, rng, quantas, cor):
    """Rachaduras finas e tortas: caminhadas que mudam de rumo aos poucos e dao a volta no bloco
    (o desenho emenda com o vizinho e vira uma rede, em vez de um simbolo repetido)."""
    # ⛑ 04/10/2026 — a 1a versao andava em linha reta com degraus e um pixel claro ao lado: na
    # previa 3x3, cada bloco tinha o mesmo "simbolo" (um + e um |). Com o rumo mudando aos poucos e
    # rachaduras mais compridas, elas atravessam a borda e ligam umas nas outras.
    for _ in range(quantas):
        fx, fy = float(rng.integers(0, N)), float(rng.integers(0, N))
        rumo = rng.uniform(0, 2 * np.pi)
        for _ in range(int(rng.integers(10, 19))):
            img[int(round(fy)) % N, int(round(fx)) % N] = hexa(cor)
            rumo += rng.normal(0, 0.45)
            fx += np.cos(rumo)
            fy += np.sin(rumo)
    return img


def _asfalto_base(semente, cores, agregado, escuro):
    """Grao fino (o betume) com pedrinhas do agregado, claras e escuras, espalhadas."""
    rng = np.random.default_rng(semente)
    v = normalizar(0.55 * rng.random((N, N)) + 0.25 * ruido(rng, 8) + 0.20 * ruido(rng, 4))
    img = paleta(v, cores)
    pedras = rng.random((N, N))
    img[pedras > 0.94] = hexa(agregado)
    img[pedras < 0.04] = hexa(escuro)
    return img, rng


def asfalto():
    """Asfalto velho: cinza-escuro de grao fino, com as pedrinhas claras do agregado aparecendo."""
    img, _ = _asfalto_base(9001, ["#2F3032", "#37383B", "#3F4043", "#48494C"], "#6E6E6A", "#232325")
    return img


def asfalto_rachado():
    """O asfalto comum com rachaduras escuras e lascas claras na borda delas."""
    img, rng = _asfalto_base(9002, ["#323335", "#3A3B3E", "#434447", "#4C4D50"], "#707070", "#262628")
    return _rachaduras(img, rng, 2, "#19191B")


def asfalto_arenoso():
    """O asfalto do deserto: coberto por uma camada de areia, 'levemente amarelado' (o dono,
    04/10/2026). O asfalto todo puxado para o bege, graos de areia por cima e, onde o vento juntou
    mais, manchas ralas de areia queimada (as cores da areia do bioma)."""
    # ⛑ 04/10/2026 — a 1a versao tinha manchas grandes e cheias de areia: na previa 3x3 parecia
    # camuflagem. A 2a, clara demais, sumiu no deserto na foto do jogo (m3a_deserto): o asfalto
    # precisa ser bem mais escuro que a areia em volta, e o amarelado so' um tom.
    rng = np.random.default_rng(9003)
    v = normalizar(0.55 * rng.random((N, N)) + 0.25 * ruido(rng, 8) + 0.20 * ruido(rng, 4))
    img = paleta(v, ["#423E37", "#4A453E", "#524D45", "#5B554B"])
    areia = ruido(rng, 4)
    camada = paleta(normalizar(rng.random((N, N))), ["#7A6E58", "#857761", "#968770"])
    junta = (areia > 0.66) & (rng.random((N, N)) < 0.6)
    img[junta] = camada[junta]
    graos = rng.random((N, N))
    img[graos > 0.94] = hexa("#8C7F66")
    img[graos < 0.03] = hexa("#332F2A")
    return _rachaduras(img, rng, 1, "#36312B")


def asfalto_empoeirado():
    """O asfalto do ermo: 'mais empoeirado… cinza apagado' (o dono, 04/10/2026). Pouco contraste,
    pontos de poeira clara e rachaduras que a poeira entupiu (mais claras que no asfalto comum)."""
    # ⛑ 04/10/2026 — a 1a versao (cinza medio, #58 a #73) ficou igual a pedra e ao cascalho do ermo
    # na foto do jogo (m3a_ermo): a estrada sumiu. Agora e' um cinza escuro apagado, entre o
    # asfalto comum e a pedra, com a poeira em pontos claros.
    img, rng = _asfalto_base(9004, ["#494948", "#51514F", "#595957", "#61615E"], "#7A7974", "#3A3A39")
    poeira = ruido(rng, 4)
    img[poeira > 0.72] = img[poeira > 0.72] * 0.88 + hexa("#8E8D88") * 0.12
    return _rachaduras(img, rng, 2, "#3E3E3D")


def asfalto_com_faixa():
    """O asfalto rachado com a faixa amarela do meio da pista, desbotada e falhada. A faixa corre de
    cima a baixo na textura (no topo do bloco, de norte a sul): o bloco gira para seguir a estrada."""
    img = asfalto_rachado()
    rng = np.random.default_rng(9005)
    tinta = paleta(normalizar(rng.random((N, N))), ["#9A8340", "#AD9447", "#BFA352"])
    largura = np.zeros((N, N), dtype=bool)
    largura[:, 6:10] = True
    borda = rng.random(N)
    largura[borda < 0.25, 5] = True
    largura[borda > 0.8, 10] = True
    falha = normalizar(0.6 * ruido(rng, 8) + 0.4 * rng.random((N, N))) < 0.22
    pinta = largura & ~falha
    img[pinta] = tinta[pinta]
    return img


def concreto():
    """Concreto velho de ponte: cinza-claro com poros escuros e manchas de chuva."""
    rng = np.random.default_rng(9006)
    v = normalizar(0.45 * rng.random((N, N)) + 0.35 * ruido(rng, 8) + 0.20 * ruido(rng, 4))
    img = paleta(v, ["#888884", "#93938F", "#9E9E99", "#A8A8A3"])
    img[ruido(rng, 4) < 0.25] *= 0.93
    poros = rng.random((N, N))
    img[poros < 0.06] = hexa("#6F6F6A")
    return img


def concreto_rachado():
    """O concreto com rachaduras, lascas que mostram o miolo mais escuro e um fio de ferrugem da
    armacao."""
    img = concreto()
    rng = np.random.default_rng(9007)
    lasca = ruido(rng, 4) < 0.16
    img[lasca] = img[lasca] * 0.86
    img = _rachaduras(img, rng, 2, "#5C5C56")
    x = int(rng.integers(2, N - 2))
    for y in range(int(rng.integers(2, 6)), int(rng.integers(8, 14))):
        img[y, x] = hexa("#7A5434")
    return img


def poste():
    """Cano de metal enferrujado, em faixas de cima a baixo (o modelo usa so' 4 colunas do meio)."""
    rng = np.random.default_rng(9008)
    colunas = ruido(rng, 8)[0:1, :].repeat(N, axis=0)
    v = normalizar(0.6 * colunas + 0.4 * rng.random((N, N)))
    img = paleta(v, ["#53565A", "#5E6165", "#696C70", "#75787C"])
    ferrugem = normalizar(0.7 * ruido(rng, 4) + 0.3 * rng.random((N, N)))
    tons = paleta(normalizar(rng.random((N, N))), ["#6B412A", "#7C4D2E", "#8E5A34"])
    img[ferrugem > 0.62] = tons[ferrugem > 0.62]
    return img


def luminaria():
    """A caixa de metal da luminaria: cinza-escuro, com ferrugem e o parafuso das bordas."""
    rng = np.random.default_rng(9009)
    v = normalizar(0.5 * rng.random((N, N)) + 0.5 * ruido(rng, 8))
    img = paleta(v, ["#3C3E41", "#45474A", "#4E5053", "#57595C"])
    img[ruido(rng, 4) > 0.7] = hexa("#6E452C")
    return img


def luminaria_vidro():
    """O vidro da luminaria, apagado: quase preto, com sujeira e rachaduras claras."""
    rng = np.random.default_rng(9010)
    v = normalizar(0.5 * rng.random((N, N)) + 0.5 * ruido(rng, 4))
    img = paleta(v, ["#1F2629", "#272F33", "#30393D", "#39444A"])
    return _rachaduras(img, rng, 2, "#6E7C82")


# ------------------------------------------------------------------- as vilas e as ruinas (M3b)
def reboco():
    """Parede de reboco pintada, desbotada: bege-claro de grao fino, com manchas de chuva e sujeira."""
    rng = np.random.default_rng(9101)
    v = normalizar(0.5 * rng.random((N, N)) + 0.3 * ruido(rng, 8) + 0.2 * ruido(rng, 4))
    img = paleta(v, ["#A9A293", "#B3AC9D", "#BDB6A7", "#C6C0B1"])
    mancha = ruido(rng, 4)
    img[mancha < 0.3] *= 0.9
    pontos = rng.random((N, N))
    img[pontos < 0.04] = hexa("#8E877A")
    return img


def reboco_rachado():
    """O reboco com rachaduras e lascas que caíram e mostram o tijolo por baixo."""
    img = reboco()
    rng = np.random.default_rng(9102)
    # ⛑ 04/10/2026 — com o ruído pixel a pixel, as lascas viraram pintinhas vermelhas por todo o bloco
    # (parecia sarampo). Só o ruído largo: poucas lascas, maiores.
    lasca = normalizar(ruido(rng, 4)) > 0.8
    tijolo = paleta(normalizar(rng.random((N, N))), ["#6A3B2C", "#7A4534", "#88503C"])
    img[lasca] = tijolo[lasca]
    return _rachaduras(img, rng, 2, "#6E675C")


def tijolo_queimado():
    """Tijolo vermelho-escuro, queimado: fileiras de 4 pixels desencontradas, rejunte cinza e fuligem."""
    rng = np.random.default_rng(9103)
    img = np.zeros((N, N, 3))
    tons = ["#5A3226", "#653A2C", "#714233", "#7C4A38"]
    for fileira in range(4):
        y0 = fileira * 4
        deslocamento = 0 if fileira % 2 == 0 else 4
        for k in range(2):
            x0 = (deslocamento + k * 8) % N
            cor = hexa(tons[int(rng.integers(0, len(tons)))]) + rng.uniform(-6, 6)
            for dy in range(3):
                for dx in range(7):
                    img[y0 + dy, (x0 + dx) % N] = cor + rng.uniform(-7, 7)
            for dy in range(4):
                img[y0 + dy, (x0 + 7) % N] = hexa("#4A443D")
        img[y0 + 3, :] = hexa("#4A443D")
    # a fuligem: manchas largas mais escuras (na 1a versão, pretas e grandes demais, repetiam o desenho)
    fuligem = ruido(rng, 4)
    img[fuligem > 0.72] = img[fuligem > 0.72] * 0.72
    return img


def entulho():
    """Entulho: pedaços de concreto, de tijolo e de reboco misturados com pó e frestas escuras. E' para
    o jogador nem reconhecer o que era (pedido do dono)."""
    rng = np.random.default_rng(9104)
    img = np.zeros((N, N, 3))
    pedacos = [("#8C8C87", "#9E9E98"), ("#6E3E2E", "#82503C"), ("#ADA697", "#BDB6A7"), ("#5E5E5A", "#6E6E6A")]
    celulas = (ruido(rng, 4) * 7 + ruido(rng, 8) * 5).astype(int) % len(pedacos)
    claro = rng.random((N, N))
    for i, (escuro, claro_hex) in enumerate(pedacos):
        img[celulas == i] = hexa(escuro)
        img[(celulas == i) & (claro > 0.6)] = hexa(claro_hex)
    fresta = rng.random((N, N))
    img[fresta < 0.08] = hexa("#2E2C2A")
    img[fresta > 0.95] = hexa("#B8B2A6")
    return img


def calcada():
    """Calçada de placas de concreto (4 por bloco), com o rejunte escuro, sujeira e uma placa trincada."""
    rng = np.random.default_rng(9105)
    v = normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 8))
    img = paleta(v, ["#8F8C85", "#99968F", "#A3A099", "#ACA9A2"])
    for k in range(N):
        img[k, 0] = hexa("#6A6761")
        img[k, 8] = hexa("#6A6761")
        img[0, k] = hexa("#6A6761")
        img[8, k] = hexa("#6A6761")
    sujeira = ruido(rng, 4)
    img[sujeira < 0.25] *= 0.88
    for k in range(5):
        img[9 + k, 10 + (k // 2)] = hexa("#5E5B55")
    return img


def vidro_quebrado():
    """O vidro da janela, quebrado e sujo: cinza-esverdeado translucido, com rachaduras claras e
    buracos (pixels transparentes) onde o vidro caiu. RGBA. O bloco de antes (desde a frente 2G da
    atualizacao de variacao, 17/10/2026, fora da geracao: as janelas saem na vidraca, lab/gera_vidro.py)."""
    rng = np.random.default_rng(9106)
    img = np.zeros((N, N, 4))
    img[..., :3] = paleta(normalizar(ruido(rng, 4) + 0.3 * rng.random((N, N))), ["#5E6E6A", "#6E7E7A", "#7E8E8A"])
    img[..., 3] = 120
    buraco = normalizar(0.8 * ruido(rng, 4) + 0.2 * rng.random((N, N))) > 0.62
    img[buraco, 3] = 0
    for _ in range(3):
        fx, fy = float(rng.integers(0, N)), float(rng.integers(0, N))
        rumo = rng.uniform(0, 2 * np.pi)
        for _ in range(int(rng.integers(6, 12))):
            x, y = int(round(fx)) % N, int(round(fy)) % N
            if img[y, x, 3] > 0:
                img[y, x, :3] = hexa("#D2DCDA")
                img[y, x, 3] = 200
            rumo += rng.normal(0, 0.5)
            fx += np.cos(rumo)
            fy += np.sin(rumo)
    return img


def vidro_quebrado_borda():
    """A borda do painel (o fio de cima do vidro, visto de lado): a mesma cor, mais opaca."""
    rng = np.random.default_rng(9107)
    img = np.zeros((N, N, 4))
    img[..., :3] = paleta(normalizar(rng.random((N, N))), ["#5A6A66", "#6A7A76"])
    img[..., 3] = 170
    return img


# ----------------------------------------------------------- os predios completos (M3c1)
def _ferrugem(img, rng, limite, tons=("#5E3A24", "#74462A", "#8A5530")):
    """Manchas de ferrugem por um ruido largo (acima do 'limite' vira ferrugem)."""
    mancha = normalizar(0.7 * ruido(rng, 4) + 0.3 * rng.random((N, N)))
    cor = paleta(normalizar(rng.random((N, N))), list(tons))
    img[mancha > limite] = cor[mancha > limite]
    return img


def viga_de_metal():
    """Aco de viga enferrujado: cinza-escuro, rebites em fileiras e a ferrugem escorrendo (pedido do
    dono, 06/10/2026: as vigas que sobram quando o concreto cai)."""
    rng = np.random.default_rng(9201)
    v = normalizar(0.5 * rng.random((N, N)) + 0.5 * ruido(rng, 8))
    img = paleta(v, ["#3E3B38", "#47433F", "#504B46", "#59534D"])
    img = _ferrugem(img, rng, 0.62)
    for y in (2, 13):
        for x in range(1, N, 4):
            img[y, x] = hexa("#706860")
            img[y + 1, x] = hexa("#2C2926")
    return img


def vergalhao():
    """O vergalhao: a barra de aco com as nervuras inclinadas, tomada de ferrugem."""
    rng = np.random.default_rng(9202)
    img = paleta(normalizar(rng.random((N, N))), ["#5A3A26", "#6B452C", "#7B5032"])
    for y in range(N):
        for x in range(N):
            if (x + y) % 4 == 0:
                img[y, x] = hexa("#3E2A1C")
    return img


def chapa_enferrujada():
    """Chapa ondulada enferrujada: as ondas de cima a baixo (claro, medio, escuro) e manchas de ferrugem e de tinta velha."""
    rng = np.random.default_rng(9203)
    onda = ["#6E6A64", "#7E7A73", "#5E5A55", "#4E4B47"]
    img = np.zeros((N, N, 3))
    for x in range(N):
        img[:, x] = hexa(onda[x % 4])
    img += (rng.random((N, N, 1)) - 0.5) * 10
    img = _ferrugem(img, rng, 0.55, ("#6A3E24", "#7E4A2A", "#935A32"))
    return img


def grade_enferrujada():
    """A grade enferrujada (RGBA): barras de pe a cada 4 pixels, uma travessa no meio e o vao transparente."""
    rng = np.random.default_rng(9204)
    img = np.zeros((N, N, 4))
    tons = paleta(normalizar(rng.random((N, N))), ["#4E3626", "#62432E", "#7A5436"])
    for x in (1, 2, 7, 8, 13, 14):
        img[:, x, :3] = tons[:, x]
        img[:, x, 3] = 255
    for y in (0, 7, 8, 15):
        img[y, :, :3] = tons[y, :]
        img[y, :, 3] = 255
    return img


def grade_enferrujada_borda():
    """A borda do painel da grade (a barra vista de cima)."""
    rng = np.random.default_rng(9205)
    img = np.zeros((N, N, 4))
    img[..., :3] = paleta(normalizar(rng.random((N, N))), ["#4E3626", "#62432E", "#7A5436"])
    img[..., 3] = 255
    return img


def vidro_sujo():
    """O vidro que sobrou inteiro (RGBA): cinza-amarronzado translucido, escorrido de poeira de cima para
    baixo, um reflexo claro na diagonal e uma rachadura fina. Tambem e' o INTEIRO da vidraca comum (a
    frente 2G, 17/10/2026: o lab/gera_vidro.py parte dele): mudar aqui muda os 31 desenhos dela."""
    rng = np.random.default_rng(9206)
    img = np.zeros((N, N, 4))
    img[..., :3] = paleta(normalizar(ruido(rng, 4) + 0.2 * rng.random((N, N))), ["#5F5A50", "#6B665B", "#777166"])
    escorrido = np.linspace(0, 1, N)[:, None] * normalizar(ruido(rng, 8)[0:1, :].repeat(N, axis=0) + 0.3)
    img[..., 3] = 95 + 110 * escorrido
    for k in range(5):
        img[3 + k, 10 - k, :3] = hexa("#B8B2A6")
        img[3 + k, 10 - k, 3] = 150
    return img


def vidro_sujo_borda():
    """A borda do vidro sujo (o fio de cima, visto de lado)."""
    rng = np.random.default_rng(9207)
    img = np.zeros((N, N, 4))
    img[..., :3] = paleta(normalizar(rng.random((N, N))), ["#5A554B", "#666156"])
    img[..., 3] = 180
    return img


def telha():
    """Telhas de barro velhas: fileiras de 4 pixels com a curva de cada telha (claro em cima, escuro
    embaixo), desbotadas e encardidas, e algumas mais escuras (trocadas ou queimadas)."""
    rng = np.random.default_rng(9208)
    img = np.zeros((N, N, 3))
    tons = ["#6E3B28", "#7E4630", "#8E5238", "#9C5E40"]
    for fileira in range(4):
        y0 = fileira * 4
        deslocamento = 0 if fileira % 2 == 0 else 2
        for k in range(4):
            x0 = (deslocamento + k * 4) % N
            base = rng.integers(0, 3)
            escura = rng.random() < 0.15
            for dy in range(4):
                cor = hexa(tons[min(3, base + (1 if dy == 0 else 0))]) * (0.9 if dy == 3 else 1.0)
                if escura:
                    cor = cor * 0.65
                for dx in range(4):
                    img[y0 + dy, (x0 + dx) % N] = cor + rng.uniform(-6, 6)
            img[y0 + 3, x0 % N] = hexa("#4A2A1E")
    sujeira = ruido(rng, 4)
    img[sujeira > 0.7] *= 0.8
    return img


def ar_condicionado():
    """O lado do ar-condicionado: caixa de metal cinza com as aletas da grade e a ferrugem escorrida."""
    rng = np.random.default_rng(9209)
    img = paleta(normalizar(rng.random((N, N))), ["#8C8E90", "#96989A", "#A0A2A4"])
    for y in range(3, 13):
        if y % 2 == 1:
            img[y, 2:14] = hexa("#5E6062")
    img[0, :] = img[N - 1, :] = hexa("#6E7072")
    img[:, 0] = img[:, N - 1] = hexa("#6E7072")
    for k in range(int(rng.integers(3, 6))):
        x = int(rng.integers(2, 14))
        for y in range(int(rng.integers(8, 12)), N - 1):
            img[y, x] = hexa("#7A5434")
    return img


def ar_condicionado_topo():
    """O alto e o fundo do ar-condicionado: chapa cinza encardida."""
    rng = np.random.default_rng(9210)
    img = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), ["#7E8082", "#888A8C", "#929496"])
    img[0, :] = img[N - 1, :] = hexa("#6E7072")
    img[:, 0] = img[:, N - 1] = hexa("#6E7072")
    return img


# ------------------------------------------------------------- os estabelecimentos (M3c2)
def _envelhecer(img, rng, sujeira=0.06, desbote=0.12):
    """Desbota (puxa para o cinza) e suja de pontos escuros: tudo no ermo esta' velho."""
    cinza = img[..., :3].mean(axis=2, keepdims=True)
    img[..., :3] = img[..., :3] * (1 - desbote) + cinza * desbote
    pontos = rng.random((N, N))
    img[pontos < sujeira, :3] *= 0.72
    return img


def _escorrido(img, rng, quantos, forca=0.82):
    """Escorridos de chuva: linhas verticais mais escuras descendo do alto."""
    for _ in range(quantos):
        x = int(rng.integers(0, N))
        for y in range(int(rng.integers(3, 12))):
            img[y, x, :3] *= forca
    return img


def _painel(semente, cores, escorrido=0.82):
    """O painel de fachada (o ACM): a chapa pintada lisa, com a junta escura embaixo e na direita (as
    placas emendam de bloco em bloco), escorridos de chuva e a tinta desbotada."""
    rng = np.random.default_rng(semente)
    img = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), cores)
    img[N - 1, :] = img[N - 1, :] * 0.62
    img[:, N - 1] = img[:, N - 1] * 0.62
    img[0, :] = img[0, :] * 1.08
    img = _escorrido(img, rng, 3, escorrido)
    return _envelhecer(img, rng, 0.03, 0.08)


def painel_vermelho():
    return _painel(9301, ["#74302A", "#80362F", "#8C3D35", "#97453C"])


def painel_azul():
    return _painel(9302, ["#2F4664", "#354E6F", "#3C577A", "#446084"])


def painel_verde():
    return _painel(9303, ["#30573A", "#366242", "#3D6C49", "#457751"])


def painel_amarelo():
    return _painel(9304, ["#9A7A2E", "#A68534", "#B2903B", "#BD9B43"])


def painel_branco():
    return _painel(9305, ["#A9A69E", "#B4B1A9", "#BEBBB3", "#C8C5BD"], 0.93)


# Os desenhos dos letreiros (12x12, no meio do bloco): '.' e' o fundo; as outras letras, as cores de
# cada um. Sem palavra nenhuma: o estilo e' "sem pais" (pedido do dono, 04/10/2026).
# ⛑ 06/10/2026 — na 1a previa, o livro com linhas escuras parecia um "88" de calculadora e a sacola
# parecia um cadeado: o livro ficou com as linhas claras, e a loja ganhou a etiqueta de preco.
DESENHOS = {
    "cruz": [
        "....####....",
        "....####....",
        "....####....",
        "....####....",
        "############",
        "############",
        "############",
        "############",
        "....####....",
        "....####....",
        "....####....",
        "....####....",
    ],
    "bomba": [
        ".######.....",
        ".#oooo#.#...",
        ".#oooo#..#..",
        ".######..#..",
        ".######..#..",
        ".######..#..",
        ".######..#..",
        ".######.##..",
        ".######.#...",
        ".######.#...",
        ".######.....",
        "########....",
    ],
    "carrinho": [
        "#...........",
        ".#..........",
        ".##########.",
        "..#.#.#.#.#.",
        "..#########.",
        "...#.#.#.#..",
        "...########.",
        "....#.......",
        "....#######.",
        "............",
        "....##..##..",
        "....##..##..",
    ],
    "estrela": [
        ".....##.....",
        ".....##.....",
        "....####....",
        "....####....",
        "############",
        ".##########.",
        "..########..",
        "...######...",
        "...######...",
        "..###..###..",
        "..##....##..",
        ".##......##.",
    ],
    "livro": [
        "............",
        "............",
        "##........##",
        "#w##....##w#",
        "#wwww##wwww#",
        "#w--w##w--w#",
        "#wwww##wwww#",
        "#w--w##w--w#",
        "#wwww##wwww#",
        "#####ww#####",
        "....####....",
        "............",
    ],
    "chama": [
        ".....#......",
        ".....##.....",
        "....###.....",
        "....####....",
        "...#####..#.",
        "..######.##.",
        ".###oo######",
        ".##oooo#####",
        ".##ooooo####",
        ".##ooYoo###.",
        "..##oYYo##..",
        "...######...",
    ],
    "etiqueta": [
        ".......#####",
        "......######",
        ".....###oo##",
        "....####oo##",
        "...#########",
        "..#########.",
        ".#########..",
        "#########...",
        ".#######....",
        "..#####.....",
        "...###......",
        "....#.......",
    ],
}


def _letreiro(semente, fundo, desenho, cores):
    """O letreiro: a moldura de metal escuro com ferrugem, o fundo pintado e o desenho no meio, tudo
    desbotado, sujo e riscado."""
    rng = np.random.default_rng(semente)
    img = paleta(normalizar(0.7 * rng.random((N, N)) + 0.3 * ruido(rng, 4)), fundo)
    for y, linha in enumerate(DESENHOS[desenho]):
        for x, ch in enumerate(linha):
            if ch != ".":
                img[2 + y, 2 + x] = hexa(cores[ch]) + rng.uniform(-8, 8)
    moldura = paleta(normalizar(rng.random((N, N))), ["#34312E", "#3E3A36", "#48433E"])
    borda = np.zeros((N, N), dtype=bool)
    borda[0, :] = borda[N - 1, :] = borda[:, 0] = borda[:, N - 1] = True
    img[borda] = moldura[borda]
    ferrugem = borda & (rng.random((N, N)) < 0.25)
    img[ferrugem] = hexa("#6E452C")
    img = _escorrido(img, rng, 2, 0.86)
    for _ in range(2):
        x, y = int(rng.integers(2, 13)), int(rng.integers(2, 13))
        for k in range(int(rng.integers(2, 5))):
            if 0 < x + k < N - 1:
                img[y, x + k] = img[y, x + k] * 0.8 + hexa("#D8D4CC") * 0.2
    return _envelhecer(img, rng, 0.05, 0.12)


BRANCO_VELHO = ["#B8B4AA", "#C2BEB4", "#CBC7BD"]


def letreiro_hospital():
    return _letreiro(9311, BRANCO_VELHO, "cruz", {"#": "#A8302A"})


def letreiro_farmacia():
    return _letreiro(9312, BRANCO_VELHO, "cruz", {"#": "#3A8A4A"})


def letreiro_posto():
    return _letreiro(9313, ["#7E2B25", "#8A312A", "#953830"], "bomba", {"#": "#D8D2C6", "o": "#3A3A3A"})


def letreiro_mercado():
    return _letreiro(9314, ["#335E3B", "#3A6943", "#41734A"], "carrinho", {"#": "#D8D2C6"})


def letreiro_delegacia():
    return _letreiro(9315, ["#2A4168", "#304A74", "#36527E"], "estrela", {"#": "#C9A440"})


def letreiro_escola():
    return _letreiro(9316, ["#A8842C", "#B48E33", "#BF983A"], "livro", {"#": "#3A2E26", "w": "#D8D2C6", "-": "#8E8A82"})


def letreiro_bombeiros():
    return _letreiro(9317, ["#7E2B25", "#8A312A", "#953830"], "chama", {"#": "#D8782E", "o": "#E8C04A", "Y": "#F0E0A0"})


def letreiro_loja():
    return _letreiro(9318, ["#4E3460", "#583B6B", "#624276"], "etiqueta", {"#": "#D8D2C6", "o": "#4E3460"})


def letreiro_lado():
    """O lado e o alto da caixa do letreiro: chapa de metal escuro, a junta e a ferrugem."""
    rng = np.random.default_rng(9319)
    img = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), ["#3A3734", "#433F3B", "#4C4843"])
    img[:, 0] = img[:, N - 1] = hexa("#2C2A27")
    return _ferrugem(img, rng, 0.7)


def _toldo(semente, cor):
    """O toldo (RGBA): a lona listrada de cor e de branco sujo, as listras descendo a rampa, a barra de
    franjas na ponta de fora (o alto da textura) e rasgos onde a lona apodreceu."""
    rng = np.random.default_rng(semente)
    img = np.zeros((N, N, 4))
    clara = paleta(normalizar(rng.random((N, N))), ["#B5AE9C", "#BFB8A6", "#C9C2B0"])
    escura = paleta(normalizar(rng.random((N, N))), cor)
    listra = (np.arange(N) // 3) % 2 == 0
    img[..., :3] = np.where(listra[None, :, None], escura, clara)
    img[..., 3] = 255
    img = _envelhecer(img, rng, 0.04, 0.15)
    img[..., :3] *= (0.86 + 0.14 * np.linspace(1, 0, N))[:, None, None]
    for x in range(N):
        if x % 4 in (2, 3):
            img[0, x, 3] = 0
    rasgo = normalizar(0.7 * ruido(rng, 4) + 0.3 * rng.random((N, N))) > 0.83
    rasgo[0:2, :] = False
    img[rasgo, 3] = 0
    return img


def toldo_vermelho():
    return _toldo(9321, ["#7A2C26", "#86322B", "#913931"])


def toldo_verde():
    return _toldo(9322, ["#2E5A38", "#346440", "#3A6E47"])


def toldo_azul():
    return _toldo(9323, ["#2C4466", "#324C71", "#38547C"])


def _chapa_pintada(rng, cores):
    return paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), cores)


def bomba_lado():
    """O lado da bomba: a chapa branca suja com a faixa vermelha da bandeira no meio e a ferrugem."""
    rng = np.random.default_rng(9331)
    img = _chapa_pintada(rng, ["#A9A59B", "#B3AFA5", "#BDB9AF"])
    img[5:9, :] = _chapa_pintada(rng, ["#7E2B25", "#8A312A", "#953830"])[5:9, :]
    img[:, 0] = img[:, N - 1] = hexa("#5E5A54")
    img = _ferrugem(img, rng, 0.74)
    return _escorrido(img, rng, 3)


def bomba_frente():
    """A frente de baixo da bomba: a chapa com a faixa e o bico preso no encaixe (o buraco escuro)."""
    img = bomba_lado()
    rng = np.random.default_rng(9332)
    img[9:14, 5:11] = hexa("#2A2826")
    img[10:13, 7:9] = hexa("#141312")
    img[9, 6:10] = hexa("#3A3836")
    img[2:4, 3:13] = hexa("#4A4743")
    return _envelhecer(img, rng, 0.04, 0.05)


def bomba_tela():
    """O mostrador: a tela apagada, rachada, com os números desbotados, e os botões embaixo."""
    rng = np.random.default_rng(9333)
    img = _chapa_pintada(rng, ["#A9A59B", "#B3AFA5", "#BDB9AF"])
    img[2:10, 2:14] = hexa("#1E2421")
    for x in range(3, 13):
        if x % 3 != 2:
            img[4, x] = hexa("#3E4A42")
            img[7, x] = hexa("#3E4A42")
    for k in range(5):
        img[3 + k, 5 + k] = hexa("#6E7C74")
    for x in (4, 7, 10):
        img[12, x] = hexa("#3A3836")
        img[12, x + 1] = hexa("#3A3836")
    img[:, 0] = img[:, N - 1] = hexa("#5E5A54")
    return _ferrugem(img, rng, 0.78)


def bomba_marca():
    """A placa da bandeira no alto da bomba: a cor dela e uma faixa branca."""
    rng = np.random.default_rng(9334)
    img = _chapa_pintada(rng, ["#7E2B25", "#8A312A", "#953830"])
    img[6:9, :] = _chapa_pintada(rng, ["#B8B4AA", "#C2BEB4", "#CBC7BD"])[6:9, :]
    return _envelhecer(_escorrido(img, rng, 2), rng)


def bomba_topo():
    """O alto e o fundo da bomba: chapa cinza encardida."""
    rng = np.random.default_rng(9335)
    img = _chapa_pintada(rng, ["#6E6B66", "#787570", "#827F7A"])
    return _ferrugem(img, rng, 0.7)


def porta_de_aco():
    """A porta de aço de enrolar: as lâminas horizontais (claro em cima, escuro na dobra), amassados e
    a ferrugem escorrendo."""
    rng = np.random.default_rng(9341)
    img = np.zeros((N, N, 3))
    for y in range(N):
        tom = ["#8A8D90", "#7A7D80", "#62656A", "#6E7175"][y % 4]
        img[y, :] = hexa(tom)
    img += (rng.random((N, N, 1)) - 0.5) * 10
    img = _ferrugem(img, rng, 0.66, ("#6A4A32", "#7E5638", "#8E623E"))
    amassado = normalizar(ruido(rng, 4)) > 0.85
    img[amassado] *= 0.8
    return img


def porta_de_aco_borda():
    rng = np.random.default_rng(9342)
    return _chapa_pintada(rng, ["#5E6164", "#686B6E", "#727578"])


def alambrado():
    """O alambrado (RGBA): a tela de arame em losangos, cinza e enferrujada, e o vão transparente."""
    rng = np.random.default_rng(9343)
    img = np.zeros((N, N, 4))
    tons = paleta(normalizar(rng.random((N, N))), ["#6E6A64", "#7E7A74", "#8E8A84"])
    yy, xx = np.mgrid[0:N, 0:N]
    arame = ((xx + yy) % 4 == 0) | ((xx - yy) % 4 == 0)
    img[arame, :3] = tons[arame]
    img[arame, 3] = 255
    ferrugem = arame & (normalizar(ruido(rng, 4)) > 0.7)
    img[ferrugem, :3] = hexa("#7A5236")
    return img


def alambrado_borda():
    rng = np.random.default_rng(9344)
    img = np.zeros((N, N, 4))
    img[..., :3] = paleta(normalizar(rng.random((N, N))), ["#6E6A64", "#7E7A74"])
    img[..., 3] = 255
    return img


def vidro_fume():
    """O vidro fumê (RGBA): escuro, azulado, quase sem ver dentro; um reflexo claro na diagonal e a
    poeira juntando embaixo. Tambem e' o INTEIRO da vidraca fume (a frente 2G, 17/10/2026: o
    lab/gera_vidro.py parte dele): mudar aqui muda os 31 desenhos dela."""
    rng = np.random.default_rng(9345)
    img = np.zeros((N, N, 4))
    img[..., :3] = paleta(normalizar(ruido(rng, 4) + 0.2 * rng.random((N, N))), ["#26313A", "#2C3842", "#333F4A"])
    img[..., 3] = 175
    for k in range(7):
        if 0 <= 12 - k < N:
            img[2 + k, 12 - k, :3] = hexa("#7A8A96")
            img[2 + k, 12 - k, 3] = 200
    img[12:, :, :3] = img[12:, :, :3] * 0.7 + hexa("#6E665A") * 0.3
    img[12:, :, 3] = 200
    return img


def vidro_fume_borda():
    rng = np.random.default_rng(9346)
    img = np.zeros((N, N, 4))
    img[..., :3] = paleta(normalizar(rng.random((N, N))), ["#232C34", "#2A343D"])
    img[..., 3] = 210
    return img


def quadra():
    """O piso da quadra: o cimento pintado de verde-azulado, gasto (o cimento aparece) e rachado."""
    rng = np.random.default_rng(9351)
    img = paleta(normalizar(0.55 * rng.random((N, N)) + 0.45 * ruido(rng, 8)), ["#3B6259", "#416A61", "#477269", "#4D7A70"])
    gasto = normalizar(ruido(rng, 4)) > 0.78
    img[gasto] = img[gasto] * 0.4 + hexa("#8E8C86") * 0.6
    img = _rachaduras(img, rng, 1, "#2E4741")
    return _envelhecer(img, rng, 0.03, 0.1)


def quadra_com_faixa():
    """O piso da quadra com a faixa branca gasta, de cima a baixo (o bloco gira para seguir a linha)."""
    img = quadra()
    rng = np.random.default_rng(9352)
    tinta = paleta(normalizar(rng.random((N, N))), ["#B0ADA4", "#BAB7AE", "#C4C1B8"])
    faixa = np.zeros((N, N), dtype=bool)
    faixa[:, 6:10] = True
    falha = normalizar(0.6 * ruido(rng, 8) + 0.4 * rng.random((N, N))) < 0.2
    img[faixa & ~falha] = tinta[faixa & ~falha]
    return img


def bandeira():
    """A bandeira (RGBA): o pano desbotado até ninguém saber de onde era, com uma faixa escura gasta
    no meio, rasgado na ponta e furado."""
    rng = np.random.default_rng(9361)
    img = np.zeros((N, N, 4))
    img[..., :3] = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), ["#A49C88", "#AEA692", "#B8B09C"])
    img[6:10, :, :3] = paleta(normalizar(rng.random((N, N))), ["#6A4A3C", "#764F40", "#805646"])[6:10, :]
    img[..., 3] = 255
    for y in range(2, N):
        rasgo = int(rng.integers(0, 5))
        img[y, :rasgo, 3] = 0
    img[0:2, :, 3] = 0
    furos = normalizar(ruido(rng, 4) + 0.3 * rng.random((N, N))) > 0.86
    img[furos, 3] = 0
    return _envelhecer(img, rng, 0.04, 0.1)


def pneus_lado():
    """A pilha de tres pneus vista de lado: a BANDA de rodagem de cada um com os sulcos na diagonal (cada pneu
    com a fase e o sentido dele; a beira de cima do sulco pega a luz), a borracha cinza de po' e sol (nao preta), o
    OMBRO redondo escurecendo em cima e embaixo (o vao escuro entre dois pneus) e o po' por cima. Nenhuma
    pseudo-letra (o ruido e' fraco, sem ponto claro solto).
    ⛑ 17/10/2026 (a atualizacao de variacao, frente 1C; a arte comum do pneu, plano da variacao 9.7): a de antes
    era quase preta (a luminancia media da face visivel 33) e lia como um bloco preto; agora a banda ~(97,93,86),
    a media da face visivel >= 70 (conferida no lab, sem o jogo; a palavra final e' a foto)."""
    rng = np.random.default_rng(9371)
    banda = paleta(normalizar(0.5 * rng.random((N, N)) + 0.5 * ruido(rng, 4)), ["#5A5650", "#5F5B54", "#635F58"])
    img = np.zeros((N, N, 3))
    sulco = hexa("#3E3B37")
    luz = hexa("#6E6A62")
    ombro_cima = hexa("#4C4944")
    ombro_baixo = hexa("#302E2B")
    for k, y0 in enumerate((1, 6, 11)):          # os tres pneus: as linhas y0 .. y0 + 4 (a linha 0 fica fora do modelo)
        fase = int(rng.integers(0, 3))
        sentido = 1 if k % 2 == 0 else -1
        for dy in range(5):
            y = y0 + dy
            for x in range(N):
                if dy == 0:
                    img[y, x] = ombro_cima
                elif dy == 4:
                    img[y, x] = ombro_baixo
                elif (x + sentido * dy + fase) % 3 == 0:      # os sulcos na diagonal, de 1 px, a cada 3
                    img[y, x] = sulco
                elif (x + sentido * dy + fase) % 3 == 1:      # a beira do sulco que pega a luz
                    img[y, x] = banda[y, x] * 0.5 + luz * 0.5
                else:
                    img[y, x] = banda[y, x]
    img[0, :] = ombro_cima                       # fora do modelo (o uv vai de 1 a 16), so' para a textura emendar
    # o po' em cima: o ombro de cima do pneu de cima e a banda dele, em manchas suaves
    po = hexa("#8E887C")
    nuvem = ruido(rng, 4)
    for y in range(N):
        for x in range(N):
            peso = 0.55 if y <= 2 else 0.25 if y in (6, 11) else 0.0
            if peso and nuvem[y, x] > 0.4:
                img[y, x] = img[y, x] * (1 - peso) + po * peso
    return img


def pneus_topo():
    """O pneu de cima visto do alto: o FLANCO cinza de po' e sol (~(94,90,83), nao preto) com o po' em manchas
    suaves, o ANEL DO TALAO na beira de dentro (a borracha lisa, mais escura) e o buraco do meio, escuro (o vao dos
    pneus de baixo); a borda de fora, o ombro da banda. Nenhuma pseudo-letra no flanco.
    ⛑ 17/10/2026 (a frente 1C; a arte comum do pneu, plano da variacao 9.7): o de antes era o anel preto.
    ⛑ 17/10/2026 (o conserto da autoauditoria 2A; a meta da 9.7, a face >= 70 de luminancia): o flanco, o ombro e o talao mais claros
    (a face media 59; agora ~76); o buraco fica escuro."""
    rng = np.random.default_rng(9372)
    yy, xx = np.mgrid[0:N, 0:N]
    d = np.sqrt((xx - 7.5) ** 2 + (yy - 7.5) ** 2)
    img = paleta(normalizar(0.4 * rng.random((N, N)) + 0.6 * ruido(rng, 4)), ["#5C5852", "#615D56", "#66625B"])
    po = (normalizar(ruido(rng, 4)) > 0.5) & (d >= 3.4) & (d < 5.6)
    img[po] = img[po] * 0.65 + hexa("#8E887C") * 0.35
    img[d >= 5.6] = hexa("#57534C")                       # a borda de fora: o ombro da banda, descendo
    img[(d >= 6.6)] = hexa("#4A4741")
    img[(d >= 2.6) & (d < 3.4)] = hexa("#4C4842")         # o anel do talao
    img[d < 2.6] = hexa("#1C1B19")                        # o buraco
    img[(d >= 1.8) & (d < 2.6)] = hexa("#2E2C29")         # a borda do buraco (a parede de dentro do pneu de baixo)
    return img


def tambor_lado():
    """O tambor de óleo: a tinta azul desbotada, os dois frisos, a ferrugem comendo de baixo."""
    rng = np.random.default_rng(9381)
    img = _chapa_pintada(rng, ["#2C4A6A", "#325274", "#385A7E"])
    for y in (4, 11):
        img[y, :] = img[y, :] * 0.7
        img[y - 1, :] = img[y - 1, :] * 1.15
    img[0, :] = img[N - 1, :] = hexa("#3A3836")
    ferrugem = (normalizar(ruido(rng, 4)) + np.linspace(0, 0.5, N)[:, None]) > 1.05
    img[ferrugem] = paleta(normalizar(rng.random((N, N))), ["#5E3A24", "#74462A", "#8A5530"])[ferrugem]
    return _escorrido(img, rng, 2)


def tambor_topo():
    """A tampa do tambor: a chapa com o aro, o bocal e a ferrugem."""
    rng = np.random.default_rng(9382)
    yy, xx = np.mgrid[0:N, 0:N]
    d = np.sqrt((xx - 7.5) ** 2 + (yy - 7.5) ** 2)
    img = _chapa_pintada(rng, ["#33506E", "#395878", "#3F6082"])
    img[(d > 5.6) & (d < 6.6)] = hexa("#24384E")
    img[(xx - 10.5) ** 2 + (yy - 5.5) ** 2 < 2.2] = hexa("#5A5A58")
    return _ferrugem(img, rng, 0.72)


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


# =====================================================================================================
# ----------------------------------------------- o mobiliario das ruas (o ajuste do M4a, 06/10/2026)
# Os JSON (blockstates, modelos, loot) destes blocos saem de lab/gera_mobiliario.py.
# A faixa de pedestre: a tinta branca gasta pintada POR CIMA do asfalto de cada bioma (o bloco da
# faixa tem o piso como propriedade). A listra corre de cima a baixo (no topo do bloco, de norte a
# sul), 8 pixels de tinta e 8 de asfalto: blocos lado a lado fazem a zebra. 3 desgastes por piso; o
# blockstate sorteia um deles (e o giro de 180) pela posicao: nenhum bloco igual ao vizinho.
TINTA_FAIXA = ["#A6A398", "#B1AEA3", "#BCB9AE"]
FAIXA_GASTO = (0.10, 0.28, 0.50)          # a parte da tinta que ja' caiu, em cada desgaste
PISOS_DA_FAIXA = {                         # piso -> (o asfalto, a cor que suja a tinta, quanto)
    "asfalto": (asfalto, "#3F4043", 0.08),
    "rachado": (asfalto_rachado, "#434447", 0.10),
    "arenoso": (asfalto_arenoso, "#857761", 0.28),
    "empoeirado": (asfalto_empoeirado, "#8E8D88", 0.20),
}


def faixa_de_pedestre(piso, desgaste):
    """A listra da zebra (x 4 a 11), com a borda torta, falhas pelo ruido, a sujeira e uma rachadura
    por cima. No deserto, onde a areia cobre o asfalto, ela cobre a tinta tambem."""
    gerar, suja, quanto = PISOS_DA_FAIXA[piso]
    img = gerar()
    areia = img.mean(axis=2) > 100 if piso == "arenoso" else np.zeros((N, N), dtype=bool)
    rng = np.random.default_rng(9401 + 10 * desgaste + list(PISOS_DA_FAIXA).index(piso))
    tinta = paleta(normalizar(rng.random((N, N))), TINTA_FAIXA) * (1 - quanto) + hexa(suja) * quanto
    listra = np.zeros((N, N), dtype=bool)
    listra[:, 4:12] = True
    lado = rng.random((N, 2))
    listra[lado[:, 0] < 0.18, 3] = True
    listra[lado[:, 0] > 0.86, 4] = False
    listra[lado[:, 1] < 0.18, 12] = True
    listra[lado[:, 1] > 0.86, 11] = False
    gasto = normalizar(0.55 * ruido(rng, 4) + 0.25 * ruido(rng, 8) + 0.20 * rng.random((N, N))) < FAIXA_GASTO[desgaste]
    pinta = listra & ~gasto & ~areia
    img[pinta] = tinta[pinta]
    img[pinta & (rng.random((N, N)) < 0.07)] *= 0.78
    return _rachaduras(img, rng, 1 if desgaste < 2 else 2, "#28282A")


# O semaforo apagado: a caixa preta encardida e as tres lentes apagadas (vermelha, amarela, verde), de
# 4x4, na coluna u 6..9 (o modelo usa u 5..11 na frente). As lentes ficam nas linhas v 1-4, 6-9 e 11-14.
CAIXA_DO_SEMAFORO = ["#232527", "#2A2C2E", "#313335", "#383A3C"]
LENTES = {
    "vermelha": (1, ["#3E1814", "#4E1E1A", "#5E2620", "#6E2E26"]),
    "amarela": (6, ["#4A3A12", "#5A4818", "#6A5620", "#7A6428"]),
    "verde": (11, ["#122E22", "#183A2C", "#204636", "#285240"]),
}
LENTE_REDONDA = [".##.", "####", "####", ".##."]


def semaforo_caixa():
    """O lado, o alto, o fundo, as palas e o gancho: chapa preta encardida, poeira no alto, pouca ferrugem."""
    rng = np.random.default_rng(9411)
    img = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), CAIXA_DO_SEMAFORO)
    img = _ferrugem(img, rng, 0.8, ("#4E3324", "#5E3C28", "#6E462E"))
    img[0:2, :] = img[0:2, :] * 0.8 + hexa("#7A7268") * 0.2
    return img


def _lente(img, rng, y0, cores, estado):
    for dy, linha in enumerate(LENTE_REDONDA):
        for dx, ch in enumerate(linha):
            if ch != "#":
                continue
            x, y = 6 + dx, y0 + dy
            if estado == "vazia":
                img[y, x] = hexa("#121212") if (dx, dy) not in ((0, 1), (3, 2)) else hexa("#4A3426")
            elif estado == "quebrada" and rng.random() < 0.7:
                img[y, x] = hexa("#0E0E0E")
            else:
                img[y, x] = hexa(cores[max(0, min(3, 3 - (dx + dy) // 2))]) + rng.uniform(-5, 5)
    if estado == "inteira":
        img[y0, 7] = img[y0, 7] * 0.5 + hexa("#B8B0A8") * 0.5      # o reflexo
    img[max(0, y0 - 1), 6:10] *= 0.7                               # a sombra da pala


def semaforo_frente(variante):
    """'a' inteira; 'b' com a amarela quebrada; 'c' com a vermelha quebrada."""
    rng = np.random.default_rng({"a": 9412, "b": 9413, "c": 9414}[variante])
    img = semaforo_caixa() * 0.92
    quebrada = {"a": None, "b": "amarela", "c": "vermelha"}[variante]
    for nome, (y0, cores) in LENTES.items():
        _lente(img, rng, y0, cores, "quebrada" if nome == quebrada else "inteira")
    return _envelhecer(img, rng, 0.04, 0.05)


def semaforo_carcaca():
    """So' a estrutura: as lentes arrancadas (os buracos escuros) e mais ferrugem."""
    rng = np.random.default_rng(9415)
    img = semaforo_caixa() * 0.92
    for y0, _ in LENTES.values():
        _lente(img, rng, y0, None, "vazia")
    return _ferrugem(img, rng, 0.78, ("#5E3A24", "#74462A", "#8A5530"))


def semaforo_anteparo():
    """O anteparo (a placa preta atras das lentes, u 3..12) com o friso amarelo desbotado na borda."""
    rng = np.random.default_rng(9416)
    img = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), ["#18191A", "#1E1F20", "#242526"])
    amarelo = paleta(normalizar(rng.random((N, N))), ["#7A6A34", "#8A7A3A", "#968640"])
    borda = np.zeros((N, N), dtype=bool)
    borda[:, 3] = borda[:, 12] = True
    borda[0, 3:13] = borda[N - 1, 3:13] = True
    img[borda] = amarelo[borda]
    return _envelhecer(_escorrido(img, rng, 2, 0.8), rng, 0.05, 0.1)


# As placas (RGBA: o contorno e' o alfa; o bloco fica na camada cutout). Cada uma tem a frente limpa (o
# icone do item), o verso (a chapa galvanizada, com o alfa ESPELHADO: a face sul ve a textura ao contrario
# da norte), a furada (os furos de bala, com o verso dela) e a ferrugem: 3 graus x 2 desenhos de mancha,
# lisa e furada (_enferrujar).
FONTE_3X5 = {
    "P": ["###", "#.#", "###", "#..", "#.."],
    "A": [".#.", "#.#", "###", "#.#", "#.#"],
    "R": ["##.", "#.#", "##.", "#.#", "#.#"],
    "E": ["###", "#..", "##.", "#..", "###"],
    "S": ["###", "#..", "###", "..#", "###"],
    "T": ["###", ".#.", ".#.", ".#.", ".#."],
    "O": ["###", "#.#", "#.#", "#.#", "###"],
}
PEDESTRE = ["..##..", "..##..", ".####.", "#.##.#", "..##..", ".#..#.", ".#..#.", "#....#"]
EXCLAMACAO = ["##", "##", "##", "##", "##", "..", "##"]
ONIBUS = [".######.", "#......#", "#.####.#", "#.####.#", "#.####.#", "#......#", "#.#..#.#", "########", ".##..##."]


def _forma_da_placa(nome, grossura=1):
    """A mascara da placa e o anel de 'grossura' pixels por dentro do contorno."""
    yy, xx = np.mgrid[0:N, 0:N]
    cx, cy = xx + 0.5, yy + 0.5

    def dentro(enc):
        if nome == "octogono":
            dx, dy = np.minimum(cx - enc, N - enc - cx), np.minimum(cy - enc, N - enc - cy)
            return (dx >= 0) & (dy >= 0) & (dx + dy >= 4.7 - enc * 0.4)
        if nome == "losango":
            return np.abs(cx - 8) + np.abs(cy - 8) <= 8.0 - enc * 1.42
        if nome == "triangulo":
            return (cy >= 1 + enc * 2) & (cy <= 15 - enc) & (np.abs(cx - 8) <= (cy - 1) * 0.55 - enc * 1.1)
        if nome == "triangulo_invertido":
            # o de dê a preferência (07/10/2026): a ponta para baixo
            return (cy <= 15 - enc * 2) & (cy >= 1 + enc) & (np.abs(cx - 8) <= (15 - cy) * 0.55 - enc * 1.1)
        return (cx >= 2 + enc) & (cx <= 14 - enc) & (cy >= enc) & (cy <= N - enc)   # retangulo

    fora = dentro(0)
    return fora, fora & ~dentro(grossura)


def _chapa_da_placa(semente, forma, fundo, anel, grossura=1):
    rng = np.random.default_rng(semente)
    fora, borda = _forma_da_placa(forma, grossura)
    img = np.zeros((N, N, 4))
    img[..., :3] = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), fundo)
    img[..., 3] = np.where(fora, 255, 0)
    img[borda, :3] = paleta(normalizar(rng.random((N, N))), anel)[borda]
    return img, borda, rng


def _pintar(img, desenho, x0, y0, cor, rng, mascara=None):
    """Pinta o desenho; marca na 'mascara' (se houver) os pixels pintados (a ferrugem poupa um pouco o desenho)."""
    for y, linha in enumerate(desenho):
        for x, ch in enumerate(linha):
            if ch == "#":
                img[y0 + y, x0 + x, :3] = hexa(cor) + rng.uniform(-6, 6)
                if mascara is not None:
                    mascara[y0 + y, x0 + x] = True


def placa_pare(texto=None):
    """O octogono vermelho de borda branca. Sem texto: so' o octogono, a regra "sem palavras, sem pais"
    dos letreiros. Com texto: a palavra na fonte 3x5 (4 letras, 15 pixels de largura), que so' cabe com o
    anel branco aberto nas linhas do texto (previa 06/10/2026). As duas usam a mesma chapa (semente
    9421): a placa_pare e a placa_pare_escrita so' diferem na palavra. A escrita leva STOP, em ingles: a
    excecao que o dono aprovou em 07/10/2026 ("Voce pode escrever a palavra 'stop'; isso e' valido"), e e'
    a que vai para o mundo (Sinalizacao.PARE_COM_PALAVRA, no mod Ruinas). Devolve a imagem e o desenho."""
    img, borda, rng = _chapa_da_placa(9421, "octogono", ["#80261F", "#8C2C24", "#98322A"], ["#B8B4AA", "#C2BEB4"])
    desenho = np.zeros((N, N), bool)
    if texto:
        img[borda[:, :] & (np.arange(N)[:, None] >= 6) & (np.arange(N)[:, None] <= 10), :3] = hexa("#8C2C24")
        x = 1
        for letra in texto:
            _pintar(img, FONTE_3X5[letra], x, 6, "#CCC8BE", rng, desenho)
            x += 4
    return _envelhecer(img, rng, 0.04, 0.12), desenho


def placa_pedestre():
    """O losango amarelo de borda preta com a pessoa de frente (a de lado nao se le em 16 pixels)."""
    img, borda, rng = _chapa_da_placa(9422, "losango", ["#A8862C", "#B49034", "#BE9A3C"], ["#232120", "#2A2826"])
    desenho = np.zeros((N, N), bool)
    _pintar(img, PEDESTRE, 5, 4, "#1E1C1A", rng, desenho)
    return _envelhecer(img, rng, 0.04, 0.15), desenho


def placa_atencao():
    """O triangulo branco de borda vermelha com o '!' (o aviso geral, de qualquer pais)."""
    img, borda, rng = _chapa_da_placa(9423, "triangulo", ["#B4B0A6", "#BEBAB0", "#C8C4BA"], ["#8C2C24", "#962F27"])
    desenho = np.zeros((N, N), bool)
    _pintar(img, EXCLAMACAO, 7, 6, "#1E1C1A", rng, desenho)
    return _envelhecer(img, rng, 0.04, 0.12), desenho


def placa_preferencia():
    """A placa de de' a preferencia das bocas da rotatoria (07/10/2026): o triangulo de ponta para baixo, branco, com a borda
    vermelha grossa (2 pixels), sem palavra nem simbolo (a forma e' o aviso, em qualquer pais). Semente 9471 (a furada, 9472;
    o verso, 9473; a ferrugem, 9474)."""
    img, borda, rng = _chapa_da_placa(9471, "triangulo_invertido", ["#B4B0A6", "#BEBAB0", "#C8C4BA"], ["#8C2C24", "#962F27", "#80261F"],
                                      grossura=2)
    desenho = np.zeros((N, N), bool)
    return _envelhecer(img, rng, 0.04, 0.12), desenho


def placa_onibus():
    """O retangulo azul (12 de largura) de borda branca com o onibus de frente."""
    img, borda, rng = _chapa_da_placa(9424, "retangulo", ["#24406A", "#2A4874", "#30507E"], ["#B0ACA2", "#B8B4AA"])
    desenho = np.zeros((N, N), bool)
    _pintar(img, ONIBUS, 4, 4, "#C8C4BA", rng, desenho)
    return _envelhecer(img, rng, 0.04, 0.15), desenho


# a cancela vista de lado: o poste (2 de largura) com a base, e a lanca listrada (a borda preta em cima e embaixo,
# as listras no meio) saindo para a direita. ⛑ 07/10/2026 — com a lanca de 3 linhas cheias e o poste no meio, a previa
# ampliada lia "uma cruz"; colada na borda preta do losango, virava uma faixa. Com o poste mais para dentro, a lanca
# curta (um pixel amarelo antes da borda) e o vao amarelo dentro dela, le "|=" (a cancela)
PASSAGEM = ["##.....", "##.....", "#######", "##.##.#", "#######", "##.....", "##.....", "####..."]


def placa_passagem():
    """A placa de aviso da passagem de nivel (o M4A1a): o losango amarelo de borda preta com a silhueta da cancela
    (o poste e a lanca listrada), sem palavra nenhuma. Semente 9601 (a furada, 9602; o verso, 9603; a ferrugem, 9615)."""
    img, borda, rng = _chapa_da_placa(9601, "losango", ["#A8862C", "#B49034", "#BE9A3C"], ["#232120", "#2A2826"])
    desenho = np.zeros((N, N), bool)
    _pintar(img, PASSAGEM, 5, 4, "#1E1C1A", rng, desenho)
    return _envelhecer(img, rng, 0.04, 0.15), desenho


def _furada(frente, desenho, semente, furos=5):
    """Os furos de bala: o pixel do furo fica transparente; em volta, o metal cru e um pouco de ferrugem
    (a tinta saltou). Os furos nao caem em cima do desenho (a palavra, o simbolo). ⛑ 07/10/2026: antes a
    furada trazia tambem uma mancha de ferrugem; a ferrugem passou a ser a parte (_enferrujar, em graus),
    e a furada ficou so' com os furos; e um furo na letra fazia STOP ler "UTS". O furo e o anel 3x3 em
    volta ficam inteiros na chapa, e um furo nao encosta no anel do outro (⛑ 07/10/2026: sorteado em
    qualquer pixel da chapa, o furo caia no contorno e virava um dente na silhueta, 3 dos 4 da de
    onibus; e 3 furos colados liam como um rasgo). Placa pequena fica com menos de 'furos'."""
    rng = np.random.default_rng(semente)
    img = frente.copy()

    def vizinhos(m):  # a mascara deslocada para os 9 pixels do anel 3x3 (fora da imagem conta como vazio)
        p = np.pad(m, 1)
        return [p[1 + dy:N + 1 + dy, 1 + dx:N + 1 + dx] for dy in (-1, 0, 1) for dx in (-1, 0, 1)]

    dentro = np.all(vizinhos(img[..., 3] > 0), axis=0)
    livre = dentro & ~np.any(vizinhos(desenho), axis=0)
    if not livre.any():  # a chapa toda desenhada: o anel pode encostar no desenho, o furo nao
        livre = dentro & ~desenho
    for _ in range(furos):
        ys, xs = np.nonzero(livre)
        if len(ys) == 0:
            break
        i = int(rng.integers(0, len(ys)))
        y, x = int(ys[i]), int(xs[i])
        for dy in (-1, 0, 1):
            for dx in (-1, 0, 1):
                if img[y + dy, x + dx, 3] > 0:
                    img[y + dy, x + dx, :3] = hexa("#8E9092") if (dx + dy) % 2 else hexa("#6E4A30")
        img[y, x, 3] = 0
        livre[max(0, y - 2):y + 3, max(0, x - 2):x + 3] = False
    return _envelhecer(img, rng, 0.05, 0.2)


def _verso(frente, semente):
    """O verso: chapa galvanizada com ferrugem, o mesmo contorno espelhado (com os mesmos furos)."""
    rng = np.random.default_rng(semente)
    img = np.zeros((N, N, 4))
    img[..., :3] = _ferrugem(paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)),
                                    ["#6E7074", "#787A7E", "#828488"]), rng, 0.7)
    img[..., 3] = np.fliplr(frente[..., 3])
    return img


def haste_de_placa():
    """O cano galvanizado da placa (2 pixels no modelo): cinza mais claro que o poste, faixas de cima a baixo."""
    rng = np.random.default_rng(9431)
    colunas = ruido(rng, 8)[0:1, :].repeat(N, axis=0)
    img = paleta(normalizar(0.6 * colunas + 0.4 * rng.random((N, N))), ["#7A7D80", "#85888B", "#909396", "#9B9EA1"])
    return _ferrugem(img, rng, 0.74, ("#6B412A", "#7C4D2E", "#8E5A34"))


# A ferrugem das placas (o dono, 07/10/2026: "aplique a mesma logica do efeito de ferrugem em todas as
# placas, da mesma forma que temos nos veiculos"): a dos carros (lab/gera_carros.py, propensao) numa chapa
# de 16x16. Toda placa tem alguma (o grau sai da conta, no mod: 1 em 35%, 2 em 40%, 3 em 25%); os graus
# sao cumulativos (o 2 contem o 1), comecam pelo contorno e por baixo e, do 2 para cima, escorrem. Dois
# desenhos de mancha por grau (o blockstate sorteia pela posicao): duas placas do mesmo grau nao ficam
# iguais (nada-com-cara-de-padrao). O desenho (a palavra, o simbolo) enferruja menos: STOP se le no 3.
FERRUGEM_CLARA = np.array([156, 84, 36], float)
FERRUGEM_ESCURA = np.array([78, 40, 22], float)
COBERTURA_DA_FERRUGEM = (0.10, 0.24, 0.42)   # a fracao da chapa com ferrugem em cada grau (proposta do agente)
ESCORRIDOS_DA_FERRUGEM = (0, 2, 4)           # quantos escorridos em cada grau
VARIANTES_DA_FERRUGEM = "ab"


def _encolher(m):
    """A mascara sem o anel de fora (vizinhanca de 4; fora da imagem conta como vazio)."""
    p = np.pad(m, 1)
    return p[1:-1, 1:-1] & p[:-2, 1:-1] & p[2:, 1:-1] & p[1:-1, :-2] & p[1:-1, 2:]


def _enferrujar(base, forma, desenho, grau, semente):
    """A placa 'base' (a lisa ou a furada) com a ferrugem do 'grau' (1 a 3), no desenho de mancha da
    'semente'. A mancha so' depende da forma e da semente: a lisa e a furada do mesmo grau e desenho tem a
    mesma ferrugem, e o grau de cima contem a do de baixo."""
    rng = np.random.default_rng(semente)
    yy, xx = np.mgrid[0:N, 0:N]
    # onde enferruja primeiro: manchas largas e finas, o contorno (2 aneis) e a parte de baixo
    p = 0.50 * normalizar(ruido(rng, 4)) + 0.22 * normalizar(ruido(rng, 8)) + 0.28 * rng.random((N, N))
    anel1 = forma & ~_encolher(forma)
    anel2 = _encolher(forma) & ~_encolher(_encolher(forma))
    p = p + 0.24 * anel1 + 0.09 * anel2 + 0.32 * ((yy + 0.5) / N) ** 2
    tremor = rng.random((N, N, 1)) * 24 - 12
    # os escorridos: de um ponto enferrujado da metade de cima, para baixo (os primeiros valem no grau 2)
    candidatos = np.argwhere(forma & (yy < N * 0.6) & (p > np.quantile(p[forma], 0.6)))
    escorridos = []
    for _ in range(ESCORRIDOS_DA_FERRUGEM[-1]):
        y0, x0 = candidatos[int(rng.integers(len(candidatos)))]
        escorridos.append((int(x0), int(y0), int(rng.integers(3, 7))))
    limite = np.quantile(p[forma], 1 - COBERTURA_DA_FERRUGEM[grau - 1])
    fundo = np.clip((p - limite) / 0.12, 0, 1)[..., None]
    cor = FERRUGEM_CLARA * (1 - fundo) + FERRUGEM_ESCURA * fundo + tremor
    mistura = (0.75 + 0.25 * fundo[..., 0]) * (p > limite)
    # em volta da mancha, a tinta descascando: mais clara, puxando para o metal (o contraste em qualquer cor)
    descascado = forma & ~desenho & (p <= limite) & (p > limite - 0.05)
    cor[descascado] = hexa("#9A9690") + tremor[descascado]
    mistura[descascado] = 0.45
    for x0, y0, comprimento in escorridos[: ESCORRIDOS_DA_FERRUGEM[grau - 1]]:
        comprimento += 2 * (grau - 2)
        for i, y in enumerate(range(y0, min(N, y0 + comprimento))):
            if (mistura[y, x0] < 0.7 or descascado[y, x0]) and not desenho[y, x0]:
                cor[y, x0] = (FERRUGEM_CLARA + FERRUGEM_ESCURA) / 2 + tremor[y, x0]
                mistura[y, x0] = 0.85 - 0.45 * i / max(1, comprimento - 1)
    # o desenho (a palavra, o simbolo) enferruja pouco, para ainda se ler no grau 3 (⛑ 07/10/2026: com
    # 0,4, o P de STOP, na borda, sumia na ferrugem do contorno e a placa lia "STOI")
    mistura = np.where(desenho, np.minimum(mistura, 0.25), mistura) * forma
    img = base.copy()
    img[..., :3] = img[..., :3] * (1 - mistura[..., None]) + cor * mistura[..., None]
    return img


PLACAS = {  # tipo -> (gerador da frente, semente da furada, semente do verso, semente da ferrugem)
    "pare": (placa_pare, 9425, 9435, 9451),
    "pare_escrita": (lambda: placa_pare("STOP"), 9429, 9439, 9451),
    "pedestre": (placa_pedestre, 9426, 9436, 9452),
    "atencao": (placa_atencao, 9427, 9437, 9453),
    "onibus": (placa_onibus, 9428, 9438, 9454),
    "passagem": (placa_passagem, 9602, 9603, 9615),
    "preferencia": (placa_preferencia, 9472, 9473, 9474),
}


def _texturas_das_placas():
    """Por tipo: a frente limpa (o icone do item), o verso, o verso da furada e a frente de cada ferrugem
    (placa_TIPO[_furada]_ferrugem_GRAU[a|b]): 3 graus x 2 desenhos, lisa e furada."""
    feitas = []
    for tipo, (gerar, s_furo, s_verso, s_ferrugem) in PLACAS.items():
        frente, desenho = gerar()
        forma = frente[..., 3] > 0
        furada = _furada(frente, desenho, s_furo)
        feitas += [(f"placa_{tipo}", frente), (f"placa_{tipo}_verso", _verso(frente, s_verso)),
                   (f"placa_{tipo}_furada_verso", _verso(furada, s_verso))]
        for fim, base in (("", frente), ("_furada", furada)):
            for grau in (1, 2, 3):
                for i, v in enumerate(VARIANTES_DA_FERRUGEM):
                    feitas.append((f"placa_{tipo}{fim}_ferrugem_{grau}{v}", _enferrujar(base, forma, desenho, grau, s_ferrugem + 10 * i)))
    return feitas


# O abrigo de onibus da metropole: a cobertura (chapa ondulada empoeirada), a testeira colorida, a
# cobertura furada (RGBA) e o banco de chapa furada.
def cobertura_do_ponto():
    rng = np.random.default_rng(9441)
    img = np.zeros((N, N, 3))
    for x in range(N):
        img[:, x] = hexa(["#4A5A5C", "#526466", "#3E4C4E", "#465658"][x % 4])
    img += (rng.random((N, N, 1)) - 0.5) * 8
    poeira = normalizar(ruido(rng, 4)) > 0.55
    img[poeira] = img[poeira] * 0.6 + hexa("#7E7466") * 0.4
    return _ferrugem(img, rng, 0.72, ("#5E3A24", "#74462A", "#8A5530"))


def cobertura_do_ponto_furada():
    rng = np.random.default_rng(9443)
    img = np.concatenate([cobertura_do_ponto(), np.full((N, N, 1), 255.0)], axis=2)
    buraco = normalizar(0.8 * ruido(rng, 4) + 0.2 * rng.random((N, N))) > 0.78
    img[buraco, 3] = 0
    return img


def cobertura_do_ponto_borda():
    rng = np.random.default_rng(9442)
    img = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), ["#2E5E66", "#346870", "#3A727A"])
    img[0, :] = img[N - 1, :] = hexa("#2A2C2E")
    return _envelhecer(_escorrido(img, rng, 3), rng, 0.05, 0.18)


def banco_do_ponto():
    rng = np.random.default_rng(9444)
    img = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), ["#5E6164", "#686B6E", "#727578"])
    for y in range(1, N, 3):
        for x in range(1, N, 3):
            img[y, x] = hexa("#2A2C2E")
    return _ferrugem(img, rng, 0.7, ("#5E3A24", "#74462A", "#8A5530"))


# O bicicletario das vilas (pedido do dono de 07/10/2026: "bicicletarios (estruturas de ferro) nas cidades
# menores"): o cano de ferro pintado de grafite, desbotado, e a FERRUGEM em 3 graus cumulativos, como a dos
# veiculos (o grau 2 tem a do 1, o 3 a do 2; do 2 em diante, escorrida), em 2 desenhos (a, b) que o blockstate
# sorteia pela posicao. O modelo projeta a UV da posicao: a linha de baixo da textura e' o pe' do arco, onde a
# agua para e a ferrugem e' mais forte.
FERRUGEM_DO_BICICLETARIO = (0.18, 0.42, 0.68)       # a parte do cano tomada, em cada grau (a moto: 18, 41 e 66%)
TINTA_DO_BICICLETARIO = ["#3A3D40", "#43464A", "#4C5054", "#565A5E"]


def bicicletario_ferrugem(grau, desenho):
    rng = np.random.default_rng(9450)
    img = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), TINTA_DO_BICICLETARIO)
    # a tinta velha: desbotada e com pontos de sujeira
    img = _envelhecer(img, rng, 0.03, 0.15)
    # o desenho da ferrugem: os mesmos sorteios para os tres graus (o grau maior so' baixa o limite: cumulativa)
    r = np.random.default_rng(9451 + "ab".index(desenho))
    mancha = normalizar(0.55 * ruido(r, 4) + 0.30 * ruido(r, 8) + 0.15 * r.random((N, N)))
    mancha = mancha + np.linspace(0.0, 0.18, N)[:, None]          # mais embaixo, nos pes
    tons = paleta(normalizar(r.random((N, N))), ["#5A3420", "#6E4028", "#844E2E", "#9A5C34"])
    escuro = paleta(normalizar(r.random((N, N))), ["#3E2416", "#4A2C1A"])
    escorridos = [(int(r.integers(0, N)), int(r.integers(0, 10)), int(r.integers(3, 7))) for _ in range(6)]
    limite = np.quantile(mancha, 1 - FERRUGEM_DO_BICICLETARIO[grau - 1])
    ferro = mancha > limite
    img[ferro] = tons[ferro]
    if grau >= 2:
        # escorrida: a ferrugem desce pelo cano a partir de uma mancha
        for x, y0, comprido in escorridos[:3 if grau == 2 else 6]:
            for y in range(y0, min(N, y0 + comprido)):
                img[y, x] = img[y, x] * 0.45 + tons[y, x] * 0.55
    if grau == 3:
        # a ferrugem funda (a crosta escura) no meio das manchas maiores
        fundo = mancha > np.quantile(mancha, 0.85)
        img[fundo] = escuro[fundo]
    return img


def geradores_do_mobiliario():
    """As entradas (mod, nome, gerador) para a lista GERADORES."""
    m = "devilsden_ruinas"
    lista = [(m, f"faixa_de_pedestre_{p}_{d + 1}", (lambda p=p, d=d: faixa_de_pedestre(p, d)))
             for p in PISOS_DA_FAIXA for d in range(3)]
    lista += [(m, "semaforo_caixa", semaforo_caixa), (m, "semaforo_frente_a", lambda: semaforo_frente("a")),
              (m, "semaforo_frente_b", lambda: semaforo_frente("b")), (m, "semaforo_frente_c", lambda: semaforo_frente("c")),
              (m, "semaforo_carcaca", semaforo_carcaca), (m, "semaforo_anteparo", semaforo_anteparo),
              (m, "haste_de_placa", haste_de_placa), (m, "cobertura_do_ponto", cobertura_do_ponto),
              (m, "cobertura_do_ponto_furada", cobertura_do_ponto_furada), (m, "cobertura_do_ponto_borda", cobertura_do_ponto_borda),
              (m, "banco_do_ponto", banco_do_ponto)]
    lista += [(m, f"bicicletario_ferrugem_{g}{d}", (lambda g=g, d=d: bicicletario_ferrugem(g, d))) for g in (1, 2, 3) for d in "ab"]
    lista += [(m, nome, (lambda img=img: img)) for nome, img in _texturas_das_placas()]
    return lista


# A passagem de nivel (o M4A1a): a lanca listrada da cancela (e a desbotada), a caixa do mecanismo, o sinal das duas
# luzes apagadas e a cruz da ferrovia (RGBA: o X recortado, desenho nosso, sem palavra). Sementes 9604 a 9614 (a placa
# de aviso, 9601 a 9603).
def _lanca(semente, vermelhos, brancos):
    """A lanca: listras ao longo de u, o vermelho no meio (colunas 4 a 11) e o branco nas pontas (0-3 e 12-15). Assim a
    listra branca de 8 continua de um gomo (um bloco) para o outro e o desenho nao muda com a face espelhada. A
    tinta lascada mostra o metal cru e a ferrugem."""
    rng = np.random.default_rng(semente)
    v = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), vermelhos)
    b = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), brancos)
    meio = (np.arange(N) >= 4) & (np.arange(N) <= 11)
    img = np.where(meio[None, :, None], v, b)
    s = rng.random((N, N))
    img[s < 0.05] = hexa("#6E452C")
    img[(s >= 0.05) & (s < 0.075)] = hexa("#8A8580")
    return _envelhecer(img, rng, 0.04, 0.1)


def lanca():
    """A lanca nova (ainda vermelha e branca, suja)."""
    return _lanca(9604, ["#9A2E26", "#A8352B"], ["#CFC8B8", "#BDB6A6"])


def lanca_desbotada():
    """A lanca desbotada: o vermelho virou rosado e o branco encardiu."""
    return _lanca(9605, ["#9C6A5E", "#A87A6C"], ["#B0A898", "#A39B8B"])


def caixa_da_cancela():
    """A caixa do mecanismo da cancela: a chapa ocre apagada, a ferrugem escorrendo e os parafusos dos cantos."""
    rng = np.random.default_rng(9606)
    img = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), ["#8E7A3A", "#988240", "#A08A45"])
    img = _ferrugem(_escorrido(img, rng, 3), rng, 0.68)
    img[0, :] = img[0, :] * 0.8
    img[N - 1, :] = img[N - 1, :] * 0.7
    for y, x in ((1, 1), (1, 14), (14, 1), (14, 14)):
        img[y, x] = hexa("#3E3832")
        img[y - 1 if y > 1 else y + 1, x] = hexa("#B0A070")
    return _envelhecer(img, rng, 0.05, 0.12)


def sinal_fundo():
    """O preto fosco do sinal (a travessa, as caixas das luzes, as viseiras e o fundo), com riscos e um pouco de ferrugem."""
    rng = np.random.default_rng(9607)
    img = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), ["#1E1E1F", "#242426", "#2A2A2C"])
    for _ in range(3):
        x, y = int(rng.integers(0, N)), int(rng.integers(0, N))
        for k in range(int(rng.integers(3, 7))):
            img[(y + k) % N, (x + k // 2) % N] = hexa("#4A4A4C")
    return _ferrugem(img, rng, 0.8, ("#3E2A1E", "#4A3222", "#5A3C26"))


def _lente_base(rng):
    """O fundo da face da caixa de luz (o preto) e a mascara do circulo da lente (raio 6,5)."""
    img = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), ["#1A1A1B", "#222224"])
    yy, xx = np.mgrid[0:N, 0:N]
    d = np.sqrt((xx + 0.5 - 8) ** 2 + (yy + 0.5 - 8) ** 2)
    return img, d, xx, yy


def sinal_lente():
    """A lente vermelha apagada (sem energia): o vermelho escuro, o reflexo no alto a esquerda e o aro."""
    rng = np.random.default_rng(9608)
    img, d, xx, yy = _lente_base(rng)
    lente = d <= 6.5
    img[lente] = paleta(normalizar(0.5 * rng.random((N, N)) + 0.5 * ruido(rng, 4)), ["#4A1512", "#521714", "#5A1A16"])[lente]
    img[(d > 5.6) & lente] = hexa("#3A100E")
    reflexo = (np.sqrt((xx + 0.5 - 5.5) ** 2 + (yy + 0.5 - 5.5) ** 2) <= 1.6) & lente
    img[reflexo] = hexa("#7A2620")
    img[(d > 6.5) & (d <= 7.3)] = hexa("#2E2E30")
    return _envelhecer(img, rng, 0.06, 0.08)


def sinal_lente_quebrada():
    """A lente partida: o buraco escuro, os cacos vermelhos presos no aro e as trincas claras."""
    rng = np.random.default_rng(9609)
    img, d, xx, yy = _lente_base(rng)
    lente = d <= 6.5
    img[lente] = hexa("#2A0E0C")
    angulo = np.arctan2(yy + 0.5 - 8, xx + 0.5 - 8)
    cacos = lente & (d > 3.5 + 2.2 * np.sin(3 * angulo + 1.3) ** 2)
    img[cacos] = paleta(normalizar(rng.random((N, N))), ["#4A1512", "#5A1A16", "#6A2018"])[cacos]
    for a in (0.4, 2.2, 4.1):
        for k in range(2, 7):
            x, y = int(8 + k * np.cos(a)), int(8 + k * np.sin(a))
            if 0 <= x < N and 0 <= y < N and lente[y, x]:
                img[y, x] = hexa("#9A7A70")
    img[(d > 6.5) & (d <= 7.3)] = hexa("#2E2E30")
    return _envelhecer(img, rng, 0.08, 0.08)


def _cruz(semente, borda_cores, miolo_cores, so_um_braco=False, manchas=0.06):
    """O X da cruz da ferrovia (RGBA): dois bracos de ~4 pixels na diagonal; a borda vermelha e o miolo branco sujo;
    fora do X, transparente. Um pixel e' braco se a distancia ate a diagonal for ate 2,2, e borda se passar de 1,2.
    'so_um_braco': a meia (sobra o braco "\\" e um toco do outro, junto do parafuso)."""
    rng = np.random.default_rng(semente)
    yy, xx = np.mgrid[0:N, 0:N]
    cx, cy = xx + 0.5, yy + 0.5
    d1 = np.abs(cx - cy) / np.sqrt(2)
    d2 = np.abs(cx + cy - N) / np.sqrt(2)
    if so_um_braco:
        # o toco do braco "/" que quebrou: so' perto do meio, com a ponta irregular
        perto = np.abs(cx - 8) + np.abs(cy - 8) <= 5.2 + rng.random((N, N)) * 1.2
        d2 = np.where(perto, d2, 99.0)
    d = np.minimum(d1, d2)
    braco = d <= 2.2
    img = np.zeros((N, N, 4))
    img[..., :3] = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), miolo_cores)
    borda = braco & (d > 1.2)
    img[borda, :3] = paleta(normalizar(rng.random((N, N))), borda_cores)[borda]
    img[..., 3] = np.where(braco, 255, 0)
    img[7:9, 7:9, :3] = hexa("#4E4C4A")
    img[7, 7, :3] = hexa("#7A7874")
    img = _envelhecer(img, rng, manchas, 0.12)
    img[..., 3] = np.where(braco, 255, 0)
    return img


def cruz_da_ferrovia():
    return _cruz(9610, ["#8A2E27", "#963229"], ["#D2CBBB", "#C8C1B1"])


def cruz_desbotada():
    return _cruz(9611, ["#9C6A5E", "#A87A6C"], ["#B8B0A0", "#ACA494"], manchas=0.12)


def cruz_meia():
    return _cruz(9612, ["#8A2E27", "#963229"], ["#D2CBBB", "#C8C1B1"], so_um_braco=True)


def _verso_da_cruz(frente, semente):
    """O verso da cruz: a chapa cinza com ferrugem, o mesmo recorte espelhado (a face sul ve a textura ao contrario)."""
    rng = np.random.default_rng(semente)
    img = np.zeros((N, N, 4))
    img[..., :3] = _ferrugem(paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), ["#6E7074", "#787A7E", "#828488"]), rng, 0.66)
    img[..., 3] = np.fliplr(frente[..., 3])
    return img


def geradores_da_cancela():
    """As entradas (mod, nome, gerador) da passagem de nivel para a lista GERADORES."""
    m = "devilsden_ruinas"
    return [(m, "lanca", lanca), (m, "lanca_desbotada", lanca_desbotada), (m, "caixa_da_cancela", caixa_da_cancela),
            (m, "sinal_fundo", sinal_fundo), (m, "sinal_lente", sinal_lente), (m, "sinal_lente_quebrada", sinal_lente_quebrada),
            (m, "cruz_da_ferrovia", cruz_da_ferrovia), (m, "cruz_desbotada", cruz_desbotada), (m, "cruz_meia", cruz_meia),
            (m, "cruz_verso", lambda: _verso_da_cruz(cruz_da_ferrovia(), 9613)),
            (m, "cruz_meia_verso", lambda: _verso_da_cruz(cruz_meia(), 9614))]


# --------------------------------------------------------------------------- o aeroporto (M4A1d)
# A pista e o patio de placas de concreto (com a junta de selante a cada 5 blocos, na borda norte ou oeste), as pinturas
# (o bloco inteiro pintado: so' a tinta, nenhuma letra; os numeros da cabeceira sao desenhados pela planta, bloco a bloco),
# a faixa fina do eixo da taxiway, o concreto queimado, a luz de pista e a biruta. Sementes 9901 a 9915 (as 9916 a 9920 eram
# da carreta de bagagem, da escada de embarque e da roda de 1 bloco, que sairam no ajuste do M4A1, 07/10/2026: sao veiculos do
# mod Carros, em escala real; as sementes ficam sem uso). Desde o M4A2e1 (08/10/2026), o chao queimado do acidente de aviao,
# semente 9921.
def _placa_base(rng):
    """A placa de concreto da pista: mais clara e mais lisa que o da ponte, o agregado fino, as manchas de chuva."""
    v = normalizar(0.45 * rng.random((N, N)) + 0.35 * ruido(rng, 8) + 0.20 * ruido(rng, 4))
    img = paleta(v, ["#8C8981", "#95928A", "#9E9B93", "#A7A49C"])
    img[ruido(rng, 4) < 0.22] *= 0.94
    poros = rng.random((N, N))
    img[poros < 0.05] = hexa("#75726B")
    return img


def placa_de_concreto():
    """A placa sem junta (o meio das placas de 5 x 5)."""
    return _placa_base(np.random.default_rng(9901))


def _junta(semente, em_x, em_z):
    """A placa com a junta de selante (o piche escuro, falhado aqui e ali): na borda norte (a linha ao longo de X, a linha 0 da
    textura, que no topo do bloco fica do lado -z) e/ou na borda oeste (ao longo de Z, a coluna 0)."""
    img = placa_de_concreto()
    rng = np.random.default_rng(semente)
    selante = paleta(normalizar(rng.random((N, N))), ["#36332F", "#403C37", "#4B4640"])
    falha = rng.random(N) < 0.15
    if em_x:
        img[0, ~falha] = selante[0, ~falha]
        img[0, falha] = hexa("#5E5444")
        img[1, :] *= 0.93
    if em_z:
        img[~falha, 0] = selante[~falha, 0]
        img[falha, 0] = hexa("#5E5444")
        img[:, 1] *= 0.93
    return img


def _pintura(semente, cores):
    """O bloco pintado: a tinta velha por cima da placa, com as lascas mostrando o concreto e a sujeira."""
    img = placa_de_concreto()
    rng = np.random.default_rng(semente)
    tinta = paleta(normalizar(0.5 * rng.random((N, N)) + 0.5 * ruido(rng, 4)), cores)
    lasca = normalizar(0.6 * ruido(rng, 8) + 0.4 * rng.random((N, N))) < 0.13
    img[~lasca] = tinta[~lasca]
    return _envelhecer(img, rng, 0.05, 0.1)


def pintura_branca():
    return _pintura(9905, ["#B9B5AA", "#C5C1B6", "#D0CCC1", "#D9D5CA"])


def pintura_amarela():
    return _pintura(9906, ["#A3873A", "#B39542", "#C1A24B", "#CAAD55"])


def faixa_amarela():
    """A placa com a faixa amarela fina do eixo da taxiway (2 texels, de cima a baixo: no topo do bloco, de norte a sul; o
    bloco gira para seguir a taxiway), desbotada e falhada."""
    img = placa_de_concreto()
    rng = np.random.default_rng(9907)
    tinta = paleta(normalizar(rng.random((N, N))), ["#A3873A", "#B39542", "#C1A24B"])
    largura = np.zeros((N, N), dtype=bool)
    largura[:, 7:9] = True
    falha = normalizar(0.6 * ruido(rng, 8) + 0.4 * rng.random((N, N))) < 0.2
    pinta = largura & ~falha
    img[pinta] = tinta[pinta]
    return img


def concreto_queimado():
    """O concreto que pegou fogo: preto de fuligem, com manchas do cinza de baixo e os escorridos."""
    rng = np.random.default_rng(9908)
    # ⛑ 07/10/2026 — com as manchas claras do ruido largo, a previa 3x3 mostrava o mesmo desenho repetido em cada bloco:
    # o cinza de baixo aparece so' em pontos soltos
    v = normalizar(0.4 * rng.random((N, N)) + 0.35 * ruido(rng, 8) + 0.25 * ruido(rng, 4))
    img = paleta(v, ["#262428", "#2E2B2C", "#373331", "#413C37"])
    claro = rng.random((N, N)) < 0.05
    img[claro] = paleta(normalizar(rng.random((N, N))), ["#5E5B55", "#69665F"])[claro]
    for _ in range(3):
        x = int(rng.integers(0, N))
        for y in range(int(rng.integers(4, 12))):
            img[y, x] *= 0.8
    return img


def chao_queimado():
    """A terra onde o aviao pegou fogo (M4A2e1, 08/10/2026; semente 9921, a primeira livre depois das do aeroporto): o marrom
    escuro torrado, quase preto, com os pontos de cinza clara, os tocos de carvao e, raros, os torroes avermelhados do barro
    cozido. Sem mancha grande (a previa 3x3 nao pode mostrar o mesmo desenho em cada bloco: a licao do concreto queimado)."""
    rng = np.random.default_rng(9921)
    v = normalizar(0.5 * rng.random((N, N)) + 0.3 * ruido(rng, 8) + 0.2 * ruido(rng, 4))
    img = paleta(v, ["#221E1B", "#2B2622", "#342E29", "#3E3630"])
    cinza = rng.random((N, N)) < 0.07
    img[cinza] = paleta(normalizar(rng.random((N, N))), ["#5F5B56", "#6E6A64", "#7B7771"])[cinza]
    carvao = rng.random((N, N)) < 0.06
    img[carvao] = hexa("#151312")
    barro = rng.random((N, N)) < 0.025
    img[barro] = paleta(normalizar(rng.random((N, N))), ["#4E3022", "#5C3828"])[barro]
    return img


def luz_de_pista():
    """O corpo da luz de borda: a chapa pintada de amarelo gasto, o metal aparecendo e a ferrugem."""
    rng = np.random.default_rng(9909)
    img = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 8)), ["#7E6E36", "#8E7C3E", "#9E8A46"])
    img = _ferrugem(img, rng, 0.8)
    img[rng.random((N, N)) < 0.06] = hexa("#5C5A56")
    return img


def luz_de_pista_lente():
    """A lente apagada (o vidro grosso, sujo, cor de palha), com o brilho em cima."""
    rng = np.random.default_rng(9910)
    img = paleta(normalizar(0.5 * rng.random((N, N)) + 0.5 * ruido(rng, 4)), ["#5A5644", "#6E6852", "#857E62"])
    img[2:4, 4:9] += 26
    img[rng.random((N, N)) < 0.08] *= 0.7
    return img


def luz_de_pista_quebrada():
    """A lente estilhacada: o fundo escuro e os cacos."""
    rng = np.random.default_rng(9911)
    img = paleta(normalizar(rng.random((N, N))), ["#1C1B19", "#24221F", "#2C2A26"])
    cacos = rng.random((N, N)) < 0.2
    img[cacos] = paleta(normalizar(rng.random((N, N))), ["#6E6852", "#857E62"])[cacos]
    return img


def _pano(semente, cores, rasgado):
    """O pano da biruta: a trama (as linhas alternadas), desbotado e sujo; rasgado (RGBA), com os furos e a borda comida."""
    rng = np.random.default_rng(semente)
    img = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), cores)
    img[::2] *= 0.94
    img = _envelhecer(img, rng, 0.04, 0.15)
    if not rasgado:
        return img
    alfa = np.full((N, N, 1), 255.0)
    furo = normalizar(0.7 * ruido(rng, 4) + 0.3 * rng.random((N, N))) < 0.24
    alfa[furo] = 0
    for x in range(N):
        alfa[N - 1 - int(rng.integers(0, 4)):, x] = 0
    return np.concatenate([img, alfa], axis=2)


BIRUTA_LARANJA = ["#94481F", "#A55225", "#B65C2B"]
BIRUTA_BRANCA = ["#AFA99B", "#BDB7A9", "#C9C3B5"]


def geradores_do_aeroporto():
    """As entradas (mod, nome, gerador) do aeroporto para a lista GERADORES."""
    m = "devilsden_ruinas"
    return [(m, "placa_de_concreto", placa_de_concreto), (m, "placa_de_concreto_x", lambda: _junta(9902, True, False)),
            (m, "placa_de_concreto_z", lambda: _junta(9903, False, True)), (m, "placa_de_concreto_xz", lambda: _junta(9904, True, True)),
            (m, "pintura_branca", pintura_branca), (m, "pintura_amarela", pintura_amarela), (m, "faixa_amarela", faixa_amarela),
            (m, "concreto_queimado", concreto_queimado), (m, "chao_queimado", chao_queimado),
            (m, "luz_de_pista", luz_de_pista), (m, "luz_de_pista_lente", luz_de_pista_lente),
            (m, "luz_de_pista_quebrada", luz_de_pista_quebrada),
            (m, "biruta_laranja", lambda: _pano(9912, BIRUTA_LARANJA, False)), (m, "biruta_branca", lambda: _pano(9913, BIRUTA_BRANCA, False)),
            (m, "biruta_laranja_rasgada", lambda: _pano(9914, BIRUTA_LARANJA, True)),
            (m, "biruta_branca_rasgada", lambda: _pano(9915, BIRUTA_BRANCA, True))]
# ------------------------------------------------- o terminal de carga e a estacao (M4A1b)
# Sementes 9801 a 9835 (a faixa 9801-9849 e' do M4A1b; 9901-9921 sao do aeroporto, M4A1d e M4A2e1). O conteiner das pilhas (seis cores desbotadas, a chapa ondulada com a ferrugem escorrendo; o teto
# com a onda atravessada; a folha da porta com as duas barras da tranca, simetrica: as duas folhas da ponta usam a mesma; a
# porta aberta, o escuro de dentro), o letreiro da estacao (a locomotiva de frente, sem palavra) e o relogio parado (o
# mostrador com os tracos das horas, sem numero, e os ponteiros em quatro horas).
CORES_DO_CONTEINER = {
    "azul": ["#2E4A66", "#36557A", "#3E5F86", "#486A90"],
    "vermelho": ["#6E2E26", "#7E372D", "#8C4035", "#98493D"],
    "verde": ["#33503A", "#3B5C43", "#44684C", "#4E7355"],
    "laranja": ["#8A4A22", "#9A5528", "#A86030", "#B46B38"],
    "cinza": ["#6A6C6C", "#767878", "#828484", "#8E9090"],
    "marrom": ["#4E3424", "#5A3C2A", "#664530", "#724E37"],
}
SEMENTES_DO_CONTEINER = {"azul": 9801, "vermelho": 9805, "verde": 9809, "laranja": 9813, "cinza": 9817, "marrom": 9821}


def _onda_do_conteiner(rng, cores, vertical=True):
    """A chapa ondulada: a onda a cada 4 pixels (a crista clara, o vale escuro), na cor desbotada, com ruido."""
    claro, medio, escuro = hexa(cores[3]), hexa(cores[1]), hexa(cores[0])
    img = np.zeros((N, N, 3))
    perfil = [claro, medio, escuro, medio]
    for i in range(N):
        cor = perfil[i % 4]
        if vertical:
            img[:, i] = cor
        else:
            img[i, :] = cor
    img += (rng.random((N, N, 1)) - 0.5) * 9
    return img


def _conteiner_lado(nome):
    rng = np.random.default_rng(SEMENTES_DO_CONTEINER[nome])
    img = _onda_do_conteiner(rng, CORES_DO_CONTEINER[nome])
    # a ferrugem: poucas manchas pequenas (o bloco se repete na pilha: a mancha grande vira padrao) e o escorrido das cristas
    img = _ferrugem(img, rng, 0.84, ("#5A3622", "#6E4228", "#80502E"))
    for _ in range(5):
        x = int(rng.integers(0, N // 4)) * 4 + int(rng.integers(0, 2))
        y0 = int(rng.integers(0, 6))
        for y in range(y0, min(N, y0 + int(rng.integers(5, 13)))):
            img[y, x] = img[y, x] * 0.55 + hexa("#7A4A2C") * 0.45
    return _envelhecer(img, rng, 0.04, 0.1)


def _conteiner_teto(nome):
    rng = np.random.default_rng(SEMENTES_DO_CONTEINER[nome] + 1)
    img = _onda_do_conteiner(rng, CORES_DO_CONTEINER[nome], vertical=False)
    img = _ferrugem(img, rng, 0.55, ("#5A3622", "#6E4228", "#80502E"))
    poeira = ruido(rng, 4) > 0.65
    img[poeira] = img[poeira] * 0.7 + hexa("#8A7E6A") * 0.3
    return _envelhecer(img, rng, 0.05, 0.14)


def _conteiner_porta(nome):
    """A folha da porta (simetrica): a chapa lisa com os frisos, as duas barras da tranca de cima a baixo (com a alavanca no
    meio), as dobradicas nas bordas e a ferrugem nas barras."""
    rng = np.random.default_rng(SEMENTES_DO_CONTEINER[nome] + 2)
    cores = CORES_DO_CONTEINER[nome]
    img = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), cores[1:])
    for y in (3, 8, 13):
        img[y, :] = img[y, :] * 0.78
    barra = paleta(normalizar(rng.random((N, N))), ["#3A3632", "#46413C", "#524B45"])
    for x in (4, 11):
        img[:, x] = barra[:, x]
        img[:, x + 1] = barra[:, x + 1] * 0.8
        img[7, x - 1:x + 3] = hexa("#5A524A")
        img[8, x - 1] = hexa("#2E2A26")
    for y in (2, 6, 10, 14):
        img[y, 0] = img[y, N - 1] = hexa("#2E2A26")
    img[:, 0] = img[:, 0] * 0.7
    img[:, N - 1] = img[:, N - 1] * 0.7
    img = _ferrugem(img, rng, 0.78, ("#5A3622", "#6E4228", "#80502E"))
    return _envelhecer(img, rng, 0.04, 0.1)


def _conteiner_aberta(nome):
    """A porta aberta: o escuro de dentro (a chapa de dentro mal se ve) e o batente da cor do conteiner nas bordas."""
    rng = np.random.default_rng(SEMENTES_DO_CONTEINER[nome] + 3)
    img = paleta(normalizar(0.5 * rng.random((N, N)) + 0.5 * ruido(rng, 4)), ["#141210", "#1C1916", "#24201C"])
    cor = hexa(CORES_DO_CONTEINER[nome][1])
    img[:, 0] = cor * 0.8
    img[:, N - 1] = cor * 0.8
    return img


def conteiner_fundo():
    rng = np.random.default_rng(9830)
    img = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), ["#2A2622", "#332E29", "#3C3630"])
    for x in (3, 12):
        img[:, x] = hexa("#221E1B")
    return _ferrugem(img, rng, 0.6)


DESENHOS["locomotiva"] = [
    "..########..",
    ".##########.",
    ".#ww#ww#ww#.",
    ".#ww#ww#ww#.",
    ".##########.",
    ".##########.",
    ".#o######o#.",
    ".##########.",
    "############",
    "#..#....#..#",
    "..##....##..",
    "............",
]


def letreiro_estacao():
    """O letreiro da estacao: a locomotiva de frente (as janelas da cabine, os farois, a viga do para-choque), sem palavra,
    no fundo azul desbotado."""
    return _letreiro(9831, ["#2A4664", "#304E6E", "#365678"], "locomotiva", {"#": "#D8D2C6", "w": "#3E4A56", "o": "#E8C04A"})


def _relogio(hora, desgaste="inteiro"):
    """O relogio parado: o mostrador branco sujo e redondo na caixa de metal, os 12 tracos das horas (sem numero), os dois
    ponteiros parados (a hora 0 a 3). Desde a F1 da rota nova (27/11/2026; o dono, 14/11/2026: os relogios "aparecem perfeitos",
    "variacoes com pequenas rachaduras ou quebras"), o vidro em quatro desgastes, a mesma face nos tres relogios (a estacao, o de
    parede e o de ponto): o INTEIRO (sem a trinca fraca de antes, que nao se lia de longe e apagava a diferenca: a PROPOSTA do
    plano), o RACHADO (as trincas claras e longas, ramificadas, com a linha escura do lado), o QUEBRADO (a estrela de trincas de um
    ponto, os cacos que faltam e o mostrador mais escuro por baixo) e o SEM PONTEIRO (o do relogio sem o vidro: os ponteiros
    cairam, o mostrador mais sujo)."""
    import math
    rng = np.random.default_rng(9832 + hora)
    img = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), ["#3A3734", "#433F3B", "#4C4843"])
    meio = 7.5
    branco = paleta(normalizar(rng.random((N, N))), ["#B8B2A4", "#C2BCAE", "#CCC6B8"])
    for y in range(N):
        for x in range(N):
            r = math.hypot(x - meio, y - meio)
            if r <= 6.6:
                img[y, x] = branco[y, x]
            elif r <= 7.4:
                img[y, x] = hexa("#24211E")
    for k in range(12):
        a = k * math.pi / 6
        x = int(round(meio + 5.6 * math.sin(a)))
        y = int(round(meio - 5.6 * math.cos(a)))
        img[y, x] = hexa("#2A2724")
    # os ponteiros parados: (hora, minuto) de cada estado (o sem ponteiro: so' o pino do meio)
    horas = [(10, 10), (4, 42), (7, 25), (1, 55)][hora]
    if desgaste != "sem_ponteiro":
        for comprimento, angulo in ((3.6, (horas[0] % 12 + horas[1] / 60) * math.pi / 6), (5.4, horas[1] * math.pi / 30)):
            for t in np.linspace(0, comprimento, 12):
                x = int(round(meio + t * math.sin(angulo)))
                y = int(round(meio - t * math.cos(angulo)))
                img[y, x] = hexa("#1E1B19")
    img[7:9, 7:9] = hexa("#5A3A24")
    # a trinca fraca de antes (60% do fundo, 40% de claro) saiu; os sorteios dela ficam, para o resto da textura nao mudar
    int(rng.integers(3, 6)), int(rng.integers(3, 6))
    int(rng.integers(4, 8))
    img = _envelhecer(img, rng, 0.04, 0.1)
    if desgaste == "rachado":
        img = _trincas_do_vidro(img, hora)
    elif desgaste == "quebrado":
        img = _vidro_estilhacado(img, hora)
    elif desgaste == "sem_ponteiro":
        # sem o vidro, o po' assentou no mostrador: mais escuro e mais manchado
        r2 = np.random.default_rng(9852 + hora)
        img[..., :3] *= 0.9
        img[r2.random((N, N)) < 0.10, :3] *= 0.75
    return img


DESGASTES_DO_RELOGIO = ("rachado", "quebrado", "sem_ponteiro")
TRINCA_CLARA = "#ECE8DE"
TRINCA_ESCURA = "#4A4640"


def _dentro_do_vidro(x, y):
    import math
    return 0 <= x < N and 0 <= y < N and math.hypot(x - 7.5, y - 7.5) <= 6.9


def _riscar(img, pontos, dentro=_dentro_do_vidro):
    """A trinca pelos pontos (a linha de 1 pixel): o claro no caminho e a sombra escura logo abaixo (a luz de cima), so' no vidro; o que e'
    escuro (os ponteiros, os tracos das horas) fica por cima, para o relogio continuar se lendo."""
    claro, escuro = hexa(TRINCA_CLARA), hexa(TRINCA_ESCURA)
    vistos = []
    for (x0, y0), (x1, y1) in zip(pontos, pontos[1:]):
        n = int(max(abs(x1 - x0), abs(y1 - y0))) + 1
        for t in np.linspace(0, 1, n * 2):
            q = (int(round(x0 + (x1 - x0) * t)), int(round(y0 + (y1 - y0) * t)))
            if q not in vistos and dentro(*q):
                vistos.append(q)
    for x, y in vistos:
        if img[y, x, :3].mean() > 70:
            img[y, x, :3] = claro
    for x, y in vistos:
        q = (x, y + 1)
        if q not in vistos and dentro(*q) and img[q[1], q[0], :3].mean() > 70 and img[q[1], q[0], :3].mean() < 225:
            img[q[1], q[0], :3] = img[q[1], q[0], :3] * 0.5 + escuro * 0.5
    return vistos


def _trincas_do_vidro(img, hora):
    """O VIDRO RACHADO (a "pequena rachadura" do dono): uma trinca longa que entra pela beira e anda em zigue-zague ate' passar do meio, sem
    passar nele (nao le como ponteiro), com um galho curto; as vezes, uma segunda trinca curta na beira. Clara, de 1 pixel, com a sombra
    escura logo abaixo: legivel de 3 a 5 blocos."""
    import math
    rng = np.random.default_rng(9862 + hora)
    a = rng.uniform(0, 2 * math.pi)
    b = a + math.pi + rng.uniform(-0.7, 0.7)
    x0, y0 = 7.5 + 6.9 * math.cos(a), 7.5 + 6.9 * math.sin(a)
    x1, y1 = 7.5 + 5.0 * math.cos(b), 7.5 + 5.0 * math.sin(b)
    nx, ny = -(y1 - y0), x1 - x0
    n = math.hypot(nx, ny) or 1
    pontos = [(x0, y0)]
    for j in range(1, 4):
        t = j / 4
        desvio = rng.uniform(-1.4, 1.4)
        px, py = x0 + (x1 - x0) * t + nx / n * desvio, y0 + (y1 - y0) * t + ny / n * desvio
        if math.hypot(px - 7.5, py - 7.5) < 2.0:
            px, py = px + nx / n * 2.2, py + ny / n * 2.2
        pontos.append((px, py))
    pontos.append((x1, y1))
    _riscar(img, pontos)
    gx, gy = pontos[1]
    ga = math.atan2(y1 - y0, x1 - x0) + rng.choice([-1, 1]) * rng.uniform(0.8, 1.2)
    comp = rng.uniform(2.5, 3.5)
    _riscar(img, [(gx, gy), (gx + comp * math.cos(ga), gy + comp * math.sin(ga))])
    if rng.random() < 0.5:
        c = a + rng.uniform(1.8, 2.6)
        cx0, cy0 = 7.5 + 6.9 * math.cos(c), 7.5 + 6.9 * math.sin(c)
        _riscar(img, [(cx0, cy0), (cx0 - 2.2 * math.cos(c) + rng.uniform(-0.8, 0.8), cy0 - 2.2 * math.sin(c) + rng.uniform(-0.8, 0.8)),
                      (cx0 - 4.0 * math.cos(c), cy0 - 4.0 * math.sin(c))])
    return img


def _vidro_estilhacado(img, hora):
    """O VIDRO QUEBRADO: o ponto da pancada (fora do meio, o miolo esmigalhado claro), a estrela curta de 5 a 7 trincas saindo dele e 1 ou 2
    CACOS que faltam junto dela (as fatias entre duas trincas): ali o mostrador fica mais escuro (o po', sem o vidro por cima)."""
    import math
    rng = np.random.default_rng(9872 + hora)
    ang0 = rng.uniform(0, 2 * math.pi)
    raio0 = rng.uniform(2.4, 3.4)
    cx, cy = 7.5 + raio0 * math.cos(ang0), 7.5 + raio0 * math.sin(ang0)
    n = int(rng.integers(5, 8))
    angulos = sorted((2 * math.pi * k / n + rng.uniform(-0.3, 0.3)) % (2 * math.pi) for k in range(n))
    comprimentos = [rng.uniform(3.5, 6.5) for _ in range(n)]
    for i in sorted(int(v) for v in rng.choice(n, size=int(rng.integers(1, 3)), replace=False)):
        a, b = angulos[i], angulos[(i + 1) % n] + (2 * math.pi if i + 1 == n else 0)
        alcance = min(comprimentos[i], comprimentos[(i + 1) % n]) * 0.8
        for y in range(N):
            for x in range(N):
                if not _dentro_do_vidro(x, y):
                    continue
                d = math.hypot(x + 0.5 - cx, y + 0.5 - cy)
                t = math.atan2(y + 0.5 - cy, x + 0.5 - cx) % (2 * math.pi)
                if 1.0 < d <= alcance and (a <= t <= b or a <= t + 2 * math.pi <= b):
                    img[y, x, :3] *= 0.6
    for a, comp in zip(angulos, comprimentos):
        meio_a = a + rng.uniform(-0.2, 0.2)
        _riscar(img, [(cx, cy), (cx + comp * 0.5 * math.cos(meio_a), cy + comp * 0.5 * math.sin(meio_a)),
                      (cx + comp * math.cos(a), cy + comp * math.sin(a))])
    for dx in (0, 1):
        for dy in (0, 1):
            x, y = int(cx) + dx, int(cy) + dy
            if _dentro_do_vidro(x, y) and img[y, x, :3].mean() > 70:
                img[y, x, :3] = hexa("#DAD6CC")
    return img


# ------------------------------------------------------------------- a logistica (o ajuste do M4A1, 07/10/2026)
# O pallet de madeira (as tabuas de pinho cinza do tempo, com os pregos; o toco), e a carga em cima dele: o papelao das caixas
# (a fita, sem nada escrito), o saco de rafia, o filme de embrulhar e a cinta. Sementes 9971 a 9976.
def pallet_madeira():
    """A tabua do pallet: o pinho desbotado e cinza do tempo, os veios ao comprido (em x), as manchas e os pregos nas pontas."""
    rng = np.random.default_rng(9971)
    v = normalizar(0.5 * rng.random((N, N)) + 0.5 * ruido(rng, 4))
    img = paleta(v, ["#8A7A5E", "#978568", "#A49274", "#B09F80"])
    for y in range(1, N, 3):
        img[y, :] *= 0.86
    img = _envelhecer(img, rng, 0.04, 0.35)
    for x in (1, 14):
        for y in (2, 8, 13):
            img[y, x] = hexa("#4A443E")
    mancha = normalizar(ruido(rng, 4)) < 0.18
    img[mancha] *= 0.8
    return img


def pallet_toco():
    """O toco do pallet: a madeira mais escura, com os anéis do topo cortado e as rachaduras."""
    rng = np.random.default_rng(9972)
    img = paleta(normalizar(0.5 * rng.random((N, N)) + 0.5 * ruido(rng, 8)), ["#6E5E46", "#7A6950", "#87755A"])
    yy, xx = np.mgrid[0:N, 0:N]
    aneis = (np.hypot(xx - 7.5, yy - 7.5).astype(int) % 3) == 0
    img[aneis] *= 0.88
    for _ in range(2):
        x = int(rng.integers(2, N - 2))
        for y in range(int(rng.integers(0, 6)), int(rng.integers(8, N))):
            img[y, x] *= 0.6
    return _envelhecer(img, rng, 0.04, 0.25)


def papelao():
    """O papelão da caixa, desbotado e manchado de chuva: a onda fina em pé, a fita clara atravessando (sem nada escrito)."""
    rng = np.random.default_rng(9973)
    img = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), ["#8C6C48", "#997850", "#A6845A", "#B08E63"])
    img[:, ::2] *= 0.95
    img[7:9, :] = paleta(normalizar(rng.random((N, N))), ["#B8A07A", "#C4AC86"])[7:9, :]
    mancha = normalizar(0.7 * ruido(rng, 4) + 0.3 * rng.random((N, N))) < 0.2
    img[mancha] *= 0.78
    return _escorrido(img, rng, 2, 0.85)


def saco_de_rafia():
    """O saco de ráfia claro: a trama em xadrez fino, a costura escura na borda de cima e a poeira."""
    rng = np.random.default_rng(9974)
    img = paleta(normalizar(rng.random((N, N))), ["#A89E80", "#B4AA8C", "#BEB496"])
    yy, xx = np.mgrid[0:N, 0:N]
    img[(yy + xx) % 2 == 0] *= 0.93
    img[0, :] = hexa("#7A715C")
    img[N - 1, :] *= 0.85
    return _envelhecer(img, rng, 0.05, 0.1)


def filme():
    """O filme de embrulhar o fardo: o cinza leitoso por cima do papelão de dentro, os riscos claros das voltas e as dobras."""
    rng = np.random.default_rng(9975)
    img = paleta(normalizar(0.6 * rng.random((N, N)) + 0.4 * ruido(rng, 4)), ["#8E8272", "#9A8E7E", "#A69A8A"])
    for y in range(0, N, 3):
        claro = paleta(normalizar(rng.random((N, N))), ["#B8B6B0", "#C6C4BE"])
        img[y, :] = claro[y, :]
    dobra = rng.random((N, N)) < 0.06
    img[dobra] = hexa("#D2D0CA")
    return _envelhecer(img, rng, 0.06, 0.1)


def cinta():
    """A cinta de plástico do fardo: a fita escura e gasta."""
    rng = np.random.default_rng(9976)
    img = paleta(normalizar(rng.random((N, N))), ["#2E343A", "#363D44", "#3E464E"])
    return _envelhecer(img, rng, 0.05, 0.1)


def geradores_do_terminal():
    """As entradas (mod, nome, gerador) do terminal de carga e da estacao para a lista GERADORES."""
    m = "devilsden_ruinas"
    saida = []
    for nome in CORES_DO_CONTEINER:
        saida.append((m, "conteiner_" + nome, lambda n=nome: _conteiner_lado(n)))
        saida.append((m, "conteiner_" + nome + "_teto", lambda n=nome: _conteiner_teto(n)))
        saida.append((m, "conteiner_" + nome + "_porta", lambda n=nome: _conteiner_porta(n)))
        saida.append((m, "conteiner_" + nome + "_aberta", lambda n=nome: _conteiner_aberta(n)))
    saida.append((m, "conteiner_fundo", conteiner_fundo))
    saida.append((m, "letreiro_estacao", letreiro_estacao))
    for h in range(4):
        saida.append((m, "relogio_%d" % h, lambda h=h: _relogio(h)))
    # os desgastes do vidro (a F1 da rota nova, 27/11/2026): o rachado, o quebrado e o sem ponteiro de cada hora
    for d in DESGASTES_DO_RELOGIO:
        for h in range(4):
            saida.append((m, "relogio_%d_%s" % (h, d), lambda h=h, d=d: _relogio(h, d)))
    # a logistica (o ajuste do M4A1): o pallet e a carga dele
    saida += [(m, "pallet_madeira", pallet_madeira), (m, "pallet_toco", pallet_toco), (m, "papelao", papelao), (m, "saco_de_rafia", saco_de_rafia),
              (m, "filme", filme), (m, "cinta", cinta)]
    return saida


GERADORES = [
    ("devilsden_terra", "areia_queimada", areia_queimada),
    ("devilsden_terra", "tronco_morto", tronco_morto_lado),
    ("devilsden_terra", "tronco_morto_topo", tronco_morto_topo),
    ("devilsden_terra", "tabuas_mortas", tabuas_mortas),
    ("devilsden_terra", "rocha_destruida", rocha_destruida),
    ("devilsden_terra", "obsidiana_dos_bosses", obsidiana_dos_bosses),
    ("devilsden_terra", "escoria_radioativa", escoria_radioativa),
    ("devilsden_ruinas", "asfalto", asfalto),
    ("devilsden_ruinas", "asfalto_rachado", asfalto_rachado),
    ("devilsden_ruinas", "asfalto_arenoso", asfalto_arenoso),
    ("devilsden_ruinas", "asfalto_empoeirado", asfalto_empoeirado),
    ("devilsden_ruinas", "asfalto_com_faixa", asfalto_com_faixa),
    ("devilsden_ruinas", "concreto", concreto),
    ("devilsden_ruinas", "concreto_rachado", concreto_rachado),
    ("devilsden_ruinas", "poste", poste),
    ("devilsden_ruinas", "luminaria", luminaria),
    ("devilsden_ruinas", "luminaria_vidro", luminaria_vidro),
    ("devilsden_ruinas", "reboco", reboco),
    ("devilsden_ruinas", "reboco_rachado", reboco_rachado),
    ("devilsden_ruinas", "tijolo_queimado", tijolo_queimado),
    ("devilsden_ruinas", "entulho", entulho),
    ("devilsden_ruinas", "calcada", calcada),
    ("devilsden_ruinas", "vidro_quebrado", vidro_quebrado),
    ("devilsden_ruinas", "vidro_quebrado_borda", vidro_quebrado_borda),
    ("devilsden_ruinas", "viga_de_metal", viga_de_metal),
    ("devilsden_ruinas", "vergalhao", vergalhao),
    ("devilsden_ruinas", "chapa_enferrujada", chapa_enferrujada),
    ("devilsden_ruinas", "grade_enferrujada", grade_enferrujada),
    ("devilsden_ruinas", "grade_enferrujada_borda", grade_enferrujada_borda),
    ("devilsden_ruinas", "vidro_sujo", vidro_sujo),
    ("devilsden_ruinas", "vidro_sujo_borda", vidro_sujo_borda),
    ("devilsden_ruinas", "telha", telha),
    ("devilsden_ruinas", "ar_condicionado", ar_condicionado),
    ("devilsden_ruinas", "ar_condicionado_topo", ar_condicionado_topo),
    ("devilsden_ruinas", "painel_vermelho", painel_vermelho),
    ("devilsden_ruinas", "painel_azul", painel_azul),
    ("devilsden_ruinas", "painel_verde", painel_verde),
    ("devilsden_ruinas", "painel_amarelo", painel_amarelo),
    ("devilsden_ruinas", "painel_branco", painel_branco),
    ("devilsden_ruinas", "letreiro_hospital", letreiro_hospital),
    ("devilsden_ruinas", "letreiro_farmacia", letreiro_farmacia),
    ("devilsden_ruinas", "letreiro_posto", letreiro_posto),
    ("devilsden_ruinas", "letreiro_mercado", letreiro_mercado),
    ("devilsden_ruinas", "letreiro_delegacia", letreiro_delegacia),
    ("devilsden_ruinas", "letreiro_escola", letreiro_escola),
    ("devilsden_ruinas", "letreiro_bombeiros", letreiro_bombeiros),
    ("devilsden_ruinas", "letreiro_loja", letreiro_loja),
    ("devilsden_ruinas", "letreiro_lado", letreiro_lado),
    ("devilsden_ruinas", "toldo_vermelho", toldo_vermelho),
    ("devilsden_ruinas", "toldo_verde", toldo_verde),
    ("devilsden_ruinas", "toldo_azul", toldo_azul),
    ("devilsden_ruinas", "bomba_lado", bomba_lado),
    ("devilsden_ruinas", "bomba_frente", bomba_frente),
    ("devilsden_ruinas", "bomba_tela", bomba_tela),
    ("devilsden_ruinas", "bomba_marca", bomba_marca),
    ("devilsden_ruinas", "bomba_topo", bomba_topo),
    ("devilsden_ruinas", "porta_de_aco", porta_de_aco),
    ("devilsden_ruinas", "porta_de_aco_borda", porta_de_aco_borda),
    ("devilsden_ruinas", "alambrado", alambrado),
    ("devilsden_ruinas", "alambrado_borda", alambrado_borda),
    ("devilsden_ruinas", "vidro_fume", vidro_fume),
    ("devilsden_ruinas", "vidro_fume_borda", vidro_fume_borda),
    ("devilsden_ruinas", "quadra", quadra),
    ("devilsden_ruinas", "quadra_com_faixa", quadra_com_faixa),
    ("devilsden_ruinas", "bandeira", bandeira),
    ("devilsden_ruinas", "pneus_lado", pneus_lado),
    ("devilsden_ruinas", "pneus_topo", pneus_topo),
    ("devilsden_ruinas", "tambor_lado", tambor_lado),
    ("devilsden_ruinas", "tambor_topo", tambor_topo),
]
GERADORES += geradores_do_mobiliario()
GERADORES += geradores_da_ferrovia()
GERADORES += geradores_da_cancela()
GERADORES += geradores_do_metro()
GERADORES += geradores_do_aeroporto()
GERADORES += geradores_do_terminal()
ANIMADAS = [  # (mod, nome, gerador, ticks por quadro)
    ("devilsden_terra", "magma_radioativo_still", magma_radioativo_parado, 3),
    ("devilsden_terra", "magma_radioativo_flow", magma_radioativo_correndo, 2),
    ("devilsden_terra", "fogo_radioativo_0", lambda: fogo_radioativo(8008), 1),
    ("devilsden_terra", "fogo_radioativo_1", lambda: fogo_radioativo(8009), 1),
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
        if img.shape[2] == 4:  # transparente (o vidro): sobre um cinza, para ver os buracos
            alfa = img[..., 3:] / 255.0
            img = img[..., :3] * alfa + 64 * (1 - alfa)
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
    os.makedirs(PARTICULAS, exist_ok=True)
    for nome, gerar in PARTICULAS_GERADAS:
        caminho = os.path.join(PARTICULAS, nome + ".png")
        Image.fromarray(np.clip(gerar(), 0, 255).astype(np.uint8), "RGBA").save(caminho)
        print(f"  {caminho}")
    os.makedirs(os.path.dirname(CHUVA), exist_ok=True)
    Image.fromarray(np.clip(chuva_acida(), 0, 255).astype(np.uint8), "RGBA").save(CHUVA)
    print(f"  {CHUVA}")
    if "--previa" in sys.argv:
        destino = os.path.join(os.environ.get("TEMP", RAIZ), "devilsden_previa_texturas.png")
        print(f"  previa: {previa(feitas, destino)}")
