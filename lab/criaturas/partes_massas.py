# -*- coding: utf-8 -*-
"""A família MASSAS (a V2, pacote 2, 20/11/2026): a metade de baixo da ARRASTADA (o plano sem pernas, 17%): a massa que ela arrasta.

O fenótipo põe a `massa_arrastada` nas costas do quadril, para trás, com o tamanho 9 x a massa (~6,8 a ~12,2 px). A peça sai da normal de
trás (o +Y do Blockbench vai para trás da criatura): os gomos diminuem para a ponta e caem para o chão. As 3 variantes (PROPOSTA): a cauda de
gomos, a bolsa caída (um saco largo) e a torta, com um gomo de lado.
"""
from criaturas.partes_base import Grupo, Peca, caixa, jitter

FAMILIA = "massas"
VARIANTES = 3


def _massa(nome, k):
    j = lambda c, a, b: jitter(nome + c, a, b)   # noqa: E731
    if k == 0:
        return Grupo(nome, cubos=[caixa("gomo_1", (0, 0, 0.6), (8.6, 4.4, 7.4), base=0),
                                  caixa("gomo_2", (j("x2", -0.6, 0.6), 0, 1.4), (7.0, 3.6, 5.6), base=4.2),
                                  caixa("gomo_3", (j("x3", -0.8, 0.8), 0, 2.0), (5.0, 3.0, 4.2), base=7.6),
                                  caixa("gomo_4", (j("x4", -1.0, 1.0), 0, 2.4), (3.2, 2.0, 3.0), base=10.4)])
    if k == 1:
        return Grupo(nome, cubos=[caixa("bolsa", (0, 0, 1.2), (10.0, 6.0, 8.4), base=0),
                                  caixa("fundo", (0, 0, 2.6), (8.0, 3.4, 5.2), base=5.6),
                                  caixa("dobra", (j("x", -2.0, 2.0), 0, -1.0), (4.0, 1.4, 3.0), base=1.0)])
    lado = 1 if j("lado", 0, 1) > 0.5 else -1
    return Grupo(nome, cubos=[caixa("gomo_1", (0, 0, 0.6), (8.0, 4.6, 7.0), base=0),
                              caixa("gomo_2", (lado * 1.4, 0, 1.6), (6.4, 3.8, 5.2), base=4.4),
                              caixa("lado", (-lado * 4.6, 0, 0.8), (3.4, 3.2, 4.4), base=0.8),
                              caixa("ponta", (lado * 2.4, 0, 2.6), (3.6, 2.6, 3.2), base=8.0)])


def pecas():
    notas = ("a cauda de gomos", "a bolsa caída", "a torta, com um gomo de lado")
    return [Peca(f"massa_arrastada_v{k}", FAMILIA, _massa(f"massa_arrastada_v{k}", k), nota=notas[k]) for k in range(VARIANTES)]
