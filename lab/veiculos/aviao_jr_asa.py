# -*- coding: utf-8 -*-
"""A ASA do jato_regional (uma peça por lado, da raiz à ponta; o papel ASA_EXT): as peles, o bordo, o flap e o aileron, as carenagens e a
ponta curva (o acessório do lado).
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
META = {"tipo": "AVIAO_JR_ASA", "categoria": "AVIAO", "familia": "jato_regional", "papel": "ASA_EXT", "massa": 12.0, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {'carenagens_baixo': 1, 'carenagens_cima': 0, 'ponta_curva_baixo': 0, 'ponta_curva_cima': 1}}


def modelo():
    return jr.asa("aviao_jr_asa")
