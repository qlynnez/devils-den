---
title: O vidro — a vidraça que trinca, fura, parte ao meio ou estilhaça no ponto do golpe (a frente 2G da atualização de variação)
atualizado: 17/10/2026
cobre: mod Ruínas (bloco/VidroQuebravel, cidade/QuebraDoVidro, cidade/VidroNaConstrucao, as linhas dos vidros do BlocosRuinas, da Construcao, da ObrasDaIndustria, da ObrasDoMetro e do Mobiliario, a camada translúcida do cliente), dev (IrNoVidro: /dd vidro ir, contar e golpe), lab/gera_vidro.py, os testes QuebraDoVidroTest e VidroNaConstrucaoTest e o roteiro variacao-vidro
---

# O vidro (a frente 2G da atualização de variação, 17/10/2026)

O pedido do dono está em [[../design/01-capitulo-1-ambientacao]], "A atualização de variação (pedido do dono, 16/10/2026)", item 4: em
vez de blocos inteiros, "gerar formas circulares/geométricas no ponto exato do impacto — com níveis de quebra (um clique pode rachar pela
metade, ou estourar de primeira com certa probabilidade)". O plano, os nomes, o sal e o contrato estão em
`docs/design/estudos/variacao/plano.md` (§6.1, §8 a §10); os desenhos e a tabela do golpe, no `estudo-vidro-e-decoracao.md` (A2 a A4) da
mesma pasta. **Tudo aqui é proposta do agente**, salvo o que está entre aspas; os números medidos têm a data.

## Como funciona

### A vidraça (o bloco)
- **A placa** (`VidroQuebravel`, Ruínas): 16 × 16 × 2 px no meio do bloco, o lugar do painel ligado dos dois lados de antes, sem os braços.
  Dois registros: `vidraca` (o vidro comum, sujo) e `vidraca_fume` (o escuro do comércio e das torres). O estado: o eixo (`axis`: x, a placa
  corre de leste a oeste; z, de norte a sul), o **estágio** e o **ponto** do impacto (0 a 8). São 90 estados por material.
- **Os cinco estágios:** o inteiro (a arte do vidro sujo e do fumê de antes); o trincado (5 a 8 linhas tortas, de tamanhos diferentes,
  saindo do ponto, e 1 ou 2 anéis quebrados; no fumê, o craquelado miúdo do temperado em volta do ponto e 3 ou 4 linhas); o furado (o
  trincado com o buraco serrilhado de 2 a 3 px no ponto, a beira clara); a metade (a metade com o ponto caiu pela linha torta do meio, ficam
  os cacos presos no caixilho e as trincas saindo da quebra); o estilhaçado (só os cacos presos nas quatro bordas, 3 artes).
- **Os 9 pontos** são os de dentro, em px do modelo: 4, 8 e 12 nos dois sentidos (o ponto p é a coluna p % 3 e a fileira p / 3, o 0
  embaixo, no u menor). **O golpe vai para o ponto mais perto da grade de 4 px:** perto da borda o furo fica até ~4 px para dentro do lugar
  exato do clique (a sugestão 29 da crítica, para o dono saber), porque os 8 pontos de borda e de canto ficaram fora (o corte).
- **A colisão:** a placa inteira no inteiro, no trincado e no furado; a metade que sobrou na metade (`QuebraDoVidro.metadeQueSobrou`:
  a esquerda, a direita, a de cima ou a de baixo, pela regra do ponto); nenhuma no estilhaçado (passa-se). O contorno é sempre a placa
  (para mirar o golpe). As bordas entre duas placas coladas no mesmo plano não se desenham (o `skipRendering`, como o painel do jogo: a
  lição das duas faces no mesmo plano); a face de trás tem a UV espelhada (o furo de dentro bate com o de fora); a camada é a translúcida.
- **A arte** (`lab/gera_vidro.py`, por código; 31 texturas por material, a borda, a placa e os 62 filhos, os blockstates, os itens, o loot
  e os nomes pelo setdefault; os arquivos levam o id ou o prefixo vidraca_): nada simétrico (as linhas em ângulos desiguais, o miolo de
  um ou dois pixels); a prévia ampliada com `python lab/gera_vidro.py --previa` (10x, sobre o tijolo; a de fundo escuro, o interior, foi
  conferida na frente).

### O golpe (o jogador)
- **O gancho** é o `attack` do bloco no 1.20.1 (o do bloco de nota): o servidor o chama a cada "começou a quebrar" no sobrevivência. O
  **ponto** é refeito no servidor pela mira (`jogador.pick(6.0, 1.0F, false)`, o raio contra o contorno da placa) e vai para o mais perto
  dos 9; se o raio não pega a placa, o meio.
- **1 clique = 1 golpe:** o `getDestroyProgress` fica em 0 (o jogo não manda outro "começou" enquanto o botão segue apertado no mesmo
  bloco; soltar e clicar de novo é o próximo golpe). Segurar o botão não quebra mais (a pergunta 12 ao dono, o padrão).
- **A tabela** (`QuebraDoVidro.chances`; comum / fumê, a cada clique, do estágio de agora):

| de \ para | trincado | furado | metade | estilhaçado | vão |
|---|---|---|---|---|---|
| inteiro | 45 / 40 | 25 / 5 | 15 / 5 | 5 / 15 | 10 / 35 |
| trincado | — | 40 / 0 | 30 / 10 | 10 / 30 | 20 / 60 |
| furado | — | — | 50 / 30 | 25 / 30 | 25 / 40 |
| metade | — | — | — | 60 / 50 | 40 / 50 |
| estilhaçado | — | — | — | — | 100 |

  O comum estoura de primeira em 10% (15% contando o estilhaçado) e some em média em **2,88 cliques**; o fumê, em 35% (50%) e **1,89**
  (a conta da cadeia, `QuebraDoVidro.mediaDeCliques`, e 200 mil vidros sorteados no teste: 2,883 e 1,894; 17/10/2026). O ponto do 1º
  golpe fica; o golpe a mais de 6 px dele soma 20% ao vão (o vidro não aguenta dois impactos); a ferramenta na mão (espada, picareta,
  machado, pá, enxada) dobra o vão do inteiro.
- **Nada cai** (como o vidro do jogo). O som e as partículas são os do vidro do jogo: o trincado, a quebra baixa e aguda; o furado e a
  metade, a quebra média e os cacos no ponto; o estilhaçado, a quebra e os cacos pela placa; o vão, a quebra do jogo (`destroyBlock` sem
  soltar nada). O criativo quebra inteiro (o jogo não chama o attack); o toque de seda tira o vidro do jeito do jogo e só o **inteiro** cai
  (o loot pede o estágio inteiro).

### A geração (o mundo)
- **O desenho não muda.** O Volume guarda a peça (`VIDRO_X/Z`, `VIDRO_QUEBRADO_X/Z`, `VIDRO_FUME`) como antes; a `Construcao` escolhe o
  bloco pela peça, pela vizinhança no desenho e pela semente do prédio, como o comércio (`VidroNaConstrucao.daPeca`, contrato §8.7, conta
  pura). Assim o `HASH_DOS_DESENHOS`, a planta e a sinalização das 5 cidades e os cômodos da decoração (que lê a peça) ficam iguais; só o
  mundo muda, e a foto é em mundo novo. A mistura de inteiro, quebrado e vão de cada prédio é a de hoje.
- **O inteiro** fica inteiro; no prédio de estado abaixo de 0,8, 15% dele sai trincado de um ponto de dentro (nunca furado, metade nem
  estilhaçado). **O quebrado** de hoje sai trincado 30%, furado 25%, metade 25%, estilhaçado 20% (`VidroNaConstrucao.doQuebrado`); no
  prédio destruído (o estado abaixo de 0,5, até 0) a metade ganha até 5 pontos e o estilhaçado até 10, do trincado e do furado. O ponto é
  um dos 9, pelo dado da peça.
- **O material do quebrado:** o desenho não guarda se o vidro quebrado era fumê; a peça quebrada fica com o material do vidro inteiro
  mais perto no mesmo plano, até 3 em volta (o anel mais perto decide; no empate, o comum): a pele de vidro fumê quebra em fumê (proposta
  do agente; antes, o quebrado da torre fumê saía no vidro claro).
- **Os outros escritores** não têm o desenho do prédio: o dado da posição do mundo (`VidroNaConstrucao.daPosicao`). A indústria (a
  `ObrasDaIndustria.obra`, pelo `estado` com a posição) e o metrô (bloco a bloco na faixa de vidro): o inteiro 85% inteiro e 15% trincado,
  o quebrado na divisão do prédio de estado 0,5, sempre o comum. O abrigo do ponto de ônibus (o temperado, `VidroNaConstrucao.doAbrigo`):
  o quebrado só trinca (45%) ou desaba em cacos (55%), nunca fura nem parte ao meio.
- **As bases militares, o aterro sanitário e a energia** passam a posição nas cinco chamadas do `ObrasDaIndustria.estado`
  (`ObrasDaBase` 2, `ObrasDoAterroSanitario` 1, `ObrasDaEnergia` 2; a costura da integração da onda 2, 17/10/2026): o vidro deles trinca
  como o da indústria. As digitais dessas obras não mudam (o vidro é o bloco do mundo, não a conta do desenho). Só a peça dos bloqueios
  militares chama o `estado` sem a posição (nenhuma delas é de vidro).
- **Os três blocos de antes** (`vidro_sujo`, `vidro_quebrado`, `vidro_fume`) ficam registrados, com as constantes renomeadas
  `VIDRO_SUJO_DE_ANTES`, `VIDRO_QUEBRADO_DE_ANTES` e `VIDRO_FUME_DE_ANTES`, fora da geração (os saves de teste do dono não perdem bloco).
- **O sal** é o `SAL_VIDRO` (`0x71D2_0A00_0ACA_2020L`), com os canais 2020 a 2028 (2029 a 2039 de reserva), num long, nunca num double[]
  (a lição da semente no double).

### As medidas (o `VidroNaConstrucaoTest`, as 3 metrópoles e as 2 vilas do mundo 11, 17/10/2026)
- 344.868 vidros; 287 ns por peça (o custo da conta, só impresso).
- O inteiro: 15,0% trincado nos prédios de estado abaixo de 0,8 (alvo 15%); nenhum furado, metade nem estilhaçado.
- O quebrado (188.707): trincado 28,6%, furado 24,6%, metade 25,5%, estilhaçado 21,4% (a conta pelo estado de cada prédio: 28,7, 24,4, 25,6
  e 21,3).
- **A forma mais comum** (o estágio e o ponto) dos vidros não inteiros de cada cidade: 2,9 a 6,9% (o teto do plano, 40%); o estágio mais
  comum sozinho, 33 a 39%. **Das 6.304 fachadas com 6 ou mais vidros quebrados, nenhuma toda na mesma forma**; uma toda no mesmo estágio
  (com os pontos diferentes).
- A fachada fumê: nos prédios só de fumê inteiro, 98,4% dos quebrados saem fumê.

## Onde quebra, e como se percebe
- **O cubo roxo:** um estado sem modelo (rodar o `lab/gera_vidro.py`; o `conferir` dele conta os 90 estados de cada material).
- **O furo fora do lugar:** a mira do servidor é a do tique de antes (na grade de 4 px, desprezível); se a foto mostrar, o pacote com o
  ponto do cliente (a rede da Fabric, já usada na Atmosfera) fica para depois.
- **A borda no meio do vidro:** duas placas coladas de eixos diferentes não escondem a borda (só as do mesmo eixo); o painel de antes ao
  lado da vidraça também não.
- **O vidro claro na fachada fumê:** a peça quebrada sem vidro inteiro a até 3 em volta sai no comum (raro: 1,6% dos quebrados das torres
  só de fumê).
- **Os cacos na emenda** (a revisão da frente, 17/10/2026; a conferir na foto): o estilhaçado desenha os cacos nas quatro bordas, mas na
  janela de 1 × 2 da casa e na pele de vidro a borda de cima ou de baixo é a emenda com o vidro vizinho, sem caixilho no desenho; com o
  vizinho vazio ou também estilhaçado, os cacos dela ficam como uma faixa no meio do vão. Se a foto incomodar: a emenda (o corte, §6.1)
  ou o estilhaçado só com os cacos das bordas que têm parede.
- **O golpe sempre no meio:** o `/dd vidro ir` mira o meio do bloco, então o `golpe mira` logo depois acerta o ponto 4; o roteiro gira a
  câmera 7 graus (`tp @s ~ ~ ~ ~7 ~-7`) para o golpe fora do meio.

## O que ficou fora (o corte do plano, §6.1)
A opção B (menos janela vazia: a pergunta 11 ao dono), a emenda das janelas de 1 × 2 e 2 × 2 (os 8 pontos de borda e de canto), a fileira
de furos de bala (a pergunta 13), os cacos no chão no golpe, o som próprio da trinca, a flecha que trinca no ponto, segurar o botão como
golpes, a trinca que passa para o vidro vizinho, o terceiro material (o aramado), o terremoto da Atmosfera trincando os vidros.

## O que conferir antes de mexer
- Os testes: `QuebraDoVidroTest` (a tabela soma 1, a média de cliques ±0,2 e o sorteio, o estouro de primeira, os modificadores, o ponto
  mais perto, o acerto em px nos dois eixos, a metade longe do ponto) e `VidroNaConstrucaoTest` (o mesmo duas vezes, o inteiro nunca quebra,
  as frações por tipo de prédio, a forma mais comum, as fachadas, o fumê, o abrigo e as obras, os canais); as provas de que o desenho não
  mudou são o `QuedaNaMetropoleTest` (o `HASH_DOS_DESENHOS`, as plantas e a sinalização das 5 cidades) e o `InterioresTest` da decoração.
- No jogo: `/dd vidro ir ESTAGIO INDICE VISTA DIST ALT [TIPO]` (o estágio: inteiro, trincado, furado, metade ou estilhacado; o tipo: o do
  prédio, fume ou abrigo), `/dd vidro contar RAIO` e `/dd vidro golpe X Y Z` (ou `mira`: a vidraça que a câmera mira; o sorteio pelo
  lugar, a mesma sequência em todo mundo novo); o roteiro `mods/dev/roteiros/variacao-vidro.txt` (o mundo novo teste_var_vidro).
- Os números (a tabela, as frações, o raio do material) são proposta do agente, para o dono revisar pelas fotos.

Vizinhos: [[00-mapa]] · [[08-cidades-e-estradas]] (os prédios e o ponto de ônibus) · [[14-a-decoracao]] (os cômodos, que leem a peça) ·
[[15-a-industria]] · a lição [[../aprendizados/o-escritor-e-quem-chama]] (os chamadores do `ObrasDaIndustria.estado`)   Origem: [[nada-com-cara-de-padrao]] · [[arte-texturas-e-modelos]] · [[sem-fogo-nem-lava]]
