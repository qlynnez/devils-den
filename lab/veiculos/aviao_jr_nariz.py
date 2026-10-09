# -*- coding: utf-8 -*-
"""O NARIZ do jato_regional (9,6 m): o radome, a cabine com os vidros, as portas 1E e 1D (abrem), as primeiras janelas, o trem do nariz
(e o quebrado), o escorregador, a ESCADA EMBUTIDA da porta 1E e a cinta de trás.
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
META = {"tipo": "AVIAO_JR_NARIZ", "categoria": "AVIAO", "familia": "jato_regional", "papel": "NARIZ", "massa": 30.0, "portas": 3,
        "fundoSemRodas": 0, "amassa": True, "extras": {'cinta_tras': 1, 'escada_embutida': 0, 'escorregador': 0, 'trem': 1, 'trem_quebrado': 0}}


def modelo():
    return jr.nariz("aviao_jr_nariz")
