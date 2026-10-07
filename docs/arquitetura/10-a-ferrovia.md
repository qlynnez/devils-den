---
title: A ferrovia — a malha, o traçado, os donos das colunas e o perfil do trilho (M4A1a)
atualizado: 07/10/2026
cobre: mods/ruinas, pacote povoado (Ferrovias, Roteador, Desenho) e pacote estrada (PerfilDoTrilho); a Via.FERROVIA do Povoados; os campos ferrovias e perfilDoTrilho do Rodovias; os testes FerroviasTest, DesenhoTest e PerfilDoTrilhoTest; o comando ferrovia perfil (ComandosFerrovia) e a malha no mapa do povoados (MalhaFerroviaria) do devilsden_dev
---

# A ferrovia (mod Ruínas, M4A1a)

## O que é

A malha ferroviária do capítulo 1. O pedido do dono, de 06/10/2026 ([[transportes-m4a1]],
[[../design/01-capitulo-1-ambientacao]]): ferrovias ligando as grandes cidades, com desvios que levam às cidades
menores. As decisões dele de 07/10/2026 ([[respostas-do-ajuste-m4a]]; o plano está em
`docs/design/estudos/m4a1/plano-m4a1a.md`, e o estudo em `docs/design/estudos/m4a1/`):
- **D1, a bitola:** "Deixe o trilho com 3 blocos de largura, criando um bloco único para ele." É a via larga do
  estudo (o "bloco dono" desenha a via inteira). Aqui entra só a conta das colunas donas (Desenho); o bloco e o
  modelo são da rodada 1b;
- **D2, o trem nas metrópoles:** "A linha deve terminar em um pátio fora da cidade [...]; mantenha cerca de 3 pátios
  a cada 10 metrópoles." Só pátios terminais, fora do círculo, e ~30% das metrópoles com pátio (leitura do agente: só
  essas entram na malha).

**O que existe hoje (rodada 1, 07/10/2026): só a conta pura.** A rede, o traçado, os donos das colunas, o perfil e
os tipos das passagens são calculados e testados, mas nada é construído no mundo ainda: os blocos (lastro, trilho,
cancela) são da rodada 1b, e a construção no chunk (`Trilhos`, a ordem no `Estrada.place`, os postes) é da rodada 2.
Para ver a malha hoje: o mapa do `/dd povoados` e o `/dd ferrovia perfil` ([[05-ferramentas-de-teste]]).

Tudo é proposta do agente, com os números medidos abaixo, para o dono julgar pelo mapa e pelas fotos.

## Como funciona

### Quem tem trem e quem liga com quem (Ferrovias)
- **Quem tem trem:** a metrópole cujo dado (com o sal do trem) fica abaixo de `FRACAO_COM_TREM` = 0,31. Só elas
  entram na malha.
- **Quem liga com quem**, entre as com trem: o par é uma linha se a distância fica até `LIGACAO_MAXIMA` = 16.384, se
  nenhuma outra metrópole com trem fica mais perto das duas que elas entre si (o grafo de vizinhança relativa, RNG), e
  se uma é a vizinha com trem mais perto da outra, ou com 50% (o dado do par). A conta é simétrica: pedida de qualquer
  ponta, dá o mesmo.
- **A metrópole com trem cujas linhas todas falharam** (o pátio não coube, a rota não saiu, as alturas das pontas não
  cabem na subida) fica sem pátio.

### O pátio (só terminal)
- Um por linha, em cada ponta: reto e radial, de raio + 48 (a porta, com o para-choque) até raio + 368 (a garganta,
  onde a linha começa); na diagonal, 226 passos.
- **O rumo:** dos 5 rumos octilineares mais perto da direção da outra metrópole, o primeiro que passa nos testes, com
  30° de penalidade na diagonal (as pontas da cruz de avenidas são N, L, S e O). Os testes: o rumo ainda livre na
  metrópole; o pátio mais 256 blocos de linha longe de vulcão (640), de vila (raio + 64) e de outra metrópole (raio +
  100); nenhum ponto de rodovia a menos de 24 mais a meia largura; a 15° ou mais das saídas das rodovias da metrópole.
- **As vias:** a principal, da garganta ao para-choque, e de 1 a 4 laterais (o dado do pátio), em escada: cada uma
  sai da anterior por uma corda (4 × (4, 1) no eixo, 6 × (4, 3) na diagonal), seguida da reta paralela, a 4 blocos
  (ou 4,24 na diagonal), até a linha do para-choque; entre as pernas dela, a única dobra é a de 14°, no fim da corda. A primeira sai a
  24 passos da garganta, e cada via seguinte sai da anterior 16 passos depois do fim da corda dela (as agulhas do
  mesmo lado ficam a 32 passos no eixo, 37 na diagonal); as do lado esquerdo começam 8 depois.
- **A altura H:** plana no pátio inteiro, a mediana do chão cru em 9 pontos do eixo, mais 1: o topo do lastro fica no
  topo do chão.
- O registro é o do plano: `Patio` com a principal, as vias (cada uma um `Trilho` de papel PATIO), as meias larguras
  de cada lado do eixo e H, mais a metrópole, a outra ponta e o rumo.

### O traçado (Roteador)
- **A rota:** um A* numa grade de 128 blocos (64 no ramal), ancorada no meio de um bloco. O estado é o nó, o rumo
  (de 0 a 7) e os passos retos desde a última curva; entre duas curvas há pelo menos 2 passos (3 no ramal), e os rumos
  a mais de 90° da direção geral ficam proibidos (sem laço). O custo é o comprimento, mais 250 por curva (× 0,9 a 1,1
  por linha), mais a penalidade perto das rodovias.
- **Os obstáculos:** discos em volta das vilas (raio + 64), das metrópoles de fora (raio + 100), das duas pontas
  (raio + 30), dos pátios das outras ligações (meio comprimento + 40) e dos vulcões (640). Um nó a menos do disco mais
  0,75 da grade fica fechado.
- **Perto da rodovia** (plano §3.9): a cada 16 blocos do caminho, se uma rodovia passa a menos de 48 e o ângulo entre
  as duas é menor que 45°, a rota paga 4 por bloco. Cruzar a 45° ou mais não paga.
- **O fechamento:** a menos de 4.000 (octil) do começo da reta final, a busca tenta fechar com 1 a 3 pernas
  octilineares, só com curvas de 45°, cada perna com espaço para os arcos de raio mínimo, sem obstáculo. A linha
  chega reta na garganta (400 blocos). O ramal pode deslizar a porta até 32 de lado, para chegar reto sem um "S".
- **O arco em cordas** (trilho.md seção 4): cada vértice de 45° vira retas de inclinação 1/4, 1/2 e 3/4, com os
  vértices nos meios dos blocos; a dobra é de no máximo 14°, e o fim do arco cai num meio de bloco da perna seguinte.
  O raio é sorteado entre 224 e 384 (192 a 300 no ramal) e encolhe de 8 em 8 até 160 se a perna for curta; entre dois
  arcos sobra pelo menos um passo reto.
- **As travas:** a linha não existe se algum ponto passar a mais de 2.000 do segmento entre as gargantas (é o que
  segura a localidade), se passar a menos de raio + 48 de uma vila ou raio + 40 de uma metrópole que não é ponta, se
  cair na região vulcânica, se passar em cima de outro pátio, ou se for mais de 1,5 vez a reta entre as gargantas.
- O resultado é a lista de pernas (`Perna`: passos iguais de uma das 32 direções, saindo do meio de um bloco) e o
  `Trecho` com `Via.FERROVIA` (os vértices e um ponto a cada 4 blocos).

### O ramal e o "ao lado"
- 30% das vilas (o dado do ramal) cuja linha mais perto passa entre raio + 700 e 2.500 do centro ganham um ramal: o
  "desvio que leva a uma cidade menor".
- **A agulha:** na estação da linha mais perto do centro da vila, recuada min(1.200; 0,7 × (d − raio − 48)), numa
  perna reta da linha (32 blocos retos de cada lado) e a 520 ou mais das pontas. O ramal sai pela corda (a de 1/4 da
  linha reta, a de 3/4 da diagonal): a curva da agulha tem raio 224 e começa no ponto da agulha.
- **A porta:** cardeal, a mais perto da direção da agulha e a 15° ou mais das saídas das rodovias da vila, a raio +
  48 do centro (deslizada até 32 de lado). Os últimos 160 blocos são retos e planos: a plataforma da estação do M4A1b.
- **As travas:** tudo a até 4.000 da vila; longe das outras vilas, das metrópoles e dos pátios; sem cruzar linha
  nenhuma (a mãe, só depois da agulha) nem o ramal de semente menor de outra vila; a plataforma a 16 ou mais das
  rodovias; nos últimos 400, só cruzamento com rodovia a 45° ou mais; e no máximo 2 vezes a reta da agulha à porta.
- **"Ao lado":** a vila com uma linha a menos de raio + 400 do centro. É só um dado (`aoLado`: a linha, a estação e
  a distância), para a parada do M4A1b.

### Os donos das colunas (Desenho)
- Em cada passo do eixo dominante de cada perna, UMA coluna é dona: a do eixo menor `floorDiv(2·b·t + q, 2q)`, com o
  meio arredondado para cima (+x ou +z do mundo). O desvio do eixo para o meio da coluna sai em px, de −8 a 7, exato
  porque o passo da corda é de 1, 2 ou 4. A conta é inteira e não depende do sentido da perna. ⚠ Nunca pelo
  `Povoados.posicao`: nas inclinações 1/2 e 1/4 o eixo passa entre duas colunas, e o ponto flutuante daria dois donos
  ou nenhum.
- O `Dono` diz a coluna, a direção (de 0 a 15, as 16 direções mod 180°), o desvio, a dobra (no vértice: a direção que
  sai e o lado da meia via que sai, para a forma do vértice não ficar ambígua), a estação, o papel e a semente do
  trilho. Que bloco e que estado isso vira é da rodada 2 (a tabela de formas é da rodada 1b).
- **A coluna disputada:** LINHA antes de PATIO antes de RAMAL, depois a via principal antes das laterais, depois a
  semente menor (`Desenho.PRIORIDADE`). A via que sai de outra perde as 2 primeiras colunas na reta e as 3 primeiras na
  diagonal: "a agulha foi arrancada".
- A conta é pedida por retângulo (o chunk mais a folga): os donos de um chunk são os mesmos da linha inteira recortada.

### O perfil (PerfilDoTrilho)
- **A altura é o topo do lastro**, em blocos com fração (a superfície; o chão cru y tem a superfície em y + 1). Em
  px, de 2 em 2: `topoDoTrilho(...)` = 2·round(8·altura). É a função da altura do trilho (plano §3.2): os trens do
  M4A1b a usam no lugar do `Frota.degrau`.
- **O natural:** o chão cru (mais 1) a cada 32 blocos, com o espelho nas pontas, a mediana das 7 em volta e a média
  com peso no meio em ±4 estações (±128).
- **As pontas:** a linha fica presa no H do pátio de cada ponta, com a diferença somada até 160 blocos
  ([[emendar-somando-a-diferenca]]); o ramal, na altura da linha mãe na agulha e 16 blocos depois (os dormentes ainda
  se tocam), e plano na plataforma.
- **As restrições** (um intervalo de estações com mínimo e máximo): as pontas, os pinos das passagens. Cada uma só
  entra se couber com todas as já aceitas, pelo teste aos pares (exato para a subida com faixas por intervalo); a que
  não cabe vira CORTADA. Depois, a soma da diferença em cada pino (some em max(64; 1,5 × diferença / subida)) e o
  envelope: as bordas mínima e máxima de cada estação, e uma ida e uma volta de "no máximo a subida desde o vizinho".
  A subida máxima, 1 em 40 na linha e 1 em 30 no ramal, vale entre toda estação, com as inseridas.
- **As obras**, pelo chão cru das estações regulares: TÚNEL onde o corte passa de 16 em 2 estações seguidas ou mais
  (as bocas onde o corte vale 16); VIADUTO onde o aterro passa de 10 (mais uma estação de cada lado se ali passar de
  6) e na zona do POR_CIMA; LEITO no resto e na zona do NIVEL. O pátio é todo PATIO.

### As passagens (os cruzamentos com as rodovias)
- **Onde:** só geometria. O trilho em pedaços de 1.024 blocos, as rodovias perto de cada pedaço (as da rede, nunca
  rua), e as polilinhas cruzadas em caixas de 32 pontos (`Ferrovias.cortes`). Sai a estação no trilho, a rodovia, a
  estação nela e o ângulo θ.
- **O tipo** (a regra da cancela, critica 2.4), com Δ = natural − topo do asfalto:
  - POR_BAIXO, só debaixo de uma ponte que a rodovia já tem (nos 3 pontos que o lastro cobre): o topo do lastro em
    ⌊asfalto mínimo⌋ − 6 ou menos (5 blocos livres debaixo do tabuleiro);
  - NIVEL, sem ponte, com θ ≥ 25°, a rampa ≤ 1 bloco (quanto o trilho subiria atravessando a pista, seguindo o
    asfalto) e −10 ≤ Δ ≤ 8: o topo do lastro PRESO no topo do asfalto (a regra da laje), numa estação inserida no
    ponto exato;
  - POR_CIMA, com θ ≥ 15° e até 10 de ajuste: o topo do lastro no topo do asfalto máximo + 6 na zona do tabuleiro;
  - CORTADA: o resto, e toda restrição que não cabe (as passagens vão em ordem de ajuste crescente).
- **Trilho contra trilho:** o de menos prioridade fica CORTADA ali, e o outro não ganha passagem nenhuma; o ramal
  que cruza a própria mãe a menos de 80 blocos da agulha não conta. Na malha medida não houve nenhum: o caminho é
  conferido com duas linhas de mentira (`oTrilhoContraTrilhoFicaCortadoSoNoDeMenosPrioridade`).
- O trilho só lê o greide da rodovia: o perfil dela é o mesmo antes e depois de o trilho perguntar.

### A localidade e os caches
- **A rede:** o centro de uma metrópole fica a 764 ou mais da borda do quadrado dela, então ±3 quadrados de
  metrópole (49 sorteios) em volta de m e de o acham tudo o que a regra precisa: 3 × 6.144 + 1.528 = 19.960 >
  16.384.
- **Os trilhos de um retângulo:** tudo de um par fica a até 2.920 do segmento entre os centros (o desvio de 2.000,
  mais a garganta a até 888 do centro), então basta varrer os quadrados de metrópole do retângulo alargado de
  16.384/2 + 2.920 = 11.112 (na região de 256, ±2 quadrados), e as vilas do retângulo alargado de 4.000 (o alcance do
  ramal). O ramal lê as linhas, e os ramais de semente menor a até 8.000; as linhas nunca leem os ramais.
- **As regiões de 256** guardam os trilhos que passam a até 64 delas (as linhas sozinhas num mapa, todos noutro); o
  retângulo pequeno junta as regiões e o grande faz a conta direto, e os dois dão a mesma lista.
- Os caches seguem "get, calcular fora, putIfAbsent" (o perfil do ramal pede o da mãe no mesmo mapa), e os pares
  são guardados pela semente, nunca pela identidade do `Trecho`.

### Os sorteios
Todo dado usa uma semente com sal próprio, nunca a semente crua do povoado (plano §3.1), nos canais 1000 a 1099:
1000 quem tem trem; 1001 a ligação; 1002 o custo da curva; 1003 o raio dos arcos; 1004 as vias do pátio; 1005 o lado
delas; 1006 o ramal; 1007 o sentido da agulha; 1008 e 1009 o raio e a curva do ramal. A tabela `CANAIS` e o teste
conferem os pares (sal, canal).

### As ferramentas
- `/dd povoados RAIO PASSO NOME` desenha também a malha (as linhas em vinho, os ramais em ocre tracejado, os pátios
  em lilás) e põe a contagem no JSON (km de linha, de ramal e de pátio; pátios; metrópoles com pátio; vilas com
  ramal e ao lado).
- `/dd ferrovia perfil RAIO NOME`: o perfil das linhas e dos ramais perto, pela conta, com a parte de cada obra, os
  túneis por km, as passagens por tipo e o custo ([[05-ferramentas-de-teste]]).

## Medido

### Na conta (FerroviasTest, 5 mundos de 98 × 98 km com os vulcões, 07/10/2026)
| o quê | medida |
|---|---|
| metrópoles | 609; 30,7% com trem; **29,6% com pátio** (o pedido: ~3 a cada 10) |
| pátios | 1,55 por metrópole com pátio (0,46 por metrópole) |
| ligações sem linha | 3,5% (rota, pátio ou altura das pontas) |
| linhas | 157; 2,55 km de linha, 0,55 de pátio e 0,72 de ramal por 100 km² (3,8 no total) |
| vilas | 7.206; 2,4% com ramal, 1,8% "ao lado" |
| traçado | 9,3% do comprimento em corda; o maior afastamento da reta, 1.891 blocos |
| sinuosidade | linha: média 1,08, p95 1,16; ramal: média 1,12, p95 1,36 |
| perto da rodovia | 0,00% do trilho a menos de 30 de uma rodovia, fora dos cruzamentos |
| trilho contra trilho | 0 cruzamentos em 1.581 km de linha e ramal |
| custo | ~1,5 s por mundo de 98 × 98 km (a rede, sem o perfil) |

### O perfil num chão de mentira (PerfilDoTrilhoTest, 07/10/2026)
- Num chão suave (ondas de ±12, ±8, ±4 e ±2; `osTiposNaMalhaDeTeste`), 614 km de trilho: 0,17 cruzamento por km,
  NIVEL 93%, POR_CIMA 3%, CORTADA 5%, sem POR_BAIXO; quase tudo leito (de novo depois da conta da ponte da Estrada,
  na revisão de 07/10/2026: 99 NIVEL, 3 POR_CIMA e 5 CORTADA em 107).
- Numa rodada só (07/10/2026, antes das travas do ramal), num chão acidentado de propósito (ondas de ±25 e ±12 em 200
  e 50 blocos, mais íngreme que o do jogo): NIVEL 56%, POR_CIMA 23%, CORTADA 22%; túnel 17,5% e viaduto 27,6% do
  comprimento. Mostra o risco de ficar sem o caixão (abaixo).
- ⚠ São chãos de mentira: os números que valem saem do `/dd ferrovia perfil` num mundo novo (a rodada 2), com o chão
  cru do gerador.

### A simulação da topologia (antes do Java)
A simulação do juiz, adaptada (fora do projeto, no scratchpad da sessão de 07/10/2026, `ferro_m4a1a/topo_trem.py`;
5 sais, 1.130 metrópoles), mediu a fração das metrópoles com linha antes das falhas de rota e de pátio:

| fração com trem | 12.288 | 16.384 | 20.480 | 24.576 |
|---|---|---|---|---|
| 0,30 | 27,1% | 31,0% | 31,6% | 31,9% |
| 0,35 | 32,7% | 36,6% | 37,3% | 37,3% |
| 0,40 | 38,3% | 41,4% | 41,8% | 41,8% |

A ligação de 16.384 é o joelho (de 12.288 para 16.384 a fração sobe 4 pontos; dali para 20.480, 0,6). No Java, com
0,34, saíram 33,3% com pátio; com 0,31, 29,6%.

## O que esta rodada decidiu e difere do estudo (proposta do agente; a trava de coerência)
- **POR_BAIXO só sob a ponte que já existe**, como pedia a tarefa: o caixão debaixo da rodovia (a cancela, seção 2)
  não entrou. Sem ele, o que não é NIVEL nem POR_CIMA vira CORTADA (5% no chão suave, 22% no acidentado; a cancela
  mediu 0,4% com o caixão). Medir no chão de verdade antes de decidir.
- **A ponte da rodovia** é a conta da `Estrada.construir`: ⌊asfalto⌋ − chão cru − 1 > 4. A cancela.md (seção 2) dava
  a conta sem o ⌊ ⌋ (asfalto − chão − 1 > 4): com o asfalto em 70,6 sobre o chão 65, o perfil via ponte (4,6) onde a
  Estrada faz aterro (70 − 65 − 1 = 4), recusava o NIVEL e podia pôr o POR_BAIXO numa vala debaixo do aterro maciço
  (corrigido na revisão de 07/10/2026; o `aPonteEAMesmaDaEstrada` confere).
- **A função da altura** (plano §3.2, `Trilhos.topoDoTrilho`) mora no `PerfilDoTrilho`:
  `PerfilDoTrilho.topoDoTrilho(Trilho, s)`, e `PerfilDoTrilho.topo(altura)` como a regra dos px. O `Trilhos` da
  rodada 2 vai ter blocos no registro, e o teste que tocasse nele morreria sem o Minecraft. A rodada 2 e o M4A1b só
  chamam esta (ou repassam para ela), sem refazer a conta. **Na integração:** corrigir o §3.2 do plano-m4a1a.md
  para esse nome, para que os agentes que seguem o plano não criem um segundo `Trilhos.topoDoTrilho`.
- **H** é a mediana do chão cru mais 1 (o topo do lastro no topo do chão), e não a mediana crua.
- **O ramal** começa em raio + 700 (e não raio + 400, o juiz): entre os dois a vila não fica "ao lado" nem ganha
  ramal. O ramal que cruzaria outro de semente menor não existe (o juiz o deixava CORTADA). A porta da vila desliza
  até 32 de lado.
- **As travas de sinuosidade** (1,5 na linha, 2 no ramal) são novas: no mapa de teste, duas metrópoles a 1,1 km uma da
  outra davam uma linha em "S" com 2,5 vezes a reta, e um ramal dava uma volta inteira.
- O `Patio` tem, além dos 5 campos do plano, a metrópole, a outra ponta e o rumo.
- A leitura de "3 pátios a cada 10 metrópoles" é a do plano (30% das metrópoles com pátio). Se o dono quis dizer o
  número de pátios, hoje são 4,6 a cada 10: a `FRACAO_COM_TREM` muda isso.

## Onde quebra, e como se percebe
- **Uma linha que some ao mudar uma constante:** a rede, o pátio e a rota dependem uns dos outros só para frente
  (rede, portas, linha, ramal). Mudar a `LIGACAO_MAXIMA` muda a `BUSCA` sozinha; o `aBuscaCobreALigacaoMaisLonga`
  confere a conta.
- **Duas instâncias que discordam** (a ordem dos chunks): o `aOrdemDasRegioesNaoImporta` pede 300 regiões em ordem
  embaralhada em instâncias novas; o `oRetanguloGrandeEAsRegioesDaoOMesmo` compara os dois caminhos do
  `trilhosPerto(...)`.
- **Um degrau no trilho:** o `PerfilDoTrilhoTest` confere a subida estação a estação e bloco a bloco, e o pino do
  NIVEL até 1e-9.
- **Uma ponte que o perfil vê e a Estrada não constrói** (o POR_BAIXO numa vala debaixo de um aterro): o
  `aPonteEAMesmaDaEstrada` põe o asfalto em x,75 a 5,75 do chão cru, onde só a conta com a fração via ponte.
- **A conta das colunas fora do chunk:** o `osChunksRecortadosDaoODaLinhaInteira` compara a linha inteira com os
  chunks de 16 mais 2 de folga.

## O que conferir antes de mexer
- A rede e o pátio leem o chão só para H; a rota nunca lê o perfil, e o perfil nunca escreve no greide da rodovia.
- A ordem do enum `Papel` é a prioridade na coluna; a `Via.FERROVIA` é sempre a última do enum.
- Todo sorteio novo da ferrovia entra na tabela `CANAIS` (canais 1000 a 1099; a passagem e a cancela ficam com 1100 a
  1149, os pátios e as estações do M4A1b com 1150 a 1199).
- Os números (a fração, a ligação, as folgas, as travas) são proposta do agente: mudar um pede rodar o
  `FerroviasTest` e trocar a tabela de cima.
