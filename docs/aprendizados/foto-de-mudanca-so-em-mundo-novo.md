---
title: A foto de uma mudança na geração só vale num mundo novo
atualizado: 16/10/2026
forca: FORTE
tema: build
responde: "a foto não mostra o conserto" · "a roda continua de pé na foto" · "o mundo foi regenerado?" · "a foto saiu igual à da rodada anterior"
---

## A regra
Uma rodada de fotos que prova uma mudança na **geração do mundo** tem de abrir um mundo **novo**.
O `mundo NOME SEMENTE` do roteiro reabre o save que já existe com aquele nome. Num save reaberto, os
chunks que já foram gerados continuam com o código antigo, e só os chunks nunca visitados saem com o
código novo. A foto do mesmo lugar mostra a geração velha.

## O que foi medido
16/10/2026, a rodada das ressalvas do dono:
- **O que aconteceu:** o roteiro `pecas-soltas.txt` mudou as câmeras, mas manteve `mundo teste_pecas`. O log da rodada
  registrou `abrindo o mundo existente 'teste_pecas'`, e não "criando o mundo".
- **A consequência:** a foto da roda solta mostrou a roda de pé, gerada de manhã com o código antigo. A legenda da prancha dizia
  "deitada", e o dono viu a contradição.
- **As outras rodadas do dia** usaram nomes novos (`teste_presidio`, `teste_militares_aerea`, `teste_comercio`), e as fotos delas
  valem.

## Como usar
- **Antes da rodada:** apagar o save do mundo do roteiro (o `rodada.sh` do integrador faz isso pela linha `mundo`), ou dar ao
  roteiro um nome de mundo que nunca foi usado.
- **Depois da rodada:** conferir no log da saída a linha `[roteiro] criando o mundo '...'`. Se aparecer `abrindo o mundo
  existente`, a foto não prova a mudança.
- **Na legenda:** só afirmar o conserto quando a foto saiu de um mundo criado depois do código novo.

## Os limites
- Mudança que não mexe na geração (um modelo, uma textura, um comando) aparece também num mundo reaberto.
- O ermo longe dos lugares já visitados também sai novo num save antigo, mas é fácil confundir; na dúvida, mundo novo.

## De onde veio
`mods/dev` (ExecutorRoteiro: "abrindo o mundo existente" ou "criando o mundo") · [[../arquitetura/05-ferramentas-de-teste]] ·
[[comando-do-roteiro-so-envia]]
