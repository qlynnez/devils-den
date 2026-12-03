# -*- coding: utf-8 -*-
"""CONFERE O PORTAL DOS BOSSES depois de uma rodada (o Topo do Nether, etapa 5, 03/12/2026; a especificacao
docs/design/estudos/topo-do-nether/05-etapa5-especificacao.md, 8.3 e 9).

    python lab/confere_portal.py SAVE [LOG] [--prefixo e5_] [--nomes e5_antes,e5_depois] [--rodada NOME]
    python lab/confere_portal.py --foto ARQUIVO.png X0 Y0 X1 Y1 [...]          a luma do recorte (pode repetir o grupo)
    python lab/confere_portal.py --prancha SAIDA.png ARQUIVO.png:X0,Y0,X1,Y1 [...] os recortes lado a lado, com os numeros embaixo

O SAVE e' a pasta do mundo (run/saves/<mundo>), lida DEPOIS do "sair" (o jogo grava o mundo ao fechar). PASSA quando:
- a pasta DIM-1 do save nao tem region/, entities/ nem poi/ e nenhum arquivo fora de data/ (o data/raids.dat o jogo cria sempre: o
  ServerChunkCache faz o mkdirs do data/ de todo nivel ao abrir o mundo; medido em 03/12/2026 nos 5 saves da etapa 4);
- todo saida/<prefixo>*/portal.json da rodada (o /dd portal estado) tem o nether.chunks_carregados 0 (ou -1, sem o nivel); com o
  --nomes, SO' as pastas nomeadas (a revisao da etapa 5, 03/12/2026: o prefixo sozinho pegava os portal.json de outras rodadas e os
  velhos); cada estado leva a hora em que foi gravado ("gravado"), para ver se e' desta rodada;
- com o LOG: a linha "[portal] vitoria" esta' la' e diz "o Nether: 0 chunks carregados".
Escreve saida/<rodada>/confere_portal.json (na pasta run do save) e imprime PASSOU ou FALHOU com o porque.

O --foto e o --prancha (o dono e' daltonico: os numeros embaixo de cada recorte, nunca a cor a olho): a luma media (Rec. 709) e a fracao
de pixels com luma >= 50 (a "fissura" da obsidiana dos bosses) de cada recorte.
"""
import glob
import json
import os
import sys
import time

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass


def conferir_dim(save):
    dim = os.path.join(save, "DIM-1")
    arquivos = []
    if os.path.isdir(dim):
        for raiz, _pastas, nomes in os.walk(dim):
            for n in nomes:
                c = os.path.join(raiz, n)
                arquivos.append((os.path.relpath(c, dim).replace("\\", "/"), os.path.getsize(c)))
    proibidas = [p for p in ("region", "entities", "poi") if os.path.isdir(os.path.join(dim, p))]
    fora = [a for a, _ in arquivos if not a.startswith("data/")]
    return {"existe": os.path.isdir(dim), "arquivos": [{"arquivo": a, "bytes": b} for a, b in sorted(arquivos)],
            "pastas_proibidas": proibidas, "fora_de_data": fora, "passou": not proibidas and not fora}


def conferir_estados(run, prefixo, nomes=None):
    achados = []
    if nomes:
        caminhos = [os.path.join(run, "saida", n, "portal.json") for n in nomes]
        faltam = [n for n, c in zip(nomes, caminhos) if not os.path.isfile(c)]
        caminhos = [c for c in caminhos if os.path.isfile(c)]
    else:
        caminhos = sorted(glob.glob(os.path.join(run, "saida", prefixo + "*", "portal.json")))
        faltam = []
    for p in caminhos:
        with open(p, encoding="utf-8") as f:
            o = json.load(f)
        c = o.get("nether", {}).get("chunks_carregados")
        achados.append({"arquivo": os.path.relpath(p, run).replace("\\", "/"), "chunks_carregados": c,
                        "portais": o.get("portais"), "vitorias": len(o.get("vitorias", [])),
                        "gravado": time.strftime("%d/%m/%Y %H:%M:%S", time.localtime(os.path.getmtime(p)))})
    ruins = [a for a in achados if a["chunks_carregados"] not in (0, -1)]
    return {"estados": achados, "com_chunks": ruins, "faltam": faltam, "passou": bool(achados) and not ruins and not faltam}


def conferir_log(log):
    with open(log, encoding="utf-8", errors="replace") as f:
        linhas = [l.rstrip() for l in f if "[portal] vitoria" in l]
    boas = [l for l in linhas if "o Nether: 0 chunks carregados" in l or "o Nether: -1 chunks carregados" in l]
    return {"linhas": linhas, "passou": bool(linhas) and len(boas) == len(linhas)}


def luma_do_recorte(arquivo, x0, y0, x1, y1):
    import numpy as np
    from PIL import Image
    img = np.asarray(Image.open(arquivo).convert("RGB"), dtype=float)[y0:y1, x0:x1]
    lu = 0.2126 * img[..., 0] + 0.7152 * img[..., 1] + 0.0722 * img[..., 2]
    return {"arquivo": arquivo, "recorte": [x0, y0, x1, y1], "luma_media": round(float(lu.mean()), 2),
            "fracao_luma_50": round(float((lu >= 50).mean()), 4), "luma_maxima": round(float(lu.max()), 1)}


def prancha(saida, pedidos):
    from PIL import Image, ImageDraw
    recortes = []
    for ped in pedidos:
        arq, caixa = ped.rsplit(":", 1)
        x0, y0, x1, y1 = (int(v) for v in caixa.split(","))
        m = luma_do_recorte(arq, x0, y0, x1, y1)
        r = Image.open(arq).convert("RGB").crop((x0, y0, x1, y1))
        escala = 360 / max(r.size)
        r = r.resize((max(1, int(r.size[0] * escala)), max(1, int(r.size[1] * escala))), Image.NEAREST)
        recortes.append((r, m, os.path.basename(arq)))
    largura = sum(r.size[0] for r, _, _ in recortes) + 16 * (len(recortes) + 1)
    altura = max(r.size[1] for r, _, _ in recortes) + 80
    folha = Image.new("RGB", (largura, altura), (255, 255, 255))
    d = ImageDraw.Draw(folha)
    x = 16
    for r, m, nome in recortes:
        folha.paste(r, (x, 16))
        y = 16 + r.size[1] + 6
        d.text((x, y), nome, fill=(0, 0, 0))
        d.text((x, y + 16), "luma media %.1f" % m["luma_media"], fill=(0, 0, 0))
        d.text((x, y + 32), "luma >= 50: %.1f%%" % (100 * m["fracao_luma_50"]), fill=(0, 0, 0))
        x += r.size[0] + 16
    folha.save(saida)
    return [m for _, m, _ in recortes]


def main(args):
    if args and args[0] == "--foto":
        resto = args[1:]
        saida = []
        while resto:
            arq, x0, y0, x1, y1 = resto[:5]
            resto = resto[5:]
            saida.append(luma_do_recorte(arq, int(x0), int(y0), int(x1), int(y1)))
        print(json.dumps(saida, ensure_ascii=False, indent=2))
        return 0
    if args and args[0] == "--prancha":
        print(json.dumps(prancha(args[1], args[2:]), ensure_ascii=False, indent=2))
        print("prancha: " + args[1])
        return 0
    prefixo = "e5_"
    rodada = "e5_confere"
    nomes = None
    soltos = []
    i = 0
    while i < len(args):
        if args[i] == "--prefixo":
            prefixo = args[i + 1]
            i += 2
        elif args[i] == "--nomes":
            nomes = [n for n in args[i + 1].split(",") if n]
            i += 2
        elif args[i] == "--rodada":
            rodada = args[i + 1]
            i += 2
        else:
            soltos.append(args[i])
            i += 1
    if not soltos:
        print(__doc__)
        return 2
    save = os.path.abspath(soltos[0])
    run = os.path.dirname(os.path.dirname(save))
    resultado = {"save": save, "prefixo": prefixo, "nomes": nomes, "hora": time.strftime("%d/%m/%Y %H:%M:%S"),
                 "dim_menos_1": conferir_dim(save), "estados": conferir_estados(run, prefixo, nomes)}
    if len(soltos) > 1:
        resultado["log"] = conferir_log(soltos[1])
    porque = [k for k in ("dim_menos_1", "estados", "log") if k in resultado and not resultado[k]["passou"]]
    resultado["passou"] = not porque
    destino = os.path.join(run, "saida", rodada)
    os.makedirs(destino, exist_ok=True)
    with open(os.path.join(destino, "confere_portal.json"), "w", encoding="utf-8") as f:
        json.dump(resultado, f, ensure_ascii=False, indent=2)
    print(json.dumps(resultado, ensure_ascii=False, indent=2))
    print("PASSOU" if not porque else "FALHOU: " + ", ".join(porque))
    return 0 if not porque else 1


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
