# -*- coding: utf-8 -*-
"""PROVA — o t_docs.py REPROVA quando deve (03/10/2026).

Secao 6 do manual: "antes de confiar no teste, prove que ele reprova". Um teste que passa sem
conferir nada e' pior que nao ter teste, porque da' falsa seguranca.

Como funciona: copia o projeto (sem build/, .gradle/, run/, .git/), a memoria e o cofre para uma
pasta temporaria. Para cada defeito, faz uma copia limpa, PLANTA o defeito nela, roda o t_docs
apontado para a copia e confere duas coisas: que ele saiu com erro, e que a falha e' a ESPERADA
(nao outra qualquer). Os arquivos reais nunca sao tocados.

    python lab/t_docs_prova.py
"""
import io
import os
import re
import shutil
import stat
import subprocess
import sys
import tempfile

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

AQUI = os.path.dirname(os.path.abspath(__file__))
RAIZ = os.path.dirname(AQUI)
MEM = os.path.join(os.path.expanduser("~"), ".claude", "projects",
                   "C--Users-pedro-OneDrive-Documentos-Claude-Code-Minecraft-Devils-Den", "memory")
COFRE = os.path.join(os.path.expanduser("~"), "Obsidian", "DevilsDen")
FORA = shutil.ignore_patterns(".git", "build", ".gradle", "run", "__pycache__", ".obsidian")


def ler(p):
    return io.open(p, encoding="utf-8").read()


def apagar(p):
    """rmtree que aguenta arquivo somente-leitura. ⛑ 03/10/2026: arquivos copiados do OneDrive
    chegam com atributo de leitura e o rmtree comum para com 'Acesso negado' (WinError 5)."""
    def destrava(func, alvo, _exc):
        os.chmod(alvo, stat.S_IWRITE)
        func(alvo)
    shutil.rmtree(p, onexc=destrava)


def gravar(p, txt):
    os.makedirs(os.path.dirname(p), exist_ok=True)
    io.open(p, "w", encoding="utf-8").write(txt)


def linha_que(caminho, cond):
    """O numero (1-based) da primeira linha do arquivo que satisfaz cond."""
    for i, l in enumerate(ler(caminho).splitlines(), 1):
        if cond(l.strip()):
            return i
    raise RuntimeError(f"nenhuma linha serve em {caminho}")


def preparar(base):
    """Copia limpa: projeto, memoria e um cofre com PASTAS COPIADAS no lugar das juncoes."""
    proj, mem, cofre = (os.path.join(base, x) for x in ("proj", "mem", "cofre"))
    shutil.copytree(RAIZ, proj, ignore=FORA)
    shutil.copytree(MEM, mem)
    os.makedirs(cofre)
    shutil.copy2(os.path.join(COFRE, "000-INICIO.md"), cofre)
    for p in os.listdir(os.path.join(proj, "docs")):
        shutil.copytree(os.path.join(proj, "docs", p), os.path.join(cofre, p))
    shutil.copytree(mem, os.path.join(cofre, "memoria"))
    return proj, mem, cofre


def rodar(proj, mem, cofre):
    r = subprocess.run([sys.executable, os.path.join(proj, "lab", "t_docs.py"), f"--raiz={proj}",
                        f"--mem={mem}", f"--cofre={cofre}"], capture_output=True, text=True,
                       encoding="utf-8", errors="replace")
    return r.returncode, [l for l in r.stdout.splitlines() if "*** FALHOU" in l]


# Cada defeito: (nome, funcao que planta, trecho que TEM de aparecer numa linha de falha)
def d_link(p, m, c):
    a = os.path.join(p, "docs", "lore", "00-canone.md")
    gravar(a, ler(a) + "\nVer [[documento-que-nao-existe]].\n")


def d_orfao(p, m, c):
    gravar(os.path.join(p, "docs", "aprendizados", "licao-orfa.md"),
           "---\ntitle: orfa\natualizado: 03/10/2026\n---\nNinguem aponta para mim.\n")


def d_pasta_fora(p, m, c):
    gravar(os.path.join(p, "docs", "acervo-novo", "00-porta.md"),
           "---\ntitle: x\natualizado: 03/10/2026\n---\n")


def d_solto(p, m, c):
    gravar(os.path.join(p, "docs", "solto.md"), "arquivo solto na raiz de docs\n")


def d_sem_data(p, m, c):
    a = os.path.join(p, "docs", "modpack", "00-catalogo.md")
    gravar(a, re.sub(r"^atualizado:.*$", "atualizado: ontem", ler(a), count=1, flags=re.M))


def d_cit_vazia(p, m, c):
    alvo = os.path.join(p, "lab", "mod-teste", "build.gradle")
    n = linha_que(alvo, lambda l: l == "")
    a = os.path.join(p, "docs", "arquitetura", "02-anatomia-de-um-mod.md")
    gravar(a, ler(a) + f"\nVer `lab/mod-teste/build.gradle:{n}`.\n")


def d_cit_comentario(p, m, c):
    alvo = os.path.join(p, "lab", "mod-teste", "build.gradle")
    n = linha_que(alvo, lambda l: l.startswith("//"))
    a = os.path.join(p, "docs", "arquitetura", "02-anatomia-de-um-mod.md")
    gravar(a, ler(a) + f"\nVer `lab/mod-teste/build.gradle:{n}`.\n")


def d_codigo_sumiu(p, m, c):
    # o codigo mudou e a documentacao nao: o modo real de apodrecimento em massa.
    # ⛑ 03/10/2026 — apagar so' o lab/mod-teste deixou de derrubar a taxa: com o mods/ no ar, os
    # mesmos trechos (toolchain, mappings) existem nos dois lugares. A prova acusou o defeito fraco.
    apagar(os.path.join(p, "lab", "mod-teste"))
    apagar(os.path.join(p, "mods"))


def d_mem_fora_indice(p, m, c):
    gravar(os.path.join(m, "memoria-nova.md"), "---\nname: memoria-nova\n"
           "description: 03/10/2026 — teste\nmetadata:\n  type: project\n---\nx\n")


def d_mem_sem_data(p, m, c):
    a = os.path.join(m, "nada-publicado-ainda.md")
    gravar(a, re.sub(r"^description:.*$", "description: sem data nenhuma", ler(a), count=1,
                     flags=re.M))


def d_indice_fantasma(p, m, c):
    a = os.path.join(m, "MEMORY.md")
    gravar(a, ler(a) + "- [Fantasma](fantasma.md) — nao existe\n")


def d_claude_sem_porta(p, m, c):
    a = os.path.join(p, "CLAUDE.md")
    gravar(a, ler(a).replace("docs/modpack/00-catalogo.md", "docs/modpack/"))


def d_mapa_sem_acervo(p, m, c):
    a = os.path.join(p, "docs", "arquitetura", "00-mapa.md")
    gravar(a, ler(a).replace("[[../lore/00-canone]]", "a lore"))


def d_cofre_sem_juncao(p, m, c):
    apagar(os.path.join(c, "modpack"))


DEFEITOS = [
    ("link para documento inexistente", d_link, "nenhum link aponta"),
    ("documento que a porta nao aponta", d_orfao, "aponta para [[licao-orfa]]"),
    ("pasta de docs/ fora da lista", d_pasta_fora, "docs/acervo-novo/ esta' na lista"),
    (".md solto na raiz de docs/", d_solto, "nenhum .md solto"),
    ("documento sem data absoluta", d_sem_data, "00-catalogo.md tem 'atualizado"),
    ("citacao para linha vazia", d_cit_vazia, "comentario ou linha vazia"),
    ("citacao para comentario", d_cit_comentario, "comentario ou linha vazia"),
    ("codigo citado sumiu (mod apagado)", d_codigo_sumiu, "taxa de trechos vivos"),
    ("memoria fora do MEMORY.md", d_mem_fora_indice, "MEMORY.md aponta para memoria-nova.md"),
    ("memoria sem data na descricao", d_mem_sem_data, "nada-publicado-ainda.md: descricao com data"),
    ("MEMORY.md aponta para arquivo inexistente", d_indice_fantasma, "fantasma.md existe"),
    ("CLAUDE.md sem a porta de um acervo", d_claude_sem_porta, "CLAUDE.md leva a docs/modpack"),
    ("mapa sem caminho para um acervo", d_mapa_sem_acervo, "leva a docs/lore/"),
    ("cofre sem a juncao de um acervo", d_cofre_sem_juncao, "o cofre tem a pasta modpack/"),
]

print("=" * 78)
print(f"PROVA — o t_docs reprova cada um dos {len(DEFEITOS)} defeitos plantados")
print("=" * 78)
ruins = []
with tempfile.TemporaryDirectory(ignore_cleanup_errors=True) as tmp:
    limpa = os.path.join(tmp, "limpa")
    proj, mem, cofre = preparar(limpa)
    cod, f = rodar(proj, mem, cofre)
    ok = cod == 0 and not f
    print(f"  {'OK ' if ok else '*** FALHOU'}  a copia LIMPA passa (sem isso, a prova nao prova nada)")
    if not ok:
        print("\n".join(f"        {x}" for x in f[:10]))
        sys.exit(1)
    for i, (nome, plantar, esperado) in enumerate(DEFEITOS):
        caso = os.path.join(tmp, f"caso{i:02d}")
        shutil.copytree(limpa, caso, symlinks=False)
        p, m, c = (os.path.join(caso, x) for x in ("proj", "mem", "cofre"))
        plantar(p, m, c)
        cod, f = rodar(p, m, c)
        pegou = cod != 0 and any(esperado in x for x in f)
        print(f"  {'OK ' if pegou else '*** FALHOU'}  {nome}: "
              f"{'reprovou com a falha esperada' if pegou else 'NAO pegou'}")
        if not pegou:
            ruins.append(nome)
            print(f"        saida={cod}, falhas={f[:3]}")

print("\n" + "=" * 78)
if ruins:
    print(f"*** o t_docs deixou passar {len(ruins)} defeito(s): {ruins}")
    sys.exit(1)
print(f"o t_docs pegou todos os {len(DEFEITOS)} defeitos")
