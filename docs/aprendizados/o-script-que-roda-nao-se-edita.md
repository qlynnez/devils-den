---
title: Não edite um script bash enquanto ele roda; o bash lê o arquivo aos pedaços, e a edição corrompe a rodada; escreva o script novo com outro nome
atualizado: 21/11/2026
forca: FORTE
tema: build
responde: "vou acertar o lote enquanto ele roda" · "o lote fez uma coisa que não está no script" · "o .sh parou no meio com um erro estranho"
---

## A regra
- O bash lê o script aos pedaços, enquanto executa: o trecho que ainda não leu sai do arquivo como ele está na hora. Editar um `.sh` que
  está rodando muda o que ele faz no meio da rodada, ou o corrompe (a linha cortada, o comando pela metade).
- Para mudar um lote que roda: escreva o script novo com outro nome (ou espere o fim) e rode o novo. O que roda fica intocado.

## O que foi medido
21/11/2026, a G1 da Alpha, a parte 1 (a passagem da G1-p1): o `g1_lote.sh` foi editado enquanto rodava e se corrompeu; os resultados que já
tinham saído se salvaram, e o lote das fotos foi morto e refeito. A parte 2 seguiu a regra: o `g1_p2.sh`, o `g1_p2_fps.sh` e o
`g1_p2_noite.sh` são scripts novos, ao lado do lote.

## Como usar
- Com o lote, o roteiro de medida, o script da vaga ou o da máquina sozinha rodando, não salve por cima: copie para outro nome e edite a
  cópia.
- Se for preciso parar o que roda, pare (e confira que o processo morreu) antes de salvar a versão nova com o mesmo nome.

## Os limites
- Visto uma vez, no Git Bash desta máquina, numa rodada da G1. O efeito depende de onde o bash estava no arquivo na hora da edição e
  pode não aparecer sempre, o que torna o erro mais traiçoeiro.
- Vale para o bash e o sh; outras linguagens leem o arquivo de outro jeito.

## De onde veio
A passagem da G1-p1 (21/11/2026) e a lista de lições que a G1 deu ao integrador · os scripts da G1, fora do Git, em
`C:\Users\pedro\.devilsden-build-alpha-g1\` · [[../arquitetura/24-os-graficos]] (a seção 7.7, o lote da G1)
