# Estudo 4 — A repetição, medida (a operação pente fino e a autoauditoria)

atualizado: 16/10/2026

O pedido do dono (16/10/2026, [[../../01-capitulo-1-ambientacao]], "A atualização de variação"): o objetivo mestre, "nunca ver a mesma
situação, cidade ou estrutura duas vezes andando mais de 10 km", e o item 8, a "operação de pente fino" com a autoauditoria: "As
ocorrências raras precisam permanecer raras e a decoração deve ser complementar ao ambiente". Este estudo **mede** o mundo de hoje,
aponta os maiores repetidores, propõe o medidor que a autoauditoria vai usar e o orçamento de saturação da atualização. Os números são
medidos pelas sondas da seção 1; o resto é **proposta do agente**. O código citado é o do main em `f84cd3d` (16/10/2026).

## 0. As conclusões em uma tela

- **Nada sai idêntico.** Em 600 km de caminhada, 0 prédios com o desenho cru igual e 0 veículos com a ficha igual dentro da mesma
  caminhada; a fachada igual, só 0,18 par de casas por 10 km.
- **A repetição está no MOLDE**, não na cópia: o posto tem 4 arranjos (o mesmo arranjo 2,2 vezes por 10 km, em 78% das caminhadas); a vila
  tem quase sempre o mesmo kit (igreja 78%, mercado 84%, escola 76% das vilas; o mesmo kit em duas vilas da mesma caminhada em 68% das
  caminhadas); a oficina nova tem 14 silhuetas (62% delas repetidas em 10 km); torres e edifícios repetem a silhueta em 81–82%; a cozinha
  repete o conjunto de móveis em 80%, o banheiro em 95%.
- **As cenas da estrada se repetem a cada 1 a 2 km:** o batido no poste (7,8 por 10 km), o virado (5,9), o engarrafamento (5,5).
- **As raras já são raras na estrada** (base, aeroporto, presídio, quedas: até 0,12 por 10 km), mas **não no círculo de 5 km** de quem anda
  livre (presídio 0,37, distrito 0,35, queda 0,45, pista de terra 0,71, feira 1,48 por círculo).
- **O medidor** cabe no mod dev (a conta pura, o teste e o `/dd variedade`), sobre as três sondas desta fase (~1.350 linhas, ~2,5 min);
  cada frente nova entra por uma fonte com o nome **reservado já** (a lição da Lona).
- **Duas divergências** para o dono (seção 7): a chance dos postos (o doc diz "metade" e "um terço"; o código, 60% e 50%) e o baú da
  moto, que já existe em 25% das motos (não é raro).

## 1. Como foi medido

- **Os mundos:** os de teste das Ruínas (o `MundoDaBase`: os sais 11 e 22, 98 × 98 km cada, o `Rodovias` inteiro no chão de relevo
  calibrado pelo jogo, `RelevoDeMentira`, os estilos 25/25/25/25), com tudo de 16/10/2026 (bases, distritos, presídios, comércio).
- **A caminhada:** começa numa vila sorteada a mais de 16 km da borda e segue de rodovia em rodovia (a próxima sorteada entre as que saem
  do povoado, sem repetir trecho) até somar 10 km; os pontos de 8 em 8 blocos. 30 por mundo: **60 caminhadas, 600 km**.
- **A vista:** até 160 blocos do caminho (as estruturas), até 64 (os veículos, os cômodos e o lixo: o que se vê de perto) e até 512 (as
  raras, de longe). **O círculo:** 289 círculos de 5 km de raio por mundo (78,5 km², centros de 5 em 5 km), pelo centro de cada coisa.
- **As assinaturas** (o desenho cru, `Arquiteto.desenhoCru`, Arquiteto.java:128: antes do estrago, girado para o norte):

| nível | o que é igual | o que o jogador percebe |
|---|---|---|
| idêntico | todas as células (a peça e o rumo), o tipo, o estilo, o tamanho | "o mesmo prédio, Ctrl+C / Ctrl+V" |
| fachada | a primeira peça de cada (x, y) vista da rua | "a mesma frente" |
| silhueta | o mapa de cima 6 × 6 (a faixa da altura de cada região: 4, 8, 16, 32, mais), sem tamanho, cor nem material | "o mesmo volume, de longe" |
| forma | o conjunto das peças (sem cor nem estado do vidro), os andares e o tamanho em faixas de 4 | "o mesmo molde, outro tamanho e outra cor" |

  Nos veículos: **idêntico** (a ficha toda), **gêmeo** (o tipo, o grupo da cor, a ferrugem, as rodas, a pose, se amassou, se tem porta
  aberta ou faltando, os acessórios: o "de perto") e **parecido** (o tipo, o grupo da cor, a pose: o "de longe"). Nos cômodos: **arranjo**
  (o tamanho e cada móvel no lugar e no rumo), **kit** (quantos de cada móvel) e **conjunto** (quais móveis).
- **As sondas** (temporárias, no worktree `.claude/worktrees/wf_e0e24b42-82b-4`, sem commit; as saídas no scratchpad da sessão):
  `mods/ruinas/src/test/java/com/devilsden/ruinas/cidade/SondaDaRepeticaoTest.java` (as estruturas e o censo, 80 s),
  `mods/carros/src/test/java/com/devilsden/carros/SondaDosCarrosTest.java` (os veículos pelo `Estacionar.veiculosDoChunk`,
  Estacionar.java:72, 44 s) e `mods/decoracao/src/test/java/com/devilsden/decoracao/SondaDosComodosTest.java` (os cômodos pelo
  `Interiores.de` com o Volume pronto e o lixo pelo `LixoNasRuas.doChunk`, 28 s; 40 caminhadas no chão de ondas do `ComposicoesTest`,
  porque a decoração não vê o relevo das Ruínas).
- **Os limites da medida:** o relevo é de mentira (calibrado) e os estilos são iguais (o bioma muda a mistura); as caminhadas se cruzam (o
  "acervo" conta o mesmo prédio mais de uma vez: use as proporções, não o total); a silhueta satura acima de 32 blocos (torres e edifícios
  parecem mais iguais do que são); o gêmeo ignora o tom da cor, o vidro e a forma do amassado; o arranjo do cômodo fica no quadro do lote
  (dois cômodos iguais girados contam como diferentes: a medida subestima).

## 2. O que um jogador vê em 10 km, hoje

**Na estrada** (por caminhada de 10 km: a média, a faixa e em quantas das 60):

| o quê | média | faixa | em |
|---|---|---|---|
| vilas / metrópoles / ruínas | 5,0 / 0,33 / 3,2 | 3–7 / 0–2 / 0–8 | 60 / 19 / 59 |
| postos | 4,8 | 0–10 | 59 |
| prédios a até 160 (sem as praças) | 449 | — | — |
| casas / sobrados / esqueletos / muros | 159 / 68 / 43 / 55 | — | 60 |
| lojas / farmácias / conveniências | 28 / 9,3 / 7,6 | — | 60 |
| igrejas / mercados / escolas | 4,2 / 4,5 / 4,2 | 2–7 / 2–7 / 1–6 | 60 |
| bancos / oficinas / feiras (o comércio de 16/10/2026) | 3,6 / 5,1 / 0,72 | 0–10 / 0–12 / 0–2 | 58 / 59 / 35 |
| delegacias / hospitais / galpões / shoppings / bombeiros | 1,9 / 1,3 / 1,4 / 0,65 / 0,38 | — | — |
| torres / edifícios, na caminhada que passa numa metrópole | 40 / 103 | até 81 / 184 | 19 |
| bloqueios policiais | 1,6 | 0–6 | 48 |
| bloqueios militares (a até 512) | 0,28 | 0–2 | 12–14 |
| pistas de terra (a até 512) | 0,40 | 0–2 | 21 |
| distrito / presídio / base / aeroporto / queda fora / queda na metrópole (a até 512) | 0,12 / 0,08 / 0,03 / 0,02 / 0,02 / 0,02 | 0–1 | 7 / 5 / 2 / 1 / 1 / 1 |
| postes da rodovia: inteiros, tocos, caídos, sumidos, batidos | 243: 76 / 61,5 / 49 / 48 / 8,7 | — | 60 |
| semáforos / PARE / faixas / pontos (metrópole, vila) / bicicletários | 26 / 25 / 33 / 10,7 e 6,1 / 4,1 | — | — |
| veículos a até 64 | 210 | até 304 | 60 |
| cenas: batido no poste / virado (4 rodas ou mais) / engarrafamento | 7,8 / 5,9 / 5,5 | — | — |
| peças soltas (candidatas): rodas, miudezas, para-choques, pilhas de pneus, portas, capôs | 97: 42,5 / 16,4 / 15,5 / 8,3 / 6,7 / 5,8 | — | — |
| cômodos mobiliados a até 64 (40 caminhadas) | ~830: quarto 162, escritório 118, sala 110, cozinha 90, quitinete 85, banheiro 61, enfermaria 58, sala de aula 45 | — | — |
| lixo nas calçadas (12 caminhadas) | 4,00% das colunas de calçada (9.648 em 241.487): ~16 montes por 100 m de rua | — | — |

**No círculo de 5 km** (quem anda livre; a média por círculo nos mundos 11 e 22, e a parte dos círculos com 1 ou mais e com 2 ou mais):

| o quê | média | ≥ 1 | ≥ 2 |
|---|---|---|---|
| metrópole | 0,94 / 1,04 | 67–72% | 23–27% |
| vila / ruína / posto / estabelecimento solto | 11,7 / 79 / 10,9 / 12 | 100% | 100% |
| km de rodovia | 28,4 / 29,0 | — | — |
| bloqueio policial | 5,4 / 5,7 | 97% | 91–93% |
| bloqueio militar (entrada + acesso da base) | 0,66 / 0,67 | 34–43% (entrada) | 12% |
| feira | 1,54 / 1,41 | 80–82% | 40–47% |
| pista de terra | 0,69 / 0,73 | 50% | 16–17% |
| queda fora do aeroporto | 0,42 / 0,47 | 37–42% | 4–5% |
| presídio | 0,41 / 0,34 | 29–36% | 4,5% |
| distrito industrial | 0,34 / 0,35 | 29–32% | 2–4,5% |
| aeroporto | 0,20 / 0,15 | 15–19% | 0,7% |
| base militar | 0,15 / 0,12 | 11–15% | 0,3–1,7% |
| queda na metrópole | 0,04 / 0,08 | 4–8% | 0% |

A leitura: na estrada as raras ficam raras, porque as contas as põem longe das rodovias de propósito (as folgas dos sítios); quem segue a
estrada vê no máximo uma de cada em 10 km. Quem anda livre num raio de 5 km tem 1 chance em 3 de achar um presídio, um distrito ou uma queda,
e metade dos círculos tem uma pista de terra; duas do mesmo tipo no mesmo círculo: até 5% (a pista 17%, a feira 47%).

## 3. Quantos desenhos distintos (a repetição por família)

**As estruturas** (por 10 km: os vistos; os repetidos = vistos − distintos, e a parte dos vistos; a maior multiplicidade da silhueta numa
caminhada; as caminhadas com silhueta repetida; o acervo das 60: as silhuetas distintas e a parte das 5 mais comuns):

| família | por 10 km | fachada | silhueta | forma | maior | caminhadas | silhuetas (top-5) |
|---|---|---|---|---|---|---|---|
| casa | 159 | 0,18 | 59 (37%) | 90 (56%) | 21 | 60/60 | 1.776 de 9.546 (22%) |
| sobrado | 68 | 0 | 25 (36%) | 15 (22%) | 54 | 60/60 | 1.290 de 4.073 (35%) |
| loja | 28 | 0 | 10,3 (37%) | 2,2 (8%) | 17 | 60/60 | 319 de 1.683 (45%) |
| oficina (nova) | 5,1 | 0 | 3,1 (62%) | 0,3 | 8 | 57/59 | 14 de 304 (96%) |
| farmácia | 9,3 | 0 | 2,1 (22%) | 1,7 | 8 | 34/60 | 171 de 555 (47%) |
| conveniência | 7,6 | 0 | 1,9 (25%) | 1,4 | 8 | 38/60 | 121 de 453 (55%) |
| posto | 4,8 | 0 | 0,5 (10%) | 0,4 | 3 | 21/59 | 75 de 287 (39%) |
| escola | 4,2 | 0 | 0,7 (16%) | 0,4 | 3 | 34/60 | 18 de 250 (59%) |
| mercado | 4,5 | 0 | 0,5 (10%) | 0,1 | 3 | 23/60 | 57 de 271 (50%) |
| igreja | 4,2 | 0 | 0,05 | 1,0 (23%) | 2 (forma 5) | 3/60 (forma 39/60) | 123; 14 formas (84%) |
| banco (novo) | 3,6 | 0 | 0,02 | 1,0 (28%) | 2 (forma 4) | 1/58 (forma 33/58) | 189; 25 formas (72%) |
| galpão | 1,4 | 0 | 0,7 (52%) | 0,15 | 6 | 17/28 | 9 de 83 (95%) |
| hospital | 1,3 | 0 | 0,07 | 0,02 | 2 | 4/50 | 25 de 77 (74%) |
| torre | 40 (com metrópole) | 0 | 81% | 10% | 53 | 19/19 | 66 de 763 (90%) |
| edifício | 103 (com metrópole) | 0 | 82% | 10% | 85 | 19/19 | 195 de 1.956 (85%) |
| feira (nova) | 0,72 | 0 | 0 | 0,02 | 1 | 0/35 | 41 de 43 |

**Os moldes** (o que o código fixa e o que isso dá em 10 km):

| molde | o que varia no código | medido |
|---|---|---|
| o arranjo do posto | 4: a loja de um lado (Estabelecimentos.java:273), a oficina em 65% (:344), o totem do outro lado (:373); a cobertura sempre na frente, no meio | 287 vistos: 77, 77, 46 e 87 nos 4 arranjos; o mesmo arranjo 2,2 vezes por 10 km, em 46 de 59 caminhadas, até 5 vezes |
| o kit da vila | a ordem fixa (igreja 80%, mercado 90%, escola 85%, delegacia 60%...) e 1 + raio/45 vagas (PlantaDaVila.java:311-313) | nas 301 vilas: igreja 78%, mercado 84%, escola 76%, as três juntas 50%; 47 kits, os 5 mais comuns = 61%; o mesmo kit em duas vilas da mesma caminhada em 41 de 60 (até 6 vilas) |
| a planta da vila | a grade alinhada ao mundo, a cruz no centro, a praça quadrada de 19 × 19 (PlantaDaVila.java:47), o quarteirão de 32 a 40 (:109) | 100% das vilas |
| o bloqueio militar | a concertina, a chicana, o caminhão, o jipe (85%), o blindado (40%), os ninhos (BloqueiosMilitares.java:285-303 e :332-388); o acampamento de 1 ou 2 barracas | 17 vistos, 5 formas; 15 com acampamento (88%); nunca 2 iguais na mesma caminhada (0,28 por 10 km) |
| o bloqueio policial | 3 arranjos (Bloqueios.java:51), 2 ou 3 viaturas, a fila de 0 a 2 | 95 vistos: V 48, linha 25, de lado 22; 22 composições; o mesmo arranjo 0,32 vez por 10 km |
| o centro da rotatória | 6 (Rotatoria.java:85) | 20 vistos, 6 tipos; nunca 2 numa caminhada |
| a base, o distrito, o presídio, o aeroporto | 3 portes; 2 a 5 lotes de 4 tipos e o armazém; 1 desenho; 2 classes | até 1 por caminhada: a repetição deles é além dos 10 km |

**Os veículos** (210 por 10 km): **idêntico**, 0 repetidos; **gêmeo**, 26 repetidos por caminhada (12,6%), em todas; o gêmeo mais repetido
aparece 4,0 vezes em média (até 7), e é quase sempre o hatch ou o sedã branco, prata ou preto, de ferrugem pouca ou média, de rodas, sem
acessório; **parecido**, 140 (67%), até 26. Os tipos: hatch 22%, sedã 17%, moto 14,6%, picape 8,9%, bicicleta 8,6%, picape dupla 7,4%, van
5,6%, caminhões 11,1%, ônibus 2,3%, polícia 1,7%, ambulância 0,4%, bombeiro 0,1%. As cores (Frota.java:54-55, Pinturas.java:33): branco 30%,
prata 22%, preto 20%, cinza 16%, azul 3,9%, vermelho 3,6%, verde 2,0%, laranja, rosa e roxo 0,4–0,5% cada. A pose: de rodas 83%, de lado 15%
(as motos deitadas e as bicicletas), capotado 1,1%, na diagonal 0,4%. **Os acessórios que já existem:** a moto com baú 25,0% (457 de 1.831;
TipoDeCarro.java:93) e a carenagem 15,5%; a bicicleta com garupa 38% e cesta 22% (:98); a picape dupla com santo-antônio 46% e capota 18% (:53);
o caminhão-baú com carga 49%; o caminhão aberto com caixotes 20%, tambores 22% e lona 16%.

**Os cômodos** (~830 por 10 km; 40 caminhadas; o repetido é o cômodo cujo arranjo, kit ou conjunto já apareceu na mesma caminhada):

| ambiente | por 10 km | arranjo | kit | conjunto | conjuntos no acervo |
|---|---|---|---|---|---|
| quarto | 162 | 0,1 | 53 (33%) | 86 (53%) | 254 em 6.480 |
| escritório | 118 | 0,3 | 17 (14%) | 77 (65%) | 282 em 4.707 |
| sala | 110 | 0 | 16 (15%) | 39 (35%) | 701 em 4.413 |
| cozinha | 90 | 0 | 49 (55%) | 72 (80%) | 95 em 3.605 (o mais comum: 20%) |
| quitinete | 85 | 0 | 15 (18%) | 36 (43%) | 255 em 3.392 |
| banheiro | 61 | 6,4 (10%) | 58 (95%) | 58 (95%) | 3 em 2.455 |
| enfermaria | 58 | 0,4 | 23 (38%) | 42 (71%) | 84 em 2.338 |
| sala de aula | 45 | 0,7 | 15 (33%) | 31 (67%) | 25 em 1.814 |
| vendinha / loja de roupa / farmácia / igreja | 16 / 10 / 10 / 9 | 0 | até 1,2 | 41–54% | 54 / 33 / 21 / 12 |

O arranjo exato quase nunca se repete (só o banheiro de 3 peças); o que se repete é o **conjunto**: a cozinha é fogão, geladeira, pia, mesa e
cadeiras (o conjunto mais comum, 728 das 3.605); o banheiro tem só 3 conjuntos (a privada; a privada e a pia; os três). É o terreno da
decoração 2.

## 4. Os maiores repetidores (o quanto o jogador nota × o custo de corrigir)

| # | repetidor | o número | nota | custo | onde |
|---|---|---|---|---|---|
| 1 | o arranjo do posto | 4 arranjos; 2,2 repetições por 10 km (78% das caminhadas, até 5) | alta: o jogador para em cada posto | baixo: um desenho de 130 linhas | Estabelecimentos.java:261-390 |
| 2 | o kit da vila | igreja + mercado + escola em 50% das vilas; o mesmo kit 1,1 vez por 10 km (68%, até 6) | alta: os marcos de toda vila, a cada 2 km | baixo-médio: a ordem e as chances fixas | PlantaDaVila.java:311-343 |
| 3 | os moldes do comércio de rua | oficina 62% de silhuetas repetidas (14 silhuetas), galpão 52% (9), loja 37%, conveniência 25%, farmácia 22% | média-alta: ~50 por 10 km | baixo: a oficina é de 16/10/2026 | PrediosDoComercio.java:275; Estabelecimentos.java:143 e :1195 |
| 4 | o conjunto dos cômodos | cozinha 80%, banheiro 95%, enfermaria 71%, sala de aula 67%, escritório 65%, quarto 53% | média: em toda casa saqueada | médio: é a decoração 2 | Interiores (as receitas) |
| 5 | as cenas da estrada | batido no poste 7,8, virado 5,9, engarrafamento 5,5 por 10 km, sempre na mesma composição | média | baixo | NoPoste, Frota (a fila) |
| 6 | as torres e os edifícios | 81–82% de silhuetas repetidas; até 53 e 85 iguais numa caminhada | alta de longe, mas só em 1/3 das caminhadas | médio-alto: a queda na metrópole lê o desenho cru deles | PrediosDaMetropole.java:35 e :290 |
| 7 | os estabelecimentos grandes | escola 18 silhuetas, hospital 25, mercado 57; igreja 14 formas (23% repetidas) | média | médio: um desenho cada | Estabelecimentos.java:399, :502, :733, :1012 |
| 8 | o carro gêmeo | 12,6% dos veículos; o mais repetido 4 vezes por 10 km (até 7) | baixa-média: é o trânsito de verdade | baixo: as variações raras já mexem aqui | Frota, Pinturas |
| 9 | o bloqueio militar | 5 formas em 17, o molde fixo | média (a ressalva 3 do dono), mas 0,28 por 10 km | baixo | BloqueiosMilitares.java:332-388 |
| 10 | a planta da vila | 100%: a grade alinhada, a cruz, a praça de 19 × 19 | alta | alto: a grade é a base dos lotes, dos carros, da sinalização, dos bloqueios e do lixo | só variar o que não mexe na grade (o miolo da praça, a falta dela) |
| — | casas e sobrados | 37% de silhuetas repetidas, 0,18 par de fachadas | baixa (o fundo) | médio | Arquiteto (casa, sobrado) |

## 5. O medidor de repetição (a proposta)

**O que é.** Uma conta pura no mod dev, no pacote `com.devilsden.dev.variedade` (o dev já depende de todos os mods e nunca entra no pack),
com duas portas: o teste `VariedadeTest` (os mundos 11 e 22 no relevo calibrado) e o comando `/dd variedade [caminhadas] [km]` (o mundo do
jogo, pelo `Rodovias.de`, a partir do jogador: o relatório no chat e no log; `/dd variedade circulo [raio]` para o censo). Ele amostra como
as sondas: as caminhadas de 10 km pelas rodovias, as vistas de 160, 64 e 512, os círculos de 5 km; conta por família; tira as assinaturas
(seção 1); e devolve as contagens (a média, o p90, o máximo), os distintos por nível, a maior multiplicidade, as caminhadas com repetição e
as checagens. Nenhuma checagem é de tempo (a lição de ontem: o `QuedasNaMetropoleTest.oCusto` e o `AvioesBaseTest` caem com a máquina
carregada); o custo só é impresso.

**Os limites a cravar no `VariedadeTest`:**

| tipo | limite | hoje |
|---|---|---|
| duro, em toda caminhada | 0 estruturas com o desenho cru idêntico; 0 obras idênticas (bases, lotes, acampamentos) | 0 |
| duro | 0 veículos com a ficha idêntica | 0 |
| duro | no máximo 1 par de fachadas iguais, e só casa ou sobrado | máx 1 par (9 de 60) |
| duro, a até 512 | base, aeroporto, presídio, distrito, queda fora, queda na metrópole: até 1; pista de terra, bloqueio militar, feira: até 2 | 1, 1, 1, 1, 1, 1; 2, 2, 2 |
| duro | a mesma rara com a mesma forma duas vezes na caminhada: nunca | 0 |
| faixa (média por círculo de 5 km, ±30%: a rara não fica comum nem some) | metrópole 0,7–1,3; base 0,09–0,18; distrito 0,25–0,45; presídio 0,26–0,48; aeroporto 0,12–0,23; queda fora 0,31–0,58; queda na metrópole até 0,10; pista 0,5–0,92; feira 1,0–1,9; bloqueio militar 0,47–0,87 | 0,99; 0,13; 0,35; 0,37; 0,17; 0,45; 0,06; 0,71; 1,48; 0,67 |
| faixa (por 10 km de estrada) | postos 3–7; bloqueios policiais 1–2,5; batidos no poste até 10 | 4,8; 1,6; 7,8 |
| catraca (não piorar; quem melhora aperta o número no mesmo commit) | as linhas abaixo | — |

| catraca (repetidos ÷ vistos, por caminhada) | hoje | meta do pente fino (onda 2) |
|---|---|---|
| o arranjo do posto (repetições por caminhada) | 2,23 | até 0,8 |
| o kit da vila, sem o comércio (repetições por caminhada) | 1,13 | até 0,4 |
| silhueta: oficina / galpão / loja / conveniência / farmácia | 62 / 52 / 37 / 25 / 22% | até 30 / 35 / 30 / 20 / 20% |
| silhueta: escola / mercado / posto / torre / edifício | 16 / 10 / 10 / 81 / 82% | não piorar (torre e edifício até 60% se a onda mexer neles) |
| forma: igreja / banco | 23 / 28% | até 15% |
| o conjunto do cômodo: cozinha / banheiro / enfermaria / sala de aula / escritório / quarto | 80 / 95 / 71 / 67 / 65 / 53% | até 50 / 70 / 50 / 50 / 45 / 40% |
| o veículo gêmeo / o gêmeo mais repetido | 12,6% / 7 | até 13% / 6 |

**Como ele vê as frentes novas.** Cada frente entrega a sua **fonte** (a interface `variedade.Fonte`: a família e, num retângulo, o que
existe, com o lugar, o rótulo e as assinaturas), num arquivo dela. A lista `variedade.Fontes` nasce com **uma linha reservada por frente**,
cada uma devolvendo nada até a dona preenchê-la: ninguém disputa a mesma linha no merge (a lição das duas frentes que fizeram a mesma
`Lona`). As reservas:

| fonte (nome reservado) | dona | o que conta | a assinatura |
|---|---|---|---|
| `lixo` | o lixo | as lixeiras de casa por lote, as caçambas por quarteirão, o lixo novo por coluna de calçada e de pista | o tipo e o estado |
| `aterro` | o lixo | os aterros (família rara, a até 512) | a obra (o hash) e a forma |
| `postes` | a rede elétrica | os postes (o estado, o material) e os vãos (o fio esticado, caído ou nenhum) | o estado do vão |
| `rede` | a rede elétrica | as torres, as linhas, as subestações da cidade e do distrito | a obra e a forma |
| `vidro` | o vidro | as janelas por estado (inteira, rachada, furada, estourada) e as formas da quebra | a forma; os distintos por fachada |
| `decoracao2` | a decoração 2 | os móveis novos por ambiente | o kit e o conjunto do cômodo |
| `veiculos_raros` | os veículos raros (e o caminhão de lixo) | cada variação, pelo rótulo | o gêmeo + o rótulo |
| `integracao` | a integração | o par veículo + peças ou móveis | o rótulo |

O que ele já vê sem fonte nova: as estruturas pelas plantas (`Rodovias.plantasPerto`, Rodovias.java:833), os veículos pelo
`Estacionar.veiculosDoChunk`, os cômodos pelo `Interiores.de` (Interiores.java:61), o lixo de hoje pelo `LixoNasRuas.doChunk`, os postes
pelo `PostesDeLuz.doTrecho`. Nas correções, ele confere que a frequência não mudou: os bloqueios militares (0,28 por 10 km, 88% com
acampamento) e as peças soltas (as candidatas por 10 km a ±20% das de hoje).

**O que ele não vê:** a luz, a textura e o modelo (a peça "preta genérica" é das fotos); o que o chunk recusa no mundo (ele conta as peças
candidatas, não as postas); o save reaberto (ele é conta pura; as fotos de prova continuam só em mundo novo,
[[../../../aprendizados/foto-de-mudanca-so-em-mundo-novo]]). A palavra final é a foto.

## 6. O orçamento de saturação da atualização

Os números são a meta de cada frente (o **alvo**) e o que o `VariedadeTest` reprova (o **teto**). A conta das variações raras: com λ por
10 km, a mesma duas vezes na caminhada sai em 1 − e^(−λ)(1 + λ) das caminhadas (λ = 0,4 dá 6%; λ = 1, 26%).

| item novo | onde | alvo | teto |
|---|---|---|---|
| lixeira de casa (o cesto de metal na frente) | casas e sobrados com quintal na frente (227 por 10 km hoje) | 35% dos lotes | 55%; nenhuma rua de 6 casas ou mais com todas; nunca 4 seguidas |
| caçamba verde pequena | calçada e pista onde há comércio (~58 prédios de comércio por 10 km) | 1 para cada 4 a 6 prédios de comércio (~10 por 10 km) | 1 por lado de quarteirão; 15 por 10 km |
| o caminhão de lixo | ruas das cidades (um veículo raro) | λ 0,3 por 10 km | λ 0,8 |
| o aterro sanitário | fora da cidade | a chance dos dados reais (o estudo do lixo): com p aterros por cidade, p × 12,6 por círculo de 5 km e p × 5,3 por 10 km de estrada; com p de 1 em 9, seriam 1,4 por círculo, mais comum que o presídio | até 1 por caminhada e 0,5 por círculo: acima disso, o aterro serve a uma região (a metrópole e as vilas em volta) |
| o lixo novo espalhado (sacola rasgada, jornal, papel, vidro, garrafa, lata) | calçada e um pouco da pista da cidade | o total com o de hoje até 5% das colunas de calçada (hoje 4,00%); o novo em ~40% dos montes; na pista até 0,5% | 6% da calçada; 1% da pista; nada na rodovia longe das cidades |
| a fiação dos postes | rodovias (1 poste a cada 36 blocos, Estrada.java:89) e ruas | o fio esticado em 50–70% dos vãos de dois postes de pé (hoje só 35% dos postes estão de pé: ~12% dos vãos, ~30 por 10 km); o fio caído em 30–50% dos vãos com um poste caído ou toco | fio esticado com uma ponta sem poste: nunca; poste torto até 10% |
| o poste de madeira (vila) e o de metal (metrópole) | ruas | pelo tamanho da cidade | nenhuma cidade com os dois misturados por acaso |
| a torre de alta tensão e a linha | da subestação de cada cidade para fora | uma linha em 70–85% das cidades; a torre a cada 250–350 blocos | até 1 linha cruzada a cada 2 km de estrada; torre caída até 15%; sem cabo até 30% |
| a subestação da cidade | vilas grandes e metrópoles ("algumas podem não ter") | 60–80% | nunca 100%; 3 arranjos ou mais |
| a subestação da planta industrial | o pedido: "uma subestação própria dentro de cada planta industrial" | 100% (o pedido) | 3 arranjos ou mais (hoje o lote SUBESTACAO sai em 41% dos distritos: 34 de 83, [[../../../arquitetura/15-a-industria]]) |
| o vidro quebrado em formas | janelas e vitrines | as formas trocam parte do "quebrado" de hoje, sem mudar a mistura de cada estado | a forma mais comum até 40% das janelas quebradas de uma caminhada; nenhuma fachada com todas na mesma forma |
| a decoração 2 (os itens complementares) | por ambiente | cada item novo em 20–60% dos cômodos do ambiente; a cadeira do chefe uma por escritório, em 40–70% deles | nenhum item novo acima de 80% dos cômodos (só os que definem o ambiente); a catraca do conjunto (seção 5) |
| a moto com baú de entrega | motos (30 por 10 km) | λ 0,4 (1,3% das motos) | λ 0,8; nome novo (o `bau` existe) |
| a picape com moto na caçamba | picapes (34 por 10 km) | λ 0,4 (1,2%) | λ 0,8 |
| a bagagem presa no teto | hatch, sedã, van, picape dupla (109 por 10 km) | λ 0,4 (0,4%) | λ 0,8 |
| a carga espalhada em volta | caminhões e picapes, mais na rodovia (57 por 10 km) | λ 0,4 (0,7%) | λ 0,8 |
| a bicicleta atrelada (atrás ou em cima) | carros e vans (109 por 10 km) | λ 0,4 (0,4%) | λ 0,8 |
| as variações raras somadas | todos os veículos | ~2 por 10 km (1% dos veículos) | 3 por 10 km (1,5%); a mesma duas vezes em até 10% das caminhadas |
| a integração (a moto tombada na caçamba, a bagagem ao lado do carro, a folha na mesa e no chão) | junto da variação dona | segue a dona | a cena da carga espalhada até 1 por 10 km |
| as correções (os sacos e as barracas; a roda; as peças texturizadas) | bloqueios e carros | a frequência de hoje | ±20% das contagens da seção 2 |

## 7. Divergências achadas e nomes que já existem (a trava de coerência)

- **Os postos:** o [[../../../arquitetura/08-cidades-e-estradas]], "Onde ficam os estabelecimentos" (linhas 339-341), diz "metade de chance"
  na entrada e "um terço de chance a cada 1.600 blocos"; o código diz 60% e 50% (PlantaDaRodovia.java:36-37; o comentário da classe conta a
  subida de 06/10/2026). Este estudo mediu o código (4,8 postos por 10 km). **Qual vale é do dono**; o doc precisa seguir a resposta.
- **O baú da moto:** a "moto com baú de entrega" do item 6 encontra o baú que já existe em 25% das motos (TipoDeCarro.java:93; medido 25,0%).
  Não é raro. A variação nova precisa de outra forma (a caixa de entrega, lisa, sem marca) e de outro nome; ou o dono decide se o de hoje
  fica.
- **"Cada planta industrial":** o pedido de uma subestação por planta pode ser por distrito ou por lote (a metalúrgica, a química, os silos);
  hoje a subestação é um tipo de lote, em 41% dos distritos. Pergunta para o plano.
- **Os nomes tomados** (as frentes novas não podem repetir; o plano reserva os novos): na decoração, `LIXEIRA_DE_POSTE`, `SACO_DE_LIXO`,
  `SACOS_DE_LIXO`, `LIXO_ESPALHADO`, `GARRAFAS_QUEBRADAS`, `PNEU_SOLTO`, `CAIXA_DE_PAPELAO`, `PAPELADA`, os `_NA_LAJE` e `PILHA_DE_PNEUS`;
  nas Ruínas, as peças `VIDRO_QUEBRADO_X` e `VIDRO_QUEBRADO_Z`, `POSTE`, `LUMINARIA`, `TOCO_DO_POSTE`, os blocos do poste (o poste, o caído,
  o torto, as peças das juntas), a `Lona` e a `LonaDaFeira`; nos Carros, o `PECA_PNEUS_EMPILHADOS` e os acessórios `bau`, `carga`,
  `bagageiro`, `cesta`, `garupa`.
- **O que já existe e as frentes novas estendem:** o lixo cobre 4,00% das calçadas (LixoNasRuas.java:20; ~16 montes por 100 m de rua); a
  rodovia já tem os postes com o estrago (PostesDeLuz.java:17, :42, :200: 31% inteiros, 25% tocos, 20% caídos, 20% sumidos, 3,5% batidos).
  A rede elétrica parte desses postes (a fiação), não de um poste novo.

## 8. O fim: os arquivos do medidor, o tamanho e o que a onda 2 corrige primeiro

**Os arquivos** (proposta; o esqueleto, com as fontes reservadas, os duros e as faixas de hoje, entra no começo da onda 1, antes das
frentes; as catracas e as metas, no pente fino da onda 2):

| arquivo | o quê | linhas |
|---|---|---|
| `mods/dev/src/main/java/com/devilsden/dev/variedade/Caminhadas.java` | as caminhadas, as vistas e os círculos (das sondas) | ~200 |
| `.../variedade/Assinaturas.java` | estrutura, obra, veículo e cômodo, nos níveis da seção 1 | ~250 |
| `.../variedade/Fonte.java` e `Fontes.java` | a interface e as linhas reservadas por frente | ~80 |
| `.../variedade/Medicao.java` e `Relatorio.java` | as contagens, os distintos, o censo, os limites e o texto | ~400 |
| `mods/dev/src/main/java/com/devilsden/dev/ComandosVariedade.java` (e a linha no `DevilsDenDev`) | o `/dd variedade` | ~120 |
| `mods/dev/src/test/java/com/devilsden/dev/VariedadeTest.java` | os duros, as faixas, as catracas e os orçamentos | ~300 |
| `mods/dev/build.gradle` | o `testImplementation` da saída de teste das Ruínas (o relevo), como no `mods/carros/build.gradle` | 1 |
| `mods/ruinas/.../cidade/Arquiteto.java` | o `desenhoCru` público (hoje do pacote, :128), para o dev ler o desenho sem o estrago | 1 |
| `docs/arquitetura/05-ferramentas-de-teste.md` | o comando e o teste | — |

**O tamanho:** ~1.350 linhas, quase todas portadas das três sondas desta fase; o teste roda em ~2,5 min (80 + 44 + 28 s medidos, com a
máquina dividida com as outras frentes). Pela tabela de [[estimar-custo-antes]]: um trio de tarefa média, **0,9 a 1,6 M tokens e 2 a 3 h**.

**O que a onda 2 corrige primeiro**, pela razão nota ÷ custo da seção 4:
1. **o posto:** de 4 para 8 arranjos ou mais (a cobertura de lado, a loja na frente, duas coberturas, o posto de caminhoneiro com o pátio,
   o posto pequeno de uma bomba), sem mudar onde ele nasce;
2. **o kit da vila:** a ordem e as chances sorteadas por vila (uma "vocação": a da estrada, a da igreja, a da feira, a da escola), nenhuma
   vila com o mesmo kit da vizinha;
3. **a oficina, o galpão e a lojinha:** 2 a 3 corpos cada (o recuo, a meia-água, a oficina embaixo do sobrado);
4. **as cenas da estrada:** o batido no poste e a fila com composições diferentes (o poste caído em cima do carro, dois carros, a fila nas
   duas faixas);
5. depois, as torres e os edifícios (o mais caro: a queda na metrópole lê o desenho cru deles) e os estabelecimentos grandes. Os cômodos são
   da decoração 2, a frente própria da onda 2, com a catraca do conjunto.

Vizinhos: [[../../01-capitulo-1-ambientacao]] · [[../../../arquitetura/05-ferramentas-de-teste]] ·
[[../../../aprendizados/o-detalhe-de-todos-vira-padrao]] · [[nada-com-cara-de-padrao]] · [[estimar-custo-antes]]
