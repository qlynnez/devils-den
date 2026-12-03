---
title: Topo do Nether, etapa 4 — a especificação (a noite: a fuga para os abrigos, o despawn fora da vista, os pesadelos contra os mobs do Nether)
atualizado: 03/12/2026
cobre: a especificação da etapa 4 da mudança de rota (à noite os 4 mobs do Nether fogem dos pesadelos para os abrigos: os prédios dos assentamentos, as cavernas, qualquer lugar coberto; o jogador vê os piglins correndo para dentro; fora do alcance de rastreio eles somem; os pesadelos atacam qualquer mob do Nether e seguem só de noite e afastados pela luz), escrita só com leitura e gravada pelo implementador com as decisões do agente e as correções dos críticos; o pedido é o 00-pedido.md (a seção A noite); a base é o ramo topo-e3; a implementação está no ramo topo-e4
---

> **A situação (03/12/2026, depois da revisão dos 3 críticos):** o código no ramo `topo-e4` (a base `topo-e3`), NÃO aprovado: as 15
> perguntas da seção 11 esperam o dono, e a régua do pânico (8.4) NÃO passou. Contada pela COORTE de 12.000 (os UUIDs; a revisão corrigiu
> o "61%" de antes, que usava a contagem do momento: o certo era 11 de 20, 55%), a 7ª rodada: dos 21 piglins a até 64 blocos, 61,9%
> abrigados em 12.600 e 71,4% em 13.000 (a régua: 80%), 3 fora do abrigo pelo estado fora os SEM_ABRIGO em 13.000 (a régua: 0), nenhum
> da coorte saiu do mundo; a mediana até abrigar 5,55 s passou. O "jogador VÊ os piglins entrando" NÃO está provado por imagem. Os 10
> GameTests passaram no cliente; o despawn e o amanhecer passaram; o desempenho passou na régua com os 59 vivos na base e na noite e com
> as criaturas (a tarde da noite), mas com 1 tique acima de 50 ms em 2 de 4 medidas, fora do condutor (vai ao dono); a caça à presa não foi
> vista matar no jogo. O "como funciona" e todos os números estão no [[../../../arquitetura/21-as-criaturas]], a seção 11 (11.7).
> **Os desvios do texto abaixo, medidos no jogo (03/12/2026):** (1) o despawn do jogo ao acaso (o `Mob.checkDespawn`, 1 em 800 por tique a
> mais de 32 blocos) esvaziava o bairro à noite DENTRO da distância de renderização (8 → 1 em 1.000 tiques): na fuga ele não roda (o
> `NoiteSemDespawnAoAcasoMixin`), e quem tira é só o despawn da noite (o texto da seção 5 dizia "o despawn do jogo continua"); (2) o piglin
> SEM_ABRIGO dentro da cidade anda 16 blocos para outro lado e busca de novo (o centro do povoado era a própria praça aberta, a 3.6); (3)
> o FUGINDO sem andar 0,5 bloco em 3 s desiste do lugar (o preso; a 3.1 só tinha os 30 s e o caminho sem alcance); (4) as injeções em
> dois mixins (o `NoiteDoNetherPiglinMixin` e o `NoiteDoNetherHoglinMixin`, um por classe alvo), não um `NoiteDoNetherMixin`; (5) o
> GameTest 5 com o capacete de ferro (o encaixe vazio garante a troca), não a espada. **Da revisão de 03/12/2026:** (6) o despawn do jogo segue,
> menos o SORTEIO (o mixin troca só o `nextInt(800)` do `Mob.checkDespawn`; o Pacífico e os 128 blocos ficam como no jogo: no lugar do
> "quem tira é só o despawn da noite" do desvio 1); (7) o ACUADO (a 3.2) conta do jogador ao LUGAR reservado, não ao mob; (8) o revide ao
> jogador vale por uma janela de 200 tiques desde o golpe (o `getLastHurtByMob` do jogo some em 100 e cortava o revide do hoglin, do
> wither e do ghast); (9) o preso que troca de lugar 3 vezes sem sair de 2 blocos vira SEM_ABRIGO; (10) o ghast só aceita o ponto com a
> linha reta livre (senão os desvios e a subida reta); (11) cada busca leva uma geração (nunca duas do mesmo mob na fila); (12) o piglin
> com a caça da noite ganha uma tag que vai ao disco (o `HUNTED_RECENTLY` sai no `ENTITY_LOAD` se o estado se perdeu).
> **Da revisão da busca (03/12/2026, a situação de agora):** (13) a busca não sorteia mais 12 colunas: a coluna do mob, as colunas em volta
> das 2 PISTAS mais perto (o lugar que um vizinho achou) e a GRADE de passo 5 do perto para o longe (30 a 34 colunas; o cômodo de 5 × 5 a
> 10 blocos: achado em 100% das buscas, antes 29,3%; a 16 blocos, 46,4%, antes 15,3%); (14) na conclusão, vale a melhor candidata com o
> CAMINHO que chega (o `canReach`, 2 conferências por tique): 78% e 83% das candidatas não chegavam; (15) o SEM_ABRIGO busca a cada 2 s
> (era 5 s, a 3.6) e anda para a pista mais perto a até 48. A régua do pânico **ainda NÃO passa** (a coorte de 12.000: 68,4% em 12.600 e
> em 13.000 na 10ª rodada, 56,5% e 60,9% na 11ª, contra 61,9% e 71,4% na 7ª; fora do abrigo pelo estado 0 e 1); o que a segura agora são
> os piglins da coorte DESCARTADOS pelo sorteio do jogo antes da fuga deles começar (4 e 3) e os SEM_ABRIGO sem lugar que chegue (o
> telhado sem descida). A mediana até abrigar caiu para 1,8 e 1,7 s. O condutor ficou mais caro (a média 0,12 a 0,33 ms, o pior 2,2 a 2,6
> ms depois do 1º minuto; no 1º minuto 5,8 a 10,8 ms); o desempenho passa na régua. Os números em [[../../../arquitetura/21-as-criaturas]],
> a 11.7 ("A revisão da busca").

> **As decisões de 02/12/2026 (o agente, com o padrão de cada pergunta; o dono pode mudar qualquer uma; as perguntas vão a ele, seção 11):**
> 1. **O ghast sobe e se afasta** ao anoitecer (24 a 40 blocos acima do chão, 32 mais longe do jogador mais perto) e some quando sai do
>    alcance de rastreio (a seção 3.7).
> 2. **O abrigo é seguro:** o pesadelo nunca começa a caçar um mob abrigado, e a presa cai no tique em que ela fica abrigada (pela POSIÇÃO:
>    os pés a até 1,5 bloco do lugar e o lugar com teto). A regra é a mesma na escolha da presa, no GameTest e no roteiro.
> 3. **O mob do Nether não revida o pesadelo** (o pesadelo sempre vence; ele não morre).
> 4. **A bolha do início segue até o 1º amanhecer** (a decisão 3 da etapa 2). ⚑ A alternativa do crítico ("a bolha acaba no 1º
>    crepúsculo") **não muda o que o jogador vê**: com a decisão 5 o diretor não põe ninguém à noite, então os piglins da 1ª noite são os que
>    já estão a 100-128 blocos; eles fogem para os abrigos de lá. A 1ª correria só aparece de perto se o jogador andar até ela, ou se o
>    diretor puser à noite (a pergunta 5). Vai ao dono.
> 5. **À noite o diretor para de pôr** (o padrão PROVISÓRIO, pelo custo: a fila vazia, nenhuma coluna gasta). A alternativa (pôr já
>    escondidos dentro dos prédios) vai ao dono sem motivo atribuído a ele (a correção do crítico).
> 6. **O piglin escondido acuado** (o jogador a até 6 blocos) ataca, sai um pouco atrás do jogador e volta.
> 7. **A fuga começa às 12.000** (o crepúsculo da etapa 1, com luz para ver a correria), 30 s antes da revelação.
> 8. **"Fora da render distance" é o alcance de RASTREIO do servidor** (a conta do `ChunkMap`): a menor entre 128 (160 o ghast) × a
>    "distância das entidades" e a distância de renderização × 16.
> 9. **A presa à vista:** rondando (a ESPREITA), o pesadelo só começa com ele e a presa fora da tela de todos E larga a presa no tique em
>    que ELE entra na tela de algum jogador (a regra da V5 inteira, a correção do crítico). Procurando (a PROCURA), pode matar um piglin à
>    vista.
> 10. **O que o mob pegou do chão cai** onde ele sumiu (o equipamento com a queda garantida e o inventário do piglin).
> 11. **A trégua da noite:** o piglin não briga com o wither skeleton e não caça o hoglin; **mas o revide contra o JOGADOR fica** (a correção
>     do crítico: "o piglin é sempre hostil").
> 12. **O hoglin e o wither** se escondem em caverna, viaduto, garagem e metrô (eles não passam por porta comum); sem abrigo, o hoglin corre
>     para a cidade mais perto (até 96 blocos) e os dois fogem do PESADELO mais perto; somem ao sair do alcance.
>
> **As correções dos críticos que ENTRAM (valem sobre o texto abaixo; cada uma com a prova na fonte do 1.20.1):**
> - **O despawn da noite poupa o que o JOGADOR prendeu:** o nomeado (`hasCustomName`; o `NameTagItem` l. 20 liga a persistência), o amarrado
>   (`isLeashed`: o `Hoglin.canBeLeashed` l. 93-94 aceita a guia, e o `discard` não solta a guia), o montado e o que carrega alguém
>   (`isPassenger`/`isVehicle`, o `Mob.requiresCustomPersistence` l. 667-668). Sai o persistente "por ter pegado item" e o comum. Os casos
>   no teste puro (`DespawnDaNoiteTest`), no GameTest 5 e no roteiro `despawn`.
> - **O ABRIGADO fica quieto de verdade:** o `MoveToTargetSink` apaga o `WALK_TARGET` ao chegar (l. 55-61) e o `RunOne` do ocioso põe outro no
>   tique seguinte (o `RandomStroll` a 0,6, o `InteractWith`, o `SetWalkTargetFromLookTarget`; `PiglinAi` l. 271-279, `HoglinAi` l. 120-123).
>   O condutor repõe o destino do abrigado A CADA TIQUE (no máximo 60 mobs), não uma vez por segundo; o acuado não é puxado enquanto há
>   `ATTACK_TARGET`. A presa e o despawn leem a POSIÇÃO (os pés a até 1,5 do lugar), não só o estado.
> - **A saída cabe no relógio:** a rampa da saída é de **540** tiques (de 23.460 a 23.999), não 600. Todo estado de noite fora da janela, por
>   qualquer caminho (o sono, o `/time set`), vira `SAINDO` na hora e solta a reserva; o `HUNTED_RECENTLY` posto pela noite é apagado pelo
>   condutor na saída, sem depender da validade em tiques. O teste puro tem o atraso 539, o salto de 12.500 para 0 e o 24.000.
> - **As reservas não vazam:** o lugar se solta no `ENTITY_UNLOAD` (todo motivo de remoção, o chunk descarregado incluído) e tudo se limpa no
>   `SERVER_STOPPED`; o `abrigoOcupadoPerto` só conta o dono vivo e carregado (`!isRemoved`).
> - **A presa cai no mesmo tique** em que o jogador é percebido: o `canContinueToUse` da `MetaDaPresa` lê o `alvoVisto` e a fase a cada tique
>   (a percepção do jogador roda a cada 4). O `WrappedGoal.canBeReplacedBy` (l. 16-17) só troca por prioridade ESTRITAMENTE menor: a presa na
>   3, na mesma do susto, não seria interrompida por ele; por isso ela larga sozinha.
> - **A busca do abrigo tem teto de células:** cada coluna se lê de pés + 8 a pés − 8 (no máximo 17 células), abaixo do mapa de alturas; o
>   teste barato (a luz do céu e o teto) primeiro, e o `isSpawnPositionOk` e o `noCollision` só na candidata; o orçamento conta CÉLULAS
>   por tique.
> - **O espectador conta no rastreio** (o `Entity.broadcastToPlayer` l. 2724-2725 devolve true; o `ChunkMap.TrackedEntity.updatePlayer` não o
>   exclui): o alcance olha todo `ServerPlayer` do mundo. A distância de visão entra com o `Mth.clamp(v, 2, 32)` do `ChunkMap.setViewDistance`
>   (l. 863-864).
> - **O vidro não é teto que protege:** o `AbstractGlassBlock.propagatesSkylightDown` (l. 27-28) deixa a luz do céu passar; debaixo de vidro
>   a luz do céu é 15 e o critério 4 recusa. A frase "o vidro conta como teto" sai. O inventário do piglin cai no `dropCustomDeathLoot` da
>   l. 156-164 (o `inventory.removeAllItems` na l. 164).
> - **A presa vale para os pesadelos do diretor:** o `ContextoDaNoite.de(c)` não é nulo para TODA criatura que nasceu pelo diretor (o
>   `DiretorDaNoite` chama o `ContextoDaNoite.por` para todas). A condição fica: nem a encenada, nem a contida, nem a do papel `ENSINO`. A
>   CACADORA e a ESPREITADORA caçam presa; a do ensino nunca (o `PresaTest` prova).
> - **O piglin em fuga REVIDA o jogador:** a injeção no `findNearestValidAttackTarget` corta a busca de alvo novo, o nemesis e a caça, mas
>   devolve o `ANGRY_AT` quando ele é um jogador (o `maybeRetaliate`, l. 583-597, o grava quando o jogador bate; o `broadcastAngerTarget`
>   avisa os vizinhos). O hoglin revida pelo `ATTACK_TARGET` que o `wasHurtBy` do jogo põe (l. 190-212). O wither e o ghast revidam o
>   jogador que os feriu (o `getLastHurtByMob`). O GameTest 2 prova o revide.
> - **A 6.4 (o nascer dos pesadelos longe dos abrigos) SAI** do padrão: ela mudava onde nascem as caçadoras e o ensino da N1. Vai ao dono
>   como pergunta (15).
> - **A 5.3 (o parado fora da simulação) SAI** do padrão: ela tirava mobs DENTRO da distância de renderização. Vai ao dono como pergunta (14).
> - **Sem abrigo, o "longe de" é o PESADELO mais perto** (a até 24 blocos), não o jogador; sem pesadelo perto, o mob fica onde está.
> - **O que o jogador vê não sai igual para todos:** a velocidade da corrida sorteada por mob de 1,15 a 1,40 (pelo UUID) e o som do recuo
>   com chance de 70% (pelo UUID); a rampa de 300 tiques espalha o começo. O aviso e o bote do pesadelo na caça da presa ficam fora
>   (pergunta 13).

# Topo do Nether, etapa 4: a noite

> Especificação para o implementador. Escrita em 02/12/2026 só com leitura; gravada aqui pelo implementador, com o quadro acima.
> O pedido está em `docs/design/estudos/topo-do-nether/00-pedido.md` ("A noite"); as decisões das etapas anteriores em
> `01-etapa1-especificacao.md`, `02-etapa2-especificacao.md` (a seção 8, os ganchos) e `03-etapa3-especificacao.md`. O "como funciona" de
> antes: `docs/arquitetura/21-as-criaturas.md` (a 5.2 a percepção, a 5.3 as metas, a 6 o diretor da noite, a 10 os mobs do Nether).
> Os nomes do jogo foram conferidos com `python lab/fonte_mc.py` (1.20.1, Mojmap); as linhas citadas são as do jar descompilado.
> **Quem decide é o `gradlew.bat build`.** Todo número que o dono não deu vem marcado **PROPOSTA**; os tetos e as velocidades só se fixam
> depois da medida da seção 8 (o [[medido-no-jogo-vale]]).
> **Base:** o ramo `topo-e3` (o worktree `wt-topo-e4`, o ramo `topo-e4`). Se o `topo-e3` receber commits, `git merge topo-e3`.

## 0. O pedido, em uma frase por item, e o que o código já tem

| o dono (02/12/2026) | hoje no código | o que esta etapa faz |
|---|---|---|
| "as criaturas do Nether correm para os assentamentos, as cavernas ou qualquer abrigo, fugindo dos pesadelos" | o `DiretorDoNether` põe a qualquer hora; nada foge; o `RegraDaHora.SEMPRE` é o gancho | a FUGA (seções 2 a 4): do crepúsculo ao fim da noite cada mob marcado acha um abrigo perto e corre para ele; lá fica quieto até o amanhecer |
| "o jogador tem de conseguir ver os piglins correndo assustados para dentro dos assentamentos" | o piglin abre a porta de madeira (`InteractWithDoor`, no núcleo do `PiglinAi`) | a fuga começa no CREPÚSCULO, ainda com luz (12.000, a etapa 1), em velocidade de corrida, com o som de recuo; o piglin entra pela porta e a fecha atrás (o jogo faz) |
| "fora da render distance, à noite, elas despawnam" | o despawn do jogo (`Mob.checkDespawn`) a mais de 128 em 3D, e NUNCA o persistente | o DESPAWN DA NOITE (seção 5): fora do alcance de rastreio de todo jogador, inclusive o persistente por item (não o nomeado nem o amarrado), soltando no chão o que ele pegou |
| "os pesadelos atacam qualquer criatura do Nether" | a `Caca` só mira o `Player`; o `OuvidoDaCriatura` ignora os 4 | a PRESA (seção 6): o pesadelo que não percebe o jogador caça o mob do Nether que vê fora do abrigo |
| "só aparecem à noite, e a luz os afasta" | já é assim (a `JanelaDaNoite`, o facho, a fogueira, o sol) | nada muda; a regra da luz vale também com a presa |

## 1. As escolhas de desenho (e por quê)

1. **Um condutor no diretor do Nether, não metas novas no cérebro do piglin.** O piglin e o hoglin são mobs de `Brain` (as atividades do
   `PiglinAi` e do `HoglinAi`); o wither skeleton e o ghast são de `GoalSelector`. A fuga usa o que cada um já obedece:
   - **piglin e hoglin:** a memória `WALK_TARGET` (a `MoveToTargetSink` do núcleo a executa; os passeios do ocioso só andam com ela
     AUSENTE: `RandomStroll`, `absent(WALK_TARGET)`), mais 2 injeções por classe que tiram a luta nova durante a noite (seção 3.2);
   - **wither skeleton e ghast:** uma meta nossa de prioridade 0 (a `WrappedGoal.canBeReplacedBy`, l. 16-17, deixa a de número menor tirar
     a de número maior), instalada em todo mob marcado no `ENTITY_LOAD` (o persistente que volta do disco também a ganha).
2. **A hora vem de uma conta pura em `terra`.** O `DiretorDoNether` mora nas Ruínas e não enxerga o criaturas (onde está a
   `JanelaDaNoite`); os dois dependem do `terra`. A janela do Nether fica no `terra` (`NoiteDoNether`), com os mesmos números, e um teste no
   criaturas prova que as duas não se separam (seção 8.1).
3. **O abrigo é um critério barato do lugar, não a planta do prédio.** Refazer uma planta custa de 295 a 752 ms (medido em 26/11/2026; a
   regra da etapa 2). O abrigo é "um teto acima e o céu longe": o mapa de alturas `MOTION_BLOCKING` acima da cabeça e a luz do CÉU do
   lugar (já calculada pelo motor de luz, de graça). A luz do céu cai 1 por bloco de caminho até a abertura mais perto: a luz do céu ≤ 12
   quer dizer pelo menos 3 blocos de corredor coberto até o céu aberto. Serve para o prédio, a caverna, o metrô e o viaduto largo.
4. **"Fora da distância de renderização" é o alcance de RASTREIO do servidor**, a mesma conta que decide se o servidor manda a entidade ao
   cliente (`ChunkMap.TrackedEntity.updatePlayer`, l. 1387-1402: no plano, `d ≤ min(getEffectiveRange(), viewDistance × 16)`). Fora dele o
   cliente não tem a entidade: ninguém a vê sumir. A distância em que o cliente DESENHA (~67 a 101 para o piglin, medida na etapa 2) o
   servidor não sabe por jogador; vai ao dono como pergunta.
5. **O pesadelo nunca deixa de caçar o jogador por causa de um piglin.** A presa é um campo próprio do `Caca` (não o `setTarget`), só fora da
   CACA, e cai no instante em que ele percebe um jogador. A mente da noite (`MenteDaNoite`, as `VagaVista` com o `getTarget() == j`) não muda.
6. **Tudo só no tipo `devilsden_terra:ermo`** (`RegrasDoNether.ativo`), e a fuga e o despawn só nos MARCADOS (`devilsden_nether`): o mob
   posto à mão (`/summon`) fica como o jogo. A presa do pesadelo vale para a tag `#devilsden_terra:do_nether` (o dono: "qualquer criatura do
   Nether").

## 2. A janela da noite dos mobs do Nether (`NoiteDoNether`, terra, conta pura)

O relógio é o `dayTime` módulo 24.000, como a `JanelaDaNoite` (nunca o `isNight()`). O ciclo 50/50 da etapa 1 não mudou o relógio: o
crepúsculo pela claridade vai de 12.000 a 12.941 (01-etapa1, 3.1).

| nome | valor | por quê |
|---|---|---|
| `PANICO_INICIO` | **12.000** (PROPOSTA) | o começo do crepúsculo da etapa 1: ainda há luz para o jogador VER a correria; 30 s antes da revelação (12.600), quando os pesadelos aparecem |
| `PANICO_RAMPA` | **300 tiques** (15 s, PROPOSTA) | cada mob começa em `PANICO_INICIO + floorMod(uuid.hashCode(), RAMPA)`: a cidade não "liga" de uma vez, e os caminhos se espalham (seção 7) |
| `FIM` | **23.459** = `JanelaDaNoite.FIM` | o fim da noite das criaturas |
| `SAIDA_RAMPA` | **540 tiques** (27 s, PROPOSTA; a correção: cabe antes de 24.000) | de 23.460 em diante, cada um sai em `23.460 + floorMod(hash, 540)` |

- `noite(long dayTime)`: o relógio em [`PANICO_INICIO`, `FIM`]. `emPanico(hash, dayTime)`: a rampa do mob já passou e a saída dele ainda não.
- **O diretor para de pôr** nesta mesma janela (seção 4.2).
- Os números ficam no `terra/.../NoiteDoNether.java` (novo), com o javadoc citando a `JanelaDaNoite` (as duas se conferem no teste 8.1).

## 3. A fuga

### 3.1 Os estados de cada mob marcado (guardados só na memória)

`NoiteDoNether` guarda num `WeakHashMap<Mob, Info>` (nada vai ao disco: tudo se refaz pelo relógio; o persistente que volta do disco no
meio da noite entra como `BUSCANDO` no próximo olhar):

| estado | entra quando | faz |
|---|---|---|
| `DIA` | fora da janela | nada; o jogo e o diretor como hoje |
| `BUSCANDO` | a rampa dele chegou; ou o abrigo falhou; ou um pesadelo o feriu | o som do recuo (uma vez por noite, 70% dos mobs pelo UUID: `SoundEvents.PIGLIN_RETREAT` / `HOGLIN_RETREAT`, pelo `level.playSound` com `SoundSource.HOSTILE`); para de lutar (3.2); pede um abrigo (3.3) à fila |
| `FUGINDO` | o abrigo achado | corre até ele (3.4); desiste depois de `FUGA_TETO` = **30 s** (PROPOSTA) sem chegar, ou 3 caminhos sem alcançar (`CANT_REACH_WALK_TARGET_SINCE` da `MoveToTargetSink`), e volta a `BUSCANDO` sem aquele lugar |
| `ABRIGADO` | os pés a ≤ 1,5 bloco do lugar, e o lugar ainda serve | fica quieto (3.5) até a saída |
| `SEM_ABRIGO` | 3 buscas seguidas sem lugar | o recurso por tipo (3.6); nova busca a cada 5 s (PROPOSTA) |
| `SAINDO` | a rampa da saída dele chegou, ou o relógio saiu da janela por qualquer caminho | anda devagar (0,6) até a coluna a céu aberto mais perto, a até 16 blocos; vira `DIA` ao chegar ou em 20 s |
| `SUBINDO` | o ghast, no lugar do `BUSCANDO` | sobe e se afasta (3.7) |

O estado vai no `/dd nether noite estado` (seção 8.3). O publicado para os outros mods: `NoiteDoNether.emPanico(Mob)`, `abrigado(Mob)`,
`abrigoOcupadoPerto(ServerLevel, BlockPos, raio)` (no máximo 60 entradas, sem varrer o mundo).

### 3.2 Sem luta nova durante a noite (as injeções, `terra/.../mixin/NoiteDoNetherMixin.java`, novo)

Cada injeção só com `RegrasDoNether.ativo(level)` e o mob marcado:

| alvo (conferido) | assinatura | o que faz à noite |
|---|---|---|
| `PiglinAi.findNearestValidAttackTarget` (l. 495) | `private static Optional<? extends LivingEntity> findNearestValidAttackTarget(Piglin)` | (a correção) no RETORNO: só fica o JOGADOR que é o `ANGRY_AT` (o revide) e, em `ABRIGADO`, o jogador a até `ACUADO` = **6** blocos (PROPOSTA); o resto (o nemesis, o jogador novo, o hoglin) vira `Optional.empty()`. É o que o `StartAttacking` do ocioso (l. 157) e o `StopAttackingIfTargetInvalid` da luta (l. 173, pelo `isNearestValidAttackTarget`) usam |
| `PiglinAi.wasHurtBy` (l. 550) | `protected static void wasHurtBy(Piglin, LivingEntity)` | com o atacante na tag nova `#devilsden_terra:pesadelos`: cancela (não revida, não chama os vizinhos: o `maybeRetaliate`/`broadcastAngerTarget`, l. 583-597) e põe o mob em `BUSCANDO`, com o atacante como "longe de" |
| `HoglinAi.findNearestValidAttackTarget` (l. 167) | `private static Optional<? extends LivingEntity> findNearestValidAttackTarget(Hoglin)` | o mesmo do piglin (o hoglin revida o jogador pelo `ATTACK_TARGET` que o `wasHurtBy` do jogo grava, l. 214-219) |
| `HoglinAi.wasHurtBy` (l. 190) | `protected static void wasHurtBy(Hoglin, LivingEntity)` | o mesmo do piglin |

- **A caça ao hoglin** (`StartHuntingHoglin`, que pede `absent(HUNTED_RECENTLY)`): no `BUSCANDO`, o condutor põe `HUNTED_RECENTLY` com
  validade até o fim da noite (`brain.setMemoryWithExpiry`), e o apaga na saída.
- **Ao entrar em `BUSCANDO`**, o condutor apaga o `ATTACK_TARGET` e o `ANGRY_AT` que não são jogador, e o `WALK_TARGET`.
- **A tag `data/devilsden_terra/tags/entity_types/pesadelos.json`** (nova): `{"id": "devilsden_criaturas:criatura", "required": false}` (o
  terra não depende do criaturas; a entrada opcional carrega sem ele). `RegrasDoNether.PESADELOS` e `RegrasDoNether.pesadelo(Entity)`.
- **O wither skeleton e o ghast** têm o alvo filtrado pelo condutor a cada tique (só o jogador que os feriu, ou o acuado), não por injeção.

### 3.3 O abrigo (`ruinas/.../nether/AbrigoDoNether.java`, novo; o critério em conta pura)

**O lugar serve** (os pés `p`, a caixa do tipo `type.getAABB`):
1. `level.isPositionEntityTicking(p)` antes de ler bloco (a regra da noite e da etapa 2);
2. o chão: `NaturalSpawner.isSpawnPositionOk(SpawnPlacements.Type.ON_GROUND, level, p, type)` (o mesmo da etapa 2) e
   `level.noCollision(type.getAABB(...))`; nada de líquido nem de fogo nos pés (o `BlockState` não é fogo, lava nem fogueira acesa);
3. **o teto:** `level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) > p.getY() + ceil(altura do tipo)` (a correção: o vidro NÃO protege,
   porque deixa a luz do céu passar e o item 4 recusa);
4. **o céu longe:** `level.getBrightness(LightLayer.SKY, p.above()) ≤ ABRIGO_CEU_MAX` = **12** (PROPOSTA; o histograma do roteiro 8.4 a
   fixa). A luz do céu crua não muda com a hora: o número vale de dia e de noite;
5. a > `ABRIGO_LONGE_DO_JOGADOR` = **16** blocos de todo jogador (PROPOSTA: o mob não se esconde na base do jogador, nem no cômodo onde ele
   está; ele passa correndo por perto, que é o que se quer ver);
6. a ≥ 2 blocos de outro abrigo já reservado (o lugar é reservado ao ser escolhido e solto na saída, na morte, no descarte e no
   descarregar do chunk).

**A nota** (o melhor de cada busca): menor luz do céu primeiro; depois mais perto do mob; o piglin ganha +1 dentro do disco do povoado
(`LugarDoNether.discosPerto`, já cacheado: "para dentro dos assentamentos"); o lugar com luz de BLOCO ≥ 8 ganha +1.

**A busca:** colunas sorteadas num disco de `ABRIGO_RAIO` = **16** blocos (PROPOSTA = o `FOLLOW_RANGE` 16 do piglin, do hoglin e do wither:
o `PathNavigation`, l. 59, limita o caminho a 16 × 16 = 256 nós). Em cada coluna, de pés + 8 a pés − 8 (a correção: no máximo 17 células),
abaixo do mapa de alturas `MOTION_BLOCKING`; o teste barato (a luz do céu e o teto) primeiro, o `isSpawnPositionOk` e o `noCollision` só
na candidata. Por busca, no máximo `ABRIGO_COLUNAS` = **12** colunas (PROPOSTA), espalhadas pelos tiques (seção 7). ⚑ Mudado na revisão
da busca (03/12/2026; o desvio 13 do topo): a grade de passo 5, as pistas e a conferência do caminho no lugar das 12 sorteadas.

**Quem cabe onde** (as caixas do `EntityType`, conferidas):

| mob | caixa | passa por |
|---|---|---|
| piglin | 0,6 × 1,95 (l. 384) | a porta de 1 × 2; abre a de madeira e a fecha depois (`InteractWithDoor`) |
| hoglin | 1,3965 × 1,4 (l. 304) | só vão de 2 de largura: a garagem, o galpão, o viaduto, o metrô, a caverna; nunca a porta comum |
| wither skeleton | 0,7 × 2,4 (l. 509) | só vão de 3 de altura: a caverna do vulcão, o túnel; quase nunca a porta comum |
| ghast | 4,0 × 4,0 (l. 287) | não cabe; seção 3.7 |

### 3.4 Correr até o abrigo

- **piglin e hoglin:** `brain.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(abrigo, velocidade, 0))`. O condutor repõe a cada tique
  se a memória sumiu ou mudou (a `MoveToTargetSink` a apaga ao chegar ou ao desistir; o passeio do ocioso a troca) e o mob ainda não chegou.
- **wither skeleton:** a `MetaDoAbrigoDoNether` (nova, `ruinas/.../nether/`), instalada no `ENTITY_LOAD` dos marcados por um acessor novo
  `terra/.../mixin/MetasDoMobAcessor` (`@Accessor("goalSelector")`: `protected final` no `Mob`, l. 96), na prioridade 0, `Flag.MOVE` e
  `Flag.JUMP`: `getNavigation().moveTo(abrigo, velocidade)`; abrigado, para e fica; larga a vez quando ele tem alvo permitido (o jogador
  que o feriu, ou o acuado). O alvo (o `setTarget`) o condutor filtra a cada tique (3.2): a `HurtByTargetGoal` contra o pesadelo e a mira
  nos piglins (`WitherSkeleton.registerGoals`, l. 38) não ficam.
- **A velocidade** (a correção: "nada com cara de padrão"): sorteada por mob de **1,15 a 1,40** pelo UUID (PROPOSTA; o recuo do hoglin do
  jogo usa 1,3, `HoglinAi` l. 111). Medir os blocos por segundo de cada um no roteiro 8.4. O pesadelo caça a 5,0 a 5,8 blocos/s (a 5.3 do
  doc 21): a corrida não o vence em linha reta; o que salva é chegar antes de ser visto.

### 3.5 Dentro do abrigo: quietos

- A cada tique, se o mob está a mais de `ABRIGO_FOLGA` = **1,5** bloco do lugar, ou o destino dele não é o lugar, o condutor repõe o
  `WALK_TARGET` (velocidade 0,6) ou a meta volta a andar (a correção do crítico).
- O piglin acuado (o jogador a ≤ 6) ataca e persegue; ao jogador passar de 6, ele larga (a injeção 3.2) e volta. O mesmo para o hoglin e o
  wither. É PROPOSTA: o dono pode preferir quietos mesmo com o jogador ao lado.
- Os 4 abrigados juntos não brigam entre si (a trégua: a injeção 3.2 e o filtro de alvo).
- O lugar deixa de servir (o jogador quebrou o teto, abriu a parede: o céu do lugar passou de 12) → `BUSCANDO`.

### 3.6 Sem abrigo (`SEM_ABRIGO`)

| mob | o recurso (PROPOSTA) |
|---|---|
| piglin | anda para o centro do disco do povoado mais perto (já está dentro de um quase sempre), buscando de novo a cada 5 s (⚑ os desvios 2 e 15 do topo: 16 blocos para outro lado, a pista dos vizinhos, a busca a cada 2 s) |
| hoglin | o povoado mais perto a até 96 blocos (`LugarDoNether.discosPerto`, sem planta): corre para ele, buscando no caminho; sem povoado, para longe do PESADELO mais perto (`DefaultRandomPos.getPosAway`, 16 blocos), até sair do alcance e sumir (seção 5) |
| wither skeleton | para longe do PESADELO mais perto, buscando no caminho; sem pesadelo perto, fica |

### 3.7 O ghast (não cabe em prédio)

**PROPOSTA (pergunta ao dono):** o ghast SOBE e SE AFASTA. A `MetaDoAbrigoDoNether` (prioridade 0, `Flag.MOVE`) pede a cada 3 s
`ghast.getMoveControl().setWantedPosition(x, y, z, 1.0)` (o mesmo caminho da `RandomFloatAroundGoal`, `Ghast` l. 331) a um ponto
`GHAST_SUBIDA` = **24 a 40** blocos acima do mapa de alturas e **32** blocos mais longe do jogador mais perto, no plano. O condutor tira
a mira no jogador (a `NearestAttackableTargetGoal` do ghast, l. 51), salvo o que o feriu. O ghast some quando sai do alcance (seção 5). O
pesadelo não o alcança no ar (seção 6.3).

## 4. O que o diretor do Nether faz à noite

### 4.1 Os arquivos

| arquivo | muda |
|---|---|
| `ruinas/.../nether/ParametrosDoNether.java` | os números das seções 3, 5 e 7 (todos PROPOSTA) |
| `ruinas/.../nether/RegraDaHora.java` | mais `RegraDaHora FORA_DA_NOITE = (level, tipo) -> !NoiteDoNether.noite(level.getDayTime())` |
| `ruinas/.../nether/DiretorDoNether.java` | o `iniciar` põe `regraDaHora = RegraDaHora.FORA_DA_NOITE`; o `ENTITY_LOAD` instala as metas no wither e no ghast marcados; o `ENTITY_UNLOAD` solta a reserva; o `tique` chama o `FugaDoNether.tique` e, uma vez por segundo, o `DespawnDaNoite` |
| `ruinas/.../nether/FugaDoNether.java` (**novo**) | o condutor (seção 7) |
| `ruinas/.../nether/AbrigoDoNether.java` (**novo**) | o critério e a busca (3.3) |
| `ruinas/.../nether/MetaDoAbrigoDoNether.java` (**novo**) | as metas do wither e do ghast (3.4, 3.7) |
| `ruinas/.../nether/DespawnDaNoite.java` (**novo**) | a seção 5 |
| `terra/.../NoiteDoNether.java` (**novo**) | a janela (2), os estados e os abrigos reservados (3.1) |
| `terra/.../RegrasDoNether.java` | `PESADELOS`, `pesadelo(Entity)` |
| `terra/.../mixin/NoiteDoNetherMixin.java`, `MetasDoMobAcessor.java`, `QuedaDoQueFoiPegoInvoker.java` (**novos**) e `devilsden_terra.mixins.json` | 3.2, 3.4 e 5 |
| `terra/src/main/resources/data/devilsden_terra/tags/entity_types/pesadelos.json` (**novo**) | 3.2 |

### 4.2 Para de pôr à noite (o padrão provisório; pergunta ao dono)

- No `passoDoJogador`, com `NoiteDoNether.noite(dayTime)`, sai antes de agendar, e a fila se esvazia (não gasta coluna à toa: o
  `regraDaHora` só é perguntado DEPOIS do `LugarDoNether.achar`, em `buscar`). O `regraDaHora.podeNascer` fica como a porta final (os
  GameTests a trocam).
- **A alternativa** (pergunta): pôr à noite JÁ ESCONDIDOS, dentro de abrigos fora da vista. Sem ela, o bairro novo em que o jogador entra
  à noite está vazio; com ela, o prédio escuro tem piglins quietos. O padrão provisório é a primeira, pelo custo medido na seção 7 (a
  correção: nenhum motivo é atribuído ao dono).
- **No amanhecer** (23.460 em diante) o diretor volta a pôr como na etapa 2: fora da vista, um por segundo por jogador e tipo.

### 4.3 A bolha do início

Nada muda (a decisão 3 da etapa 2: ela acaba quando o primeiro jogador sai dela ou no 1º amanhecer). ⚑ **A consequência na 1ª noite** (vai ao
dono): os piglins da bolha estão a 100-128 do ponto, e o cliente desenha o piglin até ~67 (MÍNIMO e BAIXO), 84 (MÉDIO) e 101 (ALTO) blocos
(medido na etapa 2, 10.6). O jogador parado no ponto de nascer NÃO vê a primeira correria fora do ULTRA. A alternativa (a bolha acaba no
1º crepúsculo) não muda isso enquanto o diretor não puser à noite (a decisão 4 do quadro).

## 5. O despawn da noite (`DespawnDaNoite`)

Uma vez por segundo, de `PANICO_INICIO` a `FIM`, para cada mob marcado e carregado (o conjunto `vivos` do diretor: no máximo 60, sem
`getEntities`):

1. **Fora do alcance de todos** (a conta do `ChunkMap.TrackedEntity.updatePlayer`, l. 1387-1402, no PLANO): para todo jogador do mundo
   (o espectador incluído, a correção), `dx² + dz² > alcance²`, com
   `alcance = min(servidor.getScaledTrackingDistance(tipo.clientTrackingRange() × 16), clamp(playerList.getViewDistance(), 2, 32) × 16)`:
   - o `clientTrackingRange` é 8 (128 blocos) no piglin, no hoglin e no wither skeleton, e 10 (160) no ghast (`EntityType`, l. 287, 304,
     384 e 509);
   - o `getScaledTrackingDistance` é o `entityDistanceScaling` do cliente no jogo de um jogador (`IntegratedServer`, l. 241-243) e o
     `entity-broadcast-range-percentage` no servidor dedicado (`DedicatedServer`, l. 546-548);
   - o `PlayerList.getViewDistance()` (l. 774) é a distância de renderização do cliente no jogo de um jogador e o `view-distance` no dedicado;
   - a conta mora numa função pura `DespawnDaNoite.foraDoAlcance(dx, dz, alcanceDoTipo, viewDistance, escala)`, testada (8.1).
   → **sai do mundo** (`discard()`), com ou sem `persistenceRequired`, **salvo** o nomeado, o amarrado, o montado e o que carrega alguém (a
   correção).
2. **Antes de sair, solta o que pegou:** o invocador `QuedaDoQueFoiPegoInvoker` (`@Invoker("dropCustomDeathLoot")` no `Mob`, assinatura
   `(DamageSource, int, boolean)`, l. 865) chamado com `bl = false`: o `Mob` solta só o equipamento com chance > 1 (o que ele pegou do chão,
   l. 870-879), e o `Piglin` solta o inventário de 8 (o `dropCustomDeathLoot` da l. 156-164). O que ele pegou fica no chão, onde ele
   estava (PROPOSTA; pergunta). A fonte é `level.damageSources().generic()`; sem XP, sem a tabela de loot.
3. ~~Parado fora da simulação~~ (a correção: fora do padrão; pergunta 14).
4. **A contagem:** `descartadosNaNoite` por tipo e `soltosNoChao` (itens) no `estado` do diretor e no log a cada 60 s.

- **O despawn do jogo continua** (o `Mob.checkDespawn`, l. 676-700, a mais de 128 em 3D). O que esta etapa acrescenta: o persistente por
  item, a distância de renderização menor que 8 e a escala de entidades menor que 100%.
- **De dia nada disto roda** (o dono pediu "à noite").

## 6. Os pesadelos contra os mobs do Nether (o criaturas)

### 6.1 A presa (`Caca`, um campo próprio)

`Caca` ganha `presa` (o `Mob`, por referência fraca, e o tique de início) e `presaLivreEm` (a espera). A cada 20 tiques (PROPOSTA; a
percepção do jogador segue a cada 4), na `perceber`, depois da conta do jogador:

| condição (todas) | por quê |
|---|---|
| a fase é `ESPREITA` ou `PROCURA` (nunca `CACA`, nunca as paradas nem a `FUGINDO`) | o jogador vem primeiro (a escolha 5) |
| `alvoVisto` falso (ela não percebe jogador nenhum agora) | idem |
| não é a encenada, nem a contida, nem a do papel `ENSINO` (a correção) | o golpe da N1 conta os golpes (`ContextoDaNoite.golpe`); a presa não pode gastar o ensino |
| o candidato: na tag `#devilsden_terra:do_nether`, vivo, no mesmo mundo, **não abrigado pela posição** (`NoiteDoNether.abrigado`), achado num `getEntitiesOfClass(Mob.class, caixa de 24)` | "qualquer criatura do Nether"; o abrigo é seguro (decisão 2) |
| ela o VÊ: `Percepcao.veMob(c, alvo)` (novo): o alcance pela luz nos olhos DELE (`Percepcao.alcance(luzNosOlhos, 0, false)`) e a linha VISUAL, a ≤ 3 o faro | a mesma regra que protege o jogador: no escuro coberto ela vê pouco |
| na `ESPREITA`, ela e a presa fora da TELA de todos (`Visao.naTela`) no começo, e ela larga no tique em que entra na tela (a correção) | a regra da V5: rondando, ela nunca aparece no campo de visão |
| fora do raio de fogueira acesa (`Caca.noRaioDaFogueira`, a presa e ela) | a luz os afasta, como hoje |

Ela escolhe a mais perto. A presa cai quando: ela percebe um jogador (no mesmo tique, a correção), a presa fica abrigada, a presa some, ou
passaram `PRESA_TETO` = **15 s** (PROPOSTA); depois, `PRESA_ESPERA` = **10 s** (PROPOSTA) sem presa nova.

### 6.2 A meta (`goals/caca/MetaDaPresa.java`, nova, prioridade 3, `Flag.MOVE` e `Flag.LOOK`)

- Na prioridade 3 ela tira a `MetaDeRondar` e a `MetaDaBusca` (4); não disputa o susto (o `canUse` dela exige presa e nenhum jogador
  percebido; o `canContinueToUse` relê isso a cada tique, a correção).
- Vai à presa na velocidade da caça (`caca.modificadorDaCaca()`, já reduzida na luz de bloco ≥ 8), e golpeia pelo mesmo caminho do jogador:
  a `linhaDoGolpe`, o alcance de 2,2, o intervalo de 20 a 30 tiques, o `doHurtTarget` (o tipo de dano `devilsden_criaturas:criatura`). **Sem
  aviso nem bote** (PROPOSTA; pergunta 13).
- O `getTarget()` NÃO muda: a mente da noite e o diretor continuam vendo a vaga como estava.
- `MetasDaCaca.registrar` ganha a linha; o javadoc das prioridades também.

### 6.3 Quem vence

- **O pesadelo sempre** (PROPOSTA; pergunta): ele não morre (`PISO_DA_VIDA`) e os 4 não revidam o pesadelo à noite (3.2). O piglin (16 de
  vida) cai em poucos golpes; o hoglin (40) quase sempre escapa pelo teto de 15 s. O ghast só se estiver ao alcance do golpe (quase nunca:
  ele sobe).
- O piglin morto pelo pesadelo solta a carne (a tabela da etapa 2 não pede `killed_by_player`) e o lampião, se a tabela da etapa 3 deixar.
- O ouvido segue surdo ao barulho dos 4 (`OuvidoDaCriatura.doNether`): o grito do piglin não chama o pesadelo.

### 6.4 O nascer dos pesadelos longe dos abrigos

**Fora do padrão** (a correção): o `LugarDeNascer` não muda. A regra "recusar o nascer a menos de 12 de um abrigo ocupado" mudaria onde
nascem as caçadoras e o ensino da N1; vai ao dono (pergunta 15). Com a decisão 2, o abrigo já é seguro pela presa (o pesadelo não começa
nem continua a caça de um mob abrigado).

## 7. O desempenho no anoitecer (escalonar)

O pico é o crepúsculo: até 60 marcados (o `TETO_GLOBAL`) pedindo abrigo e caminho ao mesmo tempo.

| orçamento (PROPOSTA) | valor | onde |
|---|---|---|
| a rampa de início | 300 tiques, pelo hash do UUID | 2 |
| as células de abrigo por tique (todas as buscas; a correção) | `ABRIGO_CELULAS_POR_TIQUE` = **136** (8 colunas de 17) | o `FugaDoNether.tique`, uma fila como a do diretor |
| os `WALK_TARGET`/`moveTo` novos por tique | `CAMINHOS_POR_TIQUE` = **4** (o caminho se faz no tique seguinte, na `MoveToTargetSink`, com no máximo 256 nós) | idem; o repor do mesmo destino não conta |
| a olhada de estado de cada mob | 1 vez por segundo, pela fase do UUID (como a noite) | idem |
| o despawn da noite | 1 vez por segundo, ≤ 60 mobs × os jogadores (só contas) | 5 |
| a presa | 1 `getEntitiesOfClass` a cada 20 tiques por pesadelo | 6.1 |

- O condutor mede o próprio custo como o diretor (`System.nanoTime`), e o log a cada 60 s: `[nether] a noite: média X ms, pior Y ms;
  abrigados A de N; buscando B; sem abrigo S; descartados D; soltos I`. O tique acima de 50 ms sai na hora, com a parte.
- **A régua (PROPOSTA):** no pico (de 12.000 a 12.900), a média do tique ≤ a do mesmo lugar ao meio-dia + 3 ms e o p99 < 50 ms; o condutor
  com média ≤ 0,3 ms. Se 60 não passar, é a trava de coerência: os números vão ao dono, sem baixar o teto em silêncio.

## 8. As provas

### 8.1 Os testes de unidade (JUnit, sem o jogo)

| teste | onde | confere |
|---|---|---|
| `NoiteDoNetherTest` | `mods/terra/src/test/...` | 11.999 dia; 12.000 noite; 23.459 noite; 23.460 dia; o `dayTime` negativo e > 24.000; a rampa em [0, 300) e a saída em [0, 540) pelo hash; o atraso 539 sai antes de 24.000; o salto de 12.500 para 0 vira `SAINDO`; as passagens da tabela 3.1 (a máquina pura, sem `Level`) |
| `AsDuasNoitesTest` | `mods/criaturas/src/test/...` | `NoiteDoNether.FIM == JanelaDaNoite.FIM` e `PANICO_INICIO ≤ JanelaDaNoite.REVELACAO_INICIO` |
| `AbrigoDoNetherTest` | `mods/ruinas/src/test/.../nether/` | o critério puro: sem teto recusa; o céu 13 recusa, 12 aceita; o jogador a 15,9 recusa, a 16 aceita; a nota (menos céu, mais perto, o disco do piglin); a reserva de 2 blocos; a caixa do hoglin não cabe no vão de 1, a do wither não cabe no de 2; a coluna lê no máximo 17 células |
| `DespawnDaNoiteTest` | o mesmo | `foraDoAlcance`: o piglin com a distância 12 e a escala 1,0 → 128; a 5 → 80; a escala 0,5 → 64; o ghast → 160; a distância 40 → 32 × 16 (o clamp); no plano (o dy não conta); `podeSair`: o nomeado, o amarrado, o montado e o que carrega ficam |
| `RegraDaHoraTest` | o mesmo | o `FORA_DA_NOITE` recusa de 12.000 a 23.459 e deixa fora |
| `PresaTest` | `mods/criaturas/src/test/.../caca/` | a escolha pura (a fase, o jogador percebido, o ensino, a encenada, a contida, a CACADORA que pode, o abrigado, a tela, a fogueira): a tabela 6.1 linha a linha |

### 8.2 Os GameTests (`mods/dev/.../gametest/GameTestsE4.java`, um lote por teste com `@BeforeBatch`/`@AfterBatch`, a chave `RegrasDoNether.forcarNosTestes` e o relógio forçado `NoiteDoNether.relogioDosTestes`)

1. **O piglin acha o abrigo:** um piglin marcado na rua de uma caixa de teste com um cômodo coberto de pedra a 10 blocos, o relógio em
   12.000: em até 600 tiques depois do início dele, `ABRIGADO`, os pés debaixo do teto; e fica a ≤ 2 blocos do lugar por 200 tiques (a
   correção).
2. **Fugindo não mira o jogador novo, mas revida:** o jogador falso a 5 blocos de um piglin em `FUGINDO`: o `ATTACK_TARGET` vazio por 60
   tiques; o jogador o fere → o alvo é o jogador (a correção).
3. **Não revida o pesadelo:** uma criatura ferindo o piglin: nenhum `ANGRY_AT` nela, o piglin passa a `BUSCANDO`. O mesmo com o hoglin.
4. **O wither:** em `FUGINDO`, `getTarget()` nulo com o piglin ao lado; ferido pela criatura, continua nulo.
5. **O despawn solta o que pegou:** um piglin marcado e persistente com uma espada de ferro pegada (a queda garantida), a saída forçada: o
   piglin sai do mundo e cai EXATAMENTE 1 espada de ferro; o nomeado não sai (a correção).
6. **O diretor não põe à noite:** o `FORA_DA_NOITE` recusa em 18.000 e deixa em 23.500.
7. **A presa:** uma criatura em `ESPREITA`, um piglin na rua e outro abrigado: ela escolhe o da rua; o jogador falso aparece à vista dela →
   a presa cai em ≤ 4 tiques (a correção).
8. **O ghast sobe:** em 300 tiques depois do início, ≥ 16 blocos acima de onde estava, sem alvo.
9. **O controle:** com o relógio em 6.000, o piglin marcado mira o jogador falso a 5 (nada da noite age).

### 8.3 A ferramenta nova (`mods/dev`, nunca entra no pack)

`/dd nether noite estado RAIO NOME` grava `saida/NOME/noite.json`: por mob marcado a até RAIO, o tipo, o estado, o abrigo (a posição, a
luz do céu, a de bloco, a distância), o tique em que abrigou, se está a céu aberto agora, se é persistente, quantos jogadores o rastreiam
(a conta da seção 5), o `ATTACK_TARGET`; o resumo: abrigados/total, a mediana e o p90 do tempo até abrigar, os descartados da noite, os
soltos no chão, as presas escolhidas e os mortos por pesadelo. `/dd nether noite forcar on|off` liga a fuga num mundo que não é do tipo (só
testes). O agregado por script: `lab/mede_noite_nether.py` (lê a série de `noite.json` e escreve o histograma do tempo até abrigar e da luz
do céu dos abrigos) e a linha na tabela do `docs/arquitetura/01-ambiente.md`.

### 8.4 As provas no jogo (roteiros novos em `mods/dev/roteiros/`, a semente 20261003)

| roteiro | passos | passa se (PROPOSTA) |
|---|---|---|
| `topo-nether-e4-panico.txt` | `distancia 12`, `mundo teste_e4_panico 20261003 normal`, 200 blocos fora do ponto (a bolha desliga), `dd ir_povoado metropole 3 0 30`, o jogador no CRIATIVO num telhado a ~20 acima da rua, `criaturasDaNoite false`, `time set 11500`, `doDaylightCycle true`; o `dd nether noite estado 96` em 12.000 e a cada 5 s até 13.000; `foto` em 12.100, 12.300 e 12.600 | dos piglins a até 64 do jogador em 12.000, **≥ 80% `ABRIGADO` até 12.600** e **0 a céu aberto em 13.000** fora os `SEM_ABRIGO` contados; a mediana até abrigar ≤ 20 s; a velocidade medida anotada |
| `topo-nether-e4-pesadelos.txt` | o mesmo lugar em sobrevivência com a Resistência V, `criaturasDaNoite true` (as criaturas do DIRETOR, a correção), 12 piglins postos na rua aberta, `time set 12550`; 3 min | as mortes de piglin pelo pesadelo > 0 e todas FORA de abrigo; 0 mortes de abrigado; a carne no chão contada |
| `topo-nether-e4-despawn.txt` | `time set 13000` na metrópole com os abrigados; `dd nether contagem 256 antes`; o jogador a 300 blocos e de volta; a contagem; depois o mesmo com `distancia 5` e um piglin persistente posto e um nomeado | 0 marcados fora do alcance de todos depois de 2 s; o persistente fora sai e o item dele fica no chão (1); o nomeado fica (a correção); com a distância 5, 0 marcados a mais de 80 no plano |
| `topo-nether-e4-amanhecer.txt` | de 23.300 a 24.600 na metrópole | todos `SAINDO`/`DIA` até 24.000; o diretor volta a pôr em 23.460 ou depois |
| `topo-nether-e4-biomas.txt` | o ermo de pedra, o vulcão e o deserto, longe de cidade, de 11.900 a 13.200 | o hoglin: abrigado, a caminho ou descartado; o wither: idem nas cavernas do vulcão; o ghast: ≥ 16 acima em 10 s |
| `topo-nether-e4-desempenho.txt` | o centro da metrópole, a distância 12, `dd nether pausar on`, `dd nether encher` até 60, `criaturasDaNoite false`; o tique ao meio-dia e de 11.950 a 13.150 | a régua da seção 7 |
| `topo-nether-e4-antigo.txt` | o tipo `minecraft:overworld`, à noite | nada muda: nenhum estado, nenhum descarte |
| `topo-nether-e4-gametests.txt` | o molde do `topo-nether-e3-gametests` | os 9 da 8.2 verdes no cliente |

### 8.5 Antes de dar por terminado

- Na vaga leve, um módulo por vez (os testes da 8.1); o `:dev` e os GameTests no trem (o cabeçalho do `vaga_leve.sh`).
- `python lab/t_docs.py`.
- Os docs: o `21-as-criaturas.md` (a seção nova **11. A noite dos mobs do Nether**, a 5.3 e a 10.2), o `05-ferramentas-de-teste.md`, o
  `01-ambiente.md` (o `lab/mede_noite_nether.py`), a situação no topo desta especificação e no `00-pedido.md` ("A noite"). O
  `07-a-atmosfera.md` não muda: a hora do pânico lê só o relógio, não o `Ciclo`.

## 9. Os riscos conhecidos

- **O hoglin e o wither quase não cabem em prédio** (3.3): na cidade só o piglin some para dentro; os outros dois dependem de caverna, vão
  largo ou do despawn.
- **O caminho de 16 blocos:** o abrigo a mais de 16 se alcança aos pedaços; no prédio alto, o caminho pela escada pode passar de 256 nós e
  falhar: o `FUGA_TETO` e a nova busca cobrem.
- **A porta de ferro e a porta fechada por fora:** o piglin só abre a de madeira (`BlockTags.WOODEN_DOORS`).
- **O jogador dentro do abrigo:** o abrigo nunca é escolhido a menos de 16 do jogador, mas o jogador pode entrar depois: o piglin acuado
  luta (3.5).
- **A presa na tela:** na `PROCURA` o pesadelo pode matar um piglin à vista do jogador.
- **O som de recuo** é o do jogo (o piglin ainda é o do jogo até o redesenho, que é "para depois").
- **A 1ª noite com a bolha** (4.3).

## 10. O que fica fora desta etapa

- O redesenho das criaturas e os piglins em bando (para depois).
- Pôr mobs do Nether à noite (a pergunta 5).
- O despawn do persistente de DIA; o parado fora da simulação (pergunta 14).
- Repelir os mobs da base do jogador.
- O lampião na mão dos piglins, a fogueira dos piglins, qualquer luz gerada (nada gerado aceso).
- Mudar a bolha do início (a pergunta 4).
- O nascer dos pesadelos longe dos abrigos (a pergunta 15).
- O portal e os bosses.

## 11. As perguntas ao dono

1. O ghast não cabe em prédio. O padrão: ao anoitecer ele sobe (24 a 40 blocos acima do chão), se afasta do jogador e some quando sai da
   distância de renderização. As alternativas: ele fica onde está (os pesadelos não o alcançam no ar), ou some na hora, fora da vista.
2. O abrigo é seguro? O padrão: o pesadelo nunca começa a caçar um mob que já está escondido, e larga o que se escondeu; só morrem os que
   ficam na rua. A alternativa: o pesadelo também entra e mata os escondidos que ele enxerga (como rói o abrigo do jogador).
3. O mob do Nether revida o pesadelo? O padrão: nunca; à noite os 4 só fogem, e o pesadelo sempre vence. A alternativa: eles revidam e
   podem atordoar o pesadelo, o que protege o jogador perto deles.
4. A 1ª noite com a bolha de 100 blocos: o jogador parado no ponto não vê a 1ª correria (fora do ULTRA). O padrão: a bolha segue até o 1º
   amanhecer. Acabar no 1º crepúsculo só ajuda junto com a pergunta 5.
5. À noite o diretor para de pôr mobs (o bairro novo em que o jogador entra à noite está vazio). A alternativa: ele põe mobs já escondidos
   dentro dos prédios, fora da vista, e quem entra num prédio escuro encontra piglins quietos.
6. O piglin escondido e o jogador: o padrão é atacar quem chega a até 6 blocos (acuado), sair um pouco atrás e voltar. A alternativa: ficar
   quieto mesmo com o jogador ao lado.
7. A hora da fuga: às 12.000 (o crepúsculo, com luz para ver) ou só às 12.600, quando aparecem os pesadelos?
8. "Fora da render distance": a distância em que o servidor manda o mob ao jogo (o padrão; 128 blocos, 160 o ghast, vezes a "distância das
   entidades", no máximo a distância de renderização × 16) ou a distância em que o jogo de fato desenha o mob (67 a 101 para o piglin)?
9. O pesadelo caçando um piglin pode aparecer na tela? O padrão: rondando, nunca (ele larga a presa se entrar na tela); procurando o
   jogador, pode. A alternativa: nunca à vista.
10. O que o piglin pegou do chão cai onde ele sumiu (o padrão), ou some junto?
11. A trégua da noite entre os 4 (sem briga do piglin com o wither, sem caça ao hoglin), com o revide contra o jogador mantido: está bom?
12. O hoglin e o wither se escondem em cavernas, viadutos, garagens e no metrô (eles não passam por porta comum). Está bom, ou eles também
    entram nos prédios?
13. O pesadelo que caça um mob do Nether avisa e dá o bote, como faz com o jogador (o padrão: não; o golpe direto)?
14. O mob parado fora da distância de simulação (o chunk que não anda), dentro da distância de renderização: fica parado na rua (o padrão)
    ou some também?
15. O nascer dos pesadelos a menos de 12 blocos de um mob escondido: liberado (o padrão) ou proibido (o que muda onde as caçadoras e o
    ensino da 1ª noite aparecem)?
