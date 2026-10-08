# -*- coding: utf-8 -*-
"""O MOTOR do jato_regional (a nacele de 1,5 x 3,3 m e o pilone): o mesmo tipo dos dois lados (é simétrico).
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
META = {"tipo": "AVIAO_JR_MOTOR", "categoria": "AVIAO", "familia": "jato_regional", "papel": "MOTOR", "massa": 4.0, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {}}


def modelo():
    return jr.motor("aviao_jr_motor")
