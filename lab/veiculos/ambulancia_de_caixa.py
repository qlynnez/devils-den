# -*- coding: utf-8 -*-
"""A AMBULÂNCIA DE CAIXA (a UTI móvel de módulo quadrado; a decoração parte 3, a onda 2, a frente 2C, 30/10/2026; a lista §3.4,
`ambulancia_de_caixa`, SA 40; o dono pediu "tipos novos" de veículo, [[veiculos-do-dono]]): a outra ambulância que todo mundo conhece, de
silhueta quadrada, bem diferente do furgão de teto alto de hoje (lab/veiculos/ambulancia.py). 100 x 36 px (6,25 m na escala 0,9 da frota):
na frente, a cabine baixa de caminhão leve (30 de largura, 32 de alto, o capô curto); atrás, o MÓDULO quadrado, mais largo e mais alto que
ela (36 x 46, os cantos retos com o friso). A cor 1 é o branco da ambulância (Pinturas.ambulanciaDeCaixa); a cor 2, a FAIXA DA CIDADE
embaixo e no alto do módulo; a CRUZ vermelha de 14 px num quadrado branco nos lados e no teto (a do resgate dos bombeiros: o vermelho com a
faixa branca, a cruz no quadrado branco). Por dentro: a maca no meio, o banco do lado, os armários, o cilindro verde preso, o trilho do soro.

Os acessórios (quem sorteia é o lugar: mods/carros NoHospital, NasBaias, Resgates; a chance da ficha é 0):
- as duas FOLHAS de trás: `folhas_fechadas` ou `folhas_abertas` (as duas abertas para os lados, o de dentro à mostra);
- a PORTA DE CORRER do lado direito: `porta_lateral_fechada` ou `porta_lateral_aberta` (corrida para trás);
- os ARMÁRIOS DE FORA abertos: `armario_1` e `armario_2` (os do lado esquerdo), `armario_3` (o da frente do lado direito);
- o `giroflex` (a barra no alto da frente do módulo, as lentes apagadas) e a `maca` (o socorro interrompido a tira: ela está no chão).
Amassa como a ambulância de hoje (a frente, a traseira, os lados, o teto leve). Sem palavra.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _trem as tr  # noqa: E402
import _servico as sv  # noqa: E402

L0, L1 = -50, 50            # de para-choque a para-choque
WC = 15                     # a meia largura da cabine (30 px)
WM = 18                     # a meia largura do módulo (36 px)
ZC = (-40, -22)             # a cabine (atrás do capô)
ZM = (-21, 49)              # o módulo
YM = (6, 46)                # o módulo: o piso e o teto
Y_CABINE = 32
EIXOS = (-32, 33)
RAIO = 6
X_RODA = 12.5
CRUZ = "cor:D8D6CE+cruz:A8302A:12"
CRUZ_DO_TETO = "cor:D8D6CE+cruz:A8302A:14"
PORTA_LATERAL = (-18, -4)   # o vão da porta de correr (z), do lado direito
ARMARIOS = {"armario_1": (-1, 5, 17), "armario_2": (-1, 22, 34), "armario_3": (1, 5, 17)}   # o lado (-1 esquerdo) e o z
Y_ARMARIO = (9, 21)         # a altura das portinhas dos armários de fora (embaixo da cruz)
X_FOLHA = WM - 3            # as folhas de trás vão do meio até aqui; daqui à quina, a coluna com a lanterna
# a frente e a traseira não amassam (a régua dos amassados de ponta é a dos carros, que recuam a ponta: o CarrosTest confere o recuo de cada canto)
LADOS_DOS_AMASSADOS = {"frente": ("normal",), "traseira": ("normal",), "teto": ("normal", "leve"),
                       "lado_e": ("normal", "leve", "pesada_frente", "pesada_tras", "raspada"),
                       "lado_d": ("normal", "leve", "pesada_frente", "pesada_tras", "raspada")}

META = {
    "tipo": "AMBULANCIA_DE_CAIXA",
    "categoria": "MAQUINA",
    "comprimento": 100,
    "largura": 36,
    "portas": 3,
    "abertura": 0.0,
    "massa": 4.0,
    "eixoFrente": EIXOS[0],
    "eixoTras": EIXOS[1],
    "fundoSemRodas": 4,
    "extras": {"armario_1": 0, "armario_2": 0, "armario_3": 0, "folhas_abertas": 0, "folhas_fechadas": 0, "giroflex": 0, "maca": 0,
               "porta_lateral_aberta": 0, "porta_lateral_fechada": 0},
    "amassa": True,
}


def cabine(m):
    preto = tr.PRETO
    z0, z1 = ZC
    # o capô curto e a frente (a grade, os faróis), o para-choque
    tr.cubo(m, "capo", (-WC + 1, 4, L0 + 1), (WC - 1, 17, z0), "pintura", {"n": "frente", "b": "chassi"}, zona="frente")
    tr.cubo(m, "grade", (-8, 8, L0 + 1 - tr.FOLGA), (8, 14, L0 + 1 - tr.FOLGA), "grade", None)
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 9, s * 13))
        tr.cubo(m, f"farol_{lado}", (xa, 10, L0 + 1 - tr.FOLGA), (xb, 13, L0 + 1 - tr.FOLGA), "farol", None, uv="caixa/farol")
    tr.cubo(m, "para_choque", (-WC, 4, L0), (WC, 8, L0 + 1), "plastico", {"s": "nada"}, zona="frente")
    # a cabine: o assoalho, a testa, o teto, as colunas, o para-brisa; as portas abrem (os grupos porta_esquerda e porta_direita)
    tr.cubo(m, "assoalho", (-WC + 1, 4, z0), (WC - 1, 9, z1), "chassi", {"c": "interior"})
    tr.cubo(m, "teto_cabine", (-WC, Y_CABINE - 1, z0 - 2), (WC, Y_CABINE, z1), "pintura", {"b": "interior"}, zona="teto")
    tr.cubo(m, "para_brisa", (-WC + 1, 17, z0 - 1.5), (WC - 1, Y_CABINE - 1, z0 - 1.5), "vidro", None)
    tr.cubo(m, "painel", (-WC + 1, 17, z0), (WC - 1, 20, z0 + 3), "interior", None)
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * WC, s * (WC - 1)))
        tr.cubo(m, f"coluna_a_{lado}", (xa, 17, z0 - 2), (xb, Y_CABINE - 1, z0), "pintura", {"o" if s > 0 else "l": "interior"},
                uv="caixa/coluna_a")
        g = "porta_esquerda" if s < 0 else "porta_direita"
        m.grupo(g, (s * WC, 10, z0))
        # a porta com o recorte da roda da frente (a roda vai de EIXOS[0] - RAIO a EIXOS[0] + RAIO, até 2 * RAIO de altura): por cima dela
        # inteira, e embaixo só antes e depois da roda (a face de fora da roda e a da porta no mesmo plano pontilhavam no jogo)
        dentro = {"o" if s > 0 else "l": "interior"}
        tr.cubo(m, f"porta_{lado}", (xa, 2 * RAIO, z0), (xb, 19, z1), "pintura", dentro, g, zona=f"lado_{lado}", uv="caixa/porta")
        tr.cubo(m, f"porta_frente_{lado}", (xa, 4, z0), (xb, 2 * RAIO, EIXOS[0] - RAIO - 0.5), "pintura", dentro, g, zona=f"lado_{lado}",
                uv="caixa/porta_frente")
        tr.cubo(m, f"porta_tras_{lado}", (xa, 4, EIXOS[0] + RAIO + 0.5), (xb, 2 * RAIO, z1), "pintura", dentro, g, zona=f"lado_{lado}",
                uv="caixa/porta_tras")
        tr.cubo(m, f"vidro_porta_{lado}", (s * (WC - 0.5), 19, z0 + 1), (s * (WC - 0.5), Y_CABINE - 2, z1 - 1), "vidro", None, g)
        tr.cubo(m, f"moldura_porta_{lado}", (xa, Y_CABINE - 2, z0), (xb, Y_CABINE - 1, z1), "pintura", None, g, uv="caixa/moldura")
    tr.gc.bancos(m, 9, z0 + 6, z0 + 12, WC)
    # o degrau do motorista e o chassi debaixo do módulo
    tr.cubo(m, "chassi", (-10, 4, z1), (10, YM[0] - tr.FOLGA, L1 - 2), preto, {"c": "nada"})


def modulo(m):
    z0, z1 = ZM
    y0, y1 = YM
    # o piso, o teto (com a cruz grande) e a testa (a frente do módulo, por cima da cabine)
    tr.cubo(m, "piso", (-WM, y0, z0), (WM, y0 + 1, z1), "chassi", {"c": "interior"})
    tr.chapa(m, "teto_modulo", -WM, WM, y1, z0, z1, "pintura", zona="teto", passo=72)
    tr.cubo(m, "cruz_do_teto", (-7, y1 + tr.FOLGA, 8), (7, y1 + tr.FOLGA, 22), CRUZ_DO_TETO, None)
    tr.cubo(m, "testa", (-WM, Y_CABINE, z0 - 1), (WM, y1, z0), "pintura", {"s": "interior"}, zona="frente")
    tr.cubo(m, "testa_baixo", (-WM, y0, z0 - 1), (-WC, Y_CABINE, z0), "pintura", {"s": "interior"}, zona="frente")
    tr.cubo(m, "testa_baixo_d", (WC, y0, z0 - 1), (WM, Y_CABINE, z0), "pintura", {"s": "interior"}, zona="frente")
    # os lados: o esquerdo inteiro; o direito com o vão da porta de correr. A faixa da cidade (a pintura 2) embaixo e no alto
    for lado, s, zona in tr.lados():
        x = s * (WM - 0.6)
        trechos = [(z0, z1)] if s < 0 else [(z0, PORTA_LATERAL[0]), (PORTA_LATERAL[1], z1)]
        for k, (za, zb) in enumerate(trechos):
            tr.painel(m, f"parede{k}", x, y0, y1, za, zb, "pintura", lado, zona=True, uv=f"caixa/parede_{lado}{k}")
            tr.painel(m, f"faixa_baixo{k}", x + s * tr.FOLGA, 13, 16, za, zb, "pintura2", lado, zona=True, uv=f"caixa/faixa_b_{lado}{k}")
            tr.painel(m, f"faixa_alto{k}", x + s * tr.FOLGA, 41, 43, za, zb, "pintura2", lado, zona=True, uv=f"caixa/faixa_a_{lado}{k}")
        if s > 0:
            # o alto do vão da porta (a chapa por cima dela)
            tr.painel(m, "sobre_porta", x, 42, y1, PORTA_LATERAL[0], PORTA_LATERAL[1], "pintura", lado, zona=True, uv="caixa/sobre_porta")
        # a cruz no quadrado branco, no alto do meio do lado (por cima das portinhas dos armários, que ficam embaixo)
        tr.cubo(m, f"cruz_{lado}", (s * WM, 24, 20), (s * WM, 40, 36), CRUZ, None, uv=f"caixa/cruz")
        # as luzes das quinas de trás (apagadas) e as portinhas fechadas dos armários (a veneziana)
        tr.cubo(m, f"luz_quina_{lado}", (s * WM, 38, z1 - 4), (s * WM, 41, z1 - 1), "luz:A02A22", None, uv="caixa/luz")
        for nome, (ladoA, za, zb) in ARMARIOS.items():
            if ladoA == s:
                tr.cubo(m, f"portinha_{nome}", (s * WM, Y_ARMARIO[0], za), (s * WM, Y_ARMARIO[1], zb), "grade_aco", None,
                        uv="caixa/portinha")
        if s < 0:
            tr.cubo(m, "portinha_tras_d", (WM, Y_ARMARIO[0], 22), (WM, Y_ARMARIO[1], 34), "grade_aco", None, uv="caixa/portinha")
    # a traseira: o batente de cima e o de baixo das folhas, as colunas das quinas (as lanternas nelas, fora das folhas), o degrau
    tr.cubo(m, "batente_alto", (-WM + 0.6, 44, z1), (WM - 0.6, y1, z1 + 0.7), "pintura", {"n": "interior"}, zona="traseira")
    tr.cubo(m, "batente_baixo", (-WM + 0.6, y0, z1), (WM - 0.6, 8, z1 + 0.7), "pintura", {"n": "interior"}, zona="traseira")
    tr.cubo(m, "degrau", (-12, 4, z1 + 0.7), (12, 5, L1 - 0.3), "aco", None)
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * X_FOLHA, s * WM))
        # a coluna até a FOLGA do plano das folhas; a lanterna no plano delas, ao lado (a ponta de trás continua a das folhas, L1)
        tr.cubo(m, f"quina_{lado}", (xa, 8, z1), (xb, 44, z1 + 1 - tr.FOLGA), "pintura", {"n": "interior"}, zona="traseira", uv="caixa/quina")
        tr.cubo(m, f"lanterna_{lado}", (xa, 9, z1 + 1), (xb, 14, z1 + 1), "lanterna", None, uv="caixa/lanterna")
    # por dentro: o banco do lado esquerdo (em cima da caixa da roda de trás, que entra no módulo até 2 * RAIO), os armários de porta
    # transparente do direito, o cilindro verde (atrás da caixa da roda) e o trilho do soro
    tr.cubo(m, "banco_lado", (-WM + 1, y0 + 1, 0), (-11, 2 * RAIO + 1, 40), "interior", None)
    tr.cubo(m, "armarios_dentro", (11, 22, -2), (WM - 1, 40, 30), "cor:B8B8B0", {"o": "vidro"})
    tr.cubo(m, "cilindro", (13, y0 + 1, 41), (16, y0 + 18, 44), "cor:3C6E48", None)
    tr.cubo(m, "trilho_soro", (-1, y1 - 2, 6), (1, y1 - 1, 40), "aco", None)
    tr.cubo(m, "poltrona", (-6, y0 + 1, -18), (6, y0 + 8, -12), "banco", None)


def acessorios(m):
    z1 = ZM[1]
    y0, y1 = YM
    # as folhas de trás fechadas (os dois planos, com a janela pequena no alto de cada uma) ou abertas (giradas 100 graus para os lados)
    g = "extra_folhas_fechadas"
    m.grupo(g, (0, 0, 0))
    for lado, s, _ in tr.lados():
        xa, xb = sorted((0, s * X_FOLHA))
        tr.cubo(m, f"folha_{lado}", (xa, 8, z1 + 1), (xb, 44, z1 + 1), "pintura", None, g, uv="caixa/folha")
        tr.cubo(m, f"janela_folha_{lado}", (xa + 3, 32, z1 + 1 + tr.FOLGA), (xb - 3, 40, z1 + 1 + tr.FOLGA), "vidro", None, g,
                uv="caixa/janela_folha")
        tr.cubo(m, f"faixa_folha_{lado}", (xa, 13, z1 + 1 + tr.FOLGA), (xb, 16, z1 + 1 + tr.FOLGA), "pintura2", None, g, uv="caixa/faixa_folha")
    g = "extra_folhas_abertas"
    m.grupo(g, (0, 0, 0))
    for lado, s, _ in tr.lados():
        gf = f"folha_aberta_{lado}"
        m.grupo(gf, (s * X_FOLHA, 0, z1 + 1), pai=g, rotacao=(0, -s * 100, 0))
        xa, xb = sorted((0, s * X_FOLHA))
        tr.cubo(m, f"folha_ab_{lado}", (xa, 8, z1 + 1), (xb, 44, z1 + 1), "pintura", None, gf, uv="caixa/folha")
        tr.cubo(m, f"janela_ab_{lado}", (xa + 3, 32, z1 + 1 + tr.FOLGA), (xb - 3, 40, z1 + 1 + tr.FOLGA), "vidro", None, gf,
                uv="caixa/janela_folha")
    # a porta de correr do lado direito: fechada no vão, ou corrida para trás por fora do lado
    za, zb = PORTA_LATERAL
    g = "extra_porta_lateral_fechada"
    m.grupo(g, (0, 0, 0))
    tr.cubo(m, "porta_lateral", (WM, 8, za), (WM, 42, zb), "pintura", None, g, uv="caixa/porta_lateral")
    tr.cubo(m, "janela_lateral", (WM + tr.FOLGA, 30, za + 3), (WM + tr.FOLGA, 38, zb - 3), "vidro", None, g, uv="caixa/janela_lateral")
    g = "extra_porta_lateral_aberta"
    m.grupo(g, (0, 0, 0))
    d = zb - za - 1
    tr.cubo(m, "porta_corrida", (WM + 3 * tr.FOLGA, 8, za + d), (WM + 3 * tr.FOLGA, 42, zb + d), "pintura", None, g, uv="caixa/porta_lateral")
    tr.cubo(m, "janela_corrida", (WM + 4 * tr.FOLGA, 30, za + d + 3), (WM + 4 * tr.FOLGA, 38, zb + d - 3), "vidro", None, g,
            uv="caixa/janela_lateral")
    # o degrau por fora, embaixo do piso (no plano do piso, as faces de cima e de baixo dos dois pontilhavam)
    tr.cubo(m, "degrau_lateral", (WM, 5, za), (WM + 1.5, 6, zb), "aco", None, g)
    # os armários de fora abertos: o vão escuro por cima da portinha e a portinha girada 100 graus para a frente
    for nome, (s, za2, zb2) in ARMARIOS.items():
        g = f"extra_{nome}"
        m.grupo(g, (0, 0, 0))
        x = s * WM
        ya, yb = Y_ARMARIO
        tr.cubo(m, f"{nome}_vao", (x + s * 2 * tr.FOLGA, ya + 0.5, za2 + 0.5), (x + s * 2 * tr.FOLGA, yb - 0.5, zb2 - 0.5), "interior", None,
                g, uv="caixa/vao")
        gp = f"{nome}_portinha"
        m.grupo(gp, (x, 0, za2), pai=g, rotacao=(0, s * 100, 0))
        tr.cubo(m, f"{nome}_folha", (x + s * 3 * tr.FOLGA, ya, za2), (x + s * 3 * tr.FOLGA, yb, zb2), "grade_aco", None, gp,
                uv="caixa/portinha")
    # o giroflex: a barra no alto da frente do módulo (as lentes vermelhas apagadas e o meio branco)
    g = "extra_giroflex"
    m.grupo(g, (0, y1, 0))
    tr.cubo(m, "giroflex_base", (-14, y1, ZM[0]), (14, y1 + 1, ZM[0] + 4), "aco_escuro", {"b": "nada"}, g)
    tr.cubo(m, "giroflex_e", (-14, y1 + 1, ZM[0]), (-3, y1 + 3, ZM[0] + 4), "luz:B02A22", {"b": "nada"}, g, uv="caixa/giroflex")
    tr.cubo(m, "giroflex_meio", (-3, y1 + 1, ZM[0]), (3, y1 + 3, ZM[0] + 4), "cor:D8D6CE", {"b": "nada"}, g)
    tr.cubo(m, "giroflex_d", (3, y1 + 1, ZM[0]), (14, y1 + 3, ZM[0] + 4), "luz:B02A22", {"b": "nada"}, g, uv="caixa/giroflex")
    # a maca no meio (o colchão claro em cima do pé de aço)
    g = "extra_maca"
    m.grupo(g, (0, 0, 0))
    tr.cubo(m, "maca_pe", (-3, y0 + 1, 8), (6, y0 + 5, 40), "aco", {"b": "nada"}, g)
    tr.cubo(m, "maca_colchao", (-3, y0 + 5, 8), (6, y0 + 7, 40), "cor:9C988E", {"b": "nada"}, g)


def modelo():
    m = tr.gc.Modelo("ambulancia_de_caixa", lado=256)
    tr.preparar(m, LADOS_DOS_AMASSADOS, vidro=True)
    cabine(m)
    modulo(m)
    acessorios(m)
    sv.rodas(m, X_RODA, EIXOS, RAIO, 5, "caixa")
    tr.gc.grupos_vazios(m, "porta_malas")
    return m


if __name__ == "__main__":
    print(sv.medir(modelo()))
