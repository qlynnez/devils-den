"""lab/memoria_do_executor (a B1 da rota nova): o resumo do log do GC de cada executor (gc-<pid>.log): quantos GC, o maior heap depois de um GC (o teto do vivo), o maior antes, os
GC completos por falta de espaço (o "Pause Full" que não veio do histograma) e o "To-space exhausted".
Uso: python gc.py <pasta da medida>"""
import glob, os, re, sys
sys.stdout.reconfigure(encoding='utf-8')
RX = re.compile(r'\[([\d.,]+)s\].*GC\(\d+\) (Pause .*?) (\d+)M->(\d+)M\((\d+)M\)')
for f in sorted(glob.glob(os.path.join(sys.argv[1], 'gc-*.log'))):
    n = 0; antes = depois = cap = 0; cheios = 0; esgotado = 0; ult = 0.0; depoisYoung = 0; nYoung = 0
    for l in open(f, encoding='utf-8', errors='replace'):
        if 'To-space exhausted' in l:
            esgotado += 1
        m = RX.search(l)
        if not m:
            continue
        n += 1
        ult = float(m.group(1).replace(',', '.'))
        a, d, c = int(m.group(3)), int(m.group(4)), int(m.group(5))
        antes, depois, cap = max(antes, a), max(depois, d), max(cap, c)
        if m.group(2).startswith('Pause Young'):
            depoisYoung = max(depoisYoung, d); nYoung += 1
        if m.group(2).startswith('Pause Full') and 'Heap Inspection' not in m.group(2):
            cheios += 1
    print('%s: %d GC (%d young) em %.0f s; o heap até %d MB; o maior antes de um GC %d MB; o maior depois %d MB (de um young, %d MB); '
          'GC completos por falta de espaço: %d; to-space exhausted: %d' % (os.path.basename(f), n, nYoung, ult, cap, antes, depois,
                                                                            depoisYoung, cheios, esgotado))
