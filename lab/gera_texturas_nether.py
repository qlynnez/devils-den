# -*- coding: utf-8 -*-
"""AS TEXTURAS DOS MOBS DO NETHER por código (a retexturização, 03/12/2026; a especificação em
docs/design/estudos/topo-do-nether/06-retexturizacao-especificacao.md, seção 3).

*** O QUE FAZ ***

Escreve as texturas NOSSAS do piglin (e, quando as frentes preencherem, do ghast, do hoglin e do wither) em
`mods/criaturas/src/main/resources/assets/devilsden_criaturas/textures/entity/nether/<criatura>/<criatura>_NN.png`. Tudo nasce do
zero (o ruído com a semente fixa, as formas e a paleta do `lab/texturas_nether/comum.py`); nenhum PNG da Mojang é lido. O layout UV é
o dos NOSSOS modelos (a tabela `UV` de cada módulo = o `Camada<Criatura>.java`).

*** COMO RODAR ***

    python lab/gera_texturas_nether.py                       escreve todas e diz as medidas
    python lab/gera_texturas_nether.py --so piglin           só uma criatura
    python lab/gera_texturas_nether.py --conferir            o arquivo do mod está em dia? (sai com 1 se não)
    python lab/gera_texturas_nether.py --previa              também a prancha (x8) e o legendas.json, fora do Git e do OneDrive
    python lab/gera_texturas_nether.py --so piglin --escala 2 --destino dev
                                                             a densidade 2x (a prancha tex-comparar-escala): vai para o mod dev
                                                             (`devilsden_dev:textures/entity/nether/piglin/piglin_NN_2x.png`), que
                                                             nunca entra no pack

A prancha e as legendas: `C:\\Users\\pedro\\.devilsden-build\\previas\\nether\\<criatura>[_2x].png` e `legendas.json` (cada cor por
nome, hex, RGB e luma: o dono é daltônico).
"""
import argparse
import json
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)

from texturas_nether import anjo, comum, dragao, gargula, ghast, hoglin, piglin, wither  # noqa: E402

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:  # noqa: BLE001
    pass

MODULOS = {"piglin": piglin, "ghast": ghast, "hoglin": hoglin, "wither": wither, "dragao": dragao, "gargula": gargula, "anjo": anjo}
RAIZ = os.path.dirname(AQUI)
PASTA_MOD = os.path.join(RAIZ, "mods", "criaturas", "src", "main", "resources", "assets", "devilsden_criaturas", "textures", "entity",
                         "nether")
PASTA_DEV = os.path.join(RAIZ, "mods", "dev", "src", "main", "resources", "assets", "devilsden_dev", "textures", "entity", "nether")
PASTA_PREVIA = os.path.join(os.path.expanduser("~"), ".devilsden-build", "previas", "nether")


def gerar(criaturas, escala=1):
    """As texturas na memória: {criatura: [Textura]}. Não lê nada."""
    return {c: MODULOS[c].gerar(escala) for c in criaturas}


def caminho(t, destino="mod"):
    if destino == "dev":
        return os.path.join(PASTA_DEV, t.criatura, t.nome + "_%dx.png" % t.tela.s)
    return os.path.join(PASTA_MOD, t.criatura, t.nome + ".png")


def medidas(t):
    tela = t.tela
    opacos = int((tela.rgba[..., 3] == 255).sum())
    return "%s: %dx%d, %d pixels opacos, %d feridas, %d cores" % (t.nome, t.imagem.width, t.imagem.height, opacos, len(tela.feridas),
                                                                   len(tela.cores))


def main(argv=None):
    ap = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    ap.add_argument("--so", choices=sorted(MODULOS))
    ap.add_argument("--conferir", action="store_true")
    ap.add_argument("--previa", action="store_true")
    ap.add_argument("--escala", type=int, default=1)
    ap.add_argument("--destino", choices=["mod", "dev"], default=None)
    a = ap.parse_args(argv)
    criaturas = [a.so] if a.so else list(MODULOS)
    destino = a.destino or ("dev" if a.escala != 1 else "mod")
    todas = gerar(criaturas, a.escala)
    falhas = 0
    for c, lista in todas.items():
        if not lista:
            print("%s: nada ainda (a frente tex-%s preenche)" % (c, c))
            continue
        for t in lista:
            arq = caminho(t, destino)
            b = t.bytes_png()
            if a.conferir:
                atual = open(arq, "rb").read() if os.path.isfile(arq) else None
                if atual != b:
                    print("DIFERENTE: " + arq)
                    falhas += 1
                continue
            os.makedirs(os.path.dirname(arq), exist_ok=True)
            with open(arq, "wb") as f:
                f.write(b)
            print(medidas(t))
        if a.conferir and destino == "mod":
            pasta = os.path.join(PASTA_MOD, c)
            esperados = {t.nome + ".png" for t in lista}
            if os.path.isdir(pasta):
                for n in sorted(os.listdir(pasta)):
                    if n.endswith(".png") and n not in esperados:
                        print("SOBRANDO: " + os.path.join(pasta, n))
                        falhas += 1
        if a.previa:
            os.makedirs(PASTA_PREVIA, exist_ok=True)
            suf = "" if a.escala == 1 else "_%dx" % a.escala
            comum.prancha(lista, 8, 4, "%s (escala %dx): as %d texturas planificadas, x8" % (c, a.escala, len(lista))).save(
                os.path.join(PASTA_PREVIA, c + suf + ".png"))
            leg_arq = os.path.join(PASTA_PREVIA, "legendas.json")
            leg = json.load(open(leg_arq, encoding="utf-8")) if os.path.isfile(leg_arq) else {}
            leg[c + suf] = [t.legenda for t in lista]
            with open(leg_arq, "w", encoding="utf-8") as f:
                json.dump(leg, f, ensure_ascii=False, indent=1)
            print("a prancha e as legendas em " + PASTA_PREVIA)
    if a.conferir:
        print("CONFERIDO: em dia" if falhas == 0 else "CONFERIDO: %d diferenças" % falhas)
        return 1 if falhas else 0
    return 0


if __name__ == "__main__":
    sys.exit(main())
