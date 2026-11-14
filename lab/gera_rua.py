# -*- coding: utf-8 -*-
"""GERA OS BLOCOS DA RUA, DO METRO E DO AEROPORTO DA DECORACAO PARTE 3 (a frente 1R, 18/10/2026; mod Ruinas; proposta do agente): as
texturas 16 x 16 (por codigo), os modelos de bloco e de item, os blockstates, o loot, os nomes (pt_br e en_us) e a tag da picareta de:
- o HIDRANTE de coluna (vermelho ou prata; inteiro, desbotado, sem as tampas, torto, arrancado; a ferrugem de 1 a 3);
- o ORELHAO de concha (dois blocos; as 4 cores; o fone pendurado, sem o fone, sem o aparelho, rachado, torto, caido);
- o PAINEL DE ANUNCIO do metro (3 x 2 blocos, 12 imagens SEM NENHUMA LETRA; desbotado, rasgado, sem o cartaz, trincado);
- o NUMERO NA PAREDE (os algarismos de 0 a 9, branco ou amarelo com o contorno escuro; desbotado, meio apagado);
- a ESTEIRA DE RESTITUICAO (a reta e a curva; a placa levantada, o vao, a mala esquecida);
- o MAPA DO METRO, a faixa da linha (um bloco por estacao: a cor, o trecho, a marca; desbotado, riscado, trincado, o ladrilho faltando).
Nenhuma letra em nenhuma textura (a regra do dono: so os numeros e o STOP). Os arquivos novos levam o id ou o prefixo rua_.

*** AS CONVENCOES (as do lab/gera_policia.py) ***
- O desenho olha para o norte (a frente em z = 0); a facing gira o modelo em y = 90 a cada quarto de volta.
- As UV sao as automaticas do jogo (sem "uv"), menos as faces da frente dos paineis (a textura inteira).
- O painel e o mapa sao cubos inteiros: a camada de cima (o rasgado, o trincado, o riscado) e um plano 0,02 px na frente da face (o jogo
  acende pela vizinha: o cubo tem a colisao inteira).
- A conferencia do fim reprova o estado sem modelo e o modelo ou a textura citada que nao existe.

    python lab/gera_rua.py
"""
import json
import os
import zlib

import numpy as np
from PIL import Image

import uv_no_quadro

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DESTINO = os.path.join(RAIZ, "mods", "ruinas", "src", "main", "resources")
ASSETS = os.path.join(DESTINO, "assets", "devilsden_ruinas")
TEXTURAS = os.path.join(ASSETS, "textures", "block")
LOOT = os.path.join(DESTINO, "data", "devilsden_ruinas", "loot_tables", "blocks")
TAG_PICARETA = os.path.join(DESTINO, "data", "minecraft", "tags", "blocks", "mineable", "pickaxe.json")
NS = "devilsden_ruinas:"
FACINGS = {"north": 0, "east": 90, "south": 180, "west": 270}
NOMES = {
    "hidrante_de_coluna": ("Hidrante de Coluna", "Fire Hydrant"),
    "orelhao": ("Orelhão", "Public Phone Booth"),
    "painel_de_anuncio": ("Painel de Anúncio", "Advertising Panel"),
    "numero_na_parede": ("Número na Parede", "Painted Number"),
    "esteira_de_restituicao": ("Esteira de Restituição", "Baggage Carousel"),
    "mapa_do_metro": ("Mapa do Metrô", "Subway Line Map"),
}
ESCRITOS = []
TEXTURAS_ESCRITAS = []
PALIDO = np.array((228, 224, 210), float)
CORES_DAS_LINHAS = [(200, 42, 40), (42, 84, 190), (40, 150, 72), (232, 190, 42)]


def escrever(pasta, nome, obj):
    # a autoauditoria final da decoracao parte 3 (13/11/2026): a UV de fora do quadro le o vizinho no atlas (o roxo e preto); o modelo sai
    # com a UV explicita nas faces de fora e e' recusado se ainda sobrar uma (docs/aprendizados/a-uv-fora-do-quadro-le-o-vizinho.md)
    uv_no_quadro.no_escritor(nome, obj)
    os.makedirs(pasta, exist_ok=True)
    with open(os.path.join(pasta, nome + ".json"), "w", encoding="utf-8", newline="\n") as f:
        json.dump(obj, f, indent=1, ensure_ascii=False)
        f.write("\n")
    ESCRITOS.append(nome)


def tex(nome):
    return NS + "block/" + nome


def rng(nome):
    return np.random.default_rng(zlib.crc32(("rua3/" + nome).encode("utf-8")))


def salvar(arr, nome):
    os.makedirs(TEXTURAS, exist_ok=True)
    a = np.clip(arr, 0, 255).astype(np.uint8)
    if a.shape[2] == 3:
        a = np.concatenate([a, np.full((16, 16, 1), 255, np.uint8)], axis=2)
    Image.fromarray(a, "RGBA").save(os.path.join(TEXTURAS, nome + ".png"), optimize=True)
    TEXTURAS_ESCRITAS.append(nome)


def chapada(nome, cor, grao=10, manchas=0.10, poeira=(150, 140, 120), escuro=0.0, h=16, w=16):
    """Uma cor com o grao, as manchas de poeira e o escurecido de baixo (o envelhecido): RGB float."""
    r = rng(nome)
    c = np.array(cor, float)
    g = (r.random((h, w, 1)) - 0.5) * grao
    p = r.random((h, w, 1)) * manchas
    t = (c + g) * (1 - p) + np.array(poeira, float) * p
    t = t * (1 - escuro * (np.arange(h).reshape(h, 1, 1) / (h - 1)))
    return t


def desbotar(t, quanto=0.45, nome="d"):
    r = rng("desbotar/" + nome)
    q = quanto + (r.random(t.shape[:2] + (1,)) - 0.5) * 0.12
    return t * (1 - q) + PALIDO * q


def ferrugem(t, grau, nome):
    """As manchas de ferrugem de 1 a 3 (a dos veiculos: o 2 contem o 1), de baixo para cima."""
    r = rng("ferrugem/" + nome)
    n = {1: 7, 2: 18, 3: 36}[grau]
    for _ in range(n):
        x, y = int(r.integers(0, 16)), int(r.integers(4, 16) if r.random() < 0.7 else r.integers(0, 16))
        t[y, x, :3] = (118, 70, 40) if r.random() < 0.6 else (92, 52, 30)
        if grau >= 2 and y + 1 < 16 and r.random() < 0.5:
            t[y + 1, x, :3] = (104, 62, 36)
    if grau == 3:
        for x in range(16):
            if r.random() < 0.7:
                t[15, x, :3] = (96, 56, 32)
    return t


# ================================================================================================= os desenhos (sem letra)
def canvas(w, h, cor):
    return np.zeros((h, w, 3), float) + np.array(cor, float)


def ret(c, x0, y0, x1, y1, cor):
    h, w = c.shape[:2]
    x0, x1 = max(0, int(round(x0))), min(w, int(round(x1)))
    y0, y1 = max(0, int(round(y0))), min(h, int(round(y1)))
    if x1 > x0 and y1 > y0:
        c[y0:y1, x0:x1] = cor


def elipse(c, cx, cy, rx, ry, cor):
    h, w = c.shape[:2]
    yy, xx = np.mgrid[0:h, 0:w]
    m = ((xx + 0.5 - cx) / rx) ** 2 + ((yy + 0.5 - cy) / ry) ** 2 <= 1
    c[m] = cor
    return m


def degrade(c, cima, baixo, y0=0, y1=None):
    h = c.shape[0]
    y1 = h if y1 is None else y1
    for y in range(y0, y1):
        f = (y - y0) / max(1, y1 - y0 - 1)
        c[y, :] = np.array(cima, float) * (1 - f) + np.array(baixo, float) * f


def img_refrigerante(w, h, r):
    """A garrafa escura com a onda branca no fundo vermelho (o dono, a resposta 12: fica, sem o nome)."""
    c = canvas(w, h, (176, 26, 32))
    for x in range(w):
        y = h * 0.62 + np.sin(x / w * 2 * np.pi * 1.2 + 0.6) * h * 0.09
        for k in range(int(h * 0.12)):
            yy = int(y + k)
            if 0 <= yy < h:
                c[yy, x] = (236, 232, 226) if k < h * 0.08 else (196, 70, 70)
    bx = w * (0.30 if w > h else 0.5)
    elipse(c, bx, h * 0.62, w * 0.075 if w > h else w * 0.2, h * 0.24, (46, 22, 18))
    ret(c, bx - w * (0.035 if w > h else 0.09), h * 0.16, bx + w * (0.035 if w > h else 0.09), h * 0.5, (46, 22, 18))
    ret(c, bx - w * (0.03 if w > h else 0.08), h * 0.1, bx + w * (0.03 if w > h else 0.08), h * 0.16, (150, 150, 146))
    ret(c, bx - w * 0.012, h * 0.3, bx, h * 0.8, (96, 56, 46))
    for _ in range(int(w * h / 80)):
        x, y = r.integers(0, w), r.integers(0, h)
        if c[y, x, 0] > 150 and c[y, x, 1] < 90:
            c[y, x] = (230, 120, 120)
    return c


def img_praia(w, h, r):
    c = canvas(w, h, (0, 0, 0))
    degrade(c, (96, 168, 220), (236, 176, 120), 0, int(h * 0.55))
    degrade(c, (36, 110, 170), (60, 150, 190), int(h * 0.55), int(h * 0.78))
    degrade(c, (226, 204, 150), (206, 180, 130), int(h * 0.78), h)
    elipse(c, w * 0.75, h * 0.28, h * 0.13, h * 0.13, (250, 222, 90))
    for k in range(int(h * 0.7)):
        x = int(w * 0.2 + np.sin(k / h * 2.4) * w * 0.05)
        y = h - 1 - k
        ret(c, x, y, x + 2, y + 1, (110, 76, 46))
    tx, ty = w * 0.2 + np.sin(0.7 * 2.4 / 1.0) * 0, h * 0.3
    for a in np.linspace(0, 2 * np.pi, 7, endpoint=False):
        for k in range(int(h * 0.22)):
            x = int(w * 0.2 + np.cos(a) * k * 1.3)
            y = int(ty + np.sin(a) * k * 0.6 + (k / 4) ** 1.4 * 0.5)
            if 0 <= x < w and 0 <= y < h:
                c[y, x] = (44, 120, 60)
    return c


def img_carro(w, h, r):
    c = canvas(w, h, (0, 0, 0))
    degrade(c, (150, 170, 190), (210, 214, 218), 0, int(h * 0.7))
    ret(c, 0, h * 0.7, w, h, (70, 72, 76))
    ret(c, 0, h * 0.84, w, h * 0.87, (226, 220, 200))
    cx = w * 0.55
    cw = min(w * 0.7, h * 1.3)
    ret(c, cx - cw / 2, h * 0.5, cx + cw / 2, h * 0.72, (34, 74, 156))
    ret(c, cx - cw * 0.28, h * 0.36, cx + cw * 0.22, h * 0.52, (34, 74, 156))
    ret(c, cx - cw * 0.24, h * 0.39, cx + cw * 0.18, h * 0.5, (176, 200, 220))
    ret(c, cx - cw * 0.04, h * 0.39, cx - cw * 0.02, h * 0.5, (34, 74, 156))
    for k in (-0.3, 0.3):
        elipse(c, cx + cw * k, h * 0.72, cw * 0.09, cw * 0.09, (24, 24, 26))
        elipse(c, cx + cw * k, h * 0.72, cw * 0.04, cw * 0.04, (150, 150, 150))
    ret(c, cx + cw / 2 - 2, h * 0.55, cx + cw / 2, h * 0.6, (240, 230, 160))
    return c


def img_celular(w, h, r):
    c = canvas(w, h, (16, 22, 52))
    yy, xx = np.mgrid[0:h, 0:w]
    g = np.exp(-(((xx - w * 0.62) / (w * 0.35)) ** 2 + ((yy - h * 0.5) / (h * 0.5)) ** 2))
    c += g[..., None] * np.array((40, 90, 150))
    px, pw = w * 0.62, max(6, min(w * 0.22, h * 0.45))
    ret(c, px - pw / 2, h * 0.1, px + pw / 2, h * 0.9, (20, 20, 24))
    ret(c, px - pw / 2 + 1, h * 0.16, px + pw / 2 - 1, h * 0.8, (110, 200, 236))
    degrade(c[int(h * 0.16):int(h * 0.8), int(px - pw / 2 + 1):int(px + pw / 2 - 1)], (150, 220, 246), (60, 130, 210))
    ret(c, px - 1, h * 0.83, px + 1, h * 0.86, (90, 90, 96))
    for k in range(4):
        x = int(w * 0.12 + k * w * 0.06)
        ret(c, x, h * 0.3 + k * 2, x + 1, h * 0.7 - k * 2, (60, 110, 180))
    return c


def img_perfume(w, h, r):
    c = canvas(w, h, (0, 0, 0))
    degrade(c, (120, 40, 110), (210, 120, 170))
    bx = w * 0.5
    bw = max(5, min(w * 0.25, h * 0.45))
    ret(c, bx - bw / 2, h * 0.42, bx + bw / 2, h * 0.86, (236, 190, 214))
    ret(c, bx - bw / 2 + 1, h * 0.46, bx - bw / 2 + 2, h * 0.82, (250, 236, 244))
    ret(c, bx - bw * 0.15, h * 0.32, bx + bw * 0.15, h * 0.42, (230, 196, 120))
    ret(c, bx - bw * 0.3, h * 0.22, bx + bw * 0.3, h * 0.32, (196, 160, 80))
    for _ in range(max(4, w // 6)):
        x, y = int(r.integers(1, w - 1)), int(r.integers(1, h - 1))
        if abs(x - bx) > bw:
            c[y, x] = (250, 236, 250)
            c[y, x - 1] = c[y, x + 1] = (220, 170, 210)
    return c


def img_hamburguer(w, h, r):
    c = canvas(w, h, (240, 196, 50))
    bx = w * (0.38 if w > h else 0.5)
    bw = min(w * 0.42, h * 0.95) / 2
    elipse(c, bx, h * 0.42, bw, h * 0.2, (196, 120, 50))
    ret(c, bx - bw, h * 0.42, bx + bw, h * 0.5, (196, 120, 50))
    ret(c, bx - bw - 1, h * 0.5, bx + bw + 1, h * 0.56, (90, 160, 50))
    ret(c, bx - bw, h * 0.56, bx + bw, h * 0.68, (90, 50, 30))
    ret(c, bx - bw, h * 0.68, bx + bw, h * 0.78, (210, 140, 66))
    for _ in range(6):
        x, y = bx + (r.random() - 0.5) * bw * 1.4, h * (0.3 + r.random() * 0.1)
        ret(c, x, y, x + 1, y + 1, (246, 226, 170))
    if w > h:
        fx = w * 0.78
        for k in range(5):
            ret(c, fx - 5 + k * 2.2, h * 0.3 - (k % 2) * 2, fx - 4 + k * 2.2, h * 0.6, (248, 220, 90))
        ret(c, fx - 6, h * 0.55, fx + 6, h * 0.86, (200, 36, 36))
    return c


def img_cerveja(w, h, r):
    c = canvas(w, h, (30, 92, 50))
    for _ in range(w * h // 40):
        x, y = int(r.integers(0, w)), int(r.integers(0, h))
        elipse(c, x, y, 1.6, 1.6, (60, 130, 76))
    gx = w * (0.4 if w > h else 0.5)
    gw = max(5, min(w * 0.18, h * 0.42))
    ret(c, gx - gw / 2, h * 0.3, gx + gw / 2, h * 0.88, (224, 156, 40))
    ret(c, gx - gw / 2, h * 0.2, gx + gw / 2, h * 0.32, (246, 240, 226))
    ret(c, gx - gw / 2 + 1, h * 0.36, gx - gw / 2 + 2, h * 0.84, (246, 196, 96))
    if w > h:
        bx = w * 0.66
        ret(c, bx - 3, h * 0.36, bx + 3, h * 0.9, (60, 40, 22))
        ret(c, bx - 1.5, h * 0.12, bx + 1.5, h * 0.36, (60, 40, 22))
        ret(c, bx - 3, h * 0.55, bx + 3, h * 0.7, (200, 190, 150))
    return c


def img_relogio(w, h, r):
    c = canvas(w, h, (14, 14, 16))
    cx = w * (0.62 if w > h else 0.5)
    rr = min(w, h) * 0.3
    ret(c, cx - rr * 0.55, 0, cx + rr * 0.55, h, (96, 62, 36))
    elipse(c, cx, h * 0.5, rr + 1.5, rr + 1.5, (206, 170, 80))
    elipse(c, cx, h * 0.5, rr, rr, (236, 232, 222))
    for a in np.linspace(0, 2 * np.pi, 12, endpoint=False):
        x, y = int(cx + np.cos(a) * rr * 0.8), int(h * 0.5 + np.sin(a) * rr * 0.8)
        c[y, x] = (60, 60, 60)
    for k in range(int(rr * 0.75)):
        c[int(h * 0.5 - k), int(cx)] = (30, 30, 30)
    for k in range(int(rr * 0.55)):
        c[int(h * 0.5), int(cx + k)] = (30, 30, 30)
    if w > h:
        ret(c, w * 0.1, h * 0.45, w * 0.3, h * 0.55, (206, 170, 80))
    return c


def img_sorriso(w, h, r):
    c = canvas(w, h, (130, 196, 230))
    cx = w * (0.4 if w > h else 0.5)
    rx, ry = min(w * 0.3, h * 0.7), h * 0.28
    yy, xx = np.mgrid[0:h, 0:w]
    m = (((xx - cx) / rx) ** 2 + ((yy - h * 0.38) / ry) ** 2 <= 1) & (yy >= h * 0.4)
    c[m] = (196, 50, 60)
    m2 = (((xx - cx) / (rx * 0.82)) ** 2 + ((yy - h * 0.38) / (ry * 0.62)) ** 2 <= 1) & (yy >= h * 0.44)
    c[m2] = (246, 246, 240)
    for k in range(-3, 4):
        x = int(cx + k * rx * 0.24)
        if 0 <= x < w:
            c[int(h * 0.44):int(h * 0.56), x] = (206, 210, 210)
    if w > h:
        for k in range(14):
            x, y = int(w * 0.66 + k), int(h * 0.82 - k * 0.9)
            ret(c, x, y, x + 2, y + 2, (246, 246, 246))
        ret(c, w * 0.88, h * 0.1, w * 0.94, h * 0.26, (40, 110, 200))
    return c


def img_tenis(w, h, r):
    c = canvas(w, h, (236, 120, 40))
    sx = w * (0.18 if w > h else 0.06)
    sw = w * (0.64 if w > h else 0.88)
    ret(c, sx, h * 0.66, sx + sw, h * 0.76, (246, 246, 240))
    ret(c, sx + sw * 0.05, h * 0.42, sx + sw * 0.75, h * 0.66, (40, 70, 160))
    ret(c, sx + sw * 0.5, h * 0.52, sx + sw, h * 0.66, (40, 70, 160))
    ret(c, sx + sw * 0.08, h * 0.3, sx + sw * 0.3, h * 0.44, (40, 70, 160))
    for k in range(int(sw * 0.6)):
        x = int(sx + sw * 0.18 + k)
        y = int(h * 0.6 - np.sin(k / (sw * 0.6) * np.pi) * h * 0.1)
        if 0 <= x < w:
            c[y, x] = (246, 246, 240)
    for k in range(3):
        ret(c, sx + sw * (0.22 + k * 0.08), h * 0.44, sx + sw * (0.22 + k * 0.08) + 1, h * 0.5, (236, 236, 230))
    return c


def img_cartao(w, h, r):
    c = canvas(w, h, (30, 130, 136))
    cx = w * (0.42 if w > h else 0.5)
    cw2 = min(w * 0.3, h * 0.7)
    ret(c, cx - cw2, h * 0.24, cx + cw2, h * 0.78, (226, 196, 90))
    ret(c, cx - cw2, h * 0.34, cx + cw2, h * 0.42, (60, 50, 30))
    ret(c, cx - cw2 * 0.8, h * 0.5, cx - cw2 * 0.4, h * 0.64, (196, 176, 120))
    ret(c, cx - cw2 * 0.78, h * 0.55, cx - cw2 * 0.42, h * 0.57, (150, 130, 80))
    ret(c, cx, h * 0.68, cx + cw2 * 0.7, h * 0.7, (170, 140, 60))
    if w > h:
        for k in range(4):
            elipse(c, w * 0.8, h * (0.78 - k * 0.09), w * 0.06, h * 0.06, (200, 170, 60) if k % 2 else (220, 190, 80))
    return c


def img_cinema(w, h, r):
    c = canvas(w, h, (86, 16, 22))
    yy, xx = np.mgrid[0:h, 0:w]
    feixe = np.abs(xx - w * 0.5) < (yy + 1) * (w / h) * 0.32
    c[feixe] = c[feixe] * 0.6 + np.array((236, 206, 170)) * 0.4
    elipse(c, w * 0.5, h * 0.38, h * 0.07, h * 0.08, (16, 10, 12))
    ret(c, w * 0.5 - h * 0.1, h * 0.46, w * 0.5 + h * 0.1, h * 0.76, (16, 10, 12))
    ret(c, w * 0.5 - h * 0.08, h * 0.76, w * 0.5 - h * 0.01, h * 0.88, (16, 10, 12))
    ret(c, w * 0.5 + h * 0.01, h * 0.76, w * 0.5 + h * 0.08, h * 0.88, (16, 10, 12))
    ret(c, 0, h * 0.9, w, h, (20, 20, 20))
    for x in range(1, w, 4):
        ret(c, x, h * 0.92, x + 2, h * 0.97, (220, 220, 210))
    return c


IMAGENS = [img_refrigerante, img_praia, img_carro, img_celular, img_perfume, img_hamburguer, img_cerveja, img_relogio, img_sorriso,
           img_tenis, img_cartao, img_cinema]
IMAGENS_NOMES = ["refrigerante", "praia", "carro", "celular", "perfume", "hamburguer", "cerveja", "relogio", "sorriso", "tenis", "cartao",
                 "cinema"]


def moldura(c):
    """A moldura de aluminio de 1 px em volta do painel inteiro e a sombra de dentro."""
    c[0, :] = c[-1, :] = (118, 120, 122)
    c[:, 0] = c[:, -1] = (118, 120, 122)
    c[1, 1:-1] = c[1, 1:-1] * 0.8
    c[1:-1, 1] = c[1:-1, 1] * 0.85
    return c


def envelhecer(c, nome):
    """A poeira e a sujeira de baixo no cartaz (nada novo)."""
    r = rng("envelhecer/" + nome)
    h, w = c.shape[:2]
    p = r.random((h, w, 1)) * 0.10 + (np.arange(h).reshape(h, 1, 1) / h) * 0.08
    return c * (1 - p) + np.array((140, 130, 112)) * p


def cortar(c, col, lin, cols=3, lins=2):
    """O ladrilho 16 x 16 da coluna (de quem olha, da esquerda) e da linha (0 a de baixo)."""
    h = c.shape[0]
    y0 = h - 16 * (lin + 1)
    return c[y0:y0 + 16, col * 16:col * 16 + 16].copy()


def capa_rasgada(k):
    r = rng("rasgado/%d" % k)
    t = np.zeros((16, 16, 4), float)
    for _ in range(2 + k):
        x0 = int(r.integers(0, 14))
        largura = int(r.integers(2, 6))
        fundo = int(r.integers(5, 16))
        antigo = [(204, 184, 150), (170, 190, 204), (210, 172, 170), (190, 200, 160)][int(r.integers(0, 4))]
        for x in range(x0, min(16, x0 + largura)):
            fim = fundo + int(r.integers(-2, 3))
            for y in range(0, max(0, min(16, fim))):
                t[y, x, :3] = np.array(antigo) + (r.random() - 0.5) * 18
                t[y, x, 3] = 255
            if 0 <= fim < 16:
                t[fim, x, :3] = (236, 232, 220)
                t[fim, x, 3] = 255
        for y in range(0, max(0, min(16, fundo))):
            for x in (x0 - 1, x0 + largura):
                if 0 <= x < 16 and t[y, x, 3] == 0 and r.random() < 0.6:
                    t[y, x, :3] = (236, 232, 220)
                    t[y, x, 3] = 255
    return t


def capa_trincada(k):
    r = rng("trincado/%d" % k)
    t = np.zeros((16, 16, 4), float)
    cx, cy = int(r.integers(3, 13)), int(r.integers(3, 13))
    for _ in range(5 + k):
        x, y = float(cx), float(cy)
        a = r.random() * 2 * np.pi
        for _ in range(int(r.integers(5, 14))):
            xi, yi = int(round(x)), int(round(y))
            if not (0 <= xi < 16 and 0 <= yi < 16):
                break
            t[yi, xi, :3] = (214, 220, 224) if r.random() < 0.7 else (150, 156, 160)
            t[yi, xi, 3] = 255
            a += (r.random() - 0.5) * 0.9
            x += np.cos(a)
            y += np.sin(a)
    t[cy, cx, :3] = (240, 244, 246)
    t[cy, cx, 3] = 255
    return t


def capa_riscada(k):
    r = rng("riscado/%d" % k)
    t = np.zeros((16, 16, 4), float)
    for _ in range(3 + k):
        x, y = r.random() * 16, r.random() * 16
        dx, dy = r.random() - 0.5, r.random() - 0.5
        n = np.hypot(dx, dy) + 1e-9
        for _ in range(int(r.integers(4, 12))):
            xi, yi = int(x), int(y)
            if 0 <= xi < 16 and 0 <= yi < 16:
                t[yi, xi, :3] = (238, 236, 228)
                t[yi, xi, 3] = 255
            x += dx / n
            y += dy / n
    return t


def sem_cartaz(peca):
    """O fundo do painel sem o cartaz: a chapa clara, as marcas da cola, os grampos e a moldura nas bordas de fora."""
    r = rng("sem_cartaz/%d" % peca)
    t = chapada("sem_cartaz/%d" % peca, (176, 172, 162), 12, 0.15)
    for _ in range(4):
        y = int(r.integers(0, 16))
        for x in range(16):
            if r.random() < 0.7:
                t[y, x] = t[y, x] * 0.86 + np.array((150, 136, 96)) * 0.14
    for _ in range(3):
        t[int(r.integers(1, 15)), int(r.integers(1, 15))] = (60, 60, 62)
    col, lin = peca % 3, peca // 3
    if col == 0:
        t[:, 0] = (118, 120, 122)
    if col == 2:
        t[:, 15] = (118, 120, 122)
    if lin == 0:
        t[15, :] = (118, 120, 122)
    if lin == 1:
        t[0, :] = (118, 120, 122)
    return t


def texturas_do_painel():
    for i, f in enumerate(IMAGENS):
        c = f(48, 32, rng("img/%d" % i))
        c = envelhecer(c, "painel/%d" % i)
        c = moldura(c)
        for peca in range(6):
            t = cortar(c, peca % 3, peca // 3)
            salvar(t, "rua_anuncio_%d_%d" % (i, peca))
            salvar(desbotar(t, nome="anuncio/%d/%d" % (i, peca)), "rua_anuncio_%d_%d_desbotado" % (i, peca))
    for peca in range(6):
        salvar(sem_cartaz(peca), "rua_anuncio_sem_cartaz_%d" % peca)
    for k in range(3):
        salvar(capa_rasgada(k), "rua_capa_rasgada_%d" % k)
        salvar(capa_trincada(k), "rua_capa_trincada_%d" % k)
    for k in range(2):
        salvar(capa_riscada(k), "rua_capa_riscada_%d" % k)
    salvar(chapada("painel_fundo", (126, 128, 130), 10, 0.12), "rua_painel_fundo")


# ----------------------------------------------------------------------------------------------- o mapa do metro
def ladrilho_do_mapa(cor, trecho, marca, nome):
    t = chapada("mapa/" + nome, (226, 222, 210), 6, 0.06)
    t[0:2, :] = (64, 64, 70)
    t[14:16, :] = (64, 64, 70)
    if trecho > 0:
        x0, x1 = {1: (0, 16), 2: (7, 16), 3: (0, 9)}[trecho]
        t[6:10, x0:x1] = np.array(CORES_DAS_LINHAS[cor], float)
        if trecho in (2, 3):
            xs = 7 if trecho == 2 else 8
            t[5:11, xs] = np.array(CORES_DAS_LINHAS[cor], float) * 0.8
    yy, xx = np.mgrid[0:16, 0:16]
    d = np.hypot(xx - 7.5, yy - 7.5)
    if marca in (1, 3):
        t[d <= 3.2] = (40, 40, 44)
        t[d <= 2.2] = (246, 246, 240)
    if marca in (2, 4):
        t[d <= 4.2] = (24, 24, 26)
        t[d <= 2.4] = (246, 246, 240)
    if marca in (3, 4):
        # o voce esta aqui: o alfinete escuro em cima da linha, de ponta para baixo (sem letra)
        for y in range(2, 5):
            larg = 4 - y
            t[y, 7 - larg:9 + larg] = (190, 30, 34)
        t[d <= 1.2] = (190, 30, 34)
    return t


def texturas_do_mapa():
    salvar(ladrilho_do_mapa(0, 0, 0, "vazio"), "rua_mapa_vazio")
    salvar(desbotar(ladrilho_do_mapa(0, 0, 0, "vazio"), nome="mapa_vazio"), "rua_mapa_vazio_desbotado")
    for cor in range(4):
        for trecho, marca in combinacoes_do_mapa():
            nome = "rua_mapa_%d_%d_%d" % (cor, trecho, marca)
            t = ladrilho_do_mapa(cor, trecho, marca, nome)
            salvar(t, nome)
            salvar(desbotar(t, nome=nome), nome + "_desbotado")
    t = chapada("mapa_faltando", (86, 88, 92), 10, 0.14)
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        t[y, x] = (30, 30, 32)
    r = rng("mapa_faltando")
    for _ in range(10):
        t[int(r.integers(0, 16)), int(r.integers(0, 16))] = (118, 72, 42)
    salvar(t, "rua_mapa_faltando")


def combinacoes_do_mapa():
    """As do trecho e da marca que existem (o vazio a parte): a linha passando com qualquer marca, o comeco e o fim com estacao."""
    for marca in range(5):
        yield 1, marca
    for trecho in (2, 3):
        for marca in range(1, 5):
            yield trecho, marca


# --------------------------------------------------------------------------------------------- o numero na parede
DIGITOS = {
    0: [".##.", "#..#", "#..#", "#..#", "#..#", ".##."],
    1: [".#..", "##..", ".#..", ".#..", ".#..", "###."],
    2: [".##.", "#..#", "...#", "..#.", ".#..", "####"],
    3: ["###.", "...#", ".##.", "...#", "...#", "###."],
    4: ["#..#", "#..#", "####", "...#", "...#", "...#"],
    5: ["####", "#...", "###.", "...#", "...#", "###."],
    6: [".##.", "#...", "###.", "#..#", "#..#", ".##."],
    7: ["####", "...#", "..#.", ".#..", ".#..", ".#.."],
    8: [".##.", "#..#", ".##.", "#..#", "#..#", ".##."],
    9: [".##.", "#..#", "#..#", ".###", "...#", ".##."],
}


def textura_do_numero(digito, amarelo, estado):
    m = np.zeros((16, 16), bool)
    for y, linha in enumerate(DIGITOS[digito]):
        for x, ch in enumerate(linha):
            if ch == "#":
                m[2 + 2 * y:4 + 2 * y, 4 + 2 * x:6 + 2 * x] = True
    borda = np.zeros_like(m)
    for dy in (-1, 0, 1):
        for dx in (-1, 0, 1):
            borda |= np.roll(np.roll(m, dy, 0), dx, 1)
    borda &= ~m
    cor = np.array((232, 190, 44) if amarelo else (236, 234, 226), float)
    t = np.zeros((16, 16, 4), float)
    r = rng("numero/%d/%d/%d" % (digito, amarelo, estado))
    t[borda, :3] = (36, 36, 38)
    t[borda, 3] = 255
    t[m, :3] = cor
    t[m, 3] = 255
    t[m, :3] += (r.random((m.sum(), 1)) - 0.5) * 16
    if estado >= 1:
        t[..., :3] = t[..., :3] * 0.62 + np.array((150, 148, 140)) * 0.38
        apaga = r.random((16, 16)) < (0.1 if estado == 1 else 0.0)
        t[apaga & (m | borda), 3] = 0
    if estado == 2:
        yy, xx = np.mgrid[0:16, 0:16]
        cx, cy = r.integers(4, 12), r.integers(3, 13)
        mancha = np.hypot(xx - cx, (yy - cy) * 0.8) < 3.0 + r.random() * 1.5
        mancha |= r.random((16, 16)) < 0.12
        t[mancha & (m | borda), 3] = 0
    return t


# ----------------------------------------------------------------------------------------------------- o resto
def texturas_do_resto():
    for prata in (False, True):
        for desb in (False, True):
            for f in (1, 2, 3):
                base = (178, 180, 184) if prata else (172, 38, 32)
                t = chapada("hidrante/%d/%d/%d" % (prata, desb, f), base, 12, 0.06)
                for x in range(16):
                    t[:, x] = t[:, x] * (0.82 + 0.3 * np.sin(x / 15 * np.pi))
                if desb:
                    t = desbotar(t, 0.4, "hidrante/%d/%d" % (prata, f))
                t = ferrugem(np.concatenate([t, np.full((16, 16, 1), 255.0)], axis=2), f, "hidrante/%d/%d/%d" % (prata, desb, f))
                salvar(t, "rua_hidrante_%s%s_%d" % ("prata" if prata else "vermelho", "_desbotado" if desb else "", f))
    t = chapada("hidrante_corrente", (58, 58, 60), 16, 0.05)
    salvar(t, "rua_hidrante_corrente")
    t = chapada("hidrante_toco", (96, 70, 56), 30, 0.2)
    r = rng("hidrante_toco")
    for _ in range(30):
        t[int(r.integers(0, 16)), int(r.integers(0, 16))] = (40, 34, 30)
    salvar(t, "rua_hidrante_toco")
    # o orelhao: a concha de fibra nas 4 cores (a sujeira de baixo), a rachada com o furo, o poste, o aparelho, os parafusos, o fone
    cores = [(226, 112, 36), (40, 96, 176), (52, 140, 72), (230, 186, 46)]
    for k, cor in enumerate(cores):
        t = chapada("orelhao/%d" % k, cor, 10, 0.08, escuro=0.15)
        salvar(t, "rua_orelhao_concha_%d" % k)
        t = t.copy()
        r = rng("orelhao_rachada/%d" % k)
        x, y = 8.0, 6.0
        for _ in range(26):
            xi, yi = int(x) % 16, int(y) % 16
            t[yi, xi] = (60, 46, 36)
            x += r.random() * 2 - 0.8
            y += r.random() * 2 - 1
        yy, xx = np.mgrid[0:16, 0:16]
        t[np.hypot(xx - 11, yy - 10) < 2.2] = (24, 22, 22)
        salvar(t, "rua_orelhao_concha_%d_rachada" % k)
    salvar(chapada("orelhao_poste", (150, 154, 156), 12, 0.1), "rua_orelhao_poste")
    t = chapada("orelhao_aparelho", (60, 62, 66), 8, 0.05)
    for i in range(3):
        for j in range(4):
            t[8 + 2 * j, 5 + 2 * i] = (176, 178, 176)
    t[3, 4:12] = (24, 24, 26)
    t[2:5, 11] = (100, 102, 104)
    salvar(t, "rua_orelhao_aparelho")
    t = chapada("orelhao_parafusos", (80, 82, 84), 10, 0.1)
    for x, y in ((4, 4), (11, 4), (4, 11), (11, 11)):
        t[y, x] = (186, 186, 180)
        t[y + 1, x] = (40, 40, 40)
    salvar(t, "rua_orelhao_parafusos")
    salvar(chapada("orelhao_fone", (30, 30, 32), 8, 0.04), "rua_orelhao_fone")
    # a esteira: a saia de inox, as placas de aço sobrepostas (a reta e a curva), o vao com a corrente e os roletes, a mala, a borracha
    t = chapada("esteira_saia", (168, 170, 172), 8, 0.1, escuro=0.2)
    r = rng("esteira_saia")
    for x in range(16):
        if r.random() < 0.4:
            t[:, x] = t[:, x] * 0.92
    salvar(t, "rua_esteira_saia")
    t = chapada("esteira_placas", (150, 154, 158), 10, 0.08)
    for y in range(16):
        if y % 4 == 3:
            t[y, :] = (60, 62, 64)
        elif y % 4 == 0:
            t[y, :] = t[y, :] * 1.12
    salvar(t, "rua_esteira_placas")
    t = chapada("esteira_curva", (150, 154, 158), 10, 0.08)
    yy, xx = np.mgrid[0:16, 0:16]
    ang = np.degrees(np.arctan2(yy - 15.5, xx - 15.5)) % 90
    t[(ang % 15) < 2.5] = (60, 62, 64)
    salvar(t, "rua_esteira_curva")
    t = chapada("esteira_vao", (36, 36, 38), 10, 0.05)
    for y in range(16):
        t[y, 7:9] = (110, 108, 104) if y % 3 else (70, 68, 66)
    for y in (2, 8, 14):
        t[y, 1:15] = (90, 92, 94)
    salvar(t, "rua_esteira_vao")
    t = chapada("esteira_mala", (40, 52, 84), 10, 0.06)
    for x in range(1, 16, 4):
        t[:, x] = t[:, x] * 1.2
    salvar(t, "rua_esteira_mala")
    salvar(chapada("esteira_borracha", (28, 28, 30), 6, 0.04), "rua_esteira_borracha")


# =================================================================================================== os modelos
def caixa(de, ate, textura, faces="nsewud", rot=None, cull=False):
    nomes = {"n": "north", "s": "south", "e": "east", "w": "west", "u": "up", "d": "down"}
    el = {"from": list(de), "to": list(ate), "faces": {}}
    for f in faces:
        face = {"texture": "#" + textura}
        if cull:
            face["cullface"] = nomes[f]
        el["faces"][nomes[f]] = face
    if rot:
        el["rotation"] = rot
    return el


def modelo(nome, texturas_, elementos, particula):
    t = dict(texturas_)
    t["particle"] = tex(particula)
    escrever(os.path.join(ASSETS, "models", "block"), nome, {"parent": "minecraft:block/block", "textures": t, "elements": elementos})


def item(nome, modelo_):
    escrever(os.path.join(ASSETS, "models", "item"), nome, {"parent": NS + "block/" + modelo_})


def loot(nome):
    escrever(LOOT, nome, {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [
        {"type": "minecraft:item", "name": NS + nome}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def variante(modelo_, y):
    v = {"model": NS + "block/" + modelo_}
    if y:
        v["y"] = y
    return v


def cubo_com_frente(nome, frente, fundo):
    """O cubo inteiro com a frente (o norte) na textura toda e o resto no fundo."""
    els = [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": {
        "north": {"texture": "#frente", "cullface": "north", "uv": [0, 0, 16, 16]},
        "south": {"texture": "#fundo", "cullface": "south"}, "east": {"texture": "#fundo", "cullface": "east"},
        "west": {"texture": "#fundo", "cullface": "west"}, "up": {"texture": "#fundo", "cullface": "up"},
        "down": {"texture": "#fundo", "cullface": "down"}}}]
    modelo(nome, {"frente": tex(frente), "fundo": tex(fundo)}, els, frente)


def capa(nome, textura):
    """A camada de cima: o plano 0,02 px na frente da face do norte (recortado)."""
    els = [{"from": [0, 0, -0.02], "to": [16, 16, -0.02], "faces": {"north": {"texture": "#capa", "cullface": "north", "uv": [0, 0, 16, 16]}}}]
    modelo(nome, {"capa": tex(textura)}, els, textura)


def modelos_do_painel():
    partes = []
    for i in range(12):
        for peca in range(6):
            cubo_com_frente("painel_de_anuncio_%d_%d" % (i, peca), "rua_anuncio_%d_%d" % (i, peca), "rua_painel_fundo")
            cubo_com_frente("painel_de_anuncio_%d_%d_desbotado" % (i, peca), "rua_anuncio_%d_%d_desbotado" % (i, peca), "rua_painel_fundo")
    for peca in range(6):
        cubo_com_frente("painel_de_anuncio_sem_cartaz_%d" % peca, "rua_anuncio_sem_cartaz_%d" % peca, "rua_painel_fundo")
    for k in range(3):
        capa("rua_capa_rasgada_%d" % k, "rua_capa_rasgada_%d" % k)
        capa("rua_capa_trincada_%d" % k, "rua_capa_trincada_%d" % k)
    for k in range(2):
        capa("rua_capa_riscada_%d" % k, "rua_capa_riscada_%d" % k)
    for f, y in FACINGS.items():
        for i in range(12):
            for peca in range(6):
                partes.append({"when": {"facing": f, "imagem": str(i), "peca": str(peca), "estado": "0|2|4"},
                               "apply": variante("painel_de_anuncio_%d_%d" % (i, peca), y)})
                partes.append({"when": {"facing": f, "imagem": str(i), "peca": str(peca), "estado": "1"},
                               "apply": variante("painel_de_anuncio_%d_%d_desbotado" % (i, peca), y)})
        for peca in range(6):
            partes.append({"when": {"facing": f, "peca": str(peca), "estado": "3"}, "apply": variante("painel_de_anuncio_sem_cartaz_%d" % peca, y)})
            partes.append({"when": {"facing": f, "peca": str(peca), "estado": "2"}, "apply": variante("rua_capa_rasgada_%d" % (peca % 3), y)})
            partes.append({"when": {"facing": f, "peca": str(peca), "estado": "4"}, "apply": variante("rua_capa_trincada_%d" % ((peca + 1) % 3), y)})
    escrever(os.path.join(ASSETS, "blockstates"), "painel_de_anuncio", {"multipart": partes})
    item("painel_de_anuncio", "painel_de_anuncio_0_4")


def modelos_do_mapa():
    cubo_com_frente("mapa_do_metro_vazio", "rua_mapa_vazio", "rua_painel_fundo")
    cubo_com_frente("mapa_do_metro_vazio_desbotado", "rua_mapa_vazio_desbotado", "rua_painel_fundo")
    cubo_com_frente("mapa_do_metro_faltando", "rua_mapa_faltando", "rua_painel_fundo")
    for cor in range(4):
        for trecho, marca in combinacoes_do_mapa():
            n = "%d_%d_%d" % (cor, trecho, marca)
            cubo_com_frente("mapa_do_metro_" + n, "rua_mapa_" + n, "rua_painel_fundo")
            cubo_com_frente("mapa_do_metro_" + n + "_desbotado", "rua_mapa_" + n + "_desbotado", "rua_painel_fundo")
    partes = []
    validas = list(combinacoes_do_mapa())
    for f, y in FACINGS.items():
        partes.append({"when": {"facing": f, "trecho": "0", "estado": "0|2|3"}, "apply": variante("mapa_do_metro_vazio", y)})
        partes.append({"when": {"facing": f, "trecho": "0", "estado": "1"}, "apply": variante("mapa_do_metro_vazio_desbotado", y)})
        # o comeco e o fim sem marca mostram a estacao (a ponta da linha e sempre estacao)
        for trecho in (2, 3):
            partes.append({"when": {"facing": f, "trecho": str(trecho), "marca": "0", "estado": "0|2|3"},
                           "apply": variante("mapa_do_metro_%s_%d_1" % ("{cor}", trecho), y)})
        for cor in range(4):
            for trecho, marca in validas:
                n = "%d_%d_%d" % (cor, trecho, marca)
                partes.append({"when": {"facing": f, "cor": str(cor), "trecho": str(trecho), "marca": str(marca), "estado": "0|2|3"},
                               "apply": variante("mapa_do_metro_" + n, y)})
                partes.append({"when": {"facing": f, "cor": str(cor), "trecho": str(trecho), "marca": str(marca), "estado": "1"},
                               "apply": variante("mapa_do_metro_" + n + "_desbotado", y)})
            for trecho in (2, 3):
                partes.append({"when": {"facing": f, "cor": str(cor), "trecho": str(trecho), "marca": "0", "estado": "1"},
                               "apply": variante("mapa_do_metro_%d_%d_1_desbotado" % (cor, trecho), y)})
        partes.append({"when": {"facing": f, "estado": "4"}, "apply": variante("mapa_do_metro_faltando", y)})
        partes.append({"when": {"facing": f, "estado": "2"}, "apply": variante("rua_capa_riscada_%d" % (y // 90 % 2), y)})
        partes.append({"when": {"facing": f, "estado": "3"}, "apply": variante("rua_capa_trincada_%d" % (y // 90 % 3), y)})
    # o comeco e o fim sem marca, por cor (o "{cor}" acima vira uma entrada por cor)
    final = []
    for p in partes:
        m = p["apply"]["model"]
        if "{cor}" in m:
            for cor in range(4):
                q = json.loads(json.dumps(p))
                q["when"]["cor"] = str(cor)
                q["apply"]["model"] = m.replace("{cor}", str(cor))
                final.append(q)
        else:
            final.append(p)
    escrever(os.path.join(ASSETS, "blockstates"), "mapa_do_metro", {"multipart": final})
    item("mapa_do_metro", "mapa_do_metro_1_1_3")


def modelos_do_numero():
    variantes = {}
    for d in range(10):
        for am in (False, True):
            for e in range(3):
                n = "numero_na_parede_%d_%s_%d" % (d, "amarelo" if am else "branco", e)
                salvar(textura_do_numero(d, am, e), "rua_numero_%d_%s_%d" % (d, "amarelo" if am else "branco", e))
                els = [{"from": [0, 0, 15.9], "to": [16, 16, 15.9], "faces": {"north": {"texture": "#n", "uv": [0, 0, 16, 16]}}}]
                modelo(n, {"n": tex("rua_numero_%d_%s_%d" % (d, "amarelo" if am else "branco", e))}, els,
                       "rua_numero_%d_%s_%d" % (d, "amarelo" if am else "branco", e))
                for f, y in FACINGS.items():
                    variantes["amarelo=%s,digito=%d,estado=%d,facing=%s" % ("true" if am else "false", d, e, f)] = variante(n, y)
    escrever(os.path.join(ASSETS, "blockstates"), "numero_na_parede", {"variants": variantes})
    escrever(os.path.join(ASSETS, "models", "item"), "numero_na_parede", {"parent": "minecraft:item/generated",
                                                                          "textures": {"layer0": tex("rua_numero_1_branco_0")}})


def elementos_do_hidrante(estado, corpo):
    """Os elementos do hidrante olhando para o norte (a boca grande na frente)."""
    de_pe = [
        caixa((4, 0, 4), (12, 1, 12), corpo),
        caixa((5, 1, 5), (11, 10, 11), corpo),
        caixa((4.5, 9, 4.5), (11.5, 10, 11.5), corpo),
        caixa((6, 10, 6), (10, 12, 10), corpo),
        caixa((7, 12, 7), (9, 13, 9), corpo),
    ]
    if estado == 2:
        bocas = [caixa((3, 4.5, 7), (5, 6.5, 9), corpo), caixa((11, 4.5, 7), (13, 6.5, 9), corpo),
                 caixa((6.5, 3.5, 3), (9.5, 6.5, 5), corpo), caixa((6.8, 3.8, 2.9), (9.2, 6.2, 3), "corrente", "n"),
                 caixa((2.5, 1.5, 7.5), (3, 4.5, 8), "corrente")]
    else:
        bocas = [caixa((2, 4, 6.5), (5, 7, 9.5), corpo), caixa((11, 4, 6.5), (14, 7, 9.5), corpo),
                 caixa((6, 3, 2), (10, 7, 5), corpo), caixa((6.5, 3.5, 1.5), (9.5, 6.5, 2), corpo)]
    els = de_pe + bocas
    if estado == 3:
        for e in els:
            e["rotation"] = {"origin": [8, 0, 8], "axis": "x", "angle": 22.5}
    if estado == 4:
        els = [caixa((5, 0, 10), (11, 3, 15), corpo, "nsewd"), caixa((5.2, 2.9, 10.2), (10.8, 3, 14.8), "toco", "u"),
               caixa((5, 0, 1), (11, 6, 10), corpo), caixa((6, 1, 0), (10, 5, 1), corpo),
               caixa((6.5, 6, 4), (9.5, 9, 7), corpo), caixa((2, 1.5, 4), (5, 4.5, 7), corpo)]
    return els


def modelos_do_hidrante():
    variantes = {}
    for estado in range(5):
        for prata in (False, True):
            for f in (1, 2, 3):
                cor = "prata" if prata else "vermelho"
                corpo = "rua_hidrante_%s%s_%d" % (cor, "_desbotado" if estado == 1 else "", f)
                n = "hidrante_de_coluna_%d_%s_%d" % (estado, cor, f)
                modelo(n, {"corpo": tex(corpo), "corrente": tex("rua_hidrante_corrente"), "toco": tex("rua_hidrante_toco")},
                       elementos_do_hidrante(estado, "corpo"), corpo)
                for fc, y in FACINGS.items():
                    variantes["estado=%d,facing=%s,ferrugem=%d,prata=%s" % (estado, fc, f, "true" if prata else "false")] = variante(n, y)
    escrever(os.path.join(ASSETS, "blockstates"), "hidrante_de_coluna", {"variants": variantes})
    item("hidrante_de_coluna", "hidrante_de_coluna_0_vermelho_1")


def elementos_do_orelhao_cima(estado, concha):
    if estado == 6:
        return [caixa((2, 0, 1), (14, 2, 15), concha), caixa((2, 2, 1), (3, 8, 15), concha), caixa((13, 2, 1), (14, 8, 15), concha),
                caixa((2, 2, 14), (14, 8, 15), concha), caixa((5, 2, 6), (11, 4, 12), "aparelho")]
    els = [caixa((2, 1, 11), (14, 15, 13), concha), caixa((2, 1, 3), (3, 15, 11), concha),
           caixa((13, 1 if estado != 4 else 6, 3), (14, 15, 11), concha), caixa((2, 15, 2), (14, 16, 13), concha),
           caixa((2, 13, 2), (14, 15, 3), concha), caixa((7, 0, 10), (9, 2, 12), "poste")]
    if estado == 3:
        els.append(caixa((5, 5, 10.9), (11, 11, 11), "parafusos", "n"))
    else:
        els.append(caixa((5, 5, 9), (11, 11, 11), "aparelho"))
    if estado == 0 or estado == 4 or estado == 5:
        els.append(caixa((3.5, 6, 9), (5, 11, 10.5), "fone"))
    if estado == 1:
        els += [caixa((4.5, 0, 7), (6, 4, 8.5), "fone"), caixa((5, 4, 8.5), (5.5, 8, 9), "fone")]
    if estado == 2:
        els.append(caixa((4.6, 6, 9), (5, 8.5, 9.4), "fone"))
    if estado == 5:
        for e in els:
            e["rotation"] = {"origin": [8, -16, 11], "axis": "x", "angle": -22.5}
    return els


def elementos_do_orelhao_baixo(estado):
    if estado == 6:
        return [caixa((4, 0, 4), (12, 1, 12), "base"), caixa((7, 1, 10), (9, 4, 12), "poste"), caixa((7, 0, 0), (9, 2, 10), "poste")]
    els = [caixa((4, 0, 4), (12, 1, 12), "base"), caixa((7, 1, 10), (9, 16, 12), "poste")]
    if estado == 5:
        els[1]["rotation"] = {"origin": [8, 1, 11], "axis": "x", "angle": -22.5}
    return els


def modelos_do_orelhao():
    variantes = {}
    for forma, nome in ((0, "orelhao_baixo"), (5, "orelhao_baixo_torto"), (6, "orelhao_baixo_caido")):
        modelo(nome, {"poste": tex("rua_orelhao_poste"), "base": tex("rua_hidrante_corrente")}, elementos_do_orelhao_baixo(forma), "rua_orelhao_poste")
    for cor in range(4):
        for estado in range(7):
            concha = "rua_orelhao_concha_%d%s" % (cor, "_rachada" if estado == 4 else "")
            n = "orelhao_cima_%d_%d" % (cor, estado)
            modelo(n, {"concha": tex(concha), "aparelho": tex("rua_orelhao_aparelho"), "fone": tex("rua_orelhao_fone"),
                       "parafusos": tex("rua_orelhao_parafusos"), "poste": tex("rua_orelhao_poste")},
                   elementos_do_orelhao_cima(estado, "concha"), concha)
            for f, y in FACINGS.items():
                baixo = "orelhao_baixo_torto" if estado == 5 else "orelhao_baixo_caido" if estado == 6 else "orelhao_baixo"
                variantes["cima=false,cor=%d,estado=%d,facing=%s" % (cor, estado, f)] = variante(baixo, y)
                variantes["cima=true,cor=%d,estado=%d,facing=%s" % (cor, estado, f)] = variante(n, y)
    escrever(os.path.join(ASSETS, "blockstates"), "orelhao", {"variants": variantes})
    item("orelhao", "orelhao_cima_0_0")


def elementos_da_esteira(curva, estado):
    topo = "curva" if curva else "placas"
    if curva:
        corpo = [caixa((0, 0, 6), (16, 7, 16), "saia"), caixa((3, 0, 2), (16, 7, 6), "saia"), caixa((7, 0, 0), (16, 7, 2), "saia")]
        placas = [caixa((0, 7, 6), (16, 9, 16), topo), caixa((3, 7, 2), (16, 9, 6), topo), caixa((7, 7, 0), (16, 9, 2), topo)]
    else:
        corpo = [caixa((0, 0, 0), (16, 7, 16), "saia")]
        placas = [caixa((0, 7, 0), (16, 9, 16), topo)]
    if estado == 2:
        if curva:
            placas = [caixa((0, 7, 11), (16, 9, 16), topo), caixa((0, 6, 6), (16, 7, 11), "vao", "u"), caixa((3, 7, 2), (16, 9, 6), topo),
                      caixa((7, 7, 0), (16, 9, 2), topo)]
        else:
            placas = [caixa((0, 7, 0), (16, 9, 6), topo), caixa((0, 6, 6), (16, 7, 11), "vao", "u"), caixa((0, 7, 11), (16, 9, 16), topo)]
    els = corpo + placas + [caixa((0, 8.9, 0), (16, 9.1, 1), "borracha", "nu")] if not curva else corpo + placas
    if estado == 1:
        els.append(caixa((4, 9, 5), (12, 9.6, 11), topo, rot={"origin": [8, 9, 11], "axis": "x", "angle": 22.5}))
    if estado == 3:
        els += [caixa((3, 9, 3), (13, 14, 12), "mala"), caixa((6, 14, 7), (10, 15, 8), "borracha")]
    return els


def modelos_da_esteira():
    variantes = {}
    for curva in (False, True):
        for estado in range(4):
            n = "esteira_de_restituicao_%s_%d" % ("curva" if curva else "reta", estado)
            modelo(n, {"saia": tex("rua_esteira_saia"), "placas": tex("rua_esteira_placas"), "curva": tex("rua_esteira_curva"),
                       "vao": tex("rua_esteira_vao"), "mala": tex("rua_esteira_mala"), "borracha": tex("rua_esteira_borracha")},
                   elementos_da_esteira(curva, estado), "rua_esteira_saia")
            for f, y in FACINGS.items():
                variantes["curva=%s,estado=%d,facing=%s" % ("true" if curva else "false", estado, f)] = variante(n, y)
    escrever(os.path.join(ASSETS, "blockstates"), "esteira_de_restituicao", {"variants": variantes})
    item("esteira_de_restituicao", "esteira_de_restituicao_reta_3")


def nomes_e_tags():
    for arquivo, i in (("pt_br.json", 0), ("en_us.json", 1)):
        caminho = os.path.join(ASSETS, "lang", arquivo)
        dados = json.load(open(caminho, encoding="utf-8"))
        for bloco, nomes in NOMES.items():
            dados.setdefault("block.devilsden_ruinas." + bloco, nomes[i])
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(dados, f, indent=2, ensure_ascii=False)
            f.write("\n")
    tag = json.load(open(TAG_PICARETA, encoding="utf-8"))
    for bloco in NOMES:
        if NS + bloco not in tag["values"]:
            tag["values"].append(NS + bloco)
    with open(TAG_PICARETA, "w", encoding="utf-8", newline="\n") as f:
        json.dump(tag, f, indent=2, ensure_ascii=False)
        f.write("\n")


# ================================================================================================= a conferencia
def conferir():
    """Cada combinacao de estado tem modelo (as variantes inteiras; no multipart, ao menos uma parte); os modelos e as texturas existem."""
    erros = []
    esperados = {"hidrante_de_coluna": 5 * 4 * 2 * 3, "orelhao": 2 * 4 * 7 * 4, "numero_na_parede": 2 * 10 * 3 * 4,
                 "esteira_de_restituicao": 2 * 4 * 4}
    for nome in NOMES:
        bs = json.load(open(os.path.join(ASSETS, "blockstates", nome + ".json"), encoding="utf-8"))
        if "variants" in bs:
            citados = [v["model"] for v in bs["variants"].values()]
            if len(bs["variants"]) != esperados[nome]:
                erros.append("%s: %d estados, esperava %d" % (nome, len(bs["variants"]), esperados[nome]))
        else:
            citados = [p["apply"]["model"] for p in bs["multipart"]]
            props = {"painel_de_anuncio": {"facing": list(FACINGS), "peca": range(6), "imagem": range(12), "estado": range(5)},
                     "mapa_do_metro": {"facing": list(FACINGS), "cor": range(4), "trecho": range(4), "marca": range(5), "estado": range(5)}}[nome]
            chaves = list(props)
            import itertools
            for combo in itertools.product(*[list(props[k]) for k in chaves]):
                estado = {k: str(v) for k, v in zip(chaves, combo)}
                base = 0
                for p in bs["multipart"]:
                    ok = all(estado[k] in v.split("|") for k, v in p["when"].items())
                    if ok and "capa" not in p["apply"]["model"]:
                        base += 1
                if base != 1:
                    erros.append("%s %s: %d modelos de base" % (nome, estado, base))
                    break
        for m in set(citados):
            caminho = os.path.join(ASSETS, "models", "block", m.split("/")[-1] + ".json")
            if not os.path.exists(caminho):
                erros.append("%s: falta o modelo %s" % (nome, m))
                continue
            for t in json.load(open(caminho, encoding="utf-8")).get("textures", {}).values():
                if t.startswith(NS) and not os.path.exists(os.path.join(TEXTURAS, t.split("/")[-1] + ".png")):
                    erros.append("%s: falta a textura %s" % (m, t))
    if erros:
        raise SystemExit("\n".join(erros[:40]))
    print("ok: %d blocos, %d arquivos JSON, %d texturas" % (len(NOMES), len(ESCRITOS), len(TEXTURAS_ESCRITAS)))


def previa():
    """A previa ampliada (8x) para julgar a olho: os 12 paineis inteiros, o mapa, os numeros e as pecas (no scratchpad, fora do mod)."""
    destino = os.environ.get("DEVILSDEN_PREVIAS")
    if not destino:
        return
    os.makedirs(destino, exist_ok=True)
    folha = np.full((32 * 4 + 8 * 5, 48 * 3 + 8 * 4, 4), 40, np.uint8)
    folha[..., 3] = 255
    for i in range(12):
        ox, oy = 8 + (i % 3) * 56, 8 + (i // 3) * 40
        for peca in range(6):
            t = np.array(Image.open(os.path.join(TEXTURAS, "rua_anuncio_%d_%d.png" % (i, peca))))
            col, lin = peca % 3, peca // 3
            folha[oy + 16 * (1 - lin):oy + 16 * (1 - lin) + 16, ox + col * 16:ox + col * 16 + 16] = t
    Image.fromarray(folha).resize((folha.shape[1] * 4, folha.shape[0] * 4), Image.NEAREST).save(os.path.join(destino, "rua_paineis.png"))
    nomes = ["rua_mapa_1_2_1", "rua_mapa_1_1_1", "rua_mapa_1_1_2", "rua_mapa_1_1_3", "rua_mapa_1_1_4", "rua_mapa_1_3_1", "rua_mapa_vazio",
             "rua_mapa_0_1_4_desbotado", "rua_mapa_faltando", "rua_numero_1_branco_0", "rua_numero_2_amarelo_0", "rua_numero_7_branco_1",
             "rua_numero_9_amarelo_2", "rua_hidrante_vermelho_2", "rua_hidrante_prata_3", "rua_orelhao_concha_0", "rua_orelhao_concha_1_rachada",
             "rua_orelhao_aparelho", "rua_esteira_placas", "rua_esteira_curva", "rua_esteira_vao", "rua_anuncio_sem_cartaz_0",
             "rua_capa_rasgada_1", "rua_capa_trincada_2"]
    folha = np.full((24, 16 * len(nomes) + len(nomes) + 1, 4), 90, np.uint8)
    folha[..., 3] = 255
    for k, n in enumerate(nomes):
        t = np.array(Image.open(os.path.join(TEXTURAS, n + ".png")).convert("RGBA")).astype(float)
        a = t[..., 3:4] / 255
        fundo = folha[4:20, 1 + k * 17:17 + k * 17, :3].astype(float)
        folha[4:20, 1 + k * 17:17 + k * 17, :3] = (t[..., :3] * a + fundo * (1 - a)).astype(np.uint8)
    Image.fromarray(folha).resize((folha.shape[1] * 6, folha.shape[0] * 6), Image.NEAREST).save(os.path.join(destino, "rua_pecas.png"))
    print("previas em", destino)


if __name__ == "__main__":
    texturas_do_painel()
    texturas_do_mapa()
    texturas_do_resto()
    modelos_do_painel()
    modelos_do_mapa()
    modelos_do_numero()
    modelos_do_hidrante()
    modelos_do_orelhao()
    modelos_da_esteira()
    for nome in NOMES:
        loot(nome)
    nomes_e_tags()
    conferir()
    previa()
