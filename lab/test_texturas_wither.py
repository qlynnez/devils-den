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
    return [t for t in todas if not t.nome.endswith(wither.OLHOS_SUFIXO)]


@pytest.fixture(scope="module")
def olhos(todas):
    return [t for t in todas if t.nome.endswith(wither.OLHOS_SUFIXO)]


# 1. o determinismo
def test_deterministico(todas):
    outra = wither.gerar(1)
    assert [t.bytes_png() for t in todas] == [t.bytes_png() for t in outra]


def test_conferir_o_arquivo_do_mod():
    assert G.main(["--so", "wither", "--conferir"]) == 0


# 2. os tamanhos e o alfa
def test_tamanhos_e_alfa(todas):
    assert len(todas) == 16
    assert [t.nome for t in todas] == ["wither_%02d" % (i + 1) for i in range(8)] + ["wither_%02d_olhos" % (i + 1) for i in range(8)]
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
    for o in olhos:
        assert set(o.tela.cores) == {"Brasa", "Brasa-fraca"}, o.nome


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
    """As órbitas (Preto-fuligem) de cada variante a >= 30 de luma da borda em volta (o osso clareado x2 ou o Branco-osso), nos 4 ossos."""
    fr = wither._faces("head")["frente"]
    for i, t in enumerate(texturas):
        lum = _lum(t)
        for (ox, oy, ow, oh) in wither.rosto(i)["orbitas"]:
            dentro = t.tela.mascara_rect(wither._rel(fr, ox, oy, ow, oh)) & (t.tela.rot == comum.OLHO)
            anel = t.tela.mascara_rect(wither._rel(fr, ox - 1, oy - 1, ow + 2, oh + 2)) & ~t.tela.mascara_rect(wither._rel(fr, ox, oy, ow, oh))
            # o anel: o osso clareado ou, onde o pedaço que falta (P2) comeu a borda, a borda partida de Branco-osso
            anel &= t.tela.mascara_rect(fr) & np.isin(t.tela.rot, (comum.OSSO, comum.CICATRIZ))
            assert dentro.sum() > 0 and anel.sum() > 0
            assert float(lum[anel].mean()) - float(lum[dentro].mean()) >= 30, t.nome


def test_orbitas_assimetricas():
    """A correção 1 do crítico (04/12/2026): em cada variante, a órbita grande e a pequena têm tamanhos e alturas diferentes; a grande
    tem a rachadura até a borda de cima (a linha 0) e passa para o alto; as 8 variantes têm pelo menos 4 rostos diferentes."""
    rostos = set()
    for i in range(8):
        r = wither.rosto(i)
        (gx, gy, gw, gh), (px, py, pw, ph) = r["orbitas"]
        assert gw * gh > pw * ph and gy != py, i
        assert any(y == 0 for _, y in r["rachadura_frente"]) and len(r["rachadura_alto"]) >= 2, i
        rostos.add(tuple(map(tuple, r["orbitas"])))
    assert len(rostos) >= 4


def test_sem_gengiva_e_dentes_contra_a_boca(texturas):
    """A correção 1 (b): nenhuma Gengiva-escura (a faixa contínua era o "sorriso de batom"); a boca de lado a lado no fundo de
    Preto-fuligem; os dentes a >= 100 de luma do fundo escuro."""
    fr = wither._faces("head")["frente"]
    for t in texturas:
        assert "Gengiva-escura" not in t.tela.cores, t.nome
        lum = _lum(t)
        bx, by, bw, bh = wither.BOCA
        boca = t.tela.mascara_rect(wither._rel(fr, bx, by + 1, bw, bh - 1))
        assert (t.tela.rot[boca] == comum.BOCA).all(), t.nome
        fundo = float(lum[boca].mean())
        for d in t.tela.dentes:
            if d["dentes"].any():
                assert float(lum[d["dentes"]].mean()) - fundo >= 100, t.nome


def test_presas_passam_do_queixo(texturas):
    """A correção 1 (c): 2 ou 3 presas no plano de cima, que descem além da linha do queixo (o plano vai de y -3 a +4)."""
    for t in texturas:
        sup = t.tela.dentes[0]
        assert sup["para_baixo"] and 2 <= len(sup["presas"]) <= 3, t.nome
        for c in sup["presas"]:
            assert sup["comprimentos"][c] > wither.LINHA_DO_QUEIXO, (t.nome, c)
        normais = [v for k, v in sup["comprimentos"].items() if k not in sup["presas"]]
        assert normais and max(normais) <= 3, t.nome


def test_branco_so_encostado_no_escuro(texturas):
    """A correção 4: a borda de Branco-osso de toda rachadura encosta num pixel escuro dela (nada de ponto branco solto)."""
    for t in texturas:
        for f in t.tela.fraturas:
            if f["claro"].any():
                assert not (f["claro"] & ~wither._vizinhos4(f["escuro"])).any(), t.nome


def test_p1_e_p2_diferem_pela_forma(texturas):
    """A correção 8: o P2 tem o pedaço que falta VISÍVEL DE FRENTE (>= 6 pixels na face da frente); o P1, a carne seca em manchas
    grandes (>= 4 vezes a área do P2 do mesmo osso)."""
    for i in range(0, 8, 2):
        p1, p2 = texturas[i], texturas[i + 1]
        assert not p1.legenda["pedaco_que_falta"] and p2.legenda["pedaco_de_frente_px"] >= 6, p2.nome
        assert p1.legenda["carne_seca_px"] >= 4 * max(1, p2.legenda["carne_seca_px"]), (p1.nome, p2.nome)


def test_olhos_nas_orbitas(texturas, olhos):
    """A brasa de cada variante cai EXATAMENTE nas órbitas dela, e o resto da textura dos olhos é quase todo transparente."""
    fr = wither._faces("head")["frente"]
    for i, o in enumerate(olhos):
        for (ox, oy, ow, oh) in wither.rosto(i)["orbitas"]:
            m = o.tela.mascara_rect(wither._rel(fr, ox, oy, ow, oh))
            assert (o.tela.rgba[m, 3] == 255).all()
            assert (texturas[i].tela.rot[m] == comum.OLHO).all()
        assert int((o.tela.rgba[..., 3] == 255).sum()) <= 80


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
    assert len(texturas) == 8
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
