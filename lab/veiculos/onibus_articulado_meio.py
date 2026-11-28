# -*- coding: utf-8 -*-
"""A CAIXA DO MEIO do ÔNIBUS DE 3 PARTES (a frente F6 da rota nova, 28/11/2026; o pedido do dono, 3.22: "ônibus de 3 partes (o articulado
atual tem 2)"; o plano da rota nova, a F6: "a frente da caixa de trás com a sanfona mais a traseira da da frente com o pivô, recombinadas").
130 x 40 x 46 px de caixa (8,1 x 2,5 x 2,9 m), mais a SANFONA na frente dela (a mesma da caixa de trás: o grupo "casa", a base 9 a gira de
-giro/2 em volta do pivô da frente, z -69, e ela fica no meio do ângulo entre a da frente e esta). As medidas e a junta estão no
lab/veiculos/_articulado.py.

O de 3 partes: a caixa da frente (onibus_articulado.py, 150 px, o pivô de trás em +79), esta (o pivô da frente em -69, o de trás em +69, a 4
px da ponta, como o da frente) e a caixa de trás (onibus_articulado_tras.py, o pivô em -69): 150 + 8 + 130 + 8 + 130 = 426 px, ~26,6 m (a
pesquisa da mobilidade, §2: os reais têm de 24 a 28 m). O jogo (Articulados.Corrente) põe cada caixa com o pivô da frente dela no pivô de
trás da de antes.

Da caixa de trás: o ANEL da frente (aberto no meio: a passagem), a SANFONA (com a rasgada, o acessório "sanfona_rasgada"), a porta logo
depois do anel (porta_direita), os lados, o teto com a escotilha e o ar-condicionado. Da traseira da caixa da frente: o EIXO de rodas
duplas 20 px antes da ponta (z +45; o da frente fica em +55, 20 antes de +75), o ANEL de trás e nenhuma tampa (o porta_malas vazio). A
porta do meio (porta_esquerda) entre o anel da frente e o eixo, no lugar da do meio da caixa da frente. As duas cores da cidade como nas
outras. Sem letra, sem número, sem marca. Não amassa. Tudo é proposta do agente; a palavra final é a foto.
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
Z0 = ar.TRAS_Z0                 # a ponta da frente (o anel de Z0 a Z0 + 2), -65
Z1 = ar.TRAS_Z1                 # a ponta de trás (o anel de Z1 - 2 a Z1), +65
INICIO = Z0 + ar.ANEL           # onde os lados começam (-63)
FIM = Z1 - ar.ANEL              # onde os lados acabam e começa o anel de trás (63)
PIVO_DE_TRAS = Z1 + 4           # o pivô de trás, a 4 px da ponta (o da caixa da frente: +79, a 4 px de +75)
EIXOS = [Z1 - 20]               # 45: 20 px antes da ponta, como o do meio da caixa da frente
PORTA = (-58, -42)              # logo depois do anel (porta_direita), como na caixa de trás
PORTA_MEIO = (6, 22)            # entre o anel e o eixo (porta_esquerda), como a do meio da caixa da frente
COLUNAS_E = [INICIO, -42, -21, 0, 21, 42, FIM - 1]
COLUNAS_D = ([-42, -21, PORTA_MEIO[0] - 1], [PORTA_MEIO[1], 42, FIM - 1])
JUNTAS_E = [INICIO, -42, -21, 0, 21, 42, FIM]
JUNTAS_D = ([INICIO, PORTA[0]], [PORTA[1], -21, PORTA_MEIO[0]], [PORTA_MEIO[1], 42, FIM])


def lados(m):
    ar.painel(m, "saia", "e", JUNTAS_E, 3, 18)
    ar.painel(m, "friso", "e", JUNTAS_E, 18, 20, "pintura2")
    ar.painel(m, "testeira", "e", JUNTAS_E, 40, 46, "pintura2", zona="teto")
    ar.janelas(m, "e", COLUNAS_E)
    for trecho in JUNTAS_D:
        ar.painel(m, f"saia{trecho[0]}", "d", trecho, 3, 18)
        ar.painel(m, f"friso{trecho[0]}", "d", trecho, 18, 20, "pintura2")
    ar.painel(m, "testeira", "d", [INICIO, PORTA[0], PORTA[1], -21, PORTA_MEIO[0], PORTA_MEIO[1], 42, FIM], 40, 46, "pintura2", zona="teto")
    m.cubo("coluna_d_frente", (MEIO - 1, 20, INICIO), (MEIO, 40, PORTA[0]), "pintura2", {"o": "interior"}, zona="lado_d")
    for colunas in COLUNAS_D:
        ar.janelas(m, "d", colunas)


def dentro(m):
    # os cortes do piso longe das pontas das rodas e das caixas de roda (o eixo em 45: as rodas de 37 a 53, as caixas de 36 a 54)
    ar.piso(m, [INICIO, -42, -21, 0, 21, 31, FIM])
    ar.caixas_internas(m, EIXOS)
    # os bancos de frente para a frente; os de cima das caixas de roda mais altos (como os da caixa de trás)
    fileiras = [(-56, 11), (-44, 11), (-32, 11), (-20, 11), (-8, 11), (4, 11), (16, 11), (28, 11), (40, 17), (52, 17)]
    ar.bancos(m, fileiras, vaos=(PORTA, PORTA_MEIO))


def modelo():
    m = gc.Modelo("onibus_articulado_meio", lado=512)
    m.abertura = META["abertura"]
    ar.anel(m, "anel", Z0, INICIO, "s")
    ar.anel(m, "anel_tras", FIM, Z1, "n")
    lados(m)
    ar.porta(m, "porta_frente", "porta_direita", *PORTA)
    ar.porta(m, "porta_meio", "porta_esquerda", *PORTA_MEIO)
    ar.teto(m, [INICIO, -42, -21, 0, 10, 20, 42, FIM], ((10, 20),))
    dentro(m)
    gc.rodas_eixos(m, MEIO - 3, EIXOS, raio=ar.RAIO, largura=5, duplas={0})
    gc.grupos_vazios(m, "porta_malas")
    ar.sanfona(m, ar.PIVO_NA_TRAS)
    ar.ar(m, -40, 4)
    return m


META = {
    "tipo": "ONIBUS_ARTICULADO_MEIO",
    "categoria": "MAQUINA",
    "largura": 40,
    "alturaMaxima": 46,
    # o "eixo da frente" é o PIVÔ da frente (z -69): a caixa do meio se apoia nele (a da frente a segura no anel giratório), como a caixa de
    # trás; a suspensão da Frota (os contatos) assenta a caixa pelo chão debaixo do pivô e do eixo
    "eixoFrente": ar.PIVO_NA_TRAS,
    "eixoTras": EIXOS[0],
    "raio": 8,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 3,
    "massa": 7.5,
    "portasDobraveis": True,
    "amassa": False,
    "fundoSemRodas": 3,
    "extras": {"ar": 0, "sanfona_rasgada": 0},
    "notas": (
        "A CAIXA DO MEIO do ônibus de 3 partes (a F6 da rota nova): a frente da caixa de trás (o anel, a sanfona no grupo 'casa', o pivô da "
        "frente em z -69) e a traseira da da frente (o eixo 20 px antes da ponta, o anel de trás, o pivô de trás em z +69, a 4 px da ponta). "
        "PORTAS: as duas à direita, de duas folhas que dobram para dentro: porta_direita = a da frente dela (logo depois do anel), "
        "porta_esquerda = a do meio; sem tampa (o porta_malas vazio). Os acessórios em ordem alfabética: ar=0, sanfona_rasgada=1 (a chance 0: "
        "quem liga é o Articulados). Não amassa."
    ),
}
