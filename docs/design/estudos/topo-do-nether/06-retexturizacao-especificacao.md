---
title: Topo do Nether, a retexturização das criaturas: a especificação (piglin, ghast, hoglin, wither skeleton)
atualizado: 03/12/2026
cobre: a especificação da retexturização na "versão completa" que o dono escolheu em 03/12/2026 (texturas nossas, modelos novos com dentes, presas e mandíbula com volume, variações sorteadas por indivíduo e as expressões) para o piglin (e o piglin bruto), o ghast, o hoglin e o wither skeleton; o desenho de cada criatura parte a parte com a UV, o gerador de texturas no lab, a escolha estável pelo UUID, a divisão em uma base e 3 frentes paralelas, as provas (fotos com e sem o shader, testes, o estado no cliente) e a medida do desempenho com muitos piglins; o quadro das decisões com as correções dos críticos (as que entraram e as recusadas, e por quê) e o que a base mediu. O pedido está no 00-pedido.md, seção "O pedido da retexturização das criaturas". A base é o main eb89fa61; a implementação vai nos ramos tex-base (a base e o piglin, feito), tex-ghast, tex-hoglin, tex-wither e na integração tex.
---

# Topo do Nether: a retexturização das criaturas

> A especificação foi escrita em 03/12/2026 só com leitura, passou por uma crítica (20 pontos) e foi gravada pelo implementador da BASE
> (o ramo `tex-base`) com as correções aplicadas. O pedido: [[00-pedido]], seção "O pedido da retexturização das criaturas", e a memória
> [[mudanca-de-rumo-topo-do-nether]] (03/12/2026, "Pode começar pela versão completa"). Os SONS ficam fora (o dono gera no ElevenLabs).
> Os nomes foram conferidos com `python lab/fonte_mc.py` (1.20.1, Mojmap) e **o `gradlew.bat build` decidiu** (verde no `tex-base`).
> Todo número que o dono não deu vem marcado **PROPOSTA**; "o número medido no jogo vale" ([[medido-no-jogo-vale]]).
> **Os worktrees:** a base em `C:/Users/pedro/.devilsden-build/wt-tex-base` (o ramo `tex-base`, do main `eb89fa61`); as frentes em
> `wt-tex-ghast`, `wt-tex-hoglin` e `wt-tex-wither`, a partir do commit da base; a integração em `wt-tex` (o ramo `tex`).

## O quadro das decisões (03/12/2026; o dono pode mudar qualquer uma; as perguntas na seção 13)

1. **Os renderizadores do jogo continuam, com modelos NOSSOS.** Cada criatura ganha um renderizador nosso, registrado pelo
   `EntityRendererRegistry` da Fabric (o `put` no mesmo mapa do `EntityRenderers`, trocando o do jogo). Ele herda do renderizador do jogo
   (ou do pai dele) e assa a NOSSA `LayerDefinition`, com os mesmos nomes de partes que o modelo do jogo exige: o `PiglinModel`, o
   `GhastModel`, o `HoglinModel` e o `SkeletonModel` continuam animando tudo, e as camadas do item na mão, da armadura e da cabeça
   continuam iguais. As partes novas são FILHAS das partes do jogo.
2. **Entram no registro** o `PIGLIN`, o `PIGLIN_BRUTE` (as 12 caras do piglin com as armaduras do bruto), o `GHAST`, o `HOGLIN` e o
   `WITHER_SKELETON`. **Ficam fora** o `ZOMBIFIED_PIGLIN` e o `ZOGLIN` (não nascem no ermo; a pergunta 13.2). O desenho vale para todos
   os mundos, inclusive os saves antigos.
3. **A variação vem do UUID**, sem nada novo na rede nem no save: a `VariacaoDoNether` (conta pura) mistura o UUID com um "sal" por
   traço. O mesmo mob é sempre o mesmo, no servidor e em todos os clientes.
4. **A variação mistura texturas prontas e partes que ligam e desligam.** Nenhum traço **opcional** aparece em todos (cada um entre 10% e
   90%, medido); as peças que todos têm (a boca, os dentes, as sobrancelhas) variam por indivíduo no ângulo, na textura e nos dentes que
   faltam ([[nada-com-cara-de-padrao]]; a correção 20).
5. **As expressões do piglin são três, no cliente:** o calmo, o agressivo (vence) e o pânico pela **mesma conta do servidor**
   (`NoiteDoNether.emPanico(uuid.hashCode(), dayTime)`, só no ermo; a correção 6), que vale também parado.
6. **O pixel: 1 texel por unidade do modelo**, menos no ghast (2). A base fez a prancha do piglin 1× contra 2× (a pergunta 13.1).
7. **A UV é toda NOSSA**; nenhum PNG da Mojang é lido, copiado ou recolorido (o pytest prova, 3.4).
8. **Os dentes e a tanga são planos de 1 face** (`addBox(..., Set<Direction>)`, 4 vértices contra 24), recortados pelo alfa; o piglin
   desenha com o `entityCutoutNoCull` (a correção nova do implementador, no quadro abaixo).
9. **As cores por número e o contraste pela luma** (o dono é daltônico): toda ferida se lê pela clareza, para cima ou para baixo (a
   correção 3).
10. **Os sons ficam fora**, junto com o que está na seção 12.

### As correções dos críticos (20 pontos) e o que o implementador achou

| # | a correção | entrou? | onde / por quê |
|---|---|---|---|
| 1 | a conta de vértices do piglin (15 a 22 cubos; o máximo 540) e os tetos do hoglin e do wither | **sim** | o teto do piglin é **540** (4.1, 7.3, 8); o `AparenciaDoPiglinTest` mede o mínimo 368 e o máximo 540. Os números do hoglin (512) e do wither (176 a 320, olhos 56) ficam para as frentes conferirem |
| 2 | as caixas que se sobrepunham na textura | **sim** (com outro arranjo) | a UV do piglin foi refeita pelo implementador (4.1); o pytest reprova qualquer sobreposição fora das áreas declaradas como compartilhadas (o tumor e a ombreira e/d). Os arranjos do ghast e do hoglin da crítica (o tumor 5×5×3 com a escala; as pernas em (0,110)/(20,110)) entram como estão |
| 3 | o contraste nos dois sentidos; o dente podre ≥ 40; as famílias do ghast ≥ 15 | **sim** | 3.3 e 3.4; o gerador escolhe o miolo que dá ≥ 36 de diferença da pele (a folga do grão) |
| 4 | os tons derivados (o RGB × fator, canal a canal) na paleta do teste | **sim** | o `comum.derivar`; cada derivado vai à legenda com nome, hex e RGB |
| 5 | escrever TUDO a cada quadro; o lado sorteado como duas partes | **sim** | o `PecasLigaveis.zerar()` volta todas as partes nossas à pose, à escala 1 e ao visível padrão; `dd_tumor_e/_d`, `dd_ombreira_e/_d` |
| 6 | o pânico pela conta exata do servidor | **sim** | `ExpressaoDoPiglin.panico` = `NoiteDoNether.emPanico`; o risco "o pânico pelo palpite" saiu da seção 9 |
| 7 | a suavização pelo tempo | **sim** | `a = 1 − e^(−Δt/τ)`, τ = 2 tiques (95% em 6 tiques a 10, 60 e 240 FPS, medido no teste). O estado fica num `WeakHashMap` por entidade dentro do renderizador (some com a entidade), não num mapa pelo `getId()` |
| 8 | o `MedidorDoDesenho.ligado()` público | **sim** | e o `contarNether` |
| 9 | a guarda "nada da Mojang" só durante o `gerar()` | **sim** | o `test_nada_da_mojang` |
| 10 | os limites dos testes de variedade | **sim** | 100.000 UUIDs com semente fixa; ≥ 4.000 combinações; a mais comum ≤ 1%; a correlação < 0,02 |
| 11 | o `tex-desempenho` só com comandos que o main tem | **sim** | o roteiro usa só o `summon` |
| 12 | o golpe e a besta: o wither skeleton como isca | **sim** (o piglin) | o `tex-piglin` põe 4 piglins com a IA, 1 bruto e 1 wither skeleton sem IA (200 de vida). O do hoglin fica para a frente |
| 13 | a vitrine com os traços (`maximo`, `minimo`...) | **sim** | `/dd tex vitrine ... [equipado] [ai] [traços]`; o `tex-piglin` tem a fileira do máximo e a do mínimo |
| 14 | a régua com o Sodium e o Iris | **sim** | seção 8 |
| 15 | a textura 2× no mod dev | **sim** | `devilsden_dev:textures/entity/nether/piglin/piglin_NN_2x.png`; o `/ddc tex variante piglin N 2x` |
| 16 | a interface `EstadoDoDesenho`; o `/ddc tex expressao` aceita qualquer palavra | **sim** | as frentes não tocam em nada da base |
| 17 | o `hat` vazio; partir do `PiglinModel.createMesh` | **em parte** | o `hat`, o `ear` e o `cloak` vazios entraram. Recusado o "partir do `createMesh`": a malha nasce do ZERO com os 14 nomes exigidos, para nenhuma UV do jogo sobrar escondida numa parte (o mesmo efeito, mais simples de conferir pelo pytest) |
| 18 | o pai das partes do ghast (os tentáculos e o `body` são filhos da raiz) | **sim** | 4.2 |
| 19 | as orelhas acompanham o `zRot` do jogo | **sim** | os pivôs `left_ear`/`right_ear` ficam vazios e as nossas orelhas são filhas |
| 20 | "nada com cara de padrão" só para o opcional; o rosto mede-se pelos ângulos | **sim** | o `AparenciaDoPiglinTest.asCombinacoes` |
| — | **(do implementador)** o tipo do desenho do piglin | **correção nova** | o `PlayerModel` desenha com o `RenderType::entityTranslucent` (o `PlayerModel`, l. 41), não com o `entityCutoutNoCull` que a decisão 8 supunha. Com ele, no Iris, a cabeça do piglin contra o céu SUMIA (as fotos `texs_*` de 03/12/2026, 20:28: só o corpo contra o chão aparecia). O `RenderizadorDoPiglin` troca o `getRenderType` pelo `entityCutoutNoCull` (o dos humanoides do jogo; também `NO_CULL`): o plano de 1 face aparece dos dois lados e o alfa 0/255 recorta igual; a rodada de 20:34 mostrou as cabeças inteiras |

## 0. O que o jogo já faz e o que é reaproveitado

| a criatura | o renderizador do jogo | o modelo e a textura do jogo | o que o modelo exige pelo nome |
|---|---|---|---|
| piglin | `PiglinRenderer(ctx, PIGLIN, PIGLIN_INNER_ARMOR, PIGLIN_OUTER_ARMOR, false)` | `PiglinModel extends PlayerModel`, 64 × 64 | `head` › `left_ear`, `right_ear`; `ear`, `cloak`, as mangas, as calças e a jaqueta (`PlayerModel`); `hat`, `body`, os braços e as pernas (`HumanoidModel`) |
| piglin bruto | o mesmo, com o `PIGLIN_BRUTE` e as armaduras dele | a mesma malha | a mesma |
| ghast | `GhastRenderer`, que assa o `ModelLayers.GHAST` fixo | `GhastModel extends HierarchicalModel`, 64 × 32; a textura muda com o `isCharging()` | `tentacle0` a `tentacle8`; ⚑ o `body` (pivô 0, 17,6, 0) e os tentáculos são filhos da RAIZ; os comprimentos vêm do `RandomSource.create(1660L).nextInt(7) + 8` |
| hoglin | `HoglinRenderer`, com o `ModelLayers.HOGLIN` fixo | `HoglinModel extends AgeableListModel`, 128 × 64 | `body` › `mane`; `head` › `right_ear`, `left_ear`; as 4 pernas. ⚑ Só desenha o `headParts` e o `bodyParts`: a parte nova é FILHA delas |
| wither skeleton | `WitherSkeletonRenderer` = `SkeletonRenderer` de 4 argumentos, escala 1,2 | `SkeletonModel extends HumanoidModel`, 64 × 32 | as do `HumanoidModel`; o `translateToHand` usa o braço |

- **O `HumanoidMobRenderer`** põe a `CustomHeadLayer`, a `ElytraLayer` e a `ItemInHandLayer`; o `PiglinRenderer` e o `SkeletonRenderer`
  acrescentam a `HumanoidArmorLayer` com as camadas de armadura DO JOGO (a armadura de ouro do piglin é a do jogo).
- **O `LivingEntityRenderer`** chama o `prepareMobModel` e o `setupAnim` a cada quadro. O `setupAnim` do `PiglinModel` só mexe na cabeça,
  no corpo, nos braços e no `zRot` das orelhas: os ângulos que nós pomos nas partes `dd_*` antes do `super.render` valem até o desenho.
- **O registro da camada:** `EntityModelLayerRegistry.registerModelLayer` recusa a mesma camada duas vezes.
- **O medidor do desenho** (`client/MedidorDoDesenho`, o doc 21, 2.11): liga com o arquivo `devilsden_medir_criaturas` na `run`.
- **Os mobs na tela** (o doc 21, 10.2 e 10.3): o teto global de 60 marcados; 12 piglins por jogador no miolo da metrópole; o hoglin em
  grupos até 4; o wither até 4; o ghast até 3.

## 1. Os arquivos

### 1.1 `mods/criaturas`, a BASE (o ramo `tex-base`, FEITA)

| arquivo | faz |
|---|---|
| `src/main/.../nether/aparencia/VariacaoDoNether.java` | `mistura(UUID, sal)` (o SplitMix64), `unidade`, `indice`, `chance`, `faixa`. Sem classe do cliente |
| `src/main/.../nether/aparencia/AparenciaDoPiglin.java` | o `record` do que o UUID decide (4.1), as chances, os sais, os cubos e os vértices pela conta, os traços da vitrine (`cumpre`) |
| `src/main/.../nether/aparencia/ExpressaoDoPiglin.java` | o estado (calmo, agressivo, pânico), os ângulos-alvo e a suavização pelo tempo (`Suave`) |
| `src/client/.../client/nether/RegistroDoNether.java` | `registrar()` chama `registrarPiglin()`, `registrarGhast()`, `registrarHoglin()` e `registrarWither()`, cada um delegando ao `Registro...` da criatura |
| `src/client/.../client/nether/PecasLigaveis.java` | as partes nossas: `zerar()` a cada quadro (a pose, a escala 1, o visível padrão), `ligar`, `vertices()`, `ligadas()` |
| `src/client/.../client/nether/EstadoDoDesenho.java` | a interface do último desenho de cada entidade (a textura, a variante, as partes, a expressão, os cubos, os vértices) |
| `src/client/.../client/nether/TexturasDoNether.java` | `textura(criatura, i[, sufixo])` = `devilsden_criaturas:textures/entity/nether/<criatura>/<criatura>_NN.png` |
| `src/client/.../client/nether/AparenciaForcada.java` | só para as fotos: a variante, a expressão (qualquer palavra) e a textura trocada por tipo; vazia, não faz nada |
| `src/client/.../client/nether/piglin/CamadaDoPiglin.java`, `RenderizadorDoPiglin.java`, `RegistroDoPiglin.java` | a malha 128 × 64, o renderizador (`extends PiglinRenderer implements EstadoDoDesenho`) e o registro do `PIGLIN` e do `PIGLIN_BRUTE` |
| `src/client/.../client/nether/ghast/RegistroDoGhast.java`, `hoglin/RegistroDoHoglin.java`, `wither/RegistroDoWither.java` | **VAZIOS**: cada frente preenche só o seu |
| `client/DevilsDenCriaturasClient.java` | uma linha: `RegistroDoNether.registrar()` |
| `client/MedidorDoDesenho.java` | o `ligado()` público e o `contarNether(EntityType, nanos, vértices)`: a linha `[devilsden_criaturas] o desenho do Nether ...` no log a cada 10 s |
| `textures/entity/nether/piglin/piglin_01.png` a `_12.png` | geradas pelo lab |
| `src/test/.../nether/VariacaoDoNetherTest`, `AparenciaDoPiglinTest`, `ExpressaoDoPiglinTest`, `TexturasDoPiglinTest` | 7.1 |

### 1.2 `mods/criaturas`, as 3 FRENTES (cada uma só nos próprios arquivos)

| frente | arquivos (todos novos, menos o `Registro...` que a base deixou vazio) |
|---|---|
| `tex-ghast` | `nether/aparencia/AparenciaDoGhast.java`; `client/nether/ghast/CamadaDoGhast.java`, `RenderizadorDoGhast.java` (que implementa o `EstadoDoDesenho`); o corpo do `RegistroDoGhast.registrar()`; `textures/entity/nether/ghast/ghast_NN.png` e `ghast_NN_atirando.png`; `AparenciaDoGhastTest`, `TexturasDoGhastTest` |
| `tex-hoglin` | `AparenciaDoHoglin.java`; `client/nether/hoglin/CamadaDoHoglin.java`, `RenderizadorDoHoglin.java`; o `RegistroDoHoglin`; `textures/entity/nether/hoglin/hoglin_NN.png`; `AparenciaDoHoglinTest`, `TexturasDoHoglinTest` |
| `tex-wither` | `AparenciaDoWither.java`; `client/nether/wither/CamadaDoWither.java`, `RenderizadorDoWither.java`, `CamadaDosOlhosDoWither.java`; o `RegistroDoWither`; `textures/entity/nether/wither/wither_NN.png` e `wither_olhos.png`; `AparenciaDoWitherTest`, `TexturasDoWitherTest` |

### 1.3 `lab/`

| arquivo | quem | faz |
|---|---|---|
| `lab/gera_texturas_nether.py` | base (feito) | `[--so piglin|ghast|hoglin|wither] [--conferir] [--previa] [--escala N] [--destino mod|dev]`; escreve os PNG; a prancha e o `legendas.json` em `C:\Users\pedro\.devilsden-build\previas\nether\` |
| `lab/texturas_nether/__init__.py`, `comum.py` | base (feito) | a paleta, os derivados, o ruído, a planificação (`faces`, `pegada`), a `Tela` (os rótulos para os testes), as feridas, as cicatrizes, as pústulas, os dentes, os olhos, a prancha |
| `lab/texturas_nether/piglin.py` | base (feito) | as 12 do piglin e a `UV` |
| `lab/texturas_nether/ghast.py`, `hoglin.py`, `wither.py` | base cria **vazios** (`gerar()` devolve `[]`, `UV = {}`), a frente preenche | |
| `lab/test_texturas_nether.py` | base (feito) | o comum e o piglin (3.4) |
| `lab/test_texturas_ghast.py`, `_hoglin.py`, `_wither.py` | cada frente | o mesmo molde |

### 1.4 `mods/dev` (nunca entra no pack)

| arquivo | quem | faz |
|---|---|---|
| `ComandosTexturas.java` | base (feito) | `/dd tex vitrine TIPO X Y Z YAW N [equipado] [ai] [traços...]`: N em fileiras de 6 (1,5 bloco; 2,5 entre as fileiras), de frente para o YAW, com `NoAI` (sem o `ai`) e persistentes; a variante na ordem 0..N−1 e os traços pedidos, achados sorteando UUIDs pela MESMA conta do cliente (até 1.000.000 de tentativas); o TIPO `piglin`, `bruto`, `ghast`, `hoglin`, `wither`; o `saida/tex_vitrine.json` |
| `VitrineDoPiglin.java` e `VitrineDoGhast/Hoglin/Wither.java` (**vazias**) | base; as frentes preenchem a sua | a interface `ComandosTexturas.Vitrine` (o tipo, as variantes, o `cumpre`, o `equipar`). O piglin: os pares com a besta, os ímpares com a espada de ouro, o nº 2 com a armadura de ouro inteira, o nº 5 só com o capacete, o nº 7 com a mão vazia; o wither (a frente): a espada de pedra |
| `client/ComandosTexturasCliente.java` | base (feito) | `/ddc tex estado RAIO NOME` (7.3), `/ddc tex expressao TIPO PALAVRA|livre`, `/ddc tex variante TIPO N|livre [2x]` |
| as linhas no `DevilsDenDev` e no `DevilsDenDevClient` | base (feito) | |
| `roteiros/tex-piglin.txt`, `tex-piglin-shader.txt`, `tex-comparar-escala.txt` (e `-shader`), `tex-desempenho.txt` (e `-shader`), `tex-cidade.txt` (e `-shader`) | base (feito; o `tex-cidade` roda na integração) | 7.4 e 8 |
| `roteiros/tex-ghast*.txt`, `tex-hoglin*.txt`, `tex-wither*.txt` | cada frente | 7.4 |

### 1.5 Os documentos que a BASE escreve de uma vez

- **`docs/arquitetura/21-as-criaturas.md`:** a seção **12. A retexturização dos mobs do Nether**, com a **12.1 A base** e a **12.2 O
  piglin** inteiras e, na **12.3 O ghast**, na **12.4 O hoglin** e na **12.5 O wither skeleton**, duas linhas fixas
  (`A frente do ghast escreve abaixo desta linha.` e `Fim da 12.3.`, com uma linha em branco entre elas). A frente só ACRESCENTA linhas
  entre as duas; o merge de 3 vias não conflita; o integrador tira as linhas fixas no fim.
- **`docs/arquitetura/01-ambiente.md`:** as linhas do gerador, dos módulos e dos pytest.
- **`docs/arquitetura/05-ferramentas-de-teste.md`:** o `/dd tex`, o `/ddc tex` e os roteiros `tex-*` das 4 criaturas.
- **Esta especificação, o `00-pedido.md` e a memória:** depois da base, só o integrador mexe.

## 2. Como cada renderizador troca o desenho

### 2.1 O piglin e o bruto: `RenderizadorDoPiglin extends PiglinRenderer` (FEITO)

- **O construtor:** `super(ctx, CamadaDoPiglin.LOCAL, armaduraDeDentro, armaduraDeFora, false)`; o `createModel` do jogo assa a NOSSA
  camada num `PiglinModel<Mob>`. Depois, pega as partes `dd_*` uma vez e as registra no `PecasLigaveis`.
- **`getTextureLocation(Mob)`:** a textura da variante (a forçada antes, se houver); troca o mapa do jogo, que lançaria exceção.
- **`render(...)`:** (1) a aparência pelo UUID, guardada num `WeakHashMap` por entidade; (2) o `PecasLigaveis.zerar()` e as partes deste
  indivíduo; a ombreira no braço de fora da arma pelo `getMainArm()`; as mangas pelo `visible` do `leftSleeve`/`rightSleeve`; (3) a
  expressão (`isAggressive()`, o `getArmPose()`, o `NoiteDoNether.emPanico` sobre o `dayTime` no ermo, o `walkAnimation.speed(partialTick)`,
  o `tickCount + partialTick`) põe o `xRot` da mandíbula e o `zRot` das sobrancelhas; (4) o `super.render`, cercado pelo relógio quando o
  `MedidorDoDesenho.ligado()`.

### 2.2 O ghast: `RenderizadorDoGhast extends MobRenderer<Ghast, GhastModel<Ghast>>` (a frente)

O `GhastRenderer` assa a camada do jogo fixa, então o nosso herda do `MobRenderer`: `super(ctx, new GhastModel<>(ctx.bakeLayer(
CamadaDoGhast.LOCAL)), 1.5F)`. Repete o `scale` 4,5, multiplicado por `faixa(uuid, "ghast/escala", 0.92, 1.08)` (PROPOSTA: só o desenho), e
a textura do `isCharging()` (a variante e a "atirando"). A mandíbula abre 0,7 rad no `isCharging()`.

### 2.3 O hoglin: `RenderizadorDoHoglin extends MobRenderer<Hoglin, HoglinModel<Hoglin>>` (a frente)

`super(ctx, new HoglinModel<>(ctx.bakeLayer(CamadaDoHoglin.LOCAL)), 0.7F)` e o `isShaking` do jogo. A mandíbula abre com o golpe pelo
`getAttackAnimationRemainingTicks()` (`l = 1 − |10 − 2k| / 10`). ⚑ As partes novas são filhas do `head`, do `body` ou das pernas; a
`dd_presa_quebrada_e/_d` é filha do `head` (irmã do chifre), nunca do chifre (desligar o chifre esconderia as filhas).

### 2.4 O wither skeleton: `RenderizadorDoWither extends SkeletonRenderer` (a frente)

O construtor de 4 argumentos com a `CamadaDoWither.LOCAL` e as armaduras do wither; a escala 1,2 repetida; a `CamadaDosOlhosDoWither`
desenha só a cabeça e as filhas com o `RenderType.eyes(wither_olhos.png)` no indivíduo sorteado.

### 2.5 O registro

```java
EntityModelLayerRegistry.registerModelLayer(CamadaDoPiglin.LOCAL, CamadaDoPiglin::criar);
EntityRendererRegistry.register(EntityType.PIGLIN, ctx -> new RenderizadorDoPiglin(ctx, ModelLayers.PIGLIN_INNER_ARMOR, ModelLayers.PIGLIN_OUTER_ARMOR));
EntityRendererRegistry.register(EntityType.PIGLIN_BRUTE, ctx -> new RenderizadorDoPiglin(ctx, ModelLayers.PIGLIN_BRUTE_INNER_ARMOR, ModelLayers.PIGLIN_BRUTE_OUTER_ARMOR));
```

### 2.6 A regra das malhas (vale para as 4)

As caixas exigidas mantêm as dimensões e o pivô do jogo; só o `texOffs` muda. ⚑ O `addOrReplaceChild` troca a parte INTEIRA, com as
filhas: quem parte da malha do jogo refaz a cabeça primeiro e depois põe as filhas. O piglin da base nasce do ZERO com todos os nomes
(a correção 17, em parte).

## 3. O gerador de texturas (`lab/gera_texturas_nether.py` e `lab/texturas_nether/`)

### 3.1 Como funciona

- **Arte gerada do zero:** o ruído de valor (numpy, semente fixa por textura: o sha1 de `"piglin/07"`), as formas por código e a paleta
  da 3.2. A planificação é a da caixa do jogo (`comum.faces`): a "cima" em (u+d, v), a "baixo" em (u+d+w, v) com a frente na última
  linha, a "direita" do bicho em (u, v+d), a "frente" em (u+d, v+d), a "esquerda" em (u+d+w, v+d), a "tras" em (u+2d+w, v+d).
- **Determinístico:** o `--conferir` sai com 1 se algum PNG do mod for diferente do que o gerador escreveria, ou se sobrar um PNG.
- **Os tamanhos (o declarado × a `escala`):** piglin 128 × 64 × 1; ghast 128 × 64 × 2 = 256 × 128; hoglin 128 × 128 × 1; wither 64 × 64 × 1.
  O fundo é transparente; o alfa é 0 ou 255.
- **A densidade 2×** não é ampliação: as formas finas (a cicatriz, o dente, a íris) ficam com 1 pixel da escala, mais finas e com mais
  detalhe.

### 3.2 A paleta (o nome, o hex, o RGB e a luma Rec. 709)

**A comum (as 4 criaturas):**

| nome | hex | RGB | luma | uso |
|---|---|---|---|---|
| Preto-fuligem | `#1A1414` | (26, 20, 20) | 21 | o fundo dos buracos, a órbita vazia, o fundo da boca |
| Vermelho-sangue-seco | `#4E0E0E` | (78, 14, 14) | 28 | a crosta, o sangue escorrido |
| Vermelho-ferida | `#8E1B1B` | (142, 27, 27) | 51 | o miolo da ferida aberta |
| Carne-viva | `#B04A4F` | (176, 74, 79) | 96 | a carne exposta, a borda da ferida |
| Gengiva-escura | `#5E1A26` | (94, 26, 38) | 41 | a gengiva, o céu da boca |
| Dente-amarelado | `#CDBB8A` | (205, 187, 138) | 187 | os dentes e as presas |
| Dente-podre | `#6F5E33` | (111, 94, 51) | 95 | o dente podre, a raiz da presa |
| Branco-osso | `#D9D0B9` | (217, 208, 185) | 208 | o osso exposto, a ponta partida |
| Cinza-de-cinza | `#6E6A66` | (110, 106, 102) | 107 | a cicatriz velha, a cinza |
| Pus-sujo | `#9C8A3A` | (156, 138, 58) | 136 | as pústulas (no máximo 2% da textura) |
| Brasa-fraca | `#7A2A12` | (122, 42, 18) | 57 | o fundo dos olhos de brasa do wither |
| Brasa | `#E2571E` | (226, 87, 30) | 112 | o miolo dos olhos de brasa (só no `wither_olhos.png`) |

**O piglin, as peles:** Rosa-cadáver `#A8706C` (168, 112, 108; luma 124); Pardo-sujo `#86624E` (134, 98, 78; 104); Cinza-rosado `#8C7A77`
(140, 122, 119; 126); Vermelho-queimado `#7A3B31` (122, 59, 49; 72). **As roupas:** Couro-podre `#3E2A1C` (62, 42, 28; 45);
Pano-cinza-sujo `#55504A` (85, 80, 74; 81); Ferrugem `#6B3A1F` (107, 58, 31; 67); Ouro-sujo `#8A7330` (138, 115, 48; 115).

**O ghast, as 6 famílias:** Preto-carvão `#1E1A1A` (30, 26, 26; 27); **Roxo-hematoma `#4F2840` (79, 40, 64; 48)** (clareado pela correção
3: as famílias distam ≥ 15 de luma); Vermelho-escuro `#7A1A1A` (122, 26, 26; 46 — a frente ajusta para distar ≥ 15 do roxo);
Carne-viva-pálida `#A4464C` (164, 70, 76; 90); Cinza-de-cinza `#77726C` (119, 114, 108; 115); Branco-osso-sujo `#D6CDB5`
(214, 205, 181; 205).

**O hoglin, as pelagens:** Preto-sarna `#2B2321` (43, 35, 33; 37); Pardo-cinza `#5C4B41` (92, 75, 65; 78); Ferrugem-pelo `#6E3B25`
(110, 59, 37; 68); Cinza-pálido `#8B827A` (139, 130, 122; 131). **O couro:** Couro-doente `#9A6A62` (154, 106, 98; 116).

**O wither, os ossos:** Osso-carvão `#2A2725` (42, 39, 37; 40); Osso-fuligem `#3B3631` (59, 54, 49; 55); Osso-queimado `#4D3F36`
(77, 63, 54; 65); Cinza-cinza `#5D5954` (93, 89, 84; 90).

**Os tons derivados** (a correção 4): o RGB × um fator, canal a canal, até 255. A pele manchada usa a base, a escura (× 0,88) e a clara
(× 1,08) sem mistura; a sombra × 0,75, o realce × 1,15; a cicatriz tira de 26 a 39 de luma. Cada derivado vai ao `legendas.json` com o
nome ("Rosa-cadáver (escura, x0,88)"), o hex e o RGB. O grão fino desloca os 3 canais juntos em no máximo ±10 (a regra: ±12); o pytest
aceita um pixel opaco a até 24 por canal de uma cor da paleta ou de um derivado registrado.

### 3.3 As regras de forma

- **As feridas:** 3 anéis (o miolo, a borda Carne-viva, e em metade o escorrido de Vermelho-sangue-seco PARA BAIXO, até 6 texels); de 2 a
  7 texels; em QUALQUER face. O miolo é sorteado entre as cores que ficam a ≥ 36 de luma da pele (a régua é 30): no Vermelho-queimado
  (luma 72) só o Vermelho-sangue-seco (28) e o Preto-fuligem (21); nas peles claras também o Vermelho-ferida (51).
- **As cicatrizes:** 1 pixel, de 3 a 9 texels, retas ou quebradas, de 26 a 39 de luma abaixo da pele.
- **Os dentes:** a fileira recortada pelo alfa; a gengiva numa linha; os dentes de 1 a 2 texels de largura, pontudos; a falha de 10 a 25%
  e o podre de 0 a 30%.
- **Os olhos:** a íris pequena num branco sujo (Dente-amarelado), o injetado (Vermelho-ferida), a órbita vazia (Preto-fuligem com a borda
  Carne-viva), o inchado e fechado (Carne-viva), sorteados por olho (os dois podem diferir).

### 3.4 Os testes do gerador (pytest)

1. O determinismo e o `--conferir`. 2. Os tamanhos e o alfa 0/255. 3. As cores (a paleta e os derivados registrados, cujo nome começa
pelo nome de uma cor da paleta). 4. **O contraste pela luma:** o miolo de toda ferida a ≥ 30 (para cima ou para baixo) da média da pele
num anel de 3 texels na mesma face; o dente são ≥ 70 acima da gengiva, o podre ≥ 40; o ghast: a borda do buraco a ≥ 40 do corpo e o
fundo a ≥ 40 da borda; as famílias do ghast a ≥ 15. 5. **A variedade:** nenhum par com mais de 85% dos pixels iguais; a mesma posição de
ferida (a janela 3 × 3) em no máximo metade das texturas. 6. **A UV bate com o Java** (as linhas `.texOffs(U, V).addBox(x, y, z, W, H, D`
do `Camada<Criatura>.java` contra a `UV`) e nenhuma área se sobrepõe, fora as compartilhadas declaradas. 7. **Nada da Mojang:** durante
o `gerar()`, abrir um `.png`, um `.jar` ou um `.zip` falha.

## 4. Como cada criatura fica

As coordenadas são as do modelo (1 = 1/16 de bloco; o −y é para cima; o −z é a frente). Os desenhos do ghast, do hoglin e do wither são
PROPOSTA (±1 nas medidas para caber; o desvio vai para a 12.x do doc 21).

### 4.1 O piglin (a BASE, FEITO): 128 × 64, 12 texturas

**As texturas: 12 = 4 peles × 3 roupas** (a variante i: a pele i ÷ 3, a roupa i mod 3). Em cada uma, as feridas (2 a 5 na cabeça, 3 a 8
no corpo, nos braços e nas pernas), as cicatrizes (1 a 4), as pústulas e os olhos vêm da semente. A boca: a linha de baixo do rosto e a
frente da face de baixo da cabeça em Preto-fuligem e Gengiva-escura (aparecem quando a mandíbula abre); a mandíbula por dentro com a
gengiva e a língua de Carne-viva. O focinho com as narinas Preto-fuligem e, em 1 de cada 3, a narina rasgada. O brinco de Ouro-sujo numa
orelha em metade.

- **R1, os trapos:** o Pano-cinza-sujo com 4 a 7 buracos (o alfa mostra a pele e as feridas), a barra desfiada, as mangas cortadas
  entre o cotovelo e o pulso, as calças cortadas abaixo do joelho.
- **R2, o couro e as tiras:** o colete de Couro-podre aberto na frente, 2 tiras em X (o couro × 0,6) e a fivela de Ouro-sujo; as mangas
  cortadas no cotovelo.
- **R3, a cota velha:** as faixas de Ferrugem e de Couro-podre com os rebites (a Ferrugem × 1,15 e × 0,75), o anel de Ouro-sujo num braço,
  as joelheiras de Ferrugem.

**As partes, a UV e a chance pelo UUID** (o que o Java e o pytest conferem):

| parte (o pai) | caixa (x, y, z; w × h × d) | `texOffs` | ligada | vértices |
|---|---|---|---|---|
| `head` (a raiz) | −5, −8, −4; 10 × 8 × 8 | (0, 0) | sempre | 24 |
| `dd_focinho` (head) | −2, −4, −5; 4 × 3 × 1 | (36, 0) | sempre | 24 |
| `dd_dentes_sup` (head) | −3, −1,5, −5,15; o plano 6 × 3 | (60, 0) | sempre (o recorte) | 4 |
| `dd_mandibula` (head; pivô 0, −1, −2) | −3,5, 0, −3; 7 × 2 × 3 | (36, 4) | sempre; o repouso de 0,05 a 0,20 rad; **torta** (o `zRot` ±0,12) em **25%** | 24 |
| `dd_dentes_inf` (mandíbula) | −3, −1,5, −3,3; o plano 6 × 3 | (60, 3) | sempre | 4 |
| `dd_presa_e` / `_d` (mandíbula; ±3, 0, −2,6) | −0,5, −3, −0,5; 1 × 3 × 1 | (72, 0) / (76, 0) | **as duas 55%; uma quebrada 30%** (vira o `dd_toco_e`/`_d` 1 × 1 × 1, (80, 0)/(84, 0); o lado pelo sal `presa_lado`); **nenhuma 15%** | 24 cada |
| `dd_sobrancelha_e` / `_d` (head; pivô ±1, −5,5, −4, na ponta de dentro) | 4 × 1 × 1 | (88, 0) / (98, 0) | sempre; a base de −0,15 a +0,25 rad, cada lado à parte | 24 cada |
| `dd_tumor_e` / `_d` (head; ±5, −5, 0, mais o deslocamento do indivíduo: y ±1,5, z ±2) | 2 × 3 × 3 | (108, 0) (a mesma área) | **25%**, o lado 50/50 | 24 |
| `left_ear` / `right_ear` (head; os pivôs do jogo, vazios) | — | — | — | 0 |
| ↳ `dd_orelha_inteira_e` / `_d` | 1 × 5 × 4 | (88, 16) / (98, 16) | quando não está rasgada | 24 |
| ↳ `dd_orelha_rasgada_e` / `_d` | 1 × 3 × 4, a ponta recortada | (108, 16) / (118, 16) | **rasgada: 30% cada lado** | 24 |
| `hat` (vazio) | — | — | — | 0 |
| `body` › `dd_estaca` (±2,5, 1,5, 0; rot. 0,6/±0,3) | 1 × 1 × 7 | (88, 32) | **15%**, o lado 50/50 | 24 |
| `body` › `dd_tanga` | −3, 10, −2,45; o plano 6 × 6 | (36, 9) | **40%** | 4 |
| `body`, `jacket` (+0,25) | 8 × 12 × 4 | (0, 16), (0, 32) | sempre | 48 |
| `right_arm` › `dd_ombreira_d`; `left_arm` › `dd_ombreira_e` | 5 × 2 × 5 | (88, 25) (a mesma área) | **30%**, no braço de fora da arma (`getMainArm()`) | 24 |
| os braços, as pernas | 4 × 12 × 4 | (24, 16)/(40, 16); (56, 16)/(72, 16) | sempre | 96 |
| as mangas; as calças (+0,25) | 4 × 12 × 4 | (24, 32)/(40, 32); (56, 32)/(72, 32) | as calças sempre; **as mangas 70%** | 48 + 48 |
| `ear`, `cloak` (vazias) | — | — | — | 0 |

**As presas do jogo saem:** as nossas ficam na mandíbula e mexem com ela.

**A conta** (a correção 1, medida no `AparenciaDoPiglinTest` em 100.000 UUIDs): o piglin do jogo desenha 16 cubos = **384 vértices**. O
nosso: o mínimo, 15 cubos e 2 planos = **368**; o máximo, 22 cubos e 3 planos = **540 (+41%)**. **O teto: 540 vértices por piglin.**

**As expressões (`ExpressaoDoPiglin`):**

| estado | quando | a mandíbula (`xRot`) | as sobrancelhas (o `zRot` a mais, para dentro +) |
|---|---|---|---|
| calmo | o padrão (e a dança, e o admirar) | o repouso do indivíduo + 0,03 · sen(t · 0,08) | a base do indivíduo |
| agressivo | `isAggressive()` ou a pose `ATTACKING_WITH_MELEE_WEAPON`/`CROSSBOW_HOLD`/`CROSSBOW_CHARGE` | 0,45 + 0,05 · sen(t · 0,9) | +0,30 (franzidas) |
| pânico | `NoiteDoNether.emPanico(uuid.hashCode(), dayTime)` no ermo (a rampa de 0 a 299 na entrada, a saída até 23.999) | 0,35 parado, 0,45 correndo (`walkAnimation.speed ≥ 0,45`, PROPOSTA) | −0,35 (levantadas) |

O agressivo vence o pânico. A troca se suaviza pelo tempo (τ = 2 tiques). Os limites: a mandíbula de 0 a 0,55; a sobrancelha ±0,65.

**A variedade que o UUID dá:** 12 texturas × 3 estados das presas × 2 lados da quebrada × 4 orelhas × 3 do tumor × 2⁴ (a estaca, a ombreira,
a tanga, as mangas) — medido: ≥ 4.000 combinações distintas em 100.000, a mais comum ≤ 1% —, mais os ângulos contínuos.

### 4.2 O ghast (a frente `tex-ghast`): 128 × 64 declarado, PNG de 256 × 128, 12 + 12 texturas

- **As texturas: 6 famílias × 2 padrões de buracos = 12**, cada uma com a sua "atirando". **Os buracos:** 6 a 14 por textura em TODAS as
  faces, de 2 a 6 texels declarados; o fundo Preto-fuligem, a borda Carne-viva ou Vermelho-ferida; em alguns, 1 a 3 dentes na borda.
  **Os olhos:** as pálpebras pesadas e as lágrimas de Vermelho-sangue-seco; no "atirando", escancarados. **A boca:** a fenda larga.
- **As partes** (a mandíbula, os dentes, os tumores e os ossos são filhos do `body`; os tentáculos são da raiz):

| parte | caixa | `texOffs` | ligada | vértices |
|---|---|---|---|---|
| `body` | −8, −8, −8; 16 × 16 × 16 | (0, 0) | sempre | 24 |
| `tentacle0..8` | 2 × j × 2 (os j do jogo) | (0, 32) + 8k | sempre | 24 cada |
| ↳ `dd_ponta_rasgada` (filha do tentáculo, no y = j − 3; o tentáculo continua do tamanho do jogo, sem `yScale`) | 2 × 3 × 2, torta | (72, 48) | **25% cada** | 24 |
| `dd_mandibula` (pivô na borda de baixo da frente) | −6, 6, −9; 12 × 3 × 6 | (72, 32) | sempre; aberta 0,7 rad no `isCharging()` | 24 |
| `dd_dentes_sup`, `dd_dentes_inf` | os planos 12 × 3 | (64, 0), (64, 3) | sempre | 4 + 4 |
| `dd_tumor_1..3` (um tamanho só, 5 × 5 × 3; o de cada indivíduo pela escala da parte, de 0,6 a 1,0) | 5 × 5 × 3 | (64, 6), (80, 6), (96, 6) | **0 a 3** (25/35/25/15%) | 24 cada |
| `dd_osso_1..2` | 1 × 1 × 4 | (64, 16), (74, 16) | **0 a 2** (50/35/15%) | 24 cada |

### 4.3 O hoglin (a frente `tex-hoglin`): 128 × 128, 8 texturas

- **As texturas: 4 pelagens × 2 padrões de ferida:** a carne exposta (Carne-viva com as costelas em Branco-osso; na pelagem escura,
  a régua dos dois sentidos da correção 3), as cicatrizes de Couro-doente e de garra, o focinho, o olho leitoso em metade, a crina
  recortada.

| parte (o pai) | caixa | `texOffs` | ligada | vértices |
|---|---|---|---|---|
| `body` › `mane` | 16 × 14 × 26; o plano 0 × 10 × 19 | (0, 0); (66, 40) | sempre | 48 |
| `head` › `right_ear`/`left_ear` | 14 × 6 × 19; 6 × 1 × 4 | (0, 40); (84, 0)/(84, 5) | sempre | 72 |
| `right_horn`/`left_horn` | 2 × 11 × 2 | (104, 0)/(112, 0) | **inteira 70% cada**; senão a `dd_presa_quebrada_e/_d` (filha do `head`) 2 × 4 × 2, (108, 85)/(116, 85) | 24 cada |
| `dd_mandibula` (head) | −6, 3, −18; 12 × 3 × 14 | (0, 85) | sempre; abre com o golpe | 24 |
| `dd_dentes_e`/`_d` | os planos 0 × 2 × 12 (`EAST`/`WEST`) | (52, 85)/(76, 85) | sempre | 4 + 4 |
| `dd_presa_baixa_e`/`_d` | 1 × 6 × 1 | (100, 85)/(104, 85) | **35%** (o par) | 48 |
| `dd_costela_e_1..3` / `_d_1..3` (body; o flanco sorteado) | 1 × 8 × 1 | (88, 100)… | **0 a 3** (0: 40%) | 24 cada |
| `dd_espinho_1..3` | 1 × 3 × 1 | (100, 100)… | **0 a 3** (0: 45%) | 24 cada |
| `dd_tumor` | 4 × 4 × 3 | **(40, 110)** | **20%** | 24 |
| as 4 pernas | 6 × 14 × 6; 5 × 11 × 5 | (0, 65), (24, 65), **(0, 110)**, **(20, 110)** | sempre | 96 |

- **A conta:** o do jogo, 11 cubos = 264; o nosso, de 296 a **512**.

### 4.4 O wither skeleton (a frente `tex-wither`): 64 × 64, 8 texturas e a dos olhos

- **As texturas: 4 ossos × 2 padrões de rachadura:** o crânio rachado (o Preto-fuligem por dentro, a borda Branco-osso), o pedaço que
  falta em metade, as costelas partidas recortadas, as fraturas, os trapos de Couro-podre em metade.

| parte (o pai) | caixa | `texOffs` | ligada | vértices |
|---|---|---|---|---|
| `head`, `body`, as pernas | 8³; 8 × 12 × 4; 2 × 12 × 2 | (0, 0); (0, 16); (40, 16)/(48, 16) | sempre | 96 |
| `hat` (+0,5) | 8³ | (32, 0) | **o capuz de trapos: 35%** | 24 |
| `right_arm`/`left_arm` (vazios) › `dd_braco_inteiro` | 2 × 12 × 2 | (24, 16)/(32, 16) | o braço DA ARMA sempre; o outro quando não está partido | 24 |
| › `dd_braco_partido_sup` + `_inf` + `dd_lasca` | 2 × 6 × 2 + 2 × 6 × 2 + 1 × 2 × 1 | (0, 40)… | **o braço SEM a arma partido: 30%** (nunca o da arma) | 72 |
| `dd_mandibula` (head) | −3, −1, −4,5; 6 × 2 × 4 | (0, 32) | sempre; torta pelo UUID; abre 0,4 com o `isAggressive()` | 24 |
| `dd_dentes_sup`, `dd_dentes_inf` | os planos 6 × 2 | (20, 32), (20, 34) | sempre | 8 |
| `dd_costela_quebrada_1..2` | 1 × 1 × 3 | (32, 32), (40, 32) | **0 a 2** (0: 40%) | 24 cada |
| `dd_lasca_do_femur` | 1 × 3 × 1 | (48, 32) | **25%** | 24 |

- **Os olhos de brasa** (`CamadaDosOlhosDoWither`): **em 1 de cada 3**; a cabeça, a mandíbula e os dentes = **56 vértices** numa passada a
  mais. **A conta:** o do jogo, 168; o nosso, de **176 a 320**, mais os olhos.

## 5. A variação: o que o `VariacaoDoNether` garante

- **A conta:** `mistura(uuid, sal)` = o finalizador do SplitMix64 sobre `msb ^ rotl(lsb, 29) ^ (sal.hashCode() × φ64)`, mais uma rodada
  (o finalizador de novo, somado φ64). `indice` = `floorMod(mistura, n)`; `chance` = `(mistura >>> 11) × 2⁻⁵³ < p`; `faixa` = `min + (max −
  min) × o mesmo [0, 1)`.
- **Os sais** são fixos e únicos por criatura e traço (`"piglin/textura"`, `"piglin/presas"`...): o teste falha se repetirem (o nome e o
  `hashCode`).
- **Estável:** os valores de 5 UUIDs fixos estão gravados no `VariacaoDoNetherTest`. Mudar a conta muda a cara dos mobs de todos os saves.
- **A mesma no servidor:** o `/dd tex vitrine` usa a mesma `Aparencia...` para achar os UUIDs.

## 6. A divisão do trabalho

| passo | onde | o que | o fim |
|---|---|---|---|
| 1. **A BASE** (feita) | `tex-base` | 1.1, 1.3 (o comum, o piglin e os vazios), 1.4, 1.5 | o build inteiro verde (a vaga1); os pytest; o `tex-piglin` e o `-shader`; a prancha 1× contra 2×; o commit. **O sinal para as frentes** |
| 2. **AS 3 FRENTES**, em paralelo | `tex-ghast`, `tex-hoglin`, `tex-wither`, a partir do commit da base | só os próprios arquivos (1.2, 1.3, 1.4) e a própria 12.x do doc 21 | o `:criaturas:test` e o pytest na vaga leve; as fotos (a vaga, UMA frente por vez); o commit |
| 3. **A INTEGRAÇÃO** | `tex` | o merge; tirar as linhas fixas | o build inteiro e os 262 GameTests no trem; o `tex-cidade` e o `-shader`; o `tex-desempenho` contra o main; as pranchas; este documento e o `00-pedido.md` |
| 4. **O dono** | — | as fotos e as perguntas da seção 13 | só com a aprovação: o merge no main e a 0.2.8 |

As regras para todos: **uma vaga de build por vez** (`vaga_de_build.sh`; `vaga_leve.sh` para os testes de um módulo;
[[vaga-um-build-por-vez]]). O jogo de teste é sempre o do `runClient` na pasta de build do worktree; **nunca a instância da CurseForge
do dono, nunca os mundos dele** ([[instancia-do-jogo-separada]], [[duas-instancias-do-minecraft]]). Nunca encerrar um java que não cite a
própria pasta, nem o app da CurseForge, nem o PJeOffice. Sem computer use. Com o dono jogando, as fotos podem rodar, a medida de
desempenho não. Git local, sem push; os commits terminam com `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`, sem
`docs/.obsidian`, `logs/` nem `docs/video`. As frentes não mexem na memória nem no `00-pedido.md`.

## 7. As provas

### 7.1 Os testes de unidade (JUnit, sem o jogo)

| teste | confere |
|---|---|
| `VariacaoDoNetherTest` (base) | a mesma resposta em 1.000 chamadas; os 5 UUIDs gravados; em 100.000 UUIDs (`new Random(20261203)`), cada índice de n ∈ {8, 12} a 1/n ± 0,5 ponto; a `chance(0,3)` a 30% ± 0,5; a correlação entre 2 sais < 0,02; os sais sem repetição |
| `AparenciaDoPiglinTest` (base) | em 100.000: cada textura a 1/12 ± 1,5 ponto; cada chance a ± 1,5 ponto da tabela; nenhum traço ligado/desligado fora de 10% a 90%; ≥ 4.000 combinações; a mais comum ≤ 1%; o rosto (a textura e os ângulos) mais comum ≤ 1%; os vértices de 368 a 540; os traços `maximo` e `minimo` |
| `ExpressaoDoPiglinTest` (base) | o pânico igual ao `NoiteDoNether.emPanico` para 3 hashes (a rampa 0, 150 e 299), no começo, na saída, no dia seguinte, no relógio negativo e fora do ermo; a agressão vence o pânico; os ângulos dentro dos limites; a suavização a 95% em 6 tiques com 10, 60 e 240 FPS |
| `TexturasDoPiglinTest` (base) e os das frentes | as 12 existem no recurso, 128 × 64, o alfa só 0 ou 255; nenhuma sobra na pasta |
| `AparenciaDoGhastTest`, `...HoglinTest`, `...WitherTest` (frentes) | o mesmo molde; o wither: o braço partido nunca é o da arma |

**Sem GameTest novo:** tudo é desenho no cliente; os 262 de hoje têm de seguir verdes no trem.

### 7.2 O pytest

`lab/test_texturas_nether.py` (12 testes, o comum e o piglin) e um por frente.

### 7.3 A prova no cliente: `/ddc tex estado RAIO NOME`

Grava `saida/NOME/tex.json`: para cada piglin, bruto, ghast, hoglin e wither a até RAIO da câmera, o tipo, o UUID, a **classe do
renderizador** (o `EntityRenderDispatcher.getRenderer`), a textura, a variante, as partes ligadas, a expressão, os cubos e os vértices
**pela conta** (quem MEDE o custo é o `MedidorDoDesenho`), o item na mão, a armadura e o `agressivo`. O resumo por tipo: quantos usam o
renderizador nosso (a régua: 100%), as variantes vistas, a média e o máximo dos vértices (o teto do piglin: 540) e as texturas fora dos
nossos (a régua: 0).

### 7.4 Os roteiros de fotos (a semente 20261003, as criaturas da noite desligadas, o diretor do Nether pausado, o tempo limpo)

O molde é o `topo-nether-e3-lampiao(-shader)`: um mundo novo e a laje em y 199. A cópia `-shader` roda com `-Pdevilsden.render=iris` e
`comando ddc graficos degrau alto` (sem o degrau, o Iris sai desligado). As fotos com o shader são `texs_*`. As pranchas vão para esta
pasta (`tex-<criatura>-*.jpg`), com a legenda: a variante, as cores pelo NOME e pelo NÚMERO, as partes e o item.

| roteiro | as cenas | passa se |
|---|---|---|
| `tex-piglin` e `-shader` (base) | a vitrine das 12 (2 fileiras de 6), a do máximo e a do mínimo; ao meio-dia e à meia-noite (com lanternas); de frente, de 3/4, de lado e de costas; de perto o rosto dos nº 0, 1 e 3 com o calmo, o agressivo e o pânico forçados; a armadura (nº 2), o capacete (nº 5), a besta e a espada; 4 piglins e 1 bruto com a IA atacando 1 wither skeleton sem IA; o `/ddc tex estado` | 100% com o renderizador nosso; 0 texturas do jogo; os vértices ≤ 540; a armadura, o capacete e o item no lugar; nenhum "Missing texture" no log |
| `tex-comparar-escala` e `-shader` (base) | o mesmo piglin com a textura 1× e com a 2× (do mod dev), de perto e a 6 blocos | a prancha vai ao dono (13.1) |
| `tex-ghast` e `-shader` (frente) | as 12 no ar em fila; de dia e de noite; de perto a boca fechada e o "atirando" (`ddc tex expressao ghast atirando`); 1 livre de longe | 12 de 12; a escala dentro de ±8%; o "atirando" troca a textura e abre a boca |
| `tex-hoglin` e `-shader` (frente) | as 8 em fila; de perto a cabeça de 3; 2 hoglins livres e o jogador em **sobrevivência** (resistência e regeneração) a 4 blocos: o golpe com a mandíbula | 8 de 8; a mandíbula abre no golpe |
| `tex-wither` e `-shader` (frente) | as 8 com a espada de pedra; um canhoto (`LeftHanded:1`); os olhos de brasa à meia-noite sem luz, a 8 e a 16 blocos; de dia | 8 de 8; o braço da arma sempre inteiro; os olhos só nos sorteados |
| `tex-cidade` e `-shader` (integração) | a metrópole, o diretor LIGADO, a distância 16; de 11.950 a 12.900 as fotos da rua na hora do pânico | ≥ 10 piglins com o renderizador nosso; ≥ 1 rosto de pânico legível |

⚑ O mundo do roteiro tem de ser um mundo NOVO do Devils Den (o `piglin_safe`): no mundo antigo o piglin vira zumbi e cai no renderizador
do jogo. A vitrine ainda marca o `IsImmuneToZombification`.

### 7.5 Antes de dar por terminado

- **Cada frente:** o `:criaturas:test` e o seu pytest na vaga leve; o `python lab/gera_texturas_nether.py --so <x> --conferir`; o roteiro
  com e sem o shader; a própria 12.x; o commit.
- **A integração:** o `gradlew.bat build` inteiro (a vaga1); os 262 GameTests no trem; o `tex-cidade` e o `tex-desempenho`;
  `python lab/t_docs.py`; as pranchas.

## 8. O desempenho

**A conta antes da medida:** a ~40 a 55 ns por vértice montado na CPU (o doc 21, 2.11, medido SEM o Sodium), o piglin do jogo custa ~15 a
21 µs e o nosso no máximo (540) ~22 a 30 µs; 60 piglins no máximo: +0,4 a +0,8 ms por quadro. A textura: 12 × 32 KB no piglin, ~4 MB de
RGBA nas 4 criaturas.

**O roteiro `tex-desempenho` e o `-shader`** usam só o `summon` (o main `eb89fa61` tem): a laje em y 200, a câmera parada, a distância 12,
o `dd nether pausar on`; a grade de piglins de 4 a 22 blocos à frente (metade de besta, metade de espada, 1 em 4 com o capacete); as
medidas com **0, 12, 24, 48 e 60** piglins e a "cidade cheia" (48 piglins, 3 ghasts, 4 hoglins e 4 withers = 59), cada uma com o
`medir_fps 30` e o `MedidorDoDesenho` ligado (o arquivo `devilsden_medir_criaturas`; o `options.txt` com `enableVsync:false` e
`maxFps:260`). O mesmo roteiro roda no worktree do main e no do ramo, com o `maquina_sozinha.sh`; se a máquina não sossegar, a medida sai
marcada como **INDICATIVA** (a lição da 2.12 do doc 21).

**A régua (PROPOSTA; a correção 14):** vale nas rodadas com o pacote (`-Pdevilsden.render=sodium` e `=iris`); a rodada sem o Sodium é só
referência. Com 60 piglins: **a mediana do quadro ≤ a do main + 1,0 ms e o p99 ≤ a do main + 2,0 ms**; o desenho do Nether no medidor
≤ 2,5 ms por quadro; o máximo do `/ddc tex estado` ≤ 540 vértices. Se não passar, é a trava de coerência: os números vão ao dono. O
primeiro corte proposto: desligar o tumor e a estaca a mais de 24 blocos.

**O que a base mediu** (o ramo `tex-base`, só o piglin, 03/12/2026, a máquina sozinha; a tabela inteira na 12.1 do doc 21,
[[../../../arquitetura/21-as-criaturas]]): com 60 piglins, o nosso contra o main `eb89fa61` custa +0,25 ms na mediana e +0,26 ms no p99
com o Sodium (1,95 → 2,20 ms; 3,31 → 3,57 ms) e nada fora do ruído com o Iris (8,50 → 8,41; 15,55 → 15,43): **a régua passa**. O
medidor do Nether: 1,04 a 1,25 ms por quadro com o Sodium; **3,4 a 4,1 ms com o Iris** (a passada da sombra desenha cada piglin 2 vezes):
passa da régua dos 2,5 ms, que não contava a sombra; a decisão fica com o dono.

## 9. Os riscos conhecidos

- **O braço partido e o item** (o wither): o lado da arma vem do `getMainArm()` no quadro; o canhoto muda o lado junto.
- **A camada de outro mod:** nenhum mod do pack mexe no desenho de entidade hoje (Sodium 0.5.13, Iris 1.7.6, Sound Physics, YOSBR). Um
  mod futuro que registre o mesmo tipo (EMF, ETF...) disputa o `put`.
- **O Iris e o recorte:** a sombra do shader usa a mesma geometria; o plano de 1 face pode sumir na sombra vista de trás.
- **O piglin agressivo de noite** mostra a raiva, não o medo (a agressão vence).
- **A cara muda nos saves de antes:** o desenho é do cliente; nada no save muda.

## 10. Os documentos e o fim

- `21-as-criaturas.md`: a seção 12 (1.5), a linha no "Vizinhos". `05-ferramentas-de-teste.md`: o `/dd tex`, o `/ddc tex` e os roteiros.
  `01-ambiente.md`: o gerador, os módulos e os pytest. `24-os-graficos.md`: uma linha (os mobs do Nether com o Iris), na integração.
- A lição em `docs/aprendizados/` (na integração): "para trocar o desenho de um mob do jogo, assar a nossa `LayerDefinition` com os nomes
  que o modelo do jogo exige, e pôr as partes novas como filhas; o `addOrReplaceChild` apaga as filhas".
- O integrador: este quadro (a situação, os desvios medidos) e a seção do `00-pedido.md`. A memória: as respostas do dono, quando vierem.
- `python lab/t_docs.py` tem de passar.

## 11. A ordem dentro da base (feita em 03/12/2026)

1. A `VariacaoDoNether` e o teste. 2. O `comum.py`, o `piglin.py`, o pytest e a prancha. 3. A camada, o renderizador, o `RegistroDoNether`
e os registros vazios; a aparência, a expressão e os testes. 4. O `mods/dev` e os roteiros; o build inteiro. 5. O `tex-piglin`, o
`-shader` e o `tex-comparar-escala`; o `/ddc tex estado`; as pranchas. 6. A 12.1 e a 12.2 do doc 21, as linhas fixas, o 01 e o 05; o
commit no `tex-base`.

## 12. O que fica fora desta frente

Os sons (o dono gera no ElevenLabs); o `ZOMBIFIED_PIGLIN` e o `ZOGLIN` (13.2); a cabeça do piglin como bloco e item; os ovos de nascer; a
armadura de ouro (a do jogo); a animação de morte; os piglins em bando; as gárgulas, as estátuas de anjo e os demônios; as criaturas
próprias; as 3 propostas do medo (o carvão, a luz que gasta, as criaturas que apagam a luz), que vêm depois.

## 13. As perguntas ao dono

1. **O tamanho do pixel:** o piglin, o hoglin e o wither no pixel do jogo (1×), e o ghast, 4,5 vezes maior, no dobro (2×). A prancha
   `tex-piglin-comparar-escala.jpg` mostra o piglin em 1× e em 2×. Qual o senhor prefere para cada um?
2. **O piglin zumbi e o zoglin:** não aparecem na dimensão do Devils Den. Ficam com o desenho do jogo, ou ganham a versão nossa?
3. **O piglin bruto:** usa as 12 caras do piglin. Quer uma aparência própria (maior, mais armado)?
4. **As expressões:** o calmo, o agressivo e o pânico (de noite, a mesma hora em que ele foge). Quer mais alguma (a dor, a fome)?
5. **Os olhos que brilham no escuro:** o wither tem em 1 de cada 3. Quer o mesmo no piglin ou no hoglin?
6. **As proporções:** as presas (55% as duas, 30% uma quebrada, 15% nenhuma), a orelha rasgada (30% de cada lado), o tumor (25%), a
   estaca (15%), a ombreira (30%), a tanga (40%), sem as mangas (30%). Mais ou menos de algum?
7. **O ghast:** as 6 cores do corpo (Preto-carvão `#1E1A1A` (30, 26, 26), Roxo-hematoma `#4F2840` (79, 40, 64), Vermelho-escuro `#7A1A1A`
   (122, 26, 26), Carne-viva-pálida `#A4464C` (164, 70, 76), Cinza-de-cinza `#77726C` (119, 114, 108), Branco-osso-sujo `#D6CDB5`
   (214, 205, 181)). Mais pretos e vermelhos?
8. **O tamanho do ghast** varia ±8% (só o desenho). Mantém?
9. **O desempenho:** a régua "60 piglins na tela, no máximo +1 ms no quadro do meio e +2 ms no p99, com e sem o shader" e o corte (o
   tumor e a estaca de longe). Concorda?
10. **As roupas:** os trapos cinza, o couro com tiras e a cota de ferrugem, com o Ouro-sujo `#8A7330` (138, 115, 48) como lembrança do
    piglin do jogo. Tira o ouro de vez ou muda alguma roupa?
