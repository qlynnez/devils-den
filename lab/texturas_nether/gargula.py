# -*- coding: utf-8 -*-
"""A GÁRGULA: as 8 texturas de pedra, as 8 acordadas e a dos olhos de brasa, no tamanho declarado 128 x 64 (1 pixel por unidade; a
especificação 08, seção 6.2; a frente novo-gargula, 04/12/2026). Tudo gerado do zero, nada da Mojang.

A tabela `UV` é a mesma do `CamadaDaGargula.java` (o `lab/test_texturas_gargula.py` confere as duas): o nome da parte -> (u, v, w, h, d).
Os planos de 1 face (as faces, as membranas, as orelhas, a barba, a língua, as garras) têm d = 0. O lado direito é o espelho do esquerdo
(a mesma área da textura).

A ordem: a textura i (0 a 7) é a pedra i // 2 e o padrão i % 2 (a mesma conta do `AparenciaDaGargula.pedra()`):
- as 4 PEDRAS da `comum.PALETA_DAS_NOVAS`: Basalto-sujo #3A393B (58, 57, 59; luma 57), Pedra-de-telhado #5B5955 (91, 89, 85; luma 89),
  Arenito-encardido #8E7D62 (142, 125, 98; luma 127), Calcário-claro #A7A196 (167, 161, 150; luma 161); a pedra manchada em 3 tons (a
  base, a escura x0,88, a clara x1,08), o ENCARDIDO (os escorridos verticais x0,80 que descem do alto de cada face, a chuva de anos) e as
  ARESTAS gastas (a linha de cima de cada face x1,15: a luz pega na quina);
- os 2 PADRÕES de rachadura: P1 as rachaduras finas espalhadas (curtas, muitas); P2 a pedra lascada (poucas e longas, e as LASCAS: os
  cantos quebrados com a pedra nova de dentro, x1,25); a rachadura de pedra é a pedra x0,45 (o contraste >= 30 de luma em todas);
- o ROSTO na frente da cabeça (o que fica de longe, sem os planos da face): as 2 órbitas de Preto-fuligem #1A1414 (a correção C2: o olho
  é um buraco escuro de 1 pixel no mínimo), a testa franzida (x0,70), o nariz claro e a boca de Preto-fuligem;
- os 3 PLANOS DA FACE (só um aceso por indivíduo): a careta (a testa em V, o focinho franzido e as presas de pedra x1,30 na boca torta), a
  boca escancarada (o fundo de Preto-fuligem, as 2 fileiras de dentes de pedra) e os olhos vazios (as órbitas fundas 3 x 3, o fundo de
  Preto-fuligem, a borda de cima clara); fora deles, transparente (o rosto de baixo aparece; os olhos ficam livres para o brilho);
- as asas: o osso da asa (x0,90 com os nós claros) e a MEMBRANA de pedra fina (x0,75), com as nervuras (x0,95), os FUROS e a borda de
  baixo rasgada pelo alfa; as orelhas pontudas, a barba em mechas e a língua de pedra recortadas pelo alfa; as garras escuras (x0,60).
As ACORDADAS (`gargula_NN_acordada.png`): a MESMA pedra e as mesmas rachaduras (a mesma semente), ABERTAS: cada rachadura alarga para 2
pixels (e 40% descem 1), mais as FENDAS DO DESPERTAR (o peito, a testa, as costas e as coxas; desde a crítica de 04/12/2026), e
o miolo é a carne viva por baixo da pedra: no Basalto-sujo, Carne-viva #B04A4F (176, 74, 79; luma 96); nas outras 3, Vermelho-ferida
#8E1B1B (142, 27, 27; luma 51); o contraste do miolo com a pedra >= 36 de luma em todas. A língua acordada é de Carne-viva.
A dos OLHOS (`gargula_olhos.png`, uma só: o rosto é o mesmo em todas): a Brasa #E2571E (226, 87, 30; luma 112) nos 4 pixels dos olhos da
frente da cabeça e no fundo das órbitas da face "olhos vazios", a Brasa-fraca #7A2A12 em volta; o resto transparente (no
`RenderType.eyes`, o preto não soma nada).
"""
import numpy as np

from . import comum
from .comum import PALETA_COMUM as P
from .comum import PALETA_DAS_NOVAS as N

CRIATURA = "gargula"
DECLARADO = (128, 64)

UV = {
    "corpo": (0, 0, 8, 10, 6),
    "cabeca": (28, 0, 7, 7, 7),
    "mandibula": (56, 0, 5, 2, 4),
    "focinho_comprido": (74, 0, 3, 3, 4),
    "focinho_achatado": (88, 0, 4, 2, 2),
    "chifre_1": (100, 0, 2, 3, 2),      # o _e e o _d
    "chifre_2": (108, 0, 2, 3, 2),      # o _e e o _d
    "chifre_3": (116, 0, 1, 3, 1),      # o _e e o _d
    "garra": (120, 0, 3, 3, 0),         # o _e e o _d
    "braco": (0, 16, 3, 7, 3),          # o _e e o _d
    "antebraco": (12, 16, 3, 8, 3),     # o _e e o _d
    "coxa": (24, 16, 3, 5, 4),          # o _e e o _d
    "canela": (38, 16, 3, 6, 3),        # o _e e o _d
    "asa_1": (50, 16, 9, 2, 1),         # o _e e o _d
    "asa_2": (50, 19, 8, 2, 1),         # o _e e o _d
    "membrana_1": (70, 16, 9, 10, 0),   # o _e e o _d
    "membrana_2": (79, 16, 8, 12, 0),   # o _e e o _d
    "orelha": (87, 16, 3, 4, 0),        # o _e e o _d
    "barba": (90, 16, 3, 4, 0),
    "lingua": (93, 16, 2, 5, 0),
    "face_careta": (95, 16, 7, 7, 0),
    "face_boca": (102, 16, 7, 7, 0),
    "face_vazios": (109, 16, 7, 7, 0),
    "cauda_1": (0, 28, 2, 2, 6),
    "cauda_2": (16, 28, 2, 2, 6),
}
COMPARTILHADAS = {"chifre_1": 2, "chifre_2": 2, "chifre_3": 2, "garra": 2, "braco": 2, "antebraco": 2, "coxa": 2, "canela": 2,
                  "asa_1": 2, "asa_2": 2, "membrana_1": 2, "membrana_2": 2, "orelha": 2}
CAIXAS = [n for n, uv in UV.items() if uv[4] > 0]
PLANOS = [n for n, uv in UV.items() if uv[4] == 0]

PEDRAS = [(n, N[n]) for n in ("Basalto-sujo", "Pedra-de-telhado", "Arenito-encardido", "Calcário-claro")]
MIOLO = {"Basalto-sujo": "Carne-viva", "Pedra-de-telhado": "Vermelho-ferida", "Arenito-encardido": "Vermelho-ferida",
         "Calcário-claro": "Vermelho-ferida"}
PADROES = ["P1 as rachaduras finas espalhadas", "P2 a pedra lascada: poucas rachaduras longas e os cantos quebrados"]
ACORDADA = "_acordada"
OLHOS = "gargula_olhos"
RACHADURA = 0.45     # a rachadura de pedra: a pedra x0,45
OLHOS_DA_FRENTE = [(1, 2), (2, 2), (4, 2), (5, 2)]   # na frente da cabeça (7 x 7)
ORBITAS_VAZIAS = [(0, 1, 3, 3), (4, 1, 3, 3)]        # na face "olhos vazios" (7 x 7)
FUNDO_DAS_VAZIAS = [(1, 2), (5, 2)]


def nome_textura(indice, acordada=False):
    return "%s_%02d%s" % (CRIATURA, indice + 1, ACORDADA if acordada else "")


def paleta():
    """As cores da criatura (a comum e as pedras), para o teste das cores."""
    d = dict(P)
    for n, c in PEDRAS:
        d[n] = c
    return d


def _faces(nome):
    return comum.faces(*UV[nome])


def _plano(nome):
    u, v, w, h, _ = UV[nome]
    return (u, v, w, h)


def _px(t, x, y, nome, rgb, rot):
    t.pintar_rect((x, y, 1, 1), nome, rgb, rot, ruido=False)


def _rachaduras(indice):
    """As rachaduras da textura (a mesma lista na de pedra e na acordada): cada uma, a lista de pixels (x, y) declarados, dentro de uma
    face só. E as lascas (P2): os retângulos dos cantos quebrados."""
    rng = np.random.default_rng(comum.semente("gargula/rachaduras/%02d" % (indice + 1)))
    padrao = indice % 2
    alvos = []
    for parte in ("corpo", "cabeca", "braco", "antebraco", "coxa", "canela", "cauda_1", "asa_1"):
        for k, f in _faces(parte).items():
            if f[2] >= 3 and f[3] >= 3:
                alvos.append(f)
    n = int(rng.integers(12, 16)) if padrao == 0 else int(rng.integers(5, 8))
    lista = []
    for _ in range(n):
        fx, fy, fw, fh = alvos[int(rng.integers(0, len(alvos)))]
        comp = int(rng.integers(2, 5)) if padrao == 0 else int(rng.integers(5, 10))
        x = int(rng.integers(fx, fx + fw))
        y = int(rng.integers(fy, fy + fh))
        dx, dy = [(1, 1), (-1, 1), (0, 1), (1, 0)][int(rng.integers(0, 4))]
        pts = []
        for _i in range(comp):
            if fx <= x < fx + fw and fy <= y < fy + fh and (x, y) not in pts:
                pts.append((x, y))
            # o zigue-zague
            if rng.random() < 0.45:
                x += int(rng.integers(-1, 2))
            else:
                x += dx
                y += dy
            # rente à borda: a rachadura dobra, não sai da face
            x = min(max(x, fx), fx + fw - 1)
            y = min(max(y, fy), fy + fh - 1)
        if pts:
            lista.append({"face": (fx, fy, fw, fh), "pixels": pts})
    lascas = []
    if padrao == 1:
        for parte in ("corpo", "cabeca", "coxa", "braco"):
            f = _faces(parte)["frente"]
            fx, fy, fw, fh = f
            canto = int(rng.integers(0, 2))
            w = int(rng.integers(1, 3))
            h = int(rng.integers(1, 3))
            x = fx if canto == 0 else fx + fw - w
            lascas.append((x, fy, w, h))
    return lista, lascas


def _alargar(r, rng):
    """A rachadura aberta: cada pixel ganha SEMPRE o vizinho do lado (a fenda de 2 pixels) e, com 40%, o de baixo (dentro da mesma face).
    Desde a crítica de 04/12/2026 (a correção 4: o acordar quase não se via; antes, só 60% ganhavam o vizinho do lado)."""
    fx, fy, fw, fh = r["face"]
    out = list(r["pixels"])
    livre = _fora_do_rosto()
    for (x, y) in r["pixels"]:
        nx = x + (1 if rng.random() < 0.5 else -1)
        if not fx <= nx < fx + fw:
            nx = x - (nx - x)
        if fx <= nx < fx + fw and (nx, y) not in out and livre(nx, y):
            out.append((nx, y))
        if rng.random() < 0.4 and fy <= y + 1 < fy + fh and (x, y + 1) not in out and livre(x, y + 1):
            out.append((x, y + 1))
    return out


def _fora_do_rosto():
    """O alargar não entra nas órbitas nem na boca da frente da cabeça (os olhos de pedra continuam buracos escuros)."""
    cx, cy, _, _ = _faces("cabeca")["frente"]
    rosto = {(cx + x, cy + y) for (x, y) in OLHOS_DA_FRENTE} | {(cx + x, cy + 5) for x in range(1, 6)} | {(cx + 1, cy + 6), (cx + 5, cy + 6)}
    return lambda x, y: (x, y) not in rosto


# AS FENDAS DO DESPERTAR (a correção 4 da crítica, 04/12/2026): só na acordada, as fendas grandes que se leem de longe pela ÁREA e pela
# clareza (o dono é daltônico): no peito, o rasgo do esterno ao umbigo; na cabeça, a testa partida; nas costas, ao longo da espinha; nas
# coxas, a frente. Os pontos são relativos à face; nenhum cai nas órbitas (OLHOS_DA_FRENTE) nem na boca (as linhas 5 e 6 da cabeça).
FENDAS_DO_DESPERTAR = {
    "corpo/frente": [(3, 0), (3, 1), (4, 1), (4, 2), (3, 2), (3, 4), (2, 4), (3, 5), (2, 5), (3, 6), (4, 6), (4, 7), (5, 7), (5, 8),
                     (4, 8), (5, 9), (0, 5), (1, 5), (1, 6), (7, 4), (6, 4), (7, 5), (6, 6), (7, 6)],
    "cabeca/frente": [(3, 0), (2, 0), (3, 1), (0, 3), (0, 4), (6, 3), (6, 4)],
    "corpo/tras": [(2, 0), (2, 1), (5, 2), (5, 3), (2, 4), (2, 5), (5, 6), (5, 7), (2, 8), (2, 9)],
    "coxa/frente": [(1, 0), (1, 1), (0, 2), (1, 2), (1, 3)],
}


def _fendas_do_despertar():
    """As fendas grandes só da acordada (a mesma lista nas 8): cada uma, uma rachadura a mais, dentro de uma face."""
    lista = []
    for chave, pts in FENDAS_DO_DESPERTAR.items():
        parte, face = chave.split("/")
        fx, fy, fw, fh = _faces(parte)[face]
        lista.append({"face": (fx, fy, fw, fh), "pixels": [(fx + x, fy + y) for (x, y) in pts]})
    return lista


def _pedra(t, nome, rgb):
    """A pedra manchada em todas as caixas, o encardido e as arestas gastas."""
    esc = comum.derivar(rgb, 0.80)
    cla = comum.derivar(rgb, 1.15)
    for parte in CAIXAS:
        for k, f in _faces(parte).items():
            t.pele(f, nome, rgb, comum.PELE)
            fx, fy, fw, fh = f
            if k in ("frente", "tras", "direita", "esquerda") and fh >= 4:
                # o encardido: escorridos verticais de 1 pixel que descem do alto
                for x in range(fx, fx + fw):
                    if t.rng.random() < 0.30:
                        comp = int(t.rng.integers(2, max(3, fh // 2 + 1)))
                        t.pintar_rect((x, fy, 1, comp), nome + " (encardida, x0,80)", esc, comum.PELE)
                # a aresta gasta: a linha de cima, clara, com falhas
                for x in range(fx, fx + fw):
                    if t.rng.random() < 0.55:
                        t.pintar_rect((x, fy, 1, 1), nome + " (aresta, x1,15)", cla, comum.PELE)


def _rosto(t, nome, rgb):
    """O rosto na frente da cabeça (o de longe): as órbitas de Preto-fuligem, a testa franzida, o nariz e a boca."""
    fr = _faces("cabeca")["frente"]
    fx, fy, _, _ = fr
    esc = comum.derivar(rgb, 0.70)
    cla = comum.derivar(rgb, 1.20)
    for (x, y) in [(0, 1), (1, 1), (2, 1), (4, 1), (5, 1), (6, 1)]:
        _px(t, fx + x, fy + y, nome + " (sombra, x0,70)", esc, comum.PELE)
    for (x, y) in OLHOS_DA_FRENTE:
        _px(t, fx + x, fy + y, "Preto-fuligem", P["Preto-fuligem"], comum.OLHO)
    for (x, y) in [(3, 2), (3, 3)]:
        _px(t, fx + x, fy + y, nome + " (clara, x1,20)", cla, comum.PELE)
    for (x, y) in [(2, 4), (4, 4)]:
        _px(t, fx + x, fy + y, nome + " (sombra, x0,70)", esc, comum.PELE)
    for x in range(1, 6):
        _px(t, fx + x, fy + 5, "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    for x in (1, 5):
        _px(t, fx + x, fy + 6, "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    # a mandíbula: o céu da boca (a face de cima) escuro; os focinhos: as narinas
    cx, cy, cw, ch = _faces("mandibula")["cima"]
    t.pintar_rect((cx, cy, cw, ch), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA, ruido=False)
    for f, nar in (("focinho_comprido", [(0, 1), (2, 1)]), ("focinho_achatado", [(0, 0), (3, 0)])):
        ffx, ffy, _, _ = _faces(f)["frente"]
        for (x, y) in nar:
            _px(t, ffx + x, ffy + y, "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)


def _corpo(t, nome, rgb):
    """O peito esculpido (os peitorais, o sulco do meio), a espinha nas costas e as garras dos pés."""
    esc = comum.derivar(rgb, 0.70)
    cla = comum.derivar(rgb, 1.15)
    fx, fy, fw, fh = _faces("corpo")["frente"]
    for x in range(1, 7):
        if x not in (3, 4):
            _px(t, fx + x, fy + 3, nome + " (sombra, x0,70)", esc, comum.PELE)
    for y in range(4, 9):
        _px(t, fx + 4, fy + y, nome + " (sombra, x0,70)", esc, comum.PELE)
    for y in (5, 7):
        for x in (1, 2, 6):
            _px(t, fx + x, fy + y, nome + " (sombra, x0,70)", esc, comum.PELE)
    tx, ty, tw, th = _faces("corpo")["tras"]
    for y in range(1, th, 2):
        _px(t, tx + 3, ty + y, nome + " (aresta, x1,15)", cla, comum.PELE)
        _px(t, tx + 4, ty + y, nome + " (aresta, x1,15)", cla, comum.PELE)
    # os dedos dos pés: a frente da canela, as 2 linhas de baixo partidas em 3
    cx, cy, cw, ch = _faces("canela")["frente"]
    for y in (ch - 2, ch - 1):
        _px(t, cx + 1, cy + y, nome + " (sombra, x0,70)", esc, comum.PELE)
    bx, by, bw, bh = _faces("canela")["baixo"]
    t.pintar_rect((bx, by, bw, bh), nome + " (sombra, x0,70)", esc, comum.PELE)
    # os chifres: os anéis escuros
    for c in ("chifre_1", "chifre_2", "chifre_3"):
        for k, f in _faces(c).items():
            if k in ("frente", "tras", "direita", "esquerda"):
                ffx, ffy, ffw, ffh = f
                t.pintar_rect((ffx, ffy + 1, ffw, 1), nome + " (sombra, x0,70)", esc, comum.PELE)
    # o osso das asas: os nós claros
    for a in ("asa_1", "asa_2"):
        ffx, ffy, ffw, ffh = _faces(a)["frente"]
        for x in range(0, ffw, 3):
            _px(t, ffx + x, ffy, nome + " (aresta, x1,15)", cla, comum.PELE)
    # a ponta da cauda: a face do fim escura
    ex, ey, ew, eh = _faces("cauda_2")["tras"]
    t.pintar_rect((ex, ey, ew, eh), nome + " (sombra, x0,70)", esc, comum.PELE)


def _membrana(t, nome, rgb, rect, rng):
    """A membrana de pedra fina: x0,75, as nervuras x0,95 que descem do osso em leque, os furos e a borda de baixo rasgada."""
    x0, y0, w, h = rect
    mem = comum.derivar(rgb, 0.75)
    ner = comum.derivar(rgb, 0.95)
    t.pele(rect, nome + " (membrana, x0,75)", mem, comum.PELE)
    for k in range(0, w, 3):
        for y in range(h):
            x = x0 + min(w - 1, k + (y * k) // (3 * h))
            _px(t, x, y0 + y, nome + " (nervura, x0,95)", ner, comum.PELE)
    m = np.zeros(t.rot.shape, dtype=bool)
    s = t.s
    for _ in range(int(rng.integers(2, 4))):
        hx = int(rng.integers(x0 + 1, x0 + w - 1))
        hy = int(rng.integers(y0 + 2, y0 + h - 2))
        m[hy * s:(hy + 1) * s, hx * s:(hx + 1 + int(rng.integers(0, 2))) * s] = True
    # a borda de baixo rasgada: um pente de alturas
    for x in range(x0, x0 + w):
        corte = int(rng.integers(0, 4))
        if corte:
            m[(y0 + h - corte) * s:(y0 + h) * s, x * s:(x + 1) * s] = True
    t.apagar(m)


def _planos(t, nome, rgb, rng, acordada):
    """As orelhas, a barba, a língua, as garras e os 3 planos da face; o alfa recorta a forma."""
    esc = comum.derivar(rgb, 0.70)
    cla = comum.derivar(rgb, 1.30)
    garra = comum.derivar(rgb, 0.60)
    # a orelha pontuda (3 x 4): o triângulo
    ox, oy, ow, oh = _plano("orelha")
    for y in range(oh):
        for x in range(ow):
            if x <= 2 - (3 - y) // 2 or y == 3:
                if x == 0 or y == 3:
                    _px(t, ox + x, oy + y, nome + " (sombra, x0,70)", esc, comum.PELE)
                else:
                    _px(t, ox + x, oy + y, nome, rgb, comum.PELE)
    # a barba (3 x 4): 3 mechas de comprimentos diferentes
    bx, by, _, _ = _plano("barba")
    for x, comp in ((0, 3), (1, 4), (2, 2)):
        for y in range(comp):
            _px(t, bx + x, by + y, nome + (" (sombra, x0,70)" if y == comp - 1 else ""), esc if y == comp - 1 else rgb, comum.PELE)
    # a língua (2 x 5): bífida na ponta
    lx, ly, _, _ = _plano("lingua")
    lnome, lrgb = ("Carne-viva", P["Carne-viva"]) if acordada else (nome, rgb)
    for y in range(5):
        for x in range(2):
            if y < 4:
                _px(t, lx + x, ly + y, lnome, lrgb, comum.BOCA if acordada else comum.PELE)
    _px(t, lx, ly + 4, lnome, lrgb, comum.BOCA if acordada else comum.PELE)
    # a garra (3 x 3): 3 unhas, o vão entre elas na linha de baixo
    gx, gy, _, _ = _plano("garra")
    for x in range(3):
        for y in range(3):
            if y < 2 or x != 1:
                _px(t, gx + x, gy + y, "%s (garra, x0,60)" % nome, garra, comum.PELE)
    # a careta (7 x 7)
    cx, cy, _, _ = _plano("face_careta")
    for (x, y) in [(0, 0), (1, 1), (2, 1), (4, 1), (5, 1), (6, 0)]:
        _px(t, cx + x, cy + y, nome + " (sombra, x0,70)", esc, comum.PELE)
    for (x, y) in [(3, 1), (3, 2), (3, 3), (2, 3), (4, 3)]:
        _px(t, cx + x, cy + y, nome, rgb, comum.PELE)
    for (x, y) in [(1, 4), (2, 4), (3, 4), (4, 4), (5, 4), (2, 5), (3, 5), (4, 5)]:
        _px(t, cx + x, cy + y, "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    for (x, y) in [(1, 4), (1, 5), (5, 4), (5, 5), (3, 6)]:
        _px(t, cx + x, cy + y, nome + " (dente, x1,30)", cla, comum.DENTE)
    # a boca escancarada (7 x 7)
    bx, by, _, _ = _plano("face_boca")
    for (x, y) in [(1, 1), (5, 1)]:
        _px(t, bx + x, by + y, nome + " (sombra, x0,70)", esc, comum.PELE)
    for y in range(3, 7):
        for x in range(1, 6):
            _px(t, bx + x, by + y, "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    for x in (1, 3, 5):
        _px(t, bx + x, by + 3, nome + " (dente, x1,30)", cla, comum.DENTE)
    for x in (2, 4):
        _px(t, bx + x, by + 6, nome + " (dente, x1,30)", cla, comum.DENTE)
    for (x, y) in [(0, 3), (6, 3), (0, 4), (6, 4), (0, 5), (6, 5)]:
        _px(t, bx + x, by + y, nome, rgb, comum.PELE)
    # os olhos vazios (7 x 7)
    vx, vy, _, _ = _plano("face_vazios")
    for (ox2, oy2, ow2, oh2) in ORBITAS_VAZIAS:
        for x in range(ox2, ox2 + ow2):
            _px(t, vx + x, vy + oy2 - 1, nome + " (aresta, x1,30)", cla, comum.PELE)
            for y in range(oy2, oy2 + oh2):
                _px(t, vx + x, vy + y, "Preto-fuligem", P["Preto-fuligem"], comum.OLHO)
    for (x, y) in [(3, 4), (2, 5), (3, 5), (4, 5)]:
        _px(t, vx + x, vy + y, "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)


def _uma(indice, escala, acordada):
    nome_pedra, rgb = PEDRAS[indice // 2]
    padrao = indice % 2
    rng = np.random.default_rng(comum.semente("gargula/%02d" % (indice + 1)))
    t = comum.Tela(DECLARADO[0], DECLARADO[1], escala, rng)
    _pedra(t, nome_pedra, rgb)
    _rosto(t, nome_pedra, rgb)
    _corpo(t, nome_pedra, rgb)
    forma = np.random.default_rng(comum.semente("gargula/formas/%02d" % (indice + 1)))
    _membrana(t, nome_pedra, rgb, _plano("membrana_1"), forma)
    _membrana(t, nome_pedra, rgb, _plano("membrana_2"), forma)
    _planos(t, nome_pedra, rgb, forma, acordada)
    rach, lascas = _rachaduras(indice)
    for (x, y, w, h) in lascas:
        t.pintar_rect((x, y, w, h), nome_pedra + " (lasca, x1,25)", comum.derivar(rgb, 1.25), comum.PELE)
    abre = np.random.default_rng(comum.semente("gargula/abertas/%02d" % (indice + 1)))
    miolo = MIOLO[nome_pedra]
    t.rachaduras = []
    for r in rach + (_fendas_do_despertar() if acordada else []):
        pts = _alargar(r, abre) if acordada else r["pixels"]
        for (x, y) in pts:
            if acordada:
                _px(t, x, y, miolo, P[miolo], comum.FERIDA_MIOLO)
            else:
                _px(t, x, y, nome_pedra + " (rachadura, x0,45)", comum.derivar(rgb, RACHADURA), comum.CICATRIZ)
        t.rachaduras.append(pts)
    px_rach = sum(len(p) for p in t.rachaduras)
    legenda = {
        "criatura": CRIATURA,
        "variante": indice,
        "acordada": acordada,
        "pedra": {"nome": nome_pedra, "hex": comum.hexa(rgb), "rgb": list(rgb), "luma": round(float(comum.luma(rgb)), 1)},
        "padrao": PADROES[padrao],
        "rachaduras": len(t.rachaduras),
        "rachaduras_px": px_rach,
        "resumo": "%s %s %s; %s%s" % (nome_pedra, comum.hexa(rgb), tuple(rgb), PADROES[padrao],
                                      "; ACORDADA: as rachaduras abertas em %s %s" % (miolo, comum.hexa(P[miolo])) if acordada else ""),
        "principais": [
            "pedra: %s %s %s, luma %.0f" % (nome_pedra, comum.hexa(rgb), tuple(rgb), comum.luma(rgb)),
            PADROES[padrao],
            ("rachaduras ABERTAS: %d (%d px), o miolo %s %s %s, luma %.0f" % (len(rach), px_rach, miolo, comum.hexa(P[miolo]), P[miolo],
                                                                                comum.luma(P[miolo])))
            if acordada else
            ("rachaduras: %d (%d px), a pedra x0,45 %s" % (len(rach), px_rach, comum.hexa(comum.derivar(rgb, RACHADURA)))),
            "olhos: as órbitas de Preto-fuligem #1A1414 (26, 20, 20), luma 21",
            "a língua: " + ("Carne-viva #B04A4F" if acordada else "de pedra"),
        ],
    }
    tx = comum.Textura(CRIATURA, nome_textura(indice, acordada), t, DECLARADO, legenda)
    tx.legenda["cores"] = tx.cores_legenda()
    return tx


def _olhos(escala):
    """Os olhos de brasa: os 4 pixels da frente da cabeça e o fundo das órbitas vazias (Brasa), a borda delas (Brasa-fraca)."""
    rng = np.random.default_rng(comum.semente("gargula/olhos"))
    t = comum.Tela(DECLARADO[0], DECLARADO[1], escala, rng)
    t.rachaduras = []
    fx, fy, _, _ = _faces("cabeca")["frente"]
    for (x, y) in OLHOS_DA_FRENTE:
        _px(t, fx + x, fy + y, "Brasa", P["Brasa"], comum.OLHO)
    vx, vy, _, _ = _plano("face_vazios")
    for (ox2, oy2, ow2, oh2) in ORBITAS_VAZIAS:
        for x in range(ox2, ox2 + ow2):
            for y in range(oy2, oy2 + oh2):
                _px(t, vx + x, vy + y, "Brasa-fraca", P["Brasa-fraca"], comum.OLHO)
    for (x, y) in FUNDO_DAS_VAZIAS:
        _px(t, vx + x, vy + y, "Brasa", P["Brasa"], comum.OLHO)
    legenda = {
        "criatura": CRIATURA,
        "variante": "olhos",
        "resumo": "os olhos de brasa da gárgula acordada (1 de 3, RenderType.eyes)",
        "principais": ["os olhos: Brasa #E2571E (226, 87, 30), luma 112",
                       "as órbitas vazias: o fundo Brasa #E2571E, a borda Brasa-fraca #7A2A12 (122, 42, 18)",
                       "o resto transparente (não soma luz)"],
    }
    tx = comum.Textura(CRIATURA, OLHOS, t, DECLARADO, legenda)
    tx.legenda["cores"] = tx.cores_legenda()
    return tx


def gerar(escala=1):
    """As 8 de pedra (a variante 0 a 7 = a pedra indice // 2, o padrão indice % 2), as 8 acordadas (a mesma ordem) e a dos olhos."""
    return [_uma(i, escala, False) for i in range(8)] + [_uma(i, escala, True) for i in range(8)] + [_olhos(escala)]
