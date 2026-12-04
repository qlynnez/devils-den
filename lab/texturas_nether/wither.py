# -*- coding: utf-8 -*-
"""O WITHER SKELETON: as 8 texturas (4 ossos x 2 padrões) e as 8 dos olhos de brasa (uma por variante: as órbitas mudam), no tamanho
declarado 64 x 64 (a especificação 06, seção 4.4; a frente tex-wither, 03/12/2026; a rodada do crítico de arte, 04/12/2026).

A tabela `UV` é a mesma do `CamadaDoWither.java` (o `lab/test_texturas_wither.py` confere as duas): o nome da parte -> (u, v, w, h, d).
Os planos de 1 face (os dentes) têm d = 0. As partes dos dois lados que dividem a mesma área (o braço partido, a lasca do braço, a lasca
do fêmur e os farrapos dos ombros) aparecem uma vez aqui e duas no Java, com os mesmos números.

O que cada textura tem (tudo gerado do zero, nada da Mojang):
- o osso manchado (3 tons: a base, a escura x0,88 e a clara x1,08) de uma das 4 cores (Osso-carvão, Osso-fuligem, Osso-queimado,
  Cinza-cinza);
- o ROSTO (04/12/2026, a correção 1 do crítico: o rosto do jogo, com as 2 órbitas quadradas e a faixa de boca, dava mais graça que medo):
  as órbitas ASSIMÉTRICAS, uma grande (3 x 2 ou 3 x 3) e uma pequena (2 x 1 ou 2 x 2) em alturas diferentes, o lado e a altura de cada
  uma pela variante; a grande RACHADA até a borda do crânio (a rachadura sobe pela testa e passa para o alto); a borda das órbitas no osso
  clareado x2 (a régua da clareza: o dono é daltônico); a boca de lado a lado, o fundo de Preto-fuligem SEM gengiva; o céu da boca escuro;
- os DENTES num plano 8 x 7 na frente da mandíbula, compridos e tortos de tamanho (1 a 3 texels), com 2 ou 3 PRESAS de 6 a 7 que passam
  da linha do queixo, o vão depois de cada dente (75%) e a falha (o alfa 0) de 25 a 35%; os de baixo (8 x 3, de 1 a 2) saem do osso da
  mandíbula para cima;
- P1 (as rachaduras finas e a CARNE SECA em manchas grandes: no lado do crânio, nas costas, no peito) e P2 (o crânio PARTIDO: o pedaço que
  falta no canto de cima da testa, visível de frente, que passa para o alto e o lado; quase nenhuma carne): a diferença entre os padrões
  vem da forma, não do tom (a correção 8);
- as costelas recortadas pelo alfa na frente, o vão ESCURO atrás e nos lados (vê-se o fundo da caixa, não o céu: o volume), as pontas
  das costelas partidas de Branco-osso; a espinha e a bacia; o Branco-osso SÓ na borda das rachaduras e nas pontas partidas (a correção 4:
  os pontos brancos soltos liam como ruído): as rachaduras dos membros correm AO LONGO do osso, e todo pixel claro encosta num escuro;
- os TRAPOS de Couro-podre na cintura e nas coxas em metade das texturas (a 2, a 3, a 6 e a 7 pela ordem do jogo: a variante i com
  i % 4 em 1 ou 2);
- o capuz (o chapéu, ligado em 35% pelo UUID): os remendos de Pano-cinza-sujo sobre o Couro-podre, as dobras escuras, os furos GRANDES (o
  osso aparece), a barra de baixo DESFIADA pelo alfa em pente, a SOMBRA dentro da abertura do rosto (a correção 5); a ponta do capuz;
- os farrapos dos ombros (o pano em volta do braço de cima), desfiados embaixo e furados;
- as pontas partidas (as costelas para fora, as lascas, o braço partido) de Branco-osso, com a medula de Preto-fuligem.
As dos olhos (`wither_NN_olhos.png`): as órbitas DA MESMA variante (o miolo de Brasa e a borda de cima de Brasa-fraca), a rachadura da
órbita grande, o nariz e o fundo da boca (Brasa-fraca); o resto transparente (o preto não soma nada no `RenderType.eyes`).
"""
import numpy as np

from . import comum
from .comum import PALETA_COMUM as P

CRIATURA = "wither"
DECLARADO = (64, 64)

UV = {
    "head": (0, 0, 8, 8, 8),
    "hat": (32, 0, 8, 8, 8),
    "dd_dentes_sup": (24, 40, 8, 7, 0),
    "dd_dentes_inf": (24, 47, 8, 3, 0),
    "dd_mandibula": (0, 32, 8, 2, 4),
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
    "dd_capuz_ponta": (40, 40, 3, 3, 5),
    "dd_farrapo": (0, 48, 5, 6, 5),               # o _e e o _d
}
COMPARTILHADAS = {"dd_braco_partido_sup": 2, "dd_braco_partido_inf": 2, "dd_lasca": 2, "dd_lasca_do_femur": 2, "dd_farrapo": 2}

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
PADROES = ["P1 as rachaduras finas e a carne seca em manchas grandes", "P2 o crânio partido, quase sem carne"]
OLHOS_SUFIXO = "_olhos"
# o nariz e a boca na face da frente do crânio (a coluna e a linha dentro da face 8 x 8): a boca de LADO A LADO (as linhas 5 a 7)
NARIZ = [(3, 4, 2, 1)]
BOCA = (0, 5, 8, 3)
# as linhas do plano dos dentes de cima que passam da linha do queixo (o plano vai de y -3 a +4; o queixo fecha em y 2,1)
LINHA_DO_QUEIXO = 5
# o rótulo das juntas, das vértebras, das sombras e do vão (o osso escurecido): fora do "osso" dos testes de contraste (o anel em volta da
# ferida e da rachadura mede o osso manchado, não a junta escura)
JUNTA = 16
OSSO_PARTES = ["head", "dd_mandibula", "body", "dd_costela_quebrada_1", "dd_costela_quebrada_2", "dd_braco_inteiro_d",
               "dd_braco_inteiro_e", "dd_braco_partido_sup", "dd_braco_partido_inf", "dd_lasca", "right_leg", "left_leg",
               "dd_lasca_do_femur"]


def nome_textura(indice):
    return "%s_%02d" % (CRIATURA, indice + 1)


def nome_olhos(indice):
    return nome_textura(indice) + OLHOS_SUFIXO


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


def rosto(indice):
    """O rosto da variante (o mesmo na textura e na dos olhos): as 2 órbitas (x, y, w, h) na face da frente, a grande primeiro; o lado da
    grande (0 = à esquerda da textura, o lado direito do bicho); e os pixels da rachadura da órbita grande até a borda: os da face da
    frente e os do alto (a face de cima, a frente na última linha), cada um (x, y) dentro da face."""
    rng = np.random.default_rng(comum.semente("wither/rosto/%02d" % (indice + 1)))
    lado = int(rng.integers(0, 2))
    gh = int(rng.integers(2, 4))
    gy = int(rng.integers(1, 3)) if gh == 3 else int(rng.integers(1, 3))
    ph = int(rng.integers(1, 3))
    # a pequena noutra altura: mais baixa que a grande (o olhar caído) ou mais alta
    opcoes = [y for y in (1, 2, 3) if y != gy and y + ph <= 4]
    py = opcoes[int(rng.integers(0, len(opcoes)))]
    gx = 0 if lado == 0 else 5
    px = (5 + int(rng.integers(0, 2))) if lado == 0 else (1 - int(rng.integers(0, 2)))
    grande = (gx, gy, 3, gh)
    pequena = (px, py, 2, ph)
    # a rachadura: do canto de cima da órbita grande, do lado de DENTRO, sobe pela testa torta até a linha 0 e passa para o alto
    cx = gx + 2 if lado == 0 else gx
    frente = []
    x = cx
    for y in range(gy - 1, -1, -1):
        frente.append((x, y))
        if rng.random() < 0.5:
            nx = x + (1 if lado == 0 else -1)
            if 0 <= nx <= 7:
                x = nx
                frente.append((x, y))
    alto = []
    for k in range(int(rng.integers(2, 5))):
        alto.append((x, 7 - k))
        if rng.random() < 0.4:
            nx = x + (1 if rng.random() < 0.5 else -1)
            if 0 <= nx <= 7:
                x = nx
                alto.append((x, 7 - k))
    return {"orbitas": [grande, pequena], "lado": lado, "rachadura_frente": frente, "rachadura_alto": alto}


def _faces(nome):
    return comum.faces(*UV[nome])


def _norte(nome):
    u, v, w, h, _ = UV[nome]
    return (u, v, w, h)


def _rel(face, x, y, w, h):
    fx, fy, _, _ = face
    return (fx + x, fy + y, w, h)


def _vizinhos4(m):
    """Os pixels que encostam (pelos 4 lados) num pixel da máscara."""
    d = np.zeros_like(m)
    d[1:, :] |= m[:-1, :]
    d[:-1, :] |= m[1:, :]
    d[:, 1:] |= m[:, :-1]
    d[:, :-1] |= m[:, 1:]
    return d


def _fratura(t, face, osso_nome, osso_rgb, comp=None, ang=None):
    """Uma rachadura: a linha de 1 pixel (da escala) de Preto-fuligem, quebrada ao meio, com a borda de Branco-osso de um lado (a lasca
    clara: a rachadura se lê pela clareza nos 2 sentidos, em qualquer osso). Só sobre o osso. `ang` fixa a direção (pi/2 = ao longo do
    osso, nos membros). A borda clara só fica onde ENCOSTA num pixel escuro (nada de ponto branco solto). Guarda as máscaras."""
    rng = t.rng
    s = t.s
    fx, fy, fw, fh = face
    if fw < 2 and fh < 2:
        return
    n = int(comp if comp is not None else rng.integers(3, 8)) * s
    x = float(rng.uniform(fx, fx + fw)) * s
    y = float(rng.uniform(fy, fy + fh)) * s
    if ang is None:
        ang = float(rng.uniform(0, np.pi))
    escuro = np.zeros(t.rot.shape, dtype=bool)
    H, W = escuro.shape
    pts = []
    for i in range(n):
        if i == n // 2:
            ang += float(rng.uniform(-0.6, 0.6))
        x += np.cos(ang)
        y += np.sin(ang)
        xi, yi = int(x), int(y)
        if 0 <= xi < W and 0 <= yi < H:
            escuro[yi, xi] = True
            pts.append((yi, xi))
    na_face = t.mascara_rect(face) & (t.rot == comum.OSSO)
    escuro &= na_face
    if escuro.sum() < 2:
        return
    claro = np.zeros_like(escuro)
    vert = abs(np.sin(ang)) > 0.7
    for yi, xi in pts:
        yy, xx = (yi, xi - 1) if vert else (yi - 1, xi)
        if 0 <= yy < H and 0 <= xx < W:
            claro[yy, xx] = True
    claro &= na_face & ~escuro & _vizinhos4(escuro)
    t.pintar_mascara(escuro, "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    t.pintar_mascara(claro, "Branco-osso", P["Branco-osso"], comum.CICATRIZ)
    t.fraturas.append({"face": face, "escuro": escuro, "claro": claro})


def _rachadura_fixa(t, pixels, face, lado):
    """A rachadura de pixels dados (a da órbita grande): o Preto-fuligem e, do lado de fora, a borda de Branco-osso que encosta."""
    escuro = np.zeros(t.rot.shape, dtype=bool)
    for (x, y) in pixels:
        escuro |= t.mascara_rect(_rel(face, x, y, 1, 1))
    escuro &= t.mascara_rect(face)
    claro = np.zeros_like(escuro)
    for (x, y) in pixels:
        bx = x - 1 if lado == 0 else x + 1
        if 0 <= bx < face[2]:
            claro |= t.mascara_rect(_rel(face, bx, y, 1, 1))
    claro &= t.mascara_rect(face) & ~escuro & (t.rot == comum.OSSO) & _vizinhos4(escuro)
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


def _desfiar(t, rect, linhas_max=3, pente=False):
    """A barra de baixo desfiada: cada coluna perde de 0 a `linhas_max` texels de baixo (o alfa 0). No `pente`, as colunas alternam a
    franja comprida (fica) e o vão fundo (some): a barra se lê rasgada de longe."""
    x, y, w, h = t.px(rect)
    s = t.s
    for i, c in enumerate(range(x, x + w)):
        if pente:
            fundo = (i // s) % 2 == 1
            k = int(t.rng.integers(max(1, linhas_max - 1) * s, min(h, linhas_max * s) + 1)) if fundo else int(t.rng.integers(0, s + 1))
        else:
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


def _pano(t, rect, nome=None):
    """O pano: o Couro-podre ou o Pano-cinza-sujo (manchado: a base, a escura x0,88 e a clara x1,08)."""
    if nome is None:
        nome = "Couro-podre" if t.rng.random() < 0.6 else "Pano-cinza-sujo"
    t.pele(rect, nome, PANOS[nome], comum.ROUPA)


def _retalhos(t, face, base):
    """O pano de remendos: a base, 1 ou 2 remendos do outro pano e as dobras escuras em pé (x0,6), a cada 2 ou 3 colunas: o capuz deixa
    de ser um bloco liso (a correção 5)."""
    rng = t.rng
    fx, fy, fw, fh = face
    _pano(t, face, base)
    outro = "Pano-cinza-sujo" if base == "Couro-podre" else "Couro-podre"
    for _ in range(int(rng.integers(1, 3))):
        w = int(rng.integers(2, max(3, fw // 2 + 1)))
        h = int(rng.integers(2, max(3, fh // 2 + 1)))
        x = int(rng.integers(0, max(1, fw - w + 1)))
        y = int(rng.integers(0, max(1, fh - h + 1)))
        _pano(t, (fx + x, fy + y, w, h), outro)
    col = int(rng.integers(0, 2))
    while col < fw:
        dobra = t.mascara_rect((fx + col, fy, 1, fh)) & (t.rot == comum.ROUPA)
        nome = base if t.rng.random() < 0.5 else outro
        t.pintar_mascara(dobra, nome + " (a dobra, x0,6)", comum.derivar(PANOS[nome], 0.6), comum.ROUPA)
        col += int(rng.integers(2, 4))


def _cranio(t, indice, osso_nome, osso_rgb, padrao):
    rng = t.rng
    hd = _faces("head")
    fr = hd["frente"]
    r = rosto(indice)
    t.rosto = r
    # a boca de lado a lado: o fundo de Preto-fuligem (sem a faixa de gengiva: era o "sorriso de batom"), as maçãs do rosto de osso na
    # linha de cima
    bx, by, bw, bh = BOCA
    t.pintar_rect(_rel(fr, bx + 1, by, bw - 2, 1), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    t.pintar_rect(_rel(fr, bx, by + 1, bw, bh - 1), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    # o céu da boca: as 3 linhas da frente da face de baixo (a frente é a última linha), todo escuro
    ba = hd["baixo"]
    t.pintar_rect(_rel(ba, 0, ba[3] - 3, ba[2], 3), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    # as órbitas: o fundo de Preto-fuligem, a borda do osso clareado x2 (a régua da clareza), só dentro da face
    borda = comum.derivar(osso_rgb, 2.0)
    na_frente = t.mascara_rect(fr)
    for (ox, oy, ow, oh) in r["orbitas"]:
        anel = t.mascara_rect(_rel(fr, ox - 1, oy - 1, ow + 2, oh + 2)) & ~t.mascara_rect(_rel(fr, ox, oy, ow, oh)) & na_frente
        anel &= t.rot == comum.OSSO
        anel &= rng.random(anel.shape) < 0.85
        t.pintar_mascara(anel, osso_nome + " (a borda da órbita, x2)", borda, comum.OSSO)
    for (ox, oy, ow, oh) in r["orbitas"]:
        t.pintar_rect(_rel(fr, ox, oy, ow, oh), "Preto-fuligem", P["Preto-fuligem"], comum.OLHO)
    for (nx, ny, nw, nh) in NARIZ:
        t.pintar_rect(_rel(fr, nx, ny, nw, nh), "Preto-fuligem", P["Preto-fuligem"], comum.OLHO)
    # a órbita grande RACHADA até a borda: pela testa e pelo alto
    _rachadura_fixa(t, r["rachadura_frente"], fr, r["lado"])
    _rachadura_fixa(t, r["rachadura_alto"], hd["cima"], r["lado"])
    # as rachaduras: 2 a 3 no padrão 1, 4 a 6 no padrão 2 (o alto, os lados, a nuca)
    n = int(rng.integers(2, 4)) if padrao == 0 else int(rng.integers(4, 7))
    lugares = [hd["cima"], hd["cima"], hd["direita"], hd["esquerda"], hd["tras"], hd["tras"]]
    for _ in range(n):
        _fratura(t, lugares[int(rng.integers(0, len(lugares)))], osso_nome, osso_rgb, comp=int(rng.integers(4, 8)))
    # o PEDAÇO QUE FALTA (o padrão 2): no canto de cima da testa, do lado da órbita pequena, VISÍVEL DE FRENTE; o disco passa pela costura
    # da textura para o alto e para o lado (na UV, a face de cima fica em cima da da frente, e o lado encosta nela)
    if padrao == 1:
        lado_peq = 1 - r["lado"]
        cx = fr[0] + (0.7 if lado_peq == 0 else 7.3)
        cy = fr[1] + 0.6
        raio = float(rng.uniform(2.5, 2.9))
        lado_face = hd["direita"] if lado_peq == 0 else hd["esquerda"]
        pode = t.mascara_rect(fr) | t.mascara_rect(hd["cima"]) | t.mascara_rect(lado_face)
        fora = t.disco(cx, cy, raio + 0.9, deform=0.45) & pode
        dentro = t.disco(cx, cy, raio, deform=0.45) & pode
        # a órbita e a boca não somem (o buraco é do osso)
        dentro &= ~np.isin(t.rot, (comum.OLHO,))
        borda = fora & ~dentro & ~np.isin(t.rot, (comum.OLHO,))
        t.pintar_mascara(borda, "Branco-osso", P["Branco-osso"], comum.CICATRIZ)
        t.pintar_mascara(dentro, "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
        t.buraco = {"face": fr, "dentro": dentro, "borda": borda, "de_frente": int((dentro & t.mascara_rect(fr)).sum())}
    # a carne seca: no P1, a mancha GRANDE num lado do crânio; no P2, 1 pequena na nuca
    if padrao == 0:
        _carne(t, [hd["direita"], hd["esquerda"]][int(rng.integers(0, 2))], osso_rgb, tamanho=float(rng.uniform(5.5, 6.5)),
               sobre=(comum.OSSO,), escorrer=True)
    else:
        _carne(t, hd["tras"], osso_rgb, tamanho=3.0, sobre=(comum.OSSO,), escorrer=False)


def _fileira(t, rect, para_baixo, falha, compr, presas=0):
    """Os dentes compridos e tortos de tamanho (1 texel de largura, 1 coluna cada), recortados pelo alfa, sem gengiva: o fundo entre eles
    é transparente e deixa ver a boca escura atrás. `compr` = (mín, máx) do comprimento; as `presas` (de 6 até a altura) não encostam
    uma na outra. A ponta de alguns é podre (Dente-podre)."""
    rng = t.rng
    s = t.s
    x, y, w, h = rect
    dentes = np.zeros(t.rot.shape, dtype=bool)
    podres = np.zeros_like(dentes)
    cols = list(range(w))
    escolhidas = []
    if presas:
        livres = cols[:]
        while len(escolhidas) < presas and livres:
            c = livres[int(rng.integers(0, len(livres)))]
            escolhidas.append(c)
            livres = [k for k in livres if abs(k - c) > 1]
    comprimentos = {}
    for c in cols:
        if c in escolhidas:
            comprimentos[c] = int(rng.integers(h - 1, h + 1))
        elif (c - 1) in comprimentos and rng.random() < 0.75:
            continue  # o vão depois do dente (a boca escura aparece entre eles)
        elif rng.random() >= falha:
            comprimentos[c] = int(rng.integers(compr[0], compr[1] + 1))
    # pelo menos 2 dentes comuns (as presas não ficam sozinhas na boca)
    livres = [c for c in cols if c not in comprimentos and all(abs(c - p) > 1 for p in escolhidas)]
    while sum(1 for c in comprimentos if c not in escolhidas) < 2 and livres:
        c = livres.pop(int(rng.integers(0, len(livres))))
        comprimentos[c] = int(rng.integers(compr[0], compr[1] + 1))
    for c, comp in comprimentos.items():
        m = np.zeros_like(dentes)
        if para_baixo:
            m |= t.mascara_rect((x + c, y, 1, comp))
        else:
            m |= t.mascara_rect((x + c, y + h - comp, 1, comp))
        # a ponta afina na escala 2 (meia largura na última linha)
        if s > 1 and comp >= 2:
            px, py, pw, ph = t.px((x + c, (y + comp - 1) if para_baixo else (y + h - comp), 1, 1))
            m[py:py + ph, px + pw // 2:px + pw] = False
        ponta = np.zeros_like(m)
        if comp >= 3 and rng.random() < 0.35:
            ponta |= t.mascara_rect((x + c, (y + comp - 1) if para_baixo else (y + h - comp), 1, 1)) & m
        dentes |= m & ~ponta
        podres |= ponta
        if rng.random() < 0.12 and c not in escolhidas:
            podres |= m
            dentes &= ~m
    t.pintar_mascara(dentes, "Dente-amarelado", P["Dente-amarelado"], comum.DENTE)
    t.pintar_mascara(podres, "Dente-podre", P["Dente-podre"], comum.DENTE_PODRE)
    t.dentes.append({"rect": rect, "dentes": dentes, "podres": podres, "gengiva": np.zeros_like(dentes), "presas": sorted(escolhidas),
                     "comprimentos": comprimentos, "para_baixo": para_baixo})


def _mandibula_e_dentes(t, osso_nome, osso_rgb):
    rng = t.rng
    mj = _faces("dd_mandibula")
    # o chão da boca (a face de cima da mandíbula): a LÍNGUA SECA de Vermelho-ferida com as manchas de Carne-viva, na borda de
    # Preto-fuligem. Fechada, fica escondida debaixo do crânio; aberta (0,75 rad), a face vira para a frente e o vermelho aparece entre as
    # presas: é o que separa o agressivo do calmo de frente (a 2ª rodada de 04/12/2026: com o chão escuro, a boca aberta sumia no peito)
    t.pintar_rect(mj["cima"], "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    cx, cy, cw, ch = mj["cima"]
    lingua = t.mascara_rect((cx + 1, cy, cw - 2, ch - 1))
    t.pintar_mascara(lingua, "Vermelho-ferida", P["Vermelho-ferida"], comum.FERIDA_BORDA)
    # (o sorteio das manchas tem a semente dele: não mexe no resto da textura)
    manchas = np.random.default_rng(comum.semente("wither/lingua")).random(lingua.shape) < 0.35
    t.pintar_mascara(lingua & manchas, "Carne-viva", P["Carne-viva"], comum.FERIDA_BORDA)
    # o queixo rachado
    _fratura(t, mj["frente"], osso_nome, osso_rgb, comp=4, ang=0.0)
    if rng.random() < 0.5:
        _fratura(t, mj["baixo"], osso_nome, osso_rgb, comp=4)
    # os de cima apontam para baixo (2 ou 3 presas que passam do queixo); os de baixo para cima
    _fileira(t, _norte("dd_dentes_sup"), para_baixo=True, falha=float(rng.uniform(0.25, 0.35)), compr=(1, 3),
             presas=int(rng.integers(2, 4)))
    _fileira(t, _norte("dd_dentes_inf"), para_baixo=False, falha=float(rng.uniform(0.40, 0.50)), compr=(1, 2))


def _corpo(t, osso_nome, osso_rgb, padrao):
    """O corpo: as costelas recortadas pelo alfa na frente e o vão ESCURO atrás e nos lados (o fundo da caixa: o volume), a sombra das
    pontas das costelas (x0,7) e o alto do meio (x1,15), a espinha, a bacia; 1 a 3 costelas partidas."""
    rng = t.rng
    bd = _faces("body")
    esc = comum.derivar(osso_rgb, 0.7)
    vao = comum.derivar(osso_rgb, 0.4)
    alto = comum.derivar(osso_rgb, 1.15)
    # as linhas: 0 a clavícula; 1, 3, 5 e 7 as costelas; 2, 4, 6 e 8 o vão (só a espinha); 9 a 11 a bacia
    vaos = [2, 4, 6, 8]
    costelas = [0, 1, 3, 5, 7]
    fx, fy, fw, fh = bd["frente"]
    for v in vaos:
        t.apagar(t.mascara_rect((fx, fy + v, 3, 1)))
        t.apagar(t.mascara_rect((fx + 5, fy + v, 3, 1)))
        t.pintar_rect((fx + 3, fy + v, 2, 1), osso_nome + " (a vértebra, x0,7)", esc, JUNTA)
    for c in costelas:
        # a costela curva: as pontas de fora na sombra, o meio de cada lado mais claro
        for col in (0, 7):
            t.pintar_rect((fx + col, fy + c, 1, 1), osso_nome + " (a vértebra, x0,7)", esc, JUNTA)
        for col in (2, 5):
            t.pintar_rect((fx + col, fy + c, 1, 1), osso_nome + " (o alto da costela, x1,15)", alto, JUNTA)
    t.pintar_rect((fx + 2, fy + 10, 1, 1), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    t.pintar_rect((fx + 5, fy + 10, 1, 1), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    # atrás: o vão não some, fica no fundo escuro (x0,4): de frente, pelo vão, vê-se o escuro de dentro da caixa, não o céu
    bx, by, bw, bh = bd["tras"]
    for v in vaos:
        t.pintar_rect((bx, by + v, 3, 1), osso_nome + " (o vão, x0,4)", vao, JUNTA)
        t.pintar_rect((bx + 5, by + v, 3, 1), osso_nome + " (o vão, x0,4)", vao, JUNTA)
        t.pintar_rect((bx + 3, by + v, 2, 1), osso_nome + " (a vértebra, x0,7)", esc, JUNTA)
    t.pintar_rect((bx + 2, by + 10, 1, 1), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    t.pintar_rect((bx + 5, by + 10, 1, 1), "Preto-fuligem", P["Preto-fuligem"], comum.BOCA)
    for k in ("direita", "esquerda"):
        sx, sy, sw, sh = bd[k]
        for v in vaos:
            t.pintar_rect((sx, sy + v, sw, 1), osso_nome + " (o vão, x0,4)", vao, JUNTA)
    # as costelas partidas na frente: o pedaço some (1 a 2 texels) e as pontas ficam de Branco-osso
    n = int(rng.integers(1, 3)) if padrao == 0 else int(rng.integers(2, 4))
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
    # as rachaduras na bacia (de frente e de trás), compridas
    for _ in range(1 + padrao):
        _fratura(t, (fx, fy + 9, fw, 3), osso_nome, osso_rgb, comp=5, ang=float(rng.uniform(-0.3, 0.3)))
    _fratura(t, (bx, by + 9, bw, 3), osso_nome, osso_rgb, comp=5, ang=float(rng.uniform(-0.3, 0.3)))
    # a carne seca: no P1, a mancha GRANDE nas costas e a do peito; no P2, nada no corpo
    if padrao == 0:
        _carne(t, (bx, by, bw, 8), osso_rgb, tamanho=float(rng.uniform(6.0, 7.0)), sobre=(comum.OSSO,), escorrer=True)
        _carne(t, (fx, fy, fw, 4), osso_rgb, tamanho=4.0, sobre=(comum.OSSO, JUNTA), escorrer=True)


def _membros(t, osso_nome, osso_rgb, padrao):
    rng = t.rng
    esc = comum.derivar(osso_rgb, 0.7)
    for nome in ("dd_braco_inteiro_d", "dd_braco_inteiro_e", "right_leg", "left_leg"):
        f = _faces(nome)
        # a junta (o cotovelo, o joelho) escura no meio
        for k in ("frente", "tras", "direita", "esquerda"):
            x, y, w, h = f[k]
            t.pintar_rect((x, y + 5, w, 1), osso_nome + " (a vértebra, x0,7)", esc, JUNTA)
        # as rachaduras correm AO LONGO do osso (o membro tem 2 de largura: a rachadura atravessada virava um ponto)
        for _ in range(1 + padrao):
            k = ("frente", "tras", "direita", "esquerda")[int(rng.integers(0, 4))]
            _fratura(t, f[k], osso_nome, osso_rgb, comp=int(rng.integers(4, 7)), ang=float(np.pi / 2 + rng.uniform(-0.2, 0.2)))
        # a mão (o braço) e o pé (a perna): a ponta de baixo mais escura
        t.pintar_rect(f["baixo"], osso_nome + " (a vértebra, x0,7)", esc, JUNTA)
    # a carne seca num flanco: no P1, grande e escorrendo; no P2, nada
    bd = _faces("body")
    if padrao == 0:
        _carne(t, bd["direita" if rng.random() < 0.5 else "esquerda"], osso_rgb, tamanho=4.0, sobre=(comum.OSSO,), escorrer=True)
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
    _fratura(t, sup["frente"], osso_nome, osso_rgb, comp=4, ang=float(np.pi / 2))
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
    """O capuz de trapos (o chapéu do jogo, +0,5): os remendos e as dobras; a frente aberta, só a aba e as tiras dos lados, na SOMBRA
    (x0,35: o escuro dentro da abertura do rosto); as colunas da frente dos lados também na sombra (de frente, vê-se o lado de dentro
    delas); o fundo aberto; os furos GRANDES (o osso aparece) e a barra desfiada em pente."""
    rng = t.rng
    ht = _faces("hat")
    base = "Couro-podre" if rng.random() < 0.65 else "Pano-cinza-sujo"
    for k in ("cima", "direita", "esquerda", "tras", "frente"):
        _retalhos(t, ht[k], base)
    sombra = comum.derivar(PANOS[base], 0.35)
    fx, fy, fw, fh = ht["frente"]
    # a abertura do rosto: some tudo abaixo da aba, menos uma tira de cada lado que desce até um comprimento sorteado
    t.apagar(t.mascara_rect((fx, fy + 2, fw, fh - 2)))
    for col in (0, fw - 1):
        desce = int(rng.integers(3, 7))
        t.pintar_rect((fx + col, fy + 2, 1, desce), base + " (a sombra, x0,35)", sombra, comum.ROUPA)
    t.pintar_rect((fx, fy + 1, fw, 1), base + " (a sombra, x0,35)", sombra, comum.ROUPA)
    _desfiar(t, (fx + 1, fy + 1, fw - 2, 1), 1)
    # o lado de dentro, visto pela abertura: as 2 colunas da frente de cada lado (a direita encosta na frente pela última coluna; a
    # esquerda, pela primeira)
    dx, dy, dw, dh = ht["direita"]
    t.pintar_mascara(t.mascara_rect((dx + dw - 2, dy, 2, dh)) & (t.rot == comum.ROUPA), base + " (a sombra, x0,35)", sombra, comum.ROUPA)
    ex, ey, ew, eh = ht["esquerda"]
    t.pintar_mascara(t.mascara_rect((ex, ey, 2, eh)) & (t.rot == comum.ROUPA), base + " (a sombra, x0,35)", sombra, comum.ROUPA)
    cx, cy, cw, ch = ht["cima"]
    t.pintar_rect((cx, cy + ch - 1, cw, 1), base + " (a sombra, x0,35)", sombra, comum.ROUPA)
    for k in ("direita", "esquerda", "tras"):
        _desfiar(t, ht[k], 4, pente=True)
    _furos(t, [ht["cima"], ht["direita"], ht["esquerda"], ht["tras"]], int(rng.integers(4, 7)), (1.2, 2.0))
    # o fundo do capuz é aberto
    t.apagar(t.mascara_rect(ht["baixo"]))
    # a ponta: o mesmo pano, a ponta de trás rasgada e furada
    pt = _faces("dd_capuz_ponta")
    for k, f in pt.items():
        _retalhos(t, f, base)
    t.apagar(t.mascara_rect(pt["tras"]) & (rng.random(t.rot.shape) < 0.5))
    _furos(t, [pt["direita"], pt["esquerda"]], 2, (0.6, 0.9))


def _farrapos(t):
    """Os farrapos dos ombros (o pano em volta do braço de cima, 5 x 6 x 5): os remendos, as dobras, a barra de baixo desfiada em pente
    (as franjas penduradas), os furos; o fundo aberto (o braço passa)."""
    rng = t.rng
    fa = _faces("dd_farrapo")
    base = "Couro-podre" if rng.random() < 0.5 else "Pano-cinza-sujo"
    for k in ("cima", "direita", "esquerda", "tras", "frente"):
        _retalhos(t, fa[k], base)
    for k in ("direita", "esquerda", "tras", "frente"):
        _desfiar(t, fa[k], 4, pente=True)
    _furos(t, [fa["direita"], fa["esquerda"], fa["tras"], fa["frente"]], int(rng.integers(2, 4)), (0.7, 1.1))
    t.apagar(t.mascara_rect(fa["baixo"]))


def _uma(indice, escala):
    nome = nome_textura(indice)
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
    # 2. o crânio, a mandíbula e os dentes, o corpo, os membros, os trapos, o capuz e os farrapos
    _cranio(t, indice, osso_nome, osso_rgb, padrao)
    _mandibula_e_dentes(t, osso_nome, osso_rgb)
    _corpo(t, osso_nome, osso_rgb, padrao)
    _membros(t, osso_nome, osso_rgb, padrao)
    tem_trapos = trapos(indice)
    if tem_trapos:
        _trapos(t)
    _capuz(t)
    _farrapos(t)
    r = t.rosto
    sup = t.dentes[0]
    area_carne = int(sum(int(f["miolo"].sum()) for f in t.feridas))
    legenda = {
        "criatura": CRIATURA,
        "variante": indice,
        "osso": {"nome": osso_nome, "hex": comum.hexa(osso_rgb), "rgb": list(osso_rgb), "luma": round(float(comum.luma(osso_rgb)), 1)},
        "padrao": PADROES[padrao],
        "trapos": tem_trapos,
        "fraturas": len(t.fraturas),
        "pedaco_que_falta": t.buraco is not None,
        "pedaco_de_frente_px": 0 if t.buraco is None else t.buraco["de_frente"],
        "carne_seca_px": area_carne,
        "orbitas": [list(o) for o in r["orbitas"]],
        "presas": len(sup["presas"]),
        "resumo": "osso %s %s; %s%s" % (osso_nome, comum.hexa(osso_rgb), PADROES[padrao], "; trapos" if tem_trapos else ""),
        "principais": ["osso: %s %s %s" % (osso_nome, comum.hexa(osso_rgb), tuple(osso_rgb)),
                       PADROES[padrao] + ("; o pedaço que falta (%d px de frente)" % t.buraco["de_frente"] if t.buraco is not None else ""),
                       "órbitas: a grande %s e a pequena %s, a grande rachada até o alto" % (r["orbitas"][0][2:], r["orbitas"][1][2:]),
                       "rachaduras: %d (Preto-fuligem #1A1414 com a borda Branco-osso #D9D0B9)" % len(t.fraturas),
                       "trapos: Couro-podre #3E2A1C" if tem_trapos else "sem trapos",
                       "carne seca: %d manchas, %d px (%s)" % (len(t.feridas), area_carne, ", ".join(sorted({f["nome_miolo"] for f in t.feridas}))),
                       "dentes: Dente-amarelado #CDBB8A, %d presas; podres: Dente-podre #6F5E33; sem gengiva" % len(sup["presas"]),
                       "capuz e farrapos: Couro-podre #3E2A1C / Pano-cinza-sujo #55504A"],
    }
    tx = comum.Textura(CRIATURA, nome, t, DECLARADO, legenda)
    tx.legenda["cores"] = tx.cores_legenda()
    return tx


def _olhos(indice, escala):
    """A textura dos olhos de brasa da variante: as órbitas dela (o miolo de Brasa, a linha de cima de Brasa-fraca), a rachadura da
    grande, o nariz e o fundo da boca (Brasa-fraca)."""
    rng = np.random.default_rng(comum.semente("wither/olhos/%02d" % (indice + 1)))
    t = comum.Tela(DECLARADO[0], DECLARADO[1], escala, rng)
    t.fraturas = []
    t.buraco = None
    hd = _faces("head")
    fr = hd["frente"]
    r = rosto(indice)
    for (ox, oy, ow, oh) in r["orbitas"]:
        t.pintar_rect(_rel(fr, ox, oy, ow, oh), "Brasa", P["Brasa"], comum.OLHO, ruido=False)
        if oh >= 2:
            t.pintar_rect(_rel(fr, ox, oy, ow, 0.5), "Brasa-fraca", P["Brasa-fraca"], comum.OLHO, ruido=False)
    for (x, y) in r["rachadura_frente"]:
        t.pintar_rect(_rel(fr, x, y, 1, 1), "Brasa-fraca", P["Brasa-fraca"], comum.OLHO, ruido=False)
    for (nx, ny, nw, nh) in NARIZ:
        t.pintar_rect(_rel(fr, nx, ny, nw, nh), "Brasa-fraca", P["Brasa-fraca"], comum.OLHO, ruido=False)
    bx, by, bw, bh = BOCA
    t.pintar_rect(_rel(fr, bx + 1, by + 1, bw - 2, bh - 1), "Brasa-fraca", P["Brasa-fraca"], comum.BOCA, ruido=False)
    mj = _faces("dd_mandibula")["cima"]
    cx, cy, cw, ch = mj
    t.pintar_rect((cx + 1, cy + 1, cw - 2, ch - 1), "Brasa-fraca", P["Brasa-fraca"], comum.BOCA, ruido=False)
    legenda = {
        "criatura": CRIATURA,
        "variante": "olhos %d" % indice,
        "resumo": "os olhos de brasa da variante %d (RenderType.eyes)" % indice,
        "principais": ["órbitas: Brasa #E2571E (226, 87, 30), a borda de cima Brasa-fraca #7A2A12 (122, 42, 18)",
                       "a rachadura da órbita grande, o nariz e o fundo da boca: Brasa-fraca #7A2A12",
                       "o resto transparente (não soma luz)"],
    }
    tx = comum.Textura(CRIATURA, nome_olhos(indice), t, DECLARADO, legenda)
    tx.legenda["cores"] = tx.cores_legenda()
    return tx


def gerar(escala=1):
    """As 8 texturas do wither (a variante 0 a 7 = o osso indice // 2, o padrão indice % 2) e, depois, as 8 dos olhos (a mesma ordem)."""
    return [_uma(i, escala) for i in range(8)] + [_olhos(i, escala) for i in range(8)]
