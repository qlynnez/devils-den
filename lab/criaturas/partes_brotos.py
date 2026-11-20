# -*- coding: utf-8 -*-
"""A família BROTOS (a V2, pacote 2, 20/11/2026): o membro que nasce e cresce (o do genoma, o que nasceu numa volta e o do braço que volta).

O fenótipo dá o tamanho pelo quanto cresceu (0,5 a 7 px: o broto de 100% mede 7). "Ao voltar do atordoamento ela não é a mesma": o broto é a
marca que se vê crescer de volta em volta. As 4 variantes (PROPOSTA): o talo que afina e entorta, o enrolado (cada gomo um subgrupo girado),
o bifurcado e o de bulbo com a ponta fina. A ponta é a última a aparecer: o broto pequeno é só o talo (a escala).
"""
from criaturas.partes_base import Grupo, Peca, caixa, jitter

FAMILIA = "brotos"
VARIANTES = 4


def _broto(nome, k):
    j = lambda c, a, b: jitter(nome + c, a, b)   # noqa: E731
    if k == 0:
        return Grupo(nome, cubos=[caixa("talo", (0, 0, 0), (1.6, 2.4, 1.6), base=0),
                                  caixa("meio", (0.3, 0, j("z", -0.2, 0.2)), (1.2, 2.4, 1.2), base=2.3),
                                  caixa("ponta", (0.7, 0, 0.1), (0.8, 2.2, 0.8), base=4.6)])
    if k == 1:
        g3 = Grupo("gomo_3", origem=(0, 4.4, 0), rotacao=(0, 0, 30.0 * j("c3", 0.8, 1.2)), cubos=[caixa("gomo_3", (0, 0, 0), (0.8, 2.4, 0.8), base=4.4)])
        g2 = Grupo("gomo_2", origem=(0, 2.2, 0), rotacao=(0, 0, 28.0 * j("c2", 0.8, 1.2)), cubos=[caixa("gomo_2", (0, 0, 0), (1.2, 2.4, 1.2), base=2.1)],
                   filhos=[g3])
        return Grupo(nome, cubos=[caixa("talo", (0, 0, 0), (1.6, 2.3, 1.6), base=0)], filhos=[g2])
    if k == 2:
        return Grupo(nome, cubos=[caixa("talo", (0, 0, 0), (1.6, 3.0, 1.6), base=0),
                                  caixa("ponta_1", (-0.55, 0, 0), (0.8, 3.6 * j("p1", 0.85, 1.1), 0.8), base=2.9),
                                  caixa("ponta_2", (0.6, 0, 0.2), (0.7, 2.8 * j("p2", 0.85, 1.1), 0.7), base=2.9)])
    return Grupo(nome, cubos=[caixa("talo", (0, 0, 0), (1.4, 2.0, 1.4), base=0),
                              caixa("bulbo", (j("x", -0.2, 0.2), 0, 0), (2.4, 2.6, 2.4), base=1.9),
                              caixa("ponta", (0.2, 0, 0), (0.6, 2.4, 0.6), base=4.4)])


def pecas():
    notas = ("o talo que afina e entorta", "o enrolado", "o bifurcado", "o de bulbo")
    return [Peca(f"broto_v{k}", FAMILIA, _broto(f"broto_v{k}", k), nota=notas[k]) for k in range(VARIANTES)]
