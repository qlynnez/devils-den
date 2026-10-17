# -*- coding: utf-8 -*-
"""A FRENTE ARRANCADA (a atualização de variação, 17/10/2026; o pedido do dono de 16/10/2026: o para-choque reconhecível; o plano §5.2 B):
o para-choque da frente do batido pesado, caído com a cara do carro: a capa de 6 px NA COR DO CARRO (o jogo tinge e mostra a ferrugem do
grau dele), a faixa preta de baixo com a entrada de ar, a GRADE no meio e os DOIS FARÓIS (um inteiro, um quebrado), as pontas dobradas para
cima; por baixo, as costas pretas com os três suportes de aço (a de cara no chão, 40%: JuntoDosCarros, mostra elas). Deitada de costas: a
cara para cima. 26 x 8 x 3 px. Quem sorteia é o JuntoDosCarros (no lugar do para-choque da frente do batido pesado). Proposta do agente; a
ajuda está em lab/veiculos/_peca_carro.py."""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

META = {
    "tipo": "PECA_FRENTE_DE_CARRO",
    "categoria": "PECA",
    "comprimento": 8,
    "largura": 26,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.03,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 0,
    "perfil": [[-4, 4, 3]],
    "amassa": False,
}


def modelo():
    import _peca as pc
    import _peca_carro as pcc
    import gera_carros as gc
    m = gc.Modelo("peca_frente_de_carro", lado=128)
    pcc.preparar(m)
    # a capa do para-choque (a cara para cima), as costas pretas embaixo
    pc.cubo(m, "capa", (-13.0, 1.0, -4.0), (13.0, 2.5, 2.0), "pintura", {"b": "cor:2E2F31", "s": "cor:2E2F31"})
    # a faixa preta de baixo com a entrada de ar (a linha mais escura no meio)
    pc.cubo(m, "faixa", (-12.0, 1.0, 2.0), (12.0, 2.0, 4.0), "cor:3A3A3A+faixa:1C1C1C:0:1", {"b": "nada"})
    # a grade e os faróis, em cima da capa; um farol quebrado (o escuro com o caco)
    pc.cubo(m, "grade", (-6.0, 2.5, -3.5), (6.0, 3.0, -0.5), "grade_de_carro", {"b": "nada"})
    pc.cubo(m, "farol_e", (-12.0, 2.5, -3.5), (-7.5, 3.0, -0.75), "farol", {"b": "nada"})
    pc.cubo(m, "farol_d", (7.5, 2.5, -3.5), (12.0, 3.0, -0.75), "cor:3A3C3E+faixa:9AA6A8:1:2", {"b": "nada"})
    # as pontas dobradas para cima
    pc.cubo(m, "ponta_e", (-13.0, 2.5, -4.0), (-12.0, 3.0, -1.5), "pintura", {"b": "nada"})
    pc.cubo(m, "ponta_d", (12.0, 2.5, -4.0), (13.0, 3.0, -1.5), "pintura", {"b": "nada"})
    # os três suportes de aço arrancados, nas costas (no chão)
    for k, x in enumerate((-9.5, -0.75, 8.0)):
        pc.cubo(m, f"suporte_{k}", (x, 0.0, -1.5), (x + 1.5, 1.0, 0.5), "aco", {"c": "nada"})
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
