# Estudo 3 — o vidro quebrado e a decoração, parte 2 (fase 0 da atualização de variação)

atualizado: 16/10/2026
cobre: os itens 4 (o vidro) e 5 (a decoração, parte 2) do pedido; como o vidro é feito e lido hoje, a família nova, o golpe do jogador no 1.20.1, a geração, o hash de antes; o inventário dos móveis por ambiente, o que falta, as capacidades de colocação, as cenas raras, os nomes reservados, os arquivos, o tamanho e o corte. Só leitura; tudo proposta do agente

**O pedido do dono** (16/10/2026, `docs/design/01-capitulo-1-ambientacao.md`, "A atualização de variação"): o vidro, "em vez de blocos
inteiros, gerar formas circulares/geométricas no ponto exato do impacto — com níveis de quebra (um clique pode rachar pela metade, ou
estourar de primeira com certa probabilidade)"; a decoração, parte 2, "identificar itens complementares aos já existentes" (no escritório:
impressora, notebook, papéis no chão ou empilhados nas mesas, a cadeira do chefe diferente da dos funcionários; "o mesmo raciocínio vale para
todos os ambientes"). O objetivo mestre: "nunca ver a mesma situação, cidade ou estrutura duas vezes andando mais de 10 km"; a auditoria: "As
ocorrências raras precisam permanecer raras e a decoração deve ser complementar ao ambiente". **Tudo o mais aqui é proposta do agente.**

Fontes: o código (arquivo:linha; as Ruínas em `mods/ruinas/src/main/java/com/devilsden/ruinas/`, a decoração em `mods/decoracao/src/main/java/com/devilsden/decoracao/`),
o jogo 1.20.1 por `python lab/fonte_mc.py` e o MCP mcmodding (`BlockBehaviour.attack` conferido no 1.20.1, Mojmap), [[08-cidades-e-estradas]],
[[14-a-decoracao]], as lições, a memória ([[nada-com-cara-de-padrao]], [[arte-texturas-e-modelos]], [[respostas-do-ajuste-m4a]]) e o estudo vizinho `estudo-veiculos.md`.

## 0. As conclusões

1. Hoje o vidro é o painel do jogo (`IronBarsBlock`) em 3 blocos (sujo, quebrado com furos de ruído, fumê); cada vidro do desenho sai inteiro,
   quebrado ou **vazio** (no estado 0,55: 29% / 35% / 36%): em um terço das janelas, o "quebrado" é o bloco que some.
2. A família nova: a placa de 2 px própria (`VidroQuebravel`), 2 materiais (comum, fumê), 5 estágios (inteiro, trincado, furado, metade,
   estilhaçado), 17 pontos de impacto (3 × 3 por dentro, 4 meios de borda e 4 cantos, que emendam a trinca na janela de 1 × 2 e de 2 × 2):
   170 estados, 47 modelos e 47 texturas por material (32 com o espelho), por código; ~200 arquivos.
3. O golpe: o próprio bloco, pelo `attack` do 1.20.1 (o gancho do bloco de nota), o ponto refeito no servidor pela mira (`player.pick`) e o
   `getDestroyProgress` em 0: 1 clique = 1 golpe sem regra nova (o jogo só manda outro "começou a quebrar" depois de soltar o botão). O
   `AttackBlockCallback` da Fabric não traz o ponto e não é preciso.
4. Os níveis: o comum estoura de primeira em 10% (15% com o estilhaçado) e some em 2,9 cliques; o fumê em 35% (50%) e 1,9. Nada cai.
5. Na geração, a decisão fica na `Construcao` (a peça vira o estado do bloco pela posição, como o comércio): o Volume, o hash de antes e a
   decoração (que lê a peça) não mudam; só o mundo, e a foto é em mundo novo. Trocar os vãos por vidro é mudar o Volume: pergunta ao dono.
6. A decoração tem **122** móveis (os 119 das 4 levas + 3 do comércio): 114 nas receitas, 7 da meia-laje, o armário de cozinha só como
   guardado. Nada no teto, todo tampo igual (o que fica em cima vem desenhado no móvel), o quadro gasta a célula do chão.
7. Falta o pequeno, o de parede e o de teto (impressora, notebook, papéis na mesa, relógio, extintor, TV no suporte, luminária, espelho,
   botijão, filtro de barro) e alguns cômodos (a diretoria, a área de serviço, o consultório, a espera da estação, o alojamento, a revista).
8. A proposta: **62 blocos novos** em 7 grupos, 29 aparências novas de 17 móveis de hoje e 10 empréstimos das Ruínas e dos Carros, com 4
   capacidades de colocação novas, num pós-passe com o sal próprio (os cômodos aprovados não mudam); 12 cenas raras com teto por prédio e por
   cidade; os nomes a reservar na seção C1.

## Parte A — o vidro

### A1. Como é hoje

| o quê | onde | o que faz |
|---|---|---|
| os 3 blocos | `BlocosRuinas.java:112` (quebrado), `:122` (sujo), `:158` (fumê) | `IronBarsBlock` (o poste e os braços de 2 px, `IronBarsBlock.java:20` do jogo), força 0,3, som de vidro; nada cai sem toque de seda; camada translúcida (`client/DevilsDenRuinasClient.java:24`) |
| a arte | `lab/gera_texturas.py:899-919` (quebrado), `:1000-1011` (sujo), `:1430-1443` (fumê) | o quebrado é um ruído com ~38% dos pixels transparentes e 3 trincas sorteadas: o furo não tem lugar nem forma |
| as peças | `cidade/Peca.java:26` (`VIDRO_X/Z`, `VIDRO_QUEBRADO_X/Z`), `:44` (`VIDRO_FUME`, pelo rumo) | o Volume guarda a peça, não o bloco |
| o sorteio | `Arquiteto.vidro` (`cidade/Arquiteto.java:610-620`) e `Estabelecimentos.vidraca` (`cidade/Estabelecimentos.java:1304-1319`) | inteiro 12% + 30% × estado, quebrado 35%, vão (AR) o resto; um dado por chamada |
| a unidade | casa e sobrado: um sorteio por coluna, as 2 alturas iguais (`Arquiteto.java:623-646`, `649-680`; a janela dupla de 2 × 2 é o padrão 1, `:631`); vitrine, fita e pele de vidro: um por bloco (`Estabelecimentos.java:1321-1360`; `cidade/PrediosDaMetropole.java:245-266`, a pele em 60% das torres e o fumê em 65%, `:49-50`) | a pele de vidro sai "sal e pimenta": inteiro, quebrado e vão misturados bloco a bloco |
| a queda do avião | `Arquiteto.java:2298-2358` | perto da faixa, o vidro vira vão (70%) ou quebrado (30%) |
| quem põe no mundo | `cidade/Construcao.java:312-315` e `:361` (pelo `painel`, `:428-432`: os braços ligados dos dois lados); `industria/ObrasDaIndustria.java:215-216`; `estrada/ObrasDoMetro.java:154-155`; `estrada/Mobiliario.java:254` (o ponto de ônibus) | 4 escritores; o vão não é escrito (`Construcao.java:245`) |
| quem lê | a decoração, pela peça (`Comodos.java:395-401`): a prateleira, a arara (`Interiores.java:1577-1579`), a cortina (`:1684-1686`) e o manequim (`:1866`) encostam no vidro; o vão da vitrine é "entrada" reservada (`Comodos.java:179-189`); o `cidade/Balanco.java:57-59` (o vidro não segura nada) | ninguém lê o bloco do mundo |

### A2. A família nova (a)

- **O bloco** `bloco/VidroQuebravel.java` (Ruínas): a placa de 16 × 16 × 2 px no meio do bloco, o mesmo desenho do painel ligado dos dois
  lados (o único que a geração usa), sem os braços. Propriedades: `eixo` (x, z), `estagio` (inteiro, trincado, furado, metade, estilhacado),
  `ponto` (0 a 16). Dois registros: `vidraca` (o comum, sujo) e `vidraca_fume` (o do comércio). Os 3 de hoje saem do registro: com o nome
  novo o compilador acha os 4 escritores; com o nome de antes, o `painel()` (`Construcao.java:428-432`) poria a propriedade `east` num bloco que
  não a tem e só quebraria no jogo (nenhum teste do projeto sobe o registro do Minecraft).

| estágio | o desenho | colisão | de onde vem |
|---|---|---|---|
| inteiro | o vidro sujo de hoje (a poeira escorrida, o reflexo) | a placa | `VIDRO_X/Z`, `VIDRO_FUME` |
| trincado | 5 a 8 linhas tortas, de tamanhos diferentes, saindo do ponto, e 1 ou 2 anéis quebrados; no fumê, o craquelado miúdo do temperado em volta do ponto | a placa | o golpe; o quebrado do desenho |
| furado | o trincado com o buraco serrilhado no ponto (2 a 3 px de raio; 4 a 5 nos pontos de borda e de canto: os 4 quartos da janela de 2 × 2 fazem um buraco só) | a placa | o golpe; o quebrado |
| metade | a linha quebrada passa pelo ponto; o lado do impacto caiu, fica a parte longe dele, com cacos presos no caixilho | a meia placa que sobrou | o golpe; o quebrado |
| estilhaçado | só os cacos presos nas 4 bordas (3 artes) | nenhuma: passa-se (o contorno fica, para o golpe) | o golpe; o quebrado |

- **Os 17 pontos** (px do modelo): 9 por dentro em 4, 8 e 12; os meios de borda (8, 0), (8, 16), (0, 8), (16, 8); os 4 cantos. O ponto de
  borda é o mesmo do vizinho ((16, 8) daqui é (0, 8) do bloco ao lado, também na placa girada do eixo z); o gerador sorteia os ângulos e os
  anéis pela classe do ponto, iguais nos dois, e as linhas emendam.
- **O orçamento por material:** 1 + 17 + 17 + 9 + 3 = 47 texturas e 47 modelos (32 texturas com o espelho: o ponto de x = 4 é o de x = 12 com
  a UV invertida); 2 × 5 × 17 = 170 estados (os sem sentido vão para o modelo mais perto). Os dois materiais: ~200 arquivos gerados (94 modelos,
  64 a 94 texturas, 2 bordas, 2 blockstates, 2 itens, 2 loots: só o inteiro, com toque de seda), contra os 30 de hoje. **O corte:** só os 9
  pontos de dentro (31 texturas por material); a emenda das janelas num segundo passo.
- **As regras da arte:** por código, com o ruído e as paletas de hoje; nada simétrico (a estrela lê como símbolo: a lição do ícone pequeno, na
  prévia ampliada); a face de trás com a UV espelhada (o furo de dentro bate com o de fora); as bordas entre duas placas escondidas pelo
  `skipRendering` (como o painel do jogo, `IronBarsBlock.java:68-80`: senão duas faces no mesmo plano piscam); a face grande dentro do bloco
  (z 7 a 9), com a luz dele.

### A3. O golpe do jogador (b)

| gancho do 1.20.1 | o que recebe | serve? |
|---|---|---|
| `BlockBehaviour.attack(state, level, pos, player)` (`BlockBehaviour.java:338`; MCP 1.20.1, Mojmap) | o jogador; chamado no servidor a cada "começou a quebrar" no sobrevivência (`ServerPlayerGameMode.java:157`) e no cliente (`MultiPlayerGameMode.java:164`) | **sim**: o bloco de nota toca assim (`NoteBlock.java:110-115`, com o `!level.isClientSide`) |
| `AttackBlockCallback` da Fabric (`AttackBlockCallback.java:61`; a injeção no começo do `handleBlockBreakAction`, `ServerPlayerInteractionManagerMixin.java:58-61`) | player, world, hand, pos, direction: a face, não o ponto | não precisa: dispara para todo bloco e, no cliente, tem de devolver ≠ PASS, senão o cliente segue minerando |
| a mira (`BlockHitResult`) | `getLocation()` (`HitResult.java:21`), `getDirection()`, `getBlockPos()` (`BlockHitResult.java:36-42`) | o cliente a tem (`Minecraft.hitResult`, `Minecraft.java:1606-1609`), mas o pacote do golpe leva só a posição, a face e a sequência: o servidor a refaz com `player.pick(6.0, 1.0F, false)` (`Entity.java:1491-1496`: o raio contra o contorno do bloco, a placa) |
| `onProjectileHit` (`BlockBehaviour.java:365`) | o `BlockHitResult` exato | depois: a flecha trinca no ponto |

- **O ponto:** o servidor alcança 6 blocos (`ServerGamePacketListenerImpl.java:188`); o acerto vira px na face e o ponto de dentro mais perto.
  A mira do servidor é a do tick de antes (o cliente mira no começo do tick, `Minecraft.java:1714`, manda o golpe no `handleKeybinds`, `:1750`,
  e a rotação no `tickEntities`, `:1769`): na grade de 4 px, desprezível. Se a foto mostrar o furo fora do lugar, o pacote com o ponto do
  cliente (a rede da Fabric já usada na Atmosfera, `evento/Eventos.java`).
- **1 clique = 1 golpe:** com o `getDestroyProgress` (`BlockBehaviour.java:323-331`) em 0, o cliente fica "quebrando" o mesmo bloco enquanto
  o botão está apertado (`MultiPlayerGameMode.java:154-176` e `215-253`) e não manda outro "começou"; soltar manda o ABORT (`:185-194`) e o
  próximo clique é o próximo golpe. (Com o `AttackBlockCallback` cancelando, o cliente recomeçaria a cada tick, `:255`, e seria preciso uma
  espera.) Enquanto se segura, o braço bate e os farelos do vidro voam (`Minecraft.java:1567-1569`), sem efeito.
- O criativo quebra inteiro (`ServerPlayerGameMode.java:142-145`, sem `attack`); o toque de seda devolve o progresso normal e colhe o inteiro.
- **A tabela do golpe** (proposta; a cada clique, do estágio de agora; comum / fumê):

| de \ para | trincado | furado | metade | estilhaçado | vão |
|---|---|---|---|---|---|
| inteiro | 45% / 40% | 25% / 5% | 15% / 5% | 5% / 15% | 10% / 35% |
| trincado | — | 40% / 0 | 30% / 10% | 10% / 30% | 20% / 60% |
| furado | — | — | 50% / 30% | 25% / 30% | 25% / 40% |
| metade | — | — | — | 60% / 50% | 40% / 50% |
| estilhaçado | — | — | — | — | 100% |

  A média até o vão: 2,9 cliques no comum, 1,9 no fumê (a conta da cadeia). O fumê é o vidro do comércio e das torres, que na vida estoura de
  uma vez ou craquela. O ponto do 1º golpe fica; o golpe a mais de 6 px dele soma 20% ao vão (o vidro não aguenta dois impactos); a ferramenta
  na mão dobra o vão do inteiro.
- **O que cai:** nada, como hoje e como o vidro do jogo. Os cacos no chão do lado de lá (a camada `CACOS_DE_VIDRO`, seção C1) ficam para depois.
- **O som e as partículas:** o trincado, o `GLASS_HIT` ou um `GLASS_BREAK` baixo e agudo; o furado e a metade, o `GLASS_BREAK` médio
  (`SoundEvents.java:545-547`) e as partículas do bloco no ponto (`ServerLevel.sendParticles`, `ServerLevel.java:1113`); o vão, a quebra do jogo
  (`Level.destroyBlock`, `Level.java:265`, sem soltar nada). Um som próprio da trinca, pelo `lab/gera_sons.py` (que já faz os sons por código),
  fica para depois.

### A4. A geração (c)

- **Onde:** na `Construcao`, logo depois do `bloco(...)`, como o comércio (`Construcao.java:259-262`): `VidroNaConstrucao.estado(v, lx, ly,
  lz, peca, p.semente(), p.estado())`, conta pura pela vizinhança no Volume. Os outros 3 escritores (a indústria, o metrô, o ponto de ônibus)
  pelo dado da posição, sem janelas: no ponto de ônibus (vidro temperado), o quebrado vira trincado (craquelado) ou estilhaçado.
- **A janela:** as peças de vidro seguidas no mesmo plano em volta (até 4 × 4); o dado dela pela semente do prédio e pelo canto da janela,
  num `long` (nunca num `double[]`: a lição da semente).
- **O padrão:**
  1. o inteiro fica inteiro (85%; 15% trincado de ponto de dentro, só no prédio de estado abaixo de 0,8);
  2. o quebrado vira trincado 30%, furado 25%, metade 25%, estilhaçado 20% (no prédio destruído, a metade e o estilhaçado sobem);
  3. **a emenda:** 2 quebrados colados (a coluna de 1 × 2 da casa, a vitrine) ou 4 em quadrado (a janela de 2 × 2): em 60% deles o impacto
     fica na emenda (o meio de borda nos 2, o canto nos 4), todos trincados ou furados juntos: o buraco grande no meio da janela;
  4. a cena rara **da fileira de furos:** na vidraça dos caixas do banco (`cidade/PrediosDoComercio.java:170`), na fachada da delegacia e nas
     guaritas do presídio, 1 em 10 prédios ganha 3 a 7 furos pequenos na mesma altura em vidros seguidos, até no inteiro; nas outras vitrines,
     1 em 60 (proposta; pergunta ao dono, C4).
- **A conta:** na pele de vidro (por bloco), o par colado de quebrados sai em ~12% dos pares e o quadrado em ~1,5% (0,35² e 0,35⁴); na casa
  (por coluna) a emenda é comum. O teste mede a fração de cada estágio por tipo de prédio e confere a emenda dos dois lados.

### A5. O hash de antes e a decoração

| o quê | na proposta (a Construcao escolhe o bloco) | na opção B (o vão vira vidro no Volume) |
|---|---|---|
| os 300 desenhos (`HASH_DOS_DESENHOS`, `ruinas/src/test/.../cidade/QuedaNaMetropoleTest.java:129`, a lista de Volumes `:522-526`) | igual: a peça fica | muda, de propósito |
| a planta e a sinalização das 3 metrópoles e das 2 vilas (`:125-128`) | igual (o ponto de ônibus guarda a `Coisa`, `estrada/Sinalizacao.java:106`; só o `Mobiliario.java:254` muda) | igual |
| os planos da queda, a Frota, os aviões | iguais | a conferir: o passo do vidro da queda (`Arquiteto.java:2298-2358`) passa a ver mais vidro |
| os cômodos e os móveis | iguais (a decoração lê a peça) | mudam perto das vitrines: o vão era "entrada" reservada; com vidro, a prateleira encosta |
| o mundo | todo vidro de todo prédio: foto só em mundo novo | idem |

- **A opção B** (o dono quer menos janela vazia?): no `Arquiteto.vidro` e no `Estabelecimentos.vidraca`, parte do vão vira quebrado (metade
  dele: no estado 0,55, 29% / 53% / 18%). Os dois tiram um dado só (`Arquiteto.java:611`, `Estabelecimentos.java:1305`), então o sorteio do
  prédio não anda: a prova do limite é "toda célula diferente era vão de janela e virou `VIDRO_QUEBRADO`", e o integrador tira o hash de novo
  com o porquê (`docs/design/estudos/expansao/LEIA.md`, "O hash de antes").
- **A decoração** na proposta: nada muda nos cômodos. A prateleira encostada no vidro estilhaçado mostra as costas para a rua (realista na
  loja saqueada); se a foto não agradar, o `contraVidro` pergunta o estágio ao `VidroNaConstrucao` (público, conta pura) e evita a metade e o
  estilhaçado: muda só a decoração, sem hash. A mesma conta deixa a decoração pôr os cacos no chão de dentro da vitrine estilhaçada (30%).

### A6. Agora e depois

- **Agora (onda 2):** a família, o gerador, os 4 escritores pela posição (o hash fica), o golpe (`attack` + `pick` + a tabela), o som e as
  partículas do jogo, o toque de seda e o criativo; os testes de conta pura (`QuebraDoVidroTest`: a tabela soma 1, a média de cliques, o ponto
  mais perto; `VidroNaConstrucaoTest`: o mesmo duas vezes, a emenda dos dois lados, as frações por tipo, nenhum inteiro furado fora da cena) e
  a conferência dos arquivos gerados; as fotos num mundo novo.
- **Depois:** a opção B; o pacote com o ponto do cliente; a trinca que passa para o vidro vizinho; a flecha; os cacos no chão no golpe; o som
  próprio; o terceiro material (o aramado); segurar o botão como golpes; o terremoto da Atmosfera trincando os vidros perto do jogador.

## Parte B — a decoração, parte 2

### B1. O que existe

- `Mobilia.java:17-77`: 122 constantes (o organizador, o motor no cavalete e o compressor do comércio em `:74-77`; o doc 14 ainda diz "os
  119" na vitrine, linha 308). 35 ambientes (`Ambiente.java:13-95`), uma receita cada em `Interiores.java:351-1343` (o comércio também: não
  existe `InterioresDoComercio.java`, só o teste; a indústria usa as mesmas receitas pela obra).
- O que fica em cima vem desenhado no móvel: o monitor em toda mesa de escritório (`lab/gera_decoracao.py:122-131`), o abajur em todo
  criado-mudo (`:603-605`), o papel em toda mesa do professor (`:525-528`): o costume do projeto, e a repetição.
- As colocações: encostado, em fileiras e bancadas, solto; a camada passável (`Mobilia.java:100-103`, fora da densidade); a parede e a janela
  (o quadro, a cortina) gastando a célula do chão (`Interiores.java:1689-1714`). Nada no teto; um móvel por célula. O sorteio é um só por
  prédio, cômodo a cômodo (`Interiores.java:76-97`): um item a mais no meio de uma receita muda o resto do prédio.

### B2. As capacidades de colocação

| código | o que é | existe? | o que custa |
|---|---|---|---|
| CHÃO | as receitas de hoje (corrida, canto, solto, fileiras) | sim | — |
| CAM | a camada passável no chão (como a papelada) | sim | — |
| VAR | **a variante desenhada**: o tampo com o notebook, os papéis, a impressora; a cadeira em 3 cores | não | o `BlocoMovelComVariante` (a `variante` de 0 a 5, estática: o `createBlockStateDefinition` roda antes dos campos), o campo no `Movel`, os modelos por variante; nada de bloco em cima de bloco |
| CIMA | **a camada de cima** (y + 1): o de parede acima do móvel baixo, sem gastar a célula do chão | não | um 2º vetor no `Arranjo` e o `ondePor` do Mobiliar (`Mobiliar.java:388-399`) para o y + 1 |
| TETO | **o bloco debaixo do teto** (no andar de 4, o y + 2 da célula) | não | a altura do teto por célula no `Comodos`; a luminária do metrô já existe (`BlocosDoMetro.java:47`, `bloco/LuminariaDeTeto.java`: inteira, pendurada, caída, sem colisão) |
| EMP | **o empréstimo** de um bloco das Ruínas ou dos Carros (sem cópia) | não | o `Movel` com o estado de fora; ver C1 |
| SOB | o objeto solto em cima de outro (o bloco de cima, desenhado descido, como a meia-laje) | não | **depois**, só se o VAR não bastar: o apoio não tem a face de cima firme (`Mobiliar.java:341-346`), o tampo varia (12, 13, 14 px) e a face de baixo encosta na de cima (piscam) |

- **O pós-passe com o sal próprio:** as receitas de hoje rodam iguais; depois, com o seu dado, a parte 2 troca no lugar (a cadeira do chefe,
  a variante do tampo), põe a camada de cima, o teto, as camadas passáveis e, onde a densidade e o caminho ainda deixam (o mesmo `por`), os
  poucos móveis novos de chão. Os cômodos das fotos aprovadas não se mexem e os testes de hoje medem o mesmo.
- Os cômodos novos (a diretoria, a reunião, a área de serviço, o consultório, a espera, o alojamento) são caras novas de cômodos que já existem:
  onde a receita muda inteira, muda o prédio daquele tipo (a decoração não tem hash: o `InterioresTest` mede taxas).

### B3. Os itens novos, em grupos

Tamanho: P (até meio bloco), M (o bloco), A (alto, até 32 px: pede o bloco de cima, `Mobilia.java:115-117`), D (dois blocos), C (camada).
Prioridade: A (o que mais falta), B, C. Raridade no ambiente: comum (a maioria dos cômodos), às vezes (10% a 50%), raro (menos de 10%), cena.

| item | colocação, tamanho | prior. | raridade | onde |
|---|---|---|---|---|
| **G1. O escritório e a papelada (o exemplo do dono): 10 blocos** | | | | |
| CADEIRA_DE_DIRETOR (o espaldar alto de couro, os braços) | CHÃO, A | A | comum na diretoria | o escritório (a sala de uma mesa só vira a DIRETORIA), o delegado, o gerente, o diretor da escola |
| MESA_DE_DIRETOR (larga, de madeira escura) | CHÃO, M | B | comum na diretoria | idem |
| CADEIRA_FIXA (a de visita e de reunião, 4 pés) | CHÃO, M | A | comum | na frente da mesa do chefe e do gerente, a reunião, o consultório, o parlatório |
| MESA_DE_REUNIAO | CHÃO, D | B | às vezes (1 por andar grande) | escritório, sala de controle, delegacia |
| CESTO_DE_PAPEL (o de tela, com papel amassado) | CHÃO, P, passável | B | comum | escritório, agência, caixas, sala de aula, banheiro, quarto |
| CAIXAS_DE_ARQUIVO (o arquivo-morto empilhado) | CHÃO, M | B | às vezes | escritório, delegacia, caixas, a secretaria da escola |
| ARQUIVO_REVIRADO (as gavetas abertas, papel saindo; não é guardado) | CHÃO, M | A | raro; cena | escritório, delegacia, agência, sala de controle |
| PAPEIS_ESPALHADOS (as folhas soltas, poucas; a papelada de hoje é o monte) | CAM | A | comum | todo cômodo de papel |
| PAPEL_AMASSADO | CAM | C | às vezes | escritório, sala de aula |
| RACK_DE_SERVIDOR (o armário de rede, os cabos) | CHÃO, A | B | raro (1 por prédio) | escritório grande, banco, sala de controle |
| VAR: a mesa de escritório (o notebook no lugar do monitor; os papéis empilhados e as pastas; a impressora de mesa; o telefone e o rádio de base; a vazia), a baia (papéis, telefone), o gaveteiro (a impressora em cima), a cadeira giratória (3 cores) | VAR | A | o monitor de hoje fica em ~55% das mesas | escritório, delegacia, agência, caixas, sala de controle, torre |
| **G2. A parede e o teto, que valem para quase todo ambiente: 8 blocos** | | | | |
| RELOGIO_DE_PAREDE (parado; só os traços, nenhum número) | CIMA, P | A | às vezes | escritório, escola, hospital, banco, delegacia, cozinha, refeitório, espera |
| EXTINTOR (vermelho, no suporte) | CIMA (embaixo), P | A | comum nos públicos (1 por cômodo de 30+), raro em casa | todo prédio de serviço, a indústria, o posto |
| MURAL_DE_AVISOS (a cortiça, os papéis sem escrita) | CIMA, M | B | às vezes | escritório, escola, hospital, delegacia, igreja, refeitório |
| TV_NO_SUPORTE (a TV de tubo presa no alto, apagada) | CIMA (no alto), M | A | às vezes | bar, lanchonete, recepção do hospital, espera, refeitório, praça de alimentação |
| AR_CONDICIONADO_SPLIT (a unidade de dentro, encardida) | CIMA (no alto), M | B | às vezes | escritório, agência, loja, consultório, sala |
| ESPELHO_DE_BANHEIRO (com o armarinho) | CIMA, M | A | comum | o banheiro, o cômodo mais vazio de hoje (3 itens: `Interiores.java:896-902`) |
| CAIXA_DE_PRIMEIROS_SOCORROS (a branca com a cruz vermelha, que o dono liberou em 07/10/2026) | CIMA, P | B | às vezes | hospital, escola, indústria, bombeiros, escritório |
| VENTILADOR_DE_TETO (as pás tortas) | TETO, M | B | às vezes | casa, bar, vendinha, igreja, sala de aula |
| EMP: a luminária de teto do metrô (inteira ou pendurada; a caída no chão) | TETO | A | comum (1 a cada 6 a 9 células) | todo cômodo de prédio público e comercial; 1 no meio do cômodo da casa |
| **G3. A casa: 10 blocos** | | | | |
| BOTIJAO_DE_GAS (ao lado do fogão) | CHÃO, P | A | comum | cozinha, quitinete, lanchonete, a barraca de pastel da feira |
| TANQUE (o de lavar roupa) | CHÃO, M | A | comum na área de serviço | a AREA_DE_SERVICO (nova: o cômodo pequeno colado na cozinha, ou o canto dela) |
| CRISTALEIRA | CHÃO, A | B | às vezes | a sala grande |
| VENTILADOR (o de coluna) | CHÃO, A | B | às vezes | sala, quarto, quitinete, cabeleireiro, vendinha, escritório pequeno |
| COLCHAO_NO_CHAO (o colchão largado, 2 px) | CAM | A | raro; cena | quarto, sala, quitinete, cela; o abrigo e o acampamento |
| ROUPAS_NO_CHAO | CAM | B | às vezes | quarto, lavanderia, a loja de roupa saqueada |
| BRINQUEDOS_NO_CHAO (a bola, os blocos, o carrinho; nada com rosto) | CAM | B | raro | o quarto de criança, a escola, a praça |
| BERCO (vazio) | CHÃO, M | C | raro | o quarto pequeno do andar da cama de casal |
| TOALHA_PENDURADA (o toalheiro, a toalha rasgada) | CIMA, P | B | comum | banheiro |
| MOVEL_COBERTO (o lençol sobre o sofá ou a poltrona) | CHÃO, M | C | cena | sala, quarto (a casa fechada) |
| VAR: a pia (a louça suja; o filtro de barro), o fogão (as panelas), a mesa de jantar (posta; bagunçada), o sofá (3 cores), a cama de casal (2 colchas) | VAR | B | | cozinha, quitinete, sala, quarto |
| EMP: o varal (Ruínas), a mala (Carros, `BlocosCarros.java:31`); e o armário de cozinha, que já existe, entra na receita | — | A | | área de serviço, quitinete, quarto, cozinha |
| **G4. O comércio de rua: 11 blocos** | | | | |
| BUFFET (o balcão térmico do "por quilo", as cubas vazias, o vidro de proteção) | CHÃO, M, em fileira | A | em 1 de 2 restaurantes | restaurante, refeitório |
| BALCAO_REFRIGERADO (o de frios e de açougue, o vidro curvo) | CHÃO, M, em fileira | B | às vezes | o fundo do mercado, a vendinha grande |
| MESA_DE_PEBOLIM (o totó) | CHÃO, M | B | às vezes | bar, pátio da escola, corredor do shopping |
| EXPOSITOR_GIRATORIO | CHÃO, A | C | às vezes | farmácia, conveniência, espera |
| PROVADOR (a cabine com a cortina rasgada) | CHÃO, A | B | comum na loja grande | loja de roupa |
| LAVATORIO (a cadeira com a cuba) | CHÃO, M | B | comum | cabeleireiro |
| CARRINHO_PLATAFORMA (o de carga) | CHÃO, M | B | às vezes | estoque, galpão, mercado, armazém |
| ESCADA_DE_ABRIR (a de alumínio, em pé ou caída) | CHÃO, A | B | às vezes | estoque, galpão, oficina, loja, igreja, escola |
| CARRINHO_DE_PIPOCA | CHÃO, M | B | às vezes | praça, parque, porta da escola, corredor do shopping, feira |
| MALOTES (os sacos de lona do banco, vazios) | CAM | C | cena | agência, caixas |
| REMEDIOS_ESPALHADOS (as caixinhas sem letra) | CAM | C | cena | a farmácia saqueada, a enfermaria |
| VAR: o balcão (a estufa de salgados; o baleiro; os papéis e o telefone da recepção; as cubas do bandejão), o balcão de vidro (os relógios e os aparelhos velhos debaixo do vidro), a mesa de bar (as garrafas e os copos), a de restaurante (posta), a de lanchonete e a do refeitório (as bandejas) | VAR | A | | lanchonete, bar, vendinha, recepção, refeitório, eletrônicos, restaurante, praça de alimentação |
| EMP: o pallet (estoque), o cone e o cavalete | — | B | | estoque, galpão |
| **G5. Saúde, ensino, fé e segurança: 13 blocos** | | | | |
| MACA (a de rodas, com o lençol) | CHÃO, M | A | às vezes | recepção e corredor do hospital, bombeiros |
| CADEIRA_EM_LONGARINA (a de espera presa na barra: as vizinhas emendam) | CHÃO, M, em fileira | A | comum na espera | recepção, a espera da estação e do terminal, agência, delegacia |
| MESINHA_DE_CAMA (a de refeição, sobre a cama) | CHÃO, M | B | às vezes | enfermaria |
| MACA_DE_EXAME (a do consultório, com o papel) | CHÃO, M | B | comum no consultório | o CONSULTORIO (novo: o quarto de até 12 do hospital, hoje enfermaria) |
| MESA_CIRURGICA e FOCO_CIRURGICO (no teto) | CHÃO, M e TETO | C | raro (1 por hospital grande) | o CENTRO_CIRURGICO (novo) |
| LIVROS_CAIDOS (abertos no chão) | CAM | A | comum | sala de aula, biblioteca, sala, igreja (os hinários) |
| MOCHILA (largada) | CHÃO, P | B | às vezes | sala de aula, espera, quarto; na carga dos carros |
| BEBEDOURO_DE_PRESSAO (o de inox) | CHÃO, M | B | às vezes | pátio da escola, hospital, espera, refeitório |
| PORTICO_DETECTOR (o de metais) | CHÃO, D (2 de alto) | B | comum na revista | a REVISTA do presídio (hoje vazia: doc 14, linhas 115-117), o terminal, a agência |
| ESTEIRA_DE_RAIO_X | CHÃO, D | C | às vezes | a revista, o terminal |
| POSTE_DE_DESCIDA (o cano dos bombeiros, do piso ao teto) | CHÃO, A | C | às vezes | bombeiros |
| GUICHE (o balcão com o vidro e a fresta) | CHÃO, M, em fileira | B | comum na espera | estação, rodoviária, terminal (o check-in), guarita do estacionamento |
| VAR: a carteira (os cadernos), a cadeira de espera (2 cores) | VAR | B | | escola, recepção |
| **G6. A céu aberto e o transporte: 7 blocos** | | | | |
| APARELHO_DE_GINASTICA (a academia ao ar livre; 3 formas pela variante) | CHÃO, A | B | às vezes | praça, parque |
| TREPA_TREPA | CHÃO, A | B | às vezes | praça, parque, pátio da escola |
| GIRA_GIRA | CHÃO, M | C | raro | praça |
| FOLHAS_SECAS | CAM | B | comum | praça, parque, quintal, pátio |
| ORELHAO (o telefone público com a concha) | CHÃO, A | B | às vezes | calçada, praça, espera, porta do hospital (o dono do lugar: C1) |
| ESTEIRA_DE_BAGAGEM (parada) | CHÃO, M, em fileira | B | comum no terminal | terminal do aeroporto, rodoviária |
| CARRINHO_DE_BAGAGEM | CHÃO, M | C | às vezes | terminal |
| **G7. A indústria, a oficina e o quartel: 3 blocos** | | | | |
| MANCHA_DE_OLEO (seca, pequena, borda irregular: a lição da pele de onça) | CAM | B | às vezes | oficina, mecânica, galpão, posto |
| BATERIAS (empilhadas) | CHÃO, M | C | às vezes | oficina, mecânica, subestação |
| TALHA (a corrente no trilho do teto) | TETO, M | C | raro | galpão, mecânica |
| EMP: os galões, o pallet e o cone (oficina, galpão); o catre, a mesa dobrável, a caixa militar e os galões (o ALOJAMENTO do quartel, novo, e a sala de rádio) | — | B | | indústria, bases militares |

As contas: 10 + 8 + 10 + 11 + 13 + 7 + 3 = **62 blocos novos** (a meta era de 50 a 80); **29 aparências novas** de 17 móveis de hoje (a mesa
de escritório 5, o balcão 4, a mesa de baia, a giratória, a pia, a mesa de jantar e o sofá 2 cada, os outros 10 uma cada); **10 empréstimos**
(a luminária de teto, o pallet, o varal, o catre, a mesa dobrável, os galões, a caixa militar, o cone e o cavalete das Ruínas; a mala dos
Carros). Prioridade A: 15 blocos, as variantes da mesa, da giratória, do balcão e da mesa de bar, e a luminária emprestada.

### B4. Ambiente por ambiente: o que tem e o que falta

O raciocínio é o do dono: o que tem a função, o que se usava com aquilo, e a variação do que se repete.

| ambiente (a receita) | o que tem hoje | o que falta |
|---|---|---|
| escritório (`Interiores.java:351-389`) | mesa (com o monitor), baia, giratória, arquivo, bebedouro, copiadora, vaso seco, quadro branco, papelada, quadro, cortina | a diretoria (cadeira e mesa de diretor, cadeira fixa), a reunião, as variantes do tampo, cesto, caixas de arquivo, papéis espalhados, relógio, extintor, mural, split, luminária, rack |
| sala de controle (`:1070-1104`) | painéis com a cadeira, quadro elétrico, bancada, arquivo, armário, capacetes, mesa, quadro branco, papelada | o rádio de base, o rack, a reunião, o extintor, o relógio, o mural, a luminária; a torre de controle do aeroporto passa a usá-la (hoje é escritório: `Ambiente.java:103`) |
| vendinha e conveniência (`:391-423`) | balcão com caixa, balcão, geladeira, prateleira, freezer, gôndola, engradados, banquinho | o baleiro e a estufa no balcão, o botijão (a venda de gás), o ventilador, a TV no suporte, a luminária |
| mercado e estoque (`:431-495`) | caixas, geladeiras, banca de caixotes, gôndolas, prateleiras, freezer, carrinhos, cestas; no estoque, o porta-pallet | o balcão refrigerado no fundo, o carrinho plataforma, a escada, o pallet emprestado, as luminárias do salão, o extintor; a cena do saque |
| farmácia (`:497-514`) | balcão, cadeira de espera, prateleira de remédios, gôndola, balança, cesta | o expositor giratório, o baleiro, a luminária; a cena do saque (os remédios espalhados) |
| recepção do hospital (`:516-549`) | balcão, as cadeiras em fileira, vaso, bebedouro, cadeira de rodas, quadro, papelada | a longarina, a maca, a TV no suporte, o relógio, o extintor, o mural, a luminária; a cena da triagem |
| enfermaria (`:556-586`) | cama com o soro ou o monitor, armário de remédios, biombo, carrinho, oxigênio, cadeiras, cortina | a mesinha de cama, a maca, a caixa de primeiros socorros, a luminária; o consultório e o centro cirúrgico |
| praça e parque (`:588-601`) | bancos, lixeira de poste, o parquinho, mesa de jogos, bebedouro seco | a academia ao ar livre, o trepa-trepa, o gira-gira, o carrinho de pipoca, as folhas secas, o orelhão; o parquinho variado (B6) |
| loja de roupa e eletrônicos (`:605-645`) | manequins na vitrine, balcão, araras, prateleira, banquinho; o balcão de vidro, as TVs de tubo | o provador, as roupas no chão (o saque), os aparelhos debaixo do vidro (a variante), a TV no suporte, a luminária |
| bar (`:647-670`) | balcão com as banquetas, geladeira, prateleira, sinuca, mesas de bar, cadeiras empilhadas, garrafas quebradas | as garrafas e os copos nas mesas, a TV no suporte, o pebolim, o ventilador de teto, a estufa |
| restaurante (`:672-691`) | fogão industrial, balcão, geladeira, mesas com toalha, cadeiras de madeira, vaso, quadro | o buffet, a mesa posta, a luminária, o ventilador de teto |
| lanchonete e praça de alimentação (`:693-707`, `:736-749`) | balcão com banquetas, chapa, geladeira, mesinhas, cadeiras de plástico, lixeiras | a estufa de salgados, o botijão, as bandejas, a TV no suporte, o cesto, as luminárias |
| shopping e terminal (`:709-734`) | escada rolante, bancos, vasos, lixeira, manequim, carrinho | as luminárias, o carrinho de pipoca, o extintor; no terminal: a longarina, a esteira e o carrinho de bagagem, o guichê, o pórtico, as malas |
| escola (`:753-789`) | quadro-negro, carteiras, mesa do professor, armário, estante; o pátio: bancos, bebedouro | os cadernos, os livros caídos, as mochilas, o bebedouro de pressão, o relógio, o mural, o extintor, a luminária, o ventilador de teto; a biblioteca e a secretaria |
| igreja (`:791-824`) | altar sem símbolo, castiçais, ambão, bancos, pia batismal; a sacristia | o ventilador de teto, os hinários caídos, o mural; a cena do abrigo |
| sala da casa (`:828-859`) | TV de tubo no rack, sofá, mesa de centro, poltrona, tapete, estante, vaso, quadro, cortina | o ventilador, a cristaleira, o split (raro), os brinquedos, o relógio, as cores do sofá; a casa fechada |
| quarto (`:861-877`) | cama, criado-mudo com o abajur, guarda-roupa, tapete | as roupas no chão, o ventilador, a mala, os brinquedos e o berço (o quarto de criança, raro) |
| cozinha (`:879-894`) | pia, fogão, geladeira, mesa de jantar com cadeiras | o botijão, o filtro e a louça na pia, as panelas, a mesa posta, o relógio, o armário de cozinha (existe e não é posto) |
| área de serviço (nova) | — | o tanque, a máquina de lavar (existe), o varal emprestado, o cesto de roupa (existe), o botijão |
| banheiro (`:896-902`) | privada, pia, box | o espelho, a toalha, o cesto |
| quitinete (`:904-920`) | cama, pia, fogão, geladeira, sofá, TV, mesa | o botijão, o ventilador, as roupas no chão, o varal emprestado |
| delegacia (`:924-947`) | balcão, cela de grade, armário de armas, arquivos, mesas, interrogatório, espera | a cadeira de diretor (o delegado), o mural, o rádio de base, as caixas de arquivo, a longarina, o relógio, o extintor, a luminária |
| cela e presídio (`:949-967`) | beliche, privada de aço, grades, lixo | o colchão no chão; a ADMINISTRAÇÃO (escritório), a REVISTA (pórtico, raio-x, mesa) e o PARLATÓRIO (cadeiras fixas) do presídio, hoje vazios |
| bombeiros (`:969-992`) | armários vermelhos, capacetes, mangueiras, banco, mesa | o poste de descida, a maca, o extintor, a escada, o mural, o relógio |
| refeitório (`:994-1012`) | balcão do bandejão, fogão industrial, geladeira, mesas compridas | as bandejas, as cubas, o buffet, o relógio, a TV no suporte, as luminárias |
| galpão (`:1014-1061`) | porta-pallet, bancada, armário, tambores, caixas, pneu, carrinho, quadro elétrico | o pallet e o cone emprestados, o carrinho plataforma, a escada, a talha, a mancha de óleo, o extintor, as luminárias |
| oficina e mecânica (`:1107-1129`, `:1273-1312`) | bancada, pilhas de pneus, prateleira, quadro elétrico, carrinho, macaco, tambor, compressor, motor | a mancha de óleo, os galões emprestados, as baterias, a talha, a escada, o extintor |
| lavanderia e cabeleireiro (`:1132-1179`) | balcão, máquinas, banco, cestos; bancadas com espelho e cadeiras, secador, espera | as roupas no chão, o varal, o lavatório, o ventilador |
| agência e caixas (`:1197-1267`) | organizadores de fila, cadeiras de espera, mesas dos gerentes, arquivos, gaveteiros | a longarina, a cadeira de diretor (o gerente), a cadeira fixa (o cliente), o relógio, o extintor, o split, o rack; a cena do assalto |
| feira (`:1318-1343`) | lixo, sacos, caixas, engradados, cadeiras de plástico, carrinho | o botijão (o pastel), o carrinho de pipoca |
| estação e rodoviária (hoje escritório: `Ambiente.java:103`) | a receita do escritório | a ESPERA (nova): a longarina, o guichê, o relógio, a TV no suporte, as malas, o orelhão |
| hangar, armazém, galpão da cidade (`Ambiente.java:114-116`: sem ambiente) e as bases militares (sem interior: doc 14, linha 27) | só os guardados (a bancada, o tambor) | o hangar e o armazém pela receita do galpão; o ALOJAMENTO do quartel (o catre ou o beliche, o armário de aço, a caixa militar), a sala de rádio |

### B5. As cenas raras e a regra que as mantém raras

| cena | onde | o que muda | chance |
|---|---|---|---|
| a sala saqueada | escritório, delegacia, agência e caixas, sala de controle | os arquivos viram o ARQUIVO_REVIRADO, os papéis em 30% a 50% do chão livre, as cadeiras tombadas | 4% dos cômodos de 16+ |
| o cômodo barricado | sala e quarto da casa, escritório pequeno, loja | o sofá, o guarda-roupa ou a mesa tombados contra uma porta de dentro (nunca a única: o cômodo de 2 portas ou mais, `Comodos.java:47-48`), o colchão em pé na janela | 1,5% |
| o teto caído | os cômodos com o buraco no teto (`Comodos.java:22-24`, `242`) | debaixo do buraco, o entulho e os móveis tombados e gastos | metade dos buracos: o estrago já é raro |
| o abrigo | igreja, pátio da escola | os bancos e as carteiras nas paredes, os colchões em fileira, as caixas, as malas, os galões e a mesa dobrável emprestados | 3% das igrejas e escolas; no máximo 1 por cidade |
| o acampamento | quarto, sala, quitinete | o colchão, a mochila, as latas, os livros, a caixa militar | 1% das casas |
| a casa fechada | sala, quarto | os móveis cobertos, as caixas de papelão, nenhum lixo | 2% das casas |
| o jantar interrompido | cozinha, restaurante, refeitório | a mesa posta, as cadeiras arrastadas (giradas), as panelas | 3% |
| a última rodada | bar | as garrafas e os copos em todas as mesas, cadeiras tombadas, cacos | 5% dos bares |
| a triagem | recepção do hospital | as macas e as camas em fileira na recepção, o soro, os biombos | 8% dos hospitais; no máximo 1 por cidade |
| o assalto | agência e caixas | os malotes no chão, a fila derrubada, a fileira de furos no vidro dos caixas (A4) | 10% dos bancos |
| a sala intacta | sala de aula, escritório | tudo inteiro e alinhado, nada tombado, nenhum papel | 1%; no máximo 1 por cidade |
| o saque | mercado, farmácia, loja de roupa (como a vendinha de hoje, 12%: `Interiores.java:37`) | prateleiras gastas, gôndolas tombadas, os remédios e as roupas no chão | 6% |

**A regra:** (1) a chance pequena por cômodo elegível, com o sal das cenas (fora do sorteio de hoje); (2) no máximo uma cena por prédio; (3)
as raríssimas (o abrigo, a triagem, a sala intacta) com o teto por cidade: entre os prédios elegíveis da planta, só o de menor dado; (4) a
medida: o `InterioresTest` conta as cenas em 200 prédios de cada tipo e reprova a taxa fora de metade a dobro do alvo; a autoauditoria
(item 8 do pedido) relata quantas por cidade e por 10 km de rua.

### B6. O que já se repete hoje (para o pente fino)

1. O parquinho é sempre o trio balanço, escorregador e gangorra na mesma disposição (`Interiores.java:2473-2497`): sortear 1 a 3 de 5.
2. Todo tampo é igual (o monitor, o abajur) e a sala pequena do escritório é sempre a ilha da mesa com a giratória (`Interiores.java:380`).
3. O banheiro tem 3 itens; a cozinha não põe o armário de cozinha; a estação e a torre de controle são escritórios (`Ambiente.java:103`); a
   administração e a revista do presídio ficam vazias; as bases militares não têm interior.

## Parte C — o plano de obra

### C1. Os nomes reservados e os donos (a lição da Lona)

A regra (a mesma do estudo dos veículos): um dono por bloco, o mod mais baixo que precisa pô-lo (Ruínas, Carros, decoração; a decoração lê os
dois e ninguém a lê, doc 14, linha 39); um desenho só por objeto real.

| nome | dono | quem mais usa | o risco |
|---|---|---|---|
| `vidraca`, `vidraca_fume`, `VidroQuebravel`, `QuebraDoVidro`, `VidroNaConstrucao` | a frente do vidro (Ruínas) | a decoração lê o estágio | o `Estabelecimentos.vidraca` (o método) tem o mesmo nome: só confunde, não colide |
| `CACOS_DE_VIDRO` (a camada no chão) | Ruínas, criada pela frente do lixo (onda 1) | o vidro (os cacos ao pé da janela, onda 2), a decoração (empréstimo) | as duas frentes criarem cada uma o seu |
| o lixo espalhado (sacola, jornal, garrafa, lata) | a frente do lixo, na `Mobilia` | a decoração parte 2 usa nos cômodos; os carros publicam a mancha | a parte 2 criar "garrafas" de novo (há `GARRAFAS_QUEBRADAS` e a variante da mesa de bar) |
| a lixeira de casa, a caçamba | proposta: Ruínas (estudo dos veículos) | — | a parte 2 só tem o `CESTO_DE_PAPEL`, o de dentro |
| a mala | Carros (`BlocosCarros.java:31`, o `BlocoMiudo`) | a decoração empresta | a parte 2 criar a sua |
| o varal, os galões, o catre, a mesa dobrável, a caixa militar, o cone, o cavalete, o pallet, a luminária de teto | Ruínas (já existem) | a decoração empresta | a parte 2 copiar |
| a rede elétrica (o poste, o fio, o transformador, o medidor) | a frente da rede (onda 1) | — | a parte 2 não cria quadro elétrico novo (já há) |
| o orelhão | a combinar: a decoração (calçada, como o `LixoNasRuas`) ou as Ruínas (`Sinalizacao`) | — | dois lugares de rua |
| a ordem do `Mobilia` (os novos entram no fim, `Mobilia.java:13`) e a lista do `lab/gera_decoracao.py` | um dono por onda | o `BlocosDaDecoracaoTest` confere os arquivos pelo enum | duas partes acrescentarem no fim ao mesmo tempo: reservar a ordem no plano |
| o tipo novo de prédio de cada frente (a subestação da cidade, o aterro) | a frente que o cria | a linha no `Ambiente.POR_NOME`, no mesmo commit (o `InterioresTest` reprova o tipo sem linha) | a decoração quebrar no main |

### C2. Os arquivos de cada parte

- **O vidro (Ruínas):** novos `bloco/VidroQuebravel.java`, `cidade/QuebraDoVidro.java` (os pontos, a tabela, a escolha), `cidade/VidroNaConstrucao.java`
  (as janelas e os padrões), os testes `QuebraDoVidroTest` e `VidroNaConstrucaoTest`, e o gerador `lab/gera_vidro.py` (as texturas, os modelos,
  os blockstates, os loots e a prévia ampliada). Mudam: `BlocosRuinas.java` (112-124, 158-159 e a lista de 327-332), `Construcao.java` (259-262,
  312-315, 361), `industria/ObrasDaIndustria.java:215-216`, `estrada/ObrasDoMetro.java:154-155`, `estrada/Mobiliario.java:254`,
  `client/DevilsDenRuinasClient.java:24`, `lab/gera_texturas.py` (os 3 de antes saem: 899-929, 1000-1021, 1430-1451); os docs 08 e 14 (o vidro).
- **A decoração, parte 2:** `Mobilia.java` (os 62 no fim e os conjuntos `passavel`, `semColisao`, `precisaDoDeCima`, `madeira`), `Ambiente.java`
  (DIRETORIA, SALA_DE_REUNIAO, AREA_DE_SERVICO, CONSULTORIO, CENTRO_CIRURGICO, ESPERA, ALOJAMENTO, ADMINISTRACAO, REVISTA, PARLATORIO; a
  linha da ESTACAO e da TORRE_DE_CONTROLE), `Interiores.java` (as receitas e o pós-passe com o sal novo), `Comodos.java` (a altura do teto e a
  célula sem teto por cômodo), `Mobiliar.java` (a variante, o y + 1, o teto, o empréstimo), `bloco/BlocoMovelComVariante.java` (novo),
  `BlocosDaDecoracao.java`, `lab/gera_decoracao.py` (os 62 modelos e as 29 aparências), `lab/gera_texturas_decoracao.py` (uns 20 materiais
  novos aos 76 de hoje), os testes (`InterioresTest`, `BlocosDaDecoracaoTest`, `PreviaDosInterioresTest`), o `IrNaDecoracao` do devilsden_dev
  (a vitrine passa de 122 para 184), o roteiro `mods/dev/roteiros/decoracao-5.txt` (mundo novo) e o doc 14.

### C3. O tamanho, o custo e o corte

| parte | código | arquivos gerados | custo (pela tabela da memória [[estimar-custo-antes]]) |
|---|---|---|---|
| o vidro inteiro | ~800 a 1.000 linhas de Java (o bloco ~220, as duas contas ~400, os escritores ~50, os testes ~300) e ~350 de Python | ~200 | um trio pesado com prévias e uma revisão: 1,6 a 2,3 M tokens, 4 a 6 h |
| o vidro, o corte | sem a emenda das janelas (só os 9 pontos de dentro) e sem a cena da fileira | ~130 | um trio: ~1,1 a 1,6 M, 3 a 4 h |
| a decoração, parte 2 inteira | ~1.500 a 2.000 linhas de Python (os modelos), ~600 a 900 de Java (o pós-passe, as capacidades, as receitas), ~300 de testes | ~600 a 700 (os modelos nos 3 estados e as variantes, as texturas, os blockstates) | 3 partes em fila (as capacidades e G1 e G2; G3 e G4; G5 a G7 e as cenas), um trio cada: 3,3 a 4,8 M, 8 a 12 h |
| a decoração, o corte | as capacidades VAR, CIMA, TETO e EMP; os 15 blocos de prioridade A; as variantes A; 3 cenas (a sala saqueada, o teto caído, a última rodada) | ~200 | um trio: ~1,6 M, 3 a 4 h |

As duas frentes não tocam nos mesmos arquivos (o vidro nas Ruínas e no `lab/gera_vidro.py`; a decoração no mod dela e nos dois geradores
dela): correm em paralelo. O que as liga é só o `CACOS_DE_VIDRO` (da onda 1) e, depois, a leitura do estágio pela decoração. Os testes de tempo
que falham com a máquina carregada (`QuedasNaMetropoleTest.oCusto`, `QuedaNaMetropoleTest.oCusto`, `AvioesBaseTest`) não são das duas partes.

### C4. Em aberto (perguntas ao dono)

1. A opção B: menos janela vazia (o vão vira vidro quebrado), mudando o hash dos desenhos de propósito?
2. Segurar o botão quebra mais (um golpe a cada meio segundo), ou só o clique conta?
3. A fileira de furos de tiro no banco, na delegacia e no presídio: entra ou é forte demais?
4. O berço vazio no quarto de criança: entra?
5. O orelhão: na calçada e na praça? De quem é o lugar da rua (C1)?
6. Os números da tabela do golpe, das cenas e das raridades são do agente: o dono revisa nas fotos, no mundo novo.

Vizinhos: [[14-a-decoracao]] · [[08-cidades-e-estradas]] · [[01-capitulo-1-ambientacao]]   Origem: [[nada-com-cara-de-padrao]] · [[loot-overhaul-futuro]] · [[props-junto-dos-veiculos]]
