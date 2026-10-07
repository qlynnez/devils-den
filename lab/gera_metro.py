# -*- coding: utf-8 -*-
"""GERA os JSON dos blocos do METRO (M4A1c, o metro das metropoles grandes; pedido do dono de 06/10/2026 e decisao D3 de
07/10/2026): os blockstates, os modelos de bloco e de item e as tabelas de loot do azulejo, da aduela, da laje de concreto,
da borda da plataforma, da luminaria de teto e da placa do metro (mods/ruinas, BlocosDoMetro). As texturas saem de
lab/gera_texturas.py ("o metro"); quem poe os blocos no mundo e' o ObrasDoMetro. A via e' a da ferrovia (o trilho, o
lastro, o para-choque): nada dela aqui.

*** AS CONVENCOES (as do lab/gera_mobiliario.py) ***
- Os modelos virados para o NORTE (a frente olha para -Z); o blockstate gira o resto com "y" (east 90, south 180, west 270).
- Torto = rotacao de elemento: so' -45/-22.5/0/22.5/45, um eixo por elemento. A luminaria pendurada gira 22,5 graus em
  volta de z, na ponta de +x colada no teto: a ponta de -x desce (a regra da mao direita do FaceBakery do 1.20.1,
  conferida no codigo: rotationAxis do joml).
- A conferencia do fim (conferir) reprova o estado que nao casa com exatamente uma chave do blockstate, o modelo citado que
  nao existe, a coordenada fora de -16..32, o angulo recusado e a textura que nao existe.

    python lab/gera_metro.py
"""
import itertools
import json
import os

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DESTINO = os.path.join(RAIZ, "mods", "ruinas", "src", "main", "resources")
ASSETS = os.path.join(DESTINO, "assets", "devilsden_ruinas")
LOOT = os.path.join(DESTINO, "data", "devilsden_ruinas", "loot_tables", "blocks")
NS = "devilsden_ruinas:"
GIRO = {"north": 0, "east": 90, "south": 180, "west": 270}
ESCRITOS = {"blockstates": [], "block": [], "item": [], "loot": []}
# os modelos que ja existem no mod e o metro so' cita (o bloco cheio da laje de concreto e' o concreto)
EXISTENTES = {"concreto"}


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


def item(nome, modelo_do_bloco):
    escrever(os.path.join(ASSETS, "models", "item"), nome, {"parent": NS + "block/" + modelo_do_bloco}, "item")


def tex(nome):
    return NS + "block/" + nome


def var(m, y=0):
    v = {"model": NS + "block/" + m}
    if y:
        v["y"] = y
    return v


def chave(**props):
    return ",".join(f"{k}={v}" for k, v in sorted(props.items()))


def loot_simples(nome):
    escrever(LOOT, nome, {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
                                                                  "entries": [{"type": "minecraft:item", "name": NS + nome}],
                                                                  "conditions": [{"condition": "minecraft:survives_explosion"}]}]}, "loot")


def loot_da_laje(nome):
    """A laje: uma por laje, duas na laje dupla (como a laje de calcada)."""
    escrever(LOOT, nome, {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [
        {"type": "minecraft:item", "name": NS + nome, "functions": [
            {"function": "minecraft:set_count", "count": 2.0, "add": False,
             "conditions": [{"condition": "minecraft:block_state_property", "block": NS + nome, "properties": {"type": "double"}}]},
            {"function": "minecraft:explosion_decay"}]}]}]}, "loot")


# ======================================================================================= os blocos cheios
CORES = ("branco", "creme", "cinza")


def azulejo():
    variantes = {}
    for cor, rachado in itertools.product(CORES, ("false", "true")):
        nome = f"azulejo_{cor}" + ("_rachado" if rachado == "true" else "")
        modelo(nome, {"parent": "minecraft:block/cube_all", "textures": {"all": tex(nome)}})
        variantes[chave(cor=cor, rachado=rachado)] = var(nome)
    estados("azulejo", {"variants": variantes})
    item("azulejo", "azulejo_branco")
    loot_simples("azulejo")


def aduela():
    variantes = {}
    for rachada in ("false", "true"):
        nome = "aduela" + ("_rachada" if rachada == "true" else "")
        modelo(nome, {"parent": "minecraft:block/cube_all", "textures": {"all": tex(nome)}})
        variantes[chave(rachada=rachada)] = var(nome)
    estados("aduela", {"variants": variantes})
    item("aduela", "aduela")
    loot_simples("aduela")


# ============================================================================================== as lajes
def laje(nome, topo, lado, cheio):
    t = {"bottom": tex(lado), "top": tex(topo), "side": tex(lado)}
    modelo(nome, {"parent": "minecraft:block/slab", "textures": t})
    modelo(nome + "_top", {"parent": "minecraft:block/slab_top", "textures": t})
    estados(nome, {"variants": {"type=bottom": var(nome), "type=top": var(nome + "_top"), "type=double": var(cheio)}})
    item(nome, nome)
    loot_da_laje(nome)


def lajes():
    # a laje de concreto: o piso da passarela do tunel, o teto da cobertura de concreto dos acessos
    laje("laje_de_concreto", "concreto", "concreto", "concreto")
    # a borda da plataforma: o piso tatil amarelo em cima, o concreto dos lados; a dupla, o bloco cheio
    modelo("borda_da_plataforma_dupla", {"parent": "minecraft:block/cube_bottom_top",
                                         "textures": {"top": tex("borda_da_plataforma"), "bottom": tex("concreto"), "side": tex("concreto")}})
    laje("borda_da_plataforma", "borda_da_plataforma", "concreto", "borda_da_plataforma_dupla")


# ============================================================================== a luminaria de teto
def _calha():
    """A calha de 14 x 6 x 3 px, ao longo de x, colada no teto (as faixas de UV da textura luminaria_de_teto)."""
    return {"from": [1, 13, 5], "to": [15, 16, 11], "faces": {
        "down": {"uv": [1, 0, 15, 6], "texture": "#t"},
        "up": {"uv": [1, 6, 15, 12], "texture": "#t", "cullface": "up"},
        "north": {"uv": [1, 6, 15, 9], "texture": "#t"},
        "south": {"uv": [1, 6, 15, 9], "texture": "#t"},
        "east": {"uv": [5, 12, 11, 15], "texture": "#t"},
        "west": {"uv": [5, 12, 11, 15], "texture": "#t"}}}


def luminaria_de_teto():
    base = {"parent": "minecraft:block/block", "ambientocclusion": False,
            "textures": {"particle": tex("luminaria_de_teto"), "t": tex("luminaria_de_teto")}}
    inteira = _calha()
    pendurada = dict(_calha(), rotation={"origin": [15, 16, 8], "axis": "z", "angle": 22.5})
    pendurada["faces"] = {k: {kk: vv for kk, vv in v.items() if kk != "cullface"} for k, v in pendurada["faces"].items()}
    caida = {"from": [1, 0, 5], "to": [15, 3, 11], "rotation": {"origin": [8, 0, 8], "axis": "y", "angle": 22.5}, "faces": {
        "up": {"uv": [1, 0, 15, 6], "texture": "#t"},
        "down": {"uv": [1, 6, 15, 12], "texture": "#t", "cullface": "down"},
        "north": {"uv": [1, 6, 15, 9], "texture": "#t"},
        "south": {"uv": [1, 6, 15, 9], "texture": "#t"},
        "east": {"uv": [5, 12, 11, 15], "texture": "#t"},
        "west": {"uv": [5, 12, 11, 15], "texture": "#t"}}}
    modelo("luminaria_de_teto", dict(base, elements=[inteira]))
    modelo("luminaria_de_teto_pendurada", dict(base, elements=[pendurada]))
    modelo("luminaria_de_teto_caida", dict(base, elements=[caida]))
    variantes = {}
    for eixo, estado in itertools.product(("x", "z"), ("inteira", "pendurada", "caida")):
        nome = "luminaria_de_teto" + ("" if estado == "inteira" else "_" + estado)
        variantes[chave(axis=eixo, estado=estado)] = var(nome, 90 if eixo == "z" else 0)
    estados("luminaria_de_teto", {"variants": variantes})
    item("luminaria_de_teto", "luminaria_de_teto")
    loot_simples("luminaria_de_teto")


# ================================================================================== a placa do metro
def placa_do_metro():
    lado = tex("letreiro_lado")
    modelo("placa_do_metro", {"parent": "minecraft:block/cube", "textures": {
        "particle": tex("placa_do_metro"), "north": tex("placa_do_metro"), "south": tex("placa_do_metro"),
        "east": lado, "west": lado, "up": lado, "down": lado}})
    estados("placa_do_metro", {"variants": {chave(facing=f): var("placa_do_metro", y) for f, y in GIRO.items()}})
    item("placa_do_metro", "placa_do_metro")
    loot_simples("placa_do_metro")


# ================================================================================ a conferencia
PROPRIEDADES = {   # o que cada classe Java declara (para conferir que o blockstate cobre cada estado uma vez so')
    "azulejo": {"cor": list(CORES), "rachado": ["false", "true"]},
    "aduela": {"rachada": ["false", "true"]},
    "laje_de_concreto": {"type": ["bottom", "top", "double"], "waterlogged": ["false", "true"]},
    "borda_da_plataforma": {"type": ["bottom", "top", "double"], "waterlogged": ["false", "true"]},
    "luminaria_de_teto": {"axis": ["x", "z"], "estado": ["inteira", "pendurada", "caida"]},
    "placa_do_metro": {"facing": list(GIRO)},
}


def conferir():
    pasta_bs = os.path.join(ASSETS, "blockstates")
    pasta_m = os.path.join(ASSETS, "models", "block")
    modelos = {n: json.load(open(os.path.join(pasta_m, n + ".json"), encoding="utf-8")) for n in ESCRITOS["block"]}
    erros = 0
    for nome, props in PROPRIEDADES.items():
        bs = json.load(open(os.path.join(pasta_bs, nome + ".json"), encoding="utf-8"))["variants"]
        regras = [dict(p.split("=") for p in k.split(",")) for k in bs]
        nomes = list(props)
        for combo in itertools.product(*props.values()):
            estado = dict(zip(nomes, combo))
            quantos = sum(all(estado[k] == v for k, v in r.items()) for r in regras)
            if quantos != 1:
                print("ERRO", nome, estado, "casa com", quantos, "chaves")
                erros += 1
        for v in bs.values():
            for x in (v if isinstance(v, list) else [v]):
                m = x["model"].split("block/")[1]
                if m not in modelos and m not in EXISTENTES:
                    print("ERRO", nome, "modelo inexistente", m)
                    erros += 1
    for m in EXISTENTES:
        if not os.path.exists(os.path.join(pasta_m, m + ".json")):
            print("ERRO modelo citado que nao existe no mod:", m)
            erros += 1
    for n, m in modelos.items():
        for e in m.get("elements", []):
            for c in e["from"] + e["to"]:
                if c < -16 or c > 32:
                    print("ERRO", n, "fora de -16..32", e["from"], e["to"])
                    erros += 1
            if "rotation" in e and e["rotation"]["angle"] not in (-45, -22.5, 0, 22.5, 45):
                print("ERRO", n, "angulo", e["rotation"]["angle"])
                erros += 1
    pasta_t = os.path.join(ASSETS, "textures", "block")
    for n, m in modelos.items():
        for t in m.get("textures", {}).values():
            if t.startswith(NS + "block/") and not os.path.exists(os.path.join(pasta_t, t.split("block/")[1] + ".png")):
                print("ERRO", n, "textura inexistente", t)
                erros += 1
    for n in ESCRITOS["item"]:
        alvo = json.load(open(os.path.join(ASSETS, "models", "item", n + ".json"), encoding="utf-8"))["parent"].split("block/")[1]
        if alvo not in modelos:
            print("ERRO item", n, "aponta para", alvo)
            erros += 1
    print({k: len(v) for k, v in ESCRITOS.items()}, "erros:", erros)
    return erros


if __name__ == "__main__":
    azulejo()
    aduela()
    lajes()
    luminaria_de_teto()
    placa_do_metro()
    raise SystemExit(1 if conferir() else 0)
