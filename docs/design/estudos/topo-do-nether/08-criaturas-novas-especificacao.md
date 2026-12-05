---
title: Topo do Nether, as criaturas novas: a especificação (o dragão deformado, as gárgulas, os anjos adormecidos)
atualizado: 04/12/2026
cobre: a especificação técnica, já com as correções da crítica (o quadro no alto), das 3 criaturas que o dono pediu em 04/12/2026 ("Pode fazer as três juntas, do jeito que você propôs"). Para cada uma, as entidades (o mod, os atributos, o salvamento e o drop), o comportamento (o voo, o mergulho, a pedra, o despertar, o olhar), a luz, a convivência com os pesadelos, com os mobs do Nether e com a noite, o lugar de cada uma (o diretor e a geração das Ruínas, sem mudar bloco), a variação pelo UUID parte a parte, com as texturas, a paleta e o orçamento de vértices, a divisão em uma base e 3 frentes paralelas, as provas (GameTests, a raridade medida, as fotos, o desempenho, as digitais) e as perguntas ao dono. O pedido está no 00-pedido.md, na seção "A aprovação da retexturização e o pedido das criaturas novas". A base sai do main c4936949; a implementação vai nos ramos novo-base, novo-dragao, novo-gargula, novo-anjo e na integração novo.
---

# Topo do Nether: as criaturas novas

> Esta especificação foi escrita em 04/12/2026 só com leitura e passou pela crítica no mesmo dia: o quadro das correções vem logo
> abaixo, e o texto já está corrigido (cada seção mexida tem a nota "Correção X"). O pedido está em [[00-pedido]], seção "A
> aprovação da retexturização e o pedido das criaturas novas", com a resposta do dono logo abaixo, e na memória
> [[mudanca-de-rumo-topo-do-nether]]. **Os sons ficam fora:** entram sons provisórios do jogo, só por referência no `sounds.json` e sem
> arquivo novo. O dono gera os de verdade no ElevenLabs depois da atualização do [[07-sons-das-criaturas-do-nether]].
> Os nomes do jogo foram conferidos com `python lab/fonte_mc.py` (1.20.1, Mojmap), e a lista está na seção 0.2. **Quem decide é o
> `gradlew.bat build`.** Todo número que o dono não deu vem marcado como **PROPOSTA**. Vale o número medido no jogo
> ([[medido-no-jogo-vale]]).
> **Os worktrees:**
> - a base: `C:/Users/pedro/.devilsden-build/wt-novo-base`, o ramo `novo-base`, saído do main `c4936949`;
> - as frentes: `wt-novo-dragao`, `wt-novo-gargula` e `wt-novo-anjo`, saídas do commit da base;
> - a integração: `wt-novo`, o ramo `novo`.

## As correções da crítica (04/12/2026)

A crítica adversária leu a fonte 1.20.1 e o repositório e achou 7 defeitos que quebram (A1 a A7) e os ajustes B, C, D, E e F. O que foi
aceito, recusado ou aceito em parte, com o porquê, e quem faz:

| | a correção | a decisão | o porquê | quem faz |
|---|---|---|---|---|
| A1 | o tipo pelo `getOptional` (o registro tem o porco como padrão) | aceita | o `get` de um id ausente devolve o `EntityType.PIG` | a base (`LugarDoNether.tipoDoDragao`, `EstatuasNoChunk.criar`) |
| A2 | o `u` por um SplitMix64 local das Ruínas; a assinatura nova do `alvos`; o alvo `floor(round_ghasts / 3 + u)` | aceita, com a proposta do arredondado | as Ruínas não dependem do criaturas; a razão segue o alvo de ghasts que vale de fato | a base (`PopulacaoDoNether`, `ComandosNether`); o `mede_noite_nether.py` fica com a frente do dragão |
| A3 | o dragão some só fora dos 128 (`removeWhenFarAway`); à noite o diretor põe SÓ o dragão; a regra da hora libera o dragão | aceita | sem isso ele some na hora, ao acaso à vista, e zera ao anoitecer | a base; o teto `y do alvo + 72` no cruzeiro fica com a frente do dragão; a pergunta 6 ao dono |
| A4 | o olhar até 128 (o rastreio e o desenho); a previsão pela variação guardada no `OlharSobreOAnjo`, nunca pelo `yRotO` | aceita | entre 96 e 128 o jogador vê o anjo andar; o `yRotO` não anda no jogador de teste | a frente do anjo |
| A5 | o anjo com `trackedUpdateRate(1)` | aceita | sem o resto da rede depois do olhar | a base (`RegistroDasNovas`) |
| A6 | o `ACORDADO` fora do pânico conta como `DORMENTE` para o dano, a IA e o sono; a conta da transição a cada 10 tiques | aceita | a transição pedia o olhar com a conta desligada | a base (`AnjoAdormecido.comoPedra`); a conta da transição com a frente do anjo |
| A7 | o planar com descida até 70° e a espiral rente à fachada | aceita | a 40° a torre de 96 pede 114 de horizontal | a frente da gárgula |
| B1 | as estátuas só num mundo novo | aceita no efeito, recusada no meio | o `Rodovias` é refeito a cada abertura do servidor, então não marca o nascimento; a marca `estatuas` (o `SavedData`) liga só quando o arquivo dela nasce junto de um mundo ainda não inicializado (`isInitialized()` falso), no molde da `ChaveDaQuedaNaMetropole` | a base (`MarcaDasEstatuas`) |
| B2 | o passo depois do laço dos `DEPOIS`, a última linha antes do `return` | aceita | depois do `Rua4R` ainda rodam as obras e os carros | a base (`Estrada`) |
| B3 | o Volume pelo `rodovias.volume(p, planta.explosoes())`; os lugares sorteados (cantos 50%, meio da borda 30%, degrau 20%; o anjo na frente 40%, lado 35%, fundos 25%, a 1,5 do eixo da porta) | aceita | [[nada-com-cara-de-padrao]] | a base passa o Volume; os pontos com as frentes da gárgula e do anjo |
| B4 | a estátua não é empurrada, não fica no ar, não gira | aceita | o `isPushable`, o `noGravity` do `FlyingMoveControl` e o controle do corpo | a base; a conferência do giro (±0,5°) nos GameTests das frentes |
| B5 | o som e as partículas da pedra no `hurt` | aceita | com a imunidade o jogo só toca o `ATTACK_NODAMAGE` | a base (`PedraDaEstatua.faisca`) |
| B6 | o `createBodyControl` do dragão (o corpo segue o `yRot`) | aceita | sem ele a cabeça fica torta no voo | a base |
| B7 | os atributos registrados, com o `FLYING_SPEED` na gárgula | aceita | sem eles o `create` quebra | a base (o `defaultAttributes` do construtor) |
| B8 | o teste do dragão fora da fuga pelo `infoSeHouver == null` e o estado `DIA` | aceita | o `estado(mob)` nunca é nulo | a base (`GameTestsNovasBase.oDragaoFicaForaDaFuga`) |
| B9 | a gárgula só plana para chunks que rodam entidades | aceita | senão ela para no ar e amanhece flutuando | a frente da gárgula |
| B10 | sem a membrana de phantom no drop | aceita | o nome de um mob que não existe no mundo; a pergunta 7 ao dono | a base (a tabela de loot) |
| B11 | o dragão em todo mundo do tipo do ermo, não nos saves da 0.2.4 de tipo `minecraft:overworld` | aceita | esses saves não têm o diretor | o texto (o quadro, item 2) |
| C1 | as veias de Carne-viva nos couros Vinho-podre e Preto-escama | aceita | a régua dos 30 de luma (o dono é daltônico) | a frente do dragão (o pytest) |
| C2 | a órbita de Preto-fuligem em volta do olho da gárgula | aceita | a Brasa fica a 15 do Arenito-encardido | a frente da gárgula |
| C3 | a borda da fenda do anjo a ≥ 30 da pedra e do miolo, ou sem borda | aceita | a Carne-viva fica a 3 da Pedra-de-túmulo | a frente do anjo |
| D1 | todas as cores da seção 6 no `comum.py` já na base | aceita | as 3 frentes não editam o mesmo dicionário | a base (`PALETA_DAS_NOVAS`, fora da `PALETA_COMUM` para não mexer nas texturas de hoje) |
| D2 | as linhas dos roteiros no `05-ferramentas-de-teste.md` com a integração | aceita | o arquivo é um só | a integração |
| E1 | a prova de "nenhum bloco muda" | aceita em parte | o pedido de um `WorldGenLevel` de mentira foi recusado: o JUnit roda sem o `Bootstrap` do jogo, e o `WorldGenLevel` puxa os registros. A prova é dupla: o `EstatuasNoChunk` só fala com o chunk por duas interfaces puras (o `LeitorDoChunk`, que só lê, e o `Criador`, que só cria entidade; nenhuma tem `setBlock`), testadas no `EstatuasNoChunkTest`, e o GameTest `asEstatuasNaoMudamBloco` compara os blocos antes e depois. Aceito: os testes novos não imprimem hash em `[medida]` | a base |
| E2 | o desempenho do cliente medido no `novo-cidade`, com o número contado pelo `/dd novas estado`; a laje com o contado × 1,5 | aceita | 24 estátuas não representam a metrópole | a integração |
| E3 | o `oDragaoSemFogo` vira o `oDragaoNaoSomeAVista` | aceita | não existe código de fogo para testar | a frente do dragão |
| F | as perguntas 6 e 7 ao dono | aceita | | a seção 14 |

Nenhuma correção foi recusada por inteiro. As duas recusas parciais (o meio da B1 e o `WorldGenLevel` de mentira da E1) mantêm o efeito
que a crítica pedia.

## O quadro das decisões (04/12/2026; o dono pode mudar qualquer uma; as perguntas estão na seção 14)

1. **As 3 são entidades nossas do mod `criaturas`:**
   - `devilsden_criaturas:dragao_deformado`;
   - `devilsden_criaturas:gargula`;
   - `devilsden_criaturas:anjo_adormecido`.

   Os IDs seguem em português e sem acento ([[ids-em-portugues]]). A arte é nossa e feita do zero: o modelo é nosso (uma
   `LayerDefinition` com o nosso `HierarchicalModel`) e a textura é gerada por código no `lab/`. Nada é copiado da Mojang nem
   recolorido ([[arte-texturas-e-modelos]]).
2. **O dragão é posto pelo `DiretorDoNether`,** como um 5º tipo (`Mob.DRAGAO`):
   - o alvo dele é ~1 para cada 3 ghasts, pela conta da seção 2.6;
   - ele prefere o céu sobre as cidades e some como o ghast (o despawn do jogo, sem a persistência);
   - ele vale em todo mundo do tipo do ermo (os saves da 0.2.4, do tipo `minecraft:overworld`, não têm o diretor nem nenhum mob do
     Nether; a correção B11).
3. **As gárgulas e os anjos nascem com os prédios:** um passo novo no fim do `Estrada.place` (a feature das Ruínas, que roda chunk a chunk)
   põe as estátuas como **ENTIDADES** e **não muda nenhum bloco**. Por isso as digitais do trem ficam iguais (a seção 9.5). Elas são
   persistentes e **só num mundo novo** (a correção B1): num save de antes, nenhuma estátua em lugar nenhum.
4. **A estátua é um estado, não um bloco:**
   - de dia, a gárgula (a PEDRA) e o anjo (o DORMENTE) não têm IA (o `isImmobile`) e não fazem som;
   - nesse estado elas são imunes a tudo, menos ao `/kill`, ao vazio e ao jogador criativo;
   - são sólidas ao toque (o `canBeCollidedWith`) e caem se o apoio sumir: nada fica flutuando.
5. **O relógio é o mesmo da fuga dos mobs do Nether** (o `NoiteDoNether`, no terra):
   - a gárgula e o anjo acordam em 12.000 mais a rampa do UUID (de 0 a 299 tiques), junto do pânico dos piglins;
   - a gárgula volta ao poleiro a partir de 22.500 mais a rampa, e as duas voltam à pedra até 23.459 mais a saída do UUID (≤ 24.000);
   - os GameTests forçam o relógio (`relogioDosTestes`).
6. **A luz afasta o dragão e as gárgulas pelas mesmas regras dos pesadelos** (a `Percepcao` do criaturas):
   - a **luz de bloco ≥ 8** no alvo impede o mergulho e o pouso, e a luz de bloco ≥ 8 nos pés da gárgula a freia de 30 a 50%;
   - a **luz na mão afasta só no FACHO** (`Percepcao.noFacho`: apontada para a criatura, a até 8 blocos, no cone de ±35°). O jogador de
     tocha na mão no escuro continua sendo atacado se não virar a luz para ela.
   - **A luz não afeta o anjo:** só o olhar o para.
7. **O olhar do anjo** junta o cone da TELA (os 80° para cada lado, o mesmo do `LugarDeNascer.naTela`), a até 128 blocos (o rastreio e o desenho; a correção A4), com a
   linha VISUAL livre (o vidro deixa ver) para um de 3 pontos do corpo.
   - Vale para QUALQUER jogador que não seja espectador.
   - Na dúvida, ele congela: o olhar é previsto 2 tiques à frente, a memória do olhar dura 6 tiques e, quando o orçamento de raios acaba,
     o anjo conta como olhado.
8. **Convivência (a seção 5):**
   - as 3 só caçam o jogador;
   - os pesadelos e os mobs do Nether não as caçam, e elas não os caçam;
   - os pesadelos não seguem o barulho delas (a tag nova `#devilsden_terra:criaturas_novas` no ouvido);
   - o dragão fica fora da fuga da noite e é o ÚNICO que o diretor põe à noite (ele caça de noite também; a correção A3 e a pergunta 6);
   - as estátuas ficam fora do diretor, do teto global, da fuga e do despawn;
   - as estátuas dentro da bolha dos 100 blocos do início não acordam enquanto a bolha está ativa.
9. **A variação vem do UUID,** pela `VariacaoDoNether` de hoje e com um sal por traço. Mistura texturas prontas com partes que ligam e
   desligam (o `PecasLigaveis`), no mesmo esquema da retexturização. Nenhum traço opcional aparece em todas. O UUID das estátuas sai da
   posição e da semente (a seção 7.3), e por isso a mesma semente mostra a mesma cara no mesmo lugar.
10. **As cores vão pelo nome, pelo hex, pelo RGB e pela luma Rec. 709** (o dono é daltônico). Todo detalhe se lê pela clareza, com pelo
    menos 30 de diferença de luma.
11. **Os cemitérios ainda NÃO existem no gerador das Ruínas** (estão no plano da rota nova, `docs/design/estudos/rota-nova/LEIA.md`). A trava
    de coerência foi aplicada: os anjos vão às **igrejas, às praças das vilas e aos parques das metrópoles**, e o passo das estátuas deixa
    a porta `anjoEm(...)` para o gerador dos cemitérios chamar quando vier (a pergunta 3).

## 0. O que já existe e o que se reaproveita

### 0.1 No nosso código

| peça | onde | para quê, aqui |
|---|---|---|
| `DiretorDoNether`, `PopulacaoDoNether`, `LugarDoNether`, `ParametrosDoNether`, `FugaDoNether`, `DespawnDaNoite` | `mods/ruinas/.../nether/` | o dragão entra como o 5º tipo: o alvo, o lugar, o criar, a marca, o teto de 60, o despawn da noite; ele fica fora da fuga |
| `NoiteDoNether` (`relogioDe`, `emPanico(hash, dayTime)`, `rampa`, `saida`, `relogioDosTestes`) | `mods/terra` | o relógio das estátuas |
| `ProtecaoDoInicio.bloqueia(level, x, z)` | `mods/terra` | as estátuas na bolha não acordam |
| `Percepcao` (`luzDeBlocoNosOlhos`, `temLuzNaMao`, `noFacho`, `linhaLivre`, `linhaSemColisao`, `CLARO_DESDE` = 8) e `NumerosDaCaca.FREIO_MIN/MAX` (0,30 a 0,50) | `mods/criaturas` | a luz que afasta, com as mesmas regras dos pesadelos |
| `LugarDeNascer.naTela(olho, olhar, ponto)` (público), `ParametrosDaNoite.COS_DO_CONE_DA_TELA` (80°), `Visao.DISTANCIA_QUADRADA` (96²) | `mods/criaturas` | a conta do olhar do anjo |
| `OuvidoDaCriatura.doNether` | `mods/criaturas` | passa a descartar também o barulho da tag nova |
| `VariacaoDoNether`, `PecasLigaveis`, `EstadoDoDesenho`, `TexturasDoNether`, `AparenciaForcada`, `MedidorDoDesenho.contarNether` | `mods/criaturas` (main e client) | a variação, as partes, o estado no cliente, as fotos, a medida |
| `lab/gera_texturas_nether.py`, `lab/texturas_nether/comum.py` | `lab/` | o gerador com `--so dragao|gargula|anjo` |
| `Estrada.place` → `Construcao.construir` → `rodovias.plantasPerto(...)`, `Planta.predios()`, `Predio` (tipo, lote, andares, piso, estado, frente, semente), `Volume` | `mods/ruinas` | onde as estátuas ficam (o passo novo no fim) |
| `/dd tex vitrine`, `/ddc tex estado|variante|expressao`, `/dd nether noite relogio`, `/dd nether estado`, `/dd nether pausar` | `mods/dev` | as fotos e a medida |

### 0.2 No jogo (conferido no `lab/fonte_mc.py`, 1.20.1)

- **O `Phantom` é o molde do dragão,** sem herdar dele (as classes de dentro dele são internas e ficam fora de alcance).
  - As fases `AttackPhase.CIRCLE` e `SWOOP`.
  - O `PhantomMoveControl`: o giro de 4° por tique, a velocidade que se aproxima de 1,8 e o `setDeltaMovement(... .scale(0.2))` direto.
  - O `PhantomSweepAttackGoal`: o golpe quando a `getBoundingBox().inflate(0.2)` toca a caixa do alvo, e o fim do mergulho no
    `horizontalCollision` ou no `hurtTime > 0`.
  - O `PhantomAttackStrategyGoal`: a âncora a +20 a +40 acima do alvo e o próximo mergulho em 8 a 11 s.
  - O `PhantomLookControl`, que fica vazio.
- **O `FlyingMob` (o pai do `Ghast` e do `Phantom`):** o `travel` próprio, sem dano de queda. O `Ghast.createAttributes`: a vida 10 e o
  seguir 100. O `Ghast` e o `Phantom` sobrescrevem o `shouldDespawnInPeaceful` para verdadeiro.
- **`FlyingMoveControl(Mob, int maxTurn, boolean hoversInPlace)`:** usa o `Attributes.FLYING_SPEED` no ar e o `MOVEMENT_SPEED` no chão;
  com o `hoversInPlace` falso, a gravidade volta quando ele para. Junto vai o `FlyingPathNavigation(Mob, Level)`.
- **`LivingEntity.aiStep`:** com o `isImmobile()`, o `serverAiStep` não roda, mas o `travel` roda (a gravidade continua). É assim que
  a estátua cai se o apoio sumir.
- **A imunidade e o choque:**
  - o `Entity.isInvulnerableTo(DamageSource)`;
  - o `DamageTypeTags.BYPASSES_INVULNERABILITY` (o `/kill` vira um `genericKill`, pelo `LivingEntity.kill`, e o vazio também passa);
  - o `Entity.canBeCollidedWith()` (o molde do barco e do shulker).
- **`Mob.checkDespawn`:** no Pacífico, apaga **antes** de olhar a persistência (`shouldDespawnInPeaceful`). Por isso as estátuas
  sobrescrevem o método para falso, senão o Pacífico apagaria todas de vez.
  - `setPersistenceRequired()` e `removeWhenFarAway` são os do jogo.
  - O `NaturalSpawner` não conta o persistente no teto de mobs.
- **`Monster.isPreventingPlayerRest(Player)`:** as estátuas devolvem falso enquanto estão de pedra (o sono de dia na tempestade).
- **A entidade posta na geração:**
  - o `WorldGenRegion.addFreshEntity` → `ProtoChunk.addEntity(Entity)` faz `entity.save(tag)` e guarda o NBT no chunk;
  - o molde é o `OceanMonumentPieces`: o `EntityType.ELDER_GUARDIAN.create(worldGenLevel.getLevel())`, o `moveTo` e o
    `addFreshEntityWithPassengers`;
  - ⚑ o construtor e o `save` rodam na thread da geração (o risco 11.1).
- **`Entity.uuid = Mth.createInsecureUUID(random)`** (aleatório) e o `setUUID(UUID)`.
- **`GameTestHelper.makeMockServerPlayerInLevel()`:** é **criativo** (o `isCreative` devolve verdadeiro). O jogador de teste em
  sobrevivência segue o molde do `GameTestsE5`.

## 1. As entidades

| | o dragão deformado | a gárgula | o anjo adormecido |
|---|---|---|---|
| a classe | `novas/dragao/DragaoDeformado extends FlyingMob implements Enemy` | `novas/gargula/Gargula extends Monster` | `novas/anjo/AnjoAdormecido extends Monster` |
| a categoria | `MONSTER` | `MONSTER` (persistente: fora do teto de mobs) | `MONSTER` (persistente) |
| a caixa (PROPOSTA) | 2,2 × 1,3 | 0,9 × 1,6 | 0,8 × 2,1 |
| o rastreio | 10 chunks (o do ghast) | 8 chunks | 8 chunks, `.trackedUpdateRate(1)` (a posição a cada tique: sem o resto da rede depois do olhar; a correção A5) |
| o desenho até | o do jogo (~120 blocos pela caixa) | **128 blocos fixos**: a estátua tem de parecer decoração, sem surgir do nada a 70 blocos | 128 fixos |
| a navegação | nenhuma: o controle de voo próprio (2.2) | `FlyingPathNavigation` + `FlyingMoveControl(this, 20, false)`; sem dano de queda | a do chão (a do jogo); não abre porta |
| o salvamento | o do jogo, sem a persistência; some só fora dos 128 (`removeWhenFarAway(d2)` = `d2 > 128²`, nunca pelo sorteio; a correção A3); no Pacífico, sai | **persistente** (`setPersistenceRequired`); `shouldDespawnInPeaceful` falso; no Pacífico fica de pedra | o mesmo da gárgula |
| a vida | 40 | 30 | 60 |
| a armadura | 2 | 6 | 12 |
| o dano | a mordida 6, o arranhão 4 | 4 (as garras) | 6 |
| a velocidade | o cruzeiro 0,6 e o mergulho 1,4, nas unidades do `PhantomMoveControl` (≈ 8 e ≈ 19 blocos/s) | no chão 0,28; no ar (`FLYING_SPEED`) 0,55; o planar 0,5 bloco/tique | 0,32 (perto da do pesadelo, 0,34) |
| o seguir | 64 | 40 | 48 |
| a resistência ao empurrão | 0,3 | 0,5 | 1,0 (pedra) |
| o XP | 10 | 6 | 8 |
| o drop (a tabela `data/devilsden_criaturas/loot_tables/entities/<id>.json`) | osso 0 a 2, couro 0 a 1 (sem a membrana: a correção B10 e a pergunta 7); com o saque do jogo | cascalho 0 a 2, pederneira 0 a 1 (30%) | pedregulho 0 a 2 |

- **Todos os números são PROPOSTA.** Os de referência: o jogador tem 20 de vida, o phantom 20 de vida e 6 de dano, o ghast 10 de vida, e o
  pesadelo tem 40 de vida, 4 de dano e 0,34 de velocidade.
- **Nenhum dropa obsidiana**, que é só dos bosses ([[05-etapa5-especificacao]]); o `PiglinLootTest` tem um irmão por criatura que
  confere isso.
- **Os itens exclusivos** ficam para o overhaul do loot ([[loot-overhaul-futuro]]) e entram na pergunta 4.
- Nenhum tem `SpawnPlacements` nem entrada nos biomas: só o diretor, a geração e os comandos as põem.
- **Os sons provisórios** vão por referência a eventos do jogo (`"type": "event"`), num `sounds.json` que a base escreve de uma vez.
  Quando o dono gerar os sons de verdade, troca-se só o json:
  - o dragão: `dragao.ambiente` → `entity.phantom.ambient`, `.asa` → `entity.phantom.flap`, `.mergulho` → `entity.phantom.swoop`,
    `.mordida` → `entity.phantom.bite`, `.dor` e `.morte` → os do phantom;
  - a gárgula: `.acordar` → `block.basalt.break`, `.asa` → `entity.phantom.flap`, `.golpe` → `entity.ravager.attack`, `.dor` →
    `block.stone.hit`, `.morte` → `block.stone.break`, `.petrificar` → `block.deepslate.place`;
  - o anjo: `.passo` → `block.stone.step` (só quando ninguém olha, e o jogador ouve), `.golpe` → `block.stone.hit`, `.dor` →
    `block.stone.hit`, `.morte` → `block.stone.break`. O anjo não tem voz.

## 2. O dragão deformado

### 2.1 As peças (o pacote `novas/dragao/`)

| peça | faz |
|---|---|
| `DragaoDeformado` | a entidade: a fase (`CIRCULO`, `MERGULHO`, `SUBIDA`), a âncora (`anchor`, no NBT `AX/AY/AZ`, como o phantom), o ponto do voo, o golpe escolhido; `shouldDespawnInPeaceful` verdadeiro; `getAmbientSound` |
| `VooDoDragao extends MoveControl` | o controle do voo: a conta do `PhantomMoveControl` com os parâmetros nossos e a subida quando bate na parede |
| `MetaDoAlvoDoDragao` (alvo 1) | o jogador em sobrevivência mais perto a até 64 no plano, a cada 20 tiques; perde o alvo a 96 |
| `MetaDaEstrategia` (1), `MetaDoMergulho` (2), `MetaDoCirculo` (3) | o equivalente das 3 metas do phantom |
| `AlturaDoCeu` (conta pura + a leitura) | a altura do cruzeiro acima dos telhados (2.3) |
| `ParametrosDoDragao` | os números |

### 2.2 O voo e o círculo

- **O controle (`VooDoDragao`):** é a conta do `PhantomMoveControl` com outros números:
  - o giro de 4°/tique no cruzeiro e de 8° no mergulho;
  - a velocidade se aproxima de 0,6 no cruzeiro e de 1,4 no mergulho;
  - o vetor de 0,2 por tique e o atrito do `FlyingMob`;
  - no `horizontalCollision`, ele **sobe** 4 blocos antes de seguir, em vez de dar a meia-volta do phantom: no meio dos prédios, a
    meia-volta o prendia entre duas torres.
- **O círculo (`MetaDoCirculo`):**
  - o raio de 18 a 36 e o sentido sorteados pelo UUID;
  - o ponto avança 15° quando o dragão chega a 2 blocos dele, como no phantom;
  - a altura vem da 2.3; a âncora vai sobre o alvo, ou, sem alvo, sobre o lugar de nascer.
- **As asas** batem pelo tique no cliente, e a pose do planar (as asas abertas e paradas) dura de 20 a 60 tiques entre as batidas, sorteados.
  No mergulho, as asas se fecham para trás.

### 2.3 A altura: "voando alto sobre as cidades"

> **Correção A3:** a altura do cruzeiro é `min(o telhado mais alto das 9 amostras + 20 a 32, y do alvo + 72)`; sem alvo, a altura do
> lugar de nascer + 72. A frente do dragão faz.

- A altura do cruzeiro é o **mais alto** de 9 amostras do mapa `MOTION_BLOCKING` (o centro e 8 pontos do círculo), lidas só nos chunks
  carregados (`getChunkNow`; sem chunk, a amostra é ignorada), **mais 20 a 32** (pelo UUID).
- As amostras se refazem a cada nova âncora, o que dá no máximo 9 leituras de mapa a cada 3 a 6 s.
- Na metrópole, ele fica acima da torre mais alta do círculo; no ermo, fica a ~20 a 32 do chão.

### 2.4 O mergulho, a mordida, o arranhão e a subida

1. **`MetaDaEstrategia`** (a cada 6 a 12 s, sorteados; no phantom são 8 a 11 s): passa ao `MERGULHO` se **tudo** valer:
   - o alvo é válido;
   - está a céu aberto (o mapa `MOTION_BLOCKING` na coluna dele está até a altura dos olhos dele);
   - a linha COLLIDER do dragão até o meio do corpo do alvo está livre (`Percepcao.linhaSemColisao`);
   - o alvo **não está na luz** (2.5).

   Senão, a âncora vai para cima do alvo e ele espera o próximo turno. Ou seja: **dentro dos prédios e nos becos fundos, o dragão não
   entra**; ele caça nos telhados, nas avenidas e no ermo.
2. **No `MERGULHO`:**
   - o golpe é sorteado por mergulho: a mordida (60%, dano 6, a boca abre) ou o arranhão das garras traseiras (40%, dano 4);
   - o ponto do voo é o meio do corpo do alvo;
   - o golpe sai quando a `inflate(0.4)` toca a caixa do alvo, pelo `doHurtTarget` com o dano do golpe;
   - o mergulho termina no golpe, no `horizontalCollision`, no `hurtTime > 0` (o jogador o acertou), no alvo que entrou na luz ou no
     facho (2.5) ou depois de 6 s.
3. **Na `SUBIDA`:** a âncora fica a +20 a +32 sobre o alvo, na velocidade do cruzeiro, até ele chegar a ela. Depois volta ao `CIRCULO`.
4. **Sem fogo** e sem projétil, em lugar nenhum ([[sem-fogo-nem-lava]]; a lore: o inferno frio).

### 2.5 A luz (as regras dos pesadelos)

- **O mergulho não começa** com a luz de bloco nos olhos do alvo ≥ 8 (`Percepcao.luzDeBlocoNosOlhos ≥ CLARO_DESDE`): a tocha posta, a
  lanterna, a fogueira acesa e o lampião posto.
- **No mergulho**, a cada tique:
  - se o alvo entra na luz, ou se o alvo está com a luz na mão e com o dragão no FACHO dele (`Percepcao.noFacho`: a até 8 blocos, no
    cone de ±35°, com a linha livre), o mergulho termina e ele sobe;
  - a âncora seguinte fica a 16 a 24 blocos **para longe** daquela luz, por 10 a 20 s.
- **A luz na mão sozinha**, fora do facho, **não** afasta, como nos pesadelos (5.2 do doc 21). O jogador de tocha na mão tem de **virar a
  luz** para o dragão que desce. Isso responde ao "literalmente sem medo" do dono sem tirar o que ele aprovou ("a luz afasta").
- **A luz do céu não conta** (o dragão caça de dia).

### 2.6 A raridade: ~1 para cada 3 ghasts (o `PopulacaoDoNether`)

- **O alvo dos ghasts não muda:** `round(3 × fd + 1 × (1 − fd))`, com `fd` = a fração de amostras no deserto.
- **O alvo dos dragões** (a correção A2) usa o alvo dos ghasts que vale de fato, o **arredondado**: `dragoes = floor(ghasts / 3 + u)`.
  - `u ∈ [0, 1)` é um SplitMix64 local das Ruínas sobre (o UUID do jogador, `gameTime / DRAGAO_JANELA`), sem importar nada do criaturas;
    estável por 5 minutos de jogo, para o alvo não piscar a cada segundo.
  - A assinatura passa a `alvos(px, pz, discos, biomas, pacifico, UUID jogador, long gameTime)`, e o `record Alvos` ganha `dragoes`.
  - A média é exatamente `ghasts / 3`: no deserto inteiro (3 ghasts) dá 1 dragão sempre; com 1 ghast, 1 dragão em 1 de cada 3 janelas.
  - Nenhum no Pacífico.
- **O lugar (`LugarDoNether`, o tipo `DRAGAO`):**
  - a coluna no anel de 24 a 128;
  - em **70% das tentativas** (PROPOSTA) a coluna é sorteada dentro de um disco de cidade a até 128 (se houver algum);
  - os pés ficam a +24 a +40 do mapa `MOTION_BLOCKING` da coluna, com a caixa livre (`noCollision`);
  - fora da tela de todos (o cone de 80° até 96), a 24 ou mais do ponto de nascer e de todo jogador;
  - a ≤ 120 em 3D do jogador mais perto (`cabeNoDespawn`: com +40 de altura, o anel efetivo encolhe, e é por isso que a régua vale no
    3D), e fora da bolha.
- **O resto do diretor vale igual:**
  - o `finalizeSpawn(NATURAL)`, a marca `devilsden_nether`, o teto global de 60, a regra da hora (não põe na janela da noite, MENOS o
    dragão: à noite o `tique` deixa na fila e no passo do jogador só o `DRAGAO`; a correção A3);
  - o `esvaziarABolha`;
  - o `DespawnDaNoite`, com o alcance de rastreio de 160 (10 chunks, como o do ghast);
  - o `aquecer`: cria e solta um de cada, agora com o dragão;
  - o tipo sai do registro por `BuiltInRegistries.ENTITY_TYPE.getOptional(id)` (o registro tem padrão: o `get` devolveria o porco; a
    correção A1), porque as Ruínas não dependem do criaturas. Se ele estiver vazio, o `DRAGAO` e as estátuas ficam desligados, com uma
    linha no log.

## 3. As gárgulas

### 3.1 As peças (o pacote `novas/gargula/`)

| peça | faz |
|---|---|
| `Gargula` | a entidade: o estado sincronizado (`PEDRA`, `ACORDANDO`, `ACORDADA`, `VOLTANDO`, `PETRIFICANDO`), o `poleiro` e o `giroDoPoleiro` no NBT, a pose de pedra pelo UUID; o `isImmobile`, a imunidade, o choque e o `isPreventingPlayerRest` falso na pedra; sem dano de queda |
| `MetaDoPlanar` (2), `MetaDoGolpeDaGargula` (3, um `MeleeAttackGoal` com a navegação do voo), `MetaDeVoltarAoPoleiro` (1), `MetaDeVigiar` (4: acordada no poleiro, a cabeça segue o jogador) | o comportamento |
| `MetaDoAlvoDaGargula` (alvo 1) | a cada 20 tiques: o jogador em sobrevivência a até 40 no plano, com a linha VISUAL dos olhos dela aos olhos dele livre; no máximo **3 gárgulas caçando o mesmo jogador** (PROPOSTA; as outras vigiam) |
| `PoleirosDasGargulas` (conta pura; **no mod ruinas**, 7.2) | onde ficam |
| `ParametrosDaGargula` | os números |

### 3.2 A pedra (o dia)

> **Correções B4 e B5 (feitas na base):** na PEDRA, `isPushable()` é falso e o `push(...)` não faz nada; a entrada em `PETRIFICANDO`/`PEDRA`
> chama `setNoGravity(false)` e `navigation.stop()`; o `yBodyRot` e o `yHeadRot` ficam presos no giro do poleiro. O `hurt` toca
> `gargula.dor` e solta as partículas do bloco quando a fonte é um jogador e a estátua está imune.

- No estado `PEDRA` ela fica **sem IA**, pelo `isImmobile()`: as metas, a navegação e o olhar param, e a gravidade continua.
  - O `noGravity` é falso e o `yya` vai a 0.
  - O `getAmbientSound` é nulo e ela não faz passo.
  - É imune pelo `isInvulnerableTo`: verdadeiro, menos para o `BYPASSES_INVULNERABILITY` e para o jogador criativo. O golpe de espada ou
    de picareta só faz o som e as partículas de pedra (o `block.stone.hit` provisório).
- O `canBeCollidedWith` é verdadeiro: o jogador esbarra nela como esbarra numa estátua.
- **A pose de pedra** é uma de 4 pelo UUID (6.2), com os pés **sempre** no bloco de apoio.

### 3.3 O despertar (o relógio)

- Com `NoiteDoNether.emPanico(uuid.hashCode(), relogioDe(level))` verdadeiro (de 12.000 mais a rampa de 0 a 299 até 23.459 mais a saída):
  `PEDRA` → `ACORDANDO`.
  - São 30 tiques: a textura passa da pedra à acordada, as asas abrem, a cabeça gira e toca o `gargula.acordar`.
  - Depois vem o `ACORDADA`.
- **Não acorda:**
  - na bolha do início ativa (`ProtecaoDoInicio.bloqueia`);
  - no Pacífico;
  - fora do tipo do ermo, onde o relógio do `NoiteDoNether` é o meio-dia.
- O dono dorme: o relógio pula, e ela segue a 3.6.

### 3.4 O planar e o ataque

> **Correções A7 e B9:** o voo direto com a descida de até **70°**; com a queda maior que a distância × tan 70°, ela desce em espiral rente
> à fachada (o raio de 3 a 5) até a altura do alvo + 4 e então vai a ele. O destino e o caminho só em chunks com as entidades rodando
> (`level.isPositionEntityTicking`); fora disso, ela larga o alvo e volta. O `aGargulaPlanaEAtaca` ganha o 2º caso: o poleiro a 40 e o
> jogador a 8. A frente da gárgula faz.

- **`MetaDoPlanar`:** acordada, com o alvo a até 40 e fora da luz (3.7), ela salta do poleiro e **plana**.
  - É o voo direto pela velocidade, o mesmo jeito do `VooDoDragao`, com outros números: 0,5 bloco por tique e a descida de no máximo 40°.
  - O destino é um ponto a 2 ou 3 blocos do alvo, do lado dela.
  - Pede a linha COLLIDER livre do poleiro ao destino. Sem ela, voa pela `FlyingPathNavigation` até uma borda mais perto e tenta de novo.
- **No chão**, a `MetaDoGolpeDaGargula` usa o `MeleeAttackGoal` (o dano 4, a cada 20 tiques) com a navegação do voo. Ela anda aos saltos e
  voa baixo. Não abre porta.
- **Sem alcançar o alvo por 30 s**, ou com o alvo perdido, ela volta a um ponto alto perto (uma borda a até 16, achada pela mesma conta
  do poleiro) e vigia.

### 3.5 A volta ao poleiro e a pedra ao amanhecer

- **`MetaDeVoltarAoPoleiro`:** de 22.500 mais a rampa em diante, ou sem alvo por 60 s.
  1. **Sobe reto** (0,3 por tique) até o y do poleiro + 2.
  2. Segue **em linha reta** acima dele; no `horizontalCollision`, sobe mais 4, até +16.
  3. **Desce** no bloco.

  Com 40 s sem chegar, a `FlyingPathNavigation.moveTo(poleiro)` assume.
- **Ao chegar**, ela fica no centro do bloco, com o giro de origem, agachada e acordada.
- **A pedra:** com o `emPanico` falso (o relógio saiu da janela dela), ela passa a `PETRIFICANDO` (30 tiques, o inverso do acordar) e
  depois a `PEDRA`.

### 3.6 Os casos de borda (a regra "nada flutuando")

- **Ainda fora do poleiro** quando a janela acaba: ela pousa (o `noGravity` falso) e **petrifica onde pousou**, só com o `onGround()`.
  - A estátua amanhece na rua: é o susto da manhã.
  - O poleiro de origem continua no NBT, e ela volta a ele na noite seguinte.
- **O poleiro sumiu** (o jogador quebrou o telhado): ela procura uma borda firme a até 6; sem nenhuma, pousa no chão.
- **O poleiro está aceso** (o jogador pôs luz nele): ela fica na borda escura mais perto a até 8. Senão, aplica-se o caso acima.

### 3.7 A luz (as regras dos pesadelos)

- Ela **não plana** nem **pousa** perto de alvo com a luz de bloco nos olhos ≥ 8.
- No caminho, o destino com a luz de bloco ≥ 8 é recusado.
- Com os pés na luz ≥ 8, ela anda **freada** de 30 a 50%, pelo UUID (`NumerosDaCaca.FREIO_MIN/MAX`).
- **No FACHO do alvo** (`Percepcao.noFacho`), ela recua de 4 a 6 blocos (um salto para trás) e espera de 3 a 5 s.

## 4. Os anjos adormecidos

### 4.1 As peças (o pacote `novas/anjo/`)

| peça | faz |
|---|---|
| `AnjoAdormecido` | a entidade: o estado sincronizado (`DORMENTE`, `ACORDADO`), o `CONGELADO` sincronizado (o booleano que o cliente lê para a pose), a `origem` no NBT; o `isImmobile` = `DORMENTE` ou `CONGELADO`; a imunidade e o choque no `DORMENTE` |
| `OlharSobreOAnjo` (a conta pura + a leitura) | a conta do olhar (4.3) |
| `MetaDoAnjo` (2) e `MetaDoAlvoDoAnjo` (alvo 1) | o andar e o golpe; o alvo |
| `OrcamentoDoOlhar` | o teto de raios por tique no mundo e o relógio no log |
| `LugaresDosAnjos` (conta pura; **no mod ruinas**, 7.2) | onde ficam |
| `ParametrosDoAnjo` | os números |

### 4.2 O dia e a noite

> **Correções A6, B4 e B5 (a parte da base feita):** fora do `emPanico`, o anjo ainda `ACORDADO` conta como `DORMENTE` para o dano, a IA e o
> sono (`comoPedra()`); só a pose do cliente espera ninguém olhar. O dormente não é empurrado, não gira e soa como pedra ao apanhar. A
> conta da transição (no máximo 1 vez a cada 10 tiques, até ela acontecer) fica com a frente do anjo.

- **De dia (`DORMENTE`) ele nunca se mexe,** olhado ou não: fica sem IA, imune e sólido, na pose do sono do UUID (6.3).
- **À noite**, pelo mesmo `emPanico(hash, relogio)` da gárgula e fora da bolha, ele passa a `ACORDADO`.
  - A troca de pose do sono para a da noite **só acontece num tique em que ninguém olha**.
  - O mesmo vale para a volta ao `DORMENTE` no fim da janela: o anjo nunca muda de pose na frente de ninguém.
- **De manhã ele fica onde parou** (PROPOSTA, a pergunta 2): a estátua não está mais onde estava, e o anjo que seguiu o jogador até a porta
  amanhece na porta.
- **O alvo:** o jogador em sobrevivência mais perto, a até 40 no plano, revisto a cada 20 tiques. Ele não precisa ver o jogador (o anjo
  "sente"). Perde o alvo a 64. Sem alvo, não anda.

### 4.3 A conta do olhar (`OlharSobreOAnjo.olhado`, a cada tique, para o anjo `ACORDADO` com alvo)

> **Correção A4:** o olhar é previsto 2 tiques à frente pela variação que o PRÓPRIO `OlharSobreOAnjo` guarda (o último `yRot`/`xRot` de
> cada jogador, num mapa pelo UUID, atualizado 1 vez por tique do servidor), nunca pelo `yRotO`. A frente do anjo faz.

O anjo está **olhado** se algum jogador do mesmo mundo que não seja espectador cumprir os 4 pontos:

1. está a até **128 blocos** (o mesmo do rastreio e do desenho; a constante `ParametrosDoAnjo.OLHAR_ATE`; a correção A4). Mais longe que isso, o cliente nem desenharia o anjo (o desenho fixo de 128
   blocos só vale com o rastreio de 8 chunks);
2. não está cego (o efeito `BLINDNESS` ou o `DARKNESS` no auge contam como "não vê");
3. tem algum dos **3 pontos** do anjo (os olhos, o peito e os pés + 0,2) no **cone da tela**: `LugarDeNascer.naTela(olho, olhar, ponto)`,
   os 80° para cada lado. O olhar é **previsto 2 tiques à frente** (o `yRot` e o `xRot` mais 2 vezes a variação do último tique), o que
   cobre a latência do giro da cabeça do jogador;
4. tem a **linha VISUAL** livre do olho dele até esse ponto (`ClipContext.Block.VISUAL`, `Fluid.NONE`). O vidro deixa ver; a parede, a
   porta e a folha tapam. Os pontos vão do olho aos pés, e o 1º visível encerra a conta.

**O resultado:**
- olhado → `CONGELADO`;
- a memória do olhar segura o congelado por **6 tiques** depois do último olhar, contra o pisca-pisca na borda e contra o resto da
  interpolação do cliente (3 tiques).

**A luz não entra na conta**: no escuro total o anjo também congela quando olhado ("olhou, congelam"; o dono).

**O custo:**
- o cone é só um produto escalar por ponto e por jogador;
- o raio só sai com o ponto no cone, e para no 1º bloco;
- o anjo sem alvo, o dormente e o de longe não fazem conta nenhuma;
- `OrcamentoDoOlhar`: no máximo **64 raios por tique** no mundo (PROPOSTA). Quando o orçamento acaba, o anjo ainda não visto **conta como
  olhado**: na dúvida, congela;
- o relógio vai ao log a cada 60 s: `[anjos] o olhar: média X ms, pior Y ms em 1200 tiques; N acordados com alvo; R raios por tique (pior)`.

### 4.4 O congelar no meio do passo

- **No servidor:**
  - no tique em que vira `CONGELADO` (lido no `tick()` antes do `super.tick()`): `navigation.stop()`, o `deltaMovement` horizontal a 0, o
    `xxa` e o `zza` a 0;
  - o `isImmobile` também segura o olhar e a cabeça;
  - a gravidade segue (o `travel` roda).
- **No cliente:**
  - o renderizador guarda a fase do passo de cada anjo (`WeakHashMap` por entidade, como o piglin);
  - a fase só avança com o `CONGELADO` falso;
  - com ele verdadeiro, a fase **e** a amplitude ficam presas no valor do quadro em que o sinal chegou: a perna fica no ar, no meio do
    passo.
- **Os braços** sobem com a proximidade **do jogador que olha** (a distância ao jogador local): de caídos a 16 blocos a estendidos
  a 3. Cada vez que o jogador vira, o anjo está mais perto e com os braços mais altos. A pose só muda descongelada.
- **A pose do golpe:** abaixo de 2,5 blocos, num tique sem olhar, a cabeça tomba de 25 a 40° e a **fenda do rosto abre** (6.3).

### 4.5 O golpe

- Ele golpeia a até 1,6 do alvo, **só num tique em que não está congelado**: o dano 6, a cada 25 tiques, com a linha COLLIDER livre
  (`Percepcao.linhaDoGolpe`).
- Olhado de frente, ele não golpeia: o jogador que recua sem tirar os olhos se salva, e quem vira para abrir uma porta, não.
- Ele apanha quando acordado (a armadura 12, sem recuo); de dia, é imune.

## 5. Como as novas convivem com o que existe

| | o dragão | a gárgula e o anjo |
|---|---|---|
| **o diretor dos mobs do Nether** (10.2 do doc 21) | o 5º tipo, com o alvo, o lugar, a marca, o teto de 60, a bolha e o aquecer; não põe na janela da noite (a regra da hora dos 4) | fora: são postas pela geração, persistentes, fora do teto e da contagem |
| **a fuga da noite** (11 do doc 21) | **fora**: o `FugaDoNether` pula o tipo `DRAGAO` (o condutor e o `NoiteDoNether.info`); ele caça de noite. O `DespawnDaNoite` vale para ele (o alcance de 160) | fora |
| **os pesadelos** (1 a 9 do doc 21) | não é presa (fora da tag `do_nether`); não caça pesadelo | o mesmo; os pesadelos não as caçam e elas não os caçam |
| **o ouvido dos pesadelos** | a tag nova `#devilsden_terra:criaturas_novas` (as 3) entra no descarte do `OuvidoDaCriatura.doNether`: os pesadelos seguem o barulho do jogador, não o delas (o passo do anjo, o golpe da gárgula). O motivo é o mesmo que deu origem ao descarte dos 4 do Nether | o mesmo |
| **os mobs do Nether** | o piglin e o hoglin não o têm como alvo nem fogem dele; o ghast não o ataca | o mesmo; a fuga da noite é só dos pesadelos (a lore) |
| **a bolha do início** (100 blocos) | a do diretor (nasce a 116 ou mais; o `esvaziarABolha`) | não acordam enquanto ela está ativa (até o 1º amanhecer ou a 1ª saída do jogador) |
| **o relógio** | não usa | o `NoiteDoNether.emPanico(hash, relogioDe(level))`: acordam junto da fuga dos 4 (de 12.000 a 12.299) e antes dos pesadelos (a revelação, de 12.600 a 13.200) |
| **o sono** | o do jogo | o `isPreventingPlayerRest` falso na pedra e no dormente; acordadas, impedem o sono como monstros |

O descarte, no `FugaDoNether` e no `DespawnDaNoite`, vai pelo `DiretorDoNether.mobDe(tipo) == Mob.DRAGAO`. A tag mora no terra, junto da
`do_nether` e da `pesadelos`.

## 6. A aparência

**A regra comum** (a de [[06-retexturizacao-especificacao]], seções 3 a 5):
- a `VariacaoDoNether` com sais `"dragao/..."`, `"gargula/..."` e `"anjo/..."`;
- o `PecasLigaveis.zerar()` a cada quadro;
- o `EstadoDoDesenho` para o `/ddc tex estado`;
- as texturas em `devilsden_criaturas:textures/entity/nether/<criatura>/<criatura>_NN.png` (o `TexturasDoNether` de hoje), geradas do zero
  pelo `lab/texturas_nether/<criatura>.py`;
- os planos de 1 face recortados pelo alfa (o `entityCutoutNoCull`);
- os traços opcionais entre 10% e 90%, medidos;
- em 100.000 UUIDs, ≥ 4.000 combinações e a mais comum ≤ 1%.

A luma é a Rec. 709 (`0,2126 R + 0,7152 G + 0,0722 B`); o pytest a recalcula.

### 6.1 O dragão (128 × 128 declarado, PNG de 256 × 256: 2 pixels por unidade, porque é desenhado 2 vezes maior; 8 texturas)

> **Correção C1:** nos couros Vinho-podre e Preto-escama, as veias são de Carne-viva `#B04A4F` (176, 74, 79; luma 96): 41 e 61 de
> diferença. Vale sobre o ⚑ desta seção.

- **A malha** (filhas da raiz): o `corpo` 8 × 6 × 14; o `pescoco_1..3` (4 × 4 × 5 cada); a `cabeca` 6 × 5 × 8 com a `mandibula`
  5 × 2 × 7 e os `dentes_cima/baixo` (planos 5 × 2); a `cauda_1..3` e a `ponta`; as `asa_e/_d`, cada uma com o `braco` 2 × 2 × 14, o
  `antebraco` 2 × 2 × 12 e **3 painéis de membrana em 2 versões cada** (a inteira e a furada: 6 planos por asa, 3 visíveis); as
  `perna_e/_d` (a coxa e a canela) com as `garras` (planos).
- **O que o UUID decide** (PROPOSTA):

| traço | as chances |
|---|---|
| as cabeças | 1 (60%) ou **2 meio fundidas** (40%): a 2ª é filha do `pescoco_3`, escala 0,7, a 3 unidades para o lado, girada 25°, com mandíbula e dentes próprios |
| o pescoço torto | cada segmento com `yRot`/`zRot` de −0,35 a 0,35 rad; em 30%, um segmento quebrado a 0,6 rad |
| cada asa, à parte | inteira (35%), **rasgada** (35%: o painel de fora desligado e o do meio na versão furada) ou **furada** (30%: as 3 na versão furada) |
| os chifres | o par (45%), um quebrado (35%) ou nenhum (20%) |
| os espinhos do dorso | 6 lugares, 55% cada |
| as costelas expostas | 30% (o lado sorteado: `dd_costelas_e/_d`, 3 planos) |
| a cauda | inteira (75%) ou o cotoco (25%) |
| uma perna atrofiada | 25% (escala 0,6, o lado sorteado) |
| o tamanho do desenho | de 0,90 a 1,12 (só o desenho) |

- **A animação** é procedural (o tique e o `partialTick`): as batidas, o planar e o mergulho (as asas para trás, o pescoço reto, a boca
  aberta na mordida e as garras à frente no arranhão).
- **As 8 texturas** são 4 couros × 2 padrões (as cicatrizes e as escamas soltas, ou as manchas e as feridas). A membrana é o couro × 1,25
  com as veias de Vermelho-ferida `#8E1B1B` (142, 27, 27; luma 51); a barriga é o couro × 1,2; os dentes e as garras usam o
  Dente-amarelado `#CDBB8A` (205, 187, 138; 187) e o Dente-podre da paleta comum.

| o couro | hex | RGB | luma |
|---|---|---|---|
| Preto-escama | `#1F1B1D` | (31, 27, 29) | 28 |
| Vinho-podre | `#5C1E24` | (92, 30, 36) | 44 |
| Pardo-queimado | `#6B4A36` | (107, 74, 54) | 80 |
| Cinza-cadáver | `#8A817A` | (138, 129, 122) | 130 |

  ⚑ As veias de Vermelho-ferida (51) sobre a membrana do Vinho-podre (44 × 1,25 ≈ 55) não passam da régua dos 30. Nesse couro, as veias
  são de Preto-fuligem `#1A1414` (26, 20, 20; 21); o gerador escolhe a cor da veia a ≥ 30 da membrana.
- **Os vértices:** o máximo é ~29 cubos × 24 + ~15 planos × 4 ≈ **756** (a régua é ≤ 800); o mínimo, ~520. Raramente há mais de 2 na tela.

### 6.2 A gárgula (128 × 64, 1 pixel por unidade; 8 texturas de pedra + 8 acordadas)

> **Correção C2:** o olho fica numa órbita de Preto-fuligem `#1A1414` (26, 20, 20; luma 21) de pelo menos 1 pixel em volta, na textura de
> base: 91 de diferença para a Brasa.

- **A malha:** o `corpo` 8 × 10 × 6 inclinado; a `cabeca` 7 × 7 × 7 com a `mandibula`; os `braco_e/_d` (o braço e o antebraço longos) com as
  garras (planos); as `perna_e/_d` dobradas; as `asa_e/_d` (2 ossos e a membrana de pedra em plano); a `cauda_1..2`; as partes do rosto.
- **O que o UUID decide** (PROPOSTA):

| traço | as chances |
|---|---|
| os chifres | nenhum (15%), curtos e retos (25%), curvos para trás (25%), de bode em espiral (20%) ou um quebrado (15%) |
| o rosto | o focinho comprido (40%) ou achatado; as orelhas de morcego (35%); a barba de bode (20%, plano); a língua pendurada (25%, plano); a face em plano numa de 3 versões: a careta, a boca escancarada, os olhos vazios |
| as asas | abertas (40%), fechadas como capa (35%) ou uma quebrada (25%, o toco) |
| a cauda | inteira (60%), o cotoco (25%) ou sem (15%) |
| a pose de pedra | uma de 4: de quatro na beirada; de cócoras com as mãos nos joelhos; debruçada para a rua com a boca aberta; de pé com as asas fechadas. Sempre com os pés no bloco |
| os olhos acordados | em 1 de 3, brilham no escuro (o `RenderType.eyes`, como o wither). Só acordada, nunca na pedra: é a entidade, não bloco gerado aceso |
| o tamanho do desenho | de 0,90 a 1,10 |

- **As texturas** são 4 pedras × 2 padrões de rachadura. A **acordada** (o sufixo `_acordada`, como o "atirando" do ghast) é a mesma pedra
  com as rachaduras abertas: o miolo é sorteado entre as cores a ≥ 36 de luma da pedra (no Basalto-sujo, a Carne-viva `#B04A4F`
  (176, 74, 79; 96); nas outras, o Preto-fuligem (21) ou o Vermelho-ferida (51)). O olho acordado é Brasa `#E2571E` (226, 87, 30; 112),
  só no `gargula_olhos.png`.

| a pedra | hex | RGB | luma |
|---|---|---|---|
| Basalto-sujo | `#3A393B` | (58, 57, 59) | 57 |
| Pedra-de-telhado | `#5B5955` | (91, 89, 85) | 89 |
| Arenito-encardido | `#8E7D62` | (142, 125, 98) | 127 |
| Calcário-claro | `#A7A196` | (167, 161, 150) | 161 |

- **A troca no cliente** (`ACORDANDO` e `PETRIFICANDO`, 30 tiques): metade do tempo com cada textura, e as asas e a cabeça pela pose suavizada
  (a conta do piglin, `1 − e^(−Δt/2)`).
- **Os vértices:** o máximo é ~24 cubos + ~10 planos ≈ **620**; o mínimo, ~400. **O corte de longe** (PROPOSTA): a mais de 48 blocos,
  desligam os planos do rosto, a língua, a barba e as garras.

### 6.3 O anjo (128 × 64, 1 pixel por unidade; 8 texturas)

> **Correção C3:** a borda da fenda é a cor da paleta comum a ≥ 30 da pedra e a ≥ 30 do miolo; sem um par que sirva, fica sem borda. O
> pytest confere as 4 pedras.

- **A malha:** a `cabeca` 8 × 8 × 8 com as **3 faces em plano** (a serena e gasta, a rachada e a sem rosto, que é a lisa) e a **fenda**: as
  duas metades da face se afastam 1 unidade na pose do golpe e mostram o plano de dentro, de Preto-fuligem com a borda de Carne-viva. O
  `veu` (cubo); o `torso` 8 × 12 × 4; a `tunica` em 2 cubos (o de cima 10 × 8 × 6 e o de baixo 11 × 8 × 7, os pés escondidos); os
  `braco_e/_d` (o braço e o antebraço 3 × 6 × 3) com as mãos; as `asa_e/_d` (o osso 2 × 16 × 2 e 2 planos de penas 14 × 20) e os `toco_e/_d`
  (a asa quebrada).
- **O que o UUID decide** (PROPOSTA):

| traço | as chances |
|---|---|
| as asas | inteiras (30%), uma quebrada (35%, o lado sorteado), as duas quebradas (20%) ou só os tocos (15%) |
| o rosto | o sereno gasto (40%), o rachado (35%) ou **sem rosto** (25%) |
| a pose do sono (de dia) | as mãos cobrindo os olhos (20%); as mãos juntas no peito com a cabeça baixa (30%); os braços caídos com as asas fechadas por cima (30%); um braço estendido para baixo com a palma aberta (20%) |
| um antebraço quebrado | 20% (o lado sorteado) |
| o véu | 35% (senão, o cabelo em cachos na textura) |
| a cabeça inclinada | de −0,3 a 0,3 rad |
| o tamanho do desenho | de 0,95 a 1,08 |

- **Original, sem cara de obra existente:**
  - nada de nome, fala ou texto;
  - a pose das mãos nos olhos é a da estatuária fúnebre comum e só aparece em 1 de 5;
  - **nada da boca com presas**: o susto do anjo é o **rosto que racha ao meio** (e o sem rosto que racha também);
  - na lore, é o asset de decoração quebrado do lixão.
- **As 8 texturas** são 4 pedras × 2 níveis de musgo seco (pouco e muito), com a sujeira escorrida em Preto-fuligem e o nariz e as mãos
  gastos. O musgo é sorteado entre 3 tons, o que ficar a ≥ 30 de luma da pedra:

| a pedra | hex | RGB | luma | o musgo que serve |
|---|---|---|---|---|
| Mármore-encardido | `#B9B4A8` | (185, 180, 168) | 180 | Musgo-seco `#6B6A3C` (107, 106, 60; 103) |
| Calcário-cinza | `#8F8B83` | (143, 139, 131) | 139 | Musgo-seco (103) ou Musgo-seco-escuro `#4C4B2A` (76, 75, 42; 73) |
| Granito-rosado-sujo | `#8A6F68` | (138, 111, 104) | 116 | Musgo-seco-escuro (73) |
| Pedra-de-túmulo | `#5F5D5A` | (95, 93, 90) | 93 | Musgo-seco-claro `#8E8C55` (142, 140, 85; 136) |

- **Os vértices:** o máximo é ~15 cubos + ~10 planos ≈ **400** (a régua é ≤ 430); o mínimo, ~300. O mesmo corte de longe da gárgula, a
  mais de 48 blocos.

## 7. As estátuas na geração (o passo novo das Ruínas)

### 7.1 Onde roda

- `ruinas/.../estatuas/EstatuasNoChunk.construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias)` é chamado **no fim** do
  `Estrada.place`, **depois do laço dos `DEPOIS`**, como a última linha antes do `return fez` (a correção B2), quando os blocos do chunk
  já estão postos, e só num mundo novo (a marca `estatuas` da `MarcaDasEstatuas`; a correção B1).
  - Ele pega as plantas pelo mesmo `rodovias.plantasPerto(x0, z0, x0 + 15, z0 + 15)` do `Construcao` (o cache; nunca refaz planta).
  - Para cada `Predio`, pede os pontos ao `PoleirosDasGargulas.pontos(predio, volume)` e ao `LugaresDosAnjos.pontos(predio, volume)`, que
    são contas puras.
  - Fica só com os pontos **cuja coluna é deste chunk**: cada estátua nasce uma única vez.
- **Nenhum bloco muda.** O ponto se confirma lendo o próprio chunk, de cima para baixo na faixa dada:
  - o bloco de apoio com a face de cima firme (`isFaceSturdy(UP)`);
  - 2 blocos de ar acima (a gárgula) ou 3 (o anjo);
  - nada de líquido, fogo ou fogueira.

  Se não servir, não há estátua ali ("nada flutuando").
- **A criação:**
  - `BuiltInRegistries.ENTITY_TYPE.getOptional(id)` (a correção A1) → `tipo.create(level.getLevel())` (o molde do `OceanMonumentPieces`);
  - o `setUUID` determinístico (7.3), o `moveTo(x + 0,5, y, z + 0,5, giro, 0)` e o `setPersistenceRequired()`;
  - a tag `devilsden_estatua`;
  - o `level.addFreshEntity(e)`, que no `WorldGenRegion` vira o NBT do `ProtoChunk`.
- **Sem o `finalizeSpawn`.** O poleiro (a gárgula) e a origem (o anjo) são a própria posição no 1º tique do servidor, quando o NBT não os
  tem. Assim as Ruínas não precisam de nenhuma classe do criaturas.
- **A porta para depois:** o `EstatuasNoChunk.anjoEm(level, pos, giro, semente)`, para o gerador dos cemitérios da rota nova.

### 7.2 Onde ficam (contas puras, testadas sem o jogo; todas PROPOSTA até a medida)

> **Correção B3:** o Volume vem do `rodovias.volume(p, planta.explosoes())` (o cache do `Construcao`). A gárgula: os cantos (50%), o meio de
> uma borda (30%) ou o degrau da torre escalonada (20%). O anjo da igreja: diante da fachada (40%), num dos lados (35%) ou nos fundos
> (25%), a 1,5 ou mais do eixo da porta, com o giro livre. As frentes da gárgula e do anjo fazem.

- **As gárgulas (`PoleirosDasGargulas`):**
  - só nos prédios com o estado ≥ 0,4 (o telhado de pé);
  - as chances por tipo: a IGREJA 70%, a TORRE 30%, o EDIFICIO 25%, o HOSPITAL, a ESCOLA, o BANCO, a DELEGACIA, a ESTACAO e o SHOPPING 20%,
    o SOBRADO 10%, e os outros nada;
  - de 1 a 2 por prédio (a igreja, até 3), em **cantos sorteados da BORDA DO TELHADO**: a coluna mais alta de cada canto pelo `Volume` do
    prédio, nunca o canto do lote;
  - a faixa da busca vai do topo do `Volume` + 1 até o piso + 4: nunca o chão do lote;
  - o giro é para fora do prédio (do centro ao canto), com ±15° sorteados.
- **Os anjos (`LugaresDosAnjos`):**
  - a IGREJA, 75%: 1 (60%) ou 2 (40%) diante da fachada, a 2 blocos dela e a ±2 do eixo da porta (a `frente` do prédio), de costas para a
    igreja;
  - a PRACA da vila, 50%: 1 a 2 em pontos sorteados da calçada;
  - o PARQUE da metrópole, 60%: 1 a 3 ao longo dos caminhos;
  - o giro é sorteado, com metade virada para o centro da praça ou do parque.
- **O sorteio** é pela `semente` do `Predio` com sais próprios (`"estatua/gargula"`, `"estatua/anjo"`), **sem tocar no `SplittableRandom`
  da planta**. Por isso nada do que o gerador sorteia hoje muda.

### 7.3 O UUID determinístico

- `UUID(m1, m2)`, com `m1` e `m2` vindos do SplitMix64 sobre a semente do mundo, a posição e o tipo, com os bits de versão 4 e da variante.
- A mesma semente dá a mesma cara no mesmo lugar: os roteiros de fotos se repetem.
- Duas estátuas nunca dividem o UUID (a posição é única por tipo). Se o mundo já tiver o UUID, o jogo recusa a entidade; isso vai ao log e
  não pode acontecer na geração normal.

## 8. Os arquivos e a divisão do trabalho

### 8.1 A BASE (`novo-base`, saída do main `c4936949`)

**`mods/criaturas`:**
- `novas/RegistroDasNovas` registra os 3 tipos (o `FabricEntityTypeBuilder`, a tabela da seção 1) e é chamado no `onInitialize`.
- `novas/dragao/DragaoDeformado`, `novas/gargula/Gargula` e `novas/anjo/AnjoAdormecido` são os **esqueletos**: os atributos, os dados
  sincronizados, o NBT (a âncora, o poleiro, a origem), a persistência, o Pacífico, a imunidade e o choque da pedra, o `isImmobile` pelo
  estado e as metas chamadas de `MetasDo<X>.registrar(this)` (vazias).
- `novas/comum/EstadoDaEstatua` (o relógio, a bolha, as transições pela hora, como conta pura testada), `novas/comum/LuzQueAfasta` (a 2.5 e
  a 3.7 sobre a `Percepcao`) e `ParametrosDasNovas`.
- `novas/aparencia/AparenciaDoDragao/DaGargula/DoAnjo`, vazias (o `SAIS = List.of()`).
- O `sounds.json` (as entradas provisórias da seção 1, de uma vez), o `lang` pt_br e en_us dos 3, e as 3 tabelas de loot.
- O descarte da tag nova no `OuvidoDaCriatura.doNether`.

**`src/client` do criaturas:**
- `client/novas/RegistroDasNovas`, chamado no `DevilsDenCriaturasClient`, delega a `RegistroDoDragao/DaGargula/DoAnjo`, que nascem com o
  `NoopRenderer` (sem renderizador, o cliente quebra ao desenhar). Cada frente troca o seu.
- O `MedidorDoDesenho.contarNether` aceita os 3 tipos.

**`mods/terra`:** a tag `data/devilsden_terra/tags/entity_types/criaturas_novas.json`.

**`mods/ruinas`:**
- o `Mob.DRAGAO`, os `Alvos.dragoes` e a conta da 2.6 no `PopulacaoDoNether`;
- o lugar do `DRAGAO` no `LugarDoNether`, o `mobDe` e o `criar` pelo registro, e o `aquecer`;
- o `DespawnDaNoite` (160) e o pulo no `FugaDoNether`;
- o `ParametrosDoNether` (`DRAGAO_ALTURA_MIN/MAX` = 24/40, `DRAGAO_NA_CIDADE` = 0,7, `DRAGAO_JANELA` = 6.000);
- o `estatuas/EstatuasNoChunk` (7.1 e 7.3) e a linha no `Estrada.place`;
- o `PoleirosDasGargulas` e o `LugaresDosAnjos`, vazios (devolvem a lista vazia).

**`mods/dev`:**
- o `/dd tex vitrine` com os tipos `dragao`, `gargula` e `anjo` (as 3 `Vitrine...` vazias);
- o `/ddc tex estado` com os 3;
- o `/dd novas estado RAIO NOME` (o `saida/NOME/novas.json`: o tipo, o UUID, o estado, o poleiro ou a origem, o congelado, quem olha, o
  alvo, a posição e as contagens);
- o `/dd novas acordar|petrificar RAIO` (só para as fotos);
- o `/dd novas olhar` (o orçamento e o relógio do olhar);
- os GameTests: o `GameTestsNovasBase` mais os `GameTestsDragao`, `GameTestsGargula` e `GameTestsAnjo`, cada um com o 1º teste (o tipo
  registrado), todos na lista do `fabric-gametest`.

**`lab/`:** o `gera_texturas_nether.py --so dragao|gargula|anjo`; o `texturas_nether/dragao.py`, `gargula.py` e `anjo.py` vazios; o
`test_texturas_dragao/_gargula/_anjo.py` com o molde.

**Os testes da base:**
- o `PopulacaoDoNetherTest` (os dragões, 9.1), o `EstadoDaEstatuaTest`, o `LuzQueAfastaTest`, o `EstatuasNoChunkTest` (só no chunk, uma
  vez, o UUID determinístico e único, a faixa de busca);
- o `SaisDasNovasTest`: junta os `SAIS` das 6 aparências do Nether e das 3 novas por reflexão e falha se algum repetir (o nome ou o
  `hashCode`);
- o build inteiro verde (a vaga1).

**Os documentos da base:**
- `docs/arquitetura/21-as-criaturas.md`: a seção **13. As criaturas novas**, com a **13.1 A base** inteira e, na **13.2 O dragão**, na
  **13.3 A gárgula** e na **13.4 O anjo**, as duas linhas fixas (`A frente do dragão escreve abaixo desta linha.` e `Fim da 13.2.`); a
  linha no "Vizinhos";
- o `05-ferramentas-de-teste.md` (os comandos);
- o `01-ambiente.md` (o gerador e os pytest).

### 8.2 As 3 FRENTES, em paralelo, cada uma só nos próprios arquivos

| frente | arquivos |
|---|---|
| `novo-dragao` | o corpo do `DragaoDeformado`; `VooDoDragao`, as 4 metas, `AlturaDoCeu`, `ParametrosDoDragao`; `AparenciaDoDragao`; `client/novas/dragao/` (`CamadaDoDragao`, `ModeloDoDragao`, `RenderizadorDoDragao`, o `RegistroDoDragao`); as texturas; a `VitrineDoDragao`; o `GameTestsDragao`; `lab/texturas_nether/dragao.py` e o pytest; os roteiros `novo-dragao*`; a 13.2 |
| `novo-gargula` | o corpo da `Gargula`; as metas e o `ParametrosDaGargula`; a `AparenciaDaGargula`; `client/novas/gargula/` (com a `CamadaDosOlhosDaGargula`); as texturas de pedra e as acordadas; o **`PoleirosDasGargulas`** (o ruinas) e o teste dele; a `VitrineDaGargula`; o `GameTestsGargula`; o `gargula.py` e o pytest; os roteiros; a 13.3 |
| `novo-anjo` | o corpo do `AnjoAdormecido`; `OlharSobreOAnjo`, `OrcamentoDoOlhar`, as metas e o `ParametrosDoAnjo`; a `AparenciaDoAnjo`; `client/novas/anjo/` (a pose congelada); as texturas; o **`LugaresDosAnjos`** (o ruinas) e o teste dele; a `VitrineDoAnjo`; o `GameTestsAnjo`; o `anjo.py` e o pytest; os roteiros; a 13.4 |

### 8.3 A integração (`novo`) e o fim

1. O merge das 3 e a retirada das linhas fixas.
2. O `gradlew.bat build` inteiro e os GameTests no trem: os 262 de hoje mais os novos, ~24.
3. As digitais (9.5), a raridade (9.2), o desempenho (10), o `novo-cidade` com e sem o shader, e as pranchas.
4. A crítica de arte pelas fotos e uma rodada de ajuste.
5. Este documento (o quadro, os desvios medidos), o `00-pedido.md` e a memória.
6. **O dono:** as fotos e as perguntas da seção 14. Só com a aprovação vem o merge no main e a 0.2.8. Depois, a atualização do
   [[07-sons-das-criaturas-do-nether]].

### 8.4 As regras para todos

- **Uma vaga de build por vez** (`vaga_de_build.sh`; o `vaga_leve.sh` para os testes de um módulo; [[vaga-um-build-por-vez]]).
- O jogo de teste é sempre o `runClient` da pasta do worktree, **nunca** a instância da CurseForge nem os mundos do dono
  ([[instancia-do-jogo-separada]]).
- Nunca encerrar um java que não cite a própria pasta, nem o app da CurseForge, nem o PJeOffice. Sem computer use.
- Com o dono jogando, as fotos podem rodar, e a medida de desempenho não.
- Git local, sem push. Os commits terminam com `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`, sem `docs/.obsidian`, `logs/`
  nem `docs/video`.
- As frentes não mexem na memória, no `00-pedido.md`, no `sounds.json`, no `lang` nem nos arquivos da base.

## 9. As provas

### 9.1 Os testes de unidade (JUnit, sem o jogo)

| teste | confere |
|---|---|
| `PopulacaoDoNetherTest` (base) | em 100.000 janelas com as frações de deserto de 0 a 1, a média dos dragões = a dos ghasts sem arredondar ÷ 3, com ±2%; o deserto inteiro dá 1 sempre; o Pacífico dá 0; o alvo é estável dentro da janela de 5 min |
| `EstadoDaEstatuaTest` (base) | acorda em 12.000 + `rampa(hash)` e volta em 23.460 + `saida(hash)`, iguais ao `NoiteDoNether.emPanico` para 3 hashes; a bolha segura; o sono que pula o relógio |
| `EstatuasNoChunkTest` (base) | sobre plantas sintéticas: cada ponto num chunk só; o UUID determinístico e sem repetição em 10.000 pontos; a faixa da busca nunca abaixo do piso + 4 (a gárgula) |
| `PoleirosDasGargulasTest` (gárgula) e `LugaresDosAnjosTest` (anjo) | as chances por tipo com ±1,5 ponto; os cantos pelo `Volume`; a igreja com a porta; nada no prédio arruinado |
| `OlharSobreOAnjoTest` (anjo) | o cone (o ponto a 79° está dentro, a 81° está fora), a previsão de 2 tiques, a memória de 6, o cego, o espectador, o orçamento esgotado = olhado |
| `VooDoDragaoTest` (dragão) | a altura sobre o telhado mais alto das 9 amostras; a subida na parede; o fim do mergulho pela luz e pelo facho |
| `Aparencia<X>Test` (as frentes) | o molde do 06: em 100.000 UUIDs, cada chance com ±1,5 ponto; os opcionais entre 10% e 90%; ≥ 4.000 combinações; a mais comum ≤ 1%; os vértices dentro do mínimo e do máximo |
| `Texturas<X>Test` e o pytest (as frentes) | as texturas existem, com o tamanho certo e o alfa só em 0 ou 255; a paleta e os derivados; o contraste ≥ 30 de luma; a UV bate com o Java; nada da Mojang durante o `gerar()` |
| `<X>LootTest` (as frentes) | nenhuma tabela tem obsidiana |

### 9.2 Os GameTests (o mod dev; um lote por teste; o relógio forçado; o jogador de teste em sobrevivência pelo molde do `GameTestsE5`)

- **A base:**
  - os 3 tipos registrados;
  - a gárgula e o anjo postos pelo `EstatuasNoChunk.criar` são persistentes;
  - no Pacífico, a estátua fica;
  - o dragão marcado pelo diretor não entra na fuga (em 13.000, o `NoiteDoNether.estado` dele é nulo).
- **O dragão:**
  - `oDragaoMergulhaEMorde`: o jogador no escuro, o dragão a +24; em ≤ 400 tiques a vida do jogador cai, e em ≤ 100 tiques depois do
    golpe o dragão está ≥ 8 blocos acima;
  - `aLuzAfastaODragao`: a luz de bloco 15 ao lado do jogador; em 600 tiques não há golpe e o dragão nunca fica abaixo do jogador + 8;
  - `oFachoAbortaOMergulho`: a tocha na mão, o olhar no dragão a 8; nenhum golpe naquele mergulho;
  - `oDragaoNaoEntraNoTeto`: o jogador debaixo de uma laje; nenhum mergulho em 600 tiques;
  - `oDragaoNaoSomeAVista` (a correção E3, no lugar do `oDragaoSemFogo`): o dragão a +30 sobre uma torre de 90, o jogador na rua a 20;
    em 1.200 tiques o dragão continua no mundo.
- **A gárgula:**
  - `aGargulaDePedraNaoSeMexeNemApanha` (6.000: o golpe da espada não tira vida, e a posição fica igual por 200 tiques);
  - `aGargulaAcordaANoite`;
  - `aGargulaPlanaEAtaca` (o poleiro a 10 de altura, o jogador a 12 no chão);
  - `aGargulaVoltaAoPoleiroEPetrifica` (22.700 → 24.100: no poleiro com ±0,5 e de PEDRA);
  - `oPoleiroQuebradoPetrificaNoChao` (`onGround` verdadeiro, nunca no ar);
  - `aLuzAfastaAGargula`;
  - `naBolhaElaNaoAcorda`.
- **O anjo:**
  - `oAnjoDeDiaNaoSeMexe` (de costas, por 400 tiques);
  - `oAnjoOlhadoNaoAnda` (de frente, por 200 tiques: a posição com ±0,01);
  - `oAnjoNaoOlhadoAnda` (de costas: ≥ 3 blocos em 100 tiques);
  - `oAnjoCongelaNaHora` (de costas até 6 blocos; vira: no 2º tique a posição fica);
  - `oAnjoAtacaDeCostas`;
  - `aParedeEscondeOVidroNao` (atrás da pedra ele anda; atrás do vidro, não);
  - `aLuzNaoParaOAnjo`;
  - `umOlhaOOutroNao` (2 jogadores: não anda).

### 9.3 A prova no cliente

O `/ddc tex estado RAIO NOME` com os 3 tipos. As réguas:
- 100% com o renderizador nosso;
- 0 texturas fora das nossas;
- os vértices dentro do máximo da seção 6;
- o anjo congelado com a fase presa (a mesma em 2 leituras a 1 s).

### 9.4 Os roteiros de fotos (a semente 20261003, um mundo NOVO, o tempo limpo; a cópia `-shader` com o `-Pdevilsden.render=iris` e o `ddc graficos degrau alto`)

As pranchas vão para esta pasta, como `novo-<criatura>-*.jpg`, com a legenda: as variantes, as cores pelo NOME e pelo NÚMERO, e as partes.

| roteiro | as cenas | passa se |
|---|---|---|
| `novo-dragao` e `-shader` | a vitrine das 8 no ar (sem IA), o máximo e o mínimo, as 2 cabeças, as 3 asas de perto; ao meio-dia e à meia-noite; 1 livre mergulhando no jogador de teste (4 fotos em sequência) | 8 de 8; nenhum "Missing texture" |
| `novo-gargula` e `-shader` | **um prédio de verdade da metrópole ao meio-dia, com as gárgulas no telhado (a foto "parece decoração")**; a vitrine das 8 de pedra e das 8 acordadas; as 4 poses; os chifres; à noite, o acordar (3 fotos), o planar, a volta e a pedra ao amanhecer | os pés no bloco em todas; a acordada troca a textura |
| `novo-anjo` e `-shader` | a igreja e a praça ao meio-dia; a vitrine (as asas, os rostos, as 4 poses do sono); à noite, a sequência do olhar: olhando (3 fotos iguais), de costas 2 s, virando (mais perto, o passo preso no meio, os braços mais altos), a fenda do golpe | a posição igual nas fotos olhadas; a pose diferente depois de virar |
| `novo-cidade` e `-shader` (integração) | a metrópole com o diretor ligado, a distância 16; do fim da tarde à meia-noite; as 3 criaturas juntas; o amanhecer | ≥ 1 de cada criatura na série; as gárgulas de volta à pedra no fim |

### 9.5 As digitais

- Na integração, o `python lab/memoria_do_executor/digitais.py` contra o
  `C:\Users\pedro\.devilsden-build\wt-alpha-trem-build\digitais-76cc34f0.txt`: nenhuma digital sumida nem mudada; as novas só das
  classes novas (a correção E1). Os testes novos não imprimem hash em `[medida]`.
- A prova de "nenhum bloco muda" é o `EstatuasNoChunkTest` (o passo só fala com o chunk pelo `LeitorDoChunk` e pelo `Criador`, sem
  `setBlock`) e o GameTest `asEstatuasNaoMudamBloco`.
- Se alguma digital mudar, é a trava de coerência: parar, achar o porquê e levar ao dono antes de gravar a digital nova.

### 9.6 A raridade medida

- O roteiro `novo-dragao-raridade`: um mundo novo, de dia, com o diretor ligado. O jogador vai a 6 pontos, 5 min de jogo em cada: o
  miolo da metrópole, uma vila, o deserto queimado, o vulcão, a floresta morta e o leito seco.
- Uma leitura a cada 10 s do `/dd nether estado`, com os vivos marcados por tipo. A série vai ao `lab/mede_noite_nether.py`, com a leitura
  do tipo novo.
- **A régua (PROPOSTA):** a média de dragões vivos ÷ a de ghasts vivos fica **entre 0,25 e 0,45**. O número medido vai ao doc 21, na 13.2.

## 10. O desempenho

> **Correção E2:** o desempenho do cliente se mede no `novo-cidade`, na vista do miolo, com o número contado pelo `/dd novas estado`; o
> teste da laje segue só como o pior caso: o número contado × 1,5. A integração faz.

- **O servidor:**
  - o relógio dos anjos (4.3);
  - o custo do passo das estátuas na geração (o `System.nanoTime` somado e escrito no log a cada 1.000 chunks);
  - o tique das estátuas de pedra, medido pelo `/dd novas estado` com o perfil do servidor ligado.

  **As réguas (PROPOSTA):**
  - 40 estátuas carregadas de dia custam ≤ 0,5 ms por tique;
  - 12 anjos acordados com alvo perto de 1 jogador: o olhar fica com média ≤ 0,3 ms e pior ≤ 2 ms;
  - o passo das estátuas fica ≤ 2% do tempo do `Estrada.place`.
- **O cliente:** o roteiro `novo-desempenho` e o `-shader`, no molde do `tex-desempenho`: a laje em y 200, a câmera parada, só o `summon`,
  a máquina sozinha (`maquina_sozinha.sh`), no worktree do main e no do ramo; 0, 12 e 24 estátuas e 2 dragões.
  - **A régua:** com 24 estátuas e 2 dragões, a mediana do quadro fica ≤ a do main + 1,0 ms e o p99 ≤ + 2,0 ms, com o Sodium e com o Iris.
  - Se não passar, o 1º corte é o de longe (6.2): a 32 em vez de 48.
  - A passada da sombra do Iris conta em dobro, como na 12.1 do doc 21.

## 11. Os riscos conhecidos

1. **O construtor na thread da geração:** a estátua nasce e é salva fora da thread do servidor. O construtor, o `registerGoals` e o
   `addAdditionalSaveData` das 3 **não podem** tocar em mapa estático nem em evento. O `ENTITY_LOAD` só chega quando o chunk carrega de
   verdade. Um teste da base cria 1.000 em paralelo, sem o mundo.
2. **A câmera em terceira pessoa** (o F5) mostra o que está atrás do jogador, e o servidor não sabe disso: o anjo pode andar visto pela
   câmera de trás. É uma limitação conhecida.
3. **O cone de 80°** é mais largo que a tela comum (~51° na horizontal com o FOV 70 em 16:9). O anjo congela um pouco fora da tela: o
   jogador nunca o vê andar, ao preço de ele andar menos. É ajustável pela medida.
4. **O resto da interpolação** (3 tiques no cliente) pode mostrar um deslize curto depois do olhar. A previsão do olhar e a memória de 6
   tiques são a defesa; a sequência de fotos do `novo-anjo` é a prova.
5. **A estátua dos saves antigos:** o `EstatuasNoChunk` só roda num mundo nascido nesta versão (a correção B1). Num save de antes,
   nenhuma estátua em lugar nenhum.
6. **O `FlyingPathNavigation` nos prédios** pode buscar muito: o seguir 40 dá ≤ 640 nós. O custo vai ao log da gárgula; se pesar, o planar
   e a volta em linha reta seguram a maior parte.
7. **A coerência que achei** (para o integrador levar ao dono, sem corrigir em silêncio): o 06 diz que o Roxo-hematoma `#4F2840` tem luma 48,
   e a conta da Rec. 709 dá **50**. Também, os cemitérios citados no pedido ainda não existem no gerador (o quadro, item 11).

## 12. Os documentos e o fim

- `21-as-criaturas.md`: a seção 13 (8.1) e a linha no "Vizinhos". `05-ferramentas-de-teste.md`: o `/dd novas` e os roteiros.
  `01-ambiente.md`: o gerador e os pytest.
- `24-os-graficos.md`: uma linha (as estátuas desenhadas até 128 com o Iris), na integração.
- A lição em `docs/aprendizados/` (na integração): "a entidade posta na geração vai ao chunk como NBT: o construtor roda fora da thread do
  servidor, e o `shouldDespawnInPeaceful` apaga até a persistente".
- O integrador cuida do quadro desta especificação (a situação, os desvios medidos), da seção do `00-pedido.md` e da memória.
- `python lab/t_docs.py` tem de passar.

## 13. O que fica fora desta frente

- Os sons de verdade: o dono gera no ElevenLabs depois do 07-sons atualizado.
- Os cemitérios: vêm na rota nova e ganham anjos pela porta `anjoEm`.
- As 3 propostas do medo aprovadas em 03/12/2026: o carvão, a luz na mão que gasta e as criaturas que apagam a luz. Quando vierem, valem
  também para o dragão e as gárgulas (a pergunta 5).
- Os bosses e a obsidiana deles; os ovos de nascer; os itens exclusivos no drop; o revamp da jogabilidade.

## 14. As perguntas ao dono

1. **Quebrar a estátua de dia:** de pedra, a gárgula e o anjo são imunes, e a picareta só faz faísca. Assim não dá para "limpar a cidade"
   de dia. Quer que a picareta quebre a estátua?
2. **O anjo de manhã:** ele fica onde parou (a estátua amanhece no lugar novo, às vezes na sua porta) ou volta ao lugar dele (a igreja, a
   praça)? **O efeito de hoje (a frente do anjo, 05/12/2026):** ele FICA onde parou, e não some nunca (o anjo não é removido de longe; a
   origem fica guardada, mas sem uso). Por isso, noite após noite, os anjos de perto vêm andando até a porta da base do senhor, amanhecem
   ali e se juntam: em algumas semanas a porta pode ter vários. Se ele voltar ao lugar dele, a cidade fica como era e o susto é só à noite.
3. **Os cemitérios:** ainda não existem no gerador. Os anjos ficam nas igrejas, nas praças das vilas e nos parques das metrópoles, e os
   cemitérios ganham anjos quando vierem. Está bom assim?
4. **O que elas deixam cair:** o dragão, osso e couro; a gárgula, cascalho e pederneira; o anjo, pedregulho. Nunca
   obsidiana. Quer algum item próprio delas agora, ou fica para o overhaul do loot?
5. **A luz na mão:** como nos pesadelos, ela afasta o dragão e a gárgula só quando o senhor aponta a luz para eles (a até 8 blocos); a luz
   posta no chão afasta sempre. Concorda? E as propostas do medo que vêm depois (a luz que gasta, a criatura que apaga a luz) valem também
   para os dois?
6. **O dragão à noite:** ele caça à noite (é o único que nasce de noite) ou some com os outros na fuga? (Hoje: caça à noite; a correção
   A3.)
7. **A membrana de phantom no drop do dragão:** ela mostra o nome de um mob que não existe no mundo, e por isso saiu do drop (a correção
   B10). Quer de volta?
