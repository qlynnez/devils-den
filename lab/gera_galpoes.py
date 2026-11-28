# -*- coding: utf-8 -*-
"""GERA os JSON do terminal de carga e da estacao (M4A1b, mod Ruinas): os blockstates, os modelos de bloco e de item, as
tabelas de loot, os nomes (pt_br e en_us) e a tag da picareta dos blocos novos:
- a LAJE DE CONCRETO (o deque do cais: a laje da textura do concreto);
- o CONTEINER das pilhas (as seis cores x o lado, a porta fechada e a porta aberta x as quatro facings): um cubo, o lado com a
  chapa ondulada, o teto com a onda atravessada, o fundo escuro, e a ponta da porta (a north do modelo) girada pela facing;
- o LETREIRO DA ESTACAO (a locomotiva de frente nas duas faces, como os letreiros do M3c2);
- o RELOGIO parado (o mostrador nas duas faces, a hora de 0 a 3);
- o PALLET de madeira (o ajuste do M4A1, 07/10/2026: "os blocos de pallet [...] ligados a logistica"): 16 x 12 px e 2,5 px de
  alto (as tabuas de baixo, os nove tocos, as tres travessas e as cinco tabuas de cima), o comprido para a facing; as onze
  formas (o vazio, o quebrado, a pilha de 2 a 6, as caixas, os sacos, o fardo embrulhado, as caixas caidas) e, com laje=true, a
  meia laje de concreto embaixo (o pallet no cais). Sem palavra, sem marca. Pede machado (a tag mineable/axe).
As texturas saem de lab/gera_texturas.py ("o terminal de carga e a estacao", sementes 9801 a 9835; "a logistica", 9971 a
9976).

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
import sys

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
# os de madeira (a tag do machado, e nao a da picareta)
NOMES_DE_MADEIRA = {
    "pallet": ("Pallet", "Pallet"),
}
TAG_MACHADO = os.path.join(DESTINO, "data", "minecraft", "tags", "blocks", "mineable", "axe.json")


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


# A MISTURA PELO CLIENTE no relogio das Ruinas (a F1 da rota nova, 27/11/2026; a P4 do dono, 14/11/2026: as rachaduras tambem nos outros
# relogios): a estacao, a torre de 4 relogios e o centro da rotatoria, a ceu aberto ha 200 anos; a lista de cada hora com a face inteira, a
# rachada e a quebrada (as texturas do lab/gera_texturas.py, o _relogio) e o peso (PROPOSTA do agente: o inteiro 30%, o rachado 40%, o
# quebrado 30%; o medido vale). O cliente sorteia pela posicao (o MisturaDoClienteTest da decoracao confere a conta). --sem-mistura: a de antes.
FACES_DO_RELOGIO = (("", 3), ("_rachado", 4), ("_quebrado", 3))
SEM_MISTURA = "--sem-mistura" in sys.argv


def relogio():
    variantes = {}
    for hora in range(4):
        for desgaste, _ in FACES_DO_RELOGIO:
            nome = "relogio_%d%s" % (hora, desgaste)
            modelo(nome, {"parent": "minecraft:block/cube", "textures": {
                "particle": tex(nome), "north": tex(nome), "south": tex(nome), "east": tex("letreiro_lado"), "west": tex("letreiro_lado"),
                "up": tex("letreiro_lado"), "down": tex("letreiro_lado")}})
        for facing, y in FACINGS.items():
            lista = []
            for desgaste, peso in FACES_DO_RELOGIO[:1] if SEM_MISTURA else FACES_DO_RELOGIO:
                v = {"model": NS + "block/relogio_%d%s" % (hora, desgaste)}
                if y:
                    v["y"] = y
                if peso != 1 and not SEM_MISTURA:
                    v["weight"] = peso
                lista.append(v)
            variantes["facing=%s,hora=%d" % (facing, hora)] = lista[0] if len(lista) == 1 else lista
    estados("relogio", {"variants": variantes})
    item("relogio", {"parent": NS + "block/relogio_0"})
    loot("relogio", [{"type": "minecraft:item", "name": NS + "relogio"}])


# ========================================================================================= o pallet
FORMAS_DO_PALLET = ["vazio", "quebrado", "pilha_2", "pilha_3", "pilha_4", "pilha_5", "pilha_6", "caixas", "sacos", "fardo", "caixas_caidas"]
TABUAS_DE_CIMA = [(2.0, 3.8), (4.55, 6.35), (7.1, 8.9), (9.65, 11.45), (12.2, 14.0)]
FILEIRAS = [(2.0, 4.0), (7.0, 9.0), (12.0, 14.0)]       # as tabuas de baixo e os tocos, em x
LINHAS = [(0.0, 2.0), (7.0, 9.0), (14.0, 16.0)]          # os tocos e as travessas, em z


def caixa(de, ate, textura, rot=None):
    """Um elemento com a mesma textura em todas as faces; a UV de cada face pelo tamanho dela, dentro do 0..16 (a coordenada
    acima de 16, a da pilha alta, volta para dentro da textura)."""
    def faixa(a, b):
        largura = min(16.0, b - a)
        inicio = a % 16 if a < 16 else 0.0
        inicio = min(inicio, 16.0 - largura)
        return round(inicio, 3), round(inicio + largura, 3)

    x0, y0, z0 = de
    x1, y1, z1 = ate
    ux = faixa(x0, x1)
    uz = faixa(z0, z1)
    vy = faixa(max(0.0, 16 - y1), max(0.0, 16 - y1) + (y1 - y0))
    faces = {"north": [ux[0], vy[0], ux[1], vy[1]], "south": [ux[0], vy[0], ux[1], vy[1]], "east": [uz[0], vy[0], uz[1], vy[1]],
             "west": [uz[0], vy[0], uz[1], vy[1]], "up": [ux[0], uz[0], ux[1], uz[1]], "down": [ux[0], uz[0], ux[1], uz[1]]}
    e = {"from": [round(c, 3) for c in de], "to": [round(c, 3) for c in ate],
         "faces": {k: {"uv": v, "texture": textura} for k, v in faces.items()}}
    if rot:
        e["rotation"] = rot
    return e


def um_pallet(y0, dx=0.0, dz=0.0, quebrado=False):
    """Um pallet com o pe em y0 (deslocado dx, dz): as tabuas de baixo, os tocos, as travessas e as tabuas de cima. O quebrado
    perdeu duas tabuas de cima e a travessa do meio, tem um toco partido e uma tabua solta, atravessada por cima."""
    els = []
    for i, (xa, xb) in enumerate(FILEIRAS):
        els.append(caixa([xa + dx, y0, 0 + dz], [xb + dx, y0 + 0.5, 16 + dz], "#madeira"))
        for j, (za, zb) in enumerate(LINHAS):
            alto = 0.6 if quebrado and (i, j) == (2, 1) else 1.0
            els.append(caixa([xa + dx, y0 + 0.5, za + dz], [xb + dx, y0 + 0.5 + alto, zb + dz], "#toco"))
    for j, (za, zb) in enumerate(LINHAS):
        if quebrado and j == 1:
            continue
        els.append(caixa([2 + dx, y0 + 1.5, za + dz], [14 + dx, y0 + 2.0, zb + dz], "#madeira"))
    for k, (xa, xb) in enumerate(TABUAS_DE_CIMA):
        if quebrado and k in (1, 3):
            continue
        els.append(caixa([xa + dx, y0 + 2.0, 0 + dz], [xb + dx, y0 + 2.5, 16 + dz], "#madeira"))
    if quebrado:
        # a tabua solta, atravessada por cima (girada 22,5 graus)
        els.append(caixa([3.5, y0 + 2.5, 7.1], [12.5, y0 + 3.0, 8.9], "#madeira", {"angle": 22.5, "axis": "y", "origin": [8, y0 + 2.5, 8]}))
    return els


def carga(forma, y0):
    """A carga em cima do pallet (o pe da carga em y0): as caixas de papelao (2 camadas, uma faltando em cima), os sacos (2 camadas
    cruzadas e um em cima), o fardo embrulhado no filme (com a cinta) ou as caixas caidas (duas de pe, uma tombada e uma
    inclinada)."""
    els = []
    if forma == "caixas":
        for x0, x1 in ((2.2, 7.9), (8.1, 13.8)):
            for z0, z1 in ((0.3, 7.9), (8.1, 15.7)):
                els.append(caixa([x0, y0, z0], [x1, y0 + 5, z1], "#papelao"))
        for x0, x1, z0, z1 in ((2.5, 7.7, 0.6, 7.7), (8.3, 13.5, 0.6, 7.7), (2.5, 7.7, 8.3, 15.4)):
            els.append(caixa([x0, y0 + 5, z0], [x1, y0 + 10, z1], "#papelao"))
    elif forma == "sacos":
        for x0, x1 in ((2.2, 5.9), (6.2, 9.8), (10.1, 13.8)):
            els.append(caixa([x0, y0, 0.5], [x1, y0 + 3, 15.5], "#saco"))
        for z0, z1 in ((0.5, 5.3), (5.6, 10.4), (10.7, 15.5)):
            els.append(caixa([2.2, y0 + 3, z0], [13.8, y0 + 6, z1], "#saco"))
        els.append(caixa([2.5, y0 + 6, 3.0], [6.2, y0 + 7, 13.0], "#saco"))
    elif forma == "fardo":
        els.append(caixa([2.3, y0, 0.3], [13.7, y0 + 11, 15.7], "#filme"))
        els.append(caixa([2.1, y0 + 4, 7.4], [13.9, y0 + 5, 8.6], "#cinta"))
    elif forma == "caixas_caidas":
        els.append(caixa([2.2, y0, 0.3], [7.9, y0 + 5, 7.9], "#papelao"))
        els.append(caixa([8.1, y0, 8.1], [13.8, y0 + 5, 15.7], "#papelao"))
        els.append(caixa([2.4, y0, 9.0], [7.4, y0 + 4.5, 15.2], "#papelao", {"angle": -22.5, "axis": "z", "origin": [2.4, y0, 12]}))
        els.append(caixa([8.6, y0, 1.0], [13.4, y0 + 4.5, 6.6], "#papelao", {"angle": 22.5, "axis": "x", "origin": [11, y0, 6.6]}))
    return els


# o deslocamento de cada pallet da pilha (px): um pouco fora do de baixo, sem padrao
DESLOCAMENTOS = [(0, 0), (0.5, -0.5), (-0.5, 0), (0, 0.5), (0.5, 0.5), (-0.5, -0.5)]


def pallet():
    texturas = {"madeira": tex("pallet_madeira"), "toco": tex("pallet_toco"), "papelao": tex("papelao"), "saco": tex("saco_de_rafia"),
                "filme": tex("filme"), "cinta": tex("cinta"), "laje": tex("concreto"), "particle": tex("pallet_madeira")}
    variantes = {}
    for laje in (False, True):
        y0 = 8.0 if laje else 0.0
        for forma in FORMAS_DO_PALLET:
            els = [caixa([0, 0, 0], [16, 8, 16], "#laje")] if laje else []
            if forma.startswith("pilha_"):
                for k in range(int(forma[-1])):
                    dx, dz = DESLOCAMENTOS[k]
                    els += um_pallet(y0 + 2.5 * k, dx, dz)
            else:
                els += um_pallet(y0, quebrado=forma == "quebrado")
                els += carga(forma, y0 + 2.5)
            nome = "pallet_" + forma + ("_na_laje" if laje else "")
            modelo(nome, {"parent": "minecraft:block/block", "textures": texturas, "elements": els})
            for facing, y in FACINGS.items():
                v = {"model": NS + "block/" + nome}
                if y:
                    v["y"] = y
                variantes["facing=%s,forma=%s,laje=%s" % (facing, forma, "true" if laje else "false")] = v
    estados("pallet", {"variants": variantes})
    item("pallet", {"parent": NS + "block/pallet_vazio"})
    loot("pallet", [{"type": "minecraft:item", "name": NS + "pallet"}])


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
    for arquivo, i in (("pt_br.json", 0), ("en_us.json", 1)):
        caminho = os.path.join(ASSETS, "lang", arquivo)
        dados = json.load(open(caminho, encoding="utf-8"))
        for bloco, nomes in NOMES_DE_MADEIRA.items():
            dados.setdefault("block.devilsden_ruinas." + bloco, nomes[i])
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(dados, f, indent=2, ensure_ascii=False)
            f.write("\n")
    for caminho, blocos in ((TAG, NOMES), (TAG_MACHADO, NOMES_DE_MADEIRA)):
        tag = json.load(open(caminho, encoding="utf-8"))
        for bloco in blocos:
            if NS + bloco not in tag["values"]:
                tag["values"].append(NS + bloco)
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(tag, f, indent=2, ensure_ascii=False)
            f.write("\n")


# ================================================================================= a conferencia
PROPRIEDADES = {
    "laje_de_concreto": {"type": ["bottom", "top", "double"]},
    "conteiner": {"cor": CORES, "facing": list(FACINGS), "parte": PARTES},
    "letreiro_estacao": {"facing": list(FACINGS)},
    "relogio": {"facing": list(FACINGS), "hora": [str(h) for h in range(4)]},
    "pallet": {"facing": list(FACINGS), "forma": FORMAS_DO_PALLET, "laje": ["false", "true"]},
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
            for w in v if isinstance(v, list) else [v]:
                m = w["model"].split("block/")[1]
                if not os.path.exists(os.path.join(pasta_m, m + ".json")):
                    print("ERRO", nome, "modelo inexistente", m)
                    erros += 1
    for n in ESCRITOS["block"]:
        m = json.load(open(os.path.join(pasta_m, n + ".json"), encoding="utf-8"))
        for e in m.get("elements", []):
            if any(c < -16 or c > 32 for c in e["from"] + e["to"]) or any(a >= b for a, b in zip(e["from"], e["to"])):
                print("ERRO", n, "elemento fora de -16..32 ou vazio", e["from"], e["to"])
                erros += 1
            if "rotation" in e and e["rotation"]["angle"] not in (-45, -22.5, 0, 22.5, 45):
                print("ERRO", n, "angulo", e["rotation"]["angle"])
                erros += 1
            for face in e["faces"].values():
                if face["texture"][1:] not in m.get("textures", {}) or any(c < 0 or c > 16 for c in face["uv"]):
                    print("ERRO", n, "face sem textura ou UV fora de 0..16", face)
                    erros += 1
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
    pallet()
    nomes_e_tag()
    # a F3 da rota nova (28/11/2026): a carga de papelão do pallet na mistura pelo cliente (os desgastes do mesmo volume; o lab/mistura_das_caixas.py); só a textura
    import mistura_das_caixas
    mistura_das_caixas.misturar("devilsden_ruinas", ASSETS, {"pallet": (("papelao",), "dentro")})
    raise SystemExit(1 if conferir() else 0)
