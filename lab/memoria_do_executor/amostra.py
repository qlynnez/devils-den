"""lab/memoria_do_executor (a B1 da rota nova, 28/11/2026): o histograma das classes (jcmd GC.class_histogram, depois de um GC completo) de
cada executor de testes a cada N segundos. Os executores são os que escreveram um gc-<pid>.log na pasta da medida (o medida.gradle). Grava
hist-<pid>-<hhmmss>.txt (as 70 classes de cima e o total) e, em mundos.log, as linhas das classes do mundo (o Rodovias, os Povoados, as
plantas, os volumes, o IndustriasDoMundo). Para com o arquivo <pasta>/parar. ⚠ Cada amostra força um GC completo: para a folga, só o log do
GC (o gc.py).
Uso: python amostra.py <pasta da medida> [segundos=150]"""
import datetime as dt, glob, os, re, subprocess, sys, time

M = sys.argv[1]
P = int(sys.argv[2]) if len(sys.argv) > 2 else 150
MUNDO = re.compile(r'(ruinas\.estrada\.Rodovias|povoado\.Povoados|PlantaDaMetropole|PlantaDaVila|cidade\.Volume|industria\.IndustriasDoMundo)$')
mortos = set()
while not os.path.exists(os.path.join(M, 'parar')):
    for f in glob.glob(os.path.join(M, 'gc-*.log')):
        pid = os.path.basename(f)[3:-4]
        if pid in mortos:
            continue
        up = subprocess.run(['jcmd', pid, 'VM.uptime'], capture_output=True, text=True, errors='replace').stdout
        m = re.search(r'([\d.,]+) s', up)
        if not m:
            mortos.add(pid)
            continue
        h = subprocess.run(['jcmd', pid, 'GC.class_histogram'], capture_output=True, text=True, errors='replace').stdout.splitlines()
        hora = dt.datetime.now().strftime('%H%M%S')
        with open(os.path.join(M, 'hist-%s-%s.txt' % (pid, hora)), 'w', encoding='utf-8') as s:
            s.write('# uptime: %s s\n' % m.group(1))
            s.write('\n'.join(h[:70] + ['...'] + h[-1:]) + '\n')
        with open(os.path.join(M, 'mundos.log'), 'a', encoding='utf-8') as s:
            s.write('== %s %s %s\n' % (hora, pid, h[-1].strip() if h else ''))
            s.write(''.join(l + '\n' for l in h if MUNDO.search(l.strip())))
    time.sleep(P)
