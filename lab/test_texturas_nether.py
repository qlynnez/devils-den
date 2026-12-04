# -*- coding: utf-8 -*-
"""Os testes do gerador das texturas do Nether: o comum e o piglin (a especificação 06, seção 3.4, com as correções dos críticos).

    python -m pytest lab/test_texturas_nether.py -q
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
from texturas_nether import comum, piglin  # noqa: E402

RAIZ = os.path.dirname(AQUI)
JAVA = os.path.join(RAIZ, "mods", "criaturas", "src", "client", "java", "com", "devilsden", "criaturas", "client", "nether", "piglin",
                    "CamadaDoPiglin.java")


@pytest.fixture(scope="module")
def texturas():
    return piglin.gerar(1)


# 1. o determinismo
def test_deterministico(texturas):
    outra = piglin.gerar(1)
    assert [t.bytes_png() for t in texturas] == [t.bytes_png() for t in outra]


def test_conferir_o_arquivo_do_mod():
    assert G.main(["--so", "piglin", "--conferir"]) == 0


# 2. os tamanhos e o alfa
def test_tamanhos_e_alfa(texturas):
    assert len(texturas) == piglin.TEXTURAS + piglin.TEXTURAS_BRUTO == 16
    for t in texturas:
        assert (t.imagem.width, t.imagem.height) == (128, 64)
        a = t.tela.rgba[..., 3]
        assert set(np.unique(a).tolist()) <= {0, 255}


def test_escala_2_dobra_o_png():
    t = piglin.gerar(2)[0]
    assert (t.imagem.width, t.imagem.height) == (256, 128)


# 3. as cores por número: todo pixel opaco a até 24 por canal de uma cor da paleta ou de um tom derivado registrado na legenda
def test_cores_da_paleta(texturas):
    base = piglin.paleta()
    for t in texturas:
        cores = np.array(list(base.values()) + list(t.tela.cores.values()), dtype=np.int16)
        # os derivados registrados têm de vir de uma cor da paleta (o nome começa pelo nome dela)
        for nome in t.tela.cores:
            assert any(nome.startswith(n) for n in base), nome
        op = t.tela.rgba[..., 3] == 255
        px = t.tela.rgba[op][:, :3].astype(np.int16)
        d = np.abs(px[:, None, :] - cores[None, :, :]).max(axis=2).min(axis=1)
        assert d.max() <= 24, (t.nome, int(d.max()))


# 4. o contraste pela luma (o dono é daltônico)
def test_contraste_das_feridas(texturas):
    for t in texturas:
        tela = t.tela
        s = tela.s
        lum = comum.luma(tela.rgba[..., :3].astype(np.float64))
        medidas = 0
        for f in tela.feridas:
            miolo = f["miolo"] & (tela.rot == comum.FERIDA_MIOLO)
            if miolo.sum() == 0:
                continue  # coberta depois (o olho, a boca)
            ys, xs = np.nonzero(miolo)
            H, W = miolo.shape
            yy, xx = np.mgrid[0:H, 0:W]
            perto = np.zeros_like(miolo)
            for y, x in zip(ys, xs):
                perto |= (np.abs(yy - y) <= 3 * s) & (np.abs(xx - x) <= 3 * s)
            anel = perto & (tela.rot == comum.PELE) & tela.mascara_rect(f["face"])
            if anel.sum() < 4:
                continue
            dif = abs(float(lum[miolo].mean()) - float(lum[anel].mean()))
            assert dif >= 30, (t.nome, f["nome_miolo"], round(dif, 1))
            medidas += 1
        assert medidas >= 3, t.nome


def test_contraste_dos_dentes(texturas):
    for t in texturas:
        lum = comum.luma(t.tela.rgba[..., :3].astype(np.float64))
        for d in t.tela.dentes:
            g = float(lum[d["gengiva"]].mean())
            if d["dentes"].any():
                assert float(lum[d["dentes"]].mean()) - g >= 70
            if d["podres"].any():
                assert float(lum[d["podres"]].mean()) - g >= 40


def test_dentes_finos_e_muitos(texturas):
    """O ajuste da crítica (03/12/2026): cada fileira com >= 5 dentes de 1 pixel de largura (>= 10 por textura), alturas desiguais."""
    for t in texturas:
        assert len(t.tela.dentes) == 2, t.nome
        for d in t.tela.dentes:
            assert d["quantos"] >= 5, (t.nome, d["quantos"])
            todos = d["dentes"] | d["podres"]
            cols = np.nonzero(todos.any(axis=0))[0]
            alturas = [int(todos[:, c].sum()) for c in cols]
            assert len(set(alturas)) >= 2, (t.nome, alturas)


def test_peles_longe_do_piglin_do_jogo():
    """O ajuste da crítica: cada pele a >= 25 de CIEDE2000 da pele do piglin do jogo (a mediana da cabeça, lida do jar SÓ para medir) e
    as 4 a >= 10 entre si. Sem o jar na máquina, só a parte entre si."""
    r = piglin.delta_das_peles()
    for e in r["entre"]:
        assert e["dE"] >= 10, e
    if r["jogo"] is None:
        pytest.skip("o jar do cliente 1.20.1 não está no cache do Gradle")
    for e in r["hoje"]:
        assert e["dE_jogo"] >= 25, e


# 5. a variedade
def test_nenhum_par_quase_igual(texturas):
    for i in range(len(texturas)):
        for j in range(i + 1, len(texturas)):
            a = texturas[i].tela.rgba
            b = texturas[j].tela.rgba
            ambos = (a[..., 3] == 255) | (b[..., 3] == 255)
            iguais = (np.all(a == b, axis=2) & ambos).sum() / ambos.sum()
            assert iguais <= 0.85, (texturas[i].nome, texturas[j].nome, iguais)


def test_feridas_em_lugares_diferentes(texturas):
    """A mesma posição (a janela 3 x 3 em volta do centro) não se repete em mais da metade das texturas."""
    contagem = {}
    for t in texturas:
        vistos = set()
        for f in t.tela.feridas:
            cx, cy = int(f["centro"][0]), int(f["centro"][1])
            for dx in (-1, 0, 1):
                for dy in (-1, 0, 1):
                    vistos.add((cx + dx, cy + dy))
        for p in vistos:
            contagem[p] = contagem.get(p, 0) + 1
    assert max(contagem.values()) <= len(texturas) // 2


# 6. a UV bate com o Java e nenhuma área se sobrepõe
def test_uv_bate_com_o_java():
    texto = open(JAVA, encoding="utf-8").read()
    achados = re.findall(r"\.texOffs\((\d+), (\d+)\)\.addBox\(([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F, ([\d.]+)F, ([\d.]+)F, ([\d.]+)F", texto)
    java = {}
    for u, v, _x, _y, _z, w, h, d in achados:
        k = (int(u), int(v), int(float(w)), int(float(h)), int(float(d)))
        java[k] = java.get(k, 0) + 1
    py = {}
    for nome, k in piglin.UV.items():
        py[k] = py.get(k, 0) + piglin.COMPARTILHADAS.get(nome, 1)
    assert java == py


def test_dentro_do_tamanho_e_sem_sobreposicao():
    larg, alt = piglin.DECLARADO
    peg = {n: comum.pegada(*k) for n, k in piglin.UV.items()}
    for n, (x, y, w, h) in peg.items():
        assert x >= 0 and y >= 0 and x + w <= larg and y + h <= alt, n
    nomes = list(peg)
    for i in range(len(nomes)):
        for j in range(i + 1, len(nomes)):
            assert not comum.sobrepoe(peg[nomes[i]], peg[nomes[j]]), (nomes[i], nomes[j])


# 7. nada da Mojang: durante o gerar, abrir um .png, .jar ou .zip falha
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
    G.gerar(["piglin"], 1)
    G.gerar(["piglin"], 2)
    assert abertos == []
