---
title: Com o Iris, mesmo sem shader, os tipos de desenho de um block entity saem na ordem inversa; as camadas na mesma face pedem o grupo da fila dele
atualizado: 20/11/2026
forca: FORTE
tema: jogo
responde: "com o Iris (ou o shader), a camada de cima do modelo sumiu" · "a ferrugem (o decalque, a faixa) some só com o Iris" · "com o Sodium sozinho aparece, com o Iris não" · "vou desenhar o block entity em duas passadas (duas texturas) na mesma geometria" · "a entidade aparece certa e o block entity não" · "vou mudar a ordem das passadas"
---

## A regra
- O Iris 1.7.6, **com ou sem shader**, troca a fila de desenho do jogo pela dele em todo quadro (o
  `FullyBufferedMultiBufferSource` do `batchedentityrendering`): ela guarda os desenhos e os desenha no
  fim, **um tipo de desenho (o `RenderType`) de cada vez**, na ordem de um grafo.
- No grafo, o tipo pedido depois de outro ganha a aresta "depois dele" só **dentro de um grupo**. O Iris
  abre um grupo para cada ENTIDADE (em volta do `renderEntity`), **nunca para os block entities**. Os tipos
  soltos saem da ordenação topológica (o `Digraphs.toposort(grafo, false)`: a busca em profundidade na ordem
  em que entraram, a lista invertida) na **ordem INVERSA** da 1ª vez que foram pedidos no quadro.
- Duas passadas de um block entity na mesma geometria, com texturas diferentes (a de baixo e a de cima),
  trocam de lugar: a de baixo é desenhada por último e, na mesma profundidade, ganha. No cutout, a camada de
  cima some onde a de baixo tem cor; onde a de baixo é transparente, ela fica.
- O conserto que não mexe em nada sem o Iris: abrir o grupo da fila dele em volta das passadas do block
  entity (o `maybeStartGroup` e o `endGroup` da interface `Groupable`; o `BufferSourceWrapper` do shader os
  repassa), como ele faz com as entidades. Pela reflexão, sem dependência no build:
  `com.devilsden.carros.OrdemDasPassadas`.

## O que foi medido
20/11/2026, a G0 da Alpha achou e a G0b provou (a vitrine da G0 no mesmo mundo, ao meio-dia): com o Iris
sem shader, o carro saía sem a ferrugem e os faróis, o avião sem as linhas e a sujeira, a escada de
embarque sem a pintura laranja; com o Sodium sozinho, tudo aparecia. Lido no jar do cache pelo `javap`: o
`MixinRenderBuffers` (a fila dele no `bufferSource()`), o `MixinLevelRenderer` do batchedentityrendering (a
fila aberta na cabeça do `renderLevel`, sem condição; o grupo só no `renderEntity`), o
`GraphTranslucencyRenderOrderManager` (o `begin`: a aresta só com o grupo aberto), o `MapDigraph` (os
vértices num `LinkedHashMap`) e o `Digraphs.toposort` (a pós-ordem e o `Collections.reverse`). Rodada com as
classes do próprio jar (o `de.odysseus` que o Iris traz), a conta devolveu, sem o grupo, a ferrugem, os
detalhes, a pintura 2 e a pintura, nessa ordem; com o grupo, a pintura, a pintura 2, os detalhes e a
ferrugem. Os números e as fotos de antes e depois: [[../arquitetura/09-os-carros]], "O desenho".

## Como usar
- Ao desenhar um block entity em mais de uma passada na mesma geometria (a camada por cima de outra, com
  outra textura): ponha as passadas dentro do grupo da fila do Iris (a `OrdemDasPassadas` faz isso).
- A entidade (o mob, a camada da criatura) já vem num grupo do Iris: as camadas dela saem certas.
- Antes de culpar o shader, rode o jogo com o Iris SEM shader: a fila é a mesma.
- A foto de prova é com o Iris instalado (a chave `-Pdevilsden.render=iris` do jogo de teste), nunca só
  com o Sodium.

## Os limites
- Lido e medido no Iris 1.7.6 do 1.20.1. Outro Iris pode mudar o grafo ou o nome da interface: sem ela, a
  `OrdemDasPassadas` não agrupa nada (o desenho de antes) e o log do Carros diz "nada a agrupar".
- Os tipos que o Iris põe noutra transparência (o `OPAQUE_DECAL`: só a camada dos enfeites de armadura,
  pelo `MixinSheets`; os translúcidos) vão em outro grafo, desenhado depois do opaco inteiro.
- Os outros desenhistas do pack (a cancela, os fios) não desenham camadas na mesma geometria: não entram aqui.
- Os outros caminhos (as camadas assadas numa textura só, um tipo de decalque, o afastamento das camadas)
  não foram medidos: a tinta de cada passada é a do veículo (a cor, a cor 2, a fuligem), e o grupo bastou.

## De onde veio
[[../arquitetura/09-os-carros]] ("O desenho") ·
`mods/carros/src/main/java/com/devilsden/carros/OrdemDasPassadas.java` ·
`mods/carros/src/test/java/com/devilsden/carros/OrdemDasPassadasTest.java` ·
`docs/design/estudos/alpha-jogavel/docs-novos/24-os-graficos.md` (a G0.16) ·
[[duas-faces-no-mesmo-plano-piscam]]
