# -*- coding: utf-8 -*-
"""OS SONS DA CRIATURA: as tomadas gravadas viram os .ogg do mod (a V6 da Alpha jogável, 20/11/2026).

*** A REGRA (a lição o-som-organico-nao-sai-do-codigo) ***

O som orgânico vem de GRAVAÇÃO (as tomadas do ElevenLabs que o dono gerou, ou a reserva CC0 que ele baixa), nunca do código. Este script
só CORTA, apara o silêncio das pontas, põe as rampas, iguala o nível, filtra as camadas da distância (o ar come o agudo) e codifica: nenhum
som ORGÂNICO nasce aqui. A música "GHOSTEMANE - BONESAW" do zip do trailer NUNCA entra: a fonte é recusada pelo nome e pela duração (> 10 s).

A exceção (a J3, o susto que mata no escuro, 26/11/2026; o pedido da J3, item 10): o IMPACTO grave e o CHIADO que tocam por baixo da voz
dela no susto nascem aqui, pelo gerador (a origem "codigo" da lista, o campo "gerador" da fonte, com a semente de cada variante). É o que a
lição permite: o ruído e o baque, nunca a voz, a respiração ou o rangido. Mesma semente, mesmo som (bit a bit, como os outros .ogg).

*** O QUE LÊ E O QUE ESCREVE ***

    lab/criaturas/sons_da_criatura.json      a LISTA (dado): as origens com a licença, as fontes, os cortes e os eventos
    o zip das tomadas (só lido, na memória)   nada da fonte é copiado para o repositório
  escreve, no mod devilsden_criaturas (mods/criaturas/src/main/resources/assets/devilsden_criaturas/):
    sounds/criatura/<camada>/<corte>.ogg     OGG Vorbis MONO, 44,1 kHz, q4, bit a bit igual a cada rodada (o -fflags +bitexact)
    sounds.json                               os eventos criatura.<evento>.<camada>, a legenda e a atenuação de cada camada
    sounds/creditos.txt                       uma linha por .ogg: a origem, o crédito, o autor, a licença, a data e o trecho da fonte

*** COMO RODAR ***

    python lab/sons_da_criatura.py                     gera tudo (o zip: --zip, ou o do checkout principal, ou o da pasta do vídeo)
    python lab/sons_da_criatura.py --prancha X.png     e a prancha dos espectrogramas (a camada perto de cada corte; as 3 camadas de 3)
    python lab/sons_da_criatura.py --kit PASTA         e o kit de escuta do dono (fora do Git): as faixas, as camadas, os alarmes
    python lab/sons_da_criatura.py --portao            NÃO gera: sai com 1 se algum .ogg do mod vem de origem sem o sim do dono (a Q15)
    python lab/sons_da_criatura.py --fontes PASTA      as fontes que não estão no zip (a reserva CC0: o campo "arquivo" dentro da PASTA)
    python lab/sons_da_criatura.py --so-json           NÃO corta nada: reescreve só os dois sounds.json e o creditos.txt a partir das listas

*** OS SONS DO ELEVENLABS DE 05/12/2026 (os pedidos 1 a 31 do 07-sons) ***

Os .ogg deles (os 4 mobs do Nether e as 3 criaturas novas) são feitos pelo lab/sons_eleven.py (a lista lab/criaturas/sons_eleven.json;
o que saiu de cada corte fica no lab/criaturas/sons_eleven_cortes.json). Este script os junta: os eventos das criaturas novas no
sounds.json do mod (o sons_das_novas.json com o "pedido"), os sons do JOGO trocados no assets/minecraft/sounds.json do mod (com o
"replace": true), as linhas deles no creditos.txt e no portão.

Trocar um som é editar a LISTA e rodar de novo: nenhuma linha de Java muda (o portão da licença: docs/arquitetura/23-o-som.md).
"""
import io
import json
import os
import shutil
import subprocess
import sys
import tempfile
import zipfile

import numpy as np
from scipy import signal
from scipy.io import wavfile

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
LISTA = os.path.join(RAIZ, "lab", "criaturas", "sons_da_criatura.json")
# os sons provisórios das criaturas novas (04/12/2026): só referências a eventos do jogo, juntados ao sounds.json (a especificação 08, seção 1)
LISTA_DAS_NOVAS = os.path.join(RAIZ, "lab", "criaturas", "sons_das_novas.json")
# os sons do ElevenLabs de 05/12/2026 (os pedidos do 07-sons): a lista e o que saiu de cada corte (o lab/sons_eleven.py escreve)
LISTA_ELEVEN = os.path.join(RAIZ, "lab", "criaturas", "sons_eleven.json")
CORTES_ELEVEN = os.path.join(RAIZ, "lab", "criaturas", "sons_eleven_cortes.json")
# os sons do jogo trocados (os 4 mobs do Nether): o sounds.json do namespace minecraft, dentro do mod Criaturas
ASSETS_DO_JOGO = os.path.join(RAIZ, "mods", "criaturas", "src", "main", "resources", "assets", "minecraft")
ASSETS = os.path.join(RAIZ, "mods", "criaturas", "src", "main", "resources", "assets", "devilsden_criaturas")
SONS = os.path.join(ASSETS, "sounds")
PASTA_DOS_CORTES = os.path.join(SONS, "criatura")
NAMESPACE = "devilsden_criaturas"
TAXA = 44100

# ⚑ a música do trailer: recusada pelo nome e pela duração (o pedido da V6, 4.1)
NOMES_RECUSADOS = ("bonesaw", "ghostemane")
# a reserva dos sons do jogo nunca aponta estes (o pedido da V6, 4.7)
PROIBIDOS_DO_JOGO = ("warden", "sculk")
DURACAO_MAXIMA_DA_FONTE = 10.0
# os zips de onde as tomadas são lidas, na ordem (o checkout principal tem o docs/video; o worktree não)
ZIPS = [
    os.path.join(os.path.expanduser("~"), "OneDrive", "Documentos", "Claude Code", "Minecraft Devils Den", "docs", "video", "reels",
                 "trailer-03-terror", "Sons Eleven Labs - Trailer 3.zip"),
    os.path.join(RAIZ, "docs", "video", "reels", "trailer-03-terror", "Sons Eleven Labs - Trailer 3.zip"),
    os.path.join(os.path.expanduser("~"), ".devilsden-build-video", "video", "trailer-03", "sons", "Sons Eleven Labs.zip"),
]

# as camadas pela distância (PROPOSTA; o contrato com o Java: CatalogoDosSons.Camada e a atenuação de cada uma)
CAMADAS = ("perto", "medio", "longe")
ATENUACAO = {"perto": 24, "medio": 48, "longe": 96}
# o passa-baixa de cada camada (Hz e ordem; None: só o passa-alta) e o nível dela em relação à perto (dB)
FILTRO = {"perto": (None, 0), "medio": (4000.0, 2), "longe": (1200.0, 4)}
NIVEL_DA_CAMADA = {"perto": 0.0, "medio": -1.5, "longe": -3.0}
# cada classe de corte: o nível eficaz (dBFS, só o trecho com som), as rampas (s) e as durações aceitas (s)
CLASSES = {
    "voz": {"rms": -18.0, "entra": 0.008, "sai": 0.070, "min": 0.50, "max": 2.0},
    "curto": {"rms": -20.0, "entra": 0.003, "sai": 0.030, "min": 0.10, "max": 0.50},
    "surdo": {"rms": -18.0, "entra": 0.003, "sai": 0.120, "min": 0.40, "max": 1.0},
    "longa": {"rms": -20.0, "entra": 0.040, "sai": 0.250, "min": 2.0, "max": 4.0},
    # a J3 (26/11/2026): os do susto, feitos por código (o gerador abaixo)
    "impacto": {"rms": -17.0, "entra": 0.002, "sai": 0.200, "min": 0.50, "max": 1.6},
    "chiado": {"rms": -23.0, "entra": 0.120, "sai": 0.080, "min": 0.40, "max": 1.2},
}
PICO_MAXIMO = -1.0           # dBFS
SURDO_HZ = 450.0             # o baque surdo (o golpe sem efeito): o golpe no aço sem o metal
PROCURA_DO_CORTE = 0.040     # o corte procura o vale do som a até 40 ms do ponto pedido
APARA_DB = 40.0              # o silêncio das pontas: o que fica 40 dB abaixo do pico do corte


def ler_lista():
    with io.open(LISTA, encoding="utf-8") as f:
        return json.load(f)


def recusada(nome, duracao=None):
    """A fonte recusada (a música do trailer): pelo nome ou pela duração."""
    n = os.path.basename(nome).lower()
    if any(r in n for r in NOMES_RECUSADOS):
        return f"o nome '{os.path.basename(nome)}' é da música do trailer"
    if duracao is not None and duracao > DURACAO_MAXIMA_DA_FONTE:
        return f"{duracao:.1f} s passa de {DURACAO_MAXIMA_DA_FONTE:.0f} s (uma tomada de efeito tem de 0,5 a 5 s)"
    return None


def decodificar(dados):
    """Os bytes de um áudio (mp3, ogg, wav, flac) → mono, 44,1 kHz, float64 (o ffmpeg pela entrada padrão)."""
    p = subprocess.run(["ffmpeg", "-v", "error", "-i", "pipe:0", "-ac", "1", "-ar", str(TAXA), "-f", "f32le", "pipe:1"],
                       input=dados, capture_output=True, check=True)
    return np.frombuffer(p.stdout, dtype=np.float32).astype(np.float64)


def gerar(fonte):
    """A fonte FEITA POR CÓDIGO (a J3, o susto; a origem "codigo"): o "gerador" e a "semente" da fonte → as amostras (mono, 44,1 kHz).
    Só o ruído e o baque (a lição o-som-organico-nao-sai-do-codigo): o IMPACTO é um baque grave que cai de tom (o seno que desce, o corpo
    com um pouco de saturação e o estalo de ruído do ataque); o CHIADO é ruído na faixa de 1,5 a 9 kHz que sobe rápido e se desfaz, com o
    tremor da amplitude. A semente muda os tons, os tempos e a textura de cada variante."""
    r = np.random.default_rng(int(fonte["semente"]))
    g = fonte["gerador"]
    if g == "impacto":
        dur = r.uniform(1.05, 1.35)
        t = np.arange(int(dur * TAXA)) / TAXA
        f0, f1 = r.uniform(92.0, 128.0), r.uniform(41.0, 56.0)
        queda = r.uniform(0.10, 0.22)
        freq = f1 + (f0 - f1) * np.exp(-t / queda)
        fase = 2 * np.pi * np.cumsum(freq) / TAXA
        corpo = np.sin(fase) + r.uniform(0.25, 0.45) * np.sin(2 * fase + r.uniform(0, np.pi))
        env = np.exp(-t / r.uniform(0.30, 0.48)) * (1 - np.exp(-t / 0.004))
        corpo = np.tanh(r.uniform(1.4, 2.4) * corpo * env)
        ruido = filtrar(r.standard_normal(len(t)), r.uniform(500.0, 900.0), 4) * np.exp(-t / r.uniform(0.018, 0.035))
        y = corpo + r.uniform(0.35, 0.6) * ruido / (np.max(np.abs(ruido)) + 1e-9)
        return y / (np.max(np.abs(y)) + 1e-9)
    if g == "chiado":
        dur = r.uniform(0.75, 1.05)
        t = np.arange(int(dur * TAXA)) / TAXA
        y = filtrar(r.standard_normal(len(t)), r.uniform(1400.0, 1900.0), 2, "highpass")
        y = filtrar(y, r.uniform(7000.0, 9500.0), 2)
        sobe = r.uniform(0.18, 0.32)
        env = np.where(t < sobe, (t / sobe) ** 2, np.exp(-(t - sobe) / r.uniform(0.14, 0.26)))
        tremor = 1.0 + r.uniform(0.25, 0.45) * np.sin(2 * np.pi * r.uniform(17.0, 29.0) * t + r.uniform(0, np.pi))
        y = y * env * tremor
        return y / (np.max(np.abs(y)) + 1e-9)
    sys.exit(f"o gerador {g} não existe (só o impacto e o chiado: a lição o-som-organico-nao-sai-do-codigo)")


def achar_zip(pedido):
    for z in ([pedido] if pedido else []) + ZIPS:
        if z and os.path.isfile(z):
            return z
    return None


def carregar_fontes(lista, zip_pedido, pasta_fontes):
    """As fontes usadas pela lista, decodificadas: {id: amostras}. A recusada para tudo (sai com 2)."""
    usadas = {c["fonte"] for c in lista["cortes"].values()}
    caminho_zip = achar_zip(zip_pedido)
    zf = zipfile.ZipFile(caminho_zip) if caminho_zip else None
    nomes_do_zip = {os.path.basename(i.filename): i.filename for i in zf.infolist()} if zf else {}
    fontes = {}
    for fid in sorted(usadas):
        f = lista["fontes"][fid]
        motivo = recusada(f["arquivo"])
        if motivo:
            sys.exit(f"RECUSADA a fonte {fid}: {motivo}")
        if "gerador" in f:
            # a fonte feita por código (a J3): nada a ler do zip
            fontes[fid] = gerar(f)
            continue
        if pasta_fontes and os.path.isfile(os.path.join(pasta_fontes, f["arquivo"])):
            with open(os.path.join(pasta_fontes, f["arquivo"]), "rb") as h:
                dados = h.read()
        elif f["arquivo"] in nomes_do_zip:
            dados = zf.read(nomes_do_zip[f["arquivo"]])
        else:
            sys.exit(f"a fonte {fid} ({f['arquivo']}) não está no zip ({caminho_zip}) nem em --fontes")
        x = decodificar(dados)
        motivo = recusada(f["arquivo"], len(x) / TAXA)
        if motivo:
            sys.exit(f"RECUSADA a fonte {fid}: {motivo}")
        fontes[fid] = x
    return fontes, caminho_zip


def quadros_db(x, n):
    k = max(1, len(x) // n)
    y = x[:k * n].reshape(k, n) if len(x) >= n else x.reshape(1, -1)
    return 20 * np.log10(np.sqrt(np.mean(y ** 2, axis=1)) + 1e-12)


def vale(x, i):
    """O índice do vale do som (o quadro de 5 ms mais baixo) a até PROCURA_DO_CORTE de i."""
    n = int(0.005 * TAXA)
    a = max(0, i - int(PROCURA_DO_CORTE * TAXA))
    b = min(len(x), i + int(PROCURA_DO_CORTE * TAXA))
    if b - a < 2 * n:
        return i
    e = quadros_db(x[a:b], n)
    return a + int(np.argmin(e)) * n + n // 2


def aparar(y):
    """Tira das pontas o que fica APARA_DB abaixo do pico (com 10 ms de folga)."""
    n = int(0.005 * TAXA)
    e = quadros_db(y, n)
    vivos = np.where(e > np.max(e) - APARA_DB)[0]
    if len(vivos) == 0:
        return y
    a = max(0, vivos[0] * n - int(0.010 * TAXA))
    b = min(len(y), (vivos[-1] + 1) * n + int(0.010 * TAXA))
    return y[a:b]


def rampas(y, entra, sai):
    y = y.copy()
    a = min(len(y) // 2, max(1, int(entra * TAXA)))
    b = min(len(y) // 2, max(1, int(sai * TAXA)))
    y[:a] *= np.linspace(0.0, 1.0, a) ** 2
    y[-b:] *= np.linspace(1.0, 0.0, b) ** 2
    return y


def rms_ativo(y):
    """O nível eficaz só do trecho com som (os quadros de 10 ms acima do pico − 30 dB): a 'loudness' de um corte curto."""
    n = int(0.010 * TAXA)
    e = quadros_db(y, n)
    k = max(1, len(y) // n)
    q = y[:k * n].reshape(k, n) if len(y) >= n else y.reshape(1, -1)
    vivos = e > np.max(e) - 30.0
    return 10 * np.log10(np.mean(q[vivos] ** 2) + 1e-12)


def nivelar(y, alvo_db):
    """Leva o nível eficaz ao alvo, sem passar o pico de PICO_MAXIMO (o pico manda, se for preciso)."""
    g = 10 ** ((alvo_db - rms_ativo(y)) / 20)
    pico = np.max(np.abs(y)) * g
    teto = 10 ** (PICO_MAXIMO / 20)
    if pico > teto:
        g *= teto / pico
    return y * g


def filtrar(y, hz, ordem, tipo="lowpass"):
    sos = signal.butter(ordem, hz, btype=tipo, fs=TAXA, output="sos")
    return signal.sosfilt(sos, y)


def cortar(fontes, corte):
    x = fontes[corte["fonte"]]
    a = vale(x, int(round(corte["de"] * TAXA)))
    b = vale(x, int(round(corte["ate"] * TAXA)))
    y = aparar(x[a:b])
    if corte.get("contrario"):
        y = y[::-1]
    return y


def processar(fontes, corte, camada):
    """O corte pronto numa camada: o trecho, a volta ao contrário, o passa-alta, o surdo, as rampas, o filtro da camada e o nível."""
    cls = CLASSES[corte["classe"]]
    y = cortar(fontes, corte)
    y = filtrar(y, 60.0, 2, "highpass")
    if corte["classe"] == "surdo":
        y = filtrar(y, SURDO_HZ, 4)
    entra, sai = (0.060, 0.020) if corte.get("contrario") else (cls["entra"], cls["sai"])
    y = rampas(y, entra, sai)
    hz, ordem = FILTRO[camada]
    if hz:
        y = filtrar(y, hz, ordem)
        y = rampas(y, 0.002, sai)
    return nivelar(y, cls["rms"] + NIVEL_DA_CAMADA[camada])


def codificar(y, destino):
    os.makedirs(os.path.dirname(destino), exist_ok=True)
    with tempfile.TemporaryDirectory() as tmp:
        onda = os.path.join(tmp, "corte.wav")
        wavfile.write(onda, TAXA, y.astype(np.float32))
        subprocess.run(["ffmpeg", "-y", "-v", "error", "-i", onda, "-ac", "1", "-ar", str(TAXA), "-c:a", "libvorbis", "-q:a", "4",
                        "-map_metadata", "-1", "-fflags", "+bitexact", "-flags:a", "+bitexact", destino], check=True)


def usos(lista):
    """Cada (corte, camada) que algum evento usa."""
    u = set()
    for ev in lista["eventos"].values():
        for e in ev["entradas"]:
            if "corte" in e:
                for c in ev["camadas"]:
                    u.add((e["corte"], c))
    return u


def conferir_jogo(lista):
    """A reserva dos sons do jogo: só por referência ao evento, e nunca o Warden nem o sculk (a criatura não pode ler como o Warden)."""
    for nome, ev in lista["eventos"].items():
        for e in ev["entradas"]:
            if "jogo" in e and any(p in e["jogo"].lower() for p in PROIBIDOS_DO_JOGO):
                sys.exit(f"o evento {nome} aponta {e['jogo']}: o som do Warden e o do sculk não entram")


def nome_do_evento(evento, camada):
    return f"criatura.{evento}.{camada}"


def sounds_json(lista):
    out = {}
    for evento, ev in lista["eventos"].items():
        for camada in ev["camadas"]:
            entradas = []
            for e in ev["entradas"]:
                if "jogo" in e:
                    # a última reserva: o evento do jogo por referência (a atenuação é a dele; o tom multiplica)
                    d = {"name": e["jogo"], "type": "event"}
                else:
                    d = {"name": f"{NAMESPACE}:criatura/{camada}/{e['corte']}",
                         "attenuation_distance": int(ev.get("atenuacao", ATENUACAO[camada]))}
                if abs(e.get("tom", 1.0) - 1.0) > 1e-6:
                    d["pitch"] = e["tom"]
                if e.get("peso", 1) != 1:
                    d["weight"] = e["peso"]
                entradas.append(d)
            out[nome_do_evento(evento, camada)] = {"subtitle": f"subtitles.{NAMESPACE}.{evento}", "sounds": entradas}
    out.update(sons_das_novas())
    return out


def ler_json(caminho):
    with io.open(caminho, encoding="utf-8") as f:
        return json.load(f)


def cortes_eleven():
    """O que o lab/sons_eleven.py fez: {arquivo relativo à pasta sounds: o corte} (vazio sem a lista ou sem os cortes)."""
    if not (os.path.isfile(LISTA_ELEVEN) and os.path.isfile(CORTES_ELEVEN)):
        return {}
    return ler_json(CORTES_ELEVEN)["arquivos"]


def variacoes_eleven(pedido, volume=1.0):
    """As entradas de um pedido do ElevenLabs no sounds.json: uma por variação, na ordem (destino1, destino2...), o volume do evento."""
    eleven = ler_json(LISTA_ELEVEN)
    p = eleven["pedidos"][str(pedido)]
    if "pendente" in p:
        sys.exit(f"o pedido {pedido} está pendente ({p['pendente']}): nenhum evento pode apontá-lo")
    saida = []
    for k in range(1, p["variacoes"] + 1):
        d = {"name": f"{NAMESPACE}:{p['destino']}{k}"}
        if abs(volume - 1.0) > 1e-6:
            d["volume"] = volume
        saida.append(d)
    return saida


def sons_das_novas():
    """Os eventos das criaturas novas (o dragão, a gárgula, o anjo): os sons do ElevenLabs de 05/12/2026 (o "pedido"), ou o PROVISÓRIO,
    o evento do jogo por referência, sem arquivo novo (o "jogo")."""
    if not os.path.isfile(LISTA_DAS_NOVAS):
        return {}
    novas = ler_json(LISTA_DAS_NOVAS)
    out = {}
    for nome, e in novas["eventos"].items():
        if "pedido" in e:
            sons = variacoes_eleven(e["pedido"], e.get("volume", 1.0))
        else:
            sons = [{"name": e["jogo"], "type": "event"}]
        out[nome] = {"subtitle": f"subtitles.{NAMESPACE}.{nome}", "sounds": sons}
    return out


def sons_do_jogo_trocados():
    """O assets/minecraft/sounds.json do mod: os eventos do jogo que os 4 mobs do Nether retexturizados trocam pelos do ElevenLabs
    ("replace": true; a legenda do jogo, porque o replace troca também a legenda; o volume das entradas do jogo)."""
    if not os.path.isfile(LISTA_ELEVEN):
        return {}
    out = {}
    for evento, e in ler_json(LISTA_ELEVEN)["eventos"].items():
        if not evento.startswith("minecraft:"):
            sys.exit(f"o evento {evento}: só os do jogo (minecraft:) vão no sounds.json do jogo")
        out[evento.split(":", 1)[1]] = {"replace": True, "subtitle": e["legenda"],
                                        "sounds": variacoes_eleven(e["pedido"], e.get("volume", 1.0))}
    return out


def linha_de_credito(lista, cid, camada):
    c = lista["cortes"][cid]
    f = lista["fontes"][c["fonte"]]
    o = lista["origens"][f["origem"]]
    trecho = f"{c['de']:.2f} a {c['ate']:.2f} s".replace(".", ",")
    partes = [f"criatura/{camada}/{cid}.ogg", f"origem: {o['nome']}"]
    if o.get("credito"):
        partes.append(f"crédito: {o['credito']}")
    if f.get("url"):
        partes.append(f"url: {f['url']}")
    partes += [f"autor: {f.get('autor', o['autor'])}", f"licença: {o['licenca']}",
               f"data: {f['data']} (gerado), {f.get('cortado', lista['atualizado'])} (cortado)",
               f"fonte: {f['arquivo']}, {trecho}{', ao contrário' if c.get('contrario') else ''}, a camada {camada}"]
    return " | ".join(partes)


def linha_de_credito_eleven(lista, arquivo, c):
    eleven = ler_json(LISTA_ELEVEN)
    o = lista["origens"][eleven["origem"]]
    trecho = f"{c['de']:.2f} a {c['ate']:.2f} s".replace(".", ",")
    partes = [arquivo, f"origem: {o['nome']}"]
    if o.get("credito"):
        partes.append(f"crédito: {o['credito']}")
    partes += [f"autor: {o['autor']}", f"licença: {o['licenca']}",
               f"data: {c.get('gerado', eleven['data'])} (gerado no ElevenLabs Sound Effects), {c['cortado']} (cortado)",
               f"fonte: {c['fonte']}, {trecho}, o pedido {c['pedido']} do 07-sons"]
    return " | ".join(partes)


def creditos(lista, feitos):
    cab = [
        "# Os créditos dos sons do Devils Den no mod devilsden_criaturas (a criatura da noite, as 3 criaturas novas e os 4 mobs do Nether).",
        "# Uma linha por arquivo .ogg desta pasta.",
        "# Gerado por lab/sons_da_criatura.py a partir das listas lab/criaturas/sons_da_criatura.json e sons_eleven.json: não edite à mão.",
        "# Os sons do ElevenLabs saíram do plano gratuito: crédito \"elevenlabs.io\"; uso não comercial; no zip publicado, só com o sim do",
        "# dono (a Q15). Os sons do jogo usados por referência ao evento (a terra, o fogo, o passo do material do chão) não têm arquivo aqui.",
        "# arquivo | origem | crédito | autor | licença | data | fonte",
    ]
    linhas = [linha_de_credito(lista, cid, camada) for cid, camada in sorted(feitos)]
    linhas += [linha_de_credito_eleven(lista, a, c) for a, c in sorted(cortes_eleven().items())]
    return "\n".join(cab + linhas) + "\n"


def portao(lista):
    """O portão da licença (a Q15): os .ogg do mod cuja origem não tem o sim para o zip publicado."""
    ruins = []
    for cid, camada in sorted(usos(lista)):
        o = lista["fontes"][lista["cortes"][cid]["fonte"]]["origem"]
        if not lista["origens"][o].get("publica"):
            ruins.append((f"criatura/{camada}/{cid}.ogg", o))
    eleven = cortes_eleven()
    if eleven:
        o = ler_json(LISTA_ELEVEN)["origem"]
        if not lista["origens"][o].get("publica"):
            ruins += [(a, o) for a in sorted(eleven)]
    return ruins


def escrever_json(lista):
    """Os dois sounds.json (o do mod e o dos sons do jogo trocados) e o creditos.txt, a partir das listas (nenhum áudio)."""
    with io.open(os.path.join(ASSETS, "sounds.json"), "w", encoding="utf-8", newline="\n") as f:
        json.dump(sounds_json(lista), f, ensure_ascii=False, indent=2)
        f.write("\n")
    trocados = sons_do_jogo_trocados()
    if trocados:
        os.makedirs(ASSETS_DO_JOGO, exist_ok=True)
        with io.open(os.path.join(ASSETS_DO_JOGO, "sounds.json"), "w", encoding="utf-8", newline="\n") as f:
            json.dump(trocados, f, ensure_ascii=False, indent=2)
            f.write("\n")
    with io.open(os.path.join(SONS, "creditos.txt"), "w", encoding="utf-8", newline="\n") as f:
        f.write(creditos(lista, sorted(usos(lista))))


def prancha(lista, fontes, destino):
    import matplotlib
    matplotlib.use("Agg")
    import matplotlib.pyplot as plt
    cortes = sorted({cid for cid, _ in usos(lista)})
    col = 8
    lin = (len(cortes) + col - 1) // col + 1
    fig, eixos = plt.subplots(lin, col, figsize=(col * 1.9, lin * 1.25))
    for ax in eixos.flat:
        ax.axis("off")
    for k, cid in enumerate(cortes):
        ax = eixos.flat[k]
        c = lista["cortes"][cid]
        y = processar(fontes, c, "perto")
        ax.specgram(y, Fs=TAXA, NFFT=512, noverlap=384, cmap="magma", vmin=-120, vmax=-30)
        ax.set_ylim(0, 8000)
        ax.set_title(f"{cid} {len(y)/TAXA:.2f}s", fontsize=6)
        ax.axis("off")
    # a última linha: as 3 camadas de 3 cortes (o ar come o agudo)
    for k, (cid, camada) in enumerate([(a, b) for a in ("a01", "g01", "x02") for b in CAMADAS][:col]):
        ax = eixos.flat[(lin - 1) * col + k]
        y = processar(fontes, lista["cortes"][cid], camada)
        ax.specgram(y, Fs=TAXA, NFFT=512, noverlap=384, cmap="magma", vmin=-120, vmax=-30)
        ax.set_ylim(0, 8000)
        ax.set_title(f"{cid} {camada}", fontsize=6)
        ax.axis("off")
    fig.suptitle("Os sons da criatura (a V6): a camada perto de cada corte; embaixo, as 3 camadas (0 a 8 kHz)", fontsize=8)
    fig.tight_layout()
    fig.savefig(destino, dpi=72)
    plt.close(fig)


def kit(lista, fontes, pasta):
    """O kit de escuta do dono (fora do Git): cada evento numa faixa, os cortes um depois do outro com 0,7 s entre eles."""
    os.makedirs(pasta, exist_ok=True)
    pausa = np.zeros(int(0.7 * TAXA))
    leia = ["O kit de escuta dos sons da criatura (a V6, gerado por lab/sons_da_criatura.py). Ouça de fone, no volume de sempre.", ""]
    n = 0
    for evento, ev in lista["eventos"].items():
        for camada in ev["camadas"]:
            if camada != "perto" and not evento.startswith("voz.") and evento != "grito" and ev["camadas"] != ["longe"]:
                continue
            partes = []
            for e in ev["entradas"]:
                if "corte" not in e:
                    continue
                y = processar(fontes, lista["cortes"][e["corte"]], camada)
                tom = e.get("tom", 1.0)
                if abs(tom - 1.0) > 1e-6:
                    y = signal.resample(y, int(len(y) / tom))
                partes += [y, pausa]
            n += 1
            nome = f"{n:02d}_{evento.replace('.', '_')}_{camada}.ogg"
            codificar(np.concatenate(partes), os.path.join(pasta, nome))
            leia.append(f"{nome}: o evento criatura.{evento}, a camada {camada}, {len(ev['entradas'])} pedaços")
    leia += ["", "No jogo cada criatura ainda muda o tom (0,75 a 1,25) e usa só o subconjunto dela da faixa.",
             "As camadas: perto (< 16 blocos), médio (16 a 32), longe (32 a 96)."]
    with io.open(os.path.join(pasta, "LEIA.txt"), "w", encoding="utf-8") as f:
        f.write("\n".join(leia) + "\n")
    return n


def main():
    args = sys.argv[1:]

    def valor(op):
        return args[args.index(op) + 1] if op in args else None

    lista = ler_lista()
    conferir_jogo(lista)
    if "--portao" in args:
        ruins = portao(lista)
        if ruins:
            origens = sorted({o for _, o in ruins})
            print(f"PORTÃO FECHADO: {len(ruins)} .ogg de origem sem o sim do dono para o zip publicado ({', '.join(origens)}; a Q15).")
            print("  Ou o dono diz sim (a origem com \"publica\": true na lista), ou a reserva entra (a lista aponta as fontes CC0 ou os")
            print("  eventos do jogo) e o script roda de novo. Os primeiros:", ", ".join(r for r, _ in ruins[:5]))
            sys.exit(1)
        print("portão aberto: todo .ogg do mod tem origem publicável")
        return
    if "--so-json" in args:
        escrever_json(lista)
        print(f"os sounds.json e o creditos.txt reescritos ({len(cortes_eleven())} .ogg do ElevenLabs nos créditos)")
        return
    fontes, caminho_zip = carregar_fontes(lista, valor("--zip"), valor("--fontes"))
    print(f"as fontes: {len(fontes)} (o zip: {caminho_zip})")
    feitos = sorted(usos(lista))
    if os.path.isdir(PASTA_DOS_CORTES):
        shutil.rmtree(PASTA_DOS_CORTES)
    tabela = []
    for cid, camada in feitos:
        corte = lista["cortes"][cid]
        y = processar(fontes, corte, camada)
        cls = CLASSES[corte["classe"]]
        dur = len(y) / TAXA
        if not (cls["min"] <= dur <= cls["max"]):
            sys.exit(f"o corte {cid} ({camada}) tem {dur:.2f} s, fora de {cls['min']} a {cls['max']} s da classe {corte['classe']}")
        codificar(y, os.path.join(PASTA_DOS_CORTES, camada, f"{cid}.ogg"))
        tabela.append((cid, camada, dur, rms_ativo(y), 20 * np.log10(np.max(np.abs(y)) + 1e-12)))
    escrever_json(lista)
    durs = [t[2] for t in tabela]
    print(f"{len(tabela)} .ogg em {len({t[0] for t in tabela})} cortes e {len(lista['eventos'])} eventos; de {min(durs):.2f} a "
          f"{max(durs):.2f} s; o nível eficaz de {min(t[3] for t in tabela):.1f} a {max(t[3] for t in tabela):.1f} dBFS; o pico máximo "
          f"{max(t[4] for t in tabela):.1f} dBFS")
    for cid, camada, dur, r, p in tabela:
        if camada == "perto":
            print(f"  {cid:4s} {dur:5.2f} s  {r:6.1f} dB  pico {p:5.1f}")
    if valor("--prancha"):
        prancha(lista, fontes, valor("--prancha"))
        print("a prancha:", valor("--prancha"))
    if valor("--kit"):
        print(f"o kit: {kit(lista, fontes, valor('--kit'))} faixas em {valor('--kit')}")
    ruins = portao(lista)
    print(f"o portão (a Q15): {'FECHADO' if ruins else 'aberto'}: {len(ruins)} .ogg de origem sem o sim do dono para o zip publicado")


if __name__ == "__main__":
    main()
