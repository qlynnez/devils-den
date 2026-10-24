# -*- coding: utf-8 -*-
"""A FILA DE RENDER do Trailer 3 (23/10/2026, o lote 5a da produção; o roteiro: docs/video/trailer-03-fora-das-cidades.md, as seções 8
e 9; o diário: C:\\Users\\pedro\\.devilsden-build-video\\video\\trailer-03\\producao.md; o molde: lab/video/fila_render_t2.py).

    python lab/video/fila_render_t3.py previa [CENA ...]   # NÃO renderiza: lê os .blend, lista as faixas e soma as horas pelos tempos medidos
                                                           # (quadros\\previa.txt; sem CENA, também o resumo por locação e por motor em
                                                           # quadros\\previa_total.txt: o lote 5c)
    python lab/video/fila_render_t3.py medir [PLANO ...]   # UM quadro final de cada plano (1080 x 1920, as amostras finais) e o tempo dele
                                                           # (um Blender por quadro, com a máquina parada: o lote 5b); os quadros dos
                                                           # planos 1 a 25 em conferencia\\qa_1a25\\, os da fuga em conferencia\\qa_26a36\\
    python lab/video/fila_render_t3.py folha               # a folha conferencia\\qa_1a25.png com os quadros medidos, reduzidos
    python lab/video/fila_render_t3.py folha fuga          # (5c) a dos planos 26 a 36: conferencia\\qa_26a36.png
    python lab/video/fila_render_t3.py folha trailer       # (5c) o trailer inteiro (1 a 36) para o dono: conferencia\\qa_trailer3.png
    python lab/video/fila_render_t3.py harmonia            # o brilho de cada quadro medido contra a regra (trailer03.HARMONIA)
    python lab/video/fila_render_t3.py rodar [CENA ...]    # O RENDER: dias de máquina, só quando o dono pedir; retoma de onde parou

AS CENAS são os .blend de <trailer-03>\\blend\\ (a lista CENAS, na ordem do trailer; as da fuga entram quando existirem). Cada uma guarda os
planos (sc["dd_planos"]: {plano: [primeiro, último]}), o motor de cada plano (sc["dd_motor"]: "eevee" ou "cycles") e os quadros pretos
(sc["dd_pretos"]: {plano: [primeiro, último]}: a fila PULA, o preto é da pós). A fila junta os quadros de cada cena em FAIXAS contínuas do
mesmo motor, sem os pretos, e roda um Blender por faixa: o EEVEE no máximo (128 amostras, o volume em células de 2) e o Cycles pelo
PROCESSADOR nos planos 22 a 25 (⚑ nunca pela placa: a HIP da 680M derruba o Blender). O motor de cada faixa vem da função motor() da
própria cena quando ela tem uma (a fogueira) ou da comum (lab/video/trailer03.py). Primeiro todas as faixas do EEVEE (o trailer quase
inteiro), depois as do Cycles (a fogueira).

Os quadros saem em <trailer-03>\\quadros\\<cena>\\f_NNNN.png (o caminho que a montagem de cada cena gravou). RETOMA: cada faixa roda com
use_overwrite = False e use_placeholder = True; a fila apaga antes as reservas vazias (os PNG de 0 byte de um render interrompido) e cada
Blender pula o que já existe. O andamento fica em <trailer-03>\\quadros\\andamento.txt (e os erros em quadros\\erro_<cena>_<faixa>.log).
⚠ Se uma cena for REMONTADA depois de renderizada, apague a pasta dela em quadros\\ (os quadros velhos seriam pulados).

OS TEMPOS da prévia vêm do `medir` (<trailer-03>\\medida\\tempos_t3.json): por plano, os segundos de UM quadro em resolução cheia (depois
de um aquecimento a 10 % que compila os shaders do EEVEE e não entra na conta do quadro); por cena, a carga do .blend e o aquecimento,
que a faixa paga uma vez. O plano sem medida usa o tempo do plano PARECIDO (a mesma locação e o mesmo olhar), ou a média do motor.
"""
import json
import os
import subprocess
import sys
import time

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)
import trailer03 as T  # noqa: E402

PASTA = T.PASTA
BLENDS = os.path.join(PASTA, "blend")
QUADROS = os.path.join(PASTA, "quadros")
MEDIDA = os.path.join(PASTA, "medida")
TEMPOS_JSON = os.path.join(MEDIDA, "tempos_t3.json")
TEMPOS_TXT = os.path.join(MEDIDA, "tempos_t3.txt")
QA = os.path.join(PASTA, "conferencia", "qa_1a25")
FOLHA = os.path.join(PASTA, "conferencia", "qa_1a25.png")

# as cenas, na ordem do trailer (o nome do .blend sem a extensão)
CENAS = ["intro_p01_linha", "intro_p02_aterro", "intro_p03_mineradora", "intro_p04_aviao", "aeroporto", "presidio", "base", "posto",
         "ferrovia", "industria", "fogueira", "fuga_predio", "fuga_ermo"]
# a cena com o motor próprio (o módulo dela tem motor(sc, tipo, por_cento, amostras)): a fogueira guarda o filtro do brilho do Cycles
MOTOR_PROPRIO = {"fogueira": "trailer03_fogueira"}
# o quadro medido de cada plano (o momento mais importante dele); os planos com duas câmeras (o corte na batida) medem as duas.
# (5b) o 16a mede a PEGA do fusível (590: no 598 o fusível já saiu do núcleo do feixe) e o 18a a lata parada na luz (702: no 694 ela
# ainda sobe, mole do borrão)
MEDIR = {1: [24], 2: [70], 3: [112], 4: [151], 5: [192], 6: [233], 7: [275], 8: [309], 9: [357], 10: [371], 11: [384], 12: [411, 437],
         13: [472], 14: [489, 507], 15: [535], 16: [590, 625], 17: [660], 18: [702, 716], 19: [803], 20: [885], 21: [975], 22: [1040],
         23: [1150], 24: [1185], 25: [1215],
         # (o lote 5c) a fuga: o momento de cada plano (o 31 é preto: a fila pula; o 35 mede a VN, 29 dos 37 quadros que renderizam)
         26: [1269], 27: [1338], 28: [1397], 29: [1430], 30: [1476], 32: [1560], 33: [1596], 34: [1640], 35: [1698], 36: [1716]}
# o plano sem medida usa o tempo do parecido: a mesma torre com a lanterna (20, 21), a VN (10, 13), a linha (1)
PARECIDO = {26: 21, 27: 20, 28: 20, 29: 13, 30: 20, 31: 20, 32: 20, 33: 13, 34: 20, 35: 1, 36: 10}
VN = (10, 13, 15, 17, 29, 33, 35, 36)
# (o lote 5c) os quadros medidos ficam em duas pastas: os planos 1 a 25 e a fuga
QA_FUGA = os.path.join(PASTA, "conferencia", "qa_26a36")
FOLHA_FUGA = os.path.join(PASTA, "conferencia", "qa_26a36.png")
FOLHA_TRAILER = os.path.join(PASTA, "conferencia", "qa_trailer3.png")
# a locação de cada cena (para a conta do render por locação)
LOCACAO = {"intro_p01_linha": "a linha de alta tensão (1)", "intro_p02_aterro": "o aterro (2)",
           "intro_p03_mineradora": "a mineradora (3)", "intro_p04_aviao": "o avião caído (4)", "aeroporto": "o aeroporto (5, 14, 15)",
           "presidio": "o presídio (6, 19)", "base": "a base militar (7, 18)", "posto": "o posto (8 a 11)",
           "ferrovia": "a ferrovia (12, 13)", "industria": "a indústria (16, 17)", "fogueira": "o prédio: a fogueira (20 a 25)",
           "fuga_predio": "o prédio: a fuga (26 a 34)", "fuga_ermo": "o ermo da linha: a fuga (35, 36)"}


def blend_de(cena):
    return os.path.join(BLENDS, cena + ".blend")


# ======================================================================================== dentro do Blender
def aplicar_motor(sc, tipo, cena, por_cento=100, amostras=None):
    """As opções finais do motor (o da cena, se ela tiver um; senão o comum)."""
    mod = MOTOR_PROPRIO.get(cena)
    if mod:
        __import__(mod).motor(sc, tipo, por_cento=por_cento, amostras=amostras)
    else:
        T.motor(sc, tipo, por_cento=por_cento, amostras=amostras)


def _camera_do_marcador(sc, f):
    marc = [m for m in sc.timeline_markers if m.frame <= f and m.camera]
    if marc:
        sc.camera = max(marc, key=lambda m: m.frame).camera


def outros_blender():
    """Quantos OUTROS Blender rodam agora (o tempo medido com outro render junto sai maior)."""
    try:
        r = subprocess.run(["tasklist", "/FI", "IMAGENAME eq blender.exe", "/NH"], capture_output=True, text=True,
                           encoding="utf-8", errors="replace")
        return max(0, sum(1 for l in r.stdout.splitlines() if l.lower().startswith("blender.exe")) - 1)
    except Exception:  # noqa: BLE001
        return -1


def ler_no_blender(caminhos):
    """Os planos, os motores e os pretos de cada .blend (uma linha CENA por arquivo)."""
    bpy = T._bpy()
    for p in caminhos:
        bpy.ops.wm.open_mainfile(filepath=p, load_ui=False)
        sc = bpy.context.scene
        d = {"blend": p, "cena": os.path.splitext(os.path.basename(p))[0],
             "planos": json.loads(sc.get("dd_planos", "{}")), "motor": json.loads(sc.get("dd_motor", "{}")),
             "pretos": json.loads(sc.get("dd_pretos", "{}")), "saida": sc.render.filepath,
             "inicio": sc.frame_start, "fim": sc.frame_end}
        print("CENA " + json.dumps(d, ensure_ascii=False), flush=True)


def faixa_no_blender(a, b, tipo, cena):
    """Uma faixa de quadros contínua num motor (o .blend aberto): a animação de a até b, pulando o que já existe."""
    bpy = T._bpy()
    sc = bpy.context.scene
    aplicar_motor(sc, tipo, cena, por_cento=100)
    sc.frame_start, sc.frame_end = a, b
    sc.render.use_overwrite = False
    sc.render.use_placeholder = True
    print(f"FAIXA {cena} {a}-{b} {tipo} -> {sc.render.filepath}", flush=True)
    bpy.ops.render.render(animation=True)
    print("FAIXA_OK", flush=True)


def medir_no_blender(pedidos, pasta, cena):
    """UM quadro final por pedido "plano:quadro" (1080 x 1920, as amostras finais): no EEVEE, antes, o aquecimento a 10 % com 1
    amostra (compila os shaders; a faixa paga isso uma vez, não por quadro)."""
    bpy = T._bpy()
    sc = bpy.context.scene
    motores = json.loads(sc["dd_motor"])
    os.makedirs(pasta, exist_ok=True)
    sc.render.use_overwrite = True
    sc.render.use_placeholder = False
    for item in pedidos.split(","):
        n, f = (int(x) for x in item.split(":"))
        tipo = motores.get(str(n), "eevee")
        sc.frame_set(f)
        _camera_do_marcador(sc, f)
        aq = 0.0
        if tipo == "eevee":
            aplicar_motor(sc, tipo, cena, por_cento=10, amostras=1)
            sc.render.filepath = os.path.join(pasta, "_aquecimento.png")
            t0 = time.time()
            bpy.ops.render.render(write_still=False)
            aq = time.time() - t0
        aplicar_motor(sc, tipo, cena, por_cento=100)
        sc.frame_set(f)
        o0 = outros_blender()
        png = os.path.join(pasta, f"p{n:02d}_q{f:04d}_{tipo}.png")
        sc.render.filepath = png
        t0 = time.time()
        bpy.ops.render.render(write_still=True)
        s = time.time() - t0
        am = sc.eevee.taa_render_samples if tipo == "eevee" else sc.cycles.samples
        d = {"plano": n, "quadro": f, "motor": tipo, "s": round(s, 1), "aquecimento": round(aq, 1), "amostras": am,
             "tamanho": f"{sc.render.resolution_x}x{sc.render.resolution_y}@{sc.render.resolution_percentage}",
             "outros_blender": max(o0, outros_blender()), "png": png, "cena": cena, "quando": time.strftime("%d/%m/%Y %H:%M")}
        print("MEDIDA " + json.dumps(d, ensure_ascii=False), flush=True)


# ======================================================================================== fora do Blender
def _rodar(blend, *args, fabrica=False):
    cmd = [T.BLENDER, "-b"] + (["--factory-startup"] if fabrica else [blend]) + ["-P", os.path.abspath(__file__), "--"] + [str(a) for a in args]
    return subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8", errors="replace")


def ler_cenas(nomes=None):
    """{cena: {planos, motor, pretos, saida, ...}} lido dos .blend que existem (um Blender só abre todos)."""
    caminhos = [blend_de(c) for c in (nomes or CENAS) if os.path.exists(blend_de(c))]
    if not caminhos:
        return {}
    r = _rodar(None, "ler", *caminhos, fabrica=True)
    out = {}
    for l in r.stdout.splitlines():
        if l.startswith("CENA "):
            d = json.loads(l[5:])
            out[d["cena"]] = d
    faltam = [c for c in (nomes or CENAS) if c not in out]
    if faltam:
        print("(sem .blend ou sem os planos:", ", ".join(faltam) + ")", flush=True)
    return out


def faixas(cenas):
    """As faixas [(cena, a, b, motor, [planos])]: os quadros de cada plano sem os pretos, juntados quando são contínuos e do mesmo
    motor; primeiro todas as do EEVEE, depois as do Cycles."""
    out = []
    for cena in [c for c in CENAS if c in cenas] + [c for c in cenas if c not in CENAS]:
        d = cenas[cena]
        pretos = set()
        for a, b in d["pretos"].values():
            pretos.update(range(a, b + 1))
        corridas = []
        for n, (a, b) in sorted(d["planos"].items(), key=lambda kv: kv[1][0]):
            tipo = d["motor"].get(n, "eevee")
            for f in range(a, b + 1):
                if f in pretos:
                    continue
                if corridas and corridas[-1][3] == tipo and f == corridas[-1][2] + 1:
                    corridas[-1][2] = f
                    if int(n) not in corridas[-1][4]:
                        corridas[-1][4].append(int(n))
                else:
                    corridas.append([cena, f, f, tipo, [int(n)]])
        out += [tuple(c) for c in corridas]
    return [c for c in out if c[3] == "eevee"] + [c for c in out if c[3] != "eevee"]


def ler_tempos():
    try:
        with open(TEMPOS_JSON, encoding="utf-8") as fh:
            return json.load(fh)
    except (OSError, ValueError):
        return {"medidas": [], "cenas": {}}


def segundos_do_plano(n, tempos, tipo):
    """(segundos por quadro, a fonte): a média das medidas do plano; senão a do parecido; senão a média do motor."""
    med = [m for m in tempos["medidas"] if m["plano"] == n and m["motor"] == tipo]
    if med:
        return sum(m["s"] for m in med) / len(med), "medido"
    p = PARECIDO.get(n)
    med = [m for m in tempos["medidas"] if m["plano"] == p and m["motor"] == tipo]
    if med:
        return sum(m["s"] for m in med) / len(med), f"como o {p}"
    med = [m for m in tempos["medidas"] if m["motor"] == tipo]
    if med:
        return sum(m["s"] for m in med) / len(med), "a média do motor"
    return (180.0 if tipo == "eevee" else 400.0), "o chute (sem medida)"


def feitos(d, a, b):
    """Os quadros da faixa que já existem (não vazios) na saída da cena."""
    base = d["saida"]
    return sum(1 for f in range(a, b + 1) if os.path.exists(p := f"{base}{f:04d}.png") and os.path.getsize(p) > 0)


def previa(nomes=None):
    """Só lista as faixas e soma as horas (nada renderiza); grava quadros\\previa.txt."""
    cenas = ler_cenas(nomes)
    tempos = ler_tempos()
    linhas = [f"A PRÉVIA DA FILA DO TRAILER 3 ({time.strftime('%d/%m/%Y %H:%M')}): os tempos de {TEMPOS_JSON}", ""]
    linhas.append(f"{'cena':22s} {'faixa':>11s} {'planos':14s} {'motor':6s} {'quadros':>7s} {'feitos':>6s} {'s/quadro':>8s} "
                  f"{'fonte':18s} {'horas':>6s}")
    total, por_motor, falta, por_cena, fontes_cena = 0.0, {}, 0.0, {}, {}
    for cena, a, b, tipo, planos in faixas(cenas):
        d = cenas[cena]
        n_q = b - a + 1
        seg, fontes = 0.0, []
        for n in planos:
            pa, pb = d["planos"][str(n)]
            dentro = max(0, min(b, pb) - max(a, pa) + 1)
            s, fonte = segundos_do_plano(n, tempos, tipo)
            seg += dentro * s
            fontes.append(fonte)
        fixo = tempos["cenas"].get(cena, {}).get("carga", 30.0) + (tempos["cenas"].get(cena, {}).get("aquecimento", 30.0)
                                                                  if tipo == "eevee" else 0.0)
        h = (seg + fixo) / 3600.0
        ja = feitos(d, a, b)
        total += h
        falta += h * (1 - ja / n_q)
        por_motor[tipo] = por_motor.get(tipo, 0.0) + h
        pc = por_cena.setdefault(cena, {"eevee": 0.0, "cycles": 0.0, "quadros": 0})
        pc[tipo] = pc.get(tipo, 0.0) + h
        pc["quadros"] += n_q
        fontes_cena.setdefault(cena, set()).update(fontes)
        fonte = fontes[0] if len(set(fontes)) == 1 else "misturada"
        linhas.append(f"{cena:22s} {a:5d}-{b:5d} {','.join(map(str, planos)):14s} {tipo:6s} {n_q:7d} {ja:6d} {seg / n_q:8.1f} "
                      f"{fonte:18s} {h:6.2f}")
    pretos = [(c, n, a, b) for c, d in cenas.items() for n, (a, b) in d["pretos"].items()]
    linhas.append("")
    for c, n, a, b in pretos:
        linhas.append(f"o preto pulado: {c}, plano {n}, quadros {a} a {b} (a pós põe o preto)")
    linhas.append("")
    for tipo, h in por_motor.items():
        linhas.append(f"o {tipo.upper()}: {h:.1f} h")
    linhas.append(f"O TOTAL: {total:.1f} h ({total / 24:.1f} dias de máquina); falta {falta:.1f} h")
    texto = "\n".join(linhas)
    os.makedirs(QUADROS, exist_ok=True)
    with open(os.path.join(QUADROS, "previa.txt"), "w", encoding="utf-8") as fh:
        fh.write(texto + "\n")
    print(texto)
    # (o lote 5c) o resumo por locação e por motor: quadros\previa_total.txt (só com todas as cenas)
    if nomes is None:
        r = [f"O RENDER DO TRAILER 3 INTEIRO, a conta da fila ({time.strftime('%d/%m/%Y %H:%M')}; NADA renderizou): os tempos de UM "
             f"quadro em resolução cheia de cada plano (1080 x 1920; o EEVEE com 128 amostras, o Cycles pelo processador com 128), "
             f"medidos um Blender por quadro com a máquina só para isso, vezes os quadros de cada plano, mais a carga de cada faixa", "",
             f"{'locação (planos)':40s} {'quadros':>7s} {'EEVEE (h)':>9s} {'Cycles (h)':>10s} {'total (h)':>9s}  as medidas"]
        for cena in [c for c in CENAS if c in por_cena]:
            pc = por_cena[cena]
            fts = sorted(fontes_cena.get(cena, []))
            r.append(f"{LOCACAO.get(cena, cena):40s} {pc['quadros']:7d} {pc['eevee']:9.2f} {pc['cycles']:10.2f} "
                     f"{pc['eevee'] + pc['cycles']:9.2f}  " + ("todas medidas" if fts == ["medido"] else ", ".join(fts)))
        qt = sum(pc["quadros"] for pc in por_cena.values())
        r += ["", f"{'O TOTAL':40s} {qt:7d} {por_motor.get('eevee', 0.0):9.2f} {por_motor.get('cycles', 0.0):10.2f} {total:9.2f}",
              "", f"o EEVEE: {por_motor.get('eevee', 0.0):.1f} h; o Cycles (só a fogueira, 22 a 25): {por_motor.get('cycles', 0.0):.1f} h",
              f"O TOTAL: {total:.1f} h = {total / 24:.1f} dias de máquina (um Blender por faixa, o EEVEE primeiro); falta {falta:.1f} h",
              "o preto (o 31 e o meio do 35) não renderiza: a pós põe o preto"]
        with open(os.path.join(QUADROS, "previa_total.txt"), "w", encoding="utf-8") as fh:
            fh.write("\n".join(r) + "\n")
        print("\n".join(r))
    return total


def limpa_reservas():
    """Os quadros vazios (a reserva) de uma fila interrompida seriam pulados na volta: apaga."""
    for raiz, _d, arqs in os.walk(QUADROS):
        for f in arqs:
            p = os.path.join(raiz, f)
            if f.endswith(".png") and os.path.getsize(p) == 0:
                os.remove(p)


def rodar(nomes=None):
    """O RENDER: um Blender por faixa, primeiro o EEVEE, depois o Cycles; retoma de onde parou."""
    cenas = ler_cenas(nomes)
    os.makedirs(QUADROS, exist_ok=True)
    log = os.path.join(QUADROS, "andamento.txt")
    limpa_reservas()
    lista = faixas(cenas)
    total_q = sum(b - a + 1 for _c, a, b, _t, _p in lista)
    t0 = time.time()
    with open(log, "a", encoding="utf-8") as fh:
        fh.write(f"{time.strftime('%d/%m/%Y %H:%M:%S')} COMEÇO: {len(lista)} faixas, {total_q} quadros\n")
    for cena, a, b, tipo, planos in lista:
        d = cenas[cena]
        if feitos(d, a, b) == b - a + 1:
            continue
        t1 = time.time()
        r = _rodar(d["blend"], "faixa", a, b, tipo, cena)
        ok = r.returncode == 0 and "FAIXA_OK" in r.stdout
        pronto = sum(feitos(cenas[c], x, y) for c, x, y, _t, _p in lista)
        with open(log, "a", encoding="utf-8") as fh:
            fh.write(f"{time.strftime('%d/%m/%Y %H:%M:%S')} {cena} {a}-{b} ({tipo}, planos {','.join(map(str, planos))}): "
                     f"{'ok' if ok else 'ERRO ' + str(r.returncode)} em {time.time() - t1:.0f} s; {pronto}/{total_q} quadros "
                     f"(total {(time.time() - t0) / 3600:.2f} h)\n")
        if not ok:
            with open(os.path.join(QUADROS, f"erro_{cena}_{a}.log"), "w", encoding="utf-8") as fh:
                fh.write(r.stdout[-6000:] + "\n" + r.stderr[-3000:])
    with open(log, "a", encoding="utf-8") as fh:
        fh.write(f"{time.strftime('%d/%m/%Y %H:%M:%S')} FIM em {(time.time() - t0) / 3600:.2f} h\n")


def medir(planos=None):
    """UM quadro final de cada plano pedido (os quadros de MEDIR); grava os tempos e os quadros (conferencia\\qa_1a25).
    ⛑ (o lote 4b, 23/10/2026) na mesma sessão do Blender, depois do 1º quadro a 100 %, os seguintes saíram PRETOS em ~1 s: desde o lote
    5b (24/10/2026) é UM BLENDER POR QUADRO (a carga do .blend de cada processo vai na medida: a "carga" da cena é a média)."""
    planos = planos or sorted(MEDIR)
    cenas = ler_cenas()
    pedidos = []
    for n in planos:
        cena = next((c for c, d in cenas.items() if str(n) in d["planos"]), None)
        if cena is None:
            print("plano", n, "sem cena", flush=True)
            continue
        pedidos += [(cena, n, f) for f in MEDIR.get(n, [])]
    pedidos.sort(key=lambda p: (CENAS.index(p[0]) if p[0] in CENAS else len(CENAS), p[1], p[2]))
    tempos = ler_tempos()
    for cena, n, f in pedidos:
        t0 = time.time()
        r = _rodar(cenas[cena]["blend"], "medir", f"{n}:{f}", QA if n <= 25 else QA_FUGA, cena)
        dur = time.time() - t0
        novas = [json.loads(l[7:]) for l in r.stdout.splitlines() if l.startswith("MEDIDA ")]
        for e in (l for l in (r.stdout + r.stderr).splitlines() if any(k in l for k in ("Traceback", "Error:", "rror while"))):
            print("  !!", e[:200], flush=True)
        for m in novas:
            m["carga"] = round(max(5.0, dur - m["s"] - m["aquecimento"]), 1)
            m["processo"] = round(dur, 1)
        chaves = {(m["plano"], m["quadro"]) for m in novas}
        tempos["medidas"] = [m for m in tempos["medidas"] if (m["plano"], m["quadro"]) not in chaves] + novas
        da_cena = [m for m in tempos["medidas"] if m.get("cena") == cena and "carga" in m]
        ee = [m for m in da_cena if m["motor"] == "eevee"]
        tempos["cenas"][cena] = {"carga": round(sum(m["carga"] for m in da_cena) / len(da_cena), 1) if da_cena else 30.0,
                                 "aquecimento": round(sum(m["aquecimento"] for m in ee) / len(ee), 1) if ee else 0.0}
        os.makedirs(MEDIDA, exist_ok=True)
        with open(TEMPOS_JSON, "w", encoding="utf-8") as fh:
            json.dump(tempos, fh, ensure_ascii=False, indent=1)
        with open(TEMPOS_TXT, "a", encoding="utf-8") as fh:
            for m in novas:
                fh.write(f"{m['quando']} plano {m['plano']} quadro {m['quadro']} {m['motor']} {m['amostras']} amostras {m['tamanho']}: "
                         f"{m['s']} s (aquecimento {m['aquecimento']} s; a carga {m['carga']} s; outros Blender: {m['outros_blender']}; "
                         f"um Blender por quadro)\n")
        for m in novas:
            print(f"plano {m['plano']:2d} q {m['quadro']:4d} {m['motor']:6s} {m['s']:7.1f} s (aquecimento {m['aquecimento']:5.1f} s, "
                  f"carga {m['carga']:5.1f} s, outros Blender {m['outros_blender']})", flush=True)
        if not novas:
            print(f"plano {n} q {f}: SEM MEDIDA ({cena}, {dur:.0f} s)", flush=True)


def harmonia():
    """(o lote 5b) A harmonia da noite medida nos quadros do `medir`: o brilho em sRGB (0 a 255) do céu (os 12 % de cima), os percentis
    p50/p90/p99 e o preto (< 6), para comparar com a regra trailer03.HARMONIA; grava medida\\harmonia_t3.txt. Não abre o Blender."""
    import numpy as np
    from PIL import Image
    tempos = ler_tempos()
    meds = sorted((m for m in tempos["medidas"] if m["quadro"] in MEDIR.get(m["plano"], [m["quadro"]])),
                  key=lambda m: (m["plano"], m["quadro"]))
    linhas = [f"A HARMONIA DA NOITE ({time.strftime('%d/%m/%Y %H:%M')}): o brilho em sRGB dos quadros do medir; a regra em "
              "lab/video/trailer03.py, HARMONIA", "", f"{'plano':>5s} {'quadro':>6s} {'céu':>6s} {'p50':>6s} {'p90':>6s} {'p99':>6s} "
              f"{'preto %':>8s}  classe"]
    classe = {**{n: "silhueta" for n in range(1, 8)}, **{n: "vn" for n in VN}, 12: "fora_1p/dentro_1p", 14: "fora_1p/dentro_1p",
              16: "dentro_1p/fora_1p", 18: "dentro_1p/fora_1p", **{n: "a fogueira (a dela)" for n in range(20, 26)},
              26: "dentro_1p (o fogo do chute)", 28: "cinema de dentro (o luar)", 34: "dentro_1p (o vidro estourando)"}
    for m in meds:
        if not os.path.exists(m["png"]):
            continue
        a = np.asarray(Image.open(m["png"]).convert("RGB"), np.float32)
        lum = 0.2126 * a[..., 0] + 0.7152 * a[..., 1] + 0.0722 * a[..., 2]
        p50, p90, p99 = np.percentile(lum, [50, 90, 99])
        linhas.append(f"{m['plano']:5d} {m['quadro']:6d} {lum[: int(lum.shape[0] * 0.12)].mean():6.1f} {p50:6.1f} {p90:6.1f} "
                      f"{p99:6.1f} {(lum < 6).mean() * 100:8.1f}  " + classe.get(m["plano"], "dentro_1p"))
    texto = "\n".join(linhas)
    with open(os.path.join(MEDIDA, "harmonia_t3.txt"), "w", encoding="utf-8") as fh:
        fh.write(texto + "\n")
    print(texto)


def folha(de=1, ate=25, saida=FOLHA, por_linha=7, geral=False):
    """A folha da conferência em resolução cheia: os quadros medidos dos planos 'de' a 'ate', reduzidos (270 x 480), com o tempo; a
    VN com a prévia verde ao lado. (o lote 5c) 'geral' = a folha do trailer inteiro para o dono (qa_trailer3.png): um quadro por
    medida, na ordem do trailer, a VN só com a prévia verde (como vai ficar), o 31 preto no lugar dele."""
    from PIL import Image, ImageDraw, ImageFont
    tempos = ler_tempos()
    # (5b) só os quadros do MEDIR de hoje (uma medida velha de outro quadro do plano não entra) e o número do plano GRANDE
    meds = sorted((m for m in tempos["medidas"] if de <= m["plano"] <= ate and m["quadro"] in MEDIR.get(m["plano"], [m["quadro"]])),
                  key=lambda m: (m["plano"], m["quadro"]))
    try:
        ft, fp = ImageFont.truetype(r"C:\Windows\Fonts\arialbd.ttf", 20), ImageFont.truetype(r"C:\Windows\Fonts\arial.ttf", 14)
        fn = ImageFont.truetype(r"C:\Windows\Fonts\arialbd.ttf", 34)
    except OSError:
        ft = fp = fn = ImageFont.load_default()
    caixas_ = []
    for m in meds:
        if geral and m["plano"] == 32 and de <= 31 <= ate:
            caixas_.append(({"plano": 31, "quadro": T.quadros(31)[0], "png": "", "motor": "preto", "s": 0.0}, False))
        if geral:
            caixas_.append((m, m["plano"] in VN))
            continue
        caixas_.append((m, False))
        if m["plano"] in VN:
            caixas_.append((m, True))
    w, h = 270, 480
    linhas = (len(caixas_) + por_linha - 1) // por_linha
    im = Image.new("RGB", (por_linha * w, 40 + linhas * (h + 20)), (14, 14, 14))
    d = ImageDraw.Draw(im)
    if geral:
        tit = (f"Trailer 3 · os planos {de} a {ate} na ordem do trailer: UM quadro em resolução cheia de cada (1080 x 1920, as amostras "
               "finais), reduzido · a VN com a prévia do verde da pós · o 31 é preto · " + time.strftime("%d/%m/%Y"))
    else:
        tit = (f"Trailer 3 · os planos {de} a {ate} em resolução cheia (1080 x 1920, as amostras finais; um Blender por quadro), "
               "reduzidos · " + time.strftime("%d/%m/%Y"))
    d.text((8, 9), tit, fill=(255, 220, 0), font=ft)
    for i, (m, eh_vn) in enumerate(caixas_):
        x, y = (i % por_linha) * w, 40 + (i // por_linha) * (h + 20)
        if m["png"] and os.path.exists(m["png"]):
            q_ = Image.open(m["png"]).convert("RGB").resize((w, h), Image.LANCZOS)
            im.paste(T.previa_vn(q_, m["quadro"]) if eh_vn else q_, (x, y + 20))
        else:
            d.rectangle((x, y + 20, x + w - 1, y + 20 + h - 1), fill=(0, 0, 0))
        if m["motor"] == "preto":
            rot = f"{m['plano']} · o preto (a lanterna morta; a fila pula)"
        elif geral:
            rot = f"{m['plano']} · q {m['quadro']} · " + ("VN" if eh_vn else m["motor"])
        else:
            rot = f"{m['plano']} · q {m['quadro']} · " + ("VN (prévia)" if eh_vn else f"{m['motor']} · {m['s']:.0f} s")
        d.text((x + 4, y + 3), rot, fill=(235, 235, 235) if not m.get("outros_blender") else (255, 170, 120), font=fp)
        d.rectangle((x + 4, y + 24, x + 58, y + 62), fill=(0, 0, 0))
        d.text((x + 8, y + 24), str(m["plano"]), fill=(255, 220, 0), font=fn)
    im.save(saida)
    print("folha:", saida, len(meds), "quadros")


if __name__ == "__main__":
    if "bpy" in sys.modules:
        _a = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
        if _a and _a[0] == "ler":
            ler_no_blender(_a[1:])
        elif _a and _a[0] == "faixa":
            faixa_no_blender(int(_a[1]), int(_a[2]), _a[3], _a[4])
        elif _a and _a[0] == "medir":
            medir_no_blender(_a[1], _a[2], _a[3])
    else:
        pedido = sys.argv[1:]
        if pedido[:1] == ["previa"]:
            previa(pedido[1:] or None)
        elif pedido[:1] == ["medir"]:
            medir([int(x) for x in pedido[1:]] or None)
        elif pedido[:1] == ["folha"]:
            if pedido[1:2] == ["fuga"]:                                  # (5c) a folha dos planos 26 a 36
                folha(26, 36, FOLHA_FUGA)
            elif pedido[1:2] == ["trailer"]:                             # (5c) o trailer inteiro, para o dono
                folha(1, 36, FOLHA_TRAILER, por_linha=8, geral=True)
            else:
                folha()
        elif pedido[:1] == ["harmonia"]:
            harmonia()
        elif pedido[:1] == ["rodar"]:
            rodar(pedido[1:] or None)
        else:
            print(__doc__)
