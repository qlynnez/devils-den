# -*- coding: utf-8 -*-
"""O WITHER SKELETON: as 8 texturas (4 ossos x 2 padrões de rachadura) e a dos olhos de brasa, no tamanho declarado 64 x 64 (a
especificação 06, seção 4.4; a frente tex-wither, 03/12/2026).

A tabela `UV` é a mesma do `CamadaDoWither.java` (o `lab/test_texturas_wither.py` confere as duas): o nome da parte -> (u, v, w, h, d).
Os planos de 1 face (os dentes) têm d = 0. As partes dos dois lados que dividem a mesma área (o braço partido, a lasca do braço e a lasca
do fêmur) aparecem uma vez aqui e duas no Java, com os mesmos números.

O que cada textura tem (tudo gerado do zero, nada da Mojang):
- o osso manchado (3 tons: a base, a escura x0,88 e a clara x1,08) de uma das 4 cores (Osso-carvão, Osso-fuligem, Osso-queimado,
  Cinza-cinza);
- o crânio: as órbitas fundas de Preto-fuligem com a borda do osso clareado (x1,6, para se ler pela clareza: o dono é daltônico), a
  cavidade do nariz, a boca escura atrás dos dentes, o céu da boca; as RACHADURAS (a linha de 1 pixel de Preto-fuligem com a borda de
  Branco-osso), mais no padrão 2; o PEDAÇO QUE FALTA (o buraco de Preto-fuligem com a borda partida de Branco-osso) no padrão 2;
- as costelas RECORTADAS pelo alfa (as faixas com o vão entre elas: vê-se o osso de dentro), 1 a 3 PARTIDAS (o pedaço some e a ponta
  fica de Branco-osso), a espinha e a bacia;
- as FRATURAS nos braços e nas pernas; os restos de carne seca (a régua do contraste das feridas, >= 36 de luma do osso);
- os TRAPOS de Couro-podre na cintura e nas coxas em metade das texturas (a 2, a 3, a 6 e a 7 pela ordem do jogo: a variante i com
  i % 4 em 1 ou 2);
- o capuz de trapos (o chapéu, ligado em 35% pelo UUID): o Couro-podre e o Pano-cinza-sujo, furado e desfiado, aberto na frente;
- os dentes recortados pelo alfa (a gengiva seca, a falha e o podre), a mandíbula com o chão da boca escuro;
- as pontas partidas (as costelas para fora, as lascas, o braço partido) de Branco-osso, com a medula de Preto-fuligem.
A dos olhos (`wither_olhos.png`): só as órbitas (o miolo de Brasa e a borda de Brasa-fraca), a cavidade do nariz e o fundo da boca
(Brasa-fraca); o resto transparente (o preto não soma nada no `RenderType.eyes`).
"""
import numpy as np

from . import comum
from .comum import PALETA_COMUM as P

CRIATURA = "wither"
DECLARADO = (64, 64)

UV = {
    "head": (0, 0, 8, 8, 8),
    "hat": (32, 0, 8, 8, 8),
    "dd_dentes_sup": (20, 32, 6, 3, 0),
    "dd_dentes_inf": (20, 35, 6, 3, 0),
    "dd_mandibula": (0, 32, 6, 2, 4),
    "body": (0, 16, 8, 12, 4),
    "dd_costela_quebrada_1": (32, 32, 1, 1, 3),
    "dd_costela_quebrada_2": (40, 32, 1, 1, 3),
    "dd_braco_inteiro_d": (24, 16, 2, 12, 2),
    "dd_braco_inteiro_e": (32, 16, 2, 12, 2),
    "dd_braco_partido_sup": (0, 40, 2, 6, 2),     # o _e e o _d (a mesma área)
    "dd_braco_partido_inf": (8, 40, 2, 6, 2),     # o _e e o _d
    "dd_lasca": (16, 40, 1, 2, 1),                # a do braço partido, o _e e o _d
    "right_leg": (40, 16, 2, 12, 2),
    "left_leg": (48, 16, 2, 12, 2),
    "dd_lasca_do_femur": (48, 32, 1, 3, 1),       # o _e e o _d
}
COMPARTILHADAS = {"dd_braco_partido_sup": 2, "dd_braco_partido_inf": 2, "dd_lasca": 2, "dd_lasca_do_femur": 2}

OSSOS = [
    ("Osso-carvão", (42, 39, 37)),
    ("Osso-fuligem", (59, 54, 49)),
    ("Osso-queimado", (77, 63, 54)),
    ("Cinza-cinza", (93, 89, 84)),
]
PANOS = {
    "Couro-podre": (62, 42, 28),
    "Pano-cinza-sujo": (85, 80, 74),
}
PADROES = ["P1 as rachaduras finas", "P2 o crânio partido"]
OLHOS_NOME = "wither_olhos"
# as órbitas, o nariz e a boca na face da frente do crânio (a coluna e a linha dentro da face 8 x 8): os MESMOS nas 8 texturas e na dos olhos
ORBITAS = [(1, 3, 2, 2), (5, 3, 2, 2)]
NARIZ = [(3, 5, 2, 1)]
BOCA = (1, 6, 6, 2)
# o rótulo das juntas e das vértebras (o osso escurecido x0,7): fora do "osso" dos testes de contraste (o anel em volta da ferida e da
# rachadura mede o osso manchado, não a junta escura)
JUNTA = 16
OSSO_PARTES = ["head", "dd_mandibula", "body", "dd_costela_quebrada_1", "dd_costela_quebrada_2", "dd_braco_inteiro_d",
               "dd_braco_inteiro_e", "dd_braco_partido_sup", "dd_braco_partido_inf", "dd_lasca", "right_leg", "left_leg",
               "dd_lasca_do_femur"]


def paleta():
    """As cores da criatura (a comum, os ossos e os panos), para o teste das cores."""
    d = dict(P)
    for n, c in OSSOS:
        d[n] = c
    d.update(PANOS)
    return d


def trapos(indice):
    """Os trapos na cintura: a variante i com i % 4 em 1 ou 2 (metade das 8, uma em cada osso)."""
    return indice % 4 in (1, 2)


def _faces(nome):
    return comum.faces(*UV[nome])


def _norte(nome):
    u, v, w, h, _ = UV[nome]
    return (u, v, w, h)


def _rel(face, x, y, w, h):
    fx, fy, _, _ = face
    return (fx + x, fy + y, w, h)


def _fratura(t, face, osso_nome, osso_rgb, comp=None):
    """Uma rachadura: a linha de 1 pixel (da escala) de Preto-fuligem, quebrada ao meio, com a borda de Branco-osso de um lado (a lasca
    clara: a rachadura se lê pela clareza nos 2 sentidos, em qualquer osso). Só sobre o osso. Guarda as máscaras para o teste."""
    rng = t.rng
    s = t.s
    fx, fy, fw, fh = face
    if fw < 2 and fh < 2:
        return
    n = int(comp if comp is not None else rng.integers(3, 8)) * s
    x = float(rng.uniform(fx, fx + fw)) * s
    y = float(rng.uniform(fy, fy + fh)) * s
    ang = float(rng.uniform(0, np.pi))
    escuro = np.zeros(t.rot.shape, dtype=bool)
    H, W = escuro.shape
    pts = []
    for i in range(n):
        if i == n // 2:
            ang += float(rng.uniform(-1.1, 1.1))
        x += np.cos(ang)
        y += np.sin(ang)
        xi, yi = int(x), int(y)
        if 0 <= xi < W and 0 <= yi < H:
            escuro[yi, xi] = True
            pts.append((yi, xi))
    na_face = t.mascara_rect(face) & (t.rot == comum.OSSO)
    escuro &= na_face
    # a borda clara: o vizinho de cima (ou da esquerda, na linha em pé) de cada pixel escuro
    claro = np.zeros_like(escuro)
    vert = abs(np.sin(ang)) > 0.7
    for yi, xi in pts:
        yy, xx = (yi, xi - 1) if vert else (yi - 1, xi)
        if 0 <= yy < H and 0 <= xx < W:
            claro[yy, xx] = True
    claro &= na_face & ~escuro
    if escuro.sum() == 0:
        return
    t.pintar_mascara(escuro, "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    t.pintar_mascara(claro, "Branco-osso", P["Branco-osso"], comum.CICATRIZ)
    t.fraturas.append({"face": face, "escuro": escuro, "claro": claro})


def _carne(t, face, osso_rgb, **k):
    """O resto de carne seca grudado no osso (a ferida do comum). O miolo se escolhe pela clareza do osso, para ficar a >= 30 de luma
    da média do osso manchado em volta: nos ossos escuros (Osso-carvão, Osso-fuligem; luma < 60) a Carne-viva, mais clara; nos claros
    (Osso-queimado, Cinza-cinza) o Preto-fuligem, o mais escuro (a referência passada ao comum só filtra os
    candidatos: a do escuro deixa só a Carne-viva, a de luma ~59 só o Preto-fuligem; o Vermelho-sangue-seco no Osso-queimado ficava a 26 no anel medido)."""
    lu = float(comum.luma(osso_rgb))
    # no Cinza-cinza (luma 90), a referência Carne-viva deixa os 3 escuros (o Vermelho-ferida a 39, o sangue seco e o Preto-fuligem)
    ref = P["Preto-fuligem"] if lu < 60 else (62, 58, 55) if lu < 80 else P["Carne-viva"]
    return t.ferida(face, ref, **k)


def _partida(t, rect):
    """A ponta partida: o Branco-osso com a medula de Preto-fuligem no meio (se cabe)."""
    t.pintar_rect(rect, "Branco-osso", P["Branco-osso"], comum.OSSO)
    x, y, w, h = rect
    if w >= 2 and h >= 2:
        t.pintar_rect((x + w / 2.0 - 0.5, y + h / 2.0 - 0.5, 1, 1), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)


def _desfiar(t, rect, linhas_max=3):
    """A barra de baixo desfiada: cada coluna perde de 0 a `linhas_max` texels de baixo (o alfa 0)."""
    x, y, w, h = t.px(rect)
    s = t.s
    for c in range(x, x + w):
        k = int(t.rng.integers(0, min(h, linhas_max * s) + 1))
        if k:
            t.rgba[y + h - k:y + h, c] = 0
            t.rot[y + h - k:y + h, c] = comum.NADA


def _furos(t, faces, n, raio=(0.6, 1.4)):
    rng = t.rng
    for _ in range(n):
        fx, fy, fw, fh = faces[int(rng.integers(0, len(faces)))]
        cx = float(rng.uniform(fx + 0.5, fx + fw - 0.5))
        cy = float(rng.uniform(fy + 0.5, fy + fh - 0.5))
        m = t.disco(cx, cy, float(rng.uniform(*raio))) & t.mascara_rect((fx, fy, fw, fh))
        t.apagar(m)


def _pano(t, rect):
    """O pano: o Couro-podre ou o Pano-cinza-sujo (manchado: a base, a escura x0,88 e a clara x1,08)."""
    nome = "Couro-podre" if t.rng.random() < 0.6 else "Pano-cinza-sujo"
    t.pele(rect, nome, PANOS[nome], comum.ROUPA)


def _cranio(t, osso_nome, osso_rgb, padrao):
    rng = t.rng
    hd = _faces("head")
    fr = hd["frente"]
    # as órbitas: o fundo de Preto-fuligem, a borda do osso clareado x1,6 (a régua da clareza)
    borda = comum.derivar(osso_rgb, 2.0)
    for (ox, oy, ow, oh) in ORBITAS:
        anel = t.mascara_rect(_rel(fr, ox - 1, oy - 1, ow + 2, oh + 2)) & ~t.mascara_rect(_rel(fr, ox, oy, ow, oh))
        anel &= rng.random(anel.shape) < 0.8
        t.pintar_mascara(anel, osso_nome + " (a borda da órbita, x2)", borda, comum.OSSO)
        # a sobrancelha de osso exposto: o Branco-osso na linha de cima da órbita (1 ou 2 pixels: o olhar torto)
        n = int(rng.integers(1, 3))
        x0 = int(rng.integers(0, ow - n + 1))
        t.pintar_rect(_rel(fr, ox + x0, oy - 1, n, 1), "Branco-osso", P["Branco-osso"], comum.CICATRIZ)
        t.pintar_rect(_rel(fr, ox, oy, ow, oh), "Preto-fuligem", P["Preto-fuligem"], comum.OLHO)
    for (nx, ny, nw, nh) in NARIZ:
        t.pintar_rect(_rel(fr, nx, ny, nw, nh), "Preto-fuligem", P["Preto-fuligem"], comum.OLHO)
    # a boca atrás dos dentes: o fundo escuro e a gengiva seca no meio
    bx, by, bw, bh = BOCA
    t.pintar_rect(_rel(fr, bx, by, bw, bh), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    # o céu da boca: as 3 linhas da frente da face de baixo (a frente é a última linha)
    ba = hd["baixo"]
    t.pintar_rect(_rel(ba, 1, ba[3] - 3, ba[2] - 2, 3), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    t.pintar_rect(_rel(ba, 2, ba[3] - 3, ba[2] - 4, 1), "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    # as rachaduras: 2 a 3 no padrão 1, 4 a 6 no padrão 2 (o alto, a testa, os lados, a nuca)
    n = int(rng.integers(2, 4)) if padrao == 0 else int(rng.integers(4, 7))
    lugares = [hd["cima"], hd["cima"], _rel(fr, 0, 0, 8, 3), hd["direita"], hd["esquerda"], hd["tras"]]
    for _ in range(n):
        _fratura(t, lugares[int(rng.integers(0, len(lugares)))], osso_nome, osso_rgb)
    # o pedaço que falta (o padrão 2): o buraco escuro com a borda partida de Branco-osso, no alto ou num lado
    if padrao == 1:
        f = [hd["cima"], hd["direita"], hd["esquerda"]][int(rng.integers(0, 3))]
        fx, fy, fw, fh = f
        cx = float(rng.uniform(fx + 2.5, fx + fw - 2.5))
        cy = float(rng.uniform(fy + 2.0, fy + fh - 2.5))
        raio = float(rng.uniform(1.6, 2.3))
        fora = t.disco(cx, cy, raio + 0.9, deform=0.5) & t.mascara_rect(f)
        dentro = t.disco(cx, cy, raio, deform=0.5) & t.mascara_rect(f)
        t.pintar_mascara(fora & ~dentro, "Branco-osso", P["Branco-osso"], comum.CICATRIZ)
        t.pintar_mascara(dentro, "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
        t.buraco = {"face": f, "dentro": dentro, "borda": fora & ~dentro}
    # a carne seca grudada (1 ou 2), nos lados ou na nuca
    for _ in range(int(rng.integers(1, 3))):
        _carne(t, [hd["direita"], hd["esquerda"], hd["tras"]][int(rng.integers(0, 3))], osso_rgb, tamanho=float(rng.uniform(3.0, 4.5)),
                 sobre=(comum.OSSO,))


def _mandibula_e_dentes(t, osso_nome, osso_rgb):
    rng = t.rng
    mj = _faces("dd_mandibula")
    # o chão da boca (a face de cima da mandíbula, vista quando abre): o fundo escuro com a gengiva seca em volta
    t.pintar_rect(mj["cima"], "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    cx, cy, cw, ch = mj["cima"]
    t.pintar_rect((cx + 1, cy + 1, cw - 2, ch - 1), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    # o queixo rachado
    _fratura(t, mj["frente"], osso_nome, osso_rgb, comp=3)
    if rng.random() < 0.5:
        _fratura(t, mj["baixo"], osso_nome, osso_rgb, comp=3)
    # os dentes: os de cima apontam para baixo, os de baixo para cima (os 2 planos 6 x 3)
    # (a 1ª rodada no jogo, 03/12/2026 21:44: com a falha de 12 a 30% e as gengivas dos 2 planos e da boca, a boca virou uma faixa
    # vermelha e amarela sem dentes separados; agora a falha é de 30 a 45% e o plano de baixo fica SEM a gengiva: os dentes saem do osso
    # da mandíbula, que aparece atrás)
    t.fileira_de_dentes(_norte("dd_dentes_sup"), para_baixo=True, falha=(0.30, 0.45), podre=(0.10, 0.40))
    t.fileira_de_dentes(_norte("dd_dentes_inf"), para_baixo=False, falha=(0.30, 0.45), podre=(0.10, 0.40))
    gengiva = t.dentes[-1]["gengiva"]
    t.apagar(gengiva)
    t.dentes[-1]["gengiva"] = np.zeros_like(gengiva)


def _corpo(t, osso_nome, osso_rgb, padrao):
    """O corpo: as costelas recortadas pelo alfa (o vão entre as faixas), a espinha, a bacia; 1 a 3 costelas partidas."""
    rng = t.rng
    bd = _faces("body")
    esc = comum.derivar(osso_rgb, 0.7)
    # as linhas: 0 a clavícula; 1, 3, 5 e 7 as costelas; 2, 4, 6 e 8 o vão (só a espinha); 9 a 11 a bacia
    vaos = [2, 4, 6, 8]
    for k in ("frente", "tras"):
        fx, fy, fw, fh = bd[k]
        for v in vaos:
            t.apagar(t.mascara_rect((fx, fy + v, 3, 1)))
            t.apagar(t.mascara_rect((fx + 5, fy + v, 3, 1)))
        # a espinha: as vértebras escuras no vão
        for v in vaos:
            t.pintar_rect((fx + 3, fy + v, 2, 1), osso_nome + " (a vértebra, x0,7)", esc, JUNTA)
        # a bacia: o buraco escuro do meio
        t.pintar_rect((fx + 2, fy + 10, 1, 1), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
        t.pintar_rect((fx + 5, fy + 10, 1, 1), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    for k in ("direita", "esquerda"):
        fx, fy, fw, fh = bd[k]
        for v in vaos:
            t.apagar(t.mascara_rect((fx, fy + v, fw, 1)))
    # as costelas partidas na frente: o pedaço some (1 a 2 texels) e as pontas ficam de Branco-osso
    n = int(rng.integers(1, 3)) if padrao == 0 else int(rng.integers(2, 4))
    fx, fy, fw, fh = bd["frente"]
    usadas = set()
    for _ in range(n):
        linha = [1, 3, 5, 7][int(rng.integers(0, 4))]
        lado = int(rng.integers(0, 2))
        if (linha, lado) in usadas:
            continue
        usadas.add((linha, lado))
        larg = int(rng.integers(1, 3))
        x0 = (fx + 3 - larg) if lado == 0 else (fx + 5)
        x0 = x0 - int(rng.integers(0, 2)) if lado == 0 else x0 + int(rng.integers(0, 2))
        t.apagar(t.mascara_rect((x0, fy + linha, larg, 1)))
        for px in ((x0 - 1), (x0 + larg)):
            if fx <= px < fx + fw and not (fx + 3 <= px < fx + 5):
                t.pintar_rect((px, fy + linha, 1, 1), "Branco-osso", P["Branco-osso"], comum.CICATRIZ)
    # as rachaduras nas costelas de trás e na bacia
    for _ in range(1 + padrao):
        _fratura(t, (fx, fy + 9, fw, 3), osso_nome, osso_rgb, comp=3)
    # a carne seca grudada no peito ou nas costas (1)
    _carne(t, [(fx, fy, fw, 4), (bd["tras"][0], bd["tras"][1] + 8, 8, 4)][int(rng.integers(0, 2))], osso_rgb,
             tamanho=float(rng.uniform(3.0, 4.0)), sobre=(comum.OSSO,))


def _membros(t, osso_nome, osso_rgb, padrao):
    rng = t.rng
    esc = comum.derivar(osso_rgb, 0.7)
    for nome in ("dd_braco_inteiro_d", "dd_braco_inteiro_e", "right_leg", "left_leg"):
        f = _faces(nome)
        # a junta (o cotovelo, o joelho) escura no meio
        for k in ("frente", "tras", "direita", "esquerda"):
            x, y, w, h = f[k]
            t.pintar_rect((x, y + 5, w, 1), osso_nome + " (a vértebra, x0,7)", esc, JUNTA)
        for _ in range(int(rng.integers(1, 3)) + padrao):
            k = ("frente", "tras", "direita", "esquerda")[int(rng.integers(0, 4))]
            _fratura(t, f[k], osso_nome, osso_rgb, comp=int(rng.integers(3, 6)))
        # a mão (o braço) e o pé (a perna): a ponta de baixo mais escura
        t.pintar_rect(f["baixo"], osso_nome + " (a vértebra, x0,7)", esc, JUNTA)
    # a carne seca num flanco (os membros têm 2 de largura: a ferida pede 3)
    bd = _faces("body")
    _carne(t, bd["direita" if rng.random() < 0.5 else "esquerda"], osso_rgb, tamanho=float(rng.uniform(3.0, 4.0)), sobre=(comum.OSSO,),
             escorrer=True)
    # as partes partidas: as pontas de Branco-osso com a medula
    sup = _faces("dd_braco_partido_sup")
    inf = _faces("dd_braco_partido_inf")
    _partida(t, sup["baixo"])
    _partida(t, inf["cima"])
    for k in ("frente", "tras", "direita", "esquerda"):
        x, y, w, h = sup[k]
        t.pintar_rect((x, y + h - 1, w, 1), "Branco-osso", P["Branco-osso"], comum.CICATRIZ)
        x, y, w, h = inf[k]
        t.pintar_rect((x, y, w, 1), "Branco-osso", P["Branco-osso"], comum.CICATRIZ)
        t.pintar_rect((x, y + 2, w, 1), osso_nome + " (a vértebra, x0,7)", esc, JUNTA)
    _fratura(t, sup["frente"], osso_nome, osso_rgb, comp=3)
    for nome in ("dd_lasca", "dd_lasca_do_femur"):
        f = _faces(nome)
        for k in ("frente", "tras", "direita", "esquerda"):
            x, y, w, h = f[k]
            t.pintar_rect((x, y, w, h - 1), "Branco-osso", P["Branco-osso"], comum.CICATRIZ)
        t.pintar_rect(f["cima"], "Branco-osso", P["Branco-osso"], comum.CICATRIZ)
    # as costelas para fora: a ponta (a face da frente, a de fora) partida de Branco-osso
    for nome in ("dd_costela_quebrada_1", "dd_costela_quebrada_2"):
        f = _faces(nome)
        t.pintar_rect(f["frente"], "Branco-osso", P["Branco-osso"], comum.CICATRIZ)
        x, y, w, h = f["cima"]
        t.pintar_rect((x, y, w, 1), "Branco-osso", P["Branco-osso"], comum.CICATRIZ)


def _trapos(t):
    """Os trapos de Couro-podre na cintura e nas coxas, desfiados e furados."""
    rng = t.rng
    bd = _faces("body")
    for k in ("frente", "tras", "direita", "esquerda"):
        x, y, w, h = bd[k]
        r = (x, y + 8, w, 4)
        t.pele(r, "Couro-podre", PANOS["Couro-podre"], comum.ROUPA)
        _desfiar(t, r, 2)
    for nome in ("right_leg", "left_leg"):
        f = _faces(nome)
        for k in ("frente", "tras", "direita", "esquerda"):
            x, y, w, h = f[k]
            r = (x, y, w, int(rng.integers(2, 5)))
            t.pele(r, "Couro-podre", PANOS["Couro-podre"], comum.ROUPA)
            _desfiar(t, r, 1)
    _furos(t, [(bd["frente"][0], bd["frente"][1] + 8, 8, 3), (bd["tras"][0], bd["tras"][1] + 8, 8, 3)], 2, (0.5, 1.0))


def _capuz(t):
    """O capuz de trapos (o chapéu do jogo, +0,5): o alto, os lados e a nuca de pano; a frente aberta (só a aba desfiada e as bordas); o
    fundo aberto; os furos e a barra desfiada."""
    rng = t.rng
    ht = _faces("hat")
    for k in ("cima", "direita", "esquerda", "tras", "frente"):
        _pano(t, ht[k])
    fx, fy, fw, fh = ht["frente"]
    # a abertura do rosto: some tudo abaixo da aba, menos uma tira de cada lado que desce até um comprimento sorteado
    t.apagar(t.mascara_rect((fx, fy + 2, fw, fh - 2)))
    for col in (0, fw - 1):
        desce = int(rng.integers(2, 7))
        _pano(t, (fx + col, fy + 2, 1, desce))
    _desfiar(t, (fx + 1, fy, fw - 2, 2), 1)
    for k in ("direita", "esquerda", "tras"):
        _desfiar(t, ht[k], 3)
    _furos(t, [ht["cima"], ht["direita"], ht["esquerda"], ht["tras"]], int(rng.integers(3, 6)))
    # o fundo do capuz é aberto
    t.apagar(t.mascara_rect(ht["baixo"]))


def _uma(indice, escala):
    nome = "%s_%02d" % (CRIATURA, indice + 1)
    rng = np.random.default_rng(comum.semente("wither/%02d" % (indice + 1)))
    osso_nome, osso_rgb = OSSOS[indice // 2]
    padrao = indice % 2
    t = comum.Tela(DECLARADO[0], DECLARADO[1], escala, rng)
    t.fraturas = []
    t.buraco = None
    # 1. o osso manchado em todas as partes de osso
    for parte in OSSO_PARTES:
        for k, f in _faces(parte).items():
            t.pele(f, osso_nome, osso_rgb, comum.OSSO)
    # 2. o crânio, a mandíbula e os dentes, o corpo, os membros, os trapos e o capuz
    _cranio(t, osso_nome, osso_rgb, padrao)
    _mandibula_e_dentes(t, osso_nome, osso_rgb)
    _corpo(t, osso_nome, osso_rgb, padrao)
    _membros(t, osso_nome, osso_rgb, padrao)
    tem_trapos = trapos(indice)
    if tem_trapos:
        _trapos(t)
    _capuz(t)
    legenda = {
        "criatura": CRIATURA,
        "variante": indice,
        "osso": {"nome": osso_nome, "hex": comum.hexa(osso_rgb), "rgb": list(osso_rgb), "luma": round(float(comum.luma(osso_rgb)), 1)},
        "padrao": PADROES[padrao],
        "trapos": tem_trapos,
        "fraturas": len(t.fraturas),
        "pedaco_que_falta": t.buraco is not None,
        "resumo": "osso %s %s; %s%s" % (osso_nome, comum.hexa(osso_rgb), PADROES[padrao], "; trapos" if tem_trapos else ""),
        "principais": ["osso: %s %s %s" % (osso_nome, comum.hexa(osso_rgb), tuple(osso_rgb)),
                       PADROES[padrao] + ("; o pedaço que falta" if t.buraco is not None else ""),
                       "rachaduras: %d (Preto-fuligem #1A1414 com a borda Branco-osso #D9D0B9)" % len(t.fraturas),
                       "trapos: Couro-podre #3E2A1C" if tem_trapos else "sem trapos",
                       "carne seca: %d (%s)" % (len(t.feridas), ", ".join(sorted({f["nome_miolo"] for f in t.feridas}))),
                       "dentes: Dente-amarelado #CDBB8A; podres: Dente-podre #6F5E33",
                       "capuz: Couro-podre #3E2A1C / Pano-cinza-sujo #55504A"],
    }
    tx = comum.Textura(CRIATURA, nome, t, DECLARADO, legenda)
    tx.legenda["cores"] = tx.cores_legenda()
    return tx


def _olhos(escala):
    """A textura dos olhos de brasa: só as órbitas (o miolo de Brasa, um pixel de borda de Brasa-fraca), o nariz e o fundo da boca."""
    rng = np.random.default_rng(comum.semente("wither/olhos"))
    t = comum.Tela(DECLARADO[0], DECLARADO[1], escala, rng)
    t.fraturas = []
    t.buraco = None
    fr = _faces("head")["frente"]
    for (ox, oy, ow, oh) in ORBITAS:
        t.pintar_rect(_rel(fr, ox, oy, ow, oh), "Brasa", P["Brasa"], comum.OLHO, ruido=False)
        # a borda de cima da órbita mais fraca (o olhar de baixo para cima)
        t.pintar_rect(_rel(fr, ox, oy, ow, 0.5), "Brasa-fraca", P["Brasa-fraca"], comum.OLHO, ruido=False)
    for (nx, ny, nw, nh) in NARIZ:
        t.pintar_rect(_rel(fr, nx, ny, nw, nh), "Brasa-fraca", P["Brasa-fraca"], comum.OLHO, ruido=False)
    bx, by, bw, bh = BOCA
    t.pintar_rect(_rel(fr, bx, by + 1, bw, bh - 1), "Brasa-fraca", P["Brasa-fraca"], comum.BOCA, ruido=False)
    mj = _faces("dd_mandibula")["cima"]
    cx, cy, cw, ch = mj
    t.pintar_rect((cx + 1, cy + 1, cw - 2, ch - 1), "Brasa-fraca", P["Brasa-fraca"], comum.BOCA, ruido=False)
    legenda = {
        "criatura": CRIATURA,
        "variante": "olhos",
        "resumo": "os olhos de brasa (RenderType.eyes)",
        "principais": ["órbitas: Brasa #E2571E (226, 87, 30), a borda Brasa-fraca #7A2A12 (122, 42, 18)",
                       "o nariz e o fundo da boca: Brasa-fraca #7A2A12",
                       "o resto transparente (não soma luz)"],
    }
    tx = comum.Textura(CRIATURA, OLHOS_NOME, t, DECLARADO, legenda)
    tx.legenda["cores"] = tx.cores_legenda()
    return tx


def gerar(escala=1):
    """As 8 texturas do wither (a variante 0 a 7 = o osso indice // 2, o padrão indice % 2) e, por último, a dos olhos."""
    return [_uma(i, escala) for i in range(8)] + [_olhos(escala)]
