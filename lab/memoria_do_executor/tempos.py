"""lab/memoria_do_executor (a B1 da rota nova): o tempo de cada classe de teste, antes e depois. Uso: python tempos.py <pasta xml antes> <pasta xml depois>"""
import glob, os, re, sys
sys.stdout.reconfigure(encoding='utf-8')
def ler(d):
    r = {}
    for f in glob.glob(os.path.join(d, 'TEST-*.xml')):
        m = re.search(r'<testsuite [^>]*?time="([0-9.]+)"', open(f, encoding='utf-8', errors='replace').read(3000))
        if m: r[os.path.basename(f)[5:-4].split('.')[-1]] = float(m.group(1))
    return r
a, d = ler(sys.argv[1]), ler(sys.argv[2])
print('soma antes %.1f min, depois %.1f min' % (sum(a.values()) / 60, sum(d.values()) / 60))
dif = sorted(((d.get(k, 0) - a.get(k, 0), k) for k in set(a) | set(d)), reverse=True)
for x, k in dif[:12]:
    print('%+7.1f s  %s (%.1f -> %.1f)' % (x, k, a.get(k, 0), d.get(k, 0)))
print('...')
for x, k in dif[-5:]:
    print('%+7.1f s  %s (%.1f -> %.1f)' % (x, k, a.get(k, 0), d.get(k, 0)))
