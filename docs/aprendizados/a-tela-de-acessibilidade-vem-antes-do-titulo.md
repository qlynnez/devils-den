---
title: Numa pasta de jogo nova, o 1.20.1 abre a tela de acessibilidade antes do título; a tela nossa que abre sobre o título só vem depois do "Continuar" dela
atualizado: 21/11/2026
forca: ÚTIL
tema: jogo
responde: "a tela da 1ª abertura não apareceu" · "o roteiro da pasta nova não viu a nossa tela sobre o título" · "vou abrir uma tela nossa na 1ª abertura do jogo"
---

## A regra
- Na 1ª abertura de qualquer pasta nova, o Minecraft 1.20.1 mostra a tela de acessibilidade do próprio jogo (a
  `AccessibilityOnboardingScreen`) no lugar do título: o `Minecraft.setInitialScreen` a escolhe enquanto o `onboardAccessibility` do
  `options.txt` vale true, o padrão. O título só vem depois do "Continuar" dela.
- Uma tela nossa que abre sobre o título só aparece depois disso: para o jogador, ela vem depois do "Continuar"; para o roteiro que cria o
  mundo com a tela de acessibilidade à vista, ela não vem.
- No teste da 1ª abertura, ponha a linha `onboardAccessibility:false` no `options.txt` da pasta nova antes de abrir o jogo (só no teste: o
  jogador de verdade vê as duas telas, nessa ordem).

## O que foi medido
21/11/2026, a G3 da Alpha (o menu "Qualidade gráfica"; [[../arquitetura/24-os-graficos]], a seção 8.8): nas duas primeiras rodadas numa
pasta nova, a tela "Escolha a qualidade gráfica" não abriu, porque a tela de acessibilidade do jogo veio antes, e o roteiro criou o mundo
com ela à vista. A 3ª rodada (09:41, a pasta nova de novo, com a linha `onboardAccessibility:false`) abriu a nossa sobre o título (o log
às 09:43:30: a placa "AMD Radeon(TM) Graphics", integrada, a sugestão o Baixo, o shader desligado).

## Como usar
- A tela nossa da 1ª abertura (a escolha da qualidade, um aviso, um tutorial) espera o título: conte com o "Continuar" da tela de
  acessibilidade antes dela, e não a ponha no lugar da tela do jogo.
- O roteiro do teste da 1ª abertura leva a linha no `options.txt` da pasta nova, e o resultado diz que ela estava lá.

## Os limites
- O `ExecutorRoteiro` do dev também põe a opção em false quando acha o `roteiro.txt` na abertura (o `CLIENT_STARTED`), mas chega tarde: o
  construtor do `Minecraft` já escolheu a 1ª tela (o `setInitialScreen`, no fim dele), e o `CLIENT_STARTED` da Fabric só dispara depois, no
  `run` do `Minecraft` (o `MinecraftClientMixin` da fabric-lifecycle-events). Nada mais o lê para escolher a tela nessa sessão (o
  `setInitialScreen` só roda no construtor), e por isso a tela veio nas duas rodadas.
- Mas o false não fica só na memória: todo `Options.save` da sessão o grava no `options.txt`. O `AplicaDegrau` grava em todo degrau (também
  no `ddc graficos degrau baixo` do `alpha-g3-primeira`), a tela de opções do jogo grava ao fechar, e o tutorial do jogo também grava. Daí
  em diante ele vale para a próxima abertura daquela pasta, que já não mostra a tela. Por isso o teste da 1ª abertura usa sempre uma pasta
  nova, com a linha posta antes de abrir (corrigido em 21/11/2026, a 4ª reverificação).
- Lido e medido no 1.20.1; outra versão pode mudar a 1ª tela.

## De onde veio
[[../arquitetura/24-os-graficos]] (as seções 8.4 e 8.8) · `docs/design/estudos/alpha-jogavel/lista-g3.md` (a G3.11 a G3.14) ·
[[pedido-alpha-jogavel]]
