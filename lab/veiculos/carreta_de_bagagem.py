# -*- coding: utf-8 -*-
"""A CARRETA DE BAGAGEM (o ajuste do M4A1 de 07/10/2026: o pátio do aeroporto em escala real; antes, um bloco de 1 m): o
carrinho que o trator puxa em fila de 2 a 4. 54 x 26 px (3,4 x 1,6 m com a barra de reboque; o estrado de 2,5 m), o estrado
baixo a 0,6 m em quatro rodas pequenas, a grade da frente e a de trás, os quatro cantos com a armação do toldo por cima (a 1,9
m) e o corrimão baixo dos lados; a barra de reboque na frente (com o olhal, que encaixa no engate do trator ou da carreta da
frente) e o gancho atrás, debaixo do estrado. O chão do modelo é o pé dos pneus; a frente (a barra) em -Z.

Os acessórios (o lugar sorteia): a LONA do teto, as CORTINAS de lona dos dois lados (rasgadas: só uma às vezes) e as MALAS
largadas no estrado (as caixas e as bolsas de cores fixas, sem etiqueta nem marca), em três montes que o lugar sorteia à parte:
na frente, no meio e atrás (as sete combinações: duas carretas da fila raramente ficam iguais; ⛑ 07/10/2026, a revisão do
ajuste do M4A1: as sete malas eram um acessório só, a mesma arrumação em toda carreta).

A cor 1 (Pinturas.daLogistica: o cinza-azulado, o azul, o verde, o amarelo, o vermelho) na armação e nas grades; o estrado de
chapa xadrez. Não amassa (a ferrugem e o que falta são o desgaste). Sem letreiro, sem logotipo.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _trem as tr  # noqa: E402
import _servico as sv  # noqa: E402

W = 13                      # a meia largura (26 px = 1,6 m)
Z0, Z1 = -16, 24            # o estrado (2,5 m)
PONTA = -30                 # a ponta da barra (o olhal)
EIXOS = (-9, 17)
RAIO = 3.5                  # a roda (0,44 m)
X_RODA = 10.5               # o pneu de 9 a 12
Y_ESTRADO = (8, 9.5)        # o estrado (o topo a 0,6 m)
Y_TOLDO = 29.7              # a armação do toldo (1,9 m; a lona, a FOLGA acima dela, fica em 31)

META = {
    "tipo": "CARRETA_DE_BAGAGEM",
    "categoria": "MAQUINA",
    "comprimento": 54,
    "largura": 26,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.4,
    "eixoFrente": EIXOS[0],
    "eixoTras": EIXOS[1],
    "fundoSemRodas": 4,
    "extras": {"cortina_d": 0, "cortina_e": 0, "lona": 0, "malas_frente": 0, "malas_meio": 0, "malas_tras": 0},
    "amassa": False,
}


def modelo():
    m = tr.gc.Modelo("carreta_de_bagagem", lado=256)
    tr.preparar(m, tr.NADA, vidro=False)
    m.amassa = False
    preto = tr.PRETO
    ya, yb = Y_ESTRADO
    # o estrado de chapa xadrez e as duas vigas debaixo dele
    tr.cubo(m, "estrado", (-W, ya, Z0), (W, yb, Z1), "pintura", {"c": "escada"})
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 4, s * 6))
        tr.cubo(m, f"viga_{lado}", (xa, 5, Z0 + 1), (xb, ya, Z1 - 1), preto, {"c": "nada"}, uv="carreta/viga")
    for i, z in enumerate(EIXOS):
        tr.cubo(m, f"eixo_{i}", (-9, 3, z - 0.7), (9, 4.4, z + 0.7), preto, {"l": "nada", "o": "nada"}, uv="carreta/eixo")
        tr.cubo(m, f"apoio_{i}", (-6, 4.4, z - 1), (6, 5, z + 1), preto, {"c": "nada"}, uv="carreta/apoio")
    # a barra de reboque com o olhal, e o gancho de trás
    tr.cubo(m, "barra", (-1, 4, PONTA + 2), (1, 5.5, Z0), preto, {"s": "nada"})
    tr.cubo(m, "olhal", (-2, 3.7, PONTA), (2, 5.8, PONTA + 2), "aco")
    tr.cubo(m, "gancho", (-1.5, 5, Z1 - 3), (1.5, ya, Z1 - tr.FOLGA), "aco", {"c": "nada"})
    # as grades da frente e de trás, os cantos, a armação do toldo e os corrimãos dos lados
    for k, (z, sz) in enumerate(((Z0, 1), (Z1 - 1, -1))):
        for lado, s, _ in tr.lados():
            xa, xb = sorted((s * W, s * (W - 1)))
            tr.cubo(m, f"canto_{k}{lado}", (xa, yb, z), (xb, Y_TOLDO, z + 1), "pintura", {"b": "nada", "c": "nada"}, uv="carreta/canto")
        tr.cubo(m, f"grade_{k}", (-W + 1, yb + 0.5, z + 0.5), (W - 1, 24, z + 0.5), "grade_aco", {"n" if sz > 0 else "s": "nada"}, uv="carreta/grade")
        tr.cubo(m, f"travessa_{k}", (-W + 1, 24, z), (W - 1, 25, z + 1), "pintura", uv="carreta/travessa")
        tr.cubo(m, f"travessa_alta_{k}", (-W, Y_TOLDO, z), (W, Y_TOLDO + 1, z + 1), "pintura", uv="carreta/travessa_alta")
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * W, s * (W - 1)))
        tr.cubo(m, f"longa_{lado}", (xa, Y_TOLDO, Z0 + 1), (xb, Y_TOLDO + 1, Z1 - 1), "pintura", uv="carreta/longa")
        xa2, xb2 = sorted((s * (W - 0.3), s * (W - 0.7)))
        tr.cubo(m, f"corrimao_{lado}", (xa2, 14, Z0 + 1), (xb2, 15, Z1 - 1), "pintura", uv="carreta/corrimao")
    # as lanternas de trás (refletores)
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 9, s * 12))
        tr.cubo(m, f"refletor_{lado}", (xa, 6, Z1 - tr.FOLGA), (xb, ya, Z1), "lanterna", {"n": "nada"}, uv="carreta/refletor")
    # os acessórios: a lona do teto, as cortinas e as malas
    m.grupo("extra_lona", (0, Y_TOLDO + 1, 0))
    tr.chapa(m, "lona", -W - 0.3, W + 0.3, Y_TOLDO + 1 + tr.FOLGA, Z0 - 0.3, Z1 + 0.3, "lona_rasgada", "extra_lona", passo=48)
    for lado, s, _ in tr.lados():
        g = f"extra_cortina_{lado}"
        m.grupo(g, (s * W, Y_TOLDO, 0))
        x = s * (W + tr.FOLGA)
        tr.cubo(m, f"cortina_{lado}", (x, 12, Z0 + 1), (x, Y_TOLDO, Z1 - 1), "lona_rasgada", {"o" if s > 0 else "l": "nada"}, g, uv="carreta/cortina")
    # as malas, em três montes que não se cruzam (o lugar sorteia quais: NoAeroporto.extrasDaCarreta)
    montes = {
        "frente": [((-11, -4), (-14, -6), 6, "cor:2E3440"), ((-3, 5), (-15, -9), 4, "cor:5A2A26"), ((6, 11), (-12, -2), 7, "cor:3A3A36")],
        "meio": [((-10, -2), (2, 9), 5, "cor:44506A"), ((1, 10), (8, 14), 3, "cor:6A5A3E")],
        "tras": [((-11, -6), (14, 22), 8, "cor:262626"), ((3, 11), (16, 22), 5, "cor:7A6E58")],
    }
    k = 0
    for monte, malas in montes.items():
        m.grupo(f"extra_malas_{monte}", (0, yb, 0))
        for (xa, xb), (za, zb), h, cor in malas:
            tr.cubo(m, f"mala_{k}", (xa, yb, za), (xb, yb + h, zb), cor, {"b": "nada"}, f"extra_malas_{monte}")
            k += 1
    sv.rodas(m, X_RODA, EIXOS, RAIO, 3, "carreta")
    tr.gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas")
    return m


if __name__ == "__main__":
    print(sv.medir(modelo()))
