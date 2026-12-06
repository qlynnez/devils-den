---
title: Topo do Nether — o pedido do dono (a mudança de rota)
atualizado: 06/12/2026
cobre: o que o dono pediu em 02/12/2026 para a dimensão se parecer com o Nether — o céu, o ciclo, a bedrock, o portal, os mobs do Nether, o lampião, a noite, o início do jogo — e as respostas dele; as 5 etapas no main desde 03/12/2026 e na versão de teste 0.2.7 (a 1 entrou na 0.2.5 e a 2 na 0.2.6, em 02/12/2026; a 3, a 4 e a 5 na 0.2.7, o 42º expresso), a 0.2.7 importada em 03/12/2026 no perfil "Devils Den teste 20261203"; a retexturização dos 4 mobs do Nether (04/12/2026) e as 3 criaturas novas (05/12/2026), aprovadas pelas fotos, no main e na versão de teste 0.2.8 (05/12/2026, o 46º expresso, não importada); os sons do ElevenLabs (os pedidos 1 a 30 do 07-sons) na versão de teste 0.2.9 (05/12/2026, o 47º expresso), que substitui a 0.2.8 e importada em 06/12/2026, às 10:21, no perfil "Devils Den teste 20261205"; a morte do anjo (o pedido 31, gerado em 06/12/2026) na versão de teste 0.2.10 (06/12/2026, o 49º expresso), importada em 06/12/2026, às 18:10, no perfil "Devils Den teste 20261206"; NENHUMA etapa aprovada: a etapa 1 (o céu, o ciclo, a bedrock) com critérios da 7.3 esperando o dono; a 2 (os mobs do Nether, o início) com as decisões do agente que foram a ele; a 3 (o lampião), a 4 (a noite) e a 5 (o portal) com as perguntas das especificações 03, 04 e 05 esperando o dono
---

# Topo do Nether: o pedido

> Fiel ao que o dono mandou em 02/12/2026. A lore está em `docs/lore/03-o-teto-do-nether.md`; a memória é a
> [[mudanca-de-rumo-topo-do-nether]]. **Nada daqui está no jogo publicado** (o perfil de jogo de hoje é o "Devils Den teste 20261203", a 0.2.7, importada em 03/12/2026). **As 5 etapas estão no main desde 03/12/2026** (o merge
> `5d626bc2`, o 42º expresso) e na versão de teste 0.2.7 ([[../alpha-jogavel/guia-para-jogar]]); a retexturização e as 3 criaturas novas, na 0.2.8 (05/12/2026, não importada); os sons do ElevenLabs, na 0.2.9 (05/12/2026), que a substitui e importada em 06/12/2026, às 10:21, no perfil "Devils Den teste 20261205"; a morte do anjo, na 0.2.10 (06/12/2026), importada em 06/12/2026, às 18:10, no perfil "Devils Den teste 20261206". A
> etapa 1 entrou na 0.2.5 e a 2 na 0.2.6 (02/12/2026), a 3, a 4 e a 5 na 0.2.7 (03/12/2026). **Nenhuma está aprovada.** A etapa 1 (o
> céu, o ciclo 50/50, sem sol nem lua, a bedrock), medida no jogo no ramo `topo-e1` em 02/12/2026, **não foi aprovada**: 5 critérios da seção 7.3 não passaram (o Superplano não rodou, a
> neblina às 23.000, o deserto à meia-noite com o shader, o horizonte com o shader, a régua do Mínimo ao meio-dia) e a revisão de 02/12/2026
> achou mais 3 pontos para o dono (a paleta nos mundos de antes, a luz do degrau BAIXO, a visão das criaturas no crepúsculo). Tudo isso
> espera a resposta dele: [[01-etapa1-especificacao]] (a situação, no topo).

## O tamanho do pedido (o dono, 02/12/2026)

"O único esforço que eu quero que você faça agora é realmente tornar essa dimensão parecida com o Nether, considerando os pontos
que foram tocados aqui." O planejamento em andamento (a rota nova) continua; esta mudança vem antes dele.

## A dimensão e o portal

> A etapa 5 (03/12/2026): a especificação, com as decisões do agente e as correções dos críticos no quadro do topo, em
> [[05-etapa5-especificacao]]; o código no main desde 03/12/2026, na 0.2.7 (o ramo `topo-e5`; o "como funciona" no [[../../../arquitetura/06-o-chao-do-mundo]], "O portal dos
> bosses"). NÃO aprovada: as 16 perguntas da seção 13 da especificação esperam o dono (a primeira: a vitória vem ao acender ou ao entrar?).

- O jogador segue na dimensão do Devils Den, escolhida no tipo de mundo.
- Os portais do Nether voltam a funcionar, mas **só acendem com a obsidiana dos bosses**. Completar o portal para o "mundo real" é
  a vitória do modpack. Os bosses vêm depois.
- Nada roda dentro do Nether real, para não pesar o modpack.

## O céu e o ciclo

- O dia e a noite ficam, com duração **50/50**.
- O céu imita o do Nether: sempre fechado, nublado e poluído, **avermelhado** em todos os biomas; o deserto mais **amarelado**; o
  vulcão mais carregado, em tons de **roxo**.
- O dono é daltônico: as cores se definem pelos números da paleta e se conferem por medida.
- O sol e a lua não aparecem: o dia e a noite só pela claridade.

## O terreno e a água

- Cavando para baixo, chega-se à bedrock e não se passa dela.
- A água continua utilizável na dimensão.
- O vulcão continua com a lava e o magma.

## Os mobs do Nether

| criatura | onde nasce |
|---|---|
| piglin | nas cidades; quanto maior a cidade, mais piglins |
| hoglin | fora das cidades, em todos os 5 biomas |
| wither skeleton | nos vulcões e arredores |
| ghast | principalmente nos desertos |

- Os esqueletos comuns e os outros mobs do jogo ficam de fora.
- O piglin é sempre hostil: com ou sem armadura de ouro, mesmo com ouro oferecido. Sem troca.
- O piglin nunca dropa obsidiana. Ele dropa **diferentes tipos de carne crua** (a principal fonte de comida), **lampiões**,
  **carvão** e **gravetos**.
- As tabelas de loot atuais ficam até a revisão do catálogo de itens.

## O lampião

> A etapa 3 (02/12/2026): a especificação, com as decisões do agente e as correções dos críticos no quadro do topo, em
> [[03-etapa3-especificacao]]; o código no main desde 03/12/2026, na 0.2.7 (o ramo `topo-e3`; o "como funciona" no [[../../../arquitetura/21-as-criaturas]], 4.16). NÃO
> aprovada: as 8 perguntas da seção 13 da especificação esperam o dono.

- Dura pelo menos 5 vezes a tocha comum.
- Apagado, reacende com o botão direito, com uma tocha acesa na mão, no lampião posto no bloco; a duração volta a 5 vezes.
- Quebrado, pode ser usado na mão.
- O item guarda o tempo já aceso ao ser posto e retirado.

## A noite

> A etapa 4 (02/12/2026): a especificação, com as decisões do agente e as correções dos críticos no quadro do topo, em
> [[04-etapa4-especificacao]]; o código no main desde 03/12/2026, na 0.2.7 (o ramo `topo-e4`; o "como funciona" no [[../../../arquitetura/21-as-criaturas]], seção 11). NÃO
> aprovada: as 15 perguntas da seção 11 da especificação esperam o dono.

- As criaturas do Nether correm para os assentamentos, as cavernas ou qualquer abrigo, fugindo dos pesadelos. O jogador tem de
  conseguir ver os piglins correndo assustados para dentro dos assentamentos.
- Fora da render distance, à noite, elas despawnam.
- Os pesadelos atacam qualquer criatura do Nether, só aparecem à noite, e a luz os afasta.

## O início

- O jogador nasce dentro de uma cidade, infestada de piglins.
- Nenhum inimigo a menos de 100 blocos do ponto de nascer, **só ao criar o mundo**.
- O jogador nasce com pelo menos uma espada de madeira, **só ao criar o mundo**.

## Para depois (não agora)

- A revisão do catálogo de itens.
- Os bosses da obsidiana.
- O redesenho das criaturas: as texturas novas dos piglins, dos ghasts e dos wither skeletons; os piglins em bando; as gárgulas,
  as estátuas de anjo e os demônios.
- O frio na mecânica de temperatura do jogador (essa mecânica ainda não existe no jogo).

## A avaliação do dono da 0.2.7 (03/12/2026, ~09:55)

> Fiel ao que o dono ditou depois de jogar das 09:00 às 09:54 no perfil "Devils Den teste 20261203". O dono disse "por enquanto, é
> só conversa": **nada daqui começou**. O plano principal (as megalópoles, os mares, as cidades portuárias) continua valendo; estes
> pontos de jogabilidade vêm em cima dele.

- **"Tá super aprovado."** O tédio e a frustração estão em zero ("passou 1 hora e nem vi"; começar na cidade dá o que fazer e o
  suspense de "o que será que eu vou encontrar aqui?"). Os mais inimigos foram "a atacada certa": difícil na medida certa ("eu não
  tenho um segundo de paz", que é o que ele queria explorar).
- **O medo está um pouco impactado**, embora a noite mude a atmosfera. É o único ponto para voltar a atenção agora.
- O que o dono fez: achou árvores sem folhas no meio da rodovia principal da cidade, fez a crafting table, a picareta, as
  ferramentas, a fornalha; achou dois baldes d'água em geladeiras e fez uma fonte infinita.

Os ajustes que o dono listou:

1. **Tirar o balde d'água** do alcance do jogador (vira fonte infinita). Nas geladeiras, no lugar dele, garrafas/garrafinhas de água
   para beber.
2. **O revamp da jogabilidade** (provavelmente o trabalho mais complexo): o jogador para de quebrar blocos; mais animações; um sistema
   de crafting do zero, sem a crafting table; as armas principais são escopeta e armas de fogo, não a espada; rever a tabela de loot;
   entre outras questões.
3. **O medo:** os piglins dropam carvão; com madeira e crafting table ele andava de tocha, "literalmente sem medo". O dono pergunta o
   que fazer para enaltecer o medo.
4. Pergunta do dono: a tocha na mão tem chance de apagar do nada? O lampião gasta o tempo enquanto está na mão?
5. **As criaturas** teriam uma pequena chance de, bem perto do jogador, apagar a tocha ou o lampião que ele segura. A luz deixou uma
   "zona de conforto muito prejudicial": a criatura deve ficar mais lenta perto da luz, mas fazer o máximo para apagá-la.
6. **Texturas próprias** para os piglins, os hoglins (ditado "goblins", provável erro de transcrição) e os wither skeletons; e as
   nossas próprias criaturas e bichos no jogo.
7. **A estrutura dos bosses** que é preciso derrotar para voltar para casa.

## O pedido da retexturização das criaturas (03/12/2026, depois das 17:00)

> Fiel ao que o dono ditou. Ele aceitou as 3 propostas do agente para o medo (menos carvão no drop do piglin; a luz na mão que
> gasta: o lampião gasta o tempo na mão e a tocha segurada queima e apaga; as criaturas que, perto, insistem em chegar e têm a chance
> de apagar a luz da mão) e pediu para **começar pela retexturização das criaturas**, antes dos outros pontos. O agente levou a
> estimativa ao dono primeiro ([[estimar-custo-antes]]); começou em 03/12/2026, pela versão completa (abaixo).

- Nada da textura padrão do jogo: texturas mais assustadoras.
- **Os piglins:** mais dentes, diversas expressões faciais, machucados no rosto e pelo corpo; uma característica mais horrenda,
  bizarra, que coloque medo; sons diversos da criatura; texturas e modelagens diferentes, realmente distintas; mudar um pouco as
  roupas também.
- **Os ghasts** (ditado "Guest", provável erro de transcrição): mais dentes, buracos horrendos e cores distintas; ghasts pretos,
  vermelhos, cores variadas da paleta do Nether.
- **Os hoglins e os wither skeletons:** a mesma coisa.
- O motivo, nas palavras do dono: os elementos de terror da retexturização ajudam a ambientação, junto dos outros itens já
  comentados.
- **A escolha do dono (03/12/2026):** "Pode começar pela versão completa": as texturas nossas, os modelos novos (os dentes, as presas,
  a mandíbula com volume) e as variações por indivíduo; os sons ficam fora. A especificação, com as 20 correções dos críticos:
  [[06-retexturizacao-especificacao]]. A base e o piglin no ramo `tex-base` (03/12/2026); o ghast, o hoglin e o wither skeleton nas
  frentes paralelas; nada no main até o dono aprovar as fotos.

> Os sons: os prompts para o dono gerar no ElevenLabs estão em [[07-sons-das-criaturas-do-nether]] (04/12/2026).

## A aprovação da retexturização e o pedido das criaturas novas (04/12/2026)

> Fiel ao que o dono ditou. **"Sim, todas as fotos estão aprovadas"**: a retexturização foi ao main (o merge `0b81b1ed`, o 44º
> expresso); as perguntas da seção 13 da [[06-retexturizacao-especificacao]] ficam nos padrões do agente até o dono responder. Antes
> de gerar os sons no ElevenLabs, o dono quer as criaturas novas; depois delas, o agente atualiza o
> [[07-sons-das-criaturas-do-nether]] e o dono gera todos os sons de uma vez. Ainda não começou: a estimativa vai ao dono primeiro.

- **Um monstro voador novo**, um pouco mais raro que os ghasts: criaturas que se assemelhem a dragões deformados, ou algo do gênero.
- **As gárgulas.**
- **Os anjos adormecidos** (ditado "sleeping angels"): estátuas de anjo que, à noite, conseguem se mexer e só ficam paradas quando o
  jogador olha para elas.
- Com variações: que não seja sempre a mesma criatura com a mesma textura.

**A resposta do dono à estimativa (04/12/2026): "Pode fazer as três juntas, do jeito que você propôs".** A proposta do agente, que
passa a valer: o dragão deformado ~1 para cada 3 ghasts, voando alto sobre as cidades, mergulha para morder e arranhar e sobe, sem
fogo (asas rasgadas, uma ou duas cabeças meio fundidas, pescoço torto, couro da paleta do Nether); as gárgulas paradas como pedra no
alto dos prédios de dia, acordam à noite, descem planando e atacam, voltam ao poleiro e petrificam ao amanhecer (chifres, asas,
rostos e pedras diferentes); os anjos adormecidos como estátuas nas praças, igrejas e cemitérios, imóveis de dia, à noite andando só
quando ninguém olha, atacando ao chegar perto (asas quebradas, rosto rachado ou sem rosto, mãos nos olhos, pedra suja). A luz afasta
as gárgulas e o dragão, não os anjos (só o olhar os para); o anjo ataca e machuca. As gárgulas e os anjos só num mundo novo. Estimado:
16 a 22% da semanal, 20 a 30 h de máquina; uma versão só (a 0.2.8) no fim, depois o 07-sons atualizado.

> A especificação das 3, com as correções da crítica no quadro do alto: [[08-criaturas-novas-especificacao]] (04/12/2026). A base
> comum no ramo `novo-base` (o registro dos 3 tipos, os ganchos no diretor e na geração das Ruínas, os comandos, sem as criaturas em
> si); o dragão, a gárgula e o anjo nas frentes paralelas; nada no main até o dono aprovar as fotos.

## A aprovação das criaturas novas (05/12/2026)

O dono, depois das 14 pranchas nova-* (o dragão, a gárgula, o anjo): "Fotos aprovadas". As 6 perguntas mandadas com as fotos ficaram
sem resposta, então valem os padrões de hoje: o anjo fica onde parou de manhã; os anjos nas igrejas, praças e parques até os
cemitérios existirem; a gárgula fica no chão entre os golpes; o dragão circula na luz sem mergulhar; a névoa do shader não muda;
as estátuas não se quebram de dia. O merge no main foi o 58be72f3. Os prompts dos sons das 3 entraram no
[[07-sons-das-criaturas-do-nether]] (16 a 31); depois, a versão de teste 0.2.8.

**A versão de teste 0.2.8 (05/12/2026):** o 46º expresso (o trem `9a0427ff`: o build verde com 1972 testes, os 300 GameTests
verdes, as digitais idênticas às de `76cc34f0`) e o merge `17dc6382` no main; o `devilsden-0.2.8+1.20.1.jar` (73.301.848 bytes, MD5
`4cb2a7f02ecea5571ecad7db91d424c2`), com a retexturização e as 3 criaturas novas, provado no servidor de produção (os 300 GameTests).
**Não foi importada:** a 0.2.9 a substitui.

**A versão de teste 0.2.9 (05/12/2026):** os sons do ElevenLabs dos 4 mobs do Nether e das 3 criaturas novas (os pedidos 1 a 30 do
[[07-sons-das-criaturas-do-nether]]; o 31, a morte do anjo, não veio e segue com o `block.stone.break` do jogo). O 47º expresso (o trem
`71d3076f`: o build verde com 1974 testes, os 300 GameTests verdes, as digitais idênticas às de `76cc34f0`) e o merge `05a83e1f` no main;
o `devilsden-0.2.9+1.20.1.jar` (75.678.918 bytes, MD5 `2c8f6e4b3bde757f6c403f3d9a90b9b1`), provado no servidor de produção (05/12/2026,
22:44 a 22:46: os 7 módulos sem erro, os 300 GameTests, 0 falhas). **A importação rodou em 06/12/2026, às 10:21, com o sim do dono**, no perfil "Devils Den teste
20261205" ([[../alpha-jogavel/guia-para-jogar]]).

**A versão de teste 0.2.10 (06/12/2026):** tudo da 0.2.9 e o som da morte do anjo (o pedido 31 do [[07-sons-das-criaturas-do-nether]],
gerado pelo dono em 06/12/2026: o `anjo.morte` deixa o `block.stone.break` do jogo; nenhum som das criaturas novas segue provisório). O
49º expresso (o trem `93f961a4`: o build verde com 1974 testes, os 300 GameTests verdes, as digitais idênticas às de `76cc34f0`; o 48º, o
trem `4e078099`, ficou vermelho só pelo teste de tempo `QuedasNaMetropoleTest.oCusto` do Carros, 312,5 ms de CPU contra a trava de 300,
com as digitais idênticas, e foi rodado de novo) e o merge `b8d86f44` no main; o `devilsden-0.2.10+1.20.1.jar` (75.749.584 bytes, MD5
`1e1c9452d04d6faa650405535f9c8489`), provado no servidor de produção (06/12/2026, 17:47 a 17:49: os 7 módulos sem erro, os 300
GameTests, 0 falhas). **Importada** em 06/12/2026, às 18:10, com o sim do dono, no perfil "Devils Den teste 20261206" (os 6 mods, o MD5 do jar
confere; o "Devils Den teste 20261205", da 0.2.9, segue como está) ([[../alpha-jogavel/guia-para-jogar]]).
