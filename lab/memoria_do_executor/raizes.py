"""lab/memoria_do_executor (a B1 da rota nova, 28/11/2026): quem segura os objetos velhos de cada executor (o jdk.OldObjectSample do JFR com o caminho até a raiz).
Uso: python raizes.py <arquivo.jfr ou pasta> [mais]   (lê o `jfr print`; agrupa as amostras pelo campo estático que as segura)"""
import collections, glob, os, re, subprocess, sys
sys.stdout.reconfigure(encoding='utf-8')
arqs = []
for a in sys.argv[1:]:
    arqs += sorted(glob.glob(os.path.join(a, '*.jfr'))) if os.path.isdir(a) else [a]
for arq in arqs:
    txt = subprocess.run(['jfr', 'print', '--events', 'jdk.OldObjectSample', '--stack-depth', '64', arq],
                         capture_output=True, text=True, encoding='utf-8', errors='replace').stdout
    blocos = txt.split('jdk.OldObjectSample {')[1:]
    porRaiz = collections.Counter(); tipos = collections.defaultdict(collections.Counter); quem = collections.defaultdict(collections.Counter)
    exemplo = {}
    for b in blocos:
        m = re.search(r'object =\s*\[(.*?)\n  \]', b, re.S)
        cadeia = [l.strip() for l in (m.group(1).strip().splitlines() if m else []) if l.strip()]
        raiz = None
        for l in cadeia:
            k = re.match(r'(\S+) : java\.lang\.Class Class Name: (\S+)', l)
            if k:
                raiz = '%s.%s' % (k.group(2), k.group(1)); break
        if raiz is None:
            r = re.search(r'root = \{(.*?)\}', b, re.S)
            raiz = 'raiz ' + (' '.join(x.strip() for x in r.group(1).strip().splitlines()) if r else 'N/A')
        dom = next((re.split(r'[ \[]', l.split(' : ')[-1])[0] for l in cadeia if 'com.devilsden' in l), re.split(r'[ \[]', cadeia[0])[0] if cadeia else '?')
        pilha = re.search(r'stackTrace = \[(.*?)\n  \]', b, re.S)
        teste = next((re.sub(r'\(.*', '', l.strip()) for l in (pilha.group(1).splitlines() if pilha else []) if re.search(r'Test\b|Test\$', l) and 'junit' not in l), '?')
        porRaiz[raiz] += 1; tipos[raiz][dom] += 1; quem[raiz][teste.rsplit('.', 1)[0].split('.')[-1] if teste != '?' else '?'] += 1
        exemplo.setdefault(raiz, cadeia[:3] + ['…'] + cadeia[-3:] if len(cadeia) > 6 else cadeia)
    print('## %s: %d amostras' % (os.path.basename(arq), len(blocos)))
    for raiz, n in porRaiz.most_common(14):
        print('- %d  %s | os tipos: %s | quem alocou: %s' % (n, raiz, ', '.join('%s %d' % kv for kv in tipos[raiz].most_common(4)),
              ', '.join('%s %d' % kv for kv in quem[raiz].most_common(4))))
        print('    ' + ' <- '.join(exemplo[raiz])[:400])
