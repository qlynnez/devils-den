# As ideias da equipe rua e mobilidade (a decoração parte 3, etapa 2)

atualizado: 17/10/2026
cobre: as 40 ideias da equipe rua_mobilidade para a decoração parte 3: o lixo de verdade (os objetos pequenos que se distinguem, o saco rasgado, o lixo que o vento junta, as lixeiras que faltam, o bota-fora e a carroça do catador), a mobilidade (o patinete, a estação de aluguel, a bicicleta de criança e os estados novos da bicicleta, o comércio ambulante, o ônibus articulado e o táxi), o ponto de ônibus (o abrigo de alvenaria e o painel de anúncio), o metrô por dentro (a capacidade, o mapa sem letra, a catraca, a máquina de bilhetes, a via, o vagão por dentro, o portão sanfonado e a cena do abrigo), as calçadas (as tampas, os pilaretes, a banca de jornal, a calçada de cada lote, o cartaz colado, a obra parada e o orelhão) e as praças (o coreto, a pista de skate e o parquinho quebrado). Só leitura e este arquivo: nada foi rodado (a máquina do dono estava renderizando um vídeo)

**O pedido do dono** (17/10/2026, `docs/design/01-capitulo-1-ambientacao.md`, "Os cortes da variação e a decoração parte 3"): a parte 3 é
"focada em expansão": "explore mais recursos e conceitos que não apareceram nas duas primeiras versões", "pelo menos 100 decorações
novas". Do foco desta equipe, nas palavras dele: "latas no chão, garrafas plásticas no chão que não sejam meros pixels, mas que sejam
realmente um objeto muito pequeno no chão, mas que seja um objeto distinguível", "os jornais jogados nas ruas", o metrô com "posters nas
paredes, coisas do gênero" e o patinete, "como outro veículo urbano".

**De onde saiu cada ideia:** o inventário (`inventario.md`, nesta pasta) e os docs [[08-cidades-e-estradas]], [[09-os-carros]],
[[11-o-metro]], [[14-a-decoracao]], [[17-o-lixo-e-o-aterro]] e [[18-a-energia]]; as medidas dos miúdos de hoje no `lab/gera_decoracao.py`;
a estação do metrô no `PlanoDoMetro` (as catracas, os bancos, as paredes); a praça da vila no `Arquiteto.praca`. E as listas das outras
equipes já escritas nesta pasta (aeroporto, emergência, indústria e mineração, militar, saúde): o que é delas aqui só entra como
empréstimo (a seção "Os contatos com as outras equipes").

**Como ler:** cada ficha tem o onde, o tipo, o que é (a forma, o tamanho em px, com 16 px = 1 bloco, o material, a cor, o desgaste), as
variações, a raridade e o porquê, o que acrescenta, por que não existe (com a seção do inventário) e do que depende (o mod dono: a
Decoração, as Ruínas ou o Carros). **Todos os números são proposta do agente**, para o juiz e para o dono revisarem pelas fotos; "a
conferir" marca o que depende da API do jogo (a regra do projeto: quem decide é o código do 1.20.1 e o compilador).

## As regras que valeram (o inventário 5.1)
- Nenhuma palavra, letra nem logo (só o STOP e os números pintados): os cartazes, os mapas e as telas só com imagem, forma e pictograma.
  Nenhum rosto e nenhum bicho, nem nas imagens dos cartazes.
- A arte 16 × 16 por código; um desenho só por objeto real (o que já existe é emprestado como é).
- Nada de água nem líquido (o que é de água fica seco), nada aceso, nada que se mexa; o queimado só como a marca parada.
- Nenhum minério, nenhuma arma; a lore intocável (a ideia se ancora nela sem completá-la).
- Nada com cara de padrão: cada detalhe é uma chance por objeto; o raro fica raro (cada item em 20 a 60% dos cômodos do ambiente dele;
  a cena com λ ≤ 0,5 por caminhada de 10 km, no máximo uma por prédio); o lixo da rua dentro da cota de hoje (3 coisas de lixo e 1 de
  volume por célula de 8 de calçada; nenhum lado de quarteirão acima de 10% pelo lixo novo).

## A lista (40)

| # | id | o quê | tipo | onde | raridade |
|---|---|---|---|---|---|
| 1 | `latinha` | a latinha de alumínio de pé e a lata de conserva aberta | objeto pequeno | calçada, sarjeta, focos, metrô; bar, lanchonete, cozinha | comum (na cota de hoje) |
| 2 | `garrafa_pet` | a garrafa PET de verdade: rótulo, tampa, brilho, poses | variante | calçada, sarjeta, focos, metrô; lanchonete, sala, escola | comum |
| 3 | `casco_de_garrafa` | a garrafa de vidro inteira, a de gargalo partido, os cacos da cor | variante | a porta do bar, calçada, praça; bar, cozinha | ocasional fora, comum no bar |
| 4 | `copo_descartavel` | o copinho de café, o copo com tampa e canudo, o copo americano | objeto pequeno | o ponto de ônibus, a lanchonete, o metrô; o escritório (o bebedouro) | ocasional |
| 5 | `embalagem_de_comida` | a caixa de pizza, a marmita de isopor, o saco de papel, a caixinha de suco | objeto pequeno | calçada do comércio; lanchonete, quitinete, escola, cela | ocasional |
| 6 | `jornal_dobrado` | o jornal dobrado, o enrolado, a pilha amarrada, a folha presa, as revistas; os jornais na porta | variante | calçada, ponto, banca, a porta das casas; sala | comum a rara (a porta) |
| 7 | `sacola_enganchada` | a sacola presa na cerca, na grade e na árvore; a cheia pendurada no portão | objeto pequeno | alambrados, grades, portões, árvores mortas, a cerca do aterro | ocasional |
| 8 | `saco_de_lixo_rasgado` | o saco rasgado com o lixo para fora, o aberto pelo nó, o murcho | variante | onde o saco já vai | comum (25 a 35% dos sacos) |
| 9 | `lixo_acumulado` | o lixo que o vento juntou: a rampa no canto, na parede, na cerca, no pé da escada | bloco | fachadas, abrigos, alambrados, escadas do metrô, térreos abertos | ocasional |
| 10 | `objetos_perdidos` | o guarda-chuva, o chinelo, o tênis, o sapato e o boné | objeto pequeno | calçada, faixa de pedestre, ponto, metrô; sala, quarto | rara |
| 11 | `lixeira_de_coleta_seletiva` | a seletiva de 4 cores, a de aro com o saco transparente, a de inox de parede | bloco | praça, escola, shopping, mercado; metrô, abrigo da avenida | ocasional |
| 12 | `cena_bota_fora` | os móveis velhos postos na calçada que a coleta nunca levou | cena | a frente das casas; o terreno baldio | rara (λ 0,2 a 0,4) |
| 13 | `carroca_de_catador` | a carroça de empurrar com o bag, o papelão e as latinhas | veículo | meio-fio junto das caçambas, mercado, feira, portaria do aterro | ocasional |
| 14 | `patinete` | o elétrico de aluguel, o particular e o de criança | veículo | calçadas da metrópole, acessos do metrô, praças | ocasional na metrópole |
| 15 | `estacao_de_compartilhados` | a doca das bicicletas, a zona dos patinetes e a bicicleta da frota | estrutura | calçadas da metrópole, perto do metrô | ocasional (6 a 9 por metrópole) |
| 16 | `bicicleta_infantil` | a bicicleta aro 16 com as rodinhas, de pé sozinha | veículo | calçadas da vila, praças, frente da escola | rara |
| 17 | `bicicleta_estados_novos` | presa e depenada, encostada, empenada, de entrega; as peças que sobram | variante | calçadas, bicicletários, postes da metrópole | ocasional a rara |
| 18 | `comercio_ambulante` | o triciclo de carga, os carrinhos de pipoca, de cachorro-quente e de picolé | objeto pequeno | praça, frente da escola, saída do metrô | ocasional |
| 19 | `onibus_articulado` | o ônibus de sanfona e o canivete atravessado na avenida | veículo | as linhas de ônibus das avenidas da metrópole | rara |
| 20 | `taxi` | o táxi na cor da cidade, o ponto de táxi e o ponto de mototáxi | variante | ruas da metrópole, frente do hospital e da estação; a praça da vila | ocasional |
| 21 | `abrigo_de_alvenaria` | o ponto de ônibus da vila e o da beira da rodovia | estrutura | os pontos da vila; o acostamento perto das vilas | ocasional na vila, rara na rodovia |
| 22 | `painel_de_anuncio` | o anúncio sem palavra: o mupi do abrigo, o painel do metrô, o outdoor | bloco | abrigos, paredes do metrô, telhados das avenidas, entrada da cidade | comum no metrô |
| 23 | `metro_na_decoracao` | a capacidade: o metrô chega à decoração | capacidade | estações, patamares, a via das estações | — |
| 24 | `mapa_do_metro` | a faixa da linha e o mapa da rede, fiéis à cidade, sem letra | bloco | plataformas, mezanino, patamar, vagões | comum no metrô |
| 25 | `catraca` | a catraca de verdade e o portão de serviço | variante | o mezanino; a passagem da estação rasa | comum onde há catraca |
| 26 | `maquina_de_bilhetes` | a máquina de bilhetes e o guichê da bilheteria por dentro | bloco | mezanino, patamar da rasa | comum no metrô |
| 27 | `via_do_metro` | o terceiro trilho, o sinal do túnel, os números pintados, a manutenção parada | variante | a via e os túneis do metrô | comum (o trilho) a raríssima |
| 28 | `vagao_do_metro_por_dentro` | o mapa sobre as portas, os anúncios, as alças, os assentos preferenciais, o lixo | variante | o vagão do metrô; a plataforma das portas abertas | comum a rara |
| 29 | `portao_sanfonado` | a grade pantográfica: fechada com cadeado, meio aberta, arrombada | bloco | acessos do metrô, fachadas das lojas, farmácias | ocasional |
| 30 | `cena_abrigo_no_metro` | a estação que virou abrigo | cena | uma estação por metrópole | raríssima |
| 31 | `tampa_de_bueiro` | a tampa de ferro, a grelha da sarjeta, a tampa da caixa da calçada | bloco | ruas, avenidas, sarjetas, calçadas | comum (sorteada) |
| 32 | `pilarete` | o pilarete de aço e o frade de concreto | bloco | esquinas, frentes dos prédios grandes, acessos do metrô, praças | ocasional |
| 33 | `banca_de_jornal` | a banca de chapa, a origem dos jornais da rua | estrutura | praça da vila, cantos da rotatória, praça seca das torres | ocasional |
| 34 | `calcada_de_cada_lote` | o retalho da calçada: ladrilho, pedra portuguesa, lajota, caco, terra | variante | todas as calçadas, lote a lote; praças | comum (sorteada por lote) |
| 35 | `cartaz_colado` | o lambe-lambe nos muros, nos postes e nos tapumes | bloco | muros, fachadas cegas, postes, escadas do metrô | ocasional |
| 36 | `cena_obra_parada` | a vala com as manilhas, o canteiro do esqueleto, o tapume | cena | ruas, esqueletos, lotes vazios | rara (a vala) |
| 37 | `orelhao` | o telefone público da calçada (do 5.5, a pergunta 15) | bloco | calçadas, praças, mezanino do metrô | ocasional |
| 38 | `coreto` | o coreto da praça | estrutura | o centro da praça da vila, o parque | ocasional |
| 39 | `pista_de_skate` | a pista do parque e o skate largado | estrutura | o parque da metrópole; o skate solto | ocasional |
| 40 | `parquinho_quebrado` | o balanço, o escorregador e a gangorra quebrados; o trio variado | variante | a praça e o parque | comum dentro do parquinho |

## As fichas

### A. O lixo de verdade

#### 1. A latinha e a lata de conserva (`latinha`)
- **Onde:** a calçada (os montes, os focos das lixeiras e das caçambas e os focos novos: o ponto de ônibus, a porta do bar e da
  lanchonete, o acesso do metrô); a sarjeta e o meio da pista (a lata rola e para no meio-fio); a praça; a escada e a plataforma do metrô.
  Dentro: o bar, a lanchonete, a praça de alimentação, a sala, a quitinete, a cela; a de conserva também na cozinha (a despensa
  revirada) e no acampamento militar (o `lixo_de_acampamento` das Ruínas passa a usar a mesma arte).
- **Tipo:** objeto pequeno.
- **O que é:** a latinha de alumínio DE PÉ, de 3 × 5 × 3 px (umas 2,5 vezes a de verdade, para se ler da altura do olho): o corpo em cruz
  de duas caixas (o octógono), o aro de cima mais claro com o lacre (a lingueta de 1 × 1,5 px) e a boca escura, o aro de baixo mais escuro
  e a FAIXA de 2 px numa cor lisa, sem letra nem marca (o vermelho, o azul, o verde, o amarelo, o preto, o prata). O alumínio não
  enferruja: fora, fica opaco, com as manchas brancas do óxido, a tinta desbotada e os riscos de 1 px; dentro, a cor viva. A LATA DE
  CONSERVA é de aço, 4 × 5 × 4 px: os dois frisos, o rótulo de papel desbotado numa cor lisa (ou sem ele, com a ferrugem escorrendo), a
  tampa cortada em três quartos e levantada a 45° (a chapa de 0,25 px com a beira em dentes), o fundo escuro por dentro. As
  `latas_amassadas` de hoje passam a ser montadas com esta arte (duas ou três latinhas achatadas): um desenho só por objeto.
- **Variações:** de pé; deitada e girada pelo lugar (0°, 22,5°, 45°); amassada no meio (a ampulheta: as duas metades inclinadas uma para
  a outra); pisada (o disco de 3,5 × 1 × 3,5 px com o aro à mostra); as 6 cores, desbotadas fora e vivas dentro; a de conserva aberta com a
  tampa levantada, deitada, amassada, sem rótulo, enferrujada; o par e o trio (as latas_amassadas refeitas); na meia-laje, o mesmo modelo
  8 px abaixo (o jeito do `pneu_na_laje`); o deslocamento pela posição dentro do bloco (o das flores do jogo, a conferir no 1.20.1).
- **Raridade:** comum na rua (é o lixo de rua mais comum que existe), mas dentro da cota de hoje: toma a parte das latas no canal 1 do
  LixoNasRuas (3%) e entra nos focos novos; dentro, 20 a 35% dos bares, das lanchonetes e das praças de alimentação, 10 a 20% das salas e
  das quitinetes; a de conserva em 15 a 25% das cozinhas.
- **Por quê:** é o primeiro objeto que o dono citou ("latas no chão"). De pé, com o aro claro e a faixa, a lata se lê a 5 ou 6 blocos como
  lata, e não como pixel; a de conserva aberta conta, sem palavra, que alguém comeu dali.
- **Por que não existe:** inventário 1.2 (os miúdos do lixo) e 6.1: só as `latas_amassadas`, três latas achatadas de 1 a 2 px numa cor
  lisa (o material `lata`, sem aro nem lacre, no `lab/gera_decoracao.py`), nunca dentro de um prédio. Nenhuma lata de pé, nenhuma de
  conserva (nada de "conserva" nos mods).
- **Depende de:** a Decoração (a Mobilia, no fim; os modelos no `lab/gera_decoracao.py`, os materiais novos no
  `lab/gera_texturas_decoracao.py`); o canal 1 e os focos novos do LixoNasRuas; o `Interiores.ONDE`; o deslocamento por posição (o
  OffsetType do jogo, a conferir) ou os 4 giros do FACING.

#### 2. A garrafa PET de verdade (`garrafa_pet`, a variante)
- **Onde:** a calçada, a sarjeta (rola, como a lata), a praça, o ponto de ônibus, o acesso e a plataforma do metrô, a frente de trabalho do
  aterro, o bag da carroça do catador (item 13). Dentro: a lanchonete, a praça de alimentação, a sala, a quitinete, a escola, o escritório
  (perto do bebedouro de galão).
- **Tipo:** variante (da `garrafa_pet` da 1L).
- **O que é:** a garrafa de 2 litros passa a 3 × 10 × 3 px de pé: o corpo de 7 px com a FAIXA do rótulo de 2 px numa cor lisa, sem letra;
  o ombro de 2 × 1 × 2, o gargalo de 1,5 × 1 × 1,5 com o anel e a TAMPA de 1,75 × 0,75 × 1,75 numa cor viva; o fundo de pétalas (o anel de
  0,5 px mais escuro, com 5 dentes desenhados). A transparência é pintada: o plástico claro esverdeado com a coluna de brilho branca de
  1 px e a linha de poeira de 1 px no fundo. Três tamanhos (2 L; 1,5 L; o de 600 ml, o de hoje) e três corpos (o incolor, o verde e,
  raro, o marrom).
- **Variações:** deitada (a mais comum, girada pelo lugar); de pé (rara na rua: perto da parede e no canto); amassada (pisada: 3 × 1,5 ×
  8 px com os vincos desenhados); sem a tampa; o fundo cortado (a metade de baixo); os 3 corpos, as 5 cores das tampas e das faixas; o
  grupo (o arranjo de hoje refeito); dentro do bag da carroça; na meia-laje.
- **Raridade:** comum na rua, na cota de hoje (a parte da garrafa PET no canal 1, 4%, e os focos novos); dentro, 20 a 40% das lanchonetes
  e das praças de alimentação, 10 a 20% das salas, das quitinetes e das escolas.
- **Por quê:** é o segundo objeto do pedido ("garrafas plásticas no chão que não sejam meros pixels"); a tampa colorida e a faixa são o
  que o olho reconhece, e a amassada é o lixo pisado da cidade.
- **Por que não existe:** hoje (inventário 1.2; `lab/gera_decoracao.py`) a garrafa_pet é uma pose só: deitada a 22,5°, 2,5 × 2,5 × 7 px,
  sem rótulo, no plástico liso sem brilho, nunca dentro. Muda: o tamanho, o rótulo, o brilho, o fundo, as poses, as cores e os lugares
  de dentro.
- **Depende de:** a Decoração (os estados novos no blockstate do mesmo id, o modelo e o material); o LixoNasRuas e o `Interiores.ONDE`.

#### 3. O casco de vidro: a garrafa inteira, a quebrada e o gargalo (`casco_de_garrafa`)
- **Onde:** a calçada (o foco novo da porta do bar, do restaurante e da vendinha), a sarjeta, a praça, o ponto de ônibus, a escada do metrô.
  Dentro: o bar, o restaurante, a lanchonete, a cozinha, a sala, a quitinete; e o engradado (a variante nova dos `engradados`).
- **Tipo:** variante (das `garrafas_de_vidro` e das `garrafas_quebradas`).
- **O que é:** a garrafa de vidro sozinha, de pé ou deitada: a de 600 ml de cerveja (o casco marrom de 3 × 11 × 3 px, o ombro e o gargalo
  comprido de 1,5 × 4 × 1,5, às vezes a tampinha de 2 × 0,5 × 2), a long neck (2,5 × 9 × 2,5, marrom ou verde), a verde de vinho e a
  incolor de cachaça. O vidro pintado com o brilho de 1 px e o fundo mais escuro; o RÓTULO de papel bege de 2 × 2 px, desbotado, sem letra,
  muitas vezes meio arrancado. A quebrada: o GARGALO PARTIDO (a garrafa sem o alto, a beira com 3 ou 4 dentes de 0,5 px), SÓ O GARGALO
  (o pedaço deitado), O FUNDO (o anel com os dentes) e os CACOS DA COR da garrafa em volta (2 a 4 lascas de 1 × 0,25 × 1,5), que não são
  os cacos de janela (os `cacos_de_vidro`, transparentes). Os materiais `vidro_marrom` e `vidro_verde` são os de hoje (os da mesa de bar e
  da última rodada aprovada): um desenho só por objeto.
- **Variações:** de pé; deitada; o gargalo partido; só o gargalo; o fundo com os dentes; os cacos da cor; a 600 marrom, a long neck marrom e
  verde, a de vinho, a de cachaça; com e sem rótulo e tampinha; as `garrafas_de_vidro` de hoje refeitas com ela (duas deitadas e um caco);
  o engradado com os gargalos à mostra (6 a 12 cascos marrons de pé no caixote).
- **Raridade:** ocasional na rua (a parte das garrafas de vidro no canal 1, 3%, e o foco da porta do bar em 30% dos bares de rua); comum
  dentro do bar (30 a 50%); 15 a 25% dos restaurantes e das cozinhas; o engradado com os cascos em 40% dos engradados do bar e da vendinha.
- **Por quê:** o casco de 600 é a garrafa do boteco brasileiro e o gargalo partido, a imagem do lugar largado. De pé, com o rótulo claro no
  vidro escuro, se distingue de longe.
- **Por que não existe:** inventário 1.2: as `garrafas_de_vidro` são duas deitadas de 2,5 px e um caco (só fora) e as `garrafas_quebradas`
  são os cacos no chão do bar; a garrafa de pé só existe desenhada no tampo da variante da mesa de bar. Nenhuma garrafa sozinha de pé,
  com rótulo, nem o gargalo partido.
- **Depende de:** a Decoração (a Mobilia, os modelos, os materiais de hoje e o do rótulo; a variante nova dos engradados); o LixoNasRuas (o
  foco novo da porta do bar: a fachada da LOJA de cara bar) e o `Interiores.ONDE`.

#### 4. O copo: o copinho de café, o de refrigerante com tampa e canudo, o copo americano (`copo_descartavel`)
- **Onde:** o ponto de ônibus (no banco e em volta), a calçada da lanchonete, do bar e da vendinha, a praça, o acesso e a plataforma do
  metrô. Dentro: a lanchonete, a praça de alimentação, o escritório (em volta do bebedouro de galão: os copinhos caídos), a recepção, a
  espera da delegacia.
- **Tipo:** objeto pequeno.
- **O que é:** (a) o COPINHO DE CAFÉ de plástico branco, 2 × 2,5 × 2 px, a borda frisada (o anel de 0,5 px), muitas vezes amassado; (b) o
  COPO DE REFRIGERANTE da lanchonete, 3 × 5 × 3 px em dois andares (o de cima mais largo: o tronco de cone em degrau), a tampa de 3,25 ×
  0,5 × 3,25 mais clara com o domo, o CANUDO de 0,5 × 3 × 0,5 numa cor viva, torto a 22,5°; o papel em faixas de cor lisa (o vermelho, o
  amarelo, o azul, o branco), sem marca; (c) o COPO AMERICANO de vidro do boteco, 2,5 × 3,5 × 2,5, as facetas em linhas claras de 1 px,
  inteiro ou em cacos (a mesma arte dos copos da mesa de bar). O papel fica pardo e mole com o tempo (a borda caída); o plástico, amarelado.
- **Variações:** de pé; tombado (a tampa solta ao lado, o canudo fora); amassado (pisado); a pilha de copinhos encaixados (3 a 5, deitada:
  a copa do escritório); o copo americano inteiro e quebrado; as 4 cores das faixas; o copinho caído perto do bebedouro de galão.
- **Raridade:** ocasional na rua (nos focos novos: 30 a 50% dos pontos de ônibus da metrópole têm de 1 a 3; 1 a cada 60 a 120 blocos de
  calçada do comércio); dentro, 20 a 40% das lanchonetes e das praças de alimentação, 15 a 25% dos escritórios (só perto do bebedouro),
  10% das recepções.
- **Por quê:** o copo é o lixo de quem esperava: o ponto, a porta da lanchonete, a plataforma. O canudo de cor e a tampa clara são
  legíveis, e o copinho no pé do bebedouro amarra dois objetos que já existem.
- **Por que não existe:** nenhum copo solto (inventário 1.2: só os copos desenhados no tampo da variante da mesa de bar; 1.6: os miúdos de
  rua não têm copo; nada de copo descartável nos mods).
- **Depende de:** a Decoração (a Mobilia, os modelos, os materiais: o papel de copo, o plástico do canudo); os focos novos do LixoNasRuas (o
  ponto de ônibus pelo `Sinalizacao.pontosDeOnibus`, o contrato que o Carros já lê; a fachada da lanchonete); o `Interiores.ONDE`; o item 23
  para a plataforma do metrô.

#### 5. A embalagem de comida (`embalagem_de_comida`)
- **Onde:** a calçada perto da lanchonete, do restaurante e do shopping (os montes e os focos), a praça, o ponto de ônibus, o mezanino do
  metrô. Dentro: a lanchonete, a praça de alimentação, a sala e a quitinete (a caixa de pizza no chão perto do sofá), o escritório (a
  marmita), a escola (a caixinha de suco no pátio e na sala de aula), a cela (a marmita).
- **Tipo:** objeto pequeno.
- **O que é:** (a) a CAIXA DE PIZZA, 6 × 1 × 6 px de papelão pardo (o material da `caixa_de_papelao`), fechada, entreaberta a 45° ou
  escancarada (a tampa deitada), a mancha de gordura mais escura por dentro, as quinas amassadas e estufadas; (b) a MARMITA DE ISOPOR, 4 ×
  2 × 3 px, o branco amarelado com o grão das bolinhas, a dobradiça; (c) o SACO DE PAPEL PARDO do lanche, 3 × 4 × 2 com a boca dobrada; (d)
  a CAIXINHA DE SUCO ou de leite, 2,5 × 5 × 2,5 px, branca com um painel de cor lisa (o laranja, o verde, o azul) e o furinho do canudo.
  Nada de comida dentro (o mundo é velho demais), nenhuma letra nem marca.
- **Variações:** a caixa de pizza fechada, entreaberta, aberta; a pilha de 2 a 4 caixas (a quitinete); a marmita fechada, aberta (as duas
  metades lado a lado), partida; o saco de papel inteiro e amassado; a caixinha de pé, deitada, pisada; as cores dos painéis.
- **Raridade:** ocasional: 1 a cada 80 a 150 blocos de calçada do comércio (na cota); 20 a 40% das lanchonetes e das praças de alimentação;
  15 a 25% das quitinetes e 10% das salas (a pizza); 20 a 30% das escolas (a caixinha).
- **Por quê:** é a quarta coisa do pedido ("caixas de comida") e a mais urbana delas. A caixa de pizza aberta no chão da quitinete conta a
  última noite em casa; a marmita na cela e no escritório dá a cada ambiente o lixo dele.
- **Por que não existe:** nenhuma embalagem de comida (inventário 1.2: a `caixa_de_papelao` é a caixa de mercadoria; 1.6: os miúdos de rua
  são a sacola, o jornal, a garrafa, as latas e os cacos).
- **Depende de:** a Decoração (a Mobilia, os modelos, os materiais novos: o isopor, o papel pardo, a caixinha); o LixoNasRuas e o
  `Interiores.ONDE`.

#### 6. O jornal de verdade: dobrado, enrolado, amarrado, preso, e as revistas (`jornal_dobrado`)
- **Onde:** a calçada (os montes, a sarjeta, a frente da banca de jornal), o banco do ponto de ônibus e os da praça, a base dos postes, das
  paredes e dos alambrados (a folha presa), a porta das casas (os jornais que ninguém pegou). Dentro: a sala (perto da poltrona), o
  escritório, a recepção, a banca (item 33).
- **Tipo:** variante (do `jornal_no_chao`), com 4 ids novos (`jornal_enrolado`, `pilha_de_jornais`, `folha_presa`, `revistas`).
- **O que é:** (a) o jornal DOBRADO inteiro, 6 × 1,5 × 9 px: duas camadas com a dobra à vista, as colunas em blocos de cinza e a "foto"
  (o retângulo cinza-escuro de 2 × 2), nunca letra; a beira amarelada e a ponta de cima levantada (um pedaço de 3 × 3 a 22,5°); (b) o
  ENROLADO de entrega, 2 × 2 × 8 px, com o elástico (o anel de 0,25 px vermelho ou pardo) ou no saquinho plástico; (c) a PILHA AMARRADA,
  7 × 5 × 6 px, o barbante em cruz (as linhas escuras de 1 px), as beiras desencontradas; (d) a FOLHA PRESA, de 0,25 px e 8 × 10 px de
  pé, encostada na base de um poste, de uma parede, de um alambrado ou do vidro do abrigo (o vento a prendeu, sempre do lado de baixo do
  vento: item 9); (e) as REVISTAS, 5 × 0,75 × 7 px, a capa brilhante com campos de cor e uma imagem simples (o carro, a paisagem, as
  listras), sem letra nem rosto, em leque de 2 ou 3. O amarelado em 3 tons (o mais velho mais amarelo); nas cidades da Floresta Morta e do
  Leito Seco (a chuva ácida), o papel enrugado.
- **Variações:** dobrado; enrolado (1 a 3 juntos); a pilha inteira e a rasgada com as folhas soltas; a folha presa (no poste, na parede, no
  alambrado, no vidro do abrigo); as revistas em leque; os 3 amarelados; o enrugado da chuva; OS JORNAIS NA PORTA (a pequena cena: 2 a 5
  enrolados empilhados na calçada em frente ao portão de uma casa, cada um mais amarelo que o de cima: a entrega que ninguém recolheu); o
  dobrado esquecido no banco do ponto.
- **Raridade:** comum a rara: o dobrado e a folha tomam a parte do jornal no canal 1 (8%) e entram no foco do ponto (8% dos abrigos com o
  jornal no banco) e da banca; a folha presa, 1 a cada 30 a 60 postes e alambrados do lado de baixo do vento; os jornais na porta são raros
  (2% das casas e dos sobrados, no máximo 1 por lado de quarteirão).
- **Por quê:** o dono pediu "os jornais jogados nas ruas". O dobrado, com a dobra e a foto, se lê como jornal; a folha presa no poste mostra
  o vento; e os jornais acumulados na porta contam, sem palavra, que a casa foi largada de um dia para o outro.
- **Por que não existe:** hoje (inventário 1.2; `lab/gera_decoracao.py`) o `jornal_no_chao` é a camada de 0,25 px com uma dobra de 1 px, só
  no chão de fora. Não há o enrolado, a pilha, a folha de pé nem as revistas; nada fica preso em pé fora dos prédios (5.2).
- **Depende de:** a Decoração (os estados e os ids novos; o LixoNasRuas com os focos novos e o vento da cidade, item 9; a porta das casas
  pelo plano do PontosDeColeta, que já acha a fachada e o portão do lote); o `Interiores.ONDE`; a banca (item 33).

#### 7. A sacola enganchada (`sacola_enganchada`)
- **Onde:** os alambrados (as quadras das escolas, os estacionamentos, os pátios, a cerca do aterro sanitário), as grades dos parques e das
  janelas, os portões das casas, a concertina (o presídio e as bases), as árvores mortas das cidades, o arco do bicicletário, o pé dos
  postes e das placas.
- **Tipo:** objeto pequeno.
- **O que é:** a sacola plástica que o vento prendeu: a chapa irregular de 6 × 8 × 0,5 px colada na face da cerca, as duas alças em laço de
  0,5 px, 2 ou 3 tiras rasgadas de 0,5 × 3 px caindo, os furos; o branco amarelado (o mais comum), o azul, o preto, o leitoso. Na árvore,
  enrolada num galho (o anel de 3 × 2 × 3 em volta do tronco morto) ou pendurada; no cano do bicicletário e no pé do poste, enrolada no
  cano. E a SACOLA CHEIA AMARRADA, o lixo de casa posto para fora: 5 × 6 × 5 px arredondada (três caixas: a base, o meio e o nó de 2 × 1
  × 2 com as duas orelhas), pendurada pelas alças na grade do portão (1 ou 2 px acima do chão) ou no chão encostada no muro.
- **Variações:** na grade e no portão; no alambrado (1 a 3 em fila na base da cerca); na concertina (rasgada nas farpas); no galho da árvore
  morta (1 ou 2 no alto); enrolada no cano (o bicicletário, o poste, a placa); a cheia pendurada no portão; a cheia no chão encostada no
  muro; as 4 cores; mais nas cercas do lado de baixo do vento.
- **Raridade:** ocasional: 1 a cada 10 a 20 blocos de alambrado e de grade do lado de baixo do vento (1 a cada 3 a 5 na cerca de baixo do
  aterro, onde é a imagem mais forte); 5% das árvores mortas das cidades; a cheia em 3 a 5% dos portões das casas. Nunca em toda cerca.
- **Por quê:** é o lixo que se vê em pé, na altura do olho, e mostra o vento da cidade. A cerca do aterro cheia de sacolas é o retrato do
  aterro de verdade; a sacola cheia no portão é um costume de casa brasileira.
- **Por que não existe:** a sacola de hoje (inventário 1.2, `sacola_rasgada`) é o saquinho murcho no chão; a lixeira guarda a sacola "cheia"
  por dentro (2.5). Nada fica preso na vertical fora dos prédios (5.2), nem na cerca, nem na árvore.
- **Depende de:** a Decoração (a capacidade nova ENGANCHADO: o bloco de ar ao lado da cerca, da grade ou do tronco, com o modelo encostado
  na face, como o PA de dentro), lendo o Volume (as cercas e os portões dos lotes); as Ruínas para o aterro, o presídio e as bases (as obras
  escrevem as cercas e não chegam à decoração); o vento da cidade (item 9).

#### 8. O saco de lixo rasgado (`saco_de_lixo_rasgado`, o estado novo do saco)
- **Onde:** onde o saco de lixo já vai: os montes da calçada, os focos das lixeiras e das caçambas, as manchas da carga, a frente de trabalho
  do aterro, a feira; e o bota-fora (item 12).
- **Tipo:** variante (do `saco_de_lixo` e dos `sacos_de_lixo`).
- **O que é:** o saco ganha o RASGADO: um rasgo de 2 × 3 px num lado (a boca escura com as beiras do plástico em dentes), o saco mais baixo
  desse lado, murcho, e o que saiu dele num leque de 4 a 6 px: 2 a 4 dos miúdos novos (uma latinha deitada, uma garrafa, um copo, o papel
  amassado), nas três cores do saco de hoje. Mais o ABERTO PELO NÓ (o saco tombado, a boca desamarrada e o lixo saindo por ela) e o
  MURCHO (o plástico vazio e chato que o vento deixou).
- **Variações:** rasgado de lado (o leque); aberto pelo nó (tombado); murcho e vazio; no grupo (um dos sacos dos `sacos_de_lixo`
  rasgado); as 3 cores; o leque com os miúdos sorteados pela posição.
- **Raridade:** comum dentro do que já existe: 25 a 35% dos sacos (pela posição), nunca todos de um monte; o murcho em 10%.
- **Por quê:** é a variação que cria decoração nova (o quebrado, o espalhado do pedido). O saco inteiro é um volume preto; o rasgado, com a
  latinha e a garrafa rolando para fora, conta uma história e põe os objetos novos onde o lixo já está, sem ocupar a cota.
- **Por que não existe:** o saco de hoje (inventário 1.2) só tem o inteiro e o gasto (IG), nas 3 cores; não tomba nem rasga.
- **Depende de:** a Decoração (o estado novo no blockstate e os modelos; os miúdos dos itens 1 a 5).

#### 9. O lixo que o vento juntou (`lixo_acumulado`)
- **Onde:** as calçadas (a base das fachadas e dos muros do lado de baixo do vento, as quinas), o canto do abrigo do ônibus (atrás do banco,
  contra o vidro do fundo), a base dos alambrados, os cantos da praça e a mureta dos canteiros, o patamar de baixo das escadas do metrô e os
  cantos da plataforma perto do acesso, o térreo aberto dos prédios com a vitrine estilhaçada (o saguão da torre, o corredor do shopping).
- **Tipo:** bloco.
- **O que é:** uma forma nova: a rampa de lixo misturado com o chão do bioma, alta junto do obstáculo e fina para fora, como a neve que o
  vento encosta. Na parede, de 10 px junto dela a 1 px a 12 px dela, em degraus de 2 px; no canto, o quarto de cone (duas paredes); na
  faixa, de 3 a 6 blocos ao longo da base. Por cima, a textura de papel, plástico e areia (a areia queimada no Deserto Queimado, o pó cinza
  no Ermo de Pedra, a terra no Leito Seco, os gravetos e a cinza na Floresta Morta), e meio enterrados 1 a 3 miúdos novos (o gargalo de uma
  garrafa, a ponta de um jornal, uma latinha). Cada cidade sorteia o RUMO DO VENTO: todas as dunas, as sacolas presas (item 7) e as folhas
  presas (item 6) ficam do mesmo lado, como no mundo de verdade.
- **Variações:** encostado na parede; no canto; a faixa ao longo da base do muro e do alambrado; atrás do banco do abrigo; no pé da escada do
  metrô (espalhado no patamar, com a areia que desceu); no térreo aberto (entrou pela vitrine); os 4 chãos dos biomas; o alto (10 px) e o
  baixo (4 px).
- **Raridade:** ocasional: 1 a cada 30 a 60 blocos de fachada do lado de baixo do vento; 20 a 30% dos abrigos de ônibus; 40% das escadas
  abertas do metrô; 10 a 20% dos térreos com a fachada estilhaçada.
- **Por quê:** o lixo deixa de ser ponto solto e passa a ter física: o que o vento leva se junta nos cantos, sempre do mesmo lado na
  cidade. Uma regra só, que o jogador sente sem ler e que tira os montes do meio da calçada.
- **Por que não existe:** hoje o lixo é a camada plana (inventário 1.2: o `lixo_espalhado`, P; o `lixo_na_laje`, L) e os montes soltos do
  LixoNasRuas (1.6); no metrô, só a areia nos 2 degraus de cima e o entulho nos degraus (2.9; [[11-o-metro]], "o estrago da escada").
  Nenhuma rampa, nenhum canto, nenhum vento.
- **Depende de:** a Decoração (o bloco com o FACING e a forma; a colisão em degraus de até 8 px, que não fecha o caminho; o LixoNasRuas com o
  rumo do vento por cidade e a fachada lida do Volume); o item 23 para o pé da escada do metrô; a cor do chão pelo bioma.

#### 10. O que caiu de quem passou (`objetos_perdidos`)
- **Onde:** as calçadas e a faixa de pedestre, o meio da pista (o que caiu de quem corria), o ponto de ônibus, a escada e a plataforma do
  metrô, a praça. Dentro: a sala e o quarto (o chinelo perto do sofá, o tênis perto da cama), o corredor do shopping.
- **Tipo:** objeto pequeno (os ids `guarda_chuva`, `chinelo`, `tenis`, `sapato`, `bone`).
- **O que é:** o GUARDA-CHUVA fechado (a haste de 1,5 × 14 px, o pano preso de 3 × 10 × 3, o cabo em J), aberto de boca para cima (o domo de
  12 × 5 × 12 px em 4 gomos inclinados a 22,5°, as varetas de 0,5 px, um gomo rasgado) ou virado pelo vento (as varetas para fora, o pano em
  tiras): o preto (o mais comum), o azul-marinho, o cinza e, raro, um colorido ou listrado. O CHINELO de borracha: a sola de 2,5 × 0,75 ×
  6 px com o lado de cor e a tira em Y de 0,5 px (o azul, o preto, o amarelo, o verde), sem marca; sozinho, ou o par separado (um a 1 a 3
  blocos do outro). O TÊNIS de lado (3 × 2,5 × 6, a sola branca, os cadarços claros), o SAPATO social preto e o BONÉ desbotado (4 × 2 × 5
  com a aba), sem emblema.
- **Variações:** o guarda-chuva fechado, aberto de boca para cima, virado pelo vento, só a armação; o chinelo sozinho e o par separado; o
  tênis de lado e de sola para cima; o sapato social; o boné; as cores; o guarda-chuva mais comum nas cidades da chuva ácida.
- **Raridade:** rara, de propósito (é um sinal, não lixo): o guarda-chuva 1 a cada 200 a 400 blocos de calçada da metrópole (o dobro na
  Floresta Morta e no Leito Seco, onde chove ácido), o calçado 1 a cada 300 a 500; dentro, 10 a 20% das salas e dos quartos.
- **Por quê:** um calçado sozinho na faixa de pedestre conta a fuga sem corpo, sem rosto e sem palavra; o chinelo é o mais brasileiro dos
  objetos. O guarda-chuva virado no ponto de ônibus é a cidade em que choveu e ninguém voltou.
- **Por que não existe:** nada parecido (nenhum guarda-chuva nem calçado nos mods; o inventário 5.5 tem só "as roupas no chão" do quarto,
  nunca feitas).
- **Depende de:** a Decoração (a Mobilia, os modelos, os materiais: o pano, a borracha); o LixoNasRuas (conta na cota como 1 coisa; a faixa e
  a pista pelo plano das ruas); o `Interiores.ONDE`; o clima por bioma ([[clima-do-devils-den]]).

#### 11. As lixeiras públicas que faltam (`lixeira_de_coleta_seletiva`, com a de aro e a de inox)
- **Onde:** (a) a praça da vila e o parque, o pátio da escola, o corredor do shopping, a frente do mercado, o mezanino do metrô; (b) a
  plataforma e o mezanino do metrô, o abrigo de ônibus da avenida, a estação de trem; (c) as paredes das plataformas do metrô, o corredor do
  shopping.
- **Tipo:** bloco (os ids `lixeira_de_coleta_seletiva`, `lixeira_de_aro`, `lixeira_de_inox`).
- **O que é:** (a) A SELETIVA: 4 cestos de 50 litros (6 × 10 × 6 px cada) num caixilho de aço (o poste de 1 px em cada ponta e a barra de
  cima), nas 4 cores (o azul, o vermelho, o verde, o amarelo), cada um com o pictograma do que leva (a folha dobrada, a garrafa PET, a
  garrafa de vidro, a latinha), sem letra; os cestos basculam no eixo, e o largado fica virado a 45° ou de boca para baixo. (b) A DE ARO: o
  aro de aço de 7 px num poste de 14 px, a tampa em anel e o SACO TRANSPARENTE pendurado (o plástico leitoso com as manchas de cor do lixo
  por dentro): a de segurança do metrô. (c) A DE INOX DE PAREDE: a meia-cana de 8 × 10 × 4 px aparafusada, a portinhola e o cinzeiro de
  areia em cima. O plástico desbotado e rachado, o inox manchado de marrom, a ferrugem nos parafusos.
- **Variações:** a seletiva inteira, com um cesto virado, com um faltando (o vão no caixilho), tombada; a de aro com o saco inteiro, rasgado
  (o lixo no pé), sem o saco, com o poste torto; a de inox com a portinhola aberta, amassada, caída da parede (no chão, os parafusos à
  mostra); as cores desbotadas pelo sol fora.
- **Raridade:** ocasional: (a) 25 a 40% das praças e dos parques (um conjunto), 20 a 30% das escolas e dos shoppings, 15% das frentes de
  mercado; (b) 1 a cada 12 a 24 blocos de plataforma, 20% dos abrigos da avenida; (c) 1 a cada 16 blocos de parede de plataforma,
  alternando com os painéis (item 22).
- **Por quê:** a seletiva de 4 cores é a lixeira de praça e de escola do Brasil, e cada cor se lê de longe; a de aro com o saco é a do
  metrô de verdade; o metrô, que não tem lixeira nenhuma, ganha duas.
- **Por que não existe:** hoje (inventário 1.2 e 2.5) há a `lixeira_de_poste` (o cesto laranja no poste), as três lixeiras de metal das
  casas e a caçamba; o 5.5 tem "a lixeira dupla" do shopping, nunca feita. Nenhuma das três daqui; o metrô não tem lixeira (6.1).
- **Depende de:** a Decoração (a Mobilia; as receitas da praça, da escola e do shopping; o ONDE); o item 23 ou as Ruínas (a peça no
  `PlanoDoMetro`) para o metrô; a lixeira dupla do 5.5 pode virar uma forma desta (um desenho só).

#### 12. O bota-fora (`cena_bota_fora`)
- **Onde:** a calçada na frente das casas e dos sobrados da vila e da metrópole (a frente do lote, nunca defronte da porta nem do portão); o
  grande, no terreno baldio da borda da metrópole.
- **Tipo:** cena.
- **O que é:** de 3 a 7 coisas em fila na coluna de dentro da calçada, ao longo da frente do lote (a coluna do meio-fio fica livre: o caminho
  não fecha): o sofá gasto (de pé ou tombado de lado), o colchão (a arte do `colchao_no_chao`, aprovado) EM PÉ encostado no muro ou
  deitado, a `tv_de_tubo` gasta, a geladeira deitada de costas, as cadeiras de madeira tombadas, o tapete ENROLADO (uma forma nova do
  `tapete_sujo`: o rolo de 3 × 3 × 14 px), as caixas de papelão e os sacos (o rasgado, item 8). No chão em volta, os miúdos novos.
- **Variações:** o da mudança (o colchão em pé, as caixas, as malas, o sofá: alguém se mudava); o da reforma (o entulho, a privada e a
  `pia_de_banheiro` arrancadas, o vaso quebrado); o da limpeza de casa (a TV, a cadeira, o tapete enrolado, os sacos); o grande do terreno
  baldio (8 a 15 coisas, os pneus, o entulho, os sacos: o descarte irregular).
- **Raridade:** rara: λ de 0,2 a 0,4 por caminhada de 10 km de rua (1 a cada ~3 km de calçada de casas), no máximo 1 por lado de
  quarteirão; o grande, em 30% das metrópoles, 1 ou 2 por cidade. Abaixo do teto das cenas (0,5).
- **Por quê:** usa quase só o que já existe e muda a rua: o sofá na calçada é a cena mais comum de bairro brasileiro e diz, sem palavra, que
  a vida parou no meio de uma mudança ou de uma reforma.
- **Por que não existe:** a calçada só recebe o lixo da lista do LixoNasRuas (inventário 1.6) e a decoração não põe móveis fora dos prédios
  (5.2). O 5.5 tem "o colchão velho e o carrinho de compras na calçada" (o plano da decoração) como peças soltas, não a cena.
- **Depende de:** a Decoração (o LixoNasRuas pôr os móveis de volume na calçada, contando como o foco na cota, com uma coluna livre; o lote
  e a porta pelo plano do PontosDeColeta; o colchão aprovado (5.4); a pose em pé do colchão e o tapete enrolado); o terreno baldio pede a
  leitura nova dos lotes vazios da planta.

#### 13. A carroça do catador (`carroca_de_catador`)
- **Onde:** o meio-fio das ruas da vila e da metrópole (junto de uma caçamba ou de uma lixeira cheia), a frente do mercado e da feira, o
  terreno baldio, a portaria do aterro sanitário.
- **Tipo:** veículo (o Carros).
- **O que é:** o carrinho de tração humana de quem vivia da reciclagem: a caixa de tábuas de 16 × 6 × 22 px (1 × 1,4 m, as laterais baixas
  de caixote) sobre um eixo com DUAS RODAS DE CARRO velhas (a arte comum do pneu), os dois VARAIS de 20 px (a madeira ou o cano) com a
  travessa da pega; pintada à mão numa cor desbotada (o azul, o verde, o vermelho), sem letra nem frase. A carga: o BAG de ráfia branco de
  14 × 14 × 14 px (o trançado) cheio, com as garrafas PET e as latinhas novas aparecendo na boca; o papelão desmontado em 6 a 10 camadas
  de 1 px amarradas com corda; um saco de latinhas; às vezes uma cadeira quebrada por cima.
- **Variações:** descansando nos varais (a caixa inclinada para a frente, os varais no chão: a pose de parada); nivelada num caixote;
  tombada de lado (o papelão escorregado, as garrafas e as latas rolando: a mancha); sem uma roda (o eixo no chão); vazia; as 3 cores; a
  carga cheia, pela metade, só o bag.
- **Raridade:** ocasional: um sorteio por cidade, 1 a cada 3 a 6 km de rua (λ de 0,3 a 0,5 por caminhada), metade junto de uma caçamba;
  0 a 2 na portaria do aterro.
- **Por quê:** mobilidade e lixo no mesmo objeto, um dos mais brasileiros da rua; a carga junta as latinhas e as garrafas novas, e a tombada
  espalha o lixo de verdade.
- **Por que não existe:** o Carros tem 103 tipos e nenhum de tração humana fora da bicicleta (inventário 4.1); o carrinho de compras é um
  móvel de dentro (1.2); o fardo de reciclável é um corte (5.5).
- **Depende de:** o Carros (um tipo novo no fim do `TipoDeCarro`, fora da Mistura; o modelo `lab/veiculos/carroca_de_catador.py`; um
  sorteio próprio por cidade no molde do NaColeta, junto das caçambas do PontosDeColeta; a Carga com a mancha da tombada, que a
  decoração enche pelo `Carga.manchasPerto`); a arte comum do pneu.

### B. A mobilidade

#### 14. O patinete (`patinete`)
- **Onde:** as calçadas da metrópole (o NaCalcada), o patamar de cima dos acessos do metrô, a zona dos patinetes (item 15), a praça seca das
  torres, o parque, a frente do shopping e do hospital; na vila, só o particular e o de criança.
- **Tipo:** veículo (o Carros).
- **O que é:** o ELÉTRICO DE ALUGUEL: 19 × 18 × 8 px (o comprimento, a altura do guidão, a largura): o deck de 3 × 1,5 × 11 com o tapete de
  borracha preto, a bateria por baixo (2,5 × 1 × 8), as rodinhas de 3,5 px, a coluna de 1 × 16 px, o guidão de 8 px com as manoplas, o
  farol apagado e o paralama de trás com o refletor; na COR DA FROTA da cidade (uma por cidade, como a cor do ônibus: o verde-limão, o
  amarelo, o laranja, o ciano, o vermelho, o roxo), desbotada, sem marca nem código. O PARTICULAR dobrável: o alumínio preto, cinza ou
  branco. O DE CRIANÇA: 13 × 12 × 6 px, as duas rodas da frente (o de três rodas), rosa, azul ou verde. A ferrugem só no aço (o eixo, os
  parafusos); o plástico desbotado, o alumínio opaco.
- **Variações:** deitado de lado (o mais comum: o patinete cai sozinho); de pé no descanso; ENCOSTADO (a coluna apoiada na parede, no poste,
  na lixeira, no arco); dobrado (o particular: a coluna deitada sobre o deck); na sarjeta (meio no meio-fio, inclinado); a PILHA (2 a 4
  jogados um por cima do outro); sem a roda da frente; o guidão partido (a coluna no chão ao lado); a BATERIA ARRANCADA (a caixa vazia
  debaixo do deck: a energia é a moeda do mundo, e a ideia só mostra a falta, sem contar quem levou); as cores da frota.
- **Raridade:** ocasional na metrópole: a terceira classe do NaCalcada (a moto 55%, a bicicleta 25%, o patinete 20%: ~1 a cada 500 a 600
  blocos de calçada), mais 1 a 4 em 30% dos acessos do metrô; raro na vila (o particular e o de criança, 1 a cada 600 blocos); a bateria
  arrancada em 40% dos de aluguel.
- **Por quê:** é o pedido do dono ("outro tipo de veículo urbano", "tombado, encostado, as estações"). O patinete deitado na calçada e
  jogado na boca do metrô é a cidade dos últimos anos antes do fim; a bateria levada ancora o objeto na lore sem mudá-la.
- **Por que não existe:** inventário 4.4 ("Não existem a moto da polícia, o patinete") e 6.1.
- **Depende de:** o Carros (um tipo novo de duas rodas no fim do `TipoDeCarro`; o modelo `lab/veiculos/patinete.py` sobre o
  `_duas_rodas.py`; o NaCalcada com a terceira classe; as poses novas ENCOSTADO e a pilha, na Postura, com o apoio do bicicletário
  generalizado (item 17); a cor da frota por cidade, no molde da cor do ônibus); as Ruínas (a zona do item 15; o patamar do acesso pelo
  `planta.metro()`).

#### 15. A estação das bicicletas e dos patinetes de aluguel (`estacao_de_compartilhados`)
- **Onde:** as calçadas da metrópole: perto dos acessos do metrô (a até 16 blocos do totem), a praça seca das torres, os cantos da rotatória
  (fora do lote do acesso), a frente do shopping, do hospital e do parque, as avenidas. Nenhuma na vila (a vila tem o bicicletário).
- **Tipo:** estrutura (as Ruínas) e a bicicleta da frota (o Carros).
- **O que é:** a DOCA de bicicletas: a fila de 6 a 12 travas ao longo do meio-fio (cada uma o poste baixo de 2 × 12 × 3 px com a garra da
  roda e a luzinha apagada, o aço cinza com a faixa na cor da frota) sobre a chapa de base de 2 px; numa ponta, o TOTEM (1 × 2 blocos: a
  caixa de 10 × 28 × 6 com a tela apagada e trincada, o leitor de cartão, o pictograma da bicicleta) com o PAINEL SOLAR pequeno no alto (as
  células azul-escuras em grade, inclinado a 22,5°). A ZONA dos patinetes: o retângulo pintado na calçada (o contorno branco ou da cor da
  frota com o pictograma do patinete pintado), às vezes com 2 a 4 postes de recarga (3 × 14 × 3, a tomada apagada). E a BICICLETA DA FROTA:
  o quadro aberto, a cesta grande fixa na frente, os paralamas, o protetor de corrente, o pneu grosso, toda na cor da frota da cidade (a
  mesma dos patinetes).
- **Variações:** a doca com 0 a 3 bicicletas presas (60% vazia: levaram); uma trava arrancada (a garra partida); uma bicicleta da frota
  depenada presa (sem a roda); o totem caído, a tela estilhaçada, SEM O PAINEL SOLAR (levado); só a chapa com os parafusos; a zona com a
  pintura apagada e 0 a 4 patinetes deitados dentro e fora dela; os postes de recarga tortos; a bicicleta da frota largada longe de
  qualquer estação (na sarjeta, na escada do metrô, na praça).
- **Raridade:** ocasional: 6 a 9 estações por metrópole (o raio/60), metade perto do metrô; a bicicleta da frota solta, rara (1 a cada 800 a
  1.500 blocos de calçada da metrópole); o painel solar levado em 50% dos totens.
- **Por quê:** o dono pediu "as estações" do patinete; a doca dá à metrópole o que o bicicletário dá à vila, e a bicicleta da frota é a
  variação de bicicleta mais reconhecível da cidade grande (todas iguais, da mesma cor). O painel solar levado lembra, sem texto, que a
  energia vale ouro.
- **Por que não existe:** o bicicletário existe só nas vilas, "nenhum na metrópole" (inventário 2.3; [[08-cidades-e-estradas]]); a
  bicicleta é um modelo só, a urbana de quadro diamante (4.1); não há nada de aluguel.
- **Depende de:** as Ruínas (a Sinalizacao: a peça nova com a reserva, no molde do bicicletário, e o contrato `estacoes(trecho)` para o
  Carros; a zona pintada como a `faixa_de_pedestre`); o Carros (a bicicleta da frota: modelo novo; presa na trava no molde do
  Bicicletarios; o patinete, item 14).

#### 16. A bicicleta de criança (`bicicleta_infantil`)
- **Onde:** as calçadas da vila (na frente das casas), a praça da vila, o parque e a praça da metrópole, a frente da escola.
- **Tipo:** veículo (o Carros).
- **O que é:** a bicicleta aro 16: 18 × 11 × 7 px (o quadro pequeno e baixo), as RODINHAS LATERAIS de 3 px no eixo de trás, o quadro de
  cor viva (o rosa, o azul, o vermelho, o amarelo, o verde), os pneus brancos, a cestinha de plástico na frente (25%), as fitas paradas nas
  manoplas (0,25 px); a ferrugem fina das bicicletas (os 3 graus), a cor desbotada fora.
- **Variações:** DE PÉ NAS RODINHAS (a única bicicleta que fica de pé sozinha); apoiada numa rodinha (inclinada a ~15°: com as rodinhas, ela
  não deita); tombada sem uma rodinha (a partida no chão ao lado); encostada no muro; com e sem a cestinha; as 5 cores.
- **Raridade:** rara: 10 a 15% das bicicletas da calçada da vila, 5% das da metrópole; uma em 20% das praças.
- **Por quê:** tira a bicicleta da repetição de um modelo só e diz que ali morava família; as rodinhas a deixam de pé, uma silhueta que
  nenhuma outra bicicleta tem. Sem rosto e sem drama: é a bicicleta, não a criança.
- **Por que não existe:** a BICICLETA é um tipo só (inventário 4.1; `lab/veiculos/bicicleta.py`: a urbana de quadro diamante, aro 26, com
  a cesta e a garupa); os brinquedos no chão estão no 5.5 só como ideia.
- **Depende de:** o Carros (um tipo novo, o modelo `lab/veiculos/bicicleta_infantil.py` sobre o `_duas_rodas.py`; a pose de pé nas
  rodinhas e a apoiada na rodinha, na Postura; o NaCalcada).

#### 17. A bicicleta: presa e depenada, encostada, empenada, de entrega (`bicicleta_estados_novos`)
- **Onde:** as calçadas da vila e da metrópole; os bicicletários da vila; na metrópole, presa nos postes de luz, nas placas, nas grades do
  parque, nos pilaretes (item 32) e nas travas da estação (item 15); a fachada das casas (encostada); perto dos carros batidos (a empenada).
- **Tipo:** variante (da BICICLETA).
- **O que é:** os estados que a bicicleta de hoje não tem: (a) PRESA E DEPENADA: o cadeado em U (3 × 5 × 0,5 px de aço) ou o cabo enrolado
  (0,5 px, preto ou vermelho) no quadro e no poste; sem a roda da frente (o garfo no chão, o quadro inclinado para a frente), sem as duas
  (o quadro pendurado no cadeado), sem o selim (o furo do canote), sem o guidão, a corrente caída; (b) ENCOSTADA na parede, no muro, na
  árvore, na lixeira ou no poste (o apoio do bicicletário generalizado: quase em pé, inclinada de 6 a 10 graus); (c) EMPENADA: a roda da
  frente em S (as duas metades a ±12°), o quadro dobrado (a atropelada); (d) DE ENTREGA: a caixa térmica cúbica de 8 × 8 × 8 px na garupa,
  lisa numa cor (o vermelho, o laranja, o amarelo, o verde, o preto) com a faixa refletiva cinza, a tampa aberta e vazia em 30%: a irmã do
  baú de entrega da moto; (e) AS PEÇAS QUE SOBRAM: a roda solta deitada (14 px, os raios da textura de hoje, às vezes empenada), o quadro
  sozinho, o selim solto.
- **Variações:** presa sem a roda da frente; sem as duas; sem o selim; sem o guidão; a corrente caída; o cadeado em U e o cabo; encostada na
  parede, no muro, na árvore, na lixeira, no poste; empenada; de entrega com a caixa fechada e aberta; a roda solta, o quadro sozinho, o
  selim solto (as PECA novas, junto da depenada).
- **Raridade:** ocasional a rara: (a) 30 a 40% das bicicletas presas dos bicicletários ficam depenadas; na metrópole, 1 presa a cada 400 a
  800 blocos de calçada, 70% delas depenadas; (b) 15 a 25% das bicicletas da calçada da vila ficam encostadas; (c) 3 a 5% das bicicletas,
  40% das que ficam a até 4 blocos de um carro batido; (d) 1% (rara, como o baú da moto, 0,7%); (e) junto de metade das depenadas. A medir
  no VariedadeTest (o teto das raras).
- **Por quê:** "mais variações de bicicleta" sem um modelo a mais: o quadro preso no poste sem as rodas é a cidade saqueada aos poucos, e a
  encostada na casa da vila é a bicicleta de todo dia. A metrópole, que hoje não tem bicicleta presa, ganha a dela.
- **Por que não existe:** hoje ([[09-os-carros]]) a bicicleta fica "sempre deitada" na calçada, "sempre com" as rodas (o `Frota.sorteio`),
  presa só no arco inteiro do bicicletário, que não existe na metrópole; os acessórios são a cesta e a garupa (inventário 4.2). A
  bicicleta no engate (o corte, 5.5) é outra coisa.
- **Depende de:** o Carros (a Postura: as poses ENCOSTADA e PRESA_NO_POSTE; o sorteio das rodas, do selim e do guidão da bicicleta; os
  acessórios novos, o cadeado e a caixa de entrega, com a chance 0 na ficha e o nome no fim; as PECA novas no JuntoDosCarros); as Ruínas
  (os postes, as placas e os pilaretes como apoio, pelas reservas que o NaCalcada já lê).

#### 18. O comércio ambulante (`comercio_ambulante`)
- **Onde:** a praça da vila, o parque e os cantos da rotatória, a frente da escola, a saída do metrô (o patamar de cima), a frente do
  hospital, a feira, o ponto de ônibus da avenida.
- **Tipo:** objeto pequeno (os carrinhos, móveis de 2 blocos da Decoração) e o triciclo (um tipo novo do Carros).
- **O que é:** (a) o TRICICLO DE CARGA: a bicicleta de três rodas com a caixa entre as duas da frente (1 × 2 blocos): a caixa de isopor
  branca com a tampa (o picolé), a vitrine de vidro (os churros) ou a grade com 2 ou 3 botijões (o triciclo do gás: a arte do
  `botijao_de_gas` de hoje); o cano do guarda-sol; (b) o CARRINHO DE PIPOCA (o do 5.5): a caixa de vidro em cima, as listras vermelhas e
  amarelas, as duas rodas de bicicleta, o queimador apagado, o telhadinho; (c) o CARRINHO DE CACHORRO-QUENTE: o aço com a caixa quente,
  o telhadinho, as bisnagas sem rótulo (a vermelha e a amarela), o botijão pequeno; (d) o CARRINHO DE PICOLÉ: a caixa branca de fibra
  num carrinho de duas rodas e o GUARDA-SOL listrado grande. Sem letra, sem marca, nada aceso. O isopor solto do vendedor é a
  `caixa_de_isopor` da equipe do aeroporto (um desenho só).
- **Variações:** o triciclo do picolé, dos churros e do gás; os carrinhos de pipoca, de cachorro-quente e de picolé; fechado, aberto e
  revirado (vazio), tombado de frente (os varais para cima), sem as rodas (num tijolo), o vidro quebrado, o guarda-sol fechado, rasgado
  ou caído; a ferrugem e o desbotado.
- **Raridade:** ocasional: 1 ou 2 carrinhos em 30 a 40% das praças das vilas; 25% das escolas com um carrinho na frente; 20% dos acessos do
  metrô da praça; o triciclo 1 a cada 3 a 5 km de rua da metrópole.
- **Por quê:** é quem ocupava a calçada e a porta da escola; cada carrinho tem uma silhueta que se reconhece de longe (o guarda-sol, a
  vitrine, os botijões), e o triciclo é mais uma variação de bicicleta do pedido.
- **Por que não existe:** do comércio de rua só há a feira (as barracas, as bancas e as lonas fixas: inventário 2.7) e os balcões de
  dentro; o 5.5 tem só "o carrinho de pipoca" e "o quiosque" (do shopping), nunca feitos. Nenhum triciclo (4.1).
- **Depende de:** a Decoração (os carrinhos como móveis de 2 blocos (D) na receita da praça ao ar e nos focos novos da escola e do metrô; o
  botijão de hoje); o Carros (o triciclo, sobre o `_duas_rodas.py`); o item 23 para o patamar do acesso.

#### 19. O ônibus articulado (`onibus_articulado`)
- **Onde:** as linhas de ônibus das avenidas da metrópole (a pista, o ponto da avenida), o anel da rotatória.
- **Tipo:** veículo (o Carros).
- **O que é:** o ônibus de duas caixas ligadas pela articulação, ~18 m (288 px) ao todo: a caixa da frente de 150 px com a cabine e o
  motor, a de trás de 130 px e a SANFONA de 8 px no meio (o fole de borracha preta canelado em dobras de 1 px, o anel giratório no piso);
  3 eixos, 4 portas de duas folhas (a regra das portas dobráveis de hoje), as janelas em fita, na COR DA EMPRESA DA CIDADE como o ônibus de
  hoje, a ferrugem e os amassados por caixa. Por dentro, o de hoje (os bancos, a roleta, o posto do motorista) e o anel da sanfona.
- **Variações:** reto, encostado no meio-fio do ponto, as portas abertas; o CANIVETE (as duas caixas em ângulo de 20 a 60 graus: a de trás
  atravessada nas faixas, a avenida fechada); a sanfona rasgada (o fole em tiras, o vão entre as caixas); a caixa de trás desengatada (a
  sanfona partida, as caixas separadas por 1 a 2 blocos); tombado de lado (só a caixa de trás, a sanfona torcida); as cores da cidade.
- **Raridade:** rara: só nas linhas das avenidas das metrópoles de raio 460 ou mais, 1 a cada 3 a 6 km de avenida (λ de 0,2 a 0,4 por
  caminhada); o canivete em 25% deles.
- **Por quê:** é o ônibus dos corredores das grandes cidades brasileiras, e o canivete atravessado na avenida é uma cena que só ele faz; a
  sanfona se reconhece de longe.
- **Por que não existe:** o ONIBUS é um tipo só e rígido (inventário 4.1: o urbano, o rodoviário, o escolar e o de presos são pinturas e
  acessórios); nenhum veículo articulado fora dos trens engatados.
- **Depende de:** o Carros (dois tipos, a caixa da frente e a de trás, ligados como os vagões: a conta do engate e do passo da composição
  adaptada à rua, com o ângulo da articulação na Postura e as duas caixas no Pegada; o modelo `lab/veiculos/onibus_articulado.py` a partir
  do `onibus.py`; a Frota nas linhas de ônibus das avenidas); a cor por cidade de hoje.

#### 20. O táxi, o ponto de táxi e o ponto de mototáxi (`taxi`)
- **Onde:** as ruas e as avenidas da metrópole; o ponto de táxi na frente do hospital, do shopping, da estação de trem e nos cantos da
  rotatória; o ponto de mototáxi na praça da vila.
- **Tipo:** variante (do sedã e do hatch) e o ponto (estrutura das Ruínas).
- **O que é:** o TÁXI: o sedã ou o hatch na COR DOS TÁXIS DA CIDADE (uma por cidade: o branco, o amarelo, o laranja, o vinho, o
  azul-claro, o verde e branco), com o LUMINOSO do teto (a caixinha de 8 × 3 × 3 px, branca ou da cor, sem palavra: só a faixa xadrez
  preta e branca pintada de lado) e, às vezes, a faixa xadrez nas portas; o taxímetro apagado no painel. O PONTO DE TÁXI: 3 a 6 vagas
  pintadas no meio-fio (o retângulo branco com o pictograma do carro, como a faixa de pedestre: o asfalto pintado), a GUARITA de 1 × 1
  bloco (a caixinha de chapa com a janela, o banco e a prateleira do telefone) e 0 a 3 táxis em fila, um com a porta aberta. O PONTO DE
  MOTOTÁXI (na vila): as motos de hoje em fila na praça, o COLETE de cor pendurado no guidão (o número pintado nas costas: os números
  valem) e o banco de madeira.
- **Variações:** o sedã e o hatch; as 6 cores por cidade; com e sem o luminoso (o caído no chão ao lado); a faixa xadrez nas portas; o ponto
  com a fila, com um só, vazio (só as vagas e a guarita); a guarita inteira, sem a porta, tombada; o mototáxi com 2 a 5 motos e os coletes.
- **Raridade:** ocasional: os táxis são 2 a 3% dos carros das ruas da metrópole (tirados dos comuns: a quantidade de carros não muda); o
  ponto em 40% das frentes de hospital, shopping e estação e em 1 a 3 cantos de rotatória; o mototáxi em 25% das praças das vilas.
- **Por quê:** o carro de rua ganha a pintura que todo mundo conhece, na cor da cidade (o jeito do ônibus), e a frente do hospital e da
  estação ganha a fila de táxis esperando quem não veio.
- **Por que não existe:** as pinturas de rua são a cor comum e os serviços (a polícia, a ambulância, o bombeiro, o ônibus, o caminhão de
  lixo: [[09-os-carros]], "Pinturas"); nenhum táxi, nenhum luminoso, nenhuma vaga pintada fora do estacionamento e do aeroporto.
- **Depende de:** o Carros (a pintura nova por cidade e o acessório do luminoso, com a chance 0 na ficha e o nome no fim; a parte do táxi
  na Mistura da rua da metrópole; o lugar no ponto, no molde do ônibus no ponto); as Ruínas (a Sinalizacao: as vagas pintadas e a guarita,
  com a reserva); o colete (um acessório novo da moto).

### C. O ponto de ônibus

#### 21. O abrigo de alvenaria: o ponto da vila e o da beira da rodovia (`abrigo_de_alvenaria`)
- **Onde:** os pontos da vila (hoje só a placa: a cruz principal e as linhas sorteadas); a beira das rodovias que chegam numa vila (a até
  1.500 blocos dela), no acostamento alargado.
- **Tipo:** estrutura (as Ruínas).
- **O que é:** o abrigo de cidade pequena: 3 paredes (o fundo e os dois lados) de reboco ou de tijolo, no estilo da vila (o `Piso.estilos`),
  de 3 ou 4 blocos de frente por 1,5 a 2 de fundo e 2,5 de alto; o banco de concreto ao longo do fundo (a laje sobre dois pés); o teto de
  laje com a pingadeira, de telha ou de chapa; a parede pintada numa cor desbotada (o branco com a barra azul, o amarelo, o verde) e o
  pictograma do ônibus pintado no lado (o mesmo da `placa_onibus`), sem nome de lugar nenhum. Na rodovia: a baia de asfalto ao lado da
  pista (o acostamento alargado em 2 blocos, de 8 a 12 de comprido) e, em metade, a trilha de terra que sai dele para o ermo.
- **Variações:** o da vila; o da beira da rodovia com a baia e a trilha; o de madeira (as tábuas mortas e a telha, nas vilas da Floresta
  Morta); inteiro; sem o teto; meio desabado (uma parede no chão, o entulho); só o banco; a pintura descascada em manchas; o lixo acumulado
  no canto (item 9), os copos e o jornal no banco.
- **Raridade:** ocasional na vila (30 a 40% dos pontos de placa: 1 a 3 por vila); rara na rodovia (1 a cada 3 a 6 km das rodovias que
  chegam numa vila, no máximo 2 por rodovia).
- **Por quê:** o ponto da vila hoje é uma placa; o abrigo de alvenaria é o ponto de cidade do interior. E a rodovia, que não tem objeto
  nenhum, ganha o abrigo solitário no acostamento com a trilha que some no ermo: quem esperava ali vinha de onde?
- **Por que não existe:** "a vila só tem a placa" (inventário 2.3: a placa e, em 35%, a faixa amarela); as rodovias não têm nada fora do
  posto, dos postes e das placas (3.2 e 6.3).
- **Depende de:** as Ruínas (a Sinalizacao da vila e a da rodovia: a peça nova com a reserva, os blocos de hoje, a baia no Leito e na
  Estrada da rodovia); o Carros (o ônibus parado no ponto da vila, hoje 5% das placas; o rodoviário na baia, raro); a Decoração (o lixo do
  abrigo, na cota e no foco).

#### 22. O painel de anúncio sem palavra: o do abrigo, o do metrô e o outdoor (`painel_de_anuncio`)
- **Onde:** os abrigos de ônibus da metrópole (uma ponta do fundo), as paredes das plataformas e do mezanino do metrô, a parede da via da
  estação funda (de frente para a ilha), os telhados dos edifícios das avenidas, os lotes vazios das esquinas de avenida, a entrada da
  metrópole pela rodovia.
- **Tipo:** bloco (as Ruínas).
- **O que é:** um jogo só de imagens em 4 tamanhos: (a) o MUPI do abrigo, 1 × 2 blocos de pé (a moldura de alumínio de 1 px, o acrílico,
  o cartaz por trás); (b) o PAINEL do metrô, 2 × 1 na parede, no lugar do azulejo (como a placa do metrô a cada 12), de Y + 2 a Y + 3,
  debaixo da faixa da cor; (c) o PAINEL GRANDE da via, 4 × 2; (d) o OUTDOOR, 6 × 3 em dois postes de aço ou na treliça com a passarela. As
  IMAGENS, sem letra, sem marca, sem rosto e sem bicho, desenhadas por código e partidas pelos blocos (32 × 16 px no painel de 2 × 1): o
  pôr do sol na serra (o degradê laranja, a serra escura, o sol), o carro prata de perfil na estrada, a garrafa escura e a onda branca num
  fundo vermelho, o telefone de tela azul, a xícara com 3 linhas de vapor, o avião no céu, o tênis de lado, a torre de vidro no
  entardecer, a cruz vermelha com o coração (a campanha de saúde), as listras e os círculos de cor, o hambúrguer, o trem do metrô nas cores
  das linhas. Fora, o sol desbota tudo para o ciano e o branco; no metrô, as cores ficam mais vivas.
- **Variações:** os 4 tamanhos; as 12 imagens; inteiro e desbotado; RASGADO em tiras (por baixo, o cartaz de antes com outra imagem, e o
  fundo branco); sem o cartaz (o fundo com as marcas da cola); o acrílico trincado e estilhaçado (o mupi); a moldura torta, pendurada por
  um canto (22,5°) e caída (o painel do metrô); o outdoor sem as placas (só a treliça, 1 ou 2 pendendo) e o caído no telhado.
- **Raridade:** comum no metrô (é o pedido do dono: 60 a 85% das posições livres da parede, cada uma com a imagem e o estado sorteados,
  nenhuma estação igual à outra); 50% dos abrigos da metrópole; o outdoor ocasional (1 a cada 300 a 600 blocos de avenida, 10 a 20% dos
  telhados de edifício de avenida, 1 a 3 na entrada).
- **Por quê:** são os "posters nas paredes" do dono. A imagem grande sem palavra se lê como anúncio pela moldura e pela composição, e o
  rasgado mostrando o de baixo dá à parede uma história de camadas.
- **Por que não existe:** o metrô não tem "nenhum poster" (inventário 6.1; as paredes são o azulejo, a faixa e a placa a cada 12); o
  abrigo é o vidro do fundo (2.3); os painéis de fachada são lisos de cor (2.2); "não existe ... outdoor" (6.6).
- **Depende de:** as Ruínas (o `PlanoDoMetro`: um Material novo na casca da parede, como a PLACA; a Sinalizacao: a ponta do abrigo; o
  Construcao: o outdoor no telhado pelo desenho do edifício); a arte (as imagens por código; o bloco com o PEDAÇO e a imagem, o jeito das
  partes da porta do cofre). O mesmo jogo serve o cartaz colado (item 35) e o `cartaz_de_saude` da equipe da saúde.

### D. O metrô por dentro

#### 23. O metrô na decoração (`metro_na_decoracao`, a capacidade)
- **Onde:** as estações do metrô (as plataformas, o mezanino, as passagens e os patamares dos acessos) e a via dentro das caixas das
  estações.
- **Tipo:** capacidade.
- **O que é:** hoje o metrô "não é Predio e não chega ao mod" da decoração. A proposta: uma consulta pura do metrô, no molde da que o Carros
  já usa para os vagões (`planta.metro()` e o `PlanoDoMetro.doChunk`): as células livres do chão das plataformas, do mezanino e dos
  patamares (fora dos bancos, das escadas, da borda amarela, das passagens e do caminho de 80% livre), as faces livres das paredes de
  azulejo por fileira e lado (fora da placa e da faixa), o lastro entre os trilhos dentro das caixas das estações, e os vagões parados (do
  VagoesDoMetro) com as portas abertas para a plataforma. Um passo novo da decoração, depois do ObrasDoMetro e dos vagões no mesmo chunk,
  enche esses lugares com o que é solto e o que já é da decoração. O que é fixo (os painéis, os mapas, as catracas, a máquina, o terceiro
  trilho, o portão) fica com as Ruínas, escrito pelo próprio `PlanoDoMetro`.
- **Variações:** o chão da plataforma (rasa e ilha); o mezanino; o patamar de baixo e o de cima do acesso; a passagem pela parede; o lastro
  das estações (o lixo que caiu na via); a mancha na frente das portas abertas dos vagões; o CIMA na parede de azulejo (o extintor e o
  relógio de parede de hoje); e os empréstimos das outras equipes: o banco (o `assento_de_embarque` do aeroporto, o perfurado de um lado
  só, encostado na parede, nas linhas que sortearem o aço no lugar da escada de concreto), o monitor pendurado (o `monitor_de_voo`), a
  placa de pictograma (a saída, a escada), a caixa da mangueira (o `abrigo_de_mangueira` da emergência).
- **Raridade:** — (capacidade; cada item tem a sua).
- **Por quê:** sem ela, o metrô fica só com o que as Ruínas desenham; com ela, o lixo, os bancos e a cena entram como nos prédios, e o metrô
  "conversa" com os vagões (a integração pedida em 16/10/2026, item 7).
- **Por que não existe:** inventário 5.2 (a decoração "não sabe hoje: pôr fora dos Predio (as bases, o metrô...)"), 6.1 e 6.3.
- **Depende de:** as Ruínas (as consultas puras novas no `PlanoDoMetro` e na `PlantaDoMetro`, no molde de `cotaEm()` e `arrancadoEm()`); o
  Carros (os lugares dos vagões, pelo VagoesDoMetro); a ordem do chunk (`Estrada.place`: o metrô, depois os ganchos DEPOIS, depois a
  decoração); o teste de determinismo da ordem dos chunks.

#### 24. O mapa do metrô sem nenhuma letra (`mapa_do_metro`)
- **Onde:** as paredes das plataformas (por cima dos bancos e entre os painéis), o mezanino (perto da bilheteria e das catracas), o patamar
  de cima dos acessos (ao lado do totem), dentro dos vagões (por cima das portas: item 28).
- **Tipo:** bloco (as Ruínas).
- **O que é:** (a) a FAIXA DA LINHA: a tira de 1 bloco de alto e 3 a 8 de comprido, feita de ladrilhos (cada face de 16 × 16): a linha na
  cor dela (2 px de grosso), as estações em círculos brancos de 4 × 4 com o anel da cor, a BALDEAÇÃO no círculo duplo com o traço da cor
  da outra linha, o VOCÊ ESTÁ AQUI no ponto cheio maior com dois anéis (o pictograma), a seta do sentido e a barra das pontas; nenhum
  nome. Os ladrilhos seguem a linha DE VERDADE: a ordem das estações dela, as baldeações com as cores das outras, a estação de onde se
  olha. (b) O MAPA DA REDE: o quadro de 2 × 2 ou 3 × 2 blocos com as linhas da cidade em retas coloridas que se cruzam (a rede é uma
  grade debaixo das avenidas: o desenho é fiel), os pontos das estações, o círculo da rotatória no meio como referência e o você está
  aqui. O jogador conta as estações até a baldeação sem ler nada.
- **Variações:** a faixa curta (3) e a longa (8); o mapa da rede de 2 × 2 e de 3 × 2; inteiro e desbotado; riscado (as riscas claras de
  1 px, nunca letra); com um ladrilho faltando (o fundo à mostra); a moldura pendurada por um canto e caída no chão; o acrílico trincado;
  as 4 cores das linhas.
- **Raridade:** comum no metrô (define a estação, cada uma com a sua chance): 1 ou 2 faixas por plataforma em 60 a 80% das estações; o mapa
  da rede em 50 a 70% dos mezaninos e em 25% dos patamares de cima.
- **Por quê:** o dono pediu "mapas de linha SEM texto". Feito da rede de verdade da cidade, o mapa vira informação: um jogo de leitura sem
  palavra, e cada metrópole tem o seu.
- **Por que não existe:** o metrô tem a placa do metrô (o símbolo do trem: inventário 2.9) e o totem com o painel da cor; "nenhum ... mapa"
  (6.1).
- **Depende de:** as Ruínas (o bloco novo com o ladrilho e a cor; o `PlanoDoMetro` escolhe os ladrilhos pela planta do metrô: as linhas, as
  estações em ordem, as baldeações; ~40 texturas por código); o vagão (item 28) usa a mesma arte.

#### 25. A catraca de verdade e o portão de serviço (`catraca`)
- **Onde:** a linha de catracas do mezanino da estação funda (onde hoje fica a grade com os vãos, em 50% das estações); a passagem do acesso
  na estação rasa (2 ou 3 catracas: novo).
- **Tipo:** variante (a troca do desenho de blocos pelo bloco).
- **O que é:** a linha de hoje é a GRADE nas colunas pares, a 17 do centro (`PlanoDoMetro`: o `Material.GRADE` em |ds| = 17). Muda: cada
  grade vira o PEDESTAL da catraca: a caixa de inox de 5 × 15 × 14 px na altura da cintura, o braço de 1 × 1 × 7 px atravessando o vão e o
  cubo dos braços, o VALIDADOR no alto (o vidro escuro com o pictograma do cartão) e os dois pictogramas apagados da passagem (a seta verde
  e o X vermelho), a fenda do bilhete. Os vãos continuam passagens. Na ponta da linha, o PORTÃO DE SERVIÇO: o poste e a folha de vidro e
  aço de 14 px que abre para dentro.
- **Variações:** inteira (o braço travado no vão); o braço caído (o antipânico: a passagem liberada); sem o braço (só o cubo); a tampa do
  lado aberta e o cofre do bilhete vazio pendurado; arrancada (só a chapa do chão com os parafusos); tombada; o portão de serviço fechado,
  aberto e arrancado (a folha no chão).
- **Raridade:** comum onde há catraca (o sorteio de hoje, 50% das estações), o estado de cada uma sorteado (inteira 35%, braço caído 25%,
  sem braço 15%, tampa aberta 15%, arrancada 7%, tombada 3%); a linha curta da rasa em 40% das estações rasas.
- **Por quê:** a catraca é o objeto que diz "metrô" no mezanino; a grade com os vãos parece uma cerca. O braço caído e a tampa aberta
  mostram a fuga e o saque sem palavra.
- **Por que não existe:** inventário 2.15: as catracas do metrô são "a grade com os vãos" (desenho de blocos); nenhum bloco de catraca.
- **Depende de:** as Ruínas (o bloco novo nos BlocosDoMetro, o modelo no `lab/gera_metro.py`; o `PlanoDoMetro` troca a GRADE pela CATRACA
  nas mesmas colunas); o caminho nunca fecha: só a caixa tem colisão, e o portão de serviço fica aberto em 60%.

#### 26. A máquina de bilhetes e o guichê (`maquina_de_bilhetes`)
- **Onde:** o mezanino do metrô (2 a 4 em fila na parede perto da bilheteria), o patamar de baixo da estação rasa (1 ou 2).
- **Tipo:** bloco (as Ruínas).
- **O que é:** a máquina de autoatendimento de 1 bloco de largura por 2 de alto (no molde do `caixa_eletronico`, que tem 2 de alto): o
  corpo de aço de 14 × 28 × 8 px com a faixa na cor da linha, a TELA apagada de 8 × 6 com o reflexo, o teclado em quadradinhos (sem
  número), a fenda da moeda e a do cartão, a bandeja do bilhete, os pictogramas (a moeda, o cartão, o bilhete) e a cobertura no alto. E O
  GUICHÊ: a bilheteria de hoje (o balcão de concreto, o vidro e o teto baixo) ganha o furo de voz (a grelha redonda no vidro) e a concha do
  troco, e por dentro a `cadeira_giratoria`, a papelada e a gaveta do caixa arrombada (o `arquivo_revirado`).
- **Variações:** inteira; a tela estilhaçada; ARROMBADA (a porta da frente aberta na dobradiça e o cofre vazio); tombada de cara no chão
  (2 blocos deitada); sem a frente (as caixas cinza e os cabos); o guichê com o vidro inteiro, trincado, sem o vidro; por dentro, a
  giratória tombada, a papelada, a gaveta aberta.
- **Raridade:** comum no metrô: as máquinas em 60% dos mezaninos e em 30% dos patamares da rasa (inteira 30%, tela 30%, arrombada 25%,
  tombada 10%, sem a frente 5%); o guichê por dentro em toda bilheteria (70% das estações), cada peça com a sua chance.
- **Por quê:** é a "bilheteria" do foco: o lugar de comprar o bilhete. A máquina arrombada é o saque das moedas num mundo em que a energia
  virou a moeda.
- **Por que não existe:** a bilheteria de hoje é desenho de blocos (inventário 2.15); o 5.5 tem "o guichê" como ideia, sem detalhe;
  nenhuma máquina de bilhetes.
- **Depende de:** as Ruínas (o bloco de 2 de alto nos BlocosDoMetro, no molde do `caixa_eletronico`; a peça na parede do mezanino pelo
  `PlanoDoMetro`); o item 23 para o de dentro do guichê (móveis de hoje).

#### 27. A via do metrô: o terceiro trilho, o sinal, os números e a manutenção parada (`via_do_metro`)
- **Onde:** a via das linhas do metrô (a rasa e a funda), as paredes dos túneis, as pontas das estações.
- **Tipo:** variante (do TRILHO no metrô) e bloco (o sinal).
- **O que é:** (a) O TERCEIRO TRILHO: o trilho da energia, desenhado na beira de fora da coroa do TRILHO do metrô (uma variante do bloco
  dono, como o estado e a madeira de hoje): o perfil de aço a 4 px do lastro sobre os isoladores de cerâmica branca (a cada 4 a 6 px) e a
  TÁBUA DE PROTEÇÃO amarela desbotada por cima, com a rampa nas pontas. Morto, como tudo. (b) O SINAL DO TÚNEL: a caixa preta de 4 × 10 ×
  3 px no suporte da parede, 2 ou 3 lentes redondas apagadas (o vermelho, o amarelo e o verde escuros) com as palas, a plaquinha com o
  número pintado; nas saídas das estações e a cada 128 a 192 blocos. (c) OS NÚMEROS PINTADOS: os números brancos de estêncil na parede do
  túnel (a cada 50 a 100 blocos) e o número da plataforma nas pontas (os números valem; as letras não). (d) A MANUTENÇÃO QUE PAROU: o
  `AUTO_DE_LINHA` da ferrovia parado no túnel, com as ferramentas e os cones em volta.
- **Variações:** o terceiro trilho inteiro, sem a tábua (o aço enferrujado), a tábua caída no lastro, ARRANCADO (os isoladores sem nada:
  levaram o aço, nos trechos em que os cabos também foram levados), torto no desabamento; o sinal inteiro, com uma lente quebrada, torto
  pendurado, caído no lastro; os números inteiros e apagados pela metade; o auto de linha parado no túnel com os cones.
- **Raridade:** comum o terceiro trilho (a linha inteira: diz "metrô" na via), com o estado por trecho; ocasionais o sinal (2 por estação, 1
  a cada 128 a 192 de túnel) e os números; raríssimo o auto de linha (em 15% das metrópoles com metrô).
- **Por quê:** o túnel longo hoje é lastro, trilho e cabo; o terceiro trilho morto e o sinal apagado dizem metrô a cada passo e lembram
  que a energia que movia tudo acabou; os números deixam o jogador se orientar no escuro.
- **Por que não existe:** a via do metrô é a da ferrovia (inventário 2.8 e 2.9: o TRILHO, o lastro, o para-choque, os cabos, a luminária
  velha); o `sinal_da_ferrovia` é o par de luzes da passagem de nível; os números pintados só existem no aeroporto e nos militares; o
  VagoesDoMetro só põe vagões.
- **Depende de:** as Ruínas (um bit novo na variante do TRILHO do `PlanoDoMetro`, só no metrô; o modelo do terceiro trilho; o sinal na casca
  do túnel; os números como textura de parede); o Carros (a trava do vão do VagoesDoMetro passa a contar o terceiro trilho e o sinal: o
  CarrosTest e o VagoesDoMetroTest conferem; o auto de linha, um sorteio novo no VagoesDoMetro).

#### 28. O vagão do metrô por dentro (`vagao_do_metro_por_dentro`)
- **Onde:** o `VAGAO_DO_METRO`, em todas as cenas (na estação, no túnel, descarrilado, contra o desabamento); a plataforma em frente às
  portas abertas.
- **Tipo:** variante.
- **O que é:** hoje, por dentro (o que se vê pelas janelas quebradas e pelas portas abertas), o piso, os bancos ao longo dos lados e os
  balaústres amarelos. Os acessórios novos, cada um com a sua chance: (a) a FAIXA DO MAPA em cima de cada porta, na cor da linha do vagão
  (a arte do item 24); (b) os ANÚNCIOS em cima das janelas (3 a 5 por lado, as imagens do item 22); (c) as ALÇAS DE MÃO penduradas na barra
  do teto (a barra de 1 px, as alças de 1 × 3 com a pega em triângulo); (d) os ASSENTOS PREFERENCIAIS perto das portas numa cor (o
  azul-escuro ou o amarelo) com os pictogramas pintados em cima (a bengala, a grávida, a cadeira de rodas: silhuetas sem rosto, como a da
  placa de pedestre); (e) o LIXO DO PISO (2 a 5 miúdos: o copo, o jornal, a latinha); (f) os ESQUECIDOS: o guarda-chuva e a mala no banco;
  (g) a cabine revirada (o console aberto, a poltrona rasgada).
- **Variações:** a faixa do mapa inteira e arrancada; os anúncios inteiros, rasgados, sem; as alças penduradas e caídas; os preferenciais
  nas 2 cores; o lixo pouco ou muito; o vagão contra o desabamento com TUDO JOGADO PARA A FRENTE (o tranco: o lixo e as alças caídas na
  ponta da frente); a MANCHA na plataforma em frente às portas abertas (o lixo que saiu pelas portas); os esquecidos; a cabine revirada.
- **Raridade:** comum a rara: a faixa do mapa em 85% dos vagões, os anúncios em 70%, as alças em 60%, os preferenciais em 50% (pela
  cidade), o lixo em 70%, a cabine revirada em 30% das cabines, os esquecidos em 5%.
- **Por quê:** o jogador olha para dentro pela janela quebrada (45% dos vagões sem vidro): hoje vê bancos vazios; com o mapa, os anúncios e
  o lixo jogado para a frente pelo tranco, o vagão vira o lugar onde as pessoas estavam.
- **Por que não existe:** o vagão (inventário 4.2; [[09-os-carros]], "O vagão do metrô") tem a cabine, a testa e as 6 portas; por dentro, só
  o piso, os bancos e os balaústres.
- **Depende de:** o Carros (os acessórios novos do `VAGAO_DO_METRO` com a chance 0 na ficha e o nome no fim; a textura, hoje 512 × 320 e
  5,2 MB, pode pedir mais folha; a Carga com a mancha na plataforma); a arte dos itens 22 e 24; a decoração enche a mancha (item 23).

#### 29. O portão sanfonado, a grade pantográfica (`portao_sanfonado`)
- **Onde:** os acessos do metrô (a passagem do patamar de baixo e o alto da escada), as fachadas das lojas de rua (a farmácia, a lanchonete,
  o comércio do térreo dos edifícios), a portaria dos edifícios, o banco.
- **Tipo:** bloco (as Ruínas).
- **O que é:** a grade que se dobra como sanfona: as barras chatas de 1 px cruzadas em X, os montantes a cada 4 px, o trilho de cima e o de
  baixo; 3 blocos de largura por 2 ou 3 de alto (o bloco com a PARTE, como a porta do cofre); a tinta cinza, verde ou preta com a ferrugem;
  o CADEADO e a corrente no montante do fecho.
- **Variações:** fechado com o cadeado (o X denso de ponta a ponta: fecha a passagem); meio aberto (recolhido de um lado, mais denso, e o
  vão); aberto (o feixe recolhido no canto, de 2 a 4 px); ARROMBADO (as barras do meio dobradas para fora, a 22,5°); caído (deitado no chão
  ou nos degraus); o cadeado cortado (a corrente pendurada).
- **Raridade:** ocasional: 30 a 40% dos acessos do metrô (fechado 25%, meio 25%, aberto 35%, arrombado 15%), nunca fechando o único acesso
  de uma estação; 10 a 20% das lojas de rua (no lugar da porta de aço de enrolar); 20% das farmácias.
- **Por quê:** dá ao acesso do metrô a noite em que ele fechou: uns trancados, uns forçados. Na rua, é a porta de loja que se vê através, e
  muda a cara das fachadas que hoje só têm a porta de aço.
- **Por que não existe:** há a `porta_de_aco` (a de enrolar: inventário 2.2), a `porta_de_aco_amassada` (2.7) e a grade enferrujada (o
  bloco, 2.1); nada trancado com cadeado; o acesso do metrô só tem a grade em cima das paredes da escada aberta ([[11-o-metro]]).
- **Depende de:** as Ruínas (o bloco novo com a parte e o estado; a peça na passagem do acesso pelo `PlanoDoMetro`, com a regra da única
  entrada; a Peca nova na fachada da loja pelo Estabelecimentos e o Construcao); a colisão (o fechado fecha, os outros deixam passar).

#### 30. O abrigo na plataforma (`cena_abrigo_no_metro`)
- **Onde:** uma estação por metrópole com metrô, no máximo: a ponta de uma plataforma (encostado na parede do fim) ou o mezanino (entre as
  catracas e a bilheteria).
- **Tipo:** cena.
- **O que é:** a estação que virou abrigo: 6 a 12 colchões (a arte do `colchao_no_chao`, aprovado) em fileiras ao longo da parede, os catres
  das Ruínas, as caixas de papelão e as caixas militares empilhadas, os galões, as latas de conserva e as garrafas (itens 1 a 3) em montes,
  a mesa dobrável, o varal entre dois pilares, as LONAS do acampamento como divisórias penduradas entre os pilares, as cadeiras de
  plástico, o lixo acumulado nos cantos (item 9). Nada aceso, nenhum corpo, nenhum nome: só o lugar.
- **Variações:** na ponta da plataforma; no mezanino; arrumado (as fileiras alinhadas: a última noite); revirado às pressas (os colchões
  tortos, as caixas tombadas, o lixo espalhado); com o vagão parado na estação ao lado, as portas abertas.
- **Raridade:** raríssima: em 20% das metrópoles com metrô, uma estação só (a de menor dado: o teto por cidade das cenas raríssimas, B5);
  λ ~0,05 por caminhada de 10 km, bem abaixo do teto (0,5).
- **Por quê:** num mundo depois de um holocausto nuclear, o metrô é o primeiro lugar para onde se corre. A cena se ancora na lore sem
  contar nada novo, e é o achado raro que faz o jogador descer em toda estação.
- **Por que não existe:** a única cena rara de hoje é a sala saqueada (inventário 1.4); o 5.5 tem "o abrigo (na igreja e na escola)" e "o
  acampamento dentro da casa" (B5), nunca feitos e fora do metrô; o metrô não tem decoração (6.1).
- **Depende de:** o item 23; o `colchao_no_chao` (5.4); os empréstimos das Ruínas (o catre, a caixa militar, os galões, o varal, a lona, a
  mesa dobrável); a regra das cenas do B5 (o sal das cenas, o teto por cidade, no máximo uma por prédio).

### E. As calçadas

#### 31. A tampa do bueiro, a grelha da sarjeta e a tampa da caixa da calçada (`tampa_de_bueiro`)
- **Onde:** as ruas e as avenidas da vila e da metrópole (as tampas no meio das faixas, as grelhas na sarjeta antes das esquinas), as
  calçadas (as caixas de inspeção).
- **Tipo:** bloco (as Ruínas).
- **O que é:** (a) a TAMPA DE FERRO no asfalto: o disco de 12 px no topo do bloco de asfalto do bioma (como a `faixa_de_pedestre`: o asfalto
  desenhado, com a laje), o ferro fundido em anéis e grade de quadradinhos, o aro de 1 px e o remendo mais escuro em volta; sem letra. (b)
  A GRELHA DA SARJETA: as barras de ferro de 6 × 12 px na coluna da pista junto do meio-fio, os vãos escuros. (c) A TAMPA DE CONCRETO da
  calçada (a caixa de inspeção do telefone e da luz): o quadrado de 8 × 8 com a borda de ferro, rachado.
- **Variações:** a tampa inteira, rachada, afundada (2 px abaixo, o anel rachado), deslocada (meio para fora, a borda escura do poço),
  SUMIDA (o poço de verdade de 1 a 2 blocos com o anel de concreto, o degrau de ferro e o lixo no fundo: raso, sem perigo); a grelha
  inteira, entupida (a sacola e o papel por cima), sem uma barra, sumida (a caixa de 1 bloco com o lixo); a tampa da calçada inteira,
  rachada, aberta e vazia (levaram os cabos).
- **Raridade:** comum (dá textura ao chão de toda rua), mas sorteada: a tampa 1 a cada 40 a 80 blocos de rua; a grelha em 50% dos
  cruzamentos (2 a 4); a caixa da calçada 1 a cada 30 a 60 blocos; a sumida em 5% das tampas, nunca em cima do metrô nem do afundamento.
- **Por quê:** o asfalto liso sem nada é o que mais denuncia o jogo; a tampa de ferro e a grelha são o detalhe que todo mundo vê na rua sem
  perceber. A caixa da calçada aberta e vazia lembra o cobre levado.
- **Por que não existe:** "não existe nenhum bloco nem desenho de ... bueiro e tampa de esgoto" (inventário 6.6); o asfalto tem só as
  variantes de hoje (2.1) e a faixa de pedestre (2.3).
- **Depende de:** as Ruínas (os blocos novos de asfalto e de calçada em todos os pisos dos biomas, com a laje, no molde da
  `faixa_de_pedestre`; a Sinalizacao: o plano pela semente da rua; a Estrada: o poço raso, longe das linhas do metrô e das reservas); os
  carros desviam do poço pelas reservas. O `hidrante_de_coluna` da equipe emergência entra na mesma calçada, com a reserva.

#### 32. O pilarete de aço e o frade de concreto (`pilarete`)
- **Onde:** as calçadas da metrópole (as esquinas das avenidas, a frente dos quarteirões inteiros: o shopping, o hospital, as torres, o
  banco), a praça da vila, os acessos do metrô (em volta da abertura da escada), a entrada dos estacionamentos, o portão da escola.
- **Tipo:** bloco (as Ruínas).
- **O que é:** (a) o PILARETE: o poste baixo de aço de 3 × 14 × 3 px com o topo redondo, pintado em listras amarelas e pretas ou cinza com
  a faixa refletiva branca e vermelha de 2 px, a chapa da base com 4 parafusos; em fila de 3 a 8, a 1 ou 2 blocos um do outro. (b) O
  FRADE: o pilarete de concreto em tronco de cone (6 × 10 × 6), em meia esfera (8 × 6 × 8) ou em cilindro de topo redondo, com a faixa
  amarela desbotada, rachado e lascado. (c) A corrente do jogo deitada de um pilarete ao outro.
- **Variações:** inteiro; torto (batido); arrancado (a chapa com os 4 tocos de parafuso); caído; o frade rachado; o frade rolado (a meia
  esfera um bloco fora da fila); a fila com e sem a corrente; as listras e o cinza.
- **Raridade:** ocasional: a fila na frente de 30 a 50% dos quarteirões inteiros da metrópole; 15 a 25% das esquinas de avenida; 40% dos
  acessos do metrô; os frades em 30% das praças das vilas.
- **Por quê:** é o que separa a calçada do carro em toda cidade grande; a fila torta, com um arrancado, conta o carro que passou por cima.
  Dá às esquinas e às frentes dos prédios grandes um ritmo que hoje não têm.
- **Por que não existe:** nenhum bloco de pilarete (a palavra só aparece no [[08-cidades-e-estradas]] e no `Peca.java`, para dizer que o
  poste partido "parecia um pilarete"); a `barreira_de_concreto` (inventário 2.6) é a "new jersey" dos bloqueios.
- **Depende de:** as Ruínas (a Sinalizacao: a fila com a reserva; ou a Peca nova na frente do shopping, do hospital e da torre, pelo
  desenho); o Carros (o carro batido no pilarete; os carros desviam pelas reservas).

#### 33. A banca de jornal (`banca_de_jornal`)
- **Onde:** a praça da vila (na beira), os cantos da rotatória da metrópole (fora do lote do acesso do metrô), a praça seca das torres, a
  frente do parque, do hospital e da estação de trem.
- **Tipo:** estrutura (as Ruínas, com o de dentro da Decoração).
- **O que é:** a banca brasileira de chapa: a caixa de 3 × 2 blocos por 2,5 de alto, verde, azul ou cinza, os cantos do teto arredondados e
  o beiral; as PORTAS DE FOLE da frente que abrem para cima (o toldo) e as dos lados que abrem para fora como expositores; por dentro, os
  expositores de revistas (o `expositor_de_revistas` da equipe do aeroporto, com as revistas do item 6), o expositor dos jornais (as pilhas
  amarradas), a prateleira do baleiro (a arte do baleiro de hoje), o balcãozinho com a caixa, o banquinho, a geladeirinha. O letreiro do
  alto é uma faixa de cor lisa, sem palavra.
- **Variações:** fechada (as portas abaixadas, o cadeado, a ferrugem); aberta e revirada (os expositores vazios ou com poucas revistas
  desbotadas, e OS JORNAIS ESPALHADOS na calçada em leque de 3 a 5 blocos: a origem dos jornais da rua); tombada de lado; arrombada (uma
  porta arrancada no chão); desbotada; as 3 cores.
- **Raridade:** ocasional: 1 a 3 por metrópole (os cantos da rotatória em 40% das cidades e a praça seca); 35% das vilas (uma, na praça).
  Nunca duas à vista uma da outra.
- **Por quê:** é o lugar de onde vêm "os jornais jogados nas ruas" que o dono pediu: com a banca, o jornal no chão tem origem. E é uma
  silhueta que só existe na cidade brasileira.
- **Por que não existe:** "não existe nenhum bloco nem desenho de ... banca de jornal, quiosque" (inventário 6.6); a `banca_da_feira` (2.7)
  é a banca de caixotes das frutas.
- **Depende de:** as Ruínas (o desenho: a caixa de chapa com os blocos de hoje e 1 ou 2 novos, a porta de fole e o beiral; o lugar na praça
  da vila pelo `Arquiteto.praca` e nos cantos da rotatória pelo mobiliário dos cantos, que já foge do lote do acesso); a Decoração (o de
  dentro e os jornais e as revistas espalhados: item 6).

#### 34. A calçada de cada lote, o retalho da calçada brasileira (`calcada_de_cada_lote`)
- **Onde:** as calçadas das ruas da vila e da metrópole (lote a lote), a praça da vila, os cantos da rotatória, a praça seca das torres.
- **Tipo:** variante (da calçada).
- **O que é:** no Brasil cada dono calça o pedaço da frente do seu lote, e a calçada vira retalho. Na frente de cada lote, o bloco de cima
  da calçada (e a laje) sai num material sorteado pelo lote: (a) o CIMENTADO (a calçada de hoje); (b) o LADRILHO HIDRÁULICO (o de casa
  velha e de loja antiga: 4 desenhos, as quatro folhas, as bolinhas, os losangos, as listras, × 3 cores, o vermelho, o amarelo, o cinza;
  gasto liso na linha de quem passava); (c) a PEDRA PORTUGUESA (o mosaico preto e branco das ondas e o branco com os desenhos geométricos
  pretos), mais perto do centro e nas praças; (d) a LAJOTA vermelha de cerâmica; (e) o CACO (o mosaico de cacos de cerâmica vermelha,
  amarela e preta); (f) o CONCRETO com as juntas (o comércio novo); (g) a TERRA (o chão do bioma: o lote vazio, a casa pobre). O desgaste:
  as peças que faltam (os quadradinhos escuros da areia de baixo), as rachaduras, os remendos de cimento e o DEGRAU de meio bloco ou de
  2 px entre um lote e o outro.
- **Variações:** os 7 materiais; os 4 desenhos e as 3 cores do ladrilho; as ondas e o geométrico da pedra portuguesa; inteiro, com peças
  faltando, rachado, remendado; o degrau entre os lotes; a pedra portuguesa na praça da vila (30% das vilas) e nos cantos da rotatória
  (30% das cidades).
- **Raridade:** comum (é o chão), sorteada lote a lote: o cimentado 40%, o ladrilho 15%, a lajota 12%, o concreto com junta 10%, a terra 10%
  (mais na borda), a pedra portuguesa 8% (mais no centro), o caco 5%; cada cidade varia em volta disso.
- **Por quê:** muda o chão de toda rua sem pôr um objeto a mais: a lógica repete, a impressão não. O jogador lê a casa pela calçada (o
  ladrilho da casa velha, a terra do lote vazio), e nenhuma quadra fica igual à outra.
- **Por que não existe:** toda calçada é um material só (inventário 2.1: a calçada e a laje dela); não existe ladrilho, pedra portuguesa,
  lajota nem caco.
- **Depende de:** as Ruínas (os blocos novos de piso, cada um com a laje, e as texturas por código; a Estrada e o Leito sabendo o lote de
  cada trecho da calçada pela planta, a mesma leitura do PontosDeColeta; a sapata dos postes e das placas continua de concreto); o degrau
  só onde a rua deixa.

#### 35. O cartaz colado, o lambe-lambe (`cartaz_colado`)
- **Onde:** os muros (o MURO e os muros dos lotes), as fachadas cegas dos edifícios, os tapumes (item 36), os postes de luz das avenidas do
  centro, o vidro do lado do abrigo, as paredes das escadas dos acessos do metrô, a parede de fora dos galpões da cidade, os pilares do
  térreo do esqueleto.
- **Tipo:** bloco.
- **O que é:** o cartaz de papel colado: a camada de 0,25 px na face da parede (como o `quadro_na_parede`, sem colisão), de 10 × 14 px cada,
  em grupos de 3 a 8 sobrepostos em alturas e giros diferentes (0° e 22,5°); as imagens do item 22 (um desenho só) e as do cartaz de show
  (os campos de cor, a silhueta do violão, o microfone, as estrelas, as ondas de cor), sem letra nem rosto. No poste, o anel de papel em
  volta do cano de 4 px. O desgaste: RASGADO ATÉ A ALTURA DA MÃO (a parte de baixo arrancada, a de cima inteira), as camadas (2 ou 3 um
  sobre o outro com as beiras à vista), o desbotado do lado do sol, o enrugado da chuva ácida (só nas cidades da Floresta Morta e do Leito
  Seco), a mancha da cola.
- **Variações:** o grupo no muro (3 a 8); o solitário; rasgado até a altura da mão; as camadas; desbotado; enrugado; no poste (o anel); no
  tapume; no vidro do abrigo; na escada do metrô.
- **Raridade:** ocasional: 1 grupo a cada 40 a 80 blocos de muro e de fachada cega; 10 a 20% dos postes das avenidas do centro; 30 a 50%
  das escadas dos acessos do metrô.
- **Por quê:** é a pele da cidade, o muro de bairro coberto de cartaz em camadas. O rasgado até a altura da mão mostra gente sem mostrar
  gente.
- **Por que não existe:** nada colado nas paredes de fora: o `quadro_na_parede` é de dentro e só manchas de cor (inventário 1.2); os
  painéis de fachada são lisos (2.2); não existe outdoor (6.6).
- **Depende de:** a Decoração (o PA do lado de fora: pôr na face da fachada e do muro a partir da calçada, lendo o Volume) ou as Ruínas (a
  Peca nova no desenho do MURO e da fachada, pelo Construcao); a arte do item 22.

#### 36. A obra que parou (`cena_obra_parada`)
- **Onde:** as ruas da vila e da metrópole (a vala na calçada ou em meia faixa da pista), os esqueletos (o ESQUELETO, que hoje não tem
  móvel), os lotes vazios das zonas do meio da metrópole (o tapume).
- **Tipo:** cena.
- **O que é:** (a) A VALA: o corte de 1 bloco de largura, 1 a 2 de fundo e 4 a 10 de comprido, as paredes de terra, o monte de terra tirada
  e o de areia do bioma ao lado, as MANILHAS (os tubos de concreto de 14 px de diâmetro e 16 de comprido, ocos e escuros por dentro, com a
  bolsa numa ponta: 2 a 4 em fila, uma dentro da vala, uma rachada), os cones e os cavaletes (os das Ruínas, nos estados da equipe
  emergência). (b) O CANTEIRO DO ESQUELETO: a BETONEIRA (o tambor laranja de 14 px inclinado a 22,5° no chassi de duas rodas, a caixa do
  motor, o volante, a crosta de concreto seco na boca), o CARRINHO DE MÃO (a caçamba de aço de 10 × 8 px na roda única, os dois braços e
  os pés: virado de boca para baixo, ou com o CIMENTO QUE SECOU dentro), os sacos de cimento empedrados (o dos `miudos_dos_silos` da
  equipe da indústria: um desenho só) num pallet emprestado, a PILHA DE TIJOLOS soltos (10 × 8 × 6), as tábuas. (c) O TAPUME: os painéis
  de compensado de 2 blocos de alto (as tábuas bege-cinza com as juntas), com os cartazes colados (item 35).
- **Variações:** a vala na calçada com as manilhas; a vala na pista com os cones e os cavaletes; o canteiro do esqueleto; o tapume cercando
  um lote vazio; a betoneira de pé e tombada; o carrinho de mão virado, de pé, com o cimento seco, sem a roda; as manilhas inteiras e
  rachadas; a caçamba de entulho (o 5.5) na frente da obra.
- **Raridade:** rara a vala (1 a cada 3 a 6 km de rua, λ ≤ 0,4); ocasionais o canteiro (30% dos esqueletos) e o tapume (10% dos lotes
  vazios das zonas do meio).
- **Por quê:** a cidade parou no meio do trabalho: a vala aberta, o cimento que secou no carrinho. E o esqueleto, que é 10% dos prédios do
  centro e não tem nada, ganha uma razão de ser.
- **Por que não existe:** o cone e o cavalete só nos bloqueios policiais (inventário 2.6); o ESQUELETO e o MURO não têm ambiente (3.1); "não
  existe ... andaime, caçamba de entulho" (6.6); nenhuma ferramenta nem material de obra solto.
- **Depende de:** as Ruínas (a vala aberta pela Estrada ou pela Sinalizacao, rasa, longe do metrô; o tapume como bloco novo; os empréstimos);
  a Decoração (os móveis novos: a betoneira (D), o carrinho de mão (IGT), a pilha de tijolos, a manilha; o ambiente novo OBRA para o
  ESQUELETO, debaixo das lajes e ao ar).

#### 37. O orelhão (`orelhao`)
- **Onde:** as calçadas da metrópole e da vila (perto das esquinas, da praça, do ponto de ônibus, da frente do hospital e da escola), o
  mezanino do metrô (a fileira de 2 ou 3), a estação de trem.
- **Tipo:** bloco (as Ruínas).
- **O que é:** a concha de fibra em forma de ovo aberto na frente (14 × 16 × 12 px, a casca de 1 px com a borda arredondada em degraus), no
  alto do poste de 4 px a ~2 blocos; dentro, o APARELHO (a caixa de 6 × 9 × 3 com o gancho, o FONE pendurado no cabo espiral de 0,5 px, o
  teclado em quadradinhos sem número, a fenda do cartão); a concha na cor de antes (o laranja, o azul, o verde, o amarelo desbotados), sem
  logotipo nem letra; o poste com a chapa da base. Em fileira de 2 ou 3 (as conchas lado a lado ou de costas).
- **Variações:** inteiro; o fone pendurado pelo fio (parado, a 22,5°); sem o fone (o cabo partido); sem o aparelho (só a concha e os
  parafusos); a concha rachada, furada, faltando um pedaço; o poste torto; caído (a concha no chão, o poste deitado pelas juntas do poste);
  a fileira de 2 e de 3; as 4 cores.
- **Raridade:** ocasional: 1 a cada 200 a 400 blocos de calçada da metrópole; 1 a 3 por vila (a praça e a cruz principal); 40% dos
  mezaninos do metrô (a fileira); 50% das frentes do hospital e da estação de trem.
- **Por quê:** talvez o objeto de calçada mais brasileiro que existe; a concha colorida se lê de longe, e o fone pendurado pelo fio é o
  chamado que ninguém atendeu, sem palavra.
- **Por que não existe:** proposto antes e nunca feito: o 5.5 (a lista B3 do estudo da parte 2) e a pergunta 15 ao dono, deixada "fora
  desta atualização" no plano da variação (inventário 6.6: "só a pergunta 15"). Aqui entram o desenho, os estados e os lugares, o metrô
  também.
- **Depende de:** as Ruínas (a Sinalizacao: a peça nova com a reserva e as juntas do poste: o toco, o caído arrancado); a resposta do dono à
  pergunta 15 (de quem é o lugar da rua: o C1 do estudo da parte 2); o metrô pelo item 23 ou pelo `PlanoDoMetro`.

### F. As praças

#### 38. O coreto da praça (`coreto`)
- **Onde:** o centro da praça da vila (no lugar do monumento de pilar), o cruzamento dos caminhos do parque da metrópole.
- **Tipo:** estrutura (as Ruínas).
- **O que é:** o coreto de cidade do interior: a plataforma octogonal de 7 × 7 blocos (os cantos cortados) erguida 1 bloco sobre a base de
  tijolo ou de pedra, com os degraus de um ou dois lados; as 8 colunas finas de ferro (o cano do POSTE, pintado); o guarda-corpo de ferro
  entre elas (a grade enferrujada, ou uma grade nova de balaústres); o telhado em pirâmide de telha (as escadas de telha nas águas) ou de
  chapa, com o forro de tábuas e o pináculo (o vergalhão); o piso de ladrilho hidráulico ou de pedra portuguesa (item 34); por dentro, o
  banco corrido e, às vezes, as ESTANTES DE PARTITURA da banda (o pé fino de 2 × 12 × 6 px com a bandeja vazia, de pé ou tombado).
- **Variações:** inteiro (a telha com falhas); sem o telhado (só as colunas e a grade, o telhado caído dentro em telha e entulho); o telhado
  meio desabado (uma metade no piso); faltando 2 ou 3 colunas (o telhado baixando de um lado); a grade arrancada; a escada quebrada; as
  estantes de pé e tombadas; o de telha e o de chapa.
- **Raridade:** ocasional: 35% das vilas; 20% dos parques. Nunca na rotatória (ela tem o monumento dela).
- **Por quê:** a praça da vila hoje é um quadrado de calçada com um pilar; o coreto é o centro da cidade pequena brasileira e se vê de longe.
  Combina com a vocação "da igreja" do kit da vila aprovado (a praça da matriz).
- **Por que não existe:** a praça da vila (`Arquiteto.praca`: a base 3 × 3 com o pilar de 2 a 4, os bancos de escada, os canteiros com
  tronco, os postes) e o parque (a fonte com a estátua) não têm coreto (inventário 2.15).
- **Depende de:** as Ruínas (o `Arquiteto.praca` e o desenho do PARQUE: o coreto como a outra forma do centro; os blocos de hoje e talvez um
  novo, o guarda-corpo de balaústres); a Decoração (as estantes e o banco, na receita da praça); o kit da vila (5.4).

#### 39. A pista de skate do parque e o skate largado (`pista_de_skate`)
- **Onde:** o parque da metrópole (num canto, fora dos caminhos); o skate solto: a pista, o parque, a praça, a calçada, a frente da escola;
  dentro, o quarto (encostado na parede).
- **Tipo:** estrutura (as Ruínas) e o skate (objeto pequeno da Decoração).
- **O que é:** a pista de concreto de 10 × 14 blocos: o QUARTER (a rampa curva de 3 blocos de largura e 2 de alto: um bloco novo com a face
  curva em degraus de 4 px e o COPING de aço de 1 px na beira de cima), o FUNBOX (a caixa de laje com as rampas dos lados), o CORRIMÃO de
  manobra (o tubo de 1 px em dois pés), o caixote de concreto com a quina de aço, o alambrado em volta. E o SKATE: o shape de 3 × 0,5 ×
  10 px (o compensado com a lixa preta em cima e o fundo em listras e campos de cor, sem marca), as pontas levantadas a 22,5°, os dois
  trucks de alumínio e as 4 rodinhas brancas ou amarelas; mais os PATINS de quatro rodas e o capacete fosco, raros.
- **Variações:** a pista inteira e rachada; o coping enferrujado; a rampa quebrada (um pedaço no entulho); o corrimão torto e arrancado; a
  areia acumulada no pé das curvas (item 9); o chão do bioma tomando as juntas; o skate de rodas no chão, de cabeça para baixo, de lado na
  parede, partido ao meio, sem as rodas; os patins; o capacete.
- **Raridade:** ocasional: a pista em 25 a 35% dos parques; o skate na pista (1 a 3); raro solto na rua (1 a cada 1 a 2 km de calçada) e em
  5% dos quartos.
- **Por quê:** é mobilidade como o patinete e a bicicleta; o skate de cabeça para baixo é uma silhueta que se reconhece, e a pista dá ao
  parque um canto que não é banco nem árvore.
- **Por que não existe:** nenhum skate nem pista (nada nos mods); o parque é os caminhos, as árvores, os bancos, a fonte, os postes e a grade
  (inventário 2.15); o 5.5 tem só o parquinho e o aparelho de ginástica.
- **Depende de:** as Ruínas (o desenho do PARQUE: a área da pista com as peças novas, a rampa curva, o coping e o corrimão, e as de hoje:
  concreto, laje, escada de concreto, alambrado); a Decoração (o skate, os patins e o capacete como miúdos, P e SC; no quarto, pelo ONDE).

#### 40. O parquinho quebrado (`parquinho_quebrado`)
- **Onde:** a praça e o parque (o parquinho de hoje).
- **Tipo:** variante (do `balanco`, do `escorregador` e da `gangorra`).
- **O que é:** os três brinquedos ganham o QUEBRADO, com 2 a 4 formas cada: o BALANÇO com o assento pendurado por uma corrente só (o assento
  torto a 45°), com o assento no chão e as correntes enroladas, sem as correntes (só a trave), com a trave torta (uma perna dobrada, a trave
  a 22,5°); o ESCORREGADOR com a rampa solta deitada ao lado da escada, com a rampa furada de ferrugem, sem a escada (caída no chão),
  tombado de lado; a GANGORRA partida (uma metade no chão, a outra ainda no eixo), sem um assento, caída do eixo. E o trio sai variado: de
  1 a 3 peças, em disposições sorteadas no 5 × 5 (o pente fino do B6).
- **Variações:** o balanço por uma corrente, no chão, sem correntes, de trave torta; o escorregador de rampa solta, furado, sem escada,
  tombado; a gangorra partida, sem assento, fora do eixo; o trio de 1, 2 ou 3 peças em disposições sorteadas; o trepa-trepa e o gira-gira
  do 5.5 no mesmo sorteio, se entrarem.
- **Raridade:** comum dentro do parquinho, sem cara de padrão: cada peça quebrada em 30 a 50% (pela posição e pelo estado da praça), nunca as
  três do mesmo jeito; o trio completo em 50% dos parquinhos.
- **Por quê:** é a variação que cria decoração nova pedida pelo dono, no lugar que mais se repete hoje (o trio sempre igual). O balanço
  pendurado por uma corrente é uma das imagens mais fortes de abandono, e não pede objeto novo.
- **Por que não existe:** o balanço, o escorregador e a gangorra são IG (inteiro e gasto), "sempre os três juntos, num 5 × 5" (inventário
  1.2); o B6 do estudo da parte 2 aponta a repetição; nenhum dos três tomba nem quebra.
- **Depende de:** a Decoração (os modelos novos dos estados no `lab/gera_decoracao.py`; o estado quebrado com as formas pela posição; a
  receita da praça sorteando as peças e a disposição).

## Os contatos com as outras equipes (para o juiz)
- **A emergência** já propôs o `hidrante_de_coluna` (o hidrante da calçada), o `abrigo_de_mangueira` (a caixa da mangueira na parede), a
  `mangueira_estendida` e os `estados_do_cone_e_do_cavalete`: esta lista não os repete. Entram no metrô pelo item 23 e na calçada com as
  peças dos itens 31 e 32; os cones e os cavaletes da obra (item 36) usam os estados dela.
- **O aeroporto** já propôs o `assento_de_embarque` (com o perfurado de aço), o `monitor_de_voo` (o pendurado), a `placa_de_pictograma`, o
  `expositor_de_revistas`, a `caixa_de_isopor` e o `carrinho_de_bebe`: o metrô os empresta (item 23), a banca usa o expositor (item 33), o
  ambulante usa o isopor (item 18); o carrinho de bebê ficou fora daqui.
- **A indústria** já propôs o saco de cimento empedrado (`miudos_dos_silos`): a obra (item 36) usa o dela.
- **A saúde** já propôs o `cartaz_de_saude` (só figura): pode ser o mesmo bloco do cartaz e do painel (itens 22 e 35), com outro jogo de
  imagens.
- **A polícia** tem a moto da polícia: não entra aqui.

## O que ficou de fora, e por quê
- **O banco de aço perfurado do metrô, o hidrante e a caixa da mangueira:** são de outras equipes (acima).
- **O monitor pendurado na plataforma:** é o `monitor_de_voo` do aeroporto, emprestado.
- **A escada rolante inclinada do metrô:** já existe a `escada_rolante` da decoração (um desenho por objeto); a de segmentos pede uma
  estrutura grande, para quando o metrô ganhar a decoração.
- **A academia ao ar livre, o trepa-trepa e o gira-gira:** estão no 5.5; o item 40 deixa o sorteio pronto para eles.
- **O carrinho de feira, a caixa de correio, o parquímetro, o relógio-termômetro de rua e a faixa de ônibus pintada:** valem menos que os
  40 escolhidos; ficam para a auditoria, se faltar ideia.
- **A estação-tubo no canteiro da avenida:** o canteiro tem 3 blocos ([[08-cidades-e-estradas]], "A avenida"): não cabe.
- **O tênis pendurado no fio:** os fios só existem nas rodovias ([[18-a-energia]]), não nas ruas.
- **A bicicletaria (uma cara nova de loja):** boa, mas é um ambiente inteiro; fica para uma rodada de lojas.

Vizinhos: o inventário (`inventario.md`, nesta pasta) · [[../../01-capitulo-1-ambientacao]] · [[14-a-decoracao]] · [[17-o-lixo-e-o-aterro]] ·
[[11-o-metro]] · [[08-cidades-e-estradas]] · [[09-os-carros]]   Origem: [[nada-com-cara-de-padrao]] · [[agua-nao-gerada]] ·
[[sem-fogo-nem-lava]] · [[sem-mobs-comuns]] · [[veiculos-do-dono]] · [[props-junto-dos-veiculos]]
