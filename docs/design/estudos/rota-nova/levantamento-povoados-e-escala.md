# Levantamento: os povoados, a grade do mundo e a escala da megalópole

14/11/2026 · o levantador "povoados-e-escala" da frota da rota nova · só leitura: nada no projeto nem na memória foi mexido, nenhum
build rodou. As contas marcadas "simulação minha" são estimativas com a mesma regra do código, não medida do jogo. ⚑ PROPOSTA = ideia
minha, para o planejador e o dono decidirem.

## 0. Em uma tela

- **A grade existe:** três grades de povoados sobrepostas (metrópole 6.144, vila 2.048 e ruína 640 blocos) e a dos vulcões (4.096).
  Nenhuma célula tem 100 km²: a da megalópole é uma **4ª grade, nova**.
- **Hoje, por 100 km²:** ~1,2 a 1,3 metrópole, ~15 a 16 vilas e ~98 ruínas. A megalópole "a cada 100 km²" sairia **tão comum quanto as
  cidades grandes de hoje**.
- **A "cidade grande normal" é a metrópole:** raio 380 a 520, média 450, 0,64 km². 5 vezes na ÁREA dá raio ~1.000 a 1.160; 5 vezes no
  RAIO dá 2.250 a 2.600 (16 a 21 km²).
- **O teto técnico sem reescrever as buscas é raio ~1.900:** ~25 chamadores perguntam às células de vila com alcance 1. Entre os
  vulcões, a simulação coube a megalópole de raio até 1.600 em toda célula.
- **O que pesa não é o plano de cada chunk:** são os laços que percorrem a cidade INTEIRA em cada chunk, os guardados com teto fixo (o de
  prédios é 4.000) e a primeira visita (hoje, 5,4 s com o servidor parado).
- **⚑ PROPOSTA:**
  - a megalópole é uma metrópole de raio ≥ `RAIO_MEGA`, posta por uma camada nova do `Povoados` (célula de 10.000) e devolvida pelo
    `metropoleDaCelula`;
  - o record `Povoado` e o enum `Tipo` não mudam;
  - ela só liga no mundo novo e no construtor novo, e os 64 testes que constroem o `Povoados` ficam iguais;
  - o raio vai de 1.170 a 1.400;
  - o esqueleto custa ~6 frentes, de ~52 a 81 pontos.

---

## 1. A grade

### 1.1 O que existe no código

`Povoados` (mods/ruinas/.../povoado/Povoados.java) usa "três grades sobrepostas, como a dos vulcões" (doc 08:49-51). Cada quadrado tem **no
máximo um** povoado, num ponto sorteado pela semente.

| grade | célula | chance | raio | onde |
|---|---|---|---|---|
| metrópole (camada 3) | 6.144 (37,7 km²) | 50% | 380 a 520, uniforme | Povoados.java:96-97, 166-168 |
| vila (camada 2) | 2.048 (4,19 km²) | 75% | 90 a 150 | :98-99, 216 |
| ruína (camada 1) | 640 (0,41 km²) | 45% | 14 a 34 | :100-101, 221 |
| vulcão (mod Terra) | 4.096 (16,8 km²) | 100% | região de 463 a 577 | Vulcoes.java:19-25; doc 06:131-134 |

- **O sorteio** (`sortear`, :150-164): o hash da célula e da camada decide se há povoado e qual é o raio. O ponto fica a `raio + célula/16`
  da borda, e o círculo cabe inteiro na célula.
- **A metrópole manda nas vilas:** ela ocupa o nó da célula de vila onde cai o centro. A célula de vila com o meio a menos de `raio + 1.229`
  fica vazia (:204-217).
- **A ruína** fica a 60 de folga de vila e de metrópole (:225-227).
- **O proibido** (os vulcões) é conferido **só no centro** (:160).
- **As rodovias** ligam cada nó às 2 vizinhas mais perto, até 4.000 (:106-107, 251-256).

### 1.2 A "divisão em áreas quadradas das primeiras fotos"

Não achei foto nenhuma com a grade desenhada. O `MapaPovoados`, do mod dev, não desenha célula. As fotos que conferi:

| foto | data | o que mostra |
|---|---|---|
| m1/biomas_16km.png | 03/10/2026 | os biomas |
| m1h/biomas_33km.png | 03/10/2026 | os vulcões quase regulares, um por quadrado de 4 km |
| m3a/mapa-povoados.png | 04/10/2026 | 32 × 32 km |
| m3b/planta-da-vila.png e m3c3/planta-da-metropole.png | 04 e 06/10/2026 | os quarteirões |

O que existe é o **método das grades**, explicado ao dono no M3a: "grades sorteadas pela semente, como os vulcões, para preencher o mapa
sem amontoar nem deixar vazio" (design/02-roteiro-capitulo-1.md:234-236). Nas fotos, ele aparece como a distribuição regular dos vulcões
e das metrópoles.

A leitura mais provável é uma 4ª grade, de células de ~10 km de lado. ⚑ CONFIRMAR. As células de hoje medem 37,7, 4,19, 0,41 e 16,8 km²
(as quedas do ermo, 67,1: doc 12:1198); nenhuma tem 100.

### 1.3 Quantos cabem em 100 km² (10.000 × 10.000) hoje

| tipo | pela conta | medido |
|---|---|---|
| metrópole | 2,65 células × 50% = **1,32**, menos as que caem no vulcão | **1,2** no jogo (32 × 32 km, 04/10/2026; doc 08:1876-1877); **1,27** nos 5 mundos do FerroviasTest (609 em 5 × 98 × 98 km; doc 08:2068-2080); 1,42 no PovoadosTest (o sal de teste; doc 08:1863) |
| vila | 23,8 × 75% = 17,9, menos ~2 células por metrópole ≈ **15,9** | **16** no jogo (doc 08:1877); **15,0** nos 6 mundos das pistas (8.652 vilas; doc 12:720) |
| ruína | 244 × 45% = 110, menos as das cidades | **98** (doc 08:1877) |
| vulcão | **5,96** | 5,1% do mapa (doc 06:73) |

| o que vem junto | por 100 km² | a fonte |
|---|---|---|
| metrô | ~0,48 | doc 11:544 |
| aeroporto | ~0,26 | doc 12:96-97 |
| queda de avião na cidade | ~0,064 | doc 08:2080 |
| estação de trem | 0,37 | doc 10:1676 |

O vazio entre as coisas:
- a vila vizinha fica a 1.660 blocos em média (doc 08:1864);
- **o maior vazio do mapa mede 1.466 blocos** (doc 08:1878).

### 1.4 A trava de coerência: uma divergência (não corrigi nada)

- **O doc 08:62 diz:** "Nada nasce nas regiões vulcânicas".
- **O código confere** só o centro (Povoados.java:160).
- **A simulação minha** dá ~13% das metrópoles com o círculo encostando numa região vulcânica.
- **Não medi no jogo.** Medir antes de afirmar.

Na megalópole isso é decisivo (o 5.2).

---

## 2. Os portes

### 2.1 Os portes de hoje

| porte | raio | área | o que tem | fontes |
|---|---|---|---|---|
| ruína | 14 a 34 | — | 1 a 3 prédios bem destruídos; o estabelecimento sozinho em 18% | doc 08:267-271, 415-419 |
| vila | 90 a 150 (típica 120) | 0,03 a 0,07 km² | ruas a cada 32 a 40, a praça de 19, 1 + raio/45 estabelecimentos grandes (3,2 medidos), a vocação | doc 08:200-266, 395-414, 1918 |
| **metrópole = a cidade grande** | **380 a 520 (média 450)** | **0,45 a 0,85 km²** | o 2.2 | PlantaDaMetropole.java:184; doc 08:24, 421-485 |

A metrópole de raio 485 do mundo de teste tinha 588 trechos de rua e 978 prédios (doc 08:1946); o `/dd baus 700` contou 979 (doc 08:1981).

**"Cidade menor" não existe hoje:** entre a vila (até 150) e a metrópole (a partir de 380) não há porte nenhum. As "novas variações com 2
faixas" podem ser as vilas grandes ou um porte novo entre 150 e 380. ⚑ CONFIRMAR.

### 2.2 O que vem com o porte (a metrópole)

- **O traçado:**
  - o quarteirão de 46 a 57 (:184);
  - avenida na cruz e a cada 3ª linha (:65);
  - a rua com 5 de asfalto e 2 de calçada; a avenida com 4 + 4 em volta do canteiro de 3, ou seja, 2 faixas por sentido (Povoados.java:45-59;
    doc 09:73);
  - a subida de 1 em 12 (:70);
  - o chão aplainado (:72-73).
- **O centro:** a rotatória de 53 × 53 (`PRACA` 26, :63). No meio:

  | a fonte seca | o obelisco | a coluna | o equestre | o relógio | a escultura |
  |---|---|---|---|---|---|
  | 35% | 15% | 15% | 15% | 10% | 10% |

  (doc 08:520-522)
- **Os quarteirões inteiros:** 6 + raio/60, ou seja, 12 a 14 (:699). A ordem: 3 torres de 16 a 28 andares, o shopping, o hospital, o
  parque, a igreja, o mercado, a escola, o estacionamento, a delegacia, os bombeiros e os galpões (:700-703, 728).
  - ⚠ A fórmula cresce com o raio, não com a área: na megalópole, as âncoras ficariam proporcionalmente mais raras.
- **As zonas** (:922-995):

  | zona | o que tem |
  |---|---|
  | o centro (até 0,28) | torre de 10 a 24 andares (50%), edifício, esqueleto e comércio |
  | até 0,55 | torre de 8 a 14, edifício, sobrado |
  | até 0,8 | edifício baixo, sobrado, casa |
  | a borda | casa, galpão, muro e lote vazio |

  A torre pede um lote de 14 × 14.
- **O estrago:**
  - 8 + raio/25 explosões, até 70 acima do chão (:312-318);
  - o estado da cidade de 0,25 a 0,65 (:287);
  - o alto que cai e o desabamento de um lado, até 15% (doc 08:302-317).
- **Pelo raio:**
  - o **metrô** a partir de 465 (38,3%, 1 a 3 linhas: PlantaDoMetro.java:48, 510-512; doc 11:544);
  - o **aeroporto** a partir de 492 (20,4%), regional até 505, internacional a partir de 506 (Aeroportos.java:50-52, 339-346).
- **Por um dado da cidade:**

  | o quê | a regra | fonte |
  |---|---|---|
  | a queda de avião | 1 em 20 | doc 08:2080 |
  | a indústria | 60%; ~1/3 acham lugar | doc 15:39, 124 |
  | a base | 30%; 14,2% acham lugar | doc 16:250, 326 |
  | o presídio | 50% | doc 08:1686 |
  | o aterro | 62%; ~31% acham lugar | doc 17:102 |
  | a mina | 72%; ~31% acham lugar | doc 20:19-21 |
  | o trem com o terminal | 31% | doc 10:139, 149 |
  | a subestação | 85% | doc 18:105 |
  | a pista de terra | 15% das sem aeroporto | doc 12:629 |
  | o banco, a oficina e os postos de saúde | 2 a 4 postos | :327-336 |

### 2.3 As alturas

- **O andar** tem 4 blocos (Predio.java:14).
- **A torre mais alta** tem 28 andares, 112 blocos (:728). Medido: 26 andares no raio 460 (doc 08:1941).
- **O mundo do Terra:** `min_y` −64, `height` 384, o último bloco em Y 319, e o `sea_level` −64 (mods/terra/.../noise_settings/ermo.json).
- **O chão:** 94% das colunas ficam entre Y 48 e 79 (doc 06:62); as nuvens, em Y 192 (doc 08:1959; doc 06:250).
- **O teto para os arranha-céus:** **~55 a 58 andares**, ou seja, 319 menos o chão e ~6 do telhado. A `Construcao` não tem trava de altura:
  o que passa de 319 some calado.

### 2.4 A escala do pedido contra a cidade de hoje

As referências reais que os pesquisadores acharam:

| referência | área | fonte |
|---|---|---|
| o cemitério Vila Formosa | ~0,78 km² | pesquisa-cemiterios.md:10, 24 |
| o Hopi Hari | > 0,7 km² | pesquisa-parques.md:8 |
| o Ibirapuera | ~1,58 km² | pesquisa-o-que-mais.md:104 |
| Guarulhos | ~13,86 km² | pesquisa-mobilidade.md:21 |

- Uma cidade grande inteira de hoje mede de 0,45 a 0,85 km². **O parque de ~1 km² do dono é maior que ela.**
- As âncoras propostas cabem na megalópole só com **superquadras** (quarteirões fundidos), que a planta não faz:
  - o hipermercado de 80 × 120 a 120 × 160;
  - o shopping de 90 × 150;
  - o cemitério gigante de 420 a 600 de lado

  (pesquisa-comercio-e-servicos.md:18, 30; pesquisa-cemiterios.md:108).

---

## 3. A geração e o custo

### 3.1 Como a metrópole é gerada

**A planta** é conta pura, feita uma vez e guardada (`Rodovias.plantaDaMetropole`, Rodovias.java:639-648). Os passos (:178-337):

1. até onde vai cada linha;
2. as esquinas e as ruas; as rodovias terminam na primeira rua e prendem a altura dela;
3. **o chão cru medido em cada esquina**, combinado em até 400 voltas para nenhuma rua passar de 1 em 12 (:244-282);
4. a rotatória, os quarteirões inteiros, o metrô, os lotes;
5. as explosões;
6. a queda de avião;
7. o comércio;
8. os postos de saúde.

**A ordem de leitura**, sem volta:

| nível | o quê |
|---|---|
| 0 | `Povoados` |
| 1 | a ferrovia |
| ~1,5 | o aeroporto, as pistas e as quedas |
| 2,5 | os distritos |
| 3 | as bases |
| 4 | os presídios |
| 5 | os aterros |
| 6 | a energia |
| 7 | a mina |
| 8 | o helicóptero |

(doc 12:124-131; 15:60; 16:340; 08:1718; 17:103; 20:31). A megalópole seria do nível 0: todos a leem.

**No chunk** (`Estrada.place`, Estrada.java:117-208), nesta ordem: o chão aplainado e os chãos especiais; os sítios de fora; as ruas e as
rodovias; os trilhos e os postes; a `Construcao`; o mobiliário e as peças; o metrô; o Carros e a decoração.

### 3.2 O custo medido

| medida | número | fonte |
|---|---|---|
| a primeira visita a uma metrópole (o servidor parado) | **5,4 s** | doc 08:1948, 06/10/2026, antes da maior parte do M4 |
| uma medida do chão cru | ~2,1 ms | doc 08:1879 |
| a planta sem medir o chão | ~5 ms no raio 460; ~8 ms no 500 com o metrô | doc 11:558 |
| a sinalização da cidade | 15,6 ms; eram 169 e 330,7 ms antes do índice | lição o-leito-de-todas-as-ruas-estoura-o-custo |
| o plano da queda | 40 a 46 ms; ~300 medidas do chão, ~0,6 s | doc 08:2100, 2122 |
| `QuedasNaMetropoleTest.oCusto`, a conta fria da cidade com a queda | **250 ms sozinho e 312,5 sob carga, contra a trava de 300** | doc 05:868-871, 14/11/2026 |
| por chunk, no Carros | 0,23 + 0,29 ms; a trava é 2 ms | doc 09:1567-1568 |
| o tempo de gerar um chunk de cidade no jogo | **não achei medida** | — |

Os testes que afirmam tempo são 13 (design/estudos/variacao/plano.md:148-151), e nenhum teste novo pode afirmar tempo (:155).

**A memória:**
- os executores de teste: o das Ruínas tem 2.560 MB (ruinas/build.gradle:31); o do Carros, 6.144 MB, com um executor novo a cada 40
  classes. Ele subiu de 768 MB, em 08/10/2026, para 6.144 MB, em 13/11/2026, pelo "que as classes das Ruínas deixam vivo"
  (carros/build.gradle:25-46);
- a máquina tem 22,7 GB, com um build por vez;
- o build de 14/11/2026 levou 76 min, mais 60 do Carros.

### 3.3 O que pesaria

Conta minha (a grade do código; os 979 prédios do raio 485 escalados pela área). Não é medida.

| | hoje, R 485 | 5× a área, R ~1.085 (1.160) | ⚑ PROPOSTA, R 1.170 a 1.400 | 5× o raio, R ~2.425 (2.600) |
|---|---|---|---|---|
| área | 0,74 km² | 3,7 (4,2) | 4,3 a 6,2 | 18,5 (21,2) |
| chunks | ~2.900 | ~14.400 | ~16.800 a 24.000 | ~72.000 |
| prédios | 979 | ~4.900 (5.600) | ~5.700 a 8.200 | ~24.500 (28.100) |
| esquinas com o chão cru | ~240 (~0,5 s) | ~1.230 (~2,6 s) | ~1.400 a 2.000 (~3 a 4 s) | ~5.700 (~12 s) |
| ruas: blocos (pontos por chunk) | ~26 mil (6.400) | ~133 mil (33 mil) | ~150 a 220 mil | ~640 mil (160 mil) |
| quarteirões inteiros (a fórmula de hoje) | 14 | 24 | 25 a 29 | 46 |
| cabe nas buscas de alcance 1 | sim | sim | sim | **não** |
| cabe entre os vulcões (simulação minha) | — | 100% | 100% | ~82% |

O que pesa, por ordem:

1. **Os laços que percorrem a cidade inteira em cada chunk:**
   - o `trechosPerto` pergunta a todas as ruas da metrópole, ponto a ponto (Rodovias.java:441-446);
   - a `Construcao` percorre todos os prédios e chama o `Arquiteto.desabamento` em cada um (Construcao.java:127, 158-159);
   - o `Frota.cidade` usa `m.ruas().contains(t)` (Frota.java:140); o guardado dele tem teto de 8.192 ruas (:133).

   O custo por chunk sobe 6 a 8 vezes na proposta e 25 vezes no 5× raio; o da cidade, com o quadrado. O conserto já foi medido: o índice
   por célula, na ordem da planta (a lição acima).
2. **Os guardados com teto e "limpa tudo":**
   - os `volumes`, os prédios desenhados, têm teto de **4.000** (Rodovias.java:126, 676-677), e a megalópole tem 5.700 a 8.200 prédios: o
     guardado se esvazia no meio dela e redesenha (o resultado é o mesmo, a CPU não);
   - há ~26 guardados assim nas Ruínas, ~64 no Carros e ~8 na Decoração;
   - os mapas das plantas não têm teto (Rodovias.java:113-116).
3. **A primeira visita:** mais ~3 a 4 s nas esquinas, mais a sinalização, a Frota e os desenhos da cidade inteira. Tudo roda dentro do
   `computeIfAbsent` (Rodovias.java:646), com as outras threads esperando. A conta fria da queda passaria da trava.
4. **A memória dos desenhos:** ~5 bytes por célula do `Volume` (Volume.java:16-17). A torre de 36 × 36 com 60 andares tem ~1,5 MB.
   Centenas delas guardadas pesam centenas de MB.
5. **O alcance das buscas** (a lição a-busca-larga-ve-so-o-meio):
   - pedem alcance 1 o `Rodovias.perto` (:617-626), o `plantasPerto` (:885), o `chaoDeMetropoleEncosta` (:601-603), o `CalcadaDosLotes`, a
     `Rua3R`, a `Rua4R`, o `Lixao4R`, os `PontosDeColeta`, a `TerraplenagemDoTerminal` e o `ruinaDaCelula`;
   - isso cobre o raio + a folga até ~2.048;
   - acima do raio ~1.900, o anel de fora some calado: prédio não construído, ruína dentro da cidade.
6. **Os vulcões:** são ~6 regiões por 100 km². Conferindo só o centro, ~40% das megalópoles de raio 1.100 encostariam numa (conta minha).
   Com a busca do 5.2, a simulação coube o raio até 1.600 em 80 de 80 células, e o raio 1.900 em 79%.
7. **As estruturas de fora:**
   - as **rodovias** têm 2 ligações por nó: poucas estradas para o porte;
   - a **ferrovia** desvia de um disco de raio + 100 (doc 10:203);
   - o **Voronoi do aeroporto** mede do centro, sem o peso do raio (Aeroportos.java:595-603);
   - os **sítios da franja** leem `raio()` e crescem sozinhos.
8. **O FPS:** o pack leva só os 6 mods próprios e a Fabric API (docs/curseforge/01-o-pacote.md:16-18), sem mod de desempenho. Medir.

---

## 4. As digitais e as provas

### 4.1 Como as frentes isolam hoje

- **A regra de antes por ThreadLocal:** `RegraDaParte3` e as RegraDa2R/3R/4R (RegraDa4R.java:13-41), o `Estabelecimentos.naRegraDeAntes`
  e o `Campanha.naRegraDeAntes`. Ela tem uma ressalva escrita: "a planta e o Volume pedidos aqui dentro têm de ser novos: o Rodovias e os
  sítios guardam".
- **O mundo de prova:** `semParte3()`, `semComercio()` e `semM4A3()` (HashDeAntes.java:183-200).
- **O `HashDeAntes`:**
  - 3 metrópoles sem a queda e 2 vilas do mundo 11, pela ordem do `metropoleDaCelula` e do `noDaCelula` (:207-238);
  - a planta, a sinalização e 300 desenhos (:241-284);
  - um FNV-1a do TEXTO dos records, com cada componente pelo nome (:94-109).
- **As travas dos planos:** o `HASH_DOS_PLANOS` da queda (doc 08:2122), o `DigitaisMilitaresTest` e os retratos dos sítios (1.055 linhas;
  doc 20:168).
- **As outras provas:**
  - as provas do limite do Carros (doc 09:1688, 1746, 1785);
  - o `AutoauditoriaDecoracaoTest`;
  - as 124 checagens do `VariedadeTest`;
  - as faixas do `PovoadosTest` (:67-68).

### 4.2 O que mudaria se a megalópole entrasse direto

- **O `Povoados` é o nível 0.** Em volta da megalópole mudariam:
  - as cidades e as rodovias;
  - os trilhos, os sítios e as minas;
  - os carros e a decoração.

  **64 arquivos de teste fazem `new Povoados(...)`, e 20 usam os mundos do `HashDeAntes`** (grep de 14/11/2026), o `VariedadeTest`
  entre eles (:81).
- **Um componente novo no record `Povoado`** muda o TEXTO de todo `Povoado` no hash, também no `Trecho.a` e no `.b` de cada rua: todos os
  hashes de cidade mudariam, mesmo longe.
- **Um `Tipo.MEGALOPOLE` novo** obriga a decidir em **127 testes `Tipo.METROPOLE` da produção, em ~55 arquivos** dos quatro mods.

### 4.3 ⚑ PROPOSTA de isolamento

1. **O construtor é a chave:**
   - o `new Povoados(sal, proibido)` de hoje continua sendo o mundo SEM megalópoles; os testes e o `HashDeAntes` ficam iguais;
   - o `Povoados.comMegalopoles(...)` passa a ser o do jogo (SalDosPovoados.java:23-28) e o dos testes novos;
   - é imutável por objeto, e por isso não briga com os guardados do `Povoados`; um ThreadLocal brigaria;
   - o risco é um agente achar que o construtor velho é o jogo: isso vai escrito na doc da classe.
2. **A megalópole é uma metrópole de raio ≥ `RAIO_MEGA`:**
   - o ramo novo da planta só roda acima dele, e as cidades de hoje (≤ 520) nunca entram nele;
   - o record e o enum não mudam;
   - os 127 testes passam a valer sozinhos: o aeroporto, o metrô, o trem e os sítios;
   - onde a megalópole não deve entrar, o corte é o raio.
3. **A chave do mundo:** só o mundo criado depois liga as megalópoles. O molde é o `ChaveDaQuedaNaMetropole` (doc 08:2101, 2451-2455).
   Sem ela, um save velho geraria meia megalópole na emenda (a lição foto-de-mudanca-so-em-mundo-novo).
4. **As provas novas:**
   - o `MegalopolesTest`: a contagem, os vulcões, as distâncias, as ligações e o zero como defeito;
   - o `PlantaDaMegalopoleTest`;
   - **a prova do limite**: com e sem megalópoles, toda planta e todo sítio a mais de D delas sai idêntico. É o molde do
     `asOutrasDezenoveFicamIguais`;
   - o hash de 3 megalópoles, para as frentes de conteúdo;
   - o custo só impresso; os testes amostram os prédios e soltam os mundos no `@AfterAll`.
5. **Fora da minha parte, mas pesa:** mexer nas cidades de HOJE anda todas as digitais das cidades de propósito, e cada frente dessas
   precisa da regra de antes dela:
   - as 3 faixas da cidade grande;
   - a tinta em todas as ruas;
   - a "cidade menor".

---

## 5. A proposta técnica (⚑ PROPOSTA inteira)

### 5.1 A célula, a chance e o raio

- **A célula:** 10.000 × 10.000, os 100 km² ao pé da letra. A de 10.240 (5 células de vila) também serve.
- **A chance:** 100% por célula, menos onde nenhum lugar cabe longe dos vulcões. É a leitura do "aparece". O "tem chance" pediria um número,
  por exemplo 50%. ⚑ CONFIRMAR.
- **O raio, sorteado** ("nada com cara de padrão"):

  | opção | raio | o que dá | o custo |
  |---|---|---|---|
  | **A, a proposta** | 1.170 a 1.400 | ≥ 5× a área da MAIOR metrópole (4,3 a 6,2 km²; 5,1 a 7,3 vezes a de raio 520) | o custo do 3.3; cabe nas buscas e entre os vulcões sem mexer na Terra |
  | B | 1.400 a 1.800 | mais folga para o conteúdo | perto do teto de ~1.900 |
  | C, 5× o raio | 2.250 a 2.600 | 25× a área | pede a planta em bairros, as buscas reescritas e um desvio dos vulcões que mexe na proporção dos biomas aprovada pelo dono (doc 06:65-73) |

  ⚑ CONFIRMAR: na área ou no raio; contra a típica (450) ou a maior (520).

### 5.2 O lugar

- **O nível 0:** a megalópole lê só o `proibido` e a conta da célula.
- **A busca:** de 16 a 32 candidatos sorteados, em ordem fixa, com o centro a ≥ raio + 1.500 da borda. Duas megalópoles ficam a ≥ ~5.300
  uma da outra, centro a centro.
- **A conferência:** vale o primeiro candidato cujo disco, mais 577 da região e ~48 da mistura, não toca nenhuma região vulcânica. Ela se
  faz por pontos a cada ~600 dentro do disco: uma região de raio ≥ 463 sempre pega um ponto. A outra saída é passar os centros, como o
  `Ferrovias.Vulcoes` já faz.
- **O guardado:** um LRU pequeno, porque o `metropoleDaCelula` vai perguntar muito.

### 5.3 As outras cidades da célula

| o quê | a regra | o efeito por 100 km² (conta minha, raio 1.400) |
|---|---|---|
| a megalópole | entra no lugar da metrópole da célula de 6.144 onde cai o centro | 1 |
| as metrópoles comuns | somem as que ficam a menos de R + 520 + ~1.500 (a franja: o aeroporto, os sítios, o cemitério); a que some devolve as vilas que tirava | ~0,8 a 0,9 (eram ~1,27) |
| as vilas | a regra de hoje, pelo `raio()`; as de fora do anel viram as cidades-dormitório | ~13 (eram ~16) |
| as ruínas | a regra de hoje | ~6 a menos |

### 5.4 As estradas e a franja

- **As rodovias:** a megalópole liga a mais vizinhas, por exemplo 6 a até ~6.000; só as ligações dela mudam. O alcance do `trechosPerto`
  (Povoados.java:271) sobe uma célula. As faixas são do levantador das vias.
- **O aeroporto:** uma classe nova acima de `RAIO_MEGA`, com os ~31 portões da mobilidade (o internacional de hoje tem 5 a 8 posições de
  48: doc 12:138-143). O Voronoi pesado pelo raio só quando um dos dois for megalópole.
- **O trem e os sítios** (a indústria, a base, o presídio, o aterro, a mina e a subestação): 100% na megalópole. Dois de algum mudam a
  classe do sítio.
- **A queda 1 em 20:** vale para a megalópole? Se valer, a conta fria passa da trava; adiá-la seria um corte. ⚑ CONFIRMAR.

### 5.5 O que se reaproveita e o que falta

**Reaproveita-se:**
- **a grade:** o `Povoados` (o `sortear`, o `dado` e o `calcularNo`, que já tira as vilas pelo raio);
- **a planta:** a `PlantaDaMetropole` (os 8 passos), a `Rotatoria`, os `Monumentos`, os `PrediosDaMetropole`, os `Estabelecimentos` e o
  estrago do `Arquiteto` (o "quebrado ao meio" é o desabamento de um lado);
- **o que lê o raio e cresce sozinho:** o metrô, o sítio do aeroporto, o trem, os sítios, a sinalização, o chão aplainado e a reserva;
- **o que já vem pronto:** o comércio, os postos de saúde e a queda;
- **as ferramentas e os moldes:** o `/dd povoados`, o `HashDeAntes` e a chave do mundo.

**Falta:**
- **na grade:** a camada 4, com a busca e a supressão; o construtor novo; a chave do mundo;
- **na planta:**
  - o ramo `RAIO_MEGA`;
  - **as superquadras**;
  - os quarteirões inteiros pela área;
  - o estilo por bairro: hoje vem do bioma do centro (Rodovias.java:647), e a megalópole atravessa biomas que trocam a cada ~224 blocos
    (doc 06:112);
  - a trava de andares pela altura do mundo;
  - menos medidas do chão, só nas avenidas e interpoladas;
  - a planta adiantada numa thread quando o jogador se aproxima; ela é conta pura e sai igual;
- **por baixo:** o índice espacial das plantas e os guardados por memória (um LRU);
- **o resto:** a classe do aeroporto, as ligações, o `/dd megalopole`, os testes e a rodada no jogo (a primeira visita, o chunk, a memória,
  o FPS, o save).

### 5.6 A coordenação das grades (um risco que não é só meu)

- **A megalópole, o parque de diversões e a usina disputam o mesmo espaço.** O parque é "a cada 100 km"; a usina fica "no meio do nada".
  **O mapa de hoje não tem ponto nenhum a mais de ~1,5 km de alguma coisa** (o maior vazio, 1.466). O parque e a usina só cabem tirando
  vilas, como a megalópole tira.
- ⚑ **PROPOSTA:** uma grade de 10 km para os três, cada um com o sal e o nível de leitura dele.
- **Os oceanos secos** entram pelo mesmo `proibido`, ou ao lado dele.

### 5.7 O esforço em frentes (só o esqueleto e a escala)

| frente | o quê | M | pontos |
|---|---|---|---|
| M0, o pré-requisito | o índice espacial das plantas, os tetos dos guardados e a sonda de custo; é refatoração pura e as digitais saem exatas | 40 a 60 | 8 a 12 |
| M1, a grade | a camada 4, a busca, a supressão, o construtor, a chave, as ligações, o mapa, o `/dd`, os testes e a prova do limite | 35 a 55 | 7 a 11 |
| M2a, a planta | o traçado com as vias, as zonas, as alturas, as explosões, o metrô, o encontro e menos chão cru | 60 a 90 | 12 a 18 |
| M2b, a planta | as superquadras e o encaixe das âncoras | 50 a 80 | 10 a 16 |
| M3, a franja | o aeroporto grande, o trem e os sítios | 50 a 80 | 10 a 16 |
| M4, a medida | a rodada no jogo e as fotos | 25 a 40 | 5 a 8 |
| **total** | | **~260 a 405** | **~52 a 81** |

- **Com a opção C**, somam-se a planta em bairros (60 a 95 M; 12 a 19 pontos) e as buscas com os vulcões (40 a 60 M; 8 a 12 pontos, com a
  palavra do dono sobre a Terra).
- **A ordem:** M0 → M1 → M2a → M2b → M3 → M4. A M0 mexe em três mods e roda sozinha.

### 5.8 As perguntas ao dono (cada uma com o padrão que eu adotaria)

1. **"5 vezes o tamanho"** é na área ou no raio? Contra a cidade típica ou contra a maior? Eu adotaria a área, contra a maior: raio de
   1.170 a 1.400.
2. **"Aparece" ou "tem chance"?** Eu adotaria 100% por célula, menos onde não cabe.
3. **As metrópoles comuns somem** até a franja da megalópole? Eu adotaria que sim.
4. **"Cidades menores"** são as vilas grandes ou um porte novo, entre 150 e 380?
5. **Para as regras de metrópole** (a queda, o metrô, o aeroporto, os sítios), a megalópole conta? Uma de cada ou mais?
6. **Só no mundo novo?** Eu adotaria que sim.

---

## Nota da J2 (26/11/2026): os números que mudam com os povoados 30% maiores na área

> Só a anotação (o pedido da J2, 3.8): nada muda na rota nova agora. O dono escolheu os 30% na ÁREA (22/11/2026 ~19:05); a J2 os pôs no
> jogo pelo `Povoados.doJogo` (o raio do disco = o sorteado × √1,3; [[../../../arquitetura/08-cidades-e-estradas]]).

- **Os discos do jogo:** a metrópole de 433 a 593 (era 380 a 520), a vila de 103 a 171 (era 90 a 150), a ruína de 16 a 39 (era 14 a 34).
  A cidade grande inteira passa de 0,45 a 0,85 km² para ~0,59 a 1,10 km² (o 2.4).
- **A megalópole do 5.1 (a opção A, "≥ 5× a área da MAIOR"):** contra a metrópole de 593, os 5× na área dão o raio ~1.326 (contra 520,
  ~1.163); a faixa 1.170 a 1.400 vira ~1.326 a 1.587 se a referência passar a ser o disco novo, ou fica em 1.170 a 1.400 (3,9 a 5,6 vezes
  a área da maior de hoje). ⚑ a decisão 7 do escopo G2 (do dono): qual referência.
- **A supressão das metrópoles perto da megalópole** (R + 520 + 1.500) passa a R + 593 + 1.500 pelo disco.
- **A P9 (a vila grande, "se passar de 150"):** o corte de 150 é do raio SORTEADO; o disco da vila de 150 é 171.
- **As contas do M8** partiram da metrópole de 979 prédios (raio 485); no disco de 553 (o sorteado 485 × √1,3), ~1,3 vez isso.
- **As proporções** (o metrô em ~38%, o aeroporto em ~20%) leem o raio sorteado: a regra das regras de metrópole (a pergunta 5) segue
  a mesma.
