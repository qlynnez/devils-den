# -*- coding: utf-8 -*-
"""O BLINDADO LEVE (M4A4, 15/10/2026; o plano dos militares, 1.2, "o caminhão-tanque/blindado leve, se couber"; proposta do
agente): o transporte de tropa 6x6 sobre rodas, 112 x 42 x 35 px (7,0 x 2,6 x 2,2 m; a torre sobe a 2,7 m).

- o CASCO: o de baixo, estreito, entre as rodas; o de cima, largo, por cima delas (as abas), com os lados de chapa; a FRENTE em
  degraus (a rampa de blindagem que sobe até o teto: o "glacis") com os faróis e as fendas de visão do motorista; o TETO com as
  escotilhas fechadas; atrás, a RAMPA de embarque (o porta_malas, presa embaixo: cai para trás);
- as seis RODAS grandes (raio 9), de tração;
- os ACESSÓRIOS (o lugar sorteia: Pinturas.militar): a TORRE ("torre": o anel, a torre baixa e o cano da metralhadora pesada,
  sem nada atirando); a REDE de camuflagem rasgada jogada no teto ("rede"); as CAIXAS de ferramenta nas abas ("caixas"); o
  NÚMERO PINTADO ("numero_a" nos lados, "numero_b" na frente);
- AMASSA só nos LADOS (as chapas grossas da frente e de trás não mostram a batida): leve, pesada na frente e atrás, raspada.

A camuflagem e a pintura lisa: _militar.camuflagem. Nada escrito, nenhuma insígnia.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402
import _militar as mil  # noqa: E402

EIXOS = [-36, -8, 30]
RAIO = 9
X_RODA = 17
Z0, Z1 = -56, 56            # as pontas do casco
Z_TROPA = 14                # o compartimento da tropa (oco, desde a frente 4C): de z 14 à parede de trás
DENTRO = "cor:5A5E50"       # a pintura de dentro do compartimento (o verde-cinza fosco: o "interior" escuro virava um buraco)
MEIO = 21                   # a meia largura do casco de cima
BAIXO = 13                  # a meia largura do casco de baixo
Y_ABA = 19                  # o fundo das abas (em cima das rodas)
Y_TETO = 34
Z_GLACIS = -42              # onde a frente em degraus acaba e o casco começa
# os degraus da frente (o glacis): (y0, y1, a frente do degrau)
DEGRAUS = ((8, 14, -56), (14, 19, -55), (19, 23, -53), (23, 27, -50), (27, 31, -47), (31, Y_TETO, -44))

META = {
    "tipo": "BLINDADO",
    "categoria": "MILITAR",
    "comprimento": 112,
    "largura": 42,
    "eixoFrente": EIXOS[0],
    "eixoTras": EIXOS[-1],
    "raio": RAIO,
    "abertura": -1.5,
    "tampaDeLado": False,
    # só a rampa de trás abre (as escotilhas ficam fechadas)
    "portas": 4,
    "massa": 18.0,
    "amassa": True,
    "fundoSemRodas": 6,
    "extras": {"torre": 0.6, "rede": 0.3, "caixas": 0.45, "numero_a": 0.35, "numero_b": 0.25},
    "cores": [[mil.OLIVA, 60], [mil.AREIA, 25], [mil.CINZA, 15]],
    "notas": "",
}


def torre(m):
    """A torre baixa: o anel, o corpo, o mantelete e o cano da metralhadora pesada (para a frente); a escotilha em cima."""
    g = "extra_torre"
    m.grupo(g, (0, 0, 0))
    m.cubo("torre_anel", (-9, Y_TETO + 1, -12), (9, Y_TETO + 2, 6), "aco_escuro", grupo=g)
    m.cubo("torre_corpo", (-8, Y_TETO + 2, -11), (8, Y_TETO + 8, 5), "pintura", faces={"b": "chassi"}, grupo=g)
    m.cubo("torre_escotilha", (-4, Y_TETO + 8, -4), (4, Y_TETO + 9, 3), "pintura", grupo=g)
    m.cubo("torre_mantelete", (-3, Y_TETO + 3, -14), (3, Y_TETO + 7, -11), "pintura", grupo=g)
    m.cubo("torre_cano", (-1, Y_TETO + 4, -38), (1, Y_TETO + 6, -14), "aco_escuro", grupo=g)
    m.cubo("torre_boca", (-1.5, Y_TETO + 3.5, -41), (1.5, Y_TETO + 6.5, -38), "aco_escuro", grupo=g)


def rede(m):
    """A rede de camuflagem rasgada, jogada no teto e caindo por um lado (a lona rasgada: os furos)."""
    g = "extra_rede"
    m.grupo(g, (0, 0, 0))
    gc.seg(m, "rede_teto", (-MEIO + 2, Y_TETO + 1, 10), (MEIO - 3, Y_TETO + 2, 50), "lona_rasgada", grupo=g, passo=20)
    gc.seg(m, "rede_lado", (MEIO + 0.5, Y_TETO - 9, 12), (MEIO + 1, Y_TETO + 1, 46), "lona_rasgada", grupo=g, passo=20)


def caixas(m):
    """As caixas de ferramenta em cima das abas, atrás (pintadas da cor do blindado)."""
    g = "extra_caixas"
    m.grupo(g, (0, 0, 0))
    for ld, x0, x1 in (("e", -MEIO + 1, -MEIO + 6), ("d", MEIO - 6, MEIO - 1)):
        m.cubo(f"caixa_{ld}", (x0, Y_TETO, 30), (x1, Y_TETO + 4, 44), "pintura", grupo=g)
        m.cubo(f"caixa_tampa_{ld}", (x0, Y_TETO + 4, 30), (x1, Y_TETO + 5, 44), "aco_escuro", grupo=g)


def carregado(m):
    """O BLINDADO CARREGADO (a decoração parte 3, a onda 4, a frente 4C, 05/11/2026; a lista §3.3, `viaturas_carregadas`, MI 39): a chance 0
    (o lugar liga, NaBase4C; os nomes depois dos de antes, "tropa_*"): a rampa de trás aberta (o porta_malas de sempre) com o DE DENTRO da
    tropa ("tropa_interior": os dois bancos compridos nas abas, os encostos e as mochilas) e a ESCOTILHA de trás aberta ("tropa_escotilha": a
    tampa erguida de pé e o furo escuro no teto)."""
    g = "extra_tropa_interior"
    m.grupo(g, (0, 0, 0))
    # os dois bancos compridos no casco de baixo, encostados nas paredes (de frente um para o outro), à vista pelo vão da rampa
    for ld, x0, x1, xe in (("e", -BAIXO + 1, -BAIXO + 6, -BAIXO + 1), ("d", BAIXO - 6, BAIXO - 1, BAIXO - 2)):
        m.cubo(f"tropa_banco_{ld}", (x0, 13, Z_TROPA + 2), (x1, 14, Z1 - 3), "cor:4E5A3C", grupo=g)
        m.cubo(f"tropa_encosto_{ld}", (xe, 14, Z_TROPA + 2), (xe + 1, 26, Z1 - 3), "cor:4E5A3C", grupo=g)
        for k, z in enumerate((Z_TROPA + 6, 30, Z1 - 8)):
            m.cubo(f"tropa_pe_{ld}{k}", (x0 + 2, 7, z), (x0 + 3, 13, z + 1), "aco_escuro", grupo=g)
    # as mochilas nos bancos e no chão
    # (as do banco na frente do encosto, 0,3 px: as faces não dividem o plano com ele)
    for k, (x0, y0, z0, cor) in enumerate(((-BAIXO + 2.3, 14, 22, "56603A"), (BAIXO - 7.3, 14, 36, "4E5A3C"), (-3, 7, 44, "5C6440"), (-1, 7, 30, "4E5A3C"))):
        m.cubo(f"tropa_mochila_{k}", (x0, y0, z0), (x0 + 5, y0 + 6, z0 + 5), f"cor:{cor}", grupo=g)
        m.cubo(f"tropa_mochila_alca_{k}", (x0 + 1, y0 + 6, z0 + 1), (x0 + 4, y0 + 7, z0 + 2), "cor:2E2E2A", grupo=g)
    g = "extra_tropa_escotilha"
    m.grupo(g, (0, 0, 0))
    m.cubo("tropa_escotilha_furo", (5, Y_TETO + 0.2, 21), (13, Y_TETO + 0.2, 29), "nada", faces={"c": "cor:141414"}, grupo=g)
    m.cubo("tropa_escotilha_tampa", (4, Y_TETO + 1, 30), (14, Y_TETO + 11, 31), "pintura", faces={"n": "aco_escuro"}, grupo=g)
    m.cubo("tropa_escotilha_dobradica", (4, Y_TETO, 30), (14, Y_TETO + 1, 31), "aco_escuro", grupo=g)


def numeros(m):
    g = "extra_numero_a"
    m.grupo(g, (0, 0, 0))
    mil.numero(m, "numero_a_e", g, "o", -MEIO, ((22, 31), (6, 24)), "1162")
    mil.numero(m, "numero_a_d", g, "l", MEIO, ((22, 31), (6, 24)), "1162")
    g = "extra_numero_b"
    m.grupo(g, (0, 0, 0))
    mil.numero(m, "numero_b", g, "n", -56, ((-14, -2), (8.5, 13.5)), "27", mil.TINTA_AMARELA)


def modelo():
    m = gc.Modelo("blindado", lado=512)
    m.abertura = META["abertura"]
    m.amassa = META["amassa"]
    m.pos_pintura = mil.camuflagem
    # só os lados amassam (a chapa grossa da frente e de trás não mostra a batida)
    m.permitidas = {"frente": ("normal",), "traseira": ("normal",), "teto": ("normal",)}

    # ---------------------------------------------------------------- o casco de baixo (entre as rodas)
    # ⛑ 05/11/2026 (a frente 4C, as viaturas carregadas, MI 39: a rampa aberta com o de dentro): o casco de trás é OCO (o compartimento da
    # tropa, de Z_TROPA à parede de trás, com o vão da rampa): a peça aberta tem o lado de dentro (a lição o-decalque-no-ar)
    gc.seg(m, "casco_baixo", (-BAIXO, 6, Z_GLACIS), (BAIXO, Y_ABA, Z_TROPA), "pintura", faces={"b": "chassi"}, passo=26)
    gc.seg(m, "casco_baixo_piso", (-BAIXO, 6, Z_TROPA), (BAIXO, 7, Z1 - 1), "pintura", faces={"b": "chassi", "c": DENTRO}, passo=26)
    for ld, x0, interno in (("e", -BAIXO, "l"), ("d", BAIXO - 1, "o")):
        gc.seg(m, f"casco_baixo_lado_{ld}", (x0, 7, Z_TROPA), (x0 + 1, Y_ABA, Z1 - 1), "pintura", faces={interno: DENTRO}, passo=26)
    m.cubo("quilha", (-6, 4, -40), (6, 6, 40), "chassi")
    # ---------------------------------------------------------------- a frente em degraus (o glacis)
    for k, (y0, y1, zf) in enumerate(DEGRAUS):
        meia = BAIXO + 2 if k == 0 else MEIO
        m.cubo(f"glacis_{k}", (-meia, y0, zf), (meia, y1, Z_GLACIS), "pintura", faces={"s": "nada", "b": "chassi"})
    for ld, x0 in (("e", -MEIO + 2), ("d", MEIO - 6)):
        m.cubo(f"farol_{ld}", (x0, 20, -54), (x0 + 4, 22, -53), "aco_escuro", faces={"n": "farol"})
    # as fendas de visão do motorista (o vidro grosso, escuro), no degrau de cima
    for k, x0 in enumerate((-15, -9, -3)):
        m.cubo(f"vidro_visor_{k}", (x0, 28, -47.5), (x0 + 4, 30, -47.5), "vidro")
    # ---------------------------------------------------------------- o casco de cima: as abas, o miolo, os lados de chapa
    # o miolo entre as abas (x ±13: o fundo dele não divide o plano com o das abas)
    gc.seg(m, "miolo", (-BAIXO, Y_ABA, Z_GLACIS), (BAIXO, Y_TETO - 1, Z_TROPA), "chassi", faces={"c": "nada"}, passo=26)
    # a parede da frente da tropa: a de baixo entre os lados do casco de baixo, a de cima até as abas (o fundo dela sem tinta: o da aba é a face)
    m.cubo("tropa_parede_frente", (-BAIXO + 1, 7, Z_TROPA), (BAIXO - 1, Y_ABA, Z_TROPA + 1), DENTRO, faces={"n": "nada"})
    m.cubo("tropa_parede_frente_alto", (-MEIO + 1, Y_ABA, Z_TROPA), (MEIO - 1, Y_TETO - 1, Z_TROPA + 1), DENTRO, faces={"n": "nada", "b": "nada"})
    for ld, x0, x1 in (("e", -MEIO, -BAIXO), ("d", BAIXO, MEIO)):
        gc.seg(m, f"aba_{ld}", (x0, Y_ABA, Z_GLACIS), (x1, Y_ABA + 1, Z1 - 1), "pintura", faces={"c": "nada"}, passo=26)
    for ld, x0, interno in (("e", -MEIO, "l"), ("d", MEIO - 1, "o")):
        gc.seg(m, f"lado_{ld}", (x0, Y_ABA + 1, Z_GLACIS), (x0 + 1, Y_TETO, Z1 - 1), "pintura", faces={interno: "interior"}, passo=26,
               zona=f"lado_{ld}")
    gc.seg(m, "teto", (-MEIO + 1, Y_TETO - 1, Z_GLACIS), (MEIO - 1, Y_TETO, Z1 - 1), "pintura", faces={"b": "nada"}, passo=26)
    # as escotilhas fechadas do teto (o motorista e a de trás) e o lugar da torre (a tampa redonda)
    m.cubo("escotilha_motorista", (-16, Y_TETO, -40), (-8, Y_TETO + 1, -32), "pintura")
    # a escotilha de trás fechada mora na "falta_0" (a peça que falta da base 9): a ABERTA (o acessório tropa_escotilha, a tampa de pé e o furo)
    # a esconde (NaBase4C.pose); os de antes, sem a pose, a mostram como sempre
    m.grupo("falta_0", (0, 0, 0))
    m.cubo("escotilha_tras", (4, Y_TETO, 20), (14, Y_TETO + 1, 30), "pintura", grupo="falta_0")
    m.cubo("tampa_da_torre", (-6, Y_TETO, -8), (6, Y_TETO + 1, 2), "aco_escuro")
    # ---------------------------------------------------------------- atrás: a parede, a rampa (porta_malas), as lanternas
    # a parede de trás com o vão da rampa (x -11..11, y 6..30): a rampa fechada o cobre
    m.cubo("parede_tras_e", (-MEIO, 6, Z1 - 1), (-11, Y_TETO, Z1), "pintura", faces={"n": "interior"})
    m.cubo("parede_tras_d", (11, 6, Z1 - 1), (MEIO, Y_TETO, Z1), "pintura", faces={"n": "interior"})
    m.cubo("parede_tras_alto", (-11, 30, Z1 - 1), (11, Y_TETO, Z1), "pintura", faces={"n": "interior"})
    m.grupo("porta_malas", (0, 6, Z1 + 1))
    m.cubo("rampa", (-11, 6, Z1), (11, 30, Z1 + 1), "pintura", faces={"n": "interior"}, grupo="porta_malas")
    for ld, x0 in (("e", -MEIO + 2), ("d", MEIO - 5)):
        m.cubo(f"lanterna_{ld}", (x0, 26, Z1), (x0 + 3, 29, Z1 + 1), "aco_escuro", faces={"s": "lanterna"})
    # ---------------------------------------------------------------- os acessórios e as rodas
    torre(m)
    rede(m)
    caixas(m)
    numeros(m)
    carregado(m)
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita")
    gc.rodas_eixos(m, X_RODA, EIXOS, raio=RAIO, largura=6)
    # sem as caixas de roda (as rodas ficam por fora do casco de baixo, debaixo das abas)
    m.cubos = [c for c in m.cubos if not c["nome"].startswith("caixa_de_roda_")]
    for i, z in enumerate(EIXOS):
        m.cubo(f"cubo_{i}e", (-BAIXO - 1, 7, z - 2), (-BAIXO, 11, z + 2), "aco_escuro")
        m.cubo(f"cubo_{i}d", (BAIXO, 7, z - 2), (BAIXO + 1, 11, z + 2), "aco_escuro")
    return m


META["notas"] = (
    "BLINDADO (M4A4): 112 x 42 px; o casco de baixo em ±13 (y 6..19), as abas e os lados de chapa em ±21 (y 19..34), a frente em "
    "degraus de z -56 a -42, a rampa de trás (porta_malas, presa embaixo: pivô (0, 6, 57), xRot -1,5) e as rodas de raio 9 nos "
    "eixos -36, -8 e 30. Abre só a rampa (portas 4). Amassa só os lados (m.permitidas). A torre (extra) sobe o alto a 43."
)
