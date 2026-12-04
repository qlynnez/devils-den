# -*- coding: utf-8 -*-
"""O GHAST: as 12 texturas (6 famílias de cor x 2 padrões de buracos) e as 12 do "atirando", no tamanho declarado 128 x 64 com
2 pixels por unidade (o PNG de 256 x 128: o ghast é desenhado 4,5 vezes maior). A especificação 06, seção 4.2.

A tabela `UV` é a mesma do `CamadaDoGhast.java` (o pytest confere as duas): o nome da parte -> (u, v, w, h, d). Os planos de 1 face
(os dentes) têm d = 0. Os 9 tentáculos têm os comprimentos do jogo (8, 13, 9, 11, 11, 10, 12, 9, 12). A ponta rasgada é uma área só,
compartilhada pelos 9 tentáculos (no Java, uma linha dentro do laço).

A variante i: a família i // 2, o padrão i % 2 (o padrão 0: 6 a 9 buracos grandes, de 3,5 a 6 texels; o padrão 1: 10 a 14 buracos
pequenos, de 2 a 4). O "atirando" (ghast_NN_atirando.png) é a MESMA textura com os olhos escancarados e a garganta em carne viva: o
corpo sai idêntico (a mesma semente e a mesma ordem), só os olhos e o fundo da boca mudam (a segunda semente, "ghast/NN/olhos").

As regras de contraste (o dono é daltônico; a especificação 3.4): a borda do buraco a >= 40 de luma do corpo e o fundo (Preto-fuligem)
a >= 40 da borda: o gerador escolhe a borda que dá >= 50 (a folga do grão) entre a Carne-viva, os tons dela (x0,7, x1,3, x1,45) e o
Branco-osso e o Dente-amarelado. Por isso a Vermelho-ferida (luma 51) nunca é borda: ela fica a 30 do fundo (o desvio vai para a 12.3 do doc 21).
"""
import numpy as np

from . import comum
from .comum import PALETA_COMUM as P

CRIATURA = "ghast"
DECLARADO = (128, 64)
DENSIDADE = 2
COMPRIMENTOS = [8, 13, 9, 11, 11, 10, 12, 9, 12]

UV = {
    "body": (0, 0, 16, 16, 16),
    "dd_mandibula": (72, 32, 12, 3, 6),
    "dd_dentes_sup": (64, 0, 12, 3, 0),
    "dd_dentes_inf": (64, 3, 12, 3, 0),
    "dd_tumor_1": (64, 6, 5, 5, 3),
    "dd_tumor_2": (80, 6, 5, 5, 3),
    "dd_tumor_3": (96, 6, 5, 5, 3),
    "dd_osso_1": (64, 16, 1, 1, 4),
    "dd_osso_2": (74, 16, 1, 1, 4),
    "dd_ponta_rasgada": (72, 48, 2, 3, 2),   # os 9 tentáculos (no Java, uma linha só, dentro do laço)
}
for _k, _j in enumerate(COMPRIMENTOS):
    UV["tentacle%d" % _k] = (8 * _k, 32, 2, _j, 2)
COMPARTILHADAS = {}

# as 6 famílias (a especificação 3.2, com o Vermelho-escuro ajustado pela frente para distar >= 15 de luma do Roxo-hematoma)
FAMILIAS = [
    ("Preto-carvão", (30, 26, 26)),
    ("Roxo-hematoma", (79, 40, 64)),
    ("Vermelho-escuro", (155, 42, 38)),
    ("Carne-viva-pálida", (164, 70, 76)),
    ("Cinza-de-cinza-claro", (119, 114, 108)),
    ("Branco-osso-sujo", (214, 205, 181)),
]
PADROES = ["poucos buracos grandes", "muitos buracos pequenos"]
OLHOS = ["iris", "injetado", "vazio"]
FUNDO = ("Preto-fuligem", P["Preto-fuligem"])
FOLGA = 50  # a régua é 40; a folga do grão e da pele manchada (medido: a x0,7 no cinza deu 39,5)


def paleta():
    """As cores da criatura (a comum e as famílias do ghast), para o teste das cores."""
    d = dict(P)
    for n, c in FAMILIAS:
        d[n] = c
    return d


def _faces(nome):
    return comum.faces(*UV[nome])


def _norte(nome):
    u, v, w, h, _ = UV[nome]
    return (u, v, w, h)


def _lu(rgb):
    return float(comum.luma(rgb))


def bordas_possiveis(corpo_rgb):
    """As bordas de buraco que passam nas duas réguas com a folga: a >= 46 de luma do corpo e do fundo."""
    cv = P["Carne-viva"]
    cand = [("Carne-viva", cv), ("Carne-viva (clara, x1,3)", comum.derivar(cv, 1.3)), ("Carne-viva (clara, x1,45)", comum.derivar(cv, 1.45)),
            ("Carne-viva (escura, x0,7)", comum.derivar(cv, 0.7)), ("Branco-osso", P["Branco-osso"]),
            ("Dente-amarelado", P["Dente-amarelado"])]
    lc = _lu(corpo_rgb)
    lf = _lu(FUNDO[1])
    return [c for c in cand if abs(_lu(c[1]) - lc) >= FOLGA and abs(_lu(c[1]) - lf) >= FOLGA]


def _cor_da_veia(corpo_rgb):
    """A veia/rachadura que se lê pela clareza: a Carne-viva no corpo escuro, o sangue seco no médio, a Vermelho-ferida no claro."""
    lc = _lu(corpo_rgb)
    if lc < 60:
        return "Carne-viva", P["Carne-viva"]
    if lc < 100:
        return "Vermelho-sangue-seco", P["Vermelho-sangue-seco"]
    return "Vermelho-ferida", P["Vermelho-ferida"]


def _cor_da_lagrima(corpo_rgb):
    lc = _lu(corpo_rgb)
    for n in ("Vermelho-sangue-seco", "Vermelho-ferida", "Carne-viva"):
        if abs(_lu(P[n]) - lc) >= 30:
            return n, P[n]
    return "Carne-viva", P["Carne-viva"]


def _cor_do_tumor(nome, rgb):
    if _lu(rgb) >= 85:
        return nome + " (o tumor, x0,75)", comum.derivar(rgb, 0.75)
    return "Carne-viva-pálida", (164, 70, 76)


def _palpebra(nome, rgb):
    if _lu(rgb) >= 60:
        return nome + " (a pálpebra, x0,65)", comum.derivar(rgb, 0.65)
    return nome + " (a pálpebra, x1,5)", comum.derivar(rgb, 1.5)


def _veias(t, face, nome, rgb, n):
    """Linhas finas (1 pixel da densidade) que andam tortas: as veias e as rachaduras."""
    rng = t.rng
    s = t.s
    fx, fy, fw, fh = face
    H, W = t.rot.shape
    for _ in range(n):
        m = np.zeros(t.rot.shape, dtype=bool)
        x = float(rng.uniform(fx, fx + fw)) * s
        y = float(rng.uniform(fy, fy + fh)) * s
        ang = float(rng.uniform(0, 2 * np.pi))
        for _i in range(int(rng.integers(4, 11)) * s):
            ang += float(rng.uniform(-0.6, 0.6))
            x += np.cos(ang)
            y += np.sin(ang)
            xi, yi = int(x), int(y)
            if 0 <= xi < W and 0 <= yi < H:
                m[yi, xi] = True
            if rng.random() < 0.12:  # o galho
                ang += float(rng.choice([-1.2, 1.2]))
        m &= t.mascara_rect(face) & (t.rot == comum.PELE)
        t.pintar_mascara(m, nome, rgb, comum.CICATRIZ)


def _buraco(t, face, diam, corpo_rgb, bordas, com_dentes):
    """Um buraco: o fundo de Preto-fuligem, a borda que se lê (bordas_possiveis) e, às vezes, de 1 a 3 dentes na beira de cima."""
    rng = t.rng
    s = t.s
    fx, fy, fw, fh = face
    r = diam / 2.0
    if fw < diam or fh < diam:
        return None
    cx = float(rng.uniform(fx + r, fx + fw - r))
    cy = float(rng.uniform(fy + r, fy + fh - r))
    pode = t.mascara_rect(face) & (t.rot == comum.PELE)
    fora = t.disco(cx, cy, r, deform=0.4) & pode
    dentro = t.disco(cx, cy, max(0.6, r * 0.6), deform=0.3) & pode
    borda = fora & ~dentro
    if dentro.sum() == 0 or borda.sum() == 0:
        return None
    nome_b, rgb_b = bordas[int(rng.integers(0, len(bordas)))]
    t.pintar_mascara(borda, nome_b, rgb_b, comum.FERIDA_BORDA)
    t.pintar_mascara(dentro, FUNDO[0], FUNDO[1], comum.BOCA)
    dentes = np.zeros_like(borda)
    if com_dentes:
        ys, xs = np.nonzero(dentro)
        topo = ys.min()
        cols = sorted(set(xs[ys == topo].tolist()))
        for _ in range(int(rng.integers(1, 4))):
            c = int(rng.choice(cols)) if cols else int(xs[0])
            comp = int(rng.integers(1, 3)) * s
            dentes[topo:topo + comp, c:c + 1] = True
        dentes &= dentro
        t.pintar_mascara(dentes, "Dente-amarelado", P["Dente-amarelado"], comum.DENTE)
    info = {"face": face, "fundo": dentro & ~dentes, "borda": borda, "nome_borda": nome_b, "centro": (cx, cy), "diametro": diam}
    t.buracos.append(info)
    return info


def _olhos(t, rng2, olhos, corpo_nome, corpo_rgb, atirando):
    """Os olhos no rosto (a face da frente do corpo, 16 x 16 em (16, 16)): as pálpebras pesadas e as lágrimas; no atirando,
    escancarados (o branco sujo, a íris pequena, as veias de Vermelho-ferida, a borda de Carne-viva)."""
    fx, fy, _fw, _fh = _faces("body")["frente"]
    s = t.s
    lag_nome, lag_rgb = _cor_da_lagrima(corpo_rgb)
    pal_nome, pal_rgb = _palpebra(corpo_nome, corpo_rgb)
    borda_pal = ("Carne-viva", P["Carne-viva"]) if _lu(corpo_rgb) < 70 else ("Vermelho-sangue-seco", P["Vermelho-sangue-seco"])
    olheira = comum.derivar(corpo_rgb, 0.7 if _lu(corpo_rgb) >= 60 else 1.35)
    olheira_nome = corpo_nome + (" (a olheira, x0,7)" if _lu(corpo_rgb) >= 60 else " (a olheira, x1,35)")
    for lado, tipo in enumerate(olhos):
        x0 = fx + (1 if lado == 0 else 9)
        # a olheira funda em volta (metade dos pixels)
        m = t.mascara_rect((x0, fy + 2, 6, 8)) & (t.rot == comum.PELE)
        m &= rng2.random(m.shape) < 0.45
        t.pintar_mascara(m, olheira_nome, olheira, comum.PELE)
        if not atirando:
            ex, ey, ew = x0 + 1, fy + 4, 4
            t.pintar_rect((ex, ey, ew, 3), pal_nome, pal_rgb, comum.OLHO)          # a pálpebra pesada, caída
            t.pintar_rect((ex, ey + 2, ew, 0.5), borda_pal[0], borda_pal[1], comum.OLHO)  # a beira da pálpebra (1 pixel)
            fenda = (ex, ey + 3, ew, 1)
            if tipo == "vazio":
                t.pintar_rect(fenda, FUNDO[0], FUNDO[1], comum.BOCA)
            else:
                t.pintar_rect(fenda, "Dente-amarelado", P["Dente-amarelado"], comum.OLHO)
                ix = ex + int(rng2.integers(0, ew))
                t.pintar_rect((ix, ey + 3, 0.5, 1), FUNDO[0], FUNDO[1], comum.OLHO)
                if tipo == "injetado":
                    t.pintar_rect((ex + int(rng2.integers(0, ew)), ey + 3.5, 0.5, 0.5), "Vermelho-ferida", P["Vermelho-ferida"], comum.OLHO)
            base = ey + 4
            n_lag = int(rng2.integers(1, 3))
        else:
            ex, ey, ew, eh = x0, fy + 3, 6, 6
            t.pintar_rect((ex, ey, ew, eh), "Carne-viva", P["Carne-viva"], comum.OLHO)  # a borda escancarada
            dentro = (ex + 1, ey + 1, ew - 2, eh - 2)
            # os cantos arredondados: o canto de fora volta a ser a pálpebra (o olho não é um quadrado)
            for cx_, cy_ in ((ex, ey), (ex + ew - 1, ey), (ex, ey + eh - 1), (ex + ew - 1, ey + eh - 1)):
                t.pintar_rect((cx_, cy_, 1, 1), pal_nome, pal_rgb, comum.OLHO)
            if tipo == "vazio":
                t.pintar_rect(dentro, FUNDO[0], FUNDO[1], comum.BOCA)
                t.pintar_rect((ex + 1, ey + eh - 2, ew - 2, 0.5), "Vermelho-ferida", P["Vermelho-ferida"], comum.OLHO)
            else:
                t.pintar_rect(dentro, "Dente-amarelado", P["Dente-amarelado"], comum.OLHO)
                for cx_, cy_ in ((ex + 1, ey + 1), (ex + ew - 2, ey + 1), (ex + 1, ey + eh - 2), (ex + ew - 2, ey + eh - 2)):
                    t.pintar_rect((cx_, cy_, 0.5, 0.5) if cx_ == ex + 1 and cy_ == ey + 1 else (cx_ + (0.5 if cx_ > ex + 1 else 0), cy_ + (0.5 if cy_ > ey + 1 else 0), 0.5, 0.5), "Carne-viva", P["Carne-viva"], comum.OLHO)
                # a íris pequena (1 x 1 texel), sorteada longe dos cantos: o olhar torto
                ix = ex + 1.5 + int(rng2.integers(0, 2))
                iy = ey + 1.5 + int(rng2.integers(0, 2))
                t.pintar_rect((ix, iy, 1, 1), FUNDO[0], FUNDO[1], comum.OLHO)
                # as veias (pixels soltos de Vermelho-ferida no branco)
                v = t.mascara_rect(dentro) & (t.rot == comum.OLHO) & (rng2.random(t.rot.shape) < (0.22 if tipo == "injetado" else 0.08))
                v &= ~t.mascara_rect((ix, iy, 1, 1))
                t.pintar_mascara(v, "Vermelho-ferida", P["Vermelho-ferida"], comum.OLHO)
            base = ey + eh
            n_lag = int(rng2.integers(2, 4))
        # as lágrimas: 1 pixel de largura, de 2 a 6 texels para baixo, só sobre a pele
        for _ in range(n_lag):
            col = int((x0 + 1 + float(rng2.uniform(0, 4))) * s)
            comp = int(rng2.integers(2, 7)) * s
            m = np.zeros(t.rot.shape, dtype=bool)
            m[int(base * s):int(base * s) + comp, col:col + 1] = True
            m &= np.isin(t.rot, (comum.PELE, comum.CICATRIZ))
            t.pintar_mascara(m, lag_nome, lag_rgb, comum.ESCORRIDO)


def _boca(t, rng2, corpo_nome, corpo_rgb, atirando):
    """O céu da boca embaixo do corpo, o lábio de cima, o fundo da boca no rosto (atrás da mandíbula) e, no atirando, a garganta.
    ⚑ A ordem importa: o grão usa a semente do corpo, e o que difere no atirando vem por ÚLTIMO (o corpo sai idêntico)."""
    fx, fy, _fw, _fh = _faces("body")["frente"]
    # o céu da boca: embaixo do corpo, a área da mandíbula (z −8 a −3: as 5 últimas linhas da face de baixo, a frente na última)
    bx, by, bw, bh = _faces("body")["baixo"]
    t.pintar_rect((bx + 2, by + bh - 5, 12, 5), "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    t.pintar_rect((bx + 4, by + bh - 4, 8, 3), FUNDO[0], FUNDO[1], comum.BOCA)
    # o lábio de cima (a linha 12 do rosto, y 4 a 5)
    t.pintar_rect((fx + 2, fy + 12, 12, 1), corpo_nome + " (o lábio, x0,7)", comum.derivar(corpo_rgb, 0.7), comum.PELE)
    # o fundo da boca (as linhas 13 a 15: y 5 a 8), a gengiva em cima
    t.pintar_rect((fx + 2, fy + 13, 12, 3), FUNDO[0], FUNDO[1], comum.BOCA)
    t.pintar_rect((fx + 2, fy + 13, 12, 1), "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    if atirando:
        # a garganta em carne viva, no meio
        t.pintar_rect((fx + 6, fy + 14, 4, 2), "Vermelho-ferida", P["Vermelho-ferida"], comum.FERIDA_MIOLO)
        t.pintar_rect((fx + 7, fy + 14.5, 2, 1), "Carne-viva", P["Carne-viva"], comum.FERIDA_BORDA)


def _mandibula(t, corpo_nome, corpo_rgb):
    mj = _faces("dd_mandibula")
    for k, r in mj.items():
        t.pele(r, corpo_nome, corpo_rgb)
    # por dentro (a face de cima): a gengiva e a língua de Carne-viva com o rasgo de Vermelho-ferida
    cx, cy, cw, ch = mj["cima"]
    t.pintar_rect(mj["cima"], "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    t.pintar_rect((cx + 4, cy + 1, cw - 8, ch - 1), "Carne-viva", P["Carne-viva"], comum.FERIDA_BORDA)
    t.pintar_rect((cx + 5.5, cy + 2, 1, ch - 2), "Vermelho-ferida", P["Vermelho-ferida"], comum.FERIDA_MIOLO)
    # o lábio de baixo (a linha de cima da frente, escura) e as rachaduras
    mx, my, mw, mh = mj["frente"]
    t.pintar_rect((mx, my, mw, 1), corpo_nome + " (o lábio, x0,7)", comum.derivar(corpo_rgb, 0.7), comum.PELE)
    vn, vr = _cor_da_veia(corpo_rgb)
    _veias(t, mj["frente"], vn, vr, 2)
    _veias(t, mj["baixo"], vn, vr, 2)


def _tentaculos(t, corpo_nome, corpo_rgb):
    rng = t.rng
    vn, vr = _cor_da_veia(corpo_rgb)
    podre = comum.derivar(corpo_rgb, 0.7 if _lu(corpo_rgb) >= 60 else 1.4)
    podre_nome = corpo_nome + (" (a ponta podre, x0,7)" if _lu(corpo_rgb) >= 60 else " (a ponta podre, x1,4)")
    for k, j in enumerate(COMPRIMENTOS):
        f = _faces("tentacle%d" % k)
        for nome, r in f.items():
            t.pele(r, corpo_nome, corpo_rgb)
        # a ponta podre: as 2 a 3 últimas linhas dos 4 lados, e o fim do tentáculo (a face de baixo) em carne viva
        n = int(rng.integers(2, 4))
        for lado in ("frente", "tras", "direita", "esquerda"):
            x, y, w, h = f[lado]
            t.pintar_rect((x, y + h - n, w, n), podre_nome, podre, comum.PELE)
        t.pintar_rect(f["baixo"], "Carne-viva", P["Carne-viva"], comum.FERIDA_BORDA)
        t.pintar_rect((f["baixo"][0] + 0.5, f["baixo"][1] + 0.5, 1, 1), "Vermelho-ferida", P["Vermelho-ferida"], comum.FERIDA_MIOLO)
        # o corte: uma faixa de carne viva numa altura sorteada, em metade dos tentáculos
        if rng.random() < 0.5:
            yy = int(rng.integers(2, max(3, j - 3)))
            for lado in ("frente", "tras", "direita", "esquerda"):
                x, y, w, h = f[lado]
                t.pintar_rect((x, y + yy, w, 1), "Carne-viva", P["Carne-viva"], comum.FERIDA_BORDA)
                t.pintar_rect((x, y + yy + 1, w, 0.5), "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
        for lado in ("frente", "tras", "direita", "esquerda"):
            if rng.random() < 0.6:
                _veias(t, f[lado], vn, vr, 1)


def _ponta(t):
    f = _faces("dd_ponta_rasgada")
    for k, r in f.items():
        t.pintar_rect(r, "Carne-viva", P["Carne-viva"], comum.FERIDA_BORDA)
        m = t.mascara_rect(r) & (t.rng.random(t.rot.shape) < 0.35)
        t.pintar_mascara(m, "Vermelho-ferida", P["Vermelho-ferida"], comum.FERIDA_MIOLO)
    for k in ("frente", "tras", "direita", "esquerda"):
        x, y, w, h = f[k]
        t.pintar_rect((x, y + h - 1, w, 1), "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
    # o fim arrancado: o osso partido no meio
    x, y, w, h = f["baixo"]
    t.pintar_rect((x + 0.5, y + 0.5, 1, 1), "Branco-osso", P["Branco-osso"], comum.OSSO)


def _tumores(t, corpo_nome, corpo_rgb):
    tn, tr = _cor_do_tumor(corpo_nome, corpo_rgb)
    vn, vr = ("Vermelho-ferida", P["Vermelho-ferida"]) if _lu(tr) >= 85 else ("Carne-viva", P["Carne-viva"])
    for i in (1, 2, 3):
        f = _faces("dd_tumor_%d" % i)
        for k, r in f.items():
            t.pele(r, tn, tr)
        for k in ("tras", "cima", "baixo", "direita", "esquerda"):
            _veias(t, f[k], vn, vr, 1)
        # a ponta para fora (o +z da caixa: a face de trás) com a cratera de pus
        x, y, w, h = f["tras"]
        t.pintar_rect((x + 1.5, y + 1.5, 2, 2), "Pus-sujo", P["Pus-sujo"], comum.PUS)
        t.pintar_rect((x + 2, y + 2, 1, 1), "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.FERIDA_MIOLO)


def _ossos(t):
    for i in (1, 2):
        f = _faces("dd_osso_%d" % i)
        for k, r in f.items():
            t.pintar_rect(r, "Branco-osso", P["Branco-osso"], comum.OSSO)
        # a raiz (a face da frente, enterrada) e o primeiro texel dos lados com o sangue seco; a ponta (a de trás) com o tutano
        t.pintar_rect(f["frente"], "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
        for k in ("cima", "baixo", "direita", "esquerda"):
            x, y, w, h = f[k]
            if w >= h:
                t.pintar_rect((x, y, w * 0.25, h), "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
            else:
                t.pintar_rect((x, y + h * 0.75, w, h * 0.25), "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
        x, y, w, h = f["tras"]
        t.pintar_rect((x + 0.25, y + 0.25, 0.5, 0.5), "Dente-podre", P["Dente-podre"], comum.DENTE_PODRE)


def _uma(indice, escala, atirando):
    nome = "%s_%02d%s" % (CRIATURA, indice + 1, "_atirando" if atirando else "")
    rng = np.random.default_rng(comum.semente("ghast/%02d" % (indice + 1)))
    rng2 = np.random.default_rng(comum.semente("ghast/%02d/olhos" % (indice + 1)))
    corpo_nome, corpo_rgb = FAMILIAS[indice // 2]
    padrao = indice % 2
    t = comum.Tela(DECLARADO[0], DECLARADO[1], DENSIDADE * escala, rng)
    t.buracos = []
    olhos = [OLHOS[int(rng.integers(0, 3))], OLHOS[int(rng.integers(0, 3))]]
    # 1. a pele em tudo
    corpo = _faces("body")
    for k, f in corpo.items():
        t.pele(f, corpo_nome, corpo_rgb)
    # 2. o rosto reservado (os olhos e a boca): marcado como OSSO enquanto os buracos e as feridas vão no resto
    fx, fy, fw, fh = corpo["frente"]
    reservado = t.mascara_rect((fx, fy + 2, fw, fh - 2)) & (t.rot == comum.PELE)
    t.rot[reservado] = comum.OSSO
    reservado_baixo = t.mascara_rect((corpo["baixo"][0] + 1, corpo["baixo"][1] + 10, 14, 6)) & (t.rot == comum.PELE)
    t.rot[reservado_baixo] = comum.OSSO
    # 3. os buracos, em TODAS as faces (o rosto só na faixa de cima)
    bordas = bordas_possiveis(corpo_rgb)
    if padrao == 0:
        n_bur, diam = int(rng.integers(6, 10)), (3.5, 6.0)
    else:
        n_bur, diam = int(rng.integers(10, 15)), (2.0, 4.0)
    pesos = [("cima", 3), ("tras", 3), ("direita", 3), ("esquerda", 3), ("baixo", 2), ("frente", 1)]
    lista = [k for k, p in pesos for _ in range(p)]
    feitos = 0
    tentativas = 0
    while feitos < n_bur and tentativas < n_bur * 8:
        tentativas += 1
        k = lista[int(rng.integers(0, len(lista)))]
        d = float(rng.uniform(*diam))
        if k == "frente":
            d = min(d, 2.5)
        if _buraco(t, corpo[k], d, corpo_rgb, bordas, rng.random() < 0.35) is not None:
            feitos += 1
    # 4. as feridas (3 a 6), as veias e as pústulas
    faces_feridas = [corpo[k] for k in ("cima", "tras", "direita", "esquerda", "baixo")]
    for _ in range(int(rng.integers(3, 7))):
        t.ferida(faces_feridas[int(rng.integers(0, len(faces_feridas)))], corpo_rgb)
    vn, vr = _cor_da_veia(corpo_rgb)
    for k in ("cima", "tras", "direita", "esquerda", "baixo", "frente"):
        _veias(t, corpo[k], vn, vr, int(rng.integers(2, 5)))
    for _ in range(int(rng.integers(1, 4))):
        t.pustulas(faces_feridas[int(rng.integers(0, len(faces_feridas)))])
    # 5. o rosto volta a ser pele
    t.rot[reservado & (t.rot == comum.OSSO)] = comum.PELE
    t.rot[reservado_baixo & (t.rot == comum.OSSO)] = comum.PELE
    # 6. as partes
    _mandibula(t, corpo_nome, corpo_rgb)
    _tentaculos(t, corpo_nome, corpo_rgb)
    _ponta(t)
    _tumores(t, corpo_nome, corpo_rgb)
    _ossos(t)
    t.fileira_de_dentes(_norte("dd_dentes_sup"), para_baixo=True, falha=(0.10, 0.25), podre=(0.0, 0.30))
    t.fileira_de_dentes(_norte("dd_dentes_inf"), para_baixo=False, falha=(0.15, 0.30), podre=(0.0, 0.30))
    # 7. a boca e os olhos (a segunda semente: o corpo sai igual no atirando)
    _boca(t, rng2, corpo_nome, corpo_rgb, atirando)
    _olhos(t, rng2, olhos, corpo_nome, corpo_rgb, atirando)
    legenda = {
        "criatura": CRIATURA,
        "variante": indice,
        "atirando": atirando,
        "familia": {"nome": corpo_nome, "hex": comum.hexa(corpo_rgb), "rgb": list(corpo_rgb), "luma": round(_lu(corpo_rgb), 1)},
        "padrao": PADROES[padrao],
        "olhos": olhos,
        "buracos": len(t.buracos),
        "bordas": sorted({b["nome_borda"] for b in t.buracos}),
        "feridas": len(t.feridas),
        "resumo": "%s %s %s; %s%s" % (corpo_nome, comum.hexa(corpo_rgb), tuple(corpo_rgb), PADROES[padrao], "; ATIRANDO" if atirando else ""),
        "principais": ["corpo: %s %s %s, luma %d" % (corpo_nome, comum.hexa(corpo_rgb), tuple(corpo_rgb), round(_lu(corpo_rgb))),
                       "buracos: %d (%s); o fundo Preto-fuligem #1A1414" % (len(t.buracos), PADROES[padrao]),
                       "bordas: " + ", ".join("%s %s" % (n, comum.hexa(c)) for n, c in bordas),
                       "olhos: %s / %s%s" % (olhos[0], olhos[1], " (escancarados)" if atirando else " (pálpebras caídas)"),
                       "feridas: %d; veias: %s %s" % (len(t.feridas), vn, comum.hexa(vr)),
                       "dentes: Dente-amarelado #CDBB8A; gengiva: Gengiva-escura #5E1A26"],
    }
    tx = comum.Textura(CRIATURA, nome, t, DECLARADO, legenda)
    tx.legenda["cores"] = tx.cores_legenda()
    return tx


def gerar(escala=1):
    """As 24 texturas do ghast: as 12 variantes (a família indice // 2, o padrão indice % 2), cada uma seguida da sua "atirando"."""
    out = []
    for i in range(12):
        out.append(_uma(i, escala, False))
        out.append(_uma(i, escala, True))
    return out
