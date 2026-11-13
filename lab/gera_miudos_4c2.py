# -*- coding: utf-8 -*-
"""GERA O MIÚDO DA 2ª PARTE DA FRENTE 4C (a decoração parte 3, a onda 4, 12/11/2026; mod Carros): o CARRINHO DE BORDO MEIO ENTERRADO NA
AREIA (a lista §3.5, `carrinho_de_bordo`, AE 38: "meio enterrado na areia"), o BlocoMiudo `carrinho_de_bordo_enterrado` (a FORMA de 0 a 2, a
COR de 0 a 3, a FACING), os modelos, o blockstate e a conferência. O molde é o lab/gera_miudos_2c.py (o carrinho de bordo de hoje: as mesmas
peças e as mesmas texturas, `carrinho_de_bordo_<cor>`); nenhuma textura nova.

O carrinho fica na célula de cima da areia e AFUNDA no bloco de baixo: o modelo desce abaixo do y 0 da célula (o pedaço enterrado fica dentro
da areia, que o esconde: o bloco de areia é cheio e o miúdo não tapa a face de cima dele). A textura desce com o carrinho (a caixa de UV é a do
carrinho de pé, e só a geometria desce: o que se vê é o alto do carrinho, com a trava e o tampo). Em volta, o MONTINHO da areia empurrada (a
areia queimada do mod Terra, a mesma do chão do deserto queimado: devilsden_terra:block/areia_queimada), em dois degraus baixos (0,7 e 0,35
px), sem a face de baixo (nenhuma face no plano da areia de baixo). As formas:
- 0 `de_pe`: o carrinho fechado de pé, afundado 7,5 px (os 8,5 de cima à mostra, perto da metade dos 16);
- 1 `inclinado`: o mesmo, afundado 6,5 px e caído 22,5 graus para o lado (o eixo z: o comprido dele), como quem caiu do alto e cravou;
- 2 `tombado`: o carrinho deitado de lado, afundado 2,5 px (3 dos 5 à mostra), uma gavetinha e dois copinhos na areia em volta.
As cores: as 4 do carrinho de hoje (o alumínio, o amassado, o cinza e o sujo de areia).

    python lab/gera_miudos_4c2.py
"""
import json
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gera_miudos_2c as g2  # noqa: E402

ASSETS = g2.ASSETS
TEXTURAS = g2.TEXTURAS
NS = g2.NS
FACINGS = g2.FACINGS
BLOCO = "carrinho_de_bordo_enterrado"
FORMAS = ("de_pe", "inclinado", "tombado")
# as cores do carrinho de hoje (as texturas carrinho_de_bordo_<cor>, do lab/gera_miudos_2c.py), na mesma ordem (a COR do bloco)
CORES = tuple(c[0] for c in g2.BLOCOS["carrinho_de_bordo"][1])
AREIA = "devilsden_terra:block/areia_queimada"
ESCRITOS = []


def escrever(pasta, nome, obj):
    os.makedirs(pasta, exist_ok=True)
    with open(os.path.join(pasta, nome + ".json"), "w", encoding="utf-8", newline="\n") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")
    ESCRITOS.append(nome)


def afundado(de, ate, textura, desce, faces=("north", "south", "east", "west", "up", "down"), rot=None):
    """A peça do carrinho de hoje (a caixa de UV dela, do lugar de pé) descida 'desce' px: só a geometria desce, a textura vai junto."""
    e = g2.caixa(de, ate, textura, faces=faces, rot=rot)
    e["from"][1] = round(e["from"][1] - desce, 3)
    e["to"][1] = round(e["to"][1] - desce, 3)
    if rot:
        e["rotation"] = dict(rot, origin=[rot["origin"][0], round(rot["origin"][1] - desce, 3), rot["origin"][2]])
    return e


def montinho(x0, z0, x1, z1):
    """A areia empurrada em volta da boca: dois degraus (0,7 px na beira do carrinho, 0,35 px mais largo), sem a face de baixo."""
    sem_baixo = ("north", "south", "east", "west", "up")
    return [g2.caixa((x0, 0, z0), (x1, 0.7, z1), "#areia", faces=sem_baixo),
            g2.caixa((max(0.1, x0 - 1.1), 0, max(0.1, z0 - 0.4)), (min(15.9, x1 + 1.1), 0.35, min(15.9, z1 + 0.4)), "#areia", faces=sem_baixo)]


def forma(nome):
    if nome == "de_pe":
        # o corpo de pé (5 x 13 px, 16 de alto) afundado 7,5: as rodinhas e o pedal ficam na areia (fora do modelo)
        els = [afundado((5.5, 1, 1.5), (10.5, 16, 14.5), "#carrinho", 7.5)]
        return els + montinho(4.3, 0.6, 11.7, 15.4)
    if nome == "inclinado":
        # o mesmo corpo afundado 6,5 e girado 22,5 graus no eixo do comprido (o z), pelo meio da boca: na areia, o corpo vai de x 5,3 a 10,7
        rot = {"origin": [8, 6.5, 8], "axis": "z", "angle": 22.5}
        els = [afundado((5.5, 1, 1.5), (10.5, 16, 14.5), "#carrinho", 6.5, rot=rot)]
        return els + montinho(4.0, 0.6, 12.0, 15.4)
    # deitado de lado (o comprido em z, o alto em x), afundado 2,5; a gavetinha e os copinhos na areia (sem a face de baixo: no plano dela)
    sem_baixo = ("north", "south", "east", "west", "up")
    els = [afundado((1, 0.5, 1.5), (14, 5.5, 14.5), "#carrinho", 2.5)]
    els.append(g2.caixa((14.2, 0, 9), (15.8, 1.6, 12.5), "#carrinho", faces=sem_baixo))
    for (x, z) in ((3, 15.0), (11, 0.45)):
        els.append(g2.caixa((x, 0, z), (x + 1, 1.2, z + 0.6), "#copinhos", faces=sem_baixo))
    return els + montinho(0.4, 0.8, 14.6, 15.2)


def gerar():
    pasta_m = os.path.join(ASSETS, "models", "block")
    pasta_bs = os.path.join(ASSETS, "blockstates")
    variantes = {}
    for i, f in enumerate(FORMAS):
        escrever(pasta_m, f"{BLOCO}_{f}", {"parent": "minecraft:block/block", "textures": {"particle": "#carrinho"}, "elements": forma(f)})
        for j, cor in enumerate(CORES):
            t = {"carrinho": g2.tex(f"carrinho_de_bordo_{cor}"), "copinhos": g2.tex("m2c_copinhos"), "areia": AREIA}
            escrever(pasta_m, f"{BLOCO}_{f}_{cor}", {"parent": NS + f"block/{BLOCO}_{f}", "textures": t})
            for facing, y in FACINGS.items():
                v = {"model": NS + f"block/{BLOCO}_{f}_{cor}"}
                if y:
                    v["y"] = y
                variantes[f"cor={j},facing={facing},forma={i}"] = v
    escrever(pasta_bs, BLOCO, {"variants": variantes})


def conferir():
    """Os 48 estados, os modelos e as texturas existem; nenhuma peça passa da célula em x e z (o carrinho não atravessa o vizinho)."""
    erros = []
    bs = json.load(open(os.path.join(ASSETS, "blockstates", BLOCO + ".json"), encoding="utf-8"))["variants"]
    for i in range(3):
        for j in range(4):
            for facing in FACINGS:
                k = f"cor={j},facing={facing},forma={i}"
                if k not in bs:
                    erros.append(f"falta o estado {k}")
                    continue
                nome = bs[k]["model"].split("block/")[1]
                caminho = os.path.join(ASSETS, "models", "block", nome + ".json")
                if not os.path.exists(caminho):
                    erros.append(f"o modelo {nome} não existe")
                    continue
                for t in json.load(open(caminho, encoding="utf-8")).get("textures", {}).values():
                    if t.startswith(NS) and not os.path.exists(os.path.join(TEXTURAS, t.split("block/")[1] + ".png")):
                        erros.append(f"a textura {t} não existe")
    for f in FORMAS:
        for e in forma(f):
            if min(e["from"][0], e["from"][2]) < 0 or max(e["to"][0], e["to"][2]) > 16 or e["from"][1] < -8:
                erros.append(f"{f}: a peça {e['from']}..{e['to']} sai da célula")
    print("conferência:", "ok" if not erros else erros[:10])
    return not erros


if __name__ == "__main__":
    gerar()
    ok = conferir()
    print(f"{len(ESCRITOS)} JSON escritos")
    raise SystemExit(0 if ok else 1)
