---
title: A rua varrida pela estação e pelo lado contínuos visita o mesmo bloco duas vezes; o teto que divide pelo número de colunas dobra
atualizado: 17/10/2026
forca: FORTE
tema: jogo
responde: "vou contar as colunas da calçada (da pista) andando pela rua" · "o teto por lado de quarteirão (a cota, a cobertura) passou e não devia" · "a medida da cobertura não bate com a conta" · "varrer a rua de meio em meio bloco"
---

## A regra
- Andar pela rua com a estação e o lado contínuos (os passos de 1 e de 0,5, o ponto da estação mais a normal vezes o lado) e cair no
  bloco com `floor` visita **o mesmo bloco mais de uma vez**: dois lados vizinhos caem na mesma coluna, e o eixo da rua pode estar no meio
  ou na beira do bloco (o Leito confere, mas não deduplica).
- Toda conta que **divide pelo número de colunas** (o teto de 10% por lado de quarteirão, a cobertura, a cota por célula) precisa do
  conjunto das colunas JÁ VISTAS, por bloco; deduplicar só as colunas ocupadas (o monte, o ponto) infla o denominador e o teto cresce junto.
- O teste que confere o teto conta as colunas do jeito dele (o conjunto por bloco) e mede de novo: o defeito aparece como "lados acima do
  teto pelo lixo novo", nunca como erro.

## O que foi medido
17/10/2026, a cota do lixo novo das calçadas (a atualização de variação, a frente 1L: `LixoNasRuas.focosDaRua`; [[../arquitetura/17-o-lixo-e-o-aterro]]):
a conta varria a calçada de meio em meio bloco e só pulava a coluna que já tinha monte. As colunas vazias contavam duas vezes, o teto de
10% de cada lado de quarteirão ia a ~20% e o `LixoNasRuasTest` achou **31 lados** acima de 10% por causa do lixo novo (59 no total). Com o
conjunto das colunas vistas, **0** pelo lixo novo (os 35 que sobram são dos montes de hoje e dos pontos, que nunca saem).

## Como usar
- Ao varrer uma via por estação e lado contínuos, guarde o bloco num conjunto (a chave x, z) e conte cada um uma vez, ocupado ou não.
- O teste do teto mede com a sua própria varredura deduplicada, separando o que é de antes (o que nunca sai) do que é novo.

## Os limites
- Vale para toda varredura contínua (a rua, a rodovia, a calçada, o acostamento); a conta que já anda bloco a bloco (o laço em x e z) não
  repete coluna.
- O que é de antes e nunca sai (os montes de hoje, os pontos) continua acima do teto onde já estava: a regra só segura o que é novo.

## De onde veio
A frente 1L da atualização de variação (17/10/2026), a cota do `LixoNasRuas` e o `LixoNasRuasTest` · [[../arquitetura/17-o-lixo-e-o-aterro]] ·
vizinhos: [[o-detalhe-de-todos-vira-padrao]] · a origem: [[nada-com-cara-de-padrao]]
