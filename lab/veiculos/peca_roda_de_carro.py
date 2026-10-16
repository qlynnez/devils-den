# -*- coding: utf-8 -*-
"""A RODA DE CARRO SOLTA (16/10/2026; o pedido do dono de 06/10/2026: "rodas, pneus e peças jogados perto"): a roda que saiu do
carro sem rodas, largada do lado dele, e o pneu solto no acostamento da rodovia e no pátio do posto. A roda dos carros de passeio:
62 cm (10 px; a do hatch tem 8, a da picape 10) e 25 cm de largura (4 px), de pé (o eixo em x). As rodas da ficha (o jogo): 0 o pneu
cheio, 1 o MURCHO (a borracha amassada, a peça desce 1,5 px), 2 SÓ O ARO (a peça desce o fundoSemRodas). De pé (rolagem 0) ou
deitada (rolagem ±90: a face do lado no chão). Quem sorteia é o JuntoDosCarros (mods/carros). Proposta do agente; as peças e o
disco estão em lab/veiculos/_peca_carro.py e _peca.py.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

# ⚠ um dicionário literal (o aviso do _trem.py: o gerador lê esta pasta enquanto a ajuda ainda carrega)
META = {
    "tipo": "PECA_RODA_DE_CARRO",
    "categoria": "PECA",
    "comprimento": 10,
    "largura": 4,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.02,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 2,
    "perfil": [[-5, 5, 10]],
    "amassa": False,
}


def modelo():
    import _peca as pc
    import _peca_carro as pcc
    import gera_carros as gc
    m = gc.Modelo("peca_roda_de_carro", lado=64)
    pcc.preparar(m)
    pcc.roda(m, "roda", 0.0, 5.0, 0.0, 5.0, 4.0, "roda")
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
