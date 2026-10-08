# -*- coding: utf-8 -*-
"""O CAMINHÃO DA ESCADA DE EMBARQUE (o ajuste do M4A1 de 07/10/2026; o dono: "a escada do carrinho parece ridiculamente
pequena... na foto ela parece minúscula"). Antes era um bloco de 1 m ao lado da pista de 45 m; agora é o caminhão de verdade,
na escala de 1 bloco = 1 m: o chassi de 7,5 x 2,5 m (120 x 40 px), a cabine baixa na frente (1,9 m, para a escada passar por
cima), a ESCADA inclinada sobre o chassi, presa atrás, com os corrimãos, e a PLATAFORMA de cima na ponta da frente, sempre de
nível. O chão do modelo é o pé dos pneus; a frente (a cabine e a plataforma) em -Z.

A escada é o grupo "lanca" (o pivô atrás, no suporte do chassi): o jogo a sobe pelo "mecanismo" da ficha, como a lança do
reach stacker (Mecanismo.lanca: a ponta da frente sobe); a plataforma é o "spreader", filho dela, que gira o contrário e fica
de nível. No arquivo, a escada fica ABAIXADA (REPOUSO graus acima da horizontal: a plataforma a 2,5 m, por cima da cabine);
com a lança a ~8,3 graus, a plataforma chega a 3,4 m (a soleira da porta de um avião de corredor único: o M4A2 lê
NoAeroporto.ALTURA_DA_PLATAFORMA e a conta, NoAeroporto.alturaDaPlataforma). Os degraus ficam de nível no meio do curso
(DEGRAU_NIVELADO), a uns 4 graus de cada ponta. A escada e a plataforma são só desenho (como a lança do reach stacker): a
colisão é a do chassi e da cabine (META "foraDaCaixa").

As peças: a cabine baixa (a frente com a grade e os faróis, o para-brisa e os vidros dos lados e de trás, o painel, o banco e o
volante), as longarinas, a grade de piso do chassi, os para-lamas de trás, as duas camisas do cilindro que levanta a escada
(as hastes saem delas, no grupo da escada, de pé no meio do curso: o pé fica dentro da camisa de 0 a 12 graus), os dois
macacos de apoio atrás, o para-choque de trás com as faixas de alerta e as lanternas; a escada (as duas longarinas, os degraus
de grade, os montantes e os dois corrimãos); a plataforma (o piso de grade, as grades dos lados e o batente de borracha da
frente). O acessório: o giroflex âmbar no teto da cabine.

A cor 1 (Pinturas.daLogistica) na cabine; a cor 2 na escada e na plataforma (o alumínio, o branco ou a cor da cabine). Os
amassados: os lados da cabine. Sem letreiro, sem logotipo, sem número.
"""
import math
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _trem as tr  # noqa: E402
import _servico as sv  # noqa: E402

W = 20                      # a meia largura (40 px = 2,5 m)
Z0, Z1 = -60, 60            # o chassi (7,5 m)
CAB = (-59, -34)            # a cabine (a frente do para-choque em -60)
Y_CORPO = 15                # o topo da caixa de baixo da cabine (acima das rodas)
Y_VIDRO = 18                # o pé dos vidros
Y_TETO = 28                 # o pé do teto (o teto vai até 30: 1,875 m)
EIXOS = (-46, 40)
RAIO = 7                    # a roda (0,875 m)
X_RODA = 15.5               # o meio da roda (o pneu de 13 a 18)
# a escada: o pivô atrás (no suporte do chassi), o comprimento até a plataforma e o giro do arquivo (graus acima da horizontal)
PIVO = (0, 12, 58)
COMPRIMENTO = 104
REPOUSO = 14.0
DEGRAU_NIVELADO = 18.0      # os degraus ficam de nível com a escada a este ângulo (o meio do curso)
MEIA_ESCADA = 9.5           # o vão livre dos degraus (19 px = 1,2 m); as longarinas por fora, de 2 px
PLATAFORMA = 24             # o fundo da plataforma ao longo da escada (1,5 m)
TOPO_DO_PISO = 3            # o topo do piso da plataforma, acima do pivô (o y do pivô é o da linha da escada)
# a haste do cilindro (na escada: gira com ela; a camisa é do chassi, de pé): presa debaixo da longarina em HASTE_Z (no espaço
# do arquivo, a escada deitada), HASTE de comprido, girada HASTE_GIRO para ficar de pé com a escada a 20 graus (o meio dos 12 do
# lugar: NoAeroporto.LANCA_DO_LUGAR). Assim, de 0 a 12 graus, o pé fica dentro da camisa (de 0,7 a 2,3 px acima do fundo dela e
# 2,3 a 18 px abaixo da boca) e o eixo entra pela boca (o NoAeroportoTest confere pela conta do jogo; ⛑ 07/10/2026, a revisão do
# ajuste do M4A1: a haste ficava de pé no espaço da escada e, com a escada na porta, passava inteira 3 px à frente da camisa,
# com a ponta solta no ar a 1,1 m). Proposta do agente
HASTE_Z = -22.75
HASTE = 24
HASTE_GIRO = -20.0

META = {
    "tipo": "ESCADA_DE_EMBARQUE",
    "categoria": "MAQUINA",
    "comprimento": 120,
    "largura": 40,
    "portas": 0,
    "abertura": 0.0,
    "massa": 6.0,
    "eixoFrente": EIXOS[0],
    "eixoTras": EIXOS[1],
    "fundoSemRodas": 3,
    "foraDaCaixa": ["lanca"],
    "extras": {"giroflex": 0.6},
    "amassa": True,
}


def topo_da_plataforma(lanca):
    """A altura (px, acima do chão do modelo) do topo do piso da plataforma com a lança 'lanca' graus acima do REPOUSO: o
    NoAeroporto.alturaDaPlataforma do jogo faz a mesma conta (o teste confere pelo .bbmodel)."""
    g = math.radians(REPOUSO + lanca)
    return PIVO[1] + TOPO_DO_PISO + COMPRIMENTO * math.sin(g)


def cabine(m):
    za, zb = CAB
    preto = tr.PRETO
    # a caixa de baixo: na frente da roda, atrás dela e o miolo entre as rodas (o arco das rodas fica aberto)
    ra = EIXOS[0] - RAIO - 1
    rb = EIXOS[0] + RAIO + 1
    tr.cubo(m, "cabine_frente", (-W, 6, za), (W, Y_CORPO, ra), "pintura", {"n": "frente", "b": preto}, zona=None)
    tr.cubo(m, "cabine_tras", (-W, 6, rb), (W, Y_CORPO, zb), "pintura", {"b": preto}, zona=None)
    tr.cubo(m, "cabine_miolo", (-12, 6, ra), (12, Y_CORPO, rb), preto, {"n": "nada", "s": "nada", "c": "nada"})
    # o corpo acima das rodas, com o piso da cabine em cima (aparece pelos vidros)
    for lado, s, zona in tr.lados():
        xa, xb = sorted((s * W, s * (W - 1)))
        tr.cubo(m, f"cabine_lado_{lado}", (xa, Y_CORPO, za), (xb, Y_VIDRO, zb), "pintura", {"c": "nada", "b": "nada"}, zona=zona)
    tr.cubo(m, "cabine_piso", (-W + 1, Y_CORPO, za), (W - 1, Y_VIDRO, zb), "pintura", {"c": "interior", "b": "nada", "l": "nada", "o": "nada"})
    # os vidros, as colunas e o teto
    for k, (sx, z) in enumerate(((-1, za), (1, za), (-1, zb - 1), (1, zb - 1))):
        xa, xb = sorted((sx * W, sx * (W - 1)))
        tr.cubo(m, f"coluna_{k}", (xa, Y_VIDRO, z), (xb, Y_TETO, z + 1), "pintura", {"c": "nada", "b": "nada"}, uv="escada/coluna")
    tr.cubo(m, "para_brisa", (-W + 1, Y_VIDRO, za + 0.5), (W - 1, Y_TETO, za + 0.5), "vidro")
    tr.cubo(m, "vidro_tras", (-W + 1, Y_VIDRO, zb - 0.5), (W - 1, Y_TETO, zb - 0.5), "vidro")
    for lado, s, zona in tr.lados():
        tr.cubo(m, f"janela_{lado}", (s * (W - 0.5), Y_VIDRO, za + 1), (s * (W - 0.5), Y_TETO, zb - 1), "vidro")
    tr.cubo(m, "teto", (-W, Y_TETO, za), (W, Y_TETO + 2, zb), "pintura", {"b": "interior"}, zona="teto")
    # o para-choque da frente
    tr.cubo(m, "para_choque_f", (-W, 3, Z0), (W, 6, za + 2), preto, {"c": "nada"})
    # por dentro: o painel, o banco, o encosto, a coluna e o volante (do lado esquerdo)
    tr.cubo(m, "painel", (-W + 2, Y_VIDRO, za + 2), (W - 2, 22, za + 5), "interior", {"b": "nada"})
    tr.cubo(m, "banco", (-15, Y_VIDRO, -44), (-5, 21, -38), "banco", {"b": "nada"})
    tr.cubo(m, "encosto", (-15, 21, -38), (-5, 27, -36), "banco")
    tr.cubo(m, "coluna_volante", (-11, 21, za + 5 + tr.FOLGA), (-9, 24, za + 7), "plastico")
    tr.cubo(m, "volante", (-13, 23, za + 7), (-7, 28 - tr.FOLGA, za + 8), "plastico")
    # o giroflex âmbar no teto
    m.grupo("extra_giroflex", (0, Y_TETO + 2, -46))
    tr.cubo(m, "giroflex_base", (-2, Y_TETO + 2, -48), (2, Y_TETO + 2.5, -44), preto, None, "extra_giroflex")
    tr.cubo(m, "giroflex", (-1.5, Y_TETO + 2.5, -47.5), (1.5, Y_TETO + 5, -44.5), "luz:C07A26", None, "extra_giroflex")


def chassi(m):
    preto = tr.PRETO
    zb = CAB[1]
    # as longarinas e a grade de piso entre elas (debaixo da escada)
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 5, s * 8))
        tr.seg(m, f"longarina_{lado}", (xa, 4, Z0 + 2), (xb, 8, Z1 - 2), preto, None, passo=60, uv="escada/longarina")
    tr.chapa(m, "piso_do_chassi", -11, 11, 9, zb, Z1 - 2, "grade_aco", passo=48)
    # os eixos
    for i, z in enumerate(EIXOS):
        tr.cubo(m, f"eixo_{i}", (-13, 5, z - 1), (13, 7, z + 1), preto, {"l": "nada", "o": "nada"}, uv="escada/eixo")
    # os para-lamas de trás (a chapa por cima das rodas)
    for lado, s, zona in tr.lados():
        xa, xb = sorted((s * 12, s * 19))
        tr.cubo(m, f"para_lama_{lado}", (xa, 15, EIXOS[1] - 9), (xb, 16, EIXOS[1] + 9), "pintura", uv="escada/para_lama")
    # as camisas do cilindro que levanta a escada (as hastes ficam na escada)
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 9, s * 12))
        tr.cubo(m, f"camisa_{lado}", (xa, 5, -22), (xb, 24, -17), preto, uv="escada/camisa")
    # o suporte do pivô da escada, atrás
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 7, s * (MEIA_ESCADA - tr.FOLGA)))
        tr.cubo(m, f"suporte_{lado}", (xa, 8, 52), (xb, 15, 59), preto, {"b": "nada"}, uv="escada/suporte")
    # os macacos de apoio (as sapatas) atrás e o para-choque com as faixas de alerta e as lanternas
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 16, s * 19))
        tr.cubo(m, f"macaco_{lado}", (xa, 6, 52), (xb, 12, 55), preto, uv="escada/macaco")
        tr.cubo(m, f"sapata_{lado}", (xa - 0.5, 4, 51.5), (xb + 0.5, 6, 55.5), "aco_escuro", uv="escada/sapata")
    tr.cubo(m, "para_choque_t", (-W, 3, Z1 - 2), (W, 7, Z1), tr.ALERTA, {"c": "nada"})
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 13, s * 18))
        tr.cubo(m, f"lanterna_{lado}", (xa, 7, Z1 - 1), (xb, 9, Z1 - 0.3), "lanterna", uv="escada/lanterna")


def escada(m):
    """A escada (o grupo "lanca", girado REPOUSO no arquivo) e a plataforma (o "spreader", filho dela, girado o contrário: de
    nível). No espaço do arquivo, a escada é desenhada deitada ao longo de -z, do pivô até a plataforma."""
    m.grupo("lanca", PIVO, rotacao=(REPOUSO, 0, 0))
    y = PIVO[1]
    zf = PIVO[2] - COMPRIMENTO
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * MEIA_ESCADA, s * (MEIA_ESCADA + 2)))
        tr.seg(m, f"banzo_{lado}", (xa, y - 2, zf), (xb, y + 2, PIVO[2]), "pintura2", None, "lanca", passo=52, uv="escada/banzo")
    # os degraus de grade, cada um girado para ficar de nível no meio do curso
    n = 12
    for k in range(n):
        zc = PIVO[2] - 6 - k * (COMPRIMENTO - 14) / (n - 1)
        tr.cubo(m, f"degrau_{k}", (-MEIA_ESCADA, y - 0.5, zc - 1.75), (MEIA_ESCADA, y + 0.5, zc + 1.75), "escada", {"l": "nada", "o": "nada"},
                "lanca", uv="escada/degrau")
        tr.am.girar(m.cubos[-1], (0, y, zc), rx=-DEGRAU_NIVELADO)
    # os montantes e os corrimãos (o do meio mais fino, para não dividir o plano dos montantes)
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * (MEIA_ESCADA + 0.5), s * (MEIA_ESCADA + 1.5)))
        for k in range(7):
            z = PIVO[2] - 2 - k * (COMPRIMENTO - 4) / 6
            tr.cubo(m, f"montante_{lado}{k}", (xa, y + 2, z - 1), (xb, y + 16, z), "pintura2", {"c": "nada", "b": "nada"}, "lanca",
                    uv="escada/montante")
        tr.seg(m, f"corrimao_{lado}", (xa, y + 16, zf), (xb, y + 17, PIVO[2] - 1), "pintura2", None, "lanca", passo=52, uv="escada/corrimao")
        xa2, xb2 = sorted((s * (MEIA_ESCADA + 0.8), s * (MEIA_ESCADA + 1.2)))
        tr.seg(m, f"corrimao_meio_{lado}", (xa2, y + 9, zf), (xb2, y + 9.5, PIVO[2] - 1), "aco", None, "lanca", passo=52, uv="escada/meio")
    # as hastes do cilindro (saem das camisas do chassi): presas debaixo das longarinas, de pé no meio do curso
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 10, s * 11))
        tr.cubo(m, f"haste_{lado}", (xa, y - 2 - HASTE, HASTE_Z - 0.5), (xb, y - 2, HASTE_Z + 0.5), "aco", {"c": "nada"}, "lanca",
                uv="escada/haste")
        tr.am.girar(m.cubos[-1], (0, y - 2, HASTE_Z), rx=HASTE_GIRO)
    # a plataforma (de nível), na ponta da frente
    m.grupo("spreader", (0, y, zf), pai="lanca", rotacao=(-REPOUSO, 0, 0))
    yp = y + TOPO_DO_PISO
    zp = zf - PLATAFORMA
    tr.cubo(m, "plataforma_piso", (-12, y, zp), (12, yp, zf), "pintura2", {"c": "escada"}, "spreader")
    tr.cubo(m, "plataforma_batente", (-12, y, zp - 1), (12, yp, zp), "plastico", None, "spreader")
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 11, s * 12))
        for k, z in enumerate((zp, zf - 1)):
            tr.cubo(m, f"plataforma_montante_{lado}{k}", (xa, yp, z), (xb, yp + 15, z + 1), "pintura2", {"c": "nada", "b": "nada"}, "spreader",
                    uv="escada/pm")
        tr.cubo(m, f"plataforma_grade_{lado}", (xa, yp + 15, zp), (xb, yp + 16, zf), "pintura2", None, "spreader", uv="escada/pg")
        tr.cubo(m, f"plataforma_tela_{lado}", (s * 11.5, yp + 1, zp + 1), (s * 11.5, yp + 14, zf - 1), "grade_aco", {"o" if s > 0 else "l": "nada"},
                "spreader", uv="escada/tela")


def modelo():
    m = tr.gc.Modelo("escada_de_embarque", lado=256)
    tr.preparar(m, tr.SO_LADOS, vidro=True)
    cabine(m)
    chassi(m)
    escada(m)
    sv.rodas(m, X_RODA, EIXOS, RAIO, 5, "escada")
    tr.gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas")
    return m


if __name__ == "__main__":
    print(sv.medir(modelo()))
    for a in (0, 8.26, 18):
        print(a, round(topo_da_plataforma(a), 2), "px =", round(topo_da_plataforma(a) / 16, 3), "m")
