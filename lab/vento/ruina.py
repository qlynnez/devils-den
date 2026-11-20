# -*- coding: utf-8 -*-
"""O humor das ruínas (a S2 da Alpha jogável, o pacote 2, a parte 2 declarada, o anel 3; 20/11/2026): o som do escuro dos interiores,
dos túneis e das cavernas, no lugar do `minecraft:ambient.cave` dos 5 biomas (o `mood_sound`: o jogo toca quando o jogador passa um bom
tempo no escuro total, a 2 blocos além de um bloco escuro sorteado em volta). Pedido S2 (a seção 4, o item 5): "os estalos da estrutura,
o entulho caindo longe, o vento pela fresta; por código (ruído); nada de gota d'água".

Só ruído (a lição o-som-organico-nao-sai-do-codigo): o ESTALO é um transiente (o concreto ou a viga que cede), não o rangido; o
ENTULHO são impactos curtos e o chiado do cascalho, abafados pela distância e espalhados pela sala; a FRESTA é uma faixa estreita de
ruído que incha e some (o vento passando por uma fenda), sem tom puro.

    python lab/gera_sons.py ruina      os OGG de sounds/ruina/ e o evento ruina.humor no sounds.json

Cada arquivo: mono, 22.050 Hz, Vorbis q4, sem `stream` (curto), uma semente `long` por arquivo (9701 a 9724), a loudness por tipo
conferida no OGG decodificado e o pico decodificado ≤ −0,5 dBFS (como o vento, o pacote 1).
"""
import numpy as np
from scipy import signal

from . import sintese as S

TAXA = S.TAXA
TIPOS = {"estalo": 8, "entulho": 8, "fresta": 8}
DURACAO = {"estalo": (0.8, 1.6), "entulho": (1.8, 3.4), "fresta": (2.4, 4.4)}
# o transiente tem o fator de crista alto: o estalo vai mais baixo para o pico caber (a loudness integrada mede o miolo)
ALVO = {"estalo": -28.0, "entulho": -23.0, "fresta": -24.0}
# o peso de cada arquivo no evento (o jogo sorteia um por vez): o estalo 40%, o entulho e a fresta 30% cada
PESO = {"estalo": 4, "entulho": 3, "fresta": 3}
ARQUIVO = (22050, 1, 4)
# o mood toca a 2 blocos além de um bloco escuro sorteado a até 8 blocos: com o 16 do jogo, a 10 blocos sobraria 37%
DISTANCIA = 24
SEMENTE_PLANO = 9700
EVENTO = "ruina.humor"
SUBTITULO = "subtitles.devilsden_atmosfera.ruina"


def plano():
    """Os 24 arquivos: o id, o tipo, o caminho no sounds.json e a semente (9701 a 9724)."""
    itens, k = [], 0
    for tipo, n in TIPOS.items():
        for i in range(n):
            k += 1
            itens.append({"id": f"{tipo}_{i + 1:02d}", "tipo": tipo, "arquivo": f"ruina/{tipo}_{i + 1:02d}",
                          "semente": SEMENTE_PLANO + k})
    return itens


def _norma(v):
    return v / (np.sqrt(np.mean(v * v)) + 1e-12)


def _sos(tipo, fc, ordem=2):
    return signal.butter(ordem, fc, btype=tipo, fs=TAXA, output="sos")


def _rabo(rng, n, rt60):
    """Uma resposta de sala curta (ruído com o decaimento de rt60 s): o espalhado do som longe, numa sala de concreto."""
    m = int(rt60 * TAXA)
    t = np.arange(m) / TAXA
    h = rng.standard_normal(m) * 10.0 ** (-3.0 * t / rt60)
    h = signal.sosfilt(_sos("lowpass", rng.uniform(1800.0, 3500.0)), h)
    return h / (np.sqrt(np.sum(h * h)) + 1e-12)


def _fim_suave(x, entrada_s=0.002, saida_s=0.06):
    n = len(x)
    g = np.ones(n)
    a, b = int(entrada_s * TAXA), int(saida_s * TAXA)
    g[:a] = np.linspace(0.0, 1.0, a)
    g[n - b:] = np.cos(0.5 * np.pi * (np.arange(b) + 0.5) / b) ** 2
    return x * g


def estalo_bruto(item):
    """O estalo da estrutura: 1 a 3 rachas em sequência (o ruído de 2 a 6 ms), o corpo grave do baque (uma ressonância larga de 90 a
    260 Hz), o toque curto da peça (uma ressonância larga de 280 a 1.900 Hz, Q 3 a 8, que some em ~0,1 s), o eco curto da sala e, às
    vezes, o pó que escorre depois."""
    rng = np.random.default_rng(item["semente"])
    n = int(rng.uniform(*DURACAO["estalo"]) * TAXA)
    rachas = np.zeros(n)
    t = rng.uniform(0.03, 0.12)
    for _ in range(int(rng.choice([1, 1, 2, 2, 3]))):
        m = int(rng.uniform(0.002, 0.006) * TAXA)
        i = int(t * TAXA)
        if i + m >= n:
            break
        rachas[i:i + m] += rng.uniform(0.5, 1.0) * rng.standard_normal(m) * np.exp(-np.arange(m) / (m / 4.0))
        t += rng.uniform(0.02, 0.22)
    fr = rng.uniform(280.0, 1900.0)
    b, a = signal.iirpeak(fr, rng.uniform(3.0, 8.0), fs=TAXA)
    toque = signal.lfilter(b, a, rachas)
    b2, a2 = signal.iirpeak(rng.uniform(90.0, 260.0), rng.uniform(1.5, 4.0), fs=TAXA)
    corpo = signal.lfilter(b2, a2, rachas)
    x = _norma(toque) + S._db(rng.uniform(-6.0, 0.0)) * _norma(corpo) + S._db(rng.uniform(-14.0, -8.0)) * _norma(
        signal.sosfilt(_sos("highpass", 2500.0), rachas))
    if rng.random() < 0.5:
        po = signal.sosfilt(signal.butter(2, [900.0, rng.uniform(3000.0, 5000.0)], btype="bandpass", fs=TAXA, output="sos"),
                            rng.standard_normal(n))
        tt = np.arange(n) / TAXA - t
        env = np.where(tt > 0, np.exp(-np.maximum(tt, 0.0) / rng.uniform(0.15, 0.4)) * np.minimum(1.0, np.maximum(tt, 0.0) / 0.04), 0.0)
        x += S._db(rng.uniform(-20.0, -14.0)) * _norma(po) * env
    x = signal.fftconvolve(x, _rabo(rng, n, rng.uniform(0.25, 0.6)))[:n] * S._db(-8.0) + x
    return _fim_suave(x)


def entulho_bruto(item):
    """O entulho caindo longe: 5 a 13 impactos (o primeiro forte, os outros espaçando e enfraquecendo, como a pilha que desce), cada
    um com o ruído de 6 a 25 ms abafado; o chiado do cascalho escorrendo; tudo abafado pela distância e espalhado pela sala."""
    rng = np.random.default_rng(item["semente"])
    n = int(rng.uniform(*DURACAO["entulho"]) * TAXA)
    x = np.zeros(n)
    t = rng.uniform(0.05, 0.2)
    inicio = t
    forca = 1.0
    for k in range(int(rng.integers(5, 14))):
        m = int(rng.uniform(0.006, 0.025) * TAXA)
        i = int(t * TAXA)
        if i + m >= n - int(0.3 * TAXA):
            break
        golpe = rng.standard_normal(m) * np.exp(-np.arange(m) / (m / 3.0))
        golpe = signal.sosfilt(_sos("lowpass", rng.uniform(500.0, 2200.0)), golpe)
        x[i:i + m] += forca * rng.uniform(0.5, 1.0) * _norma(golpe)
        forca *= rng.uniform(0.6, 0.95)
        t += rng.exponential(0.06 + 0.04 * k)
    fim = t
    tt = np.arange(n) / TAXA
    env = np.clip((tt - inicio) / 0.05, 0.0, 1.0) * np.exp(-np.maximum(tt - fim, 0.0) / rng.uniform(0.2, 0.5))
    nc = n // S.PASSO + 2
    tremido = np.interp(np.arange(n) / S.PASSO, np.arange(nc), S.suave(rng, nc, 0.05))
    env *= np.clip(1.0 + 0.5 * tremido, 0.1, None)
    cascalho = signal.sosfilt(signal.butter(2, [400.0, rng.uniform(2200.0, 3200.0)], btype="bandpass", fs=TAXA, output="sos"),
                              rng.standard_normal(n)) * env
    y = _norma(x) + S._db(rng.uniform(-14.0, -8.0)) * _norma(cascalho)
    y = signal.sosfilt(_sos("lowpass", rng.uniform(1500.0, 2600.0), 4), y)     # longe: o agudo some (4ª ordem)
    y = signal.fftconvolve(y, _rabo(rng, n, rng.uniform(0.4, 0.9)))[:n] * S._db(-6.0) + y
    return _fim_suave(y, saida_s=0.25)


def fresta_bruto(item):
    """O vento pela fresta: uma faixa estreita de ruído (o centro de 380 a 1.300 Hz, a largura de 1/12 a 1/30 dele) que incha e some
    devagar, com o centro subindo um pouco com a força (pela STFT, como a rajada do pacote 1), e o sopro largo bem baixo."""
    rng = np.random.default_rng(item["semente"])
    n = int(rng.uniform(*DURACAO["fresta"]) * TAXA)
    t = np.arange(n) / TAXA
    dur = n / TAXA
    tp = rng.uniform(0.3, 0.55) * dur
    k = rng.uniform(1.5, 3.0)
    u = np.maximum(t, 1e-6) / tp
    env = u ** k * np.exp(k * (1.0 - u))
    env /= env.max()
    fc, q, sobe = rng.uniform(380.0, 1300.0), rng.uniform(12.0, 30.0), rng.uniform(0.04, 0.12)
    fr, tt, z = signal.stft(rng.standard_normal(n), fs=TAXA, nperseg=2048, noverlap=1536)
    e = np.interp(tt, t, env)
    centro = fc * (1.0 + sobe * (e - 0.5))
    largura = centro / q / 2.355
    mascara = np.exp(-0.5 * ((fr[:, None] - centro[None, :]) / largura[None, :]) ** 2) * e[None, :]
    faixa = signal.istft(z * mascara, fs=TAXA, nperseg=2048, noverlap=1536)[1][:n]
    sopro = signal.sosfilt(signal.butter(2, [300.0, 2800.0], btype="bandpass", fs=TAXA, output="sos"), rng.standard_normal(n)) * env
    x = _norma(faixa) + S._db(rng.uniform(-16.0, -10.0)) * _norma(sopro)
    return _fim_suave(x, entrada_s=0.05, saida_s=0.3)


BRUTOS = {"estalo": estalo_bruto, "entulho": entulho_bruto, "fresta": fresta_bruto}


def gerar(item, teto_db=S.PICO_MAX_DB, ajuste_db=0.0, bruto=None):
    """O arquivo pronto (antes do Vorbis): a loudness do tipo + o ajuste e o teto do pico (como o vento do pacote 1)."""
    x = BRUTOS[item["tipo"]](item) if bruto is None else bruto
    return S.acabar(x, ALVO[item["tipo"]] + ajuste_db, False, teto_db)


def eventos(p):
    """O evento do sounds.json: a família ruina.humor (o peso pelo tipo), com a legenda e o alcance."""
    return {EVENTO: {"subtitle": SUBTITULO,
                     "sounds": [{"name": f"devilsden_atmosfera:{it['arquivo']}", "weight": PESO[it["tipo"]],
                                 "attenuation_distance": DISTANCIA} for it in p]}}


def e_da_ruina(chave):
    """O evento é do humor das ruínas (o gerador o reescreve)?"""
    return chave == EVENTO
