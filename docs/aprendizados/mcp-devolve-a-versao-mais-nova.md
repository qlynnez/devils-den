---
title: A busca de docs do MCP devolve a versão mais nova primeiro
atualizado: 03/10/2026
forca: FORTE
tema: fontes
responde: "o MCP mostrou esse código, posso usar?" · "por que o exemplo da documentação não compila?"
---

## A regra
A busca de documentação do MCP mcmodding devolve primeiro as páginas da versão mais nova (26.x) e
não tem filtro de versão. Todo resultado se lê olhando o campo **Minecraft Version**. Se não for
1.20.1, o código é pista de conceito, não receita.

## O que foi medido
03/10/2026, mcmodding-mcp 0.5.0, banco de docs de 27/09/2026:
- busca `search_fabric_docs` por "creating your first item register item settings", categoria
  items: dos 10 resultados, 8 eram Fabric **26.1.2**, 1 era NeoForge 1.21.11 e 1 NeoForge 1.20.4.
  **Nenhum era 1.20.1.**
- a ferramenta de busca só aceita `query` e `category`; não há parâmetro de versão.
- `get_example` aceita `minecraft_version`, mas "register item" com 1.20.1 voltou
  "No code examples found".
- a API do 26.x é outra: os resultados usavam Item.Properties().humanoidArmor e ArmorType, que
  não existem no 1.20.1 (pelo conhecimento do agente, não testado aqui).

## Como usar
1. Usar a documentação para entender o **conceito** (o que registrar, em que ordem, qual evento).
2. Tirar o **nome exato** da classe ou método de `search_mappings` ou `get_class_details`,
   passando a versão 1.20.1. O banco Parchment cobre 1.20.1 com nomes Mojmap.
3. Deixar o **compilador** decidir: `gradlew.bat build` no mod. Compilou no 1.20.1, vale.
4. Se o código vier do wiki antigo, ele está em Yarn: ver [[yarn-nao-e-mojmap]].

## Os limites
- A ordem dos resultados foi medida numa consulta de itens. Mas a contagem do banco inteiro
  (03/10/2026) confirma o quadro: de 1.351 páginas, **nenhuma** é Fabric marcada 1.20.1, e a mais
  próxima é a documentação Fabric 1.20.4, com 31 páginas. As fontes certas para o 1.20.1 estão em
  [[../arquitetura/03-fontes-para-1-20-1]]; o que mudou depois, em [[o-que-veio-depois-do-1-20-1]].
- O banco do MCP se atualiza sozinho toda semana; a ordem dos resultados pode mudar.

## De onde veio
[[mcp-mcmodding]] · [[fabric-1-20-1]] · consulta direta ao servidor MCP por stdio em 03/10/2026
