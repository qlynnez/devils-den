# -*- coding: utf-8 -*-
"""O PROFUNDOR do jato_regional (um lado; 10,5 m de envergadura com os dois): o direito é o esquerdo girado 180 graus.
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
META = {"tipo": "AVIAO_JR_PROFUNDOR", "categoria": "AVIAO", "familia": "jato_regional", "papel": "PROFUNDOR", "massa": 1.5, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {}}


def modelo():
    return jr.profundor("aviao_jr_profundor")
