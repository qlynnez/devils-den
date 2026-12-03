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

O LAMPIAO (o Topo do Nether, etapa 3, 02/12/2026; mod Criaturas, lampiao/Lampiao.java; o pedido do dono: "dura pelo menos 5 vezes a
tocha comum", "apagado, reacende [...] com uma tocha acesa na mao", "quebrado, pode ser usado na mao"): as 3 texturas de bloco (o aceso, a
chama baixa e o apagado: o mesmo desenho e a mesma UV, so' a regiao da chama muda), os 2 icones chapados dos itens, os 6 modelos de bloco
com elementos NOSSOS (o pai e' so' o block/block: nenhum template_lantern; a silhueta e' um lampiao de vidro estreito com a vela dentro, o
pe' largo, a tampa, a chamine e a alca de arame), os 2 modelos de item, os 2 blockstates (o baixa x o hanging), as 2 tabelas de loot (o
aceso com a funcao devilsden_criaturas:tempo_do_lampiao: o tempo volta ao item), a tag da picareta e os nomes (e as dicas do item). As
cores conferem-se por NUMERO (o dono e' daltonico): o lab/test_gera_tochas.py. NAO toca no entities/piglin.json (escrito a mao).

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
    "lampiao": ("Lampião", "Hurricane Lamp"),
    "lampiao_apagado": ("Lampião Apagado", "Burnt-Out Hurricane Lamp"),
}
# as chaves inteiras (as dicas do item do lampiao)
CHAVES = {
    f"item.{NS}.lampiao.resta": ("Resta %s min de chama", "%s min of flame left"),
    f"item.{NS}.lampiao.parada": ("A chama só corre com o lampião posto", "The flame only burns while the lamp is placed"),
    f"item.{NS}.lampiao_apagado.dica": ("Ponha no chão e reacenda com uma tocha", "Place it and relight it with a torch"),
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
                  {"replace": False, "values": [f"{NS}:lanterna_apagada", f"{NS}:lampiao", f"{NS}:lampiao_apagado"]})


def linguas():
    for i, arq in ((0, "pt_br.json"), (1, "en_us.json")):
        caminho = os.path.join(ASSETS, "lang", arq)
        with open(caminho, encoding="utf-8") as f:
            linhas = f.read().split("\n")
        atuais = json.loads("\n".join(linhas))
        todas = [(f"block.{NS}.{nome}", par) for nome, par in NOMES.items()] + list(CHAVES.items())
        novas = [f'\t"{chave}": {json.dumps(par[i], ensure_ascii=False)},' for chave, par in todas if chave not in atuais]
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


# ================================================================================================= o lampiao (o Topo do Nether, etapa 3)
# A paleta (PROPOSTA; a luma Rec. 709 ao lado; os numeros valem, nao o olho: o lab/test_gera_tochas.py confere)
L_FERRO = (58, 53, 49)           # ~54
L_FERRO_LUZ = (79, 72, 66)       # ~72
L_FERRUGEM = (109, 63, 44)       # ~71, sempre em linha (a licao a-mancha-grande-vira-pele-de-onca)
L_FULIGEM = (34, 30, 28)         # ~30, os riscos do vidro (o resto do vidro e' transparente: a camada recortada)
L_CERA = (204, 194, 168)         # ~194
L_CERA_SOMBRA = (166, 156, 134)  # ~157
L_CERA_QUEIMADA = (96, 88, 78)   # ~88, a ponta da vela
L_PAVIO = (28, 25, 23)           # ~25
L_CHAMA = (255, 246, 206)        # ~245, o nucleo
L_CHAMA_BORDA = (246, 176, 74)   # ~186
L_BRASA = (214, 120, 52)         # ~134, a chama baixa

# As regioes da textura de bloco (x0, y0, x1, y1, exclusivo): a mesma nos 3 estados; so' a CHAMA muda.
R_FERRO = (0, 0, 8, 8)
R_VIDRO = (8, 0, 13, 7)
R_CERA = (0, 8, 4, 12)
R_CHAMA = (4, 8, 8, 13)
R_PAVIO = (8, 8, 10, 10)
# A regiao da chama no icone do item (as linhas 7 a 9, as colunas 6 a 9)
I_CHAMA = (6, 7, 10, 10)
ESTADOS_DO_LAMPIAO = {"aceso": "lampiao", "baixa": "lampiao_baixa", "apagado": "lampiao_apagado"}


def luma(c):
    return 0.2126 * c[0] + 0.7152 * c[1] + 0.0722 * c[2]


def ferro(img, x0, y0, x1, y1):
    """A chapa de ferro: o meio, a 1a linha clara, e um fio de ferrugem em linha (nunca mancha)."""
    for y in range(y0, y1):
        for x in range(x0, x1):
            px(img, x, y, L_FERRO_LUZ if y == y0 else L_FERRO)
    for x in range(x0 + 1, min(x1, x0 + 5)):
        px(img, x, y0 + 3, L_FERRUGEM)
    px(img, x1 - 2, y0 + 5, L_FERRUGEM)
    px(img, x1 - 2, y0 + 6, L_FERRUGEM)


def chama(img, regiao, estado):
    """A chama na regiao: o aceso, o nucleo (>= 4 px de luma >= 230) com a borda; a baixa, so' a brasa (2 px); o apagado, nada."""
    x0, y0, x1, y1 = regiao
    meio = x0 + (x1 - x0) // 2
    if estado == "aceso":
        for y in range(y0 + 1, y1):
            px(img, meio - 1, y, L_CHAMA)
            px(img, meio, y, L_CHAMA if y > y0 + 1 else L_CHAMA_BORDA)
        px(img, meio - 1, y0, L_CHAMA_BORDA)
        px(img, meio - 2, y1 - 1, L_CHAMA_BORDA)
        if meio + 1 < x1:
            px(img, meio + 1, y1 - 1, L_CHAMA_BORDA)
    elif estado == "baixa":
        px(img, meio - 1, y1 - 1, L_BRASA)
        px(img, meio, y1 - 1, L_BRASA)


def lampiao_bloco(estado):
    img = tela()
    ferro(img, *R_FERRO)
    # o vidro: os montantes de ferro nas 2 bordas, a fuligem em riscos de 2 a 3 px no alto (a fumaca subiu); o resto transparente
    x0, y0, x1, y1 = R_VIDRO
    for y in range(y0, y1):
        px(img, x0, y, L_FERRO)
        px(img, x1 - 1, y, L_FERRO_LUZ if y % 3 else L_FERRUGEM)
    for x in range(x0 + 1, x0 + 4):
        px(img, x, y0, L_FULIGEM)
    px(img, x0 + 2, y0 + 1, L_FULIGEM)
    px(img, x0 + 3, y0 + 1, L_FULIGEM)
    px(img, x1 - 2, y0 + 2, L_FULIGEM)
    # a vela: a cera com a sombra num lado, a ponta queimada em cima
    x0, y0, x1, y1 = R_CERA
    for y in range(y0, y1):
        for x in range(x0, x1):
            px(img, x, y, L_CERA_SOMBRA if x == x1 - 1 else L_CERA)
    for x in range(x0, x1):
        px(img, x, y0, L_CERA_QUEIMADA)
    # o pavio
    x0, y0, x1, y1 = R_PAVIO
    for y in range(y0, y1):
        for x in range(x0, x1):
            px(img, x, y, L_PAVIO)
    chama(img, R_CHAMA, estado)
    return img


def lampiao_icone(estado):
    """O icone chapado, de frente: a alca (0-1), a tampa (2-3), o vidro (4-13) com a vela e a chama, o pe' (14-15)."""
    img = tela()
    # a alca de arame: o arco
    for x in range(6, 10):
        px(img, x, 0, L_FERRO_LUZ)
    px(img, 5, 1, L_FERRO)
    px(img, 10, 1, L_FERRO)
    # a tampa
    for x in range(5, 11):
        px(img, x, 2, L_FERRO_LUZ if x in (7, 8) else L_FERRO)
    for x in range(4, 12):
        px(img, x, 3, L_FERRO)
    px(img, 10, 3, L_FERRUGEM)
    # o vidro: os montantes (as colunas 4 e 11), a fuligem no alto
    for y in range(4, 14):
        px(img, 4, y, L_FERRO)
        px(img, 11, y, L_FERRO_LUZ if y % 3 else L_FERRUGEM)
    for x in range(5, 8):
        px(img, x, 4, L_FULIGEM)
    px(img, 9, 5, L_FULIGEM)
    px(img, 10, 5, L_FULIGEM)
    # a vela (as linhas 10 a 13, abaixo da regiao da chama), a ponta queimada na linha 10
    for y in range(10, 14):
        px(img, 7, y, L_CERA_QUEIMADA if y == 10 else L_CERA)
        px(img, 8, y, L_CERA_QUEIMADA if y == 10 else L_CERA_SOMBRA)
    # o pavio (a linha 9) e a chama (as linhas 7 a 9)
    if estado == "apagado":
        px(img, 7, 9, L_PAVIO)
    elif estado == "baixa":
        px(img, 7, 9, L_BRASA)
        px(img, 8, 9, L_BRASA)
    else:
        for y in (7, 8, 9):
            px(img, 7, y, L_CHAMA)
            px(img, 8, y, L_CHAMA if y > 7 else L_CHAMA_BORDA)
        px(img, 6, 9, L_CHAMA_BORDA)
        px(img, 9, 9, L_CHAMA_BORDA)
    # o pe' largo
    for x in range(3, 13):
        px(img, x, 14, L_FERRO_LUZ)
        px(img, x, 15, L_FERRO)
    px(img, 5, 15, L_FERRUGEM)
    px(img, 6, 15, L_FERRUGEM)
    return img


def salvar_icone(img, nome):
    caminho = os.path.join(ASSETS, "textures", "item", nome + ".png")
    os.makedirs(os.path.dirname(caminho), exist_ok=True)
    img.save(caminho)
    ESCRITOS.append(os.path.relpath(caminho, RAIZ))


def uv(regiao, larg=None, alt=None):
    x0, y0, x1, y1 = regiao
    return [x0, y0, x0 + (larg if larg is not None else x1 - x0), y0 + (alt if alt is not None else y1 - y0)]


def caixa(de, ate, faces):
    """Um elemento: {faces} e' {lado: uv} (so' as faces que se veem)."""
    return {"from": de, "to": ate, "faces": {lado: {"uv": u, "texture": "#lampiao"} for lado, u in faces.items()}}


LADOS = ("north", "south", "east", "west")


def corpo(dy, estado, pendurado):
    """Os elementos, subidos {dy} (4 pendurado): o pe', o vidro, a vela, a tampa, a chamine, a alca (ou o gancho) e a chama, a brasa ou o pavio."""
    def y(v):
        return v + dy
    el = [
        # o pe': a chapa larga
        caixa([4, y(0), 4], [12, y(1), 12], {"up": uv(R_FERRO), "down": uv(R_FERRO), **{l: uv(R_FERRO, 8, 1) for l in LADOS}}),
        # o vidro com a armacao
        caixa([5.5, y(1), 5.5], [10.5, y(8), 10.5], {l: uv(R_VIDRO) for l in LADOS}),
        # a vela
        caixa([7, y(1), 7], [9, y(4), 9], {"up": uv(R_CERA, 2, 2), **{l: uv(R_CERA, 2, 3) for l in LADOS}}),
        # a tampa
        caixa([5, y(8), 5], [11, y(9), 11], {"up": uv(R_FERRO, 6, 6), "down": uv(R_FERRO, 6, 6), **{l: uv(R_FERRO, 6, 1) for l in LADOS}}),
        # a chamine
        caixa([6.5, y(9), 6.5], [9.5, y(10.5), 9.5], {"up": uv(R_FERRO, 3, 3), **{l: [0, 1, 3, 2.5] for l in LADOS}}),
    ]
    if pendurado:
        # o gancho em pe' ate' encostar no bloco de cima (nada flutuando)
        el.append(caixa([7.75, y(10.5), 7.75], [8.25, 16, 8.25], {l: [1, 1, 1.5, 2.5] for l in LADOS}))
    else:
        # a alca de arame, em cima, de lado a lado
        el.append(caixa([7.75, y(10.5), 5], [8.25, y(11.5), 11], {"up": [0, 2, 1, 8], "east": [0, 2, 6, 3], "west": [0, 2, 6, 3],
                                                                  "north": [0, 2, 1, 3], "south": [0, 2, 1, 3]}))
    if estado in ("aceso", "baixa"):
        # 2 planos cruzados a 45 graus: a chama inteira, ou a brasa pequena
        de, ate = ([7.5, y(4), 8], [8.5, y(6.5), 8]) if estado == "aceso" else ([7.75, y(4), 8], [8.25, y(5), 8])
        for ang in (45, -45):
            e = caixa(de, ate, {"north": uv(R_CHAMA), "south": uv(R_CHAMA)})
            e["rotation"] = {"angle": ang, "axis": "y", "origin": [8, y(4), 8]}
            e["shade"] = False
            el.append(e)
    else:
        # so' o pavio
        el.append(caixa([7.75, y(4), 7.75], [8.25, y(4.75), 8.25], {"up": uv(R_PAVIO, 1, 1), **{l: uv(R_PAVIO, 1, 1) for l in LADOS}}))
    return el


MODELOS_DO_LAMPIAO = {
    "lampiao": ("aceso", False), "lampiao_baixa": ("baixa", False), "lampiao_pendurado": ("aceso", True),
    "lampiao_baixa_pendurado": ("baixa", True), "lampiao_apagado": ("apagado", False), "lampiao_apagado_pendurado": ("apagado", True),
}


def lampiao():
    for estado, nome in ESTADOS_DO_LAMPIAO.items():
        salvar_png(lampiao_bloco(estado), nome)
    salvar_icone(lampiao_icone("aceso"), "lampiao")
    salvar_icone(lampiao_icone("apagado"), "lampiao_apagado")
    for nome, (estado, pendurado) in MODELOS_DO_LAMPIAO.items():
        tex = f"{NS}:block/" + ESTADOS_DO_LAMPIAO[estado]
        escrever_json(os.path.join(ASSETS, "models", "block", nome + ".json"), {
            "parent": "minecraft:block/block", "ambientocclusion": False,
            "textures": {"particle": tex, "lampiao": tex}, "elements": corpo(4 if pendurado else 0, estado, pendurado)})
    for nome in ("lampiao", "lampiao_apagado"):
        escrever_json(os.path.join(ASSETS, "models", "item", nome + ".json"),
                      {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/{nome}"}})
    m = f"{NS}:block/"
    escrever_json(os.path.join(ASSETS, "blockstates", "lampiao.json"), {"variants": {
        "baixa=false,hanging=false": {"model": m + "lampiao"},
        "baixa=true,hanging=false": {"model": m + "lampiao_baixa"},
        "baixa=false,hanging=true": {"model": m + "lampiao_pendurado"},
        "baixa=true,hanging=true": {"model": m + "lampiao_baixa_pendurado"},
    }})
    escrever_json(os.path.join(ASSETS, "blockstates", "lampiao_apagado.json"), {"variants": {
        "hanging=false": {"model": m + "lampiao_apagado"},
        "hanging=true": {"model": m + "lampiao_apagado_pendurado"},
    }})
    nossos = os.path.join(DADOS, NS, "loot_tables", "blocks")
    aceso = item(f"{NS}:lampiao")
    aceso["functions"] = [{"function": f"{NS}:tempo_do_lampiao"}]
    tabela(os.path.join(nossos, "lampiao.json"), [piscina([aceso])], f"{NS}:blocks/lampiao")
    tabela(os.path.join(nossos, "lampiao_apagado.json"), [piscina([item(f"{NS}:lampiao_apagado")])], f"{NS}:blocks/lampiao_apagado")


def main():
    texturas = [("tocha_queimada", tocha_queimada()), ("tocha_baixa", tocha_baixa(BRASA)),
                ("tocha_baixa_almas", tocha_baixa(BRASA_DAS_ALMAS)), ("lanterna_apagada", lanterna_apagada())]
    for nome, img in texturas:
        salvar_png(img, nome)
    modelos_e_estados()
    loot()
    lampiao()
    linguas()
    if "--previa" in sys.argv:
        previa(texturas)
    print(len(ESCRITOS), "arquivos:")
    for e in ESCRITOS:
        print("  " + e)


if __name__ == "__main__":
    main()
