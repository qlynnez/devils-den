---
title: A mancha grande de desgaste vira pele de onça; o objeto parado se desgasta em ponto, linha e escorrido
atualizado: 21/11/2026
forca: FORTE
tema: jogo
responde: "vamos pôr ferrugem (sujeira, desgaste) em X" · "a ferrugem parece camuflagem" · "mais enferrujado" · "o veículo novo precisa de ferrugem" · "o queimado (a fuligem) parece camuflagem"
---

## A regra
- **A mancha grande e espalhada igual pela superfície toda lê como camuflagem** ("pele de onça"), não
  como desgaste, mesmo quando a quantidade parece certa na prévia. O ruído com limiar dá manchas do
  mesmo jeito em todo lugar: o olho vê o padrão, não o tempo.
- O objeto **parado** se desgasta em **ponto, linha e escorrido**, nos lugares de onde o desgaste vem:
  as emendas e os rebites, a volta das janelas e das portas, as bordas, a parte de baixo, o aço
  (as pernas, as dobradiças), e o que a chuva leva para baixo. O desbote fica na pintura (o tom), não
  numa mancha por cima.
- O **grau** muda a quantidade de pontos e de linhas, não o tamanho da mancha: mesmo o "muita" é ponto.
  A mancha pesada fica para o que **quebrou** (o destroço), onde ela conta outra história.
- **Meça** no teste: a parte da pele com a cor da ferrugem por grau e a **maior mancha ligada** (4
  vizinhos). O teto da mancha separa o ponto da camuflagem.

## O que foi medido
- **Os carros (M4a, 06/10/2026):** a ferrugem em manchas iguais pela lataria toda parecia pele de onça;
  passou a começar embaixo e nas bordas, com escorridos ([[../arquitetura/09-os-carros]], "O que as
  rodadas ensinaram"). O vidro trincado com muitos impactos parecia camuflagem; ficou com 1 ou 2.
- **Os aviões (M4A2a, 08/10/2026):** a primeira foto do jato médio saiu com manchas laranja grandes
  pela fuselagem e pelas asas; o dono comparou com a pele de onça dos carros e escolheu "Mais fina e
  menos". Antes: na camada 3 (a muita), de 43 a 57% da textura laranja, e a maior mancha ligada de até
  7.662 texels (o tonel da asa). Depois (`lab/veiculos/_aviao.py`, "o desgaste"; o AvioesBaseTest): a
  pele laranja de 0,3 a 1,2% na pouca, de 0,8 a 1,9% na média e de 1,7 a 3,5% na muita, a maior mancha
  de 1 a 10 texels; a sujeira (as emendas, os escorridos, o pó, a barriga) faz o resto. A mancha pesada
  ficou numa camada própria, só do destroço (de 43 a 65% da seção, manchas de até 3.006 texels).
- **O queimado (a revisão do M4A2a, 08/10/2026):** a fuligem na máscara do destroço (o ruído com limiar,
  mais denso embaixo, com os escorridos que descem das janelas) tingida de preto saiu uma camuflagem
  cinza na prévia, o mesmo erro com outra cor. A fuligem ganhou a regra dela, numa camada própria: o
  fogo SOBE (a coroa, as plumas que saem das janelas e das portas, a borda rasgada, a raiz da asa),
  nada embaixo, e a cor queimada domina. Medido: acima das janelas de 31 a 85% com a fuligem, abaixo
  delas de 0 a 2,4%, embaixo de 0,9 a 1,6%, a casca toda de 18 a 33% (a máscara do destroço: 49,6,
  45,3 e 74,9%).

## Como usar
- Todo veículo, prop ou prédio novo com desgaste: comece pelos lugares (as emendas, as bordas, o aço,
  embaixo, abaixo das aberturas) e pelo escorrido; deixe a mancha para o estado quebrado.
- O alumínio e o plástico não criam ferrugem laranja: o alumínio oxida em giz claro (pouco contraste),
  e o laranja fica no aço e nos parafusos.
- Ponha o teto da mancha ligada e o teto da cor no teste do gerador (a prova: uma mancha de 12 x 12 de
  propósito tem de reprovar).
- O fogo (o queimado): a fuligem de onde a fumaça sai e para cima (as aberturas, a coroa, a borda
  rasgada), sobre a cor queimada; meça a fuligem acima e abaixo das aberturas e embaixo, e a parte em
  comum com a mancha do destroço (a prova: a máscara do destroço no lugar dela tem de reprovar).

## Os limites
- **A prévia engana para mais e para menos:** a prévia ampliada mostra cada ponto; o jogo, a 40 m,
  mostra a média. A palavra final é a foto no jogo.
- Pouco demais some (o avião "novo"): o grau mais baixo ainda precisa das linhas sujas das emendas.
- A mancha pesada no destroço também é padrão se todo destroço for igual: o grau de destruição muda a
  chance. O fogo não é a mancha do destroço pintada de preto: a fuligem tem o lugar dela (de onde a
  fumaça sai, e para cima), e o teste mede a altura e a parte em comum com o destroço.

## De onde veio
`lab/veiculos/_aviao.py` ("o desgaste": desgaste, GRAUS, RegraDoDesgaste) · `lab/gera_carros.py` (propensao) ·
[[../arquitetura/13-os-avioes]] · [[../arquitetura/09-os-carros]] · [[../design/01-capitulo-1-ambientacao]] ·
[[nada-com-cara-de-padrao]] · [[o-detalhe-de-todos-vira-padrao]]

Onde valeu de novo: [[../arquitetura/21-as-criaturas]] (a pele da criatura, a 2.8).
