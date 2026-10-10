---
title: Estudo M4A2h — a cidade e o jogador (a queda de avião dentro da metrópole)
atualizado: 10/10/2026
cobre: quais metrópoles têm a queda e onde ela passa dentro de cada uma (o sorteio, o caminho, longe de quê), o que acontece com o que já está de pé (os prédios, o metrô, a rotatória, o mobiliário, os carros, o loot), o que o jogador vê ao chegar, as ferramentas de teste, os testes e o custo; medido nas plantas de verdade; só leitura, tudo proposta do agente
---

# Estudo M4A2h: a cidade e o jogador (10/10/2026)

O estudo foi só de leitura: não mexi no projeto (só escrevi este arquivo) e não rodei o jogo. O pedido do dono está em
[[../../01-capitulo-1-ambientacao]], "A queda de avião dentro das metrópoles" (e na memória [[queda-na-metropole]]): um avião grande
que "passa rasgado e quebra tudo no caminho dele", "quando a cidade já está de pé"; **1 em 20 metrópoles**; o ermo fica como está.
**Tudo o que o dono não disse é proposta do agente.** O estudo da destruição (`estudo-destruicao.md`, ao lado) diz como o avião
quebra cada coisa; este diz **em qual cidade, por onde, como o jogador acha e vê, e como se mede**.

As referências usam a raiz `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\`, com as abreviações:
- **PM**: `mods\ruinas\src\main\java\com\devilsden\ruinas\cidade\PlantaDaMetropole.java`; **PdM**: `…\cidade\PlantaDoMetro.java`;
  **AQ**: `…\cidade\Arquiteto.java`; **CO**: `…\cidade\Construcao.java`; **PV**: `…\povoado\Povoados.java`; **PI**: `…\povoado\Pistas.java`;
  **RO**: `…\estrada\Rodovias.java`; **ES**: `…\estrada\Estrada.java`; **SI**: `…\estrada\Sinalizacao.java`; **PL**: `…\estrada\PostesDeLuz.java`;
  **QM**: `…\estrada\QuedasDoMundo.java`
- **EC**: `mods\carros\src\main\java\com\devilsden\carros\Estacionar.java`; **FR**: `…\carros\Frota.java`; **NC**: `…\carros\NaCalcada.java`;
  **CR**: `mods\carros\src\client\java\com\devilsden\carros\client\CarroRenderer.java`
- os docs: **doc 05** = as ferramentas de teste, **doc 08** = as cidades e estradas, **doc 11** = o metrô, **doc 12** = os aeroportos,
  **doc 13** = os aviões.

**As medidas novas** são deste estudo, feitas fora do repositório, com as classes compiladas do build de 10/10/2026 (as plantas de
verdade: `PlantaDaMetropole.de` com as rodovias que chegam, a `Sinalizacao.daMetropole`, o metrô e a rotatória; o chão é o
`RelevoDeMentira`, o calibrado pelo jogo; os mundos são os do FerroviasTest, sais 11 a 55, 98,3 × 98,3 km cada, com os vulcões). Os
programas e as saídas ficam no scratchpad da sessão, em
`C:\Users\pedro\AppData\Local\Temp\claude\C--Users-pedro-OneDrive-Documentos-Claude-Code-Minecraft-Devils-Den\8cc5b73d-f8af-43d5-9bd4-984dc5a0c0a6\scratchpad\m4a2h_cidade\`:
`MedeQuedaNaMetropole.java` (o sorteio e a distância; `saida.txt`), `MedeDistancia.java` (a distância por chance; `distancia.txt`) e
`MedeCaminho.java` (o caminho em cada metrópole; `caminho_*.txt`, a regra recomendada em `caminho_final.txt`). Os sais do sorteio são de
demonstração (o de verdade ainda não existe): o número exato de um mundo muda com ele; a média e a faixa, não.

---

## 0. A resposta curta

1. **A trava de coerência, primeiro (seção 1):** o pedido diz "~98 metrópoles por mundo de teste, 37 das maiores" e "~5 com a queda".
   Os testes medem **de 104 a 136 metrópoles por mundo, 122 na média**, 46 com metrô. Com 1 em 20, são **~6 por mundo** (de 5,2 a 6,8
   pelos cinco mundos), não ~5. O dono escolhe qual vale: 1 em 20 (~6) ou 1 em 24 (~5).
2. **Quais cidades:** o sorteio pela **semente da cidade** com um sal novo, a chance igual para todas (a opção que o dono escolheu). Local,
   sem depender de nada: não muda nenhum outro sorteio. Pesar pelo tamanho (de 2% a 8%) dá o mesmo número por mundo e mais quedas nas
   cidades com metrô (~51% em vez de 37%, pela conta); fica como alternativa para o dono.
3. **Achar:** quem visita 15 metrópoles acha uma com 54%; de um ponto qualquer do mapa, a borda da cidade com a queda mais perto fica a
   **19 km na mediana** (7 a 33 km no p10 e no p90), ~75 min andando. Rara, mas encontrável, como o dono pediu.
4. **Por onde (proposta):** o avião vem de fora, baixo (a linha do voo entra pela borda a **~50 blocos** do chão), **passa ao lado do
   centro cortando as torres** e toca o chão depois dele, deslizando para fora até um lugar aberto (o cruzamento de duas avenidas, de uma
   avenida com uma rua, um parque ou um estacionamento), a 0,15 a 0,65 do raio. **Nunca em cima da rotatória** (a linha passa a 25 blocos
   ou mais acima dela, ou ao lado), nunca no chão das estações do metrô, sempre no chão aplainado (até o raio − 24).
5. **Quanto:** medido em 351 metrópoles, como se todas tivessem a queda: todas acham caminho; o caminho dentro da cidade tem **~630
   blocos** (488 no ar e 146 no chão, na mediana); toca **34 prédios na mediana** (de 22 a 56; 4,5% da cidade), **~7 torres de 10
   andares ou mais** (as medianas: 4 cortadas no ar e 3 no deslize), o mais alto com 23 andares na mediana. Os grandes estabelecimentos aparecem sem forçar: a
   escola, o parque, o shopping e o hospital, cada um em ~1 de cada 4 quedas.
6. **O que já está de pé:** quase tudo reage sozinho se a queda entrar na planta como **explosões da queda** ao longo da linha (os prédios,
   o entulho, os semáforos, os abrigos, as motos e as bicicletas já leem as explosões). Ficam de fora e pedem regra: as placas, as faixas
   de pedestre, os postes de luz, os carros (pelas reservas, como o afundamento do metrô) e os acessos do metrô (entulhados).
7. **O metrô:** o deslize alcança uma linha em 15% das cidades com metrô (11% uma rasa). A proposta é o sulco raso por cima (a regra do
   estudo da destruição) e, como opção do dono, o **afundamento registrado** no metrô: o buraco que abre o túnel, pelo mecanismo que já
   existe.
8. **O custo por cidade:** o caminho custa ~1 ms (o máximo medido, 20 ms); **nenhuma medida do chão cru** (dentro do raio − 24 o chão é o
   da planta, PM:320), contra ~1.800 por queda no ermo. O preço é o da planta da metrópole, que já é pago (5,4 s na primeira visita).
9. **As ferramentas:** `/dd metropole queda ir`, `/dd metropole queda contar` e `/dd metropole quedas` (o sorteio exato numa caixa, sem
   visitar), o JSON, e um roteiro num mundo novo com a caixa prevista por um teste, como o `aCaixaDoRoteiroPelaSementeDoJogo`.

---

## 1. A trava de coerência: quantas metrópoles há num mundo de teste

| fonte | o que diz |
|---|---|
| o pedido do dono, a resposta das opções ([[../../01-capitulo-1-ambientacao]], linha 533) e a memória [[queda-na-metropole]] | "os mundos de teste de 98 × 98 km: ~98 metrópoles cada, 37 das maiores"; "1 em 20 metrópoles: ~5 por mundo de teste" |
| o estudo da destruição, ao lado (F15) | repete os ~98 e os ~5 por mundo, ~1 a cada ~1.900 km² |
| o FerroviasTest (a saída do build de 09/10/2026, `TEST-com.devilsden.ruinas.povoado.FerroviasTest.xml`) | mundos 11, 22, 33, 44 e 55: **115, 132, 104, 136 e 122 metrópoles** (609 em 5 mundos, 121,8 na média) |
| o AeroportosTest (doc 12, "Medido") | 1.009 metrópoles em 8 mundos de 98 × 98 km (126 por mundo) |
| o PistasTest (doc 12, "Medido com as chances do dono") | 587 sem o raio do aeroporto e 152 com ele em 6 mundos: 739 (123 por mundo) |
| a conta (PV:96-97, 167) | 16 × 16 quadrados de 6.144 blocos por mundo, metade com metrópole: 128, menos as que caem num vulcão |
| este estudo (`saida.txt`, a parte A) | os mesmos 115, 132, 104, 136 e 122; com raio de 465 ou mais (o metrô): 42, 48, 42, 53 e 43 (**46 na média, 37,4%**); com 492 ou mais (o aeroporto): 24, 20, 23, 28 e 20 |

**As duas versões:** "~98 e ~5 por mundo" (o texto) contra "~122 e ~6 por mundo" (os testes). Não escolhi sozinho. As consequências:
- com 1 em 20, **~6,1 por mundo** (de 5,2 a 6,8 pelos cinco mundos; em 200 sorteios de demonstração, de 1 a 15, o mais comum 6, nenhum
  mundo sem nenhuma); 1 a cada ~1.600 km² (o mundo 11 numa área de 87.000 km²: 1 a cada 1.611 km², `distancia.txt`);
- para ficar nos ~5 por mundo do texto: **1 em 24** (122/24 = 5,1);
- a frase "quem visitar 15 metrópoles tem ~55%" continua certa (1 − 0,95^15 = 53,7%): ela não depende de quantas há.

O resto deste estudo usa 1 em 20, a decisão do dono.

---

## 2. O que o código já dá, e o que isso obriga

| # | Fato (com a fonte) | Consequência para a cidade e o jogador |
|---|---|---|
| F1 | A metrópole sai de uma grade de 6.144 com 50%, raio sorteado de 380 a 520, e tem uma **semente própria** (`mistura(h ^ 3L)`, PV:96-97, 163, 167). | O sorteio da queda pela semente da cidade é local e determinístico: não lê nada, não muda nada. |
| F2 | A planta é feita uma vez por cidade e guardada (RO:476-479), nesta ordem: as ruas e as esquinas, a rotatória, os quarteirões inteiros, o metrô, os lotes (PM:242-263), e por último as explosões (8 + raio/25, raio 8 a 22, até 72 acima do centro: PM:267-273). O estado da cidade é sorteado de 0,25 a 0,65 (PM:242). | "A cidade já de pé" é a planta inteira. A queda é um passo a mais **no fim dela**, que lê o que está pronto e muda o que está no caminho, antes de qualquer bloco ir para o mundo. Não dá para simular depois, no mundo: cada chunk é escrito sozinho, em qualquer ordem, e a regra do projeto é "a ordem dos chunks não muda nada". |
| F3 | Os prédios são desenhados uma vez, já com o estrago, e guardados pela semente do prédio (RO:500-504); o Arquiteto aplica cada explosão que alcança a caixa do prédio (no miolo, tudo; na casca, fica o aço; AQ:789-812) e depois derruba o que ficou solto (AQ:72-73). | Uma explosão a mais na lista da planta já corta prédios, sem nada solto, igual em todo chunk. É a porta de entrada mais barata para "levar tudo com ele". |
| F4 | Em volta de cada explosão, o entulho espalhado no chão firme até 1,7 raio (CO:124-127, 459-461); uma planta de metrópole entra no chunk até 40 do círculo (RO:602). | O entulho da queda sai de graça; uma explosão da queda a até o raio − 24 com raio até ~37 ainda cabe na margem. |
| F5 | O semáforo perto de uma explosão (1,3 raio na horizontal e menos de 1 raio na altura: SI:569) fica caído, sumido ou só a estrutura (SI:832-836); o abrigo de ônibus fica destruído ou sumido (SI:1361); o bicicletário, caído (SI:1741); a moto e a bicicleta da calçada saem (NC:161, 376). A placa (PARE, pedestres, atenção) e a faixa de pedestre não olham as explosões. | O mobiliário da faixa da queda reage quase todo sozinho, se a explosão estiver perto do chão; as placas e as faixas pedem uma regra. |
| F6 | O afundamento do metrô entra nas reservas da avenida, e os carros desviam dele (SI:415-431, o `extras`; FR:85). | O corredor da queda entra nas reservas do mesmo jeito: a Frota, que já desvia do mobiliário, desvia dele. |
| F7 | O chão dentro do círculo até o raio − 24 é o da planta, sem o chão natural (`chaoDaPlanta`, PM:320); daí até 16 além do círculo volta ao natural (PM:71-72, 473-487). | Dentro do raio − 24, o chão da queda não precisa de nenhuma medida do chão cru (no ermo, ~565 na conferência e ~1.270 no chão de cada queda: doc 12, "Medido", a junção). |
| F8 | O metrô só nas metrópoles de raio 465 ou mais (PdM:48), debaixo das avenidas; a estação é uma caixa de 49 × 17 (PdM:52); a linha rasa tem o teto do túnel 2 ou mais abaixo do asfalto, a funda bem mais fundo (PdM:113-131; doc 11, "As faixas"); o afundamento só na rasa, nunca encostando na rotatória (doc 11, "O estrago"). | A queda só pode abrir o túnel em cima de uma linha rasa, fora das estações, e longe da rotatória. |
| F9 | A rotatória: o quadrado da praça de meio lado 26 (PM:62), o centro com a fonte ou o monumento de até 17 de altura (obelisco e coluna 17, relógio 16; doc 08, "A rotatória do centro, Medido"); a explosão da cidade não toca o centro (AQ:69-70). | A linha do voo que passa por cima da praça baixa demais atravessa o monumento: ou se proíbe, ou vira uma cena própria (seção 4.3). |
| F10 | O aeroporto fica fora da cidade, com a cerca a raio + 160 a 560, e a pista **de lado para a cidade** (doc 12, "O sítio"). O terminal de carga e a pista de terra também ficam fora. As quedas do ermo e da aproximação ficam a raio + 200 de toda metrópole (doc 12, "Longe de quê"). | Nada da queda dentro do círculo encosta neles. O "pouso que não chegou" aponta para o lado do aeroporto, não para o eixo da pista (o eixo não passa pela cidade). |
| F11 | As rodovias terminam na primeira rua da grade, vindo de fora (o encontro; PM:325-328; doc 08, "As metrópoles"). | O jogador que chega pela rodovia entra pela borda, no encontro: dali se mede o que ele vê. |
| F12 | O avião é desenhado até min(256, 16 × os chunks): ~192 blocos com o alcance padrão de 12 chunks (CR:56; doc 13, "O desenho"); os blocos, até o alcance. | "Ver de longe" é ver a até ~192 blocos. |
| F13 | Os comandos de hoje: `/dd metropole ir|contar` (a rotatória, IrNaRotatoria), `/dd metro ir|contar`, `/dd aviao ir|contar|quedas` (doc 05). Várias classes registram o mesmo `/dd aviao` (IrNaQueda.java:100, IrNoAviao.java:70). | Os comandos da queda cabem debaixo de `/dd metropole`, numa classe nova, sem mexer nos de hoje. |
| F14 | Os canais das Ruínas em uso: 801 a 874 (a sinalização), 1200 a 1299 (o metrô), 1300 a 1399 (os aeroportos), 1400 a 1449 (as pistas de terra, PI:149), 1500 a 1549 (a rotatória), 1600 a 1649 (as quedas, QM:765, 790). Os sais livres do mod Carros: 0xCA77_0018 a 001F e 0023 a 002F (o 0030 é da rotatória). | A queda na metrópole ganha a faixa **1650 a 1699** e um sal próprio; nenhuma sequência de hoje muda. |

---

## 3. Quais metrópoles: o sorteio

### 3.1 A regra (proposta)

- **A cidade tem a queda** se `uniforme(mistura(semente da metrópole ^ SAL_QUEDA_NA_METROPOLE)) < 0,05` (o canal 1650): só a ficha da
  cidade, como a pista de terra (PI:584-586). Não lê a planta, os vizinhos, nem o chunk; não muda nenhum outro sorteio.
- **Todas as metrópoles concorrem igual** (de 380 a 520 de raio, com ou sem metrô, com ou sem aeroporto): é a opção que o dono escolheu
  ("1 em 20 metrópoles", ~1 a cada 1.600 km²).
- **Sem lugar:** se nenhuma das tentativas do caminho servir (seção 4), a cidade fica sem a queda, e a contagem diz "sem_lugar". Medido: 0
  em 351 com 48 tentativas, 1 em 247 com 24 (seção 4.4).

### 3.2 A alternativa: pesar pelo tamanho (para o dono)

O dono falou primeiro em "uma a cada 70 cidades das metrópoles das maiores" e depois escolheu 1 em 20 de todas. Uma conta no meio:
**a chance de 2% (raio 380) a 8% (raio 520)**, a mesma média de 5%. Medido (`saida.txt`, 200 sorteios): o número por mundo é o mesmo
(de 0 a 14, o mais comum 6; um mundo em 200 sem nenhuma); muda **qual** cidade: pela conta, as com metrô ficam com ~51% das quedas
(com a chance igual, 37%, a fração delas nos mundos), e as torres e o metrô aparecem mais. A recomendação é a chance igual (a escolha do dono); a outra fica como opção.

### 3.3 Quantas por mundo e a distância (medido)

| chance | cidades com a queda por mundo de 98 × 98 km | 1 a cada | da borda da mais perto, de um ponto qualquer (p10, mediana, p90) | a até 10 km | a até 20 km |
|---|---|---|---|---|---|
| 1 em 10 | ~12 | 792 km² | 4,8 / 13,5 / 24,5 km | 33% | 78% |
| **1 em 20 (o dono)** | **~6,1** | **1.611 km²** | **7,0 / 18,8 / 34,7 km** | **19%** | **54%** |
| 1 em 20 pelo tamanho | ~6,1 | 1.592 km² | 7,0 / 19,1 / 34,3 km | 18% | 53% |
| 1 em 30 | ~4 | 2.274 km² | 8,4 / 22,9 / 41,2 km | 13% | 41% |
| 1 em 40 | ~3 | 3.120 km² | 10,0 / 27,1 / 48,3 km | 10% | 32% |

(`distancia.txt`: o mundo 11 em 48 × 48 quadrados de metrópole, 87.000 km², 1.088 metrópoles, 1 a cada 79,9 km²; 8 sais de demonstração,
3.000 pontos cada.) Para comparar: a metrópole qualquer mais perto fica a 3,6 km na mediana; a queda do ermo, ~1 a cada 173 a 181 km²
(doc 12); os aeroportos, 1 a cada ~340 km² (226 em 8 mundos, doc 12).

**Quantas o jogador visita até achar:** 1 − 0,95^N: 5 cidades 23%, 10 cidades 40%, 15 cidades 54%, 20 cidades 64%, 30 cidades 79%, 40
cidades 87%. Andando a ~4,3 blocos por segundo (o andar do jogo: 224 blocos em 52 s, a medida do M1d), os 19 km da mediana são ~75 min.

### 3.4 O avião (proposta, para alinhar com o estudo da destruição)

O dono: "os grandes são gerados dentro das próprias cidades mesmo". A medida do caminho usou o jato largo 35%, o médio 35%, o regional 15%
e o turbo-hélice 15%, com a meia largura da faixa de cada um igual à das quedas do ermo (16, 20, 24 e 36: QM:592). **Na cidade com
aeroporto** (~1 em 5 das sorteadas), o porte segue a classe dele, como a H1 (o regional sem o jato largo); o estudo da destruição propõe o
mesmo. O teco-teco e o bimotor ficam de fora (o deles é o ermo e as pistas de terra).

---

## 4. Onde a queda passa dentro da cidade

### 4.1 A forma do caminho (os nomes deste estudo)

- **D, o destroço principal:** onde o avião para. Num lugar aberto, a 0,15 a 0,65 do raio a partir do centro.
- **T, o toque no chão:** de 100 a 250 blocos antes de D (pelo porte: o turbo-hélice 70 a 150, o regional 90 a 180, o médio 110 a 220,
  o largo 130 a 250). De T a D, **o deslize**: tudo no chão, na meia largura da faixa.
- **E, a entrada:** onde a linha do voo, subindo de T para trás no ângulo da descida, passa da altura de tudo (130 acima do chão) ou sai
  do círculo. De E a T, **o voo**: corta o que é mais alto que a linha, na meia largura.
- O estudo da destruição chama de P o toque no chão (lá, a 0,15 a 0,6 do raio) e dá a força e o atrito que dizem onde o avião para; aqui
  a medida fixou o fim (D) num lugar aberto e sorteou o deslize. As duas regras cabem no mesmo programa de medida; a do estudo técnico
  decide.

### 4.2 Onde fica o destroço principal (medido)

Os lugares abertos de cada cidade, a 0,15 a 0,65 do raio (`caminho_final.txt`, 351 cidades): **o cruzamento de duas avenidas** (8 por
cidade na mediana, de 8 a 12), **o de uma avenida com uma rua** (36, de 24 a 60) e **o parque ou o estacionamento** (2, de 1 a 3). Por quê
abertos: a avenida tem 15 blocos de calçada a calçada e 18 entre os lotes (PM:55-56), e a fuselagem de um jato largo (60 de comprido:
QM:593) cabe nela; a envergadura não, e as asas ficam nos lotes que a queda derrubou. Sorteados 50/30/20 entre os três; saíram 56%, 38%
e 6% (há poucos parques e estacionamentos naquela faixa do raio).

### 4.3 O rumo e a descida: as variantes medidas

Cada linha é a mediana (o p10 e o p90 entre parênteses) de 247 metrópoles dos mundos 11 e 22 com 24 tentativas, e a última de 351 dos
mundos 11, 22 e 33 com 48:

| rumo | descida | prédios tocados | no deslize | cortados no voo | torres de 10+ cortadas no voo | o mais alto (andares) | da cidade | da borda ao 1º prédio tocado |
|---|---|---|---|---|---|---|---|---|
| livre | 12 a 20° | 23 (12 a 42) | 19 | 3 | 0 (p90 3) | 14 | 3,2% | 130 |
| livre | 8 a 16° | 25 (13 a 44) | 19 | 4 | 0 (p90 3) | 14 | 3,4% | 122 |
| livre | 6 a 12° | 25 (14 a 46) | 19 | 6 | 0 (p90 3) | 14 | 3,6% | 107 |
| livre | 4 a 8° | 29 (14 a 50) | 19 | 7 | 0 (p90 3) | 14 | 3,9% | 91 |
| pelo centro | 6 a 12° | 29 (17 a 48) | 16 | 12 | 4 (p90 8) | 24 | 4,0% | 187 |
| pelo centro | 4 a 8° | 32 (20 a 55) | 16 | 16 | 4 (p90 9) | 24 | 4,5% | 170 |
| pelo centro | 3 a 6° | 35 (22 a 59) | 16 | 18 | 4 (p90 9) | 24 | 4,9% | 146 |
| **pelo lado do centro, 4 a 8°, 25 acima da praça** (a recomendada) | | **34 (22 a 56)** | **17** | **16** | **4 (p90 7)** | **23** | **4,5%** | **165** |

"Livre": o rumo de 0 a 360°. "Pelo centro": o rumo é o do centro para D, ±30° (o avião veio por cima do miolo, das torres, e desliza
para fora). Nas linhas "livre", o deslize é o mesmo nas quatro (o ângulo é sorteado depois do lugar, do porte e do rumo): só o voo muda.

**O que a medida diz:**
- **Com o rumo livre, o avião quase nunca pega as torres no ar** (a mediana 0): o voo vai para o lado de fora, sobre as casas. A queda
  fica um rasgo baixo, sem o "degrau" no skyline que o estudo da destruição quer ver de longe.
- **Pelo centro, a linha corta as torres** (4 de 10 andares ou mais na mediana, mais 3 no deslize; o mais alto com 23 a 24 andares) e
  passa de 29 para 34 prédios tocados.
- **Mas pelo centro a linha do voo passa por cima da praça em 40% das quedas** (98 de 247), a **7,6 blocos** do chão na mediana (de 3,8 a
  14,4): abaixo dos monumentos (de 9 a 17, F9). Sem uma regra, o avião atravessaria o obelisco. Com a regra "a faixa do voo sobre a
  praça só a 25 blocos ou mais" (o monumento mais alto, 17, mais 8), os números da destruição não mudam (34 prédios, 4 torres), e a
  rotatória fica de pé: **o avião passa ao lado do centro**, entre as torres dos quarteirões inteiros que cercam a praça.
- **A descida rasa corta mais no ar** (de 3 prédios a 12 a 20° para 18 a 3 a 6°) e começa o rasgo mais perto da borda (o jogador o vê
  antes). Os 4 a 8° ficam no meio e casam com o "rasante" do estudo da destruição (5 a 14°); o "mergulho" dele (25 a 50°) é a linha de 12
  a 20° daqui para baixo: menos corte no ar, a catástrofe concentrada.

**A recomendação** (proposta): o destroço principal num lugar aberto a 0,15 a 0,65 do raio; o rumo do centro para ele ±30°; a descida
de 4 a 8° nos rasantes; a faixa do voo sobre a praça só a 25 ou mais. Para não virar padrão ("toda cidade com a queda tem o rasgo saindo do
centro": [[nada-com-cara-de-padrao]]), **70% pelo lado do centro e 30% com o rumo livre** (um rasgo baixo atravessando o anel do meio);
e os três jeitos do estudo da destruição por cima disso.

### 4.4 Longe de quê (proposta, com o que a medida recusou)

| regra | por quê | recusas medidas (1.468 tentativas, 351 cidades) |
|---|---|---|
| o deslize inteiro (T, D e a meia largura) até o raio − 24 | o chão da planta, sem o chão cru (F7); longe do encontro das rodovias e da volta ao chão natural | 0 com o rumo pelo centro (16 de 325 com o rumo livre) |
| a faixa do deslize fora do quadrado da praça mais 4 | a rotatória, o monumento, os carros do anel e a escada da estação da praça | 751 |
| a faixa do voo sobre a praça só a 25 ou mais | o monumento de até 17 (F9) | 246 |
| a faixa do deslize a 12 ou mais (ou a meia largura, se menor) de toda caixa de estação | a estação fica a 2 ou 3 do asfalto; o colapso, se houver, fica no túnel | 120 |
| D num lugar aberto | a fuselagem cabe na avenida, o resto nos lotes derrubados | — |
| nada da queda fora do círculo, no chão | o aeroporto, o terminal de carga, a pista de terra, as rodovias de fora, as ruínas e as quedas do ermo ficam fora (F10); a linha do voo passa por cima da borda a ~50 blocos | — |

**As tentativas:** com 24, 246 de 247 cidades acharam (1 sem lugar); com **48** (a mesma das quedas do ermo, QM:554), **351 de 351**,
a que achou é a 3ª na mediana (p90 a 9ª, a pior a 26ª). O caminho mede cada tentativa só na planta: ~1 ms por cidade (seção 9).

### 4.5 A cidade com aeroporto (proposta)

A pista fica de lado para a cidade (F10): o eixo dela não passa pela cidade, e "alinhar com a pista" não serve. A coerência é outra: **o
destroço principal do lado do aeroporto** (o rumo do centro para D a até ±60° do rumo do centro para a cerca), o avião vindo do outro lado,
cruzando a cidade e caindo antes de chegar ("o pouso que não chegou", a frase do estudo da destruição). O porte é o da classe do aeroporto
(3.4). Não medido (corta os candidatos em ~1/3; as 48 tentativas sobram).

---

## 5. O que já está de pé, e o que acontece com cada coisa

O caminho medido (a regra recomendada, 351 cidades) atravessa, na mediana, **1 avenida e 2 ruas** no deslize (até 2 e 5), com ~137 blocos
de eixo de avenida e ~208 de eixo de rua dentro da faixa.

| o que | o que a medida diz | o que acontece (proposta) | quem faz (onde entra) |
|---|---|---|---|
| **os prédios dos lotes** | 34 tocados na mediana: por queda, ~15 edifícios, ~8,5 torres (de qualquer altura), ~4 sobrados, ~2,5 esqueletos, ~2,4 lojas, ~0,7 farmácia, ~0,5 conveniência, ~0,7 casa | o corte e o arrasado do estudo da destruição; o estado do prédio no deslize cai (até 0,05), e o Arquiteto faz o resto, nada solto (F3) | a planta (a lista de prédios e as explosões da queda), antes de qualquer desenho; o desenho guardado é o mesmo para todos |
| **os quarteirões inteiros** | por queda: o parque 28%, a escola 28%, o shopping 26%, o hospital 24%, o mercado 19%, o estacionamento 19%, a delegacia 15%, a igreja 13% | o mesmo dos prédios; o parque e o estacionamento podem ser o lugar de D | idem |
| **o entulho espalhado** | — | sai de graça em volta das explosões da queda no chão (F4) | a Construcao, como hoje |
| **o loot (M3d)** | — | o guardado fica com a chance 0,45 + 0,55 × estado (AQ:1207): no prédio arrasado, menos da metade; o que sobra fica no piso. As malas do avião (os blocos miúdos) são o lugar da "bolsa" do overhaul futuro ([[loot-overhaul-futuro]]); por ora, sem loot | o Arquiteto, sem regra nova |
| **os semáforos** | ~3,7 por queda na faixa do deslize | caídos, sumidos ou só a estrutura (F5), se as explosões da queda ficam a até ~2 do chão no deslize | a Sinalizacao, sem regra nova |
| **os abrigos de ônibus** | ~1,3 por queda | destruídos ou sumidos (F5) | idem |
| **as placas** (PARE, pedestres, atenção) | ~0,8 PARE, ~0,2 pedestres por queda | caídas, tocos ou sumidas: uma regra nova (a placa não olha as explosões, F5), como os "cruzamentos arrasados" dos semáforos | a Sinalizacao (o corredor da queda como uma máscara de arrasado) |
| **as faixas de pedestre** | ~3,4 por queda | a tinta some debaixo do asfalto queimado e rachado | a Sinalizacao (não pintar no corredor) |
| **os postes de luz** | — | caídos ou sumidos no corredor; a regra é uma só, `PostesDeLuz.pecas` (PL:107-118), e a decisão tem de entrar nela (o braço passa para o chunk vizinho: apagar depois, no mundo, cortaria o poste pela metade) | o PostesDeLuz, lendo o corredor da planta |
| **os carros da rua (M4a)** | ~6 esperados na faixa do deslize (1 a cada ~60 na avenida e ~75 na rua, a densidade da Frota; de 2,7 a 10,6) | o corredor nas reservas da Sinalizacao (F6): nenhum carro de antes fica dentro; o estudo da destruição põe os "jogados" (empurrados, capotados) como parte da cena | a Frota, pelas reservas; a cena, no mod Carros |
| **os outros veículos** | — | o estacionamento derrubado, a viatura na frente da delegacia, a moto na calçada, o batido no poste, o ônibus do ponto: todos leem o corredor (ou o desenho já estragado do lote); nenhum dentro dele, fora os da cena | Vagas, NaFrente, NaCalcada (já lê as explosões, F5), NoPoste, NaRotatoria |
| **o metrô: o túnel** | o deslize alcança uma linha em 20 de 132 cidades com metrô (15%): **rasa 14 (11%)**, funda 7; D em cima de uma linha em 5 | a regra base: o sulco com 1 de fundo em cima da linha (o estudo da destruição, F13 dele). A opção do dono: **o afundamento da queda**, um `AFUNDAMENTO` registrado na planta do metrô no cruzamento com a rasa (maior que o de hoje: o funil de raio 3 a 6), com o entulho no túnel e uma peça do avião lá dentro; os trens do metrô já param contra o desabamento | a planta do metrô lê a queda (os dois na planta da metrópole); o PlanoDoMetro abre o funil depois da pista (ES:160) |
| **o metrô: as estações** | 120 tentativas recusadas por elas | fora do deslize (4.4) | a regra do caminho |
| **o metrô: os acessos** | o deslize toca um acesso em 11 de 132 cidades (8%) | o acesso no corredor fica "entulhado até o teto" (o estado que já existe, doc 11, "Os acessos"), a cobertura caída ou sumida, o totem caído | a planta do metrô (o estado do acesso pela queda) |
| **o metrô: o desabamento já sorteado** | perto do deslize em 4 de 132 | nada a fazer: os dois convivem | — |
| **a rotatória** | 751 tentativas recusadas pelo quadrado da praça, 246 pela linha baixa | de pé. A opção do dono: **a queda que termina na rotatória** (o monumento arruinado, a cauda na fonte seca, os carros do anel jogados): mexe no Monumentos, no NaRotatoria e na escada do metrô da praça; só se o dono quiser | — |
| **as rodovias que chegam e o PARE do fim** | o deslize fica a raio − 24 − meia largura do centro, e o encontro fica na primeira rua de fora | nada | — |
| **o chão** | dentro do raio − 24, o da planta (F7) | o sulco e os riscos do estudo da destruição por cima, até 2 de fundo; a cratera do mergulho até 3 (nunca a até 3 do metrô) | um passo novo no Estrada.place, depois das ruas e antes dos prédios |
| **o aeroporto, o terminal, a pista de terra, as quedas do ermo** | fora do círculo (F10) | nada | — |

**A peça que falta para "levar tudo":** a explosão. O estudo da destruição propõe o corte numa linha (a faixa da silhueta); se ele virar
uma lista de **explosões da queda** na planta (as do voo na altura da linha, as do deslize a 1 ou 2 do chão), seis leitores de hoje (o
Arquiteto, a Construcao, a Sinalizacao em três lugares e o NaCalcada) já respondem. Se o corte for outra coisa (uma faixa, não esferas),
cada um desses leitores precisa aprender a ler a faixa. Fica para o estudo técnico escolher; daqui, a lista de quem lê.

---

## 6. O que o jogador vê

Medido na regra recomendada (351 cidades), com o alcance padrão de ~192 blocos (F12):

| de onde | a distância (mediana; p10 a p90) | o que aparece |
|---|---|---|
| **de fora, no ermo** | — | a cidade só aparece a ~192 da borda. A linha do voo passa por cima da borda a ~50 blocos (de 34 a 71): nada quebrado na borda. Nenhum sinal antes da cidade (ver a "trilha de peças", abaixo) |
| **da borda do círculo ao primeiro prédio tocado** | **165** (97 a 226); a até 192 em **~70%** das quedas | quem chega pela borda vê, em 7 de 10 quedas, o primeiro prédio cortado sem entrar |
| **do encontro da rodovia ao prédio tocado mais perto** | **213** (127 a 324); a até 192 em **~40%** | quem chega pela rodovia, no fim dela, vê o rasgo em 4 de 10 quedas; nas outras, depois de umas dezenas de blocos |
| **do encontro à torre cortada mais perto** | **267** (191 a 378) | o "degrau" no skyline: as torres de 16 a 28 andares cortadas no mesmo plano que desce, visto de dentro da cidade |
| **do encontro ao destroço principal** | **308** (194 a 553); a até 192 em ~10% | o avião em si (as seções, a cauda) aparece a ~192 dele: chega-se andando pelo rasgo |
| **da borda ao destroço principal** | **219** (167 a 294); a até 192 em ~20% | — |
| **o caminho inteiro** | ~630 blocos (de 561 a 744): ~490 no voo e ~146 no deslize | o rasgo atravessa mais da metade da cidade (de 760 a 1.040 de lado a lado) |

**A leitura:** a queda não se vê de longe no ermo (nenhuma estrutura do jogo se vê a mais de ~192 blocos), mas se acha **dentro da cidade
sem procurar**: quem entra numa metrópole com a queda vê o rasgo em 4 a 7 de cada 10 chegadas e chega no avião seguindo o corte. O que
ajuda: o rasgo pelo lado do centro (as torres cortadas são o que se vê de mais longe dentro da cidade), e o destroço principal num
cruzamento de avenidas (o lugar por onde o jogador anda).

**A trilha de peças antes da cidade** (proposta, para o dono decidir): de 2 a 5 peças miúdas (um motor, um painel, um flap) na linha do voo,
de 200 a 1.500 blocos antes da borda, a "pista" que leva o jogador do ermo até a cidade. Custa caro: fora do círculo o chão é o cru (as
medidas do chão, como no ermo) e cada peça entra na tabela do longe de quê (rodovias, ruínas, quedas, aeroporto). Recomendação: **não
agora**; voltar a ela se, nas fotos, a queda parecer escondida.

---

## 7. As ferramentas de teste (proposta)

Numa classe nova do devilsden_dev (como a IrNaQueda), registrada debaixo do `/dd metropole` de hoje (F13):

- **`/dd metropole quedas RAIO NOME [caminho]`**: as metrópoles com a queda SORTEADAS a até RAIO blocos (até 64.000), sem visitar e sem
  gerar nada: só o sorteio pela semente (milissegundos). Com "caminho", faz a planta de cada sorteada e o caminho (a planta custa ~5,4 s no
  jogo: numa caixa de 64.000, ~10 sorteadas, ~1 min). Em `saida/NOME/quedas_nas_metropoles.json`: as metrópoles da caixa, as sorteadas (o
  dado de cada uma), as achadas, as sem lugar e os motivos (borda, rotatória, voo baixo na praça, estação do metrô), e de cada achada o
  resumo da seção 4.
- **`/dd metropole queda contar RAIO NOME`**: as quedas das metrópoles a até RAIO, pela conta, em `saida/NOME/queda_na_metropole.json`:
  por cidade, o centro, o raio, o metrô e o aeroporto; o porte, o jeito, o rumo, a descida, D, T, E, a meia largura, o voo e o deslize; os
  prédios tocados por tipo e por classe (os andares cortados de cada um), as torres, os quarteirões; o mobiliário forçado por tipo; os
  carros tirados e os jogados; o metrô (a linha, a classe, o afundamento, os acessos entulhados); a cena do avião (as seções, as peças, os
  miúdos, as recusas, como a parte das quedas do `/dd aviao contar`); o custo (o tempo do caminho e da cena, e **as medidas do chão cru:
  o esperado é 0**). Nos chunks carregados, o **"no_mundo"**: as colunas do corredor cujo topo difere da conta (o esperado: 0), como o
  "chao_no_mundo" das quedas do ermo.
- **`/dd metropole queda ir CENA INDICE VISTA DIST ALT`**: a câmera na INDICE-ésima queda mais perto (a até 20.000 e, sem achar, 64.000),
  a DIST da referência da CENA, ALT acima do chão dela, olhando para ela. CENAs: **principal** (D), **toque** (T), **deslize** (o meio),
  **entrada** (a câmera fora do círculo, no rumo da entrada, olhando a cidade: o skyline cortado), **rodovia** (o encontro mais perto,
  olhando para o rasgo: o que o jogador vê ao chegar), **torre** (a torre cortada mais perto, na altura do corte), **cauda** (se de pé),
  **metro** (o funil, se houver), **rotatoria** (o centro, olhando para o rasgo: a prova de que ficou de pé), **cima** (de cima, abaixo
  das nuvens, Y 192). VISTAs: ao_longo, contra, lado, outro_lado, diagonal e cima, como as outras. O chat diz a cidade, o porte, o jeito,
  o lugar de D "em (x, z)" e os prédios tocados.
- O **`/dd aviao contar`** ganha a parte "quedas_nas_metropoles" (o avião: as seções, as peças, os miúdos, as recusas, as saídas).
- **Uma chave só para o mundo de teste** (proposta, com cuidado): `-Ddevilsden.quedaEmTodaMetropole=true` faria toda metrópole ter a
  queda, para fotografar muitas variantes perto da origem sem andar 19 km. O risco: um mundo gerado com ela é outro mundo; nunca no pack.
  Se o dono preferir, as fotos ficam só nas sorteadas de verdade.

**O roteiro das fotos** (proposta): `mods/dev/roteiros/m4a2h-metropole.txt`, num **mundo NOVO** (as quedas só nascem em chunk novo; o
teste_m4w, a semente 20261003), a distância de visão 16, o tempo parado ao meio-dia, sem tempestade (como o m4a2-fg):
1. a medida primeiro, sem visitar: `/dd metropole quedas 64000 m4a2h_quedas` (o número de sorteadas na caixa é **exato**: um teste
   refaz o sorteio pela semente do jogo, como o `aCaixaDoRoteiroPelaSementeDoJogo` das quedas do ermo; outro número é a trava de
   coerência);
2. a queda mais perto da origem (numa caixa de 32.000, ~2,5 sorteadas na média e ~8% de chance de nenhuma: por isso a busca vai a 64.000):
   a entrada de fora (DIST 250, ALT 60), a rodovia (no encontro), a torre cortada, de cima (o rasgo inteiro), o toque, o deslize ao longo,
   o destroço principal de 3/4, a cauda, o metrô (se houver), a rotatória de pé olhando o rasgo;
3. a contagem pequena no lugar: `/dd metropole queda contar 1500 m4a2h_aqui` (o "no_mundo" com os chunks carregados).

O que olhar nas fotos: o corte em linha, não em bolas; nada pendurado nem flutuando; nenhum carro inteiro, semáforo de pé nem placa
inteira dentro do corredor; a rotatória de pé; a escada do metrô entulhada no corredor; nenhuma marca da queda fora do círculo.

---

## 8. Os testes (proposta)

**Nas Ruínas** (a planta), com os mundos do FerroviasTest e o `RelevoDeMentira`:
1. **Uma em vinte:** nos 5 mundos (609 metrópoles), a fração das sorteadas a até 3 desvios de 5% (σ ≈ 0,9 ponto: de 2,4% a 7,6%); a
   prova, a chance de 10%, reprova.
2. **A caixa do roteiro pela semente do jogo:** a lista exata das metrópoles com a queda na caixa do roteiro (o sal dos povoados refeito
   da semente, como as quedas do ermo fazem com o dos vulcões).
3. **Toda sorteada acha caminho:** nas metrópoles dos mundos de teste, todas (medido: 351 de 351 com 48 tentativas), com os motivos.
4. **Longe de quê:** o deslize até o raio − 24 − a meia largura; fora do quadrado da praça mais 4; a faixa do voo sobre a praça a 25 ou
   mais; a 12 ou mais de toda caixa de estação; nenhuma coluna da queda fora do círculo (e, como as quedas do ermo, a prova de cada
   uma: a regra desligada reprova).
5. **A mesma cidade, a mesma queda:** a planta refeita noutra instância, com as cidades pedidas noutra ordem, igual; e **a ordem dos
   chunks**: as colunas do corredor (o sulco, a marca) e os prédios tocados iguais com os chunks embaralhados (como os 885 chunks das
   quedas do ermo).
6. **Nada solto:** os prédios tocados desenhados com as explosões (ou a faixa) da queda: nenhuma peça solta (o ArquitetoTest, 400 prédios).
7. **Nada de pé no corredor:** nenhum semáforo, abrigo, placa, poste de luz ou faixa de pedestre inteiros na faixa do deslize; o acesso
   do metrô no corredor entulhado; as reservas da Sinalizacao cobrindo o corredor.
8. **O metrô** (se o dono quiser o afundamento): o funil só em cima de uma linha rasa, fora das caixas das estações, longe da rotatória
   (`encostaNaRoda`), nunca furando a funda; o vagão do metrô nunca dentro do entulho.
9. **A variedade** ([[nada-com-cara-de-padrao]]): em 500 quedas, os lugares de D, os portes, os jeitos, o rumo em relação à grade e o
   lado do centro dentro das chances; nenhum detalhe em todas (a cauda de pé, o afundamento, o hospital tocado).
10. **Os tetos do chão:** o corte e o aterro de cada coluna da queda até 3 (o sulco 2, a cratera 3), fora o funil do metrô; a medida é na
    planta, sem chão cru (dentro do raio − 24 não há o que medir: o teste confere que a conta não pediu nenhuma medida).
11. **O custo:** o caminho em até 50 ms por cidade (medido: 1,2 ms na mediana, 19,6 no máximo); a cena do avião como a das quedas do ermo.

**No mod Carros** (a cena), como o QuedasTest: o contrato (um dono por célula, o bloco do meio, nenhuma listra, nada encostado a menos de
0,3, nada flutuando: a até 0,03 do chão da conta, que aqui é a rua, a calçada, o piso do lote e o desenho já estragado), nenhuma célula
dentro de um bloco de prédio de pé, nenhum carro de antes no corredor (a Frota, as Vagas, a NaFrente, a NaCalcada, o NoPoste), a ordem dos
chunks e o custo.

**A contagem do jogo contra a conta:** o número de sorteadas da caixa é exato (a trava); os prédios tocados, os semáforos e os carros
dependem só da planta: o jogo tem de dar o mesmo que a conta.

---

## 9. O custo por cidade

| o quê | quanto | fonte |
|---|---|---|
| a planta da metrópole (já paga hoje, na primeira vez que se chega perto) | ~5,4 s no jogo; na conta, 61 ms na mediana (o chão de mentira não custa) | doc 08, "As metrópoles", Medido; `caminho_final.txt` |
| o sorteio | um hash por cidade | — |
| o caminho (as tentativas, os prédios, as ruas, a sinalização, o metrô) | **1,2 ms** na mediana, 1,6 no p90, 19,6 no máximo | `caminho_final.txt` |
| o chão cru | **0 medidas** dentro do raio − 24 (F7); a queda do ermo pede ~565 na conferência e ~1.270 no chão (~3,6 s no jogo) | doc 12, "Medido", a junção |
| os prédios tocados | ~34 dos ~754 de cada cidade; o desenho deles já é feito de qualquer jeito, e cada explosão da queda que alcança um prédio custa uma volta no volume dele (AQ:789-812): a medir no ArquitetoTest | — |
| a cena do avião (mod Carros) | as do ermo custam de 8 a 21 ms por queda na conta (QuedasTest); aqui sem o chão cru, e lendo os desenhos dos ~34 prédios (guardados, RO:500-504; a lista guarda 4.000) | doc 13, "Medido", a junção |
| a contagem sem visitar | o sorteio, milissegundos; com o caminho, ~5,4 s por sorteada | — |

Por mundo de teste: ~6 cidades com a queda, ~6 × (1 ms + a cena) a mais do que hoje, espalhados pela exploração. A queda na cidade é
**mais barata que uma queda do ermo**: o chão já é conhecido.

---

## 10. A ordem (sem ciclo)

- **Nível 2, dentro da planta da metrópole** (o passo novo, no fim do `PlantaDaMetropole.de`, depois das explosões da cidade, PM:267-273):
  o sorteio, o caminho, o corredor, as explosões (ou a faixa) da queda, o estado forçado dos prédios tocados, o estado dos acessos do
  metrô e, se o dono quiser, o afundamento. Lê só a planta (as ruas, os prédios, o metrô, a rotatória, as reservas) e a ficha da cidade;
  **nunca** os aeroportos, as quedas do ermo nem o mod Carros.
- **A Sinalizacao** (feita depois da planta, RO) lê a planta com a queda: os estados forçados e as reservas do corredor.
- **No chunk** (ES:127-163): a terraplenagem (igual) → as ruas e os postes (o PostesDeLuz já com o corredor) → **a marca da queda** (o
  sulco, os riscos, o queimado: um passo novo, depois das ruas e antes dos prédios, que é onde o estudo da destruição a põe) → a Construcao
  (os prédios já estragados, o entulho) → o Mobiliario (os estados forçados) → o metrô (o funil, se houver) → os ganchos do mod Carros (a
  cena do avião e os carros jogados, os outros carros fora do corredor).
- **Um mod novo?** Daqui, não precisa: a queda muda a cidade (a planta das Ruínas) e põe o avião (o mod Carros), como a QuedasDoMundo e as
  Quedas; e o passo do chunk teria de ser chamado do Estrada.place de qualquer jeito, porque "o Fabric não garante a ordem dos mods"
  (ES:156-160). Um algoritmo novo, em classes novas, nos dois mods de hoje. O estudo técnico decide; o dono pediu "se necessário".

---

## 11. O que o dono julga

1. **Quantas por mundo (a trava, seção 1):** com 1 em 20 são ~6 por mundo de teste, não ~5 (o texto dizia ~98 metrópoles; os testes medem
   ~122). Fica 1 em 20 (~6), ou 1 em 24 (~5)?
2. **Todas iguais ou as maiores mais** (3.2): a chance igual (a opção escolhida) ou de 2% a 8% pelo tamanho (mais quedas nas cidades com
   metrô e torres, o mesmo número por mundo).
3. **Por onde ela passa** (4.3): pelo lado do centro, cortando as torres (recomendado, em 70%), ou com o rumo livre (um rasgo baixo,
   pelas casas e edifícios), e em que mistura.
4. **A rotatória:** de pé, com o avião passando ao lado (recomendado), ou uma cena rara com a queda terminando nela (o monumento derrubado).
5. **O metrô:** só o sulco raso por cima (recomendado, a regra do estudo da destruição) ou o afundamento da queda, o buraco que abre o
   túnel (hoje em ~11% das cidades com metrô; dá para forçar onde houver uma linha rasa).
6. **O tamanho do estrago:** ~34 prédios, 4,5% da cidade, num rasgo de ~630 blocos. Se o dono quiser a cidade inteira "muito destruída",
   duas alavancas: o bairro queimado do estudo da destruição e o estado da cidade mais baixo nas cidades com a queda (hoje de 0,25 a 0,65,
   PM:242).
7. **A trilha de peças antes da cidade** (6): não agora, salvo se as fotos mostrarem a queda escondida.
8. **Os carros:** tirados do corredor e alguns jogados pela cena (recomendado); o carro queimado pede arte nova (o estudo da destruição).
9. **A chave do mundo de teste** (toda metrópole com a queda, só para fotografar): sim ou não.
10. **Os aviões:** os grandes (o largo e o médio, mais o regional e o turbo-hélice), e na cidade com aeroporto o da classe dele.

Ligações: [[queda-na-metropole]] · [[pedido-m4a2-avioes]] · [[nada-com-cara-de-padrao]] · [[../../01-capitulo-1-ambientacao]] ·
`estudo-destruicao.md` (ao lado)
