# -*- coding: utf-8 -*-
"""Os testes do gerador das texturas do WITHER SKELETON (a especificação 06, seção 3.4, o molde do test_texturas_nether.py; a frente
tex-wither, 03/12/2026).

    python -m pytest lab/test_texturas_wither.py -q -p no:cacheprovider
"""
import builtins
import os
import re
import sys

import numpy as np
import pytest

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)

import gera_texturas_nether as G  # noqa: E402
from texturas_nether import comum, wither  # noqa: E402

RAIZ = os.path.dirname(AQUI)
JAVA = os.path.join(RAIZ, "mods", "criaturas", "src", "client", "java", "com", "devilsden", "criaturas", "client", "nether", "wither",
                    "CamadaDoWither.java")


@pytest.fixture(scope="module")
def todas():
    return wither.gerar(1)


@pytest.fixture(scope="module")
def texturas(todas):
    return [t for t in todas if t.nome != wither.OLHOS_NOME]


@pytest.fixture(scope="module")
def olhos(todas):
    return [t for t in todas if t.nome == wither.OLHOS_NOME][0]


# 1. o determinismo
def test_deterministico(todas):
    outra = wither.gerar(1)
    assert [t.bytes_png() for t in todas] == [t.bytes_png() for t in outra]


def test_conferir_o_arquivo_do_mod():
    assert G.main(["--so", "wither", "--conferir"]) == 0


# 2. os tamanhos e o alfa
def test_tamanhos_e_alfa(todas):
    assert len(todas) == 9
    assert [t.nome for t in todas] == ["wither_%02d" % (i + 1) for i in range(8)] + ["wither_olhos"]
    for t in todas:
        assert (t.imagem.width, t.imagem.height) == (64, 64)
        assert set(np.unique(t.tela.rgba[..., 3]).tolist()) <= {0, 255}


def test_escala_2_dobra_o_png():
    t = wither.gerar(2)[0]
    assert (t.imagem.width, t.imagem.height) == (128, 128)


# 3. as cores por número
def test_cores_da_paleta(todas):
    base = wither.paleta()
    for t in todas:
        cores = np.array(list(base.values()) + list(t.tela.cores.values()), dtype=np.int16)
        for nome in t.tela.cores:
            assert any(nome.startswith(n) for n in base), nome
        op = t.tela.rgba[..., 3] == 255
        px = t.tela.rgba[op][:, :3].astype(np.int16)
        d = np.abs(px[:, None, :] - cores[None, :, :]).max(axis=2).min(axis=1)
        assert d.max() <= 24, (t.nome, int(d.max()))


def test_brasa_so_nos_olhos(texturas, olhos):
    for t in texturas:
        assert "Brasa" not in t.tela.cores and "Brasa-fraca" not in t.tela.cores, t.nome
    assert set(olhos.tela.cores) == {"Brasa", "Brasa-fraca"}


# 4. o contraste pela luma (o dono é daltônico)
def _lum(t):
    return comum.luma(t.tela.rgba[..., :3].astype(np.float64))


def test_contraste_da_carne_seca(texturas):
    """O miolo de cada resto de carne a >= 30 de luma do osso em volta (o anel de 3 texels na mesma face), nos 2 sentidos."""
    for t in texturas:
        tela = t.tela
        s = tela.s
        lum = _lum(t)
        medidas = 0
        for f in tela.feridas:
            miolo = f["miolo"] & (tela.rot == comum.FERIDA_MIOLO)
            if miolo.sum() == 0:
                continue
            ys, xs = np.nonzero(miolo)
            H, W = miolo.shape
            yy, xx = np.mgrid[0:H, 0:W]
            perto = np.zeros_like(miolo)
            for y, x in zip(ys, xs):
                perto |= (np.abs(yy - y) <= 3 * s) & (np.abs(xx - x) <= 3 * s)
            anel = perto & (tela.rot == comum.OSSO) & tela.mascara_rect(f["face"])
            if anel.sum() < 4:
                continue
            dif = abs(float(lum[miolo].mean()) - float(lum[anel].mean()))
            assert dif >= 30, (t.nome, f["nome_miolo"], round(dif, 1))
            medidas += 1
        assert medidas >= 1, t.nome


def test_contraste_das_rachaduras(texturas):
    """A borda clara (Branco-osso) de toda rachadura a >= 100 de luma do osso, e o escuro a >= 100 da borda: lê-se em qualquer osso."""
    for t in texturas:
        lum = _lum(t)
        osso = float(lum[t.tela.rot == comum.OSSO].mean())
        assert len(t.tela.fraturas) >= 5, t.nome
        for f in t.tela.fraturas:
            claro = f["claro"] & (t.tela.rot == comum.CICATRIZ)
            escuro = f["escuro"] & (t.tela.rot == comum.BOCA)
            if claro.any():
                assert float(lum[claro].mean()) - osso >= 100
                if escuro.any():
                    assert float(lum[claro].mean()) - float(lum[escuro].mean()) >= 100


def test_contraste_das_orbitas(texturas):
    """As órbitas (Preto-fuligem) a >= 30 de luma da borda de osso clareado em volta, em todos os 4 ossos."""
    for t in texturas:
        lum = _lum(t)
        fr = wither._faces("head")["frente"]
        for (ox, oy, ow, oh) in wither.ORBITAS:
            dentro = t.tela.mascara_rect(wither._rel(fr, ox, oy, ow, oh)) & (t.tela.rot == comum.OLHO)
            anel = t.tela.mascara_rect(wither._rel(fr, ox - 1, oy - 1, ow + 2, oh + 2)) & ~t.tela.mascara_rect(wither._rel(fr, ox, oy, ow, oh))
            anel &= t.tela.rot == comum.OSSO
            assert dentro.sum() > 0 and anel.sum() > 0
            assert float(lum[anel].mean()) - float(lum[dentro].mean()) >= 30, t.nome


def test_contraste_dos_dentes(texturas):
    for t in texturas:
        lum = _lum(t)
        for d in t.tela.dentes:
            if not d["gengiva"].any():
                continue  # o plano de baixo, sem a gengiva (os dentes saem do osso da mandíbula)
            g = float(lum[d["gengiva"]].mean())
            if d["dentes"].any():
                assert float(lum[d["dentes"]].mean()) - g >= 70
            if d["podres"].any():
                assert float(lum[d["podres"]].mean()) - g >= 40


def test_olhos_nas_orbitas(olhos):
    """A brasa cai EXATAMENTE nas órbitas das 8 texturas (o mesmo lugar), e o resto da textura dos olhos é transparente."""
    fr = wither._faces("head")["frente"]
    for (ox, oy, ow, oh) in wither.ORBITAS:
        m = olhos.tela.mascara_rect(wither._rel(fr, ox, oy, ow, oh))
        assert (olhos.tela.rgba[m, 3] == 255).all()
    assert int((olhos.tela.rgba[..., 3] == 255).sum()) <= 64


# 5. a variedade
def test_nenhum_par_quase_igual(texturas):
    for i in range(len(texturas)):
        for j in range(i + 1, len(texturas)):
            a = texturas[i].tela.rgba
            b = texturas[j].tela.rgba
            ambos = (a[..., 3] == 255) | (b[..., 3] == 255)
            iguais = (np.all(a == b, axis=2) & ambos).sum() / ambos.sum()
            assert iguais <= 0.85, (texturas[i].nome, texturas[j].nome, iguais)


def test_metade_com_trapos_e_metade_com_o_pedaco(texturas):
    assert sum(1 for t in texturas if t.legenda["trapos"]) == 4
    assert sum(1 for t in texturas if t.legenda["pedaco_que_falta"]) == 4


# 6. a UV bate com o Java e nenhuma área se sobrepõe
def test_uv_bate_com_o_java():
    texto = open(JAVA, encoding="utf-8").read()
    achados = re.findall(r"\.texOffs\((\d+), (\d+)\)\.addBox\(([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F, ([\d.]+)F, ([\d.]+)F, ([\d.]+)F", texto)
    java = {}
    for u, v, _x, _y, _z, w, h, d in achados:
        k = (int(u), int(v), int(float(w)), int(float(h)), int(float(d)))
        java[k] = java.get(k, 0) + 1
    py = {}
    for nome, k in wither.UV.items():
        # o braço partido e a lasca do braço nascem pelo método partido(), chamado 2 vezes (o _e e o _d) com UMA linha no texto
        conta = wither.COMPARTILHADAS.get(nome, 1)
        if nome in ("dd_braco_partido_sup", "dd_braco_partido_inf", "dd_lasca"):
            conta = 1
        py[k] = py.get(k, 0) + conta
    assert java == py


def test_dentro_do_tamanho_e_sem_sobreposicao():
    larg, alt = wither.DECLARADO
    peg = {n: comum.pegada(*k) for n, k in wither.UV.items()}
    for n, (x, y, w, h) in peg.items():
        assert x >= 0 and y >= 0 and x + w <= larg and y + h <= alt, n
    nomes = list(peg)
    for i in range(len(nomes)):
        for j in range(i + 1, len(nomes)):
            assert not comum.sobrepoe(peg[nomes[i]], peg[nomes[j]]), (nomes[i], nomes[j])


# 7. nada da Mojang
def test_nada_da_mojang(monkeypatch):
    abertos = []
    orig_open = builtins.open

    def guarda(arq, *a, **k):
        n = str(arq).lower()
        if n.endswith((".png", ".jar", ".zip")):
            abertos.append(n)
            raise AssertionError("o gerador abriu " + n)
        return orig_open(arq, *a, **k)

    from PIL import Image
    monkeypatch.setattr(builtins, "open", guarda)
    monkeypatch.setattr(Image, "open", lambda *a, **k: (_ for _ in ()).throw(AssertionError("Image.open")))
    G.gerar(["wither"], 1)
    G.gerar(["wither"], 2)
    assert abertos == []
