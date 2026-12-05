# -*- coding: utf-8 -*-
"""Os testes do gerador das texturas da GÁRGULA (a especificação 08, seção 6.2; o molde do test_texturas_wither.py; a frente
novo-gargula, 04/12/2026): o determinismo, os arquivos iguais aos gerados, os tamanhos, o alfa 0 ou 255, a paleta, o contraste das
rachaduras (>= 30 de luma na pedra; o miolo aberto >= 36), os olhos, a UV igual à do Java e nada lido de fora.

    python -m pytest lab/test_texturas_gargula.py -q -p no:cacheprovider
"""
import os
import re
import sys

import numpy as np

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)

import gera_texturas_nether as G  # noqa: E402
from texturas_nether import comum, gargula  # noqa: E402

RAIZ = os.path.dirname(AQUI)
JAVA = os.path.join(RAIZ, "mods", "criaturas", "src", "client", "java", "com", "devilsden", "criaturas", "client", "novas", "gargula",
                    "CamadaDaGargula.java")
TEX = gargula.gerar(1)


def test_o_modulo_entra_no_gerador():
    assert G.MODULOS["gargula"] is gargula
    assert gargula.CRIATURA == "gargula"


def test_as_17_texturas_e_os_nomes():
    nomes = [t.nome for t in TEX]
    assert nomes == (["gargula_%02d" % (i + 1) for i in range(8)] + ["gargula_%02d_acordada" % (i + 1) for i in range(8)]
                     + ["gargula_olhos"])


def test_o_determinismo():
    outra = gargula.gerar(1)
    for a, b in zip(TEX, outra):
        assert a.bytes_png() == b.bytes_png(), a.nome


def test_os_arquivos_sao_os_gerados():
    for t in TEX:
        arq = G.caminho(t, "mod")
        assert os.path.isfile(arq), arq
        assert open(arq, "rb").read() == t.bytes_png(), "rode: python lab/gera_texturas_nether.py --so gargula (" + t.nome + ")"
    pasta = os.path.join(G.PASTA_MOD, "gargula")
    sobrando = {n for n in os.listdir(pasta) if n.endswith(".png")} - {t.nome + ".png" for t in TEX}
    assert not sobrando, sobrando


def test_o_tamanho_e_o_alfa():
    for t in TEX:
        assert t.imagem.size == (128, 64), t.nome
        a = t.tela.rgba[..., 3]
        assert set(np.unique(a)) <= {0, 255}, t.nome


def _base_da_cor(nome):
    return nome.split(" (")[0]


def test_a_paleta():
    pal = gargula.paleta()
    for t in TEX:
        for nome, rgb in t.tela.cores.items():
            base = _base_da_cor(nome)
            assert base in pal, (t.nome, nome)
            if base == nome:
                assert tuple(rgb) == tuple(pal[base]), (t.nome, nome)
            else:
                # os tons derivados em cadeia (a membrana x0,75 e a escura dela x0,88): um fator por vez, na ordem do nome
                esperado = tuple(pal[base])
                for a, b in re.findall(r"x(\d+),(\d+)", nome):
                    esperado = comum.derivar(esperado, float(a + "." + b))
                assert tuple(rgb) == esperado, (t.nome, nome)


def test_a_pedra_de_cada_textura():
    for i in range(8):
        nome, rgb = gargula.PEDRAS[i // 2]
        for t in (TEX[i], TEX[8 + i]):
            assert t.legenda["pedra"]["nome"] == nome
            assert tuple(t.tela.cores[nome]) == tuple(comum.PALETA_DAS_NOVAS[nome])


def test_o_contraste_das_rachaduras():
    for i in range(8):
        nome, rgb = gargula.PEDRAS[i // 2]
        pedra = float(comum.luma(rgb))
        rach = float(comum.luma(comum.derivar(rgb, gargula.RACHADURA)))
        assert pedra - rach >= 30, (nome, pedra - rach)
        miolo = gargula.MIOLO[nome]
        assert abs(pedra - float(comum.luma(comum.PALETA_COMUM[miolo]))) >= 36, (nome, miolo)
        assert TEX[i].tela.rachaduras, TEX[i].nome
        # a acordada: as mesmas rachaduras, abertas (mais pixels), com o miolo
        de_pedra = {p for r in TEX[i].tela.rachaduras for p in r}
        abertas = {p for r in TEX[8 + i].tela.rachaduras for p in r}
        assert de_pedra <= abertas and len(abertas) > len(de_pedra), TEX[i].nome
        assert (TEX[8 + i].tela.rot == comum.FERIDA_MIOLO).sum() >= len(abertas)


def test_a_pedra_e_a_acordada_so_diferem_nas_rachaduras_e_na_lingua():
    lx, ly, lw, lh = gargula._plano("lingua")
    for i in range(8):
        a = TEX[i].tela.rgba
        b = TEX[8 + i].tela.rgba
        dif = np.any(a != b, axis=2)
        dif[ly:ly + lh, lx:lx + lw] = False
        abertas = np.zeros_like(dif)
        for r in TEX[8 + i].tela.rachaduras:
            for (x, y) in r:
                abertas[y, x] = True
        assert not (dif & ~abertas).any(), TEX[i].nome


def test_os_olhos_de_pedra_sao_buracos_escuros():
    fx, fy, _, _ = gargula._faces("cabeca")["frente"]
    for t in TEX[:16]:
        for (x, y) in gargula.OLHOS_DA_FRENTE:
            assert tuple(t.tela.rgba[fy + y, fx + x, :3]) == comum.PALETA_COMUM["Preto-fuligem"], t.nome


def test_a_textura_dos_olhos():
    o = TEX[16]
    assert set(o.tela.cores) == {"Brasa", "Brasa-fraca"}
    fx, fy, _, _ = gargula._faces("cabeca")["frente"]
    for (x, y) in gargula.OLHOS_DA_FRENTE:
        assert tuple(o.tela.rgba[fy + y, fx + x, :3]) == comum.PALETA_COMUM["Brasa"]
    assert (o.tela.rgba[..., 3] == 255).sum() < 40


def test_a_uv_e_a_do_java():
    java = open(JAVA, encoding="utf-8").read()
    caixas = set()
    for m in re.finditer(r"texOffs\((\d+), (\d+)\)\.addBox\([^,]+, [^,]+, [^,]+, ([\d.]+)F, ([\d.]+)F, ([\d.]+)F", java):
        u, v = int(m.group(1)), int(m.group(2))
        w, h, d = (int(float(m.group(k))) for k in (3, 4, 5))
        caixas.add((u, v, w, h, d))
    assert caixas == set(gargula.UV.values())


def test_nada_cabe_por_cima():
    pegadas = []
    for nome, uv in gargula.UV.items():
        pegadas.append((nome, comum.pegada(*uv) if uv[4] else uv[:4]))
    for i, (a, pa) in enumerate(pegadas):
        assert pa[0] + pa[2] <= 128 and pa[1] + pa[3] <= 64, a
        for b, pb in pegadas[i + 1:]:
            assert not comum.sobrepoe(pa, pb), (a, b)


def test_nada_da_mojang():
    fonte = open(gargula.__file__, encoding="utf-8").read()
    assert "open(" not in fonte and "Image.open" not in fonte and "minecraft" not in fonte.lower()


def test_as_cores_das_novas_tem_a_luma_da_especificacao():
    lumas = {"Preto-escama": 28, "Vinho-podre": 44, "Pardo-queimado": 80, "Cinza-cadáver": 130, "Basalto-sujo": 57,
             "Pedra-de-telhado": 89, "Arenito-encardido": 127, "Calcário-claro": 161, "Mármore-encardido": 180, "Calcário-cinza": 139,
             "Granito-rosado-sujo": 116, "Pedra-de-túmulo": 93, "Musgo-seco": 103, "Musgo-seco-escuro": 73, "Musgo-seco-claro": 136}
    assert set(lumas) == set(comum.PALETA_DAS_NOVAS)
    for nome, esperada in lumas.items():
        assert abs(float(comum.luma(comum.PALETA_DAS_NOVAS[nome])) - esperada) <= 1, nome
    assert not set(comum.PALETA_DAS_NOVAS) & set(comum.PALETA_COMUM)
