# -*- coding: utf-8 -*-
"""A NOITE DOS MOBS DO NETHER, EM NUMEROS (o Topo do Nether, etapa 4, 02/12/2026).

Le a serie de noite.json que o `/dd nether noite estado RAIO NOME` grava (saida/NOME/noite.json) e escreve um resumo:
por arquivo (na ordem do relogio), os marcados, os abrigados, os a ceu aberto (e fora os SEM_ABRIGO), os estados; e no fim,
juntando todos, o histograma do tempo ate abrigar (em segundos, de 5 em 5) e o da luz do ceu dos abrigos, as velocidades medidas
(o vel_bps dos que estavam FUGINDO, por tipo) e as contagens da noite (os descartados, os soltos, as presas, os mortos).

    python lab/mede_noite_nether.py <pasta saida> <prefixo>      ex.: ... C:/Users/pedro/.devilsden-build-topo-e4/run/saida e4_pan_

Escreve <pasta saida>/<prefixo>resumo.json e mostra o mesmo na tela.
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


def main():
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
    saida = os.path.join(pasta, prefixo + "resumo.json")
    with open(saida, "w", encoding="utf-8") as h:
        json.dump(resumo, h, ensure_ascii=False, indent=1)
    print(json.dumps(resumo, ensure_ascii=False, indent=1))
    print("gravado:", saida)
    return 0


if __name__ == "__main__":
    sys.exit(main())
