# -*- coding: utf-8 -*-
"""A DERIVA do jato_regional (o topo a 9,75 m do chão): as peles, o bordo, o leme e o topo; a pintura 2 nas 4 variantes do jato_medio.
Proposta do agente (M4A2c, 08/10/2026); a geometria está em lab/veiculos/_jato_regional.py e a regra técnica (o desgaste, os
amassados) em lab/veiculos/_aviao.py.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _jato_regional as jr  # noqa: E402

# ⚠ um dicionário, não uma conta do _jato_regional: o gerador lê esta pasta enquanto o _aviao ainda carrega (o aviso do _trem.py)
META = {"tipo": "AVIAO_JR_DERIVA", "categoria": "AVIAO", "familia": "jato_regional", "papel": "DERIVA", "massa": 3.5, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {}}


def modelo():
    return jr.deriva("aviao_jr_deriva")
