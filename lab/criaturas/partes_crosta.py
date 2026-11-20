# -*- coding: utf-8 -*-
"""A família CROSTA (a V2, pacote 2, 20/11/2026): as placas secas que o fogo deixa (a volta mudada: a crosta de 100 dá 10 placas, cada uma
sempre no mesmo lugar).

O fenótipo dá a peça do gene (`placa_0` a `placa_2`) e o tamanho (2 a 5 px). As placas são baixas (a pele que secou e rachou, colada no
corpo): o desenho mostra a borda levantada e as lascas. Cada peça tem 2 variantes (PROPOSTA): a 0 com a borda levantada, a 1 com as
lascas sobrepostas e a 2 rachada em três; a variante muda a proporção e o lugar da borda.
"""
from criaturas.partes_base import Grupo, Peca, caixa, jitter

FAMILIA = "crosta"
VARIANTES = 2


def _placa(nome, p):
    j = lambda c, a, b: jitter(nome + c, a, b)   # noqa: E731
    if p == 0:
        return Grupo(nome, cubos=[caixa("placa", (0, 0, 0), (4.8 * j("w", 0.85, 1.05), 0.6, 3.8 * j("d", 0.85, 1.05)), base=0),
                                  caixa("borda", (j("bx", -1.2, 1.2), 0, j("bz", -1.0, 1.0)), (2.6, 0.9, 1.8), base=0.4)])
    if p == 1:
        return Grupo(nome, cubos=[caixa("lasca_1", (-0.4, 0, 0), (3.6, 0.5, 2.8), base=0),
                                  caixa("lasca_2", (0.8 * j("x", 0.6, 1.4), 0, 0.7), (3.0, 0.7, 2.6), base=0.35)])
    return Grupo(nome, cubos=[caixa("caco_1", (-1.3, 0, -0.4), (2.0, 0.6, 2.2), base=0),
                              caixa("caco_2", (1.0, 0, -0.9), (1.8, 0.7 * j("c2", 0.8, 1.3), 1.6), base=0.05),
                              caixa("caco_3", (0.4, 0, 1.3), (2.2, 0.5, 1.6), base=0.1)])


def pecas():
    notas = ("a placa com a borda levantada", "as lascas sobrepostas", "rachada em três")
    saida = []
    for p in range(3):
        for k in range(VARIANTES):
            nome = f"placa_{p}_v{k}"
            saida.append(Peca(nome, FAMILIA, _placa(nome, p), nota=f"{notas[p]}, a variante {k}"))
    return saida
