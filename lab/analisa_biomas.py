# -*- coding: utf-8 -*-
"""MEDE o tamanho dos biomas como o jogador sente: andando em linha reta e olhando do alto de uma torre.

Le o clima medido no jogo (`/dd biomas ...` salva clima_amplo.csv), classifica cada ponto com as
MESMAS regras e limites de lab/gera_terra.py, e responde:

  1. ANDANDO EM LINHA RETA: a cada quantos blocos (e segundos, andando e correndo) o bioma muda?
  2. DA TORRE: quantas manchas de bioma (contando repeticoes) cabem no campo de visao, para
     distancias de renderizacao de 12, 16 e 32 chunks?

O pedido do dono (03/10/2026): nao trocar de bioma "a cada 15 segundos" andando reto, nem passar
horas sem ver outro; e da torre ver "cerca de 15 biomas, com repeticoes".

    python lab/analisa_biomas.py <clima_amplo.csv>

E, desde 28/11/2026 (a AR0b da rota nova), A OFERTA DA FLORESTA MORTA PARA AS FAZENDAS: junta os
ladrilhos do /dd biomas de uma semente e mede onde cabe cada porte de fazenda, pela transformada de
distancia sobre a mascara da Floresta (a secao "A oferta da Floresta" abaixo):

    python lab/analisa_biomas.py --oferta <run/saida> <prefixo> [<prefixo>...] [--prancha X.jpg] [--json X.json]
"""
import glob
import json
import os
import sys

import numpy as np
from scipy import ndimage

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gera_terra as gt  # noqa: E402  (as mesmas regras e limites do gerador)

ANDANDO, CORRENDO = 4.317, 5.612   # blocos por segundo no Minecraft
NOMES = ["leito_seco", "floresta_morta", "ermo_de_pedra", "terras_vulcanicas", "deserto_queimado"]


def classificar(t, h, c, e):
    """As caixas de fonte_de_biomas(), em numpy. Devolve o indice do bioma em NOMES.
    O vulcanico e' onde o roteador pos a temperatura dos vulcoes (>= VULCANICO); o resto e' clima."""
    b = np.full(t.shape, -1)
    vulcao = t >= gt.VULCANICO
    terra = ~vulcao & (c >= gt.LIMITE_LEITO)
    b[~vulcao & ~terra] = 0
    frio = terra & (t < gt.QUENTE)
    b[frio & (h >= gt.UMIDO)] = 1
    b[frio & (h < gt.UMIDO)] = 2
    b[vulcao] = 3
    b[terra & (t >= gt.QUENTE)] = 4
    return b


def carregar(csv):
    d = np.genfromtxt(csv, delimiter=",", names=True)
    xs, zs = np.unique(d["x"]), np.unique(d["z"])
    passo = int(xs[1] - xs[0])
    grade = classificar(d["t"], d["h"], d["c"], d["e"]).reshape(len(zs), len(xs))
    return grade, passo


def travessias(grade, passo):
    """Comprimento dos trechos de mesmo bioma ao longo das linhas e colunas da grade."""
    trechos = []
    for linha in list(grade) + list(grade.T):
        mudou = np.flatnonzero(np.diff(linha)) + 1
        bordas = np.concatenate(([0], mudou, [len(linha)]))
        # descarta o primeiro e o ultimo trecho: estao cortados pela borda da amostra
        trechos.extend(np.diff(bordas)[1:-1] * passo)
    return np.array(trechos)


def manchas_na_visao(grade, passo, raio, amostras=400, semente=7):
    """Quantas manchas (componentes conexos) tocam um disco de 'raio' blocos, em centros sorteados."""
    rotulos = np.zeros(grade.shape, dtype=int)
    proximo = 0
    for b in range(len(NOMES)):
        lab, n = ndimage.label(grade == b)
        rotulos[lab > 0] = lab[lab > 0] + proximo
        proximo += n
    r = int(raio / passo)
    rng = np.random.default_rng(semente)
    yy, xx = np.mgrid[-r:r + 1, -r:r + 1]
    disco = (xx ** 2 + yy ** 2) <= r * r
    contagens = []
    for _ in range(amostras):
        cy = rng.integers(r, grade.shape[0] - r)
        cx = rng.integers(r, grade.shape[1] - r)
        janela = rotulos[cy - r:cy + r + 1, cx - r:cx + r + 1][disco]
        contagens.append(len(np.unique(janela)))
    return np.array(contagens)


# ---------------------------------------------------------------------------------------------------------------------------------
# A OFERTA DA FLORESTA (a AR0b da rota nova, 28/11/2026; o pedido em docs/design/estudos/rota-nova/pedidos/AR0b.md). A fazenda so
# nasce na Floresta Morta, e o porte dela depende do lugar que a mancha tem. O RAIO INSCRITO de um ponto da Floresta e' o raio do maior
# disco centrado nele que fica todo na Floresta: a transformada de distancia euclidiana, em blocos. As faixas (blocos): 80, 150 e 250
# sao as meias pegadas do sitio, da media e da grande (o estudo-area-rural, secao 5.1); 25 e 50, os degraus de baixo.
FLORESTA = NOMES.index("floresta_morta")
# as cores fixas dos nossos biomas no biomas_amplo.png (o Cores.FIXAS do mod dev), na ordem de NOMES
CORES = [0xC9B98B, 0x6B4F2A, 0x8C8C8C, 0x8B1A1A, 0xC8642D]
FAIXAS = (25, 50, 80, 150, 250)
NOMES_DAS_FAIXAS = ["menos de 25", "25 a 50", "50 a 80", "80 a 150 (o sítio)", "150 a 250 (a média)", "250 ou mais (a grande)"]
MUNDO_KM = 98.0   # o lado do mundo dos testes de 98 x 98 km (a reserva da P40)
# O 2º critério (a conferência da AR0b, 28/11/2026): a COBERTURA da pegada. O disco de raio igual à meia pegada todo na Floresta é a
# leitura mais dura; a regra da P38 pede 80% de Floresta por talhão. Aqui, o quadrado da pegada (2k + 1 pontos de lado, k = a meia pegada
# / passo: 168, 312 e 504 blocos no passo 8) com o centro na Floresta e a fração de Floresta dentro dele de 80, 90 ou 100%.
PORTES = (("o sítio", 80), ("a média", 150), ("a grande", 250))
COBERTURAS = (0.8, 0.9, 1.0)
# os padrões das perguntas (o estudo-area-rural, 5.1), só para a conta das grandes ACHADAS: a P39 (~0,3 fazenda por 100 km²) e a P40
# (10% grandes)
FAZENDAS_POR_100_KM2, PARTE_DA_GRANDE = 0.3, 0.10
SEMENTES = {"20261003": "a das rodadas", "-977011983113982915": "a do dono"}   # só o rótulo da prancha


def ler_ladrilho(pasta):
    """Um ladrilho do /dd biomas (biomas_amplo.png, clima_amplo.csv e biomas_amplo.json). A grade dos biomas (o indice em NOMES) vem do
    PNG, que e' a resposta da fonte de biomas do jogo. O marcador branco do centro (5 x 5 pontos: o fillRect do AmostraBiomas) e qualquer
    cor fora das 5 saem do clima do CSV pela regra do lab (classificar); no resto, as duas se comparam (a prova de que o lab le o jogo)."""
    import pandas as pd
    from PIL import Image
    with open(os.path.join(pasta, "biomas_amplo.json"), encoding="utf-8") as f:
        meta = json.load(f)
    raio, passo = int(meta["raio_blocos"]), int(meta["passo_blocos"])
    lado = 2 * raio // passo
    x0, z0 = int(meta["centro"]["x"]) - raio, int(meta["centro"]["z"]) - raio
    with Image.open(os.path.join(pasta, "biomas_amplo.png")) as img:
        rgb = np.asarray(img.convert("RGB"), dtype=np.int32)[:lado, :lado]
    cor = (rgb[..., 0] << 16) | (rgb[..., 1] << 8) | rgb[..., 2]
    grade = np.full((lado, lado), -1, dtype=np.int8)
    for b, c in enumerate(CORES):
        grade[cor == c] = b
    clima = pd.read_csv(os.path.join(pasta, "clima_amplo.csv"))
    if len(clima) != lado * lado or clima["x"].iloc[0] != x0 or clima["z"].iloc[0] != z0:
        raise ValueError(f"{pasta}: o CSV não é o do PNG ({len(clima)} linhas, o 1º ponto {clima['x'].iloc[0]}, {clima['z'].iloc[0]})")
    pelo_clima = classificar(*(clima[k].to_numpy() for k in "thce")).reshape(lado, lado)
    conhecido = grade >= 0
    grade[~conhecido] = pelo_clima[~conhecido]
    return {"pasta": pasta, "x0": x0, "z0": z0, "passo": passo, "lado": lado, "grade": grade,
            "tempo_ms": int(meta.get("tempo_ms", 0)), "do_csv": int((~conhecido).sum()),
            "comparados": int(conhecido.sum()), "diferentes": int((pelo_clima[conhecido] != grade[conhecido]).sum())}


def juntar(saida, prefixo):
    """Junta os ladrilhos <prefixo>_z<j>x<i> de uma semente numa grade so (o z para baixo, o x para a direita). Cada ladrilho vai pela
    posicao do JSON dele; a area inteira tem de ficar coberta, sem buraco nem sobra."""
    pastas = sorted(p for p in glob.glob(os.path.join(saida, f"{prefixo}_z*x*")) if os.path.isdir(p))
    if not pastas:
        raise FileNotFoundError(f"nenhum ladrilho {prefixo}_z*x* em {saida}")
    lads = [ler_ladrilho(p) for p in pastas]
    passo = lads[0]["passo"]
    if any(l["passo"] != passo for l in lads):
        raise ValueError("os ladrilhos têm passos diferentes")
    x0, z0 = min(l["x0"] for l in lads), min(l["z0"] for l in lads)
    x1 = max(l["x0"] + l["lado"] * passo for l in lads)
    z1 = max(l["z0"] + l["lado"] * passo for l in lads)
    grade = np.full(((z1 - z0) // passo, (x1 - x0) // passo), -1, dtype=np.int8)
    for l in lads:
        i, j = (l["x0"] - x0) // passo, (l["z0"] - z0) // passo
        if (grade[j:j + l["lado"], i:i + l["lado"]] >= 0).any():
            raise ValueError(f"{l['pasta']} cobre um ladrilho de antes")
        grade[j:j + l["lado"], i:i + l["lado"]] = l["grade"]
    if (grade < 0).any():
        raise ValueError(f"a área de {prefixo} tem buraco: falta ladrilho")
    info = {"ladrilhos": len(lads), "x0": x0, "z0": z0, "tempo_ms": sum(l["tempo_ms"] for l in lads),
            "do_csv": sum(l["do_csv"] for l in lads), "comparados": sum(l["comparados"] for l in lads),
            "diferentes": sum(l["diferentes"] for l in lads)}
    return grade, passo, info


def raio_inscrito(mascara, passo):
    """O raio inscrito de cada ponto da mascara, em blocos (0 fora dela). A transformada de distancia da a distancia do centro da amostra
    ao centro da amostra de fora mais perto; a borda da mancha fica no meio do caminho, por isso o meio passo a menos (um disco de raio R
    sai com R, mais ou menos meio passo). Fora da area amostrada conta como fora da Floresta: perto da borda da area, o raio e' o minimo."""
    m = np.asarray(mascara, dtype=bool)
    d = ndimage.distance_transform_edt(np.pad(m, 1))[1:-1, 1:-1]
    return np.where(m, d * passo - passo / 2.0, 0.0)


def cobertura(mascara, k):
    """Quantos pontos da mascara caem no quadrado de 2k + 1 pontos de lado centrado em cada ponto (a soma exata da caixa, pela imagem
    integral). Fora da area amostrada conta como fora da Floresta: perto da borda, a cobertura e' o minimo."""
    m = np.pad(np.asarray(mascara, dtype=np.int32), ((k + 1, k), (k + 1, k)))
    i = m.cumsum(axis=0, dtype=np.int32).cumsum(axis=1, dtype=np.int32)
    n = 2 * k + 1
    return i[n:, n:] - i[:-n, n:] - i[n:, :-n] + i[:-n, :-n]


def faixa(raio):
    """O indice da faixa em FAIXAS (o maior degrau que o raio alcanca); -1 abaixo de 25."""
    return np.searchsorted(np.asarray(FAIXAS, dtype=float), raio, side="right") - 1


def oferta(mascara, passo, margem=None):
    """A oferta de uma mascara de Floresta amostrada a cada 'passo' blocos. A borda da area corta manchas e baixa o raio perto dela; a
    escolha (o pedido deixa as duas):
    - a FRACAO da Floresta com o raio de cada faixa ou mais se mede na AREA INTERNA, sem a 'margem' de pontos de cada lado (o padrao:
      250 blocos ou mais). La' dentro ela e' exata: um ponto a 250 da borda ou mais ve todo o disco de ate 250 em volta dele;
    - as MANCHAS (os componentes conexos da Floresta, pelos 4 vizinhos; a faixa de cada uma e' a do maior raio dentro dela) que NAO tocam
      a borda contam inteiras, e o raio delas e' exato. A densidade por 100 km2 sai delas com a correcao de Miles e Lantuejoul: cada uma
      pesa (a area) / (a area onde ela caberia inteira), (H - h)(W - w) pela caixa dela, porque a mancha grande toca a borda mais vezes
      e se perderia mais. As que tocam a borda se contam A PARTE, pela faixa do raio visto (o minimo delas)."""
    m = np.asarray(mascara, dtype=bool)
    h, w = m.shape
    area_km2 = h * w * passo * passo / 1e6
    r = raio_inscrito(m, passo)
    if margem is None:
        margem = int(np.ceil(FAIXAS[-1] / passo))
    dentro = m[margem:h - margem, margem:w - margem]
    r_dentro = r[margem:h - margem, margem:w - margem]
    n_dentro = int(dentro.sum())
    fracao = [float((r_dentro >= t).sum() / n_dentro) if n_dentro else 0.0 for t in FAIXAS]
    rot, n = ndimage.label(m)
    ids = np.arange(1, n + 1)
    rmax = np.asarray(ndimage.maximum(r, rot, ids), dtype=float) if n else np.zeros(0)
    toca = np.zeros(n + 1, dtype=bool)
    toca[np.unique(np.concatenate([rot[0], rot[-1], rot[:, 0], rot[:, -1]]))] = True
    toca = toca[1:]
    caixas = ndimage.find_objects(rot)
    alt = np.array([s[0].stop - s[0].start for s in caixas], dtype=float)
    larg = np.array([s[1].stop - s[1].start for s in caixas], dtype=float)
    peso = np.zeros(n)
    inteira = ~toca
    peso[inteira] = (h * w) / ((h - alt[inteira]) * (w - larg[inteira]))
    fx = faixa(rmax)
    por_100 = 100.0 / area_km2
    # a parte da área da Floresta que fica nas manchas de cada faixa (todas, as da borda pela faixa vista): onde cai um ponto de Floresta
    # sorteado, qual o maior porte que a mancha dele recebe
    tamanho = np.asarray(ndimage.sum(m, rot, ids), dtype=float) if n else np.zeros(0)
    total = tamanho.sum() or 1.0
    faixas = []
    for b in range(-1, len(FAIXAS)):
        sel = fx == b
        faixas.append({"faixa": NOMES_DAS_FAIXAS[b + 1], "inteiras": int((sel & inteira).sum()),
                       "por_100_km2": float(peso[sel].sum() * por_100), "tocam_a_borda": int((sel & toca).sum()),
                       "parte_da_floresta": float(tamanho[sel].sum() / total)})
    grandes_sorteadas = FAZENDAS_POR_100_KM2 * MUNDO_KM * MUNDO_KM / 100.0 * PARTE_DA_GRANDE

    def criterio(valido):
        """As manchas com pelo menos um centro valido (as inteiras, as da borda, a densidade com a correcao), a parte da area da Floresta
        nelas, a fracao dos pontos de Floresta da area interna que sao centro valido e, para a grande, as ACHADAS com os padroes: o ponto
        da fazenda ao acaso na Floresta (a parte da Floresta) ou a AR1a procurando o lugar na celula de 10 km (1 - e^(-densidade))."""
        tem = np.zeros(n + 1, dtype=bool)
        tem[np.unique(rot[valido])] = True
        tem = tem[1:]
        lam = float(peso[tem].sum() * por_100)
        parte = float(tamanho[tem].sum() / total)
        v = valido[margem:h - margem, margem:w - margem]
        return {"inteiras": int((tem & inteira).sum()), "tocam_a_borda": int((tem & toca).sum()), "por_100_km2": lam,
                "sem_a_correcao": float((tem & inteira).sum() * por_100), "por_mundo": lam * MUNDO_KM * MUNDO_KM / 100.0,
                "parte_da_floresta": parte, "centros": float((v & dentro).sum() / n_dentro) if n_dentro else 0.0,
                "achadas_ao_acaso": grandes_sorteadas * parte, "achadas_na_celula": float(grandes_sorteadas * (1.0 - np.exp(-lam)))}

    disco = [{"porte": nome, "raio": meia, **criterio(r >= meia)} for nome, meia in PORTES]
    pegada = []
    melhores = []
    for nome, meia in PORTES:
        k = int(round(meia / passo))
        c = cobertura(m, k)
        total_da_caixa = (2 * k + 1) ** 2
        for q in COBERTURAS:
            valido = m & (c >= int(np.ceil(q * total_da_caixa - 1e-9)))
            pegada.append({"porte": nome, "lado_blocos": (2 * k + 1) * passo, "cobertura": q, **criterio(valido)})
            if nome == PORTES[-1][0] and q == COBERTURAS[0]:
                # o melhor centro de cada mancha da grande com 80%: o de maior cobertura (a prancha desenha o quadrado ali)
                tem = np.unique(rot[valido])
                tem = tem[tem > 0]
                pos = ndimage.maximum_position(np.where(valido, c, -1), rot, tem) if len(tem) else []
                melhores = [{"linha": int(j), "coluna": int(i), "lado": (2 * k + 1) * passo, "toca_a_borda": bool(toca[t - 1])}
                            for (j, i), t in zip(pos, tem)]
            del valido
        del c
    ou_mais = []
    for i, t in enumerate(FAIXAS):
        sel = fx >= i
        ou_mais.append({"raio": t, "inteiras": int((sel & inteira).sum()), "por_100_km2": float(peso[sel].sum() * por_100),
                        "sem_a_correcao": float((sel & inteira).sum() * por_100), "maior_peso": float(peso[sel].max(initial=0.0)),
                        "tocam_a_borda": int((sel & toca).sum())})
    return {"passo": passo, "lado_km": [w * passo / 1000, h * passo / 1000], "area_km2": area_km2,
            "floresta": float(m.mean()), "margem_blocos": margem * passo,
            "area_interna_km2": dentro.size * passo * passo / 1e6, "floresta_interna": float(dentro.mean()) if dentro.size else 0.0,
            "fracao_com_raio": dict(zip(FAIXAS, fracao)), "manchas": n, "faixas": faixas, "ou_mais": ou_mais,
            "grandes_no_mundo": ou_mais[-1]["por_100_km2"] * MUNDO_KM * MUNDO_KM / 100.0,
            "maior_raio": float(rmax.max()) if n else 0.0,
            "grandes": assentos(r, rot, ids[fx == len(FAIXAS) - 1], rmax[fx == len(FAIXAS) - 1], toca[fx == len(FAIXAS) - 1]),
            "disco": disco, "pegada": pegada, "grandes_pela_pegada": melhores, "grandes_sorteadas": grandes_sorteadas,
            "raio": r}


def assentos(r, rot, ids, rmax, toca):
    """O ponto de maior raio de cada mancha da lista (a linha, a coluna), com o raio e se ela toca a borda: onde o disco cabe."""
    pos = ndimage.maximum_position(r, rot, ids) if len(ids) else []
    return [{"linha": int(j), "coluna": int(i), "raio": float(q), "toca_a_borda": bool(t)} for (j, i), q, t in zip(pos, rmax, toca)]


def br(v, casas=1):
    """O numero no jeito do doc: o ponto do milhar e a virgula decimal."""
    return f"{v:,.{casas}f}".replace(",", "\0").replace(".", ",").replace("\0", ".")


def imprimir(nome, o, info):
    print(f"\n  {nome}: {br(o['lado_km'][0])} x {br(o['lado_km'][1])} km ({br(o['area_km2'])} km²) a cada {o['passo']} blocos; "
          f"a Floresta {br(100 * o['floresta'])}% da área")
    print(f"     o /dd biomas: {info['ladrilhos']} ladrilhos em {br(info['tempo_ms'] / 1000)} s; a regra do lab (o clima do CSV) e a fonte "
          f"do jogo (o PNG) diferem em {info['diferentes']} de {br(info['comparados'], 0)} pontos; {info['do_csv']} pontos do "
          f"marcador saíram do CSV")
    print(f"     a fração da Floresta com o raio inscrito de X ou mais (a área interna: {br(o['area_interna_km2'])} km², sem os "
          f"{o['margem_blocos']} blocos da borda; a Floresta {br(100 * o['floresta_interna'])}% dela):")
    print("        " + " · ".join(f"{t}: {br(100 * f)}%" for t, f in o["fracao_com_raio"].items()))
    print(f"     as manchas ({o['manchas']}; a faixa pelo maior raio dentro de cada uma; por 100 km² pelas inteiras, com a correção da borda):")
    print(f"        {'faixa':24s} {'inteiras':>8s} {'por 100 km²':>12s} {'tocam a borda':>14s} {'a parte da Floresta':>20s}")
    for f in o["faixas"]:
        print(f"        {f['faixa']:24s} {f['inteiras']:8d} {br(f['por_100_km2'], 2):>12s} {f['tocam_a_borda']:14d} "
              f"{br(100 * f['parte_da_floresta']) + '%':>20s}")
    print("        ou mais: " + " · ".join(f"{q['raio']}: {br(q['por_100_km2'], 2)} (sem a correção {br(q['sem_a_correcao'], 2)}; o maior "
                                          f"peso {br(q['maior_peso'], 2)}; {q['inteiras']} + {q['tocam_a_borda']} na borda)"
                                          for q in o["ou_mais"]))
    print(f"     as grandes (o raio 250) num mundo de {MUNDO_KM:.0f} x {MUNDO_KM:.0f} km, pela densidade: {br(o['grandes_no_mundo'])}; "
          f"o maior raio medido: {br(o['maior_raio'], 0)} blocos")
    print(f"     OS DOIS CRITÉRIOS (as manchas onde o porte cabe; as achadas da grande com {br(o['grandes_sorteadas'])} sorteadas por mundo):")
    print(f"        {'critério':36s} {'inteiras':>8s} {'borda':>6s} {'por 100 km²':>12s} {'sem a corr.':>11s} {'por mundo':>10s} "
          f"{'parte da Fl.':>12s} {'centros':>8s} {'acaso':>6s} {'célula':>7s}")
    linhas = [(f"{d['porte']}: o disco de {d['raio']} todo", d) for d in o["disco"]]
    linhas += [(f"{q['porte']}: o quadrado de {q['lado_blocos']} com {q['cobertura']:.0%}", q) for q in o["pegada"]]
    for nome, d in sorted(linhas, key=lambda x: [p for p, _ in PORTES].index(x[1]["porte"])):
        grande = d["porte"] == PORTES[-1][0]
        print(f"        {nome:36s} {d['inteiras']:8d} {d['tocam_a_borda']:6d} {br(d['por_100_km2'], 2):>12s} {br(d['sem_a_correcao'], 2):>11s} "
              f"{br(d['por_mundo'], 1):>10s} {br(100 * d['parte_da_floresta']) + '%':>12s} {br(100 * d['centros'], 2) + '%':>8s} "
              f"{br(d['achadas_ao_acaso'], 2) if grande else '':>6s} {br(d['achadas_na_celula'], 2) if grande else '':>7s}")


def prancha(medidas, arquivo, reducao=4):
    """A mascara da Floresta pintada pela faixa do raio, as sementes lado a lado. Cada pixel junta reducao x reducao pontos e mostra o
    maior raio deles (o nucleo grande nao some na reducao); fora da Floresta, o fundo claro; o retangulo e' a area interna."""
    from PIL import Image, ImageDraw, ImageFont
    cores = ["#efe0bf", "#e3bd7c", "#d3964c", "#b4692a", "#86421a", "#4a1f0a"]
    AZUL = (31, 95, 191)
    VERDE = (20, 140, 70)
    fundo, papel, tinta = (238, 236, 231), (255, 255, 255), (40, 40, 40)
    try:
        fonte = ImageFont.truetype("arial.ttf", 22)
        miuda = ImageFont.truetype("arial.ttf", 18)
    except OSError:
        fonte = miuda = ImageFont.load_default()
    paineis = []
    for nome, o in medidas:
        r = o["raio"]
        h, w = (r.shape[0] // reducao) * reducao, (r.shape[1] // reducao) * reducao
        rr = r[:h, :w].reshape(h // reducao, reducao, w // reducao, reducao).max(axis=(1, 3))
        rgb = np.empty(rr.shape + (3,), dtype=np.uint8)
        rgb[:] = fundo
        fx = faixa(rr)
        for b in range(-1, len(FAIXAS)):
            c = cores[b + 1]
            rgb[(rr > 0) & (fx == b)] = tuple(int(c[k:k + 2], 16) for k in (1, 3, 5))
        img = Image.fromarray(rgb)
        d = ImageDraw.Draw(img)
        mg = o["margem_blocos"] / o["passo"] / reducao
        d.rectangle([mg, mg, img.width - 1 - mg, img.height - 1 - mg], outline=(90, 90, 90), width=1)
        for g in o["grandes_pela_pegada"]:   # o quadrado da grande com 80% de Floresta: o melhor centro de cada mancha
            cx, cy, ll = (g["coluna"] + 0.5) / reducao, (g["linha"] + 0.5) / reducao, g["lado"] / 2 / o["passo"] / reducao
            d.rectangle([cx - ll, cy - ll, cx + ll, cy + ll], outline=VERDE, width=2)
        for g in o["grandes"]:   # o disco da grande: o maior que cabe em cada mancha de 250 ou mais
            cx, cy, rr_ = (g["coluna"] + 0.5) / reducao, (g["linha"] + 0.5) / reducao, g["raio"] / o["passo"] / reducao
            d.ellipse([cx - rr_, cy - rr_, cx + rr_, cy + rr_], outline=AZUL, width=3)
        paineis.append((nome, o, img))
    pw, ph = paineis[0][2].size
    topo, base, gap = 92, 150, 30
    folha = Image.new("RGB", (gap + len(paineis) * (pw + gap), topo + ph + base), papel)
    d = ImageDraw.Draw(folha)
    for k, (nome, o, img) in enumerate(paineis):
        x = gap + k * (pw + gap)
        folha.paste(img, (x, topo))
        d.text((x, 12), nome, fill=tinta, font=fonte)
        g80 = next(q for q in o["pegada"] if q["porte"] == PORTES[-1][0] and q["cobertura"] == COBERTURAS[0])
        gd = o["disco"][-1]
        d.text((x, 40), f"a Floresta {br(100 * o['floresta'])}% de {br(o['area_km2'], 0)} km²; o maior raio {br(o['maior_raio'], 0)} blocos",
               fill=tinta, font=miuda)
        d.text((x, 62), f"a grande cabe em {gd['inteiras']} + {gd['tocam_a_borda']} manchas pelo disco todo na Floresta e em "
                        f"{g80['inteiras']} + {g80['tocam_a_borda']} pela pegada com 80% (+ as da borda)", fill=tinta, font=miuda)
        km5 = 5000 / o["passo"] / reducao
        y = topo + ph + 14
        d.rectangle([x, y, x + km5, y + 8], fill=tinta)
        d.text((x + km5 + 10, y - 6), f"5 km · {br(o['lado_km'][0])} x {br(o['lado_km'][1])} km a cada {o['passo']} blocos",
               fill=tinta, font=miuda)
    y = topo + ph + 50
    x = gap
    for c, rot in zip(cores, NOMES_DAS_FAIXAS):
        d.rectangle([x, y, x + 22, y + 22], fill=c, outline=(120, 120, 120))
        d.text((x + 30, y), rot, fill=tinta, font=miuda)
        x += 34 + int(d.textlength(rot, font=miuda)) + 24
    d.ellipse([x, y, x + 22, y + 22], outline=AZUL, width=3)
    d.text((x + 30, y), "o disco da grande", fill=tinta, font=miuda)
    x += 34 + int(d.textlength("o disco da grande", font=miuda)) + 24
    d.rectangle([x, y, x + 22, y + 22], outline=VERDE, width=2)
    d.text((x + 30, y), "a pegada da grande com 80%", fill=tinta, font=miuda)
    d.text((gap, y + 38), "a cor: o raio inscrito em blocos (o maior disco que cabe na Floresta com o centro ali); o retângulo: a área "
                          "interna; fora da Floresta, o fundo claro", fill=tinta, font=miuda)
    d.text((gap, y + 62), "o círculo azul: o maior disco de cada mancha de 250 ou mais; o quadrado verde: a pegada de 504 com 80% de "
                          "Floresta ou mais (a regra da P38), no melhor centro de cada mancha", fill=tinta, font=miuda)
    folha.save(arquivo, quality=85, optimize=True)
    return folha.size


def principal_oferta(args):
    saida, prefixos, prancha_em, json_em = args[0], [], None, None
    resto = iter(args[1:])
    for a in resto:
        if a == "--prancha":
            prancha_em = next(resto)
        elif a == "--json":
            json_em = next(resto)
        else:
            prefixos.append(a)
    medidas, resumo = [], {}
    for p in prefixos:
        grade, passo, info = juntar(saida, p)
        o = oferta(grade == FLORESTA, passo)
        imprimir(p, o, info)
        s = p.split("_", 1)[1]
        medidas.append((f"a semente {s}" + (f" ({SEMENTES[s]})" if s in SEMENTES else ""), o))
        resumo[p] = {**info, **{k: v for k, v in o.items() if k != "raio"}}
    if prancha_em:
        print(f"\n  a prancha: {prancha_em} {prancha(medidas, prancha_em)}")
    if json_em:
        with open(json_em, "w", encoding="utf-8") as f:
            json.dump(resumo, f, ensure_ascii=False, indent=1, default=str)


if __name__ == "__main__" and len(sys.argv) > 1 and sys.argv[1] == "--oferta":
    principal_oferta(sys.argv[2:])
    sys.exit(0)

if __name__ == "__main__":
    grade, passo = carregar(sys.argv[1])
    print(f"  amostra: {grade.shape[1]}x{grade.shape[0]} pontos a cada {passo} blocos "
          f"({grade.shape[1] * passo / 1000:.0f}x{grade.shape[0] * passo / 1000:.0f} km)")
    print("  area: " + " · ".join(f"{nome} {100 * (grade == b).mean():.1f}%" for b, nome in enumerate(NOMES)))
    tr = travessias(grade, passo)
    print(f"\n  ANDANDO EM LINHA RETA: o bioma muda a cada {np.median(tr):.0f} blocos (mediana); "
          f"media {tr.mean():.0f}; 25% dos trechos tem menos de {np.percentile(tr, 25):.0f}")
    print(f"     = {np.median(tr) / ANDANDO:.0f} s andando, {np.median(tr) / CORRENDO:.0f} s correndo (mediana)")
    for b, nome in enumerate(NOMES):
        sub = []
        for linha in list(grade) + list(grade.T):
            mudou = np.flatnonzero(np.diff(linha)) + 1
            bordas = np.concatenate(([0], mudou, [len(linha)]))
            for i in range(1, len(bordas) - 2):
                if linha[bordas[i]] == b:
                    sub.append((bordas[i + 1] - bordas[i]) * passo)
        if sub:
            print(f"     {nome:18s} travessia mediana {np.median(sub):5.0f} blocos ({np.median(sub) / ANDANDO:4.0f} s andando)")
    print("\n  DA TORRE (manchas de bioma no campo de visao, contando repeticoes):")
    for chunks in (12, 16, 32):
        m = manchas_na_visao(grade, passo, chunks * 16)
        print(f"     renderizacao {chunks:2d} chunks (raio {chunks * 16} blocos): mediana {np.median(m):.0f} manchas "
              f"(de {np.percentile(m, 10):.0f} a {np.percentile(m, 90):.0f})")
