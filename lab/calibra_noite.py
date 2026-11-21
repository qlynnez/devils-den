"""A calibração da noite (a V5 da Alpha jogável, pacote 2, 20/11/2026): lê os CSV das medidas e compara com as faixas da lista da V5.

O molde é a lição calibrar-biomas-pelo-clima-medido: medir no jogo, comparar com o alvo, trocar a linha do arquivo de dados. As faixas aqui
são as PROPOSTAS do plano da Alpha (2.1) e da lista da V5 (lista-v5.md); o medido no jogo vale e se anota no doc 21 (a seção 8).

Uso (só a biblioteca padrão):
  python lab/calibra_noite.py noites <pasta saida>        as noites medidas: cada saida/medida_*/noite.csv (o registro do diretor) e o
                                                         jogador.csv do jogador de teste ao lado; o resumo por noite contra as faixas
  python lab/calibra_noite.py sintetico <cacadas.csv>    o jogador sintético: a morte por caçada de cada política (com o intervalo de 95%
                                                         de Wilson), a curva da morte no tempo, o contato, os atordoamentos, a brecha
  python lab/calibra_noite.py presa <pasta saida>        o tempo presa: as linhas "presa" de todos os noite.csv (os segundos presa em cada
                                                         minuto de perseguição): o p95 por lugar e no todo, contra a meta (< 1 s)
  python lab/calibra_noite.py tique <pasta saida>        o custo do tique: os tique_resumo.csv lado a lado e a diferença contra o sem
  python lab/calibra_noite.py degraus [arquivo]          confere o degraus.csv (as mesmas regras do ParametrosDaNoite) e o imprime
  python lab/calibra_noite.py trocar N col=valor [...]   troca colunas da linha do degrau N no degraus.csv do mod (e confere de novo)
"""
import csv
import glob
import math
import os
import re
import statistics
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
DEGRAUS = os.path.join(AQUI, '..', 'mods', 'criaturas', 'src', 'main', 'resources', 'devilsden_criaturas', 'noite', 'degraus.csv')
COLUNAS = ['n', 'primeira_pista_min', 'primeira_pista_max', 'vultos_min', 'vultos_max', 'chance_de_cacada', 'cacada_min', 'cacada_max',
           'cacadoras', 'espreita']
METAS = {  # a morte por caçada (o plano, 2.1; PROPOSTA): (o mínimo, o máximo) em %
    'PARADO': (40, 70), 'CORREDOR': (10, 25), 'TOCHA': (0, 5), 'LUTADOR': (None, None), 'ENCAIXOTADO': (50, 100),
}  # o ENCAIXOTADO: a caixa ROMPIDA (a brecha) em ≥ 50% das noites da N5; o ✓ dele olha a brecha
SEGUNDO = 20
CACADAS_INICIO = 13000


def wilson(k, n, z=1.96):
    """O intervalo de 95% de Wilson de k sucessos em n (em %)."""
    if n == 0:
        return (0.0, 0.0)
    p = k / n
    d = 1 + z * z / n
    c = (p + z * z / (2 * n)) / d
    m = z * math.sqrt(p * (1 - p) / n + z * z / (4 * n * n)) / d
    return (100 * max(0.0, c - m), 100 * min(1.0, c + m))


def p95(v):
    """O p95 pelo posto mais perto (o menor que deixa 95% abaixo dele ou iguais), como o Quadros da E1."""
    if not v:
        return float('nan')
    o = sorted(v)
    i = max(0, min(len(o) - 1, math.ceil(0.95 * len(o)) - 1))
    return o[i]


def ler(caminho):
    with open(caminho, encoding='utf-8', newline='') as f:
        return list(csv.DictReader(f))


def num(s, padrao=None):
    try:
        return float(s)
    except (TypeError, ValueError):
        return padrao


# ---------------------------------------------------------------- as noites medidas

def noites(pasta):
    arquivos = sorted(glob.glob(os.path.join(pasta, '*', 'noite.csv')))
    if not arquivos:
        print(f'nenhum noite.csv em {pasta}/*/')
        return 1
    for arq in arquivos:
        nome = os.path.basename(os.path.dirname(arq))
        linhas = ler(arq)
        if not linhas:
            continue
        print(f'\n=== {nome} ({len(linhas)} linhas)')
        ev = {}
        for l in linhas:
            ev.setdefault(l['evento'], []).append(l)
        contagem = ', '.join(f'{k} {len(v)}' for k, v in sorted(ev.items(), key=lambda x: -len(x[1])))
        print(f'  os eventos: {contagem}')
        for p in ev.get('plano', [])[:1]:
            print(f'  o plano (degrau {p["degrau"]}): {p["detalhe"][:300]}')

        def rel(l):
            return int(l['relogio'])

        # o aviso da caçada conta como sinal (o contador do diretor, o "N sinais" do /dd criatura diretor, o conta assim)
        sinais = [l for l in linhas if l['evento'] in ('sinal', 'alarme_falso', 'aviso')]
        noite_sinais = [l for l in sinais if CACADAS_INICIO <= rel(l) <= 23459]
        primeira = min((rel(l) for l in linhas if l['evento'] in ('sinal', 'alarme_falso', 'pista', 'vulto')
                        and rel(l) >= CACADAS_INICIO), default=None)
        print(f'  os sinais: {len(sinais)} ({len(ev.get("alarme_falso", []))} falsos, {len(ev.get("aviso", []))} aviso; a faixa 4 a 8); a 1ª pista da noite '
              + (f'{(primeira - CACADAS_INICIO) / SEGUNDO:.0f} s depois das 13.000' if primeira else 'nenhuma'))
        vultos = ev.get('vulto', []) + ev.get('revelacao', [])
        if vultos:
            d = [num(l['distancia']) for l in vultos if num(l['distancia']) is not None]
            print(f'  os vultos: {len(vultos)} (a faixa 1 a 3), a {min(d):.1f} a {max(d):.1f} blocos' if d else f'  os vultos: {len(vultos)}')
        else:
            print('  os vultos: 0 (a faixa 1 a 3)')
        for l in ev.get('nascimento', []):
            print(f'  o nascimento: relógio {l["relogio"]} ({(rel(l) - CACADAS_INICIO) / SEGUNDO:.0f} s depois das 13.000), a {l["distancia"]} '
                  f'blocos, a luz {l["luz_bloco"]}/{l["luz_ceu"]} nos pés do jogador; {l["detalhe"][:160]}')
        for l in ev.get('contato', []):
            print(f'  o contato: relógio {l["relogio"]}, {l["detalhe"][:120]}')
        golpes = ev.get('golpe_virtual', [])
        if golpes:
            dano = sum(num(re.match(r'([\d.]+)', l['detalhe']).group(1), 0.0) for l in golpes if re.match(r'([\d.]+)', l['detalhe']))
            print(f'  os golpes virtuais: {len(golpes)} ({dano:.1f} de dano), o 1º no relógio {golpes[0]["relogio"]}')
        # a morte do modo passa pela morte do jogo (21/11/2026): a linha "morte" e, sem ela por perto, a "morte_sem_ela" do diretor
        for l in ev.get('morte_virtual', []) + ev.get('morte_cancelada', []) + ev.get('morte_sem_ela', []):
            print(f'  {l["evento"]}: relógio {l["relogio"]}, a fome {l["fome"]}; {l["detalhe"][:140]}')
        for k in ('atordoamento', 'volta', 'pista', 'enterrar', 'sumiu', 'medo', 'escuridao', 'brecha', 'sem_lugar'):
            if k in ev:
                print(f'  {k}: {len(ev[k])}' + (f' (o 1º: {ev[k][0]["detalhe"][:110]})' if k in ('atordoamento', 'brecha', 'sem_lugar') else ''))
        fomes = [int(l['fome']) for l in linhas if l['fome'] not in ('', '-1')]
        if fomes:
            print(f'  a fome: de {fomes[0]} a {fomes[-1]} (a menor {min(fomes)})')
        for l in ev.get('fim_da_noite', []):
            print(f'  o fim: {l["detalhe"][:200]}')
        jog = os.path.join(os.path.dirname(arq), 'jogador.csv')
        if os.path.exists(jog):
            j = ler(jog)
            ds = [num(l['distancia']) for l in j if l.get('alvo') not in ('', None, '-') and num(l['distancia']) is not None]
            acoes = {}
            for l in j:
                acoes[l['acao']] = acoes.get(l['acao'], 0) + 1
            print(f'  o jogador de teste: {len(j)} tiques; ' + ', '.join(f'{k} {v}' for k, v in sorted(acoes.items(), key=lambda x: -x[1]))
                  + (f'; a distância dela de {min(ds):.1f} a {max(ds):.1f} (a média {statistics.mean(ds):.1f})' if ds else '; nunca teve alvo'))
    return 0


# ---------------------------------------------------------------- o jogador sintético

def sintetico(caminho):
    linhas = ler(caminho)
    if not linhas:
        print(f'{caminho} vazio')
        return 1
    grupos = {}
    for l in linhas:
        k = (l['politica'], int(l['saber']))
        grupos.setdefault(k, []).append(l)
    print(f'{len(linhas)} caçadas em {len(grupos)} grupos (a janela da caçada: até a 1ª morte virtual ou o fim da rodada)')
    print('| a política | o saber | as caçadas | morreu | % (o IC 95%) | a meta | até 60 s | até 120 s | até 180 s | a mediana até morrer | '
          'o contato (mediana) | atordoou | a brecha |')
    print('|---|---|---|---|---|---|---|---|---|---|---|---|---|')
    def ordem(x):
        base = x[0][0].split('_')[0]
        return (list(METAS).index(base) if base in METAS else 9, x[0][0], x[0][1])

    for (pol, saber), g in sorted(grupos.items(), key=ordem):
        validas = [l for l in g if l['desfecho'] != 'SEM_CRIATURA']
        n = len(validas)
        mortes = [l for l in validas if l['desfecho'] == 'MORREU']
        k = len(mortes)
        lo, hi = wilson(k, n)
        tm = [num(l['t_morte_s']) for l in mortes if num(l['t_morte_s']) is not None]
        ate = [sum(1 for t in tm if t <= s) for s in (60, 120, 180)]
        contato = [num(l['t_contato_s']) for l in validas if num(l['t_contato_s']) is not None]
        atord = sum(1 for l in validas if int(l['atordoamentos'] or 0) > 0)
        brecha = [num(l['brecha_s']) for l in validas if num(l['brecha_s']) is not None]
        mn, mx = METAS.get(pol.split('_')[0], (None, None))
        meta = '-' if mn is None else f'{mn} a {mx}%'
        # o encaixotado: a meta é a caixa ROMPIDA (a brecha), não a morte
        medida = 100 * (len(brecha) if pol.startswith('ENCAIXOTADO') else k) / max(1, n)
        dentro = '' if mn is None or n == 0 else (' ✓' if mn <= medida <= mx else ' ✗')
        celulas = [pol, str(saber or 'sabe'), str(n), str(k), f'{100 * k / max(1, n):.0f}%{dentro} ({lo:.0f} a {hi:.0f})', meta]
        celulas += [f'{100 * a / max(1, n):.0f}%' for a in ate]
        celulas.append(f'{statistics.median(tm):.0f} s' if tm else '-')
        celulas.append(f'{statistics.median(contato):.0f} s ({len(contato)})' if contato else '-')
        celulas.append(str(atord))
        celulas.append(f'{len(brecha)} de {n}, a mediana {statistics.median(brecha):.0f} s' if brecha else '-')
        print('| ' + ' | '.join(celulas) + ' |')
        sem = len(g) - n
        if sem:
            print(f'  ({pol}: {sem} rodadas sem criatura, fora da conta)')
    return 0


# ---------------------------------------------------------------- o tempo presa

def presa(pasta):
    arquivos = sorted(glob.glob(os.path.join(pasta, '*', 'noite.csv'))) if os.path.isdir(pasta) else [pasta]
    por = {}
    todos = []
    lugar_de = {}
    for arq in arquivos:
        for l in ler(arq):
            if l['evento'] == 'presa':
                m = re.match(r'(\d+) s presa no minuto (\d+)', l['detalhe'])
                if not m:
                    continue
                s = int(m.group(1))
                semente = re.search(r'a semente (-?\d+)', l['detalhe'])
                chave = lugar_de.get(semente.group(1) if semente else '', os.path.basename(os.path.dirname(arq)))
                por.setdefault(chave, []).append(s)
                todos.append(s)
            elif l['evento'] == 'nascimento':
                semente = re.search(r'semente (-?\d+)', l['detalhe'])
                if semente:
                    lugar_de[semente.group(1)] = f'relógio {l["relogio"]} ({l["dia"]})'
    if not todos:
        print('nenhuma linha "presa" (o modo de medida ligado e ao menos 1 minuto de perseguição?)')
        return 1
    print(f'{len(todos)} minutos de perseguição; os segundos presa por minuto: o p95 {p95(todos)}, a média {statistics.mean(todos):.2f}, '
          f'o pior {max(todos)} (a meta PROPOSTA: o p95 < 1 s)')
    for k, v in por.items():
        print(f'  {k}: {len(v)} minutos, o p95 {p95(v)}, o pior {max(v)}')
    return 0


# ---------------------------------------------------------------- o custo do tique

def tique(pasta):
    arquivos = sorted(glob.glob(os.path.join(pasta, '*', 'tique_resumo.csv')))
    if not arquivos:
        print(f'nenhum tique_resumo.csv em {pasta}/*/')
        return 1
    res = [ler(a)[0] for a in arquivos]
    base = next((r for r in res if r['nome'].endswith('_sem')), None)
    print('| a medida | os tiques | a média (ms) | a mediana | o p95 | o p99 | o pior | as criaturas | a média menos a do sem |')
    print('|---|---|---|---|---|---|---|---|---|')
    for r in res:
        dif = '' if base is None else f'{num(r["media_ms"]) - num(base["media_ms"]):+.2f} ms'
        print(f'| {r["nome"]} | {r["tiques"]} | {num(r["media_ms"]):.2f} | {num(r["mediana_ms"]):.2f} | {num(r["p95_ms"]):.2f} | '
              f'{num(r["p99_ms"]):.2f} | {num(r["pior_ms"]):.2f} | {num(r["criaturas_media"]):.1f} | {dif} |')
    return 0


# ---------------------------------------------------------------- o arquivo dos degraus

def ler_degraus(caminho=DEGRAUS):
    comentarios, dados = [], []
    with open(caminho, encoding='utf-8') as f:
        for bruta in f:
            l = bruta.rstrip('\r\n')
            (comentarios if (not l.strip() or l.strip().startswith('#')) and not dados else dados).append(l)
    return comentarios, dados


def conferir_degraus(dados):
    linhas = [l for l in dados if l.strip() and not l.strip().startswith('#')]
    if not linhas or linhas[0].replace(' ', '') != ','.join(COLUNAS):
        raise ValueError(f'o cabeçalho devia ser {",".join(COLUNAS)}')
    tabela = []
    for i, l in enumerate(linhas[1:], start=1):
        c = [x.strip() for x in l.split(',')]
        if len(c) != 10:
            raise ValueError(f'o degrau {i}: 10 colunas, achou {len(c)}')
        d = dict(zip(COLUNAS, c))
        if int(d['n']) != i:
            raise ValueError(f'o degrau {d["n"]} fora da ordem (esperava {i})')
        for a, b in (('primeira_pista_min', 'primeira_pista_max'), ('vultos_min', 'vultos_max'), ('cacada_min', 'cacada_max')):
            if not 0 <= int(d[a]) <= int(d[b]):
                raise ValueError(f'o degrau {i}: {a} acima de {b} (ou negativo)')
        if not 0.0 <= float(d['chance_de_cacada']) <= 1.0:
            raise ValueError(f'o degrau {i}: a chance fora de 0 a 1')
        if not 0 <= int(d['cacadoras']) <= 3:
            raise ValueError(f'o degrau {i}: as caçadoras fora de 0 a 3')
        if d['espreita'].lower() not in ('sim', 'nao'):
            raise ValueError(f'o degrau {i}: a espreita é sim ou nao')
        if CACADAS_INICIO + int(d['cacada_max']) * SEGUNDO > 22500:
            raise ValueError(f'o degrau {i}: a caçada depois das 22.500')
        tabela.append(d)
    return tabela


def degraus(caminho=DEGRAUS):
    _, dados = ler_degraus(caminho)
    tabela = conferir_degraus(dados)
    print(f'{caminho}: {len(tabela)} degraus, conferidos')
    for d in tabela:
        print('  ' + ', '.join(f'{k} {v}' for k, v in d.items()))
    return 0


def trocar(n, pares, caminho=DEGRAUS):
    comentarios, dados = ler_degraus(caminho)
    linhas = [l for l in dados if l.strip() and not l.strip().startswith('#')]
    cab, resto = linhas[0], linhas[1:]
    c = [x.strip() for x in resto[n - 1].split(',')]
    antes = ','.join(c)
    for par in pares:
        k, v = par.split('=', 1)
        c[COLUNAS.index(k)] = v
    resto[n - 1] = ','.join(c)
    conferir_degraus([cab] + resto)
    with open(caminho, 'w', encoding='utf-8', newline='\n') as f:
        f.write('\n'.join(comentarios + [cab] + resto) + '\n')
    print(f'o degrau {n}: {antes}  →  {resto[n - 1]}')
    return 0


def main(a):
    try:
        sys.stdout.reconfigure(encoding='utf-8')
    except (AttributeError, ValueError):
        pass
    if len(a) < 2 and not (a and a[0] == 'degraus'):
        print(__doc__)
        return 2
    op = a[0]
    if op == 'noites':
        return noites(a[1])
    if op == 'sintetico':
        return sintetico(a[1])
    if op == 'presa':
        return presa(a[1])
    if op == 'tique':
        return tique(a[1])
    if op == 'degraus':
        return degraus(a[1] if len(a) > 1 else DEGRAUS)
    if op == 'trocar':
        return trocar(int(a[1]), a[2:])
    print(__doc__)
    return 2


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
