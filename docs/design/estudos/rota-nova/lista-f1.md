# A lista da frente F1 da rota nova: os presos do poste e os relógios

atualizado: 28/11/2026
cobre: a 1ª tarefa da frente F1 (o pedido em `pedidos/F1.md`; o pedido completo na seção "F1" do `plano.md`): o que muda, onde (o arquivo:linha do main `a1cfbcca`) e a prova de cada linha; o que fica de fora, com a razão; as divergências achadas

> O dono, 14/11/2026: o tênis no poste da vila "parece flutuar", "lembra um balão", "o tamanho está grotesco"; os relógios de parede
> "aparecem perfeitos". As respostas de 14/11/2026 ~11:30 (o `plano.md`, 7.0): os cadarços cinza de 1 px (P1) e as rachaduras também nos
> outros relógios (P4). O resto é o padrão do plano; onde dito, **PROPOSTA do agente**. O medido no jogo vale sobre o número daqui.

## As linhas

| # | o que muda | onde | a prova |
|---|---|---|---|
| 1 | **O tênis refeito** (a forma 2 do `pipa_presa`): uma função nova `calcado.tenis_pendurado` (o `calcado.tenis` da 3I não muda), cada pé com ~4,5 px de comprido, 2 de largo e 2 de alto no calcanhar, a sola clara de 0,5 a 1 px, o cabedal na cor, a boca escura e a biqueira, de bico para baixo, um pé de cada lado do meio do braço; o par com ~5 × 5 px, a boca de 3 a 5 px abaixo do braço (a face de baixo dele, y 22), menor que a cúpula da luminária (8 × 5 px) | `lab/calcado.py` (a função nova, depois do `tenis`, `:122-141`); `lab/r4_obras.py:425-433` (a forma 2) | a prévia ampliada antes do jogo (o par lê como tênis, não como balão: a lição o-icone-pequeno-engana); a foto de perto com a luminária no quadro |
| 2 | **Os dois cadarços**: elementos de 1 × 1 px no cinza do cabo da fiação (~RGB 56, a textura nova `r4_cadarco`), cada um da boca de um pé até o braço, girados ±22,5° em volta do eixo do braço (o x do modelo: o tênis fica de través, `Rua4R.java:963`); a volta por cima do braço a 0,3 px das faces de lado (z 6 e 10) e deitada na face de cima (y 26), o nó em y 26-27; a UV explícita no que passa do bloco (o `uv_dentro`, que o `r4_base.modelo` já chama) | `lab/r4_obras.py:81-84` (a textura) e `:425-433` | o `PresosDa4RTest` (linha 9); o `gera_4r.py` (a conferência dos 5 ângulos e do que passa de -16 a 32); a foto |
| 3 | **A pipa e a armação presas** (as formas 0 e 1): a linha sai da pipa até o cano do poste (a face dele em z 22, a 6 px da divisa) e dá a volta nele (o vão por dentro de x 5,7 a 10,3 e de z 21,7 a 26,3, a 0,3 px das faces; a volta de trás deitada na face de trás do cano, puxada pela pipa). Na árvore (`Obras4R.java:942-971`, o `tronco_morto` é cheio) tudo o que passa do z 16 fica dentro do tronco: um modelo só serve aos dois apoios, sem estado novo | `lab/r4_obras.py:415-424` | o `PresosDa4RTest`; as fotos da pipa no poste e na árvore |
| 4 | **A sacola presa** (a forma 3): a sacola amarrotada sobe para perto do braço e a alça dá a volta nele (a mesma volta dos cadarços: os lados a 0,3 px, deitada em cima) | `lab/r4_obras.py:434-437` | o `PresosDa4RTest`; a foto (o `sacola_poste` novo, linha 13) |
| 5 | **O tênis do vão** (PROPOSTA do plano, pela coerência): no `FiosRenderer`, cada pé vira uma caixinha 3D de 4,5 × 2 × 2 px (os 6 lados), e o cadarço fica com 1 px; o comentário de `:199` passa a dizer o que o código desenha | `mods/ruinas/src/client/java/com/devilsden/ruinas/client/FiosRenderer.java:195-200`, `:241-257`, `:283-295` | o compilador; a foto do `/dd fios vitrine` (a `VitrineDosFios`) |
| 6 | **As faces dos relógios** por hora, no `_relogio(hora, desgaste)`, legíveis de 3 a 5 blocos: o `relogio_N_rachado` (2 ou 3 trincas claras e longas, ramificadas, com a linha escura ao lado, sem cara de ponteiro), o `relogio_N_quebrado` (a estrela de trincas saindo de um ponto, 1 a 3 cacos faltando, o mostrador mais escuro por baixo) e o `relogio_N_sem_ponteiro` (o opcional do plano: entra no sem vidro, linha 7). PROPOSTA do plano: o inteiro perde a trinca fraca de hoje (`:2522-2526`), para o inteiro e o rachado se separarem; o relógio da estação muda junto | `lab/gera_texturas.py:2494-2531` e `:2615-2616` | a prévia ampliada (as 4 faces lado a lado, 3 × 3, 8×); a foto da vitrine a 3 e a 5 blocos |
| 7 | **O relógio de parede na mistura**: a lista do blockstate passa a 4 horas × as faces, com o peso, mais duas formas no mesmo lugar, dentro da caixa do reto: o TORTO (o quadrado de 7,6 px girado +22,5° e −22,5° em volta do eixo da parede, encostado nela: cabe no envelope do reto, de x 3 a 13 e de y 5 a 15; a revisão da F1) e o SEM VIDRO (a face funda com a moldura, a receita do relógio de ponto da 3I, `decoracao3_3i.py:816-819`). Os pesos de partida (PROPOSTA do plano): INTEIRO, inteiro 50%, rachado 30%, torto 10% (5% para cada lado), quebrado 10%; GASTO, inteiro 15%, rachado 35%, quebrado 30%, sem vidro 20%. O ABERTO usa a lista do INTEIRO; o TOMBADO e o QUEBRADO, a do GASTO (como hoje: o relógio não tomba, `gera_decoracao.py:1469`) | `lab/gera_decoracao.py:1262-1266` (os desenhos), `:1528-1529` (as faces das Ruínas), `:1679-1681` e `:1688-1698` (a lista) | o medidor (linha 10); o `BlocosDaDecoracaoTest`; o `GiroDosModelosTest`; o `PenduradosPresosTest` (linha 11) |
| 8 | **As rachaduras nos outros relógios** (⚑ P4, "Exatamente"): o RELÓGIO DE PONTO (as variantes de vidro 0 a 3 e o caído 10 e 11, pela mesma troca da face na lista; o sem vidro 4 e 5 e o arrancado ficam) e o RELÓGIO DAS RUÍNAS (a estação, a torre de 4 relógios e o centro da rotatória: a lista de cada hora com o inteiro, o rachado e o quebrado). Os pesos (PROPOSTA do agente): o ponto como o de parede sem as formas (INTEIRO 50/30/20, GASTO 20/40/40; o caído, rachado e quebrado mais); o das Ruínas, a céu aberto, inteiro 30%, rachado 40%, quebrado 30% | `lab/gera_decoracao.py` (o ramo das variantes, `:1650-1665`); `lab/gera_galpoes.py:131-152` (⚠ o plano diz `gera_mobiliario.py`: o código diz que quem escreve o `relogio` das Ruínas é o `gera_galpoes.py`; a família `L-galpoes` tomada) | o medidor; o `Presos3ITest` segue verde (a troca é só de textura, o mesmo desenho); as fotos da estação e da rotatória |
| 9 | **O peso na lista** (a estreia do `weight` na decoração): o escritor da lista ganha o peso por modelo, no molde do `var(m, y, peso)` do `lab/gera_mobiliario.py:93-100`; e a chave `--sem-mistura` (PROPOSTA do plano) escreve as listas de antes (só as horas), para isolar um defeito | `lab/gera_decoracao.py:1688-1698` e o `__main__` (`:1779-1785`); o mesmo no `gera_galpoes.py` | a conferência do gerador (`conferir`); o medidor |
| 10 | **O medidor da mistura** (a versão mínima, que serve depois à F2 e à F3): o `MisturaDoClienteTest`, um teste puro novo na decoração, com a regra do cliente conferida no código do jogo e não de memória: a semente da posição (`Mth.getSeed`, com o `x * 3129871` em int), o `LegacyRandomSource` (o vanilla) e o `SingleThreadedRandomSource(42)` do Sodium 0.5.13 (conferido pelo javap: os dois são a mesma conta), o `Math.abs((int) nextLong()) % total` e o `WeightedRandom.getWeightedItem`. Ele lê os blockstates e calcula, posição a posição, o modelo que o cliente escolhe; confere a faixa do inteiro em cada chave, que cada desgaste aparece ao menos uma vez (um zero é defeito) e que nenhum visual passa de 50% da família. Nos três relógios | `mods/decoracao/src/test/java/com/devilsden/decoracao/MisturaDoClienteTest.java` (novo) | na vaga leve; o número medido vai para o doc 14 |
| 11 | **O `PenduradosPresosTest` lê TODOS os modelos da lista** de cada pendurado (hoje lê pelo nome da variante, `:58`, e não veria o torto nem o sem vidro), e o relógio de parede entra nele, na parede (z 16), com cada modelo da lista do INTEIRO e do GASTO | `mods/decoracao/src/test/java/com/devilsden/decoracao/PenduradosPresosTest.java:58`, `:269-292` | na vaga leve |
| 12 | **A caixa real** dos modelos novos do relógio (a B4, "nada dentro de nada"): o `python lab/caixas_reais.py` de novo, com a união sem a caixa contida numa já posta (a revisão da F1: as alternativas da lista são exclusivas); o torto e o sem vidro cabem na caixa do reto, e a tabela sai IGUAL à do main, byte a byte (medido: o `git diff` vazio contra o a1cfbcca; 1.209 geometrias, 12.344 caixas, 490 que passam da célula); na 1ª versão, com o torto de 10 px, o volume da união do INTEIRO ia de 100,36 a 200,72 px³ e o relógio sobre o freezer do açougue saía do mundo | `mods/decoracao/src/main/resources/data/devilsden_decoracao/caixas_reais.json` (pelo `lab/caixas_reais.py:193-237`, a união dos modelos da lista) | o `--confere`; os dois testes na vaga leve |
| 13 | **A foto certa**: o `/dd decoracao4r ir tenis_poste` pega `estado > PIPA_ARMACAO` e acha também a sacola; passa a `== TENIS_PENDURADO`, e entra o `sacola_poste` | `mods/dev/src/main/java/com/devilsden/dev/IrNa4R.java:66` e `:259-260` | as fotos (o log do `/dd` diz o que achou) |
| 14 | **A vitrine dos relógios**: `/dd decoracao4r relogios` põe numa parede de concreto as grades N × N do mesmo estado (o de parede INTEIRO e GASTO, o de ponto, o das Ruínas), onde a mistura aparece; `/dd decoracao4r relogios ver G D` leva a câmera à grade G a D blocos | `mods/dev/src/main/java/com/devilsden/dev/VitrineDosRelogios.java` (nova), registrada no `IrNa4R.registrar` (`:92-103`) | as fotos a 3 e a 5 blocos |
| 15 | **O `PresosDa4RTest`**, novo, nas Ruínas, no molde do `Presos3ITest`: nos modelos (voxels de 1/4 de px, girados), as formas 0 a 3 envolvem o apoio (o cadarço e a alça cruzam o plano y 22 dos dois lados do braço e fecham por cima, deitados na face de cima; a linha da pipa e da armação cruza o plano z 22 dos dois lados do cano e fecha atrás dele), nada entra no apoio, o que toca é peça grossa (1 px ou mais em duas medidas) e nada sobra solto. Na amostra (as cidades do `Frente4RTest`: a conta da `Rua4R` e as praças), cada `pipa_presa` tem o apoio que o modelo dela supõe: debaixo do braço (o 1º bloco do braço do poste inteiro, o tênis de través), ao lado do cano (de costas para ele) ou ao lado do tronco | `mods/ruinas/src/test/java/com/devilsden/ruinas/cidade/PresosDa4RTest.java` (novo) | na vaga leve: falha nos modelos de hoje (as 4 formas, o vão de 6 px) e passa no ramo |
| 16 | **As digitais**: nenhuma muda. A conta e os blocos postos são os mesmos (o `Frente4RTest` segue com 90 presos e 20 tênis em 3.347 postes, doc 08:2470), e as digitais da decoração hasheiam o `Movel`, não o modelo | nenhum arquivo | a tabela das caixas reais igual à do main (o passe da B4 faz no mundo o mesmo de antes); o `NadaDentroDeNadaTest` (os 20 tipos: 840 prédios, 177 brigas na regra de antes, 0 com a regra), o `DigitaisDa2STest` e o `Frente3DTest` (a padaria e o açougue) verdes; o resto, no trem |
| 17 | **As fotos**, no mundo novo `teste_rn_f1` (a semente 20261003): o tênis de perto a 3 blocos, de baixo e do lado da rua, com a luminária no quadro; a pipa, a armação e a sacola no poste e a pipa na árvore; o `/dd fios vitrine`; a vitrine dos relógios a 3 e a 5 blocos; um escritório com a visão noturna; o relógio da estação e o da rotatória. O ANTES roda neste ramo com as ferramentas do dev novas e os modelos de antes (o mesmo roteiro, os mesmos pontos que o jogo achou); o DEPOIS, com tudo | `mods/dev/roteiros/rota-f1.txt` (novo) | as pranchas ANTES e DEPOIS em `docs/design/estudos/rota-nova/f1-*.jpg`; nenhum "Invalid rotation" nem "Failed to load model" no log |
| 18 | **O tempo de abrir o jogo** antes e depois (os modelos se assam ao abrir; ~80 modelos novos em milhares): o tempo até o título no log das duas rodadas e, se a máquina ficar sozinha, a medida pelo `maquina_sozinha.sh` | os logs das rodadas | o número das duas rodadas no relatório |
| 19 | **Os docs**: o 08 (as 4 formas presas, o tênis novo, o apoio no meio do bloco), o 14 (a mistura pelo cliente com o peso, as faces e as formas dos relógios, o medidor, os pesos medidos) e o 18 (o tênis do vão); ao integrador, a lição candidata "o apoio fino fica no meio do bloco: o pendurado encosta no apoio, não na divisa" | `docs/arquitetura/08-cidades-e-estradas.md:2470-2471`, `docs/arquitetura/14-a-decoracao.md:357` e `:1407`, `docs/arquitetura/18-a-energia.md:91` e `:224-226` | o `python lab/t_docs.py` (só as 2 falhas conhecidas do sparse) |

## O que fica de fora (com a razão)

- **A linha até o chão** (a forma 4 do `pipa_presa`): nenhuma conta a põe no mundo (o grep de `LINHA_DA_PIPA` só acha a constante,
  `BlocosDa4R.java:116`); a "linha até o chão em 45% das pipas" do doc 08 é a do vão, desenhada pelo `FiosRenderer`. Fica como está.
- **O relógio caído no chão pela conta** (o levantamento, 3.2): muda a digital e pede a `RegraDa…`; o plano não o pôs na F1.
- **O `lab/gera_mobiliario.py`** (a família `L-mobiliario`): o relógio das Ruínas não sai dele (linha 8); a família fica solta no fim, sem
  mudança.

## As divergências achadas (a trava de coerência: o código vale, e se anota)

- **Quem escreve o relógio das Ruínas:** o plano (F1, "Toca") diz `lab/gera_mobiliario.py`; o código diz `lab/gera_galpoes.py:131-152`
  (o `relogio()`, desde o M4A1b). Não muda nada para o dono; a família nova `L-galpoes` foi tomada para ele.
- **As linhas do código mudaram desde o plano** (14/11 → 27/11): o `pipasNosPostes` está em `Rua4R.java:938-967`, o registro do
  `pipa_presa` em `BlocosDa4R.java:228` e as formas em `:115-116`, o seletor do `/dd` em `IrNa4R.java:259-260`. O que o plano mediu
  continua certo (o braço é o `poste` deitado, `Estrada.java:653`; a barra de 6 a 10 px; a face de baixo em y 22).

## A situação na 1ª entrega (28/11/2026, antes da revisão independente)

- **Feitas: as 19 linhas.** As provas na vaga leve (28/11/2026, 01:01): o `PresosDa4RTest` (as 4 formas abraçam o apoio, nada solto; na
  amostra, os 90 presos no poste, a pipa 44, a armação 18, o tênis 20 e a sacola 8, e as 10 pipas na árvore, cada um no apoio que o modelo
  supõe), o `MisturaDoClienteTest` (4 testes; os números no doc 14), o `PenduradosPresosTest` (os 32 modelos do relógio na parede), o
  `BlocosDaDecoracaoTest`, o `GiroDosModelosTest`, o `NadaDentroDeNadaTest`, o `Presos3ITest` e o `DigitaisDa2STest` verdes; o
  `:ruinas:compileClientJava` (o `FiosRenderer`) compila. As fotos: o ANTES (00:18 a 00:29) e o DEPOIS (01:02 a 01:16), o mesmo roteiro, o
  mundo novo nas duas, nenhum "Invalid rotation" nem "Failed to load model"; as pranchas `f1-tenis.jpg`, `f1-presos.jpg`, `f1-relogios.jpg`,
  `f1-fios.jpg` e `f1-depois-no-mundo.jpg`, nesta pasta.
- **Achados no caminho (o código vale):** a armação (a forma 1) tinha os dois restos de papel soltos no ar desde a 4R (o `PresosDa4RTest`
  os achou): agora presos nas varetas; o modelo do vidro quebrado da decoração se chama `_estilhacado` (o `_quebrado` no fim do nome é o do
  estado QUEBRADO da parte 3, e o `BlocosDaDecoracaoTest` o barrava).
- **O que não deu (com o porquê):** o escritório, a diretoria e a estação no ANTES: o `/dd decoracao ir escritorio 0 relogio_de_parede`
  procura o foco no piso do cômodo, e o relógio de parede fica no bloco de cima (o `IrNaDecoracao`, fora das famílias da F1); a estação,
  longe da origem. No DEPOIS, o relógio da indústria pelo ponto da rodada d3-4a_k, o de ponto da 3I, os escritórios sem o foco e a estação
  pela origem da m4a1b: a prancha `f1-depois-no-mundo.jpg` só tem o DEPOIS. O tempo de abrir o jogo foi medido nas duas rodadas, mas com as
  frentes J ao lado (sem a máquina sozinha): o mesmo nas duas (52 s até o som e o atlas; o recarregar dos recursos, 16 e 17 s).

## A revisão independente (28/11/2026) e o que mudou

- **A caixa real:** o torto passou a 7,6 px e cabe no envelope do reto; o `caixas_reais.py` (e a réplica do `BlocosDaDecoracaoTest`) não
  soma a caixa contida numa já posta. A tabela saiu igual à do main, byte a byte: nenhuma briga nem desempate novo no passe da B4.
- **O tênis:** a sola desenhada onde a UV lê (o salto mais escuro, duas ranhuras de 1 px, a borda escura; o conjunto um pouco mais escuro). A
  prévia ampliada (a textura 3 × 3, 8×, e o par de 3 ângulos) ficou no scratchpad, fora do ramo, como manda o `gera_4r.py`:
  `previa_tenis_revisao.png`.
- **Os baixos:** o torto para os dois lados; a face do ponto sorteia a hora; a linha da pipa envelhecida; o tênis do vão nas cores do do poste;
  o medidor em todas as chaves e nas 4 facings; o `PresosDa4RTest` sem a folga (a fresta de até ~0,46 px não passa); o ícone próprio do
  `pipa_presa` (o `pipa_presa_item`, sem a linha); os comentários e os números velhos dos docs.
- **As fotos:** o roteiro novo (o /dd mira a altura de verdade da peça, o rumo livre mais perto do pedido, o `/dd decoracao4r perto` acha o
  mostrador da estação, da torre e do escritório), rodado no ANTES com os recursos e o `FiosRenderer` do main (a1cfbcca) postos no ramo só
  durante a rodada, e no DEPOIS com tudo; as pranchas refeitas.
- **O resultado das rodadas (28/11/2026):** o ANTES (03:02 a 03:17, os recursos e o `FiosRenderer` do main) e o DEPOIS (03:24 a 03:40)
  com o mesmo `rota-f1`, nenhum "Invalid rotation" nem "Failed to load model"; as pranchas `f1-tenis.jpg`, `f1-presos.jpg`,
  `f1-relogios.jpg`, `f1-relogios-no-mundo.jpg` e `f1-fios.jpg` refeitas (a `f1-depois-no-mundo.jpg` saiu). O relógio das Ruínas no mundo
  saiu nas torres da rotatória com estrago 1 (a da metrópole das rodadas e a de (2347, 8633)). **Não deu:** o mostrador da estação (as
  duas estações perto das origens não têm o relógio, e o `rota-f1-b` não achou estação a até 6.000 blocos da metrópole nem torre de
  estrago 0 entre as 6 seguintes); o 1º escritório não tem relógio a até 24 blocos (fica fora da prancha). O `rota-f1-b` rodou só no
  DEPOIS (achou a outra face da mesma torre) e não entra nas pranchas.

