---
title: Duas faces pintadas de peças diferentes no mesmo plano piscam no jogo, e a prévia não mostra
atualizado: 14/11/2026
forca: FORTE
tema: jogo
responde: "a peça pisca (fica pontilhada) quando a câmera anda" · "na prévia está certo, no jogo não" · "vou encostar esta peça na parede (no piso, no plano)" · "a tranca (o degrau, o friso) some ou fica manchado"
---

## A regra
- Duas faces pintadas de peças DIFERENTES no mesmo plano, uma por cima da outra, brigam na profundidade
  do jogo (o "z-fighting"): cada pixel sai de uma, ao acaso, e o desenho pisca quando a câmera anda. A
  prévia do lab (`lab/previa_carros.py`) usa o z estrito e sempre desenha a mesma: não mostra.
- A peça encostada num plano fica a 0,3 px dele (a FOLGA de `lab/veiculos/_trem.py`, a do ADESIVO dos
  amassados: a 0,1, ainda brigava a partir de uns 72 blocos), ou a face dela que fica escondida é "nada"
  (o pé do que fica em cima de um piso, o lado de dentro do montante encostado na parede, o topo da viga
  embaixo do piso); as peças que se cruzam param na beira da outra.
- Ao mexer na posição, mova a peça sem mudar o tamanho: a caixa de UV do jogo segue o tamanho em px
  (com fração), e o gerador arredonda; a peça de 2,7 px pede a textura num lugar e o jogo a lê em outro.
- Não entram: as duas faces do MESMO plano (o mesmo quadrado: a ordem do desenho decide, sem pontilhar;
  o vidro dos carros é assim) e dois sólidos encostados de costas (as faces ficam uma dentro da outra).

## O que foi medido
07/10/2026, a revisão do M4A1b (os trens e o maquinário, mod Carros), a busca dos pares no modelo do
gerador (as faces pintadas, a geometria normal e os acessórios):
- **Antes:** 417 pares nos 11 tipos novos. Os que se viam de fora: o pneu de trás da empilhadeira no
  lado do contrapeso (20 px² de cada lado), as trancas no plano da porta do vagão fechado (escondidas
  atrás dela), os degraus no plano das longarinas (28 a 49 px² por canto, em todos os vagões e na
  locomotiva), a parede do contêiner nos trilhos (uma faixa de 0,5 px ao comprido), os cantos da cabine
  da locomotiva e do auto de linha, o topo do pedestal do reach stacker no da casa do motor, a beira do
  minério da gôndola na parede.
- **Depois:** 0. O `TrensTest.asFacesPintadasDePecasDiferentesNaoDividemOMesmoPlano` procura os pares
  nos .bbmodel e nas texturas (a face pintada é a que tem tinta em alguma camada); rodado nos arquivos
  de antes da correção, acusa a locomotiva logo de saída. A textura dos 11 caiu de 29,5 para 28,9 MB
  (as faces "nada" não pedem caixa).
- Os 15 carros de antes têm 277 pares pela mesma busca (o aro na roda, a caixa de roda no fundo da
  lataria...); ficaram como estão: a rodada do M4A1b não podia mudá-los.
- **05/11/2026, o conserto das respostas do dono (o carro-forte por dentro):** os montantes de 1 px dentro das prateleiras e das abas
  do baú deram 40 pares. O build inteiro achou (o `TrensTest`); a prévia não. O conserto: o montante 1 px na frente da beira, dois
  sólidos de costas.
- **06/11/2026, a frente 4C (as brigas escondidas):** o `TrensTest` para no PRIMEIRO tipo com brigas e esconde as dos outros; a
  réplica dele em Python (o mesmo critério, sobre o .bbmodel e as texturas) lista todas de uma vez (11 tipos, ~200 brigas). E o
  desenho emprestado de um tipo da rua (a cabine do `_caminhao.py`, a picape dupla, a bicicleta) traz as brigas dele, que o teste não
  confere nos da rua: no tipo novo, ou se acerta a cópia (o miolo da cabine 0,5 px para dentro, o aro 0,3 px para dentro do pneu, a
  lataria cortada em volta da roda), ou se declara a herança (o `CORTADOS`).
- **14/11/2026, a última passada da autoauditoria final:** os isoladores do terceiro trilho entravam 1 px nas pontas dos dormentes da
  via com o topo no mesmo plano e piscavam; agora ficam 0,5 px acima. Numa foto parada, o piscar não aparece: a prova é a conta do
  desenho.

## Como usar
- Ao desenhar uma peça encostada num plano (o friso, a tranca, o degrau, o que fica em cima de um piso),
  decida qual das duas faces aparece; a outra é "nada" ou fica a FOLGA para trás.
- Rode a busca (o TrensTest, nos tipos novos) antes de mostrar a prévia; se o par parece escondido
  (embaixo do piso, dentro do estrado), mude a peça mesmo assim: o teste não sabe o que se vê, e o
  veículo tombado mostra o que fica embaixo.

## Os limites
- A busca olha a pose do arquivo e a forma normal; as formas amassadas, as peças de grupos girados
  diferentes (a lança, os truques girados) e os acessórios entre si ficam de fora.
- Não foi visto no jogo (a regra vem da profundidade do jogo e das revisões); a distância de 0,3 px é a
  dos adesivos (a revisão de 06/10/2026: a 0,1, brigava a partir de uns 72 blocos; o carro se desenha até
  128).

## De onde veio
`lab/veiculos/_trem.py` (FOLGA e o começo do arquivo) · `lab/amassados.py` (ADESIVO) ·
`mods/carros/src/test/java/com/devilsden/carros/TrensTest.java` · [[../arquitetura/09-os-carros]] ·
[[o-modelo-invertido-inverte-a-rotacao]]
