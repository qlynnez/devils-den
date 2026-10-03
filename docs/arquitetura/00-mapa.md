---
title: Arquitetura — a porta de entrada
atualizado: 03/10/2026
cobre: como o ambiente de desenvolvimento e os mods do Devils Den funcionam HOJE; também é a porta para os outros acervos
---

# Mapa da arquitetura

Comece aqui:
- "o que está instalado e onde?" → [[01-ambiente]];
- "como um mod é montado?" → [[02-anatomia-de-um-mod]];
- "como compilo os mods do pack?" → [[04-os-mods-do-pack]];
- "como vejo o mundo gerado?" → [[05-ferramentas-de-teste]];
- "como o mundo do Devils Den é gerado?" → [[06-o-chao-do-mundo]].

| documento | responde |
|---|---|
| [[01-ambiente]] | o que está instalado na máquina, onde, em que versão, e para que serve: os dois Javas, o MCP, o Minecraft, o CurseForge, o cofre e as ferramentas do `lab/` |
| [[02-anatomia-de-um-mod]] | o molde `lab/mod-teste`: arquivos, versões, como compilar, como abrir o jogo de teste, e onde quebra |
| [[03-fontes-para-1-20-1]] | onde procurar como algo funciona **no 1.20.1**: o código do jogo gerado localmente, o MCP, a documentação online, em ordem de confiança |
| [[04-os-mods-do-pack]] | o build com vários mods em `mods/`: versões, dependências entre os nossos mods, onde ficam os jars (fora do OneDrive) |
| [[05-ferramentas-de-teste]] | o `devilsden_dev`: roteiro automático, mapa visto de cima, contagem e fotos, ou seja, como o agente "vê" o mundo |
| [[06-o-chao-do-mundo]] | o mod Terra: o tipo de mundo, por que não há água, o relevo, os 5 biomas, os blocos novos, as árvores mortas e o "nenhum mob comum" |

## Estado em 03/10/2026

- **M0 (fundação) concluído:** `mods/` com núcleo, terra e as ferramentas de teste. Ver
  [[04-os-mods-do-pack]] e [[05-ferramentas-de-teste]].
- **M1 (o chão do mundo) feito, aguardando a aprovação do dono pelas fotos:** ver
  [[06-o-chao-do-mundo]].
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
