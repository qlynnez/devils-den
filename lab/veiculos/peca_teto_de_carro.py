# -*- coding: utf-8 -*-
"""O TETO CORTADO DO CARRO (a decoração parte 3, a onda 2, a frente 2C, 30/10/2026; a lista §3.2, `carro_do_teto_cortado`, EM 39: "o teto
inteiro jogado virado ao lado"): a chapa do teto que o desencarcerador tirou, 2,5 x 1,5 blocos (26 x 30 px... a de um hatch ou de um sedã),
com os TOCOS das seis colunas cortadas por baixo (o aço vivo na ponta) e o FORRO por dentro. De face para cima, ele fica em pé nos tocos; o
lugar o vira (a rolagem 180: os tocos para o alto, o forro à mostra) em metade das vezes. Na COR DO CARRO e na ferrugem dele (a pintura dos
carros, lab/veiculos/_peca_carro.py). Quem o põe: mods/carros Resgates. Proposta do agente."""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

META = {
    "tipo": "PECA_TETO_DE_CARRO",
    "categoria": "PECA",
    "comprimento": 30,
    "largura": 26,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.05,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 0,
    "perfil": [[-15, 15, 4]],
    "amassa": False,
}


def modelo():
    import _peca as pc
    import _peca_carro as pcc
    import gera_carros as gc
    m = gc.Modelo("peca_teto_de_carro", lado=128)
    pcc.preparar(m)
    # a chapa do teto (a pintura em cima, o forro embaixo), com a calha amassada de um lado
    pc.cubo(m, "chapa", (-13, 3, -15), (13, 4, 15), "pintura", {"b": "forro"})
    pc.cubo(m, "calha_e", (-13, 2.5, -15), (-12, 3, 15), "pintura", {"c": "nada"})
    pc.cubo(m, "calha_d", (12, 2.5, -15), (13, 3, 15), "pintura", {"c": "nada"})
    # os tocos das colunas (a, b e c de cada lado), cortados rente: a ponta de aço vivo embaixo
    for k, z in enumerate((-14, -1, 12)):
        for lado, x in (("e", -12.5), ("d", 11)):
            pc.cubo(m, f"toco_{lado}{k}", (x, 0.6, z), (x + 1.5, 2.5, z + 2), "pintura", {"c": "nada", "b": "aco"}, uv="teto/toco")
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
