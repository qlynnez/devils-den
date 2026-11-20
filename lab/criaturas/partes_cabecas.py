# -*- coding: utf-8 -*-
"""A família CABEÇAS (a V2, pacote 2, 20/11/2026): a 2ª cabeça, ATROFIADA, que nasce no alto do peito (3% das criaturas: a Q30).

O fenótipo dá o tamanho (3,3 a 4,5 px) e o giro em volta da normal (-120 a 120°). As 3 variantes (PROPOSTA): a do crânio com a
mandíbula caída (um subgrupo girado), a derretida em dois lobos, e a de focinho com os dentes (FINO). Ela cresce para fora do peito: o topo do
crânio é a ponta da peça.
"""
from criaturas.partes_base import Grupo, Peca, caixa, jitter

FAMILIA = "cabecas"
VARIANTES = 3


def _atrofiada(nome, k):
    j = lambda c, a, b: jitter(nome + c, a, b)   # noqa: E731
    if k == 0:
        cranio = caixa("cranio", (0, 0, 0), (3.8, 3.4, 4.0), base=0.3)
        testa = caixa("testa", (0, 0, -1.7), (4.0, 0.8, 1.2), base=2.6)
        queixo = Grupo("queixo", origem=(0, 0.8, -1.6), rotacao=(-25.0 * j("q", 0.8, 1.3), 0, 0),
                       cubos=[caixa("queixo", (0, 0, -2.4), (2.6, 0.8, 2.4), base=0.4)])
        return Grupo(nome, cubos=[cranio, testa], filhos=[queixo])
    if k == 1:
        return Grupo(nome, cubos=[caixa("lobo_1", (-0.8, 0, 0), (3.2, 3.0, 3.4), base=0),
                                  caixa("lobo_2", (1.3, 0, 0.3), (2.4, 2.6 * j("l2", 0.9, 1.2), 2.8), base=0.8),
                                  caixa("fino_fenda", (-0.6, 0, -1.8), (1.6, 0.4, 0.5), base=1.2)])
    return Grupo(nome, cubos=[caixa("cranio", (0, 0, 0.4), (3.0, 2.8, 3.0), base=0),
                              caixa("focinho", (j("fx", -0.3, 0.3), 0, -1.9), (2.0, 1.6, 2.2), base=0.6),
                              caixa("fino_dente_1", (-0.6, 0, -2.7), (0.4, 0.6, 0.4), base=0.1),
                              caixa("fino_dente_2", (0.1, 0, -2.8), (0.4, 0.7, 0.4), base=0.0),
                              caixa("fino_dente_3", (0.7, 0, -2.6), (0.4, 0.5, 0.4), base=0.1)])


def pecas():
    notas = ("o crânio com a mandíbula caída", "a derretida em dois lobos", "a de focinho com os dentes")
    return [Peca(f"cabeca_atrofiada_v{k}", FAMILIA, _atrofiada(f"cabeca_atrofiada_v{k}", k), nota=notas[k]) for k in range(VARIANTES)]
