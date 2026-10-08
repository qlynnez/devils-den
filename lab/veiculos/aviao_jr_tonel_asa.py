# -*- coding: utf-8 -*-
"""O TONEL DA ASA do jato_regional (5,25 m): a carenagem da barriga, as saídas sobre a asa, o trem principal (e o quebrado) e as cintas;
a "chefe" (o meio do avião).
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
META = {"tipo": "AVIAO_JR_TONEL_ASA", "categoria": "AVIAO", "familia": "jato_regional", "papel": "TONEL_ASA", "massa": 20.0, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {'cinta_frente': 0, 'cinta_tras': 1, 'trem_d': 1, 'trem_e': 1, 'trem_quebrado_d': 0, 'trem_quebrado_e': 0}}


def modelo():
    return jr.tonel_asa("aviao_jr_tonel_asa")
