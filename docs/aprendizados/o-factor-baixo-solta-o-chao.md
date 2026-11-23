---
title: O factor baixo do relevo do jogo solta o chão no céu; o piso se escolhe medindo
atualizado: 22/11/2026
forca: FORTE
tema: jogo
responde: "tem chão (lama, pedra, areia) flutuando no céu" · "vamos mexer no relevo (achatar, picos, montanhas)" · "vamos tirar os blocos soltos com uma feature" · "qual piso pôr no factor?"
---

## A regra
- No relevo de ruído do 1.20.1, o **`factor`** diz quanto a densidade cai por bloco acima do chão. Onde ele é baixo (0,625 nas zonas
  "estilhaçadas", o windswept savanna do jogo), a densidade cai só 0,0049 por bloco, e o ruído 3D (o `base_3d_noise`, até ~1) vence a
  mais de 100 blocos de altura: saem **ilhas de chão soltas no céu**. Todo relevo feito a partir do do jogo (o nosso achata o `offset`)
  herda isso.
- O conserto é um **piso no factor** (`max(piso, factor do jogo)`) no `sloped_cheese`: é ele que tira os flutuantes. Hoje o piso vale
  também na superfície preliminar do roteador, e isso muda a regra de superfície no fundo das covas ("Os limites"). Não é uma feature
  que derruba o que ficou solto: ela fica presa à janela de 3 × 3 chunks e pesa na geração.
- **O valor do piso se escolhe medindo, nunca no chute:** a curva não é monótona. Um piso mais alto corta o pescoço de um pináculo e
  solta a cabeça; um mais alto ainda tira a cabeça também. Meça com o ruído refeito (o terreno em blocos, sem as cavernas) e confirme num
  mundo novo com a varredura do save.
- Mexer no `offset` mexe no flutuante: o nosso achatamento sobe o offset baixo e empurra o pico do ruído para cima de zero (o ponto do
  print do dono dava −0,017 no jogo puro e +0,009 no nosso).

## O que foi medido
22/11/2026, a frente B1 dos ajustes da Alpha (o print do dono: a lente de 47 blocos de lama seca a 120 a 140 acima do chão):
- **No save do dono** (o escopo, 37.212 chunks): 10 peças do ruído com vão ≥ 20 (1.212 blocos), todas em factor de 0,625 a 1,63. As
  outras 171 (461 blocos) vinham de outras fontes (a tampa fina sobre a ravina, o degrau do espinho, o escombro da cratera): 161 delas
  em factor 3,5 ou mais (a mediana, 3,95).
- **A medida do piso** (2 sorteios de 240 áreas de 160 × 160 da semente do dono, pesadas pela fração de cada faixa no mapa): o factor do
  jogo dá ~45 peças com vão ≥ 20 por 100 km²; de 2,67 a 3,95, só o 3,0 deixou alguma (0,5 por 100 km², num dos 2 sorteios), e o 3,5
  zera nos dois. Os pedaços pequenos rente ao chão sobem e descem com o piso (no 3,95, mais que no 3,6). O piso de 3,5 muda 8,0% do
  mapa; acima de 3,95, 47% (o 3,95 é o factor de um terço dele).
- **No jogo** (um mundo novo com a semente do dono, 768 × 768 em volta do print, 23% da área em factor < 3,5; a varredura do
  `lab/varre_flutuantes.py`): com o piso 3,5, os pedaços de terreno da trava (o ALTO, a ilha no céu, e a ILHA, a ilha baixa ou a
  cabeça de pináculo solta) foram de 14 (1.473 blocos: a lente do print e a ilha de 158 entre eles) para 0, e o topo da área, de
  Y 186 para Y 92. Os 6 pedaços com vão ≥ 20 que ficaram (14 blocos) são de outras fontes. A tabela inteira está em
  [[../arquitetura/06-o-chao-do-mundo]], "O relevo".

## Como usar
- Toda mudança no relevo (o CENTRO, o ACHATAMENTO, os PICOS, o piso, uma função de densidade nova): um mundo NOVO com a semente do dono e
  `python lab/varre_flutuantes.py <save> --caixa -3424 464 -2657 1231 --zero` (a trava: os ALTOS e as ILHAS de terreno). O roteiro
  `ajuste-b1-flutuantes` gera essa área, a do print, e fotografa os mesmos lugares. Fora dela, a trava também acha as outras fontes
  (os degraus dos espinhos, as tampas das ravinas): no save do dono inteiro, 38 pedaços das zonas onde o piso não age.
- Para escolher um número do relevo sem o jogo: o ruído do 1.20.1 refeito em Python e o terreno em blocos nas células 4 × 8 × 4, com
  mais de um sorteio (os scripts da B1 em `C:\Users\pedro\.devilsden-build\arquivo-alpha\b1-medida-do-piso\`, com o LEIA.txt).

## Os limites
- **O piso alisa.** Os pináculos, os arcos e os beirais das zonas de factor baixo viram morros (o dono aceitou: "Pode alisar"). A
  altura real cai ali (na área medida, nas zonas de factor < 0,8, o topo médio foi de Y 74,1 para 68,8), embora o offset não mude.
  O vulcão com o platô em factor baixo (~6% deles) perde até ~20 blocos no pico.
- **O piso no roteador muda a superfície.** Com o piso também no `initial_density_without_jaggedness`, a superfície preliminar sobe
  nas zonas de factor baixo, e o fundo das covas e bacias perde a regra de superfície: mostra pedra crua (+6% de colunas de pedra no
  topo, na área medida). Para tirar os flutuantes, basta o piso no `sloped_cheese`; a troca no roteador é escolha do dono.
- **Só o relevo.** A tampa da ravina, o degrau do espinho e o escombro da cratera são de outras fontes e ficam.
- **Só nos chunks novos.** O save antigo guarda o chão solto já gerado; a emenda com o chunk novo vira degrau.

## De onde veio
`lab/gera_terra.py` (`FATOR_MINIMO`, `conferir_relevo`) · `RelevoDoErmoTest` · `lab/varre_flutuantes.py` · o escopo (`docs/design/estudos/alpha-jogavel/ajustes-22-11/escopo.md`,
a seção "B1") · [[../arquitetura/06-o-chao-do-mundo]] · [[foto-de-mudanca-so-em-mundo-novo]] · [[o-que-ficou-solto-desaba]]
