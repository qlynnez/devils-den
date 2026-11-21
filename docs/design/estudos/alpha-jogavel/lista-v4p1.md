# A lista da V4, pacote 1: a caça

atualizado: 20/11/2026
cobre: a 1ª tarefa do pacote 1 da frente V4 (a caça da criatura da Alpha jogável): cada sentido, meta, degrau, fraqueza e temperamento, com onde mora, o número de partida e o que o teste confere (o mínimo e o teto); o pacote 2 (o abrigo) tem a lista dele

> O que está aqui é **PROPOSTA do agente** (os números, os nomes), salvo as palavras do dono: "não pode ser facilmente eliminada [...] só
> deixá-la meio atordoada ali por algum tempo, mas depois, logo em seguida, ela volta a te perseguir. A fraqueza dela vai ser o fogo, calor e
> a luz do sol" (`docs/design/03-alpha-jogavel.md:39-42`). O pedido é o `pedidos/V4.md` (o pacote 1); a arquitetura, o `plano.md` 2.1; os
> números de partida vêm da tabela "Os números PROPOSTOS" do plano e da `pesquisa-terror.md` §6. A V5 (o pacote 2, a calibração) os ajusta
> pelo medido; cada número é uma constante com nome, trocável numa linha.

## 1. As regras que valem para todas

- **A criatura só sabe o que percebe.** Na caça ela segue o jogador de verdade só enquanto o percebe; sem perceber, vai ao último ponto
  conhecido (o que viu, o que ouviu, a região que o diretor apontou) e procura em volta. Nunca o bloco do jogador sem sentido nenhum.
- **A caçada não para** (a lore, a Q11): só o atordoamento (ela volta), o amanhecer (o diretor) ou o sol a tiram da caça.
- **Ela nunca apaga nada** (a tocha, a fogueira): a luz e o fogo são do jogador.
- **Os sais** da faixa da V4, pacote 1: `0xA1FA_0400L` a `0xA1FA_047FL` (o `SaisTest`); toda semente em `long`.
- **Os temperamentos** vêm do gene da V2 (`Genoma.temperamento()`, desde o merge do `alpha-v2p1` em 20/11/2026); com a Q26 desligada, o
  jeito COMUM.
- **Nenhuma geração muda:** nenhuma digital.

## 2. A percepção

| id | o quê | onde | o número de partida | o que o teste confere |
|---|---|---|---|---|
| P-01 | a luz nos olhos do jogador | `percepcao/Percepcao` | a do jogo para os monstros (`getMaxLocalRawBrightness`: o maior entre a luz de bloco e a do céu menos o escurecer); ≤ 3 escuro, 4 a 7 penumbra, ≥ 8 claro. A céu aberto à meia-noite dá 4 (a penumbra); debaixo de um teto, ≤ 3 | JUnit: cada faixa |
| P-02 | o alcance da visão | `Percepcao.alcance` | escuro 8 (agachado 4); penumbra de 16 (luz 4) a 24 (luz 7), agachado × 0,75; claro de 48 (luz 8) a 64 (luz 15); sempre a ≤ 3; a linha de visão (o vidro deixa ver); sem cone (ela não precisa estar virada) | JUnit: os 4 casos e as bordas (3/4, 7/8); GameTest P-G1 |
| P-03 | a luz na mão | `Percepcao.luzNaMao` | a mão principal ou a secundária com um item cujo bloco emite ≥ 8 (a tocha 14, a lanterna 15, a tocha das almas 10); dá o alcance de 48 (emissão 8) a 64 (15) | JUnit: a conta; GameTest P-G1 |
| P-04 | a escuta | `percepcao/OuvidoDaCriatura` (um `GameEventListener` nosso, a regra das vibrações do jogo, SEM a partícula do sculk) | o raio pelo evento: andar 12, correr 24, agachado 0 (a regra do jogo), pousar 12, pôr e quebrar bloco 16, abrir e fechar contêiner de metal 16, de madeira ou tecido 7, de outro material 10, a porta e o alçapão de metal 16 e de madeira 8, comer e beber 6, a luta (o dano) 24, o tiro 16, a flecha que cai 12, o nado 12, a explosão 48; a lã tapa (a regra do jogo) | JUnit: a tabela (`RaiosDaEscuta`); GameTest P-G2 |
| P-05 | o material do contêiner | `RaiosDaEscuta.material` | o `MateriaisDaMobilia` da S0 quando existir; até lá, o tipo de som do bloco (o METAL, a CORRENTE, a LANTERNA, a BIGORNA, o COBRE, o NETHERITE = metal; a MADEIRA, o BAMBU, a LÃ = madeira ou tecido) | JUnit: o tipo de som de cada material |
| P-06 | o que ela faz ao ouvir | `goals/caca/Caca` | o ponto ouvido vira a pista; sem o alvo à vista, ela vai até lá (a PROCURA) | GameTest P-G2 |
| P-07 | quem está na graça (21/11/2026, o integrador, com o conserto da graça da V5-p1) | `Caca.acharQuemVe`, `aoVoltar`, `alvoParaAVolta` | o jogador pego nesta noite (o `DiretorDaNoite.emGraca`) não é escolhido como alvo novo até o amanhecer: em grupo, a caçadora de outro jogador não o caça de novo; nem na volta de um atordoado ou de um enterrar, nem o alvo de agora nem o último visto (21/11/2026, a reverificação, N11 e N24) | GameTests P-G3 e P-G5 |

## 3. As metas

| id | o quê | onde | o número de partida | o que o teste confere |
|---|---|---|---|---|
| M-01 | caçar | `goals/caca/MetaDaCaca` | o alcance 48 (o seguir da V0); vê → segue o jogador; não vê → o último ponto conhecido | GameTest P-G1, M-G1 |
| M-02 | perder o jogador | `Caca` | 6 a 12 s sem perceber (pela semente) E a ≥ 20 a 32 blocos (pela semente) → a PROCURA | JUnit: as faixas em 10.000 sementes |
| M-03 | a busca pelo som | `goals/caca/MetaDaBusca` | vai à pista (o som, o visto, a região do diretor) e procura em volta: pontos a 4 a 10 blocos, de 3 a 6 s cada; não para (só achar, atordoar ou amanhecer) | GameTest P-G2 |
| M-04 | rondar fora da vista (a ESPREITA) | `goals/caca/MetaDeRondar` | pontos a 8 a 16 blocos, fora da vista de todo jogador (desde 21/11/2026, fora da TELA: o cone de 80° da V5, `Visao.naTela`; GameTest P-G4), de preferência no escuro (luz de bloco ≤ 7); as poses de espera de 3 a 8 s; vê alguém a ≤ 6 blocos → caça | o compilador; a rodada |
| M-05 | o bote | `goals/caca/MetaDaInvestida` | de 3 a 7 blocos com a linha do golpe (desde 21/11/2026, a de COLISÃO: a parede, a porta fechada, o vidro e o painel a cortam); o AVISO de 12 a 20 tiques (0,6 a 1,0 s: parada, de frente, o evento 102), depois o BOTE a 7,0 a 7,5 blocos/s por 20 a 30 tiques (1 a 1,5 s; o evento 100) ou até encostar; o golpe no contato; 10 a 20 tiques para se recompor. **A fogueira acesa** (21/11/2026, a revisão independente): com o alvo no raio dela (4 a 6 blocos, o do caminho) ou com a reta até ele passando pelo raio, nada de aviso nem de bote (nem com a presença estourada, nem o do flanco): ela espera na borda; o bote para no tique em que o próximo passo entraria no raio; o flanco escolhe pontos fora dele; de dentro do raio, nenhum golpe | GameTest M-G2 (o aviso antes do bote); M-G5 (a fogueira, os raios 4, 5 e 6) |
| M-06 | o facho | `MetaDaInvestida` | a luz na mão (P-03) afasta só no cone de ±35° do olhar e a ≤ 8 blocos, com a linha de visão: recua de 20 a 40 tiques (1 a 2 s) para ≥ 6 blocos, a marca RECUANDO, o evento 104; 3 a 5 s até poder recuar de novo | GameTest M-G1 |
| M-07 | o flanco | `MetaDaInvestida` | depois do recuo, ou chegando a quem a encara com a luz a ≤ 12: circula a 4 a 6 blocos para as costas; "nas costas" = ≥ 100° do olhar dele; então o aviso e o bote | GameTest M-G1: o jogador parado encarando com a tocha é flanqueado em ≤ 15 s |
| M-08 | a presença | `Caca` | o tempo à vista dele (o "viu" da V0) a < 12 blocos, sem estar recuando: de 20 a 40 s (pela semente) → o aviso e o bote mesmo no facho; zera no bote e no atordoado. Não há "recolher" por presença | JUnit: a faixa; a rodada |
| M-09 | o golpe | `CriaturaDoVirus.doHurtTarget` | de 3 a 6 por criatura (pela semente; o modificador sobre o dano 4 da V0), 1 a cada 20 a 30 tiques, o alcance 2,2 blocos de centro a centro **com a linha do golpe** (21/11/2026, a revisão independente: nenhum bloco com colisão do olho dela ao olho ou ao meio do corpo dele; nada através da parede de 1 bloco, da porta fechada nem do vidro; colada na parede sem a linha, ela segue o caminho em vez de parar); a armadura conta (o tipo de dano da V0); **a armadura gasta × 3** (Q25, trocável numa linha) | GameTest M-G3: com e sem a armadura de ferro; M-G6 e M-G7 (a parede, o vidro e a passagem) |
| M-10 | o escudo | `CriaturaDoVirus.canDisableShield` | no bote, verdadeiro: o golpe que bate no escudo o desarma (o `Player.disableShield(true)`: 100 tiques) | GameTest M-G2 |
| M-11 | a velocidade | `Caca.velocidade*` | a caça de 5,0 a 5,8 blocos/s (pela velocidade do genoma; s = √(b/43,2), de 0,340 a 0,366); na luz de bloco ≥ 8 nos pés dela, −30 a −50% (pela semente); a busca de 3,5 a 4,0; rondar de 2,5 a 3,0; o bote de 7,0 a 7,5 | JUnit: as contas; GameTest M-G4 (a caça medida em tiques, dentro da faixa ± 15%) |
| M-12 | a escalada | `CriaturaDoVirus.onClimbable` | quando o gene escala (a V2) e ela bate na parede: a marca ESCALANDO; a física do jogo dá ~2,35 blocos/s ((0,2 − 0,08) × 0,98 × 20) | o compilador (o gene é falso até a V2; o pilar é GameTest do pacote 2) |

## 4. O atordoado, as fraquezas e a volta mudada

| id | o quê | onde | o número de partida | o que o teste confere |
|---|---|---|---|---|
| A-01 | o dano acumulado | `MaquinaDaCriatura`, `CriaturaDoVirus.actuallyHurt` | a barra (40) no piso com < 40 de dano nos últimos 100 tiques: atordoada de 80 a 160 tiques (4 a 8 s), o levantar de 20 (a V0) | GameTest A-G1 |
| A-02 | o dano grande | idem | ≥ 40 de dano em ≤ 100 tiques, ou explosão: cai (40 a 60 tiques), se enterra (40), some, sai da terra (49, invulnerável) perto do alvo, fora da vista dele (desde 21/11/2026, fora da TELA: o cone de 80°, `CriaturaDoVirus.pesNaTela`; GameTest P-G4), a 12 a 24 blocos; tudo em 15 a 30 s | GameTest A-G2 |
| A-03 | o fogo e o calor | idem | qualquer dano `IS_FIRE` (o fogo, o queimar, a lava, o magma, a bola de fogo), sem esperar a barra: o grito (101), foge de 30 a 60 tiques, se enterra (40), some de 45 a 120 s × 0,75^n (n = os atordoados pelo fogo antes, na mesma noite), mínimo 20 s; o fogo apaga no enterrar; a marca QUEIMADA | GameTest A-G3 |
| A-04 | a imunidade | `Caca`, `CriaturaDoVirus.hurt` | de 8 a 15 s desde a volta, pela mesma classe (DANO: o acumulado e o grande; FOGO): o golpe "sem efeito" (sem dano, sem o tranco vermelho, sem recuo; o evento 105 para o baque surdo, no máximo 1 a cada 10 tiques) | GameTest A-G3, A-G4 |
| A-05 | o levantar | a V0 (`LEVANTANDO`, 20 tiques, o evento 103) | depois do A-01; no A-02 e no A-03 o sair da terra faz esse papel | GameTest A-G1 |
| A-06 | a volta mudada | `Caca.marcarOAtordoar` e `Caca.registrarVolta` (as regras da V2) | no começo do atordoado, o `Marcas.aoAtordoar` (o fogo: a crosta e a queima; o grande: o toco novo); na volta, o `Marcas.aoLevantar` (+1 volta, o toco vira broto, o broto cresce); a marca QUEIMADA no fogo | GameTest A-G1 a A-G3 (as voltas, as queimas, a crosta, os grandes) |
| A-07 | retoma o último alvo | `Caca` | na volta, o último alvo (vivo, no mesmo mundo, a ≤ 64 blocos e fora da graça) → a CACA; senão a PROCURA no último ponto; quem está na graça não volta a ser alvo, nem o de agora nem o último (⚑ 21/11/2026, a reverificação, o N24) | GameTest A-G1, A-G2; `aGracaValeNaVolta` |
| A-08 | o sol | `Caca` | em qualquer mundo com o dia: o relógio fora da faixa da noite (a `JanelaDaNoite` da V5, só lida) e o céu à vista → o grito e o ENTERRAR (sai do mundo); os GameTests com criatura ao ar livre põem a noite | GameTest A-G5 (`oSolEnterraQuemEstaAoArLivre`, o lote `v4_sol`, desde 21/11/2026): ao meio-dia, a de fora grita, se enterra e sai do mundo; a coberta fica |

## 5. Os temperamentos (o comportamento; o gene é da V2, o som é da V6)

| id | o quê | o número de partida | o que o teste confere |
|---|---|---|---|
| T-01 | a que espreita | 25% (o peso da V2); vista a > 6 blocos, recua para fora da vista e volta por outro lado; o bote só fora da vista | JUnit: a fatia de 5 a 35% em 10.000 sementes, pelo gene da V2 |
| T-02 | a corredora | 24%; a caça a 5,8; perde em 6 s; dois botes seguidos | idem |
| T-03 | a paciente | 22%; a caça a 5,0; segue a 10 a 14 blocos enquanto vista; perdido o jogador, espera parada no escuro antes de procurar | idem |
| T-04 | a barulhenta | 21%; o grito (101) ao achar o alvo a > 16 blocos e a cada 15 a 25 s caçando | idem |
| T-05 | a silenciosa | 8% (de 5 a 10%; o gene da V2); `silenciosa()` verdadeiro para a V6 (sem som até < 8 blocos); nunca na N1 e N2 (o filtro é da V5) | idem |

## 6. Os GameTests (na `GameTestsV4`, cada um num lote próprio)

| id | o teste | o critério |
|---|---|---|
| A-G1 | atordoa pelo dano acumulado e volta mudada | a barra no piso com dano espaçado: ATORDOADA de 80 a 160 tiques, LEVANTANDO, a CACA de volta com o mesmo alvo e a vida cheia; `voltas` e `acumulados` + 1 |
| A-G2 | o dano grande se enterra e volta | a pancada de 60: ATORDOADA, ENTERRANDO, SUMIDA (invisível, invulnerável), sai da terra a 12 a 24 blocos do alvo e caça; `grandes` + 1; o tempo total de 300 a 600 tiques (lido da máquina, encurtado no teste) |
| A-G3 | o fogo atordoa mais e repete menos | o fogo: FUGINDO, ENTERRANDO, SUMIDA com ≥ 900 tiques; a 2ª vez na mesma noite, × 0,75; o mínimo 400; QUEIMADA; o fogo na imunidade é "sem efeito" |
| A-G4 | o golpe sem efeito | na imunidade do DANO, a espada não fere (o `hurt` falso, a vida igual); o fogo fere (outra classe) |
| M-G1 | recua do facho e flanqueia | o jogador parado, de frente para ela, com a tocha na mão: ela recua (a marca RECUANDO) e, em ≤ 300 tiques, fica nas costas dele (≥ 100° do olhar) ou o acerta |
| M-G2 | o bote desarma o escudo | o jogador com o escudo erguido, de frente: o aviso (o evento 102) antes do bote; o golpe do bote no escudo põe o escudo 100 tiques fora; o 1º bote desarma, e cada tique do bote vai no alvo e na velocidade do bote mesmo com a sonda do abrigo (o `createPath`) a cada tique; o jogador parado nunca é lido como quem foge (desde o 11º expresso, 20/11/2026) |
| M-G3 | o golpe com e sem a armadura de ferro | sem armadura, o golpe tira de 3 a 6 (no Normal); com a de ferro, menos; cada peça gasta 3 × o que o golpe do jogo gastaria |
| M-G4 | a velocidade da caça | em linha reta, no chão de pedra, de 4,3 a 6,7 blocos/s (a faixa de 5,0 a 5,8 ± 15%), medida em tiques do jogo |
| P-G1 | agachado no escuro a 10 blocos atrás dela não é achado; com a tocha na mão, é | a sala fechada (luz 0): 60 tiques sem alvo; com a tocha na mão, o alvo em ≤ 20 tiques |
| P-G2 | o armário de metal a 14 blocos a atrai; a gaveta de madeira não | o abrir de contêiner sobre o bloco de metal a 14: a pista no ponto e a PROCURA; sobre a madeira a 14: nada |
| P-G3 | na graça, ninguém o escolhe (21/11/2026) | o jogador P pego nesta noite e uma criatura rondando a 5 blocos dele, que o vê; o jogador Q, fora da graça, a 40 blocos, com outra a 5 (o controle); as duas paradas no lugar: em 60 tiques, a de P nunca o escolhe nem caça; a de Q o escolhe (`naGracaNinguemOEscolheComoAlvo`, o lote `v4_graca`) |
| P-G5 | a graça na volta (21/11/2026, a reverificação, N11 e N24) | a criatura viu P (o último alvo), ficou sem alvo, e P foi pego (a graça; sem alvo nele, o pego não a enterra): antes da graça, o `alvoParaAVolta` dá P (o controle); na graça, null, e o `aoVoltar` do atordoado não o retoma, nem ela o caça depois (`aGracaValeNaVolta`, o lote `v4_graca_volta`) |
| P-G4 | fora da tela (21/11/2026, o integrador) | o jogador parado olhando para +z e os lugares na altura do olho, a 5 blocos: a 70° do olhar, o "viu de fato" (60°) não o conta, mas o rondar e o reaparecer o contam como visto (o cone da tela, 80°); a 30°, visto; a 85°, fora da tela (`oLugarA70GrausContaComoVisto`, o lote `v4_tela`) |
| A-G5 | o sol (21/11/2026, a revisão independente) | ao meio-dia (6.000; o relógio volta no fim): a criatura ao ar livre grita (o evento 101 no mesmo tique), entra em ENTERRANDO em ≤ 20 tiques (o portão % 20) e sai do mundo em ≤ 80; a outra, na caixa de pedra com teto (os sentidos ligados só com a caixa escura), segue de pé e calada por 60 tiques |
| M-G5 | a fogueira acesa segura o bote (21/11/2026, a revisão independente; o teste do cético) | o jogador a céu aberto a 1 bloco da fogueira acesa e ela a 8 blocos dele, com a linha livre; uma semente de cada raio (4, 5 com a que escala, e 6): em 300 tiques de caça, nenhum golpe, ela nunca a menos de R − 1 blocos da fogueira e chega à borda |
| M-G6 | o golpe não atravessa a parede (21/11/2026, a revisão independente; o teste do cético) | o jogador na célula fechada de pedregulho e ela alinhada por fora, colada, os pés a 2,0 blocos: na N1 e na N2; o mesmo com o painel de vidro (ela o vê): em 200 tiques de caça, nenhum dano |
| M-G7 | o cômodo com a passagem do outro lado (21/11/2026, a revisão independente) | o jogador colado por dentro na parede sul, a passagem na norte, ela colada por fora e alinhada: todo dano sai com ela DENTRO do cômodo, e ela entra (dá a volta) em 200 tiques |

## 7. O que este pacote não faz (e quem faz)

- O roer, as portas, o vidro, a fogueira que queima lenha, a navegação nossa e as trapaças: o pacote 2.
- O som (o aviso, o baque surdo, a silenciosa): a V6 toca pelos eventos 100 a 105 e pela `silenciosa()`.
- A animação (o bote, o recuo, o atordoado, o levantar, as poses de espera): a V3, pela fase, pelas marcas e pelos eventos.
- O desenho da volta mudada (a crosta, o toco, o broto): a V2, pelas chaves da VOLTA.
- A pista da região, a noite N, a seleção pelo contexto e o "depois de pegar o jogador ela se enterra": a V5 (o diretor), pelas ordens.
