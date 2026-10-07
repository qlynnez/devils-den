# -*- coding: utf-8 -*-
"""GERA os JSON do terminal de carga e da estacao (M4A1b, mod Ruinas): os blockstates, os modelos de bloco e de item, as
tabelas de loot, os nomes (pt_br e en_us) e a tag da picareta dos blocos novos:
- a LAJE DE CONCRETO (o deque do cais: a laje da textura do concreto);
- o CONTEINER das pilhas (as seis cores x o lado, a porta fechada e a porta aberta x as quatro facings): um cubo, o lado com a
  chapa ondulada, o teto com a onda atravessada, o fundo escuro, e a ponta da porta (a north do modelo) girada pela facing;
- o LETREIRO DA ESTACAO (a locomotiva de frente nas duas faces, como os letreiros do M3c2);
- o RELOGIO parado (o mostrador nas duas faces, a hora de 0 a 3).
As texturas saem de lab/gera_texturas.py ("o terminal de carga e a estacao", sementes 9901 a 9949).

*** AS CONVENCOES ***
- A facing do conteiner e' para onde a ponta da porta olha (o modelo desenha a porta na north; o blockstate gira y = 90 a cada
  quarto de volta, como o letreiro). No lado (parte=lado), a facing so' gira o teto: a onda atravessa o eixo do conteiner.
- A porta e' simetrica: as duas folhas da ponta (2 blocos de largura) usam a mesma textura.
- A conferencia do fim reprova o estado sem chave, o modelo citado que nao existe e a textura que nao existe.

    python lab/gera_galpoes.py
"""
import itertools
import json
import os

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DESTINO = os.path.join(RAIZ, "mods", "ruinas", "src", "main", "resources")
ASSETS = os.path.join(DESTINO, "assets", "devilsden_ruinas")
LOOT = os.path.join(DESTINO, "data", "devilsden_ruinas", "loot_tables", "blocks")
TAG = os.path.join(DESTINO, "data", "minecraft", "tags", "blocks", "mineable", "pickaxe.json")
NS = "devilsden_ruinas:"
ESCRITOS = {"blockstates": [], "block": [], "item": [], "loot": []}

CORES = ["azul", "vermelho", "verde", "laranja", "cinza", "marrom"]
PARTES = ["lado", "porta", "aberta"]
FACINGS = {"north": 0, "east": 90, "south": 180, "west": 270}
NOMES = {
    "laje_de_concreto": ("Laje de Concreto", "Concrete Slab"),
    "conteiner": ("Contêiner", "Shipping Container"),
    "letreiro_estacao": ("Letreiro de Estação", "Station Sign"),
    "relogio": ("Relógio Parado", "Stopped Clock"),
}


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


# ========================================================================================= os blocos
def laje_de_concreto():
    t = {"bottom": tex("concreto"), "top": tex("concreto"), "side": tex("concreto")}
    modelo("laje_de_concreto", {"parent": "minecraft:block/slab", "textures": t})
    modelo("laje_de_concreto_top", {"parent": "minecraft:block/slab_top", "textures": t})
    estados("laje_de_concreto", {"variants": {"type=bottom": {"model": NS + "block/laje_de_concreto"},
                                              "type=double": {"model": NS + "block/concreto"},
                                              "type=top": {"model": NS + "block/laje_de_concreto_top"}}})
    item("laje_de_concreto", {"parent": NS + "block/laje_de_concreto"})
    loot("laje_de_concreto", [{"type": "minecraft:item", "name": NS + "laje_de_concreto", "functions": [
        {"function": "minecraft:set_count", "count": 2.0, "add": False, "conditions": [{
            "condition": "minecraft:block_state_property", "block": NS + "laje_de_concreto", "properties": {"type": "double"}}]},
        {"function": "minecraft:explosion_decay"}]}])


def conteiner():
    variantes = {}
    for cor in CORES:
        for parte in PARTES:
            lado = tex("conteiner_" + cor)
            ponta = lado if parte == "lado" else tex("conteiner_%s_%s" % (cor, "porta" if parte == "porta" else "aberta"))
            nome = "conteiner_%s_%s" % (cor, parte)
            modelo(nome, {"parent": "minecraft:block/cube", "textures": {
                "particle": lado, "north": ponta, "south": lado, "east": lado, "west": lado,
                "up": tex("conteiner_%s_teto" % cor), "down": tex("conteiner_fundo")}})
            for facing, y in FACINGS.items():
                v = {"model": NS + "block/" + nome}
                if y:
                    v["y"] = y
                variantes["cor=%s,facing=%s,parte=%s" % (cor, facing, parte)] = v
    estados("conteiner", {"variants": variantes})
    item("conteiner", {"parent": NS + "block/conteiner_azul_porta"})
    loot("conteiner", [{"type": "minecraft:item", "name": NS + "conteiner"}])


def letreiro_estacao():
    modelo("letreiro_estacao", {"parent": "minecraft:block/cube", "textures": {
        "particle": tex("letreiro_estacao"), "north": tex("letreiro_estacao"), "south": tex("letreiro_estacao"),
        "east": tex("letreiro_lado"), "west": tex("letreiro_lado"), "up": tex("letreiro_lado"), "down": tex("letreiro_lado")}})
    variantes = {}
    for facing, y in FACINGS.items():
        v = {"model": NS + "block/letreiro_estacao"}
        if y:
            v["y"] = y
        variantes["facing=" + facing] = v
    estados("letreiro_estacao", {"variants": variantes})
    item("letreiro_estacao", {"parent": NS + "block/letreiro_estacao"})
    loot("letreiro_estacao", [{"type": "minecraft:item", "name": NS + "letreiro_estacao"}])


def relogio():
    variantes = {}
    for hora in range(4):
        nome = "relogio_%d" % hora
        modelo(nome, {"parent": "minecraft:block/cube", "textures": {
            "particle": tex(nome), "north": tex(nome), "south": tex(nome), "east": tex("letreiro_lado"), "west": tex("letreiro_lado"),
            "up": tex("letreiro_lado"), "down": tex("letreiro_lado")}})
        for facing, y in FACINGS.items():
            v = {"model": NS + "block/" + nome}
            if y:
                v["y"] = y
            variantes["facing=%s,hora=%d" % (facing, hora)] = v
    estados("relogio", {"variants": variantes})
    item("relogio", {"parent": NS + "block/relogio_0"})
    loot("relogio", [{"type": "minecraft:item", "name": NS + "relogio"}])


def nomes_e_tag():
    """Os nomes (pt_br e en_us) e a tag da picareta: acrescenta os que faltam, sem mexer nos outros."""
    for arquivo, i in (("pt_br.json", 0), ("en_us.json", 1)):
        caminho = os.path.join(ASSETS, "lang", arquivo)
        dados = json.load(open(caminho, encoding="utf-8"))
        for bloco, nomes in NOMES.items():
            dados.setdefault("block.devilsden_ruinas." + bloco, nomes[i])
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(dados, f, indent=2, ensure_ascii=False)
            f.write("\n")
    tag = json.load(open(TAG, encoding="utf-8"))
    for bloco in NOMES:
        if NS + bloco not in tag["values"]:
            tag["values"].append(NS + bloco)
    with open(TAG, "w", encoding="utf-8", newline="\n") as f:
        json.dump(tag, f, indent=2, ensure_ascii=False)
        f.write("\n")


# ================================================================================= a conferencia
PROPRIEDADES = {
    "laje_de_concreto": {"type": ["bottom", "top", "double"]},
    "conteiner": {"cor": CORES, "facing": list(FACINGS), "parte": PARTES},
    "letreiro_estacao": {"facing": list(FACINGS)},
    "relogio": {"facing": list(FACINGS), "hora": [str(h) for h in range(4)]},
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
    for n in ESCRITOS["item"]:
        m = json.load(open(os.path.join(ASSETS, "models", "item", n + ".json"), encoding="utf-8"))
        if not os.path.exists(os.path.join(pasta_m, m["parent"].split("block/")[1] + ".json")):
            print("ERRO", n, "item com modelo inexistente", m["parent"])
            erros += 1
    print({k: len(v) for k, v in ESCRITOS.items()}, "erros:", erros)
    return erros


if __name__ == "__main__":
    laje_de_concreto()
    conteiner()
    letreiro_estacao()
    relogio()
    nomes_e_tag()
    raise SystemExit(1 if conferir() else 0)
