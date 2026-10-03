---
title: O chão do mundo — o mod Terra (tipo de mundo, sem água, relevo, biomas, blocos, árvores mortas)
atualizado: 03/10/2026
cobre: mods/terra (DevilsDenTerra, BlocosTerra, ArvoreMorta, MundoEstavelMixin, SemMobsComunsMixin, os JSON de data/ e assets/), lab/gera_terra.py e lab/gera_texturas.py
---

# O chão do mundo (mod Terra)

## O que é

O mod `devilsden_terra` troca o overworld inteiro pelo mundo do Devils Den:
- **nunca há água gerada** e o relevo é plano;
- são **5 biomas próprios**, sem nenhum mob comum;
- os blocos novos são areia queimada, tronco morto e tábuas mortas, e há árvores mortas.

O Nether e o End continuam os do jogo. O pedido do dono está em
[[../design/01-capitulo-1-ambientacao]]; o plano, em [[../design/02-roteiro-capitulo-1]].

![As fotos do M1, tiradas no jogo em 03/10/2026](../design/fotos/m1/prancha-m1.png)

## Como funciona

### Quem escreve o quê
- **`lab/gera_terra.py` escreve TODO o JSON de mundo.** São o preset, o terreno, o relevo, os
  biomas e onde as árvores nascem, lidos do jogo 1.20.1 e alterados. ⚠ Esses JSON não se editam
  à mão: muda-se o gerador e roda de novo (python lab/gera_terra.py).
- **`lab/gera_texturas.py` escreve as texturas** (arte nossa, por código: memória
  [[arte-texturas-e-modelos]]).
- **O resto é feito à mão:** a aparência dos blocos (blockstates e modelos), loot, receita, tags,
  nomes e o código Java.

### O tipo de mundo
- `data/minecraft/worldgen/world_preset/normal.json` **sobrescreve o mundo padrão do jogo**: criar
  mundo na tela, ou um servidor com level-type padrão, já gera o Devils Den.
- Na tela, o tipo aparece como "Devils Den" (chave generator.minecraft.normal nas traduções).
- O `MundoEstavelMixin` faz o jogo tratar esse mundo como estável. Sem ele, o jogo pede backup a
  cada abertura ([[../aprendizados/biomas-proprios-viram-experimental]]).

### Sem água
- **O terreno** (`data/devilsden_terra/worldgen/noise_settings/ermo.json`) tem o nível do mar em
  -64, o fluido padrão é o ar, e não há reservas de água subterrâneas.
- **Nenhum bioma tem feature que ponha água.** Ficam fora: nascentes de água, poço do deserto,
  magma subaquático, discos de areia e argila, e as poças de dripstone.
- **Medido:** **0 blocos de água** em três rodadas de 1.024×1.024 blocos (M1a, M1b e M1c, em
  03/10/2026). A lava continua: cerca de 73 mil blocos por rodada, em lagos subterrâneos e
  nascentes.
- Um balde de água achado no loot funciona normalmente ([[agua-nao-gerada]]).

### O relevo
- O relevo do jogo é achatado em volta da altura das planícies:
  novo = CENTRO + ACHATAMENTO × (offset do jogo − CENTRO), com CENTRO -0.45 e ACHATAMENTO 0.40.
- Os picos ficam com 30% da força (PICOS).
- As funções ficam em `data/devilsden_terra/worldgen/density_function/ermo/`.
- **Medido (M1c):**
  - 94% das colunas estão entre Y 48 e 79, e o ponto mais alto fica em Y 106;
  - cânions descem até Y -47;
  - os antigos fundos de oceano viraram bacias rasas, que são o Leito Seco.

### Os biomas

| bioma | o chão | céu / neblina | extra | área (16×16 km) |
|---|---|---|---|---|
| Ermo de Pedra | pedra, com manchas de pedregulho, cascalho e andesito | cinza pálido | árvores mortas raras, arbustos mortos, cinza no ar (pouca) | 35,4% |
| Deserto Queimado | areia queimada (camadas) sobre arenito | alaranjado | arbustos mortos | 24,0% |
| Leito Seco | lama seca, com manchas de argila, cascalho e areia | bege | fósseis no subsolo, arbustos mortos | 15,6% |
| Floresta Morta | terra grossa, com manchas de terra com raízes e cascalho | cinza-esverdeado | árvores mortas (2 a 6 por chunk), arbustos mortos, cinza no ar | 16,9% |
| Terras Vulcânicas | basalto, com manchas de pedra-negra e magma | vermelho-escuro | lagos de lava na superfície, muita cinza no ar, som de ambiente do Nether | 8,1% |

- **Proporções calibradas** pelo clima medido no jogo
  ([[../aprendizados/calibrar-biomas-pelo-clima-medido]]). Os cinco ficam a no máximo 544 m do
  início do mundo.
- **Nenhum bioma chove** (has_precipitation falso).
- Os minérios do subsolo são os do jogo, menos as bolhas de pedra decorativa perto da superfície.

### Os blocos

| bloco (id) | nome | o que faz |
|---|---|---|
| devilsden_terra:areia_queimada | Areia Queimada | cai como areia; é da família "sand" (cavernas cavam, arbusto morto nasce, vira vidro no forno); pá |
| devilsden_terra:tronco_morto | Tronco Morto | tronco em 3 eixos; é "logs" (carvão vegetal, combustível); machado; queima |
| devilsden_terra:tabuas_mortas | Tábuas Mortas | 4 por tronco na bancada; é "planks" (gravetos, bancada, baú, ferramentas…); queima |

O comportamento vem das tags em `data/minecraft/tags/`. A areia queimada e o tronco aparecem na
aba de blocos naturais do modo criativo; o tronco e as tábuas, na de construção.

### As árvores mortas
- A classe ArvoreMorta põe um tronco de 4 a 8 blocos, às vezes torto, com galhos secos de 1 a 3
  blocos, sem nenhuma folha. Um quarto delas é só um toco.
- Medido no M1b: **451 blocos de tronco morto** num quadrado de 1 km² sem floresta, só das árvores
  raras do ermo.

### Nenhum mob comum
- Os biomas têm a lista de spawns vazia.
- O `SemMobsComunsMixin` desliga, só nos mundos com este terreno, os cinco geradores de fora dos
  biomas: phantom, patrulha, gato, cerco a vila e mercador ([[sem-mobs-comuns]]).
- Medido nas rodadas: a única entidade na área era bloco caindo (falling_block, 5 a 12), que não é
  mob.

## Onde quebra, e como se percebe

- **Aviso experimental ou tela de backup**: o terreno deixou de ser o `devilsden_terra:ermo`, ou o
  mixin não aplicou (o jogo nem abriria, porque o mixin é obrigatório).
- **Água aparecendo**: uma feature, estrutura ou processador novo trouxe água. A contagem do
  `/dd mapa` acusa.
- **Bioma raro demais ou longe demais**: recalibrar.
- **Manchas de granito, diorito e cobre na pedra do ermo**: são as bolhas mais fundas aflorando nos
  pontos baixos, cerca de 0,4% da superfície no M1c. Conhecido e não resolvido; a decisão é do dono.
- **"Can't keep up" no log durante o /dd mapa**: normal, é o servidor gerando 4.096 chunks.

## O que conferir antes de mexer

- **Mudar ou apagar um id de bioma ou de bloco** quebra os mundos que já existem
  ([[ids-em-portugues]]).
- **Mudar o relevo** não muda a proporção dos biomas, porque o clima é outro ruído. Mudar os
  limites ou o ALVO muda, e então é preciso recalibrar.
- **Bioma novo:** precisa de entrada em `fonte_de_biomas()`, em `calibrar()`, na regra de
  superfície e nas cores fixas do mapa (Cores.java, no mod dev).

Vizinhos: [[00-mapa]] · [[05-ferramentas-de-teste]] · [[04-os-mods-do-pack]]   Origem: [[agua-nao-gerada]] · [[sem-mobs-comuns]] · [[ambientacao-e-a-base]]
