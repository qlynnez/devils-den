# -*- coding: utf-8 -*-
"""Os testes do gerador das texturas do ANJO ADORMECIDO (a especificação 08, seção 6.3, com a correção C3; o molde do
test_texturas_wither.py; a frente novo-anjo, 04/12/2026).

    python -m pytest lab/test_texturas_anjo.py -q -p no:cacheprovider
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
from texturas_nether import comum, anjo  # noqa: E402

RAIZ = os.path.dirname(AQUI)
JAVA = os.path.join(RAIZ, "mods", "criaturas", "src", "client", "java", "com", "devilsden", "criaturas", "client", "novas", "anjo",
                    "CamadaDoAnjo.java")


@pytest.fixture(scope="module")
def texturas():
    return anjo.gerar(1)


def test_o_modulo_entra_no_gerador():
    assert G.MODULOS["anjo"] is anjo
    assert anjo.CRIATURA == "anjo"


# 1. o determinismo
def test_deterministico(texturas):
    assert [t.bytes_png() for t in texturas] == [t.bytes_png() for t in anjo.gerar(1)]


def test_conferir_o_arquivo_do_mod():
    assert G.main(["--so", "anjo", "--conferir"]) == 0


# 2. os tamanhos e o alfa
def test_tamanhos_e_alfa(texturas):
    assert [t.nome for t in texturas] == ["anjo_%02d" % (i + 1) for i in range(8)]
    for t in texturas:
        assert (t.imagem.width, t.imagem.height) == (128, 64)
        assert set(np.unique(t.tela.rgba[..., 3]).tolist()) <= {0, 255}


def test_escala_2_dobra_o_png():
    t = anjo.gerar(2)[0]
    assert (t.imagem.width, t.imagem.height) == (256, 128)


# 3. as cores por número
def test_cores_da_paleta(texturas):
    base = anjo.paleta()
    for t in texturas:
        cores = np.array(list(base.values()) + list(t.tela.cores.values()), dtype=np.int16)
        for nome in t.tela.cores:
            assert any(nome.startswith(n) for n in base), nome
        op = t.tela.rgba[..., 3] == 255
        px = t.tela.rgba[op][:, :3].astype(np.int16)
        d = np.abs(px[:, None, :] - cores[None, :, :]).max(axis=2).min(axis=1)
        assert d.max() <= 24, (t.nome, int(d.max()))


def test_as_4_pedras_e_os_2_musgos(texturas):
    for i, t in enumerate(texturas):
        assert t.legenda["pedra"]["nome"] == anjo.PEDRAS[i // 2][0]
        assert t.legenda["nivel"] == anjo.NIVEIS[i % 2]
    for i in range(0, 8, 2):
        assert texturas[i + 1].legenda["musgo_px"] > 1.5 * texturas[i].legenda["musgo_px"], i


# 4. o contraste pela luma (o dono é daltônico)
def _lum(t):
    return comum.luma(t.tela.rgba[..., :3].astype(np.float64))


def test_musgo_a_30_da_pedra(texturas):
    for t in texturas:
        lum = _lum(t)
        pedra = float(lum[t.tela.rot == anjo.PEDRA].mean())
        musgo = float(lum[t.tela.rot == anjo.MUSGO].mean())
        assert abs(pedra - musgo) >= 30, (t.nome, round(pedra), round(musgo))


def test_sujeira_e_rachadura_a_30_da_pedra(texturas):
    for t in texturas:
        lum = _lum(t)
        pedra = float(lum[t.tela.rot == anjo.PEDRA].mean())
        for rot in (anjo.SUJEIRA, anjo.RACHADURA, anjo.TRACO):
            m = t.tela.rot == rot
            assert m.any(), (t.nome, rot)
            assert pedra - float(lum[m].mean()) >= 30, (t.nome, rot)


def test_a_fenda_c3(texturas):
    """A correção C3: a borda da fenda a >= 30 de luma da pedra e do miolo; sem par que sirva, sem borda."""
    for i, t in enumerate(texturas):
        lum = _lum(t)
        pedra = float(lum[t.tela.rot == anjo.PEDRA].mean())
        miolo = float(lum[t.tela.rot == anjo.FENDA_MIOLO].mean())
        borda = t.legenda["borda_da_fenda"]
        assert borda == anjo.borda_da_fenda(anjo.PEDRAS[i // 2][1])
        if borda is None:
            assert not (t.tela.rot == anjo.FENDA_BORDA).any()
            continue
        b = float(lum[t.tela.rot == anjo.FENDA_BORDA].mean())
        assert abs(b - pedra) >= 30 and abs(b - miolo) >= 30, t.nome


# 5. a variedade
def test_nenhum_par_quase_igual(texturas):
    for i in range(len(texturas)):
        for j in range(i + 1, len(texturas)):
            a = texturas[i].tela.rgba
            b = texturas[j].tela.rgba
            ambos = (a[..., 3] == 255) | (b[..., 3] == 255)
            assert (np.all(a == b, axis=2) & ambos).sum() / ambos.sum() <= 0.85


def test_as_penas_recortadas(texturas):
    """As penas têm vãos (o alfa 0) e a quebrada tem mais vão que a inteira."""
    for t in texturas:
        a = t.tela.rgba[..., 3] == 0
        vao = {n: (a & t.tela.mascara_rect(anjo._norte(n))).sum() for n in ("pena_1_e", "pena_quebrada_e")}
        assert vao["pena_1_e"] > 20 and vao["pena_quebrada_e"] > vao["pena_1_e"], t.nome


# 6. a UV bate com o Java e nenhuma área se sobrepõe
def test_uv_bate_com_o_java():
    texto = open(JAVA, encoding="utf-8").read()
    achados = re.findall(r"\.texOffs\((\d+), (\d+)\)\.addBox\(([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F, ([\d.]+)F, ([\d.]+)F, ([\d.]+)F", texto)
    java = {}
    for u, v, _x, _y, _z, w, h, d in achados:
        k = (int(u), int(v), int(float(w)), int(float(h)), int(float(d)))
        java[k] = java.get(k, 0) + 1
    py = {}
    for nome, k in anjo.UV.items():
        py[k] = py.get(k, 0) + anjo.NO_JAVA.get(nome, 1)
    assert java == py


def _area(k):
    u, v, w, h, d = k
    return (u, v, w, h) if d == 0 else comum.pegada(*k)


def test_dentro_do_tamanho_e_sem_sobreposicao():
    larg, alt = anjo.DECLARADO
    peg = {n: _area(k) for n, k in anjo.UV.items()}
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
    G.gerar(["anjo"], 1)
    G.gerar(["anjo"], 2)
    assert abertos == []


def test_as_cores_das_novas_tem_a_luma_da_especificacao():
    lumas = {"Preto-escama": 28, "Vinho-podre": 44, "Pardo-queimado": 80, "Cinza-cadáver": 130, "Basalto-sujo": 57,
             "Pedra-de-telhado": 89, "Arenito-encardido": 127, "Calcário-claro": 161, "Mármore-encardido": 180, "Calcário-cinza": 139,
             "Granito-rosado-sujo": 116, "Pedra-de-túmulo": 93, "Musgo-seco": 103, "Musgo-seco-escuro": 73, "Musgo-seco-claro": 136}
    assert set(lumas) == set(comum.PALETA_DAS_NOVAS)
    for nome, esperada in lumas.items():
        assert abs(float(comum.luma(comum.PALETA_DAS_NOVAS[nome])) - esperada) <= 1, nome
    assert not set(comum.PALETA_DAS_NOVAS) & set(comum.PALETA_COMUM)


# 8. a ponta partida dos tocos (a crítica de 05/12/2026, item 1): nada alternado texel a texel
def _xadrez(rot_face):
    """Há janela 2 x 2 alternada (as 2 diagonais iguais entre si e diferentes uma da outra) ou texel diferente de todos os vizinhos de lado?"""
    h, w = rot_face.shape
    for y in range(h - 1):
        for x in range(w - 1):
            a, b, c, d = rot_face[y, x], rot_face[y, x + 1], rot_face[y + 1, x], rot_face[y + 1, x + 1]
            if a == d and b == c and a != b:
                return True
    for y in range(h):
        for x in range(w):
            viz = [rot_face[y + dy, x + dx] for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)) if 0 <= x + dx < w and 0 <= y + dy < h]
            if viz and all(v != rot_face[y, x] for v in viz):
                return True
    return False


def test_os_tocos_sem_xadrez(texturas):
    for t in texturas:
        for parte, face in (("toco_antebraco", "baixo"), ("toco_asa", "cima")):
            fx, fy, fw, fh = anjo._faces(parte)[face]
            rach = (t.tela.rot[fy:fy + fh, fx:fx + fw] == anjo.RACHADURA).astype(int)
            assert rach.any(), (t.nome, parte)
            assert not _xadrez(rach), (t.nome, parte, rach.tolist())


def test_a_regra_do_xadrez_pega_o_defeito_antigo():
    """A regra pega o xadrez da 1ª versão (os texels (122-124, 28-30) do anjo_01: o preto e o claro alternados)."""
    antigo = np.array([[1, 0, 1], [0, 1, 0], [1, 0, 1]])
    assert _xadrez(antigo)
    assert not _xadrez(np.array([[0, 1, 0], [0, 1, 0], [0, 1, 1]]))
