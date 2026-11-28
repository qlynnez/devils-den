---
title: O GameTest que lê um lugar longe força o chunk dele e espera o chunk ticar antes de medir
atualizado: 28/11/2026
forca: ÚTIL
tema: build
responde: "passa no ramo sozinho e falha no trem" · "a nota mudou entre dois passos sem nada mudar" · "o céu atrás às vezes conta, às vezes não"
---

## A regra
- O jogo de propósito não carrega chunk para ler: o céu atrás da encenada (`LugarDeNascer.ceuAtras`, o fim da linha 32 blocos além da
  cabeça dela) só conta num chunk que tica (`isPositionEntityTicking`), e as fontes de calor só leem os chunks já carregados. No GameTest,
  o resultado depende então de QUAIS chunks estão de pé, e isso muda com o arranjo do servidor (os testes de antes, a ordem dos lotes).
- O GameTest força (`setChunkForced`) TODOS os chunks que a conta lê, até o fim da linha mais longa, e não só os do jogador ao lugar.
- E espera que eles tiquem antes do 1º passo (um `startSequence().thenWaitUntil(...)` que confere o `isPositionEntityTicking` de cada um),
  com os passos depois em `thenExecuteAfter`: o chunk forçado não tica no mesmo tique em que é pedido.
- Sinal de que é isto: o teste passa no ramo sozinho e cai na junção (ou o contrário), com um número que só muda por uma parcela que
  depende de longe.

## O que foi medido
- **O trem da junção 34 (28/11/2026), a J4:** o `GameTestsV5.aEncenacaoNaLuzEPertoDoFogoServe` forçava os chunks só do jogador ao lugar.
  Passou no ramo `ajuste-j4` sozinho (196 casos) e caiu na junção (214): "a nota perto do fogo 4 (no escuro 0)". No t10 o fim da linha do
  céu caía num chunk que ainda não ticava (a nota sem o céu, 0); no t25, já ticava (o céu 3 + o fogo 1). Consertado forçando os chunks até
  64 blocos do jogador e esperando todos ticarem (`docs/design/estudos/alpha-jogavel/ajustes-22-11/lista-j4.md`, o andamento).
