# -*- coding: utf-8 -*-
"""O TRAILER 3, as locações e a importação (22/10/2026, o lote 1 da produção; o roteiro: docs/video/trailer-03-fora-das-cidades.md; o
diário da produção: C:\\Users\\pedro\\.devilsden-build-video\\video\\trailer-03\\producao.md; o molde: lab/video/trailer02.py).

    python lab/video/trailer03.py achar LOCACAO NOME [NOME ...]   # os blocos (o nome sem o mod, por pedaço) na área da locação
    python lab/video/trailer03.py fatia LOCACAO X0 Z0 X1 Z1 Y [Y ...]   # o mapa de texto de cada altura (uma letra por bloco; a legenda no fim)
    python lab/video/trailer03.py importar [LOCACAO ...]          # o locacoes.json, os pedidos do --separar e o importador em cada área
    python lab/video/trailer03.py fotos                           # a folha das fotos das rodadas de locação (fotos_folha.png)

O mundo é o video_t2 (a semente 20261003, o código do ae607b95), o mesmo do Trailer 2, das rodadas lab/video/trailer03_locacoes.txt,
_b.txt e _c.txt (22/10/2026). As posições são do JOGO (x, y, z; y = os pés, como o log da rodada escreve "câmera de NOME em (x, y, z),
yaw, pitch"). Cada LOCAÇÃO é uma área importada (lab/video/mundo.py) em <trailer-03>\\mundo\\LOCACAO, com os planos do roteiro dela.
Nada é apagado do mundo: o que se mexe só no vídeo (as portas, os móveis do corredor) sai como objeto à parte pelo --separar.
"""
import json
import math
import os
import subprocess
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
VIDEO = r"C:\Users\pedro\.devilsden-build-video\video"
PASTA = os.path.join(VIDEO, "trailer-03")
MUNDO = "video_t2"
SAVES = os.path.join(os.path.expanduser("~"), ".devilsden-build-video", "run", "saves")
FOTOS_DO_JOGO = os.path.join(os.path.expanduser("~"), ".devilsden-build-video", "run", "screenshots")
PYTHON = r"C:\Users\pedro\AppData\Local\Programs\Python\Python314\python.exe"

# ------------------------------------------------------------------------------------------- o que as rodadas acharam (22/10/2026)
# o log do jogo (rodada-20261022-203636.log e as seguintes, em .devilsden-build-video) e o roteiro.log (as câmeras)
FOTOS = {   # a câmera de cada foto: (x, y, z) dos pés, yaw, pitch (yaw 0 olha para o sul, +z; 90 para o oeste)
    "t3_posto_fora": ((-2263, 73, -4915), 0, 8), "t3_posto_quina": ((-2245, 74, -4913), 42, 12),
    "t3_posto_loja": ((-2263, 71, -4893), 0, 5), "t3_posto_oficina": ((-1788, 71, -8663), -135, 12),
    "t3_linha_de_alta_tensao": ((-1313, 84, -3793), 68, 7), "t3_torre_de_alta_tensao": ((-1335, 82, -3767), 113, 9),
    "t3_aterro": ((-2547, 104, -9056), -45, 18), "t3_aterro_frente": ((-2494, 83, -9002), 0, 16),
    "t3_mineradora_cava": ((4749, 87, -6033), 135, 28), "t3_mineradora_beira": ((4707, 60, -6063), -180, 21),
    "t3_aviao_ermo": ((6160, 103, -5776), -90, 12), "t3_aviao_ermo_lado": ((6185, 98, -5756), -135, 9),
    "t3_aeroporto_torre": ((7424, 73, 3662), -135, 11), "t3_aeroporto_hangar": ((7436, 75, 3565), -90, 15),
    "t3_aeroporto_pista": ((7542, 81, 3462), -180, 17), "t3_aeroporto_hangar_dentro": ((7551, 69, 3544), 69, 12),
    "t3_presidio_cidade": ((-2514, 91, -8899), -8, 8), "t3_presidio_celas": ((-2482, 67, -8802), -177, 12),
    "t3_base_portaria": ((-3334, 79, -4589), 90, 8), "t3_base_torre": ((-3410, 78, -4634), 45, 11),
    "t3_base_paiol": ((-3387, 76, -4578), 90, 35),
}

# as áreas a importar (x0, z0, x1, z1; o y0 quando precisa), o centro da cena e os planos do roteiro de cada uma
LOCACOES = {
    # o posto 0 da metrópole do centro (o lote da loja (-2272, -4901) a (-2254, -4886), a fachada para o norte; o pátio, a cobertura e
    # as ilhas das bombas na frente): os planos 8 a 11
    "posto": dict(area=(-2305, -4940, -2220, -4855), centro=(-2263, 72, -4900), planos=[8, 9, 10, 11],
                  fotos=["t3_posto_fora", "t3_posto_quina", "t3_posto_loja"]),
    # o outro posto, com a OFICINA aberta (a bancada, as prateleiras, os pneus, o macaco, o carrinho de ferramentas), a 3,8 km
    "posto_oficina": dict(area=(-1830, -8700, -1750, -8620), centro=(-1790, 71, -8660), planos=[9],
                          fotos=["t3_posto_oficina"]),
    # a linha de alta tensão do ermo (12 torres, 2.454 m; a 7ª, de 33 de altura, em (-1354, 80, -3775)): o plano 1
    "linha": dict(area=(-1475, -3895, -1235, -3655), centro=(-1354, 80, -3775), planos=[1, 35, 36],  # o 35 e o 36 (o ermo escuro da fuga): a sugestão
                  fotos=["t3_linha_de_alta_tensao", "t3_torre_de_alta_tensao"]),
    # o aterro sanitário da metrópole de (-2385, -8151) (o núcleo (-2602, -9079) a (-2379, -8920), 2 níveis, o topo em 79): o plano 2
    "aterro": dict(area=(-2615, -9095, -2365, -8905), centro=(-2490, 75, -9000), planos=[2], fotos=["t3_aterro", "t3_aterro_frente"]),
    # a mineradora pequena da metrópole de (4295, -5063) (o núcleo (4643, -6124) a (4770, -5961), a cava de granito, o fundo em 56): o 3
    "mineradora": dict(area=(4630, -6140, 4785, -5945), centro=(4707, 62, -6043), planos=[3],
                       fotos=["t3_mineradora_cava", "t3_mineradora_beira"]),
    # a queda do ermo (o jato médio com a cauda de pé, o caminho de 21, a ferrugem 4; o chão em 93): o plano 4
    "aviao": dict(area=(6125, -5856, 6285, -5696), centro=(6205, 93, -5776), planos=[4], fotos=["t3_aviao_ermo", "t3_aviao_ermo_lado"]),
    # o aeroporto internacional de (7542, 3417) (H 68, a pista de 864 de leste a oeste, 10/28; a torre (7446, 3641), o hangar
    # (7502, 3543) a (7561, 3582) com o avião dentro): os planos 5, 14 e 15
    "aeroporto": dict(area=(7380, 3380, 7640, 3680), centro=(7480, 68, 3560), planos=[5, 14, 15],
                      fotos=["t3_aeroporto_torre", "t3_aeroporto_hangar_dentro", "t3_aeroporto_pista"]),
    # o presídio da metrópole de (-2385, -8151) (o lote (-2520, -8839) a (-2465, -8749), 3 andares, o corredor das celas): os planos 6 e 19
    "presidio": dict(area=(-2545, -8865, -2440, -8725), centro=(-2492, 66, -8795), planos=[6, 19],
                     fotos=["t3_presidio_cidade", "t3_presidio_celas"]),
    # a base (posto) da metrópole do centro (a portaria (-3360, 76, -4588), a torre (-3422, 75, -4621), o paiol (-3390, 75, -4578)):
    # os planos 7 e 18
    "base": dict(area=(-3450, -4660, -3325, -4555), centro=(-3390, 75, -4600), planos=[7, 18],
                 fotos=["t3_base_portaria", "t3_base_torre", "t3_base_paiol"]),
    # o distrito industrial da metrópole de (-2385, -8151) (o núcleo (-2871, -8788) a (-2700, -8588), 4 plantas, H 62): os planos 16 e 17
    "industria": dict(area=(-2885, -8800, -2690, -8575), centro=(-2785, 62, -8690), planos=[16, 17], fotos=[]),
}

LOCACOES["escritorio"] = dict(
    # O PRÉDIO DE ESCRITÓRIOS dos atos 2 e 3 (a escolha de 22/10/2026, pelos dados do mundo): a TORRE de 33 x 14 da metrópole do centro, o
    # lote (-2762, -4615) a (-2729, -4601), 19 andares de escritório (o piso de cada um em y 65, 69, 73... até 137; o estado 0,15), o
    # "escritorio 1" da rodada. Em cada andar: o NÚCLEO no meio (as paredes em z -4611, de x -2753 a -2748) com a escada de concreto (o
    # degrau de y 65 em (-2748, 65, -4610), o de y 69 em (-2750, 69, -4609)), os pilares a cada 4, a pele de vidro em volta (z -4615 e
    # -4601) e a FAIXA NORTE, entre o vidro e o núcleo (z -4614 a -4612, x -2761 a -2734): o corredor comprido, de 3 de largura e ~28 de
    # comprimento, com as mesas, as cadeiras giratórias, os arquivos de aço e as copiadoras no caminho; nas pontas ele vira a esquina para
    # as faixas do lado. Nenhuma porta (nem de aço) em nenhum andar das 3 torres olhadas: o vão do núcleo é a porta da fogueira e a da
    # escada; a folha de madeira (a que range) e a de aço se modelam nos lotes 2 e 4 (a de aço com a textura porta_de_aco do jogo). O
    # térreo (y 65) abre para a rua da metrópole pelo saguão de vidro: o "ermo" da saída é a rua escura, ou o corte vai para o ermo do
    # posto ou da linha. Os móveis do 2º andar (y 69) saem como objetos à parte (o --separar), para a física do corredor.
    area=(-2790, -4640, -2705, -4575), y1=145, centro=(-2748, 65, -4608), planos=[20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34],
    fotos=["t3_escritorio_1"],
    pontos={"escada_y65": [-2748, 65, -4610], "escada_y69": [-2750, 69, -4609], "corredor_norte_y69": [[-2761, 69, -4614], [-2734, 69, -4612]],
            "nucleo": [[-2753, -4611], [-2748, -4606]]})
FOTOS["t3_escritorio_1"] = ((-2734, 65, -4614), 72, 12)
FOTOS.update({
    "t3_ferrovia_conteineres": ((-2924, 72, -8115), -135, 18), "t3_industria_de_cima": ((-2785, 154, -8688), 270, 90),
    "t3_industria_silos": ((-10071, 67, 4369), -90, 8), "t3c_industria_tanques": ((-2782, 71, -8639), 0, 9),
    "t3c_industria_patio": ((-2760, 70, -8717), 135, 14), "t3c_presidio_quina": ((-2433, 74, -8703), 146, 4),
    "t3c_presidio_acesso": ((-2607, 68, -8622), -144, 0), "t3c_base1_cima": ((-1680, 159, -8380), 90, 90),
    "t3c_base_garagem": ((13440, 71, -925), 0, 32),
})
LOCACOES["presidio"]["fotos"] = ["t3c_presidio_quina", "t3_presidio_cidade", "t3_presidio_celas", "t3c_presidio_acesso"]
LOCACOES["industria"]["fotos"] = ["t3c_industria_tanques", "t3c_industria_patio", "t3_industria_de_cima"]
LOCACOES["industria"]["notas"] = ("o distrito de 4 plantas (a química com 6 tanques e 4 torres, a subestação, a metalúrgica com o pátio de sucata, "
                                  "o armazém) NÃO tem silos: os tanques da química (-2781, 68, -8617) fazem os silos vistos de baixo, ou a "
                                  "industria_silos (a 15 km); a sala de controle não foi achada pelo /dd decoracao ir escritorio_da_industria "
                                  "(nenhuma a até 8.000 blocos dos dois distritos)")
LOCACOES["ferrovia"] = dict(
    # o terminal de carga da metrópole de (-2385, -8151): a pilha de 3 contêineres em (-2914, 69, -8124), o galpão, os trilhos. O trem
    # DESCARRILADO e a sanfona não foram achados a até 6.000 blocos de nenhuma das metrópoles das rodadas (ver a parte 4): os planos 12 e 13
    area=(-3004, -8214, -2824, -8034), centro=(-2914, 69, -8124), planos=[12, 13], fotos=["t3_ferrovia_conteineres"])
LOCACOES["industria_silos"] = dict(
    # os silos de cimento do distrito da metrópole de (-9339, 4539) (5 x 2 de raio 3 e 23 de altura, um rachado; a torre de 33, o forno
    # deitado), a 15 km: a alternativa para "os silos vistos de baixo" do plano 16
    area=(-10100, 4310, -9990, 4430), centro=(-10045, 64, 4369), planos=[16], fotos=["t3_industria_silos"])

# os pedidos do --separar (lab/video/mundo.py): o que se mexe só no vídeo, achado nos dados do mundo na hora de importar (o "achar")
REGRAS_DE_SEPARAR = {
    # os móveis do corredor do 2º andar da torre (a física da fuga: os planos 27 e 28)
    "escritorio": dict(nomes=["mesa_de_escritorio", "mesa_de_baia", "cadeira_giratoria", "cadeira_de_diretor", "arquivo_de_aco", "copiadora"],
                       y0=69, y1=69),
    # as portas de cela do corredor do pavilhão (a que se mexe sozinha: o plano 19)
    "presidio": dict(nomes=["porta_de_cela"], y0=60, y1=80),
    # (23/10/2026, o lote 3a) os 2 armários de aço da loja do posto: o pé de cabra força a porta do _1 (o inteiro, em (-2259, 70,
    # -4894)) no plano 9; a cena separa a folha da porta da malha dele e abre o miolo
    "posto": dict(nomes=["armario_de_aco"], y0=70, y1=70),
}
# (23/10/2026, o lote 3a) a 6ª torre da linha (a ponta em (-1437, 96, -3989), a 228 m da 7ª, para o norte-noroeste): a faixa que emenda
# no norte da área "linha", para o plano 1 ter duas torres e os cabos entre elas (a 8ª fica em (-1275, 104, -3575), fora das duas)
LOCACOES["linha_norte"] = dict(area=(-1475, -4015, -1385, -3895), centro=(-1430, 80, -3955), planos=[1], fotos=[])
SEPARAR = {}

# o que os planos usam e só se acha nos dados (a posição vai para o "pontos" do locacoes.json): a sala de controle da indústria (os
# painéis, os quadros elétricos), os móveis da loja do posto, o armário de armas e as caixas do paiol, as celas do presídio
PONTOS_DOS_DADOS = {
    "industria": ["painel", "quadro_eletrico", "bancada"],
    "posto": ["armario", "prateleira", "balcao", "geladeira", "bomba"],
    "posto_oficina": ["armario", "bancada", "prateleira", "carrinho", "macaco", "bomba"],
    "base": ["armario", "caixa", "engradado", "tambor"],
    "presidio": ["porta_de_cela", "grade_de_cela", "beliche", "concertina", "holofote"],
    "aeroporto": ["escada", "console"],
}


def pedidos_de_separar(loc):
    """Os blocos da regra da locação, um objeto à parte por bloco (o rótulo é o tipo e o número)."""
    r = REGRAS_DE_SEPARAR.get(loc)
    if not r:
        return []
    out, conta = [], {}
    for x, y, z, e in sorted(achar(loc, r["nomes"], y0=r["y0"], y1=r["y1"])):
        tipo = e.split("[")[0].split(":")[-1]
        conta[tipo] = conta.get(tipo, 0) + 1
        out.append({"rotulo": f"{tipo}_{conta[tipo]}", "bloco": [x, y, z], "estado": e})
    return out

TEMPOS = {   # o roteiro, a seção 5: (começo, fim) em segundos do trailer
    1: (0.0, 2.03), 2: (2.03, 3.74), 3: (3.74, 5.46), 4: (5.46, 7.17), 5: (7.17, 8.88), 6: (8.88, 10.60), 7: (10.60, 12.31),
    8: (12.31, 13.17), 9: (13.17, 15.05), 10: (15.05, 15.75), 11: (15.75, 16.59), 12: (16.59, 18.90), 13: (18.90, 19.74),
    14: (19.74, 22.0), 15: (22.0, 22.6), 16: (22.6, 26.7), 17: (26.7, 27.65), 18: (27.65, 30.31), 19: (30.31, 33.74),
    20: (33.74, 37.17), 21: (37.17, 41.6), 22: (41.6, 44.1), 23: (44.1, 48.6), 24: (48.6, 49.6), 25: (49.6, 51.17),
    26: (51.17, 54.6), 27: (54.6, 58.02), 28: (58.02, 59.45), 29: (59.45, 59.7), 30: (59.7, 62.6), 31: (62.6, 64.66),
    32: (64.66, 65.9), 33: (65.9, 67.02), 34: (67.02, 69.3), 35: (69.3, 71.2), 36: (71.2, 71.74),
}


def achar(loc, nomes, y0=-64, y1=320, area=None):
    """Os blocos cujo nome (sem o mod) contém um dos pedaços pedidos, na área da locação, lidos do mundo salvo (sem o jogo):
    [(x, y, z, estado), ...]."""
    sys.path.insert(0, AQUI)
    import nbt
    import numpy as np
    m = nbt.Mundo(os.path.join(SAVES, MUNDO))
    x0, z0, x1, z1 = area or LOCACOES[loc]["area"]
    out = []
    for cx in range(x0 >> 4, ((x1 - 1) >> 4) + 1):
        for cz in range(z0 >> 4, ((z1 - 1) >> 4) + 1):
            c = m.chunk(cx, cz)
            for sec in (c or {}).get("sections", []):
                bs = sec.get("block_states")
                if not bs or sec["Y"] * 16 + 15 < y0 or sec["Y"] * 16 > y1:
                    continue
                estados = [nbt.nome_do_estado(e) for e in bs["palette"]]
                ids = [i for i, e in enumerate(estados) if any(n in e.split("[")[0].split(":")[-1] for n in nomes)]
                if not ids:
                    continue
                g = nbt.indices_da_secao(bs).reshape(16, 16, 16)
                for i in ids:
                    for yy, zz, xx in zip(*np.nonzero(g == i)):
                        x, y, z = cx * 16 + int(xx), sec["Y"] * 16 + int(yy), cz * 16 + int(zz)
                        if x0 <= x < x1 and z0 <= z < z1 and y0 <= y <= y1:
                            out.append((x, y, z, estados[i]))
    return out


def locacoes_json():
    """O locacoes.json: por plano, o mundo, a locação, a área, o centro, os segundos e a câmera da foto de referência."""
    saida = {"mundo": MUNDO, "semente": 20261003, "codigo": "ae607b95", "rodadas": ["lab/video/trailer03_locacoes.txt",
             "lab/video/trailer03_locacoes_b.txt", "lab/video/trailer03_locacoes_c.txt"], "fotos": os.path.join(PASTA, "fotos"),
             "locacoes": {}, "planos": {}}
    for loc, a in LOCACOES.items():
        saida["locacoes"][loc] = {"area": list(a["area"]), "y0": a.get("y0"), "centro": list(a["centro"]), "planos": a["planos"],
                                  "pasta": os.path.join(PASTA, "mundo", loc), "notas": a.get("notas", ""),
                                  "pontos": a.get("pontos", {}),
                                  "fotos": {f: {"pos": list(FOTOS[f][0]), "yaw": FOTOS[f][1], "pitch": FOTOS[f][2]} for f in a["fotos"]
                                            if f in FOTOS}}
        for n in a["planos"]:
            p = saida["planos"].setdefault(str(n), {"segundos": list(TEMPOS[n]), "locacoes": []})
            p["locacoes"].append(loc)
            if a["fotos"] and a["fotos"][0] in FOTOS and "camera_da_foto" not in p:
                f = a["fotos"][0]
                p["camera_da_foto"] = {"foto": f + ".png", "pos": list(FOTOS[f][0]), "yaw": FOTOS[f][1], "pitch": FOTOS[f][2]}
    saida["separar"] = SEPARAR
    os.makedirs(PASTA, exist_ok=True)
    with open(os.path.join(PASTA, "locacoes.json"), "w", encoding="utf-8") as f:
        json.dump(saida, f, ensure_ascii=False, indent=1)
    return saida


def importar(locs):
    """O importador em cada área, com o --separar do que se mexe; a malha vai para <trailer-03>\\mundo\\LOCACAO (os veículos com as
    fichas do mundo: o avião, os carros e os trens)."""
    for loc in locs:
        if loc in REGRAS_DE_SEPARAR:
            SEPARAR[loc] = pedidos_de_separar(loc)
            print(loc, "separar:", len(SEPARAR[loc]), "objetos", flush=True)
    locacoes_json()
    for loc in locs:
        a = LOCACOES[loc]
        x0, z0, x1, z1 = a["area"]
        saida = os.path.join(PASTA, "mundo", loc)
        os.makedirs(saida, exist_ok=True)
        cmd = [PYTHON, os.path.join(AQUI, "mundo.py"), MUNDO, str(x0), str(z0), str(x1), str(z1), "--nome", loc, "--saida", saida]
        if a.get("y0") is not None:
            cmd += ["--y0", str(a["y0"])]
        if a.get("y1") is not None:
            cmd += ["--y1", str(a["y1"])]
        if SEPARAR.get(loc):
            pedido = os.path.join(saida, "separar.json")
            with open(pedido, "w", encoding="utf-8") as f:
                json.dump(SEPARAR[loc], f, ensure_ascii=False, indent=1)
            cmd += ["--separar", pedido]
        print(">>", loc, flush=True)
        r = subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8", errors="replace")
        print("\n".join(l for l in (r.stdout + r.stderr).splitlines() if l.strip())[-1500:], flush=True)


def fotos():
    """As fotos das rodadas copiadas para <trailer-03>\\fotos e a folha delas (fotos_folha.png), na ordem das rodadas."""
    import shutil
    from PIL import Image, ImageDraw
    destino = os.path.join(PASTA, "fotos")
    os.makedirs(destino, exist_ok=True)
    lista = sorted((f for f in os.listdir(FOTOS_DO_JOGO) if f.startswith(("t3_", "t3c_")) and f.endswith(".png")),
                   key=lambda f: os.path.getmtime(os.path.join(FOTOS_DO_JOGO, f)))
    for f in lista:
        shutil.copy2(os.path.join(FOTOS_DO_JOGO, f), os.path.join(destino, f))
    w, h, cols = 384, 216, 5
    linhas = (len(lista) + cols - 1) // cols
    folha = Image.new("RGB", (cols * w, linhas * (h + 16)), (12, 12, 12))
    d = ImageDraw.Draw(folha)
    for i, f in enumerate(lista):
        x, y = (i % cols) * w, (i // cols) * (h + 16)
        folha.paste(Image.open(os.path.join(destino, f)).convert("RGB").resize((w, h)), (x, y + 16))
        d.text((x + 4, y + 2), f[:-4], fill=(255, 220, 0))
    folha.save(os.path.join(PASTA, "fotos_folha.png"))
    print("folha:", os.path.join(PASTA, "fotos_folha.png"), len(lista), "fotos")


# ======================================================================================== A CENA: as peças comuns (23/10/2026, o lote 3a)
# O que os lotes 2b e 2c acertaram na fogueira (lab/video/trailer03_fogueira.py), trazido para cá para todas as cenas do Trailer 3
# herdarem o mesmo visual: a NOITE (o céu quase preto com a faixa do horizonte um pouco mais clara e as nuvens; o luar frio e
# fraquíssimo; o chão longe que fecha o horizonte), a LANTERNA (o núcleo e o espalhado, presos à câmera ou à mão), a POEIRA presa à
# câmera e os CISCOS no feixe, a VISÃO NOTURNA (a luz infravermelha larga presa à câmera; a criatura com dd_vn = 1 é o vazio), as
# CÂMERAS (a trilha, o foco, os marcadores) e o MOTOR (o EEVEE no máximo; o Cycles pelo processador). A fogueira continua com as
# cópias dela (a cena aprovada não muda). Tudo isto roda DENTRO do Blender (o bpy entra só quando a função é chamada).
BLENDER = r"C:\Program Files\Blender Foundation\Blender 5.2\blender.exe"
FPS = 24


def q(t):
    return int(round(t * FPS))


def quadros(n):
    """O primeiro e o último quadro do plano n (24 por segundo, os tempos do roteiro)."""
    a, c = TEMPOS[n]
    return q(a), q(c) - 1


def _bpy():
    import bpy
    return bpy


def para_blender(p, centro):
    """Um ponto do jogo (x, y, z) no Blender, com o 'centro' da cena na origem."""
    return (float(p[0] - centro[0]), float(-(p[2] - centro[2])), float(p[1] - centro[1]))


def suave(u):
    u = min(max(u, 0.0), 1.0)
    return u * u * (3 - 2 * u)


def curva(pts, f):
    """O valor no quadro f pela lista [(quadro, valor)], suave entre as chaves."""
    if f <= pts[0][0]:
        return pts[0][1]
    for (f0, v0), (f1, v1) in zip(pts, pts[1:]):
        if f0 <= f <= f1:
            return v0 + (v1 - v0) * (suave((f - f0) / (f1 - f0)) if f1 > f0 else 1.0)
    return pts[-1][1]


def ruido(f, semente, amp=1.0):
    """Um ruído suave de -1 a 1 (a soma de senos com fases da semente)."""
    t = f / FPS
    return amp * (0.5 * math.sin(2 * math.pi * 1.31 * t + semente) + 0.3 * math.sin(2 * math.pi * 3.07 * t + 2.3 * semente)
                  + 0.2 * math.sin(2 * math.pi * 6.71 * t + 1.7 * semente))


def chave_vis(ob, faixas, f_ini, f_fim):
    """O objeto (ou a luz) só aparece nas faixas [(a, b)] de quadros: as chaves nas viradas (o hide é constante)."""
    estado = None
    for f in range(f_ini, f_fim + 1):
        v = any(a <= f <= c for a, c in faixas)
        if v != estado:
            ob.hide_render = not v
            ob.keyframe_insert("hide_render", frame=f)
            estado = v


def curvas_de(ad):
    """As curvas da ação ligada (o Blender 5 guarda nas camadas e faixas)."""
    if not ad or not ad.action:
        return []
    try:
        return list(ad.action.fcurves)
    except AttributeError:
        out = []
        for layer in ad.action.layers:
            for strip in layer.strips:
                for bag in strip.channelbags:
                    out += list(bag.fcurves)
        return out


def interpolar(dono, tipo="LINEAR"):
    for fc in curvas_de(dono.animation_data):
        for kp in fc.keyframe_points:
            kp.interpolation = tipo


def no(nt, tipo, x, y, **kw):
    n = nt.nodes.new(tipo)
    n.location = (x, y)
    for k, v in kw.items():
        setattr(n, k, v)
    return n


def mat_novo(nome):
    bpy = _bpy()
    m = bpy.data.materials.get(nome) or bpy.data.materials.new(nome)
    m.use_nodes = True
    m.node_tree.nodes.clear()
    return m, m.node_tree


def mat_simples(nome, cor, asp=0.6, metal=0.0, emissao=None, forca=0.0, especular=0.5, relevo=0.0, escala_relevo=60.0):
    """O material de uma cor, com a aspereza e o metal; 'relevo' > 0 põe um ruído fino de relevo (o metal batido, o plástico)."""
    m, nt = mat_novo(nome)
    out = no(nt, "ShaderNodeOutputMaterial", 400, 0)
    bs = no(nt, "ShaderNodeBsdfPrincipled", 100, 0)
    bs.inputs["Base Color"].default_value = (*cor, 1)
    bs.inputs["Roughness"].default_value = asp
    bs.inputs["Metallic"].default_value = metal
    bs.inputs["Specular IOR Level"].default_value = especular
    if emissao:
        bs.inputs["Emission Color"].default_value = (*emissao, 1)
        bs.inputs["Emission Strength"].default_value = forca
    if relevo > 0:
        rz = no(nt, "ShaderNodeTexNoise", -400, -300)
        rz.inputs["Scale"].default_value = escala_relevo
        rz.inputs["Detail"].default_value = 6.0
        bump = no(nt, "ShaderNodeBump", -150, -300)
        bump.inputs["Strength"].default_value = relevo
        bump.inputs["Distance"].default_value = 0.002
        nt.links.new(rz.outputs["Fac"], bump.inputs["Height"])
        nt.links.new(bump.outputs["Normal"], bs.inputs["Normal"])
    nt.links.new(bs.outputs[0], out.inputs["Surface"])
    return m


def mat_poeira(nome, densidade, anis=0.55, cor=(0.80, 0.76, 0.70)):
    m, nt = mat_novo(nome)
    out = no(nt, "ShaderNodeOutputMaterial", 300, 0)
    vol = no(nt, "ShaderNodeVolumePrincipled", 0, 0)
    vol.inputs["Density"].default_value = densidade
    vol.inputs["Anisotropy"].default_value = anis
    vol.inputs["Color"].default_value = (*cor, 1)
    nt.links.new(vol.outputs[0], out.inputs["Volume"])
    return m


def imagem(nome, rgb, nao_cor=False):
    """A imagem de 8 bits (as linhas de cima para baixo); ⛑ o espaço de cor ANTES dos pixels (o aprendizado do soldado)."""
    import numpy as np
    bpy = _bpy()
    h, w = rgb.shape[:2]
    im = bpy.data.images.get(nome) or bpy.data.images.new(nome, w, h, alpha=True)
    im.colorspace_settings.name = "Non-Color" if nao_cor else "sRGB"
    if rgb.ndim == 2:
        rgb = np.repeat(rgb[..., None], 3, -1)
    rgba = np.concatenate([rgb[::-1].astype(np.float32) / 255.0, np.ones((h, w, 1), np.float32)], -1)
    im.pixels.foreach_set(rgba.reshape(-1))
    im.pack()
    return im


def caixa(nome, tam, col, mat=None, base=False):
    """Uma caixa (tam = x, y, z em metros), a origem no meio (ou na base); devolve o objeto."""
    bpy = _bpy()
    sx, sy, sz = (t / 2 for t in tam)
    z0, z1 = (0.0, 2 * sz) if base else (-sz, sz)
    v = [(-sx, -sy, z0), (sx, -sy, z0), (sx, sy, z0), (-sx, sy, z0), (-sx, -sy, z1), (sx, -sy, z1), (sx, sy, z1), (-sx, sy, z1)]
    f = [(0, 3, 2, 1), (4, 5, 6, 7), (0, 1, 5, 4), (1, 2, 6, 5), (2, 3, 7, 6), (3, 0, 4, 7)]
    me = bpy.data.meshes.new(nome)
    me.from_pydata(v, [], f)
    if mat:
        me.materials.append(mat)
    ob = bpy.data.objects.new(nome, me)
    col.objects.link(ob)
    return ob


def caixas(nome, lista, col, mat, mats=None):
    """Uma malha só com várias caixas [(centro, tam)] (ou [(centro, tam, índice do material)] com a lista 'mats')."""
    bpy = _bpy()
    vs, fs, idx = [], [], []
    for item in lista:
        (cx, cy, cz), (tx, ty, tz) = item[0], item[1]
        sx, sy, sz = tx / 2, ty / 2, tz / 2
        i = len(vs)
        vs += [(cx - sx, cy - sy, cz - sz), (cx + sx, cy - sy, cz - sz), (cx + sx, cy + sy, cz - sz), (cx - sx, cy + sy, cz - sz),
               (cx - sx, cy - sy, cz + sz), (cx + sx, cy - sy, cz + sz), (cx + sx, cy + sy, cz + sz), (cx - sx, cy + sy, cz + sz)]
        fs += [(i, i + 3, i + 2, i + 1), (i + 4, i + 5, i + 6, i + 7), (i, i + 1, i + 5, i + 4), (i + 1, i + 2, i + 6, i + 5),
               (i + 2, i + 3, i + 7, i + 6), (i + 3, i, i + 4, i + 7)]
        idx += [item[2] if len(item) > 2 else 0] * 6
    me = bpy.data.meshes.new(nome)
    me.from_pydata(vs, [], fs)
    for m in (mats or [mat]):
        me.materials.append(m)
    if mats:
        me.polygons.foreach_set("material_index", idx)
    ob = bpy.data.objects.new(nome, me)
    col.objects.link(ob)
    return ob


# ---------------------------------------------------------------------------------------------------------------- a harmonia da noite
# (24/10/2026, o lote 5b) A REGRA da noite do Trailer 3, medida nos quadros em RESOLUÇÃO CHEIA (o brilho em sRGB de 0 a 255; o "céu" é
# a média dos 12 % de cima do quadro; p50/p90/p99 são os percentis do brilho do quadro inteiro). O balanço de branco é UM SÓ em todas as
# cenas: o mesmo céu (noite(): o horizonte (0,028; 0,034; 0,048) e o zênite (0,004; 0,0055; 0,0095)), a mesma cor de luar (0,55; 0,65;
# 1,0), a mesma lanterna (1,0; 0,94; 0,84 no núcleo; 1,0; 0,91; 0,78 no espalhado), a mesma visão (o AgX "Medium High Contrast"). O que
# muda de plano a plano é a força da luz e a exposição, por esta tabela. A fogueira (20 a 25) fica com a dela (o visual aprovado: o
# fogo, a exposição 0,35 a 0,9 e o luar 0,045 pela janela). Nada aqui muda uma cena sozinho: os scripts das locações seguem os números
# (os comentários "⛑ (o lote 5b ...)" de cada um) e a fuga (lab/video/trailer03_fuga.py) pode segui-los também.
HARMONIA = {
    # as estruturas em silhueta (1 a 7): o céu ~31 no alto (medido: 31,0 a 32,8), a faixa do horizonte no p90 (42 a 80), o chão quase
    # preto. A lua baixa (9 a 16 graus), 0,09 a 0,10 W/m²; a exposição 2,6. O 3 (a cava) olha para baixo: a lua 0,30 e a exposição 0,9
    # dão o mesmo luar na borda (0,30 x 2^0,9 = 0,56 contra 0,10 x 2^2,6 = 0,61) e o fundo some no preto (de propósito)
    "silhueta": dict(lua=0.10, expo=2.6, ceu=(31, 33), p90=(42, 80)),
    # a 1ª pessoa de FORA (12a, 14a, 16b, 18b): o céu 24 a 33 (a câmera se acostuma ao feixe, mas a noite é a mesma), a exposição
    # 2,3 a 2,8 com a lanterna forte (260 a 340 W no núcleo) no que está a 6 a 13 m
    "fora_1p": dict(lua=0.06, expo=(2.3, 2.8), ceu=(24, 33), lanterna=(260.0, 340.0)),
    # a 1ª pessoa de DENTRO (8, 9, 12b, 14b, 16a, 18a): o que o feixe acha lê com o mesmo brilho, perto ou longe (medido: p99 96 a
    # 141, nada estourado; abaixo de propósito: o 11, no chicote do giro, 71, e o 19, o corredor da lanterna que falha, 76): a
    # exposição acompanha a distância (a chave "rampa": a câmera que se acostuma). As medidas (W do núcleo + W do espalhado, a
    # distância do que o feixe acha, a exposição): 26 + 18 W a 0,3 m com -0,4 (a bateria, o plástico preto), a 0,4 a 0,7 m com -0,2 a
    # 0,2 (o quadro, a lata verde-oliva), a 2 a 3 m com 1,8 a 2,6 (as prateleiras, o armário de armas, os painéis); 40 + 28 W a 1,3 m
    # com 0,0 (a bomba); 90 + 20 W a 2 a 4 m com 2,1 (o corredor das celas); 30 + 9 W num poço de 2 m com 0,6 (a escada, o feixe 18
    # graus abaixo da lente)
    "dentro_1p": dict(p99=(96, 141)),
    # a visão noturna de longe (10, 13, 15, 17): o quadro em cor com o p50 45 a 90 e o p90 105 a 131 (a pós põe o verde, o grão e a
    # vinheta); o infravermelho preso à câmera (300 a 700 W, 60 graus) e o luar 0,35 W/m² só no plano dela (a VN amplifica a luz);
    # a exposição 3,0 a 4,9 (a pista do 15 a 220 m pede a mais alta); a criatura é o preto absoluto (dd_vn = 1) em qualquer exposição
    "vn": dict(lua=0.35, expo=(3.0, 4.9), p50=(45, 90), p90=(105, 131)),
}


# ---------------------------------------------------------------------------------------------------------------- a noite
def noite(sc, col, lua=0.045, lua_cor=(0.55, 0.65, 1.0), lua_azimute=300.0, lua_elevacao=18.0, horizonte=(0.028, 0.034, 0.048),
          zenite=(0.004, 0.0055, 0.0095), nuvens=0.45, forca=1.0, f_ini=0, f_fim=400, nome="DD_noite"):
    """O céu da noite sem lua (a lore: o céu sujo depois da guerra, sem estrelas): quase preto no alto, a faixa do horizonte um pouco
    mais clara (é contra ela que as estruturas recortam), as nuvens escuras passando devagar (o ruído 4D); embaixo do horizonte, o
    escuro. O LUAR é o sol frio e fraquíssimo (W/m²) só para as silhuetas: 'lua_azimute' em graus (0 = o norte do jogo, 90 = o leste),
    'lua_elevacao' em graus. (A fogueira usava o fundo liso (0,010; 0,013; 0,022) x 0,35 e o luar 0,045 vindo do noroeste.)"""
    bpy = _bpy()
    from mathutils import Vector
    w = bpy.data.worlds.new(nome)
    w.use_nodes = True
    nt = w.node_tree
    nt.nodes.clear()
    out = no(nt, "ShaderNodeOutputWorld", 1400, 0)
    bg = no(nt, "ShaderNodeBackground", 1150, 0)
    tc = no(nt, "ShaderNodeTexCoord", -900, 0)
    sep = no(nt, "ShaderNodeSeparateXYZ", -700, 200)
    nt.links.new(tc.outputs["Generated"], sep.inputs[0])
    # t: 0 no horizonte, 1 a ~30 graus para cima (a curva mais fechada embaixo: a faixa clara é estreita)
    t = no(nt, "ShaderNodeMath", -500, 300, operation="DIVIDE", use_clamp=True)
    t.inputs[1].default_value = 0.5
    nt.links.new(sep.outputs["Z"], t.inputs[0])
    tp = no(nt, "ShaderNodeMath", -350, 300, operation="POWER")
    tp.inputs[1].default_value = 0.55
    nt.links.new(t.outputs[0], tp.inputs[0])
    ceu = no(nt, "ShaderNodeMix", -150, 300, data_type="RGBA")
    nt.links.new(tp.outputs[0], ceu.inputs["Factor"])
    ceu.inputs[6].default_value = (*horizonte, 1)
    ceu.inputs[7].default_value = (*zenite, 1)
    # embaixo do horizonte: o escuro (o chão longe cobre quase tudo)
    baixo = no(nt, "ShaderNodeMath", -500, 0, operation="MULTIPLY", use_clamp=True)
    baixo.inputs[1].default_value = -14.0
    nt.links.new(sep.outputs["Z"], baixo.inputs[0])
    chao = no(nt, "ShaderNodeMix", 100, 250, data_type="RGBA")
    nt.links.new(baixo.outputs[0], chao.inputs["Factor"])
    nt.links.new(ceu.outputs[2], chao.inputs[6])
    chao.inputs[7].default_value = (horizonte[0] * 0.2, horizonte[1] * 0.2, horizonte[2] * 0.2, 1)
    # as nuvens: o ruído 4D na direção (achatado: as nuvens são largas e baixas), escurece até 'nuvens'
    mp = no(nt, "ShaderNodeMapping", -500, -300)
    mp.inputs["Scale"].default_value = (2.2, 2.2, 7.0)
    nt.links.new(tc.outputs["Generated"], mp.inputs["Vector"])
    rz = no(nt, "ShaderNodeTexNoise", -300, -300)
    rz.noise_dimensions = "4D"
    rz.inputs["Scale"].default_value = 1.6
    rz.inputs["Detail"].default_value = 7.0
    rz.inputs["Roughness"].default_value = 0.6
    nt.links.new(mp.outputs["Vector"], rz.inputs["Vector"])
    corte = no(nt, "ShaderNodeMapRange", -100, -300)
    corte.inputs["From Min"].default_value = 0.42
    corte.inputs["From Max"].default_value = 0.68
    corte.inputs["To Min"].default_value = 1.0
    corte.inputs["To Max"].default_value = 1.0 - nuvens
    nt.links.new(rz.outputs["Fac"], corte.inputs["Value"])
    mul = no(nt, "ShaderNodeMix", 350, 100, data_type="RGBA", blend_type="MULTIPLY")
    mul.inputs["Factor"].default_value = 1.0
    nt.links.new(chao.outputs[2], mul.inputs[6])
    cm = no(nt, "ShaderNodeCombineXYZ", 150, -300)
    for k in ("X", "Y", "Z"):
        nt.links.new(corte.outputs["Result"], cm.inputs[k])
    nt.links.new(cm.outputs[0], mul.inputs[7])
    nt.links.new(mul.outputs[2], bg.inputs["Color"])
    bg.inputs["Strength"].default_value = forca
    nt.links.new(bg.outputs[0], out.inputs["Surface"])
    for f in (f_ini, f_fim):                                    # as nuvens andam devagar
        rz.inputs["W"].default_value = 0.012 * f / FPS
        rz.inputs["W"].keyframe_insert("default_value", frame=f)
    for fc in curvas_de(nt.animation_data):
        for kp in fc.keyframe_points:
            kp.interpolation = "LINEAR"
    sc.world = w
    ll = bpy.data.lights.new(nome + "_lua", "SUN")
    ll.energy, ll.color, ll.angle = lua, lua_cor, math.radians(0.6)
    ob = bpy.data.objects.new(nome + "_lua", ll)
    col.objects.link(ob)
    az, el = math.radians(lua_azimute), math.radians(lua_elevacao)
    # a lua no céu na direção (azimute, elevação): no Blender o norte do jogo é +Y e o leste é +X; a luz anda para o lado oposto
    de_onde = Vector((math.sin(az) * math.cos(el), math.cos(az) * math.cos(el), math.sin(el)))
    ob.rotation_euler = (-de_onde).to_track_quat("-Z", "Y").to_euler()
    return w, ob


def chao_longe(col, z, cor=(0.016, 0.014, 0.012), raio=3000.0, nome="DD_chao_longe"):
    """O chão que fecha o horizonte além da área importada (a noite o deixa quase preto): um quadrado em z (Blender)."""
    bpy = _bpy()
    me = bpy.data.meshes.new(nome)
    me.from_pydata([(-raio, -raio, z), (raio, -raio, z), (raio, raio, z), (-raio, raio, z)], [], [(0, 1, 2, 3)])
    me.materials.append(mat_simples(nome, cor, 0.97, relevo=0.3, escala_relevo=0.4))
    ob = bpy.data.objects.new(nome, me)
    col.objects.link(ob)
    return ob


# ---------------------------------------------------------------------------------------------------------------- as câmeras
def camera(col, nome, lente, perto=0.02, longe=500.0):
    bpy = _bpy()
    cd = bpy.data.cameras.new(nome)
    cd.sensor_fit = "VERTICAL"
    cd.lens_unit = "MILLIMETERS"
    cd.sensor_height = 36.0
    cd.lens = lente
    cd.clip_start = perto
    cd.clip_end = longe
    cam = bpy.data.objects.new(nome, cd)
    col.objects.link(cam)
    cam.rotation_mode = "XYZ"
    return cam


def trilha(cam, chaves, centro, tremor=0.0, semente=1, passo_olho=None, giro=None):
    """A câmera pelos quadros: chaves [(quadro, olho no jogo, alvo no jogo)], suave entre elas; o tremor da mão (graus); o balanço
    do passo (passo_olho = (quadros por passo, metros)); 'giro' = [(quadro, graus)] inclina o horizonte (o roll)."""
    from mathutils import Vector
    f0, f1 = chaves[0][0], chaves[-1][0]
    ant = None
    for f in range(f0, f1 + 1):
        olho = [curva([(k[0], k[1][i]) for k in chaves], f) for i in range(3)]
        alvo = [curva([(k[0], k[2][i]) for k in chaves], f) for i in range(3)]
        if passo_olho:
            n, m = passo_olho
            olho[1] += m * abs(math.sin(math.pi * f / n))
        pb, ab = Vector(para_blender(olho, centro)), Vector(para_blender(alvo, centro))
        qd = (ab - pb).to_track_quat("-Z", "Y")
        if giro:
            from mathutils import Quaternion
            qd = qd @ Quaternion((0, 0, 1), math.radians(curva(giro, f)))
        e = qd.to_euler("XYZ", ant) if ant else qd.to_euler("XYZ")
        ant = e.copy()
        tr = math.radians(tremor)
        cam.location = pb
        cam.rotation_euler = (e.x + tr * ruido(f, semente), e.y + 0.4 * tr * ruido(f, semente + 2), e.z + tr * ruido(f, semente + 4))
        cam.keyframe_insert("location", frame=f)
        cam.keyframe_insert("rotation_euler", frame=f)


def marcar(sc, nome, f, cam):
    m = sc.timeline_markers.new(nome, frame=f)
    m.camera = cam


def foco(cam, fstop, pts):
    """O desfoque: a abertura e a distância do foco nas chaves [(quadro, metros)]."""
    cam.data.dof.use_dof = True
    cam.data.dof.aperture_fstop = fstop
    for f, d in pts:
        cam.data.dof.focus_distance = d
        cam.data.dof.keyframe_insert("focus_distance", frame=f)


# ---------------------------------------------------------------------------------------------------------------- a lanterna e o ar
def lanterna(col, pai, nome, nucleo=40.0, espalhado=28.0, lugar=(-0.15, -0.17, -0.05), giro=(3.0, -5.0, 0.0), osso=None):
    """A lanterna de verdade: o NÚCLEO (o cone fechado e quente, 26 graus) e o ESPALHADO (o halo largo e fraco, 74 graus), do mesmo
    ponto, presos ao 'pai' (a câmera: na mão esquerda, fora do quadro; ou o item da mão do soldado). ⛑ (a fogueira, 23/10/2026) com
    380 W num cone de 46 graus o feixe estourava num disco branco de borda dura; com 150 W o chão a 1 m estourava (70 W no 21)."""
    bpy = _bpy()
    luzes = []
    for parte, w, cone, borda in (("nucleo", nucleo, 26.0, 0.55), ("espalhado", espalhado, 74.0, 0.95)):
        ld = bpy.data.lights.new(f"DD_lanterna_{nome}_{parte}", "SPOT")
        ld.energy, ld.spot_size, ld.spot_blend, ld.shadow_soft_size = w, math.radians(cone), borda, 0.015
        ld.color = (1.0, 0.94, 0.84) if parte == "nucleo" else (1.0, 0.91, 0.78)
        ob = bpy.data.objects.new(f"DD_lanterna_{nome}_{parte}", ld)
        col.objects.link(ob)
        ob.parent = pai
        if osso:
            ob.parent_type = "BONE"
            ob.parent_bone = osso
        ob.location = lugar
        ob.rotation_euler = tuple(math.radians(g) for g in giro)
        ob["dd_watts"] = w
        luzes.append(ob)
    return luzes


def acender(luzes, chaves):
    """A força das luzes nas chaves [(quadro, fator)] (o fator vezes os watts de cada uma), sem rampa (o clique, a piscada)."""
    for ob in luzes:
        ld = ob.data
        for f, k in chaves:
            ld.energy = ob["dd_watts"] * k
            ld.keyframe_insert("energy", frame=f)
        for fc in curvas_de(ld.animation_data):
            for kp in fc.keyframe_points:
                kp.interpolation = "CONSTANT"


def poeira_na_camera(col, cam, nome, densidade=0.03):
    """A poeira presa à câmera (a caixa de volume que o feixe atravessa; ⛑ a neblina do Blender vai numa caixa)."""
    po = caixa(f"DD_poeira_{nome}", (3.2, 3.2, 7.0), col, mat_poeira(f"DD_poeira_{nome}", densidade))
    po.parent = cam
    po.location = (0, 0, -3.6)
    po.display_type = "BOUNDS"
    return po


def ciscos(col, nome, centro_bl, tam, n=400, semente=3, f_ini=0, f_fim=400, deriva=0.05):
    """Os ciscos no ar (grãos de 1,5 a 3 mm): só acendem dentro do feixe; o conjunto deriva devagar (o ar parado de uma sala)."""
    import random
    rng = random.Random(semente)
    lista = []
    for _ in range(n):
        s = rng.uniform(0.0015, 0.003)
        lista.append(((rng.uniform(-tam[0] / 2, tam[0] / 2), rng.uniform(-tam[1] / 2, tam[1] / 2), rng.uniform(-tam[2] / 2, tam[2] / 2)),
                      (s, s * rng.uniform(0.6, 1.4), s * rng.uniform(0.6, 1.4))))
    ob = caixas(f"DD_ciscos_{nome}", lista, col, mat_simples(f"DD_ciscos_{nome}", (0.78, 0.75, 0.70), 0.55))
    for f in range(f_ini, f_fim + 1, 3):
        ob.location = (centro_bl[0] + deriva * ruido(f * 0.3, semente), centro_bl[1] + deriva * ruido(f * 0.3, semente + 5),
                       centro_bl[2] + deriva * ruido(f * 0.3, semente + 9) - 0.0004 * (f - f_ini))
        ob.keyframe_insert("location", frame=f)
    return ob


def primeira_pessoa(col, cam, nome, nucleo=40.0, espalhado=28.0, densidade=0.03):
    """A 1ª pessoa: o braço do soldado (lab/video/braco.py), a lanterna presa à câmera e a poeira presa à câmera."""
    sys.path.insert(0, AQUI)
    import braco as BR
    br = BR.criar(cam, nome=f"DD_braco_{nome}")
    luzes = lanterna(col, cam, nome, nucleo, espalhado)
    po = poeira_na_camera(col, cam, nome, densidade)
    return br, luzes, po


def visao_noturna(col, cam, nome, energia=700.0, cone=110.0):
    """A visão noturna em 3ª pessoa: a luz infravermelha LARGA presa à câmera (o perto acende mais que o longe: a queda do
    iluminador). A criatura vira o vazio com criatura.visao_noturna(arm, True) (dd_vn = 1). O verde, o grão e o brilho estourado são
    da pós; aqui a imagem sai em cor, com a exposição alta da VN."""
    bpy = _bpy()
    ld = bpy.data.lights.new(f"DD_infravermelho_{nome}", "SPOT")
    ld.energy, ld.spot_size, ld.spot_blend, ld.shadow_soft_size = energia, math.radians(cone), 1.0, 0.05
    ld.color = (1.0, 1.0, 1.0)
    ob = bpy.data.objects.new(f"DD_infravermelho_{nome}", ld)
    col.objects.link(ob)
    ob.parent = cam
    ob.location = (0.08, -0.05, 0.0)
    return ob


def exposicao(sc, chaves):
    """A exposição (o AgX) nas chaves [(quadro, valor)] ou [(quadro, valor, "rampa")]: sem rampa (o corte entre planos), salvo a chave
    marcada "rampa", que desliza até a seguinte (a câmera que se acostuma dentro do plano)."""
    rampas = set()
    for k in chaves:
        sc.view_settings.exposure = k[1]
        sc.view_settings.keyframe_insert("exposure", frame=k[0])
        if len(k) > 2 and k[2] == "rampa":
            rampas.add(k[0])
    for fc in curvas_de(sc.animation_data):
        if "exposure" in fc.data_path:
            for kp in fc.keyframe_points:
                kp.interpolation = "BEZIER" if int(round(kp.co[0])) in rampas else "CONSTANT"


# ---------------------------------------------------------------------------------------------------------------- o motor
def motor(sc, tipo, por_cento=100, amostras=None, vol_fim=40.0):
    """As opções de render: 'eevee' = o EEVEE no máximo (128 amostras, os raios em resolução cheia, o volume em células de 2 com 128
    amostras); 'cycles' = o Cycles pelo processador (⚑ nunca pela placa: a HIP da 680M derruba o Blender)."""
    bpy = _bpy()
    sys.path.insert(0, AQUI)
    import blender_cena as BC
    if tipo == "eevee":
        BC.qualidade(sc, 1080, 1920, amostras=amostras or 128, por_cento=por_cento)
        ee = sc.eevee
        ee.volumetric_tile_size = "2"
        ee.volumetric_samples = 128
        ee.volumetric_start = 0.05
        ee.volumetric_end = vol_fim
        for k, v in (("volumetric_sample_distribution", 0.85), ("shadow_ray_count", 2), ("shadow_step_count", 8),
                     ("use_volumetric_shadows", True), ("fast_gi_resolution", "1")):
            try:
                setattr(ee, k, v)
            except Exception:  # noqa: BLE001
                pass
    else:
        try:
            bpy.context.preferences.addons["cycles"].preferences.compute_device_type = "NONE"
        except Exception:  # noqa: BLE001
            pass
        sc.render.engine = "CYCLES"
        cy = sc.cycles
        cy.device = "CPU"
        cy.samples = amostras or 128
        cy.use_adaptive_sampling = True
        cy.adaptive_threshold = 0.02
        cy.use_denoising = True
        try:
            cy.denoiser = "OPENIMAGEDENOISE"
        except Exception:  # noqa: BLE001
            pass
        cy.max_bounces, cy.diffuse_bounces, cy.glossy_bounces = 8, 4, 4
        cy.transmission_bounces, cy.volume_bounces, cy.transparent_max_bounces = 4, 1, 8
        cy.sample_clamp_indirect = 8.0
        cy.caustics_reflective = cy.caustics_refractive = False
        sc.render.resolution_x, sc.render.resolution_y = 1080, 1920
        sc.render.resolution_percentage = por_cento
    sc.render.use_motion_blur = True
    sc.render.motion_blur_shutter = 0.5


def preparar_cena(sc, planos, saida, motores=None):
    """O fim de toda montagem: os quadros do primeiro ao último plano, sc["dd_planos"] e sc["dd_motor"] (o lote 5 lê os dois), o
    EEVEE no máximo e a saída em PNG (sem sobrescrever: a fila retoma de onde parou)."""
    sc.render.fps = FPS
    sc["dd_planos"] = json.dumps({str(n): quadros(n) for n in planos})
    sc["dd_motor"] = json.dumps({str(n): (motores or {}).get(n, "eevee") for n in planos})
    sc.frame_start, sc.frame_end = quadros(planos[0])[0], quadros(planos[-1])[1]
    motor(sc, "eevee")
    sc.render.image_settings.file_format = "PNG"
    sc.render.image_settings.color_mode = "RGB"
    sc.render.filepath = os.path.join(PASTA, "quadros", saida, "f_")
    sc.render.use_overwrite = False
    sc.render.use_placeholder = True


def plano_do_quadro(sc, f):
    for n, (a, c) in json.loads(sc["dd_planos"]).items():
        if a <= f <= c:
            return int(n)
    return None


def render_no_blender(lista, pasta, por_cento, amostras_ee, amostras_cy=24):
    """Dentro do Blender (o .blend aberto): cada quadro no motor do plano dele, a câmera do marcador."""
    import time
    bpy = _bpy()
    sc = bpy.context.scene
    motores = json.loads(sc["dd_motor"])
    os.makedirs(pasta, exist_ok=True)
    sc.render.use_overwrite = True
    sc.render.use_placeholder = False
    for f in lista:
        n = plano_do_quadro(sc, f)
        tipo = motores.get(str(n), "eevee")
        motor(sc, tipo, por_cento=por_cento, amostras=amostras_ee if tipo == "eevee" else amostras_cy)
        sc.frame_set(f)
        marc = [m for m in sc.timeline_markers if m.frame <= f and m.camera]
        sc.camera = max(marc, key=lambda m: m.frame).camera
        sc.render.filepath = os.path.join(pasta, f"q{f}.png")
        t0 = time.time()
        bpy.ops.render.render(write_still=True)
        print(f"QUADRO {f} plano {n} {tipo} {por_cento}% {time.time() - t0:.1f} s", flush=True)


def rodar_no_blender(script, *args, blend=None):
    """O Blender sem janela com o script e os argumentos (depois do --); devolve a saída."""
    cmd = [BLENDER, "-b"] + ([blend] if blend else ["--factory-startup"]) + ["-P", script, "--"] + [str(a) for a in args]
    r = subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8", errors="replace")
    return r.stdout + r.stderr


def renderizar(blend, lista, pasta, por_cento=25, amostras=16):
    """Os quadros em baixa de um .blend (fora do Blender), cada um no motor do plano dele."""
    saida = rodar_no_blender(os.path.abspath(__file__), "render", ",".join(str(f) for f in lista), pasta, por_cento, amostras,
                             blend=blend)
    return [l for l in saida.splitlines() if any(k in l for k in ("QUADRO", "rror", "Traceback", "line "))]


def previa_vn(im, semente=1):
    """A prévia da visão noturna na folha (a pós de verdade é da fase 4): a luminância em verde, o grão e a vinheta."""
    import numpy as np
    from PIL import Image
    a = np.asarray(im.convert("RGB"), np.float32) / 255.0
    lum = 0.3 * a[..., 0] + 0.59 * a[..., 1] + 0.11 * a[..., 2]
    rng = np.random.default_rng(semente)
    h, w = lum.shape
    lum = np.clip(lum * 1.15 + rng.normal(0, 0.06, (h, w)), 0, 1)
    yy, xx = np.mgrid[0:h, 0:w]
    vin = 1 - 0.55 * (((xx - w / 2) / (w / 2)) ** 2 + ((yy - h / 2) / (h / 2)) ** 2) ** 1.4
    lum = np.clip(lum * np.clip(vin, 0, 1), 0, 1)
    rgb = np.stack([lum * 0.35, lum * 1.0, lum * 0.42], -1)
    return Image.fromarray((np.clip(rgb, 0, 1) * 255).astype(np.uint8))


def folha_conferencia(itens, saida, titulo, vn=(), por_linha=6, lado=(216, 384)):
    """A folha em baixa: itens [(plano, quadro, png)], 'por_linha' quadros por linha; os planos de VN com a prévia verde ao lado."""
    from PIL import Image, ImageDraw, ImageFont
    try:
        ft, fp = ImageFont.truetype(r"C:\Windows\Fonts\arialbd.ttf", 18), ImageFont.truetype(r"C:\Windows\Fonts\arial.ttf", 13)
    except OSError:
        ft = fp = ImageFont.load_default()
    w, h = lado
    caixas_ = []
    for n, f, p in itens:
        caixas_.append((n, f, p, False))
        if n in vn:
            caixas_.append((n, f, p, True))
    linhas = (len(caixas_) + por_linha - 1) // por_linha
    im = Image.new("RGB", (por_linha * w, 34 + linhas * (h + 18)), (14, 14, 14))
    d = ImageDraw.Draw(im)
    d.text((8, 7), titulo, fill=(255, 220, 0), font=ft)
    for i, (n, f, p, eh_vn) in enumerate(caixas_):
        x, y = (i % por_linha) * w, 34 + (i // por_linha) * (h + 18)
        if os.path.exists(p):
            q_ = Image.open(p).convert("RGB").resize((w, h))
            im.paste(previa_vn(q_, f) if eh_vn else q_, (x, y + 18))
        d.text((x + 4, y + 2), f"plano {n} · q {f}" + (" · VN (prévia)" if eh_vn else ""), fill=(235, 235, 235), font=fp)
    os.makedirs(os.path.dirname(saida), exist_ok=True)
    im.save(saida)
    return saida


if __name__ == "__main__" and "bpy" in sys.modules and "--" in sys.argv:
    _a = sys.argv[sys.argv.index("--") + 1:]
    if _a[0] == "render":
        render_no_blender([int(x) for x in _a[1].split(",")], _a[2], int(_a[3]), int(_a[4]))
elif __name__ == "__main__":
    pedido = sys.argv[1:]
    if pedido and pedido[0] == "achar":
        for b in achar(pedido[1], pedido[2:]):
            print(b)
    elif pedido and pedido[0] == "fatia":
        # (23/10/2026, o lote 3b1) a geografia lida barato: cada altura vira um mapa de texto (as colunas são o x, as linhas o z)
        x0, z0, x1, z1 = map(int, pedido[2:6])
        ys = [int(v) for v in pedido[6:]]
        grade, letras = {}, {}
        for x, y, z, e in achar(pedido[1], [""], y0=min(ys), y1=max(ys), area=(x0, z0, x1 + 1, z1 + 1)):
            n = e.split("[")[0].split(":")[-1]
            if n not in ("air", "cave_air", "void_air"):
                grade[(x, y, z)] = n
        abc = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789#$%&*+=?@"
        for y in ys:
            print("y", y, "  x de", x0, "a", x1, "(colunas); z de", z0, "a", z1, "(linhas)")
            for z in range(z0, z1 + 1):
                linha = ""
                for x in range(x0, x1 + 1):
                    n = grade.get((x, y, z))
                    if n is not None and n not in letras:
                        letras[n] = abc[len(letras) % len(abc)]
                    linha += "." if n is None else letras[n]
                print("%6d %s" % (z, linha))
        print({v: k for k, v in letras.items()})
    elif pedido and pedido[0] == "importar":
        importar(pedido[1:] or list(LOCACOES))
    elif pedido and pedido[0] == "fotos":
        fotos()
    elif pedido and pedido[0] == "json":
        for loc in REGRAS_DE_SEPARAR:
            SEPARAR[loc] = pedidos_de_separar(loc)
        for loc, nomes in PONTOS_DOS_DADOS.items():
            achados = achar(loc, nomes)
            conta = {}
            for x, y, z, e in achados:
                t = e.split("[")[0].split(":")[-1]
                conta.setdefault(t, []).append([x, y, z])
            LOCACOES[loc].setdefault("pontos", {})["nos_dados"] = {t: {"quantos": len(v), "primeiros": v[:6]} for t, v in conta.items()}
            print(loc, {t: len(v) for t, v in conta.items()})
        locacoes_json()
    else:
        print(__doc__)
