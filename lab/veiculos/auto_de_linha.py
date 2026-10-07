# -*- coding: utf-8 -*-
"""O AUTO DE LINHA (M4A1b, o maquinário da via): a draisina a motor que levava a turma de conserto da linha. 76 x 34 x 37 px
(4,75 x 2,1 x 2,3 m); dois rodeiros de aço (sem truque) na bitola larga, a 2,5 m um do outro. O chão do modelo (y = 0) é o
TOPO DO TRILHO (lab/veiculos/_trem.py): fica em cima da via, como os trens.

O quadro e o piso, os para-choques com as faixas de alerta, a cabine fechada de vidro nos quatro lados (as duas portas
abrem: porta_esquerda e porta_direita, a dobradiça na frente), os bancos de dentro e a caixa de ferramentas na plataforma de
trás. Os acessórios: o giroflex âmbar e o bagageiro do teto (com os trilhos e as ferramentas da turma). As rodas no grupo
"rodas" (sem elas, o quadro desce até o fundo).

A cor 1 (amarelo, laranja: Pinturas.maquina) na cabine; o quadro em preto. Os amassados: os lados e o teto leve. Sem letreiro,
sem logotipo.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _trem as tr  # noqa: E402

W = 17
Z0, Z1 = -38, 38
Y_PISO = 12
Y_TETO = 37
CAB = (-30, 22)             # a cabine
EIXOS = (-20, 20)
RAIO = 5

META = {
    "tipo": "AUTO_DE_LINHA",
    "categoria": "MAQUINA",
    "comprimento": 76,
    "largura": 34,
    "passo": 76,
    "truque": EIXOS[1],
    "raio": RAIO,
    "portas": 3,
    "abertura": 0.0,
    "massa": 3.0,
    "eixoFrente": -20,
    "eixoTras": 20,
    "fundoSemRodas": 5,
    "extras": {"bagageiro": 0.4, "giroflex": 0.7},
    "amassa": True,
}


def cabine(m):
    """A cabine. O pé do que fica em cima do piso é "nada" (no plano dele); as chapas da frente e de trás ficam entre as dos
    lados, e as de cima, embaixo do teto (passando umas pelas outras, as faces dos cantos brigavam)."""
    za, zb = CAB
    yj = 22                 # o pé das janelas
    for z, s, nome, zona in ((za, -1, "f", "frente"), (zb, 1, "t", "traseira")):
        za_, zb_ = sorted((z, z - s))
        tr.cubo(m, f"parede_{nome}", (-W + 1, Y_PISO, za_), (W - 1, yj, zb_), "pintura", {"s" if s < 0 else "n": "interior", "b": "nada"},
                zona=zona, uv="auto/parede")
        tr.cubo(m, f"vidro_{nome}", (-W + 1, yj, z - s * 0.5), (W - 1, Y_TETO - 2, z - s * 0.5), "vidro", zona=zona)
        tr.cubo(m, f"coluna_meio_{nome}", (-1, yj, za_), (1, Y_TETO - 2, zb_), "pintura", zona=zona, uv="auto/coluna_meio")
    zp0, zp1 = -18, -4
    for lado, s, zona in tr.lados():
        x0 = -W if s < 0 else W - 1
        xv = s * (W - 0.5)
        dentro = {"l" if s < 0 else "o": "interior"}
        pe = dict(dentro, b="nada")
        tr.cubo(m, f"baixo_frente_{lado}", (x0, Y_PISO, za), (x0 + 1, yj, zp0), "pintura", pe, zona=zona)
        tr.cubo(m, f"baixo_tras_{lado}", (x0, Y_PISO, zp1), (x0 + 1, yj, zb), "pintura", pe, zona=zona)
        for k, (c0, c1) in enumerate(((za, za + 2), (zp0 - 1, zp0), (zp1, zp1 + 1), (zb - 2, zb))):
            tr.cubo(m, f"coluna_{lado}{k}", (x0, yj, c0), (x0 + 1, Y_TETO - 2, c1), "pintura", zona=zona)
        tr.cubo(m, f"janela_f_{lado}", (xv, yj, za + 2), (xv, Y_TETO - 2, zp0 - 1), "vidro")
        tr.cubo(m, f"janela_t_{lado}", (xv, yj, zp1 + 1), (xv, Y_TETO - 2, zb - 2), "vidro")
        tr.cubo(m, f"alto_{lado}", (x0, Y_TETO - 2, za), (x0 + 1, Y_TETO - 0.5, zb), "pintura", dentro, zona=zona)
        g = "porta_esquerda" if s < 0 else "porta_direita"
        m.grupo(g, (s * W, 26, zp0))
        tr.cubo(m, f"porta_baixo_{lado}", (x0, Y_PISO, zp0), (x0 + 1, yj, zp1), "pintura", pe, g, zona=zona)
        tr.cubo(m, f"porta_vidro_{lado}", (xv, yj, zp0), (xv, Y_TETO - 2, zp1), "vidro", None, g)
    tr.cubo(m, "teto", (-W, Y_TETO - 0.5, za - 1), (W, Y_TETO, zb + 1), "pintura", {"b": "interior"}, zona="teto")
    tr.cubo(m, "banco_f", (-14, Y_PISO, -14), (14, 18, -6), "banco", {"b": "nada"})
    tr.cubo(m, "banco_t", (-14, Y_PISO, 8), (14, 18, 18), "banco", {"b": "nada"})
    tr.cubo(m, "encosto_t", (-14, 18, 16), (14, 27, 18), "banco")
    tr.cubo(m, "painel", (-15, Y_PISO, za + 1), (15, 20, za + 5), "interior", {"b": "nada"})


def modelo():
    m = tr.gc.Modelo("auto_de_linha", lado=256)
    tr.preparar(m, tr.TREM, vidro=True)
    preto = tr.PRETO
    # o quadro, o piso e os para-choques
    for lado, s, _ in tr.lados():
        tr.painel(m, "quadro", s * W, 5, Y_PISO, Z0 + 2, Z1 - 2, preto, lado, passo=72, zona=None, uv="auto/quadro")
    tr.chapa(m, "piso", -W, W, Y_PISO, Z0 + 2, Z1 - 2, "cor:4A4440", passo=72)
    for z, s, nome in ((Z0, -1, "f"), (Z1, 1, "t")):
        za, zb = sorted((z, z - s * 2))
        tr.cubo(m, f"para_choque_{nome}", (-W, 5, za), (W, 11, zb), tr.ALERTA, uv="auto/para_choque")
    # os faróis na frente da cabine e as lanternas atrás dela
    for z, s, nome, mat in ((CAB[0], -1, "f", "farol"), (CAB[1], 1, "t", "lanterna")):
        for lado, sx, _ in tr.lados():
            xa, xb = sorted((sx * 9, sx * 14))
            za, zb = sorted((z, z + s * 0.4))
            tr.cubo(m, f"farol_{nome}{lado}", (xa, 15, za), (xb, 18, zb), mat, uv=f"auto/farol_{nome}")
    cabine(m)
    # a plataforma de trás com a caixa de ferramentas
    tr.cubo(m, "caixa", (-14, Y_PISO, 24), (14, 19, 34), "pintura", {"c": "juntas:7", "b": "nada"})
    # os rodeiros: as rodas de aço em cima dos trilhos, os eixos e as caixas de mancal
    m.grupo("rodas", (0, 0, 0))
    for i, z in enumerate(EIXOS):
        for lado, s, _ in tr.lados():
            xa, xb = sorted((s * (tr.MEIA_BITOLA - 1), s * (tr.MEIA_BITOLA + 1)))
            tr.cubo(m, f"roda_{lado}{i}", (xa, 0, z - RAIO), (xb, 2 * RAIO, z + RAIO), "aco_escuro", {"l": "aro_lado", "o": "aro_lado"}, "rodas",
                    uv="auto/roda")
            xa, xb = sorted((s * (tr.MEIA_BITOLA + 1), s * (tr.MEIA_BITOLA + 3)))
            tr.cubo(m, f"mancal_{lado}{i}", (xa, RAIO - 2, z - 2), (xb, RAIO + 2, z + 2), tr.TRUQUE, None, "rodas", uv="auto/mancal")
        tr.cubo(m, f"eixo_{i}", (-tr.MEIA_BITOLA + 1, RAIO - 1, z - 1), (tr.MEIA_BITOLA - 1, RAIO + 1, z + 1), "chassi", None, "rodas", uv="auto/eixo")
    # os acessórios: o giroflex e o bagageiro com os trilhos e as ferramentas da turma
    m.grupo("extra_giroflex", (0, Y_TETO, -10))
    tr.cubo(m, "giroflex_base", (-3, Y_TETO, -13), (3, Y_TETO + 1, -7), preto, None, "extra_giroflex")
    tr.cubo(m, "giroflex", (-2, Y_TETO + 1, -12), (2, Y_TETO + 4, -8), "luz:C07A26", None, "extra_giroflex")
    m.grupo("extra_bagageiro", (0, Y_TETO, 6))
    for k, z in enumerate((-4, 18)):
        tr.cubo(m, f"bagageiro_travessa_{k}", (-15, Y_TETO, z), (15, Y_TETO + 2, z + 1), preto, None, "extra_bagageiro", uv="auto/travessa")
    for k, x in enumerate((-12, -6, 4)):
        tr.cubo(m, f"bagageiro_trilho_{k}", (x, Y_TETO + 2, -8), (x + 2, Y_TETO + 4, 22), "aco", None, "extra_bagageiro", uv="auto/trilho")
    tr.cubo(m, "bagageiro_cabo", (8, Y_TETO + 2, -6), (10, Y_TETO + 3, 20), "cor:6A4A2E", None, "extra_bagageiro")
    tr.gc.grupos_vazios(m, "porta_malas", "aros")
    return m


if __name__ == "__main__":
    print(tr.medir(modelo()))
