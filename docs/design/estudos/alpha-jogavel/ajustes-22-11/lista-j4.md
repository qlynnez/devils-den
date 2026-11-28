# A lista da frente J4: as tochas que apagam e a Q50 (b), a cena no fogo

atualizado: 28/11/2026
cobre: a 1ª tarefa da frente J4 da jogabilidade (o pedido em `pedidos/J4.md`; o escopo na seção "G4" do `escopo.md`): o que muda, onde (o arquivo:linha do main `75f4226c`) e a prova de cada linha; as escolhas que são PROPOSTA do agente; o que fica de fora, com a razão

> O dono, 22/11/2026: "Uma lógica em que as tochas apagam na chuva e apagam depois de algum tempo, quando você deixa elas colocadas no
> chão"; e a Q50 (b), "a cena no fogo volta". O padrão adotado pelo integrador em 26/11/2026 está no `04-ajustes-da-alpha.md` (J4). A
> causa, conferida no código: a `TorchBlock` do 1.20.1 não tem tique, estado aceso nem entidade de bloco (`TorchBlock.java:17-54`), e a
> encenação volta nula na luz ≥ 8, no raio da fogueira e perto do fogo (`LugarDeNascer.java:200-204`). O que não é do dono nem do padrão
> do pedido vai marcado **PROPOSTA do agente**.

## A escolha do tique (o pedido, A.1: "justifique na lista")

**O tique agendado do jogo, com um `@Inject` na cabeça do `ServerLevel.tickBlock`** (`ServerLevel.java:707-711`), e não o laço do servidor
sobre um índice:
- o jogo salva o tique agendado com o atraso RELATIVO (`SavedTick.java:66` e `:74`) e só o roda em chunk que tica: o relógio para com o
  chunk parado de graça, como a lenha da fogueira (o `cookTick` do `FogueiraMixin`);
- o jogo não repete o tique do mesmo lugar e do mesmo bloco (o conjunto `ticksPerPosition` do `LevelChunkTicks`): pôr de novo não dobra o
  pulso;
- o custo é um tique a cada 40 por luz com relógio, e nada nas outras; o laço pediria o índice dos chunks com relógio, refeito no carregar
  e no descarregar, e a conferência do chunk que tica a cada volta (mais código, e o índice velho é um defeito a mais);
- um só `@Inject` cobre a tocha, a de parede, as das almas, a lanterna e a abóbora acesa (nenhuma delas tem tique agendado no jogo; a
  tocha de redstone tem o dela e fica fora da lista). O outro jeito (um mixin que dá o `tick` a cada classe) pediria 3 mixins e o
  remapeamento de um método sem anotação.

## As linhas

| # | o que muda | onde | a prova |
|---|---|---|---|
| A1 | **O relógio** (a D1): a tocha que o JOGADOR põe (a comum e a das almas, no chão e na parede) ganha a duração sorteada de 3 a 6 min (a faixa da fogueira sem lenha, `Fogueiras.java:49-50`), a hora em que foi posta e a janela da chama baixa (20 a 40 s), num anexo persistente do chunk (`devilsden_criaturas:relogios`, o molde do `MarcaDoPosto.java:39-40` e `:140-144`), e o 1º pulso agendado para daqui a 40 tiques | `goals/abrigo/LuzesQueApagam.java` e `RelogiosDoChunk.java` (novos); o gancho no `mixin/BlocoPostoMixin.java:24-29` (depois do `MarcaDoPosto.aoPor`) | JUnit (a faixa, o codec que volta igual); GameTest (a posta pelo item ganha, a do `setBlock` não) |
| A2 | **O pulso** a cada 2 s: desconta 40 tiques, reagenda e, no fim, apaga; o tique de um lugar sem relógio (a tocha de antes, a do `setBlock`) não faz nada; o relógio de um lugar que já não tem a luz sai | `mixin/RelogioDaLuzMixin.java` (novo, no `ServerLevel.tickBlock`); `LuzesQueApagam.pulso` | GameTest: a tocha posta apaga no tempo |
| A3 | **A chuva** (a D2): em cada pulso, com o `level.isRainingAt(pos)` (o céu à vista e o bioma com chuva, `Level.java:761-776`), 25% de apagar: ~5 s na mediana, 95% em ~21 s. Debaixo de teto e nos biomas secos, só o tempo. As tempestades de areia e de poeira não apagam | `LuzesQueApagam.pulso` | JUnit (a mediana e o 95%); GameTest: na chuva a exposta apaga e a coberta não |
| A4 | **A chama baixa** (a D5): quando o resto chega à janela (20 a 40 s), a tocha vira a TOCHA BAIXA (luz 10; a das almas, luz 6), com a mesma face; a chama pequena, a fumaça e o estalo no `animateTick` | `blocos/BlocosDasLuzes.java`, `blocos/TochaBaixa.java`, `blocos/TochaBaixaNaParede.java` (novos) | GameTest: a chama baixa vem antes de apagar; a foto |
| A5 | **O apagar e o toco** (a D3): a tocha (acesa ou baixa) vira a TOCHA QUEIMADA (luz 0, no chão e na parede, com a face); o chiado da fogueira (`SonsDoAbrigo.java:87-90`), a fumaça (`sendParticles`) e o aviso `TOCHA_APAGOU` (com a causa: o tempo ou a chuva); a marca do posto passa ao bloco novo | `blocos/TochaQueimada.java`, `TochaQueimadaNaParede.java` (novos); `goals/abrigo/AvisosDoAbrigo.java:23-44` (o `TOCHA_APAGOU` e o `CHAMA_BAIXOU` no fim) | GameTest; o log `[abrigo] tocha_apagou` |
| A6 | **A textura por código**: a tocha queimada (a ponta carbonizada e a fuligem subindo pelo cabo em linha, não em mancha), a chama baixa (a brasa pequena) e a das almas; a lanterna apagada (o ferro e o vidro escurecido). Sem envelhecer (feitas agora pelo jogador) e sem copiar a arte do jogo (o desenho segue só a UV dos modelos `template_torch` e `template_lantern`) | `lab/gera_tochas.py` (novo): as 4 texturas, os modelos, os blockstates, as tabelas de loot e a prévia ampliada | a prévia 2×2 ampliada (a lição `o-icone-pequeno-engana`); a foto de longe |
| A7 | **O toco e a arrancada** (a D3 e a D4): a queimada solta um graveto; a acesa arrancada também, e nos primeiros 3 s depois de posta volta inteira. Pelo loot: as tabelas de `minecraft:blocks/torch` e `soul_torch` (a de parede usa a do chão) com a condição nova `devilsden_criaturas:luz_inteira` (verdadeira sem relógio, ou com menos de 60 tiques de posta) | `data/minecraft/loot_tables/blocks/` (novos: torch, soul_torch, lantern, soul_lantern, jack_o_lantern); `goals/abrigo/LuzInteira.java` (novo); as tabelas dos blocos novos | GameTest: a arrancada e a queimada dão graveto; nos 3 s volta inteira |
| A8 | **A lanterna e a abóbora acesa** (a D7): duram de 10 a 15 min; a lanterna e a abóbora não apagam na chuva. A lanterna vira a LANTERNA APAGADA (pendurada ou no chão), a abóbora volta a ser a abóbora entalhada do jogo, com a mesma face. A lanterna das almas e a tocha das almas seguem as irmãs | `LuzesQueApagam`; `BlocosDasLuzes` (a `lanterna_apagada`, um `LanternBlock` de luz 0) | GameTest: a lanterna e a abóbora queimam no tempo delas |
| A9 | **O pilar que afunda leva o relógio** (o pedido, A.8): no `porDeVolta`, junto da marca; e no bloco da coluna que desce (a abóbora acesa posta na coluna) | `goals/abrigo/RoerOAbrigo.java:590-596` (a coluna) e `:643-646` (o `porDeVolta`) | GameTest: o pilar leva o relógio |
| A10 | **A camada recortada** no cliente (sem ela, o fundo da textura sai preto) | `client/CamadaDasLuzes.java` (novo); uma linha no `DevilsDenCriaturasClient.java:17-22` (de costura) | a foto |
| A11 | **O shader**: a chama baixa no grupo da tocha acesa (o 10036) e a das almas no da tocha das almas (o 10043); a queimada e a lanterna apagada ficam fora (não brilham) | `pack/shaderpacks/DevilsDenShaders/shaders/block.properties:106` e `:127` | a foto com o shader |
| A12 | **Os nomes** dos blocos novos nas duas línguas | o `lang/pt_br.json` e o `en_us.json` (de costura) | o `LinguasDasCriaturasTest` |
| A13 | **O `/dd`**: `/dd criatura abrigo tocha` (as luzes com relógio a ≤ 8 blocos: o tipo, o resto, a janela, a idade), `tocha SEGUNDOS` (o resto delas) e `tocha relogio SEGUNDOS` (dá o relógio também à luz sem ele: a prova no jogo); `/dd criatura abrigo encenacoes` (a fração perto do fogo, a B5) | `goals/abrigo/ComandosDoAbrigo.java:46-62` (o mesmo `/dd` da `fogueira SEGUNDOS`) | a rodada das fotos |
| A14 | **Os mundos de antes**: a luz posta antes desta versão não tem relógio, fica acesa e volta inteira (a condição da A7) | o doc 21 e o `guia-para-jogar.md` | GameTest: a do `setBlock` (o mesmo caminho) |
| B1 | **O lugar da encenação** (a Q50 b): sai o "luz ≥ 8, raio da fogueira ou fogo a ≤ 4 → nulo"; volta o "+2 perto do fogo" do `66dda177^` (desde a medida de 28/11/2026, +1: a B5) (`LugarDeNascer.java:201-209` de lá), com o ", perto do fogo" no porquê. O fogo: a tag `minecraft:fire` (o fogo verde do vulcão junto), a fogueira acesa e, a D8 (1), a tocha e a lanterna acesas (a baixa também), na caixa de 9 × 4 × 9 de antes | `noite/LugarDeNascer.java:181-220` e `:325-345`; o javadoc `:36-42`; as constantes `noite/ParametrosDaNoite.java:139-146` | GameTest invertido: a luz e o raio servem, e a nota sobe com o fogo |
| B2 | **Nunca DENTRO do fogo**: a caixa dela (os pés e a cabeça) não pode ter bloco de fogo; vale para a encenação, a saída e a caçada (o `serve`) | `noite/LugarDeNascer.java:241-254` | GameTest: nunca dentro do fogo |
| B3 | **O recuo do calor** (a D8 (2)): o `FugirDoCalor` não age na encenada (`c.caca().livre()`, `Caca.java:761-763`); e, antes de ir embora (andando ou se enterrando), a encenada perto do fogo recua (o `Caca.recuar`: a marca RECUANDO e o evento 104, a ação "recuo" que já existe) por 1 a 2 s | `goals/abrigo/FugirDoCalor.java:43-51` e `:79-81`; `noite/Encenacao.java:79-86` (o passo novo RECUANDO) | GameTest: a encenada recua do calor e não foge |
| B4 | **A caçada continua nascendo só na luz 0** (a D8 (3)): o `daCacada` não muda | `noite/LugarDeNascer.java:65-82` (nada muda) | os GameTests da V5 de hoje |
| B5 | **A medida do fogo**: o GameTest `aFracaoDasEncenacoesPertoDoFogo` (12 tochas em anel a 24-64 blocos do jogador; cada encenação sorteia os lugares como o diretor e escolhe pela regra dele: o melhor de 3 por tique, o "boa" 5, o preferir) imprime a fração perto do fogo com o +2, o +1 e o +0 nos mesmos sorteios. Se passar de ~1 em 3, o +2 vira +1 (a `NOTA_PERTO_DO_FOGO`). ⚑ Medido em 28/11/2026, no cliente, na laje de grama plana (o roteiro `ajuste-j4-medida`): o vulto 33% perto do fogo com o +2 (40 de 120, na linha de ~1 em 3), 29% com o +1 e 0% com o +0; a revelação 23%, 20% e 7%; 7,6% e 9,3% dos sorteios caem perto do fogo. **Virou +1** (a margem para quem tem mais tochas que o modelo; a volta ao +2 é uma linha do `ParametrosDaNoite`). Os contadores do `/dd criatura abrigo encenacoes` zeram quando o servidor para e pelo `encenacoes zerar`. ⚑ Até 28/11/2026 a lista punha a medida nas arenas da V5-p2, onde ela não sai (a revisão: a caçadora ocupa a vaga principal, e o único fogo fica aos pés dela) | `noite/LugarDeNascer` (o `fogo` do `Achado`, o `zerarMedida`), `noite/TesteDaEncenacao` (o sorteio e a escolha), `GameTestsTochas` | o `[medida]` do GameTest (no cliente e no trem) |
| C1 | **Os GameTests** numa classe nova, `GameTestsTochas` (um lote por teste, `j4_*`), e o `aEncenacaoNuncaNaLuzNemNoFogo` invertido no `GameTestsV5` | `mods/dev/.../gametest/GameTestsTochas.java` (novo); `GameTestsV5.java:527-600`; o `fabric.mod.json` do dev (de costura) | o trem do integrador |
| C2 | **O JUnit** `LuzesQueApagamTest`: as durações, a janela, o pulso, a conta do modelo da chuva com as constantes (a mediana e o 95%; a prova da chuva no jogo é o GameTest), o codec do anexo (a prova do pilar é o GameTest `oPilarLevaORelogio`) | `mods/criaturas/src/test/.../LuzesQueApagamTest.java` (novo) | na vaga leve |
| C3 | **As fotos** num mundo novo: a tocha acesa, a chama baixa e a queimada, no chão e na parede, de perto e de longe, sem e com o shader; a lanterna apagada; a sequência de uma tocha só (o `tocha relogio`) | `mods/dev/roteiros/ajuste-j4-tochas.txt` (novo) | a prancha ANTES/DEPOIS em `ajustes-22-11/j4-*.jpg` |
| C4 | **Os docs**: o `21-as-criaturas.md` (as luzes do jogador, a 4.15 nova; a 4.1, a 4.7 e a 4.8; a 6.4 com a Q50 b), o `perguntas-ao-dono.md` (a Q50), o `plano.md`, o `pedidos/V5.md`, a `lista-v5.md` e o `guia-para-jogar.md` | os arquivos (de costura onde o comum diz) | o `python lab/t_docs.py` |

## As PROPOSTAS do agente (o pedido não diz; o integrador e o dono podem mudar)

1. **A chama baixa das almas** com a luz 6 (a comum cai de 14 para 10; a das almas, de 10 para 6, os mesmos −4). A tocha das almas não se
   faz no mundo (não há alma: o Nether está desligado), mas segue a irmã no criativo.
2. **A lanterna e a abóbora não têm bloco de chama baixa**: nos últimos 20 a 40 s o aviso delas é a fumaça e o estalo a cada pulso, sem a
   luz cair. O pedido (a D5) fala do bloco novo da tocha; uma lanterna e uma abóbora baixas pediriam 3 blocos e 2 texturas a mais.
3. **A lanterna apagada solta as 8 pepitas de ferro e um graveto** (a tocha de dentro vira graveto, como o toco; o ferro volta, e a
   receita do jogo refaz a lanterna com uma tocha nova). A acesa arrancada depois dos 3 s solta o mesmo. A abóbora acesa arrancada depois
   dos 3 s solta a abóbora entalhada e um graveto. A apagada e a queimada não têm item próprio (nada no inventário do criativo).
4. **A abóbora acesa não apaga na chuva** (a chama fica dentro dela), como a lanterna.
5. **O bônus perto do fogo só conta o fogo cuja luz chega aos pés dela** (a luz de bloco ali > 0): o fogo atrás da parede não a ilumina.
   Antes de 21/11 a caixa contava qualquer fogo. A abóbora acesa não conta como fogo (o pedido nomeia a tocha e a lanterna).
6. **O recuo vale antes de qualquer saída** (andando ou se enterrando), de 20 a 40 tiques no lugar (o `RECUO_MIN`/`MAX` do facho), sem andar
   para trás: a saída já vai para longe dele e para o escuro.
7. **"Nunca dentro do fogo" vale também para a caçada e para a saída** (o mesmo `serve`): na caçada já não acontecia (a luz 0).
8. **O aviso `CHAMA_BAIXOU`** no `AvisosDoAbrigo`, além do `TOCHA_APAGOU`: a prova da chama baixa no log.

## O que fica de fora (com a razão)

- **A tocha na mão** (a D6): fica como hoje, o padrão do pedido.
- **As tempestades de areia e de poeira apagando** (a D2): "não apagam, por ora".
- **A fogueira**: já queima lenha e apaga sozinha (a V4); nada muda nela.
- **A medida da fração numa noite de verdade**: a do GameTest (a B5) é a do modelo de 12 tochas; a de uma noite jogada (a trilha de tochas
  do dono, o CSV do registro: as linhas `vulto` e `revelacao` com o ", perto do fogo") fica para uma noite medida por roteiro, se o
  integrador quiser.
- **As digitais**: nenhuma muda. Nenhuma tocha é gerada ("nada gerado aceso"), a Q50 só mexe no diretor, e os blocos novos entram no
  registro sem tocar em nenhuma planta. A prova é o trem.

## O andamento (27/11/2026)

- **Feito no ramo `ajuste-j4`:** todas as linhas (A1 a A14, B1 a B5, C1 a C4) e a lição nova
  `o-bloco-que-muda-com-o-tempo-vai-no-tique-agendado` (com as duas linhas do índice; a contagem fica para a junção).
- **O JUnit** (26/11/2026, na vaga leve): o `LuzesQueApagamTest` 3 de 3 (a chuva: 4,9 s na mediana, 95% em 20,8 s, 94,5% até 20 s; a
  tocha de 3,0 a 6,0 min, a lanterna de 10,0 a 15,0, a janela de 20 a 40 s; o anexo volta igual); o `AbrigoTest` 5 de 5; o
  `LinguasDasCriaturasTest` 1 de 1. O módulo dev compila (o `:dev:compileJava`, 27/11/2026).
- **Os GameTests no cliente** (o roteiro `ajuste-j4-gametests`, 27/11/2026 23:14, o mundo Devils Den, a semente 20261003): 8 de 9 na 1ª
  rodada (o tempo e a chama baixa, o `setBlock`, o pilar, a lanterna e a abóbora, os blocos sem item, nunca dentro do fogo, o da V5
  invertido e a chuva, na Floresta Morta). O do graveto FALHOU ("a acesa arrancada depois dos 3 s: 1 tocha(s), 0 graveto(s)"): o relógio
  saía no `PlayerBlockBreakEvents.AFTER`, que a Fabric dispara no `Block.destroy`, ANTES do loot. Consertado no `41745d69`: o relógio da
  luz que saiu sai no próximo pulso (o tique que cai no lugar sem a luz). O do recuo (`aEncenadaRecuaDoCalorENaoFoge`) não roda no cliente
  (o diretor de verdade tica as encenações junto): vai só no trem.
- **A sequência no jogo** (o `/dd criatura abrigo tocha relogio 20`): a chama baixa no 1º pulso (`[abrigo] chama_baixou ... a tocha, a
  chama baixa`) e o apagar em 400 tiques (`[abrigo] tocha_apagou ... 20.0 s ... a tocha, pelo tempo`).
- **A 2ª rodada no cliente** (27/11/2026 23:32, com o conserto do `AFTER`): de novo 8 de 9; o do graveto passou da arrancada (o graveto
  depois dos 3 s) e caiu na queimada ("a queimada não deu o graveto: 0"). A causa: o `dropsLike` da tocha de parede pedia a tabela de loot
  da do chão ANTES do registro, e o jogo guarda o nome na 1ª chamada (o do ar, sem loot). Consertado no `f67171a4`: cada bloco se registra
  na hora em que nasce (o molde do `Blocks` do jogo); o GameTest dos blocos passou a conferir a tabela de cada um. A lição nova
  `o-dropslike-pede-o-bloco-ja-registrado`.
- **As fotos:** a 1ª rodada saiu com a câmera virada para o norte (o yaw 180 do `tp`), de costas para a cena; o roteiro foi refeito (o
  yaw 0, a laje sob cada câmera), e a 2ª rodada deu as pranchas sem o shader: `j4-tochas-de-perto.jpg`, `j4-tochas-de-longe-e-lanternas.jpg`
  e `j4-tocha-sequencia.jpg`, nesta pasta.
- **A rodada final no cliente** (28/11/2026 00:08, com o shader, `-Pdevilsden.render=iris`): os GameTests 9 de 9 (o do graveto inteiro:
  a arrancada depois dos 3 s dá graveto, a dos 3 s volta inteira, a queimada dá graveto, e o relógio sai no pulso seguinte; o dos
  blocos confere a tabela de loot de cada um); as pranchas com o shader `j4s-tochas-de-perto.jpg`, `j4s-tochas-de-longe-e-lanternas.jpg`
  e `j4s-tocha-sequencia.jpg` (a brasa da chama baixa brilha no grupo da tocha acesa; a poça de luz encolhe; a queimada fica escura).
- **Fica para o trem e para a junção:** o `aEncenadaRecuaDoCalorENaoFoge` (só no servidor de teste), a suíte inteira e as digitais (nenhuma
  deve mudar). A medida da fração perto do fogo saiu das arenas da V5-p2 (lá ela não acontece: a revisão, 28/11/2026) e virou o GameTest
  `aFracaoDasEncenacoesPertoDoFogo` (a B5).
- **A revisão independente** (28/11/2026, o `wf_36e9a114-655`: nenhum ALTO; um MÉDIO e três que o cético baixou, mais os baixos), toda
  consertada no ramo:
  - a medida da fração perto do fogo saiu das arenas e virou o GameTest `aFracaoDasEncenacoesPertoDoFogo` (a B5); os contadores do `/dd`
    zeram com o servidor e pelo `encenacoes zerar`. Medida no cliente, na laje plana: o vulto 33% com o +2 e 29% com o +1; virou +1;
  - nunca DENTRO da tocha nem da chama baixa (o `ehFogo` na caixa; o GameTest com a tocha nos pés);
  - o recuo também no raio da fogueira fora da caixa do bônus (o `calorAqui`; dois GameTests novos, só no trem: a 5 na horizontal com o
    raio 6 e 2 abaixo dos pés, com a criatura de semente escolhida pelo `TesteDaEncenacao.encenarAqui`);
  - o perdão de 3 s vale na chuva; o relógio órfão sai no `mover`; o JUnit perdeu a prova do pilar no método morto (o
    `RelogiosDoChunk.mover` saiu; a prova é o GameTest); o loot da lanterna e da abóbora no GameTest do graveto (os 4 casos); a B4 no teste
    invertido (o lugar na luz não serve à caçada); nenhum golem da abóbora no mundo do Devils Den (o `SemGolemDaAboboraMixin`);
  - os textos: o guia (a versão de teste depois da 0.2.1, e os mundos jogados na 0.2.1 ou antes com as tochas acesas), a B5 e a medida
    nesta lista, a Q50, a V5-07, o doc 21 (4.7, 4.8, 4.15, 6.4), a conta do modelo da chuva e os miúdos.
  - Os GameTests no cliente (28/11/2026 01:28): 9 de 9, com o graveto estendido, a tocha nos pés e a B4. O `Achado` ganhou o campo
    `fogo` e manteve o construtor de 6 campos (o `TesteDoDiretor` o usa).
- **O trem da junção 34** (o 34º expresso, 28/11/2026 ~07:15, o `67cfca17`): os GameTests no servidor de teste, 214 casos, 3 falhas, as
  três da J4. Reproduzido no ramo sozinho (o `365d87b2`, 196 casos): caíram os dois do recuo no raio; o da V5 passou. As causas:
  - **os dois do recuo no raio** (rodaram ali pela 1ª vez: no cliente, o diretor de verdade tica as encenações): dois defeitos. Do TESTE,
    a criatura nascia pelo `relativePos`, que no 1.20.1 gira 180° a mais: nasceu no espelho dos pés pela origem, 32 blocos atrás do
    jogador e a 62 da fogueira (a depuração: os pés em 343, -59, 1, ela em 281,5, -59, -0,5; a lição nova). Do JOGO, o
    `FontesDeCalor.atualizar` nunca varria na 1ª chamada sem alvo: o "agora − `Long.MIN_VALUE`" estoura para negativo, e a encenada parada
    no olhar, sem alvo e sem caminho, não sentia o raio da fogueira (a depuração: 0 varreduras do nascer ao sair andando). A 1ª chamada
    agora sempre varre. O arquivo é da família V-n (`navegacao/`), fora das da J4: a trava `Cr-navegacao`, tomada e solta nesta rodada.
  - **o da V5 invertido** (`aEncenacaoNaLuzEPertoDoFogoServe`, "a nota perto do fogo 4 (no escuro 0)"): do TESTE. O céu atrás só conta
    num chunk que tica, e o fim da linha (32 blocos além da cabeça) caía fora dos chunks forçados: no arranjo da junção, ainda sem ticar
    no t10 (a nota sem o céu, 0) e ticando no t25 (o céu 3 + o fogo 1). O teste força os chunks até 64 blocos do jogador e espera todos
    ticarem antes do 1º passo (a lição nova).
  - As provas: no ramo, os GameTests 196 de 196 no servidor de teste, e o JUnit `AbrigoTest` 5 de 5 e `LuzesQueApagamTest` 3 de 3 (o
    `FontesDeCalor` não tem JUnit: pede o mundo); na junção com o conserto por cima (um worktree temporário de `ajustes-int-34`,
    `d80f1159`, 08:26): os GameTests 214 de 214 no servidor de teste. A depuração do teste da V5, só nesse worktree: o fim da linha do
    céu sem ticar no t0 (a nota 0, sem o céu) e ticando no t10 (a nota 3, "contra o céu"); o 1º passo esperou todos os chunks até o t23.
