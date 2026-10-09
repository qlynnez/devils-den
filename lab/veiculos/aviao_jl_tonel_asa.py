# -*- coding: utf-8 -*-
"""O TONEL DA ASA do jato_largo (11 m): a carenagem da barriga, a porta 2 (a linha), o trem principal de truque de 4 rodas (os dois
lados, e o quebrado de cada lado) e as cintas. A origem dele é o meio do avião.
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
META = {"tipo": "AVIAO_JL_TONEL_ASA", "categoria": "AVIAO", "familia": "jato_largo", "papel": "TONEL_ASA", "massa": 70.0, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {'cinta_frente': 0, 'cinta_tras': 1, 'trem_d': 1, 'trem_e': 1, 'trem_quebrado_d': 0, 'trem_quebrado_e': 0}}


def modelo():
    return jl.tonel_asa("aviao_jl_tonel_asa")
