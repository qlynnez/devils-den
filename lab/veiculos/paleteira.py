# -*- coding: utf-8 -*-
"""A PALETEIRA (o ajuste do M4A1 de 07/10/2026; o dono: "as paleteiras e os blocos de pallet [...] a paleteira pode ser
considerada um veículo nesse caso específico, já que estamos tratando de veículos relacionados à logística"): a transpaleteira
manual, na escala de 1 bloco = 1 m. 26 x 9 px (1,6 x 0,56 m); os GARFOS de 1,16 m (18,5 px, da ponta ao encosto do chassi) e 0,16
m cada (2,5 px), a 85 mm do
chão (abaixados), com os roletes nas pontas; atrás, o chassi que liga os garfos, a caixa da bomba hidráulica com o cilindro, as
duas rodas de direção e o TIMÃO de pé (a mola o devolve à vertical quando se solta), com a alça; 1,19 m de altura. O chão do
modelo é o pé das rodas; a frente (as pontas dos garfos) em -Z.

Os acessórios (quem sorteia é o lugar: Paleteiras): o PALLET nos garfos (o de 1,2 x 0,8 m, com as tábuas de baixo, os nove
tocos, as travessas e as tábuas de cima, os garfos passando pelos vãos) e, em cima dele, a carga: as CAIXAS de papelão
(2 camadas, uma faltando em cima) ou os SACOS (2 camadas de 3). O pallet passa 0,8 px da ponta dos garfos (1,2 m em garfos de
1,16) e 1,9 px de cada lado: o acessório só conta na altura (a colisão é a da paleteira e o lugar dá a folga: Paleteiras.caixa).

A cor 1 (Pinturas.daLogistica: o vermelho, o amarelo, o laranja, o azul) no corpo inteiro; as rodas de poliuretano; a alça de
plástico. Não amassa (a ferrugem é o desgaste). Sem letreiro, sem logotipo.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _trem as tr  # noqa: E402
import _servico as sv  # noqa: E402

Z0, Z1 = -14, 12            # a ponta dos garfos e o fundo da caixa da bomba
ENCOSTO = 4.5               # a frente do chassi, onde o pallet encosta: os garfos de 1,16 m (18,5 px) até ela
FORA = 4.5                  # a meia largura (os garfos por fora)
DENTRO = 2.0                # a beira de dentro de cada garfo
Y_GARFO = (0.4, 1.6)        # o garfo abaixado (o topo a 0,1 m)
# o pallet de 1,2 x 0,8 m (19,2 x 12,8 px), o fundo encostado no chassi
PALLET_Z = (ENCOSTO - 0.1 - 19.2, ENCOSTO - 0.1)
PALLET_X = 6.4

META = {
    "tipo": "PALETEIRA",
    "categoria": "MAQUINA",
    "comprimento": 26,
    "largura": 9,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.08,
    "eixoFrente": -12,
    "eixoTras": 10,
    "fundoSemRodas": 0,
    "extras": {"pallet": 0, "caixas": 0, "sacos": 0},
    # o timão é fino (1 px): sozinho, a Pegada não o vê (3 de 16 retas por coluna); a colisão sobe a bomba e o timão juntos
    "perfil": [[-14, 4, 2], [4, 6, 3], [6, 12, 19]],
    "amassa": False,
}


def pallet(m, g, y0=0.0):
    """O pallet (1,2 x 0,8 m, 2,5 px de alto: as tábuas de baixo, os tocos, as travessas e as tábuas de cima), no grupo 'g'."""
    za, zb = PALLET_Z
    xs = ((-PALLET_X, -PALLET_X + 1.4), (-0.7, 0.7), (PALLET_X - 1.4, PALLET_X))
    zs = ((za, za + 2.3), ((za + zb) / 2 - 1.15, (za + zb) / 2 + 1.15), (zb - 2.3, zb))
    for i, (xa, xb) in enumerate(xs):
        tr.cubo(m, f"pallet_base_{i}", (xa, y0, za), (xb, y0 + 0.5, zb), "madeira_de_pallet", None, g, uv="pallet/base")
        for j, (z0, z1) in enumerate(zs):
            tr.cubo(m, f"pallet_toco_{i}{j}", (xa, y0 + 0.5, z0), (xb, y0 + 1.5, z1), "madeira_de_pallet", {"c": "nada", "b": "nada"}, g,
                    uv="pallet/toco")
    for j, (z0, z1) in enumerate(zs):
        tr.cubo(m, f"pallet_travessa_{j}", (-PALLET_X, y0 + 1.5, z0), (PALLET_X, y0 + 2.0, z1), "madeira_de_pallet", None, g,
                uv="pallet/travessa")
    for k in range(5):
        xa = -PALLET_X + k * (2 * PALLET_X - 1.6) / 4
        tr.cubo(m, f"pallet_tabua_{k}", (xa, y0 + 2.0, za), (xa + 1.6, y0 + 2.5, zb), "madeira_de_pallet", {"b": "nada"}, g, uv="pallet/tabua")


def modelo():
    m = tr.gc.Modelo("paleteira", lado=128)
    tr.preparar(m, tr.NADA, vidro=False)
    m.amassa = False
    # os garfos e os roletes das pontas
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * DENTRO, s * FORA))
        tr.cubo(m, f"garfo_{lado}", (xa, Y_GARFO[0], Z0), (xb, Y_GARFO[1], 5), "pintura", {"s": "nada"}, uv="paleteira/garfo")
        xa2, xb2 = sorted((s * (DENTRO + 0.5), s * (FORA - 0.5)))
        tr.cubo(m, f"rolete_{lado}", (xa2, 0, Z0 + 0.5), (xb2, Y_GARFO[0], Z0 + 2.5), "aco_escuro", {"c": "nada"}, uv="paleteira/rolete")
    # o chassi que liga os garfos, a caixa da bomba e o cilindro
    tr.cubo(m, "chassi", (-FORA + tr.FOLGA, 0.8, ENCOSTO), (FORA - tr.FOLGA, 3, 7.5), "pintura", uv="paleteira/chassi")
    tr.cubo(m, "bomba", (-3, 2, 6), (3, 7, Z1), "pintura", {"c": "juntas:3"})
    tr.cubo(m, "cilindro", (-1, 7, 8), (1, 10, 10), "aco", {"b": "nada"})
    # o timão de pé e a alça
    tr.cubo(m, "timao", (-0.5, 10, 8.5), (0.5, 15.3, 9.5), "pintura", {"b": "nada", "c": "nada"})
    tr.cubo(m, "alca_baixo", (-3, 15, 8.7), (3, 15.6, 9.3), "pintura")
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 2.3, s * 3))
        tr.cubo(m, f"alca_{lado}", (xa, 15.6, 8.5), (xb, 18.3, 9.5), "pintura", {"b": "nada", "c": "nada"}, uv="paleteira/alca")
    tr.cubo(m, "alca_cima", (-3.2, 18.3, 8.3), (3.2, 19, 9.7), "plastico")
    # as rodas de direção, debaixo da bomba (sem os aros: a roda é maciça)
    sv.rodas(m, 1.5, (10,), 1.6, 2, "paleteira", aro=False)
    # os acessórios: o pallet nos garfos e a carga em cima dele
    m.grupo("extra_pallet", (0, 0, 0))
    pallet(m, "extra_pallet")
    m.grupo("extra_caixas", (0, 2.5, 0))
    za, zb = PALLET_Z
    zm = (za + zb) / 2
    caixas = [(-PALLET_X, 0, za, zm), (0, PALLET_X, za, zm), (-PALLET_X, 0, zm, zb), (0, PALLET_X, zm, zb)]
    for k, (xa, xb, z0, z1) in enumerate(caixas):
        tr.cubo(m, f"caixa_{k}", (xa + 0.2, 2.5, z0 + 0.2), (xb - 0.2, 7.5, z1 - 0.2), "papelao", None, "extra_caixas", uv="paleteira/caixa")
        if k != 1:
            tr.cubo(m, f"caixa_cima_{k}", (xa + 0.4, 7.5, z0 + 0.4), (xb - 0.4, 12.0, z1 - 0.4), "papelao", None, "extra_caixas",
                    uv="paleteira/caixa_cima")
    m.grupo("extra_sacos", (0, 2.5, 0))
    for camada in range(2):
        y0 = 2.5 + camada * 3.5
        for k in range(3):
            if camada == 1:
                # a camada de cima atravessada (o saco de 2 em 2 ao longo do pallet)
                z0 = za + 0.3 + k * 6.2
                tr.cubo(m, f"saco_cima_{k}", (-PALLET_X + 0.3, y0, z0), (PALLET_X - 0.3, y0 + 3.3, z0 + 5.9), "saco", None, "extra_sacos",
                        uv="paleteira/saco_cima")
            else:
                xa = -PALLET_X + 0.2 + k * 4.2
                tr.cubo(m, f"saco_{k}", (xa, y0, za + 0.2), (xa + 4.0, y0 + 3.5, zb - 0.2), "saco", None, "extra_sacos", uv="paleteira/saco")
    tr.gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas")
    return m


if __name__ == "__main__":
    print(sv.medir(modelo()))
