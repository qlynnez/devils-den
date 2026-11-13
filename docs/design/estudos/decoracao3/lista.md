# A lista da decoração parte 3 (o que entra no jogo)

atualizado: 13/11/2026
cobre: a lista executável da decoração parte 3 (o pedido do dono de 17/10/2026): as 10 pendências da atualização de variação que o dono aprovou; os 289 itens aceitos no [[julgamento-1]] (279 decorações e 10 capacidades), agrupados por área e, dentro dela, por tipo de trabalho, cada um com o id, o nome, a frente que faz, a ficha, o onde, a raridade, as variações e a prioridade; as 11 bases (as capacidades sem id que os itens pedem); os desenhos compartilhados; as perguntas ao dono com o padrão; a estimativa do custo; e a execução em 4 ondas com o mapa de quem é dono de que arquivo. Só leitura e este arquivo: nada foi rodado (a máquina do dono estava renderizando um vídeo). Em 18/10/2026: as respostas do dono às 13 perguntas (a seção 5), os acréscimos delas (a seção 1.1) e os itens sem as restrições que o agente tinha inventado ([[sem-restricoes-inventadas]]); o plano da onda 1 em [[plano-onda1]]

**O pedido do dono** (17/10/2026, [[../../01-capitulo-1-ambientacao]], "Os cortes da variação e a decoração parte 3"): a lista de tudo o que
entra na parte 3, que "é justamente o que vai ser seguido, riscado e executado no próximo passo"; e, dos cortes da variação, "Sim, nós podemos
fazer todos esses pontos", para "a próxima vez que a gente tiver os recursos do computador à disposição". **Tudo o mais aqui é proposta do
agente**, para o dono revisar.

**Como ler uma linha.** `- [ ] **A** ` + o id + ` — o nome · **1D** · [EM 1]`: a prioridade; o id (sem acento, no fim do enum do dono dele);
o nome; a frente que faz (a seção 7); a ficha da equipe, com o detalhe que não coube aqui (EM [[ideias-emergencia]], MI [[ideias-militar]],
SA [[ideias-saude]], AE [[ideias-aeroporto]], IN [[ideias-industria_mineracao]], RU [[ideias-rua_mobilidade]], CO [[ideias-comercio_casa]],
LA [[ideias-lacunas]]; o número é o da ficha no arquivo). Embaixo: o onde e a raridade; as variações (as dos itens fundidos já estão aqui,
com o nome do fundido); o que precisa antes.
- **A prioridade** (a proposta do agente sobre a nota do juiz): **A** = a nota 5, mais o que um item A não dispensa; **B** = a nota 4; **C** =
  a nota 3, o complemento e o primeiro a cortar. São 10 as promoções, cada uma diz por quê na linha: 6 de B para A e 4 de C para B. O corte
  só reduz: nunca tira inteiro o que o dono nomeou (a regra da crítica da variação, ponto 1).
- **Os sinais:** ⚑ o objeto que o dono pediu (o corte não tira); ◆ muda um desenho ou uma receita de hoje (a digital muda de propósito, com a
  prova do limite; o dono decide pelas fotos); **?N** depende da pergunta N ao dono (a seção 5, cada uma com o padrão); **base N** a
  capacidade sem id que o item pede (cada base é uma linha, na área de quem mais a usa; não conta entre os 289).
- **As regras firmes valem em toda linha** (as do dono; ele tirou em 18/10/2026 as que o agente tinha inventado:
  [[sem-restricoes-inventadas]]): nenhuma letra nem nome de marca (os números pintados e pichados valem em qualquer lugar, e o STOP); arte
  16 × 16 por código; sem água gerada (os móveis secos); sem fogo nem lava (só o queimado estático); nada aceso; sem mob comum; sem os
  minérios do jogo (o minério de ferro empobrecido é a exceção, só nas estruturas); a lore intocada; as armas visíveis, as silhuetas, os
  esqueletos e os ossos do raio-X valem; nada se mexe ainda (as animações por último); nada com cara de padrão (cada detalhe é uma chance); o raro
  fica raro (cada item em 20 a 60% dos cômodos do ambiente dele, até 80% só o que define o cômodo; a cena com λ ≤ 0,5 por caminhada de
  10 km, no máximo uma por prédio); cada item só nos ambientes da lista dele.
- **Os números das linhas** (as chances, os tamanhos) são proposta das equipes, de 17/10/2026; nenhum foi medido. A medida é da frente que
  faz, no teste dela e no medidor.

## 1. Pendências da variação (aprovadas pelo dono em 17/10/2026)

Os cortes da atualização de variação ([[../variacao/plano]] §5.2, §6.2 e §6.3; [[../variacao/auditoria]]; o [[inventario]] 5.4). Não contam
entre os 289. Todas A, todas na onda 1, com os nomes que o plano da variação já reservou (§9).

- [x] **A** o kit da vila, a "vocação" de cada vila (o `SAL_VOCACAO`, os canais 2060 a 2079: reservados) · **1R** · [plano §6.3 C] ◆
  A ordem e as chances sorteadas por vila: a da estrada, a da igreja, a da feira, a da escola; nenhuma vila com o kit da vizinha; a igreja, o
  mercado e a escola continuam comuns (±15 pontos dos 78, 84 e 76% de hoje). A meta: o mesmo kit ≤ 0,4 por caminhada (era 1,13). Em
  `cidade/PlantaDaVila`, com o `PlantaDaVilaTest` e a prova do limite nas digitais das vilas e no `HASH_DOS_DESENHOS` (só os prédios do kit
  mudam). O plano estimou ~0,3 M. As fotos: três vilas de vocações diferentes. O `coreto` (onda 3) usa a vocação.
- [x] **A** o carro partido ao meio (a `PECA_METADE_DIANTEIRA` e a `PECA_METADE_TRASEIRA`; o sal `0xCA77_0044L`: reservados) · **1C** · [plano §5.2]
  O sedã cortado por uma função do lab, em 2% dos batidos de frente da rodovia: λ ≈ 0,15 por 10 km (teto 0,3). Não existe no código
  (conferido em 17/10/2026). As PECA na ordem do plano §9.2 (depois das peças da 1V, antes do `JIPE`: o tipo é salvo pelo nome); o
  `RodoviasDeAntesTest` com a prova do limite (só os trechos com as metades mudam).
- [x] **A** o caminhão de lixo no aterro (o `NoAterroSanitario`, o sal `0xCA77_0043L`: reservados) · **1C** · [plano §5.2]
  1 a 3 caminhões de lixo na rampa e na frente de trabalho do aterro sanitário, lendo o `residuos` das Ruínas (já no main). O da rampa pede o
  corpo inteiro inclinado (o Mecanismo de hoje inclina só os truques, até 20 graus): na onda 1, só o da frente de trabalho, no plano; o da
  rampa com a base 9 (onda 3). Conta na fonte `veiculos_raros` do medidor (o caminhão de lixo tem a catraca de 0,55 por caminhada).
- [x] **A** `buffet` — o balcão térmico do "por quilo", as cubas vazias e o vidro de proteção · **1D** · [EVD B3]
  Onde: o restaurante (1 em 2), o refeitório; em fileira, as vizinhas emendam · Os estados de hoje (inteiro, gasto); nada quente, nada aceso.
  No fim do `Mobilia`.
- [x] **A** `maca` — a maca de rodas, com o lençol · **1D** · [EVD B3]
  Onde: a recepção e o corredor do hospital, os bombeiros · às vezes. Os estados de hoje. É a maca do `corredor_lotado` e do
  `socorro_na_marquise` (onda 2); não é a `maca_de_lona` nem a `maca_de_exame`.
- [x] **A** `tv_no_suporte` — a TV de tubo presa no alto, apagada · **1D** · [EVD B3]
  Onde: o bar, a lanchonete, a recepção do hospital, o refeitório, a praça de alimentação (o CIMA, desenhada no alto) · às vezes. A espera do
  terminal entra com os `ambientes_do_aeroporto`.
- [x] **A** `colchao_no_chao` — o colchão largado no chão (2 px) · **1D** · [EVD B3]
  Onde: o quarto, a sala, a quitinete, a cela · raro. É o colchão da `cena_bota_fora` (em pé), da `cena_abrigo_no_metro`, da
  `partida_as_pressas`, dos `pertences_largados` e da `teresa` (o dobrado na concertina): as formas em pé e dobrada nascem aqui.
- [x] **A** `tanque_de_lavar` e a ÁREA DE SERVIÇO (o ambiente `AREA_DE_SERVICO`, reservado) · **1D** · [EVD B3]
  A cara nova: o cômodo pequeno colado na cozinha, ou o canto dela, com o tanque, a máquina de lavar, o varal e o cesto de roupa de hoje. O
  tanque define o cômodo (até 80%). Seco. O id é `tanque_de_lavar` ("tanque" já é o da indústria).
- [x] **A** a cena do teto caído (uma entrada nova no `Interiores.Cena`; o nome a registrar na fase 0) · **1D** · [EVD B5]
  Debaixo do buraco do teto (o `Comodos` já acha), o entulho e os móveis tombados e gastos, em metade dos buracos; o `SAL_CENAS`; no máximo
  uma por prédio; λ ≤ 0,5 por caminhada.
- [x] **A** a cena da última rodada (uma entrada nova no `Interiores.Cena`) · **1D** · [EVD B5]
  As garrafas e os copos em todas as mesas do bar (a variante de hoje da `mesa_de_bar`), as cadeiras tombadas, os cacos: 5% dos bares.

EVD é o `estudo-vidro-e-decoracao.md` da variação ([[../variacao/estudo-vidro-e-decoracao]]): B3 os blocos, B5 as cenas.

### 1.1 Os acréscimos das respostas do dono (18/10/2026)

As linhas novas que as respostas da seção 5 pediram ([[../../01-capitulo-1-ambientacao]], "Sem restrições inventadas"). Como as
pendências, não contam entre os 289; todas A, todas na onda 1 ([[plano-onda1]]).

- [x] **A** `minerio_de_ferro_empobrecido` — o minério de ferro empobrecido, a pedra com pouca pinta de ferro · **1M** · [a resposta 6] ⚑
  O bloco novo das Ruínas: "a textura de ferro é reduzida, representando pouca quantidade de ferro na pedra". Onde: as bancadas e as pilhas
  da mineradora; a carga da gôndola do trem (a pintura da 1C). Até o dono dizer, nunca nasce sozinho no subsolo: só nas estruturas.
- [x] **A** a carga da gôndola do trem com a cara do minério de ferro empobrecido · **1C** · [a resposta 6] ◆
  O acessório "minerio" da `GONDOLA` redesenhado no `lab/veiculos/gondola.py`, com a mesma chance de hoje (minério 40%, sucata 15%, vazia
  45%): só a arte muda.
- [x] **A** os números pintados: o portão, a ilha da esteira, o túnel e a plataforma do metrô · **1R** · [a resposta 1] ⚑ ◆
  O bloco `numero_na_parede` (os algarismos de 0 a 9 em 2 cores, na parede, nenhuma letra), posto pelo `PrediosDoAeroporto` (o portão da
  sala de embarque, a ilha de cada esteira) e pelo `PlanoDoMetro` (o número da linha no túnel, o da estação na plataforma). O número da
  frota do fora de estrada é pintado no veículo (a 1C); o do colete do mototáxi, no táxi (a 3C); os itens de depois usam o mesmo bloco.
- [x] **A** `berco` — o berço vazio · **1D** · [a resposta 5] ⚑
  Onde: o quarto da casa (o de casal ou o segundo quarto) · raro a ocasional (proposta: 20 a 35% das casas com dois quartos). Variações:
  inteiro, gasto, tombado; a grade com uma ripa faltando; o mosquiteiro rasgado. O `quarto_de_crianca` (3D) o usa.

### 1.2 O acréscimo de 25/10/2026 (o dono, depois do conserto da onda 1)

Não conta entre os 289. Na onda 2, na frente **2A** (o aeroporto por dentro).

- [x] **A** ⚑ o saguão a céu aberto — o saguão do terminal mobiliado mesmo sem o teto · **2A** · [o conserto da onda 1, [[LEIA]]]
  O dono (25/10/2026): "Sim, mobilia o saguão a céu aberto na onda 2." Hoje o `Interiores` não trata como cômodo o saguão que perdeu o
  teto no corte dos andares (5 dos 8 internacionais a até 32.000 blocos na semente 20261003), e o terminal fica sem nenhum balcão de
  check-in. Os móveis do saguão (o check-in, os assentos, o carrinho de bebê, o lixo) gastos pelo tempo; a digital do aeroporto muda com
  a prova do limite (só os saguões sem teto mudam).

## 2. Os números da lista

**Por área** (os 289; as bases à parte)

| área | A | B | C | total | bases |
|---|---|---|---|---|---|
| 3.1 a polícia e o presídio | 1 | 9 | 12 | 22 | 6, 11 |
| 3.2 os bombeiros | 1 | 7 | 8 | 16 | |
| 3.3 os militares e as bases | 1 | 21 | 14 | 36 | 7 |
| 3.4 a saúde | 1 | 12 | 22 | 35 | 1 |
| 3.5 o aeroporto | 4 | 17 | 16 | 37 | 2 |
| 3.6 a indústria e a energia | 3 | 15 | 7 | 25 | |
| 3.7 a mineradora | 5 | 4 | 4 | 13 | 9 |
| 3.8 a rua: o lixo de verdade e os jornais | 3 | 9 | 2 | 14 | 3, 4, 8 |
| 3.9 a rua: a calçada, o ponto e a rua da vila | 1 | 7 | 1 | 9 | |
| 3.10 a mobilidade | 1 | 3 | 2 | 6 | |
| 3.11 o metrô | 3 | 5 | 1 | 9 | 10 |
| 3.12 o comércio | 6 | 5 | 11 | 22 | |
| 3.13 o escritório e o banco | 0 | 2 | 6 | 8 | |
| 3.14 a casa | 2 | 8 | 3 | 13 | |
| 3.15 a obra parada | 0 | 6 | 1 | 7 | |
| 3.16 a praça, a escola e a igreja | 0 | 3 | 6 | 9 | 5 |
| 3.17 a rodovia, a ferrovia e o aterro | 0 | 4 | 4 | 8 | |
| **total** | **32** | **137** | **120** | **289** | **11** |

**Por tipo de trabalho**

| tipo | A | B | C | total |
|---|---|---|---|---|
| capacidade nova de colocação (com id) | 5 | 5 | 0 | 10 |
| estrutura nova (a mineradora e os outros desenhos de blocos) | 5 | 10 | 9 | 24 |
| veículo novo (um tipo novo do Carros, PECA e MAQUINA incluídas) | 3 | 9 | 10 | 22 |
| bloco novo | 8 | 62 | 67 | 137 |
| variante ou estado novo de algo que existe | 7 | 14 | 17 | 38 |
| objeto pequeno (no chão ou em cima de um móvel) | 3 | 17 | 14 | 34 |
| cena (o arranjo de várias peças; a rara diz o λ) | 1 | 20 | 3 | 24 |
| **total** | **32** | **137** | **120** | **289** |

Pela frente que faz: dos 137 blocos novos, 93 são da decoração, 43 das Ruínas e 1 do Carros (o `desencarcerador`); dos 38 estados e
variantes, 12 são de veículos; as 24 estruturas são das Ruínas, menos 1 (a `esteira_rolante_plana`, um arranjo da decoração). **As linhas a riscar: 314** (os 289, as 10 pendências, as 11 bases e os 4 acréscimos das respostas do dono, a seção 1.1). As 10 promoções: a A, as `prateleiras_caidas`, o `britador_primario`, as `pilhas_de_brita`, o
`trecho_de_correia`, a `gondola_ultimos_produtos` e a `caixa_registradora_arrombada`; a B, o `desencarcerador`, os `cunhetes_vazios`, o
`bau_de_brinquedos` e os `brinquedos_no_chao`. O único A fora da onda 1 é o `setores_do_hospital`: vai na onda 2, com os itens que enchem os
setores. A conta por onda e por frente está na seção 7.

## 3. A lista por área

Dentro de cada área, a ordem dos tipos: a capacidade (antes dos itens que dependem dela), a estrutura, o veículo, o bloco, a variante, o
objeto pequeno e a cena.

### 3.1 A polícia e o presídio (22: A 1, B 9, C 12)

#### Capacidade nova de colocação

- [x] **B** `comodos_do_quartel_e_da_delegacia` — os cômodos do quartel e da delegacia · **2A** · [EM 40] ◆
  Os ambientes novos no fim do `Ambiente`: a GARAGEM_DOS_BOMBEIROS, o PLANTAO e o ALOJAMENTO do quartel; o INTERROGATORIO, a SALA_DE_PROVAS e
  o CARTORIO da delegacia; a escolha pelo andar, pela porta de aço e pelo tamanho. Variações: a delegacia de 1 andar (o interrogatório no
  canto da sala grande, no lugar da ilha de hoje) e a de 2, com as salas; o quartel de 2 ou de 3 baias; o do aeroporto. Pede a base 11 (as
  paredes do andar de cima da delegacia ◆). A SALA_DE_PROVAS e o CARTORIO nascem na onda 4, com o `armario_de_provas` e a
  `maquina_de_escrever`. O ALOJAMENTO é pedido também pelos `interiores_da_base`: um nome com a receita pelo tipo do prédio, ou dois (a fase 0
  decide).
- [x] **B** `comodos_do_presidio` — a administração, a revista, a enfermaria e a oficina do presídio · **2A** · [LA 33] ◆ ?7
  Variações: a administração com a diretoria; a revista com o pórtico e o raio-x; a enfermaria (50%); a oficina de marcenaria (as bancadas e
  as tábuas) e a de costura (com a `maquina_de_costura`, onda 4); a sala saqueada na administração. Pede a base 11 (os retângulos publicados).
  A oficina do presídio pede nome próprio (não é a OFICINA do posto); a REVISTA é a mesma do terminal. A ?7 respondida (18/10/2026): vale o código; o corredor, a administração e a sala de revista não ficam vazios.
- [x] **B** base 11 — os pátios e os cômodos que as Ruínas publicam (não conta entre os 289) · **2R** · [julgamento, os contratos novos]
  O retângulo do pátio de trás da delegacia, no molde do `PrediosDoPresidio.patioDosVeiculos`; as baias e o pátio de trás do quartel; os
  retângulos da administração, da revista e dos pavilhões do presídio; as paredes de dentro do andar de cima da delegacia (o
  `Estabelecimentos.delegacia` ◆). Servem: a moto da polícia no pátio, o `patio_de_apreensao`, o `caminhao_na_baia`, a
  `frota_dos_bombeiros`, o carro de treino do `carro_do_teto_cortado`, os `comodos_do_presidio`, os `comodos_do_quartel_e_da_delegacia`.
- [x] **B** base 6 — a variante maior (não conta entre os 289) · **2A** · [julgamento, a variante]
  Subir o `BlocoMovelComVariante.MAXIMO` (hoje 5: a mesa de escritório já usa os 6 desenhos) para o 7º e o 8º desenho da mesa (a
  `central_de_radio` e a `maquina_de_escrever`); a variante num guardado (o `armario_do_soldado`: o `BlocoGuardado` não tem); a variante num
  móvel de dois blocos (a colcha do `quarto_de_crianca`, a cama do `leito_de_uti`). O blockstate de todo móvel com variante muda: conferir
  que os valores de hoje continuam valendo nos saves.

#### Estrutura nova

- [x] **C** `base_comunitaria` — a cabine da polícia na praça · **4R** · [EM 8]
  Onde: a praça, o parque, a avenida · rara. Variações: a cabine de chapa (60%) ou a de contêiner pintado com a farda (40%); a porta fechada,
  aberta ou arrancada; o giroflex inteiro, sem a lente ou caído; as grades arrombadas; tombada, arrancada da base (5%). A peça no desenho da
  PRACA e do PARQUE; a decoração reconhece o cômodo coberto (o PLANTAO).

#### Veículo novo

- [x] **A** `moto_da_policia` — a moto de patrulha (a trail alta), com os batedores ⚑ · **1C** · [EM 1]
  Onde: a frente da delegacia (30%), os bloqueios (35%), o pátio do presídio (15%), a calçada da metrópole (1 em ~150 motos, nunca na vila);
  o pátio de trás (20%) com a base 11 (onda 2); o comboio do M4A3 · ocasional (~4 por metrópole). Variações: o descanso lateral, deitada, o
  cavalete central (a pose nova); a farda da cidade; os alforjes, o bauleto, o para-brisa, o giroflex, a sirene, a antena; o alforje aberto
  ou arrancado, o guidão torto, sem o para-brisa, o pneu no aro; a dupla dos batedores; a pintura de resgate dos bombeiros e a do trânsito.
  O tipo novo no fim do `TipoDeCarro`; a da calçada por sorteio próprio (a Mistura não muda).

#### Bloco novo

- [x] **B** `fita_zebrada` — a fita de isolamento e a interdição do desabamento · **3R** · [EM 5]
  Onde: os bloqueios, a porta da delegacia, o prédio caído · ocasional a rara. Variações: esticada; frouxa; partida, pendurada de um lado;
  caída no asfalto; enrolada no poste; desbotada; o X de duas fitas na porta da delegacia; a interdição com a picape, só com os cavaletes ou
  só a fita caída. Pede a base 7 (o segundo material e as pontas fora dos postes, onda 2); o plano `Bloqueios` escolhe os pares.
- [x] **B** `mesa_de_interrogatorio` — a mesa chumbada com a argola e as algemas · **2A** · [EM 10]
  Onde: a delegacia (o INTERROGATORIO) · ocasional. Variações: só a argola; as algemas abertas presas na argola (30%); a pasta e o copinho; a
  cadeira do lado de lá tombada; a gasta. Não tomba.
- [x] **B** `central_de_radio` — o rádio de base na mesa e a estante dos rádios de mão · **2A** · [EM 12]
  Onde: a delegacia (o PLANTAO), o quartel, a sala de controle; a SALA_DE_RADIO das bases · ocasional. Variações: a variante na mesa (o 7º
  desenho da `mesa_de_escritorio`); a central cheia; os nichos vazios com os cabos soltos; o microfone pendurado até o chão; tombada com os
  rádios no chão; a gasta; a forma militar (os rádios oliva, a chave de Morse) e a saqueada (da `bancada_de_radio`, fundida). Pede a base 6.
- [x] **B** `quadro_de_investigacao` — o mapa da cidade, os alfinetes, as fotos e o barbante · **2A** · [EM 13]
  Onde: a delegacia, o quartel · ocasional. Variações: o mapa só (sem palavra); com os alfinetes; o quadro com as fotos e o
  barbante; meio despencado; rasgado; as fotos caídas no chão; 2 ou 3 emendados (raríssimo). Na parede (o CIMA).
- [x] **B** `riscos_na_parede` — os riscos de contagem na parede · **2A** · [EM 17]
  Onde: a cela (da delegacia e do presídio); as marcas de altura na casa (da `riscos_na_parede` das lacunas, fundida) · ocasional.
  Variações: poucos; a parede cheia; com o desenho riscado (o sol, a casinha); a contagem riscada (o X); a giz, a carvão; apagados pela
  metade. Na parede, sem colisão; risco não é letra.
- [x] **C** `armario_de_provas` — o armário-gaiola de tela com os sacos de provas · **4S** · [EM 9]
  Onde: a delegacia (a SALA_DE_PROVAS) · ocasional. Variações: cheio e fechado; arrombado (a tela rasgada, os sacos no chão em volta);
  vazio; tombado de frente (só na sala saqueada). Pode ser o guardado da delegacia. As armas apreendidas podem aparecer nos sacos (o dono, 18/10/2026).
- [x] **C** `espelho_falso` — o vidro espelhado escuro do interrogatório · **4S** · [EM 11]
  Onde: a delegacia (o INTERROGATORIO) · ocasional. Variações: inteiro; trincado (a rachadura da vidraça da 2G); estilhaçado; a moldura
  torta, pendurada por uma ponta; de 1 a 3 blocos emendados (a lógica da longarina).
- [x] **C** `canto_da_identificacao` — a régua de altura e a câmera no tripé · **4S** · [EM 16]
  Onde: a delegacia · ocasional. Variações: só a régua (com os números da altura); a régua com a câmera de frente; o tripé tombado; o tripé sem a câmera;
  a régua descascada.
- [x] **C** `maquina_de_costura` — a industrial e a de pedal · **4S** · [LA 34]
  Onde: a oficina do presídio (comum nela), a loja de roupa, a casa. Variações: a industrial e a de pedal (2 desenhos); a cabeça caída no
  chão; tombada; os retalhos de pano no chão; coberta com um pano. Com ela nasce a oficina de costura dos `comodos_do_presidio`.
- [x] **C** `fita_de_pregos` — o tapete de pregos na faixa · **4R** (+4C) · [EM 4]
  Onde: os bloqueios policiais · ocasional. Variações: esticada atravessando a faixa; meio recolhida; arrastada torta; partida; desbotada;
  o carro da fila parado em cima com os pneus da frente no aro (o `NoBloqueio`, sem mudar o sorteio de antes).

#### Variante ou estado novo

- [x] **B** `camburao` — a picape da polícia com o xadrez na caçamba · **2C** · [EM 2]
  Onde: a frente da delegacia (troca a viatura em 30% delas), os bloqueios (1 em 4), o pátio do presídio (25%), o pátio da delegacia (10%) ·
  ocasional: troca viaturas, não aumenta. Variações: a porta do xadrez fechada, pendurada ou arrancada no chão; com as frestas de ventilação;
  com e sem o santo-antônio e o farol; as 4 fardas; capotado e de lado. O acessório "xadrez" na PICAPE_DUPLA (a chance 0 na ficha, a pintura
  liga).
- [x] **C** `acessorios_da_viatura` — a antena, o farol de busca, o giroflex arrancado, o microfone, o colete · **4C** · [EM 3]
  Onde: as viaturas · comum a rara. Variações: a antena reta, torta ou partida; o farol para a frente ou de lado; o giroflex torto, pendurado
  ou no chão (a peça solta); o microfone só com a porta aberta; o colete no capô, no teto ou no chão. Conferir se a textura de 256 cabe.
- [x] **C** `estados_do_cone_e_do_cavalete` — os cones empilhados, o pisca, o partido, o esmagado · **4R** · [EM 6]
  Onde: os bloqueios, o quartel, o pátio, o porta-malas · ocasional. Variações: a pilha de 2 a 4, tombada, com um cone caído ao lado; o
  cavalete com o pisca inteiro, quebrado ou sem; o cavalete partido; o cone esmagado (no bloqueio da viatura batida). A decoração empresta a
  pilha na garagem.
- [x] **C** `grade_arrombada` — as barras entortadas, a serrada, a porta arrancada · **4S** · [EM 19]
  Onde: as celas de grade · ocasional. Variações: as barras entortadas; a serrada; a porta arrancada no chão; a ferrugem forte nos pontos da
  força. O estado novo na `grade_de_cela` e na `porta_de_cela`.
- [x] **C** `maquina_de_escrever` — a máquina do escrivão (a variante da mesa) · **4S** · [EM 14]
  Onde: a delegacia (o CARTORIO) · ocasional. Variações: com a folha no rolo; sem a folha; coberta pela capa encardida; com ou sem a pilha de
  folhas. O 8º desenho da `mesa_de_escritorio` (pede a base 6).

#### Objeto pequeno

- [x] **C** `bandeja_da_cela` — a bandeja de inox e a caneca · **4S** · [EM 18]
  Onde: a cela · ocasional. Variações: de pé encostada no beliche; virada; só a caneca caída; 2 ou 3 empilhadas; a sacola de roupas dobradas
  ao lado (15%). A bandeja é o mesmo desenho das do `carrinho_de_assadeiras`.

#### Cena

- [x] **B** `patio_de_apreensao` — as motos e os carros apreendidos no pátio de trás · **2C** · [EM 21]
  Onde: o pátio de trás da delegacia (pede a base 11) · ocasional. Variações: só motos (o cemitério de motos); motos e carros; o monte em 2
  alturas com as rodas para o alto; a fileira certinha; meio vazio (3 motos e a mancha de óleo); a viatura velha sem rodas (10%). Um lugar
  novo no Carros, no molde do `NoPresidio`; a moto sem roda vale só aqui.
- [x] **C** `teresa` — os lençóis amarrados da fuga · **4R** · [EM 22]
  Onde: o muro da delegacia, a muralha e a cela do presídio · raríssima. Variações: até o chão; curta (não chegou); partida, o resto
  amontoado no pé do muro; na janela da cela; duas lado a lado; o colchão dobrado sobre a concertina (da `corda_de_lencois`, fundida). O bloco
  de pendurar, sem colisão, no fim do desenho da delegacia e do presídio.

### 3.2 Os bombeiros (16: A 1, B 7, C 8)

#### Estrutura nova

- [x] **B** `sirene_de_alerta` — a sirene da defesa civil no poste · **2R** · [EM 32]
  Onde: a torre do quartel, a praça, a rotatória · rara. Variações: as 4 cornetas; 3, com uma caída no pé do poste; o cogumelo; o poste
  torto; caído com a cabeça no chão; a caixa de comando aberta, os fios cortados. Muda e apagada. A cabeça e a caixa são blocos novos; a
  reserva na `Sinalizacao` (como a do semáforo) e a peça no desenho da torre.

#### Veículo novo

- [x] **C** `auto_escada` — o caminhão da escada mecânica e o resgate na janela · **4C** · [EM 36]
  Onde: o quartel da metrópole, a rua · rara a raríssima. Variações: a escada recolhida; as sapatas baixadas; erguida até a janela
  (raríssimo); erguida e torta; partida, os lances na rua; com e sem o cesto. A erguida passa do RAIO de 10 m dos veículos: pede a base 9 (a
  exceção) ou a escada em peças; a recolhida cabe. A fuligem da janela é o concreto queimado de hoje.

#### Bloco novo

- [x] **A** `hidrante_de_coluna` — o hidrante de calçada · **1R** (+1C) · [EM 33]
  Onde: as calçadas · comum na avenida. Variações: inteiro; desbotado; sem as tampas (a corrente pendurada); torto, batido (1 em 4 com o
  carro encostado: o `NoPoste` aceita o hidrante como alvo); arrancado, deitado com o toco; branco ou prata (5%); a ferrugem 1 a 3. Seco. A
  reserva na `Sinalizacao`.
- [x] **B** `epi_de_prontidao` — o cabideiro aberto e as botas com a calça arriada · **2A** · [EM 23]
  Onde: a garagem do quartel, do lado da baia, nunca dentro · ocasional. Variações: o cabideiro cheio, meio vazio, vazio ou tombado; o kit
  inteiro, com uma bota tombada, com o casaco jogado; a fila de 2 a 4 kits. A farda vazia. Pede a GARAGEM; as botas no módulo do calçado.
- [x] **B** `roupa_de_protecao_quimica` — a roupa de produtos perigosos e o contador de radiação · **2A** · [EM 25]
  Onde: a garagem do quartel · rara. Variações: pendurada; caída amontoada, o visor para cima; rasgada; duas lado a lado; o cabide vazio com
  o contador sozinho; a laranja. O contador mudo.
- [x] **B** `desencarcerador` — as ferramentas hidráulicas de resgate · **2C** · [EM 26] (nota 3, sobe a B: o `carro_do_teto_cortado` usa)
  Onde: o resgate da rodovia; a garagem do quartel (a decoração empresta) · rara. Variações: o alargador; o cortador; o conjunto com a
  motobomba (2 blocos); desbotado; na bancada de ferramentas. Mora no Carros, como a mala (o Carros não lê a decoração).
- [x] **B** `poste_de_descida` — o cano de latão, o furo na laje e o tapete · **2R** · [EM 28] ◆
  Onde: o quartel · ocasional. Variações: inteiro; arrancado (o cano deitado no chão da garagem e o furo aberto em cima: o jogador pode
  cair); o furo tapado com as tábuas mortas; só o tapete (a decoração); o guarda-corpo torto. O desenho dos bombeiros abre o vão na laje.
- [x] **C** `suporte_de_epr` — os cilindros e as máscaras de respiração · **4S** · [EM 24]
  Onde: o quartel · ocasional. Variações: cheio (3); com 1 ou 2 lugares vazios; um conjunto caído na frente; o visor trincado; o cilindro
  solto rolado no chão (20%).
- [x] **C** `escada_prolongavel` — a escada de bombeiro no suporte, encostada ou caída · **4R** · [EM 27]
  Onde: a torre de treino; a garagem (emprestada) · ocasional. Variações: 1 ou 2 no suporte; a de alumínio ou a de madeira; caída; um degrau
  quebrado; dobrada. Bloco das Ruínas (a torre é ao ar).
- [x] **C** `mangueiras_e_corda_da_torre` — o que pende da torre de treino · **4R** · [EM 31]
  Onde: a torre de treino · comum nela. Variações: 1 a 3 mangueiras; uma caída amontoada no pé; a corda inteira, partida ou enrolada no
  chão; duas cordas; nada (30%). A arte da mangueira é a da `mangueira_enrolada` de hoje.
- [x] **C** `abrigo_de_mangueira` — a caixa de incêndio de parede · **4S** · [EM 34]
  Onde: os prédios comerciais e públicos; o metrô (pelo `metro_na_decoracao`); a indústria (pelo pós-passe do `galpao_pela_planta`) ·
  ocasional. Variações: fechado; o vidro quebrado; aberto e vazio; a porta arrancada no chão; a mangueira meio para fora; com o acionador;
  desbotado. Seco. Na parede (o CIMA).

#### Variante ou estado novo

- [x] **B** `carro_do_teto_cortado` — o carro de treino e o resgate interrompido · **2C** · [EM 39]
  Onde: o pátio de trás do quartel (pede a base 11), a rodovia, o pátio de apreensão · rara a raríssima. Variações: o teto ao lado, virado
  ou jogado no acostamento; só as portas tiradas; o de treino sobre os pneus ou os tambores; o resgate com ou sem o caminhão, com o
  `desencarcerador` e os cones; de lado. Uma variação nova no `Variacoes` (o hatch e o sedã), a peça do teto no `JuntoDosCarros`, a cena da
  rodovia por sorteio próprio na Frota.
- [x] **C** `frota_dos_bombeiros` — o auto-tanque, o auto-resgate e a picape de comando · **4C** · [EM 35]
  Onde: o quartel (as baias da base 11), a interdição, o resgate · ocasional. Variações: as 3 pinturas sobre o tanque, o baú e a picape
  dupla; com e sem o giroflex; a caçamba vazia ou com a caixa; a persiana do resgate aberta; o verde-limão (10% das cidades). A chama do
  `lab/veiculos/bombeiro.py` vai para o gerador.
- [x] **C** `persianas_abertas` — os compartimentos abertos do caminhão de bombeiro · **4C** · [EM 37]
  Onde: o caminhão de bombeiro · ocasional. Variações: 1 aberta; 2 a 4 de um lado; todas; cheio; vazio; o que caiu no chão do lado (o rolo,
  o cilindro, o cone); a persiana arrancada no chão. Conferir o espaço na textura de 512.
- [x] **C** `mangueira_estendida` — a mangueira desenrolada no chão · **4S** · [EM 29]
  Onde: o quartel (junto do caminhão de persiana aberta), a rua · ocasional a rara. Variações: a reta, a curva, o S; a ponta com o esguicho;
  o engate de duas; meio enrolada; achatada e rasgada; suja de terra (na rua). A camada nova com as formas pelo vizinho. Seca.

#### Cena

- [x] **B** `caminhao_na_baia` — o caminhão dentro da garagem e a baia vazia com a mancha · **2C** · [EM 30]
  Onde: o quartel (pede a base 11: as baias) · ocasional. Variações: o caminhão na baia (40%); a baia vazia com a mancha e os calços (40%); a
  vazia sem nada (20%); com as persianas abertas e o equipamento no chão em volta (20%); sem as rodas, no eixo; a porta fechada, meio aberta
  ou sem porta. Um lugar novo no Carros, no molde do `NoPresidio`; a mancha e os calços pela decoração (a GARAGEM).

### 3.3 Os militares e as bases (36: A 1, B 21, C 14)

#### Capacidade nova de colocação

- [x] **A** `interiores_da_base` — os interiores da base · **1F** · [MI 1]
  Pôr fora dos `Predio`: as obras da base chegam à decoração, no molde do `InterioresDaIndustria`, pelas partes com nome da `PlantaDaBase`
  (com a guarita nova na portaria). As receitas: o ALOJAMENTO (os beliches nas paredes compridas, o corredor no meio, o baú no pé, o armário,
  os coturnos e o equipamento soltos, o extintor e o relógio de hoje), a SALA_DE_RADIO, o PAIOL, a GARAGEM_MILITAR, o HANGAR_DO_CACA, a
  TORRE_DA_BASE e a GUARITA_MILITAR; o 2º andar como o térreo; o prédio bombardeado com o tombado e o gasto no máximo. Na onda 1, com os
  móveis de hoje (a maior lacuna: nenhum interior nas bases); os novos entram nas ondas 2 a 4.
- [x] **B** base 7 — os enfeites nos fios (não conta entre os 289) · **2B** · [julgamento, os enfeites nos fios]
  O `bloco/FiosBlockEntity` e o `client/FiosRenderer` das Ruínas com um segundo material (a fita zebrada), as pontas fora dos postes da rede
  (o cavalete, o cone, o poste de luz, a porta), o enfeite no vão (o tipo e o ponto: a pipa, o tênis, a sacola) e as quedas curtas. Servem: a
  `fita_zebrada`, o `preso_no_fio`, os estais das `antenas_da_base`, o `transformador_de_poste`.

#### Estrutura nova

- [x] **B** `barraca_grande` — a barraca grande: o hospital, o comando, o dormitório · **2B** · [MI 11] ◆
  Onde: o acampamento das bases · ocasional. Variações: a hospital com a cruz vermelha; a de comando com o mapa e o rádio; o dormitório; a
  arriada (as varas do meio quebradas, a lona por cima de tudo); a rasgada com o teto aberto. O jogador fica de pé dentro (o doc 16 diz que
  na de hoje não fica). A parte nova no fim do `Acampamento` e do `DesenhosDaBase` (os sorteios de antes não mudam).
- [x] **B** `antenas_da_base` — o mastro estaiado, a parabólica e o radar · **2B** · [MI 16] ◆
  Onde: a base (o radar na base aérea) · comum na base. Variações: o mastro inteiro com os estais (base 7); partido, a metade de cima no
  chão; caído; a parabólica inteira ou rachada; o radar no pedestal ou tombado. O `Material` de hoje; as partes novas no fim do
  `DesenhosDaBase`; a casinha da sala de rádio.
- [x] **C** `pista_de_obstaculos` — a pista de obstáculos · **4R** · [MI 35] ◆
  Onde: o batalhão, a base aérea (o pátio que o doc 16 diz vazio demais) · ocasional. Variações: o muro de tábuas; o pórtico com as
  correntes; as barras; a trave; o arame baixo; o pórtico caído. Nenhum boneco nem alvo.

#### Veículo novo

- [x] **C** `pa_do_rotor` — a pá do rotor solta (PECA) · **4C** · [MI 23]
  Onde: junto do helicóptero sem rotor, a queda · ocasional. Variações: inteira deitada; torta; partida em duas; nos cavaletes; cravada
  inclinada (só na queda). Hoje o rotor arrancado some.
- [x] **C** `caminhao_tanque_militar` — o caminhão-tanque militar · **4C** · [MI 36]
  Onde: o pátio, os tanques, a linha de voo · ocasional. Variações: de pé com a mangueira enrolada; a mangueira puxada até o caça; as bocas
  abertas; o avariado; o destruído no chão queimado (o grau 2 de hoje).
- [x] **C** `caminhao_com_shelter` — o caminhão com o shelter: as comunicações e a ambulância · **4C** · [MI 37]
  Onde: o pátio, as antenas, a barraca hospital · ocasional. Variações: o de comunicações com o mastro deitado; a ambulância com a cruz e a
  porta aberta; o shelter apeado nos macacos (a caixa como PECA); a caixa arrombada; o destruído.
- [x] **C** `reboque_militar` — o reboque de um eixo com os corpos · **4C** · [MI 38]
  Onde: o pátio, o acampamento, o bloqueio; pintado de obra ou de polícia, os bloqueios de avenida e a interdição (do
  `reboque_de_sinalizacao`, fundido) · ocasional. Variações: a carga com a lona ou aberta; o tanque vazio; o gerador rebocável; a cozinha de
  campanha; a torre de luz de pé ou tombada; a seta apagada para um lado; solto com a lança no chão; tombado; sem as rodas; engatado no jipe
  ou no caminhão. Um tipo só, os corpos como acessórios.

#### Bloco novo

- [x] **B** `bau_de_pe_de_cama` — o baú de pé de cama (guardado) · **2S** · [MI 5]
  Onde: o alojamento · ocasional. Variações: fechado com a argola do cadeado; aberto e vazio; arrombado, a tampa caída; tombado entreaberto;
  o de madeira crua (raro). O guardado de hoje: o da receita nasce vazio.
- [x] **B** `mapa_de_operacoes` — o mapa de operações, sem letra · **2B** · [MI 14]
  Onde: a sala de rádio, a torre, a barraca de comando; o escritório da mineradora (do `mapa_da_cava`, fundido) · ocasional. Variações: o
  mapa; a carta de 2 ou 3 emendados; rasgado; arrancado (só os alfinetes e o retângulo mais claro); no cavalete; o cavalete caído; a planta
  da cava com os anéis das bancadas e a foto aérea (na mina). Bloco das Ruínas; a decoração empresta na parede.
- [x] **B** `gerador_de_campanha` — o gerador de campanha · **2B** · [MI 15]
  Onde: o acampamento, o bloqueio, a garagem · ocasional; o saqueado em metade. Variações: inteiro com o cabo enrolado; o cabo no chão até a
  barraca; sem o alternador (o saque: a energia é a moeda); tombado; o amarelo de obra; coberto com a lona.
- [x] **B** `rede_de_camuflagem` — a rede de camuflagem · **2B** · [MI 29]
  Onde: os ninhos, as casamatas, o pátio, o acampamento · ocasional. Variações: o teto esticado sobre o ninho; rasgado com a ponta pendurada;
  a parede na vara; caída amontoada; a verde; a areia. Recortada no cliente como a lona e o varal.
- [x] **B** `ourico` — o ouriço e o dente de concreto · **2B** · [MI 30]
  Onde: os bloqueios militares, a portaria das bases · ocasional. Variações: o ouriço de pé, tombado ou meio enterrado; o dente inteiro ou
  partido com o vergalhão; a fila arrastada para o acostamento. Obstáculo, não arma; nenhum carro em cima (a reserva da Frota).
- [x] **C** `caldeirao_basculante` — o caldeirão de 100 litros do rancho · **4A** · [MI 8]
  Onde: os refeitórios da base, do presídio e da indústria · ocasional. Variações: de pé com a tampa aberta; basculado; sem a tampa; sem o
  volante; o par emendado. Seco.
- [x] **C** `maca_de_lona` — a maca de campanha · **4R** · [MI 10]
  Onde: a barraca hospital, a garagem, a enfermaria da base · ocasional. Variações: no chão; nos cavaletes; de pé encostada; dobrada; só a
  armação. Não é a `maca` da parte 2.
- [x] **C** `plataforma_de_manutencao` — a escada com o patamar e as rodinhas · **4A** · [MI 20]
  Onde: o hangar do caça, a garagem militar, o hangar civil · ocasional. Variações: a amarela; a cinza; sem o guarda-corpo de um lado;
  tombada; encostada na parede ou no motor; um degrau faltando (da plataforma do aeroporto, fundida).
- [x] **C** `extintor_sobre_rodas` — a carreta de pó · **4R** · [MI 21]
  Onde: o heliponto, a linha de voo, o hangar, os tanques · ocasional. Variações: de pé; a mangueira caída; tombado de costas; sem uma roda;
  desbotado quase rosa.
- [x] **C** `console_de_radar` — o console da tela redonda · **4A** · [MI 26]
  Onde: a torre da base, a sala de rádio; a torre civil · ocasional. Variações: inteiro com o capuz; a tela trincada; a tela arrancada (o
  buraco com os fios); o de duas telas; tombado. Apagado.
- [x] **C** `cadeira_de_campanha` — a cadeira de lona · **4R** · [MI 28]
  Onde: o acampamento, o ninho, a guarita · ocasional. Variações: aberta na frente da mesa; tombada de costas; dobrada encostada ou deitada;
  sem a lona; a areia.

#### Variante ou estado novo

- [x] **B** `beliche_do_quartel` — a roupa de cama e o estrado despencado · **2S** · [MI 2]
  Onde: o alojamento · comum; o despencado ocasional. Variações: arrumado com o cobertor oliva; o colchão enrolado no estrado nu; desfeito;
  o de antes (o da cela); despencado, o estrado de cima em diagonal até o chão. O `beliche` ganha variante.
- [x] **B** `caixa_militar_aberta` — a caixa militar aberta, arrombada, desmanchada · **2B** · [MI 18]
  Onde: o acampamento, o ninho, o paiol · ocasional. Variações: a fechada de hoje; aberta com a palha; a tampa no chão; arrombada com a palha
  espalhada; desmanchada em tábuas. A forma no bloco e no `Material` (como a LONA).
- [x] **B** `sacos_de_areia_rasgados` — os sacos baixos, rasgados e soltos · **2B** · [MI 31]
  Onde: os ninhos, as casamatas, as guaritas · comum. Variações: a parede de 3 fiadas de hoje; a de 2; a rasgada com a areia escorrida; o
  saco solto caído; a murcha. O nível da parede continua (só a fiada de cima cai).
- [x] **B** `caca_em_manutencao` — o caça em manutenção · **2C** · [MI 24]
  Onde: o hangar do caça, a linha de voo · ocasional. Variações: a escada encostada; as capas com as fitas; a capa do canopi; os calços; no
  macaco tripé; sem a turbina (o `motor_no_berco` ao lado); o canopi solto no chão; o tanque no carrinho. O calço e o macaco nascem aqui como
  extras do modelo (a seção 4); o `Pinturas.coerenteMilitar` casa os extras com o trem.
- [x] **C** `armario_do_soldado` — o armário oliva com o porta-cadeado · **4A** · [MI 3]
  Onde: o alojamento, a sala de rádio, a garagem · comum no alojamento. Variações: o cinza de antes; o oliva fechado; o aberto e o arrombado
  (pelo `estado_aberto`); o tombado. Pede a base 6 (a variante num guardado).
- [x] **C** `helicoptero_amarrado_e_de_resgate` — o amarrado, o de resgate e o escorado · **4C** · [MI 27]
  Onde: os helipontos, a garagem aérea; o heliponto do hospital (o `heliponto_completo`) · ocasional. Variações: o rotor amarrado com as
  meias; as portas abertas; o de resgate com as macas e a cruz; o guincho; as capas; a cauda partida escorada.
- [x] **C** `viaturas_carregadas` — o jipe, o caminhão e o blindado carregados · **4C** · [MI 39]
  Onde: o pátio, a garagem, o bloqueio · por acessório. Variações: o jipe com a antena, com a pá e a picareta, o jipe ambulância; o caminhão
  com as mochilas, com a lona enrolada, com a carga caída; o blindado com a rampa ou a escotilha aberta. Quebra o trio que se repete.

#### Objeto pequeno

- [x] **B** `coturnos` — os coturnos · **2B** · [MI 4]
  Onde: o alojamento (emprestados), as barracas, a guarita · ocasional. Variações: o par de pé; um caído; os dois cruzados; um pé só; o
  marrom-areia; o cano dobrado. O primeiro do módulo do calçado (a seção 4).
- [x] **B** `equipamento_de_soldado` — a mochila, o saco de lona e o capacete · **2B** · [MI 6]
  Onde: o alojamento, a guarita, o ninho, o hangar · ocasional. Variações: a mochila de pé ou de bruços; o saco deitado; o capacete de boca
  para cima, de lado com a rede, o de piloto. Sem emblema. A mochila de campanha é o primeiro desenho da mochila (a seção 4).
- [x] **B** `radio_de_campanha` — o rádio de mochila e o telefone de campanha · **2B** · [MI 13]
  Onde: o ninho, o acampamento, a guarita, a torre de vigia · ocasional. Variações: a antena dobrada ou esticada no chão; o telefone com o
  fone no gancho ou fora; o carretel com o fio puxado; o rádio aberto e saqueado. Mudo.
- [x] **B** `cunhetes_vazios` — as latas de munição vazias · **2B** · [MI 17] (nota 3, sobe a B: o `paiol_arrombado` usa)
  Onde: o paiol, as casamatas, os ninhos · comum no paiol. Variações: a pilha de 3 fechada; a de 2 com a de cima aberta; uma deitada com a
  tampa solta; espalhadas; amassada. Vazias, sem estêncil (a regra das armas).

#### Cena

- [x] **B** `partida_as_pressas` — o alojamento evacuado · **2S** · [MI 7]
  Onde: 1 alojamento por base · rara (1 em 4 bases). Variações: só o térreo revirado; os dois andares; o `colchao_no_chao` arrastado até a
  porta; os capacetes em fila perto da porta. Os objetos e, às vezes, as armas largadas (o dono, 18/10/2026). O `SAL_CENAS`.
- [x] **B** `paiol_arrombado` — o paiol arrombado e o lacrado · **2S** (+2B) · [MI 19]
  Onde: o paiol de toda base · por base. Variações: arrombado com a porta no chão; com a porta só torta; o lacrado em ordem; meio enterrado
  (a rampa de entulho até 1/3 do chão). Os `cunhetes_vazios` e a `caixa_militar_aberta` (2B); a folha do portão deitada pelo
  `DesenhosDaBase.paiol`.
- [x] **B** `acampamento_desmontado` — a barraca arriada e o acampamento desmontado · **2B** · [MI 32]
  Onde: os acampamentos · rara. Variações: a barraca só nas varas com a lona dobrada; arriada sobre os catres; os catres dobrados ou sem a
  lona; a mesa fechada ou tombada. As formas novas da `Lona`, do catre e da mesa dobrável; o sorteio da cena no fim do `Acampamento`.
- [x] **B** `bloqueio_rompido` — o bloqueio militar rompido · **2B** (+2C) · [MI 33]
  Onde: os bloqueios das entradas · rara, uma por metrópole no máximo. Variações: o carro civil batido na barreira; a barreira tombada ou
  girada no meio da pista; a concertina cortada; o caminhão militar na diagonal; a fila do outro lado. As formas novas da concertina e da
  barreira; o carro e a fila pelo `NoBloqueio`.
- [x] **B** `pertences_largados` — os pertences largados na revista · **2C** (+2B) · [MI 34]
  Onde: os bloqueios das entradas · rara. Variações: o monte de malas abertas; com a bicicleta deitada; a mesa com as cadeiras e as malas em
  volta; espalhado até a pista; junto do carro de porta-malas aberto. A carga espalhada e a mancha que a decoração enche; o
  `colchao_no_chao`; a cadeira de campanha entra na onda 4.
- [x] **B** `queda_de_helicoptero` — a queda do helicóptero no ermo · **2B** (+2C) · [MI 40]
  Onde: o ermo perto das bases · raríssima. Variações: de lado no fim do sulco; capotado com os esquis para cima; de nariz num espinho de
  rocha; a cauda longe no começo do sulco; perto do bloqueio com a rede de camuflagem por cima. O sítio no molde do `QuedasDoMundo` (o sulco,
  o chão queimado); o `Militares.montar` no grau 2; a `pa_do_rotor` entra na onda 4.

### 3.4 A saúde: a farmácia, o hospital e o posto (35: A 1, B 12, C 22)

#### Capacidade nova de colocação

- [x] **A** `setores_do_hospital` — a regra que dá a cada sala o seu setor · **2S** · [SA 39] ◆
  Os ambientes no fim do `Ambiente`: o CORREDOR_DO_HOSPITAL, a TRIAGEM, o CONSULTORIO, o RAIO_X, o LABORATORIO, a FARMACIA_INTERNA, o
  CENTRO_CIRURGICO, a UTI, a LAVANDERIA_HOSPITALAR e o NECROTERIO; as receitas no `Interiores`. Variações: começar pela ponta do saguão ou
  pela do fundo; o hospital pequeno (3 andares) sem centro cirúrgico; o destruído (os setores do térreo só onde o cômodo sobrou). Hoje todo
  cômodo fora a recepção é enfermaria. Vai na onda 2, com os itens que enchem os setores; o RAIO_X, a LAVANDERIA_HOSPITALAR e o NECROTERIO
  (a ?3 respondida em 18/10/2026: entra) nascem na onda 4, com as máquinas deles. O LABORATORIO é o mesmo da indústria e da mina; o CONSULTORIO, o do
  posto de saúde.
- [x] **B** base 1 — o TETO para outros blocos (não conta entre os 289) · **2S** · [julgamento, pendurar no teto]
  Pendurar no teto outro bloco que não a luminária (o TETO da parte 2 só põe a `luminaria_de_teto` emprestada). Servem: a
  `cortina_de_trilho` e o foco da `mesa_cirurgica_e_foco` (2S); a `placa_de_pictograma` suspensa, o `monitor_de_voo` pendurado e o
  `painel_de_palhetas` suspenso (a 2A, na costura da onda 2); o `forro_caido` pendurado (depois).

#### Estrutura nova

- [x] **C** `posto_de_saude` — o posto de saúde, o tipo de prédio novo · **4R** (+4S) · [SA 33]
  Onde: as vilas sem hospital, as metrópoles · ocasional. Variações: inteiro; meio desabado; com o muro e o portão; com a van na frente; sem
  a odontologia; sem a farmácia básica. O `Predio.Tipo` novo e a linha no `Ambiente.POR_NOME` no mesmo commit (a reserva da onda 4); os
  ambientes ESPERA_DO_POSTO, CONSULTORIO, SALA_DE_VACINA, SALA_DE_CURATIVO, ODONTOLOGIA e FARMACIA_BASICA; o letreiro sem palavra; a van
  pelo `NaFrente`.
- [x] **C** `heliponto_completo` — a biruta, as luzes e o helicóptero de resgate · **4R** (+4C) · [SA 38]
  Onde: a laje do hospital · ocasional; raríssimo o helicóptero. Variações: só a biruta; a biruta e as luzes; com a tela; a biruta caída; o
  helicóptero pousado (a pintura de resgate do `helicoptero_amarrado_e_de_resgate`); tombado com o rotor partido. Os blocos do aeroporto no
  desenho do hospital; o helicóptero por um lugar novo do Carros (a laje).

#### Veículo novo

- [x] **B** `ambulancia_de_caixa` — a ambulância de módulo quadrado · **2C** · [SA 40]
  Onde: a frente do hospital, no meio-fio (não cabe debaixo da marquise: 50 px contra 48), as ruas · ocasional entre as ambulâncias.
  Variações: as folhas de trás fechadas ou abertas; a porta de correr aberta; 1 a 3 armários de fora abertos; com ou sem o giroflex (80%); a
  do resgate dos bombeiros (vermelha, a faixa branca, a cruz num quadrado branco).

#### Bloco novo

- [x] **B** `carro_de_limpeza` — o carrinho da limpeza e a placa de piso escorregadio · **2S** · [SA 13]
  Onde: o corredor, a recepção, o posto · ocasional. Variações: completo; sem o esfregão; com a placa ao lado; a placa sozinha, caída;
  tombado. A placa só com o pictograma. Seco.
- [x] **B** `regua_de_gases` — o painel de cabeceira com as tomadas de gás · **2S** · [SA 14]
  Onde: a enfermaria, a UTI, a emergência, o centro cirúrgico · comum na UTI. Variações: completa; só as tomadas; rachada; pendurada de uma
  ponta; só os furos e um resto de calha. No bloco de cima da cabeceira (o CIMA, ligado à receita das camas).
- [x] **B** `cortina_de_trilho` — a cortina pregueada que desce do trilho do teto · **2S** · [SA 15]
  Onde: a enfermaria, a UTI, a emergência, o consultório · ocasional. Variações: fechada; meio aberta, o pano amontoado numa ponta; rasgada;
  caída de uma ponta; só o trilho com os ganchos. Pede a base 1 e o móvel de 3 de alto sem colisão.
- [x] **B** `maca_de_exame` — o divã do consultório com o papel e a escadinha · **2S** · [SA 19]
  Onde: o consultório, a triagem, o posto · comum no consultório. Variações: com o papel; sem; o papel rasgado pendurado; só a armação; com a
  escadinha ao pé ou tombada.
- [x] **B** `bancada_de_laboratorio` — a bancada de fórmica e a capela · **2S** · [SA 24]
  Onde: o laboratório do hospital, a farmácia interna, o posto; o laboratório da indústria e da mina (da equipe da indústria, fundida) ·
  comum no laboratório. Variações: os 6 tampos pelo lugar (o microscópio e os tubos, a vidraria, os corpos de prova, as peneiras, a balança,
  a vazia); o gasto; a revirada (a vidraria quebrada no chão: os `cacos_de_vidro` de hoje); a capela com a janela fechada, meio aberta ou
  estilhaçada; os corpos de prova em fila no chão. O microscópio no bloco de cima.
- [x] **B** `mesa_cirurgica_e_foco` — a mesa cirúrgica e o foco pendurado no teto · **2S** · [SA 26]
  Onde: o centro cirúrgico · rara. Variações: os braços abertos ou recolhidos; o colchonete rasgado; o foco de 1 ou de 2 cúpulas; o foco
  pendurado torto; o foco caído no chão. Pede a base 1. A mesa no meio do cômodo (como a sinuca).
- [x] **C** `cadeira_de_pressao` — a cadeira do aparelho automático de pressão · **4S** · [SA 1]
  Onde: a farmácia, a espera do posto · ocasional. Variações: a azul-petróleo e a vinho; gasta; tombada; sem o anel (só o furo do túnel).
- [x] **C** `geladeira_de_vacinas` — a geladeira médica de vidro com os frascos vazios · **4S** · [SA 2]
  Onde: a farmácia, a sala de vacina, a farmácia interna, o laboratório · ocasional. Variações: inteira; gasta, entreaberta e vazia;
  tombada; guardada (na farmácia, o baú vira ela ou o armário de remédios). Vazia e seca.
- [x] **C** `expositor_giratorio` — o "pinheirinho" dos óculos e dos pentes · **4S** · [SA 5]
  Onde: a farmácia, a conveniência · ocasional. Variações: com os óculos; com os pentes e as escovas; meio vazio; tombado com os óculos no
  chão. Parado.
- [x] **C** `corrimao_de_parede` — o corrimão com o bate-maca · **4S** · [SA 9]
  Onde: o corredor do hospital e do posto · comum no corredor. Variações: o cromado com a faixa bege; o bege com a faixa azul; rachado; a
  ponta solta caída; só os suportes. As vizinhas emendam; sem colisão.
- [x] **C** `porta_prontuarios` — o escaninho das pastas de cor · **4S** · [SA 11]
  Onde: o posto de enfermagem, a recepção, a UTI · ocasional. Variações: cheio; meio vazio; vazio, só a grade; caído no chão com as pastas.
  Na parede (o CIMA).
- [x] **C** `carro_de_medicacao` — o carrinho de gavetinhas coloridas · **4S** · [SA 12]
  Onde: o corredor, a farmácia interna, a UTI · ocasional. Variações: fechado; com as gavetinhas puxadas; vazio, sem as gavetinhas; tombado.
- [x] **C** `respirador` — o ventilador mecânico com os tubos em laço · **4S** · [SA 17]
  Onde: a UTI, a emergência · ocasional. Variações: inteiro; os tubos soltos no chão; sem o braço; tombado. Apagado.
- [x] **C** `carrinho_de_curativo` — o carrinho de inox de 2 bandejas · **4S** · [SA 20]
  Onde: o curativo, a emergência, o consultório, o centro cirúrgico · ocasional. Variações: o de curativo (os potes e a cuba) e o de
  instrumental (as caixas de inox furadas: o do centro cirúrgico); vazio; tombado.
- [x] **C** `negatoscopio` — a caixa de luz apagada com a radiografia · **4S** · [SA 21] ?4
  Onde: o consultório, o raio-x · ocasional. Variações: vazio; com o filme (o tórax, a mão, o joelho, com os ossos: a ?4 respondida em 18/10/2026); rachado; o filme caído no chão.
- [x] **C** `aparelho_de_raio_x` — a mesa de raio-x e a coluna do tubo · **4S** · [SA 22]
  Onde: a sala de raio-x (com ele nasce o setor RAIO_X) · rara. Variações: completo; o cabeçote pendurado; a coluna tombada sobre a mesa;
  só a mesa, a coluna arrancada e os parafusos no chão.
- [x] **C** `cadeira_de_coleta` — a poltrona com a prancha do braço · **4S** · [SA 25]
  Onde: a coleta, a sala de vacina, a triagem · ocasional. Variações: com uma prancha; com as duas; gasta; tombada; a prancha solta.
- [x] **C** `carro_de_anestesia` — a estação de anestesia com o fole · **4S** · [SA 27]
  Onde: o centro cirúrgico · rara. Variações: inteiro; o fole murcho; sem o monitor; tombado.
- [x] **C** `lavabo_cirurgico` — a cuba longa de inox com as torneiras altas · **4S** · [SA 28]
  Onde: a porta do centro cirúrgico, a UTI · rara. Variações: a cuba sozinha; 2 ou 3 emendadas; a torneira arrancada; amassada. Seca.
- [x] **C** `lavadora_industrial` — a lavadora de escotilha · **4S** · [SA 29]
  Onde: a lavanderia do hospital (com ela nasce o setor), a do presídio · rara. Variações: fechada; a porta aberta; o vidro estilhaçado; a
  porta caída no chão. Seca.
- [x] **C** `camara_fria_de_gavetas` — as gavetas de inox do necrotério · **4S** · [SA 30] ?3
  Onde: o necrotério · rara. Variações: fechada; uma aberta com a bandeja vazia; as duas abertas; uma porta caída; a bandeja com o lençol
  dobrado. Os esqueletos em sacos pretos abertos e fechados; as gavetas abertas vazias ou fechadas (a ?3 respondida em 18/10/2026).
- [x] **C** `balanca_antropometrica` — a balança alta de cursores · **4S** · [SA 34]
  Onde: o consultório do posto, a triagem · ocasional. Variações: inteira; sem a haste de altura; os cursores caídos; tombada.
- [x] **C** `cadeira_de_dentista` — o equipo do dentista · **4S** · [SA 35]
  Onde: a odontologia do posto · rara. Variações: verde-água; azul; o refletor pendurado; sem o refletor; o vinil rasgado. Se o duplo com o
  alto não couber, o refletor vira variante.

#### Variante ou estado novo

- [x] **C** `cadeira_de_rodas_dobrada` — a cadeira de rodas fechada, em fila na parede · **4S** · [SA 10]
  Onde: o hall do corredor, a recepção, o posto · ocasional. Variações: dobrada e sozinha; a fila de 2 a 4; dobrada e caída de lado. A
  variante da `cadeira_de_rodas` de hoje.
- [x] **C** `leito_de_uti` — a cama erguida, as bombas e o desfibrilador · **4S** · [SA 16]
  Onde: a UTI, a emergência · comum na UTI. Variações: a cama erguida com as grades ou com uma baixada; o soro com 2 ou 3 bombas; o carrinho
  com o desfibrilador; o desfibrilador caído. As variantes da `cama_hospitalar`, do `suporte_de_soro` e do `carrinho_de_emergencia`; a da
  cama pede a base 6.

#### Objeto pequeno

- [x] **B** `remedios_espalhados` — as caixinhas, as cartelas e os frascos no chão, com volume · **2S** · [SA 4]
  Onde: a farmácia, a farmácia interna, a enfermaria · ocasional. Variações: o monte; o rastro saindo do pé de uma prateleira; só as
  cartelas e os frascos; o espelhado. No molde dos miúdos da 1L.
- [x] **B** `faixa_guia_no_piso` — as faixas de cor no chão dos corredores · **2S** · [SA 8]
  Onde: o corredor do hospital e do posto · ocasional. Variações: a reta; a curva; o T; a ponta com a seta; a descascada; 1 a 3 faixas, cada
  cor para um setor. Sem palavra; a camada de 1 px.
- [x] **C** `lixeira_de_pedal` — a lixeira branca de pedal · **4S** · [SA 31]
  Onde: todos os lugares de saúde · comum. Variações: branca; de inox; branca de tampa vermelha; aberta com o saco; tombada.

#### Cena

- [x] **B** `farmacia_saqueada` — a farmácia revirada · **2S** · [SA 7]
  Onde: a farmácia, a farmácia interna · rara. Variações: a saqueada por dentro; a arrombada, com a vitrine estilhaçada; a meio saqueada (um
  corredor). Usa a prateleira de remédios com o andar caído (do `gondola_com_andar_caido`, onda 1) e os `remedios_espalhados`; a
  `geladeira_de_vacinas` entra na onda 4. O mecanismo da sala saqueada.
- [x] **B** `corredor_lotado` — o corredor cheio de leitos · **2S** · [SA 36]
  Onde: um andar do hospital · rara. Variações: o corredor inteiro; só o hall da escada; com ou sem os biombos; a triagem do térreo (as macas
  e as camas em fileira na recepção, a cena reservada da parte 2). A `maca` (onda 1); o teto por cidade.
- [x] **B** `socorro_na_marquise` — a ambulância de ré e o socorro interrompido · **2C** (+2S) · [SA 37]
  Onde: a frente do hospital · raríssima (o socorro). Variações: de ré e fechada; de ré com a porta aberta; o socorro com a maca de pé ou
  tombada; só a bolsa e o cilindro. O lugar na marquise pelo `NaFrente`; os 2 grupos novos na `ambulancia.py`; uma mancha nova no
  `Carga.manchasPerto`; a `maca` (onda 1); o bloco da bolsa de resgate.

### 3.5 O aeroporto (37: A 4, B 17, C 16)

#### Capacidade nova de colocação

- [x] **A** `ambientes_do_aeroporto` — o terminal com os seus cômodos, o hangar e a torre · **1D** · [AE 40] ◆ ?13
  As linhas do TERMINAL, do HANGAR e da TORRE_DE_CONTROLE no `Ambiente.POR_NOME` e no `Interiores.ambientes`: o SAGUAO (a linha do check-in a 6
  da fachada da frente), a ESPERA (a sala de embarque, pela porta da ponte no andar de cima), a RESTITUICAO (o anel da esteira), a REVISTA (a
  mesma do presídio); o HANGAR; a torre como sala de controle. Variações: o regional e o internacional (2 ou 3 esteiras, a passarela); o
  terminal destruído (a densidade de 15%, as lojas reviradas); o hangar grande e o hangarzinho. A IMIGRACAO e as caras FREE SHOP e
  REVISTARIA nascem na onda 4, com os itens que as definem; a REVISTA ganha o raio-x e o pórtico na onda 2. As fotos de antes do terminal
  deixam de valer (a ?13 respondida: pode continuar).
- [x] **B** base 2 — a parede no alto (não conta entre os 289) · **2A** · [julgamento, a parede no alto]
  O 2º e o 3º bloco da parede do saguão de pé-direito duplo (o CIMA de hoje só põe no bloco de cima do piso). Serve o `painel_de_palhetas`.

#### Estrutura nova

- [x] **A** `esteira_de_restituicao` — o carrossel de bagagem de verdade ⚑ · **1R** (+1D) · [AE 3] ◆ ?1
  Onde: o fundo do saguão, no lugar do anel de chapa de hoje · define a restituição. Variações: a reta, a curva e a entrada; a placa
  levantada; o vão (duas placas faltando, a corrente e os roletes à mostra); a mala esquecida em cima; as placas arrancadas no chão em volta;
  a ilha com o número pintado (a ?1 respondida; o `numero_na_parede`, da 1R); a cena rara "a restituição esquecida" (as malas abertas, o carrinho de bagagem
  tombado: 20%, com as malas novas da onda 2). Bloco novo das Ruínas; o `PrediosDoAeroporto` troca a CHAPA do anel por ele.
- [x] **C** `esteira_rolante_plana` — a passarela rolante parada · **4A** · [AE 4]
  Onde: os corredores das alas do internacional · 50% dos internacionais. Variações: a ponta; o meio; o meio sem o vidro de um lado (os
  cacos no piso); o corrimão arrancado; a ponta sem o pente (o fosso desenhado); a mala de bordo esquecida. O arranjo novo da linha contínua.

#### Veículo novo

- [x] **B** `gerador_de_solo` — a fonte de força de solo, aberta e vazia, com o cabo · **2C** · [AE 31]
  Onde: o nariz dos aviões, a faixa de serviço; a linha de voo e o hangar do caça (pintado de oliva, do `carrinho_de_partida`, fundido) · 25%
  das posições. Variações: o cabo esticado até o nariz, enrolado ou cortado; as portas abertas e o miolo vazio; o pneu no aro; tombado (6%);
  o oliva e o amarelo civil.
- [x] **B** `rebocador_de_avioes` — o rebocador baixo e a barra de reboque · **2C** · [AE 32] ?11
  Onde: o nariz dos jatos · 25% das posições com jato. Variações: engatado no avião pela barra; solto com a barra atrás; sem a barra; a barra
  solta no pátio (a PECA nova); a cabine sem os vidros; o giroflex apagado.
- [x] **B** `esteira_de_porao` — o caminhão da esteira do porão ⚑ · **2C** · [AE 33]
  Onde: a porta do porão · 35% das posições. Variações: erguida na porta; abaixada; 1 a 3 malas paradas na subida; a lona rasgada; sem a
  lona; tombada (5%).
- [x] **B** `motor_no_berco` — o motor a jato no berço de transporte (PECA) · **2C** · [AE 37]
  Onde: o hangar grande; o hangar do caça (a turbina fina, da `turbina_no_berco`, fundida) · 40% dos hangares grandes. Variações: com ou sem
  a carenagem; o berço vazio; com a lona rasgada; deitada sem o berço, calçada; a desmontada; a cena rara do avião em manutenção (o jato com
  a carenagem aberta, o motor ao lado, as plataformas e os macacos: com os itens da onda 4).
- [x] **C** `carreta_de_conteiner` — a carreta de roletes com o contêiner ou o pallet · **4C** · [AE 34] ?11
  Onde: as filas de bagagem · 40% das filas do internacional. Variações: o contêiner fechado ou aberto (as malas dentro); o pallet com a
  rede; vazia; tombada; o contêiner no chão. O desenho da `PECA_CONTEINER` de hoje.
- [x] **C** `cci_do_aeroporto` — o carro contra incêndio do aeroporto · **4C** · [EM 38]
  Onde: a frente do quartel do aeroporto, perto do avião destruído · rara. Variações: o canhão do teto para a frente ou de lado; as portas
  abertas; atolado na areia; o canhão do para-choque arrancado; amassado; os pneus no aro. Sem fogo: só o queimado de hoje em volta do avião.

#### Bloco novo

- [x] **A** `balcao_de_check_in` — o balcão do check-in com o monitor e a balança ⚑ · **1D** · [AE 1] ◆
  Onde: a fileira do check-in no saguão · define o saguão. Variações (6 desenhos): o monitor apagado; sem o monitor (o furo e os cabos); a
  impressora de etiquetas com o rolo caindo; a balança; a balança arrancada; a ponta com a divisória de vidro fosco; inteiro e gasto; a
  fileira saqueada (40 a 70% sem o monitor). O `PrediosDoAeroporto` deixa de pôr a BASE na fileira.
- [x] **A** `assento_de_embarque` — a fileira dupla de assentos de costas ⚑ · **1D** · [AE 12]
  Onde: a sala de embarque, o meio do saguão; o metrô (emprestado pelo `metro_na_decoracao`) · define a espera; 60% dos saguões. Variações:
  o perfurado de aço; o estofado azul ou preto; com a mesinha e a lixeira; sem os assentos (só a viga e os braços); de um lado só; a fileira
  tombada. As vizinhas emendam.
- [x] **B** `esteira_de_bagagem` — a esteira coletora atrás do check-in ⚑ · **2A** · [AE 2]
  Onde: atrás da fileira do check-in · 80% das fileiras. Variações (6 desenhos): a reta; a curva; a boca com a cortina inteira; a boca com as
  tiras faltando; a reta sem a lona; a reta com a mala esquecida. A mesma família de desenho da `esteira_de_roletes`.
- [x] **B** `esteira_de_raio_x` — o túnel do raio-x com a mesa de roletes e as bandejas · **2A** · [AE 5]
  Onde: a revista do terminal; a do presídio (com os `comodos_do_presidio`) · 85% dos terminais. Variações: o túnel inteiro; a cortina
  rasgada; o painel arrombado com os fios para fora (o saque do cobre); a mala presa no túnel; as bandejas em pilha, caídas em leque, com os
  pertences, viradas.
- [x] **B** `portico_detector` — o pórtico detector de metais · **2A** · [AE 6]
  Onde: a revista do terminal e do presídio · 1 por linha de raio-x. Variações: inteiro; tombado (deitado, 2 blocos); sem um painel; com a
  fita de interdição do organizador. O vão passa.
- [x] **B** `balcao_do_portao` — o púlpito do portão · **2A** · [AE 11] ?1
  Onde: a sala de embarque · define o portão. Variações: inteiro; sem o monitor; com os papéis sem letra no tampo; tombado; o número na
  parede inteiro, desbotado ou meio apagado, ou sozinho sem o balcão (a ?1 respondida: o número pintado pela 1R, na onda 1).
- [x] **B** `painel_de_palhetas` — o painel de voos de palhetas, vazio ⚑ · **2A** · [AE 14]
  Onde: o alto da parede do saguão (base 2); suspenso (base 1) · 25 a 60% dos terminais. Variações: todo preto; com palhetas faltando; com
  palhetas tortas (lisas, como uma letra que não se lê); a moldura vazia; pendurado torto; as palhetas caídas no chão.
- [x] **B** `monitor_de_voo` — as telas planas apagadas ⚑ · **2A** · [AE 15]
  Onde: o saguão, o portão, a restituição; o metrô (emprestado) · 35 a 60%. Variações: as duas apagadas; uma trincada; uma faltando (os
  cabos pendurados); as duas faltando; o pedestal tombado com a tela no chão; o pendurado torto por um cabo (base 1). Os televisores do
  pedido.
- [x] **B** `placa_de_pictograma` — a placa suspensa com os 6 pictogramas · **2A** · [AE 16] ?9
  Onde: todo o terminal; o metrô (emprestada) · 60% dos cômodos. Variações: os 6 pictogramas (as silhuetas de homem e de mulher no sanitário: a ?9 respondida); suspensa
  (base 1); pendurada por um cabo; caída no chão; na parede (o CIMA); o fundo amarelo ou azul. Sem palavra.
- [x] **B** `carrinho_de_bagagem` — o carrinho de bagagem e a fila encaixada · **2A** · [AE 21]
  Onde: o saguão, a restituição · 60% dos saguões. Variações: vazio; com a mala e a bolsa; com a mochila; a fila de três encaixados (as
  vizinhas emendam a fila de 6 a 12); tombado; sem uma roda.
- [x] **C** `maquina_de_embalar_malas` — a plastificação: o prato, o mastro, o filme verde · **4A** · [AE 7]
  Onde: o saguão, perto da porta · 35 a 55% dos terminais. Variações: inteira; o filme rasgado; o rolo sumido; a mala embrulhada esquecida
  no prato; tombada; a mala e a caixa embrulhadas soltas pelo saguão.
- [x] **C** `guarda_volumes` — a parede de armários de moeda (o guardado do terminal) · **4A** · [AE 17]
  Onde: o saguão · 50% dos terminais. Variações: todas fechadas (o guardado com o loot); metade arrombada; todas arrombadas; as portinhas no
  chão; as 3 cores, uma por terminal.
- [x] **C** `torre_de_perfumes` — a gôndola de vidro do free shop · **4A** · [AE 18]
  Onde: a cara FREE SHOP (o internacional: com ela nasce a cara) · define a cara. Variações: cheia; saqueada; quebrada (as
  `garrafas_quebradas` emprestadas); tombada; a de parede. Os frascos sem rótulo.
- [x] **C** `expositor_de_revistas` — a estante em degraus da revistaria · **4A** · [AE 19]
  Onde: a cara REVISTARIA (com ele nasce a cara); a banca de jornal · define a cara. Variações: cheio; revirado (os `livros_caidos`
  emprestados); vazio; tombado com as revistas em leque; o de ilha. As revistas são as do `jornal_dobrado`.
- [x] **C** `cabine_de_imigracao` — o cubículo da imigração, sem país · **4A** · [AE 20]
  Onde: o internacional (com ela nasce a IMIGRACAO) · define a imigração. Variações: inteira; o vidro estilhaçado (a 2G); a portinhola
  arrancada; os papéis espalhados; revirada.
- [x] **C** `carrinho_de_bebe` — o carrinho de bebê, sempre vazio · **1F** (+1D) · [AE 26] ⚑
  Onde: a fila, o portão, a restituição; a sala e a praça · raro, no máximo 1 por terminal. Variações: a capota erguida ou baixada; dobrado;
  tombado; sem uma roda; as 3 cores. A ?5 respondida (18/10/2026): no aeroporto e, bem menos, nas ruas; sobe para a onda 1 (a arte e as ruas da 1F, o aeroporto da 1D: o [[plano-onda1]]).
- [x] **C** `macaco_de_aviao` — o macaco tripé amarelo · **4A** · [AE 35]
  Onde: o hangar · 60% dos hangares. Variações: aberto; erguido; dobrado na parede; tombado; sem uma perna; debaixo da asa (a cena do
  `motor_no_berco`). O desenho nasce no `caca_em_manutencao` (a seção 4).

#### Variante ou estado novo

- [x] **B** `organizador_de_fila` — as variantes do organizador, a serpentina e a fila do último voo ⚑ · **2A** · [AE 9]
  Onde: o check-in, a revista, o portão · a serpentina em 50 a 60%; a cena em 25%. Variações (6 desenhos): a fita azul de hoje, a vermelha,
  a preta, a arrebentada pendurada, sem a fita, só a base; a serpentina inteira ou derrubada (40 a 70% dos postes tombados); a cena rara "a
  fila do último voo" (3 a 8 malas, bolsas e mochilas nas voltas, 1 ou 2 carrinhos de bagagem). O desenho 0 mantém a agência como está.
- [x] **C** `caixa_de_papelao` — a caixa despachada (a variante da caixa de hoje) · **4A** · [AE 28]
  Onde: a restituição, a fila, os destroços · 25% das caixas do terminal. Variações (6 desenhos): a de hoje; amarrada com a corda azul; com o
  barbante; a fita em cruz e a etiqueta lisa; embrulhada no filme verde; a amarrada rasgada. O desenho 0 mantém o resto do mundo.

#### Objeto pequeno

- [x] **B** `mala_rigida` — a mala rígida de rodinhas, a de bordo e a grande ⚑ · **2C** · [AE 22]
  Onde: o terminal (emprestada pela decoração), os destroços, a carga · metade das malas novas. Variações: a de bordo de pé com o puxador
  erguido ou recolhido; a grande de pé ou deitada; aberta como concha; rachada; embrulhada no filme verde; as cores (o vermelho e o rosa em
  5%). Dois `BlocoMiudo` novos no Carros.
- [x] **B** `bolsa_de_viagem` — a bolsa mole de lona e a sacola xadrez ⚑ · **2C** · [AE 23]
  Onde: o terminal, a carga, os destroços · 30% das malas novas. Variações: cheia; murcha; aberta com a roupa saindo; a preta, a marinho, a
  esportiva; a sacola xadrez cheia ou rasgada; o estojo de violão como forma (a nota do juiz sobre os `volumes_especiais`, rejeitados).
- [x] **B** `carrinho_de_bordo` — o carrinho de serviço de bordo · **2C** · [AE 38]
  Onde: os destroços dos aviões (1 a 3 por jato destroçado), as quedas no ermo · Variações: de pé fechado; a porta aberta com as prateleiras
  vazias; tombado com as gavetinhas espalhadas; amassado; meio enterrado na areia.
- [x] **C** `medidor_de_bagagem` — a gaiola de medir a mala de mão · **4A** · [AE 10]
  Onde: o portão · 40% dos portões. Variações: vazio; com a mala entalada; torto; tombado; as cores.
- [x] **C** `mochila` — a mochila escolar e a cargueira ⚑ · **4A** · [AE 24]
  Onde: o terminal, a escola, o quarto, a carga · 15% das malas novas. Variações: de pé; deitada; aberta com as coisas saindo; a cargueira
  de pé ou tombada; as 4 cores. O id reservado da decoração; o Carros a pede pelo id. Segue o desenho da mochila de campanha do
  `equipamento_de_soldado`.
- [x] **C** `caixa_de_isopor` — a caixa de isopor com a fita · **4C** · [AE 27]
  Onde: a restituição, a carga, a feira · 40% dos terminais. Variações: fechada com a fita; aberta; quebrada com os farelos; amassada; a
  pequena, de mão. `BlocoMiudo` no Carros; a decoração empresta.
- [x] **C** `calco_de_roda` — o par de calços com a corda · **4C** · [AE 29]
  Onde: a roda do nariz dos aviões parados · 40% das rodas do nariz. Variações: amarrado e solto; o par na roda; um só; de madeira, amarelo
  ou de borracha. O desenho nasce no `caca_em_manutencao`.
- [x] **C** `miudos_do_patio` — o colete, o abafador, os bastões, as etiquetas · **4R** · [AE 30]
  Onde: o pátio · 30% das posições. Variações: cada um; a luva e a cinta; o monte misturado; 2 arranjos. Bloco das Ruínas sem colisão (o
  `ChaoDoAeroporto.mobiliar`). O abafador é o mesmo dos `epis_largados`.

#### Cena

- [x] **B** `cena_atendimento_parado` — o avião no meio do atendimento de solo · **2C** · [AE 39]
  Onde: uma posição do pátio · 25% dos aeroportos. Variações: a do jato médio (a escada na porta); a do jato largo (a ponte e as carretas); a
  do turbo-hélice (a esteira de porão atrás); a abandonada às pressas (a escada tombada, as malas espalhadas); a saqueada (o gerador aberto,
  o porão aberto). Junta o `gerador_de_solo`, o `rebocador_de_avioes` e a `esteira_de_porao` (2C) e o cone das Ruínas; a carreta e o calço
  entram na onda 4.

### 3.6 A indústria e a energia (25: A 3, B 15, C 7)

#### Capacidade nova de colocação

- [x] **A** `galpao_pela_planta` — o galpão pela planta, a indústria por dentro · **1F** · [IN 1] ◆
  O `InterioresDaIndustria` deixa de dar o GALPAO a todo lote (o `case LOTE`): a usinagem, o envase e o ensacamento pela cara do lote (os
  ambientes novos no fim do `Ambiente`, os nomes a registrar); e o pós-passe da parte 2 na indústria (o extintor, o relógio, a luminária, a
  variante; e por ele o `relogio_de_ponto`, a `placa_de_seguranca` e o `abrigo_de_mangueira`). Variações: o fundo do galpão de hoje em ~30%
  de cada receita; o lote destruído (menos máquinas, mais gastas); o armazém sem mudança (a prova no `InterioresDaIndustriaTest`). A usinagem
  nasce com o torno (onda 1); o envase e o ensacamento, com as máquinas deles (ondas 3 e 4).

#### Estrutura nova

- [x] **C** `tombador_de_caminhao` — o tombador parado no alto · **4R** · [IN 16] ◆
  Onde: o lote dos silos de grãos · ocasional; com o caminhão, raro. Variações: deitado (55%); parado no alto (35%); caído torto (10%); com o
  caminhão em cima (15% dos erguidos: pede a base 9, o corpo inteiro inclinado; sem ela, sem o caminhão); a grelha inteira ou arrancada. O
  desenho dos silos.

#### Bloco novo

- [x] **A** `torno_mecanico` — o torno parado e o cavaco no chão ⚑ · **1F** · [IN 2]
  Onde: a usinagem; a oficina da mineradora; as mecânicas grandes (raríssimo) · comum na usinagem. Variações: inteiro; gasto (sem a
  manivela, a bandeja cheia de cavaco); desmontado (a placa caída, a tampa das engrenagens aberta); a peça presa (25%); o verde-máquina ou o
  cinza-azulado; o cavaco nenhum, pouco ou muito.
- [x] **A** `trecho_de_correia` — os roletes em calha e a correia, as esteiras longas ⚑ · **1M** · [IN 8] ◆ (nota 4, sobe a A: o `britador_primario` e as `pilhas_de_brita` não funcionam sem ele)
  Onde: a mineradora (as longas); os silos e o alto-forno (no lugar da chapa de hoje) · comum na mina e nos silos. Variações: com a correia;
  sem (o esqueleto dos roletes); a correia rasgada pendurada no vão; caída ao longo da linha; roletes faltando; a brita velha no V ou o pó de
  cimento; o trecho caído (raro). O bloco no eixo, como o poste. Na onda 1, na mina; a troca nos silos e no alto-forno muda a digital (o dono
  decide pelas fotos).
- [x] **B** `prensa_excentrica` — a prensa de estampar com o volante ⚑ · **3I** · [IN 3]
  Onde: a usinagem · 35%. Variações: o corpo em C ou a de duas colunas; o volante com a correia, sem a correia, sem o volante; a grade no
  lugar, aberta ou arrancada no chão; a chapa esquecida debaixo do martelo; 3 cores; não tomba.
- [x] **B** `posto_de_solda` — a cortina, a máquina de solda e o carrinho de oxicorte · **3I** · [IN 4]
  Onde: a usinagem; a oficina da mina; as mecânicas · 40%. Variações: a cortina inteira, rasgada ou caída; o vermelho-escuro, o âmbar, o
  verde-escuro; a máquina com os cabos, sem os cabos (o cobre levado) ou aberta; o carrinho com um cilindro faltando ou tombado.
- [x] **B** `esteira_de_roletes` — a esteira de roletes, a linha no chão ⚑ · **3I** · [IN 7]
  Onde: a usinagem, o envase, o ensacamento, o armazém · comum nas salas de planta. Variações: o reto, a curva, a ponta; gasto (roletes
  faltando); caído (um pé dobrado); a carga: a caixa, o saco, nada, a caixa caída do lado; o trecho solto largado. A família de desenho da
  `esteira_de_bagagem`.
- [x] **B** `relogio_de_ponto` — o relógio de ponto e o porta-cartões · **3I** · [IN 22]
  Onde: a entrada do distrito; o escritório da mina · um por obra. Variações: o relógio inteiro, sem o vidro ou arrancado (os furos na
  parede e o relógio no chão); o porta-cartões cheio, pela metade, vazio; de 0 a 6 cartões no chão; bege ou cinza. O mostrador do relógio de
  hoje.
- [x] **B** `bobina_de_aco` — a bobina de aço e a pendurada no gancho da ponte · **3O** · [IN 5]
  Onde: os pátios e os galpões da metalúrgica; o armazém · comum no pátio; a pendurada rara. Variações: deitada no berço, de pé ou rolada; as
  cintas inteiras, partidas ou nenhuma (a língua de chapa no chão); a ferrugem 1 a 3; a fila de 2 a 5; a pendurada (8% dos galpões com a
  ponte); o moitão sozinho na corrente. O `Material` novo; a decoração empresta.
- [x] **B** `bomba_centrifuga` — a bomba com o motor · **3O** · [IN 9]
  Onde: a química (o envase, a casa de bombas); o fundo da cava (a de drenagem) · comum na química. Variações: inteira; gasta; sem o motor
  (25%); o motor desacoplado no chão; azul, verde, cinza; o par no mesmo skid; a de drenagem a diesel, nos patins, com a mangueira chata.
- [x] **B** `contentor_e_bombona` — o contentor IBC e a bombona · **3O** · [IN 11]
  Onde: o envase, a doca, o pátio · comum no envase. Variações: o contentor inteiro, gasto, só a gaiola, tombado, empilhado de 2; a bombona
  azul, branca ou preta, de pé, deitada, amassada; a fila com uma tombada. Vazios.
- [x] **B** `chave_seccionadora` — a seccionadora de lâminas abertas · **3O** · [IN 17]
  Onde: o pátio das subestações · comum nas grandes. Variações: as 3 abertas (60%: a última manobra foi desligar); fechadas;
  desencontradas; uma lâmina caída; um isolador quebrado; sem as lâminas (o cobre levado).
- [x] **B** `carretel_de_cabo` — o carretel de cabo · **3O** · [IN 19]
  Onde: os pátios das subestações e dos lotes; a mina; a obra e a feira (emprestado) · 25 a 40%. Variações: de pé; deitado; quebrado; com
  cabo, pouco ou vazio; o grande e o pequeno; de 1 a 3 juntos; deitado como mesa com 1 ou 2 cadeiras de plástico (da `bobina_de_cabo`,
  fundida).
- [x] **B** `placa_de_seguranca` — as placas só com o pictograma · **3O** (+3I) · [IN 23]
  Onde: a indústria, a mina, as subestações, as torres, o aterro · comum na indústria. Variações: 7 pictogramas pela cara do lugar (o raio
  perto do que é elétrico, o EPI na porta, a seta na saída); o retângulo branco com o raio vermelho e o triângulo (da `placa_de_alta_tensao`,
  fundida); desbotada; torta; furada de bala; caída; de 1 a 3 juntas. Bloco das Ruínas para as obras de fora; a decoração empresta dentro.
- [x] **B** `transformador_de_poste` — o transformador inteiro, estourado, caído e saqueado · **3O** · [LA 8]
  Onde: a rede de madeira perto das vilas · ocasional. Variações: no poste, inteiro; estourado (a tampa aberta, a fuligem escorrida, uma
  bucha partida: o queimado estático, nada aceso); caído amassado; caído e saqueado (as bobinas de cobre arrancadas); pendurado no poste
  inclinado. O sorteio próprio por poste (o `RedeDaRodovia`, os canais novos); as quedas curtas da base 7. Um corte da 1E.
- [x] **C** `valvula_de_volante` — a válvula de volante, o barrilete · **4R** · [IN 10]
  Onde: a química, a caixa d'água, a casa de bombas · comum na química. Variações: vermelha, amarela ou o ferro nu; sem o volante; o volante
  caído no chão; fechada ou aberta (a haste 4 px mais alta); a de canto; a crosta branca seca no flange. No eixo do tubo.
- [x] **C** `reator_de_agitacao` — o reator com o agitador · **4A** · [IN 12]
  Onde: o envase · 35%. Variações: inteiro; gasto (a camisa meio arrancada, a lã amarela em manchas); sem o motor; a boca fechada ou aberta;
  com ou sem a escadinha; não tomba. A máquina de processamento da química.
- [x] **C** `ensacadeira` — a ensacadeira de bica · **4A** · [IN 14]
  Onde: o ensacamento · 50%. Variações: com o saco no bico; sem o saco; o saco caído no pé; o pó cinza ou bege; gasta; o funil caído.
- [x] **C** `banco_de_baterias` — o banco de baterias · **4A** · [IN 18]
  Onde: a casa de comando, a sala de controle; a mina · 60%. Variações: inteiro; gasto; saqueado (4 a 10 dos 12 elementos levados, nunca o
  mesmo desenho em dois racks seguidos); 1 ou 2 caídos na frente; a fila de 2 a 4.
- [x] **C** `banco_de_vestiario` — o banco do vestiário com o cabideiro · **4A** · [IN 25]
  Onde: o vestiário novo (o distrito e a mina; com ele nasce o vestiário) · a sala em 40 a 55%. Variações: com o cabideiro ou só o banco; o
  macacão, a toalha, nada; quebrado; os armários abertos e vazios ou fechados; cinza ou bege.

#### Variante ou estado novo

- [x] **B** `porta_pallet_desabado` — a porta-pallet com o andar caído e o dominó · **3I** (+3C) · [IN 21]
  Onde: os galpões; o estoque do mercado · ocasional; o dominó raro. Variações: o andar de baixo, o do meio ou o de cima; a longarina
  inclinada ou caída inteira; o pallet com as caixas, com os sacos ou vazio; o dominó de 3 a 6; sem a empilhadeira em 40% dos dominós (a
  empilhadeira dentro do galpão pelo Carros).

#### Objeto pequeno

- [x] **B** `epis_largados` — as botinas, o capacete, as luvas, o protetor de ouvido · **3I** · [IN 24]
  Onde: o vestiário; os galpões; a mina ao ar · comum no vestiário, raro ao ar. Variações: as 4 formas e as combinações; o capacete branco,
  amarelo, azul, verde ou vermelho; 2 arranjos; o gasto. O capacete é o dos `capacetes_no_gancho` de hoje; as botinas, do módulo do calçado.
- [x] **C** `miudos_dos_silos` — o saco de cimento empedrado e a caneca caída · **4A** · [IN 15]
  Onde: o pé dos silos; o ensacamento · comum nos silos, nunca fora. Variações: o saco com o papel quase todo, meio descascado ou só a pedra;
  1 a 3 sacos; as canecas de 1 a 4 com a ferrugem; 2 arranjos. O saco é o desenho do `material_de_obra`; ao ar, por um contrato de pontos
  das Ruínas.

#### Cena

- [x] **B** `saque_do_cobre` — o saque do cobre · **3O** · [IN 20]
  Onde: as subestações do distrito · rara (~1 em 3 distritos), uma por distrito. Variações: só a canaleta aberta (60%) ou o pátio inteiro;
  o rombo no alambrado (50%); a picape dos ladrões com o cabo enrolado na caçamba (10%, um extra novo da picape). Usa a `chave_seccionadora`
  e o `carretel_de_cabo` (3O); o `banco_de_baterias` saqueado entra na onda 4.
- [x] **B** `turno_interrompido` — o turno interrompido · **3I** · [IN 26]
  Onde: os galpões de planta, a sala de controle, a oficina da mina · rara (~1 em 8 distritos). Variações: a usinagem (as peças no torno e
  na prensa); o envase (as bombonas em fila, uma tampa ao lado); o ensacamento (os sacos na esteira, um caído no fim: com a ensacadeira, onda
  4); a oficina da mina (o pneu gigante a meio de trocar); só no prédio inteiro ou gasto. A única cena sem saque.

### 3.7 A mineradora (13: A 5, B 4, C 4)

#### Capacidade nova de colocação

- [x] **B** base 9 — o Mecanismo novo dos veículos (não conta entre os 289) · **3C** · [julgamento, o Mecanismo]
  O giro da casa e as três juntas (a `escavadeira_hidraulica`); a articulação no corpo (a `pa_carregadeira`); a torre até 90 graus (a
  `perfuratriz`); a caçamba basculada (o `caminhao_fora_de_estrada`); o corpo inteiro inclinado (o `tombador_de_caminhao` e o caminhão de lixo
  na rampa do aterro); a exceção do RAIO de 10 m (a escada erguida do `auto_escada`). Hoje: uma lança de 0 a 45 graus com a garra de nível, e
  os truques inclinam até 20 graus.

#### Estrutura nova

- [x] **A** `mineradora` — a mineradora, o lugar novo ⚑ · **1M** (+1C) · [IN 27] ?6
  Onde: a franja das metrópoles · a chance do aterro sanitário (31% das metrópoles: "a chance de aparição igual à dos terrenos sanitários").
  Variações: a cava de encosta ou de poço; a rocha pela semente (o granito, o basalto; o calcário perto do distrito com os silos de cimento);
  a pequena (1 bancada, o britador e 2 pilhas) e a grande (3 a 5 bancadas, a planta inteira); o estado de 0,25 a 0,9 (a esteira partida, a
  oficina sem o telhado, o talude desabado); a picape com a haste e a bandeirola. Sem os minérios do jogo (só o minério de ferro empobrecido do dono, nas bancadas e nas pilhas, a seção 1.1): a cava, a rocha, o britador, as esteiras
  e os caminhões. Um pacote novo nas Ruínas no molde do `residuos` (o sítio, a planta, os desenhos, as obras, o terreno reservado e o contrato
  para os outros mods); o `NaMineradora` do Carros (1C); o `/dd mineradora ir` e `contar`; uma fonte nova no medidor (a rara de longe, com o
  teto do aterro). O interior das obras dela (o escritório, a oficina, o vestiário) pela decoração, nas ondas 3 e 4. A ?6 respondida (18/10/2026): o minério de ferro empobrecido (a seção 1.1), da 1M.
- [x] **A** `cava_em_bancadas` — a cava em bancadas, a leira e os blocos de rocha · **1M** · [IN 28]
  Onde: a mineradora · uma por mina. Variações: de 2 a 5 bancadas; a encosta ou o poço com a rampa em espiral; o talude desabado (30% das
  cavas); o mato seco nas bermas velhas; a pilha de desmonte grande, pequena ou comida pela pá; a bomba de drenagem no fundo (50%, com a
  `bomba_centrifuga`, onda 3); de 0 a 6 matacões por bancada; a face com as meias-canas dos furos nas 3 rochas. Os 3 blocos novos da rocha.
- [x] **A** `britador_primario` — o britador de mandíbulas e o rompedor · **1M** · [IN 29] (nota 4, sobe a A: a mineradora pequena não existe sem ele)
  Onde: a mineradora · um por mina. Variações: o matacão preso na boca da moega (40%); o rompedor de pé, abaixado sobre uma pedra ou caído
  com o braço partido; um volante faltando; a moega vazia ou com o rachão velho; a cabine de comando no alto do muro (50%, com o
  `painel_de_controle` de hoje dentro). O bloco do volante no molde da `porta_do_cofre`.
- [x] **A** `pilhas_de_brita` — as pilhas cônicas e o silo de expedição · **1M** · [IN 31] (nota 4, sobe a A: idem)
  Onde: a mineradora · comum na mina, nunca fora. Variações: o cone inteiro; o comido pela pá (30%: a `pa_carregadeira` na frente entra na
  onda 3); o desmoronado; as 3 cores de rocha; de 2 a 6 pilhas; o silo de expedição com o basculante de hoje debaixo da comporta (25%). O pó
  de pedra e o rachão são blocos novos (com as camadas e o inclinado do cascalho).

#### Veículo novo

- [x] **A** `caminhao_fora_de_estrada` — o caminhão fora de estrada ⚑ · **1C** · [IN 36] ?1
  Onde: a mineradora · 2 a 6 por mina. Variações: de rodas, parado; a caçamba com o rachão (30%); sem um pneu (o eixo no calço; o
  `pneu_gigante` ao lado na onda 3); na oficina sem os pneus de trás, nos cavaletes; tombado de lado na leira (3%, um por mina no máximo); a
  ferrugem e os amassados de hoje; a caçamba basculada (15%, com a base 9, onda 3); o número da frota pintado (a ?1 respondida). O `NaMineradora`
  lê o contrato da 1M.
- [x] **B** `escavadeira_hidraulica` — a escavadeira de esteiras ⚑ · **3C** · [IN 37]
  Onde: a mineradora · 1 a 3 por mina. Variações: o descanso (a caçamba no chão); cavando a pilha de desmonte; carregando o caminhão (10%: o
  último carregamento); a casa girada de 0 a 180 graus; sem a caçamba (a `cacamba_solta_e_dentes` ao lado); a lança partida (5%); a cabine
  sem os vidros. Pede a base 9.
- [x] **B** `pa_carregadeira` — a pá carregadeira de rodas ⚑ · **3C** · [IN 38]
  Onde: a mineradora · 1 a 2 por mina. Variações: a caçamba no chão, levantada ou enfiada na pilha comida; cheia de brita; a junta virada;
  sem uma roda; sem a caçamba. Pede a base 9.
- [x] **C** `perfuratriz` — a perfuratriz de bancada ⚑ · **4C** · [IN 39]
  Onde: a mineradora · 1 por mina. Variações: a torre em pé na malha de furos; deitada ao longo do carro (o transporte); torta, caída para um
  lado; as hastes no carrossel ou no chão. Pede a base 9 (a torre até 90 graus).

#### Bloco novo

- [x] **B** `peneira_vibratoria` — a peneira vibratória e a torre de peneiramento · **3O** · [IN 30]
  Onde: a mineradora · 1 a 3 por mina grande. Variações: a torre inteira; uma mola partida; o deck de cima rasgado; a peneira de reserva no
  pátio, de lado; as telas de aço ou de borracha; a torre com um andar desabado. O bloco de 2 partes.
- [x] **B** `pneu_gigante` — o pneu gigante e o meio pneu de marco · **3O** · [IN 32]
  Onde: a oficina e as estradas da mina · 2 a 5 por mina. Variações: de pé; deitado; o meio pneu enterrado de marco (só nas estradas); com o
  aro ou só a borracha; gasto, cortado; 2 deitados empilhados (raro). A arte comum do pneu em escala, sem um quarto desenho; o bloco de 4
  partes.
- [x] **C** `cacamba_solta_e_dentes` — a caçamba de escavadeira solta e os dentes · **4R** · [IN 33]
  Onde: a oficina e a cava · 70% das minas. Variações: de boca para cima, para baixo ou de lado; com os 5 dentes, com 2 a 4 ou sem; a da pá
  carregadeira (mais larga, a lâmina reta); os dentes no monte, na caixa ou espalhados.

#### Variante ou estado novo

- [x] **C** `caminhao_pipa` — o caminhão-pipa vazio · **4C** · [IN 40]
  Onde: a mineradora; raro no aterro · 1 por mina (70%). Variações: a barra inteira, torta ou caída; o canhão para a frente, de lado ou o
  pivô vazio; amarelo ou branco; a mangueira de enchimento caída. Os extras novos do `CAMINHAO_TANQUE`. Vazio e seco.

#### Cena

- [x] **C** `malha_de_furos` — a malha de furos que nunca foi detonada · **4R** · [IN 35]
  Onde: o topo de uma bancada · rara (25% das minas). Variações: a malha completa sem a perfuratriz, ou pela metade com ela no meio da linha;
  o número de linhas e de colunas; os montinhos inteiros ou levados pelo vento. Sem explosivo.

### 3.8 A rua: o lixo de verdade e os jornais (14: A 3, B 9, C 2)

O dono: "latas no chão, garrafas plásticas no chão que não sejam meros pixels, mas que sejam realmente um objeto muito pequeno no chão, mas
que seja um objeto distinguível", e os jornais jogados nas ruas.

#### Capacidade nova de colocação

- [x] **B** base 3 — a calçada da frente (não conta entre os 289) · **3I** · [julgamento, a calçada da frente]
  O ao ar defronte da loja e da casa, fora da cota do lixo e da frente da porta (o modo do `LixoNasRuas`: o topo da calçada pela conta).
  Servem: as `mesas_na_calcada`, a `cena_bota_fora`, a `barricada_dos_moradores` (os móveis na pista), a `gaiola_de_botijoes` (se não for
  peça do posto), a cadeira na calçada do `quintal_e_varanda`, o rastro na calçada do `mercado_saqueado`.
- [x] **B** base 4 — o ENGANCHADO (não conta entre os 289) · **3I** · [julgamento, o enganchado]
  O bloco de ar ao lado da cerca, da grade, do portão ou do tronco, com o modelo encostado na face (como o PA de dentro), lendo o Volume.
  Serve a `sacola_enganchada`; nas cercas das obras de fora (o aterro, o presídio, as bases), pelas Ruínas.
- [x] **B** base 8 — o vento da cidade (não conta entre os 289) · **3I** · [julgamento, o vento]
  Um rumo sorteado por cidade: o lixo encosta do lado de baixo do vento. Servem: o `lixo_acumulado`, a `sacola_enganchada`, a folha presa do
  `jornal_dobrado`.

#### Veículo novo

- [x] **B** `carroca_de_catador` — a carroça de empurrar com o bag, o papelão e as latinhas · **3C** · [RU 13]
  Onde: o meio-fio junto das caçambas, o mercado, a feira, a portaria do aterro · ocasional. Variações: descansando nos varais; nivelada num
  caixote; tombada (o papelão escorregado, as garrafas e as latas rolando: a mancha do lixo de verdade); sem uma roda; vazia; as 3 cores; a
  carga cheia, pela metade ou só o bag; a de sucata e a de garrafas (do `carrinho_de_catador`, fundido). Fora da Mistura, por um sorteio
  próprio no molde do `NaColeta`; a arte comum do pneu.

#### Bloco novo

- [x] **B** `lixo_acumulado` — o lixo que o vento juntou · **3I** · [RU 9]
  Onde: as fachadas, os abrigos, os alambrados, as escadas do metrô, os térreos abertos · ocasional. Variações: encostado na parede; no
  canto; a faixa ao longo do muro e do alambrado; atrás do banco do abrigo; no pé da escada do metrô (com a areia que desceu); no térreo
  aberto (entrou pela vitrine); os 4 chãos dos biomas; o alto (10 px) e o baixo (4 px). A colisão em degraus de até 8 px, que não fecha o
  caminho. Pede a base 8; o metrô pela base 10.
- [x] **C** `lixeira_de_coleta_seletiva` — a seletiva de 4 cores, a de aro e a de inox · **4A** · [RU 11]
  Onde: a praça, a escola, o shopping, o mercado; o metrô, o abrigo da avenida · ocasional. Variações: a seletiva inteira, com um cesto
  virado ou faltando, tombada; a de aro com o saco inteiro, rasgado ou sem, com o poste torto; a de inox aberta, amassada, caída da parede;
  desbotadas pelo sol. A lixeira dupla do plano da decoração pode ser uma forma dela.

#### Variante ou estado novo

- [x] **A** `garrafa_pet` — a garrafa PET de verdade ⚑ · **1F** · [RU 2]
  Onde: a calçada, a sarjeta, os focos, o metrô; a lanchonete, a sala, a escola · comum. Variações: deitada, girada pelo lugar (a mais
  comum); de pé (rara, perto da parede e no canto); amassada, com os vincos; sem a tampa; o fundo cortado; os 3 corpos e as 5 cores das
  tampas e das faixas; o grupo de hoje refeito; dentro do bag da carroça; na meia-laje. Os estados novos no mesmo id da 1L (hoje uma pose só,
  de 2,5 px).
- [x] **A** `jornal_dobrado` — o jornal dobrado, enrolado, amarrado e preso; as revistas; os jornais na porta ⚑ · **1F** · [RU 6]
  Onde: a calçada, o ponto, a banca, a porta das casas; a sala · comum a rara (a porta). Variações: dobrado; enrolado (1 a 3); a pilha
  amarrada inteira ou rasgada; as revistas em leque; os 3 amarelados; o enrugado da chuva; os jornais na porta (2 a 5 enrolados empilhados na
  frente do portão, cada um mais amarelo que o de cima: a entrega que ninguém recolheu, pela porta do `PontosDeColeta`); o esquecido no banco
  do ponto; a folha presa no poste, no alambrado ou no vidro do abrigo (com a base 8, onda 3). Sem letra: as colunas em blocos de cinza.
- [x] **B** `casco_de_garrafa` — a garrafa de vidro inteira, a quebrada e o gargalo · **3I** · [RU 3]
  Onde: a porta do bar, a calçada, a praça; o bar, a cozinha · ocasional fora, comum no bar. Variações: de pé; deitada; o gargalo partido; só
  o gargalo; o fundo com os dentes; os cacos da cor; a 600 marrom, a long neck marrom e verde, a de vinho, a de cachaça; com e sem o rótulo
  liso; as `garrafas_de_vidro` de hoje refeitas; o engradado com os gargalos à mostra (a variante dos `engradados`).
- [x] **B** `saco_de_lixo_rasgado` — o saco rasgado, o aberto pelo nó, o murcho · **3I** · [RU 8]
  Onde: onde o saco já vai · comum (25 a 35% dos sacos). Variações: rasgado de lado, com o leque; aberto pelo nó, tombado; murcho e vazio; um
  dos sacos do grupo rasgado; as 3 cores; o leque com os miúdos novos. O estado novo no blockstate do saco: não ocupa mais a cota.

#### Objeto pequeno

- [x] **A** `latinha` — a latinha de alumínio de pé e a lata de conserva aberta ⚑ · **1F** · [RU 1]
  Onde: a calçada, a sarjeta, os focos, o metrô; o bar, a lanchonete, a cozinha · comum, na cota de hoje. Variações: de pé; deitada e
  girada (0°, 22,5°, 45°); amassada no meio (a ampulheta); pisada (o disco com o aro à mostra); as 6 cores, desbotadas fora e vivas dentro; a
  de conserva aberta, deitada, amassada, enferrujada (a arte da lata de conserva é a dos `produtos_no_chao`, da 1D); o par e o trio (as
  `latas_amassadas` refeitas); na meia-laje. O deslocamento pela posição (o OffsetType do jogo: conferir no MCP mcmodding no 1.20.1) ou os 4
  giros do FACING.
- [x] **B** `copo_descartavel` — o copinho de café, o copo com tampa e canudo, o copo americano · **3I** · [RU 4]
  Onde: o ponto de ônibus, a lanchonete, o metrô; o escritório, perto do bebedouro · ocasional. Variações: de pé; tombado (a tampa solta, o
  canudo fora); amassado; a pilha de copinhos encaixados; o copo americano inteiro e quebrado (o mesmo desenho dos `cacos_de_louca`); as 4
  cores das faixas. O foco novo do ponto pelo `Sinalizacao.pontosDeOnibus`.
- [x] **B** `embalagem_de_comida` — a caixa de pizza, a marmita de isopor, o saco de papel, a caixinha de suco · **3I** · [RU 5]
  Onde: a calçada do comércio; a lanchonete, a quitinete, a escola, a cela · ocasional. Variações: a caixa fechada, entreaberta ou aberta; a
  pilha de 2 a 4; a marmita fechada, aberta ou partida; o saco inteiro ou amassado; a caixinha de pé, deitada ou pisada; as cores. Nenhuma
  marca.
- [x] **B** `sacola_enganchada` — a sacola presa na cerca, na grade e no galho · **3I** · [RU 7]
  Onde: os alambrados, as grades, os portões, as árvores mortas, a cerca do aterro · ocasional. Variações: na grade e no portão; no alambrado
  (1 a 3 em fila na base); na concertina, rasgada nas farpas; no galho (1 ou 2 no alto); enrolada no cano; a cheia pendurada no portão; a
  cheia no chão encostada no muro; as 4 cores; mais do lado de baixo do vento. Pede as bases 4 e 8.
- [x] **B** `objetos_perdidos` — o guarda-chuva, o chinelo, o tênis, o sapato e o boné · **3I** · [RU 10]
  Onde: a calçada, a faixa de pedestre, o ponto, o metrô; a sala, o quarto · rara. Variações: o guarda-chuva fechado, aberto de boca para
  cima, virado pelo vento ou só a armação; o chinelo sozinho ou o par separado; o tênis de lado ou de sola para cima; o sapato social; o boné;
  as cores; mais guarda-chuva nas cidades da chuva ácida. O calçado do módulo do calçado (a seção 4); conta na cota como 1 coisa.
- [x] **C** `preso_no_fio` — a pipa e o tênis no fio · **4R** · [LA 39]
  Onde: os fios perto das vilas, os postes, as árvores mortas · rara. Variações: a pipa inteira; só a armação; a pipa na árvore morta; o
  tênis pendurado pelos cadarços; a sacola; a linha da pipa até o chão. O enfeite no vão (a base 7); o bloco pequeno sem colisão para o poste
  e a árvore.

#### Cena

- [x] **B** `cena_bota_fora` — os móveis velhos na calçada que a coleta nunca levou · **3I** · [RU 12]
  Onde: a frente das casas; o terreno baldio · rara (λ 0,2 a 0,4). Variações: o da mudança (o `colchao_no_chao` em pé, as caixas, as malas, o
  sofá); o da reforma (o entulho, a privada e a pia arrancadas, o vaso quebrado); o da limpeza de casa (a TV, a cadeira, o tapete enrolado, os
  sacos); o grande do terreno baldio (8 a 15 coisas, os pneus: o descarte irregular). Pede a base 3; o terreno baldio pede a leitura dos lotes
  vazios da planta.

### 3.9 A rua: a calçada, o ponto e a rua da vila (9: A 1, B 7, C 1)

#### Estrutura nova

- [x] **B** `banca_de_jornal` — a banca de chapa, a origem dos jornais da rua · **2R** (+3I) · [RU 33]
  Onde: a praça da vila, os cantos da rotatória, a praça seca das torres · ocasional. Variações: fechada (as portas abaixadas, o cadeado);
  aberta e revirada (os expositores vazios e os jornais espalhados em leque na calçada); tombada; arrombada (uma porta no chão); desbotada; as
  3 cores; queimada (o queimado estático) e só a armação (da `banca_de_jornal` das lacunas, fundida). O desenho nas Ruínas; os jornais e as
  revistas, de dentro e da calçada, pela decoração.
- [x] **B** `abrigo_de_alvenaria` — o ponto de ônibus da vila e o da beira da rodovia · **2R** · [RU 21]
  Onde: os pontos da vila; o acostamento perto das vilas · ocasional na vila, rara na rodovia. Variações: o da vila; o da rodovia com a baia e
  a trilha; o de madeira (as tábuas mortas e a telha: a Floresta Morta); inteiro; sem o teto; meio desabado; só o banco; a pintura
  descascada; o lixo no canto, os copos e o jornal no banco (a decoração). O ônibus parado no ponto é o de hoje.

#### Bloco novo

- [x] **A** `orelhao` — o telefone público da calçada · **1R** · [RU 37] ?8
  Onde: as calçadas, as praças; o mezanino do metrô (pela base 10) · ocasional. Variações: inteiro; o fone pendurado pelo fio, parado; sem o
  fone; sem o aparelho (só a concha e os parafusos); a concha rachada, furada ou faltando um pedaço; o poste torto; caído (a concha no chão,
  o poste deitado pelas juntas); a fileira de 2 e de 3; as 4 cores. Na `Sinalizacao`, com a reserva. Mudo.
- [x] **B** `tampa_de_bueiro` — a tampa de ferro, a grelha da sarjeta e a tampa da caixa da calçada · **2R** · [RU 31]
  Onde: as ruas, as avenidas, as sarjetas, as calçadas · comum (sorteada). Variações: a tampa inteira, rachada, afundada, deslocada ou
  sumida (o poço de 1 a 2 blocos com o anel, o degrau de ferro e o lixo no fundo: raso, sem perigo); a grelha inteira, entupida, sem uma
  barra ou sumida; a tampa da calçada aberta e vazia (os cabos levados). Os blocos novos de asfalto e de calçada nos pisos dos biomas, com a
  laje; o poço longe das linhas do metrô; os carros desviam pelas reservas.
- [x] **B** `calcada_de_cada_lote` — o retalho da calçada brasileira · **2R** · [RU 34] ◆
  Onde: todas as calçadas, lote a lote; as praças · comum (sorteada por lote). Variações: os 7 materiais (o ladrilho, a pedra portuguesa, a
  lajota, o caco, a terra...); os 4 desenhos e as 3 cores do ladrilho; as ondas e o geométrico da pedra portuguesa; inteiro, com peças
  faltando, rachado, remendado; o degrau entre os lotes; a pedra portuguesa na praça da vila (30%) e nos cantos da rotatória (30%). A
  `Estrada` e o `Leito` sabem o lote de cada trecho (a leitura do `PontosDeColeta`); a sapata dos postes continua de concreto.
- [x] **B** `cartaz_colado` — o lambe-lambe nos muros, nos postes e nos tapumes · **3R** · [RU 35]
  Onde: os muros, as fachadas cegas, os postes, as escadas do metrô; dentro, a espera do posto, o corredor e o consultório (do
  `cartaz_de_saude`, fundido: a 4S põe no CIMA) · ocasional. Variações: o grupo de 3 a 8; o solitário; rasgado até a altura da mão; as
  camadas; desbotado; enrugado; no poste (o anel); no tapume; no vidro do abrigo; os 6 pictogramas de saúde. Só imagem: o jogo de imagens do
  `painel_de_anuncio` (1R). A Peca nova no desenho do muro e da fachada.
- [x] **B** `comercio_ambulante` — o triciclo de carga e os carrinhos de pipoca, de cachorro-quente e de picolé · **3D** (+3C) · [RU 18]
  Onde: a praça, a frente da escola (a base 5), a saída do metrô (a base 10) · ocasional. Variações: o triciclo do picolé, dos churros, do
  gás; os carrinhos fechados, abertos ou revirados; tombado de frente; sem as rodas, num tijolo; o vidro quebrado; o guarda-sol fechado,
  rasgado ou caído; a ferrugem e o desbotado. Os carrinhos de 2 blocos na receita da praça; o triciclo no Carros; o botijão de hoje; o
  guarda-sol das `mesas_na_calcada` e a caixa de isopor (a seção 4).
- [x] **C** `pilarete` — o pilarete de aço e o frade de concreto · **4R** · [RU 32]
  Onde: as esquinas, a frente dos prédios grandes, os acessos do metrô, as praças · ocasional. Variações: inteiro; torto (batido); arrancado
  (a chapa com os 4 tocos); caído; o frade rachado ou rolado para fora da fila; a fila com e sem a corrente; as listras e o cinza. O carro
  batido nele pelo Carros; os carros desviam pelas reservas.

#### Cena

- [x] **B** `barricada_dos_moradores` — a rua fechada com o que havia · **3R** (+3C, +3I) · [LA 40]
  Onde: uma rua de vila · raríssima. Variações: a dos carros; a dos móveis; a dos pneus e dos tambores; rompida (um carro empurrado, os móveis
  espalhados na pista); dupla (duas linhas a 6 blocos). Um tipo novo na conta dos `Bloqueios` (as reservas para a Frota); os carros pelo
  `NoBloqueio`; os móveis grandes na pista pela decoração (a base 3).

### 3.10 A mobilidade (6: A 1, B 3, C 2)

#### Estrutura nova

- [x] **B** `estacao_de_compartilhados` — a doca das bicicletas, a zona dos patinetes e a bicicleta da frota · **2R** (+3C) · [RU 15] ?11
  Onde: as calçadas da metrópole, perto do metrô · ocasional (6 a 9 por metrópole). Variações: a doca com 0 a 3 bicicletas (60% vazia); uma
  trava arrancada; a bicicleta da frota depenada presa; o totem caído, a tela estilhaçada, sem o painel solar (levado); só a chapa com os
  parafusos; a zona com a pintura apagada e 0 a 4 patinetes dentro e fora; os postes de recarga tortos; a bicicleta da frota largada longe. A
  peça na `Sinalizacao` com a reserva e o contrato `estacoes(trecho)`; a bicicleta da frota e os patinetes na zona pelo Carros (3C).

#### Veículo novo

- [x] **A** `patinete` — o elétrico de aluguel, o particular e o de criança ⚑ · **1C** · [RU 14] ?11
  Onde: as calçadas da metrópole, os acessos do metrô, as praças · ocasional na metrópole. Variações: deitado de lado (o mais comum); de pé
  no descanso; encostado na parede, no poste, na lixeira ou no arco; dobrado (o particular); na sarjeta; a pilha de 2 a 4; sem a roda da
  frente; o guidão partido; a bateria arrancada (a caixa vazia debaixo do deck: a energia é a moeda, a ideia só mostra a falta); as cores da
  frota por cidade. O tipo novo de duas rodas no fim do `TipoDeCarro`; o `NaCalcada` com a terceira classe; o encostado e a pilha na
  `Postura`. A zona da estação (2R) e o patamar do acesso (a base 10).
- [x] **C** `bicicleta_infantil` — a bicicleta aro 16 com as rodinhas · **4C** · [RU 16]
  Onde: as calçadas da vila, as praças, a frente da escola · rara. Variações: de pé nas rodinhas (a única bicicleta que fica de pé
  sozinha); apoiada numa rodinha; tombada sem uma rodinha; encostada no muro; com e sem a cestinha; as 5 cores.
- [x] **C** `onibus_articulado` — o ônibus de sanfona e o canivete atravessado na avenida · **4C** · [RU 19]
  Onde: as linhas de ônibus das avenidas da metrópole · rara. Variações: reto, encostado no ponto, as portas abertas; o canivete (as caixas a
  20 a 60 graus, a avenida fechada); a sanfona rasgada; a caixa de trás desengatada; tombado (só a de trás); as cores da cidade. Dois tipos
  ligados como os vagões (o engate adaptado à rua).

#### Variante ou estado novo

- [x] **B** `bicicleta_estados_novos` — a presa e depenada, a encostada, a empenada, a de entrega · **3C** · [RU 17]
  Onde: as calçadas, os bicicletários, os postes da metrópole · ocasional a rara. Variações: presa sem a roda da frente, sem as duas, sem o
  selim ou sem o guidão; a corrente caída; o cadeado em U e o cabo; encostada na parede, no muro, na árvore, na lixeira, no poste; empenada;
  a de entrega com a caixa lisa fechada ou aberta; a roda solta, o quadro e o selim soltos (as PECA novas). Hoje a bicicleta sai sempre com
  as rodas.
- [x] **B** `taxi` — o táxi na cor da cidade, o ponto de táxi e o ponto de mototáxi · **3C** (+3R) · [RU 20] ?1
  Onde: as ruas da metrópole, a frente do hospital e da estação; a praça da vila · ocasional. Variações: o sedã e o hatch; as 6 cores por
  cidade; com e sem o luminoso (o caído ao lado); a faixa xadrez nas portas; o ponto com a fila, com um só ou vazio (as vagas pintadas e a
  guarita); a guarita inteira, sem a porta ou tombada; o mototáxi com 2 a 5 motos e os coletes (o número do colete pintado: a ?1 respondida). A
  pintura nova e o luminoso no Carros; as vagas e a guarita na `Sinalizacao`.

### 3.11 O metrô (9: A 3, B 5, C 1)

O dono: "posters nas paredes, coisas do gênero".

#### Capacidade nova de colocação

- [x] **A** `metro_na_decoracao` — o metrô chega à decoração · **1F** · [RU 23]
  Pôr fora dos `Predio`: o chão da plataforma (a rasa e a ilha), o mezanino, os patamares do acesso, a passagem pela parede, o lastro (o lixo
  que caiu na via), a mancha na frente das portas abertas dos vagões; o CIMA na parede de azulejo (o extintor, o relógio de hoje); os
  empréstimos: o `assento_de_embarque` (o perfurado, de um lado só), o `monitor_de_voo` pendurado, a `placa_de_pictograma`, o
  `abrigo_de_mangueira`, cada um quando existir. A ordem do chunk: o metrô, os ganchos DEPOIS, a decoração; o teste de determinismo da ordem
  dos chunks. Pede a base 10.
- [x] **A** base 10 — as consultas do metrô para os outros mods (não conta entre os 289) · **1R** · [RU 23]
  As consultas puras novas no `estrada/PlanoDoMetro` e na `cidade/PlantaDoMetro`, no molde de `cotaEm()` e `arrancadoEm()`: a plataforma, o
  mezanino, o patamar, a parede de azulejo, o lastro. Servem: o `metro_na_decoracao`, o `lixo_acumulado` (o pé da escada), o
  `comercio_ambulante` e o `patinete` (o patamar), o `copo_descartavel` (a plataforma), a `lixeira_de_coleta_seletiva` e o `orelhao` (o
  mezanino).

#### Bloco novo

- [x] **A** `painel_de_anuncio` — o anúncio sem palavra: o painel do metrô, o mupi do abrigo, o outdoor ⚑ · **1R** · [RU 22] ?12
  Onde: as paredes do metrô (comum), os abrigos, os telhados das avenidas, a entrada da cidade, os lotes vazios. Variações: os 4 tamanhos; as
  12 imagens (só imagem, sem letra; a garrafa escura com a onda branca no fundo vermelho fica, sem o nome: a ?12 respondida); inteiro e desbotado; rasgado em tiras, com o cartaz de antes por baixo; sem
  o cartaz (as marcas da cola); o acrílico trincado ou estilhaçado; a moldura torta ou caída; o outdoor sem as placas, com as camadas velhas,
  tombado, no telhado (do `outdoor`, fundido). Um `Material` novo na casca da parede do metrô; a ponta do abrigo na `Sinalizacao`; o outdoor
  pelo desenho do edifício. O mesmo jogo de imagens serve o `cartaz_colado`.
- [x] **A** `mapa_do_metro` — a faixa da linha e o mapa da rede, sem nenhuma letra ⚑ · **1R** · [RU 24] ?11
  Onde: as plataformas, o mezanino, o patamar; o vagão (pelo `vagao_do_metro_por_dentro`) · comum no metrô. Variações: a faixa curta (3) e a
  longa (8); o mapa da rede de 2 × 2 e de 3 × 2; inteiro e desbotado; riscado (as riscas claras de 1 px, nunca letra); um ladrilho
  faltando; a moldura pendurada ou caída; o acrílico trincado; as 4 cores das linhas. Feito da rede de verdade (as linhas, as estações em
  ordem, as baldeações): o jogador conta as estações. ~40 texturas por código.
- [x] **B** `catraca` — a catraca de verdade e o portão de serviço · **2R** · [RU 25] ◆
  Onde: o mezanino; a passagem da estação rasa · comum onde há catraca. Variações: inteira, o braço travado; o braço caído (a passagem
  liberada); sem o braço; a tampa aberta com o cofre do bilhete vazio; arrancada (a chapa com os parafusos); tombada; o portão de serviço
  fechado, aberto (60%) ou arrancado. O `PlanoDoMetro` troca a GRADE de hoje pela catraca nas mesmas colunas; o caminho nunca fecha.
- [x] **B** `maquina_de_bilhetes` — a máquina de bilhetes e o guichê da bilheteria por dentro · **2R** · [RU 26]
  Onde: o mezanino, o patamar da rasa · comum no metrô. Variações: inteira; a tela estilhaçada; arrombada (a porta aberta, o cofre vazio);
  tombada de cara no chão; sem a frente; o guichê com o vidro inteiro, trincado ou sem; por dentro, a giratória tombada, a papelada e a gaveta
  aberta (os móveis de hoje, pela base 10). No molde do `caixa_eletronico`.
- [x] **B** `portao_sanfonado` — a grade pantográfica · **2R** · [RU 29] ◆
  Onde: os acessos do metrô, as fachadas das lojas, as farmácias · ocasional. Variações: fechado com o cadeado (fecha a passagem); meio
  aberto; aberto, o feixe no canto; arrombado (as barras do meio dobradas a 22,5°); caído; o cadeado cortado com a corrente pendurada. A
  regra da única entrada do acesso; a Peca nova na fachada da loja.

#### Variante ou estado novo

- [x] **B** `vagao_do_metro_por_dentro` — o mapa sobre as portas, os anúncios, as alças, os assentos, o lixo · **3C** · [RU 28]
  Onde: o vagão do metrô; a plataforma das portas abertas · comum a rara. Variações: a faixa do mapa inteira ou arrancada; os anúncios
  inteiros, rasgados ou sem; as alças penduradas e caídas; os preferenciais nas 2 cores; o lixo pouco ou muito; o tranco (tudo jogado para a
  frente no vagão contra o desabamento); a mancha na plataforma; os esquecidos; a cabine revirada. Os acessórios novos do `VAGAO_DO_METRO`
  (a textura, hoje 512 × 320, pode pedir mais folha); a arte do `mapa_do_metro` e do `painel_de_anuncio`.
- [x] **C** `via_do_metro` — o terceiro trilho, o sinal do túnel, os números, a manutenção parada · **4R** (+4C) · [RU 27] ?1
  Onde: a via e os túneis do metrô · comum (o trilho) a raríssima. Variações: o terceiro trilho inteiro, sem a tábua, a tábua no lastro,
  arrancado (os isoladores nus) ou torto no desabamento; o sinal inteiro, com uma lente quebrada, torto ou caído (a cabeça do
  `sinal_de_mastro`); os números do túnel e da plataforma (pintados pela 1R na onda 1: a ?1 respondida); o auto de linha parado no túnel com os cones. Um bit novo na
  variante do TRILHO, só no metrô; a trava do vão do `VagoesDoMetro` passa a contar o terceiro trilho e o sinal.

#### Cena

- [x] **B** `cena_abrigo_no_metro` — a estação que virou abrigo · **3I** · [RU 30]
  Onde: uma estação por metrópole · raríssima. Variações: na ponta da plataforma; no mezanino; arrumado (a última noite); revirado às pressas;
  com o vagão parado ao lado, as portas abertas. O `colchao_no_chao` e os empréstimos das Ruínas (o catre, a caixa militar, os galões, o
  varal, a lona, a mesa dobrável); o `SAL_CENAS`.

### 3.12 O comércio: o mercado, a padaria, o açougue, as lojas, o bar e o restaurante (22: A 6, B 5, C 11)

O dono: as prateleiras de supermercado quebradas, "com algum andar caído da prateleira, elas espalhadas no chão".

#### Capacidade nova de colocação

- [x] **B** `caras_novas_da_loja` — a padaria, o açougue e o material de construção · **3D** · [CO 13] ◆
  Os ambientes no fim do `Ambiente` (PADARIA, ACOUGUE, MATERIAL_DE_CONSTRUCAO) com as receitas; os cantos do açougue e da padaria no mercado
  grande. Variações: a padaria de esquina (a máquina de café, as banquetas); a padaria pequena de vila (o forno de uma porta); o açougue de
  rua; os cantos no mercado; o material de construção. 12% das lojas: o sorteio da cara muda só nelas (a digital das receitas muda de
  propósito, só nelas).

#### Bloco novo

- [x] **B** `balcao_refrigerado` — o balcão de vidro curvo com as bandejas vazias · **3D** · [CO 8]
  Onde: o fundo do mercado, o açougue, a padaria · todo açougue; 35% dos salões. Variações: inteiro; sem as bandejas; o vidro estourado (os
  cacos de janela de hoje, dentro e na frente); a ponta fechada com a chapa; o gasto (a borracha da porta de trás pendurada). A fila emendada
  (o desenho da longarina); o vidro espremido na face (a lição da estufa).
- [x] **B** `forno_de_padaria` — o forno de lastro de três portas, frio · **3D** · [CO 10]
  Onde: a padaria, o canto da padaria do mercado · 85% das padarias. Variações: as portas fechadas; uma aberta (a pedra vazia, uma
  assadeira dentro); a porta caída na frente; o gasto (o visor trincado, a fuligem velha na boca); o forno pequeno de uma porta (a padaria de
  vila). Nada aceso.
- [x] **C** `carrinhos_encaixados` — a fila de carrinhos encaixados e o carrinho com as compras · **4D** · [CO 5]
  Onde: a entrada do mercado · uma fila em 45% dos salões. Variações: a fila de 3; a de 2 com o vão; a fila torta; tombada, ainda encaixada;
  o gasto; o solto com as compras, sem uma roda ou amassado. O carrinho solto vira bloco com variante.
- [x] **C** `trilho_de_ganchos` — a barra de inox com os ganchos vazios · **4D** · [CO 9]
  Onde: a parede do açougue · 70% dos açougues. Variações: todos os ganchos; faltando ganchos; a barra solta de uma ponta, os ganchos
  escorregados; a ferrugem escorrida na parede; os ganchos caídos no chão. Vazio, sem carne.
- [x] **C** `expositor_de_paes` — a estante com os cestos de vime inclinados, vazios · **4D** · [CO 11]
  Onde: a padaria; a vendinha e a lanchonete (10 a 15%) · toda padaria. Variações: os três cestos vazios; um faltando; o cesto caído de boca
  para baixo; tombado; o gasto (o vime desfiado).
- [x] **C** `carrinho_de_assadeiras` — a estante de rodinhas com as assadeiras e as bandejas · **4D** · [CO 12]
  Onde: a padaria, a cozinha do restaurante; os refeitórios da base, do presídio e da indústria (as bandejas do bandejão, do
  `carrinho_porta_bandejas`, fundido) · 60% das padarias. Variações: cheio; metade; vazio, só os trilhos; tombado com as assadeiras em leque;
  adernado sem uma roda; o gasto.
- [x] **C** `latas_de_tinta` — as latas de 18 litros com o escorrido seco e o pincel duro · **4D** · [CO 15]
  Onde: o material de construção, a garagem, a obra · 80% das lojas de material. Variações: a pilha de 2 fechadas; três de cores diferentes;
  a aberta com a crosta e o pincel; tombada com a mancha de tinta seca no chão (a crosta chata, nada líquido); a vazia amassada.
- [x] **C** `bancada_de_inox` — a mesa de cozinha profissional com as panelas embaixo · **4D** · [CO 19]
  Onde: o restaurante, a lanchonete, a padaria, o açougue · 50% das cozinhas de restaurante. Variações: com as panelas; vazia; com a tábua
  de corte e o escorredor; a prateleira de baixo caída torta; o gasto, uma panela no chão.
- [x] **C** `coifa` — a coifa de inox com a fuligem velha · **4D** · [CO 20]
  Onde: em cima do fogão industrial · 55% dos fogões do restaurante. Variações: inteira; torta, um lado despencado; caída no chão ao lado do
  fogão; sem os filtros; a gordura escorrida.
- [x] **C** `gaiola_de_botijoes` — o depósito de gás da porta · **4R** · [LA 15]
  Onde: o posto, a vendinha, o mercado · ocasional. Variações: cheia; pela metade; vazia com a porta arrancada (o gás foi o primeiro a
  sumir); aberta com os botijões tombados; tombada de frente; só a gaiola amassada. A peça no fim do desenho do posto e da loja (a prova do
  limite do hash; ou a base 3); o botijão emprestado.
- [x] **C** `moenda_de_cana` — a garapeira · **4D** · [LA 24]
  Onde: a feira · ocasional. Variações: com o feixe encostado; sem o motor (levaram); tombada, o volante solto; a manual; o bagaço espalhado
  em volta. Seca.

#### Variante ou estado novo

- [x] **A** `gondola_com_andar_caido` — a gôndola com o andar de cima caído; a prateleira despencada ⚑ · **1D** · [CO 1]
  Onde: o mercado, a vendinha; a farmácia (a prateleira de remédios, da `prateleira_de_remedios_desabada`, fundida) · 40 a 55% dos salões, 1
  a 4 gôndolas. Variações: o andar de cima caído; os dois em V; o esqueleto; o gasto; a ponta caída à esquerda ou à direita; na prateleira de
  parede, a tábua pendurada de um lado; na de remédios, o andar do meio, o de cima ou os dois caídos. A `gondola`, a `prateleira_de_parede` e
  a `prateleira_de_remedios` passam a bloco com variante (o 0 é o de hoje); a troca no lugar pelo pós-passe (a digital das receitas não
  muda).
- [x] **A** `gondola_ultimos_produtos` — a gôndola com os últimos produtos contados · **1D** · [CO 4] (nota 4, sobe a A: é o mesmo bloco da gôndola com o andar caído)
  Onde: o mercado, a vendinha · 30 a 45% das gôndolas. Variações: os últimos de pé; o último produto sozinho; as cores pela posição; o gasto
  (tombados e desbotados); na prateleira de parede, a fileira de latas com o vão. As variantes 4 e 5 da mesma gôndola; os modelos dos
  `produtos_no_chao`.
- [x] **A** `caixa_registradora_arrombada` — a gaveta puxada, a tela furada · **1D** · [CO 6] (nota 4, sobe a A: o `mercado_saqueado` precisa dela)
  Onde: os balcões com caixa, o caixa de mercado · 20 a 35% dos caixas; 70 a 80% no saque. Variações: a gaveta puxada e vazia; a gaveta
  caída no chão; a registradora arrancada (só o pé e o fio); com as notas em volta (as `cedulas_espalhadas`, onda 3); o caixa de mercado de
  gaveta pendurada e esteira cortada. O `balcao_com_caixa` e a `caixa_de_mercado` ganham variante.
- [x] **C** `balcao_chopeira_e_cafeteira` — a chopeira e a máquina de café no balcão · **4D** · [CO 21]
  Onde: o bar, a padaria, a lanchonete · 35% dos bares; 50% das padarias. Variações: a chopeira inteira ou com uma torneira arrancada; a
  máquina com ou sem as xícaras, o porta-filtro solto; o gasto (o cromado manchado). Os desenhos 4 e 5 do `balcao`.

#### Objeto pequeno

- [x] **A** `prateleiras_caidas` — as tábuas da gôndola soltas no chão ⚑ · **1D** · [CO 2] (nota 4, sobe a A: "elas espalhadas no chão" é a outra metade do pedido)
  Onde: o corredor, na frente da gôndola quebrada · só com ela (85% delas). Variações: duas cruzadas; três em leque com os produtos no meio;
  uma com a mão-francesa presa; a tábua dobrada em V; o gasto; 2 arranjos pela posição.
- [x] **A** `produtos_no_chao` — as latas, a garrafa de óleo, os pacotes e as caixinhas caídos ⚑ · **1D** · [CO 3]
  Onde: o mercado, o estoque, a vendinha · 35 a 50% dos salões. Variações: as latas (duas de pé, uma deitada, uma amassada); o pacote
  rasgado com o grão espalhado; as caixinhas e a longa vida (uma esmagada); a mistura; o fardo de longa vida com o plástico rasgado; 2
  arranjos e as cores das faixas. Sem letra. Desenha a lata de conserva que a `latinha` usa.
- [x] **B** `manequim_desmontado` — o tronco, a cabeça lisa e o braço no chão · **3D** · [CO 17]
  Onde: a loja de roupa, o shopping · 25 a 35% das lojas de roupa. Variações: o tronco e a cabeça; o braço longe; só o pé com a haste; o
  tronco caído na vitrine; a blusa vermelha, azul ou branca encardida. Nada com rosto.
- [x] **C** `roupas_no_chao` — as roupas e os cabides largados · **4D** · [CO 18]
  Onde: a loja de roupa, o quarto, a lavanderia · 30 a 40% das lojas de roupa. Variações: só os cabides (a loja varrida); o monte com os
  cabides; uma blusa aberta; o monte no guarda-roupa aberto (o `estado_aberto`); o gasto.

#### Cena

- [x] **A** `mercado_saqueado` — o saque do mercado ⚑ · **1D** · [CO 7]
  Onde: o MERCADO · rara: 3% dos mercados, uma por prédio. Variações: o saque leve (só o fundo, as geladeiras e os caixas); o pesado (o salão
  inteiro); com o rastro na calçada (com a base 3, onda 3); só o estoque; o dominó (3 gôndolas tombadas no mesmo rumo). Usa as gôndolas, as
  prateleiras caídas, os produtos, a caixa arrombada e o `estado_aberto` (todos na 1D) e os carrinhos de hoje; o `SAL_CENAS`.
- [x] **B** `mesas_na_calcada` — as mesas e as cadeiras do bar na calçada; o guarda-sol · **3I** · [CO 23]
  Onde: a calçada do bar, da lanchonete, da padaria · 25% dos bares. Variações: uma mesa e duas cadeiras; três mesas, uma tombada; o
  guarda-sol aberto ou caído atravessado; só as cadeiras empilhadas na fachada. O guarda-sol é bloco novo (do `guarda_sol`, fundido: também na
  feira e no quintal): aberto, rasgado, fechado, tombado, só as varetas, sem o pé. Pede a base 3.

### 3.13 O escritório e o banco (8: A 0, B 2, C 6)

#### Veículo novo

- [x] **B** `carro_forte` — o carro-forte e o arrombado da estrada · **3C** · [LA 23]
  Onde: a frente do banco, a rodovia · rara; a cena, raríssima. Variações: parado inteiro; a porta de trás aberta com os malotes no chão; o
  arrombado (a porta de trás arrancada a 1 a 3 blocos, a lateral rasgada, o queimado estático em volta, as cédulas na pista, os furos de bala
  na lataria como nas placas; em 40%, a viatura batida atrás); capotado no acostamento; as cores. A mancha "cédulas" na
  `Carga`; a cena na Frota (o molde do batido no poste).

#### Bloco novo

- [x] **C** `persiana` — a persiana de alumínio · **4D** · [CO 24]
  Onde: as janelas do escritório e do banco · troca 45% das cortinas deles. Variações: baixada; a meia altura; torta (uma cordinha partida);
  caída (o trilho solto de uma ponta); o gasto.
- [x] **C** `caixas_de_arquivo` — a pilha do arquivo morto · **4D** · [CO 27]
  Onde: o escritório, o banco · 25 a 35% das salas. Variações: a pilha arrumada azul ou amarela; a desabada (uma aberta com as pastas e as
  folhas saindo); a de papelão pardo mofado; o gasto.
- [x] **C** `cofre_arrombado` — o cofre pequeno de porta forçada · **4D** · [CO 28]
  Onde: a diretoria, a agência, a vendinha, o estoque · raro, um por prédio. Variações: a porta aberta e vazio; a porta arrancada no chão;
  virado de costas; fechado e intacto (raríssimo: um guardado, para o loot overhaul); o gasto (o dial arrancado).
- [x] **C** `porta_giratoria` — a porta giratória do banco com o porta-objetos · **4R** · [LA 21] ◆
  Onde: a entrada do banco · comum no banco. Variações: inteira e travada; o vidro trincado ou estilhaçado (os estágios da 2G); só o
  cilindro; caída para dentro; arrombada; o porta-objetos aberto. A peça no fim do desenho do banco (`PrediosDoComercio`), com o sorteio
  próprio; o multibloco no molde da porta do cofre.

#### Objeto pequeno

- [x] **B** `cedulas_espalhadas` — o dinheiro que não vale nada · **3D** · [LA 22]
  Onde: o cofre, os caixas, o caixa eletrônico; a `caixa_registradora_arrombada` · ocasional. Variações: poucas; muitas, cobrindo o chão do
  cofre; os maços empilhados; com a papelada. As notas com os números do valor, sem palavra. O cofre como lugar da camada (a exceção no `Interiores`); o pé
  do caixa eletrônico pela calçada.
- [x] **C** `forro_caido` — as placas do forro rebaixado no chão · **4D** · [CO 25]
  Onde: o escritório, o banco, o shopping · 25 a 40% no prédio destruído. Variações: uma placa; duas sobrepostas; os pedaços com o pó
  branco; com o perfil torto por cima; o gasto. A placa pendurada pede a base 1.
- [x] **C** `computador_no_chao` — o gabinete aberto e esvaziado, o monitor de bruços · **4D** · [CO 26]
  Onde: o escritório, o banco, os eletrônicos · 20 a 35% das salas. Variações: o gabinete de pé aberto; deitado com o monitor de bruços; a
  tela estourada para cima; só o teclado e o estabilizador; 2 arranjos. A sala saqueada usa em 60%.

### 3.14 A casa (13: A 2, B 8, C 3)

#### Capacidade nova de colocação

- [x] **B** `quintal_e_varanda` — pôr no quintal e na varanda larga · **3D** · [CO 36] ◆
  O lote da casa e do sobrado: a varanda larga (os lados da porta), o quintal da frente, o corredor do lado, o fundo; a laje com a mureta; e,
  depois, a calçada da frente (a base 3). Lê o lote no Volume (o CHAO do `Arquiteto.quintal`, o PILAR e a TELHA_LAJE); o `Mobiliar` põe a céu
  aberto, como a praça e a feira. A varanda larga nas Ruínas muda o desenho só das casas com ela. 40 a 60% dos quintais seguem vazios.

#### Estrutura nova

- [x] **C** `garagem_da_casa` — a garagem embutida com a porta de aço · **4R** (+4D, +4C) · [CO 40] ◆
  Onde: as casas de corpo largo · 20% delas. Variações: fechada, a porta baixada; meio aberta; sem a porta; virada depósito (as caixas e a
  tralha, sem carro); desabada (o teto caído, o carro amassado debaixo). O desenho da casa nas Ruínas; a cara nova GARAGEM no `Ambiente`; o
  carro e a bicicleta pelo Carros. A parte da 4D (13/11/2026): a tralha da garagem sem o carro (a depósito com 2 a 5 coisas: as latas, as
  caixas, o carrinho de mão e os sacos de cimento, a prateleira, o pneu, o papelão) e a mancha de óleo na faixa vazia (o `Casa4D`).

#### Bloco novo

- [x] **B** `armario_aereo` — o armário na parede da cozinha, de porta pendurada · **3D** · [CO 29]
  Onde: a cozinha, a quitinete · 45 a 60% das cozinhas. Variações: fechado; uma porta pendurada por uma dobradiça; sem as portas (a louça
  que ficou); despencado; caído no chão com os cacos; o gasto. Começa a 4 px do bloco de cima, acima da torneira.
- [x] **B** `cadeira_de_fio` — a cadeira de área de fio de plástico · **3D** · [CO 37]
  Onde: a varanda, o quintal, a oficina · 55% das varandas largas. Variações: as 4 cores do fio; o gasto (os fios partidos); só a armação;
  tombada de costas; duas lado a lado viradas para a rua.
- [x] **B** `rede_de_dormir` — a rede listrada pendurada em barriga · **3D** · [CO 38]
  Onde: a sala, o quarto, a quitinete, a varanda, o quintal · 3 a 20%. Variações: inteira; rasgada; solta de uma ponta; caída no chão;
  desbotada. De parede a parede, como o varal. Parada.
- [x] **B** `churrasqueira` — a de alvenaria, a pré-moldada, a de tambor e a de ferro, frias · **3D** · [CO 39]
  Onde: o quintal, a varanda, a laje, o fundo do bar, a churrascaria · 6 a 10%. Variações: a de alvenaria com ou sem a grelha, os tijolos
  rachados, a desmoronada; a de ferro de pé ou tombada (o carvão e a cinza espalhados); a pré-moldada; a de tambor, de pé ou tombada (da
  `churrasqueira` das lacunas, fundida; o tambor de hoje); o espeto e a grelha largados em cima; o gasto (a fuligem escorrida). Nada aceso.
- [x] **B** `bau_de_brinquedos` — o baú pintado com a tampa aberta · **3D** · [CO 34] (nota 3, sobe a B: o `quarto_de_crianca` não se lê sem ele)
  Onde: o quarto de criança · 60% deles. Variações: a tampa aberta com os brinquedos; fechado (o guardado); aberto e vazio; tombado de
  frente, os brinquedos espalhados; as 4 cores. Sem rosto.

#### Variante ou estado novo

- [x] **A** `estado_aberto` — as portas e as gavetas abertas (o aberto é o vazio) · **1D** · [CO 30] ?2
  Onde: as geladeiras, o guarda-roupa, os armários, as gavetas; o armário de bombeiro e o de aço (o de armas aberto mostra as armas: a ?2 respondida; o desenho e o estado aberto do de armas são da 1F nesta onda, o [[plano-onda1]] 4.4) · 25 a 40%
  dos postos pela receita. Variações: a geladeira de porta aberta; a de bebidas aberta; o guarda-roupa com uma ou as duas portas e a roupa
  saindo; o armário de aço de porta torta; as gavetas puxadas; o armarinho do espelho aberto; a porta arrancada no chão e a porta torta
  pendurada (dos `armarios_arrombados`, fundido). O ESTADO novo no `BlocoMovel` e no `BlocoGuardado`; o guardado com loot fica fechado (o
  `Guardados` sabe a origem).
- [x] **A** `estado_quebrado` — a mesa manca, a cadeira desmontada, o sofá afundado, a TV estourada · **1D** · [CO 31]
  Onde: a casa, o restaurante, o bar, os eletrônicos · 5 a 15% de cada. Variações: as três mesas mancas; a cadeira desmontada; o sofá
  afundado; a TV estourada; a privada sem a tampa; o box sem o vidro; o balcão de vidro estourado; a cama de estrado partido. O ESTADO novo
  em 11 móveis (a cama nas duas metades); a taxa pelo estado do prédio, como o tombado. O terceiro jeito de o tempo agir.

#### Objeto pequeno

- [x] **B** `brinquedos_no_chao` — a bola, os blocos, o carrinho, o xilofone; o tapete de EVA · **3D** · [CO 35] (nota 3, sobe a B: idem)
  Onde: o quarto de criança, a sala, o quintal · 70% dos quartos de criança. Variações: a bola sozinha; os blocos espalhados; o carrinho de
  lado e o xilofone; o tapete de EVA inteiro ou faltando uma peça, a peça solta. Nada com rosto.
- [x] **C** `gaveta_no_chao` — a gaveta arrancada, de boca para baixo · **4D** · [CO 32]
  Onde: o quarto, a sala, a cozinha, o escritório · 15 a 25% dos quartos. Variações: de boca para baixo; de lado com a roupa saindo; duas
  empilhadas tortas; a de aço do arquivo com as pastas; a da registradora, vazia. Sai na frente do móvel aberto.
- [x] **C** `cacos_de_louca` — os cacos do prato de friso, a xícara, o copo americano · **4D** · [CO 22]
  Onde: a cozinha, o restaurante, o bar · 15 a 25%. Variações: o prato quebrado em leque; a xícara inteira e os cacos; o copo americano e os
  cacos (o desenho do `copo_descartavel`); a pilha de 3 pratos escorregada; 2 arranjos.

#### Cena

- [x] **B** `quarto_de_crianca` — a cara nova do quarto, com o berço (o `berco` nasce na 1D, na onda 1) · **3D** · [CO 33] ◆
  Onde: o menor quarto · 25% das casas com 2 quartos ou mais (é uma cara, não uma rara). Variações: o arrumado (a cama feita, os brinquedos
  no baú); o revirado; o de dois (duas camas de solteiro); o meio esvaziado; com ou sem a mesinha. A cara QUARTO_DE_CRIANCA no
  `Interiores.ambientes`; a colcha como variante da cama de solteiro (a base 6); o `bau_de_brinquedos` e os `brinquedos_no_chao`.

### 3.15 A obra parada (7: A 0, B 6, C 1)

#### Capacidade nova de colocação

- [x] **B** `restos_no_muro` — os móveis que sobraram no entulho · **3D** · [LA 6] ◆
  A linha MURO → RESTOS no `Ambiente.POR_NOME` (hoje NENHUM), ao ar pelo `Comodos.aoAr`; o RESTOS na lista `ONDE` dos móveis da casa.
  Variações: a cozinha que sobrou (o fogão e a geladeira junto da chaminé); o banheiro (a privada e a pia de pé no meio do nada); o quarto;
  a sala; só o lixo e um móvel; nada (40% dos muros). Sem arte nova.

#### Estrutura nova

- [x] **B** `andaime_com_tela` — o andaime com a tela verde rasgada · **3R** · [LA 5] ◆
  Onde: a fachada do esqueleto, a reforma · ocasional. Variações: inteiro com a tela; a tela só em cima, as tiras penduradas; sem a tela;
  desabado em parte (os tubos tortos, as pranchas no chão, a tela embolada); só os dois primeiros níveis; a tela verde, azul ou laranja. No
  fim do desenho do ESQUELETO, com o sorteio próprio (o molde dos pallets do mercado: a prova do limite).

#### Bloco novo

- [x] **B** `betoneira` — a betoneira parada · **3D** · [LA 1] ◆
  Onde: a obra (o esqueleto) · comum na obra. Variações: a panela de boca para cima com o concreto empedrado; de boca para baixo, o monte
  empedrado na frente; tombada, a panela solta; sem o motor (o cobre levado); laranja, amarela ou vermelha. Cria o ambiente OBRA (o ESQUELETO
  deixa de ser NENHUM: é o tipo mais numeroso sem móvel).
- [x] **B** `carrinho_de_mao` — o carrinho de mão de pedreiro · **3D** · [CO 16]
  Onde: a obra, o muro, a loja de material, o quintal, a feira, o aterro · 70% das obras paradas. Variações: de pé e vazio; com o entulho;
  com a massa empedrada ou um saco de cimento; encostado de pé na parede; de cabeça para baixo, encostado (como se guarda; do
  `carrinho_de_mao` das lacunas, fundido); tombado; sem a roda. A arte comum do pneu.
- [x] **B** `material_de_obra` — o cimento empedrado, o tijolo baiano, o bloco, a telha de fibrocimento · **3D** · [LA 3]
  Onde: a obra, a calçada da reforma; a loja de material, a garagem, o quintal (dos `sacos_de_cimento`, fundidos) · comum na obra.
  Variações: as cinco formas; a pilha pela metade; em cima do pallet emprestado; o saco desfeito (só a pedra com a forma dele); a pilha de 4 ou
  de 2 sacos; rasgada; tombada em leque. Desenha o saco empedrado que os `miudos_dos_silos` usam.
- [x] **B** `cacamba_de_entulho` — a caçamba estacionária de aço · **3R** · [LA 4]
  Onde: a frente do esqueleto e do muro, o lote vazio · ocasional. Variações: cheia até a boca (o entulho e o lixo por cima); pela metade;
  vazia, o fundo enferrujado; tombada com o entulho espalhado na rua; furada e amassada; as cores. O ponto novo no `PontosDeColeta` (o mesmo
  contrato `perto`); o bloco de 3 × 2; o foco do `LixoNasRuas` em volta.

#### Cena

- [x] **C** `cena_obra_parada` — a vala com as manilhas e o tapume · **4R** (+4D) · [RU 36]
  Onde: as ruas, os esqueletos, os lotes vazios · rara (a vala). Variações: a vala na calçada com as manilhas; a vala na pista com os cones e
  os cavaletes; o tapume em volta de um lote vazio; as manilhas inteiras e rachadas; a caçamba de entulho na frente. A vala rasa, longe do
  metrô; o tapume e a manilha são blocos novos. A parte da 4D (13/11/2026): o carrinho de mão e o material de obra nas células livres
  da vala e do tapume, e os sacos de cimento junto da caçamba (o `Rua4D`).

### 3.16 A praça, a escola e a igreja (9: A 0, B 3, C 6)

#### Capacidade nova de colocação

- [x] **B** base 5 — o ao ar na escola (não conta entre os 289) · **3D** · [julgamento, o ao ar na escola]
  A quadra e o pátio de terra da escola, ao ar (hoje a escola só tem os cômodos). Servem: a `mesa_de_pingue_pongue`, os
  `pneus_pintados_enterrados`, as `bandeirinhas` (a quadra), o `comercio_ambulante` (a frente da escola).

#### Estrutura nova

- [x] **B** `coreto` — o coreto da praça · **3R** (+3D) · [RU 38]
  Onde: o centro da praça da vila, o parque · ocasional. Variações: inteiro (a telha com falhas); sem o telhado (o telhado caído dentro); o
  telhado meio desabado; faltando 2 ou 3 colunas; a grade arrancada; a escada quebrada; as estantes de pé e tombadas; o de telha e o de chapa.
  O `Arquiteto.praca` e o desenho do PARQUE; a vocação da vila (o kit, onda 1).
- [x] **C** `pista_de_skate` — a pista do parque e o skate largado · **4R** (+4D) · [RU 39]
  Onde: o parque da metrópole; o skate solto (também no quarto) · ocasional. Variações: a pista inteira e rachada; o coping enferrujado; a
  rampa quebrada; o corrimão torto ou arrancado; a areia no pé das curvas; o skate de rodas no chão, de cabeça para baixo, partido, sem as
  rodas; os patins; o capacete. A parte da 4D (13/11/2026): o skate, os patins e o capacete largados na pista do parque e em 5% dos
  quartos (o `Praca4D`).

#### Bloco novo

- [x] **C** `mesa_de_pingue_pongue` — a mesa de concreto · **4D** · [LA 26]
  Onde: o pátio da escola, a praça, o parque · ocasional. Variações: inteira; sem a rede; rachada ao meio, uma metade caída; sem tinta; com
  os miúdos do lixo em cima. De 2 blocos (o molde da sinuca); pede a base 5.
- [x] **C** `tabela_de_basquete` — a tabela com o aro sem rede · **4R** · [LA 27] ◆
  Onde: as quadras da escola, do presídio e do parque · comum nas quadras. Variações: sem a rede; o aro torto; a tabela partida, só o aro; o
  poste torto; caída na quadra; a do presídio, de chapa furada com a rede de corrente. A peça no fim do desenho da quadra, com o sorteio
  próprio e a prova do limite.
- [x] **C** `confessionario` — o confessionário · **4D** · [LA 31]
  Onde: a nave · ocasional. Variações: com a cortina roxa ou vinho desbotada; a cortina rasgada; a porta arrancada; tombado de costas; sem o
  genuflexório; a madeira rachada. Sem símbolo.
- [x] **C** `velario` — a estante de velas apagada · **4D** · [LA 32]
  Onde: a nave · comum na igreja. Variações: cheio de tocos; vazio; tombado, os copinhos quebrados no chão; a fuligem na parede; as velas
  derretidas direto no chão de um canto. Nada aceso.

#### Variante ou estado novo

- [x] **B** `parquinho_quebrado` — o balanço, o escorregador e a gangorra quebrados; o trio variado · **3D** · [RU 40]
  Onde: a praça, o parque, a escola · comum dentro do parquinho. Variações: o balanço por uma corrente, no chão, sem as correntes, de trave
  torta; o pórtico tombado (das lacunas, fundido); o escorregador de rampa solta, furado, sem escada, tombado; a gangorra partida, sem
  assento, fora do eixo; o trio de 1, 2 ou 3 peças em disposições sorteadas. O estado quebrado com as formas pela posição.
- [x] **C** `pneus_pintados_enterrados` — o parquinho de pneu · **4D** · [LA 28]
  Onde: o pátio da escola, a praça · ocasional. Variações: a fileira reta; o arco; a minhoca; um que falta; um arrancado ao lado; as cores
  quase brancas. O pneu comum descido meio bloco, com a tinta em 6 cores (nenhum quarto desenho de pneu); pede a base 5.

#### Cena

- [x] **B** `bandeirinhas` — a festa junina que não aconteceu · **3D** · [LA 30] ?10
  Onde: a quadra da escola, a rua da vila · raríssima. Variações: o cordão colorido; desbotado; partido, pendurado de um lado; caído e
  embolado; só o barbante; a cena da rua (3 a 6 cordões atravessando a rua). A lenha da fogueira empilhada, apagada (a ?10 respondida: "não haverá fogo", nada aceso). O bloco do cordão no molde do varal; o `SAL_CENAS`; pede a base 5.

### 3.17 A rodovia, a ferrovia e o aterro (8: A 0, B 4, C 4)

#### Estrutura nova

- [x] **B** `borracharia_de_estrada` — a borracharia com o pneu branco no poste · **3R** · [LA 16]
  Onde: a beira das rodovias · ocasional. Variações: de tábua; de chapa; de tijolo à vista; desabada (o telhado no chão, o pneu-placa caído);
  com a carcaça de um carro no pátio; só o pneu-placa e o chão de terra. Um lugar novo na `PlantaDaRodovia` (o molde do posto); o tipo novo
  no fim do `Predio.Tipo` e a linha no `Ambiente.POR_NOME` (a OFICINA de hoje) no mesmo commit (a reserva da onda 3); o pneu-placa é o pneu
  comum pintado.
- [x] **B** `cerca_e_porteira` — a cerca de arame farpado e a porteira · **3O** · [LA 18]
  Onde: a beira das rodovias entre as cidades · comum (a porteira ocasional). Variações: inteira; caída (os mourões deitados, o arame no
  chão); arrebentada; só os mourões; a porteira aberta, fechada, caída ou só os batentes; com o estrado dos latões. Uma obra linear nova no
  molde da `RedeDaRodovia`; os mourões fogem dos postes, das placas, dos postos e das passagens; a porteira no molde da cancela.
- [x] **C** `lixao_da_vila` — o vazadouro a céu aberto · **4R** (+4C) · [LA 14]
  Onde: a franja de ~10% das vilas · rara. Variações: o pequeno; o grande com o barraco e os fardos; o queimado (o queimado estático em 40%
  do chão); o meio coberto pela terra do bioma; o da beira da rodovia. Um sítio novo no molde do aterro, mais simples (sem terraplenagem); o
  foco grande reusado; a carcaça do Carros. Entra no medidor (as raras de longe).

#### Bloco novo

- [x] **B** `defensa_metalica` — o guard-rail · **3R** (+3C) · [LA 17]
  Onde: as pontes, os aterros altos, as curvas · comum na estrutura. Variações: inteira; amassada para fora (a cena nova do carro batido
  nela, pelo Carros no molde do `NoPoste`); arrancada (2 a 6 faltando, um pedaço pendurado na encosta); a lâmina no chão, os postes de pé; os
  postes tortos; a ferrugem forte. O painel que emenda; a `Estrada` (nenhum bloco da pista muda).
- [x] **B** `cruz_de_beira_de_estrada` — a cruz com as flores e a capelinha · **3R** · [LA 19]
  Onde: o acostamento · rara. Variações: uma cruz; duas ou três; caída, as flores espalhadas; sem tinta; a capelinha inteira; sem o vidro, a
  cera escorrida. Sem nome nem data. A peça do acostamento na `Sinalizacao`; lê a posição dos batidos (o `NoPoste`, só lido).
- [x] **C** `balanca_decimal` — a balança de ferro de pesar carga · **4D** · [LA 10]
  Onde: a estação, a plataforma, o armazém · ocasional. Variações: com os pesos; sem os pesos (2 a 4 no chão); tombada de costas; a coluna
  partida, o travessão no chão; com um saco de juta em cima. Na lista da estação (a ESPERA, reservada) e nas linhas novas da PLATAFORMA (ao
  ar) e do ARMAZEM.
- [x] **C** `sinal_de_mastro` — o sinal da via: o mastro de luzes e o semáforo de braço · **4R** · [LA 11]
  Onde: a chegada das estações, a garganta do pátio · ocasional. Variações: o de 3 lentes; o de 2; o de braço (na horizontal ou a 45°); as
  lentes quebradas; torto; caído no lastro, a cabeça partida. A cabeça é a mesma do sinal do túnel (`via_do_metro`). Escrito pelo
  `ObrasDoTrilho` depois do trilho, como a cancela.
- [x] **C** `fardo_de_reciclavel` — o fardo prensado · **4R** · [LA 12]
  Onde: o aterro, o lixão, o armazém · comum no aterro. Variações: as quatro matérias (o papelão, a PET, a lata, o filme); a sucata de carro
  nas cores reais (do `fardo_de_sucata`, fundido: o pátio de sucata da indústria, a oficina da mina); empilhado 2 ou 3; desmanchado; tombado;
  queimado (só no lixão). O `Material.FARDO` passa a apontar para ele (hoje é o entulho). Um corte da 1L.

## 4. Os desenhos compartilhados (um desenho por objeto real)

O juiz achou objetos que se repetem dentro de itens diferentes ([[julgamento-1]], "O mesmo objeto em itens diferentes"). Cada um tem um
desenho só: quem desenha primeiro é o dono da arte; quem vem depois usa. Na mesma onda, quem usa espera o merge e põe o uso na costura da
integração; entre mods, a função de desenho mora no `lab/` e o gerador de cada mod a chama.

| o objeto | desenha primeiro | usa depois |
|---|---|---|
| a lata de conserva | os `produtos_no_chao` (1D) | a `latinha` (1F, na costura da onda 1) |
| as revistas | o `jornal_dobrado` (1F) | a `banca_de_jornal` (2R), o `expositor_de_revistas` (4A) |
| as imagens dos anúncios | o `painel_de_anuncio` (1R) | o `cartaz_colado` (3R), o `vagao_do_metro_por_dentro` (3C) |
| o colchão (o largado, o em pé, o dobrado) | o `colchao_no_chao` (1D) | a `partida_as_pressas` (2S), os `pertences_largados` (2C), a `cena_bota_fora` e a `cena_abrigo_no_metro` (3I), a `teresa` (4R) |
| a maca de rodas | a `maca` (1D) | o `corredor_lotado` (2S), o `socorro_na_marquise` (2C) |
| o assento e a tela plana | o `assento_de_embarque` (1D), o `monitor_de_voo` (2A) | o `metro_na_decoracao` empresta (na costura de cada onda) |
| o calçado (um módulo do lab, cada calçado no seu desenho) | os `coturnos` (2B) | as botas do `epi_de_prontidao` (2A, na costura), as botinas dos `epis_largados` e os `objetos_perdidos` (3I), o tênis do `preso_no_fio` (4R) |
| a mochila | a de campanha do `equipamento_de_soldado` (2B) | a `mochila` (4A) |
| o calço e o macaco tripé | os extras do `caca_em_manutencao` (2C) | o `calco_de_roda` (4C), o `macaco_de_aviao` (4A) |
| as malas novas | a `mala_rigida` e a `bolsa_de_viagem` (2C) | a restituição esquecida da `esteira_de_restituicao`, a fila do último voo do `organizador_de_fila` (2A, na costura), a `esteira_de_porao` (2C), os `pertences_largados` (2C) |
| a esteira | a `esteira_de_bagagem` (2A) | a `esteira_de_roletes` (3I): a mesma família de desenho |
| o capacete de obra | os `capacetes_no_gancho` de hoje | os `epis_largados` (3I) |
| o abafador de ouvido | os `epis_largados` (3I) | os `miudos_do_patio` (4R) |
| o guarda-sol | as `mesas_na_calcada` (3I) | o `comercio_ambulante` (3D, na costura da onda 3) |
| a caixa de isopor | o carrinho do `comercio_ambulante` (3D) | a `caixa_de_isopor` (4C) |
| as notas de dinheiro | as `cedulas_espalhadas` (3D) | a `caixa_registradora_arrombada` (as notas em volta, na costura da onda 3), a mancha do `carro_forte` (3C) |
| o saco de cimento empedrado | o `material_de_obra` (3D) | os `miudos_dos_silos` (4A) |
| a sacola | a `sacola_rasgada` de hoje e a `sacola_enganchada` (3I) | o `preso_no_fio` (4R) |
| o copo americano | o `copo_descartavel` (3I) | os `cacos_de_louca` (4D) |
| a bandeja do bandejão | a `bandeja_da_cela` (4S) | as bandejas do `carrinho_de_assadeiras` (4D, na costura da onda 4) |
| a cabeça do sinal com as lentes | a `via_do_metro` (4R) | o `sinal_de_mastro` (4R, a mesma frente) |
| a pintura de resgate do helicóptero | o `helicoptero_amarrado_e_de_resgate` (4C) | o `heliponto_completo` (4R) |
| o pneu (a arte comum do [[../variacao/plano]] §9.7) | o de hoje | o `pneu_gigante` (3O, em escala), o `carrinho_de_mao` (3D), a `carroca_de_catador` (3C), a `borracharia_de_estrada` (3R), os `pneus_pintados_enterrados` (4D): nenhum quarto desenho |

## 5. As perguntas ao dono (respondidas em 18/10/2026)

As 13 do [[julgamento-1]] ("As perguntas ao dono"), cada uma com o padrão que vale se o dono não responder (proposta do agente) e a primeira
onda que precisa dela. **Todas respondidas pelo dono em 18/10/2026** ([[sem-restricoes-inventadas]]; o registro em [[../../01-capitulo-1-ambientacao]]): o padrão ficou só como história.

| ? | a pergunta | o padrão (antes) | a resposta do dono (respondida em 18/10/2026) | a primeira onda |
|---|---|---|---|---|
| 1 | Os números pintados fora do que já vale: o número do portão e da ilha da esteira no terminal, a frota dos caminhões da mina, o túnel e a plataforma do metrô, o colete do mototáxi | sem número: o item sai liso | Sim: os números valem em qualquer lugar, pintados e pichados; nesta onda, o portão, a ilha da esteira, o túnel e a plataforma (a 1R) e a frota da mina (a 1C) | 1 |
| 2 | O armário de armas aberto e vazio, no `estado_aberto` | fica sempre fechado (a regra das armas) | Aberto ou fechado, com as armas visíveis (no futuro, o jogador as pega); na onda 1, o desenho do aberto é da 1F | 1 |
| 3 | O necrotério (a `camara_fria_de_gavetas`), sem corpo nenhum | fora: o setor NECROTERIO não nasce | Entra: os esqueletos em sacos pretos abertos e fechados; as gavetas abertas vazias ou fechadas | 4 |
| 4 | Os filmes de raio-x com os ossos (o `negatoscopio`) | só o filme escuro | Com os ossos (é a função do raio-X) | 4 |
| 5 | O carrinho de bebê vazio, com o berço (a pergunta 14 da variação) | fora, como o padrão do berço | O carrinho vazio no aeroporto e, bem menos, nas ruas; o berço nas casas (os dois na onda 1) | 4 |
| 6 | A carga "minério" desenhada na gôndola do trem vira o rachão da mineradora? (a divergência 3 do [[inventario]]) | a gôndola fica como está até o dono responder; a mineradora não usa a palavra nem bloco de minério | O bloco novo do minério de ferro empobrecido (a pedra com pouca pinta de ferro), na gôndola e na mineradora; nunca solto no subsolo | 1 |
| 7 | A cela do presídio: o doc 14 e o código divergem (a divergência 2 do [[inventario]]) | nenhum: a trava de coerência manda perguntar; os `comodos_do_presidio` esperam a resposta | Vale o código; o corredor, a administração e a sala de revista não ficam vazios | 2 |
| 8 | O orelhão: de quem é o lugar da rua (a pergunta 15 da variação, cujo padrão era "fora") | entra, nas Ruínas (a `Sinalizacao`, com a reserva); a outra: fora | Entra ("Pode colocar") | 1 |
| 9 | As figuras do sanitário na `placa_de_pictograma` (as silhuetas, sem rosto) | sim: a `placa_pedestre` de hoje já tem a figura sem rosto | As silhuetas de homem e de mulher | 2 |
| 10 | A lenha da fogueira junina das `bandeirinhas` (empilhada, nunca acesa) | fora: encosta na regra sem fogo | "Não haverá fogo": nada aceso (a lenha só apagada) | 3 |
| 11 | As quatro citações que as equipes deram ao dono e que não estão no registro: "os tratores", "os dollies", "tombado, encostado, as estações", "mapas de linha SEM texto" | os itens valem por si; o registro do pedido não muda até o dono confirmar | Os dollies, o tombado nas estações e os mapas de linha sem texto ele já tinha pedido; o trator, não, mas quer (a área rural, leva futura) | — |
| 12 | Uma imagem do `painel_de_anuncio` ("a garrafa escura e a onda branca num fundo vermelho") lembra uma marca real | trocar por outra imagem | A garrafa pode aparecer, sem o nome | 1 |
| 13 | As fotos de antes do terminal deixam de valer com os `ambientes_do_aeroporto` | sim: o dono decide pelas pranchas novas | Sim, pode continuar | 1 |

## 6. A estimativa do custo (proposta do agente, 17/10/2026)

**A base** ([[estimar-custo-antes]]): um par fazer + revisar custa de 0,45 a 0,86 M (a corrida de 15 e 16/10/2026: a decoração, os
militares, a indústria, o M4A3); três frentes de fazer + revisar em paralelo, 3,0 M; uma onda de 4 frentes, ~6 M; a atualização de
variação inteira (a fase 0, 7 frentes em 2 ondas, as integrações, a auditoria e o conserto) custou **13,4 M e ~16 h de relógio**. Cada frente
daqui é um par fazer + revisar com o arremate do revisor, de 15 a 30 itens, com o rigor da variação (as frequências nos testes, a prova do
limite das digitais, o roteiro de fotos num mundo novo). Os números são dos agentes; o loop do integrador soma por cima.

| etapa | o que faz | tokens (alvo) | a faixa | relógio |
|---|---|---|---|---|
| fase 0 | o plano no código (o registro dos nomes, sais, canais, comandos e mundos; os contratos; as digitais e as provas; os ganchos da reserva) e a crítica | 1,5 M | 1,2 a 2,2 | ~3 h |
| onda 1 | o A, as pendências e os acréscimos do dono: 47 linhas, 5 frentes (1D 1,3; 1F 1,2; 1R 0,9; 1M 1,3; 1C 0,8), a reserva e a integração com as fotos | 6,3 M | 5,0 a 7,8 | ~9 a 12 h |
| onda 2 | o B dos públicos e das bases: 79 linhas, 5 frentes (2S 1,3; 2A 1,3; 2B 1,1; 2R 0,9; 2C 1,5) | 6,7 M | 5,5 a 8,2 | ~10 a 13 h |
| onda 3 | o B da indústria, da rua, do comércio, da casa, da obra e da estrada: 69 linhas, 5 frentes (3I 1,3; 3D 1,2; 3O 0,9; 3R 0,9; 3C 1,1) | 6,0 M | 4,8 a 7,5 | ~9 a 12 h |
| onda 4 | o C, o complemento: 120 linhas, 5 frentes (4S 1,1; 4A 0,9; 4D 0,9; 4R 1,5; 4C 1,6) | 6,6 M | 5,2 a 8,4 | ~10 a 13 h |
| a autoauditoria final | o `VariedadeTest` cheio com as fontes novas, os tetos, a complementaridade; o conserto | 1,0 M | 0,7 a 1,5 | ~2 a 3 h |
| **tudo** | **314 linhas** | **~28 M** | **22 a 36** | **~45 a 55 h** |

Cada onda leva a sua checagem leve do medidor na integração; a autoauditoria final é a cheia. **Onde dá para parar** (cada onda termina com as
pranchas para o dono):

| até | o que entra | tokens | relógio |
|---|---|---|---|
| a onda 1 (com a fase 0) | as 10 pendências e o núcleo A de toda área que o dono nomeou: a moto da polícia, o patinete, a mineradora com o caminhão, as prateleiras caídas, as latas, as garrafas e os jornais, os posters e o mapa do metrô, os assentos, o check-in e as esteiras do aeroporto, o torno, o hidrante, os interiores das bases | ~7,8 M (6,2 a 10) | ~12 a 15 h |
| a onda 2 | e o B do hospital, da polícia, dos bombeiros, das bases e do aeroporto | ~14,5 M (11,7 a 18,2) | ~22 a 28 h |
| a onda 3 (todo o A e o B) | e o B da indústria, da rua, do comércio, da casa, da obra e da estrada | ~20,5 M (16,5 a 25,7) | ~31 a 40 h |
| a onda 4 | o C, e a autoauditoria final | ~28 M (22 a 36) | ~45 a 55 h |

**O tamanho:** a lista inteira custa cerca de 2 vezes a atualização de variação. Pela regra da memória, isto é grande: o dono aprova onda a
onda, vendo as pranchas da anterior; o teto de cada frente é o topo da faixa dela (passou, entrega o núcleo e o dono é avisado), como na
variação.

## 7. A execução: as ondas, as frentes e os donos dos arquivos

### 7.1 As regras de todas as frentes (herdadas do [[../variacao/plano]] §2)

- **A lição da Lona: um dono por nome e por arquivo** (na variação, duas frentes criaram o mesmo bloco). Na mesma onda, nenhuma frente edita
  o arquivo de outra; cada nome (o id, o ambiente, o sal, o canal, o comando, o roteiro, o mundo) está reservado no plano da fase 0, com
  dono; os arquivos que um gerador escreve levam o id reservado ou o prefixo da família, e nenhum gerador reescreve arquivo que já existe no
  main (a crítica da variação, ponto 7).
- **A reserva de cada onda** (o integrador, antes das frentes): registra os nomes da onda; põe os ganchos nos arquivos quentes (a seção 7.4);
  escreve as assinaturas vazias dos contratos que uma frente expõe e outra chama na mesma onda; anota o hash da base no [[LEIA]].
- **A ordem dos merges em cada onda:** as Ruínas das obras → as Ruínas da cidade → o Carros → a decoração de fora → a decoração de dentro.
  Quem expõe entra antes de quem chama; a decoração lê todo mundo e ninguém a lê.
- **O trabalho:** o worktree sai da reserva; só os arquivos da frente; durante o trabalho, só os testes das classes dela e as digitais que
  ela muda; o build inteiro no fim de cada passo, **no máximo 2 builds inteiros ao mesmo tempo** na máquina (desde 06/11/2026, **1 por vez**: [[vaga-um-build-por-vez]]); os 13 testes que afirmam tempo
  rodam sozinhos com a máquina livre se falharem carregados; nenhum teste novo afirma tempo; nenhum commit (o integrador commita).
- **As provas:** o que muda de propósito (os ◆) muda com a prova do limite (só os prédios, os cômodos ou os trechos do item mudam); o resto
  das digitais, igual. As frequências no teste da frente e no medidor: cada item novo em 20 a 60% dos cômodos dele, as cenas com λ ≤ 0,5 por
  caminhada, cada item só nos ambientes da lista dele (a complementaridade).
- **As fotos:** cada frente escreve o roteiro dela num mundo novo de nome único (proposta: `teste_d3_<frente>`, a semente 20261003); a foto
  só prova se o log diz `[roteiro] criando o mundo` ([[../../../aprendizados/foto-de-mudanca-so-em-mundo-novo]]); o integrador roda as rodadas, uma por vez, com
  a máquina livre.
- **Os docs:** a frente escreve o doc de arquitetura da família dela (o 14 a decoração, o 15 a indústria, o 16 as bases, o 08 a cidade, o
  11 o metrô, o 12 o aeroporto, o 09 o Carros, o 17 o lixo, o 18 a energia; a mineradora ganha o seu) e devolve as linhas do mapa, das lições
  e da memória para o integrador; `python lab/t_docs.py` passa.

### 7.2 As famílias de arquivo (quem é dono de quê)

| família | o mod | os arquivos de que é dona |
|---|---|---|
| **D-dentro** (as receitas dos cômodos) | decoração | o `Interiores` (as receitas e o `Interiores.ambientes`, pelas classes por família que a reserva cria), o `Comodos`, o `Guardados`, o `Mobiliar` (o céu aberto), o `bloco/BlocoMovel`, o `bloco/BlocoGuardado`, o `bloco/BlocoMovelComVariante`; o `InterioresTest`, o `PreviaDosInterioresTest` |
| **D-fora** (o que não é receita de cômodo) | decoração | o `InterioresDaIndustria` e o `InterioresDaIndustriaTest`; as classes novas dos interiores da base, do metrô e da mineradora; o `LixoNasRuas` (os focos, a calçada da frente, o ENGANCHADO, o vento) |
| **Rc** (as Ruínas da cidade) | Ruínas | o `cidade/` (o `Predio`, a `Peca`, o `Estabelecimentos`, o `PrediosDoAeroporto`, o `PrediosDoPresidio`, o `PrediosDoComercio`, a `PlantaDaVila`, a `PlantaDaRodovia`, a `PlantaDoMetro`, o `PontosDeColeta`, o `Arquiteto`, a `Construcao`); o `estrada/` (a `Sinalizacao`, o `Mobiliario`, os `Bloqueios`, o `PlanoDoMetro`, o `ChaoDoAeroporto`, a `Estrada`, o `Leito`, o `ObrasDoTrilho`); o `povoado/` (as `Estacoes`, os `Terminais`); os blocos `BlocosDaPolicia`, `BlocosDoMetro`, `BlocosDoAeroporto`, `BlocosDoComercio`, `BlocosDaColeta`, `BlocosRuinas`; o lab `gera_policia.py`, `gera_metro.py`, `gera_texturas.py` |
| **Ro** (as Ruínas das obras) | Ruínas | o `industria/` (o `Material`, os `Desenhos`, o `ObrasDaIndustria`); o `militar/` (o `DesenhosDaBase`, a `PlantaDaBase`, o `Acampamento`, os `BloqueiosMilitares`); o `energia/` (os `DesenhosDaEnergia`); o `estrada/RedeDaRodovia`; o `bloco/FiosBlockEntity` e o `client/FiosRenderer`; o `residuos` (o aterro, o lixão); o pacote novo da mineradora; os blocos `BlocosMilitares`, `BlocosDaEnergia`, `BlocosDoAterroSanitario` e os novos da mina; o lab `gera_militar.py`, `gera_energia.py`, `gera_aterro_sanitario.py` e o novo da mineradora |
| **C** (o Carros) | Carros | o `TipoDeCarro`, as `Pinturas`, o `Estacionar`, o `JuntoDosCarros`, a `Frota`, as `Variacoes`, a `Carga`, o `Mecanismo`, a `Postura`; os lugares (`NaFrente`, `NoBloqueio`, `NoPresidio`, `NaCalcada`, `NoAeroporto`, `NaBase`, `NaColeta`, `NoPoste`, `VagoesDoMetro`, `Bicicletarios` e os novos: `NaMineradora`, `NoAterroSanitario`, o das baias, o do pátio da delegacia); o `BlocosCarros` (os miúdos); o lab `gera_carros.py`, `tipos_java.py`, `lab/veiculos/*` |

Os comandos do dev (`IrNa*`, `Comandos*`) e o roteiro de cada frente são arquivos novos dela; o registro no `DevilsDenDev` fica para a
reserva.

### 7.3 As ondas e as frentes

| onda | frente | a família | o que faz (a seção 3 tem as linhas) | linhas | alvo |
|---|---|---|---|---|---|
| 1 | **1D** | D-dentro | o aeroporto (a capacidade, o check-in, os assentos), o mercado inteiro (as gôndolas, as prateleiras, os produtos, a caixa, o saque), os estados aberto e quebrado; as 7 pendências da decoração; o berço e o carrinho de bebê no aeroporto (as respostas do dono) | 19 | 1,3 M |
| 1 | **1F** | D-fora | o galpão pela planta e o torno; os interiores da base; o metrô na decoração; a latinha, a PET e o jornal; o carrinho de bebê (o da 4A) e o armário de armas aberto | 8 | 1,2 M |
| 1 | **1R** | Rc | o hidrante, a esteira de restituição, o orelhão, o painel de anúncio, o mapa do metrô, a base 10; o kit da vila; os números pintados | 8 | 0,9 M |
| 1 | **1M** | Ro | a mineradora: o lugar, a cava, o britador, as pilhas, o trecho de correia; o minério de ferro empobrecido | 6 | 1,3 M |
| 1 | **1C** | C | a moto da polícia, o patinete, o caminhão fora de estrada; o carro partido e o caminhão no aterro; a carga da gôndola | 6 | 0,8 M |
| 2 | **2S** | D-dentro (a saúde) e D-fora (a base) | os setores do hospital e os itens deles; a base 1 (o TETO); o B dos interiores da base (o beliche, o baú, a partida, o paiol) | 16 | 1,3 M |
| 2 | **2A** | D-dentro (o aeroporto e a emergência) | o B do aeroporto por dentro; o B da delegacia, do presídio e do quartel por dentro; as bases 2 e 6 | 19 | 1,3 M |
| 2 | **2B** | Ro | o B das bases por fora (o acampamento, os ninhos, as antenas, a barraca, a queda); a base 7 (os fios) | 16 | 1,1 M |
| 2 | **2R** | Rc | o poste de descida, a sirene; a catraca, a máquina de bilhetes, o portão sanfonado; a tampa, a calçada de cada lote, a banca, o abrigo, a estação dos compartilhados; a base 11 | 11 | 0,9 M |
| 2 | **2C** | C | o B dos veículos dos públicos: o camburão, o pátio de apreensão, o resgate, a baia, o desencarcerador, o caça, os pertences, a ambulância de caixa, o socorro; as malas novas e o atendimento de solo do aeroporto | 17 | 1,5 M |
| 3 | **3I** | D-fora | o B da indústria por dentro; o B do lixo da rua; as mesas na calçada; o abrigo no metrô; as bases 3, 4 e 8 | 20 | 1,3 M |
| 3 | **3D** | D-dentro (o comércio, a casa, a obra, a praça) | as caras novas da loja; o quintal e a casa; a obra (a OBRA, os restos no muro); o parquinho e as bandeirinhas; as cédulas; o ambulante; a base 5 | 21 | 1,2 M |
| 3 | **3O** | Ro | o B da indústria e da energia por fora; a peneira e o pneu gigante; a cerca e a porteira | 11 | 0,9 M |
| 3 | **3R** | Rc | a fita zebrada; o cartaz, a barricada; a caçamba de entulho, o andaime; o coreto; a borracharia, a defensa, a cruz | 9 | 0,9 M |
| 3 | **3C** | C | a base 9 (o Mecanismo); a escavadeira e a pá carregadeira; a carroça, a bicicleta, o táxi, o carro-forte, o vagão por dentro | 8 | 1,1 M |
| 4 | **4S** | D-dentro (a saúde e a emergência) | o C da saúde, da delegacia, do presídio e do quartel por dentro | 30 | 1,1 M |
| 4 | **4A** | D-dentro (o aeroporto) e D-fora | o C do aeroporto por dentro; o C dos interiores da base e da indústria; a lixeira seletiva (o carrinho de bebê subiu para a 1F) | 20 | 0,9 M |
| 4 | **4D** | D-dentro (o comércio, a casa, a praça) | o C do comércio, do escritório, da casa, da praça e da igreja; a balança da estação | 22 | 0,9 M |
| 4 | **4R** | Rc e Ro | o C das Ruínas: os bloqueios, o quartel, o posto de saúde, o heliponto, a garagem da casa, a vala, a pista de skate, a ferrovia, o lixão, o acampamento | 29 | 1,5 M |
| 4 | **4C** | C | o C do Carros: os acessórios, a frota dos bombeiros, o auto-escada, os militares, o CCI, a perfuratriz, a pipa, a bicicleta infantil, o articulado | 18 | 1,6 M |

**A onda 1 foi feita e integrada em 18/10/2026** (o ramo `d3/integracao-onda1`, para o merge no main): as 47 linhas das 5 frentes estão
riscadas acima. O que cada uma deixou para depois (o corte do [[plano-onda1]]) e o que ficou para o dono decidir estão no [[LEIA]]; as fotos
ainda faltam (os 5 roteiros, cada um no seu mundo novo).

Duas frentes da decoração de dentro na mesma onda (2S e 2A; 4S, 4A e 4D) só funcionam com as receitas em classes por família, criadas na
reserva (a seção 7.4): cada frente é dona das classes dela, e ninguém edita o `Interiores` fora dos ganchos.

### 7.4 Os arquivos quentes e o que a reserva faz

| o arquivo | o problema | a saída (proposta para a fase 0) |
|---|---|---|
| o `Mobilia` e o `BlocosDaDecoracao` | todo bloco novo da decoração entra no fim do enum | a reserva da onda registra os ids da onda em blocos por frente, na ordem, com os modelos e as texturas provisórios (o `BlocosDaDecoracaoTest` confere os arquivos); cada frente troca só os dela |
| o `Ambiente` e o `Ambiente.POR_NOME` | os ambientes novos no fim; o tipo de prédio novo pede a linha no mesmo commit (o `InterioresTest` reprova sem ela) | a reserva põe os ambientes da onda e, quando há tipo novo (o posto de saúde, a borracharia), o `Predio.Tipo` e a linha juntos |
| o `Interiores` (as receitas, o `Interiores.ambientes`, o `Interiores.ONDE`) | todas as frentes da decoração de dentro mexem | as receitas novas em classes por família (a saúde, a emergência, o aeroporto, o comércio, a casa), cada uma com o seu `ONDE`, chamadas por ganchos que a reserva põe; o `ONDE` de hoje vira a união |
| o `lab/gera_decoracao.py` e o `lab/gera_texturas_decoracao.py` | um gerador para toda a decoração | os módulos por família, chamados pelo gerador de hoje, com o prefixo da família nos arquivos de material |
| o `TipoDeCarro`, as `Pinturas`, o `lab/tipos_java.py` e o `gera_carros.py` | o enum e as fichas são um só | uma frente do Carros por onda (o dono do enum); os tipos novos no fim, na ordem do registro |
| o `Material` | as obras das Ruínas | uma frente das obras por onda; as entradas novas no fim |
| a `Peca` e o `Predio.Tipo` | o desenho dos prédios | uma frente da cidade por onda (os tipos novos com a reserva, acima) |
| o `DevilsDenRuinas`, o `DevilsDenRuinasClient`, o `DevilsDenDev` | o registro de tudo | só a reserva mexe |
| os `lang/*.json` e as tags | todo gerador acrescenta | o `setdefault` de hoje; no merge, fica a versão do main e roda-se de novo o gerador da frente que entra |
| os contratos entre os mods | quem chama precisa da assinatura antes do merge | a reserva escreve as assinaturas vazias: o sítio da mineradora (para o `NaMineradora`), as consultas do metrô (a base 10), os pátios e as baias (a base 11), as estações de aluguel, os pontos ao ar dos silos e da mina |

Vizinhos: [[LEIA]] · [[auditoria]] · [[julgamento-1]] · [[inventario]] · [[../../01-capitulo-1-ambientacao]] · [[../variacao/plano]] ·
[[../variacao/auditoria]]   Origem: [[estimar-custo-antes]] · [[nada-com-cara-de-padrao]] · [[sem-minerios-por-enquanto]] ·
[[loot-overhaul-futuro]] · [[ordem-depois-do-m4a2]]
