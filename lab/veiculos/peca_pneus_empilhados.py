# -*- coding: utf-8 -*-
"""OS PNEUS EMPILHADOS (16/10/2026; o pedido do dono de 06/10/2026: "rodas, pneus e peças jogados perto"): a pilha de pneus velhos
encostada na parede do posto (a conveniência, a oficina) ou nos pneus e tambores do pátio, do lado de fora: de 2 a 5 pneus de carro
deitados (o eixo em y), um em cima do outro, cada um meio fora do de baixo (nada com cara de padrão), sem o aro (o furo do meio
escuro). Os 2 de baixo sempre; o 3º, o 4º e o 5º são acessórios (pneu_3, pneu_4, pneu_5: quem sorteia é o JuntoDosCarros, sempre de
baixo para cima). O pneu de 62 cm (10 px, o da roda solta) e 25 cm de altura (4 px). Proposta do agente; a ajuda está em
lab/veiculos/_peca_carro.py.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

META = {
    "tipo": "PECA_PNEUS_EMPILHADOS",
    "categoria": "PECA",
    "comprimento": 10,
    "largura": 11,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.1,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 0,
    "extras": {"pneu_3": 0.6, "pneu_4": 0.4, "pneu_5": 0.2},
    "perfil": [[-5, 5, 8]],
    "amassa": False,
}

# o deslocamento de cada pneu (x, z), de baixo para cima: cada um meio fora do de baixo
DESLOCAMENTOS = [(0.0, 0.0), (1.0, 0.0), (0.0, -1.0), (1.0, 1.0), (0.0, 0.0)]
ALTO = 4.0


def modelo():
    import _peca as pc
    import _peca_carro as pcc
    import gera_carros as gc
    m = gc.Modelo("peca_pneus_empilhados", lado=64)
    pcc.preparar(m)
    for i, (dx, dz) in enumerate(DESLOCAMENTOS):
        grupo = "carro" if i < 2 else f"extra_pneu_{i + 1}"
        if i >= 2:
            m.grupo(grupo, (0, 0, 0))
        pcc.pneu_deitado(m, f"pneu{i}", dx - 0.5, i * ALTO, dz, 5.0, ALTO, "pneu", grupo)
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
