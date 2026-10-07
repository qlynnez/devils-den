# -*- coding: utf-8 -*-
"""O TRATOR DE BAGAGEM (o ajuste do M4A1 de 07/10/2026: o pátio do aeroporto em escala real): o rebocador baixo que puxa a
fila de carretas de bagagem. 44 x 22 px (2,75 x 1,4 m), o capô a 0,94 m; o banco do operador no meio, o volante, a caixa das
baterias atrás e o engate de reboque na traseira (o pino, onde a barra da primeira carreta engata). O chão do modelo é o pé
dos pneus; a frente (o capô) em -Z.

O acessório (o lugar sorteia): a CABINE, os quatro montantes com o teto e o para-brisa e o vidro de trás (o vidro do jogo:
inteiro, trincado ou sem); sem ela, o trator aberto.

A cor 1 (Pinturas.daLogistica: o amarelo, o laranja, o branco, o azul) no capô, nos lados e na caixa de trás; o resto em preto.
Os amassados: os dois lados. Sem letreiro, sem logotipo.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _trem as tr  # noqa: E402
import _servico as sv  # noqa: E402

W = 11                      # a meia largura (22 px = 1,4 m)
Z0, Z1 = -22, 22
EIXOS = (-13, 13)
RAIO = 4.5                  # a roda (0,56 m)
X_RODA = 8.5                # o pneu de 6,5 a 10,5
Y_BASE = 10                 # o topo do chassi (o piso do operador)
Y_CAPO = 15                 # o topo do capô e da caixa de trás
CAPO = (-21, -6)            # o capô (o para-choque na frente dele)
CAIXA = (9, 21)             # a caixa das baterias atrás

META = {
    "tipo": "TRATOR_DE_BAGAGEM",
    "categoria": "MAQUINA",
    "comprimento": 44,
    "largura": 22,
    "portas": 0,
    "abertura": 0.0,
    "massa": 2.2,
    "eixoFrente": EIXOS[0],
    "eixoTras": EIXOS[1],
    "fundoSemRodas": 3,
    "extras": {"cabine": 0},
    "amassa": True,
}


def corpo(m):
    preto = tr.PRETO
    # o chassi entre as rodas, o para-choque da frente e o engate de trás
    tr.cubo(m, "chassi", (-6, 3, Z0 + 1), (6, Y_BASE, Z1 - 1), preto, {"c": "nada"})
    tr.cubo(m, "para_choque", (-W + 1, 3, Z0), (W - 1, 7, Z0 + 1), "plastico", {"s": "nada"})
    tr.cubo(m, "engate", (-3, 4, Z1 - 1), (3, 8, Z1), preto, {"n": "nada"})
    tr.cubo(m, "pino", (-0.5, 8, Z1 - 0.8), (0.5, 10, Z1 - 0.2), "aco", {"b": "nada"})
    # o capô e a caixa de trás: o miolo e os painéis dos lados (a zona do lado amassa)
    for nome, (za, zb), mat in (("capo", CAPO, "pintura"), ("caixa", CAIXA, "pintura")):
        tr.cubo(m, f"{nome}_miolo", (-W + 1, Y_BASE, za), (W - 1, Y_CAPO, zb), mat, {"b": "nada", "c": "juntas:6"})
        for lado, s, zona in tr.lados():
            xa, xb = sorted((s * W, s * (W - 1)))
            tr.cubo(m, f"{nome}_lado_{lado}", (xa, Y_BASE, za), (xb, Y_CAPO, zb), "pintura", {"o" if s > 0 else "l": "nada"}, zona=zona,
                    uv=f"trator/{nome}_lado")
    # a grade e os faróis na frente do capô (a FOLGA para fora)
    tr.cubo(m, "grade", (-6, 9, CAPO[0] - tr.FOLGA), (6, 14, CAPO[0]), "grade", {"s": "nada"})
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 7, s * 9.5))
        tr.cubo(m, f"farol_{lado}", (xa, 11, CAPO[0] - tr.FOLGA), (xb, 13.5, CAPO[0]), "farol", {"s": "nada"}, uv="trator/farol")
        xa, xb = sorted((s * 6, s * 9))
        tr.cubo(m, f"lanterna_{lado}", (xa, 11, CAIXA[1]), (xb, 13, CAIXA[1] + tr.FOLGA), "lanterna", {"n": "nada"}, uv="trator/lanterna")
    # o piso do operador, o banco, o encosto, a coluna e o volante
    tr.chapa(m, "piso", -W + 1, W - 1, Y_BASE, CAPO[1], CAIXA[0], "chassi", passo=16)
    tr.cubo(m, "banco", (-5, Y_BASE, 2), (5, 13, 8), "banco", {"b": "nada"})
    tr.cubo(m, "encosto", (-5, 13, 7), (5, 20, CAIXA[0] - tr.FOLGA), "banco")
    tr.cubo(m, "coluna", (-0.7, Y_CAPO, -7), (0.7, 19, -5.6), "plastico", {"b": "nada"})
    tr.cubo(m, "volante", (-3, 19, -8), (3, 19.7, -4), "plastico")
    # os para-lamas sobre as rodas (a chapa de 1 px)
    for i, z in enumerate(EIXOS):
        for lado, s, _ in tr.lados():
            xa, xb = sorted((s * 6.2, s * W))
            za, zb = z - RAIO - 1, z + RAIO + 1
            tr.cubo(m, f"para_lama_{lado}{i}", (xa, 2 * RAIO, za), (xb, 2 * RAIO + 0.5, zb), preto, uv="trator/para_lama")


def cabine(m):
    """A cabine (o acessório): os montantes nos cantos do capô e da caixa, o teto, o para-brisa e o vidro de trás."""
    g = "extra_cabine"
    m.grupo(g, (0, Y_CAPO, 0))
    y1 = 33
    za, zb = CAPO[1] - 3, CAIXA[0] + 1
    for k, (sx, z) in enumerate(((-1, za), (1, za), (-1, zb - 1), (1, zb - 1))):
        xa, xb = sorted((sx * (W - 0.5), sx * (W - 1.5)))
        tr.cubo(m, f"montante_{k}", (xa, Y_CAPO, z), (xb, y1, z + 1), tr.PRETO, {"b": "nada", "c": "nada"}, g, uv="trator/montante")
    tr.cubo(m, "teto", (-W, y1, za - 2), (W, y1 + 1, zb + 2), "pintura", {"b": "interior"}, g, zona=None)
    tr.cubo(m, "para_brisa", (-W + 1.5, Y_CAPO + 1, za + 0.5), (W - 1.5, y1 - 1, za + 0.5), "vidro", None, g)
    tr.cubo(m, "vidro_tras", (-W + 1.5, 21, zb - 0.5), (W - 1.5, y1 - 1, zb - 0.5), "vidro", None, g)


def modelo():
    m = tr.gc.Modelo("trator_de_bagagem", lado=256)
    tr.preparar(m, tr.SO_LADOS, vidro=True)
    corpo(m)
    cabine(m)
    sv.rodas(m, X_RODA, EIXOS, RAIO, 4, "trator")
    tr.gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas")
    return m


if __name__ == "__main__":
    print(sv.medir(modelo()))
