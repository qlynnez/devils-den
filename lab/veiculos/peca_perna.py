# -*- coding: utf-8 -*-
"""A PERNA DO TREM PRINCIPAL SOLTA (M4A2e2, 08/10/2026): a perna de um jato de corredor único (o jato_medio, o jato regional),
arrancada na saída de pista, na queda ou no avião destroçado: as duas rodas no eixo (as do trem principal: 1,13 m, lab/veiculos/
peca_roda.py), o amortecedor cromado que sai do eixo, o tesourão (o braço da torção) em cima dele, o braço lateral partido e a
cabeça da perna (o munhão, com os pinos onde ela girava na asa). Deitada, a perna fica de lado (rolagem ±90: a face de fora de uma
roda no chão); de pé, nas rodas, a cabeça encosta no chão quando as rodas não têm pneu. 47 x 23 x 18 px. Proposta do agente; as peças e
o desgaste estão em lab/veiculos/_peca.py.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

META = {
    "tipo": "PECA_PERNA",
    "categoria": "PECA",
    "comprimento": 47,
    "largura": 23,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.8,
    "eixoFrente": -14,
    "eixoTras": -14,
    "fundoSemRodas": 3.5,
    "perfil": [[-23, -5, 18], [-5, 17, 14], [17, 24, 12]],
    "amassa": False,
}

ZE = -14.0          # o eixo das rodas
R = 9.0             # o raio do pneu (o do trem principal)
XR = 7.0            # o meio de cada roda, do eixo da perna
CINZA = "cor:6E7072"


def modelo():
    import _peca as pc
    import gera_carros as gc
    m = gc.Modelo("peca_perna", lado=256)
    pc.preparar(m)
    for lado, s in (("e", -1), ("d", 1)):
        pc.roda(m, f"roda_{lado}", s * XR, R, ZE, R, 9.0, "roda")
    # o eixo entre as rodas (as pontas dentro dos aros: a face da ponta "nada")
    pc.cubo(m, "eixo", (-3.25, 8.0, ZE - 1.0), (3.25, 10.0, ZE + 1.0), "aluminio", {"l": "nada", "o": "nada"})
    # o garfo do eixo e o amortecedor cromado, do eixo para trás (a perna deitada)
    pc.cubo(m, "garfo", (-2.0, 6.5, ZE + 1.0), (2.0, 11.5, ZE + 5.0), CINZA, {"n": "nada"})
    pc.cubo(m, "haste", (-1.5, 7.5, ZE + 5.0), (1.5, 10.5, 2.0), "aluminio", {"n": "nada", "s": "nada"})
    pc.cubo(m, "cilindro", (-2.5, 6.5, 2.0), (2.5, 11.5, 17.0), CINZA, {"s": "nada"})
    # o tesourão (o braço da torção) em cima do amortecedor: os dois braços e a junta
    pc.cubo(m, "tesourao_a", (-1.0, 11.5, -6.0), (1.0, 13.0, 1.0), "aluminio", {"b": "nada"})
    pc.cubo(m, "tesourao_b", (-1.0, 11.5, 1.3), (1.0, 14.0, 8.0), "aluminio", {"b": "nada"})
    pc.cubo(m, "junta", (-1.5, 13.0, 0.0), (1.5, 14.0, 1.3), CINZA, {"b": "nada"})
    # o braço lateral partido (o toco, de lado), com a ponta rasgada
    pc.cubo(m, "braco", (2.5, 8.0, 8.0), (6.0, 10.0, 12.0), CINZA, {"o": "nada"})
    pc.cubo(m, "braco_ponta", (6.0, 8.3, 8.4), (8.5, 9.7, 11.0), "aluminio", {"o": "nada"})
    # a cabeça da perna (o munhão) e os pinos, que encostam no chão
    pc.cubo(m, "cabeca", (-5.0, 0.0, 17.0), (5.0, 12.0, 24.0), CINZA)
    for lado, s in (("e", -1), ("d", 1)):
        x0, x1 = sorted((s * 5.0, s * 8.0))
        pc.cubo(m, f"pino_{lado}", (x0, 7.0, 18.5), (x1, 11.0, 22.5), "aluminio", {"l" if s > 0 else "o": "nada"}, uv="perna/pino")
    # os canos do freio, colados no amortecedor (0,3 px por fora)
    pc.cubo(m, "cano", (2.8, 9.0, -6.0), (3.6, 9.8, 16.0), "escape")
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
