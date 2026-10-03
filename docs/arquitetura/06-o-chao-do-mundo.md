---
title: O chão do mundo — o mod Terra (tipo de mundo, sem água, relevo, biomas, blocos, líquidos, árvores mortas)
atualizado: 03/10/2026
cobre: mods/terra (DevilsDenTerra, BlocosTerra, ArvoreMorta, Cratera, EspinhoDeRocha, o pacote fluido, os mixins MundoEstavel, SemMobsComuns e GarrafaNaoPotavel, os JSON de data/ e assets/), lab/gera_terra.py, lab/gera_texturas.py e lab/analisa_biomas.py
---

# O chão do mundo (mod Terra)

## O que é

O mod `devilsden_terra` troca o overworld inteiro pelo mundo do Devils Den:
- **nunca há água comum gerada** e o relevo é plano;
- são **5 biomas próprios**, sem nenhum mob comum;
- os blocos novos são areia queimada, rocha destruída, tronco morto e tábuas mortas;
- há **três líquidos novos** (água contaminada, água radioativa e magma radioativo) e árvores
  mortas.

O Nether e o End continuam os do jogo. O pedido do dono está em
[[../design/01-capitulo-1-ambientacao]]; o plano, em [[../design/02-roteiro-capitulo-1]].

![O M1 aprovado pelo dono em 03/10/2026](../design/fotos/m1/prancha-m1.png)
![Os refinamentos do M1d, 03/10/2026](../design/fotos/m1d/prancha-m1d.png)
![O ermo sem as lajotas (M1g), antes e depois, do mesmo ponto](../design/fotos/m1g/antes-e-depois.png)

## Como funciona

### Quem escreve o quê
- **`lab/gera_terra.py` escreve TODO o JSON de mundo.** São o preset, o terreno, o relevo, os
  biomas, as árvores, as crateras, os espinhos, os lagos e a ravina, lidos do jogo 1.20.1 e
  alterados. ⚠ Não se editam à mão: muda-se o gerador e roda de novo.
- **`lab/gera_texturas.py` escreve as texturas** (arte nossa, por código: memória
  [[arte-texturas-e-modelos]]).
- **`lab/analisa_biomas.py` mede o tamanho dos biomas** como o jogador sente.
- **O resto é feito à mão:** a aparência dos blocos, loot, receita, tags, nomes e o código Java.

### O tipo de mundo
- `data/minecraft/worldgen/world_preset/normal.json` **sobrescreve o mundo padrão do jogo**: criar
  mundo na tela, ou um servidor com level-type padrão, já gera o Devils Den. Na tela, o tipo
  aparece como "Devils Den".
- O `MundoEstavelMixin` faz o jogo tratar esse mundo como estável. Sem ele, o jogo pede backup a
  cada abertura ([[../aprendizados/biomas-proprios-viram-experimental]]).

### Sem água comum
- O terreno (`noise_settings/ermo.json`) tem o nível do mar em -64, o fluido padrão é o ar, e não
  há reservas de água subterrâneas.
- Nenhum bioma tem feature que ponha água comum.
- **Medido:** **0 blocos de água comum** em 1.024×1.024 blocos, em todas as rodadas de 03/10/2026
  (M1a a M1e). Desde o M1d, a contagem é feita pelo nome do fluido, porque as águas novas são da
  família "água" ([[../aprendizados/fluido-na-familia-agua-herda-tudo]]).
- Um balde de água comum achado no loot funciona normalmente ([[agua-nao-gerada]]).

### O relevo
- O relevo do jogo é achatado em volta das planícies: novo = CENTRO + ACHATAMENTO × (offset −
  CENTRO), com CENTRO -0.45, ACHATAMENTO 0.40 e PICOS 0.30.
- Medido: 94% das colunas entre Y 48 e 79. Os antigos fundos de oceano viram bacias rasas, que
  são o Leito Seco.

### Os biomas

| bioma | o chão (topo) | céu / neblina | extra | área (16×16 km, M1e) |
|---|---|---|---|---|
| Ermo de Pedra | pedra 47%, rocha destruída 32%, cascalho 12%, pedregulho 7% (M1g) | cinza pálido | árvores mortas raras, lagos de lava 1/200 chunks, magma radioativo 1/700 | 31,5% |
| Deserto Queimado | areia queimada sobre arenito | alaranjado | arbustos mortos | 27,4% |
| Leito Seco | lama seca 66%, cascalho 19%, argila 6%, areia 4% | bege | ravinas (5× as do jogo), crateras 1/18, espinhos de rocha 1/14, fósseis | 15,7% |
| Floresta Morta | terra grossa, terra com raízes, cascalho | cinza-esverdeado | árvores mortas (2 a 6 por chunk); poças de água contaminada 1/100 e radioativa 1/200 | 15,5% |
| Terras Vulcânicas | basalto, pedra-negra, magma | vermelho-escuro | magma radioativo 1/7, lava 1/30, cinza no ar, som do Nether | 10,0% |

- **Proporções calibradas** pelo clima medido ([[../aprendizados/calibrar-biomas-pelo-clima-medido]]).
- **Nenhum bioma chove.**
- **O chão do ermo são quatro blocos**: pedra, rocha destruída, cascalho e pedregulho.
  - ⛑ No M1d entrou também a Pedra Lisa do jogo (smooth_stone), que no chão parece piso de lajotas
    claras. Para o dono, "pedra lisa" era a pedra comum ([[nomes-de-blocos-do-dono]]).
  - A Pedra Lisa saiu em 03/10/2026, e a pedra comum ocupou o lugar dela.
  - **Medido na rodada M1g** (1.024×1.024 blocos): 0 blocos de Pedra Lisa; pedra 47,1%, rocha
    destruída 31,8%, cascalho 12,1%, pedregulho 6,5%.
  - Antes e depois, do mesmo ponto: `docs/design/fotos/m1g/antes-e-depois.png`.
- **Os minérios** são os do jogo, menos as bolhas de pedra decorativa perto da superfície. Granito,
  andesito, diorito, carvão e cobre ainda afloram em cerca de 2% do chão do ermo (M1g; decisão
  pendente do dono).

### O tamanho dos biomas
- **O dono pediu:** não trocar de bioma "a cada 15 segundos" andando reto, mas também não passar
  horas no mesmo; e, da torre, ver "cerca de 15 biomas, com repetições".
- **A regra:** `FATOR_BIOMAS` multiplica a frequência dos três ruídos que **escolhem** o bioma
  (temperatura, umidade e uma cópia da erosão). O relevo não muda. O Leito Seco segue as bacias do
  relevo, por isso não encolhe.

| medido com lab/analisa_biomas.py (16×16 km) | fator 1 (o do jogo) | fator 2 | **fator 3 (hoje)** |
|---|---|---|---|
| troca de bioma andando reto (mediana) | 384 blocos, 89 s | 288 blocos, 67 s | **224 blocos, 52 s andando, 40 s correndo** |
| 25% das trocas acontecem em menos de | 160 blocos | 128 blocos | 96 blocos (22 s) |
| manchas vistas da torre, renderização 32 chunks | 4 | 6 | **9 (de 6 a 15)** |
| manchas vistas da torre, 16 chunks | 2 | 3 | 4 |

- **Os dois desejos brigam:** chegar a ~15 manchas na torre exige biomas menores, e então mais de
  um quarto das trocas cairia abaixo de 15 s. A escolha final é do dono.
- **Desde o fator 3, o vulcânico não acompanha mais o relevo acidentado**, porque usa a cópia da
  erosão.

### Os blocos

| bloco (id) | nome | o que faz |
|---|---|---|
| devilsden_terra:areia_queimada | Areia Queimada | cai como areia; família "sand" (cavernas cavam, arbusto morto nasce, vira vidro); pá |
| devilsden_terra:rocha_destruida | Rocha Destruída | parece granito, porém cinza; dura como pedra, picareta; serve no lugar do pedregulho em fornalha e ferramentas de pedra |
| devilsden_terra:tronco_morto | Tronco Morto | tronco em 3 eixos; "logs" (carvão vegetal, combustível); machado; queima |
| devilsden_terra:tabuas_mortas | Tábuas Mortas | 4 por tronco; "planks" (todas as receitas de madeira); queima |

O comportamento vem das tags em `data/minecraft/tags/`.

### Os líquidos (pedido do dono, 03/10/2026)

| líquido | cor | como se comporta | o que faz ao contato (PROVISÓRIO) | onde nasce |
|---|---|---|---|---|
| Água Contaminada | oliva turvo | como água (tag water) | enjoo 8 s e fome 10 s | Floresta Morta, 1 lago a cada 100 chunks |
| Água Radioativa | verde tóxico, brilha (luz 6) | como água (tag water) | veneno 5 s, fraqueza 10 s, enjoo 6 s | Floresta Morta, 1 a cada 200 chunks |
| Magma Radioativo | roxo incandescente, animado | como lava (tag lava): queima, põe fogo | murchar 5 s (além da queimadura) | Terras Vulcânicas 1/7 (maioria); Ermo 1/700 (raro) |
| Lava (do jogo) | laranja | lava | queima | Terras Vulcânicas 1/30; Ermo 1/200 |

- **As classes:** AguaToxica e MagmaToxico estendem a água e a lava do jogo e só trocam a
  identidade (fluido, bloco e balde). O bloco é LiquidoNocivo, que aplica os efeitos a cada meio
  segundo em quem estiver dentro.
- **Os efeitos são do próprio jogo**, no lugar da radiação e das doenças, que ainda não existem. O
  mod de Radiação (M5) assume a radiação depois. Os fluidos radioativos já estão na tag
  `devilsden_terra:radioativo` para isso.
- **Não potáveis:** o `GarrafaNaoPotavelMixin` impede que as duas águas encham frasco. Sem ele,
  dariam um frasco de água limpa.
- **Sem fonte infinita:** água ruim não se cultiva. Foi decisão do agente, que o dono confirma.
- **Os três têm balde,** na aba de ferramentas do criativo. O balde é o do jogo, referenciado pelo
  nome; o líquido é uma camada nossa.
- **Na tela:** as águas usam a textura da água do jogo tingida (`SimpleFluidRenderHandler.coloredWater`);
  o magma tem textura nossa, animada (20 e 16 quadros).

### O leito seco destruído
- **Ravina própria:** `configured_carver/ravina_leito.json` é o canyon do jogo com probabilidade
  0,05 (5×) e mais largo.
- **Cratera:** uma tigela de 4 a 9 blocos de raio, com borda de cascalho, rocha destruída, lama e
  pedregulho, e pedaços soltos em volta. São cicatrizes do terreno, não as crateras das bombas,
  que são do M5.
- **EspinhoDeRocha:** 1 a 3 placas finas e inclinadas para o mesmo lado (a mesma "colisão"), de 5 a
  10 blocos, de rocha destruída, pedra e tufo, com lama na base.

### As árvores mortas e o "nenhum mob comum"
- **ArvoreMorta:** tronco de 4 a 8 blocos, às vezes torto, com galhos secos e nenhuma folha; um
  quarto delas é toco.
- **SemMobsComunsMixin:** desliga phantom, patrulha, gato, cerco e mercador nos mundos com este
  terreno ([[sem-mobs-comuns]]). Medido: 0 mobs nas rodadas M1d e M1e.

## Onde quebra, e como se percebe

- **Aviso experimental ou backup ao abrir:** o terreno deixou de ser o `devilsden_terra:ermo`.
- **"Água" aparecendo na contagem:** veja o campo `fluidos` do contagem.json. A água comum é só
  minecraft:water e minecraft:flowing_water.
- **Frasco enchendo nas águas novas:** o GarrafaNaoPotavelMixin deixou de aplicar.
- **Debaixo do magma radioativo, a neblina é laranja:** o jogo decide a neblina pela tag lava.
  Conhecido.
- **Poça rara que não aparece em foto:** use `/dd ir_fluido` a partir da Floresta Morta, com
  `sincronizar` ([[../aprendizados/comando-do-roteiro-so-envia]]).

## O que conferir antes de mexer

- **Mudar ou apagar um id** de bioma, bloco ou fluido quebra os mundos existentes ([[ids-em-portugues]]).
- **Raridades e tamanhos** ficam todos em `lab/gera_terra.py`, com o porquê de cada número.
- **Bioma novo:** precisa de entrada em `fonte_de_biomas()`, `calibrar()`, `analisa_biomas.py`, na
  regra de superfície e nas cores do mapa (Cores.java).

Vizinhos: [[00-mapa]] · [[05-ferramentas-de-teste]] · [[04-os-mods-do-pack]]   Origem: [[agua-nao-gerada]] · [[sem-mobs-comuns]] · [[liquidos-do-ermo]] · [[ambientacao-e-a-base]]
