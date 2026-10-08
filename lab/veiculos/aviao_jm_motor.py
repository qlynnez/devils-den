# -*- coding: utf-8 -*-
"""O MOTOR do jato_medio (a nacele de 2,2 x 4,4 m e o pilone): o mesmo tipo dos dois lados (é simétrico).
Proposta do agente (M4A2a, 08/10/2026); as peças e as regras estão em lab/veiculos/_aviao.py.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _aviao as av  # noqa: E402

# ⚠ um dicionário, não uma conta do _aviao: o gerador lê esta pasta enquanto o _aviao ainda carrega (o aviso do _trem.py)
META = {"tipo": "AVIAO_JM_MOTOR", "categoria": "AVIAO", "familia": "jato_medio", "papel": "MOTOR", "massa": 7.0, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {}}


def modelo():
    return av.motor("aviao_jm_motor")
