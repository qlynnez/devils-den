# -*- coding: utf-8 -*-
"""Os testes do gerador das texturas: gargula (a especificação 08, seção 6; o molde do test_texturas_wither.py).

A BASE (o ramo novo-base, 04/12/2026) só confere o esqueleto: o módulo existe, entra no gerador e ainda não escreve nada. A frente
tex-gargula troca estes testes pelos de verdade (o determinismo, os tamanhos, a paleta, o contraste >= 30 de luma, a UV = o Java).

    python -m pytest lab/test_texturas_gargula.py -q -p no:cacheprovider
"""
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)

import gera_texturas_nether as G  # noqa: E402
from texturas_nether import comum, gargula  # noqa: E402


def test_o_modulo_entra_no_gerador():
    assert G.MODULOS["gargula"] is gargula
    assert gargula.CRIATURA == "gargula"


def test_vazio_ate_a_frente():
    assert G.gerar(["gargula"], 1) == {"gargula": []}


def test_as_cores_das_novas_tem_a_luma_da_especificacao():
    lumas = {"Preto-escama": 28, "Vinho-podre": 44, "Pardo-queimado": 80, "Cinza-cadáver": 130, "Basalto-sujo": 57,
             "Pedra-de-telhado": 89, "Arenito-encardido": 127, "Calcário-claro": 161, "Mármore-encardido": 180, "Calcário-cinza": 139,
             "Granito-rosado-sujo": 116, "Pedra-de-túmulo": 93, "Musgo-seco": 103, "Musgo-seco-escuro": 73, "Musgo-seco-claro": 136}
    assert set(lumas) == set(comum.PALETA_DAS_NOVAS)
    for nome, esperada in lumas.items():
        assert abs(float(comum.luma(comum.PALETA_DAS_NOVAS[nome])) - esperada) <= 1, nome
    assert not set(comum.PALETA_DAS_NOVAS) & set(comum.PALETA_COMUM)
