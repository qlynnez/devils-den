# -*- coding: utf-8 -*-
"""O DRAGÃO DEFORMADO: as 8 texturas (4 couros x 2 padrões), no tamanho declarado 128 x 128 com 2 pixels por unidade (o PNG de 256 x 256:
o dragão é desenhado 2 vezes maior). A especificação 08, seção 6.1, com a correção C1; a frente novo-dragao, 04/12/2026.

A tabela `UV` é a mesma do `CamadaDoDragao.java` (o pytest confere as duas): o nome da parte -> (u, v, w, h, d). Os planos de 1 face têm
h = 0 (a membrana, deitada: a face DE CIMA, o `DOWN` do modelo, na área (u + d, v, w, d), com a PRIMEIRA linha no +z: a borda de trás da
asa) ou d = 0 (os dentes, as garras e as costelas: a face da FRENTE, na área (u, v, w, h)). As partes repetidas (os 3 segmentos do
pescoço, as 2 cabeças, os 6 espinhos, os 2 braços, as 2 pernas, as 6 costelas) dividem a área: `COMPARTILHADAS` diz quantas linhas do
Java cada uma tem.

A variante i: o couro i // 2, o padrão i % 2 (o padrão 0: as escamas, as cicatrizes e as escamas soltas, a carne à mostra; o padrão 1: as
manchas e as feridas). Em todas:
- a membrana é o couro x 1,25, com as veias e os dedos; a borda de trás recortada em arcos pelo alfa; a versão FURADA tem de 2 a 4
  buracos (o alfa 0 com a borda de carne) e um rasgo que desce da borda de trás;
- a barriga é o couro x 1,2, com os sulcos de través;
- os dentes (o Dente-amarelado e o Dente-podre) na gengiva (a Gengiva-escura), recortados pelo alfa; as garras de Dente-amarelado; os
  chifres e os espinhos de Dente-podre ou de Dente-amarelado (o que fica a >= 40 de luma do couro); as costelas de Branco-osso sobre a
  carne escura.

O contraste (o dono é daltônico; a régua é 30 de luma, o gerador escolhe com a folga de 34): a veia é a Carne-viva #B04A4F (176, 74, 79;
luma 96) no Preto-escama e no Vinho-podre (a correção C1) e a Vermelho-ferida #8E1B1B (142, 27, 27; luma 51) no Pardo-queimado e no
Cinza-cadáver; a cor de cada marca (o olho, a narina, a carne das escamas soltas, a borda do buraco) sai da lista de candidatas pela
maior distância de luma do fundo dela. Nenhum arquivo é lido.
"""
import math

import numpy as np

from . import comum
from .comum import PALETA_COMUM as P
from .comum import PALETA_DAS_NOVAS as N

CRIATURA = "dragao"
DECLARADO = (128, 128)
DENSIDADE = 2
FOLGA = 34  # a régua é 30; a folga do grão

UV = {
    "corpo": (0, 0, 8, 6, 14),
    "pescoco": (44, 0, 4, 4, 5),
    "cabeca": (64, 0, 6, 5, 8),
    "mandibula": (92, 0, 5, 2, 7),
    "dentes_cima": (116, 0, 5, 2, 0),
    "dentes_baixo": (116, 2, 5, 2, 0),
    "chifre": (0, 20, 1, 1, 5),
    "espinho": (12, 20, 1, 3, 1),
    "cauda_1": (16, 20, 4, 4, 7),
    "cauda_2": (38, 20, 3, 3, 7),
    "cauda_3": (58, 20, 2, 2, 7),
    "ponta": (76, 20, 4, 1, 4),
    "braco": (0, 32, 14, 2, 2),
    "antebraco": (32, 32, 12, 2, 2),
    "coxa": (60, 32, 2, 5, 2),
    "canela": (68, 32, 2, 5, 2),
    "garras": (76, 32, 3, 3, 0),
    "costela": (80, 32, 3, 5, 0),
    # as membranas: a da direita (d, o +x) e a da esquerda (e); o painel 1 no braço, o 2 e o 3 no antebraço; a inteira (i) e a furada (f)
    "membrana_d_1_i": (2, 40, 14, 0, 14),
    "membrana_d_1_f": (30, 40, 14, 0, 14),
    "membrana_d_2_i": (16, 40, 6, 0, 14),
    "membrana_d_2_f": (44, 40, 6, 0, 14),
    "membrana_d_3_i": (25, 40, 7, 0, 11),
    "membrana_d_3_f": (53, 40, 7, 0, 11),
    "membrana_e_1_i": (58, 40, 14, 0, 14),
    "membrana_e_1_f": (86, 40, 14, 0, 14),
    "membrana_e_2_i": (72, 40, 6, 0, 14),
    "membrana_e_2_f": (100, 40, 6, 0, 14),
    "membrana_e_3_i": (81, 40, 7, 0, 11),
    "membrana_e_3_f": (109, 40, 7, 0, 11),
}
COMPARTILHADAS = {"pescoco": 3, "cabeca": 2, "mandibula": 2, "dentes_cima": 2, "dentes_baixo": 2, "chifre": 2, "espinho": 6, "braco": 2,
                  "antebraco": 2, "coxa": 2, "canela": 2, "garras": 2, "costela": 6}

COUROS = ["Preto-escama", "Vinho-podre", "Pardo-queimado", "Cinza-cadáver"]
PADROES = ["as escamas, as cicatrizes e as escamas soltas", "as manchas e as feridas"]
MEMBRANA = 1.25
BARRIGA = 1.2


def paleta():
    """As cores da criatura (a comum e as das novas), para o teste das cores."""
    d = dict(P)
    d.update(N)
    return d


def area(nome):
    """A área da parte na textura (x, y, largura, altura), no tamanho declarado."""
    u, v, w, h, d = UV[nome]
    if h == 0:
        return (u + d, v, w, d)
    if d == 0:
        return (u, v, w, h)
    return comum.pegada(u, v, w, h, d)


def _faces(nome):
    return comum.faces(*UV[nome])


def _lu(rgb):
    return float(comum.luma(rgb))


def _mais_longe(cands, fundo_rgb):
    """A candidata (nome, rgb) com a maior distância de luma do fundo."""
    lf = _lu(fundo_rgb)
    return max(cands, key=lambda c: abs(_lu(c[1]) - lf))


def cor_da_veia(membrana_rgb):
    """A veia da membrana: a Carne-viva na membrana escura (a correção C1: o Preto-escama e o Vinho-podre), a Vermelho-ferida na clara (a
    especificação 6.1), sempre a >= 34 de luma."""
    ordem = ("Carne-viva", "Vermelho-ferida") if _lu(membrana_rgb) < 70 else ("Vermelho-ferida", "Carne-viva")
    for nome in ordem:
        if abs(_lu(P[nome]) - _lu(membrana_rgb)) >= FOLGA:
            return nome, P[nome]
    return _mais_longe([("Carne-viva", P["Carne-viva"]), ("Vermelho-ferida", P["Vermelho-ferida"]), ("Preto-fuligem", P["Preto-fuligem"])],
                       membrana_rgb)


def cor_do_chifre(couro_rgb):
    """Os chifres e os espinhos: o Dente-podre se fica a >= 40 do couro; senão o Dente-amarelado."""
    if abs(_lu(P["Dente-podre"]) - _lu(couro_rgb)) >= 40:
        return "Dente-podre", P["Dente-podre"]
    return "Dente-amarelado", P["Dente-amarelado"]


def cor_da_carne(fundo_rgb):
    """A carne à mostra (as escamas soltas, a borda do buraco): a Carne-viva ou o Vermelho-sangue-seco, a mais longe do fundo."""
    return _mais_longe([("Carne-viva", P["Carne-viva"]), ("Vermelho-sangue-seco", P["Vermelho-sangue-seco"])], fundo_rgb)


def _marca(t, mascara, face, nome, rgb, rotulo, tipo):
    """Pinta uma marca que tem de se ler pela clareza e guarda para o teste do contraste."""
    if not mascara.any():
        return
    t.pintar_mascara(mascara, nome, rgb, rotulo)
    t.marcas.append({"tipo": tipo, "mascara": mascara.copy(), "face": face, "nome": nome})


# ------------------------------------------------------------------------------------------------------------------- a pele


def _escamas(t, face, nome, rgb, tam=2):
    """As escamas em quinconce: a borda de baixo de cada uma mais escura, um brilho no alto (no couro escuro, os tons mais fortes)."""
    x, y, w, h = t.px(face)
    s = t.s
    c = tam * s
    escuro = derivar_forte(rgb, 0.78, 0.6)
    claro = derivar_forte(rgb, 1.18, 1.6)
    m_esc = np.zeros(t.rot.shape, dtype=bool)
    m_cla = np.zeros(t.rot.shape, dtype=bool)
    for r in range(0, h, c):
        off = c // 2 if (r // c) % 2 else 0
        for cx in range(x - off, x + w, c):
            m_esc[y + r + c - 1:y + r + c, max(x, cx + 1):max(x, cx + c - 1)] = True
            m_cla[y + r:y + r + 1, max(x, cx + 1):max(x, cx + 2)] = True
    dentro = t.mascara_rect(face) & (t.rot == comum.PELE)
    fe, re_ = escuro
    fc, rc = claro
    t.pintar_mascara(m_esc & dentro, "%s (a borda da escama, x%s)" % (nome, fe), re_, comum.PELE)
    t.pintar_mascara(m_cla & dentro, "%s (o brilho da escama, x%s)" % (nome, fc), rc, comum.PELE)


def derivar_forte(rgb, fator, fator_escuro):
    """O fator na pele média; o `fator_escuro` no couro escuro (luma < 50), onde o x0,8 não se vê."""
    f = fator_escuro if _lu(rgb) < 50 else fator
    return ("%.2f" % f).replace(".", ",").rstrip("0").rstrip(","), comum.derivar(rgb, f)


def _barriga(t, face, nome, rgb):
    """A barriga: o couro x 1,2, com os sulcos de través (1 pixel a cada 2 texels)."""
    t.pele(face, nome, rgb)
    x, y, w, h = t.px(face)
    s = t.s
    m = np.zeros(t.rot.shape, dtype=bool)
    for r in range(s + s // 2, h, 2 * s):
        m[y + r, x:x + w] = True
    t.pintar_mascara(m, nome + " (o sulco, x0,82)", comum.derivar(rgb, 0.82), comum.PELE)


def _manchas(t, face, nome, rgb):
    x, y, w, h = t.px(face)
    if w <= 0 or h <= 0:
        return
    r = comum.ruido_valor(h, w, 5 * t.s, t.rng)
    m = np.zeros(t.rot.shape, dtype=bool)
    m[y:y + h, x:x + w] = r > 0.66
    m &= t.mascara_rect(face) & (t.rot == comum.PELE)
    # a mancha escurece; só no couro quase preto (luma < 35) ela clareia (a ferida de Carne-viva continua a >= 30 dela nos dois casos)
    f, c = ("1,5", comum.derivar(rgb, 1.5)) if _lu(rgb) < 35 else ("0,7", comum.derivar(rgb, 0.7))
    t.pintar_mascara(m, "%s (a mancha, x%s)" % (nome, f), c, comum.PELE)


def _escamas_soltas(t, face, couro_rgb, n):
    """As escamas que caíram: a carne à mostra em células de 1 a 2 texels."""
    fx, fy, fw, fh = face
    if fw < 2 or fh < 2:
        return
    nome, rgb = cor_da_carne(couro_rgb)
    for _ in range(n):
        lw = float(t.rng.choice([1.0, 1.5, 2.0]))
        lh = float(t.rng.choice([1.0, 1.5]))
        x = float(t.rng.uniform(fx, fx + fw - lw))
        y = float(t.rng.uniform(fy, fy + fh - lh))
        m = t.mascara_rect((x, y, lw, lh)) & (t.rot == comum.PELE)
        _marca(t, m, face, nome, rgb, comum.FERIDA_MIOLO, "escama solta")


# ------------------------------------------------------------------------------------------------------------------- o rosto


def _olhos(t, couro_rgb, injetado):
    """Os olhos dos lados da cabeça, perto do focinho: a fenda de Preto-fuligem numa íris clara (no couro escuro) ou a órbita funda de
    Preto-fuligem com a íris de Vermelho-ferida (no couro claro); a sobrancelha de osso por cima."""
    f = _faces("cabeca")
    # o lado de fora (WEST, a 'direita' do comum): a frente fica na direita da área; o de dentro (EAST): a frente na esquerda
    dx, dy, dw, dh = f["direita"]
    ex, ey, ew, eh = f["esquerda"]
    rects = [((dx + dw - 3.0, dy + 1.0, 2.0, 1.5), f["direita"]), ((ex + 1.0, ey + 1.0, 2.0, 1.5), f["esquerda"])]
    claro = _lu(couro_rgb) >= 100
    for rect, face in rects:
        m = t.mascara_rect(rect)
        x, y, w, h = t.px(rect)
        if claro:
            t.pintar_mascara(m, "Preto-fuligem", P["Preto-fuligem"], comum.OLHO)
            iris = np.zeros_like(m)
            iris[y + 1:y + h - 1, x + 1:x + w - 1] = True
            t.pintar_mascara(iris, "Vermelho-ferida", P["Vermelho-ferida"], comum.OLHO)
        else:
            t.pintar_mascara(m, "Dente-amarelado", P["Dente-amarelado"], comum.OLHO)
            if injetado:
                v = np.zeros_like(m)
                v[y, x:x + w:2] = True
                v[y + h - 1, x + 1:x + w:2] = True
                t.pintar_mascara(v, "Vermelho-ferida", P["Vermelho-ferida"], comum.OLHO)
        fenda = np.zeros_like(m)
        meio = x + w // 2
        fenda[y:y + h, meio:meio + 1] = True
        t.pintar_mascara(fenda, "Preto-fuligem", P["Preto-fuligem"], comum.OLHO)
        t.marcas.append({"tipo": "olho", "mascara": m, "face": face, "nome": "olho"})
        # a sobrancelha (a linha de cima do olho): o osso, se se lê; senão a pele escurecida
        so = t.mascara_rect((rect[0] - 0.5, rect[1] - 1.0, rect[2] + 1.0, 1.0)) & (t.rot == comum.PELE)
        nome, rgb = derivar_forte(couro_rgb, 0.6, 1.7)
        t.pintar_mascara(so, "%s (a sobrancelha, x%s)" % (COUROS[t.couro], nome), rgb, comum.PELE)


def _focinho(t, couro_rgb):
    f = _faces("cabeca")
    fx, fy, fw, fh = f["frente"]
    nome, rgb = _mais_longe([("Preto-fuligem", P["Preto-fuligem"]), ("Carne-viva", P["Carne-viva"])], couro_rgb)
    for nx in (fx + 1.0, fx + fw - 2.0):
        m = t.mascara_rect((nx, fy + 1.0, 1.0, 1.0))
        _marca(t, m, f["frente"], nome, rgb, comum.BOCA, "narina")
    # o céu da boca (a face de baixo da cabeça) e o chão da boca com a língua (a face de cima da mandíbula)
    bx, by, bw, bh = f["baixo"]
    t.pintar_rect(f["baixo"], "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    t.pintar_rect((bx + 1, by + 1, bw - 2, bh - 2), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    mf = _faces("mandibula")
    mx, my, mw, mh = mf["cima"]
    t.pintar_rect(mf["cima"], "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    t.pintar_rect((mx + 1.5, my + 1, mw - 3, mh - 2), "Carne-viva", P["Carne-viva"], comum.BOCA)


def _dentes(t, rect, para_baixo, comp=(1.2, 1.6), falha=(0.05, 0.15), podre=(0.10, 0.35)):
    """Uma fileira de dentes (o molde do ghast): a gengiva de meio texel na beira, os dentes de 1 texel (às vezes 1,5), tortos e afinando
    na ponta, recortados pelo alfa."""
    rng = t.rng
    s = t.s
    x, y, w, h = t.px(rect)
    gl = max(1, s // 2)
    gengiva = np.zeros(t.rot.shape, dtype=bool)
    if para_baixo:
        gengiva[y:y + gl, x:x + w] = True
    else:
        gengiva[y + h - gl:y + h, x:x + w] = True
    t.pintar_mascara(gengiva, "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    p_falha = float(rng.uniform(*falha))
    p_podre = float(rng.uniform(*podre))
    dentes = np.zeros_like(gengiva)
    podres = np.zeros_like(gengiva)
    cx = x
    while cx < x + w:
        larg = s if rng.random() < 0.7 else s + max(1, s // 2)
        larg = min(larg, x + w - cx)
        if rng.random() >= p_falha:
            n = int(round(float(rng.uniform(*comp)) * s))
            n = max(s, min(n, h - gl))
            torto = int(rng.choice([-1, 0, 1]))
            m = np.zeros_like(gengiva)
            for k in range(n):
                frac = k / max(1, n - 1)
                lk = larg if frac < 0.5 else max(1, larg - 1)
                off = int(round(torto * frac * s * 0.5)) + (larg - lk) // 2
                yy = (y + gl + k) if para_baixo else (y + h - gl - 1 - k)
                x0 = max(x, min(x + w - lk, cx + off))
                m[yy, x0:x0 + lk] = True
            if rng.random() < p_podre:
                podres |= m
            else:
                dentes |= m
        cx += larg + (1 if rng.random() < 0.3 else 0)
    podres &= ~dentes
    t.pintar_mascara(dentes, "Dente-amarelado", P["Dente-amarelado"], comum.DENTE)
    t.pintar_mascara(podres, "Dente-podre", P["Dente-podre"], comum.DENTE_PODRE)
    t.dentes.append({"rect": rect, "dentes": dentes, "podres": podres, "gengiva": gengiva})


# ------------------------------------------------------------------------------------------------------------------- os ossos


def _chifres_e_espinhos(t, couro_rgb):
    nome, rgb = cor_do_chifre(couro_rgb)
    for parte in ("chifre", "espinho"):
        for k, face in _faces(parte).items():
            if face[2] <= 0 or face[3] <= 0:
                continue
            t.pele(face, nome, rgb, rotulo=comum.OSSO)
        # a ponta (a face de trás do chifre; a de cima do espinho) mais escura, a base com um anel
        ponta = _faces(parte)["tras" if parte == "chifre" else "cima"]
        t.pintar_rect(ponta, nome + " (a ponta, x0,7)", comum.derivar(rgb, 0.7), comum.OSSO)
    return nome, rgb


def _garras(t, couro_rgb):
    """As garras: a pele do dedo na linha de cima e 3 unhas que afinam para baixo, recortadas pelo alfa."""
    x, y, w, h = t.px(area("garras"))
    s = t.s
    t.pintar_rect((area("garras")[0], area("garras")[1], 3, 1), COUROS[t.couro], couro_rgb, comum.PELE)
    m = np.zeros(t.rot.shape, dtype=bool)
    for k in range(3):
        cx = x + k * s
        for r in range(s, h):
            frac = (r - s) / max(1, h - s - 1)
            lk = s if frac < 0.5 else max(1, s // 2)
            off = 0 if k == 0 else (s - lk if k == 2 else (s - lk) // 2)
            m[y + r, cx + off:cx + off + lk] = True
    t.apagar(t.mascara_rect(area("garras")) & (t.rot == comum.NADA))
    _marca(t, m, area("garras"), "Dente-amarelado", P["Dente-amarelado"], comum.DENTE, "garra")


def _costelas(t):
    """As costelas expostas: 3 arcos de Branco-osso sobre a carne escura (a Carne-viva x 0,7), os cantos rasgados pelo alfa."""
    a = area("costela")
    x, y, w, h = t.px(a)
    s = t.s
    carne = comum.derivar(P["Carne-viva"], 0.7)
    t.pintar_rect(a, "Carne-viva (a carne funda, x0,7)", carne, comum.FERIDA_BORDA)
    osso = np.zeros(t.rot.shape, dtype=bool)
    for k in range(3):
        r = y + int(round((0.4 + 1.6 * k) * s))
        osso[r:r + s, x:x + w] = True
        # o arco: a ponta de fora cai meio texel
        osso[r + s:r + s + max(1, s // 2), x + w - s:x + w] = True
    _marca(t, osso & t.mascara_rect(a), a, "Branco-osso", P["Branco-osso"], comum.OSSO, "costela")
    cantos = np.zeros(t.rot.shape, dtype=bool)
    cantos[y, x] = cantos[y, x + w - 1] = cantos[y + h - 1, x] = cantos[y + h - 1, x + w - 1] = True
    t.apagar(cantos)


# ------------------------------------------------------------------------------------------------------------------- as asas


def _linha(m, x0, y0, x1, y1):
    n = int(max(abs(x1 - x0), abs(y1 - y0))) + 1
    for i in range(n + 1):
        f = i / max(1, n)
        xi = int(round(x0 + (x1 - x0) * f))
        yi = int(round(y0 + (y1 - y0) * f))
        if 0 <= yi < m.shape[0] and 0 <= xi < m.shape[1]:
            m[yi, xi] = True


# os dedos de cada painel, no texel local (a distância do lado do corpo ou do cotovelo, 0 a w): de (x na linha do osso) a (x na borda)
DEDOS = {1: [(13.5, 4.5)], 2: [(0.5, 3.5)], 3: [(0.5, 5.5)]}
ARCOS = {1: 3, 2: 1, 3: 2}


def _membrana(t, nome_parte, couro_rgb, furada):
    """Um painel: a membrana (o couro x 1,25), os dedos, as veias, os arcos da borda de trás (o alfa) e, na furada, os buracos e o rasgo."""
    rng = t.rng
    s = t.s
    lado = nome_parte.split("_")[1]
    painel = int(nome_parte.split("_")[2])
    face = area(nome_parte)
    fx, fy, fw, fh = face
    x, y, w, h = t.px(face)
    couro_nome = COUROS[t.couro]
    mem_nome = "%s (a membrana, x1,25)" % couro_nome
    mem = comum.derivar(couro_rgb, MEMBRANA)
    t.pele(face, mem_nome, mem)
    dentro = t.mascara_rect(face)

    def gx(local):
        # o x local (0 = o lado do corpo ou do cotovelo) para o pixel: a asa da direita tem o corpo à esquerda da área; a da esquerda, à
        # direita (o espelho)
        return x + local * s if lado == "d" else x + w - 1 - local * s

    # os dedos (o couro, mais escuro ou mais claro que a membrana), da linha do osso (a última) até a borda de trás (a primeira)
    dedos = np.zeros(t.rot.shape, dtype=bool)
    for a, b in DEDOS[painel]:
        for k in range(s):
            _linha(dedos, gx(a) + (k if lado == "d" else -k), y + h - 1, gx(b) + (k if lado == "d" else -k), y)
    f_dedo, c_dedo = derivar_forte(couro_rgb, 0.8, 1.9)
    t.pintar_mascara(dedos & dentro, "%s (os dedos, x%s)" % (couro_nome, f_dedo), c_dedo, comum.PELE)
    # as veias: galhos finos que sobem da linha do osso
    vn, vr = cor_da_veia(mem)
    veias = np.zeros(t.rot.shape, dtype=bool)
    for _ in range(int(rng.integers(2, 4)) + (1 if painel == 1 else 0)):
        px_ = float(rng.uniform(x + s, x + w - s))
        py_ = float(y + h - 1)
        ang = -math.pi / 2 + float(rng.uniform(-0.5, 0.5))
        for _i in range(int(rng.integers(6, 12)) * s):
            ang += float(rng.uniform(-0.35, 0.35))
            px_ += math.cos(ang)
            py_ += math.sin(ang)
            xi, yi = int(px_), int(py_)
            if y <= yi < y + h and x <= xi < x + w:
                veias[yi, xi] = True
            if rng.random() < 0.08:
                ang += float(rng.choice([-0.9, 0.9]))
    veias &= dentro & ~dedos
    if veias.any():
        t.pintar_mascara(veias, vn, vr, comum.CICATRIZ)
        t.veias.append({"mascara": veias, "face": face, "membrana": dentro & (t.rot == comum.PELE)})
    # a borda de trás em arcos (o alfa 0): a primeira linha é o +z, a borda de fora da asa
    corte = np.zeros(t.rot.shape, dtype=bool)
    n = ARCOS[painel]
    prof = float(rng.uniform(1.6, 2.6)) * s
    for c in range(w):
        frac = (c / w) * n
        fr = frac - math.floor(frac)
        d = int(round(prof * math.sin(math.pi * fr))) + int(rng.integers(0, 2))
        corte[y:y + d, x + c] = True
    # a ponta da asa (o painel 3): o canto de fora gasto
    if painel == 3:
        for c in range(w):
            local = (c if lado == "d" else w - 1 - c) / s
            d = int(round(max(0.0, local - 3.5) * 0.9 * s))
            corte[y:y + d, x + c] = True
    t.apagar(corte & dentro)
    # a furada: os buracos (o alfa 0 com a borda de carne) e o rasgo que desce da borda de trás
    if furada:
        bn, br = cor_da_carne(mem)
        if abs(_lu(br) - _lu(mem)) < FOLGA:
            bn, br = _mais_longe([(bn, br), ("Preto-fuligem", P["Preto-fuligem"]), ("Branco-osso", P["Branco-osso"])], mem)
        nb = int(rng.integers(2, 5)) if painel != 2 else int(rng.integers(1, 3))
        feitos = 0
        for _ in range(nb * 10):
            if feitos >= nb:
                break
            raio = float(rng.uniform(0.7, 1.8 if painel == 1 else 1.3))
            cx = float(rng.uniform(fx + raio + 0.5, fx + fw - raio - 0.5))
            cy = float(rng.uniform(fy + 2.5 + raio, fy + fh - raio - 1.0))
            fora = t.disco(cx, cy, raio + 0.6, deform=0.4) & dentro & (t.rot == comum.PELE)
            buraco = t.disco(cx, cy, raio, deform=0.5) & dentro
            if buraco.sum() < 2 or (fora & ~buraco).sum() < 3:
                continue
            if (t.rot[fora] == comum.NADA).any():
                continue
            borda = fora & ~buraco
            t.pintar_mascara(borda, bn, br, comum.FERIDA_BORDA)
            t.apagar(buraco)
            t.buracos.append({"borda": borda, "buraco": buraco, "face": face, "nome_borda": bn, "centro": (cx, cy), "raio": raio})
            feitos += 1
        # o rasgo: uma cunha que desce da borda de trás
        c0 = int(rng.integers(w // 4, max(w // 4 + 1, 3 * w // 4)))
        comp = int(round(float(rng.uniform(0.35, 0.6)) * h))
        rasgo = np.zeros(t.rot.shape, dtype=bool)
        for r in range(comp):
            meia = max(0, int(round((1 - r / max(1, comp)) * 1.2 * s)))
            torto = int(round(r * 0.25))
            rasgo[y + r, max(x, x + c0 + torto - meia):min(x + w, x + c0 + torto + meia + 1)] = True
        beira = np.zeros_like(rasgo)
        beira[:, 1:] |= rasgo[:, :-1]
        beira[:, :-1] |= rasgo[:, 1:]
        beira[1:, :] |= rasgo[:-1, :]
        beira &= ~rasgo & dentro & (t.rot == comum.PELE)
        t.pintar_mascara(beira, bn, br, comum.FERIDA_BORDA)
        t.apagar(rasgo & dentro)
    else:
        if rng.random() < 0.6:
            t.cicatriz(face, mem_nome, mem)


# ------------------------------------------------------------------------------------------------------------------- a textura


def _uma(indice, escala):
    nome = "%s_%02d" % (CRIATURA, indice + 1)
    rng = np.random.default_rng(comum.semente("dragao/%02d" % (indice + 1)))
    couro_i = indice // 2
    padrao = indice % 2
    couro_nome = COUROS[couro_i]
    couro = N[couro_nome]
    t = comum.Tela(DECLARADO[0], DECLARADO[1], DENSIDADE * escala, rng)
    t.couro = couro_i
    t.marcas = []
    t.veias = []
    t.buracos = []
    barriga_nome = "%s (a barriga, x1,2)" % couro_nome
    barriga = comum.derivar(couro, BARRIGA)

    # 1. a pele de todas as caixas; a barriga embaixo do corpo, do pescoço, da cauda e da mandíbula
    cubos = ["corpo", "pescoco", "cabeca", "mandibula", "cauda_1", "cauda_2", "cauda_3", "ponta", "braco", "antebraco", "coxa", "canela"]
    for parte in cubos:
        for k, face in _faces(parte).items():
            if face[2] <= 0 or face[3] <= 0:
                continue
            if k == "baixo" and parte in ("corpo", "pescoco", "mandibula", "cauda_1", "cauda_2", "cauda_3"):
                _barriga(t, face, barriga_nome, barriga)
            else:
                t.pele(face, couro_nome, couro)
    # 2. as escamas (o dorso, os lados, o pescoço, a cauda, o alto da cabeça)
    escamadas = [("corpo", ("cima", "direita", "esquerda")), ("pescoco", ("cima", "direita", "esquerda")), ("cabeca", ("cima",)),
                 ("cauda_1", ("cima", "direita", "esquerda")), ("cauda_2", ("cima", "direita", "esquerda")), ("coxa", ("frente", "tras"))]
    for parte, ks in escamadas:
        fs = _faces(parte)
        for k in ks:
            _escamas(t, fs[k], couro_nome, couro)
    corpo = _faces("corpo")
    grandes = [corpo["cima"], corpo["direita"], corpo["esquerda"], _faces("cauda_1")["cima"], _faces("pescoco")["cima"]]
    # 3. o padrão
    if padrao == 0:
        for _ in range(int(rng.integers(5, 10))):
            t.cicatriz(grandes[int(rng.integers(0, len(grandes)))], couro_nome, couro)
        for f in (corpo["cima"], corpo["direita"], corpo["esquerda"]):
            _escamas_soltas(t, f, couro, int(rng.integers(2, 4)))
        _escamas_soltas(t, _faces("cauda_1")["cima"], couro, 1)
        for _ in range(int(rng.integers(1, 3))):
            t.ferida(grandes[int(rng.integers(0, 3))], couro, tamanho=float(rng.uniform(2.0, 3.5)))
    else:
        for parte in ("corpo", "pescoco", "cauda_1", "cauda_2", "cabeca"):
            for k in ("cima", "direita", "esquerda"):
                _manchas(t, _faces(parte)[k], couro_nome, couro)
        for _ in range(int(rng.integers(4, 8))):
            t.ferida(grandes[int(rng.integers(0, len(grandes)))], couro)
        if abs(_lu(P["Pus-sujo"]) - _lu(couro)) >= 30:
            for _ in range(int(rng.integers(1, 3))):
                t.pustulas(grandes[int(rng.integers(0, len(grandes)))])
    # 4. o rosto, a boca e os dentes
    _olhos(t, couro, injetado=padrao == 1)
    _focinho(t, couro)
    _dentes(t, area("dentes_cima"), para_baixo=True)
    _dentes(t, area("dentes_baixo"), para_baixo=False)
    # 5. os chifres, os espinhos, as garras e as costelas
    chifre_nome, chifre_rgb = _chifres_e_espinhos(t, couro)
    _garras(t, couro)
    _costelas(t)
    # 6. as membranas: as 12 áreas (2 lados x 3 painéis x a inteira e a furada)
    for lado in ("d", "e"):
        for painel in (1, 2, 3):
            for v in ("i", "f"):
                _membrana(t, "membrana_%s_%d_%s" % (lado, painel, v), couro, v == "f")

    mem = comum.derivar(couro, MEMBRANA)
    vn, vr = cor_da_veia(mem)
    resumo = "%s %s %s; %s" % (couro_nome, comum.hexa(couro), tuple(couro), PADROES[padrao])
    olho = ("a órbita de Preto-fuligem #1A1414 com a íris de Vermelho-ferida #8E1B1B" if _lu(couro) >= 100 else
            "a íris de Dente-amarelado #CDBB8A com a fenda de Preto-fuligem #1A1414" + (", injetada" if padrao == 1 else ""))
    legenda = {
        "criatura": CRIATURA,
        "variante": indice,
        "couro": {"nome": couro_nome, "hex": comum.hexa(couro), "rgb": list(couro), "luma": round(_lu(couro), 1)},
        "padrao": PADROES[padrao],
        "feridas": len(t.feridas),
        "buracos_nas_asas": len(t.buracos),
        "resumo": resumo,
        "principais": [
            "couro: %s %s %s, luma %d" % (couro_nome, comum.hexa(couro), tuple(couro), round(_lu(couro))),
            "barriga: x1,2 = %s %s, luma %d" % (comum.hexa(barriga), tuple(barriga), round(_lu(barriga))),
            "membrana: x1,25 = %s %s, luma %d" % (comum.hexa(mem), tuple(mem), round(_lu(mem))),
            "veias: %s %s %s, luma %d" % (vn, comum.hexa(vr), tuple(vr), round(_lu(vr))),
            "olhos: " + olho,
            "chifres e espinhos: %s %s; garras e dentes: Dente-amarelado #CDBB8A; costelas: Branco-osso #D9D0B9" % (
                chifre_nome, comum.hexa(chifre_rgb)),
            "%s; feridas: %d; buracos nas asas furadas: %d" % (PADROES[padrao], len(t.feridas), len(t.buracos)),
        ],
    }
    tx = comum.Textura(CRIATURA, nome, t, DECLARADO, legenda)
    tx.legenda["cores"] = tx.cores_legenda()
    return tx


def gerar(escala=1):
    """As 8 texturas do dragão: o couro indice // 2, o padrão indice % 2."""
    return [_uma(i, escala) for i in range(8)]
