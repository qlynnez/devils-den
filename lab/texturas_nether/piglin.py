# -*- coding: utf-8 -*-
"""O PIGLIN: as 12 texturas (4 peles x 3 roupas) no tamanho declarado 128 x 64 (a especificação 06, seção 4.1).

A tabela `UV` é a mesma do `CamadaDoPiglin.java` (o pytest confere as duas): o nome da parte -> (u, v, w, h, d). Os planos de 1 face
(os dentes e a tanga) têm d = 0. As partes dos dois lados que dividem a mesma área (o tumor e a ombreira) aparecem uma vez aqui e duas
no Java, com os mesmos números.
"""
import numpy as np

from . import comum
from .comum import PALETA_COMUM as P

CRIATURA = "piglin"
DECLARADO = (128, 64)

UV = {
    "head": (0, 0, 10, 8, 8),
    "dd_focinho": (36, 0, 4, 3, 1),
    "dd_mandibula": (36, 4, 7, 2, 3),
    "dd_dentes_sup": (60, 0, 6, 3, 0),
    "dd_dentes_inf": (60, 3, 6, 3, 0),
    "dd_presa_e": (72, 0, 1, 3, 1),
    "dd_presa_d": (76, 0, 1, 3, 1),
    "dd_toco_e": (80, 0, 1, 1, 1),
    "dd_toco_d": (84, 0, 1, 1, 1),
    "dd_sobrancelha_e": (88, 0, 4, 1, 1),
    "dd_sobrancelha_d": (98, 0, 4, 1, 1),
    "dd_tumor": (108, 0, 2, 3, 3),          # o dd_tumor_e e o dd_tumor_d (a mesma área)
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
    "dd_estaca": (88, 32, 1, 1, 7),
}
COMPARTILHADAS = {"dd_tumor": 2, "dd_ombreira": 2}

PELES = [
    ("Rosa-cadáver", (168, 112, 108)),
    ("Pardo-sujo", (134, 98, 78)),
    ("Cinza-rosado", (140, 122, 119)),
    ("Vermelho-queimado", (122, 59, 49)),
]
ROUPAS_CORES = {
    "Couro-podre": (62, 42, 28),
    "Pano-cinza-sujo": (85, 80, 74),
    "Ferrugem": (107, 58, 31),
    "Ouro-sujo": (138, 115, 48),
}
ROUPAS = ["R1 os trapos", "R2 o couro e as tiras", "R3 a cota velha"]
OLHOS = ["iris", "injetado", "vazio", "inchado"]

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
    else:  # a cota velha: as faixas de Ferrugem e de Couro-podre, os rebites, o anel de Ouro-sujo num braço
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
    # o lado de baixo da jaqueta e das calças (dentro) some: a pele aparece por baixo
    t.apagar(t.mascara_rect(jac["baixo"]))
    for m_ in calcas + mangas:
        t.apagar(t.mascara_rect(m_["baixo"]))


def _rosto(t, pele_nome, pele_rgb, olhos):
    rng = t.rng
    s = t.s
    hd = _faces("head")
    fx, fy, fw, fh = hd["frente"]  # (8, 8, 10, 8)
    # a boca: a linha de baixo do rosto, atrás da mandíbula (aparece quando ela abre): o fundo escuro
    t.pintar_rect((fx + 1, fy + 6, 8, 2), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    t.pintar_rect((fx + 2, fy + 6, 6, 1), "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    # o céu da boca: as 3 linhas da frente da face de baixo da cabeça (a frente é a última linha da faixa)
    bx, by, bw, bh = hd["baixo"]
    t.pintar_rect((bx + 1, by + bh - 3, bw - 2, 3), "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    t.pintar_rect((bx + 3, by + bh - 2, bw - 6, 1), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    # os olhos (2 x 2): o direito do bicho na esquerda da face (as colunas 1 e 2), o esquerdo nas 7 e 8
    t.olho((fx + 1, fy + 3, 2, 2), olhos[0], pele_rgb)
    t.olho((fx + 7, fy + 3, 2, 2), olhos[1], pele_rgb)
    # a sombra funda em volta dos olhos (a pele x0,6)
    fundo = comum.derivar(pele_rgb, 0.6)
    for ex in (fx + 1, fx + 7):
        m = t.mascara_rect((ex - 1, fy + 2, 4, 4)) & ~t.mascara_rect((ex, fy + 3, 2, 2)) & (t.rot == comum.PELE)
        m &= t.rng.random(m.shape) < 0.5
        t.pintar_mascara(m, pele_nome + " (a olheira, x0,6)", fundo, comum.PELE)
    # o focinho: as narinas e, em 1 de cada 3, a narina rasgada até a boca
    nf = _faces("dd_focinho")["frente"]  # (37, 1, 4, 3)
    nx, ny, nw, nh = nf
    t.pintar_rect((nx, ny + 1, 1, 1), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    t.pintar_rect((nx + 3, ny + 1, 1, 1), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    if rng.random() < 1 / 3:
        lado = nx if rng.random() < 0.5 else nx + 3
        t.pintar_rect((lado, ny + 2, 1, 1), "Vermelho-ferida", P["Vermelho-ferida"], comum.FERIDA_MIOLO)
        t.pintar_rect((lado, ny + 1, 1, 1), "Carne-viva", P["Carne-viva"], comum.FERIDA_BORDA)
    # a mandíbula: o lábio de baixo (a pele escura x0,7) e, por dentro (a face de cima), a gengiva e a língua
    mj = _faces("dd_mandibula")
    mx, my, mw, mh = mj["frente"]
    t.pintar_rect((mx, my, mw, 1), pele_nome + " (o lábio, x0,7)", comum.derivar(pele_rgb, 0.7), comum.PELE)
    t.pintar_rect(mj["cima"], "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    cx, cy, cw, ch = mj["cima"]
    t.pintar_rect((cx + 2, cy, cw - 4, ch - 1), "Carne-viva", P["Carne-viva"], comum.FERIDA_BORDA)
    t.pintar_rect((cx + 3, cy, 1, ch - 1), "Vermelho-ferida", P["Vermelho-ferida"], comum.FERIDA_MIOLO)


def _detalhes(t, pele_nome, pele_rgb):
    rng = t.rng
    # os dentes: os de cima apontam para baixo, os de baixo para cima
    t.fileira_de_dentes(_norte("dd_dentes_sup"), para_baixo=True)
    t.fileira_de_dentes(_norte("dd_dentes_inf"), para_baixo=False)
    # as presas (o Dente-amarelado, a raiz escura) e os tocos (o Dente-podre, a ponta partida)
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
    # as sobrancelhas: o pelo de Preto-fuligem com a pele escura
    for nome in ("dd_sobrancelha_e", "dd_sobrancelha_d"):
        for k, r in _faces(nome).items():
            t.pintar_rect(r, "Preto-fuligem", P["Preto-fuligem"], comum.PELO)
            m = t.mascara_rect(r) & (t.rng.random(t.rot.shape) < 0.3)
            t.pintar_mascara(m, pele_nome + " (escura, x0,88)", comum.derivar(pele_rgb, 0.88), comum.PELO)
    # o tumor: a pele inchada com veias de Vermelho-ferida e pus
    tu = _faces("dd_tumor")
    for k, r in tu.items():
        t.pele(r, pele_nome + " (o tumor, x0,8)", comum.derivar(pele_rgb, 0.8), comum.PELE)
    for k in ("frente", "tras", "esquerda", "direita", "cima"):
        t.cicatriz(tu[k], pele_nome + " (o tumor, x0,8)", comum.derivar(pele_rgb, 0.8))
    t.pustulas(tu["esquerda"])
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
    # a estaca: a madeira podre (o Couro-podre e o Pardo escuro) com o sangue seco nas pontas
    es = _faces("dd_estaca")
    for k, r in es.items():
        t.pele(r, "Couro-podre", ROUPAS_CORES["Couro-podre"], comum.ROUPA)
    for k in ("frente", "tras"):
        t.pintar_rect(es[k], "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
    for k in ("cima", "baixo", "direita", "esquerda"):
        x, y, w, h = es[k]
        if k in ("cima", "baixo"):
            t.pintar_rect((x, y, w, 2), "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
        else:
            t.pintar_rect((x, y, 2, h), "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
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
    pele_nome, pele_rgb = PELES[indice // 3]
    r = indice % 3
    t = comum.Tela(DECLARADO[0], DECLARADO[1], escala, rng)
    # 1. a pele em todas as partes de pele
    for parte in PELE_PARTES:
        for k, f in _faces(parte).items():
            t.pele(f, pele_nome, pele_rgb)
    olhos = [OLHOS[int(rng.integers(0, 4))], OLHOS[int(rng.integers(0, 4))]]
    # 2. as feridas: de 2 a 5 na cabeça (o rosto, os lados, o alto) e de 3 a 8 no corpo, nos braços e nas pernas, em QUALQUER face
    hd = _faces("head")
    faces_cabeca = [hd["frente"], hd["frente"], hd["direita"], hd["esquerda"], hd["cima"], hd["tras"]]
    for _ in range(int(rng.integers(2, 6))):
        t.ferida(faces_cabeca[int(rng.integers(0, len(faces_cabeca)))], pele_rgb)
    faces_corpo = []
    for parte in ("body", "right_arm", "left_arm", "right_leg", "left_leg"):
        f = _faces(parte)
        faces_corpo += [f["frente"], f["tras"], f["direita"], f["esquerda"]]
    for _ in range(int(rng.integers(3, 9))):
        t.ferida(faces_corpo[int(rng.integers(0, len(faces_corpo)))], pele_rgb)
    # 3. as cicatrizes (1 a 4) e as pústulas
    todas = faces_cabeca + faces_corpo
    for _ in range(int(rng.integers(1, 5))):
        t.cicatriz(todas[int(rng.integers(0, len(todas)))], pele_nome, pele_rgb)
    for _ in range(int(rng.integers(0, 3))):
        t.pustulas(todas[int(rng.integers(0, len(todas)))])
    # 4. o rosto, os detalhes e a roupa
    _rosto(t, pele_nome, pele_rgb, olhos)
    _detalhes(t, pele_nome, pele_rgb)
    _roupa(t, r, pele_rgb)
    legenda = {
        "criatura": CRIATURA,
        "variante": indice,
        "pele": {"nome": pele_nome, "hex": comum.hexa(pele_rgb), "rgb": list(pele_rgb), "luma": round(float(comum.luma(pele_rgb)), 1)},
        "roupa": ROUPAS[r],
        "olhos": olhos,
        "feridas": len(t.feridas),
        "resumo": "pele %s %s; %s" % (pele_nome, comum.hexa(pele_rgb), ROUPAS[r]),
        "principais": ["pele: %s %s %s" % (pele_nome, comum.hexa(pele_rgb), tuple(pele_rgb)),
                       "roupa: " + ROUPAS[r],
                       "olhos: %s / %s" % tuple(olhos),
                       "feridas: %d (miolo: %s)" % (len(t.feridas), ", ".join(sorted({f["nome_miolo"] for f in t.feridas}))),
                       "dentes: Dente-amarelado #CDBB8A; gengiva: Gengiva-escura #5E1A26"],
    }
    tx = comum.Textura(CRIATURA, nome, t, DECLARADO, legenda)
    tx.legenda["cores"] = tx.cores_legenda()
    return tx


def gerar(escala=1):
    """As 12 texturas do piglin (a variante 0 a 11 = a pele indice // 3, a roupa indice % 3)."""
    return [_uma(i, escala) for i in range(12)]
