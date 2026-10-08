# -*- coding: utf-8 -*-
"""AJUDA dos AVIÕES (M4A2a, 08/10/2026: a base técnica e a fatia vertical, a família jato_medio). O "_" do nome: o gerador
não lê este arquivo como um veículo (lab/gera_carros.py, tipos_de_lab_veiculos); os tipos são os aviao_jm_*.py desta pasta.

O pedido do dono (08/10/2026, docs/design/01-capitulo-1-ambientacao.md, "Os ajustes vistos pelo dono, e o pedido do M4A2"):
os aviões comerciais por tipo de voo, com as cores e os modelos variados, a ferrugem, os amassados e a destruição literal, com
as peças espalhadas. O plano e a crítica estão em docs/design/estudos/m4a2/ (plano.md e critica.md: a crítica vale onde
diverge). Tudo aqui é proposta do agente; a palavra final é a foto no jogo.

*** A MONTAGEM DE SEÇÕES ***
O avião é uma montagem de SEÇÕES, cada uma um veículo do mod Carros (TipoDeCarro, categoria AVIAO): o nariz, os tonéis (1 a 3:
o comprimento), o tonel da asa, a cauda, a deriva, os dois profundores, as asas (a de dentro e a de fora de cada lado) e os
dois motores. Cada seção tem a ORIGEM no meio dela e cabe numa esfera de 10 m (todo canto de cubo e de caixa da colisão): o
ALCANCE do enum continua 11 (TipoDeCarro.ALCANCE). O jogo põe cada uma em P + M·o (o Montagem.java: M é a pose do grupo, o o
deslocamento da seção no espaço do avião, que é este: x para a direita, y para cima com o chão em 0 no D0 com os pneus, a
frente em −z, o z = 0 no meio do tonel da asa).

*** O ESPELHO ***
O lado direito da asa e do profundor é o MESMO tipo do esquerdo, com a rolagem + 180 (uma rotação de verdade: a luz e a normal
ficam certas). Isso troca o cima e o baixo (a crítica, 11): as faces de cima e de baixo das peças da asa têm a MESMA arte (a
de baixo copia a de cima: "espelho_cb"), e o que não é simétrico (as carenagens de baixo da asa, a ponta curva) vai em dois
grupos de acessório, "_cima" e "_baixo", que a montagem escolhe pelo lado. O motor é simétrico de lado: o direito é o mesmo
tipo, só deslocado.

*** O CASCO ***
A fuselagem é feita de PLACAS GIRADAS (a volta de N = 30 placas de 2 px, cada uma um cubo girado nos três eixos do
Blockbench: Rz·Ry·Rx em volta do meio dela), em anéis; o cone do nariz e o da cauda são anéis de raio e centro que mudam
(o nariz que desce, a cauda que sobe). ⛑ 08/10/2026: o dono escolheu as placas ("Placas, mais lisas"); o tonel em degraus
(o casco do vagão tanque, a comparação do plano, 2.2) saiu do código. A face de fora da placa é a pintura; a de dentro, o
interior; os lados e as pontas são "nada" (o jogo não monta: "texture": null). As janelas são furos (o alfa) nas duas faces da
placa, com o vidro num plano entre elas, em dois grupos ("vidro_inteiro" e "vidro_trincado": o jogo mostra o da ficha).

*** O DESGASTE (a ferrugem; ⛑ 08/10/2026, o dono: "Mais fina e menos") ***
O avião PARADO (D0 e D1: as camadas 1 a 3 da ferrugem, pouca, média e muita) é a pintura DESBOTADA e SUJA, com a ferrugem em
PONTOS pequenos e ESCORRIDOS; a ferrugem pesada, em manchas, só no DESTROÇO (D2 e D3: uma quarta camada em tons de cinza e em
meia resolução, que o jogo tinge), e a FULIGEM do QUEIMADO numa quinta, com a regra dela (o fogo sobe: a coroa, as plumas que
saem das janelas e das portas, a borda rasgada; em um quarto da resolução). A regra e as funções (desgaste, RegraDoDesgaste,
GRAUS, fuligem) estão na seção "o desgaste", abaixo; as famílias seguintes usam as mesmas.

*** A EMENDA ***
A ponta de cada seção que encosta na vizinha não tem tampa. A CINTA de emenda é um anel de placas POR DENTRO da casca, 4 px
de largo, em cima da junta: a face de fora dela fica CINTA_FUNDO (1,5 px) abaixo da pele, e só se vê pela fresta das duas
seções (até 0,004 px: o arredondamento do meio de cada uma). A conta da profundidade (a crítica, 13): com o plano de perto de
0,05 bloco e 24 bits, a precisão a z blocos é ~z²/(0,05·2^24): 0,02 m (0,31 px) a 128, 0,05 m (0,70 px) a 192 (o alcance
padrão de 12 chunks) e 0,078 m (1,25 px) a 256 (o máximo do desenho). Com 1,5 px de fundo, a pele vence a cinta até ~280
blocos: a cinta nunca pisca por cima da pele (⛑ 08/10/2026, a revisão do M4A2a: com 0,5 px de fundo, passava a poder piscar
de ~160 blocos em diante, e sem a pintura 2, que ela não tem). Cada seção tem as duas pontas com a cinta como acessório
("cinta_frente" e "cinta_tras"): a montagem liga uma só por junta (a do tonel virado também).

*** A TEXTURA ***
- m.aviao: o .bbmodel com "texture": null nas faces "nada" e de área zero; o empacotador só dá lugar às faces que se
  desenham (lab/amassados.py, retangulos_das_faces);
- m.detalhe_unico: um PNG de detalhes (o vidro vai nos grupos);
- a PINTURA 2 EM VARIANTES: <tipo>_pintura2_<k>.png (as faixas do casco, os padrões da deriva, a nacele), escolhida pelos bits
  24 a 27 dos acessórios (TipoDeCarro.variantePintura2);
- a FERRUGEM: <tipo>_ferrugem_<1..3>.png (o parado), <tipo>_ferrugem_4.png (o destroço: m.ferrugem_destroco, em tons de cinza,
  com a metade da largura e da altura) e <tipo>_ferrugem_5.png (a fuligem do queimado: m.ferrugem_queimado, em tons de cinza,
  com um quarto da largura e da altura);
- toda medida de cubo é inteira em px (a caixa de UV do jogo usa o tamanho com a fração: o gerador arredonda).

As convenções são as de lab/gera_carros.py: pixels (16 por bloco), Y para cima, a frente em -Z, a direita em +X. Sem palavra,
sem letra, sem número, sem matrícula, sem logotipo, sem bandeira (o plano, 3).
"""
import copy
import math
import os
import sys
import zlib

import numpy as np

_AQUI = os.path.dirname(os.path.abspath(__file__))
_LAB = os.path.dirname(_AQUI)

# ⚠ as constantes vêm ANTES do import do gerador (o mesmo aviso do _trem.py: o gerador, rodando como script, lê esta pasta de
# novo durante o import)
FAMILIA = "jato_medio"
R = 31.5            # o raio de fora da fuselagem (Ø 63 px = 3,94 m: o A320 tem 3,95)
T = 2               # a grossura das placas do casco
Y_EIXO = 62         # a altura do eixo da fuselagem acima do chão (D0, com os pneus): a soleira a 3,4 m
N = 30              # as placas da volta
PASSO_ANGULO = 360.0 / N
SOLEIRA = 54.4 - Y_EIXO     # o piso da cabine e a soleira das portas, do eixo (NoAeroporto.ALTURA_DA_PLATAFORMA)
Y_JANELA = 10.0     # o meio das janelas, do eixo (1,1 m acima do piso)
PASSO_JANELA = 8    # uma janela a cada 8 px (0,5 m)
CINTA_FUNDO = 1.5  # o quanto a face de fora da cinta das placas fica abaixo da pele (px: a crítica, 13; a conta no começo)
PONTA = 12          # a ponta de cada seção que vira a ruptura (px)
# os comprimentos das seções do casco (px): o curto, o médio e o longo têm 1, 2 e 3 tonéis (31,7 / 37,6 / 43,4 m)
L_NARIZ, L_TONEL, L_TONEL_ASA, L_CAUDA = 112, 94, 96, 205
# os tonéis à frente e atrás da asa, por quantos tonéis o avião tem
TONEIS = {1: (1, 0), 2: (1, 1), 3: (2, 1)}
# a asa (o A320: 34,1 m de envergadura, 35,8 com a ponta curva; diedro de 5 graus)
DIEDRO = 5.0
Y_RAIZ = 42.0       # o plano da corda na raiz (x = 20), do chão
S_RAIZ, S_QUEBRA, S_PONTA = 20, 136, 274
LE_RAIZ, TE_RAIZ = -46.0, 53.0
T_ASA_INT, T_ASA_EXT = 10, 6
# o motor (a nacele de 2,2 x 4,4 m) e o trem
X_MOTOR, Y_MOTOR, Z_MOTOR = 92.0, 25.0, -30.0
R_NACELE = 17.5
X_PRINCIPAL, Z_PRINCIPAL = 60.0, 29.0
RAIO_PRINCIPAL, RAIO_NARIZ = 9, 6
D_TREM_NARIZ = 81   # o trem do nariz a 81 px (5,1 m) da ponta
# o profundor (diedro de 6 graus) e a deriva
DIEDRO_P = 6.0

if _LAB not in sys.path:
    sys.path.insert(0, _LAB)
import gera_carros as gc  # noqa: E402
import amassados as am  # noqa: E402

LADOS_DO_CASCO = None   # (preenchido abaixo)


# ===================================================================================================== a conta das rotações


def rot_x(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[1, 0, 0], [0, c, -s], [0, s, c]], float)


def rot_y(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]], float)


def rot_z(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]], float)


def matriz(rot):
    """A rotação do Blockbench (graus, [rx, ry, rz], no espaço do gerador): Rz·Ry·Rx, o x primeiro (CarrosTest.cantosGirados)."""
    if rot is None:
        return np.eye(3)
    return rot_z(math.radians(rot[2])) @ rot_y(math.radians(rot[1])) @ rot_x(math.radians(rot[0]))


def angulos(Rm):
    """Os ângulos (rx, ry, rz) do Blockbench da matriz Rm = Rz·Ry·Rx (as colunas: para onde vão os eixos x, y e z do cubo)."""
    ry = math.degrees(math.asin(max(-1.0, min(1.0, -Rm[2, 0]))))
    rx = math.degrees(math.atan2(Rm[2, 1], Rm[2, 2]))
    rz = math.degrees(math.atan2(Rm[1, 0], Rm[0, 0]))
    return [round(rx, 5), round(ry, 5), round(rz, 5)]


def unit(v):
    v = np.asarray(v, float)
    return v / np.linalg.norm(v)


# ========================================================================================================= as peças


def peca(m, nome, centro, tam, Rm=None, faces=None, grupo="carro", zona=None, uv=None, fonte=None, z_local=None, **marcas):
    """Um cubo de medidas 'tam' (inteiras, px), com o meio em 'centro' e girado pela matriz Rm (em volta do meio). 'z_local':
    só o pedaço [z0, z1] do eixo z do cubo (relativo ao meio; os pedaços da mesma placa dividem o meio e a rotação, e a pintura
    corre sem emenda: a 'fonte' é a placa inteira). As faces que não estão em 'faces' são "nada"."""
    cx, cy, cz = (float(v) for v in centro)
    w, h, d = tam
    # o canto em 3 casas e o outro canto = o canto + a medida: a medida fica inteira (a caixa de UV do jogo usa a medida com a
    # fração; o lab/amassados.py arredonda os cantos em 3 casas)
    de = [round(cx - w / 2, 3), round(cy - h / 2, 3), round(cz - d / 2, 3)]
    ate = [de[0] + w, de[1] + h, de[2] + d]
    inteiro = {"nome": nome, "de": list(de), "ate": list(ate)}
    if z_local is not None:
        de[2] = round(cz + z_local[0], 3)
        ate[2] = de[2] + (z_local[1] - z_local[0])
    m.cubo(nome, de, ate, "nada", faces or {}, grupo, zona)
    c = m.cubos[-1]
    if Rm is not None and not np.allclose(Rm, np.eye(3), atol=1e-9):
        c["rot"] = angulos(Rm)
        c["pivo"] = [round(cx, 4), round(cy, 4), round(cz, 4)]
        c["arte"] = (list(c["rot"]), list(c["pivo"]))
    if fonte is not None or z_local is not None:
        c["fonte"] = fonte or inteiro
    if uv:
        c["uv_chave"] = uv
    c.update(marcas)
    return c


def base_da_placa(pa, pb, theta):
    """Os eixos da placa do casco entre os pontos pa e pb (a linha do meio dela, na face de fora): t (a largura), n (para
    fora) e a (o comprimento, de pa para pb). theta: o ângulo da placa a partir do alto, para a direita (+x)."""
    a = unit(np.asarray(pb, float) - np.asarray(pa, float))
    er = np.array([math.sin(theta), math.cos(theta), 0.0])
    n = unit(er - er.dot(a) * a)
    t = np.cross(n, a)
    return t, n, a


def anel(m, nome, za, zb, ra, rb, ca, cb, n=N, cortes=None, fora="casco", dentro="interior_aviao", raio_extra=0.0,
         grupo_de=None, zona_de=None, larg=None, ancora="a", espessura=T, extra_marcas=None, uv=None):
    """Um ANEL do casco: n placas de 'za' a 'zb' (z da seção), o raio de fora de 'ra' a 'rb' e o centro (y do eixo) de 'ca' a
    'cb'. Cada placa é um cubo girado (a base_da_placa), da largura que fecha a volta (o raio maior; a sobra fica para dentro),
    'espessura' px de grossura e o comprimento inteiro (a sobra vai além da ponta oposta à 'ancora'). 'cortes': os pedaços da
    placa ao longo do comprimento ([de, até] em px a partir de za; None: inteira). 'grupo_de(k, z0, z1)' e 'zona_de(k, z0, z1)'
    dão o grupo e a zona de cada pedaço (None: o pedaço não entra). Devolve a lista dos pedaços."""
    feitos = []
    largura = larg or math.ceil(2 * (max(ra, rb) + raio_extra) * math.tan(math.pi / n) + abs(cb - ca) - 1e-6)
    for k in range(n):
        th = math.radians(k * 360.0 / n)
        pa = np.array([(ra + raio_extra) * math.sin(th), ca + (ra + raio_extra) * math.cos(th), za])
        pb = np.array([(rb + raio_extra) * math.sin(th), cb + (rb + raio_extra) * math.cos(th), zb])
        t, nrm, a = base_da_placa(pa, pb, th)
        L_real = float(np.linalg.norm(pb - pa))
        L = math.ceil(L_real - 1e-6)
        meio_linha = (pa + a * L / 2) if ancora == "a" else (pb - a * L / 2)
        centro = meio_linha - nrm * espessura / 2
        Rm = np.column_stack([t, nrm, a])
        nome_k = f"{nome}{k}"
        fonte = None
        pedacos = cortes or [(0, L)]
        for j, (z0, z1) in enumerate(pedacos):
            z1 = min(z1, L)
            if z1 <= z0:
                continue
            # o pedaço ao longo da placa, a partir da ponta 'a' (ancora "a") ou relativo ao comprimento real
            g = grupo_de(k, za + (zb - za) * z0 / L_real, za + (zb - za) * z1 / L_real) if grupo_de else "carro"
            zn = zona_de(k, za + (zb - za) * z0 / L_real, za + (zb - za) * z1 / L_real) if zona_de else None
            if g is None:
                continue
            nome_p = nome_k if len(pedacos) == 1 else f"{nome_k}_{j}"
            z_loc = (-L / 2 + z0, -L / 2 + z1) if len(pedacos) > 1 else None
            c = peca(m, nome_p, centro, (largura, espessura, L), Rm, {"c": fora}, g, zn, z_local=z_loc, uv=uv, casco=True, k=k, n_anel=n,
                     base_nome=nome_p)
            if extra_marcas:
                c.update(extra_marcas)
            feitos.append(c)
            if dentro != "nada":
                # a face de dentro é um plano à parte, na face de dentro da placa, com a caixa de UV dividida entre os planos do
                # mesmo tamanho (a cor do interior é lisa): a placa de fora só paga a face de fora (a textura do casco cai à
                # metade). Pela janela sem vidro se vê este escuro (a cabine)
                ci = peca(m, nome_p + "_dentro", centro - nrm * espessura / 2, (largura, 0, L), Rm, {"b": dentro}, g, zn,
                          z_local=z_loc, uv=f"dentro/{largura}x{(z1 - z0) if z_loc else L}", casco=True, dentro=True, k=k, n_anel=n,
                          base_nome=nome_p)
                ci.pop("fonte", None)
                feitos.append(ci)
    return feitos


def subdividir(perfil):
    """O perfil (distância, raio, centro) em pedaços com no máximo 1 px de mudança do centro e 12 px de comprimento: a placa do
    anel cujo centro muda torce (o lado dela não fica na linha da vizinha), e a fresta cresce com a mudança."""
    novo = [perfil[0]]
    for (d0, r0, c0), (d1, r1, c1) in zip(perfil, perfil[1:]):
        k = max(1, math.ceil(abs(c1 - c0) / 1.0 - 1e-9), math.ceil((d1 - d0) / 12.0 - 1e-9))
        for j in range(1, k + 1):
            f = j / k
            novo.append((d0 + (d1 - d0) * f, r0 + (r1 - r0) * f, c0 + (c1 - c0) * f))
    return novo


def faixas_de_z(L, cortes_em):
    """Os pedaços [de, até] de 0 a L, cortados nos pontos 'cortes_em' (px a partir do começo)."""
    pts = sorted(set([0] + [c for c in cortes_em if 0 < c < L] + [L]))
    return [(pts[i], pts[i + 1]) for i in range(len(pts) - 1)]


# =================================================================================================== os pontos da face


FACE_PLANO = {"c": (1, 1), "b": (1, 0), "l": (0, 1), "o": (0, 0), "n": (2, 0), "s": (2, 1)}


def pontos_da_face(c, face):
    """Os pontos (no espaço da seção) do meio de cada texel da face, na arte de antes de mexer (o "desloc" e a rotação da
    "arte": a peça amassada mostra a arte de onde ela estava). Devolve (P, Pu): P (alto, largo, 3) e Pu, o ponto no cubo sem
    girar, relativo ao pivô da arte (as coordenadas próprias da peça)."""
    tam = [abs(c["ate"][i] - c["de"][i]) for i in range(3)]
    eu, su, ev, sv = am.EIXOS_UV[face]
    W, H = int(round(tam[eu])), int(round(tam[ev]))
    de, ate = c["de"], c["ate"]
    uu = np.arange(W) + 0.5
    vv = np.arange(H) + 0.5
    P = np.zeros((H, W, 3))
    P[..., eu] = ((ate[eu] - uu) if su < 0 else (de[eu] + uu))[None, :]
    P[..., ev] = ((ate[ev] - vv) if sv < 0 else (de[ev] + vv))[:, None]
    eixo, lado = FACE_PLANO[face]
    P[..., eixo] = ate[eixo] if lado else de[eixo]
    dl = c.get("desloc", (0, 0, 0))
    P = P - np.asarray(dl, float)
    arte = c.get("arte")
    if arte:
        rot, pivo = arte
        pv = np.asarray(pivo, float)
        Pu = P - pv
        P = pv + Pu @ matriz(rot).T
    else:
        Pu = P - np.array([(de[i] + ate[i]) / 2 for i in range(3)])
    return P, Pu


# =============================================================================================== a arte (depois da pintura)


ESCURO = np.array([40, 40, 42], np.uint8)       # o vão da porta, a borracha da janela
METAL_NU = np.array([150, 150, 146], np.uint8)


def janela(P, centros, y=Y_JANELA, lado=0):
    """As janelas da cabine (4 x 5 px, cantos arredondados) nos z de 'centros', dos dois lados (|x| > 12): (o furo, a moldura)."""
    furo = np.zeros(P.shape[:2], bool)
    moldura = np.zeros(P.shape[:2], bool)
    if not centros:
        return furo, moldura
    x, yy, z = P[..., 0], P[..., 1], P[..., 2]
    lateral = np.abs(x) > 12
    dy = np.abs(yy - y)
    for zc in centros:
        dz = np.abs(z - zc)
        f = lateral & (dz <= 2.0) & (dy <= 2.5) & ~((dz > 1.4) & (dy > 1.9))
        mo = lateral & (dz <= 3.0) & (dy <= 3.5) & ~f
        furo |= f
        moldura |= mo
    return furo, moldura


def contorno(P, z0, z1, y0, y1, lado, grossura=0.6):
    """A linha da porta (z0..z1, y0..y1) no lado 'lado' (-1 o esquerdo, +1 o direito): (dentro, a linha)."""
    x, y, z = P[..., 0], P[..., 1], P[..., 2]
    certo = (x * lado) > 6
    dentro = certo & (z >= z0) & (z <= z1) & (y >= y0) & (y <= y1)
    perto = certo & (z >= z0 - grossura) & (z <= z1 + grossura) & (y >= y0 - grossura) & (y <= y1 + grossura)
    linha = perto & ~((z > z0 + grossura) & (z < z1 - grossura) & (y > y0 + grossura) & (y < y1 - grossura))
    return dentro, linha


class Arte:
    """O que o pos_pintura faz numa seção: as janelas (os furos e a moldura), as portas (a linha), os furos do recorte das
    peças planas (a asa, a deriva) e os padrões da pintura 2 (as variantes). Cada seção monta a dela."""

    def __init__(self):
        self.janelas = []            # os z dos meios das janelas da cabine
        self.y_janela = Y_JANELA     # a altura do meio das janelas, do eixo (cada família a sua)
        self.portas = []             # (z0, z1, y0, y1, lado)
        self.contornos = []          # só a linha (o porão, a saída sobre a asa): (z0, z1, y0, y1, lado)
        self.furos = []              # funções P -> furo (a cabine do nariz)
        self.molduras = []           # funções P -> moldura
        self.padroes = []            # funções P -> máscara da variante k (k = índice + 1)
        self.fuligem = None          # função P -> fuligem (só a camada 3 da ferrugem)

    def furo(self, P):
        f, mo = janela(P, self.janelas, y=self.y_janela)
        for fn in self.furos:
            f |= fn(P)
        for fn in self.molduras:
            mo |= fn(P)
        return f, mo & ~f


def pos_pintura(m):
    """Depois da pintura (gera_carros.gerar chama): os furos das janelas e das portas nas duas faces das placas, a moldura de
    borracha, a linha das portas, o vidro só nas janelas, o recorte das peças planas, o DESGASTE (o tom, a ferrugem do parado, a
    do destroço e a fuligem do queimado: a seção "o desgaste") e as VARIANTES da pintura 2; por fim, a arte de cima copiada na
    face de baixo das peças da asa (o espelho por rolagem: a crítica, 11), a camada do destroço em meia resolução
    (m.ferrugem_destroco) e a do queimado em um quarto (m.ferrugem_queimado)."""
    base, det, ferr = m.texturas
    d = det["inteiro"]
    arte = m.arte
    variantes = [np.zeros_like(base) for _ in arte.padroes]
    destroco = np.zeros_like(base)
    queimado = np.zeros_like(base)
    preparar_desgaste(m)
    for c in m.cubos:
        if "uv_de" in c or c.get("classe") == "adesivo":
            continue
        reg = gc.regioes(c)
        for face, mat in c["faces"].items():
            if mat == "nada" or gc.face_nula(c, face):
                continue
            u0, v0, u1, v1 = reg[face]
            if u1 <= u0 or v1 <= v0:
                continue
            P, Pu = pontos_da_face(c, face)
            P, Pu = P * m.escala, Pu * m.escala
            sl = (slice(v0, v1), slice(u0, u1))
            corte = np.zeros(P.shape[:2], bool)
            if c.get("recorte") is not None:
                corte |= ~c["recorte"](P, Pu)
            if c.get("casco") and arte is not None:
                furo, moldura = arte.furo(P)
                if c.get("dentro"):
                    furo[:] = False
                    moldura[:] = False
                if face == "c" and not c.get("dentro"):
                    d[sl][moldura, :3] = ESCURO
                    d[sl][moldura, 3] = 255
                    for (z0, z1, y0, y1, lado) in arte.portas + arte.contornos:
                        _, linha = contorno(P, z0, z1, y0, y1, lado)
                        d[sl][linha, :3] = ESCURO
                        d[sl][linha, 3] = 255
                corte |= furo
                if c.get("porta") is not None:
                    # o pedaço da porta: só o que fica dentro do vão (o resto é do casco)
                    z0, z1, y0, y1, lado = c["porta"]
                    dentro, _ = contorno(P, z0, z1, y0, y1, lado)
                    corte |= ~dentro
                elif c.get("em_volta_da_porta"):
                    for (z0, z1, y0, y1, lado) in arte.portas:
                        dentro, _ = contorno(P, z0, z1, y0, y1, lado)
                        corte |= dentro
            if c.get("vidro_de") is not None:
                furo, _ = arte.furo(P)
                corte |= ~furo
            if corte.any():
                for camada in [base, d] + list(ferr):
                    camada[sl][corte, 3] = 0
            desgaste(m, c, face, mat, P, Pu, sl, base, d, ferr, destroco, queimado)
            if c.get("pintavel") and mat in ("pintura", "casco"):
                opaco = base[sl][..., 3] > 0
                for k, fn in enumerate(arte.padroes):
                    alvo = fn(P) & opaco
                    variantes[k][sl][alvo] = base[sl][alvo]
    # as marcas dos amassados (os adesivos: o vinco, a mossa, a tinta raspada): a ferrugem do parado em pontos (marcas_do_amassado) e
    # o destroço e a fuligem por cima
    for c in m.cubos:
        if c.get("classe") != "adesivo" or "uv_de" in c:
            continue
        face = c["dano"]["adesivo"]
        u0, v0, u1, v1 = gc.regioes(c)[face]
        if u1 <= u0 or v1 <= v0:
            continue
        sl = (slice(v0, v1), slice(u0, u1))
        P, _ = pontos_da_face(c, face)
        P = P * m.escala
        opaco = (base[sl][..., 3] > 0) | (d[sl][..., 3] > 0)
        marcas_do_amassado(m, P, opaco, [f[sl] for f in ferr])
        camada_do_destroco(m, c, face, P, opaco, destroco[sl], "estrutura")
        camada_do_queimado(m, c, face, P, opaco, queimado[sl], "casco" if m.papel in PAPEIS_DA_BARRIGA else "pele")
    for c in m.cubos:
        if c.get("espelho_cb") and "uv_de" not in c:
            reg = gc.regioes(c)
            u0, v0, u1, v1 = reg["c"]
            b0, w0, b1, w1 = reg["b"]
            for camada in [base, d, destroco, queimado] + list(ferr) + variantes:
                camada[w0:w1, b0:b1] = camada[v0:v1, u0:u1]
        if c.get("copia") and "uv_de" not in c:
            # a pele de baixo da asa (a face de baixo) copia a de cima (a face de cima da pele de cima do mesmo par, no mesmo
            # grupo): a crítica, 11
            orig = next((o for o in m.cubos if o.get("par_pele") == c["par_pele"] and o["grupo"] == c["grupo"] and not o.get("copia")), None)
            if orig is None:
                continue
            reg_o = gc.regioes(orig)["c"]
            reg_c = gc.regioes(c)["b"]
            if (reg_o[2] - reg_o[0], reg_o[3] - reg_o[1]) != (reg_c[2] - reg_c[0], reg_c[3] - reg_c[1]):
                continue
            for camada in [base, d, destroco, queimado] + list(ferr) + variantes:
                camada[reg_c[1]:reg_c[3], reg_c[0]:reg_c[2]] = camada[reg_o[1]:reg_o[3], reg_o[0]:reg_o[2]]
    m.pintura2 = None
    m.pintura2_variantes = variantes
    visivel = (base[..., 3] > 0) | (d[..., 3] > 0)
    m.ferrugem_destroco = meia_resolucao(destroco, visivel)
    # a fuligem onde 3/4 do bloco têm a fuligem: o bloco divide a pintura de duas faces vizinhas no PNG (as placas do casco têm 7 px
    # de largura); com a metade, a fuligem de uma vazava até 2 px na outra (embaixo, de 3 a 7% das placas de baixo), e com o bloco
    # inteiro a borda de cada placa abria uma fresta clara no meio da fuligem
    m.ferrugem_queimado = reduzir(queimado, visivel, FULIGEM_FATOR, FULIGEM_FATOR ** 2 * 3 // 4)


def ruido3d(P, escala, semente):
    """Um ruído suave de 0 a 1 no espaço (a grade de 'escala' px, interpolada): a pintura e a ferrugem do casco correm de uma
    placa para a outra sem emenda."""
    Q = P / escala
    i = np.floor(Q).astype(np.int64)
    f = Q - i
    f = f * f * (3 - 2 * f)

    def h(dx, dy, dz):
        v = ((i[..., 0] + dx) * 73856093) ^ ((i[..., 1] + dy) * 19349663) ^ ((i[..., 2] + dz) * 83492791) ^ semente
        v = (v ^ (v >> 13)) * 1274126177
        v = v ^ (v >> 16)
        return (v & 0xFFFFFF) / float(0x1000000)
    x0 = h(0, 0, 0) * (1 - f[..., 0]) + h(1, 0, 0) * f[..., 0]
    x1 = h(0, 1, 0) * (1 - f[..., 0]) + h(1, 1, 0) * f[..., 0]
    x2 = h(0, 0, 1) * (1 - f[..., 0]) + h(1, 0, 1) * f[..., 0]
    x3 = h(0, 1, 1) * (1 - f[..., 0]) + h(1, 1, 1) * f[..., 0]
    y0 = x0 * (1 - f[..., 1]) + x1 * f[..., 1]
    y1 = x2 * (1 - f[..., 1]) + x3 * f[..., 1]
    return y0 * (1 - f[..., 2]) + y1 * f[..., 2]


NORMAL_DA_FACE = {"c": (0, 1, 0), "b": (0, -1, 0), "l": (1, 0, 0), "o": (-1, 0, 0), "n": (0, 0, -1), "s": (0, 0, 1)}


# =========================================================================================== o desgaste (a ferrugem)
#
# ⛑ 08/10/2026 — O DESGASTE REFEITO. O dono viu as primeiras fotos do M4A2a (docs/design/fotos/m4a2a): a ferrugem saía em manchas
# laranja grandes pela fuselagem e pelas asas, como a "pele de onça" que ele reprovou nos carros no M4a (a lição
# docs/aprendizados/a-mancha-grande-vira-pele-de-onca.md). A escolha dele: "Mais fina e menos". Antes, o tom_e_ferrugem punha a
# regra das manchas dos carros (o ruído alto: de 43 a 57% da pele na camada 3; a maior mancha ligada, até 7.662 px).
#
# A REGRA, para toda família (as partes b, c e d usam estas funções; docs/arquitetura/13-os-avioes.md, "O desgaste"):
# - O PARADO (D0 e D1; as camadas 1, 2 e 3 da ferrugem: pouca, média e muita) é a pintura DESBOTADA e SUJA. O desbote fica na
#   pintura (o tom: mais claro no que olha para cima; a cor já vem desbotada do Pinturas.tom). A sujeira e a ferrugem são PONTO,
#   LINHA e ESCORRIDO, nos lugares de onde vêm: a sujeira na linha das emendas das chapas e a ferrugem nos rebites delas; a
#   ferrugem na volta das janelas e das portas; o escorrido de sujeira debaixo das janelas e o de ferrugem abaixo de um ponto; o
#   pó no que olha para cima; a barriga suja (na 2 e na 3) e a fuligem atrás do motor (na 3), como chance; o AÇO (o trem, o
#   pilone) com mais pontos e o óleo; a ASA, o alumínio com o óxido (o giz claro, em pontos juntos) e a ferrugem na linha das
#   dobradiças. O alumínio não cria mancha laranja: mesmo a "muita" é ponto e escorrido (o AvioesBaseTest mede a parte laranja e
#   a maior mancha ligada).
# - O DESTROÇO (D2 e D3): a camada 4 (o <tipo>_ferrugem_4.png), a corrosão pesada em manchas (a regra de antes), em tons de cinza
#   (o L) e em MEIA RESOLUÇÃO (a metade da largura e da altura: o jogo lê a textura pelo u e o v de 0 a 1, e cada texel dela cobre
#   2 x 2 da pintura; um quarto da memória). O jogo a tinge com a cor da ferrugem (CarroRenderer: TINTA_DO_DESTROCO, a ferrugem 4).
#   O texel da meia resolução só é opaco onde os 4 da pintura (ou dos detalhes) são: nada aparece no furo da janela nem fora da
#   planta.
# - O QUEIMADO (a ferrugem 5; ⛑ 08/10/2026, a revisão do desgaste): a FULIGEM tem a regra dela, na camada 5 (o
#   <tipo>_ferrugem_5.png, camada_do_queimado), por cima da pintura desbotada pelo calor (PinturasDeAviao.queimada), que é o tom que
#   domina; o jogo a tinge com a TINTA_DO_QUEIMADO, sem laranja nenhum. Antes, o queimado era a máscara do destroço tingida de
#   preto: as manchas iguais pela seção inteira, mais densas embaixo e com os escorridos que DESCEM das janelas, e saía uma
#   camuflagem cinza (a lição a-mancha-grande-vira-pele-de-onca). O FOGO SOBE: a fuligem fica na coroa (o que olha para cima), nas
#   PLUMAS que saem das janelas e das portas e sobem abrindo (todas da seção inclinadas pelo mesmo vento; uma abertura em quatro
#   sem a pluma), na volta das aberturas, na borda rasgada da ruptura e nas cavernas à mostra, no escape e no pilone do motor, e
#   na asa perto da raiz e no que olha para cima; mais nas seções perto do centro do fogo (o tonel da asa: PESO_DA_FULIGEM). Nada
#   de "baixo" e nenhum escorrido para baixo. O L vai do quase claro na borda (a fuligem rala, perto da cor queimada) ao quase preto
#   no meio. Em UM QUARTO da resolução (FULIGEM_FATOR: cada texel cobre 4 x 4 da pintura, 0,11 MB na família; em meia resolução,
#   0,43 MB, a família passaria do teto de 12 MB do plano), opaco só onde os 16 são visíveis e 12 têm a fuligem (com a metade, a
#   fuligem de uma face vazava na vizinha do PNG; com os 16, a borda de cada placa abria uma fresta clara).
# Tudo pelo PONTO NO ESPAÇO (P, em px da seção): o ruído e o acaso de cada texel saem da posição (ruido3d, acaso3d), e a arte
# corre sem emenda de uma placa para a outra e é a mesma na forma amassada e na normal. Proposta do agente: os números são os do
# GRAUS; a palavra final é a foto no jogo.

# as cores (RGB)
FERRUGEM_CLARA = np.array([156, 84, 36], float)
FERRUGEM_ESCURA = np.array([78, 40, 22], float)
ENCARDIDO = np.array([88, 82, 74], float)     # a sujeira das emendas e dos escorridos (longe da SUJEIRA da barriga: o teste a separa)
POEIRA = np.array([164, 160, 152], float)     # o pó (o desbote em pontos), no que olha para cima
OXIDO = np.array([178, 178, 172], float)      # o óxido do alumínio (o giz: claro, pouco contraste com o alumínio)
OLEO = np.array([46, 42, 38], float)          # o óleo e a graxa do trem
FULIGEM = np.array([38, 34, 32], float)       # a fuligem atrás do motor (a camada 3)
SUJEIRA = np.array([104, 98, 90], float)      # a barriga suja (a crítica, 18)
# o desbote do sol na pintura: o tom a mais na face que olha para cima (era 0,05)
SOL = 0.07
# as tintas com que o jogo tinge as camadas em tons de cinza: a 4, a ferrugem pesada do destroço (a ferrugem 4), e a 5, a fuligem do
# queimado (a ferrugem 5; era (62, 60, 58): a borda da fuligem saía num degrau escuro por cima da cor queimada); as mesmas do
# PinturasDeAviao (o AvioesBaseTest lê estas duas linhas e confere com as do Java)
TINTA_DO_DESTROCO = (156, 84, 36)
TINTA_DO_QUEIMADO = (86, 82, 78)
# o desbote do calor no queimado (o PinturasDeAviao.queimada: a cor puxada QUEIMA para o CALOR); a prévia usa
CALOR = (92, 86, 78)
QUEIMA = 0.75

# O PARADO, por grau (pouca, média, muita): a chance por texel (as linhas e os pontos) ou por fonte (os escorridos). Cada camada tem as
# marcas da de baixo (o mesmo acaso, a chance maior). Proposta do agente
GRAUS = {
    "emenda": (0.22, 0.40, 0.60),       # a sujeira na linha das emendas
    "rebite": (0.02, 0.05, 0.10),       # a ferrugem nos rebites (os texels da emenda)
    "moldura": (0.03, 0.08, 0.16),      # a ferrugem na volta das janelas e das portas
    "pinta": (0.001, 0.003, 0.008),     # os pontos soltos de ferrugem na pele
    "janela": (0.20, 0.45, 0.75),       # o escorrido de sujeira debaixo de cada janela (de cada lado)
    "escorrido": (0.0, 0.40, 0.90),     # os escorridos de ferrugem do lado, por 16 px de seção
    "poeira": (0.01, 0.02, 0.04),       # o pó, no que olha para cima
    "oxido": (0.86, 0.77, 0.70),        # o LIMIAR do ruído de 3 px do óxido da asa (o giz em manchinhas pontilhadas: ~4, 9 e 16%)
    "dobradica": (0.05, 0.10, 0.18),    # a ferrugem na linha das dobradiças (o flap, o aileron, os lemes)
    "aco": (0.05, 0.10, 0.17),          # a ferrugem do aço (o trem, o pilone)
    "oleo": (0.04, 0.08, 0.14),         # o óleo no trem
}
# a barriga suja (a crítica, 18): a densidade máxima dos pontos em cada camada (a 1 sem: sai nos aviões com a ferrugem 2 ou 3)
BARRIGA_SUJA = (0.0, 0.22, 0.40)
PAPEIS_DA_BARRIGA = ("nariz", "fuselagem", "cauda", "motor")
# O QUEIMADO (a camada 5). Proposta do agente: a palavra final é a foto no jogo
FULIGEM_FATOR = 4           # a redução da camada 5 (um quarto da largura e da altura da pintura)
FULIGEM_LIMIAR = 0.30       # a densidade a partir da qual o ponto tem fuligem
FULIGEM_SEM_PLUMA = 0.25    # a chance de uma abertura (a janela de um lado, uma porta) não soltar a pluma
# o quanto a seção pega de fuligem: o centro do fogo fica no tonel da asa (o plano, 4.3), e as seções de longe pegam menos
PESO_DA_FULIGEM = {"fuselagem": 1.0, "asa_int": 1.0, "motor": 1.0, "nariz": 0.75, "cauda": 0.75, "asa_ext": 0.6, "profundor": 0.5,
                   "deriva": 0.5}


class RegraDoDesgaste:
    """A GEOMETRIA do desgaste de uma família (as chances são as do GRAUS, iguais para todas): o raio de fora do casco (a barriga), o
    |x| a partir de onde é o lado da fuselagem (as janelas, os escorridos), as emendas (ao longo, no meio de uma placa a cada
    'cada_placa' da volta; em volta, a cada 'passo_z' px do z da seção), a faixa de altura das fontes dos escorridos de ferrugem e o
    limiar do destroço (o ruído acima dele vira mancha), o raio da nacele (a coroa do motor, na fuligem do queimado) e o alcance da
    fuligem nas peças planas (px a partir da raiz: a fuselagem; a peça diz onde fica a raiz dela em m.s_da_raiz). A família põe a
    dela em m.desgaste (depois do preparar); sem, a do jato_medio (REGRA). A altura das janelas é a da Arte (y_janela)."""

    def __init__(self, raio=R, lado=12.0, cada_placa=5, passo_z=32, fontes_y=(-16.0, 18.0), limiar_do_destroco=0.56,
                 raio_da_nacele=R_NACELE, alcance_da_fuligem=180.0):
        self.raio = raio
        self.lado = lado
        self.cada_placa = cada_placa
        self.passo_z = passo_z
        self.fontes_y = fontes_y
        self.limiar_do_destroco = limiar_do_destroco
        self.raio_da_nacele = raio_da_nacele
        self.alcance_da_fuligem = alcance_da_fuligem


REGRA = RegraDoDesgaste()


def regra_de(m):
    return getattr(m, "desgaste", None) or REGRA


def semente_de(m):
    return zlib.crc32(m.nome.encode("utf-8")) & 0x7FFFFFFF


def acaso3d(P, semente):
    """O acaso de 0 a 1 de cada ponto (o pixel do espaço onde ele cai, misturado com a semente): o mesmo ponto dá o mesmo valor em
    toda face, em todo pedaço da placa e na forma amassada (que pinta a arte de onde a peça estava)."""
    i = np.floor(P + 1e-3).astype(np.int64)
    v = (i[..., 0] * 73856093) ^ (i[..., 1] * 19349663) ^ (i[..., 2] * 83492791) ^ ((semente * 2654435761) & 0xFFFFFFFF)
    v = (v ^ (v >> 13)) * 1274126177
    v = v ^ (v >> 16)
    v = (v ^ (v >> 7)) * 668265263
    v = v ^ (v >> 15)
    return (v & 0xFFFFFF) / float(0x1000000)


def para_cima(c, face):
    """O quanto a face olha para cima (0 a 1: o y da normal dela no espaço da seção, com o giro da arte)."""
    rot = (c.get("arte") or (None, None))[0]
    return max(0.0, float((matriz(rot) @ np.array(NORMAL_DA_FACE[face], float))[1]))


def classe_do_desgaste(m, c, mat):
    """Que desgaste a face leva: "casco" (a pele pintada da fuselagem e da nacele), "pele" (a das peças planas: as asas, o profundor,
    a deriva, as carenagens, a ponta curva), "aco" (a perna, o eixo e o toco do trem; o pilone), "lona" (o escorregador: não
    enferruja), "metal" (o alumínio à mostra fora do trem, as cavernas, o radar: só o destroço) ou None (o vidro, o pneu, o aro, o
    interior, o escape)."""
    if c.get("dentro"):
        return None
    if mat == "aluminio":
        return "aco" if c.get("grupo", "").startswith("extra_trem") else "metal"
    if mat == "radar":
        return "metal"
    if mat.startswith("cor:"):
        return "lona"
    if mat != "casco":
        return None
    if c["nome"].startswith("pilone"):
        return "aco"
    return "pele" if m.papel in ("asa_int", "asa_ext", "profundor", "deriva") else "casco"


def preparar_desgaste(m):
    """O que o desgaste da seção precisa antes das faces: as dobradiças (os segmentos, em px de verdade) e as fontes dos escorridos
    de ferrugem (no lado da fuselagem e da nacele, ao longo do z da seção, na ordem do sorteio: o grau k usa as primeiras
    round(comprimento / 16 · GRAUS["escorrido"][k]))."""
    regra = regra_de(m)
    m._dobradicas = [(np.asarray(c["dobradica"][0], float) * m.escala, np.asarray(c["dobradica"][1], float) * m.escala)
                     for c in m.cubos if c.get("dobradica")]
    zs = [v * m.escala for c in m.cubos if c.get("pintavel") for v in (c["de"][2], c["ate"][2])]
    m._fontes = []
    m._comprimento = 0.0
    m._z_casco = (min(zs), max(zs)) if zs else None
    if zs and m.papel in PAPEIS_DA_BARRIGA:
        z0, z1 = min(zs), max(zs)
        m._comprimento = z1 - z0
        r = np.random.default_rng(zlib.crc32(f"escorrido_de_ferrugem/{m.nome}".encode("utf-8")))
        for _ in range(int(round(m._comprimento / 16 * GRAUS["escorrido"][2]))):
            m._fontes.append((float(r.uniform(z0 + 2, z1 - 2)), float(r.uniform(*regra.fontes_y)), float(r.uniform(3, 9)),
                              -1 if r.random() < 0.5 else 1))


def desgaste(m, c, face, mat, P, Pu, sl, base, det, ferr, destroco, queimado):
    """O DESGASTE de uma face (o pos_pintura chama em toda face desenhada, depois dos furos): o TOM da pintura do casco (o desbote),
    as marcas do PARADO nas camadas 1 a 3 da ferrugem (desgaste_do_parado), as do DESTROÇO na camada 4 (camada_do_destroco) e a
    FULIGEM do QUEIMADO na camada 5 (camada_do_queimado), pela classe da face (classe_do_desgaste). P e Pu: os pontos da face (px
    de verdade: a peça em meia escala já vem x2)."""
    if mat == "casco":
        tom_da_pintura(m, c, face, P, base[sl])
    classe = classe_do_desgaste(m, c, mat)
    if classe is None:
        return
    camadas = [f[sl] for f in ferr]
    if classe == "lona":
        # a lona do escorregador não enferruja (o gera_carros pinta a "cor:" com a ferrugem em manchas dos carros)
        for f in camadas:
            f[..., 3] = 0
        return
    opaco = (base[sl][..., 3] > 0) if mat == "casco" else (det[sl][..., 3] > 0)
    if not opaco.any():
        return
    camada_do_destroco(m, c, face, P, opaco, destroco[sl], classe)
    camada_do_queimado(m, c, face, P, opaco, queimado[sl], classe)
    if classe != "metal":
        desgaste_do_parado(m, c, face, P, Pu, opaco, camadas, classe)


def tom_da_pintura(m, c, face, P, alvo):
    """O TOM da chapa pintada (o cinza que o jogo tinge com a cor): o desbote em manchas largas, mais claro no que olha para cima
    (o sol, SOL). A barriga não escurece aqui (a crítica, 18: a barriga suja é uma chance, nas camadas 2 e 3 da ferrugem)."""
    rng = np.random.default_rng(zlib.crc32(f"tom/{m.nome}/{c['nome']}/{face}".encode("utf-8")))
    tom = 0.84 + 0.05 * (rng.random(P.shape[:2]) - 0.5) + 0.10 * (ruido3d(P, 11.0, semente_de(m) + 1) - 0.5) + SOL * para_cima(c, face)
    opaco = alvo[..., 3] > 0
    cinza = (np.clip(tom, 0, 1) * 255).astype(np.uint8)
    for k in range(3):
        alvo[..., k] = np.where(opaco, cinza, alvo[..., k])


def pintar(camada, alvo, cor):
    """Põe a cor (H x W x 3) nos texels 'alvo' da camada, opacos."""
    if alvo.any():
        camada[..., :3][alvo] = cor.astype(np.uint8)[alvo]
        camada[..., 3][alvo] = 255


def cor_da_ferrugem(a, b, de=0.15, faixa=0.5):
    """A cor da ferrugem de cada texel: do laranja (FERRUGEM_CLARA) ao marrom (FERRUGEM_ESCURA) pelo acaso 'a', a variação pelo 'b'."""
    f = (de + faixa * a)[..., None]
    return np.clip(FERRUGEM_CLARA * (1 - f) + FERRUGEM_ESCURA * f + (b[..., None] - 0.5) * 20, 0, 255)


def emendas(c, P, Pu, regra):
    """As linhas das emendas das chapas (1 px): em volta, a cada 'passo_z' px do z da seção; ao longo, no meio das placas da volta
    com o k múltiplo de 'cada_placa' (com 30 placas, a cada 60 graus: a coroa, a quilha e, de cada lado, a linha de cima e a de
    baixo das janelas)."""
    em = np.mod(np.floor(P[..., 2] + 1e-6), regra.passo_z) == 0
    k = c.get("k")
    if k is not None and c.get("n_anel") and k % regra.cada_placa == 0:
        em |= np.abs(Pu[..., 0]) < 0.5
    return em


def volta_das_janelas_e_portas(P, arte, regra):
    """A volta das janelas da cabine (1 px por fora da moldura) e das linhas das portas (1 px de cada lado): onde a ferrugem começa."""
    x, y, z = P[..., 0], P[..., 1], P[..., 2]
    volta = np.zeros(P.shape[:2], bool)
    lateral = np.abs(x) > regra.lado
    dy = np.abs(y - arte.y_janela)
    for zc in arte.janelas:
        dz = np.abs(z - zc)
        volta |= lateral & (dz <= 4.0) & (dy <= 4.5) & ~((dz <= 3.0) & (dy <= 3.5))
    for (z0, z1, y0, y1, lado) in arte.portas + arte.contornos:
        _, larga = contorno(P, z0, z1, y0, y1, lado, grossura=1.6)
        _, linha = contorno(P, z0, z1, y0, y1, lado)
        volta |= larga & ~linha
    return volta


def escorridos_das_janelas(m, P, opaco, regra):
    """Os escorridos de SUJEIRA debaixo das janelas: um por janela e por lado, de 3 a 12 px, numa coluna sorteada perto do meio dela;
    o grau k tem os que o sorteio da janela deixa (GRAUS["janela"]). Devolve as máscaras das 3 camadas."""
    arte = m.arte
    masc = [np.zeros(P.shape[:2], bool) for _ in range(3)]
    x, y, z = P[..., 0], P[..., 1], P[..., 2]
    topo = arte.y_janela - 3.5
    for zc in arte.janelas:
        for lado in (-1, 1):
            r = np.random.default_rng(zlib.crc32(f"janela/{m.nome}/{zc:.1f}/{lado}".encode("utf-8")))
            dz, comp, v = float(r.uniform(-1.5, 1.5)), float(r.uniform(3, 12)), float(r.random())
            if v >= GRAUS["janela"][2]:
                continue
            alvo = opaco & (np.abs(z - zc - dz) < 0.55) & (y < topo) & (y > topo - comp) & (x * lado > regra.lado)
            for k in range(3):
                if v < GRAUS["janela"][k]:
                    masc[k] |= alvo
    return masc


def escorridos_de_ferrugem(m, P, opaco, regra):
    """Os escorridos de FERRUGEM do lado (as fontes da seção: preparar_desgaste): a cabeça (o ponto, 1 a 2 px) e o fio que desce dela
    (de 3 a 9 px). Devolve as máscaras das 3 camadas da cabeça e as do fio."""
    cabeca = [np.zeros(P.shape[:2], bool) for _ in range(3)]
    fio = [np.zeros(P.shape[:2], bool) for _ in range(3)]
    x, y, z = P[..., 0], P[..., 1], P[..., 2]
    quantas = [int(round(m._comprimento / 16 * GRAUS["escorrido"][k])) for k in range(3)]
    for i, (zf, yf, comp, lado) in enumerate(m._fontes[:quantas[2]]):
        coluna = opaco & (np.abs(z - zf) < 0.55) & (x * lado > regra.lado)
        if not coluna.any():
            continue
        ca = coluna & (np.abs(y - yf) < 1.0)
        fi = coluna & (y <= yf - 1.0) & (y > yf - 1.0 - comp)
        for k in range(3):
            if i < quantas[k]:
                cabeca[k] |= ca
                fio[k] |= fi
    return cabeca, fio


def perto_das_dobradicas(m, P, distancia=1.5):
    """Os pontos a até 'distancia' px da linha de alguma dobradiça da peça (o flap, o aileron, os lemes), no plano da peça (a
    espessura dela não conta: o eixo em que a dobradiça não anda, o y da asa ou o x da deriva)."""
    perto = np.zeros(P.shape[:2], bool)
    for h0, h1 in getattr(m, "_dobradicas", []):
        d = h1 - h0
        fora = 0 if abs(d[0]) < 1e-9 and abs(d[1]) > 1e-9 else 1
        q = P.copy()
        q[..., fora] = h0[fora]
        t = np.clip(((q - h0) @ d) / max(1e-9, float(d @ d)), 0, 1)
        perto |= np.linalg.norm(q - (h0 + t[..., None] * d), axis=-1) <= distancia
    return perto


def desgaste_do_parado(m, c, face, P, Pu, opaco, camadas, classe):
    """As marcas do avião PARADO nas camadas 1, 2 e 3 da ferrugem (pouca, média e muita; cada uma com as da de baixo: o mesmo acaso,
    a chance maior). Primeiro a sujeira (o pó, o óxido, as emendas, os escorridos das janelas, o óleo; a barriga suja onde a camada
    está vazia), depois a ferrugem por cima (os rebites, a volta das janelas e das portas, os pontos, as dobradiças, o aço, os
    escorridos de ferrugem) e, na 3, a fuligem atrás do motor."""
    regra = regra_de(m)
    arte = m.arte
    s = semente_de(m)
    up = para_cima(c, face)

    def acaso(sal):
        return acaso3d(P, s + sal)

    def cores(cor, var, sal):
        return np.clip(cor + (acaso(sal)[..., None] - 0.5) * 2 * var, 0, 255)

    sujeira = []    # (as máscaras das 3 camadas, a cor), na ordem do desenho
    ferrugem = []
    if up > 0.3:
        a = acaso(1)
        sujeira.append(([opaco & (a < GRAUS["poeira"][k] * up) for k in range(3)], cores(POEIRA, 6, 2)))
    if classe == "pele":
        # o óxido em manchinhas de 2 a 8 px (o ruído de 3 px acima do limiar), pontilhadas (3/4 dos texels); na deriva pintada, menos
        a = acaso(3)
        r = ruido3d(P, 3.0, s + 4)
        mais = 0.05 if m.papel == "deriva" else 0.0
        sujeira.append(([opaco & (r > GRAUS["oxido"][k] + mais) & (a < 0.75) for k in range(3)], cores(OXIDO, 6, 5)))
    em = np.zeros(P.shape[:2], bool)
    if classe == "casco":
        em = emendas(c, P, Pu, regra) & opaco
        if em.any():
            a = acaso(6)
            forte = 0.6 + 0.8 * ruido3d(P, 9.0, s + 7)
            sujeira.append(([em & (a < GRAUS["emenda"][k] * forte) for k in range(3)], cores(ENCARDIDO, 6, 8)))
        sujeira.append((escorridos_das_janelas(m, P, opaco, regra), cores(ENCARDIDO * 0.92, 6, 9)))
    if classe == "aco" and c.get("grupo", "").startswith("extra_trem"):
        a = acaso(10)
        sujeira.append(([opaco & (a < GRAUS["oleo"][k]) for k in range(3)], cores(OLEO, 6, 11)))
    marrom = cor_da_ferrugem(acaso(21), acaso(22))
    if classe == "casco":
        a = acaso(23)
        volta = volta_das_janelas_e_portas(P, arte, regra) & opaco
        for chave, alvo in (("rebite", em), ("moldura", volta), ("pinta", opaco)):
            if alvo.any():
                ferrugem.append(([alvo & (a < GRAUS[chave][k]) for k in range(3)], marrom))
        cabeca, fio = escorridos_de_ferrugem(m, P, opaco, regra)
        ferrugem.append((fio, cor_da_ferrugem(acaso(24), acaso(25), de=0.0, faixa=0.25)))
        ferrugem.append((cabeca, marrom))
    elif classe == "pele":
        a = acaso(23)
        dob = perto_das_dobradicas(m, P) & opaco
        if dob.any():
            ferrugem.append(([dob & (a < GRAUS["dobradica"][k]) for k in range(3)], marrom))
        ferrugem.append(([opaco & (a < GRAUS["pinta"][k] * 0.5) for k in range(3)], marrom))
    elif classe == "aco":
        a = acaso(26)
        junto = 0.5 + ruido3d(P, 2.0, s + 27)
        ferrugem.append(([opaco & (a < GRAUS["aco"][k] * junto) for k in range(3)], marrom))
    barriga = classe == "casco" and m.papel in PAPEIS_DA_BARRIGA
    if barriga:
        baixo = np.clip(-P[..., 1] / regra.raio, 0, 1)
        suja = np.clip(baixo ** 1.5 * (0.4 + ruido3d(P, 3.0, s + 31)) / 1.4, 0, 1)
        a_barriga = acaso(32)
        cor_barriga = cores(SUJEIRA, 8, 33)
    for k in range(3):
        alvo = camadas[k]
        for mascaras, cor in sujeira:
            pintar(alvo, mascaras[k], cor)
        if barriga and BARRIGA_SUJA[k] > 0:
            # a barriga suja: a densidade cresce para baixo e com a camada; só onde a camada está vazia. Só na fuselagem e na nacele (o
            # "baixo" é o do eixo delas; nas peças planas, a deriva ficava com a metade de baixo suja)
            pintar(alvo, opaco & (a_barriga < suja * BARRIGA_SUJA[k]) & (alvo[..., 3] == 0), cor_barriga)
        for mascaras, cor in ferrugem:
            pintar(alvo, mascaras[k], cor)
    if arte.fuligem is not None and c.get("pintavel"):
        # a fuligem atrás do motor (só a camada 3: a chance é a da ferrugem 3; a crítica, 18)
        pintar(camadas[2], arte.fuligem(P) & opaco & (acaso(41) < 0.75), cores(FULIGEM, 4, 42))


# a ferrugem nas marcas dos amassados do avião parado (o vinco, a mossa, a tinta raspada), por grau: a parte dos texels da marca. O
# amassados.marcar_dano dos carros põe 15, 40 e 70% (o vinco virava uma linha laranja); no avião, pontos (o desgaste refeito)
FERRUGEM_NA_MARCA = (0.05, 0.12, 0.25)


def marcas_do_amassado(m, P, opaco, camadas):
    """A ferrugem do parado nas marcas de um adesivo do amassado (as 3 camadas da região dele): a do amassados.marcar_dano sai, e
    ficam pontos (FERRUGEM_NA_MARCA), pelo mesmo acaso nas três."""
    s = semente_de(m)
    a = acaso3d(P, s + 71)
    cor = cor_da_ferrugem(acaso3d(P, s + 72), acaso3d(P, s + 73))
    for k in range(3):
        camadas[k][..., 3] = 0
        pintar(camadas[k], opaco & (a < FERRUGEM_NA_MARCA[k]), cor)


def camada_do_destroco(m, c, face, P, opaco, alvo, classe):
    """As marcas do DESTROÇO (a camada 4, ainda na resolução da pintura; o meia_resolucao reduz no fim): a corrosão pesada em manchas
    (a regra de antes do 08/10/2026: o ruído 3D, mais embaixo e no que olha para cima, com os escorridos debaixo das janelas), em
    tons de cinza (o L, de 0,3 a 1: o jogo tinge com a ferrugem ou com a fuligem). O aço, o metal à mostra e as marcas dos
    amassados com o limiar mais baixo (comem mais)."""
    regra = regra_de(m)
    s = semente_de(m)
    x, y, z = P[..., 0], P[..., 1], P[..., 2]
    baixo = np.clip(-y / regra.raio, 0, 1) if classe == "casco" else 0.0
    p = 0.62 * ruido3d(P, 8.0, s + 2) + 0.38 * ruido3d(P, 2.5, s + 3) + 0.20 * baixo ** 2 + 0.06 * para_cima(c, face)
    limiar = regra.limiar_do_destroco - (0.10 if classe in ("aco", "metal", "estrutura") else 0.0)
    marca = (p > limiar) & opaco
    if classe == "casco" and m.arte is not None and m.arte.janelas:
        escorrido = np.zeros(P.shape[:2], bool)
        y_j = m.arte.y_janela
        for zc in m.arte.janelas:
            r = np.random.default_rng(zlib.crc32(f"escorrido/{m.nome}/{zc:.1f}".encode("utf-8")))
            dz = float(r.uniform(-1.5, 1.5))
            comprimento = float(r.uniform(3, 14))
            escorrido |= (np.abs(z - zc - dz) < 0.55) & (y < y_j - 3.0) & (y > y_j - 3.0 - comprimento) & (np.abs(x) > regra.lado)
        marca |= escorrido & opaco & (acaso3d(P, s + 61) < 0.65)
    if not marca.any():
        return
    fundo = np.clip((p - limiar) / 0.25, 0, 1)
    v = np.round(np.clip(1.0 - 0.55 * fundo + (acaso3d(P, s + 62) - 0.5) * 0.14, 0.3, 1.0) * 255).astype(np.uint8)
    for i in range(3):
        alvo[..., i][marca] = v[marca]
    alvo[..., 3][marca] = 255


def meia_resolucao(camada, visivel):
    """A camada do destroço em MEIA RESOLUÇÃO (a metade da largura e da altura): o texel cobre 2 x 2 da pintura e só fica opaco onde
    os 4 são visíveis ('visivel': a pintura ou os detalhes; nada no furo da janela, nada fora da planta da asa) e 2 ou mais têm a
    marca; o L é a média dos marcados, nos três canais (o cinza que o jogo tinge). O reduzir de fator 2."""
    return reduzir(camada, visivel, 2, 2)


def reduzir(camada, visivel, fator, minimo):
    """A camada em tons de cinza REDUZIDA ('fator' vezes na largura e na altura): o texel cobre fator x fator da pintura e só fica
    opaco onde todos são visíveis ('visivel': a pintura ou os detalhes; nada no furo da janela, nada fora da planta da asa) e
    'minimo' ou mais têm a marca; o L é a média dos marcados, nos três canais (o cinza que o jogo tinge). A meia_resolucao é a de
    fator 2 (o destroço); a fuligem do queimado usa FULIGEM_FATOR."""
    H, W = camada.shape[:2]
    h, w = H // fator, W // fator
    vis = visivel[:fator * h, :fator * w].reshape(h, fator, w, fator).all(axis=(1, 3))
    marca = (camada[:fator * h, :fator * w, 3] > 0).reshape(h, fator, w, fator)
    n = marca.sum(axis=(1, 3))
    soma = (camada[:fator * h, :fator * w, 0].astype(float).reshape(h, fator, w, fator) * marca).sum(axis=(1, 3))
    ok = vis & (n >= minimo)
    val = np.clip(np.round(soma / np.maximum(n, 1)), 0, 255).astype(np.uint8)
    out = np.zeros((h, w, 4), np.uint8)
    for i in range(3):
        out[..., i] = np.where(ok, val, 0)
    out[..., 3] = np.where(ok, 255, 0)
    return out


def plumas(m, P, regra):
    """As PLUMAS de fumaça do queimado (0 a 1): uma por abertura (cada janela de cada lado, cada porta, cada contorno: a saída sobre
    a asa, a porta do porão), que SOBE da borda de cima dela e abre (0,45 px para cada lado a cada px de subida), mais forte perto
    da abertura; a altura (de 10 a 26 px) e a força (de 0,55 a 1) sorteadas por abertura, e FULIGEM_SEM_PLUMA delas sem a pluma
    (nada com cara de padrão). Todas as plumas da seção inclinam igual (o vento: até 0,3 px para o lado a cada px de subida)."""
    arte = m.arte
    d = np.zeros(P.shape[:2])
    if arte is None:
        return d
    x, y, z = P[..., 0], P[..., 1], P[..., 2]
    vento = float(np.random.default_rng(zlib.crc32(f"vento/{m.nome}".encode("utf-8"))).uniform(-0.3, 0.3))
    aberturas = [(zc - 2.0, zc + 2.0, arte.y_janela + 3.5, lado) for zc in arte.janelas for lado in (-1, 1)]
    aberturas += [(z0, z1, y1, lado) for (z0, z1, y0, y1, lado) in arte.portas + arte.contornos]
    for (za, zb, topo, lado) in aberturas:
        r = np.random.default_rng(zlib.crc32(f"pluma/{m.nome}/{za:.1f}/{topo:.1f}/{lado}".encode("utf-8")))
        sem, altura, forca = float(r.random()), float(r.uniform(10, 26)), float(r.uniform(0.55, 1.0))
        if sem < FULIGEM_SEM_PLUMA:
            continue
        t = y - topo
        perto = (x * lado > 0) & (t > -1.0) & (t < altura)
        if not perto.any():
            continue
        subida = np.maximum(t, 0.0)
        meio = (za + zb) / 2 + vento * subida
        meia = (zb - za) / 2 + 1.0 + 0.45 * subida
        lado_a_lado = np.clip(1 - np.abs(z - meio) / meia, 0, 1) ** 0.7
        d = np.maximum(d, np.where(perto, forca * lado_a_lado * np.clip(1 - subida / altura, 0, 1) ** 0.8, 0.0))
    return d


def fuligem(m, c, face, P, classe):
    """A DENSIDADE da fuligem do queimado (0 a 1) em cada ponto da face (o fogo sobe; proposta do agente), sem o grão (o L sai
    dela, liso; o grão entra só na borda, em camada_do_queimado):
    - no casco da fuselagem, do nariz e da cauda: a coroa (o alto da seção, o quadrado da altura, em manchas largas do ruído de
      20 px), as plumas das aberturas (plumas), a volta das janelas e das portas e a borda rasgada da ruptura (as placas com o
      rasgo, mais perto da ponta da seção);
    - no motor: a coroa da nacele, o escape (de trás para a frente) e o lugar da fuligem do parado (Arte.fuligem);
    - nas peças planas (as asas, o profundor, a deriva): perto da raiz (o fogo vem da fuselagem: a distância de verdade da raiz
      do avião, m.s_da_raiz mais o caminho na peça, contra o RegraDoDesgaste.alcance_da_fuligem; a asa de fora começa onde a de
      dentro acaba, sem um degrau na junta) e no que olha para cima (a deriva, de pé, sem esse termo);
    - o aço (o trem, o pilone) e as cavernas à mostra: muita;
    tudo vezes o PESO_DA_FULIGEM da seção. Nenhum termo de "baixo", nenhum escorrido para baixo."""
    regra = regra_de(m)
    s = semente_de(m)
    x, y, z = P[..., 0], P[..., 1], P[..., 2]
    dano = c.get("dano") or {}
    if m.papel in PAPEIS_DA_BARRIGA:
        raio = regra.raio_da_nacele if m.papel == "motor" else regra.raio
        alto = np.clip((y / raio + 0.15) / 1.15, 0, 1)
        d = alto ** 2 * (0.45 + 0.7 * ruido3d(P, 20.0, s + 81))
        if m.papel == "motor":
            escape = np.clip((z - 4.0) / 28.0, 0, 1) * (0.5 + 0.5 * ruido3d(P, 12.0, s + 82))
            d = np.maximum(d, 0.8 * escape)
            if m.arte is not None and m.arte.fuligem is not None:
                d = np.maximum(d, 0.9 * m.arte.fuligem(P))
        elif classe == "casco" and m.arte is not None:
            d = np.maximum(d, plumas(m, P, regra))
            d = np.maximum(d, 0.55 * volta_das_janelas_e_portas(P, m.arte, regra))
        if dano.get("rasgo") and getattr(m, "_z_casco", None):
            z0, z1 = m._z_casco
            ponta = np.minimum(np.abs(z - z0), np.abs(z1 - z))
            d = np.maximum(d, 0.9 * np.exp(-ponta / 6.0))
    else:
        # o caminho (px) da raiz da peça até o ponto: na asa e no profundor, ao longo da envergadura (a raiz em +x: painel_local); na
        # deriva, para cima
        cima = 1.0
        if m.papel == "deriva" and getattr(m, "planta_deriva", None):
            y0, y1 = m.planta_deriva[:2]
            caminho = y + (y1 - y0) / 2
        elif getattr(m, "planta", None):
            caminho = m.planta[0][0] - x
            cima = 0.35 + 0.65 * para_cima(c, face)
        else:
            caminho = np.zeros(P.shape[:2])
        perto = np.clip(1 - (getattr(m, "s_da_raiz", S_RAIZ) - S_RAIZ + caminho) / regra.alcance_da_fuligem, 0, 1)
        d = perto ** 2 * cima * (0.6 + 0.6 * ruido3d(P, 24.0, s + 83))
    if classe == "aco":
        d = np.maximum(d, 0.45 + 0.4 * ruido3d(P, 8.0, s + 84))
    if dano.get("caverna"):
        d = np.maximum(d, 0.55 + 0.45 * ruido3d(P, 8.0, s + 85))
    return d * PESO_DA_FULIGEM.get(m.papel, 0.6)


def camada_do_queimado(m, c, face, P, opaco, alvo, classe):
    """A FULIGEM do QUEIMADO (a camada 5, ainda na resolução da pintura; o reduzir leva a um quarto no fim): onde a densidade
    (fuligem) com o grão (o ruído de 5 px: a borda irregular; sem o acaso do texel, que o bloco de 4 x 4 apaga e que abria frestas
    nele) passa do FULIGEM_LIMIAR, em tons de cinza pela densidade lisa (o L de 0,92, a fuligem rala da borda, perto da cor
    queimada, a 0,34, a grossa do meio: o jogo tinge com a TINTA_DO_QUEIMADO; os blocos vizinhos ficam com tons vizinhos, sem o
    mosaico). A lona (o escorregador) não entra."""
    if classe not in ("casco", "pele", "aco", "metal"):
        return
    s = semente_de(m)
    d = fuligem(m, c, face, P, classe)
    grao = 0.8 + 0.4 * ruido3d(P, 5.0, s + 86)
    marca = (d * grao > FULIGEM_LIMIAR) & opaco
    if not marca.any():
        return
    grosso = np.clip((d - FULIGEM_LIMIAR) / 0.45, 0, 1)
    v = np.round(np.clip(0.92 - 0.58 * grosso, 0.3, 0.95) * 255).astype(np.uint8)
    for i in range(3):
        alvo[..., i][marca] = v[marca]
    alvo[..., 3][marca] = 255


def queimada(cor):
    """A cor desbotada pelo calor do queimado (a mesma conta do PinturasDeAviao.queimada: puxada QUEIMA para o CALOR); a prévia usa."""
    return tuple(int(math.floor(cor[i] + (CALOR[i] - cor[i]) * QUEIMA + 0.5)) for i in range(3))


def meia_escala(m):
    """A MEIA ESCALA (a crítica, 3: a textura das peças planas grandes): o modelo inteiro dividido por 2 (os cantos, os pivôs, as
    origens dos grupos; as medidas ímpares sobem para a inteira de cima: a peça cresce até 1 px no tamanho de verdade) e o jogo
    desenha x2 (TipoDeCarro.escala; o CarroRenderer). A textura é a do modelo: 8 texels por metro, 4 vezes menos memória. As
    caixas da colisão (m.caixas) e a planta ficam no tamanho de verdade; a arte (o pos_pintura) recebe o ponto x2."""
    m.escala = 2
    for c in m.cubos:
        tam = [c["ate"][i] - c["de"][i] for i in range(3)]
        novo = [math.ceil(t / 2 - 1e-6) for t in tam]
        meio = [(c["de"][i] + c["ate"][i]) / 4 for i in range(3)]
        c["de"] = [round(meio[i] - novo[i] / 2, 3) for i in range(3)]
        c["ate"] = [c["de"][i] + novo[i] for i in range(3)]
        if c.get("pivo"):
            c["pivo"] = [round(v / 2, 4) for v in c["pivo"]]
        if c.get("arte"):
            c["arte"] = (c["arte"][0], [v / 2 for v in c["arte"][1]])
        if c.get("desloc"):
            c["desloc"] = [v / 2 for v in c["desloc"]]
        if c.get("fonte"):
            f = c["fonte"]
            fm = [(f["de"][i] + f["ate"][i]) / 4 for i in range(3)]
            ft = [math.ceil((f["ate"][i] - f["de"][i]) / 2 - 1e-6) for i in range(3)]
            c["fonte"] = dict(f, de=[fm[i] - ft[i] / 2 for i in range(3)], ate=[fm[i] + ft[i] / 2 for i in range(3)])
        if c.get("dobradica"):
            c["dobradica"] = [[v / 2 for v in q] for q in c["dobradica"]]
    for g in list(m.grupos):
        m.grupos[g] = tuple(v / 2 for v in m.grupos[g])


def preparar(m, papel):
    """As chaves de todo tipo de avião (o começo do arquivo)."""
    m.aviao = True
    m.altura_livre = True
    m.detalhe_unico = True
    m.corte_local = True
    m.cortes_da_ponta = False
    m.papel = papel
    m.formas_zonas = am.FORMAS_AVIAO[papel]
    m.permitidas = am.FORMAS_AVIAO[papel]
    m.forma_propria = forma_propria
    m.pos_pintura = pos_pintura
    m.escala = 1
    if papel in ("asa_int", "asa_ext", "profundor", "deriva"):
        m.antes_de_empacotar = meia_escala
    m.arte = Arte()
    m.amassa = True
    return m


# ================================================================================================= o casco e as peças


def zona_do_casco(k, z0, z1, frente, tras, n=N):
    """A zona do pedaço da placa k (de z0 a z1, no z da seção): a ponta da frente e a de trás (a ruptura), o teto (a coroa,
    |ângulo| até 36 graus), os lados e a barriga (sem zona)."""
    if frente is not None and z1 <= frente + 1e-6:
        return "frente"
    if tras is not None and z0 >= tras - 1e-6:
        return "traseira"
    ang = (k * 360.0 / n) % 360
    if ang <= 36 or ang >= 324:
        return "teto"
    if 36 < ang < 144:
        return "lado_d"
    if 216 < ang < 324:
        return "lado_e"
    return None


def vidros(m, pecas):
    """O VIDRO das janelas: para cada pedaço do casco com janela, um plano no meio da grossura da placa (a mesma rotação), nos
    dois grupos do vidro (o jogo mostra o "vidro_inteiro" ou o "vidro_trincado" pela ficha; sem vidro, nenhum)."""
    for g in ("vidro_inteiro", "vidro_trincado"):
        if g not in m.grupos:
            m.grupo(g, (0, 0, 0))
    for c in pecas:
        if c.get("dentro"):
            continue
        P, _ = pontos_da_face(c, "c")
        furo, _ = m.arte.furo(P)
        if not furo.any():
            continue
        for g, mat in (("vidro_inteiro", "vidro"), ("vidro_trincado", "vidro_trincado")):
            v = copy.deepcopy(c)
            v["nome"] = f"{c['nome']}_{g}"
            meio = (c["de"][1] + c["ate"][1]) / 2
            v["de"][1] = v["ate"][1] = round(meio, 4)
            v["faces"] = {f: "nada" for f in "nslocb"}
            v["faces"]["c"] = mat
            v["grupo"] = g
            v.pop("casco", None)
            v.pop("fonte", None)
            v["vidro_de"] = True
            v.pop("uv_chave", None)
            v["base_nome"] = c.get("base_nome", c["nome"])
            m.cubos.append(v)


def cinta(m, z, ca=0.0, r=R, nome="cinta", lado="tras"):
    """A CINTA de emenda da junta z: um anel de placas DENTRO do casco (a face de fora CINTA_FUNDO, 1,5 px, abaixo da pele; 1 px de
    grossura: a face de dentro, que não se desenha, fica 0,5 px para dentro da casca; 4 px de largo, metade de cada lado da
    junta), pintado como o casco, que só se vê pela fresta da junta (o arredondamento da posição das seções, até 0,004 px). A
    precisão da profundidade do jogo, ~z²/(0,05·2^24), é 1,25 px a 256 blocos (a crítica, 13): com 1,5 px de fundo, a pele fica
    na frente até ~280 blocos, e a cinta nunca pisca por cima dela. A face de fora fica acima da face de dentro da casca (29,5
    px do eixo): de dentro da cabine, a parede a esconde. Não é um detalhe em todo avião (a crítica, 18: de fora não se vê). O
    acessório "cinta_<lado>"; a montagem liga um por junta (a do tonel virado também). As placas dividem uma caixa de UV (por
    isso sem a pintura 2: pela fresta, a cor do casco)."""
    g = f"extra_cinta_{lado}"
    m.grupo(g, (0, 0, 0))
    for c in anel(m, f"{nome}_{lado}_", z - 2, z + 2, r - CINTA_FUNDO, r - CINTA_FUNDO, ca, ca, n=N, fora="casco", dentro="nada", espessura=1,
                  grupo_de=lambda k, a, b, g=g: g, uv=f"cinta/{g}"):
        c.pop("casco", None)
        c.pop("fonte", None)
        c["pintavel"] = False


def piso(m, z0, z1, nome="piso"):
    """O piso da cabine (na soleira), visto pelas janelas, pelas portas e pela ponta rasgada: faixas de 8 px de comprido que
    dividem a caixa de UV (a cor é lisa)."""
    meia = math.floor(math.sqrt((R - T) ** 2 - SOLEIRA ** 2)) - 1
    z = z0
    i = 0
    while z < z1 - 1e-6:
        passo = min(8, z1 - z)
        peca(m, f"{nome}_{i}", (0, SOLEIRA, z + passo / 2), (2 * meia, 0, passo), None, {"c": "interior_aviao"}, uv=f"piso/{passo}")
        z += passo
        i += 1


def poltronas(m, z0, z1, nome="poltrona"):
    """As fileiras de poltronas (3 + 3), só de perto: o grupo "perto_poltronas" some a mais de 48 m (CarroRenderer)."""
    m.grupo("perto_poltronas", (0, 0, 0))
    z = z0 + 4
    i = 0
    while z + 9 <= z1 - 2:
        for lado, x in (("e", -17), ("d", 17)):
            peca(m, f"{nome}_{i}{lado}", (x, SOLEIRA + 3, z + 2.5), (20, 6, 5), None, {f: "assento" for f in "nslocb" if f != "b"},
                 "perto_poltronas", uv="poltrona/assento")
            peca(m, f"{nome}_encosto_{i}{lado}", (x, SOLEIRA + 9, z + 6), (20, 6, 2), None, {f: "assento" for f in "nslocb" if f != "b"},
                 "perto_poltronas", uv="poltrona/encosto")
        z += 13
        i += 1


def roda_de_aviao(m, nome, centro, raio, largura, grupo_pneu, grupo_aro):
    """Uma roda (o pneu e, à parte, o aro: a roda sem o pneu, 1,5 px menor; o jogo mostra um ou o outro pelas rodas da ficha)."""
    x, y, z = centro
    peca(m, f"{nome}_pneu", (x, y, z), (largura, 2 * raio, 2 * raio), None, {"n": "pneu", "s": "pneu", "c": "pneu", "b": "pneu", "l": "roda",
                                                                          "o": "roda"}, grupo_pneu, uv=f"roda{raio}/pneu")
    r = raio - 1.5
    peca(m, f"{nome}_aro", (x, y, z), (largura - 1, 2 * r, 2 * r), None, {"n": "aro", "s": "aro", "c": "aro", "b": "aro", "l": "aro_lado",
                                                                           "o": "aro_lado"}, grupo_aro, uv=f"roda{raio}/aro")


def grupos_do_carro(m):
    """Os grupos que o jogo procura nos carros e o avião não tem (o MdC também aceita a falta deles: a crítica, 1)."""
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas", "rodas", "aros")


# ============================================================================================================== o nariz

# o perfil do nariz (a distância da ponta, o raio de fora, o centro do eixo; px): o radome desce ~0,56 m (o nariz do Airbus)
PERFIL_NARIZ = ((0, 2.0, -9.0), (3, 7.0, -8.5), (9, 13.0, -7.0), (17, 18.5, -5.2), (27, 23.5, -3.4), (39, 27.5, -1.9), (53, 30.3, -0.8),
                (67, 31.3, -0.2), (80, R, 0.0))
# os vidros da cabine: (de, até) da ponta e (de, até) do ângulo (graus a partir do alto, + à direita)
CABINE = ((28, 37, 2, 26), (28, 37, -26, -2), (33, 41, 30, 52), (33, 41, -52, -30), (42, 49, 46, 64), (42, 49, -64, -46))


def cabine_furo(P, z_ponta):
    """Os vidros da cabine no nariz (a máscara do furo)."""
    d = P[..., 2] - z_ponta
    cy = np.interp(d, [p[0] for p in PERFIL_NARIZ], [p[2] for p in PERFIL_NARIZ])
    ang = np.degrees(np.arctan2(P[..., 0], P[..., 1] - cy))
    f = np.zeros(P.shape[:2], bool)
    for d0, d1, a0, a1 in CABINE:
        f |= (d >= d0) & (d <= d1) & (ang >= a0) & (ang <= a1)
    return f


def cabine_moldura(P, z_ponta):
    d = P[..., 2] - z_ponta
    cy = np.interp(d, [p[0] for p in PERFIL_NARIZ], [p[2] for p in PERFIL_NARIZ])
    ang = np.degrees(np.arctan2(P[..., 0], P[..., 1] - cy))
    mo = np.zeros(P.shape[:2], bool)
    for d0, d1, a0, a1 in CABINE:
        mo |= (d >= d0 - 1.2) & (d <= d1 + 1.2) & (ang >= a0 - 3) & (ang <= a1 + 3)
    return mo


def nariz(nome):
    """O NARIZ (7,0 m): o radome, a cabine com os vidros, o anel reto de trás com as portas 1E e 1D (abrem: os grupos
    "porta_esquerda" e "porta_direita", a dobradiça na frente), o trem do nariz (acessório "trem", e o quebrado), o escorregador
    (acessório) e a cinta de trás. A origem: o eixo, no meio do comprimento."""
    m = gc.Modelo(nome, lado=512)
    preparar(m, "nariz")
    zp = -L_NARIZ / 2            # a ponta
    zt = L_NARIZ / 2             # a junta de trás
    a = m.arte
    porta = (zp + 89, zp + 102, SOLEIRA, SOLEIRA + 30)
    a.portas = [porta + (-1,), porta + (1,)]
    a.janelas = [zp + 107.5]
    a.furos = [lambda P: cabine_furo(P, zp)]
    a.molduras = [lambda P: cabine_moldura(P, zp)]
    a.padroes = padroes_do_casco(zp + 45)
    cascos = []
    # o radome e o cone (sem cortes; a frente é a zona do radome)
    perfil = subdividir(PERFIL_NARIZ)
    for i in range(len(perfil) - 1):
        d0, r0, c0 = perfil[i]
        d1, r1, c1 = perfil[i + 1]
        n = 15 if max(r0, r1) < 14 else N
        zona = (lambda k, z0, z1, d1=d1: "frente" if d1 <= 53 else ("teto" if (k * 360.0 / N) % 360 <= 36 or (k * 360.0 / N) % 360 >= 324 else None))
        cascos += anel(m, f"cone{i}_", zp + d0, zp + d1, r0, r1, c0, c1, n=n, zona_de=lambda k, z0, z1, f=zona: f(k, z0, z1),
                       ancora="b")
    # a tampa da ponta do radome
    peca(m, "radome_ponta", (0, PERFIL_NARIZ[0][2], zp + 0.5), (4, 4, 1), None, {"n": "casco"}, zona="frente", pintavel=True)
    # o anel reto: cortado nas portas (89 e 102 da ponta), no 104 (a ponta de trás, a ruptura: 8 px por causa da porta)
    # (começa 1 px dentro do cone: cobre a fresta da junta do cone com o anel reto)
    d0 = 79
    cortes = faixas_de_z(L_NARIZ - d0, [89 - d0, 102 - d0, 104 - d0])
    porta_k = {k for k in range(N) if 252 - 1 <= k * 12 <= 312 + 1 or 48 - 1 <= k * 12 <= 108 + 1}

    def grupo(k, z0, z1):
        return "carro"

    def zona(k, z0, z1):
        return zona_do_casco(k, z0, z1, None, zt - 8)

    feitas = anel(m, "reto_", zp + d0, zt, R, R, 0, 0, cortes=cortes, grupo_de=grupo, zona_de=zona, ancora="b")
    for c in feitas:
        z_meio = (c["de"][2] + c["ate"][2]) / 2
        if c["k"] in porta_k and zp + 89 <= z_meio <= zp + 102:
            # o pedaço do vão da porta: vira a porta (o que fica fora do vão continua no casco, com o furo)
            lado = -1 if c["k"] * 12 > 180 else 1
            P, _ = pontos_da_face(c, "c")
            dentro, _ = contorno(P, porta[0], porta[1], porta[2], porta[3], lado)
            if dentro.any():
                p = copy.deepcopy(c)
                p["nome"] = c["nome"] + "_porta"
                p["grupo"] = "porta_esquerda" if lado < 0 else "porta_direita"
                p["porta"] = porta + (lado,)
                p["zona"] = None
                m.cubos.append(p)
                cascos.append(p)
            if dentro.all():
                m.cubos.remove(c)
                continue
            c["em_volta_da_porta"] = True
        cascos.append(c)
    xm = math.sqrt(R ** 2 - (SOLEIRA + 15) ** 2)
    m.grupo("porta_esquerda", (-xm, SOLEIRA + 15, zp + 89))
    m.grupo("porta_direita", (xm, SOLEIRA + 15, zp + 89))
    for c in cascos:
        c["pintavel"] = True
    vidros(m, [c for c in cascos if c in m.cubos])
    piso(m, zp + 40, zt)
    poltronas(m, zp + 104, zt)
    # a parede da cabine (a divisória atrás dos pilotos) e o painel: o escuro que se vê pelo vidro
    peca(m, "divisoria", (0, SOLEIRA + 14, zp + 56), (40, 28, 0), None, {"n": "interior_aviao"})
    peca(m, "painel", (0, SOLEIRA + 8, zp + 33), (24, 6, 4), None, {"c": "interior_aviao", "n": "interior_aviao", "s": "interior_aviao"})
    cinta(m, zt, lado="tras")
    trem_do_nariz(m, zp + D_TREM_NARIZ)
    escorregador(m, porta)
    grupos_do_carro(m)
    m.caixas = (caixas_do_cone(PERFIL_NARIZ, zp, zt) + [nucleo()] + caixas_do_trem_do_nariz(zp + D_TREM_NARIZ)
                + [caixa_do_grupo(m, "extra_trem_quebrado", "trem_quebrado")])
    return m


def trem_do_nariz(m, z):
    """O trem do nariz (o acessório "trem": a perna e as duas rodas, com os pneus e os aros nos grupos "rodas_n" e "aros_n", que
    o jogo mostra pelas rodas da ficha) e o QUEBRADO (o acessório "trem_quebrado": a perna dobrada para trás, deitada debaixo do
    nariz; a cena põe o nariz no chão)."""
    chao = -Y_EIXO
    m.grupo("extra_trem", (0, 0, z))
    m.grupo("rodas_n", (0, 0, z), pai="extra_trem")
    m.grupo("aros_n", (0, 0, z), pai="extra_trem", oculto=True)
    peca(m, "perna_n", (0, (chao + RAIO_NARIZ + (-R + 4)) / 2, z), (3, int(round((-R + 4) - (chao + RAIO_NARIZ))), 3), None,
         {f: "aluminio" for f in "nslocb"}, "extra_trem")
    for lado, x in (("e", -4.5), ("d", 4.5)):
        roda_de_aviao(m, f"roda_n{lado}", (x, chao + RAIO_NARIZ, z), RAIO_NARIZ, 4, "rodas_n", "aros_n")
    # o quebrado: a perna deitada para trás e as rodas tortas debaixo do nariz
    m.grupo("extra_trem_quebrado", (0, 0, z))
    Rq = rot_x(math.radians(-72))
    peca(m, "perna_nq", (0, -R - 1.5, z + 9), (3, 22, 3), Rq, {f: "aluminio" for f in "nslocb"}, "extra_trem_quebrado")
    for lado, x in (("e", -4.5), ("d", 4.5)):
        peca(m, f"roda_nq{lado}", (x, -R - 4, z + 19), (4, 12, 12), rot_x(math.radians(-20)),
             {"n": "pneu", "s": "pneu", "c": "pneu", "b": "pneu", "l": "roda", "o": "roda"}, "extra_trem_quebrado", uv="roda6q/pneu")


def caixas_do_trem_do_nariz(z):
    chao = -Y_EIXO
    return [[-7, chao, z - 6, 7, chao + 12, z + 6, "trem"]]


def caixa_do_grupo(m, grupo, acessorio, y_max=None):
    """A CAIXA da colisão de um acessório pelo desenho dele: os cantos girados dos cubos do grupo, arredondados para fora (px, o
    espaço da seção); 'y_max' corta o topo (o que entra na asa vizinha fica fora: as caixas de seções vizinhas não se cruzam).
    ⛑ 08/10/2026, a revisão do M4A2a: o trem quebrado não tinha caixa, e a pose pelos 3 apoios (que confere as caixas)
    enterrava as rodas e a perna dele."""
    pts = []
    for c in m.cubos:
        if c["grupo"] != grupo or c["de"] == c["ate"]:
            continue
        Rm = matriz(c.get("rot"))
        pv = c.get("pivo") or [0, 0, 0]
        for i in range(8):
            p = np.array([c["ate"][k] if (i >> k) & 1 else c["de"][k] for k in range(3)], float) - np.asarray(pv, float)
            pts.append(np.asarray(pv, float) + Rm @ p)
    lo = [math.floor(min(p[k] for p in pts) + 1e-6) for k in range(3)]
    hi = [math.ceil(max(p[k] for p in pts) - 1e-6) for k in range(3)]
    if y_max is not None:
        hi[1] = min(hi[1], y_max)
    return lo + hi + [acessorio]


def escorregador(m, porta):
    """O escorregador murcho (o acessório "escorregador"), pendurado da soleira da porta 1E até o chão: a lona amarela
    desbotada, em dois planos tortos."""
    m.grupo("extra_escorregador", (0, 0, 0))
    z0, z1, y0, _ = porta
    x = -R - 1
    Rm = rot_z(math.radians(-25))
    peca(m, "escorregador_0", (x - 6, y0 - 10, (z0 + z1) / 2 + 2), (2, 22, 12), Rm, {"o": "cor:B8963E", "l": "cor:9A7A34", "c": "cor:B8963E"},
         "extra_escorregador")
    Rm2 = rot_z(math.radians(-62))
    peca(m, "escorregador_1", (x - 22, -Y_EIXO + 9, (z0 + z1) / 2 + 4), (2, 26, 14), Rm2, {"o": "cor:B8963E", "l": "cor:9A7A34", "c": "cor:B8963E"},
         "extra_escorregador")


def nucleo():
    """O NÚCLEO da colisão (a crítica, 5): um cubo de 1 m em volta da origem, em toda seção. Qualquer reta de pé a até 0,5 do
    meio o corta, e por mais de 0,55 bloco: a coluna do meio sempre tem uma célula, em qualquer pose (o temMeio)."""
    return [-8, -8, -8, 8, 8, 8]


def caixas_do_cilindro(z0, z1, cy=0.0, r=R):
    """As caixas da colisão de um pedaço reto do casco (três, em cruz: o círculo por fora, com sobra nos ombros)."""
    return [[-r, cy - 12, z0, r, cy + 12, z1], [-27 * r / R, cy - 23 * r / R, z0, 27 * r / R, cy + 23 * r / R, z1],
            [-16 * r / R, cy - r, z0, 16 * r / R, cy + r, z1]]


def caixas_do_cone(perfil, z_inicio, z_fim, passo=16):
    """As caixas de um cone (o nariz, a cauda): a cada 'passo' px, as três do cilindro com o maior raio do trecho e o centro
    do meio."""
    caixas = []
    ds = [p[0] for p in perfil]
    total = z_fim - z_inicio
    z = 0
    while z < total - 1e-6:
        z1 = min(total, z + passo)
        amostras = np.linspace(z, z1, 9)
        rr = np.interp(amostras, ds, [p[1] for p in perfil], right=perfil[-1][1])
        cc = np.interp(amostras, ds, [p[2] for p in perfil], right=perfil[-1][2])
        r = float(np.max(rr))
        lo = float(np.min(cc - rr))
        hi = float(np.max(cc + rr))
        cy = (lo + hi) / 2
        rr2 = (hi - lo) / 2
        if r < 6:
            caixas.append([-max(r, 4.5), cy - max(rr2, 4.5), z_inicio + z, max(r, 4.5), cy + max(rr2, 4.5), z_inicio + z1])
        else:
            for k in caixas_do_cilindro(z_inicio + z, z_inicio + z1, cy, r):
                k[1] = max(k[1], lo)
                k[4] = min(k[4], hi)
                caixas.append(k)
        z = z1
    return caixas


# ============================================================================================================== os tonéis


def padroes_do_casco(z_min=None):
    """As VARIANTES da pintura 2 do casco (o plano, 3.3: a faixa das janelas, a dupla abaixo das janelas, a baixa larga com a
    barriga), pelo y do ponto (do eixo); no nariz, as faixas só atrás da cabine (z_min)."""
    def atras(P):
        return np.ones(P.shape[:2], bool) if z_min is None else P[..., 2] >= z_min
    return [lambda P: atras(P) & (P[..., 1] >= 4.5) & (P[..., 1] <= 15.5) & (np.abs(P[..., 0]) > 4),
            lambda P: P[..., 1] <= 1.5]


def tonel(nome, variante="a"):
    """O TONEL (5,9 m): o pedaço reto da fuselagem, de 1 a 3 por avião (o comprimento). Duas variantes (a crítica, 12), "a" e
    "b": as janelas cegas em lugares diferentes, a porta do porão só na "b" (a linha, do lado direito), e outra semente de
    ferrugem e de pintura (o nome). A montagem ainda gira o tonel 180 graus em parte das vezes (ele é simétrico)."""
    m = gc.Modelo(nome, lado=512)
    preparar(m, "fuselagem")
    z0, z1 = -L_TONEL / 2, L_TONEL / 2
    a = m.arte
    centros = [-40 + 8 * i for i in range(11)]
    cegas = (1, 7) if variante == "a" else (4, 9)
    a.janelas = [z for i, z in enumerate(centros) if i not in cegas]
    if variante == "b":
        a.contornos = [(z0 + 30, z0 + 52, -26.0, -10.0, 1)]
    a.padroes = padroes_do_casco()
    cortes = faixas_de_z(L_TONEL, [PONTA, L_TONEL - PONTA])
    pecas = anel(m, "placa_", z0, z1, R, R, 0, 0, cortes=cortes, zona_de=lambda k, za, zb: zona_do_casco(k, za, zb, z0 + PONTA, z1 - PONTA))
    for c in pecas:
        c["pintavel"] = True
    vidros(m, pecas)
    piso(m, z0, z1)
    poltronas(m, z0, z1)
    cinta(m, z0, lado="frente")
    cinta(m, z1, lado="tras")
    if variante == "b":
        # a antena de cima (só na "b": nada com cara de padrão)
        peca(m, "antena", (0, R + 3, 10), (1, 6, 8), rot_x(math.radians(-14)), {f: "aluminio" for f in "nslocb" if f != "b"}, zona="teto")
    grupos_do_carro(m)
    m.caixas = caixas_do_cilindro(z0, z1) + [nucleo()]
    return m


def tonel_asa(nome):
    """O TONEL DA ASA (6,0 m): o tonel reto com a carenagem da barriga (a raiz da asa entra nela), as duas saídas de emergência
    sobre a asa de cada lado (a linha), o trem principal (os acessórios "trem_e" e "trem_d": a perna e as duas rodas de cada
    lado, os pneus e os aros nos grupos "rodas_e/_d" e "aros_e/_d"; e o quebrado de cada lado) e as cintas. É a seção "chefe":
    a origem dela é o meio do avião (z = 0)."""
    m = gc.Modelo(nome, lado=512)
    preparar(m, "fuselagem")
    z0, z1 = -L_TONEL_ASA / 2, L_TONEL_ASA / 2
    a = m.arte
    saidas = (-12.0, 4.0)
    a.janelas = [-40 + 8 * i for i in range(11) if not any(abs(-40 + 8 * i - s) < 4 for s in saidas)] + [z + 1 for z in saidas]
    a.contornos = [(s - 2.5, s + 4.5, SOLEIRA + 3, SOLEIRA + 21, lado) for s in saidas for lado in (-1, 1)]
    a.padroes = padroes_do_casco()
    cortes = faixas_de_z(L_TONEL_ASA, [PONTA, L_TONEL_ASA - PONTA])
    pecas = anel(m, "placa_", z0, z1, R, R, 0, 0, cortes=cortes, zona_de=lambda k, za, zb: zona_do_casco(k, za, zb, z0 + PONTA, z1 - PONTA))
    for c in pecas:
        c["pintavel"] = True
    vidros(m, pecas)
    piso(m, z0, z1)
    poltronas(m, z0, z1)
    cinta(m, z0, lado="frente")
    cinta(m, z1, lado="tras")
    # a carenagem da barriga (a raiz da asa entra nela)
    peca(m, "carenagem", (0, -24, 2), (76, 20, 84), None, {"b": "casco", "l": "casco", "o": "casco", "n": "casco", "s": "casco"},
         pintavel=True, face_pintavel="b")
    trem_principal(m)
    grupos_do_carro(m)
    m.caixas = (caixas_do_cilindro(z0, z1) + [[-38, -34, -40, 38, -14, 44], nucleo()] + caixas_do_trem_principal()
                + [caixa_do_grupo(m, f"extra_trem_quebrado_{lado}", f"trem_quebrado_{lado}", TOPO_DO_TREM_QUEBRADO) for lado in ("e", "d")])
    return m


def trem_principal(m):
    chao = -Y_EIXO
    y_eixo = chao + RAIO_PRINCIPAL
    topo = -22
    for lado, s in (("e", -1), ("d", 1)):
        g = f"extra_trem_{lado}"
        m.grupo(g, (s * X_PRINCIPAL, 0, Z_PRINCIPAL))
        m.grupo(f"rodas_{lado}", (0, 0, 0), pai=g)
        m.grupo(f"aros_{lado}", (0, 0, 0), pai=g, oculto=True)
        peca(m, f"perna_{lado}", (s * X_PRINCIPAL, (y_eixo + topo) / 2, Z_PRINCIPAL), (4, int(topo - y_eixo), 4), None,
             {f: "aluminio" for f in "nslocb"}, g, uv="trem/perna")
        peca(m, f"eixo_{lado}", (s * X_PRINCIPAL, y_eixo, Z_PRINCIPAL), (14, 2, 2), None, {f: "aluminio" for f in "nslocb"}, g, uv="trem/eixo")
        for j, dx in enumerate((-5, 5)):
            roda_de_aviao(m, f"roda_{lado}{j}", (s * X_PRINCIPAL + dx, y_eixo, Z_PRINCIPAL), RAIO_PRINCIPAL, 6, f"rodas_{lado}", f"aros_{lado}")
        # o quebrado: o toco da perna e a perna dobrada para trás, pendurada nele (presa à seção: a ponta dela fica ~0,9 m acima do
        # chão do D0, acima do fundo da nacele; ⛑ 08/10/2026, a revisão do M4A2a: a perna ficava deitada no chão do D0, e o avião
        # que desce sobre a nacele, ou a seção solta e girada, a enterrava ou a deixava no ar)
        gq = f"extra_trem_quebrado_{lado}"
        m.grupo(gq, (s * X_PRINCIPAL, 0, Z_PRINCIPAL))
        a_toco = math.radians(s * 18)
        peca(m, f"toco_{lado}", (s * X_PRINCIPAL, topo - 5, Z_PRINCIPAL), (4, 10, 4), rot_z(a_toco), {f: "aluminio" for f in "nslocb"},
             gq, uv="trem/toco")
        # o pé do toco (o eixo do toco é o y dele girado em z) e a perna a 55 graus para trás a partir dele
        pe = (s * X_PRINCIPAL + 5 * math.sin(a_toco), topo - 5 - 5 * math.cos(a_toco), Z_PRINCIPAL)
        a_perna = math.radians(PERNA_CAIDA)
        meio = (pe[0], pe[1] - 12 * math.cos(a_perna), pe[2] + 12 * math.sin(a_perna))
        peca(m, f"perna_caida_{lado}", meio, (4, 24, 4), rot_x(-a_perna), {f: "aluminio" for f in "nslocb"}, gq, uv="trem/caida")


# a perna quebrada do trem principal: o ângulo para trás a partir do pé do toco (graus; proposta do agente)
PERNA_CAIDA = 55.0


def caixas_do_trem_principal():
    chao = -Y_EIXO
    return [[-X_PRINCIPAL - 8, chao, Z_PRINCIPAL - 9, -X_PRINCIPAL + 8, chao + 18, Z_PRINCIPAL + 9, "trem_e"],
            [X_PRINCIPAL - 8, chao, Z_PRINCIPAL - 9, X_PRINCIPAL + 8, chao + 18, Z_PRINCIPAL + 9, "trem_d"]]


# o topo da caixa do trem quebrado (px, do eixo): 2 px abaixo do fundo da caixa da asa de dentro em cima dele (o toco que entra
# na asa fica fora da caixa: as caixas de seções vizinhas não se cruzam)
TOPO_DO_TREM_QUEBRADO = -24


# ============================================================================================================== a cauda

# o perfil da cauda (a distância da junta da frente, o raio de fora, o centro do eixo): a barriga sobe (o "upsweep")
PERFIL_CAUDA = ((0, R, 0.0), (40, R, 0.0), (80, 29.0, 2.0), (115, 23.5, 7.0), (145, 17.5, 11.5), (170, 12.0, 15.0), (190, 7.0, 18.0),
                (201, 4.0, 19.5))


def cauda(nome):
    """A CAUDA (12,8 m): o anel reto com as portas de trás (a linha, dos dois lados: não abrem nesta parte) e as últimas
    janelas, o cone que sobe, o fim (a saída da unidade auxiliar) e a cinta da frente. A deriva e os profundores são seções à
    parte."""
    m = gc.Modelo(nome, lado=512)
    preparar(m, "cauda")
    zj = -L_CAUDA / 2
    a = m.arte
    a.janelas = [zj + d for d in (6, 36, 44, 52, 60)]
    a.contornos = [(zj + 16, zj + 29, SOLEIRA, SOLEIRA + 30, -1), (zj + 16, zj + 29, SOLEIRA, SOLEIRA + 30, 1)]
    a.padroes = padroes_do_casco()
    pecas = []
    perfil = [PERFIL_CAUDA[0]] + subdividir(PERFIL_CAUDA[1:])
    for i in range(len(perfil) - 1):
        d0, r0, c0 = perfil[i]
        d1, r1, c1 = perfil[i + 1]
        n = 15 if max(r0, r1) < 14 else N
        if i == 0:
            # o anel reto vai 1 px para dentro do cone (cobre a fresta da junta)
            d1 = d1 + 1
            cortes = faixas_de_z(d1 - d0, [PONTA, 16, 29])

            def zona(k, za, zb):
                return zona_do_casco(k, za, zb, zj + PONTA, None)
            feitas = anel(m, f"cone{i}_", zj + d0, zj + d1, r0, r1, c0, c1, n=n, cortes=cortes, zona_de=zona, ancora="a")
        else:
            def zona(k, za, zb, d1=d1, n=n):
                if d1 > 150:
                    return "traseira"
                ang = (k * 360.0 / n) % 360
                return "lado_d" if 36 < ang < 144 else "lado_e" if 216 < ang < 324 else None
            feitas = anel(m, f"cone{i}_", zj + d0, zj + d1, r0, r1, c0, c1, n=n, zona_de=zona, ancora="a")
        pecas += feitas
    for c in pecas:
        c["pintavel"] = True
    peca(m, "apu", (0, PERFIL_CAUDA[-1][2], zj + 202), (6, 6, 2), None, {"s": "escape", "c": "escape", "b": "escape", "l": "escape", "o": "escape"},
         zona="traseira")
    vidros(m, pecas)
    piso(m, zj, zj + 70)
    poltronas(m, zj + 30, zj + 70)
    peca(m, "antepara", (0, 0, zj + 72), (52, 52, 0), None, {"n": "interior_aviao"})
    cinta(m, zj, lado="frente")
    grupos_do_carro(m)
    m.caixas = caixas_do_cone(PERFIL_CAUDA, zj, L_CAUDA / 2) + [nucleo()]
    return m


# ===================================================================================================== as peças planas


def recorte_planta(le, te, folga_le=2.0, folga_te=0.0, s_de=None):
    """O recorte de uma pele: o ponto (x da peça, z) dentro da planta, entre o bordo de ataque (+ folga, debaixo da barra) e o
    de fuga. 'le' e 'te': funções do x local."""
    def dentro(P, Pu):
        x, z = P[..., 0], P[..., 2]
        return (z >= le(x) + folga_le) & (z <= te(x) - folga_te)
    return dentro


class Painel:
    """A planta de um painel de asa (ou de profundor), no espaço da peça (a da asa ESQUERDA: a raiz em +x, a ponta em -x; o
    plano da corda em y = 0): a raiz e a ponta (x), o bordo de ataque e o de fuga em cada uma (z), a grossura e o comprimento
    inteiro das barras do bordo de ataque e de fuga."""

    def __init__(self, x_raiz, x_ponta, le_raiz, le_ponta, te_raiz, te_ponta, grossura):
        self.xr, self.xp = x_raiz, x_ponta
        self.ler, self.lep, self.ter, self.tep = le_raiz, le_ponta, te_raiz, te_ponta
        self.t = grossura

    def le(self, x):
        return self.ler + (self.lep - self.ler) * (self.xr - x) / (self.xr - self.xp)

    def te(self, x):
        return self.ter + (self.tep - self.ter) * (self.xr - x) / (self.xr - self.xp)


def barra(m, nome, p0, p1, profundo, alto, material, grupo="carro", zona=None, pontas=("nada", "nada"), frente="n", **marcas):
    """A barra de um bordo (o de ataque, o de fuga, a dobradiça) de p0 a p1 (pontos no plano y = 0 da peça): o cubo girado em
    Y, com o comprimento inteiro (p0 e p1 já dão), 'profundo' px para trás da linha, 'alto' px de alto. A face da frente ('n') se
    vê; a de trás fica dentro da peça."""
    p0, p1 = np.asarray(p0, float), np.asarray(p1, float)
    e = unit(p1 - p0)
    L = int(round(np.linalg.norm(p1 - p0)))
    # os eixos: x ao longo da barra, y para cima, z = x × y (a profundidade)
    y = np.array([0.0, 1.0, 0.0])
    z = np.cross(e, y)
    if z[2] < 0:
        e = -e
        z = np.cross(e, y)
        p0, p1 = p1, p0
        pontas = (pontas[1], pontas[0])
    sentido = 1.0 if frente == "n" else -1.0
    centro = (p0 + p1) / 2 + z * profundo / 2 * sentido
    Rm = np.column_stack([e, y, z])
    faces = {"c": material, "b": material, frente: material, "o": pontas[0], "l": pontas[1]}
    c = peca(m, nome, centro, (L, alto, profundo), Rm, faces, grupo, zona, espelho_cb=True, **marcas)
    return c


def painel_de_asa(m, nome, p, zona_raiz, zona_ponta, superficie=None, tampa_da_ponta=True, material="casco", corte_raiz=None,
                  corte_ponta=None):
    """Um PAINEL DE ASA (a asa de dentro, a de fora, o profundor), no espaço da peça (a asa esquerda: a raiz em +x): as duas
    peles (planos com a planta recortada no alfa; a de baixo copia a arte da de cima: a crítica, 11), a barra do bordo de
    ataque (o metal à mostra, 1 px mais alta que a pele de cada lado: ⛑ 08/10/2026, com 2 px a barra da asa de fora, de 6 px,
    ficava com o topo no plano da pele da asa de dentro, de 10, e as duas brigavam na junta: o AvioesBaseTest; a altura é par,
    porque a meia escala sobe a ímpar), a superfície que se mexe (o flap, o aileron, o leme de
    profundidade: 'superficie' = (x de, x até, a fração da corda)) e a tampa da ponta. As peças de x entre a raiz e 'corte_raiz'
    são a zona da raiz ('zona_raiz': a raiz rasgada, a ruptura da junta); as de 'corte_ponta' até a ponta, a zona da ponta (a
    ponta arrancada ou torta, ou a ruptura da junta de fora)."""
    t = p.t
    zmin = math.floor(min(p.ler, p.lep) - 1e-6)
    zmax = math.ceil(max(p.ter, p.tep) + 1e-6)
    hinge = None
    if superficie is not None:
        sx0, sx1, frac = superficie

        def hinge(x, p=p, frac=frac):
            return p.te(x) - frac * (p.te(x) - p.le(x))

    def te_da_pele(x):
        x = np.asarray(x, float)
        if hinge is None:
            return p.te(x)
        dentro = (x >= min(sx0, sx1)) & (x <= max(sx0, sx1))
        return np.where(dentro, hinge(x) + 2.0, p.te(x))

    # os pedaços ao longo da envergadura, da raiz para a ponta: (x da raiz, x da ponta, zona)
    pts = [(p.xr, None)]
    if corte_raiz is not None:
        pts.append((corte_raiz, zona_raiz))
    if corte_ponta is not None:
        pts.append((corte_ponta, None))
    pts.append((p.xp, zona_ponta if corte_ponta is not None else None))
    pedacos = []
    for j in range(len(pts) - 1):
        xa, xb = pts[j][0], pts[j + 1][0]
        if corte_raiz is not None and j == 0:
            zona = zona_raiz
        elif corte_ponta is not None and j == len(pts) - 2:
            zona = zona_ponta
        else:
            zona = None
        pedacos.append((xa, xb, zona))
    pele = recorte_planta(p.le, te_da_pele, folga_le=1.0, folga_te=0.0)
    for j, (xa, xb, zona) in enumerate(pedacos):
        lo, hi = sorted((xa, xb))
        par = f"{nome}_pele{j}"
        peca(m, f"{nome}_pele_cima{j}", ((lo + hi) / 2, t / 2, (zmin + zmax) / 2), (hi - lo, 0, zmax - zmin), None, {"c": material},
             zona=zona, recorte=pele, pintavel=True, par_pele=par)
        peca(m, f"{nome}_pele_baixo{j}", ((lo + hi) / 2, -t / 2, (zmin + zmax) / 2), (hi - lo, 0, zmax - zmin), None, {"b": material},
             zona=zona, recorte=pele, pintavel=True, par_pele=par, copia=True)
        a0 = np.array([xa, 0.0, p.le(xa)])
        a1 = np.array([xb, 0.0, p.le(xb)])
        barra(m, f"{nome}_bordo{j}", a0, a1, 4, t + 2, "aluminio", zona=zona if zona is not None else "frente",
              pontas=("aluminio", "aluminio"))
    if superficie is not None:
        # a superfície que se mexe: uma caixa de dobradiça a dobradiça, 1 px mais fina que a asa de cada lado, que entra 2 px
        # debaixo da pele (sem fresta), recortada no alfa até o bordo de fuga
        h0 = np.array([sx0, 0.0, hinge(sx0)])
        h1 = np.array([sx1, 0.0, hinge(sx1)])
        e = unit(h1 - h0)
        y = np.array([0.0, 1.0, 0.0])
        zz = np.cross(e, y)
        if zz[2] < 0:
            e = -e
            zz = np.cross(e, y)
        L = int(round(np.linalg.norm(h1 - h0)))
        prof = int(math.ceil(max(p.te(sx0) - hinge(sx0), p.te(sx1) - hinge(sx1)) + 2))
        centro = (h0 + h1) / 2 + zz * (prof / 2 - 2)
        Rm = np.column_stack([e, y, zz])

        def dentro_da_superficie(P, Pu, p=p):
            return P[..., 2] <= p.te(P[..., 0])
        peca(m, f"{nome}_superficie", centro, (L, t - 2, prof), Rm, {"c": material, "b": material, "s": "aluminio"}, zona="traseira",
             recorte=dentro_da_superficie, espelho_cb=True, pintavel=True, dobradica=(list(h0), list(h1)))
    if tampa_da_ponta:
        xp = p.xp
        zl0, zl1 = math.floor(p.le(xp)), math.ceil(p.te(xp))
        lado_f = "o" if xp < p.xr else "l"

        def dentro_tampa(P, Pu, p=p):
            return (P[..., 2] >= p.le(P[..., 0]) + 1) & (P[..., 2] <= p.te(P[..., 0]))
        peca(m, f"{nome}_tampa", (xp, 0, (zl0 + zl1) / 2), (0, t, zl1 - zl0), None, {lado_f: material},
             zona=zona_ponta if corte_ponta is not None else None, recorte=dentro_tampa, pintavel=True)


def caixas_do_painel(p, x_de, x_ate, passo=16, meia=None):
    """As caixas da colisão de um painel: em faixas de 'passo' px ao longo da envergadura (de x_de a x_ate, no espaço da
    peça), do bordo de ataque ao de fuga da faixa (a planta inteira, com sobra), e a grossura de pelo menos 9 px (a crítica, 5:
    0,5625 m; mais fina, a Pegada perde a célula em parte das colunas)."""
    # a meia grossura: a da pele (a barra do bordo passa 1 px; a caixa da asa de dentro, ±5, fica acima da do motor)
    meia = max(meia or p.t / 2, 4.5)
    a, b = sorted((x_de, x_ate))
    caixas = []
    x = a
    while x < b - 1e-6:
        x1 = min(b, x + passo)
        zs = [p.le(v) for v in (x, x1)] + [p.te(v) for v in (x, x1)]
        caixas.append([round(x, 3), -meia, math.floor(min(zs)), round(x1, 3), meia, math.ceil(max(zs))])
        x = x1
    return caixas


def carenagens(m, nome, p, xs, sufixo):
    """As carenagens dos trilhos do flap (debaixo da asa): os dois acessórios, "_baixo" (em -y: a asa esquerda) e "_cima" (em
    +y: o mesmo, para a direita, que é a esquerda girada 180 graus)."""
    for lado, s in (("baixo", -1), ("cima", 1)):
        g = f"extra_carenagens_{lado}"
        m.grupo(g, (0, 0, 0))
        for i, x in enumerate(xs):
            te = p.te(x)
            peca(m, f"{nome}_carenagem_{lado}{i}", (x, s * (p.t / 2 + 2), te - 6), (4, 4, 22), None,
                 {"c" if s > 0 else "b": "casco", "l": "casco", "o": "casco", "s": "casco", "n": "casco"}, g,
                 uv=f"carenagem_{lado}", pintavel=True)


# ============================================================================================================== as asas


def _len_int(dx, dz_desejado):
    """O dz que faz a linha de comprimento inteiro (o mais perto do desejado) com o dx dado."""
    L = round(math.hypot(dx, dz_desejado))
    return math.sqrt(max(0.0, L * L - dx * dx))


def planta_da_asa():
    """A planta da asa (o A320, em px; s: a distância do eixo do avião, z: o do avião): a raiz em s = 20 (dentro da
    fuselagem), a quebra em s = 136 (8,5 m: a junta das duas seções), a ponta em s = 273 (17,05 m). O bordo de ataque com 27
    graus de flecha; as linhas de comprimento inteiro (as barras)."""
    tan_le = math.tan(math.radians(27))
    le_q = LE_RAIZ + _len_int(S_QUEBRA - S_RAIZ, (S_QUEBRA - S_RAIZ) * tan_le)
    te_q = TE_RAIZ + _len_int(S_QUEBRA - S_RAIZ, 30.74)
    le_p = le_q + _len_int(S_PONTA - S_QUEBRA, (S_PONTA - S_QUEBRA) * tan_le)
    te_p = te_q + _len_int(S_PONTA - S_QUEBRA, 23.5)
    return {"int": (S_RAIZ, S_QUEBRA, LE_RAIZ, le_q, TE_RAIZ, te_q), "ext": (S_QUEBRA, S_PONTA, le_q, le_p, te_q, te_p)}


def painel_local(qual):
    """O Painel no espaço da peça (a asa esquerda: x_local = s_meio - s; o z, o do avião menos o meio da caixa) e o
    deslocamento (s_meio, z_meio)."""
    s0, s1, le0, le1, te0, te1 = planta_da_asa()[qual]
    s_meio = (s0 + s1) / 2
    zmin = math.floor(min(le0, le1))
    zmax = math.ceil(max(te0, te1))
    z_meio = (zmin + zmax) / 2
    t = T_ASA_INT if qual == "int" else T_ASA_EXT
    p = Painel(s_meio - s0, s_meio - s1, le0 - z_meio, le1 - z_meio, te0 - z_meio, te1 - z_meio, t)
    return p, s_meio, z_meio


def asa_int(nome):
    """A ASA DE DENTRO (da fuselagem a 8,5 m): as peles, o bordo de ataque, o flap de dentro, a tampa da junta (a asa de fora é
    mais fina) e as carenagens dos trilhos do flap. A raiz fica dentro da fuselagem e da carenagem da barriga."""
    m = gc.Modelo(nome, lado=512)
    preparar(m, "asa_int")
    p, s_meio, z_meio = painel_local("int")
    m.s_da_raiz = S_RAIZ
    painel_de_asa(m, "asa", p, "lado_d", "lado_e", superficie=(p.xr - 22, p.xp + 6, 0.27), corte_raiz=p.xr - 20, corte_ponta=p.xp + 12)
    carenagens(m, "asa", p, [p.xr - 40, p.xr - 72], "int")
    grupos_do_carro(m)
    m.planta = [(p.xr, p.ler), (p.xp, p.lep), (p.xp, p.tep), (p.xr, p.ter)]
    m.caixas = caixas_do_painel(p, p.xr - 20, p.xp) + [nucleo()]
    return m


def asa_ext(nome):
    """A ASA DE FORA (de 8,5 a 17,05 m): as peles, o bordo de ataque, o flap e o aileron (uma superfície), a ponta (a zona da
    ponta arrancada ou torta), a tampa da ponta, as carenagens e a PONTA CURVA (o acessório "ponta_curva_cima", que sobe na asa
    esquerda, e "ponta_curva_baixo", o mesmo virado, para a direita: +0,85 m de envergadura e 2,4 m de alto)."""
    m = gc.Modelo(nome, lado=512)
    preparar(m, "asa_ext")
    p, s_meio, z_meio = painel_local("ext")
    m.s_da_raiz = S_QUEBRA
    painel_de_asa(m, "asa", p, "lado_d", "lado_e", superficie=(p.xr - 4, p.xp + 30, 0.28), corte_raiz=p.xr - 12, corte_ponta=p.xp + 28)
    carenagens(m, "asa", p, [p.xr - 22], "ext")
    ponta_curva(m, p)
    grupos_do_carro(m)
    m.planta = [(p.xr, p.ler), (p.xp, p.lep), (p.xp, p.tep), (p.xr, p.ter)]
    m.caixas = caixas_do_painel(p, p.xr, p.xp) + [nucleo()] + caixas_da_ponta_curva(p)
    return m


def ponta_curva(m, p):
    """A PONTA CURVA (a "sharklet" do A320, sem o nome: a crítica, 22): a curva que sai da ponta para fora e para cima e a
    aleta de pé, com flecha, que afina. Dois acessórios: "_cima" (para +y) e "_baixo" (o espelho em y)."""
    xt = p.xp
    le_t, te_t = p.le(xt), p.te(xt)
    corda = te_t - le_t
    for lado, s in (("cima", 1), ("baixo", -1)):
        g = f"extra_ponta_curva_{lado}"
        m.grupo(g, (0, 0, 0))
        # a curva: de (xt, 0) para fora e para cima, 45 graus
        e1 = unit([-1.0, s * 1.0, 0.0])
        n1 = unit(np.cross([0, 0, 1.0], e1)) * (1 if s > 0 else -1)
        a1 = np.cross(e1, n1)
        L1 = 10
        c1 = np.array([xt, 0, (le_t + te_t) / 2 + 2]) + e1 * L1 / 2
        Rm1 = np.column_stack([e1, n1, a1])
        peca(m, f"ponta_curva_{lado}0", c1, (L1, 4, 2 * int(round((corda - 4) / 2))), Rm1, {"c": "casco", "b": "casco", "n": "aluminio", "s": "aluminio"},
             g, espelho_cb=True, pintavel=True)
        # a aleta: de pé (quase), 2,4 m, com flecha de 35 graus e afinando de 18 a 8 px
        base = np.array([xt, 0, (le_t + te_t) / 2 + 2]) + e1 * L1
        e2 = unit([-0.18, s * 0.82, 0.55])
        a2 = unit(np.array([0, 0, 1.0]) - e2[2] * e2)
        n2 = np.cross(a2, e2)
        L2 = 34
        prof = 18
        c2 = base + e2 * L2 / 2 + a2 * 0.0
        Rm2 = np.column_stack([e2, n2, a2])

        def afina(P, Pu, L2=L2, prof=prof):
            frac = (Pu[..., 0] + L2 / 2) / L2
            meia = prof / 2 - frac * 5
            return (Pu[..., 2] >= -meia + frac * 3) & (Pu[..., 2] <= meia + frac * 3)
        peca(m, f"ponta_curva_{lado}1", c2, (L2, 4, prof + 4), Rm2, {"c": "casco", "b": "casco", "o": "aluminio"}, g, espelho_cb=True,
             pintavel=True, recorte=afina)


def caixas_da_ponta_curva(p):
    xt = p.xp
    z0, z1 = math.floor(p.le(xt)) + 2, math.ceil(p.te(xt)) + 18
    return [[xt - 18, 0, z0, xt + 1, 40, z1, "ponta_curva_cima"], [xt - 18, -40, z0, xt + 1, 0, z1, "ponta_curva_baixo"]]


# ========================================================================================================= o profundor


def planta_do_profundor():
    """O profundor (o A320: 12,45 m de envergadura, a corda de 3,5 a 1,4 m, a flecha de 29 graus): a raiz em s = 8 (dentro do
    cone da cauda), a ponta em s = 98; z a partir da junta da frente da cauda."""
    s0, s1 = 8, 98
    le0 = 138.0
    le1 = le0 + _len_int(s1 - s0, (s1 - s0) * math.tan(math.radians(29)))
    te0 = le0 + 56
    te1 = te0 + _len_int(s1 - s0, 16.09)
    return s0, s1, le0, le1, te0, te1


def profundor(nome):
    """O PROFUNDOR (um lado; o outro é ele girado 180 graus): as peles, o bordo de ataque, o leme de profundidade (a
    superfície), a tampa da ponta. A raiz fica dentro do cone da cauda."""
    m = gc.Modelo(nome, lado=512)
    preparar(m, "profundor")
    s0, s1, le0, le1, te0, te1 = planta_do_profundor()
    m.s_da_raiz = s0
    s_meio = (s0 + s1) / 2
    zmin, zmax = math.floor(min(le0, le1)), math.ceil(max(te0, te1))
    z_meio = (zmin + zmax) / 2
    p = Painel(s_meio - s0, s_meio - s1, le0 - z_meio, le1 - z_meio, te0 - z_meio, te1 - z_meio, 6)
    painel_de_asa(m, "prof", p, "lado_d", "lado_e", superficie=(p.xr - 8, p.xp + 6, 0.3), corte_raiz=p.xr - 12, corte_ponta=p.xp + 16)
    grupos_do_carro(m)
    m.planta = [(p.xr, p.ler), (p.xp, p.lep), (p.xp, p.tep), (p.xr, p.ter)]
    # as caixas começam a 19 px do eixo (s = 27): mais para dentro, entrariam nas do cone da cauda (a meia largura dele é de 18
    # px na frente do profundor), e a célula de lá teria dois donos (a crítica, 4; o AvioesBaseTest confere as caixas vizinhas)
    m.caixas = caixas_do_painel(p, p.xr - 19, p.xp) + [nucleo()]
    return m


# ============================================================================================================ a deriva

DERIVA_RAIZ, DERIVA_TOPO = 24.0, 116.0      # o y da raiz (dentro da cauda) e do topo, do eixo da cauda
DERIVA_LE0, DERIVA_TE0, DERIVA_CORDA_TOPO = 100.0, 188.0, 32.0  # da junta da frente da cauda


def planta_da_deriva():
    h = DERIVA_TOPO - DERIVA_RAIZ
    le1 = DERIVA_LE0 + _len_int(h, h * math.tan(math.radians(35)))
    te1 = le1 + DERIVA_CORDA_TOPO
    te1 = DERIVA_TE0 + _len_int(h, te1 - DERIVA_TE0)
    return DERIVA_RAIZ, DERIVA_TOPO, DERIVA_LE0, le1, DERIVA_TE0, te1


def deriva(nome):
    """A DERIVA (o leme de direção é a superfície de trás): as duas peles de pé (planos em x, a de cada lado pinta a face de
    fora), o bordo de ataque, o leme, a tampa do topo. O topo (a zona do teto: o topo partido) é outra peça. A pintura 2 da
    deriva: os 6 padrões (o plano, 3.3)."""
    m = gc.Modelo(nome, lado=512)
    preparar(m, "deriva")
    y0, y1, le0, le1, te0, te1 = planta_da_deriva()
    y_meio = (y0 + y1) / 2
    zmin, zmax = math.floor(min(le0, le1)), math.ceil(max(te0, te1))
    z_meio = (zmin + zmax) / 2
    # no espaço da peça: y de -h/2 a h/2, z do meio da caixa
    h = y1 - y0

    def le(y):
        return (le0 + (le1 - le0) * (y + h / 2) / h) - z_meio

    def te(y):
        return (te0 + (te1 - te0) * (y + h / 2) / h) - z_meio
    frac = 0.3

    def leme(y):
        return te(y) - frac * (te(y) - le(y))
    t = 6
    a = m.arte

    def hn(P):
        return (P[..., 1] + h / 2) / h

    def cc(P):
        lo, hi = le(P[..., 1]), te(P[..., 1])
        return (P[..., 2] - lo) / np.maximum(1e-6, hi - lo)
    a.padroes = [lambda P: np.ones(P.shape[:2], bool),
                 lambda P: cc(P) >= (1 - hn(P)) * 0.55,
                 lambda P: hn(P) >= 0.66,
                 lambda P: cc(P) >= 0.5]
    y_corte = h / 2 - 26
    for j, (ya, yb, zona) in enumerate(((-h / 2, y_corte, None), (y_corte, h / 2, "teto"))):
        for s, f in ((-1, "o"), (1, "l")):
            def dentro(P, Pu):
                y = P[..., 1]
                return (P[..., 2] >= le(y) + 1) & (P[..., 2] <= leme(y) + 2)
            peca(m, f"pele{j}{'ed'[s > 0]}", (s * t / 2, (ya + yb) / 2, (zmin + zmax) / 2 - z_meio), (0, yb - ya, zmax - zmin), None, {f: "casco"},
                 zona=zona, recorte=dentro, pintavel=True, face_pintavel=f)
        # o bordo de ataque (de pé, com flecha): a barra girada em X
        p0 = np.array([0.0, ya, le(ya)])
        p1 = np.array([0.0, yb, le(yb)])
        barra_de_pe(m, f"bordo{j}", p0, p1, 4, t + 4, "aluminio", zona="frente" if zona is None else zona, topo=j == 1)
        h0 = np.array([0.0, ya, leme(ya)])
        h1 = np.array([0.0, yb, leme(yb)])
        superficie_de_pe(m, f"leme{j}", h0, h1, t - 2, te, "traseira" if zona is None else zona)
    zt0, zt1 = math.floor(le(h / 2)), math.ceil(te(h / 2))
    peca(m, "tampa", (0, h / 2, (zt0 + zt1) / 2), (t, 0, zt1 - zt0), None, {"c": "casco"}, zona="teto",
         recorte=lambda P, Pu: (P[..., 2] >= le(h / 2) + 1) & (P[..., 2] <= te(h / 2)), pintavel=True)
    grupos_do_carro(m)
    m.planta_deriva = (y0, y1, le0, le1, te0, te1, y_meio, z_meio)
    caixas = []
    yy = -h / 2 + 8
    while yy < h / 2 - 1e-6:
        y1b = min(h / 2, yy + 16)
        zs = [le(yy), le(y1b), te(yy), te(y1b)]
        caixas.append([-5, round(yy, 3), math.floor(min(zs)), 5, round(y1b, 3), math.ceil(max(zs))])
        yy = y1b
    m.caixas = caixas + [nucleo()]
    return m


def barra_de_pe(m, nome, p0, p1, profundo, largo, material, zona=None, topo=False):
    """A barra do bordo de ataque da deriva: de p0 a p1 (no plano x = 0), a profundidade para trás, 'largo' px de lado a lado."""
    e = unit(np.asarray(p1, float) - np.asarray(p0, float))
    x = np.array([1.0, 0.0, 0.0])
    # os eixos do cubo: x de lado a lado, z ao longo da barra, y = z × x (para a frente e para cima); a face 'c' é o bordo
    z = e
    y = np.cross(z, x)
    if y[2] > 0:
        y = -y
        x = -x
    L = int(round(np.linalg.norm(np.asarray(p1) - np.asarray(p0))))
    centro = (np.asarray(p0) + np.asarray(p1)) / 2 - y * profundo / 2
    Rm = np.column_stack([x, y, z])
    faces = {"c": material, "l": material, "o": material, "s": material if topo else "nada"}
    return peca(m, nome, centro, (largo, profundo, L), Rm, faces, zona=zona, pintavel=False)


def superficie_de_pe(m, nome, h0, h1, largo, te, zona):
    """O leme de direção: a caixa de dobradiça a dobradiça (de pé), que entra 2 px debaixo das peles, recortada até o bordo de
    fuga; as faces de lado têm a mesma arte (a de fora de cada lado)."""
    e = unit(np.asarray(h1, float) - np.asarray(h0, float))
    x = np.array([1.0, 0.0, 0.0])
    z = e
    y = np.cross(z, x)
    if y[2] < 0:
        y = -y
        x = -x
    L = int(round(np.linalg.norm(np.asarray(h1) - np.asarray(h0))))
    prof = int(math.ceil(max(te(h0[1]) - h0[2], te(h1[1]) - h1[2]) + 2))
    centro = (np.asarray(h0) + np.asarray(h1)) / 2 + y * (prof / 2 - 2)
    Rm = np.column_stack([x, y, z])

    def dentro(P, Pu):
        return P[..., 2] <= te(P[..., 1])
    return peca(m, nome, centro, (largo, prof, L), Rm, {"l": "casco", "o": "casco", "c": "aluminio"}, zona=zona, recorte=dentro, pintavel=True,
                face_pintavel="l", dobradica=(list(h0), list(h1)))


# ============================================================================================================== o motor


def motor(nome):
    """O MOTOR (a nacele de 2,2 x 4,4 m e o pilone): o lábio da entrada, o fan (de frente), a carenagem do fan e a de trás, o
    bocal e o cone do escape, o núcleo (que aparece sem a carenagem) e o pilone em cima (entra na asa). O motor é simétrico de
    lado: o direito é o mesmo tipo. A fuligem: só na ferrugem 3 (nunca em todos: a crítica, 18). A pintura 2: a carenagem."""
    m = gc.Modelo(nome, lado=512)
    preparar(m, "motor")
    a = m.arte
    a.padroes = [lambda P: (P[..., 2] > -30.5) & (P[..., 2] < 23.5)]
    a.fuligem = lambda P: (P[..., 2] > 14) & (P[..., 1] < 2)
    n = 20
    rN = R_NACELE

    def zona_lado(k, za, zb, n=n):
        ang = (k * 360.0 / n) % 360
        return "lado_d" if ang < 180 else "lado_e"
    lab = anel(m, "labio_", -35, -31, rN - 1.5, rN, 0, 0, n=n, dentro="aluminio", zona_de=lambda k, za, zb: "frente")
    car = anel(m, "carenagem_", -31, 12, rN, rN, 0, 0, n=n, dentro="escape", zona_de=zona_lado)
    tras = anel(m, "tras_", 12, 25, rN, 14.0, 0, 0, n=n, dentro="escape", zona_de=lambda k, za, zb: "traseira")
    bocal = anel(m, "bocal_", 25, 34, 12.0, 9.5, 0, 0, n=n, fora="escape", dentro="escape", zona_de=lambda k, za, zb: "traseira")
    for c in lab + car + tras:
        c["pintavel"] = True
        c.pop("casco", None)
    for c in bocal:
        c.pop("casco", None)
    peca(m, "cone_escape", (0, 0, 35), (8, 8, 8), None, {f: "escape" for f in "nslocb"}, zona="traseira")
    peca(m, "fan", (0, 0, -30), (32, 32, 0), None, {"n": "fan"})
    peca(m, "fundo", (0, 0, 24), (18, 18, 0), None, {"s": "escape"})
    for c in anel(m, "nucleo_", -28, 22, 10.0, 10.0, 0, 0, n=12, fora="escape", dentro="nada"):
        c.pop("casco", None)
    # o pilone (sobe até dentro da asa)
    peca(m, "pilone", (0, rN + 1.5, 2), (5, 7, 58), None, {"l": "casco", "o": "casco", "n": "casco", "s": "casco"}, zona="teto",
         pintavel=True, face_pintavel="l")
    grupos_do_carro(m)
    # a caixa da nacele meio px para dentro do desenho (o topo em 42 px do chão, não 43): a da asa de dentro passa 0,5 px acima
    # dela (as caixas vizinhas não se cruzam: a crítica, 4; o AvioesBaseTest)
    m.caixas = caixas_do_cilindro(-35, 25, 0, rN - 0.5) + [[-10, -10, 25, 10, 10, 36], nucleo()]
    return m


# ==================================================================================================== as formas (amassados)


def _rng_nome(nome):
    return np.random.default_rng(zlib.crc32(("marca/" + nome).encode("utf-8")))


def _rng(m, *chave):
    return np.random.default_rng(zlib.crc32(("/".join([m.nome] + [str(c) for c in chave])).encode("utf-8")))


def pivo_de(c):
    """O pivô da peça (o da rotação, ou o meio do cubo)."""
    return np.asarray(c.get("pivo") or [(c["de"][i] + c["ate"][i]) / 2 for i in range(3)], float)


def girar_em_volta(c, H_local, Rx_local):
    """Gira a peça em volta do ponto H (no cubo sem girar) pela rotação local 'Rx_local' (no espaço da peça): o pivô vira o
    ponto H no mundo, o cubo anda (o "desloc" guarda: a arte e a pintura acham o pedaço original)."""
    Rm = matriz(c.get("rot"))
    pv = pivo_de(c)
    Hm = np.asarray(H_local, float)
    W = pv + Rm @ (Hm - pv)
    novo = Rm @ Rx_local
    # o deslocamento em 3 casas (a medida do cubo continua inteira) e o pivô no ponto H deslocado (o erro fica em 0,0005 px)
    dl = [round(float(W[i] - Hm[i]), 3) for i in range(3)]
    for i in range(3):
        tam = c["ate"][i] - c["de"][i]
        c["de"][i] = round(c["de"][i] + dl[i], 3)
        c["ate"][i] = c["de"][i] + tam
    d0 = c.setdefault("desloc", [0.0, 0.0, 0.0])
    for i in range(3):
        d0[i] = round(d0[i] + dl[i], 3)
    c["rot"] = angulos(novo)
    c["pivo"] = [round(float(Hm[i] + dl[i]), 4) for i in range(3)]
    if "arte" not in c:
        c["arte"] = None


def empurrar(c, dist):
    """Leva a peça 'dist' px ao longo do y dela (o de fora do casco: negativo afunda)."""
    dist = round(dist, 3)
    tam = c["ate"][1] - c["de"][1]
    c["de"][1] = round(c["de"][1] + dist, 3)
    c["ate"][1] = c["de"][1] + tam
    d0 = c.setdefault("desloc", [0.0, 0.0, 0.0])
    d0[1] = round(d0[1] + dist, 3)


def encurtar(c, ponta, px):
    """Encurta a peça na ponta do z dela ('-' a de z menor, '+' a maior): a borda rasgada mostra a grossura (o alumínio)."""
    if px <= 0:
        return
    tam = c["ate"][2] - c["de"][2]
    px = min(px, round(tam) - 1)
    if px <= 0:
        return
    if ponta == "-":
        c["de"][2] = round(c["de"][2] + px, 3)
        c["faces"]["n"] = "aluminio"
    else:
        c["ate"][2] = c["de"][2] + (round(tam) - px)
        c["faces"]["s"] = "aluminio"
    c["dano"] = dict(c.get("dano") or {}, rasgo=True)


def marca(c, face, **dano):
    """Um adesivo na face da peça (o vinco, a mossa, a tinta raspada), girado com ela; a outra face do plano é "nada". Na face
    comprida (mais de 20 px), só um pedaço de 16 px dela (o sorteio pelo nome): a caixa de UV do adesivo é a do pedaço."""
    if face in ("c", "b"):
        u0, u1, v0, v1 = c["de"][0], c["ate"][0], c["de"][2], c["ate"][2]
        if v1 - v0 > 20:
            v0 = v0 + float(_rng_nome(c["nome"]).integers(0, int(v1 - v0) - 15))
            v1 = v0 + 16
    elif face in ("l", "o"):
        u0, u1, v0, v1 = c["de"][2], c["ate"][2], c["de"][1], c["ate"][1]
        if u1 - u0 > 20:
            u0 = u0 + float(_rng_nome(c["nome"]).integers(0, int(u1 - u0) - 15))
            u1 = u0 + 16
    else:
        u0, u1, v0, v1 = c["de"][0], c["ate"][0], c["de"][1], c["ate"][1]
    if face == "b":
        a = am.adesivo(f"{c['nome']}_marca", c, "c", u0, u1, v0, v1, dano, rot_de=c)
        a["de"][1] = a["ate"][1] = c["de"][1] - am.ADESIVO
        a["dano"]["adesivo"] = "b"
    else:
        a = am.adesivo(f"{c['nome']}_marca", c, face, u0, u1, v0, v1, dano, rot_de=c)
    lado = a["dano"]["adesivo"]
    a["faces"] = {f: ("adesivo" if f == lado else "nada") for f in "nslocb"}
    if "desloc" in c:
        a.pop("desloc", None)
    return a


def anel_de_caverna(c_ref, nome, z, r, n, angulos_de=None, material="aluminio"):
    """Uma caverna à mostra (o anel de dentro do casco): pedaços de 2 x 2 px nos ângulos pedidos, no z dado (relativo ao eixo
    y = 0 da seção)."""
    pecas = []
    larg = math.ceil(2 * r * math.tan(math.pi / n))
    for k in range(n):
        ang = k * 360.0 / n
        if angulos_de is not None and not angulos_de(ang):
            continue
        th = math.radians(ang)
        t = np.array([math.cos(th), -math.sin(th), 0.0])
        nn = np.array([math.sin(th), math.cos(th), 0.0])
        a = np.array([0.0, 0.0, 1.0])
        centro = nn * (r - 1) + np.array([0, 0, z])
        Rm = np.column_stack([t, nn, a])
        de = [centro[0] - larg / 2, centro[1] - 1, centro[2] - 1]
        ate = [centro[0] + larg / 2, centro[1] + 1, centro[2] + 1]
        p = {"nome": f"{nome}{k}", "de": [round(v, 4) for v in de], "ate": [round(v, 4) for v in ate], "grupo": c_ref["grupo"] if c_ref else "carro",
             "zona": None, "faces": {f: material for f in "nslocb"}, "rot": angulos(Rm), "pivo": [round(v, 4) for v in centro],
             "dano": {"caverna": True}, "uv_chave": f"caverna{larg}"}
        p["arte"] = (list(p["rot"]), list(p["pivo"]))
        pecas.append(p)
    return pecas


def forma_propria(pecas, zona, forma, m, meio):
    """As formas dos amassados do avião (o FORMAS_AVIAO do lab/amassados.py; os índices, o AmassadoDoAviao.java): cada uma
    sai das peças da forma normal da zona. Proposta do agente."""
    out = [copy.deepcopy(c) for c in pecas]
    for c in out:
        c["origem"] = c["nome"]
    if forma == "normal":
        return out
    rng = _rng(m, zona, forma)
    papel = m.papel
    dano = {"zona": zona, "forma": forma, "proprio": True}
    novos = []
    if forma in ("ruptura", "raiz_rasgada"):
        # a PONTA RASGADA: as placas encurtadas de 0 a 10 px (a borda do alumínio à mostra), uma em quatro dobrada para fora
        # ou para dentro, o vidro some; uma caverna à mostra logo atrás da borda
        sinal = "-" if zona in ("frente", "lado_d") else "+"
        ref = None
        for c in out:
            if c.get("vidro_de"):
                c["_tirar"] = True
                continue
            if c.get("casco") or c["nome"].startswith(("placa", "reto", "cone")):
                ref = ref or c
                r = _rng(m, zona, forma, c.get("base_nome", c["nome"]))
                corte = float(r.integers(0, 11))
                dobra = r.random() < 0.25
                ang = math.radians(float(r.uniform(12, 38)) * (1 if r.random() < 0.7 else -1))
                vinco = r.random() < 0.3
                encurtar(c, sinal, corte)
                if c.get("dentro"):
                    c["faces"]["n"] = c["faces"]["s"] = "nada"
                if dobra:
                    z_h = c["de"][2] if sinal == "+" else c["ate"][2]
                    H = [(c["de"][0] + c["ate"][0]) / 2, (c["de"][1] + c["ate"][1]) / 2, z_h]
                    girar_em_volta(c, H, rot_x(ang if sinal == "+" else -ang))
                if vinco and not c.get("dentro"):
                    novos.append(marca(c, "c", **dict(dano, vinco=True)))
            elif c["nome"].startswith(("asa", "prof")):
                if "pele" in c["nome"]:
                    # a pele da asa: cortada mais para dentro (as duas peles do par, o mesmo tanto)
                    corte = float(_rng(m, zona, forma, c.get("par_pele")).uniform(3, 9))
                    if c["de"][0] > 0 or zona == "lado_d":
                        c["ate"][0] = round(max(c["de"][0] + 1, c["ate"][0] - corte), 4)
                    else:
                        c["de"][0] = round(min(c["ate"][0] - 1, c["de"][0] + corte), 4)
                    c["dano"] = dict(dano)
                elif "bordo" in c["nome"]:
                    novos.append(marca(c, "c", **dict(dano, vinco=True)))
        if ref is not None and papel in ("fuselagem", "nariz", "cauda"):
            zs = [c["de"][2] for c in out if c.get("casco")] + [c["ate"][2] for c in out if c.get("casco")]
            z_c = (min(zs) + 6) if sinal == "-" else (max(zs) - 6)
            cav = anel_de_caverna(ref, "caverna", z_c, R - T, N)
            for p in cav:
                p["zona"] = zona
            novos += cav
    elif forma == "afundado":
        # o teto afundado (o teto do hangar caiu em cima): a coroa desce de 2 a 6 px, mais no meio, com os vincos
        for c in out:
            k = c.get("k", 0)
            ang = min(abs((k * 360.0 / N) % 360), 360 - (k * 360.0 / N) % 360)
            empurrar(c, -(6.0 - ang / 9.0))
            if _rng(m, zona, forma, c.get("base_nome", c["nome"])).random() < 0.5 and not c.get("vidro_de") and not c.get("dentro"):
                novos.append(marca(c, "c", **dict(dano, vinco=True)))
    elif forma == "sem_coroa":
        # a coroa queimada (o fogo, o D3): as placas de cima somem; ficam as cavernas à mostra, a cada 21 px
        zs = [v for c in out for v in (c["de"][2], c["ate"][2])]
        for c in out:
            c["_tirar"] = True
        if out:
            z = min(zs) + 6
            while z < max(zs) - 3:
                cav = anel_de_caverna(out[0], f"caverna_coroa{int(z)}", z, R - T, N, angulos_de=lambda a: a <= 40 or a >= 320)
                for p in cav:
                    p["zona"] = zona
                novos += cav
                z += 21
    elif forma == "mossa":
        for c in out:
            if not c.get("casco") and not c.get("vidro_de"):
                continue
            r = _rng(m, zona, forma, c.get("base_nome", c["nome"]))
            if r.random() >= 0.22:
                continue
            fundo = float(r.uniform(1.0, 2.5))
            if c.get("vidro_de"):
                c["_tirar"] = True
                continue
            empurrar(c, -fundo)
            if not c.get("dentro"):
                novos.append(marca(c, "c", **dict(dano, mossa=True)))
    elif forma == "raspado":
        escolhidas = [c for c in out if (c.get("casco") or c.get("pintavel")) and not c.get("vidro_de") and not c.get("dentro")]
        rng.shuffle(escolhidas)
        for c in escolhidas[: max(1, len(escolhidas) // 4)]:
            novos.append(marca(c, c.get("face_pintavel", "c"), **dict(dano, raspar=True)))
    elif forma in ("radome_rachado", "toque_de_cauda", "bordo_amassado", "bocal_amassado", "escape_amassado"):
        escolhidas = [c for c in out if not c.get("vidro_de")]
        rng.shuffle(escolhidas)
        for c in escolhidas[: max(1, len(escolhidas) // 3)]:
            face = c.get("face_pintavel", "c")
            if c["faces"].get(face, "nada") == "nada":
                face = next((f for f, v in c["faces"].items() if v != "nada"), "c")
            if forma == "toque_de_cauda" and (c["de"][1] + c["ate"][1]) / 2 > 0:
                continue
            novos.append(marca(c, face, **dict(dano, vinco=forma != "toque_de_cauda", raspar=forma == "toque_de_cauda",
                                                mossa=forma in ("bocal_amassado", "bordo_amassado"))))
            if forma in ("bocal_amassado", "escape_amassado") and rng.random() < 0.5:
                empurrar(c, -1.5)
    elif forma == "radome_arrancado":
        # o radome arrancado: o cone da ponta some (até 17 px da ponta) e o prato do radar fica à mostra
        z_ponta = min(c["de"][2] for c in out) if out else -56
        for c in out:
            if c["ate"][2] <= z_ponta + 18.5 or c["nome"] == "radome_ponta":
                c["_tirar"] = True
        prato = {"nome": "radar", "de": [-11, -16.5, z_ponta + 17], "ate": [11, 5.5, z_ponta + 19], "grupo": "carro", "zona": zona,
                 "faces": {"n": "radar", "s": "nada", "c": "radar", "b": "radar", "l": "radar", "o": "radar"}, "dano": dict(dano)}
        antena = {"nome": "radar_antena", "de": [-6, -9, z_ponta + 14], "ate": [6, 1, z_ponta + 17], "grupo": "carro", "zona": zona,
                  "faces": {f: "aluminio" for f in "nslocb"}, "dano": dict(dano)}
        novos += [prato, antena]
    elif forma == "cabine_estourada":
        for c in out:
            r = _rng(m, zona, forma, c.get("base_nome", c["nome"]))
            if c.get("vidro_de"):
                c["_tirar"] = True
            elif r.random() < 0.4:
                ang = math.radians(float(r.uniform(6, 18)))
                H = [(c["de"][0] + c["ate"][0]) / 2, (c["de"][1] + c["ate"][1]) / 2, c["ate"][2]]
                girar_em_volta(c, H, rot_x(-ang))
                novos.append(marca(c, "c", **dict(dano, vinco=True)))
    elif forma == "cone_arrancado":
        z_max = max(c["ate"][2] for c in out) if out else 0
        for c in out:
            if c["de"][2] >= z_max - 32:
                c["_tirar"] = True
        novos.append({"nome": "fundo_do_cone", "de": [-10, 4, z_max - 32], "ate": [10, 24, z_max - 32], "grupo": "carro", "zona": zona,
                      "faces": {"s": "escape", "n": "nada", "c": "nada", "b": "nada", "l": "nada", "o": "nada"}, "dano": dict(dano)})
    elif forma in ("flap_pendurado", "flap_pendurado_avesso", "leme_caido"):
        # ⛑ 08/10/2026 (a crítica, 11): a peça plana do lado direito é a esquerda girada 180 graus, e o flap que pende para baixo
        # na esquerda penderia para CIMA na direita: o "avesso" gira para o outro lado (o +y da peça), e a montagem escolhe pelo
        # lado (AmassadoDoAviao.flapPendurado)
        avesso = forma == "flap_pendurado_avesso"
        if avesso:
            rng = _rng(m, zona, "flap_pendurado")    # o mesmo ângulo do lado esquerdo
        for c in out:
            if "superficie" in c["nome"] or c["nome"].startswith("leme"):
                # gira em volta da dobradiça (o eixo x da caixa na asa, o z na deriva)
                h0, h1 = (np.asarray(v, float) for v in c["dobradica"])
                Rm = matriz(c.get("rot"))
                pv = pivo_de(c)
                Hw = (h0 + h1) / 2
                H_local = pv + Rm.T @ (Hw - pv)
                if c["nome"].startswith("leme"):
                    girar_em_volta(c, H_local, rot_z(math.radians(float(rng.uniform(18, 30)))))
                else:
                    girar_em_volta(c, H_local, rot_x(math.radians((1 if avesso else -1) * float(rng.uniform(25, 40)))))
                c["espelho_cb"] = c.get("espelho_cb", False)
    elif forma == "flap_faltando":
        for c in out:
            if "superficie" in c["nome"]:
                c["_tirar"] = True
    elif forma in ("ponta_arrancada", "topo_partido", "carenagem_faltando"):
        for c in out:
            c["_tirar"] = True
        if forma == "carenagem_faltando":
            pass
    elif forma == "ponta_torta":
        if out:
            xs = [v for c in out for v in (c["de"][0], c["ate"][0])]
            x_h = max(xs) if min(xs) < 0 else min(xs)
            sinal = 1 if rng.random() < 0.5 else -1
            for c in out:
                Rm = matriz(c.get("rot"))
                pv = pivo_de(c)
                Hw = np.array([x_h, 0.0, (c["de"][2] + c["ate"][2]) / 2])
                H_local = pv + Rm.T @ (Hw - pv)
                girar_em_volta(c, H_local, Rm.T @ rot_z(math.radians(sinal * 16)) @ Rm)
    elif forma == "carenagem_aberta":
        # as portas da carenagem do fan abertas para cima, em volta da linha de cima da nacele
        for c in out:
            if not c["nome"].startswith("carenagem"):
                continue
            k = c.get("k", 0)
            lado = 1 if (k * 360.0 / 20) % 360 < 180 else -1
            Rm = matriz(c.get("rot"))
            pv = pivo_de(c)
            Hw = np.array([0.0, R_NACELE, (c["de"][2] + c["ate"][2]) / 2])
            H_local = pv + Rm.T @ (Hw - pv)
            girar_em_volta(c, H_local, Rm.T @ rot_z(math.radians(-lado * 100)) @ Rm)
    elif forma == "pilone_torto":
        for c in out:
            girar_em_volta(c, [(c["de"][0] + c["ate"][0]) / 2, c["ate"][1], (c["de"][2] + c["ate"][2]) / 2], rot_z(math.radians(7)))
    final = [c for c in out if not c.get("_tirar")] + [c for c in novos if c is not None]
    if pecas:
        # o marcador da forma (um cubo de tamanho zero, sem face): a forma que tira tudo (o flap faltando, a ponta arrancada)
        # também tem o grupo dela no modelo, e a ficha do jogo a conhece (TipoDeCarro.formas)
        ref = pecas[0]
        final.append({"nome": f"marcador_{zona}", "de": list(ref["de"]), "ate": list(ref["de"]), "grupo": ref["grupo"].split("__")[0],
                      "zona": zona, "faces": {f: "nada" for f in "nslocb"}, "dano": {"marcador": True}})
    return final


# ============================================================================================================ a família


def secoes(n_toneis):
    """As seções do avião de n tonéis (1 a 3), na ordem da fuselagem e depois as outras: (o papel, o tipo, o x, o y, o z do meio
    no espaço do avião (px), a rolagem a mais (graus), o lado (-1, 0, 1), se pode virar 180 graus)."""
    f, t = TONEIS[n_toneis]
    lista = []
    z_frente = -L_TONEL_ASA / 2 - f * L_TONEL
    lista.append(("NARIZ", "AVIAO_JM_NARIZ", 0.0, Y_EIXO, z_frente - L_NARIZ / 2, 0.0, 0, False))
    for j in range(f):
        lista.append(("TONEL", "TONEL", 0.0, Y_EIXO, z_frente + L_TONEL / 2 + j * L_TONEL, 0.0, 0, True))
    lista.append(("TONEL_ASA", "AVIAO_JM_TONEL_ASA", 0.0, Y_EIXO, 0.0, 0.0, 0, False))
    for j in range(t):
        lista.append(("TONEL", "TONEL", 0.0, Y_EIXO, L_TONEL_ASA / 2 + L_TONEL / 2 + j * L_TONEL, 0.0, 0, True))
    z_cauda = L_TONEL_ASA / 2 + t * L_TONEL
    lista.append(("CAUDA", "AVIAO_JM_CAUDA", 0.0, Y_EIXO, z_cauda + L_CAUDA / 2, 0.0, 0, False))
    # a deriva: o meio da caixa dela
    y0, y1, le0, le1, te0, te1 = planta_da_deriva()
    zmin, zmax = math.floor(min(le0, le1)), math.ceil(max(te0, te1))
    lista.append(("DERIVA", "AVIAO_JM_DERIVA", 0.0, Y_EIXO + (y0 + y1) / 2, z_cauda + (zmin + zmax) / 2, 0.0, 0, False))
    # os profundores (o diedro de 6 graus): a raiz no cone
    s0, s1, ple0, ple1, pte0, pte1 = planta_do_profundor()
    meia = (s1 - s0) / 2
    pz = z_cauda + (math.floor(min(ple0, ple1)) + math.ceil(max(pte0, pte1))) / 2
    py = Y_EIXO + 14.0
    dp = math.radians(DIEDRO_P)
    for lado in (-1, 1):
        x = lado * (s0 + meia * math.cos(dp))
        lista.append(("PROFUNDOR", "AVIAO_JM_PROFUNDOR", x, py + meia * math.sin(dp), pz, DIEDRO_P if lado < 0 else 180 - DIEDRO_P, lado, False))
    # as asas: a envergadura das peças é ao longo do plano do diedro (u, a partir da raiz em S_RAIZ); a raiz de cada peça (x
    # local = +meia) cai no fim da anterior
    d = math.radians(DIEDRO)
    for qual, papel, tipo in (("int", "ASA_INT", "AVIAO_JM_ASA_INT"), ("ext", "ASA_EXT", "AVIAO_JM_ASA_EXT")):
        p, s_meio, z_meio = painel_local(qual)
        u_meio = s_meio - S_RAIZ
        for lado in (-1, 1):
            x = lado * (S_RAIZ + u_meio * math.cos(d))
            y = Y_RAIZ + u_meio * math.sin(d)
            lista.append((papel, tipo, x, y, z_meio, DIEDRO if lado < 0 else 180 - DIEDRO, lado, False))
    for lado in (-1, 1):
        lista.append(("MOTOR", "AVIAO_JM_MOTOR", lado * X_MOTOR, Y_MOTOR, Z_MOTOR, 0.0, lado, False))
    return lista


def apoios(n_toneis):
    """Os APOIOS do avião de n tonéis (px, no espaço do avião, na pose D0): os pontos que a pose pelos 3 apoios (Montagem) pode
    encostar no chão. O pneu murcho sobe o apoio (o avião desce) 0,3 m: a conta faz."""
    f, t = TONEIS[n_toneis]
    z_ponta = -L_TONEL_ASA / 2 - f * L_TONEL - L_NARIZ
    z_cauda = L_TONEL_ASA / 2 + t * L_TONEL
    _, _, le1, le_p, te1, te_p = planta_da_asa()["ext"]
    y_ponta = Y_RAIZ + (S_PONTA - S_RAIZ) * math.sin(math.radians(DIEDRO)) - T_ASA_EXT / 2
    x_ponta = S_RAIZ + (S_PONTA - S_RAIZ) * math.cos(math.radians(DIEDRO))
    lista = [("roda_nariz", 0.0, 0.0, z_ponta + D_TREM_NARIZ), ("principal_e", -X_PRINCIPAL, 0.0, Z_PRINCIPAL),
             ("principal_d", X_PRINCIPAL, 0.0, Z_PRINCIPAL), ("radome", 0.0, Y_EIXO - 20.0, z_ponta + 9),
             ("barriga_nariz", 0.0, Y_EIXO - R, z_ponta + 60), ("barriga", 0.0, Y_EIXO - 34.0, 0.0),
             ("nacele_e", -X_MOTOR, Y_MOTOR - R_NACELE, Z_MOTOR), ("nacele_d", X_MOTOR, Y_MOTOR - R_NACELE, Z_MOTOR),
             ("ponta_e", -x_ponta, y_ponta, (le_p + te_p) / 2), ("ponta_d", x_ponta, y_ponta, (le_p + te_p) / 2),
             ("barriga_cauda", 0.0, Y_EIXO - R, z_cauda + 40), ("cone_cauda", 0.0, Y_EIXO - 21.0, z_cauda + 100)]
    return lista


def porta(n_toneis):
    """A porta 1E (a da escada): o x do casco na soleira, a altura da soleira e o z do meio do vão (px, espaço do avião)."""
    f, _ = TONEIS[n_toneis]
    z_ponta = -L_TONEL_ASA / 2 - f * L_TONEL - L_NARIZ
    return (-math.sqrt(R ** 2 - SOLEIRA ** 2), Y_EIXO + SOLEIRA, z_ponta + 95.5)


def centro(n_toneis):
    """O meio do avião (px): entre a ponta do nariz e o fim da cauda, na altura do eixo (o "grupo" da ficha: a distância do
    desenho conta dele)."""
    f, t = TONEIS[n_toneis]
    z_ponta = -L_TONEL_ASA / 2 - f * L_TONEL - L_NARIZ
    z_fim = L_TONEL_ASA / 2 + t * L_TONEL + L_CAUDA
    return (0.0, Y_EIXO, (z_ponta + z_fim) / 2)


def meta(tipo, papel, m, massa, extras=None):
    """O META de um tipo de avião (o lab/tipos_java.py escreve a ficha): a categoria AVIAO, a família, o papel, as caixas da
    colisão (as do modelo) e as chances dos acessórios (as da prévia; quem sorteia é a montagem)."""
    return {"tipo": tipo, "categoria": "AVIAO", "familia": FAMILIA, "papel": papel, "massa": massa, "portas": 3 if papel == "NARIZ" else 0,
            "fundoSemRodas": 0, "amassa": True, "extras": extras or {}}
