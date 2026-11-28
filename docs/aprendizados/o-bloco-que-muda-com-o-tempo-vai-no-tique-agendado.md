---
title: O bloco do jogo que muda com o tempo vai no tique agendado do jogo, com o dado num anexo do chunk
atualizado: 26/11/2026
forca: ÚTIL
tema: jogo
responde: "vamos fazer X apagar (queimar, apodrecer, enferrujar) com o tempo" · "o bloco do jogo não tem tique" · "o tempo tem de parar com o chunk parado" · "o jogador pega de volta e o relógio recomeça"
---

## A regra
- Para um bloco do JOGO que não tem tique (a tocha, a lanterna, a abóbora acesa), o tempo vai no **tique agendado** do jogo
  (`level.scheduleTick(pos, bloco, atraso)`), entregue por um `@Inject` na cabeça do `ServerLevel.tickBlock`
  do jogo (lido com o `python lab/fonte_mc.py ServerLevel`) só para os blocos da lista; o dado (o resto) mora num **anexo persistente do chunk** (o molde da
  `MarcaDoPosto`), e cada pulso agenda o próximo.
- De graça: o jogo salva o atraso RELATIVO do tique e só o roda em chunk que tica (o tempo para com o chunk parado, como a lenha da
  fogueira), e não repete o tique do mesmo lugar e bloco (pôr de novo não dobra o pulso).
- Não use o laço do servidor sobre um índice dos chunks: ele pede o índice refeito no carregar e no descarregar e a conferência do chunk
  que tica a cada volta, e o índice velho vira defeito.
- O tique guarda a posição que recebe: nunca passe a `MutableBlockPos` do `betweenClosed` (use o `immutable()`).
- Quem MOVE o bloco (o pilar que afunda, o comando) move o dado e agenda o tique no lugar novo; o tique velho cai no ar e se ignora.
- O "pega e põe" recomeça qualquer relógio: o que o jogador pega de volta se decide na **tabela de loot** do bloco, com uma condição
  própria que lê o dado; assim vale também para a água, o pistão e o apoio que cai.
- **O dado não sai no `PlayerBlockBreakEvents.AFTER`**: o da Fabric dispara no `Block.destroy`, ANTES do loot (o `playerDestroy`), e
  apagaria o que a condição lê. O dado da luz que saiu sai no próximo tique agendado, que cai no lugar sem ela.

## O que foi medido
- **A J4 dos ajustes da Alpha (26/11/2026, as tochas que apagam):** o `LuzesQueApagam` com o `RelogioDaLuzMixin` e o anexo
  `devilsden_criaturas:relogios`; a condição `devilsden_criaturas:luz_inteira` nas tabelas da tocha, da lanterna e da abóbora acesa. As
  provas: o `LuzesQueApagamTest` (o anexo que grava com o chunk e volta igual) e os GameTests da `GameTestsTochas` (a posta pelo item
  apaga no tempo, a do `setBlock` não ganha relógio, o pilar leva o relógio e o pulso no lugar novo, a arrancada dá graveto e nos 3 s volta
  inteira) ([[../arquitetura/21-as-criaturas]], 4.15; a `lista-j4.md`).
- **27/11/2026, o AFTER antes do loot:** a 1ª versão tirava o relógio no `PlayerBlockBreakEvents.AFTER`, e o GameTest do graveto, no
  cliente, falhou: "a acesa arrancada depois dos 3 s: 1 tocha(s), 0 graveto(s)". O código da Fabric API
  (o `ServerPlayerInteractionManagerMixin`, lido com o `python lab/fonte_mc.py ServerPlayerInteractionManagerMixin`) dispara o AFTER no `onBroken`, antes do drop.
- A escolha contra o laço do servidor está na `lista-j4.md` (a seção "A escolha do tique").
