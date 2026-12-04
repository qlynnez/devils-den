# -*- coding: utf-8 -*-
"""O GHAST: as 12 texturas (6 famílias de cor x 2 padrões de buracos) e as 12 do "atirando", no tamanho declarado 128 x 64 com
2 pixels por unidade (o PNG de 256 x 128: o ghast é desenhado 4,5 vezes maior). A especificação 06, seção 4.2.

A tabela `UV` é a mesma do `CamadaDoGhast.java` (o pytest confere as duas): o nome da parte -> (u, v, w, h, d). Os planos de 1 face
(os dentes) têm d = 0. Os 9 tentáculos têm os comprimentos do jogo (8, 13, 9, 11, 11, 10, 12, 9, 12). A ponta rasgada é uma área só,
compartilhada pelos 9 tentáculos (no Java, uma linha dentro do laço); os 3 ossos de cada feixe também dividem a área do feixe.

A variante i: a família i // 2, o padrão i % 2 (o padrão 0: 6 a 9 buracos grandes, de 3,5 a 6 texels; o padrão 1: 10 a 14 buracos
pequenos, de 2 a 4). O "atirando" (ghast_NN_atirando.png) é a MESMA textura com os olhos escancarados e a garganta em carne viva: o
corpo sai idêntico (a mesma semente e a mesma ordem), só os olhos e o fundo da boca mudam (a segunda semente, "ghast/NN/olhos").

A REVISÃO de 04/12/2026 (as correções do crítico de arte): o rosto CALMO deixou de ser o do ghast do jogo (os olhos fechados e as
lágrimas): os olhos ficam ENTREABERTOS e injetados, encarando, sob a sobrancelha franzida, ou a órbita é COSTURADA; a lágrima é só um
detalhe. Os buracos ficaram rasgados e irregulares, com o degradê de profundidade (a borda fina e quebrada, a carne, o fundo), os
filamentos e os dentes para dentro, e nunca dois lado a lado na mesma altura. A cratera do tumor é uma só, irregular, ou várias
pequenas espalhadas. As famílias claras (o Cinza-de-cinza-claro e o Branco-osso-sujo, que de longe lembravam o ghast do jogo) deram
lugar ao Ocre-podre e ao Verde-bile. Os olhos do atirando são órbitas orgânicas, e a vazia tem o fundo em degradê avermelhado.

As regras de contraste (o dono é daltônico; a especificação 3.4): a borda do buraco a >= 40 de luma do corpo e o fundo (Preto-fuligem)
a >= 40 da borda: o gerador escolhe a borda que dá >= 44 (a folga do grão) entre a Carne-viva e os tons dela (x0,7, x1,3, x1,45); o
Branco-osso e o Dente-amarelado (os anéis claros, que pareciam olhinhos de desenho) só entram se nenhum tom da carne servir (hoje, em
nenhuma família). A Vermelho-ferida (luma 51) nunca é borda: ela fica a 30 do fundo (o desvio está na 12.3 do doc 21).
"""
import math

import numpy as np

from . import comum
from .comum import PALETA_COMUM as P

CRIATURA = "ghast"
DECLARADO = (128, 64)
DENSIDADE = 2
COMPRIMENTOS = [8, 13, 9, 11, 11, 10, 12, 9, 12]

UV = {
    "body": (0, 0, 16, 16, 16),
    "dd_mandibula": (72, 32, 14, 4, 9),
    "dd_dentes_sup": (64, 0, 14, 4, 0),
    "dd_dentes_inf": (64, 4, 14, 3, 0),
    "dd_dentes_inf2": (96, 0, 13, 3, 0),
    "dd_tumor_1": (64, 8, 5, 5, 3),
    "dd_tumor_2": (80, 8, 5, 5, 3),
    "dd_tumor_3": (96, 8, 5, 5, 3),
    "dd_osso_1": (64, 16, 2, 2, 5),          # o feixe: 3 ossos com a mesma área (no Java, 3 linhas)
    "dd_osso_2": (80, 16, 2, 2, 5),
    "dd_ponta_rasgada": (72, 48, 2, 3, 2),   # os 9 tentáculos (no Java, uma linha só, dentro do laço)
}
for _k, _j in enumerate(COMPRIMENTOS):
    UV["tentacle%d" % _k] = (8 * _k, 32, 2, _j, 2)
COMPARTILHADAS = {"dd_osso_1": 3, "dd_osso_2": 3}

# as 6 famílias (a especificação 3.2, com o Vermelho-escuro ajustado pela frente para distar >= 15 de luma do Roxo-hematoma; a revisão de
# 04/12/2026 trocou as 2 claras, que de longe e com a neblina do shader voltavam a parecer o ghast branco do jogo)
FAMILIAS = [
    ("Preto-carvão", (30, 26, 26)),
    ("Roxo-hematoma", (79, 40, 64)),
    ("Vermelho-escuro", (155, 42, 38)),
    ("Carne-viva-pálida", (164, 70, 76)),
    ("Ocre-podre", (156, 117, 51)),
    ("Verde-bile", (134, 145, 72)),
]
PADROES = ["poucos buracos grandes", "muitos buracos pequenos"]
OLHOS = ["iris", "injetado", "vazio"]
FUNDO = ("Preto-fuligem", P["Preto-fuligem"])
FOLGA = 44  # a régua é 40; a folga do grão (as médias medidas pelo pytest)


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
    """As bordas de buraco que passam nas duas réguas com a folga: a >= 44 de luma do corpo e do fundo. Só a carne (a Carne-viva e os
    tons dela); o Branco-osso e o Dente-amarelado só entram se nenhum tom da carne servir."""
    cv = P["Carne-viva"]
    carne = [("Carne-viva", cv), ("Carne-viva (clara, x1,3)", comum.derivar(cv, 1.3)), ("Carne-viva (clara, x1,45)", comum.derivar(cv, 1.45)),
             ("Carne-viva (escura, x0,7)", comum.derivar(cv, 0.7))]
    claras = [("Branco-osso", P["Branco-osso"]), ("Dente-amarelado", P["Dente-amarelado"])]
    lc = _lu(corpo_rgb)
    lf = _lu(FUNDO[1])

    def passa(c):
        return abs(_lu(c[1]) - lc) >= FOLGA and abs(_lu(c[1]) - lf) >= FOLGA

    boas = [c for c in carne if passa(c)]
    return boas if boas else [c for c in claras if passa(c)]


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


def _sombra(nome, rgb, o_que):
    """O tom fundo do rosto (a sobrancelha franzida, a pálpebra de cima): a pele escurecida (x0,5); no corpo escuro, que não escurece mais,
    a carne crua (a Carne-viva x0,7), para se ler pela clareza."""
    if _lu(rgb) >= 60:
        return "%s (%s, x0,5)" % (nome, o_que), comum.derivar(rgb, 0.5)
    return "Carne-viva (%s, escura, x0,7)" % o_que, comum.derivar(P["Carne-viva"], 0.7)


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


def _rasgo(t, cx, cy, r, rng, alongar=(1.0, 1.7), deform=0.55, pontas=3):
    """A máscara de uma forma RASGADA (o centro e o raio declarados): alongada num ângulo sorteado, a beira deformada pelo ruído angular e
    de 1 a `pontas` rasgos estreitos saindo dela (a pele arrebentada). Nada de círculo. Devolve a máscara e (u, v, ângulo) por pixel."""
    s = t.s
    H, W = t.rot.shape
    yy, xx = np.mgrid[0:H, 0:W]
    dx = (xx + 0.5) / s - cx
    dy = (yy + 0.5) / s - cy
    ang0 = float(rng.uniform(0, math.pi))
    a = float(rng.uniform(*alongar))
    ca, sa = math.cos(ang0), math.sin(ang0)
    u = (dx * ca + dy * sa) / a
    v = (-dx * sa + dy * ca)
    ang = np.arctan2(v, u)
    fase = rng.random(4) * 2 * math.pi
    k = 1 + deform * (0.45 * np.sin(2 * ang + fase[0]) + 0.3 * np.sin(3 * ang + fase[1]) + 0.25 * np.sin(5 * ang + fase[2])
                      + 0.2 * np.sin(7 * ang + fase[3]))
    for _ in range(int(rng.integers(1, pontas + 1))):
        ap = float(rng.uniform(-math.pi, math.pi))
        d = np.angle(np.exp(1j * (ang - ap)))
        k = k + 0.7 * np.clip(1 - np.abs(d) / 0.22, 0, None)
    return np.hypot(u, v) < r * k, (u, v, ang)


def _buraco(t, face, diam, corpo_rgb, bordas, com_dentes):
    """Um buraco RASGADO (a revisão de 04/12/2026): a forma irregular e alongada, com rasgos; o degradê de profundidade de fora para dentro:
    a borda FINA (1 pixel) e QUEBRADA (os arcos sorteados viram carne), a carne funda (a Gengiva-escura com pintas de Vermelho-sangue-seco)
    e o fundo de Preto-fuligem, deslocado (a perspectiva do poço); 1 ou 2 filamentos de carne atravessando o fundo e, em ~45%, de 2 a 4
    dentes apontando PARA DENTRO. Recusa o lugar ao lado de outro buraco da mesma face, na mesma altura (os pares viravam carinhas)."""
    rng = t.rng
    s = t.s
    fx, fy, fw, fh = face
    r = diam / 2.0
    if fw < diam or fh < diam:
        return None
    cx = float(rng.uniform(fx + r * 0.8, fx + fw - r * 0.8))
    cy = float(rng.uniform(fy + r * 0.8, fy + fh - r * 0.8))
    for b in t.buracos:
        if b["face"] != face:
            continue
        r2 = b["diametro"] / 2.0
        if abs(b["centro"][1] - cy) < (r + r2) * 0.75 and abs(b["centro"][0] - cx) < (r + r2) * 2.6:
            return None
    pode = t.mascara_rect(face) & (t.rot == comum.PELE)
    fora, (_u, _v, ang) = _rasgo(t, cx, cy, r, rng)
    fora &= pode
    # a borda fina: a casca de 1 pixel da forma (o que tem vizinho fora dela)
    viz = np.zeros_like(fora)
    viz[1:, :] |= ~fora[:-1, :]
    viz[:-1, :] |= ~fora[1:, :]
    viz[:, 1:] |= ~fora[:, :-1]
    viz[:, :-1] |= ~fora[:, 1:]
    casca = fora & viz
    miolo = fora & ~casca
    # o fundo: a forma encolhida (0,5 do raio), deslocada para um lado
    ox, oy = float(rng.uniform(-0.2, 0.2)) * r, float(rng.uniform(-0.2, 0.2)) * r
    fundo_m, _ = _rasgo(t, cx + ox, cy + oy, max(0.55, r * 0.5), rng, alongar=(1.0, 1.4), deform=0.4, pontas=1)
    fundo_m &= miolo
    if fundo_m.sum() == 0 or casca.sum() == 0:
        return None
    # a borda quebrada: o ruído angular escolhe os arcos que viram carne
    fase = float(rng.uniform(0, 2 * math.pi))
    quebra = (np.sin(3 * ang + fase) + 0.6 * np.sin(7 * ang + 2 * fase)) > float(rng.uniform(0.9, 1.3))
    borda = casca & ~quebra
    carne = (miolo & ~fundo_m) | (casca & quebra)
    nome_b, rgb_b = bordas[int(rng.integers(0, len(bordas)))]
    t.pintar_mascara(carne, "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    pintas = carne & (rng.random(carne.shape) < 0.3)
    t.pintar_mascara(pintas, "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.GENGIVA)
    t.pintar_mascara(borda, nome_b, rgb_b, comum.FERIDA_BORDA)
    t.pintar_mascara(fundo_m, FUNDO[0], FUNDO[1], comum.BOCA)
    # os filamentos: 1 ou 2 fios de carne atravessando o fundo
    fil = np.zeros_like(fora)
    H, W = fora.shape
    for _ in range(int(rng.integers(1, 3))):
        a = float(rng.uniform(0, math.pi))
        x0 = (cx + ox) * s - math.cos(a) * r * s
        y0 = (cy + oy) * s - math.sin(a) * r * s
        for k in range(int(2 * r * s) + 1):
            xi = int(x0 + math.cos(a) * k + 0.5 * math.sin(k * 0.9))
            yi = int(y0 + math.sin(a) * k)
            if 0 <= xi < W and 0 <= yi < H:
                fil[yi, xi] = True
    fil &= fundo_m
    t.pintar_mascara(fil, "Carne-viva (o filamento, escura, x0,7)", comum.derivar(P["Carne-viva"], 0.7), comum.FERIDA_MIOLO)
    dentes = np.zeros_like(fora)
    if com_dentes:
        # de 2 a 4 dentes da carne para o centro (1 pixel de largura, de 1 a 1,5 texel)
        ys, xs = np.nonzero(miolo & ~fundo_m)
        if len(ys):
            for _ in range(int(rng.integers(2, 5))):
                j = int(rng.integers(0, len(ys)))
                y1, x1 = float(ys[j]), float(xs[j])
                vx, vy = (cx + ox) * s - x1, (cy + oy) * s - y1
                n = math.hypot(vx, vy) or 1.0
                for k in range(int(rng.integers(2, 4))):
                    xi, yi = int(x1 + vx / n * k), int(y1 + vy / n * k)
                    if 0 <= xi < W and 0 <= yi < H:
                        dentes[yi, xi] = True
        dentes &= miolo
        t.pintar_mascara(dentes, "Dente-amarelado", P["Dente-amarelado"], comum.DENTE)
    info = {"face": face, "fundo": fundo_m & ~dentes & ~fil, "borda": borda, "nome_borda": nome_b, "centro": (cx, cy), "diametro": diam}
    t.buracos.append(info)
    return info


def _linha(t, x0, y0, x1, y1):
    """A máscara de uma linha de 1 pixel entre dois pontos declarados."""
    s = t.s
    m = np.zeros(t.rot.shape, dtype=bool)
    H, W = m.shape
    n = int(max(abs(x1 - x0), abs(y1 - y0)) * s) + 1
    for k in range(n + 1):
        f = k / max(1, n)
        xi = int((x0 + (x1 - x0) * f) * s)
        yi = int((y0 + (y1 - y0) * f) * s)
        if 0 <= xi < W and 0 <= yi < H:
            m[yi, xi] = True
    return m


def _olhos(t, rng2, olhos, corpo_nome, corpo_rgb, atirando):
    """Os olhos no rosto (a face da frente do corpo, 16 x 16 em (16, 16)).

    O CALMO (a revisão de 04/12/2026: o ghast passa quase o tempo todo assim, então é a cara que o jogador vê): a sobrancelha FRANZIDA
    (a linha funda que desce para o meio do rosto) e, por olho, sorteado: 'iris', o olho ENTREABERTO encarando (a fenda de 5 x 2 texels
    sob a pálpebra funda, o branco sujo cheio de veias, a pupila de 1 texel NO MEIO com a íris de sangue seco, a beira de baixo em carne
    viva); 'injetado', o mesmo com o branco todo de Vermelho-ferida e a pupila clara; 'vazio', a órbita COSTURADA (a fenda preta fechada com
    3 pontos em X da linha preta sobre a carne repuxada). Os dois olhos em alturas um pouco diferentes. A lágrima é só um
    detalhe (1 em 3 olhos, curta).

    O ATIRANDO: as órbitas ORGÂNICAS (a forma irregular, sem quadrado): a borda de Carne-viva, o olho esbugalhado (o branco sujo, a íris
    de Vermelho-ferida, a pupila de 1 texel, as veias) ou, no 'vazio', a órbita sem olho com o fundo em DEGRADÊ AVERMELHADO (a
    Vermelho-ferida, o Vermelho-sangue-seco e só o miolo de Preto-fuligem), com as veias de carne dentro; as lágrimas de sangue."""
    fx, fy, _fw, _fh = _faces("body")["frente"]
    s = t.s
    lag_nome, lag_rgb = _cor_da_lagrima(corpo_rgb)
    som_nome, som_rgb = _sombra(corpo_nome, corpo_rgb, "a sombra do olho")
    cv = P["Carne-viva"]
    dy_olho = [0.0, float(rng2.choice([-0.5, 0.5]))]
    for lado, tipo in enumerate(olhos):
        cx = fx + (4.0 if lado == 0 else 12.0)
        cy = fy + 6.0 + dy_olho[lado]
        meio = 1 if lado == 0 else -1  # o lado do meio do rosto
        if not atirando:
            # a sobrancelha franzida: de fora (alta) para dentro (baixa), 1 texel de grossura
            xo, xi = cx - 3.0 * meio, cx + 2.6 * meio
            sob = _linha(t, xo, cy - 3.2, xi, cy - 1.6) | _linha(t, xo, cy - 2.7, xi, cy - 1.1)
            t.pintar_mascara(sob & np.isin(t.rot, (comum.PELE, comum.CICATRIZ)), som_nome, som_rgb, comum.PELE)
            ex, ey = cx - 2.5, cy - 1.0
            if tipo == "vazio":
                # a órbita costurada: a carne repuxada (a Carne-viva x0,7), a fenda fechada de Preto-fuligem e 3 pontos em X da linha
                # preta (a 1ª versão, com os pontos claros retos, lia-se como uma boquinha de dentes)
                inch = t.disco(cx, cy, 2.5, deform=0.35) & np.isin(t.rot, (comum.PELE, comum.CICATRIZ))
                t.pintar_mascara(inch, "Carne-viva (a órbita costurada, escura, x0,7)", comum.derivar(cv, 0.7), comum.OLHO)
                fenda = _linha(t, ex, cy + 0.2 * meio, ex + 5, cy - 0.2 * meio)
                t.pintar_mascara(fenda, FUNDO[0], FUNDO[1], comum.BOCA)
                for k in range(3):
                    x0 = ex + 0.6 + k * 1.6
                    ponto = _linha(t, x0, cy - 1.2, x0 + 1.0, cy + 1.2) | _linha(t, x0 + 1.0, cy - 1.2, x0, cy + 1.2)
                    t.pintar_mascara(ponto, FUNDO[0], FUNDO[1], comum.OLHO)
                base = cy + 1.5
            else:
                # a pálpebra de cima funda e a fenda entreaberta (5 x 2) encarando
                t.pintar_rect((ex - 0.5, ey - 1.0, 6, 1), som_nome, som_rgb, comum.OLHO)
                fenda = t.disco(cx, cy, 2.6, deform=0.1) & t.mascara_rect((ex, ey, 5, 2))
                if tipo == "injetado":
                    t.pintar_mascara(fenda, "Vermelho-ferida", P["Vermelho-ferida"], comum.OLHO)
                    v = fenda & (rng2.random(t.rot.shape) < 0.3)
                    t.pintar_mascara(v, "Carne-viva", cv, comum.OLHO)
                    pup = ("Dente-amarelado", P["Dente-amarelado"])
                else:
                    t.pintar_mascara(fenda, "Dente-amarelado", P["Dente-amarelado"], comum.OLHO)
                    v = fenda & (rng2.random(t.rot.shape) < 0.3)
                    t.pintar_mascara(v, "Vermelho-ferida", P["Vermelho-ferida"], comum.OLHO)
                    pup = FUNDO
                # a íris de sangue seco (só no 'iris') e a pupila de 1 texel no meio: encara quem olha
                px_, py_ = cx - 0.5, ey + 0.5
                if tipo == "iris":
                    t.pintar_mascara(t.mascara_rect((px_ - 0.5, py_ - 0.5, 2, 2)) & fenda, "Vermelho-sangue-seco",
                                     P["Vermelho-sangue-seco"], comum.OLHO)
                t.pintar_rect((px_, py_, 1, 1), pup[0], pup[1], comum.OLHO)
                # a beira de baixo em carne viva (o olho vermelho de quem não dorme)
                t.pintar_rect((ex, ey + 2, 5, 0.5), "Carne-viva", cv, comum.OLHO)
                base = ey + 2.5
            n_lag = 1 if rng2.random() < 0.33 else 0
            comp_max = 3
        else:
            orb = t.disco(cx, cy, 3.0, deform=0.45)
            dentro = t.disco(cx, cy, 2.3, deform=0.35) & orb
            t.pintar_mascara(orb & ~dentro, "Carne-viva", cv, comum.OLHO)
            if tipo == "vazio":
                t.pintar_mascara(dentro, "Vermelho-ferida", P["Vermelho-ferida"], comum.OLHO)
                meio_m = t.disco(cx + float(rng2.uniform(-0.3, 0.3)), cy + 0.3, 1.6, deform=0.4) & dentro
                t.pintar_mascara(meio_m, "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.FERIDA_MIOLO)
                fundo_m = t.disco(cx, cy + 0.4, 0.9, deform=0.4) & meio_m
                t.pintar_mascara(fundo_m, FUNDO[0], FUNDO[1], comum.BOCA)
                # as veias de carne descendo para o fundo
                for _ in range(3):
                    a = float(rng2.uniform(0, 2 * math.pi))
                    vm = _linha(t, cx + 2.2 * math.cos(a), cy + 2.2 * math.sin(a), cx + 0.8 * math.cos(a + 0.5), cy + 0.8 * math.sin(a + 0.5))
                    t.pintar_mascara(vm & dentro & ~fundo_m, "Carne-viva", cv, comum.OLHO)
            else:
                t.pintar_mascara(dentro, "Dente-amarelado", P["Dente-amarelado"], comum.OLHO)
                v = dentro & (rng2.random(t.rot.shape) < (0.30 if tipo == "injetado" else 0.14))
                t.pintar_mascara(v, "Vermelho-ferida", P["Vermelho-ferida"], comum.OLHO)
                ix = cx - 0.5 + float(rng2.choice([-0.5, 0.0, 0.5]))
                iy = cy - 0.5
                t.pintar_rect((ix - 0.5, iy - 0.5, 2, 2), "Vermelho-ferida", P["Vermelho-ferida"], comum.OLHO)
                t.pintar_rect((ix, iy, 1, 1), FUNDO[0], FUNDO[1], comum.OLHO)
            base = cy + 2.6
            n_lag = int(rng2.integers(2, 4))
            comp_max = 7
        # as lágrimas de sangue: 1 pixel de largura, só sobre a pele
        for _ in range(n_lag):
            col = int((cx - 2 + float(rng2.uniform(0, 4))) * s)
            comp = int(rng2.integers(2, comp_max)) * s
            m = np.zeros(t.rot.shape, dtype=bool)
            m[int(base * s):int(base * s) + comp, col:col + 1] = True
            m &= np.isin(t.rot, (comum.PELE, comum.CICATRIZ))
            t.pintar_mascara(m, lag_nome, lag_rgb, comum.ESCORRIDO)


def _boca(t, rng2, corpo_nome, corpo_rgb, atirando):
    """O céu da boca embaixo do corpo, o lábio de cima, o fundo da boca no rosto e a garganta. A boca está SEMPRE entreaberta (a revisão
    de 04/12/2026): no calmo, a garganta funda (o Vermelho-sangue-seco no meio do Preto-fuligem); no atirando, em carne viva (a
    Vermelho-ferida com o miolo de Carne-viva).
    ⚑ A ordem importa: o grão usa a semente do corpo, e o que difere no atirando vem por ÚLTIMO (o corpo sai idêntico)."""
    fx, fy, _fw, _fh = _faces("body")["frente"]
    # o céu da boca: embaixo do corpo, a área da mandíbula (z −8 a −2: as 6 últimas linhas da face de baixo, a frente na última)
    bx, by, bw, bh = _faces("body")["baixo"]
    t.pintar_rect((bx + 1, by + bh - 6, 14, 6), "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    t.pintar_rect((bx + 3, by + bh - 5, 10, 4), FUNDO[0], FUNDO[1], comum.BOCA)
    t.pintar_rect((bx + 6, by + bh - 4, 4, 2), "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.FERIDA_MIOLO)
    # o lábio de cima (a linha 12 do rosto, y 4 a 5)
    t.pintar_rect((fx + 1, fy + 12, 14, 1), corpo_nome + " (o lábio, x0,7)", comum.derivar(corpo_rgb, 0.7), comum.PELE)
    # o fundo da boca (as linhas 13 a 15: y 5 a 8), a gengiva em cima
    t.pintar_rect((fx + 1, fy + 13, 14, 3), FUNDO[0], FUNDO[1], comum.BOCA)
    t.pintar_rect((fx + 1, fy + 13, 14, 0.5), "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    if atirando:
        t.pintar_rect((fx + 5, fy + 13.5, 6, 2.5), "Vermelho-ferida", P["Vermelho-ferida"], comum.FERIDA_MIOLO)
        t.pintar_rect((fx + 6.5, fy + 14, 3, 1.5), "Carne-viva", P["Carne-viva"], comum.FERIDA_BORDA)
    else:
        t.pintar_rect((fx + 6, fy + 14, 4, 2), "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.FERIDA_MIOLO)


def _mandibula(t, corpo_nome, corpo_rgb):
    """A mandíbula 14 x 4 x 9: a pele por fora; por dentro (a face de cima) a gengiva e a língua de Carne-viva com o rasgo de
    Vermelho-ferida; o queixo (a face da frente) com o lábio de baixo escuro e as rachaduras."""
    mj = _faces("dd_mandibula")
    for k, r in mj.items():
        t.pele(r, corpo_nome, corpo_rgb)
    cx, cy, cw, ch = mj["cima"]
    t.pintar_rect(mj["cima"], "Gengiva-escura", P["Gengiva-escura"], comum.GENGIVA)
    t.pintar_rect((cx + 4, cy + 1, cw - 8, ch - 3), "Carne-viva", P["Carne-viva"], comum.FERIDA_BORDA)
    t.pintar_rect((cx + 6.5, cy + 2, 1, ch - 5), "Vermelho-ferida", P["Vermelho-ferida"], comum.FERIDA_MIOLO)
    mx, my, mw, mh = mj["frente"]
    t.pintar_rect((mx, my, mw, 1), corpo_nome + " (o lábio, x0,7)", comum.derivar(corpo_rgb, 0.7), comum.PELE)
    vn, vr = _cor_da_veia(corpo_rgb)
    _veias(t, mj["frente"], vn, vr, 2)
    _veias(t, mj["baixo"], vn, vr, 3)
    _veias(t, mj["direita"], vn, vr, 1)
    _veias(t, mj["esquerda"], vn, vr, 1)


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
    """Os 3 tumores: a pele do tumor com as veias e, na ponta para fora (a face de trás), a cratera (a revisão de 04/12/2026: as 2
    crateras redondas lado a lado viravam um focinho de porco): ou UMA cratera irregular e rasgada (o Pus-sujo com o miolo de
    Vermelho-sangue-seco fora do centro), ou de 3 a 5 bolinhas de pus de meio texel espalhadas, cada uma numa linha."""
    rng = t.rng
    tn, tr = _cor_do_tumor(corpo_nome, corpo_rgb)
    vn, vr = ("Vermelho-ferida", P["Vermelho-ferida"]) if _lu(tr) >= 85 else ("Carne-viva", P["Carne-viva"])
    for i in (1, 2, 3):
        f = _faces("dd_tumor_%d" % i)
        for k, r in f.items():
            t.pele(r, tn, tr)
        for k in ("tras", "cima", "baixo", "direita", "esquerda"):
            _veias(t, f[k], vn, vr, 1)
        x, y, w, h = f["tras"]
        face = t.mascara_rect(f["tras"])
        if rng.random() < 0.5:
            cx, cy = x + float(rng.uniform(1.6, 3.4)), y + float(rng.uniform(1.6, 3.4))
            crat, _ = _rasgo(t, cx, cy, float(rng.uniform(1.0, 1.4)), rng, alongar=(1.2, 1.8), deform=0.6, pontas=2)
            crat &= face
            t.pintar_mascara(crat, "Pus-sujo", P["Pus-sujo"], comum.PUS)
            mio, _ = _rasgo(t, cx + float(rng.uniform(-0.4, 0.4)), cy + float(rng.uniform(-0.4, 0.4)), 0.6, rng, deform=0.5, pontas=1)
            t.pintar_mascara(mio & crat, "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.FERIDA_MIOLO)
        else:
            linhas = list(range(0, int(h * 2)))
            rng.shuffle(linhas)
            for yy in linhas[:int(rng.integers(3, 6))]:
                xx = float(rng.uniform(0, w - 0.5))
                t.pintar_rect((x + xx, y + yy * 0.5, 0.5, 0.5), "Pus-sujo", P["Pus-sujo"], comum.PUS)


def _ossos(t):
    """Os feixes de ossos 2 x 2 x 5 (a revisão de 04/12/2026: o 1 x 1 x 4 parecia um palito). O Branco-osso manchado de Dente-podre; a
    raiz (a frente, o −z, enterrada) e o começo dos lados com o Vermelho-sangue-seco; a PONTA LASCADA: o último texel dos lados recortado
    em dentes (o alfa 0) e a face da ponta de Dente-podre com o tutano. Nas faces do lado, o +z (a ponta) fica em cima na 'cima' e na
    'baixo', à esquerda na 'direita' e à direita na 'esquerda' (o ModelPart.Cube do 1.20.1)."""
    rng = t.rng
    for i in (1, 2):
        f = _faces("dd_osso_%d" % i)
        for k, r in f.items():
            t.pintar_rect(r, "Branco-osso", P["Branco-osso"], comum.OSSO)
            m = t.mascara_rect(r) & (rng.random(t.rot.shape) < 0.18)
            t.pintar_mascara(m, "Dente-podre", P["Dente-podre"], comum.DENTE_PODRE)
        t.pintar_rect(f["frente"], "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
        for k, ponta_em in (("cima", "topo"), ("baixo", "topo"), ("direita", "esq"), ("esquerda", "dir")):
            x, y, w, h = f[k]
            if ponta_em == "topo":
                raiz = (x, y + h - 1.5, w, 1.5)
                lasca = (x, y, w, 1)
            elif ponta_em == "esq":
                raiz = (x + w - 1.5, y, 1.5, h)
                lasca = (x, y, 1, h)
            else:
                raiz = (x, y, 1.5, h)
                lasca = (x + w - 1, y, 1, h)
            t.pintar_rect(raiz, "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.ESCORRIDO)
            # a lasca: metade dos pixels do último texel some (o alfa 0), em dentes
            m = t.mascara_rect(lasca) & (rng.random(t.rot.shape) < 0.5)
            t.apagar(m)
        x, y, w, h = f["tras"]
        t.pintar_rect(f["tras"], "Dente-podre", P["Dente-podre"], comum.DENTE_PODRE)
        t.pintar_rect((x + 0.5, y + 0.5, 1, 1), "Vermelho-sangue-seco", P["Vermelho-sangue-seco"], comum.FERIDA_MIOLO)


def _dentes(t, rect, para_baixo, comp=(2.0, 3.0), falha=(0.04, 0.12), podre=(0.0, 0.25)):
    """Uma fileira de dentes do ghast (a revisão de 04/12/2026: mais altos, mais juntos e TORTOS), recortada pelo alfa: a gengiva de
    0,5 texel na beira, os dentes de 1 texel de largura (às vezes 1,5) e de `comp` texels de altura, cada um com a ponta torta para um
    lado e afinando; a falha (o alfa 0) e o podre sorteados nas faixas. Guarda a fileira em `t.dentes` (o teste do contraste)."""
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
        larg = s if rng.random() < 0.75 else s + max(1, s // 2)
        larg = min(larg, x + w - cx)
        if rng.random() >= p_falha:
            n = int(round(float(rng.uniform(*comp)) * s))
            n = max(s, min(n, h - gl))
            torto = int(rng.choice([-1, 0, 1]))
            m = np.zeros_like(gengiva)
            for k in range(n):
                frac = k / max(1, n - 1)
                lk = larg if frac < 0.55 else (max(1, larg - 1) if frac < 0.85 else 1)
                off = int(round(torto * frac * s * 0.5)) + (larg - lk) // 2
                yy = (y + gl + k) if para_baixo else (y + h - gl - 1 - k)
                x0 = max(x, min(x + w - lk, cx + off))
                m[yy, x0:x0 + lk] = True
            if rng.random() < p_podre:
                podres |= m
            else:
                dentes |= m
        cx += larg + (1 if rng.random() < 0.35 else 0)
    podres &= ~dentes
    t.pintar_mascara(dentes, "Dente-amarelado", P["Dente-amarelado"], comum.DENTE)
    t.pintar_mascara(podres, "Dente-podre", P["Dente-podre"], comum.DENTE_PODRE)
    t.dentes.append({"rect": rect, "dentes": dentes, "podres": podres, "gengiva": gengiva})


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
    while feitos < n_bur and tentativas < n_bur * 25:
        tentativas += 1
        k = lista[int(rng.integers(0, len(lista)))]
        d = float(rng.uniform(*diam))
        if k == "frente":
            d = min(d, 2.5)
        if _buraco(t, corpo[k], d, corpo_rgb, bordas, rng.random() < 0.45) is not None:
            feitos += 1
    # 4. as feridas (3 a 6), as veias e as pústulas
    faces_feridas = [corpo[k] for k in ("cima", "tras", "direita", "esquerda", "baixo")]
    for _ in range(int(rng.integers(3, 7))):
        t.ferida(faces_feridas[int(rng.integers(0, len(faces_feridas)))], corpo_rgb)
    vn, vr = _cor_da_veia(corpo_rgb)
    for k in ("cima", "tras", "direita", "esquerda", "baixo", "frente"):
        _veias(t, corpo[k], vn, vr, int(rng.integers(2, 5)))
    for _ in range(int(rng.integers(1, 4))):
        f_pus = faces_feridas[int(rng.integers(0, len(faces_feridas)))]
        # o Pus-sujo (luma 136) some no Verde-bile (luma 136): sem pústula onde ela não se lê pela clareza (o dono é daltônico)
        if abs(_lu(P["Pus-sujo"]) - _lu(corpo_rgb)) >= 30:
            t.pustulas(f_pus)
    # 5. o rosto volta a ser pele
    t.rot[reservado & (t.rot == comum.OSSO)] = comum.PELE
    t.rot[reservado_baixo & (t.rot == comum.OSSO)] = comum.PELE
    # 6. as partes
    _mandibula(t, corpo_nome, corpo_rgb)
    _tentaculos(t, corpo_nome, corpo_rgb)
    _ponta(t)
    _tumores(t, corpo_nome, corpo_rgb)
    _ossos(t)
    _dentes(t, _norte("dd_dentes_sup"), para_baixo=True, comp=(2.0, 3.5))
    _dentes(t, _norte("dd_dentes_inf"), para_baixo=False, comp=(2.0, 2.5))
    _dentes(t, _norte("dd_dentes_inf2"), para_baixo=False, comp=(1.5, 2.5), falha=(0.10, 0.25), podre=(0.10, 0.40))
    # 7. a boca e os olhos (a segunda semente: o corpo sai igual no atirando)
    _boca(t, rng2, corpo_nome, corpo_rgb, atirando)
    _olhos(t, rng2, olhos, corpo_nome, corpo_rgb, atirando)
    desc_olhos = {"iris": "entreaberto encarando", "injetado": "entreaberto injetado", "vazio": "órbita costurada"}
    desc_atira = {"iris": "esbugalhado", "injetado": "esbugalhado injetado", "vazio": "órbita vazia em degradê vermelho"}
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
                       "buracos rasgados: %d (%s); o fundo Preto-fuligem #1A1414, a carne Gengiva-escura #5E1A26" % (len(t.buracos), PADROES[padrao]),
                       "bordas: " + ", ".join("%s %s" % (n, comum.hexa(c)) for n, c in bordas),
                       "olhos: %s" % " / ".join((desc_atira if atirando else desc_olhos)[o] for o in olhos),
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
