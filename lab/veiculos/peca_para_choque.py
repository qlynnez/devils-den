# -*- coding: utf-8 -*-
"""O PARA-CHOQUE TORTO (16/10/2026; o pedido do dono de 06/10/2026: "rodas, pneus e peças jogados perto"): o para-choque que a
batida soltou (a ficha do carro: a frente ou a traseira amassada), caído no chão perto dele, deitado de costas: a barra de plástico
escuro de 28 px (a largura do hatch) dobrada no meio (a metade de trás 1 px para o lado), as quinas viradas e os dois suportes de aço
arrancados em cima. 28 x 4 px, 1 px de barra e 2 com os suportes. Proposta do agente; a ajuda está em lab/veiculos/_peca_carro.py.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

META = {
    "tipo": "PECA_PARA_CHOQUE",
    "categoria": "PECA",
    "comprimento": 28,
    "largura": 4,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.02,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 0,
    "perfil": [[-14, 14, 2]],
    "amassa": False,
}


def modelo():
    import _peca as pc
    import _peca_carro as pcc
    import gera_carros as gc
    m = gc.Modelo("peca_para_choque", lado=128)
    pcc.preparar(m)
    # a barra em duas metades (a dobra no meio): a da frente e a de trás, 1 px para o lado
    pc.cubo(m, "barra_f", (-2.0, 0.0, -14.0), (1.0, 1.0, 1.0), "plastico")
    pc.cubo(m, "barra_t", (-1.0, 0.0, 1.0), (2.0, 1.0, 14.0), "plastico")
    # as quinas viradas e os suportes de aço arrancados, em cima
    pc.cubo(m, "ponta_f", (-2.0, 1.0, -14.0), (-0.5, 1.5, -12.0), "plastico", {"b": "nada"})
    pc.cubo(m, "ponta_t", (0.5, 1.0, 12.0), (2.0, 1.5, 14.0), "plastico", {"b": "nada"})
    pc.cubo(m, "suporte_f", (-1.0, 1.0, -8.0), (0.5, 2.0, -6.0), "aco_escuro", {"b": "nada"})
    pc.cubo(m, "suporte_t", (0.0, 1.0, 6.0), (1.5, 2.0, 8.0), "aco_escuro", {"b": "nada"})
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
