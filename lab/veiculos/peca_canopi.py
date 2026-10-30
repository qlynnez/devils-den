# -*- coding: utf-8 -*-
"""O CANOPI SOLTO DO CAÇA (a decoração parte 3, a onda 2, a frente 2C, 30/10/2026; a lista §3.3, `caca_em_manutencao`, MI 24: "o canopi solto
no chão"): a bolha de vidro de 3 m na armação, tirada do caça e deixada no chão do hangar, de lado, em cima de dois calços de madeira
forrados. O vidro é o do sorteio (inteiro, trincado ou sem: o canopi quebrado). A armação na cor fixa do cinza das aeronaves. Quem o põe:
mods/carros NaBase (o hangar do caça). Proposta do agente."""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

META = {
    "tipo": "PECA_CANOPI",
    "categoria": "PECA",
    "comprimento": 50,
    "largura": 16,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.1,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 0,
    "perfil": [[-25, 25, 12]],
    "amassa": False,
}


def modelo():
    import _peca as pc
    import _trem as tr
    import gera_carros as gc
    m = gc.Modelo("peca_canopi", lado=128)
    tr.preparar(m, tr.NADA, vidro=True)
    m.amassa = False
    # os dois calços de madeira forrados
    for k, z in enumerate((-16, 12)):
        pc.cubo(m, f"calco{k}", (-7, 0, z), (7, 2, z + 4), "madeira", None, uv="canopi/calco")
    # a armação (o trilho de baixo dos dois lados, o arco do meio, a ponta da frente e a de trás)
    frame = "cor:6E747C"
    for lado, x in (("e", -7), ("d", 6)):
        pc.cubo(m, f"trilho_{lado}", (x, 2, -24), (x + 1, 3.5, 24), frame, None, uv="canopi/trilho")
    pc.cubo(m, "arco", (-7, 3.5, -3), (7, 12, -2), frame, None)
    pc.cubo(m, "ponta_f", (-6, 2, -25), (6, 7, -24), frame, None)
    pc.cubo(m, "ponta_t", (-6, 2, 24), (6, 9, 25), frame, None)
    # o vidro: a frente baixa e a bolha
    pc.cubo(m, "vidro_frente", (-6, 3.5, -24), (6, 8, -10), "vidro", None)
    pc.cubo(m, "vidro_bolha_a", (-6, 3.5, -10), (6, 11.5, -3), "vidro", None)
    pc.cubo(m, "vidro_bolha_b", (-6, 3.5, -2), (6, 11, 24), "vidro", None)
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
