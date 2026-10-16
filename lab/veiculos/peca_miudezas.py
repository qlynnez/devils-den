# -*- coding: utf-8 -*-
"""AS MIUDEZAS DO CARRO BATIDO (16/10/2026; o pedido do dono de 06/10/2026: "rodas, pneus e peças jogados perto"): o que fica no
chão em volta do carro batido, num quadrado de 1 bloco: sempre umas lascas de vidro; e, pelos acessórios (quem sorteia é o lugar, o
JuntoDosCarros), os CACOS espalhados (o vidro que estourou: a ficha do carro sem vidro), o RETROVISOR arrancado (o lado amassado) e a
CALOTA (o carro só com os aros). O vidro no chão é opaco (o cinza esverdeado do vidro de carro), em lascas de 0,5 px. Proposta do
agente; a ajuda está em lab/veiculos/_peca_carro.py.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

META = {
    "tipo": "PECA_MIUDEZAS",
    "categoria": "PECA",
    "comprimento": 16,
    "largura": 16,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.005,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 0,
    "extras": {"cacos": 0.0, "calota": 0.0, "retrovisor": 0.0},
    "perfil": [[-8, 8, 1]],
    "amassa": False,
}

# as lascas de sempre (x0, z0, x1, z1): nas pontas do quadrado, para a peça ter 1 bloco (a colisão de 1 px cobre a coluna)
SEMPRE = [(-8.0, -6.5, -6.5, -5.0), (6.0, -8.0, 8.0, -7.0), (5.5, 6.5, 6.5, 8.0), (-3.0, 3.0, -1.5, 4.0), (-7.0, 6.0, -6.0, 7.5)]
# as lascas a mais (o acessório "cacos"): o vidro estourado
CACOS = [(-5.0, -4.0, -3.5, -3.0), (-2.5, -6.0, -1.5, -4.5), (0.0, -3.5, 1.5, -2.5), (2.0, -5.5, 3.0, -4.0), (-6.0, -1.5, -4.5, -0.5),
         (-1.0, -1.0, 0.0, 0.5), (3.5, -2.0, 5.0, -1.0), (-4.0, 1.0, -2.5, 2.0), (1.0, 1.5, 2.0, 2.5), (4.0, 0.5, 5.0, 2.0),
         (-1.5, 4.5, 0.0, 5.5), (2.5, 4.0, 3.5, 5.0)]


def modelo():
    import _peca as pc
    import _peca_carro as pcc
    import gera_carros as gc
    m = gc.Modelo("peca_miudezas", lado=64)
    pcc.preparar(m)
    for i, (x0, z0, x1, z1) in enumerate(SEMPRE):
        alto = 1.0 if i == 3 else 0.5
        pc.cubo(m, f"lasca_{i}", (x0, 0.0, z0), (x1, alto, z1), pcc.VIDRO_NO_CHAO, {"b": "nada"})
    m.grupo("extra_cacos", (0, 0, 0))
    for i, (x0, z0, x1, z1) in enumerate(CACOS):
        pc.cubo(m, f"caco_{i}", (x0, 0.0, z0), (x1, 0.5, z1), pcc.VIDRO_NO_CHAO, {"b": "nada"}, "extra_cacos")
    # o retrovisor arrancado, deitado: a capa de plástico, o espelho virado para o lado e o pé quebrado
    m.grupo("extra_retrovisor", (0, 0, 0))
    pc.cubo(m, "retrovisor_capa", (1.0, 0.0, 2.0), (5.0, 2.0, 4.5), "plastico", {"b": "nada"}, "extra_retrovisor")
    pc.cubo(m, "retrovisor_espelho", (1.25, 0.25, 4.5), (4.75, 1.75, 4.75), "cor:8E9A9C", {"b": "nada"}, "extra_retrovisor")
    pc.cubo(m, "retrovisor_pe", (5.0, 0.0, 2.5), (6.5, 1.0, 3.5), "plastico", {"b": "nada"}, "extra_retrovisor")
    # a calota: o disco de chapa em cruz (quase redondo), com o miolo levantado
    m.grupo("extra_calota", (0, 0, 0))
    pc.cubo(m, "calota_a", (-7.0, 0.0, -2.5), (-1.0, 0.5, 1.5), pcc.CALOTA, {"b": "nada"}, "extra_calota")
    pc.cubo(m, "calota_b", (-6.0, 0.0, -3.5), (-2.0, 0.5, -2.5), pcc.CALOTA, {"b": "nada"}, "extra_calota")
    pc.cubo(m, "calota_c", (-6.0, 0.0, 1.5), (-2.0, 0.5, 2.5), pcc.CALOTA, {"b": "nada"}, "extra_calota")
    pc.cubo(m, "calota_miolo", (-5.0, 0.5, -1.5), (-3.0, 1.0, 0.5), pcc.CALOTA, {"b": "nada"}, "extra_calota")
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
