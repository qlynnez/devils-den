---
title: As demonstrações do Alpha 1.0 — três vídeos curtos da gravação do dono (o transporte, os locais internos, a cena urbana)
atualizado: 19/10/2026
cobre: o pedido, a análise, o plano, o levantamento e o registro dos três vídeos curtos (30 a 45 s) cortados da gravação de tela do dono andando pela cidade, com a noite, a lanterna e o VHS, como gostinho do Trailer 2
---

# As demonstrações do Alpha 1.0

## 1. O pedido (o dono, 19/10/2026)

Da gravação de tela do dono (~8 min andando pela cidade do Devils Den), três vídeos para o Instagram, de 30 a 45 s cada, como
"gostinho" do Trailer 2, destacando o modo de decoração, agrupados pelo tipo de conteúdo:
- **Transporte**: pontos de ônibus, a entrada e a saída do metrô;
- **Locais internos**: mercados, hospitais e interiores de prédios;
- **Cena urbana geral**: a caminhada pela rua (lixo, bicicletas, motocicletas, a paisagem destruída), terminando na capela da igreja
  com a cruz.

Os efeitos: a imagem escurecida como noite (se não der, o crepúsculo), uma lanterna no meio da tela, a fita VHS com o ruído de
estática, o `@qlynnez_was_taken` embaixo como no trailer e "demonstração do alfa 1.0" no alto. O conteúdo e a produção valem mais que
a duração. O dono mudou para o plano Pro: os tokens acabam no meio, e o trabalho retoma quando a cota voltar.

## 2. A análise

- **A gravação**: 8 min 29 s, 1918 x 1198, 30 quadros/s, com som. É a janela do jogo, com a barra da janela em cima, os corações e a
  hotbar embaixo e a barra de tarefas do Windows no pé.
- **O formato vertical** (1080 x 1920) sai do meio da tela: o recorte de 542 x 964, sem a barra da janela, os corações, a hotbar e a
  barra de tarefas, ampliado ~2 vezes. A noite, a lanterna e o VHS escondem a ampliação: fica com cara de câmera velha.
- **A noite** se faz na pós (o jogo foi gravado de dia): a imagem escurecida e azulada, e a lanterna é um foco de luz quente no meio,
  com a borda macia e o anel do refletor, balançando como na mão.
- **Os trechos** saíram do mapa da gravação (um quadro a cada 4 s). Ficam de fora: o chat dos comandos (0:24 a 0:44 e 3:56 a 4:16),
  as dicas de item (3:36 e 5:48), os anéis verdes de carregamento (5:04, 6:08, 7:20 e 8:24) e um personagem andando na rua (1:52 a
  2:08 e 5:16). O modpack não tem mob, e a legenda do Trailer 1 diz isso.
- **O som**: a gravação tem o som do jogo, mas pode trazer outros sons do computador. Os vídeos levam um ambiente gerado por código: o
  vento, o grave, o chiado da fita e a estática nos cortes. O dono pode pôr música pela biblioteca do Instagram.
- **O texto do alto**: "Demonstração do Alpha 1.0". O nome do lançamento fica em inglês, como na estrutura do dono
  ([[02-nomes-e-legendas]]). A fonte em pixel ganhou o "ç" e o "ã".

## 3. O plano e o levantamento

`lab/video/demo.py`: a folha dos cortes (3 quadros de cada trecho, já no recorte), um quadro de teste de cada vídeo com todos os
efeitos e o render dos três em paralelo, direto para o mp4 (o efeito, o VHS de `pos.py`, os textos de `titulos.py`, o som). Os
cortes estão na lista CLIPES do script. A entrega: `reels/demo-alpha-1-0/`. O material está todo na máquina: a gravação, o ffmpeg,
o Python e o código da pós do Reel 01. Custo estimado: ~0,3 a 0,5 M tokens (a conversa já é longa) e ~15 a 30 min de máquina.

## 4. O registro

- **19/10/2026:** o mapa da gravação (4 folhas, 127 quadros), os cortes dos três vídeos, o `demo.py` e as letras novas da fonte.
- **19/10/2026, a conferência antes do render:** a folha dos cortes mostrou 3 trechos começando fora do lugar (a entrada do metrô, a
  estufa da lanchonete, a cama do hospital) e um fraco (um bloco de perto na rua): ajustados. O primeiro quadro de teste não parecia
  noite (o foco da lanterna, de 480 px, cobria quase a tela): o foco foi para 300 px, centrado na mira, e o escuro de fora desceu.
- **19/10/2026, 20:34 a 20:58, o render** (os três em paralelo, desacoplados): ~23 min. Saíram `demo-1-transporte` (38,0 s, 75
  MB), `demo-2-locais-internos` (36,0 s, 70 MB) e `demo-3-cena-urbana` (40,5 s, 79 MB), em `reels/demo-alpha-1-0/`, e as prévias
  de celular. Conferidos numa folha de 8 quadros de cada: a noite, a lanterna, o texto do alto, o @ e a estática no fim. ⚠ Não
  conferido: o som (aqui ninguém ouve) e o movimento (a folha só tem quadros parados). O dono confere nas prévias.
- **19/10/2026, a revisão 1 (o dono):** gostou dos vídeos e do som ("pode deixar como está"), com duas ressalvas. (1) A lanterna
  parecia pós-edição: a referência dele (um vídeo de celular num cemitério à noite) tem o escuro quase total, e a luz clareia o que
  está perto e deixa o fundo preto; entre quatro paredes, a luz rebate nas superfícies próximas. (2) No vídeo 2: incluir a cena do
  vidro que trinca no ponto do golpe antes de estourar, pôr um som sutil de criatura quando corre nos trilhos do metrô e cortar o
  pulo para dentro do trem (os veículos não têm interior; a queda fica incoerente).
- **19/10/2026, o que mudou:** a luz agora cai com o quadrado da distância de cada ponto, estimada quadro a quadro por um modelo de
  profundidade que roda no computador (Depth Anything V2 Small, ONNX, ~99 MB, Apache-2.0; baixado com a autorização do dono para
  `C:\Users\pedro\.devilsden-build-video\video\modelos\`; ~0,2 s por quadro). O rebate só clareia o que está perto, e o preto afunda
  como no celular: o céu e os prédios longe ficam quase pretos. A vidraça (0:42 a 0:47,5: o risco, o X, os estilhaços, o buraco)
  entrou nos locais internos, antes da recepção; o pulo no trem (4:21 a 4:22,8) saiu do transporte; o rosnado e o grito de um bicho
  que não existe, feitos por código e com o eco do túnel, entram nos trilhos. Virou a lição
  [[../aprendizados/a-noite-de-mentira-pede-profundidade]]. A primeira versão ficou em
  `C:\Users\pedro\.devilsden-build-video\video\demo-alpha\entregas\v1-19-10-2026\`.
- **19/10/2026, 21:40 a 22:12, o render da revisão** (os três em paralelo, com a profundidade): ~32 min. O transporte com 37,5 s
  (75 MB), os locais internos com 40,5 s (80 MB) e a cena urbana com 40,5 s (79 MB), e as prévias de celular. Conferidos em 8
  quadros de cada: o escuro quase total com a luz no perto, a vidraça trincada na luz, o túnel sumindo no preto e a capela no fim.
  ⚠ Um resto do chat ("de", no canto de baixo à esquerda) aparece fraco na cena da vidraça, embaixo da faixa que o Instagram cobre.

Vizinhos: [[00-videos]] · [[01-como-fazemos-um-video]] · [[reel-01-devils-den]]   Origem: [[pedido-dos-videos]] · [[trailer-2-material]]
