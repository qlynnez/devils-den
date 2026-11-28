# -*- coding: utf-8 -*-
"""GERA OS BLOCOS DA FRENTE 4R DA DECORACAO PARTE 3 (a onda 4, 06/11/2026; mod Ruinas, as familias Rc e Ro; proposta do agente): as
texturas 16 x 16 (por codigo, nada da Mojang), os modelos de bloco e de item, os blockstates, o loot, os nomes (pt_br e en_us) e as tags
dos 33 blocos do BlocosDa4R. Os modulos: r4_base (os ajudantes e a lista dos nomes), r4_cidade_tex e r4_cidade (a cidade: a teresa, a
escada, a mangueira e a corda da torre, a porta giratoria, a gaiola, a tabela, a cabine, a pista de skate, o letreiro do posto),
r4_obras (a fita de pregos, os cones, o cavalete, o pilarete, a manilha, a pipa; a pista de obstaculos, a maca, a cadeira, o extintor,
o tombador, a valvula, a cacamba, os dentes, o furo, o fardo) e r4_transporte (os miudos do patio, o terceiro trilho, o sinal do tunel,
a cabeca e o mastro do sinal). A conferencia: cada estado com modelo, cada modelo com as texturas, nenhum elemento fora de -16 a 32,
nenhum giro fora dos cinco angulos (a licao do cubo roxo).

    python lab/gera_4r.py            (DEVILSDEN_PREVIAS=pasta: a previa ampliada das texturas)
"""
import json
import os

import numpy as np
from PIL import Image

import gera_rua as g
import r4_base
import r4_cidade
import r4_cidade_tex
import r4_obras
import r4_transporte
from gera_rua import ASSETS, LOOT, NS, TAG_PICARETA, TEXTURAS, loot
from r4_base import ESPERADOS, NOMES

# os blocos que nao pedem a picareta (o pano, a fita de papel)
SEM_PICARETA = {"teresa", "mangueira_da_torre", "corda_de_rapel", "pipa_presa", "miudos_do_patio", "furo_da_malha", "maca_de_lona",
                "cadeira_de_campanha", "fardo_de_reciclavel"}


def nomes_e_tags():
    for arquivo, i in (("pt_br.json", 0), ("en_us.json", 1)):
        caminho = os.path.join(ASSETS, "lang", arquivo)
        dados = json.load(open(caminho, encoding="utf-8"))
        for bloco, nomes in NOMES.items():
            dados.setdefault("block.devilsden_ruinas." + bloco, nomes[i])
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(dados, f, indent=2, ensure_ascii=False)
            f.write("\n")
    tag = json.load(open(TAG_PICARETA, encoding="utf-8"))
    for bloco in NOMES:
        if bloco in SEM_PICARETA:
            continue
        if NS + bloco not in tag["values"]:
            tag["values"].append(NS + bloco)
    with open(TAG_PICARETA, "w", encoding="utf-8", newline="\n") as f:
        json.dump(tag, f, indent=2, ensure_ascii=False)
        f.write("\n")


# os blocos que descem para o bloco de baixo de proposito: as partes de cima da porta giratoria e da tabela, a cava do tombador, a linha
# da pipa
ABAIXO_DE_PROPOSITO = {"porta_giratoria", "tabela_de_basquete", "tombador_de_caminhao", "pipa_presa"}


def conferir():
    erros = []
    for nome in NOMES:
        caminho = os.path.join(ASSETS, "blockstates", nome + ".json")
        if not os.path.exists(caminho):
            erros.append("%s: falta o blockstate" % nome)
            continue
        bs = json.load(open(caminho, encoding="utf-8"))
        if len(bs["variants"]) != ESPERADOS.get(nome, -1):
            erros.append("%s: %d estados, esperava %d" % (nome, len(bs["variants"]), ESPERADOS.get(nome, -1)))
        for m in set(v["model"] for v in bs["variants"].values()):
            cm = os.path.join(ASSETS, "models", "block", m.split("/")[-1] + ".json")
            if not os.path.exists(cm):
                erros.append("%s: falta o modelo %s" % (nome, m))
                continue
            dados = json.load(open(cm, encoding="utf-8"))
            for t in dados.get("textures", {}).values():
                if t.startswith(NS) and not os.path.exists(os.path.join(TEXTURAS, t.split("/")[-1] + ".png")):
                    erros.append("%s: falta a textura %s" % (m, t))
            if not dados.get("elements"):
                erros.append("%s: o modelo sem elementos" % m)
            for el in dados.get("elements", []):
                for k in range(3):
                    if not (-16 <= el["from"][k] <= 32 and -16 <= el["to"][k] <= 32):
                        erros.append("%s: o elemento passa de -16 a 32: %s %s" % (m, el["from"], el["to"]))
                    if el["from"][k] > el["to"][k] + 1e-6:
                        erros.append("%s: o elemento ao contrario: %s %s" % (m, el["from"], el["to"]))
                if "rotation" in el and el["rotation"]["angle"] not in (-45, -22.5, 0, 22.5, 45):
                    erros.append("%s: o giro %s" % (m, el["rotation"]["angle"]))
                # a licao da pilha tombada (12/11/2026): a peca sem giro inteira abaixo do chao fica enterrada (so os blocos de varias
                # partes e os pendurados descem para o bloco de baixo de proposito)
                if "rotation" not in el and el["to"][1] <= 0 and nome not in ABAIXO_DE_PROPOSITO:
                    erros.append("%s: o elemento inteiro abaixo do chao: %s %s" % (m, el["from"], el["to"]))
                for lado, f in el["faces"].items():
                    if f["texture"][1:] not in dados["textures"]:
                        erros.append("%s: a face cita #%s, que nao esta nas texturas" % (m, f["texture"][1:]))
                    # a licao da porta giratoria: a UV fora de 0 a 16 le o vizinho no atlas (o roxo e preto)
                    uv = f.get("uv") or r4_base.uv_auto(el, lado)
                    if min(uv) < -1e-6 or max(uv) > 16 + 1e-6:
                        erros.append("%s: a face %s com a UV fora do quadro: %s" % (m, lado, uv))
        if not os.path.exists(os.path.join(ASSETS, "models", "item", nome + ".json")):
            erros.append("%s: falta o modelo do item" % nome)
        if not os.path.exists(os.path.join(LOOT, nome + ".json")):
            erros.append("%s: falta o loot" % nome)
    if erros:
        raise SystemExit("\n".join(erros[:60]))
    print("ok: %d blocos da 4R, %d estados" % (len(NOMES), sum(ESPERADOS.values())))


def previa():
    """A previa ampliada das texturas da 4R (no scratchpad, fora do mod): para julgar a olho, ao lado da foto do jogo."""
    destino = os.environ.get("DEVILSDEN_PREVIAS")
    if not destino:
        return
    os.makedirs(destino, exist_ok=True)
    nomes = sorted(n for n in os.listdir(TEXTURAS) if n.startswith("r4_"))
    por = 16
    linhas = (len(nomes) + por - 1) // por
    folha = np.full((linhas * 18 + 2, por * 18 + 2, 4), 90, np.uint8)
    folha[..., 3] = 255
    for k, n in enumerate(nomes):
        t = np.array(Image.open(os.path.join(TEXTURAS, n)).convert("RGBA")).astype(float)
        a = t[..., 3:4] / 255
        y0, x0 = 2 + (k // por) * 18, 2 + (k % por) * 18
        fundo = folha[y0:y0 + 16, x0:x0 + 16, :3].astype(float)
        folha[y0:y0 + 16, x0:x0 + 16, :3] = (t[..., :3] * a + fundo * (1 - a)).astype(np.uint8)
    Image.fromarray(folha).resize((folha.shape[1] * 5, folha.shape[0] * 5), Image.NEAREST).save(os.path.join(destino, "r4_texturas.png"))
    print("previa em", destino, len(nomes))


if __name__ == "__main__":
    r4_cidade_tex.texturas()
    r4_obras.texturas()
    r4_transporte.texturas()
    r4_cidade.modelos()
    r4_obras.modelos()
    r4_transporte.modelos()
    for nome in NOMES:
        loot(nome)
    nomes_e_tags()
    conferir()
    # a F3 da rota nova (28/11/2026): a caixa de madeira dos dentes soltos na mistura pelo cliente (os desgastes do mesmo volume; o lab/mistura_das_caixas.py) (depois do conferir: ele lê a chave de um modelo só)
    import mistura_das_caixas
    mistura_das_caixas.misturar("devilsden_ruinas", ASSETS, {"dentes_soltos": (("r4_caixa_de_madeira",), "solto")})
    previa()
