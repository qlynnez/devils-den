# -*- coding: utf-8 -*-
"""GERA os sons do Devils Den por codigo (ruido filtrado), como as texturas: nada copiado da Mojang.

*** REGRAS (as mesmas das texturas, memoria arte-texturas-e-modelos) ***

- Som NOSSO, do zero: ruido sintetizado e filtrado, nenhum trecho de audio de terceiros.
- Semente fixa: rodar de novo da' o mesmo som (o Git so' muda quando o som muda).
- O jogo pede OGG Vorbis MONO (som posicional). O numpy e o scipy fazem o WAV; o ffmpeg (ja'
  instalado na maquina, pelo winget) converte.
- O dono aprova ouvindo DENTRO do jogo.

    python lab/gera_sons.py

Os sons (mod devilsden_atmosfera, assets/devilsden_atmosfera/sounds/):
  vento.ogg        12 s, o fundo dos biomas; emenda sem pulo (o jogo repete sem parar)
  rajada_1..3.ogg  ~3 s, as rajadas das tempestades de areia e de poeira
  tremor_1..2.ogg  ~3 s, o ronco do terremoto e da grande erupcao
"""
import os
import shutil
import subprocess
import sys
import tempfile

import numpy as np
from scipy import signal
from scipy.io import wavfile

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SAIDA = os.path.join(RAIZ, "mods", "atmosfera", "src", "main", "resources", "assets", "devilsden_atmosfera", "sounds")
TAXA = 44100


def banda(x, baixo, alto, ordem=4):
    """Filtro passa-faixa (ou passa-baixa, se baixo for None)."""
    if baixo is None:
        sos = signal.butter(ordem, alto, btype="lowpass", fs=TAXA, output="sos")
    else:
        sos = signal.butter(ordem, [baixo, alto], btype="bandpass", fs=TAXA, output="sos")
    return signal.sosfiltfilt(sos, x)


def ruido_marrom(rng, n):
    """Ruido 'marrom' (grave, como vento ao longe): soma do ruido branco, sem a deriva."""
    x = np.cumsum(rng.standard_normal(n))
    return banda(x - np.mean(x), 20, 8000, ordem=2)


def curva_lenta(rng, n, periodos, minimo=0.0, maximo=1.0):
    """Uma curva suave (soma de senos lentos de fase sorteada), de 'minimo' a 'maximo'."""
    t = np.arange(n) / TAXA
    c = sum(np.sin(2 * np.pi * t / p + rng.uniform(0, 2 * np.pi)) for p in periodos)
    c = (c - c.min()) / (c.max() - c.min() + 1e-9)
    return minimo + (maximo - minimo) * c


def normalizar(x, pico_db=-3.0):
    return x / (np.max(np.abs(x)) + 1e-9) * 10 ** (pico_db / 20)


def vento():
    """O vento de fundo: grave e constante, com lufadas lentas e um assobio fraco. Gera 14 s e
    funde os 2 s do fim com os do começo: o laço de 12 s emenda sem pulo."""
    rng = np.random.default_rng(9001)
    n, f = 14 * TAXA, 2 * TAXA
    base = banda(ruido_marrom(rng, n), 50, 650) * curva_lenta(rng, n, (3.1, 5.3, 8.7), 0.45, 1.0)
    assobio = banda(rng.standard_normal(n), 500, 900) * curva_lenta(rng, n, (2.3, 4.1), 0.0, 1.0) ** 2
    x = normalizar(base) + 0.12 * normalizar(assobio)
    fusao = np.linspace(0, 1, f)
    laco = x[:12 * TAXA].copy()
    laco[:f] = x[12 * TAXA:] * (1 - fusao) + x[:f] * fusao
    return normalizar(laco, -9.0)


def rajada(semente, centro):
    """Uma rajada: um sopro forte que sobe em meio segundo e some em um segundo e meio."""
    rng = np.random.default_rng(semente)
    n = int(3.2 * TAXA)
    t = np.arange(n) / TAXA
    envelope = np.clip(t / 0.5, 0, 1) * np.clip((3.2 - t) / 1.6, 0, 1)
    chiado = banda(rng.standard_normal(n), centro * 0.4, centro * 2.2) * curva_lenta(rng, n, (0.7, 1.3), 0.5, 1.0)
    grave = banda(ruido_marrom(rng, n), 60, 500)
    return normalizar((normalizar(chiado) + 0.6 * normalizar(grave)) * envelope, -3.0)


def tremor(semente):
    """O ronco do chão: grave fundo, pulsando, com estalos de pedra no meio."""
    rng = np.random.default_rng(semente)
    n = int(3.0 * TAXA)
    t = np.arange(n) / TAXA
    envelope = np.clip(t / 0.3, 0, 1) * np.clip((3.0 - t) / 1.2, 0, 1)
    # ⛑ 03/10/2026 — so' abaixo de 90 Hz, o ronco some em caixa de som de notebook: um corpo de 90 a
    # 260 Hz junto faz o tremor ser ouvido em qualquer lugar.
    grave = banda(rng.standard_normal(n), None, 140, ordem=6) + 0.5 * banda(rng.standard_normal(n), 90, 260)
    ronco = grave * (0.7 + 0.3 * np.sin(2 * np.pi * 7 * t))
    estalos = np.zeros(n)
    for _ in range(9):
        inicio = rng.integers(0, n - TAXA // 4)
        duracao = int(rng.uniform(0.03, 0.12) * TAXA)
        trecho = rng.standard_normal(duracao) * np.exp(-np.linspace(0, 6, duracao))
        estalos[inicio:inicio + duracao] += trecho * rng.uniform(0.3, 1.0)
    estalos = banda(estalos, 120, 900)
    return normalizar((normalizar(ronco) + 0.2 * normalizar(estalos)) * envelope, -2.0)


SONS = [
    ("vento", vento),
    ("rajada_1", lambda: rajada(9101, 700)),
    ("rajada_2", lambda: rajada(9102, 900)),
    ("rajada_3", lambda: rajada(9103, 550)),
    ("tremor_1", lambda: tremor(9201)),
    ("tremor_2", lambda: tremor(9202)),
]


def ffmpeg():
    caminho = shutil.which("ffmpeg")
    if caminho is None:
        print("  *** ffmpeg nao encontrado no PATH (o winget instala: Gyan.FFmpeg)")
        sys.exit(1)
    return caminho


if __name__ == "__main__":
    exe = ffmpeg()
    os.makedirs(SAIDA, exist_ok=True)
    with tempfile.TemporaryDirectory() as tmp:
        for nome, gerar in SONS:
            onda = os.path.join(tmp, nome + ".wav")
            wavfile.write(onda, TAXA, (gerar() * 32767).astype(np.int16))
            destino = os.path.join(SAIDA, nome + ".ogg")
            subprocess.run([exe, "-y", "-loglevel", "error", "-i", onda, "-ac", "1", "-c:a", "libvorbis", "-q:a", "4",
                            "-map_metadata", "-1", "-fflags", "+bitexact", "-flags:a", "+bitexact", destino], check=True)
            print(f"  {destino} ({os.path.getsize(destino) // 1024} KB)")
