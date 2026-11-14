# Levantamento "ruas-e-rodovias": as vias, a hierarquia de faixas e o overhaul das rodovias (14/11/2026)

Levantador "ruas-e-rodovias" da frota da rota nova. Só leitura no projeto e na memória.

Convenções:
- `ruinas/estrada/Estrada.java:394` é `mods/ruinas/src/main/java/com/devilsden/ruinas/estrada/Estrada.java`, linha 394 (o mesmo para `carros/` e `decoracao/`).
- "doc 08:120" é `docs/arquitetura/08-cidades-e-estradas.md`, linha 120 (o 09 é o dos carros, o 10 o da ferrovia, o 11 o do metrô, o 18 o da energia).
- ⚑ PROPOSTA é ideia minha. ⚑ CONFIRMAR é pergunta ao dono.
- As medidas reais (largura de faixa, Paulista, Bandeirantes, ônibus rodoviário) vêm do pesquisador da web, com as URLs dele:
  `scratchpad/rota/pesquisa-vias-e-rodovias.md`.

## 0. O essencial

1. **Hoje há três vias construídas**, todas no enum `Povoados.Via` (`ruinas/povoado/Povoados.java:45-73`):
   - a RODOVIA: 7 de asfalto, 1 faixa por sentido, 1 de acostamento; 9 no total;
   - a RUA da vila e da metrópole: 5 de asfalto (1 + 1), calçada de 2; 9 no total;
   - a AVENIDA da metrópole: canteiro de 3, 4 de asfalto por lado (2 faixas por sentido), calçada de 2; 15 no total.
2. **Só a rodovia tem tinta de faixa**, a amarela tracejada do meio. A rua e a avenida não têm linha nenhuma: o `Desgaste.faixa` devolve
   false para toda rua (`ruinas/estrada/Desgaste.java:81-83`). A branca é só a zebra "aqui e ali" e o "dê a preferência" da rotatória.
3. **A rodovia já tem ponto de ônibus com baia** (a frente 2R, 30/10/2026), mas só perto das vilas e sem ônibus parado. O "rodoviário" de
   hoje é o ônibus urbano com outra pintura.
4. **A cidade grande de hoje (a metrópole) já tem o monumento no centro**, na rotatória onde as avenidas norte-sul e leste-oeste se cruzam.
   "Uma avenida na diagonal e outra na vertical" pode ser erro do ditado por "horizontal". Se for diagonal mesmo, é caro (2.3).
5. **Ler "N faixas" como POR SENTIDO** dá a hierarquia coerente (5 > 3 > 2 > 1). Mas a avenida da cidade grande passa de 15 para ~25
   blocos e, com "2 = 2 + 2", a rua passa de 9 para ~15: a metrópole inteira se replaneja, e as digitais andam.
6. **O caminho seguro** tem três passos:
   - primeiro uma frente que só PARAMETRIZA a via: tira do código as comparações com o tipo e as constantes da rodovia, e as digitais
     ficam exatas;
   - depois a tinta, que não muda nenhuma planta;
   - depois as vias novas.
7. **Estimativa:** de 7 a 9 frentes, de ~85 a ~147 pontos da semanal, conforme as respostas do dono (6.6).

## 1. As vias de hoje

### 1.1 As larguras

| via | asfalto | faixas | os lados | total | fonte |
|---|---|---|---|---|---|
| RODOVIA | 7 (colunas −3 a +3) | 1 + 1, de 3,5 | acostamento de 1 (o chão do bioma); talude de 45° até 8 além | 9 (+16 de talude) | `Povoados.java:47`; `Estrada.java:74-81`; doc 08:111-115 |
| RUA (vila e metrópole) | 5 (−2 a +2) | 1 + 1, de 2,5 | calçada de 2, meio bloco acima (o meio-fio) | 9 | `Povoados.java:49`; `Estrada.java:59-60` |
| AVENIDA (metrópole) | 4 por lado | 2 + 2, de 2 | canteiro de 3 com uma árvore morta a cada 12; calçada de 2 | 15 | `Povoados.java:51-54`; `Estrada.java:79, 93` |
| FERROVIA | o lastro (5) | — | a berma | 7 | `Povoados.java:55-59` (a Estrada não a constrói) |
| o anel da rotatória | 8 | 2 de 4, mão única anti-horária | calçada de fora de 3 | — | `ruinas/cidade/Rotatoria.java:52-58` |

- **O eixo passa no MEIO do bloco** (`Povoados.java:373-399`: x + 0,5). A linha a uma distância inteira do eixo (0, ±3...) cai numa
  coluna; a de meio bloco (±3,5, a divisa das duas faixas da avenida) cai na emenda de duas colunas. Isso manda no desenho da tinta (6.3).
- **A grade da vila:** quarteirões de 32 a 40, a cruz principal pelo centro (doc 08:202-206), `MEIA_RUA` 4, `RECUO` 6 e `PRACA` 9
  (`ruinas/cidade/PlantaDaVila.java:43-48`).
- **A grade da metrópole:**
  - quarteirões de 46 a 57 (`PlantaDaMetropole.java:184`);
  - a cruz do centro e cada terceira linha são avenida (`:65`, `:370-373`);
  - o lote fica a 6 do meio da rua e a 9 do meio da avenida (`:56-57`);
  - a subida máxima é de 1 em 12 (`:70`); a da vila e a da rodovia é de 1 em 3 (`ruinas/estrada/Greide.java:64`).

### 1.2 A pintura que existe

**Na rodovia:**
- a amarela tracejada no meio, com traços de 6 e vãos de 6, e 30% dos traços apagados (`Desgaste.java:27-28, 80-87`);
- na estrada em diagonal, uma coluna só por estação (`Estrada.java:394-402`);
- só no bloco inteiro: onde o greide pede a laje (o meio bloco), a linha some (`Estrada.java:394`, `!meioBloco`).

**O bloco `asfalto_com_faixa`** (`ruinas/bloco/AsfaltoComFaixa.java`):
- tem um desenho só, sem o piso do bioma (`models/block/asfalto_com_faixa.json`: o topo com a faixa, os lados de asfalto rachado). No
  deserto, a linha cai num asfalto mais escuro que o arenoso em volta;
- é usado também na vaga dos estacionamentos (`ruinas/cidade/Construcao.java:428`), na faixa amarela da parada da vila
  (`ruinas/estrada/Mobiliario.java:130-131`) e no anel da rotatória (`Rotatoria.java:561-563`).

**A zebra branca** (`ruinas/bloco/FaixaDePedestre.java`):
- é o próprio asfalto pintado, com o PISO (os 4 asfaltos), a LAJE, o EIXO e 3 desgastes sorteados pela posição no blockstate;
- tem 2 linhas na rua e 3 na avenida (`Sinalizacao.java:2752`), e fica "aqui e ali" (doc 08:684);
- **é o molde certo para a tinta nova.**

**O anel da rotatória:**
- tem a amarela tracejada entre as duas faixas do MESMO sentido (`Rotatoria.java:562-563`);
- no padrão brasileiro, a amarela separa sentidos opostos e a branca separa as faixas do mesmo sentido (a pesquisa, seção 2, fonte
  nsctotal.com.br);
- ⚑ PROPOSTA: trocar para branca na regra nova.

**As outras pinturas:** por cima, no bloco de cima e sem colisão, a zona dos patinetes (`BlocosDaRua2R.java:104`) e a vaga do táxi
(`BlocosDaRua3R.java:148`); no aeroporto, a branca, a amarela e a faixa amarela (`BlocosDoAeroporto.java:39-41`).

**NÃO existe** (conferido pelo grep, 14/11/2026): a linha nas ruas e nas avenidas, a branca de bordo, a linha entre faixas do mesmo
sentido, a de retenção, as setas e a palavra no chão.

### 1.3 A calçada, os postes, os semáforos e as tampas

- **A calçada:**
  - 2 blocos, meio bloco acima da pista: a laje, ou o bloco inteiro na rua de meio bloco;
  - sem a placa de cima em ~20% das colunas e sumida em ~12% (`ruinas/estrada/Leito.java:23-39`);
  - desde a 2R, o material de cada lote: o cimentado 40%, o ladrilho 15%, a pedra portuguesa 12%... (doc 08:761-768).
- **Os postes:**
  - na rodovia, a cada 36 e alternando o lado, com a rede por regime (doc 18:29-55); na rua, a cada 20; na avenida, a cada 24
    (`Estrada.java:89-91`);
  - na coluna borda − 0,5 (`PostesDeLuz.java:380-381`): **já parametrizado pela via**.
- **Os semáforos:**
  - na metrópole, em 80% dos cruzamentos de avenida com avenida, 40% dos de avenida com rua e 7% dos de rua com rua; na vila, em 20%
    dos da cruz; o braço sobre a avenida em 70% (doc 08:682-683);
  - o comprimento do braço e a altura do poste vêm do "é avenida?" (`Sinalizacao.java:2565, 2577, 2610`).
- **As tampas (a 2R):** a de ferro "no meio da faixa", a cada 20 a 50 blocos, na coluna 1 da rua e na 3 ou 4 da avenida
  (`Sinalizacao.java:1813-1822`); a grelha na sarjeta; a caixa na calçada. Medido: 3.910 tampas em 427.532 blocos de rua (doc 08:2233).
- **O resto da calçada** (o hidrante, o orelhão, a banca, o bicicletário, o ponto) é posto pelo Leito, a regra única da faixa (doc
  08:689-760).

### 1.4 O estrago

- **Na rodovia:** o trecho destruído (30% a cada 80 blocos, de 5 a 23), o coberto (25% a cada 56, até 3/4 da pista), os buracos (~3%),
  a borda esfarelada (~20%) e a linha 30% apagada; inteira a até 80 do povoado (`Desgaste.java:9-30`; doc 08:176-187).
- **Na rua:**
  - nunca destruída (`Desgaste.java:40`), mas coberta, esburacada e com a borda esfarelada; a calçada quebrada;
  - o afundamento do metrô na avenida (doc 11:205); as valas da obra parada da 4R, 1,74 por 10 km (doc 08:2330);
  - o monte do prédio desabado na calçada e na rua (doc 08:312-317); a queda de avião em 1 de cada 20 metrópoles.
- **O asfalto rachado** é um dos 4 asfaltos do bioma (o `Piso`, doc 08:168-174), não um estrago.

## 2. A rotatória e a grade

### 2.1 A rotatória de hoje

- **O desenho** (`Rotatoria.java:27-58`; doc 08:487-546):
  - a ilha de raio 10 a 12, o meio-fio, o anel de 8 (2 faixas de 4) e a calçada de 3;
  - 4 bocas (as avenidas da cruz) e os cantos do quadrado `PRACA` 26 (53 × 53);
  - o centro: a fonte seca 35%, o obelisco 15%, a coluna 15%, o equestre 15%, o relógio 10% e a escultura 10% (doc 08:522).
- **O que está preso à avenida de hoje:**
  - os 4 braços (`Rotatoria.braco`, por volta da linha 340);
  - a meia largura 7 da avenida no `zonaRelativa` (`:383`) e a boca pela meia pista da AVENIDA (`:377`);
  - o divisor de 1,5 a 2,5 (`:387-390`) e o peso pelo ângulo, cheio até 25° e zero a partir de 65° (`:60-61`);
  - os carros do anel nos raios ilha + 2,5 e ilha + 6,5 (`carros/NaRotatoria.java:104`);
  - a escada do metrô nos cantos (doc 11:634).

### 2.2 A grade

- As linhas norte-sul e leste-oeste vêm a cada q, e cada trecho entre duas esquinas é uma rua reta (`Povoados.java:385-401`).
- A altura das esquinas é combinada com as vizinhas (`PlantaDaMetropole.java:244-260`).
- O chão aplainado é a mistura, com peso 1/d², das QUATRO linhas da grade em volta (`:507-510`).
- Os lotes só existem norte-sul ou leste-oeste: `norteSul = a.x() == b.x()` (`:763`), o retângulo em `:784-786`, a fachada em `:790`.
- A margem da ponta vem da rua cruzada (`:807-822`).

### 2.3 A avenida na diagonal: dá?

**A geometria dá.** O `Trecho` é uma polilinha em qualquer ângulo: as rodovias são curvas, e a Estrada, o Leito, o Greide e a Frota já
trabalham com elas.

**O que quebra:**
- **Os lotes** só sabem norte-sul e leste-oeste (`PlantaDaMetropole.java:763-790`). A diagonal corta os quarteirões e deixa triângulos
  vazios. É o defeito da rodada 1 do M3c3, com a rodovia cortando a cidade (`PlantaDaMetropole.java:46-48`; a lição
  `a-ligacao-termina-na-primeira-rua`).
- **O chão aplainado** só lê as 4 linhas da grade (`:507-510`). Na encosta, fica um degrau entre a diagonal e o chão em volta.
- **A queda de avião** trata cada rua como a caixa alinhada ao mundo (`QuedaNaMetropole.java:861-864`). A caixa da diagonal cobre o
  quarteirão inteiro, e o plano da queda erra.
- **A rotatória** tem 4 braços (`Rotatoria.java:340-384`). Com braços a 45°, os pesos de 25° e 65° se sobrepõem.
- **As linhas de ônibus** são guardadas pela linha da grade (`ns = t.a().x() == t.b().x()`, `Sinalizacao.java:3106`).
- **Os nós de 6 ou 8 ruas.** A grade é quadrada, com o mesmo q nos dois eixos (`PlantaDaMetropole.java:204, 214`). A diagonal que sai do
  centro passa por todo nó (i, i), e a Sinalizacao só conhece cruzamentos de 3 ou 4 ruas (o quadrado 2 × 2 da esquina, doc 08:682).
- **O prédio** só gira de 90 em 90 graus (doc 08:276-277): não fica de frente para a diagonal.
- **O NaCalcada e o ChaoDaMetropole** buscam pela caixa da rua (`carros/NaCalcada.java:221-230`); a caixa da diagonal é enorme.

**⚑ PROPOSTA, se o dono confirmar a diagonal:**
- só na megalópole, numa frente própria;
- 4 diagonais radiais, da praça até o 1º anel de quarteirões ou até a borda;
- a rotatória com 8 bocas;
- os triângulos viram praça seca, parque ou estacionamento, com os desenhos que já existem (o parque e o estacionamento dos
  `PrediosDaMetropole`, doc 08:484-485); nenhum prédio de frente para a diagonal;
- custo: +1 frente (de 15 a 19 pontos).

### 2.4 O centro da cidade grande que o dono descreveu

- **Hoje:** a rotatória com o monumento no cruzamento das avenidas norte-sul e leste-oeste (doc 08:487-546). A frase "o centro tem um
  monumento central... cruzando norte-sul e leste-oeste" **já está no jogo**.
- **O que a regra das faixas muda nele:** com 3 faixas por sentido na cruz, o anel ganha 3 faixas (12 blocos em vez de 8), a boca alarga
  e o `PRACA` vai de 26 a ~34 a 36 (a conta minha); os cantos e a escada do metrô andam junto. ⚑ CONFIRMAR "diagonal".

## 3. As rodovias

### 3.1 Hoje

| o quê | como é | fonte |
|---|---|---|
| a rede | cada vila e cada metrópole liga às 2 mais perto, até 4.000 blocos de centro a centro; a curva com arco de 6% e "S" de 3% | `Povoados.java:23-24, 106-107, 339-341` |
| o fim na metrópole | termina na 1ª rua da grade, vindo de fora | `PlantaDaMetropole.java:423-455` |
| o greide | medido no meio a cada 16; a mediana de 5; a média em ±32; a emenda no povoado em 40; a subida máxima de 1 em 3. O vale de até 32 vira ponte; o mais largo, a estrada desce | doc 08:75-86; `Greide.java:59-64` |
| as cotas do trilho | o trecho plano na passagem de nível e o fixo debaixo e em cima do viaduto | doc 08:87-100 |
| o asfalto | arenoso, empoeirado, rachado e comum, pelo bioma; o acostamento e o talude do chão do bioma | doc 08:168-174 |
| a ponte | o tabuleiro de concreto; um par de pilares a cada 16, a 2,5 do meio; a mureta com falhas; vira ponte com mais de 4 de vão | `Estrada.java:83-87`; doc 08:117-125 |
| os postes | a cada 36, no acostamento; a rede por regime (o metal, a madeira, a madeira sem fio, nada); o batido em 3,5% | doc 08:126-148; doc 18:29-55 |
| a defensa (3R) | na coluna de fora do acostamento: na ponte em 80%, no aterro alto em 60%, na curva em 15% | `Defensas.java:31`; doc 08:870 |
| a cerca e a porteira (3O) | pedaços de 300 a 900, em 30%, a 13,5 a 17,5 do eixo; medida em 49,8 de 135,7 km (37%) | `CercaDaRodovia.java:34-37`; doc 08:815 |
| o abrigo da beira (2R) | a baia, o abrigo e a trilha, perto das vilas | 3.3 |
| o bloqueio militar | na entrada das metrópoles, de 80 a 220 antes da borda, desenhado para a rodovia de 3,5 e 4,5 | `ruinas/militar/BloqueiosMilitares.java:26, 99-101` |
| a cruz (3R) | perto de poste batido 7%, na curva 20%, solta 2,5% a cada 1.000; nunca a menos de 300 de outra | doc 08:853 |
| a borracharia (3R) | a cada 1.200 blocos, 80% de chance; a 600 ou mais de um posto; o lote a 7 do meio | `Borracharias.java:28-32`; doc 08:869 |
| o posto | o pátio a 5 do meio da pista; 77 em 129 km | `PlantaDaRodovia.java:39`; doc 08:1919 |
| a energia | a subestação a 16 a 28 do eixo; a linha de alta tensão a 44 a 70 | doc 18:106-107, 124 |
| a passagem de nível | uma cancela por mão; a lança fecha do acostamento até perto do meio da pista | doc 10:95-101; `PassagensDaRodovia.java:60` |
| os carros | 1 a cada ~150; 25% meio no acostamento; a fila de 3 a 8, em 10% dos lugares, numa faixa só | `carros/Frota.java:296, 306-318, 349-372` |
| os acessos | a pista de terra, o distrito, a base, o presídio, o aterro e a mineradora terminam a `Via.RODOVIA.borda` do eixo | `Pistas.java:941`; `Industrias.java:784`; `Bases.java:558`; `Presidios.java:611`; `AterrosSanitarios.java:584`; `Mineradoras.java:638` |
| o aeroporto | o acesso é uma RODOVIA (a curva de 2% e 1%) | `ruinas/povoado/Aeroportos.java:312-313` |

Medido no jogo (rodada m3a, 04/10/2026): 381,7 km de rodovia em 32 × 32 km, e 1,2 metrópole, 16 vilas e 98 ruínas por 100 km² (doc
08:1876-1877).

### 3.2 O que muda com várias faixas por sentido

- **O corte transversal** (6.2): o canteiro com a barreira, 2 ou 3 faixas por sentido e o acostamento de 3.
- **O greide sai do meio.** Numa encosta de lado, a pista larga corta de um lado e aterra do outro. A conta minha: com 1 em 3 de través,
  15 blocos de meia largura dão ~5 de corte de cada lado, e o talude de 45° só vence 8 de altura (`Estrada.java:422-443`). ⚑ PROPOSTA:
  medir o chão também nas duas bordas.
- **A ponte** tem um par de pilares a ±2,5 (`Estrada.java:86`): a via larga pede um par por pista e um tabuleiro de 27 a 35 blocos (6.2).
- **Tudo o que tem distância fixa ao eixo anda junto:**
  - o posto (5), a borracharia (7) e o abrigo (de 4 a 7);
  - a cerca (13,5 a 17,5), a subestação (16 a 28) e a linha de alta tensão (44 a 70);
  - as 6 junções dos acessos, o bloqueio militar e a cancela.
- **A passagem de nível:** a lança fecha uma faixa só. ⚑ PROPOSTA: a pista dupla nunca tem passagem de nível (o trilho passa por cima ou
  por baixo), como nas duplicadas reais. Isso muda o perfil dos trilhos que cruzam.
- **O custo:** a conta minha dá de 2 a 3 vezes mais colunas escritas por km.
- **Quem escolhe o tipo:** hoje toda ligação é RODOVIA (`Povoados.java:340`). A hierarquia está em 6.4.

### 3.3 Os pontos de ônibus com baia

**Já existe** (a 2R, a linha RU 21, 30/10/2026; `Sinalizacao.java:1944-2077`):
- nas pontas de vila, com 70% de chance; de 200 a 1.400 blocos da vila; no máximo 2 por rodovia;
- a baia é o acostamento alargado nas colunas 4 e 5 a partir do eixo, de 8 a 12 de comprimento;
- o abrigo de alvenaria fica nas colunas 6 e 7, e a trilha de terra a partir da 8, em metade deles;
- medido: 60 abrigos em 106 rodovias que chegam nas vilas, ou 30% das 199 pontas, em 221 km (doc 08:2236-2238).

**⛑ A trava de coerência:**
- o javadoc diz "em 45% de cada ponta de vila" (`Sinalizacao.java:1946`);
- o código usa 0,70 (`:1955`), e o doc diz 70% (doc 08:756). O código e o doc batem; o comentário está velho.
- O levantamento dos veículos diz "a rodovia não tem ponto" (`levantamento-veiculos.md`, seção 2, citando doc 08:689-690). Isso vale
  só para o mobiliário de antes: a 2R pôs o abrigo da beira.

**O que falta:**
- o ponto perto das metrópoles e no meio do caminho;
- o ônibus parado. O abrigo da rodovia não entra no `pontosDeOnibus(trecho)` que a Frota lê: está na lista `parte2R`, como um objeto
  sem contrato;
- as colunas fixas, de 4 a 7, presas à rodovia de hoje.

**Na pista dupla (⚑ PROPOSTA):**
- a baia no acostamento de 3, alargado para 5 ou 6;
- ~30 blocos de comprimento: o afunilamento de 8, o trecho reto de 14 para o ônibus rodoviário de 14 m (a pesquisa, seção 4) e o
  afunilamento de 8;
- o abrigo de alvenaria da 2R atrás, com os 4 materiais e os 4 estados de hoje;
- a placa de ônibus que já existe; a passarela fica opcional (seria peça nova).

## 4. Quem lê as vias, e o que quebra

### 4.1 Os leitores

| leitor | o que lê | onde | se a largura ou o tipo mudar |
|---|---|---|---|
| Frota (Carros) | o lado de cada veículo: 1,75 na rodovia, 1,55 na rua, 2,6 e 4,4 na avenida; o acostamento a 3,4; a fila só na RODOVIA; a beira pela `Via.RODOVIA.borda` | `Frota.java:306-330, 363, 1016-1028, 1100-1120` | as posições e a digital da Frota |
| NaRotatoria | os raios ilha + 2,5 e ilha + 6,5 | `NaRotatoria.java:104` | o anel de 3 faixas |
| Articulados | no lugar do ônibus parado; dobrado em 55% na avenida; cabe em ~8% dos aptos (~0,47 por 10 km) | `Articulados.java:27-58` | onde cabe |
| NaCalcada, ChaoDaMetropole, Composicoes | o alcance pela `AVENIDA.borda` (a via mais larga de hoje) | `NaCalcada.java:221`; `ChaoDaMetropole.java:140`; `Composicoes.java:866` | a via mais larga fica fora da busca |
| Rodovias.ALCANCE | `AVENIDA.borda` + 8 + 1 = 16,5 | `Rodovias.java:65` | idem, em todo chunk |
| Leito | o canteiro só na AVENIDA | `Leito.java:77` | o canteiro novo vira pista |
| Sinalizacao | o semáforo, a zebra, a tampa, a linha de ônibus, a rotatória | `Sinalizacao.java:1819, 2565, 2577, 2610, 2752, 3106-3110` | a via nova cai no caso da rua |
| Bloqueios (polícia) | as faixas da avenida a 1,6 | `Bloqueios.java:278-287` | — |
| BloqueiosMilitares | a meia pista 3,5 e a borda 4,5 da rodovia | `BloqueiosMilitares.java:99-101` | a barreira não fecha a pista |
| Metrô | a escada nas colunas 9 a 13 do eixo da avenida (o lote começa na 9) | `PlantaDoMetro.java:78-79`; doc 11:146 | a escada cai na pista |
| Ferrovia | a lança e a zona da passagem; o viaduto sem pilar até borda + 1; as constantes `Via.RODOVIA.borda` | doc 10:95-101, 1291-1313; `ObrasDoTrilho.java:306`; `PlanoDaFerrovia.java:327, 333` | o tipo e o perfil das passagens |
| Aeroporto | o acesso é uma RODOVIA | `Aeroportos.java:312-313` | — |
| A queda de avião na metrópole | a caixa da rua pela `MEIA_AVENIDA` e a `MEIA_RUA` | `QuedaNaMetropole.java:861-864` | o plano e o `HASH_DOS_PLANOS` |
| Decoração | o Leito; a calçada de 2 (meia pista + 2,5) no LixoNasRuas | `decoracao/LixoNasRuas.java:450-486`; `Mobiliar.java:395-404, 471-472`; `Rua3I.java`; `Rua4D.java` | o lixo e as peças da calçada |
| A rua da 2R, 3R e 4R | as tampas, a banca, a estação; o táxi junto ao meio-fio; a cruz no acostamento; a barricada de calçada a calçada; as valas; os pilaretes | doc 08:738-876, 2305-2346 | — |
| Os sítios da beira | o posto 5, a borracharia 7, a cerca de 13,5 a 17,5, a subestação de 16 a 28, a linha de 44 a 70, as junções | 3.1 | — |
| Quem lê o asfalto no mundo | o bloco do asfalto, com o piso: a zebra e a tampa (`Mobiliario.java:116, 141-152, 332`), o trilho na passagem (`TrilhoNaPassagem.java:46`), a queda (`ObrasDaQueda.java:335-336`), a rotatória (`ObrasDaRotatoria.java:113`) | — | **o bloco novo da tinta tem de ser aceito por eles**, senão a zebra e a tampa somem onde há linha (a lição `a-conta-nao-e-o-mundo`) |

**A contagem do código** (o grep, 14/11/2026):
- 56 comparações com a AVENIDA (`== Via.AVENIDA`, `!=`, `case AVENIDA`, `Via.AVENIDA ?`), em 18 arquivos (9 do Carros, 8 das Ruínas e o
  `MapaPlanta` do dev);
- 17 com a RODOVIA e 7 com a RUA;
- 19 usos das constantes `Via.RODOVIA.borda` e `Via.RODOVIA.meiaPista`.
- A tabela de pesos da `Mistura` é lida pelo ordinal do lugar (`Mistura.java:45-49`): um lugar novo pede uma coluna a mais em cada linha.
- O `LeitoTest` percorre todas as vias que são rua (`LeitoTest.java:87-110`): uma via nova com calçada entra nele sozinha.

### 4.2 As digitais que andam

**Nas Ruínas:**
- o `HashDeAntes` (`ruinas/src/test/.../cidade/HashDeAntes.java:20-28`): a planta (os prédios, as explosões, as ruas, as reservas, o
  metrô), a sinalização e 300 desenhos de 3 metrópoles e 2 vilas;
- o `QuedaNaMetropoleTest`: o hash de 500 planos (doc 08:2449-2450, 2490);
- o `HidrantesTest`, o `Frente3RTest`, o `Frente4RTest`, o `Varandas3DTest` (`0xDFF02807E643D8ED`, doc 08:889), o `PontosDeColetaTest`,
  o `CorteDaQuedaTest`, o `VidroNaConstrucaoTest`, o `BloqueiosMilitaresTest` e o `PlantaDaMineradoraTest`.

**No Carros:**
- o `RodoviasDeAntesTest`: a Frota, as peças e os pneus de 252 trechos (`DIGITAL_DA_FROTA = 0xD1CB6FC5DF054B5FL`,
  `carros/src/test/.../RodoviasDeAntesTest.java:21-53`);
- o `FrotaSemAQuedaTest`, o `QuedasTest` (940 quedas), o `AvioesDeAntesTest` e o `DigitalDosMilitaresTest`.

**Na Decoração:** o medidor (o `VariedadeTest`) e as cenas medidas de cada frente.

**A regra prática:**
- a tinta não muda nenhuma planta: só blocos no mundo, se usar um sal próprio e rodar depois (a lição `o-sal-novo-se-le-no-codigo`);
- a parametrização deixa todas as digitais exatas;
- largura nova numa cidade de hoje move a cidade inteira. O jeito é a cidade de hoje na "regra de antes", com a prova do limite (o molde
  das `RegraDa2R`, `RegraDa3R` e `RegraDa4R`);
- ⚑ **a megalópole muda o mapa dos povoados.** Se ela tira metrópoles e vilas do quadrado dela, o mundo 11 de amostra (as 115 metrópoles
  das digitais) muda, e TODAS as digitais por mundo andam. O levantador da megalópole precisa da regra de antes no `Povoados`.

### 4.3 O custo

**A geração:**
- uma medida do chão cru custa ~2,1 ms (doc 08:1879); a primeira visita a uma metrópole, 5,4 s (doc 11:558, a medida do M3c3).
- A extrapolação minha, linear nas esquinas medidas: a megalópole "5 vezes" dá ~27 s se o 5 for de área e ~135 s se for de raio. ⚑ A planta
  dela tem de ser feita por setor; a lição `o-leito-de-todas-as-ruas-estoura-o-custo` mediu 169 ms na 1R e 330,7 ms na 2R.

**Por chunk:**
- o `Rodovias.ALCANCE` sobe de 16,5 para ~29,5 com a avenida de 5 + 5 (6.2): mais trechos em cada busca de todo chunk;
- a duplicada de 35 com o talude escreve ~51 colunas de través, contra 25 hoje (a conta minha).

**O build:** a suíte das Ruínas já precisa de 1.536 MB, com o maior conjunto vivo em ~658 MB (doc 08:2477-2483); são 1.269 casos (a
memória, 14/11/2026), ~1 h por build inteiro, um por vez (a memória `vaga-um-build-por-vez`, 06/11/2026). A megalópole nos mundos de teste
pode estourar os 1.536 MB.

**O desenho (os quadros por segundo):** nunca medido com muitos veículos (o FPS está no "o que medir no jogo", doc 13:1328; o
`CarroRenderer` não usa a guarda do quadro, doc 09:434). O levantamento dos veículos estima de 860 a 1.430 veículos por km de avenida de
5 + 5 parada (`levantamento-veiculos.md`, seção 3.4). ⚑ PROPOSTA: um teto por chunk, medido no jogo.

## 5. Os ônibus

**Os que existem:**
- o urbano, `ONIBUS`, de 11 × 2,5 blocos (`TipoDeCarro.java:80`), com o peso por mil na Mistura: rodovia 30, fila 40, avenida 60, rua da
  metrópole 15, rua da vila 8 (`Mistura.java:27`);
- o "rodoviário", que é o urbano pintado de branco ou prata com a faixa viva (`Pinturas.java:19, 171-174`); o escolar, 12% das ruas
  (`:176-178`); o de presos, o urbano com as grades (doc 09:108-110);
- o parado no ponto: 15% dos abrigos da metrópole e 5% das placas da vila (`Frota.java:239`);
- o articulado de 2 caixas, ~18 blocos (`TipoDeCarro.java:895, 905`), só no lugar do ônibus parado das ruas da metrópole, sob a
  `RegraDa4C2`; cabe em ~8% dos aptos (`Articulados.java:52-53`).

**Onde ficariam os novos nas vias** (os modelos são do levantador dos veículos):
- **o de 3 partes** (~27 blocos, `levantamento-veiculos.md`, seção 3.1): no ônibus parado das avenidas da megalópole, onde couber o reto
  de ~35 blocos (quarteirões maiores que os de hoje); no engarrafamento; ⚑ PROPOSTA: o corredor na faixa da esquerda, com a parada numa
  plataforma no canteiro;
- **o intermunicipal:** nas faixas e na fila da rodovia, trocando no lugar o "rodoviário" (a lição
  `a-troca-no-lugar-confere-so-o-que-e-novo`); na baia, pelo contrato novo do 3.3; no posto, na borracharia e tombado no acidente;
- **o de excursão:** uma parte dos ônibus da rodovia e os estacionamentos do parque, do shopping e do cemitério (outros levantadores).

## 6. A proposta técnica

### 6.1 A leitura do pedido (⚑ CONFIRMAR)

- **"N faixas" POR SENTIDO** é a leitura coerente: 5 + 5 na avenida principal da megalópole; 3 + 3 nas avenidas principais da cidade
  grande e 2 + 2 nas ruas que saem delas; 2 + 2 nas variações das cidades menores; 1 + 1 nas vilas, que é o dito do dono.
- **"No total"** não fecha: 3 é menos que as 4 da avenida de hoje, e as "cidades menores com 2" seriam iguais às vilas (1 + 1), que o
  dono separa.
- **A saída mais barata**, para o dono escolher: "2 faixas" nas ruas = 1 + 1. As ruas de hoje ficam, e só as avenidas alargam.
- **"Cidades menores":** hoje só há a VILA (raio de 90 a 150) e a METRÓPOLE (380 a 520). Pode ser um porte novo entre as duas, ou a cruz
  principal das vilas maiores com 2 + 2.
- As perguntas estão no 7.

### 6.2 Os cortes transversais (⚑ PROPOSTA)

A regra: a faixa tem ~3 blocos na cidade e ~4 na rodovia (a pesquisa, seção 1.2), e **toda linha cai numa coluna**, no meio do bloco,
como a amarela de hoje. Assim um desenho de linha por bloco serve.

| via | canteiro | asfalto por lado (as linhas nas colunas) | calçada ou acostamento | borda | total | muda o que existe? |
|---|---|---|---|---|---|---|
| a rua da vila, 1 + 1 | — | 2 (a amarela na coluna 0) | calçada de 2 | 4,5 | 9 | não (só a tinta) |
| a rua 2 + 2 | — | 5 (a amarela na 0, a branca tracejada na 3) | calçada de 2 | 7,5 | 15 | a rua da cidade grande, se for 2 + 2 |
| a avenida da cidade grande, 3 + 3 | 3 (as colunas −1 a 1, com as árvores) | 8 (as colunas 2 a 9; a branca na 4 e na 7) | calçada de 3 | 12,5 | 25 | a avenida de hoje (15) |
| a avenida principal da megalópole, 5 + 5 | 5 (−2 a 2) | 14 (as colunas 3 a 16; a branca na 5, 8, 11 e 14) | calçada de 4 | 20,5 | 41 | nova |
| a rodovia simples, 1 + 1 | — | 3 (a amarela na 0; a branca de bordo na 3) | acostamento de 1 | 4,5 | 9 | não (só a tinta) |
| a pista dupla, 2 + 2 | 3 (a barreira na coluna 0) | as colunas 2 a 10 (o bordo na 2 e na 10, a tracejada na 6) | acostamento de 3 | 13,5 | 27 | nova |
| a duplicada, 3 + 3 | 3 | as colunas 2 a 14 (o bordo na 2 e na 14, as tracejadas na 6 e na 10) | acostamento de 3 | 17,5 | 35 | nova |

- Com a faixa de ~3,5 na cidade (mais realista para o ônibus de 2,5), a avenida de 3 + 3 vai a 31 e a de 5 + 5 a 51 (a pesquisa estima
  ~50). Escolha de escala para as fotos.
- **A cidade grande com a avenida de 25 e a rua de 15** perde de 6 a 10 blocos de fundo por quarteirão. A torre pede lote de 14 por 14
  (doc 08:471). O q tem de subir para ~56 a 67, e a cidade se replaneja.

### 6.3 A pintura (⚑ PROPOSTA; o pedido é a tinta branca e amarela)

- **Um bloco novo de asfalto pintado**, no molde da `faixa_de_pedestre` (o próprio asfalto, nunca uma camada por cima: nada flutua, e duas
  faces no mesmo plano piscariam, a lição `duas-faces-no-mesmo-plano-piscam`):
  - o PISO (4) × a LAJE × o EIXO × a TINTA: a amarela simples, a amarela dupla (dois riscos no mesmo bloco), a branca e a de retenção;
  - o desgaste em 3 desenhos sorteados pela posição; ~96 estados.
  - Com a LAJE, a linha não some mais no meio bloco, como some hoje (`Estrada.java:394`).
- **Quem pinta:**
  - uma conta pura nova (a `PinturaDaVia`) diz, por via e por estação, as colunas das linhas e o tipo;
  - a Estrada escreve no lugar do asfalto, como faz com a amarela de hoje (`Estrada.java:394-403`);
  - a linha para antes do cruzamento e da janela da zebra (a margem da rua cruzada);
  - a de retenção e as setas, se o dono quiser, vêm da Sinalizacao, numa lista à parte com sal próprio (o molde da parte 3 e da 2R).
- **Os leitores do asfalto aprendem o bloco novo:** a zebra, a tampa, o trilho na passagem, a queda e a rotatória (4.1). Senão a tampa
  planejada é recusada em silêncio.
- **Nada com cara de padrão:** por trecho, a linha tracejada, a contínua (na curva, na ponte, perto do cruzamento), a dupla ou nenhuma;
  o desgaste em 3 graus; o amarelo que vira ocre e o branco que vira cinza. Depois de 200 anos, a maior parte apagada (a pesquisa estima
  que sobram de 20 a 50%, seção 2).
- **A cor:** amarela entre sentidos opostos; branca entre as faixas do mesmo sentido e no bordo; o anel da rotatória passa a branco
  (1.2); a vaga do estacionamento e a parada da vila ficam como estão.
- **⚑ CONFIRMAR:** as setas no chão; a palavra no chão (a placa já diz STOP, em inglês, pela decisão de 07/10/2026, doc 08:685: o chão
  segue a placa?).

### 6.4 O overhaul das rodovias (⚑ PROPOSTA)

**Três tipos, pelo porte das duas pontas:**
- a DUPLICADA (3 + 3, com o canteiro e a barreira): entre megalópoles, e da megalópole à cidade grande;
- a PISTA DUPLA (2 + 2): entre cidades grandes, e da cidade grande à cidade menor;
- a SIMPLES (a de hoje, 1 + 1): nas vilas.
- O dono pediu "várias faixas". ⚑ CONFIRMAR se toda rodovia alarga ou se a da vila fica simples (a pesquisa pergunta o mesmo, P3).

**O que reaproveitar:**
- a defensa metálica (3R) e, no canteiro, a BARREIRA de concreto dos bloqueios (`Sinalizacao.java:113-117`);
- os postes da rede no acostamento e, ⚑, o poste de dois braços no canteiro, com as juntas de hoje;
- o abrigo e a baia da 2R; a cerca e a porteira; a cruz; a borracharia e o posto;
- tudo isso posto pela `borda` da via, não pelo número de hoje.

**O que é novo:** o corte transversal, a ponte com um par de pilares por pista, o talude medido nas duas bordas, a linha de bordo, o
trilho sempre por cima ou por baixo da pista dupla e o bloqueio militar da largura da via. E a ligação da megalópole: o "até 4.000 do
centro" (`Povoados.java:107`) mal passa da borda de uma cidade de raio ~2.000. ⚑ Medir da borda, ou de portões no anel dela.

**A fila de muitas faixas:**
- hoje a fila é de uma faixa só, em 10% dos lugares (`Frota.java:306, 351`);
- na duplicada, a fila de 1 a 3 faixas lado a lado, com o caminhão tombado como a causa (o levantamento dos veículos, 3.4).

**A rodovia que chega na megalópole** deve terminar numa avenida, não numa rua de 1 + 1. O `encontro` pega a primeira rua cruzada,
qualquer que seja (`PlantaDaMetropole.java:427-455`).

### 6.5 Como entrar sem quebrar

1. **"A via por propriedades"**, antes de tudo:
   - a `Via` ganha o canteiro, as faixas por sentido, a largura da faixa, as colunas das linhas, o espaço do poste e o "é avenida
     principal";
   - o `Leito.faixa` lê o canteiro da via; o `Rodovias.ALCANCE` vira a maior borda;
   - as 56 + 17 + 7 comparações e as 19 constantes viram propriedades;
   - **nenhuma geometria muda: todas as digitais ficam exatas.** É a prova.
   - O cuidado: trocar `Via.RODOVIA.borda` por `t.via().borda` só onde t é sempre a rodovia; no resto, o comportamento muda.
2. **As vias novas entram logo antes da FERROVIA**, que o comentário pede sempre por último (`Povoados.java:57`; nenhum código lê o
   ordinal da `Via`, conferido pelo grep; o `HashDeAntes` lê os enums pelo nome).
3. **As cidades e as rodovias de hoje na regra de antes.** O mundo novo usa as vias novas; a prova do limite mostra que só elas mudaram.
4. **Os sorteios novos com sal próprio**, escolhido pelo grep do código e conferido pelo `SaisTest` (a lição `o-sal-novo-se-le-no-codigo`).

### 6.6 As frentes, a ordem e a estimativa

Uma frente é um subagente do começo ao fim (~25 a 95 M equivalentes, 5 a 19 pontos). Calibrei pelos pontos das frentes da decoração na
memória: a 4R ~17, a 4C 1ª parte ~18,7, a 4A ~16, a 2C ~19, a 4D ~11 e a 4S ~10,6.

| # | frente | depende de | pontos (M) |
|---|---|---|---|
| R1 | a via por propriedades (Ruínas, Carros, Decoração e dev; zero mudança, as digitais exatas) | — | 10 a 14 (50 a 70) |
| R2 | a tinta das vias (o bloco, os desenhos no `lab/`, a `PinturaDaVia`, os leitores, a retenção, a rodada de fotos) | R1 | 8 a 12 (40 a 60) |
| R3a | a cidade grande com as avenidas de 3 + 3, nas Ruínas (a planta, o q, o recuo, a rotatória de 3 faixas, o metrô, a queda, a sinalização) | R1 | 15 a 19 (75 a 95) |
| R3b | a cidade grande no Carros e na Decoração (a Frota, o NaRotatoria, os Articulados, os Bloqueios, o NaFrente, os Taxis; as cenas medidas de novo) | R3a | 12 a 17 (60 a 85) |
| R4 | as vias da megalópole (a hierarquia dentro dela, a avenida de 5 + 5, o centro) | R1 e a planta da megalópole | 15 a 19 (75 a 95) |
| R4d | as diagonais, se confirmadas | R4 | 15 a 19 (75 a 95) |
| R5a | as rodovias nas Ruínas (os 3 tipos, o corte, a ponte, o talude, os sítios pela borda, as passagens, os bloqueios militares) | R1 | 17 a 19 (85 a 95) |
| R5b | as rodovias no Carros (as faixas, a fila larga, o NoPoste, os pneus, a defensa amassada; o `RodoviasDeAntesTest` na regra de antes) | R5a | 12 a 16 (60 a 80) |
| R6 | os pontos de ônibus da rodovia (o contrato da baia, as pontas de toda cidade, o ônibus parado) | R5a e os modelos dos ônibus | 8 a 12 (40 a 60) |

**A soma:**
- o padrão (as ruas da cidade grande em 2 + 2, sem as diagonais): R1, R2, R3a, R3b, R4, R5a, R5b e R6 são 8 frentes, de ~97 a ~128
  pontos;
- o padrão com as diagonais (+ R4d): 9 frentes, de ~112 a ~147 pontos;
- o mais barato (as ruas em 1 + 1: só as avenidas alargam): a R3a e a R3b cabem numa frente, e ficam 7 frentes, de ~85 a ~111 pontos.
- Com o teto de 75% da semanal ([[cota-semanal-ate-75]]), isto é de 1 a 2 semanas só de vias.

**A ordem (⚑ PROPOSTA):**
- a R1 primeiro: tira o conflito dos arquivos quentes, o `Sinalizacao.java` (3.799 linhas), o `Frota.java` (1.126) e o `Estrada.java`
  (774);
- a R2 logo depois: o dono vê a tinta branca e amarela cedo, sem mexer em nada aprovado;
- a R5a em paralelo à planta da megalópole, mas fora dos mesmos arquivos;
- a R4 depois da planta da megalópole;
- a R3 por último, porque mexe nas cidades aprovadas;
- a R6 depois da R5 e dos modelos dos ônibus.

### 6.7 Os riscos

- **O de 4.2 e 4.3:** refazer as provas custa mais que o código; a megalópole muda o mundo de amostra; a geração, a memória do build e o
  FPS do engarrafamento nunca foram medidos nesta escala.
- **A cidade grande replanejada** gera de novo as metrópoles em que a decoração aprovada mora: as cenas e as fotos se refazem.
- **A tinta recusada pelo mundo** (a zebra e a tampa), se os leitores não aprenderem o bloco novo.
- **O rio seco:** o greide faz ponte só no vale de até 32 blocos (doc 08:77-79); no rio largo, a rodovia desce até o leito. A expansão
  pede a regra "ponte sobre o leito", com o levantador das águas.
- **As regras do dono** se cumprem assim: a ponte sobre o leito seco (nada de água), a tinta no próprio asfalto (nada flutua), o desgaste
  por trecho (nada com cara de padrão); nada nas vias se mexe.

## 7. Perguntas ao dono (⚑ CONFIRMAR, cada uma com o padrão adotado)

1. "N faixas" é por sentido? O padrão adotado é por sentido.
2. "Uma avenida na diagonal" é diagonal mesmo, ou é a horizontal (a cruz que já existe)? O padrão adotado: a cruz de hoje, e a diagonal só
   se ele confirmar, e só na megalópole.
3. As ruas que saem das avenidas da cidade grande são 1 + 1 (ficam como hoje) ou 2 + 2 (a cidade se replaneja)? O padrão adotado: 2,
   como o pedido diz; o custo dos dois está em 6.6.
4. "As cidades menores": um porte novo, ou a cruz das vilas maiores com 2 + 2?
5. Todas as rodovias alargam, ou a da vila fica simples? O padrão adotado: os 3 tipos.
6. O ponto de ônibus da rodovia já existe perto das vilas (com a baia): estender para as outras cidades e pôr o ônibus parado nele está bom?
7. A tinta: as setas e a palavra no chão (STOP, como a placa?), o quanto apagada, e o anel da rotatória em branco?
