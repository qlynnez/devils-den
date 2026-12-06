# -*- coding: utf-8 -*-
"""OS SONS DO ELEVENLABS DE 05/12/2026: as variações que o dono gerou (os pedidos 1 a 31 do 07-sons) viram os .ogg do mod Criaturas.

*** O QUE FAZ ***

O dono gerou no ElevenLabs Sound Effects os prompts do docs/design/estudos/topo-do-nether/07-sons-das-criaturas-do-nether.md e mandou
um zip com uma pasta por criatura (Piglin, Ghast, Hoglin, Wither Skeleton, Dragão, Gárgula, Anjo) e 4 variações MP3 por pedido (o nome
é o começo do prompt, 20 letras, o "#n" da variação e o carimbo de tempo da geração). A lista lab/criaturas/sons_eleven.json diz, para
cada pedido, de onde vêm as variações (a pasta, o começo do nome e, quando o mesmo começo serve a dois pedidos, o tamanho em bytes, que
segue a duração pedida, ou o carimbo, que segue a ordem dos pedidos) e para onde vão (o destino, dentro de
assets/devilsden_criaturas/sounds/, com o número da variação: destino1.ogg, destino2.ogg...).

Cada variação: o MP3 decodificado em MONO, 44,1 kHz (o som com posição no mundo tem de ser mono); o passa-alta de 30 Hz (só o ruído
de baixo); o silêncio das pontas cortado (o que fica 40 dB abaixo do pico, com 10 ms de folga, o mesmo do sons_da_criatura.py); as
rampas (3 ms na entrada; na saída 10% da duração, de 30 a 250 ms); o nível nivelado DE LEVE entre as variações do mesmo pedido (cada
uma vai em direção à mediana do nível eficaz delas, no máximo 6 dB para cima ou para baixo, e o pico nunca passa de -1 dBFS: nada
distorce); o piso: o pedido cuja mediana fica abaixo de -30 dBFS sobe inteiro, com o mesmo ganho em todas as variações, até -30 dBFS ou
até o pico de uma delas chegar a -1 dBFS (algumas tomadas vieram baixas demais para o jogo: o golpe do anjo a -48 dBFS); o OGG Vorbis q4, bit a bit igual a cada rodada. Cópias idênticas (o mesmo hash) entram uma vez só.

O pedido 31 (a morte do anjo) não veio no zip: o dono o gerou em 06/12/2026, e a lista o marca com a "data" própria (a do corte e a
dos créditos); as fontes dele vão na pasta Anjo, junto das do zip (a PASTA de --fontes tem as duas).

*** COMO RODAR ***

    python -I lab/sons_eleven.py --fontes PASTA     PASTA: o zip do dono extraído (só lida; nada da fonte vai para o repositório)

Escreve os .ogg, o lab/criaturas/sons_eleven_cortes.json (o que saiu de cada corte: a fonte, o trecho, o ganho, a duração, o nível)
e chama o lab/sons_da_criatura.py para reescrever os dois sounds.json e o creditos.txt. Depois: python lab/sons_da_criatura.py --portao.
"""
import hashlib
import io
import json
import os
import re
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import sons_da_criatura as sdc  # noqa: E402

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

NOME = re.compile(r"^(?P<prefixo>.{20})_#(?P<n>\d+)-(?P<carimbo>\d+)(?P<copia> \(\d+\))?\.mp3$")
PASSA_ALTA_HZ = 30.0
NIVELA_MAXIMO_DB = 6.0
# o piso do nível eficaz de um pedido (a mediana das variações): abaixo disso, o pedido inteiro sobe junto (o anjo.golpe veio a -48 dBFS)
PISO_DB = -30.0
ENTRADA = 0.003
SAIDA_MINIMA, SAIDA_MAXIMA = 0.030, 0.250


def escolher(pasta, p):
    """As variações de um pedido: os MP3 da pasta com o começo do nome (e o tamanho ou o carimbo), sem cópias, na ordem do carimbo e do #n."""
    achados = []
    for nome in sorted(os.listdir(os.path.join(pasta, p["pasta"]))):
        m = NOME.match(nome)
        if not m or m.group("prefixo") != p["prefixo"]:
            continue
        caminho = os.path.join(pasta, p["pasta"], nome)
        if "bytes" in p and os.path.getsize(caminho) != p["bytes"]:
            continue
        if "carimbo" in p and not m.group("carimbo").startswith(p["carimbo"]):
            continue
        achados.append((int(m.group("carimbo")), int(m.group("n")), bool(m.group("copia")), nome, caminho))
    achados.sort()
    vistos, saida, copias = set(), [], []
    for _, _, _, nome, caminho in achados:
        with open(caminho, "rb") as f:
            dados = f.read()
        h = hashlib.sha256(dados).hexdigest()
        if h in vistos:
            copias.append(nome)
            continue
        vistos.add(h)
        saida.append((nome, dados, h))
    if len(saida) != p["variacoes"]:
        sys.exit(f"o pedido de {p['destino']}: {len(saida)} variações distintas, a lista pede {p['variacoes']}: "
                 + ", ".join(n for n, _, _ in saida))
    return saida, copias


def aparar(y):
    """O silêncio das pontas: o mesmo corte do sons_da_criatura.py; devolve também o trecho (s) que ficou."""
    n = int(0.005 * sdc.TAXA)
    e = sdc.quadros_db(y, n)
    vivos = np.where(e > np.max(e) - sdc.APARA_DB)[0]
    a = max(0, vivos[0] * n - int(0.010 * sdc.TAXA))
    b = min(len(y), (vivos[-1] + 1) * n + int(0.010 * sdc.TAXA))
    return y[a:b], a / sdc.TAXA, b / sdc.TAXA


def preparar(dados):
    x = sdc.decodificar(dados)
    y = sdc.filtrar(x, PASSA_ALTA_HZ, 2, "highpass")
    y, de, ate = aparar(y)
    sai = min(SAIDA_MAXIMA, max(SAIDA_MINIMA, 0.10 * len(y) / sdc.TAXA))
    return sdc.rampas(y, ENTRADA, sai), len(x) / sdc.TAXA, de, ate


def pico_db(y):
    return 20 * np.log10(np.max(np.abs(y)) + 1e-12)


def main():
    args = sys.argv[1:]
    if "--fontes" not in args:
        sys.exit(__doc__)
    pasta = args[args.index("--fontes") + 1]
    lista = sdc.ler_lista()
    eleven = sdc.ler_json(sdc.LISTA_ELEVEN)
    sdc.conferir_jogo(lista)
    hoje = eleven["atualizado"]
    arquivos, hashes, tabela = {}, {}, []
    for num, p in sorted(eleven["pedidos"].items(), key=lambda kv: int(kv[0])):
        if "pendente" in p:
            print(f"  pedido {num:>2}: PENDENTE ({p['pendente']})")
            continue
        variacoes, copias = escolher(pasta, p)
        prontos = []
        for nome, dados, h in variacoes:
            if h in hashes:
                sys.exit(f"{nome} (o pedido {num}) é a mesma gravação de {hashes[h]}")
            hashes[h] = f"{nome} (o pedido {num})"
            y, dur_fonte, de, ate = preparar(dados)
            prontos.append((nome, y, dur_fonte, de, ate, h))
        niveis = [sdc.rms_ativo(y) for _, y, _, _, _, _ in prontos]
        alvo = float(np.median(niveis))
        ganhos = []
        for (nome, y, _, _, _, _), nivel in zip(prontos, niveis):
            ganho = float(np.clip(alvo - nivel, -NIVELA_MAXIMO_DB, NIVELA_MAXIMO_DB))
            ganhos.append(min(ganho, sdc.PICO_MAXIMO - pico_db(y)))
        # o piso: o pedido inteiro abaixo de PISO_DB sobe junto (o mesmo ganho em todas), até o piso ou até o pico de uma chegar a -1 dBFS
        depois = [n + g for n, g in zip(niveis, ganhos)]
        folga = min(sdc.PICO_MAXIMO - (pico_db(y) + g) for (_, y, _, _, _, _), g in zip(prontos, ganhos))
        piso = max(0.0, min(PISO_DB - float(np.median(depois)), folga))
        for k, ((nome, y, dur_fonte, de, ate, h), ganho) in enumerate(zip(prontos, ganhos), start=1):
            ganho += piso
            z = y * 10 ** (ganho / 20)
            rel = f"{p['destino']}{k}.ogg"
            sdc.codificar(z, os.path.join(sdc.SONS, *rel.split("/")))
            dur = len(z) / sdc.TAXA
            arquivos[rel] = {"pedido": int(num), "fonte": f"{p['pasta']}/{nome}", "sha256_da_fonte": h,
                             "duracao_da_fonte": round(dur_fonte, 3), "de": round(de, 3), "ate": round(ate, 3),
                             "duracao": round(dur, 3), "ganho_db": round(ganho, 2), "piso_db": round(piso, 2), "nivel_db": round(sdc.rms_ativo(z), 1),
                             "pico_db": round(pico_db(z), 1), "cortado": p.get("data", hoje)}
            if "data" in p:
                # o pedido gerado depois do zip (o 31, a morte do anjo, em 06/12/2026): a data própria, nos créditos
                arquivos[rel]["gerado"] = p["data"]
            tabela.append((num, rel, dur_fonte, dur, sdc.rms_ativo(z), pico_db(z), ganho))
        if copias:
            print(f"  pedido {num:>2}: as cópias idênticas descartadas: {', '.join(copias)}")
    with io.open(sdc.CORTES_ELEVEN, "w", encoding="utf-8", newline="\n") as f:
        json.dump({"leia": "GERADO por lab/sons_eleven.py (não edite à mão): o que saiu de cada corte dos sons do ElevenLabs de "
                           "05/12/2026 (a fonte no zip do dono, o trecho que ficou depois do silêncio cortado, o ganho do nivelamento, "
                           "a duração, o nível eficaz e o pico do .ogg). O lab/sons_da_criatura.py lê isto para o creditos.txt e o portão.",
                   "arquivos": dict(sorted(arquivos.items()))}, f, ensure_ascii=False, indent=2)
        f.write("\n")
    sdc.escrever_json(lista)
    for num, rel, df, d, r, pk, g in tabela:
        print(f"  {num:>2} {rel:32s} {df:4.2f} -> {d:4.2f} s  {r:6.1f} dB  pico {pk:5.1f}  ganho {g:+6.2f}")
    durs = [t[3] for t in tabela]
    print(f"{len(tabela)} .ogg de {len({t[0] for t in tabela})} pedidos; de {min(durs):.2f} a {max(durs):.2f} s "
          f"(as fontes: {sum(t[2] for t in tabela):.1f} s, os cortes: {sum(durs):.1f} s)")


if __name__ == "__main__":
    main()
