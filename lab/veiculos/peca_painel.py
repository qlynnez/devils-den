# -*- coding: utf-8 -*-
"""O PAINEL DE CHAPA SOLTO (M4A2e2, 08/10/2026): um pedaço do casco arrancado da fuselagem (a chapa curva do lado, com a fileira de
janelas sem vidro), jogado no chão de boca para baixo (a curva para cima, a pintura por fora: o jogo tinge com a cor do avião), as
pontas rasgadas, as cavernas de alumínio por dentro e o isolamento amarelado. A curva é a da fuselagem de 3,9 m (o raio de 31,5 px
do lab/veiculos/_aviao.py), em degraus de 5 px, cada degrau a 3 px de espessura: a beira toca o chão e o meio fica a 0,75 m. De boca
para baixo (rolagem 0) ou virado (180: balança no meio da curva). 40 x 44 x 12 px. Proposta do agente; as peças e o desgaste estão em
lab/veiculos/_peca.py.
"""
import math
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

META = {
    "tipo": "PECA_PAINEL",
    "categoria": "PECA",
    "comprimento": 40,
    "largura": 44,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.05,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 0,
    "perfil": [[-20, 20, 12]],
    "amassa": False,
}

R = 31.5
BORDAS = (-22.0, -17.0, -12.0, -7.0, -2.5, 2.5, 7.0, 12.0, 17.0, 22.0)
# o rasgo das pontas: quanto cada degrau perde em z na frente e atrás (px; o do meio vai de ponta a ponta)
RASGO = ((3.0, 1.0), (1.0, 4.0), (0.0, 2.0), (2.0, 0.0), (0.0, 0.0), (1.0, 3.0), (4.0, 1.0), (0.0, 2.0), (2.0, 5.0))


def topo(x):
    """A altura da face de fora da chapa em x (a beira, x = ±22, a 3 px do chão)."""
    yc = 3.0 - math.sqrt(R * R - 22.0 * 22.0)
    return yc + math.sqrt(R * R - x * x)


def modelo():
    import _peca as pc
    import gera_carros as gc
    m = gc.Modelo("peca_painel", lado=256)
    pc.preparar(m)
    n = len(BORDAS) - 1
    for i in range(n):
        x0, x1 = BORDAS[i], BORDAS[i + 1]
        dentro = x1 if abs(x1) < abs(x0) else x0
        fora = x0 if abs(x1) < abs(x0) else x1
        if i == n // 2:
            dentro, fora = 0.0, x1
        cima = round(topo(dentro) * 2) / 2
        baixo = round((topo(fora) - 3.0) * 2) / 2
        za, zb = -20.0 + RASGO[i][0], 20.0 - RASGO[i][1]
        marcas = []
        if i == n // 2:
            # a fileira de janelas sem vidro (o escuro), no alto da curva
            marcas = [(-2.0, 2.0, z, z + 5.0, "janela") for z in (-14.0, -6.0, 2.0, 10.0)]
        pc.cubo(m, f"degrau_{i}", (x0, baixo, za), (x1, cima, zb), "pintura", {"b": "isolamento", "n": "aluminio", "s": "aluminio"},
                marcas=marcas)
    # as cavernas de alumínio por dentro (debaixo dos degraus do meio, de um lado ao outro), presas no isolamento
    for k, z in enumerate((-11.0, 0.5, 11.5)):
        for i in range(2, n - 2):
            x0, x1 = BORDAS[i], BORDAS[i + 1]
            fora = x0 if abs(x1) < abs(x0) else x1
            if i == n // 2:
                fora = x1
            baixo = round((topo(fora) - 3.0) * 2) / 2
            pc.cubo(m, f"caverna_{k}{i}", (x0 + 0.2, baixo - 2.0, z), (x1 - 0.2, baixo, z + 1.0), "aluminio", {"c": "nada"}, uv=f"painel/caverna{i}")
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
