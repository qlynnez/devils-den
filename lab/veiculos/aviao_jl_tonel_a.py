# -*- coding: utf-8 -*-
"""O TONEL "a" do jato_largo (6,5 m de fuselagem reta; 3 a 5 por avião: o comprimento). A crítica, 12: duas variantes (esta e a
"b"), com as janelas cegas em lugares diferentes, e o giro de 180 graus sorteado pela montagem.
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
META = {"tipo": "AVIAO_JL_TONEL_A", "categoria": "AVIAO", "familia": "jato_largo", "papel": "TONEL", "massa": 32.0, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {'cinta_frente': 0, 'cinta_tras': 1}}


def modelo():
    return jl.tonel("aviao_jl_tonel_a", "a")
