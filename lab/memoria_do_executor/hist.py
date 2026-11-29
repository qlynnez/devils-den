"""lab/memoria_do_executor (a B1 da rota nova): o resumo dos histogramas (hist-<pid>-<hhmmss>.txt): o vivo e as classes do mundo das Ruínas, por executor e por hora.
Uso: python hist.py <pasta da medida> [classe ...]"""
import glob, os, re, sys
sys.stdout.reconfigure(encoding='utf-8')
M = sys.argv[1]
CL = sys.argv[2:] or ['Rodovias', 'Povoados', 'PlantaDaMetropole', 'PlantaDaVila', 'Volume', 'Predio', 'Povoados$Povoado', 'Povoados$Trecho', 'Sinalizacao$Bloco', 'Sinalizacao$Pintura', '[D']
print('pid hora uptime vivoMB | ' + ' '.join(c.split('.')[-1] for c in CL))
for f in sorted(glob.glob(os.path.join(M, 'hist-*.txt')), key=lambda f: (f.split('-')[-2], f.split('-')[-1])):
    pid, hora = os.path.basename(f)[5:-4].split('-')
    t = open(f, encoding='utf-8', errors='replace').read()
    up = re.search(r'# uptime: ([\d.,]+) s', t); tot = re.search(r'Total\s+\d+\s+(\d+)', t)
    cont = {}
    for l in t.splitlines():
        p = l.split()
        if len(p) >= 4 and p[0].endswith(':'):
            nome = p[3]
            for c in CL:
                if nome == c or nome.endswith('.' + c):
                    cont[c] = int(p[1])
    print('%s %s %s %s | %s' % (pid, hora, up.group(1).split('.')[0] if up else '?', int(tot.group(1)) // 2**20 if tot else '?',
          ' '.join(str(cont.get(c, '-')) for c in CL)))
