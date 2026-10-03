# -*- coding: utf-8 -*-
"""ESPELHO DE SEGURANCA da memoria do Devils Den — uma via so', para fora do disco local.

Adaptado de `Ebinex King/lab/backup_memoria.py` em 03/10/2026.

*** POR QUE ISTO EXISTE ***

A memoria do projeto mora em `C:\\Users\\pedro\\.claude\\projects\\...\\memory\\`. Esse caminho
NAO esta' no OneDrive: vive num disco so', sem copia e sem versao. Um formato, um SSD morto ou
um `rm` errado levam tudo, inclusive o indice que orienta toda sessao nova.

*** ⚠ ISTO E' BACKUP, NAO E' A SEGUNDA COPIA ***

    a FONTE e' sempre `~/.claude/.../memory/`. O espelho e' SO' LEITURA.
    ninguem edita o espelho. ninguem le' o espelho para trabalhar.
    ele existe para o dia em que a fonte nao existir mais.

⚑ O espelho fica DENTRO do OneDrive (logo, com nuvem e historico de versoes) e FORA da pasta do
projeto (logo, invisivel para o t_docs e para qualquer busca no projeto: o mesmo conhecimento
nao aparece duas vezes). E em pasta propria: `_backup_memoria` ja' e' do Ebinex King.

*** COMO RODAR ***

    python lab/backup_memoria.py           espelha e diz o que mudou
    python lab/backup_memoria.py --seco     so' diz o que mudaria
"""
import hashlib
import io
import os
import shutil
import sys
from datetime import datetime

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

FONTE = os.path.join(os.path.expanduser("~"), ".claude", "projects",
                     "C--Users-pedro-OneDrive-Documentos-Claude-Code-Minecraft-Devils-Den", "memory")
DESTINO = os.path.join(os.path.expanduser("~"), "OneDrive", "Documentos", "Claude Code",
                       "_backup_memoria_devils_den")
SECO = "--seco" in sys.argv

AVISO = """# ⚠ ESPELHO DE SEGURANCA — NAO EDITE NADA AQUI

Esta pasta e' uma copia de MAO UNICA da memoria do projeto Devils Den,
`~/.claude/projects/C--Users-pedro-OneDrive-Documentos-Claude-Code-Minecraft-Devils-Den/memory/`,
feita por `lab/backup_memoria.py`.

- A FONTE e' a pasta original. E' la' que se le' e se escreve.
- Qualquer coisa editada aqui sera' SOBRESCRITA na proxima execucao, sem aviso.
- Este espelho existe para o dia em que a fonte nao existir mais, e nada alem disso.

ultima atualizacao: %s
"""


def sha(p):
    h = hashlib.sha1()
    with open(p, "rb") as f:
        for b in iter(lambda: f.read(65536), b""):
            h.update(b)
    return h.hexdigest()


if not os.path.isdir(FONTE):
    print(f"  *** a fonte nao existe: {FONTE}")
    sys.exit(1)

if not SECO:
    os.makedirs(DESTINO, exist_ok=True)

novos, mudados, iguais, apagados = [], [], [], []
fonte_nomes = set()
for nome in sorted(os.listdir(FONTE)):
    if not nome.endswith(".md"):
        continue
    fonte_nomes.add(nome)
    o, d = os.path.join(FONTE, nome), os.path.join(DESTINO, nome)
    if not os.path.exists(d):
        novos.append(nome)
    elif sha(o) != sha(d):
        mudados.append(nome)
    else:
        iguais.append(nome)
    if not SECO:
        shutil.copy2(o, d)

if os.path.isdir(DESTINO):
    for nome in sorted(os.listdir(DESTINO)):
        if nome.endswith(".md") and nome != "LEIA-ME.md" and nome not in fonte_nomes:
            apagados.append(nome)

print("=" * 76)
print(f"  ESPELHO DA MEMORIA {'(--seco: nada foi gravado)' if SECO else ''}")
print("=" * 76)
print(f"  fonte:   {FONTE}")
print(f"  espelho: {DESTINO}")
print()
print(f"  {len(novos):>4} novo(s)      {novos[:6]}{' …' if len(novos) > 6 else ''}")
print(f"  {len(mudados):>4} atualizado(s) {mudados[:6]}{' …' if len(mudados) > 6 else ''}")
print(f"  {len(iguais):>4} sem mudanca")
if apagados:
    # ⚠ NAO apaga sozinho: arquivo que sumiu da fonte pode ter sido removido de proposito OU
    # por acidente, e um backup que apaga junto nao e' backup. Quem decide e' o dono.
    print(f"\n  ⚠ {len(apagados)} arquivo(s) existem no espelho e NAO na fonte:")
    for a in apagados:
        print(f"       {a}")
    print("     (mantidos de proposito — backup que apaga junto nao e' backup)")

if not SECO:
    io.open(os.path.join(DESTINO, "LEIA-ME.md"), "w", encoding="utf-8").write(
        AVISO % datetime.now().strftime("%d/%m/%Y %H:%M"))
    print(f"\n  espelhados {len(fonte_nomes)} arquivos.")
