# -*- coding: utf-8 -*-
"""Os testes do gerador das texturas do DRAGÃO DEFORMADO (a especificação 08, seções 6.1 e 9.1; o molde do test_texturas_ghast.py; a frente
novo-dragao, 04/12/2026).

    python -m pytest lab/test_texturas_dragao.py -q -p no:cacheprovider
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
from texturas_nether import comum, dragao  # noqa: E402

RAIZ = os.path.dirname(AQUI)
JAVA = os.path.join(RAIZ, "mods", "criaturas", "src", "client", "java", "com", "devilsden", "criaturas", "client", "novas", "dragao",
                    "CamadaDoDragao.java")
APARENCIA = os.path.join(RAIZ, "mods", "criaturas", "src", "main", "java", "com", "devilsden", "criaturas", "novas", "aparencia",
                         "AparenciaDoDragao.java")


@pytest.fixture(scope="module")
def todas():
    return dragao.gerar(1)


def _lum(t):
    return comum.luma(t.tela.rgba[..., :3].astype(np.float64))


def _anel(tela, mascara, face, rotulos=(comum.PELE,), raio=3):
    s = tela.s
    ys, xs = np.nonzero(mascara)
    perto = np.zeros_like(mascara)
    for y, x in zip(ys, xs):
        perto[max(0, y - raio * s):y + raio * s + 1, max(0, x - raio * s):x + raio * s + 1] = True
    return perto & ~mascara & np.isin(tela.rot, rotulos) & tela.mascara_rect(face)


# 1. o módulo, o determinismo e o arquivo do mod
def test_o_modulo_entra_no_gerador():
    assert G.MODULOS["dragao"] is dragao
    assert dragao.CRIATURA == "dragao"


def test_deterministico(todas):
    outra = dragao.gerar(1)
    assert [t.bytes_png() for t in todas] == [t.bytes_png() for t in outra]


def test_conferir_o_arquivo_do_mod():
    assert G.main(["--so", "dragao", "--conferir"]) == 0


def test_as_texturas_batem_com_o_java():
    texto = open(APARENCIA, encoding="utf-8").read()
    assert int(re.search(r"TEXTURAS = (\d+);", texto).group(1)) == 8
    assert int(re.search(r"COUROS = (\d+);", texto).group(1)) == len(dragao.COUROS)


# 2. os tamanhos, o alfa e os nomes
def test_tamanhos_e_alfa(todas):
    assert [t.nome for t in todas] == ["dragao_%02d" % i for i in range(1, 9)]
    for t in todas:
        assert (t.imagem.width, t.imagem.height) == (256, 256)
        assert set(np.unique(t.tela.rgba[..., 3]).tolist()) <= {0, 255}


def test_cada_area_tem_pixels(todas):
    """Nenhuma parte do modelo fica sem pintura (o Missing não aparece, mas a parte vazia sumiria)."""
    for t in todas:
        for nome, (u, v, w, h, d) in dragao.UV.items():
            if h and d:
                rects = [f for f in comum.faces(u, v, w, h, d).values() if f[2] > 0 and f[3] > 0]
            else:
                rects = [dragao.area(nome)]
            for r in rects:
                m = t.tela.mascara_rect(r)
                assert (t.tela.rgba[m][:, 3] == 255).mean() >= (0.4 if not (h and d) else 0.95), (t.nome, nome, r)


# 3. as cores por número
def test_cores_da_paleta(todas):
    base = dragao.paleta()
    for t in todas:
        cores = np.array(list(base.values()) + list(t.tela.cores.values()), dtype=np.int16)
        for nome in t.tela.cores:
            assert any(nome.startswith(n) for n in base), nome
        op = t.tela.rgba[..., 3] == 255
        px = t.tela.rgba[op][:, :3].astype(np.int16)
        d = np.abs(px[:, None, :] - cores[None, :, :]).max(axis=2).min(axis=1)
        assert d.max() <= 24, (t.nome, int(d.max()))


def test_os_couros_da_especificacao(todas):
    esperados = {"Preto-escama": 28, "Vinho-podre": 44, "Pardo-queimado": 80, "Cinza-cadáver": 130}
    assert dragao.COUROS == list(esperados)
    for i, t in enumerate(todas):
        c = t.legenda["couro"]
        assert c["nome"] == dragao.COUROS[i // 2]
        assert abs(c["luma"] - esperados[c["nome"]]) <= 1


def test_a_veia_da_correcao_c1():
    """No Preto-escama e no Vinho-podre, a veia é a Carne-viva #B04A4F (a correção C1); nos outros, a Vermelho-ferida."""
    for nome, veia in (("Preto-escama", "Carne-viva"), ("Vinho-podre", "Carne-viva"), ("Pardo-queimado", "Vermelho-ferida"),
                       ("Cinza-cadáver", "Vermelho-ferida")):
        mem = comum.derivar(comum.PALETA_DAS_NOVAS[nome], dragao.MEMBRANA)
        assert dragao.cor_da_veia(mem)[0] == veia, nome
    assert comum.hexa(comum.PALETA_COMUM["Carne-viva"]) == "#B04A4F"


# 4. o contraste pela luma (o dono é daltônico; a régua é 30)
def test_contraste_das_veias(todas):
    for t in todas:
        lum = _lum(t)
        assert len(t.tela.veias) >= 10, t.nome
        for v in t.tela.veias:
            mem = v["membrana"] & (t.tela.rot == comum.PELE)
            veia = v["mascara"] & (t.tela.rot == comum.CICATRIZ)
            if veia.sum() < 3 or mem.sum() < 10:
                continue
            assert abs(float(lum[veia].mean()) - float(lum[mem].mean())) >= 30, t.nome


def test_contraste_das_marcas(todas):
    """Os olhos, as narinas, as escamas soltas, as garras e as costelas a >= 30 do que está em volta."""
    for t in todas:
        lum = _lum(t)
        tipos = {m["tipo"] for m in t.tela.marcas}
        assert {"olho", "narina", "garra", "costela"} <= tipos, (t.nome, tipos)
        for m in t.tela.marcas:
            rot = (comum.FERIDA_BORDA,) if m["tipo"] == "costela" else (comum.PELE,)
            anel = _anel(t.tela, m["mascara"], m["face"], rot)
            if anel.sum() < 3:
                continue
            assert abs(float(lum[m["mascara"]].mean()) - float(lum[anel].mean())) >= 30, (t.nome, m["tipo"])


def test_contraste_das_feridas(todas):
    for t in todas:
        lum = _lum(t)
        for f in t.tela.feridas:
            miolo = f["miolo"] & (t.tela.rot == comum.FERIDA_MIOLO)
            if miolo.sum() == 0:
                continue
            anel = _anel(t.tela, miolo, f["face"])
            if anel.sum() < 4:
                continue
            assert abs(float(lum[miolo].mean()) - float(lum[anel].mean())) >= 30, (t.nome, f["nome_miolo"])


def test_contraste_dos_buracos_das_asas(todas):
    for t in todas:
        lum = _lum(t)
        assert len(t.tela.buracos) >= 4, t.nome
        for b in t.tela.buracos:
            borda = b["borda"] & (t.tela.rot == comum.FERIDA_BORDA)
            anel = _anel(t.tela, borda, b["face"], raio=2)
            if borda.sum() < 2 or anel.sum() < 4:
                continue
            assert abs(float(lum[borda].mean()) - float(lum[anel].mean())) >= 30, (t.nome, b["nome_borda"])
            assert not (t.tela.rgba[b["buraco"]][:, 3] == 255).any()


def test_contraste_dos_chifres(todas):
    for t in todas:
        c = t.legenda["couro"]
        nome, rgb = dragao.cor_do_chifre(tuple(c["rgb"]))
        assert abs(float(comum.luma(rgb)) - c["luma"]) >= 30
        assert abs(float(comum.luma(comum.PALETA_COMUM["Dente-amarelado"])) - c["luma"]) >= 30  # as garras


def test_contraste_dos_dentes(todas):
    for t in todas:
        lum = _lum(t)
        assert len(t.tela.dentes) == 2
        for d in t.tela.dentes:
            g = float(lum[d["gengiva"]].mean())
            assert d["dentes"].any()
            assert float(lum[d["dentes"]].mean()) - g >= 70
            if d["podres"].any():
                assert float(lum[d["podres"]].mean()) - g >= 40


def test_as_membranas_tem_a_borda_recortada(todas):
    """A borda de trás (a primeira linha da área) tem alfa 0 em parte; a linha do osso (a última) é inteira."""
    for t in todas:
        for nome in dragao.UV:
            if not nome.startswith("membrana"):
                continue
            x, y, w, h = t.tela.px(dragao.area(nome))
            alfa = t.tela.rgba[y:y + h, x:x + w, 3]
            assert (alfa[0] == 0).mean() >= 0.3, (t.nome, nome)
            assert (alfa[h - 1] == 255).mean() >= 0.8, (t.nome, nome)
            if nome.endswith("_f"):
                assert (alfa == 0).mean() > (t.tela.rgba[t.tela.mascara_rect(dragao.area(nome[:-1] + "i"))][:, 3] == 0).mean(), nome


# 5. a variedade
def test_nenhum_par_quase_igual(todas):
    for i in range(len(todas)):
        for j in range(i + 1, len(todas)):
            a = todas[i].tela.rgba
            b = todas[j].tela.rgba
            ambos = (a[..., 3] == 255) | (b[..., 3] == 255)
            iguais = (np.all(a == b, axis=2) & ambos).sum() / ambos.sum()
            assert iguais <= 0.85, (todas[i].nome, todas[j].nome, iguais)


# 6. a UV bate com o Java e nenhuma área se sobrepõe
def test_uv_bate_com_o_java():
    texto = open(JAVA, encoding="utf-8").read()
    achados = re.findall(r"\.texOffs\((\d+), (\d+)\)\.addBox\(([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F, ([\d.]+)F, ([\d.]+)F, ([\d.]+)F", texto)
    java = {}
    for u, v, _x, _y, _z, w, h, d in achados:
        k = (int(u), int(v), int(float(w)), int(float(h)), int(float(d)))
        java[k] = java.get(k, 0) + 1
    py = {}
    for nome, k in dragao.UV.items():
        py[k] = py.get(k, 0) + dragao.COMPARTILHADAS.get(nome, 1)
    assert java == py
    assert int(re.search(r"LARGURA = (\d+);", texto).group(1)) == dragao.DECLARADO[0]
    assert int(re.search(r"ALTURA = (\d+);", texto).group(1)) == dragao.DECLARADO[1]


def test_dentro_do_tamanho_e_sem_sobreposicao():
    larg, alt = dragao.DECLARADO
    peg = {n: dragao.area(n) for n in dragao.UV}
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
    G.gerar(["dragao"], 1)
    assert abertos == []


# 8. as cores das novas (o teste da base, mantido)
def test_as_cores_das_novas_tem_a_luma_da_especificacao():
    lumas = {"Preto-escama": 28, "Vinho-podre": 44, "Pardo-queimado": 80, "Cinza-cadáver": 130, "Basalto-sujo": 57,
             "Pedra-de-telhado": 89, "Arenito-encardido": 127, "Calcário-claro": 161, "Mármore-encardido": 180, "Calcário-cinza": 139,
             "Granito-rosado-sujo": 116, "Pedra-de-túmulo": 93, "Musgo-seco": 103, "Musgo-seco-escuro": 73, "Musgo-seco-claro": 136}
    assert set(lumas) == set(comum.PALETA_DAS_NOVAS)
    for nome, esperada in lumas.items():
        assert abs(float(comum.luma(comum.PALETA_DAS_NOVAS[nome])) - esperada) <= 1, nome
    assert not set(comum.PALETA_DAS_NOVAS) & set(comum.PALETA_COMUM)
