---
title: O chão do mundo — o mod Terra (tipo de mundo, sem água, relevo, biomas, blocos, líquidos, árvores mortas)
atualizado: 03/12/2026
cobre: mods/terra (DevilsDenTerra, BlocosTerra, ArvoreMorta, Cratera, EspinhoDeRocha, TerrenoReservado, os pacotes fluido e vulcao, os mixins MundoEstavel, SemMobsComuns, SemArmadilhaDoRaio, GarrafaNaoPotavel e ServidorSemNether, os JSON de data/ e assets/), lab/gera_terra.py, lab/gera_texturas.py e lab/analisa_biomas.py; desde 22/11/2026, o piso do factor do relevo (a B1 dos ajustes da Alpha), o RelevoDoErmoTest e lab/varre_flutuantes.py; desde 26/11/2026 (a J1 dos ajustes da Alpha), a tela de criar mundo só com o Devils Den (as tags world_preset) e onde o jogador nasce pela dificuldade (o NascerPelaDificuldadeMixin, o NascerDoMundo e o pacote nascer das Ruínas); desde 28/11/2026, as águas secas da B4 da rota nova (o pacote agua: Mar, Lagoas, Rios e AguasDoMundo; o ForaDaReserva e a RESERVAS_DA_ROTA_NOVA do TerrenoReservado; o ruído rios e o ruidos-do-jogo.json do lab/gera_terra.py; o AguasTest e o ReservaDosLagosTest); desde 28/11/2026, a oferta da Floresta Morta para as fazendas (a AR0b da rota nova: o --oferta do lab/analisa_biomas.py, o lab/test_analisa_biomas.py e a prancha ar0b-floresta-faixas.jpg); desde 03/12/2026 (o Topo do Nether, etapa 5, o ramo topo-e5), o portal dos bosses: o bloco obsidiana_dos_bosses, o PortalDosBosses, a VitoriaDoDevilsDen, o VitoriasDoMundo, as CoresDaVitoria, a TelaDaVitoria (cliente), os mixins PortalDosBosses, PortalPeloFogo, PortalSemPiglinZumbi, PortalDaVitoria, JogadorMudandoDeDimensaoAcessor e DedicadoSemNether (saiu o NetherDesligado), os testes MolduraDoPortalTest, VitoriaDoDevilsDenTest, ObsidianaDosBossesNosDadosTest e TelaDaVitoriaCoresTest, o lab/test_obsidiana_dos_bosses.py e o lab/confere_portal.py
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

O End continua o do jogo (sem fortaleza, não há como chegar lá). **O Nether real segue fechado, e o portal acende só com a obsidiana
dos bosses** (desde a etapa 5 do Topo do Nether, 03/12/2026, no ramo `topo-e5`, NÃO aprovada: a seção "O portal dos bosses" abaixo). De
03/10/2026 a 03/12/2026 nenhum portal acendia (o NetherDesligadoMixin, que saiu; medido no M2: um portal de obsidiana com fogo dentro deu 0
blocos de portal). O pedido do dono está em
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
- **O tipo de dimensão do ermo** (o Topo do Nether, etapa 1, 02/12/2026): o preset põe o overworld no tipo
  `devilsden_terra:ermo` (`data/devilsden_terra/dimension_type/ermo.json`, gerado pelo `tipo_de_dimensao()` do `lab/gera_terra.py` como
  cópia EXATA do overworld do jogo: o `effects` segue `minecraft:overworld` e não há `fixed_time`). Ele é só o sinal "este é o mundo do
  Devils Den", que existe no servidor e no cliente: `DevilsDenTerra.TIPO_ERMO` e `DevilsDenTerra.ehTipoDoErmo(level)`. O céu do Nether
  e o ciclo 50/50 do mod Atmosfera só agem com ele ([[07-a-atmosfera]]). O `level.dat` guarda o tipo: **só os mundos criados desde a
  etapa 1** o ganham. ⚑ Os biomas, não: o `level.dat` os guarda só pelo nome e o jogo relê os JSON do datapack a cada carga, então a
  paleta nova (o `sky_color` e o `fog_color`) chega também aos mundos de antes, com as misturas do jogo (medido na revisão de 02/12/2026,
  [[07-a-atmosfera]]; vai ao dono). O `MundoEstavelMixin` segue valendo com o tipo novo: medido em 02/12/2026, o mundo `teste_nether_e1`
  reabriu sem o pedido de backup (o roteiro `topo-nether-e1`). O aviso de "experimental" da tela de criar não foi exercitado: o roteiro
  cria pelo `WorldOpenFlows.createFreshLevel`, que não chama o `confirmWorldCreation` (só a `CreateWorldScreen` chama); pelo código, a conta
  de estabilidade é a mesma da reabertura, e as entradas do datapack (o tipo novo) entram com o lifecycle do codec, estável. O `ehMundoDevilsDen` (pelo gerador, só no servidor) continua para quem já o usa.
- **O `piglin_safe` ligado** (o Topo do Nether, etapa 2, 02/12/2026): o `ermo.json` é a cópia do overworld com UM campo diferente, o
  `"piglin_safe": true` (o `tipo_de_dimensao()` do `lab/gera_terra.py`; o `ErmoTest` confere o resto igual ao overworld). No 1.20.1 ele só
  é lido no `AbstractPiglin.isConverting` e no `Hoglin.isConverting`: o piglin e o hoglin do diretor do Nether não viram zumbi nem zoglin
  ([[21-as-criaturas]], seção 10). Os saves de antes (o tipo `minecraft:overworld`) seguem com o `piglin_safe` falso, e o diretor não age
  neles.
- **A bedrock** é a do overworld comum (o `surface_rule` do `ermo.json` começa pelo `minecraft:bedrock_floor`: y = −64 sempre, de −63
  a −60 misturada). Medido em 02/12/2026 com o `/dd bedrock 512` ([[05-ferramentas-de-teste]]): 0 colunas sem bedrock em y = −64 em
  1.048.576 (4.096 chunks inteiros, com as cavernas, as features e as nossas obras).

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

#### A bolha dos 100 blocos, só ao criar o mundo (o Topo do Nether, etapa 2, 02/12/2026)

O dono: "nenhum inimigo a menos de 100 blocos do ponto de nascer, só ao criar o mundo". A `ProtecaoDoInicio` (o mod Terra) é um
`SavedData` (`devilsden_inicio`, no overworld) com a bolha `ativa` e o tique `ateODia`:
- o `NascerPelaDificuldadeMixin` chama o `ProtecaoDoInicio.marcar` logo depois do `if (depuracao || !ehMundoDevilsDen) return;`, antes da
  escolha: vale nos dois ramos (o ponto escolhido e o caminho do jogo). O `setInitialSpawn` só roda no mundo novo: um save existente nunca
  ganha a bolha. Só no tipo do ermo;
- o `bloqueia(level, pos)`: com a bolha ativa, a menos de 100 blocos (no plano) do `getSharedSpawnPos` (com o spawnRadius 0, o lugar exato
  do 1º nascer). **Só os mobs do Nether** (a decisão 3 da especificação da etapa 2): os pesadelos da 1ª noite seguem as regras deles;
- a vigia (`ProtecaoDoInicio.iniciar`, uma vez por segundo) desliga a bolha DE VEZ quando o primeiro jogador (fora o espectador) passa de
  100 blocos do ponto, ou no primeiro amanhecer (o começo do dia seguinte ao da criação: o tique 24.000 no mundo novo), o que vier antes.
  Daí em diante, renascer não protege. O mob que nasce fora e anda para dentro: o diretor do Nether nasce a 116 ou mais durante a bolha e
  tira do mundo o marcado que entra nela fora da vista de todos (o desvio medido em 02/12/2026, [[21-as-criaturas]], 10.6).
- a conta pura (`dentro`, `desliga`, `proximoAmanhecer`) no `ProtecaoDoInicioTest`; no jogo, o roteiro `topo-nether-e2-criacao`
  ([[21-as-criaturas]], 10.6).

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
| Leito Seco | lama seca, cascalho e areia (medido no M1h, com a argila: lama seca 66%, cascalho 19%, argila 6%, areia 4%). ⚑ Sem argila desde 07/10/2026, a pedido do dono ("quebram a paleta de cores"): as manchas dela viraram lama seca, cascalho ou areia, pelo ruído; as porcentagens novas, a medir | vermelho (desde 02/12/2026: céu #9E5747, neblina #8F4F41; antes, bege) | ravinas (5× as do jogo), crateras 1/18, espinhos de rocha 1/14, fósseis sem minério | 41,6% | 40% |
| Deserto Queimado | areia queimada sobre arenito | amarelado (desde 02/12/2026: céu #B8963F, neblina #A88A3C; antes, alaranjado) | arbustos mortos | 20,2% | 20% |
| Ermo de Pedra | pedra 47%, rocha destruída 32%, cascalho 12%, pedregulho 7% (M1g) | vermelho (desde 02/12/2026: céu #8C4A3F, neblina #7D4238; antes, cinza pálido) | árvores mortas raras, lagos de lava 1/200 chunks, magma radioativo 1/700 | 18,8% | 20% |
| Floresta Morta | terra grossa, terra com raízes, cascalho | vermelho (desde 02/12/2026: céu #703A32, neblina #60322B; antes, cinza-esverdeado) | árvores mortas (2 a 6 por chunk); poças de água contaminada 1/100 e radioativa 1/200 | 14,3% | 15% |
| Terras Vulcânicas | basalto 61%, pedra-negra 32%, magma, escória radioativa | roxo, o mais carregado (desde 02/12/2026: céu #5C2E60, neblina #4B2650; antes, vermelho-escuro) | o VULCÃO (abaixo); magma radioativo 1/7, lava 1/30, cinza no ar, som do Nether | 5,1% | 5% |

- **O céu do Topo do Nether** (a etapa 1, 02/12/2026; o dono é daltônico: as cores se conferem por número): a paleta da coluna acima,
  no `biomas()` do `lab/gera_terra.py`, segue as regras da especificação (`docs/design/estudos/topo-do-nether/01-etapa1-especificacao.md`,
  2.1), que o `PaletaDoCeuTest` confere no céu e na neblina: vermelho (R ≥ 1,6 G e R ≥ 1,6 B), amarelado no deserto (0,75 R ≤ G ≤
  0,95 R e B ≤ 0,5 G) e roxo no vulcão (R e B ≥ 1,6 G, B/R de 0,8 a 1,25), com a luma do céu do vulcão (65,3) abaixo da dos outros 4. A
  água dos biomas não mudou.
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

### A oferta da Floresta Morta para as fazendas (a AR0b da rota nova, 28/11/2026)
O dono pediu as fazendas só na Floresta Morta, "ainda mais rara" (18/10/2026, [[../design/01-capitulo-1-ambientacao]]). O estudo da área
rural (`docs/design/estudos/rota-nova/estudo-area-rural.md`, seção 5.1) dá à fazenda três portes, e a mancha decide o porte: a medida
que faltava era o tamanho das manchas (a tabela de cima só tem a travessia mediana, 160 blocos). O pedido:
`docs/design/estudos/rota-nova/pedidos/AR0b.md`. A conferência independente (28/11/2026) refez a conta do zero, com diferença 0, e
trouxe o 2º critério abaixo.

**Como se mede** (o `python lab/analisa_biomas.py --oferta`; as provas no `lab/test_analisa_biomas.py`):
- o `/dd biomas` a cada 8 blocos em 32,8 × 32,8 km em volta da origem, em 16 ladrilhos (os roteiros `rota-ar0b`,
  [[05-ferramentas-de-teste]]), nas 2 sementes: a das rodadas (20261003) e a do dono (−977011983113982915, a do mundo da J2). O PNG é
  a resposta da fonte de biomas do jogo; a regra do lab (o clima do CSV) difere dele em 0,011% dos pontos, todos exatamente no limite
  de uma caixa (o empate);
- **o 1º critério, o disco** (o do pedido, o mais duro): o **raio inscrito** de cada ponto da Floresta, o raio do maior disco centrado
  nele que fica todo na Floresta (a transformada de distância euclidiana, em blocos, com o erro de meio passo). As faixas: 25, 50, 80,
  150 e 250 ou mais; 80, 150 e 250 são as meias pegadas do sítio (~160 × 160), da média (~300 × 300) e da grande (~500 × 500). O disco
  de 250 pede 100% de Floresta num círculo de 0,196 km², e não a pegada quadrada (os cantos dela ficam a até 1,41 vez o raio);
- **o 2º critério, a cobertura da pegada:** o quadrado da pegada (168, 312 e 504 blocos: 21, 39 e 63 pontos), com o centro na Floresta
  e 80, 90 ou 100% de Floresta dentro dele (a soma exata da caixa; fora da área conta como fora da Floresta). A regra da P38 é a de 80%
  (cada talhão com 80% ou mais de Floresta);
- a **fração** da Floresta onde cabe o disco de raio igual à meia pegada, na área interna (sem os 256 blocos da borda), onde a faixa
  é exata;
- as **manchas**: os componentes conexos da Floresta (pelos 4 vizinhos; pelos 8, as de 250 saem as mesmas e as de 150, uma a
  menos), cada uma na faixa do maior raio dentro dela; pelo 2º critério, as manchas com pelo menos um centro válido. As que tocam a
  borda da área contam à parte, pela faixa vista (o mínimo). A densidade sai das inteiras, cada uma com o peso da correção da borda de
  Miles e Lantuéjoul (a área dividida pela área onde a caixa dela caberia inteira; o maior peso foi 1,20; sem ela, as densidades caem
  de ~2 a ~7% nas faixas de 25 a 150 e ~15% na de 250, de 20,9 para 17,9 por mundo);
- por mundo de 98 × 98 km: a densidade por 100 km² vezes 96,04 (os 9.604 km² do mundo, por 100). É o número de manchas onde o porte
  CABE, e não o de fazendas.

**O 1º critério, o disco, por faixa:**

| | a semente 20261003 (a das rodadas) | a semente −977011983113982915 (a do dono) |
|---|---|---|
| a área e o passo | 32,8 × 32,8 km (1.073,7 km²) a cada 8 blocos: 16,8 milhões de pontos | o mesmo |
| o tempo do `/dd biomas` | 376 s nos 16 ladrilhos (de 20 a 27 s cada); o raio pequeno antes (65.536 pontos), 2,0 s | 420 s (de 22 a 33 s cada); o raio pequeno, 1,7 s |
| a rodada inteira (o relógio do `rodada_em.sh`) | 11 min (11:22 a 11:33, com a compilação do dev e o mundo novo) | 10 min (11:33 a 11:43) |
| a Floresta | 14,3% da área | 13,8% |
| a fração da Floresta com o raio de 25 / 50 / 80 / 150 / 250 ou mais | 60,7% / 35,8% / 16,4% / 1,4% / 0,1% | 58,6% / 32,8% / 13,6% / 0,7% / 0,0% |
| as manchas (todas) | 2.979 | 3.087 |
| por 100 km², pela faixa: menos de 25 / 25 a 50 / 50 a 80 / 80 a 150 / 150 a 250 / 250 ou mais | 147,1 / 38,1 / 33,2 / 40,8 / 13,3 / 0,22 | 150,2 / 40,0 / 35,1 / 45,1 / 11,4 / 0,00 |
| as inteiras dessas faixas (à parte, as que tocam a borda) | 1.576, 405, 351, 424, 133 e 2 (22, 11, 24, 21, 9 e 1) | 1.610, 426, 370, 468, 114 e 0 (34, 18, 14, 26, 7 e 0) |
| a parte da área da Floresta nas manchas de cada faixa (de menos de 25 a 250 ou mais) | 1,2% / 3,3% / 8,8% / 39,8% / 43,7% / 3,1% | 1,1% / 3,6% / 9,7% / 46,7% / 38,8% / 0,0% |
| o maior raio | 369 blocos | 243 blocos |
| as manchas onde cabe o disco da grande (o raio 250) | 2 inteiras + 1 na borda: 0,22 por 100 km², 20,9 por mundo (de ~2,5 a ~76) | 0 nos 1.074 km² medidos (o maior raio, 243, a 7 blocos dos 250) |

**Os dois critérios lado a lado** (as manchas onde o porte cabe: as inteiras + as da borda, e a densidade por 100 km² das inteiras, com a
correção; da grande, também por mundo):

| o porte (a pegada) | o critério | a semente 20261003 | a semente −977011983113982915 |
|---|---|---|---|
| o sítio (168) | o disco de 80 todo na Floresta | 559 + 31: 54,3 | 582 + 33: 56,5 |
| | a pegada com 80% / 90% / 100% de Floresta | 710 + 44: 68,6 / 614 + 37: 59,6 / 428 + 29: 41,8 | 770 + 39: 74,3 / 635 + 36: 61,5 / 432 + 29: 42,1 |
| a média (312) | o disco de 150 | 135 + 10: 13,5 | 114 + 7: 11,4 |
| | a pegada com 80% / 90% / 100% | 281 + 19: 27,7 / 189 + 14: 18,8 / 51 + 5: 5,2 | 275 + 22: 27,1 / 161 + 15: 16,0 / 31 + 2: 3,1 |
| a grande (504) | o disco de 250 | 2 + 1: 0,22 (20,9 por mundo) | 0 + 0: 0 (0 em 1.074 km²) |
| | **a pegada com 80% (a regra da P38)** | **54 + 5: 5,50 (528 por mundo)** | **37 + 1: 3,74 (359 por mundo)** |
| | a pegada com 90% / 100% | 16 + 1: 1,64 (157) / 2 + 0: 0,22 (20,9) | 6 + 0: 0,62 (60) / 0 + 0: 0 |
| a grande | a parte da área da Floresta nessas manchas: o disco / 80% / 90% | 3,1% / 27,9% / 9,9% | 0,0% / 17,6% / 4,5% |

![A Floresta Morta pintada pelo raio inscrito, as 2 sementes lado a lado, com o disco e a pegada da grande (a AR0b, 28/11/2026)](../design/estudos/rota-nova/ar0b-floresta-faixas.jpg)

**O que a medida diz:**
- **O sítio cabe quase sempre:** em ~55 manchas por 100 km² pelo disco (com ~86% da área da Floresta) e em ~70 pela pegada com 80%.
- **A média:** em ~12 manchas por 100 km² pelo disco (com 39 a 47% da área da Floresta), em ~27 pela pegada com 80% e em ~4 pela pegada
  toda na Floresta.
- **A grande depende do critério.** Pelo disco de 250 todo na Floresta, ela quase não cabe: 3 manchas em 2.147 km² (2 inteiras e 1 na
  borda), ~10 manchas onde ela cabe por mundo de 98 × 98 km com as 2 sementes juntas (de ~1,3 a ~38, pela contagem pequena). Pela
  pegada de 504 com 80% de Floresta, a regra da P38, ela cabe em ~440 manchas por mundo (528 e 359), e a célula de 10 km tem lugar
  para ela com a chance de 0,98 a 1,0. Com 90%, ~110 por mundo (157 e 60).
- **A semente do dono** não tem a grande pelo disco nos 1.074 km² medidos (o maior raio, 243, a 7 blocos dos 250). Essa contagem zero
  não fala do mundo todo: com a densidade da outra semente, ver 0 nessa área tem ~10% de chance (λ = 2,34), e o zero sozinho dá de 0
  a ~33 por mundo. Pela pegada com 80%, a grande cabe ali em 37 + 1 manchas.
- **Os pontos das grandes pelo disco** na semente das rodadas, para as fotos de depois: (−400, −11.160), com o raio 275;
  (−13.688, −2.936), com 369; e (15.672, 14.960), na borda, com 268 (o mínimo). Cada mancha delas tem de 0,7 a 2,4 km².
- **As grandes ACHADAS com os padrões das perguntas** (a conta do agente, PROPOSTA): a P39 dá ~29 fazendas por mundo, e a P40 sorteia
  10% delas grandes, ~2,9. Pelo disco, as achadas ficam abaixo de 1 por mundo: de 0 a ~0,09 com o ponto da fazenda ao acaso na
  Floresta, e até ~0,56 se a AR1a procurar o lugar na célula de 10 km inteira (1 − e^(−densidade)). Pela pegada com 80%, de ~0,5 a
  ~0,8 com o ponto ao acaso e ~2,9 (quase todas as sorteadas) procurando na célula.
- **Para comparar:** com o disco de raio 200 (uma pegada de ~400 × 400), as manchas seriam ~1,9 e ~1,2 por 100 km² (com a correção;
  ~190 e ~120 por mundo), com 11 e 7% da área da Floresta.
- A consequência para as perguntas P38 a P40 está no estudo (a seção 5.1).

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
- **A reserva da rota nova** (`TerrenoReservado.RESERVAS_DA_ROTA_NOVA`, desde 28/11/2026, a B4): uma lista à parte, que só os LAGOS
  leem (o filtro `fora_da_reserva`), vazia até a megalópole e os sítios do mundo novo; ver "As águas secas", abaixo.

### As árvores mortas e o "nenhum mob comum"
- **ArvoreMorta:** tronco de 4 a 8 blocos, às vezes torto, com galhos secos e nenhuma folha; um
  quarto delas é toco.
- **SemMobsComunsMixin:** desliga phantom, patrulha, gato, cerco e mercador nos mundos com este
  terreno ([[sem-mobs-comuns]]). Medido: 0 mobs nas rodadas M1d e M1e.
- **Os 4 do Nether** (o Topo do Nether, etapa 2, 02/12/2026): o piglin, o hoglin, o wither skeleton e o ghast entram pelo
  `DiretorDoNether` das Ruínas, não pelos biomas (os `spawners` seguem vazios) nem por estes geradores ([[21-as-criaturas]], seção 10). Os
  outros mobs do jogo seguem fora: o `/dd nether contagem` lista os "outros mobs" ([[05-ferramentas-de-teste]]).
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

### As águas secas: as máscaras do mar, das lagoas e dos rios, e a reserva dos lagos (a B4 da rota nova, 28/11/2026)
O pedido do dono (14/11/2026): "rios, riachos, lagos, mares e oceanos secos. Onde havia oceano fica o fundo do oceano"
([[../design/01-capitulo-1-ambientacao]], "A rota nova", item 5). A B4 é a fundação: diz ONDE ficam o mar, as lagoas e os rios, e não
muda nada no mundo de hoje (ninguém de hoje lê as contas novas). O relevo das águas (o fundo cavado, o bioma Fundo do Oceano) é da 10.1;
o mar e o miolo das lagoas no `proibido` dos povoados do mundo novo, da 8.1b. Água nenhuma: o mar, as lagoas e os rios são secos, e
nenhuma conta lê o nível do mar.

**As três contas** (puras, no pacote `com.devilsden.terra.agua`; ⚑ PROPOSTA do agente: na Terra, e não nas Ruínas como dizia o plano,
porque a 10.1 faz o relevo da lagoa e do rio por funções de densidade da Terra, e a Terra não lê as Ruínas; o molde é o `Vulcoes`):
- **O `Mar`:** `noMar(x, z)` é a continentalidade do jogo abaixo do `Mar.LIMITE`, lida no canto do quarto (x & ~3), onde o jogo a lê
  para o bioma e para o relevo. ⚑ P21: o limite é do dono, pelas fotos do mapa; o padrão do plano é −0,19, a borda do oceano do jogo
  (a faixa da costa do jogo, de −0,19 a −0,11, fica em terra). O `AguasTest` trava o número.
- **As `Lagoas`:** geometria pura, no molde do vulcão: quadrados de 3.072, 40% deles sorteiam uma lagoa (~1 a cada 24 km² ANTES do mar e do vulcão; medido na semente 20261003, ~1 a cada 75 km² com o mar de −0,19 e ~49 com o de −0,30), o raio de 60 a 260
  com a borda ondulada (± 15%), o MIOLO até 60% do raio (o fundo chato; o que vai para o `proibido`) e a fundura de 6 a 15 blocos (para
  a 10.1, subindo suave até a borda). Nunca numa região vulcânica (a bacia a mais de 64 da maior região do vulcão mais perto) nem no mar
  (uma grade de 16 em 16 no disco até 32 além da bacia, toda em terra). A bacia nunca sai do quadrado dela. O sal é o dos vulcões com o `0xA1FA_8401`.
- **Os `Rios`:** o corredor é o vale do jogo (os "picos e vales", o `ridges_folded`: PV = 1 − |3·|estranheza| − 2|) vezes a
  MÁSCARA, o ruído novo e lento `devilsden_terra:rios` (as oitavas −10 e −9): a força vai de 0 (o vale fica como está) a 1. As faixas
  para a 10.1: a várzea (PV de −0,85 a −0,75), a margem (de −0,93 a −0,85) e o canal (abaixo de −0,93). Zero no mar e nas regiões
  vulcânicas.
- **No jogo:** o `AguasDoMundo.de(level)`, uma por mundo: a continentalidade e a estranheza do amostrador do clima do `RandomState` (o
  mesmo que o `Rodovias.de` já tem), a máscara do ruído do mundo e o sal dos vulcões. **Nos testes:** o `AguasDoJogo` (Ruínas) refaz os
  ruídos do jogo pelo `PerlinNoise` (o molde do `salDoJogo`), com os parâmetros que o `lab/gera_terra.py` tira do jar para
  `mods/terra/src/test/resources/ruidos-do-jogo.json` (e para se a forma das funções do jogo mudar).

**A reserva dos lagos.** Os lagos da Terra não liam o `TerrenoReservado` (só a cratera e o espinho): num sítio novo de ~3.900 chunks no
ermo cairiam ~20 lagos de lava e ~6 de magma. Agora todo lugar de lago termina no filtro `devilsden_terra:fora_da_reserva`
(`ForaDaReserva`), que confere a caixa inteira do lago (de 0 a 15 em x e em z a partir do ponto: o `LakeFeature` do 1.20.1; a fonte de
lava, ±8, PROPOSTA) na lista nova `TerrenoReservado.RESERVAS_DA_ROTA_NOVA`. Os lugares do jogo (`lake_lava_surface`,
`lake_lava_underground`, `spring_lava`) viraram cópias nossas com o filtro, no MESMO lugar das listas dos 5 biomas (o índice da feature no
passo dá a semente dela: trocar uma pela outra em todos os biomas mantém as sementes;
[[../aprendizados/o-indice-da-feature-no-passo-e-a-semente-dela]]); os nossos (o magma, os contaminados, os do vulcão)
ganharam o filtro no fim. A lista fica VAZIA até a 8.4a (a megalópole) e a 9.1 (os sítios), que se inscrevem só com a chave da rota nova;
o filtro não usa o sorteio (o `RarityFilter`, que também é um `PlacementFilter`, usa) e, vazia, diz sempre sim. A decisão do filtro
mora no `TerrenoReservado.lagoForaDaReserva`, pura.

**O mundo igual: as provas, e o que cada uma cobre.**
- **A ordem das features (a prova estática, exata; o `OrdemDasFeaturesTest`):** o algoritmo do `FeatureSorter.buildFeaturesPerStep` do
  1.20.1 refeito sobre os JSON dos 5 biomas (na ordem do preset) e a estrada das Ruínas no passo 10: as listas do ramo, com as 3 cópias
  trocadas pelos lugares do jogo, são as do main `c9b05fd5` (guardadas em `mods/terra/src/test/resources/features-dos-biomas-c9b05fd5.json`),
  e a ordem dos 11 passos sai a mesma. Cobre os 8 lugares de lago, e as sementes de todas as features do mundo. O mesmo teste mostra o
  contrário: uma lagoa nova no fim do passo 1 muda a ordem do passo 2 (a lição).
- **O filtro (o `ReservaDosLagosTest`):** a decisão (`TerrenoReservado.lagoForaDaReserva`) com a caixa de cada lugar lida do JSON: a lista
  vazia deixa todos; a reserva tira o lago cuja caixa encosta e deixa o do lado; o sorteio passado ao filtro sai intocado. E o filtro no fim
  de todo lugar de lago, e as cópias no lugar das do jogo nos 5 biomas.
- **O ANTES, o DEPOIS e o CONTROLE (a amostra no jogo):** o roteiro `rota-b4-antes` (o código do main), o `rota-b4` (o ramo, a lista
  vazia) e o `rota-b4-controle` (o ramo de novo), no mundo novo `teste_rn_b4` da semente 20261003, com o `/dd mapa 384` a partir de
  (0, 200, 0). As áreas saíram DUAS, e não três: a "do Ermo de Pedra" e a "da Floresta Morta" coincidem em 93,8% (a primeira tem só 6% de
  Ermo de Pedra), mais a do vulcão. A amostra exercitou os índices 0 a 2 do passo 1 (o lago subterrâneo e os dois do vulcão) e o passo 8
  (a fonte de lava); nela não nasceu nenhum lago da superfície, do magma do ermo, contaminado ou radioativo (os índices 3 a 6), que ficam
  com a prova estática. O que a GERAÇÃO põe saiu igual nas três rodadas: a lava parada das fontes e dos lagos (49.404, 47.302 e 39.431
  blocos), o magma do vulcão (10.865) e o histograma das alturas; o vulcão, idêntico pixel a pixel. O que muda é o que acontece DEPOIS
  da geração: a lava que escorre (`flowing_lava`: 2.561, 2.154 e 2.188 na 1ª área) e o que ela queima ou cobre (o fogo, o arbusto morto, o
  líquen, o tronco morto: de 1 a 10 blocos), mais a borda da área (a feature do chunk vizinho, de fora dela). No mapa das alturas da 1ª
  área, o ANTES difere em 44 pixels de 589.824, 39 deles na última fileira de chunks; o DEPOIS e o CONTROLE, com o mesmo código, em 4, todos
  na borda. O ANTES escorreu mais porque o jogador ficou ~70 s em (0, 200, 0), dentro das duas áreas, rodando o `/dd biomas` e o
  `/dd povoados` antes dos mapas. Uma semente mudada nos lugares que a amostra exercitou mexeria na lava parada aos milhares. As saídas:
  `C:/Users/pedro/.devilsden-build/wt-rota-b4-build/antes/` e `.../depois/`.

**As medidas do mundo de hoje (28/11/2026, a semente 20261003).**

| faixa da continentalidade (o `/dd biomas 16384 64` do jogo, 32 × 32 km em volta da origem) | área abaixo |
|---|---|
| −0,455 (o oceano fundo do jogo) | 9,2% |
| −0,36 | 14,5% |
| −0,30 (o limite de menos mar das fotos) | 18,7% |
| −0,19 (o padrão da P21: a borda do oceano do jogo) | 28,4% |
| −0,11 (o limite de mais mar: a costa do jogo inteira) | 37,0% |
| −0,046 (o `LIMITE_LEITO`: o Leito Seco de hoje, com os vulcões) | 44,2% |

- **Os vales do jogo** (o `/dd biomas 2048 4`, 4 × 4 km a cada 4 blocos; a largura é o menor dos dois cortes, a linha e a coluna): o PV
  abaixo de −0,75 em 17,8% da área (a largura, a mediana 52 blocos e o 90º percentil 124), abaixo de −0,85 em 10,9% (32 e 80) e abaixo de
  −0,93 em 5,1% (16 e 40). Uma reta cruza um vale a cada ~320 blocos: sem a máscara, haveria rio demais.
- **A conta é a do jogo** (o `AguasNoMundoTest`, com os recortes do jogo em `mods/ruinas/src/test/resources/agua/`): a continentalidade e
  a estranheza nos 409 pontos do `/dd biomas` do ANTES, até 1,0·10⁻⁴ (a quantização do `Climate`; o `aContaEADoJogo`); a máscara dos rios,
  a continentalidade e os picos e vales nos 458 pontos do `/dd aguas perfis` do DEPOIS com a força entre 0 e 1, e as lagoas, o mar e os
  povoados no mar do censo do `/dd aguas mapa` do CONTROLE nos 3 limites, iguais (o `aMascaraEAsLagoasSaoAsDoJogo`). As maiores diferenças: a continentalidade e os picos e vales 5·10⁻⁵ (o arredondamento do
  CSV, 4 casas) e a máscara 1,25·10⁻⁴ (a força com 3 casas, vezes a RAMPA 0,25 daquela rodada).
- **A largura das faixas da costa** (o intervalo de continentalidade da faixa dividido pelo gradiente, nos pontos dela; a mediana, e o 10º e o 90º percentis): a costa do jogo
  (−0,19 a −0,11) 49 blocos (25 e 127), a plataforma (−0,30 a −0,19) 67 (35 e 187) e o talude (−0,36 a −0,30) 36 (19 e 105). Da linha
  de −0,19 ao fundo de −0,36 são ~100 blocos. Com o perfil do levantamento do terreno (§2.1: −2 a −8 na plataforma, −8 a −30 no talude),
  a plataforma desceria ~1 em 11 e o talude ~1 em 1,6 (~1 em 0,9 nos 10% mais estreitos): a 10.1 decide se alarga o talude.
- **O chão de hoje na costa e nos vales** (o `/dd aguas perfis`, 8 rumos a partir da origem): na costa de −0,19, o lado da terra fica
  de 3,8 a 22,2 blocos acima do lado do mar (a mediana 8,7; o chão do lado do mar de Y 56 a 62): o Leito Seco de hoje é uma bacia rasa
  que já passa da linha da costa, e de cima a costa não se vê no chão (as fotos da prancha). Nos 8 canais de vale achados (com a máscara
  de antes da calibração, o CORTE 0, na rodada do DEPOIS), a fundura vai de 1 a 32 blocos (a mediana 8) e a largura do vale de 28 a 92 (a
  mediana 40); as duas são medidas grosseiras (a fundura é o menor dos dois máximos a ±256 blocos, e a largura vai no rumo do corte).
- **Os povoados de hoje no mar** (o censo de 32 × 32 km em volta da origem: 12 metrópoles, 168 vilas, 1.056 ruínas e 220 rodovias com
  434 km; o mapa de hoje, sem a J2; o centro no mar / o disco encostando no mar):

| o limite | o mar | metrópoles | vilas | ruínas | rodovias que cruzam o mar | a metrópole das rodadas (−2720, −4573) |
|---|---|---|---|---|---|---|
| −0,11 | 37,0% | 2 / 9 | 67 / 104 | 366 / 414 | 194 de 220 (175 km) | o centro no mar (c = −0,250) |
| −0,19 (o padrão) | 28,4% | 2 / 9 | 56 / 90 | 276 / 331 | 179 de 220 (137 km) | o centro no mar |
| −0,30 | 18,7% | 1 / 5 | 32 / 67 | 186 / 230 | 153 de 220 (89 km) | em terra, o disco inteiro |

- ⚑ **Os achados para a P21 e a P22 (o integrador leva ao dono):** (1) o mar do jogo não é um oceano: são dezenas de manchas de 1 a 5 km
  espalhadas pelo mapa inteiro (os mapas da prancha), e com o padrão −0,19 a rodovia que cruza o mar e some (a P22) levaria 179 das 220
  rodovias do censo; (2) a metrópole das rodadas, a origem de quase todos os roteiros, tem o centro na plataforma (c = −0,250): cai no mar
  com o padrão; das 176 origens fixas dos roteiros da semente, 55 caem no mar com o padrão, 74 com −0,11 e 36 com −0,30.
- **As lagoas** (com o mar de −0,19, em 64 × 64 km): 57 em 441 quadrados (13%), uma a cada ~75 km², de raio 60 a 254 (a mediana 145),
  nenhuma no mar nem no vulcão (32 pontos da borda de cada uma, conferidos). Sem mar, 36% dos quadrados (a CHANCE de 40% menos os
  vulcões, uma a cada ~26 km²): o mar espalhado em manchas tira dois terços delas. No mapa do jogo de 32 × 32 km: 13 com o mar de −0,11,
  14 com o de −0,19 e 22 com o de −0,30 (o teste conta as mesmas). ⚑ Para o dono, com a P21: o plano esperava ~1 a cada 24 km², que é a
  conta ANTES do mar e do vulcão; com o mar de −0,19, só subir a CHANCE não chega lá (com a CHANCE em 1, ~1 a cada 29 km²); as saídas
  são sortear de novo dentro do quadrado quando o 1º lugar cai no mar ou no vulcão, ou quadrados menores (PROPOSTA, para a frente que usar
  as lagoas, depois da P21).
- **Os rios** (a máscara calibrada, o CORTE 0,20 e a RAMPA 0,15, em 6 × 6 km a cada 4): o corredor em 2,9% da área e em 15% do vale;
  uma reta cruza um rio a cada ~1,8 km, e a rodovia, a cada ~1,4 km (com o mar de −0,19, no censo). Com o CORTE em 0 eram 6,1% da área,
  32% do vale e um rio a cada ~0,9 km de reta. No mapa do jogo de 32 × 32 km, o corredor em 3,5% da área com o mar de −0,19.

### O portal dos bosses (o Topo do Nether, etapa 5, 03/12/2026; o ramo `topo-e5`, NÃO aprovado)

O pedido do dono (02/12/2026): "os portais do Nether voltam a funcionar, mas só acendem com a obsidiana dos bosses. Completar o portal para
o 'mundo real' é a vitória do modpack. Os bosses vêm depois. Nada roda dentro do Nether real". A especificação, com as decisões do agente e
as 16 perguntas ao dono: `docs/design/estudos/topo-do-nether/05-etapa5-especificacao.md`.

- **O bloco** `devilsden_terra:obsidiana_dos_bosses` (`BlocosTerra.OBSIDIANA_DOS_BOSSES`): as propriedades da obsidiana do jogo (a dureza
  50, a resistência 1.200, a ferramenta certa) mais o `PushReaction.BLOCK` (o pistão não a move: a obsidiana do jogo fica parada por uma
  lista fixa do `PistonBaseBlock`, que não pega a nossa); quebra com QUALQUER picareta (a tag `mineable/pickaxe`, sem o
  `needs_diamond_tool`: não há picareta de diamante no jogo hoje) e cai ela mesma; o item não queima (`fireResistant`). Fora das abas do
  criativo. A textura é nossa (o `lab/gera_texturas.py`, a semente 4011), conferida por número no `lab/test_obsidiana_dos_bosses.py`.
- **A moldura** (`PortalDosBosses`): o portal e a conta são os do jogo (o `NetherPortalBlock` e o `PortalShape`); o `PortalDosBossesMixin`
  troca as 5 leituras do campo `FRAME` do `PortalShape` (`require = 5`, `allow = 5`) pela `MOLDURA`: a dos bosses serve SEMPRE; a comum só
  onde a regra não vale. A regra vale no servidor pelo `ehMundoDevilsDen` (também nos mundos da 0.2.4) e no cliente pelo tipo do ermo; fora
  do Devils Den, o portal é o do jogo. O quadro: os 10 blocos sem os cantos (2 × 3 por dentro; o jogo nunca olha os cantos), em qualquer
  tamanho do jogo, sempre todo dos bosses: o quadro comum e o misto (9 dos bosses e 1 comum) não acendem; trocar 1 bloco por um comum
  apaga o portal aceso.
- **O acender** é o do jogo (o isqueiro, a carga de fogo, a lava, o fogo radioativo: o `BaseFireBlock.onPlace`). O `PortalPeloFogoMixin`
  faz o `BaseFireBlock.isPortal` (que pergunta pela obsidiana do jogo direto) aceitar também a dos bosses: o isqueiro acende pela face de
  dentro da coluna, como no jogo.
- **Sem piglin zumbi:** o `PortalSemPiglinZumbiMixin` cancela o `NetherPortalBlock.randomTick` onde a regra vale (o ermo é natural).
- **Entrar é a vitória** (a leitura do agente: a pergunta 0 ao dono é "ao acender ou ao entrar?"). O `PortalDaVitoriaMixin` troca a conta
  do `Entity.handleNetherPortal` onde a regra vale: o jogador fora de veículo que fica o tempo do jogo dentro (80 tiques; 1 no criativo)
  vence (`VitoriaDoDevilsDen.vencer`); NENHUMA outra entidade viaja (o tempo fica em 0). O `vencer` confere o quadro inteiro (o portal do
  `/setblock` não vence), registra no `VitoriasDoMundo` (o `SavedData` `devilsden_vitorias`), escreve a linha `[portal] vitoria: NOME no dia
  D (...); o Nether: C chunks carregados`, e tira o jogador do mundo como a saída do End: o `isChangingDimension` ligado (o acessor; o
  `isInvulnerableTo` fica verdadeiro e o jogador fora do mundo não apanha do fogo, do veneno nem da fome enquanto o servidor segue), o
  `clearFire`, o `unRide`, o `removePlayerImmediately` e o `wonGame`. O cliente recebe o pacote `devilsden_terra:vitoria` e abre a
  `TelaDaVitoria` (a nossa, nunca o poema do End; os textos e as cores são PROPOSTA; o contraste medido pelas `CoresDaVitoria`); o botão
  "Continuar" depois de 60 tiques manda o `PERFORM_RESPAWN` do jogo, e o servidor devolve o jogador com tudo no ponto de renascer dele. Sem
  o nosso cliente, o `WIN_GAME` do jogo com 0 (o renascer na hora, sem tela).
- **O Nether real segue fechado:** a vitória nunca chama o `changeDimension`, o `PortalForcer` nem o nível do Nether; o
  `ServidorSemNetherMixin` (o servidor integrado) e, desde esta etapa, o `DedicadoSemNetherMixin` (o `DedicatedServer.isNetherEnabled` não
  chama o super) são a segunda trava. ⚑ O jogo cria a `DIM-1/data/raids.dat` em todo mundo (o `ServerChunkCache` faz o `mkdirs` do `data`
  de todo nível ao abrir) e TICA o nível do Nether vazio a cada tique (o tempo, o clima, os block ticks; só as entidades param depois de 300
  tiques vazio): a prova é "nenhum chunk gerado nem carregado", não "nenhuma pasta". Tirar o Nether do tipo de mundo é a pergunta 11.
- **Medido (03/12/2026, a semente 20261003, os roteiros `topo-nether-e5-*`):** o quadro comum, o comum com os cantos e o misto: 0
  blocos de portal, cada um com 1 bloco de fogo de pé (o `fogo` do estado, desde a revisão: o isqueiro chegou ao servidor); o dos bosses: 6; quebrado com a picareta de madeira: 0 e 1 item no chão; reposto pela mão e reaceso: 6; quebrado com
  a mão vazia: nada cai. A vitória (sem e com o shader): o jogador andou até o meio do portal, a linha `[portal] vitoria: ... o Nether: 0
  chunks carregados`, a `TelaDaVitoria` aberta, o `fechar_tela` e o jogador vivo no ponto de renascer (17,5 70 187,5; com o shader, 25,5
  69 193,5), a vida 20 e os mesmos itens (desde a revisão, 03/12/2026 04:42: 3 pilhas e 11 itens antes e depois, o isqueiro,
  7 gravetos e 3 carvões; na 1ª rodada o isqueiro apagava os gravetos e eram 2 pilhas e 4 itens; o `-shader` não foi refeito); o
  `lab/confere_portal.py --nomes e5_antes,e5_depois` PASSOU (e o de antes, sem o `--nomes`, no `-shader`) (a `DIM-1` só com o `data/raids.dat` de 89 bytes).
  O piglin e o hoglin, cada um no seu portal aceso por 400 tiques: vivos, no overworld, o Nether com 0 chunks e 0 entidades (o "0
  piglins zumbis" dali NÃO prova o `PortalSemPiglinZumbiMixin`: ~3,5 `randomTick` no portal, cada um com 1 em 2.000 por nível de
  dificuldade; a prova é o GameTest com o controle, no trem). O save do tipo `minecraft:overworld`: o dos bosses 6 (e 6 depois de 200
  tiques), o comum 0 com 1 bloco de fogo de pé. O TIQUE do nível do Nether vazio:
  de 0,005 a 0,06 ms em média (o máximo 0,018 ms numa medida de 205 tiques), contra 2,4 a 8 ms do overworld. Os 14 GameTestsE5 do
  mundo do Devils Den verdes no cliente (os 2 controles só valem no Superplano do trem). Na foto (a luma, o dono é daltônico): a
  obsidiana comum 9,0 de média e 0% de pixels ≥ 50; a dos bosses 29,3 e 14,7% (com o shader, 66,1 e 38,4%). A prancha:
  `docs/design/estudos/topo-do-nether/e5-portal-prancha.jpg`.
- **As ferramentas:** o `/dd portal` do dev ([[05-ferramentas-de-teste]]) e o `lab/confere_portal.py` ([[01-ambiente]]).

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
- **O portal acende com a obsidiana comum, ou o jogo não abre com um erro do `PortalDosBossesMixin`:** uma versão do jogo (ou outro mod)
  mudou as leituras do `FRAME` do `PortalShape` (o `require = 5`); o `ObsidianaDosBossesNosDadosTest` confere os mixins no json.
- **Um piglin ou um item some no portal, ou a `DIM-1` ganha `region/`:** o `PortalDaVitoriaMixin` deixou de aplicar; o
  `/dd portal estado` diz os chunks do Nether e o `lab/confere_portal.py` confere a pasta.

## O que conferir antes de mexer

- **Mudar ou apagar um id** de bioma, bloco ou fluido quebra os mundos existentes ([[ids-em-portugues]]).
- **Raridades e tamanhos** ficam todos em `lab/gera_terra.py`, com o porquê de cada número.
- **O relevo** (CENTRO, ACHATAMENTO, PICOS, FATOR_MINIMO ou uma função de densidade nova) solta ou prende o chão: o piso do factor se
  confere medindo, porque a curva não é monótona ([[../aprendizados/o-factor-baixo-solta-o-chao]]). Depois, um mundo novo com a
  semente do dono (o roteiro `ajuste-b1-flutuantes`) e a trava da varredura (os ALTOS e as ILHAS, o `--zero`).
- **Bioma novo:** precisa de entrada em `fonte_de_biomas()`, `calibrar()`, `analisa_biomas.py`, na
  regra de superfície e nas cores do mapa (Cores.java).
- **O clima dos biomas** (os limites de `fonte_de_biomas()`, o `FATOR_BIOMAS`) muda também o tamanho das manchas da Floresta, e com ele a
  oferta das fazendas da área rural: refaça a medida da AR0b (os roteiros `rota-ar0b` e o `--oferta` do `lab/analisa_biomas.py`,
  na seção "A oferta da Floresta Morta para as fazendas").
- **O tamanho e a raridade do vulcão** ficam em Vulcoes.java (CELULA, RAIO_REGIAO, ALTURA,
  RAIO_CONE). O VulcoesTest confere que a região não sai do quadrado e dá ~5% do mapa: ajuste o
  teste junto.
- **Minério de volta:** só quando o dono explicar a lógica dele ([[sem-minerios-por-enquanto]]).
- **Onde se nasce** (a tabela, as distâncias do Hardcore, o miolo): o `OndeONascer` e o `LongeDeTudo` das Ruínas, com o
  `OndeONascerTest` (as sementes das rodadas e do dono, os 200 sais, o mundo de mentira). A prova no jogo é um mundo NOVO por modo (os
  roteiros `j1-*`), porque o ponto só se escolhe na criação.

Vizinhos: [[00-mapa]] · [[05-ferramentas-de-teste]] · [[04-os-mods-do-pack]] · [[22-o-loot]] (as receitas do baú e o baú bônus fora da Terra, em "Nenhum baú do jogo")   Origem: [[agua-nao-gerada]] · [[sem-mobs-comuns]] · [[liquidos-do-ermo]] · [[sem-minerios-por-enquanto]] · [[ambientacao-e-a-base]]
