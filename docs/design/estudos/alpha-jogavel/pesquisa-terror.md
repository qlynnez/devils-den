# O desenho do terror: a criatura que caça de noite, o ritmo, o atordoamento e a trapaça

atualizado: 19/11/2026
cobre: a pesquisa (os mods de terror do Minecraft, os jogos, a ciência do medo e do som) e as faixas de parâmetros para a criatura do vírus noturno da Alpha jogável — a frequência, a perseguição, o atordoamento, os avisos, os lugares seguros, a trapaça no Minecraft, a variedade e o som

> Relatório da frota de planejamento (só leitura). **FATO** = lido no código do jogo 1.20.1 (`python lab/fonte_mc.py`), no projeto
> ou numa página citada pela URL. **PROPOSTA** = ideia do agente, para o dono decidir. Nenhum número de PROPOSTA foi medido no jogo:
> todos são faixas iniciais, e o número medido no jogo vale sobre o da lista ([[medido-no-jogo-vale]]). As opiniões de jogadores no
> Reddit não puderam ser abertas (os espelhos falharam em 19/11/2026); o que se diz sobre "o que assusta e o que irrita" vem de
> críticas, páginas e FAQs dos mods, e de desenvolvedores.

## 0. Em uma página (PROPOSTA, apoiada nas seções 2 a 9)

1. **Um diretor e uma criatura**, como em Alien: Isolation: o diretor (o jogo) sabe onde o jogador está e decide o ritmo; a
   criatura só sabe o que ouve e vê. O diretor mede a intensidade do jogador (como o de Left 4 Dead) e manda a criatura para o
   "bastidor" depois do pico.
2. **A noite tem orçamento**: a noite de céu limpo dura ~9,1 min reais (FATO, seção 1.3). Por noite: 4 a 8 sinais, 1 a 3 vultos,
   0 a 2 caçadas (em média 1 a partir da 3ª noite), cada caçada com 20 a 60 s de perseguição ativa (teto de 90 s) e 90 a 180 s de
   bastidor depois.
3. **Aviso sempre antes do golpe**: pistas de som ou do ambiente pelo menos 5 s antes de a criatura chegar a menos de 16 blocos; ela
   nunca nasce à vista nem a menos de 16 blocos; ao sair do chão leva 3 a 7 s, sem tomar dano (como o Warden).
4. **Quase imortal, com atordoamento em degraus**: a luz na mão a faz recuar (1 a 2 s e guarda distância); o dano acumulado a derruba
   (4 a 8 s); o dano grande a derruba e a enterra (15 a 30 s); o fogo a faz fugir e sumir (45 a 120 s); o sol a enterra até a noite
   seguinte. A mesma causa repetida na mesma noite rende menos (−25% a cada vez), e há janela sem novo atordoamento (8 a 15 s).
5. **A velocidade na medida da fuga**: 5,0 a 5,8 blocos/s na caçada (o jogador corre a 5,612 e corre pulando a 7,127), um bote de
   7 a 7,5 blocos/s por 1 a 1,5 s, e de 30 a 50% mais lenta na luz. Correr gasta comida: o loot de comida vira o fôlego da noite.
6. **A luz ajuda e não garante**: a luz fixa impede o surgimento ali, mas não a passagem; a partir da 5ª noite a criatura apaga 1 a 3
   luzes no caminho, com aviso. **O lugar seguro** é um cômodo coberto com calor que queima combustível (2 a 6 min por carga). A
   fogueira do jogo nunca apaga (FATO): se o calor dela repelir, ela vira abrigo infinito — pergunta ao dono.
7. **A trapaça tem resposta do mundo**: escala paredes, atravessa o chão mole, não entra em barco nem carrinho, força portas com tempo
   e som, rasteja em vãos de 1 bloco, não morre de queda nem sufoca, não fica parada levando flechas. Tudo com aviso e com limite.
8. **A noite piora com as noites**: na 1ª e na 2ª só sinais e vultos; na 3ª e na 4ª a primeira caçada; da 5ª à 7ª as portas de madeira
   cedem e as luzes apagam; da 8ª em diante pode haver duas. Ao morrer, a noite seguinte é mais calma (anti-espiral).
9. **Nunca a mesma criatura**: 8 eixos de forma, voz e andar, com as constantes da família (preta, fosca, úmida, foge da luz e do
   calor); a nova criatura difere em pelo menos 3 eixos de cada uma das últimas 20 a 30 que o jogador viu. A variedade se mede numa
   prancha de silhuetas, como a da decoração.
10. **O som é a informação**: três camadas pela distância (longe, médio, perto), o silêncio antes da caçada (o vento cai), a voz de
    cada criatura com aspereza (modulação de 30 a 150 Hz) e não linearidades, e legendas vagas.

## 1. O pedido e o chão do projeto (FATO)

### 1.1 O que o dono pediu e o que a lore diz

- **O pedido** (`docs/design/03-alpha-jogavel.md:34-56`): a criatura só à noite, caçando o jogador; sem dormir; nascer "não tão rara,
  mas não tão comum", medido para dar terror; não morre de vez, só fica atordoada e volta; fraqueza ao fogo, ao calor e à luz do sol;
  formas bizarras, sem padrão, nunca a mesma criatura duas vezes. O objetivo do jogador na Alpha: sobreviver às noites (`:81-82`).
- **A lore** (`docs/lore/02-o-virus-noturno.md:30-41`, intocável): o vírus é muito sensível ao calor e à luz (o sol, as lanternas,
  qualquer luz); as criaturas só saem à noite, se enterram e se escondem nas estruturas; não têm consciência nem memória; toda preta,
  não necessariamente humanoide, o tronco quebrado, a cabeça girada, vários braços; um som de filme de terror; persegue até infectar.
- **A proposta do Trailer 3** (`docs/video/trailer-03-fora-das-cidades.md:137-157`, proposta do agente para o cinema; o dono não
  escolheu entre os blocos e o orgânico e "vale a proposta", `:365-366`): blocos
  pretos, foscos e úmidos; 4 a 6 braços com articulações demais; o volume muda entre uma aparição e outra; sem olhos que brilham; a luz
  da lanterna a fere, ela recua e se encolhe. A regra do trailer: "a luz protege, o escuro caça" (`:85-86`).

### 1.2 O jogo hoje

| fato | onde |
|---|---|
| Nenhum mob nasce: os biomas têm as listas de spawn vazias, e o mixin corta phantom, patrulha, gato, cerco e mercador | `mods/terra/src/main/resources/data/devilsden_terra/worldgen/biome/ermo_de_pedra.json:23-32`; `mods/terra/src/main/java/com/devilsden/terra/mixin/SemMobsComunsMixin.java:25-32` |
| O phantom (a insônia) já está cortado, então proibir o sono não traz phantoms; no jogo puro eles viriam com 72.000 ticks (3 dias) sem dormir | `SemMobsComunsMixin.java:25`; `PhantomSpawner.java:56` |
| Os biomas mantêm o som de caverna do jogo (`ambient.cave`, `tick_delay` 6000): um alarme falso que já existe | `ermo_de_pedra.json:10-15` |
| Sem água gerada (o balde do loot funciona), sem minérios (a exceção é o minério de ferro empobrecido), Nether desligado (sem poção de visão noturna, sem glowstone) | memória: [[agua-nao-gerada]], [[sem-minerios-por-enquanto]], [[nether-desligado]] |
| Lagos de lava na superfície do ermo e o lago de magma radioativo | `ermo_de_pedra.json:43-47` |
| Nenhum item de luz nosso: as luzes ao alcance do jogador são as do jogo (a tocha dá 14, a fogueira acesa dá 15) | `Blocks.java:1131-1134`; `Blocks.java:5711-5721` |
| A fogueira do jogo não apaga sozinha (não tem tique aleatório; só apaga com água ou pá) | `CampfireBlock.java:182` (`dowse`) |
| O isqueiro tem 64 usos | `Items.java:809` |
| O projeto já roda sistemas por tique de mundo e salva o estado com o mundo (o clima: a Agenda em `devilsden_clima.dat`) | `mods/atmosfera/src/main/java/com/devilsden/atmosfera/evento/Eventos.java:66`; `EstadoDoClima.java:8-12` |
| O molde do jogo para um "gerador de fora do bioma" é o `CustomSpawner` (o do phantom tenta a cada 60 a 120 s) | `PhantomSpawner.java:21-82` (`:40`); `MinecraftServer.java:342` |

### 1.3 O relógio da noite (FATO, calculado do código)

`Level.isDay()` é `skyDarken < 4` (`Level.java:359-365`); o `skyDarken` sai da hora e da chuva (`Level.java:582-587`,
`DimensionType.java:139-143`). Refeita a conta em Python com as mesmas fórmulas:

| tempo | `isDay()` falso | duração real |
|---|---|---|
| céu limpo | 12.542 a 23.459 | 10.919 ticks ≈ **9,1 min** |
| chuva | 12.009 a 23.991 | ≈ 10,0 min |
| tempestade com trovão | **o dia inteiro** | — |

Consequências: a regra "só à noite" não pode usar `isNight()`, senão a criatura sai de dia na tempestade; e o sol do jogo
(`Mob.isSunBurnTick`, `Mob.java:1390-1401`) só queima com `isDay()`, céu à vista e sem chuva. O jogo nasce os monstros só com luz de
bloco 0 no Overworld (`Monster.java:95-103`, `DimensionTypes.java:29`): o jogador do Minecraft já acredita que tocha em todo canto é
segurança.

### 1.4 O jogador e a velocidade (FATO)

- Anda a 4,317 blocos/s, corre a 5,612, corre pulando a 7,127 em média (https://minecraft.wiki/w/Sprinting).
- Só corre com a fome acima de 6 (`LocalPlayer.java:999`, `FoodConstants.java:12`); correr gasta 0,1 de exaustão por metro e o pulo
  correndo 0,2; 4,0 de exaustão tiram 1 ponto de comida (`FoodConstants.java:8,22,27`). Uma fuga de 30 s correndo (~170 m) gasta ~17
  de exaustão: ~4 pontos de comida quando a saturação acabou.
- **A velocidade de um mob cresce com o quadrado do atributo**: o `Mob.setSpeed` põe o mesmo valor no movimento para a frente
  (`Mob.java:500-503`), amortecido por 0,98 (`LivingEntity.java:2546`). Na conta (chão comum, regime): blocos/s ≈ 43,2 × s², com
  s = atributo × modificador. Confere: o zumbi (0,23) dá 2,3 blocos/s; o Warden lutando (0,3 × 1,2, `Warden.java:173-180`,
  `WardenAi.java:47`) dá ~5,6, a corrida do jogador.

| blocos/s | s (atributo × modificador) |
|---|---|
| 3,4 | 0,281 |
| 5,0 | 0,340 |
| 5,6 | 0,360 |
| 6,0 | 0,373 |
| 7,5 | 0,417 |

### 1.5 Os precedentes do próprio jogo (FATO)

| o que | número | onde |
|---|---|---|
| O Warden não entra em barco nem carrinho | `canRide` devolve falso | `Warden.java:158-161` |
| Sem dano enquanto sai do chão ou se enterra | — | `Warden.java:150-156` |
| Sai do chão em ~134 ticks (6,7 s); se enterra em 100 ticks (5 s), depois de 1.200 ticks (60 s) sem perturbação | — | `WardenAi.java:49-53` |
| O estrondo sônico: começa a até 15 blocos na horizontal e 20 na vertical, 60 ticks de duração, 40 de espera, 10 de dano | atravessa blocos | `SonicBoom.java:22-24,43,77`; o wiki: só quando não alcança o alvo, ignora a armadura (https://minecraft.wiki/w/Warden) |
| A raiva: 0 a 150, hostil em 80, cai 1 por segundo, +35 por vibração | o medidor de ameaça do jogo | `AngerLevel.java:9-11`; https://minecraft.wiki/w/Warden |
| A Escuridão do Warden: 13 s a cada 6 s, num raio de 20 blocos | reduz o brilho escolhido pelo jogador | https://minecraft.wiki/w/Warden; `LightTexture.java:100-102,157-159` |
| O aviso antes do Warden: o nível de alerta 0 a 4, sobe no máximo a cada 200 ticks (10 s), desce 1 a cada 12.000 ticks (10 min) e é dividido entre os jogadores a até 16 blocos | o "medidor do grupo" | `WardenSpawnTracker.java:29-33,44-55,63-88` |
| O zumbi quebra a porta de madeira só no Difícil, em 240 ticks (12 s) | — | `Zombie.java:82-83`; `BreakDoorGoal.java:10` |
| A aranha sobe parede (navegação de escalada) | — | `Spider.java:73,86,115` |
| O caminho custa até FOLLOW_RANGE × 16 nós | o alcance pesa no servidor | `PathNavigation.java:59` |
| O jogo some com o monstro a mais de 128 blocos na hora, e a mais de 32 ao acaso depois de 30 s parado; no Pacífico, some com todos | o diretor tem de controlar | `Mob.java:676-700`; `MobCategory.java:7,21` |
| O barco embarca qualquer ser vivo que não é jogador; o carrinho em movimento também | a trapaça clássica | `Boat.java:321-338`; `AbstractMinecart.java:345-356` |
| O gancho para proibir o sono existe na Fabric API 0.92.12 | `ALLOW_SLEEPING` | `EntitySleepEvents.java:64` (fabric-api) |

## 2. Os mods de terror do Minecraft

"Dweller" é o nome do gênero (as criaturas que espreitam: Cave Dweller, The Man From The Fog e as variações), e há mods com o nome.
Nenhum deles entra no pack: a criatura é nossa ([[ambientacao-e-a-base]]: mods próprios); servem de referência. A maioria é Forge; as
licenças variam (MIT, ARR).

| mod | loader, versão, licença, alcance | o que faz | frequência | contrajogo | lição |
|---|---|---|---|---|---|
| **Cave Dweller** (conceito de Gargin) e os forks (Evolved, de Cadentem; Reforked; o port Fabric de Thiov) | o original: Forge, 461 mil downloads; Evolved: Forge/NeoForge 1.18.2 a 1.20.1, MIT, 545 mil; há port Fabric 1.20.1 (MIT) | espreita fora da vista nas cavernas escuras (luz 0, fundo do mundo); antes do bote, chiados e respiração; anda errático, rasteja em vão de 1×1, escala; quebra portas | cronômetro de **5 a 10 min**, com **40%** de chance de esperar **20 min**; silêncio depois de cada aparição; só no subsolo (y ≤ 40 no Reforked); os valores do original (480 a 1080 s; ruídos a cada 100 a 180 s) só num fórum: **não confirmado** | ~60 de vida, pode morrer; fugir à superfície várias vezes a deixa enraivecida, e aí ela ignora o sol | o som que já existia ganhou sentido; o cronômetro com folga; a punição para a fuga repetida |
| **Cave Dweller "reimaginado"** (Valk & Naz) | Forge 1.20.1, ARR, 11 mil | quando te vê, encara e dá um som de aviso; segundos depois, trava em você e carrega; rastreia longe, atrás de pedra | ajustável por comando | sair da caverna | o aviso em dois tempos (encarar, depois atacar) |
| **The Man From The Fog** | Forge 1.19.2 a 1.20.1, ARR; **18,7 milhões** no CurseForge | observa de longe na neblina e se aproxima se ignorado; olhar para ele o faz sumir ou atacar; persegue | "a cada noite ou duas" por padrão (`spawn_rate`: frequente, normal, rara); **perseguição de 400 a 1000 ticks (20 a 50 s)**; some a 30 blocos (`vanish_distance`); escala; Escuridão; susto de tela; quebra blocos (na 1.3, os de dureza ≤ 2 na perseguição, via busca) | luz e abrigo (o FAQ) | o mais popular do gênero é raro (1 noite em 2) e de perseguição curta |
| **From The Fog** (o Herobrine) | Forge e Fabric 1.20 a 1.20.1 (datapack/mod) | não ataca quase nunca: observa (atrás da árvore, ao pé da cama, pela janela), constrói, **rouba tochas, apaga velas, troca a luz**, passos sem dono | começa depois de **3 dias** por padrão | imortal, sem vida; some quando chegam perto | mudar o mundo do jogador assusta sem matar; apagar a luz é sinal forte |
| **The Knocker** (M_Productions) e **Door_Knocker** | Knocker: Forge 1.20.1 (via busca); Door_Knocker: Forge/NeoForge 1.19.2 a 26.3, MIT | Knocker: um perseguidor humano que te segue e pode visitar enquanto você dorme (via busca). Door_Knocker: só som de batida na porta (2 a 8 s, 8 variantes) e, 10% das vezes, a porta abre rangendo | Door_Knocker: de noite a cada **12.000 a 24.000 ticks (10 a 20 min)**, até 48 blocos | — | a porta é o lugar do medo; som sem monstro já funciona |
| **Don't Go Out (Dweller)** (SilverMistDev) | Forge 1.20.1, ARR, 8,2 mil (14/11/2026) | um ser sem pele, 3,5× a altura do jogador; anda de quatro, quebra o que está no caminho | **escala por noite**: 1 a 2 só observa e recua quando visto; 3 a 4 chega perto, bate na porta, anda no telhado; 5 a 6 caça e você não dorme; **7+ a porta não segura**; mais de 15 eventos (as tochas apagando uma a uma em direção ao jogador; passos que param quando você para) | ficar dentro; agachar no escuro e não se mexer; a luz te entrega | a escalada por noites e o aviso de quebra de blocos na primeira entrada |
| **Midnight Lurker** (Voxla) e o port **Fabricated** | original Forge 1.20.1; Fabricated: Fabric 1.20.x e 1.21.1, MIT, 64 mil | estágios de insanidade (7); o neutro observa; o hostil persegue e, se não te pega, se teleporta embora; disfarces; sustos | contagem de insanidade de **5, 10, 20 ou 30 min**; **perseguição de ~1 min (ou ~2 min)**; dormir pausa a insanidade | alguns só se atordoam, com espera até o próximo ataque | o teto de perseguição e o atordoamento com espera |
| **Sanity: Descent Into Madness** | Forge 1.20.1 (um fork Fabric só no 1.21.1, via busca) | a sanidade cai e vêm as alucinações | taxas ajustáveis | — | sanidade é outra frente; o Amnesia mostra o risco (seção 3.9) |
| **IA contra a trapaça**: Smart Evil Mobs (1.12.2), Hostile AI (Forge 1.20.1), ZomBuild, Mob Madness | — | Smart Evil Mobs: com o jogador no pilar, os mobs **recuam, se escondem e esperam ele descer**; Hostile AI: **só cavam quando não há caminho**, com dias de cerco marcados; ZomBuild cava até o jogador enterrado; Mob Madness faz pilar e ponte | — | — | a resposta ao pilar e ao buraco já foi tentada; esperar no escuro é a mais justa |

**O que assusta** (com a fonte):
- a antecipação e a incerteza mais que o golpe (Frictional, lições 3 e 7; Grupe e Nitschke, seção 8.1); o som que avisa (Cave Dweller,
  os passos do Mr. X, as batidas na porta);
- ser observado por algo que some quando você olha (The Man From The Fog, From The Fog, Don't Go Out nas noites 1 e 2);
- o mundo mudando: as luzes apagando, os passos que imitam os seus, a porta que abre sozinha (Don't Go Out, From The Fog, Door_Knocker);
- a criatura que parece aprender (Alien: Isolation, seção 3.2).

**O que irrita:**
- o susto de tela em série: perde o efeito rápido (discussão em r/justgamedevthings); há mods que deixam desligar as imagens de susto
  (Face of Horror) e o Midnight Lurker tem chaves para o susto e o som do susto;
- o surgimento "barato", sem aviso, e o teleporte com susto (comentários na página do remake de The Man From The Fog na ModBay);
- a morte repetida sem saída: o medo vira frustração (as críticas do Alien: Isolation, seção 3.2; Frictional sobre a morte);
- a presença demais e longa demais (Alien: Isolation "fica tempo demais");
- a destruição de construções sem limite (o Don't Go Out avisa na primeira entrada; o The Man From The Fog tem a chave `break_blocks`);
- a regra que o jogador descobre que quebra (os cães do Penumbra que não alcançavam o jogador em cima de uma caixa, Frictional);
- a criatura "sem graça" (o Cave Dweller Reimagined nasceu porque o original parecia simples demais).

## 3. O que os jogos ensinam

### 3.1 Left 4 Dead: o diretor (FATO, a apresentação de Michael Booth, Valve, 2009)
- A **intensidade do sobrevivente** sobe com o dano recebido (proporcional), ao cair, ao ser puxado da borda e quando um infectado morre
  perto (inversamente à distância); **decai para zero com o tempo, mas não decai enquanto há infectados atacando** (slide 80).
- Os modos: **Build Up** (ameaça cheia até o pico) → **Sustain Peak** (mais **3 a 5 s**) → **Peak Fade** (ameaça mínima até a
  intensidade baixar e a briga acabar) → **Relax** (ameaça mínima por **30 a 45 s** ou até avançarem) (slide 81). No Relax: nada de
  hordas nem especiais novos; os chefes não obedecem ao ritmo (slide 82).
- **O imprevisível estruturado**: as hordas a cada **90 a 180 s** (Normal), atrás do grupo (75% delas); 20 a 30 infectados; os especiais
  nascem onde ninguém vê; os chefes (Tank, Witch e "nada") são embaralhados e **não se repetem em seguida** (slides 64-74).
- **"O algoritmo ajusta o ritmo, não a dificuldade"** (slide 92).
- https://cdn.fastly.steamstatic.com/apps/valve/2009/ai_systems_of_l4d_mike_booth.pdf

### 3.2 Alien: Isolation: o diretor que sabe e o alien que procura (FATO)
- Dois níveis: o diretor sempre sabe onde estão o jogador e o alien e, de tempos em tempos, aponta a região; o alien precisa achar o
  jogador pelos sentidos (ouve passos, tiros; tem raios curtos atrás de si). A árvore de comportamento passa de 100 nós (36 ramos na
  raiz); há pelo menos 12 configurações do alien.
- **O medidor de ameaça (menace)** sobe mais rápido com o alien perto e quando o jogador o vê ou ouve; no limite, o alien vai para o
  **bastidor** (os dutos), onde só se ouve. Os projetistas ajustam a espera, o tempo até o pico e quantas ameaças cabem em cada
  "palco". O número do tempo fora: **não confirmado**.
- **Os comportamentos se destravam** quando o jogador escapa repetidamente do mesmo jeito (procurar nos armários, entrar nos dutos):
  parece aprender. Não dependem das mortes do jogador.
- **O lança-chamas**: acima de um limite, força o recuo; o alien lembra dos encontros com o fogo e muda de tática (silvos, emboscada pelo
  duto, flanco). Volta "logo" (sem número oficial).
- **Abrir portas, armários e dutos não faz barulho**: a ação básica não é punida. Tiros e pancadas chamam muito mais que passos.
- O que irritou: a campanha ficou longa porque a IA era fraca no começo do desenvolvimento e o conteúdo foi esticado (o roteirista Dion
  Lay, 06/10/2025); as críticas dizem que fica tempo demais e que a repetição gasta o medo.
- https://www.gamedeveloper.com/design/the-perfect-organism-the-ai-of-alien-isolation ·
  https://www.gamedeveloper.com/design/revisiting-the-ai-of-alien-isolation ·
  https://spilled.gg/alien-isolation-writer-admits-game-ran-too-long-xenomorph-ai-wasnt-scary-enough-development ·
  https://www.pcgamesn.com/alien-isolation/runtime ·
  https://www.yahoo.com/tech/review-terrifying-alien-isolation-overstays-its-99517303859.html

### 3.3 Dying Light: a noite, os Volatiles e a luz UV (FATO)
- A noite dura **7 min (420 s)** e o dia ~64 min no Normal (citando o wiki e o IMDb). Os Volatiles só caçam à noite; ao amanhecer
  fogem para o escuro e a perseguição acaba.
- A perseguição tem **4 níveis**, cada um com mais perseguidores; acaba no lugar seguro (as lâmpadas UV, que os infectados não cruzam),
  ao quebrar a linha de visão por tempo suficiente (mais lento nos níveis altos), ao amanhecer ou com distração (bombinhas). A lanterna
  UV atordoa por alguns segundos e empurra o bote.
- A noite paga o risco: experiência de Poder e Agilidade em dobro, um bônus ao amanhecer (~10.000 pontos de sobrevivente, perdido se
  você dorme no abrigo), itens raros só à noite. A cama dos abrigos pula a noite.
- https://orbispatches.com/gaming-faq/how-long-is-night-time-in-dying-light · https://segmentnext.com/dying-light/volatiles ·
  https://www.gamepressure.com/dyinglight/day-and-night-cycle/z3724f · https://www.gamepressure.com/dying-light-2/chase-how-to-end/z6f49c

### 3.4 Resident Evil 2 (remake): o Mr. X (FATO)
- Não morre na delegacia; com dano bastante cai de joelhos e fica **~30 s** antes de voltar a procurar; derrubá-lo gasta munição.
- Não entra nas salas seguras (a maioria das salas com máquina de escrever); os **passos atravessam as paredes e dizem a distância**.
  O modo Assistido corta a velocidade dele pela metade.
- https://www.giga.de/spiele/resident-evil-2/tipps/resident-evil-2-kann-man-mr.-x-toeten-sichere-orte-und-verstecke/ ·
  https://vandal.elespanol.com/en/resident-evil-2-remake/resident-evil-2-remake-how-to-escape-mr-x-and-stop-him-chasing-you.html ·
  https://steamcommunity.com/app/883710/discussions/0/1743358239841743820

### 3.5 SCP: Containment Breach e Lethal Company: o monstro de regra (FATO)
- O SCP-173 só se move quando ninguém o vê; o piscar é obrigatório (o medidor esvazia). O SCP-096 é dócil até alguém ver o rosto dele.
  https://en.wikipedia.org/wiki/SCP_%E2%80%93_Containment_Breach
- Lethal Company: o Bracken, quando visto chegando, recua de costas; visto vezes demais, persegue quem o parou (o wiki); os guias
  falam em ~2 s de olhar (via busca, não confirmado). O Coil-head só anda quando ninguém o vê e, segundo os guias, não morre e só se
  atordoa por pouco tempo (via busca). https://lethalcompany.wiki.gg/wiki/Bracken ·
  https://primagames.com/gaming/how-to-defeat-coil-head-in-lethal-company
- Lição: a regra aprendida dá o "jogo" ao jogador; se a regra é a mesma sempre, vira tarefa (Frictional, lição 2).

### 3.6 The Forest e Project Zomboid: a escalada e o barulho
- The Forest (comunidade, **não oficial**): no começo os canibais observam de longe e recuam quando vistos; a agressividade sobe com os
  dias e não desce; à noite patrulham mais agressivos. https://steamcommunity.com/app/242760/discussions/0/522728814711759309 ·
  https://theforest.fandom.com/wiki/Talk:Cannibals
- Project Zomboid (FATO): a opção de qual período os zumbis ficam "ativos" (dia ou noite) e os eventos que atraem zumbis (tiros longe;
  o helicóptero, padrão uma vez, entre os dias 6 e 9) ficam na seção do "diretor sádico"; o barulho tem raio em blocos.
  https://pindrop.gg/project-zomboid/sandbox-settings ·
  https://www.bisecthosting.com/blog/project-zomboid-helicopter-event-guide-frequency-tips-settings ·
  https://pzfans.com/surviving_the_helicopter_event_in_project_zomboid_build_41_vs_build_42

### 3.7 Darkwood: a noite no abrigo (FATO, wiki da comunidade)
- A noite vai das 20h às 8h: cada hora leva ~22,5 s, a noite inteira ~**4,5 min**. Quem não está num abrigo com o forno aceso é
  caçado (nascem criaturas para isso). Dentro, as barricadas (móveis, tábuas, armadilhas) e as criaturas tentando entrar. Ao amanhecer,
  o jogo salva e os corpos somem.
- https://breezewiki.discard.no/darkwood/wiki/Time

### 3.8 7 Days to Die e Don't Starve: a noite pior e o fogo que acaba (FATO)
- 7 Days to Die: a Lua de Sangue a cada **7 dias** (padrão), das 22h às 4h do jogo; a força segue o estágio do jogo.
  https://7daystodie.wiki.gg/wiki/Blood_Moon_Horde
- Don't Starve: a escuridão (Charlie) só ataca no escuro total e pode apagar luzes; a fogueira dura **2 min 15 s** sem lenha, no máximo
  **4,5 min**, e acaba de vez; o fogo de pedra dura **3 a 6 min** e reacende. Segundo o wiki da comunidade, o primeiro ataque vem 5 a 10
  s depois de entrar no escuro, com aviso antes (não confirmado na página aberta).
  https://dontstarve.wiki.gg/wiki/Campfire · https://dontstarve.wiki.gg/wiki/Charlie_(Night_Monster) ·
  https://dontstarve.fandom.com/wiki/Grue

### 3.9 Amnesia (Frictional Games) (FATO)
- **A sanidade** (Thomas Grip, 27/08/2014): cai no escuro, ao ver monstros e com eventos; nasceu da ideia de o escuro ser o inimigo. Os
  problemas: dependia do brilho do monitor; uns jogadores nem notavam, outros ficavam presos em sanidade baixa e o jogo ficava quase
  impossível; acabou virando ambiente. https://www.gamedeveloper.com/design/game-design-deep-dive-i-amnesia-i-s-sanity-meter-
- **The Bunker** (2023): a Fera não morre (só no fim, com o cenário); o tiro a espanta e ela volta **"alguns minutos"** depois; o
  barulho a chama; com o gerador ligado ela quase não sai das paredes nos cômodos acesos (só com barulho alto perto); o combustível tem
  medidor e relógio de bolso; os itens mudam a cada partida.
  https://commonsensegamer.com/can-you-kill-the-monster-in-amnesia-the-bunker-and-how-to-avoid/ ·
  https://gameranx.com/features/id/467193/article/amnesia-the-bunker-generator-system-explained/ ·
  https://gamingbolt.com/amnesia-the-bunker-will-avoid-linearity-and-evolve-differently-with-each-playthrough
- **As 9 lições** (Grip, 2019): o medo é desagradável e precisa de dose; **o jogador trabalha contra você** (procura a fraqueza para se
  sentir seguro: os cães do Penumbra no alto da caixa); sustos sozinhos não fazem um jogo de terror; o mecanismo divertido demais tira o
  medo; o mundo tem de parecer real (o defeito descoberto mata o medo); **mantenha vago** (poucos estados visíveis).
  https://frictionalgames.blogspot.com/2019/10/9-years-9-lessons-on-horror.html
- O SOMA ganhou um modo sem ataques dos monstros depois das queixas (precedente para o Pacífico).
  https://pcgamer.com/frictional-on-designing-somas-new-monster-free-safe-mode
- No Difícil do The Dark Descent, os monstros andam mais rápido, batem mais forte, procuram por mais tempo, e a música de perigo some
  (via busca). https://en.wikipedia.org/wiki/Amnesia:_The_Dark_Descent

## 4. As faixas de parâmetros

Cada linha: a referência (FATO, com a fonte das seções 1 a 3) e a faixa PROPOSTA para a Alpha. "N" é a noite contada no mundo.

| # | parâmetro | referências (FATO) | PROPOSTA para a Alpha |
|---|---|---|---|
| 1 | a janela da noite | céu limpo 12.542 a 23.459 (9,1 min); a tempestade é "noite" o dia todo (1.3); Dying Light 7 min; Darkwood 4,5 min | o diretor usa o relógio (12.542 a 23.459), não o `isNight()`; nada começa antes de 13.000 (~23 s de crepúsculo); nenhuma caçada nova depois de 22.500 (~48 s antes do sol); o sol encerra a caçada em curso |
| 2 | o primeiro sinal da noite | From The Fog só no 3º dia; Don't Go Out só observa nas noites 1 e 2 | 30 a 90 s depois do anoitecer (N1-N2: 60 a 150 s) |
| 3 | os sinais (som, porta, luz, rastro) | L4D: hordas a cada 90 a 180 s; Door_Knocker: 10 a 20 min; o som de caverna do jogo: ~5 min de escuro (6000 ticks) | 4 a 8 por noite, um a cada 45 a 120 s ao acaso; até metade ambíguos; no máximo 1 alarme falso a cada 2 a 3 min |
| 4 | os vultos (vista de longe) | The Man From The Fog some a 30 blocos ou ataca; o Bracken recua quando visto | 1 a 3 por noite, a 24 a 64 blocos, visível 2 a 8 s; some quando olhado por 1 a 2 s ou quando a luz o pega |
| 5 | as caçadas por noite | The Man From The Fog: 1 noite em 2; Cave Dweller: 5 a 10 min, 40% de 20 min; Don't Go Out caça da 5ª noite em diante | N1: 0; N2: 0 ou 1 (≤ 30%, curta); N3-N4: 1 em 60 a 70% das noites; N5+: 1, e 2 em 20 a 30% das noites; ≥ 150 a 240 s entre o fim de uma e o começo da outra |
| 6 | o aviso antes do contato | Warden sai do chão em 6,7 s; Don't Starve 5 a 10 s (wiki, não confirmado); o Cave Dweller reimaginado encara e avisa antes | ≥ 5 s de pista antes de ela chegar a < 16 blocos; ≥ 2 s visível ou audível perto antes do 1º golpe; sair do chão leva 3 a 7 s, sem tomar dano |
| 7 | a perseguição ativa | The Man From The Fog 20 a 50 s; Midnight Lurker ~60 s (ou ~120 s) e vai embora; Dying Light: quebrar a visão | 20 a 60 s, teto de 90 s; perde o jogador sem linha de visão por 6 a 12 s e a ≥ 20 a 32 blocos; procura 15 a 45 s no último ponto; depois, bastidor |
| 8 | o bastidor depois do pico | L4D Relax 30 a 45 s (jogo de ação); Alien manda aos dutos; Warden se enterra com 60 s de calma; a Fera volta em minutos | 90 a 180 s sem caçada (sinais leves valem) |
| 9 | a velocidade | o jogador 5,612 correndo, 7,127 pulando; o Warden lutando ~5,6 (1.4) | caçada 5,0 a 5,8 blocos/s (s ≈ 0,34 a 0,365); bote 7 a 7,5 por 1 a 1,5 s (s ≈ 0,40 a 0,417); na luz −30 a −50%; subindo parede 2 a 3 blocos/s |
| 10 | quantas ao mesmo tempo | L4D: chefe sozinho; Dying Light: bandos nos níveis 3-4; Midnight Lurker tem chave para várias | por jogador: 1 caçando; +1 espreitando a partir da N5; 2 caçando só da N8 em diante, nunca as duas a < 24 blocos ao mesmo tempo; no servidor, teto de 2 por jogador, e um grupo a < 16 blocos divide um só medidor (como o do Warden) |
| 11 | onde ela nasce | L4D nasce fora da vista; o phantom 20 a 34 blocos acima; a lore: se enterram e se escondem nas estruturas | 24 a 64 blocos, fora do cone de visão, em luz de bloco 0, de preferência no chão mole ou dentro de uma estrutura; nunca a < 16 |
| 12 | o medidor de intensidade | L4D (1.3); a raiva do Warden 0 a 150, hostil em 80, −1/s | 0 a 100: +2 por ponto de vida perdido; +10 ao vê-la a < 16; +1/s em caçada; +15 num quase-golpe; −1,5/s sem criatura a < 32 e sem caçada; ≥ 70 = pico: segura 3 a 5 s e encerra a caçada |
| 13 | o golpe | Warden: 30 de dano e espera de 18 ticks; a armadura do loot precisa valer | 3 a 6 de dano por golpe no Normal, a armadura conta; 1 golpe a cada 1 a 1,5 s; 4 a 7 golpes para matar sem armadura; a "infecção" é pergunta ao dono |
| 14 | as portas | zumbi: madeira em 12 s, só no Difícil; Don't Go Out: da 7ª noite a porta não segura | N1-N4: só bate e arranha; N5+: madeira cede em 8 a 15 s, depois do som; ferro 30 a 60 s ou nunca; alçapão e portão 4 a 8 s; vidro 1 a 2 s |
| 15 | o lugar seguro | Darkwood: forno aceso; Dying Light: UV; Mr. X: salas seguras; Don't Starve: 2 a 6 min de fogo; Bunker: combustível e relógio | cômodo sem céu à vista (o "debaixo de teto" da Atmosfera) com calor que queima combustível a ≤ 6 a 8 blocos: ela não entra, fica fora (arranha, bate); 2 a 6 min por carga, guarda no máximo ~1 noite |
| 16 | a luz fixa | luz de bloco > 0 já impede monstro do jogo; From The Fog e Don't Go Out apagam luzes | impede o surgimento ali, não a passagem; ela não para na luz ≥ 8; da N5 em diante apaga 1 a 3 luzes no caminho, com o som antes; nunca as do lugar seguro |
| 17 | a luz na mão | Dying Light: a UV atordoa por segundos; o trailer: ela recua do feixe; Don't Go Out: a luz te entrega | ela fica a ≥ 4 a 6 blocos de quem segura uma luz e circula, esperando; mas a luz carregada a céu aberto é vista de 48 a 64 blocos |
| 18 | o sol | Dying Light: ao amanhecer fogem; Warden se enterra em 5 s | às 23.459 todas se enterram em 3 a 6 s; exposta ao sol direto, atordoamento máximo e se enterra (ou morre: pergunta ao dono) |
| 19 | a escalada entre noites | Don't Go Out (1-2, 3-4, 5-6, 7+); The Forest; From The Fog (3 dias); 7DtD (7 dias); Rankin (8.1): o hábito se instala mais rápido a cada ciclo | a tabela da seção 5.3 |
| 20 | a morte e o renascer | Frictional: depois da 1ª morte o jogador relaxa; o Alien frustra com mortes repetidas | 20 a 40 s sem caçada depois de renascer; a noite seguinte a uma morte sobe a escalada um nível a menos |
| 21 | a dificuldade do jogo | L4D: o ritmo, não a força; Amnesia Difícil: monstros procuram por mais tempo e sem a música de perigo; RE2 Assistido: metade da velocidade; o Cave Dweller no Pacífico só faz sons | Pacífico: só sinais e vultos; Fácil: caçadas −30% e atordoamentos +30%, −10% de velocidade; Normal: a base; Difícil: a escalada um nível à frente e a busca +50% |

## 5. O ritmo da noite: o diretor (PROPOSTA)

### 5.1 Os dois níveis
- **O diretor** (servidor, um por jogador, estado salvo com o mundo como a Agenda do clima): sabe onde o jogador está, conta as noites,
  guarda a intensidade, o medidor de presença, as últimas criaturas vistas e os truques que o jogador usa. Roda no tique do mundo (o
  gancho que o projeto já usa, `Eventos.java:66`) ou como `CustomSpawner` (o molde do phantom).
- **A criatura** (a entidade): só sabe o que ouve (passos correndo, quebrar bloco, briga) e o que vê no escuro. O diretor só a "aponta"
  para a região, nunca para o bloco exato (como o Alien).

### 5.2 Os estados
`CALMA → SINAIS → ESPREITA → CAÇADA → PICO (3 a 5 s) → RECUO (bastidor 90 a 180 s) → SINAIS ... → AMANHECER (todas se enterram)`.
- Da CAÇADA ao RECUO: pelo pico de intensidade (≥ 70), pelo teto de 90 s, pelo atordoamento grande, pelo fogo, ou quando ela perde o
  jogador (6 a 12 s sem vê-lo, a ≥ 20 a 32 blocos, e a busca de 15 a 45 s acaba).
- **O medidor de presença** (o "menace" do Alien): soma o tempo em que ela está a < 12 blocos e à vista; passou de 20 a 40 s numa
  caçada, o diretor a recolhe mesmo sem pico (a presença demais cansa).
- **O barulho chama**: quebrar bloco, brigar, correr; **saquear não faz barulho** (abrir gaveta e porta-malas é a ação central do jogo,
  como abrir armário no Alien).

### 5.3 A escalada entre noites

| noites | o que existe | o que muda para o jogador |
|---|---|---|
| N1-N2 | sinais e 1 a 2 vultos longe; na N2, uma aproximação (observa a 16 a 24 blocos e foge da luz ou do olhar); caçada curta só em ≤ 30% da N2 | aprende que há algo, e que a luz e o olhar contam |
| N3-N4 | 1 caçada (60 a 70% das noites); bate e arranha as portas; escala | a fuga, o abrigo, a comida para correr |
| N5-N7 | 1 a 2 caçadas; a porta de madeira cede; apaga luzes no caminho; +1 espreitando | o abrigo com calor e combustível vira necessidade |
| N8+ | podem ser duas; a seleção contra o truque mais usado (seção 8.4) | não há truque que valha toda noite |
| a cada 7 noites (opcional) | uma noite pior, como a Lua de Sangue | o marco da semana |

### 5.4 Uma noite N4 de exemplo (9,1 min)
- 0 s: o crepúsculo; o vento cai 6 a 12 dB em 2 a 4 s; um estalo longe (~60 blocos).
- 60 a 120 s: um sinal (uma porta rangendo numa ruína a 30 blocos).
- ~150 s: o vulto no telhado a 32 blocos, some quando olhado.
- 240 a 300 s: o silêncio; passos que param quando o jogador para; ela sai do chão a 24 blocos (3 a 7 s de terra rachando); a caçada.
- +30 a 50 s: o jogador quebra a visão ou acende fogo; o recuo de 90 a 150 s.
- 420 a 480 s: batidas na parede do abrigo.
- 500 a 546 s: sem caçada nova; ao sol, o som dela se enterrando longe e a marca "noite 4 sobrevivida" (o alívio, como o bônus do
  amanhecer de Dying Light e o salvar do Darkwood).

## 6. O atordoamento (PROPOSTA)

| causa | efeito | duração | depois | precedente (FATO) |
|---|---|---|---|---|
| luz na mão a ≤ 8 blocos | recua e se encolhe, sem dano | 1 a 2 s, e guarda ≥ 4 a 6 blocos | 8 a 12 s sem novo recuo pela luz | a lanterna UV de Dying Light; o trailer |
| dano acumulado (~20 a 30 em ≤ 5 s) | cai e se contorce | 4 a 8 s | volta à caçada; no 3º do mesmo encontro, vai ao bastidor | o Coil-head se atordoa por pouco (via busca); os Lurkers atordoáveis do Midnight Lurker |
| dano grande (≥ 40 em ≤ 5 s, ou explosão) | cai e se enterra | 15 a 30 s, e o bastidor de 60 a 120 s | — | o Mr. X: ~30 s de joelhos |
| fogo e calor (pegar fogo, entrar no fogo, flecha em chamas, isqueiro) | grita, foge e se enterra | some 45 a 120 s | a cada repetição na mesma noite −25% (mínimo 20 s) | o lança-chamas do Alien (recuo e memória); a Fera volta em minutos |
| sol direto | queima e se enterra | até a noite seguinte | — | os Volatiles ao amanhecer; `Mob.isSunBurnTick` |

Regras: a mesma causa não atordoa de novo por 8 a 15 s (contra o atordoamento em série com isqueiro, que tem 64 usos e pede ferro);
nenhum atordoamento a mata; o dano nunca zera a vida (a vida dela é a barra de atordoamento). Os números dependem do dano das espadas
do loot (outra frente).

## 7. A trapaça no Minecraft e a resposta justa

| trapaça | o jogo puro (FATO) | a resposta (PROPOSTA) | precedente |
|---|---|---|---|
| subir num pilar | o zumbi não alcança; o Warden usa o estrondo através dos blocos | ela escala (navegação de aranha); se o pé do pilar é terra, areia ou cascalho, ela o derruba; se é duro, recua ao escuro e espera embaixo (o jogador desce um dia: a fome) | `Spider.java:73-115`; Cave Dweller e The Man From The Fog escalam; Smart Evil Mobs espera |
| cavar um buraco e fechar | mob não cava | ela atravessa o chão mole (a lore: se enterram) a 1 a 2 blocos/s, com som de terra; o bloco duro (pedra, concreto, metal) não, ou 20 a 40 s com barulho; sem calor dentro, ela espera na saída e arranha | Hostile AI só cava sem caminho; ZomBuild cava |
| barco ou carrinho | embarcam qualquer ser vivo não jogador | `canRide` falso, como o Warden | `Warden.java:158-161`; `Boat.java:321-338` |
| porta fechada | zumbi só no Difícil, 12 s | bate e arranha antes; força com o tempo da linha 14 da seção 4 | `BreakDoorGoal.java:10`; Don't Go Out |
| vão de 1 bloco, laje, rastejar | o mob grande não passa | ela rasteja (o corpo muda), 50% mais lenta; a caixa de colisão da caçada ≤ 0,9 de largura | Cave Dweller (1×1) |
| cerca, muro, escada | o mob comum para | escala | — |
| vidro | — | quebra em 1 a 2 s | The Man From The Fog quebra dureza ≤ 2 (1.3, via busca) |
| tocha em todo canto | luz > 0 impede monstro | a luz impede só o surgimento, não a passagem; nas noites altas ela apaga luzes no caminho, com aviso | `Monster.java:95-103`; From The Fog; Don't Go Out; a escuridão do Don't Starve apaga luzes |
| a fogueira do jogo | nunca apaga sozinha, luz 15 | só conta como calor que repele se o dono quiser; a proposta: o calor que repele queima combustível (nosso braseiro, ou a do jogo passa a apagar em 3 a 6 min) | `CampfireBlock.java:182`; Don't Starve |
| fosso de lava ou fogo | — | ela não atravessa e espera; o fosso pede baldes raros: abrigo caro (pergunta ao dono: a lava conta?) | a lore: os vulcões serão abrigo, "para outro momento" |
| flechas de longe, do alto | o mob fica parado levando | o dano só enche o atordoamento; com o atirador fora de alcance, ela se enterra e reaparece por outro lado | o Warden, sem alvo válido e sem nova perturbação, se enterra depois de 60 s (`WardenAi.java:53,190-202`) |
| queda, sufocar, cacto | o mob toma dano | imune a queda, sufocar e espinho; o vazio do mundo a remove | `Entity.java:1129`, `LivingEntity.java:1500` (onde sobrescrever) |
| laço, nome, poção | o nome segura o mob | `canBeLeashed` falso; o nome não a prende (o diretor a recolhe ao amanhecer); poção quase não há (sem Nether) | `Mob.java:1229` |
| isqueiro em série | — | a janela de 8 a 15 s e o −25% por repetição | seção 6 |
| sair do jogo no meio | — | o diretor salva o estado e retoma na volta | a Agenda do clima |
| brilho no máximo, mod de "fullbright" | o brilho é do cliente | o terror é do servidor (a luz dos blocos, o som); perto da caçada, pulsos de Escuridão como os do Warden, que cortam o brilho escolhido, respeitando a opção de acessibilidade do jogo | `LightTexture.java:100-102,157-159`; o Amnesia e o brilho do monitor |
| dormir | pula a noite | o dono proíbe; o gancho existe; os phantoms já estão cortados | `EntitySleepEvents.java:64`; `SemMobsComunsMixin.java:25` |
| o jogo apagar a criatura | some a > 128 blocos e ao acaso a > 32; no Pacífico, some | o diretor controla quando ela sai (`removeWhenFarAway` falso; o bastidor e o amanhecer a recolhem) | `Mob.java:676-700` |

**Os princípios de justiça** (PROPOSTA, cada um com a referência):
1. Avisar antes de ferir (o Warden saindo do chão; os passos do Mr. X; os sons do Cave Dweller).
2. Nunca nascer à vista nem a menos de 16 blocos (L4D; Cave Dweller).
3. Sempre um contrajogo (luz, fogo, quebrar a visão, abrigo) e nenhum que seja absoluto e barato (Frictional, lição 2).
4. A criatura obedece às regras que o jogador vê; nada de atravessar parede dura nem teleportar na frente dele (Frictional, lição 6).
5. Mudar o ritmo, não a força (L4D, slide 92).
6. Depois do pico, o bastidor (L4D; Alien).
7. Não punir a ação central (saquear não faz barulho, como no Alien).
8. A morte não pode virar rotina (graça ao renascer; a noite seguinte mais calma).
9. Quebrar com limite: portas, vidro e bloco mole; nunca derrubar as estruturas geradas, que são o produto do projeto.
10. O susto de tela é escolha do dono (as queixas de jogadores são contra a série de sustos); a proposta é que o susto venha do mundo.

## 8. A variedade que assusta: nunca a mesma criatura

### 8.1 A ciência (FATO)
- **O hábito** (Rankin e outros, 2009, as 10 características): a resposta enfraquece com a repetição; volta depois de uma pausa
  (recuperação espontânea); **mais frequência, hábito mais rápido**; estímulos fracos acostumam mais rápido e os muito fortes quase não;
  **o hábito é do estímulo**: um estímulo novo ainda provoca a resposta e até restaura a resposta ao velho; ciclos repetidos aceleram o
  hábito (por isso a escalada entre noites). https://pmc.ncbi.nlm.nih.gov/articles/PMC2754195
- **O medo na medida** (Andersen e outros, 2020, numa casa assombrada, 92 pessoas): a diversão em U invertido com o medo (moderado é
  melhor); a diversão acompanha as variações pequenas e rápidas do coração (de segundos), o medo as grandes e lentas.
  https://pmc.ncbi.nlm.nih.gov/articles/PMC7734554
- **A incerteza** (Grupe e Nitschke, 2013): a ansiedade vem da incerteza sobre a chance, a hora e a natureza da ameaça; o medo, da
  ameaça certa. Variar a hora e a forma sustenta a ansiedade da noite. https://pmc.ncbi.nlm.nih.gov/articles/PMC4276319/
- **O hábito nos jogos**: a resposta do corpo cai com o jogo repetido (o estudo de 2015 com jogos violentos).
  https://informahealthcare.com/doi/abs/10.1080/03637751.2014.971418

### 8.2 Como o monstro assusta (FATO)
- Noël Carroll (1990): o monstro de terror é **ameaçador e impuro**, viola as categorias; os caminhos: a **fusão** (o incompatível num
  ser só), a **fissão** (um que se divide), a **ampliação** (o repugnante gigante), a **massificação** (muitos juntos).
  https://proceedings.eurosa.org/2/batori2010.pdf ·
  https://filmfictionart.blogspot.com/2024/11/how-to-write-horror-notes-from-noel.html
- A lore já é Carroll: o vírus funde a pilha de corpos (fusão), se replica (fissão e massificação), cresce (ampliação).

### 8.3 O risco da "aveia" (FATO)
- Kate Compton: um milhão de objetos matematicamente únicos não importa se o jogador não os distingue (as 10.000 tigelas de aveia).
  https://emshort.blog/2016/09/21/bowls-of-oatmeal-and-text-generation/ ·
  https://pyrofoux.github.io/why-oatmeal-is-cheap/why_oatmeal_is_cheap_fdg2023.pdf
- No Man's Sky: os bichos variavam na aparência e repetiam o comportamento; a crítica disse que eram mais parecidos que diferentes.
  https://www.inverse.com/article/19939-no-man-s-sky-hello-games-pc-ps4-diversity-repetition · https://pcgamer.com/no-mans-sky-review
- L4D não repete o mesmo chefe em seguida; o Alien tem pelo menos 12 configurações (seção 3).

### 8.4 A proposta (PROPOSTA)
- **As constantes da família** (para o jogador reconhecer o perigo, o que é justiça): preta, fosca, úmida, não devolve a luz; foge da
  luz e do calor; só de noite; o mesmo "timbre de alarme" de base na voz (a aspereza, seção 9).
- **Os 8 eixos** (cada criatura sorteia um valor em cada; a forma vale para a silhueta, a voz e o andar):

| eixo | valores |
|---|---|
| tamanho | pequena (0,6 a 1,0 bloco, rasteja), humana (1,6 a 2,2), grande (2,5 a 3,5), enorme (4 a 6, rara: a ampliação) |
| postura e locomoção | de bruços; de quatro; ereta e quebrada; aranha de membros longos; arrasta-se pelos braços; anda no teto |
| membros | 2 a 9 braços; 0 a 6 pernas; assimetria esquerda e direita |
| cabeça | girada de 90 a 180°; de ponta-cabeça; sem cabeça; duas (a fissão); no tronco; várias bocas |
| matéria | lisa; com bolhas; rachada; com restos do mundo fundidos (roupa, capacete, pedaço de placa, carrinho de bebê: o catálogo da decoração vira a fusão) |
| voz | estalos molhados; respiração; gemido; grito áspero; a quieta (quase sem som); altura e ritmo próprios |
| andar | rápida e errática; lenta e inevitável; para e arranca; imita o jogador (os passos que param quando ele para) |
| hábito (o "sinal" dela) | gira a cabeça antes do bote; bate em portas; apaga luzes; sobe paredes; se enterra e brota |

- **A regra da distância**: o diretor guarda, por jogador, as últimas 20 a 30 criaturas vistas; a nova difere em ≥ 3 dos 8 eixos de cada
  uma delas, e em ≥ 2 dos eixos da silhueta (tamanho, postura, membros). Só com os valores da tabela, já são centenas de milhares de
  combinações, antes das variações contínuas (o tamanho exato, o ângulo, as cores do que está fundido).
- **O comportamento varia dentro de regras aprendíveis**: 4 ou 5 temperamentos (a que espreita, a corredora, a paciente, a barulhenta, a
  silenciosa), cada um com o sinal claro, como os monstros do Lethal Company.
- **A medida**, como a decoração aprovada ([[decoracao-aprovada-replicar]]: a lista, a variação medida, as fotos, a autoauditoria): uma
  prancha de silhuetas de 100 sementes; reprova o par que lê igual de longe (a aveia).
- **A seleção** (se o dono aprovar): a criatura não tem memória (a lore), mas o vírus muta; o diretor sorteia as próximas com mais peso
  para o traço que vence o truque que o jogador mais usou (a que escala contra o pilar, a que cava contra o buraco, a que flanqueia
  contra o fogo). É a "memória" do Alien posta no vírus, não na criatura. O fogo continua sendo fraqueza: muda o tempo, nunca a
  imunidade. É leitura do agente sobre a lore, que é do dono: pergunta.

## 9. O som do terror

### 9.1 O que o jogo faz hoje (FATO)
- O som cai **em linha reta até zero em 16 blocos** (ou 16 × volume quando o volume passa de 1; um som de alcance fixo pode ir mais
  longe): `SoundEvent.java:20-51`; `Channel.java:113-118` (o modelo linear do OpenAL). O jogo puro não tem eco, abafamento nem filtro pela
  distância: só o volume diz a distância.
- O "humor" da caverna: no cliente, a cada tique, um bloco ao acaso a até 8 blocos; no escuro total o medidor sobe 1/6000 por tique
  (~5 min); cheio, toca o som de caverna vindo do lado escuro e zera (`BiomeAmbientSoundsHandler.java:73-110`;
  `AmbientMoodSettings.java:19`). Os nossos biomas mantêm isso (1.2).
- O vento do Devils Den é nosso, um laço de 12 s, e as rajadas abafam a 40% debaixo de teto (`docs/arquitetura/07-a-atmosfera.md:95,
  115-118`).

### 9.2 O que a pesquisa diz (FATO)
- Dead Space: marcadores de medo no mundo e em cada inimigo mudam a música com a proximidade, até 4 camadas por marcador; sons soltos que
  mudam de altura e volume pelo espaço; os laços de ambiente encurtados para não serem decorados; o contraste entre o mais quieto e o
  mais alto. https://gameinformer.com/b/features/archive/2009/12/11/feature-noises-in-the-dark-exploring-the-sounds-of-dead-space.aspx
- Alien: Isolation: o som diz a distância e se o alien está no duto ou no mesmo nível (via busca: Audio Technology,
  https://audiotechnology.com/?p=29542; PC Gamer, 13/02/2015, https://www.pcgamer.com/the-audio-of-alien-isolation/).
- O Mr. X: os passos atravessam as paredes e dizem a distância (3.4).
- **A aspereza**: os gritos humanos ocupam a faixa de modulação de 30 a 150 Hz (a fala fica em 4 a 5 Hz); quanto mais áspero, mais
  perturbador e mais fácil de localizar; o alarme imita isso (Arnal e outros, 2015). https://www.eurekalert.org/news-releases/523014 ·
  https://archive-ouverte.unige.ch/unige:75898
- **As não linearidades**: os filmes de terror põem ruído, caos, sub-harmônicos e saltos bruscos de frequência nos momentos de medo,
  como os gritos de alarme dos animais (Blumstein e outros, 2010, 102 filmes). https://eprints.kingston.ac.uk/id/eprint/17660

### 9.3 A proposta para a criatura (PROPOSTA; o eco e a reverberação são de outra frente)
- **Três camadas pela distância**: longe (32 a 96 blocos, alcance fixo): um estalo, um uivo seco, abafado e com cauda longa; médio (16 a
  32): passos, chiados, o arrastar; perto (< 16): a respiração, os estalos molhados, os ossos. O diretor escolhe a camada pela distância
  real, como os marcadores do Dead Space.
- **O silêncio antes da caçada**: o vento e o humor de caverna caem 6 a 12 dB em 2 a 4 s quando uma caçada vai começar a < 32 blocos.
  É a pista do mundo, aprendível, e é a mesma ideia da fogueira do Trailer 3 (a música para, só a porta range).
- **A voz de cada uma**: o timbre de alarme comum (a aspereza de 30 a 150 Hz) e o resto próprio (altura, ritmo, a família de sons do
  eixo "voz"): o hábito é do estímulo (8.1).
- **Os alarmes falsos com orçamento**: no máximo 1 a cada 2 a 3 min, e nunca com o timbre de alarme da criatura, para o jogador não
  aprender a ignorar o aviso de verdade.
- **As legendas vagas** ("algo se arrasta", "estalos molhados"): o jogo tem legendas, e a vagueza é a lição 7 da Frictional.
- **Sem música de perseguição** fixa (o Midnight Lurker deixa ligar e desligar a dele; o Amnesia tira a música de perigo no Difícil):
  a proposta é o som do mundo.

## 10. Riscos

- **A repetição gasta o medo**: um diretor generoso demais vira o Alien que "fica tempo demais"; a escalada e o bastidor são a defesa,
  e os números precisam de teste com gente jogando.
- **A trapaça descoberta mata o medo** (Frictional): cada linha da seção 7 precisa de um teste no jogo; uma que falhe vira o "macete" da
  comunidade.
- **A aveia**: modelos diferentes nos números e iguais no olho; a prancha de silhuetas é obrigatória.
- **O escuro do cliente não é confiável** (o brilho, o "fullbright", o brilho do monitor que estragou a sanidade do Amnesia): o terror
  tem de ser do servidor.
- **A fogueira do jogo e a lava** viram abrigos infinitos se o calor repelir sem custo; a tempestade vira "noite" de dia se o diretor
  usar o `isNight()`.
- **O desempenho**: o caminho custa FOLLOW_RANGE × 16 nós; criaturas com modelo gerado por semente pesam na renderização; no servidor
  com vários jogadores, o teto por jogador importa.
- **Quebrar blocos** pode estragar as estruturas geradas, que são o produto do projeto: o limite tem de ser estreito.
- **A espiral da morte**: renascer de noite perto da criatura frustra; a graça ao renascer é a proteção.
- **A coerência dos textos públicos**: a descrição do Reel 01 diz que nenhuma criatura anda pelas terras
  (`docs/video/reel-01-devils-den.md:392`), e o plano antigo punha as criaturas no Fear The Reaper
  (`docs/video/02-nomes-e-legendas.md:19`); o pedido de 19/11/2026 as traz para a Alpha.
- **O tempo**: a criatura, o diretor e a variedade são a maior das quatro frentes; com o som e o loot, a calibração no jogo pode levar
  mais que a escrita do código.

## 11. Perguntas ao dono

1. **A pegada**: quando a criatura alcança o jogador, ela mata (dano até morrer) ou "infecta" (um estado que piora até o amanhecer ou
   até a cura)? A lore diz que ela não para até infectar.
2. **O sol**: só a expulsa (ela se enterra ao amanhecer) ou a destrói se ficar exposta?
3. **O calor**: inclui a lava, o magma e o fogo verde dos vulcões? Se sim, os vulcões já viram abrigo na Alpha (a ideia era "para outro
   momento").
4. **A fogueira do jogo** nunca apaga: o calor dela conta? Se contar, é abrigo infinito; a proposta é que só o fogo que gasta combustível
   repila.
5. **A tempestade**: a criatura pode sair de dia na tempestade com trovão (o jogo trata como noite)? A proposta: não, só pelo relógio.
6. **Quebrar**: ela pode quebrar o que o jogador construiu (madeira, vidro, terra) ou só forçar portas? E os blocos duros?
7. **A escalada entre noites** (calma nas noites 1 e 2, pior da 8ª em diante) e a noite mais calma depois de uma morte: valem?
8. **Quantas ao mesmo tempo**: 1 caçando e 1 espreitando, 2 caçando só da 8ª noite em diante?
9. **O Pacífico**: só sinais e vultos, ou nada?
10. **O susto de tela** (a imagem e o grito na cara): sim, não ou opcional? A proposta é o susto vir do mundo.
11. **A seleção** (as criaturas da noite seguinte "mutam" contra o truque mais usado pelo jogador): pode? É leitura do agente sobre a lore.
12. **O Fear The Reaper**: com a criatura na Alpha, ele muda de papel (por exemplo, a segunda fase do terror)?

## 12. Fontes

O código: `python lab/fonte_mc.py` (Minecraft 1.20.1 e Fabric API 0.92.12, Mojmap), nos caminhos citados. A web (consultada em
19/11/2026):

- https://cdn.fastly.steamstatic.com/apps/valve/2009/ai_systems_of_l4d_mike_booth.pdf
- https://www.gamedeveloper.com/design/the-perfect-organism-the-ai-of-alien-isolation
- https://www.gamedeveloper.com/design/revisiting-the-ai-of-alien-isolation
- https://spilled.gg/alien-isolation-writer-admits-game-ran-too-long-xenomorph-ai-wasnt-scary-enough-development
- https://www.pcgamesn.com/alien-isolation/runtime
- https://www.yahoo.com/tech/review-terrifying-alien-isolation-overstays-its-99517303859.html
- https://orbispatches.com/gaming-faq/how-long-is-night-time-in-dying-light
- https://segmentnext.com/dying-light/volatiles
- https://www.gamepressure.com/dyinglight/day-and-night-cycle/z3724f
- https://www.gamepressure.com/dying-light-2/chase-how-to-end/z6f49c
- https://www.giga.de/spiele/resident-evil-2/tipps/resident-evil-2-kann-man-mr.-x-toeten-sichere-orte-und-verstecke/
- https://vandal.elespanol.com/en/resident-evil-2-remake/resident-evil-2-remake-how-to-escape-mr-x-and-stop-him-chasing-you.html
- https://steamcommunity.com/app/883710/discussions/0/1743358239841743820
- https://en.wikipedia.org/wiki/SCP_%E2%80%93_Containment_Breach
- https://lethalcompany.wiki.gg/wiki/Bracken
- https://primagames.com/gaming/how-to-defeat-coil-head-in-lethal-company
- https://steamcommunity.com/app/242760/discussions/0/522728814711759309
- https://theforest.fandom.com/wiki/Talk:Cannibals
- https://pindrop.gg/project-zomboid/sandbox-settings
- https://www.bisecthosting.com/blog/project-zomboid-helicopter-event-guide-frequency-tips-settings
- https://pzfans.com/surviving_the_helicopter_event_in_project_zomboid_build_41_vs_build_42
- https://breezewiki.discard.no/darkwood/wiki/Time
- https://7daystodie.wiki.gg/wiki/Blood_Moon_Horde
- https://dontstarve.wiki.gg/wiki/Campfire
- https://dontstarve.wiki.gg/wiki/Charlie_(Night_Monster)
- https://dontstarve.fandom.com/wiki/Grue
- https://www.gamedeveloper.com/design/game-design-deep-dive-i-amnesia-i-s-sanity-meter-
- https://commonsensegamer.com/can-you-kill-the-monster-in-amnesia-the-bunker-and-how-to-avoid/
- https://gameranx.com/features/id/467193/article/amnesia-the-bunker-generator-system-explained/
- https://gamingbolt.com/amnesia-the-bunker-will-avoid-linearity-and-evolve-differently-with-each-playthrough
- https://frictionalgames.blogspot.com/2019/10/9-years-9-lessons-on-horror.html
- https://pcgamer.com/frictional-on-designing-somas-new-monster-free-safe-mode
- https://en.wikipedia.org/wiki/Amnesia:_The_Dark_Descent
- https://minecraft.wiki/w/Warden
- https://minecraft.wiki/w/Sprinting
- https://www.curseforge.com/minecraft/mc-mods/cave-dweller
- https://blog.curseforge.com/cave-dweller-minecraft-mod-frequently-asked-questions/
- https://modrinth.com/mod/cave-dweller-evolved
- https://github.com/Solarspire/Cave-Dweller-Reforked
- https://github.com/Thiov/cave_dweller-fabric
- https://modrinth.com/project/Ai4qOy4o
- https://www.curseforge.com/minecraft/mc-mods/cave-dweller-reimagined/files/all
- https://www.curseforge.com/minecraft/mc-mods/the-man-from-the-fog
- https://modrinth.com/mod/the-man-from-the-fog
- https://modrinth.com/mod/the-man-from-the-fog/version/TeH0POx3
- https://blog.curseforge.com/the-man-from-the-fog-mod-frequently-asked-questions
- https://blog.curseforge.com/from-the-fog-frequently-asked-questions/
- https://modrinth.com/datapack/from-the-fog
- https://www.curseforge.com/minecraft/mc-mods/the-knocker
- https://modrinth.com/mod/door_knocker
- https://www.curseforge.com/minecraft/mc-mods/dont-go-out
- https://www.curseforge.com/minecraft/mc-mods/the-midnight-lurker
- https://modrinth.com/mod/midnight-lurker-fabricated
- https://www.curseforge.com/minecraft/mc-mods/sanity-descent-into-madness
- https://www.curseforge.com/minecraft/mc-mods/smart-evil-mobs
- https://moddex.gg/mod/hostile-ai
- https://modrinth.com/mod/zombuild
- https://modbay.org/mods/page,1,9,4284-the-man-from-the-fog-remake.html
- https://redlib.hackliberty.org/r/justgamedevthings/comments/1qff7xn/devs_atmosphere_gamers_jumpscares_pls
- https://www.modpackindex.com/mod/76207/face-of-horror
- https://pmc.ncbi.nlm.nih.gov/articles/PMC2754195
- https://pmc.ncbi.nlm.nih.gov/articles/PMC7734554
- https://pmc.ncbi.nlm.nih.gov/articles/PMC4276319/
- https://informahealthcare.com/doi/abs/10.1080/03637751.2014.971418
- https://proceedings.eurosa.org/2/batori2010.pdf
- https://filmfictionart.blogspot.com/2024/11/how-to-write-horror-notes-from-noel.html
- https://emshort.blog/2016/09/21/bowls-of-oatmeal-and-text-generation/
- https://pyrofoux.github.io/why-oatmeal-is-cheap/why_oatmeal_is_cheap_fdg2023.pdf
- https://www.inverse.com/article/19939-no-man-s-sky-hello-games-pc-ps4-diversity-repetition
- https://pcgamer.com/no-mans-sky-review
- https://gameinformer.com/b/features/archive/2009/12/11/feature-noises-in-the-dark-exploring-the-sounds-of-dead-space.aspx
- https://audiotechnology.com/?p=29542
- https://www.pcgamer.com/the-audio-of-alien-isolation/
- https://www.eurekalert.org/news-releases/523014
- https://archive-ouverte.unige.ch/unige:75898
- https://eprints.kingston.ac.uk/id/eprint/17660

Vizinhos: [[../../03-alpha-jogavel]] · [[../../../lore/02-o-virus-noturno]] · [[../../../video/trailer-03-fora-das-cidades]]
