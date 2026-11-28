---
title: O comportamento novo que mudaria os GameTests de antes nasce desligado no servidor do GameTest
atualizado: 26/11/2026
forca: FORTE
tema: build
responde: "o comportamento novo quebra os GameTests das outras frentes" · "vou mexer nos testes de antes para desligar a regra" · "ligo a regra no começo do meu teste e desligo no fim"
---

## A regra
Quando um comportamento novo muda o que os GameTests de antes provam, ele ganha uma regra de jogo que nasce DESLIGADA no servidor do
GameTest e LIGADA no jogo: o padrão da regra é `System.getProperty("fabric-api.gametest") == null` (a propriedade que o
`:dev:runGametest` põe; o cliente, o `/test runall` do cliente e o servidor dedicado não a têm). Os GameTests novos a ligam no
`@BeforeBatch` do lote deles e a desligam no `@AfterBatch`. Nenhum arquivo de teste de outra frente muda, e a junção não ganha conflito.
Ligar no começo do próprio teste e desligar no fim não serve: o teste que falha (a asserção, o tempo esgotado) pula o fim, e a regra fica
ligada para todos os lotes seguintes.

## O que foi medido
26/11/2026, a J3 (o susto que mata no escuro, `sustoNoEscuro`): o mundo plano do GameTest à meia-noite, sem tocha, é o escuro do susto (a
luz de BLOCO 0 nos olhos), e os GameTests da V4 e da V5 (o aviso, o bote e o golpe da investida; o ensino da N1 que bate de 2 a 3 e nunca
mata) passariam a medir o susto, com o jogador morto no 1º contato. No código do 1.20.1, o `GameTestBatchRunner.runBatch` roda o
`runAfterBatchFunction` tanto no `testPassed` quanto no `testFailed` (o `:57-71`), e os lotes rodam um depois do outro; a Fabric API só troca
a criação das funções de teste (o `TestFunctionsMixin`), não a do `@BeforeBatch`/`@AfterBatch`, que o jogo chama numa instância nova da
classe com o `ServerLevel`. Um método de cada por lote ("there should only be one ... per batch").

## Como fazer
- A regra: `GameRuleRegistry.register(nome, categoria, GameRuleFactory.createBooleanRule(!SERVIDOR_DE_TESTE))`, com o
  `SERVIDOR_DE_TESTE` declarado ANTES dela na classe (o inicializador estático roda na ordem do texto).
- Cada lote novo: `@BeforeBatch(batch = "x") public void antes(ServerLevel l)` liga; `@AfterBatch(batch = "x") public void depois(ServerLevel
  l)` desliga (e desliga o que mais for do servidor inteiro, como o modo de medida). O lote que prova a regra desligada a desliga nos dois.
- A calibração que mede o jogo de verdade (as arenas) põe a regra pela chave dela, com o padrão do jogo.
- Quem roda os GameTests de antes no cliente (o `/test runall`, sem a propriedade) desliga a regra à mão antes.

## De onde veio
[[../arquitetura/21-as-criaturas]] (a seção 9.2) · [[../arquitetura/05-ferramentas-de-teste]] · a lista `../design/estudos/alpha-jogavel/ajustes-22-11/lista-j3.md`
