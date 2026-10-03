---
title: Nossos mods usam nomes Mojmap; tutorial com Identifier é Yarn
atualizado: 03/10/2026
forca: FORTE
tema: fontes
responde: "copiei do tutorial e não compila" · "Identifier ou ResourceLocation?" · "por que o nome da classe é diferente do wiki?"
---

## A regra
O template oficial Fabric 1.20.1 usa os **nomes oficiais da Mojang (Mojmap)**, pela linha
`mappings loom.officialMojangMappings()` do `build.gradle`. Os tutoriais antigos do wiki do
Fabric usam **Yarn**, outro dicionário de nomes para as mesmas classes. Código de tutorial Yarn
precisa ser **traduzido** antes de entrar num mod nosso.

## O que foi medido
03/10/2026:
- O MCP devolveu o tutorial `wiki.fabricmc.net/tutorial:items` com nomes Yarn:
  Item.Settings, FabricItemSettings, Registries.ITEM, Identifier.of / new Identifier.
- O mod de teste usa os nomes Mojmap equivalentes e foi isso que o compilador aceitou
  (resultado do build em [[../arquitetura/02-anatomia-de-um-mod]]).

Traduções **confirmadas pelo compilador** neste projeto:

| Yarn (tutorial) | Mojmap (nosso código) |
|---|---|
| Identifier | ResourceLocation, com `new ResourceLocation(MOD_ID, path)` |
| Registries.ITEM | BuiltInRegistries.ITEM |
| Item.Settings | Item.Properties |

## Como usar
- Viu Identifier, Registries, Item.Settings, Text, BlockPos com outro nome: é Yarn. Traduza.
- Para traduzir um nome que não está na tabela, use `search_mappings` ou `get_class_details` do
  MCP com a versão 1.20.1. O banco Parchment tem os nomes Mojmap.
- Toda tradução nova que o compilador aceitar entra nesta tabela.

## Os limites
- Só as três linhas da tabela foram confirmadas pelo compilador. O resto é para conferir.
- FabricItemSettings é uma classe da Fabric API, não um nome Yarn do jogo. O próprio tutorial diz
  que ela deixou de ser usada a partir do 1.20.5. Se ela existe na Fabric API 0.92.12 para 1.20.1
  **não foi testado**; Item.Properties funcionou e basta.
- A partir do Minecraft 26.1 o jogo não é mais ofuscado e a documentação nova do Fabric usa os
  nomes da Mojang. Por isso a documentação 26.x se parece mais com o nosso código, mas a API
  mudou muito (ver [[mcp-devolve-a-versao-mais-nova]]).

## De onde veio
[[mcp-mcmodding]] · [[fabric-1-20-1]] · `lab/mod-teste/build.gradle` e a classe DevilsDenTeste
