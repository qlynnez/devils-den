# -*- coding: utf-8 -*-
"""O SOM do Reel 01 (17/10/2026; a voz trocada em 18/10/2026): a música do dono (Ghostemane, cortada nos 39,804 s), a narração e
os efeitos gerados por código, como os sons do jogo (lab/gera_sons.py: ruído filtrado, nada copiado): o vento lá fora, o estrondo
do clarão, a onda de choque, o vidro estourando, o chiado da fita e o baque do título. Sai o .wav com a música e o .wav sem a música
(o Instagram pode calar a faixa de fora da biblioteca dele).

A narração é a do ElevenLabs que o dono gerou, LIMPA (o pedido dele, 18/10/2026: "basta inserir o áudio normalmente"): só o corte,
o volume e a música abaixando embaixo da fala. A primeira versão (a voz neural do edge-tts, lab/video/narracao.py, tratada como
rádio velho) foi recusada: robótica.

    python lab/video/som.py                  escreve <video>\\reel-01\\som\\som_com_musica.wav e som_sem_musica.wav
    python lab/video/som.py falas ARQUIVO    o mapa de uma gravação de fala, para escolher os cortes: os trechos com som, o nível
                                             e a fração com tom de voz (o sussurro e o suspiro não têm)

A linha do tempo (os segundos do vídeo; a música medida em docs/video/reel-01-devils-den.md):
  1,00 a 5,23 s a fala 1 · 5,50 s o clarão (o estrondo rola) · 6,15 a 9,86 s a fala 2 (o suspiro, "E agora...", o sussurro) · 9,6
  a 10,42 s a onda chegando · 10,42 s o vidro e o estrondo · 11,425 s a batida entra (o corpo) · 34,128 s a virada (o baque do
  título) · 38,4 a 39,804 s a música some.
"""
import os
import subprocess
import sys

import numpy as np
from scipy import signal
from scipy.io import wavfile

TAXA = 48000
DUR = 39.804
VIDEO = r"C:\Users\pedro\.devilsden-build-video\video"
PASTA = os.path.join(VIDEO, "reel-01")
MUSICA = os.path.join(PASTA, "musica.mp3")
RAIZ = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
# A narração (18/10/2026): o dono gerou duas vezes no ElevenLabs (a voz Amanda Kelly, o modelo v4) o prompt da seção 7 de
# docs/video/reel-01-devils-den.md; cada gravação traz a fala inteira duas vezes (a 1ª leitura "lenta, triste", a 2ª "baixa,
# incrédula", com o suspiro). Os cortes saíram do mapa das gravações (python lab/video/som.py falas ARQUIVO), pela medida, sem
# ninguém ouvir: (o arquivo, de e até (s, no arquivo), onde o corte começa no vídeo (s), as subidas do sussurro: (s no arquivo,
# dB) dali em diante, nos silêncios entre as palavras). Na gravação o sussurro vem 8 a 13 dB abaixo da fala e sumia embaixo da
# música e da onda: medido na mistura, o "mais nada..." ficou só 0,6 dB acima do fundo.
NARRACAO_DONO = os.path.join(RAIZ, "docs", "video", "material-bruto", "reel-01-devils-den")
FALAS = [
    # a 1ª leitura: "O fim chegou... quando nós MENOS esperávamos."
    ("narracao-elevenlabs-2.mp3", 0.08, 4.61, 0.90, ()),
    # a 2ª leitura: o suspiro, "E agora...", "não sobrou..." (+6 dB) e "mais nada..." (+9 dB)
    ("narracao-elevenlabs-2.mp3", 14.30, 18.21, 6.05, ((16.25, 6.0), (17.30, 9.0))),
]
VOZ_DB = -15.0           # o nível da fala 1 nos trechos com voz (dBFS, antes do pico final): ~9 dB acima da música abaixada
ABAIXA = 0.45            # a música abaixa 45 % (~5 dB) embaixo de cada fala
ABAIXA_SUSSURRO = 0.65   # e vai a 35 % (~9 dB) embaixo do sussurro: o quase silêncio antes da onda


def _ler_audio(caminho, canais=2):
    """Qualquer áudio para float32 a 48 kHz (pelo ffmpeg)."""
    r = subprocess.run(["ffmpeg", "-v", "error", "-i", caminho, "-f", "f32le", "-ac", str(canais), "-ar", str(TAXA), "-"],
                       capture_output=True, check=True)
    a = np.frombuffer(r.stdout, np.float32)
    return a.reshape(-1, canais).copy()


def _banda(x, baixo, alto, ordem=4):
    if baixo is None:
        sos = signal.butter(ordem, alto, btype="lowpass", fs=TAXA, output="sos")
    elif alto is None:
        sos = signal.butter(ordem, baixo, btype="highpass", fs=TAXA, output="sos")
    else:
        sos = signal.butter(ordem, [baixo, alto], btype="bandpass", fs=TAXA, output="sos")
    return signal.sosfiltfilt(sos, x, axis=0)


def _env(n, ataque, queda):
    t = np.arange(n) / TAXA
    a = np.minimum(1.0, t / max(ataque, 1e-4))
    return a * np.exp(-np.maximum(0.0, t - ataque) / max(queda, 1e-4))


def _poe(trilha, som, t0, ganho=1.0):
    i0 = int(round(t0 * TAXA))
    if i0 >= len(trilha):
        return
    n = min(len(som), len(trilha) - i0)
    if som.ndim == 1:
        som = np.stack([som, som], 1)
    trilha[i0:i0 + n] += som[:n] * ganho


def _quadros(a, jan=0.03, passo=0.01):
    J, P = int(jan * TAXA), int(passo * TAXA)
    n = 1 + max(0, (len(a) - J) // P)
    return a[np.arange(J)[None, :] + P * np.arange(n)[:, None]], P


def _nivel_com_fala(x, limiar=-38.0):
    """O nível (dB) só dos quadros de 30 ms com voz (até 'limiar' dB abaixo do mais forte): o silêncio não puxa a conta."""
    q, _ = _quadros(x)
    rms = np.sqrt((q ** 2).mean(1)) + 1e-9
    return 20 * np.log10(np.sqrt(np.mean(rms[20 * np.log10(rms / rms.max()) > limiar] ** 2)))


def falas(caminho, limiar=-38.0):
    """O mapa de uma gravação de fala (para escolher os cortes de uma narração nova): os trechos com som (até 'limiar' dB abaixo
    do pico; buracos menores que 150 ms juntam), o nível de cada um e a fração dos quadros com tom de voz (a autocorrelação passa
    de 0,45 entre 70 e 450 Hz). O sussurro e o suspiro ficam perto de 0; a fala, acima de 0,4."""
    a = _ler_audio(caminho, canais=1)[:, 0]
    q, P = _quadros(a)
    J = q.shape[1]
    rms = np.sqrt((q ** 2).mean(1)) + 1e-9
    db = 20 * np.log10(rms / np.percentile(rms, 99.5))
    w = (q - q.mean(1, keepdims=True)) * np.hanning(J)[None, :]
    ac = np.fft.irfft(np.abs(np.fft.rfft(w, 2 * J, axis=1)) ** 2, axis=1)[:, :J]
    tom = ac[:, int(TAXA / 450):int(TAXA / 70)].max(1) / (ac[:, 0] + 1e-12) > 0.45
    trechos = []
    for i in np.flatnonzero(db > limiar):
        if trechos and i - trechos[-1][1] < 15:
            trechos[-1][1] = i + 1
        else:
            trechos.append([i, i + 1])
    print(f"{caminho}: {len(a) / TAXA:.2f} s")
    print("  início     fim  duração  nível (dB)  com tom")
    for i0, i1 in trechos:
        if (i1 - i0) * P < 0.06 * TAXA:
            continue
        t0, t1 = i0 * P / TAXA, (i1 * P + J) / TAXA
        nivel = 20 * np.log10(np.sqrt(np.mean(a[int(t0 * TAXA):int(t1 * TAXA)] ** 2)) + 1e-9)
        print(f"  {t0:6.2f}  {t1:6.2f}  {t1 - t0:7.2f}  {nivel:10.1f}  {tom[i0:i1].mean():7.2f}")


def narracao():
    """As falas do dono, limpas: o corte (15 ms de entrada e 80 ms de saída, para não estalar), as subidas do sussurro (como o
    fader de quem mixa, em 60 ms, nos silêncios) e um ganho só para todas (a fala 1 no VOZ_DB). Nada de faixa estreita, eco ou
    sala. Devolve [(a fala, o segundo do vídeo onde ela entra, o segundo onde o sussurro começa ou None), ...]."""
    cortes = []
    for arq, de, ate, t0, subidas in FALAS:
        a = _ler_audio(os.path.join(NARRACAO_DONO, arq), canais=1)[:, 0].astype(np.float64)
        x = a[int(de * TAXA):int(ate * TAXA)].copy()
        g, antes, r = np.ones(len(x)), 1.0, int(0.06 * TAXA)
        for ts, db in subidas:
            i = int((ts - de) * TAXA)
            g[i - r:i] = np.linspace(antes, 10 ** (db / 20), r)
            g[i:] = antes = 10 ** (db / 20)
        x *= g
        e, s = int(0.015 * TAXA), int(0.08 * TAXA)
        x[:e] *= np.linspace(0.0, 1.0, e)
        x[-s:] *= np.linspace(1.0, 0.0, s)
        cortes.append((x, t0, t0 + subidas[0][0] - de if subidas else None))
    ganho = 10 ** ((VOZ_DB - _nivel_com_fala(cortes[0][0])) / 20)
    return [(x * ganho, t0, ts) for x, t0, ts in cortes]


def efeitos(n, rng):
    fx = np.zeros((n, 2), np.float32)
    t = np.arange(n) / TAXA
    # o vento lá fora (abafado pela janela), de 0 a 10,4 s, e o chiado da fita o vídeo inteiro
    vento = np.cumsum(rng.standard_normal(n))
    vento = _banda(vento - vento.mean(), 60, 900, 2)
    vento /= np.max(np.abs(vento)) + 1e-9
    lento = 0.6 + 0.4 * np.sin(2 * np.pi * t / 4.3 + 1.0) * np.sin(2 * np.pi * t / 2.9)
    vento *= lento * np.clip((10.42 - t) / 0.2, 0, 1)
    fx += np.stack([vento, np.roll(vento, 900)], 1) * 0.10
    chiado = _banda(rng.standard_normal((n, 2)), 3000, 12000, 2)
    fx += chiado / (np.max(np.abs(chiado)) + 1e-9) * 0.012
    # o estrondo do clarão: o grave que rola (5,5 s), com um zumbido agudo que some
    m = int(4.5 * TAXA)
    ronco = _banda(rng.standard_normal(m), None, 90, 4)
    ronco = ronco / (np.max(np.abs(ronco)) + 1e-9) * _env(m, 0.25, 1.4)
    zum = np.sin(2 * np.pi * 7800 * np.arange(m) / TAXA) * _env(m, 0.01, 0.6) * 0.05
    _poe(fx, np.stack([ronco + zum, ronco * 0.95 + zum], 1), 5.50, 0.9)
    # a onda chegando (9,6 a 10,42 s): o ronco que cresce
    m = int(0.85 * TAXA)
    cresce = _banda(rng.standard_normal(m), 40, 2500, 2)
    cresce = cresce / (np.max(np.abs(cresce)) + 1e-9) * np.linspace(0, 1, m) ** 2.2
    _poe(fx, np.stack([cresce, cresce], 1), 9.57, 0.55)
    # 10,42 s: o estrondo e o vidro estourando (os estalos agudos e o tilintar dos cacos)
    m = int(1.1 * TAXA)
    boom = _banda(rng.standard_normal(m), None, 140, 4)
    boom = boom / (np.max(np.abs(boom)) + 1e-9) * _env(m, 0.005, 0.45)
    estalo = _banda(rng.standard_normal(m), 2500, 14000, 2) * _env(m, 0.002, 0.12)
    tilim = np.zeros(m)
    for _ in range(70):
        i = int(rng.uniform(0, 0.75) * TAXA)
        f = rng.uniform(2500, 7000)
        k = int(0.09 * TAXA)
        tt = np.arange(k) / TAXA
        if i + k < m:
            tilim[i:i + k] += np.sin(2 * np.pi * f * tt) * np.exp(-tt * 45) * rng.uniform(0.2, 0.6)
    vidro = estalo / (np.max(np.abs(estalo)) + 1e-9) * 0.8 + tilim / (np.max(np.abs(tilim)) + 1e-9) * 0.45
    _poe(fx, np.stack([boom * 1.0 + vidro * 0.9, boom * 0.95 + np.roll(vidro, 300) * 0.9], 1), 10.42, 0.95)
    # 34,128 s: o baque do título (o grave curto da virada)
    m = int(2.2 * TAXA)
    baque = _banda(rng.standard_normal(m), None, 110, 4)
    baque = baque / (np.max(np.abs(baque)) + 1e-9) * _env(m, 0.004, 0.55)
    _poe(fx, np.stack([baque, baque], 1), 34.128, 0.75)
    return fx


def montar():
    os.makedirs(os.path.join(PASTA, "som"), exist_ok=True)
    n = int(round(DUR * TAXA))
    rng = np.random.default_rng(20261017)
    musica = _ler_audio(MUSICA)[:n]
    musica = np.pad(musica, ((0, max(0, n - len(musica))), (0, 0)))
    t = np.arange(n) / TAXA
    # a música: abaixa embaixo de cada fala (entra em 0,15 s, volta em 0,3 s), mais embaixo do sussurro, e some no fim (38,4 a
    # 39,804 s)
    vozes = narracao()
    ganho = np.ones(n)
    for x, t0, ts in vozes:
        a, b = t0, t0 + len(x) / TAXA
        ganho -= ABAIXA * np.clip(np.minimum((t - a) / 0.15, (b - t) / 0.3), 0, 1)
        if ts is not None:
            ganho -= (ABAIXA_SUSSURRO - ABAIXA) * np.clip(np.minimum((t - ts) / 0.3, (b - t) / 0.3), 0, 1)
    ganho *= np.clip((DUR - t) / 1.4, 0, 1)
    musica = musica * ganho[:, None]
    voz = np.zeros((n, 2), np.float32)
    for x, t0, _ in vozes:
        _poe(voz, x, t0)
    fx = efeitos(n, rng)
    for nome, faixas in (("som_com_musica.wav", (musica * 0.92, voz, fx)), ("som_sem_musica.wav", (voz, fx))):
        mix = sum(faixas)
        # o limite: nada passa de -1 dBFS (o pico normalizado, sem esmagar)
        pico = np.max(np.abs(mix))
        mix = mix * (10 ** (-1 / 20) / max(pico, 1e-9))
        wavfile.write(os.path.join(PASTA, "som", nome), TAXA, (mix * 32767).astype(np.int16))
        print(nome, f"{len(mix) / TAXA:.3f} s, pico normalizado de {pico:.2f}")


if __name__ == "__main__":
    if len(sys.argv) >= 3 and sys.argv[1] == "falas":
        for caminho in sys.argv[2:]:
            falas(caminho)
    else:
        montar()
