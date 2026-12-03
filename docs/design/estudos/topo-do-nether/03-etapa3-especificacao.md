---
title: Topo do Nether, etapa 3 — a especificação (o lampião)
atualizado: 02/12/2026
cobre: a especificação da etapa 3 da mudança de rota (o lampião que o piglin dropa: o bloco e o item, o tempo no bloco e no item, o apagar, o reacender com a tocha, a luz na mão com e sem o shader, o 4º pool do piglin, os testes, as provas no jogo e o desempenho), escrita só com leitura e gravada pelo implementador com as decisões do agente e as correções dos críticos; o pedido é o 00-pedido.md (a seção O lampião); a base é o ramo topo-e2; a implementação está no ramo topo-e3
---

> **As decisões de 02/12/2026 (o agente, com o padrão de cada pergunta; o dono pode mudar qualquer uma; as perguntas vão a ele):**
> 1. **O drop nasce ACESO e cheio** (`devilsden_criaturas:lampiao`, sem etiqueta). A correção do crítico (gravidade alta, com prova): a
>    regra "nada gerado aceso" é da GERAÇÃO do mundo ([[../../../arquitetura/21-as-criaturas]], a 4.9: "A regra 'nada gerado aceso' é da
>    geração; o fogo do jogador é jogo"), e o drop de um mob não é geração; usar a regra aqui seria uma restrição inventada
>    ([[sem-restricoes-inventadas]]) e atrapalharia o pedido ("quebrado, pode ser usado na mão"). A alternativa (o drop apagado, para o
>    jogador acender com a tocha feita do carvão e dos gravetos do mesmo piglin) custa UMA linha no `piglin.json`: o teste
>    `LampiaoSoNoPiglinTest` aceita os dois ids no `piglin.json` (e só nele).
> 2. **A duração é fixa: 36.000 tiques (30 min)** = 5 × o máximo da tocha do projeto (a J4 sorteia de 3.600 a 7.200). A garantia é
>    5,0 × EXATAS contra a tocha mais longa, sem folga (o 7,26 medido é o de UMA tocha sorteada, 4.960 tiques). ⚑ Se a chama baixa contar
>    como "apagando" (a luz cheia contra a luz cheia), o pior caso fica ABAIXO de 5: o lampião 36.000 − 2.400 (a maior janela) = 33.600
>    contra a tocha 7.200 − 400 (o menor aviso) = 6.800, ou 4,94 ×; a folga custa subir a duração a 5 × 7.200 + 2.400 = 38.400 (32 min).
>    A alternativa sorteada que cumpre o "pelo menos 5 vezes" é de 36.000 PARA CIMA (por exemplo, de 36.000 a 54.000). ⚑ A revisão de
>    02/12/2026: a alternativa escrita antes (de 18.000 a 36.000, "5 × a faixa") quebrava o pedido: um lampião de 15 min ao lado de uma
>    tocha de 6 min dura 2,5 vezes a tocha. Saiu.
> 3. **O tempo só corre com o lampião POSTO, num chunk que tica.** Na mão e no inventário ele fica parado (como a tocha na mão, que também
>    não apaga). E posto, só gasta com o chunk dentro da distância de simulação (o pulso é o tique agendado do jogo: `ServerLevel.java:184`,
>    o `blockTicks` com o `isPositionTickingWithEntitiesLoaded`); o lampião deixado na base longe do jogador fica parado. A dica do item diz
>    isso ("A chama só corre com o lampião posto"). O efeito, para o dono: **na mão, o lampião aceso é uma luz que não acaba** (15 para os
>    pesadelos, mais que os 14 da tocha). A alternativa (gastar na mão) está desenhada na seção 9; a do chunk parado (descontar o tempo que
>    passou no 1º pulso de volta) mudaria também a tocha da J4: é do dono.
> 4. **A luz na mão SEM o shader não aparece** (como a tocha). ⚑ **A trava de coerência:** a Q44 (o LambDynamicLights fora) decidiu sobre a
>    TOCHA na mão; o pedido do lampião é mais novo (02/12/2026) e diz "quebrado, pode ser usado na mão". Sem o shader, esse "usar na mão" não
>    se cumpre como luz visível: vai ao dono como CONFLITO, não como decisão tomada. **Com o shader, só quem segura vê a própria luz** (o Iris
>    1.7.6 lê só o `Minecraft.getInstance().player`): a luz na mão de OUTRO jogador não aparece para ninguém. Nos dois casos os pesadelos
>    sentem o lampião aceso na mão de qualquer jogador (a `Percepcao` lê a luz do bloco do item, no servidor).
> 5. **Só o lampião apagado reacende**, com a tocha comum ou a das almas na mão; a tocha não se gasta. Agachado com a tocha na mão o jogo
>    não chama o `use` do bloco (`ServerPlayerGameMode.useItemOn`, linhas 320-323): a tocha vai ao bloco vizinho, como em todo bloco que se
>    usa (o mesmo da porta e do baú).
> 6. **A chuva não apaga o lampião** (a chama atrás do vidro, como a lanterna da J4). ⚑ A revisão de 02/12/2026: a chuva não chegaria a
>    ele de qualquer jeito. O lampião tem colisão (`forceSolidOn`) e sobe o heightmap MOTION_BLOCKING, e o pulso pergunta o
>    `isRainingAt` do PRÓPRIO lugar, que para ele é sempre falso: o lampião bloqueia o próprio céu. O GameTest `aChuvaNaoApaga` só confere
>    que ele segue aceso debaixo da chuva; quem guarda a escolha é o `LuzesQueApagamTest` (`!LAMPIAO.apagaNaChuva`). Se o dono quiser que a
>    chuva apague, o pulso tem de perguntar o bloco de cima, não só trocar o `false`.
> 7. **A chance no drop: 8% por piglin, mais 2% por nível de Saque** (cerca de 1 a cada 12 piglins, a infestação de uma metrópole).
> 8. **A luz: 15 aceso (a da lanterna), 11 na chama baixa (os últimos 60 a 120 s), 0 apagado.**
>
> **As correções dos críticos que ENTRAM (valem sobre o texto abaixo):**
> - **O drop aceso** (a decisão 1) e o `LampiaoSoNoPiglinTest` que aceita o aceso no `piglin.json` e só nele.
> - **A força do bloco** (`strength(1.0)`) é só PROPOSTA: a frase do dono "quebrado, pode ser usado na mão" fala do item depois de
>   quebrado, não de quebrar com a mão vazia.
> - **A Q44 não decidiu sobre o lampião** (a decisão 4): o roteiro `-mao` sem o shader REGISTRA o fato, não aprova nada.
> - **A dica do item não engana:** o "Resta N min" vem com a linha "A chama só corre com o lampião posto" (a decisão 3).
> - **A regra certa do modelo próprio** é [[arte-texturas-e-modelos]] (nada da Mojang), não a [[nada-com-cara-de-padrao]] (essa é a
>   variedade por sorteio do que o jogador vê). O GameTest 11 prova a forma própria, não o "nada com cara de padrão".
> - **O multijogador** (a decisão 4) e **o chunk parado** (a decisão 3), escritos para o dono.
> - **O mesmo lugar reocupado antes do pulso pendente** (o lampião quebrado e outro posto no mesmo bloco em menos de 2 s): o jogo guarda um
>   só tique por posição e bloco (`LevelChunkTicks.schedule`), vale o antigo, e o 1º desconto do novo cai entre 1 e 39 tiques depois do
>   pôr: o erro de "até 40 tiques por vez" (seção 3) pode chegar a ~79 nesse caso. Aceito e escrito; a prova t3 (± 80) é noutro lugar.
> - **Os GameTests 6 e 7** quebram com `helper.getLevel().destroyBlock(helper.absolutePos(pos), true)` (o `GameTestHelper.destroyBlock` NÃO
>   solta o item: `GameTestHelper.java:260-262`) e conferem que caiu EXATAMENTE 1 item.
> - **O passo `usar` não agacha** (agachado, o reacender não acontece).
>
> **Os desvios do implementador (02/12/2026):** o passo `usar` mora no `Roteiro` e no `ExecutorRoteiro` (não no `JogadorDeTeste`: o
> jogador de teste é o modo autônomo, e o clique é um passo); o histograma das fotos é o `lab/mede_lampiao.py` (o passo `histograma` do
> roteiro é o das classes da JVM); a medida do tique é o `dd criatura tique` (não existe `medir_tique`); o aviso do reacender é uma linha
> `[abrigo] lampiao_aceso` direto no log (sem um tipo novo no `AvisosDoAbrigo`); as constantes puras (a janela sorteada) ficam no
> `TempoDoLampiao`, e o `Lampiao` guarda as de compilação (o teste de unidade não inicia a classe que registra os blocos).

> **A situação (02/12/2026, 22:40):** implementado no ramo `topo-e3` e medido no jogo; todos os critérios da 7.3 que se medem por número
> passaram (os números no [[../../../arquitetura/21-as-criaturas]], 4.16; as pranchas `e3-lampiao-sem-shader.jpg` e
> `e3-lampiao-shader.jpg` nesta pasta). Sem o shader a luz na mão não aparece (o fato da decisão 4). NÃO aprovado: as perguntas da seção 13
> esperam o dono. A suíte inteira, o dev e os GameTests no servidor do trem ficam para o integrador.
>
> **A revisão (02/12/2026, ~23:00; os 9 achados de 3 revisores):** ⚑ **A frase do pedido "quebrado, pode ser usado na mão" NÃO está
> cumprida SEM o shader** até o dono responder à pergunta 4: medido, o chão da sala com o lampião aceso na mão é 11,80, igual ao da tocha,
> ao do apagado e ao da mão vazia (11,84); só com o shader o aceso dá 52,40 (a vazia 15,59), e só quem segura vê. Não conta como item feito.
> As fotos sem o shader, medidas de novo pelo `lab/mede_lampiao.py` (que agora junta o `e3` e o `e3s` no mesmo JSON; antes a rodada com o
> shader apagava o `e3`): à meia-noite o aceso 72,9, a chama baixa 60,4 (o máximo 162,9), o apagado 46,4 (127,8), a lanterna 86,9; o aceso
> é **1,57 ×** o apagado (a régua: ≥ 1,5). Os números de antes (61,1, 46,2, 87,1 e 1,58) não se reproduziam com as fotos que ficaram.
> A duração garantida é 5,0 × a tocha mais longa (a decisão 2; o 7,26 é de um sorteio). O código: o lampião do item já na janela nasce com
> a chama baixa; os GameTests não deixam lampião aceso; a luz do lugar ao apagar voltou à prova; o fogo do lampião ganhou teste.

# Topo do Nether, etapa 3: o lampião

> Especificação para o implementador. Escrita em 02/12/2026 só com leitura; gravada pelo implementador com o quadro acima.
> O pedido está em `docs/design/estudos/topo-do-nether/00-pedido.md` (a seção O lampião) e na memória [[mudanca-de-rumo-topo-do-nether]] (a seção 5).
> Os nomes foram conferidos com `python lab/fonte_mc.py` (1.20.1, Mojmap). O Iris 1.7.6 foi lido no jar com o `javap`. **Quem decide é o `gradlew.bat build`.**
> **Base:** o ramo `topo-e2` (o `piglin.json` com os 3 pools e o `PiglinLootTest`). O worktree é `C:/Users/pedro/.devilsden-build/wt-topo-e3` (o ramo `topo-e3`).
> Todo número que o dono não deu vem marcado **PROPOSTA**.

## 0. O que já existe e é reaproveitado (a "tocha comum do projeto")

A J4 da Alpha ("as tochas que apagam", 26/11/2026) está em `mods/criaturas` (`goals/abrigo/LuzesQueApagam`, o doc 21, a seção 4.15):

- **A tocha posta pelo jogador** sorteia de `TOCHA_MIN` = 3 min a `TOCHA_MAX` = 6 min (3.600 a 7.200 tiques). O `LuzesQueApagamTest` deu a
  faixa de 3,0 a 6,0 min. No jogo, até hoje só se mediu uma tocha forçada a 20 s; a prova da 7.3 mede uma tocha natural do começo ao fim.
- **A lanterna do jogo** sorteia de 10 a 15 min e apagada vira a `LANTERNA_APAGADA`.
- **O relógio de cada luz** mora num anexo do chunk (`devilsden_criaturas:relogios`, `RelogiosDoChunk`): o resto, a janela do aviso e o
  tique em que a luz foi posta. Sem block entity.
- **O pulso** é o tique agendado do jogo a cada 2 s (`PULSO` = 40), entregue pelo `RelogioDaLuzMixin` (a cabeça do `ServerLevel.tickBlock`);
  para com o chunk parado; o relógio sobrevive ao salvar.
- **O relógio da luz arrancada** só sai no PRÓXIMO pulso: a tabela de loot ainda o lê quando o bloco quebra (a `LuzInteira`).
- **A luz na mão das criaturas** (`Percepcao.emissao`, `RoerOAbrigo.luzNaMao`) é `Block.byItem(item).defaultBlockState().getLightEmission()`.

**A escolha de desenho:** o lampião é mais um `Tipo` das `LuzesQueApagam`, com o mesmo anexo e o mesmo pulso, sem block entity nem laço,
e herda o pilar que afunda (`mover`), a marca do posto, a fumaça e o aviso no log e o `/dd criatura abrigo tocha relogio SEGUNDOS`.

## 1. Os arquivos

### 1.1 `mods/criaturas` (o pacote novo `com.devilsden.criaturas.lampiao`)

| arquivo | faz |
|---|---|
| `lampiao/Lampiao.java` (**novo**) | Registra os 2 blocos, os 2 itens, a função de loot e a aba criativa; as constantes da seção 3; o `reacender`. Chamado no `LuzesQueApagam.iniciar()` depois do `BlocosDasLuzes.registrar()`. A lista `Lampiao.BLOCOS` fica fora do `BlocosDasLuzes.TODOS` (os 7 sem item) |
| `lampiao/BlocoDoLampiao.java` (**novo**) | `extends LanternBlock`, a propriedade `baixa`, o `setPlacedBy` (o tempo do item vai ao relógio) e o `getShape` próprio |
| `lampiao/BlocoDoLampiaoApagado.java` (**novo**) | `extends LanternBlock`: o `use` (o reacender) e o `getShape` próprio |
| `lampiao/ItemDoLampiao.java` (**novo**) | `extends BlockItem` (os dois itens): a barra e a dica |
| `lampiao/TempoDoLampiao.java` (**novo**, conta pura) | a etiqueta `tempo_aceso`, o resto, a barra, os minutos, a janela sorteada |
| `lampiao/TempoDoLampiaoNoLoot.java` (**novo**) | a função de loot `devilsden_criaturas:tempo_do_lampiao` |
| `goals/abrigo/LuzesQueApagam.java` | o `Tipo.LAMPIAO` e os ganchos da 4.2; o `darRelogio` com a janela; o `trocar` e o `comRelogioPerto` públicos |
| `client/CamadaDasLuzes.java` | os `Lampiao.BLOCOS` no `RenderType.cutout()` |
| `data/minecraft/loot_tables/entities/piglin.json` | o 4º pool (seção 6), à mão |
| as tabelas `blocks/lampiao*.json`, os modelos, os blockstates, as texturas, os nomes e a tag da picareta | gerados pelo `lab/gera_tochas.py` |

### 1.2 `lab/`

| arquivo | faz |
|---|---|
| `lab/gera_tochas.py` | a seção "o lampião": 3 texturas de bloco e 2 ícones por código, 6 modelos de bloco com elementos NOSSOS (o pai é só o `block/block`), 2 modelos de item, 2 blockstates, 2 tabelas de loot, a tag e os nomes. Não toca no `piglin.json` |
| `lab/test_gera_tochas.py` (**novo**, pytest) | as cores por número (seção 2.3) |
| `lab/mede_lampiao.py` (**novo**) | a luma dos recortes das fotos (o aceso, a baixa, o apagado; o chão com cada coisa na mão) |

### 1.3 `mods/dev` (nunca entra no pack)

| arquivo | faz |
|---|---|
| `ComandosLampiao.java` (**novo**), registrado no `DevilsDenDev` | `/dd lampiao …` (seção 7.2) |
| o passo `usar X Y Z FACE [secundaria]` (no `Roteiro` e no `ExecutorRoteiro`; o `RoteiroTest`) | o clique direito de verdade, pelo cliente |
| `gametest/GameTestsE3.java` (**novo**) | seção 7.1 |
| `roteiros/topo-nether-e3-*.txt` (**novos**) | seção 7.3 |

### 1.4 O shader (`pack/shaderpacks/DevilsDenShaders/shaders/`, à mão)

| arquivo | muda |
|---|---|
| `block.properties` | no `block.10035` (o grupo da lanterna), `devilsden_criaturas:lampiao:baixa=false`; no `block.10036` (a tocha e a chama baixa), `devilsden_criaturas:lampiao:baixa=true`. O apagado em nenhum grupo de luz |
| `item.properties` | no `item.10035`, `devilsden_criaturas:lampiao`. O apagado não entra |

## 2. O bloco e o item

### 2.1 Os IDs

| id | o que é | luz |
|---|---|---|
| `devilsden_criaturas:lampiao` (bloco e item) | o aceso | `baixa=false` → **15**; `baixa=true` → **11** (PROPOSTA: os −4 da tocha baixa da J4) |
| `devilsden_criaturas:lampiao_apagado` (bloco e item) | a vela apagada | **0** |

- As propriedades `hanging` e `waterlogged` vêm do `LanternBlock` (`LanternBlock.java:22-64`); o aceso tem mais a `baixa`.
- O comportamento parte de `BlockBehaviour.Properties.of()`, **nunca** do `copy(Blocks.LANTERN)` (que traz o `requiresCorrectToolForDrops`,
  `Blocks.java:5684-5696`): `mapColor(METAL)`, `forceSolidOn()`, `strength(1.0F)` (PROPOSTA: quebra na mão e volta inteiro),
  `sound(SoundType.LANTERN)`, `noOcclusion()`, `pushReaction(DESTROY)`.
- Herdar do `LanternBlock` é só o pendurar e o alagar; o modelo, a forma e a textura são nossos ([[arte-texturas-e-modelos]]).
- **O item:** `ItemDoLampiao extends BlockItem` nos dois, `stacksTo(16)` (PROPOSTA). O `Registry.register(BuiltInRegistries.ITEM, …)`;
  o `Item.BY_BLOCK` se preenche pela Fabric API (o `registrar()` confere o `asItem()`).
- **A aba criativa:** `CreativeModeTabs.FUNCTIONAL_BLOCKS`, os dois. **Sem receita** (o dono só disse "o piglin dropa").

### 2.2 A forma (nada flutuando)

- **No chão** o pé em y 0: `box(4,0,4,12,1,12)` e `box(5,1,5,11,10.5,11)`.
- **Pendurado**, subido 4, o gancho até y 16: `box(4,4,4,12,5,12)`, `box(5,5,5,11,14.5,11)`, `box(7.5,14.5,7.5,8.5,16,8.5)`.
- O `canSurvive` é o da lanterna.

### 2.3 O modelo e a textura (nossos, 16 × 16 por código)

| elemento (no chão) | de → até |
|---|---|
| o pé | [4,0,4] → [12,1,12] |
| o vidro com a armação | [5.5,1,5.5] → [10.5,8,10.5] |
| a vela | [7,1,7] → [9,4,9] |
| a chama | 2 planos cruzados a 45°, [7.5,4,8] → [8.5,6.5,8] |
| a tampa | [5,8,5] → [11,9,11] |
| a chaminé | [6.5,9,6.5] → [9.5,10.5,9.5] |
| a alça de arame | [7.75,10.5,5] → [8.25,11.5,11] |

- Pendurado: o corpo subido 4 e o gancho em pé até y 16.
- Os 6 modelos (`lampiao`, `lampiao_baixa`, `lampiao_pendurado`, `lampiao_baixa_pendurado`, `lampiao_apagado`, `lampiao_apagado_pendurado`)
  diferem só na chama: a inteira, a brasa pequena ([7.75,4,8] → [8.25,5,8]) ou o pavio ([7.75,4,7.75] → [8.25,4.75,8.25]). O pai é só
  o `block/block`; **proibido** o `template_lantern`.
- O item é um ícone chapado (`item/generated`): a alça nas linhas 0-1, a tampa 2-3, o vidro 4-13, a chama 7-9 (a vela abaixo, 10-13),
  o pé 14-15.

**A paleta (PROPOSTA; a luma Rec. 709):** FERRO 58,53,49 (≈54); FERRO_LUZ 79,72,66 (≈72); FERRUGEM 109,63,44 (≈71, em linha);
FULIGEM 34,30,28 (≈30); CERA 204,194,168 (≈194); CERA_SOMBRA 166,156,134 (≈157); a ponta queimada 96,88,78 (≈88); PAVIO 28,25,23 (≈25);
CHAMA 255,246,206 (≈245); a borda 246,176,74 (≈186); BRASA 214,120,52 (≈134).

**As regras do `lab/test_gera_tochas.py`** (os estados pela luma e pela quantidade, nunca pelo matiz): o aceso ≥ 4 px de chama com luma
≥ 230; o baixo 0 px ≥ 230 e de 2 a 3 px entre 120 e 200; o apagado 0 px ≥ 120 na região da chama; o mesmo nos ícones; a armação ≤ 90;
nenhum `parent` `block/template_`.

### 2.4 As tabelas de loot dos blocos (geradas)

- `blocks/lampiao.json`: o item `lampiao` com a função `devilsden_criaturas:tempo_do_lampiao` e o `survives_explosion` (com a chama
  inteira ou baixa).
- `blocks/lampiao_apagado.json`: o item `lampiao_apagado` com o `survives_explosion`.
- A `luz_inteira` da J4 não vale aqui: o lampião sempre volta inteiro, com o tempo.

### 2.5 Os nomes e as dicas

| chave | pt_br | en_us |
|---|---|---|
| `block.devilsden_criaturas.lampiao` | Lampião | Hurricane Lamp |
| `block.devilsden_criaturas.lampiao_apagado` | Lampião Apagado | Burnt-Out Hurricane Lamp |
| `item.devilsden_criaturas.lampiao.resta` | Resta %s min de chama | %s min of flame left |
| `item.devilsden_criaturas.lampiao.parada` | A chama só corre com o lampião posto | The flame only burns while the lamp is placed |
| `item.devilsden_criaturas.lampiao_apagado.dica` | Ponha no chão e reacenda com uma tocha | Place it and relight it with a torch |

## 3. O estado: o tempo no bloco e no item

O 1.20.1 não tem os componentes de item (chegam no 1.20.5): o estado é a etiqueta NBT (`getTag()`, `getOrCreateTag()`, `removeTagKey`).

| constante (em `Lampiao`) | valor |
|---|---|
| `DURACAO` | 36.000 tiques = `5 * TOCHA_MAX` (a decisão 2) |
| `JANELA_MIN`, `JANELA_MAX` | 1.200 e 2.400 tiques (PROPOSTA) |
| `LUZ`, `LUZ_DA_BAIXA` | 15 e 11 |
| `CHANCE_NO_PIGLIN`, `POR_SAQUE` | 0,08 e 0,02 |

- **No item:** a chave `tempo_aceso` (int, de 0 a `DURACAO` − 1) é o tempo já aceso. Ausente vale 0 (cheio); gravar 0 tira a chave (o
  cheio empilha com o do comando). Não usar a `BlockStateTag` (`BlockItem.java:84`).
- **No bloco:** o relógio do anexo; o resto é `DURACAO − tempo_aceso`, no mínimo 1.
- **A precisão:** o relógio desconta de 40 em 40 tiques; o tempo devolvido tem erro de até 40 tiques por vez que o lampião é posto e
  retirado (até ~79 se o mesmo lugar é reocupado antes do pulso pendente; as correções acima).
- **A conta pura** (`TempoDoLampiao`): `tempoAceso`, `resto = max(1, DURACAO − corte)`, `tempoDoResto`, `largura = round(13 × resto /
  DURACAO)`, `minutos = ceil(resto / 1.200)`, `janela`.
- **A barra e a dica:** a barra só com `tempo_aceso > 0`, a cor FIXA `0xE8B04A` (o comprimento é o que se lê); a dica `.resta` e a
  `.parada`; o apagado mostra a `.dica`.

## 4. O pôr, o pulso, o apagar e o tirar

### 4.1 O pôr

- A ordem no `BlockItem.place` (`BlockItem.java:55-100`): o `placeBlock` (74, que o `BlocoPostoMixin` embrulha e chama o `aoPor`), o
  `setPlacedBy` (86) e o `shrink` (96).
- O `aoPor` ignora o `Tipo.LAMPIAO` (uma só fonte do relógio, sem o sorteio).
- O `BlocoDoLampiao.setPlacedBy` (só no servidor) chama o `darRelogio(level, pos, estado, resto do item)`, que sorteia a janela do lampião
  para o tipo LAMPIAO (a sobrecarga com a janela dada também existe). Com o resto já dentro da janela, o 1º pulso baixa a chama.
- O lampião do `setblock` não passa pelo `setPlacedBy`: fica aceso sem fim e volta sem etiqueta (a regra das tochas da J4).

### 4.2 Os ganchos em `LuzesQueApagam`

- `Tipo.LAMPIAO(false)` (a chuva não apaga); `tipo(LAMPIAO)` = `LAMPIAO`, o apagado dá `null`; `chamaAcesa` inclui o lampião;
  `duracao(LAMPIAO)` = `DURACAO`.
- No pulso, na janela: com `baixa=false`, o `trocar` para `baixa=true` (a luz 11), a fumaça de 4 e o aviso `CHAMA_BAIXOU` ("o lampião, a
  chama baixa"); nos pulsos seguintes, a fumaça e o estalo, como a lanterna. O próximo tique é o do mesmo bloco.
- `apagada` vira o `lampiao_apagado` com o `hanging` e o `waterlogged`; `nome` = "o lampião"; `ponta` pelo modelo (0,33 no chão, 0,58
  pendurado).

### 4.3 O apagar

- O pulso que zera: o relógio sai, o bloco vira o apagado (a luz a 0 na hora), a fumaça de 10 e o aviso `TOCHA_APAGOU` "o lampião, pelo
  tempo" com a idade. **O som:** `SoundEvents.CANDLE_EXTINGUISH` (a vela), `BLOCKS`, volume 1,0 (PROPOSTA).
- Nada apaga o lampião além do tempo: nem a chuva, nem os pesadelos (a Q12).

### 4.4 O tirar: o tempo volta ao item

- A função `TempoDoLampiaoNoLoot extends LootItemConditionalFunction` (o `ORIGIN`): com relógio no lugar, `gravar(stack,
  tempoDoResto(resto))`; sem relógio, sem etiqueta. Registrada no `onInitialize` (antes de qualquer recarga de datapack).
- Vale por qualquer caminho de quebra (o jogador, o apoio que cai, o pistão, a explosão): o relógio só sai no próximo pulso.

## 5. O reacender (`BlocoDoLampiaoApagado.use`)

- Com `player.mayBuild()` e a tocha comum ou a das almas na mão: nos dois lados `InteractionResult.sidedSuccess(level.isClientSide)` (sem
  isso o cliente prevê a tocha posta ao lado); no servidor, o `Lampiao.reacender`: o aceso cheio com o `hanging` e o `waterlogged`, o
  `trocar` (a marca do posto passa), o `darRelogio(DURACAO)` (a duração volta a 5 vezes), o `FLINTANDSTEEL_USE` (0,6; 1,2; PROPOSTA), 3
  `SMALL_FLAME` na ponta e a linha `[abrigo] lampiao_aceso em X Y Z`.
- A tocha não se gasta; outro item ou a mão vazia: `PASS`. O aceso não muda (`PASS`). O item apagado não acende na mão. **Agachado não
  reacende** (o jogo pula o `use` do bloco).

## 6. O drop do piglin: o 4º pool

- O pool 4 com as **mesmas** condições dos outros 3 (o `any_of` dos 5 `location_check`: o Nether real com a tabela vazia), 1 entrada, o
  `devilsden_criaturas:lampiao` (a decisão 1), com a chance na ENTRADA (o `PiglinLootTest.biomas()` exige `any_of` no pool):

```json
{ "rolls": 1, "bonus_rolls": 0,
  "conditions": [ <o mesmo any_of dos 5 biomas> ],
  "entries": [ { "type": "minecraft:item", "name": "devilsden_criaturas:lampiao",
    "conditions": [ { "condition": "minecraft:random_chance_with_looting", "chance": 0.08, "looting_multiplier": 0.02 } ] } ] }
```

- A condição lê o Saque do `KILLER_ENTITY` (morto pelo hoglin, pelo wither skeleton ou pelo pesadelo: Saque 0, 8%). Sem `killed_by_player`.
- 8% dá em média 1 lampião a cada 12,5 piglins; com o Saque III, 14%.

## 7. As provas

### 7.1 Os testes de unidade e os GameTests

| teste | confere |
|---|---|
| `TempoDoLampiaoTest` (**novo**) | sem a chave dá 0; gravar 0 tira a chave; os extremos se cortam; resto + tempo = `DURACAO`; a barra de 13 a 0; a dica arredonda para cima |
| `LuzesQueApagamTest` (+1 caso) | `DURACAO ≥ 5 × TOCHA_MAX`; a janela de 1.200 a 2.400 em 10.000 sorteios; a chuva não apaga o tipo |
| `PiglinLootTest` (muda) | 4 pools; o 4º com o lampião, a `random_chance_with_looting` 0,08 e 0,02 na entrada e os 5 biomas; os ids nossos com o modelo de item e a tabela do bloco |
| `LampiaoSoNoPiglinTest` (**novo**) | varre os `data` de todos os mods: o aceso só no `piglin.json` e na tabela dele; o apagado só no `piglin.json`, na tabela dele e na tag da picareta |
| `lab/test_gera_tochas.py` (**novo**) | as regras de luma da 2.3 e o "nenhum `template_`" |
| `RoteiroTest.oPassoUsar` (**novo**) | o passo `usar` |

**Os GameTests** (`GameTestsE3`, um lote por teste `e3_*`): 1 `oItemPoeComOTempo` (o resto 30.000 exato, 1 relógio, o item gasto); 2
`aChamaBaixaNaJanela`; 3 `apagaNoTempo` (no chão e pendurado; a luz do lugar a 0); 4 `reacendeComATocha` (a comum e a das almas; a tocha com
a mesma contagem; nenhuma tocha nos 6 vizinhos); 5 `naoReacendeSemTocha`; 6 `quebradoGuardaOTempo` (o `Level.destroyBlock(pos, true)`:
EXATAMENTE 1 item com 16.000; e o jogador em sobrevivência: 6.000); 7 `doSetblockVoltaCheio` (EXATAMENTE 1 item, sem etiqueta); 8
`aChuvaNaoApaga`; 9 `aLuzNaMao` (15 aceso nas duas mãos, 0 apagado); 10 `oPilarLevaORelogio`; 11 `oBlocoComOModeloNosso` (a forma difere
da lanterna; encosta no apoio).

### 7.2 As ferramentas no jogo

- **O passo `usar X Y Z FACE [secundaria]`:** olha o centro da face e chama `Minecraft.getInstance().gameMode.useItemOn(jogador, mão, new
  BlockHitResult(…))` (`MultiPlayerGameMode.java:293`), mais o `swing`. Não agacha.
- **`/dd lampiao`** (`ComandosLampiao`): `estado RAIO NOME` (`saida/NOME/lampiao.json`), `luz NOME` (`luz.json`: a luz de bloco de 0 a 10
  a leste), `dar TEMPO_ACESO` / `dar apagado`, `quebrar X Y Z` (`ServerPlayerGameMode.destroyBlock`), `inventario NOME`
  (`inventario.json`) e `encher N`.

### 7.3 Os roteiros (a semente 20261003, as criaturas desligadas, o diretor do Nether pausado, o tempo limpo)

| roteiro | passa se |
|---|---|
| `topo-nether-e3-lampiao` e `-shader` | a luz medida: o aceso 15, 14, 13… (−1 por bloco); a baixa 11; o apagado 0. O `lab/mede_lampiao.py`: o recorte da chama do aceso com luma ≥ 1,5 × a do apagado à meia-noite. As fotos lado a lado vão ao dono |
| `topo-nether-e3-tempo` | t1: o resto 30.000 ± 40; t2: `tempo_aceso` 6.000 ± 40; t3: 12.000 ± 80; t4: 0 relógios |
| `topo-nether-e3-duracao` (`limite 45`) | a tocha `tocha_apagou … a tocha, pelo tempo` com N_t de 3.600 a 7.200; o lampião `chama_baixou` com o resto de 1.200 a 2.400 e `tocha_apagou … o lampião, pelo tempo` com N_l de 36.000 a 36.040; N_l / N_t ≥ 5; o bloco termina apagado |
| `topo-nether-e3-reacender` | o aceso com o resto 36.000 ± 40; as 4 tochas seguem 4; nenhuma tocha nos 6 vizinhos nem no raio; a mão vazia e o graveto não mudam nada; a das almas reacende |
| `topo-nether-e3-mao` e `-shader` | com o shader: o aceso ≥ a tocha × 0,95 e ≥ 3 × a mão vazia; o apagado = a mão vazia ± 2. Sem o shader: REGISTRA o fato (a decisão 4) |
| `topo-nether-e3-drops` | o lampião em 8% ± 1,5 pontos das 2.000 rolagens; 0 no Nether real; 0 obsidiana; a carne em 100%; nas 200 mortes, pelo menos 1 lampião |
| `topo-nether-e3-desempenho` | 256 lampiões: a média ≤ a base + 0,3 ms e o p99 < 50 ms (PROPOSTA) |
| `topo-nether-e3-gametests` | os 11 GameTests no cliente |

## 8. O desempenho

Nenhuma block entity, nenhum laço: cada lampião aceso custa 1 tique agendado a cada 40 tiques (um `getAttached` e uma conta). A luz se
refaz 2 vezes na vida dele (a chama baixa e o apagar), mais 1 no reacender. A etiqueta só muda no tirar; a dica e a barra são do cliente.

## 9. A alternativa desenhada (se o dono disser que gasta na mão; a decisão 3)

- O `ItemDoLampiao.inventoryTick` (`Item.java:243`): no servidor, a cada 20 tiques, se o stack é o da mão principal ou o da secundária
  (conferir com `jogador.getOffhandItem() == stack`: o `Inventory.tick` passa o `selected == i` também para a secundária), soma 20 ao
  `tempo_aceso`; no fim troca pelo apagado com o `CANDLE_EXTINGUISH`.
- O `allowNbtUpdateAnimation` (`FabricItem`) devolve `false` (sem ele o item "pisca" a cada segundo); o `stacksTo(1)` no aceso; o custo, 1
  pacote de slot por segundo por jogador com o lampião na mão.

## 10. A luz na mão: o que acontece e por quê

- **Com o shader (o Iris 1.7.6):** o `IdMapUniforms$HeldItemSupplier.update` lê só o `Minecraft.getInstance().player` e faz o cast do item
  para o `IrisItemLightProvider`: se é `BlockItem`, a luz é a do `getBlock().defaultBlockState().getLightEmission()`. Por isso são DOIS
  blocos com DOIS itens: o padrão do `lampiao` (`baixa=false`) emite 15, o do apagado 0. Sem dependência do Iris nem código no cliente; o
  `HANDHELD_LIGHTING` já está ligado em todos os perfis (o doc 24, 7.2); o `item.10035` dá a cor do grupo da lanterna. **Só o próprio
  jogador vê a luz da sua mão** (a luz na mão dos outros não aparece sem um mod de luz dinâmica).
- **Sem o shader:** a luz não aparece, como a tocha. Os pesadelos veem o lampião aceso na mão de 48 a 64 blocos, o facho os faz recuar e
  o susto no escuro não acontece (a `Percepcao.luzNaMao`, o GameTest 9). Os caminhos para a luz visível sem o shader, com o custo, ficam
  para o dono (a decisão 4): o LambDynamicLights (um mod a mais, contra a Q44); um bloco `minecraft:light` invisível que segue a cabeça
  (2 refações de luz por bloco andado, a luz deixada para trás se o jogo cair, a água e o ar); uma luz no cliente pelo mapa de luz (o
  trabalho de um mod inteiro).

## 11. Os documentos e o fim

- `21-as-criaturas.md`: a 4.16 "O lampião", e na seção 10 o 4º pool. `22-o-loot.md`: o 4º pool e a função. `24-os-graficos.md`: a luz na
  mão pelo bloco do item e os ids nos `.properties`. `05-ferramentas-de-teste.md`: o passo `usar`, o `/dd lampiao` e os roteiros.
  `01-ambiente.md`: o `lab/gera_tochas.py` com o lampião, o `lab/test_gera_tochas.py` e o `lab/mede_lampiao.py`.
- A lição em `docs/aprendizados/`: "o Iris lê a luz na mão pelo estado padrão do bloco do item, e só a do jogador local".
- Os builds: `:criaturas:build`, os testes do dev pela vaga leve; a suíte inteira, o dev e os GameTests no trem.
- `python lab/t_docs.py` tem de passar. Os commits no `topo-e3`, sem `docs/.obsidian`, `logs/` nem `docs/video`.
- A memória: as respostas do dono, quando vierem, em `mudanca-de-rumo-topo-do-nether.md`, e o `python lab/backup_memoria.py`.

## 12. O que fica fora desta etapa

A receita; o lampião em móveis, carros, estruturas ou gerado no mundo; acender o item na mão; completar o aceso ou o baixo; apagar à mão;
a versão "das almas"; a luz visível na mão sem o shader (a decisão 4); o gasto na mão (a seção 9); o combustível; a revisão do catálogo; a
noite da etapa 4 (o lampião entra nela sem nada novo: a luz já afasta).

## 13. As perguntas ao dono

1. O lampião que o piglin dropa nasce aceso e cheio (o padrão agora) ou apagado (o senhor o acende com uma tocha)? A troca custa uma linha.
2. A duração: 30 min fixos (5 × o máximo da tocha: a garantia é de 5,0 vezes exatas contra a tocha mais longa)? Se a chama baixa do fim
   (os últimos 1 a 2 min) contar como "apagando", o pior caso fica em 4,94 vezes; para ter folga, 32 min. Sorteado, só de 30 min para cima
   (por exemplo, de 30 a 45 min): abaixo de 30 o lampião pode durar menos de 5 tochas.
3. Na mão o lampião não gasta (o padrão): na mão ele é uma luz que não acaba contra os pesadelos (15, mais que a tocha). E posto, só gasta
   com o senhor por perto (o chunk que tica), como a tocha e a fogueira. Mantém, ou gasta na mão (a seção 9) e/ou longe?
4. ⚑ O conflito: a Q44 deixou fora o mod de luz na mão (para a tocha); o pedido do lampião diz "pode ser usado na mão". Sem o shader a luz
   na mão não aparece; com o shader, só quem segura a vê. Os pesadelos sentem sempre. Mantém assim, ou o lampião ganha uma exceção?
5. Reacender: só o apagado, com a tocha comum ou a das almas, sem gastar a tocha (agachado não reacende). Quer completar o da chama baixa,
   e que a tocha se gaste?
6. A chuva não apaga o lampião (ele cobre o próprio céu, então a chuva não o alcança). Confirma?
7. A chance: 8% por piglin (mais 2% por Saque), ~1 a cada 12 piglins. Mais ou menos?
8. A luz: 15 aceso, 11 na chama baixa (os últimos 1 a 2 min), 0 apagado. Confirma?
