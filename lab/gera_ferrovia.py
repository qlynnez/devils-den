# -*- coding: utf-8 -*-
"""GERA os JSON da ferrovia (M4A1a, a bitola larga e o bloco unico que o dono pediu em 07/10/2026): os blockstates, os
modelos de bloco e de item e as tabelas de loot dos blocos do mod Ruinas que NAO tem modelo feito em codigo (o lastro e
o cascalho em camadas, o painel da passagem e a laje dele, a trelica) e os modelos de item dos que tem (o trilho, o
para-choque e o trilho solto apontam para os modelos "block/ferrovia/..." que o ModelosDosTrilhos responde, sem arquivo).
As texturas saem de lab/gera_texturas.py ("a ferrovia"); a geometria do trilho, de GeometriaDoTrilho (mods/ruinas).

*** AS CONVENCOES ***
- O lastro e o cascalho sao como a neve (o snow_height do jogo, mas firmes): "camadas" de 1 a 8, cada uma 2 px; a 8 e' o
  bloco cheio. O item mostra o bloco cheio.
- A trelica e' um painel de 1 px no meio do bloco, ao longo de x; o eixo z gira o modelo 90 graus. A face de tras le a
  textura espelhada, para a barra subir para o mesmo lado do mundo nas duas faces. A convencao e' pelo MUNDO: a "sobe"
  sobe para +x no eixo x e para +z no eixo z (o y = 90 leva +x para +z); vista de +z (eixo x) ou de -x (eixo z), sobe
  para a direita.
- O trilho, a curva, a passagem de nivel, o para-choque e o trilho solto nao tem blockstate em JSON: quem resolve e' o
  BlockStateResolver do ModelosDosTrilhos. O trilho e o para-choque nao soltam nada (a sucata e' o M4c): sem loot.
- O lastro e o cascalho INCLINADOS (a beira da via, 08/10/2026: o topo pelos 4 cantos da coluna, CamadaInclinada) tambem
  sao do ModelosDosTrilhos, sem blockstate em JSON e sem item; aqui, so' a tabela de loot: as camadas do bloco base pelo
  nivel (o canto mais baixo, de 1 a 16 px): uma camada a cada 2 px, arredondando para cima.
- A conferencia do fim reprova o estado sem chave, o modelo citado que nao existe e a textura que nao existe.

    python lab/gera_ferrovia.py
"""
import itertools
import json
import os

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DESTINO = os.path.join(RAIZ, "mods", "ruinas", "src", "main", "resources")
ASSETS = os.path.join(DESTINO, "assets", "devilsden_ruinas")
LOOT = os.path.join(DESTINO, "data", "devilsden_ruinas", "loot_tables", "blocks")
NS = "devilsden_ruinas:"
ESCRITOS = {"blockstates": [], "block": [], "item": [], "loot": []}


def escrever(pasta, nome, obj, tipo):
    os.makedirs(pasta, exist_ok=True)
    with open(os.path.join(pasta, nome + ".json"), "w", encoding="utf-8", newline="\n") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")
    ESCRITOS[tipo].append(nome)


def modelo(nome, obj):
    escrever(os.path.join(ASSETS, "models", "block"), nome, obj, "block")


def estados(nome, obj):
    escrever(os.path.join(ASSETS, "blockstates"), nome, obj, "blockstates")


def item(nome, obj):
    escrever(os.path.join(ASSETS, "models", "item"), nome, obj, "item")


def loot(nome, entradas):
    escrever(LOOT, nome, {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": entradas,
                                                                  "conditions": [{"condition": "minecraft:survives_explosion"}]}]}, "loot")


def tex(nome):
    return NS + "block/" + nome


# =================================================================================== as camadas
def camadas(nome):
    """O lastro e o cascalho: 7 modelos de camada (como o snow_height do jogo) e o bloco cheio."""
    modelo(nome, {"parent": "minecraft:block/cube_all", "textures": {"all": tex(nome)}})
    variantes = {}
    for n in range(1, 9):
        if n < 8:
            alto = 2 * n
            lado = {"uv": [0, 16 - alto, 16, 16], "texture": "#texture"}
            modelo(f"{nome}_camadas_{n}", {"parent": "minecraft:block/thin_block", "textures": {"particle": tex(nome), "texture": tex(nome)},
                                          "elements": [{"from": [0, 0, 0], "to": [16, alto, 16], "faces": {
                                              "down": {"uv": [0, 0, 16, 16], "texture": "#texture", "cullface": "down"},
                                              "up": {"uv": [0, 0, 16, 16], "texture": "#texture"},
                                              **{d: dict(lado, cullface=d) for d in ("north", "south", "west", "east")}}}]})
        variantes[f"camadas={n}"] = {"model": NS + "block/" + (nome if n == 8 else f"{nome}_camadas_{n}")}
    estados(nome, {"variants": variantes})
    item(nome, {"parent": NS + "block/" + nome})
    # quebrou: volta uma camada por camada (como a neve com toque de seda)
    funcoes = [{"function": "minecraft:set_count", "count": float(n), "add": False, "conditions": [{
        "condition": "minecraft:block_state_property", "block": NS + nome, "properties": {"camadas": str(n)}}]} for n in range(2, 9)]
    loot(nome, [{"type": "minecraft:item", "name": NS + nome, "functions": funcoes + [{"function": "minecraft:explosion_decay"}]}])


def inclinado(nome, base):
    """O lastro ou o cascalho inclinado: solta as camadas do bloco base, uma a cada 2 px do nivel (o canto mais baixo)."""
    funcoes = [{"function": "minecraft:set_count", "count": float((n + 1) // 2), "add": False, "conditions": [{
        "condition": "minecraft:block_state_property", "block": NS + nome, "properties": {"nivel": str(n)}}]} for n in range(3, 17)]
    loot(nome, [{"type": "minecraft:item", "name": NS + base, "functions": funcoes + [{"function": "minecraft:explosion_decay"}]}])


# ===================================================================================== a passagem
def passagem():
    """O painel de borracha e concreto da passagem de nivel (as colunas da pista que nao sao do dono) e a laje dele."""
    modelo("passagem", {"parent": "minecraft:block/cube_all", "textures": {"all": tex("passagem")}})
    estados("passagem", {"variants": {"": {"model": NS + "block/passagem"}}})
    item("passagem", {"parent": NS + "block/passagem"})
    loot("passagem", [{"type": "minecraft:item", "name": NS + "passagem"}])
    t = {"bottom": tex("passagem"), "top": tex("passagem"), "side": tex("passagem")}
    modelo("laje_de_passagem", {"parent": "minecraft:block/slab", "textures": t})
    modelo("laje_de_passagem_top", {"parent": "minecraft:block/slab_top", "textures": t})
    estados("laje_de_passagem", {"variants": {"type=bottom": {"model": NS + "block/laje_de_passagem"},
                                              "type=double": {"model": NS + "block/passagem"},
                                              "type=top": {"model": NS + "block/laje_de_passagem_top"}}})
    item("laje_de_passagem", {"parent": NS + "block/laje_de_passagem"})
    loot("laje_de_passagem", [{"type": "minecraft:item", "name": NS + "laje_de_passagem", "functions": [
        {"function": "minecraft:set_count", "count": 2.0, "add": False, "conditions": [{
            "condition": "minecraft:block_state_property", "block": NS + "laje_de_passagem", "properties": {"type": "double"}}]},
        {"function": "minecraft:explosion_decay"}]}])


# ====================================================================================== a trelica
def trelica():
    """O painel da trelica: SOBE, DESCE (a mesma textura espelhada) e CRUZ, ao longo de x; o eixo z gira 90."""
    direita, espelho = [0, 0, 16, 16], [16, 0, 0, 16]
    for peca, textura, sul, norte in (("sobe", "trelica", direita, espelho), ("desce", "trelica", espelho, direita),
                                      ("cruz", "trelica_cruz", direita, espelho)):
        modelo(f"trelica_{peca}", {"parent": "minecraft:block/block", "ambientocclusion": False,
                                   "textures": {"particle": tex(textura), "painel": tex(textura)},
                                   "elements": [{"from": [0, 0, 7.5], "to": [16, 16, 8.5], "faces": {
                                       "south": {"uv": sul, "texture": "#painel"}, "north": {"uv": norte, "texture": "#painel"}}}]})
    variantes = {}
    for eixo, peca in itertools.product(("x", "z"), ("sobe", "desce", "cruz")):
        v = {"model": NS + f"block/trelica_{peca}"}
        if eixo == "z":
            v["y"] = 90
        variantes[f"axis={eixo},peca={peca}"] = v
    estados("trelica", {"variants": variantes})
    item("trelica", {"parent": NS + "block/trelica_sobe"})
    loot("trelica", [{"type": "minecraft:item", "name": NS + "trelica"}])


# ============================================================== os itens dos modelos feitos em codigo
# O desenho passa ate' 1,4 bloco para fora do dono: o item mostra o modelo menor que o de um bloco (block/block * ~0,5).
EXIBICAO = {
    "gui": {"rotation": [30, 225, 0], "translation": [0, 3, 0], "scale": [0.34, 0.34, 0.34]},
    "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.14, 0.14, 0.14]},
    "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [0.3, 0.3, 0.3]},
    "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.2, 0.2, 0.2]},
    "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 2, 0], "scale": [0.22, 0.22, 0.22]},
    "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 2, 0], "scale": [0.22, 0.22, 0.22]},
}


def itens_feitos_em_codigo():
    # a via continua (07/10/2026): o dono tem o nivel de 2 a 17 px e a rampa (o nome "trilho_f<forma>_n<nivel>_r<rampa>_...") e
    # o para-choque a altura de 0 a 7 ("para_choque_r<rumo>_a<altura>_..."): o item mostra a reta plana no nivel 2 (a laje fina)
    item("trilho", {"parent": NS + "block/ferrovia/trilho_f0_n2_r0_inteiro_madeira_normal", "display": EXIBICAO})
    item("para_choque", {"parent": NS + "block/ferrovia/para_choque_r0_a0_madeira", "display": EXIBICAO})
    item("trilho_solto", {"parent": NS + "block/ferrovia/trilho_solto_deitado", "display": EXIBICAO})


# ================================================================================= a conferencia
PROPRIEDADES = {
    "lastro": {"camadas": [str(n) for n in range(1, 9)]},
    "cascalho": {"camadas": [str(n) for n in range(1, 9)]},
    "passagem": {},
    "laje_de_passagem": {"type": ["bottom", "top", "double"]},
    "trelica": {"axis": ["x", "z"], "peca": ["sobe", "desce", "cruz"]},
}


def conferir():
    pasta_bs = os.path.join(ASSETS, "blockstates")
    pasta_m = os.path.join(ASSETS, "models", "block")
    pasta_t = os.path.join(ASSETS, "textures", "block")
    erros = 0
    for nome, props in PROPRIEDADES.items():
        bs = json.load(open(os.path.join(pasta_bs, nome + ".json"), encoding="utf-8"))["variants"]
        regras = [dict(p.split("=") for p in k.split(",")) if k else {} for k in bs]
        nomes = list(props)
        for combo in itertools.product(*props.values()):
            estado = dict(zip(nomes, combo))
            quantos = sum(all(estado[k] == v for k, v in r.items()) for r in regras)
            if quantos != 1:
                print("ERRO", nome, estado, "casa com", quantos, "chaves")
                erros += 1
        for v in bs.values():
            m = v["model"].split("block/")[1]
            if not os.path.exists(os.path.join(pasta_m, m + ".json")):
                print("ERRO", nome, "modelo inexistente", m)
                erros += 1
    for n in ESCRITOS["block"]:
        m = json.load(open(os.path.join(pasta_m, n + ".json"), encoding="utf-8"))
        for t in m.get("textures", {}).values():
            if t.startswith(NS) and not os.path.exists(os.path.join(pasta_t, t.split("block/")[1] + ".png")):
                print("ERRO", n, "textura inexistente", t)
                erros += 1
    print({k: len(v) for k, v in ESCRITOS.items()}, "erros:", erros)
    return erros


if __name__ == "__main__":
    camadas("lastro")
    camadas("cascalho")
    inclinado("lastro_inclinado", "lastro")
    inclinado("cascalho_inclinado", "cascalho")
    passagem()
    trelica()
    itens_feitos_em_codigo()
    raise SystemExit(1 if conferir() else 0)
