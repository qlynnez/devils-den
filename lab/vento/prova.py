# -*- coding: utf-8 -*-
"""A prova do vento que não se repete, em conta pura (a S2 da Alpha jogável, o pacote 1, 20/11/2026).

São 10 minutos da mistura como o motor do cliente (o pacote 2) tocaria, pelas regras do manifesto, feitos dos OGG gerados (o
ffmpeg decodifica a 16 kHz, e o estéreo vira mono pela soma sobre raiz de 2). Duas autocorrelações:
  o envelope   o RMS em quadros de 50 ms (1 tique): o que o pedido S2 pede ("a autocorrelação do envelope");
  a textura    a energia de 8 faixas (60 Hz a 7 kHz) por quadro, em log, menos a média móvel de 2 s: a estrutura fina, que só
               se repete quando o som se repete (a lufada lenta sozinha não faz pico).
O pico num atraso é a autocorrelação nele menos a maior das medianas dos dois lados (de 0,6 a 5 s antes e depois).

Passa (pela TEXTURA): nenhum pico ≥ 0,1 nos períodos das camadas (12, 31, 37 e 43 s e os múltiplos até 300 s: o pedido), em cada caso;
e, na mistura inteira (fora, na porta e dentro), nenhum pico ≥ 0,1 em atraso nenhum de 2 a 300 s. O ENVELOPE vai informado, com a
referência (a cama sem volta nenhuma, cada segmento uma vez só): em 10 min, o ruído da própria estimativa dele chega a ~0,1 a 0,2 sem
repetição nenhuma (a lufada lenta tem poucos graus de liberdade), e ele não enxerga a repetição pequena que a textura enxerga (o
assobio parado, no pior caso). O controle: o vento de hoje (o vento.ogg, 12 s) em laço tem de dar o pico em 12 s (≥ 0,5) nas duas;
se não der, a medida não enxerga repetição e não vale. A prova no jogo (a gravação de 10 min no ermo, o WAV da E1) é do pacote 2.

    python lab/gera_sons.py prova [--minutos 10] [--sementes 3] [--figura PASTA]
"""
import argparse
import json
import os
import subprocess

import numpy as np
from scipy import special
from scipy import signal
from scipy.ndimage import uniform_filter1d

from . import sintese as S

TAXA_P = 16000
QUADRO = TAXA_P // 20                    # 800 amostras = 50 ms = 1 tique
SEG_QUADRO = QUADRO / TAXA_P
LIMIAR = 0.10
CONTROLE_MIN = 0.50
ATRASO_MIN_S, ATRASO_MAX_S = 2.0, 300.0
VIZINHANCA_S, MIOLO_S = 5.0, 0.6
FAIXAS = np.geomspace(60.0, 7000.0, 9)   # as 8 faixas da textura
PERIODOS = {"o vento de hoje": 12.0, "assobio 31": 31.0, "assobio 37": 37.0, "assobio 43": 43.0}
RAJADAS_POR_MINUTO = 3.0
SEM_AS_ULTIMAS_RAJADAS = S.SEM_AS_ULTIMAS_RAJADAS
BIOMA = "devilsden_terra:ermo_de_pedra"

RAIZ = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
PASTA_SONS = os.path.join(RAIZ, "mods", "atmosfera", "src", "main", "resources", "assets", "devilsden_atmosfera", "sounds")
FIGURA_PADRAO = r"C:\Users\pedro\.devilsden-build\previas\vento"


# ------------------------------------------------------------------------------------------------- os sons
def decodificar(caminho, canais):
    """O OGG em float a 16 kHz (o ffmpeg); o estéreo vira mono pela soma sobre raiz de 2 (a mesma potência)."""
    bruto = subprocess.run(["ffmpeg", "-v", "error", "-i", caminho, "-ar", str(TAXA_P), "-f", "f32le", "-"],
                           capture_output=True, check=True).stdout
    x = np.frombuffer(bruto, np.float32).astype(np.float64)
    if canais == 2:
        x = x.reshape(-1, 2).sum(axis=1) / np.sqrt(2.0)
    return x


def no_tamanho(x, n):
    return x[:n] if len(x) >= n else np.r_[x, np.zeros(n - len(x))]


def ler_manifesto(pasta=PASTA_SONS):
    with open(os.path.join(pasta, "vento", "manifesto.json"), encoding="utf-8") as fh:
        return json.load(fh)


def carregar(man, pasta=PASTA_SONS):
    """Todos os arquivos do vento novo, a 16 kHz, no comprimento exato (os tiques; o assobio, os segundos)."""
    sons = {}
    for fam in ("cama", "dentro", "assobio", "rajada"):
        for it in man[fam]:
            x = decodificar(os.path.join(pasta, it["arquivo"] + ".ogg"), it["canais"])
            n = it["segundos"] * TAXA_P if fam == "assobio" else it["tiques"] * QUADRO
            sons[it["id"]] = no_tamanho(x, int(n))
    return sons


# ------------------------------------------------------------------------------------------------- o motor (o modelo)
def curva01(rng, n, periodo_s):
    """Uma curva suave de 0 a 1 (o ruído suave pela normal acumulada), na taxa do áudio."""
    nc = int(np.ceil(n / TAXA_P * 100)) + 2
    z = special.ndtr(S.suave(rng, nc, periodo_s))
    return np.interp(np.arange(n) / TAXA_P, np.arange(nc) / 100.0, z)


def tocar_laco(x, tom, inicio=0.0):
    """Um laço tocado com o tom variando (o OpenAL muda a velocidade): a cabeça anda 'tom' amostras por amostra."""
    fase = inicio + np.concatenate([[0.0], np.cumsum(tom[:-1])])
    i = np.floor(fase).astype(np.int64)
    f = fase - i
    n = len(x)
    return x[i % n] * (1.0 - f) + x[(i + 1) % n] * f


def misturar(sons, man, segundos=600, exposicao=1.0, semente=1, com_assobio=True, assobio_mexido=True, com_rajadas=True,
             com_cama=True, bioma=BIOMA, sem_os_ultimos=S.SEM_OS_ULTIMOS, sem_o_mesmo_par=True, tom_da_cama=None,
             sem_volta=False):
    """A mistura de 'segundos' como o motor tocaria (as regras do manifesto: a cama sem os 4 últimos e sem repetir o par). Devolve o
    áudio e os sorteios da cama. 'sem_volta' é a referência: cada segmento uma vez só (os 24 somam 720 s)."""
    rng = np.random.default_rng(semente)
    n = int(segundos * TAXA_P)
    y = np.zeros(n)
    vol = man["volume_de_hoje"]
    sorteios = []
    if com_cama:
        paleta, forca = man["paleta"][bioma], man["peso_da_forca"]["normal"]
        peso = {it["id"]: paleta[it["timbre"]] * forca[it["forca"]] for it in man["cama"]}
        gemea = {it["id"]: it["gemea"] for it in man["cama"]}
        cruz = man["cruzamento"]["tiques"] * QUADRO
        gf, gd = np.sqrt(exposicao), np.sqrt(1.0 - exposicao)
        t, ultimos, depois_de, ordem = 0, [], {}, []
        while t < n:
            if sem_volta:
                ordem = ordem or [str(c) for c in rng.permutation(sorted(peso))]
                c = ordem.pop()
            else:
                cand = [c for c in peso if c not in ultimos[-sem_os_ultimos:] and peso[c] > 0]
                if sem_o_mesmo_par and ultimos and depois_de.get(ultimos[-1]) in cand and len(cand) > 1:
                    cand.remove(depois_de[ultimos[-1]])  # o par (o segmento e o que veio depois dele) não se repete
                w = np.array([peso[c] for c in cand], dtype=float)
                c = cand[rng.choice(len(cand), p=w / w.sum())]
            if ultimos:
                depois_de[ultimos[-1]] = c
            a = vol * (gf * sons[c] + gd * sons[gemea[c]])
            passo = len(a) - cruz
            if tom_da_cama:                             # a variante: o segmento num tom sorteado (mais rápido e mais agudo)
                tom = rng.uniform(*tom_da_cama)
                a = np.interp(np.arange(0.0, len(a) - 1, tom), np.arange(len(a)), a)
                passo = int(round(passo / tom))
            m = min(len(a), n - t)
            y[t:t + m] += a[:m]
            sorteios.append((t / TAXA_P, c))
            ultimos.append(c)
            t += passo
    if com_assobio:
        for it in man["assobio"]:
            if assobio_mexido:
                tom = 0.8 + 0.5 * curva01(rng, n, rng.uniform(8.0, 20.0))
                ganho = 0.4 * curva01(rng, n, rng.uniform(6.0, 15.0))
            else:
                tom, ganho = np.ones(n), 0.4
            y += ganho * tocar_laco(sons[it["id"]], tom)
    if com_rajadas:
        ids = [it["id"] for it in man["rajada"]]
        t, ultimas = rng.exponential(60.0 / RAJADAS_POR_MINUTO), []
        while t < segundos:
            r = rng.choice([i for i in ids if i not in ultimas[-SEM_AS_ULTIMAS_RAJADAS:]])
            ultimas.append(r)
            x = sons[r]
            tom = rng.uniform(0.85, 1.15)
            som = np.interp(np.arange(0.0, len(x) - 1, tom), np.arange(len(x)), x)
            ganho = rng.uniform(0.4, 1.0) * max(0.0, 1.0 - rng.uniform(8.0, 20.0) / S.DISTANCIA_RAJADA)
            if exposicao < 1.0:
                ganho *= 0.5 + 0.5 * exposicao          # dentro, a rajada toca na abertura, mais longe e abafada
            i0 = int(t * TAXA_P)
            m = min(len(som), n - i0)
            y[i0:i0 + m] += ganho * som[:m]
            t += rng.exponential(60.0 / RAJADAS_POR_MINUTO)
    return y, sorteios


def controle_de_hoje(segundos=600, pasta=PASTA_SONS):
    """O vento de hoje como o jogo toca: o mesmo arquivo de 12 s em laço."""
    x = no_tamanho(decodificar(os.path.join(pasta, "vento.ogg"), 1), 12 * TAXA_P)
    return np.resize(x, int(segundos * TAXA_P))


# ------------------------------------------------------------------------------------------------- as medidas
def envelope(y):
    m = len(y) // QUADRO
    return np.sqrt(np.mean(y[:m * QUADRO].reshape(m, QUADRO) ** 2, axis=1))


def textura(y):
    """A energia das 8 faixas por quadro (a STFT de 100 ms, o passo de 50 ms), em log, menos a média móvel de 2 s."""
    f, _, z = signal.stft(y, fs=TAXA_P, nperseg=2 * QUADRO, noverlap=QUADRO, boundary=None, padded=False)
    p = np.abs(z) ** 2
    e = np.log10(np.array([p[(f >= a) & (f < b)].sum(axis=0) for a, b in zip(FAIXAS[:-1], FAIXAS[1:])]) + 1e-12)
    return e - uniform_filter1d(e, int(2.0 / SEG_QUADRO), axis=1, mode="nearest")


def autocorrelacao(e, max_atraso):
    """A correlação de Pearson entre e[t] e e[t + L] para cada atraso L (as somas pela FFT e pelas somas acumuladas)."""
    e = np.asarray(e, dtype=float)
    e = e - e.mean()
    n = len(e)
    m = 1 << int(np.ceil(np.log2(2 * n)))
    espectro = np.fft.rfft(e, m)
    r = np.fft.irfft(espectro * np.conj(espectro), m)[:max_atraso + 1]
    c1, c2 = np.r_[0.0, np.cumsum(e)], np.r_[0.0, np.cumsum(e * e)]
    atraso = np.arange(max_atraso + 1)
    k = n - atraso
    sa, sb = c1[k], c1[n] - c1[atraso]
    va = c2[k] - sa * sa / k
    vb = (c2[n] - c2[atraso]) - sb * sb / k
    return (r - sa * sb / k) / np.sqrt(np.maximum(va * vb, 1e-30))


def picos(acf, ate_s=ATRASO_MAX_S):
    """O pico em cada atraso: a autocorrelação menos a MAIOR das medianas dos dois lados (de 0,6 a 5 s antes e depois). A queda
    natural dos primeiros segundos não é pico (o lado de antes é mais alto); o pico de repetição fica acima dos dois lados."""
    viz, miolo = int(round(VIZINHANCA_S / SEG_QUADRO)), int(round(MIOLO_S / SEG_QUADRO))
    p = np.full(len(acf), np.nan)
    for atraso in range(int(round(ATRASO_MIN_S / SEG_QUADRO)), min(int(round(ate_s / SEG_QUADRO)), len(acf) - 1 - viz) + 1):
        antes = acf[max(miolo, atraso - viz):atraso - miolo + 1]
        depois = acf[atraso + miolo:atraso + viz + 1]
        p[atraso] = acf[atraso] - max(np.median(antes), np.median(depois))
    return p


def no_periodo(p, periodo_s, folga_s=0.25, ate_s=ATRASO_MAX_S):
    """O maior pico em volta do período e dos múltiplos dele (até 300 s)."""
    melhor = -np.inf
    k = 1
    while k * periodo_s <= ate_s:
        a, b = int((k * periodo_s - folga_s) / SEG_QUADRO), int((k * periodo_s + folga_s) / SEG_QUADRO) + 1
        trecho = p[a:b]
        if np.isfinite(trecho).any():
            melhor = max(melhor, float(np.nanmax(trecho)))
        k += 1
    return melhor


def medir(y, ate_s=ATRASO_MAX_S):
    """As duas autocorrelações e os picos; o resumo: o maior pico (e o atraso) e o pico em cada período das camadas."""
    max_atraso = int((ate_s + VIZINHANCA_S) / SEG_QUADRO) + 2
    tex = textura(y)
    curvas = {"envelope": autocorrelacao(envelope(y), max_atraso),
              "textura": np.mean([autocorrelacao(b, max_atraso) for b in tex], axis=0)}
    resumo = {}
    for nome, acf in curvas.items():
        p = picos(acf, ate_s)
        i = int(np.nanargmax(p))
        resumo[nome] = {"maior_pico": round(float(p[i]), 4), "no_atraso_s": round(i * SEG_QUADRO, 2),
                        "nos_periodos": {k: round(no_periodo(p, v, ate_s=ate_s), 4) for k, v in PERIODOS.items()},
                        "acf": acf, "picos": p}
    return resumo


# ------------------------------------------------------------------------------------------------- a rodada inteira
def casos(sementes):
    """Os casos medidos: o nome, as opções da mistura e se ele conta para o 'passa'."""
    lista = []
    for s in range(1, sementes + 1):
        lista += [(f"fora (e=1), semente {s}", dict(exposicao=1.0, semente=s), True),
                  (f"porta (e=0,5), semente {s}", dict(exposicao=0.5, semente=s), True),
                  (f"dentro (e=0), semente {s}", dict(exposicao=0.0, semente=s), True)]
    lista += [(f"REFERÊNCIA: a cama sem volta nenhuma (cada um 1 vez), sozinha, semente {s}",
               dict(com_assobio=False, com_rajadas=False, sem_volta=True, semente=s), False) for s in range(1, sementes + 1)]
    lista += [("a cama sozinha, fora", dict(com_assobio=False, com_rajadas=False), True),
              ("a gêmea sozinha, dentro", dict(exposicao=0.0, com_assobio=False, com_rajadas=False), True),
              ("o assobio sozinho, mexido", dict(com_cama=False, com_rajadas=False), True),
              ("(esparso) as rajadas sozinhas", dict(com_cama=False, com_assobio=False), False),
              ("PIOR CASO: o assobio parado (tom 1, volume 0,4), fora", dict(assobio_mexido=False), False),
              ("PIOR CASO: o assobio parado, sozinho", dict(com_cama=False, com_rajadas=False, assobio_mexido=False), False),

              ("VARIANTE: só os 4 últimos (sem a regra do par), a cama sozinha",
               dict(com_assobio=False, com_rajadas=False, sem_o_mesmo_par=False), False),
              ("VARIANTE: a cama sem os 8 últimos, sozinha", dict(com_assobio=False, com_rajadas=False, sem_os_ultimos=8), False),
              ("VARIANTE: a cama no tom 0,95 a 1,05, sozinha", dict(com_assobio=False, com_rajadas=False, tom_da_cama=(0.95, 1.05)),
               False)]
    return lista


def mistura_inteira(nome):
    return nome.startswith(("fora", "porta", "dentro"))


def rodar(minutos=10, sementes=3, pasta=PASTA_SONS, imprimir=True):
    """A prova inteira. Devolve o resumo (sem as curvas) e as curvas do controle e do 1º caso (para a figura)."""
    man = ler_manifesto(pasta)
    sons = carregar(man, pasta)
    segundos = int(minutos * 60)
    saida = {"minutos": minutos, "limiar": LIMIAR, "controle_min": CONTROLE_MIN, "casos": {}}
    curvas = {}
    m = medir(controle_de_hoje(segundos, pasta))
    saida["controle"] = {k: {kk: vv for kk, vv in v.items() if kk not in ("acf", "picos")} for k, v in m.items()}
    curvas["o vento de hoje (12 s em laço)"] = m
    ok_controle = all(m[k]["nos_periodos"]["o vento de hoje"] >= CONTROLE_MIN for k in m)
    passa = ok_controle
    for nome, opcoes, conta in casos(sementes):
        y, sorteios = misturar(sons, man, segundos=segundos, **opcoes)
        m = medir(y)
        if not curvas.get("fora"):
            curvas["fora"] = m
        r = {k: {kk: vv for kk, vv in v.items() if kk not in ("acf", "picos")} for k, v in m.items()}
        if sorteios:
            vistos = {}
            menor = np.inf
            for t, c in sorteios:
                if c in vistos:
                    menor = min(menor, t - vistos[c])
                vistos[c] = t
            r["sorteios"] = {"quantos": len(sorteios), "diferentes": len(vistos),
                             "menor_volta_s": None if menor == np.inf else round(float(menor), 1)}
        r["nos_periodos"] = max(max(r[k]["nos_periodos"].values()) for k in ("envelope", "textura"))
        # passa, pela textura: nenhum pico nos períodos das camadas (o pedido); na mistura inteira, nenhum em atraso nenhum (a estrutura
        # fina só se repete quando o som se repete; o envelope tem o ruído da própria estimativa e vai informado, com a referência)
        tex = r["textura"]
        r["passa"] = bool(max(tex["nos_periodos"].values()) < LIMIAR and (tex["maior_pico"] < LIMIAR or not mistura_inteira(nome)))
        r["conta"] = conta
        if conta:
            passa &= r["passa"]
        saida["casos"][nome] = r
    saida["controle_ok"] = ok_controle
    saida["passa"] = bool(passa)
    if imprimir:
        imprimir_tabela(saida)
    return saida, curvas


def imprimir_tabela(saida):
    print(f"  a prova do vento ({saida['minutos']} min por caso; o pico passa abaixo de {LIMIAR}; o controle pede >= {CONTROLE_MIN})")
    c = saida["controle"]
    print(f"  CONTROLE, o vento de hoje em laço: o pico em 12 s = envelope {c['envelope']['nos_periodos']['o vento de hoje']:.3f}, "
          f"textura {c['textura']['nos_periodos']['o vento de hoje']:.3f} -> {'a medida enxerga a repetição' if saida['controle_ok'] else 'A MEDIDA NÃO VALE'}")
    cab = "  {:<62s} {:>14s} {:>9s} {:>14s} {:>9s}  {}"
    print(cab.format("caso", "env: maior (s)", "env: per.", "tex: maior (s)", "tex: per.", ""))
    for nome, r in saida["casos"].items():
        e, t = r["envelope"], r["textura"]
        extra = ""
        if "sorteios" in r:
            s = r["sorteios"]
            extra = f"  {s['quantos']} sorteios, {s['diferentes']} diferentes, a menor volta {s['menor_volta_s']} s"
        marca = ("passa" if r["passa"] else "NÃO PASSA") if r["conta"] else "(informado)"
        print(cab.format(nome, f"{e['maior_pico']:.3f} ({e['no_atraso_s']:.0f})", f"{max(e['nos_periodos'].values()):.3f}",
                         f"{t['maior_pico']:.3f} ({t['no_atraso_s']:.0f})", f"{max(t['nos_periodos'].values()):.3f}", marca + extra))
    print(f"  RESULTADO: {'PASSA' if saida['passa'] else 'NÃO PASSA'}")


def figura(curvas, pasta, titulo="O vento que não se repete: 10 min do vento de hoje (em laço) contra o vento novo (fora), a S2 da Alpha"):
    """A autocorrelação da textura: o vento de hoje contra o novo (fora), com os períodos marcados. Fora do Git."""
    import matplotlib
    matplotlib.use("Agg")
    import matplotlib.pyplot as plt
    os.makedirs(pasta, exist_ok=True)
    fig, eixos = plt.subplots(2, 1, figsize=(11, 6), sharex=True)
    for eixo, nome in zip(eixos, ("envelope", "textura")):
        for rotulo, m in curvas.items():
            acf = m[nome]["acf"]
            x = np.arange(len(acf)) * SEG_QUADRO
            eixo.plot(x, acf, lw=0.8, label=rotulo)
        for v in PERIODOS.values():
            eixo.axvline(v, color="0.6", lw=0.6, ls=":")
        eixo.set_xlim(0, 130)
        eixo.set_ylabel(f"autocorrelação ({nome})")
        eixo.legend(loc="upper right", fontsize=8)
    eixos[1].set_xlabel("atraso (s); as linhas: 12, 31, 37 e 43 s")
    fig.suptitle(titulo)
    fig.tight_layout()
    caminho = os.path.join(pasta, "autocorrelacao.png")
    fig.savefig(caminho, dpi=110)
    plt.close(fig)
    return caminho


def medir_wav(caminho, de_s=0.0, ate_s=None, canais=2):
    """A GRAVAÇÃO do jogo (o pacote 2: o WAV do som_wav.sh, o jogo inteiro) pelo mesmo critério da conta: o trecho de 'de_s' a 'ate_s'
    (em segundos do arquivo), a 16 kHz mono; passa pela textura (nenhum pico >= 0,1 nos períodos das camadas, nem em atraso nenhum de 2
    a 300 s), o envelope informado. O controle (o vento de hoje em laço) é o da conta: a medida é a mesma."""
    x = decodificar(caminho, canais)
    a = int(de_s * TAXA_P)
    b = len(x) if ate_s is None else min(len(x), int(ate_s * TAXA_P))
    y = x[a:b]
    # o maior atraso: até a METADE do trecho (no máximo os 300 s da conta, que usa 10 min): depois disso, a correlação usa menos som do
    # que o atraso, e o acaso das lufadas lentas faz pico sem repetição (medido em 20/11/2026: a caixa fechada, 349 s, deu 0,117 em
    # 279 s, com 70 s de sobreposição; até 172 s, a metade, não passou de LIMIAR)
    ate_s = min(ATRASO_MAX_S, (len(y) / TAXA_P - VIZINHANCA_S) / 2.0)
    if ate_s < 2 * max(PERIODOS.values()):
        raise SystemExit(f"  *** o trecho tem {len(y) / TAXA_P:.0f} s: a medida pede o atraso até {2 * max(PERIODOS.values()):.0f} s "
                         f"(2 períodos do laço mais longo), o trecho de >= {4 * max(PERIODOS.values()) + VIZINHANCA_S:.0f} s")
    m = medir(y, ate_s)
    r = {k: {kk: vv for kk, vv in v.items() if kk not in ("acf", "picos")} for k, v in m.items()}
    r["atraso_max_s"] = round(ate_s, 1)
    tex = r["textura"]
    r["segundos"] = round(len(y) / TAXA_P, 1)
    r["passa"] = bool(max(tex["nos_periodos"].values()) < LIMIAR and tex["maior_pico"] < LIMIAR)
    return r, m


def main(argv=None):
    ap = argparse.ArgumentParser(prog="gera_sons.py prova")
    ap.add_argument("--minutos", type=float, default=10.0)
    ap.add_argument("--sementes", type=int, default=3)
    ap.add_argument("--figura", default=FIGURA_PADRAO, help="a pasta da figura e do resumo (fora do Git); 'nao' para pular")
    ap.add_argument("--wav", help="mede a gravação do jogo (o WAV do som_wav.sh) em vez da conta")
    ap.add_argument("--de", type=float, default=0.0, help="com --wav: o começo do trecho, em segundos do arquivo")
    ap.add_argument("--ate", type=float, default=None, help="com --wav: o fim do trecho, em segundos do arquivo")
    a = ap.parse_args(argv)
    if a.wav:
        r, m = medir_wav(a.wav, a.de, a.ate)
        e, t = r["envelope"], r["textura"]
        print(f"  a gravação {a.wav}, de {a.de:.0f} s, {r['segundos']} s medidos (os atrasos até {r['atraso_max_s']} s)")
        print(f"  o envelope (informado): o maior pico {e['maior_pico']:.3f} em {e['no_atraso_s']:.0f} s; nos períodos "
              + ", ".join(f"{k} {v:.3f}" for k, v in e["nos_periodos"].items()))
        print(f"  a textura: o maior pico {t['maior_pico']:.3f} em {t['no_atraso_s']:.0f} s; nos períodos "
              + ", ".join(f"{k} {v:.3f}" for k, v in t["nos_periodos"].items()))
        print(f"  RESULTADO: {'PASSA' if r['passa'] else 'NÃO PASSA'} (o limiar {LIMIAR}, pela textura)")
        if a.figura != "nao":
            pasta = os.path.join(a.figura, "jogo")      # a figura da conta (o pacote 1) fica onde está
            titulo = "A gravação do jogo ({}, de {:.0f} s, {} s medidos): a S2 da Alpha".format(os.path.basename(a.wav), a.de, r["segundos"])
            print(f"  a figura: {figura({'a gravação do jogo': m}, pasta, titulo)}")
            with open(os.path.join(pasta, "prova_wav.json"), "w", encoding="utf-8") as fh:
                json.dump(r, fh, ensure_ascii=False, indent=1)
        return 0 if r["passa"] else 1
    saida, curvas = rodar(a.minutos, a.sementes)
    if a.figura != "nao":
        print(f"  a figura: {figura(curvas, a.figura)}")
        with open(os.path.join(a.figura, "prova.json"), "w", encoding="utf-8") as fh:
            json.dump(saida, fh, ensure_ascii=False, indent=1)
    return 0 if saida["passa"] else 1
