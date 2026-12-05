# -*- coding: utf-8 -*-
"""O ANJO ADORMECIDO: as 8 texturas (4 pedras x 2 níveis de musgo seco), no tamanho declarado 128 x 64 (a especificação 08, seção 6.3,
com a correção C3; a frente novo-anjo, 04/12/2026).

A tabela `UV` é a mesma do `CamadaDoAnjo.java` (o `lab/test_texturas_anjo.py` confere as duas): o nome da parte -> (u, v, w, h, d). Os
planos de 1 face (as metades das faces, a fenda, as penas) têm d = 0 e usam só a face da frente: (u, v, w, h). As peças dos 2 lados que
dividem a mesma área (o braço, o antebraço, o toco do antebraço, o pé, o osso da asa e o toco da asa) aparecem uma vez aqui; as penas têm
uma área por lado (a da direita é o ESPELHO da da esquerda: o osso fica do lado de dentro nas duas).

O que cada textura tem (tudo gerado do zero, nada da Mojang):
- a PEDRA manchada (3 tons: a base, a escura x0,88 e a clara x1,08) de uma das 4 (Mármore-encardido, Calcário-cinza, Granito-rosado-sujo,
  Pedra-de-túmulo), com o grão fino;
- o MUSGO SECO em manchas, pouco (as texturas pares) ou muito (as ímpares), mais no alto das faces de cima, na barra da túnica e nas
  penas; o tom do musgo é o que fica a >= 30 de luma da pedra (a tabela da seção 6.3);
- a SUJEIRA ESCORRIDA de Preto-fuligem: os riscos de 1 texel que descem dos ombros, da túnica e, no rosto, dos olhos (as lágrimas sujas);
- o GASTO (o tom claro x1,12): o nariz, as mãos e a ponta dos pés, de tanto tempo ao relento;
- as DOBRAS da túnica e do véu: os riscos verticais escuros (x0,82);
- o CABELO em cachos (os anéis escuros na cabeça; o véu, ligado em 35% pelo UUID, cobre por cima);
- as 3 FACES, cada uma em 2 metades: a SERENA gasta (os olhos fechados, o nariz gasto, a boca fechada), a RACHADA (a serena com a
  rachadura de Preto-fuligem que desce da testa) e a LISA (sem rosto: só o gasto e duas covas fundas onde seriam os olhos);
- a FENDA (o plano de dentro, atrás das metades: na pose do golpe o rosto racha ao meio e ela aparece): o miolo de Preto-fuligem com a
  borda serrilhada de uma cor da paleta comum a >= 30 de luma da pedra E do miolo (a correção C3: a Carne-viva, senão o Vermelho-ferida;
  sem par que sirva, sem borda);
- as PENAS de pedra (os planos recortados pelo alfa): a faixa de cima e as penas compridas que pendem, mais longas para fora, as pontas
  irregulares e os vãos entre elas; a pena QUEBRADA tem os furos, as penas que faltam e a ponta partida;
- os TOCOS (o do antebraço e o da asa): a ponta partida com a pedra de dentro mais clara (x1,15), as lascas (x1,05) e 1 rachadura torta
  ligada pelos lados (nunca o xadrez: a crítica de 05/12/2026, item 1).
"""
import numpy as np

from . import comum
from .comum import PALETA_COMUM as P
from .comum import PALETA_DAS_NOVAS as N

CRIATURA = "anjo"
DECLARADO = (128, 64)

UV = {
    "cabeca": (0, 0, 8, 8, 8),
    "veu": (32, 0, 9, 11, 9),
    "face_serena_d": (0, 20, 4, 8, 0),
    "face_serena_e": (8, 20, 4, 8, 0),
    "face_rachada_d": (16, 20, 4, 8, 0),
    "face_rachada_e": (24, 20, 4, 8, 0),
    "face_lisa_d": (32, 20, 4, 8, 0),
    "face_lisa_e": (40, 20, 4, 8, 0),
    "fenda": (48, 20, 8, 8, 0),
    "torso": (0, 28, 8, 12, 4),
    "tunica_sup": (24, 28, 10, 8, 6),
    "tunica_inf": (56, 28, 11, 8, 7),
    "braco": (92, 28, 3, 6, 3),             # o _e e o _d (a mesma área)
    "antebraco": (104, 28, 3, 8, 3),        # o _e e o _d
    "toco_antebraco": (116, 28, 3, 3, 3),   # o _e e o _d
    "pe": (0, 44, 3, 2, 4),                 # o _e e o _d
    "osso": (14, 44, 2, 16, 2),             # o _e e o _d
    "pena_1_e": (22, 44, 14, 20, 0),
    "pena_2_e": (36, 44, 14, 20, 0),
    "pena_quebrada_e": (50, 44, 14, 20, 0),
    "toco_asa": (64, 44, 3, 5, 3),          # o _e e o _d
    "pena_1_d": (76, 44, 14, 20, 0),
    "pena_2_d": (90, 44, 14, 20, 0),
    "pena_quebrada_d": (104, 44, 14, 20, 0),
}
# quantas vezes a linha do texOffs aparece no TEXTO do Java (o braço, o antebraço e o toco nascem no laço dos 2 lados, uma linha só; o osso e
# o toco da asa no método asa(), uma linha só; o pé, duas linhas)
NO_JAVA = {"pe": 2}

PEDRAS = [
    ("Mármore-encardido", N["Mármore-encardido"]),
    ("Calcário-cinza", N["Calcário-cinza"]),
    ("Granito-rosado-sujo", N["Granito-rosado-sujo"]),
    ("Pedra-de-túmulo", N["Pedra-de-túmulo"]),
]
# o musgo que serve em cada pedra (a tabela da seção 6.3: >= 30 de luma), pelo nível (pouco, muito)
MUSGOS = {
    "Mármore-encardido": ("Musgo-seco", "Musgo-seco"),
    "Calcário-cinza": ("Musgo-seco", "Musgo-seco-escuro"),
    "Granito-rosado-sujo": ("Musgo-seco-escuro", "Musgo-seco-escuro"),
    "Pedra-de-túmulo": ("Musgo-seco-claro", "Musgo-seco-claro"),
}
NIVEIS = ["pouco musgo seco", "muito musgo seco"]
# a fração do musgo nas faces de cada nível (a área pintada, medida pelo teste)
COBERTURA = (0.05, 0.13)

# os rótulos desta criatura (o comum vai até 15)
PEDRA, MUSGO, SUJEIRA, GASTO, FENDA_MIOLO, FENDA_BORDA, RACHADURA, DOBRA, TRACO, CACHO = range(17, 27)
# a borda da fenda: a 1ª da lista a >= 30 da pedra e do miolo (a correção C3)
BORDAS_DA_FENDA = ["Carne-viva", "Vermelho-ferida", "Dente-amarelado"]
REGUA = 30

CUBOS = ["cabeca", "veu", "torso", "tunica_sup", "tunica_inf", "braco", "antebraco", "toco_antebraco", "pe", "osso", "toco_asa"]
FACES = ["serena", "rachada", "lisa"]


def nome_textura(indice):
    return "%s_%02d" % (CRIATURA, indice + 1)


def paleta():
    """As cores da criatura (a comum e as das novas), para o teste das cores."""
    d = dict(P)
    d.update(N)
    return d


def musgo_de(indice):
    pedra = PEDRAS[indice // 2][0]
    nome = MUSGOS[pedra][indice % 2]
    return nome, N[nome]


def borda_da_fenda(pedra_rgb):
    """A cor da borda da fenda (a correção C3), ou None: a 1ª da lista a >= 30 de luma da pedra e do miolo (o Preto-fuligem)."""
    lp = float(comum.luma(pedra_rgb))
    lm = float(comum.luma(P["Preto-fuligem"]))
    for n in BORDAS_DA_FENDA:
        lb = float(comum.luma(P[n]))
        if abs(lb - lp) >= REGUA and abs(lb - lm) >= REGUA:
            return n
    return None


def _faces(nome):
    return comum.faces(*UV[nome])


def _norte(nome):
    u, v, w, h, _d = UV[nome]
    return (u, v, w, h)


def _rel(face, x, y, w, h):
    fx, fy, _fw, _fh = face
    return (fx + x, fy + y, w, h)


def _tom(nome, rgb, fator, sufixo):
    return "%s (%s, x%s)" % (nome, sufixo, ("%.2f" % fator).replace(".", ",")), comum.derivar(rgb, fator)


def _escuro_30(nome, rgb, queda=40):
    """O tom >= 30 abaixo da pedra (a queda de 40 de luma: o grão de +-10 não leva abaixo da régua na média)."""
    f = comum.fator_para_luma(rgb, queda)
    return "%s (traço, -%d de luma)" % (nome, queda), comum.derivar(rgb, f)


def _pixels(t, pontos, face, nome, rgb, rotulo):
    """Pinta os texels (x, y) dentro da face (no tamanho declarado)."""
    m = np.zeros(t.rot.shape, dtype=bool)
    for (x, y) in pontos:
        xx, yy, ww, hh = t.px(_rel(face, x, y, 1, 1))
        m[yy:yy + hh, xx:xx + ww] = True
    t.pintar_mascara(m, nome, rgb, rotulo)


def _musgo(t, faces, nome, rgb, fracao, sobre=(PEDRA, DOBRA, CACHO)):
    """As manchas de musgo seco nas faces dadas até a fração da área delas (os discos irregulares de raio 0,7 a 2,2)."""
    rng = t.rng
    area = np.zeros(t.rot.shape, dtype=bool)
    for f in faces:
        area |= t.mascara_rect(f)
    alvo = int(area.sum() * fracao)
    feito = np.zeros_like(area)
    tentativas = 0
    while int(feito.sum()) < alvo and tentativas < 400:
        tentativas += 1
        fx, fy, fw, fh = faces[int(rng.integers(0, len(faces)))]
        if fw < 1 or fh < 1:
            continue
        cx = float(rng.uniform(fx, fx + fw))
        cy = float(rng.uniform(fy, fy + fh))
        m = t.disco(cx, cy, float(rng.uniform(0.7, 2.2)), deform=0.5) & t.mascara_rect((fx, fy, fw, fh)) & np.isin(t.rot, sobre)
        feito |= m
    t.pintar_mascara(feito, nome, rgb, MUSGO)
    return int(feito.sum())


def _escorrido(t, face, n, comp=(1, 3), sobre=(PEDRA, DOBRA, MUSGO, CACHO)):
    """A sujeira escorrida de Preto-fuligem: n riscos de 1 texel que descem do alto da face."""
    rng = t.rng
    fx, fy, fw, fh = face
    if fw < 1 or fh < 2:
        return
    s = t.s
    m = np.zeros(t.rot.shape, dtype=bool)
    for _ in range(n):
        x = int(rng.integers(0, fw))
        y0 = int(rng.integers(0, max(1, fh // 3)))
        c = int(rng.integers(comp[0], comp[1] + 1))
        xx, yy, _, _ = t.px(_rel(face, x, y0, 1, 1))
        m[yy:min(yy + c * s, t.px(face)[1] + t.px(face)[3]), xx:xx + s] = True
    m &= t.mascara_rect(face) & np.isin(t.rot, sobre)
    t.pintar_mascara(m, "Preto-fuligem", P["Preto-fuligem"], SUJEIRA)


def _dobras(t, face, nome, rgb, passo=(2, 4)):
    """As dobras verticais (os riscos escuros x0,90, a partir da 2ª linha) numa face da túnica ou do véu."""
    rng = t.rng
    fx, fy, fw, fh = face
    nd, cd = _tom(nome, rgb, 0.90, "dobra")
    pts = []
    x = int(rng.integers(0, 2))
    while x < fw:
        y0 = int(rng.integers(1, 3))
        for y in range(y0, fh):
            pts.append((x, y))
        x += int(rng.integers(passo[0], passo[1] + 1))
    _pixels(t, pts, face, nd, cd, DOBRA)


def _cachos(t, faces, nome, rgb):
    """O cabelo em cachos: os anéis escuros (x0,78) de 2 x 2 com o miolo da pedra, espalhados."""
    rng = t.rng
    nc, cc = _tom(nome, rgb, 0.78, "cacho")
    for f in faces:
        fx, fy, fw, fh = f
        for y in range(0, fh - 1, 2):
            for x in range((y // 2) % 2, fw - 1, 2):
                if rng.random() < 0.8:
                    k = int(rng.integers(0, 4))
                    pts = [(x, y), (x + 1, y), (x, y + 1), (x + 1, y + 1)]
                    del pts[k]
                    _pixels(t, pts, f, nc, cc, CACHO)


def _rosto(t, indice, rosto, pedra_nome, pedra_rgb):
    """Uma face 8 x 8 (as 2 metades juntas: a da direita do bicho é a metade da ESQUERDA da imagem). Devolve as faces (a d e a e)."""
    fd = _norte("face_%s_d" % rosto)
    fe = _norte("face_%s_e" % rosto)
    rng = t.rng
    for f in (fd, fe):
        t.pele(f, pedra_nome, pedra_rgb, PEDRA)

    def ponto(x, y):
        # (x, y) na face inteira de 8 x 8 -> a metade e o lugar nela
        return (fd, x, y) if x < 4 else (fe, x - 4, y)

    def pinta(pts, nome, rgb, rot):
        for (x, y) in pts:
            f, px, py = ponto(x, y)
            _pixels(t, [(px, py)], f, nome, rgb, rot)

    nt, ct = _escuro_30(pedra_nome, pedra_rgb)
    ng, cg = _tom(pedra_nome, pedra_rgb, 1.12, "gasto")
    if rosto in ("serena", "rachada"):
        # os olhos fechados (a pálpebra curva, a pedra -40 de luma), a sobrancelha gasta, o nariz gasto, a boca fechada
        pinta([(1, 2), (2, 3), (3, 2), (5, 2), (6, 3), (7, 2)], nt, ct, TRACO)
        pinta([(1, 1), (2, 1), (5, 1), (6, 1)], ng, cg, GASTO)
        pinta([(3, 4), (4, 4), (3, 5), (4, 5)], ng, cg, GASTO)
        pinta([(3, 6), (4, 6)], nt, ct, TRACO)
        # as lágrimas sujas: de um olho ou dos dois, do canto da pálpebra até o queixo (4 texels), no tom de escorrido (a pedra -32 de
        # luma), mais claro que a pálpebra: na 1ª versão eram curtas (3) e de Preto-fuligem, e de longe liam como 2 olhos pretos de
        # fantasminha (a crítica, item 4)
        nl, cl = _escuro_30(pedra_nome, pedra_rgb, 32)
        nl = nl.replace("traço", "lágrima")
        lados = [2, 6] if rng.random() < 0.5 else [2 if rng.random() < 0.5 else 6]
        for x in lados:
            pinta([(x, y) for y in range(4, 8)], nl, cl, SUJEIRA)
    else:
        # a lisa: o gasto no meio e 2 covas fundas onde seriam os olhos (o escuro, sem pálpebra)
        pinta([(x, y) for x in range(2, 6) for y in range(1, 7)], ng, cg, GASTO)
        pinta([(2, 2), (5, 2)], nt, ct, TRACO)
    if rosto == "rachada":
        # a rachadura desce da testa, torta, passa por um olho e chega ao queixo
        x = int(rng.integers(2, 6))
        pts = []
        for y in range(0, 8):
            pts.append((x, y))
            if rng.random() < 0.45:
                nx = x + (1 if rng.random() < 0.5 else -1)
                if 1 <= nx <= 6:
                    x = nx
                    pts.append((x, y))
        pinta(pts, "Preto-fuligem", P["Preto-fuligem"], RACHADURA)
    return fd, fe


def _fenda(t, pedra_rgb):
    """O plano de dentro (a fenda): o miolo de Preto-fuligem; a borda serrilhada nas colunas 3 e 4 (as que aparecem na fenda aberta)."""
    f = _norte("fenda")
    # a fenda sem o grão: a régua da C3 vale na cor exata (o Vermelho-ferida fica a 30,2 do miolo)
    t.pintar_rect(f, "Preto-fuligem", P["Preto-fuligem"], FENDA_MIOLO, ruido=False)
    borda = borda_da_fenda(pedra_rgb)
    if borda is None:
        return None
    rng = t.rng
    pts = []
    for y in range(8):
        if rng.random() < 0.55:
            pts.append((3, y))
        if rng.random() < 0.55:
            pts.append((4, y))
        # a borda de fora: as colunas 2 e 5 quase sempre
        pts.append((2, y))
        pts.append((5, y))
    m = np.zeros(t.rot.shape, dtype=bool)
    for (x, y) in pts:
        xx, yy, ww, hh = t.px(_rel(f, x, y, 1, 1))
        m[yy:yy + hh, xx:xx + ww] = True
    t.pintar_mascara(m, borda, P[borda], FENDA_BORDA, ruido=False)
    return borda


def _penas(t, rect, pedra_nome, pedra_rgb, quebrada, espelho, rng_formas):
    """Um plano de penas 14 x 20 (a coluna 0 é a do osso; `espelho`: a do osso é a 13). A faixa de cima (as linhas 0 a 3), as penas de 2 de
    largura que pendem, mais longas para fora (de 9 a 19 linhas), as pontas irregulares e o vão entre elas (o alfa 0). A quebrada: as
    penas que faltam, os furos e a ponta partida."""
    x0, y0, w, h = rect
    s = t.s
    nd, cd = _tom(pedra_nome, pedra_rgb, 0.82, "dobra")
    t.pele(rect, pedra_nome, pedra_rgb, PEDRA)
    corte = np.zeros(t.rot.shape, dtype=bool)
    riscos = []
    for k in range(0, w, 2):
        col = k  # a distância ao osso
        comp = int(round(9 + 10 * (col / (w - 1)) + rng_formas.integers(-1, 2)))
        if quebrada and rng_formas.random() < 0.35:
            comp = int(rng_formas.integers(4, 8))
        comp = max(4, min(h, comp))
        for c in (col, col + 1):
            if c >= w:
                continue
            cx = (w - 1 - c) if espelho else c
            # a ponta: a 2ª coluna da pena 1 linha mais curta
            cc = comp - (1 if c == col + 1 else 0)
            xx, yy, _, _ = t.px((x0 + cx, y0 + cc, 1, h - cc))
            corte[yy:t.px(rect)[1] + t.px(rect)[3], xx:xx + s] = True
        # o risco entre as penas (a dobra), da faixa de cima até a ponta
        cx = (w - 1 - (col + 1)) if espelho else col + 1
        if col + 1 < w:
            riscos += [(cx, y) for y in range(4, comp - 1)]
    # a faixa de cima: as penas pequenas em escama (o risco a cada 3)
    riscos += [(x, 2) for x in range(0, w, 3)]
    _pixels(t, riscos, rect, nd, cd, DOBRA)
    if quebrada:
        # os furos e a quina partida de fora
        for _ in range(3):
            cx = float(rng_formas.uniform(x0 + 2, x0 + w - 2))
            cy = float(rng_formas.uniform(y0 + 5, y0 + h - 4))
            corte |= t.disco(cx, cy, float(rng_formas.uniform(0.8, 1.6)), deform=0.6) & t.mascara_rect(rect)
        qx = x0 + (0 if espelho else w - 5)
        corte |= t.mascara_rect((qx, y0, 5, 3)) & t.disco(qx + (0 if espelho else 5), y0, 4.0, deform=0.4)
    t.apagar(corte & t.mascara_rect(rect))


def _toco(t, face_quebrada, pedra_nome, pedra_rgb):
    """A ponta partida: a pedra de dentro mais clara (x1,15), irregular (2 ou 3 lascas um pouco mais escuras, x1,05, juntas num canto) e 1
    rachadura torta de Preto-fuligem que corta a face de uma borda à outra, sempre ligada pelos lados (nunca na diagonal) e sem deixar
    texel de pedra cercado de rachadura. Nada alternado texel a texel: na 1ª versão (04/12/2026) os pontos sorteados por coluna e por
    linha formavam um xadrez 3 x 3 de preto e claro que, nas fotos, lia como a textura faltando do jogo (a crítica, item 1)."""
    rng = t.rng
    nc, cc = _tom(pedra_nome, pedra_rgb, 1.15, "de dentro")
    nl, cl = _tom(pedra_nome, pedra_rgb, 1.05, "lasca")
    t.pintar_rect(face_quebrada, nc, cc, GASTO)
    fx, fy, fw, fh = face_quebrada
    # as lascas: um canto sorteado e 1 ou 2 vizinhos dele pelos lados
    cx = 0 if rng.random() < 0.5 else fw - 1
    cy = 0 if rng.random() < 0.5 else fh - 1
    lascas = [(cx, cy), (cx + (1 if cx == 0 else -1), cy)]
    if rng.random() < 0.5:
        lascas.append((cx, cy + (1 if cy == 0 else -1)))
    _pixels(t, lascas, face_quebrada, nl, cl, GASTO)
    _pixels(t, rachadura_do_toco(rng, fw, fh), face_quebrada, "Preto-fuligem", P["Preto-fuligem"], RACHADURA)


def rachadura_do_toco(rng, fw, fh):
    """A rachadura da ponta partida (os texels da face fw x fh): desce da borda de cima à de baixo, 1 texel por linha, com 1 desvio de lado
    no máximo (o desvio pinta os 2 texels da linha: a linha fica ligada pelos lados). Refaz o sorteio se algum texel de pedra ficar cercado
    de rachadura nos lados que tem dentro da face (o ponto solto que lê como xadrez)."""
    for _ in range(20):
        # começa no meio da borda (a rachadura colada na quina lia como a aresta do cubo)
        x = fw // 2 if fw >= 3 else int(rng.integers(0, fw))
        pts = []
        desvio = int(rng.integers(1, fh)) if fh > 1 and rng.random() < 0.7 else -1
        for y in range(fh):
            if y == desvio:
                nx = x + (1 if (x == 0 or (x < fw - 1 and rng.random() < 0.5)) else -1)
                pts.append((x, y))
                x = nx
            pts.append((x, y))
        if not texel_cercado(set(pts), fw, fh):
            return sorted(set(pts))
    return [(fw // 2, y) for y in range(fh)]


def texel_cercado(rach, fw, fh):
    """Algum texel de fora da rachadura tem todos os vizinhos de lado (dentro da face) na rachadura? Ou algum da rachadura tem todos fora?"""
    for x in range(fw):
        for y in range(fh):
            viz = [(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)) if 0 <= x + dx < fw and 0 <= y + dy < fh]
            dentro = (x, y) in rach
            if viz and all(((v in rach) != dentro) for v in viz):
                return True
    return False


def _uma(indice, escala):
    nome = nome_textura(indice)
    rng = np.random.default_rng(comum.semente("anjo/%02d" % (indice + 1)))
    rng_formas = np.random.default_rng(comum.semente("anjo/formas/%02d" % (indice + 1)))
    pedra_nome, pedra_rgb = PEDRAS[indice // 2]
    nivel = indice % 2
    musgo_nome, musgo_rgb = musgo_de(indice)
    t = comum.Tela(DECLARADO[0], DECLARADO[1], escala, rng)

    # 1. a pedra manchada em todos os cubos
    for parte in CUBOS:
        for k, f in _faces(parte).items():
            t.pele(f, pedra_nome, pedra_rgb, PEDRA)

    # 2. o véu: as dobras; a frente vazada (fica a borda de cima e a dos lados); embaixo, aberto
    veu = _faces("veu")
    for k in ("direita", "esquerda", "tras"):
        _dobras(t, veu[k], pedra_nome, pedra_rgb, (3, 4))
    fx, fy, fw, fh = veu["frente"]
    t.apagar(t.mascara_rect((fx + 1, fy + 1, fw - 2, fh - 1)))
    t.apagar(t.mascara_rect(veu["baixo"]))

    # 3. a cabeça: o cabelo em cachos no alto, nos lados e atrás (o véu cobre por cima)
    cab = _faces("cabeca")
    _cachos(t, [cab["cima"], _rel(cab["direita"], 0, 0, 8, 5), _rel(cab["esquerda"], 0, 0, 8, 5), cab["tras"]], pedra_nome, pedra_rgb)

    # 4. as túnicas e o torso: as dobras
    for parte, passo in (("torso", (3, 4)), ("tunica_sup", (3, 5)), ("tunica_inf", (3, 4))):
        fa = _faces(parte)
        for k in ("frente", "tras", "direita", "esquerda"):
            _dobras(t, fa[k], pedra_nome, pedra_rgb, passo)

    # 5. as mãos (as 3 últimas linhas do antebraço) e a ponta dos pés: o gasto; os dedos (o risco escuro)
    ng, cg = _tom(pedra_nome, pedra_rgb, 1.12, "gasto")
    nt, ct = _escuro_30(pedra_nome, pedra_rgb)
    ab = _faces("antebraco")
    for k in ("frente", "tras", "direita", "esquerda"):
        fx, fy, fw, fh = ab[k]
        t.pintar_rect((fx, fy + 5, fw, 3), ng, cg, GASTO)
    _pixels(t, [(1, 6), (1, 7)], ab["frente"], nt, ct, TRACO)
    # a ponta da mão (a face de baixo do antebraço, 3 x 3): as pontas dos 3 dedos no gasto, separadas pelos 2 vãos escuros que vêm da
    # frente (o traço) e a palma de trás na pedra; antes, o quadrado liso do gasto (a crítica, item 8)
    fx, fy, fw, fh = ab["baixo"]
    t.pintar_rect(ab["baixo"], ng, cg, GASTO)
    _pixels(t, [(1, 0), (1, 1)], ab["baixo"], nt, ct, TRACO)
    nd, cd = _tom(pedra_nome, pedra_rgb, 0.90, "dobra")
    _pixels(t, [(x, fh - 1) for x in range(fw)], ab["baixo"], nd, cd, DOBRA)
    pe = _faces("pe")
    t.pintar_rect(_rel(pe["frente"], 0, 0, 3, 2), ng, cg, GASTO)
    _pixels(t, [(1, 0), (1, 1)], pe["frente"], nt, ct, TRACO)

    # 6. os tocos: a ponta partida (a de baixo do antebraço; a de cima da asa)
    _toco(t, _faces("toco_antebraco")["baixo"], pedra_nome, pedra_rgb)
    _toco(t, _faces("toco_asa")["cima"], pedra_nome, pedra_rgb)

    # 7. as 3 faces e a fenda
    for rosto in FACES:
        _rosto(t, indice, rosto, pedra_nome, pedra_rgb)
    borda = _fenda(t, pedra_rgb)

    # 8. as penas (a direita é o espelho da esquerda: as mesmas formas)
    for lado, espelho in (("e", False), ("d", True)):
        rf = np.random.default_rng(comum.semente("anjo/penas/%02d" % (indice + 1)))
        _penas(t, _norte("pena_1_" + lado), pedra_nome, pedra_rgb, False, espelho, rf)
        _penas(t, _norte("pena_2_" + lado), pedra_nome, pedra_rgb, False, espelho, rf)
        _penas(t, _norte("pena_quebrada_" + lado), pedra_nome, pedra_rgb, True, espelho, rf)

    # 9. o musgo seco: no alto (as faces de cima), na barra da túnica, nas penas e espalhado
    cima = [_faces(p)["cima"] for p in ("veu", "cabeca", "tunica_sup", "tunica_inf", "braco", "pe")]
    barra = [_rel(_faces("tunica_inf")[k], 0, 4, _faces("tunica_inf")[k][2], 4) for k in ("frente", "tras", "direita", "esquerda")]
    penas = [_norte("pena_%s_%s" % (p, l)) for p in ("1", "2", "quebrada") for l in ("e", "d")]
    resto = []
    for parte in ("torso", "tunica_sup", "braco", "antebraco", "osso"):
        resto += [f for k, f in _faces(parte).items() if k in ("frente", "tras", "direita", "esquerda")]
    fr = COBERTURA[nivel]
    musgo_px = _musgo(t, cima, musgo_nome, musgo_rgb, min(0.6, fr * 3))
    musgo_px += _musgo(t, barra, musgo_nome, musgo_rgb, min(0.5, fr * 2.5))
    musgo_px += _musgo(t, penas, musgo_nome, musgo_rgb, fr)
    musgo_px += _musgo(t, resto, musgo_nome, musgo_rgb, fr * 0.6)
    # as faces do rosto: o musgo só na de pouco rosto (a lisa) e no muito
    if nivel == 1:
        musgo_px += _musgo(t, [_norte("face_lisa_d"), _norte("face_lisa_e")], musgo_nome, musgo_rgb, 0.12)

    # 10. a sujeira escorrida: dos ombros, do torso e da túnica
    # (pouca: na 1ª rodada de fotos, 04/12/2026, os riscos compridos de 1 em cada face liam como buracos pretos)
    for parte in ("torso", "tunica_sup", "tunica_inf", "veu"):
        fa = _faces(parte)
        for k in ("frente", "tras", "direita", "esquerda"):
            if rng.random() < 0.35 + 0.25 * nivel:
                _escorrido(t, fa[k], 1 + int(rng.random() < 0.3 * nivel))

    legenda = {
        "criatura": CRIATURA,
        "variante": indice,
        "pedra": {"nome": pedra_nome, "hex": comum.hexa(pedra_rgb), "rgb": list(pedra_rgb), "luma": round(float(comum.luma(pedra_rgb)), 1)},
        "musgo": {"nome": musgo_nome, "hex": comum.hexa(musgo_rgb), "rgb": list(musgo_rgb), "luma": round(float(comum.luma(musgo_rgb)), 1)},
        "nivel": NIVEIS[nivel],
        "musgo_px": musgo_px,
        "borda_da_fenda": borda,
        "resumo": "pedra %s %s; %s (%s %s)" % (pedra_nome, comum.hexa(pedra_rgb), NIVEIS[nivel], musgo_nome, comum.hexa(musgo_rgb)),
        "principais": ["pedra: %s %s %s, luma %.0f" % (pedra_nome, comum.hexa(pedra_rgb), tuple(pedra_rgb), float(comum.luma(pedra_rgb))),
                       "musgo: %s %s %s, luma %.0f (%s)" % (musgo_nome, comum.hexa(musgo_rgb), tuple(musgo_rgb), float(comum.luma(musgo_rgb)),
                                                             NIVEIS[nivel]),
                       "sujeira e rachaduras: Preto-fuligem #1A1414 (26, 20, 20), luma 21",
                       "a fenda: o miolo Preto-fuligem #1A1414; a borda %s" % (
                           "%s %s" % (borda, comum.hexa(P[borda])) if borda else "nenhuma (sem par a >= 30)"),
                       "os traços do rosto: a pedra -40 de luma; o gasto: a pedra x1,12"],
    }
    tx = comum.Textura(CRIATURA, nome, t, DECLARADO, legenda)
    tx.legenda["cores"] = tx.cores_legenda()
    return tx


def gerar(escala=1):
    """As 8 texturas do anjo (a variante 0 a 7 = a pedra indice // 2, o musgo indice % 2: pouco, muito)."""
    return [_uma(i, escala) for i in range(8)]
