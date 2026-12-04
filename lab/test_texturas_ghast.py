# -*- coding: utf-8 -*-
"""Os testes do gerador das texturas do GHAST (a especificação 06, seções 3.4 e 4.2; o molde do test_texturas_nether.py).

    python -m pytest lab/test_texturas_ghast.py -q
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
from texturas_nether import comum, ghast  # noqa: E402

RAIZ = os.path.dirname(AQUI)
JAVA = os.path.join(RAIZ, "mods", "criaturas", "src", "client", "java", "com", "devilsden", "criaturas", "client", "nether", "ghast",
                    "CamadaDoGhast.java")


@pytest.fixture(scope="module")
def todas():
    return ghast.gerar(1)


@pytest.fixture(scope="module")
def bases(todas):
    return [t for t in todas if not t.legenda["atirando"]]


# 1. o determinismo
def test_deterministico(todas):
    outra = ghast.gerar(1)
    assert [t.bytes_png() for t in todas] == [t.bytes_png() for t in outra]


def test_conferir_o_arquivo_do_mod():
    assert G.main(["--so", "ghast", "--conferir"]) == 0


# 2. os tamanhos, o alfa e os nomes
def test_tamanhos_e_alfa(todas):
    assert len(todas) == 24
    nomes = [t.nome for t in todas]
    assert nomes == [n for i in range(1, 13) for n in ("ghast_%02d" % i, "ghast_%02d_atirando" % i)]
    for t in todas:
        assert (t.imagem.width, t.imagem.height) == (256, 128)
        assert set(np.unique(t.tela.rgba[..., 3]).tolist()) <= {0, 255}


# 3. as cores por número
def test_cores_da_paleta(todas):
    base = ghast.paleta()
    for t in todas:
        cores = np.array(list(base.values()) + list(t.tela.cores.values()), dtype=np.int16)
        for nome in t.tela.cores:
            assert any(nome.startswith(n) for n in base), nome
        op = t.tela.rgba[..., 3] == 255
        px = t.tela.rgba[op][:, :3].astype(np.int16)
        d = np.abs(px[:, None, :] - cores[None, :, :]).max(axis=2).min(axis=1)
        assert d.max() <= 24, (t.nome, int(d.max()))


def test_familias_distam_15_de_luma():
    lumas = sorted(float(comum.luma(c)) for _, c in ghast.FAMILIAS)
    assert len(lumas) == 6
    for a, b in zip(lumas, lumas[1:]):
        assert b - a >= 15, (a, b)


# 4. o contraste pela luma (o dono é daltônico)
def _anel(tela, mascara, face, rotulos=(comum.PELE,)):
    s = tela.s
    ys, xs = np.nonzero(mascara)
    H, W = mascara.shape
    perto = np.zeros_like(mascara)
    for y, x in zip(ys, xs):
        perto[max(0, y - 3 * s):y + 3 * s + 1, max(0, x - 3 * s):x + 3 * s + 1] = True
    return perto & np.isin(tela.rot, rotulos) & tela.mascara_rect(face)


def test_contraste_dos_buracos(todas):
    """A borda do buraco a >= 40 de luma do corpo em volta, e o fundo a >= 40 da borda."""
    for t in todas:
        tela = t.tela
        lum = comum.luma(tela.rgba[..., :3].astype(np.float64))
        assert 6 <= len(tela.buracos) <= 14, (t.nome, len(tela.buracos))
        medidos = 0
        for b in tela.buracos:
            borda = b["borda"] & (tela.rot == comum.FERIDA_BORDA)
            fundo = b["fundo"] & (tela.rot == comum.BOCA)
            if borda.sum() == 0 or fundo.sum() == 0:
                continue
            anel = _anel(tela, borda, b["face"])
            if anel.sum() < 4:
                continue
            lb = float(lum[borda].mean())
            assert abs(lb - float(lum[anel].mean())) >= 40, (t.nome, b["nome_borda"])
            assert abs(lb - float(lum[fundo].mean())) >= 40, (t.nome, b["nome_borda"])
            medidos += 1
        assert medidos >= 5, (t.nome, medidos)


def test_tamanho_dos_buracos(todas):
    for t in todas:
        for b in t.tela.buracos:
            assert 2.0 <= b["diametro"] <= 6.0


def test_contraste_das_feridas(todas):
    for t in todas:
        tela = t.tela
        lum = comum.luma(tela.rgba[..., :3].astype(np.float64))
        for f in tela.feridas:
            miolo = f["miolo"] & (tela.rot == comum.FERIDA_MIOLO)
            if miolo.sum() == 0:
                continue
            anel = _anel(tela, miolo, f["face"])
            if anel.sum() < 4:
                continue
            assert abs(float(lum[miolo].mean()) - float(lum[anel].mean())) >= 30, (t.nome, f["nome_miolo"])


def test_contraste_dos_dentes(todas):
    for t in todas:
        lum = comum.luma(t.tela.rgba[..., :3].astype(np.float64))
        assert len(t.tela.dentes) == 3
        for d in t.tela.dentes:
            g = float(lum[d["gengiva"]].mean())
            assert d["dentes"].any()
            assert float(lum[d["dentes"]].mean()) - g >= 70
            if d["podres"].any():
                assert float(lum[d["podres"]].mean()) - g >= 40


# 5. a variedade (entre as 12 de cada tipo) e o atirando
def test_nenhum_par_quase_igual(todas):
    for grupo in (False, True):
        ts = [t for t in todas if t.legenda["atirando"] == grupo]
        for i in range(len(ts)):
            for j in range(i + 1, len(ts)):
                a = ts[i].tela.rgba
                b = ts[j].tela.rgba
                ambos = (a[..., 3] == 255) | (b[..., 3] == 255)
                iguais = (np.all(a == b, axis=2) & ambos).sum() / ambos.sum()
                assert iguais <= 0.85, (ts[i].nome, ts[j].nome, iguais)


def test_buracos_em_lugares_diferentes(bases):
    contagem = {}
    for t in bases:
        vistos = set()
        for b in t.tela.buracos + t.tela.feridas:
            cx, cy = int(b["centro"][0]), int(b["centro"][1])
            for dx in (-1, 0, 1):
                for dy in (-1, 0, 1):
                    vistos.add((cx + dx, cy + dy))
        for p in vistos:
            contagem[p] = contagem.get(p, 0) + 1
    assert max(contagem.values()) <= len(bases) // 2


def test_atirando_so_muda_o_rosto(todas):
    """O atirando é a mesma textura com os olhos e o fundo da boca trocados: fora do rosto, os pixels são idênticos."""
    fx, fy, fw, fh = ghast._faces("body")["frente"]
    for i in range(0, 24, 2):
        a, b = todas[i], todas[i + 1]
        assert b.nome == a.nome + "_atirando"
        rosto = a.tela.mascara_rect((fx, fy, fw, fh))
        diff = np.any(a.tela.rgba != b.tela.rgba, axis=2)
        assert diff.any()
        assert not (diff & ~rosto).any(), a.nome


# 6. a UV bate com o Java e nenhuma área se sobrepõe
def test_uv_bate_com_o_java():
    texto = open(JAVA, encoding="utf-8").read()
    achados = re.findall(r"\.texOffs\((\d+), (\d+)\)\.addBox\(([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F, ([\d.]+)F, ([\d.]+)F, ([\d.]+)F", texto)
    java = {}
    for u, v, _x, _y, _z, w, h, d in achados:
        k = (int(u), int(v), int(float(w)), int(float(h)), int(float(d)))
        java[k] = java.get(k, 0) + 1
    py = {}
    for nome, k in ghast.UV.items():
        py[k] = py.get(k, 0) + ghast.COMPARTILHADAS.get(nome, 1)
    assert java == py
    m = re.search(r"COMPRIMENTOS = \{([\d, ]+)\}", texto)
    assert [int(x) for x in m.group(1).split(",")] == ghast.COMPRIMENTOS


def test_dentro_do_tamanho_e_sem_sobreposicao():
    larg, alt = ghast.DECLARADO
    peg = {n: comum.pegada(*k) for n, k in ghast.UV.items()}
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
    G.gerar(["ghast"], 1)
    assert abertos == []
