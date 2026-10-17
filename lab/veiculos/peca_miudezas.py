# -*- coding: utf-8 -*-
"""AS MIUDEZAS DA BATIDA (16/10/2026; redesenhadas na atualização de variação, 17/10/2026, o plano §5.2 B: "menos lascas e maiores"):
um quadrado de chão de 12 x 12 px (de 16 x 16) com as LASCAS de vidro de 1 a 1,5 px, cada uma com o pixel de brilho (as das pontas, sempre:
a peça tem 1 bloco, e a colisão de 1 px cobre a coluna) e, pelos acessórios, os CACOS (o vidro estourado), o RETROVISOR arrancado (a capa NA
COR DO CARRO, o jogo tinge; o espelho virado para o lado e o pé quebrado) e a CALOTA cromada (o disco com os furos em volta e o miolo). Quem
sorteia é o JuntoDosCarros. Proposta do agente; a ajuda está em lab/veiculos/_peca_carro.py."""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

META = {
    "tipo": "PECA_MIUDEZAS",
    "categoria": "PECA",
    "comprimento": 12,
    "largura": 12,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.005,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 0,
    "extras": {"cacos": 0.0, "calota": 0.0, "retrovisor": 0.0},
    "perfil": [[-6, 6, 1]],
    "amassa": False,
}

# as lascas de sempre (x0, z0, x1, z1): nas pontas do quadrado
SEMPRE = [(-6.0, -6.0, -4.5, -4.75), (4.5, -6.0, 6.0, -5.0), (4.75, 4.5, 6.0, 6.0), (-2.0, 2.0, -0.5, 3.5), (-6.0, 4.75, -5.0, 6.0)]
# as lascas a mais (o acessório "cacos"): o vidro estourado
CACOS = [(-4.0, -3.5, -2.75, -2.25), (-1.5, -5.0, -0.25, -4.0), (0.5, -3.0, 2.0, -2.0), (2.5, -4.5, 3.5, -3.25), (-5.0, -1.5, -3.75, -0.5),
         (3.5, -1.0, 4.75, 0.25), (1.0, 1.0, 2.25, 2.0), (-3.5, 4.0, -2.25, 5.0)]


def modelo():
    import _peca as pc
    import _peca_carro as pcc
    import gera_carros as gc
    m = gc.Modelo("peca_miudezas", lado=64)
    pcc.preparar(m)
    for i, (x0, z0, x1, z1) in enumerate(SEMPRE):
        alto = 1.0 if i == 3 else 0.5
        pc.cubo(m, f"lasca_{i}", (x0, 0.0, z0), (x1, alto, z1), "lasca", {"b": "nada"})
    m.grupo("extra_cacos", (0, 0, 0))
    for i, (x0, z0, x1, z1) in enumerate(CACOS):
        pc.cubo(m, f"caco_{i}", (x0, 0.0, z0), (x1, 0.5, z1), "lasca", {"b": "nada"}, "extra_cacos")
    # o retrovisor arrancado, deitado: a capa na cor do carro, o espelho virado para o lado e o pé quebrado
    m.grupo("extra_retrovisor", (0, 0, 0))
    pc.cubo(m, "retrovisor_capa", (0.5, 0.0, 1.0), (4.5, 2.0, 3.5), "pintura", {"b": "nada"}, "extra_retrovisor")
    pc.cubo(m, "retrovisor_espelho", (0.75, 0.25, 3.5), (4.25, 1.75, 3.75), "cor:A8B2B4", {"b": "nada"}, "extra_retrovisor")
    pc.cubo(m, "retrovisor_pe", (4.5, 0.0, 1.5), (5.75, 1.0, 2.5), "plastico", {"b": "nada"}, "extra_retrovisor")
    # a calota: o disco cromado com os furos em volta (o _disco_marcado) e o miolo levantado
    m.grupo("extra_calota", (0, 0, 0))
    pcc.disco_deitado(m, "calota", "calota", -3.0, 0.0, -0.5, 2.5, 0.5, "calota", "extra_calota", "cor:B2B2AC")
    pc.cubo(m, "calota_miolo", (-3.75, 0.5, -1.25), (-2.25, 0.75, 0.25), "cor:CECEC8", {"b": "nada"}, "extra_calota")
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
