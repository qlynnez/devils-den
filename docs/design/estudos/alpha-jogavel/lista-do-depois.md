# A lista do depois da Alpha: o que ficou conhecido, de gravidade baixa, sem segurar o main final

atualizado: 22/11/2026
cobre: os defeitos de gravidade baixa e os números de meta que as revisões independentes e a autoauditoria acharam e que ficaram para depois da Alpha (o main final `2287cc2b`, o 29º expresso, 22/11/2026; desde a junção 30, os dos ajustes de 22/11/2026), com a origem de cada um

> O critério do integrador (22/11/2026): só um defeito de jogo ALTO ou MÉDIO segura o main final; o resto vem para cá. **Nada aqui
> impede a Alpha.** As metas citadas são PROPOSTAS do plano e das listas, não números do dono; as perguntas ao dono estão no
> [[perguntas-ao-dono]], cada uma com o padrão. A porta da pasta é o [[LEIA]].

## A criatura e a 1ª noite (a V5-p1)

- **O teto de 60 s ainda corta o ensino depois de um contato tardio** (a revisão da 10ª onda, `wf_a2a82b5d-dcf`): no contato, o fim do
  ensino é o menor entre o teto e a duração; com o contato aos 55 s, sobram ~7 s. O conserto proposto: no contato, o fim do ensino passa
  a ser o agora mais a duração do ensino.
- **Depois do contato, a vista quebrada de sempre** (4 s a 12 blocos ou mais sem linha) ainda pode encerrar o ensino sem golpe num prédio
  grande, enquanto ela contorna a parede.
- **O golpe do ensino segurado pelo escudo** (o desconto do escudo; o bote na janela do escudo sai com 0) não tem teste próprio (a
  conferência da 8ª onda, `wf_1ff9a851-4c0`).
- **O orçamento das buscas** só gira com 3 ou mais buscas (a conferência: parcial, baixa).
- **O registro do diretor** diz "sumiu (volta depois do intervalo)" no fim do ensino pelos golpes, e ela não volta: é só o texto do log.

## O abrigo e a porta (a V4-p2)

- **No mundo do cliente, a criatura às vezes acha o jogador a sudeste da casa**, a 10 a 20 blocos, e a caçada "alcança" esse ponto falso:
  a porta posta não é forçada. Por isso o teste da largura 0,80 da porta forçada ficou opcional, e o da porta na N2 abre sozinho. A origem
  está na percepção, na memória ou na pista do ouvido, sem separar.
- **O teste da brecha no cômodo de pedregulho** é instável só no cliente; no trem, passa.
- **A busca da brecha com o dobro do teto** cobre prédios até ~11 × 11 de vão; num prédio maior, com a porta do outro lado, ela cava. É o
  limite escrito.

## Os números da autoauditoria (as metas propostas; a [[aa-1a]])

- **O A-01:** o corredor do sintético morre mais depois da onda (de 46% para 62%). Vai ao dono com a Q51.
- **O A-04:** o tempo presa no p95 fica em 2 a 3 s por minuto; a meta proposta é menos de 1 s.

## Os gráficos (a [[aa-1b]])

- **O O-1 (a Q54):** com o shader, a pele da criatura fica ~24% menos contrastada no Baixo, e o detalhe da pele quase some de perto. O
  padrão é aceitar na Alpha (o escuro também é terror). A alternativa é a G2, do anel 3: mapear a criatura no shader e medir de novo.
- **A V1.24**, a 2ª passada úmida da pele, não se distingue na foto em nenhum degrau; só o código a prova.

## O loot (dado ao dono)

- Dos 6 móveis que guardam mais perto do centro da metrópole, só 1 tinha itens. É ~29% dos guardados com a tabela, a conta da L1.

## Os carros (os ajustes de 22/11/2026)

- **A tampa da picape dupla com a traseira leve fica 1 px solta da dobradiça** (achada pelo `TampaPresaNaDobradicaTest` da B5 dos
  ajustes de 22/11/2026, a [[ajustes-22-11/lista-b5]]; confirmada pela revisão independente da junção 30, `wf_41b8eade-1a4`): nas formas
  1 e 5 da traseira (as leves), a tampa de pé desliza 1 px para a frente com a ponta batida (`lab/amassados.py`, `ponta`), e o pivô dela
  fica na face de fora (z 39). Aberta, pela geração ou pelo jogador, ela fica a 1 px (1/16 de bloco) da dobradiça: o defeito da B5 em
  escala pequena. Já existia antes da B5 e fica fora da família do hatch. O conserto proposto: não deslizar a tampa da picape dupla nas
  formas leves, ou mover o pivô junto; gerar a picape dupla de novo e tirar a linha `SOLTA_CONHECIDA` do
  `mods/carros/src/test/java/com/devilsden/carros/TampaPresaNaDobradicaTest.java:61` (e o `SOLTA_CONHECIDA_PX` da :62). O teste pede isso
  sozinho: ele falha quando a tampa conhecida passa a encostar.

## Os textos

- **A V5-AA-23 da [[lista-v5]]** cita um GameTest do bote na janela que o `027046f1` trocou pelo do golpe na janela de outra fonte; o caso
  do bote ficou só no JUnit.
- **O contrato da pista e a regra da caça da V4** ainda dizem "nunca o bloco do jogador" (na classe do contexto da noite, na da caça, na
  da criatura e nas linhas 14 e 15 da [[lista-v4p1]]). Falta dizer: "fora a de ensino, que até o contato recebe os pés dele".
- **Uma lição em `docs/aprendizados/`:** não agendar em massa dentro de um agendado do GameTest. No 27º, o agendado rodou 2 vezes e
  nasceram 2 criaturas.

## A decoração (a B4 dos ajustes, nada dentro de nada)

- **O passe final da B4 não cobre a base, a indústria, o lixo do térreo nem os guardados** (a revisão da junção 30, 22/11/2026). As listas
  deles não passam pelo `Interiores.parteDois` (o `InterioresDaBase`, o `InterioresDaIndustria`, o `Rua4D.noTerreo` e o baú que vira móvel
  no `Mobiliar`), e os arquivos são de outra família. A medida: nas 120 bases da amostra do `InterioresDaBaseTest`, 45 brigas em 33.839 peças (0,13%); nas 720 obras da indústria do `Frente4ATest`, 68 em 94.174 (0,07%; a maior parte, 22, o armário de aço contra a porta-pallet); o lixo do térreo e os guardados não têm medida própria, mas o save novo da B4 (todos os blocos da decoração da área das fotos, com eles) deu 0 pares (o `NadaDentroDeNadaTest.aBaseEAIndustriaForaDoPasse` e o `--conta`, 22/11/2026). Para o dono decidir: estender o passe a essas listas (a mesma
  conta, o `CaixasDaMobilia.brigas`, no fim de cada uma). A origem: a [[ajustes-22-11/lista-b4]] e o doc [[../../../arquitetura/14-a-decoracao]].

## O relevo e as ruínas (a B1 e a B2 dos ajustes de 22/11/2026)

- **Os pedaços pequenos rente ao chão**, que não vêm do relevo: as tampas finas de lama seca sobre as ravinas, os degraus dos espinhos de
  rocha e o escombro das crateras. O piso do factor não os pega. Um conserto à parte custa ~15 a 30 M eq (o escopo da B1).
- **A trava do relevo e a alternativa do dono:** se o dono escolher o piso só no `sloped_cheese` (para o fundo das covas não virar pedra), a
  trava do `gera_terra.py` e o `RelevoDoErmoTest` precisam aceitar essa forma (a conferência `wf_90a92db3-9b4`).
- **O texto da trava da B1:** uma tampa de ravina de 118 blocos do save do dono entra na trava, e os 36 ALTOS de fora não são todos
  "pequenos". Falta ajustar a frase no doc 06 e na lição.
- **O doc 08 da B2:** o "Onde quebra" ficou com o número velho das ruínas sem prédio. Os alvos novos do roteiro `ajuste-b2-ruina` tiram a
  casa B do print do quadro na rodada ANTES (o main).

## As defensas (a B3 dos ajustes de 22/11/2026)

- **Os bloqueios militares nas rodovias tortas** têm o mesmo defeito que a defensa tinha: a concertina, as barreiras em chicana e os sacos
  de areia, em 4 direções e em escada.
- **A colisão em cima da ponta que desce:** o servidor monta a forma como se as duas pontas continuassem, e o desenho desce até o chão. Perto
  de uma ponta, o jogador esbarra numa caixa mais alta que a lâmina.
- **O dono e o vizinho que decidem diferente:** com a existência pelo chão de cada coluna, o poste de luz pode ficar onde a lâmina passa, e a
  cabeceira da ponte pode ficar sem a mureta e sem a lâmina, quando o chão das duas colunas dá "onde" diferentes. É raro.
- **A cruz da 3R e o contrato `amassadas`** continuam pelo chão cru e podem discordar da defensa nas pontes de carver e de cratera.
- **Os docs da B3 depois da opção (b):** a abertura da `lista-b3` ainda diz que a existência é pelo chão cru, e algumas provas da lista não
  têm teste.

## A decoração, os restos da conferência (a B4)

- Nenhum teste exercita o `composto()` (o lado a lado, o mesmo y, o teto).
- A medida do heap conta só os vetores; com o mapa das chaves, a tabela passa dos 4 MB que o `aTabelaCabeNoHeap` diz limitar.
- A medida da base e da indústria fora do passe custa ~102 s em cada trem e não afirma nada.

## A fábrica (o integrador)

- **O build do expresso deve parar o daemon do Gradle no fim** (o `gradlew --stop`). Assim a fumaça da P1 e as rodadas com a máquina
  sozinha não acham ~2 GB presos: em 22/11, a trava de memória recusou o M8 duas vezes.
