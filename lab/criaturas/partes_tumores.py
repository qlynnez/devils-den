# -*- coding: utf-8 -*-
"""A família TUMORES (a V2, pacote 2, 20/11/2026): as peças `tumor_<p>_v<k>` (p de 0 a 3, a peça do gene; k a variante que a montagem sorteia).

O vírus "consegue gerar matéria biológica [...] para crescer e se expandir" (o dono, 19/11/2026): os tumores são a massa que sobra, colada na
superfície de um osso. O fenótipo dá o tamanho (1,5 a 6 px, a maior medida) e a peça do gene; cada peça tem 3 variantes no lab (a proporção
e o lugar das bolhas mudam), e a montagem estica cada instância de 0,8 a 1,25 em cada eixo: nenhuma forma em todos (nada com cara de padrão).

As quatro peças do gene (PROPOSTA):
- tumor_0, o CACHO: uma massa e duas bolhas tortas em cima e do lado;
- tumor_1, o SACO: um talo curto e um bulbo pendurado para o lado (o que balança);
- tumor_2, a PLACA: espalhado e baixo, com uma crista e uma bolha (o que cobre a pele);
- tumor_3, as UVAS: quatro a cinco caroços pequenos, em alturas diferentes.
"""
import math

from criaturas.partes_base import Grupo, Peca, caixa, jitter

FAMILIA = "tumores"
VARIANTES = 3


def _cacho(nome):
    j = lambda c, a, b: jitter(nome + c, a, b)   # noqa: E731
    massa = caixa("massa", (0, 0, 0), (4.2 * j("mw", 0.85, 1.1), 3.4 * j("mh", 0.85, 1.15), 3.8 * j("md", 0.85, 1.1)), base=0)
    b1 = caixa("bolha_1", (j("b1x", -1.2, 1.2), 0, j("b1z", -1.0, 1.0)), (2.4, 2.6 * j("b1h", 0.8, 1.2), 2.2), base=2.2)
    lado = 1 if j("lado", 0, 1) > 0.5 else -1
    b2 = caixa("bolha_2", (lado * 2.3, 0, j("b2z", -0.8, 0.8)), (1.6, 1.8 * j("b2h", 0.8, 1.3), 1.6), base=0.5)
    return Grupo(nome, cubos=[massa, b1, b2])


def _saco(nome):
    j = lambda c, a, b: jitter(nome + c, a, b)   # noqa: E731
    talo = caixa("talo", (0, 0, 0), (1.6, 2.2 * j("th", 0.8, 1.3), 1.6), base=0)
    dx, dz = j("dx", -1.0, 1.0), j("dz", -0.8, 0.8)
    bulbo = caixa("bulbo", (dx, 0, dz), (3.8 * j("bw", 0.85, 1.1), 3.6 * j("bh", 0.85, 1.1), 3.4 * j("bd", 0.85, 1.1)), base=1.8)
    bico = caixa("bico", (dx + j("px", -0.6, 0.6), 0, dz), (1.0, 0.8, 1.0), base=1.8 + bulbo.medidas[1])
    return Grupo(nome, cubos=[bulbo, talo, bico])


def _placa(nome):
    j = lambda c, a, b: jitter(nome + c, a, b)   # noqa: E731
    base = caixa("espalhado", (0, 0, 0), (5.8 * j("w", 0.85, 1.05), 1.4 * j("h", 0.8, 1.2), 4.6 * j("d", 0.85, 1.05)), base=0)
    crista = caixa("crista", (j("cx", -1.0, 1.0), 0, j("cz", -0.8, 0.8)), (2.6, 1.2 * j("ch", 0.8, 1.4), 3.2), base=1.2)
    bolha = caixa("bolha", (j("bx", -2.0, 2.0), 0, j("bz", -1.5, 1.5)), (1.4, 1.0, 1.4), base=1.2)
    return Grupo(nome, cubos=[base, crista, bolha])


def _uvas(nome):
    j = lambda c, a, b: jitter(nome + c, a, b)   # noqa: E731
    n = 4 if j("n", 0, 1) < 0.5 else 5
    cubos = []
    for k in range(n):
        ang = 2.4 * k + j(f"a{k}", -0.5, 0.5)
        r = 0.6 + 0.45 * k
        lado = 2.4 * j(f"s{k}", 0.7, 1.0) - 0.15 * k
        cubos.append(caixa(f"caroco_{k}", (r * jitter(nome + f"c{k}", 0.6, 1.0) * math.cos(ang), 0,
                                           r * math.sin(ang)), (lado, lado, lado), base=j(f"y{k}", 0.0, 1.6)))
    return Grupo(nome, cubos=cubos)


FORMAS = {0: (_cacho, "o cacho"), 1: (_saco, "o saco"), 2: (_placa, "a placa"), 3: (_uvas, "as uvas")}


def pecas():
    saida = []
    for p, (forma, nota) in FORMAS.items():
        for k in range(VARIANTES):
            nome = f"tumor_{p}_v{k}"
            saida.append(Peca(nome, FAMILIA, forma(nome), nota=f"{nota}, a variante {k}"))
    return saida
