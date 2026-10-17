# -*- coding: utf-8 -*-
"""AS ENGRENAGENS SOLTAS (a atualização de variação, 17/10/2026; o plano §5.2 C): duas engrenagens de câmbio ou de diferencial e um
eixo, no chão da oficina e junto do caminhão sem rodas (o diferencial aberto): o aço escuro de óleo, os DENTES desenhados na beira com as
pontas claras, o furo do eixo. A grande (⌀ 5) no chão, a média (⌀ 3,5) meio em cima dela; o eixo de aço. Deitadas.
7 x 6 x 2 px. Quem as põe são o NaOficina e o JuntoDosCarros. Proposta do agente; a ajuda está em lab/veiculos/_peca_carro.py."""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

META = {
    "tipo": "PECA_ENGRENAGENS",
    "categoria": "PECA",
    "comprimento": 6,
    "largura": 7,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.02,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 0,
    "perfil": [[-3, 3, 2]],
    "amassa": False,
}


def modelo():
    import _peca as pc
    import _peca_carro as pcc
    import gera_carros as gc
    m = gc.Modelo("peca_engrenagens", lado=64)
    pcc.preparar(m)
    # a grande no chão, a média meio em cima dela (os discos com os dentes: _disco_marcado)
    pcc.disco_deitado(m, "grande", "engrenagem", -1.0, 0.0, 0.0, 2.5, 1.0, "grande", "carro", "aco_escuro")
    pcc.disco_deitado(m, "media", "engrenagem", 0.75, 1.0, -0.5, 1.75, 1.0, "media", "carro", "aco_escuro")
    # o eixo de aço, deitado ao lado
    pc.cubo(m, "eixo", (-3.5, 0.0, 2.75), (3.5, 0.75, 3.5), "aco", {"b": "nada"})
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
