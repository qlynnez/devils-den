---
title: Overworld com biomas próprios vira "experimental" e pede backup a cada abertura
atualizado: 03/10/2026
forca: FORTE
tema: jogo
responde: "por que aparece aviso de configurações experimentais?" · "o jogo pede backup toda vez que abro o mundo" · "o roteiro travou ao abrir o mundo"
---

## A regra
No 1.20.1, um overworld cuja lista de biomas não é a do jogo é marcado como **experimental**. O
jogo avisa ao criar o mundo e mostra a tela de **backup** toda vez que ele é aberto. O mod Terra
corrige isso com o `MundoEstavelMixin`: o mundo gerado com o nosso terreno conta como estável.
Qualquer mod nosso que mude a lista de biomas ou o tipo de dimensão precisa passar por essa regra.

## O que foi medido
03/10/2026:
- **O roteiro de teste travou por 10 minutos** em "abrindo o mundo existente teste_m1a". Criar o
  mundo do zero não mostra a tela; abrir um mundo que já existe, sim.
- **No código do jogo:**
  - `WorldOpenFlows.doLoadLevel` mostra a BackupConfirmScreen quando o mundo não é estável;
  - `WorldDimensions.isStableOverworld` só aceita a lista de biomas do próprio jogo (a fonte
    multi_noise com o preset overworld).
- **Depois do mixin:** o mesmo mundo abriu em 6 segundos, sem tela nenhuma.

## Como usar
- Mundo do Devils Den que pede backup ou mostra aviso experimental: confira se o terreno ainda é
  `devilsden_terra:ermo`. O mixin só reconhece esse.
- Dimensão nova no futuro (outro tipo de mundo, outra dimensão): o mesmo cuidado, senão o dono
  vê os avisos.

## Os limites
- O aviso de "configurações experimentais" na tela de **criar** mundo não foi visto pelo agente,
  porque o roteiro cria o mundo sem a tela. Pelo código, ele também depende desse teste de
  estabilidade, e o mixin deve resolvê-lo junto. Conferir quando o dono criar o primeiro mundo à
  mão.

## De onde veio
`mods/terra` (MundoEstavelMixin) · [[../arquitetura/05-ferramentas-de-teste]] · [[andamento-capitulo-1]]
