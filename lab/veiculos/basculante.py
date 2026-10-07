# -*- coding: utf-8 -*-
"""O CAMINHÃO BASCULANTE (6x4, caçamba de aço, M4a): 136 x 40 x 48 px (8,5 x 2,5 x 3,0 m; o comprimento x
0,9, como a frota).

A cabine avançada (lab/veiculos/_caminhao.py) na cor 1; a CAÇAMBA na cor 2 (amarelo, laranja, cinza,
vermelho...): as chapas dos lados um pixel para dentro, as nervuras verticais e o tubo de cima por fora, a
parede da frente subindo até o PROTETOR que cobre o teto da cabine, o cilindro hidráulico entre a cabine e a
caçamba; por dentro, o aço raspado pela carga (material "aco"). Abre: as duas portas da cabine e a TAMPA DE
TRÁS (porta_malas), presa no alto: o pé dela abre para trás, pouco (como a do basculante de verdade, que só
abre de todo com a caçamba levantada).

Três eixos: o da frente simples, os dois de trás com roda dupla e os dois de tração (6x4). Por baixo: as
longarinas, o tanque de diesel, as baterias, os para-barros e o para-choque de trás.

Os acessórios (extra_*): os espelhos, o quebra-sol e a CARGA: o monte de terra e cascalho que ficou dentro da
caçamba (não passa da borda: só aparece de cima).
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402
import _caminhao as cam  # noqa: E402

L = 68              # meio comprimento
Z_CABINE = -40      # a parede de trás da cabine
EIXOS = [-54, 30, 51]
ZC0, ZC1 = -37, 66  # a caçamba: da parede da frente à face de trás da tampa
Y0, Y1 = 18, 44     # a caçamba: do fundo ao tubo de cima
Z_PROTETOR = -46    # a frente do protetor da cabine
CORTES = (-36, -18, 0, 18, 36, 51, 64)              # os pedaços da chapa do lado (as juntas atrás das nervuras)
NERVURAS = ((-19, -17), (-1, 1), (17, 19), (35, 37), (50, 52))
AREIA = "cor:8C7A5C"    # a terra com cascalho da carga

META = {
    "tipo": "BASCULANTE",
    "comprimento": 136,
    "largura": 40,
    "perfil": [[-68, -46, 46], [-46, -36, 48], [-36, 68, 44]],
    "alturaMaxima": 48,
    "eixoFrente": -54,
    "eixoTras": 40,
    "raio": 8,
    "abertura": 0.9,
    "tampaDeLado": False,
    "portas": 7,
    "massa": 11.0,
    "amassa": True,
    "fundoSemRodas": 5,
    "extras": {"espelhos": 0.75, "quebra_sol": 0.3, "carga": 0.35},
    # a cabine (cor 1): os pesos da "cabine de caminhão" (desenho_veiculos.md, seção 6)
    "cores": [["D8D6CE", 300], ["E2DFD6", 120], ["CEC6B0", 80], ["8E3328", 70], ["A65038", 50], ["3F5C80", 60],
              ["2E4262", 50], ["A9ABAD", 90], ["C8A640", 50], ["556B4A", 40], ["B0652F", 40], ["2E2F31", 30], ["6B6E72", 20]],
    # a caçamba (cor 2): amarelo 300, laranja 200, cinza 200, vermelho 150, branco 100, azul 50
    "cores2": [["C8A640", 180], ["C2A048", 120], ["B0652F", 110], ["C47C44", 90], ["6B6E72", 110], ["5A5D60", 90],
               ["8E3328", 90], ["A65038", 60], ["D8D6CE", 100], ["3F5C80", 50]],
    "perfilExtras": {},
    "notas": "",
}


def modelo():
    m = gc.Modelo("basculante", lado=512)
    m.abertura = META["abertura"]
    cam.cabine(m, L, Z_CABINE, EIXOS[0], grade="grade_aco")
    cam.chassi(m, -L + 3, Z_CABINE, 10, 16)
    cam.chassi(m, Z_CABINE, L - 3, 10, Y0, nome="longarina_tras")
    # --- a caçamba: o fundo, a parede da frente (até o protetor), o protetor em cima da cabine
    gc.seg(m, "cacamba_fundo", (-cam.MEIO + 1, Y0, ZC0 + 1), (cam.MEIO - 1, Y0 + 2, ZC1 - 2), "pintura2", {"c": "aco"}, passo=12)
    m.cubo("cacamba_frente", (-cam.MEIO, Y0, ZC0), (cam.MEIO, 48, ZC0 + 1), "pintura2", faces={"s": "aco"})
    m.cubo("protetor", (-cam.MEIO, 46, Z_PROTETOR), (cam.MEIO, 48, ZC0), "pintura2", faces={"b": "aco_escuro"}, zona="teto")
    # --- os lados: a chapa (1 px para dentro, em pedaços com a junta atrás das nervuras), as nervuras, os cantos,
    # o tubo de cima e o perfil de baixo
    for lado, sx, x, interno, zona in cam.lados():
        xi = x - sx
        for k in range(len(CORTES) - 1):
            m.cubo(f"chapa_{k}{lado}", (xi, Y0 + 2, CORTES[k]), (xi + 1, Y1 - 2, CORTES[k + 1]), "pintura2", faces={interno: "aco"}, zona=zona)
        for k, (z0, z1) in enumerate(NERVURAS):
            m.cubo(f"nervura_{k}{lado}", (x, Y0 + 2, z0), (x + 1, Y1 - 2, z1), "pintura2", faces={interno: "aco"}, zona=zona)
        m.cubo(f"canto_frente_{lado}", (x, Y0 + 2, ZC0 + 1), (x + 1, Y1 - 2, ZC0 + 3), "pintura2", faces={interno: "aco"}, zona=zona)
        m.cubo(f"canto_tras_{lado}", (x, Y0, ZC1 - 4), (x + 1, Y1, ZC1), "pintura2", faces={interno: "aco"}, zona="traseira")
        xa = x if lado == "e" else x - 1
        gc.seg(m, f"tubo_{lado}", (xa, Y1 - 2, ZC0 + 1), (xa + 2, Y1, ZC1 - 4), "pintura2", passo=16, zona=zona)
        gc.seg(m, f"perfil_baixo_{lado}", (x, Y0, ZC0 + 1), (x + 1, Y0 + 2, ZC1 - 4), "pintura2", {interno: "aco"}, passo=16, zona=zona)
    # --- a tampa de trás (porta_malas): presa no alto, com os dois reforços por fora e as travas embaixo
    m.grupo("porta_malas", (0, Y1, ZC1))
    m.cubo("tampa", (-cam.MEIO + 1, Y0 + 2, ZC1 - 2), (cam.MEIO - 1, Y1, ZC1), "pintura2", faces={"n": "aco"}, grupo="porta_malas",
           zona="traseira")
    for k, y in enumerate((26, 35)):
        m.cubo(f"reforco_tampa_{k}", (-cam.MEIO + 2, y, ZC1), (cam.MEIO - 2, y + 2, ZC1 + 1), "pintura2", grupo="porta_malas",
               zona="traseira")
    for lado, xa in (("e", -16), ("d", 13)):
        m.cubo(f"trava_{lado}", (xa, Y0 + 2, ZC1), (xa + 3, Y0 + 5, ZC1 + 1), "aco_escuro", grupo="porta_malas", zona="traseira")
    # --- o cilindro hidráulico entre a cabine e a caçamba (recolhido) e o suporte dele no chassi
    m.cubo("cilindro_base", (-4, 10, Z_CABINE), (4, 16, ZC0), "chassi")
    m.cubo("cilindro", (-3, 16, Z_CABINE), (3, 38, ZC0), "aco_escuro")
    m.cubo("cilindro_haste", (-2, 38, Z_CABINE + 1), (2, 42, ZC0), "aco")
    # --- embaixo: o diesel, as baterias, os para-barros, o para-choque
    cam.tanque_diesel(m, -36, -21)
    cam.baterias(m, -36, -28)
    cam.para_barros(m, EIXOS[-1] + cam.RAIO + 2)
    cam.para_choque_tras(m, L)
    # --- os acessórios: os espelhos, o quebra-sol e a carga de terra (um monte em degraus, abaixo da borda)
    cam.espelhos(m, -L + 2)
    cam.quebra_sol(m, L)
    m.grupo("extra_carga", (0, 0, 0))
    gc.seg(m, "carga_0", (-cam.MEIO + 2, Y0 + 2, ZC0 + 1), (cam.MEIO - 2, 31, ZC1 - 2), AREIA, grupo="extra_carga", passo=26)
    gc.seg(m, "carga_1", (-14, 31, -30), (13, 37, 46), AREIA, grupo="extra_carga", passo=26)
    m.cubo("carga_2", (-9, 37, -20), (7, 40, 22), AREIA, grupo="extra_carga")
    m.cubo("carga_3", (-5, 40, -12), (4, 41, 6), AREIA, grupo="extra_carga")
    cam.rodas(m, EIXOS, duplas={1, 2}, tracao={1, 2})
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
    "CAÇAMBA: cor 2 (amarelo, laranja, cinza...); por dentro o material aco (raspado pela carga). A porta_malas é a "
    "TAMPA DE TRÁS, presa no alto: pivô (0, 44, 66); xRot = abertura = +0,9 (o pé abre para trás, pouco, como a tampa "
    "do hatch); conferido na prévia. O protetor (y 46..48) cobre a cabine de z -46 a -37: o trecho de 48 no perfil. "
    "A grade da frente é a tela (grade_aco), para não ter a cara dos outros. Rodas: 3 eixos (-54, 30, 51), duplas "
    "nos de trás, os dois de tração (6x4); eixoTras = 40, o meio do tandem. Extras independentes: espelhos 75%, "
    "quebra_sol 30%, carga 35% (o monte de terra com cascalho dentro da caçamba: fica abaixo da borda, 41 < 44, não "
    "muda o perfil). Zonas da caçamba: lado_e/lado_d = chapas, nervuras, tubos e perfis dos lados; teto = o "
    "protetor; traseira = a tampa, os cantos de trás, o para-choque, as lanternas e a placa."
)
