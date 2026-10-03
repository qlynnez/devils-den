---
title: Arquitetura — a porta de entrada
atualizado: 03/10/2026
cobre: como o ambiente de desenvolvimento e os mods do Devils Den funcionam HOJE; também é a porta para os outros acervos
---

# Mapa da arquitetura

Comece aqui. Se a pergunta é "o que está instalado e onde?", vá para [[01-ambiente]]. Se é "como
um mod nosso é montado e compilado?", vá para [[02-anatomia-de-um-mod]].

| documento | responde |
|---|---|
| [[01-ambiente]] | o que está instalado na máquina, onde, em que versão, e para que serve: os dois Javas, o MCP, o Minecraft, o CurseForge, o cofre e as ferramentas do `lab/` |
| [[02-anatomia-de-um-mod]] | o molde `lab/mod-teste`: arquivos, versões, como compilar, como abrir o jogo de teste, e onde quebra |
| [[03-fontes-para-1-20-1]] | onde procurar como algo funciona **no 1.20.1**: o código do jogo gerado localmente, o MCP, a documentação online, em ordem de confiança |

## Estado em 03/10/2026

- **Nenhum mod do Devils Den existe ainda.** Só o mod de teste, que prova que o ambiente
  compila e carrega no jogo.
- **O pack está vazio**: ver [[../modpack/00-catalogo]].
- Plataforma fechada: Fabric + Minecraft 1.20.1 ([[fabric-1-20-1]]).

## Os outros acervos

| acervo | responde | porta |
|---|---|---|
| aprendizados | "essa ideia já tem resposta?" | [[../aprendizados/00-indice]] |
| modpack | "esse mod conflita? o que muda se adicionar X?" | [[../modpack/00-catalogo]] |
| lore | "o que é o mundo do Devils Den?" (somente leitura) | [[../lore/00-canone]] |
| design | "o que o dono pediu? o que falta? em que ordem?" | [[../design/00-capitulos]] |
| memória | "o que foi decidido, e por quê?" | `MEMORY.md` em `C:\Users\pedro\.claude\projects\C--Users-pedro-OneDrive-Documentos-Claude-Code-Minecraft-Devils-Den\memory\`, fora do projeto. Link como [[fabric-1-20-1]], sem pasta, é memória |
