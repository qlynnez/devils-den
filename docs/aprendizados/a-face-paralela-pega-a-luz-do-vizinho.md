---
title: Sem a oclusão de ambiente, a face paralela ao lado do bloco pega a luz do vizinho, e o vizinho opaco a deixa preta
atualizado: 08/10/2026
forca: FORTE
tema: jogo
responde: "uma face do modelo saiu preta (muito escura) no jogo" · "o modelo feito em código passa do bloco" · "vou fazer um bloco maior que o bloco (um prop, um veículo em bloco)" · "na prévia está certo, no jogo escuro" · "é um buraco ou é luz?" · "é luz ou é a textura escura?" · "vou inclinar (deslocar) uma face de leve"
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
- O conserto que não mexe no jogo: incline a face de lado 1/128 px, levando uma aresta **para dentro** da
  caixa, ao longo do eixo da face (ela continua plana, com a mesma direção e a mesma sombra), e o jogo a
  acende pela posição do próprio bloco. Essa posição tem de guardar a luz do ar: o bloco não pode ser opaco
  (a oclusão nunca o cubo cheio) nem segurar a luz do céu (o jogo a segura quando o contorno, o getShape, é
  o cubo cheio: `propagatesSkylightDown` verdadeiro resolve, e a luz fica 15 a céu aberto, não 14).
- **Para dentro, nunca para fora.** Os vértices 0 e 1 de toda face de lado são uma aresta vertical (o
  FaceInfo do jogo), e cada aresta da caixa é a 0-1 de uma face só: a vizinha não se move ali. Para fora, a
  face se afasta da vizinha e do topo e abre uma fresta (pontos que piscam nas arestas, de perto); para
  dentro, a aresta afunda atrás da vizinha e debaixo do topo.
- Buraco, luz ou textura: aumente o brilho da foto. Se a face preta mostra o que está atrás (o céu, outro
  bloco), é um buraco (uma face escondida pelo vizinho). Se mostra a textura e continua quase preta, é luz
  0. Se vira a cor normal de uma textura escura, é a textura: confira a cor do pixel contra a textura vezes a
  sombra do lado (de dia, ~0,57 nas faces leste e oeste) antes de mexer na luz.

## O que foi medido
07/10/2026, as primeiras fotos da via contínua da ferrovia (o mundo teste_m4l, a divisa onde o dono troca
de bloco): um retângulo preto no lado da laje, o lado dos trilhos e as pontas dos dormentes ali. Com o
brilho ×6, o retângulo mostra a textura do lastro: luz 0. A vizinha da coroa do dono de nível 17 é a camada
cheia de 16 px (opaca), e o dono de nível 16 e 17 tem a colisão cheia. No LuzDaViaTest (os quads montados
como o cliente monta, contra a regra do jogo portada), sem a inclinação, 57.952 dos 464.896 quads de lado
das 12.032 chaves da via liam a luz de um vizinho (54.784 por ficarem no lado do bloco ou além dele); com
ela, 0. A inclinação de 1/128 px passa folgada do 1e-5 de bloco com que o Indigo chama duas coordenadas de
iguais.

⛑ A revisão de 08/10/2026, pixel a pixel. Os dormentes escuros à direita do `zoom_divisa.png` e os pontos
escuros das outras fotos **não eram luz**: eram o dormente podre, aceso normalmente. O lado dele sai
(17,13,11), que é a linha 10 da textura, (30,24,20), vezes 0,567. O lado do dormente normal sai (39,31,25),
a linha 4, (69,55,44), vezes a mesma sombra. No zoom, os 5.404 pixels de luz ~0 ficam todos na divisa, e os
2.234 com a cor do lado podre, todos fora dela. A mesma revisão achou a fresta da primeira versão, que
levava a aresta para fora: o teste agora reprova para fora (e reprova também se a aresta movida for a de
baixo: o canto de baixo abre).

## Como usar
- Ao fazer um modelo em código (ou um JSON) que passa do bloco, sem a oclusão de ambiente: incline as faces
  de lado paralelas para dentro (`GeometriaDoTrilho.inclinarParaALuz` faz a conta) ou confira que o vizinho
  do lado nunca é opaco.
- Toda mexida de leve num vértice (para a luz, contra o piscar): leve-o para dentro da peça e confira, no
  teste, que nenhum vértice movido sai da caixa e que nenhum canto é movido por duas faces
  (`LuzDaViaTest.aInclinacaoNaoAbreFresta`).
- Antes de mexer na luz por causa de uma peça escura, meça a cor contra a textura: a peça pode ser escura de
  propósito.
- Antes de cortar a colisão para fugir do "cubo cheio": a face além do lado continua rente. A colisão é
  do jogo (onde se anda); a luz se resolve no modelo.
- Teste pela conta: monte os quads como o cliente e confira o bit "rente" de cada face; a foto no jogo
  confirma.

## Os limites
- Só a luz flat (sem a oclusão de ambiente). Com ela ligada, a conta é outra (a da AmbientOcclusionFace),
  não medida aqui.
- O Sodium não está no pack: a regra dele não foi conferida no código.
- Ainda não visto no jogo depois do conserto (as fotos são do integrador: `/dd ferrovia ir divisa`). O
  dormente podre continua escuro nelas: é a textura.
- A fresta da inclinação para fora foi medida na conta (sub-pixel de perto: ~0,38 px a 1 bloco, em 1080p
  com FOV 70), não vista no jogo.

## De onde veio
[[../arquitetura/10-a-ferrovia]] ("A luz da via") ·
`mods/ruinas/src/main/java/com/devilsden/ruinas/estrada/GeometriaDoTrilho.java` (inclinarParaALuz) ·
`mods/ruinas/src/test/java/com/devilsden/ruinas/estrada/LuzDaViaTest.java` ·
[[duas-faces-no-mesmo-plano-piscam]]
