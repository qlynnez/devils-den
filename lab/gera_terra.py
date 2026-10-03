# -*- coding: utf-8 -*-
"""GERA o chao do mundo do Devils Den (mod Terra): o tipo de mundo, o terreno sem agua e os biomas.

*** POR QUE E' UM GERADOR, E NAO JSON ESCRITO A MAO ***

O terreno parte do relevo do proprio Minecraft 1.20.1, lido do jar que o Loom baixou, e so' muda
o que o Devils Den precisa: agua nenhuma, relevo achatado e os nossos biomas. O JSON do relevo
vanilla tem 109 KB e se ajusta por tentativa: mexe num numero aqui, roda, olha o mapa
(docs/arquitetura/05-ferramentas-de-teste.md), e repete.

⚑ Os JSON que isto escreve em mods/terra/src/main/resources/data/ NAO se editam a mao: muda-se
aqui e roda de novo. O que cada numero faz esta' em docs/arquitetura/06-o-chao-do-mundo.md.

    python lab/gera_terra.py
"""
import io
import json
import os
import sys
import zipfile

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
JAR = os.path.join(os.path.expanduser("~"), ".gradle", "caches", "fabric-loom", "1.20.1",
                   "minecraft-common.jar")
SAIDA = os.path.join(RAIZ, "mods", "terra", "src", "main", "resources")
NS = "devilsden_terra"

# --------------------------------------------------------------------------------------------
# O RELEVO. O vanilla decide a altura do chao por uma funcao chamada "offset": cerca de -0.45 nas
# planicies (Y~70), -0.7 nos fundos de oceano (Y~40) e +0.6 nos picos (Y~200). Achatar e'
# aproximar todo mundo do CENTRO: novo = CENTRO + ACHATAMENTO * (vanilla - CENTRO).
CENTRO = -0.45
ACHATAMENTO = 0.40      # 1.0 = relevo vanilla; 0.40 = sobra 40% do desnivel
PICOS = 0.30            # forca da "jaggedness" (o que deixa os picos pontiagudos): 1.0 = vanilla

# OS BIOMAS. Abaixo do LIMITE_LEITO de continentalidade, o antigo fundo de mar seco (Leito Seco).
# O resto se divide por temperatura, umidade e erosao. ⚑ 03/10/2026 — CALIBRADO, nao chutado:
# `python lab/gera_terra.py --calibrar clima_amplo.csv` com o clima medido no jogo (262.144 pontos,
# 16x16 km, semente 20261003) para o ALVO la' embaixo (ermo 35%, deserto 25%, leito 15%, floresta
# 15%, vulcanico 10%). Os primeiros limites, no chute, deram ermo 70,8% e vulcanico 1,7%.
LIMITE_LEITO = -0.355
QUENTE = 0.048          # temperatura acima disso: deserto ou vulcanico
UMIDO = 0.104           # umidade acima disso (nos nao quentes): floresta morta
EROSAO_VULCAO = -0.206  # erosao abaixo disso (relevo mais acidentado) nos quentes: vulcanico

AREIA = "devilsden_terra:areia_queimada"
ARENITO = "minecraft:sandstone"


def ler_vanilla(caminho):
    with zipfile.ZipFile(JAR) as z:
        return json.loads(z.read(caminho).decode("utf-8"))


def escrever(caminho, obj):
    alvo = os.path.join(SAIDA, *caminho.split("/"))
    os.makedirs(os.path.dirname(alvo), exist_ok=True)
    with io.open(alvo, "w", encoding="utf-8", newline="\n") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)
        f.write("\n")
    return caminho


# ---------------------------------------------------------------- funcoes de densidade (relevo)
def funcoes_de_densidade():
    df = f"data/{NS}/worldgen/density_function/ermo"
    feitos = [
        escrever(f"{df}/offset.json", {
            "type": "minecraft:add", "argument1": CENTRO,
            "argument2": {"type": "minecraft:mul", "argument1": ACHATAMENTO,
                          "argument2": {"type": "minecraft:add", "argument1": -CENTRO,
                                        "argument2": "minecraft:overworld/offset"}}}),
        escrever(f"{df}/jaggedness.json", {
            "type": "minecraft:mul", "argument1": PICOS, "argument2": "minecraft:overworld/jaggedness"}),
    ]
    depth = ler_vanilla("data/minecraft/worldgen/density_function/overworld/depth.json")
    depth["argument2"] = f"{NS}:ermo/offset"
    feitos.append(escrever(f"{df}/depth.json", depth))
    queijo = json.dumps(ler_vanilla("data/minecraft/worldgen/density_function/overworld/sloped_cheese.json"))
    queijo = queijo.replace('"minecraft:overworld/depth"', f'"{NS}:ermo/depth"')
    queijo = queijo.replace('"minecraft:overworld/jaggedness"', f'"{NS}:ermo/jaggedness"')
    feitos.append(escrever(f"{df}/sloped_cheese.json", json.loads(queijo)))
    return feitos


# ---------------------------------------------------------------- regra de superficie
INF = 1.7976931348623157e308


def bloco(nome, props=None):
    estado = {"Name": nome}
    if props:
        estado["Properties"] = props
    return {"type": "minecraft:block", "result_state": estado}


def se(condicao, entao):
    return {"type": "minecraft:condition", "if_true": condicao, "then_run": entao}


def seq(*regras):
    return {"type": "minecraft:sequence", "sequence": list(regras)}


def bioma(*ids):
    return {"type": "minecraft:biome", "biome_is": [f"{NS}:{i}" for i in ids]}


def ruido(nome, minimo, maximo=INF):
    return {"type": "minecraft:noise_threshold", "noise": nome, "min_threshold": minimo, "max_threshold": maximo}


def profundidade(somar_superficie, faixa_extra=0):
    return {"type": "minecraft:stone_depth", "offset": 0, "add_surface_depth": somar_superficie,
            "secondary_depth_range": faixa_extra, "surface_type": "floor"}


TOPO = profundidade(False)          # so' o bloco de cima
CAMADA = profundidade(True)         # alguns blocos (varia com o ruido de superficie)
FUNDO = profundidade(True, 6)       # mais fundo ainda


def regra_de_superficie(vanilla):
    # ⛑ 03/10/2026 — no M1a o cascalho do ermo saia acima de 0.25 de ruido e cobriu 44% do topo do
    # mundo (tudo cinza no mapa). Subiu para 0.45.
    pedra_de_topo = seq(
        se(ruido("minecraft:surface", 0.45), bloco("minecraft:gravel")),
        se(ruido("minecraft:surface", -INF, -0.35), bloco("minecraft:cobblestone")),
        se(ruido("minecraft:patch", 0.45), bloco("minecraft:andesite")),
        bloco("minecraft:stone"))
    nossas = seq(
        se(bioma("deserto_queimado"), seq(
            se(TOPO, bloco(AREIA)), se(CAMADA, bloco(AREIA)), se(FUNDO, bloco(ARENITO)))),
        se(bioma("terras_vulcanicas"), seq(
            se(TOPO, seq(
                se(ruido("minecraft:patch", 0.55), bloco("minecraft:magma_block")),
                se(ruido("minecraft:surface", 0.15), bloco("minecraft:blackstone")),
                bloco("minecraft:basalt", {"axis": "y"}))),
            se(CAMADA, bloco("minecraft:basalt", {"axis": "y"})),
            se(FUNDO, bloco("minecraft:blackstone")))),
        # ⛑ 03/10/2026 — de cascalho, o leito seco nao se distinguia do ermo (tudo cinza). Fundo de
        # mar que secou e' lama ressecada (packed_mud), com manchas de cascalho, argila e areia.
        se(bioma("leito_seco"), seq(
            se(TOPO, seq(
                se(ruido("minecraft:patch", 0.4), bloco("minecraft:clay")),
                se(ruido("minecraft:surface", 0.35), bloco("minecraft:gravel")),
                se(ruido("minecraft:surface", -INF, -0.5), bloco("minecraft:sand")),
                bloco("minecraft:packed_mud"))),
            se(CAMADA, bloco("minecraft:packed_mud")),
            se(FUNDO, bloco("minecraft:gravel")))),
        se(bioma("floresta_morta"), seq(
            se(TOPO, seq(
                se(ruido("minecraft:patch", 0.3), bloco("minecraft:rooted_dirt")),
                se(ruido("minecraft:surface", 0.4), bloco("minecraft:gravel")),
                bloco("minecraft:coarse_dirt"))),
            se(CAMADA, bloco("minecraft:dirt")))),
        se(bioma("ermo_de_pedra"), seq(
            se(TOPO, pedra_de_topo),
            se(CAMADA, seq(se(ruido("minecraft:surface", 0.25), bloco("minecraft:gravel")),
                           bloco("minecraft:stone"))))))
    leito_de_rocha, _, ardosia = vanilla["sequence"]
    return seq(leito_de_rocha, se({"type": "minecraft:above_preliminary_surface"}, nossas), ardosia)


def configuracao_de_ruido():
    d = ler_vanilla("data/minecraft/worldgen/noise_settings/overworld.json")
    # ⚑ Sem agua: nivel do mar no fundo do mundo, fluido padrao = ar, sem aquiferos. Com isso some
    # tambem o "mar de lava" vanilla abaixo de Y-54 (ver memoria agua-nao-gerada).
    d["sea_level"] = -64
    d["default_fluid"] = {"Name": "minecraft:air"}
    d["aquifers_enabled"] = False
    roteador = json.dumps(d["noise_router"])
    roteador = roteador.replace('"minecraft:overworld/depth"', f'"{NS}:ermo/depth"')
    roteador = roteador.replace('"minecraft:overworld/sloped_cheese"', f'"{NS}:ermo/sloped_cheese"')
    d["noise_router"] = json.loads(roteador)
    d["surface_rule"] = regra_de_superficie(d["surface_rule"])
    return escrever(f"data/{NS}/worldgen/noise_settings/ermo.json", d)


# ---------------------------------------------------------------- biomas
# ⛑ 03/10/2026 — as bolhas "_upper" de granito, diorito e andesito (e as de terra e cascalho) ficam
# perto da superficie. No vanilla, a terra as esconde; aqui o chao do ermo e' pedra, e elas viravam
# manchas brancas e rosadas por todo lado nas fotos do M1b. Ficam so' as "_lower" (abaixo de Y 60).
MINERIOS = [
    "minecraft:ore_granite_lower", "minecraft:ore_diorite_lower",
    "minecraft:ore_andesite_lower", "minecraft:ore_tuff", "minecraft:ore_coal_upper", "minecraft:ore_coal_lower",
    "minecraft:ore_iron_upper", "minecraft:ore_iron_middle", "minecraft:ore_iron_small", "minecraft:ore_gold",
    "minecraft:ore_gold_lower", "minecraft:ore_redstone", "minecraft:ore_redstone_lower", "minecraft:ore_diamond",
    "minecraft:ore_diamond_large", "minecraft:ore_diamond_buried", "minecraft:ore_lapis",
    "minecraft:ore_lapis_buried", "minecraft:ore_copper"]
# ⚠ Ficam FORA, de proposito (ver memoria agua-nao-gerada e sem-mobs-comuns):
#   spring_water, desert_well, underwater_magma, disk_* (agua) · monster_room* (spawner de mob)
#   freeze_top_layer (gelo e neve: a neve do inverno e' do M6)
SEM_MOBS = {c: [] for c in ("ambient", "axolotls", "creature", "misc", "monster",
                            "underground_water_creature", "water_ambient", "water_creature")}


def um_bioma(nome, temperatura, neblina, ceu, extras=None, particula=None, chance=0.0, som=None):
    efeitos = {
        "fog_color": neblina, "sky_color": ceu, "water_color": 4159204, "water_fog_color": 329011,
        "mood_sound": {"block_search_extent": 8, "offset": 2.0, "sound": "minecraft:ambient.cave",
                       "tick_delay": 6000}}
    if particula:
        efeitos["particle"] = {"options": {"type": particula}, "probability": chance}
    if som:
        efeitos["ambient_sound"] = som
    passos = [[] for _ in range(11)]
    passos[1] = ["minecraft:lake_lava_underground"]
    passos[2] = ["minecraft:amethyst_geode"]
    passos[6] = list(MINERIOS)
    passos[8] = ["minecraft:spring_lava"]
    passos[9] = ["minecraft:glow_lichen"]
    for passo, lista in (extras or {}).items():
        passos[passo] = passos[passo] + lista
    return escrever(f"data/{NS}/worldgen/biome/{nome}.json", {
        "has_precipitation": False, "temperature": temperatura, "downfall": 0.0,
        "effects": efeitos, "spawners": SEM_MOBS, "spawn_costs": {},
        "carvers": {"air": ["minecraft:cave", "minecraft:cave_extra_underground", "minecraft:canyon"]},
        "features": passos})


def arvores_mortas():
    """A feature da arvore morta e onde ela nasce: muitas na floresta morta, raras no ermo."""
    escrever(f"data/{NS}/worldgen/configured_feature/arvore_morta.json",
             {"type": f"{NS}:arvore_morta", "config": {}})
    no_chao = [{"type": "minecraft:in_square"},
               {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"},
               {"type": "minecraft:biome"}]
    escrever(f"data/{NS}/worldgen/placed_feature/arvore_morta_floresta.json", {
        "feature": f"{NS}:arvore_morta",
        "placement": [{"type": "minecraft:count",
                       "count": {"type": "minecraft:uniform", "value": {"min_inclusive": 2, "max_inclusive": 6}}}] + no_chao})
    escrever(f"data/{NS}/worldgen/placed_feature/arvore_morta_esparsa.json", {
        "feature": f"{NS}:arvore_morta",
        "placement": [{"type": "minecraft:rarity_filter", "chance": 12}] + no_chao})
    return [f"data/{NS}/worldgen/configured_feature/arvore_morta.json",
            f"data/{NS}/worldgen/placed_feature/arvore_morta_floresta.json",
            f"data/{NS}/worldgen/placed_feature/arvore_morta_esparsa.json"]


def biomas():
    return [
        um_bioma("ermo_de_pedra", 0.9, 0x9A9A92, 0xA7A9A6,
                 {9: [f"{NS}:arvore_morta_esparsa", "minecraft:patch_dead_bush"]},
                 particula="minecraft:white_ash", chance=0.004),
        um_bioma("deserto_queimado", 2.0, 0xC9A27E, 0xD9B48F, {9: ["minecraft:patch_dead_bush_2"]}),
        um_bioma("terras_vulcanicas", 2.0, 0x5A3A33, 0x6B4038, {1: ["minecraft:lake_lava_surface"]},
                 particula="minecraft:white_ash", chance=0.05, som="minecraft:ambient.basalt_deltas.loop"),
        um_bioma("leito_seco", 1.2, 0xB8B0A0, 0xC2BCAE,
                 {3: ["minecraft:fossil_upper", "minecraft:fossil_lower"], 9: ["minecraft:patch_dead_bush"]}),
        um_bioma("floresta_morta", 0.7, 0x7E7A6E, 0x8E8B80,
                 {9: [f"{NS}:arvore_morta_floresta", "minecraft:patch_dead_bush_badlands"]},
                 particula="minecraft:white_ash", chance=0.01),
    ]


def parametros(c, t=(-2.0, 2.0), h=(-2.0, 2.0), e=(-2.0, 2.0), w=(-2.0, 2.0)):
    return {"temperature": list(t), "humidity": list(h), "continentalness": list(c), "erosion": list(e),
            "weirdness": list(w), "depth": 0.0, "offset": 0.0}


def fonte_de_biomas():
    """Caixas que NAO se sobrepoem: cada ponto do clima cai em exatamente um bioma."""
    terra = (LIMITE_LEITO, 2.0)
    pontos = [
        ("leito_seco", parametros((-2.0, LIMITE_LEITO))),
        ("floresta_morta", parametros(terra, t=(-2.0, QUENTE), h=(UMIDO, 2.0))),
        ("ermo_de_pedra", parametros(terra, t=(-2.0, QUENTE), h=(-2.0, UMIDO))),
        ("terras_vulcanicas", parametros(terra, t=(QUENTE, 2.0), e=(-2.0, EROSAO_VULCAO))),
        ("deserto_queimado", parametros(terra, t=(QUENTE, 2.0), e=(EROSAO_VULCAO, 2.0))),
    ]
    return {"type": "minecraft:multi_noise",
            "biomes": [{"biome": f"{NS}:{b}", "parameters": p} for b, p in pontos]}


def tipo_de_mundo():
    """⚑ Sobrescreve o preset 'normal' do jogo: o mundo padrao (tela e servidor) vira o Devils Den.
    O Nether e o End continuam os do jogo."""
    d = ler_vanilla("data/minecraft/worldgen/world_preset/normal.json")
    d["dimensions"]["minecraft:overworld"]["generator"] = {
        "type": "minecraft:noise", "settings": f"{NS}:ermo", "biome_source": fonte_de_biomas()}
    return escrever("data/minecraft/worldgen/world_preset/normal.json", d)


def calibrar(csv, alvo):
    """Acha os limites que dao a proporcao 'alvo' de biomas, a partir do clima medido no jogo
    (`/dd biomas ... ` salva clima_amplo.csv). Imprime as constantes para colar acima e confere o
    resultado aplicando as mesmas regras de fonte_de_biomas() aos pontos medidos."""
    import numpy as np
    d = np.genfromtxt(csv, delimiter=",", names=True)
    t, h, c, e = d["t"], d["h"], d["c"], d["e"]
    limite = float(np.quantile(c, alvo["leito_seco"]))
    terra = c >= limite
    quentes_frac = (alvo["deserto_queimado"] + alvo["terras_vulcanicas"]) / (1 - alvo["leito_seco"])
    quente = float(np.quantile(t[terra], 1 - quentes_frac))
    eh_quente = terra & (t >= quente)
    erosao = float(np.quantile(e[eh_quente], alvo["terras_vulcanicas"] / (alvo["deserto_queimado"] + alvo["terras_vulcanicas"])))
    frios = terra & (t < quente)
    umido = float(np.quantile(h[frios], 1 - alvo["floresta_morta"] / (alvo["floresta_morta"] + alvo["ermo_de_pedra"])))
    print(f"  {len(t)} pontos medidos em {csv}")
    print(f"  LIMITE_LEITO = {limite:.3f}\n  QUENTE = {quente:.3f}\n  UMIDO = {umido:.3f}\n  EROSAO_VULCAO = {erosao:.3f}")
    resultado = {
        "leito_seco": ~terra, "floresta_morta": frios & (h >= umido), "ermo_de_pedra": frios & (h < umido),
        "terras_vulcanicas": eh_quente & (e < erosao), "deserto_queimado": eh_quente & (e >= erosao)}
    for nome, mascara in resultado.items():
        print(f"     {nome:20s} alvo {100 * alvo[nome]:5.1f}%   obtido {100 * mascara.mean():5.1f}%")


ALVO = {"ermo_de_pedra": 0.35, "deserto_queimado": 0.25, "leito_seco": 0.15, "floresta_morta": 0.15,
        "terras_vulcanicas": 0.10}

if __name__ == "__main__":
    if "--calibrar" in sys.argv:
        calibrar(sys.argv[sys.argv.index("--calibrar") + 1], ALVO)
        sys.exit(0)
    if not os.path.exists(JAR):
        print(f"  *** jar do Minecraft nao encontrado: {JAR} (rode um build do Loom antes)")
        sys.exit(1)
    feitos = funcoes_de_densidade() + [configuracao_de_ruido()] + arvores_mortas() + biomas() + [tipo_de_mundo()]
    print(f"  {len(feitos)} arquivos gerados em mods/terra/src/main/resources/:")
    for f in feitos:
        print(f"     {f}")
    print(f"  relevo: CENTRO={CENTRO} ACHATAMENTO={ACHATAMENTO} PICOS={PICOS}")
    print(f"  biomas: LIMITE_LEITO={LIMITE_LEITO} QUENTE={QUENTE} UMIDO={UMIDO} EROSAO_VULCAO={EROSAO_VULCAO}")
