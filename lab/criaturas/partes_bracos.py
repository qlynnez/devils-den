# -*- coding: utf-8 -*-
"""A família BRAÇOS (a V2, pacote 2, 20/11/2026): as peças dos braços que a cadeia do trailer não serve (99,4% das criaturas têm ao menos um).

O braço novo é montado pela `MontagemDoFenotipo` com os MESMOS nomes que a V3 acha (`braco_<encaixe>_<n>` e `mao_<encaixe>`): cada segmento é
uma CAIXA do comprimento e da grossura do fenótipo (o `porCaixa`, a medida exata); estas peças são o que a caixa não dá. Ao contrário das
outras famílias, as peças do braço PENDEM (crescem para o -Y do Blockbench, o +y do modelo: o braço pendurado é o repouso do fenótipo):
- `no_v<k>`: o NÓ da junta, centrado no pivô do segmento (a escala é a grossura x 1,3 a 1,7): o calombo, o nó duplo e o anel;
- `espora_v<k>`: a ESPORA de osso que sai de um segmento (de pé na normal, como as partes do tronco): a reta e a curva;
- `palma_v<k>`: a PALMA (desenhada na grossura 1; a escala é a grossura da mão): a chata com os nós dos dedos, a em concha e a ossuda;
- `garra_v<k>`: a GARRA na ponta do dedo (as mãos com unha: o gene), FINO: a reta e a em gancho.
Os dedos são caixas FINO (o `porCaixa`: o comprimento do gene). Tudo PROPOSTA.
"""
from criaturas.partes_base import Grupo, Peca, caixa, jitter

FAMILIA = "bracos"


def _no(nome, k):
    j = lambda c, a, b: jitter(nome + c, a, b)   # noqa: E731
    if k == 0:
        return Grupo(nome, cubos=[caixa("no", (0, -0.1, 0), (1.5, 1.3, 1.4)), caixa("calo", (0.5, 0.2, -0.3), (0.8, 0.8, 0.9))])
    if k == 1:
        return Grupo(nome, cubos=[caixa("no_1", (-0.2, 0.25, 0), (1.4, 0.9, 1.3)),
                                  caixa("no_2", (0.25, -0.55, j("z", -0.2, 0.2)), (1.3, 0.8, 1.4))])
    return Grupo(nome, cubos=[caixa("anel", (0, 0, 0), (1.8, 0.6, 1.8)), caixa("nub", (-0.7, -0.5, 0.5), (0.6, 0.7, 0.6))])


def _espora(nome, k):
    return Grupo(nome, cubos=[caixa("base", (0, 0, 0), (0.7, 1.1, 0.7), base=0),
                              caixa("ponta", (0.0 if k == 0 else 0.3, 0, 0.0 if k == 0 else -0.3), (0.4, 1.1, 0.4), base=1.0)])


def _palma(nome, k):
    if k == 0:
        return Grupo(nome, cubos=[caixa("palma", (0, 0, 0), (2.0, 2.4, 1.0), base=-2.4),
                                  caixa("nos", (0, 0, -0.1), (2.2, 0.6, 1.2), base=-2.5)])
    if k == 1:
        return Grupo(nome, cubos=[caixa("palma", (0, 0, 0.1), (2.0, 2.2, 0.8), base=-2.2),
                                  caixa("borda_e", (-0.95, 0, -0.2), (0.4, 2.0, 1.4), base=-2.1),
                                  caixa("borda_d", (0.95, 0, -0.2), (0.4, 2.0, 1.4), base=-2.1)])
    return Grupo(nome, cubos=[caixa("palma", (0, 0, 0), (1.4, 2.6, 1.0), base=-2.6),
                              caixa("osso", (0, 0, 0.7), (0.5, 1.2, 0.5), base=-1.6)])


def _garra(nome, k):
    if k == 0:
        return Grupo(nome, cubos=[caixa("fino_garra", (0, 0, 0), (0.45, 1.2, 0.5), base=-1.2)])
    return Grupo(nome, cubos=[caixa("fino_garra", (0, 0, 0), (0.45, 0.8, 0.5), base=-0.8),
                              caixa("fino_gancho", (0, 0, -0.3), (0.35, 0.7, 0.35), base=-1.4)])


def pecas():
    saida = []
    for base, forma, notas in (("no", _no, ("o calombo", "o nó duplo", "o anel")),
                               ("espora", _espora, ("a reta", "a curva")),
                               ("palma", _palma, ("a chata, com os nós dos dedos", "a em concha", "a ossuda")),
                               ("garra", _garra, ("a reta", "a em gancho"))):
        for k, nota in enumerate(notas):
            nome = f"{base}_v{k}"
            saida.append(Peca(nome, FAMILIA, forma(nome, k), nota=nota))
    return saida
