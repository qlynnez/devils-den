---
title: O chão do mundo — o mod Terra (tipo de mundo, sem água, relevo, biomas, blocos, líquidos, árvores mortas)
atualizado: 26/11/2026
cobre: mods/terra (DevilsDenTerra, BlocosTerra, ArvoreMorta, Cratera, EspinhoDeRocha, TerrenoReservado, os pacotes fluido e vulcao, os mixins MundoEstavel, SemMobsComuns, SemArmadilhaDoRaio, GarrafaNaoPotavel, NetherDesligado e ServidorSemNether, os JSON de data/ e assets/), lab/gera_terra.py, lab/gera_texturas.py e lab/analisa_biomas.py; desde 22/11/2026, o piso do factor do relevo (a B1 dos ajustes da Alpha), o RelevoDoErmoTest e lab/varre_flutuantes.py; desde 26/11/2026 (a J1 dos ajustes da Alpha), a tela de criar mundo só com o Devils Den (as tags world_preset) e onde o jogador nasce pela dificuldade (o NascerPelaDificuldadeMixin, o NascerDoMundo e o pacote nascer das Ruínas)
---

# O chão do mundo (mod Terra)

## O que é

O mod `devilsden_terra` troca o overworld inteiro pelo mundo do Devils Den:
- **nunca há água comum gerada** e o relevo é plano, menos nos vulcões;
- são **5 biomas próprios**, sem nenhum mob comum e **sem nenhum minério**;
- os blocos novos são areia queimada, rocha destruída, tronco morto, tábuas mortas e os do vulcão
  (escória radioativa, fogo radioativo, respiradouro, bomba de lava);
- há **quatro líquidos novos** (água contaminada, água radioativa, magma radioativo e a lava
  passageira das erupções) e árvores mortas;
- o bioma vulcânico, o mais raro, tem um **vulcão** de 100 blocos no centro, com crateras de lava
  que entram em erupção.

O End continua o do jogo (sem fortaleza, não há como chegar lá). **O Nether está desligado**
(decisão do dono, 03/10/2026): nenhum portal acende (NetherDesligadoMixin) e o servidor diz que
o Nether está fechado, como o allow-nether=false (ServidorSemNetherMixin). Medido no M2: um portal
de obsidiana com fogo dentro deu 0 blocos de portal. O pedido do dono está em
[[../design/01-capitulo-1-ambientacao]]; o plano, em [[../design/02-roteiro-capitulo-1]].

![O M1 aprovado pelo dono em 03/10/2026](../design/fotos/m1/prancha-m1.png)
![Os refinamentos do M1d, 03/10/2026](../design/fotos/m1d/prancha-m1d.png)
![O ermo sem as lajotas (M1g), antes e depois, do mesmo ponto](../design/fotos/m1g/antes-e-depois.png)
![O vulcão e a proporção nova dos biomas (M1h)](../design/fotos/m1h/prancha-m1h.png)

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
- **A tela mostra só o Devils Den** (a Q49 b do dono, 22/11/2026: "a tela deve mostrar só o mundo do Devils Den"; a J1, 26/11/2026).
  A tela de criar mundo monta a lista dos tipos pelas tags `data/minecraft/tags/worldgen/world_preset/normal.json` e `extended.json`
  (a `extended` com o Alt). As duas, gravadas pelo `tags_da_tela()` do `lab/gera_terra.py`, têm `"replace": true` e só o
  `minecraft:normal`: o botão do tipo de mundo fica com um só (o Devils Den) e o Personalizar fica inativo (o tipo normal não tem
  editor). O preset flat CONTINUA existindo: o servidor de GameTest o pede pelo nome (o Superplano dele), e o `level-type` do
  `server.properties` ainda pode pedir outro tipo no servidor dedicado. O Baú bônus segue sem efeito (o `bonus_chest.json` é `no_op`).

### Onde o jogador nasce (a J1 dos ajustes da Alpha, 26/11/2026)
O pedido do dono, depois de jogar a Alpha 0.2.0 (22/11/2026, `docs/design/04-ajustes-da-alpha.md`): "eu praticamente fiquei andando
dois dias seguidos até conseguir encontrar uma cidade". O jogo escolhia o ponto perto de (0,0), pelo clima, e as grades das Ruínas não
garantem cidade ali (a metrópole mais perto fica, na mediana, a 4,0 km; o escopo, G1). Agora:

| a dificuldade na criação | onde nasce |
|---|---|
| Hardcore | o meio do nada: um ponto do anel de 2 a 10 km da origem, pela semente, longe de tudo |
| Difícil | a vila mais perto da origem: a praça ou a calçada em volta |
| Normal e Fácil | a metrópole mais perto da origem (a "cidade grande"): a calçada de uma rua do miolo |
| Pacífico | como o Fácil (o padrão do integrador) |

O Fácil vai para o centro da megalópole quando ela existir (a rota nova, em espera): muda uma linha, o `OndeONascer.alvo`.

![O 1º olhar na semente do dono: hoje (o ermo) e em cada modo, às 6h e ao meio-dia (a J1, 27/11/2026)](../design/estudos/alpha-jogavel/ajustes-22-11/j1-nascer-semente-b.jpg)

- **O gancho** (a Terra): o `NascerPelaDificuldadeMixin` entra no HEAD do `MinecraftServer.setInitialSpawn`, que o jogo só chama no
  mundo NOVO (um save existente nunca passa por ali), e só age no mundo do Devils Den (o `ehMundoDevilsDen`), fora do mundo de
  depuração. Ele chama a escolha do `NascerDoMundo`, que as Ruínas inscrevem no `onInitialize` (a Terra não enxerga as Ruínas, como no
  `TerrenoReservado`). A escolha nula, ausente ou com erro deixa o caminho do jogo. O ponto vai para o `level.dat` (o `setSpawn` com os
  pés e o ângulo) e a regra `spawnRadius` vai a 0, só se estava no padrão (10): sem isso, o jogo espalha o jogador por 10 blocos e,
  em cada coluna, o põe no bloco mais alto (o telhado, o topo do poste). Com 0, o 1º nascer e todo renascer sem cama caem no ponto.
- **Os alvos, pela conta** (o `OndeONascer`, nas Ruínas): a metrópole e a vila mais perto de (0,0), pelas células em anéis (6.144 e
  2.048), com a parada exata ([[../aprendizados/a-busca-larga-ve-so-o-meio]]: o `metropolePerto` de 3 × 3 células falha em ~1 de 300
  mundos), e o 2º alvo de cada tipo. O mapa é lido pelo `Rodovias.de(level)` (o `SalDosPovoados`), a mesma entrada do jogo, e pelo
  CENTRO, nunca pelo raio (os assentamentos maiores da J2 entram sozinhos).
- **O ponto no miolo:** pela semente da cidade, um ponto sorteado de 30 (fora da rotatória) a 1/3 do raio do centro da metrópole, ou
  de 3 (fora do monumento) a 1/3 do raio da vila, levado à calçada da rua mais perto. O centro exato fica fora ("nada com cara de
  padrão"): cada mundo começa num lugar. Os pés que a conta espera em cada coluna saem da mesma conta da `Estrada` (o `Leito.em` e o
  `Leito.topoDaCalcada`); na vila, também a praça (o piso dela + 1). A calçada com a LAJE de cima fica fora: a laje não tem a face de
  cima cheia, e o jogo poria os pés dentro dela. Servem a calçada sem a laje e a de meio bloco (a calçada inteira).
- **O Hardcore** (o `LongeDeTudo`): os pontos do anel são recusados no vulcão, a menos de 1.000 da borda de uma vila ou metrópole, a
  menos de 200 da borda de uma ruína, a menos de 300 de rodovia, rua ou trilho, e a menos de 200 de outro sítio (as plantas de perto,
  as quedas de avião e as reservas do `TerrenoReservado`). As cidades e as ruínas são varridas pelas 3 × 3 células em volta do ponto,
  pelo centro e sem raio fixo: cobrem qualquer raio até 1.048 (a cidade) e 440 (a ruína).
- **O ponto seguro, no mundo** (o `LugarSeguro`; [[../aprendizados/a-conta-nao-e-o-mundo]]): o chunk do candidato é gerado na hora e
  a busca anda em espiral (até 8 blocos, até 48 colunas testadas). A coluna serve se:
  - o bloco mais alto não-ar é o apoio, com a face de cima cheia e sem líquido (o céu à vista nos pés, pela altura do
    `WORLD_SURFACE`, sem depender da luz do chunk recém-gerado);
  - os 3 blocos embaixo são cubos cheios (tira a ponte, o telhado, a boca do metrô e o buraco);
  - os pés batem com a conta; no ermo, o 7 × 7 em volta fica a ±2;
  - no 5 × 5, de 3 abaixo do apoio até a cabeça, não há líquido, magma, fogo, fogueira, cacto nem bloco do vulcão (os 3 de baixo
    pegam a beira do lago de lava, 2 abaixo numa coluna vizinha que o 7 × 7 aceita).

  Sem coluna, vem o próximo candidato (até 6), depois o 2º alvo e, por fim, o caminho do jogo.
- **A linha `[nascer]`** no log diz o modo, o alvo (o centro, o raio, a distância), o ponto, as recusas por motivo, os chunks lidos e
  o tempo da escolha. O "Time elapsed" do jogo mede só os 441 chunks de DEPOIS dela. A linha fica salva no mundo
  (`data/devilsden_nascer.dat`), e o `/dd nascer` a mostra ([[05-ferramentas-de-teste]]).
- **O 1º olhar** (a proposta da frente, o pedido 3.7): na cidade, o ângulo gravado com o ponto olha AO LONGO DA RUA da coluna, para o
  lado do centro (o `OndeONascer.yawNaCidade`; na praça da vila, para o monumento), e na 1ª entrada do jogador (sem tempo de jogo,
  parado no ponto) o olhar vira para lá. O jogo sempre põe o 1º olhar para o sul. Olhar direto para o centro deu na parede do prédio
  da frente, a 2 blocos, na 1ª rodada (26/11/2026, a semente do dono, o Normal): na cidade densa, só a rua tem vista.
- **Medido** (28/11/2026, 00:30 a 00:37, a máquina sozinha, os roteiros `j1-*`): criar o mundo até o jogador entrar levou 34 s (a
  semente 20261003) e 32 s (a do dono) no nascer de hoje, e 38 s e 40 s na metrópole: +4 a +8 s (o escopo estimava +8 a +25 s). A escolha
  (16,3 s e 18,7 s: a planta da cidade, o nascimento do Rodovias e dos sítios do mundo e os chunks lidos; a divisão não foi medida) toma
  o lugar do caminho do jogo, que levava 13 a 15 s (o clima e a geração dos chunks da espiral perto da origem, que também faz nascer o
  Rodovias e os sítios: a vila, sem planta de metrópole, levou 11,7 e 14,4 s); os 441 chunks da cidade levam 15,4 a 15,7 s, contra 10,1 a
  11,6 s no ermo. Com a máquina dividida com outras frentes (27/11/2026),
  a escolha foi de 11,7 s (a vila) a 35 s (a metrópole). Nas duas sementes, o 1º candidato serviu, sem nenhuma coluna recusada na
  cidade; no Hardcore, 25 colunas recusadas (o chão acidentado) e 38 (34 do chão acidentado e 4 do oco) antes da boa.
- **Uma vez só:** o lugar é escolhido na criação. Mudar a dificuldade depois (o menu, o `/difficulty`, o `server.properties`) não o
  move.
- **As rodadas do integrador:** o passo `mundo NOME SEMENTE [dificuldade]` do roteiro cria o mundo na dificuldade pedida (o `hardcore`
  é a Sobrevivência no Difícil com o hardcore). Sem a dificuldade, o mundo de antes (o Criativo no Normal) pede o nascer do jogo ao
  mod dev (a `ChaveDoRoteiro`, no LOAD do mundo principal, antes do `setInitialSpawn`): nenhum roteiro antigo muda de lugar.
- **O servidor dedicado:** a dificuldade e o hardcore do `server.properties` valem na criação do mundo. O `spawn-protection` (padrão
  16) impede quem não é operador de abrir os móveis com loot num quadrado de 33 × 33 em volta do ponto, agora no meio da cidade: o
  guia do servidor recomenda `spawn-protection=0`.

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
  são o Leito Seco. Conferido em 22/11/2026 com o piso do factor (abaixo), pelo terreno simulado na mesma área do M1 (1.024 × 1.024,
  a semente 20261003, sem as cavernas): de 94,9% para 95,1%.
- **O piso do factor** (desde 22/11/2026, a frente B1 dos ajustes da Alpha; o dono: "mostra alguns blocos do solo flutuando e isso
  precisa ser ajustado" e, depois do escopo, "Pode alisar"; a lição [[../aprendizados/o-factor-baixo-solta-o-chao]]):
  - **O porquê.** O `factor` do jogo diz quanto a densidade do terreno cai por bloco acima do chão. Nas zonas "estilhaçadas" do jogo
    (o windswept savanna) ele vale 0,625: a densidade cai só 0,0049 por bloco, e o ruído 3D (o `base_3d_noise`, até ~1) vence a mais
    de 100 blocos de altura. Saíam ilhas de lama seca soltas no céu. O print do dono (17:30:43) é a lente de 47 blocos a 120 a 140
    blocos acima do chão, em (−2857..−2855, 182..186, 568..576), com o L de 4 blocos logo abaixo.
  - **Como.** O `density_function/ermo/factor.json` é `max(FATOR_MINIMO, minecraft:overworld/factor)`, com `FATOR_MINIMO` 3,5
    (`lab/gera_terra.py`). O `sloped_cheese` e a superfície preliminar do roteador (o `initial_density_without_jaggedness`) leem
    ele.
  - **As travas.** Antes de gravar, o gerador confere os JSON de mundo do mod (o `conferir_relevo`). Cada função do relevo do jogo
    só pode aparecer no lugar dela: o factor só no `ermo/factor.json`, o offset e a jaggedness só nas nossas cópias, e o depth e o
    sloped_cheese do jogo em lugar nenhum, porque citar um deles traz de volta o factor sem o piso e o relevo sem o achatamento. O
    terreno (o `final_density`, pelo `ermo/sloped_cheese`) e a superfície preliminar têm de ler o nosso factor. Se não, o gerador para
    sem gravar nada. O `RelevoDoErmoTest` (mods/terra/src/test) confere o mesmo no build, com o piso de 3,5, e prova que pega as 4
    voltas (o roteador com o sloped_cheese do jogo, a superfície preliminar e o sloped_cheese do mod com o factor do jogo, uma função
    nova com o depth do jogo). Desde a revisão da junção 30: antes, a trava só procurava o texto do factor.
  - **O que muda no mundo.** Só os chunks novos, em 8,0% do mapa (as zonas de factor < 3,5); as de 0,625, as que soltavam o chão
    alto, são ~0,35% dele.
    - **O relevo.** Os pináculos, os arcos e os beirais viram morros. O offset (a altura média do relevo) não muda, mas a altura real
      cai onde havia os pináculos. Na área medida, nas zonas de factor < 0,8, o topo médio foi de Y 74,1 para 68,8 e o p95 de 121 para
      78; nas de factor ≥ 3,5, ficou igual (os saves da prova, abaixo).
    - **A pedra no fundo das covas.** O roteador também lê o piso, e a superfície preliminar dele (o `initial_density_without_jaggedness`)
      sobe nas zonas de factor baixo. O fundo das covas e das bacias mais fundas fica abaixo dela e perde a regra de superfície (o
      `above_preliminary_surface`): mostra pedra crua no lugar da areia queimada ou da lama seca, como no resto do mapa. Na área
      medida, a pedra no topo foi de 16.195 para 17.165 colunas (+6%), e 92% das colunas novas estão em factor < 3,5 (o resto vaza
      pela interpolação nos cantos do chunk). O formato do chão não depende disso: os flutuantes saem só pelo `sloped_cheese`.
      ⚑ **Decisão do dono** (o integrador a leva a ele, 22/11/2026): se ele não quiser a pedra, o roteador volta ao factor do jogo e
      o piso fica só no `sloped_cheese`.
    - **O vulcão.** O lugar dele sai só da semente, sem olhar o factor. Na semente do dono, 4 dos 64 vulcões de 32 × 32 km (~6%) têm o
      platô em factor < 3,5. Neles o piso alisa também o topo, e o pico desce até ~20 blocos (simulado: em (5288, 9345), de Y 202 para
      182). Os outros, como os 2 medidos (o do M1h e o mais perto da área da B1, em (−1885, 2391)), ficam com o topo igual. Só ~10%
      da encosta, onde o factor é < 3,5, fica mais lisa.
  - **A medida que escolheu o 3,5.** O `sloped_cheese` do mod simulado em blocos (as células 4 × 8 × 4, sem as cavernas e sem o
    vulcão), com o ruído do 1.20.1 refeito em Python (o escopo da B1; os scripts e os resultados guardados em
    `C:\Users\pedro\.devilsden-build\arquivo-alpha\b1-medida-do-piso\`). Foram 2 sorteios de 240 áreas de 160 × 160 da semente do
    dono, por faixa do factor, pesadas pela fração de cada faixa no mapa. Contam os pedaços sem ligação com o chão pelas 6 faces, por
    100 km², nas faixas onde o piso age (o factor < 3,95):

| piso | o mapa mudado | os pedaços com vão ≥ 20 (sorteio 1 / 2) | os rente ao chão, vão < 20 (1 / 2) | o topo mais alto (1 / 2) |
|---|---|---|---|---|
| o do jogo | 0 | 44 / 48 (7.015 / 8.828 blocos) | 101 / 128 | Y 193 / 192 |
| 2,0 | 2,7% | 8 / 3 | 78 / 92 | Y 113 / 110 |
| 2,67 | 3,1% | 0 / 0 | 47 / 71 | Y 113 / 98 |
| 3,0 | 5,8% | 0,5 / 0 (1 bloco) | 59 / 64 | Y 112 / 98 |
| 3,25 | 7,0% | 0 / 0 | 52 / 45 | Y 120 / 97 |
| **3,5** | **8,0%** | **0 / 0** | **37 / 30** | **Y 98 / 97** |
| 3,6 | 8,4% | 0 / 0 | 28 / 25 | Y 97 / 97 |
| 3,75 | 9,1% | 0 / 0 | 39 / 24 | Y 97 / 104 |
| 3,95 | 10,0% | 0 / 0 | 40 / 32 | Y 96 / 98 |
| 4,69 | 46,9% | 0 / 0 | 19 / 3 | Y 82 / 82 |

  - De 2,67 a 3,95, só o 3,0 deixou pedaço com vão ≥ 20 (0,5 por 100 km², num dos 2 sorteios); o 3,5 zera nos dois. Nem essa curva
    nem a dos rente ao chão é monótona (o 3,95 deixa mais rente ao chão que o 3,6), porque um piso mais alto corta o pescoço de um
    pináculo e solta a cabeça. O 3,5 fica entre os que deixam menos e muda os ~8% que
    o dono aceitou. O 3,6 deixaria um pouco menos, em troca de 0,4% a mais do mapa: a escolha do 3,5 é **proposta do agente**. Acima
    de 3,95, o piso muda 47% do mapa (o 3,95 é o factor de um terço dele).
  - **Medido no jogo** (22/11/2026). O roteiro `ajuste-b1-flutuantes`, num mundo novo com a semente do dono: o `/dd mapa` de 768 ×
    768 em volta de (−3040, 850), com 23% da área em factor < 3,5. A varredura é `python lab/varre_flutuantes.py <save> --caixa
    -3424 464 -2657 1231`, no ANTES (o código do main) e no DEPOIS (com o piso):

| a área medida | os pedaços de terreno com vão ≥ 20 | na trava (ALTO ou ILHA) | o topo | as colunas entre Y 48 e 79 |
|---|---|---|---|---|
| ANTES | 17 (1.245 blocos) | 14 (1.473 blocos): 11 ALTOS e 8 ILHAS (5 são as duas): a ilha de 1.111 em (−2736..−2719, 87..106, 892..902), a lente do print, o L, a ilha de 158... | Y 186 | 93,8% |
| DEPOIS | 6 (14 blocos) | **0** (o `--zero` sai com 0) | Y 92 | 97,2% |

  - **A trava** (o `--zero`) conta os pedaços de terreno de duas espécies. O ALTO tem vão ≥ 20 e o fundo 8 ou mais acima do chão em
    volta: é a ilha no céu. A ILHA tem 10 blocos ou mais, vão ≥ 8 e o fundo 4 ou mais acima do chão em volta: é a ilha baixa ou a
    cabeça de pináculo solta, como a de 158 blocos em (−3364..−3356, 77..88, 1123..1129), com vão 17. A ILHA entrou na revisão da
    junção 30: a trava só dos ALTOS deixava passar a de 158 (na caixa só dela, `--caixa -3370 1118 -3350 1135`, saía 0; agora sai 1).
    No save do dono inteiro, a ILHA pega as 11 ilhas do ruído das zonas do piso e só 4 pedaços das outras zonas; sem o "acima ≥ 4",
    pegaria 18 destes (as tampas das ravinas, a pedra dentro das cavernas). ⚠ A trava vale na área do roteiro: no save do dono
    inteiro, ela acha também 38 pedaços das zonas onde o piso não age (36 ALTOS pequenos, como os degraus de cascalho dos espinhos de
    rocha), que são das outras fontes (a lista do depois da B1).
  - Os 6 pedaços com vão ≥ 20 que ficam (14 blocos) são os mesmos do ANTES que estão fora da trava: ficam no nível do chão em volta ou
    abaixo dele, em factor 5 ou mais. Não são do relevo: são de outras fontes (a lista do depois da B1). Todos os pedaços soltos de
    terreno da área foram de 316 (2.154 blocos) para 285 (596 blocos). O mundo novo do ANTES repete o save do dono: os mesmos 17
    pedaços com vão ≥ 20, nos mesmos lugares. O espigão da ruína da B2, em (−3043, 906), vira morro: o topo das colunas em volta
    passou de Y 100–133 para Y 62–83, e a ruína dali muda junto: na prova B1 + B2 (23/11/2026), as duas casas do print ficaram
    assentadas no morro baixo ([[08-cidades-e-estradas#A ruína no morro (a B2 dos ajustes da Alpha, 22/11/2026)]]).

![O print do dono ANTES e DEPOIS do piso do factor](../design/estudos/alpha-jogavel/ajustes-22-11/b1-print-antes-depois.jpg)
![As ilhas ANTES e DEPOIS do piso do factor](../design/estudos/alpha-jogavel/ajustes-22-11/b1-ilhas-antes-depois.jpg)

### Os biomas

| bioma | o chão (topo) | céu / neblina | extra | área (33×33 km, M1h) | pedido do dono |
|---|---|---|---|---|---|
| Leito Seco | lama seca, cascalho e areia (medido no M1h, com a argila: lama seca 66%, cascalho 19%, argila 6%, areia 4%). ⚑ Sem argila desde 07/10/2026, a pedido do dono ("quebram a paleta de cores"): as manchas dela viraram lama seca, cascalho ou areia, pelo ruído; as porcentagens novas, a medir | bege | ravinas (5× as do jogo), crateras 1/18, espinhos de rocha 1/14, fósseis sem minério | 41,6% | 40% |
| Deserto Queimado | areia queimada sobre arenito | alaranjado | arbustos mortos | 20,2% | 20% |
| Ermo de Pedra | pedra 47%, rocha destruída 32%, cascalho 12%, pedregulho 7% (M1g) | cinza pálido | árvores mortas raras, lagos de lava 1/200 chunks, magma radioativo 1/700 | 18,8% | 20% |
| Floresta Morta | terra grossa, terra com raízes, cascalho | cinza-esverdeado | árvores mortas (2 a 6 por chunk); poças de água contaminada 1/100 e radioativa 1/200 | 14,3% | 15% |
| Terras Vulcânicas | basalto 61%, pedra-negra 32%, magma, escória radioativa | vermelho-escuro | o VULCÃO (abaixo); magma radioativo 1/7, lava 1/30, cinza no ar, som do Nether | 5,1% | 5% |

- **Os quatro primeiros saem do clima**, calibrado pelo clima medido
  ([[../aprendizados/calibrar-biomas-pelo-clima-medido]]): leito seco abaixo de uma
  continentalidade; acima, deserto (quente), floresta (fria e úmida) ou ermo (fria e seca).
- **O vulcânico sai da geometria:** uma região de ~1 km em volta de cada vulcão
  ([[../aprendizados/bioma-por-geometria-pela-temperatura]]).
- **A Terra gera os biomas sem chuva.** Quem liga a chuva ácida na Floresta Morta e no Leito Seco
  é o mod Atmosfera, pelas tags ([[07-a-atmosfera]]): sem ele, nada chove.
- **O chão do ermo são quatro blocos**: pedra, rocha destruída, cascalho e pedregulho.
  - ⛑ No M1d entrou também a Pedra Lisa do jogo (smooth_stone), que no chão parece piso de lajotas
    claras. Para o dono, "pedra lisa" era a pedra comum ([[nomes-de-blocos-do-dono]]).
  - A Pedra Lisa saiu em 03/10/2026, e a pedra comum ocupou o lugar dela.
  - **Medido na rodada M1g** (1.024×1.024 blocos): 0 blocos de Pedra Lisa; pedra 47,1%, rocha
    destruída 31,8%, cascalho 12,1%, pedregulho 6,5%.
  - Antes e depois, do mesmo ponto: `docs/design/fotos/m1g/antes-e-depois.png`.

### Sem minérios (pedido do dono, 03/10/2026)
- "Por enquanto, elimine 100% dos minérios do jogo": a lógica de minério do dono vem depois
  ([[sem-minerios-por-enquanto]]).
- **O que saiu:**
  - todas as features "ore_*" (carvão, ferro, ouro, redstone, diamante, lápis, cobre e as bolhas de
    granito, diorito, andesito e tufo);
  - o geodo de ametista;
  - os veios gigantes do terreno (`ore_veins_enabled` falso);
  - o minério grudado nos fósseis (`fossil_superior` e `fossil_inferior`, com o processador
    `sem_minerio`).
- **Medido na rodada M1h**, em 1.200×1.200 blocos em volta do vulcão: **0 blocos de minério**. O
  único bloco da lista que aparece é o tufo (981), que vem dos espinhos de rocha do leito seco.

### O tamanho dos biomas
- **O dono pediu:** não trocar de bioma "a cada 15 segundos" andando reto, mas também não passar
  horas no mesmo; e, da torre, ver "cerca de 15 biomas, com repetições".
- **A regra:** `FATOR_BIOMAS` multiplica a frequência dos três ruídos que **escolhem** o bioma
  (temperatura, umidade e uma cópia da erosão). O relevo não muda. O Leito Seco segue as bacias do
  relevo, por isso não encolhe.

| medido com lab/analisa_biomas.py | fator 1 (o do jogo) | fator 2 | fator 3, proporção antiga | **fator 3 + proporção do M1h (hoje, 33×33 km)** |
|---|---|---|---|---|
| troca de bioma andando reto (mediana) | 384 blocos, 89 s | 288 blocos, 67 s | 224 blocos, 52 s | **224 blocos, 52 s andando, 40 s correndo** |
| 25% das trocas acontecem em menos de | 160 blocos | 128 blocos | 96 blocos | 96 blocos (22 s) |
| manchas vistas da torre, renderização 32 chunks | 4 | 6 | 9 (de 6 a 15) | **8 (de 4 a 13)** |
| manchas vistas da torre, 16 chunks | 2 | 3 | 4 | 4 |

- **Atravessar cada bioma (mediana, M1h):**
  - leito seco 352 blocos (82 s);
  - deserto 320 (74 s);
  - ermo 192 (44 s);
  - floresta 160 (37 s);
  - vulcânico 896 (208 s).
- **A resposta do dono à briga dos dois desejos** (~15 manchas da torre contra trocas de pelo menos
  15 s) foi a escala de raridade: o leito seco é a base, e o vulcânico é raro e grande.

### O vulcão (pedido do dono, 03/10/2026)
O bioma vulcânico é o mais raro (5%), e cada um tem um vulcão de ~100 blocos no centro: a
"assinatura" que o jogador vê ao achar o bioma. O código está em `mods/terra/.../vulcao/`.

- **Onde fica (Vulcoes):**
  - o mundo é dividido em quadrados de 4.096 × 4.096 blocos, com **um vulcão por quadrado**, num
    ponto sorteado pela semente;
  - em volta dele, a região vulcânica: um disco de raio ~520 (de 463 a 577, com a borda
    ondulada), ou seja, ~1 km de diâmetro;
  - a semente chega pelo "sal" de um ruído próprio
    ([[../aprendizados/semente-no-terreno-vem-de-um-ruido]]); as três amostras do ruído ficam no
    `Vulcoes.salDoRuido` (desde 10/10/2026: o SalDosVulcoes do jogo e o teste das Ruínas que refaz o
    sal de uma semente, a caixa do roteiro m4a2-fg, usam a mesma conta: [[12-os-aeroportos]]).
- **O relevo (DensidadeVulcao "altura"):** o cone soma ao offset do terreno. São 100 blocos num
  platô de raio 20, descendo côncavo até o chão em raio 300. Como entra no terreno, cavernas e
  regras de superfície valem nele. Medido: topo em Y 172, com o chão em volta na média Y 77. O piso do factor (22/11/2026) não
  muda o topo dos vulcões com o platô em factor ≥ 3,5 (~94% deles, o do M1h entre eles); nos ~6% com o platô em factor < 3,5,
  alisa também o topo, e o pico desce até ~20 blocos ("O relevo").
- **O bioma (DensidadeVulcao "regiao"):** dentro da região, o roteador põe temperatura 1,5, e só o
  vulcânico aceita temperatura acima de 1,2 ([[../aprendizados/bioma-por-geometria-pela-temperatura]]).
- **As features do bioma:**

| feature | o que é | quanto (medido no M1h) |
|---|---|---|
| Caldeira | no topo: tigela de raio 12 com magma radioativo, borda de pedra-negra e escória com fogo verde; respiradouro de força 3 no fundo | 1 por vulcão |
| CrateraDeLava | redonda, raio 3 a 5 (pequena) ou 6 a 9 (média), borda de basalto e pedra-negra, lava dentro e um respiradouro no fundo; não nasce no topo nem em encosta íngreme | 1 a cada 14 chunks: 124 por vulcão |
| FocoRadioativo | mancha de escória radioativa com fogo verde em parte dela; maior no cone | 1 a cada 20 chunks: 4.590 blocos de escória e 1.848 de fogo por vulcão |

- **As erupções (Respiradouro, Erupcao):**
  - cada respiradouro recebe o tick aleatório do jogo (em média um a cada 68 s, só perto de
    jogador). A chance de erupção por tick é 3% numa cratera (uma a cada ~38 min) e 15% na
    caldeira (uma a cada ~8 min). Perto do vulcão há dezenas de crateras ao alcance;
  - a erupção estoura com som grave e solta lava, fumaça e chamas, visíveis a até 512 blocos. Faz a
    lava subir num borbotão de lava passageira e atira bombas de lava, que viram lava passageira
    onde caem;
  - a lava passageira some sozinha (abaixo). Bomba que cai em líquido devolve o líquido: a cratera
    não seca.
- **A fumaça (FumacaDoVulcao):** a cada meio segundo, quem estiver a até 600 blocos de um vulcão
  carregado recebe fumaça de sinal em três alturas sobre a caldeira. De perto, é uma coluna; a 420
  blocos, quase some.

### Os blocos

| bloco (id) | nome | o que faz |
|---|---|---|
| devilsden_terra:areia_queimada | Areia Queimada | cai como areia; família "sand" (cavernas cavam, arbusto morto nasce, vira vidro); pá |
| devilsden_terra:rocha_destruida | Rocha Destruída | parece granito, porém cinza; dura como pedra, picareta; serve no lugar do pedregulho em fornalha e ferramentas de pedra |
| devilsden_terra:tronco_morto | Tronco Morto | tronco em 3 eixos; "logs" (carvão vegetal, combustível); machado; queima |
| devilsden_terra:tabuas_mortas | Tábuas Mortas | 4 por tronco; "planks" (todas as receitas de madeira); queima |
| devilsden_terra:escoria_radioativa | Escória Radioativa | rocha vulcânica com veios verdes, luz 3, solta pó verde; picareta; a base do fogo verde (tag devilsden_terra:base_do_fogo_radioativo) |
| devilsden_terra:fogo_radioativo | Fogo Radioativo | o fogo verde: como o fogo das almas, só existe na sua base, queima para sempre, não se espalha, luz 12, solta pó verde; sem item |
| devilsden_terra:respiradouro | Respiradouro Vulcânico | fundo das crateras e da caldeira, debaixo da lava; força 1 a 3; as erupções saem dele; sem item nem drop |
| devilsden_terra:bomba_de_lava | Bomba de Lava | o bloco que voa na erupção, com a cara do bloco de magma; vira lava passageira ao cair; sem item |

O comportamento vem das tags em `data/minecraft/tags/`. O fogo verde está também na tag
`minecraft:fire` (água de poção apaga). As texturas do fogo (32 quadros) e da escória são nossas;
o respiradouro e a bomba usam a textura do bloco de magma do jogo, pelo nome.

### Os líquidos (pedido do dono, 03/10/2026)

| líquido | cor | como se comporta | o que faz ao contato (PROVISÓRIO) | onde nasce |
|---|---|---|---|---|
| Água Contaminada | oliva turvo | como água (tag water) | enjoo 8 s e fome 10 s | Floresta Morta, 1 lago a cada 100 chunks |
| Água Radioativa | verde tóxico, brilha (luz 6) | como água (tag water) | veneno 5 s, fraqueza 10 s, enjoo 6 s | Floresta Morta, 1 a cada 200 chunks |
| Magma Radioativo | roxo incandescente, animado | como lava (tag lava): queima, põe fogo | murchar 5 s (além da queimadura) | Terras Vulcânicas 1/7 (maioria); Ermo 1/700 (raro) |
| Lava (do jogo) | laranja | lava | queima | Terras Vulcânicas 1/30 e dentro das crateras; Ermo 1/200 |
| Lava Passageira | laranja (a textura da lava do jogo, pelo nome) | como lava (tag lava), mas a fonte vira ar a cada tick aleatório com 50% de chance: some em ~2 min | queima | só nas erupções; no balde, vira lava comum |

- **As classes:** AguaToxica e MagmaToxico estendem a água e a lava do jogo e só trocam a
  identidade (fluido, bloco e balde). O bloco é LiquidoNocivo, que aplica os efeitos a cada meio
  segundo em quem estiver dentro.
- **Os efeitos são do próprio jogo**, no lugar da radiação e das doenças, que ainda não existem. O
  mod de Radiação (M5) assume a radiação depois. Os fluidos radioativos já estão na tag
  `devilsden_terra:radioativo` para isso.
- **Não potáveis:** o `GarrafaNaoPotavelMixin` impede que as duas águas encham frasco. Sem ele,
  dariam um frasco de água limpa.
- **Sem fonte infinita:** água ruim não se cultiva. Foi decisão do agente, confirmada pelo dono em
  03/10/2026 (como as cores, os baldes e as raridades).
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
- **O terreno reservado** (`TerrenoReservado`, desde 11/10/2026): a cratera (até 13 blocos da origem)
  e o espinho (até 14, `EspinhoDeRocha.ALCANCE`) passam para os chunks vizinhos, e o vizinho pode
  já estar pronto, com a obra do último passo feita; a feature escreve nele pelo heightmap da
  geração, congelado no chão de antes da obra, e o escombro fica voando
  ([[../aprendizados/a-feature-do-vizinho-escreve-no-chao-de-antes]]). Antes do primeiro bloco,
  cada uma pergunta às reservas com o alcance inteiro, e a que encosta não nasce (nunca meia
  cratera). Quem reserva é o mod de fora, por um gancho (a Terra não depende de ninguém): as Ruínas
  reservam o chão aplainado das metrópoles (o círculo mais 17: `Rodovias.chaoDeMetropoleEncosta`;
  [[08-cidades-e-estradas]]). Medido no mundo salvo da primeira rodada da queda na metrópole (a
  cidade A, 11/10/2026): 177 blocos do escombro voando a até 8 acima do chão na faixa em volta da
  queda, e os pendurados dos prédios golpeados eram dele. O teste é o `TerrenoReservadoTest`
  (das Ruínas: a reserva é o chão aplainado inteiro; as duas perguntam antes de escrever, pelo
  fonte). ⚑ Proposta do agente: só a metrópole por enquanto (as vilas, as rodovias e os aeroportos,
  a medir).

### As árvores mortas e o "nenhum mob comum"
- **ArvoreMorta:** tronco de 4 a 8 blocos, às vezes torto, com galhos secos e nenhuma folha; um
  quarto delas é toco.
- **SemMobsComunsMixin:** desliga phantom, patrulha, gato, cerco e mercador nos mundos com este
  terreno ([[sem-mobs-comuns]]). Medido: 0 mobs nas rodadas M1d e M1e.
- **SemArmadilhaDoRaioMixin** (21/11/2026, a revisão da Alpha): o 6º canal, que o de cima não cobria. Na
  trovoada com chuva, o raio natural do `ServerLevel.tickChunk` punha um cavalo-esqueleto armadilha (que
  vira 4 esqueletos montados com o jogador a 10 blocos) quando o `doMobSpawning` está ligado, e ele fica
  ligado (o diretor da noite das criaturas precisa dele); chove na Floresta Morta e no Leito Seco. O mixin
  faz só a leitura do `doMobSpawning` desse ponto dar falso no mundo do Devils Den: o raio cai como o do
  jogo, sem armadilha; fora dele, nada muda. A prova é o roteiro `alpha-aa-v0` (o `/dd criatura chuva` e o
  `/dd criatura trovoada`, a trovoada acelerada que conta os raios e os cavalos). Os outros canais de mob
  do jogo foram conferidos no mesmo dia e não têm caminho natural aqui; o golem de ferro só sai por
  construção deliberada do jogador, como o `/summon`, e fica (a tabela 1.1 de
  `docs/design/estudos/alpha-jogavel/levantamento-entidades.md`).

## Onde quebra, e como se percebe

- **Aviso experimental ou backup ao abrir:** o terreno deixou de ser o `devilsden_terra:ermo`.
- **"Água" aparecendo na contagem:** veja o campo `fluidos` do contagem.json. A água comum é só
  minecraft:water e minecraft:flowing_water.
- **Frasco enchendo nas águas novas:** o GarrafaNaoPotavelMixin deixou de aplicar.
- **Debaixo do magma radioativo, a neblina é laranja:** o jogo decide a neblina pela tag lava.
  Conhecido.
- **Poça rara que não aparece em foto:** use `/dd ir_fluido` a partir da Floresta Morta, com
  `sincronizar` ([[../aprendizados/comando-do-roteiro-so-envia]]).
- **O vulcão sumiu, ou a caldeira saiu fora do topo:** o relevo e as features calculam o sal por
  caminhos diferentes. Se divergirem, o cone e a caldeira se separam.
- **Um bioma comum apareceu redondo, ou o vulcânico saiu do clima:** a temperatura do roteador
  deixou de ser cortada abaixo de 1,2 (`VULCANICO` em lab/gera_terra.py).
- **Nuvens cortando o vulcão:** as nuvens do jogo ficam na altura Y 192, perto do topo (Y ~170). A
  atmosfera é do M2.
- **Chão solto no céu de novo** (a lama seca, a pedra, a areia queimada no ar, acima do chão em volta): o relevo do jogo voltou a algum
  JSON do relevo (o factor, o depth ou o sloped_cheese do jogo: o `lab/gera_terra.py` para sem gravar e o `RelevoDoErmoTest` da
  Terra reprova no build), ou o `FATOR_MINIMO` desceu abaixo de 2,67 (a medida, em "O relevo"). Num mundo novo, na área do roteiro
  `ajuste-b1-flutuantes`: `python lab/varre_flutuantes.py <save> --caixa -3424 464 -2657 1231 --zero` (a trava: os ALTOS e as
  ILHAS de terreno). O save antigo guarda o chão solto já gerado: a foto e a varredura só valem em mundo novo.
- **Pedaço solto rente ao chão** (a tampa fina de lama seca sobre a ravina, o degrau do espinho de rocha, o escombro da cratera): não
  é o relevo. Fica na lista do depois da B1 (os ajustes de 22/11/2026).

- **Nasceu no ermo perto da origem num mundo novo que não é Hardcore:** a linha `[nascer]` do log diz por quê (o "nascer do jogo,
  pedido pelo roteiro" das rodadas de antes, ou "NENHUM ponto seguro"). Sem a linha, o `NascerPelaDificuldadeMixin` não aplicou ou o
  mundo não é o do Devils Den. O save antigo nunca muda de lugar.
- **Nasceu dentro de uma laje, no telhado ou espalhado:** alguém pôs a regra `spawnRadius` de volta (o jogo espalha o jogador por ela
  e o põe no bloco mais alto de cada coluna).

## O que conferir antes de mexer

- **Mudar ou apagar um id** de bioma, bloco ou fluido quebra os mundos existentes ([[ids-em-portugues]]).
- **Raridades e tamanhos** ficam todos em `lab/gera_terra.py`, com o porquê de cada número.
- **O relevo** (CENTRO, ACHATAMENTO, PICOS, FATOR_MINIMO ou uma função de densidade nova) solta ou prende o chão: o piso do factor se
  confere medindo, porque a curva não é monótona ([[../aprendizados/o-factor-baixo-solta-o-chao]]). Depois, um mundo novo com a
  semente do dono (o roteiro `ajuste-b1-flutuantes`) e a trava da varredura (os ALTOS e as ILHAS, o `--zero`).
- **Bioma novo:** precisa de entrada em `fonte_de_biomas()`, `calibrar()`, `analisa_biomas.py`, na
  regra de superfície e nas cores do mapa (Cores.java).
- **O tamanho e a raridade do vulcão** ficam em Vulcoes.java (CELULA, RAIO_REGIAO, ALTURA,
  RAIO_CONE). O VulcoesTest confere que a região não sai do quadrado e dá ~5% do mapa: ajuste o
  teste junto.
- **Minério de volta:** só quando o dono explicar a lógica dele ([[sem-minerios-por-enquanto]]).
- **Onde se nasce** (a tabela, as distâncias do Hardcore, o miolo): o `OndeONascer` e o `LongeDeTudo` das Ruínas, com o
  `OndeONascerTest` (as sementes das rodadas e do dono, os 200 sais, o mundo de mentira). A prova no jogo é um mundo NOVO por modo (os
  roteiros `j1-*`), porque o ponto só se escolhe na criação.

Vizinhos: [[00-mapa]] · [[05-ferramentas-de-teste]] · [[04-os-mods-do-pack]] · [[22-o-loot]] (as receitas do baú e o baú bônus fora da Terra, em "Nenhum baú do jogo")   Origem: [[agua-nao-gerada]] · [[sem-mobs-comuns]] · [[liquidos-do-ermo]] · [[sem-minerios-por-enquanto]] · [[ambientacao-e-a-base]]
