# -*- coding: utf-8 -*-
"""A FILEIRA DE 3 POLTRONAS SOLTA (M4A2e2, 08/10/2026): a fileira da cabine (o banco de 3 lugares, 1,5 m de largura), arrancada do
trilho do piso e jogada para fora do avião partido ou destroçado: os três assentos e os três encostos (o tecido, que o jogo tinge com
a cor da ficha: o azul, o cinza, o vermelho desbotados), os quatro braços (o plástico), o pé de alumínio de cada lado (as duas pernas
e o trilho de baixo) e a viga debaixo dos assentos. As poltronas correm em z (24 px: 1,5 m) e olham para -x; a fileira de pé
(rolagem 0), deitada de costas (rolagem +90), de cara no chão (-90) ou de pernas para o ar (180). 24 x 12 x 18 px. Proposta do
agente; as peças e o desgaste estão em lab/veiculos/_peca.py.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

META = {
    "tipo": "PECA_POLTRONAS",
    "categoria": "PECA",
    "comprimento": 24,
    "largura": 12,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.06,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 0,
    "perfil": [[-12, 12, 18]],
    "amassa": False,
}

BRACOS = (-12.0, -4.5, 3.5, 11.0)        # a beira de cada braço (1 px)
ASSENTOS = ((-10.7, -4.8), (-3.2, 3.2), (4.8, 10.7))


def modelo():
    import _peca as pc
    import gera_carros as gc
    m = gc.Modelo("peca_poltronas", lado=128)
    pc.preparar(m)
    # o pé de cada lado: o trilho de baixo e as duas pernas (em cima do trilho)
    for i, zp in enumerate((-8.5, 7.5)):
        pc.cubo(m, f"trilho_{i}", (-6.0, 0.0, zp), (3.0, 1.0, zp + 1.0), "aluminio", uv="poltrona/trilho")
        pc.cubo(m, f"perna_f{i}", (-5.0, 1.0, zp), (-4.0, 5.0, zp + 1.0), "aluminio", {"b": "nada", "c": "nada"}, uv="poltrona/perna")
        pc.cubo(m, f"perna_t{i}", (1.0, 1.0, zp), (2.0, 5.0, zp + 1.0), "aluminio", {"b": "nada", "c": "nada"}, uv="poltrona/perna")
    # a viga debaixo dos assentos, de uma ponta à outra
    pc.cubo(m, "viga", (-5.0, 5.0, -11.5), (2.0, 5.8, 11.5), "aluminio")
    for i, (z0, z1) in enumerate(ASSENTOS):
        # o assento e o encosto (o tecido: a pintura, que o jogo tinge)
        pc.cubo(m, f"assento_{i}", (-6.0, 5.8, z0), (2.6, 8.0, z1), "pintura", {"b": "nada"}, uv=f"poltrona/assento{0 if i != 1 else 1}")
        pc.cubo(m, f"encosto_{i}", (3.0, 6.0, z0), (6.0, 18.0, z1), "pintura", None, uv=f"poltrona/encosto{0 if i != 1 else 1}")
    # os braços (o plástico) e o poste de cada um, em cima da viga
    for i, z0 in enumerate(BRACOS):
        pc.cubo(m, f"braco_{i}", (-4.5, 9.5, z0), (3.0, 10.5, z0 + 1.0), "plastico", uv="poltrona/braco")
        pc.cubo(m, f"poste_{i}", (-1.5, 5.8, z0 + 0.1), (-0.5, 9.5, z0 + 0.9), "plastico", {"b": "nada", "c": "nada"}, uv="poltrona/poste")
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
