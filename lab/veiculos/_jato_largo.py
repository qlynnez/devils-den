# -*- coding: utf-8 -*-
"""A FAMÍLIA JATO_LARGO (M4A2d, 08/10/2026: o INTERNACIONAL; o widebody bimotor da classe do 767 e do A330 de referência, sem marca
nem nome). O "_" do nome: o gerador não lê este arquivo como um veículo (lab/gera_carros.py, tipos_de_lab_veiculos); os tipos são os
aviao_jl_*.py desta pasta. A base (a seção, a montagem, o casco de placas, o desgaste, as formas) é a do lab/veiculos/_aviao.py
(docs/arquitetura/13-os-avioes.md): aqui ficam só os números e as peças que mudam no jato largo. Tudo é proposta do agente; a
palavra final é a foto no jogo.

O pedido do dono (08/10/2026, docs/design/01-capitulo-1-ambientacao.md): os aviões por tipo de voo, o internacional entre eles, com
as cores e os modelos variados, a ferrugem ("mais fina e menos": a regra do _aviao.py), os amassados e a destruição literal; o
jato de 60 m de envergadura deixa a posição vizinha vazia (a resposta à P2, "Vizinha fica vazia").

*** O MODELO ***
A fuselagem tem Ø 5,63 m (R = 45 px; o A330 tem 5,64), o eixo a 5,5 m do chão e a soleira das portas a 4,88 m. Os três
COMPRIMENTOS (o plano, 3.1) saem do número de tonéis de 6,5 m: 3 tonéis, 55,0 m; 4, 61,5 m; 5, 68,0 m (17, 18 e 19 seções). O trem
principal é o TRUQUE DE 4 RODAS (dois eixos de duas rodas de cada lado, a bitola de 10,5 m), o do nariz tem duas rodas; os motores são
grandes (a nacele de Ø 3,0 m). O centro de massa fica à frente das rodas da frente do truque nos 3 (o de nariz no chão desce o nariz).

*** A ASA AMARRADA AO COMPRIMENTO (a crítica, 20) ***
A asa de 47,6 m numa fuselagem de 68 m fica fora de proporção (a crítica, 20). Então a asa vai com o comprimento: o CURTO (3 tonéis,
55 m: o 767-300 tem 54,9 x 47,6) leva a ASA CURTA (47,6 m), que cabe na posição de 48 m do pátio internacional com a vizinha ocupada;
o MÉDIO e o LONGO (61,5 e 68 m: o A330-200 tem 58,8 x 60,3 e o A330-300, 63,7 x 60,3) levam a ASA LONGA (60,3 m com a aleta da
ponta), e a posição vizinha fica vazia (a escolha do dono, P2). Como: a asa tem 3 painéis de cada lado; o de dentro e o do meio são
os mesmos nas duas, e o de fora é um tipo para cada envergadura (AVIAO_JL_ASA_EXT_CURTA e _LONGA, com a textura própria: a crítica,
20). A aleta (o acessório "ponta_curva_cima"/"_baixo", o mesmo nome do jato_medio, que a Montagem liga pelo lado) é só da asa longa.
A envergadura de cada variante sai no FamiliasInternacionais.envergadura (a regra da vizinha da parte e2).

*** A TEXTURA (a crítica, 3, e o plano, 7.1; o teto da parte, 16 MB: medido 15,77 MB em 08/10/2026, depois da revisão) ***
- as peças planas grandes (as asas, o profundor, a deriva) e o MOTOR em MEIA ESCALA (a textura a um quarto; o motor não tem janela
  nem letra: a nacele lisa é a peça grande sem detalhe fino);
- a PINTURA 2 em meia resolução na fuselagem e na deriva (a faixa e a barriga são manchas grandes: um quarto da memória de cada
  variante; o jogo lê a textura pelo u e o v de 0 a 1, como as camadas 4 e 5 da ferrugem), com as caixas de UV em coordenadas pares
  (realinhar: o bloco 2 x 2 nunca junta duas caixas) e a redução bloco a bloco (pintura2_em_meia_resolucao): sem ela, 18,9 MB;
- as peças iguais dividindo a caixa de UV (as rodas, as pernas, os eixos, o piso, as poltronas, as cintas, a divisória em 4 pedaços e
  as faixas de cima e de baixo da antepara); o vidro de cada placa cortado no retângulo dos furos; a carenagem da barriga só onde a
  asa não a esconde;
- a largura da textura de cada seção com a pintura 2 em meia, a que dá a menor com as caixas pares (LARGURA);
- a metade das marcas dos amassados (MARCAS: a seção do widebody tem o dobro das peças da do jato médio);
- as variantes da pintura 2 são as mínimas que os esquemas pedem (2 no casco, 4 na deriva, 1 na nacele: o plano pedia 3 e 6).

As convenções são as do _aviao.py: pixels (16 por bloco), Y para cima, a frente em -Z, a direita em +X; o espaço do avião com o chão
em 0 (o D0, com os pneus) e o z = 0 no meio do tonel da asa. Sem palavra, sem letra, sem número, sem matrícula, sem logotipo.
"""
import copy
import math
import os
import sys
import zlib

import numpy as np

_AQUI = os.path.dirname(os.path.abspath(__file__))
_LAB = os.path.dirname(_AQUI)

# ⚠ as constantes vêm ANTES do import do _aviao (o aviso do _trem.py e do _aviao.py: o gerador, rodando como script, lê esta pasta de
# novo durante o import)
FAMILIA = "jato_largo"
R = 45.0            # o raio de fora da fuselagem (Ø 90 px = 5,63 m)
T = 2               # a grossura das placas
N = 36              # as placas da volta (10 graus cada: com 30, a placa teria 10 px e o casco ficaria facetado)
Y_EIXO = 88         # o eixo da fuselagem acima do chão (D0): 5,5 m
SOLEIRA = -10.0     # o piso da cabine e a soleira das portas, do eixo: a soleira a 78 px (4,88 m; o plano, 6.4: de 4,6 a 5,4 m)
Y_JANELA = 10.0     # o meio das janelas, do eixo (1,25 m acima do piso): a mesma altura do jato_medio (os padrões do casco a usam)
PASSO_JANELA = 8
PONTA = 12          # a ponta de cada seção que vira a ruptura (px)
# os comprimentos das seções do casco (px): 3, 4 ou 5 tonéis dão 55,0 / 61,5 / 68,0 m
L_NARIZ, L_TONEL, L_TONEL_ASA, L_CAUDA = 176, 104, 176, 216
# os tonéis à frente e atrás da asa, por quantos tonéis o avião tem (o médio põe o tonel a mais à frente: com 2 e 2, o centro de massa
# ficava em cima das rodas da frente do truque, e o avião de nariz no chão ficava de pé, reto, nelas)
TONEIS = {3: (2, 1), 4: (3, 1), 5: (3, 2)}
# a ASA: o diedro, o plano da corda na raiz (do chão), os cortes dos painéis (s: a distância ao eixo, ao longo do plano do diedro)
DIEDRO = 5.5
Y_RAIZ = 56.0
S_RAIZ, S_Q1, S_Q2 = 26, 160, 300
# (as pontas: o painel de fora com a largura par; com o meio em meio px, a meia escala espichava a peça de largura ímpar 0,5 px por
# cima da vizinha, no mesmo plano: o TrensTest)
S_PONTA_CURTA, S_PONTA_LONGA = 380, 480
LE_RAIZ, TE_RAIZ = -84.0, 84.0
FLECHA_LE = 31.5            # a flecha do bordo de ataque (graus)
FLECHA_TE = (2.0, 22.0)     # a do bordo de fuga no painel de dentro e no do meio (graus)
CORDA_PONTA_CURTA, CORDA_PONTA_LONGA = 40.0, 39.0
# as grossuras dos 3 painéis (px, pares): a barra do bordo de cada painel tem a grossura dele + 2, e não pode cair no plano da pele do
# painel de dentro (a grossura de dentro != a de fora + 2: o AvioesBaseTest achou isso no jato médio)
T_ASA_INT, T_ASA_MEIO, T_ASA_EXT = 14, 10, 6
# a aleta da asa longa (a ponta curva do jato largo: de pé, com flecha, que afina) e o quanto ela abre para fora do plano da asa
# (graus: o diedro a deita para dentro; com 12, ela fica 6,5 graus para fora da vertical)
ALETA_ALTURA, ALETA_FLECHA, ALETA_ABERTURA = 44, 40.0, 12.0
# o motor (a nacele de Ø 3,0 x 5,75 m e o bocal) e o trem
X_MOTOR, Y_MOTOR, Z_MOTOR = 149.4, 35.0, -15.0
R_NACELE = 24.0
N_NACELE = 20
X_PRINCIPAL, Z_PRINCIPAL = 84.0, 45.0
RAIO_PRINCIPAL, RAIO_NARIZ = 11, 9
EIXOS_DO_TRUQUE = 16        # a meia distância entre os dois eixos do truque (px: 2 m entre eles)
RODAS_DO_EIXO = 11          # a meia distância entre as duas rodas de cada eixo (px)
D_TREM_NARIZ = 92           # o trem do nariz a 92 px (5,75 m) da ponta
# o profundor (o diedro de 6 graus) e a deriva
DIEDRO_P = 6.0

if _AQUI not in sys.path:
    sys.path.insert(0, _AQUI)
if _LAB not in sys.path:
    sys.path.insert(0, _LAB)
import _aviao as av  # noqa: E402

# o desgaste com a geometria do jato largo (as chances são as do _aviao.GRAUS, iguais para toda família): feito na primeira seção (o
# _aviao pode estar ainda carregando quando este arquivo carrega: o aviso de cima)
_REGRA = []


def regra():
    if not _REGRA:
        _REGRA.append(av.RegraDoDesgaste(raio=R, lado=12.0, cada_placa=6, passo_z=32, fontes_y=(-24.0, 26.0), raio_da_nacele=R_NACELE,
                                         alcance_da_fuligem=240.0))
    return _REGRA[0]


# ============================================================================================================== a base


def preparar(m, papel, meia=False):
    """O preparar do _aviao.py com a geometria do jato largo (m.desgaste) e as formas com os números dele (forma_propria). 'meia':
    a meia escala também numa peça que o _aviao.py não põe nela (o motor: a crítica, 3)."""
    av.preparar(m, papel)
    m.desgaste = regra()
    m.forma_propria = forma_propria
    if meia:
        m.antes_de_empacotar = av.meia_escala
    if papel in ("nariz", "fuselagem", "cauda", "deriva"):
        # a pintura 2 em meia resolução (a crítica, 3: um quarto da memória de cada variante; as 4 da deriva eram 43% da textura
        # dela), depois da arte do _aviao.py. O motor fica com a dele (1 variante, a nacele). Antes da arte, as caixas de UV vão
        # para coordenadas pares (realinhar): o texel da meia nunca junta duas caixas
        pos = m.pos_pintura

        def pos_pintura(mm, pos=pos):
            realinhar(mm)
            pos(mm)
            pintura2_em_meia_resolucao(mm)
            escrever_referencia(mm)
        m.pos_pintura = pos_pintura
    return m


# a parte das marcas dos amassados (os adesivos: o vinco, a mossa, a tinta raspada) que fica no jato largo (a crítica, 3: "contar os
# amassados no orçamento"). As formas do _aviao.py marcam uma fração das peças da zona, e a seção do widebody tem o dobro das peças da
# do jato médio: as marcas eram 26% da textura do nariz e 16% da cauda. Com a metade, a mesma conta de marcas por seção do jato médio.
# Proposta do agente
MARCAS = 0.5


def forma_propria(pecas, zona, forma, m, meio):
    """As formas dos amassados do _aviao.py com os números do jato largo: o forma_propria de lá lê o raio, as placas da volta e o
    raio da nacele do jato médio (a caverna à mostra da ruptura, o teto afundado, a carenagem aberta); aqui ele roda com os nossos
    (trocados só durante a chamada e devolvidos no fim). Das marcas (os adesivos), fica a parte MARCAS (pelo nome: o mesmo
    sorteio toda vez)."""
    antes = (av.R, av.N, av.R_NACELE)
    av.R, av.N, av.R_NACELE = R, N, R_NACELE
    try:
        saida = av.forma_propria(pecas, zona, forma, m, meio)
    finally:
        av.R, av.N, av.R_NACELE = antes
    return [c for c in saida if c.get("classe") != "adesivo" or (zlib.crc32(f"marca/{m.nome}/{c['nome']}".encode("utf-8")) & 0xFFFF) < MARCAS * 0x10000]


# ⛑ 08/10/2026 (a revisão do M4A2d): A PINTURA 2 EM MEIA RESOLUÇÃO. O texel da meia cobre 2 x 2 da pintura, e o jogo lê pelo texel
# mais perto (o mesmo a 10 e a 40 m). Antes, as caixas de UV ficavam em qualquer coordenada, e o bloco 2 x 2 juntava texels de duas
# caixas vizinhas no PNG: a cor 2 de uma placa vazava na vizinha (riscos azuis no branco e brancos no azul nos cones do nariz e da
# cauda, de 1 a 20% a mais na faixa) e a borda de uma caixa ímpar ficava sem a cor (a emenda cinza na deriva, 10% de buracos). Agora:
# - REALINHAR: as caixas de UV dessas seções vão para coordenadas PARES, cada uma num bloco 2 x 2 só dela (o empacotar numa grade de
#   meia resolução; a caixa de largura ímpar paga a coluna de folga). Nenhum bloco junta duas caixas;
# - o texel da meia olha só os texels de FACE do bloco (os da folga, que o jogo nunca lê, não contam) e fica opaco se a metade ou mais
#   deles tem a variante, e só se nenhum deles é transparente na pintura (o furo da janela, a beira rasgada: a cor 2 nunca cai num
#   buraco; a moldura de 1 px dos detalhes cobre a beira da janela), a não ser o buraco escondido (m.p2_escondido: na deriva, o
#   recorte da planta debaixo da barra do bordo de ataque e por cima do leme). Assim a meia só erra no bloco em que a variante cheia
#   muda (a borda da faixa, até 1 px) ou que tem um buraco: o InternacionalTest compara com a cheia (escrever_referencia) e não aceita
#   erro fora disso.
PINTURA2_FATOR = 2
# a LARGURA da textura de cada seção com a pintura 2 em meia (px; a altura, a que couber, em múltiplos de 16): a de menor textura com
# as caixas em coordenadas pares, medida de 256 a 1024 (08/10/2026; o tonel da asa era 768: com as caixas pares, 416 x 272 dá 8% a
# menos que 768 x 160). As outras seções ficam em 512. Proposta do agente
LARGURA = {"nariz": 640, "tonel": 704, "tonel_asa": 416, "cauda": 512, "deriva": 352}
# a variante cheia de cada seção com a pintura 2 em meia (1 bit: tem ou não tem), a referência do InternacionalTest (fora do mod:
# os testes não entram no jar)
REFERENCIA = os.path.join(_LAB, os.pardir, "mods", "carros", "src", "test", "resources", "pintura2_cheia")


def _empacotar_par(cubos, largura, ordem):
    """O am.empacotar_mapa (o dos aviões: só as faces que se desenham pedem lugar) numa grade de MEIA resolução: a caixa começa em
    coordenada par e ocupa os blocos 2 x 2 que as faces dela tocam (a face de medida ímpar paga a folga até o par). Devolve a altura
    usada (px da textura)."""
    meia = largura // 2
    alto_max = 2048
    ocupado = np.zeros((alto_max, meia), bool)
    usado = 0
    for c in sorted(cubos, key=av.am.ORDENS[ordem]):
        rs = av.am.retangulos_das_faces(c)
        if not rs:
            c["uv"] = [0, 0]
            continue
        du0 = min(r[0] for r in rs)
        dv0 = min(r[1] for r in rs)
        celulas = []
        for du, dv, rw, rh in rs:
            a, b = du - du0, dv - dv0
            celulas.append((a // 2, b // 2, -(-(a + rw) // 2) - a // 2, -(-(b + rh) // 2) - b // 2))
        larg = max(x + w for x, _, w, _ in celulas)
        alt = max(y + h for _, y, _, h in celulas)
        if larg > meia:
            raise ValueError(f"o cubo {c['nome']} pede {2 * larg} de largura na textura (o modelo tem {largura})")
        lim = min(alto_max, usado + alt + 1)
        integ = np.zeros((lim + 1, meia + 1), np.int32)
        integ[1:, 1:] = ocupado[:lim].cumsum(0).cumsum(1)
        livre = np.ones((lim - alt + 1, meia - larg + 1), bool)
        for x, y, w, h in celulas:
            y0 = np.arange(lim - alt + 1)[:, None] + y
            x0 = np.arange(meia - larg + 1)[None, :] + x
            livre &= (integ[y0 + h, x0 + w] - integ[y0, x0 + w] - integ[y0 + h, x0] + integ[y0, x0]) == 0
        pos = np.argwhere(livre)
        v, u = (int(pos[0][0]), int(pos[0][1])) if len(pos) else (usado, 0)
        for x, y, w, h in celulas:
            ocupado[v + y:v + y + h, u + x:u + x + w] = True
        c["uv"] = [2 * u - du0, 2 * v - dv0]
        usado = max(usado, v + alt)
    return 2 * usado


def realinhar(m):
    """As caixas de UV em coordenadas PARES (o _empacotar_par, nas mesmas quatro ordens do am.empacotar, com a de menor altura) e a
    pintura de novo (o am.pintar: a arte de cada face sai do nome dela, não do lugar no PNG; a mesma de antes, em outro lugar). Só as
    seções com a pintura 2 em meia passam por aqui (o gera_carros.gerar já empacotou e pintou: o _aviao.py e o amassados.py não
    mudam, e os outros tipos saem byte a byte iguais)."""
    proprios = [c for c in m.cubos if "uv_de" not in c]
    melhor = None
    for ordem in ("alto", "contorno", "largo", "maior_ret"):
        usado = _empacotar_par(proprios, m.lado, ordem)
        if melhor is None or usado < melhor[0]:
            melhor = (usado, [list(c["uv"]) for c in proprios])
    for c, uv in zip(proprios, melhor[1]):
        c["uv"] = uv
    for c in m.cubos:
        if "uv_de" in c:
            dono = c["uv_de"]
            while "uv_de" in dono:
                dono = dono["uv_de"]
            c["uv"] = list(dono["uv"])
    m.linhas_usadas = melhor[0]
    m.altura_textura = max(16, -(-melhor[0] // 16) * 16)
    m.texturas = av.am.pintar(m, av.gc)


def mascara_das_faces(m):
    """Os texels de FACE do PNG (as regiões das faces que se desenham, dos cubos com a caixa própria) e, em cada um, o índice do
    cubo dono (-1 fora das faces)."""
    H, W = m.texturas[0].shape[:2]
    dono = np.full((H, W), -1, np.int32)
    for i, c in enumerate(m.cubos):
        if "uv_de" in c:
            continue
        reg = av.gc.regioes(c)
        for f, mat in c["faces"].items():
            if mat == "nada" or av.gc.face_nula(c, f):
                continue
            u0, v0, u1, v1 = reg[f]
            if u1 > u0 and v1 > v0:
                dono[v0:v1, u0:u1] = i
    return dono


def buracos_escondidos(m):
    """Os texels do PNG em que o m.p2_escondido (a função do ponto da face, no tamanho de verdade) diz que um buraco da pintura fica
    escondido (a cor 2 pode passar nele); sem a função, nenhum."""
    H, W = m.texturas[0].shape[:2]
    saida = np.zeros((H, W), bool)
    fn = getattr(m, "p2_escondido", None)
    if fn is None:
        return saida
    for c in m.cubos:
        if "uv_de" in c:
            continue
        reg = av.gc.regioes(c)
        for f, mat in c["faces"].items():
            if mat == "nada" or av.gc.face_nula(c, f):
                continue
            u0, v0, u1, v1 = reg[f]
            if u1 <= u0 or v1 <= v0:
                continue
            P, _ = av.pontos_da_face(c, f)
            saida[v0:v1, u0:u1] = fn(P[:v1 - v0, :u1 - u0] * m.escala)
    return saida


def pintura2_em_meia_resolucao(m):
    """As variantes da pintura 2 (m.pintura2_variantes, do pos_pintura do _aviao.py) em meia resolução, bloco a bloco (o comentário
    de cima): o L é a média dos texels com a variante (o tom da pintura, que o jogo tinge com a cor 2). Guarda as cheias em
    m.pintura2_cheias (a referência do teste)."""
    base = m.texturas[0]
    f = PINTURA2_FATOR
    H, W = base.shape[:2]
    h, w = H // f, W // f

    def blocos(a):
        return a[:f * h, :f * w].reshape(h, f, w, f)
    dono = mascara_das_faces(m)
    rosto = blocos(dono >= 0)
    # o realinhar garante: nenhum bloco com texels de face de dois cubos
    d = blocos(dono)
    menor = np.where(rosto, d, np.iinfo(np.int32).max).min(axis=(1, 3))
    maior = np.where(rosto, d, -1).max(axis=(1, 3))
    if (rosto.any(axis=(1, 3)) & (menor != maior)).any():
        raise ValueError(f"{m.nome}: um bloco 2 x 2 da pintura 2 junta duas caixas de UV (o realinhar)")
    opaco = rosto & blocos(base[..., 3] > 0)
    # os BURACOS (o texel de face transparente na pintura: o furo da janela, a beira rasgada, o recorte da planta): o texel da meia que
    # toca um fica sem a cor 2 (a moldura de 1 px dos detalhes cobre a beira da janela), a não ser no buraco ESCONDIDO (m.p2_escondido,
    # pelo ponto: na deriva, o recorte dentro da planta, debaixo da barra do bordo de ataque ou por cima do leme), que não conta. Sem
    # isso, a dobradiça do leme saía num tracejado claro no meio da cor da cauda; com todo recorte valendo, a cor 2 passava 1 texel na
    # frente da barra do bordo de ataque, em dentes
    buraco = rosto & ~opaco & ~blocos(buracos_escondidos(m))
    conta = opaco.sum(axis=(1, 3))
    valido = (conta > 0) & ~buraco.any(axis=(1, 3))
    reduzidas = []
    for v in m.pintura2_variantes:
        marca = blocos(v[..., 3] > 0) & rosto
        n = marca.sum(axis=(1, 3))
        soma = (blocos(v[..., 0]).astype(float) * marca).sum(axis=(1, 3))
        ok = valido & (2 * n >= conta)
        val = np.clip(np.round(soma / np.maximum(n, 1)), 0, 255).astype(np.uint8)
        out = np.zeros((h, w, 4), np.uint8)
        for i in range(3):
            out[..., i] = np.where(ok, val, 0)
        out[..., 3] = np.where(ok, 255, 0)
        reduzidas.append(out)
    m.pintura2_cheias = m.pintura2_variantes
    m.pintura2_variantes = reduzidas


def escrever_referencia(m):
    """A variante cheia (m.pintura2_cheias) de cada k em REFERENCIA/<tipo>_pintura2_<k>.png, 1 bit (branco: tem a variante); as de
    k a mais, de antes, saem."""
    from PIL import Image
    os.makedirs(REFERENCIA, exist_ok=True)
    cheias = getattr(m, "pintura2_cheias", [])
    for k, v in enumerate(cheias, 1):
        Image.fromarray(np.where(v[..., 3] > 0, 255, 0).astype(np.uint8), "L").convert("1").save(
            os.path.join(REFERENCIA, f"{m.nome}_pintura2_{k}.png"), optimize=True)
    for k in range(len(cheias) + 1, 16):
        velho = os.path.join(REFERENCIA, f"{m.nome}_pintura2_{k}.png")
        if os.path.exists(velho):
            os.remove(velho)


def zona_do_casco(k, z0, z1, frente, tras):
    return av.zona_do_casco(k, z0, z1, frente, tras, n=N)


def anel(m, nome, za, zb, ra, rb, ca, cb, **kw):
    kw.setdefault("n", N)
    return av.anel(m, nome, za, zb, ra, rb, ca, cb, **kw)


def caixas_do_cilindro(z0, z1, cy=0.0, r=R):
    return av.caixas_do_cilindro(z0, z1, cy, r)


def piso(m, z0, z1, nome="piso", perfil=None, z_ref=0.0):
    """O piso da cabine (na soleira): faixas de 8 px que dividem a caixa de UV. Com o 'perfil' (o do nariz ou o da cauda; 'z_ref':
    o z da distância 0 dele), cada faixa cabe dentro da casca na ponta mais estreita dela (⛑ 08/10/2026, a revisão: no nariz, o piso
    de 80 px saía até 2,8 px para fora do cone, de d = 56 a d = 71)."""
    z = z0
    i = 0
    while z < z1 - 1e-6:
        passo = min(8, z1 - z)
        pontos = [(R, 0.0)] if perfil is None else [_no_perfil(perfil, zz - z_ref) for zz in (z, z + passo / 2, z + passo)]
        meia = math.floor(min(math.sqrt((r - T) ** 2 - (SOLEIRA - c) ** 2) for r, c in pontos)) - 1
        av.peca(m, f"{nome}_{i}", (0, SOLEIRA, z + passo / 2), (2 * meia, 0, passo), None, {"c": "interior_aviao"}, uv=f"piso/{passo}x{meia}")
        z += passo
        i += 1


# as fileiras de poltronas do widebody (2 + 4 + 2): o x do meio e a largura de cada bloco
BLOCOS_DE_POLTRONAS = ((-30, 16), (0, 30), (30, 16))


def poltronas(m, z0, z1, nome="poltrona"):
    """As fileiras de poltronas (2 + 4 + 2, a cada 13 px), só de perto: o grupo "perto_poltronas" some a mais de 48 m."""
    m.grupo("perto_poltronas", (0, 0, 0))
    z = z0 + 4
    i = 0
    faces = {f: "assento" for f in "nslocb" if f != "b"}
    while z + 9 <= z1 - 2:
        for j, (x, larg) in enumerate(BLOCOS_DE_POLTRONAS):
            av.peca(m, f"{nome}_{i}_{j}", (x, SOLEIRA + 3, z + 2.5), (larg, 6, 5), None, faces, "perto_poltronas", uv=f"poltrona{larg}/assento")
            av.peca(m, f"{nome}_encosto_{i}_{j}", (x, SOLEIRA + 9, z + 6), (larg, 6, 2), None, faces, "perto_poltronas",
                    uv=f"poltrona{larg}/encosto")
        z += 13
        i += 1


def vidros(m, pecas):
    """O VIDRO das janelas (o _aviao.vidros: os planos do vidro inteiro e do trincado no meio da grossura das placas com janela),
    com cada plano cortado no retângulo dos furos da placa dele (a crítica, 3: o plano da placa inteira pagava a textura da placa
    toda, e o vidro só aparece no furo)."""
    antes = len(m.cubos)
    av.vidros(m, pecas)
    for v in list(m.cubos[antes:]):
        if not v.get("vidro_de"):
            continue
        P, _ = av.pontos_da_face(v, "c")
        furo, _ = m.arte.furo(P)
        if not furo.any():
            # o plano do vidro (no meio da grossura) não pega furo nenhum (a beira da janela só na face de fora): o pos_pintura o
            # deixaria todo transparente; sai (o inteiro e o trincado juntos: o furo é o mesmo)
            m.cubos.remove(v)
            continue
        linhas = np.nonzero(furo.any(axis=1))[0]
        colunas = np.nonzero(furo.any(axis=0))[0]
        # a face de cima: a coluna u no x (do "ate" para trás) e a linha no z (do "ate" para trás): lab/amassados.py, EIXOS_UV
        x1, z1 = v["ate"][0], v["ate"][2]
        v["de"][0], v["ate"][0] = round(x1 - (colunas.max() + 1), 3), round(x1 - colunas.min(), 3)
        v["de"][2], v["ate"][2] = round(z1 - (linhas.max() + 1), 3), round(z1 - linhas.min(), 3)


def plano_dividido(m, nome, centro, larg, alto, face, uv):
    """Um plano liso do interior (a divisória do nariz: a cor lisa com o grão) em 4 pedaços iguais que dividem a caixa de UV."""
    cx, cy, cz = centro
    for i, (dx, dy) in enumerate(((-1, -1), (1, -1), (-1, 1), (1, 1))):
        av.peca(m, f"{nome}_{i}", (cx + dx * larg / 4, cy + dy * alto / 4, cz), (larg / 2, alto / 2, 0), None, {face: "interior_aviao"}, uv=uv)


# a altura das faixas da antepara (px)
ANTEPARA_FAIXA = 8


def antepara(m, z_ref, d):
    """A ANTEPARA de pressão (o fundo da cabine, atrás da última fileira) na distância 'd' do PERFIL_CAUDA ('z_ref': o z da distância
    0): um disco em degraus, faixas de pé de ANTEPARA_FAIXA px de alto (a face "n", para a cabine) centradas no eixo do cone ali,
    cada uma da largura que cabe dentro da casca (o raio de dentro, menos meio px) na beira mais longe do eixo; as faixas de cima e
    de baixo do mesmo tamanho dividem a caixa de UV. ⛑ 08/10/2026, a revisão: o quadrado de 80 x 80 saía de 12 a 14 px (0,8 m)
    para fora do cone da cauda nas quatro diagonais, à vista de todo lado."""
    r, cy = _no_perfil(PERFIL_CAUDA, d)
    dentro = r - T - 0.5
    j = 0
    while (j + 1) * ANTEPARA_FAIXA <= dentro:
        meia = math.floor(math.sqrt(dentro ** 2 - ((j + 1) * ANTEPARA_FAIXA) ** 2))
        for s, lado in ((-1, "b"), (1, "c")):
            av.peca(m, f"antepara_{j}{lado}", (0, cy + s * (j + 0.5) * ANTEPARA_FAIXA, z_ref + d), (2 * meia, ANTEPARA_FAIXA, 0), None,
                    {"n": "interior_aviao"}, uv=f"antepara/{meia}")
        j += 1


def cinta(m, z, lado):
    """A cinta de emenda do _aviao.py no raio do jato largo (a face de fora 1,5 px abaixo da pele, dentro da espessura das placas)."""
    av.cinta(m, z, r=R, lado=lado)


# ============================================================================================================== o nariz

# o perfil do nariz (a distância da ponta, o raio de fora, o centro do eixo; px): o radome desce ~0,8 m, o nariz do widebody é
# mais rombudo que o do jato médio
PERFIL_NARIZ = ((0, 3.0, -13.0), (4, 10.0, -12.3), (11, 17.5, -10.6), (21, 24.5, -8.5), (33, 30.5, -6.4), (47, 35.5, -4.4),
                (63, 39.5, -2.6), (80, 42.5, -1.2), (98, 44.4, -0.3), (118, R, 0.0))
FIM_DO_CONE = 118
# os vidros da cabine: (de, até) da ponta e (de, até) do ângulo (graus a partir do alto, + à direita)
CABINE = ((44, 56, 3, 30), (44, 56, -30, -3), (50, 62, 34, 56), (50, 62, -56, -34), (63, 72, 52, 68), (63, 72, -68, -52))
# a porta 1E e a 1D (de, até) da ponta; as janelas atrás dela
PORTA_1 = (136, 153)
JANELAS_DO_NARIZ = (161.5, 169.5)


def _no_perfil(perfil, d):
    """O raio e o centro do perfil na distância d."""
    ds = [p[0] for p in perfil]
    return float(np.interp(d, ds, [p[1] for p in perfil])), float(np.interp(d, ds, [p[2] for p in perfil]))


def cabine_furo(P, z_ponta):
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
        mo |= (d >= d0 - 1.2) & (d <= d1 + 1.2) & (ang >= a0 - 2.5) & (ang <= a1 + 2.5)
    return mo


def placas_da_porta(y0, y1, n=N):
    """As placas (k) da volta que cruzam a faixa de altura da porta (y0 a y1, do eixo), dos dois lados."""
    a_alto = math.degrees(math.acos(max(-1.0, min(1.0, y1 / R))))
    a_baixo = math.degrees(math.acos(max(-1.0, min(1.0, y0 / R))))
    passo = 360.0 / n
    ks = set()
    for k in range(n):
        lo, hi = k * passo - passo / 2, k * passo + passo / 2
        # o lado direito (de a_alto a a_baixo a partir do alto) e o esquerdo (o mesmo, de 360 para trás)
        if hi >= a_alto - 1 and lo <= a_baixo + 1:
            ks.add(k)
        if hi >= 360 - a_baixo - 1 and lo <= 360 - a_alto + 1:
            ks.add(k)
    return ks


def nariz(nome):
    """O NARIZ (11 m): o radome, a cabine com os vidros, o anel reto com as portas 1E e 1D (abrem: os grupos "porta_esquerda" e
    "porta_direita", a dobradiça na frente) e duas janelas, o trem do nariz (acessório "trem", e o quebrado), o escorregador
    (acessório) e a cinta de trás. A origem: o eixo, no meio do comprimento."""
    m = av.gc.Modelo(nome, lado=LARGURA["nariz"])
    preparar(m, "nariz")
    zp = -L_NARIZ / 2
    zt = L_NARIZ / 2
    a = m.arte
    porta = (zp + PORTA_1[0], zp + PORTA_1[1], SOLEIRA, SOLEIRA + 31)
    a.portas = [porta + (-1,), porta + (1,)]
    a.janelas = [zp + d for d in JANELAS_DO_NARIZ]
    a.furos = [lambda P: cabine_furo(P, zp)]
    a.molduras = [lambda P: cabine_moldura(P, zp)]
    a.padroes = av.padroes_do_casco(zp + 76)
    cascos = []
    perfil = av.subdividir(PERFIL_NARIZ)
    for i in range(len(perfil) - 1):
        d0, r0, c0 = perfil[i]
        d1, r1, c1 = perfil[i + 1]
        n = 18 if max(r0, r1) < 20 else N

        def zona(k, z0, z1, d1=d1, n=n):
            if d1 <= 63:
                return "frente"
            ang = (k * 360.0 / n) % 360
            return "teto" if ang <= 36 or ang >= 324 else None
        cascos += anel(m, f"cone{i}_", zp + d0, zp + d1, r0, r1, c0, c1, n=n, zona_de=zona, ancora="b")
    av.peca(m, "radome_ponta", (0, PERFIL_NARIZ[0][2], zp + 0.5), (6, 6, 1), None, {"n": "casco"}, zona="frente", pintavel=True)
    # o anel reto: começa 1 px dentro do cone (cobre a fresta da junta), cortado nas portas e na ponta de trás (a ruptura)
    d0 = FIM_DO_CONE - 1
    cortes = av.faixas_de_z(L_NARIZ - d0, [PORTA_1[0] - d0, PORTA_1[1] - d0, L_NARIZ - PONTA - d0])
    porta_k = placas_da_porta(porta[2], porta[3])

    def zona_reta(k, z0, z1):
        return zona_do_casco(k, z0, z1, None, zt - PONTA)

    feitas = anel(m, "reto_", zp + d0, zt, R, R, 0, 0, cortes=cortes, zona_de=zona_reta, ancora="b")
    for c in feitas:
        z_meio = (c["de"][2] + c["ate"][2]) / 2
        if c["k"] in porta_k and porta[0] <= z_meio <= porta[1]:
            lado = -1 if c["k"] * 360.0 / N > 180 else 1
            P, _ = av.pontos_da_face(c, "c")
            dentro, _ = av.contorno(P, porta[0], porta[1], porta[2], porta[3], lado)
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
    m.grupo("porta_esquerda", (-xm, SOLEIRA + 15, porta[0]))
    m.grupo("porta_direita", (xm, SOLEIRA + 15, porta[0]))
    for c in cascos:
        c["pintavel"] = True
    vidros(m, [c for c in cascos if c in m.cubos])
    piso(m, zp + 56, zt, perfil=PERFIL_NARIZ, z_ref=zp)
    poltronas(m, zp + PORTA_1[1] + 2, zt)
    plano_dividido(m, "divisoria", (0, SOLEIRA + 18, zp + 80), 64, 36, "n", "divisoria")
    av.peca(m, "painel", (0, SOLEIRA + 9, zp + 50), (32, 8, 6), None, {"c": "interior_aviao", "n": "interior_aviao", "s": "interior_aviao"})
    cinta(m, zt, "tras")
    trem_do_nariz(m, zp + D_TREM_NARIZ)
    escorregador(m, porta)
    av.grupos_do_carro(m)
    m.caixas = (av.caixas_do_cone(PERFIL_NARIZ, zp, zt) + [av.nucleo()] + caixas_do_trem_do_nariz(zp + D_TREM_NARIZ)
                + [av.caixa_do_grupo(m, "extra_trem_quebrado", "trem_quebrado")])
    return m


def trem_do_nariz(m, z):
    """O trem do nariz (o acessório "trem": a perna e as duas rodas, os pneus e os aros nos grupos "rodas_n" e "aros_n") e o
    QUEBRADO (o acessório "trem_quebrado": a perna deitada para trás e as rodas tortas debaixo do nariz)."""
    chao = -Y_EIXO
    r_baixo, c_baixo = _no_perfil(PERFIL_NARIZ, z + L_NARIZ / 2)
    fundo = c_baixo - r_baixo + 4
    m.grupo("extra_trem", (0, 0, z))
    m.grupo("rodas_n", (0, 0, z), pai="extra_trem")
    m.grupo("aros_n", (0, 0, z), pai="extra_trem", oculto=True)
    alto = int(round(fundo - (chao + RAIO_NARIZ)))
    av.peca(m, "perna_n", (0, chao + RAIO_NARIZ + alto / 2, z), (4, alto, 4), None, {f: "aluminio" for f in "nslocb"}, "extra_trem")
    for lado, x in (("e", -6.0), ("d", 6.0)):
        av.roda_de_aviao(m, f"roda_n{lado}", (x, chao + RAIO_NARIZ, z), RAIO_NARIZ, 5, "rodas_n", "aros_n")
    m.grupo("extra_trem_quebrado", (0, 0, z))
    Rq = av.rot_x(math.radians(-72))
    av.peca(m, "perna_nq", (0, -R - 2.0, z + 12), (4, 30, 4), Rq, {f: "aluminio" for f in "nslocb"}, "extra_trem_quebrado")
    for lado, x in (("e", -6.0), ("d", 6.0)):
        av.peca(m, f"roda_nq{lado}", (x, -R - 5, z + 26), (5, 18, 18), av.rot_x(math.radians(-20)),
                {"n": "pneu", "s": "pneu", "c": "pneu", "b": "pneu", "l": "roda", "o": "roda"}, "extra_trem_quebrado", uv="roda9q/pneu")


def caixas_do_trem_do_nariz(z):
    chao = -Y_EIXO
    return [[-9, chao, z - 9, 9, chao + 2 * RAIO_NARIZ, z + 9, "trem"]]


def escorregador(m, porta):
    """O escorregador murcho (o acessório "escorregador"), da soleira da porta 1E até o chão: a lona amarela desbotada."""
    m.grupo("extra_escorregador", (0, 0, 0))
    z0, z1, y0, _ = porta
    x = -R - 1
    av.peca(m, "escorregador_0", (x - 8, y0 - 14, (z0 + z1) / 2 + 2), (2, 30, 16), av.rot_z(math.radians(-25)),
            {"o": "cor:B8963E", "l": "cor:9A7A34", "c": "cor:B8963E"}, "extra_escorregador")
    av.peca(m, "escorregador_1", (x - 30, -Y_EIXO + 12, (z0 + z1) / 2 + 4), (2, 36, 18), av.rot_z(math.radians(-62)),
            {"o": "cor:B8963E", "l": "cor:9A7A34", "c": "cor:B8963E"}, "extra_escorregador")


# ============================================================================================================== os tonéis


def tonel(nome, variante="a"):
    """O TONEL (6,5 m): o pedaço reto da fuselagem, de 3 a 5 por avião (o comprimento). Duas variantes (a crítica, 12), "a" e "b":
    as janelas cegas em lugares diferentes, a porta do porão só na "b" (a linha, do lado direito) e a antena de cima; a montagem
    ainda gira o tonel 180 graus em parte das vezes."""
    m = av.gc.Modelo(nome, lado=LARGURA["tonel"])
    preparar(m, "fuselagem")
    z0, z1 = -L_TONEL / 2, L_TONEL / 2
    a = m.arte
    centros = [-48 + PASSO_JANELA * i for i in range(13)]
    cegas = (2, 9) if variante == "a" else (5, 11)
    a.janelas = [z for i, z in enumerate(centros) if i not in cegas]
    if variante == "b":
        a.contornos = [(z0 + 30, z0 + 73, -38.0, -12.0, 1)]
    a.padroes = av.padroes_do_casco()
    cortes = av.faixas_de_z(L_TONEL, [PONTA, L_TONEL - PONTA])
    pecas = anel(m, "placa_", z0, z1, R, R, 0, 0, cortes=cortes, zona_de=lambda k, za, zb: zona_do_casco(k, za, zb, z0 + PONTA, z1 - PONTA))
    for c in pecas:
        c["pintavel"] = True
    vidros(m, pecas)
    piso(m, z0, z1)
    poltronas(m, z0, z1)
    cinta(m, z0, "frente")
    cinta(m, z1, "tras")
    if variante == "b":
        av.peca(m, "antena", (0, R + 4, 12), (2, 8, 10), av.rot_x(math.radians(-14)), {f: "aluminio" for f in "nslocb" if f != "b"}, zona="teto")
    av.grupos_do_carro(m)
    m.caixas = caixas_do_cilindro(z0, z1) + [av.nucleo()]
    return m


# a carenagem da barriga do tonel da asa (a raiz da asa entra nela): a meia largura, o fundo e o topo (do eixo), o z e o y em que a
# lateral acaba (a pele de baixo da raiz da asa: dali para cima, a asa esconde a lateral)
CARENAGEM = (48, -50, -24, -78, 78, -36)
# o topo da caixa do trem quebrado (px, do eixo): 2 px abaixo do fundo da caixa da asa de dentro em cima dele
TOPO_DO_TREM_QUEBRADO = -38
# a perna quebrada do trem principal: o ângulo para trás a partir do pé do toco (graus)
PERNA_CAIDA = 55.0


def tonel_asa(nome):
    """O TONEL DA ASA (11 m): o tonel reto com a carenagem da barriga (a raiz da asa entra nela), a porta 2 de cada lado (a linha, à
    frente da asa), o TREM PRINCIPAL de truque de 4 rodas (os acessórios "trem_e" e "trem_d": a perna, a viga do truque, os dois eixos
    e as quatro rodas de cada lado; os pneus e os aros nos grupos "rodas_e/_d" e "aros_e/_d"; e o quebrado de cada lado) e as cintas.
    A origem dele é o meio do avião (z = 0). A textura na largura da LARGURA (416)."""
    m = av.gc.Modelo(nome, lado=LARGURA["tonel_asa"])
    preparar(m, "fuselagem")
    z0, z1 = -L_TONEL_ASA / 2, L_TONEL_ASA / 2
    a = m.arte
    porta2 = (z0 + 6, z0 + 23)
    a.janelas = [float(z) for z in np.arange(z0 + 30, z1 - 4, PASSO_JANELA)]
    a.contornos = [(porta2[0], porta2[1], SOLEIRA, SOLEIRA + 31, lado) for lado in (-1, 1)]
    a.padroes = av.padroes_do_casco()
    cortes = av.faixas_de_z(L_TONEL_ASA, [PONTA, L_TONEL_ASA - PONTA])
    pecas = anel(m, "placa_", z0, z1, R, R, 0, 0, cortes=cortes, zona_de=lambda k, za, zb: zona_do_casco(k, za, zb, z0 + PONTA, z1 - PONTA))
    for c in pecas:
        c["pintavel"] = True
    vidros(m, pecas)
    piso(m, z0, z1)
    poltronas(m, z0 + 26, z1)
    cinta(m, z0, "frente")
    cinta(m, z1, "tras")
    xc, yb, yt, zc0, zc1, yl = CARENAGEM
    # em duas metades (a frente e a de trás: inteira, a caixa de UV passaria dos 512 de largura da textura), a lateral só debaixo da
    # asa (a crítica, 3: a faixa de cima fica dentro da raiz da asa) e as tampas da frente e de trás em cima dela
    zm = (zc0 + zc1) / 2
    for nome_c, za, zb, ponta in (("carenagem_frente", zc0, zm, "n"), ("carenagem_tras", zm, zc1, "s")):
        faces = {"b": "casco", "l": "casco", "o": "casco", ponta: "casco"}
        av.peca(m, nome_c, (0, (yb + yl) / 2, (za + zb) / 2), (2 * xc, yl - yb, zb - za), None, faces, pintavel=True, face_pintavel="b")
        z_t = za if ponta == "n" else zb
        av.peca(m, nome_c + "_tampa", (0, (yl + yt) / 2, z_t), (2 * xc, yt - yl, 0), None, {ponta: "casco"}, pintavel=True, face_pintavel=ponta)
    trem_principal(m)
    av.grupos_do_carro(m)
    m.caixas = (caixas_do_cilindro(z0, z1) + [[-xc, yb, zc0, xc, yt, zc1], av.nucleo()] + caixas_do_trem_principal()
                + [av.caixa_do_grupo(m, f"extra_trem_quebrado_{lado}", f"trem_quebrado_{lado}", TOPO_DO_TREM_QUEBRADO) for lado in ("e", "d")])
    return m


def trem_principal(m):
    """O trem principal de cada lado: a perna (de pé, do truque até 2 px dentro da pele de baixo da asa de dentro, onde ela fica
    presa), a viga do truque, os dois eixos e as quatro rodas (o truque de 4 rodas do widebody); o quebrado: o toco e a perna
    dobrada para trás com o truque, pendurada nele (a ponta acima do chão do D0: a regra do jato médio)."""
    chao = -Y_EIXO
    y_eixo = chao + RAIO_PRINCIPAL
    d = math.radians(DIEDRO)
    topo = Y_RAIZ - Y_EIXO + (X_PRINCIPAL - S_RAIZ) * math.tan(d) - T_ASA_INT / 2 + 2
    for lado, s in (("e", -1), ("d", 1)):
        g = f"extra_trem_{lado}"
        x = s * X_PRINCIPAL
        m.grupo(g, (x, 0, Z_PRINCIPAL))
        m.grupo(f"rodas_{lado}", (0, 0, 0), pai=g)
        m.grupo(f"aros_{lado}", (0, 0, 0), pai=g, oculto=True)
        alto = int(round(topo - (y_eixo + 2)))
        av.peca(m, f"perna_{lado}", (x, y_eixo + 2 + alto / 2, Z_PRINCIPAL), (6, alto, 6), None, {f: "aluminio" for f in "nslocb"}, g, uv="trem/perna")
        av.peca(m, f"viga_{lado}", (x, y_eixo + 2, Z_PRINCIPAL), (4, 4, 2 * EIXOS_DO_TRUQUE + 8), None, {f: "aluminio" for f in "nslocb"}, g,
                uv="trem/viga")
        for j, dz in enumerate((-EIXOS_DO_TRUQUE, EIXOS_DO_TRUQUE)):
            av.peca(m, f"eixo_{lado}{j}", (x, y_eixo, Z_PRINCIPAL + dz), (2 * RODAS_DO_EIXO + 4, 2, 2), None, {f: "aluminio" for f in "nslocb"}, g,
                    uv="trem/eixo")
            for k, dx in enumerate((-RODAS_DO_EIXO, RODAS_DO_EIXO)):
                av.roda_de_aviao(m, f"roda_{lado}{j}{k}", (x + dx, y_eixo, Z_PRINCIPAL + dz), RAIO_PRINCIPAL, 7, f"rodas_{lado}", f"aros_{lado}")
        # o quebrado: o toco e a perna dobrada para trás com o truque torto na ponta
        gq = f"extra_trem_quebrado_{lado}"
        m.grupo(gq, (x, 0, Z_PRINCIPAL))
        a_toco = math.radians(s * 16)
        av.peca(m, f"toco_{lado}", (x, topo - 7, Z_PRINCIPAL), (6, 14, 6), av.rot_z(a_toco), {f: "aluminio" for f in "nslocb"}, gq, uv="trem/toco")
        pe = (x + 7 * math.sin(a_toco), topo - 7 - 7 * math.cos(a_toco), Z_PRINCIPAL)
        a_perna = math.radians(PERNA_CAIDA)
        meio = (pe[0], pe[1] - 15 * math.cos(a_perna), pe[2] + 15 * math.sin(a_perna))
        av.peca(m, f"perna_caida_{lado}", meio, (6, 30, 6), av.rot_x(-a_perna), {f: "aluminio" for f in "nslocb"}, gq, uv="trem/caida")
        ponta = (pe[0], pe[1] - 30 * math.cos(a_perna), pe[2] + 30 * math.sin(a_perna))
        av.peca(m, f"viga_caida_{lado}", (ponta[0], ponta[1], ponta[2]), (4, 4, 2 * EIXOS_DO_TRUQUE + 8), av.rot_x(math.radians(-30)),
                {f: "aluminio" for f in "nslocb"}, gq, uv="trem/viga_caida")


def caixas_do_trem_principal():
    chao = -Y_EIXO
    largo = RODAS_DO_EIXO + 5
    longo = EIXOS_DO_TRUQUE + RAIO_PRINCIPAL + 1
    return [[-X_PRINCIPAL - largo, chao, Z_PRINCIPAL - longo, -X_PRINCIPAL + largo, chao + 2 * RAIO_PRINCIPAL + 2, Z_PRINCIPAL + longo, "trem_e"],
            [X_PRINCIPAL - largo, chao, Z_PRINCIPAL - longo, X_PRINCIPAL + largo, chao + 2 * RAIO_PRINCIPAL + 2, Z_PRINCIPAL + longo, "trem_d"]]


# ============================================================================================================== a cauda

# o perfil da cauda (a distância da junta da frente, o raio de fora, o centro do eixo): a barriga sobe (o "upsweep") e a coroa desce
# sempre um pouco (com a coroa reta, as placas de cima de dois anéis vizinhos ficavam no mesmo plano: o TrensTest)
PERFIL_CAUDA = ((0, R, 0.0), (60, R, 0.0), (100, 43.0, 1.6), (135, 37.0, 6.5), (165, 29.0, 12.5), (190, 19.5, 18.5), (206, 11.5, 22.0),
                (214, 6.0, 24.0))
PORTA_4 = (26, 43)


def cauda(nome):
    """A CAUDA (13,5 m): o anel reto com a porta 4 (a linha, dos dois lados) e as últimas janelas, o cone que sobe, a saída da
    unidade auxiliar e a cinta da frente. A deriva e os profundores são seções à parte."""
    m = av.gc.Modelo(nome, lado=LARGURA["cauda"])
    preparar(m, "cauda")
    zj = -L_CAUDA / 2
    a = m.arte
    a.janelas = [zj + d for d in (6, 14, 54, 62, 70, 78, 86)]
    a.contornos = [(zj + PORTA_4[0], zj + PORTA_4[1], SOLEIRA, SOLEIRA + 31, lado) for lado in (-1, 1)]
    a.padroes = av.padroes_do_casco()
    pecas = []
    perfil = [PERFIL_CAUDA[0]] + av.subdividir(PERFIL_CAUDA[1:])
    for i in range(len(perfil) - 1):
        d0, r0, c0 = perfil[i]
        d1, r1, c1 = perfil[i + 1]
        n = 18 if max(r0, r1) < 20 else N
        if i == 0:
            d1 = d1 + 1
            cortes = av.faixas_de_z(d1 - d0, [PONTA, PORTA_4[0], PORTA_4[1]])

            def zona(k, za, zb):
                return zona_do_casco(k, za, zb, zj + PONTA, None)
            feitas = anel(m, f"cone{i}_", zj + d0, zj + d1, r0, r1, c0, c1, n=n, cortes=cortes, zona_de=zona, ancora="a")
        else:
            def zona(k, za, zb, d1=d1, n=n):
                if d1 > 160:
                    return "traseira"
                ang = (k * 360.0 / n) % 360
                return "lado_d" if 36 < ang < 144 else "lado_e" if 216 < ang < 324 else None
            feitas = anel(m, f"cone{i}_", zj + d0, zj + d1, r0, r1, c0, c1, n=n, zona_de=zona, ancora="a")
        pecas += feitas
    for c in pecas:
        c["pintavel"] = True
    av.peca(m, "apu", (0, PERFIL_CAUDA[-1][2], zj + PERFIL_CAUDA[-1][0] + 1), (8, 8, 2), None,
            {"s": "escape", "c": "escape", "b": "escape", "l": "escape", "o": "escape"}, zona="traseira")
    vidros(m, pecas)
    piso(m, zj, zj + 90, perfil=PERFIL_CAUDA, z_ref=zj)
    poltronas(m, zj + PORTA_4[1] + 2, zj + 90)
    antepara(m, zj, 92)
    cinta(m, zj, "frente")
    av.grupos_do_carro(m)
    m.caixas = av.caixas_do_cone(PERFIL_CAUDA, zj, L_CAUDA / 2) + [av.nucleo()]
    return m


# ===================================================================================================== as peças planas


def _reta(s0, z0, s1, ang):
    """A linha de (s0, z0) até s1 com a flecha 'ang' (graus), com o comprimento inteiro (a barra do bordo: _aviao._len_int)."""
    return z0 + av._len_int(s1 - s0, (s1 - s0) * math.tan(math.radians(ang)))


def planta_da_asa():
    """A planta da asa (px; s: a distância do eixo do avião ao longo do plano do diedro, z: o do avião): a raiz em S_RAIZ (dentro
    da fuselagem e da carenagem), a quebra de dentro em S_Q1, a de fora em S_Q2, a ponta curta em S_PONTA_CURTA (a asa de 47,6 m) e
    a longa em S_PONTA_LONGA (60,3 m com a aleta). O bordo de ataque com FLECHA_LE; o de fuga quase reto no painel de dentro, com
    flecha no do meio, e o de fora de cada ponta afinando até a corda dela. As linhas de comprimento inteiro (as barras)."""
    le_q1 = _reta(S_RAIZ, LE_RAIZ, S_Q1, FLECHA_LE)
    le_q2 = _reta(S_Q1, le_q1, S_Q2, FLECHA_LE)
    te_q1 = _reta(S_RAIZ, TE_RAIZ, S_Q1, FLECHA_TE[0])
    te_q2 = _reta(S_Q1, te_q1, S_Q2, FLECHA_TE[1])
    le_c = _reta(S_Q2, le_q2, S_PONTA_CURTA, FLECHA_LE)
    le_l = _reta(S_Q2, le_q2, S_PONTA_LONGA, FLECHA_LE)
    te_c = te_q2 + av._len_int(S_PONTA_CURTA - S_Q2, le_c + CORDA_PONTA_CURTA - te_q2)
    te_l = te_q2 + av._len_int(S_PONTA_LONGA - S_Q2, le_l + CORDA_PONTA_LONGA - te_q2)
    return {"int": (S_RAIZ, S_Q1, LE_RAIZ, le_q1, TE_RAIZ, te_q1), "meio": (S_Q1, S_Q2, le_q1, le_q2, te_q1, te_q2),
            "curta": (S_Q2, S_PONTA_CURTA, le_q2, le_c, te_q2, te_c), "longa": (S_Q2, S_PONTA_LONGA, le_q2, le_l, te_q2, te_l)}


ESPESSURA = {"int": T_ASA_INT, "meio": T_ASA_MEIO, "curta": T_ASA_EXT, "longa": T_ASA_EXT}


def painel_local(qual):
    """O Painel no espaço da peça (a asa esquerda: x_local = s_meio - s; o z, o do avião menos o meio da caixa) e o deslocamento
    (s_meio, z_meio)."""
    s0, s1, le0, le1, te0, te1 = planta_da_asa()[qual]
    s_meio = (s0 + s1) / 2
    zmin = math.floor(min(le0, le1))
    zmax = math.ceil(max(te0, te1))
    z_meio = (zmin + zmax) / 2
    p = av.Painel(s_meio - s0, s_meio - s1, le0 - z_meio, le1 - z_meio, te0 - z_meio, te1 - z_meio, ESPESSURA[qual])
    return p, s_meio, z_meio


def caixas_do_painel(p, x_de, x_ate, passo=16):
    """As caixas da colisão de um painel (o _aviao.caixas_do_painel) em faixas IGUAIS de até 'passo' px: lá, a última faixa sobra com
    o resto (1 a 4 px nos painéis do jato largo), e a grossura mínima de 9 px a espichava para dentro do painel vizinho (a crítica, 4:
    as caixas de seções vizinhas não se cruzam)."""
    a, b = sorted((x_de, x_ate))
    n = max(1, math.ceil((b - a) / passo - 1e-9))
    caixas = []
    for i in range(n):
        caixas += av.caixas_do_painel(p, a + (b - a) * i / n, a + (b - a) * (i + 1) / n, passo=passo)
    return caixas


def carenagens(m, nome, p, xs):
    """As carenagens dos trilhos do flap (debaixo da asa; maiores que as do jato médio): "_baixo" (em -y, a asa esquerda) e "_cima"
    (o mesmo em +y, para a direita, que é a esquerda girada 180 graus)."""
    for lado, s in (("baixo", -1), ("cima", 1)):
        g = f"extra_carenagens_{lado}"
        m.grupo(g, (0, 0, 0))
        for i, x in enumerate(xs):
            te = p.te(x)
            av.peca(m, f"{nome}_carenagem_{lado}{i}", (x, s * (p.t / 2 + 3), te - 10), (6, 6, 34), None,
                    {"c" if s > 0 else "b": "casco", "l": "casco", "o": "casco", "s": "casco", "n": "casco"}, g, uv=f"carenagem_{lado}",
                    pintavel=True)


def asa(nome, qual):
    """Um PAINEL DA ASA (a esquerda; a direita é ela girada 180 graus): as peles, o bordo de ataque, a superfície (o flap de dentro,
    o do meio, o flap e o aileron de fora), a tampa da junta, as carenagens dos trilhos e, na ponta longa, a ALETA. 'qual': "int"
    (da fuselagem à quebra de 10 m), "meio" (de 10 a 18,75 m), "curta" (a ponta da asa de 47,6 m) ou "longa" (a da de 60,3 m)."""
    m = av.gc.Modelo(nome, lado=512)
    preparar(m, "asa_int" if qual in ("int", "meio") else "asa_ext")
    p, s_meio, z_meio = painel_local(qual)
    s0 = planta_da_asa()[qual][0]
    # a fuligem do queimado conta da raiz do avião (o _aviao.fuligem soma o s_da_raiz - S_RAIZ do jato médio)
    m.s_da_raiz = av.S_RAIZ + (s0 - S_RAIZ)
    if qual == "int":
        av.painel_de_asa(m, "asa", p, "lado_d", "lado_e", superficie=(p.xr - 34, p.xp + 6, 0.27), corte_raiz=p.xr - 30, corte_ponta=p.xp + 14)
        carenagens(m, "asa", p, [p.xr - 70, p.xr - 108])
        m.caixas = caixas_do_painel(p, p.xr - 30, p.xp) + [av.nucleo()]
    elif qual == "meio":
        av.painel_de_asa(m, "asa", p, "lado_d", "lado_e", superficie=(p.xr - 4, p.xp + 6, 0.28), corte_raiz=p.xr - 14, corte_ponta=p.xp + 14)
        carenagens(m, "asa", p, [p.xr - 40, p.xr - 100])
        m.caixas = caixas_do_painel(p, p.xr, p.xp) + [av.nucleo()]
    else:
        larga = qual == "longa"
        av.painel_de_asa(m, "asa", p, "lado_d", "lado_e", superficie=(p.xr - 4, p.xp + (40 if larga else 16), 0.26), corte_raiz=p.xr - 12,
                         corte_ponta=p.xp + 28)
        carenagens(m, "asa", p, [p.xr - 30] + ([p.xr - 96] if larga else []))
        m.caixas = caixas_do_painel(p, p.xr, p.xp) + [av.nucleo()]
        if larga:
            aleta(m, p)
            m.caixas += caixas_da_aleta(p)
    av.grupos_do_carro(m)
    m.planta = [(p.xr, p.ler), (p.xp, p.lep), (p.xp, p.tep), (p.xr, p.ter)]
    return m


def aleta(m, p):
    """A ALETA da asa longa (a ponta curva do jato largo: de pé no plano da asa, com flecha, que afina): dois acessórios, "_cima"
    (para +y: a asa esquerda) e "_baixo" (o espelho em y: a direita). Uma placa só, sem a curva do jato médio."""
    xt = p.xp
    le_t, te_t = p.le(xt), p.te(xt)
    corda = te_t - le_t
    for lado, s in (("cima", 1), ("baixo", -1)):
        g = f"extra_ponta_curva_{lado}"
        m.grupo(g, (0, 0, 0))
        # a placa da aleta: o x dela sobe da ponta (+y na "_cima"), o y é a grossura (a face "c" para fora da asa), o z ao longo da
        # corda; a planta (a flecha e a corda que afina até 10 px no topo) é o recorte no alfa
        ab = math.radians(ALETA_ABERTURA)
        e = np.array([-math.sin(ab), s * math.cos(ab), 0.0])
        a2 = np.array([0.0, 0.0, 1.0])
        n2 = np.cross(a2, e)
        prof = 2 * int(round((corda - 4) / 2))
        recuo = int(math.ceil(ALETA_ALTURA * math.tan(math.radians(ALETA_FLECHA))))
        total = prof + recuo
        # a face de fora do pé rente à ponta da planta (x = xt) e o bordo de ataque do pé 2 px atrás do da ponta; a aleta sobe aberta
        # para fora (o -x da peça) ALETA_ABERTURA graus
        centro_ = np.array([xt + 1.5, 0.0, le_t + 2 + total / 2]) + e * ALETA_ALTURA / 2
        Rm2 = np.column_stack([e, n2, a2])

        def afina(P, Pu, H=ALETA_ALTURA, prof=prof, total=total):
            frac = (Pu[..., 0] + H / 2) / H
            le = -total / 2 + frac * H * math.tan(math.radians(ALETA_FLECHA))
            corda_ = prof - frac * (prof - 10)
            return (Pu[..., 2] >= le) & (Pu[..., 2] <= le + corda_)
        av.peca(m, f"aleta_{lado}", centro_, (ALETA_ALTURA, 3, total), Rm2, {"c": "casco", "b": "casco", "l": "aluminio"}, g, espelho_cb=True,
                pintavel=True, recorte=afina)


def caixas_da_aleta(p):
    xt = p.xp
    z0 = math.floor(p.le(xt))
    z1 = math.ceil(p.te(xt) + ALETA_ALTURA * math.tan(math.radians(ALETA_FLECHA)))
    # três caixas em degrau que seguem a aleta aberta para fora (uma caixa só passaria 0,6 m da ponta do desenho no pé: a regra da
    # vizinha do pátio conta as caixas); a face de fora da aleta sobe de x = xt para fora, tan(ALETA_ABERTURA) por px
    alto = math.ceil(ALETA_ALTURA * math.cos(math.radians(ALETA_ABERTURA))) + 1
    tg = math.tan(math.radians(ALETA_ABERTURA))
    caixas = []
    for y0, y1 in ((0, 15), (15, 30), (30, alto)):
        fora = math.floor(xt - y1 * tg - 0.5)
        caixas.append([fora, y0, z0, xt + 5, y1, z1, "ponta_curva_cima"])
        caixas.append([fora, -y1, z0, xt + 5, -y0, z1, "ponta_curva_baixo"])
    return caixas


# ========================================================================================================= o profundor


def planta_do_profundor():
    """O profundor (18,9 m de envergadura: a ponta a 10 + 142 cos 6° = 151,2 px do eixo; o 767 tem 18,6 e o A330, 19,4; ⛑ 08/10/2026,
    a revisão: o texto dizia 19,4), a corda de 5,25 a 2 m, a flecha de 32 graus: a raiz em s = 10 (dentro do cone da cauda), a ponta
    em s = 152; z a partir da junta da frente da cauda."""
    s0, s1 = 10, 152
    le0 = 124.0
    le1 = _reta(s0, le0, s1, 32.0)
    te0 = le0 + 84
    te1 = te0 + av._len_int(s1 - s0, le1 + 32 - te0)
    return s0, s1, le0, le1, te0, te1


def profundor(nome):
    """O PROFUNDOR (um lado; o outro é ele girado 180 graus): as peles, o bordo de ataque, o leme de profundidade e a tampa."""
    m = av.gc.Modelo(nome, lado=512)
    preparar(m, "profundor")
    s0, s1, le0, le1, te0, te1 = planta_do_profundor()
    m.s_da_raiz = av.S_RAIZ
    s_meio = (s0 + s1) / 2
    zmin, zmax = math.floor(min(le0, le1)), math.ceil(max(te0, te1))
    z_meio = (zmin + zmax) / 2
    p = av.Painel(s_meio - s0, s_meio - s1, le0 - z_meio, le1 - z_meio, te0 - z_meio, te1 - z_meio, 8)
    av.painel_de_asa(m, "prof", p, "lado_d", "lado_e", superficie=(p.xr - 12, p.xp + 8, 0.3), corte_raiz=p.xr - 16, corte_ponta=p.xp + 20)
    av.grupos_do_carro(m)
    m.planta = [(p.xr, p.ler), (p.xp, p.lep), (p.xp, p.tep), (p.xr, p.ter)]
    # as caixas começam fora do cone da cauda (a meia largura dele chega a 39 px na frente do profundor): a célula de lá teria
    # dois donos (a crítica, 4)
    m.caixas = caixas_do_painel(p, p.xr - 30, p.xp) + [av.nucleo()]
    return m


# ============================================================================================================ a deriva

DERIVA_RAIZ, DERIVA_TOPO = 32.0, 182.0                         # o y da raiz (dentro da cauda) e do topo, do eixo da cauda
DERIVA_LE0, DERIVA_TE0, DERIVA_CORDA_TOPO = 94.0, 200.0, 40.0  # da junta da frente da cauda
DERIVA_FLECHA = 42.0


def planta_da_deriva():
    h = DERIVA_TOPO - DERIVA_RAIZ
    le1 = DERIVA_LE0 + av._len_int(h, h * math.tan(math.radians(DERIVA_FLECHA)))
    te1 = DERIVA_TE0 + av._len_int(h, le1 + DERIVA_CORDA_TOPO - DERIVA_TE0)
    return DERIVA_RAIZ, DERIVA_TOPO, DERIVA_LE0, le1, DERIVA_TE0, te1


def deriva(nome):
    """A DERIVA (8,5 m acima da coroa): as duas peles de pé, o bordo de ataque, o leme de direção, a tampa do topo. A pintura 2: os 4
    padrões do jato médio (a inteira, a diagonal, a ponta, a dividida em pé)."""
    m = av.gc.Modelo(nome, lado=LARGURA["deriva"])
    preparar(m, "deriva")
    y0, y1, le0, le1, te0, te1 = planta_da_deriva()
    zmin, zmax = math.floor(min(le0, le1)), math.ceil(max(te0, te1))
    z_meio = (zmin + zmax) / 2
    h = y1 - y0

    def le(y):
        return (le0 + (le1 - le0) * (y + h / 2) / h) - z_meio

    def te(y):
        return (te0 + (te1 - te0) * (y + h / 2) / h) - z_meio
    frac = 0.3

    def leme(y):
        return te(y) - frac * (te(y) - le(y))
    t = 8
    a = m.arte

    def hn(P):
        return (P[..., 1] + h / 2) / h

    def cc(P):
        lo, hi = le(P[..., 1]), te(P[..., 1])
        return (P[..., 2] - lo) / np.maximum(1e-6, hi - lo)
    # o recorte das peles e da tampa dentro da planta fica escondido (de le a le + 1, debaixo da barra do bordo de ataque, que vai de
    # le a le + 4 por fora das peles; da dobradiça + 2 ao bordo de fuga, por cima do leme): a pintura 2 em meia passa a cor no texel
    # que cabe inteiro ali (o texel da meia escala tem 2 px: meio texel de cada lado do ponto)
    m.p2_escondido = lambda P: (P[..., 2] - m.escala / 2 >= le(P[..., 1])) & (P[..., 2] + m.escala / 2 <= te(P[..., 1]))
    a.padroes = [lambda P: np.ones(P.shape[:2], bool),
                 lambda P: cc(P) >= (1 - hn(P)) * 0.55,
                 lambda P: hn(P) >= 0.66,
                 lambda P: cc(P) >= 0.5]
    y_corte = h / 2 - 34
    for j, (ya, yb, zona) in enumerate(((-h / 2, y_corte, None), (y_corte, h / 2, "teto"))):
        for s, f in ((-1, "o"), (1, "l")):
            def dentro(P, Pu):
                y = P[..., 1]
                return (P[..., 2] >= le(y) + 1) & (P[..., 2] <= leme(y) + 2)
            av.peca(m, f"pele{j}{'ed'[s > 0]}", (s * t / 2, (ya + yb) / 2, (zmin + zmax) / 2 - z_meio), (0, yb - ya, zmax - zmin), None, {f: "casco"},
                    zona=zona, recorte=dentro, pintavel=True, face_pintavel=f)
        p0 = np.array([0.0, ya, le(ya)])
        p1 = np.array([0.0, yb, le(yb)])
        av.barra_de_pe(m, f"bordo{j}", p0, p1, 4, t + 4, "aluminio", zona="frente" if zona is None else zona, topo=j == 1)
        h0 = np.array([0.0, ya, leme(ya)])
        h1 = np.array([0.0, yb, leme(yb)])
        av.superficie_de_pe(m, f"leme{j}", h0, h1, t - 2, te, "traseira" if zona is None else zona)
    zt0, zt1 = math.floor(le(h / 2)), math.ceil(te(h / 2))
    av.peca(m, "tampa", (0, h / 2, (zt0 + zt1) / 2), (t, 0, zt1 - zt0), None, {"c": "casco"}, zona="teto",
            recorte=lambda P, Pu: (P[..., 2] >= le(h / 2) + 1) & (P[..., 2] <= te(h / 2)), pintavel=True)
    av.grupos_do_carro(m)
    m.planta_deriva = (y0, y1, le0, le1, te0, te1, (y0 + y1) / 2, z_meio)
    caixas = []
    # as caixas começam acima da coroa da cauda (a caixa mais alta dela, 46 px do eixo, debaixo da raiz da deriva): a célula de
    # lá teria dois donos (a crítica, 4)
    yy = -h / 2 + 15
    while yy < h / 2 - 1e-6:
        y1b = min(h / 2, yy + 16)
        zs = [le(yy), le(y1b), te(yy), te(y1b)]
        caixas.append([-5, round(yy, 3), math.floor(min(zs)), 5, round(y1b, 3), math.ceil(max(zs))])
        yy = y1b
    m.caixas = caixas + [av.nucleo()]
    return m


# ============================================================================================================== o motor


def motor(nome):
    """O MOTOR (a nacele de Ø 3,0 x 5,75 m, o bocal e o cone do escape, e o pilone em cima, que entra na asa), em MEIA ESCALA (a
    crítica, 3: a nacele lisa é a peça grande sem detalhe fino). O mesmo tipo dos dois lados (é simétrico). A fuligem: só na
    ferrugem 3. A pintura 2: a carenagem."""
    m = av.gc.Modelo(nome, lado=512)
    preparar(m, "motor", meia=True)
    a = m.arte
    a.padroes = [lambda P: (P[..., 2] > -45.5) & (P[..., 2] < 35.5)]
    a.fuligem = lambda P: (P[..., 2] > 26) & (P[..., 1] < 4)
    n = N_NACELE
    rN = R_NACELE

    def zona_lado(k, za, zb, n=n):
        ang = (k * 360.0 / n) % 360
        return "lado_d" if ang < 180 else "lado_e"
    lab = anel(m, "labio_", -50, -46, rN - 2.5, rN, 0, 0, n=n, dentro="aluminio", zona_de=lambda k, za, zb: "frente")
    car = anel(m, "carenagem_", -46, 22, rN, rN, 0, 0, n=n, dentro="escape", zona_de=zona_lado)
    tras = anel(m, "tras_", 22, 46, rN, 18.0, 0, 0, n=n, dentro="escape", zona_de=lambda k, za, zb: "traseira")
    bocal = anel(m, "bocal_", 46, 62, 14.0, 10.0, 0, 0, n=n, fora="escape", dentro="escape", zona_de=lambda k, za, zb: "traseira")
    for c in lab + car + tras:
        c["pintavel"] = True
        c.pop("casco", None)
    for c in bocal:
        c.pop("casco", None)
    av.peca(m, "cone_escape", (0, 0, 66), (10, 10, 8), None, {f: "escape" for f in "nslocb"}, zona="traseira")
    av.peca(m, "fan", (0, 0, -44), (44, 44, 0), None, {"n": "fan"})
    av.peca(m, "fundo", (0, 0, 45), (30, 30, 0), None, {"s": "escape"})
    for c in anel(m, "nucleo_", -42, 44, 13.0, 13.0, 0, 0, n=12, fora="escape", dentro="nada"):
        c.pop("casco", None)
    # o pilone: sobe da nacele até dentro da asa, mais comprido para trás (o do widebody)
    av.peca(m, "pilone", (0, rN + 5, 8), (7, 12, 84), None, {"l": "casco", "o": "casco", "n": "casco", "s": "casco"}, zona="teto",
            pintavel=True, face_pintavel="l")
    av.grupos_do_carro(m)
    # a caixa da nacele meio px para dentro do desenho (o topo, arredondado para fora na ficha, a 59 px do chão): a da asa de dentro
    # passa acima dela (com o motor 1 px mais alto, as duas se cruzavam: o InternacionalTest)
    m.caixas = caixas_do_cilindro(-50, 46, 0, rN - 0.5) + [[-14, -14, 46, 14, 14, 70], av.nucleo()]
    return m


# ============================================================================================================ a família


def comprimento(n_toneis):
    """O comprimento do avião de n tonéis (m): do nariz ao fim da cauda."""
    return (L_NARIZ + n_toneis * L_TONEL + L_TONEL_ASA + L_CAUDA) / 16.0


def asa_de(n_toneis):
    """A asa do comprimento (a crítica, 20): "curta" (47,6 m) no curto, "longa" (60,3 m) no médio e no longo."""
    return "curta" if n_toneis <= 3 else "longa"


def secoes(n_toneis):
    """As seções do avião de n tonéis (3 a 5), na ordem da fuselagem e depois as outras: (o papel, o tipo, o x, o y, o z do meio no
    espaço do avião (px), a rolagem a mais (graus), o lado (-1, 0, 1), se pode virar 180 graus)."""
    f, t = TONEIS[n_toneis]
    lista = []
    z_frente = -L_TONEL_ASA / 2 - f * L_TONEL
    lista.append(("NARIZ", "AVIAO_JL_NARIZ", 0.0, Y_EIXO, z_frente - L_NARIZ / 2, 0.0, 0, False))
    for j in range(f):
        lista.append(("TONEL", "TONEL", 0.0, Y_EIXO, z_frente + L_TONEL / 2 + j * L_TONEL, 0.0, 0, True))
    lista.append(("TONEL_ASA", "AVIAO_JL_TONEL_ASA", 0.0, Y_EIXO, 0.0, 0.0, 0, False))
    for j in range(t):
        lista.append(("TONEL", "TONEL", 0.0, Y_EIXO, L_TONEL_ASA / 2 + L_TONEL / 2 + j * L_TONEL, 0.0, 0, True))
    z_cauda = L_TONEL_ASA / 2 + t * L_TONEL
    lista.append(("CAUDA", "AVIAO_JL_CAUDA", 0.0, Y_EIXO, z_cauda + L_CAUDA / 2, 0.0, 0, False))
    y0, y1, le0, le1, te0, te1 = planta_da_deriva()
    zmin, zmax = math.floor(min(le0, le1)), math.ceil(max(te0, te1))
    lista.append(("DERIVA", "AVIAO_JL_DERIVA", 0.0, Y_EIXO + (y0 + y1) / 2, z_cauda + (zmin + zmax) / 2, 0.0, 0, False))
    s0, s1, ple0, ple1, pte0, pte1 = planta_do_profundor()
    meia = (s1 - s0) / 2
    pz = z_cauda + (math.floor(min(ple0, ple1)) + math.ceil(max(pte0, pte1))) / 2
    py = Y_EIXO + 12.0
    dp = math.radians(DIEDRO_P)
    for lado in (-1, 1):
        x = lado * (s0 + meia * math.cos(dp))
        lista.append(("PROFUNDOR", "AVIAO_JL_PROFUNDOR", x, py + meia * math.sin(dp), pz, DIEDRO_P if lado < 0 else 180 - DIEDRO_P, lado, False))
    d = math.radians(DIEDRO)
    externa = asa_de(n_toneis)
    for qual, papel, tipo in (("int", "ASA_INT", "AVIAO_JL_ASA_INT"), ("meio", "ASA_INT", "AVIAO_JL_ASA_MEIO"),
                              (externa, "ASA_EXT", f"AVIAO_JL_ASA_EXT_{externa.upper()}")):
        p, s_meio, z_meio = painel_local(qual)
        u_meio = s_meio - S_RAIZ
        for lado in (-1, 1):
            x = lado * (S_RAIZ + u_meio * math.cos(d))
            y = Y_RAIZ + u_meio * math.sin(d)
            lista.append((papel, tipo, x, y, z_meio, DIEDRO if lado < 0 else 180 - DIEDRO, lado, False))
    for lado in (-1, 1):
        lista.append(("MOTOR", "AVIAO_JL_MOTOR", lado * X_MOTOR, Y_MOTOR, Z_MOTOR, 0.0, lado, False))
    return lista


def ponta_da_asa(n_toneis):
    """A ponta da planta da asa esquerda no espaço do avião (px): o x (negativo), o y do plano da corda e o z do meio da corda."""
    _, s1, _, le1, _, te1 = planta_da_asa()[asa_de(n_toneis)]
    d = math.radians(DIEDRO)
    return (-(S_RAIZ + (s1 - S_RAIZ) * math.cos(d)), Y_RAIZ + (s1 - S_RAIZ) * math.sin(d), (le1 + te1) / 2)


def apoios(n_toneis):
    """Os APOIOS do avião de n tonéis (px, no espaço do avião, na pose D0): os pontos que a pose pelos 3 apoios pode encostar no
    chão (o mesmo jeito do jato médio). As rodas principais no meio de cada truque."""
    f, t = TONEIS[n_toneis]
    z_ponta = -L_TONEL_ASA / 2 - f * L_TONEL - L_NARIZ
    z_cauda = L_TONEL_ASA / 2 + t * L_TONEL
    x_p, y_p, z_p = ponta_da_asa(n_toneis)
    r9, c9 = _no_perfil(PERFIL_NARIZ, 11)
    r90, c90 = _no_perfil(PERFIL_NARIZ, 90)
    rc, cc = _no_perfil(PERFIL_CAUDA, 180)
    lista = [("roda_nariz", 0.0, 0.0, z_ponta + D_TREM_NARIZ), ("principal_e", -X_PRINCIPAL, 0.0, Z_PRINCIPAL),
             ("principal_d", X_PRINCIPAL, 0.0, Z_PRINCIPAL), ("radome", 0.0, Y_EIXO + c9 - r9, z_ponta + 11),
             ("barriga_nariz", 0.0, Y_EIXO + c90 - r90, z_ponta + 90), ("barriga", 0.0, Y_EIXO + CARENAGEM[1], 0.0),
             ("nacele_e", -X_MOTOR, Y_MOTOR - R_NACELE, Z_MOTOR), ("nacele_d", X_MOTOR, Y_MOTOR - R_NACELE, Z_MOTOR),
             ("ponta_e", x_p, y_p - ESPESSURA[asa_de(n_toneis)] / 2, z_p), ("ponta_d", -x_p, y_p - ESPESSURA[asa_de(n_toneis)] / 2, z_p),
             ("barriga_cauda", 0.0, Y_EIXO - R, z_cauda + 50), ("cone_cauda", 0.0, Y_EIXO + cc - rc, z_cauda + 180)]
    return lista


def porta(n_toneis):
    """A porta 1E: o x do casco na soleira, a altura da soleira e o z do meio do vão (px, espaço do avião)."""
    f, _ = TONEIS[n_toneis]
    z_ponta = -L_TONEL_ASA / 2 - f * L_TONEL - L_NARIZ
    return (-math.sqrt(R ** 2 - SOLEIRA ** 2), Y_EIXO + SOLEIRA, z_ponta + (PORTA_1[0] + PORTA_1[1]) / 2)


def centro(n_toneis):
    """O meio do avião (px): entre a ponta do nariz e o fim da cauda, na altura do eixo."""
    f, t = TONEIS[n_toneis]
    z_ponta = -L_TONEL_ASA / 2 - f * L_TONEL - L_NARIZ
    z_fim = L_TONEL_ASA / 2 + t * L_TONEL + L_CAUDA
    return (0.0, Y_EIXO, (z_ponta + z_fim) / 2)


# ======================================================================================== as ferramentas (o uso de linha de comando)
#
#   python lab/veiculos/_jato_largo.py --familia           escreve o FamiliasInternacionais.java (as seções, os apoios, a porta, o meio,
#                                                           as plantas e as envergaduras medidas no desenho)
#   python lab/veiculos/_jato_largo.py --previa [--toneis 3|4|5] [--ponta 0|1] [--ferrugem 0..5] [--cor RRGGBB] [--cor2 RRGGBB]
#                                       [--faixa 0..2] [--cauda 0..4] [--nacele 0|1] [--vidro inteiro|trincado|sem] [--saida ARQ.png]
#                                                           o avião montado em seis vistas (como o previa_carros.py --montado)
#   python lab/veiculos/_jato_largo.py --medir             a textura dos tipos (os PNG do mod: a soma, por tipo e por camada)

TIPOS = ("aviao_jl_nariz", "aviao_jl_tonel_a", "aviao_jl_tonel_b", "aviao_jl_tonel_asa", "aviao_jl_cauda", "aviao_jl_deriva",
         "aviao_jl_profundor", "aviao_jl_asa_int", "aviao_jl_asa_meio", "aviao_jl_asa_ext_curta", "aviao_jl_asa_ext_longa", "aviao_jl_motor")


def _gc():
    import gera_carros
    return gera_carros


def _cantos(c):
    """Os oito cantos do cubo, girados em volta do pivô (Rz·Ry·Rx, como o Blockbench guarda)."""
    Rm = av.matriz(c.get("rot"))
    pv = np.asarray(c.get("pivo") or [0, 0, 0], float)
    saida = []
    for i in range(8):
        p = np.array([c["ate"][k] if (i >> k) & 1 else c["de"][k] for k in range(3)], float)
        saida.append(pv + Rm @ (p - pv))
    return saida


def envergadura(n_toneis, aleta=True, modelos=None):
    """A ENVERGADURA do avião de n tonéis (m), medida no desenho: o canto mais longe do eixo dos cubos da forma normal das seções da
    asa (as peles, as barras dos bordos, a tampa da ponta; a aleta se 'aleta'), no lugar da seção (a rolagem do diedro). É o que a
    vizinha do pátio vê (a regra da parte e2)."""
    g = _gc()
    modelos = modelos if modelos is not None else {}
    maior = 0.0
    for papel, tipo, x, y, z, rol, lado, _ in secoes(n_toneis):
        if lado <= 0 or not papel.startswith("ASA"):
            continue
        nome = tipo.lower()
        if nome not in modelos:
            modelos[nome] = g.gerar(nome)
        m = modelos[nome]
        Rr = av.rot_z(math.radians(-rol))
        for c in m.cubos:
            gr = c["grupo"]
            if ("__" in gr and not gr.split("__")[1].endswith("_0")) or c["de"] == c["ate"]:
                continue
            if gr.startswith("extra_") and not (aleta and gr == "extra_ponta_curva_baixo"):
                continue
            for q in _cantos(c):
                maior = max(maior, float((Rr @ (q * m.escala))[0] + x))
    return 2 * maior / 16.0


def familia_java():
    """O FamiliasInternacionais.java (gerado): a família jato_largo (as seções de cada comprimento, os apoios, a porta 1E, o meio, os
    tonéis e as plantas dos painéis) e as envergaduras medidas no desenho."""
    tj = sys.modules.get("tipos_java")
    if tj is None:
        import tipos_java as tj
    n_ = tj._n
    modelos = {}
    env = {(n, a): envergadura(n, a, modelos) for n in sorted(TONEIS) for a in (False, True)}
    L = ["package com.devilsden.carros;", "", "import com.devilsden.carros.FamiliaDeAviao.Papel;", "", "/**",
         " * AS FAMÍLIAS INTERNACIONAIS (M4A2d, 08/10/2026): a jato_largo, o widebody bimotor da classe do 767 e do A330 de referência,",
         " * sem marca nem nome. GERADO por {@code python lab/veiculos/_jato_largo.py --familia}, de lab/veiculos/_jato_largo.py (secoes,",
         " * apoios, porta, centro, envergadura): não editar à mão; mudou o _jato_largo.py, gere de novo (o InternacionalTest confere as seções",
         " * contra os modelos e as envergaduras contra o desenho). Em px (16 por bloco), no espaço do avião: x para a direita, y para cima",
         " * com o chão em 0 (o D0, com os pneus), a frente em -z, o z = 0 no meio do tonel da asa.",
         " * <p>",
         " * A ASA VAI COM O COMPRIMENTO (a crítica do M4A2, 20): o curto (3 tonéis, 55 m) leva a asa curta (47,6 m), que cabe na posição",
         " * de 48 m do pátio internacional com a vizinha ocupada; o médio e o longo (4 e 5 tonéis, 61,5 e 68 m) levam a asa longa (60,3 m",
         " * com a aleta), e a posição vizinha fica vazia (o dono, P2: \"Vizinha fica vazia\"). A regra da vizinha (a parte e2) lê a",
         " * envergadura daqui.",
         " */", "public final class FamiliasInternacionais {",
         "\t/** O id da família (FamiliasDeAviao.porId). */", f"\tpublic static final String JATO_LARGO = \"{FAMILIA}\";",
         "\t/** A envergadura da asa curta (m: o curto, 3 tonéis; sem aleta), medida no desenho. */",
         f"\tpublic static final double ENVERGADURA_CURTA = {env[(3, True)]:.3f};",
         "\t/** A envergadura da asa longa (m: o médio e o longo), com a aleta e sem ela, medidas no desenho. */",
         f"\tpublic static final double ENVERGADURA_LONGA = {env[(4, True)]:.3f};",
         f"\tpublic static final double ENVERGADURA_LONGA_SEM_ALETA = {env[(4, False)]:.3f};", "",
         "\tprivate FamiliasInternacionais() {", "\t}", "",
         "\t/** A envergadura do jato_largo de 'toneis' tonéis (m), com a aleta (a ponta curva da Montagem) ou sem ela. */",
         "\tpublic static double envergadura(int toneis, boolean aleta) {",
         "\t\treturn toneis <= 3 ? ENVERGADURA_CURTA : aleta ? ENVERGADURA_LONGA : ENVERGADURA_LONGA_SEM_ALETA;", "\t}", "",
         "\t/** A envergadura do jato_largo de 'toneis' tonéis com a aleta (m: a maior, a que a vizinha do pátio vê). */",
         "\tpublic static double envergadura(int toneis) {", "\t\treturn envergadura(toneis, true);", "\t}", "",
         "\t/**",
         "\t * O jato_largo de 'toneis' tonéis cabe numa posição de 'largura' blocos com as duas vizinhas ocupadas por aviões que também",
         "\t * cabem nela? (as pontas a 'folga' blocos da divisa: a CaixaAlta da parte e2 usa 0,3.) O curto cabe na de 48 m; o médio e o",
         "\t * longo, não: a vizinha fica vazia.",
         "\t */",
         "\tpublic static boolean cabeComAVizinha(int toneis, double largura, double folga) {",
         "\t\treturn envergadura(toneis) + folga <= largura;", "\t}", "",
         "\tstatic FamiliaDeAviao jatoLargo() {", f"\t\tFamiliaDeAviao.Construtor f = new FamiliaDeAviao.Construtor(JATO_LARGO);",
         "\t\tf.toneis(TipoDeCarro.AVIAO_JL_TONEL_A, TipoDeCarro.AVIAO_JL_TONEL_B);"]
    for n in sorted(TONEIS):
        L.append(f"\t\t// {n} tonéis: {comprimento(n):.2f} m, a asa {asa_de(n)} ({env[(n, True)]:.2f} m)")
        for papel, tipo, x, y, z, rol, lado, viravel in secoes(n):
            t = "null" if tipo == "TONEL" else f"TipoDeCarro.{tipo}"
            L.append(f"\t\tf.secao({n}, Papel.{papel}, {t}, {n_(x)}, {n_(y)}, {n_(z)}, {n_(rol)}F, {lado}, {str(viravel).lower()});")
        for nome, x, y, z in apoios(n):
            L.append(f"\t\tf.apoio({n}, \"{nome}\", {n_(x)}, {n_(y)}, {n_(z)});")
        px, py, pz = porta(n)
        L.append(f"\t\tf.porta({n}, {n_(px)}, {n_(py)}, {n_(pz)});")
        cx, cy, cz = centro(n)
        L.append(f"\t\tf.centro({n}, {n_(cx)}, {n_(cy)}, {n_(cz)});")
    for tipo, qual in (("AVIAO_JL_ASA_INT", "int"), ("AVIAO_JL_ASA_MEIO", "meio"), ("AVIAO_JL_ASA_EXT_CURTA", "curta"), ("AVIAO_JL_ASA_EXT_LONGA", "longa")):
        p, _, _ = painel_local(qual)
        pts = [(p.xr, p.ler), (p.xp, p.lep), (p.xp, p.tep), (p.xr, p.ter)]
        L.append(f"\t\tf.planta(TipoDeCarro.{tipo}, new double[][] {{" + ", ".join(f"{{{n_(a)}, {n_(b)}}}" for a, b in pts) + "});")
    L += ["\t\treturn f.pronta();", "\t}", "}"]
    destino = os.path.join(_gc().RAIZ, "mods", "carros", "src", "main", "java", "com", "devilsden", "carros", "FamiliasInternacionais.java")
    with open(destino, "w", encoding="utf-8", newline="\n") as arq:
        arq.write("\n".join(L) + "\n")
    print("escrito:", destino)
    for (n, a), e in sorted(env.items()):
        print(f"  {n} tonéis, {'com' if a else 'sem'} a aleta: a envergadura {e:.3f} m")


def _arg(nome, padrao):
    if f"--{nome}" in sys.argv:
        i = sys.argv.index(f"--{nome}")
        if i + 1 < len(sys.argv):
            return sys.argv[i + 1]
    return padrao


def _cheia(camada, forma):
    """A camada reduzida (a pintura 2 em meia resolução) de volta ao tamanho da pintura (para a prévia: o jogo lê pelo u e o v)."""
    if camada is None or camada.shape[:2] == forma[:2]:
        return camada
    f = forma[0] // camada.shape[0]
    cheia = np.repeat(np.repeat(camada, f, axis=0), f, axis=1)
    saida = np.zeros(forma, np.uint8)
    saida[:cheia.shape[0], :cheia.shape[1]] = cheia[:forma[0], :forma[1]]
    return saida


def previa():
    """O AVIÃO MONTADO em seis vistas (o mesmo desenho do previa_carros.py --montado: o lado esquerdo, o 3/4 da frente, o 3/4 de trás,
    de cima, de frente e de baixo), com a pintura, as variantes da pintura 2, a ferrugem (de 1 a 3 o parado, 4 o destroço, 5 o
    queimado com as cores desbotadas pelo calor) e a aleta."""
    import previa_carros as pc
    from PIL import Image, ImageDraw
    g = _gc()
    n = int(_arg("toneis", "4"))
    ponta = _arg("ponta", "1") == "1"
    vidro = _arg("vidro", "inteiro")
    ferrugem = int(_arg("ferrugem", "1"))
    escala = float(_arg("escala", "1.0"))
    cor = tuple(int(_arg("cor", "D8D6CE")[i:i + 2], 16) for i in (0, 2, 4))
    cor2 = tuple(int(_arg("cor2", "3F5C80")[i:i + 2], 16) for i in (0, 2, 4))
    cor_asa = tuple(int(_arg("cor_asa", "A9ABAD")[i:i + 2], 16) for i in (0, 2, 4))
    variantes = {"casco": int(_arg("faixa", "1")), "deriva": int(_arg("cauda", "3")), "motor": int(_arg("nacele", "1"))}
    if ferrugem >= 5:
        cor, cor2, cor_asa = av.queimada(cor), av.queimada(cor2), av.queimada(cor_asa)
    so = [v for v in _arg("so", "").split(",") if v]
    cache = {}
    polis = []
    lista = secoes(n)
    fuselagem = [i for i, s in enumerate(lista) if s[0] in ("NARIZ", "TONEL", "TONEL_ASA", "CAUDA")]
    j_tonel = 0
    for i, (papel, tipo, x, y, z, rol, lado, viravel) in enumerate(lista):
        if tipo == "TONEL":
            tipo = "AVIAO_JL_TONEL_A" if j_tonel % 2 == 0 else "AVIAO_JL_TONEL_B"
            j_tonel += 1
        if so and papel not in so:
            continue
        nome = tipo.lower()
        if nome not in cache:
            mm = g.gerar(nome)
            pc.subpartes(mm)
            cache[nome] = mm
        m = cache[nome]
        base, det, ferr = m.texturas
        ligar = set()
        if i in fuselagem and i != fuselagem[-1]:
            ligar.add("cinta_tras")
        ligar |= {"trem", "trem_e", "trem_d"}
        if lado != 0:
            ligar.add("carenagens_baixo" if lado < 0 else "carenagens_cima")
            if ponta:
                ligar.add("ponta_curva_cima" if lado < 0 else "ponta_curva_baixo")
        pose = {"ocultos": [], "rotacoes": {}}
        pc.esconder_formas(m, pose, {}, ",".join(sorted(ligar)) or "nenhum")
        pose["ocultos"] += ["aros", "aros_n", "aros_e", "aros_d", "vidro_trincado" if vidro != "trincado" else "vidro_inteiro"]
        if vidro == "sem":
            pose["ocultos"] += ["vidro_inteiro", "vidro_trincado"]
        k = variantes["deriva"] if papel == "DERIVA" else variantes["motor"] if papel == "MOTOR" else variantes["casco"]
        vs = getattr(m, "pintura2_variantes", [])
        base2 = _cheia(vs[k - 1], base.shape) if 0 < k <= len(vs) else None
        c1 = cor_asa if papel in ("ASA_INT", "ASA_EXT", "PROFUNDOR") else cor
        tex = pc.textura_composta(base, det, ferr, c1, "inteiro", ferrugem, base2, cor2, getattr(m, "ferrugem_destroco", None),
                                  getattr(m, "ferrugem_queimado", None))
        Rr = pc.rot_z(math.radians(-rol))
        desl = np.array([x, y, z], float)
        troca = {"c": "b", "b": "c", "l": "o", "o": "l"} if abs(rol) > 90 else {}
        esc = getattr(m, "escala", 1)
        for face, pts, uvs in pc.montar(m, pose):
            mundo = [Rr @ (p * esc) + desl for p in pts]
            polis.append((troca.get(face, face), mundo, uvs, tex, False))
    nome_da_ferrugem = {0: "nenhuma", 1: "pouca", 2: "média", 3: "muita", 4: "o destroço", 5: "o queimado"}.get(ferrugem, str(ferrugem))
    titulo = (f"{FAMILIA}: {n} tonéis ({comprimento(n):.1f} m), a asa {asa_de(n)}, a aleta {'sim' if ponta else 'não'}, vidro {vidro},"
              f" ferrugem {ferrugem} ({nome_da_ferrugem}), faixa {variantes['casco']}, cauda {variantes['deriva']}")
    nomes = [("lado esquerdo", pc.VISTAS["lado esquerdo"]), ("3/4 da frente", pc.vista_obliqua(35, 22)), ("3/4 de trás", pc.vista_obliqua(150, 25)),
             ("cima", pc.VISTAS["cima"]), ("frente", pc.VISTAS["frente"]), ("de baixo", pc.vista_obliqua(60, -30))]
    imagens = []
    for nome_v, v in nomes:
        pc.VISTAS["_tmp"] = v
        imagens.append((nome_v, pc.desenhar(polis, None, "_tmp", escala)))
    margem = 10
    largura = margem + max(im.width for _, im in imagens[:3]) + margem + max(im.width for _, im in imagens[3:]) + margem
    col1 = 34 + sum(im.height + 14 + margem for _, im in imagens[:3])
    col2 = 34 + sum(im.height + 14 + margem for _, im in imagens[3:])
    folha = Image.new("RGB", (largura, max(col1, col2)), (200, 198, 192))
    d = ImageDraw.Draw(folha)
    d.text((margem, 4), titulo, fill=(20, 20, 20))
    x0 = margem
    for coluna in (imagens[:3], imagens[3:]):
        yy = 34
        for nome_v, im in coluna:
            d.text((x0, yy - 14), nome_v, fill=(20, 20, 20))
            folha.paste(im, (x0, yy))
            yy += im.height + 14 + margem
        x0 += max(im.width for _, im in coluna) + margem
    destino = _arg("saida", os.path.join(os.environ.get("TEMP", "."), f"previa_{FAMILIA}_montado.png"))
    folha.save(destino)
    print("prévia:", destino, folha.size)


def medir():
    """A TEXTURA dos tipos do jato_largo nos PNG do mod (RGBA, sem mipmap: largura x altura x 4 bytes), por tipo e por camada."""
    import struct
    pasta = _gc().TEXTURAS
    total = 0
    por_camada = {}
    for nome in TIPOS:
        soma = 0
        for arq in sorted(os.listdir(pasta)):
            if not arq.startswith(nome + "_") or not arq.endswith(".png"):
                continue
            resto = arq[len(nome) + 1:-4]
            if resto.startswith(("pintura", "detalhes", "ferrugem")):
                with open(os.path.join(pasta, arq), "rb") as f:
                    f.read(16)
                    w, h = struct.unpack(">II", f.read(8))
                soma += w * h * 4
                camada = resto.rstrip("0123456789").rstrip("_") if resto.startswith("pintura2") else resto
                por_camada[camada] = por_camada.get(camada, 0) + w * h * 4
        total += soma
        print(f"{nome}: {soma / 1e6:.3f} MB")
    print(f"o jato_largo inteiro: {total / 1e6:.3f} MB (o teto do plano para a parte, 16 MB)")
    for k, v in sorted(por_camada.items()):
        print(f"  {k}: {v / 1e6:.3f} MB")


if __name__ == "__main__":
    if "--familia" in sys.argv:
        familia_java()
    elif "--previa" in sys.argv:
        previa()
    elif "--medir" in sys.argv:
        medir()
    else:
        print(__doc__)
