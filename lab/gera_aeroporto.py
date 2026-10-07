# -*- coding: utf-8 -*-
"""GERA os JSON dos blocos do aeroporto (o M4A1d, pedido do dono de 06/10/2026): os blockstates, os modelos de bloco e de
item e as tabelas de loot da placa de concreto (com a junta), das pinturas branca e amarela, da faixa amarela da taxiway,
do concreto queimado, da luz de pista, da biruta, da carreta de bagagem e da escada de embarque. As texturas saem de
lab/gera_texturas.py ("o aeroporto"); quem poe os blocos no mundo e' o ChaoDoAeroporto e a Construcao (mods/ruinas).

*** AS CONVENCOES (as do lab/gera_mobiliario.py) ***
- Os modelos com frente sao desenhados virados para o NORTE (-Z); o blockstate gira com "y": east 90, south 180, west 270.
- Coordenadas de -16 a 32 (a biruta e a escada passam do bloco); so' os angulos -45/-22.5/0/22.5/45.
- A placa de concreto: a junta X e' a linha da borda norte da textura do topo (ao longo de X), a Z a da borda oeste (ao
  longo de Z); o blockstate nao gira a placa com junta (a linha sairia da grade de 5 x 5); a sem junta e as pinturas giram
  pela posicao (o mesmo bloco nao fica igual ao vizinho).
- A conferencia do fim (conferir) reprova o estado que nao casa com exatamente uma chave do blockstate, o modelo citado que
  nao existe, a coordenada fora de -16..32, o angulo recusado e a textura citada que nao existe.

    python lab/gera_aeroporto.py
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


def proprio(nome):
    """O loot do bloco que sai ele mesmo."""
    loot(nome, [{"type": "minecraft:item", "name": NS + nome}])


def tex(nome):
    return NS + "block/" + nome


def var(m, y=0, peso=None):
    v = {"model": NS + "block/" + m}
    if y:
        v["y"] = y
    if peso:
        v["weight"] = peso
    return v


def chave(**props):
    return ",".join(f"{k}={v}" for k, v in sorted(props.items()))


def caixa(de, ate, textura, faces=("north", "south", "east", "west", "up", "down")):
    """Um elemento com a mesma textura em todas as faces pedidas; a UV de cada face sai do tamanho dela (dentro do 0..16)."""
    e = {"from": de, "to": ate, "faces": {}}
    for f in faces:
        if f in ("north", "south"):
            uv = [de[0], 16 - ate[1], ate[0], 16 - de[1]]
        elif f in ("east", "west"):
            uv = [de[2], 16 - ate[1], ate[2], 16 - de[1]]
        else:
            uv = [de[0], de[2], ate[0], ate[2]]
        uv = [min(16, max(0, c % 16 if c > 16 or c < 0 else c)) for c in uv]
        if uv[2] <= uv[0]:
            uv = [0, uv[1], 16, uv[3]]
        if uv[3] <= uv[1]:
            uv = [uv[0], 0, uv[2], 16]
        e["faces"][f] = {"uv": uv, "texture": textura}
    return e


def virar(elementos, altura):
    """O mesmo modelo de cabeça para baixo (a carreta virada): y vira altura - y, e o topo troca com o fundo."""
    saida = []
    for e in elementos:
        de, ate = e["from"], e["to"]
        novo = {"from": [de[0], altura - ate[1], de[2]], "to": [ate[0], altura - de[1], ate[2]], "faces": {}}
        for f, face in e["faces"].items():
            novo["faces"][{"up": "down", "down": "up"}.get(f, f)] = face
        saida.append(novo)
    return saida


# =================================================================================== a placa e as pinturas
JUNTAS = {"nenhuma": "", "x": "_x", "z": "_z", "xz": "_xz"}


def placa_e_pinturas():
    for junta, fim in JUNTAS.items():
        modelo(f"placa_de_concreto{fim}", {"parent": "minecraft:block/cube_bottom_top", "textures": {
            "top": tex(f"placa_de_concreto{fim}"), "bottom": tex("placa_de_concreto"), "side": tex("placa_de_concreto")}})
    variantes = {}
    for junta, fim in JUNTAS.items():
        # a sem junta gira pela posição; a com junta, nunca (a linha tem de ficar na borda norte ou oeste)
        variantes[chave(junta=junta)] = [var("placa_de_concreto", y) for y in GIRO.values()] if junta == "nenhuma" \
            else var(f"placa_de_concreto{fim}")
    estados("placa_de_concreto", {"variants": variantes})
    item("placa_de_concreto", {"parent": NS + "block/placa_de_concreto"})
    loot("placa_de_concreto", [{"type": "minecraft:item", "name": NS + "placa_de_concreto"}])
    # as pinturas: o topo pintado, o resto a placa; quebrada, a tinta não se aproveita (sai a placa)
    for cor in ("branca", "amarela"):
        nome = f"pintura_{cor}"
        modelo(nome, {"parent": "minecraft:block/cube_bottom_top", "textures": {
            "top": tex(nome), "bottom": tex("placa_de_concreto"), "side": tex("placa_de_concreto")}})
        estados(nome, {"variants": {"": [var(nome, y) for y in GIRO.values()]}})
        item(nome, {"parent": NS + "block/" + nome})
        loot(nome, [{"type": "minecraft:item", "name": NS + "placa_de_concreto"}])
    # a faixa fina da taxiway: corre de norte a sul na textura; no eixo x, gira 90 (como o asfalto com faixa)
    modelo("faixa_amarela", {"parent": "minecraft:block/cube_bottom_top", "textures": {
        "top": tex("faixa_amarela"), "bottom": tex("placa_de_concreto"), "side": tex("placa_de_concreto")}})
    estados("faixa_amarela", {"variants": {"axis=x": var("faixa_amarela", 90), "axis=z": var("faixa_amarela")}})
    item("faixa_amarela", {"parent": NS + "block/faixa_amarela"})
    loot("faixa_amarela", [{"type": "minecraft:item", "name": NS + "placa_de_concreto"}])
    # o concreto queimado
    modelo("concreto_queimado", {"parent": "minecraft:block/cube_all", "textures": {"all": tex("concreto_queimado")}})
    estados("concreto_queimado", {"variants": {"": [var("concreto_queimado", y) for y in GIRO.values()]}})
    item("concreto_queimado", {"parent": NS + "block/concreto_queimado"})
    proprio("concreto_queimado")


# ============================================================================================ a luz de pista
def luz_de_pista():
    base = [caixa([5, 0, 5], [11, 1, 11], "#corpo"), caixa([7, 1, 7], [9, 3, 9], "#corpo")]
    inteira = base + [caixa([6, 3, 6], [10, 5, 10], "#lente", ("north", "south", "east", "west", "up"))]
    quebrada = base + [caixa([6, 3, 6], [10, 3.5, 10], "#quebrada", ("north", "south", "east", "west", "up")),
                       caixa([6, 3.5, 6], [8, 4.5, 7], "#quebrada", ("north", "south", "east", "west", "up"))]
    texturas = {"corpo": tex("luz_de_pista"), "lente": tex("luz_de_pista_lente"), "quebrada": tex("luz_de_pista_quebrada"),
                "particle": tex("luz_de_pista")}
    modelo("luz_de_pista", {"parent": "minecraft:block/block", "ambientocclusion": False, "textures": texturas, "elements": inteira})
    modelo("luz_de_pista_quebrada", {"parent": "minecraft:block/block", "ambientocclusion": False, "textures": texturas, "elements": quebrada})
    estados("luz_de_pista", {"variants": {"estado=inteira": var("luz_de_pista"), "estado=quebrada": var("luz_de_pista_quebrada")}})
    item("luz_de_pista", {"parent": NS + "block/luz_de_pista"})
    proprio("luz_de_pista")


# ================================================================================================ a biruta
def biruta():
    """O pino em cima do poste, o aro na boca e a manga em 4 gomos (laranja, branco, laranja, branco) que se afinam e caem
    para o norte (o FACING); rasgada, só os 2 primeiros gomos, furados; sem o pano, só o aro."""
    pino = [caixa([7, 0, 7], [9, 12, 9], "#metal")]
    aro = [caixa([5, 6, 4], [11, 7, 6], "#metal"), caixa([5, 11, 4], [11, 12, 6], "#metal"),
           caixa([5, 7, 4], [6, 11, 6], "#metal"), caixa([10, 7, 4], [11, 11, 6], "#metal"), caixa([7, 9, 6], [9, 10, 8], "#metal")]
    gomos = [caixa([5.5, 6.5, -2], [10.5, 11.5, 4], "#laranja"), caixa([6, 6.5, -8], [10, 10.5, -2], "#branca"),
             caixa([6.5, 6, -13], [9.5, 9, -8], "#laranja"), caixa([7, 5.5, -16], [9, 7.5, -13], "#branca")]
    rasgados = [caixa([5.5, 6.5, -2], [10.5, 11.5, 4], "#laranja_rasgada"), caixa([6, 6, -8], [10, 10, -2], "#branca_rasgada")]
    texturas = {"metal": tex("poste"), "laranja": tex("biruta_laranja"), "branca": tex("biruta_branca"),
                "laranja_rasgada": tex("biruta_laranja_rasgada"), "branca_rasgada": tex("biruta_branca_rasgada"), "particle": tex("biruta_laranja")}
    formas = {"inteira": pino + aro + gomos, "rasgada": pino + aro + rasgados, "sem_pano": pino + aro}
    for estado, els in formas.items():
        modelo(f"biruta_{estado}", {"parent": "minecraft:block/block", "ambientocclusion": False, "textures": texturas, "elements": els})
    variantes = {}
    for f, y in GIRO.items():
        for estado in formas:
            variantes[chave(estado=estado, facing=f)] = var(f"biruta_{estado}", y)
    estados("biruta", {"variants": variantes})
    item("biruta", {"parent": NS + "block/biruta_inteira"})
    proprio("biruta")


# ======================================================================================== os equipamentos
def _carreta():
    """A carreta de bagagem de pé: as 4 rodas, o chassi, o estrado, as grades dos lados e a barra de reboque para o norte."""
    rodas = [caixa([2, 0, 2], [4, 3, 5], "#roda"), caixa([12, 0, 2], [14, 3, 5], "#roda"), caixa([2, 0, 11], [4, 3, 14], "#roda"),
             caixa([12, 0, 11], [14, 3, 14], "#roda")]
    chassi = [caixa([3, 3, 2], [13, 4, 14], "#chassi"), caixa([2, 4, 1], [14, 5, 15], "#estrado")]
    grades = [caixa([2, 5, 1], [3, 9, 2], "#chassi"), caixa([13, 5, 1], [14, 9, 2], "#chassi"), caixa([2, 5, 14], [3, 9, 15], "#chassi"),
              caixa([13, 5, 14], [14, 9, 15], "#chassi"), caixa([2, 8, 2], [3, 9, 14], "#chassi"), caixa([13, 8, 2], [14, 9, 14], "#chassi")]
    barra = [caixa([7.5, 3, -3], [8.5, 4, 1], "#chassi"), caixa([7, 3, -4], [9, 4, -3], "#chassi")]
    return rodas + chassi + grades + barra


def _escada(inteira=True):
    """A escada de embarque: o chassi comprido (passa 8 px para o norte), as rodas, a cabine atrás e a escada subindo para o
    norte até a plataforma, com os pés de apoio; a virada perdeu a parte de cima da escada (caiu do lado)."""
    els = [caixa([2, 2, -8], [14, 7, 16], "#corpo"), caixa([3, 7, 11], [13, 12, 16], "#corpo")]
    els += [caixa([2, 0, -6], [4, 2, -3], "#roda"), caixa([12, 0, -6], [14, 2, -3], "#roda"), caixa([2, 0, 11], [4, 2, 14], "#roda"),
            caixa([12, 0, 11], [14, 2, 14], "#roda")]
    degraus = 7 if inteira else 3
    for k in range(degraus):
        z1 = 10 - 2.25 * k
        els.append(caixa([4, 7 + 2.25 * k, z1 - 2.25], [12, 8 + 2.25 * k, z1], "#degrau"))
    if inteira:
        els += [caixa([4, 22, -10], [12, 23, -5], "#degrau"), caixa([5, 7, -7], [6, 22, -6], "#corpo"), caixa([10, 7, -7], [11, 22, -6], "#corpo"),
                caixa([4, 23, -10], [5, 28, -9], "#corpo"), caixa([11, 23, -10], [12, 28, -9], "#corpo"), caixa([4, 27, -10], [12, 28, -9], "#corpo")]
    else:
        # a parte de cima caída do lado do chassi, deitada no chão
        els += [caixa([14, 0, -6], [16, 1.5, 10], "#degrau"), caixa([14, 1.5, -6], [15, 3, 10], "#corpo")]
    return els


def equipamentos():
    texturas_carreta = {"roda": tex("roda"), "chassi": tex("carreta_de_bagagem"), "estrado": tex("carreta_estrado"),
                        "particle": tex("carreta_de_bagagem")}
    modelo("carreta_de_bagagem", {"parent": "minecraft:block/block", "textures": texturas_carreta, "elements": _carreta()})
    modelo("carreta_de_bagagem_virada", {"parent": "minecraft:block/block", "textures": texturas_carreta, "elements": virar(_carreta(), 9)})
    texturas_escada = {"roda": tex("roda"), "corpo": tex("escada_de_embarque"), "degrau": tex("escada_degrau"), "particle": tex("escada_de_embarque")}
    modelo("escada_de_embarque", {"parent": "minecraft:block/block", "ambientocclusion": False, "textures": texturas_escada, "elements": _escada()})
    modelo("escada_de_embarque_virada", {"parent": "minecraft:block/block", "ambientocclusion": False, "textures": texturas_escada,
                                         "elements": _escada(False)})
    for nome in ("carreta_de_bagagem", "escada_de_embarque"):
        variantes = {}
        for f, y in GIRO.items():
            variantes[chave(estado="inteira", facing=f)] = var(nome, y)
            variantes[chave(estado="virada", facing=f)] = var(f"{nome}_virada", y)
        estados(nome, {"variants": variantes})
        item(nome, {"parent": NS + "block/" + nome})
        # de pé sai inteiro; o virado (amassado) dá 1 a 3 pepitas de ferro, como o bicicletário caído
        loot(nome, [{"type": "minecraft:alternatives", "children": [
            {"type": "minecraft:item", "name": "minecraft:iron_nugget",
             "conditions": [{"condition": "minecraft:block_state_property", "block": NS + nome, "properties": {"estado": "virada"}}],
             "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1.0, "max": 3.0}}]},
            {"type": "minecraft:item", "name": NS + nome}]}])


# ================================================================================================ a conferencia
PROPRIEDADES = {   # o que cada classe Java declara
    "placa_de_concreto": {"junta": list(JUNTAS)},
    "pintura_branca": {},
    "pintura_amarela": {},
    "faixa_amarela": {"axis": ["x", "z"]},
    "concreto_queimado": {},
    "luz_de_pista": {"estado": ["inteira", "quebrada"]},
    "biruta": {"estado": ["inteira", "rasgada", "sem_pano"], "facing": list(GIRO)},
    "carreta_de_bagagem": {"estado": ["inteira", "virada"], "facing": list(GIRO)},
    "escada_de_embarque": {"estado": ["inteira", "virada"], "facing": list(GIRO)},
}


def conferir():
    pasta_bs = os.path.join(ASSETS, "blockstates")
    pasta_m = os.path.join(ASSETS, "models", "block")
    modelos = {n: json.load(open(os.path.join(pasta_m, n + ".json"), encoding="utf-8")) for n in ESCRITOS["block"]}
    erros = 0
    for nome, props in PROPRIEDADES.items():
        bs = json.load(open(os.path.join(pasta_bs, nome + ".json"), encoding="utf-8"))["variants"]
        regras = [dict(p.split("=") for p in k.split(",")) if k else {} for k in bs]
        nomes = list(props)
        for combo in itertools.product(*props.values()) if props else [()]:
            estado = dict(zip(nomes, combo))
            quantos = sum(all(estado.get(k) == v for k, v in r.items()) for r in regras)
            if quantos != 1:
                print("ERRO", nome, estado, "casa com", quantos, "chaves")
                erros += 1
        for v in bs.values():
            for x in (v if isinstance(v, list) else [v]):
                m = x["model"].split("block/")[1]
                if m not in modelos:
                    print("ERRO", nome, "modelo inexistente", m)
                    erros += 1
    for n, m in modelos.items():
        for e in m.get("elements", []):
            for c in e["from"] + e["to"]:
                if c < -16 or c > 32:
                    print("ERRO", n, "fora de -16..32", e["from"], e["to"])
                    erros += 1
            if any(a >= b for a, b in zip(e["from"], e["to"])):
                print("ERRO", n, "caixa vazia", e["from"], e["to"])
                erros += 1
            if "rotation" in e and e["rotation"]["angle"] not in (-45, -22.5, 0, 22.5, 45):
                print("ERRO", n, "angulo", e["rotation"]["angle"])
                erros += 1
            for face in e["faces"].values():
                if face["texture"].startswith("#") and face["texture"][1:] not in m.get("textures", {}):
                    print("ERRO", n, "textura da face sem nome", face["texture"])
                    erros += 1
    pasta_t = os.path.join(ASSETS, "textures", "block")
    for n, m in modelos.items():
        for t in m.get("textures", {}).values():
            if t.startswith(NS + "block/") and not os.path.exists(os.path.join(pasta_t, t.split("block/")[1] + ".png")):
                print("ERRO", n, "textura inexistente", t)
                erros += 1
    for nome in PROPRIEDADES:
        if nome not in ESCRITOS["loot"] or nome not in ESCRITOS["item"]:
            print("ERRO", nome, "sem loot ou sem item")
            erros += 1
    print({k: len(v) for k, v in ESCRITOS.items()}, "erros:", erros)
    return erros


if __name__ == "__main__":
    placa_e_pinturas()
    luz_de_pista()
    biruta()
    equipamentos()
    raise SystemExit(1 if conferir() else 0)
