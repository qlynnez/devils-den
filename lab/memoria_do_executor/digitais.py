"""lab/memoria_do_executor (a B1 da rota nova): as digitais do build inteiro da pasta (as linhas "[medida]" com um número de 64 bits dos XML dos testes) contra a base do trem, pela
mesma chave do relatorio_do_trem.py (a classe e os números de 64 bits, na ordem; o tempo medido não conta).
Uso: python digitais.py <pasta de build> <base digitais-*.txt> <saída digitais-*.txt>"""
import glob, os, re, sys
import xml.etree.ElementTree as ET
sys.stdout.reconfigure(encoding='utf-8')
B, base, saida = sys.argv[1:4]
dig, casos, falhas = [], 0, []
for f in sorted(glob.glob(os.path.join(B, 'mods', '*', 'test-results', 'test', 'TEST-*.xml'))):
    raiz = ET.parse(f).getroot()
    casos += int(raiz.get('tests', 0))
    classe = raiz.get('name', '').split('.')[-1]
    for tc in raiz.iter('testcase'):
        for x in list(tc.iter('failure')) + list(tc.iter('error')):
            falhas.append('%s.%s' % (classe, tc.get('name')))
    for so in raiz.iter('system-out'):
        for l in (so.text or '').splitlines():
            if l.startswith('[medida]') and re.search(r'0x[0-9A-Fa-f]{12,16}', l):
                dig.append('%s: %s' % (classe, l.strip()))
dig = sorted(set(dig))
open(saida, 'w', encoding='utf-8', newline='\n').write('\n'.join(dig) + '\n')
chave = lambda l: l.split(':', 1)[0] + ' ' + ' '.join(x.upper() for x in re.findall(r'0x[0-9A-Fa-f]{12,16}', l))
antes = {chave(l): l.strip() for l in open(base, encoding='utf-8') if l.strip()}
agora = {chave(l): l for l in dig}
novas, sumidas = sorted(set(agora) - set(antes)), sorted(set(antes) - set(agora))
print('%d casos, %d falhas; %d digitais (a base: %d); %s' % (casos, len(falhas), len(dig), len(antes),
      'TODAS IGUAIS' if not novas and not sumidas else '%d novas, %d sumidas' % (len(novas), len(sumidas))))
for k in novas[:20]:
    print('  nova:', agora[k][:300])
for k in sumidas[:20]:
    print('  sumida:', antes[k][:300])
for f in falhas[:20]:
    print('  falha:', f)
