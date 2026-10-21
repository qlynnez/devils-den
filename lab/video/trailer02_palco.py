# -*- coding: utf-8 -*-
"""O QUARTEIRÃO PALCO do Trailer 2 (21/10/2026): acha nos dados do mundo salvo uma rua com um carro de porta e porta-malas, uma caçamba
com tampa e uma vitrine de loja perto um do outro (os planos 1 a 6 do roteiro, docs/video/trailer-02-decoracoes.md).

    python lab/video/trailer02_palco.py MUNDO X0 Z0 X1 Z1 [--n 8]

Lê os blocos e as fichas da área (lab/video/nbt.py), sem o jogo aberto:
- os carros (as fichas devilsden_carros:carro) que têm as duas portas e o porta-malas no modelo (hatch, seda, picape, van...), de pé
  (rolagem e inclinação pequenas), com a porta do motorista (a esquerda) no lugar;
- as caçambas (devilsden_ruinas:cacamba_de_lixo) inteiras ou gastas: as que têm a tampa;
- as vidraças (devilsden_ruinas:vidraca) inteiras ou trincadas no térreo (até 3 blocos acima do chão da rua): a vitrine.
Cada caçamba vira um candidato com o carro e a vitrine mais perto; a nota soma as distâncias (o palco cabe num quadro de ~25 blocos).
Escreve a lista em <video>/trailer-02/palco.json e imprime os melhores.
"""
import json
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import nbt  # noqa: E402
import mundo as MU  # noqa: E402

SAIDA = os.path.join(os.path.expanduser("~"), ".devilsden-build-video", "video", "trailer-02")
COM_PORTAS = {"hatch", "seda", "picape", "picape_dupla", "van", "policia", "ambulancia"}
ALVOS = ("devilsden_ruinas:cacamba_de_lixo", "devilsden_ruinas:vidraca")


def varrer(m, x0, z0, x1, z1):
    """As caçambas com tampa, as vidraças do térreo e os carros de porta da área."""
    cacambas, vidros, carros = [], [], []
    for cx in range(x0 >> 4, ((x1 - 1) >> 4) + 1):
        for cz in range(z0 >> 4, ((z1 - 1) >> 4) + 1):
            c = m.chunk(cx, cz)
            if not c:
                continue
            for be in c.get("block_entities", []):
                if be.get("id") != "devilsden_carros:carro" or be.get("tipo", "") not in COM_PORTAS:
                    continue
                if abs(be.get("rolagem", 0.0)) > 15 or abs(be.get("inclinacao", 0.0)) > 15 or be.get("porta_faltando", -1) == 0:
                    continue
                carros.append(be)
            for s in c.get("sections", []):
                bs = s.get("block_states")
                if not bs:
                    continue
                nomes = [nbt.nome_do_estado(e) for e in bs["palette"]]
                quer = [i for i, n in enumerate(nomes) if n.startswith(ALVOS)]
                if not quer:
                    continue
                g = nbt.indices_da_secao(bs).reshape(16, 16, 16)        # [y][z][x]
                for i in quer:
                    n = nomes[i]
                    if n.startswith("devilsden_ruinas:cacamba_de_lixo") and "estado=inteira" not in n and "estado=gasta" not in n:
                        continue
                    if n.startswith("devilsden_ruinas:vidraca") and "estagio=inteiro" not in n and "estagio=trincado" not in n:
                        continue
                    for yy, zz, xx in zip(*np.nonzero(g == i)):
                        p = (cx * 16 + int(xx), s["Y"] * 16 + int(yy), cz * 16 + int(zz), n)
                        (cacambas if "cacamba" in n else vidros).append(p)
    return cacambas, vidros, carros


def main():
    nome = sys.argv[1]
    x0, z0, x1, z1 = (int(v) for v in sys.argv[2:6])
    n = int(MU.arg("n", "8"))
    pasta = nome if os.path.isdir(nome) else os.path.join(MU.SAVES, nome)
    m = nbt.Mundo(pasta)
    cacambas, vidros, carros = varrer(m, x0, z0, x1, z1)
    print(f"{len(cacambas)} caçambas com tampa, {len(vidros)} vidraças inteiras ou trincadas, {len(carros)} carros de porta de pé")
    V = np.array([(v[0], v[1], v[2]) for v in vidros], float) if vidros else np.zeros((0, 3))
    C = np.array([(c["x"] + c.get("dx", 0), c["y"], c["z"] + c.get("dz", 0)) for c in carros], float) if carros else np.zeros((0, 3))
    candidatos = []
    for cx, cy, cz, estado in cacambas:
        if not len(C) or not len(V):
            break
        dc = np.hypot(C[:, 0] - cx, C[:, 2] - cz) + 3 * np.abs(C[:, 1] - cy)
        # a vitrine do térreo: até 3 blocos acima do chão da caçamba
        terreo = (V[:, 1] >= cy) & (V[:, 1] <= cy + 3)
        if not terreo.any():
            continue
        dv = np.where(terreo, np.hypot(V[:, 0] - cx, V[:, 2] - cz), 1e9)
        ic, iv = int(np.argmin(dc)), int(np.argmin(dv))
        if dc[ic] > 30 or dv[iv] > 30:
            continue
        car = carros[ic]
        # quantas vidraças do térreo há perto da escolhida (a vitrine larga é melhor que a janela de um bloco)
        larga = int(np.sum(terreo & (np.hypot(V[:, 0] - V[iv, 0], V[:, 2] - V[iv, 2]) <= 3)))
        candidatos.append({"nota": round(float(dc[ic] + dv[iv] - 1.5 * min(larga, 6)), 1),
                           "cacamba": [cx, cy, cz], "cacamba_estado": estado,
                           "carro": [car["x"], car["y"], car["z"]], "carro_tipo": car.get("tipo"), "carro_rumo": round(car.get("rumo", 0.0), 1),
                           "carro_porta_aberta": car.get("porta_aberta", -1), "carro_ferrugem": car.get("ferrugem", 0),
                           "carro_dist": round(float(dc[ic]), 1),
                           "vitrine": [int(V[iv, 0]), int(V[iv, 1]), int(V[iv, 2])], "vitrine_estado": vidros[iv][3],
                           "vitrine_dist": round(float(dv[iv]), 1), "vitrine_largura": larga})
    candidatos.sort(key=lambda c: c["nota"])
    os.makedirs(SAIDA, exist_ok=True)
    with open(os.path.join(SAIDA, "palco.json"), "w", encoding="utf-8") as f:
        json.dump({"mundo": pasta, "area": [x0, z0, x1, z1], "candidatos": candidatos}, f, ensure_ascii=False, indent=1)
    for c in candidatos[:n]:
        print(c)


if __name__ == "__main__":
    main()
