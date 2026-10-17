# -*- coding: utf-8 -*-
"""AJUDA das PEÇAS SOLTAS DOS CARROS (16/10/2026; o pedido do dono de 06/10/2026, a memória props-junto-dos-veiculos: "na fase dos
props: rodas, pneus e peças jogados perto, portas caídas"; o plano da decoração, docs/design/estudos/expansao/decoracao.md, a linha
C/JuntoDosCarros.java: as peças são veículos do mod Carros, postos pelo Estacionar). O "_" do nome: o gerador não lê este arquivo
como um veículo (lab/gera_carros.py, tipos_de_lab_veiculos); os tipos são os peca_*.py desta pasta que importam este.

As peças: a RODA de carro solta (peca_roda_de_carro: o pneu cheio, o murcho e só o aro, como a roda do avião, em escala de carro), a
PORTA caída (peca_porta_de_carro: a folha deitada com a moldura da janela vazia), o CAPÔ amassado (peca_capo), o PARA-CHOQUE torto
(peca_para_choque), as MIUDEZAS (peca_miudezas: os cacos de vidro, o retrovisor e a calota, cada um um acessório) e os PNEUS
EMPILHADOS do posto (peca_pneus_empilhados: de 2 a 5 pneus deitados, os de cima acessórios). Quem sorteia o estado e os acessórios é
o lugar (mods/carros, JuntoDosCarros); a chance da ficha é a da prévia.

*** O DESGASTE *** a peça é do carro: a pintura dela (a porta, o capô) leva a FERRUGEM DOS CARROS (as três camadas de manchas do
lab/gera_carros.py, a mesma da lataria de onde saiu: o jogo tinge com a cor do carro e mostra a ferrugem do grau dele), e não a
regra fina dos aviões (lab/veiculos/_peca.py). Daqui só sai o DISCO pintado das rodas: o de pé, o do _peca (as faces do lado), e o
deitado dos pneus empilhados (as faces de cima e de baixo: a borracha, o talão e o furo escuro do meio). Sem palavra, sem letra,
sem número, sem logotipo. Proposta do agente; a palavra final é a foto no jogo.
"""
import os
import sys
import zlib

import numpy as np

_AQUI = os.path.dirname(os.path.abspath(__file__))
_LAB = os.path.dirname(_AQUI)
for _p in (_AQUI, _LAB):
    if _p not in sys.path:
        sys.path.insert(0, _p)

import gera_carros as gc  # noqa: E402
import _peca as pc  # noqa: E402
import _aviao as av  # noqa: E402

VIDRO_NO_CHAO = "cor:7C8C90"
CALOTA = "cor:A6A6A0"


def preparar(m):
    """As chaves das peças do carro: as do _peca (a textura do múltiplo de 16, um PNG de detalhes, sem os amassados), menos o
    desgaste do avião: só o disco das rodas depois da pintura."""
    pc.preparar(m)
    m.pos_pintura = pos_pintura
    return m


# A ARTE COMUM DO PNEU (o plano da variação, §9.7, 17/10/2026; um desenho por objeto real: o pneu das Ruínas, a pilha e o pneu solto da
# decoração e as peças daqui seguem a mesma regra): o flanco cinza de pó e sol, não preto, com o anel do talão; o ombro escuro (o vão entre
# os pneus empilhados); o pó por cima; nenhuma pseudo-letra; o aro claro só na roda com aro. Antes, o flanco (36, 35, 34): a pilha media 27 de
# luz e sumia no asfalto (60). ⛑ 17/10/2026 (o conserto da autoauditoria 2A; a meta da §9.7, a face ≥ 70 de luminância): o flanco, o
# talão, o ombro e o furo mais claros (a face da pilha media 56; antes, o flanco (80, 76, 69), o talão (100, 96, 88), o ombro (50, 48, 44)).
FLANCO = (104, 100, 91)
TALAO = (118, 114, 104)
OMBRO = (72, 69, 63)
FURO = (28, 27, 25)
PO = (150, 140, 122)
ARO = (146, 146, 142)


def _disco_deitado(c, face, P, sl, base, det, ferr):
    """O DISCO do pneu DEITADO (o eixo em y) na face de cima ou de baixo: o alfa fora do raio, o flanco de pó com o anel do talão, o ombro
    escuro na beira (o vão entre os pneus da pilha) e o furo do meio escuro (o pneu sem o aro: vê-se o oco); o pó em pontos em cima."""
    xc, zc, r, ri = c["disco_deitado"]
    x, z = P[..., 0], P[..., 2]
    d = np.hypot(x - xc, z - zc)
    fora = d > r + 0.05
    for camada in [base, det] + list(ferr):
        camada[sl][fora, 3] = 0
    dentro = ~fora
    rng = np.random.default_rng(zlib.crc32(f"deitado/{c['nome']}/{face}".encode("utf-8")))
    ruido = (rng.random(d.shape) - 0.5) * 8
    cor = np.zeros(d.shape + (3,))
    cor[...] = FLANCO
    cor[(d > ri) & (d <= ri + 0.9)] = TALAO
    cor[d > r - 0.7] = OMBRO
    cor[d <= ri] = FURO
    if face == "c":
        po = (rng.random(d.shape) < 0.12) & (d > ri) & (d <= r - 0.7)
        cor[po] = PO
    cor = np.clip(cor + ruido[..., None], 0, 255).astype(np.uint8)
    det[sl][dentro, :3] = cor[dentro]
    det[sl][dentro, 3] = 255
    base[sl][..., 3] = 0


def _disco_de_pe(c, face, P, sl, base, det, ferr):
    """O DISCO da RODA DE CARRO na face do lado (a arte comum do pneu): o flanco de pó com o anel do talão e o aro claro com os furos dos
    parafusos e o cubo; o murcho com o fundo achatado. A roda de avião (lab/veiculos/_peca.py) fica com o dela."""
    yc, zc, r, ra = c["disco"][:4]
    chao = c["disco"][4] if len(c["disco"]) > 4 else None
    y, z = P[..., 1], P[..., 2]
    d = np.hypot(y - yc, z - zc)
    fora = d > r + 0.05
    if chao is not None:
        fora = (d > r + 0.05) & ~((y < yc) & (y >= chao) & (np.abs(z - zc) <= r * 0.95))
    for camada in [base, det] + list(ferr):
        camada[sl][fora, 3] = 0
    dentro = ~fora
    rng = np.random.default_rng(zlib.crc32(f"disco/{c['nome']}/{face}".encode("utf-8")))
    ruido = (rng.random(d.shape) - 0.5) * 8
    cor = np.zeros(d.shape + (3,))
    cor[...] = FLANCO
    cor[d > r - 0.6] = OMBRO
    cor[(d > ra) & (d <= ra + 0.9)] = TALAO
    metal = d <= ra
    cor[metal] = ARO
    # os 4 furos dos parafusos, de 15 graus para cada lado de 0, 90, 180 e 270 (os quatro na grade de 1 px do aro); o CUBO cromado mais claro que o aro (⛑ 17/10/2026, a revisão da 1V: o
    # cubo escuro emendava com os furos de cima e de baixo numa barra, e o aro lia como um "Φ" na prévia de --escala 10: a pseudo-letra)
    furos = metal & (np.abs(d - ra * 0.62) < 0.55) & (np.mod(np.degrees(np.arctan2(y - yc, z - zc)) + 375, 90) < 30)
    cor[furos] = (70, 68, 64)
    cor[d <= max(1.0, ra * 0.28)] = (184, 182, 176)
    cor = np.clip(cor + ruido[..., None], 0, 255).astype(np.uint8)
    det[sl][dentro, :3] = cor[dentro]
    det[sl][dentro, 3] = 255
    base[sl][..., 3] = 0


def _disco_marcado(c, face, P, sl, base, det, ferr):
    """Um DISCO DEITADO pintado (o eixo em y, na face de cima e na de baixo): a ENGRENAGEM (o aço escuro de óleo, os dentes na beira com as
    pontas claras, o furo do eixo) ou a CALOTA (o cromo com os furos em volta e o miolo). O alfa fora do contorno."""
    tipo, xc, zc, r = c["disco_marcado"]
    x, z = P[..., 0], P[..., 2]
    d = np.hypot(x - xc, z - zc)
    ang = np.degrees(np.arctan2(z - zc, x - xc)) + 360
    rng = np.random.default_rng(zlib.crc32(f"marcado/{c['nome']}/{face}".encode("utf-8")))
    ruido = (rng.random(d.shape) - 0.5) * 8
    cor = np.zeros(d.shape + (3,))
    if tipo == "engrenagem":
        dentes = max(8, int(round(r * 4)))
        dente = np.mod(ang, 360.0 / dentes) < 180.0 / dentes
        fora = (d > r + 0.05) | ((d > r - 0.7) & ~dente)
        cor[...] = (96, 94, 90)
        cor[d > r - 0.8] = (172, 168, 158)
        cor[(d > r * 0.32) & (d <= r * 0.42)] = (64, 62, 58)
        cor[d <= r * 0.32] = (30, 28, 26)
    else:
        fora = d > r + 0.05
        cor[...] = (178, 178, 172)
        furo = (np.abs(d - r * 0.6) < 0.5) & (np.mod(ang, 60) < 16)
        cor[furo] = (60, 58, 54)
        cor[d <= r * 0.3] = (206, 206, 200)
    for camada in [base, det] + list(ferr):
        camada[sl][fora, 3] = 0
    dentro = ~fora
    cor = np.clip(cor + ruido[..., None], 0, 255).astype(np.uint8)
    det[sl][dentro, :3] = cor[dentro]
    det[sl][dentro, 3] = 255
    base[sl][..., 3] = 0


def pos_pintura(m):
    """Depois da pintura: o disco das rodas de pé (o do _peca, nas faces do lado) e o dos pneus deitados (em cima e embaixo). A
    ferrugem das três camadas fica a dos carros."""
    base, det, ferr = m.texturas
    d = det["inteiro"]
    for c in m.cubos:
        if "uv_de" in c:
            continue
        reg = gc.regioes(c)
        for face, mat in c["faces"].items():
            if mat == "nada":
                continue
            u0, v0, u1, v1 = reg[face]
            if u1 <= u0 or v1 <= v0:
                continue
            sl = (slice(v0, v1), slice(u0, u1))
            if c.get("disco") and face in ("l", "o"):
                P, _ = av.pontos_da_face(c, face)
                _disco_de_pe(c, face, P, sl, base, d, ferr)
            if c.get("disco_deitado") and face in ("c", "b"):
                P, _ = av.pontos_da_face(c, face)
                _disco_deitado(c, face, P, sl, base, d, ferr)
            if c.get("disco_marcado") and face in ("c", "b"):
                P, _ = av.pontos_da_face(c, face)
                _disco_marcado(c, face, P, sl, base, d, ferr)


def colunas(r, f1=0.5, f2=0.833):
    """As colunas do disco de raio r (as do _peca: a do meio cheia, a do meio-alto e a de fora)."""
    return pc._colunas_do_pneu(r, f1, f2)


def pneu_deitado(m, nome, xc, y0, zc, r, alto, chave, grupo="carro", furo=None):
    """Um PNEU DEITADO (o eixo em y), do chão y0 até y0 + alto: as colunas do disco ao longo de x (sem se cobrir), o disco pintado em
    cima e embaixo (o furo do meio de raio 'furo'), a banda de rodagem nos lados. 'chave': os pneus iguais dividem a caixa de UV."""
    ri = furo if furo is not None else round(r * 0.52 * 2) / 2
    for k, (a0, a1, b) in enumerate(colunas(r)):
        for s, lado in ((-1, "e"), (1, "d")) if a0 > 0 else ((0, "m"),):
            xa, xb = (xc - a1, xc + a1) if a0 == 0 else sorted((xc + s * a0, xc + s * a1))
            pc.cubo(m, f"{nome}_{k}{lado}", (xa, y0, zc - b), (xb, y0 + alto, zc + b), "banda", None, grupo, uv=f"{chave}/{k}{lado}",
                    disco_deitado=(xc, zc, r, ri))


def roda(m, nome, xc, yc, zc, r, largura, chave, cortes=((0.5, 0.9), (0.375, 0.875), (0.35, 0.68))):
    """A RODA DE CARRO de pé (o eixo em x): a do _peca.roda (o pneu cheio no grupo "rodas", o murcho em "aros", o aro sempre), com as
    frações das colunas escolhidas para a roda pequena: na de 5 px de raio, as do _peca punham a beira de uma coluna do murcho no plano
    da do aro e da do cheio (o TrensTest acha as faces pintadas no mesmo plano). 'cortes': as frações (f1, f2) do cheio, do murcho e do
    aro. Devolve o fundoSemRodas (o pneu menos o aro)."""
    m.grupo("rodas", (0, 0, 0))
    m.grupo("aros", (0, 0, 0), oculto=True)
    x0, x1 = xc - largura / 2, xc + largura / 2

    def colunas_de(raio, f):
        return pc._colunas_do_pneu(raio, f[0], f[1])

    for k, (a0, a1, b) in enumerate(colunas_de(r, cortes[0])):
        for s, lado in ((-1, "f"), (1, "t")) if a0 > 0 else ((0, "m"),):
            za, zb = (zc - a1, zc + a1) if a0 == 0 else sorted((zc + s * a0, zc + s * a1))
            pc.cubo(m, f"{nome}_pneu{k}{lado}", (x0, yc - b, za), (x1, yc + b, zb), "banda", None, "rodas", uv=f"{chave}/pneu{k}{lado}",
                    disco=(yc, zc, r, r * 0.6))
    # o murcho: as alturas em quartos de pixel (o topo 0,25 abaixo do cheio, os fundos 2,25 e 3,25), fora da grade de meio pixel do
    # cheio e do aro (o TrensTest: nenhuma face pintada no plano da de outra peça)
    rm = r - 1.0
    fundos = (1.5, 2.25, 3.25)
    for k, (a0, a1, b) in enumerate(colunas_de(rm, cortes[1])):
        for s, lado in ((-1, "f"), (1, "t")) if a0 > 0 else ((0, "m"),):
            za, zb = (zc - a1, zc + a1) if a0 == 0 else sorted((zc + s * a0, zc + s * a1))
            baixo = yc - r + fundos[k]
            pc.cubo(m, f"{nome}_murcho{k}{lado}", (x0 + 0.25, baixo, za), (x1 - 0.25, yc - 0.25 + b, zb), "banda", None, "aros",
                    uv=f"{chave}/murcho{k}{lado}", disco=(yc - 0.25, zc, rm, r * 0.6, yc - r + 1.5))
    ra = round(r * 0.6 * 2) / 2
    for k, (a0, a1, b) in enumerate(colunas_de(ra, cortes[2])):
        for s, lado in ((-1, "f"), (1, "t")) if a0 > 0 else ((0, "m"),):
            za, zb = (zc - a1, zc + a1) if a0 == 0 else sorted((zc + s * a0, zc + s * a1))
            pc.cubo(m, f"{nome}_aro{k}{lado}", (x0 + 0.75, yc - b, za), (x1 - 0.75, yc + b, zb), "aluminio", None, "carro", uv=f"{chave}/aro{k}{lado}",
                    disco=(yc, zc, ra, ra, None))
    return r - ra


def disco_deitado(m, nome, tipo, xc, y0, zc, r, alto, chave, grupo="carro", material="aco"):
    """Um DISCO DEITADO pintado (a engrenagem, a calota: _disco_marcado), do chão y0 até y0 + alto: as colunas do disco ao longo de x (como o
    pneu deitado, sem se cobrir) e a beira no material dado."""
    for k, (a0, a1, b) in enumerate(colunas(r)):
        for s, lado in ((-1, "e"), (1, "d")) if a0 > 0 else ((0, "m"),):
            xa, xb = (xc - a1, xc + a1) if a0 == 0 else sorted((xc + s * a0, xc + s * a1))
            pc.cubo(m, f"{nome}_{k}{lado}", (xa, y0, zc - b), (xb, y0 + alto, zc + b), material, None, grupo, uv=f"{chave}/{k}{lado}",
                    disco_marcado=(tipo, xc, zc, r))
