---
title: Ficha — Devils Den (o jar único com os nossos módulos)
atualizado: 06/12/2026
cobre: a ficha do nosso mod no pack: o jar único com os 8 módulos (jar-in-jar), a versão, o lado, as dependências, o que ele mexe no jogo (os mixins), os conflitos conhecidos e por que está no pack
---

# Devils Den (o jar único)

- **Nome e origem:** o nosso código, `mods/` deste repositório; na CurseForge, o projeto de mod "Devils Den Core" (preparado em
  20/11/2026, ainda não enviado: [[../curseforge/03-o-projeto-de-mod]]). O id do jar é `devilsden`.
- **Versão exata:** `devilsden-0.2.10+1.20.1.jar` (75,7 MB; o `mod_version=0.2.10` desde o 49º expresso, 06/12/2026: a versão de teste com o som da morte do anjo (o pedido 31 do 07-sons: o `anjo.morte` aponta os 4 `.ogg` nossos em vez do `block.stone.break` do jogo), **sem mixin novo**; a 0.2.9 veio do 47º expresso, 05/12/2026 (importada no perfil "Devils Den teste 20261205"): a versão de teste com os sons do ElevenLabs dos 4 mobs do Nether e das 3 criaturas novas (os pedidos 1 a 30 do 07-sons; o `assets/minecraft/sounds.json` das criaturas troca os sons do piglin, do bruto, do ghast, do hoglin e do wither skeleton, e os eventos `devilsden_criaturas:dragao.*`, `gargula.*` e `anjo.*` ganham os arquivos nossos; a morte do anjo segue com o `block.stone.break` do jogo), **sem mixin novo**; a 0.2.8 veio do 46º, 05/12/2026 (não importada), com a retexturização dos 4 mobs do Nether, do 44º expresso (o piglin e o bruto, o ghast, o hoglin e o wither skeleton, com modelos e texturas nossos sorteados pelo UUID), e as 3 criaturas novas, do 45º (as entidades nossas `devilsden_criaturas:dragao_deformado`, `gargula` e `anjo_adormecido`; o dragão posto pelo diretor do Nether das Ruínas, ~1 para cada 3 ghasts; as gárgulas e os anjos como entidades postas pela geração das Ruínas, sem mudar bloco, só em mundo novo), **sem mixin novo** (os arquivos de mixins iguais aos da 0.2.7: os renderizadores dos 4 mobs do jogo trocados pelo `EntityRendererRegistry` da Fabric API; a conferir com outro mod que também troque o renderizador do piglin, do bruto, do ghast, do hoglin ou do wither skeleton: vale o último registrado); a 0.2.7 veio do 42º, 03/12/2026, com as etapas 3, 4 e 5 do topo do Nether (o lampião: 30 min fixos, a luz 15, 11 na chama baixa e 0 apagado, reacende com a tocha acesa na mão, guarda o tempo ao pôr e tirar e cai de ~8% dos piglins, aceso; a noite: os mobs do Nether fogem para os abrigos, somem fora da distância, os pesadelos os caçam e os ghasts sobem e saem; o portal: só a obsidiana dos bosses o acende, entrar dá a vitória e o Nether real não carrega), **com mixins novos** (abaixo); o 40º e o 41º expressos caíram cada um num GameTest, consertados isolando os testes ([[../arquitetura/21-as-criaturas]], 4.16 e 11.7); a 0.2.6 veio do 39º, 02/12/2026, com a etapa 2 do topo do Nether (os mobs do Nether pelo diretor próprio das Ruínas: os piglins nas cidades, os hoglins fora delas, os wither skeletons no vulcão e os ghasts sobretudo no deserto; o piglin sempre hostil, sem troca e sem virar zumbi, pelo `piglin_safe` do tipo do ermo; o drop do piglin com as carnes cruas, o carvão e os gravetos, nunca obsidiana; a bolha de 100 blocos sem mob do Nether e a espada de madeira só na criação; o ghast sem fogo e sem quebrar bloco), **com mixins novos** (abaixo); a 0.2.5 veio do 38º, 02/12/2026, com a etapa 1 do topo do Nether, do 37º expresso (o tipo de dimensão `devilsden_terra:ermo`, só nos mundos novos; o céu vermelho por bioma; o ciclo 50/50 pela claridade; sem sol, lua, estrelas e nuvens), **com mixins novos** (abaixo); a 0.2.4 veio do 36º, 29/11/2026, com a B1 da rota nova, o jogo com menos memória (o mundo de antes solto no fim do servidor, pelo evento `SERVER_STOPPED` da Fabric API, sem mixin; os aviões de 409 para 38 MB); a 0.2.3 veio do 35º, 28/11/2026, com a J2 da jogabilidade (os assentamentos 30% maiores na área) e as frentes F3 e F6 da rota nova; a 0.2.2 veio do 34º, 28/11/2026, com a J1, a J3, a J4, a F1 e a B4; a 0.2.1 do 33º, 26/11/2026, e a 0.2.0 do 25º, 22/11/2026), montado pelo `lab/monta_modpack.py` do build verde do trem
  ([[../curseforge/01-o-pacote]]); Fabric, Minecraft 1.20.1.
- **O que tem dentro:** os 8 módulos, cada um com o próprio `fabric.mod.json`: o `devilsden_nucleo`, o `devilsden_terra`, o
  `devilsden_atmosfera`, o `devilsden_ruinas`, o `devilsden_carros`, o `devilsden_decoracao`, o `devilsden_criaturas` e o
  `devilsden_graficos` (só no cliente). O módulo dev nunca entra.
- **Lado:** ambos (cliente e servidor).
- **Depende de:** o Fabric Loader 0.19.5 ou mais novo, o Minecraft 1.20.1, o Java 17 e o Fabric API ([[fabric-api]]).
- **O que ele mexe:** registros novos (blocos, itens, entidades, biomas, sons, estruturas) e mixins em classes do jogo. Na Terra:
  o servidor sem o Nether (também o dedicado, desde 03/12/2026), o portal que só acende com a obsidiana dos bosses e a vitória ao entrar
  nele (desde 03/12/2026, a 0.2.7, a etapa 5 do Topo do Nether: o `PortalDosBossesMixin`, no `PortalShape`, um `@ModifyExpressionValue`
  nas 5 leituras do `FRAME`, com o `require = 5` como trava; o `PortalPeloFogoMixin`, um `@WrapOperation` no `BaseFireBlock.isPortal`; o
  `PortalSemPiglinZumbiMixin`, no `NetherPortalBlock.randomTick`, e o `PortalDaVitoriaMixin`, no `Entity.handleNetherPortal`, os dois um
  `@Inject` cancelável na cabeça; o `DedicadoSemNetherMixin`, no `DedicatedServer.isNetherEnabled`, a segunda trava no servidor
  dedicado; e o acessor `JogadorMudandoDeDimensaoAcessor`, do `ServerPlayer`; o `NetherDesligadoMixin` saiu, e antes dele o portal não
  acendia), o frasco que não enche nas águas contaminada e radioativa, os spawners do
  phantom, da patrulha, do gato, do cerco e do mercador desligados; desde 28/11/2026 (a 0.2.2), o ponto de nascer do mundo novo pela
  dificuldade (o `MinecraftServer.setInitialSpawn`, um `@Inject` cancelável na cabeça, só no mundo do Devils Den; ele põe a regra
  `spawnRadius` em 0 quando ela está no padrão); desde 02/12/2026 (a 0.2.6, a etapa 2 do topo do Nether), só no tipo
  `devilsden_terra:ermo`: o `PiglinSemTrocaMixin` (o `PiglinAi`: 4 `@Inject` canceláveis na cabeça, o `isWearingGold`, o `canAdmire`, o
  `wantsToPickup` e o `getBarterResponseItems`: o piglin sempre hostil, sem admirar nem pegar o ouro, sem troca) e o `GhastSemFogoMixin` (o
  `LargeFireball.onHit`, um `@WrapOperation` no `Level.explode`: a explosão sem fogo e sem quebrar bloco; o dano fica como o jogo); o
  `NascerPelaDificuldadeMixin` passou a marcar a bolha dos 100 blocos. Os três rodam no servidor e passaram na fumaça do jar de produção
  de 02/12/2026 (os 223 GameTests). A conferir com outro mod: um que também mexa no `PiglinAi` (a troca, o ouro) ou na explosão da
  bola de fogo. Desde 03/12/2026 (a 0.2.7, a etapa 4 do topo do Nether, a noite), só no tipo do ermo e no mob marcado pelo diretor: o
  `NoiteDoNetherPiglinMixin` e o `NoiteDoNetherHoglinMixin` (o `PiglinAi` e o `HoglinAi`: o `findNearestValidAttackTarget`, um `@Inject`
  cancelável no retorno, e o `wasHurtBy`, cancelável na cabeça: na fuga só fica o alvo permitido, e o pesadelo não é revidado), o
  `NoiteSemDespawnAoAcasoMixin` (o `Mob.checkDespawn`, um `@Redirect` no `RandomSource.nextInt`: o sorteio do despawn do jogo fica fora
  da fuga; o Pacífico e os 128 blocos ficam como no jogo) e os acessores `MetasDoMobAcessor` (as metas do `Mob`) e
  `QuedaDoQueFoiPegoInvoker` (o `Mob.dropCustomDeathLoot`). O lampião da etapa 3 é bloco e item nossos, sem mixin. Os da noite e os do
  portal rodam no servidor e passaram na fumaça do jar de produção de 03/12/2026 (os 262 GameTests). A conferir com outro mod: um que
  também mexa na IA do piglin ou do hoglin, no despawn do `Mob`, no `PortalShape` (se as 5 leituras mudarem, o jogo não abre) ou no
  portal do Nether. Na Atmosfera: a chuva no chão; no cliente, a neblina (o `FogRenderer`), o tremor (o
  `GameRenderer`), o céu nublado (o `ClientLevel`) e a música da noite (o `Minecraft`). Desde 02/12/2026 (a 0.2.5, a etapa 1 do
  topo do Nether), na Atmosfera: o `CicloMeioAMeioMixin` (o `LevelTimeAccess.getTimeOfDay`, um `@Inject` cancelável na cabeça: o
  ciclo 50/50, só no tipo `devilsden_terra:ermo`), o único dos novos que roda no servidor; e, só no cliente, o `CeuDoErmoMixin` (o
  `ClientLevel`: o brilho das estrelas e a cor do céu por bioma), o `SemAstrosMixin` (o `LevelRenderer.renderSky`, sem o sol e sem a
  lua), o `EfeitosDoErmoMixin` (o `DimensionSpecialEffects`: sem a cor do nascer do sol e sem as nuvens) e o `NeblinaDaNoiteMixin`
  (o `OverworldEffects.getBrightnessDependentFogColor`: a cor da neblina); o `CeuNubladoMixin` e o `NeblinaMixin` mudaram. **Os de cliente (o céu) só foram provados no cliente de desenvolvimento, não no jar
  de produção:** a fumaça de 02/12/2026 sobe só o servidor, que não carrega o cliente. A conferir com outro mod: um que também mexa
  na hora do dia, na cor do céu ou no desenho do sol e da lua (o Iris desenha o céu do jeito dele; a etapa 1 foi medida com e sem o
  shader). Nas Criaturas: o bloco posto, a
  fogueira, o ouvido do mundo (o `ServerLevel.gameEvent`), a navegação da aranha, o rastreio da entidade e, desde 21/11/2026, o
  evento de nível do servidor (o `ServerLevel.levelEvent`: um `@Inject` cancelável na cabeça, a quebra calada da silenciosa, que só
  desvia o 2001 dentro da zona dela; fora dela, o jogo segue igual); e, desde 22/11/2026, a colisão e o olhar da porta e do alçapão (o
  `PortaAbertaMixin` acrescenta ao `DoorBlock` e ao `TrapDoorBlock`, que no 1.20.1 não têm nenhum dos dois métodos próprios, o
  `getCollisionShape`, vazio só para a criatura e só na folha ENCOSTADA num vizinho de face cheia, a porta aberta no batente, o alçapão
  aberto contra a parede e a porta de lado fechada contra a parede do corredor, e o `getVisualShape`, que devolve a forma do jogo para
  todo mundo; a folha de través, a forma, o desenho, o caminho, o jogador e os outros bichos ficam como no jogo). A conferir com outro
  mod: um que também mexa na colisão ou no olhar dessas duas classes, e as portas de outros mods com a colisão própria (essas ficam fora
  do conserto, e a folha delas a segura). Desde 28/11/2026 (a 0.2.2), nas Criaturas: o pulso das luzes que apagam (o
  `ServerLevel.tickBlock`, um `@Inject` na cabeça para a tocha, a lanterna, a abóbora acesa e a chama baixa; o jogo segue depois),
  nenhum golem da abóbora no mundo do Devils Den (o `CarvedPumpkinBlock.trySpawnGolem`, cancelável) e, só no cliente, o mouse preso na
  cena do susto (o `MouseHandler.turnPlayer`, que descarta o giro do quadro enquanto a cena segura a câmera). A conferir com outro mod:
  um que também escolha o ponto de nascer, dê tique agendado à tocha ou mexa no giro do mouse. No núcleo, desde 22/11/2026, a interface `AtravessaPassagemAberta` (a marca do corpo que
  atravessa a passagem aberta gerada; a criatura a leva); nas Ruínas, a `PecaDaRua3` com o `getCollisionShape` (vazio só para esse
  corpo, na porta aberta e no vão da cabine da polícia, a `PAREDE_DA_CABINE`) e o `getVisualShape` (a forma do bloco para todo mundo):
  blocos nossos, sem mixin, e nada da geração mudou.
- **Conflitos conhecidos:** nenhum medido. A conferir na frente dos gráficos: o Sodium e o Iris contra a neblina e o céu da
  Atmosfera (o shader desenha a névoa e o céu do jeito dele).
- **Por que está no pack:** é o pack ([[ambientacao-e-a-base]], [[pedido-alpha-jogavel]]).

Volta para: [[00-catalogo]]
