# -*- coding: utf-8 -*-
"""A CAIXA DE TRÁS do ÔNIBUS ARTICULADO (a 2ª parte da frente 4C, 12/11/2026; RU 19): 130 x 40 x 46 px de caixa (8,1 x 2,5 x 2,9 m), mais a
SANFONA na frente dela (o grupo "casa": a base 9 a gira de -giro/2 em volta do pivô, z -69, e ela fica no meio do ângulo entre as duas
caixas). As medidas e a junta estão no lab/veiculos/_articulado.py; a caixa da frente é o onibus_articulado.py.

Na frente, o ANEL da junta (aberto no meio: a passagem); as DUAS PORTAS do lado direito, de duas folhas que dobram para dentro (porta_direita,
logo depois do anel; porta_esquerda, entre o eixo e o motor: o articulado tem 4 portas); o EIXO de trás em z +13, de rodas duplas; atrás, a traseira do ônibus de hoje (lab/veiculos/onibus.py, traseira: as
lanternas de pé, a tampa do motor presa no alto, o vidro de trás, o letreiro apagado) e o MOTOR debaixo do banco do fundo. As duas cores da
cidade como na caixa da frente. Os acessórios: o ar-condicionado (o seu, no teto da de trás) e, desde a frente F6 da rota nova (28/11/2026), a
SANFONA RASGADA (os restos dela; a inteira some pelo bit 0 das peças que faltam). Não amassa.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
_LAB = os.path.dirname(_AQUI)
for _p in (_AQUI, _LAB):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402
import _articulado as ar  # noqa: E402

MEIO = ar.MEIO
Z0 = ar.TRAS_Z0                 # a ponta da frente (o anel de Z0 a Z0 + 2)
Z1 = ar.TRAS_Z1                 # o para-choque de trás
INICIO = Z0 + ar.ANEL           # onde os lados começam (-63)
FIM = Z1 - 2                    # a chapa de trás (63)
EIXOS = [13]
PORTA = (-58, -42)              # a da frente dela, logo depois do anel (porta_direita)
PORTA_TRAS = (26, 42)           # a de trás, entre o eixo e o motor (porta_esquerda): o articulado tem 4 portas
COLUNAS_E = [INICIO, -42, -21, 0, 21, 42, FIM - 1]
COLUNAS_D = ([-42, -21, 0, 21, PORTA_TRAS[0] - 1], [PORTA_TRAS[1], FIM - 1])
JUNTAS_E = [INICIO, -42, -21, 0, 21, 42, FIM]
JUNTAS_D = ([INICIO, PORTA[0]], [PORTA[1], -21, 0, 21, PORTA_TRAS[0]], [PORTA_TRAS[1], FIM])


def lados(m):
    ar.painel(m, "saia", "e", JUNTAS_E, 3, 18)
    ar.painel(m, "friso", "e", JUNTAS_E, 18, 20, "pintura2")
    ar.painel(m, "testeira", "e", JUNTAS_E, 40, 46, "pintura2", zona="teto")
    ar.janelas(m, "e", COLUNAS_E)
    for trecho in JUNTAS_D:
        ar.painel(m, f"saia{trecho[0]}", "d", trecho, 3, 18)
        ar.painel(m, f"friso{trecho[0]}", "d", trecho, 18, 20, "pintura2")
    ar.painel(m, "testeira", "d", [INICIO, PORTA[0], PORTA[1], -21, 0, 21, PORTA_TRAS[0], PORTA_TRAS[1], FIM], 40, 46, "pintura2", zona="teto")
    m.cubo("coluna_d_frente", (MEIO - 1, 20, INICIO), (MEIO, 40, PORTA[0]), "pintura2", {"o": "interior"}, zona="lado_d")
    for colunas in COLUNAS_D:
        ar.janelas(m, "d", colunas)


def traseira(m):
    """A traseira do ônibus de hoje (lab/veiculos/onibus.py, traseira), com a chapa em z FIM e o para-choque até Z1."""
    z = FIM
    m.cubo("para_choque_t", (-MEIO, 3, Z1 - 1), (MEIO, 6, Z1), "plastico", zona="traseira")
    m.cubo("traseira_baixo", (-MEIO, 3, z), (MEIO, 6, z + 1), "chassi", zona="traseira")
    for lado, x0, x1, s in (("e", -MEIO, -17, -1), ("d", 17, MEIO, 1)):
        m.cubo(f"traseira_canto_{lado}", (x0, 6, z), (x1, 22, z + 1), faces={"n": "interior"}, zona="traseira")
        xa, xb = sorted((s * 17.5, s * 19.5))
        m.cubo(f"seta_{lado}", (xa, 9, z + 1), (xb, 12, z + 2), "luz:C07A26")
        m.cubo(f"lanterna_{lado}", (xa, 12, z + 1), (xb, 21, z + 2), "lanterna")
    m.grupo("porta_malas", (0, 22, z + 1))
    m.cubo("tampa_motor", (-17, 6, z), (17, 22, z + 1), faces={"n": "interior"}, grupo="porta_malas", zona="traseira")
    m.cubo("tampa_grelha", (-12, 14, z + 1), (12, 20, z + 2), "motor", grupo="porta_malas")
    m.cubo("placa", (-4, 8, z + 1), (4, 11, z + 2), "cor:CFCBBA", grupo="porta_malas")
    m.cubo("motor", (-14, 6, z - 12), (14, 21, z), "motor")
    m.cubo("traseira_meio", (-MEIO, 22, z), (MEIO, 26, z + 1), faces={"n": "interior"}, zona="traseira")
    m.cubo("vidro_traseiro", (-MEIO + 1, 26, z + 0.5), (MEIO - 1, 40, z + 0.5), "vidro")
    for lado, x in (("e", -MEIO), ("d", MEIO - 1)):
        m.cubo(f"coluna_t_{lado}", (x, 26, z), (x + 1, 40, z + 1), "pintura2", zona="traseira")
    m.cubo("traseira_alto", (-MEIO, 40, z), (MEIO, 46, z + 1), "pintura2", faces={"n": "interior"}, zona="teto")
    m.cubo("letreiro_tras", (-6, 41, z + 1), (6, 45, z + 2), "letreiro")


def dentro(m):
    # os cortes do piso longe das pontas das rodas e das caixas de roda (4, 5, 21, 22: o TrensTest acusava o 21 no plano do pneu)
    ar.piso(m, [INICIO, -42, -21, 0, 31, 42, FIM])
    ar.caixas_internas(m, EIXOS)
    fileiras = [(-56, 11), (-44, 11), (-32, 11), (-20, 11), (-8, 11), (4, 17), (16, 17), (28, 11), (40, 11)]
    ar.bancos(m, fileiras, vaos=(PORTA, PORTA_TRAS))
    # o banco do fundo, em cima do motor (como o do ônibus de hoje)
    m.cubo("banco_fundo", (-MEIO + 2, 21, FIM - 12), (MEIO - 2, 23, FIM - 7), "banco")
    m.cubo("encosto_fundo", (-MEIO + 2, 23, FIM - 7), (MEIO - 2, 32, FIM - 6), "banco")


def modelo():
    m = gc.Modelo("onibus_articulado_tras", lado=512)
    m.abertura = META["abertura"]
    ar.anel(m, "anel", Z0, INICIO, "s")
    lados(m)
    ar.porta(m, "porta_tras", "porta_direita", *PORTA)
    ar.porta(m, "porta_fundo", "porta_esquerda", *PORTA_TRAS)
    traseira(m)
    ar.teto(m, [INICIO, -42, -21, 0, 10, 20, 42, FIM], ((10, 20),))
    dentro(m)
    gc.rodas_eixos(m, MEIO - 3, EIXOS, raio=ar.RAIO, largura=5, duplas={0})
    ar.sanfona(m, ar.PIVO_NA_TRAS)
    ar.ar(m, -40, 4)
    return m


META = {
    "tipo": "ONIBUS_ARTICULADO_TRAS",
    "categoria": "MAQUINA",
    "largura": 40,
    "alturaMaxima": 46,
    # o "eixo da frente" é o PIVÔ (z -69): a caixa de trás se apoia nele (a da frente a segura no anel giratório); a suspensão da Frota (os
    # contatos) assenta a caixa pelo chão debaixo do pivô e do eixo de trás
    "eixoFrente": ar.PIVO_NA_TRAS,
    "eixoTras": EIXOS[0],
    "raio": 8,
    "abertura": 1.3,
    "tampaDeLado": False,
    "portas": 7,
    "massa": 7.0,
    "portasDobraveis": True,
    "amassa": False,
    "fundoSemRodas": 3,
    "extras": {"ar": 0, "sanfona_rasgada": 0},
    "notas": (
        "A CAIXA DE TRÁS do articulado, com a SANFONA no grupo 'casa' (a base 9: o giro da casa, -giro/2 em volta do pivô em z -69; o "
        "Articulados.java põe o pivô dela no da caixa da frente, z +79 lá). PORTAS: as duas à direita, de duas folhas que dobram para dentro: "
        "porta_direita = a da frente dela (logo depois do anel), porta_esquerda = a de trás (entre o eixo e o motor); portaAberta 2 = a tampa do "
        "motor (presa no alto: xRot +1,3, como a do ônibus de hoje). Os acessórios em ordem alfabética: ar=0, sanfona_rasgada=1 (a chance 0: "
        "quem liga é o Articulados; a rasgada, a F6 da rota nova, 28/11/2026, vai junto com o bit 0 das peças que faltam, que esconde a "
        "sanfona inteira, e os bits 1 a 4 tiram os pedaços dela: lab/veiculos/_articulado.py, sanfona_rasgada). Não amassa."
    ),
}
