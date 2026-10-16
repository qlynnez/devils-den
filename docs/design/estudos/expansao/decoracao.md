# O mod de decoração: os props dos interiores (as ideias gerais e o plano, 15/10/2026)

atualizado: 16/10/2026

**O pedido do dono** (15/10/2026): "o mod de decoração, que exigirá um pouco mais de atenção; por enquanto, reúna as ideias gerais.
Concentre-se nos interiores das cidades, como nos escritórios, nas vendinhas, nos mercados, etc. e itens típicos de farmácias,
hospitais, shoppings, praças, etc." Antes (08/10/2026): "Isso inclui todas as estruturas das cidades – farmácias, hospitais, mercados,
comércios, restaurantes, bares, escolas, igrejas – além de lixo nas ruas e outros elementos." E o que ficou guardado para esta fase: os
móveis "gaveteiros, camas etc." (06/10/2026); "Na atualização dos props, ao falar de decoração, aprofundaremos esse tópico dos interiores
dos ambientes" (07/10/2026); rodas, pneus e peças jogados perto dos veículos e as portas caídas ([[props-junto-dos-veiculos]]); e o
overhaul do loot: "os baús comuns do Minecraft deixarão de existir", no lugar deles "armários, estantes, gabinetes, mesas, bolsas"
([[loot-overhaul-futuro]]). O nome M4A6 é do agente; **tudo o mais aqui é proposta do agente**.

## 1. A recomendação: um mod novo, `decoracao`

**Um mod próprio** (`mods/decoracao`, o id `devilsden_decoracao`), no **nível 4**: lê as Ruínas (as plantas, os Volumes dos prédios) e
os Carros (para não pôr um móvel na paleteira e para os props junto dos veículos); ninguém o lê. Entra no mundo pelo gancho
`Estrada.DEPOIS`, como o mod Carros (`Estacionar`).

Por quê, e não dentro das Ruínas:
- **corre em paralelo** com o M4A3, os militares e as indústrias sem tocar nenhum arquivo deles (o `Arquiteto.java` já tem 2.788 linhas e
  é o arquivo mais disputado);
- **não muda nenhum desenho**: ele lê o Volume pronto (`Rodovias.volume`, já com o estrago e a queda) e só escreve onde o Volume diz AR e o
  mundo tem ar. O hash de antes das Ruínas fica igual ([[LEIA]], "O hash de antes");
- são **muitos blocos** (60 a 90 no fim): o registro, os modelos, as texturas e os nomes num namespace só deles; o pack pode ligar e
  desligar a decoração;
- é o que o dono chamou de "mod de decoração" e "mod de props".

O preço: a conta dos cômodos sai do Volume (as paredes, o piso, o teto), e não do desenho de cada tipo. É o que o `Arquiteto.guardar` já
faz para achar onde pôr o baú (`lugarDeGuardar`: o piso embaixo, o ar ali e em cima, o teto até 3 andares acima, a parede ao lado, longe
da escada), então a regra existe e está provada. A ordem entre os ganchos do Fabric não é garantida (o comentário do `Estrada.place`):
por isso o mod de decoração **lê** as paleteiras e os veículos dos lotes e desvia deles, em vez de depender de quem escreve primeiro.

## 2. Os blocos por ambiente (as ideias gerais)

Cada bloco com o FACING, o estado (inteiro, gasto, tombado ou quebrado) e, quando faz sentido, a forma (a variante). Os marcados com ▣
são **guardados** (têm o loot: o lugar do overhaul). A coluna "leva" diz em que leva entram (seção 6).

| ambiente | onde (o `Predio.Tipo` de hoje) | os blocos | leva |
|---|---|---|---|
| **escritório** | TORRE, ESTACAO, TORRE_DE_CONTROLE, a administração do presídio, da base e da fábrica | a mesa de escritório (com o monitor apagado ou sem), a cadeira giratória (em pé, tombada), a divisória de baia, o arquivo de aço ▣, o armário alto de aço ▣, o bebedouro de galão (vazio), a copiadora, o vaso com a planta seca, o quadro branco (em branco), o painel de forro caído, a papelada no chão (a camada, sem letra), o cofre ▣ (raro) | 1 |
| **vendinha / loja / conveniência** | LOJA, CONVENIENCIA, a loja do POSTO | o balcão com a caixa registradora, a prateleira de parede ▣, o freezer horizontal (a tampa aberta, vazio), a geladeira de bebidas de porta de vidro (sem marca), o expositor de balcão, os engradados empilhados, o banquinho | 1 |
| **mercado** | MERCADO | a gôndola dupla (cheia, vazia, tombada; 2 blocos), o caixa com a esteira, o carrinho de compras (em pé, tombado), a cesta, a geladeira vertical ▣, o freezer ilha, a balança do hortifrúti, a banca de caixotes vazios; os pallets e as paleteiras de hoje | 1 |
| **farmácia** | FARMACIA | o balcão de atendimento, a prateleira branca de remédios ▣, a gôndola baixa, a balança de farmácia (a de pé), as cadeiras de espera | 1 |
| **hospital** | HOSPITAL | a cama hospitalar (com e sem colchão, tombada; 2 blocos), a cadeira de rodas, o suporte de soro, o biombo, o armário de remédios ▣, o carrinho de emergência ▣, o monitor apagado, as cadeiras de recepção em fileira, o balcão da recepção, a maca, o foco cirúrgico de teto, o cilindro de oxigênio deitado | 1 |
| **praça e parque** | PARQUE, os cantos da rotatória, a praça da vila | o banco de praça (madeira e concreto; o de hoje é o do ponto), a lixeira de poste (tombada), o bebedouro seco, o balanço (a barra e as correntes), o escorregador, a gangorra, a mesa de jogos de concreto (o tabuleiro em quadrados, sem letra), a mureta do canteiro, o orelhão (sem logo) | 1 |
| **casa** (o dono: "gaveteiros, camas") | CASA, SOBRADO, EDIFICIO | a cama (solteiro, casal: 2 blocos), o gaveteiro e o criado-mudo ▣, o guarda-roupa (2 de altura) ▣, o sofá, a poltrona, a mesa de jantar e as cadeiras, o fogão, a geladeira ▣, a pia seca, o armário de cozinha ▣, a TV apagada, o tapete sujo; o banheiro (a privada, a pia, o box) | 1 (o quarto e a cozinha), 2 (o resto) |
| **shopping** | SHOPPING, o TERMINAL do aeroporto | a vitrine com o manequim sem rosto, a arara de roupas, o banco de shopping, o vaso grande seco, as mesas e as cadeiras da praça de alimentação, o balcão de lanchonete, a lixeira dupla, o quiosque | 2 |
| **restaurante e bar** | a LOJA sorteada como bar ou restaurante (abaixo) e o térreo comercial dos edifícios | a mesa de bar (de plástico, de ferro), as cadeiras empilhadas, o balcão com as banquetas, o fogão industrial apagado, a coifa, a geladeira de bebidas ▣, os engradados, as garrafas quebradas no chão, a mesa de sinuca | 2 |
| **escola** | ESCOLA | a carteira com a cadeira (em fileiras), a mesa do professor, o quadro-negro (em branco ou riscado, sem letra), o armário de aço ▣, a estante de livros ▣, o bebedouro seco, os bancos da quadra | 2 |
| **igreja** | IGREJA | o banco de igreja (em fileiras, uns tombados), o altar (o de hoje, no desenho), o ambão, o castiçal (apagado), a pia batismal seca | 2 |
| **delegacia e presídio** | DELEGACIA, PRESIDIO (M4A3) | o beliche de concreto, a privada de aço, a mesa de interrogatório, o armário de armas vazio ▣, o arquivo ▣ | 2 (depois do M4A3) |
| **quartel e fábrica** | QUARTEL (militares), FABRICA (indústrias) | o beliche de ferro, o armário de soldado ▣, a bancada de ferramentas ▣, o torno parado, a estante de peças ▣ | 2 (depois das etapas) |
| **lixo nas ruas** (o dono, 08/10/2026) | as calçadas das cidades, os becos, os lotes vazios | os sacos de lixo (a camada), o lixo espalhado, a caixa de papelão, o colchão velho, a lixeira de rua tombada, a caçamba de entulho ▣, o carrinho de compras na calçada | 2 |
| **junto dos veículos** ([[props-junto-dos-veiculos]]) | ao lado do carro sem roda, sem porta, batido | a roda solta, o pneu deitado, a porta caída (o `PECA_RODA` e o `PECA_PORTA` já são tipos do mod Carros, `Categoria.PECA`: postos como veículo, sem bloco novo), o para-choque no chão. ⛑ 16/10/2026, FEITO no mod Carros (proposta do agente, para o dono ver): as peças dos aviões eram grandes demais para o carro, e entraram seis tipos novos na escala dele (a roda de carro, a porta, o capô, o para-choque, as miudezas e os pneus empilhados do posto), com o pneu do acostamento das rodovias; como funciona em `docs/arquitetura/09-os-carros.md`, "As peças soltas junto dos carros" | 3 |

**A LOJA ganha a "cara" pela decoração** (sem mexer na planta): a semente do prédio com o sal da decoração sorteia o que a loja era —
roupa (30%), bar (20%), restaurante (15%), lanchonete (15%), eletrônicos (10%), vazia e saqueada (10%). Assim "restaurantes e bares"
entram sem um `Predio.Tipo` novo (nenhuma planta muda).

Os andares: no HOSPITAL, o térreo é a recepção e os de cima os quartos; na TORRE, cada andar sorteia o escritório aberto (as baias) ou as
salas (as mesas soltas); no EDIFICIO, cada apartamento (o cômodo entre as paredes) sorteia sala, quarto ou cozinha.

## 3. Como entram nos interiores já gerados

1. **Os cômodos** (`Interiores`, conta pura): em cada andar do Volume pronto, as células com o piso firme embaixo (PISO, LAJE, as lajes com
   viga), o AR nela e na de cima e o teto até 3 andares acima; juntas pela vizinhança (a parede, o vidro e a grade separam). Cada cômodo
   sabe as portas (o AR que atravessa a parede), as janelas, as paredes de encostar e o tamanho.
2. **O ambiente:** pela tabela do tipo do prédio (seção 2) e pelo sorteio da LOJA, do andar e do apartamento.
3. **As receitas** de cada ambiente: o ENCOSTADO (o armário, a estante, a cama, a geladeira: na parede, virado para dentro), as FILEIRAS
   (a gôndola, a carteira, o banco de igreja: com o corredor de 2), as ILHAS (a mesa com as cadeiras), os CANTOS (o vaso, o bebedouro) e
   o SOLTO (a cadeira tombada, o carrinho, o lixo).
4. **As regras:** nada na frente de uma porta, na escada ou a 1 dela (o `pertoDeEscada` do Arquiteto); o caminho da porta até 80% do piso
   livre continua aberto (a busca depois de pôr); nada em cima de nada que não seja o piso (nada voando); a densidade pelo estado do prédio
   (o mais destruído tem menos móveis e mais tombados: de 15% a 40%); nada na célula de uma paleteira, de um carro da vaga ou do pedaço de
   avião (lidos do mod Carros); nada no núcleo da queda (o Volume já vem cortado).
5. **A saída:** a lista dos móveis do prédio (`x, y, z, o bloco, o rumo, o estado`), sorteada uma vez pela semente do prédio com o sal da
   decoração e guardada (o padrão do `Rodovias.volume`).
6. **No mundo** (`Mobiliar`, o gancho): em cada chunk, os prédios que encostam nele (`Rodovias.plantasPerto`), os móveis que caem no chunk,
   cada um só onde o mundo tem ar (ou planta, ou entulho solto: a regra dos pedaços do carro).
7. **Os guardados** (a 3ª leva, o overhaul): o baú e o barril que a Construcao pôs viram o móvel guardado do ambiente (o arquivo no
   escritório, o guarda-roupa na casa, a geladeira no mercado, o armário de remédios na farmácia), com a mesma tabela do loot
   (`Arquiteto.categoriaDoLoot`) e o mesmo "já saqueado" (`Construcao.saqueado`, público). Pede tornar pública a semente do loot
   (`Construcao.semente`, hoje private): a única mudança nas Ruínas. Só nos chunks novos.

⚠ **Só nos chunks novos.** O mundo que já existe não ganha móveis; as fotos pedem um mundo novo.

## 4. As classes (todas novas, em `mods/decoracao/src/main/java/com/devilsden/decoracao/`)

| arquivo | o quê |
|---|---|
| `DevilsDenDecoracao.java` | o `ModInitializer`: os blocos, `Estrada.DEPOIS.add(new Mobiliar())`, o `esquecer` no LOAD do mundo |
| `BlocosDaDecoracao.java` | o registro (as abas do criativo) |
| `bloco/Movel.java` | o bloco genérico de 1 bloco: o FACING, o ESTADO (inteiro, gasto, tombado) e a FORMA (as variantes da família); a colisão pela forma |
| `bloco/MovelDuplo.java` | o de 2 blocos (a cama, a gôndola, o guarda-roupa): a PARTE (como a `Bomba` com a METADE) |
| `bloco/MovelGuardado.java`, `bloco/MovelGuardadoBlockEntity.java` | o guardado com o loot (`RandomizableContainerBlockEntity`): o lugar do overhaul |
| `bloco/Camada.java` | o lixo, a papelada e o pó no chão (a camada fina, como o `Camadas` das Ruínas) |
| `Ambiente.java` | o enum dos ambientes, a tabela do tipo do prédio e o sorteio da LOJA, do andar e do apartamento |
| `Comodos.java` | os cômodos do Volume (a busca, as portas, as paredes) |
| `Interiores.java` | as receitas e as regras; a lista dos móveis guardada; o sal e os canais (1850 a 1899, se usar o `Povoados.dado`) |
| `Mobiliar.java` | o gancho `Estrada.DepoisDasRuinas`: escreve os móveis do chunk |
| `Guardados.java` | (3ª leva) o baú vira o móvel guardado |
| (no mod Carros) `C/JuntoDosCarros.java` | (3ª leva) as peças soltas perto do carro sem roda, sem porta, batido (lê a ficha do `Carro`): como as peças são veículos (`PECA_RODA`, `PECA_PORTA`), quem põe é o `Estacionar`, não o gancho da decoração (`C/` é `mods/carros/src/main/java/com/devilsden/carros/`). Feito em 16/10/2026, com os tipos novos na escala do carro (`PECA_RODA_DE_CARRO`, `PECA_PORTA_DE_CARRO` e os outros) |

E fora dele: `mods/settings.gradle` (`include 'decoracao'`), o `build.gradle` do mod (o molde: `lab/mod-teste`, como manda o
`docs/arquitetura/02-anatomia-de-um-mod.md`; depende das Ruínas e dos Carros como o Carros depende das Ruínas), o `mods/dev/build.gradle`
(o jogo de teste com o mod), `lab/gera_decoracao.py` (os JSON: os modelos de cubos, como o `lab/gera_mobiliario.py`, com a conferência
do fim) e `lab/gera_texturas_decoracao.py` (as texturas 16x16 por código). No dev: `D/VitrineDaDecoracao.java` (`/dd decoracao vitrine`:
todos os móveis em grade, em todos os estados) e `/dd decoracao contar RAIO NOME` (quantos móveis por ambiente).

## 5. Os testes, as prévias e as fotos

- `InterioresTest`: 200 prédios de cada tipo (os Volumes do `Arquiteto.projetar`, sem o jogo): nada na porta nem na escada, o caminho da
  porta aberto, todo móvel em AR do Volume e apoiado no piso, o de 2 blocos inteiro, o mesmo resultado duas vezes, a densidade dentro da
  faixa por estado; todo `Predio.Tipo` com loot tem um ambiente (o teste reprova o tipo novo sem linha na tabela: o aviso para o M4A3, os
  militares e as indústrias).
- `ComodosTest`: casos desenhados à mão (a sala com duas portas, o corredor do hospital, o átrio do shopping, o andar desabado pela metade).
- `BlocosDaDecoracaoTest`: todo bloco tem o blockstate, o modelo, a textura e o loot do bloco (como o `NomesDosBlocosTest` das Ruínas).
- **As prévias sem o jogo:** `PreviaDosInterioresTest` (o PNG de cada andar visto de cima, cada móvel pintado pela família: o mercado, o
  escritório, o hospital, a casa, a farmácia, a loja de cada cara); `python lab/previa_blocos.py decoracao_escritorio` (e uma cena por
  ambiente: a `previa_blocos.py` ganha o `--mod decoracao` para ler os assets dele).
- **O roteiro** (`mods/dev/roteiros/m4a6-decoracao.txt`, mundo novo): a vitrine; depois, por ambiente, o `/dd ir_predio` de hoje com a
  vista de dentro (`/dd ir_predio mercado 0 dentro 0 1 0`, `/dd ir_predio torre 0 saguao 0 1 0`, `/dd ir_predio hospital 0 dentro 0 5 0`
  para o 2º andar, `/dd ir_predio farmacia 0 dentro 0 1 0`, `/dd ir_predio loja 0 dentro 0 1 0` e `loja 1`, `loja 2` para as caras,
  `/dd ir_predio parque 0 quina 15 12 -30`, `/dd ir_predio casa 0 dentro 0 1 0`) e a contagem.

## 6. O tamanho, as levas e o corte

**Grande** (5 a 8 M tokens, 12 a 18 h; estimativa do agente). Em três levas, cada uma revisável sozinha:
1. **A 1ª leva** (o núcleo, ~30 blocos): o mod, a conta dos cômodos, os ambientes escritório, vendinha/loja, mercado, farmácia, hospital,
   praça e o quarto e a cozinha da casa;
2. **A 2ª leva** (~30 blocos): shopping, restaurante e bar (as caras da LOJA), escola, igreja, o resto da casa, o lixo nas ruas, e as
   linhas dos tipos novos do M4A3, dos militares e das indústrias;
3. **A 3ª leva:** os guardados viram móveis (o overhaul do loot, só a troca do bloco; os itens próprios ficam para depois) e as peças
   junto dos veículos.

Situação (15/10/2026): a 1ª leva e a 2ª (menos as linhas dos tipos novos do M4A3, dos militares e das indústrias, que esperam os
tipos existirem; e o quarto e a cozinha, que passaram da 1ª para a 2ª) estão feitas: [[14-a-decoracao]]. O que mudou do plano: a cara
"eletrônicos" ficou só nas lojas do shopping e do térreo do edifício; a escada rolante, a sinuca e as camas da casa são de dois blocos;
o lixo da rua sai da conta da calçada (o LixoNasRuas), não de um bloco de camada.

Situação (16/10/2026): a **3ª leva** está feita ([[14-a-decoracao]]): os guardados viram móveis com o mesmo loot (lido do baú no mundo:
a tabela e a semente; não precisou tornar pública a `Construcao.semente`, e as Ruínas não mudaram), a delegacia, a cela, os bombeiros, o
escritório, o refeitório e os galpões da indústria (lidos da obra do M4A5, não de um `Predio.Tipo`), o lixo na meia-laje e as cadeiras
da recepção viradas para o balcão; o presídio liga pelo nome quando o M4A3 trouxer o tipo. O que mudou do plano: a tabela do ambiente é
pelo nome (o teste reprova o tipo sem linha), os guardados são os móveis de sempre com o inventário (não um bloco à parte) e as peças
junto dos veículos ficaram para depois.

Situação (16/10/2026, depois das fotos): a **4ª leva** está feita ([[14-a-decoracao]]): os pontos fracos das fotos (o mercado com as
gôndolas em corredores, a enfermaria cheia, a mangueira e a gôndola refeitas, a colisão de 2 blocos dos altos, a sala de controle da
indústria, os galpões com o telhado esburacado mobiliados, o lixo de volume na meia-laje, a casa com o banheiro de uma porta e a
cozinha perto da sala) e a variedade (a oficina do posto, a lavanderia e o cabeleireiro, o quadro, o vaso, a cortina rasgada): 119
móveis. Proposta do agente, para o dono revisar no roteiro `decoracao-4`.

Se o tempo apertar: entregar só a 1ª leva, com os blocos de 1 bloco (os de 2 blocos como 2 móveis encostados) e o estado só inteiro e
tombado.

## 7. A lore e as regras

Nada na lore trata dos interiores: nada contradiz. Sem água (o bebedouro, a pia, o freezer e a pia batismal secos), sem fogo (o fogão e
o castiçal apagados), sem palavra nem logo (a geladeira sem marca, o quadro sem letra, o orelhão sem a marca da companhia, a papelada sem
texto), sem gente (o manequim sem rosto é um bloco, não um mob), as texturas por código ([[nada-com-cara-de-padrao]]: cada móvel com 2 a 3
desenhos sorteados pela posição, como as placas).

Vizinhos: [[LEIA]] · [[industriais]]
