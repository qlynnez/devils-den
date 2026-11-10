# -*- coding: utf-8 -*-
"""O AUTO-RESGATE DOS BOMBEIROS (a decoração parte 3, a onda 4, a frente 4C, 05/11/2026; a lista §3.2, `frota_dos_bombeiros`, EM 35): o caminhão
de busca e salvamento, 144 x 40 px (9 x 2,5 m), MAQUINA. Proposta do agente: a cabine avançada dos caminhões (lab/veiculos/_caminhao.py) no
vermelho da cidade, com a CHAMA nas portas, e o CORPO de compartimentos com as PERSIANAS de alumínio (4 de cada lado: as que abrem, como as do
caminhão de bombeiro, a peça "falta_k" da base 9, com o de dentro e a carga: lab/veiculos/_persianas.py), a FAIXA na cor 2 da cidade, o
GIROFLEX da cabine e o MASTRO DE LUZ no teto (o holofote apagado, recolhido).

Os acessórios (o lugar liga: Bombeiros4C): "giroflex", "holofote", "persianas_carga" (a carga dos compartimentos), "espelhos"; a persiana
aberta é a base 9 (falta_0 a falta_7: as 4 da esquerda, da frente para trás, e as 4 da direita). Não amassa nesta onda.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402
import _caminhao as cam  # noqa: E402
import _persianas  # noqa: E402

L = 72
Z_CABINE = -40
EIXOS = [-56, 44]
MONTANTES = (-38, -10, 17, 44, 71)   # 4 compartimentos de cada lado (o último até a traseira)

META = {
    "tipo": "AUTO_RESGATE",
    "categoria": "MAQUINA",
    "comprimento": 144,
    "largura": 40,
    "eixoFrente": EIXOS[0],
    "eixoTras": EIXOS[1],
    "raio": 8,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 3,
    "massa": 11.0,
    "amassa": False,
    "fundoSemRodas": 5,
    "extras": {"espelhos": 0.0, "giroflex": 0.0, "holofote": 0.0, "persianas_carga": 0.0},
    "cores": [["A0342A", 70], ["8E2E28", 20], ["B8B848", 10]],
    "cores2": [["D8D6CE", 75], ["C8A640", 25]],
    "notas": "",
}


def parede(m, nome, z0, z1, y0, y1, material="pintura"):
    for ld, x, interno in (("e", -cam.MEIO, "l"), ("d", cam.MEIO - 1, "o")):
        gc.seg(m, f"{nome}_{ld}", (x, y0, z0), (x + 1, y1, z1), material, {interno: "interior"}, passo=16)


def modelo():
    m = gc.Modelo("auto_resgate", lado=512)
    m.amassa = False
    cam.cabine(m, L, Z_CABINE, EIXOS[0])
    cam.chassi(m, -L + 3, L - 3, 10, 16)
    # a chama nas portas da cabine (no grupo de cada porta: abre com ela) e a faixa da cabine (cor 2), fora das portas
    zp0 = EIXOS[0] - cam.RAIO
    # (a chapa da porta recua 0,3 px e a chama fica rente à largura: a Ficha de px inteiros e o CarrosTest medem 40)
    for c in m.cubos:
        if c["nome"] in ("porta_e", "porta_d"):
            if c["nome"] == "porta_e":
                c["de"][0] += 0.3
            else:
                c["ate"][0] -= 0.3
    for ld, x, face, porta in (("e", -cam.MEIO, "o", "porta_esquerda"), ("d", cam.MEIO, "l", "porta_direita")):
        m.cubo(f"chama_{ld}", (x, cam.Y_PISO + 1, zp0 + 3), (x, cam.Y_CINTURA - 1, zp0 + 13), "nada", faces={face: "chama"}, grupo=porta)
    # --- o corpo dos compartimentos (de z -38 a 71): o piso, o teto, a saia, a faixa, as persianas que abrem e os montantes
    y0, y1 = 22, 44
    gc.seg(m, "piso_corpo", (-cam.MEIO + 1, 16, Z_CABINE + 2), (cam.MEIO - 1, 17, L - 1), "chassi", {"c": "interior"}, passo=24)
    gc.seg(m, "teto_corpo", (-cam.MEIO, y1 + 1, Z_CABINE + 2), (cam.MEIO, y1 + 2, L), "aco", {"b": "interior"}, passo=24)
    parede(m, "saia", Z_CABINE + 2, L, 14, 19)
    parede(m, "faixa", Z_CABINE + 2, L, 19, y0, "pintura2")
    parede(m, "borda", Z_CABINE + 2, L, y1, y1 + 1)
    trechos = [(MONTANTES[i] + 1, MONTANTES[i + 1]) for i in range(len(MONTANTES) - 1)]
    _persianas.compartimentos(m, cam.MEIO, y0, y1, trechos, lambda z0: None, carga="persianas_carga")
    for z in MONTANTES:
        parede(m, f"montante_{z}", z, z + 1, y0, y1)
    # a traseira: a persiana fixa de trás e as lanternas (a face de dentro, nada: a divisória do último compartimento é o alumínio dele)
    m.cubo("traseira", (-cam.MEIO + 1, 14, L - 1), (cam.MEIO - 1, y1 + 1, L), "persiana", faces={"n": "nada"})
    for ld, x0 in (("e", -cam.MEIO + 1), ("d", cam.MEIO - 4)):
        m.cubo(f"lanterna_{ld}", (x0, 16, L), (x0 + 3, 21, L + 1), "lanterna")
    cam.tanque_diesel(m, Z_CABINE + 2, Z_CABINE + 14)
    cam.para_barros(m, EIXOS[-1] + cam.RAIO + 2)
    # --- os acessórios: os espelhos, o giroflex da cabine, o mastro de luz no teto
    cam.espelhos(m, -L + 2)
    g = "extra_giroflex"
    m.grupo(g, (0, cam.ALTO, 0))
    for k, (x0, x1, cor) in enumerate(((-16, -3, "luz:B02A22"), (-3, 3, "luz:E8E4D8"), (3, 16, "luz:B02A22"))):
        m.cubo(f"giroflex_{k}", (x0, cam.ALTO, -L + 6), (x1, cam.ALTO + 2, -L + 10), cor, grupo=g)
    g = "extra_holofote"
    m.grupo(g, (0, y1 + 2, 30))
    m.cubo("holofote_base", (-4, y1 + 2, 26), (4, y1 + 4, 34), "aco_escuro", grupo=g)
    m.cubo("holofote_mastro", (-1, y1 + 4, 28), (1, y1 + 5, 60), "aco", grupo=g)
    m.cubo("holofote_berco", (-3, y1 + 2, 58), (3, y1 + 4, 62), "aco_escuro", grupo=g)
    for k, x0 in enumerate((-7, 1)):
        m.cubo(f"holofote_lampada_{k}", (x0, y1 + 3, 60), (x0 + 6, y1 + 7, 64), "aco", faces={"s": "farol"}, grupo=g)
    gc.grupos_vazios(m, "porta_malas")
    cam.rodas(m, EIXOS, duplas={1}, tracao={1})
    # as faces que não se cobrem (os ajustes do caminhão militar, caminhao_tanque_militar.fim_6x6, e os do corpo daqui): os degraus e os
    # para-barros embaixo do assoalho e do piso do corpo; a caixa da roda da frente embaixo do assoalho; a cinta do diesel por dentro da saia
    for c in m.cubos:
        if c["nome"].startswith(("degraus_fundo_", "para_barro_")) and c["ate"][1] >= cam.Y_PISO - 1:
            c["ate"][1] = cam.Y_PISO - 1
        if c["nome"].startswith("para_barro_"):
            c["ate"][1] = 16
        if c["nome"].startswith("caixa_de_roda_0"):
            c["ate"][1] = cam.Y_PISO - 2
        if c["nome"].startswith("cinta_diesel_alto_"):
            c["de"][0] = -cam.MEIO + 1
    return m


META["notas"] = (
    "AUTO-RESGATE (a frente 4C): a cabine dos caminhões (L 72, a parede de trás em z -40, o eixo da frente em -56), o corpo de "
    "compartimentos de z -38 a 71 (a persiana de y 22 a 44): falta_0 a falta_3 as da esquerda, falta_4 a falta_7 as da direita, com o de "
    "dentro (_persianas.py). Abrem as portas da cabine. Não amassa."
)
