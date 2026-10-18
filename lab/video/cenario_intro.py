# -*- coding: utf-8 -*-
"""O CENÁRIO DA INTRODUÇÃO do Reel 01 (17/10/2026): o mundo de antes, em blocos do Minecraft comum (o dono: a introdução "não
precisa ser cena dentro do jogo"). Um quarto de madeira com a janela para o norte, o campo de trigo lá fora com a cerca, as árvores
e os morros; o cogumelo da explosão fica no Blender (volume), longe, no horizonte.

O cenário é montado aqui como um mundo (a grade de blocos com os estados do jogo) e passa pelo MESMO montador do importador
(lab/video/mundo.py: os modelos e as texturas do jogo, as faces escondidas cortadas, o atlas): sai igual a um mundo importado.

    python lab/video/cenario_intro.py            escreve C:\\Users\\pedro\\.devilsden-build\\video\\mundo\\intro_casa\\intro_casa.npz

O eixo é o do jogo: x leste, y para cima, z sul. A janela fica na parede norte (z = 0) e a câmera anda de z 5 para z 1, olhando
para o norte (o yaw 180). O chão de grama tem o topo em y 63.
"""
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import assets as A  # noqa: E402
import mundo as M  # noqa: E402

X0, X1 = -140, 141
Z0, Z1 = -230, 61
Y0, Y1 = 50, 90
CHAO = 63


class Grade:
    def __init__(self):
        self.ids = np.zeros((X1 - X0, Y1 - Y0, Z1 - Z0), np.int32)
        self.paleta = ["minecraft:air"]
        self.indice = {"minecraft:air": 0}

    def id(self, estado):
        if estado not in self.indice:
            self.indice[estado] = len(self.paleta)
            self.paleta.append(estado)
        return self.indice[estado]

    def pos(self, x, y, z, estado):
        if X0 <= x < X1 and Y0 <= y < Y1 and Z0 <= z < Z1:
            self.ids[x - X0, y - Y0, z - Z0] = self.id(estado)

    def caixa(self, x0, y0, z0, x1, y1, z1, estado):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                for z in range(z0, z1 + 1):
                    self.pos(x, y, z, estado)

    def get(self, x, y, z):
        if X0 <= x < X1 and Y0 <= y < Y1 and Z0 <= z < Z1:
            return self.paleta[self.ids[x - X0, y - Y0, z - Z0]]
        return "minecraft:air"


def altura(x, z):
    """O relevo: plano perto da casa e do campo; os morros mansos ao longe."""
    d = max(abs(x) - 50, -z - 80, 0)
    if d <= 0:
        return CHAO
    k = min(1.0, d / 60.0)
    h = 2.5 * np.sin(x / 23.0) + 2.0 * np.cos(z / 31.0) + 3.0 * np.sin((x + z) / 47.0) + 4.0 * k
    return CHAO + int(round(max(0.0, h) * k))


def montar(g, semente=17):
    rng = np.random.default_rng(semente)
    # ------------------------------------------------------------------ o chão
    for x in range(X0, X1):
        for z in range(Z0, Z1):
            h = altura(x, z)
            g.caixa(x, Y0, z, x, h - 3, z, "minecraft:stone")
            g.caixa(x, h - 2, z, x, h - 1, z, "minecraft:dirt")
            g.pos(x, h, z, "minecraft:grass_block[snowy=false]")
    # ------------------------------------------------------------------ o campo de trigo (ao norte da casa)
    for x in range(-34, 35):
        for z in range(-62, -9):
            if (x + 34) % 9 == 4:
                g.pos(x, CHAO, z, "minecraft:dirt_path")
                continue
            g.pos(x, CHAO, z, "minecraft:farmland[moisture=7]")
            idade = 7 if rng.random() > 0.06 else int(rng.integers(5, 7))
            g.pos(x, CHAO + 1, z, f"minecraft:wheat[age={idade}]")
    # a cerca em volta do campo
    for x in range(-36, 37):
        for z in (-64, -7):
            if z == -7 and -2 <= x <= 2:
                continue
            leste = "true" if x < 36 else "false"
            oeste = "true" if x > -36 else "false"
            g.pos(x, CHAO + 1, z, f"minecraft:oak_fence[east={leste},north=false,south=false,waterlogged=false,west={oeste}]")
    for z in range(-63, -7):
        for x in (-36, 36):
            g.pos(x, CHAO + 1, z, "minecraft:oak_fence[east=false,north=true,south=true,waterlogged=false,west=false]")
    for x in (-36, 36):
        for z in (-64, -7):
            leste = "true" if x == -36 else "false"
            oeste = "true" if x == 36 else "false"
            norte = "true" if z == -7 else "false"
            sul = "true" if z == -64 else "false"
            g.pos(x, CHAO + 1, z, f"minecraft:oak_fence[east={leste},north={norte},south={sul},waterlogged=false,west={oeste}]")
    # o caminho de terra da porta da cerca até a casa
    for z in range(-8, 0):
        for x in (-1, 0, 1):
            g.pos(x, CHAO, z, "minecraft:dirt_path")
    # ------------------------------------------------------------------ as árvores e o capim
    def arvore(x, z):
        h = altura(x, z)
        tronco = int(rng.integers(4, 7))
        for y in range(h + 1, h + 1 + tronco):
            g.pos(x, y, z, "minecraft:oak_log[axis=y]")
        topo = h + tronco
        for dx in range(-3, 4):
            for dz in range(-3, 4):
                for dy in range(-2, 3):
                    r = dx * dx + dz * dz + (dy * 1.4) ** 2
                    if r <= 7.5 + rng.random() * 2 and g.get(x + dx, topo + dy, z + dz) == "minecraft:air":
                        g.pos(x + dx, topo + dy, z + dz, "minecraft:oak_leaves[distance=1,persistent=true,waterlogged=false]")

    for x, z in ((-48, -30), (44, -45), (-60, -95), (25, -120), (-20, -150), (70, -80), (-90, -60), (95, -140), (-110, -170), (8, -190),
                 (52, -170), (-70, 10), (60, 15), (-45, 40)):
        arvore(x, z)
    for _ in range(2600):
        x = int(rng.integers(X0, X1))
        z = int(rng.integers(Z0, Z1))
        h = altura(x, z)
        if g.get(x, h, z).startswith("minecraft:grass_block") and g.get(x, h + 1, z) == "minecraft:air":
            r = rng.random()
            estado = "minecraft:grass" if r < 0.8 else "minecraft:dandelion" if r < 0.88 else "minecraft:poppy" if r < 0.95 else "minecraft:cornflower"
            g.pos(x, h + 1, z, estado)
    # ------------------------------------------------------------------ a casa (o quarto de madeira)
    x0, x1, z0, z1 = -4, 4, 0, 7
    piso, teto = CHAO, CHAO + 5
    g.caixa(x0, piso, z0, x1, piso, z1, "minecraft:spruce_planks")
    for y in range(piso + 1, teto):
        for x in range(x0, x1 + 1):
            g.pos(x, y, z0, "minecraft:oak_planks")
            g.pos(x, y, z1, "minecraft:oak_planks")
        for z in range(z0, z1 + 1):
            g.pos(x0, y, z, "minecraft:oak_planks")
            g.pos(x1, y, z, "minecraft:oak_planks")
    for x, z in ((x0, z0), (x1, z0), (x0, z1), (x1, z1)):
        g.caixa(x, piso + 1, z, x, teto - 1, z, "minecraft:oak_log[axis=y]")
    g.caixa(x0, teto, z0, x1, teto, z1, "minecraft:oak_planks")
    for x in range(x0 - 1, x1 + 2):
        for z in range(z0 - 1, z1 + 2):
            g.pos(x, teto + 1, z, "minecraft:dark_oak_slab[type=bottom,waterlogged=false]")
    # a viga do teto
    for z in range(z0 + 1, z1):
        g.pos(0, teto - 1, z, "minecraft:stripped_oak_log[axis=z]")
    # a janela da parede norte: 3 de largura, 2 de altura (x -1..1, y piso+2..piso+3). O VÃO fica aberto na grade: a vidraça é
    # montada no Blender em peças soltas (lab/video/reel01_intro.py), para estourar na onda de choque
    for x in (-1, 0, 1):
        for y in (piso + 2, piso + 3):
            g.pos(x, y, z0, "minecraft:air")
    # os móveis: a mesa perto da janela com o vaso, a estante, a lanterna no teto, o tapete
    g.pos(2, piso + 1, 1, "minecraft:oak_fence[east=false,north=false,south=false,waterlogged=false,west=false]")
    g.pos(2, piso + 2, 1, "minecraft:oak_pressure_plate[powered=false]")
    g.pos(-2, piso + 1, 1, "minecraft:potted_poppy")
    g.pos(-3, piso + 1, 4, "minecraft:bookshelf")
    g.pos(-3, piso + 2, 4, "minecraft:bookshelf")
    g.pos(-3, piso + 1, 5, "minecraft:bookshelf")
    g.pos(3, piso + 1, 5, "minecraft:barrel[facing=up,open=false]")
    g.pos(0, teto - 1, 3, "minecraft:lantern[hanging=true,waterlogged=false]")
    for x in (-1, 0, 1):
        for z in (3, 4):
            g.pos(x, piso + 1, z, "minecraft:red_carpet")
    g.pos(1, piso + 1, 6, "minecraft:crafting_table")


def main():
    g = Grade()
    montar(g)
    assets = A.Assets()
    texs = M.Texturas(assets)
    log = []
    malha, contagem, sem_modelo = M.montar_malha(assets, g.ids, g.paleta, X0, Y0, Z0, texs, log)
    nome = "intro_casa"
    saida = os.path.join(M.SAIDA, nome)
    resumo = {"cenario": "a introdução do Reel 01 (o mundo de antes)", "area": [X0, Y0, Z0, X1, Y1, Z1], "origem": [X0, Y0, Z0],
              "blocos": len(contagem), "sem_modelo": sorted(sem_modelo)}
    M.escrever(saida, nome, malha, texs, None, (X0, Y0, Z0), resumo)
    print(f"{nome}: {resumo['faces']} faces, {resumo['texturas']} texturas -> {saida}")
    for l in log:
        print("  " + l)


if __name__ == "__main__":
    main()
