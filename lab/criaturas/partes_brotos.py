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
        return Grupo(nome, cubos=[caixa("talo", (0, 0, 0), (1.6, 3.6, 1.6), base=0),
                                  caixa("ponta", (0.5, 0, j("z", -0.2, 0.2)), (0.9, 3.5, 0.9), base=3.5)])
    if k == 1:
        g2 = Grupo("gomo", origem=(0, 3.3, 0), rotacao=(0, 0, 42.0 * j("c2", 0.8, 1.2)), cubos=[caixa("gomo", (0, 0, 0), (1.0, 3.6, 1.0), base=3.2)])
        return Grupo(nome, cubos=[caixa("talo", (0, 0, 0), (1.6, 3.4, 1.6), base=0)], filhos=[g2])
    if k == 2:
        return Grupo(nome, cubos=[caixa("talo", (0, 0, 0), (1.6, 3.0, 1.6), base=0),
                                  caixa("pontas", (0, 0, 0), (2.2, 3.6 * j("p1", 0.85, 1.1), 0.7), base=2.9)])
    return Grupo(nome, cubos=[caixa("bulbo", (j("x", -0.2, 0.2), 0, 0), (2.4, 3.2, 2.4), base=0),
                              caixa("ponta", (0.2, 0, 0), (0.6, 3.8, 0.6), base=3.1)])


def pecas():
    notas = ("o talo que afina e entorta", "o enrolado", "o bifurcado", "o de bulbo")
    return [Peca(f"broto_v{k}", FAMILIA, _broto(f"broto_v{k}", k), nota=notas[k]) for k in range(VARIANTES)]
