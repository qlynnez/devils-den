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

A SEÇÃO F (13/11/2026; o corte da 2C: a lista §3.5, `mala_rigida`, AE 22, "RACHADA", e `bolsa_de_viagem`, AE 23, "o ESTOJO DE VIOLÃO
como forma"; MalasDa4C2): três BlocoMiudo novos, de pano e de plástico (saem com a mão, sem a tag da picareta), os nomes nos lang à mão:
- `mala_de_bordo_rachada` e `mala_grande_rachada`: a mala rígida de hoje (as medidas, as quinas, as rodinhas, as alças e o puxador do
  lab/gera_miudos_2c.py, sem as faces no mesmo plano) com a CASCA RACHADA: a racha em zigue-zague na face grande (a textura do casco de
  hoje, o mesmo sorteio, com a fenda escura e a beira esbranquiçada do plástico que trinca) e a ROUPA saindo pela fenda (os fiapos a 0,35
  px da face, na parte larga da racha). As formas: 0 `de_pe` (a racha na frente), 1 `deitada` (a racha na tampa de cima), 2 `estourada`
  (deitada, a casca partida na beira, a roupa estufando pelo buraco e escorrendo até o chão, a lasca da casca jogada do lado). As cores:
  as 4 da mala de hoje de cada tamanho (a troca guarda a cor);
- `estojo_de_violao`: o estojo mole de lona acolchoada, o corpo em OITO (o bojo de baixo largo, a cintura, o bojo de cima) com o BRAÇO
  comprido e a cabeça, o ZÍPER em volta (a borda entre o acolchoado de cima e a parede), o bolso da frente e a ALÇA de lado no chão. As
  formas: 0 `fechado`, 1 `aberto` (aberto como livro: a metade de baixo com o forro e as paredes, a tampa virada do lado com o forro
  para cima; vazio, levaram o violão) e 2 `com_violao` (o mesmo, com o violão dentro: o tampo, a boca com a roseta, o cavalete, o braço
  com os trastes e a cabeça). As cores: o preto, o marinho, o vinho e o cáqui.
A conferência: os estados, os modelos e as texturas; nada passa da célula; nenhuma face pintada no mesmo plano de outra (a mesma
direção, com área em comum: o z-fighting, [[../docs/aprendizados/duas-faces-no-mesmo-plano-piscam]]); nada solto no ar (as peças em
voxels de 1/4 de px, ligadas ao chão).

    python lab/gera_miudos_4c2.py
"""
import json
import math
import os
import sys

import numpy as np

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


# ===================================================================================== a seção F: a mala rachada e o estojo de violão
TODAS = ("north", "south", "east", "west", "up", "down")
SEM_BAIXO = ("north", "south", "east", "west", "up")


def peca(de, ate, textura, por_face=None, rot=None, faces=TODAS):
    """O elemento do g2.caixa (a UV do tamanho de cada face), com a textura trocada nas faces de 'por_face' ({face: '#x'}); a face de baixo de
    quem pousa no chão (o y 0) fica de fora: é o pé, escondido, e nenhuma face fica no plano do chão."""
    if de[1] <= 0:
        faces = tuple(f for f in faces if f != "down")
    e = g2.caixa(de, ate, textura, faces=faces, rot=rot)
    for f, t in (por_face or {}).items():
        if f in e["faces"]:
            e["faces"][f]["texture"] = t
    return e


# --------------------------------------------------------------------------------------------- a mala rachada
# o bloco novo: (a mala de hoje de que ele é a troca; as medidas de pé (largura, altura, grossura) e deitada (largura, comprimento,
# grossura), as do lab/gera_miudos_2c.py)
RACHADAS = {"mala_de_bordo_rachada": ("mala_de_bordo", (7, 10.5, 4.5), (7, 10.5, 4.5)),
            "mala_grande_rachada": ("mala_grande", (9, 13.5, 5.5), (9, 13, 5.5))}
FORMAS_DA_RACHADA = ("de_pe", "deitada", "estourada")
# a racha na textura (u, v: a coluna e a linha do quadro de 16), que cabe nas quatro faces grandes (a frente da de pé e a tampa da
# deitada, a de bordo e a grande): a linha em zigue-zague, de cima à direita para baixo à esquerda; a FENDA (a parte larga, aberta, onde a
# roupa aparece: os fiapos a cobrem) e os GALHOS (as rachas finas que saem dela)
RACHA = ((10, 3), (10, 4), (11, 5), (10, 6), (10, 7), (9, 7), (9, 8), (9, 9), (8, 9), (8, 10), (7, 11), (8, 11), (7, 12), (6, 13),
         (6, 14), (5, 14), (5, 15))
FENDA = ((8, 10), (7, 11), (8, 11), (7, 12))
GALHOS = ((12, 4), (13, 4), (11, 8), (12, 9), (7, 10), (6, 10), (5, 9))
# o buraco da estourada, na tampa, na beira do lado +x: de x 7,5 à beira, de z 9,5 a 12,5 (pega a fenda: a racha corre para dentro dele)
BURACO = (7.5, 9.5, 12.5)


def textura_rachada(de_hoje, nome_cor, estilo, cor):
    """O casco da mala de hoje (o mesmo sorteio do lab/gera_miudos_2c.py: a mesma cara) com a racha: a fenda escura (a roupa na parte larga),
    os galhos finos e, do lado de cada texel da racha, a beira esbranquiçada do plástico que trinca (no casco claro, a beira de sombra)."""
    t = g2.textura(f"{de_hoje}_{nome_cor}", estilo, cor)
    claro = float(np.mean(t[..., :3])) > 110
    racha = set(RACHA)
    for (u, v) in GALHOS:
        t[v, u, :3] = t[v, u, :3] * 0.6 if claro else t[v, u, :3] * 0.5 + np.array((176, 174, 166)) * 0.5
    for (u, v) in RACHA:
        w = u + 1
        if w < 16 and (w, v) not in racha:
            t[v, w, :3] = t[v, w, :3] * 0.72 if claro else t[v, w, :3] * 0.4 + np.array((214, 212, 204)) * 0.6
    for (u, v) in RACHA:
        t[v, u, :3] = (24, 22, 20)
    roupa = ((84, 100, 150), (150, 70, 56), (190, 180, 150), (90, 120, 80))
    for k, (u, v) in enumerate(FENDA):
        t[v, u, :3] = roupa[k % 4]
    return t


def _fiapos(onde, x0, x1, z0, d):
    """A roupa saindo pela fenda (os texels da FENDA, em corridas na mesma linha), 0,35 px para fora da face: na frente da de pé (a face
    norte em z0; a textura dela corre ao contrário em x, u = x0 + x1 - x, e v = 16 - y) ou na tampa da deitada (a face de cima em d: u = x,
    v = z)."""
    linhas = {}
    for (u, v) in FENDA:
        linhas.setdefault(v, []).append(u)
    els = []
    for v, us in sorted(linhas.items()):
        u0, u1 = min(us), max(us) + 1
        if onde == "norte":
            els.append(peca((x0 + x1 - u1 + 0.15, 15 - v, z0 - 0.35), (x0 + x1 - u0 - 0.15, 16 - v, z0 + 0.6), "#roupa"))
        else:
            els.append(peca((u0 + 0.15, d - 0.6, v), (u1 - 0.15, d + 0.35, v + 1), "#roupa"))
    return els


def rachada_de_pe(w, h, d):
    """A rígida de pé (o casco, as quinas de borracha um pouco para fora dele, as 4 rodinhas, a alça de cima e a do lado, a pega do puxador
    recolhido atrás) com a racha na frente (a face norte) e a roupa na fenda."""
    x0, z0 = 8 - w / 2, 8 - d / 2
    x1, z1 = x0 + w, z0 + d
    els = [peca((x0, 1, z0), (x1, 1 + h, z1), "#casco", por_face={"north": "#racha"})]
    for x in (x0 - 0.25, x1 - 1.25):
        for z in (z0 - 0.25, z1 - 1.25):
            els.append(peca((x, 0.75, z), (x + 1.5, 2.2, z + 1.5), "#preto"))
            els.append(peca((x, h - 0.2, z), (x + 1.5, h + 1.25, z + 1.5), "#preto"))
    for x in (x0 + 0.2, x1 - 1.2):
        for z in (z0 + 0.2, z1 - 1.2):
            els.append(peca((x, 0, z), (x + 1, 1, z + 1), "#preto"))
    els.append(peca((6.5, 1 + h, 7.5), (9.5, 1.8 + h, 8.5), "#preto"))
    els.append(peca((x1, 1 + h * 0.45, 6.8), (x1 + 0.6, 2 + h * 0.45, 9.2), "#preto"))
    zp = z1 - 1.1
    els.append(peca((x0 + 1.5, 1 + h, zp - 0.1), (x1 - 1.5, 1.9 + h, zp + 0.9), "#preto"))
    return els + _fiapos("norte", x0, x1, z0, d)


def rachada_deitada(w, h, d, estourada):
    """A rígida deitada de costas (as quinas de baixo, as rodinhas na ponta de baixo, a pega do puxador na de cima, a alça na tampa) com a
    racha na tampa e a roupa na fenda; a ESTOURADA: a tampa partida na beira (o buraco em BURACO), a roupa estufando por ele e escorrendo
    pelo lado até o chão, e a lasca da casca jogada do lado, girada."""
    x0, z0 = 8 - w / 2, 8 - h / 2
    x1, z1 = x0 + w, z0 + h
    els = []
    xn, zn0, zn1 = BURACO
    topo = d - 1.4
    if not estourada:
        els.append(peca((x0, 0, z0), (x1, d, z1), "#casco", por_face={"up": "#racha"}))
    else:
        # o casco de baixo inteiro e a tampa em três pedaços em volta do buraco
        els += [peca((x0, 0, z0), (x1, topo, z1), "#casco"),
                peca((x0, topo, z0), (xn, d, z1), "#casco", por_face={"up": "#racha"}),
                peca((xn, topo, z0), (x1, d, zn0), "#casco", por_face={"up": "#racha"}),
                peca((xn, topo, zn1), (x1, d, z1), "#casco", por_face={"up": "#racha"})]
    for x in (x0 - 0.25, x1 - 1.25):
        for z in (z0 - 0.25, z1 - 1.25):
            els.append(peca((x, 0, z), (x + 1.5, 1.2, z + 1.5), "#preto"))
    for x in (x0 + 0.2, x1 - 1.2):
        for y in (0.3, d - 1.3):
            els.append(peca((x, y, z0 - 1), (x + 1, y + 1, z0), "#preto"))
    els.append(peca((x0 + 1, d - 1.6, z1), (x1 - 1, d - 0.7, z1 + 0.9), "#preto"))
    els.append(peca((6.5, d, 7.5), (9.5, d + 0.8, 8.5), "#preto"))
    if not estourada:
        return els + _fiapos("cima", x0, x1, z0, d)
    # a roupa estufando pelo buraco (por cima da beira dele) e o monte mais alto no meio
    els.append(peca((xn - 0.3, topo - 0.2, zn0 - 0.3), (x1 + 0.3, d + 0.3, zn1 + 0.3), "#roupa"))
    els.append(peca((xn + 0.5, d, zn0 + 0.5), (x1 - 0.4, d + 0.75, zn1 - 0.6), "#roupa"))
    # o pano escorrendo pelo lado até o chão e o que caiu no chão
    els.append(peca((x1 + 0.05, 0, zn0 + 0.6), (x1 + 0.4, d, zn1 - 0.8), "#roupa"))
    els.append(peca((x1 + 0.4, 0, zn0 + 0.2), (min(15.7, x1 + 3.2), 0.45, zn1 - 0.3), "#roupa"))
    # a lasca da casca, do lado de fora (girada 22,5 graus: caiu de qualquer jeito)
    xs, zs = min(14.2, x1 + 1.9), z0 + 3.3
    els.append(peca((xs - 1.1, 0, zs - 1.5), (xs + 1.1, 0.7, zs + 1.5), "#casco", rot={"origin": [xs, 0, zs], "axis": "y", "angle": 22.5}))
    return els


# --------------------------------------------------------------------------------------------- o estojo de violão
ESTOJO = "estojo_de_violao"
FORMAS_DO_ESTOJO = ("fechado", "aberto", "com_violao")
CORES_DO_ESTOJO = (("preto", (36, 36, 38)), ("marinho", (36, 48, 80)), ("vinho", (100, 32, 40)), ("caqui", (124, 110, 80)))
# o contorno ao comprido (z): (za, zb, a meia largura, a altura da parede); a cabeça, o braço, o ombro, o bojo de cima, a cintura e o bojo
# de baixo (a curva de cima, o meio e o fundo). O estojo de verdade (o do violão clássico): ~1,05 x 0,42 x 0,13 m; aqui 15,2 x 6,5 x 2,3 px
CONTORNO = ((0.4, 2.2, 1.5, 1.2), (2.2, 7.4, 1.1, 1.1), (7.4, 8.0, 2.0, 1.6), (8.0, 10.2, 2.6, 1.6), (10.2, 11.0, 2.2, 1.6),
            (11.0, 11.6, 2.9, 1.6), (11.6, 14.8, 3.25, 1.6), (14.8, 15.6, 2.7, 1.6))
# o acolchoado da frente, mais alto e recuado da beira (o que sobra da beira, por cima da parede, é o zíper): (za, zb, a meia largura, o
# topo). Os limites dele não caem nos da parede (as duas faces viradas para o mesmo lado, no mesmo plano, brigariam)
DOMOS = ((0.8, 2.4, 1.0, 1.6), (2.4, 7.2, 0.6, 1.5), (8.1, 10.0, 2.1, 2.3), (10.0, 11.2, 1.7, 2.3), (11.2, 14.6, 2.75, 2.3),
         (14.6, 15.2, 2.2, 2.3))
PAREDE = 0.45
# o estojo aberto como livro: o meio (x) da metade de baixo e o da tampa virada; a dobra entre as duas no bojo de baixo. O meio da metade de
# baixo no meio de um texel (5,5): a boca e a escala do violão (a textura pelo lugar) ficam de 1 texel, no meio dele
ABERTO_EM = (5.5, 12.5)


def alca(x, lado):
    """A alça de mão de lado, caída no chão: as duas tiras saindo da parede do bojo de cima ('x', para o 'lado' +1 ou -1) e a pega
    acolchoada."""
    def fora(a, b):
        return min(x + lado * a, x + lado * b), max(x + lado * a, x + lado * b)
    xa, xb = fora(0, 1.0)
    els = [peca((xa, 0, 8.4), (xb, 0.4, 8.8), "#preto"), peca((xa, 0, 9.6), (xb, 0.4, 10.0), "#preto")]
    xa, xb = fora(1.0, 1.8)
    els.append(peca((xa, 0, 8.4), (xb, 0.8, 10.0), "#preto"))
    return els


def estojo_fechado():
    """O estojo fechado, deitado: a parede em volta (o zíper por cima dela, na beira), o acolchoado da frente, o bolso no bojo de baixo e a
    alça de lado no chão."""
    els = [peca((8 - hw, 0, za), (8 + hw, alto, zb), "#estojo", por_face={"up": "#ziper"}) for (za, zb, hw, alto) in CONTORNO]
    els += [peca((8 - hw, 0, za), (8 + hw, topo, zb), "#estojo") for (za, zb, hw, topo) in DOMOS]
    els.append(peca((6.2, 0, 12.0), (9.8, 2.6, 14.4), "#estojo", por_face={"up": "#bolso"}))
    return els + alca(8 + CONTORNO[3][2], 1)


def bandeja(xc):
    """A metade de baixo do estojo aberto: o fundo (o forro por cima) e as paredes em volta (o forro do lado de dentro, o zíper aberto na
    borda), com os degraus onde a largura muda (no começo do trecho mais largo, ou no fim dele) e as duas pontas."""
    e, chao = PAREDE, 0.6
    els = []
    for (za, zb, hw, alto) in CONTORNO:
        els.append(peca((xc - hw, 0, za), (xc + hw, chao, zb), "#estojo", por_face={"up": "#forro"}))
        els.append(peca((xc - hw, chao, za), (xc - hw + e, alto, zb), "#estojo", por_face={"up": "#ziper", "east": "#forro"}, faces=SEM_BAIXO))
        els.append(peca((xc + hw - e, chao, za), (xc + hw, alto, zb), "#estojo", por_face={"up": "#ziper", "west": "#forro"}, faces=SEM_BAIXO))
    for i in range(len(CONTORNO) - 1):
        _, zb, hw, alto = CONTORNO[i]
        _, _, hw2, alto2 = CONTORNO[i + 1]
        if hw2 > hw:
            z0, z1, a, b, topo, dentro = zb, zb + e, hw, hw2, alto2, "south"
        else:
            z0, z1, a, b, topo, dentro = zb - e, zb, hw2, hw, alto, "north"
        for s in (1, -1):
            xa, xb = sorted((xc + s * (a - e), xc + s * (b - e)))
            els.append(peca((xa, chao, z0), (xb, topo, z1), "#estojo", por_face={"up": "#ziper", dentro: "#forro"}, faces=SEM_BAIXO))
    za, _, hw, alto = CONTORNO[0]
    els.append(peca((xc - hw + e, chao, za), (xc + hw - e, alto, za + e), "#estojo", por_face={"up": "#ziper", "south": "#forro"}, faces=SEM_BAIXO))
    _, zb, hw, alto = CONTORNO[-1]
    els.append(peca((xc - hw + e, chao, zb - e), (xc + hw - e, alto, zb), "#estojo", por_face={"up": "#ziper", "north": "#forro"}, faces=SEM_BAIXO))
    return els


def tampa(xc):
    """A tampa virada do lado, o forro para cima: a beira baixa com o zíper e o forro acolchoado no meio (os domos, baixos)."""
    els = [peca((xc - hw, 0, za), (xc + hw, 0.45, zb), "#estojo", por_face={"up": "#ziper"}) for (za, zb, hw, _) in CONTORNO]
    return els + [peca((xc - hw, 0, za), (xc + hw, 0.6, zb), "#estojo", por_face={"up": "#forro"}) for (za, zb, hw, _) in DOMOS]


def violao(xc):
    """O violão deitado na metade de baixo, recuado 0,1 px das paredes e dos degraus: o corpo em oito, o braço e a cabeça; o tampo, a boca
    com a roseta, a escala com os trastes e a cabeça na textura #violao (que vai pelo lugar: u = x, v = z, o violão de meio em x 5,5), a
    lateral na #violao_lado; o cavalete por cima do tampo."""
    e = PAREDE + 0.1
    n = len(CONTORNO)
    lim = [CONTORNO[0][0] + e]
    for i in range(n - 1):
        lim.append(CONTORNO[i][1] + e if CONTORNO[i + 1][2] > CONTORNO[i][2] else CONTORNO[i][1] - e)
    lim.append(CONTORNO[-1][1] - e)
    altos = (1.2, 1.4) + (1.3,) * (n - 2)
    els = [peca((xc - (hw - e), 0.6, lim[i]), (xc + (hw - e), altos[i], lim[i + 1]), "#violao_lado", por_face={"up": "#violao"})
           for i, (_, _, hw, _) in enumerate(CONTORNO)]
    els.append(peca((xc - 1.4, 1.3, 13.2), (xc + 1.4, 1.55, 13.7), "#violao_lado"))
    return els


def estojo_aberto(com_violao):
    xb, xl = ABERTO_EM
    hw = CONTORNO[6][2]
    els = bandeja(xb) + tampa(xl)
    # a dobra (o pano que liga a metade de baixo à tampa, no bojo de baixo) e a alça do lado de fora
    els.append(peca((xb + hw, 0, 11.8), (xl - hw, 0.3, 14.6), "#estojo"))
    els += alca(xb - CONTORNO[3][2], -1)
    return els + (violao(xb) if com_violao else [])


# --------------------------------------------------------------------------------------------- as texturas do estojo
def textura_do_estojo(nome, cor, escurece=1.0):
    """A lona acolchoada: a trama, as costuras do acolchoado em losango (as linhas mais escuras, a cada 6 px) e um pouco de poeira (na cor
    da lona, sem os pontos claros que liam como furos)."""
    t, r = g2.base(nome, cor, 6)
    for y in range(16):
        for x in range(16):
            if (x + y) % 2 == 0:
                t[y, x, :3] *= 0.95
            if (x + y) % 6 == 0 or (x - y) % 6 == 0:
                t[y, x, :3] *= 0.8
    po = r.random((16, 16)) < 0.04
    t[po, :3] = t[po, :3] * 0.7 + np.array((128, 120, 104)) * 0.3
    t[..., :3] *= escurece
    return t


def textura_do_bolso(nome, cor):
    """O bolso da frente: a lona um pouco mais escura e o zíper dele ao comprido da borda de cima (a linha 12: o bolso vai de z 12 a 14,4)."""
    t = textura_do_estojo(nome, cor, 0.86)
    for x in range(16):
        t[12, x, :3] = (150, 150, 146) if x % 2 == 0 else (58, 58, 60)
    return t


def texturas_comuns_do_estojo():
    """O zíper (os dentes em xadrez), o forro de pelúcia vinho, o tampo do violão (pelo lugar) e a lateral dele."""
    t, r = g2.base("ziper", (46, 46, 48), 6)
    for y in range(16):
        for x in range(16):
            if (x + y) % 2 == 0:
                t[y, x, :3] = np.array((128, 126, 120)) + (r.random(3) - 0.5) * 10
    g2.salvar(t, "m4c2_ziper")
    # o forro de pelúcia: o vinho (o do estojo vinho é o cinza escuro: o vinho no vinho sumia)
    for nome, cor, claro in (("m4c2_forro", (104, 30, 40), (150, 60, 70)), ("m4c2_forro_cinza", (58, 58, 62), (96, 96, 100))):
        t, r = g2.base(nome, cor, 16)
        pelo = r.random((16, 16))
        t[pelo < 0.12, :3] = t[pelo < 0.12, :3] * 0.7 + np.array(claro) * 0.3
        t[pelo > 0.9, :3] *= 0.7
        g2.salvar(t, nome)
    # o tampo de abeto envelhecido (os veios ao comprido: as colunas), as manchas; o violão tem o meio em x 5,5 (o texel 5): a escala (o
    # texel 5, das linhas 2 a 7) com os trastes claros nas linhas pares; a cabeça (as linhas 0 e 1, dos texels 4 a 6, mais escura, com as
    # tarraxas claras); a boca (o texel 5 da linha 9: 1 px, a de verdade tem 8,5 cm) e a sombra da roseta em cruz em volta dela (o anel de
    # 2 x 2 com a roseta de cor ficava do tamanho do bojo)
    t, r = g2.base("violao", (178, 138, 84), 8)
    for x in range(16):
        t[:, x, :3] *= 1.0 - 0.07 * ((x * 5) % 3) / 2
    manchas = r.random((16, 16)) < 0.07
    t[manchas, :3] *= 0.78
    for v in range(2, 8):
        t[v, 5, :3] = (156, 152, 142) if v % 2 == 0 else (50, 33, 24)
    for v in (0, 1):
        for u in (4, 5, 6):
            t[v, u, :3] = (72, 42, 26)
    t[1, 4, :3] = (196, 188, 160)
    t[0, 6, :3] = (196, 188, 160)
    for (u, v) in ((5, 8), (4, 9), (6, 9), (5, 10)):
        t[v, u, :3] = t[v, u, :3] * 0.55 + np.array((80, 36, 26)) * 0.45
    t[9, 5, :3] = (20, 15, 12)
    g2.salvar(t, "m4c2_violao")
    t, r = g2.base("violao_lado", (100, 58, 34), 10)
    for y in range(0, 16, 3):
        t[y, :, :3] *= 0.85
    g2.salvar(t, "m4c2_violao_lado")


# --------------------------------------------------------------------------------------------- escrever e conferir
def gerar_f():
    pasta_m = os.path.join(ASSETS, "models", "block")
    pasta_bs = os.path.join(ASSETS, "blockstates")
    for bloco, (de_hoje, de_pe, deitada) in RACHADAS.items():
        cores = g2.BLOCOS[de_hoje][1]
        for nome_cor, estilo, cor in cores:
            g2.salvar(textura_rachada(de_hoje, nome_cor, estilo, cor), f"{bloco}_{nome_cor}")
        formas_ = {"de_pe": rachada_de_pe(*de_pe), "deitada": rachada_deitada(*deitada, False), "estourada": rachada_deitada(*deitada, True)}
        variantes = {}
        for i, f in enumerate(FORMAS_DA_RACHADA):
            escrever(pasta_m, f"{bloco}_{f}", {"parent": "minecraft:block/block", "textures": {"particle": "#casco"}, "elements": formas_[f]})
            for j, (nome_cor, _, _) in enumerate(cores):
                t = {"casco": g2.tex(f"{de_hoje}_{nome_cor}"), "racha": g2.tex(f"{bloco}_{nome_cor}"), "preto": g2.tex("m2c_preto"),
                     "roupa": g2.tex("mala_roupa")}
                escrever(pasta_m, f"{bloco}_{f}_{nome_cor}", {"parent": NS + f"block/{bloco}_{f}", "textures": t})
                for facing, y in FACINGS.items():
                    v = {"model": NS + f"block/{bloco}_{f}_{nome_cor}"}
                    if y:
                        v["y"] = y
                    variantes[f"cor={j},facing={facing},forma={i}"] = v
        escrever(pasta_bs, bloco, {"variants": variantes})
    texturas_comuns_do_estojo()
    for nome_cor, cor in CORES_DO_ESTOJO:
        g2.salvar(textura_do_estojo(f"{ESTOJO}_{nome_cor}", cor), f"{ESTOJO}_{nome_cor}")
        g2.salvar(textura_do_bolso(f"{ESTOJO}_{nome_cor}", cor), f"{ESTOJO}_{nome_cor}_bolso")
    formas_ = {"fechado": estojo_fechado(), "aberto": estojo_aberto(False), "com_violao": estojo_aberto(True)}
    variantes = {}
    for i, f in enumerate(FORMAS_DO_ESTOJO):
        escrever(pasta_m, f"{ESTOJO}_{f}", {"parent": "minecraft:block/block", "textures": {"particle": "#estojo"}, "elements": formas_[f]})
        for j, (nome_cor, _) in enumerate(CORES_DO_ESTOJO):
            t = {"estojo": g2.tex(f"{ESTOJO}_{nome_cor}"), "bolso": g2.tex(f"{ESTOJO}_{nome_cor}_bolso"), "ziper": g2.tex("m4c2_ziper"),
                 "forro": g2.tex("m4c2_forro_cinza" if nome_cor == "vinho" else "m4c2_forro"), "preto": g2.tex("m2c_preto"),
                 "violao": g2.tex("m4c2_violao"), "violao_lado": g2.tex("m4c2_violao_lado")}
            escrever(pasta_m, f"{ESTOJO}_{f}_{nome_cor}", {"parent": NS + f"block/{ESTOJO}_{f}", "textures": t})
            for facing, y in FACINGS.items():
                v = {"model": NS + f"block/{ESTOJO}_{f}_{nome_cor}"}
                if y:
                    v["y"] = y
                variantes[f"cor={j},facing={facing},forma={i}"] = v
    escrever(pasta_bs, ESTOJO, {"variants": variantes})


def _giro(eixo, graus):
    a = math.radians(graus)
    c, s = math.cos(a), math.sin(a)
    if eixo == "x":
        return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
    if eixo == "y":
        return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
    return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])


_PONTAS = {"north": ((0, 0, 0), (1, 0, 0), (1, 1, 0), (0, 1, 0)), "south": ((0, 0, 1), (1, 0, 1), (1, 1, 1), (0, 1, 1)),
           "west": ((0, 0, 0), (0, 1, 0), (0, 1, 1), (0, 0, 1)), "east": ((1, 0, 0), (1, 1, 0), (1, 1, 1), (1, 0, 1)),
           "up": ((0, 1, 0), (1, 1, 0), (1, 1, 1), (0, 1, 1)), "down": ((0, 0, 0), (1, 0, 0), (1, 0, 1), (0, 0, 1))}
_NORMAIS = {"north": (0, 0, -1), "south": (0, 0, 1), "west": (-1, 0, 0), "east": (1, 0, 0), "up": (0, 1, 0), "down": (0, -1, 0)}


def _faces(e):
    """As faces pintadas do elemento, no espaço do modelo (com o giro dele): [(nome, as 4 pontas, a normal para fora)]."""
    a, b = np.array(e["from"], float), np.array(e["to"], float)
    rot = e.get("rotation")
    saida = []
    for nome in e["faces"]:
        pts = np.array([a + (b - a) * np.array(p) for p in _PONTAS[nome]])
        n = np.array(_NORMAIS[nome], float)
        if rot and rot.get("angle"):
            R = _giro(rot["axis"], rot["angle"])
            o = np.array(rot["origin"], float)
            pts = (pts - o) @ R.T + o
            n = R @ n
        saida.append((nome, pts, n))
    return saida


def _area_comum(p, q):
    """A área em comum de dois quadriláteros convexos do mesmo plano (2D)."""
    def orientado(poli):
        area = sum(poli[i][0] * poli[(i + 1) % len(poli)][1] - poli[(i + 1) % len(poli)][0] * poli[i][1] for i in range(len(poli)))
        return poli if area >= 0 else poli[::-1]

    def corta(sujeito, a, b):
        saida = []
        for i in range(len(sujeito)):
            c, d = sujeito[i], sujeito[(i + 1) % len(sujeito)]
            dc = (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0])
            dd = (b[0] - a[0]) * (d[1] - a[1]) - (b[1] - a[1]) * (d[0] - a[0])
            if dc >= 0:
                saida.append(c)
            if (dc >= 0) != (dd >= 0):
                t = dc / (dc - dd)
                saida.append(c + (d - c) * t)
        return saida
    p, q = orientado(list(p)), orientado(list(q))
    r = p
    for i in range(len(q)):
        if len(r) < 3:
            return 0.0
        r = corta(r, q[i], q[(i + 1) % len(q)])
    if len(r) < 3:
        return 0.0
    return abs(sum(r[i][0] * r[(i + 1) % len(r)][1] - r[(i + 1) % len(r)][0] * r[i][1] for i in range(len(r)))) / 2


def brigas(els):
    """Os pares de faces pintadas de elementos diferentes no mesmo plano (a menos de 0,01 px), viradas para o mesmo lado, com área em comum
    (o z-fighting: as duas faces de costas uma para a outra não brigam)."""
    faces = [(k, nome, pts, n) for k, e in enumerate(els) for (nome, pts, n) in _faces(e)]
    saida = []
    for i in range(len(faces)):
        ki, ni, pi, vi = faces[i]
        for j in range(i + 1, len(faces)):
            kj, nj, pj, vj = faces[j]
            if ki == kj or float(vi @ vj) < 0.999 or abs(float(vi @ pi[0]) - float(vj @ pj[0])) > 0.01:
                continue
            u = pi[1] - pi[0]
            u = u / np.linalg.norm(u)
            w = np.cross(vi, u)
            a = [np.array([float(x @ u), float(x @ w)]) for x in pi]
            b = [np.array([float(x @ u), float(x @ w)]) for x in pj]
            area = _area_comum(a, b)
            if area > 0.01:
                saida.append((ki, ni, kj, nj, round(area, 3)))
    return saida


def soltos(els, passo=0.25):
    """Os elementos que não se ligam ao chão: os voxels de 'passo' px de cada um (o centro dentro dele, com o giro), vizinhos pelas faces;
    o chão é a camada de baixo (o y de 0 a 'passo'). Também os finos demais para ter um voxel."""
    n = int(16 / passo)
    meios = (np.arange(n) + 0.5) * passo
    X, Y, Z = np.meshgrid(meios, meios, meios, indexing="ij")
    pontos = np.stack([X, Y, Z], axis=-1)
    mascaras = []
    vazios = []
    for k, e in enumerate(els):
        a, b = np.array(e["from"], float), np.array(e["to"], float)
        p = pontos
        rot = e.get("rotation")
        if rot and rot.get("angle"):
            R = _giro(rot["axis"], rot["angle"])
            o = np.array(rot["origin"], float)
            p = (pontos - o) @ R + o
        dentro = np.all((p >= a - 1e-9) & (p <= b + 1e-9), axis=-1)
        if not dentro.any():
            vazios.append(k)
        mascaras.append(dentro)
    cheio = np.any(np.stack(mascaras), axis=0)
    visto = np.zeros_like(cheio)
    fila = [tuple(c) for c in np.argwhere(cheio[:, 0, :])]
    fila = [(i, 0, k) for (i, k) in fila]
    for c in fila:
        visto[c] = True
    while fila:
        i, j, k = fila.pop()
        for di, dj, dk in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
            a, b, c = i + di, j + dj, k + dk
            if 0 <= a < n and 0 <= b < n and 0 <= c < n and cheio[a, b, c] and not visto[a, b, c]:
                visto[a, b, c] = True
                fila.append((a, b, c))
    soltas = [k for k, m in enumerate(mascaras) if m.any() and not (m & visto).any()]
    return soltas, vazios


def modelos_f():
    """Os elementos de cada forma dos três blocos novos: {nome do modelo: os elementos}."""
    m = {}
    for bloco, (_, de_pe, deitada) in RACHADAS.items():
        m[f"{bloco}_de_pe"] = rachada_de_pe(*de_pe)
        m[f"{bloco}_deitada"] = rachada_deitada(*deitada, False)
        m[f"{bloco}_estourada"] = rachada_deitada(*deitada, True)
    m[f"{ESTOJO}_fechado"] = estojo_fechado()
    m[f"{ESTOJO}_aberto"] = estojo_aberto(False)
    m[f"{ESTOJO}_com_violao"] = estojo_aberto(True)
    return m


def conferir_f():
    """Os 48 estados de cada bloco, os modelos e as texturas; o casco das rachadas igual ao das malas de hoje (o mesmo sorteio); nada passa
    da célula; nenhuma face no mesmo plano de outra; nada solto no ar."""
    from PIL import Image
    erros = []
    for bloco in list(RACHADAS) + [ESTOJO]:
        bs = json.load(open(os.path.join(ASSETS, "blockstates", bloco + ".json"), encoding="utf-8"))["variants"]
        for i in range(3):
            for j in range(4):
                for facing in FACINGS:
                    k = f"cor={j},facing={facing},forma={i}"
                    if k not in bs:
                        erros.append(f"{bloco}: falta o estado {k}")
                        continue
                    nome = bs[k]["model"].split("block/")[1]
                    caminho = os.path.join(ASSETS, "models", "block", nome + ".json")
                    if not os.path.exists(caminho):
                        erros.append(f"{bloco}: o modelo {nome} não existe")
                        continue
                    for t in json.load(open(caminho, encoding="utf-8")).get("textures", {}).values():
                        if t.startswith(NS) and not os.path.exists(os.path.join(TEXTURAS, t.split("block/")[1] + ".png")):
                            erros.append(f"{bloco}: a textura {t} não existe")
    for bloco, (de_hoje, _, _) in RACHADAS.items():
        for nome_cor, estilo, cor in g2.BLOCOS[de_hoje][1]:
            png = np.array(Image.open(os.path.join(TEXTURAS, f"{de_hoje}_{nome_cor}.png")).convert("RGBA"), float)
            if np.abs(np.clip(g2.textura(f"{de_hoje}_{nome_cor}", estilo, cor), 0, 255).astype(np.uint8) - png).max() > 0:
                erros.append(f"{bloco}: o casco {de_hoje}_{nome_cor} não é o de hoje")
    for nome, els in modelos_f().items():
        for e in els:
            for (_, pts, _) in _faces(e):
                if pts[:, [0, 2]].min() < -1e-6 or pts[:, [0, 2]].max() > 16 + 1e-6 or pts[:, 1].min() < -1e-6 or pts[:, 1].max() > 16:
                    erros.append(f"{nome}: a peça {e['from']}..{e['to']} sai da célula")
                    break
        for b in brigas(els):
            erros.append(f"{nome}: faces no mesmo plano {b}")
        s, v = soltos(els)
        if s or v:
            erros.append(f"{nome}: soltas {[els[k]['from'] for k in s]}, finas {[els[k]['from'] for k in v]}")
    print("conferência da seção F:", "ok" if not erros else erros[:12])
    return not erros


if __name__ == "__main__":
    gerar()
    ok = conferir()
    gerar_f()
    ok = conferir_f() and ok
    print(f"{len(ESCRITOS)} JSON escritos")
    raise SystemExit(0 if ok else 1)
