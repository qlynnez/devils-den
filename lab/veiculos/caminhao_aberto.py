# -*- coding: utf-8 -*-
"""O CAMINHÃO ABERTO (toco 4x2, carroceria de madeira, M4a): 128 x 40 x 46 px (8,0 x 2,5 x 2,9 m; o
comprimento x 0,9, como a frota).

A cabine avançada (lab/veiculos/_caminhao.py) na cor 1; a CARROCERIA DE MADEIRA na cor 2 (madeira natural ou
pintada: o material "madeira" desenha as tábuas no cinza da pintura 2, que tinge): o assoalho de tábuas
compridas, as guardas dos lados em três folhas (um pixel para dentro) entre os fueiros de aço, a cabeceira
mais alta e, em cima dela, a grade de proteção da cabine. Abre: as duas portas da cabine e a GUARDA DE TRÁS
(porta_malas), presa embaixo: cai para trás, como a tampa da caçamba da picape.

Dois eixos: o da frente simples, o de trás com roda dupla (o de tração). Por baixo: as longarinas, as
travessas da carroceria, o tanque de diesel, as baterias, os para-barros e o para-choque de trás.

Os acessórios (extra_*): os espelhos, o quebra-sol e a CARGA, no máximo uma (o sorteio é um só: vazio 40%,
caixotes 25%, tambores 20%, lona 15%): os caixotes de madeira (alguns empilhados), os tambores (de pé, dois
deitados, de cores diferentes) ou a lona cobrindo a carga.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402
import _caminhao as cam  # noqa: E402

L = 64              # meio comprimento
Z_CABINE = -36      # a parede de trás da cabine
EIXOS = [-50, 34]
ZC0, ZC1 = -34, 63  # a carroceria: da cabeceira à face de trás da guarda de trás
Y_ASSOALHO = 18     # o assoalho: y 18..20
Y_GUARDA = 32       # o alto das guardas
FUEIROS = ((-33, -31), (-1, 1), (30, 32), (61, 63))     # os fueiros de cada lado (z): os cantos e dois no meio

META = {
    "tipo": "CAMINHAO_ABERTO",
    "comprimento": 128,
    "largura": 40,
    "perfil": [[-64, -36, 46], [-36, -33, 46], [-33, 64, 32]],
    "alturaMaxima": 46,
    "eixoFrente": -50,
    "eixoTras": 34,
    "raio": 8,
    "abertura": -1.5,
    "tampaDeLado": False,
    "portas": 7,
    "massa": 8.0,
    "amassa": True,
    "fundoSemRodas": 5,
    # caixotes, tambores e lona: NO MÁXIMO UM (um sorteio só: vazio 40, caixotes 25, tambores 20, lona 15)
    "extras": {"espelhos": 0.8, "quebra_sol": 0.45, "caixotes": 0.25, "tambores": 0.2, "lona": 0.15},
    # a cabine (cor 1): os pesos da "cabine de caminhão" (desenho_veiculos.md, seção 6)
    "cores": [["D8D6CE", 300], ["E2DFD6", 120], ["CEC6B0", 80], ["8E3328", 70], ["A65038", 50], ["3F5C80", 60],
              ["2E4262", 50], ["A9ABAD", 90], ["C8A640", 50], ["556B4A", 40], ["B0652F", 40], ["2E2F31", 30], ["6B6E72", 20]],
    # a madeira (cor 2): natural 380, azul 150, vermelho 130, verde 130, amarelo 110, laranja 50, branco 50
    "cores2": [["8A6A44", 200], ["75583A", 180], ["4E6E96", 150], ["A0443A", 130], ["56784A", 130], ["C2A048", 110],
               ["B0652F", 50], ["D8D6CE", 50]],
    "perfilExtras": {"caixotes": [-32, 49, 37], "tambores": [-32, 26, 34], "lona": [-32, 59, 40]},
    "notas": "",
}


def carga_caixotes(m):
    """Os caixotes de madeira: a maioria encostada na cabeceira, dois empilhados, uns soltos pelo meio."""
    m.grupo("extra_caixotes", (0, 0, 0))
    y = Y_ASSOALHO + 2
    caixas = (
        (-18, -32, 12, 10, 12), (-5, -32, 11, 8, 11), (7, -31, 11, 10, 12),     # contra a cabeceira
        (-17, -31, 10, 7, 9, 10), (8, -30, 9, 6, 10, 10),                         # empilhados (o último número: o y de baixo)
        (-16, -14, 11, 9, 12), (-3, -17, 10, 7, 10),                              # a segunda fileira
        (5, 6, 10, 7, 10), (-12, 40, 10, 6, 9),                                   # soltos (escorregaram)
    )
    for k, c in enumerate(caixas):
        x0, z0, w, h, d = c[:5]
        y0 = y + (c[5] if len(c) > 5 else 0)
        m.cubo(f"caixote_{k}", (x0, y0, z0), (x0 + w, y0 + h, z0 + d), "caixote", grupo="extra_caixotes")


def carga_tambores(m):
    """Os tambores de 200 litros: de pé contra a cabeceira e dois deitados (um atravessado, um ao comprido); de
    cores diferentes (azul, preto, vermelho, verde, amarelo): a carga de quem pegou o que achou."""
    m.grupo("extra_tambores", (0, 0, 0))
    y = Y_ASSOALHO + 2
    de_pe = ((-18, -32, "tambor"), (-8, -32, "cor:2E2F31"), (2, -31, "cor:8C3428"), (-18, -22, "tambor"), (-7, -21, "cor:3E5A3A"),
             (9, -20, "cor:2E2F31"))
    for k, (x0, z0, mat) in enumerate(de_pe):
        m.cubo(f"tambor_{k}", (x0, y, z0), (x0 + 9, y + 14, z0 + 9), mat, grupo="extra_tambores")
    m.cubo("tambor_deitado_0", (3, y, -8), (17, y + 9, 1), "tambor", grupo="extra_tambores")
    m.cubo("tambor_deitado_1", (-17, y, 12), (-8, y + 9, 26), "cor:B89A3A", grupo="extra_tambores")


def carga_lona(m):
    """A lona cobrindo a carga: o volume até um pouco acima das guardas e a corcova do meio, com as cordas."""
    m.grupo("extra_lona", (0, 0, 0))
    y = Y_ASSOALHO + 2
    gc.seg(m, "lona", (-18, y, ZC0 + 2), (18, 37, ZC1 - 4), "lona", grupo="extra_lona", passo=24)
    gc.seg(m, "lona_alto", (-14, 37, ZC0 + 4), (14, 40, ZC1 - 8), "lona", grupo="extra_lona", passo=24)
    for k, z in enumerate((-20, 6, 32)):
        m.cubo(f"corda_{k}", (-18, 37, z), (-14, 38, z + 1), "plastico", grupo="extra_lona")
        m.cubo(f"corda_{k}d", (14, 37, z), (18, 38, z + 1), "plastico", grupo="extra_lona")


def modelo():
    m = gc.Modelo("caminhao_aberto", lado=512)
    m.abertura = META["abertura"]
    cam.cabine(m, L, Z_CABINE, EIXOS[0])
    cam.chassi(m, -L + 3, Z_CABINE, 10, 16)
    cam.chassi(m, Z_CABINE, L - 3, 10, 16, nome="longarina_tras")
    # --- a carroceria: as travessas embaixo, o assoalho de tábuas, a cabeceira e a grade de proteção
    for k, z in enumerate(range(ZC0 + 2, ZC1 - 2, 12)):
        m.cubo(f"travessa_{k}", (-cam.MEIO + 1, 16, z), (cam.MEIO - 1, Y_ASSOALHO, z + 2), "chassi")
    gc.seg(m, "assoalho", (-cam.MEIO, Y_ASSOALHO, ZC0), (cam.MEIO, Y_ASSOALHO + 2, ZC1), "madeira", passo=12)
    m.cubo("cabeceira", (-cam.MEIO, Y_ASSOALHO + 2, ZC0), (cam.MEIO, 34, ZC0 + 1), "madeira")
    m.cubo("grade_protecao", (-cam.MEIO, 34, ZC0), (cam.MEIO, cam.ALTO, ZC0 + 1), "grade_aco")
    # --- os lados: os fueiros (aço, por fora) e as três guardas (1 px para dentro)
    for lado, sx, x, interno, zona in cam.lados():
        xi = x - sx
        for k, (z0, z1) in enumerate(FUEIROS):
            m.cubo(f"fueiro_{k}{lado}", (x, Y_ASSOALHO, z0), (x + 1, Y_GUARDA, z1), "aco_escuro", zona=zona if k < 3 else "traseira")
        for k in range(3):
            z0 = FUEIROS[k][1]
            z1 = FUEIROS[k + 1][0] if k < 2 else ZC1 - 1
            m.cubo(f"guarda_{k}{lado}", (xi, Y_ASSOALHO + 2, z0), (xi + 1, Y_GUARDA, z1), "madeira", zona=zona)
    # --- a guarda de trás (porta_malas): presa embaixo, cai para trás
    m.grupo("porta_malas", (0, Y_ASSOALHO + 2, ZC1))
    m.cubo("guarda_tras", (-cam.MEIO + 1, Y_ASSOALHO + 2, ZC1 - 1), (cam.MEIO - 1, Y_GUARDA, ZC1), "madeira", grupo="porta_malas",
           zona="traseira")
    for lado, xa in (("e", -12), ("d", 10)):
        m.cubo(f"trinco_{lado}", (xa, 26, ZC1), (xa + 2, 28, ZC1 + 1), "aco_escuro", grupo="porta_malas", zona="traseira")
    # --- embaixo: o diesel, as baterias, os para-barros, o para-choque
    cam.tanque_diesel(m, -33, -18)
    cam.baterias(m, -33, -25)
    cam.para_barros(m, EIXOS[-1] + cam.RAIO + 2)
    cam.para_choque_tras(m, L)
    # --- os acessórios: os espelhos, o quebra-sol e a carga (no máximo uma)
    cam.espelhos(m, -L + 2)
    cam.quebra_sol(m, L)
    carga_caixotes(m)
    carga_tambores(m)
    carga_lona(m)
    cam.rodas(m, EIXOS, duplas={1}, tracao={1})
    return m


META["notas"] = (
"CABINE (comum aos 4, _caminhao.py): avançada, cor 1 (pintura); portas da frente com a dobradiça na frente, pivô "
    "(±20, 30, eixo da frente - 8), abrem com o yRot de sempre (±1,1). Sem as rodas, o caminhão apoia nos tambores de "
    "freio (y 5): fundoSemRodas 5 (a caixa de roda escura só no eixo da frente, começando em y 5). Só os aros: o fundo "
    "de sempre (1,5). Os extras espelhos (saem 4 px de cada lado: largura 48 com eles) e quebra_sol são "
    "independentes e não mudam o perfil. A carroceria pinta com a cor 2 (pintura2: precisa da 4ª passada no "
    "CarroRenderer, com o <tipo>_pintura2.png). Textura 512 x 512. Zonas da cabine: frente = para-choque, a frente "
    "de baixo (até y 26, todas as peças começando no mesmo plano) e o canto de baixo; lado_e/lado_d = a coluna do "
    "para-brisa, a porta e o painel atrás dela (y 17..42); teto = a faixa de cima (y 42..46: testeira, alto das "
    "portas e dos painéis) e o teto. "
    "CARROCERIA DE MADEIRA: cor 2 (o material madeira desenha as tábuas e tinge com a cor 2: natural ou pintada). A "
    "porta_malas é a GUARDA DE TRÁS, presa embaixo: pivô (0, 20, 63); xRot = abertura = -1,5 (cai para trás, deitada, "
    "como a tampa da picape); conferido na prévia. Rodas: 2 eixos (-50, 34), dupla atrás (tração). CARGA: os extras "
    "caixotes, tambores e lona são EXCLUSIVOS (um sorteio só: vazio 40%, caixotes 25%, tambores 20%, lona 15%); "
    "espelhos 80% e quebra_sol 45% são independentes. A carga passa do alto das guardas (32): perfilExtras dá a "
    "altura de cada uma (caixotes 37, tambores 34, lona 40), para o perfil com extras (desenho_veiculos.md, 2.4). "
    "Zonas da carroceria: lado_e/lado_d = guardas e fueiros dos lados; traseira = guarda de trás, fueiros de trás, "
    "para-choque, lanternas e placa; o assoalho, a cabeceira e a grade de proteção não têm zona."
)
