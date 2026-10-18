# -*- coding: utf-8 -*-
"""A narracao dos videos pela voz neural da Microsoft (o pacote edge-tts), escolha do dono em 17/10/2026.

O edge-tts manda SO o texto da fala ao servico online da Microsoft e devolve o audio. Ele mora num
ambiente isolado fora do OneDrive (C:\\Users\\pedro\\.devilsden-build-video\\video\\venv), entao este script
roda com o Python de la':

    C:\\Users\\pedro\\.devilsden-build-video\\video\\venv\\Scripts\\python.exe lab/video/narracao.py reel-01

Cada peca tem as suas falas na tabela FALAS (uma fala por trecho: o video encaixa cada uma no seu
tempo). Sai um .wav 48 kHz mono por fala e por voz, em <build>/video/<peca>/narracao/, para escolher
de ouvido e de medida (a duracao de cada take e' impressa).
"""
import asyncio
import os
import subprocess
import sys

import edge_tts

BUILD = os.path.join(os.path.expanduser("~"), ".devilsden-build-video", "video")

# as falas de cada peca: (nome do trecho, texto)
FALAS = {
    "reel-01": [
        ("fala1", "O fim chegou quando nós menos esperávamos,"),
        ("fala2", "e agora não sobrou mais nada."),
    ],
}

# as vozes em portugues do Brasil do servico (listadas em 17/10/2026) e o jeito de cada take:
# (voz, velocidade, tom). Mais lento e mais grave soa como quem conta o fim do mundo.
VOZES = [
    ("pt-BR-AntonioNeural", "-14%", "-6Hz"),
    ("pt-BR-FranciscaNeural", "-12%", "-2Hz"),
    ("pt-BR-ThalitaMultilingualNeural", "-12%", "-2Hz"),
]


async def gerar(texto, voz, taxa, tom, mp3):
    com = edge_tts.Communicate(texto, voz, rate=taxa, pitch=tom)
    await com.save(mp3)


def duracao(arq):
    r = subprocess.run(["ffprobe", "-v", "error", "-show_entries", "format=duration", "-of",
                        "default=nw=1:nk=1", arq], capture_output=True, text=True)
    return float(r.stdout.strip() or 0)


def main():
    peca = sys.argv[1] if len(sys.argv) > 1 else "reel-01"
    pasta = os.path.join(BUILD, peca, "narracao")
    os.makedirs(pasta, exist_ok=True)
    for voz, taxa, tom in VOZES:
        curta = voz.split("-")[2].replace("Neural", "").replace("Multilingual", "").lower()
        for nome, texto in FALAS[peca]:
            mp3 = os.path.join(pasta, f"{nome}_{curta}.mp3")
            wav = os.path.join(pasta, f"{nome}_{curta}.wav")
            asyncio.run(gerar(texto, voz, taxa, tom, mp3))
            # 48 kHz mono, sem o silencio do comeco e do fim (o encaixe no video e' por tempo)
            subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", mp3, "-af",
                            "silenceremove=start_periods=1:start_threshold=-50dB,areverse,"
                            "silenceremove=start_periods=1:start_threshold=-50dB,areverse",
                            "-ar", "48000", "-ac", "1", wav], check=True)
            print(f"{nome:6s} {curta:9s} {duracao(wav):5.2f} s  {wav}")


if __name__ == "__main__":
    main()
