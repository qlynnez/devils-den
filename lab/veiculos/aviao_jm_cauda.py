# -*- coding: utf-8 -*-
"""A CAUDA do jato_medio (12,8 m): o anel reto com as portas de trás (a linha) e as últimas janelas, o cone que sobe e a saída da
unidade auxiliar.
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
META = {"tipo": "AVIAO_JM_CAUDA", "categoria": "AVIAO", "familia": "jato_medio", "papel": "CAUDA", "massa": 28.0, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {'cinta_frente': 0}}


def modelo():
    return av.cauda("aviao_jm_cauda")
