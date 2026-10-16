# -*- coding: utf-8 -*-
"""GERA as tabelas de loot dos bau's e barris das ruinas (M3d).

O pedido do dono (04/10/2026): "baus com itens comuns do jogo por tipo de predio, trocados pelos
itens proprios quando existirem". Os itens, os pesos e as quantidades abaixo sao PROPOSTA do agente.

*** REGRAS ***

- So' itens do jogo, por enquanto: quando houver itens nossos, troca-se aqui (cada categoria e' uma
  tabela, e o mod liga cada tipo de predio a uma categoria: Arquiteto.categoriaDoLoot).
- Nunca minerio, diamante, esmeralda nem ouro em barra (memoria sem-minerios-por-enquanto): o metal
  vem da sucata, em pedacos (pepita, corrente, ferramenta gasta; a barra de ferro e a de cobre, raras).
- A comida importa: nao ha animais (memoria sem-mobs-comuns), a comida vem do loot e das plantas.
- O balde de agua e' raro, e funciona normalmente (memoria agua-nao-gerada).
- Cada tabela tem o COMUM (de 1 a 6 sorteios) e o RARO (1 sorteio, quase sempre vazio).

    python lab/gera_loot.py          escreve as tabelas em mods/ruinas/.../loot_tables/chests/
    python lab/gera_loot.py --lista  tambem mostra, por categoria, a chance de cada item no comum
"""
import json
import os
import sys

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DESTINO = os.path.join(RAIZ, "mods", "ruinas", "src", "main", "resources", "data", "devilsden_ruinas", "loot_tables",
                       "chests")

GASTO = (0.15, 0.65)    # a durabilidade que sobrou na ferramenta, na arma e na roupa achada


def item(nome, peso, n=(1, 1), gasto=False, pocao=None):
    """Uma entrada: o item do jogo, o peso, a quantidade (de, ate'), se esta' gasto e a pocao."""
    return {"nome": nome, "peso": peso, "n": n, "gasto": gasto, "pocao": pocao}


# A categoria: (sorteios do comum, o comum, o peso do "nada" no raro, o raro)
TABELAS = {
    # a casa, o sobrado e o apartamento do edificio
    "casa": ((2, 4), [
        item("bread", 10, (1, 2)), item("potato", 8, (1, 3)), item("carrot", 7, (1, 3)), item("apple", 6, (1, 2)),
        item("baked_potato", 5, (1, 2)), item("cookie", 5, (2, 5)), item("sugar", 3, (1, 3)), item("bowl", 4, (1, 2)),
        item("glass_bottle", 5, (1, 3)), item("paper", 5, (1, 4)), item("book", 3), item("string", 5, (1, 3)),
        item("candle", 4, (1, 2)), item("stick", 4, (2, 5)), item("leather", 3, (1, 2)), item("wheat_seeds", 3, (2, 6)),
        item("beetroot_seeds", 2, (2, 5)), item("torch", 3, (1, 3)),
    ], 70, [
        item("water_bucket", 2), item("bucket", 3), item("leather_chestplate", 3, gasto=True), item("leather_boots", 3, gasto=True),
        item("shears", 3, gasto=True), item("clock", 2), item("compass", 2), item("iron_nugget", 6, (1, 4)),
        item("honey_bottle", 4), item("milk_bucket", 2),
    ]),
    # o escritorio da torre
    "escritorio": ((2, 4), [
        item("paper", 12, (2, 8)), item("book", 6, (1, 2)), item("writable_book", 3), item("glass_bottle", 5, (1, 3)),
        item("cookie", 5, (1, 4)), item("string", 4, (1, 3)), item("candle", 3), item("stick", 3, (1, 4)),
        item("iron_nugget", 4, (1, 3)), item("bread", 4), item("dried_kelp", 3, (2, 6)), item("leather", 2),
    ], 70, [
        item("map", 4), item("compass", 4), item("clock", 4), item("spyglass", 2), item("name_tag", 2),
        item("honey_bottle", 4), item("water_bucket", 1),
    ]),
    # o mercado e a conveniencia
    "mercado": ((3, 6), [
        item("bread", 12, (1, 3)), item("cookie", 8, (2, 6)), item("baked_potato", 7, (1, 3)), item("potato", 8, (1, 4)),
        item("carrot", 8, (1, 4)), item("beetroot", 6, (1, 4)), item("apple", 7, (1, 3)), item("dried_kelp", 6, (3, 8)),
        item("sugar", 5, (1, 4)), item("honey_bottle", 4), item("sweet_berries", 4, (2, 6)), item("pumpkin_pie", 3, (1, 2)),
        item("melon_slice", 4, (1, 4)), item("glass_bottle", 5, (1, 3)), item("bowl", 3, (1, 3)),
    ], 65, [
        item("milk_bucket", 6), item("potion", 5, pocao="water"), item("wheat_seeds", 5, (3, 8)), item("pumpkin_seeds", 4, (1, 4)),
        item("melon_seeds", 4, (1, 4)), item("beetroot_seeds", 4, (2, 6)), item("golden_carrot", 2), item("water_bucket", 2),
    ]),
    # a farmacia e o hospital
    "farmacia": ((2, 5), [
        item("glass_bottle", 10, (1, 4)), item("paper", 6, (1, 3)), item("string", 6, (1, 4)), item("white_wool", 6, (1, 3)),
        item("honey_bottle", 7, (1, 2)), item("potion", 6, (1, 2), pocao="water"), item("sugar", 3, (1, 2)), item("bowl", 2),
    ], 60, [
        item("potion", 8, pocao="healing"), item("potion", 5, pocao="regeneration"), item("milk_bucket", 6),
        item("golden_carrot", 4), item("golden_apple", 1),
    ]),
    # o posto de gasolina
    "posto": ((2, 4), [
        item("charcoal", 10, (2, 6)), item("cookie", 5, (1, 4)), item("dried_kelp", 5, (2, 6)), item("bread", 4),
        item("glass_bottle", 4, (1, 2)), item("torch", 5, (2, 5)), item("leather", 3), item("string", 3),
        item("iron_nugget", 5, (1, 4)), item("chain", 2), item("stick", 3, (2, 4)),
    ], 70, [
        item("bucket", 6), item("lava_bucket", 2), item("flint_and_steel", 5), item("map", 3), item("compass", 2),
        item("shears", 2, gasto=True),
    ]),
    # a delegacia
    "delegacia": ((2, 4), [
        item("arrow", 10, (2, 8)), item("iron_nugget", 6, (1, 4)), item("paper", 6, (1, 4)), item("book", 3),
        item("chain", 3, (1, 2)), item("leather", 4, (1, 2)), item("bread", 4), item("cookie", 3, (1, 3)),
        item("string", 4, (1, 3)),
    ], 55, [
        item("iron_sword", 6, gasto=True), item("stone_sword", 6, gasto=True), item("bow", 6, gasto=True),
        item("crossbow", 3, gasto=True), item("shield", 4, gasto=True), item("chainmail_helmet", 3, gasto=True),
        item("chainmail_chestplate", 2, gasto=True), item("spyglass", 2), item("compass", 2),
    ]),
    # o presídio (M4A3, 15/10/2026; provisório, como o resto): como a delegacia, mais pobre (a cela, o refeitório, a sala da revista)
    "presidio": ((1, 3), [
        item("paper", 6, (1, 3)), item("bread", 5), item("bowl", 5, (1, 2)), item("string", 5, (1, 3)), item("chain", 4, (1, 3)),
        item("iron_nugget", 4, (1, 3)), item("stick", 4, (1, 3)), item("leather", 3), item("book", 2), item("white_wool", 2),
    ], 70, [
        item("iron_sword", 2, gasto=True), item("shield", 2, gasto=True), item("chainmail_helmet", 2, gasto=True), item("shears", 2, gasto=True),
        item("compass", 1),
    ]),
    # a escola
    "escola": ((2, 4), [
        item("paper", 12, (2, 8)), item("book", 6, (1, 3)), item("writable_book", 3), item("feather", 5, (1, 4)),
        item("string", 4, (1, 3)), item("stick", 4, (1, 4)), item("candle", 3), item("white_wool", 3, (1, 2)),
        item("apple", 4, (1, 2)), item("cookie", 4, (1, 4)), item("bread", 3), item("glass_bottle", 3),
    ], 70, [
        item("clock", 4), item("compass", 4), item("map", 4), item("spyglass", 2), item("name_tag", 2),
    ]),
    # o shopping e a loja de rua
    "shopping": ((2, 5), [
        item("leather_helmet", 3, gasto=True), item("leather_chestplate", 3, gasto=True), item("leather_leggings", 3, gasto=True),
        item("leather_boots", 3, gasto=True), item("string", 5, (1, 3)), item("paper", 4, (1, 3)), item("book", 4),
        item("candle", 4, (1, 3)), item("cookie", 5, (1, 4)), item("honey_bottle", 3), item("glass_bottle", 4, (1, 3)),
        item("white_wool", 4, (1, 3)), item("lead", 2), item("leather", 3, (1, 2)), item("flower_pot", 2), item("bowl", 2),
    ], 70, [
        item("clock", 4), item("compass", 3), item("spyglass", 2), item("name_tag", 3), item("shears", 3, gasto=True),
        item("music_disc_13", 1), item("music_disc_cat", 1), item("music_disc_far", 1), item("music_disc_mall", 1),
        item("music_disc_stal", 1), item("music_disc_strad", 1), item("music_disc_ward", 1), item("music_disc_11", 1),
    ]),
    # a igreja
    "igreja": ((1, 3), [
        item("candle", 10, (1, 4)), item("white_candle", 6, (1, 3)), item("book", 6, (1, 2)), item("paper", 5, (1, 3)),
        item("bread", 5, (1, 2)), item("white_wool", 4, (1, 2)), item("glass_bottle", 3), item("stick", 3),
    ], 70, [
        item("gold_nugget", 8, (1, 4)), item("golden_apple", 1), item("writable_book", 4), item("clock", 3),
    ]),
    # o corpo de bombeiros
    "bombeiros": ((2, 4), [
        item("bucket", 8), item("leather_helmet", 4, gasto=True), item("leather_boots", 4, gasto=True),
        item("leather_chestplate", 3, gasto=True), item("chain", 4, (1, 2)), item("lead", 5, (1, 2)), item("string", 4, (1, 4)),
        item("bread", 4), item("cookie", 3, (1, 3)), item("iron_nugget", 4, (1, 3)), item("torch", 4, (1, 3)),
    ], 60, [
        item("water_bucket", 6), item("iron_axe", 6, gasto=True), item("stone_axe", 6, gasto=True), item("shears", 4, gasto=True),
        item("flint_and_steel", 4), item("milk_bucket", 2),
    ]),
    # o galpao e a guarita do estacionamento
    "galpao": ((2, 5), [
        item("iron_nugget", 10, (2, 6)), item("chain", 6, (1, 3)), item("stick", 6, (2, 6)), item("string", 5, (1, 4)),
        item("charcoal", 5, (1, 4)), item("leather", 3, (1, 2)), item("bucket", 3), item("flint", 3, (1, 3)),
    ], 60, [
        item("iron_ingot", 6, (1, 2)), item("copper_ingot", 5, (1, 3)), item("iron_pickaxe", 3, gasto=True),
        item("stone_pickaxe", 5, gasto=True), item("iron_shovel", 3, gasto=True), item("stone_shovel", 4, gasto=True),
        item("shears", 4, gasto=True), item("bucket", 4), item("spyglass", 1),
    ]),
    # o esqueleto de concreto (a obra parada)
    "obra": ((1, 3), [
        item("brick", 8, (2, 6)), item("iron_nugget", 8, (1, 4)), item("stick", 6, (2, 5)), item("string", 4, (1, 3)),
        item("flint", 4, (1, 3)), item("chain", 2),
    ], 75, [
        item("stone_pickaxe", 5, gasto=True), item("stone_shovel", 5, gasto=True), item("iron_shovel", 2, gasto=True),
        item("bucket", 3),
    ]),
    # o lote onde so' sobrou o muro (a sucata no meio do entulho)
    "entulho": ((1, 2), [
        item("stick", 8, (1, 4)), item("string", 6, (1, 2)), item("paper", 5, (1, 3)), item("iron_nugget", 5, (1, 2)),
        item("flint", 4, (1, 2)), item("glass_bottle", 4), item("bowl", 3), item("leather", 2),
    ], 85, [
        item("bread", 5), item("apple", 4), item("bucket", 2), item("leather_boots", 2, gasto=True),
    ]),
}

# O que nunca entra (o teste ArquitetoTest/LootTest confere as tabelas geradas tambem)
PROIBIDOS = ("diamond", "emerald", "gold_ingot", "netherite", "lapis", "_ore", "raw_", "ancient_debris", "redstone",
             "amethyst", "quartz")


def entrada(e):
    """A entrada do jogo (minecraft:item) com as funcoes de quantidade, desgaste e pocao."""
    saida = {"type": "minecraft:item", "name": "minecraft:" + e["nome"], "weight": e["peso"]}
    funcoes = []
    if e["n"] != (1, 1):
        funcoes.append({"function": "minecraft:set_count",
                        "count": {"type": "minecraft:uniform", "min": float(e["n"][0]), "max": float(e["n"][1])}})
    if e["gasto"]:
        funcoes.append({"function": "minecraft:set_damage",
                        "damage": {"type": "minecraft:uniform", "min": GASTO[0], "max": GASTO[1]}})
    if e["pocao"]:
        funcoes.append({"function": "minecraft:set_potion", "id": "minecraft:" + e["pocao"]})
    if funcoes:
        saida["functions"] = funcoes
    return saida


def tabela(sorteios, comum, nada, raro):
    return {
        "type": "minecraft:chest",
        "pools": [
            {"rolls": {"type": "minecraft:uniform", "min": float(sorteios[0]), "max": float(sorteios[1])},
             "bonus_rolls": 0.0, "entries": [entrada(e) for e in comum]},
            {"rolls": 1.0, "bonus_rolls": 0.0,
             "entries": [{"type": "minecraft:empty", "weight": nada}] + [entrada(e) for e in raro]},
        ],
    }


def main():
    for categoria, (sorteios, comum, nada, raro) in TABELAS.items():
        for e in comum + raro:
            assert not any(p in e["nome"] for p in PROIBIDOS), (categoria, e["nome"])
    os.makedirs(DESTINO, exist_ok=True)
    for categoria, (sorteios, comum, nada, raro) in TABELAS.items():
        caminho = os.path.join(DESTINO, categoria + ".json")
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(tabela(sorteios, comum, nada, raro), f, indent=2, ensure_ascii=False)
            f.write("\n")
    print(f"{len(TABELAS)} tabelas em {os.path.relpath(DESTINO, RAIZ)}")
    if "--lista" in sys.argv:
        for categoria, (sorteios, comum, nada, raro) in TABELAS.items():
            total = sum(e["peso"] for e in comum)
            media = (sorteios[0] + sorteios[1]) / 2
            raros = sum(e["peso"] for e in raro)
            print(f"\n{categoria}: {sorteios[0]} a {sorteios[1]} sorteios; um raro em {100 * raros / (raros + nada):.0f}% dos guardados")
            for e in sorted(comum, key=lambda e: -e["peso"]):
                print(f"  {e['nome']:22s} {100 * (1 - (1 - e['peso'] / total) ** media):5.1f}%")


if __name__ == "__main__":
    main()
