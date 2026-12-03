# -*- coding: utf-8 -*-
"""As provas das cores do lampiao do lab/gera_tochas.py (o Topo do Nether, etapa 3, 02/12/2026; a especificacao,
docs/design/estudos/topo-do-nether/03-etapa3-especificacao.md, 2.3): o dono e' daltonico, entao NADA se confere a olho. Os 3 estados se
distinguem pela LUMA (Rec. 709) e pela quantidade de pixels, nunca pelo matiz:
- o aceso: pelo menos 4 px de chama com luma >= 230;
- a chama baixa: 0 px >= 230 e de 2 a 3 px entre 120 e 200;
- o apagado: 0 px >= 120 na regiao da chama;
- os mesmos 3 limites nos icones dos itens (o aceso e o apagado);
- a armacao (o ferro, a ferrugem, a fuligem) com luma <= 90;
- nenhum modelo do lampiao com o pai block/template_* (nada da Mojang: a regra arte-texturas-e-modelos).
Le as imagens que o gerador ESCREVEU (os arquivos do mod) e confere que sao as mesmas que ele desenha agora.

    python -m pytest lab/test_gera_tochas.py -q -p no:cacheprovider
"""
import json
import os
import sys

from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gera_tochas as gt  # noqa: E402

TEXTURAS = os.path.join(gt.ASSETS, "textures")


def ler(sub, nome):
    return Image.open(os.path.join(TEXTURAS, sub, nome + ".png")).convert("RGBA")


def lumas(img, regiao):
    x0, y0, x1, y1 = regiao
    out = []
    for y in range(y0, y1):
        for x in range(x0, x1):
            r, g, b, a = img.getpixel((x, y))
            if a > 0:
                out.append(gt.luma((r, g, b)))
    return out


def conferir_estado(ls, estado):
    altos = sum(1 for v in ls if v >= 230)
    medios = sum(1 for v in ls if 120 <= v <= 200)
    acima_120 = sum(1 for v in ls if v >= 120)
    if estado == "aceso":
        assert altos >= 4, f"o aceso tem {altos} px de chama com luma >= 230 (pede 4)"
    elif estado == "baixa":
        assert altos == 0, f"a chama baixa tem {altos} px >= 230"
        assert 2 <= medios <= 3, f"a chama baixa tem {medios} px entre 120 e 200 (pede 2 a 3)"
    else:
        assert acima_120 == 0, f"o apagado tem {acima_120} px >= 120 na regiao da chama"


def test_os_arquivos_sao_os_do_gerador():
    for estado, nome in gt.ESTADOS_DO_LAMPIAO.items():
        assert ler("block", nome).tobytes() == gt.lampiao_bloco(estado).tobytes(), nome
    for estado in ("aceso", "apagado"):
        nome = "lampiao" if estado == "aceso" else "lampiao_apagado"
        assert ler("item", nome).tobytes() == gt.lampiao_icone(estado).tobytes(), nome


def test_os_tres_estados_pela_luma_no_bloco():
    for estado, nome in gt.ESTADOS_DO_LAMPIAO.items():
        conferir_estado(lumas(ler("block", nome), gt.R_CHAMA), estado)


def test_os_estados_pela_luma_nos_icones():
    conferir_estado(lumas(ler("item", "lampiao"), gt.I_CHAMA), "aceso")
    conferir_estado(lumas(ler("item", "lampiao_apagado"), gt.I_CHAMA), "apagado")
    # a chama baixa tambem no icone (o desenho existe; o item da chama baixa nao: o bloco baixo da' o item aceso)
    conferir_estado(lumas(gt.lampiao_icone("baixa"), gt.I_CHAMA), "baixa")


def test_a_armacao_e_escura():
    for nome in gt.ESTADOS_DO_LAMPIAO.values():
        img = ler("block", nome)
        for regiao in (gt.R_FERRO, gt.R_VIDRO):
            ls = lumas(img, regiao)
            assert ls and max(ls) <= 90, f"{nome}: a armacao com luma {max(ls):.0f} (pede <= 90)"
    for cor in (gt.L_FERRO, gt.L_FERRO_LUZ, gt.L_FERRUGEM, gt.L_FULIGEM, gt.L_PAVIO):
        assert gt.luma(cor) <= 90, cor


def test_o_vidro_e_transparente_fora_dos_riscos():
    img = ler("block", "lampiao")
    x0, y0, x1, y1 = gt.R_VIDRO
    total = (x1 - x0) * (y1 - y0)
    opacos = len(lumas(img, gt.R_VIDRO))
    assert opacos < total * 0.6, f"o vidro tem {opacos} de {total} px opacos"


def test_nenhum_modelo_com_pai_da_mojang():
    pasta = os.path.join(gt.ASSETS, "models", "block")
    for nome in gt.MODELOS_DO_LAMPIAO:
        with open(os.path.join(pasta, nome + ".json"), encoding="utf-8") as f:
            m = json.load(f)
        pai = m.get("parent", "")
        assert not pai.split(":")[-1].startswith("block/template_"), f"{nome}: o pai {pai}"
        assert m.get("elements"), f"{nome}: sem elementos proprios"
