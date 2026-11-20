# -*- coding: utf-8 -*-
"""A ANÁLISE DO SOM GRAVADO DO JOGO (o pacote 2 da E1 da Alpha, 20/11/2026).

*** POR QUE ISTO EXISTE ***

O pedido do dono (19/11/2026, docs/design/03-alpha-jogavel.md): o eco e a reverberação nos lugares fechados (os passos e a criatura), o
vento que não se repete, o som de cada material ("o metal soa metal, a madeira soa madeira"). A foto não mostra som: o WAV do jogo (o
escritor "wave" do OpenAL Soft, ligado pelo som_wav.sh) e os passos gravar_som e gravar do roteiro dão o trecho de cada passo em
saida/NOME/som.wav (o doc 05). Este script mede o trecho:

  eventos        os sons do trecho: a hora, o pico, a frequência dominante e o centroide de cada um (o que tocou, e quando)
  rt60           o decaimento de cada estalo (a integral de Schroeder: o EDT, o T20 e o T30 levados a 60 dB): a sala contra o ar livre
  centroide      o centroide espectral, o nível (o RMS do trecho, o dos quadros ativos e o pico) e a parte grave, média e aguda: o material
  vento          a autocorrelação do envelope (50 ms): o tempo em que ele se descorrelaciona e o maior pico depois de 2 s (o vento que se
                 repete tem um pico alto no período do laço); o PNG dela
  espectrograma  o PNG do espectrograma (a frequência em escala log, de 40 Hz a 20 kHz) com o nível embaixo e os eventos marcados;
                 comprimido (256 cores): é o que vai ao Git
  tudo           o espectrograma e todas as medidas de cada som.wav de uma pasta (a saída de uma rodada): o analise.csv da pasta e, em
                 cada saida/NOME, o eventos.csv e o rt60.csv
  kit            o kit de escuta do dono: os WAV e os espectrogramas numa pasta (fora do OneDrive), numerados, com o OUVIR.txt (uma
                 linha do que ouvir em cada, e as medidas); a lista é um arquivo de linhas "caminho | o que ouvir"

*** COMO RODAR ***

    python lab/analisa_som.py tudo C:/Users/pedro/.devilsden-build/<pasta>/run/saida
    python lab/analisa_som.py eventos saida/NOME/som.wav
    python lab/analisa_som.py rt60 saida/NOME/som.wav
    python lab/analisa_som.py centroide saida/NOME/som.wav
    python lab/analisa_som.py vento saida/NOME/som.wav [--png vento.png]
    python lab/analisa_som.py espectrograma saida/NOME/som.wav [--png saida.png]
    python lab/analisa_som.py kit lista.txt --saida C:/Users/pedro/.devilsden-build/kit-escuta/NOME

*** AS CONTAS (o que cada número quer dizer) ***

- O nível em dBFS: 0 é o maior que o WAV guarda; o RMS do trecho inteiro, o dos quadros "ativos" (20 ms acima do piso + 10 dB) e o pico.
- O piso: o percentil 10 do nível em quadros de 20 ms (o ar parado do trecho).
- Os eventos: o nível sobe mais de 10 dB acima do piso (e acima de -70 dBFS) depois de pelo menos 60 ms abaixo de piso + 6 dB; dois a
  menos de 120 ms viram um. A frequência dominante e o centroide de cada um são os dos primeiros 250 ms.
- O RT60 (ISO 3382, simplificado): do pico do evento até o próximo (ou 3 s), a energia menos a do piso, integrada de trás para a frente
  (Schroeder) até onde o envelope cai a 3 dB do piso; o EDT é a reta de 0 a -10 dB, o T20 de -5 a -25 dB e o T30 de -5 a -35 dB, cada
  um levado a 60 dB. A faixa (o pico menos o piso) abaixo de 35 dB deixa o T30 vazio; abaixo de 25 dB, o T20 também.
- O centroide: a média das frequências pesada pela magnitude (quadros de 2.048 amostras), nos quadros ativos, pesada pela energia de
  cada quadro; graves < 500 Hz, médios 500 a 4.000 Hz, agudos > 4.000 Hz (a parte da energia).
- O vento: o envelope é o RMS em quadros de 50 ms, menos a média; a autocorrelação normalizada (1 no atraso 0). O tempo de
  descorrelação é o primeiro atraso abaixo de 1/e; o pico é o maior valor entre 2 s e a metade do trecho. Um laço que se repete a cada
  P segundos dá um pico perto de 1 em P; o vento sem laço fica perto de 0. (O que é "repetitivo demais" é decisão da S2: aqui só a conta.)
"""
import argparse
import csv
import math
import os
import re
import shutil
import struct
import sys

import numpy as np

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:  # noqa: BLE001
    pass

QUADRO_NIVEL_S = 0.020
QUADRO_VENTO_S = 0.050


# ---------------------------------------------------------------- a leitura

def ler_wav(caminho):
    """O WAV como matriz (amostras x canais) em -1..1, e a taxa. Lê o PCM de 8, 16, 24 e 32 bits e o float de 32, o extensível
    também, e o WAV do escritor ainda aberto (o tamanho 0xFFFFFFFF: lê até o fim do arquivo)."""
    with open(caminho, "rb") as f:
        dados = f.read()
    if dados[:4] != b"RIFF" or dados[8:12] != b"WAVE":
        raise ValueError(f"{caminho} não é WAV")
    pos, fmt, bruto = 12, None, None
    while pos + 8 <= len(dados):
        cid = dados[pos:pos + 4]
        tam = struct.unpack("<I", dados[pos + 4:pos + 8])[0]
        if cid == b"fmt ":
            fmt = dados[pos + 8:pos + 8 + tam]
        if cid == b"data":
            ini = pos + 8
            fim = len(dados) if tam == 0xFFFFFFFF or ini + tam > len(dados) else ini + tam
            bruto = dados[ini:fim]
            break
        pos += 8 + tam + (tam & 1)
    if fmt is None or bruto is None:
        raise ValueError(f"{caminho}: sem o fmt ou o data")
    codigo, canais, taxa, _, bloco, bits = struct.unpack("<HHIIHH", fmt[:16])
    if codigo == 0xFFFE and len(fmt) >= 26:
        codigo = struct.unpack("<H", fmt[24:26])[0]
    n = len(bruto) // bloco
    bruto = bruto[:n * bloco]
    if codigo == 3 and bits == 32:
        x = np.frombuffer(bruto, "<f4").astype(np.float64)
    elif codigo == 1 and bits == 16:
        x = np.frombuffer(bruto, "<i2") / 32768.0
    elif codigo == 1 and bits == 32:
        x = np.frombuffer(bruto, "<i4") / 2147483648.0
    elif codigo == 1 and bits == 24:
        b = np.frombuffer(bruto, np.uint8).reshape(-1, 3).astype(np.int32)
        v = b[:, 0] | (b[:, 1] << 8) | (b[:, 2] << 16)
        x = np.where(v >= 1 << 23, v - (1 << 24), v) / 8388608.0
    elif codigo == 1 and bits == 8:
        x = (np.frombuffer(bruto, np.uint8).astype(np.float64) - 128) / 128.0
    else:
        raise ValueError(f"{caminho}: o formato {codigo} de {bits} bits não se lê")
    return x.reshape(-1, canais), taxa


def mono(x):
    return x.mean(axis=1) if x.ndim == 2 else x


def db(v, piso=1e-12):
    return 10 * np.log10(np.maximum(v, piso))


def nivel_em_quadros(s, taxa, quadro_s=QUADRO_NIVEL_S):
    """A energia média (o quadrado) em quadros sem sobreposição, e o tempo do começo de cada um."""
    n = max(1, int(round(quadro_s * taxa)))
    k = len(s) // n
    if k == 0:
        return np.array([np.mean(s ** 2)]), np.array([0.0])
    e = (s[:k * n] ** 2).reshape(k, n).mean(axis=1)
    return e, np.arange(k) * n / taxa


def piso_db(e):
    return float(np.percentile(db(e), 10))


# ---------------------------------------------------------------- as medidas

def eventos(s, taxa):
    """Os eventos: (o começo em s, o pico em dBFS, a frequência dominante, o centroide), pela subida do nível sobre o piso."""
    e, t = nivel_em_quadros(s, taxa)
    d = db(e)
    piso = piso_db(e)
    limiar = max(piso + 10, -70)
    baixo = piso + 6
    quieto = int(round(0.060 / QUADRO_NIVEL_S))
    achados, abaixo = [], quieto
    for i, v in enumerate(d):
        if v >= limiar and abaixo >= quieto:
            if not achados or t[i] - achados[-1] > 0.120:
                achados.append(t[i])
            abaixo = 0
        elif v < baixo:
            abaixo += 1
        else:
            abaixo = 0 if v >= limiar else abaixo
    saida = []
    for k, t0 in enumerate(achados):
        a = int(t0 * taxa)
        b = min(len(s), a + int(0.25 * taxa))
        fim = int(achados[k + 1] * taxa) if k + 1 < len(achados) else len(s)
        pico = 20 * math.log10(max(1e-9, float(np.max(np.abs(s[a:fim])))))
        f, c = frequencia_dominante(s[a:b], taxa)
        saida.append((t0, pico, f, c))
    return saida, piso


def frequencia_dominante(s, taxa):
    """A frequência do maior pico do espectro (acima de 40 Hz; com a interpolação parabólica) e o centroide do pedaço."""
    if len(s) < 64:
        return float("nan"), float("nan")
    n = 1 << int(math.ceil(math.log2(max(4096, len(s)))))
    janela = np.hanning(len(s))
    m = np.abs(np.fft.rfft(s * janela, n))
    f = np.fft.rfftfreq(n, 1 / taxa)
    ok = f >= 40
    i = int(np.argmax(np.where(ok, m, 0)))
    if 0 < i < len(m) - 1 and m[i] > 0:
        a, b, c = np.log(m[i - 1] + 1e-20), np.log(m[i] + 1e-20), np.log(m[i + 1] + 1e-20)
        desl = 0.5 * (a - c) / (a - 2 * b + c) if (a - 2 * b + c) != 0 else 0
        fd = (i + desl) * taxa / n
    else:
        fd = f[i]
    cent = float(np.sum(f[ok] * m[ok]) / max(1e-20, np.sum(m[ok])))
    return float(fd), cent


def reta_db(t, edc, a, b):
    """A reta da curva de Schroeder entre a e b dB (a > b): o tempo levado a 60 dB, ou NaN se a curva não chega."""
    sel = (edc <= a) & (edc >= b)
    if np.count_nonzero(sel) < 3 or edc.min() > b:
        return float("nan")
    inc = np.polyfit(t[sel], edc[sel], 1)[0]
    return float(-60 / inc) if inc < 0 else float("nan")


def rt60(s, taxa, achados=None):
    """O decaimento de cada evento: (o começo, a faixa em dB, o EDT, o T20 e o T30 em s)."""
    if achados is None:
        achados, _ = eventos(s, taxa)
    e_todo, _ = nivel_em_quadros(s, taxa)
    piso_e = float(np.percentile(e_todo, 10))
    linhas = []
    tempos = [a[0] for a in achados]
    for k, t0 in enumerate(tempos):
        a = int(t0 * taxa)
        fim = min(len(s), int(tempos[k + 1] * taxa) if k + 1 < len(tempos) else len(s), a + int(3.0 * taxa))
        h = s[a:fim]
        if len(h) < int(0.05 * taxa):
            continue
        p = int(np.argmax(np.abs(h)))
        h2 = h[p:] ** 2
        # o envelope de 10 ms, para achar onde ele encosta no piso
        n = max(1, int(0.010 * taxa))
        k2 = len(h2) // n
        if k2 < 3:
            continue
        env = h2[:k2 * n].reshape(k2, n).mean(axis=1)
        faixa = float(db(env.max()) - db(piso_e))
        corte = k2
        for j in range(1, k2):
            if db(env[j]) < db(piso_e) + 3:
                corte = j
                break
        energia = np.maximum(h2[:corte * n] - piso_e, 0)
        if energia.sum() <= 0:
            continue
        edc = db(np.cumsum(energia[::-1])[::-1] / energia.sum())
        tt = np.arange(len(edc)) / taxa
        edt = reta_db(tt, edc, 0, -10)
        t20 = reta_db(tt, edc, -5, -25) if faixa >= 25 else float("nan")
        t30 = reta_db(tt, edc, -5, -35) if faixa >= 35 else float("nan")
        linhas.append((t0, faixa, edt, t20, t30))
    return linhas


def centroide(s, taxa):
    """O centroide (Hz) e os níveis (o RMS do trecho, o dos quadros ativos, o pico; dBFS), as partes grave, média e aguda, e a
    fração ativa."""
    rms = float(db(np.mean(s ** 2)))
    pico = 20 * math.log10(max(1e-9, float(np.max(np.abs(s)))))
    n, passo = 2048, 512
    if len(s) < n:
        return dict(centroide_hz=float("nan"), rms_dbfs=rms, ativo_dbfs=rms, pico_dbfs=pico, graves=float("nan"), medios=float("nan"),
                    agudos=float("nan"), ativa=0.0)
    k = 1 + (len(s) - n) // passo
    idx = np.arange(n)[None, :] + passo * np.arange(k)[:, None]
    q = s[idx] * np.hanning(n)[None, :]
    m = np.abs(np.fft.rfft(q, axis=1))
    f = np.fft.rfftfreq(n, 1 / taxa)
    energia = (q ** 2).mean(axis=1)
    piso = float(np.percentile(db(energia), 10))
    ativo = db(energia) >= piso + 10
    if not ativo.any():
        ativo = np.ones_like(ativo)
    cent_q = (m[ativo] * f[None, :]).sum(axis=1) / np.maximum(1e-20, m[ativo].sum(axis=1))
    peso = energia[ativo]
    cent = float(np.sum(cent_q * peso) / max(1e-30, peso.sum()))
    p = (m[ativo] ** 2).sum(axis=0)
    tot = max(1e-30, p.sum())
    return dict(centroide_hz=cent, rms_dbfs=rms, ativo_dbfs=float(db(energia[ativo].mean())), pico_dbfs=pico,
                graves=float(p[f < 500].sum() / tot), medios=float(p[(f >= 500) & (f <= 4000)].sum() / tot),
                agudos=float(p[f > 4000].sum() / tot), ativa=float(ativo.mean()))


def vento(s, taxa):
    """A autocorrelação do envelope: (os atrasos em s, a curva, o tempo de descorrelação, o pico depois de 2 s e o atraso dele)."""
    e, _ = nivel_em_quadros(s, taxa, QUADRO_VENTO_S)
    env = np.sqrt(e)
    env = env - env.mean()
    n = len(env)
    if n < 10 or np.allclose(env, 0):
        return np.array([0.0]), np.array([1.0]), float("nan"), float("nan"), float("nan")
    f = np.fft.rfft(env, 2 * n)
    ac = np.fft.irfft(f * np.conj(f))[:n]
    ac = ac / ac[0]
    atraso = np.arange(n) * QUADRO_VENTO_S
    abaixo = np.nonzero(ac < 1 / math.e)[0]
    tau = float(atraso[abaixo[0]]) if len(abaixo) else float("nan")
    janela = (atraso >= 2.0) & (atraso <= atraso[-1] / 2)
    if janela.any():
        i = int(np.argmax(np.where(janela, ac, -2)))
        return atraso, ac, tau, float(ac[i]), float(atraso[i])
    return atraso, ac, tau, float("nan"), float("nan")


# ---------------------------------------------------------------- os PNG

def comprimir_png(caminho):
    from PIL import Image
    im = Image.open(caminho).convert("RGB")
    im.quantize(colors=256, method=Image.Quantize.FASTOCTREE).save(caminho, optimize=True)


def png_espectrograma(s, taxa, saida, titulo, achados=()):
    import matplotlib
    matplotlib.use("Agg")
    import matplotlib.pyplot as plt
    n, passo = 2048, 256
    if len(s) < n:
        s = np.pad(s, (0, n - len(s)))
    k = 1 + (len(s) - n) // passo
    idx = np.arange(n)[None, :] + passo * np.arange(k)[:, None]
    q = s[idx] * np.hanning(n)[None, :]
    p = db((np.abs(np.fft.rfft(q, axis=1)) / (n / 4)) ** 2)
    f = np.fft.rfftfreq(n, 1 / taxa)
    t = (np.arange(k) * passo + n / 2) / taxa
    e, te = nivel_em_quadros(s, taxa, 0.050)
    fig, (a1, a2) = plt.subplots(2, 1, figsize=(14, 6.2), dpi=100, gridspec_kw=dict(height_ratios=[3, 1]), sharex=True)
    sel = f >= 40
    a1.pcolormesh(t, f[sel], p[:, sel].T, shading="auto", cmap="magma", vmin=-110, vmax=-10)
    a1.set_yscale("log")
    a1.set_ylim(40, min(20000, taxa / 2))
    a1.set_ylabel("Hz")
    a1.set_title(titulo, fontsize=11, loc="left")
    a2.plot(te + 0.025, db(e), color="#2b6cb0", lw=0.9)
    a2.set_ylim(-100, 0)
    a2.set_ylabel("dBFS")
    a2.set_xlabel("segundos")
    a2.grid(alpha=0.3)
    for ev in achados:
        a2.axvline(ev[0], color="#c53030", lw=0.8, alpha=0.7)
    fig.tight_layout()
    fig.savefig(saida)
    plt.close(fig)
    comprimir_png(saida)


def png_vento(atraso, ac, tau, pico, lag, saida, titulo):
    import matplotlib
    matplotlib.use("Agg")
    import matplotlib.pyplot as plt
    fig, a = plt.subplots(figsize=(10, 3.6), dpi=100)
    a.plot(atraso, ac, lw=0.9, color="#2b6cb0")
    a.axhline(1 / math.e, color="#888", lw=0.7, ls="--")
    if not math.isnan(lag):
        a.plot([lag], [pico], "o", color="#c53030")
        a.annotate(f"pico {pico:.2f} em {lag:.1f} s", (lag, pico), textcoords="offset points", xytext=(6, 6), fontsize=9)
    a.set_xlim(0, atraso[-1] / 2 if len(atraso) > 1 else 1)
    a.set_ylim(-0.5, 1.02)
    a.set_xlabel("atraso (s)")
    a.set_ylabel("autocorrelação")
    a.set_title(titulo + (f"  (descorrelação em {tau:.2f} s)" if not math.isnan(tau) else ""), fontsize=10, loc="left")
    a.grid(alpha=0.3)
    fig.tight_layout()
    fig.savefig(saida)
    plt.close(fig)
    comprimir_png(saida)


# ---------------------------------------------------------------- os comandos

def br(v, casas=1):
    return "" if v is None or (isinstance(v, float) and math.isnan(v)) else f"{v:.{casas}f}"


def cmd_eventos(args):
    x, taxa = ler_wav(args.wav)
    ev, piso = eventos(mono(x), taxa)
    print(f"{len(ev)} eventos (o piso {piso:.1f} dBFS):")
    for t0, pico, fd, c in ev:
        print(f"  {t0:7.2f} s  pico {pico:6.1f} dBFS  dominante {br(fd, 0):>6} Hz  centroide {br(c, 0):>6} Hz")


def cmd_rt60(args):
    x, taxa = ler_wav(args.wav)
    linhas = rt60(mono(x), taxa)
    print(f"{len(linhas)} estalos:")
    for t0, faixa, edt, t20, t30 in linhas:
        print(f"  {t0:7.2f} s  faixa {faixa:5.1f} dB  EDT {br(edt, 2):>5} s  T20 {br(t20, 2):>5} s  T30 {br(t30, 2):>5} s")


def cmd_centroide(args):
    x, taxa = ler_wav(args.wav)
    c = centroide(mono(x), taxa)
    print(f"centroide {c['centroide_hz']:.0f} Hz; RMS {c['rms_dbfs']:.1f} dBFS, ativo {c['ativo_dbfs']:.1f}, pico {c['pico_dbfs']:.1f}; "
          f"graves {100 * c['graves']:.0f}%, médios {100 * c['medios']:.0f}%, agudos {100 * c['agudos']:.0f}%; ativo {100 * c['ativa']:.0f}% "
          f"do trecho")


def cmd_vento(args):
    x, taxa = ler_wav(args.wav)
    atraso, ac, tau, pico, lag = vento(mono(x), taxa)
    print(f"o envelope de {len(x) / taxa:.1f} s: descorrelação em {br(tau, 2)} s; o maior pico depois de 2 s: {br(pico, 2)} em {br(lag, 1)} s")
    if args.png:
        png_vento(atraso, ac, tau, pico, lag, args.png, os.path.basename(args.wav))
        print("o PNG:", args.png)


def cmd_espectrograma(args):
    x, taxa = ler_wav(args.wav)
    s = mono(x)
    ev, _ = eventos(s, taxa)
    saida = args.png or os.path.splitext(args.wav)[0] + "_espectrograma.png"
    png_espectrograma(s, taxa, saida, f"{args.wav}: {len(s) / taxa:.1f} s, {taxa} Hz, {x.shape[1]} canais", ev)
    print("o PNG:", saida, f"({os.path.getsize(saida) / 1e3:.0f} KB)")


def analisar(wav, pasta_png=None, nome=None):
    """Tudo de um som.wav: o espectrograma ao lado, o eventos.csv e o rt60.csv; devolve a linha do analise.csv."""
    x, taxa = ler_wav(wav)
    s = mono(x)
    nome = nome or os.path.basename(os.path.dirname(os.path.abspath(wav)))
    pasta = pasta_png or os.path.dirname(os.path.abspath(wav))
    ev, piso = eventos(s, taxa)
    linhas_rt = rt60(s, taxa, ev)
    c = centroide(s, taxa)
    dur = len(s) / taxa
    png_espectrograma(s, taxa, os.path.join(pasta, "espectrograma.png"),
                      f"{nome}: {dur:.1f} s, RMS {c['rms_dbfs']:.1f} dBFS, pico {c['pico_dbfs']:.1f} dBFS, centroide {c['centroide_hz']:.0f} Hz",
                      ev)
    with open(os.path.join(pasta, "eventos.csv"), "w", encoding="utf-8", newline="") as f:
        w = csv.writer(f)
        w.writerow(["tempo_s", "pico_dbfs", "dominante_hz", "centroide_hz"])
        for t0, pico, fd, cc in ev:
            w.writerow([br(t0, 3), br(pico, 1), br(fd, 1), br(cc, 0)])
    with open(os.path.join(pasta, "rt60.csv"), "w", encoding="utf-8", newline="") as f:
        w = csv.writer(f)
        w.writerow(["tempo_s", "faixa_db", "edt_s", "t20_s", "t30_s"])
        for t0, faixa, edt, t20, t30 in linhas_rt:
            w.writerow([br(t0, 3), br(faixa, 1), br(edt, 3), br(t20, 3), br(t30, 3)])
    tau = pico_v = lag = float("nan")
    if dur >= 20:
        atraso, ac, tau, pico_v, lag = vento(s, taxa)
        png_vento(atraso, ac, tau, pico_v, lag, os.path.join(pasta, "vento.png"), nome)

    def mediana(i):
        v = [l[i] for l in linhas_rt if not math.isnan(l[i])]
        return float(np.median(v)) if v else float("nan")

    return dict(nome=nome, segundos=br(dur, 2), taxa=taxa, canais=x.shape[1], rms_dbfs=br(c["rms_dbfs"]), ativo_dbfs=br(c["ativo_dbfs"]),
                pico_dbfs=br(c["pico_dbfs"]), piso_dbfs=br(piso), centroide_hz=br(c["centroide_hz"], 0), graves=br(c["graves"], 3),
                medios=br(c["medios"], 3), agudos=br(c["agudos"], 3), eventos=len(ev), edt_mediana_s=br(mediana(2), 3),
                t20_mediana_s=br(mediana(3), 3), t30_mediana_s=br(mediana(4), 3), vento_descorrelacao_s=br(tau, 2),
                vento_pico=br(pico_v, 3), vento_pico_atraso_s=br(lag, 2))


def cmd_tudo(args):
    wavs = []
    if os.path.isfile(args.pasta):
        wavs = [args.pasta]
    else:
        for raiz, _, arquivos in os.walk(args.pasta):
            if "som.wav" in arquivos:
                wavs.append(os.path.join(raiz, "som.wav"))
    wavs.sort()
    if not wavs:
        print("nenhum som.wav em", args.pasta)
        sys.exit(1)
    linhas = []
    for w in wavs:
        try:
            l = analisar(w)
        except Exception as e:  # noqa: BLE001
            print(f"ERRO em {w}: {e}")
            continue
        linhas.append(l)
        print(f"{l['nome']}: {l['segundos']} s; RMS {l['rms_dbfs']} dBFS (ativo {l['ativo_dbfs']}, pico {l['pico_dbfs']}, piso {l['piso_dbfs']}); "
              f"centroide {l['centroide_hz']} Hz; {l['eventos']} eventos; EDT {l['edt_mediana_s'] or '-'} s, T20 {l['t20_mediana_s'] or '-'} s"
              + (f"; o vento: descorrelação {l['vento_descorrelacao_s']} s, pico {l['vento_pico']} em {l['vento_pico_atraso_s']} s"
                 if l["vento_pico"] else ""))
    if os.path.isdir(args.pasta) and linhas:
        with open(os.path.join(args.pasta, "analise.csv"), "w", encoding="utf-8", newline="") as f:
            w = csv.DictWriter(f, fieldnames=list(linhas[0].keys()))
            w.writeheader()
            w.writerows(linhas)
        print("o resumo:", os.path.join(args.pasta, "analise.csv"))


def cmd_kit(args):
    """O kit de escuta: cada linha da lista é "caminho | o que ouvir" (o caminho é o som.wav ou a pasta dele)."""
    os.makedirs(args.saida, exist_ok=True)
    itens = []
    for linha in open(args.lista, encoding="utf-8"):
        linha = linha.strip()
        if not linha or linha.startswith("#"):
            continue
        caminho, _, ouvir = (p.strip() for p in linha.partition("|"))
        caminho = re.sub(r"^/([A-Za-z])/", lambda m: m.group(1) + ":/", caminho)  # o caminho do Git Bash (/c/...) no Python do Windows
        wav = os.path.join(caminho, "som.wav") if os.path.isdir(caminho) else caminho
        itens.append((wav, ouvir))
    texto = ["O KIT DE ESCUTA (o som do jogo, gravado pelo próprio jogo; o pacote 2 da E1 da Alpha)", "",
             "Cada número tem o WAV (para ouvir, de fone) e o PNG (o espectrograma: o tempo para a direita, o grave embaixo e o agudo em",
             "cima; o claro é forte). Embaixo de cada um, o que ouvir e as medidas.", ""]
    for i, (wav, ouvir) in enumerate(itens, 1):
        nome = os.path.basename(os.path.dirname(os.path.abspath(wav))) if os.path.basename(wav) == "som.wav" else \
            os.path.splitext(os.path.basename(wav))[0]
        base = f"{i:02d}_{nome}"
        shutil.copyfile(wav, os.path.join(args.saida, base + ".wav"))
        tmp = os.path.join(args.saida, "_tmp")
        os.makedirs(tmp, exist_ok=True)
        l = analisar(wav, tmp, nome)
        shutil.move(os.path.join(tmp, "espectrograma.png"), os.path.join(args.saida, base + ".png"))
        shutil.rmtree(tmp, ignore_errors=True)
        texto += [f"{i:02d}  {base}.wav  ({l['segundos']} s)", f"    o que ouvir: {ouvir or '-'}",
                  f"    as medidas: RMS {l['rms_dbfs']} dBFS, pico {l['pico_dbfs']} dBFS, centroide {l['centroide_hz']} Hz, {l['eventos']} eventos"
                  + (f", EDT {l['edt_mediana_s']} s" if l["edt_mediana_s"] else "") + (f", T20 {l['t20_mediana_s']} s" if l["t20_mediana_s"] else ""),
                  ""]
    with open(os.path.join(args.saida, "OUVIR.txt"), "w", encoding="utf-8") as f:
        f.write("\n".join(texto))
    print(f"o kit: {len(itens)} sons em {args.saida} (o OUVIR.txt)")


def main():
    a = argparse.ArgumentParser(description="a análise do som gravado do jogo (o RT60, o centroide, o vento, o espectrograma)")
    sub = a.add_subparsers(dest="cmd", required=True)
    for nome in ("eventos", "rt60", "centroide"):
        p = sub.add_parser(nome)
        p.add_argument("wav")
    p = sub.add_parser("vento")
    p.add_argument("wav")
    p.add_argument("--png")
    p = sub.add_parser("espectrograma")
    p.add_argument("wav")
    p.add_argument("--png")
    p = sub.add_parser("tudo")
    p.add_argument("pasta")
    p = sub.add_parser("kit")
    p.add_argument("lista")
    p.add_argument("--saida", required=True)
    args = a.parse_args()
    dict(eventos=cmd_eventos, rt60=cmd_rt60, centroide=cmd_centroide, vento=cmd_vento, espectrograma=cmd_espectrograma, tudo=cmd_tudo,
         kit=cmd_kit)[args.cmd](args)


if __name__ == "__main__":
    main()
