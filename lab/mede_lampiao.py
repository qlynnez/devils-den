# -*- coding: utf-8 -*-
"""MEDE AS FOTOS DO LAMPIAO (o Topo do Nether, etapa 3, 02/12/2026; a especificacao,
docs/design/estudos/topo-do-nether/03-etapa3-especificacao.md, 7.3): o dono e' daltonico, entao as fotos se comparam por NUMERO (a luma
Rec. 709 media de um recorte), nunca a olho.

- as fotos "perto" dos roteiros topo-nether-e3-lampiao(-shader) (a camera a 2 blocos, olhando para a chama): a luma media do recorte do
  MEIO (a chama e a vela: 6% da largura x 10% da altura, no centro), a do ANEL em volta (a armacao: o quadro de 14% x 22% menos o do meio)
  e o maximo do meio; o aceso, a chama baixa, o apagado e a lanterna do jogo, de dia e de noite;
- as fotos da mao dos roteiros topo-nether-e3-mao(-shader): a luma media do CHAO (o recorte de baixo: 40% a 90% da altura, 20% a 80% da
  largura), com cada coisa na mao (nada, a tocha, o aceso, o apagado, o aceso na secundaria).

    python lab/mede_lampiao.py <pasta das fotos> [prefixo ...]     (o prefixo: e3 ou e3s; sem ele, os dois)
escreve <pasta>/mede_lampiao.json (junta: o prefixo medido substitui o seu, os outros ficam) e imprime a tabela.
"""
import json
import os
import sys

from PIL import Image


def luma_media(img, caixa):
    """A luma media (Rec. 709, 0 a 255) e a maxima de um recorte (x0, y0, x1, y1 em fracao da imagem)."""
    w, h = img.size
    x0, y0, x1, y1 = (int(caixa[0] * w), int(caixa[1] * h), int(caixa[2] * w), int(caixa[3] * h))
    rec = img.crop((x0, y0, x1, y1)).convert("RGB")
    soma = 0.0
    maior = 0.0
    n = 0
    dados = rec.tobytes()
    for r, g, b in zip(dados[0::3], dados[1::3], dados[2::3]):
        v = 0.2126 * r + 0.7152 * g + 0.0722 * b
        soma += v
        maior = max(maior, v)
        n += 1
    return soma / max(1, n), maior, n


MEIO = (0.47, 0.45, 0.53, 0.55)
QUADRO = (0.43, 0.39, 0.57, 0.61)
CHAO = (0.20, 0.40, 0.80, 0.90)
COISAS_DA_MAO = ("vazia", "tocha", "aceso", "apagado", "secundaria", "vazia_fim")


def anel(img):
    """A luma media do quadro em volta do meio (o quadro menos o meio), pela diferenca das somas."""
    mq, _, nq = luma_media(img, QUADRO)
    mm, _, nm = luma_media(img, MEIO)
    return (mq * nq - mm * nm) / max(1, nq - nm)


def medir(pasta, prefixos):
    saida = {}
    for pre in prefixos:
        perto = {}
        for hora in ("dia", "noite"):
            for coisa in ("lanterna", "aceso", "baixa", "apagado"):
                arq = os.path.join(pasta, f"{pre}_{hora}_perto_{coisa}.png")
                if not os.path.isfile(arq):
                    continue
                img = Image.open(arq)
                m, mx, _ = luma_media(img, MEIO)
                perto[f"{hora}_{coisa}"] = {"meio": round(m, 1), "meio_max": round(mx, 1), "anel": round(anel(img), 1)}
        mao = {}
        for coisa in COISAS_DA_MAO:
            arq = os.path.join(pasta, f"{pre}_mao_{coisa}.png")
            if not os.path.isfile(arq):
                continue
            m, mx, _ = luma_media(Image.open(arq), CHAO)
            mao[coisa] = {"chao": round(m, 2), "chao_max": round(mx, 1)}
        saida[pre] = {"perto": perto, "mao": mao}
    return saida


def main():
    if len(sys.argv) < 2:
        print(__doc__)
        sys.exit(1)
    pasta = sys.argv[1]
    prefixos = sys.argv[2:] or ["e3", "e3s"]
    o = medir(pasta, prefixos)
    destino = os.path.join(pasta, "mede_lampiao.json")
    # junta com o que ja estava (a revisao de 02/12/2026: a rodada so com o e3s apagava o e3 do arquivo); cada prefixo medido agora
    # substitui o seu, os outros ficam
    tudo = {}
    if os.path.isfile(destino):
        try:
            with open(destino, encoding="utf-8") as f:
                tudo = json.load(f)
        except (OSError, ValueError):
            tudo = {}
    tudo.update(o)
    with open(destino, "w", encoding="utf-8", newline="\n") as f:
        json.dump(tudo, f, ensure_ascii=False, indent=2)
    for pre, d in o.items():
        print(f"== {pre}")
        for k, v in d["perto"].items():
            print(f"  perto {k:18s} meio {v['meio']:6.1f}  max {v['meio_max']:6.1f}  anel {v['anel']:6.1f}")
        for k, v in d["mao"].items():
            print(f"  mao   {k:18s} chao {v['chao']:7.2f}  max {v['chao_max']:6.1f}")
    print("gravado:", destino)


if __name__ == "__main__":
    main()
