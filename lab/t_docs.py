# -*- coding: utf-8 -*-
"""TESTE — o segundo cerebro do Devils Den nao apodrece em silencio (03/10/2026).

Adaptado de `Ebinex King/lab/t_docs.py`, que ja' provou o metodo la'. A logica e' a mesma da
secao 6 do MANUAL-SEGUNDO-CEREBRO.md; o que mudou e' o que este projeto tem: codigo Java/Gradle
em vez de Python, a memoria em `~/.claude/projects/...`, e um cofre do Obsidian com juncoes.

*** O QUE REPROVA ***

  1. `[[link]]` para documento que nao existe (memoria tambem vale como alvo).
  2. documento de um acervo que a porta dele nao aponta.
  3. pasta de `docs/` fora da lista PASTAS, sem porta, ou `.md` solto na raiz de `docs/`.
  4. citacao `arquivo:linha` apontando para linha vazia ou comentario.
  5. menos de 85% dos trechos entre crases que parecem codigo existindo no repositorio.
  6. o mapa da arquitetura ou o CLAUDE.md sem caminho para algum acervo.
  7. memoria fora do `MEMORY.md`, linha do `MEMORY.md` para arquivo que nao existe, memoria sem
     data na descricao, documento sem `atualizado: DD/MM/AAAA`.
  8. (se o cofre existir) acervo sem juncao no cofre, ou fora do `000-INICIO.md`.

⚠ O QUE ESTE TESTE NAO FAZ: dizer se o texto esta' CERTO. Ele pega link quebrado, documento
orfao e codigo renomeado. A verdade do conteudo continua sendo conferir contra o build e o jogo.

*** COMO RODAR ***

    python lab/t_docs.py
    python lab/t_docs.py --raiz=X --mem=Y --cofre=Z     (usado por lab/t_docs_prova.py)
"""
import io
import os
import re
import sys

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass


def _arg(nome, padrao):
    for a in sys.argv[1:]:
        if a.startswith(f"--{nome}="):
            return a.split("=", 1)[1]
    return padrao


RAIZ = _arg("raiz", os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
MEM = _arg("mem", os.path.join(os.path.expanduser("~"), ".claude", "projects",
                               "C--Users-pedro-OneDrive-Documentos-Claude-Code-Minecraft-Devils-Den",
                               "memory"))
COFRE = _arg("cofre", os.path.join(os.path.expanduser("~"), "Obsidian", "DevilsDen"))
# ⚑ O MCP mcmodding e' citado nos documentos pelos nomes das ferramentas (`search_mappings`...).
# Eles nao existem no NOSSO codigo, mas existem no codigo do pacote instalado: incluir o pacote
# no corpo faz o teste pegar tambem o dia em que o MCP renomear uma ferramenta.
MCP_DIST = _arg("mcp", os.path.join(os.environ.get("APPDATA", ""), "npm", "node_modules",
                                    "mcmodding-mcp", "dist"))

# ⚑ 03/10/2026 — os acervos e as portas. Acervo fora desta lista nasce invisivel (licao do
# Ebinex King: `aprendizados/` existiu semanas sem ser lido porque nenhuma porta o abria).
#     arquitetura/   como o ambiente e os mods funcionam HOJE
#     aprendizados/  as licoes: essa ideia ja' tem resposta?
#     modpack/       os mods do pack, dependencias e conflitos (pergunta n.1 do dono)
#     lore/          o canon do universo — SOMENTE LEITURA para o agente
#     design/        o que o dono PEDIU, capitulo por capitulo, e o roteiro (03/10/2026)
#     video/         os videos para as redes: o documento de cada peca e onde fica o final (17/10/2026)
#     curseforge/    a publicacao do modpack na CurseForge: o pacote, o texto e o estado do envio (30/10/2026)
PASTAS = [("arquitetura", "00-mapa"), ("aprendizados", "00-indice"),
          ("modpack", "00-catalogo"), ("lore", "00-canone"), ("design", "00-capitulos"),
          ("video", "00-videos"), ("curseforge", "00-curseforge")]
# ⚠ `design/` descreve o que AINDA VAI existir (ids como areia_queimada, antes do codigo). Cobrar
# que esses trechos existam no codigo afundaria a taxa com falsos alarmes. Por isso o acervo fica
# fora da conferencia de trechos (so' dela: links, portas e datas continuam valendo).
SEM_CONFERENCIA_DE_TRECHOS = {"design"}

EXT_CIT = ("java", "py", "json", "gradle", "properties", "mjs")
RX_CIT = re.compile(r"([\w/\\.-]+\.(?:" + "|".join(EXT_CIT) + r")):(\d+)(?:-(\d+))?")
# ⚠ aceita as tres formas de link do Obsidian: [[doc]], [[doc#secao]] e [[doc#secao|rotulo]].
RX_LINK = re.compile(r"\[\[([^\]|#]+)(?:#[^\]|]*)?(?:\|[^\]]*)?\]\]")
# ⛑ licao herdada: um `[[link]]` DENTRO de crases e' exemplo de sintaxe, nao link.
RX_INLINE = re.compile(r"`[^`\n]*`")
RX_DATA = re.compile(r"\b\d{2}/\d{2}/\d{4}\b")

falhas = []


def conf(rot, ok):
    print(f"  {'OK ' if ok else '*** FALHOU'}  {rot}")
    if not ok:
        falhas.append(rot)


def ler(p):
    return io.open(p, encoding="utf-8", errors="replace").read()


def titulo(t):
    print("\n" + "=" * 78)
    print(t)
    print("=" * 78)


DOCS = os.path.join(RAIZ, "docs")
if not os.path.isdir(DOCS):
    print(f"  *** a pasta {DOCS} nao existe")
    sys.exit(1)

# ---------------------------------------------------------------------------------------------
titulo("TESTE — os acervos de docs/ e as portas")
nomes_pastas = {p for p, _ in PASTAS}
reais = sorted(d for d in os.listdir(DOCS) if os.path.isdir(os.path.join(DOCS, d))
               and not d.startswith("."))
for d in reais:
    conf(f"docs/{d}/ esta' na lista PASTAS deste teste", d in nomes_pastas)
soltos = [n for n in os.listdir(DOCS) if n.endswith(".md")]
conf("nenhum .md solto na raiz de docs/", not soltos)
for s in soltos:
    print(f"        {s}")

docs, nomes = [], set()
for pasta, porta in PASTAS:
    d = os.path.join(DOCS, pasta)
    if not os.path.isdir(d):
        conf(f"a pasta docs/{pasta}/ existe", False)
        continue
    conf(f"docs/{pasta}/ tem a porta {porta}.md", os.path.exists(os.path.join(d, porta + ".md")))
    for n in sorted(x for x in os.listdir(d) if x.endswith(".md")):
        talo = os.path.splitext(n)[0]
        docs.append((pasta, n, os.path.join(d, n)))
        nomes |= {talo, f"../{pasta}/{talo}", f"docs/{pasta}/{talo}", f"{pasta}/{talo}"}
print(f"  {len(docs)} documentos em {len(PASTAS)} acervos")

for pasta, nome, caminho in docs:
    m = re.search(r"^atualizado:\s*(\S+)", ler(caminho), re.M)
    conf(f"{pasta}/{nome} tem 'atualizado: DD/MM/AAAA'", bool(m and RX_DATA.fullmatch(m.group(1))))

# ---------------------------------------------------------------------------------------------
titulo("TESTE — a memoria e o MEMORY.md")
memorias = set()
if os.path.isdir(MEM):
    arqs = sorted(n for n in os.listdir(MEM) if n.endswith(".md") and n != "MEMORY.md")
    memorias = {os.path.splitext(n)[0] for n in arqs}
    nomes |= memorias
    indice_p = os.path.join(MEM, "MEMORY.md")
    conf("MEMORY.md existe", os.path.exists(indice_p))
    indice = ler(indice_p) if os.path.exists(indice_p) else ""
    for n in arqs:
        conf(f"MEMORY.md aponta para {n}", f"({n})" in indice)
        txt = ler(os.path.join(MEM, n))
        nm = re.search(r"^name:\s*(\S+)", txt, re.M)
        conf(f"{n}: name igual ao arquivo", bool(nm and nm.group(1) == os.path.splitext(n)[0]))
        ds = re.search(r"^description:\s*(.+)$", txt, re.M)
        conf(f"{n}: descricao com data", bool(ds and RX_DATA.search(ds.group(1))))
    for alvo in re.findall(r"\]\(([^)]+\.md)\)", indice):
        conf(f"MEMORY.md -> {alvo} existe", os.path.exists(os.path.join(MEM, alvo)))
    print(f"  {len(arqs)} memorias")
else:
    print(f"  (a pasta de memoria nao esta' nesta maquina: {MEM} — nao conferida)")

# ---------------------------------------------------------------------------------------------
titulo("TESTE — os [[links]] entre documentos")
quebrados, sem_video = [], []
# Num worktree esparso, a pasta docs/video/ fica fora (o teste da pasta acima ja' falha por isso): os links para ela nao se
# conferem e vao a' parte, para que um link quebrado de verdade nao se esconda atras deles (a juncao 34, 28/11/2026).
tem_video = os.path.isdir(os.path.join(DOCS, "video"))
for pasta, nome, caminho in docs:
    for m in RX_LINK.finditer(RX_INLINE.sub(" ", ler(caminho))):
        alvo = m.group(1).strip()
        if alvo not in nomes:
            if not tem_video and (alvo.startswith("../video/") or alvo.startswith("video/") or alvo.startswith("docs/video/")):
                sem_video.append(alvo)
            else:
                quebrados.append(f"{pasta}/{nome}: [[{m.group(1)}]]")
conf("nenhum link aponta para documento ou memoria que nao existe", not quebrados)
for q in quebrados[:10]:
    print(f"        {q}")
if len(quebrados) > 10:
    print(f"        ... e mais {len(quebrados) - 10}")
if sem_video:
    print(f"  (sem a pasta docs/video/ neste checkout: {len(sem_video)} links para ela nao conferidos)")

# ---------------------------------------------------------------------------------------------
titulo("TESTE — toda porta aponta para todos os documentos da sua pasta")
for pasta, porta in PASTAS:
    alvo = os.path.join(DOCS, pasta, porta + ".md")
    if not os.path.exists(alvo):
        continue
    txt = ler(alvo)
    for p2, d2, _ in docs:
        talo = os.path.splitext(d2)[0]
        if p2 == pasta and talo != porta:
            conf(f"{pasta}/{porta} aponta para [[{talo}]]", f"[[{talo}]]" in txt)

# ⚑ o mapa da arquitetura e o CLAUDE.md sao as duas entradas de TUDO: deles tem de sair o
# caminho para cada acervo, ou o acervo novo nasce invisivel.
mapa_p = os.path.join(DOCS, "arquitetura", "00-mapa.md")
mapa = ler(mapa_p) if os.path.exists(mapa_p) else ""
claude_p = os.path.join(RAIZ, "CLAUDE.md")
claude = ler(claude_p) if os.path.exists(claude_p) else ""
conf("CLAUDE.md existe", bool(claude))
for pasta, porta in PASTAS:
    if pasta != "arquitetura":
        conf(f"o mapa da arquitetura leva a docs/{pasta}/", f"../{pasta}/{porta}" in mapa)
    conf(f"o CLAUDE.md leva a docs/{pasta}/{porta}.md", f"docs/{pasta}/{porta}.md" in claude)

# ---------------------------------------------------------------------------------------------
titulo("TESTE — o corpo de codigo (para as duas conferencias seguintes)")
# ⚠ 18/10/2026 — o `.claude` guarda os worktrees das sessoes (copias inteiras do repositorio, ~148 mil
# arquivos): varrido, o teste levava ~5 min e ~3,9 GB, e um trecho apagado do codigo ainda "existia"
# na copia de outro ramo.
FORA = {".git", "build", ".gradle", "run", "docs", "out", "bin", "__pycache__", "node_modules",
        ".idea", ".obsidian", ".claude"}
EXT_CODIGO = (".java", ".py", ".gradle", ".properties", ".json", ".mjs", ".bat")
arquivos_codigo = {}
for base, subs, arqs in os.walk(RAIZ):
    subs[:] = [s for s in subs if s not in FORA]
    for n in arqs:
        # ⚠ o proprio teste fica fora do corpo: senao todo trecho citado aqui "existiria".
        if n.endswith(EXT_CODIGO) and not n.startswith("t_docs"):
            p = os.path.join(base, n)
            arquivos_codigo[os.path.relpath(p, RAIZ).replace("\\", "/")] = p
corpo = [ler(p) for p in arquivos_codigo.values()]
n_mcp = 0
if os.path.isdir(MCP_DIST):
    for base, _subs, arqs in os.walk(MCP_DIST):
        for n in arqs:
            if n.endswith(".js"):
                corpo.append(ler(os.path.join(base, n)))
                n_mcp += 1
CODIGO = "\n".join(corpo)
print(f"  {len(arquivos_codigo)} arquivos do projeto + {n_mcp} do pacote do MCP")

# ---------------------------------------------------------------------------------------------
titulo("TESTE — toda citacao arquivo:linha aponta para CODIGO")


def fonte(rel):
    rel = rel.replace("\\", "/")
    if rel in arquivos_codigo:
        return ler(arquivos_codigo[rel]).splitlines()
    cand = [p for r, p in arquivos_codigo.items() if r.endswith("/" + rel) or r == rel]
    return ler(cand[0]).splitlines() if len(cand) == 1 else None


sumidos, torto, total = [], [], 0
for pasta, nome, caminho in docs:
    for m in RX_CIT.finditer(ler(caminho)):
        total += 1
        L = fonte(m.group(1))
        ini = int(m.group(2))
        if L is None:
            sumidos.append(f"{pasta}/{nome}: {m.group(0)}")
        elif not (1 <= ini <= len(L)):
            torto.append(f"{pasta}/{nome}: {m.group(0)} — linha nao existe ({len(L)} linhas)")
        elif not L[ini - 1].strip():
            torto.append(f"{pasta}/{nome}: {m.group(0)} — linha VAZIA")
        elif L[ini - 1].strip().startswith(("#", "//", "/*", "*")):
            torto.append(f"{pasta}/{nome}: {m.group(0)} — comentario")
print(f"  {total} citacoes conferidas")
conf("nenhuma citacao aponta para arquivo inexistente (ou ambiguo)", not sumidos)
for s in sumidos[:8]:
    print(f"        {s}")
conf("nenhuma citacao aponta para comentario ou linha vazia", not torto)
for s in torto[:8]:
    print(f"        {s}")

# ---------------------------------------------------------------------------------------------
titulo("TESTE — os TRECHOS de codigo citados ainda existem")
RX_CRASE = re.compile(r"`([^`\n]{3,90})`")
RX_SO_NOME = re.compile(r"^(\w+)\(\)$")


def parece_codigo(s):
    """Prosa entre crases fica de fora; chamada, atribuicao e snake_case entram."""
    s = s.strip()
    if " " in s and not re.search(r"[=(\[]", s):
        return False
    return bool(re.search(r"\w\(|\w\s*=\s*\w|^\w+_\w+$|\[\"|\['", s))


def existe(t):
    """Elisao (`metodo(...)` confere o prefixo) e nome de funcao (`onInitialize()`)."""
    m = RX_SO_NOME.match(t)
    if m:
        return re.search(rf"\b{re.escape(m.group(1))}\s*\(", CODIGO) is not None
    for elipse in ("…", "..."):
        if elipse in t:
            prefixo = t.split(elipse)[0].rstrip()
            return bool(prefixo) and prefixo in CODIGO
    return t in CODIGO


testados, perdidos = 0, []
for pasta, nome, caminho in docs:
    if pasta in SEM_CONFERENCIA_DE_TRECHOS:
        continue
    for m in RX_CRASE.finditer(ler(caminho)):
        t = m.group(1).strip()
        if parece_codigo(t):
            testados += 1
            if not existe(t):
                perdidos.append((f"{pasta}/{nome}", t))
taxa = 100.0 * (testados - len(perdidos)) / testados if testados else 100.0
print(f"  {testados} trechos testados · {testados - len(perdidos)} achados · "
      f"{len(perdidos)} nao · {taxa:.1f}%")
# ⚠ Piso de 85% herdado do Ebinex King (medido la' em 16/09/2026). Aqui, em 03/10/2026, o
# acervo e' pequeno: um trecho perdido pesa muito. Se o piso gritar a toa, a correcao e' tirar a
# crase de prosa, nao baixar o piso.
PISO = 85.0
conf(f"taxa de trechos vivos acima de {PISO:.0f}% (hoje {taxa:.1f}%)", taxa >= PISO)
for nome, t in perdidos[:12]:
    print(f"     {nome:44s} {t[:60]}")

# ---------------------------------------------------------------------------------------------
titulo("TESTE — o cofre do Obsidian")
if os.path.isdir(COFRE):
    inicio_p = os.path.join(COFRE, "000-INICIO.md")
    conf("o cofre tem 000-INICIO.md", os.path.exists(inicio_p))
    inicio = ler(inicio_p) if os.path.exists(inicio_p) else ""
    for pasta, porta in PASTAS:
        conf(f"o cofre tem a pasta {pasta}/ (juncao)",
             os.path.exists(os.path.join(COFRE, pasta, porta + ".md")))
        conf(f"000-INICIO leva a {pasta}/{porta}", f"[[{pasta}/{porta}" in inicio)
    conf("o cofre tem a memoria (juncao)", os.path.exists(os.path.join(COFRE, "memoria", "MEMORY.md")))
    conf("000-INICIO leva a memoria/MEMORY", "[[memoria/MEMORY" in inicio)
    for m in RX_LINK.finditer(RX_INLINE.sub(" ", inicio)):
        alvo = m.group(1).strip()
        conf(f"000-INICIO: [[{alvo}]] existe no cofre",
             os.path.exists(os.path.join(COFRE, alvo + ".md")))
else:
    print(f"  (cofre nao encontrado em {COFRE} — nao conferido)")

print("\n" + "=" * 78)
if falhas:
    print(f"*** {len(falhas)} FALHA(S):")
    for f in falhas:
        print(f"    - {f}")
    sys.exit(1)
print("todos os casos passaram")
