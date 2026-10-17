# -*- coding: utf-8 -*-
"""O MOTOR SOLTO (a atualização de variação, 17/10/2026; o pedido do dono de 16/10/2026: as peças novas, "priorizar textura e reduzir o
tamanho do objeto"; o plano §5.2 C): o motor de carro tirado, no chão da oficina, junto do carro do elevador ou do fosso. A MESMA ARTE do
MOTOR_NO_CAVALETE da decoração (lab/gera_decoracao.py, motor_no_cavalete: é o mesmo motor, sem o cavalete): o bloco de ferro escuro, a
tampa de válvulas de aço cinza, a correia de borracha com a polia cromada, o coletor do lado e o cárter. 9 x 7 x 6 px (0,56 x 0,44 x 0,38
m). Quem o põe é o NaOficina. Proposta do agente; a ajuda está em lab/veiculos/_peca_carro.py."""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

META = {
    "tipo": "PECA_MOTOR",
    "categoria": "PECA",
    "comprimento": 7,
    "largura": 9,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.12,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 0,
    "perfil": [[-4, 4, 6]],
    "amassa": False,
}
# as cores do motor da decoração (lab/gera_texturas_decoracao.py: o ferro escuro, o aço cinza, o cromado, a borracha)
FERRO = "cor:3E3E40"
ACO = "cor:6C6E70"
CROMO = "cor:A6A8AC"


def modelo():
    import _peca as pc
    import _peca_carro as pcc
    import gera_carros as gc
    m = gc.Modelo("peca_motor", lado=64)
    pcc.preparar(m)
    # o cárter (embaixo, o aço cinza) e o bloco de ferro escuro em cima dele
    pc.cubo(m, "carter", (-3.5, 0.0, -2.5), (2.5, 1.5, 2.5), ACO)
    pc.cubo(m, "bloco", (-3.5, 1.5, -3.0), (2.5, 4.5, 3.5), FERRO, {"c": "motor", "b": "nada"})
    # a tampa de válvulas (o aço cinza) em cima do bloco
    pc.cubo(m, "tampa", (-3.0, 4.5, -2.0), (2.0, 6.0, 2.0), ACO, {"b": "nada"})
    # a correia (borracha) e a polia cromada na frente; o coletor do lado
    pc.cubo(m, "correia", (-2.0, 1.5, -3.5), (0.5, 4.0, -3.0), "borracha", {"s": "nada"})
    pc.cubo(m, "polia", (0.75, 2.5, -3.5), (2.0, 3.75, -3.0), CROMO, {"s": "nada"})
    pc.cubo(m, "coletor", (2.5, 2.0, -2.0), (4.5, 4.0, 2.0), FERRO, {"o": "nada"})
    pc.cubo(m, "suporte", (-4.5, 1.0, -1.0), (-3.5, 2.5, 1.0), "aco", {"l": "nada"})
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
