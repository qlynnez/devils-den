# -*- coding: utf-8 -*-
"""Os títulos dos vídeos (17/10/2026): a fonte em pixel NOSSA (desenhada aqui, letra por letra, no estilo da fonte do Minecraft,
sem copiar o arquivo da Mojang: a escolha do dono), a caveira em pixel com o símbolo radioativo atrás (inspirada na caveira do
Fallen Earth, desenhada do zero), o "DEVILS DEN" vermelho com o sangue escorrendo e o @ fixo do dono.

    python lab/video/titulos.py folha SAIDA.png            a folha da fonte e da caveira, para conferir
    python lab/video/titulos.py marca SAIDA.png            o @ do dono (RGBA, 1080 x 1920), para pôr por cima do vídeo inteiro

As letras: 7 linhas de altura nas maiúsculas, a altura do x de 5, uma linha de descida (o g, o p, o y, o _), 1 pixel entre as
letras e a sombra deslocada 1 pixel para baixo e para a direita, como a do jogo.
"""
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

# ------------------------------------------------------------------------------------------- a fonte (8 linhas: 0 a 6 a letra, 7 a descida)
_G = {
    "A": [".###.", "#...#", "#...#", "#####", "#...#", "#...#", "#...#", "....."],
    "B": ["####.", "#...#", "#...#", "####.", "#...#", "#...#", "####.", "....."],
    "C": [".###.", "#...#", "#....", "#....", "#....", "#...#", ".###.", "....."],
    "D": ["####.", "#...#", "#...#", "#...#", "#...#", "#...#", "####.", "....."],
    "E": ["#####", "#....", "#....", "####.", "#....", "#....", "#####", "....."],
    "F": ["#####", "#....", "#....", "####.", "#....", "#....", "#....", "....."],
    "G": [".####", "#....", "#....", "#..##", "#...#", "#...#", ".###.", "....."],
    "H": ["#...#", "#...#", "#...#", "#####", "#...#", "#...#", "#...#", "....."],
    "I": ["###", ".#.", ".#.", ".#.", ".#.", ".#.", "###", "..."],
    "J": ["....#", "....#", "....#", "....#", "#...#", "#...#", ".###.", "....."],
    "K": ["#...#", "#..#.", "#.#..", "##...", "#.#..", "#..#.", "#...#", "....."],
    "L": ["#....", "#....", "#....", "#....", "#....", "#....", "#####", "....."],
    "M": ["#...#", "##.##", "#.#.#", "#...#", "#...#", "#...#", "#...#", "....."],
    "N": ["#...#", "##..#", "#.#.#", "#..##", "#...#", "#...#", "#...#", "....."],
    "O": [".###.", "#...#", "#...#", "#...#", "#...#", "#...#", ".###.", "....."],
    "P": ["####.", "#...#", "#...#", "####.", "#....", "#....", "#....", "....."],
    "Q": [".###.", "#...#", "#...#", "#...#", "#.#.#", "#..#.", ".##.#", "....."],
    "R": ["####.", "#...#", "#...#", "####.", "#.#..", "#..#.", "#...#", "....."],
    "S": [".####", "#....", "#....", ".###.", "....#", "....#", "####.", "....."],
    "T": ["#####", "..#..", "..#..", "..#..", "..#..", "..#..", "..#..", "....."],
    "U": ["#...#", "#...#", "#...#", "#...#", "#...#", "#...#", ".###.", "....."],
    "V": ["#...#", "#...#", "#...#", "#...#", ".#.#.", ".#.#.", "..#..", "....."],
    "W": ["#...#", "#...#", "#...#", "#.#.#", "#.#.#", "##.##", "#...#", "....."],
    "X": ["#...#", "#...#", ".#.#.", "..#..", ".#.#.", "#...#", "#...#", "....."],
    "Y": ["#...#", "#...#", ".#.#.", "..#..", "..#..", "..#..", "..#..", "....."],
    "Z": ["#####", "....#", "...#.", "..#..", ".#...", "#....", "#####", "....."],
    "a": [".....", ".....", ".###.", "....#", ".####", "#...#", ".####", "....."],
    "b": ["#....", "#....", "#.##.", "##..#", "#...#", "#...#", "####.", "....."],
    "c": [".....", ".....", ".###.", "#...#", "#....", "#...#", ".###.", "....."],
    "ç": [".....", ".....", ".###.", "#...#", "#....", "#...#", ".###.", "..##."],
    "ã": [".##.#", "#..#.", ".###.", "....#", ".####", "#...#", ".####", "....."],
    "á": ["...#.", "..#..", ".###.", "....#", ".####", "#...#", ".####", "....."],
    "d": ["....#", "....#", ".##.#", "#..##", "#...#", "#...#", ".####", "....."],
    "e": [".....", ".....", ".###.", "#...#", "#####", "#....", ".####", "....."],
    "f": ["..##", ".#..", "####", ".#..", ".#..", ".#..", ".#..", "...."],
    "g": [".....", ".....", ".####", "#...#", "#...#", ".####", "....#", "####."],
    "h": ["#....", "#....", "#.##.", "##..#", "#...#", "#...#", "#...#", "....."],
    "i": ["#", ".", "#", "#", "#", "#", "#", "."],
    "j": ["...#", "....", "...#", "...#", "...#", "#..#", ".##.", "...."],
    "k": ["#...", "#...", "#..#", "#.#.", "##..", "#.#.", "#..#", "...."],
    "l": ["#.", "#.", "#.", "#.", "#.", "#.", ".#", ".."],
    "m": [".....", ".....", "##.#.", "#.#.#", "#.#.#", "#...#", "#...#", "....."],
    "n": [".....", ".....", "####.", "#...#", "#...#", "#...#", "#...#", "....."],
    "o": [".....", ".....", ".###.", "#...#", "#...#", "#...#", ".###.", "....."],
    "õ": [".##.#", "#..#.", ".###.", "#...#", "#...#", "#...#", ".###.", "....."],
    "p": [".....", ".....", "#.##.", "##..#", "#...#", "####.", "#....", "#...."],
    "q": [".....", ".....", ".##.#", "#..##", "#...#", ".####", "....#", "....#"],
    "r": [".....", ".....", "#.##.", "##..#", "#....", "#....", "#....", "....."],
    "s": [".....", ".....", ".####", "#....", ".###.", "....#", "####.", "....."],
    "t": [".#.", ".#.", "###", ".#.", ".#.", ".#.", "..#", "..."],
    "u": [".....", ".....", "#...#", "#...#", "#...#", "#...#", ".####", "....."],
    "v": [".....", ".....", "#...#", "#...#", "#...#", ".#.#.", "..#..", "....."],
    "w": [".....", ".....", "#...#", "#...#", "#.#.#", "#.#.#", ".#.#.", "....."],
    "x": [".....", ".....", "#...#", ".#.#.", "..#..", ".#.#.", "#...#", "....."],
    "y": [".....", ".....", "#...#", "#...#", "#...#", ".####", "....#", "####."],
    "z": [".....", ".....", "#####", "...#.", "..#..", ".#...", "#####", "....."],
    "í": [".#", "..", "#.", "#.", "#.", "#.", "#.", ".."],
    "ó": ["...#.", "..#..", ".###.", "#...#", "#...#", "#...#", ".###.", "....."],
    "â": ["..#..", ".#.#.", ".###.", "....#", ".####", "#...#", ".####", "....."],
    "é": ["...#.", "..#..", ".###.", "#...#", "#####", "#....", ".####", "....."],
    "ê": ["..#..", ".#.#.", ".###.", "#...#", "#####", "#....", ".####", "....."],
    "ô": ["..#..", ".#.#.", ".###.", "#...#", "#...#", "#...#", ".###.", "....."],
    "ú": ["...#.", "..#..", "#...#", "#...#", "#...#", "#...#", ".####", "....."],
    ",": ["..", "..", "..", "..", "..", ".#", ".#", "#."],
    "0": [".###.", "#...#", "#..##", "#.#.#", "##..#", "#...#", ".###.", "....."],
    "1": ["..#..", ".##..", "..#..", "..#..", "..#..", "..#..", "#####", "....."],
    "3": [".###.", "#...#", "....#", "..##.", "....#", "#...#", ".###.", "....."],
    "2": [".###.", "#...#", "....#", "..##.", ".#...", "#....", "#####", "....."],
    "·": [".", ".", ".", "#", ".", ".", ".", "."],
    "@": [".####.", "#....#", "#.##.#", "#.#.##", "#.####", "#.....", ".####.", "......"],
    "_": [".....", ".....", ".....", ".....", ".....", ".....", ".....", "#####"],
    ".": [".", ".", ".", ".", ".", ".", "#", "."],
    "-": ["....", "....", "....", "####", "....", "....", "....", "...."],
    " ": ["...", "...", "...", "...", "...", "...", "...", "..."],
}


def _glifo(c):
    g = _G.get(c) or _G.get(c.upper()) or _G[" "]
    return np.array([[ch == "#" for ch in linha] for linha in g], bool)


def mascara_do_texto(texto, espaco=1):
    """A máscara (linhas x colunas, em pixels da fonte) do texto numa linha."""
    glifos = [_glifo(c) for c in texto]
    largura = sum(g.shape[1] for g in glifos) + espaco * (len(glifos) - 1)
    m = np.zeros((8, largura), bool)
    x = 0
    for g in glifos:
        m[:, x:x + g.shape[1]] = g
        x += g.shape[1] + espaco
    return m


def texto_rgba(texto, escala, cor, sombra=(0.24, 0.24, 0.24), sombra_desl=1, relevo=True):
    """O texto em RGBA (float 0..1): cada pixel da fonte vira um quadrado de 'escala' pixels; a sombra do jogo (o mesmo texto
    mais escuro, 1 pixel da fonte para baixo e para a direita); 'relevo' lapida a LETRA (não cada pixel: ⛑ 17/10/2026, o relevo
    por pixel virou uma grade): a borda de cima e a da esquerda da letra mais claras, a de baixo e a da direita mais escuras."""
    m = mascara_do_texto(texto)
    h, w = m.shape
    H, W = (h + sombra_desl) * escala, (w + sombra_desl) * escala
    img = np.zeros((H, W, 4), np.float32)
    big = np.kron(m, np.ones((escala, escala), bool))
    s = sombra_desl * escala
    img[s:s + big.shape[0], s:s + big.shape[1]][big] = (*sombra, 1.0)
    frente = np.zeros(big.shape + (3,), np.float32)
    frente[big] = cor
    if relevo and escala >= 4:
        b = max(1, escala // 5)
        pad = np.pad(m, 1)
        vazio_baixo = ~pad[2:, 1:-1] & m
        vazio_dir = ~pad[1:-1, 2:] & m
        vazio_cima = ~pad[:-2, 1:-1] & m
        vazio_esq = ~pad[1:-1, :-2] & m
        def faixa(mask, lado):
            k = np.zeros((escala, escala), bool)
            if lado == "baixo":
                k[-b:, :] = True
            elif lado == "dir":
                k[:, -b:] = True
            elif lado == "cima":
                k[:b, :] = True
            else:
                k[:, :b] = True
            return np.kron(mask, k)
        claro = faixa(vazio_cima, "cima") | faixa(vazio_esq, "esq")
        escuro = faixa(vazio_baixo, "baixo") | faixa(vazio_dir, "dir")
        frente[claro & big] = np.minimum(1.0, np.array(cor) * 1.18 + 0.04)
        frente[escuro & big] = np.array(cor) * 0.62
    alvo = img[:big.shape[0], :big.shape[1]]
    alvo[big, :3] = frente[big]
    alvo[big, 3] = 1.0
    return img


# ------------------------------------------------------------------------------------------- a caveira em pixel (nossa)
_CAVEIRA = [
    "......########......",
    "....############....",
    "...##############...",
    "..################..",
    ".##################.",
    ".##################.",
    "####################",
    "####################",
    "###....######....###",
    "##......####......##",
    "##......####......##",
    "##......####......##",
    "###....######....###",
    ".########..########.",
    "..#######..#######..",
    "...######..######...",
    "....############....",
    ".....##########.....",
    ".....#.#.#.#.#.#....",
    ".....##########.....",
    "......########......",
]


def caveira_rgba(escala, osso=(0.86, 0.84, 0.76), sombra=(0.55, 0.52, 0.46), buraco=(0.04, 0.03, 0.03), olho=None):
    """A caveira em pixel: o osso com o lado direito sombreado, os buracos escuros (os olhos, o nariz, os dentes). 'olho': a cor do
    brilho dentro do olho (o verde radioativo), ou None."""
    linhas = _CAVEIRA
    h, w = len(linhas), len(linhas[0])
    cheio = np.array([[c == "#" for c in l] for l in linhas], bool)
    # o contorno da caveira (o que está dentro dela): para pintar os buracos
    dentro = np.zeros_like(cheio)
    for y in range(h):
        xs = np.where(cheio[y])[0]
        if len(xs):
            dentro[y, xs.min():xs.max() + 1] = True
    img = np.zeros((h, w, 4), np.float32)
    img[cheio] = (*osso, 1.0)
    # a sombra do lado direito e de baixo
    for y in range(h):
        xs = np.where(cheio[y])[0]
        if len(xs):
            img[y, xs.max() - 2:xs.max() + 1][cheio[y, xs.max() - 2:xs.max() + 1]] = (*sombra, 1.0)
    img[h - 3:h][cheio[h - 3:h]] = (*sombra, 1.0)
    buracos = dentro & ~cheio
    img[buracos] = (*buraco, 1.0)
    if olho is not None:
        for (y0, x0) in ((10, 4), (10, 15)):
            img[y0:y0 + 2, x0:x0 + 1] = (*olho, 1.0)
    return np.kron(img, np.ones((escala, escala, 1), np.float32))


def simbolo_radioativo(tamanho, fundo=(0.96, 0.78, 0.12), pas=(0.05, 0.04, 0.03), aro=True):
    """O trifólio da radiação (o desenho da norma: três pás de 60 graus e o círculo do meio), em RGBA, desenhado por geometria."""
    S = tamanho * 4
    im = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    c = S / 2
    R = S * 0.48
    d.ellipse([c - R, c - R, c + R, c + R], fill=tuple(int(v * 255) for v in fundo) + (255,))
    if aro:
        d.ellipse([c - R, c - R, c + R, c + R], outline=tuple(int(v * 255) for v in pas) + (255,), width=int(S * 0.025))
    r_meio = R * 0.15
    r_ini, r_fim = R * 0.22, R * 0.86
    cor_pa = tuple(int(v * 255) for v in pas) + (255,)
    for k in range(3):
        a0 = math.radians(-90 + k * 120 - 30)
        a1 = math.radians(-90 + k * 120 + 30)
        pontos = []
        for t in np.linspace(a0, a1, 40):
            pontos.append((c + r_fim * math.cos(t), c + r_fim * math.sin(t)))
        for t in np.linspace(a1, a0, 40):
            pontos.append((c + r_ini * math.cos(t), c + r_ini * math.sin(t)))
        d.polygon(pontos, fill=cor_pa)
    d.ellipse([c - r_meio, c - r_meio, c + r_meio, c + r_meio], fill=cor_pa)
    im = im.resize((tamanho, tamanho), Image.LANCZOS)
    return np.array(im, np.float32) / 255.0


# ------------------------------------------------------------------------------------------- o sangue escorrendo
def gotas(mascara, escala, semente=7, n=11):
    """As gotas que escorrem do texto: de pontos da borda de baixo das letras; cada uma com o comprimento final e a velocidade."""
    rng = np.random.default_rng(semente)
    h, w = mascara.shape
    fundos = []
    for x in range(w):
        ys = np.where(mascara[:, x])[0]
        if len(ys) and ys.max() >= 5:
            fundos.append((x, ys.max()))
    escolhidos = [fundos[i] for i in sorted(rng.choice(len(fundos), size=min(n, len(fundos)), replace=False))]
    return [{"x": x, "y": y, "fim": rng.uniform(1.5, 6.5) * escala, "atraso": rng.uniform(0, 0.35), "largura": rng.choice([0.5, 0.5, 1.0])}
            for x, y in escolhidos]


def desenha_gotas(img, origem, gs, escala, progresso, cor=(0.55, 0.02, 0.04)):
    """Pinta as gotas no quadro (RGBA float), com o progresso de 0 a 1 (a gota cresce e a ponta engrossa)."""
    H, W = img.shape[:2]
    ox, oy = origem
    for g in gs:
        p = np.clip((progresso - g["atraso"]) / (1 - g["atraso"]), 0, 1)
        p = 1 - (1 - p) ** 2.2
        comp = int(g["fim"] * p)
        if comp <= 0:
            continue
        lw = max(2, int(escala * g["largura"]))
        x0 = ox + int((g["x"] + 0.5) * escala - lw / 2)
        y0 = oy + int((g["y"] + 1) * escala)
        y1 = min(H, y0 + comp)
        if x0 < 0 or x0 + lw > W or y0 >= H:
            continue
        img[y0:y1, x0:x0 + lw, :3] = cor
        img[y0:y1, x0:x0 + lw, 3] = 1.0
        # a ponta: a gota mais larga e mais escura embaixo
        r = max(2, int(lw * 0.8))
        yb = y1
        xa, xb = max(0, x0 - r // 3), min(W, x0 + lw + r // 3)
        img[max(0, yb - r):min(H, yb + r // 2), xa:xb, :3] = (cor[0] * 0.8, cor[1], cor[2])
        img[max(0, yb - r):min(H, yb + r // 2), xa:xb, 3] = 1.0


# ------------------------------------------------------------------------------------------- compor
def cola(fundo, cima, x, y, opacidade=1.0):
    """Cola a imagem RGBA (float) 'cima' no 'fundo' RGB (float) com o canto em (x, y)."""
    H, W = fundo.shape[:2]
    h, w = cima.shape[:2]
    x0, y0 = max(0, x), max(0, y)
    x1, y1 = min(W, x + w), min(H, y + h)
    if x1 <= x0 or y1 <= y0:
        return
    c = cima[y0 - y:y1 - y, x0 - x:x1 - x]
    a = c[..., 3:4] * opacidade
    fundo[y0:y1, x0:x1] = fundo[y0:y1, x0:x1] * (1 - a) + c[..., :3] * a


def marca_do_dono(largura=1080, altura=1920, texto="@qlynnez_was_taken", escala=4, y=1478, opacidade=0.82):
    """O @ do dono em RGBA (o tamanho do vídeo), no meio, na parte de baixo, acima da legenda do Instagram."""
    t = texto_rgba(texto, escala, (0.92, 0.92, 0.90))
    img = np.zeros((altura, largura, 4), np.float32)
    x = (largura - t.shape[1]) // 2
    img[y:y + t.shape[0], x:x + t.shape[1]] = t
    img[..., 3] *= opacidade
    return img


def folha(saida):
    """A folha da fonte, da caveira e do título, para conferir."""
    W, H = 1080, 1920
    f = np.full((H, W, 3), 0.08, np.float32)
    y = 40
    for linha, esc, cor in (("ABCDEFGHIJKLMNOPQRSTUVWXYZ", 5, (1, 1, 1)), ("abcdefghijklmnopqrstuvwxyz", 5, (1, 1, 1)),
                            ("Disponível em breve na CurseForge", 5, (0.9, 0.9, 0.9)), ("@qlynnez_was_taken", 5, (0.9, 0.9, 0.9)),
                            ("Tudo gerado pelo próprio jogo", 5, (0.9, 0.9, 0.9))):
        t = texto_rgba(linha, esc, cor)
        cola(f, t, 30, y)
        y += t.shape[0] + 20
    tri = simbolo_radioativo(560)
    cola(f, tri, (W - 560) // 2, 520)
    cav = caveira_rgba(16, olho=(0.35, 1.0, 0.25))
    cola(f, cav, (W - cav.shape[1]) // 2, 800 - cav.shape[0] // 2 + 20)
    t1 = texto_rgba("MINECRAFT", 12, (0.95, 0.95, 0.93))
    cola(f, t1, (W - t1.shape[1]) // 2, 1130)
    t2 = texto_rgba("DEVILS DEN", 16, (0.70, 0.04, 0.06), sombra=(0.16, 0.0, 0.0))
    x2, y2 = (W - t2.shape[1]) // 2, 1250
    camada = np.zeros((H, W, 4), np.float32)
    camada[y2:y2 + t2.shape[0], x2:x2 + t2.shape[1]] = t2
    desenha_gotas(camada, (x2, y2), gotas(mascara_do_texto("DEVILS DEN"), 16), 16, 1.0)
    cola(f, camada, 0, 0)
    t3 = texto_rgba("Disponível em breve na CurseForge", 5, (0.92, 0.92, 0.9))
    cola(f, t3, (W - t3.shape[1]) // 2, 1430)
    m = marca_do_dono()
    cola(f, m, 0, 0)
    Image.fromarray((np.clip(f, 0, 1) * 255).astype(np.uint8)).save(saida)
    print("folha:", saida)


if __name__ == "__main__":
    if len(sys.argv) >= 3 and sys.argv[1] == "folha":
        folha(sys.argv[2])
    elif len(sys.argv) >= 3 and sys.argv[1] == "marca":
        Image.fromarray((np.clip(marca_do_dono(), 0, 1) * 255).astype(np.uint8), "RGBA").save(sys.argv[2])
        print("marca:", sys.argv[2])
    else:
        print(__doc__)
