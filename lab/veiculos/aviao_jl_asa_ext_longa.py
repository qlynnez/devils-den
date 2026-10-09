# -*- coding: utf-8 -*-
"""A ASA DE FORA LONGA do jato_largo (de 18,75 m até a ponta da asa de 60,3 m: o avião de 4 e de 5 tonéis, a crítica 20): as
peles, o bordo de ataque, o flap e o aileron, a ponta, as carenagens e a ALETA (o acessório "ponta_curva_cima" na esquerda,
"ponta_curva_baixo" na direita).
Proposta do agente (M4A2d, 08/10/2026); as peças e as regras estão em lab/veiculos/_jato_largo.py (e a base, em _aviao.py).
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _jato_largo as jl  # noqa: E402

# ⚠ um dicionário, não uma conta do _jato_largo: o gerador lê esta pasta enquanto o _jato_largo ainda carrega (o aviso do _trem.py)
META = {"tipo": "AVIAO_JL_ASA_EXT_LONGA", "categoria": "AVIAO", "familia": "jato_largo", "papel": "ASA_EXT", "massa": 12.0, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {'carenagens_baixo': 1, 'carenagens_cima': 0, 'ponta_curva_baixo': 0, 'ponta_curva_cima': 1}}


def modelo():
    return jl.asa("aviao_jl_asa_ext_longa", "longa")
