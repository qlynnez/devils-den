# -*- coding: utf-8 -*-
"""A CARRETA DE CONTÊINER (o "dolly"; a decoração parte 3, a onda 4, a frente 4C, 05/11/2026; a lista §3.5, `carreta_de_conteiner`, AE 34; a
resposta 11 do dono: "os dollies" ele tinha pedido): a plataforma baixa de roletes rebocada, MAQUINA (fora da rua), com o mesmo comprimento e o
mesmo engate da carreta de bagagem de hoje (a frente 30 px do meio, o fundo 24: entra na fila de bagagem no lugar dela, NoAeroporto). Proposta
do agente.

- a PLATAFORMA de 2,1 x 1,6 m a 0,5 m do chão: a mesa de ROLETES (os cilindros a cada 2 px), as cantoneiras, os quatro BATENTES de canto, as
  quatro rodinhas, a BARRA de reboque dobrada para a frente com o olhal;
- os acessórios (o lugar sorteia: AeroportoDaMeta 4C, Aeroporto4C): o CONTÊINER DE PORÃO ("conteiner": o desenho da PECA_CONTEINER de hoje, o
  LD3 com o canto chanfrado, a chapa com as juntas e a cortina de lona) ou ABERTO ("conteiner_aberto": a cortina levantada, enrolada em cima,
  e as malas dentro: o lado de dentro de verdade), ou o PALLET DE AVIÃO ("pallet": a chapa de alumínio com as caixas e a rede preta de malha
  larga por cima); sem nenhum, a vazia. A tombada é a pose (o lugar põe o contêiner caído ao lado: a PECA_CONTEINER de hoje).
Não amassa.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402

MEIO = 13           # a meia largura da plataforma (26 px = 1,6 m: a MESMA caixa da carreta de bagagem, a troca no lugar da fila não
                    # anda ninguém do pátio)
Z0, Z1 = -10, 24    # a plataforma (o fundo é o mesmo da carreta de bagagem: 24)
Y_MESA = 8          # o alto da mesa de roletes (0,5 m)
ZC = (Z0 + Z1) / 2  # o meio da plataforma (o contêiner fica nele)

META = {
    "tipo": "CARRETA_DE_CONTEINER",
    "categoria": "MAQUINA",
    "comprimento": 54,
    "largura": 26,
    "eixoFrente": -4,
    "eixoTras": 18,
    "raio": 3,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 0,
    "massa": 0.6,
    "amassa": False,
    "fundoSemRodas": 2,
    "extras": {"conteiner": 0.0, "conteiner_aberto": 0.0, "pallet": 0.0},
    "cores": [["46525A", 30], ["3F5C80", 20], ["C8A23A", 20], ["6B6E72", 30]],
    "notas": "",
}

CHAPA = "chapa_conteiner"      # o alumínio com as juntas (não tinge: a cor da carreta é a do quadro)


def plataforma(m):
    """A plataforma: o quadro de aço (as cantoneiras na cor), a mesa de roletes, os batentes, as rodinhas e a barra."""
    m.cubo("quadro", (-MEIO, 5, Z0), (MEIO, Y_MESA - 1, Z1), "pintura", faces={"b": "chassi"})
    gc.seg(m, "mesa", (-MEIO + 1.5, Y_MESA - 1, Z0 + 1), (MEIO - 1.5, Y_MESA, Z1 - 1), "roletes", faces={"b": "nada"}, passo=17)
    for ld, x0 in (("e", -MEIO), ("d", MEIO - 1.5)):
        m.cubo(f"cantoneira_{ld}", (x0, Y_MESA - 1, Z0), (x0 + 1.5, Y_MESA, Z1), "pintura")
    for k, (x0, z0) in enumerate(((-MEIO, Z0), (MEIO - 2, Z0), (-MEIO, Z1 - 2), (MEIO - 2, Z1 - 2))):
        m.cubo(f"batente_{k}", (x0, Y_MESA, z0), (x0 + 2, Y_MESA + 3, z0 + 2), "cor:C8A23A")
    # as rodinhas (raio 3) nos dois eixos, presas no quadro pelos garfos
    for k, z in enumerate((-4, 18)):
        for ld, x0 in (("e", -11), ("d", 8)):
            m.cubo(f"garfo_{k}{ld}", (x0 + 1, 3, z - 1), (x0 + 2, 5, z + 1), "aco_escuro")
            m.cubo(f"roda_{k}{ld}", (x0, 0, z - 3), (x0 + 3, 6, z + 3), "pneu", faces={"l": "roda", "o": "roda"}, grupo="rodas")
    # a barra de reboque: do quadro para a frente, baixa, com o olhal
    m.cubo("barra", (-1, 3, -28), (1, 5, Z0), "cor:C8A23A")
    for ld, x0 in (("e", -6), ("d", 4)):
        m.cubo(f"barra_braco_{ld}", (x0, 4, Z0 - 4), (x0 + 2, 5, Z0), "cor:C8A23A")
    m.cubo("olhal", (-2, 3, -30), (2, 5, -28), "aco_escuro")


def conteiner(m, g, aberto):
    """O contêiner de porão (o desenho da PECA_CONTEINER, M4A2e2: o LD3 com o canto chanfrado, a chapa com as juntas, a base de alumínio, o
    quadro da porta) em cima da mesa, a porta para o lado esquerdo (-x: o lado da fila que se vê). Oco: as chapas de 1 px, o piso, o teto;
    o fechado com a cortina de lona, o aberto com a cortina enrolada em cima e as malas dentro."""
    y = Y_MESA
    z0, z1 = ZC - 12, ZC + 12
    m.cubo(f"{g}_base", (-12, y, z0), (12, y + 1.5, z1), "aluminio", grupo=g)
    yb = y + 1.5
    m.cubo(f"{g}_fundo", (11, yb, z0 + 1), (12, y + 25, z1 - 1), CHAPA, faces={"o": "interior_aviao"}, grupo=g)
    m.cubo(f"{g}_chanfro", (12, y + 6, z0 + 1), (15, y + 25, z1 - 1), CHAPA, faces={"o": "nada"}, grupo=g)
    for k, z in enumerate((z0, z1 - 1)):
        m.cubo(f"{g}_parede_{k}", (-12, yb, z), (12, y + 25, z + 1), CHAPA, faces={("s" if k == 0 else "n"): "interior_aviao"}, grupo=g)
    m.cubo(f"{g}_teto", (-12, y + 25, z0), (15, y + 26, z1), CHAPA, faces={"b": "interior_aviao"}, grupo=g)
    m.cubo(f"{g}_piso", (-11, yb, z0 + 1), (11, yb + 0.5, z1 - 1), "aluminio", faces={"c": "interior_aviao"}, grupo=g)
    # o quadro da porta (a boca do lado -x)
    for k, (za, zb) in enumerate(((z0, z0 + 1.5), (z1 - 1.5, z1))):
        m.cubo(f"{g}_quadro_{k}", (-13, yb, za), (-12, y + 24, zb), "aluminio", grupo=g)
    m.cubo(f"{g}_quadro_cima", (-13, y + 24, z0), (-12, y + 26, z1), "aluminio", grupo=g)
    if not aberto:
        m.cubo(f"{g}_cortina", (-12.5, yb, z0 + 1.5), (-12.5, y + 24, z1 - 1.5), "lona_rasgada", faces={"l": "nada"}, grupo=g)
        for k, z in enumerate((z0 + 6, z1 - 7)):
            m.cubo(f"{g}_cinta_{k}", (-13, y + 8, z), (-12.8, y + 24, z + 1), "cor:3A3C40", grupo=g)
    else:
        # a cortina enrolada em cima da boca e as malas dentro (as cores das malas novas)
        m.cubo(f"{g}_rolo", (-14.5, y + 21, z0 + 1.5), (-12, y + 24, z1 - 1.5), "lona", grupo=g)
        for k, (x0, z, w, h, cor) in enumerate(((-10, z0 + 2, 7, 10, "2A2C30"), (-10, z0 + 10, 8, 6, "3A4A6A"), (-2, z0 + 3, 9, 13, "6A2E2A"),
                                                 (-9, z0 + 16, 6, 9, "4A4A44"), (-1, z0 + 14, 8, 7, "2A2C30"))):
            m.cubo(f"{g}_mala_{k}", (x0, yb + 0.5, z), (x0 + w, yb + 0.5 + h, z + 6), f"cor:{cor}", grupo=g)


def pallet(m, g):
    """O pallet de avião: a chapa de alumínio de 2 x 1,5 m com o trilho da beira, as caixas de papelão empilhadas e a rede preta por cima."""
    y = Y_MESA
    # a chapa entre os batentes da frente e de trás (de antes, ela os cobria: as faces de baixo no mesmo plano)
    m.cubo(f"{g}_chapa", (-MEIO + 0.5, y, Z0 + 2), (MEIO - 0.5, y + 1, Z1 - 2), "aluminio", grupo=g)
    for k, (x0, z0, w, d, h) in enumerate(((-12, -8, 11, 13, 9), (0, -8, 12, 13, 12), (-12, 6, 13, 15, 13), (2, 6, 10, 15, 8), (-6, -2, 10, 12, 6))):
        yb = y + 1 + (12 if k == 4 else 0)
        m.cubo(f"{g}_caixa_{k}", (x0, yb, z0), (x0 + w, yb + h, z0 + d), "papelao", grupo=g)
    # a rede: por cima e pelos lados, a 0,3 px das caixas (a malha larga, vazada)
    m.cubo(f"{g}_rede_cima", (-12.3, y + 19.3, -8.3), (12.3, y + 19.6, 21.3), "rede_larga", grupo=g)
    for ld, x0 in (("e", -12.6), ("d", 12.3)):
        m.cubo(f"{g}_rede_{ld}", (x0, y + 1, -8.3), (x0 + 0.3, y + 19.3, 21.3), "rede_larga", grupo=g)
    for k, z in enumerate((-8.6, 21.3)):
        m.cubo(f"{g}_rede_ponta_{k}", (-12.3, y + 1, z), (12.3, y + 19.3, z + 0.3), "rede_larga", grupo=g)


def modelo():
    m = gc.Modelo("carreta_de_conteiner", lado=256)
    # sem vidro: um PNG de detalhes só (o TrensTest)
    m.detalhe_unico = True
    m.amassa = False
    plataforma(m)
    m.grupo("extra_conteiner", (0, 0, 0))
    conteiner(m, "extra_conteiner", False)
    m.grupo("extra_conteiner_aberto", (0, 0, 0))
    conteiner(m, "extra_conteiner_aberto", True)
    m.grupo("extra_pallet", (0, 0, 0))
    pallet(m, "extra_pallet")
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas", "rodas", "aros")
    return m


META["notas"] = (
    "CARRETA DE CONTÊINER (a frente 4C): a plataforma de z -10 a 24 (o meio em 7), a barra até o olhal em z -30 (a frente da carreta de "
    "bagagem: o mesmo engate da fila); o contêiner, o aberto e o pallet são os acessórios (um de cada vez). Não amassa; as rodinhas no grupo "
    "rodas (sem os aros: a carreta sem rodas apoia no quadro, y 2)."
)
