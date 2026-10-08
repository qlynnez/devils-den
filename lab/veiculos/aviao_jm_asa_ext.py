# -*- coding: utf-8 -*-
"""A ASA DE FORA do jato_medio (de 8,5 a 17,05 m): as peles, o bordo de ataque, o flap e o aileron, a ponta, as carenagens e a
ponta curva ("ponta_curva_cima" na esquerda, "ponta_curva_baixo" na direita).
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
META = {"tipo": "AVIAO_JM_ASA_EXT", "categoria": "AVIAO", "familia": "jato_medio", "papel": "ASA_EXT", "massa": 8.0, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {'carenagens_baixo': 1, 'carenagens_cima': 0, 'ponta_curva_baixo': 0, 'ponta_curva_cima': 1}}


def modelo():
    return av.asa_ext("aviao_jm_asa_ext")
