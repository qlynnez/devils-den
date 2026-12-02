---
title: Topo do Nether, etapa 1 — a especificação (o céu, o ciclo 50/50, sem sol nem lua, a bedrock)
atualizado: 02/12/2026
cobre: a especificação da etapa 1 e, desde a implementação (02/12/2026, o ramo topo-e1), a situação medida no jogo; a especificação da etapa 1 da mudança de rota, escrita pelo workflow wf_928c23e7-5ad (3 leitores, 1 desenhista, 2 críticos) e as decisões do agente sobre as críticas; o pedido é o 00-pedido.md
---

> **As decisões de 02/12/2026 (o agente, sobre o desenho e as críticas; o dono pode mudar qualquer uma):**
> 1. **O 50/50 vale pela claridade da tela** (a curva da seção 3, A = 0,0239637). A medida de hoje é 52% de dia, não 3/4: anotada
>    para o dono (a regra "o número medido vale").
> 2. **A noite:** o céu vai a um vermelho muito escuro, com o piso de 6% (seção 2.4).
> 3. **Só os mundos novos** ganham o tipo `devilsden_terra:ermo` (o ciclo, as misturas, sem os astros). Com o shader, o céu do Nether
>    vale em todo overworld (o shader não sabe o tipo): os mundos de antes, com o shader, também ficam vermelhos. Aceito e anotado.
>    ⚑ **Corrigido na revisão de 02/12/2026 (medido): a PALETA vale em todo mundo, também nos de antes, sem o shader.** As cores
>    moram nos JSON dos biomas, que o jogo relê do datapack do mod a cada carga (o `level.dat` guarda os biomas só pelo nome); só o
>    tipo fica no save. Num mundo do tipo `minecraft:overworld` (o roteiro `topo-nether-e1-antigo`) o céu do ermo ao meio-dia é
>    140; 74; 63, mas com as misturas do jogo: preto à meia-noite (0; 0; 0), a neblina da noite azulada (6,40; 3,38; 4,30: R/B 1,49),
>    a manhã cinza às 23.000 (a neblina 83; 64; 60), as estrelas a 0,5, o brilho do nascer, as nuvens e a lua (+227 de luma na foto).
>    Das 15 fotos, 7 falham a regra do bioma. **Vai ao dono (a trava de coerência):** (a) a paleta nova só no tipo do ermo (os JSON
>    com as cores de antes e um mixin de cliente que troca a cor quando `ehTipoDoErmo`), ou (b) aceitar o céu vermelho nos mundos de
>    antes e ligar neles as mesmas correções. Nada foi mudado no código por isso.
> 4. **As tempestades** (a poeira, a areia, as cinzas) seguem como estão nesta etapa.
> 5. **A paleta** é a da seção 2.2.
>
> **As correções dos críticos que ENTRAM (valem sobre o texto abaixo):**
> - **A chuva e a trovoada do jogo**, no tipo do ermo, deixam de puxar o céu e a neblina para o cinza: o alvo cinza vira a própria
>   cor escalada (o molde "alvo = cor × k", com a força de hoje), no `getSkyColor` e no fator da chuva do `FogRenderer.setupColor`.
>   O `CorDoCeuTest` cobre a chuva e a trovoada; o roteiro limpa o tempo (`/weather clear`) antes de medir.
> - **A neblina da manhã não clareia a noite:** o alvo é relativo (`alvo = cor × 1,25`, cada canal ≤ 1), nunca o brilho fixo 0,8.
>   Medir a luma da neblina às 22.500 e às 23.000 (tem de ficar ≤ 1,3 × a da meia-noite).
> - **O horizonte com o shader:** com o `DD_CEU_DO_NETHER`, a neblina de borda do Photon (o `border_fog_color` do d4) passa a ser a
>   cor da neblina do jogo (a sonda / `dd_neblina_cor`), sem a faixa azul. Medir uma faixa do horizonte com terreno (70-90% da
>   altura da foto) contra o perfil sem shader (± 8 por canal).
> - **A luz do dia com o shader não escurece:** em vez de zerar o `light_color`, tirar só os sinais visíveis do sol (o disco, o
>   brilho especular na água, o feixe da luz volumétrica) e passar a energia da luz direta para a luz difusa do céu; a luma da rua
>   de dia fica dentro de ± 8% da de hoje (as fotos da G1 como base).


> **A situação (02/12/2026, o implementador, no ramo `topo-e1`; nada no main): a etapa 1 está NO CÓDIGO e medida no jogo, mas NÃO
> APROVADA.** Pela régua da 7.3, os itens 1 (o Superplano não rodou), 2 (a neblina às 23.000), 3 (o deserto à meia-noite e o horizonte com
> o shader) e 5 (a régua do Mínimo ao meio-dia) não passaram, e a revisão de 02/12/2026 achou mais 3 pontos (abaixo). **Nada vai ao main
> antes da resposta do dono.** O como funciona em [[../../../arquitetura/07-a-atmosfera]], [[../../../arquitetura/06-o-chao-do-mundo]] e
> [[../../../arquitetura/24-os-graficos]], seção 9. O que passou (o roteiro `topo-nether-e1`, o mundo novo `teste_nether_e1`, a semente
> 20261003):
> - **o ciclo:** as 36 medidas (3 biomas × 12 horas) batem com a tabela 3.1 (a claridade ± 0,01, a luz exata); o tique 0 é dia;
> - **o céu:** ao meio-dia, o `getSkyColor` é a cor do JSON (o ermo 140; 74; 63, o deserto 184; 150; 63, o vulcão 92; 46; 96); à
>   meia-noite, 6% dela; o céu e a neblina passam nas regras da 2.1 a toda hora; nas 36 fotos sem o shader também;
> - **sem o sol, a lua e as estrelas:** as estrelas 0, o nascer nulo e as nuvens NaN em todas as horas. O disco medido onde ele aparece
>   (o `lab/cor_do_ceu.py --disco auto`: a foto inteira olhando para o alto, a metade de cima olhando o oeste): o shader de antes dá o sol
>   a +122,7 de luma, o sol do entardecer a +79,9 e a lua a +64,6; com o céu do Nether, +0,4, +1,7 e +0,6; sem o shader, no máximo +1,8.
>   Na rodada do padrão (r3d), o sol ao meio-dia deu +15,0 por uma partícula quadrada de ~9 × 9 px perto da câmera (+15 a +28), não disco;
> - **com o shader (o zip final, `DD_LUZ_DIFUSA` 0,60, a rodada r6-shader-060):** o céu a ± 2,3 por canal do Mínimo nas 21 fotos; a rua
>   no degrau ALTO 95,5 ao meio-dia e 22,7 à meia-noite, contra 97,0 e 21,6 do shader de antes; a cegueira e a escuridão deixam o céu
>   preto (0; 0; 0) no Mínimo e no Alto, como o jogo;
> - **a bedrock:** 0 colunas sem bedrock em 1.048.576 (o `/dd bedrock 512`); **o mundo reaberto** sem o pedido de backup (o aviso de
>   "experimental" da tela de criar não passou pela tela: o roteiro cria pelo `createFreshLevel`, que não o chama).
>
> **O que não passou na régua e vai ao dono (a trava de coerência; nada calibrado em silêncio):**
> 1. a neblina às 23.000 fica 5,4 vezes a da meia-noite (o ermo: a luma 27,2 contra 5,0; a régua é 1,3). A causa é o amanhecer do próprio
>    jogo (o `h` da cor do céu já é 0,27 às 23.000); a parte da manhã é só +6% (às 22.500, 1,04 vez a meia-noite);
> 2. com o shader, o meio-dia da rua já ficava 15,6% acima do Mínimo antes (97,0 contra 83,9): a régua da 7.3 item 5 não passava nem
>    antes; valeu a da correção dos críticos (± 8% do shader de hoje: −1,6% no ALTO);
> 3. com o shader, o horizonte com terreno contra o Mínimo (a régua ± 8): a faixa de 70-90% fica +10,9; +10,0; +12,0 ao meio-dia e
>    −6,5; −1,5; **−8,7** à meia-noite; a do terreno longe (50-56%), +0,5; +17,6; +24,8 ao meio-dia (azulado: a luz do céu azul do
>    Photon, fora desta etapa, a seção 8). A faixa azul da borda saiu;
> 4. o deserto à meia-noite com o shader: B/G 0,51 contra o limite 0,50 (12,4; 10,4; 5,3; 1 em 255; sem o shader passa);
> 5. o Superplano (a claridade "hoje" fora do ermo) não rodou: o roteiro só cria o mundo normal; a curva do jogo fica no `CicloTest`;
> 6. ⚑ (a revisão) **a paleta chega aos mundos de antes** sem as misturas (a decisão 3, no topo, com os números);
> 7. ⚑ (a revisão) **o `DD_LUZ_DIFUSA` 0,60 foi calibrado no ALTO; o BAIXO, o degrau padrão do jogador, passa por outro ramo de luz (sem
>    sombra) e cai fora da régua**: a rua 99,1 ao meio-dia e 20,5 à meia-noite contra 114,2 e 22,4 do shader de antes (−13,2% e −8,4%;
>    a régua é ± 8%). O MÉDIO passa (95,8 e 22,3 contra 99,9 e 21,9: −4,2% e +2,2%) e o ULTRA também (96,5 e 23,2 contra 95,1 e 21,8:
>    +1,4% e +6,5%). Um `DD_LUZ_DIFUSA` por perfil no `shaders.properties` é uma saída; a escolha é do dono;
> 8. ⚑ (a revisão) **a visão das criaturas muda no crepúsculo** (a `Percepcao`, a 3.3): 394 tiques passam de "claro" para "penumbra".
>
> Não rodou: os 214 GameTests (a suíte inteira é do trem) e os mixins de cliente no jar de PRODUÇÃO (as provas usam o cliente de
> desenvolvimento, nomes Mojmap; no jar remapeado, os alvos em intermediary foram conferidos só pelo bytecode, e a fumaça do trem sobe só
> o servidor).

# Topo do Nether, etapa 1: o céu, o ciclo 50/50, sem sol, sem lua e sem estrelas, a bedrock

> Especificação para o implementador. Escrita em 02/12/2026, só com leitura: nada foi editado, compilado ou aberto no jogo.
> Fonte do pedido: `docs/design/estudos/topo-do-nether/00-pedido.md`. Os números das curvas vêm das fórmulas do 1.20.1
> (`python lab/fonte_mc.py`), contados tique a tique por um script do agente (cópia em `C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\curva50.py` e `paleta.py`).
> Os nomes são Mojmap, conferidos na fonte. Os 6 mixins novos ainda não foram compilados: **quem decide é o `gradlew.bat build`**.

## 0. TRAVA DE COERÊNCIA (ler antes de tudo)

O dono disse que hoje o dia dura cerca de 3/4 do ciclo. A medida das fórmulas do jogo não chega a isso por nenhum critério:

| critério (céu limpo, 24.000 tiques) | hoje | com a curva nova (seção 3) |
|---|---|---|
| claridade da tela ≥ metade (`ClientLevel.getSkyDarken` ≥ 0,6, o meio entre 0,2 e 1,0) | **52,02%** (de 23.758 a 12.242) | **50,00%** (de 0 a 11.999) |
| `Level.isDay()` (a cama, o servidor) | 54,50% (de 23.460 a 12.540) | 52,60% (de 23.688 a 12.312) |
| luz do céu 15 nos blocos | 50,34% | 48,23% |
| claridade cheia (=1,0) | 43,92% | 41,53% |
| escuro cheio (=0,2) | 40,50% | 42,16% |
| a cor do céu a 0 (céu preto) | 36,09% | 37,53% (com o piso da seção 2.4, nunca preto) |
| o brilho do nascer e do pôr (`getSunriseColor`) | 24,52% | 0% (desligado, seção 4) |

O que pode explicar a impressão de dia longo: o crepúsculo comprido e laranja (24,5% do ciclo) e o céu ainda claro acima da
metade da cor em 56,5% do ciclo. **O implementador não muda a curva antes de o dono ver esta tabela** (pergunta 1). O padrão
adotado, se ele não responder: o "dia" é a claridade da tela acima da metade, e o 50/50 vale por ela.

## 1. O sinal "este é o mundo do Devils Den", nos dois lados

Hoje o cliente não sabe em que mundo está: só o servidor tem o `DevilsDenTerra.ehMundoDevilsDen(ServerLevel)`, pelo gerador.
A curva do tempo tem de valer igual no servidor e no cliente, e o `ClientLevel` chama o `updateSkyBrightness()` já no construtor
(`ClientLevel.java:192`). Por isso, o sinal sai do **tipo da dimensão**, que existe nos dois lados desde o construtor
(`Level.dimensionTypeId()`, `Level.java:101, 127, 862`) e chega ao cliente no `ClientboundLoginPacket` e no `ClientboundRespawnPacket`.

1. **`lab/gera_terra.py`**
   - função nova `tipo_de_dimensao()`: escreve `data/devilsden_terra/dimension_type/ermo.json` como **cópia exata** do tipo
     overworld do jogo (`ler_vanilla("data/minecraft/dimension_type/overworld.json")`; se o jar não tiver esse arquivo, os campos de
     `DimensionTypes.java:14-29`: `has_skylight` true, `has_ceiling` false, `ultrawarm` false, `natural` true, `coordinate_scale` 1.0,
     `bed_works` true, `respawn_anchor_works` false, `min_y` -64, `height` 384, `logical_height` 384, `infiniburn`
     `#minecraft:infiniburn_overworld`, **`effects` `minecraft:overworld` (não mudar: o Iris e o jogo continuam tratando o mundo como
     overworld)**, `ambient_light` 0.0, `piglin_safe` false, `has_raids` true, `monster_spawn_light_level`
     `{"type":"minecraft:uniform","value":{"min_inclusive":0,"max_inclusive":7}}`, `monster_spawn_block_light_limit` 0). Nada de
     `fixed_time`: com ele, `isDay` e `isNight` ficam falsos, a cama morre e o `Caca.soNoCeuDeDia` (`hasFixedTime`) quebra;
   - `tipo_de_mundo()`: além do gerador, `d["dimensions"]["minecraft:overworld"]["type"] = f"{NS}:ermo"`;
   - rodar `python lab/gera_terra.py` e conferir no `git diff` que só mudaram: o `normal.json` (a linha do `type`), o `ermo.json`
     novo e os 5 biomas (seção 2).
2. **`mods/terra/src/main/java/com/devilsden/terra/DevilsDenTerra.java`**
   - `public static final ResourceKey<DimensionType> TIPO_ERMO = ResourceKey.create(Registries.DIMENSION_TYPE, id("ermo"));`
   - `public static boolean ehTipoDoErmo(Level level)`, que devolve `level != null && TIPO_ERMO.equals(level.dimensionTypeId())`.
     Serve aos dois lados. O `ehMundoDevilsDen` continua como está, para o que já usa ele.
   - O `MundoEstavelMixin` já devolve "estável" pelo gerador, antes de olhar o tipo (`WorldDimensions.isStableOverworld`, linhas
     123-131). O tipo novo não traz de volta o aviso de "experimental". Mesmo assim, isso se confere no jogo (seção 7.3).

Custo: o `level.dat` guarda o tipo de cada dimensão. Só os mundos **criados depois** da versão ganham o ciclo, as misturas e o céu sem
astros; os mundos de teste de hoje (o perfil "Devils Den teste 20261129") continuam `minecraft:overworld`, com o ciclo de antes
(pergunta 3). ⚑ **Mas a paleta (o `sky_color` e o `fog_color` dos biomas) chega a eles também**, com as misturas do jogo (o preto da noite,
a neblina azulada, o sol, a lua e as estrelas): medido na revisão de 02/12/2026 (a decisão 3, no topo), vai ao dono. Os GameTests rodam no Superplano (o preset flat, tipo overworld) e ficam fora da curva, então os relógios fixados
neles continuam valendo.

Todo o código novo desta etapa só age com `ehTipoDoErmo` verdadeiro. O Nether real (`minecraft:the_nether`) e o End nunca
são tocados: **nada roda dentro do Nether**.

## 2. A paleta (o céu e a neblina por bioma)

### 2.1 As regras numéricas (sobre o RGB 0-255; nas medidas do jogo, sobre os floats × 255)

- **Vermelho (padrão: `ermo_de_pedra`, `leito_seco`, `floresta_morta`)**: R ≥ 1,6·G **e** R ≥ 1,6·B.
- **Amarelado (`deserto_queimado`)**: 0,75·R ≤ G ≤ 0,95·R **e** B ≤ 0,5·G. A razão: o amarelo puro tem G = R e B = 0. Com G abaixo de
  0,75·R, o tom vira laranja ou vermelho. A faixa até 0,95 deixa o R um pouco acima do G, o "amarelo queimado" do mesmo céu de
  fumaça. O B ≤ 0,5·G separa o amarelo do bege e do cinza de hoje (B/G = 0,79).
- **Roxo (`terras_vulcanicas`)**: R ≥ 1,6·G **e** B ≥ 1,6·G **e** 0,8 ≤ B/R ≤ 1,25 (o R e o B juntos, bem acima do G). "Mais
  carregado": a luma (0,3R + 0,59G + 0,11B, a mesma do `CeuNubladoMixin`) do céu do vulcão **menor** que a do céu mais escuro
  entre os outros 4 biomas.
- As regras valem no **centro** de cada bioma: a pelo menos 16 blocos da borda. Na borda, o jogo mistura as cores dos biomas
  vizinhos (`CubicSampler.gaussianSampleVec3`) e a regra pode falhar, de propósito. Também ficam de fora o clarão do raio, que
  puxa a cor para (0,8; 0,8; 1,0) por 1 a 2 tiques (`ClientLevel.getSkyColor`, 647-658), e os eventos temporários (2.5).

### 2.2 Os números (em `lab/gera_terra.py`, `biomas()`, linhas 495-512: o 3º argumento é a neblina e o 4º o céu)

| bioma | regra | sky_color hoje | **sky_color novo** | fog_color hoje | **fog_color novo** | razões do céu novo | luma do céu |
|---|---|---|---|---|---|---|---|
| ermo_de_pedra | vermelho | #A7A9A6 | **#8C4A3F** (140, 74, 63) | #9A9A92 | **#7D4238** (125, 66, 56) | R/G 1,89; R/B 2,22 | 92,6 |
| leito_seco | vermelho | #C2BCAE | **#9E5747** (158, 87, 71) | #B8B0A0 | **#8F4F41** (143, 79, 65) | R/G 1,82; R/B 2,23 | 106,5 |
| floresta_morta | vermelho | #8E8B80 | **#703A32** (112, 58, 50) | #7E7A6E | **#60322B** (96, 50, 43) | R/G 1,93; R/B 2,24 | 73,3 |
| deserto_queimado | amarelado | #D9B48F | **#B8963F** (184, 150, 63) | #C9A27E | **#A88A3C** (168, 138, 60) | G/R 0,82; B/G 0,42 | 150,6 |
| terras_vulcanicas | roxo | #6B4038 | **#5C2E60** (92, 46, 96) | #5A3A33 | **#4B2650** (75, 38, 80) | R/G 2,00; B/G 2,09; B/R 1,04 | **65,3** (< 73,3) |

As neblinas novas também passam nas regras: ermo 1,89/2,23; leito 1,81/2,20; floresta 1,92/2,23; deserto G/R 0,82, B/G 0,43;
vulcão R/G 1,97, B/G 2,11, B/R 1,07. A neblina segue um pouco mais escura que o céu, como hoje. A água (`water_color`,
`water_fog_color`) não muda. Referência do jogo: a neblina do nether_wastes é #330808 e a da warped_forest é #1A051A
(`NetherBiomes.java:59, 241`). As nossas são mais claras porque, de dia, o overworld mostra a cor cheia.

### 2.3 Como a noite escurece (sem o piso, a cor do céu vai a preto, e a neblina puxa para o azul)

- O céu: o jogo faz `sky_color × h`, com `h = clamp(cos(2π·tod)·2 + 0,5; 0; 1)` (`ClientLevel.getSkyColor`, 624-628). É uma escala
  única nos 3 canais, então as razões se mantêm, mas em h = 0 (37,5% do ciclo) o céu fica (0, 0, 0), sem cor nenhuma.
- A neblina: o overworld faz R e G × (y·0,94 + 0,06) e B × (y·0,91 + 0,09) (`DimensionSpecialEffects.OverworldEffects`, 137-139). Na
  noite plena, o ermo fica com (7,5; 4,0; **5,0**) e o R/B cai de 2,23 para 1,49: **falha a regra em todos os 5 biomas** (medido no
  script).

### 2.4 O que muda para a noite (pergunta 2: o padrão é este)

- **O piso do céu**: `h_novo = max(h, PISO_DA_NOITE)`, com `PISO_DA_NOITE = 0,06`, o mesmo piso que o próprio jogo já dá à neblina.
  À meia-noite, o céu do ermo fica (8,4; 4,4; 3,8) e o do vulcão (5,5; 2,8; 5,8). Passam nas regras.
- **A neblina escurece por igual**: `fog × (y·0,94 + 0,06)` nos 3 canais. À meia-noite, o ermo fica (7,5; 4,0; 3,4) e passa.
- A claridade dos blocos (o `getSkyDarken`, o lightmap) **não muda**: o pedido não fala em escurecer o dia.

### 2.5 As misturas por cima da cor do bioma (`Ceu.cor` e `CeuNubladoMixin`)

Hoje, as misturas puxam a cor para cinzas fixos e apagam o vermelho. Medido com o ermo novo: a manhã deixa R/G 1,44, o céu dos
raios secos 1,33 e a neblina dos raios secos 1,34. Todas falham. A troca: o alvo de cada mistura passa a ser **a própria cor,
escurecida ou clareada por uma escala**. A força de cada mistura fica a mesma de hoje.

| mistura | hoje | novo (mantém as razões, porque o alvo tem as mesmas razões da cor) |
|---|---|---|
| manhã (todo dia, nos 5 biomas) | `misturar(cor, 0,80; 0,80; 0,78, manha·0,25)` | alvo = `cor × (0,80 / max(cor))`, mesma força `manha·0,25` |
| neblina dos raios secos | alvo (0,30; 0,31; 0,33), força `nublado·0,55` | alvo = `cor × 0,5`, mesma força (o resultado é `cor × (1 − 0,275·n)`) |
| céu dos raios secos (`CeuNubladoMixin.getSkyColor`) | 75% para o cinza (luma × 0,45) | alvo = `cor × 0,45`, força `n·0,75` (o resultado é `cor × (1 − 0,4125·n)`) |
| poeira, areia, cinzas (eventos) | cinza, areia, quase preto | **não mudam nesta etapa** (pergunta 4) |

Conferido com a paleta nova: a manhã nova dá, no ermo, (144,8; 76,4; 64,9), com R/G 1,89; os raios secos novos dão (82,3; 43,5;
37,0). Todos os 5 biomas passam nas regras deles. O `getSkyDarken` e o `getCloudColor` do `CeuNubladoMixin` ficam como estão.

## 3. O ciclo 50/50

### 3.1 A curva

O jogo: `tod = (2d + 0,5 − cos(πd)/2) / 3`, com `d = frac(dayTime/24000 − 0,25)` (`DimensionType.timeOfDay`, 139-143).
A nova, só no tipo `devilsden_terra:ermo`:

```
d   = frac(dayTime / 24000 − 0,25)
tod = frac(d − A · sin(2π·d)),   A = 0,25 − acos(0,15) / (2π) = 0,0239637
```

- O meio-dia (tique 6.000, tod 0) e a meia-noite (18.000, tod 0,5) não mudam. A curva é crescente, porque A < 1/(2π) = 0,159.
- Por que esse A: a claridade da tela passa de 0,6 quando cos(2π·tod) = 0,15, isto é, em tod = ±0,22603. Com esse A, isso
  cai **exatamente** nos tiques 0 e 12.000. O claro fica de 0 a 11.999 e o escuro de 12.000 a 23.999: **50,00%**.
- O tique 0 (onde a cama acorda o jogador) fica com claridade 0,600, luz 13 e `isDay` verdadeiro. Não dá para dormir de novo
  logo depois de acordar. A cama vale de 12.313 a 23.687 (hoje, de 12.541 a 23.459).
- Na prática, é quase a curva de hoje: o dia fica × 0,961 e a noite × 1,042.

Medido com a curva nova (céu limpo):

| tique | 0 | 1.000 | 6.000 | 11.700 | 11.800 | 12.000 | 12.600 | 13.000 | 13.200 | 18.000 | 22.500 | 23.000 | 23.459 | 23.800 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| claridade (cliente) | 0,600 | 0,994 | 1,000 | 0,723 | 0,682 | 0,600 | 0,347 | 0,200 | 0,200 | 0,200 | 0,200 | 0,200 | 0,372 | 0,517 |
| luz do céu (servidor) | 13 | 15 | 15 | 15 | 14 | 13 | 10 | 7 | 6 | 4 | 4 | 7 | 10 | 12 |
| hoje: claridade | 0,704 | 1,000 | 1,000 | 0,829 | 0,788 | 0,704 | 0,443 | 0,263 | 0,200 | 0,200 | 0,200 | 0,263 | 0,469 | 0,619 |

### 3.2 Onde entra (o servidor e o cliente, com uma só mudança)

O `getTimeOfDay(float)` não está no `Level`. É o método default da interface `LevelTimeAccess` (`LevelTimeAccess.java:12-14`), e
nem o `Level`, nem o `ClientLevel`, nem o `ServerLevel` o sobrescrevem. Todos os leitores passam por ele: o `getSunAngle`, o
`updateSkyBrightness` (a luz e o `isDay` do servidor), os `ClientLevel.getSkyDarken`, `getSkyColor`, `getCloudColor` e
`getStarBrightness`, o `FogRenderer`, o `LevelRenderer` e o Iris 1.7.6. O Iris lê o `sunAngle` e a sombra por
`ClientLevel.getTimeOfDay`, `invokevirtual` `class_638.method_30274`, conferido no bytecode.

- **Novo `mods/atmosfera/src/main/java/com/devilsden/atmosfera/ciclo/Ciclo.java`** (conta pura, sem o jogo):
  `A`, `PISO_DA_NOITE = 0.06F`, `float tempoDoDia(long dayTime)` (a curva acima) e `float claridade(float tod)` (a cópia do
  `getSkyDarken` sem chuva: `clamp(cos(2π·tod)·2 + 0,2; 0; 1)·0,8 + 0,2`, só para os testes).
- **Novo `mods/atmosfera/src/main/java/com/devilsden/atmosfera/mixin/CicloMeioAMeioMixin.java`**: `@Mixin(LevelTimeAccess.class)
  public interface ...` com `@Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)`. Se
  `(Object) this instanceof Level nivel && DevilsDenTerra.ehTipoDoErmo(nivel)`, faz
  `cir.setReturnValue(Ciclo.tempoDoDia(nivel.dayTime()))`. Registrar em `devilsden_atmosfera.mixins.json`, na lista `"mixins"`.
  O `instanceof Level` deixa de fora o `WorldGenRegion` (a geração).
  - Se o injetor em método default de interface não aplicar no build, a alternativa é um `@Mixin(Level.class)` que acrescenta
    `public float getTimeOfDay(float)`. Esse caminho exige conferir no jar de produção que o método saiu remapeado para
    `method_30274`: sem isso, ele não sobrescreve nada, e falha calado. Por isso fica em segundo lugar.
- O `ClientLevel` chama o `updateSkyBrightness()` no construtor, e o tipo já está lá nesse momento: o `skyDarken` inteiro do
  cliente nasce certo.

### 3.3 Os relógios do projeto: **nada muda**, e por quê (com a exceção da `Percepcao`, no fim)

Todos leem o `level.getDayTime()` módulo 24.000, nunca o `tod`. Basta que cada faixa continue no lado certo do escuro novo, e
continua (números da tabela 3.1):

- **JanelaDaNoite** (12.600 a 23.459). A revelação (12.600 a 13.200) cai na claridade 0,347 → 0,200, ainda crepúsculo, que agora
  vai de 12.000 a 12.941. As caçadas (13.000 a 22.500) ficam inteiras no escuro cheio (12.941 a 23.059). O cavar (23.000 a 23.459)
  fica no fim da noite (0,200 → 0,372). A noite continua cabendo num dia do relógio (23.459 < 24.000).
- **ParametrosDaNoite**: MENTE_DE 11.700, CHAMADO 11.800 e PRESSAGIO 12.000 ficam antes do escuro (0,723 / 0,682 / 0,600). NOITE_DE e
  NOITE_ATE seguem dentro da noite.
- **HoraDoVento**: já supõe a noite de 12.000 a 24.000 (anoitece de 12.000 a 13.000, amanhece de 23.000 a 24.000). Agora isso casa
  exatamente com a curva.
- **NeblinaDaManha** (forma de 21.500 a 23.000, cheia até 1.000): a manhã continua no fim da noite e no amanhecer (claridade 0,6 em 0).
- **MusicaDaNoite** (CORTADA de 12.000 a 23.460) e **QuedaDoVento** (PRESSAGIO de 11.500 a 12.900): seguem coerentes.
- **O shader**: o `dd_sky_darken_esperado` (`include/devilsden/atmosfera.glsl`) refaz o `getSkyDarken` a partir do `sunAngle` do
  Iris, que já vem da curva nova (`tod = sunAngle − 0,25`). Ele acompanha a curva sem mudar nada. O `time_sunrise` e os outros
  relógios do `shaders.properties` também saem do `sunAngle`.
- Os testes de unidade dos relógios (JanelaDaNoiteTest, NeblinaDaManhaTest, HoraEClimaDoVentoTest, QuedaDoVentoTest,
  MenteDaNoiteTest, MilNoitesTest, EscaladaEMemoriaTest) e os GameTests com `setDayTime` não mudam.
- ⚑ **A exceção, achada na revisão de 02/12/2026 (não estava nesta lista): a `Percepcao` das criaturas.** Ela não lê o `dayTime`: lê a
  luz nos olhos do jogador pelo `getMaxLocalRawBrightness`, que desconta o `skyDarken` do servidor, e esse desconto muda com a curva
  50/50. Contado tique a tique com as fórmulas do `Ciclo` (o `escuroDoServidor`, a luz = 15 − ele), no céu aberto e sem chuva: dentro
  da janela das criaturas (12.600 a 23.459), **394 tiques mudam de classe**, todos de "claro" (a luz ≥ 8, o `CLARO_DESDE`; o alcance
  de 48 a 64 blocos) para "penumbra" (16 a 24 blocos): de **12.991 a 13.187** e de **22.813 a 23.009**. Com a penumbra que já era
  penumbra, o alcance muda em **2.199 tiques** da janela (a luz cai até 2 pontos: às 13.500 e às 22.500, de 6 para 4, ou 21,3 para 16
  blocos). Exemplos, a luz antes → agora: 13.000: 9 → 7; 13.100: 8 → 7; 18.000: 4 → 4; 22.500: 6 → 4; 23.000: 9 → 7. A mudança vai
  na direção do pedido (a noite mais cedo e mais escura), mas os números da V5 foram calibrados com a curva antiga e os GameTests
  rodam no Superplano, que não a pegam. **Fica para o dono** (nada mudou na `Percepcao`).

## 4. Sem sol, sem lua e sem estrelas, mantendo o disco do céu (a sonda do skybasic)

A sonda do shader (`world0/gbuffers_skybasic`) depende de o jogo continuar desenhando o `skyBuffer` (`LevelRenderer.java:1755-1756`).
Portanto, **não usar**: o `DimensionRenderingRegistry.registerSkyRenderer` (cancela o `renderSky` inteiro), o `SkyType.NONE`, o
`effects` do Nether nem cancelar o `renderSky`. Qualquer um deles congela a sonda.

### 4.1 Sem o shader (e o lado do jogo com o shader)

Novos mixins de cliente em `mods/atmosfera/src/client/java/com/devilsden/atmosfera/client/mixin/`, registrados na lista `"client"`
do `devilsden_atmosfera.client.mixins.json`. O teste do mundo é `DevilsDenTerra.ehTipoDoErmo(Minecraft.getInstance().level)`; no
`ClientLevel`, `(ClientLevel)(Object) this`. O projeto já usa MixinExtras (`SemArmadilhaDoRaioMixin`, `GarrafaNaoPotavelMixin`).

1. **`SemAstrosMixin`**, `@Mixin(LevelRenderer.class)`: dois `@WrapOperation` em `method = "renderSky"`, `at = @At(value = "INVOKE",
   target = "Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(Lcom/mojang/blaze3d/vertex/BufferBuilder$RenderedBuffer;)V",
   ordinal = 1)` (o sol, linha 1804) e `ordinal = 2` (a lua, linha 1819). O ordinal 0 é o leque do nascer, na linha 1783. No mundo do
   ermo, **chama `buffer.release()`** (`BufferBuilder.RenderedBuffer.release()`, para o contador do `BufferBuilder` não descasar,
   como o Iris faz no `iris$emptyBuilder`) e não desenha; fora dele, `original.call(buffer)`. O Iris 1.7.6 entra no mesmo trecho com
   um `@Inject` no `BufferBuilder.end()` (o `MixinLevelRenderer_SunMoonToggle`, conferido no bytecode), não com um `@Redirect`, então
   os dois convivem.
2. **`CeuDoErmoMixin`**, `@Mixin(ClientLevel.class)` (pode ir junto do `CeuNubladoMixin`, que já mira a mesma classe):
   - `@Inject(method = "getStarBrightness", at = @At("RETURN"), cancellable = true)`, que devolve `0.0F` no ermo. O `renderSky` então
     pula o `starBuffer` e o `runnable` extra (1820-1827);
   - `@ModifyExpressionValue(method = "getSkyColor", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(FFF)F"))`,
     com `Math.max(v, Ciclo.PISO_DA_NOITE)` no ermo. É o piso da seção 2.4: o único `Mth.clamp` do método fica na linha 625.
3. **`EfeitosDoErmoMixin`**, `@Mixin(DimensionSpecialEffects.class)`:
   - `getSunriseColor(FF)[F`: um `@Inject` em `HEAD`, `cancellable`, que devolve `null` no ermo. Some o leque do nascer e do pôr e
     também o tom laranja da neblina olhando para o sol (`FogRenderer.java:113`). O Iris já tem um `@Inject` em `HEAD` no mesmo
     método; os dois devolvem nulo e convivem;
   - `getCloudHeight()F`: um `@Inject` em `HEAD`, `cancellable`, que devolve `Float.NaN` no ermo. As nuvens brancas do jogo somem e
     o céu fica uniforme, "sempre fechado", igual ao do shader, que já tem `clouds = off`. O `renderClouds` não desenha com NaN
     (`LevelRenderer.java:1858-1860`), e o shader não usa o `cloudHeight`.
4. **`NeblinaDaNoiteMixin`**, `@Mixin(DimensionSpecialEffects.OverworldEffects.class)`:
   `getBrightnessDependentFogColor(Vec3, float)`, `@Inject` em `HEAD`, `cancellable`, que no ermo devolve
   `vec3.scale(f * 0.94F + 0.06F)` (seção 2.4). Continua sendo o efeito do overworld (`SkyType.NORMAL`): o disco do céu fica.

### 4.2 Com o Iris (o nosso shader, `pack/shaderpacks/DevilsDenShaders`)

O Photon desenha o próprio sol (`draw_sun`, porque o `VANILLA_SUN` está desligado) e as próprias estrelas (`STARS`), a partir do
`sunPosition`, mesmo que o jogo não desenhe nada. A lua vem do jogo (`VANILLA_MOON`, o id 3 do `gbuffers_skytextured`) e já
some com o 4.1. Mudanças, todas dentro de `#if defined WORLD_OVERWORLD && defined DD_CEU_DO_NETHER`, para o End (world1) não
mudar:

1. `shaders/settings.glsl`, na seção Devils Den (linhas 471-482): `#define DD_CEU_DO_NETHER // O ceu do Topo do Nether: sem sol,
   sem estrelas, o ceu e a cor do jogo`. Pôr também na tela `[devilsden]` do `shaders.properties` (linha 15).
2. `shaders/include/sky/sky.glsl`: guardar o `sky += draw_stars(...)` (172-174) e o `sky += draw_sun(ray_dir)` (182) com
   `#if !(defined WORLD_OVERWORLD && defined DD_CEU_DO_NETHER)`. O `STARS` continua ligado para o End.
3. `shaders/include/lighting/colors/light_color.glsl`, `get_light_color()` (52-61): no ermo, `light_color = vec3(0.0)`, como o
   Photon já faz na chuva (`*= 1.0 - rainStrength`). Sem isso, o sol continua aparecendo no brilho sobre a água, na luz volumétrica
   e nas sombras direcionais. O dia passa a vir só da luz do céu. **Medir antes de aceitar** (7.3): se a luma da rua de dia sair
   fora de ±8% do Mínimo sem shader, levar ao dono e não calibrar sozinho.
4. `shaders/program/c14_color_grading.vsh` (o `#if` da linha 20 ganha `|| defined DD_CEU_DO_NETHER`): depois da linha 89,
   `#ifdef DD_CEU_DO_NETHER dd_ceu.x = 1.0; #endif`. O céu fechado fica sempre ligado. O `nublado` dos raios secos continua
   alimentando o `f_agora`.
5. `shaders/program/c14_color_grading.fsh` (o `#if` da linha 47, igual): na linha 81, o peso `0.85 * dd_ceu.x` vira `1.0` com o
   `DD_CEU_DO_NETHER`. Os pixels do céu passam a ser **exatamente** o `skyColor` do jogo no alto e a cor da neblina da sonda no
   horizonte. O céu com shader fica igual ao céu sem shader (a mesma paleta, a mesma noite com o piso), e as nuvens e o halo do sol
   do Photon ficam por baixo. Efeito colateral aceito: o `DD_NOITE_CEU` deixa de agir nos pixels do céu, porque a noite do céu passa
   a ser a do jogo.
6. **Nada muda** no `atmosfera.glsl` (3.3), no `gbuffers_skybasic` (a sonda), no `sun`/`moon` do `shaders.properties` (o 4.1 já
   cobre o jogo) nem nos perfis BAIXO a ULTRA.

## 5. A bedrock: nenhuma mudança de código

O piso já é o do overworld comum (`devilsden_terra:ermo`, `surface_rule[0]` `minecraft:bedrock_floor`): y = −64 é sempre bedrock,
de −63 a −60 ela vem misturada, e a densidade em −64 é sempre sólida (o bottom slide). Os carvers não substituem bedrock
(`#minecraft:overworld_carver_replaceables`). No modo Sobrevivência, ela não quebra. Nenhuma obra nossa escreve abaixo de
`getMinBuildHeight`. Falta só a **prova medida** (7.3): nenhuma coluna sem bedrock em y = −64.

## 6. Os testes de unidade (as contas puras; `gradlew.bat test` em cada mod)

1. **`mods/atmosfera/src/test/java/com/devilsden/atmosfera/ciclo/CicloTest.java`**
   - `tempoDoDia(6000) == 0` e `tempoDoDia(18000) == 0.5` (± 1e-6); crescente em todos os tiques de 6.000 a 29.999;
     `tempoDoDia(t + 24000) == tempoDoDia(t)`, também para t negativo;
   - contando os 24.000 tiques com `claridade(tempoDoDia(t)) >= 0.6`: **12.000 tiques, todos em [0; 11.999]** (tolerância de ±2
     tiques na borda, pela diferença entre o `Math.cos` e a tabela do `Mth.cos`);
   - a conta do `isDay` (`(int)((1 − f)·11) < 4`, com `f = 0,5 + 2·clamp(cos; −0,25; 0,25)`) dá verdadeiro no tique 0 (a cama não
     repete) e conta **12.625 ± 2** tiques;
   - a tabela 3.1 (a claridade e a luz em 0, 12.000, 12.600, 13.000, 18.000, 23.459), com ± 0,005 e o nível de luz exato.
2. **`mods/atmosfera/src/test/java/com/devilsden/atmosfera/CorDoCeuTest.java`**: tirar as contas das misturas da seção 2.5 para uma
   classe pura nova, `mods/atmosfera/src/main/java/com/devilsden/atmosfera/CorDoCeu.java`, usada pelo `Ceu.cor` e pelo
   `CeuNubladoMixin`. O teste confere que, para as 10 cores da paleta, a manhã cheia, os raios secos cheios, a noite (o piso
   0,06) e a neblina da noite mantêm R/G, R/B e B/G iguais aos da cor de entrada (± 1e-4). Os eventos (poeira, areia, cinzas)
   ficam como hoje e não entram neste teste.
3. **`mods/terra/src/test/java/com/devilsden/terra/PaletaDoCeuTest.java`**: lê os 5 `data/devilsden_terra/worldgen/biome/*.json` dos
   recursos e confere as regras da 2.1 no `sky_color` e no `fog_color` de cada um (vermelho, amarelado, roxo), mais a luma do céu do
   vulcão abaixo da dos outros. Também confere que o `dimension_type/ermo.json` existe, com o `effects` `minecraft:overworld` e sem
   `fixed_time`, e que o `normal.json` aponta o overworld para ele.
4. **`mods/graficos/src/test/java/com/devilsden/graficos/CeuDoNetherNoShaderTest.java`**, no molde do `PerfisDoShaderTest`: lê o
   `settings.glsl` (o `DD_CEU_DO_NETHER` definido), o `sky.glsl` (o `draw_sun` e o `draw_stars` guardados pelo `#if`) e o
   `c14_color_grading.fsh` e `.vsh` (o ramo do `DD_CEU_DO_NETHER`). O GLSL não se compila em teste: quem prova é o log do Iris
   (7.3).
5. Continuam verdes, sem mudança: todos os testes de hoje, os 214 GameTests (rodam no Superplano, fora do tipo do ermo) e o
   `python lab/t_docs.py`.

## 7. As provas no jogo (como o projeto prova: o roteiro, as medidas em número, as fotos; `docs/arquitetura/05-ferramentas-de-teste.md`)

### 7.1 Um passo novo do roteiro, que lê os números do cliente (`mods/dev`: `Roteiro` e `ExecutorRoteiro`)

`ceu NOME` acrescenta uma linha em `saida/NOME.txt`. Do cliente (`mc.level`): `dayTime`, `getTimeOfDay(1)`, `getSkyDarken(1)`,
`getSkyColor(camera, 1)` × 255, a cor da neblina depois do `FogRenderer` (`RenderSystem.getShaderFogColor()` × 255),
`getStarBrightness(1)`, `effects().getSunriseColor(tod, 1) == null`, `effects().getCloudHeight()`, `dimensionTypeId()` e o bioma
nos olhos. Do servidor integrado (`mc.getSingleplayerServer().overworld()`): `getSkyDarken()` (o inteiro), `isDay()` e a luz do céu
no bloco dos pés. Documentar o passo na tabela da seção "Os passos do roteiro" do doc 05.

Um comando de servidor novo no `ComandosDev`, `/dd bedrock RAIO NOME`: gera os chunks num quadrado de RAIO blocos e conta as colunas
sem `Blocks.BEDROCK` em `getMinBuildHeight()`. Salva em `saida/NOME.txt`. **O esperado é 0**.

### 7.2 O roteiro `mods/dev/roteiros/topo-nether-e1.txt` (mundo NOVO, `teste_nether_e1`, semente 20261003)

- `comando gamerule doDaylightCycle false` e, para cada um de 3 biomas (`ermo_de_pedra`, `deserto_queimado`, `terras_vulcanicas`,
  pelo `dd ir_bioma BIOMA 90 0 -30`): para cada hora 0, 1.000, 6.000, 11.700, 12.000, 12.600, 13.000, 18.000, 23.000, 23.459 e 23.800,
  `comando time set H`, `sincronizar`, `esperar 40`, `ceu e1_BIOMA` e `foto e1_BIOMA_H`;
- o olhar para o lugar do sol (o oeste ao entardecer, o alto ao meio-dia) e da lua (o alto à meia-noite): `foto e1_sol_6000_alto`,
  `foto e1_sol_11700_oeste` e `foto e1_lua_18000_alto`;
- `comando dd bedrock 512 e1_bedrock`.

Rodar duas vezes: **sem o shader** (o Mínimo) e **com o shader** (o degrau ALTO), como na G1 (`docs/arquitetura/24-os-graficos.md`,
7.1 a 7.5).

### 7.3 O que se mede e o critério de aprovação (tudo em número; o dono é daltônico)

1. **O ciclo**: no `e1_*.txt`, a claridade e a luz de cada hora batem com a tabela 3.1 (± 0,01; a luz exata). Fora do ermo (um
   mundo Superplano), a claridade bate com a linha "hoje".
2. **A cor do céu lida no cliente**: o `getSkyColor` de dia (6.000) é igual ao `sky_color` novo (± 1 em 255) e passa na regra do
   bioma. À meia-noite, é igual a 6% dele (± 1) e passa na regra, nos floats. A neblina passa na regra a toda hora, inclusive
   em 23.000, com a manhã cheia.
3. **A cor do céu na foto**: um script novo, `lab/cor_do_ceu.py FOTO` (registrar na tabela de ferramentas do
   `docs/arquitetura/01-ambiente.md`), tira a média RGB da faixa de cima da foto (os 15% de cima, só o céu) e confere a regra do
   bioma. Com o shader, a média fica a ± 8 por canal da do Mínimo na mesma hora e no mesmo lugar.
4. **A ausência do sol, da lua e das estrelas**: no cliente, `getStarBrightness == 0`, `getSunriseColor == null` e `getCloudHeight`
   NaN em todas as horas. Nas fotos `e1_sol_*` e `e1_lua_*`, o pixel mais claro da faixa do céu fica a no máximo 10 de luma acima da
   média da faixa: nenhum disco. Hoje, o disco do sol passa de 200.
5. **Com o shader**: o `latest.log` diz `Using shaderpack: DevilsDenShaders` e não tem `Failed to create shader rendering pipeline`.
   A luma média da rua ao meio-dia e à meia-noite fica a ± 8% do Mínimo, pelos scripts da G1. Se o meio-dia falhar por causa do
   `light_color` zerado (4.2 item 3), é a trava de coerência: levar os números ao dono.
6. **A bedrock**: `e1_bedrock.txt` com 0 colunas sem bedrock.
7. **O mundo**: criar o mundo não mostra o aviso de "configurações experimentais", e reabrir não pede backup (o `MundoEstavelMixin`
   segue valendo com o tipo novo).
8. Antes de dar por terminado: o `gradlew.bat build` nos mods mexidos (terra, atmosfera, dev, graficos), o `python lab/t_docs.py`, os
   docs atualizados (`07-a-atmosfera.md`, `24-os-graficos.md`, `06-o-chao-do-mundo`, a situação em `docs/design/`) e, se mexer na
   memória, o `python lab/backup_memoria.py`.

## 8. Fora desta etapa

- O portal com a obsidiana dos bosses, os mobs do Nether, o lampião, a fuga noturna, o início na cidade, o frio. Nota para a etapa
  dos mobs: o tipo próprio `devilsden_terra:ermo` é onde vai o `piglin_safe: true`. Sem isso, o piglin e o hoglin viram zumbi fora
  do Nether. Nesta etapa, o campo fica `false`, igual ao overworld.
- As cores dos eventos (a poeira, a areia, as cinzas) e o clarão do raio (pergunta 4).
- A cor da luz do mundo com o shader: a luz do céu do Photon continua calculada pela atmosfera azul. Esta etapa só troca os
  pixels do céu e zera a luz direta. Também ficam de fora o reflexo do céu na água (o mapa do céu do Photon), as nuvens
  volumétricas (ficam por baixo do céu fechado) e desligar a passada da sombra para ganhar FPS (mexe no contrato dos perfis).
- Escurecer a claridade do dia por ser "fechado" (o pedido não dá número).
- A lava que os carvers do jogo põem nas cavernas abaixo de y = −56 em todos os biomas.
- Os mundos criados antes da versão (seção 1).
