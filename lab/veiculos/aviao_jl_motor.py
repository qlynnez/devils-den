# -*- coding: utf-8 -*-
"""O MOTOR do jato_largo (a nacele de Ø 3,0 x 5,75 m, o bocal e o pilone), em meia escala: o mesmo tipo dos dois lados (é
simétrico).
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
META = {"tipo": "AVIAO_JL_MOTOR", "categoria": "AVIAO", "familia": "jato_largo", "papel": "MOTOR", "massa": 22.0, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {}}


def modelo():
    return jl.motor("aviao_jl_motor")
