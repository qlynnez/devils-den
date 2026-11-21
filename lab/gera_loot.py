# -*- coding: utf-8 -*-
"""GERA as tabelas de loot da Alpha jogavel (a frente L0, 19/11/2026; antes, o M3d de 04/10/2026).

O pedido do dono (19/11/2026): "eu quero remover todo o bau de madeira padrao do Minecraft do jogo" e "A gente vai puramente
trabalhar com espadas, armadura e comida" (docs/design/03-alpha-jogavel.md:58-60, :77-79). Os itens, os pesos, as quantidades e os
nomes abaixo sao PROPOSTA do agente; a lista dos ids e das faixas e' a docs/design/estudos/alpha-jogavel/lista-l0.md.

*** REGRAS ***

- O loot da Alpha: a comida do jogo, as espadas (madeira, pedra, ferro), as armaduras (couro, malha, ferro) e o escudo, sempre gastos
  (~200 anos: o set_damage de 0,15 a 0,65 da durabilidade que sobra). A comida vem do loot e das plantas (memoria sem-mobs-comuns).
- O balde de agua e as sementes ficam, raros, so' nas tabelas de COMIDA (Q10; memoria agua-nao-gerada: a unica agua do jogo).
- O encantado so' com a lista (set_enchantments; nunca o enchant_randomly, que da' a maldicao): Afiacao, Protecao e Inquebravel I e II,
  e o Aspecto Flamejante I em 2% das espadas de ferro de T3, de T4 e do cofre fechado (Q29).
- Nenhuma tabela da' mais pilhas que o menor conteiner que a usa (o over-fill do jogo, LootTable.java:141-145): o MENOR de cada uma.
- O vazio do movel inteiro e' de quem poe (a L1, a L2 e a L3); a tabela e' "o que se acha quando ha' algo".
- As 14 tabelas de hoje (os ids que a Construcao grava) ficam com o MESMO id: viram a mistura dos papeis do lugar.

    python lab/gera_loot.py          escreve as tabelas nas pastas da L0 de mods/ruinas/.../loot_tables/ (chests, vasculhar, veiculos,
                                     carga; a blocks/ nunca) e os alvos do LootTest
    python lab/gera_loot.py --lista  tambem mostra, por tabela, os pontos de comida, a chance de arma e de armadura e as pilhas
"""
import json
import os
import shutil
import sys

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DESTINO = os.path.join(RAIZ, "mods", "ruinas", "src", "main", "resources", "data", "devilsden_ruinas", "loot_tables")
ALVOS = os.path.join(RAIZ, "mods", "ruinas", "src", "test", "resources", "loot-alvos.json")
# As pastas de loot_tables/ que SAO deste gerador (apagadas e escritas de novo a cada rodada). As outras nao sao dele e nunca se tocam: a
# blocks/ (o drop dos blocos das Ruinas) e' dos geradores de cada frente (gera_comercio, gera_energia...). ⛑ 20/11/2026: o rmtree da pasta
# inteira apagou as 244 tabelas dos blocos (a L3 achou); o LootTest.asTabelasDosBlocosDasRuinasNaoSomem trava a volta do defeito.
PASTAS_DA_L0 = ("chests", "vasculhar", "veiculos", "carga")

# As respostas do dono que mudam o loot. Cada uma e' o PADRAO do plano ate' a resposta (plano.md 5.3): trocar o padrao e' trocar a linha
# (e rodar o gerador de novo; o LootTest le as respostas nos alvos).
RESPOSTAS = {
    "Q10": True,    # o balde de agua e as sementes ficam, raros, nas tabelas de comida (False: saem)
    "Q29": True,    # a espada de ferro com o Aspecto Flamejante I em 2% (T3, T4, o cofre fechado) (False: nenhuma)
    "Q33": True,    # o papel, o barbante, a vela, a tocha, a pederneira e as pepitas saem (False: voltam, na miudeza do GERAL)
    "Q34": True,    # so' o escudo conta como arma de defesa (False: o arco, a besta e as flechas entram no T3 e no T4)
    "Q35": True,    # diamante e ouro fora, por escolha do agente (False: a espada e as pecas de diamante, rarissimas, no T4 e no cofre)
}
# O que cada resposta "nao" libera (o LootTest confere que so' isto passa da base da Alpha)
LIBERADOS = {
    "Q10": ["water_bucket", "wheat_seeds", "beetroot_seeds", "pumpkin_seeds", "melon_seeds"],
    "Q33": ["paper", "string", "candle", "torch", "flint_and_steel", "iron_nugget"],
    "Q34": ["bow", "crossbow", "arrow"],
    "Q35": ["diamond_sword", "diamond_helmet", "diamond_chestplate", "diamond_leggings", "diamond_boots"],
}

# As mensagens do loot ao jogador, nas duas linguas das Ruinas (a revisao independente de 21/11/2026: nada fixo em portugues). As chaves sao
# as do Vasculhar.MENSAGEM_NADA e do MENSAGEM_JA_REVIRADO (a L3 usa as mesmas no RuinasQueGuardam). Os textos sao PROPOSTA: (pt_br, en_us).
LANG = os.path.join(RAIZ, "mods", "ruinas", "src", "main", "resources", "assets", "devilsden_ruinas", "lang")
MENSAGENS = {
    "devilsden_ruinas.vasculhar.nada": ("Nada de útil.", "Nothing useful."),
    "devilsden_ruinas.vasculhar.ja_revirado": ("Já foi revirado.", "Already searched."),
}

GASTO = (0.15, 0.65)    # a durabilidade que SOBRA na arma e na roupa achada (SetItemDamageFunction.java:39-49)
FOGO = 0.02             # a parte das espadas de ferro de T3, T4 e do cofre com o Aspecto Flamejante I (Q29: 1 a 3%)
ENCANTADO_T4 = 0.10     # a parte das pecas de ferro do T4 com Afiacao, Protecao ou Inquebravel I-II
ESCALA = 100            # os pesos do JSON sao inteiros: o peso decimal x 100

# Os pontos de cada comida = fome + saturacao (Foods.java da 1.20.1: nutrition + nutrition x saturationMod x 2)
PONTOS = {
    "apple": 6.4, "baked_potato": 11.0, "beetroot": 2.2, "beetroot_soup": 13.2, "bread": 11.0, "carrot": 6.6,
    "cooked_beef": 20.8, "cooked_chicken": 13.2, "cooked_cod": 11.0, "cooked_mutton": 15.6, "cooked_porkchop": 20.8,
    "cooked_salmon": 15.6, "cookie": 2.4, "dried_kelp": 1.6, "golden_apple": 13.6, "golden_carrot": 20.4, "honey_bottle": 7.2,
    "melon_slice": 3.2, "mushroom_stew": 13.2, "poisonous_potato": 3.2, "potato": 1.6, "pumpkin_pie": 12.8, "rotten_flesh": 4.8,
    "sweet_berries": 2.4,
}
# A pilha maxima de quem nao e' 64 (o resto e' 64)
PILHA = {"honey_bottle": 16, "beetroot_soup": 1, "mushroom_stew": 1, "water_bucket": 1}
SEMENTES = ("wheat_seeds", "beetroot_seeds", "pumpkin_seeds", "melon_seeds")
PECAS = ("helmet", "chestplate", "leggings", "boots")
# As cores do couro de 200 anos (None = a natural): cada peca sorteia uma; o set_nbt da 1.20.1 (display.color)
CORES_DO_COURO = (None, 0x4A3426, 0x2B2B2B, 0x6E6E6E, 0x46597A, 0x5C5E3A, 0x7A3B34)


# ----------------------------------------------------------------------------------------------------- as entradas
def comida(nome, peso, n=(1, 1)):
    assert nome in PONTOS, nome
    return [{"tipo": "item", "nome": nome, "peso": peso, "n": n}]


def coisa(nome, peso, n=(1, 1)):
    """O que nao e' comida nem arma: o balde e as sementes (Q10), a miudeza (Q33)."""
    return [{"tipo": "item", "nome": nome, "peso": peso, "n": n}]


def vazio(peso):
    return [{"tipo": "vazio", "peso": peso}]


def ref(tabela, peso):
    return [{"tipo": "ref", "nome": tabela, "peso": peso}]


def _gasta(nome, peso, encantos=None, cor=None):
    e = {"tipo": "item", "nome": nome, "peso": peso, "n": (1, 1), "gasto": True}
    if encantos:
        e["encantos"] = encantos
    if cor is not None:
        e["cor"] = cor
    return e


def espada(material, peso, nivel=0):
    """A espada gasta; a de ferro de T3, T4 e do cofre (nivel 3, 4, 5) com a de fogo; a de ferro do T4 e do cofre com o encanto da lista."""
    nome = material + "_sword"
    if material != "iron" or nivel < 3:
        return [_gasta(nome, peso)]
    fogo = FOGO if RESPOSTAS["Q29"] else 0.0
    encantada = ENCANTADO_T4 if nivel >= 4 else 0.0
    saida = [_gasta(nome, peso * (1 - fogo - encantada))]
    if encantada:
        saida.append(_gasta(nome, peso * encantada / 2, {"sharpness": (1, 2)}))
        saida.append(_gasta(nome, peso * encantada / 2, {"unbreaking": (1, 2)}))
    if fogo:
        saida.append(_gasta(nome, peso * fogo, {"fire_aspect": (1, 1)}))
    return saida


def armadura(material, peso, nivel=0, pecas=None):
    """Uma peca de armadura gasta (o peso dividido entre as pecas: as botas e o capacete mais que o peito); o couro com a cor de 200 anos;
    o ferro do T4 e do cofre com a Protecao ou o Inquebravel."""
    pesos = pecas or {"helmet": 0.3, "chestplate": 0.15, "leggings": 0.2, "boots": 0.35}
    total = sum(pesos.values())
    saida = []
    for peca, p in pesos.items():
        nome = ("chainmail" if material == "chain" else material) + "_" + peca
        w = peso * p / total
        if material == "leather":
            for cor in CORES_DO_COURO:
                saida.append(_gasta(nome, w * (0.4 if cor is None else 0.1), cor=cor))
        elif material == "iron" and nivel >= 4:
            saida.append(_gasta(nome, w * (1 - ENCANTADO_T4)))
            saida.append(_gasta(nome, w * ENCANTADO_T4 / 2, {"protection": (1, 2)}))
            saida.append(_gasta(nome, w * ENCANTADO_T4 / 2, {"unbreaking": (1, 2)}))
        else:
            saida.append(_gasta(nome, w))
    return saida


def escudo(peso):
    return [_gasta("shield", peso)]


def pool(rolls, *grupos):
    entradas = [e for g in grupos for e in g]
    return {"rolls": rolls if isinstance(rolls, tuple) else (rolls, rolls), "entradas": entradas}


# ----------------------------------------------------------------------------------------------------- os pedacos de cada papel
def lanche(peso_vazio):
    """O lanche esquecido (o resto da casa, o porta-luvas): biscoito, maca, alga; a comida de 200 anos rara."""
    return pool(1, vazio(peso_vazio), comida("cookie", 20, (1, 3)), comida("apple", 15), comida("bread", 8),
                comida("dried_kelp", 10, (1, 4)), comida("sweet_berries", 5, (1, 3)), comida("honey_bottle", 4),
                comida("rotten_flesh", 4), comida("poisonous_potato", 4))


def raro_da_comida(peso_vazio, extra=()):
    """O raro das tabelas de comida: o balde de agua e as sementes (Q10) e o que vier em extra."""
    grupos = [vazio(peso_vazio)]
    if RESPOSTAS["Q10"]:
        grupos += [coisa("water_bucket", 3), coisa("wheat_seeds", 4, (2, 6)), coisa("beetroot_seeds", 3, (2, 5)),
                   coisa("pumpkin_seeds", 2, (1, 3)), coisa("melon_seeds", 2, (1, 3))]
    grupos += list(extra)
    return pool(1, *grupos)


def miudeza():
    """Q33 = False: a miudeza volta ao GERAL (o papel, o barbante, a vela, a tocha, a pederneira, as pepitas)."""
    return pool(1, vazio(70), coisa("paper", 8, (1, 4)), coisa("string", 6, (1, 3)), coisa("candle", 4), coisa("torch", 5, (1, 3)),
                coisa("flint_and_steel", 2), coisa("iron_nugget", 5, (1, 4)))


def arco(nivel):
    """Q34 = False: o arco e a besta, com flechas, no T3 e no T4."""
    return pool(1, vazio(85 if nivel == 3 else 75), [_gasta("bow", 6)], [_gasta("crossbow", 3)], coisa("arrow", 6, (2, 8)))


def diamante(peso_vazio):
    """Q35 = False: o diamante rarissimo (T4 e o cofre)."""
    return pool(1, vazio(peso_vazio), [_gasta("diamond_sword", 1)], [_gasta("diamond_helmet", 1)], [_gasta("diamond_boots", 1)])


# ----------------------------------------------------------------------------------------------------- as tabelas
# id -> (o menor conteiner, os alvos {comida, arma, armadura}, o "fogo" esperado, as pools)
TABELAS = {}


def tabela(id_, menor, alvo, pools, fogo=False):
    TABELAS[id_] = {"menor": menor, "alvo": alvo, "fogo": fogo and RESPOSTAS["Q29"], "pools": [p for p in pools if p]}


def extras(nivel, papel):
    """As pools que as respostas "nao" acrescentam."""
    saida = []
    if not RESPOSTAS["Q33"] and papel == "geral":
        saida.append(miudeza())
    if not RESPOSTAS["Q34"] and nivel in (3, 4) and papel in ("arma", "roupa"):
        saida.append(arco(nivel))
    if not RESPOSTAS["Q35"] and nivel >= 4 and papel == "arma":
        saida.append(diamante(97))
    return saida


# --- COMIDA: a geladeira, o armario de cozinha, o freezer, o expositor
tabela("chests/comida_t0", 5, {"comida": 15.0}, [
    pool((1, 2), comida("bread", 10, (1, 2)), comida("potato", 8, (1, 3)), comida("carrot", 7, (1, 3)), comida("apple", 6, (1, 2)),
         comida("baked_potato", 5, (1, 2)), comida("cookie", 6, (2, 5)), comida("dried_kelp", 5, (2, 6)), comida("beetroot", 4, (1, 3)),
         comida("honey_bottle", 2), comida("pumpkin_pie", 2), comida("rotten_flesh", 2, (1, 2)), comida("poisonous_potato", 2, (1, 2))),
    raro_da_comida(80, [comida("cooked_porkchop", 2)]),
] + extras(0, "comida"))
tabela("chests/comida_t1", 5, {"comida": 26.0}, [
    pool((1, 3), comida("bread", 12, (1, 3)), comida("baked_potato", 7, (1, 3)), comida("cookie", 8, (2, 6)), comida("potato", 8, (1, 4)),
         comida("carrot", 8, (1, 4)), comida("beetroot", 5, (1, 4)), comida("apple", 7, (1, 3)), comida("dried_kelp", 6, (3, 8)),
         comida("honey_bottle", 4, (1, 2)), comida("pumpkin_pie", 3, (1, 2)), comida("melon_slice", 3, (1, 4)),
         comida("sweet_berries", 3, (2, 6)), comida("cooked_cod", 2, (1, 2)), comida("rotten_flesh", 2, (1, 3)),
         comida("poisonous_potato", 2, (1, 3))),
    raro_da_comida(70, [comida("cooked_beef", 2), comida("golden_carrot", 1)]),
])
tabela("chests/comida_t2", 5, {"comida": 16.0}, [
    pool((1, 2), comida("bread", 8, (1, 2)), comida("apple", 8, (1, 2)), comida("baked_potato", 5, (1, 2)), comida("honey_bottle", 6),
         comida("cookie", 5, (1, 4)), comida("beetroot_soup", 3), comida("dried_kelp", 4, (2, 5)), comida("carrot", 4, (1, 2)),
         comida("rotten_flesh", 2)),
    raro_da_comida(90, [comida("golden_apple", 2)]),
])
tabela("chests/comida_t3", 5, {"comida": 16.0}, [
    pool((1, 2), comida("bread", 10, (1, 2)), comida("baked_potato", 6, (1, 2)), comida("beetroot_soup", 4), comida("mushroom_stew", 3),
         comida("cookie", 5, (1, 3)), comida("apple", 4, (1, 2)), comida("potato", 5, (1, 3)), comida("rotten_flesh", 3, (1, 2)),
         comida("poisonous_potato", 2, (1, 2))),
    raro_da_comida(92),
])
tabela("chests/comida_t4", 5, {"comida": 22.0}, [
    pool((1, 2), comida("bread", 10, (1, 2)), comida("baked_potato", 8, (1, 2)), comida("cooked_beef", 2, (1, 2)),
         comida("cooked_porkchop", 2, (1, 2)), comida("golden_carrot", 1), comida("dried_kelp", 6, (3, 8)), comida("cookie", 5, (2, 5)),
         comida("apple", 4, (1, 2)), comida("honey_bottle", 3), comida("cooked_salmon", 2)),
    raro_da_comida(85),
])

# --- ROUPA: o guarda-roupa, o armario de aco, o bau de pe' de cama, a mala, a arara
tabela("chests/roupa_t0", 5, {"comida": 1.1, "armadura": 0.50}, [
    pool(1, vazio(50), armadura("leather", 50)),
    pool(1, vazio(75), comida("cookie", 10, (1, 2)), comida("apple", 8), comida("dried_kelp", 7, (1, 3))),
])
tabela("chests/roupa_t1", 5, {"comida": 1.1, "armadura": 0.76}, [
    pool(1, vazio(40), armadura("leather", 60)),
    pool(1, vazio(60), armadura("leather", 40)),
    pool(1, vazio(75), comida("cookie", 10, (1, 2)), comida("apple", 8), comida("dried_kelp", 7, (1, 3))),
])
tabela("chests/roupa_t2", 5, {"comida": 1.1, "armadura": 0.60}, [
    pool(1, vazio(40), armadura("leather", 51, pecas={"helmet": 0.5, "boots": 0.5}), armadura("iron", 9, pecas={"helmet": 1.0})),
    pool(1, vazio(75), comida("cookie", 10, (1, 2)), comida("apple", 8), comida("dried_kelp", 7, (1, 3))),
])
tabela("chests/roupa_t3", 5, {"comida": 1.1, "arma": 0.15, "armadura": 0.55}, [
    pool(1, vazio(45), armadura("chain", 41), armadura("iron", 14)),
    pool(1, vazio(85), espada("iron", 8, 3), espada("stone", 7)),
    pool(1, vazio(75), comida("cookie", 10, (1, 2)), comida("apple", 8), comida("dried_kelp", 7, (1, 3))),
] + extras(3, "roupa"), fogo=True)
tabela("chests/roupa_t4", 5, {"comida": 1.1, "arma": 0.20, "armadura": 0.62}, [
    pool(1, vazio(38), armadura("chain", 19), armadura("iron", 43, 4)),
    pool(1, vazio(80), espada("iron", 18, 4), espada("stone", 2)),
    pool(1, vazio(75), comida("cookie", 10, (1, 2)), comida("apple", 8), comida("dried_kelp", 7, (1, 3))),
] + extras(4, "roupa"), fogo=True)

# --- ARMA: o armario de armas FECHADO, o de provas, o paiol (o aberto, com as armas desenhadas, e' o vazio)
tabela("chests/arma_t0", 5, {"arma": 0.50, "armadura": 0.15}, [
    pool(1, vazio(50), espada("wooden", 20), espada("stone", 25), espada("iron", 5)),
    pool(1, vazio(85), armadura("leather", 15)),
])
tabela("chests/arma_t1", 5, {"arma": 0.45, "armadura": 0.20}, [
    pool(1, vazio(55), espada("stone", 30), espada("iron", 15)),
    pool(1, vazio(80), armadura("leather", 20)),
    pool(1, vazio(95), escudo(5)),
])
tabela("chests/arma_t2", 5, {"arma": 0.40, "armadura": 0.15}, [
    pool(1, vazio(60), espada("stone", 25), espada("iron", 15)),
    pool(1, vazio(85), armadura("leather", 10), armadura("iron", 5, pecas={"helmet": 1.0})),
    pool(1, vazio(95), escudo(5)),
])
tabela("chests/arma_t3", 5, {"comida": 1.0, "arma": 0.55, "armadura": 0.55}, [
    pool(1, vazio(45), espada("iron", 28, 3), espada("stone", 27)),
    pool(1, vazio(45), armadura("chain", 41), armadura("iron", 14)),
    pool(1, vazio(90), escudo(10)),
    pool(1, vazio(85), comida("bread", 5), comida("cookie", 10, (1, 3))),
] + extras(3, "arma"), fogo=True)
tabela("chests/arma_t4", 5, {"comida": 1.0, "arma": 0.62, "armadura": 0.62}, [
    pool(1, vazio(38), espada("iron", 56, 4), espada("stone", 6)),
    pool(1, vazio(38), armadura("chain", 19), armadura("iron", 43, 4)),
    pool(1, vazio(85), escudo(15)),
    pool(1, vazio(85), comida("bread", 5), comida("cookie", 10, (1, 3))),
] + extras(4, "arma"), fogo=True)

# --- GERAL: o gaveteiro, o criado-mudo, o arquivo, a bancada, o bau de brinquedos (a miudeza saiu: Q33)
tabela("chests/geral_t0", 5, {"comida": 4.0, "arma": 0.05, "armadura": 0.08}, [
    lanche(30),
    pool(1, vazio(95), espada("wooden", 2), espada("stone", 3)),
    pool(1, vazio(92), armadura("leather", 8)),
] + extras(0, "geral"))
tabela("chests/geral_t1", 5, {"comida": 5.0, "arma": 0.08, "armadura": 0.05}, [
    lanche(22),
    pool(1, vazio(92), espada("stone", 6), espada("iron", 2)),
    pool(1, vazio(95), armadura("leather", 5)),
] + extras(1, "geral"))
tabela("chests/geral_t2", 5, {"comida": 4.5, "arma": 0.04, "armadura": 0.05}, [
    lanche(25),
    pool(1, vazio(96), espada("stone", 4)),
    pool(1, vazio(95), armadura("leather", 5)),
] + extras(2, "geral"))
tabela("chests/geral_t3", 5, {"comida": 4.5, "arma": 0.08, "armadura": 0.06}, [
    lanche(25),
    pool(1, vazio(92), espada("stone", 5), espada("iron", 3, 3)),
    pool(1, vazio(94), armadura("chain", 6)),
] + extras(3, "geral"), fogo=True)
tabela("chests/geral_t4", 5, {"comida": 5.0, "arma": 0.10, "armadura": 0.08}, [
    lanche(22),
    pool(1, vazio(90), espada("iron", 7, 4), espada("stone", 3)),
    pool(1, vazio(92), armadura("chain", 4), armadura("iron", 4, 4)),
] + extras(4, "geral"), fogo=True)

# --- REMEDIO: o armario de remedios, o carrinho de emergencia, a geladeira de vacinas (o mel e a maca; a maca dourada rara)
tabela("chests/remedio_t0", 5, {"comida": 3.8}, [
    pool(1, vazio(40), comida("honey_bottle", 30), comida("apple", 15), comida("golden_apple", 1)),
])
tabela("chests/remedio_t1", 5, {"comida": 6.0}, [
    pool((1, 2), vazio(35), comida("honey_bottle", 30), comida("apple", 15), comida("sweet_berries", 8, (1, 3)), comida("golden_apple", 2)),
])
tabela("chests/remedio_t2", 5, {"comida": 10.0}, [
    pool((1, 2), vazio(20), comida("honey_bottle", 35, (1, 2)), comida("apple", 20, (1, 2)), comida("golden_apple", 3)),
])
tabela("chests/remedio_t3", 5, {"comida": 6.0}, [
    pool((1, 2), vazio(35), comida("honey_bottle", 30), comida("apple", 15), comida("sweet_berries", 8, (1, 3)), comida("golden_apple", 2)),
])
tabela("chests/remedio_t4", 5, {"comida": 10.0}, [
    pool((1, 2), vazio(20), comida("honey_bottle", 35, (1, 2)), comida("apple", 20, (1, 2)), comida("golden_apple", 5)),
])

# --- o cofre FECHADO (1 em 10 cofres): o raro do loot
tabela("chests/cofre_fechado", 5, {"comida": 5.0, "arma": 0.25, "armadura": 0.25}, [
    pool(1, vazio(75), espada("iron", 25, 5)),
    pool(1, vazio(75), armadura("iron", 20, 5), armadura("chain", 5)),
    pool(1, vazio(70), comida("golden_apple", 30)),
] + extras(5, "arma"), fogo=True)

# --- os 14 de hoje (a Construcao grava chests/<categoria>): a mistura dos papeis do lugar
MISTURAS = {
    "casa": (0, {"comida": 40, "geral": 30, "roupa": 22, "remedio": 5, "arma": 3}),
    "obra": (0, {"geral": 55, "roupa": 25, "comida": 15, "arma": 5}),
    "entulho": (0, {"geral": 60, "roupa": 20, "comida": 20}),
    "escritorio": (1, {"geral": 60, "roupa": 20, "comida": 10, "remedio": 5, "arma": 5}),
    "mercado": (1, {"comida": 85, "geral": 10, "remedio": 5}),
    "posto": (1, {"comida": 45, "geral": 40, "roupa": 10, "arma": 5}),
    "escola": (1, {"geral": 60, "comida": 25, "roupa": 10, "remedio": 5}),
    "shopping": (1, {"roupa": 50, "geral": 25, "comida": 20, "arma": 5}),
    "igreja": (1, {"geral": 60, "comida": 30, "roupa": 10}),
    "galpao": (1, {"geral": 60, "roupa": 15, "comida": 15, "arma": 10}),
    "farmacia": (2, {"remedio": 60, "comida": 15, "geral": 15, "roupa": 10}),
    "bombeiros": (2, {"roupa": 45, "geral": 20, "comida": 20, "arma": 10, "remedio": 5}),
    "delegacia": (3, {"arma": 35, "roupa": 25, "geral": 20, "comida": 15, "remedio": 5}),
    "presidio": (3, {"comida": 35, "geral": 30, "roupa": 20, "arma": 10, "remedio": 5}),
}

# --- o vasculhar (o clique solta ate' 3 pilhas: o menor e' 3)
tabela("vasculhar/comida", 3, {"comida": 11.0}, [
    pool((1, 2), vazio(10), comida("bread", 10), comida("apple", 10, (1, 2)), comida("carrot", 8, (1, 3)), comida("potato", 8, (1, 3)),
         comida("cookie", 8, (1, 4)), comida("dried_kelp", 6, (2, 5)), comida("baked_potato", 5), comida("sweet_berries", 5, (1, 4)),
         comida("melon_slice", 4, (1, 3)), comida("honey_bottle", 3), comida("rotten_flesh", 3), comida("poisonous_potato", 3)),
    raro_da_comida(90),
])
tabela("vasculhar/roupa", 3, {"comida": 1.1, "armadura": 0.45}, [
    pool(1, vazio(55), armadura("leather", 45)),
    pool(1, vazio(75), comida("cookie", 10, (1, 2)), comida("apple", 8), comida("dried_kelp", 7, (1, 3))),
])
tabela("vasculhar/arma", 3, {"arma": 0.45, "armadura": 0.45}, [
    pool(1, vazio(55), espada("iron", 30, 4), espada("stone", 15)),
    pool(1, vazio(55), armadura("chain", 20), armadura("iron", 25, 4)),
    pool(1, vazio(90), escudo(10)),
], fogo=True)
tabela("vasculhar/geral", 3, {"comida": 3.5, "arma": 0.04}, [
    lanche(40),
    pool(1, vazio(96), espada("stone", 3), espada("wooden", 1)),
])
tabela("vasculhar/remedio", 3, {"comida": 7.0}, [
    pool((1, 2), vazio(40), comida("honey_bottle", 30), comida("apple", 20), comida("golden_apple", 2)),
])
tabela("vasculhar/lixo", 3, {"comida": 1.5}, [
    pool(1, vazio(75), comida("rotten_flesh", 15, (1, 3)), comida("poisonous_potato", 8), comida("cookie", 2)),
])
tabela("vasculhar/entulho", 3, {"comida": 0.3, "arma": 0.02, "armadura": 0.03}, [
    pool(1, vazio(92), comida("rotten_flesh", 3), espada("stone", 2), armadura("leather", 3, pecas={"boots": 1.0})),
])

# --- os veiculos (a L2 grava; o menor e' o porta-luvas, 5)
tabela("veiculos/cabine", 5, {"comida": 3.0, "arma": 0.03}, [
    lanche(45),
    pool(1, vazio(97), espada("stone", 2), espada("wooden", 1)),
])
tabela("veiculos/portamalas", 5, {"comida": 8.5, "arma": 0.02, "armadura": 0.08}, [
    pool((1, 2), vazio(30), comida("bread", 10), comida("apple", 10, (1, 2)), comida("potato", 8, (1, 3)), comida("carrot", 6, (1, 2)),
         comida("baked_potato", 4), comida("dried_kelp", 6, (2, 5)), comida("cookie", 6, (1, 4)), comida("rotten_flesh", 4)),
    pool(1, vazio(92), armadura("leather", 8)),
    pool(1, vazio(98), espada("stone", 2)),
])
tabela("veiculos/cacamba", 5, {"comida": 0.8, "arma": 0.02}, [
    pool(1, vazio(85), comida("rotten_flesh", 4), comida("poisonous_potato", 3), comida("potato", 4, (1, 3)), comida("apple", 2),
         espada("stone", 2)),
])
tabela("veiculos/bagageiro", 5, {"comida": 4.0, "armadura": 0.25}, [
    pool(1, vazio(75), armadura("leather", 25)),
    lanche(35),
])
tabela("veiculos/cozinha_de_bordo", 5, {"comida": 12.0}, [
    pool((1, 2), vazio(15), comida("cookie", 30, (2, 5)), comida("bread", 20), comida("honey_bottle", 15), comida("dried_kelp", 10, (2, 4)),
         comida("apple", 10)),
])
tabela("veiculos/viatura", 5, {"comida": 3.2, "arma": 0.10, "armadura": 0.10}, [
    pool(1, vazio(90), espada("iron", 8, 3), espada("stone", 2)),
    pool(1, vazio(90), armadura("chain", 8), armadura("iron", 2)),
    pool(1, vazio(95), escudo(5)),
    pool(1, vazio(55), comida("cookie", 25, (1, 3)), comida("bread", 10), comida("dried_kelp", 10, (1, 4))),
], fogo=True)
tabela("veiculos/carro_forte", 5, {"comida": 3.6, "arma": 0.20, "armadura": 0.15}, [
    pool(1, vazio(80), espada("iron", 15, 3), espada("stone", 5)),
    pool(1, vazio(85), armadura("chain", 10), armadura("iron", 5)),
    pool(1, vazio(90), comida("golden_apple", 10)),
    pool(1, vazio(60), comida("cookie", 25, (1, 3)), comida("bread", 10), comida("dried_kelp", 5, (1, 4))),
], fogo=True)
tabela("veiculos/ambulancia", 5, {"comida": 9.0}, [
    pool((1, 2), vazio(30), comida("honey_bottle", 30), comida("apple", 25, (1, 2)), comida("cookie", 10, (1, 3)), comida("golden_apple", 3)),
])
tabela("veiculos/bombeiro", 5, {"comida": 3.2, "armadura": 0.30}, [
    pool(1, vazio(70), armadura("leather", 25, pecas={"helmet": 0.5, "boots": 0.5}), armadura("iron", 5, pecas={"helmet": 1.0})),
    pool(1, vazio(55), comida("cookie", 25, (1, 3)), comida("bread", 10), comida("dried_kelp", 10, (1, 4))),
])
tabela("veiculos/militar", 5, {"comida": 6.0, "arma": 0.30, "armadura": 0.30}, [
    pool(1, vazio(70), espada("iron", 25, 4), espada("stone", 5)),
    pool(1, vazio(70), armadura("chain", 10), armadura("iron", 20, 4)),
    pool(1, vazio(92), escudo(8)),
    pool(1, vazio(40), comida("bread", 25), comida("baked_potato", 20), comida("dried_kelp", 15, (2, 5))),
], fogo=True)
tabela("veiculos/bauleto", 5, {"comida": 3.0}, [lanche(45)])
tabela("veiculos/entrega", 5, {"comida": 18.0}, [
    pool((1, 2), comida("bread", 20, (1, 2)), comida("baked_potato", 15, (1, 2)), comida("cooked_chicken", 10), comida("pumpkin_pie", 10),
         comida("cookie", 15, (2, 6)), comida("rotten_flesh", 10, (1, 3))),
])

# --- a carga de um tipo so' (o achado raro: o caminhao-bau, o conteiner, o vagao fechado); o menor e' 9
CARGAS = {
    "pao": (20, pool((1, 3), comida("bread", 1, (4, 12)))),
    "batata": (20, pool((1, 3), comida("potato", 1, (8, 24)))),
    "cenoura": (15, pool((1, 3), comida("carrot", 1, (6, 16)))),
    "maca": (15, pool((1, 3), comida("apple", 1, (6, 16)))),
    "alga": (10, pool((1, 3), comida("dried_kelp", 1, (16, 32)))),
    "biscoito": (10, pool((1, 3), comida("cookie", 1, (8, 24)))),
    "couro": (5, pool((2, 4), armadura("leather", 1))),
    "podre": (5, pool((1, 3), comida("rotten_flesh", 3, (4, 16)), comida("poisonous_potato", 1, (2, 8)))),
}
for _nome, (_peso, _pool) in CARGAS.items():
    tabela("carga/so_" + _nome, 9, None, [_pool])
tabela("carga/mercadoria", 9, {"comida": 108.0, "armadura": 0.05},
       [pool(1, *[ref("carga/so_" + n, p) for n, (p, _) in CARGAS.items()])])

# as misturas dos 14 (depois das tabelas dos papeis, para a conta dos alvos)
for _cat, (_nivel, _mistura) in MISTURAS.items():
    tabela("chests/" + _cat, 5, "mistura", [pool(1, *[ref("chests/%s_t%d" % (papel, _nivel), p) for papel, p in _mistura.items()])],
           fogo=_nivel >= 3 and any(p in _mistura for p in ("arma", "roupa", "geral")))


# ----------------------------------------------------------------------------------------------------- a conta (exata, pelos pesos)
def _rolls(p):
    a, b = p["rolls"]
    return list(range(a, b + 1))


def _peso_total(p):
    return sum(e["peso"] for e in p["entradas"])


def esperado(id_, f):
    """A media de f por guardado aberto (f(entrada de item) = o valor de uma pilha)."""
    total = 0.0
    for p in TABELAS[id_]["pools"]:
        w = _peso_total(p)
        media = sum(_rolls(p)) / len(_rolls(p))
        por = 0.0
        for e in p["entradas"]:
            if e["tipo"] == "item":
                por += e["peso"] / w * f(e)
            elif e["tipo"] == "ref":
                por += e["peso"] / w * esperado(e["nome"], f)
        total += media * por
    return total


def chance(id_, eh):
    """A chance de o guardado ter ao menos uma pilha que eh(entrada)."""
    nada = 1.0
    for p in TABELAS[id_]["pools"]:
        w = _peso_total(p)
        q = 0.0
        for e in p["entradas"]:
            if e["tipo"] == "item" and eh(e):
                q += e["peso"] / w
            elif e["tipo"] == "ref":
                q += e["peso"] / w * chance(e["nome"], eh)
        rolls = _rolls(p)
        nada *= sum((1 - q) ** r for r in rolls) / len(rolls)
    return 1 - nada


def pilhas(id_):
    """O maximo de pilhas que a tabela pode dar."""
    n = 0
    for p in TABELAS[id_]["pools"]:
        maior = 0
        for e in p["entradas"]:
            if e["tipo"] == "item":
                maior = max(maior, 1)
            elif e["tipo"] == "ref":
                maior = max(maior, pilhas(e["nome"]))
        n += p["rolls"][1] * maior
    return n


def pontos(e):
    return PONTOS.get(e["nome"], 0.0) * (e["n"][0] + e["n"][1]) / 2


def eh_arma(e):
    return e["nome"].endswith("_sword")


def eh_armadura(e):
    return any(e["nome"].endswith("_" + p) for p in PECAS)


def eh_ferro(e):
    return e["nome"] == "iron_sword"


def eh_fogo(e):
    return e["nome"] == "iron_sword" and "fire_aspect" in e.get("encantos", {})


def medidas(id_):
    ferro = esperado(id_, lambda e: 1.0 if eh_ferro(e) else 0.0)
    return {
        "comida": esperado(id_, pontos),
        "arma": chance(id_, eh_arma),
        "armadura": chance(id_, eh_armadura),
        "escudo": chance(id_, lambda e: e["nome"] == "shield"),
        "balde": chance(id_, lambda e: e["nome"] == "water_bucket"),
        "sementes": chance(id_, lambda e: e["nome"] in SEMENTES),
        "fogo": esperado(id_, lambda e: 1.0 if eh_fogo(e) else 0.0) / ferro if ferro else 0.0,
        "pilhas": pilhas(id_),
        "vazio": 1 - chance(id_, lambda e: True),
    }


def tolerancia(alvo, piso):
    """A regra do LootTest: 20% do alvo, com um piso para os alvos pequenos."""
    return max(0.2 * alvo, piso)


# ----------------------------------------------------------------------------------------------------- o JSON da 1.20.1
def _numero(a, b):
    return float(a) if a == b else {"type": "minecraft:uniform", "min": float(a), "max": float(b)}


def entrada_json(e, fator):
    if e["tipo"] == "vazio":
        return {"type": "minecraft:empty", "weight": max(1, round(e["peso"] * fator))}
    if e["tipo"] == "ref":
        return {"type": "minecraft:loot_table", "name": "devilsden_ruinas:" + e["nome"], "weight": max(1, round(e["peso"] * fator))}
    saida = {"type": "minecraft:item", "name": "minecraft:" + e["nome"], "weight": max(1, round(e["peso"] * fator))}
    funcoes = []
    if e["n"] != (1, 1):
        funcoes.append({"function": "minecraft:set_count", "count": _numero(*e["n"])})
    if e.get("gasto"):
        funcoes.append({"function": "minecraft:set_damage", "damage": _numero(*GASTO)})
    if e.get("encantos"):
        funcoes.append({"function": "minecraft:set_enchantments",
                        "enchantments": {"minecraft:" + k: _numero(*v) for k, v in e["encantos"].items()}})
    if e.get("cor") is not None:
        funcoes.append({"function": "minecraft:set_nbt", "tag": "{display:{color:%d}}" % e["cor"]})
    if funcoes:
        saida["functions"] = funcoes
    return saida


def tabela_json(t):
    pools = []
    for p in t["pools"]:
        # o peso decimal vira inteiro: x ESCALA (as fracoes do fogo e do encanto pedem a escala)
        pools.append({"rolls": _numero(*p["rolls"]), "bonus_rolls": 0.0, "entries": [entrada_json(e, ESCALA) for e in p["entradas"]]})
    return {"type": "minecraft:chest", "pools": pools}


def conferir():
    """O que o gerador recusa (o LootTest confere de novo, por conta propria): junta todas as falhas e para no fim."""
    falhas = []
    for id_, t in TABELAS.items():
        for p in t["pools"]:
            for e in p["entradas"]:
                if e["tipo"] == "item":
                    assert e["n"][1] <= PILHA.get(e["nome"], 1 if e.get("gasto") else 64), (id_, e["nome"], e["n"])
                    if e["nome"] in SEMENTES or e["nome"] == "water_bucket":
                        assert "comida" in id_, ("o balde e as sementes so' nas de comida", id_)
        m = medidas(id_)
        assert m["pilhas"] <= t["menor"], (id_, "pilhas", m["pilhas"], t["menor"])
        if isinstance(t["alvo"], dict):
            for chave, piso in (("comida", 0.5), ("arma", 0.02), ("armadura", 0.02)):
                alvo = t["alvo"].get(chave, 0.0)
                if abs(m[chave] - alvo) > tolerancia(alvo, piso):
                    falhas.append((id_, chave, round(m[chave], 3), alvo))
        if t["fogo"] and not 0.01 <= m["fogo"] <= 0.03:
            falhas.append((id_, "fogo", round(m["fogo"], 4)))
        if not t["fogo"] and m["fogo"] != 0.0:
            falhas.append((id_, "fogo fora de T3/T4/cofre", m["fogo"]))
    assert not falhas, "\n".join(map(str, falhas))


def mensagens():
    """Escreve as MENSAGENS no pt_br.json e no en_us.json das Ruinas (as outras chaves, de outros geradores, ficam como estao)."""
    for arquivo, i in (("pt_br.json", 0), ("en_us.json", 1)):
        caminho = os.path.join(LANG, arquivo)
        dados = json.load(open(caminho, encoding="utf-8"))
        for chave, textos in MENSAGENS.items():
            dados[chave] = textos[i]
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(dados, f, indent=2, ensure_ascii=False)
            f.write("\n")


def _alheios():
    """Os arquivos (e o tamanho) das pastas de loot_tables/ que nao sao deste gerador: antes e depois de escrever, iguais."""
    saida = {}
    if os.path.isdir(DESTINO):
        for pasta in sorted(os.listdir(DESTINO)):
            if pasta in PASTAS_DA_L0:
                continue
            for raiz, _, arquivos in os.walk(os.path.join(DESTINO, pasta)):
                for nome in arquivos:
                    caminho = os.path.join(raiz, nome)
                    saida[os.path.relpath(caminho, DESTINO)] = os.path.getsize(caminho)
    return saida


def main():
    # os alvos das misturas: a conta da propria mistura (as partes ja' conferidas)
    for id_, t in TABELAS.items():
        if t["alvo"] == "mistura":
            m = medidas(id_)
            t["alvo"] = {k: round(m[k], 3) for k in ("comida", "arma", "armadura")}
    conferir()
    for id_ in TABELAS:
        assert id_.split("/")[0] in PASTAS_DA_L0, ("tabela fora das pastas da L0", id_)
    alheios = _alheios()
    for pasta in PASTAS_DA_L0:
        caminho = os.path.join(DESTINO, pasta)
        if os.path.isdir(caminho):
            shutil.rmtree(caminho)
    for id_, t in TABELAS.items():
        caminho = os.path.join(DESTINO, *id_.split("/")) + ".json"
        os.makedirs(os.path.dirname(caminho), exist_ok=True)
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(tabela_json(t), f, indent=2, ensure_ascii=False)
            f.write("\n")
    alvos = {"respostas": RESPOSTAS, "liberados": sorted({i for q, itens in LIBERADOS.items() if not RESPOSTAS[q] for i in itens}),
             "tabelas": {}}
    for id_, t in sorted(TABELAS.items()):
        a = t["alvo"] or {}
        alvos["tabelas"]["devilsden_ruinas:" + id_] = {"menor": t["menor"], "comida": a.get("comida", 0.0), "arma": a.get("arma", 0.0),
                                                       "armadura": a.get("armadura", 0.0), "fogo": t["fogo"],
                                                       "conferir": t["alvo"] is not None}
    assert _alheios() == alheios, "o gerador mexeu numa pasta que nao e' dele (a blocks/?)"
    os.makedirs(os.path.dirname(ALVOS), exist_ok=True)
    with open(ALVOS, "w", encoding="utf-8", newline="\n") as f:
        json.dump(alvos, f, indent=1, ensure_ascii=False, sort_keys=True)
        f.write("\n")
    mensagens()
    print(f"{len(TABELAS)} tabelas em {os.path.relpath(DESTINO, RAIZ)}; os alvos em {os.path.relpath(ALVOS, RAIZ)}; "
          f"{len(MENSAGENS)} mensagens nas duas linguas das Ruinas")
    if "--lista" in sys.argv:
        print("\n| tabela | menor | pilhas | comida (pontos) | arma | armadura | escudo | balde | sementes | fogo/ferro | vazio |")
        print("|---|---|---|---|---|---|---|---|---|---|---|")
        for id_ in sorted(TABELAS):
            m = medidas(id_)
            print(f"| {id_} | {TABELAS[id_]['menor']} | {m['pilhas']} | {m['comida']:.1f} | {100 * m['arma']:.0f}% | "
                  f"{100 * m['armadura']:.0f}% | {100 * m['escudo']:.0f}% | {100 * m['balde']:.1f}% | {100 * m['sementes']:.0f}% | "
                  f"{100 * m['fogo']:.1f}% | {100 * m['vazio']:.0f}% |")


if __name__ == "__main__":
    main()
