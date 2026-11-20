# -*- coding: utf-8 -*-
"""O vento que não se repete: a síntese das camadas, só por ruído (a S2 da Alpha jogável, o pacote 1, 20/11/2026).

O pedido do dono (19/11/2026): "o barulho do vento não ser repetitivo". Hoje o vento é UM arquivo de 12 s no laço do bioma,
repetido ~300 vezes por hora. Aqui saem as camadas que o motor do cliente (o pacote 2 da S2) toca e mistura:

  a cama      24 segmentos estéreo de 20 a 40 s (um número primo de tiques cada, todos diferentes), com as pontas suaves de
              4 s: seno na entrada e cosseno na saída, a potência igual no cruzamento (o motor começa o próximo 80 tiques
              antes do fim do atual). O timbre (largo, oco, poeira, areia) e a força (calmo, medio, agitado) variam;
  a gêmea     a de dentro de cada segmento: as MESMAS lufadas (o motor toca as duas no mesmo tique), o ruído fino próprio
              (na porta, as duas somadas não fazem filtro de pente) e o passa-baixa de 500 a 800 Hz;
  o assobio   3 laços mono de 31, 37 e 43 s (primos entre si: juntos no mesmo ponto só a cada 13,7 h), circulares pela FFT
              (o fim emenda no começo sem costura);
  as rajadas  36 curtas e mono, para tocar com posição: o sopro que sobe e cai com o tom subindo junto, a dupla, a longa e
              a com areia.

A regra do projeto (a lição o-som-organico-nao-sai-do-codigo): o código serve ao ruído (o vento, a rajada, o estalo). Nada
aqui tem voz, nem água. Uma semente por arquivo; a loudness (ITU-R BS.1770-4) igualada por família. Tudo é PROPOSTA do
agente, salvo as palavras do dono; o dono aprova ouvindo dentro do jogo.
"""
import functools

import numpy as np
from scipy import signal
from scipy.ndimage import minimum_filter1d, uniform_filter1d

TAXA = 44100
TIQUE = TAXA // 20                      # 2205 amostras = 1 tique do jogo (50 ms)
PASSO = 441                             # a taxa de controle das curvas: 100 por segundo (5 por tique)
CRUZAMENTO_S = 4.0                      # as pontas suaves de cada segmento = o cruzamento do motor
CRUZAMENTO = int(CRUZAMENTO_S * TAXA)   # 176.400 amostras = 80 tiques

# A loudness (LUFS, ITU-R BS.1770-4). O vento de hoje (vento.ogg, mono) mede -25,0 e as rajadas de hoje -17,6 a -19,8
# (o ebur128 do ffmpeg, 20/11/2026). A cama leva 6 dB de folga: no volume 0,5 do motor ela soa como o vento de hoje, e o
# motor ainda pode subir até 1,0 (+6 dB) no alto dos prédios e na tempestade.
LUFS_DE_HOJE = -25.0
FOLGA_DB = 6.0
VOLUME_DE_HOJE = 0.5
ALVO = {"cama": LUFS_DE_HOJE + FOLGA_DB, "dentro": LUFS_DE_HOJE, "assobio": LUFS_DE_HOJE, "rajada": -18.0}
PICO_MAX_DB = -1.0                      # o teto do pico antes do Vorbis (o gerador desce, arquivo a arquivo, se o decodificado passar)
PICO_DECODIFICADO_MAX_DB = -0.5         # o pico depois do Vorbis: o ruído codificado sobe o pico (medido: até +2,8 dB na cama q3)

N_CAMA = 24
TIQUES_MIN, TIQUES_MAX = 400, 800       # 20 a 40 s
PERIODOS_ASSOBIO = (31, 37, 43)
TIMBRES = ("largo", "oco", "poeira", "areia")
FORCAS = {"calmo": 9, "medio": 10, "agitado": 5}
PROFUNDIDADE_DB = {"calmo": 2.6, "medio": 3.8, "agitado": 5.2}   # o desvio das lufadas lentas
TIPOS_DE_RAJADA = {"simples": 14, "dupla": 7, "longa": 5, "com_areia": 10}
DURACAO_RAJADA = {"simples": (1.4, 3.2), "dupla": (2.6, 4.4), "longa": (3.6, 5.0), "com_areia": (1.8, 3.8)}
DISTANCIA_RAJADA = 48                   # o attenuation_distance (o padrão do jogo, 16, calaria a rajada a 20 blocos)
SEMENTE_PLANO = 9300
SEMENTE = {"cama": 9300, "dentro": 9400, "assobio": 9500, "rajada": 9600}

# A paleta de cada bioma da tag vento (PROPOSTA): o peso de cada timbre no sorteio da cama, brando (2 nos dois do bioma, 1 nos
# outros), para o sorteio não se concentrar (com os pesos de 1 a 9, a prova de 20/11/2026 deu só 16 segmentos diferentes em 25
# sorteios). A força tem o peso dela: o normal e a tempestade (na tempestade, o calmo sai: sobram 15).
PALETA = {
    "devilsden_terra:ermo_de_pedra": {"largo": 2, "oco": 2, "poeira": 1, "areia": 1},
    "devilsden_terra:deserto_queimado": {"largo": 1, "oco": 1, "poeira": 2, "areia": 2},
    "devilsden_terra:leito_seco": {"largo": 2, "oco": 1, "poeira": 2, "areia": 1},
    "devilsden_terra:floresta_morta": {"largo": 2, "oco": 2, "poeira": 1, "areia": 1},
}
PESO_DA_FORCA = {"normal": {"calmo": 2, "medio": 2, "agitado": 1}, "tempestade": {"calmo": 0, "medio": 1, "agitado": 2}}
SEM_OS_ULTIMOS = 4                      # o pedido S2: a cama não repete os 4 últimos
SEM_AS_ULTIMAS_RAJADAS = 12             # um terço das 36 (PROPOSTA)


def _primo(n):
    return n > 1 and all(n % d for d in range(2, int(n ** 0.5) + 1))


def _db(g):
    return 10.0 ** (g / 20.0)


# ------------------------------------------------------------------------------------------------- a loudness (BS.1770-4)
def _filtro_k(fs):
    """O filtro K (a prateleira alta de +4 dB e o passa-alta de ~38 Hz), com os coeficientes do libebur128 para qualquer taxa."""
    f0, g, q = 1681.974450955533, 3.999843853973347, 0.7071752369554196
    k = np.tan(np.pi * f0 / fs)
    vh = 10.0 ** (g / 20.0)
    vb = vh ** 0.4996667741545416
    a0 = 1.0 + k / q + k * k
    s1 = [(vh + vb * k / q + k * k) / a0, 2.0 * (k * k - vh) / a0, (vh - vb * k / q + k * k) / a0,
          1.0, 2.0 * (k * k - 1.0) / a0, (1.0 - k / q + k * k) / a0]
    f0, q = 38.13547087602444, 0.5003270373238773
    k = np.tan(np.pi * f0 / fs)
    a0 = 1.0 + k / q + k * k
    s2 = [1.0, -2.0, 1.0, 1.0, 2.0 * (k * k - 1.0) / a0, (1.0 - k / q + k * k) / a0]
    return np.array([s1, s2])


def loudness(x, fs=TAXA):
    """A loudness integrada em LUFS (blocos de 400 ms a cada 100 ms, as portas de -70 LUFS e de -10 LU); x mono (n,) ou (n, canais)."""
    x = np.asarray(x, dtype=float)
    if x.ndim == 1:
        x = x[:, None]
    y = signal.sosfilt(_filtro_k(fs), x, axis=0)
    bloco, passo = int(0.4 * fs), int(0.1 * fs)
    q = np.vstack([np.zeros((1, y.shape[1])), np.cumsum(y * y, axis=0)])
    if len(y) < bloco:
        inicios, bloco = np.array([0]), len(y)
    else:
        inicios = np.arange(0, len(y) - bloco + 1, passo)
    z = ((q[inicios + bloco] - q[inicios]) / bloco).sum(axis=1)
    nivel = -0.691 + 10.0 * np.log10(z + 1e-30)
    ok = nivel > -70.0
    if not ok.any():
        return -np.inf
    relativo = -0.691 + 10.0 * np.log10(z[ok].mean()) - 10.0
    ok &= nivel > relativo
    return float(-0.691 + 10.0 * np.log10(z[ok].mean()))


def pico_db(x):
    return float(20.0 * np.log10(np.max(np.abs(x)) + 1e-12))


# ------------------------------------------------------------------------------------------------- o ruído e as formas
def passa_alta(fc, ordem=2):
    return lambda f: 1.0 / np.sqrt(1.0 + (fc / np.maximum(f, 1e-6)) ** (2 * ordem))


def passa_baixa(fc, ordem=2):
    return lambda f: 1.0 / np.sqrt(1.0 + (f / fc) ** (2 * ordem))


def inclinada(alfa, ref=100.0):
    """A amplitude cai como 1/f^alfa (alfa 1 é o ruído marrom, o grave do vento ao longe)."""
    return lambda f: (np.maximum(f, 1.0) / ref) ** (-alfa)


def ressonancia(fr, q, ganho_db):
    """Um morro no espectro (o oco: o vento passando por uma abertura), em oitavas em volta de fr."""
    largura, g = 1.0 / (2.0 * q), _db(ganho_db) - 1.0
    return lambda f: 1.0 + g * np.exp(-0.5 * (np.log2(np.maximum(f, 1.0) / fr) / largura) ** 2)


def faixa_estreita(fc, q):
    """Uma faixa estreita (o assobio): o sino em volta de fc com a largura fc/q à meia altura."""
    sigma = fc / q / 2.355
    return lambda f: np.exp(-0.5 * ((f - fc) / sigma) ** 2)


def vezes(*formas):
    return lambda f: functools.reduce(np.multiply, (h(f) for h in formas))


def ruido(rng, n, forma, canais=1, correlacao=0.0):
    """Ruído de n amostras com o espectro de amplitude forma(f), pela FFT: circular (o fim emenda no começo). Em estéreo, os dois
    canais têm a correlação pedida (a parte comum mais a própria de cada um). O desvio sai 1 (a média dos canais)."""
    h = forma(np.fft.rfftfreq(n, 1.0 / TAXA))

    def um(w):
        return np.fft.irfft(np.fft.rfft(w) * h, n)

    if canais == 1:
        y = um(rng.standard_normal(n))
        return y / (np.std(y) + 1e-12)
    w = rng.standard_normal((3, n))
    c, s = np.sqrt(correlacao), np.sqrt(1.0 - correlacao)
    y = np.stack([um(c * w[0] + s * w[1]), um(c * w[0] + s * w[2])], axis=1)
    return y / (np.sqrt(np.mean(y * y)) + 1e-12)


def suave(rng, nc, periodo_s):
    """Uma curva suave padronizada (média 0, desvio 1) na taxa de controle (100 por segundo), circular: ruído branco por um
    passa-baixa gaussiano; periodo_s é o tempo típico de uma ida e volta."""
    f = np.fft.rfftfreq(nc, 1.0 / 100.0)
    espectro = np.fft.rfft(rng.standard_normal(nc)) * np.exp(-0.5 * (f * periodo_s) ** 2)
    espectro[0] = 0.0
    y = np.fft.irfft(espectro, nc)
    return y / (np.std(y) + 1e-12)


def para_audio(c, n):
    """A curva de controle na taxa do áudio (interpolação linear circular: o último ponto liga no primeiro)."""
    nc = len(c)
    assert n == nc * PASSO, (n, nc)
    return np.interp(np.arange(n), np.arange(nc + 1) * PASSO, np.r_[c, c[0]])


def pontas_suaves(n, f=CRUZAMENTO):
    """A entrada em seno e a saída em cosseno, de f amostras: no cruzamento, seno² + cosseno² = 1 (a potência igual)."""
    g = np.ones(n)
    u = (np.arange(f) + 0.5) / f
    g[:f] = np.sin(0.5 * np.pi * u)
    g[n - f:] = np.cos(0.5 * np.pi * u)
    return g


def limitar(x, teto_db=PICO_MAX_DB, janela_s=0.005):
    """O teto do pico por um GANHO suave, só onde o pico passa: o menor ganho da vizinhança (±5 ms), alisado pela média na mesma
    janela; nenhum pico passa do teto, e a onda não é dobrada (o tanh na onda fazia o Vorbis tocar sino: cama_08, o teto de -6,2
    dBFS ainda decodificava a -1,2 em 20/11/2026). Circular, como o laço do assobio."""
    teto = _db(teto_db)
    a = np.abs(x) if x.ndim == 1 else np.abs(x).max(axis=1)
    if a.max() <= teto:
        return x
    w = 2 * int(janela_s * TAXA) + 1
    g = minimum_filter1d(np.minimum(1.0, teto / np.maximum(a, 1e-12)), w, mode="wrap")
    g = uniform_filter1d(g, w, mode="wrap")
    return x * (g[:, None] if x.ndim == 2 else g)


def acabar(x, alvo, com_pontas, teto_db=PICO_MAX_DB):
    """As pontas (se for segmento), a loudness no alvo (medida no corpo, sem as pontas) e o teto do pico."""
    n = len(x)
    corpo = slice(0, n)
    if com_pontas:
        g = pontas_suaves(n)
        x = x * (g[:, None] if x.ndim == 2 else g)
        corpo = slice(CRUZAMENTO, n - CRUZAMENTO)
    for _ in range(4):      # a porta de -70 LUFS muda com o ganho (a cauda quieta entra ou sai), e o teto tira um pouco: repete
        x = limitar(x * _db(alvo - loudness(x[corpo])), teto_db)
    return x, corpo


# ------------------------------------------------------------------------------------------------- o plano
def plano():
    """O que se gera (determinado pela semente do plano): as durações primas da cama, os timbres, as forças, os cortes das gêmeas
    e os tipos das rajadas. Os ids, os arquivos e os eventos saem daqui."""
    rng = np.random.default_rng(SEMENTE_PLANO)
    livres = [p for p in range(TIQUES_MIN, TIQUES_MAX + 1) if _primo(p)]
    faixa = (TIQUES_MAX - TIQUES_MIN) / N_CAMA
    duracoes = []
    for i in range(N_CAMA):                       # um primo em cada faixa igual de 20 a 40 s, sem repetir
        alvo = TIQUES_MIN + faixa * (i + rng.uniform(0.0, 1.0))
        p = min(livres, key=lambda q: (abs(q - alvo), q))
        livres.remove(p)
        duracoes.append(p)
    duracoes = [duracoes[i] for i in rng.permutation(N_CAMA)]
    timbres = [TIMBRES[i % len(TIMBRES)] for i in range(N_CAMA)]
    rng.shuffle(timbres)
    forcas = [f for f, q in FORCAS.items() for _ in range(q)]
    rng.shuffle(forcas)
    cortes = [int(round(c)) for c in rng.uniform(500.0, 800.0, N_CAMA)]
    tipos = [t for t, q in TIPOS_DE_RAJADA.items() for _ in range(q)]
    rng.shuffle(tipos)
    cama, dentro = [], []
    for k in range(1, N_CAMA + 1):
        comum = {"tiques": duracoes[k - 1], "timbre": timbres[k - 1], "forca": forcas[k - 1]}
        cama.append({"id": f"cama_{k:02d}", "evento": f"ambient.vento.cama.{k:02d}", "arquivo": f"vento/cama_{k:02d}",
                     "gemea": f"dentro_{k:02d}", "semente": SEMENTE["cama"] + k, **comum})
        dentro.append({"id": f"dentro_{k:02d}", "evento": f"ambient.vento.dentro.{k:02d}", "arquivo": f"vento/dentro_{k:02d}",
                       "de": f"cama_{k:02d}", "corte_hz": cortes[k - 1], "semente": SEMENTE["dentro"] + k,
                       "semente_da_lufada": SEMENTE["cama"] + k, **comum})
    assobio = [{"id": f"assobio_{p}", "evento": f"ambient.vento.assobio.{p}", "arquivo": f"vento/assobio_{p}", "segundos": p,
                "semente": SEMENTE["assobio"] + p} for p in PERIODOS_ASSOBIO]
    rajada = [{"id": f"rajada_{k:02d}", "evento": f"vento.rajada.{k:02d}", "arquivo": f"vento/rajada_{k:02d}",
               "tipo": tipos[k - 1], "semente": SEMENTE["rajada"] + k} for k in range(1, len(tipos) + 1)]
    return {"cama": cama, "dentro": dentro, "assobio": assobio, "rajada": rajada}


# ------------------------------------------------------------------------------------------------- a cama e a gêmea
def desenho(semente, n, timbre, forca):
    """O desenho de um segmento (o espectro e as lufadas), que a gêmea de dentro repete: tudo sai da semente da cama, na
    mesma ordem. Devolve o desenho e o sorteador (a cama continua nele para o ruído fino; a gêmea usa o dela)."""
    rng = np.random.default_rng(semente)
    nc = n // PASSO
    d = {"f_baixo": rng.uniform(35.0, 60.0), "f_alto": rng.uniform(480.0, 950.0), "alfa": rng.uniform(0.75, 1.15),
         "meio_db": rng.uniform(-14.0, -9.0), "meio_baixo": rng.uniform(220.0, 360.0), "meio_alto": rng.uniform(1100.0, 1900.0),
         "correlacao": rng.uniform(0.15, 0.45)}
    if timbre == "oco":
        d.update(ress_f=rng.uniform(150.0, 380.0), ress_q=rng.uniform(2.5, 5.0), ress_db=rng.uniform(6.0, 10.0),
                 ress2=rng.uniform(1.9, 2.4))
    elif timbre == "poeira":
        d.update(po_db=rng.uniform(-12.0, -8.0), po_baixo=rng.uniform(500.0, 800.0), po_alto=rng.uniform(2200.0, 3200.0))
    elif timbre == "areia":
        d.update(areia_db=rng.uniform(-20.0, -15.0), areia_baixo=rng.uniform(1800.0, 2600.0),
                 areia_alto=rng.uniform(5500.0, 8000.0))
    prof = PROFUNDIDADE_DB[forca]
    lenta = suave(rng, nc, rng.uniform(9.0, 18.0))
    media = suave(rng, nc, rng.uniform(2.5, 5.0))
    rapida = suave(rng, nc, rng.uniform(0.35, 0.8))
    deriva = suave(rng, nc, rng.uniform(15.0, 30.0))
    d["lufada_db"] = np.clip(prof * (0.75 * lenta + 0.55 * media), -2.2 * prof, 2.2 * prof)
    d["tremor_db"] = 1.1 * rapida
    d["lado"] = np.clip(0.12 * deriva, -0.25, 0.25)
    if timbre == "areia":
        d["grao"] = suave(rng, nc, 0.05)
    return d, rng


def _formas(d, corte=None):
    baixa = [passa_baixa(corte, 4)] if corte else []
    grave = [passa_alta(d["f_baixo"], 2), passa_baixa(d["f_alto"], 3), inclinada(d["alfa"])] + baixa
    if "ress_f" in d:
        grave += [ressonancia(d["ress_f"], d["ress_q"], d["ress_db"]),
                  ressonancia(d["ress_f"] * d["ress2"], 1.5 * d["ress_q"], d["ress_db"] - 4.0)]
    meio = [passa_alta(d["meio_baixo"], 2), passa_baixa(d["meio_alto"], 2), inclinada(0.5, 500.0)] + baixa
    return vezes(*grave), vezes(*meio)


def _lufada(d, n, tremor):
    a = para_audio(_db(d["lufada_db"] + tremor * d["tremor_db"]), n)
    return a / np.median(a)


def cama_bruto(item):
    """Um segmento da cama (fora): o grave largo, o meio que acende na lufada e, pelo timbre, o oco, o pó ou a areia; estéreo."""
    n = item["tiques"] * TIQUE
    d, rng = desenho(item["semente"], n, item["timbre"], item["forca"])
    forma_grave, forma_meio = _formas(d)
    lufada = _lufada(d, n, 1.0)
    x = ruido(rng, n, forma_grave, 2, d["correlacao"]) * lufada[:, None]
    x += _db(d["meio_db"]) * ruido(rng, n, forma_meio, 2, d["correlacao"]) * (lufada ** 1.6)[:, None]
    if "po_db" in d:
        po = ruido(rng, n, vezes(passa_alta(d["po_baixo"], 3), passa_baixa(d["po_alto"], 2)), 2, d["correlacao"])
        x += _db(d["po_db"]) * po * (lufada ** 2.0)[:, None]
    if "areia_db" in d:
        grao = para_audio(np.clip(1.0 + 0.45 * d["grao"], 0.2, None), n)
        areia = ruido(rng, n, vezes(passa_alta(d["areia_baixo"], 3), passa_baixa(d["areia_alto"], 2)), 2, 0.1)
        x += _db(d["areia_db"]) * areia * (lufada ** 2.4 * grao)[:, None]
    lado = para_audio(d["lado"], n)
    x[:, 0] *= np.sqrt(1.0 + lado)
    x[:, 1] *= np.sqrt(1.0 - lado)
    return x


def dentro_bruto(item):
    """A gêmea de dentro: as lufadas da cama (o tremor rápido alisado pela parede), o ruído fino próprio, o passa-baixa."""
    n = item["tiques"] * TIQUE
    d, _ = desenho(item["semente_da_lufada"], n, item["timbre"], item["forca"])
    rng = np.random.default_rng(item["semente"])
    forma_grave, forma_meio = _formas(d, corte=item["corte_hz"])
    lufada = _lufada(d, n, 0.35)
    x = ruido(rng, n, forma_grave, 2, 0.7) * lufada[:, None]
    x += _db(d["meio_db"]) * ruido(rng, n, forma_meio, 2, 0.7) * (lufada ** 1.6)[:, None]
    return x


# ------------------------------------------------------------------------------------------------- o assobio e as rajadas
def assobio_bruto(item):
    """Um laço do assobio (o vento nas frestas): 6 a 8 faixas estreitas de 480 a 1500 Hz que acendem e apagam devagar; tudo
    circular (a FFT e as curvas), então o fim emenda no começo amostra por amostra."""
    p = item["segundos"]
    n, nc = p * TAXA, p * 100
    rng = np.random.default_rng(item["semente"])
    k = int(rng.integers(6, 9))
    centros = np.sort(np.exp(rng.uniform(np.log(480.0), np.log(1500.0), k)))
    y = np.zeros(n)
    for fc in centros:
        faixa = ruido(rng, n, faixa_estreita(fc, rng.uniform(5.0, 12.0)))
        env = np.maximum(suave(rng, nc, rng.uniform(2.5, 8.0)) - rng.uniform(0.3, 0.9), 0.0) ** 1.5
        y += rng.uniform(0.5, 1.0) * faixa * para_audio(env / (env.max() + 1e-12), n)
    y *= para_audio(_db(2.0 * suave(rng, nc, 10.0)), n)
    return y


def rajada_bruto(item):
    """Uma rajada: o sopro (o ruído com o centro subindo junto com a força, pela STFT), o grave e, na com_areia, o chiado dos
    grãos; a dupla tem dois lóbulos, a longa sobe devagar. Mono, em tiques inteiros."""
    rng = np.random.default_rng(item["semente"])
    tipo = item["tipo"]
    n = int(round(rng.uniform(*DURACAO_RAJADA[tipo]) * 20)) * TIQUE
    t = np.arange(n) / TAXA
    dur = n / TAXA

    def lobo(tp, k):
        u = np.maximum(t, 1e-6) / tp
        return u ** k * np.exp(k * (1.0 - u))

    if tipo == "longa":
        env = lobo(rng.uniform(0.30, 0.50) * dur, rng.uniform(1.0, 1.6))
    else:
        env = lobo(rng.uniform(0.18, 0.42) * dur, rng.uniform(1.6, 3.5))
    if tipo == "dupla":
        env = env + rng.uniform(0.55, 0.95) * lobo(rng.uniform(0.55, 0.75) * dur, rng.uniform(2.0, 4.0))
    nc = n // PASSO
    env = env * np.clip(1.0 + 0.18 * para_audio(suave(rng, nc, 0.12), n), 0.0, None)
    cauda = np.ones(n)
    m = int(0.25 * n)
    cauda[n - m:] = np.cos(0.5 * np.pi * (np.arange(m) + 0.5) / m) ** 2
    cauda[:441] *= np.linspace(0.0, 1.0, 441)
    env = env * cauda
    env /= env.max()

    f0, subida, largura = rng.uniform(220.0, 650.0), rng.uniform(0.6, 1.8), rng.uniform(0.45, 0.9)
    fr, tt, z = signal.stft(rng.standard_normal(n), fs=TAXA, nperseg=1024, noverlap=768)
    e = np.interp(tt, t, env)
    centro = f0 * (1.0 + subida * e)
    mascara = np.exp(-0.5 * (np.log2(np.maximum(fr, 1.0)[:, None] / centro[None, :]) / largura) ** 2) * e[None, :]
    sopro = signal.istft(z * mascara, fs=TAXA, nperseg=1024, noverlap=768)[1][:n]

    def norma(v):
        return v / (np.sqrt(np.mean(v * v)) + 1e-12)

    grave = ruido(rng, n, vezes(passa_alta(35.0, 2), passa_baixa(rng.uniform(260.0, 420.0), 3), inclinada(0.8))) * env ** 0.8
    x = norma(sopro) + _db(rng.uniform(-8.0, -2.0)) * norma(grave)
    if tipo == "com_areia":
        grao = np.clip(1.0 + 0.5 * para_audio(suave(rng, nc, 0.04), n), 0.15, None)
        areia = ruido(rng, n, vezes(passa_alta(rng.uniform(2000.0, 2800.0), 3), passa_baixa(rng.uniform(6000.0, 8500.0), 2)))
        x += _db(rng.uniform(-12.0, -6.0)) * norma(areia * env ** 2.2 * grao)
    return x


BRUTOS = {"cama": cama_bruto, "dentro": dentro_bruto, "assobio": assobio_bruto, "rajada": rajada_bruto}
COM_PONTAS = {"cama": True, "dentro": True, "assobio": False, "rajada": False}


def gerar(fam, item, teto_db=PICO_MAX_DB, ajuste_db=0.0, bruto=None):
    """O arquivo pronto (antes do Vorbis): a síntese bruta (ou a já feita) com as pontas, a loudness no alvo + o ajuste e o teto.
    O ajuste e o teto saem do gerador, arquivo a arquivo, pelo que o Vorbis devolve (a loudness e o pico decodificados)."""
    return acabar(BRUTOS[fam](item) if bruto is None else bruto, ALVO[fam] + ajuste_db, COM_PONTAS[fam], teto_db)


def cama(item, teto_db=PICO_MAX_DB, ajuste_db=0.0):
    return gerar("cama", item, teto_db, ajuste_db)


def dentro(item, teto_db=PICO_MAX_DB, ajuste_db=0.0):
    return gerar("dentro", item, teto_db, ajuste_db)


def assobio(item, teto_db=PICO_MAX_DB, ajuste_db=0.0):
    return gerar("assobio", item, teto_db, ajuste_db)


def rajada(item, teto_db=PICO_MAX_DB, ajuste_db=0.0):
    return gerar("rajada", item, teto_db, ajuste_db)


GERADORES = {"cama": cama, "dentro": dentro, "assobio": assobio, "rajada": rajada}
TOLERANCIA_LU = 0.15                    # a loudness DECODIFICADA no alvo (o Vorbis sobe ~0,2 a 0,7 LU o ruído; medido em 20/11/2026)

# O arquivo de cada família: a taxa, os canais e a qualidade do Vorbis. A síntese é a 44,1 kHz; o arquivo vai na menor taxa que
# guarda o que a camada tem (a cama e a rajada com areia vão até ~8 kHz; a gêmea, abaixo de 800 Hz; o assobio, até ~2 kHz com o
# tom do motor). Medido em 20/11/2026 (KB por segundo): a cama a 44,1 kHz q4 dava 12,7 (~9 MB as 24); a 22.050 q3, 6,5; a gêmea
# a 44,1 kHz q4, 8,8, e a 8.000 q3, 3,5 (estéreo, menor que a mono a 11.025); o assobio a 16.000 q4, 1,4; a rajada a 22.050 q4, 6,2.
ARQUIVO = {"cama": (22050, 2, 3), "dentro": (8000, 2, 3), "assobio": (16000, 1, 4), "rajada": (22050, 1, 4)}


def reamostrar(x, taxa):
    """Da taxa da síntese para a do arquivo, pela FFT: circular, então o laço do assobio continua emendando amostra por amostra."""
    if taxa == TAXA:
        return x
    return signal.resample(x, int(round(len(x) * taxa / TAXA)), axis=0)


# ------------------------------------------------------------------------------------------------- o sounds.json e o manifesto
def eventos(p):
    """As linhas novas do sounds.json (os eventos da S2), na ordem: a cama, a gêmea, o assobio, cada rajada e a família."""
    nome = "devilsden_atmosfera:{}".format
    ev = {}
    for fam in ("cama", "dentro"):
        for it in p[fam]:
            ev[it["evento"]] = {"sounds": [{"name": nome(it["arquivo"]), "stream": True}]}
    for it in p["assobio"]:
        ev[it["evento"]] = {"sounds": [{"name": nome(it["arquivo"])}]}
    sub = "subtitles.devilsden_atmosfera.rajada"
    for it in p["rajada"]:
        ev[it["evento"]] = {"subtitle": sub,
                            "sounds": [{"name": nome(it["arquivo"]), "attenuation_distance": DISTANCIA_RAJADA}]}
    ev["vento.rajada"] = {"subtitle": sub, "sounds": [{"name": nome(it["arquivo"]), "attenuation_distance": DISTANCIA_RAJADA}
                                                      for it in p["rajada"]]}
    return ev


def e_da_s2(chave):
    """O evento é da S2 (o gerador o reescreve)? Os de hoje (ambiente.vento, tempestade.rajada, terremoto.tremor) não são."""
    return chave.startswith("ambient.vento.") or chave == "vento.rajada" or chave.startswith("vento.rajada.")


def manifesto(p, medidas):
    """O manifesto do vento (a costura com o motor do pacote 2): as regras, os alvos e cada arquivo com o medido."""
    fam = {f: [dict(it, **medidas[it["id"]]) for it in p[f]] for f in ("cama", "dentro", "assobio", "rajada")}
    total = sum(m["bytes"] for m in medidas.values())
    return {
        "versao": 1,
        "gerado_por": "lab/gera_sons.py (lab/vento/sintese.py), a S2 da Alpha, o pacote 1",
        "taxa": TAXA,
        "amostras_por_tique": TIQUE,
        "cruzamento": {"segundos": CRUZAMENTO_S, "tiques": CRUZAMENTO // TIQUE,
                       "regra": "o próximo segmento começa 'tiques' antes do fim do atual; as pontas são seno e cosseno (a potência igual)"},
        "volume_de_hoje": VOLUME_DE_HOJE,
        "lufs_alvo": ALVO,
        "arquivo": {f: {"taxa": t, "canais": c, "vorbis_q": q} for f, (t, c, q) in ARQUIVO.items()},
        "regras_do_motor": {
            "cama": (f"sorteio pela paleta do bioma × o peso da força, sem os {SEM_OS_ULTIMOS} últimos e sem repetir o par (o segmento que "
                     "veio depois deste da última vez fica fora); o relógio do motor para com o jogo pausado; PROPOSTA: o tom do par de "
                     "0,95 a 1,05 a cada vez (a volta já não sai igual; o próximo começa (tiques - 80) / tom depois) e a noite mais grave"),
            "gemea": "começa no MESMO tique do segmento; fora √e e dentro √(1−e) da exposição e, vezes o volume (0,5 o normal, até 1,0)",
            "assobio": "os 3 laços juntos, estáticos (sem stream); o tom de 0,8 a 1,3 e o volume de 0 a 0,4 por ruído suave, independentes",
            "rajada": f"Poisson; nenhuma das {SEM_AS_ULTIMAS_RAJADAS} últimas; o tom de 0,85 a 1,15; o volume de 0,4 a 1,0; com posição, a 8 a 20 blocos",
            "canais": "o pico de streaming é 4 (a cama e a gêmea, dobradas no cruzamento); o assobio e as rajadas são estáticos",
        },
        "paleta": PALETA,
        "peso_da_forca": PESO_DA_FORCA,
        **fam,
        "bytes_total": total,
    }
