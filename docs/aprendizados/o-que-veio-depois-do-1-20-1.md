---
title: O que a documentação mostra do 1.20.5 em diante não existe no 1.20.1
atualizado: 03/10/2026
forca: FORTE
tema: fontes
responde: "vi isso num tutorial/vídeo, dá para usar?" · "qual o impacto de a documentação ser de outra versão?" · "por que esse método não existe?"
---

## A regra
O Minecraft mudou muito depois do 1.20.1, e quase toda a documentação de modding é dessas
versões novas. Toda funcionalidade, classe ou método que aparece numa fonte de outra versão
precisa ser **conferido no código do próprio 1.20.1** (`python lab/fonte_mc.py`) antes de entrar
num plano ou num mod. Se não existe lá, não existe para nós.

## O que foi medido
03/10/2026:
- **Volume de mudança:** os guias de porte (primers do NeoForge, que descrevem as mudanças do
  jogo em si e valem para o Fabric também) somam **1.754.447 caracteres** de mudanças entre o
  1.20.5 e o 26.3, contados no banco do MCP. Os maiores: 26.3 (297 mil), 26.1 (265 mil), 1.21.9
  (186 mil), 1.21.2 (175 mil) e 1.21.5 (170 mil).
- **Três mudanças conferidas no código gerado do 1.20.1:**

| o que a documentação nova mostra | quando mudou (primer) | no 1.20.1 |
|---|---|---|
| componentes de dados nos itens (DataComponents) no lugar de NBT | 1.20.5, "Data Components" | **não existe**: 0 arquivos DataComponents.java |
| id do registro dentro das Properties do item (setId) | 1.21.2, "Registry Object Id, in the Properties?" | **não existe**: 0 ocorrências em Item.java |
| construtor de ResourceLocation privado (usar fromNamespaceAndPath) | 1.21, "ResourceLocation, now Private" | **ainda é público**: `new ResourceLocation(...)` funciona, e é o que o mod de teste usa |

## O impacto para o Devils Den
1. **Exemplo de documentação nova não compila aqui.** Custa uma conferência a mais por
   funcionalidade, mas o compilador avisa: o risco é de tempo, não de quebrar o jogo.
2. **Ideias vistas em vídeos e mods novos** (sistemas de equipamento, componentes, receitas como
   registro) podem não ter equivalente no 1.20.1. Conferir antes de planejar em cima delas.
3. **Mods de terceiros:** só serve a versão Fabric **1.20.1**. Mod de 1.21 ou de 26.x não roda
   no pack, e do 26.1 em diante não roda nem recompilado sem porte.
4. **O ecossistema do 1.20.1 continua vivo:** a Fabric API para 1.20.1 teve versão nova em
   01/09/2026 (0.92.12, segundo o Modrinth), e o pack DarkRPG do dono roda 525 mods nessa versão.

## Como usar
- Ao ler uma fonte: qual versão? Se for 1.20.5 ou mais nova, tratar como hipótese.
- Conferir no código: `python lab/fonte_mc.py NomeDaClasse` ou
  `python lab/fonte_mc.py --busca texto`.
- Para saber **o que** mudou numa versão: o primer daquela versão, no MCP
  (`search_fabric_docs`) ou em docs.neoforged.net/primer/docs/VERSAO/.
- As fontes certas para o 1.20.1, em ordem de confiança: [[../arquitetura/03-fontes-para-1-20-1]].

## Os limites
- Só três mudanças foram conferidas linha a linha. As demais vêm dos títulos dos primers.
- Do 1.20.1 ao 1.20.4 as diferenças são pequenas, mas existem. Não foram listadas aqui.
- O tamanho dos primers mede o volume de mudança do jogo, não quanto disso afeta um mod em
  particular.

## De onde veio
[[fabric-1-20-1]] · [[mcp-devolve-a-versao-mais-nova]] · consulta ao banco do MCP e ao código
gerado por genSources em 03/10/2026, a pedido do dono
