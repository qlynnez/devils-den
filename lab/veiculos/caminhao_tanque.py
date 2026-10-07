# -*- coding: utf-8 -*-
"""O CAMINHÃO TANQUE (truck 6x2, M4a): 152 x 40 x 49 px (9,5 x 2,5 x 3,1 m; o comprimento x 0,9, como a frota).

A cabine avançada (lab/veiculos/_caminhao.py) na cor 1; o TANQUE na cor 2 (inox, branco, às vezes uma cor),
de seção quase elíptica: cinco camadas (a do meio a mais larga), as três cintas de reforço, os tampos da
frente e de trás (o de trás com o losango de risco e o painel laranja LISOS, sem número: material
tampo_tanque), a passarela de grade em cima, as três bocas de visita e a escada de trás. Abre: as duas portas
da cabine e a TAMPA DA BOCA DE VISITA DO MEIO (porta_malas, dobradiça na frente dela, levanta como a tampa
do porta-malas do sedã).

Três eixos: o da frente simples, os dois de trás com roda dupla (o primeiro de trás é o de tração). Por baixo:
as longarinas, o berço do tanque, os para-lamas em cima das rodas de trás, os tubos dos mangotes nos dois
lados, a caixa das válvulas de descarga (com a persiana), o tanque de diesel, as baterias, os para-barros e o
para-choque de trás.

Os acessórios (extra_*): os espelhos e o quebra-sol.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402
import _caminhao as cam  # noqa: E402

L = 76              # meio comprimento
Z_CABINE = -48      # a parede de trás da cabine
EIXOS = [-62, 36, 57]
ZT0, ZT1 = -44, 70  # o corpo do tanque (sem os tampos)
CINTAS = (-14, 20, 50)
# as camadas do tanque: (meia largura, y de baixo, y de cima), de baixo para cima
CAMADAS = ((14, 18, 20), (18, 20, 23), (20, 23, 41), (18, 41, 44), (14, 44, 46))
BOCAS = (-30, 10, 46)   # a frente de cada boca de visita (a do meio abre)

META = {
    "tipo": "CAMINHAO_TANQUE",
    "comprimento": 152,
    "largura": 40,
    "perfil": [[-76, -48, 46], [-48, 72, 49], [72, 76, 46]],
    "alturaMaxima": 49,
    "eixoFrente": -62,
    "eixoTras": 46,
    "raio": 8,
    "abertura": 1.4,
    "tampaDeLado": False,
    "portas": 7,
    "massa": 10.0,
    "amassa": True,
    "fundoSemRodas": 5,
    "extras": {"espelhos": 0.8, "quebra_sol": 0.3},
    # a cabine (cor 1): os pesos da "cabine de caminhão" (desenho_veiculos.md, seção 6)
    "cores": [["D8D6CE", 300], ["E2DFD6", 120], ["CEC6B0", 80], ["8E3328", 70], ["A65038", 50], ["3F5C80", 60],
              ["2E4262", 50], ["A9ABAD", 90], ["C8A640", 50], ["556B4A", 40], ["B0652F", 40], ["2E2F31", 30], ["6B6E72", 20]],
    # o tanque (cor 2): inox 550, branco 250, amarelo 70, vermelho 50, verde 40, laranja 40
    "cores2": [["B8BAB8", 300], ["A6A8A6", 250], ["D8D6CE", 160], ["E2DFD6", 90], ["C8A640", 70], ["8E3328", 50],
               ["556B4A", 40], ["B0652F", 40]],
    "perfilExtras": {},
    "notas": "",
}


def modelo():
    m = gc.Modelo("caminhao_tanque", lado=512)
    m.abertura = META["abertura"]
    cam.cabine(m, L, Z_CABINE, EIXOS[0])
    cam.chassi(m, -L + 3, Z_CABINE, 10, 16)
    cam.chassi(m, Z_CABINE, L - 3, 10, 18, nome="longarina_tras")
    # --- o tanque: as camadas, cortadas nas cintas (as cintas de aço passam em volta das três camadas do meio)
    cortes = [ZT0] + [c for z in CINTAS for c in (z, z + 1)] + [ZT1]
    trechos = [(cortes[i], cortes[i + 1]) for i in range(0, len(cortes), 2)]
    for k, (meia, y0, y1) in enumerate(CAMADAS):
        passo = 30 if meia == 20 else 16
        cintada = 1 <= k <= 3
        for t, (za, zb) in enumerate(trechos if cintada else [(ZT0, ZT1)]):
            gc.seg(m, f"tanque_{k}_{t}", (-meia, y0, za), (meia, y1, zb), "pintura2", passo=passo)
        if cintada:
            for z in CINTAS:
                m.cubo(f"cinta_{k}_{z}", (-meia, y0, z), (meia, y1, z + 1), "aco")
    # os tampos (o de trás com o losango e o painel de risco, lisos)
    m.cubo("tampo_frente", (-17, 21, ZT0 - 2), (17, 43, ZT0), "pintura2")
    m.cubo("tampo_tras", (-17, 21, ZT1), (17, 43, ZT1 + 2), "pintura2", faces={"s": "tampo_tanque"}, zona="traseira")
    # o berço: as duas sapatas em que o tanque se apoia no chassi
    for k, z in enumerate((-40, 60)):
        m.cubo(f"berco_{k}", (-12, 16, z), (12, 18, z + 4), "chassi")
    # --- em cima: a passarela de grade, as bocas de visita (o aro escuro e a tampa); a do meio abre
    gc.seg(m, "passarela", (-6, 46, ZT0 + 4), (6, 47, ZT1 - 4), "grade_aco", passo=16)
    for k, zm in enumerate(BOCAS):
        m.cubo(f"boca_aro_{k}", (-4, 47, zm), (4, 48, zm + 8), "aco", faces={"c": "aco_escuro"})
        if k == 1:
            m.grupo("porta_malas", (0, 49, zm + 1))
            m.cubo("boca_tampa", (-3, 48, zm + 1), (3, 49, zm + 7), "aco", grupo="porta_malas")
        else:
            m.cubo(f"boca_tampa_{k}", (-3, 48, zm + 1), (3, 49, zm + 7), "aco")
    # --- atrás: a escada (do para-choque até a passarela, do lado esquerdo: o meio do tampo é o do losango) e
    # o para-choque
    m.cubo("escada", (-15, 15, ZT1 + 2), (-9, 46, ZT1 + 3), "escada", zona="traseira")
    cam.para_choque_tras(m, L, y_chassi=18)
    # --- embaixo: os para-lamas das rodas de trás, os tubos dos mangotes, a caixa das válvulas, o diesel, as
    # baterias, os para-barros
    for lado, sx, x, interno, zona in cam.lados():
        xa, xb = (-cam.MEIO, -9) if lado == "e" else (9, cam.MEIO)
        gc.seg(m, f"para_lama_{lado}", (xa, 17, EIXOS[1] - 10), (xb, 18, EIXOS[2] + 10), "plastico", passo=21)
        xt = -cam.MEIO if lado == "e" else cam.MEIO - 3
        z0 = -27 if lado == "e" else -34
        z1 = 12 if lado == "e" else EIXOS[1] - cam.RAIO - 2
        gc.seg(m, f"tubo_mangote_{lado}", (xt, 14, z0), (xt + 3, 17, z1), "aco", passo=16)
    m.cubo("caixa_valvulas", (-cam.MEIO, 7, 14), (-cam.MEIO + 6, 17, EIXOS[1] - cam.RAIO - 2), "aco_escuro", faces={"o": "persiana"})
    cam.tanque_diesel(m, -45, -29)
    cam.baterias(m, -45, -36)
    cam.para_barros(m, EIXOS[-1] + cam.RAIO + 2)
    # --- os acessórios
    cam.espelhos(m, -L + 2)
    cam.quebra_sol(m, L)
    cam.rodas(m, EIXOS, duplas={1, 2}, tracao={1})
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
    "TANQUE: cor 2 (inox, branco...), seção em 5 camadas e 3 cintas de aço; o tampo de trás com tampo_tanque (losango "
    "e painel laranja LISOS, sem número); a escada de trás fica do lado esquerdo (o meio do tampo é o do losango). A "
    "porta_malas é a TAMPA DA BOCA DE VISITA DO MEIO, em cima do tanque: pivô (0, 49, 11), na borda da frente dela; "
    "xRot = abertura = +1,4 levanta a borda de trás (como a tampa do sedã); conferido na prévia. Rodas: 3 eixos (-62, "
    "36, 57), duplas nos de trás (o 36 é o de tração); eixoTras = 46. Extras: espelhos 80%, quebra_sol 30%. Zonas: a "
    "cabine e a traseira (o tampo de trás, a escada, o para-choque, as lanternas, a placa); o corpo do tanque não tem "
    "zona (cada camada é um cubo de lado a lado, aço grosso: não amassa como lataria)."
)
