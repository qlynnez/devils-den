# -*- coding: utf-8 -*-
"""GERA AS LUZES QUE APAGAM (a frente J4 dos ajustes da Alpha, 26/11/2026; mod Criaturas; o pedido do dono de 22/11/2026: "as tochas apagam
na chuva e apagam depois de algum tempo"): as texturas 16 x 16 (por codigo), os modelos, os blockstates, as tabelas de loot e os nomes dos
blocos novos ({@code BlocosDasLuzes.java}):
- a TOCHA BAIXA (a chama que baixa nos ultimos 20 a 40 s: a brasa pequena na ponta, a chama recuando para dentro do cabo) e a das almas;
- a TOCHA QUEIMADA (o toco: a ponta carbonizada, a cinza no alto, e a fuligem subindo pelo cabo em LINHA, mais longa num lado, nunca em
  mancha: a licao a-mancha-grande-vira-pele-de-onca); sem envelhecer (a tocha e' feita agora pelo jogador);
- a LANTERNA APAGADA (o ferro da armacao, o vidro escurecido pela fuligem e o toco dentro).
Nada copia a arte do jogo: o desenho segue so' a UV dos modelos do jogo que os blocos usam de pai (template_torch, template_torch_wall,
template_lantern, template_hanging_lantern): o cabo da tocha nas colunas 7 e 8, linhas 6 a 15; a lanterna nas regioes [0,2,6,9] (o lado),
[0,9,6,15] (o tampo), [1,0,5,2] (a tampa) e [11,1,14,12] (a alca e a corrente).
As tabelas de loot (a D3, a D4 e a D7 da J4): a queimada e a baixa soltam um graveto; a lanterna apagada, as 8 pepitas e um graveto; as do
jogo (a tocha, a das almas, a lanterna, a das almas, a abobora acesa) dao a luz inteira com a condicao devilsden_criaturas:luz_inteira (sem
relogio, ou nos 3 s de perdao) e o graveto (e o resto) sem ela. Os nomes entram no lang (pt_br e en_us) so' se faltarem, logo depois da 1a
linha (o lang e' de costura: so' acrescimo).

    python lab/gera_tochas.py              escreve tudo
    python lab/gera_tochas.py --previa     tambem salva a previa ampliada (2 x 2, 8x) no TEMP
"""
import json
import os
import sys
import tempfile

from PIL import Image

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RECURSOS = os.path.join(RAIZ, "mods", "criaturas", "src", "main", "resources")
ASSETS = os.path.join(RECURSOS, "assets", "devilsden_criaturas")
DADOS = os.path.join(RECURSOS, "data")
NS = "devilsden_criaturas"
N = 16

NOMES = {
    "tocha_baixa": ("Tocha Baixa", "Dying Torch"),
    "tocha_baixa_almas": ("Tocha das Almas Baixa", "Dying Soul Torch"),
    "tocha_queimada": ("Tocha Queimada", "Burnt Torch"),
    "lanterna_apagada": ("Lanterna Apagada", "Burnt-Out Lantern"),
}
ESCRITOS = []

# ================================================================================================= as cores (nossas)
MADEIRA = [(121, 88, 55), (104, 74, 45)]          # o cabo: a coluna 7 (a luz) e a 8 (a sombra)
VEIO = (86, 61, 37)                                # o veio da madeira, em ponto
CARVAO = [(26, 23, 21), (36, 32, 29)]             # a ponta carbonizada
CINZA = (96, 93, 90)                               # a cinza no alto da ponta
FULIGEM = [(48, 38, 31), (66, 50, 37), (82, 61, 42)]  # a fuligem que sobe pelo cabo, do escuro ao quase madeira


def tela():
    return Image.new("RGBA", (N, N), (0, 0, 0, 0))


def px(img, x, y, cor, a=255):
    img.putpixel((x, y), tuple(cor) + (a,))


def cabo(img, de=6):
    """O cabo de madeira, colunas 7 e 8, da linha {de} ate' a 15, com 2 pontos de veio (nao no mesmo lugar nas duas colunas)."""
    for y in range(de, 16):
        px(img, 7, y, MADEIRA[0])
        px(img, 8, y, MADEIRA[1])
    px(img, 7, 12, VEIO)
    px(img, 8, 14, VEIO)


def tocha_queimada():
    img = tela()
    cabo(img)
    # a ponta carbonizada (as linhas 6 e 7), com a cinza no canto de cima
    px(img, 7, 6, CINZA)
    px(img, 8, 6, CARVAO[0])
    px(img, 7, 7, CARVAO[1])
    px(img, 8, 7, CARVAO[0])
    # a linha 8: o carvao de um lado, a fuligem do outro (a borda do queimado nao e' reta)
    px(img, 7, 8, CARVAO[1])
    px(img, 8, 8, FULIGEM[0])
    # a fuligem subindo pelo cabo: uma linha mais longa na coluna 7 (3 pixels, clareando) e curta na 8
    px(img, 7, 9, FULIGEM[0])
    px(img, 7, 10, FULIGEM[1])
    px(img, 7, 11, FULIGEM[2])
    px(img, 8, 9, FULIGEM[1])
    return img


def tocha_baixa(brasa):
    """A chama baixa: o alto do cabo ja' carbonizando (o fogo recuou para dentro), a brasa logo abaixo e 1 pixel de chama acima da ponta."""
    quente, morna, funda = brasa
    img = tela()
    cabo(img)
    px(img, 7, 5, quente, 200)          # a ponta da chama pequena, acima do cabo (o alfa 200 sai opaco no recorte do jogo)
    px(img, 7, 6, CARVAO[1])
    px(img, 8, 6, quente)
    px(img, 7, 7, morna)
    px(img, 8, 7, funda)
    px(img, 7, 8, FULIGEM[1])
    px(img, 8, 8, FULIGEM[0])
    px(img, 8, 9, FULIGEM[2])
    return img


BRASA = [(255, 176, 74), (236, 118, 44), (170, 66, 30)]
BRASA_DAS_ALMAS = [(120, 236, 240), (54, 176, 200), (32, 112, 140)]

FERRO = [(62, 65, 72), (48, 50, 56), (88, 92, 100)]   # o ferro: o meio, a sombra, o brilho
VIDRO_SUJO = [(40, 36, 33), (52, 46, 41), (30, 27, 25)]


def lanterna_apagada():
    img = tela()
    # o lado [0,2,6,9]: a armacao (a 1a e a ultima linha, a 1a e a ultima coluna) e o vidro escurecido dentro
    for y in range(2, 9):
        for x in range(0, 6):
            borda = y in (2, 8) or x in (0, 5)
            if borda:
                px(img, x, y, FERRO[1] if (x == 5 or y == 8) else FERRO[0])
            else:
                px(img, x, y, VIDRO_SUJO[0])
    px(img, 0, 2, FERRO[2])                 # o brilho no canto de cima da armacao
    # a fuligem no vidro: mais escura em cima (a fumaca subiu), em linha; o toco no fundo, no meio
    for x in range(1, 5):
        px(img, x, 3, VIDRO_SUJO[2])
    px(img, 2, 4, VIDRO_SUJO[2])
    px(img, 3, 5, VIDRO_SUJO[1])
    px(img, 1, 6, VIDRO_SUJO[1])
    px(img, 2, 7, CARVAO[0])
    px(img, 3, 7, CARVAO[1])
    px(img, 3, 6, CARVAO[0])
    # o tampo e o fundo [0,9,6,15] (a tampa de cima usa o miolo [1,10,5,14]): a chapa com a borda
    for y in range(9, 15):
        for x in range(0, 6):
            borda = y in (9, 14) or x in (0, 5)
            px(img, x, y, FERRO[1] if borda else FERRO[0])
    px(img, 2, 11, FERRO[2])
    px(img, 3, 12, CARVAO[1])               # o furo da chamine, sujo
    # a tampa [1,0,5,2]
    for x in range(1, 5):
        px(img, x, 0, FERRO[0])
        px(img, x, 1, FERRO[1])
    px(img, 1, 0, FERRO[2])
    # a alca e a corrente [11,1,14,12]: o elo do meio em toda a altura, os de lado alternados
    for y in range(1, 12):
        px(img, 12, y, FERRO[0] if y % 2 else FERRO[1])
        if y % 3 == 0:
            px(img, 11, y, FERRO[1])
            px(img, 13, y, FERRO[1])
    return img


# ================================================================================================= os arquivos
def escrever_json(caminho, dados):
    os.makedirs(os.path.dirname(caminho), exist_ok=True)
    texto = json.dumps(dados, ensure_ascii=False, indent=2) + "\n"
    with open(caminho, "w", encoding="utf-8", newline="\n") as f:
        f.write(texto)
    ESCRITOS.append(os.path.relpath(caminho, RAIZ))


def salvar_png(img, nome):
    caminho = os.path.join(ASSETS, "textures", "block", nome + ".png")
    os.makedirs(os.path.dirname(caminho), exist_ok=True)
    img.save(caminho)
    ESCRITOS.append(os.path.relpath(caminho, RAIZ))


def modelos_e_estados():
    for nome, textura in (("tocha_baixa", "tocha_baixa"), ("tocha_baixa_almas", "tocha_baixa_almas"), ("tocha_queimada", "tocha_queimada")):
        escrever_json(os.path.join(ASSETS, "models", "block", nome + ".json"),
                      {"parent": "minecraft:block/template_torch", "textures": {"torch": f"{NS}:block/{textura}"}})
        escrever_json(os.path.join(ASSETS, "models", "block", nome + "_parede.json"),
                      {"parent": "minecraft:block/template_torch_wall", "textures": {"torch": f"{NS}:block/{textura}"}})
        escrever_json(os.path.join(ASSETS, "blockstates", nome + ".json"), {"variants": {"": {"model": f"{NS}:block/{nome}"}}})
        parede = f"{NS}:block/{nome}_parede"
        escrever_json(os.path.join(ASSETS, "blockstates", nome + "_parede.json"), {"variants": {
            "facing=east": {"model": parede},
            "facing=north": {"model": parede, "y": 270},
            "facing=south": {"model": parede, "y": 90},
            "facing=west": {"model": parede, "y": 180},
        }})
    escrever_json(os.path.join(ASSETS, "models", "block", "lanterna_apagada.json"),
                  {"parent": "minecraft:block/template_lantern", "textures": {"lantern": f"{NS}:block/lanterna_apagada"}})
    escrever_json(os.path.join(ASSETS, "models", "block", "lanterna_apagada_pendurada.json"),
                  {"parent": "minecraft:block/template_hanging_lantern", "textures": {"lantern": f"{NS}:block/lanterna_apagada"}})
    escrever_json(os.path.join(ASSETS, "blockstates", "lanterna_apagada.json"), {"variants": {
        "hanging=false": {"model": f"{NS}:block/lanterna_apagada"},
        "hanging=true": {"model": f"{NS}:block/lanterna_apagada_pendurada"},
    }})


SOBREVIVE = [{"condition": "minecraft:survives_explosion"}]
INTEIRA = {"condition": f"{NS}:luz_inteira"}
SEM_INTEIRA = {"condition": "minecraft:inverted", "term": INTEIRA}


def item(nome, quantos=1, condicoes=None):
    e = {"type": "minecraft:item", "name": nome}
    if quantos != 1:
        e["functions"] = [{"function": "minecraft:set_count", "count": float(quantos), "add": False}]
    if condicoes:
        e["conditions"] = condicoes
    return e


def piscina(entradas, condicoes=None):
    p = {"bonus_rolls": 0.0, "conditions": SOBREVIVE + (condicoes or []), "entries": entradas, "rolls": 1.0}
    return p


def tabela(caminho, piscinas, sequencia):
    escrever_json(caminho, {"type": "minecraft:block", "pools": piscinas, "random_sequence": sequencia})


def loot():
    nossos = os.path.join(DADOS, NS, "loot_tables", "blocks")
    for nome in ("tocha_baixa", "tocha_baixa_almas", "tocha_queimada"):
        tabela(os.path.join(nossos, nome + ".json"), [piscina([item("minecraft:stick")])], f"{NS}:blocks/{nome}")
    tabela(os.path.join(nossos, "lanterna_apagada.json"), [piscina([item("minecraft:iron_nugget", 8)]), piscina([item("minecraft:stick")])],
           f"{NS}:blocks/lanterna_apagada")
    jogo = os.path.join(DADOS, "minecraft", "loot_tables", "blocks")
    for nome in ("torch", "soul_torch"):
        tabela(os.path.join(jogo, nome + ".json"), [piscina([{"type": "minecraft:alternatives", "children": [
            item("minecraft:" + nome, condicoes=[INTEIRA]), item("minecraft:stick")]}])], "minecraft:blocks/" + nome)
    for nome, resto, quantos in (("lantern", "minecraft:iron_nugget", 8), ("soul_lantern", "minecraft:iron_nugget", 8),
                                 ("jack_o_lantern", "minecraft:carved_pumpkin", 1)):
        tabela(os.path.join(jogo, nome + ".json"), [
            piscina([{"type": "minecraft:alternatives", "children": [item("minecraft:" + nome, condicoes=[INTEIRA]), item(resto, quantos)]}]),
            piscina([item("minecraft:stick")], [SEM_INTEIRA])], "minecraft:blocks/" + nome)
    escrever_json(os.path.join(DADOS, "minecraft", "tags", "blocks", "mineable", "pickaxe.json"),
                  {"replace": False, "values": [f"{NS}:lanterna_apagada"]})


def linguas():
    for i, arq in ((0, "pt_br.json"), (1, "en_us.json")):
        caminho = os.path.join(ASSETS, "lang", arq)
        with open(caminho, encoding="utf-8") as f:
            linhas = f.read().split("\n")
        atuais = json.loads("\n".join(linhas))
        novas = [f'\t"block.{NS}.{nome}": {json.dumps(par[i], ensure_ascii=False)},' for nome, par in NOMES.items()
                 if f"block.{NS}.{nome}" not in atuais]
        if not novas:
            continue
        assert linhas[0].strip() == "{"
        linhas = linhas[:1] + novas + linhas[1:]
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            f.write("\n".join(linhas))
        json.loads("\n".join(linhas))  # ainda e' JSON
        ESCRITOS.append(os.path.relpath(caminho, RAIZ))


def previa(texturas):
    """As texturas lado a lado, cada uma repetida 2 x 2 e ampliada 8x, sobre o cinza da pedra (a licao do icone pequeno)."""
    lado = N * 2 * 8
    folha = Image.new("RGBA", (lado * len(texturas) + 8 * (len(texturas) + 1), lado + 16), (110, 110, 110, 255))
    for i, (nome, img) in enumerate(texturas):
        quad = Image.new("RGBA", (N * 2, N * 2), (0, 0, 0, 0))
        for dx in (0, N):
            for dy in (0, N):
                quad.paste(img, (dx, dy))
        quad = quad.resize((lado, lado), Image.NEAREST)
        folha.alpha_composite(quad, (8 + i * (lado + 8), 8))
    destino = os.path.join(tempfile.gettempdir(), "previa_gera_tochas.png")
    folha.save(destino)
    print("a previa:", destino)


def main():
    texturas = [("tocha_queimada", tocha_queimada()), ("tocha_baixa", tocha_baixa(BRASA)),
                ("tocha_baixa_almas", tocha_baixa(BRASA_DAS_ALMAS)), ("lanterna_apagada", lanterna_apagada())]
    for nome, img in texturas:
        salvar_png(img, nome)
    modelos_e_estados()
    loot()
    linguas()
    if "--previa" in sys.argv:
        previa(texturas)
    print(len(ESCRITOS), "arquivos:")
    for e in ESCRITOS:
        print("  " + e)


if __name__ == "__main__":
    main()
