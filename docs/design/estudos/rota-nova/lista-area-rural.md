# A lista da área rural (a AR0 da rota nova)

atualizado: 28/11/2026
cobre: a lista executável da área rural (a AR0 a pede no [[plano]], seção 3.8): uma linha por coisa a fazer, agrupadas pela frente (a AR0b, a medida da oferta, antes de todas; AR1 o sítio e as plantações, AR2 a sede, a colônia e as construções, AR3 os veículos rurais, AR4 a fazenda por dentro; a AR1 e a AR2 divididas em duas e a AR3 em três pela regra 12), cada uma com o onde, a prova pedida e o custo; as linhas que vão para a 9.1 e para a 9.10; a conta por frente e por letra. Corrigida pela crítica de 28/11/2026 (a última seção do [[estudo-area-rural]])

**De onde vem.** O molde é a [[lista-do-fecho]] (e a `lista.md` da decoração 3). O porquê de cada linha, o código de hoje, a pesquisa e as
perguntas estão no [[estudo-area-rural]]. Tudo é PROPOSTA do agente, salvo o que o código já tem e as palavras do dono: estas vão entre
aspas, e a fonte da linha diz "o dono", com a data. As aspas sem o dono são nomes (o motivo "mancha pequena" do censo, a linha "raras a
até 512" do `Relatorio`, o campo "Onde"). O que vem do [[plano]] (a fonte "plano 3.8") é PROPOSTA dele, e não leva aspas.

**Como ler uma linha.** `- [ ] **A** o item · **AR1a** · [o dono, 18/10/2026; estudo §5.1]`:
- **A letra:** A é o que o dono nomeou, e também a infraestrutura sem a qual o item A não existe; B é o que completa a cena; C é o detalhe.
- **A frente** é a que faz. A AR1 e a AR2 vão em duas partes (a e b) e a AR3 em três (a, b e c), porque nenhuma frente passa de 90 M eq no
  topo (a regra 12 da seção 3.0 do [[plano]]). A AR0b é a medida que o estudo não fez.
- **Entre colchetes:** a fonte: o dono (com a data), o plano (3.8) ou a seção do [[estudo-area-rural]].

Embaixo vêm três campos:
- **Onde:** o lugar que tem de receber o item;
- **Prova:** o que a foto ou o teste tem de mostrar para riscar a linha;
- **Custo:** em M eq, sem o custo fixo da frente (15 no alvo, 20 no teto; na AR0b, sem worktree de mod nem build, 5 e 8). A régua é de ~9
  M eq por ponto da semanal.

Os sinais:
- ⚑ o objeto que o dono pediu;
- ◆ muda um desenho ou uma conta que outros mods leem;
- **?dono** depende de uma pergunta ao dono ([[estudo-area-rural]], seção 7: P38 a P47).

Os caminhos de código são relativos a `mods/<mod>/src/main/java/com/devilsden/<mod>/`; "doc NN" é o `docs/arquitetura/NN-*.md`.

**A prova comum a toda linha** (não se repete embaixo):
- a chave da rota nova: a fazenda só no mundo novo; o mundo velho reaberto não ganha fazenda; com a chave desligada, as digitais de hoje
  saem exatas (a regra 14);
- a `RegraDaAR<n>` da frente, com a regra de antes exata, só nos testes (a regra 5);
- as regras do dono: água nenhuma (o açude, o cocho e a caixa d'água secos; as poças da Terra seguem a regra da 9.1 e a P38); nenhum mob (o
  curral vazio); nenhum baú (o loot nos móveis e nos veículos: "qualquer tipo de veículo pode ter loot dentro dele", o dono, 19/11/2026);
  nada aceso, nada de fogo nem de lava (só o queimado e a ferrugem); nada flutuando (os `Presos*Test` e a regra do chão); tudo envelhecido
  ~200 anos;
- nenhum detalhe em todas: cada item com a chance por porte da tabela do [[estudo-area-rural]] (§5.1), de 20 a 60% dos lugares dele e até
  80% o que define o lugar (a regra 7);
- o medidor: a fazenda é lugar raro e se conta num censo do mundo inteiro, não na caminhada
  (`docs/aprendizados/a-caminhada-nao-ve-o-lugar-raro.md`); cada item em TODOS os lugares do "Onde"; um zero é defeito;
- o build verde e as fotos no mundo `teste_rn_ar<n>` (a semente 20261003): de perto (a 3 blocos), de longe e por dentro com a visão
  noturna, nos pontos que o `/dd` achou;
- os docs da família (o do M9, o 09, o 14 e o 22) e o `python lab/t_docs.py`.

## AR0b — A medida da oferta (antes das perguntas)

- [x] **A** a medida da oferta da Floresta (o passo 0), antes das P38 a P40 · **AR0b** · [estudo §3.1 e §5.1]
  Onde: o `/dd biomas` em 2 sementes, numa área de ~33 × 33 km (`dev/mapa/AmostraBiomas.java`); o `lab/analisa_biomas.py` ganha a
  transformada de distância sobre a máscara da Floresta. Só lê o mundo do main e o lab: não depende da B4 nem da 9.1, e roda quando a
  cota deixar.
  Prova: a tabela da fração da Floresta com o raio inscrito de 25, 50, 80, 150 e 250 ou mais (80, 150 e 250 são as meias pegadas do
  sítio, da média e da grande), das manchas por 100 km² em cada faixa e de quantas grandes cabem num mundo de 98 × 98 km (a reserva da
  P40), no doc 06. Custo: 4-8.
  **Feito (28/11/2026, o ramo `rota-ar0b`):** os roteiros `rota-ar0b` e `rota-ar0b-dono` (32,8 × 32,8 km a cada 8 blocos, em 16
  ladrilhos), o `--oferta` do `lab/analisa_biomas.py` e o `lab/test_analisa_biomas.py`; a tabela, os dois critérios e a prancha
  ([`ar0b-floresta-faixas.jpg`](ar0b-floresta-faixas.jpg)) no doc 06, "A oferta da Floresta Morta para as fazendas". O resultado, em
  manchas onde o porte cabe por 100 km² (o disco todo na Floresta / a pegada com 80%, a regra da P38): o sítio, ~55 / ~70; a média,
  ~12 / ~27; a grande, 0,22 e 0 / 5,50 e 3,74, isto é, ~10 / ~440 manchas por mundo de 98 × 98 km (não fazendas). Pelo disco, nenhuma
  nos 1.074 km² medidos da semente do dono (o maior raio, 243). A consequência (a P40 como a escolha do critério, com o padrão da P38:
  a reserva não dispara) está no [[estudo-area-rural]] (§5.1).

## AR1 — O sítio e as plantações (as Ruínas)

### AR1a — O sítio

- [ ] **A** as fazendas só na Floresta Morta, "ainda mais raras": a conta pura do sítio ⚑ ◆ · **AR1a** · [o dono, 18/10 e 14/11/2026; estudo §5.1] ?dono (P39)
  Onde: uma conta pura nova de nível 9 (PROPOSTA: `ruinas/fazenda/FazendasDoMundo.java`), na grade de 10 km da 9.1, com o sal dela; o
  centro do núcleo num ponto de Floresta (o `Piso.DE_TERRA`, `ruinas/estrada/Piso.java:35`, pelo leitor do bioma da 9.1); até 48
  tentativas por célula, no molde da queda H2 (`ruinas/estrada/QuedasDoMundo.java:542-554`); as recusas da 9.1 (os obstáculos, a rodovia,
  o trilho, as ruínas, o vulcão) e o desnível do núcleo; o registro no `TerrenoReservado` e na `RESERVAS_DA_ROTA_NOVA` da B4; o
  `sitioDaVariacao` (`ruinas/estrada/Rodovias.java:365`).
  Prova:
  - o censo nos mundos sintéticos e num de 98 × 98 km: as sorteadas, as achadas e os motivos das recusas (o bioma, o desnível, o
    obstáculo), no molde do `Pistas.motivos()` (`ruinas/povoado/Pistas.java:597`);
  - as achadas na faixa da P39 (o padrão: de 0,25 a 0,40 por 100 km²);
  - o centro de toda fazenda na Floresta, conferido pelo bioma do jogo;
  - o `/dd ir fazenda`, o `/dd contar` célula a célula e a linha "raras a até 512" no `Relatorio`.

  Custo: 14-20.
- [ ] **A** o porte que a mancha decide: o sítio, a média e a grande ⚑ · **AR1a** · [o dono: "fazendas", "grandes plantações"; estudo §5.1] ?dono (P40)
  Onde: o porte sorteado na proporção da P40 (o padrão: 60, 30 e 10%) pede o núcleo, o número de talhões e a chance de cada item (a
  tabela do estudo §5.1); se a mancha não tem lugar para o mínimo do porte, ele desce um (a grande vira média, a média vira sítio); se nem
  o sítio cabe, a célula fica sem fazenda (o motivo "mancha pequena"). O "cabe" é o critério da P40: o padrão é o da P38 (a pegada com 80%
  ou mais de Floresta). A reserva da P40: a AR0b mediu ~440 manchas por mundo de 98 × 98 km onde a grande cabe por esse critério, e ~10
  pelo disco todo na Floresta; com o padrão, ela não dispara, e o armazém de grãos e a colheitadeira ficam na grande.
  Prova: o censo dá a escada achada dos portes contra a sorteada, e o motivo de cada descida; nenhum porte em zero; cada item na faixa da
  chance dele. Custo: 4-6.
- [ ] **A** os talhões das "grandes plantações" ⚑ · **AR1a** · [o dono, 14/11/2026; estudo §5.2] ?dono (P38)
  Onde: os talhões retangulares de 48 a 192 de lado (o sítio, 1 a 2; a média, 2 a 4; a grande, 4 a 8, com a soma até ~180 mil m² e o pivô
  dentro dela), no rumo da fazenda, cada um aceito só com 80% ou mais das amostras na Floresta; os carreadores de terra batida de 6 de
  largo entre eles; nada da lavoura no núcleo, no acesso nem a menos de 3 dos obstáculos.
  Prova: o teste da conta, com a fração de Floresta de cada talhão aceito e a soma dentro da pegada do porte; nenhum talhão sobre outro nem
  sobre o núcleo; a foto do alto com o desenho dos talhões e dos carreadores. Custo: 6-10.
- [ ] **A** o chão do sítio: o núcleo num patamar e a lavoura no relevo · **AR1a** · [estudo §5.2]
  Onde: o núcleo aplainado, com o desnível do chão cru até 16 numa grade de 24 (o da base militar: `ruinas/militar/Bases.java:111-112`; o
  `Greide.chaoEm`, `ruinas/estrada/Greide.java:444`); a lavoura e os carreadores seguem o chão, coluna a coluna (no molde da cava da
  mina); a vegetação da Floresta sai do núcleo e dos carreadores (o passo das Ruínas roda depois das árvores:
  `ruinas/DevilsDenRuinas.java:81-82`), e na lavoura fica um resto, por chance (de 0 a 1 árvore morta por chunk).
  Prova: nada da lavoura no ar nem enterrado (um teste por coluna); a foto do talhão no morro; nenhum galho de árvore dentro das
  construções (a lição `docs/aprendizados/a-feature-do-vizinho-escreve-no-chao-de-antes.md`); nenhum fluido da Terra no núcleo, nos
  carreadores nem no acesso (a regra da 9.1, PROPOSTA do plano; nas lavouras, a P38).
  Custo: 5-8.
- [ ] **B** a estrada de terra batida até a rodovia ◆ · **AR1a** · [estudo §5.2] ?dono (P42)
  Onde: o acesso da 9.1 (o perfil do `Greide` num trecho só dele), de 4 a 6 de largo e até ~400, com o material da estrada da porteira (a
  terra grossa cada vez mais rala: `ruinas/estrada/CercaDaRodovia.java:605`) e as duas trilhas das rodas; a porteira na cerca da rodovia
  é a linha da 9.1.
  Prova: a foto da porteira na rodovia e da estrada até a sede; nenhum acesso cruza um trilho, uma linha ou uma ruína (a prova da 9.1).
  Custo: 5-8.
- [ ] **C** a placa da fazenda e o mata-burro · **AR1a** · [estudo §5.7]
  Onde: a placa de tábua pintada à mão na porteira (o nome livre, sem marca; de pé, torta ou caída) e a grade do mata-burro no acesso, por
  chance.
  Prova: a foto das duas; o medidor no teto de cada uma (nem toda fazenda). Custo: 2-3.

### AR1b — As plantações mortas

- [ ] **A** os blocos da plantação morta ⚑ · **AR1b** · [o dono, 18/10/2026: "A plantação estará morta"; estudo §3.6 e §5.4]
  Onde: os blocos novos nas Ruínas (PROPOSTA: `BlocosDaFazenda`; os ids em português, sem acento): `lavoura_seca` (o chão do talhão: o
  sulco e o camalhão nos 2 rumos, o torrão rachado), `palhada`, `soja_seca` (1 de altura), `colmo_seco` (o milho e a cana, empilhável até
  3: inteiro, partido, tombado), `cafe_morto` (o arbusto de galho cinza, 2 de altura) e `capim_seco` (1 e 2). Sem tick, sem umidade, sem
  crescer e fora da tag `minecraft:crops` (a chuva ácida mata a plantação de cima: `atmosfera/chuva/ChuvaAcida.java:88-91`). As texturas
  por código (`lab/gera_texturas.py`).
  Prova: a vitrine dos blocos nos estados; o teste de que nenhum tem tick nem está na tag; o `Presos*Test` (o colmo só sobre o chão ou sobre
  outro colmo); a foto na chuva ácida, com nada sumindo. Custo: 14-20.
- [ ] **A** as fileiras de cada cultura ⚑ · **AR1b** · [o dono, 14/11/2026: "com as grandes plantações"; estudo §5.4] ?dono (P41)
  Onde: a função por coluna do talhão, com as linhas no rumo dele: a soja a cada 2 (1 de altura); o milho a cada 2 (2); a cana a cada 2
  (3); o café a cada 3 (2); de 1 a 3 culturas por fazenda; as falhas, as frestas, os tombados, o capim nas entrelinhas e na borda.
  Prova: o medidor com as 4 culturas no censo, nenhuma em zero; a foto de dentro de um milharal e de um canavial (as frestas, a visão);
  nenhuma lavoura igual em toda fazenda. Custo: 8-12.
- [ ] **B** o fardo de palha velho · **AR1b** · [estudo §5.4]
  Onde: o bloco novo `fardo_de_palha` (o redondo e o quadrado: inteiro, podre, desmanchado), largado na lavoura; o lugar no curral é da
  AR2a, e no galpão, da AR4 (a carga da carroça é desenho do modelo, da AR3a).
  Prova: a vitrine; a foto de um fardo na lavoura. Custo: 2-4.
- [ ] **B** o pivô de irrigação parado · **AR1b** · [plano 3.8; estudo §5.4] ?dono (P43)
  Onde: só na grande, pela chance: um talhão redondo de raio 40 a 96, contado na soma dos talhões; a torre do centro e os lances de tubo em
  treliça sobre 5 a 12 torres de rodas; algumas torres tombadas e um lance caído; o círculo de terra rachada do raio dele.
  Prova: a foto de longe do círculo e a de perto da torre tombada; o lance caído no chão, nada no ar. Custo: 8-12.
- [ ] **B** o açude seco · **AR1b** · [plano 3.8; a regra do dono: água nenhuma]
  Onde: na média e na grande, por chance: a bacia rasa de 15 a 30, a barragem de terra, o sangradouro e o fundo de barro rachado (o barro
  compactado do jogo e a terra grossa), sem líquido nenhum.
  Prova: 0 bloco de água na fazenda (a regra do dono); as poças da Terra só onde a P38 deixar; a foto. Custo: 4-6.
- [ ] **C** o espantalho · **AR1b** · [estudo §5.7]
  Onde: a cruz de pau com a roupa podre e o chapéu, na lavoura, de pé, torto ou caído, em ~1 de cada 3 fazendas.
  Prova: a foto de dia e de noite; o teto do medidor. Custo: 2-3.

## AR2 — A sede, a colônia e as construções (as Ruínas)

**Os 6 tipos novos de prédio** (a sede, o armazém de grãos, a casa de ferramentas, o depósito, a tulha e o galpão de máquinas): cada um no
fim do `Predio.Tipo`, com o switch do `Arquiteto` (`ruinas/cidade/Arquiteto.java:168`), a categoria do loot no `categoriaDoLoot` (:2451),
o `p.tipo() ==` pelo grep e a linha no `Ambiente.POR_NOME` da decoração no mesmo commit, com NENHUM até a AR4. O molde é o do PRESIDIO,
cuja linha entrou antes do tipo (`decoracao/Ambiente.java:272`); sem a linha, o `InterioresTest` reprova e o build quebra
(`mods/decoracao/src/test/java/com/devilsden/decoracao/InterioresTest.java:519-521`). O `decoracao/Ambiente.java` entra nas famílias da AR2a
e da AR2b, e as linhas desses tipos levam o ◆.

### AR2a — O núcleo de morar

- [ ] **A** a planta do núcleo ⚑ ◆ · **AR2a** · [o dono: "fazendas"; estudo §4.1 e §5.2]
  Onde: a planta pura do núcleo (PROPOSTA: `ruinas/fazenda/PlantaDaFazenda.java`): o terreiro no meio, a sede de frente para ele, a tulha e
  os galpões em volta, a colônia em fileira, o curral do outro lado, os silos e o armazém perto do acesso; espelhada, girada e com o lugar
  de cada um por dado, e cada construção pela chance do porte (o estudo §5.1); um núcleo por porte (~50, ~90 e ~140 de lado); entregue ao
  Carros e à decoração pelo `plantasDeForaPerto` da 9.1.
  Prova: o teste da planta (nada sobre nada, tudo dentro do patamar); as digitais da planta; a foto do alto de um núcleo de cada porte.
  Custo: 8-12.
- [ ] **A** as casas simples: a colônia e a casa do sítio ⚑ · **AR2a** · [o dono, 18/10/2026: "casas simples"]
  Onde: a colônia de 3 a 10 casas de ~5 × 8, de tábua ou de reboco, em fileira, com a rua de terra de 4 na frente (a média e a grande); a
  casa do sítio. As duas são a casa de 1 andar no estilo MADEIRA ou REBOCO (`ruinas/cidade/Predio.java:94`), sem o muro do lote e sem o
  ar-condicionado. O `Tipo.CASA` de hoje não sai assim: o desenho de toda casa chama o `muroDoLote` (`ruinas/cidade/Arquiteto.java:265`),
  que põe o muro ou a grade em metade delas (:803-809), e o AR_CONDICIONADO por chance (:246-247, :262-263). A saída (PROPOSTA): a variante
  da colônia no desenho da casa, atrás da `RegraDaAR2a` e da chave, com as digitais das cidades exatas; ou o tipo COLONIA no fim do enum,
  com a linha no `POR_NOME`.
  Prova: as digitais das casas das cidades exatas; a foto da fileira e a da casa do sítio, sem muro; nem todas iguais (o estado, o
  telhado, a janela). Custo: 6-10.
- [ ] **B** o casarão da sede ◆ · **AR2a** · [plano 3.8; estudo §4.4 e §5.3]
  Onde: na média e na grande, um tipo novo no fim do `Predio.Tipo` (PROPOSTA: SEDE_DA_FAZENDA): o casarão de 1 ou 2 andares (até ~15 × 25
  na grande), a varanda corrida, o telhado de telha de 4 águas, o reboco caído com o tijolo à mostra; o switch, a categoria 'casa' e a
  linha no `POR_NOME` (o quadro acima).
  Prova: a foto de frente e a da varanda; o tipo no fim do enum (nenhum ordinal anda); o `LootTest` com as 14 categorias; o
  `InterioresTest` verde. Custo: 7-11.
- [ ] **B** o terreiro · **AR2a** · [plano 3.8; estudo §4.1]
  Onde: a laje de tijolo ou de cimento de 20 a 30 de lado diante da sede, rachada, com o capim nas juntas e os drenos; na média e na grande.
  Prova: a foto do alto. Custo: 2-4.
- [ ] **B** o curral vazio, com o cocho seco · **AR2a** · [plano 3.8; a regra do dono: nenhum mob]
  Onde: o cercado de tábua e mourão de 12 × 16 a 20 × 30, com o tronco (o brete) e a porteira; o cocho seco (um bloco novo); o fardo de
  palha velho (a AR1b) encostado, por chance; na média e na grande, e o pequeno no sítio, por chance.
  Prova: 0 entidade viva; a foto do curral e do cocho. Custo: 5-8.
- [ ] **B** a cerca de arame e as porteiras da fazenda · **AR2a** · [plano 3.8; estudo §3.3]
  Onde: um planejador novo dos fios do perímetro, do pasto e do curral sobre a `FichaDosFios` (a `fita` e o `noChao`:
  `ruinas/estrada/FichaDosFios.java:158`, :189), com o mesmo MOURAO e a mesma PORTEIRA da cerca da rodovia (`ruinas/BlocosDaCerca.java:35`,
  :43); os fios arrebentados e os mourões caídos, por dado.
  Prova: a foto da cerca no morro (o fio segue o chão); nenhum mourão no carreador nem no acesso. Custo: 6-10.
- [ ] **B** a caixa d'água seca na torre · **AR2a** · [plano 3.8; a regra do dono: água nenhuma]
  Onde: a torre de 4 a 6 com o tanque de chapa ou de fibra, vazio, perto da sede, em todo porte pela chance; do molde da de laje
  (`ruinas/cidade/Arquiteto.java:785`).
  Prova: a foto; nenhum bloco de água. Custo: 2-4.
- [ ] **C** o latão de leite e a banca de beira de estrada (a parte 2 declarada da AR2a) · **AR2a** · [plano 3.8: a feira das vilas; estudo §5.7]
  Onde: o LATAO_DE_LEITE (`ruinas/BlocosDaCerca.java:46`) na porteira do curral ou do acesso; a banca de caixotes com a lona rasgada da
  feira (`ruinas/bloco/BancaDaFeira.java`, `ruinas/bloco/LonaDaFeira.java`) na porteira do acesso, por chance.
  Prova: a foto dos dois; o teto do medidor. Custo: 2-3.

### AR2b — As construções de máquina e de grão

- [ ] **A** os silos ⚑ ◆ · **AR2b** · [o dono, 14/11/2026: "os silos"; estudo §3.3] ?dono (P43)
  Onde: a bateria de 1 a 4 silos de chapa com o cone, de 5 a 7 de diâmetro e de 9 a 14 de altura, com a torre do elevador baixa e a moega
  (a moega é a "coleta de grãos"): o `silo`, a `torreDoElevador` e a `moega` da indústria (`ruinas/industria/Desenhos.java:838`, :872,
  :487), abertos ao pacote da fazenda sem mudar o desenho da indústria; 1 silo na média, de 2 a 4 na grande.
  Prova: as digitais da indústria exatas (o `IndustriasTest` e o `PlantaDaIndustriaTest`); a foto da bateria; o silo rachado, por chance.
  Custo: 5-8.
- [ ] **A** o armazém de grãos ⚑ ◆ · **AR2b** · [o dono, 18/10/2026: "armazéns de grãos"] ?dono (P40)
  Onde: na grande (e na média só pela reserva da P40, que o padrão não dispara), um tipo novo (PROPOSTA: ARMAZEM_DE_GRAOS): o galpão longo
  de chapa de ~15 × 40 e 8 de altura, com a esteira por cima e a moega no fim (o `galpaoSimples`, público, e a `esteira`:
  `ruinas/industria/Desenhos.java:1324`, :454); a categoria 'galpao'; a linha no `POR_NOME`.
  Prova: a foto de fora e a de dentro (vazio até a AR4). Custo: 6-10.
- [ ] **A** a casa de ferramentas ⚑ ◆ · **AR2b** · [o dono, 18/10/2026: "casas de ferramentas"]
  Onde: em todo porte, pela chance, um tipo novo (PROPOSTA: CASA_DE_FERRAMENTAS): o galpãozinho de tábua de 6 × 8 a 8 × 12, no estilo
  MADEIRA (`ruinas/cidade/Construcao.java:86`); a categoria 'galpao'; a linha no `POR_NOME`.
  Prova: a foto. Custo: 2-4.
- [ ] **A** o depósito ⚑ ◆ · **AR2b** · [o dono, 18/10/2026: "depósitos"]
  Onde: em todo porte, pela chance, um tipo novo (PROPOSTA: DEPOSITO_DA_FAZENDA), do molde do galpão das cidades
  (`ruinas/cidade/Estabelecimentos.java:1633`), de alvenaria ou de chapa; a categoria 'galpao'; a linha no `POR_NOME`.
  Prova: a foto. Custo: 2-3.
- [ ] **B** a tulha ◆ · **AR2b** · [plano 3.8; estudo §4.1]
  Onde: na média e na grande, um tipo novo (PROPOSTA: TULHA): a alvenaria, o piso alto, o telhado de duas águas e a moega encostada, ao lado
  do terreiro; a categoria 'galpao'; a linha no `POR_NOME`.
  Prova: a foto ao lado do terreiro. Custo: 4-6.
- [ ] **B** o galpão de máquinas ◆ · **AR2b** · [plano 3.8; estudo §5.3]
  Onde: na média e na grande, um tipo novo (PROPOSTA: GALPAO_DE_MAQUINAS): o aberto (só os pilares e o telhado) ou o fechado, com o portão
  de 5 a 6 de vão e de pé-direito, por onde o corpo da colheitadeira (~11 × 3,5 × 4) entra sem a plataforma; a categoria 'galpao'; a linha
  no `POR_NOME`; o vão livre (o portão e o piso) publicado numa conta pura, que a AR3a e a AR3b leem.
  Prova: o teste do vão livre (o portão e o piso contra a caixa do corpo da colheitadeira e a do trator); a foto de fora e a de dentro,
  vazio. O veículo dentro é a prova da AR3a e da AR3b. Custo: 5-8.
- [ ] **B** o secador · **AR2b** · [plano 3.8]
  Onde: na grande, ao lado dos silos: a torre com o duto e a fornalha, apagada.
  Prova: a foto; nenhum bloco aceso nem de fogo. Custo: 4-6.

## AR3 — Os veículos rurais (o Carros)

Todo tipo novo é MAQUINA, no fim do enum, depois dos tipos da F6, com a meia diagonal abaixo de 10 m (o ALCANCE segue 11). Todo veículo
rural guarda: "qualquer tipo de veículo pode ter loot dentro dele" (o dono, 19/11/2026); cada parte põe o caso dos tipos dela no
`CompartimentosDoVeiculo`, pela linha do loot da AR3a.

### AR3a — O trator, a carroça e os leves

- [ ] **A** o lugar dos veículos na fazenda ◆ · **AR3a** · [estudo §3.5, §5.5 e §5.6]
  Onde: uma classe nova de lugar (PROPOSTA: `carros/NaFazenda.java`), no molde do `NaMineradora3C` e do `NaMineradora4C`: lê a planta da
  AR1a e da AR2a pelo `plantasDeForaPerto` da 9.1 e põe os veículos no galpão de máquinas (pelo vão livre da AR2b), no terreiro, no
  carreador e na lavoura, pela regra do chão da planta e pela chance do porte; a margem é a dela, a meia diagonal do maior veículo rural
  mais 1 (~7; ~9 com a plataforma solta), no molde do `ALCANCE` das duas (11: `carros/NaMineradora3C.java:46`; 12:
  `carros/NaMineradora4C.java:38`). Publica a conta pura dos veículos do galpão, com as células do `Pegada` de cada um, que a AR4 lê (o
  molde: o `Garagens4C2.daCasa`, `carros/Garagens4C2.java:42-43`, lido pela `decoracao/Casa4D.java`); o contrato vai ao integrador antes
  (a regra 11). Sem a classe, nenhum veículo chega à fazenda.
  Prova: o censo por porte (quantos de cada tipo, onde); nada flutua nem fura o chão; nenhum veículo dentro de outro nem de uma parede; o
  teste da conta do galpão (cada célula de veículo dentro do galpão, nenhuma no portão). Custo: 11-16.
- [ ] **A** o trator ⚑ · **AR3a** · [o dono, 18/10/2026: "criar um trator"; 14/11/2026: "tratores"; estudo §4.3]
  Onde: o tipo novo TRATOR (MAQUINA): ~4,8 × 2,1 × 2,8 (a ficha ~77 × 34 px), as rodas de trás grandes e as da frente pequenas, o capô
  comprido, o escapamento, o engate de três pontos; a cabine fechada ou o arco, por chance (a cabine guarda, no molde do trator de
  bagagem: `carros/loot/CompartimentosDoVeiculo.java:225`; o de arco guarda a caixa de ferramentas); o modelo num gerador novo em
  `lab/veiculos/`. Parado, tombado e desmontado (o pneu no `falta_k`, o capô aberto, o motor no chão pelas PECA_* de hoje); em todo porte,
  pela chance.
  Prova: a vitrine nas poses e nas cores; o ALCANCE em 11 e o ALCANCE_DA_RUA em 7 (os 3 testes); a foto na lavoura e no galpão.
  Custo: 10-14.
- [ ] **A** a carroça da fazenda ⚑ · **AR3a** · [o dono, 14/11/2026: "carroças"; estudo §3.5]
  Onde: o tipo novo CARROCA_DA_FAZENDA (MAQUINA), do molde da carroça de catador (`carros/TipoDeCarro.java:719`; doc 09:1276), maior (~3,5
  × 1,8 × 1,5 com os varais): a roda de aro de madeira, as tábuas dos lados e as cargas por chance (os sacos, os fardos, os latões);
  descansando nos varais, sem animal nenhum; tombada e sem uma roda; a carga guarda quando ela leva os sacos ou os latões (o molde da
  PALETEIRA: `carros/loot/CompartimentosDoVeiculo.java:235-237`); em todo porte, pela chance.
  Prova: a vitrine; a foto no terreiro; o clique na carga. Custo: 4-6.
- [ ] **A** o loot de todos os veículos rurais · **AR3a** · [o dono, 19/11/2026: "qualquer tipo de veículo pode ter loot dentro dele"; estudo §5.5] ?dono (P45)
  Onde: o `CompartimentosDoVeiculo`, um caso por tipo novo: a cabine (o `cabineDaMaquina`) no trator de cabine, nas colheitadeiras, no
  pulverizador, no articulado e no graneleiro; a caixa de ferramentas no trator de arco e no pequeno; a carga da carroça; a caçamba da
  carreta (como a do BASCULANTE: `carros/loot/CompartimentosDoVeiculo.java:152`); as caixas de semente da plantadeira; a carga de um tipo
  só na carroceria do graneleiro. A AR3b e a AR3c põem os casos dos tipos delas, na mesma regra. A contagem das máquinas sem um dentro
  fica em 5 (`mods/carros/src/test/java/com/devilsden/carros/loot/CompartimentosDoVeiculoTest.java:146`: nenhuma máquina nova no
  "fora"); as listas do dev e a vitrine; as contagens dos docs (os 142 tipos).
  Prova: o teste verde com a contagem de hoje; o clique em cada compartimento dá o loot. Custo: 3-5.
- [ ] **B** a carreta agrícola · **AR3a** · [plano 3.8; estudo §4.3]
  Onde: o tipo novo CARRETA_AGRICOLA (MAQUINA): a basculante ou a graneleira de dois eixos, ~6,5 × 2,5 × 2,5; engatada no trator pela
  coincidência de posição do reboque militar (`carros/Veiculos4C.java:356`) ou solta num pé; a caçamba levantada, como a do fora de
  estrada; a caçamba guarda (como a do basculante); na média e na grande.
  Prova: a foto engatada e a solta; nada encostado no trator; o clique na caçamba. Custo: 5-8.
- [ ] **B** a plantadeira · **AR3a** · [plano 3.8; estudo §4.3]
  Onde: o tipo novo PLANTADEIRA (MAQUINA): a barra com as linhas repetidas e as caixas de semente e de adubo; 3,2 de largura no transporte;
  engatada ou largada na lavoura; as caixas de semente guardam; na média e na grande.
  Prova: a foto na lavoura; o clique nas caixas. Custo: 5-8.
- [ ] **B** as pinturas das máquinas · **AR3a** · [estudo §5.5] ?dono (P47)
  Onde: as cores reais de máquina agrícola, desbotadas e sem marca (o vermelho, o verde com o amarelo, o azul, o laranja), sorteadas por
  tipo no molde da `Pinturas.daLogistica` (`carros/Pinturas.java:260`), com o chassi e as rodas num tom diferente; o graneleiro segue a
  regra dos carros.
  Prova: a vitrine com as cores e o peso de cada uma medido. Custo: 1-2.
- [ ] **C** o trator pequeno (a parte 2 declarada da AR3a) · **AR3a** · [estudo §4.3 e §4.5]
  Onde: o tipo novo TRATOR_PEQUENO (MAQUINA): ~3 × 1,5 × 1,2, sem cabine, o do sítio; divide o gerador com o TRATOR; a caixa de
  ferramentas guarda.
  Prova: a vitrine; a foto no sítio. Custo: 5-8.

### AR3b — As colheitadeiras e o pulverizador

- [ ] **A** a colheitadeira ⚑ · **AR3b** · [o dono, 14/11/2026: "colheitadeiras"; estudo §4.3] ?dono (P40, P43)
  Onde: na grande (e na média só pela reserva da P40, que o padrão não dispara), o tipo novo COLHEITADEIRA (MAQUINA): o corpo de
  ~11 × 3,5 × 4 (a ficha ~176 × 56 px; a meia diagonal ~5,8 m, dentro do ALCANCE 11); a plataforma de corte de 12 a 14 de largura (o padrão da P43; a
  reduzida, de 7 a 9), com o molinete, só desenho (o `.desenho(px)`, como o da escada: `carros/TipoDeCarro.java:767`); o tubo de descarga e
  a plataforma nas juntas (`carros/Mecanismo.java:115`); em algumas, a plataforma solta no chão (uma PECA nova, e as peças soltas passam de
  27 para 28 no teste); no galpão, sem a plataforma; a cabine guarda; parada, tombada e desmontada.
  Prova: a vitrine nas poses; os 3 testes do alcance; a foto na lavoura e no galpão; a plataforma não atravessa parede nem veículo (o
  teste do vão livre da `NaFazenda`). Custo: 14-20.
- [ ] **B** a colheitadeira pequena · **AR3b** · [o dono, 14/11/2026: "colheitadeiras"; estudo §4.3 e §5.5]
  Onde: no sítio e na média, pela chance, o tipo novo COLHEITADEIRA_PEQUENA (MAQUINA): ~5,3 × 2,5 × 2,8 (a ficha ~85 × 40 px), a
  plataforma de 2,3; divide o gerador com a COLHEITADEIRA; a cabine guarda; parada, tombada e desmontada.
  Prova: a vitrine; a foto num sítio e numa média. Custo: 4-6.
- [ ] **B** o pulverizador autopropelido · **AR3b** · [plano 3.8; estudo §4.3] ?dono (P43)
  Onde: na grande, o tipo novo PULVERIZADOR (MAQUINA): ~8,9 × 3,2 × 3,8 com as barras dobradas de pé; as pernas altas (o vão de ~1,7); a
  cabine guarda; as barras abertas de 24 a 36 de envergadura (o padrão da P43; as reduzidas, até ~20), tortas ou caídas, só desenho e só na
  lavoura aberta, com a conferência do vão livre da `NaFazenda` (a projeção do desenho no chão, livre de bloco e de pegada).
  Prova: a vitrine dobrado e aberto; a foto na lavoura; a barra aberta não atravessa nada (o teste do vão livre). Custo: 10-15.

### AR3c — O graneleiro, o articulado e o atolado

- [ ] **B** o caminhão graneleiro · **AR3c** · [plano 3.8; estudo §4.3] ?dono (P44)
  Onde: na média e na grande, o tipo novo CAMINHAO_GRANELEIRO (MAQUINA, nunca CAMINHAO: a `Mistura` só lê os de rua,
  `carros/Mistura.java:46-49`): o rígido de ~9,5 × 2,6 × 3,8, do `lab/veiculos/_caminhao.py`, com a carroceria de grãos de chapa e a lona
  rasgada; a cabine guarda, e a carroceria pode guardar a carga de um tipo só (a P45); no terreiro, no acesso e na estrada de terra.
  Prova: a vitrine; a foto no acesso. Custo: 8-12.
- [ ] **C** o trator articulado · **AR3c** · [o dono, 14/11/2026: "tratores"; estudo §4.3 e §5.5]
  Onde: na grande, pela chance, o tipo novo TRATOR_ARTICULADO (MAQUINA): ~7,6 × 3 × 4 (a ficha ~122 × 49 px; um corpo rígido, a junta do
  meio só desenhada, a meia diagonal ~4,1 m); divide o gerador com o TRATOR; a cabine guarda; parado, tombado e desmontado.
  Prova: a vitrine; a foto na lavoura da grande. Custo: 4-6.
- [ ] **B** a pose atolada · **AR3c** · [plano 3.8 (PROPOSTA do plano, não do dono); estudo §5.5] ?dono (P46)
  Onde: um apoio novo na `Postura` (hoje o CHAO, o TALUDE, a AREIA e os outros: `carros/Postura.java:44-45`), só no chão de lavoura da
  planta: a rolagem de 10 a 25°, a inclinação de 5 a 15° e as rodas de um lado enterradas (o veículo desce o `semRodas` e mais um bloco); o
  acessório de barro seco; vale para o trator, as colheitadeiras, o pulverizador, a carreta, o graneleiro e o articulado.
  Prova: a foto de cada um atolado; nada flutua; a pose só na lavoura (o medidor). Custo: 8-12.

## AR4 — A fazenda por dentro (a decoração)

- [ ] **A** a sede e as casas por dentro ⚑ · **AR4** · [o dono, 18/10/2026: "decoração relacionada"]
  Onde: a linha da sede nova no `Ambiente.POR_NOME` (`decoracao/Ambiente.java:286`, o `doTipo`) passa de NENHUM à receita da casa de hoje
  (a sala, a cozinha com o FOGAO e a LENHA_EMPILHADA, os quartos: `decoracao/Mobilia.java:46`, :138); a colônia e a casa do sítio são a
  casa (o `Tipo.CASA` ou o COLONIA da AR2a); a varanda com as cadeiras.
  Prova: a foto de dentro da sede e a de uma casa da colônia, com a visão noturna; nada dentro de nada. Custo: 2-4.
- [ ] **A** a casa de ferramentas por dentro ⚑ · **AR4** · [o dono, 18/10/2026: "casas de ferramentas"]
  Onde: um ambiente novo no fim do enum (PROPOSTA: CASA_DE_FERRAMENTAS), do molde da OFICINA (`decoracao/Ambiente.java:72`): a
  BANCADA_DE_FERRAMENTAS (`decoracao/Mobilia.java:54`) e o CARRINHO_DE_FERRAMENTAS (:67), que já guardam
  (`decoracao/GuardaDaMobilia.java:118`, :124), as ferramentas de roça na parede, o rolo de arame, a lata de semente e o galão (os móveis
  novos).
  Prova: a foto de dentro; cada móvel no teto do medidor. Custo: 4-6.
- [ ] **A** o depósito por dentro ⚑ · **AR4** · [o dono, 18/10/2026: "depósitos"]
  Onde: o DEPOSITO de hoje (`decoracao/Ambiente.java:78`), com os ENGRADADOS, o TAMBOR e a PRATELEIRA_PORTA_PALLET
  (`decoracao/Mobilia.java:22`, :54, :60), mais a pilha de sacos de grão e o galão de óleo (os novos).
  Prova: a foto de dentro. Custo: 2-4.
- [ ] **A** o armazém de grãos e a tulha por dentro ⚑ · **AR4** · [o dono, 18/10/2026: "armazéns de grãos"]
  Onde: o ARMAZEM de hoje (`decoracao/Ambiente.java:255`) no armazém de grãos, com a BALANCA_DECIMAL (`decoracao/Mobilia.java:174`) e as
  pilhas de sacos; um ambiente novo na tulha (PROPOSTA: TULHA), com os sacos, a balança e o rodo de madeira (a tulha só quando ela entra:
  é B na AR2b).
  Prova: a foto de dentro dos dois. Custo: 4-6.
- [ ] **B** o galpão de máquinas por dentro · **AR4** · [plano 3.8; estudo §5.6]
  Onde: um ambiente novo no fim do enum (PROPOSTA: GALPAO_DE_MAQUINAS), com a receita de parede e o meio livre, no molde da garagem da base
  (`decoracao/InterioresDaBase.java:863`) e do hangar (`decoracao/InterioresDoAeroporto.java:620`): as bancadas, a PILHA_DE_PNEUS
  (`decoracao/Mobilia.java:67`), a peça de trator, o galão de óleo e o fardo de palha (a AR1b) encostados nas paredes. Nada da receita do
  GALPAO de hoje, que enche o piso de fileiras de porta-pallet a partir de 150 células (`decoracao/Interiores.java:1147-1148`). As células
  dos veículos vêm da conta que a AR3a publica.
  Prova: a foto com o trator dentro e as paredes mobiliadas; nenhum móvel numa célula de veículo (o teste do contrato). Custo: 6-11.
- [ ] **A** os móveis novos da roça · **AR4** · [estudo §3.4 e §5.6: a infraestrutura das linhas A do por dentro]
  Onde: no fim do `Mobilia` e do `lab/gera_decoracao.py` (a ordem fixa): a pilha de sacos de grão, as ferramentas de roça (a enxada, a
  pá, o forcado e a foice, na parede ou encostadas), a peça de trator (o bloco do motor, a roda de trator, a grade de disco), o galão de
  óleo, o rolo de arame e a lata de semente; cada um com 2 ou 3 variações e os estados de hoje (gasto, tombado, aberto); as texturas por
  código. A selaria e o fogão a lenha são as linhas C.
  Prova: o `BlocosDaDecoracaoTest`; a linha do material no `lab/materiais_da_decoracao.tsv`; a tabela das caixas reais
  (`lab/caixas_reais.py`); a vitrine. Custo: 14-22.
- [ ] **A** o loot nos móveis da fazenda · **AR4** · [o dono, 19/11/2026: os blocos que "teoricamente, conseguem guardar um item dentro deles"; estudo §5.6] ?dono (P45)
  Onde: a `GuardaDaMobilia` da decoração dá o jeito e o papel de cada móvel novo que guarda um item: a pilha de sacos de grão vasculha a
  comida, como os ENGRADADOS e os PRODUTOS_NO_CHAO (`decoracao/GuardaDaMobilia.java:129-130`); a lata de semente vasculha o geral; o
  fogão a lenha vasculha a comida, como o FOGAO (:129); a selaria, com o alforje, vasculha o geral. A bancada e o carrinho de ferramentas
  já guardam (:118, :124). O galão (de líquido, de boca estreita), as ferramentas de roça, a peça de trator e o rolo de arame ficam sem
  (PROPOSTA). As categorias do prédio são as de hoje (`ruinas/loot/TabelasDoLoot.java:66`): a 'casa' (nível 0) na sede e nas casas; o
  'galpao' (nível 1) nos galpões, no depósito, na casa de ferramentas, na tulha e no armazém (`lab/gera_loot.py:356`, :365). As 14
  categorias não mudam; o `categoriaDoLoot` dos tipos novos é da AR2.
  Prova: o `GuardaDaMobiliaTest` e o `LootTest` verdes; o clique em cada móvel que guarda. Custo: 2-4.
- [ ] **C** a selaria (a parte 2 declarada da AR4, com o fogão a lenha e a moenda) · **AR4** · [estudo §5.6]
  Onde: a sela, o arreio e o alforje podres na parede da tulha ou do galpão (um móvel novo; nenhum animal); o alforje vasculha (a linha do
  loot).
  Prova: a foto. Custo: 2-3.
- [ ] **C** o fogão a lenha · **AR4** · [estudo §5.6]
  Onde: na cozinha da sede e da casa do sítio, um móvel novo (a alvenaria com a chapa e a lenha ao lado), apagado; vasculha a comida, como o
  FOGAO (a linha do loot).
  Prova: a foto; nada aceso. Custo: 2-3.
- [ ] **C** a moenda de cana na tulha · **AR4** · [estudo §3.4]
  Onde: a MOENDA_DE_CANA de hoje (`decoracao/Mobilia.java:171`), hoje só na feira (`decoracao/Comercio4D.java:54`), também na tulha ou no
  alpendre da sede quando a lavoura tem cana.
  Prova: a foto. Custo: 1-2.

## Na 9.1 — O que a base dos sítios leva

- [ ] **A** o leitor do bioma no `Rodovias` ◆ · **9.1** · [estudo §3.1]
  Onde: um acessor público do piso por (x, z) (hoje a lambda local `pisoEm` do `Rodovias.de`, que o construtor reduz aos `estilos`:
  `ruinas/estrada/Rodovias.java:252-255`), lido pela conta da fazenda; a 9.1 já toca a família do `Rodovias`.
  Prova: o piso igual ao da `Piso.de` em toda amostra; as digitais de hoje exatas. Custo: 1-2.
- [ ] **B** a porteira no acesso (a parte 2 declarada da 9.1) · **9.1** · [estudo §5.2] ?dono (P42)
  Onde: o gancho da `CercaDaRodovia` que a 9.1 já abre (o acesso novo) põe a PORTEIRA no vão quando o sítio pede (a fazenda), em vez de só
  cortar o arame. Com as 2 linhas, o teto da 9.1 vai de 80 a 85 M eq (a regra 12).
  Prova: a foto da porteira no acesso; a cerca de antes igual onde não há acesso. Custo: 2-3.

## Na 9.10 — A autoauditoria do M9

- [ ] **B** a autoauditoria da área rural (a parte 2 declarada da 9.10) · **9.10** · [plano 3.8: a autoauditoria da área rural entra na 9.10]
  Onde: as linhas da fazenda no medidor e no censo do mundo inteiro; cada linha desta lista conferida em todos os lugares do "Onde". Com
  ela, o teto da 9.10 vai de 75 a 85 M eq, mais ~5 da revisão (a regra 12).
  Prova: zero corte calado (a regra 11). Custo: 5-10.

## A conta da lista

São 55 linhas:

| frente | A | B | C | as linhas | as linhas (M eq) | a frente (alvo / teto) |
|---|---|---|---|---|---|---|
| AR0b | 1 | — | — | 1 | 4-8 | 9 / 16 (o custo fixo dela: 5 e 8) |
| AR1a | 4 | 1 | 1 | 6 | 36-55 | 51 / 75 |
| AR1b | 2 | 3 | 1 | 6 | 38-57 | 53 / 77 |
| AR2a | 2 | 5 | 1 | 8 | 38-62 | 53 / 82 (a parte 2: o latão e a banca) |
| AR2b | 4 | 3 | — | 7 | 28-45 | 43 / 65 |
| AR3a | 4 | 3 | 1 | 8 | 44-67 | 59 / 87 (a parte 2: o trator pequeno) |
| AR3b | 1 | 2 | — | 3 | 28-41 | 43 / 61 |
| AR3c | — | 2 | 1 | 3 | 20-30 | 35 / 50 |
| AR4 | 6 | 1 | 3 | 10 | 39-65 | 54 / 85 (a parte 2: a selaria, o fogão a lenha e a moenda) |
| 9.1 | 1 | 1 | — | 2 | 3-5 | dentro da 9.1 (a parte 2: a porteira) |
| 9.10 | — | 1 | — | 1 | 5-10 | dentro da 9.10 (a parte 2: as linhas rurais) |
| **o total** | **25** | **22** | **8** | **55** | **283-445** | **as 8 frentes: 391 / 582; com a AR0b, 400 / 598** |

A soma por frente, em pontos, a régua medida das frentes feitas, a comparação com o plano, a junção e a mínima (só as linhas A) estão no
[[estudo-area-rural]], seção 8.
