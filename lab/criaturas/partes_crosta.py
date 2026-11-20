# -*- coding: utf-8 -*-
"""A família CROSTA (a V2, pacote 2, 20/11/2026): as placas secas que o fogo deixa (a volta mudada: a crosta de 100 dá 10 placas, cada uma
sempre no mesmo lugar).

O fenótipo dá a peça do gene (`placa_0` a `placa_2`) e o tamanho (2 a 5 px). As placas são baixas (a pele que secou e rachou, colada no
corpo): uma caixa só (o orçamento do desenho de perto), a larga, a estreita e alta (a borda levantada) e a quadrada; 2 variantes de cada,
a proporção muda (PROPOSTA).
"""
from criaturas.partes_base import Grupo, Peca, caixa, jitter

FAMILIA = "crosta"
VARIANTES = 2


def _placa(nome, p):
    j = lambda c, a, b: jitter(nome + c, a, b)   # noqa: E731
    medidas = ((4.8 * j("w", 0.85, 1.05), 0.6, 3.8 * j("d", 0.85, 1.05)), (4.2, 0.9 * j("h", 0.8, 1.2), 1.6),
               (3.0, 0.7, 3.0 * j("q", 0.9, 1.1)))[p]
    return Grupo(nome, cubos=[caixa("placa", (0, 0, 0), medidas, base=0)])


def pecas():
    notas = ("a larga", "a estreita e alta", "a quadrada")
    saida = []
    for p in range(3):
        for k in range(VARIANTES):
            nome = f"placa_{p}_v{k}"
            saida.append(Peca(nome, FAMILIA, _placa(nome, p), nota=f"{notas[p]}, a variante {k}"))
    return saida
