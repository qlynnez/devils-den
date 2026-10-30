---
title: Perguntar o Leito a todas as ruas, coluna por coluna, estoura o custo: indexe as ruas por célula, na mesma ordem
atualizado: 30/10/2026
forca: FORTE
tema: jogo
responde: "a sinalização ficou lenta" · "o custo da queda estourou no Carros" · "onde fica a calçada desta coluna?" · "vamos perguntar a todas as ruas da cidade" · "a peça nova precisa saber a rua de cada coluna"
---

## A regra
Peça nova da rua que pergunta ao `Leito` (a pista, a calçada, a faixa de cada coluna) NÃO pergunta a todas as ruas da cidade dentro
do laço das colunas: uma metrópole tem ~20 mil colunas e centenas de ruas, e a conta vira centenas de milissegundos por cidade.
Pergunte só às ruas que podem tocar a coluna: a rua do próprio trecho, ou um índice das ruas por célula (o `leito2R`, células de 32).
**O índice guarda a ordem da planta:** no empate entre duas ruas, o Leito fica com a primeira, e só na mesma ordem o resultado (e cada
digital) sai igual.

## O que foi medido
- **18/10/2026, a frente 1R (o hidrante e o orelhão):** a 1ª versão perguntava o Leito a todas as ruas da cidade. A sinalização de uma
  metrópole custava 169 ms de CPU e furava a trava do custo da queda no mod Carros (300 ms). O conserto: a calçada é a da rua do
  trecho, e a fachada só pergunta às ruas cuja caixa encosta nela (26,0 ms).
- **30/10/2026, a frente 2R (a banca, a sirene, o abrigo, a tampa, a calçada de cada lote):** a 1ª versão perguntava o Leito a TODAS
  as ruas em cada uma das ~20 mil colunas: 330,7 ms. O conserto: o índice das ruas por célula de 32, na ordem da planta. O mesmo
  Leito, as mesmas peças: 15,6 ms com a parte 3 e a 2R (5,2 sem a parte 3), no build inteiro.

## Como usar
- Ao escrever um laço por coluna (ou por bloco de rua), conte quantas ruas cada pergunta percorre; se for "todas", use o índice.
- Confira o custo no `HidrantesTest.oCustoDaParte3` (a sinalização de uma metrópole) e a trava do custo da queda no Carros: a frente
  que passa delas não entrega.
- Trocar a busca não pode trocar o resultado: a prova é a digital de antes exata (o mesmo Leito em cada coluna).

## Os limites
- Os números são de CPU numa máquina com outros builds rodando: a mesma conta deu 13,0 e 28,6 ms numa rodada e 5,2 e 15,6 no build
  inteiro. Compare na mesma rodada.

## De onde veio
[[../arquitetura/08-cidades-e-estradas]] ("A parte 3 da cidade" e "A frente 2R da cidade", o custo) · o `Sinalizacao.leito2R` e o
`HidrantesTest.oCustoDaParte3` · a frente 2R no `docs/design/estudos/decoracao3/LEIA.md`
