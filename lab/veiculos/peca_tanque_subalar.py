# -*- coding: utf-8 -*-
"""O TANQUE SUBALAR NO CARRINHO (a decoração parte 3, a onda 2, a frente 2C, 30/10/2026; a lista §3.3, `caca_em_manutencao`, MI 24: "o tanque
no carrinho"): o charuto de 3 m (48 x 10 px) tirado da barriga do caça, deitado no carrinho de 4 rodinhas (o quadro de tubo, os dois berços
forrados, a alça). Na pintura do caça (a cor 1 do sorteio militar; a ferrugem dos carros). Quem o põe: mods/carros NaBase (o hangar do caça).
Proposta do agente."""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

META = {
    "tipo": "PECA_TANQUE_SUBALAR",
    "categoria": "PECA",
    "comprimento": 56,
    "largura": 14,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.2,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 0,
    "perfil": [[-28, 28, 18]],
    "amassa": False,
}


def modelo():
    import _peca as pc
    import _peca_carro as pcc
    import gera_carros as gc
    m = gc.Modelo("peca_tanque_subalar", lado=256)
    pcc.preparar(m)
    tubo = "aco_escuro"
    # o carrinho: o quadro, os dois berços forrados, as rodinhas e a alça
    for lado, x in (("e", -6), ("d", 5)):
        pc.cubo(m, f"quadro_{lado}", (x, 3, -20), (x + 1, 4.5, 20), tubo, None, uv="tanque/quadro")
        for k, z in enumerate((-17, 16)):
            pc.cubo(m, f"roda_{lado}{k}", (x - 0.5, 0, z - 1.5), (x + 1.5, 3, z + 1.5), "pneu", {"l": "roda", "o": "roda"}, uv="tanque/roda")
    for k, z in enumerate((-12, 10)):
        pc.cubo(m, f"berco{k}", (-5, 4.5, z), (5, 7, z + 2), tubo, None, uv="tanque/berco")
    pc.cubo(m, "alca", (-0.5, 4, -27), (0.5, 9, -20), tubo, None)
    # o tanque: o corpo em três degraus (o charuto) e as pontas
    pc.cubo(m, "corpo", (-5, 7, -18), (5, 17, 18), "pintura", None)
    pc.cubo(m, "ponta_f", (-3.5, 8.5, -25), (3.5, 15.5, -18), "pintura", None)
    pc.cubo(m, "bico_f", (-1.5, 10.5, -28), (1.5, 13.5, -25), "pintura", None)
    pc.cubo(m, "ponta_t", (-3.5, 8.5, 18), (3.5, 15.5, 24), "pintura", None)
    pc.cubo(m, "aleta", (-0.5, 15.5, 18), (0.5, 18, 24), "pintura", None)
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
