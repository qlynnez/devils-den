# A lista da J1: onde o jogador nasce, pela dificuldade (e a Q49 b)

atualizado: 26/11/2026
cobre: a 1ª tarefa da frente J1 da jogabilidade (o pedido `pedidos/J1.md`, as regras do `pedidos/comum.md` e do `pedidos/comum-jogabilidade.md`, a causa no `escopo.md`, seção "G1"): o que muda na Terra, nas Ruínas, no dev, no `lab/gera_terra.py` e nos docs, onde, e a prova de cada linha; as linhas citam o main de antes (`75f4226c`)

> O padrão é o do pedido (o integrador; o dono pode mudar): o Pacífico como o Fácil; um ponto sorteado numa calçada do miolo, e não o
> centro; o Hardcore pela semente, de 2 a 10 km e longe de tudo; o lugar escolhido uma vez, na criação. O que está marcado
> **PROPOSTA da frente** é escolha desta frente, com o porquê.

## 0. O que o código mostrou antes de mudar (conferido no 1.20.1 e no main)

- O `MinecraftServer.setInitialSpawn` (private static, `MinecraftServer.java:408`) roda só no mundo novo (`:353-356`), DEPOIS do
  `ServerWorldEvents.LOAD` do mundo principal (o `levels.put` da `:348`): a chave do roteiro (`ChaveDoRoteiro`) e a do Rodovias já
  estão lidas quando ele roda.
- O "Time elapsed" do jogo mede só o `prepareLevels` (os 441 chunks, `:474-508`): o tempo da escolha fica FORA dele. A linha
  `[nascer]` traz o tempo da escolha à parte, e a rodada soma os dois.
- Com o `spawnRadius` 0, o `fudgeSpawnLocation` põe o jogador no bloco de face de cima cheia mais alto da coluna
  (`PlayerRespawnLogic.getOverworldRespawnPos`, `:16-44`). A LAJE da calçada (o `LAJE_DE_CALCADA`, meio bloco: `Estrada.java:339-354`,
  `Leito.topoDaCalcada`, `Leito.java:33-39`) não tem a face de cima cheia: o jogo poria os pés DENTRO dela. Por isso a coluna da
  calçada com a laje é recusada pela conta, sem gerar nada; servem a calçada sem a laje (o ruído abaixo de `SEM_LAJE`) e a de meio
  bloco (a calçada inteira, `h + 2`).

## 1. O que muda

| # | o que muda | onde (o main de antes) | a prova |
|---|---|---|---|
| 1 | **O gancho na Terra:** o `NascerPelaDificuldadeMixin`, no HEAD do `MinecraftServer.setInitialSpawn`, cancelável. Age só no mundo do Devils Den (`DevilsDenTerra.ehMundoDevilsDen`) e fora do mundo de depuração; chama a escolha do `NascerDoMundo` (o gancho que as Ruínas preenchem, como o `TerrenoReservado.RESERVAS`). Sem escolha, com a escolha nula ou com erro, segue o caminho do jogo. O Baú bônus fica sem efeito como hoje (o `bonus_chest.json` do mod é `no_op`) | novos: `terra/.../mixin/NascerPelaDificuldadeMixin.java`, `terra/.../NascerDoMundo.java`; `devilsden_terra.mixins.json:5-12` (uma linha) | o build (o mixin aplica: `defaultRequire 1`); a rodada no jogo (a linha `[nascer]` e o ponto do `level.dat`) |
| 2 | **Fixar o ponto:** o `setSpawn` com os pés e a regra `spawnRadius` em 0, só se ela estiver no padrão (10) | no mixin novo | a rodada: o jogador entra no bloco do `/dd nascer` (o ponto e a posição dele na mesma linha) |
| 3 | **A tabela da dificuldade:** Hardcore o ermo; Difícil a vila; Normal, Fácil e Pacífico a metrópole (a do Fácil vira a megalópole quando ela existir: uma linha, o `alvo(Modo)`). Lida do `level.getDifficulty()` e do `server.isHardcore()` na criação | novo: `ruinas/.../nascer/OndeONascer.java` | o `OndeONascerTest` (a tabela) |
| 4 | **Os alvos pela conta, em anéis:** a metrópole e a vila mais perto de (0,0) pelas células em anéis (6.144 e 2.048), com a parada exata (a próxima volta fica a mais de `volta × célula` do ponto), e o 2º alvo de cada tipo. Lidos pelo `Rodovias.de(level).povoados()` (o `SalDosPovoados`, a mesma entrada do jogo: o mundo da J2 entra sozinho) | `OndeONascer.java` | o teste: as sementes 20261003 e a do dono dão os centros do escopo (a metrópole (-2720, -4573) e a vila (-615, -887); a metrópole (-2866, -5124) e a vila (359, 314)); em 200 sais, os anéis acham e batem com a busca bruta de 7×7 células; nenhum raio fixo (a J2) |
| 5 | **O ponto sorteado no miolo:** pela semente da cidade, um ponto a uma distância de `dMin` a 1/3 do raio, num rumo sorteado; ele vai para a calçada da rua mais perto da planta (o `Leito.em` e o `Leito.faixa`, a mesma conta da `Estrada`). `dMin`: 30 na metrópole (fora da rotatória, `PRACA = 26`), 3 na vila (fora do monumento). Na vila, a praça (o `PRACA = 9`) e as calçadas em volta | novo: `ruinas/.../nascer/OndeONascer.java` (os candidatos) | o teste: cada candidato é calçada da conta (ou a praça da vila), fica entre `dMin` e 1/3 do raio, não é o centro, e muda com a semente |
| 6 | **O Hardcore:** pontos sorteados pela semente do mundo (o `Povoados.dado`), uniformes num anel de 2 a 10 km; o ponto é recusado no vulcão (`proibido`), a menos de 1.000 da borda de vila ou metrópole, a menos de 200 da borda de uma ruína (as 3 × 3 células de ruína em volta, sem raio fixo: a revisão), a menos de 300 de rodovia (as da rede e os acessos) ou de trilho (o `Ferrovias.trilhosPerto`), e a menos de 200 de outro sítio (o `plantasPerto`, as quedas de avião e as reservas do `TerrenoReservado`: as indústrias, as bases, os presídios, os aterros, as subestações, as linhas, os helicópteros e as minas) | novos: `OndeONascer.java`, `ruinas/.../nascer/LongeDeTudo.java` | o teste: nas 2 sementes e em 200 sais, o ponto existe, fica no anel e passa pela conta do `LongeDeTudo` (sem as reservas do terreno, que pedem o mundo). O teste mede de novo, fora do `recusa` (com o `LongeDeTudo.distancia` e as constantes dele), o anel, o vulcão, as cidades, as ruínas, as rodovias da rede e os trilhos; as plantas de perto e as quedas de avião passam só pela conta (nos 200 sais, recusaram pontos 10 e 1 vezes); as reservas, pela reserva de mentira (`aReservaDoTerrenoRecusaOPonto`, desde a revisão) e pela rodada no jogo |
| 7 | **O ponto seguro, no mundo:** gera o chunk do candidato e anda em espiral (até 8 blocos) pelas colunas que a conta aceita. A coluna serve se: o bloco mais alto não-ar é o apoio (o céu à vista nos pés, pela altura do `WORLD_SURFACE`, sem depender da luz) e tem a face de cima cheia, sem líquido; os 3 blocos embaixo dele são cubos cheios; os pés batem com a conta (na calçada, o `Leito.topoDaCalcada` exato; na praça da vila, o piso da praça + 1; os dois ficam dentro do ±1 do chão da planta); no ermo, as 49 colunas do 7×7 ficam a ±2; no 5×5, de 3 abaixo do apoio até a cabeça (desde a revisão: a beira do lago de lava, 2 abaixo numa coluna vizinha), nenhum líquido, magma, fogo, fogueira nem bloco do vulcão. Depois de 48 colunas testadas, o próximo candidato (até 6), o 2º alvo e, por fim, o caminho do jogo | novo: `ruinas/.../nascer/LugarSeguro.java` (a regra pura sobre um `Mundo` lido; o leitor do jogo à parte) | o teste no mundo de mentira: recusa o telhado, o buraco, a lava (também 2 abaixo, na coluna do lado, desde a revisão), a laje, o que está debaixo de algo, e aceita a calçada boa; a rodada no jogo |
| 8 | **A linha `[nascer]` e o resultado:** o modo, o alvo (o tipo, o centro, o raio, a distância), o ponto, as recusas por motivo, os candidatos e o tempo da escolha; guardado por mundo (só a memória da sessão) para o `/dd nascer` | novo: `ruinas/.../nascer/NascerPelaDificuldade.java`; `DevilsDenRuinas.java:86` (uma linha: o registro) | a rodada: a linha no `saida_*.log` |
| 9 | **As rodadas do integrador:** o passo `mundo` ganha o 3º argumento, a dificuldade (`pacifico`, `facil`, `normal`, `dificil`, `hardcore`; o hardcore é Sobrevivência + Difícil + hardcore). Sem ele, o passo é o de hoje (Criativo, Normal) e PEDE o nascer do jogo ao mod dev (a `ChaveDoRoteiro`, no mesmo LOAD da chave da queda): nenhum roteiro antigo muda de lugar | `Roteiro.java:17, 66, 244`; `ExecutorRoteiro.java:336-359`; `ChaveDoRoteiro.java:60-96`; o `RoteiroTest` | o `RoteiroTest` (o 3º argumento válido e o inválido); a rodada: o mundo de 2 argumentos sai no ermo de hoje, com a linha `[nascer] ... o nascer do jogo, pedido pelo roteiro` |
| 10 | **O `/dd nascer`:** mostra a linha do mundo aberto (o modo, o alvo, o ponto, as recusas) e onde o jogador está; no mundo que não nasceu nesta sessão, o ponto do `level.dat` e a conta pura do alvo de hoje | `ComandosDev.java:160` (um `.then`) e um método novo | a rodada (o comando no roteiro) |
| 11 | **A Q49 (b), sem Java:** o `lab/gera_terra.py` ganha o `tags_da_tela()`, ao lado do `tipo_de_mundo()`, e grava `data/minecraft/tags/worldgen/world_preset/normal.json` e `extended.json` com `"replace": true` e só o `minecraft:normal`. O JSON do preset flat fica (o servidor de GameTest o pede pelo nome) | `lab/gera_terra.py:454-460, 501`; 2 JSON novos na Terra | o gerador roda e só os 2 JSON novos aparecem no `git status`; desde a revisão, o GameTest `GameTestsJ1.aTelaSoMostraODevilsDen` (as duas tags dão só o `minecraft:normal`, e o flat segue no registro: roda no trem); a foto da tela fica para conferir à mão (o roteiro não abre a tela) |
| 12 | **PROPOSTA da frente (feita):** no 1º JOIN (sem tempo de jogo, parado no ponto), virar o jogador para o ângulo gravado com o ponto: na calçada, AO LONGO DA RUA, para o lado do centro; na praça da vila, para o monumento. A 1ª versão olhava direto para o centro e deu na parede do prédio da frente (a 1ª rodada, 26/11/2026) | `NascerPelaDificuldade.virarNaPrimeiraEntrada`, `OndeONascer.yawNaCidade` | o teste (o olhar paralelo à rua e de frente para o centro); a foto do 1º olhar |

Não mudam: as plantas, os povoados, as grades, o kit da 1ª noite, o `LugarDeNascer` das criaturas (ele lê o `getSharedSpawnPos`, que
agora é o ponto novo), o servidor de GameTest (Superplano: o gancho não age nele), nenhum save existente (o `setInitialSpawn` não roda
no mundo já inicializado).

## 2. As provas

| prova | onde | o que confere |
|---|---|---|
| o teste da conta (a vaga leve) | `ruinas/src/test/.../nascer/OndeONascerTest.java` | a tabela; os centros das 2 sementes em cada modo; os 200 sais (os anéis acham e batem com a busca bruta; o Hardcore acha e fica longe de tudo); a mesma semente dá o mesmo lugar; os candidatos na calçada da conta; o ponto seguro no mundo de mentira |
| o teste do roteiro (a vaga leve) | `dev/src/test/.../RoteiroTest.java` | o passo `mundo` com a dificuldade e sem ela; o nome inválido |
| a rodada no jogo | `mods/dev/roteiros/j1-*.txt`, `rodada_em.sh`, mundos NOVOS | 2 sementes (20261003 e a do dono) × (o mundo de hoje + os 5 modos): a linha `[nascer]`, o "Time elapsed", o tempo da escolha e a foto do 1º olhar (às 6h, com a neblina, como o dono vê, e ao meio-dia) |
| a prancha | `prancha_fotos.py` | o 1º olhar de hoje (o ermo) e o de depois, em cada modo |
| as digitais | o trem | nenhuma das 79 muda (o escopo: a J1 só lê o mapa e grava o ponto no `level.dat`) |

## 3. Os docs

- `docs/arquitetura/06-o-chao-do-mundo.md`: "O tipo de mundo" (a tela só com o Devils Den) e uma seção nova, "Onde o jogador nasce";
- `docs/arquitetura/05-ferramentas-de-teste.md` (de costura): o passo `mundo` com a dificuldade e o `/dd nascer`;
- `docs/arquitetura/08-cidades-e-estradas.md` (de costura): uma linha que aponta para o nascer (quem lê a planta);
- `docs/design/estudos/alpha-jogavel/guia-para-jogar.md` (de costura): onde se nasce em cada dificuldade e o `spawn-protection=0` no
  servidor.

## 4. O que saiu (26/11/2026)

**Os testes** (a vaga leve, 20:33 a 20:36: `:ruinas:test --tests OndeONascerTest`, `:dev:test --tests RoteiroTest` e o
`:dev:compileClientJava`): o `OndeONascerTest` 7 de 7 verdes (45 s; os 200 sais, 39 s) e o `RoteiroTest` 23 de 23 (com o
`oMundoComADificuldade` e os 12 roteiros `j1-*` lidos pelo `Roteiro`).

| a semente | o Normal, o Fácil e o Pacífico (a metrópole) | o Difícil (a vila) | o Hardcore (o ermo) |
|---|---|---|---|
| 20261003 (as rodadas) | (-2720, -4573), a 5.321 da origem; o 2º alvo (4295, -5063) | (-615, -887), a 1.079; o 2º (1159, -1694) | (1113, 5526), a 5.637 |
| −977011983113982915 (o dono) | (-2866, -5124), a 5.871; o 2º (4653, -4343) | (359, 314), a 477; o 2º (560, -530) | (283, -7480), a 7.485 |

- Os centros das duas sementes batem com os do escopo (a conta da semente portada para Python, conferida contra o jogo na 20261003).
- **Os 200 sais:** os anéis acham sempre e batem com a busca bruta (7 × 7 células da metrópole, 9 × 9 da vila). A metrópole mais perto
  da origem: mediana 3.858, p90 5.779, máximo 10.878 (o escopo, em 300 mundos: 4,0 km, 6,2 km e o p99 10,3 km). A vila: mediana 1.132,
  p90 1.715, máximo 3.387. O Hardcore acha sempre: mediana de 3 pontos do anel, p90 7, máximo 16 (o teto é 400). As recusas pela conta
  nos 200: a vila 356, a metrópole 65, a ruína 36, o vulcão 23, a rodovia 11, os sítios (as plantas) 10, o trilho 4, a queda de avião
  1. O teste mediu de novo, fora do `recusa`, o anel, o vulcão, as cidades, as ruínas, as rodovias da rede e os trilhos do ponto
  escolhido; as plantas e as quedas passam só pela conta; as reservas do terreno ficaram de fora (nenhuma no teste).
- **Os candidatos:** nas duas metrópoles e nas duas vilas, os 6 candidatos têm coluna da conta na espiral (167 a 342 colunas; na vila,
  perto de metade na praça), todas na calçada de uma rua de povoado (ou na praça), fora do centro e do monumento, com os pés no topo inteiro da
  calçada, a ±1 do chão da rua.
- **O mundo de mentira:** o telhado (a altura e o oco), o buraco, a lava e o magma em volta, a lava no topo, a laje, o fio acima e o
  morro do lado no ermo são recusados; a coluna boa serve; a espiral cobre 17 × 17 sem repetir, e a busca pula o que a conta não
  aceita e para no máximo.

**A rodada no jogo** (`rodada_em.sh`, mundos NOVOS; a 1ª leva em 26/11/2026, das 20:41 às 20:49, e a 2ª em 27/11, das 23:42 às
00:04, depois do olhar ao longo da rua): os 12 mundos saíram (exit 0, "criando o mundo: 1" em cada), cada um com a linha `[nascer]`,
o `/dd nascer` e as 2 fotos. Nenhum ERROR no log, nenhum erro de tag nem de mixin.

| o mundo | onde nasceu (a linha `[nascer]`) | as recusas |
|---|---|---|
| a, hoje (o nascer do jogo) | o ermo perto da origem: o ponto (16, 192), o `spawnRadius` 10 | a linha "o nascer do jogo, pedido pelo roteiro" |
| a, Normal, Fácil e Pacífico | a metrópole (-2720, -4573), raio 485, a 5,3 km: os pés em (-2771, 64, -4600), a 58 do centro, yaw 0 | 1 candidato, nenhuma coluna recusada, 1 chunk lido |
| a, Difícil | a vila (-615, -887), raio 106, a 1,1 km: os pés em (-611, 68, -877), a 11 do centro (a calçada da cruz, de frente para a praça), yaw 180 | 1 candidato, nenhuma coluna recusada |
| a, Hardcore | o ermo em (1115, 61, 5529), a 5,6 km (o teste, sem as reservas, deu o mesmo ponto do anel: (1113, 5526)) | 6 pontos do anel pela conta (a metrópole 4, a rodovia 1, a ruína 1); 38 colunas no mundo (o chão acidentado 34, o oco 4) |
| b, hoje | o ermo perto da origem: o ponto (-48, 76, 144) (o do dono, na 0.2.0: (-48, 78, 144); o chão mudou com a B1) | — |
| b, Normal, Fácil e Pacífico | a metrópole (-2866, -5124), raio 425, a 5,9 km: os pés em (-2834, 72, -5218), a 99 do centro, yaw 90 | 1 candidato, nenhuma coluna recusada, 4 chunks |
| b, Difícil | a vila (359, 314), raio 140, a 0,5 km: os pés em (382, 70, 280), a 41 do centro, yaw 90 | 1 candidato, nenhuma coluna recusada, 2 chunks |
| b, Hardcore | o ermo em (280, 75, -7483), a 7,5 km (o teste: (283, -7480)) | 10 pontos pela conta (a vila 7, a metrópole 2, um sítio 1); 25 colunas (o chão acidentado) |

- Em todos, o jogador entrou no bloco do ponto (o `spawnRadius` 0 nos mundos da J1) e, na cidade, com o yaw do ponto (a virada da 1ª
  entrada). O mesmo ponto para o Normal, o Fácil e o Pacífico de uma semente: o ponto sai da semente, não da dificuldade.
- **O defeito que a rodada achou (e o conserto):** na 1ª leva, o 1º olhar ia direto para o centro e encostou na fachada do prédio da
  frente, a 2 blocos (a semente do dono, o Normal, yaw 19). Agora ele vai ao longo da rua, para o lado do centro (a linha 12): a rua com
  os prédios dos dois lados e, ao meio-dia, as torres da metrópole ao fundo.
- **As pranchas:** `j1-nascer-semente-a.jpg` e `j1-nascer-semente-b.jpg`, nesta pasta: em cada semente, o 1º olhar de hoje (o ermo) e o
  de cada modo, às 6h (a neblina da manhã, como o dono vê ao nascer) e ao meio-dia, do mesmo lugar e com o mesmo olhar.

**O tempo de criar o mundo, MEDIDO** (28/11/2026, das 00:30 às 00:37, dentro do `maquina_sozinha.sh`: os roteiros `j1-a-hoje`,
`j1-a-normal`, `j1-b-hoje` e `j1-b-normal`, cada um num cliente novo):

| o mundo | do "criando o mundo" ao "Starting" | do "Starting" ao "Preparing start region" (a escolha, ou o caminho do jogo) | o "Time elapsed" (os 441 chunks) | do "criando" ao jogador entrar |
|---|---|---|---|---|
| a, hoje | 5 s | 16 s (o caminho do jogo, 15 s) | 10,1 s | 34 s |
| a, Normal | 4 s | 17 s (a escolha, 16,3 s) | 15,7 s | 38 s |
| b, hoje | 4 s | 14 s (o caminho do jogo, 13 s) | 11,6 s | 32 s |
| b, Normal | 3 s | 20 s (a escolha, 18,7 s) | 15,4 s | 40 s |

- A metrópole custa **+4 a +8 s** no total (o escopo estimava +8 a +25 s). A escolha substitui o caminho do jogo, que já levava 13 a 15 s (o clima e a geração dos chunks da espiral perto da origem, que também
  faz nascer o Rodovias e os sítios; a vila, sem planta de metrópole, levou 11,7 e 14,4 s na rodada),
  e custa só +1 a +6 s a mais que ela; os 441 chunks da cidade, +4 a +5,6 s.
- Com a máquina dividida com outras frentes (as duas levas da rodada), a escolha foi de 11,7 s (a vila da 20261003) a 35 s (a metrópole
  do dono, com as vagas leves da J2 e a rodada da J4 rodando), e o total de 25 a 59 s.

## 5. A revisão independente (28/11/2026, o workflow `wf_0cb87f11-6ac`)

Nenhum ALTO; o médio caiu para BAIXO; o fallback do Hardcore foi refutado pela medida no chão gerado. Os consertos, pedidos pelo
integrador:

| # | o conserto | onde | a prova |
|---|---|---|---|
| R1 | **As ruínas do Hardcore pelas 3 × 3 células em volta, sem raio fixo.** Pela conta, o caso da ruína de raio 39 da J2 não existia: o centro da ruína fica a raio + 40 da borda da célula dela (o `Povoados.sortear`), e a ruína de uma célula fora do alcance antigo (200 + 34) teria a borda a mais de 274 do ponto. Mas a segurança dependia do raio e dessa margem; agora vale para qualquer raio até 440 (pelo centro, nunca pelo raio: o item 6 do `comum-jogabilidade.md`). As cidades já eram pelas 3 × 3 células de vila (até o raio 1.048); o porquê ficou no comentário | `LongeDeTudo.java` (o `RUINA_MAXIMA` saiu) | o `OndeONascerTest` (as sementes e os 200 sais, com o mesmo ponto); o integrador confere na junção com a J2 |
| R2 | **A prova do Hardcore:** o javadoc do teste e as linhas 6 e :78 desta lista dizem o que é medido de novo e o que passa só pela conta; o teste novo `aReservaDoTerrenoRecusaOPonto`, com uma reserva de mentira no 1º ponto aceito: a recusa é "um sítio (a reserva do terreno)" e o escolhido passa a ser o 2º ponto aceito | `OndeONascerTest.java` | o teste |
| R3 | **O 5 × 5 sem perigo desce a 3 abaixo do apoio** (`PERIGO_ABAIXO`): a lava 2 abaixo, na coluna do lado (a beira do lago do ermo, que o 7 × 7 aceita), passava | `LugarSeguro.java` | o caso novo no mundo de mentira (`PERIGO`) |
| R4 | **A prova barata da Q49:** o GameTest `aTelaSoMostraODevilsDen` confere no registro que as tags `normal` e `extended` dão só o `minecraft:normal` e que o preset flat existe | `dev/.../gametest/GameTestsJ1.java` (novo) e o `fabric.mod.json` do dev (uma linha, de costura) | roda no trem (os GameTests não cabem na vaga leve) |
| R5 | **Os textos:** o guia (a versão que trouxer a J1, e não a 0.2.1; o "Em volta" pela dificuldade; a semente 20261122); o javadoc do `limiteMs`; a nota dos roteiros do dono no doc 05 (eles seguem no nascer do jogo); a lição e o doc 06 (os 13 a 15 s são o caminho do jogo, o clima e os chunks da espiral, e não a "busca pelo clima"; a divisão da escolha não foi medida; o que o jogo faz separado do que a J1 exige; os 34 + 4 do Hardcore); o "yaw -0" (o ângulo com o + 0.0F) | os docs, `Roteiro.java`, `OndeONascer.java` | o `t_docs` |
| R6 | O `spawn-protection=0` para quem monta servidor fica com o integrador (a página da CurseForge, na junção) | — | — |
