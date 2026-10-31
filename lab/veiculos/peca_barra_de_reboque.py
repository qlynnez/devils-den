# -*- coding: utf-8 -*-
"""A BARRA DE REBOQUE SOLTA (a decoração parte 3, a onda 2, a frente 2C, 30/10/2026; a lista §3.5, `rebocador_de_avioes`, AE 32: "a barra
solta no pátio (a PECA nova)"): a barra amarela de 4,5 m que ligava o rebocador à roda do nariz, largada no chão junto da posição: o tubo
(72 x 3 px), as duas rodinhas no meio, a cabeça do engate numa ponta e o olhal na outra. O mesmo desenho da barra engatada do
lab/veiculos/rebocador_de_avioes.py. Quem a põe: mods/carros AtendimentoDeSolo. Proposta do agente."""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

META = {
    "tipo": "PECA_BARRA_DE_REBOQUE",
    "categoria": "PECA",
    "comprimento": 80,
    "largura": 8,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.2,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 0,
    "perfil": [[-40, 40, 7]],
    "amassa": False,
}
AMARELO = "cor:C8A23A"


def modelo():
    import _peca as pc
    import gera_carros as gc
    m = gc.Modelo("peca_barra_de_reboque", lado=256)
    pc.preparar(m)
    pc.cubo(m, "tubo", (-1.5, 2, -36), (1.5, 4.5, 36), AMARELO)
    for lado, x0 in (("e", -3.5), ("d", 1.5)):
        pc.cubo(m, f"roda_{lado}", (x0, 0.3, -6.2), (x0 + 2, 4.7, -1.8), "pneu", {"l": "roda", "o": "roda"}, uv="barra/roda")
    pc.cubo(m, "cabeca", (-3, 0.5, -40), (3, 5.5, -36), AMARELO)
    pc.cubo(m, "pino", (-0.75, 5.5, -38.75), (0.75, 7, -37.25), "aco", {"b": "nada"})
    pc.cubo(m, "olhal", (-2.5, 2, 36), (2.5, 4.5, 40), "aco_escuro")
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
