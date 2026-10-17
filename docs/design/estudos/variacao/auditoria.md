---
title: A autoauditoria da atualização de variação (2A)
atualizado: 17/10/2026
cobre: o relatório da 2A, depois dos merges da onda 2 no ramo variacao/integracao-onda2 — o VariedadeTest cheio com as fontes das frentes, os limites do plano §11, o orçamento de saturação, a complementaridade, um desenho por objeto real, os sais; o que passou, o que falhou, o que foi consertado e o que fica para o dono
---

# A autoauditoria (2A, 17/10/2026)

O pedido do dono (o item 8 de [[../../01-capitulo-1-ambientacao]], "A atualização de variação"): **"As ocorrências raras precisam
permanecer raras e a decoração deve ser complementar ao ambiente"**. O plano: [[plano]] §6.4 e §11. Tudo é conta, sem gerar terreno;
o que o medidor não vê (a luz, a textura, o modelo, o que o chunk recusa no mundo, o save reaberto) fica para as fotos dos roteiros.

## Como foi medido

- **O `VariedadeTest` cheio** (`gradlew.bat :dev:test --tests "com.devilsden.dev.VariedadeTest" -Dvariedade=cheia`): 60 caminhadas de
  10 km pelas rodovias e 578 círculos de 5 km nos mundos de teste 11 e 22; 73 checagens; 257 s. As vistas: 512 as raras de longe, 64
  os veículos, os cômodos e as fontes.
- **As fontes** (o pacote `com.devilsden.dev.variedade.fontes`, [[../../../arquitetura/05-ferramentas-de-teste]]): seis das oito do plano
  §9.6 — `lixo` (`Coleta`), `aterro`, `rede`, `decoracao2`, `veiculos_raros`, `integracao`; o aterro sanitário entrou também nas raras de
  longe e no censo. Os `postes` e o `vidro` ficaram vazios (o orçamento): os testes das frentes medem esses (a tabela de baixo).
- **O `SaisTest`** (dev): os donos de cada sal no código de todos os mods.

## O que passou (as 73 checagens)

| o que | medido | o limite |
|---|---|---|
| estruturas e obras idênticas, veículos de ficha idêntica, fachada igual fora de casa (pior caminhada) | 0 | 0 |
| a mesma fachada de casa ou sobrado | 2 (um par) | 2 |
| base, aeroporto, presídio, distrito, queda fora, queda na metrópole, **aterro sanitário** a até 512 (pior caminhada) | 1 | 1 |
| pista de terra e bloqueio militar a até 512 (pior caminhada) | 2 | 2 |
| caminhadas com 3 feiras ou mais | 0 de 60 | 0,109 |
| a mesma rara com a mesma forma | 0 | 0 |
| o censo, por círculo de 5 km: metrópole, base, distrito, presídio, aeroporto, queda fora, queda na metrópole, pista, feira, bloqueio militar | 0,988; 0,137; 0,343; 0,374; 0,176; 0,443; 0,061; 0,706; 1,472; 0,659 | as faixas de ±30% (§11) |
| o censo: o **aterro sanitário** (novo) | 0,343 | 0,26 a 0,48 (a do presídio) |
| postos, bloqueios policiais, batidos no poste por 10 km | 4,78; 1,58; 5,22 | 3 a 7; 1 a 2,5; ≤ 10 |
| o arranjo do posto: repetições por caminhada | 0,583 (o estudo: 2,23) | ≤ 0,8, **apertado para 0,60** |
| a silhueta do posto, repetida ÷ vista | 0,028 (era 0,10) | **apertada para 0,05** |
| as outras silhuetas (oficina, galpão, loja, conveniência, farmácia, escola, mercado, torre, edifício) e as formas (igreja, banco) | iguais às do estudo (± 0,005) | os tetos de hoje |
| o conjunto do cômodo repetido ÷ visto (cozinha, banheiro, enfermaria, escola, escritório, quarto) | 0,659; 0,927; 0,597; 0,189; 0,197; 0,541 (eram 0,807; 0,956; 0,71; 0,67; 0,696; 0,534) | **apertados** para 0,66; 0,93; 0,60; 0,19; 0,20 (+0,02); o quarto fica (0,554) |
| o veículo gêmeo; o gêmeo mais repetido | 0,122; 7 | 0,13; 7 |
| as correções: bloqueios militares por 10 km, com acampamento, peças soltas candidatas | 0,283; 100%; 94 | ±20% de 0,28; ≥ 80%; ±20% de 97 |

**O orçamento de saturação** (as fontes, por caminhada de 10 km, com a folga da amostra de 3 desvios):

| o que | medido | o teto (a folga) |
|---|---|---|
| bagagem no teto, bicicleta em cima, moto na caçamba, baú de entrega, carga espalhada | 0,50; **0,32** (era 0,62); **0,30** (era 0,67); 0,23; 0,40 | 0,5 (0,77); a bicicleta e a moto com catraca (0,34 e 0,32) |
| todas as variações raras | 1,75 (era 2,42) | 3 |
| o caminhão de lixo | **0,53** (era 1,08) | 0,8 (1,15); catraca 0,55 |
| as caçambas | 8,35 | 15 |
| o aterro sanitário a até 512 | 0,05 por caminhada | 0,12 |
| a sala saqueada | 0,167 (depois do conserto) | 0,5 |
| o item novo da decoração mais comum no ambiente dele | 50% (o extintor na recepção) | 80% |
| a forma da subestação das cidades: repetições por caminhada | 0,40 | 0,8 |

Os tetos que a caminhada não mede, nos testes das frentes (o build de 17/10/2026): o lixo na calçada 4,29% das colunas (teto 6%) e na
pista 0,356% (teto 1%), o `LixoNasRuasTest`; a lixeira em 38,8% das casas (teto 55%) e as caçambas 7,3 por 10 km de rua (teto 15), o
`PontosDeColetaTest`; o poste torto e o inclinado 6,5% (teto 10%) e os vãos de pé esticados 74,5% (teto 85%), o `RedeDaRodoviaTest`; a
linha em 24,8% dos km de rodovia (teto 45%), o `LinhasTest`; a subestação em 84% das metrópoles e 53% das vilas (nunca 100%), o
`SubestacoesTest`; o vidro: o estágio mais comum de 33 a 39% (teto 40%) e a forma mais comum de 2,9 a 6,9%, o `VidroNaConstrucaoTest`;
cada variação ≤ 0,5 por 10 km do trecho (o esperado), o `VariacoesTest`.

**A complementaridade:**

| o que | medido | o limite |
|---|---|---|
| móveis novos (`Interiores.ONDE`) e emprestados (`ONDE_EMPRESTADO`) fora do ambiente deles (pior caminhada) | 0 | 0 |
| lixo novo na calçada longe da lixeira e da caçamba (o foco solto; pior caminhada) | 0 | 0 |
| caminhão de lixo fora da rua de cidade (pior caminhada) | 0 | 0 |
| caminhão de lixo longe (mais de 24) de uma caçamba ÷ caminhões | 41% (era 57%: os primeiros de cada cidade são os da caçamba) | catraca, 43% |
| caminhadas com a mesma rara perto de outra da mesma família (a até 160; as variações, a sala saqueada, o aterro) | 3 de 60 (a bicicleta 2, a sala 1) | 0,077 (o acaso mais 3 desvios) |

A parte 1 da decoração é complementar por construção (uma receita por ambiente); a auditoria confere a parte 2 e os emprestados, onde o
pós-passe escolhe. O lixo novo longe dos pontos (8.108 miúdos em 60 caminhadas) é todo da sarjeta e do meio da pista: o "lixo que o vento
junta" do `LixoNasRuas`, do desenho.

## O que falhou e o que foi consertado

1. **A sala saqueada não era rara** (o primeiro passe): 0,517 por caminhada (teto 0,5), até 5 numa caminhada que corta o centro de uma
   metrópole, duas a até 160 blocos em 6 das 60. O conserto: a chance por cômodo elegível de 0,5% para 0,25% (`Interiores.SALA_SAQUEADA`):
   0,167 por caminhada, no máximo 3, pares em 1 das 60; no `InterioresTest`, 32 em 12.564 cômodos (0,25%). A digital das receitas não muda
   (a cena é do pós-passe, com o `SAL_CENAS`).
2. **A medida do foco solto** (208 na pior caminhada no primeiro passe) contava o miúdo da sarjeta como foco: a fonte separa a família
   `sarjeta` (só na pista, do desenho). Depois: 0.
3. **"O caminhão junto da caçamba"**: 5 longe na pior caminhada. O `NaColeta` vai primeiro às caçambas e, sem elas, à frente de outro
   comércio (o desenho da 1V); virou catraca (57%), não limite 0.
4. **Os sais repetidos de antes são sete, não quatro**: além dos quatro do estudo (`0xCA77_0020`, `0x0021`, `0x0022`, `0x0030`), o
   `SaisTest` achou `0xCA77_0004` (o `Frota.pose` e o `Vagas`), `0x0010` e `0x0011` (o `NoAeroporto` e o `VagoesDoMetro`). Os sete ficam
   na lista de exceções com o porquê (sementes de populações diferentes; trocar mudaria os mundos); nenhum sal novo repete (87 sais no
   código).

## O que fica para o dono

1. **Três raras passavam do teto nominal na caminhada** (pela folga da amostra): a bicicleta em cima 0,62 e a moto na caçamba 0,67
   (teto 0,5), o caminhão de lixo 1,08 (teto 0,8). A caminhada conta o que o jogador vê a até 64 blocos, com as ruas e os estacionamentos
   das cidades que ela corta; pelo trecho (o `VariacoesTest`), cada uma ficava ≤ 0,5. **Consertado** (17/10/2026, o ramo
   `variacao/conserto-raras`): a bicicleta de 0,4% para 0,225% (1,2% para 0,675% na fila), a moto na caçamba de 4% para 1,6%, o caminhão
   de 1 por 20 km de rua para 1 por 50 km (`Variacoes`, `NaColeta`). Nas 60 caminhadas do `VariedadeTest` cheio: a bicicleta 0,32, a
   moto 0,30, o caminhão 0,53, todas as variações 1,75; as catracas nesses números. A prova do limite (o
   `VariacoesTest.naRegraDeAntesDasChancesOsDecoradosSaoOsDeAntes`): na regra de antes das chances (`Variacoes.naRegraDeAntes`), os
   veículos decorados dos chunks de 2 metrópoles dão a digital do main (0x55DC9EEC663BBA65L); com as novas (0x6F84EAD1F502B47DL), só
   mudam os que tinham a bicicleta ou a moto, e os caminhões de cada uma das 115 metrópoles são os primeiros dos de antes (139 → 55).
   As digitais de antes (as do `VariacoesTest` e do `RodoviasDeAntesTest`) não mudam: são dos veículos de antes do decorador.
2. **Um desenho por objeto real** (a prancha: `auditoria-pares.png`, ao lado deste arquivo):
   - **o pneu** (o das Ruínas, o solto e a pilha da decoração, as peças do Carros): os cinco leem iguais, o cinza de pó na banda (~(80,76,70))
     e o flanco mais escuro com o furo. A meta da §9.7 (a face de lado ≥ 70 de luminância): a banda passa (77 e 78), o flanco não (59 a 63;
     antes 27 a 35). **Consertado** (17/10/2026): o flanco, o talão e o ombro mais claros nos três geradores (`gera_texturas.py`,
     `gera_texturas_decoracao.py`, `veiculos/_peca_carro.py`), o furo do meio escuro; a face: as Ruínas 78, a decoração 73 (a gasta 77),
     a pilha do Carros 74 (a roda de carro, com o aro, 121);
   - **o tambor**: o mesmo desenho (o azul com as nervuras); o da decoração mais saturado e sem a ferrugem do das Ruínas: lê como o mesmo
     tambor, mais novo;
   - **a banca de caixotes da feira e o caixote da decoração**: iguais (a madeira clara, as frestas escuras; luminância 134 e 137);
   - **a lixeira de poste** (a laranja de plástico da decoração) **e a lixeira das casas** (a de metal da 1L): dois objetos reais
     diferentes, cada um com o seu desenho;
   - **o lixo do acampamento** (o mosaico cheio das Ruínas) **e o lixo espalhado da decoração** (os pedaços soltos): leem diferente.
     Proposta: o do acampamento seguir o da decoração.
3. **As fontes `postes` e `vidro`** ficaram vazias (o orçamento); os números delas vêm dos testes das frentes (acima).
4. **A repetição dos objetos de série** (a mesma lixeira pela ficha em 22% das vistas, os miúdos da sarjeta em 83%): registrada sem
   limite; o objetivo do dono fala de situações e estruturas.
5. **As fotos** dos roteiros da onda 2 (`variacao-vidro`, `variacao-decoracao2`, `variacao-pente-fino`) e a volta da integração: a palavra
   final, com o integrador.

Vizinhos: [[LEIA]] · [[plano]] · [[critica]] · [[estudo-repeticao]] · [[../../../arquitetura/05-ferramentas-de-teste]] ·
[[../../../arquitetura/14-a-decoracao]]
