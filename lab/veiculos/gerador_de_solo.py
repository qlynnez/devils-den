# -*- coding: utf-8 -*-
"""O GERADOR DE SOLO (a GPU do pátio; a decoração parte 3, a onda 2, a frente 2C, 30/10/2026; a lista §3.5, `gerador_de_solo`, AE 31, com o
`carrinho_de_partida` fundido, MI 25): o carro de reboque que dava a força ao avião parado. 40 x 24 px (2,5 x 1,5 m) e 22 de alto (1,4 m):
a caixa de chapa com as venezianas do radiador na frente e atrás, o painel dos mostradores (sem número) do lado direito, as duas portas de
inspeção do lado esquerdo, o carretel do cabo grosso no canto da frente esquerda, a barra de reboque dobrada em pé na frente e as 4 rodas
pequenas. Apagado. A cor 1: o amarelo, o branco e o laranja do pátio civil ou o verde-oliva da base aérea (Pinturas.deSolo).

Os acessórios (quem sorteia é o lugar, mods/carros AtendimentoDeSolo; a chance da ficha é 0):
- o CABO: `cabo_esticado` (do carretel ao chão e pelo chão para a frente, 2,5 m, e a ponta subindo para a tomada do nariz do avião),
  `cabo_enrolado` (as voltas no carretel) ou `cabo_cortado` (o toco pendurado: o cobre levado);
- as PORTAS de inspeção: `portas_fechadas` ou `portas_abertas` (as duas folhas giradas para fora e o MIOLO VAZIO escuro: num mundo em que a
  energia é a moeda, a máquina que gerava energia ficou aberta e vazia; a leitura é proposta do agente, a lore não muda).
O pneu no aro (as rodas 1), tombado (a rolagem 90) e o vidro (não tem) são do sorteio de sempre. Amassa nos lados. Sem palavra.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _trem as tr  # noqa: E402
import _servico as sv  # noqa: E402

W = 12                      # a meia largura (24 px)
Z0, Z1 = -20, 20            # de para-choque a para-choque (sem a barra dobrada)
EIXOS = (-12, 12)
RAIO = 3.5                  # a roda pequena (0,44 m)
X_RODA = 9.5
Y_CHASSI = 4                # o quadro do chassi, de 4 a 7
Y_CAIXA = 8                 # o fundo da caixa (por cima das rodas)
Y_TOPO = 22                 # o teto da caixa (1,4 m)
ZC0, ZC1 = -17, 17          # a caixa
PORTAS = ((-13, -2), (2, 13))   # as duas portas de inspeção do lado esquerdo (z)

META = {
    "tipo": "GERADOR_DE_SOLO",
    "categoria": "MAQUINA",
    "comprimento": 40,
    "largura": 24,
    "portas": 0,
    "abertura": 0.0,
    "massa": 1.6,
    "eixoFrente": EIXOS[0],
    "eixoTras": EIXOS[1],
    "fundoSemRodas": 2,
    "extras": {"cabo_cortado": 0, "cabo_enrolado": 0, "cabo_esticado": 0, "portas_abertas": 0, "portas_fechadas": 0},
    "amassa": True,
    "perfil": [[-20, 20, 22]],
}


def corpo(m):
    preto = tr.PRETO
    # o chassi (o quadro baixo entre as rodas) e os para-choques de borracha
    tr.cubo(m, "chassi", (-6, Y_CHASSI, Z0 + 1), (6, Y_CAIXA - tr.FOLGA, Z1 - 1), preto)
    tr.cubo(m, "para_choque_f", (-W + 1, 3, Z0), (W - 1, 6, Z0 + 1), "borracha", {"s": "nada"}, uv="gpu/para_choque")
    tr.cubo(m, "para_choque_t", (-W + 1, 3, Z1 - 1), (W - 1, 6, Z1), "borracha", {"n": "nada"}, uv="gpu/para_choque")
    # a caixa: o teto, a frente e a traseira (as venezianas do radiador), o lado direito (o painel) e o lado esquerdo em três pedaços (as
    # pontas e o meio entre as portas); o vão das portas fica aberto (as portas e o miolo são dos acessórios)
    tr.chapa(m, "teto", -W, W, Y_TOPO, ZC0, ZC1, "pintura", zona="teto")
    tr.cubo(m, "frente", (-W, Y_CAIXA, ZC0), (W, Y_TOPO - tr.FOLGA, ZC0 + 1), "pintura", {"s": "interior", "c": "nada"},
            zona="frente", uv="gpu/frente")
    tr.cubo(m, "traseira", (-W, Y_CAIXA, ZC1 - 1), (W, Y_TOPO - tr.FOLGA, ZC1), "pintura", {"n": "interior", "c": "nada"},
            zona="traseira", uv="gpu/frente")
    # as venezianas do radiador (a grade escura, um plano a FOLGA da chapa da frente e da de trás)
    tr.cubo(m, "veneziana_f", (-W + 3, Y_CAIXA + 4, ZC0 - tr.FOLGA), (W - 3, Y_TOPO - 3, ZC0 - tr.FOLGA), "grade_aco", None, uv="gpu/veneziana")
    tr.cubo(m, "veneziana_t", (-W + 3, Y_CAIXA + 4, ZC1 + tr.FOLGA), (W - 3, Y_TOPO - 3, ZC1 + tr.FOLGA), "grade_aco", None, uv="gpu/veneziana")
    tr.cubo(m, "fundo", (-W + 1, Y_CAIXA, ZC0 + 1), (W - 1, Y_CAIXA + 1, ZC1 - 1), "chassi", {"c": "interior"})
    tr.painel(m, "lado", W, Y_CAIXA, Y_TOPO - tr.FOLGA, ZC0 + 1, ZC1 - 1, "pintura", "d", zona=True, uv="gpu/lado_d")
    # o lado esquerdo: a frente da primeira porta, o meio entre elas (só entre as faixas da moldura, que passam por cima dele) e o fim
    for k, (za, zb) in enumerate(((ZC0 + 1, PORTAS[0][0]), (PORTAS[0][1], PORTAS[1][0]), (PORTAS[1][1], ZC1 - 1))):
        ya, yb = (Y_CAIXA + 2, Y_TOPO - 3) if k == 1 else (Y_CAIXA, Y_TOPO - tr.FOLGA)
        tr.painel(m, f"lado_pedaco{k}", -W, ya, yb, za, zb, "pintura", "e", zona=True, uv=f"gpu/lado_e{k}")
    # a faixa de cima e a de baixo das portas (a moldura do vão)
    tr.painel(m, "moldura_alto", -W, Y_TOPO - 3, Y_TOPO - tr.FOLGA, PORTAS[0][0], PORTAS[1][1], "pintura", "e", zona=True, uv="gpu/moldura_alto")
    tr.painel(m, "moldura_baixo", -W, Y_CAIXA, Y_CAIXA + 2, PORTAS[0][0], PORTAS[1][1], "pintura", "e", zona=True, uv="gpu/moldura_baixo")
    # o painel dos mostradores no lado direito (sem número: os círculos claros num quadro escuro) e a tomada
    tr.cubo(m, "painel", (W + tr.FOLGA, 12, -6), (W + 0.6, 19, 6), "cor:2E2C2A", {"l": "nada"}, uv="gpu/painel")
    for k, z in enumerate((-4, -1, 2)):
        tr.cubo(m, f"mostrador{k}", (W + 0.6, 15, z), (W + 1, 17, z + 2), "cor:C8C4B8", {"l": "nada"}, uv="gpu/mostrador")
    # o carretel do cabo no canto da frente esquerda (o tambor e as duas abas), por fora da caixa
    tr.cubo(m, "carretel", (-W - 3, 12, ZC0 + 2), (-W - tr.FOLGA, 17, ZC0 + 7), "aco_escuro", {"o": "nada"})
    tr.cubo(m, "carretel_aba_f", (-W - 4, 11, ZC0 + 1.5), (-W - tr.FOLGA, 18, ZC0 + 2), "aco", {"o": "nada"}, uv="gpu/aba")
    tr.cubo(m, "carretel_aba_t", (-W - 4, 11, ZC0 + 7), (-W - tr.FOLGA, 18, ZC0 + 7.5), "aco", {"o": "nada"}, uv="gpu/aba")
    # a barra de reboque dobrada para cima, em pé na frente (o olhal em cima)
    tr.cubo(m, "barra", (-1, 4, Z0 - 2), (1, 17, Z0 - 1), preto, {"s": "nada"})
    tr.cubo(m, "olhal", (-2, 17, Z0 - 2), (2, 19, Z0 - 1), "aco", {"s": "nada"})
    # os para-lamas sobre as rodas
    for i, z in enumerate(EIXOS):
        for lado, s, _ in tr.lados():
            xa, xb = sorted((s * 7.5, s * W))
            tr.cubo(m, f"para_lama_{lado}{i}", (xa, 2 * RAIO + 0.3, z - RAIO - 1), (xb, 2 * RAIO + 0.8, z + RAIO + 1), preto,
                    uv="gpu/para_lama")


def portas(m):
    """As portas de inspeção do lado esquerdo: fechadas (as folhas no vão) ou abertas (giradas 100 graus na dobradiça da frente, para
    fora) com o MIOLO VAZIO à mostra (a parede do fundo escura, os suportes sem nada)."""
    g = "extra_portas_fechadas"
    m.grupo(g, (0, 0, 0))
    for k, (za, zb) in enumerate(PORTAS):
        tr.painel(m, f"porta{k}", -W, Y_CAIXA + 2, Y_TOPO - 3, za, zb, "pintura", "e", grupo=g, zona=None, uv="gpu/porta")
        tr.cubo(m, f"trinco{k}", (-W - 0.8, 14, zb - 2), (-W - tr.FOLGA, 16, zb - 1), "aco", {"o": "nada"}, g, uv="gpu/trinco")
    g = "extra_portas_abertas"
    m.grupo(g, (0, 0, 0))
    # o miolo vazio: a parede do fundo (o interior escuro), os dois suportes e os cabos cortados
    tr.cubo(m, "miolo", (-W + 3, Y_CAIXA + 1, PORTAS[0][0]), (-W + 4, Y_TOPO - 1, PORTAS[1][1]), "interior", None, g)
    for k, z in enumerate((-8, 7)):
        tr.cubo(m, f"suporte{k}", (-W + 4, Y_CAIXA + 1, z), (W - 2, Y_CAIXA + 2, z + 1), "aco_escuro", {"b": "nada"}, g, uv="gpu/suporte")
    tr.cubo(m, "cabos_cortados", (-W + 4, 16, -1), (-W + 6, 17, 1), "cor:8A4A2A", {"l": "nada"}, g)
    for k, (za, zb) in enumerate(PORTAS):
        gp = f"porta_aberta{k}"
        m.grupo(gp, (-W, 0, za), pai=g, rotacao=(0, -100, 0))
        tr.painel(m, f"folha{k}", -W, Y_CAIXA + 2, Y_TOPO - 3, za, zb, "pintura", "e", grupo=gp, zona=None, uv="gpu/porta")


def cabo(m):
    """O cabo grosso preto (2 px): esticado, enrolado ou cortado (um de cada vez: o lugar escolhe)."""
    borracha = "cor:262422"
    x = -W - 2.0
    g = "extra_cabo_enrolado"
    m.grupo(g, (0, 0, 0))
    tr.cubo(m, "voltas", (x - 1.6, 11.5, ZC0 + 2.3), (-W - tr.FOLGA - 0.2, 17.5, ZC0 + 6.7), borracha, {"o": "nada"}, g)
    g = "extra_cabo_cortado"
    m.grupo(g, (0, 0, 0))
    tr.cubo(m, "toco", (x - 0.5, 6, ZC0 + 4), (x + 0.5, 12, ZC0 + 5), borracha, {"c": "nada"}, g)
    tr.cubo(m, "toco_cobre", (x - 0.5, 5, ZC0 + 4), (x + 0.5, 6, ZC0 + 5), "cor:B87333", {"c": "nada"}, g)
    g = "extra_cabo_esticado"
    m.grupo(g, (0, 0, 0))
    # do carretel desce até o chão na frente da caixa, corre pelo chão 2,5 m para a frente e sobe na ponta (o plugue no nariz do avião)
    tr.cubo(m, "desce", (x - 0.5, 1, ZC0 + 4), (x + 0.5, 12, ZC0 + 5), borracha, {"c": "nada"}, g)
    tr.cubo(m, "no_chao", (x - 0.5, tr.FOLGA, Z0 - 40), (x + 0.5, 1, ZC0 + 5), borracha, None, g)
    gs = "cabo_sobe"
    m.grupo(gs, (x, 1, Z0 - 40), pai=g, rotacao=(40, 0, 0))
    tr.cubo(m, "sobe", (x - 0.5, 0.5, Z0 - 56), (x + 0.5, 1.5, Z0 - 40.5), borracha, None, gs)
    tr.cubo(m, "plugue", (x - 1, 0, Z0 - 58), (x + 1, 2, Z0 - 56), "aco_escuro", None, gs)


def modelo():
    m = tr.gc.Modelo("gerador_de_solo", lado=128)
    tr.preparar(m, tr.SO_LADOS, vidro=False)
    corpo(m)
    portas(m)
    cabo(m)
    sv.rodas(m, X_RODA, EIXOS, RAIO, 3, "gpu")
    tr.gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas")
    return m


if __name__ == "__main__":
    print(sv.medir(modelo()))
