# -*- coding: utf-8 -*-
"""O RENDER EM BLOCOS DE HORAS do Trailer 3 (28/10/2026; o pedido do dono: não dá para deixar o computador ligado 3 dias, só algumas
horas por vez; o render tem de acabar em 30/10/2026 às 07:30, parar com segurança se ele pedir antes, e no fim juntar tudo num vídeo).

    python lab/video/render_blocos_t3.py iniciar --horas 3 [--perfil final|equilibrado|rapido]   # um BLOCO de 3 h (ou --ate 23:30)
    python lab/video/render_blocos_t3.py parar                # PARADA SEGURA: o quadro em andamento termina e grava; depois ele pára
    python lab/video/render_blocos_t3.py parar --forcar       # PARADA IMEDIATA: mata o render (só se perde o quadro em andamento)
    python lab/video/render_blocos_t3.py status               # o que está pronto, o que falta, as horas por perfil, o prazo
    python lab/video/render_blocos_t3.py juntar               # junta os quadros prontos num vídeo bruto (render\\trailer3_bruto.mp4)
    python lab/video/render_blocos_t3.py agendar "2026-10-28 22:00" 4 [perfil]   # agenda um bloco (acorda o computador)
    python lab/video/render_blocos_t3.py tarefas              # (re)cria as tarefas do PRAZO: a parada segura às 07:30 e a forçada às 07:45
    python lab/video/render_blocos_t3.py medir-perfis         # mede o tempo de cada perfil (4 quadros) e grava render\\perfis.json

COMO FUNCIONA. Cada bloco é uma rodada com hora marcada para acabar. Os quadros ficam em quadros\\<cena>\\f_NNNN.png (os mesmos da fila
fila_render_t3.py): o que um bloco deixou pronto o próximo pula, então "juntar tudo" é só juntar a pasta. O controlador roda um Blender
por faixa de quadros; DENTRO do Blender, depois de gravar cada quadro (o gancho render_write), ele decide se o PRÓXIMO cabe antes do
limite (o menor entre o fim do bloco e o PRAZO, com folga de 10 %); se não cabe, ou se existe o arquivo render\\PARAR, o Blender sai com
o quadro já gravado. Assim a parada nunca pega um quadro pela metade, e o Blender se obedece mesmo que o controlador morra.
PERFIS: final (128 amostras, o medido: ~73,5 h), equilibrado, rapido; cada quadro grava o perfil em render\\frames.jsonl, e rodar de novo
num perfil MAIOR refaz só os quadros de perfil menor ("melhorar", com o tempo que sobrar).
INTEGRIDADE: antes de cada bloco, todo PNG sem o fecho (IEND) ou vazio é apagado (um kill no meio da gravação); o quadro refeito sai igual.
TESTE: a variável de ambiente DD_RENDER_TESTE=<pasta> manda os quadros e o estado para outra pasta (não toca nos quadros do trailer).
"""
import argparse
import ctypes
import datetime
import json
import os
import subprocess
import sys
import time

AQUI = os.path.dirname(os.path.abspath(__file__))
ESTE = os.path.abspath(__file__)
sys.path.insert(0, AQUI)
import fila_render_t3 as F  # noqa: E402

T = F.T
PRAZO = datetime.datetime(2026, 10, 30, 7, 30)         # o dono: o render acaba em 30/10/2026 às 07:30 (hora de Brasília)
FOLGA_KILL = 10 * 60                                   # depois do limite o controlador mata o Blender que ainda estiver rodando
TESTE = os.environ.get("DD_RENDER_TESTE")
RAIZ = TESTE or T.PASTA
RENDER = os.path.join(RAIZ, "render")
PARAR = os.path.join(RENDER, "PARAR")
ESTADO = os.path.join(RENDER, "estado.json")
LOG = os.path.join(RENDER, "blocos.log")
FRAMES = os.path.join(RENDER, "frames.jsonl")
PERFIS_JSON = os.path.join(T.PASTA, "render", "perfis.json")
PERFIS = {"rapido": {"eevee": 48, "cycles": 32, "rank": 1}, "equilibrado": {"eevee": 64, "cycles": 64, "rank": 2},
          "final": {"eevee": 128, "cycles": 128, "rank": 3}}
IEND = b"\x00\x00\x00\x00IEND\xaeB`\x82"
PYW = os.path.join(os.path.dirname(sys.executable), "pythonw.exe")


def log(msg):
    linha = f"{time.strftime('%d/%m/%Y %H:%M:%S')} {msg}"
    os.makedirs(RENDER, exist_ok=True)
    with open(LOG, "a", encoding="utf-8") as fh:
        fh.write(linha + "\n")
    print(linha, flush=True)


def png_ok(p):
    """O PNG existe, não é vazio e termina no fecho IEND (um kill no meio da gravação deixa um PNG cortado)."""
    try:
        if os.path.getsize(p) < 1000:
            return False
        with open(p, "rb") as fh:
            fh.seek(-12, 2)
            return fh.read(12) == IEND
    except OSError:
        return False


def saida_da(cena, d):
    return os.path.join(TESTE, "quadros", cena, "f_") if TESTE else d["saida"]


def ler_manifesto():
    m = {}
    try:
        with open(FRAMES, encoding="utf-8") as fh:
            for l in fh:
                try:
                    e = json.loads(l)
                    m[(e["cena"], e["f"])] = PERFIS[e["perfil"]]["rank"]
                except (ValueError, KeyError):
                    continue
    except OSError:
        pass
    return m


def fator(tipo, perfil):
    """O tempo do perfil sobre o do final: o medido (medir-perfis) ou, sem medida, uma conta com parte fixa."""
    if perfil == "final":
        return 1.0
    n = PERFIS[perfil][tipo]
    try:
        with open(PERFIS_JSON, encoding="utf-8") as fh:
            v = json.load(fh).get(tipo, {}).get(str(n))
        if v:
            return float(v)
    except (OSError, ValueError):
        pass
    return (0.4 + 0.6 * n / 128.0) if tipo == "eevee" else (0.12 + 0.88 * n / 128.0)


def limpar_quadros(cenas):
    n = 0
    for cena, d in cenas.items():
        base = saida_da(cena, d)
        for f in range(d["inicio"], d["fim"] + 1):
            p = f"{base}{f:04d}.png"
            if os.path.exists(p) and not png_ok(p):
                os.remove(p)
                n += 1
    return n


def pendentes(cenas, rank, manif):
    """As faixas (cena, a, b, tipo, planos) só com os quadros que faltam (ou que estão num perfil menor que o pedido)."""
    out = []
    for cena, a, b, tipo, planos in F.faixas(cenas):
        base = saida_da(cena, cenas[cena])
        cur = None
        for f in range(a, b + 1):
            r = manif.get((cena, f), 3) if png_ok(f"{base}{f:04d}.png") else 0
            if r >= rank:
                cur = None
            elif cur and f == cur[2] + 1:
                cur[2] = f
            else:
                cur = [cena, f, f, tipo, planos]
                out.append(cur)
    return [tuple(c) for c in out]


def estimar(faixa, cenas, tempos, perfil):
    """(segundos da faixa, o médio por quadro, o pior por quadro, o fixo da carga e do aquecimento)."""
    cena, a, b, tipo, _p = faixa
    fat = fator(tipo, perfil)
    segs = []
    for n, (pa, pb) in cenas[cena]["planos"].items():
        q = min(b, pb) - max(a, pa) + 1
        if q > 0:
            segs.append((F.segundos_do_plano(int(n), tempos, tipo)[0] * fat, q))
    total = sum(s * q for s, q in segs)
    nq = sum(q for _s, q in segs) or 1
    c = tempos["cenas"].get(cena, {})
    return total, total / nq, max((s for s, _q in segs), default=180.0), c.get("carga", 30.0) + (c.get("aquecimento", 30.0) if tipo == "eevee" else 0.0)


def ler_estado():
    try:
        with open(ESTADO, encoding="utf-8") as fh:
            return json.load(fh)
    except (OSError, ValueError):
        return {}


def gravar_estado(**kv):
    e = ler_estado()
    e.update(kv)
    os.makedirs(RENDER, exist_ok=True)
    with open(ESTADO, "w", encoding="utf-8") as fh:
        json.dump(e, fh, ensure_ascii=False, indent=1)


def vivo(pid):
    if not pid:
        return False
    r = subprocess.run(["tasklist", "/FI", f"PID eq {pid}", "/NH"], capture_output=True, text=True, errors="replace")
    return str(pid) in r.stdout


# ======================================================================================== dentro do Blender
def faixa_controlada(a, b, tipo, cena, perfil, saida, limite, est):
    """Uma faixa [a, b]: depois de gravar cada quadro, decide se o próximo cabe; sai (os._exit) sem pegar quadro pela metade."""
    bpy = T._bpy()
    sc = bpy.context.scene
    F.aplicar_motor(sc, tipo, cena, por_cento=100, amostras=PERFIS[perfil][tipo])
    sc.frame_start, sc.frame_end = a, b
    sc.render.filepath = saida
    sc.render.use_overwrite = True
    sc.render.use_placeholder = False
    os.makedirs(os.path.dirname(saida), exist_ok=True)
    marca = {"t": time.time()}

    def apos(scene, *_):
        agora = time.time()
        f = scene.frame_current
        dur = agora - marca["t"]
        marca["t"] = agora
        with open(FRAMES, "a", encoding="utf-8") as fh:
            fh.write(json.dumps({"cena": cena, "f": f, "perfil": perfil, "s": round(dur, 1), "t": round(agora)}) + "\n")
        print(f"QUADRO {cena} {f} {dur:.1f}s", flush=True)
        if f >= b:
            return
        motivo = None
        if os.path.exists(PARAR):
            motivo = 3
        elif agora + max(est, dur) * 1.10 > limite:
            motivo = 4
        if motivo:
            print(f"PARADA {motivo} depois do quadro {f}", flush=True)
            sys.stdout.flush()
            os._exit(motivo)

    bpy.app.handlers.render_write.append(apos)
    print(f"FAIXA {cena} {a}-{b} {tipo} {perfil} -> {saida}", flush=True)
    bpy.ops.render.render(animation=True)
    print("FAIXA_OK", flush=True)


def perfil_no_blender(plano, quadro, tipo, cena, perfil, png):
    """UM quadro final no perfil, para medir (o aquecimento a 10 % antes, no EEVEE)."""
    bpy = T._bpy()
    sc = bpy.context.scene
    sc.frame_set(quadro)
    F._camera_do_marcador(sc, quadro)
    sc.render.use_overwrite, sc.render.use_placeholder = True, False
    if tipo == "eevee":
        F.aplicar_motor(sc, tipo, cena, por_cento=10, amostras=1)
        sc.render.filepath = png + "_aq.png"
        bpy.ops.render.render(write_still=False)
    F.aplicar_motor(sc, tipo, cena, por_cento=100, amostras=PERFIS[perfil][tipo])
    sc.frame_set(quadro)
    sc.render.filepath = png
    t0 = time.time()
    bpy.ops.render.render(write_still=True)
    print(f"PERFIL {json.dumps({'tipo': tipo, 'perfil': perfil, 'amostras': PERFIS[perfil][tipo], 's': round(time.time() - t0, 1)})}", flush=True)


# ======================================================================================== fora do Blender
def iniciar(horas=None, ate=None, perfil="final", nomes=None):
    if vivo(ler_estado().get("pid")):
        log("já existe um bloco rodando (render\\estado.json): nada a fazer")
        return 2
    agora = time.time()
    limite_bloco = agora + float(horas) * 3600 if horas else None
    if ate:
        h, m = (int(x) for x in ate.split(":"))
        alvo = datetime.datetime.now().replace(hour=h, minute=m, second=0, microsecond=0)
        if alvo.timestamp() <= agora:
            alvo += datetime.timedelta(days=1)
        limite_bloco = alvo.timestamp()
    limite = min(PRAZO.timestamp(), limite_bloco or PRAZO.timestamp())
    if limite <= agora:
        log("o prazo já passou (30/10/2026 07:30): nenhum bloco inicia")
        return 2
    os.makedirs(RENDER, exist_ok=True)
    if os.path.exists(PARAR):
        os.remove(PARAR)
        log("o arquivo PARAR de uma parada anterior foi removido")
    try:                                                    # o computador não dorme enquanto o bloco roda
        ctypes.windll.kernel32.SetThreadExecutionState(0x80000001)
    except Exception:  # noqa: BLE001
        pass
    gravar_estado(pid=os.getpid(), perfil=perfil, inicio=time.strftime("%d/%m/%Y %H:%M:%S"),
                  limite=datetime.datetime.fromtimestamp(limite).strftime("%d/%m/%Y %H:%M:%S"), blender_pid=None, motivo=None)
    log(f"BLOCO começa: perfil {perfil}, termina até {datetime.datetime.fromtimestamp(limite):%d/%m %H:%M} "
        f"({(limite - agora) / 3600:.2f} h); o prazo final é {PRAZO:%d/%m %H:%M}")
    cenas = F.ler_cenas(nomes)
    tempos = F.ler_tempos()
    apagados = limpar_quadros(cenas)
    if apagados:
        log(f"{apagados} quadro(s) cortado(s) ou vazio(s) apagado(s) (serão refeitos)")
    lista = pendentes(cenas, PERFIS[perfil]["rank"], ler_manifesto())
    falta_q = sum(b - a + 1 for _c, a, b, _t, _p in lista)
    log(f"pendentes: {len(lista)} faixas, {falta_q} quadros")
    motivo, erros, feitos_bloco = "tudo pronto", 0, 0
    for faixa in lista:
        cena, a, b, tipo, planos = faixa
        if os.path.exists(PARAR):
            motivo = "parada pedida"
            break
        if time.time() >= limite:
            motivo = "fim do bloco"
            break
        total, medio, pior, fixo = estimar(faixa, cenas, tempos, perfil)
        if time.time() + (fixo + pior) * 1.10 > limite:
            log(f"{cena} {a}-{b}: o primeiro quadro não cabe no que resta do bloco; passo para a próxima faixa")
            motivo = "fim do bloco"
            continue
        saida = saida_da(cena, cenas[cena])
        sai_log = os.path.join(RENDER, f"blender_{cena}_{a}.log")
        cmd = [T.BLENDER, "-b", cenas[cena]["blend"], "-P", ESTE, "--", "faixa", a, b, tipo, cena, perfil, saida, repr(limite),
               repr(max(medio, pior * 0.6))]
        t1 = time.time()
        log(f"faixa {cena} {a}-{b} ({tipo}, planos {','.join(map(str, planos))}): ~{(total + fixo) / 3600:.2f} h se inteira")
        with open(sai_log, "w", encoding="utf-8") as so:
            p = subprocess.Popen([str(x) for x in cmd], stdout=so, stderr=subprocess.STDOUT)
            gravar_estado(blender_pid=p.pid, faixa=f"{cena} {a}-{b}")
            while p.poll() is None:
                time.sleep(5)
                if time.time() > limite + FOLGA_KILL:
                    log("passou do limite com um quadro ainda rodando: o Blender é morto (só o quadro em andamento se perde)")
                    subprocess.run(["taskkill", "/PID", str(p.pid), "/T", "/F"], capture_output=True)
                    break
        codigo = p.wait()
        with open(sai_log, encoding="utf-8", errors="replace") as fh:
            n_q = sum(1 for l in fh if l.startswith("QUADRO "))
        feitos_bloco += n_q
        log(f"  saída {codigo}: {n_q} quadro(s) em {(time.time() - t1) / 60:.1f} min")
        if codigo == 3:
            motivo = "parada pedida"
            break
        if codigo == 4:
            motivo = "fim do bloco"
            break
        if codigo != 0:
            erros += 1
            log(f"  ERRO: veja {sai_log}")
            if erros >= 2:
                motivo = "erros seguidos"
                break
        else:
            erros = 0
            motivo = "tudo pronto" if faixa == lista[-1] else motivo
    try:
        ctypes.windll.kernel32.SetThreadExecutionState(0x80000000)
    except Exception:  # noqa: BLE001
        pass
    gravar_estado(pid=None, blender_pid=None, motivo=motivo, fim=time.strftime("%d/%m/%Y %H:%M:%S"))
    log(f"BLOCO acaba ({motivo}): {feitos_bloco} quadros neste bloco")
    return 0


def parar(forcar=False, prazo=False):
    os.makedirs(RENDER, exist_ok=True)
    with open(PARAR, "w", encoding="utf-8") as fh:
        fh.write(time.strftime("%d/%m/%Y %H:%M:%S") + (" (o prazo)" if prazo else "") + "\n")
    e = ler_estado()
    rodando = vivo(e.get("pid")) or vivo(e.get("blender_pid"))
    log(("PARADA PEDIDA pelo prazo" if prazo else "PARADA PEDIDA") + (" (forçada)" if forcar else " (segura: o quadro em andamento termina)")
        + ("" if rodando else "; nenhum bloco rodava"))
    if forcar and rodando:
        for pid in (e.get("blender_pid"), e.get("pid")):
            if pid and vivo(pid):
                subprocess.run(["taskkill", "/PID", str(pid), "/T", "/F"], capture_output=True)
        gravar_estado(pid=None, blender_pid=None, motivo="parada forçada")
        log("o render foi morto; o quadro em andamento será refeito no próximo bloco")
    return 0


def status():
    cenas = F.ler_cenas()
    tempos = F.ler_tempos()
    manif = ler_manifesto()
    e = ler_estado()
    agora = datetime.datetime.now()
    print(f"STATUS {agora:%d/%m/%Y %H:%M}: " + ("UM BLOCO RODA (" + str(e.get("faixa")) + ", até " + str(e.get("limite")) + ")"
          if vivo(e.get("pid")) else f"nenhum bloco roda (o último: {e.get('motivo')}, {e.get('fim')})"))
    resto = (PRAZO - agora).total_seconds()
    print(f"O PRAZO: {PRAZO:%d/%m/%Y %H:%M}: " + (f"faltam {resto / 3600:.1f} h" if resto > 0 else "JÁ PASSOU"))
    print(f"{'cena':22s} {'quadros':>7s} {'final':>6s} {'equil.':>6s} {'rapido':>6s} {'faltam':>6s}")
    tot = {"q": 0, "3": 0, "2": 0, "1": 0, "0": 0}
    por_cena = {}
    for cena, a, b, tipo, _p in F.faixas(cenas):
        base = saida_da(cena, cenas[cena])
        c = por_cena.setdefault(cena, {"q": 0, "3": 0, "2": 0, "1": 0, "0": 0})
        for f in range(a, b + 1):
            r = manif.get((cena, f), 3) if png_ok(f"{base}{f:04d}.png") else 0
            c["q"] += 1
            c[str(r)] += 1
    for cena, c in por_cena.items():
        print(f"{cena:22s} {c['q']:7d} {c['3']:6d} {c['2']:6d} {c['1']:6d} {c['0']:6d}")
        for k in tot:
            tot[k] += c[k]
    print(f"{'TOTAL':22s} {tot['q']:7d} {tot['3']:6d} {tot['2']:6d} {tot['1']:6d} {tot['0']:6d}")
    print("HORAS que faltam, por perfil (para ter TODO quadro nesse perfil ou melhor):")
    for perfil, p in PERFIS.items():
        h = 0.0
        for faixa in pendentes(cenas, p["rank"], manif):
            total, _m, _w, fixo = estimar(faixa, cenas, tempos, perfil)
            h += (total + fixo) / 3600
        sit = "" if resto <= 0 else (f"  (cabe em {resto / 3600:.0f} h de relógio se a máquina ficar ligada o tempo todo)" if h <= resto / 3600
                                    else f"  (NÃO cabe nas {resto / 3600:.0f} h até o prazo, nem com a máquina ligada o tempo todo)")
        print(f"  {perfil:12s} {h:6.1f} h{sit}")


def juntar(saida=None):
    """O vídeo BRUTO: os quadros prontos na ordem do trailer (24 qps), preto onde falta quadro, com a música de 8,0 s em diante."""
    cenas = F.ler_cenas()
    mapa = {}
    for cena, d in cenas.items():
        pretos = set()
        for a, b in d["pretos"].values():
            pretos.update(range(a, b + 1))
        for a, b in d["planos"].values():
            for f in range(a, b + 1):
                mapa[f] = None if f in pretos else f"{saida_da(cena, d)}{f:04d}.png"
    n = max(mapa) + 1 if mapa else 0
    from PIL import Image
    preto = os.path.join(RENDER, "preto.png")
    os.makedirs(RENDER, exist_ok=True)
    Image.new("RGB", (1080, 1920), (0, 0, 0)).save(preto)
    lista = os.path.join(RENDER, "juntar.txt")
    faltam = 0
    with open(lista, "w", encoding="utf-8") as fh:
        for q in range(n):
            p = mapa.get(q)
            if not (p and png_ok(p)):
                p = preto
                faltam += 1
            fh.write(f"file '{p.replace(chr(92), '/')}'\nduration {1 / 24:.6f}\n")
        fh.write(f"file '{preto.replace(chr(92), '/')}'\n")
    saida = saida or os.path.join(RENDER, "trailer3_bruto.mp4")
    musica = os.path.join(T.PASTA, "musica.mp3")
    cmd = ["ffmpeg", "-v", "error", "-y", "-f", "concat", "-safe", "0", "-i", lista]
    if os.path.exists(musica):
        cmd += ["-ss", "8.0", "-i", musica, "-c:a", "aac", "-b:a", "256k", "-shortest"]
    cmd += ["-r", "24", "-c:v", "libx264", "-preset", "slow", "-crf", "18", "-pix_fmt", "yuv420p", "-movflags", "+faststart", saida]
    subprocess.run(cmd, check=True)
    log(f"vídeo bruto: {saida} ({n} quadros = {n / 24:.1f} s; {faltam} em preto porque ainda não renderizaram). Sem a pós: voz, sons, VN verde, glitch e letreiro")
    return saida


def _tarefa(nome, quando, argumentos, acordar=False, limite_h=14):
    ps = (f"$a = New-ScheduledTaskAction -Execute '{PYW}' -Argument '\"{ESTE}\" {argumentos}'; "
          f"$t = New-ScheduledTaskTrigger -Once -At '{quando:%Y-%m-%dT%H:%M:%S}'; "
          f"$s = New-ScheduledTaskSettingsSet {'-WakeToRun ' if acordar else ''}-StartWhenAvailable -AllowStartIfOnBatteries "
          f"-DontStopIfGoingOnBatteries -ExecutionTimeLimit (New-TimeSpan -Hours {limite_h}); "
          f"Register-ScheduledTask -TaskName '{nome}' -Action $a -Trigger $t -Settings $s -Force | Out-Null; "
          f"(Get-ScheduledTask -TaskName '{nome}').Triggers[0].StartBoundary")
    r = subprocess.run(["powershell.exe", "-NoProfile", "-Command", ps], capture_output=True, text=True, errors="replace")
    print(f"tarefa {nome}: " + (r.stdout.strip() or r.stderr.strip()[:300]))
    return r.returncode == 0


def tarefas():
    ok1 = _tarefa("DevilsDen_Render_PARAR_prazo", PRAZO, "parar --prazo", limite_h=1)
    ok2 = _tarefa("DevilsDen_Render_FORCAR_prazo", PRAZO + datetime.timedelta(minutes=15), "parar --forcar --prazo", limite_h=1)
    return 0 if ok1 and ok2 else 1


def agendar(quando, horas, perfil="final"):
    dt = datetime.datetime.strptime(quando, "%Y-%m-%d %H:%M")
    return 0 if _tarefa(f"DevilsDen_Render_bloco_{dt:%Y%m%d_%H%M}", dt, f"iniciar --horas {horas} --perfil {perfil}", acordar=True,
                        limite_h=int(float(horas)) + 2) else 1


def medir_perfis():
    """4 quadros (o EEVEE a 48 e 64 amostras no plano 21; o Cycles a 32 e 64 no 24), um Blender por quadro, e o fator sobre o final."""
    tempos = F.ler_tempos()
    pasta = os.path.join(T.PASTA, "medida", "perfis")
    os.makedirs(pasta, exist_ok=True)
    final = {}
    for m in tempos["medidas"]:
        final[(m["plano"], m["quadro"], m["motor"])] = m["s"]
    out = {"eevee": {}, "cycles": {}, "quando": time.strftime("%d/%m/%Y %H:%M")}
    blend = F.blend_de("fogueira")
    for plano, quadro, tipo, perfis in ((21, 975, "eevee", ("rapido", "equilibrado")), (24, 1185, "cycles", ("rapido", "equilibrado"))):
        base = final.get((plano, quadro, tipo))
        for perfil in perfis:
            png = os.path.join(pasta, f"p{plano}_q{quadro}_{perfil}.png")
            r = subprocess.run([T.BLENDER, "-b", blend, "-P", ESTE, "--", "perfil", str(plano), str(quadro), tipo, "fogueira", perfil, png],
                               capture_output=True, text=True, encoding="utf-8", errors="replace")
            linha = next((l for l in r.stdout.splitlines() if l.startswith("PERFIL ")), None)
            if not linha:
                print(f"plano {plano} {perfil}: SEM MEDIDA")
                continue
            d = json.loads(linha[7:])
            if base:
                out[tipo][str(d["amostras"])] = round(d["s"] / base, 3)
            print(f"plano {plano} {tipo} {perfil} ({d['amostras']} amostras): {d['s']} s; o final foi {base} s; fator "
                  f"{out[tipo].get(str(d['amostras']))}", flush=True)
    os.makedirs(os.path.dirname(PERFIS_JSON), exist_ok=True)
    with open(PERFIS_JSON, "w", encoding="utf-8") as fh:
        json.dump(out, fh, ensure_ascii=False, indent=1)
    return 0


if __name__ == "__main__":
    if "bpy" in sys.modules:
        _a = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
        if _a[:1] == ["faixa"]:
            faixa_controlada(int(_a[1]), int(_a[2]), _a[3], _a[4], _a[5], _a[6], float(_a[7]), float(_a[8]))
        elif _a[:1] == ["perfil"]:
            perfil_no_blender(int(_a[1]), int(_a[2]), _a[3], _a[4], _a[5], _a[6])
    else:
        ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
        sub = ap.add_subparsers(dest="cmd")
        i = sub.add_parser("iniciar")
        i.add_argument("--horas", type=float)
        i.add_argument("--ate")
        i.add_argument("--perfil", default="final", choices=list(PERFIS))
        i.add_argument("cenas", nargs="*")
        p = sub.add_parser("parar")
        p.add_argument("--forcar", action="store_true")
        p.add_argument("--prazo", action="store_true")
        sub.add_parser("status")
        j = sub.add_parser("juntar")
        j.add_argument("saida", nargs="?")
        g = sub.add_parser("agendar")
        g.add_argument("quando")
        g.add_argument("horas")
        g.add_argument("perfil", nargs="?", default="final")
        sub.add_parser("tarefas")
        sub.add_parser("medir-perfis")
        a = ap.parse_args()
        if a.cmd == "iniciar":
            sys.exit(iniciar(a.horas, a.ate, a.perfil, a.cenas or None))
        elif a.cmd == "parar":
            sys.exit(parar(a.forcar, a.prazo))
        elif a.cmd == "status":
            status()
        elif a.cmd == "juntar":
            juntar(a.saida)
        elif a.cmd == "agendar":
            sys.exit(agendar(a.quando, a.horas, a.perfil))
        elif a.cmd == "tarefas":
            sys.exit(tarefas())
        elif a.cmd == "medir-perfis":
            sys.exit(medir_perfis())
        else:
            print(__doc__)
