# -*- coding: utf-8 -*-
"""A família TOCOS (a V2, pacote 2, 20/11/2026): o que sobra do braço que o dano grande arrancou (a volta mudada: o toco novo e o toco).

O fenótipo dá o tamanho pela grossura do braço perdido (1,6 x a grossura + 1 px, de ~2,6 a ~6 px). As 3 variantes (PROPOSTA): o rasgado (as
lascas da pele e a ponta do osso para fora), o achatado com a aba de pele pendurada, e o fechado (a ponta redonda e a rachadura). Sem sangue
(o dono não pede): é a massa preta rasgada.
"""
from criaturas.partes_base import Grupo, Peca, caixa, jitter

FAMILIA = "tocos"
VARIANTES = 3


def _toco(nome, k):
    j = lambda c, a, b: jitter(nome + c, a, b)   # noqa: E731
    if k == 0:
        return Grupo(nome, cubos=[caixa("toco", (0, 0, 0), (3.4, 2.6, 3.4), base=0),
                                  caixa("osso", (0.4, 0, 0.2 * j("o", -1, 1)), (0.7, 1.9, 0.7), base=2.5)])
    if k == 1:
        return Grupo(nome, cubos=[caixa("toco", (0, 0, 0), (3.8, 2.0, 3.0), base=0),
                                  caixa("aba", (2.1, 0, j("z", -0.5, 0.5)), (0.5, 2.8, 2.2), base=-0.6)])
    return Grupo(nome, cubos=[caixa("toco", (0, 0, 0), (3.0, 2.0, 3.0), base=0),
                              caixa("tampa", (j("x", -0.3, 0.3), 0, 0), (2.4, 0.9, 2.4), base=1.9)])


def pecas():
    notas = ("o rasgado, com a ponta do osso", "o achatado, com a aba de pele", "o fechado, com a rachadura")
    return [Peca(f"toco_v{k}", FAMILIA, _toco(f"toco_v{k}", k), nota=notas[k]) for k in range(VARIANTES)]
