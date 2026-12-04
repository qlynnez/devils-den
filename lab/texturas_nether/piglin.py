# -*- coding: utf-8 -*-
"""O PIGLIN: as 12 texturas (4 peles x 3 roupas) e as 4 do BRUTO (as 4 peles com a couraça dele), no tamanho declarado 128 x 64 (a
especificação 06, seção 4.1; o ajuste da crítica de arte de 03/12/2026, o doc 21, 12.2).

A tabela `UV` é a mesma do `CamadaDoPiglin.java` (o pytest confere as duas): o nome da parte -> (u, v, w, h, d). Os planos de 1 face
(os dentes, a goela e a tanga) têm d = 0. As partes dos dois lados que dividem a mesma área (o tumor e a ombreira) aparecem uma vez aqui
e duas no Java, com os mesmos números.

O ajuste da crítica (03/12/2026): as peles lívidas e pútridas (cinza-arroxeado, verde-acinzentado, cinza-azulado e pardo necrosado, mais
escuras e menos saturadas: a distância de cor ao piglin do jogo em `delta_das_peles`); os olhos de 3 x 2 com a órbita funda de Preto-fuligem;
a boca larga (a goela escura atrás e as 2 fileiras serrilhadas de dentes de 1 texel, 8 colunas cada); a sobrancelha como o osso da testa
na pele escurecida; POUCAS feridas grandes e de forma lida (o corte com o miolo, o buraco, o osso exposto, a costura) no lugar dos pixels
soltos; a estaca e o tumor maiores.
"""
import io
import math
import os
import zipfile

import numpy as np

from . import comum
from .comum import PALETA_COMUM as P

CRIATURA = "piglin"
DECLARADO = (128, 64)

UV = {
    "head": (0, 0, 10, 8, 8),
    "dd_focinho": (36, 0, 4, 3, 1),
    "dd_mandibula": (36, 4, 8, 2, 3),
    "dd_goela": (48, 9, 8, 4, 0),
    "dd_dentes_sup": (60, 0, 8, 3, 0),
    "dd_dentes_inf": (60, 3, 8, 3, 0),
    "dd_presa_e": (76, 0, 1, 3, 1),
    "dd_presa_d": (80, 0, 1, 3, 1),
    "dd_toco_e": (84, 0, 1, 1, 1),
    "dd_toco_d": (76, 4, 1, 1, 1),
    "dd_sobrancelha_e": (88, 0, 4, 1, 1),
    "dd_sobrancelha_d": (98, 0, 4, 1, 1),
    "dd_tumor": (108, 0, 3, 4, 4),          # o dd_tumor_e e o dd_tumor_d (a mesma área)
    "dd_tanga": (36, 9, 6, 6, 0),
    "body": (0, 16, 8, 12, 4),
    "right_arm": (24, 16, 4, 12, 4),
    "left_arm": (40, 16, 4, 12, 4),
    "right_leg": (56, 16, 4, 12, 4),
    "left_leg": (72, 16, 4, 12, 4),
    "jacket": (0, 32, 8, 12, 4),
    "right_sleeve": (24, 32, 4, 12, 4),
    "left_sleeve": (40, 32, 4, 12, 4),
    "right_pants": (56, 32, 4, 12, 4),
    "left_pants": (72, 32, 4, 12, 4),
    "dd_orelha_inteira_e": (88, 16, 1, 5, 4),
    "dd_orelha_inteira_d": (98, 16, 1, 5, 4),
    "dd_orelha_rasgada_e": (108, 16, 1, 3, 4),
    "dd_orelha_rasgada_d": (118, 16, 1, 3, 4),
    "dd_ombreira": (88, 25, 5, 2, 5),       # o dd_ombreira_e e o dd_ombreira_d (a mesma área)
    "dd_estaca": (88, 32, 2, 2, 16),
}
COMPARTILHADAS = {"dd_tumor": 2, "dd_ombreira": 2}

# As peles (o ajuste da crítica, 03/12/2026): lívidas e pútridas, longe do rosa do piglin do jogo (a mediana da cabeça dele, lida do jar
# só para medir em `delta_das_peles`, é #D59574 (213, 149, 116)); a luma de 78 a 104, para o miolo das feridas se ler pela clareza.
PELES = [
    ("Lívido-arroxeado", (100, 88, 110)),
    ("Verde-pútrido", (98, 108, 84)),
    ("Cinza-azulado-morto", (92, 100, 108)),
    ("Pardo-necrosado", (96, 74, 66)),
]
ROUPAS_CORES = {
    "Couro-podre": (62, 42, 28),
    "Pano-cinza-sujo": (85, 80, 74),
    "Ferrugem": (107, 58, 31),
    "Ouro-sujo": (138, 115, 48),
}
ROUPAS = ["R1 os trapos", "R2 o couro e as tiras", "R3 a cota velha", "R4 a couraça do bruto"]
OLHOS = ["iris", "injetado", "vazio", "inchado"]
TEXTURAS = 12
TEXTURAS_BRUTO = 4

PELE_PARTES = ["head", "dd_focinho", "dd_mandibula", "dd_orelha_inteira_e", "dd_orelha_inteira_d", "dd_orelha_rasgada_e",
               "dd_orelha_rasgada_d", "dd_tumor", "body", "right_arm", "left_arm", "right_leg", "left_leg"]

def paleta():
    """As cores da criatura (a comum e a do piglin), para o teste das cores."""
    d = dict(P)
    for n, c in PELES:
        d[n] = c
    d.update(ROUPAS_CORES)
    return d


def _faces(nome):
    return comum.faces(*UV[nome])


def _norte(nome):
    u, v, w, h, _ = UV[nome]
    return (u, v, w, h)


def _pano(t, rect, nome, rgb, rotulo=comum.ROUPA):
    """O pano/couro manchado (a base e a escura x0,82), sem mistura."""
    t.pele(rect, nome, rgb, rotulo)


def _buracos(t, faces, n, raio=(0.8, 2.2)):
    rng = t.rng
    for _ in range(n):
        fx, fy, fw, fh = faces[int(rng.integers(0, len(faces)))]
        cx = float(rng.uniform(fx + 0.5, fx + fw - 0.5))
        cy = float(rng.uniform(fy + 0.5, fy + fh - 0.5))
        m = t.disco(cx, cy, float(rng.uniform(*raio))) & t.mascara_rect((fx, fy, fw, fh))
        t.apagar(m)


def _barra_desfiada(t, rect, linhas_max=3):
    """A barra de baixo desfiada: cada coluna perde de 0 a `linhas_max` texels de baixo (o alfa 0)."""
    x, y, w, h = t.px(rect)
    s = t.s
    for c in range(x, x + w):
        k = int(t.rng.integers(0, linhas_max * s + 1))
        if k:
            t.rgba[y + h - k:y + h, c] = 0
            t.rot[y + h - k:y + h, c] = comum.NADA


def _roupa(t, r, pele_rgb):
    rng = t.rng
    R = ROUPAS_CORES
    jac = _faces("jacket")
    jac_vis = [jac[k] for k in ("frente", "tras", "direita", "esquerda", "cima")]
    mangas = [_faces("right_sleeve"), _faces("left_sleeve")]
    calcas = [_faces("right_pants"), _faces("left_pants")]
    if r == 0:  # os trapos
        for f in jac.values():
            _pano(t, f, "Pano-cinza-sujo", R["Pano-cinza-sujo"])
        for m in mangas + calcas:
            for f in m.values():
                _pano(t, f, "Pano-cinza-sujo", R["Pano-cinza-sujo"])
        _buracos(t, jac_vis, int(rng.integers(4, 8)))
        for m in mangas:
            _buracos(t, [m["frente"], m["tras"], m["direita"], m["esquerda"]], int(rng.integers(1, 4)))
            for k in ("frente", "tras", "direita", "esquerda"):
                fx, fy, fw, fh = m[k]
                corte = int(rng.integers(5, 9))
                t.apagar(t.mascara_rect((fx, fy + corte, fw, fh - corte)))
                _barra_desfiada(t, (fx, fy, fw, corte), 2)
        for k in ("frente", "tras", "direita", "esquerda"):
            _barra_desfiada(t, jac[k], 3)
        for m in calcas:
            _buracos(t, [m["frente"], m["tras"]], int(rng.integers(1, 3)))
            for k in ("frente", "tras", "direita", "esquerda"):
                fx, fy, fw, fh = m[k]
                corte = int(rng.integers(8, 11))
                t.apagar(t.mascara_rect((fx, fy + corte, fw, fh - corte)))
                _barra_desfiada(t, (fx, fy, fw, corte), 2)
    elif r == 1:  # o couro e as tiras
        for f in jac.values():
            _pano(t, f, "Couro-podre", R["Couro-podre"])
        fx, fy, fw, fh = jac["frente"]
        # o colete aberto na frente: o meio (2 texels) some e mostra o peito ferido
        t.apagar(t.mascara_rect((fx + 3, fy, 2, fh)))
        # as 2 tiras em X (a sombra do couro x0,6) e a fivela de Ouro-sujo no cruzamento
        tira = comum.derivar(R["Couro-podre"], 0.6)
        m = np.zeros(t.rot.shape, dtype=bool)
        s = t.s
        for i in range(fh * s):
            a = int(fx * s + i * (fw * s - s) / (fh * s - 1))
            b = int((fx + fw) * s - s - i * (fw * s - s) / (fh * s - 1))
            yy = fy * s + i
            m[yy, a:a + s] = True
            m[yy, b:b + s] = True
        t.pintar_mascara(m, "Couro-podre (a tira, x0,6)", tira, comum.ROUPA)
        cx = fx + fw // 2 - 1
        cy = fy + fh // 2 - 1
        t.pintar_rect((cx, cy, 2, 2), "Ouro-sujo", R["Ouro-sujo"], comum.METAL)
        tf = jac["tras"]
        m2 = np.zeros(t.rot.shape, dtype=bool)
        for i in range(tf[3] * s):
            a = int(tf[0] * s + i * (tf[2] * s - s) / (tf[3] * s - 1))
            m2[tf[1] * s + i, a:a + s] = True
        t.pintar_mascara(m2, "Couro-podre (a tira, x0,6)", tira, comum.ROUPA)
        _barra_desfiada(t, jac["frente"], 1)
        for m_ in mangas:
            for k, f in m_.items():
                _pano(t, f, "Couro-podre", R["Couro-podre"])
            for k in ("frente", "tras", "direita", "esquerda", "baixo"):
                fx2, fy2, fw2, fh2 = m_[k]
                if k == "baixo":
                    t.apagar(t.mascara_rect(m_[k]))
                    continue
                corte = int(rng.integers(4, 7))  # cortadas no cotovelo
                t.apagar(t.mascara_rect((fx2, fy2 + corte, fw2, fh2 - corte)))
        for m_ in calcas:
            for f in m_.values():
                _pano(t, f, "Couro-podre", R["Couro-podre"])
            _buracos(t, [m_["frente"]], 1, (0.6, 1.4))
            _barra_desfiada(t, m_["frente"], 2)
            _barra_desfiada(t, m_["tras"], 2)
    elif r == 2:  # a cota velha: as faixas de Ferrugem e de Couro-podre, os rebites, o anel de Ouro-sujo num braço
        fer_esc = comum.derivar(R["Ferrugem"], 0.75)
        reb = comum.derivar(R["Ferrugem"], 1.15)

        def faixas(f):
            fx, fy, fw, fh = f
            yy = fy
            k = int(rng.integers(0, 2))
            while yy < fy + fh:
                alt = 2 if k % 2 == 0 else 1
                if k % 2 == 0:
                    _pano(t, (fx, yy, fw, min(alt, fy + fh - yy)), "Ferrugem", R["Ferrugem"])
                else:
                    _pano(t, (fx, yy, fw, min(alt, fy + fh - yy)), "Couro-podre", R["Couro-podre"])
                yy += alt
                k += 1
            # os rebites (a Ferrugem clara x1,15) e a sombra entre as placas (x0,75)
            for _ in range(max(1, fw * fh // 10)):
                x = int(rng.uniform(fx, fx + fw))
                y = int(rng.uniform(fy, fy + fh))
                t.pintar_rect((x, y, 1, 1), "Ferrugem (o rebite, x1,15)", reb, comum.METAL)
            for _ in range(max(1, fw * fh // 14)):
                x = int(rng.uniform(fx, fx + fw))
                y = int(rng.uniform(fy, fy + fh))
                t.pintar_rect((x, y, 1, 1), "Ferrugem (a sombra, x0,75)", fer_esc, comum.METAL)

        for f in jac.values():
            faixas(f)
        _buracos(t, [jac["frente"], jac["tras"]], int(rng.integers(1, 4)), (0.6, 1.5))
        for m_ in mangas:
            for f in m_.values():
                faixas(f)
            for k in ("frente", "tras", "direita", "esquerda"):
                fx2, fy2, fw2, fh2 = m_[k]
                corte = int(rng.integers(7, 11))
                t.apagar(t.mascara_rect((fx2, fy2 + corte, fw2, fh2 - corte)))
            t.apagar(t.mascara_rect(m_["baixo"]))
        lado = mangas[int(rng.integers(0, 2))]
        linha = int(rng.integers(2, 5))
        for k in ("frente", "tras", "direita", "esquerda"):
            fx2, fy2, fw2, fh2 = lado[k]
            t.pintar_rect((fx2, fy2 + linha, fw2, 1), "Ouro-sujo", R["Ouro-sujo"], comum.METAL)
        for m_ in calcas:
            for f in m_.values():
                _pano(t, f, "Couro-podre", R["Couro-podre"])
            # a joelheira de Ferrugem
            fx2, fy2, fw2, fh2 = m_["frente"]
            _pano(t, (fx2, fy2 + 5, fw2, 3), "Ferrugem", R["Ferrugem"])
            _barra_desfiada(t, m_["frente"], 2)
            _barra_desfiada(t, m_["tras"], 2)
    else:  # R4, a couraça do BRUTO: o couro escuro (x0,7) com 2 placas de Ferrugem no peito, a placa grande nas costas, o cinto com a
        # fivela de Ouro-sujo; os braços NUS (as mangas somem: as cicatrizes e as costuras do bruto aparecem); as calças com as joelheiras
        couro = comum.derivar(R["Couro-podre"], 0.7)
        reb = comum.derivar(R["Ferrugem"], 1.15)
        for f in jac.values():
            _pano(t, f, "Couro-podre (a couraça, x0,7)", couro)
        fx, fy, fw, fh = jac["frente"]
        for px_ in (fx + 1, fx + 4):
            _pano(t, (px_, fy + 1, 3, 6), "Ferrugem", R["Ferrugem"])
            t.pintar_rect((px_, fy + 1, 1, 1), "Ferrugem (o rebite, x1,15)", reb, comum.METAL)
            t.pintar_rect((px_ + 2, fy + 6, 1, 1), "Ferrugem (o rebite, x1,15)", reb, comum.METAL)
        t.pintar_rect((fx, fy + 8, fw, 1), "Couro-podre (a tira, x0,6)", comum.derivar(R["Couro-podre"], 0.6), comum.ROUPA)
        t.pintar_rect((fx + 3, fy + 8, 2, 1), "Ouro-sujo", R["Ouro-sujo"], comum.METAL)
        tx_, ty_, tw_, th_ = jac["tras"]
        _pano(t, (tx_ + 1, ty_ + 1, tw_ - 2, 7), "Ferrugem", R["Ferrugem"])
        _buracos(t, [jac["frente"], jac["tras"]], int(rng.integers(1, 3)), (0.6, 1.2))
        _barra_desfiada(t, jac["frente"], 2)
        _barra_desfiada(t, jac["tras"], 2)
        for m_ in mangas:
            for f in m_.values():
                t.apagar(t.mascara_rect(f))
        for m_ in calcas:
            for f in m_.values():
                _pano(t, f, "Couro-podre (a couraça, x0,7)", couro)
            fx2, fy2, fw2, fh2 = m_["frente"]
            _pano(t, (fx2, fy2 + 5, fw2, 3), "Ferrugem", R["Ferrugem"])
            _barra_desfiada(t, m_["frente"], 2)
            _barra_desfiada(t, m_["tras"], 2)
    # o lado de baixo da jaqueta e das calças (dentro) some: a pele aparece por baixo
    t.apagar(t.mascara_rect(jac["baixo"]))
    for m_ in calcas + mangas:
        t.apagar(t.mascara_rect(m_["baixo"]))


# ---------------------------------------------------------------------------------------------------------------- as feridas (a 1x lida)


def _dilatar(m, n):
    """A máscara crescida de `n` pixels (a vizinhança quadrada), sem dar a volta na borda da imagem."""
    out = m.copy()
    H, W = m.shape
    ys, xs = np.nonzero(m)
    for dy in range(-n, n + 1):
        for dx in range(-n, n + 1):
            yy = ys + dy
            xx = xs + dx
            ok = (yy >= 0) & (yy < H) & (xx >= 0) & (xx < W)
            out[yy[ok], xx[ok]] = True
    return out


def _miolo(rng, pele_rgb, nomes):
    """O miolo da ferida entre `nomes` que fica a >= 36 de luma da pele (a régua é 30; a folga do grão)."""
    pl = float(comum.luma(pele_rgb))
    bons = [n for n in nomes if abs(float(comum.luma(P[n])) - pl) >= 36]
    n = bons[int(rng.integers(0, len(bons)))] if bons else "Preto-fuligem"
    return n, P[n]


def _registrar(t, face, miolo, nome_m, cx, cy, diam, forma):
    t.feridas.append({"face": face, "miolo": miolo, "nome_miolo": nome_m, "centro": (cx, cy), "diametro": diam, "forma": forma})


def _escorrer(t, m, face, comp_max=4):
    """O sangue escorrido PARA BAIXO, de 1 a `comp_max` texels, a partir do pixel mais baixo da ferida (1 coluna)."""
    rng = t.rng
    s = t.s
    ys, xs = np.nonzero(m)
    if len(ys) == 0:
        return
    k = int(np.argmax(ys))
    col = int(xs[k])
    comp = int(rng.integers(1, comp_max + 1)) * s
    d = np.zeros_like(m)
    d[ys[k] + 1:ys[k] + 1 + comp, col:col + max(1, s // 2)] = True
    d &= t.mascara_rect(face) & (t.rot == comum.PELE)
    t.pintar_mascara(d, "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)


def _centro(rng, face, margem):
    fx, fy, fw, fh = face
    mx = min(margem, fw / 2.0)
    my = min(margem, fh / 2.0)
    return float(rng.uniform(fx + mx, fx + fw - mx)), float(rng.uniform(fy + my, fy + fh - my))


def _corte(t, face, pele_rgb):
    """O CORTE: um talho reto de 3,5 a 7 texels com o miolo de 1 pixel (Vermelho-sangue-seco ou Preto-fuligem) e a borda de Carne-viva
    em volta (a 1x: 3 texels de largura, o que se lê a 6 blocos); metade escorre."""
    fx, fy, fw, fh = face
    if fw < 3 or fh < 3:
        return
    rng = t.rng
    s = t.s
    comp = float(rng.uniform(3.5, max(3.6, min(7.0, max(fw, fh) - 1.0))))
    ang = float(rng.uniform(0, math.pi))
    cx, cy = _centro(rng, face, 1.5)
    m = np.zeros(t.rot.shape, dtype=bool)
    H, W = m.shape
    for k in np.linspace(-comp / 2, comp / 2, int(comp * s * 3) + 2):
        x = int((cx + k * math.cos(ang)) * s)
        y = int((cy + k * math.sin(ang)) * s)
        if 0 <= x < W and 0 <= y < H:
            m[y, x] = True
    na_face = t.mascara_rect(face) & (t.rot == comum.PELE)
    miolo = m & na_face
    if miolo.sum() < 2 * s:
        return
    borda = _dilatar(miolo, s) & na_face & ~miolo
    nome_m, rgb_m = _miolo(rng, pele_rgb, ["Vermelho-sangue-seco", "Preto-fuligem", "Vermelho-ferida"])
    t.pintar_mascara(borda, "Carne-viva", P["Carne-viva"], comum.FERIDA_BORDA)
    t.pintar_mascara(miolo, nome_m, rgb_m, comum.FERIDA_MIOLO)
    if rng.random() < 0.5:
        _escorrer(t, miolo | borda, face)
    _registrar(t, face, miolo, nome_m, cx, cy, comp, "corte")


def _buraco(t, face, pele_rgb):
    """O BURACO: o miolo de Preto-fuligem (2 a 3 texels) com o anel de Carne-viva."""
    fx, fy, fw, fh = face
    if fw < 4 or fh < 4:
        return
    rng = t.rng
    r = float(rng.uniform(1.4, 2.1))
    cx, cy = _centro(rng, face, r)
    na_face = t.mascara_rect(face) & (t.rot == comum.PELE)
    fora = t.disco(cx, cy, r, deform=0.3) & na_face
    miolo = t.disco(cx, cy, r * 0.58, deform=0.2) & na_face
    if miolo.sum() == 0:
        return
    t.pintar_mascara(fora & ~miolo, "Carne-viva", P["Carne-viva"], comum.FERIDA_BORDA)
    t.pintar_mascara(miolo, "Preto-fuligem", P["Preto-fuligem"], comum.FERIDA_MIOLO)
    if rng.random() < 0.4:
        _escorrer(t, fora, face, 3)
    _registrar(t, face, miolo, "Preto-fuligem", cx, cy, 2 * r, "buraco")


def _osso(t, face, pele_rgb):
    """O OSSO EXPOSTO: a carne aberta (o miolo de Vermelho-ferida, ou de Vermelho-sangue-seco na pele escura) com a borda de Carne-viva e,
    no meio, 1 a 2 texels de Branco-osso."""
    fx, fy, fw, fh = face
    if fw < 4 or fh < 4:
        return
    rng = t.rng
    s = t.s
    r = float(rng.uniform(1.6, 2.3))
    cx, cy = _centro(rng, face, r)
    na_face = t.mascara_rect(face) & (t.rot == comum.PELE)
    fora = t.disco(cx, cy, r, deform=0.35) & na_face
    dentro = t.disco(cx, cy, r * 0.66, deform=0.25) & na_face
    if dentro.sum() < 2:
        return
    nome_m, rgb_m = _miolo(rng, pele_rgb, ["Vermelho-ferida", "Vermelho-sangue-seco"])
    t.pintar_mascara(fora & ~dentro, "Carne-viva", P["Carne-viva"], comum.FERIDA_BORDA)
    t.pintar_mascara(dentro, nome_m, rgb_m, comum.FERIDA_MIOLO)
    o = np.zeros_like(dentro)
    ox, oy = int(cx * s), int(cy * s)
    larg = s * int(rng.integers(1, 3))
    o[oy:oy + s, ox - larg // 2:ox - larg // 2 + larg] = True
    o &= dentro
    t.pintar_mascara(o, "Branco-osso", P["Branco-osso"], comum.OSSO)
    _registrar(t, face, dentro & ~o, nome_m, cx, cy, 2 * r, "osso")


def _costura(t, face, pele_nome, pele_rgb):
    """A COSTURA: a cicatriz reta (a pele -32 de luma) com os pontos de Preto-fuligem atravessados a cada 2 texels."""
    fx, fy, fw, fh = face
    if fw < 4 and fh < 4:
        return
    rng = t.rng
    s = t.s
    comp = float(rng.uniform(3.5, max(3.6, min(7.0, max(fw, fh) - 0.5))))
    vertical = fh >= fw if rng.random() < 0.7 else fh < fw
    cx, cy = _centro(rng, face, 1.5)
    cor = comum.derivar(pele_rgb, comum.fator_para_luma(pele_rgb, 32))
    nome = "%s (a costura, -32 de luma)" % pele_nome
    linha = np.zeros(t.rot.shape, dtype=bool)
    pontos = np.zeros_like(linha)
    n = int(comp)
    for i in range(n):
        if vertical:
            x, y = cx, cy - comp / 2 + i
        else:
            x, y = cx - comp / 2 + i, cy
        px, py = int(x * s), int(y * s)
        linha[py:py + s, px:px + s] = True
        if i % 2 == 1:
            if vertical:
                pontos[py:py + s, px - s:px + 2 * s] = True
            else:
                pontos[py - s:py + 2 * s, px:px + s] = True
    na_face = t.mascara_rect(face) & (t.rot == comum.PELE)
    t.pintar_mascara(linha & na_face, nome, cor, comum.CICATRIZ)
    t.pintar_mascara(pontos & na_face & ~linha, "Preto-fuligem", P["Preto-fuligem"], comum.CICATRIZ)


FORMAS_CABECA = [(_corte, 0.40), (_buraco, 0.30), (_osso, 0.30)]
FORMAS_CORPO = [(_corte, 0.50), (_osso, 0.30), (_buraco, 0.20)]


def _sortear(rng, formas):
    r = rng.random()
    a = 0.0
    for f, p in formas:
        a += p
        if r < a:
            return f
    return formas[-1][0]


def _faces_visiveis():
    """As faces onde as feridas se VEEM no jogo: a cabeça (a frente, os lados e o alto), os antebraços (abaixo do cotovelo: as mangas
    cortadas), as canelas (abaixo do joelho: as calças cortadas) e o peito (o colete aberto e os buracos dos trapos)."""
    hd = _faces("head")
    cabeca = [hd["frente"], hd["direita"], hd["esquerda"], hd["cima"], hd["direita"], hd["esquerda"]]
    corpo = []
    for parte in ("right_arm", "left_arm"):
        f = _faces(parte)
        for k in ("frente", "tras", "direita", "esquerda"):
            x, y, w, h = f[k]
            corpo.append((x, y + 5, w, h - 5))
    for parte in ("right_leg", "left_leg"):
        f = _faces(parte)
        for k in ("frente", "direita", "esquerda"):
            x, y, w, h = f[k]
            corpo.append((x, y + 7, w, h - 7))
    bd = _faces("body")
    corpo += [bd["frente"], bd["frente"], bd["tras"]]
    return cabeca, corpo


# ---------------------------------------------------------------------------------------------------------------- o rosto


def _olho(t, rect, tipo):
    """Um olho de 3 x 2 texels. 'iris': o olho de bode de Pus-sujo com a pupila em fenda de Preto-fuligem (1 x 2); 'injetado': o
    branco de Branco-osso riscado de Vermelho-ferida e a pupila de 1 texel; 'vazio': a órbita oca de Preto-fuligem (a borda dela é a Carne-viva, em `_rosto`);
    'inchado': a pálpebra de Carne-viva fechada, com a fenda de Vermelho-sangue-seco."""
    rng = t.rng
    s = t.s
    x, y, w, h = t.px(rect)
    m = np.zeros(t.rot.shape, dtype=bool)
    m[y:y + h, x:x + w] = True
    if tipo == "vazio":
        t.pintar_mascara(m, "Preto-fuligem", P["Preto-fuligem"], comum.OLHO)
        return
    if tipo == "inchado":
        t.pintar_mascara(m, "Carne-viva", P["Carne-viva"], comum.OLHO)
        d = np.zeros_like(m)
        d[y + h - s:y + h, x:x + w] = True
        t.pintar_mascara(d, "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.OLHO)
        return
    if tipo == "injetado":
        t.pintar_mascara(m, "Branco-osso", P["Branco-osso"], comum.OLHO)
        v = m & (t.rng.random(m.shape) < 0.45)
        t.pintar_mascara(v, "Vermelho-ferida", P["Vermelho-ferida"], comum.OLHO)
        ix = x + s * int(rng.integers(0, w // s))
        iy = y + s * int(rng.integers(0, h // s))
        d = np.zeros_like(m)
        d[iy:iy + s, ix:ix + s] = True
    else:
        # a íris: o olho de bode, todo de Pus-sujo, com a pupila em FENDA de Preto-fuligem (1 x 2) numa coluna sorteada
        t.pintar_mascara(m, "Pus-sujo", P["Pus-sujo"], comum.OLHO)
        ix = x + s * int(rng.integers(0, w // s))
        d = np.zeros_like(m)
        d[y:y + h, ix:ix + s] = True
    t.pintar_mascara(d, "Preto-fuligem", P["Preto-fuligem"], comum.OLHO)


def _fileira(t, rect, para_baixo):
    """A FILEIRA SERRILHADA (o ajuste da crítica): a gengiva numa linha e os dentes de 1 PIXEL de largura (8 por fileira na 1x, 16 na 2x),
    as alturas desiguais (o vizinho nunca da mesma altura), as falhas (o alfa 0: a goela escura aparece) e os podres de Dente-podre."""
    rng = t.rng
    s = t.s
    x, y, w, h = t.px(rect)
    gl = s
    gengiva = np.zeros(t.rot.shape, dtype=bool)
    if para_baixo:
        gengiva[y:y + gl, x:x + w] = True
    else:
        gengiva[y + h - gl:y + h, x:x + w] = True
    t.pintar_mascara(gengiva, "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    alt_max = h - gl
    while True:
        dentes = np.zeros_like(gengiva)
        podres = np.zeros_like(gengiva)
        n = 0
        ant = -1
        for c in range(x, x + w):
            if ant != 0 and rng.random() < 0.2:
                ant = 0
                continue
            opcoes = [a for a in range(max(1, s // 2), alt_max + 1) if a != ant] or [alt_max]
            alt = opcoes[int(rng.integers(0, len(opcoes)))]
            ant = alt
            col = np.zeros_like(gengiva)
            if para_baixo:
                col[y + gl:y + gl + alt, c] = True
            else:
                col[y + h - gl - alt:y + h - gl, c] = True
            if rng.random() < 0.25:
                podres |= col
            else:
                dentes |= col
                if alt > max(1, s // 2):
                    # a RAIZ escura do dente alto (o ajuste de 04/12/2026, depois das fotos): sem ela, a linha de base dos dentes
                    # vizinhos virava uma barra creme contínua e a fileira lia como 4 fendas, não como 8 dentes; com a raiz de
                    # Dente-podre no alto e o creme no baixo, a base alterna claro e escuro e cada dente aparece sozinho
                    raiz = np.zeros_like(gengiva)
                    if para_baixo:
                        raiz[y + gl, c] = True
                    else:
                        raiz[y + h - gl - 1, c] = True
                    dentes &= ~raiz
                    podres |= raiz
            n += 1
        if n >= max(5, w * 5 // 8) and dentes.any():
            break
    t.pintar_mascara(dentes, "Dente-amarelado", P["Dente-amarelado"], comum.DENTE)
    t.pintar_mascara(podres, "Dente-podre", P["Dente-podre"], comum.DENTE_PODRE)
    t.dentes.append({"rect": rect, "dentes": dentes, "podres": podres, "gengiva": gengiva, "quantos": n})


def _rosto(t, pele_nome, pele_rgb, olhos):
    rng = t.rng
    hd = _faces("head")
    fx, fy, fw, fh = hd["frente"]  # (8, 8, 10, 8)
    # a boca larga: a linha de baixo do rosto (atrás da goela) e os cantos dos 2 lados do focinho
    t.pintar_rect((fx + 1, fy + 7, 8, 1), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    t.pintar_rect((fx + 1, fy + 6, 2, 1), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    t.pintar_rect((fx + 7, fy + 6, 2, 1), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    # o céu da boca: as 3 linhas da frente da face de baixo da cabeça (a frente é a última linha da faixa)
    bx, by, bw, bh = hd["baixo"]
    t.pintar_rect((bx + 1, by + bh - 3, bw - 2, 3), "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    t.pintar_rect((bx + 3, by + bh - 2, bw - 6, 1), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    # os olhos de 3 x 2, afastados (as colunas 0 a 2 e 7 a 9, as linhas 3 e 4), na ÓRBITA funda de 1 texel: Preto-fuligem (o 'vazio' tem
    # a borda de Carne-viva); a órbita continua na 1a coluna da face do lado. A pele em volta afunda (a olheira, x0,6).
    fundo = comum.derivar(pele_rgb, 0.6)
    dx, dy, dw, dh = hd["direita"]
    ex_, ey_, ew_, eh_ = hd["esquerda"]
    for k, (ex, col_lado) in enumerate(((fx, dx + dw - 1), (fx + 7, ex_))):
        tipo = olhos[k]
        orb_nome, orb = ("Carne-viva", P["Carne-viva"]) if tipo == "vazio" else ("Preto-fuligem", P["Preto-fuligem"])
        m = t.mascara_rect((ex - 1, fy + 2, 5, 4)) & t.mascara_rect((fx, fy, fw, fh)) & ~t.mascara_rect((ex, fy + 3, 3, 2))
        olheira = t.mascara_rect((ex - 2, fy + 1, 7, 6)) & t.mascara_rect((fx, fy, fw, fh)) & ~m & ~t.mascara_rect((ex, fy + 3, 3, 2))
        olheira &= (t.rot == comum.PELE) & (rng.random(m.shape) < 0.55)
        t.pintar_mascara(olheira, pele_nome + " (a olheira, x0,6)", fundo, comum.PELE)
        t.pintar_mascara(m, orb_nome, orb, comum.OLHO)
        t.pintar_rect((col_lado, fy + 2, 1, 4), orb_nome, orb, comum.OLHO)
        _olho(t, (ex, fy + 3, 3, 2), tipo)
        if tipo == "vazio":
            # o vazio escorre: 1 a 3 texels de Vermelho-sangue-seco abaixo da órbita
            c = ex + int(rng.integers(0, 3))
            t.pintar_rect((c, fy + 6, 1, 1), "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
    # o focinho: as narinas de 1 x 2 e, em 1 de cada 3, a narina rasgada
    nx, ny, nw, nh = _faces("dd_focinho")["frente"]
    t.pintar_rect((nx, ny + 1, 1, 2), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    t.pintar_rect((nx + 3, ny + 1, 1, 2), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    if rng.random() < 1 / 3:
        lado = nx + 1 if rng.random() < 0.5 else nx + 2
        t.pintar_rect((lado, ny + 1, 1, 2), "Vermelho-ferida", P["Vermelho-ferida"], comum.FERIDA_MIOLO)
    # a goela (o plano atrás dos dentes): Preto-fuligem, os cantos de cima de Gengiva-escura e a garganta com o sangue seco
    gx, gy, gw, gh = _faces("dd_goela")["frente"]
    t.pintar_rect((gx, gy, gw, gh), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    t.pintar_rect((gx, gy, 2, 1), "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    t.pintar_rect((gx + gw - 2, gy, 2, 1), "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    g = t.mascara_rect((gx + 1, gy + 2, gw - 2, 2)) & (rng.random(t.rot.shape) < 0.25)
    t.pintar_mascara(g, "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.BOCA)
    # a mandíbula: o lábio de baixo (a pele x0,55) e, por dentro (a face de cima), a gengiva e a língua de Carne-viva
    mj = _faces("dd_mandibula")
    mx, my, mw, mh = mj["frente"]
    t.pintar_rect((mx, my, mw, 1), pele_nome + " (o lábio, x0,55)", comum.derivar(pele_rgb, 0.55), comum.PELE)
    t.pintar_rect(mj["cima"], "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    cx, cy, cw, ch = mj["cima"]
    t.pintar_rect((cx + 2, cy, cw - 4, ch - 1), "Carne-viva", P["Carne-viva"], comum.FERIDA_BORDA)
    t.pintar_rect((cx + 3, cy, 2, ch - 1), "Vermelho-ferida", P["Vermelho-ferida"], comum.FERIDA_MIOLO)


def _detalhes(t, pele_nome, pele_rgb):
    rng = t.rng
    s = t.s
    # os dentes: as 2 fileiras serrilhadas (os de cima apontam para baixo)
    _fileira(t, _norte("dd_dentes_sup"), para_baixo=True)
    _fileira(t, _norte("dd_dentes_inf"), para_baixo=False)
    # as presas (o Dente-amarelado, a raiz de Dente-podre) e os tocos (o Dente-podre, a ponta partida de Branco-osso)
    for nome in ("dd_presa_e", "dd_presa_d"):
        f = _faces(nome)
        for k, r in f.items():
            t.pintar_rect(r, "Dente-amarelado", P["Dente-amarelado"], comum.DENTE)
        for k in ("frente", "tras", "direita", "esquerda"):
            x, y, w, h = f[k]
            t.pintar_rect((x, y + h - 1, w, 1), "Dente-podre", P["Dente-podre"], comum.DENTE_PODRE)
    for nome in ("dd_toco_e", "dd_toco_d"):
        for k, r in _faces(nome).items():
            t.pintar_rect(r, "Dente-podre", P["Dente-podre"], comum.DENTE_PODRE)
        t.pintar_rect(_faces(nome)["cima"], "Branco-osso", P["Branco-osso"], comum.OSSO)
    # as sobrancelhas: o OSSO DA TESTA inchado na pele escurecida (x0,62), o alto mais claro (x0,75) e a face de baixo funda (x0,4)
    for nome in ("dd_sobrancelha_e", "dd_sobrancelha_d"):
        f = _faces(nome)
        for k, r in f.items():
            t.pele(r, pele_nome + " (o osso da testa, x0,62)", comum.derivar(pele_rgb, 0.62), comum.PELE)
        t.pintar_rect(f["cima"], pele_nome + " (o osso da testa, alto, x0,75)", comum.derivar(pele_rgb, 0.75), comum.PELE)
        t.pintar_rect(f["baixo"], pele_nome + " (o osso da testa, embaixo, x0,4)", comum.derivar(pele_rgb, 0.4), comum.PELE)
    # o tumor: a carne inchada de Carne-viva (se separa da pele cinza de longe) com as veias de Vermelho-ferida, a racha e o pus
    tu = _faces("dd_tumor")
    for k, r in tu.items():
        t.pele(r, "Carne-viva", P["Carne-viva"], comum.PELE)
    for k in ("frente", "tras", "esquerda", "direita", "cima"):
        x, y, w, h = tu[k]
        for _ in range(2):
            vx = x + float(rng.uniform(0, w))
            m = np.zeros(t.rot.shape, dtype=bool)
            for i in range(int(h * s)):
                xi = int((vx + 0.6 * math.sin(i / s * 1.7 + vx)) * s)
                m[y * s + i, max(x * s, min(xi, (x + w) * s - 1))] = True
            t.pintar_mascara(m & (t.rot == comum.PELE), "Vermelho-ferida", P["Vermelho-ferida"], comum.CICATRIZ)
    t.pintar_rect((tu["frente"][0] + 1, tu["frente"][1] + 1, 1, 2), "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.FERIDA_BORDA)
    t.pustulas(tu["esquerda"])
    t.pustulas(tu["direita"])
    # as orelhas rasgadas: o recorte (o alfa 0) num canto das faces grandes, a borda em Carne-viva
    for nome in ("dd_orelha_rasgada_e", "dd_orelha_rasgada_d"):
        f = _faces(nome)
        for k in ("direita", "esquerda"):
            x, y, w, h = f[k]
            m = t.disco(x + w * float(rng.uniform(0.2, 0.8)), y + h, float(rng.uniform(1.0, 1.8))) & t.mascara_rect(f[k])
            t.apagar(m)
            borda = t.mascara_rect((x, y + h - 2, w, 1)) & (t.rot == comum.PELE)
            t.pintar_mascara(borda, "Carne-viva", P["Carne-viva"], comum.FERIDA_BORDA)
    # o brinco de Ouro-sujo numa orelha (metade das texturas)
    if rng.random() < 0.5:
        nome = ["dd_orelha_inteira_e", "dd_orelha_inteira_d"][int(rng.integers(0, 2))]
        x, y, w, h = _faces(nome)["direita"]
        t.pintar_rect((x + int(rng.integers(0, w)), y + h - 1, 1, 1), "Ouro-sujo", ROUPAS_CORES["Ouro-sujo"], comum.METAL)
    # a estaca (2 x 2 x 16): a madeira lascada CLARA (o Couro-podre x2,1, que se separa da roupa escura) com os veios (x1,3), o terço do
    # meio (dentro do corpo) e as pontas de sangue
    es = _faces("dd_estaca")
    madeira = comum.derivar(ROUPAS_CORES["Couro-podre"], 2.1)
    for k, r in es.items():
        t.pele(r, "Couro-podre (a madeira lascada, x2,1)", madeira, comum.ROUPA)
    veio = comum.derivar(ROUPAS_CORES["Couro-podre"], 1.3)
    for k in ("direita", "esquerda"):
        x, y, w, h = es[k]
        t.pintar_rect((x, y + int(rng.integers(0, h)), w, 1), "Couro-podre (o veio, x1,3)", veio, comum.ROUPA)
        t.pintar_rect((x + 5, y, 6, h), "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
        t.pintar_rect((x, y, 2, h), "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
        t.pintar_rect((x + w - 2, y, 2, h), "Vermelho-ferida", P["Vermelho-ferida"], comum.ESCORRIDO)
    for k in ("cima", "baixo"):
        x, y, w, h = es[k]
        t.pintar_rect((x, y + 5, w, 6), "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
        t.pintar_rect((x, y, w, 2), "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
        t.pintar_rect((x, y + h - 2, w, 2), "Vermelho-ferida", P["Vermelho-ferida"], comum.ESCORRIDO)
    for k in ("frente", "tras"):
        t.pintar_rect(es[k], "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
    # a ombreira: a placa de Ferrugem com a borda escura e 2 rebites de Ouro-sujo
    om = _faces("dd_ombreira")
    for k, r in om.items():
        t.pele(r, "Ferrugem", ROUPAS_CORES["Ferrugem"], comum.METAL)
    x, y, w, h = om["cima"]
    t.pintar_rect((x + 1, y + 1, 1, 1), "Ouro-sujo", ROUPAS_CORES["Ouro-sujo"], comum.METAL)
    t.pintar_rect((x + w - 2, y + h - 2, 1, 1), "Ouro-sujo", ROUPAS_CORES["Ouro-sujo"], comum.METAL)
    # a tanga: o pano ou o couro com a barra desfiada
    tg = _norte("dd_tanga")
    if rng.random() < 0.5:
        _pano(t, tg, "Pano-cinza-sujo", ROUPAS_CORES["Pano-cinza-sujo"])
    else:
        _pano(t, tg, "Couro-podre", ROUPAS_CORES["Couro-podre"])
    _barra_desfiada(t, tg, 3)
    _buracos(t, [tg], 1, (0.5, 1.0))


def _uma(indice, escala):
    nome = "%s_%02d" % (CRIATURA, indice + 1)
    rng = np.random.default_rng(comum.semente("piglin/%02d" % (indice + 1)))
    bruto = indice >= TEXTURAS
    if bruto:
        pele_nome, pele_rgb = PELES[indice - TEXTURAS]
        r = 3
    else:
        pele_nome, pele_rgb = PELES[indice // 3]
        r = indice % 3
    t = comum.Tela(DECLARADO[0], DECLARADO[1], escala, rng)
    # 1. a pele em todas as partes de pele
    for parte in PELE_PARTES:
        for k, f in _faces(parte).items():
            t.pele(f, pele_nome, pele_rgb)
    olhos = [OLHOS[int(rng.integers(0, 4))], OLHOS[int(rng.integers(0, 4))]]
    # 2. as feridas: POUCAS e grandes, de forma lida (o corte, o buraco, o osso), onde se veem; o bruto tem 2 a mais
    cabeca, corpo = _faces_visiveis()
    n_cab = int(rng.integers(1, 3))
    n_corpo = int(rng.integers(3, 5)) + (2 if bruto else 0)
    for faces, formas, n in ((cabeca, FORMAS_CABECA, n_cab), (corpo, FORMAS_CORPO, n_cab + n_corpo)):
        tentativas = 0
        usadas = set()
        while len(t.feridas) < n and tentativas < 60:  # a ferida que não coube (a face pequena, já pintada) se sorteia de novo
            f = faces[int(rng.integers(0, len(faces)))]
            tentativas += 1
            if f in usadas and tentativas < 40:  # uma ferida por face: grandes e separadas, não um borrão
                continue
            usadas.add(f)
            _sortear(rng, formas)(t, f, pele_rgb)
    # 3. as costuras (1 a 2; o bruto 3 a 4), as cicatrizes finas (0 a 2; o bruto 4 a 6) e as pústulas (0 a 1 grupo)
    todas = cabeca + corpo
    for _ in range(int(rng.integers(3, 5)) if bruto else int(rng.integers(1, 3))):
        _costura(t, todas[int(rng.integers(0, len(todas)))], pele_nome, pele_rgb)
    for _ in range(int(rng.integers(4, 7)) if bruto else int(rng.integers(0, 3))):
        t.cicatriz(todas[int(rng.integers(0, len(todas)))], pele_nome, pele_rgb)
    for _ in range(int(rng.integers(0, 2))):
        t.pustulas(todas[int(rng.integers(0, len(todas)))])
    # 4. o rosto, os detalhes e a roupa
    _rosto(t, pele_nome, pele_rgb, olhos)
    _detalhes(t, pele_nome, pele_rgb)
    _roupa(t, r, pele_rgb)
    formas = {}
    for f in t.feridas:
        formas[f["forma"]] = formas.get(f["forma"], 0) + 1
    dentes = sum(d["quantos"] for d in t.dentes)
    legenda = {
        "criatura": CRIATURA,
        "variante": indice,
        "bruto": bruto,
        "pele": {"nome": pele_nome, "hex": comum.hexa(pele_rgb), "rgb": list(pele_rgb), "luma": round(float(comum.luma(pele_rgb)), 1)},
        "roupa": ROUPAS[r],
        "olhos": olhos,
        "feridas": len(t.feridas),
        "formas": formas,
        "dentes": dentes,
        "resumo": "%spele %s %s; %s" % ("BRUTO; " if bruto else "", pele_nome, comum.hexa(pele_rgb), ROUPAS[r]),
        "principais": ["pele: %s %s %s" % (pele_nome, comum.hexa(pele_rgb), tuple(pele_rgb)),
                       "roupa: " + ROUPAS[r],
                       "olhos: %s / %s" % tuple(olhos),
                       "feridas: %d (%s)" % (len(t.feridas), ", ".join("%s %d" % kv for kv in sorted(formas.items()))),
                       "dentes: %d de 1 texel (Dente-amarelado #CDBB8A, os podres Dente-podre #6F5E33)" % dentes],
    }
    tx = comum.Textura(CRIATURA, nome, t, DECLARADO, legenda)
    tx.legenda["cores"] = tx.cores_legenda()
    return tx


def gerar(escala=1):
    """As 16 texturas: as 12 do piglin (a variante 0 a 11 = a pele indice // 3, a roupa indice % 3) e as 4 do bruto (12 a 15 = a pele
    indice - 12, a couraça)."""
    return [_uma(i, escala) for i in range(TEXTURAS + TEXTURAS_BRUTO)]


# ---------------------------------------------------------------------------------------------------------------- a distância de cor

# As peles de antes do ajuste (03/12/2026, o commit e7031167), só para a medida de comparação.
PELES_DE_ANTES = [
    ("Rosa-cadáver", (168, 112, 108)),
    ("Pardo-sujo", (134, 98, 78)),
    ("Cinza-rosado", (140, 122, 119)),
    ("Vermelho-queimado", (122, 59, 49)),
]


def _lab(rgb):
    c = np.asarray(rgb, dtype=np.float64) / 255.0
    c = np.where(c > 0.04045, ((c + 0.055) / 1.055) ** 2.4, c / 12.92)
    m = np.array([[0.4124564, 0.3575761, 0.1804375], [0.2126729, 0.7151522, 0.0721750], [0.0193339, 0.1191920, 0.9503041]])
    x, y, z = m @ c
    xn, yn, zn = 0.95047, 1.0, 1.08883

    def f(v):
        return v ** (1 / 3) if v > 216 / 24389 else (24389 / 27 * v + 16) / 116

    fx, fy, fz = f(x / xn), f(y / yn), f(z / zn)
    return 116 * fy - 16, 500 * (fx - fy), 200 * (fy - fz)


def delta_e_2000(rgb1, rgb2):
    """A distância de cor CIEDE2000 (o sRGB D65 -> o Lab): ~1 é o limiar do olho; > 10, cores claramente diferentes."""
    L1, a1, b1 = _lab(rgb1)
    L2, a2, b2 = _lab(rgb2)
    C1 = math.hypot(a1, b1)
    C2 = math.hypot(a2, b2)
    Cm = (C1 + C2) / 2
    G = 0.5 * (1 - math.sqrt(Cm ** 7 / (Cm ** 7 + 25 ** 7)))
    a1p, a2p = (1 + G) * a1, (1 + G) * a2
    C1p, C2p = math.hypot(a1p, b1), math.hypot(a2p, b2)
    h1p = math.degrees(math.atan2(b1, a1p)) % 360
    h2p = math.degrees(math.atan2(b2, a2p)) % 360
    dLp = L2 - L1
    dCp = C2p - C1p
    if C1p * C2p == 0:
        dhp = 0.0
    else:
        dhp = h2p - h1p
        if dhp > 180:
            dhp -= 360
        elif dhp < -180:
            dhp += 360
    dHp = 2 * math.sqrt(C1p * C2p) * math.sin(math.radians(dhp / 2))
    Lpm = (L1 + L2) / 2
    Cpm = (C1p + C2p) / 2
    if C1p * C2p == 0:
        hpm = h1p + h2p
    elif abs(h1p - h2p) <= 180:
        hpm = (h1p + h2p) / 2
    else:
        hpm = (h1p + h2p + 360) / 2 if h1p + h2p < 360 else (h1p + h2p - 360) / 2
    T = (1 - 0.17 * math.cos(math.radians(hpm - 30)) + 0.24 * math.cos(math.radians(2 * hpm)) + 0.32 * math.cos(math.radians(3 * hpm + 6))
         - 0.20 * math.cos(math.radians(4 * hpm - 63)))
    dtheta = 30 * math.exp(-(((hpm - 275) / 25) ** 2))
    Rc = 2 * math.sqrt(Cpm ** 7 / (Cpm ** 7 + 25 ** 7))
    Sl = 1 + 0.015 * (Lpm - 50) ** 2 / math.sqrt(20 + (Lpm - 50) ** 2)
    Sc = 1 + 0.045 * Cpm
    Sh = 1 + 0.015 * Cpm * T
    Rt = -math.sin(math.radians(2 * dtheta)) * Rc
    return math.sqrt((dLp / Sl) ** 2 + (dCp / Sc) ** 2 + (dHp / Sh) ** 2 + Rt * (dCp / Sc) * (dHp / Sh))


JARS_DO_JOGO = [os.path.join(os.path.expanduser("~"), ".gradle", "caches", "fabric-loom", "1.20.1", "minecraft-client.jar")]


def pele_do_jogo():
    """A pele do piglin do JOGO, só para MEDIR (nunca entra numa textura): a mediana dos pixels opacos da área da cabeça (0..36 x 0..16) do
    `assets/minecraft/textures/entity/piglin/piglin.png` do jar do cliente. None se o jar não está na máquina."""
    from PIL import Image
    for j in JARS_DO_JOGO:
        if os.path.isfile(j):
            with zipfile.ZipFile(j) as z:
                im = Image.open(io.BytesIO(z.read("assets/minecraft/textures/entity/piglin/piglin.png"))).convert("RGBA")
            a = np.asarray(im)[0:16, 0:36]
            op = a[..., 3] == 255
            return tuple(int(v) for v in np.median(a[op][:, :3], axis=0))
    return None


def delta_das_peles():
    """As distâncias CIEDE2000: cada pele (a de hoje e a de antes) contra a pele do piglin do jogo, e as 4 de hoje entre si."""
    jogo = pele_do_jogo()
    r = {"jogo": None if jogo is None else {"hex": comum.hexa(jogo), "rgb": list(jogo)}, "hoje": [], "antes": [], "entre": []}
    for chave, lista in (("hoje", PELES), ("antes", PELES_DE_ANTES)):
        for n, c in lista:
            r[chave].append({"nome": n, "hex": comum.hexa(c), "rgb": list(c), "luma": round(float(comum.luma(c)), 1),
                             "dE_jogo": None if jogo is None else round(delta_e_2000(c, jogo), 1)})
    for i in range(len(PELES)):
        for k in range(i + 1, len(PELES)):
            r["entre"].append({"a": PELES[i][0], "b": PELES[k][0], "dE": round(delta_e_2000(PELES[i][1], PELES[k][1]), 1)})
    return r


if __name__ == "__main__":
    import json
    print(json.dumps(delta_das_peles(), ensure_ascii=False, indent=1))
