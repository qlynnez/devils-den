# -*- coding: utf-8 -*-
"""A ASA do teco-teco (11,0 m de envergadura, as duas metades numa seção só, sem diedro; a mesma no triciclo e na bequilha): as
peles, o bordo de ataque, os flaps e os ailerons, as tampas das pontas; a lona rasgada é a forma "sem_coroa" do teto (as nervuras à
mostra).
Proposta do agente (M4A2b, 08/10/2026); as peças e as regras estão em lab/veiculos/_intermunicipal.py.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _intermunicipal as im  # noqa: E402

# ⚠ um dicionário, não uma conta do _intermunicipal: o gerador lê esta pasta enquanto o _aviao ainda carrega (o aviso do _trem.py)
# o "papel" da ficha é ASA_INTEIRA (o da seção na família é o TONEL_ASA: o FamiliasIntermunicipais): a asa inteira não é casca
# da fuselagem, e o lab/tipos_java.py não corta as caixas dela nas pontas da seção (em meia escala, cortava a corda pela metade)
META = {"tipo": "AVIAO_TT_ASA", "categoria": "AVIAO", "familia": "teco_teco", "papel": "ASA_INTEIRA", "massa": 0.2, "portas": 0,
        "fundoSemRodas": 0, "amassa": True, "extras": {}}


def modelo():
    return im.tt_asa("aviao_tt_asa")
