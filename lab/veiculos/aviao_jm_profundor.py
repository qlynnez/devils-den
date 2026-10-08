# -*- coding: utf-8 -*-
"""O PROFUNDOR do jato_medio (um lado; o outro é ele girado 180 graus): 5,6 m de envergadura, o diedro de 6 graus.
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
META = {"tipo": "AVIAO_JM_PROFUNDOR", "categoria": "AVIAO", "familia": "jato_medio", "papel": "PROFUNDOR", "massa": 3.0, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {}}


def modelo():
    return av.profundor("aviao_jm_profundor")
