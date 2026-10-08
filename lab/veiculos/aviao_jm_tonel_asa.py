# -*- coding: utf-8 -*-
"""O TONEL DA ASA do jato_medio (6,0 m): a carenagem da barriga, as saídas sobre a asa, o trem principal (os dois lados, e o
quebrado de cada lado) e as cintas. A origem dele é o meio do avião.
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
META = {"tipo": "AVIAO_JM_TONEL_ASA", "categoria": "AVIAO", "familia": "jato_medio", "papel": "TONEL_ASA", "massa": 30.0, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {'cinta_frente': 0, 'cinta_tras': 1, 'trem_d': 1, 'trem_e': 1, 'trem_quebrado_d': 0, 'trem_quebrado_e': 0}}


def modelo():
    return av.tonel_asa("aviao_jm_tonel_asa")
