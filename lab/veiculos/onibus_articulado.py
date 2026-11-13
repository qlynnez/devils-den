# -*- coding: utf-8 -*-
"""A CAIXA DA FRENTE do ÔNIBUS ARTICULADO (a 2ª parte da frente 4C, 12/11/2026; RU 19): 150 x 40 x 46 px (9,4 x 2,5 x 2,9 m; 50 com o
ar-condicionado). As medidas, a junta e a sanfona estão no lab/veiculos/_articulado.py; a caixa de trás é o onibus_articulado_tras.py.

A frente é a do ônibus de hoje (lab/veiculos/onibus.py: o para-choque, o painel com a grade e os faróis, o para-brisa de duas folhas, o
letreiro apagado, as colunas da frente), com as DUAS CORES DA CIDADE do mesmo jeito (a saia, a frente e o teto na cor 1; o friso, as colunas
e a testeira na cor 2). As DUAS PORTAS do lado direito (+X, a calçada), de duas folhas que dobram para dentro: a da frente (porta_direita, à
frente do eixo da frente) e a do meio (porta_esquerda, entre os eixos); o letreiro do lado depois da porta da frente. Os EIXOS: o da frente
em z -37 e o do meio em +55, de rodas duplas (o do meio carrega a junta). Atrás, o ANEL da junta (aberto no meio: a passagem), sem tampa do
motor (o motor é da caixa de trás: o porta_malas fica vazio). Por dentro, o do ônibus de hoje (o posto do motorista, a roleta, os bancos).
Os acessórios: o ar-condicionado, os espelhos "orelha de coelho" (os do ônibus de hoje). Não amassa (o articulado entra no lugar do ônibus
parado e inteiro da rua: Articulados.java).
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
Z0 = ar.FRENTE_Z0               # o para-choque da frente
Z1 = ar.FRENTE_Z1               # a ponta de trás (o anel de Z1 - 2 a Z1)
EIXOS = [-37, 55]
PORTA_FRENTE = (Z0 + 6, Z0 + 22)    # (-69, -53): à frente do eixo da frente
PORTA_MEIO = (6, 22)                # entre os eixos
FIM = Z1 - ar.ANEL                  # onde os lados acabam e começa o anel (73)
COLUNAS_E = [Z0 + 3, -50, -28, -6, 16, 38, 60, FIM - 1]
COLUNAS_D = ([-53, -31, -9, 5], [22, 41, 60, FIM - 1])
JUNTAS_E = [Z0 + 3, -50, -28, -6, 16, 38, 60, FIM]
JUNTAS_D = ([Z0 + 3, Z0 + 6], [-53, -31, -9, 6], [22, 41, 60, FIM])


def frente(m):
    """A frente do ônibus de hoje (lab/veiculos/onibus.py, frente), em z Z0."""
    z = Z0
    m.cubo("para_choque_f", (-MEIO, 3, z), (MEIO, 6, z + 1), "plastico", zona="frente")
    m.cubo("frente", (-MEIO, 3, z + 1), (MEIO, 14, z + 2), faces={"n": "frente", "s": "interior"}, zona="frente")
    m.cubo("para_brisa", (-MEIO + 1, 14, z + 1.5), (MEIO - 1, 38, z + 1.5), "vidro", zona="frente")
    m.cubo("estrutura_frente", (-MEIO + 1, 6, z + 2), (MEIO - 1, 11, z + 3), "chassi", faces={"n": "estrutura"})
    m.cubo("para_brisa_meio", (-0.5, 14, z + 1), (0.5, 38, z + 2), "plastico")
    m.cubo("letreiro", (-MEIO + 1, 38, z + 1), (MEIO - 1, 44, z + 2), "letreiro", faces={"s": "interior"})
    m.cubo("tampa_frente", (-MEIO + 1, 44, z + 1), (MEIO - 1, 46, z + 2), "pintura2", faces={"s": "interior"}, zona="teto")
    for lado, x, s in (("e", -MEIO, -1), ("d", MEIO - 1, 1)):
        m.cubo(f"coluna_a_{lado}", (x, 14, z + 1), (x + 1, 46, z + 3), "pintura2", zona="frente")
        m.cubo(f"canto_frente_{lado}", (x, 3, z + 2), (x + 1, 14, z + 3), faces={"l" if lado == "e" else "o": "interior"}, zona="frente")
        xa, xb = sorted((s * 12, s * 17))
        m.cubo(f"farol_{lado}", (xa, 7, z), (xb, 10, z + 1), "farol")
        xa, xb = sorted((s * 17, s * 19))
        m.cubo(f"seta_frente_{lado}", (xa, 7, z), (xb, 10, z + 1), "luz:C07A26")


def lados(m):
    # à esquerda (o lado do motorista), de ponta a ponta
    ar.painel(m, "saia", "e", JUNTAS_E, 3, 18)
    ar.painel(m, "friso", "e", JUNTAS_E, 18, 20, "pintura2")
    ar.painel(m, "testeira", "e", JUNTAS_E, 40, 46, "pintura2", zona="teto")
    ar.janelas(m, "e", COLUNAS_E)
    # à direita (a calçada): a saia e o friso cortados pelas portas, a testeira inteira por cima delas, o letreiro depois da porta da frente
    for trecho in JUNTAS_D:
        ar.painel(m, f"saia{trecho[0]}", "d", trecho, 3, 18)
        ar.painel(m, f"friso{trecho[0]}", "d", trecho, 18, 20, "pintura2")
    ar.painel(m, "testeira", "d", [Z0 + 3, -53], 40, 46, "pintura2", zona="teto")
    ar.painel(m, "testeira_tras", "d", [-31, -9, 6, 22, 41, 60, FIM], 40, 46, "pintura2", zona="teto")
    x = MEIO - 1
    for nome, de, ate in (("a", (x, 40, -53), (MEIO, 46, -50)), ("b", (x, 40, -34), (MEIO, 46, -31)),
                          ("baixo", (x, 40, -50), (MEIO, 41, -34)), ("alto", (x, 45, -50), (MEIO, 46, -34))):
        m.cubo(f"testeira_letreiro_{nome}", de, ate, "pintura2", {"o": "interior"}, zona="teto")
    m.cubo("letreiro_lado", (x, 41, -50), (MEIO, 45, -34), "letreiro", {"o": "interior"})
    m.cubo("coluna_d_frente", (MEIO - 1, 20, Z0 + 3), (MEIO, 40, Z0 + 6), "pintura2", {"o": "interior"}, zona="lado_d")
    for colunas in COLUNAS_D:
        ar.janelas(m, "d", colunas)


def dentro(m):
    """O piso, o posto do motorista, a roleta, as caixas das rodas e os bancos (os do ônibus de hoje)."""
    # os cortes do piso longe das pontas das caixas de roda (-46, -28, 46, 64: o TrensTest acusava o -28 no plano da caixa de roda)
    ar.piso(m, [Z0 + 2, -50, -30, -6, 16, 38, 60, FIM])
    m.cubo("painel", (-MEIO + 1, 11, Z0 + 2), (MEIO - 1, 15, Z0 + 6), "interior")
    m.cubo("volante", (-15, 15, Z0 + 7), (-10, 19, Z0 + 8), "plastico")
    m.cubo("banco_motorista", (-17, 6, Z0 + 11), (-9, 12, Z0 + 17), "banco")
    m.cubo("encosto_motorista", (-17, 12, Z0 + 17), (-9, 22, Z0 + 19), "banco")
    m.cubo("roleta", (3, 6, Z0 + 27), (9, 14, Z0 + 29), "aco")
    ar.caixas_internas(m, EIXOS)
    fileiras = [(-44, 17), (-32, 17), (-20, 11), (-8, 11), (4, 11), (16, 11), (28, 11), (40, 11), (52, 17), (64, 11)]
    ar.bancos(m, fileiras, vaos=(PORTA_MEIO,))


def extras(m):
    ar.ar(m, -30, 14)
    # os ESPELHOS "orelha de coelho" do ônibus de hoje: o braço sai do alto da coluna da frente e desce na frente do para-brisa
    for lado, s in (("e", -1), ("d", 1)):
        g = f"extra_espelho_{lado}"
        m.grupo(g, (s * MEIO, 44, Z0 + 1))

        def caixa(nome, x0, x1, de_y, ate_y, de_z, ate_z, material="plastico", faces=None):
            xa, xb = sorted((s * x0, s * x1))
            m.cubo(f"espelho_{lado}_{nome}", (xa, de_y, de_z), (xb, ate_y, ate_z), material, faces, grupo=g)

        caixa("braco", 20, 21, 43, 44, Z0 - 5, Z0 + 2)
        caixa("descida", 20, 21, 37, 43, Z0 - 5, Z0 - 4)
        caixa("cabeca", 19, 22, 30, 37, Z0 - 5.5, Z0 - 4.5, faces={"s": "vidro"})


def modelo():
    m = gc.Modelo("onibus_articulado", lado=512)
    m.abertura = META["abertura"]
    frente(m)
    lados(m)
    ar.porta(m, "porta_frente", "porta_direita", *PORTA_FRENTE)
    ar.porta(m, "porta_meio", "porta_esquerda", *PORTA_MEIO)
    ar.anel(m, "anel", FIM, Z1, "n")
    ar.teto(m, [Z0 + 2, -50, -44, -34, -28, -6, 16, 38, 60, FIM], ((-44, -34),))
    dentro(m)
    gc.rodas_eixos(m, MEIO - 3, EIXOS, raio=ar.RAIO, largura=5, duplas={1})
    gc.grupos_vazios(m, "porta_malas")
    extras(m)
    return m


META = {
    "tipo": "ONIBUS_ARTICULADO",
    "categoria": "MAQUINA",
    "comprimento": 150,
    "largura": 40,
    "alturaMaxima": 46,
    "eixoFrente": EIXOS[0],
    "eixoTras": EIXOS[1],
    "raio": 8,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 3,
    "massa": 9.0,
    "portasDobraveis": True,
    "amassa": False,
    "fundoSemRodas": 3,
    "extras": {"ar": 0, "espelho_e": 0, "espelho_d": 0},
    "notas": (
        "A CAIXA DA FRENTE do articulado (Articulados.java põe a de trás com o pivô no pivô dela: z +79 aqui, z -69 na de trás). PORTAS: as "
        "duas à direita (o TipoDeCarro.portasADireita, como o ônibus): porta_direita = a da frente, porta_esquerda = a do MEIO, cada uma de "
        "duas folhas que dobram para dentro (o TipoDeCarro.portasDobraveis: as folhas _f0 e _f1). portaAberta 1 = a da frente, 0 = a do meio; "
        "sem tampa (o porta_malas vazio: o motor é da de trás). Os acessórios em ordem alfabética: ar=0, espelho_d=1, espelho_e=2 (a chance 0: "
        "quem liga é o Articulados, pelos do ônibus que ele troca). Não amassa (a ficha só tem a forma normal)."
    ),
}
