# -*- coding: utf-8 -*-
"""O COMUM das texturas dos mobs do Nether (a retexturização, 03/12/2026; a especificação 06, seção 3).

- a PALETA comum (o nome, o hex, o RGB e a luma Rec. 709: o dono é daltônico, toda cor se diz por nome E por número);
- os tons DERIVADOS (o RGB x um fator, canal a canal, até 255), cada um com nome, hex e RGB na legenda;
- o ruído de valor (numpy, semente fixa por textura: o sha1 do nome);
- a planificação da caixa do jogo (`faces`): a largura 2(w + d) e a altura d + h, as 6 faces nos lugares de sempre;
- as formas: as feridas (3 anéis: o miolo, a borda e o escorrido para baixo), as cicatrizes (linhas de 1 pixel), as pústulas, a
  fileira de dentes recortada pelo alfa, os olhos;
- a `Tela` (a imagem RGBA na densidade `escala` e o mapa de RÓTULOS: o que cada pixel é, para os testes medirem por número) e a
  `Textura` que o módulo de cada criatura devolve.

Tudo em coordenadas do tamanho DECLARADO (1 = 1 texel da `LayerDefinition`); a `escala` (1 ou 2) multiplica na hora de pintar, e as
formas finas (a cicatriz, o dente) ficam com 1 pixel da escala: na 2x saem mais finas e com mais detalhe, não só ampliadas.
Nenhum arquivo é lido aqui.
"""
import hashlib
import math

import numpy as np
from PIL import Image, ImageDraw

# ---------------------------------------------------------------------------------------------------------------- a paleta


def hexa(rgb):
    return "#%02X%02X%02X" % tuple(int(c) for c in rgb)


def luma(rgb):
    """A luma Rec. 709 (0 a 255) de uma cor ou de um array (..., 3)."""
    a = np.asarray(rgb, dtype=np.float64)
    return 0.2126 * a[..., 0] + 0.7152 * a[..., 1] + 0.0722 * a[..., 2]


PALETA_COMUM = {
    "Preto-fuligem": (26, 20, 20),
    "Vermelho-sangue-seco": (78, 14, 14),
    "Vermelho-ferida": (142, 27, 27),
    "Carne-viva": (176, 74, 79),
    "Gengiva-escura": (94, 26, 38),
    "Dente-amarelado": (205, 187, 138),
    "Dente-podre": (111, 94, 51),
    "Branco-osso": (217, 208, 185),
    "Cinza-de-cinza": (110, 106, 102),
    "Pus-sujo": (156, 138, 58),
    "Brasa-fraca": (122, 42, 18),
    "Brasa": (226, 87, 30),
}


# As cores das 3 criaturas novas (a especificação 08, seção 6; a correção D1 da crítica, 04/12/2026): todas aqui, na base, para as 3
# frentes não editarem o mesmo dicionário. Ficam FORA da PALETA_COMUM para não mexer nas texturas de hoje. O nome, o RGB; a luma Rec. 709
# no comentário (o dono é daltônico).
PALETA_DAS_NOVAS = {
    # o dragão: os couros (6.1)
    "Preto-escama": (31, 27, 29),  # #1F1B1D, luma 28
    "Vinho-podre": (92, 30, 36),  # #5C1E24, luma 44
    "Pardo-queimado": (107, 74, 54),  # #6B4A36, luma 80
    "Cinza-cadáver": (138, 129, 122),  # #8A817A, luma 130
    # a gárgula: as pedras (6.2)
    "Basalto-sujo": (58, 57, 59),  # #3A393B, luma 57
    "Pedra-de-telhado": (91, 89, 85),  # #5B5955, luma 89
    "Arenito-encardido": (142, 125, 98),  # #8E7D62, luma 127
    "Calcário-claro": (167, 161, 150),  # #A7A196, luma 161
    # o anjo: as pedras e os musgos (6.3)
    "Mármore-encardido": (185, 180, 168),  # #B9B4A8, luma 180
    "Calcário-cinza": (143, 139, 131),  # #8F8B83, luma 139
    "Granito-rosado-sujo": (138, 111, 104),  # #8A6F68, luma 116
    "Pedra-de-túmulo": (95, 93, 90),  # #5F5D5A, luma 93
    "Musgo-seco": (107, 106, 60),  # #6B6A3C, luma 103
    "Musgo-seco-escuro": (76, 75, 42),  # #4C4B2A, luma 73
    "Musgo-seco-claro": (142, 140, 85),  # #8E8C55, luma 136
}

def derivar(rgb, fator):
    """O tom derivado: o RGB x o fator, canal a canal, até 255 (a correção 4 dos críticos: sem ambiguidade de 'luma x fator')."""
    return tuple(int(min(255, round(c * fator))) for c in rgb)


def fator_para_luma(rgb, queda):
    """O fator que tira `queda` pontos de luma da cor (a cicatriz: de 25 a 40 abaixo da pele)."""
    lu = float(luma(rgb))
    return max(0.05, (lu - queda) / lu)


# ---------------------------------------------------------------------------------------------------------------- os rótulos

NADA, PELE, FERIDA_MIOLO, FERIDA_BORDA, ESCORRIDO, CICATRIZ, ROUPA, DENTE, GENGIVA, OLHO, PUS, BOCA, PELO, OSSO, METAL, DENTE_PODRE = range(16)
NOMES_DOS_ROTULOS = {
    NADA: "nada", PELE: "pele", FERIDA_MIOLO: "ferida (o miolo)", FERIDA_BORDA: "ferida (a borda)", ESCORRIDO: "o sangue escorrido",
    CICATRIZ: "cicatriz", ROUPA: "roupa", DENTE: "dente", GENGIVA: "gengiva", OLHO: "olho", PUS: "pústula", BOCA: "o fundo da boca",
    PELO: "pelo", OSSO: "osso", METAL: "metal", DENTE_PODRE: "dente podre",
}


def semente(nome):
    """A semente fixa por textura: o sha1 do nome ('piglin/07')."""
    return int.from_bytes(hashlib.sha1(nome.encode("utf-8")).digest()[:8], "big")


# ---------------------------------------------------------------------------------------------------------------- a caixa


def faces(u, v, w, h, d):
    """As 6 faces da caixa do jogo no tamanho declarado: nome -> (x, y, largura, altura).

    O `ModelPart.Cube` do 1.20.1: a 'cima' (o polígono DOWN, o y menor do modelo) em (u+d, v) w x d; a 'baixo' (UP) em (u+d+w, v) w x d,
    com a FRENTE na última linha (v+d-1); a 'direita' do bicho (WEST, o x menor) em (u, v+d) d x h; a 'frente' (NORTH) em (u+d, v+d)
    w x h; a 'esquerda' (EAST) em (u+d+w, v+d) d x h; a 'tras' (SOUTH) em (u+2d+w, v+d) w x h.
    """
    return {
        "cima": (u + d, v, w, d),
        "baixo": (u + d + w, v, w, d),
        "direita": (u, v + d, d, h),
        "frente": (u + d, v + d, w, h),
        "esquerda": (u + d + w, v + d, d, h),
        "tras": (u + 2 * d + w, v + d, w, h),
    }


def pegada(u, v, w, h, d):
    """A área que a caixa ocupa na textura (a largura 2(w + d), a altura d + h)."""
    return (u, v, 2 * (w + d), d + h)


def sobrepoe(a, b):
    ax, ay, aw, ah = a
    bx, by, bw, bh = b
    return ax < bx + bw and bx < ax + aw and ay < by + bh and by < ay + ah


# ---------------------------------------------------------------------------------------------------------------- o ruído


def ruido_valor(alt, larg, celula, rng):
    """O ruído de valor em [0, 1]: uma grade aleatória a cada `celula` pixels, interpolada (suave)."""
    gh = int(math.ceil(alt / celula)) + 2
    gw = int(math.ceil(larg / celula)) + 2
    g = rng.random((gh, gw))
    ys = np.arange(alt) / celula
    xs = np.arange(larg) / celula
    y0 = np.floor(ys).astype(int)
    x0 = np.floor(xs).astype(int)
    fy = ys - y0
    fx = xs - x0
    fy = fy * fy * (3 - 2 * fy)
    fx = fx * fx * (3 - 2 * fx)
    a = g[np.ix_(y0, x0)]
    b = g[np.ix_(y0, x0 + 1)]
    c = g[np.ix_(y0 + 1, x0)]
    e = g[np.ix_(y0 + 1, x0 + 1)]
    top = a + (b - a) * fx[None, :]
    bot = c + (e - c) * fx[None, :]
    return top + (bot - top) * fy[:, None]


# ---------------------------------------------------------------------------------------------------------------- a tela


class Tela:
    """A imagem RGBA na densidade `escala` (o tamanho declarado x a escala), o mapa de rótulos e as cores usadas (por nome)."""

    RUIDO = 10  # o desvio máximo por canal do grão fino (a regra: no máximo +-12)

    def __init__(self, larg, alt, escala, rng):
        self.larg = larg
        self.alt = alt
        self.s = escala
        self.rng = rng
        self.rgba = np.zeros((alt * escala, larg * escala, 4), dtype=np.uint8)
        self.rot = np.zeros((alt * escala, larg * escala), dtype=np.uint8)
        self.cores = {}
        self.feridas = []  # cada uma: {"face": (x,y,w,h), "miolo": mask bool, "nome_miolo":..., "centro": (x, y) declarado}
        self.dentes = []   # cada fileira: {"rect": ..., "dentes": mask, "podres": mask, "gengiva": mask}

    # -- pixels
    def px(self, rect):
        x, y, w, h = rect
        s = self.s
        return int(round(x * s)), int(round(y * s)), int(round(w * s)), int(round(h * s))

    def usar(self, nome, rgb):
        self.cores[nome] = tuple(int(c) for c in rgb)
        return self.cores[nome]

    def grao(self, forma):
        return self.rng.integers(-self.RUIDO, self.RUIDO + 1, size=forma)

    def pintar_mascara(self, mascara, nome, rgb, rotulo, ruido=True):
        """Pinta os pixels da máscara (o array do tamanho da tela) com a cor e o grão fino (o mesmo nos 3 canais: o matiz fica)."""
        rgb = self.usar(nome, rgb)
        n = int(mascara.sum())
        if n == 0:
            return
        base = np.array(rgb, dtype=np.int16)[None, :].repeat(n, axis=0)
        if ruido:
            base = base + self.grao((n, 1)).astype(np.int16)
        self.rgba[mascara, :3] = np.clip(base, 0, 255).astype(np.uint8)
        self.rgba[mascara, 3] = 255
        self.rot[mascara] = rotulo

    def mascara_rect(self, rect):
        m = np.zeros(self.rot.shape, dtype=bool)
        x, y, w, h = self.px(rect)
        m[max(0, y):y + h, max(0, x):x + w] = True
        return m

    def pintar_rect(self, rect, nome, rgb, rotulo, ruido=True):
        self.pintar_mascara(self.mascara_rect(rect), nome, rgb, rotulo, ruido)

    def apagar(self, mascara):
        self.rgba[mascara] = 0
        self.rot[mascara] = NADA

    # -- a pele manchada (3 tons sorteados pelo ruído: a base, a escura x0,88 e a clara x1,08; sem mistura: o teste das cores passa)
    def pele(self, rect, nome, rgb, rotulo=PELE):
        esc = derivar(rgb, 0.88)
        cla = derivar(rgb, 1.08)
        x, y, w, h = self.px(rect)
        if w <= 0 or h <= 0:
            return
        r = ruido_valor(h, w, max(2, 3 * self.s), self.rng)
        m = self.mascara_rect(rect)
        sub = np.zeros_like(m)
        sub[y:y + h, x:x + w] = r < 0.36
        self.pintar_mascara(m, nome, rgb, rotulo)
        self.pintar_mascara(m & sub, nome + " (escura, x0,88)", esc, rotulo)
        sub2 = np.zeros_like(m)
        sub2[y:y + h, x:x + w] = r > 0.70
        self.pintar_mascara(m & sub2, nome + " (clara, x1,08)", cla, rotulo)

    # -- as formas
    def disco(self, cx, cy, raio, deform=0.35):
        """A máscara de uma mancha irregular (o centro e o raio declarados), deformada pelo ruído angular."""
        s = self.s
        H, W = self.rot.shape
        yy, xx = np.mgrid[0:H, 0:W]
        dx = (xx + 0.5) / s - cx
        dy = (yy + 0.5) / s - cy
        ang = np.arctan2(dy, dx)
        fase = self.rng.random(3) * 2 * math.pi
        k = 1 + deform * (0.5 * np.sin(2 * ang + fase[0]) + 0.3 * np.sin(3 * ang + fase[1]) + 0.2 * np.sin(5 * ang + fase[2]))
        return np.hypot(dx, dy) < raio * k

    def ferida(self, face, pele_rgb, tamanho=None, escorrer=None, sobre=(PELE,)):
        """Uma ferida de 3 anéis dentro da face: o miolo (a cor que dá >= 36 de luma de diferença da pele: a régua é 30, a folga do
        grão), a borda de Carne-viva e às vezes o escorrido de Vermelho-sangue-seco PARA BAIXO até 6 texels. Pinta só sobre `sobre`."""
        fx, fy, fw, fh = face
        if fw < 3 or fh < 3:
            return None
        rng = self.rng
        diam = tamanho if tamanho is not None else float(rng.uniform(2.0, 7.0))
        diam = min(diam, fw, fh)
        r = diam / 2.0
        cx = float(rng.uniform(fx + r * 0.6, fx + fw - r * 0.6))
        cy = float(rng.uniform(fy + r * 0.6, fy + fh - r * 0.6))
        na_face = self.mascara_rect(face)
        pode = na_face & np.isin(self.rot, sobre)
        fora = self.disco(cx, cy, r) & pode
        dentro = self.disco(cx, cy, max(0.55, r * 0.62), deform=0.25) & pode
        if dentro.sum() == 0:
            return None
        pl = float(luma(pele_rgb))
        candidatos = [("Vermelho-ferida", PALETA_COMUM["Vermelho-ferida"]), ("Vermelho-sangue-seco", PALETA_COMUM["Vermelho-sangue-seco"]),
                      ("Preto-fuligem", PALETA_COMUM["Preto-fuligem"]), ("Carne-viva", PALETA_COMUM["Carne-viva"])]
        bons = [c for c in candidatos if abs(float(luma(c[1])) - pl) >= 36]
        nome_m, rgb_m = bons[int(rng.integers(0, len(bons)))] if bons else candidatos[2]
        # a borda: a Carne-viva, se ela se separa da pele; senão a Vermelho-ferida
        borda_nome, borda_rgb = ("Carne-viva", PALETA_COMUM["Carne-viva"])
        if nome_m == "Carne-viva":
            borda_nome, borda_rgb = ("Vermelho-sangue-seco", PALETA_COMUM["Vermelho-sangue-seco"])
        self.pintar_mascara(fora & ~dentro, borda_nome, borda_rgb, FERIDA_BORDA)
        self.pintar_mascara(dentro, nome_m, rgb_m, FERIDA_MIOLO)
        # o escorrido para baixo (o +y da textura é o para baixo nas faces de lado, de frente e de trás)
        if escorrer is None:
            escorrer = rng.random() < 0.5
        if escorrer:
            s = self.s
            ys, xs = np.nonzero(fora)
            base_y = ys.max() + 1
            n = int(rng.integers(1, 3))
            for _ in range(n):
                col = int(rng.choice(xs))
                comp = int(rng.integers(1, 7)) * s
                m = np.zeros_like(fora)
                m[base_y:base_y + comp, col:col + max(1, s // 2 if s > 1 else 1)] = True
                m &= na_face & np.isin(self.rot, sobre)
                self.pintar_mascara(m, "Vermelho-sangue-seco", PALETA_COMUM["Vermelho-sangue-seco"], ESCORRIDO)
        info = {"face": face, "miolo": dentro, "nome_miolo": nome_m, "centro": (cx, cy), "diametro": diam}
        self.feridas.append(info)
        return info

    def cicatriz(self, face, pele_nome, pele_rgb, sobre=(PELE,)):
        """Uma linha de 1 pixel, de 3 a 9 texels, reta ou quebrada, de 25 a 40 de luma abaixo da pele."""
        fx, fy, fw, fh = face
        if fw < 3 and fh < 3:
            return
        rng = self.rng
        s = self.s
        queda = float(rng.uniform(26, 39))
        cor = derivar(pele_rgb, fator_para_luma(pele_rgb, queda))
        nome = "%s (cicatriz, -%d de luma)" % (pele_nome, int(round(float(luma(pele_rgb)) - float(luma(cor)))))
        comp = int(rng.integers(3, 10)) * s
        x = float(rng.uniform(fx, fx + fw)) * s
        y = float(rng.uniform(fy, fy + fh)) * s
        ang = float(rng.uniform(0, math.pi))
        quebra = rng.random() < 0.5
        m = np.zeros(self.rot.shape, dtype=bool)
        H, W = m.shape
        for i in range(comp):
            if quebra and i == comp // 2:
                ang += float(rng.uniform(-1.0, 1.0))
            x += math.cos(ang)
            y += math.sin(ang)
            xi, yi = int(x), int(y)
            if 0 <= xi < W and 0 <= yi < H:
                m[yi, xi] = True
        m &= self.mascara_rect(face) & np.isin(self.rot, sobre)
        self.pintar_mascara(m, nome, cor, CICATRIZ)

    def pustulas(self, face, fracao_max=0.02, sobre=(PELE,)):
        """Poucas pústulas de Pus-sujo (no máximo 2% da textura inteira)."""
        rng = self.rng
        total = self.rot.size
        ja = int((self.rot == PUS).sum())
        livre = int(total * fracao_max) - ja
        if livre <= 0:
            return
        fx, fy, fw, fh = face
        n = int(rng.integers(1, 4))
        s = self.s
        m = np.zeros(self.rot.shape, dtype=bool)
        for _ in range(n):
            x = int(rng.uniform(fx, fx + fw) * s)
            y = int(rng.uniform(fy, fy + fh) * s)
            m[y:y + s, x:x + s] = True
        m &= self.mascara_rect(face) & np.isin(self.rot, sobre)
        if int(m.sum()) > livre:
            return
        self.pintar_mascara(m, "Pus-sujo", PALETA_COMUM["Pus-sujo"], PUS)

    def fileira_de_dentes(self, rect, para_baixo, falha=(0.10, 0.25), podre=(0.0, 0.30), gengiva_linhas=1):
        """A fileira de dentes recortada pelo alfa: a gengiva na faixa de cima (ou de baixo, se os dentes apontam para cima), os dentes de
        1 a 2 texels de largura e de 1 até a altura que sobra, pontudos (na escala 2, a ponta afina); a falha (o alfa 0) de 10 a 25% e o
        podre de 0 a 30%. O fundo entre os dentes fica transparente."""
        rng = self.rng
        s = self.s
        x, y, w, h = self.px(rect)
        gl = gengiva_linhas * s
        gengiva = np.zeros(self.rot.shape, dtype=bool)
        if para_baixo:
            gengiva[y:y + gl, x:x + w] = True
        else:
            gengiva[y + h - gl:y + h, x:x + w] = True
        self.pintar_mascara(gengiva, "Gengiva-escura", PALETA_COMUM["Gengiva-escura"], GENGIVA)
        p_falha = float(rng.uniform(*falha))
        p_podre = float(rng.uniform(*podre))
        dentes = np.zeros_like(gengiva)
        podres = np.zeros_like(gengiva)
        cx = x
        while cx < x + w:
            larg = int(rng.integers(1, 3)) * s
            larg = min(larg, x + w - cx)
            if rng.random() >= p_falha:
                comp = int(rng.integers(1, max(2, h // s - gengiva_linhas + 1))) * s
                comp = max(s, min(comp, h - gl))
                m = np.zeros_like(gengiva)
                for k in range(comp):
                    # a ponta afina: a última linha com metade da largura (só se dá: na escala 1 com 1 texel, fica o retângulo)
                    lk = larg if (k < comp - s or larg < 2) else max(1, larg // 2)
                    off = (larg - lk) // 2
                    yy = (y + gl + k) if para_baixo else (y + h - gl - 1 - k)
                    m[yy, cx + off:cx + off + lk] = True
                if rng.random() < p_podre:
                    podres |= m
                else:
                    dentes |= m
            cx += larg
        self.pintar_mascara(dentes, "Dente-amarelado", PALETA_COMUM["Dente-amarelado"], DENTE)
        self.pintar_mascara(podres, "Dente-podre", PALETA_COMUM["Dente-podre"], DENTE_PODRE)
        self.dentes.append({"rect": rect, "dentes": dentes, "podres": podres, "gengiva": gengiva})

    def olho(self, rect, tipo, pele_rgb):
        """Um olho no retângulo declarado. Os tipos: 'iris' (a íris pequena num branco sujo), 'injetado' (os riscos de Vermelho-ferida),
        'vazio' (a órbita de Preto-fuligem com a borda de Carne-viva), 'inchado' (a pálpebra de Carne-viva, fechada)."""
        x, y, w, h = self.px(rect)
        m = np.zeros(self.rot.shape, dtype=bool)
        m[y:y + h, x:x + w] = True
        P = PALETA_COMUM
        s = self.s
        if tipo == "vazio":
            self.pintar_mascara(m, "Carne-viva", P["Carne-viva"], OLHO)
            d = np.zeros_like(m)
            d[y + max(0, h // 4):y + h - h // 4 if h > 2 else y + h, x + max(0, w // 4):x + w - w // 4 if w > 2 else x + w] = True
            if w <= 2 * s or h <= 2 * s:
                d = np.zeros_like(m)
                d[y + h // 2:y + h, x:x + w] = True
            self.pintar_mascara(d, "Preto-fuligem", P["Preto-fuligem"], BOCA)
        elif tipo == "inchado":
            self.pintar_mascara(m, "Carne-viva", P["Carne-viva"], OLHO)
            d = np.zeros_like(m)
            d[y + h // 2:y + h // 2 + max(1, s // 2), x:x + w] = True
            self.pintar_mascara(d, "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], OLHO)
        else:
            self.pintar_mascara(m, "Dente-amarelado", P["Dente-amarelado"], OLHO)
            # a íris pequena: 1 pixel da escala, num canto sorteado (o olhar torto)
            ix = x + int(self.rng.integers(0, max(1, w - s + 1)))
            iy = y + int(self.rng.integers(0, max(1, h - s + 1)))
            d = np.zeros_like(m)
            d[iy:iy + s, ix:ix + s] = True
            self.pintar_mascara(d, "Preto-fuligem", P["Preto-fuligem"], OLHO)
            if tipo == "injetado":
                v = np.zeros_like(m)
                for _ in range(2 * s):
                    vx = x + int(self.rng.integers(0, w))
                    vy = y + int(self.rng.integers(0, h))
                    v[vy, vx] = True
                v &= ~d
                self.pintar_mascara(v, "Vermelho-ferida", P["Vermelho-ferida"], OLHO)

    # -- a saída
    def imagem(self):
        return Image.fromarray(self.rgba, "RGBA")


class Textura:
    """O que o módulo de cada criatura devolve: o nome do arquivo, a imagem, a legenda (as cores por nome e número), a tela (os rótulos e
    as formas, para os testes) e o tamanho declarado."""

    def __init__(self, criatura, nome, tela, declarado, legenda):
        self.criatura = criatura
        self.nome = nome
        self.tela = tela
        self.declarado = declarado
        self.legenda = legenda
        self.imagem = tela.imagem()

    def bytes_png(self):
        import io
        b = io.BytesIO()
        # sem metadados de data: os mesmos bytes a cada rodada
        self.imagem.save(b, format="PNG", optimize=False, compress_level=9)
        return b.getvalue()

    def cores_legenda(self):
        return [{"nome": n, "hex": hexa(c), "rgb": list(c), "luma": round(float(luma(c)), 1)} for n, c in sorted(self.tela.cores.items())]


def prancha(texturas, ampliacao=8, colunas=4, titulo=""):
    """As texturas planificadas, ampliadas sem filtro, lado a lado, com o nome e as cores principais por nome e hex embaixo de cada uma."""
    if not texturas:
        return Image.new("RGB", (64, 64), (40, 40, 40))
    W = max(t.imagem.width for t in texturas)
    H = max(t.imagem.height for t in texturas)
    esc = max(1, ampliacao // texturas[0].tela.s)
    cw = W * esc + 16
    legenda_h = 120
    ch = H * esc + legenda_h
    linhas = int(math.ceil(len(texturas) / colunas))
    img = Image.new("RGB", (cw * colunas, ch * linhas + 30), (48, 48, 52))
    dr = ImageDraw.Draw(img)
    dr.text((8, 8), titulo, fill=(230, 230, 230))
    for i, t in enumerate(texturas):
        cx = (i % colunas) * cw + 8
        cy = (i // colunas) * ch + 30
        fundo = Image.new("RGBA", (t.imagem.width, t.imagem.height), (90, 90, 96, 255))
        fundo.alpha_composite(t.imagem)
        big = fundo.resize((t.imagem.width * esc, t.imagem.height * esc), Image.NEAREST)
        img.paste(big.convert("RGB"), (cx, cy))
        y = cy + big.height + 4
        dr.text((cx, y), t.nome + "  " + t.legenda.get("resumo", ""), fill=(240, 240, 240))
        for j, linha in enumerate(t.legenda.get("principais", [])[:7]):
            dr.text((cx, y + 14 + 14 * j), linha, fill=(210, 210, 210))
    return img
