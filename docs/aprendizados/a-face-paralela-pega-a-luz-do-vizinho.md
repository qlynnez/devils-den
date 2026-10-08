---
title: Sem a oclusão de ambiente, a face paralela ao lado do bloco pega a luz do vizinho, e o vizinho opaco a deixa preta
atualizado: 07/10/2026
forca: FORTE
tema: jogo
responde: "uma face do modelo saiu preta (muito escura) no jogo" · "o modelo feito em código passa do bloco" · "vou fazer um bloco maior que o bloco (um prop, um veículo em bloco)" · "na prévia está certo, no jogo escuro" · "é um buraco ou é luz?"
---

## A regra
- Sem a oclusão de ambiente (o modelo que desliga, ou o jogador sem a luz suave), o jogo acende cada face
  com a luz de UMA posição: a do próprio bloco, ou a do vizinho para onde a face olha quando ela é "rente"
  (ModelBlockRenderer.calculateShape e renderModelFaceFlat do 1.20.1; o Indigo da Fabric API faz a mesma
  conta). Os vértices não escolhem mais nada.
- Rente é a face **paralela** ao lado do bloco (as 4 coordenadas daquele eixo iguais, comparadas exato)
  que fica **no lado do bloco ou além dele**, e, se a colisão do bloco é o cubo cheio, **toda face
  paralela, onde estiver**.
- Num modelo que passa do bloco, a face de lado que fica além dele lê a luz do vizinho. Se o vizinho é
  opaco (um bloco cheio guarda a luz 0), a face sai preta, mesmo à luz do dia.
- O conserto que não mexe no jogo: incline a face de lado 1/128 px (leve uma aresta para fora, ao longo do
  eixo da face; ela continua plana, com a mesma direção e a mesma sombra), e o jogo a acende pela posição
  do próprio bloco. Essa posição tem de guardar a luz do ar: o bloco não pode ser opaco (a oclusão nunca o
  cubo cheio) nem segurar a luz do céu (o jogo a segura quando o contorno, o getShape, é o cubo cheio:
  `propagatesSkylightDown` verdadeiro resolve, e a luz fica 15 a céu aberto, não 14).
- Buraco ou luz: aumente o brilho da foto. Se a face preta mostra a textura, é luz; se mostra o que está
  atrás (o céu, outro bloco), é um buraco (uma face escondida pelo vizinho).

## O que foi medido
07/10/2026, as primeiras fotos da via contínua da ferrovia (o mundo teste_m4l, a divisa onde o dono troca
de bloco): um retângulo preto no lado da laje e dormentes escuros. Com o brilho ×6, o retângulo mostra a
textura do lastro: luz 0. A vizinha da coroa do dono de nível 17 é a camada cheia de 16 px (opaca), e o
dono de nível 16 e 17 tem a colisão cheia. No LuzDaViaTest (os quads montados como o cliente monta, contra
a regra do jogo portada), sem a inclinação, 57.952 dos 464.896 quads de lado das 12.032 chaves da via
liam a luz de um vizinho (54.784 por ficarem no lado do bloco ou além dele); com ela, 0. A inclinação de
1/128 px passa folgada do 1e-5 de bloco com que o Indigo chama duas coordenadas de iguais.

## Como usar
- Ao fazer um modelo em código (ou um JSON) que passa do bloco, sem a oclusão de ambiente: incline as faces
  de lado paralelas (`GeometriaDoTrilho.inclinarParaALuz` faz a conta) ou confira que o vizinho do lado
  nunca é opaco.
- Antes de cortar a colisão para fugir do "cubo cheio": a face além do lado continua rente. A colisão é
  do jogo (onde se anda); a luz se resolve no modelo.
- Teste pela conta: monte os quads como o cliente e confira o bit "rente" de cada face; a foto no jogo
  confirma.

## Os limites
- Só a luz flat (sem a oclusão de ambiente). Com ela ligada, a conta é outra (a da AmbientOcclusionFace),
  não medida aqui.
- O Sodium não está no pack: a regra dele não foi conferida no código.
- Ainda não visto no jogo depois do conserto (as fotos são do integrador: `/dd ferrovia ir divisa`).

## De onde veio
[[../arquitetura/10-a-ferrovia]] ("A luz da via") ·
`mods/ruinas/src/main/java/com/devilsden/ruinas/estrada/GeometriaDoTrilho.java` (inclinarParaALuz) ·
`mods/ruinas/src/test/java/com/devilsden/ruinas/estrada/LuzDaViaTest.java` ·
[[duas-faces-no-mesmo-plano-piscam]]
