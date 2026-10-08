# -*- coding: utf-8 -*-
"""A DERIVA do jato_medio (5,8 m acima da fuselagem): as peles, o bordo de ataque, o leme de direção e o topo; a pintura 2 em 6
padrões (a cauda é a tela da companhia, sem letra nem emblema).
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
META = {"tipo": "AVIAO_JM_DERIVA", "categoria": "AVIAO", "familia": "jato_medio", "papel": "DERIVA", "massa": 6.0, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {}}


def modelo():
    return av.deriva("aviao_jm_deriva")
