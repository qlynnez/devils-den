# -*- coding: utf-8 -*-
"""O TRUQUE DE 4 RODAS SOLTO (M4A2e2, 08/10/2026): o trem principal de um widebody (o jato_largo), arrancado: a viga do truque com
os dois eixos e as quatro rodas (1,25 m: 20 px; 0,56 m de largura), o toco do amortecedor partido em pé no meio da viga, as bielas
do freio e o atuador da inclinação do truque. De pé nas rodas (rolagem 0) ou tombado de lado (rolagem ±90). 44 x 25 x 30 px.
Proposta do agente; as peças e o desgaste estão em lab/veiculos/_peca.py.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

META = {
    "tipo": "PECA_PERNA_LARGA",
    "categoria": "PECA",
    "comprimento": 44,
    "largura": 25,
    "portas": 0,
    "abertura": 0.0,
    "massa": 1.6,
    "eixoFrente": -12,
    "eixoTras": 12,
    "fundoSemRodas": 4,
    "perfil": [[-22, -3, 20], [-3, 3, 30], [3, 22, 20]],
    "amassa": False,
}

R = 10.0            # o raio do pneu (1,25 m)
XR = 8.0            # o meio de cada roda, do eixo da viga
EIXOS = (-12.0, 12.0)
CINZA = "cor:6A6C6E"


def modelo():
    import _peca as pc
    import gera_carros as gc
    m = gc.Modelo("peca_perna_larga", lado=256)
    pc.preparar(m)
    for i, ze in enumerate(EIXOS):
        for lado, s in (("e", -1), ("d", 1)):
            pc.roda(m, f"roda_{i}{lado}", s * XR, R, ze, R, 9.0, "roda")
        pc.cubo(m, f"eixo_{i}", (-4.25, 9.0, ze - 1.0), (4.25, 11.0, ze + 1.0), "aluminio", {"l": "nada", "o": "nada"}, uv="truque/eixo")
    # a viga do truque, de um eixo ao outro (por cima dos eixos, entre as rodas)
    pc.cubo(m, "viga", (-2.5, 11.0, EIXOS[0] - 2.0), (2.5, 14.0, EIXOS[1] + 2.0), CINZA)
    # o toco do amortecedor, em pé no meio da viga, e o rasgo da ponta (o metal à mostra)
    pc.cubo(m, "toco", (-2.0, 14.0, -2.0), (2.0, 27.0, 2.0), "aluminio", {"b": "nada"})
    pc.cubo(m, "toco_ponta", (-1.6, 27.0, -1.6), (1.6, 30.0, 1.4), CINZA, {"b": "nada"})
    pc.cubo(m, "colar", (-2.8, 14.0, -2.8), (2.8, 16.0, 2.8), CINZA, {"b": "nada", "c": "nada"})
    # o atuador da inclinação (do toco à ponta de trás da viga) e as bielas do freio dos dois lados
    pc.cubo(m, "atuador", (-0.8, 14.0, 2.8), (0.8, 15.6, 11.0), "aluminio", {"b": "nada"})
    for lado, s in (("e", -1), ("d", 1)):
        x0, x1 = sorted((s * 2.5, s * 3.3))
        pc.cubo(m, f"biela_{lado}", (x0, 11.5, -9.0), (x1, 12.5, 9.5), "escape", {"l" if s < 0 else "o": "nada"}, uv="truque/biela")
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
