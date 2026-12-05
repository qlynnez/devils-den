# -*- coding: utf-8 -*-
"""A NOITE DOS MOBS DO NETHER, EM NUMEROS (o Topo do Nether, etapa 4, 02/12/2026).

Le a serie de noite.json que o `/dd nether noite estado RAIO NOME` grava (saida/NOME/noite.json) e escreve um resumo:
por arquivo (na ordem do relogio), os marcados, os abrigados, os a ceu aberto (e fora os SEM_ABRIGO), os estados; e no fim,
juntando todos, o histograma do tempo ate abrigar (em segundos, de 5 em 5) e o da luz do ceu dos abrigos, as velocidades medidas
(o vel_bps dos que estavam FUGINDO, por tipo) e as contagens da noite (os descartados, os soltos, as presas, os mortos).

    python lab/mede_noite_nether.py <pasta saida> <prefixo>      ex.: ... C:/Users/pedro/.devilsden-build-topo-e4/run/saida e4_pan_

Escreve <pasta saida>/<prefixo>resumo.json e mostra o mesmo na tela.

A COORTE (a revisao de 03/12/2026; os criticos: a regua misturava denominadores): quando o noite.json tem o uuid de cada mob, os piglins a
ate 64 blocos no 1o arquivo com o relogio em 12.000 ou mais sao a coorte, e cada arquivo seguinte conta pela coorte (o denominador fixo):
os abrigados, os fora do abrigo pelo ESTADO (nem ABRIGADO nem SEM_ABRIGO), os SEM_ABRIGO, os ausentes (com o destino: o motivo e a causa
dos removidos, ou "fora do raio"). Os que ja estavam cobertos no crepusculo (o abrigo a ate 2 blocos de onde estavam em 12.000) se separam
dos que correram. Os parados: o mesmo lugar (a ate 0,5 bloco) por 20 s ou mais fora do ABRIGADO. O ghast: a altura de cada arquivo.

A RARIDADE DO DRAGAO (a frente novo-dragao, 04/12/2026; a especificacao 08, 9.6): com `--raridade`, le a serie de nether.json que o
`/dd nether contagem RAIO NOME` grava (o roteiro novo-dragao-raridade: NOME = <prefixo><ponto>_<NN>) e conta, por ponto e no total, os
vivos de cada tipo (o por_tipo: o dragao e' o devilsden_criaturas:dragao_deformado) e a razao media de dragoes / media de ghasts. A regua
(PROPOSTA) e' de 0,25 a 0,45.

    python lab/mede_noite_nether.py --raridade <pasta saida> <prefixo>   ex.: ... C:/Users/pedro/.devilsden-build-novo-dragao/run/saida nova_dragao_rar_

Escreve <pasta saida>/<prefixo>raridade.json.
"""
import glob
import json
import os
import statistics
import sys

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:  # noqa: BLE001
    pass


DRAGAO = "devilsden_criaturas:dragao_deformado"
GHAST = "minecraft:ghast"
REGUA_DA_RARIDADE = (0.25, 0.45)


def raridade(pasta, prefixo):
    """A raridade do dragao: a media dos vivos por tipo, por ponto e no total, e a razao dragoes / ghasts."""
    leituras = []
    for d in sorted(glob.glob(os.path.join(pasta, prefixo + "*"))):
        f = os.path.join(d, "nether.json")
        if os.path.isfile(f):
            with open(f, encoding="utf-8") as h:
                o = json.load(h)
            nome = os.path.basename(d)[len(prefixo):]
            ponto = nome.rsplit("_", 1)[0] if "_" in nome else nome
            leituras.append((ponto, o.get("por_tipo", {}), o.get("marcados_por_tipo", {})))
    if not leituras:
        print("nenhum nether.json em", pasta, "com o prefixo", prefixo)
        return None
    pontos = {}
    for ponto, por_tipo, marcados in leituras:
        p = pontos.setdefault(ponto, {"leituras": 0, "dragoes": [], "ghasts": [], "dragoes_marcados": []})
        p["leituras"] += 1
        p["dragoes"].append(por_tipo.get(DRAGAO, 0))
        p["ghasts"].append(por_tipo.get(GHAST, 0))
        p["dragoes_marcados"].append(marcados.get(DRAGAO, 0))

    def media(v):
        return round(sum(v) / len(v), 3) if v else 0.0

    def razao(d, g):
        return round(d / g, 3) if g else None

    por_ponto = {}
    td, tg = [], []
    for ponto, p in pontos.items():
        md, mg = media(p["dragoes"]), media(p["ghasts"])
        por_ponto[ponto] = {"leituras": p["leituras"], "media_dragoes": md, "media_ghasts": mg, "razao": razao(md, mg),
                            "max_dragoes": max(p["dragoes"]), "media_dragoes_marcados": media(p["dragoes_marcados"])}
        td += p["dragoes"]
        tg += p["ghasts"]
    md, mg = media(td), media(tg)
    r = razao(md, mg)
    resumo = {"prefixo": prefixo, "leituras": len(leituras), "por_ponto": por_ponto, "media_dragoes": md, "media_ghasts": mg, "razao": r,
              "regua_proposta": list(REGUA_DA_RARIDADE),
              "passa": r is not None and REGUA_DA_RARIDADE[0] <= r <= REGUA_DA_RARIDADE[1]}
    saida = os.path.join(pasta, prefixo + "raridade.json")
    with open(saida, "w", encoding="utf-8") as h:
        json.dump(resumo, h, ensure_ascii=False, indent=1)
    print(json.dumps(resumo, ensure_ascii=False, indent=1))
    print("gravado:", saida)
    return resumo


def main():
    if len(sys.argv) >= 4 and sys.argv[1] == "--raridade":
        return 0 if raridade(sys.argv[2], sys.argv[3]) is not None else 1
    if len(sys.argv) < 3:
        print(__doc__)
        return 2
    pasta, prefixo = sys.argv[1], sys.argv[2]
    arquivos = []
    for d in glob.glob(os.path.join(pasta, prefixo + "*")):
        f = os.path.join(d, "noite.json")
        if os.path.isfile(f):
            with open(f, encoding="utf-8") as h:
                arquivos.append((os.path.basename(d), json.load(h)))
    if not arquivos:
        print("nenhum noite.json em", pasta, "com o prefixo", prefixo)
        return 1
    arquivos.sort(key=lambda a: a[1].get("tique", 0))
    serie = []
    tempos = {}
    ceus = {}
    vel = {}
    for nome, o in arquivos:
        r = o.get("resumo", {})
        serie.append({
            "nome": nome, "relogio": o.get("relogio"), "total": r.get("total"), "abrigados": r.get("abrigados"),
            "ate_64": r.get("ate_64"), "abrigados_ate_64": r.get("abrigados_ate_64"),
            "a_ceu_aberto": r.get("a_ceu_aberto"), "a_ceu_aberto_fora_sem_abrigo": r.get("a_ceu_aberto_fora_sem_abrigo"),
            "por_estado": r.get("por_estado"), "mediana_ate_abrigar_s": r.get("ate_abrigar_mediana_s"),
        })
        for m in o.get("mobs", []):
            if "ate_abrigar_s" in m and "abrigo" in m:
                a = m["abrigo"]
                tempos[(m["tipo"], a["x"], a["y"], a["z"])] = m["ate_abrigar_s"]
                ceus[(m["tipo"], a["x"], a["y"], a["z"])] = a.get("ceu", -1)
            if m.get("estado") == "FUGINDO" and m.get("vel_bps", 0) > 0.5:
                vel.setdefault(m["tipo"], []).append(m["vel_bps"])
    hist = {}
    for s in tempos.values():
        k = int(s // 5) * 5
        hist["%d-%d s" % (k, k + 5)] = hist.get("%d-%d s" % (k, k + 5), 0) + 1
    hceu = {}
    for c in ceus.values():
        hceu[str(c)] = hceu.get(str(c), 0) + 1
    ult = arquivos[-1][1].get("resumo", {})
    t = sorted(tempos.values())
    resumo = {
        "serie": serie,
        "abrigaram": len(t),
        "ate_abrigar_mediana_s": statistics.median(t) if t else None,
        "ate_abrigar_p90_s": t[min(len(t) - 1, int(0.9 * (len(t) - 1) + 0.5))] if t else None,
        "histograma_ate_abrigar": dict(sorted(hist.items(), key=lambda kv: int(kv[0].split("-")[0]))),
        "histograma_ceu_dos_abrigos": dict(sorted(hceu.items(), key=lambda kv: int(kv[0]))),
        "velocidade_fugindo_bps": {k: {"n": len(v), "mediana": statistics.median(v), "max": max(v)} for k, v in vel.items()},
        "no_fim": {k: ult.get(k) for k in ("descartados", "soltos_no_chao", "presas_escolhidas", "mortos_por_pesadelo", "mortos_abrigados")},
    }
    coorte = medir_coorte(arquivos)
    if coorte:
        resumo["coorte"] = coorte
    saida = os.path.join(pasta, prefixo + "resumo.json")
    with open(saida, "w", encoding="utf-8") as h:
        json.dump(resumo, h, ensure_ascii=False, indent=1)
    print(json.dumps(resumo, ensure_ascii=False, indent=1))
    print("gravado:", saida)
    return 0


def medir_coorte(arquivos):
    """A coorte pelo UUID (vazia se os arquivos nao tem o uuid)."""
    inicio = None
    for _, o in arquivos:
        if o.get("relogio", 0) >= 12000 and o.get("mobs") and "uuid" in o["mobs"][0]:
            inicio = o
            break
    if inicio is None:
        return None
    base = {m["uuid"]: m for m in inicio["mobs"] if m["tipo"] == "piglin" and m["dist"] <= 64.0}
    n = len(base)
    removidos = {}
    for _, o in arquivos:
        for r in o.get("removidos", []):
            removidos[r["uuid"]] = r
    pos = {}
    serie = []
    finais = {}
    for nome, o in arquivos:
        if o.get("relogio", 0) < 12000:
            continue
        agora = {m["uuid"]: m for m in o.get("mobs", [])}
        abr = fora = sem = aus = 0
        for u in base:
            m = agora.get(u)
            if m is None:
                aus += 1
                continue
            finais[u] = m
            if m.get("abrigado"):
                abr += 1
            elif m["estado"] == "SEM_ABRIGO":
                sem += 1
            else:
                fora += 1
        for m in o.get("mobs", []):
            if m["estado"] != "ABRIGADO" or not m.get("abrigado"):
                pos.setdefault(m["uuid"], []).append((o["tique"], m["x"], m["y"], m["z"], m["estado"]))
            else:
                pos.setdefault(m["uuid"], []).append(None)
        serie.append({"nome": nome, "relogio": o.get("relogio"), "coorte": n, "abrigados": abr,
                      "abrigados_pct": round(100.0 * abr / n, 1) if n else None, "fora_do_abrigo_pelo_estado": fora,
                      "sem_abrigo": sem, "ausentes": aus})
    destinos = {}
    for u in base:
        if u in removidos:
            r = removidos[u]
            k = r["motivo"] + (":" + r["causa"] if r["causa"] else "")
        elif u in finais:
            continue
        else:
            k = "fora do raio ou sem leitura"
        destinos[k] = destinos.get(k, 0) + 1
    ja_cobertos = correram = 0
    for u, m0 in base.items():
        m = finais.get(u)
        if m and m.get("abrigado") and "abrigo" in m:
            a = m["abrigo"]
            d = ((m0["x"] - (a["x"] + 0.5)) ** 2 + (m0["z"] - (a["z"] + 0.5)) ** 2) ** 0.5
            if d <= 2.0:
                ja_cobertos += 1
            else:
                correram += 1
    parados = []
    for u, lista in pos.items():
        corrida = []
        for p in lista + [None]:
            if p is not None and corrida and abs(p[1] - corrida[0][1]) <= 0.5 and abs(p[3] - corrida[0][3]) <= 0.5 and abs(p[2] - corrida[0][2]) <= 0.5:
                corrida.append(p)
                continue
            if len(corrida) >= 2 and corrida[-1][0] - corrida[0][0] >= 400:
                parados.append({"uuid": u[:8], "x": corrida[0][1], "y": corrida[0][2], "z": corrida[0][3],
                                "segundos": (corrida[-1][0] - corrida[0][0]) / 20.0, "estados": sorted({c[4] for c in corrida})})
            corrida = [p] if p is not None else []
    ghast = []
    for nome, o in arquivos:
        for m in o.get("mobs", []):
            if m["tipo"] == "ghast":
                ghast.append({"relogio": o.get("relogio"), "uuid": m.get("uuid", "")[:8], "estado": m["estado"], "x": m["x"], "y": m["y"],
                              "z": m["z"]})
    return {"n": n, "serie": serie, "destino_dos_ausentes_no_fim": destinos, "abrigados_no_fim_ja_cobertos_em_12000": ja_cobertos,
            "abrigados_no_fim_que_correram": correram, "parados_20s_ou_mais_fora_do_abrigo": parados, "ghast": ghast}


if __name__ == "__main__":
    sys.exit(main())
