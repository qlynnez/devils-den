# Levantamento: o terreno e as águas secas (rios, riachos, lagos, mares e oceanos)

**Quem:** o levantador "terreno-e-aguas" da frota da rota nova. **Quando:** 14/11/2026. **Como foi feito:** só leitura (os docs 05, 06, 07,
08, 10 e 18 de `docs/arquitetura/`, o índice das lições, o código de `mods/terra` e `mods/ruinas` e trechos de `mods/carros` e `mods/dev`, o
`lab/gera_terra.py`, a memória e a Minecraft Wiki). Não rodei build nem jogo.

**Como ler:** "(arquivo:linha)" é a fonte. "Conta do agente" é conta minha, com a fórmula e a fonte das entradas. **PROPOSTA** é ideia
minha. **⚑ CONFIRMAR** é pergunta ao dono, sempre com o padrão que eu adotaria.

## 0. Em uma tela

- **O mar seco já existe, raso e sem nome.** O Leito Seco (41,6% do mapa) é o antigo fundo do oceano do jogo, achatado: ~13 blocos
  abaixo da planície (conta do agente). Os rios do jogo continuam no relevo como vales rasos, sem nada que os marque.
- **O caminho mais barato e mais fiel ao pedido** ("onde havia oceano fica o fundo do oceano"): aprofundar o oceano e os rios que o
  próprio relevo do jogo já tem, só com JSON no `lab/gera_terra.py`. A terra firme fica bit a bit igual. As lagoas saem por geometria, no
  molde do vulcão.
- **O estrago nas digitais é zero se houver disciplina.** Os testes não leem o terreno do jogo: usam o `RelevoDeMentira` e os povoados com o
  `proibido` só do vulcão. As águas entram como entrada nova, com o padrão "sem águas" nos testes.
- **O estrago no mundo do jogo é grande e não está medido.** Some todo povoado que cair no mar, toda rodovia e todo trilho que o cruzariam.
  Mudam o greide nos rios largos e a borda das cidades da costa. Toda foto e medida de antes vira história.
- **A ordem:** o esqueleto das águas ANTES da megalópole (~2,3 a 3 frentes). O conteúdo (o porto, os navios, a hidrelétrica) vem depois ou
  junto.

## 1. Como o mundo é gerado hoje

### 1.1 O tipo de mundo e quem escreve o terreno
- O `data/minecraft/worldgen/world_preset/normal.json` sobrescreve o mundo padrão do jogo. Põe o gerador "noise" com o terreno
  `devilsden_terra:ermo` e a fonte de biomas multi_noise com os 5 biomas (gera_terra.py:384-390; doc 06:43-48).
- Todo o JSON de mundo sai do `lab/gera_terra.py`, que lê o JSON do jogo 1.20.1 no jar e o altera. Não se edita à mão (doc 06:35-37).

### 1.2 O roteador de ruído (as funções de densidade)
O `noise_settings/ermo.json` é o overworld do jogo com estas trocas (gera_terra.py:203-231):
- o `sea_level` em −64 (ermo.json:355), o `default_fluid` de ar (ermo.json:6), o `aquifers_enabled` falso (ermo.json:2) e o
  `ore_veins_enabled` falso (ermo.json:354);
- o `depth` e o `sloped_cheese` do jogo trocados pelos nossos (gera_terra.py:213-216);
- a temperatura, a umidade e uma CÓPIA da erosão com a frequência vezes 3 (`FATOR_BIOMAS`, gera_terra.py:68 e 217-222). Essas três só
  escolhem bioma; o relevo usa a erosão do jogo por dentro;
- a temperatura vira 1,5 dentro das regiões dos vulcões (gera_terra.py:225-229);
- a continentalidade (`continents`, ermo.json:24) e a estranheza (`ridges`, ermo.json:255) ficam as do jogo, sem mudança;
- a célula do terreno é de 4 × 8 × 4 blocos (`size_horizontal` 1 e `size_vertical` 2, ermo.json:12-15). A densidade é interpolada nela
  (lição o-canto-da-celula-e-o-teto-da-coluna).

### 1.3 O relevo
- O `density_function/ermo/offset.json` vale −0,45 + 0,40 × (offset do jogo + 0,45), mais a altura do cone do vulcão
  (gera_terra.py:95-103). A `jaggedness` do jogo entra vezes 0,30 (`PICOS`, gera_terra.py:39).
- **A altura de um ponto** (conta do agente): Y ≈ 128 × (1,5 + offset) − 64. Sai do gradiente do `depth.json` (1,5 em Y −64, −1,5 em Y 320)
  e confere com o `OFFSET_POR_BLOCO` = 1/128 (DensidadeVulcao.java:22-23).
- Com os números do próprio gerador (offset −0,45 nas planícies e −0,7 nos fundos de oceano do jogo, gera_terra.py:34-36):
  - a planície fica em Y ≈ 70;
  - o antigo fundo de oceano, achatado a −0,55, fica em Y ≈ 58 (no jogo era Y ≈ 38).
  - O mar antigo virou uma bacia ~13 blocos abaixo da planície: as "bacias rasas" do doc 06:62-63.
- **Medido:** 94% das colunas entre Y 48 e 79 (doc 06:62).

### 1.4 Os 5 biomas (o pedido do dono: 40 / 20 / 20 / 15 / 5, 01-capitulo-1-ambientacao.md:147-154)

| bioma | como é escolhido (gera_terra.py:51-54 e 370-381) | área (33 × 33 km, doc 06:69-73) |
|---|---|---|
| Leito Seco | continentalidade < −0,046 (`LIMITE_LEITO`) | 41,6% |
| Deserto Queimado | temperatura ≥ 0,115 | 20,2% |
| Ermo de Pedra | o resto (frio e seco) | 18,8% |
| Floresta Morta | umidade ≥ 0,041 | 14,3% |
| Terras Vulcânicas | temperatura ≥ 1,2, que só existe dentro da região do vulcão | 5,1% |

### 1.5 O "leito" (o que é)
- **Na Terra, é o bioma Leito Seco:** "o antigo fundo de mar seco" (gera_terra.py:46-47); "antigo fundo de mar, com cascalho [...]; são as
  'praias de cascalho'" (02-roteiro-capitulo-1.md:128). O chão é de lama seca, cascalho e areia (gera_terra.py:181-187), com as ravinas
  5× (o canyon do jogo com a chance 0,05 e mais largo, gera_terra.py:315-318), as crateras a cada 18 chunks, os espinhos a cada 14
  (gera_terra.py:305-306) e os fósseis sem minério. Tem a chuva ácida (doc 07:30) e, nas Ruínas, o asfalto `piso_de_lama`.
- ⚠ **Não confundir.** Nas Ruínas, `Leito` é a classe da seção da rua (doc 08:2427-2429), "o leito da cauda" é o da queda do avião, e
  "LEITO" é o trecho comum do trilho (doc 10:273-275). O nome de qualquer classe nova de rio precisa fugir desses.

### 1.6 O vulcão, o molde de toda geometria do terreno
- Vulcoes.java: quadrados de 4.096 (:19), um vulcão por quadrado, a região de raio ~520 (:21), o cone de 100 blocos (:27) até o raio 300
  (:29).
- A `DensidadeVulcao` tem duas saídas: "regiao" (o bioma) e "altura" (o relevo) (DensidadeVulcao.java:55-60). O sal sai de um ruído
  próprio (SalDosVulcoes).
- "O mesmo número decide o relevo e o bioma [...] e as features" (Vulcoes.java:13-15). As Ruínas e os testes usam a mesma conta. É o molde
  das lagoas da proposta.

### 1.7 A água nunca gerada
- **O que a garante:** o nível do mar em −64, o fluido padrão de ar e nenhum aquífero (gera_terra.py:205-209). Além disso, nenhum bioma tem
  feature de água: `spring_water`, `desert_well` e `disk_*` ficam fora de propósito (gera_terra.py:241-243).
- **A prova:** 0 blocos de água comum em 1.024 × 1.024, contados pelo nome do fluido (doc 06:51-56).
- **A decisão do dono:** "nada de oceano, rio, lago, nascente, reserva subterrânea" (memória agua-nao-gerada).
- **Os únicos "lagos" de hoje** são os líquidos pedidos pelo dono (gera_terra.py:307-314) e os lagos de lava do jogo em todo bioma
  (`lake_lava_underground` e `spring_lava`, gera_terra.py:259-260).
- **Nenhum código nosso lê o nível do mar:** o grep de `getSeaLevel` e `seaLevel` em mods/*/src/main deu vazio em 14/11/2026.

### 1.8 O que aconteceu com os rios e os oceanos do jogo
- **Oceanos:** viraram o Leito Seco raso (1.3). Os biomas de oceano do jogo não existem (a fonte tem só os 5): não há coral vivo nem
  estrutura de oceano do jogo. O mundo comum tinha 51% de oceano numa amostra de 512 × 512 (doc 05:1572-1578), pequena demais para valer
  como fração do mapa.
- **Rios:** no jogo, o rio nasce onde os "picos e vales" (PV = 1 − |3·|estranheza| − 2|) estão em "vales" (PV de −1 a −0,85). O terreno
  desce o bastante "onde a continentalidade é baixa ou a erosão é alta" (Minecraft Wiki,
  https://minecraft.wiki/w/World_generation). A faixa de vale é |estranheza| ≤ ~0,05 (conta do agente pela fórmula).
  - No Devils Den, o vale continua no relevo, porque o offset do jogo foi só achatado a 40%. Mas fica raso, e nada o marca.
  - **Não achei medida da fundura nem da largura desses vales nos docs.** Fica para o T0 (seção 5).
- **Lagos:** os lagos de água do jogo não estão nos nossos biomas.
- **As faixas de continentalidade do jogo** (Minecraft Wiki, a mesma página): oceano profundo de −1,05 a −0,455; oceano de −0,455 a −0,19;
  costa de −0,19 a −0,11; interior próximo de −0,11 a 0,03.
  - O `LIMITE_LEITO` (−0,046) cai no interior próximo. O Leito Seco de hoje é o oceano, a costa e um pouco da terra.

## 2. O que seria preciso para os leitos secos

**O princípio:** sem uma gota d'água, o nível do mar, o fluido padrão e os aquíferos ficam como estão. Os leitos são só RELEVO e CHÃO.
Nunca se usa a feature `lake` do jogo com água.

### 2.1 Mares e oceanos (a plataforma, o talude, o fundo, as fossas)

**PROPOSTA:** aprofundar o oceano que o relevo do jogo já tem, pela continentalidade.
- **Como:** um termo novo D(c), somado POR FORA no `offset.json`. D(c) é uma spline (o tipo `minecraft:spline`) sobre a
  `minecraft:overworld/continents` e vale 0,0 exato na terra firme.
- **O porquê de somar por fora:** antigo + 0,0 = antigo, então a terra firme fica bit a bit igual. Nenhum povoado, rodovia ou sítio em terra
  muda de altura; só a célula de 4 × 8 × 4 que encosta na costa sente.
- **O perfil (números a calibrar pelas fotos; 128 blocos por unidade de offset):**

| continentalidade do jogo | o que vira | quanto desce, além do achatado de hoje |
|---|---|---|
| acima de −0,11 | a terra firme | 0 (igual) |
| −0,19 a −0,11 (a costa) | a beira: o leito raso e as praias de cascalho de hoje | 0 a −2 |
| −0,30 a −0,19 | a plataforma | −2 a −8 |
| −0,36 a −0,30 | o talude | −8 a −30 |
| −1,05 a −0,36 | o fundo, com o relevo do jogo por cima; as fossas abaixo de −0,6 | −30 a −35; as fossas, mais 15 a 25 |
| abaixo de −1,05 (os "mushroom fields" do jogo) | as ilhas do oceano seco (PROPOSTA ⚑) | volta a 0 |

- **As fossas** (PROPOSTA): um termo a mais, só no fundo. É um ruído em crista (1 − |ruído|) cortado alto, que abre valas compridas. Sai
  só com JSON.
- **O resultado:** o fundo em Y ≈ 20 a 32 e a costa em Y ≈ 60 a 68: ~30 a 45 blocos de queda (conta do agente pela fórmula de 1.3). A
  `pesquisa-aguas-e-portos.md` desta frota propõe 70 a 80 blocos, até Y −17, a partir de um nível do mar em Y 63 que não existe no código
  daqui. Fundo abaixo de Y ~0 corta mais cavernas e lagos de lava do jogo (gera_terra.py:259-260). ⚑ O dono escolhe pelas fotos.
- **Os limites técnicos:**
  - o talude não fica parede, porque a célula é de 4 × 8;
  - a largura do talude em blocos depende de quão rápido a continentalidade muda no mapa, e **isso não está medido**.
- **O chão: duas opções.**
  - **(a) PROPOSTA recomendada:** um bioma novo, o Fundo do Oceano (id `fundo_do_oceano`), escolhido pela continentalidade abaixo de
    ~−0,30 e recortado de DENTRO da faixa do Leito Seco. A soma dos dois fica em ~41,6%.
    - Ganha o nome (o F3, os trailers: "FUNDO DO OCEANO · N%"), o `/dd ir_bioma` para as fotos e uma neblina e um céu próprios (a
      "maresia" cinza-azulada, PROPOSTA). Os eventos entram pela tag, sem código (doc 07:162).
    - Custa a lista do doc 06:257-258: a `fonte_de_biomas`, o `calibrar`, o `analisa_biomas.py`, a regra de superfície e o `Cores.java`.
      Custa também as tags das Ruínas (`tem_estradas` e uma `piso_*`, doc 08:2505-2506) e as 7 da Atmosfera (doc 07:28-36).
    - ⚑ CONFIRMAR: o fundo conta dentro dos 40% do Leito Seco? Padrão: sim.
  - **(b) Sem bioma novo:** a paleta pela altura (a condição `y_above` da regra de superfície, dentro do Leito Seco). É mais barata e não
    toca a proporção, mas perde o nome e o limite exato.
- **A paleta (PROPOSTA; quase tudo bloco que o jogo já tem):** areia, cascalho e o "sedimento" de lama seca no fundo; a crosta de sal (a
  calcita do jogo, ou um bloco novo `crosta_de_sal` com textura por código); os recifes mortos na plataforma (os blocos de coral MORTO do
  jogo, cinzentos, que existem sem água); o bloco de alga seca; a rocha exposta no talude, pela condição `steep`; as ravinas, os espinhos
  e os fósseis do Leito também no fundo (os cânions submarinos, a ossada de baleia).

### 2.2 Rios e riachos (o canal, as margens, a várzea)

**PROPOSTA:** onde havia rio fica o leito do rio. É um segundo termo no offset, R = spline nos picos e vales
(`minecraft:overworld/ridges_folded`) vezes uma máscara.
- **A máscara:** um ruído novo e lento (`devilsden_terra:rios`) decide a fundura de cada trecho. Assim o rio fica fundo, raso ou some e
  volta ("nada com cara de padrão").
- **O perfil, vezes a máscara (0 a 1):**

| picos e vales | o que vira | quanto desce, com a máscara em 1 |
|---|---|---|
| acima de −0,75 | nada | 0 |
| −0,85 a −0,75 | a várzea | −1 a −3 |
| −0,93 a −0,85 | as margens | −3 a −10 |
| abaixo de −0,93 | o canal, de fundo chato | −8 a −12 |

- **O riacho** é o mesmo traço onde a máscara é baixa: de 2 a 4 blocos de fundo, mais estreito.
- **Onde não entra:** zero no mar, onde o termo do oceano já cava; zero nas regiões dos vulcões (multiplicado por 1 − regiao).
- **A largura** sai do próprio ruído do jogo. **Não está medida**: o T0 mede no CSV do clima.
- **O chão do leito:**
  - v1 sem bioma novo: o leito do deserto é areia; o do ermo, cascalho e pedra; o da floresta, terra grossa. A proporção do dono e o
    "não trocar de bioma a cada 15 s" (doc 06:103-122) ficam intactos;
  - v2 (PROPOSTA): uma feature que pinta o fundo (os seixos, a lama rachada) só no próprio chunk (lição
    a-feature-do-vizinho-escreve-no-chao-de-antes).
- **Limite:** riacho mais fino que 4 blocos não sai pela densidade. Se o dono quiser o fio de 2 blocos, é um carver, invisível ao chão cru
  (o risco está em 3.1).

### 2.3 Lagos (as bacias)

O jogo não tem lago grande. **PROPOSTA:** lagoas secas por geometria, no molde do vulcão.
- **A conta pura:** quadrados de ~3.072 blocos, uma lagoa em 40% deles. Dá uma a cada ~24 km² (conta do agente: 3.072² ÷ 0,4).
- **A forma:** o contorno ondulado, de raio 60 a 260, e o fundo de 6 a 15 blocos com a borda suave.
- **No terreno:** uma função de densidade Java com a "altura" negativa, somada ao offset, e a "regiao" para o bioma, se o dono quiser o
  salar. Para isso serve o truque da lição bioma-por-geometria-pela-temperatura, mas pela umidade, porque a temperatura já é do vulcão.
- **Onde não cai:** nunca numa região vulcânica nem no mar.
- **O chão:** a lama seca rachada e a crosta de sal no meio. O Aral e o Uyuni são referência de clima, não de marca.
- As represas das hidrelétricas são lagos com dono (4.3).

### 2.4 O que muda nos biomas e no clima
- **Com o bioma Fundo do Oceano:** ⚑ CONFIRMAR se a chuva ácida, hoje no Leito Seco e na Floresta (doc 07:30 e 53-62), cai também no
  fundo (padrão: sim, é o mesmo leito). O vento, as cinzas e a neblina da manhã entram pela tag (PROPOSTA). A "tempestade de sal"
  (PROPOSTA) é a de poeira reaproveitada pela tag; a cor branca pede código no Ceu.
- **Rios e lagoas sem bioma novo:** o clima é o do bioma em volta, e nada muda.
- **A prova das 0 águas:** o `/dd mapa` (o campo `fluidos` do contagem.json) num mundo novo (doc 06:54-56 e 238-240).
- **O vulcão no mar:** o quadrado de 4.096 não olha o terreno. O cone sobe do fundo e vira ilha vulcânica (PROPOSTA: deixar).
- **O nascer do jogador** continua em terra e fora dos rios: o `spawn_target` pede a continentalidade de −0,11 a 1 e |estranheza| > 0,16
  (ermo.json:356).

## 3. O impacto

### 3.1 Quem lê o chão
- A única porta do terreno para as Ruínas é o chão cru do gerador: `getBaseHeight` − 1 (Rodovias.java:251-255). Dela saem o greide, as
  plantas e os sítios.
- **Leem o chão cru (o grep de `chaoEm(` em 14/11/2026):** 33 classes do jogo (23 das Ruínas, 6 do Carros, 4 da Decoração) e 9 do `dev`.
- **Com as águas pela densidade (a proposta),** todos veem o mar, o rio e a lagoa, e o mundo fica coerente.
- **Com as águas por carver, nenhum vê,** e sobra coisa no ar. Exemplo: o carro que caiu no barranco decide pelo chão cru se ali há
  barranco ou ponte (Frota.java:1010-1027). Com um rio cavado por baixo, a Estrada faz a ponte e o carro fica flutuando ao lado dela.

### 3.2 As Ruínas (o que muda no jogo)
- **Povoados:** nada nasce onde o `proibido` diz (Povoados.java:127 e 160), e hoje ele é só o vulcão (SalDosPovoados.java:23-28). O mar
  entra aí; sem isso, a cidade nasce no fundo do mar, aplainada na altura dela (doc 08:437-441).
  - Os povoados não olham o bioma (o sorteio, Povoados.java:150-163): a fração dos que somem é a da área abaixo do limite do mar. Será
    menos que 44%, a fatia do Leito fora dos vulcões (conta do agente: 41,6 ÷ 94,9), porque a beira fica em terra. O número sai do T0.
  - A megalópole do `levantamento-povoados-e-escala.md` lê só o `proibido`: com o mar lá dentro, ela já nasce sabendo.
- **Rodovias:** a que cruzaria o `proibido` some; o teste é a cada 8 blocos (Povoados.java:302-318). ⚠ As duas vizinhas são escolhidas
  pela distância ANTES desse teste (Povoados.java:251-256): a vila da costa com as duas vizinhas do outro lado do mar fica SEM estrada. Na
  conta de 04/10/2026, 723 de 723 povoados tinham estrada (doc 08:1865).
- **O greide:** o chão é medido a cada 16, com a mediana de 5 (Greide.java:59-61), e o vale de até 32 blocos some e vira ponte
  (doc 08:79-80). No rio estreito, o greide quase não muda, e a Estrada faz a ponte sozinha onde o vão passa de 4 (Estrada.java:83), com um
  pilar a cada 16 (Estrada.java:85). No rio largo e no talude, a rodovia desce até 1 em 3 (Greide.java:64).
- **A ferrovia:** o perfil filtra o vale (a mediana de 7 a cada 32 blocos, doc 10:262-263); vira VIADUTO acima de 10 de aterro e TÚNEL
  acima de 16 de corte (doc 10:273-275), e PONTILHÃO no vão de verdade acima de 10 (doc 10:1271-1274). Ela contorna o vulcão a 640 blocos
  por obstáculos redondos (Ferrovias.java:165). O mar não é redondo: a ligação que o cruzaria some, como a rodovia, ou o mar vira círculos
  de obstáculo (PROPOSTA).
- **As cidades:** a metrópole aplaina tudo e aterra o rio dentro dela; a vila segue o chão das esquinas, até 1 em 3, e a rua desce no
  leito quando uma esquina cai no canal; os lotes ficam sobre a fundação (doc 08:566-567).
- **Os sítios:** 22 classes das Ruínas olham o vulcão como obstáculo ou lugar (o grep de `naRegiao`, `Ferrovias.Vulcoes` e `vulcoes`,
  14/11/2026): o aeroporto, a pista de terra, as quedas, as bases, os presídios, a indústria, os aterros, as subestações, a mineradora, a
  cerca e a rede da rodovia, o lixão da 4R e a ferrovia. É a lista de quem precisa do mar também, nem todos: a queda de avião no fundo
  seco é coerente e fica (PROPOSTA). O aeroporto aplaina num nível só, e o desvio do chão cru até ele já chegou a 67 blocos
  (RelevoDeMentira.java:7-10).
- **O terreno reservado:** a cratera e o espinho do Leito passam ao chunk vizinho. Quem constrói lá reserva o chão pela conta, e hoje são 9
  reservas (DevilsDenRuinas.java:86-102). O porto, a hidrelétrica e tudo o que for novo na costa entram nessa lista.
- **As tags:** a feature das Ruínas só roda nos biomas da `tem_estradas` (DevilsDenRuinas.java:77-78). Sem o Fundo do Oceano na tag, o
  chunk que for todo dele fica sem a ponte, o cais e a queda.

### 3.3 O Carros e a Decoração
- Nenhum dos dois lê o mapa de alturas do mundo. Leem o greide e o chão cru: são 6 classes do Carros e 4 da Decoração. Com a densidade,
  ficam coerentes.
- Os navios e os contêineres no fundo (conteúdo de outro levantador) apoiam no chão cru do fundo, que a densidade já dá certo.

### 3.4 As digitais, o medidor e os mundos de teste
- **Os testes não leem o terreno do jogo.** Usam o `RelevoDeMentira`, um ruído calibrado pelo jogo (RelevoDeMentira.java:5-14), e os
  povoados com o `proibido` só do vulcão (HashDeAntes.java:160-161); o medidor também (VariedadeTest.java:82). Só o `salDoJogo` lê o
  ermo.json, e só para o `legacy_random_source` (QuedasDoMundoTest; SementeDoJogo.java:5-16). Um ruído novo, de nome próprio, não muda o
  sal do vulcão.
- **Logo, nenhuma digital muda pela mudança do terreno** (hoje 228 classes, 1.269 casos e 0 falhas: doc 05:872, 14/11/2026), SE o mar e
  o rio entrarem como entrada nova, com o padrão "sem águas" nos testes. O molde é o `SEM_VULCOES` (Ferrovias.java:276) e as regras de
  antes `semParte3` e `semComercio`. **Nunca mexer no `RelevoDeMentira` nem no `HashDeAntes`.** Um conserto no caminho comum (re-escolher
  as vizinhas da vila da costa para todos, por exemplo) muda todas as digitais.
- **O preço:** os testes deixam de ver o jogo nas águas (as lições a-conta-nao-e-o-mundo e o-chao-de-mentira-se-calibra-pelo-jogo). O que
  DEPENDE das águas (o porto, a hidrelétrica, o mar nos povoados) pede teste com o mar de verdade. Dá para refazer a continentalidade e a
  estranheza do jogo no teste, como o `salDoJogo` já refaz o ruído do vulcão pelo `PerlinNoise` do jogo, sem o Bootstrap. PROPOSTA: o
  `gera_terra.py`, que já lê o jar, escreve os parâmetros desses ruídos num arquivo que os testes leem.
- **Os mundos de teste:** todos ficam velhos (a lição foto-de-mudanca-so-em-mundo-novo).
  - Mais grave: as origens fixas dos roteiros podem cair no mar e sumir. A principal é a metrópole das rodadas, em (−2720, −4573), na
    semente 20261003 (doc 05:146-174). Conferir num teste, ANTES, com a continentalidade refeita.
- **As medidas do jogo nos docs viram história e precisam ser refeitas:** 12 metrópoles, 164 vilas e 381,7 km de rodovia em 32 × 32 km; 1,2
  metrópole por 100 km² (doc 08:1876-1877).

### 3.5 O tempo de geração e a memória do build
- **A densidade:** as splines leem funções que o offset do jogo já calcula (a continentalidade, os picos e vales): custo perto de zero. A
  máscara dos rios soma um ruído 2D por quarto de chunk, guardado. A lagoa é uma conta de quadrado por coluna, como o vulcão. O chão cru
  custa ~2,1 ms por medida (doc 08:1879) e não muda de ordem.
- **Os planejadores:** amostrar o clima custa no máximo ~15 µs (262 mil pontos em ~4 s, doc 05:74). A rodovia de 4 km testada a cada 8
  blocos (500 pontos) custa ~7,5 ms, uma vez, guardada no cache de trechos (Povoados.java:302-318); o anel da cidade costeira (~100 pontos),
  ~1,5 ms. Para comparar: a primeira chegada perto de uma metrópole já para o servidor 5,4 s (doc 08:1948). No jogo, a continentalidade
  do terreno é guardada por quarto (o `flat_cache` amostra nos múltiplos de 4): amostrar ali (a conferir no `NoiseChunk`, com o
  `lab/fonte_mc.py`).
- **A memória:** o executor de testes das Ruínas tem 2.560 MB (ruinas/build.gradle:31); o do Carros, 6.144 MB, com um processo novo a cada
  40 classes (carros/build.gradle:45-46). Os testes com o ruído refeito são leves; um mundo de 98 × 98 km com águas, como o do medidor, não:
  evitar.

### 3.6 O tamanho do estrago, com franqueza
- **No código:** pequeno na Terra (JSON e uma ou duas classes); médio nas Ruínas (o `proibido`, as ligações, a ferrovia, os 22 sítios
  conferidos um a um, as reservas, o porto); pequeno na Atmosfera, no `dev` e no `lab`.
- **Nas digitais:** zero, com a disciplina do "sem águas".
- **No mundo do jogo:** grande, e a fração não está medida. Some todo povoado do mar, com as rodovias e os trilhos que o cruzavam; algumas
  vilas da costa ficam sem estrada; mudam a borda das cidades da costa e o greide nos rios largos; toda foto e medida de antes vira
  história.

### 3.7 Antes ou depois da megalópole?
- **ANTES, o esqueleto:** o relevo das águas e o `proibido` nos planejadores. **Depois ou junto, o conteúdo:** o porto, os navios, a
  hidrelétrica.
- **O porquê:** tudo o que vem é posto por um planejador que precisa saber do mar (a megalópole, uma a cada 100 km², o parque, o cemitério,
  a usina, a eólica). Feito antes, cada um nasce sabendo. Feito depois, cada um é relocado, e a megalópole das fotos pode cair no mar,
  ficar na costa (o porto muda a planta) ou ganhar um rio. Refazer depois custa as fotos, as medidas e os roteiros de muitas frentes;
  fazer antes custa ~2,3 a 3 frentes de atraso na megalópole.
- **Se o dono não aceitar o atraso (PROPOSTA de mínimo):** antes, só a máscara do mar (a conta pura e o `proibido`), e o relevo depois; e a
  megalópole das fotos escolhida longe do mar, com a continentalidade bem acima do limite, conferida no teste.

## 4. As cidades portuárias e as hidrelétricas

### 4.1 Como a cidade sabe que está na beira
- **PROPOSTA:** é costeira a cidade com o centro em terra e o mar (continentalidade abaixo do limite) a até raio + 300 de algum lado.
  - O teste: 32 rumos em 4 distâncias, no canto do quarto (3.5).
  - O lado do mar é o rumo que acha o mar mais perto.
- **No jogo:** a continentalidade vem pelo roteador do `RandomState`; o `Rodovias` já tem o amostrador do clima (Rodovias.java:243-253).
- **Nos testes:** a mesma conta, refeita (3.4).

### 4.2 Onde fica o porto
- **PROPOSTA:** um terminal portuário FORA do círculo, do lado do mar. O molde é o terminal de carga da ferrovia: fora da cidade, com a
  planta e o chão próprios e a rua da cidade até ele (doc 08:441-445; doc 10, "O terminal de carga").
  - O pátio de contêineres fica na altura da cidade.
  - O cais é uma parede de concreto vertical descendo até o fundo, com a marca d'água do nível antigo pintada nela (PROPOSTA).
  - O canal dragado na frente: o porto cava a própria bacia, de ~12 a 15 blocos, como um porto de verdade draga. Assim ele não depende de
    o talude natural ser íngreme ali.
  - Os navios ficam no fundo, encostados e tombados no cais (conteúdo de outro levantador).
- **O que se reaproveita:** o bloco `conteiner` e as pilhas do terminal (doc 08:573-576); a reach stacker e a empilhadeira
  (docs/design/estudos/decoracao3/inventario.md:577); os galpões; a carreta de contêiner da 4C; o trilho do pátio. PROPOSTA: na cidade
  costeira, o terminal da ferrovia vai para o porto, como em Santos.
- **O terreno:** o porto reserva o chão (`TerrenoReservado`) e precisa da tag `tem_estradas` no fundo do oceano.

### 4.3 As hidrelétricas
- **Precisam de um vale de rio seco com margens altas.** O Devils Den é plano (94% das colunas entre Y 48 e 79), e o canal de 8 a 12 blocos
  da proposta dá uma barragem modesta.
  - PROPOSTA: a fundura do rio cresce onde o chão em volta é alto (a garganta no ermo e nas serras), e o sítio procura o trecho mais fundo.
    O `levantamento-sitios-fora-e-energia.md` pede vales de 20 blocos ou mais, em conta pura: a proposta atende, porque o rio é a
    estranheza do jogo, que o teste refaz.
- **PROPOSTA v1:** o sítio é uma conta pura das Ruínas, que lê o rio e o chão cru; a barragem de concreto (ou de terra) atravessa o vale,
  com o vertedouro seco e a casa de força a jusante; a subestação e a linha de alta tensão reaproveitam os desenhos da energia
  (doc 18:103-137); a represa seca a montante é o próprio vale, com a marca d'água nas margens e na parede.
- **v2, a bacia da represa cavada:** pela densidade, ela criaria um ciclo, porque o sítio lê o chão cru e o chão cru teria a represa do
  sítio. Por isso a bacia vai por um carver, depois do ruído e invisível ao chão cru, com o cuidado de 3.1: nada das Ruínas em volta dela
  pode depender do chão cru sem conferir.
  - PROPOSTA: a torre da igreja da vila afogada saindo do fundo da represa, a imagem das represas brasileiras.

## 5. A proposta técnica, os riscos e o esforço

### 5.1 As frentes, da menor mudança para a maior

Uma frente = um subagente do começo ao fim, de ~25 a 95 M e de 5 a 19 pontos da semanal. Os números são estimativa minha.

| frente | o que faz | esforço |
|---|---|---|
| **T0 — medir e decidir** | sem tocar nos mods: o `/dd biomas` (o CSV traz x, z, t, h, c, e, w: AmostraBiomas.java:56) e o `/dd povoados` num mundo da semente 20261003. Mede a fração da área em cada faixa de continentalidade, a largura dos vales e o gradiente da costa. Um teste refaz a continentalidade e a estranheza do jogo e diz quantos povoados e quais origens de roteiro caem no mar. O dono escolhe os limites pelas fotos do mapa. | ~0,3 frente (2 a 5 pontos); pode ir dentro da T1 |
| **T1 — o relevo das águas (Terra)** | o termo do oceano e as fossas; os rios pela estranheza com a máscara; as lagoas por geometria (a classe pura e a função Java, como o vulcão); o Fundo do Oceano ⚑ e as paletas; as tags das Ruínas e da Atmosfera, as cores, o `analisa_biomas` e o `calibrar`; as fotos num mundo novo e as 0 águas no `/dd mapa` | 1 frente (~45 a 80 M; 9 a 16 pontos) |
| **T2 — os planejadores sabem da água (Ruínas)** | o mar e o miolo das lagoas no `proibido`; a ligação que cruza o mar e a vila da costa sem estrada; a ferrovia; os 22 sítios conferidos um a um; as reservas; o "sem águas" nas provas; os testes novos com o mar refeito; o mapa novo do mundo e os roteiros com as origens novas | 1 frente grande ou 2 médias (~60 a 140 M; 12 a 26 pontos) |
| **T3 — a cidade costeira e o porto (o esqueleto)** | a detecção, o lado do mar, o sítio, o chão, o cais, o canal dragado, a reserva, a rua até a cidade e o pátio reaproveitado (os navios e o mercado de peixe ficam com o conteúdo) | 1 frente (~40 a 80 M; 8 a 16 pontos) |
| **T4 — a hidrelétrica seca** | o sítio no rio, a barragem, o vertedouro, a casa de força, a subestação e a linha reaproveitadas, a marca d'água; junto com o levantador da energia | 1 frente (~40 a 80 M; 8 a 16 pontos) |
| **T5 — opcional** | os riachos finos por carver, o leito pintado, a represa cavada, as ilhas, a tempestade de sal | 0,5 a 1 frente (4 a 10 pontos) |

- **O total do meu escopo:** ~4,5 a 5,5 frentes, de ~43 a 89 pontos.
- **O esqueleto que vem antes da megalópole:** T0 + T1 + T2, de ~2,3 a 3 frentes e ~23 a 47 pontos.
- **O que se reaproveita** (detalhado nas seções 1 a 4): o molde do vulcão, o `lab/gera_terra.py`, o `/dd biomas`, o `/dd mapa`, o
  `/dd povoados` e o `/dd perfil` (doc 05:51-74 e 1103), o `proibido`, o `SEM_VULCOES`, o `salDoJogo`, o `TerrenoReservado`, a ponte
  automática da Estrada, as obras do trilho, o terminal de carga, a energia e os blocos secos do jogo.

### 5.2 Os riscos
1. **A fração do mapa no mar não está medida.** Se for grande, o mundo perde muita cidade; a T0 mede, e o limite sai com o dono.
2. **A vila da costa sem estrada** (Povoados.java:251-256 e 302-318).
3. **As digitais só ficam iguais com o "sem águas".** Um conserto no caminho comum muda as 1.269.
4. **A conta não é o mundo:** o que depende das águas pede o mar refeito no teste.
5. **As origens fixas dos roteiros no mar,** a começar pela metrópole das rodadas (−2720, −4573).
6. **A célula de 4 × 8:** o talude não vira parede, e o rio de menos de 4 blocos não sai pela densidade.
7. **A lava exposta:** o fundo mais fundo corta mais cavernas e lagos de lava do jogo (gera_terra.py:259-260), e a regra do dono para o
   conteúdo novo é "nada de fogo nem de lava". Quanto mais fundo, maior o risco; conferir nas fotos.
8. **O bioma novo fora da `tem_estradas`:** a feature das Ruínas não roda nos chunks dele.
9. **As crateras e os espinhos do Leito voando** sobre a obra nova da costa que não reservar o chão.
10. **A borda da ponte na margem do rio:** a Estrada decide coluna a coluna "aterro até 4, ponte acima" (Estrada.java:83), e na rampa isso
    pode alternar (lição a-obra-nova-nao-acorda-o-limiar-pela-metade). As ravinas de hoje já passam por isso; conferir nas fotos.
11. **A Alpha na CurseForge,** enviada em 30/10/2026 (docs/curseforge/00-curseforge.md:27): quem atualizar um mundo de antes terá a emenda
    entre os chunks velhos, sem mar, e os novos, com o paredão do talude, e cidades velhas em cima do fundo novo. A versão das águas pede
    "mundo novo" no texto.
12. **Rios demais:** os vales do jogo são frequentes; sem a máscara, toda rodovia cruzaria rio a cada poucas centenas de blocos.
13. **A represa pela densidade cria um ciclo** (4.3): ela vai por carver.

### 5.3 Para o dono (⚑ CONFIRMAR, cada uma com o padrão que eu adotaria)
1. O Leito Seco já é o fundo do mar antigo, raso. O fundo do oceano pedido aprofunda a parte funda dele e ganha o nome (um bioma novo dentro
   dos 40% dele)? Padrão: sim.
2. A fundura do fundo: ~30 a 45 blocos (a minha) ou 70 a 80 (a pesquisa de águas)? Padrão: começar com 30 a 45 e julgar pelas fotos.
3. A chuva ácida no fundo do oceano? Padrão: sim.
4. Cidade nenhuma no fundo (padrão: sim). A vila da costa que ficar sem estrada busca outra vizinha? Padrão: sim, só no mundo novo.
5. A rodovia que cruzaria o mar some (padrão) ou vira uma ponte longa e rara, como a Rio–Niterói (PROPOSTA)?
6. Quantos rios e quão fundos; o riacho de 2 blocos, que pede carver, ou o de 4 a 8? Padrão: de 4 a 8, pela densidade.
7. As lagoas secas: uma a cada ~24 km²? O salar com bioma próprio? Padrão: sim e não.
8. As ilhas do oceano seco (as do jogo): deixar? Padrão: sim.
9. O terreno antes da megalópole, com ~2,3 a 3 frentes de atraso? Padrão: sim.
10. A próxima versão na CurseForge pede mundo novo? Padrão: sim, dito no texto da versão.

### 5.4 Divergências achadas (a trava de coerência: não corrigi nada)
- O doc 06:227-228 diz que só a metrópole reserva o terreno ("só a metrópole por enquanto"). O código registra 9 reservas
  (DevilsDenRuinas.java:86-102). O que roda é o código; qual versão vale, o integrador decide.
- O doc 08:2477-2483 diz que o executor de testes das Ruínas tem 1.536 MB. O `ruinas/build.gradle:31` diz 2.560 MB. Usei o do build nas
  contas; qual versão vale, o integrador decide.
- O `docs/design/estudos/decoracao3/inventario.md:760` dá "a usina nuclear (fora pela lore e pela regra do minério)" e "o porto (sem água)"
  como lugares que não existem. O pedido de 14/11/2026 pede os dois, e vale o pedido. Fica para o levantador da energia.
- A `pesquisa-aguas-e-portos.md` alerta que "os biomas de oceano do jogo geram água e corais". Aqui não há bioma de oceano do jogo
  (gera_terra.py:370-381), e os blocos de coral MORTO do jogo existem sem água.
