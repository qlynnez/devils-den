# Levantamento: os cortes da decoração parte 3 (14/11/2026)

O levantador "cortes" da frota da rota nova. Só leitura no projeto e na memória; o main em `a6ca9ee6` (14/11/2026). O que é ideia
minha está marcado **PROPOSTA**. Os caminhos de código são relativos a `mods/<mod>/src/main/java/com/devilsden/<mod>/`.

## 1. O pedido e como separei

- O dono (14/11/2026): "Cortes que ficaram de fora: implementar todos" e "Divergências levantadas: manter como estão".
- **CORTE** (fazer): item, variação ou lugar da lista da decoração parte 3 que uma frente deixou de fazer ("Os cortes", "Ficou de
  fora", "Fora desta frente"), inclusive os que tiveram o "seguir como está" em bloco de 10/11/2026 (`retomada-de-10-11.md`), porque o
  pedido de 14/11 manda fazer todos (os casos marcados "confirmar" estão na seção 9).
- **DIVERGÊNCIA ou ESCOLHA** (manter): o que foi feito de um jeito quando a ficha, o doc ou a lista diziam outro; a raridade medida; a
  regra do medidor. Seção 5.
- Fontes: o `docs/design/estudos/decoracao3/LEIA.md` (l. 40-659), a `lista.md`, os docs 09, 10, 11, 14, 16, 17 e 20 de
  `docs/arquitetura/`, as memórias `frente-*-feita.md` e `autoauditoria-final-feita.md`, e no scratchpad `aa/parte_c.md`,
  `aa/v2/parte_c_volta.md`, `cortes_4c.md`, `levantamento_4d_cortes.md`, `plano_onda4.md` e `brief_4d_final.md`. Cada estado foi
  conferido no código.
- **A régua do custo:** M eq = milhões de tokens equivalentes pela transcrição; ~5 M eq = 1 ponto da semanal (a 2A, 27,2 M eq e ~5,4
  pontos, `frente-2a-feita.md`; a autoauditoria, 92,8 M eq e ~18,6 pontos, `autoauditoria-final-feita.md`). Os números da parte C da
  autoauditoria (0,2 a 1,5 M por item) estão no contador antigo, o da lista §6 (~28 M para as 314 linhas), e não se somam com estes.

## 2. A conta

- **79 cortes registrados** nas 16 frentes (1M a 4D) e na autoauditoria.
- **44 já foram feitos** por frentes de depois (seção 3): não pedir de novo.
- **35 faltam** (seção 4): 11 no Carros, 15 na decoração, 9 nas Ruínas.
  - 20 estão na lista "para o dono" da autoauditoria (`aa/parte_c.md` itens 1-15).
  - 15 não estão nela. Desses, 5 eram conhecidos (o painel do forno, o letreiro, a vitrine da 2R, a cabine tombada, o parque sem
    quadra) e **10 achei agora**: 8 escritos só nos docs de arquitetura ou no javadoc, e 2 só no código (o lugar que a lista pede e
    nenhuma frente pôs).
- ⚑ Um dos achados é pedido explícito do dono: **as armas largadas da partida às pressas** ("Os objetos e, às vezes, as armas
  largadas (o dono, 18/10/2026)", `lista.md:465-467`). A 2S cortou (`docs/arquitetura/14-a-decoracao.md:602-603`) e o corte não entrou
  no LEIA nem na parte C.

## 3. Os cortes já feitos depois (não pedir de novo)

| o corte | de onde | quem fez | a prova no código |
|---|---|---|---|
| as pinturas de resgate e de trânsito da moto | 1C | 4C2 | `carros/Veiculos4C2.java:39-40` |
| a pilha de patinetes; o patinete no patamar de CIMA do acesso | 1C | 4C2 | `carros/Veiculos4C2.java:45` (o `Pecas4C2`) |
| o patinete encostado no poste, na lixeira e no arco | 1C | 4C2 | `carros/PatinetesEncostados.java:31,61` |
| o fora de estrada sem pneu (o eixo no calço) | 1C | 3C | `carros/NaMineradora3C.java:33,261` |
| o fora de estrada na oficina, nos cavaletes | 1C | 4C2 | `carros/OficinaDaMina4C2.java:29-44` |
| o caminhão de lixo na rampa do aterro | 1C e 3C | 4C2 | `carros/Veiculos4C2.java:42,70` |
| o carro no hidrante | 1C | 4C2 | `carros/Veiculos4C2.java:36-38` |
| os miúdos de verdade na base e na indústria | 1F | 4A | `decoracao/Base4A.java:64`; `Industria4A.java:23` |
| os miúdos de verdade nos cômodos da cidade (com os da 3I) | 1F e 3I | 4D (corte 1) | `decoracao/Cortes4D.java:15-18,38` |
| o torno na mecânica grande; a lata de conserva | 1F | 4D (cortes 4 e 2) | `decoracao/Cortes4D.java:21,26,46` |
| o extintor e o relógio na indústria | 1F | 4A | `decoracao/Industria4A.java:23` |
| a van com o armário aberto | 2C | 4C2 | `docs/arquitetura/09-os-carros.md:1375-1377` |
| a porta do xadrez arrancada no chão | 2C | 4C2 | `carros/Pecas4C2.java:24-25` |
| a mala rachada e o estojo de violão | 2C | 4C2 | `carros/MalasDa4C2.java:17` |
| o carrinho de bordo meio enterrado | 2C | 4C2 | `carros/CarrinhoEnterrado.java:15` |
| as persianas abertas | 2C | 4C1 | `carros/Bombeiros4C.java:43` |
| a ambulância de caixa na rua | 2C | 4C2 | `carros/Veiculos4C2.java:29` |
| os tambores no carro de treino | 2C | 4C2 | `carros/Veiculos4C2.java:31-33` |
| a mesa, a cadeira e a carreta do atendimento | 2C | 4C2 | `carros/AtendimentoDeSolo.java:339-350` |
| o calço (na roda do nariz dos aviões parados) | 2C | 4C1 | `carros/Aeroporto4C.java:29,42` |
| o laboratório da indústria | 2S | 4A | `decoracao/Industria4A.java:71` |
| o baú de madeira crua; a central militar | 2S; 2A | 4A | `decoracao/Base4A.java:15` |
| o RAIO_X, a LAVANDERIA e o NECROTÉRIO; a SALA_DE_PROVAS e o CARTORIO | 2S; 2A | 4S | `LEIA.md:483-484` |
| o posto de saúde por dentro | 2S | 4S | `decoracao/Saude4S.java:250` |
| o carrinho de bebê na fila do último voo (sem foto no mundo: o 1º a 52.607) | 2A | 4A | `decoracao/Aeroporto4A.java:74` |
| a picape do saque no rombo da cerca | 3C | 4C2 | `carros/NaIndustria.java:41-44` |
| a bicicleta da frota presa na doca | 3C | 4C2 | `carros/Compartilhados4C2.java:27` |
| a carroça sem roda (no lixão) | 3C | 4C2 | `carros/LixaoDaVila4C2.java:24` |
| a viatura atrás do carro-forte arrombado | 3C | 4C2 | `carros/CarrosFortes.java:135` |
| o estoque do mercado (a porta-pallet desabada) | 3I | 4D (corte 3) | `decoracao/Cortes4D.java:23` |
| o lixo no térreo aberto; o bota-fora do terreno baldio | 3I | 4D (cortes 5 e 10) | `decoracao/Rua4D.java:31-38` |
| o ambulante na saída do metrô | 3D | 4D (corte 6) | `decoracao/InterioresDoMetro.java:245`; `Rua4D.java:39-40` |
| a cadeira de fio nas mesas; o carrinho de mão no galpão | 3D | 4A | `decoracao/Industria4A.java:56`; `LEIA.md:383-386` |
| o carrinho de mão na garagem; o material na calçada da reforma | 3D | 4D (cortes 8 e 9) | `docs/arquitetura/14-a-decoracao.md:1110-1115,1133` |
| o ônibus articulado; a bicicleta infantil na praça da vila | 4C1 | 4C2 | `carros/Articulados.java:22-44`; `Veiculos4C2.java:34-35` |
| o cômodo da cabine da polícia (a cara BASE_COMUNITARIA) | 4R | 4D (corte 11) | `decoracao/Interiores4D.java:24` |

Somando as linhas agrupadas, são 44 cortes. A rede do caminhoneiro foi feita de outro jeito (debaixo do caminhão-baú,
`carros/Veiculos4C2.java:41`): é divergência (seção 5), não corte.

## 4. Os cortes que faltam

Cada um: **o que é** · de onde (a frente; a fonte) · por que ficou · o que pede · o custo (a minha estimativa, sem o custo fixo da
frente) · as dependências.

### 4.1 Carros (11)

- **C1. O triciclo de carga do ambulante** (o do picolé, dos churros, do gás; `lista.md:1093-1097`). De onde: 3C → 3D → 4C2
  (`LEIA.md:240,332,539`). Por que ficou: o Carros não lê a decoração, e o lugar do ambulante é sorteado na decoração
  (`decoracao/Praca3D.java:24-26`). Não existe tipo de triciclo de carga (o `TRICICLO` do código é o trem do teco-teco,
  `carros/Intermunicipais.java:33`). Pede: um tipo novo no fim do `TipoDeCarro`, o modelo em `lab/veiculos/`, as variações e um lugar
  no Carros (a praça, o parque, a frente da escola, a saída do metrô, pela planta das Ruínas, com sal próprio). **PROPOSTA:** o
  contrato invertido. O Carros decide, e a decoração, que depende do Carros (`decoracao/build.gradle:12`), lê a conta e desvia, como o
  corte 6 da 4D já desvia do patinete (`decoracao/Rua4D.java:39-40`). Custo: 12-18 M eq. Sinergia: as "motos de entregador com a
  caçamba" da megalópole são da mesma família.
- **C2. A van sem maca.** De onde: 2C → 4C2. Por que ficou: "a maca é cubo fixo do modelo da ambulância (tirá-la mudaria todas as
  vans)" (`carros/Pecas4C2.java:38`). Pede: a maca vira um grupo do modelo, visível por padrão e escondido por um bit novo (o molde é o
  "falta" da base 9, `carros/OficinaDaMina4C2.java:55-56`). As vans de antes saem iguais. Custo: 3-5 M eq.
- **C3. A empilhadeira do dominó** (60% dos dominós; `lista.md:861-864`). De onde: 3I → 4C2. Por que ficou: o dominó é sorteado
  dentro do cômodo pela decoração (`decoracao/Industria3I.java:62,171-172,531-536`; 0,04 dos galpões de 120 células ou mais), e o
  Carros não vê. O tipo `EMPILHADEIRA` já existe (`carros/TipoDeCarro.java:160`), posto hoje nas docas (`carros/Maquinas.java:25,100`):
  o modelo se reaproveita inteiro. Pede (**PROPOSTA**, a opção a): o Carros põe a empilhadeira, tombada ou parada, nos galpões grandes
  pela conta dele; a decoração (que lê o Carros) começa o dominó na fileira junto dela. O dominó da 3I muda, então vai atrás de uma
  regra, com a prova do limite. A opção b, a decoração pôr um bloco de veículo do Carros, quebra a regra "um dono por família" (lista
  §7.2). Custo: 8-12 M eq.
- **C4. O vagão parado ao lado do abrigo no metrô** ("com o vagão parado ao lado, as portas abertas", `lista.md:1208-1211`). De onde:
  3I → 4C2. Por que ficou: "falta uma conta pura nas Ruínas que os dois leiam" (`09-os-carros.md:1476-1479`). A estação do abrigo é
  pura: `decoracao/Metro3I.java:158-190` (`estacaoDoAbrigo(PlantaDoMetro)`, a semente do metrô e um dado). Pede: mover essa conta
  para as Ruínas, com o mesmo sal e a mesma fórmula (as digitais da 3I saem exatas); o `VagoesDoMetro` do Carros lê e acrescenta o
  vagão de portas abertas, depois de todos (`docs/aprendizados/o-acrescimo-vem-depois-de-todos.md`). Custo: 6-10 M eq.
- **C5. As variações do articulado:** o canivete (as caixas a 20-60°, a avenida fechada), a sanfona rasgada, a caixa de trás
  desengatada, a de trás tombada (`lista.md:1131-1134`). De onde: 4C2 (`09-os-carros.md:1478`). Hoje só existem o "reto ou dobrado"
  (`carros/Articulados.java:39`). Pede: as 4 cenas e as poses na base 9; o canivete fechando a avenida mexe na colisão da Frota. Custo:
  10-15 M eq. ⚑ Mora no mesmo código do ônibus de 3 partes da megalópole: o `rota/levantamento-veiculos.md` §3.1 pede o mesmo agente.
- **C6. Os amassados do fora de estrada.** De onde: 1C → 4C2. Por que ficou: "o 'amassa' do modelo é falso desde a 1C... ligar
  mudaria o tombado de antes" (`carros/OficinaDaMina4C2.java:45-47`). Pede: as formas novas no `lab/amassados.py` e o amassado de agora
  atrás de uma regra, com o tombado de antes exato na regra de antes. Custo: 5-8 M eq.
- **C7. O alforje aberto e o guidão torto da moto da polícia** (`lista.md:189-190`). De onde: 1C. Achado agora: a 4C2 fez só as
  pinturas, e o javadoc segue "ficam para depois" (`carros/MotosDaPolicia.java:34`; `09-os-carros.md:1082`). Pede: 2 extras do modelo
  e a chance. Custo: 2-4 M eq.
- **C8. O patinete encostado na parede** ("na parede, no poste, na lixeira ou no arco", `lista.md:1124`). De onde: 1C. Achado agora: a
  parede ficou de fora porque o chão da coluna do talude é desconhecido (`carros/PatinetesEncostados.java:52-53`). Pede: ler o chão
  dessa coluna pela conta das Ruínas, ou encostar só onde o lote não tem talude. Custo: 3-5 M eq.
- **C9. A bicicleta infantil encostada no muro** (`lista.md:1128-1130`). De onde: 4C1. Achado agora: "A encostada no muro ficou de
  fora" (`carros/Calcada4C.java:29`). Pede: a pose encostada (o molde é o patinete encostado). Custo: 2-4 M eq.
- **C10. A mesa e as cadeiras de campanha nos pertences largados da revista** ("a mesa com as cadeiras e as malas em volta",
  `lista.md:479-482`). De onde: 2C, mandado para a onda 4 (`16-as-bases-militares.md:435`). Achado agora: a 4R pôs a cadeira só no
  acampamento e no ninho (`ruinas/militar/Militar4R.java:24,72-104`). Pede: o acréscimo no bloqueio, com os blocos das Ruínas (o
  `Material.CADEIRA_DE_CAMPANHA` da 4R). Custo: 3-5 M eq.
- **C11. O caminhão-pipa raro no aterro** (`lista.md:953-955`). De onde: 4C1. Achado agora: "O pipa raro no aterro ficou de fora"
  (`20-a-mineradora.md:157`). Pede: o lugar no `NoAterroSanitario`, com a catraca da fonte `veiculos_raros`. Custo: 2-4 M eq.

### 4.2 Decoração (15)

- **D1. O monitor de pedestal (de pé e tombado com a tela no chão) e o de parede** (`lista.md:698-701`). De onde: 2A → 4A → 4D (extra
  12). Por que ficou: "pedem variantes novas de um bloco da 2A e um lugar novo no saguão" (`LEIA.md:411`). Hoje só existem o
  pendurado e o caído (`decoracao/InterioresDoAeroporto.java:1066-1080`). Pede: as variantes do `MONITOR_DE_VOO` (o pedestal, e o de
  parede na base 2, a parede no alto) e o lugar no chão do saguão, do portão e da restituição. Custo: 4-7 M eq.
- **D2. A mina por dentro e o laboratório da mina.** De onde: 2S, 3I → 4A (`LEIA.md:412`). Por que ficou: "a decoração não recebe os
  prédios da mina". O escritório (10 × 6) e a oficina (12 × 20) da mina grande são `Obra.Pronta` das Ruínas, "Por dentro vazia"
  (`ruinas/mineradora/DesenhosDaMineradora.java:262-289`). O que se aproveita: a indústria já entra na decoração por `Obra.Pronta`
  (`decoracao/InterioresDaIndustria.java:68,254`; `Mobiliar.java:92-104`), e as receitas existem: o posto de solda e o turno
  interrompido na oficina, o relógio de ponto no escritório, a bancada de laboratório e o torno (`lista.md:809,816,883-885,538`).
  Pede: o contrato das Ruínas (a mina publica a oficina e o escritório como a indústria publica a `Colocada`), a sala do laboratório
  dentro do escritório (**PROPOSTA**: a mina não tem prédio de laboratório) e o desvio do caminhão nos cavaletes da 4C2. O fardo de
  sucata na oficina (`lista.md:1551`) é das Ruínas e vai junto. Custo: 12-18 M eq.
- **D3. O varal e a lona do abrigo no metrô.** De onde: 3I → 4A → 4D (extra 13). Por que ficou: "pedem dois apoios, uma base nova"
  (`LEIA.md:413`). **PROPOSTA:** reaproveitar a base 7, os fios: o `FichaDosFios.Fio` com a flecha e a grossura (o
  `ruinas/estrada/FichaDosFios.java:33,77-85`) e o `FiosRenderer`, que já desenham a fita zebrada da 3R, o arame farpado da 3O e a
  linha da pipa da 4R em qualquer direção. O varal e a lona entram como fios novos. Custo: 6-10 M eq. O mesmo recurso serve à
  ressalva do tênis no poste ("duas linhas finas, iguais às da fiação elétrica").
- **D4. O guarda-chuva a mais nas cidades da chuva ácida** (`lista.md:1044`). De onde: 3I → 4A. Por que ficou: "o bioma da chuva é do
  Atmosfera, que a decoração não lê". A chuva ácida é a tag `devilsden_atmosfera:chuva_acida` (a Floresta Morta e o Leito Seco:
  `atmosfera/chuva/ChuvaAcida.java:27-28`; `BiomasAtmosfera.java:25-26`). Pede (**PROPOSTA**): ler a tag pelo id no mundo, sem
  depender do mod; nas contas puras, o bioma por uma conta da Terra. O peso hoje está em `decoracao/LixoNasRuas.java:564,692`.
  Custo: 3-6 M eq.
- **D5. A sacola enrolada no cano** (do poste, da placa, do bicicletário; `lista.md:1039`). De onde: 3I → 4A. Por que ficou: "a
  decoração não sabe dos canos". O `Rua3I` já lê os `PostesDeLuz` para a folha presa (`levantamento_4d_cortes.md` item 2). Pede: a
  forma enrolada da sacola e o lugar nos postes e nas placas da `Sinalizacao`. Custo: 3-5 M eq.
- **D6. A curva e o T da faixa-guia** (`lista.md:604-606`). De onde: 2S → 4S. Por que ficou: "a curva entra na porta, que a 2S deixa
  sem faixa de propósito" (`LEIA.md:503-504`); as 6 variantes de hoje são as cores da reta e da seta (`14-a-decoracao.md:601-602`).
  Pede: as variantes novas da camada; a curva e o T só onde dois corredores se cruzam, nunca na porta. Custo: 3-5 M eq.
- **D7. A mangueira na rua** ("do caminhão até o hidrante, no máximo 1 por metrópole", `ideias-emergencia.md:575-590`). De onde: 4S.
  Por que ficou: "a decoração não decora a rua" (`LEIA.md:504`), mas a decoração de fora decora (o `LixoNasRuas`). Pede: o hidrante
  pelo `Sinalizacao.hidrantesPerto` (`ruinas/estrada/Sinalizacao.java:3788`) e um contrato do Carros para o caminhão de bombeiro da
  rua (o `Bombeiros4C` só publica os sais, `carros/Bombeiros4C.java:43-46`); a forma "suja de terra". Custo: 4-7 M eq.
- **D8. A geladeira de vacinas como o guardado da farmácia** ("na farmácia, o baú vira ela ou o armário de remédios",
  `lista.md:547-549`). De onde: 4S ("mudaria o loot", `LEIA.md:505`). **A opção que não espera o overhaul:** o mesmo caminho do
  guarda-volumes da 4A, "o baú... vira o GUARDA-VOLUMES em 60%... com o loot" (`decoracao/Guardados.java:106-110`). Na farmácia, o
  guardado de hoje é o `ARMARIO_DE_REMEDIOS` (`Guardados.java:139`); em parte dele vira a geladeira, com a mesma tabela de loot. Pede: a
  geladeira no conjunto de guardados de uma frente (o molde é o `GUARDADOS_2S`/`_3D`, `decoracao/Mobilia.java:520,637`) e a regra com
  a prova do limite. O loot segue o provisório do M3d. Isso adianta o overhaul, que quer "os guardados viram móveis"
  (`loot-overhaul-futuro.md`). Custo: 2-4 M eq.
- **D9. A embalagem de comida na cela** (`lista.md:1033-1034`). De onde: 3I. Achado no código: o corte 1 da 4D a pôs na lanchonete, na
  quitinete e na escola, mas não na cela (`decoracao/Cortes4D.java:38`). Pede: o acréscimo no presídio, com sorteio próprio (pôr a
  cela no mapa da 4D mudaria a digital dela). Custo: 1-3 M eq.
- **D10. O painel de botões do forno** (CO 10). De onde: 3D. Por que ficou: "o forno tem 16 px de largura e as portas, 14"
  (`brief_4d_final.md:449-452`). Pede: só o modelo do `FORNO_DE_PADARIA` (as portas mais estreitas ou o painel em cima). Nenhuma
  digital muda; as fotos da 3D ficam velhas. Custo: 1-3 M eq.
- **D11. O letreiro nos carrinhos ambulantes.** De onde: 3D ("não foi feito", `LEIA.md:337`). O dono disse "fica sem fazer" em
  10/11/2026; as letras valem desde 01/11/2026. Confirmar (seção 9). Custo: 2-4 M eq.
- **D12. As bandeirinhas na rua da vila** (3 a 6 cordões; `lista.md:1510-1512`). De onde: 3D → 4D (corte 7). Por que ficou: "as ruas
  da vila não andam no eixo... o cordão na diagonal pede um desenho novo" (`14-a-decoracao.md:1143-1145`). **PROPOSTA:** a base 7, como
  em D3. O cordão de fio vai de poste a poste em qualquer direção, e as bandeirinhas entram como enfeite novo (o `Enfeite` já tem a pipa
  e o tênis, `ruinas/estrada/FichaDosFios.java:77-78`). Pede a prova de nada no ar e da altura sobre a pista. Custo: 6-10 M eq. ⚑ A
  megalópole muda as faixas das vilas: as bandeirinhas na rua vêm depois disso, ou junto.
- **D13. As armas largadas da partida às pressas** (pedido do dono, 18/10/2026; `lista.md:465-467`). Achado agora: a 2S cortou porque
  "o armário de armas aberto mostra as armas: o desenho da 1F" (`14-a-decoracao.md:602-603`). Não existe bloco de arma no chão. A
  partida às pressas está em 1 de 4 bases (`decoracao/InterioresDaBase.java:85-86`). Pede: um bloco novo que reaproveita o desenho das
  armas do armário aberto da 1F, deitado no chão (de 22,5° em 22,5°; `docs/aprendizados/o-giro-do-modelo-so-tem-cinco-angulos.md`).
  Custo: 4-7 M eq.
- **D14. A vitrine dos blocos da 2R** (ferramenta do dev; `LEIA.md:106-107`). Não existe `VitrineDa2R` em `dev/`. Custo: 2-4 M eq.
- **D15. Os empréstimos no metrô: o assento de embarque, o monitor pendurado e a placa de pictograma** (`lista.md:1155-1160`, "cada um
  quando existir"). Achado no código: a 2A publicou o monitor "para o `metro_na_decoracao`" (`14-a-decoracao.md:683`), mas nenhum dos
  três aparece no `InterioresDoMetro`, no `Metro3I` ou no `Rua4A`. Só o abrigo de mangueira entrou, pela 4S. Pede: os três na
  plataforma e no mezanino, com a prova no plano do chunk. Custo: 4-7 M eq.

### 4.3 Ruínas (9)

- **R1. O portão sanfonado nas lojas e nas farmácias** ("a Peca nova na fachada da loja" ◆, `lista.md:1188-1191`). De onde: 2R → 4R
  ("por tempo e cota", `LEIA.md:463-465`). Hoje o portão está só no metrô (`ruinas/estrada/ObrasDoMetro.java:190`). Pede: a peça
  na fachada. Leem esse desenho a decoração (os cômodos e a porta), o lixo da fachada da 3I e o térreo aberto da 4D
  (`docs/aprendizados/quem-le-o-desenho-muda-junto.md`); a regra de antes nas Ruínas e na decoração. Custo: 8-14 M eq. ⚑ Os
  hipermercados e o shopping da megalópole mexem nas mesmas fachadas.
- **R2. A banca tombada e a banca na praça seca das torres** (`lista.md:1062-1066`). De onde: 2R → 4R. A banca tem 5 estados, sem o
  tombado (`ruinas/BlocosDaRua2R.java:75`), e fica só na praça da vila e na rotatória (`ruinas/estrada/Sinalizacao.java:1525-1553`). A
  praça seca das torres existe (`ruinas/cidade/PrediosDaMetropole.java:36`). Pede: o 6º estado (o modelo e o blockstate) e o lugar
  novo. A 3I lê a banca para os jornais (`Sinalizacao.java:413`): a prova do limite no `LixoNasRuas`. Custo: 5-8 M eq.
- **R3. O degrau entre os lotes** (`lista.md:1086`). De onde: 2R → 4R. Por que ficou: "a altura da calçada é lida pela conta por todos
  os que pousam nela (a Sinalizacao, o LixoNasRuas, o NaCalcada)" (`ruinas/estrada/CalcadaDosLotes.java:39-41`). É o corte mais
  arriscado: as digitais de três mods andam juntas. **PROPOSTA:** o degrau desenhado, uma faixa de 2 px na divisa (o molde é a camada
  fina), sem mudar a altura que os outros leem: 5-8 M eq. O degrau de verdade custaria 15-25 M eq. ⚑ A megalópole refaz as ruas e as
  calçadas; o degrau de verdade cabe melhor ali.
- **R4. A correia nos silos e no alto-forno** ("no lugar da chapa de hoje... muda a digital (o dono decide pelas fotos)",
  `lista.md:800-804`). De onde: 1M → 4R. O bloco existe (`ruinas/BlocosDaMineradora.java:41`, o `TRECHO_DE_CORREIA`; a UV consertada na
  B.1 da autoauditoria). Pede: a troca nos `Desenhos` da indústria, com a regra de antes. A decoração da indústria lê o desenho (as 6
  digitais do `InterioresDaIndustriaTest`; a máscara da 3O, `docs/aprendizados/ao-ar-nao-e-fora-do-comodo.md`). Custo: 8-14 M eq.
- **R5. A porta do paiol no chão ou torta** (`lista.md:468-471`). De onde: 2S → 4A → 4R. Por que ficou: "o desenho do bunker é das
  Ruínas e a porta fica fechada" (`LEIA.md:152-153`). O estado do paiol é decidido na decoração, numa conta pura: `paiolDe(semente)`, o
  arrombado em 75% (`decoracao/InterioresDaBase.java:391-398`). Pede: mover a conta para as Ruínas com o mesmo sal (as digitais da 2S
  ficam exatas); o `DesenhosDaBase.paiol` (`ruinas/militar/DesenhosDaBase.java:968`) deita ou entorta a porta do arrombado. As bases e a
  decoração da base andam juntas (a prova do limite). Custo: 6-10 M eq.
- **R6. A cabine da polícia tombada, arrancada da base** (5%; `lista.md:179-182`). De onde: 4R. O dono disse "seguir como está" em
  10/11/2026 (`LEIA.md:469`): confirmar. Pede: a variante no desenho da praça e do parque. A cara BASE_COMUNITARIA da 4D lê a cabine e
  precisa pular a tombada. Custo: 3-6 M eq.
- **R7. A tabela de basquete no parque, que pede uma quadra no parque** (`lista.md:1487-1490`). De onde: 4R. O dono disse "o parque
  segue sem quadra" em 10/11/2026: confirmar. Pede: a quadra no desenho do parque ◆. Ela é lida pela base 5 e pela mesa de
  pingue-pongue da 4D (31% das quadras, `14-a-decoracao.md:1151`). Custo: 6-10 M eq.
- **R8. O barraco do catador e a cerca caída do lixão** ("o grande com o barraco e os fardos", `lista.md:1527-1530`). De onde: 4R.
  Achado agora: "O barraco do catador e a cerca caída ficaram de fora" (`17-o-lixo-e-o-aterro.md:185-186`). Pede: as duas peças no
  `ruinas/estrada/Lixao4R.java`, longe do ponto da carcaça que a 4C2 lê. Custo: 4-7 M eq.
- **R9. O sinal de mastro na garganta do pátio** ("a chegada das estações, a garganta do pátio", `lista.md:1545-1548`). De onde: 4R.
  Achado agora: "A garganta do pátio do terminal e as pontas da via de carga ficaram de fora" (`10-a-ferrovia.md:824-825`). Custo: 2-4
  M eq.

Opcional (não é exigido pela lista): o patinete no patamar de BAIXO do acesso do metrô. O de cima atende o "patamar do acesso"
(`lista.md:1127`); o de baixo saiu porque a 3I põe o lixo ali (`docs/aprendizados/a-decoracao-que-o-carros-nao-ve.md`).

## 5. Divergências e escolhas: manter como estão

- **Os nomeados no pedido:** a cor da doca (`LEIA.md:546-548`); a rede do caminhoneiro, que fica debaixo do caminhão-baú, sem a do
  posto (`LEIA.md:583-584`); a cabine com a cara BASE_COMUNITARIA, não o PLANTAO (`LEIA.md:584-585`); o EPI em 60% pela lista
  (`parte_c_volta.md` item 21); os pares tirados do `MESMA_COISA` (item 23); o mundo da conta do dev contra o do jogo (item 26); o teto
  das cenas com a folga (item 22); as catracas do caminhão de lixo (0,567 e 0,500, item 19).
- **Do mesmo tipo:**
  - na 4D: a balança só no escritório da estação (a ficha LA 10 pedia também o depósito e a feira) e o que só a ficha pedia (os cantos
    do mercado, a gaveta da registradora, o skate na calçada) (`LEIA.md:585-586`);
  - o baú no pé da cama pela ficha (item 20) e a prova dos tetos no posto (item 27);
  - na 2R: a banca na rotatória em 40%, a pedra portuguesa em 30%, os pesos da calçada e as tampas;
  - na 3D: a varanda larga;
  - na 4C1: a perfuratriz em 84% e as mochilas debaixo da lona;
  - na 4C2: as bicicletas da doca a 26°, o articulado em 8,7% e o auto de linha do metrô como tipo novo;
  - na 4S: a chance de 78% e o abrigo em 47%;
  - todas as raridades "anotadas como medidas" (o dono, 01/11/2026: o medido vale).

## 6. O que NÃO é corte (para não pedir por engano)

- **Sem foto no mundo, mas no código:** o carrinho de bebê na fila; a pista de obstáculos, as macas, o tombador, a caçamba e o auto de
  linha da 4R; o saco com o esqueleto, o EPR caído e a prancha da 4S; a garapeira tombada da 4D (`LEIA.md:404-405,456-458,505,576`).
- **Os números do túnel do metrô:** a 4R os deixou porque a 1R já os pinta (`ruinas/estrada/PlanoDoMetro.java:880-881`).
- **A fonte "cerca" do medidor (a 3O):** coberta pela `Ruinas3` da autoauditoria (`dev/variedade/fontes/Ruinas3.java:38,207`).
- **Só medir, não fazer:** a carroça tombada sem nenhuma perto no jogo (item 25, ~0,2 M no contador antigo) e a tábua do terceiro
  trilho contra os vagões (item 28).
- **A memória dos testes do Carros** (a B.8, parcial): o executor está a 6.144 MB com o `forkEvery` 40 (`mods/carros/build.gradle:45-46`),
  e "achar quem segura pede um heap dump". É dívida técnica, não corte (seção 8).
- **Fora da decoração parte 3** (confirmar o escopo, seção 9): os cortes mais antigos da energia (o braço da luminária e a placa da
  torre, `18-a-energia.md:146,269`).

## 7. As frentes propostas, a ordem e o custo (PROPOSTA)

A ordem segue a regra da lista §7.1: quem expõe entra antes de quem chama, e a decoração lê todos. Um build inteiro por vez
(`vaga-um-build-por-vez.md`).

| # | a frente | os cortes | os mods | M eq | pontos |
|---|---|---|---|---|---|
| 0 | a varredura lugar a lugar (só leitura) e o heap dump do Carros | — | todos | 15-30 | 3-6 |
| 1 | **Ruínas** | R1, R2, R4, R6, R7, R8, R9 (e o R3 desenhado) | Ruínas, com a prova nos que leem | 60-90 | 12-18 |
| 2 | **Carros** | C1, C2, C5, C6, C7, C8, C9, C10, C11 | Carros (a decoração só desvia do C1) | 60-90 | 12-18 |
| 3 | **os contratos** | C3, C4, D2, R5 | Ruínas → Carros → decoração | 55-80 | 11-16 |
| 4 | **decoração** | D1, D3-D15 | decoração (lê os outros) | 60-95 | 12-19 |
| | **total** | 35 | | **250-385** | **50-77** |

- **A régua:** o custo fixo de uma frente (o build, as rodadas de foto, as pranchas, os docs) fica entre ~15 e 25 M eq. As menores
  da história, de 8 a 11 linhas, custaram de 26,7 a 28,5 M eq (a 3R, a 3O, a 3C). As de 20 a 30 linhas custaram de 50 a 93 M eq. A 2ª
  parte da 4C fez 17 cortes e 8 linhas em ~9 pontos, sem contar 12 subagentes. Os cortes são mais caros por item que as linhas: são o
  que sobrou porque era difícil (os contratos, as digitais).
- **A ordem:** a 1 e a 2 podem correr juntas (mods diferentes; os builds na fila). A 3 vem depois das duas, porque mexe no
  `VagoesDoMetro` e nas Ruínas. A 4 é a última, porque lê o Carros (o C1, o caminhão de bombeiro) e a base 7. A 0 é barata e pode vir
  antes de tudo.
- **Com a rota nova (PROPOSTA):** o C5 entra na frente do ônibus de 3 partes, o C1 na das motos de entregador, e o R3, o R1 e a
  praça seca do R2 nas frentes da megalópole, que reescrevem os mesmos arquivos. Sem esses, as frentes 1 e 2 caem para ~40-60 M eq
  cada.
- **A cota:** a semanal estava em ~65% às 05:40 de 14/11/2026 e renova em 19/11/2026 às 17:00 (`autoauditoria-final-feita.md`). Com
  o teto de 75%, sobram ~10 pontos: nenhuma frente inteira cabe antes da renovação, a não ser que o dono libere, como em 05/11/2026.

## 8. Os riscos

- **As digitais.** Cada corte vai atrás de uma regra nova (`RegraDa...`), com a regra de antes exata e a prova do limite. As regras
  novas também entram no `ValorDePartidaDasRegrasTest` (`decoracao/src/test/.../ValorDePartidaDasRegrasTest.java:15`). Os ◆ (R1, R3,
  R4, R5, R7) mudam desenhos que outros mods leem (`docs/aprendizados/quem-le-o-desenho-muda-junto.md`,
  `o-desenho-cru-tem-leitores.md`). Mover uma conta da decoração para as Ruínas (C4, R5) só é seguro com a mesma fórmula e o mesmo sal,
  provado pela digital de antes. A extensão da regra do Carros já vazou pelo classpath uma vez
  (`docs/aprendizados/o-recurso-de-teste-vaza-pelo-classpath.md`).
- **O tempo.** O `QuedasNaMetropoleTest.oCusto` deu 312,5 ms sob carga, contra a trava de 300, e passa sozinho (250,0 ms;
  `LEIA.md:641-643`). Toda obra nova nas Ruínas e no Carros soma a ele.
- **A memória.** O executor do Carros está a 6.144 MB com o `forkEvery` 40 (já caiu com 3.584 e 4.608 MB, `LEIA.md:531`); a decoração,
  as Ruínas e o dev estão a 2.560 MB. Cada corte traz testes novos. O heap dump da B.8 (frente 0) reduz o risco antes da frente 2.
- **O build.** 1.269 casos em 228 classes; o inteiro levou das 03:05 às 04:21, e o Carros de novo das 04:29 às 05:29 (14/11/2026,
  `LEIA.md:641-643`). Um por vez.
- **As fotos.** Os cortes moram em lugares raros (a mina grande, o paiol, o lixão, o abrigo, a garganta do pátio). A 4R não achou
  vários a até 32.000 blocos (`LEIA.md:456-458`; `docs/aprendizados/a-conta-nao-e-o-mundo.md`, `o-chao-de-mentira-se-calibra-pelo-jogo.md`).
  Os mares secos vão mudar o terreno: as fotos dos cortes devem vir antes deles, ou ser refeitas depois.
- **O medidor.** Cada item novo precisa da família e do teto (até 60%; até 80% o que define o cômodo; λ ≤ 0,5 por caminhada), e da
  complementaridade. O medidor confere que o item está SÓ nos lugares dele, não que está em TODOS. Por isso a cela (D9) e o metrô
  (D15) passaram sem aviso.
- **Os conflitos com a rota nova.** A megalópole e as rodovias reescrevem a calçada, as fachadas, a Frota e o `Articulados`. Fazer
  esses cortes em paralelo com elas dá conflito de merge (seção 7).

## 9. Pontos ambíguos (para o dono ou o planejador)

1. **O "seguir como está" de 10/11/2026 contra o "implementar todos" de 14/11/2026.** Valem para a curva e o T da faixa-guia, a
   mangueira na rua, a geladeira como guardado, a cabine tombada, o parque sem quadra e o letreiro ("fica sem fazer"). Contei todos como
   corte. O letreiro e o parque sem quadra são os mais discutíveis.
2. **O degrau entre os lotes:** o de verdade (três mods) ou o desenhado (PROPOSTA); agora ou junto da megalópole.
3. **A empilhadeira do dominó:** o Carros põe e o dominó da 3I muda (a opção a, PROPOSTA), ou a decoração põe um bloco do Carros (a
   opção b, contra a regra das famílias).
4. **A geladeira:** a opção sem o overhaul (o mesmo loot) é a recomendada; o loot próprio fica para o overhaul do plano antigo.
5. **A rede do caminhoneiro no posto:** é divergência e fica como está; não fazer a versão do posto.
6. **O escopo de "todos os cortes":** só a decoração parte 3 (este levantamento) ou também os cortes mais antigos (a energia, a
   variação).
7. **A varredura lugar a lugar:** o posto de saúde não tem corredor (`decoracao/Saude4S.java:48-49`), e a lista põe a faixa-guia e o
   corrimão no "corredor do posto" (`lista.md:554,605`). Pode haver outros lugares sem dono como a cela e o metrô; a frente 0 acha.
8. **O laboratório da mina:** a mina não tem prédio de laboratório. A PROPOSTA é uma sala no escritório; outra saída é um prédio novo
   nas Ruínas, que contraria "criar peça nova só quando a estrutura não funcionar sem ela".
