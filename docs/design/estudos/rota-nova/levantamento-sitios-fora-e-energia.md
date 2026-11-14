# Levantamento: os sítios fora das cidades e a energia (14/11/2026)

O levantador "sitios-fora-e-energia" da frota da rota nova. Só leitura no projeto e na memória. Os caminhos são relativos a
`mods/ruinas/src/main/java/com/devilsden/ruinas/` quando começam por um pacote (`presidio/`, `energia/`...); os docs, a `docs/`.
O que é ideia minha está marcado **PROPOSTA**. Número sem arquivo:linha é conta minha, e diz de onde saiu.

## 0. Em uma tela

- **O molde:** toda estrutura de fora é uma conta pura em níveis; nenhuma de antes lê a de depois. Uma estrutura nova no nível 9
  ou acima não mexe nas digitais de hoje, com duas armadilhas: o `plantasPerto` (a energia o lê) e as listas da cerca e dos postes.
- **O espaço:** o 1 km² cabe em toda célula de 10 km (simulação minha); a usina a 2 km de toda vila não cabe em lugar nenhum.
- **A energia:** ligar as usinas pede uma peça nova, a **derivação**.
- **O que gira:** nada se mexe hoje; a pá girando custa pouco, mas esbarra na regra "animações por último".
- **A ordem:** a megalópole, as rodovias novas e as águas secas mudam a entrada de todos os sítios: elas vêm antes.
- **O esforço:** de 8 a 10 frentes (seção 6).

## 1. O padrão do sítio fora das cidades hoje

### 1.1 A ordem de leitura (quem lê quem)

| nível | estrutura | classe | lê (além dos níveis de baixo) | fonte |
|---|---|---|---|---|
| 0 | povoados, rodovias, ruínas, vulcões | `povoado/Povoados` | o sal e o proibido | 08-cidades-e-estradas.md:48-73 |
| 1 | ferrovia (trilhos, pátios, reservas) | `povoado/Ferrovias` | os povoados | 12-os-aeroportos.md:124-131 |
| 1,5 | pistas de terra | `povoado/Pistas` | os sítios dos aeroportos | 12:680-690 |
| 2 | aeroportos (a planta); quedas de avião H1 e H2 | `PlantaDoAeroporto`, `estrada/QuedasDoMundo` | as pistas | 12:1029-1034 |
| 2,5 | distritos industriais | `industria/Industrias` | as pistas, as quedas, os postos | 15:60-62 |
| 3 | bases e bloqueios militares | `militar/Bases`, `BloqueiosMilitares` | os distritos | 16:340-345 |
| 4 | presídios | `presidio/Presidios` | as bases e os bloqueios | 08:1718-1723 |
| 5 | aterros sanitários | `residuos/AterrosSanitarios` | os presídios | 17:103-104 |
| 6 | subestações e linhas | `energia/*` | os sítios até o 5 | Estrada.java:146-149 |
| 7 | mineradoras | `mineradora/Mineradoras` | o aterro, as subestações, o pé das torres | 20:31-33 |
| 8 | queda do helicóptero | `militar/QuedasDeHelicoptero` | todos os de antes | 16:80-82 |
| (4R) | lixão da vila | `estrada/Lixao4R` | quase todos (os sítios, as subestações, as minas) | 17:175-181 |

O chunk segue a mesma ordem no `Estrada.place` (Estrada.java:129-155): pistas, distritos, bases, presídios, aterro, energia, mina e
helicóptero. Tudo isso vem antes das ruas, dos postes, dos prédios e do mobiliário. Os veículos são do mod Carros, pelo gancho
`Estrada.DEPOIS` (Estrada.java:205-207).

### 1.2 As funções puras (o molde do presídio)

- **Quem tem:** o dado da semente da cidade com o sal próprio, num canal, abaixo da CHANCE (`Presidios.sorteada`,
  Presidios.java:276-278). Uma parte das sorteadas não acha lugar. Por isso a chance se calibra pela fração ACHADA, como a da mina:
  CHANCE 0,72 para dar ~31% (20:19-22).
- **O sítio:** a busca em ordem fixa, as folgas × os 16 rumos, com os sorteios antes (`buscar`, Presidios.java:410-449). Vale o
  primeiro candidato que passa no `motivo()` (Presidios.java:730-841: o proibido, os vulcões, as cidades, o Voronoi, as rodovias,
  os trilhos, as ruínas e cada sítio de antes), depois no chão (`medirChao`, Presidios.java:844-871: H é a mediana; no máximo 40
  candidatos medem) e na rampa do acesso (`suaves`, Presidios.java:455-465).
- **O guardado:** o "get, calcular fora, putIfAbsent", até 512 sítios, com os motivos das recusas contados (Presidios.java:236-309).
- **O registro Sitio:** o núcleo, a frente, os acessos, H e o `alcance()`. As caixas de fora chegam pela `Industrias.Caixas`
  (Industrias.java:185-192); a distância é de retângulo a retângulo (Industrias.java:305-316).
- **A planta:** o núcleo em H, o acesso de 7 de asfalto, o talude de 6 e a mistura (08:1724-1727); a junção na altura do ASFALTO da
  rodovia, com a semente comparada como double (lição a-semente-no-double-perde-os-bits; 08:1704-1717).
- **O chunk:** o chão, a cerca e as obras. Fora do alcance, devolve false sem tocar no mundo. A cratera e o espinho não nascem no
  alcance: o `TerrenoReservado` (DevilsDenRuinas.java:85-102).
- **As provas de sempre** (ex. `industria/IndustriasTest`): `asFolgasNuncaSaoVioladas` (contra os pontos de verdade, com a prova
  que falha), `aOrdemDosPedidosNaoMudaNada`, `oRestoSaiIgualComOuSem...`, `oChaoSoMexeNoAlcanceLongeDasCidades` e
  `osCanaisNaoSeRepetem`.

### 1.3 As distâncias de hoje (da borda do núcleo)

| | folga da borda da cidade | rodovia | outras cidades | ruína | vulcão | acesso máx. | chão (desnível / grade) |
|---|---|---|---|---|---|---|---|
| presídio | 40, 64, 96, 140 | 40 | raio + 100 | raio + 36 | 640 | 300 | 16 / 16 |
| distrito | 60 a 320, ao lado de uma rodovia de saída | 40 | raio + 120 | raio + 30 | 640 | 200 | 20 / 24 |
| base | 150, 230, 330, 450 | 48 | raio + 140 | raio + 36 | 640 | 56 a 260 | 16 / 24 |
| aeroporto | 160 a 560 | 112 | raio + 148 | (as ruínas na cerca não nascem) | 640 | até a 1ª rua | grade 64, H só |
| pista de terra | 40 a 260 | 64 | raio + 100 | raio + 40 | 640 | trilha 260 | 14 |
| aterro / mina | 300 a 720 | 40 | + 250 | raio + 30 | 640 | 400 | 24 / 28 |
| queda H2 (o ermo) | célula própria | 200 | raio + 200 | raio + 60 | 640 | — | o assento |

As fontes de cada linha:
- presídio: Presidios.java:67-115;
- distrito: Industrias.java:87-122;
- base: 16:332-338;
- aeroporto: 12:101-123, 12:149;
- pista de terra: 12:629-636;
- aterro e mina: 17:105-109 e Mineradoras.java:71-119;
- queda H2: 12:923-945.

**O ermo (o molde do "meio do nada"):** a queda H2 usa uma GRADE PRÓPRIA de 8.192 × 8.192, com 41% de chance por célula. Ela tenta
48 lugares dentro da célula, a 800 da borda dela, para que duas células vizinhas nunca se encostem (12:923-927). É o molde certo para
"um a cada N km²".

### 1.4 A densidade por 100 km² hoje

Contas minhas: as contagens dos testes divididas pela área dos mundos de 98 × 98 km.

| estrutura | por 100 km² | de onde |
|---|---|---|
| metrópoles | 1,29 (no jogo: 1,2) | 247 em 2 mundos (15:40-41); 08:1877 |
| vilas / ruínas | ~15 a 16 / ~98 | 12:720; 08:1877 |
| presídios | 0,48 | 93 de 247 metrópoles (08:2129-2130) |
| distritos | 0,43 | 83 (15:40-41) |
| aterros | 0,40 | 77 (17:140) |
| minas | 0,40 | 76 (20:52) |
| bases | 0,18 | 34 (16:330-331) |
| bloqueios militares | 0,84 | 162 (16:395-397) |
| aeroportos | 0,29 | 226 em 8 mundos (12:807) |
| pistas de terra | 0,86 | 165 em 2 mundos (12:748) |
| quedas no ermo (H2) | ~0,59 (1 a cada ~170 km²) | 12:923 |
| queda do helicóptero | ~0,01 | 2 em 2 mundos (16:86) |
| subestações | ~1,07 nas metrópoles e ~7,8 nas vilas | 83% e 52% (18:199) |
| lixões das vilas | ~1,5 | 10% das vilas (17:175) |

## 2. O molde para as estruturas novas

### 2.0 Os ganchos que toda estrutura nova precisa (achados no código)

1. **O passo no `Estrada.place`**, depois do helicóptero (Estrada.java:146-155).
2. **O `TerrenoReservado`** em `DevilsDenRuinas` (DevilsDenRuinas.java:85-102).
3. **A `CercaDaRodovia`.** Ela foge dos sítios um a um (CercaDaRodovia.java:402-408). Sem a estrutura nova na lista, o arame
   farpado atravessa o acesso novo. A mudança da cerca é local e de propósito, e se prova pela regra de antes.
4. **Os postes da rodovia** (`RedeDaRodovia.apagaNoMundo`, RedeDaRodovia.java:231-250). Pôr a estrutura nova ali anda a Frota (sai
   o carro batido do poste apagado: 18:153-156). **PROPOSTA:** a junção do acesso novo foge das estações dos postes (a conta é pura,
   `PostesDeLuz.daEstacao`). Assim a Frota fica igual.
   - Achado de passagem, a conferir: a mineradora não está no `apagaNoMundo` (RedeDaRodovia.java:246-249).
5. **A entrega dos prédios (o ciclo).** O `Rodovias.plantasPerto` (Rodovias.java:872-912) é lido por três classes das Ruínas: a
   `Construcao`, a `CercaDaRodovia:389` e o `SubestacoesDasCidades.livre:339` (o nível 6). Um prédio de nível 9 entregue por ele
   cria o ciclo: energia → parque → energia ("Recursive update"). **PROPOSTA:** um método à parte (`plantasDeForaPerto`), lido só
   pela `Construcao`, pelo Carros e pela decoração. Com ele a decoração mobilia os prédios pelo tipo: reaproveita 100% sem nada novo.
6. **Guardar a conta no `Rodovias.sitioDaVariacao`** (Rodovias.java:359-377), como fazem a energia, a mina e o helicóptero.
7. **Os veículos:** um "NoParque" ou "NaUsina" no Carros, no molde de `NaIndustria`, `NaBase` e `NoPresidio`.
8. **O dev:** o `/dd ... ir/contar`, com a busca célula por célula (lição a-busca-larga-ve-so-o-meio).
9. **O medidor:** a linha "raras a até 512" no `Relatorio` (Relatorio.java:86-97) e o censo do mundo inteiro (lição
   a-caminhada-nao-ve-o-lugar-raro).
10. **O sal e os canais pelo grep do código** (lição o-sal-novo-se-le-no-codigo). Pelo grep de 14/11/2026, os canais 3400 a 3999
    parecem livres nas Ruínas (a conferir no `SaisTest`).

**PROPOSTA geral:** a estrutura nova mede a distância da BORDA da via (`Povoados.Via.borda`), não de um número fixo do eixo. Hoje a
rodovia tem 3,5 de meia pista e 4,5 de borda (Povoados.java:45-47); o overhaul vai alargá-la. Assim ela não quebra quando a rodovia
mudar.

### 2.1 O parque de diversões (~1 km²)

- **Onde:**
  - **PROPOSTA:** no molde do ermo, uma grade própria de 10.000 × 10.000 (100 km²), com a chance e os lugares tentados dentro da
    célula, longe da borda dela;
  - ancorado numa rodovia, como o Hopi Hari na Bandeirantes: o estacionamento fica entre a rodovia e o parque, e o parque atrás.
- **Longe de quê:**
  - o mesmo do presídio (1.3), com folgas de nível 9: a rodovia a 64 ou mais (o estacionamento a 24 ou mais da borda dela);
  - as cidades a raio + 150, as ruínas a raio + 36, os vulcões a 640;
  - o alcance de todos os sítios de 1.1 e as torres da linha.
- **Como se liga:**
  - **PROPOSTA:** a "rodovia de acesso" de 7 de asfalto, como o acesso do presídio, escrita pela própria obra. Ela não entra na
    lista de trechos do `Rodovias`, senão a Frota e o medidor mudam;
  - a junção na altura do asfalto;
  - no acesso longo, o perfil pelo `Greide.altura` de um trecho privado: a conta serve a qualquer `Trecho` (Greide.java:151-157), e
    o acesso do aeroporto já faz assim (12:261-267);
  - os postes e os carros do acesso, pela planta do parque.
- **O tamanho:** o Hopi Hari tem ~760 mil m², e a área do Velho Oeste ~40 mil m² (fontes no fim). "~1 km²" com o estacionamento e o
  acesso fica coerente.
- **O espaço livre (simulação minha, 14/11/2026):**
  - o modelo: só a geometria das regras do `Povoados` (Povoados.java:96-107, 150-231) e dos vulcões (Vulcoes.java:19-25), num mapa
    de 60 × 60 km, medido nos 40 × 40 do meio. Calibra bem (1,31 metrópole, 14,1 vilas e 101 ruínas por 100 km²; o jogo: 1,2, 16 e
    98), mas NÃO tem os sítios de hoje, o desnível nem a curva das rodovias: é um teto otimista;
  - o resultado: um quadrado de 1.000 × 1.000 (64 das rodovias, raio + 100 das cidades, raio + 36 das ruínas, 640 dos vulcões),
    com uma rodovia a até 400, serve em **1,8%** dos centros, e **16 de 16 células de 10 km** têm lugar. As recusas: ruína 38%,
    vulcão 28%, rodovia 20%, cidade 7% e sem acesso 5%;
  - **não suprimir as ruínas** (~1 por km²): o aeroporto suprime as da cerca (Rodovias.java:906), mas isso passa pelo
    `plantasPerto` e anda o `livre` da energia. O parque desvia delas.

### 2.2 O parque aquático ("~300 blocos quadrados")

- **A leitura:** 300 × 300 (90 mil m²). O Wet'n Wild de Itupeva tem de 116 mil a 160 mil m², então essa leitura é a coerente;
  "300 m²" daria 17 × 17. **A CONFIRMAR.** A frequência não foi dita.
- **PROPOSTA:** o mesmo molde do parque (ancorado numa rodovia, perto de uma metrópole: raio + 300 a 1.500), em ~20% das
  metrópoles. Na simulação, 300 × 300 serve em 57% dos centros.
- **Seco:** as piscinas e o rio lento cavados com o lodo seco no fundo (o bloco `lodo_seco` do aterro: 17:123-125). O líquido que o
  corte achar vira rocha, como na mina (20:100-101).

### 2.3 Os cemitérios ("15% das cidades")

- **Na vila (pequeno):**
  - **PROPOSTA (a):** na beira de uma via que sai da vila, no molde da subestação da vila: de frente para a via, o acesso curto do
    portão até o acostamento, sem terraplenagem grande (SubestacoesDasCidades.java:40-50; 18:106-112). Fica de 20 a 120 além da
    borda;
  - **(b) "às vezes perto da igrejinha":** ver 3.1.
- **Na cidade grande (metrópole), na franja:**
  - **PROPOSTA:** no molde do presídio (FOLGAS de 40 a 140, a frente para a cidade, o acesso até 300);
  - o tamanho de 120 a 250 × 100 a 200, com o muro, o portão, o velório e as bancas de flor na frente.
- **Na megalópole:** o mesmo desenho em escala no anel de fora dela (do levantador da megalópole).
- **O que já existe para reaproveitar:**
  - a cruz de beira de estrada (de madeira, de cano, sem tinta, caída, a CAPELINHA com e sem vidro: BlocosDaRua3R.java:91, 138);
  - a banca e a lona da feira (`bloco/BancaDaFeira`, `bloco/LonaDaFeira`: 08:4);
  - o carrinho ambulante (11-o-metro, a 4D).
- **O que não existe:** nenhum cemitério nem túmulo no código (o grep de "cemit|lapide|tumulo|jazigo" acha só o "cemitério de
  motos", NoPatioDaDelegacia.java:26). O inventário da decoração 3 já o listava entre os lugares que não existem
  (docs/design/estudos/decoracao3/inventario.md:757-760).
- **A densidade:** 15% de ~15 vilas mais 15% de 1,29 metrópole dá **~2,4 cemitérios por 100 km²** (conta minha).

### 2.4 A usina nuclear ("bem afastada de qualquer cidade")

- **Onde:**
  - **PROPOSTA:** grade própria (no molde do ermo), rara. **A CONFIRMAR a frequência**; o padrão seria ~1 a cada 1.000 km²;
  - o núcleo de ~500 a 700 × 400 a 500 em H (a grade de 32 ou 64).
- **Longe de quê (simulação minha):**
  - de **toda** vila a raio + 2.000: **0% dos centros, nenhuma célula**;
  - metrópole a raio + 3.000 e vila a raio + 800: 9,1% dos centros, 16 de 16 células;
  - metrópole a raio + 2.000 e vila a raio + 1.000: 8,3%;
  - **PROPOSTA:** "bem afastada" = metrópole a raio + 3.000 e vila a raio + 1.000, mais todos os sítios e as torres.
- **Como se liga:** o acesso longo (até ~1.500) com o perfil do Greide num trecho privado (como em 2.1); o bloqueio no acesso, no
  molde do das bases (sempre, a ~26 da junção: 16:385); a derivação (seção 4).
- **O que reaproveita:** a cerca dupla com a concertina, as guaritas e as torres de vigia da base (16:357-365); o lote SUBESTACAO
  (15:23; 18:113); o escritório, o galpão e os tanques da indústria; as vagas pintadas; a lógica da chaminé partida com o pedaço no
  chão (Desenhos.java:118-126).
- **O que falta:** a cúpula do reator; a torre de resfriamento (a hiperboloide inteira, partida ou caída, com o entulho no chão:
  o `Obra.suporte`); os cascos de combustível e os tambores com o símbolo (símbolos liberados).
- **Atenção:** a indústria tinha posto a usina "fora de propósito: a lore e a regra 'sem minérios'" (15:33-35); agora é pedido
  explícito, e a lore apoia (o reator a plutônio: docs/lore/01-resumo-do-dono.md:20-21). O urânio só como decoração, nunca minério
  no chão.

### 2.5 O parque eólico

- **Onde (PROPOSTA):** um AGLOMERADO, não um retângulo: de 8 a 25 aerogeradores em 2 a 4 fileiras tortas, cada um no seu `livre`
  (como as torres da linha, com o deslize: LinhasDeTransmissao.java:37-38), nos biomas abertos (o ermo de pedra, o deserto). Na
  simulação, um quadrado livre de 1.200 × 1.200 serve em 1,3% dos centros; o aglomerado cabe bem mais fácil.
- **Como se liga:** as estradas de cascalho entre os aerogeradores (o molde da trilha da pista de terra: 12:635), a subestação
  coletora e a derivação.
- **O tamanho:** no Brasil, as torres têm ~150 m e o rotor chega a 158 m (o conjunto até ~240 m). **PROPOSTA:** a 2/3 da escala
  real (5.2).
- **As quebradas:** sem uma pá, sem as pás, a pá deitada no chão, a nacele caída e a torre partida; o queimado é só a fuligem.

### 2.6 A hidrelétrica ("a água secou, mas a estrutura existe")

- **O chão de hoje não tem vale:** o relevo é achatado (94% das colunas entre Y 48 e 79), e os fundos de oceano viraram bacias
  rasas (06-o-chao-do-mundo.md:59-63). As ravinas do leito seco são do carver, sem conta pura.
- **Consequência:** a barragem pede os rios secos do item 5, com alguns vales de 20 blocos ou mais e a geometria dos rios em conta
  pura, para o sítio achar o vale.
  - A alternativa é a obra cavar o próprio vale, o molde da cava da mina. É uma terraplenagem enorme, com cara de artificial.
- **Tamanhos reais (fontes no fim):** Sobradinho tem 41 m de altura e 5.831 m de comprimento; Xingó, 140 × 830 m; Henry Borden,
  32 × 865 m.
- **O que reaproveita:**
  - a casa de força, os condutos e a subestação: a indústria e a energia;
  - o lago seco com o lodo rachado;
  - os barcos encalhados (quando o item 5 os fizer).

## 3. A igrejinha da vila e a franja das cidades

### 3.1 A igreja da vila existe

- **Como é escolhida:** a `IGREJA` é um estabelecimento grande da vila. São escolhidos `1 + raio/45` estabelecimentos
  (PlantaDaVila.java:354); a chance da igreja é 0,8 na regra de antes. Com a vocação, a chance vai de 0,75 a 0,95: a vocação da
  igreja a sorteia primeiro (PlantaDaVila.java:434-443).
- **Onde fica:** pega o quarteirão MAIS PERTO DO CENTRO (PlantaDaVila.java:366-367 e 386-401; 08:396-403). Ela fica no miolo da
  vila, não na periferia.
- **Na metrópole:** está na ordem dela (PlantaDaMetropole.java:700).
- **No ermo:** a igreja solta: 18% dos lugares de ruína têm um estabelecimento sozinho, e a igreja tem o peso 8 de 102 no sorteio
  dele (08:415-419; a soma dos pesos é conta minha).
- **Para o cemitério "às vezes perto da igrejinha":**
  - **PROPOSTA:** o quarteirão que sobrou vizinho ao da igreja. O passo é igual ao da feira: os lotes do quarteirão saem
    (ComercioDaCidade.naVila, PlantaDaVila.java:209-213);
  - o passo entra no fim da planta, como o posto de saúde da 4R (PlantaDaVila.java:231-233), com a chave da regra de antes. Anda
    as digitais da vila só onde ele entra;
  - **A CONFIRMAR:** "igrejinha" é a igreja da vila ou uma capelinha no próprio cemitério?

### 3.2 A franja hoje (o que já disputa a periferia)

- **Na metrópole** (da borda para fora): a subestação (raio + 30 a 320, de 16 a 28 do eixo: 18:106-112); o presídio (+ 40 a 140);
  a pista de terra (+ 40 a 260); o distrito (+ 60 a 320); a base (+ 150 a 450); o aeroporto (+ 160 a 560); o aterro e a mina
  (+ 300 a 720); o terminal de carga da ferrovia em ~30% (10-a-ferrovia.md:17-22, 35-38); os bloqueios militares de 80 a 220 antes
  da borda (16:383-385); os postos de 35 a 125 depois dela (08:407-409); a cerca e a porteira da rodovia (a 3O).
- **Na vila:** a subestação (60%); o lixão (10%, de 60 a 200 além da borda, a 24 do eixo: 17:175-177); os postos; a estação da
  ferrovia (0,37 por 100 km²: 10:1676).
- **Consequência:** o cemitério da franja tem de ler todos esses (nível 9 ou acima). Na metrópole, o presídio e a subestação são
  os vizinhos mais disputados.

## 4. A energia: o que existe e como ligar as usinas

### 4.1 O que existe

- **A rede da rodovia:** os postes por regime e os fios desenhados no cliente (18:29-75).
- **As subestações das cidades:** 85% das metrópoles e 60% das vilas, na franja, na beira da rodovia da linha; a da metrópole é o
  lote SUBESTACAO em variações, com 1 ou 2 torres de chegada (18:103-119).
- **As linhas de alta tensão:** SÓ ao longo de uma rodovia entre duas cidades com subestação (a chance de 0,8 ou 0,5), de um lado
  só, a 44 a 70 do eixo, com as torres a cada 180 a 260 (LinhasDeTransmissao.java:10-58). A ponta é a subestação ou uma torre de
  ancoragem a 70 da cidade; a linha nunca atravessa a cidade (18:125-127). Medido: 24,8% dos km de rodovia (18:201).
- **A torre:** a da indústria, nos giros 0 a 3 (x, z e as diagonais: TorresDaLinha.java:24-32), de 28 a 36 de altura
  (LinhasDeTransmissao.java:42-43), nos estados inteira, sem braço, partida e só as pernas (TorresDaLinha.java:60-95).
- **Os cabos:** no `FiosBlockEntity` da ponta da torre; a torre da ponta desenha o vão INTEIRO até a chegada (18:125-126), e o
  renderizador vai até 256 blocos (FiosRenderer.java:306-312).
- **A subestação de cada planta industrial:** 100% dos lotes (15:82-97).
- **O que ficou de fora:** a "linha do distrito", do lote SUBESTACAO até a linha mais perto (18:268-270). É o mesmo problema da
  usina.

### 4.2 PROPOSTA: a derivação (uma classe nova, nível 9 ou acima)

- **O desenho:** uma polilinha da subestação da usina (ou da eólica, ou da hidrelétrica; e, se o dono incluir nos cortes, do
  distrito) até o ponto da rede mais perto. Em ordem:
  - (a) uma torre de uma linha de hoje, a até ~2.500. A última torre nova fica a 12 a 20 dela e desenha o vão inteiro até a ponta
    dela. **Não grava nada no block entity da torre de antes:** as digitais da 1E ficam iguais;
  - (b) a torre de chegada livre da subestação da metrópole (a 2ª, quando existe), ou um mastro novo do lado de fora da cerca de
    uma subestação;
  - (c) sem nenhuma: a linha partida, umas torres que saem da usina e param, como no furto do metal (18:134).
- **As torres:** pelo `TorresDaLinha`, com o mesmo sorteio de estado, a cada 180 a 260, dobrando para fugir das cidades (lição
  a-ligacao-termina-na-primeira-rua), dos sítios e dos vulcões.
- **O `livre`:** o `livre` de hoje (SubestacoesDasCidades.java:301-365) estendido NUMA CÓPIA aos níveis 7 e 8 (a mina, o
  helicóptero, o lixão) e às estruturas novas. Não se mexe no de hoje: a energia é o nível 6.
- **A conta:** a derivação lê as torres (`LinhasDoMundo.torres`) e as subestações (`SubestacoesDoMundo.perto`). Nenhum de antes a
  lê.
- **Uma classe só** para a usina, a eólica, a hidrelétrica e o distrito.

## 5. Os limites técnicos

### 5.1 Uma estrutura de ~1.000 × 1.000

- **O tamanho:** ~4.000 chunks. A maior de hoje é o aeroporto internacional: de 1.024 a 1.184 × 407 (12:140), uns 0,48 km². A
  planta tem de ser preguiçosa por pedaço. Cada brinquedo é uma obra com a `Colocada`, como os lotes da indústria; só se calcula a
  obra cuja caixa encosta no chunk.
- **A `Obra`:** é um vetor cheio de `short` (lu × la × lv: Obra.java:16-28; um brinquedo de 300 × 40 × 150 dá 1,8 milhão de
  células), e o material tem 8 bits, no máximo 256 (Obra.java:30-36). Hoje são **114** (a contagem minha no
  `industria/Material.java`): cabe, mas a cota se planeja. A montanha-russa e a torre de resfriamento ficam melhor como função por
  coluna (o molde da cava da mina e do trilho).
- **O chão:** a medida do chão cru custa ~2 ms (08:1879). Na grade de 64 são 256 medidas, ~0,5 s uma vez por parque, como a pista
  do p90 (12:750); na grade de 32, ~2 s. O aeroporto aplaina tudo num H só (12:148-156). **PROPOSTA:** terraços por área temática,
  cada uma com o seu H e as rampas entre elas. Nenhum teto de corte se promete sem os cantos das células (lição
  o-canto-da-celula-e-o-teto-da-coluna).
- **Os lagos da Terra:** só a cratera e o espinho leem o terreno reservado (Cratera.java:39, EspinhoDeRocha.java:37). Os lagos
  (o contaminado é 1 a cada 100 chunks na floresta morta: 06:72) não leem. Num sítio de 1 km² eles caem às dezenas. A obra troca o
  líquido, como a mina. O lago do vizinho, a conferir no jogo (lição a-feature-do-vizinho-escreve-no-chao-de-antes).
- **A memória do build:** o executor das Ruínas tem 2.560 MB (mods/ruinas/build.gradle:31). As classes novas soltam o mundo no
  `@AfterAll` (08:2477-2483).
- **O FPS:** nunca foi medido no jogo (13-os-avioes.md:484-488, 1324-1328). Um estacionamento gigante com centenas de carros
  (cada carro é um block entity desenhado até 128 blocos: CarroRenderer.java:56-57) é um risco. **PROPOSTA:** de 3% a 8% das vagas
  ocupadas, com a pista vazia, rachada e com mato (200 anos depois); e medir o FPS na 1ª rodada.

### 5.2 As torres de 100 a 150 m

- **O teto do mundo:** y 319 (ermo.json:12-13: min_y −64, height 384). O chão fica entre Y 48 e 79.
- **O mais alto de hoje:**
  - a torre da metrópole: 28 andares × 4 = 112 (PlantaDaMetropole.java:728; Predio.java:14);
  - a chaminé: de 32 a 48 (Desenhos.java:121).
- **As torres de resfriamento reais:** de 150 a 180 m de altura, com a base de 120 a 160 m (fonte no fim). A 1:1 chegam a y ~255;
  cabem.
- **O aerogerador a 1:1:** 150 m de torre mais a pá de 77 dá y ~300, colado no teto. **PROPOSTA:** 2/3 da escala, com o cubo a 80
  a 100 e o rotor de 70 a 100. Fica na mesma família das torres da cidade.
- **Nada voando:** o `Obra.suporte` tira o que não chega ao chão. A torre de resfriamento partida e a caída deitam o entulho no
  chão de cada coluna, como a torre partida da linha (18:249).

### 5.3 O que gira

- **Hoje:** nenhuma estrutura se mexe.
  - Os renderizadores que existem desenham poses fixas: a cancela (CancelaRenderer.java:58; ela recebe o `parcial` e não o usa),
    os fios e os carros e aviões.
  - O que se move é do jogo ou da Atmosfera: as partículas, a chuva, os líquidos e o tremor da câmera no terremoto
    (TremorMixin.java:25).
- **O custo de uma pá girando (PROPOSTA):** o block entity "rotor" no cubo, no molde do `FiosBlockEntity` (a ficha com o
  comprimento, o estado, a fase e a velocidade), e o renderizador no molde da `CancelaRenderer` (o `renderSingleBlock`, o `mulPose`
  e o `scale`), com o ângulo = (`getGameTime` + parcial) × ω + a fase da semente, o `shouldRenderOffScreen`, a distância de 256 a
  384 e a `GuardaDoQuadro`. Nenhum tick no servidor e nenhum pacote: todos veem o mesmo ângulo. A pá não colide, como os cabos.
  O trabalho é de ~10% a 20% de uma frente; a CPU, desprezível (uns quads por aerogerador visível).
- **O modelo de bloco não serve:** o giro dele só aceita 0, ±22,5 e ±45 graus (lição o-giro-do-modelo-so-tem-cinco-angulos).
- **PROPOSTA:** fazer o rotor como renderizador desde o começo, parado na pose da semente, e girar depois com uma linha. Isso
  depende da resposta do dono à regra "animações por último" (memória ordem-depois-do-m4a2: "consomem mais tempo e exigem mais
  recursos").

## 6. A proposta técnica, os riscos e o esforço

### 6.1 A ordem

1. Primeiro o nível 0: a megalópole (no `Povoados`), o overhaul das rodovias (a borda da via) e as águas secas (o chão cru).
2. Depois, uma rodada que mede de novo os sítios de hoje e grava as digitais novas uma vez só.
3. Por fim, as estruturas novas nos níveis 9 em diante: a derivação e a usina, os cemitérios, a eólica, os parques e a hidrelétrica
   (que pede os rios).

Os cemitérios e a usina não dependem dos rios. Dependem da largura nova da rodovia só se medirem do eixo; medindo da borda (2.0),
não dependem.

### 6.2 As frentes (estimativa minha; 1 frente = um subagente, de ~25 a 95 M e de 5 a 19 pontos)

| frente | o quê | estimativa |
|---|---|---|
| S0 | a base comum: o leitor dos obstáculos de nível 9 ou acima, as buscas do ermo e da franja, o acesso privado com o Greide, os ganchos da 2.0, o dev e o medidor | 0,5 (pode ir dentro da E1) |
| E1 | a derivação e a usina por fora | 1 a 1,5 |
| E2 | a usina por dentro (a decoração, reaproveitando os ambientes da 4A, da 2S e da 3I) | 0,5 a 1 |
| E3 | o parque eólico (o rotor no renderizador, parado; as quebradas; a coletora) | 1 |
| E4 | a hidrelétrica seca (depois do item 5) | 1 |
| P1 | o parque de diversões: o sítio, os terraços, o estacionamento, o acesso e o arranjo das áreas | 1 |
| P2 | os brinquedos e as fachadas (a madeira, o aço, o escuro, o elevador, o chapéu mexicano; Egito, Velho Oeste, shows, horror), todos destruídos | 1 a 1,5 |
| P3 | o parque por dentro e o parque aquático | 1 |
| C1 | os cemitérios (os blocos exclusivos; a vila, a cidade e o desenho que a megalópole escala) | 1 |

**Total:** de 8 a 10 frentes, mais um build inteiro por integração. O build leva de 40 a 49 min (18:210; 08:2163), um por vez
(memória vaga-um-build-por-vez). Ligar o giro: ~0,1 frente, quando o dono disser.

### 6.3 Os riscos

- **As digitais:**
  - ficam iguais SE: a entrega dos prédios for à parte; a junção fugir dos postes; o `livre` de hoje não for tocado; e o acesso não
    entrar na lista de trechos;
  - mudam de propósito, e só localmente: a cerca da rodovia e as crateras e os espinhos do terreno reservado.
- **O tempo de geração:** a 1ª visita do parque. Meça o "custo" como no `IndustriasNoRodoviasTest` (15:129-133).
- **O chão de mentira dos testes:** precisa de vales quando o item 5 chegar (lição o-chao-de-mentira-se-calibra-pelo-jogo).
- **O medidor:** com 1 parque a cada 100 km² ancorado nas rodovias, a conta minha dá λ ≈ 0,2 por caminhada (o corredor de ~10 ×
  2 km), e ~1 caminhada em 60 veria 2 parques. A regra "duro: no máximo 1" cairia; o teto vira 2, como o da pista e o do bloqueio
  militar (Relatorio.java:96-97).
- **A minha simulação não tem os sítios de hoje nem a megalópole:** com uma megalópole a cada 100 km², o espaço livre encolhe.
  Refazer a conta na S0.

### 6.4 A CONFIRMAR com o dono

1. "Um a cada 100 km": 100 km² (~1 parque por 100 km², mais que os aeroportos, 0,29) ou 100 × 100 km (~1 por mundo de teste)?
2. O parque aquático: 300 × 300 blocos? Qual frequência?
3. "Bem afastada": a ~1 km das vilas e a ~3 km das metrópoles (2 km de toda vila não cabe no mapa)? E a frequência da usina, da
   eólica e da hidrelétrica.
4. "Turbinas girando" agora, ou parado até a fase das animações?
5. A "igrejinha" do cemitério da vila: a igreja da vila ou uma capelinha dele?
6. O urânio da usina: só como decoração (tambor, pastilha), sem bloco de minério?
7. A hidrelétrica espera os rios secos do item 5?

## Fontes da web (14/11/2026)

- O Hopi Hari tem 760 mil m²; as áreas temáticas:
  [Tribuna de Jundiaí](https://tribunadejundiai.com.br/entretenimento/hopi-hari-anuncia-nova-atracao-radical-com-previsao-de-estreia-ainda-em-2026/),
  [Seguro Viagem](https://www.seguroviagem.srv.br/blog/hopi-hari/).
- O Wet'n Wild SP tem de 116 mil a 160 mil m²:
  [Panrotas](https://www.panrotas.com.br/noticia-turismo/parquestematicos/2014/10/wetn-wild-sp-tem-maior-atracao-aquatica-da-am-latina_106396.html),
  [Diário do Litoral](https://www.diariodolitoral.com.br/diario-mais/obras-de-montanha-russa-aquatica-de-30-metros-avancam-em-sp-e-brinquedo-promete-ser-marco-inedito-no-brasil-ainda-em-2026/).
- As torres de resfriamento (de 150 a 180 m, com a base de 120 a 160 m):
  [Wikipedia, List of tallest cooling towers](https://en.wikipedia.org/wiki/List_of_tallest_cooling_towers).
- Os aerogeradores no Brasil (as torres de ~150 m, o rotor de 158 m):
  [Revista Pesquisa FAPESP](https://revistapesquisa.fapesp.br/ventos-promissores-a-caminho/).
- As barragens:
  [Chesf, Segurança de Barragens](https://www.chesf.com.br/empresa/Documents/Segurança_de_Barragens_na_Chesf.pdf),
  [USP, aula de hidroeletricidade](https://edisciplinas.usp.br/pluginfile.php/6085737/mod_resource/content/1/PEN5002-4a.%20aula%20-%20Hidroeletricidade_2020.pdf),
  [Click Petróleo e Gás, Xingó](https://clickpetroleoegas.com.br/com-830-metros-de-comprimento-e-140-de-altura-usina-de-xingo-e-uma-gigante-no-rio-sao-francisco-flpc96/).
