---
title: A rodada de medida de um shader só vale com o shader em uso; o que não compila não para o jogo, e o Iris segue sem ele
atualizado: 21/11/2026
forca: FORTE
tema: jogo
responde: "o perfil novo ficou leve demais" · "o FPS subiu muito com um corte" · "a noite do perfil saiu igual à do Mínimo" · "vou medir uma combinação nova de opções do shader"
---

## A regra
- O programa do shader que não compila não derruba o jogo nem a rodada: o Iris escreve "Failed to create shader rendering pipeline,
  disabling shaders!" no `latest.log` e o jogo segue SEM shader, com o FPS e a noite do Mínimo.
- A rodada só vale com "Using shaderpack: " e o nome do pacote no `latest.log`, e sem a falha do pipeline; o lote lê o log de cada rodada
  e para na 1ª que não vale.
- A combinação de opções de um shader de terceiros que nenhum perfil usou pode nunca ter compilado: abra o jogo uma vez com ela e leia o
  log antes de medir.

## O que foi medido
21/11/2026, a G1 da Alpha ([[../arquitetura/24-os-graficos]], as seções 7.1, 7.5 e 7.7). A 1ª rodada das variantes do BAIXO (das 12:02 às
12:38) não mediu o shader: com a sombra desligada (o SHADOW=false) e as estrelas ligadas, o `deferred4` do Photon `b7a37418` não compilava
(a direção das estrelas só era declarada dentro do `#if defined SHADOW` do `sky.glsl`), e o Iris desligou o pacote nas 5 rodadas sem a
sombra e no FPS completo do "BAIXO escolhido". As marcas: o livre preso em 60 com a placa a 33-66% do quadro, e a noite a +0,2% do
Mínimo. O lote de então não lia o log. O conserto do Photon é o `4d0a17da`, e a parte 2 refez as variantes com o shader em uso: o lote
novo exige o "Using shaderpack" e a ausência da falha.

## Como usar
- No lote de medida com shader, leia o `latest.log` de cada rodada antes de aceitar o número; a rodada sem o shader em uso não vale, e o
  lote para nela.
- Antes de medir uma combinação nova de opções (um corte do perfil, uma opção desligada), abra o jogo uma vez com ela e leia o log.
- Desconfie do número bom demais: o livre preso no teto da tela com a placa folgada, e a noite igual à do Mínimo, são as marcas do shader
  desligado.

## Os limites
- Medido no Iris 1.7.6 e no Photon `b7a37418` (o fork da G1). Os avisos que já vêm do Photon cru ("Unable to resolve shader pack option
  menu element", as linhas do `DefaultPreprocessorListener`) não desligam o pacote: não são a falha.
- A falha do pipeline diz que o pacote caiu, não qual opção o derrubou: o erro de compilação vem antes, no mesmo log.

## De onde veio
[[../arquitetura/24-os-graficos]] (as seções 7.1, 7.5 e 7.7) · o conserto do Photon `4d0a17da` · os `latest.log` das rodadas sem a sombra
da 1ª rodada da G1, fora do Git, em `C:\Users\pedro\.devilsden-build-alpha-g1-fps\resultados\` · [[pedido-alpha-jogavel]]
