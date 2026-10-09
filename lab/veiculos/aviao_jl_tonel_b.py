# -*- coding: utf-8 -*-
"""O TONEL "b" do jato_largo: o "a" com outras janelas cegas, a linha da porta do porão do lado direito e a antena de cima.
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
META = {"tipo": "AVIAO_JL_TONEL_B", "categoria": "AVIAO", "familia": "jato_largo", "papel": "TONEL", "massa": 32.0, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {'cinta_frente': 0, 'cinta_tras': 1}}


def modelo():
    return jl.tonel("aviao_jl_tonel_b", "b")
