# -*- coding: utf-8 -*-
"""O CAPÔ AMASSADO (16/10/2026; o pedido do dono de 06/10/2026: "rodas, pneus e peças jogados perto"): o capô que a batida de frente
arrancou (a ficha do carro: a frente amassada de grau pesado), caído na frente dele, de face pintada para cima (o jogo tinge com a cor
do carro e mostra a ferrugem do grau dele), com a dobra da batida: a chapa levantada num vinco atravessado, mais de um lado, e o
canto da frente torto para cima. 26 x 18 px (o capô do hatch tem 26 de largura e ~19 de comprimento), 1 px de chapa; o vinco sobe
2 px. Proposta do agente; a ajuda está em lab/veiculos/_peca_carro.py.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

META = {
    "tipo": "PECA_CAPO",
    "categoria": "PECA",
    "comprimento": 18,
    "largura": 26,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.03,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 0,
    "perfil": [[-9, -2, 1], [-2, 3, 2], [3, 9, 1]],
    "amassa": False,
}


def modelo():
    import _peca as pc
    import _peca_carro as pcc
    import gera_carros as gc
    m = gc.Modelo("peca_capo", lado=128)
    pcc.preparar(m)
    baixo = {"b": "chassi"}
    # a frente do capô (z negativo), com o canto esquerdo torto para cima (o pé dele, a chapa dobrada, embaixo)
    pc.cubo(m, "frente", (-9.0, 0.0, -9.0), (13.0, 1.0, -2.0), "pintura", baixo)
    pc.cubo(m, "canto", (-13.0, 0.5, -9.0), (-9.0, 1.0, -3.0), "pintura", baixo)
    pc.cubo(m, "canto_pe", (-13.0, 0.0, -3.0), (-9.0, 1.0, -2.0), "pintura", baixo)
    # o vinco atravessado: a chapa levantada do lado esquerdo até 2/3 da largura; do outro lado, o resto fica no chão
    pc.cubo(m, "vinco", (-13.0, 0.0, -2.0), (5.0, 2.0, 3.0), "pintura", baixo)
    pc.cubo(m, "vinco_raso", (5.0, 0.0, -2.0), (13.0, 1.0, 3.0), "pintura", baixo)
    # o fundo (perto do para-brisa), reto
    pc.cubo(m, "fundo", (-13.0, 0.0, 3.0), (13.0, 1.0, 9.0), "pintura", baixo)
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
