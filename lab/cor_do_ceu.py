# -*- coding: utf-8 -*-
"""A COR DO CEU NA FOTO (o Topo do Nether, etapa 1, 02/12/2026; docs/design/estudos/topo-do-nether/01-etapa1-especificacao.md, 7.3).

O dono e' daltonico: as cores se conferem por NUMERO, nunca a olho. Este script le uma foto do jogo (o passo "foto" do roteiro) e:
- tira a media RGB da faixa de cima (os 15% de cima: so' o ceu, com a camera olhando acima do horizonte) e confere a regra do bioma
  (a secao 2.1): vermelho (R >= 1,6 G e R >= 1,6 B), amarelado (0,75 R <= G <= 0,95 R e B <= 0,5 G) ou roxo (R e B >= 1,6 G,
  0,8 <= B/R <= 1,25);
- mede o DISCO (o sol ou a lua): o pixel mais claro da faixa contra a media da faixa, em luma (0,3 R + 0,59 G + 0,11 B), depois de um
  filtro de mediana 11 x 11, que apaga os pontos de ate' ~5 pixels (as cinzas no ar, as particulas) e deixa o disco (o sol, a lua: dezenas
  de pixels). Sem disco, o mais claro fica a no maximo 10 acima da media (hoje, o sol passa de 200). A coluna "pontos" e' o mesmo sem o
  filtro (as particulas contam);
- com --faixa A-B (em % da altura), mede outra faixa (o horizonte com o terreno: 70-90);
- com --disco A-B, mede o disco noutra faixa que a da cor; --disco auto escolhe pelo nome da foto: *_alto -> 0-100 (a foto inteira:
  com o shader de antes, olhando para o alto, a lua das 18.000 cai perto da base da foto, em y ~450 de 480, e o sol em y ~436, fora
  dos 15% de cima; a revisao de 02/12/2026), *_oeste -> 0-50 (o ceu acima do horizonte), o resto -> a faixa da cor. Na foto inteira,
  uma particula quadrada perto da camera (~9 x 9 px, +15 a +28 de luma) passa pela mediana; o disco de verdade passa de +60;
- com --contra OUTRA.png, compara a media da mesma faixa nas duas fotos (o shader contra o Minimo: +-8 por canal);
- com --luma, so' a luma media da foto inteira (a rua).

Uso (o Pillow):
  python lab/cor_do_ceu.py FOTO [FOTO...] [--regra vermelho|amarelado|roxo|auto] [--faixa 0-15] [--disco A-B|auto] [--contra OUTRA.png] [--luma]
O --regra auto tira o bioma do nome da foto (e1_ermo_de_pedra_*, e1_deserto_queimado_*, e1_terras_vulcanicas_*). Sai com 1 se alguma
regra pedida falha.
"""
import os
import sys

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

from PIL import Image, ImageFilter

REGRA_DO_BIOMA = {"ermo_de_pedra": "vermelho", "leito_seco": "vermelho", "floresta_morta": "vermelho",
                  "deserto_queimado": "amarelado", "terras_vulcanicas": "roxo"}
DISCO_MAXIMO = 10.0     # o pixel mais claro da faixa do ceu, acima da media, em luma
TOLERANCIA_SHADER = 8.0  # por canal, o shader contra o Minimo


def luma(r, g, b):
    return 0.3 * r + 0.59 * g + 0.11 * b


def regra(nome, r, g, b):
    if nome == "vermelho":
        return r >= 1.6 * g and r >= 1.6 * b
    if nome == "amarelado":
        return 0.75 * r <= g <= 0.95 * r and b <= 0.5 * g
    if nome == "roxo":
        return r >= 1.6 * g and b >= 1.6 * g and r > 0 and 0.8 <= b / r <= 1.25
    raise ValueError(nome)


def regra_do_nome(caminho):
    base = os.path.basename(caminho)
    for bioma, r in REGRA_DO_BIOMA.items():
        if bioma in base:
            return r
    return None


def faixa(img, de, ate):
    """A media RGB, o pixel mais claro (em luma) e a luma media da faixa de DE% a ATE% da altura."""
    w, h = img.size
    y0, y1 = int(h * de / 100.0), max(int(h * ate / 100.0), int(h * de / 100.0) + 1)
    recorte = img.crop((0, y0, w, y1))
    px = list(recorte.getdata())
    n = len(px)
    r = sum(p[0] for p in px) / n
    g = sum(p[1] for p in px) / n
    b = sum(p[2] for p in px) / n
    filtrado = list(recorte.filter(ImageFilter.MedianFilter(11)).getdata())
    maior = max(luma(*p[:3]) for p in filtrado)
    pontos = max(luma(*p[:3]) for p in px)
    return (r, g, b), maior, luma(r, g, b), pontos


def disco_da_foto(caminho, pedido, faixa_da_cor):
    """A faixa onde se mede o disco: a pedida, ou pelo nome da foto com 'auto' (*_alto: a foto inteira; *_oeste: a metade de cima)."""
    if not pedido:
        return faixa_da_cor
    if pedido != "auto":
        return pedido
    base = os.path.splitext(os.path.basename(caminho))[0]
    if base.endswith("_alto"):
        return "0-100"
    if base.endswith("_oeste"):
        return "0-50"
    return faixa_da_cor


def main(argv):
    fotos, opc = [], {"regra": None, "faixa": "0-15", "disco": None, "contra": None, "luma": False}
    i = 0
    while i < len(argv):
        a = argv[i]
        if a in ("--regra", "--faixa", "--disco", "--contra"):
            opc[a[2:]] = argv[i + 1]
            i += 2
            continue
        if a == "--luma":
            opc["luma"] = True
        else:
            fotos.append(a)
        i += 1
    if not fotos:
        print(__doc__)
        return 2
    de, ate = (float(x) for x in opc["faixa"].split("-"))
    falhou = False
    for f in fotos:
        img = Image.open(f).convert("RGB")
        if opc["luma"]:
            (r, g, b), _, l, _ = faixa(img, 0, 100)
            print(f"{os.path.basename(f)}\tluma_media={l:.2f}\trgb=({r:.1f}, {g:.1f}, {b:.1f})")
            continue
        (r, g, b), maior, l, pontos = faixa(img, de, ate)
        faixa_disco = disco_da_foto(f, opc["disco"], opc["faixa"])
        l_disco = l
        if faixa_disco != opc["faixa"]:
            dd, da = (float(x) for x in faixa_disco.split("-"))
            _, maior, l_disco, _ = faixa(img, dd, da)
        linha = (f"{os.path.basename(f)}\tfaixa={opc['faixa']}%\trgb=({r:.1f}, {g:.1f}, {b:.1f})\tR/G={r / max(g, 1e-9):.2f}"
                 f"\tR/B={r / max(b, 1e-9):.2f}\tB/G={b / max(g, 1e-9):.2f}\tluma={l:.1f}\tmais_claro={maior:.1f}"
                 f"\tdisco={'SIM' if maior - l_disco > DISCO_MAXIMO else 'nao'}({maior - l_disco:+.1f}; faixa {faixa_disco}%)")
        nome = opc["regra"]
        if nome == "auto":
            nome = regra_do_nome(f)
        if nome:
            ok = regra(nome, r, g, b)
            linha += f"\t{nome}={'passa' if ok else 'FALHA'}"
            falhou |= not ok
        if opc["contra"]:
            (r2, g2, b2), _, _, _ = faixa(Image.open(opc["contra"]).convert("RGB"), de, ate)
            d = (r - r2, g - g2, b - b2)
            ok = all(abs(x) <= TOLERANCIA_SHADER for x in d)
            linha += f"\tcontra={os.path.basename(opc['contra'])} d=({d[0]:+.1f}, {d[1]:+.1f}, {d[2]:+.1f}) {'passa' if ok else 'FALHA'}"
            falhou |= not ok
        print(linha)
    return 1 if falhou else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
