# -*- coding: utf-8 -*-
"""A CAPTURA DO PASSO gravar: o vídeo, a folha de 12 quadros e os PNG apagados (o pacote 2 da E1 da Alpha, 20/11/2026).

*** POR QUE ISTO EXISTE ***

O passo `gravar SEGUNDOS NOME [QPS] [interface] [fundo]` do roteiro (o mod dev; o doc 05) grava os quadros do jogo em
`saida/NOME/quadros/NNNNN.png` (fora do OneDrive), a hora de cada um no `gravar.csv`, e o trecho do som em `saida/NOME/som.wav` quando o
jogo grava o WAV (o `som_wav.sh` da pasta do integrador). Este script, depois da rodada:
1. faz a FOLHA (`folha.png`): 12 quadros espalhados pela gravação, 4 x 3, com a hora de cada um: o que os "olhos" (o agente curto de
   contexto limpo da estação) olham, e o que vai ao Git (comprimida);
2. junta o VÍDEO (`video.mp4`, H.264): cada quadro na hora dele (o concat do ffmpeg com a duração de cada um), no ritmo pedido, e o som
   do trecho (AAC) quando há;
3. APAGA os PNG (~1 MB cada: o disco de um pacote), só depois do vídeo conferido pelo ffprobe.

*** COMO RODAR ***

    python lab/captura.py C:/Users/pedro/.devilsden-build/<pasta>/run/saida          todas as gravações da saída
    python lab/captura.py C:/Users/pedro/.devilsden-build/<pasta>/run/saida/NOME     uma só
    --manter-png      não apaga os PNG
    --quadros N       a folha com N quadros (12)

O ffmpeg: o do PATH, ou a variável DD_FFMPEG (o ffprobe ao lado dele). A gravação já juntada (sem PNG, com o video.mp4) é pulada.
Sai com 1 se alguma gravação falhou (os PNG dela ficam).
"""
import argparse
import csv
import os
import shutil
import subprocess
import sys

from PIL import Image, ImageDraw, ImageFont

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:  # noqa: BLE001
    pass

LARGURA_DA_FOLHA = 480  # cada quadro na folha (a metade dos 960 do PNG)
COLUNAS = 4


def ferramenta(nome):
    """O ffmpeg ou o ffprobe: o DD_FFMPEG (e o irmão dele), ou o do PATH."""
    dd = os.environ.get("DD_FFMPEG")
    if dd:
        p = dd if nome == "ffmpeg" else os.path.join(os.path.dirname(dd), nome + os.path.splitext(dd)[1])
        if os.path.exists(p):
            return p
    p = shutil.which(nome)
    if not p:
        raise SystemExit(f"o {nome} não está no PATH (ou ponha o caminho do ffmpeg em DD_FFMPEG)")
    return p


def fonte(tamanho):
    for n in (r"C:\Windows\Fonts\segoeui.ttf", r"C:\Windows\Fonts\arial.ttf"):
        if os.path.exists(n):
            return ImageFont.truetype(n, tamanho)
    return ImageFont.load_default()


def ler_csv(caminho):
    with open(caminho, encoding="utf-8", newline="") as f:
        return list(csv.DictReader(f))


def gravacoes(alvo):
    """As pastas de gravação: a dada (com o gravar.csv) ou as filhas dela que têm."""
    if os.path.exists(os.path.join(alvo, "gravar.csv")):
        return [alvo]
    return sorted(os.path.join(alvo, d) for d in os.listdir(alvo) if os.path.exists(os.path.join(alvo, d, "gravar.csv")))


def folha(pasta, nome, quadros, total, segundos, qps, n_folha):
    """A folha: n_folha quadros espalhados, 4 por linha, a hora e o número em cima de cada um; comprimida (256 cores)."""
    escolhidos = [quadros[round(i * (len(quadros) - 1) / max(1, n_folha - 1))] for i in range(min(n_folha, len(quadros)))]
    vistos, unicos = set(), []
    for q in escolhidos:
        if q["arquivo"] not in vistos:
            vistos.add(q["arquivo"])
            unicos.append(q)
    im0 = Image.open(os.path.join(pasta, unicos[0]["arquivo"]))
    w = LARGURA_DA_FOLHA
    h = round(im0.height * w / im0.width)
    faixa, margem, topo = 26, 6, 40
    linhas = (len(unicos) + COLUNAS - 1) // COLUNAS
    f = Image.new("RGB", (COLUNAS * w + (COLUNAS + 1) * margem, topo + linhas * (h + faixa + margem) + margem), (24, 24, 24))
    g = ImageDraw.Draw(f)
    g.text((margem + 4, 8), f"{nome}: {len(unicos)} de {total} quadros, {segundos:.1f} s, {qps} por segundo".replace(".", ","),
           fill=(240, 240, 240), font=fonte(20))
    fl = fonte(15)
    for i, q in enumerate(unicos):
        x = margem + (i % COLUNAS) * (w + margem)
        y = topo + (i // COLUNAS) * (h + faixa + margem)
        g.rectangle([x, y, x + w - 1, y + faixa - 1], fill=(40, 40, 40))
        t = float(q["tempo_ms"]) / 1000
        g.text((x + 6, y + 4), f"t = {t:.1f} s  ·  quadro {q['quadro']}".replace(".", ",", 1), fill=(235, 235, 235), font=fl)
        im = Image.open(os.path.join(pasta, q["arquivo"])).convert("RGB").resize((w, h), Image.LANCZOS)
        f.paste(im, (x, y + faixa))
    saida = os.path.join(pasta, "folha.png")
    f.quantize(colors=256, method=Image.Quantize.FASTOCTREE, dither=Image.Dither.FLOYDSTEINBERG).save(saida, optimize=True)
    return saida, len(unicos)


def video(pasta, quadros, qps, ffmpeg, ffprobe):
    """O vídeo: o concat com a duração de cada quadro (a hora do seguinte menos a dele; o último, 1/qps), no ritmo pedido; o som junto."""
    lista = os.path.join(pasta, "quadros.ffconcat")
    with open(lista, "w", encoding="utf-8", newline="\n") as f:
        f.write("ffconcat version 1.0\n")
        for i, q in enumerate(quadros):
            dur = (float(quadros[i + 1]["tempo_ms"]) - float(q["tempo_ms"])) / 1000 if i + 1 < len(quadros) else 1 / qps
            f.write(f"file '{q['arquivo']}'\nduration {max(dur, 0.001):.4f}\n")
        f.write(f"file '{quadros[-1]['arquivo']}'\n")  # o último de novo: a duração do último só vale assim (o concat do ffmpeg)
    saida = os.path.join(pasta, "video.mp4")
    som = os.path.join(pasta, "som.wav")
    cmd = [ffmpeg, "-y", "-hide_banner", "-loglevel", "error", "-f", "concat", "-safe", "0", "-i", lista]
    tem_som = os.path.exists(som) and os.path.getsize(som) > 1000
    if tem_som:
        cmd += ["-i", som]
    cmd += ["-vf", "scale=trunc(iw/2)*2:trunc(ih/2)*2", "-fps_mode", "cfr", "-r", str(qps), "-c:v", "libx264", "-preset", "veryfast",
            "-crf", "23", "-pix_fmt", "yuv420p"]
    if tem_som:
        cmd += ["-c:a", "aac", "-b:a", "160k"]
    cmd += ["-movflags", "+faststart", saida]
    r = subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8", errors="replace")
    if r.returncode != 0:
        raise RuntimeError("o ffmpeg falhou: " + r.stderr.strip()[-600:])
    dur = subprocess.run([ffprobe, "-v", "error", "-show_entries", "format=duration", "-of", "default=nw=1:nk=1", saida],
                         capture_output=True, text=True).stdout.strip()
    if not dur or float(dur) <= 0:
        raise RuntimeError("o vídeo saiu sem duração")
    os.remove(lista)
    return saida, float(dur), tem_som


def juntar(pasta, args, ffmpeg, ffprobe):
    nome = os.path.basename(os.path.normpath(pasta))
    linhas = ler_csv(os.path.join(pasta, "gravar.csv"))
    resumo = ler_csv(os.path.join(pasta, "gravar_resumo.csv")) if os.path.exists(os.path.join(pasta, "gravar_resumo.csv")) else [{}]
    qps = int((resumo[0] or {}).get("qps_pedido") or 20)
    quadros = [q for q in linhas if os.path.exists(os.path.join(pasta, q["arquivo"]))]
    if not quadros:
        if os.path.exists(os.path.join(pasta, "video.mp4")):
            print(f"{nome}: já juntada (o video.mp4, sem os PNG)")
            return True
        print(f"{nome}: ERRO: nenhum PNG dos {len(linhas)} quadros do gravar.csv")
        return False
    segundos = float(quadros[-1]["tempo_ms"]) / 1000 + 1 / qps
    f, n = folha(pasta, nome, quadros, len(linhas), segundos, qps, args.quadros)
    v, dur, tem_som = video(pasta, quadros, qps, ffmpeg, ffprobe)
    mb_png = sum(os.path.getsize(os.path.join(pasta, q["arquivo"])) for q in quadros) / 1e6
    apagados = ""
    if not args.manter_png:
        for q in quadros:
            os.remove(os.path.join(pasta, q["arquivo"]))
        d = os.path.join(pasta, "quadros")
        if os.path.isdir(d) and not os.listdir(d):
            os.rmdir(d)
        apagados = f"; os {len(quadros)} PNG apagados ({mb_png:.0f} MB)"
    faltam = len(linhas) - len(quadros)
    print(f"{nome}: {len(quadros)} quadros{f' ({faltam} sem PNG)' if faltam else ''} -> video.mp4 ({dur:.1f} s, "
          f"{os.path.getsize(v) / 1e6:.1f} MB, {'com o som' if tem_som else 'sem o som'}) e folha.png ({n} quadros, "
          f"{os.path.getsize(f) / 1e3:.0f} KB){apagados}")
    return True


def main():
    a = argparse.ArgumentParser(description="junta os quadros do passo gravar num vídeo, faz a folha e apaga os PNG")
    a.add_argument("alvo", help="a pasta saida (todas as gravações) ou saida/NOME (uma)")
    a.add_argument("--manter-png", action="store_true")
    a.add_argument("--quadros", type=int, default=12)
    args = a.parse_args()
    ffmpeg, ffprobe = ferramenta("ffmpeg"), ferramenta("ffprobe")
    pastas = gravacoes(args.alvo)
    if not pastas:
        print("nenhuma gravação (pasta com o gravar.csv) em", args.alvo)
        sys.exit(1)
    ok = True
    for p in pastas:
        try:
            ok &= juntar(p, args, ffmpeg, ffprobe)
        except Exception as e:  # noqa: BLE001
            print(f"{os.path.basename(p)}: ERRO: {e} (os PNG ficam)")
            ok = False
    sys.exit(0 if ok else 1)


if __name__ == "__main__":
    main()
