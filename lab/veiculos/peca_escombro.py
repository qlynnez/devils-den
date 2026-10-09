# -*- coding: utf-8 -*-
"""O ESCOMBRO DO TETO DO HANGAR (M4A2e2, 08/10/2026): um pedaço do teto do hangar desabado (a chapa ondulada de aço, dobrada no
vinco: a metade no chão e a outra levantada, apoiada na terça de aço que veio junto), por cima e em volta do avião "esmagado" (o plano,
5: no hangar desabado, de 2 a 4 escombros por cima). A chapa ondulada (a pintura: o jogo tinge com o cinza ou o marrom da chapa do
hangar), a terça (a viga em I enferrujada), o pedaço da treliça atravessado embaixo, as chapinhas de emenda e os parafusos. No chão
(rolagem 0) ou virado (180). 64 x 40 x 11 px. Proposta do agente; as peças e o desgaste estão em lab/veiculos/_peca.py.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

META = {
    "tipo": "PECA_ESCOMBRO",
    "categoria": "PECA",
    "comprimento": 64,
    "largura": 40,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.4,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 0,
    # a colisão (não o desenho): 9 px no mínimo (0,55 m: a crítica do M4A2, 5); a metade no chão tem 1,5 a 6 px desenhados, e o
    # escombro deitado em cima da fuselagem (o chão dele fora do bloco inteiro) ficava sem célula nas colunas dela
    "perfil": [[-32, 2, 9], [2, 32, 11]],
    "amassa": False,
}

ACO = "cor:5E4E42"


def modelo():
    import _peca as pc
    import gera_carros as gc
    m = gc.Modelo("peca_escombro", lado=256)
    pc.preparar(m)
    # a chapa ondulada: a metade no chão, o vinco em dois degraus e a metade levantada (as pontas rasgadas: a largura muda)
    pc.cubo(m, "chapa_chao", (-20.0, 0.0, -32.0), (17.0, 1.5, -7.0), "ondulado", {"b": "ondulado"})
    pc.cubo(m, "vinco_1", (-19.0, 1.5, -7.0), (18.0, 3.5, -3.0), "ondulado", {"b": "nada"})
    pc.cubo(m, "vinco_2", (-18.0, 3.5, -3.0), (19.0, 6.0, 0.0), "ondulado", {"b": "nada"})
    pc.cubo(m, "vinco_3", (-17.5, 6.0, 0.0), (19.5, 8.5, 2.0), "ondulado", {"b": "nada"})
    pc.cubo(m, "chapa_alta", (-17.0, 8.5, 2.0), (20.0, 10.0, 30.0), "ondulado", {"b": "ondulado"})
    pc.cubo(m, "aba", (-15.0, 8.5, 30.0), (12.0, 10.0, 32.0), "ondulado")
    # a terça (a viga em I) debaixo da metade levantada, do vinco até a ponta, e o pedaço da treliça atravessado
    pc.cubo(m, "terca_alma", (3.0, 1.0, 2.5), (5.0, 7.5, 28.0), ACO)
    pc.cubo(m, "terca_baixo", (1.5, 0.0, 2.5), (6.5, 1.0, 28.0), ACO)
    pc.cubo(m, "terca_cima", (1.5, 7.5, 2.5), (6.5, 8.5, 28.0), ACO, {"c": "nada"})
    pc.cubo(m, "trelica", (-18.0, 0.0, 18.0), (1.2, 2.0, 21.0), ACO)
    pc.cubo(m, "trelica_ponta", (-19.5, 0.0, 17.5), (-18.0, 2.5, 21.5), ACO, {"l": "nada"})
    # os montantes que seguram a chapa levantada na beira de fora
    for i, z in enumerate((8.0, 22.0)):
        pc.cubo(m, f"montante_{i}", (-15.0, 0.0, z), (-13.0, 8.5, z + 2.0), ACO, {"c": "nada"}, uv="escombro/montante")
    # as chapinhas de emenda e os parafusos por cima (0,3 px acima da chapa)
    for i, (x, z) in enumerate(((-10.0, -20.0), (6.0, -14.0), (-4.0, 12.0), (10.0, 24.0))):
        alto = 1.5 if z < -7 else 10.0
        pc.cubo(m, f"emenda_{i}", (x, alto + 0.3, z), (x + 3.0, alto + 1.0, z + 3.0), ACO, {"b": "nada"}, uv="escombro/emenda")
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
