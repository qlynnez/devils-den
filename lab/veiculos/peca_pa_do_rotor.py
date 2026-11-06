# -*- coding: utf-8 -*-
"""A PÁ DO ROTOR SOLTA (a decoração parte 3, a onda 4, a frente 4C, 05/11/2026; a lista §3.3, `pa_do_rotor`, MI 23; "hoje o rotor arrancado
some"): a pá do rotor do helicóptero (helicoptero.py: 8 px de corda, 7 m), solta no chão junto do helicóptero sem rotor. Proposta do agente.

Fixo: o PUNHO da raiz (a peça grossa de aço com os pinos), deitado no chão em z -56 a -50. Os acessórios (um de cada vez; o lugar escolhe):
"inteira" (a pá deitada no chão, presa no punho), "torta" (a metade de fora dobrada de lado, 24 graus), "partida" (partida em duas: a raiz
com a ponta rasgada e a ponta caída ao lado, girada), "cavaletes" (a pá em cima de dois cavaletes de madeira, o punho tirado no chão embaixo
da raiz: a manutenção interrompida). A borda de ataque mais clara (a fita gasta).
Não amassa.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402

META = {
    "tipo": "PECA_PA_DO_ROTOR",
    "categoria": "PECA",
    "comprimento": 112,
    "largura": 12,
    "eixoFrente": 0,
    "eixoTras": 0,
    "raio": 0,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 0,
    "massa": 0.2,
    "amassa": False,
    "fundoSemRodas": 0,
    "extras": {"cavaletes": 0.0, "inteira": 0.0, "partida": 0.0, "torta": 0.0},
    "cores": [["2E3230", 50], ["3A3E3A", 50]],
    "notas": "",
}

PA = "aco_escuro"
BORDA = "cor:6A6C66"


def pa(m, g, y, z0, z1, nome="pa"):
    """Um pedaço da pá deitada (de z0 a z1, em y): a chapa de 8 px de corda e 1 px de grossura, a borda de ataque clara."""
    gc.seg(m, f"{g}_{nome}", (-4, y, z0), (3, y + 1, z1), PA, grupo=g, passo=28)
    gc.seg(m, f"{g}_{nome}_borda", (3, y, z0), (4, y + 1.2, z1), BORDA, grupo=g, passo=28)


def modelo():
    m = gc.Modelo("peca_pa_do_rotor", lado=256)
    # sem vidro: um PNG de detalhes só (o TrensTest)
    m.detalhe_unico = True
    m.amassa = False
    z0, z1 = -50, 56
    # o punho da raiz (fixo), deitado no chão
    m.cubo("punho", (-3, 0, -56), (3, 2.5, z0), "aco")
    m.cubo("punho_pinos", (-1, 2.5, -55), (1, 3, -51), "cor:2A2A2A")
    # a CAIXA da peça (só a medida: as faces sem nada, não se desenha): a Ficha e a Pegada cobrem a pá inteira de qualquer jeito (a partida
    # caída de lado, os cavaletes), não só o punho; quem a põe confere o chão e os vizinhos da pá toda
    gc.seg(m, "caixa_da_pa", (-7, 0, -56), (18, 1, 56), "nada", passo=28)
    # a inteira, deitada
    g = "extra_inteira"
    m.grupo(g, (0, 0, 0))
    pa(m, g, 0, z0, z1)
    # a torta: a raiz reta até o meio, a metade de fora dobrada de lado (o grupo girado em volta do ponto da dobra)
    g = "extra_torta"
    m.grupo(g, (0, 0, 0))
    pa(m, g, 0, z0, 6)
    m.grupo("torta_ponta", (0, 0, 6), pai=g, rotacao=(0, 24, 0))
    pa(m, "torta_ponta", 0, 6, z1, nome="ponta")
    # a partida: a raiz com a ponta rasgada (os dentes) e a ponta solta caída ao lado
    g = "extra_partida"
    m.grupo(g, (0, 0, 0))
    pa(m, g, 0, z0, 4)
    for k, (x0, x1, d) in enumerate(((-4, -1, 3), (-1, 1.5, 1), (1.5, 4, 4))):
        m.cubo(f"partida_dente_{k}", (x0, 0, 4), (x1, 1, 4 + d), PA, grupo=g)
    m.grupo("partida_ponta", (14, 0, 14), pai=g, rotacao=(0, -16, 0))
    pa(m, "partida_ponta", 0, 12, 52, nome="ponta")
    m.cubo("partida_ponta_dente", (-4, 0, 10), (1, 1, 12), PA, grupo="partida_ponta")
    # nos cavaletes: os dois cavaletes de madeira (as pernas abertas em A, a travessa) e a pá em cima
    g = "extra_cavaletes"
    m.grupo(g, (0, 0, 0))
    yc = 11
    for k, z in enumerate((-30, 30)):
        m.cubo(f"cavalete_travessa_{k}", (-7, yc - 1.5, z - 1), (7, yc, z + 1), "madeira_de_pallet", grupo=g)
        for j, x0 in enumerate((-6, 5)):
            for i, dz in enumerate((-2.5, 1.5)):
                m.cubo(f"cavalete_perna_{k}{j}{i}", (x0, 0, z + dz), (x0 + 1, yc - 1.5, z + dz + 1), "madeira_de_pallet", grupo=g)
    pa(m, g, yc, z0 + 2, z1)
    m.cubo("cavaletes_raiz", (-3, yc, z0 + 1), (3, yc + 1.5, z0 + 2), "aco", grupo=g)
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas", "rodas", "aros")
    return m


META["notas"] = "PÁ DO ROTOR SOLTA (a frente 4C): de z -56 (o punho) a 56, 8 px de corda; os quatro jeitos são os acessórios."
