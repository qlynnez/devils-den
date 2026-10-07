# -*- coding: utf-8 -*-
"""A EMPILHADEIRA (M4A1b, o maquinário do pátio: a que carrega e descarrega no galpão de carga): a de 2,5 t, a combustão.
64 x 22 x 36 px com os garfos (4,0 x 1,4 x 2,25 m). O chão do modelo é o pé dos pneus (no chão, como os carros); a frente
(os garfos) em -Z.

O chassi, o contrapeso atrás, o capô do motor com o banco, o painel e o volante; o teto de proteção (os quatro pés e a grade
em cima); a torre (as duas colunas e a travessa) com os cilindros de inclinação; o GARFO (o carro com a grade e os dois
garfos: o grupo "garfo_de_carga", que o jogo sobe pela torre: o "mecanismo" da ficha, de 0 a 24 px; o nome não é "garfo",
que a moto e a bicicleta já usam para o garfo da roda da frente); os pneus maciços (os da frente
maiores). O acessório: o botijão de gás preso atrás do banco.

A cor 1 (amarelo, laranja: Pinturas.maquina) no chassi, no contrapeso e no capô; o resto em preto (a "cor:", que enferruja).
Sem vidro: um PNG de detalhes só. Não amassa (a ferrugem é o desgaste). Sem letreiro, sem logotipo.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _trem as tr  # noqa: E402

W = 11                      # a meia largura
GARFO_SOBE = 24             # até onde o garfo sobe (px)

META = {
    "tipo": "EMPILHADEIRA",
    "categoria": "MAQUINA",
    "comprimento": 64,
    "largura": 22,
    "portas": 0,
    "abertura": 0.0,
    "massa": 3.8,
    "eixoFrente": -13,
    "eixoTras": 12,
    "fundoSemRodas": 3,
    "perfil": [[-42, -26, 2], [-26, 22, 36]],
    "extras": {"botijao": 0.6},
    "amassa": False,
}


def modelo():
    m = tr.gc.Modelo("empilhadeira", lado=256)
    tr.preparar(m, tr.NADA, vidro=False)
    m.amassa = False
    preto = tr.PRETO
    # o corpo
    tr.cubo(m, "chassi", (-W + 1, 3, -19), (W - 1, 13, 12), "pintura", {"b": preto})
    tr.cubo(m, "contrapeso", (-W, 3, 12), (W, 20, 21.6), "pintura", {"b": preto})
    tr.cubo(m, "contrapeso_topo", (-W + 1, 20, 13), (W - 1, 22, 21), "pintura")
    tr.cubo(m, "capo", (-9, 13, 1), (9, 18, 12), "pintura", {"c": "juntas:5"})
    tr.cubo(m, "painel", (-8, 13, -17), (8, 20, -11), "pintura")
    tr.cubo(m, "piso", (-8, 13, -11), (8, 14, 1), preto)
    tr.cubo(m, "banco", (-5, 18, 3), (5, 20, 9), "banco")
    tr.cubo(m, "encosto", (-5, 20, 8), (5, 27, 10), "banco")
    # a coluna da direção sai do painel, a FOLGA antes da face de trás dele (no mesmo plano, as faces brigavam; a coluna
    # anda, sem mudar de tamanho: a caixa de UV do jogo segue o tamanho em px, e o gerador arredonda)
    tr.cubo(m, "coluna_direcao", (-1, 18, -13 - tr.FOLGA), (1, 24, -11 - tr.FOLGA), preto)
    tr.cubo(m, "volante", (-3, 24, -14), (3, 25, -9), "plastico")
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 5, s * 9))
        tr.cubo(m, f"farol_t_{lado}", (xa, 16, 21.6), (xb, 18, 22), "lanterna", uv="empilhadeira/lanterna")
    # o teto de proteção: os quatro pés e a grade
    for k, (sx, z) in enumerate(((-1, -16), (1, -16), (-1, 10), (1, 10))):
        xa, xb = sorted((sx * (W - 1), sx * (W - 2)))
        tr.cubo(m, f"pe_{k}", (xa, 13, z), (xb, 34, z + 1), preto, uv="empilhadeira/pe")
    # a grade fica a FOLGA acima do quadro e dos pés (no plano do topo deles, brigava com eles)
    tr.cubo(m, "teto_protecao", (-W + 1, 34 + tr.FOLGA, -17), (W - 1, 34 + tr.FOLGA, 12), "grade", {"b": "grade"})
    tr.cubo(m, "teto_quadro", (-W + 1, 33, -17), (W - 1, 34, -16), preto)
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 3, s * 6))
        tr.cubo(m, f"farol_{lado}", (xa, 31, -17.5), (xb, 33, -17), "farol", uv="empilhadeira/farol")
    # a torre e os cilindros de inclinação
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 6, s * 8))
        tr.cubo(m, f"torre_{lado}", (xa, 2, -23), (xb, 36, -20), preto, uv="empilhadeira/torre")
        xa, xb = sorted((s * 4, s * 6))
        tr.cubo(m, f"cilindro_{lado}", (xa, 8, -20), (xb, 10, -12), "aco", uv="empilhadeira/cilindro")
    # a travessa da torre entre as duas colunas (passando por elas, as faces de fora brigavam)
    tr.cubo(m, "torre_topo", (-6, 34, -23), (6, 36, -20), preto)
    tr.cubo(m, "torre_corrente", (-1, 4, -22), (1, 34, -21), "aco_escuro")
    # o garfo (sobe pela torre: o grupo "garfo_de_carga"); a lâmina para no pé dela (passando por ele, as faces brigavam)
    g = "garfo_de_carga"
    m.grupo(g, (0, 1, -24))
    tr.cubo(m, "garfo_carro", (-9, 2, -25), (9, 10, -23), preto, None, g)
    tr.cubo(m, "garfo_grade", (-9, 10, -24.5), (9, 18, -24.5), "grade", None, g)
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 4, s * 7))
        tr.cubo(m, f"garfo_{lado}", (xa, 0.5, -42), (xb, 1.5, -26), "aco", None, g, uv="empilhadeira/garfo")
        tr.cubo(m, f"garfo_pe_{lado}", (xa, 0.5, -26), (xb, 11, -25), "aco", None, g, uv="empilhadeira/garfo_pe")
    # os pneus maciços
    m.grupo("rodas", (0, 0, 0))
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * (W - 4), s * W))
        tr.cubo(m, f"roda_f_{lado}", (xa, 0, -18), (xb, 10, -8), "pneu", {"l": "roda", "o": "roda"}, "rodas", uv="empilhadeira/roda_f")
        # o pneu de trás fica a FOLGA para dentro do lado do contrapeso (no mesmo plano, as faces de fora brigavam)
        xa, xb = sorted((s * (W - 3 - tr.FOLGA), s * (W - tr.FOLGA)))
        tr.cubo(m, f"roda_t_{lado}", (xa, 0, 8), (xb, 8, 16), "pneu", {"l": "roda", "o": "roda"}, "rodas", uv="empilhadeira/roda_t")
    # o botijão de gás, deitado atrás do banco
    m.grupo("extra_botijao", (0, 22, 16))
    tr.cubo(m, "botijao", (-6, 22, 13), (6, 27, 18), "cor:B4B6B0", None, "extra_botijao")
    tr.cubo(m, "botijao_valvula", (5, 23.5, 15), (7, 25.5, 16), "aco", None, "extra_botijao")
    tr.gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas", "aros")
    return m


if __name__ == "__main__":
    print(tr.medir(modelo()))
