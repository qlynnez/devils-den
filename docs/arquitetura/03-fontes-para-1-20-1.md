---
title: As fontes de verdade para o Minecraft 1.20.1, em ordem de confiança
atualizado: 03/10/2026
cobre: lab/fonte_mc.py, o código gerado por genSources, o MCP mcmodding, a documentação online (Fabric docs 1.20.4, javadoc da Fabric API, wiki, Linkie, primers)
---

# Fontes para o 1.20.1

## O que é

Onde procurar como uma coisa funciona **no Minecraft 1.20.1**, sabendo que quase toda a
documentação de modding é de versões mais novas ([[../aprendizados/o-que-veio-depois-do-1-20-1]]).

## Como funciona — da mais confiável para a menos

| # | fonte | o que dá | nomes | conferido em 03/10/2026 |
|---|---|---|---|---|
| 1 | **o código do próprio jogo 1.20.1 e da Fabric API 0.92.12**, por `python lab/fonte_mc.py` | a verdade: toda classe e método que existe, com a implementação | Mojmap (os nossos) | 3.568 arquivos .java no jar comum do jogo, mais o jar só de cliente e os módulos da Fabric API |
| 2 | **o compilador**: gradlew.bat build no mod | decide se o código vale | — | funciona ([[02-anatomia-de-um-mod]]) |
| 3 | **mappings Parchment no MCP** (`search_mappings`, `get_class_details`) | nome exato, assinatura e nome dos parâmetros | Mojmap | cobre 1.20.1 |
| 4 | **javadoc da Fabric API 0.92.12+1.20.1**: maven.fabricmc.net/docs/fabric-api-0.92.12+1.20.1/ | a API do Fabric (eventos, registros, rede) na versão exata, com a explicação de cada método | **Yarn**: a página de ItemGroupEvents cita ItemGroup e net.minecraft.util.Identifier | no ar (HTTP 200) |
| 5 | **docs oficiais do Fabric para 1.20.4**: docs.fabricmc.net/1.20.4/develop/ | guia passo a passo, a versão mais próxima que existe | Mojmap, na página de item conferida | 31 páginas no MCP; não existe versão 1.20.1 do site (HTTP 404) |
| 6 | **wiki do Fabric**: wiki.fabricmc.net | tutoriais antigos, cada um marcado com uma versão | **Yarn**: traduzir ([[../aprendizados/yarn-nao-e-mojmap]]) | no ar |
| 7 | **Linkie**: linkie.shedaniel.dev | tradutor de nomes Yarn para Mojmap, por versão | os dois | no ar; nenhuma tradução testada ainda |
| 8 | **primers de porte**: docs.neoforged.net/primer/docs/VERSAO/ | o que **mudou** em cada versão: para saber o que **não** existe no 1.20.1 | Mojmap | no MCP, do 1.20.5 ao 26.3 |

O que o MCP tem de documentação Fabric, por versão (contado no banco em 03/10/2026, 1.351 páginas
no total): 278 de 1.21.10, 100 de 26.1.2, 95 de 1.21.11, 45 de 1.21.1, 31 de 1.20.4 e **nenhuma
marcada 1.20.1**.

### O código gerado (fonte 1)

- Gerado por gradlew.bat genSources em `lab/mod-teste/` (1 min 8 s em 03/10/2026). Fica em
  `lab/mod-teste/.gradle/loom-cache/minecraftMaven/`, fora do Git.
- Dois jars: **comum** (servidor e lógica compartilhada) e **só cliente** (telas, renderização).
  O `lab/fonte_mc.py` procura nos dois e diz de qual lado veio.
- O mesmo comando também gerou o código-fonte dos módulos da Fabric API 0.92.12, em
  `loom-cache/remapped_mods/`, **já traduzido para Mojmap**. Medido em 03/10/2026: o
  ItemGroupEvents local fala em CreativeModeTab, enquanto o javadoc online (fonte 4) fala em
  ItemGroup. O `lab/fonte_mc.py` procura nos dois e marca a origem: comum, cliente ou fabric-api.
- É código **decompilado**: os nomes de parâmetros saem genéricos (string, string2) e não há
  comentários da Mojang. Para nome de parâmetro, a fonte 3.

## Onde quebra, e como se percebe

- **"o código do Minecraft 1.20.1 não foi gerado"**: o cache `.gradle` do mod de teste foi
  apagado. Rodar genSources de novo.
- **"nenhuma classe chamada X"**: provavelmente é nome Yarn. Traduzir pela fonte 3 ou 7.
- **Página da documentação parece certa mas o código não compila**: era de outra versão. Voltar à
  fonte 1.

## O que conferir antes de mexer

- O cache vive dentro do mod de teste: apagar `lab/mod-teste/.gradle` apaga o código gerado (ele
  se refaz em cerca de 1 minuto).
- Se a versão da Fabric API no molde mudar, gerar de novo para o código bater.

Vizinhos: [[00-mapa]] · [[01-ambiente]] · [[02-anatomia-de-um-mod]]   Origem: [[mcp-mcmodding]] · [[fabric-1-20-1]]
