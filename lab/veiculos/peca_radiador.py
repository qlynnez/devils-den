# -*- coding: utf-8 -*-
"""O RADIADOR SOLTO (a atualização de variação, 17/10/2026; o plano §5.2 C): o radiador que a batida de frente (a "parede") arrancou, caído
ao lado da frente arrancada: a COLMEIA de alumínio (as aletas claras com o vão escuro, umas amassadas e enferrujadas), as duas caixas de
plástico preto nas pontas, a tampa e os dois tocos de mangueira cortada. Deitado. 14 x 10 x 2 px. Quem o põe é o JuntoDosCarros. Proposta do
agente; a ajuda está em lab/veiculos/_peca_carro.py."""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

META = {
    "tipo": "PECA_RADIADOR",
    "categoria": "PECA",
    "comprimento": 10,
    "largura": 14,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.04,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 0,
    "perfil": [[-5, 5, 2]],
    "amassa": False,
}


def modelo():
    import _peca as pc
    import _peca_carro as pcc
    import gera_carros as gc
    m = gc.Modelo("peca_radiador", lado=64)
    pcc.preparar(m)
    # a colmeia, deitada, e o quadro de aço em volta (a face de cima é a colmeia)
    pc.cubo(m, "colmeia", (-5.0, 0.0, -4.5), (5.0, 1.5, 4.5), "colmeia", {"b": "aco_escuro"})
    # as duas caixas de plástico preto nas pontas, mais altas, e a tampa numa delas
    pc.cubo(m, "caixa_e", (-7.0, 0.0, -4.0), (-5.0, 2.0, 5.0), "cor:2E2F31")
    # a tampa: o anel claro em cima da caixa da direita
    pc.cubo(m, "caixa_d", (5.0, 0.0, -5.0), (7.0, 2.0, 4.0), "cor:2E2F31", {"c": "cor:2E2F31+faixa:A6A8AC:2:4"})
    # os tocos das mangueiras cortadas, no chão, na frente das caixas
    pc.cubo(m, "mangueira_e", (-6.5, 0.0, -5.0), (-5.5, 1.25, -4.0), "borracha", {"b": "nada"})
    pc.cubo(m, "mangueira_d", (5.5, 0.0, 4.0), (6.5, 1.25, 5.0), "borracha", {"b": "nada"})
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
