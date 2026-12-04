# -*- coding: utf-8 -*-
"""O HOGLIN: as 8 texturas (4 pelagens x 2 padrões de ferida) no tamanho declarado 128 x 128 (a especificação 06, seção 4.3).

A tabela `UV` é a mesma do `CamadaDoHoglin.java` (o pytest `lab/test_texturas_hoglin.py` confere as duas): o nome da parte ->
(u, v, w, h, d). Os planos (a crina, os dentes) têm w = 0. As costelas dos dois flancos dividem as mesmas 3 áreas (aparecem uma vez
aqui e duas no Java, com os mesmos números).

As orientações (o `ModelPart.Cube` do 1.20.1, conferido pelo `python lab/fonte_mc.py ModelPart`): na face 'direita' (WEST, o x menor,
o lado direito do bicho) a FRENTE (o z menor) fica na ponta direita da faixa; na 'esquerda' (EAST), na ponta esquerda; na 'cima' e na
'baixo', a frente é a última linha; a primeira linha das faces de lado é o y menor (o alto da caixa). A cabeça do hoglin é BAIXA
(0,87 rad): a face 'cima' dela é a testa, a que olha para a frente, e a 'frente' é o focinho, virado para o chão.

Os padrões de ferida (o índice % 2; refeitos pela correção 5 do crítico, 04/12/2026, para se distinguirem de fato):
- A, "a carne aberta": SÓ o flanco ESQUERDO aberto até as costelas (a oval grande com as costelas pintadas); o direito de pelo, com o
  rasgo estreito no alto (de onde saem as costelas de verdade) e as garras;
- B, "o lombo esfolado": nenhuma oval; a faixa larga de carne ao longo da espinha com as vértebras de Branco-osso e as tiras de couro
  arrancadas descendo pelos 2 flancos; as garras no flanco esquerdo.
As costelas de verdade (as caixas `dd_costela_*`) saem do alto do flanco sorteado pelo UUID.

As correções do crítico de 04/12/2026 aqui: o focinho sem o retângulo rosa (as ventas desiguais, o osso à mostra), o palato com sulcos,
os dentes de cima com volume (a caixa da frente e os planos dos lados), os chifres em 3 segmentos (a casca, os anéis, a rachadura, a
ponta partida), a pelagem Ferrugem-pelo trocada pela Vermelho-negro (com mais sarna e feridas) e o brilho do olho leitoso (PROPOSTA).
"""
import math

import numpy as np

from . import comum
from .comum import PALETA_COMUM as P

CRIATURA = "hoglin"
DECLARADO = (128, 128)

UV = {
    "body": (0, 0, 16, 14, 26),
    "mane": (66, 40, 0, 10, 19),
    "head": (0, 40, 14, 6, 19),
    "right_ear": (84, 0, 6, 1, 4),
    "left_ear": (84, 5, 6, 1, 4),
    "dd_olho_brilho": (104, 0, 0, 2, 2),    # o dd_olho_brilho_e (a face EAST) e o _d (a WEST): a mesma área
    "dd_chifre_e_1": (48, 70, 3, 5, 3),
    "dd_chifre_e_2": (60, 70, 2, 5, 2),
    "dd_chifre_e_3": (68, 70, 1, 4, 1),
    "dd_chifre_d_1": (72, 70, 3, 5, 3),
    "dd_chifre_d_2": (84, 70, 2, 5, 2),
    "dd_chifre_d_3": (92, 70, 1, 4, 1),
    "dd_dentes_cima": (96, 70, 0, 3, 11),   # o dd_dentes_cima_e (a face EAST) e o _d (a WEST): a mesma área
    "dd_tumor": (40, 110, 4, 4, 3),
    "dd_dentes_frente": (96, 85, 12, 4, 1),
    "dd_mandibula": (0, 85, 10, 3, 12),
    "dd_dentes_e": (44, 85, 0, 3, 11),
    "dd_dentes_d": (66, 85, 0, 3, 11),
    "dd_presa_baixa_e": (88, 85, 1, 6, 1),
    "dd_presa_baixa_d": (92, 85, 1, 6, 1),
    "dd_costela_1": (88, 100, 1, 8, 1),     # o dd_costela_e_1 e o dd_costela_d_1 (a mesma área)
    "dd_costela_2": (92, 100, 1, 8, 1),
    "dd_costela_3": (96, 100, 1, 8, 1),
    "dd_espinho_1": (100, 100, 1, 3, 1),
    "dd_espinho_2": (104, 100, 1, 3, 1),
    "dd_espinho_3": (108, 100, 1, 3, 1),
    "right_front_leg": (0, 65, 6, 14, 6),
    "left_front_leg": (24, 65, 6, 14, 6),
    "right_hind_leg": (0, 110, 5, 11, 5),
    "left_hind_leg": (20, 110, 5, 11, 5),
}
COMPARTILHADAS = {"dd_costela_1": 2, "dd_costela_2": 2, "dd_costela_3": 2, "dd_olho_brilho": 2, "dd_dentes_cima": 2}

PELAGENS = [
    ("Preto-sarna", (43, 35, 33)),
    ("Pardo-cinza", (92, 75, 65)),
    ("Vermelho-negro", (90, 34, 28)),  # era a Ferrugem-pelo #6E3B25 (110, 59, 37): lembrava o hoglin do jogo (a correção 8 do crítico)
    ("Cinza-pálido", (139, 130, 122)),
]
COURO = ("Couro-doente", (154, 106, 98))
PADROES = ["A a carne aberta (o flanco esquerdo aberto até as costelas)", "B o lombo esfolado (as tiras de couro arrancadas do lombo aos flancos)"]
OLHOS = ["iris", "injetado", "vazio", "inchado"]

# a zona das costelas nos flancos (as caixas dd_costela_* em z -3,5, 0 e 3,5; y do corpo -5 a 3): a coluna do meio e a linha do meio
COLUNA_COSTELAS = 13
LINHA_COSTELAS = 6


def paleta():
    """As cores da criatura (a comum e a do hoglin), para o teste das cores."""
    d = dict(P)
    for n, c in PELAGENS:
        d[n] = c
    d[COURO[0]] = COURO[1]
    return d


def _media(rgb):
    """A clareza média da pelagem pintada (a base, os tons x0,88 e x1,08 e os riscos x0,75): ~x0,85. A ferida escolhe o miolo a >= 36 de
    luma DESTA média (a régua é 30), não da base: na pelagem com os riscos escuros, a base enganava por pouco (medido: 29,7 no hoglin_06)."""
    return comum.derivar(rgb, 0.85)


def _faces(nome):
    return comum.faces(*UV[nome])


def _lado(nome, k):
    return _faces(nome)[k]


# ------------------------------------------------------------------------------------------------------------------ as formas locais


def _elipse(t, cx, cy, rx, ry, deform=0.25):
    """A máscara de uma mancha oval irregular (o centro e os raios declarados)."""
    s = t.s
    H, W = t.rot.shape
    yy, xx = np.mgrid[0:H, 0:W]
    dx = ((xx + 0.5) / s - cx) / rx
    dy = ((yy + 0.5) / s - cy) / ry
    ang = np.arctan2(dy, dx)
    fase = t.rng.random(3) * 2 * math.pi
    k = 1 + deform * (0.5 * np.sin(2 * ang + fase[0]) + 0.3 * np.sin(3 * ang + fase[1]) + 0.2 * np.sin(5 * ang + fase[2]))
    return np.hypot(dx, dy) < k


def _anel(m, s):
    """O anel de 1 pixel da escala por fora da máscara."""
    g = m.copy()
    for _ in range(max(1, s)):
        n = g.copy()
        n[1:, :] |= g[:-1, :]
        n[:-1, :] |= g[1:, :]
        n[:, 1:] |= g[:, :-1]
        n[:, :-1] |= g[:, 1:]
        g = n
    return g & ~m


def _pelo(t, rect, nome, rgb, riscos=True):
    """A pelagem: a pele manchada de 3 tons (rótulo PELO) e os riscos verticais do pelo escuro (x0,75)."""
    t.pele(rect, nome, rgb, comum.PELO)
    if not riscos:
        return
    x, y, w, h = rect
    if w < 2 or h < 3:
        return
    rng = t.rng
    s = t.s
    m = np.zeros(t.rot.shape, dtype=bool)
    for _ in range(max(1, int(w * h / 14))):
        cx = int(rng.uniform(x, x + w) * s)
        cy = int(rng.uniform(y, y + h) * s)
        comp = int(rng.integers(2, 5)) * s
        m[cy:cy + comp, cx:cx + max(1, s // 2 if s > 1 else 1)] = True
    m &= t.mascara_rect(rect) & (t.rot == comum.PELO)
    t.pintar_mascara(m, nome + " (o pelo escuro, x0,75)", comum.derivar(rgb, 0.75), comum.PELO)


def _sarna(t, face, n, pel_nome, pel_rgb):
    """A sarna: as manchas peladas de Couro-doente com as crostas de Vermelho-sangue-seco."""
    rng = t.rng
    fx, fy, fw, fh = face
    if fw < 3 or fh < 3:
        return
    for _ in range(n):
        r = float(rng.uniform(1.0, 2.6))
        cx = float(rng.uniform(fx + r * 0.5, fx + fw - r * 0.5))
        cy = float(rng.uniform(fy + r * 0.5, fy + fh - r * 0.5))
        m = t.disco(cx, cy, r, 0.5) & t.mascara_rect(face) & (t.rot == comum.PELO)
        t.pintar_mascara(m, COURO[0], COURO[1], comum.PELE)
        crosta = m & (rng.random(m.shape) < 0.18)
        t.pintar_mascara(crosta, "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)


def _garras(t, face, pel_rgb):
    """3 riscos paralelos de garra (1 pixel, na diagonal), da cor que mais se separa da pelagem (a Carne-viva ou a Vermelho-ferida),
    com o sangue seco na ponta de baixo."""
    rng = t.rng
    s = t.s
    fx, fy, fw, fh = face
    pl = float(comum.luma(pel_rgb))
    opcoes = [("Carne-viva", P["Carne-viva"]), ("Vermelho-ferida", P["Vermelho-ferida"])]
    nome, cor = max(opcoes, key=lambda c: abs(float(comum.luma(c[1])) - pl))
    if abs(float(comum.luma(cor)) - pl) < 30:
        nome, cor = "Branco-osso", P["Branco-osso"]
    comp = float(rng.uniform(min(6, fw, fh), min(11, max(fw, fh))))
    ang = float(rng.uniform(0.6, 1.1)) * (1 if rng.random() < 0.5 else -1)
    x0 = float(rng.uniform(fx + 1, fx + fw - 4))
    y0 = float(rng.uniform(fy, fy + max(1, fh - comp * 0.7)))
    m = np.zeros(t.rot.shape, dtype=bool)
    fim = np.zeros(t.rot.shape, dtype=bool)
    H, W = m.shape
    for k in range(3):
        x = (x0 + 2.0 * k) * s
        y = (y0 + 0.6 * k) * s
        passos = int(comp * s)
        for i in range(passos):
            x += math.cos(ang) * 0.6
            y += abs(math.sin(ang)) + 0.3
            xi, yi = int(x), int(y)
            if 0 <= xi < W and 0 <= yi < H:
                m[yi, xi] = True
                if i >= passos - s:
                    fim[yi, xi] = True
    caixa = t.mascara_rect(face)
    t.pintar_mascara(m & caixa & ~fim, nome, cor, comum.FERIDA_BORDA)
    t.pintar_mascara(fim & caixa, "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)


def _cicatriz_de_couro(t, face, n):
    """A cicatriz de Couro-doente: a linha de 1 pixel, de 3 a 9 texels, reta ou quebrada (a pele pelada sobre a pelagem)."""
    rng = t.rng
    s = t.s
    fx, fy, fw, fh = face
    for _ in range(n):
        comp = int(rng.integers(3, 10)) * s
        x = float(rng.uniform(fx, fx + fw)) * s
        y = float(rng.uniform(fy, fy + fh)) * s
        ang = float(rng.uniform(0, math.pi))
        quebra = rng.random() < 0.5
        m = np.zeros(t.rot.shape, dtype=bool)
        H, W = m.shape
        for i in range(comp):
            if quebra and i == comp // 2:
                ang += float(rng.uniform(-1.0, 1.0))
            x += math.cos(ang)
            y += math.sin(ang)
            xi, yi = int(x), int(y)
            if 0 <= xi < W and 0 <= yi < H:
                m[yi, xi] = True
        m &= t.mascara_rect(face) & (t.rot == comum.PELO)
        t.pintar_mascara(m, COURO[0] + " (a cicatriz)", COURO[1], comum.CICATRIZ)


def _carne_aberta(t, face, cx, cy, rx, ry, pel_rgb, colunas_costela=()):
    """A carne exposta até as costelas: a borda de Vermelho-sangue-seco (1 pixel), o miolo de Carne-viva manchado de Vermelho-ferida, as
    costelas pintadas de Branco-osso (as colunas dadas) com a sombra de Dente-podre e o fundo de Preto-fuligem entre elas, e o sangue
    escorrido PARA BAIXO. Devolve as máscaras (o miolo e a borda), para o teste do contraste."""
    rng = t.rng
    s = t.s
    caixa = t.mascara_rect(face)
    dentro = _elipse(t, cx, cy, rx, ry) & caixa
    borda = _anel(dentro, s) & caixa
    t.pintar_mascara(dentro, "Carne-viva", P["Carne-viva"], comum.FERIDA_BORDA)
    manchas = dentro & (comum.ruido_valor(t.rot.shape[0], t.rot.shape[1], max(2, 2 * s), rng) < 0.33)
    t.pintar_mascara(manchas, "Vermelho-ferida", P["Vermelho-ferida"], comum.FERIDA_MIOLO)
    # as costelas: as colunas pedidas, de cima a baixo do miolo, com o fundo escuro entre elas (a cavidade)
    H, W = t.rot.shape
    for c in colunas_costela:
        col = int(round(c * s))
        osso = np.zeros_like(dentro)
        osso[:, col:col + s] = True
        osso &= dentro
        if not osso.any():
            continue
        ys = np.nonzero(osso.any(axis=1))[0]
        # as pontas da costela somem na carne (uma linha a menos em cima e embaixo)
        osso[ys.min():ys.min() + s, :] = False
        osso[ys.max() - s + 1:ys.max() + 1, :] = False
        t.pintar_mascara(osso, "Branco-osso", P["Branco-osso"], comum.OSSO)
        sombra = np.zeros_like(dentro)
        sombra[:, col + s:col + 2 * s] = True
        sombra &= dentro & (t.rot != comum.OSSO)
        t.pintar_mascara(sombra, "Dente-podre", P["Dente-podre"], comum.OSSO)
        vao = np.zeros_like(dentro)
        vao[:, col + 2 * s:col + 3 * s] = True
        vao &= dentro & (t.rot != comum.OSSO) & (rng.random(dentro.shape) < 0.6)
        t.pintar_mascara(vao, "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    t.pintar_mascara(borda, "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
    # o escorrido para baixo (2 a 3 filetes, até 6 texels)
    ys, xs = np.nonzero(borda)
    if len(ys):
        base_y = ys.max() + 1
        for _ in range(int(rng.integers(2, 4))):
            col = int(rng.choice(xs))
            comp = int(rng.integers(2, 7)) * s
            m = np.zeros_like(dentro)
            m[base_y:base_y + comp, col:col + max(1, s // 2 if s > 1 else 1)] = True
            m &= caixa & np.isin(t.rot, (comum.PELO, comum.PELE))
            t.pintar_mascara(m, "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
    info = {"face": face, "dentro": dentro, "borda": borda}
    t.carnes.append(info)
    return info


def _carne_mascara(t, face, dentro):
    """A carne viva numa máscara qualquer (as tiras do couro arrancado, a faixa do lombo): o miolo de Carne-viva manchado de
    Vermelho-ferida e a borda de Vermelho-sangue-seco (1 pixel); entra no `t.carnes` (o teste do contraste mede igual à oval)."""
    s = t.s
    caixa = t.mascara_rect(face)
    dentro = dentro & caixa
    borda = _anel(dentro, s) & caixa
    t.pintar_mascara(dentro, "Carne-viva", P["Carne-viva"], comum.FERIDA_BORDA)
    manchas = dentro & (comum.ruido_valor(t.rot.shape[0], t.rot.shape[1], max(2, 2 * s), t.rng) < 0.30)
    t.pintar_mascara(manchas, "Vermelho-ferida", P["Vermelho-ferida"], comum.FERIDA_MIOLO)
    t.pintar_mascara(borda, "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
    info = {"face": face, "dentro": dentro, "borda": borda}
    t.carnes.append(info)
    return info


def _dentes_sobre_o_escuro(t, rect, para_baixo):
    """Os dentes pintados numa face cheia (sem o recorte): o fundo de Preto-fuligem e a fileira da comum por cima."""
    t.pintar_rect(rect, "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    t.fileira_de_dentes(rect, para_baixo=para_baixo, falha=(0.05, 0.15), podre=(0.10, 0.35))


def _olho(t, rect, tipo, pel_rgb):
    """O olho: os da comum ou o LEITOSO (o branco-osso turvo com o miolo de Cinza-de-cinza: o olho cego)."""
    if tipo != "leitoso":
        t.olho(rect, tipo, pel_rgb)
        return
    x, y, w, h = rect
    t.pintar_rect(rect, "Branco-osso", P["Branco-osso"], comum.OLHO)
    t.pintar_rect((x + w / 2.0 - 0.5, y + h / 2.0 - 0.5, 1, 1), "Cinza-de-cinza", P["Cinza-de-cinza"], comum.OLHO)


# ------------------------------------------------------------------------------------------------------------------ as partes


def _cabeca(t, pel_nome, pel_rgb, padrao, olhos):
    rng = t.rng
    hd = _faces("head")
    for k, f in hd.items():
        _pelo(t, f, pel_nome, pel_rgb)
    # a testa (a face de cima, a que olha para a frente): a sarna, as cicatrizes e, no padrão B, as garras
    _sarna(t, hd["cima"], int(rng.integers(1, 3)), pel_nome, pel_rgb)
    if padrao == 1:
        _garras(t, hd["cima"], pel_rgb)
    # o focinho (a frente, 14 x 6, virado para o chão; a correção 2 do crítico, 04/12/2026: nada do retângulo rosa limpo com as 2 ventas
    # centradas do jogo): o couro pelado numa mancha torta, as ventas DESIGUAIS (uma grande e rasgada até a borda, a outra uma fenda), a
    # pele rasgada mostrando o osso do focinho (Branco-osso) e a gengiva na linha de baixo, de onde pendem os dentes de cima
    fx, fy, fw, fh = hd["frente"]
    couro = _elipse(t, fx + fw / 2.0 + float(rng.uniform(-1.0, 1.0)), fy + 2.6, 5.4, 2.6, 0.45) & t.mascara_rect(hd["frente"])
    t.pintar_mascara(couro, COURO[0], COURO[1], comum.PELE)
    t.pintar_mascara(_anel(couro, t.s) & t.mascara_rect((fx, fy, fw, fh - 1)) & (t.rot == comum.PELO),
                     COURO[0] + " (a borda, x0,7)", comum.derivar(COURO[1], 0.7), comum.PELE)
    grande_a_esquerda = rng.random() < 0.5
    gx = fx + (8 if grande_a_esquerda else 2) + int(rng.integers(0, 2))
    px_ = fx + (3 if grande_a_esquerda else 10) + int(rng.integers(0, 2))
    # a venta grande, rasgada: o buraco de 3 x 2 com o rasgo de carne até a borda de cima e a carne viva em volta
    t.pintar_rect((gx - 1, fy, 5, 4), "Carne-viva", P["Carne-viva"], comum.FERIDA_BORDA)
    t.pintar_rect((gx, fy + 1, 3, 2), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    t.pintar_rect((gx + 1, fy, 1, 1), "Vermelho-ferida", P["Vermelho-ferida"], comum.FERIDA_MIOLO)
    t.pintar_rect((gx + (3 if rng.random() < 0.5 else -1), fy + 3, 1, 1), "Vermelho-sangue-seco", P["Vermelho-sangue-seco"],
                  comum.ESCORRIDO)
    # a venta pequena: a fenda de 1 x 2, torta
    t.pintar_rect((px_, fy + 3, 1, 2), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    t.pintar_rect((px_ + (1 if rng.random() < 0.5 else -1), fy + 3, 1, 1), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    # a pele rasgada mostrando o osso: do lado da venta pequena, a placa de Branco-osso com a sombra de Dente-podre e a borda de carne
    ox = fx + (1 if grande_a_esquerda else 9) + int(rng.integers(0, 2))
    t.pintar_rect((ox - 1, fy, 5, 3), "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
    t.pintar_rect((ox, fy, 3, 2), "Branco-osso", P["Branco-osso"], comum.OSSO)
    t.pintar_rect((ox + int(rng.integers(0, 3)), fy + 1, 1, 1), "Dente-podre", P["Dente-podre"], comum.OSSO)
    t.pintar_rect((ox + (3 if grande_a_esquerda else -1), fy + 1, 1, 1), "Carne-viva", P["Carne-viva"], comum.FERIDA_BORDA)
    # a gengiva na borda de baixo (os dentes de cima da frente pendem dela) e o lábio rachado
    t.pintar_rect((fx, fy + fh - 1, fw, 1), "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    t.pintar_rect((fx + int(rng.integers(2, fw - 2)), fy + fh - 2, 1, 1), "Vermelho-ferida", P["Vermelho-ferida"], comum.FERIDA_MIOLO)
    # os lados: o olho no alto, perto do meio (o z -6 a -8), e a boca com os dentes de cima na metade de baixo, da frente até o z -5
    dx, dy, dw, dh = hd["direita"]   # WEST: a coluna c é o z = -c (a frente na ponta direita)
    ex, ey, ew, eh = hd["esquerda"]  # EAST: a coluna c é o z = -19 + c (a frente na ponta esquerda)
    _dentes_sobre_o_escuro(t, (dx + 6, dy + 3, 13, 3), para_baixo=True)
    _dentes_sobre_o_escuro(t, (ex, ey + 3, 13, 3), para_baixo=True)
    # o lábio rasgado: a gengiva aparece até o olho em metade
    _olho(t, (dx + 6, dy + 1, 2, 2), olhos[0], pel_rgb)
    _olho(t, (ex + 11, ey + 1, 2, 2), olhos[1], pel_rgb)
    fundo = comum.derivar(pel_rgb, 0.6)
    for (ox, oy) in ((dx + 6, dy + 1), (ex + 11, ey + 1)):
        m = t.mascara_rect((ox - 1, oy - 1, 4, 3)) & ~t.mascara_rect((ox, oy, 2, 2)) & (t.rot == comum.PELO)
        t.pintar_mascara(m, pel_nome + " (a olheira, x0,6)", fundo, comum.PELO)
    # o céu da boca (a face de baixo, a frente é a última linha; a mandíbula cobre do z -18 ao -6, as linhas 6 a 17): o palato com os
    # sulcos de Carne-viva escura (não mais a face chapada de Preto-fuligem), a garganta escura atrás e a gengiva nas beiradas
    bx, by, bw, bh = hd["baixo"]
    t.pintar_rect((bx, by + bh - 14, bw, 14), "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    t.pintar_rect((bx + 2, by + bh - 15, bw - 4, 4), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    sulco = comum.derivar(P["Carne-viva"], 0.8)
    for r in range(bh - 11, bh - 1, 2):
        t.pintar_rect((bx + 3, by + r, bw - 6, 1), "Carne-viva (o sulco do palato, x0,8)", sulco, comum.FERIDA_BORDA)
        t.pintar_rect((bx + bw // 2, by + r, 1, 1), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    # as feridas da cabeça (1 a 3) e as cicatrizes
    faces = [hd["cima"], hd["cima"], hd["direita"], hd["esquerda"], hd["tras"]]
    for _ in range(int(rng.integers(1, 4))):
        t.ferida(faces[int(rng.integers(0, len(faces)))], _media(pel_rgb), sobre=(comum.PELO,))
    _cicatriz_de_couro(t, hd["cima"], int(rng.integers(1, 3)))
    # o brilho do olho leitoso (PROPOSTA, a correção 9): os planos dd_olho_brilho (a direita na face WEST, a esquerda na EAST) com o olho
    # leitoso num Branco-osso apagado (x0,75: a soma do tipo dos olhos que brilham); o outro lado fica transparente (preto: não soma nada)
    ob = _faces("dd_olho_brilho")
    for k, lado in ((0, "direita"), (1, "esquerda")):
        x, y, w, h = ob[lado]
        if olhos[k] == "leitoso":
            t.pintar_rect((x, y, w, h), "Branco-osso (o brilho do olho, x0,75)", comum.derivar(P["Branco-osso"], 0.75), comum.OLHO)
            t.pintar_rect((x + w / 2.0 - 0.5, y + h / 2.0 - 0.5, 1, 1), "Cinza-de-cinza (o brilho do olho, x0,75)",
                          comum.derivar(P["Cinza-de-cinza"], 0.75), comum.OLHO)


def _orelhas(t, pel_nome, pel_rgb):
    rng = t.rng
    for nome, ponta_esq in (("right_ear", True), ("left_ear", False)):
        f = _faces(nome)
        for k, r in f.items():
            _pelo(t, r, pel_nome, pel_rgb, riscos=False)
        # o lado de baixo (de dentro): o couro e a carne viva
        t.pele(f["baixo"], COURO[0], COURO[1], comum.PELE)
        bx, by, bw, bh = f["baixo"]
        t.pintar_rect((bx + 1, by + 1, bw - 2, bh - 2), "Carne-viva", P["Carne-viva"], comum.FERIDA_BORDA)
        # o rasgo: um entalhe na ponta, nas duas faces grandes (o alfa 0)
        if rng.random() < 0.6:
            fila = int(rng.integers(0, 3))
            for k in ("cima", "baixo"):
                x, y, w, h = f[k]
                col = x if ponta_esq else x + w - 2
                t.apagar(t.mascara_rect((col, y + fila, 2, 2)))


def _rachadura(t, rect, cor_nome="Preto-fuligem"):
    """A rachadura: a linha de 1 pixel em zigue-zague de cima a baixo da face (a coluna anda de -1 a +1 a cada linha)."""
    rng = t.rng
    x, y, w, h = rect
    if w < 2:
        return
    c = int(rng.integers(0, w))
    for r in range(h):
        if rng.random() < 0.85:
            t.pintar_rect((x + c, y + r, 1, 1), cor_nome, P[cor_nome], comum.BOCA)
        c = min(w - 1, max(0, c + int(rng.integers(-1, 2))))


def _ponta_partida(t, rect):
    """A ponta partida de um segmento (a face do lado da ponta): o osso de dentro (Branco-osso) com o miolo de Preto-fuligem e a casca de
    Dente-podre na borda; quando o segmento seguinte existe, o anel que sobra em volta dele é a rachadura onde ele emenda."""
    x, y, w, h = rect
    t.pintar_rect(rect, "Dente-podre", P["Dente-podre"], comum.DENTE_PODRE)
    if w >= 3:
        t.pintar_rect((x + 1, y + 1, w - 2, h - 2), "Branco-osso", P["Branco-osso"], comum.OSSO)
        t.pintar_rect((x + w // 2, y + h // 2, 1, 1), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    else:
        t.pintar_rect((x, y, w, h), "Branco-osso", P["Branco-osso"], comum.OSSO)
        t.pintar_rect((x + int(t.rng.integers(0, w)), y + int(t.rng.integers(0, h)), 1, 1), "Preto-fuligem", P["Preto-fuligem"],
                      comum.BOCA)


def _chifres(t):
    """Os chifres NOSSOS em 3 segmentos (a correção 3 do crítico, 04/12/2026; o reto do jogo saiu). Nas faces de lado, a primeira linha é a
    do lado da ponta (o y menor). A base (3 x 5 x 3): a casca escura de Dente-podre com os anéis e a rachadura; o meio (2 x 5 x 2): o
    Dente-amarelado com os anéis de Dente-podre e a rachadura; a ponta (1 x 4 x 1): o Branco-osso afiado, com o sangue seco em metade. A
    face do lado da ponta da base e a do meio são a ponta PARTIDA (o toco e o chifre partido no meio, sorteados pelo UUID)."""
    rng = t.rng
    escuro = comum.derivar(P["Dente-podre"], 0.75)
    for lado in ("e", "d"):
        # a base
        f = _faces("dd_chifre_%s_1" % lado)
        for k in ("direita", "frente", "esquerda", "tras"):
            x, y, w, h = f[k]
            t.pintar_rect((x, y, w, h), "Dente-podre", P["Dente-podre"], comum.DENTE_PODRE)
            t.pintar_rect((x, y + h - 2, w, 2), "Dente-podre (a raiz, x0,75)", escuro, comum.DENTE_PODRE)
            t.pintar_rect((x, y + 1, w, 1), "Dente-amarelado", P["Dente-amarelado"], comum.DENTE)
            t.pintar_rect((x, y + 3, w, 1), "Dente-podre (o anel, x0,75)", escuro, comum.DENTE_PODRE)
            if rng.random() < 0.6:
                _rachadura(t, (x, y, w, h))
        t.pintar_rect(f["baixo"], "Dente-podre (a raiz, x0,75)", escuro, comum.DENTE_PODRE)
        _ponta_partida(t, f["cima"])
        # o meio
        f = _faces("dd_chifre_%s_2" % lado)
        for k in ("direita", "frente", "esquerda", "tras"):
            x, y, w, h = f[k]
            t.pintar_rect((x, y, w, h), "Dente-amarelado", P["Dente-amarelado"], comum.DENTE)
            t.pintar_rect((x, y + 2, w, 1), "Dente-podre", P["Dente-podre"], comum.DENTE_PODRE)
            t.pintar_rect((x, y + 4, w, 1), "Dente-podre", P["Dente-podre"], comum.DENTE_PODRE)
            if rng.random() < 0.5:
                _rachadura(t, (x, y, w, h))
        t.pintar_rect(f["baixo"], "Dente-podre", P["Dente-podre"], comum.DENTE_PODRE)
        _ponta_partida(t, f["cima"])
        # a ponta
        f = _faces("dd_chifre_%s_3" % lado)
        sangue = rng.random() < 0.5
        for k in ("direita", "frente", "esquerda", "tras"):
            x, y, w, h = f[k]
            t.pintar_rect((x, y, w, h), "Dente-amarelado", P["Dente-amarelado"], comum.DENTE)
            t.pintar_rect((x, y, w, 1), "Branco-osso", P["Branco-osso"], comum.OSSO)
            t.pintar_rect((x, y + h - 1, w, 1), "Dente-podre", P["Dente-podre"], comum.DENTE_PODRE)
            if sangue:
                t.pintar_rect((x, y, w, 1 + int(rng.integers(0, 2))), "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
        t.pintar_rect(f["cima"], "Vermelho-sangue-seco" if sangue else "Branco-osso",
                      P["Vermelho-sangue-seco"] if sangue else P["Branco-osso"], comum.ESCORRIDO if sangue else comum.OSSO)
        t.pintar_rect(f["baixo"], "Dente-podre", P["Dente-podre"], comum.DENTE_PODRE)


def _dentes_em_volume(t):
    """Os dentes de CIMA da frente com volume (a caixa dd_dentes_frente, 12 x 4 x 1; a correção 2 do crítico): cada coluna x tem um dente de
    0 (a falha) a 3 texels, e as faces da caixa concordam entre si: a da frente (a coluna c é o x c) e a de trás (o espelho, a coluna 11 - c)
    com a gengiva na linha de cima e o dente para baixo; a de baixo (as pontas) só onde o dente tem os 3; as das pontas (direita e
    esquerda) com o perfil do dente da beirada; a de cima (rente ao céu da boca) transparente. As presas de canto (as colunas 1-2 e 9-10)
    são as compridas."""
    rng = t.rng
    f = _faces("dd_dentes_frente")
    w = f["frente"][2]
    comp = []
    for c in range(w):
        if c in (1, 10) or (c in (2, 9) and rng.random() < 0.5):
            comp.append(3)
        elif rng.random() < 0.18:
            comp.append(0)
        else:
            comp.append(int(rng.integers(1, 3)))
    podre = [rng.random() < 0.25 for _ in range(w)]
    t.apagar(t.mascara_rect(f["cima"]))
    gengiva = np.zeros(t.rot.shape, dtype=bool)
    dentes = np.zeros_like(gengiva)
    podres = np.zeros_like(gengiva)
    for face, espelho in (("frente", False), ("tras", True)):
        x, y, fw, fh = f[face]
        t.apagar(t.mascara_rect(f[face]))
        gengiva |= t.mascara_rect((x, y, fw, 1))
        for c in range(w):
            col = (w - 1 - c) if espelho else c
            if comp[c]:
                m = t.mascara_rect((x + col, y + 1, 1, comp[c]))
                (podres if podre[c] else dentes)[...] |= m
    x, y, fw, fh = f["baixo"]
    t.apagar(t.mascara_rect(f["baixo"]))
    for c in range(w):
        if comp[c] == 3:
            (podres if podre[c] else dentes)[...] |= t.mascara_rect((x + c, y, 1, 1))
    for face, c in (("direita", 0), ("esquerda", w - 1)):
        x, y, fw, fh = f[face]
        t.apagar(t.mascara_rect(f[face]))
        gengiva |= t.mascara_rect((x, y, 1, 1))
        if comp[c]:
            (podres if podre[c] else dentes)[...] |= t.mascara_rect((x, y + 1, 1, comp[c]))
    t.pintar_mascara(gengiva, "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    t.pintar_mascara(dentes, "Dente-amarelado", P["Dente-amarelado"], comum.DENTE)
    t.pintar_mascara(podres, "Dente-podre", P["Dente-podre"], comum.DENTE_PODRE)
    t.dentes.append({"rect": f["frente"], "dentes": dentes, "podres": podres, "gengiva": gengiva})


def _boca(t, pel_nome, pel_rgb):
    rng = t.rng
    mj = _faces("dd_mandibula")
    for k in ("direita", "esquerda", "tras", "baixo", "frente"):
        _pelo(t, mj[k], pel_nome, pel_rgb, riscos=(k != "frente"))
    # o queixo pelado (a face de baixo): a sarna de Couro-doente
    _sarna(t, mj["baixo"], int(rng.integers(2, 4)), pel_nome, pel_rgb)
    # os lados: o lábio de baixo escuro (a pelagem x0,6) na linha de cima
    for k in ("direita", "esquerda"):
        x, y, w, h = mj[k]
        t.pintar_rect((x, y, w, 1), pel_nome + " (o lábio, x0,6)", comum.derivar(pel_rgb, 0.6), comum.PELO)
    # a frente: os dentes da frente de baixo, apontando para cima, sobre o escuro
    x, y, w, h = mj["frente"]
    _dentes_sobre_o_escuro(t, (x, y, w, 2), para_baixo=False)
    # por dentro (a face de cima; a frente é a última linha): a gengiva, a língua de Carne-viva com o sulco e a garganta escura atrás
    cx, cy, cw, ch = mj["cima"]
    t.pintar_rect(mj["cima"], "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    t.pintar_rect((cx + 3, cy + 2, cw - 6, ch - 4), "Carne-viva", P["Carne-viva"], comum.FERIDA_BORDA)
    t.pintar_rect((cx + cw // 2, cy + 3, 1, ch - 6), "Vermelho-ferida", P["Vermelho-ferida"], comum.FERIDA_MIOLO)
    t.pintar_rect((cx, cy, cw, 2), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    for r in range(2, ch, 2):  # os dentes de trás nas beiradas
        t.pintar_rect((cx, cy + r, 1, 1), "Dente-amarelado", P["Dente-amarelado"], comum.DENTE)
        t.pintar_rect((cx + cw - 1, cy + r, 1, 1), "Dente-amarelado", P["Dente-amarelado"], comum.DENTE)
    # os dentes de cima: a fileira da frente com volume e os planos dos lados (a gengiva em cima, os dentes para baixo; o da esquerda na
    # face EAST, o da direita na WEST da mesma área)
    _dentes_em_volume(t)
    t.fileira_de_dentes(_lado("dd_dentes_cima", "esquerda"), para_baixo=True, falha=(0.05, 0.15), podre=(0.10, 0.30))
    t.fileira_de_dentes(_lado("dd_dentes_cima", "direita"), para_baixo=True, falha=(0.05, 0.15), podre=(0.10, 0.30))
    # os dentes de baixo nos planos (recortados pelo alfa): a gengiva na linha de baixo, os dentes para cima
    t.fileira_de_dentes(_lado("dd_dentes_e", "esquerda"), para_baixo=False, falha=(0.10, 0.25), podre=(0.0, 0.30))
    t.fileira_de_dentes(_lado("dd_dentes_d", "direita"), para_baixo=False, falha=(0.10, 0.25), podre=(0.0, 0.30))
    # as presas de baixo: a ponta (a linha de cima) de Branco-osso, a base podre e o sangue
    for nome in ("dd_presa_baixa_e", "dd_presa_baixa_d"):
        f = _faces(nome)
        for k, r in f.items():
            t.pintar_rect(r, "Dente-amarelado", P["Dente-amarelado"], comum.DENTE)
        t.pintar_rect(f["cima"], "Branco-osso", P["Branco-osso"], comum.OSSO)
        for k in ("direita", "frente", "esquerda", "tras"):
            x, y, w, h = f[k]
            t.pintar_rect((x, y + h - 2, w, 2), "Dente-podre", P["Dente-podre"], comum.DENTE_PODRE)
            t.pintar_rect((x, y + h - 1, w, 1), "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)


def _ossos(t):
    """As costelas (1 x 8 x 1, meio enterradas no flanco) e os espinhos do lombo (1 x 3 x 1)."""
    rng = t.rng
    for i in (1, 2, 3):
        f = _faces("dd_costela_%d" % i)
        for k, r in f.items():
            t.pintar_rect(r, "Branco-osso", P["Branco-osso"], comum.OSSO)
        for k in ("direita", "frente", "esquerda", "tras"):
            x, y, w, h = f[k]
            # a sombra do lado e as manchas de sangue nas pontas
            if k in ("tras", "esquerda"):
                t.pintar_rect((x, y + 1, w, h - 2), "Dente-podre", P["Dente-podre"], comum.OSSO)
            t.pintar_rect((x, y, w, 1), "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
            t.pintar_rect((x, y + h - int(rng.integers(1, 3)), w, 2), "Vermelho-ferida", P["Vermelho-ferida"], comum.FERIDA_MIOLO)
        for k in ("cima", "baixo"):
            t.pintar_rect(f[k], "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
    for i in (1, 2, 3):
        f = _faces("dd_espinho_%d" % i)
        for k, r in f.items():
            t.pintar_rect(r, "Dente-amarelado", P["Dente-amarelado"], comum.OSSO)
        t.pintar_rect(f["cima"], "Branco-osso", P["Branco-osso"], comum.OSSO)
        for k in ("direita", "frente", "esquerda", "tras"):
            x, y, w, h = f[k]
            t.pintar_rect((x, y, w, 1), "Branco-osso", P["Branco-osso"], comum.OSSO)
            t.pintar_rect((x, y + h - 1, w, 1), "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
        t.pintar_rect(f["baixo"], "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)


def _tumor(t):
    tu = _faces("dd_tumor")
    cor = comum.derivar(COURO[1], 0.8)
    for k, r in tu.items():
        t.pele(r, COURO[0] + " (o tumor, x0,8)", cor, comum.PELE)
    rng = t.rng
    s = t.s
    for k in ("cima", "frente", "direita", "esquerda", "tras"):
        x, y, w, h = tu[k]
        m = np.zeros(t.rot.shape, dtype=bool)
        px, py = int(rng.uniform(x, x + w) * s), int(rng.uniform(y, y + h) * s)
        for _ in range(3 * s):
            px += int(rng.integers(-1, 2))
            py += int(rng.integers(-1, 2))
            if 0 <= py < m.shape[0] and 0 <= px < m.shape[1]:
                m[py, px] = True
        m &= t.mascara_rect(tu[k])
        t.pintar_mascara(m, "Vermelho-ferida", P["Vermelho-ferida"], comum.FERIDA_MIOLO)
    t.pustulas(tu["cima"])
    t.pustulas(tu["frente"])


def _crina(t, pel_nome, pel_rgb):
    """A crina (o plano 0 x 10 x 19; as duas faces grandes, uma do lado de cada um): as cerdas escuras (a pelagem x0,6) com as pontas de
    Preto-fuligem, o alto recortado (o alfa 0) e os tufos que faltam. O recorte de um lado é o espelho do outro (a mesma crina)."""
    rng = t.rng
    s = t.s
    dx, dy, dw, dh = _lado("mane", "direita")
    ex, ey, ew, eh = _lado("mane", "esquerda")
    escura = comum.derivar(pel_rgb, 0.6)
    cortes = [int(rng.integers(0, 4)) if rng.random() > 0.12 else dh - int(rng.integers(1, 3)) for _ in range(dw)]
    pontas = [rng.random() < 0.5 for _ in range(dw)]
    for (fx, fy, espelho) in ((dx, dy, False), (ex, ey, True)):
        t.pintar_rect((fx, fy, dw, dh), pel_nome + " (a crina, x0,6)", escura, comum.PELO)
        m = np.zeros(t.rot.shape, dtype=bool)
        for c in range(dw):
            j = dw - 1 - c if espelho else c
            if j % 2 == 0:
                m[(fy + 1) * s:(fy + dh) * s, (fx + c) * s:(fx + c) * s + s] = True
        t.pintar_mascara(m & t.mascara_rect((fx, fy, dw, dh)), pel_nome, pel_rgb, comum.PELO)
        for c in range(dw):
            j = dw - 1 - c if espelho else c
            corte = cortes[j]
            if corte:
                t.apagar(t.mascara_rect((fx + c, fy, 1, corte)))
            if pontas[j] and corte < dh - 1:
                t.pintar_rect((fx + c, fy + corte, 1, 1), "Preto-fuligem", P["Preto-fuligem"], comum.PELO)


def _corpo(t, pel_nome, pel_rgb, padrao):
    rng = t.rng
    s = t.s
    co = _faces("body")
    for k, f in co.items():
        _pelo(t, f, pel_nome, pel_rgb)
    # a barriga pelada: o Couro-doente com a pelagem nas bordas
    bx, by, bw, bh = co["baixo"]
    t.pele((bx + 2, by + 3, bw - 4, bh - 6), COURO[0], COURO[1], comum.PELE)
    for _ in range(4):
        x = bx + 3 + int(rng.integers(0, bw - 6))
        y = by + 6 + int(rng.integers(0, bh - 12))
        t.pintar_rect((x, y, 1, 1), COURO[0] + " (a teta, x0,7)", comum.derivar(COURO[1], 0.7), comum.PELE)
    # a sarna, as garras, as feridas e as cicatrizes
    for k in ("cima", "direita", "esquerda", "frente", "tras"):
        _sarna(t, co[k], int(rng.integers(1, 3)), pel_nome, pel_rgb)
    # os 2 padrões de ferida (a correção 5 do crítico, 04/12/2026: antes, os 2 flancos tinham a mesma ferida oval com as costelas
    # pintadas e os padrões não se distinguiam)
    d = co["direita"]
    e = co["esquerda"]
    cols = (COLUNA_COSTELAS - 4, COLUNA_COSTELAS, COLUNA_COSTELAS + 4)
    if padrao == 0:
        # A, "a carne aberta": SÓ o flanco esquerdo aberto até as costelas (a oval grande com as 3 costelas pintadas e a cavidade); o
        # direito fica de pelo, com o rasgo estreito no alto, onde as costelas de verdade saem, e as garras
        cy = LINHA_COSTELAS + float(rng.uniform(-0.5, 0.8))
        _carne_aberta(t, e, e[0] + COLUNA_COSTELAS + float(rng.uniform(-0.8, 0.8)), e[1] + cy, 6.4, 5.2, pel_rgb,
                      [e[0] + c for c in cols])
        _carne_aberta(t, d, d[0] + COLUNA_COSTELAS, d[1] + 2.0, 6.0, 1.2, pel_rgb)
        _garras(t, d, pel_rgb)
        _garras(t, co["tras"], pel_rgb)
    else:
        # B, "o lombo esfolado": nenhuma oval nos flancos; o couro arrancado da espinha para baixo: a faixa larga no lombo com as vértebras
        # de Branco-osso e as tiras de couro arrancadas descendo pelos 2 flancos (as costelas de verdade saem delas), e as garras no esquerdo
        cx, cy2, cw, ch = co["cima"]
        faixa = _elipse(t, cx + cw / 2.0, cy2 + ch / 2.0, 3.6, 10.5, 0.3) & t.mascara_rect(co["cima"])
        _carne_mascara(t, co["cima"], faixa)
        for r in range(3, ch - 3, 3):
            v = t.mascara_rect((cx + cw / 2.0 - 1, cy2 + r, 2, 1)) & faixa
            t.pintar_mascara(v, "Branco-osso", P["Branco-osso"], comum.OSSO)
        for f in (d, e):
            m = np.zeros(t.rot.shape, dtype=bool)
            for c in cols:
                col = c + int(rng.integers(-1, 2))
                comp = int(rng.integers(6, 10))
                for r in range(comp):
                    larg = 2 if r < comp - 2 else 1
                    m |= t.mascara_rect((f[0] + col + (1 if r % 4 == 3 else 0), f[1] + r, larg, 1))
            _carne_mascara(t, f, m & t.mascara_rect(f))
        _garras(t, e, pel_rgb)
    faces = [co["direita"], co["esquerda"], co["cima"], co["frente"], co["tras"], co["cima"]]
    if pel_nome == "Vermelho-negro":
        # a correção 8: o corpo mais coberto de sarna e de feridas (a pelagem avermelhada não pode lembrar a do jogo à distância)
        for k in ("cima", "direita", "esquerda", "tras"):
            _sarna(t, co[k], int(rng.integers(2, 4)), pel_nome, pel_rgb)
        for _ in range(3):
            t.ferida(faces[int(rng.integers(0, len(faces)))], _media(pel_rgb), sobre=(comum.PELO,))
    for _ in range(int(rng.integers(3, 7))):
        t.ferida(faces[int(rng.integers(0, len(faces)))], _media(pel_rgb), sobre=(comum.PELO,))
    for _ in range(int(rng.integers(2, 5))):
        _cicatriz_de_couro(t, faces[int(rng.integers(0, len(faces)))], 1)
    for _ in range(int(rng.integers(1, 3))):
        t.pustulas(faces[int(rng.integers(0, len(faces)))], sobre=(comum.PELO, comum.PELE))


def _pernas(t, pel_nome, pel_rgb):
    rng = t.rng
    casco = comum.derivar(P["Cinza-de-cinza"], 0.75)
    for nome, alt_casco in (("right_front_leg", 3), ("left_front_leg", 3), ("right_hind_leg", 2), ("left_hind_leg", 2)):
        f = _faces(nome)
        for k, r in f.items():
            _pelo(t, r, pel_nome, pel_rgb)
        # o casco: as linhas de baixo de Preto-fuligem com as rachaduras de Cinza-de-cinza; a sola inteira escura
        for k in ("direita", "frente", "esquerda", "tras"):
            x, y, w, h = f[k]
            t.pintar_rect((x, y + h - alt_casco, w, alt_casco), "Preto-fuligem", P["Preto-fuligem"], comum.OSSO)
            for _ in range(2):
                t.pintar_rect((x + int(rng.integers(0, w)), y + h - alt_casco, 1, int(rng.integers(1, alt_casco + 1))),
                              "Cinza-de-cinza (o casco, x0,75)", casco, comum.OSSO)
            t.pintar_rect((x + w // 2, y + h - alt_casco, 1, alt_casco), "Preto-fuligem", P["Preto-fuligem"], comum.OSSO)
        t.pintar_rect(f["baixo"], "Preto-fuligem", P["Preto-fuligem"], comum.OSSO)
        lados = [f["direita"], f["frente"], f["esquerda"], f["tras"]]
        for _ in range(int(rng.integers(0, 3))):
            fx, fy, fw, fh = lados[int(rng.integers(0, 4))]
            t.ferida((fx, fy, fw, fh - alt_casco), _media(pel_rgb), sobre=(comum.PELO,))
        if rng.random() < 0.5:
            fx, fy, fw, fh = lados[int(rng.integers(0, 4))]
            _sarna(t, (fx, fy, fw, fh - alt_casco), 1, pel_nome, pel_rgb)


def _uma(indice, escala):
    nome = "%s_%02d" % (CRIATURA, indice + 1)
    rng = np.random.default_rng(comum.semente("hoglin/%02d" % (indice + 1)))
    pel_nome, pel_rgb = PELAGENS[indice // 2]
    padrao = indice % 2
    t = comum.Tela(DECLARADO[0], DECLARADO[1], escala, rng)
    t.carnes = []
    # o olho leitoso (cego) em metade das texturas, num dos olhos; o outro pela comum
    olhos = [OLHOS[int(rng.integers(0, 4))], OLHOS[int(rng.integers(0, 4))]]
    leitoso = indice in (0, 3, 5, 6)  # metade: 1 de cada pelagem
    if leitoso:
        olhos[int(rng.integers(0, 2))] = "leitoso"
    _corpo(t, pel_nome, pel_rgb, padrao)
    _crina(t, pel_nome, pel_rgb)
    _cabeca(t, pel_nome, pel_rgb, padrao, olhos)
    _orelhas(t, pel_nome, pel_rgb)
    _chifres(t)
    _boca(t, pel_nome, pel_rgb)
    _ossos(t)
    _tumor(t)
    _pernas(t, pel_nome, pel_rgb)
    legenda = {
        "criatura": CRIATURA,
        "variante": indice,
        "pelagem": {"nome": pel_nome, "hex": comum.hexa(pel_rgb), "rgb": list(pel_rgb), "luma": round(float(comum.luma(pel_rgb)), 1)},
        "padrao": PADROES[padrao],
        "olhos": olhos,
        "feridas": len(t.feridas),
        "resumo": "pelagem %s %s; %s" % (pel_nome, comum.hexa(pel_rgb), PADROES[padrao].split(" (")[0]),
        "principais": ["pelagem: %s %s %s" % (pel_nome, comum.hexa(pel_rgb), tuple(pel_rgb)),
                       "padrão: " + PADROES[padrao],
                       "olhos: %s / %s" % tuple(olhos),
                       "carne: Carne-viva #B04A4F; costelas: Branco-osso #D9D0B9",
                       "pelado: Couro-doente #9A6A62 (154, 106, 98)",
                       "feridas: %d (miolo: %s)" % (len(t.feridas), ", ".join(sorted({f["nome_miolo"] for f in t.feridas}))),
                       "dentes: Dente-amarelado #CDBB8A; gengiva: Gengiva-escura #5E1A26"],
    }
    tx = comum.Textura(CRIATURA, nome, t, DECLARADO, legenda)
    tx.legenda["cores"] = tx.cores_legenda()
    return tx


def gerar(escala=1):
    """As 8 texturas do hoglin (a variante 0 a 7 = a pelagem indice // 2, o padrão indice % 2)."""
    return [_uma(i, escala) for i in range(8)]
