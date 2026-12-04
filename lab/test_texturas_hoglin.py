# -*- coding: utf-8 -*-
"""Os testes do gerador das texturas do HOGLIN (a especificação 06, seções 3.4 e 4.3; o molde do lab/test_texturas_nether.py).

    python -m pytest lab/test_texturas_hoglin.py -q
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
from texturas_nether import comum, hoglin  # noqa: E402

RAIZ = os.path.dirname(AQUI)
JAVA = os.path.join(RAIZ, "mods", "criaturas", "src", "client", "java", "com", "devilsden", "criaturas", "client", "nether", "hoglin",
                    "CamadaDoHoglin.java")


@pytest.fixture(scope="module")
def texturas():
    return hoglin.gerar(1)


# 1. o determinismo
def test_deterministico(texturas):
    outra = hoglin.gerar(1)
    assert [t.bytes_png() for t in texturas] == [t.bytes_png() for t in outra]


def test_conferir_o_arquivo_do_mod():
    assert G.main(["--so", "hoglin", "--conferir"]) == 0


# 2. os tamanhos e o alfa
def test_tamanhos_e_alfa(texturas):
    assert len(texturas) == 8
    for t in texturas:
        assert (t.imagem.width, t.imagem.height) == (128, 128)
        a = t.tela.rgba[..., 3]
        assert set(np.unique(a).tolist()) <= {0, 255}


def test_escala_2_dobra_o_png():
    t = hoglin.gerar(2)[0]
    assert (t.imagem.width, t.imagem.height) == (256, 256)


# 3. as cores por número: todo pixel opaco a até 24 por canal de uma cor da paleta ou de um tom derivado registrado
def test_cores_da_paleta(texturas):
    base = hoglin.paleta()
    for t in texturas:
        cores = np.array(list(base.values()) + list(t.tela.cores.values()), dtype=np.int16)
        for nome in t.tela.cores:
            assert any(nome.startswith(n) for n in base), nome
        op = t.tela.rgba[..., 3] == 255
        px = t.tela.rgba[op][:, :3].astype(np.int16)
        d = np.abs(px[:, None, :] - cores[None, :, :]).max(axis=2).min(axis=1)
        assert d.max() <= 24, (t.nome, int(d.max()))


def test_pustulas_no_maximo_2_por_cento(texturas):
    for t in texturas:
        assert (t.tela.rot == comum.PUS).sum() <= 0.02 * t.tela.rot.size


# 4. o contraste pela luma (o dono é daltônico)
def _anel_de(mascara, s, raio=3):
    H, W = mascara.shape
    ys, xs = np.nonzero(mascara)
    perto = np.zeros_like(mascara)
    yy, xx = np.mgrid[0:H, 0:W]
    for y, x in zip(ys, xs):
        perto |= (np.abs(yy - y) <= raio * s) & (np.abs(xx - x) <= raio * s)
    return perto & ~mascara


def test_contraste_das_feridas(texturas):
    for t in texturas:
        tela = t.tela
        s = tela.s
        lum = comum.luma(tela.rgba[..., :3].astype(np.float64))
        medidas = 0
        for f in tela.feridas:
            miolo = f["miolo"] & (tela.rot == comum.FERIDA_MIOLO)
            if miolo.sum() == 0:
                continue
            anel = _anel_de(miolo, s) & (tela.rot == comum.PELO) & tela.mascara_rect(f["face"])
            if anel.sum() < 4:
                continue
            dif = abs(float(lum[miolo].mean()) - float(lum[anel].mean()))
            assert dif >= 30, (t.nome, f["nome_miolo"], round(dif, 1))
            medidas += 1
        assert medidas >= 3, t.nome


def test_contraste_da_carne_aberta(texturas):
    """A carne exposta se lê pela clareza contra a pelagem (o miolo ou a borda a >= 30 de luma, para cima ou para baixo) e a borda se
    separa do miolo (>= 30): a régua dos dois sentidos da correção 3, na pelagem escura e na clara."""
    for t in texturas:
        tela = t.tela
        lum = comum.luma(tela.rgba[..., :3].astype(np.float64))
        assert len(tela.carnes) >= 2, t.nome
        for c in tela.carnes:
            dentro = c["dentro"] & (tela.rgba[..., 3] == 255)
            borda = c["borda"] & (tela.rot == comum.ESCORRIDO)
            pelo = _anel_de(c["dentro"] | c["borda"], tela.s, 2) & (tela.rot == comum.PELO) & tela.mascara_rect(c["face"])
            assert dentro.sum() > 0 and borda.sum() > 0 and pelo.sum() >= 4, t.nome
            ld, lb, lp = float(lum[dentro].mean()), float(lum[borda].mean()), float(lum[pelo].mean())
            assert max(abs(ld - lp), abs(lb - lp)) >= 30, (t.nome, round(ld), round(lb), round(lp))
            assert abs(ld - lb) >= 30, (t.nome, round(ld), round(lb))


def test_contraste_dos_dentes(texturas):
    for t in texturas:
        lum = comum.luma(t.tela.rgba[..., :3].astype(np.float64))
        # os 2 lados da cabeça, a frente da mandíbula, os 2 planos de baixo, os 2 de cima dos lados e a fileira de cima da frente (a caixa)
        assert len(t.tela.dentes) == 8
        for d in t.tela.dentes:
            g = float(lum[d["gengiva"]].mean())
            if d["dentes"].any():
                assert float(lum[d["dentes"]].mean()) - g >= 70
            if d["podres"].any():
                assert float(lum[d["podres"]].mean()) - g >= 40


def test_olho_leitoso_em_metade(texturas):
    com = [t.nome for t in texturas if "leitoso" in t.legenda["olhos"]]
    assert len(com) == 4, com
    # e em cada pelagem, uma com e uma sem
    assert {int(n[-2:]) - 1 for n in com} == {0, 3, 5, 6}


def test_padroes_de_ferida_distintos(texturas):
    """A correção 5 do crítico: o padrão A abre SÓ o flanco esquerdo até as costelas (as costelas pintadas lá, nenhuma no direito); o B não
    tem costela pintada em flanco nenhum e tem a carne no lombo (a faixa) e nos 2 flancos (as tiras)."""
    co = hoglin._faces("body")
    for i, t in enumerate(texturas):
        osso = t.tela.rot == comum.OSSO
        no_esq = (osso & t.tela.mascara_rect(co["esquerda"])).sum()
        no_dir = (osso & t.tela.mascara_rect(co["direita"])).sum()
        carne_cima = ((t.tela.rot == comum.FERIDA_BORDA) & t.tela.mascara_rect(co["cima"])).sum()
        if i % 2 == 0:
            assert no_esq >= 6 and no_dir == 0, (t.nome, no_esq, no_dir)
        else:
            assert no_esq == 0 and no_dir == 0, (t.nome, no_esq, no_dir)
            assert carne_cima >= 30, (t.nome, carne_cima)


def test_brilho_so_no_olho_leitoso(texturas):
    """O plano do olho que brilha (PROPOSTA): pintado só do lado do olho leitoso; nas outras, transparente."""
    ob = hoglin._faces("dd_olho_brilho")
    for t in texturas:
        a = t.tela.rgba[..., 3]
        for k, lado in ((0, "direita"), (1, "esquerda")):
            x, y, w, h = ob[lado]
            aceso = (a[y:y + h, x:x + w] == 255).all()
            apagado = (a[y:y + h, x:x + w] == 0).all()
            assert aceso if t.legenda["olhos"][k] == "leitoso" else apagado, (t.nome, lado)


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


# 6. a UV bate com o Java e nenhuma área se sobrepõe (fora as costelas, declaradas como compartilhadas)
def test_uv_bate_com_o_java():
    texto = open(JAVA, encoding="utf-8").read()
    achados = re.findall(r"\.texOffs\((\d+), (\d+)\)\.addBox\(([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F, ([\d.]+)F, ([\d.]+)F, ([\d.]+)F", texto)
    java = {}
    for u, v, _x, _y, _z, w, h, d in achados:
        k = (int(u), int(v), int(float(w)), int(float(h)), int(float(d)))
        java[k] = java.get(k, 0) + 1
    py = {}
    for nome, k in hoglin.UV.items():
        py[k] = py.get(k, 0) + hoglin.COMPARTILHADAS.get(nome, 1)
    assert java == py
    # nenhuma linha texOffs/addBox fora do formato (o teste não pode pular nenhuma caixa)
    assert len(re.findall(r"\.texOffs\(\d", texto)) == sum(py.values())


def test_dentro_do_tamanho_e_sem_sobreposicao():
    larg, alt = hoglin.DECLARADO
    peg = {n: comum.pegada(*k) for n, k in hoglin.UV.items()}
    for n, (x, y, w, h) in peg.items():
        assert x >= 0 and y >= 0 and x + w <= larg and y + h <= alt, n
    nomes = list(peg)
    for i in range(len(nomes)):
        for j in range(i + 1, len(nomes)):
            assert not comum.sobrepoe(peg[nomes[i]], peg[nomes[j]]), (nomes[i], nomes[j])


def test_as_faces_visiveis_pintadas(texturas):
    """Toda face das caixas cheias que o jogador vê está pintada (o alfa 255): sem buraco no corpo, na cabeça e nas pernas."""
    for t in texturas:
        a = t.tela.rgba[..., 3]
        for nome in ("body", "head", "right_front_leg", "left_front_leg", "right_hind_leg", "left_hind_leg", "dd_mandibula",
                     "dd_chifre_e_1", "dd_chifre_e_2", "dd_chifre_e_3", "dd_chifre_d_1", "dd_chifre_d_2", "dd_chifre_d_3", "dd_tumor"):
            for k, (x, y, w, h) in hoglin._faces(nome).items():
                assert (a[y:y + h, x:x + w] == 255).all(), (t.nome, nome, k)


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
    G.gerar(["hoglin"], 1)
    G.gerar(["hoglin"], 2)
    assert abertos == []
