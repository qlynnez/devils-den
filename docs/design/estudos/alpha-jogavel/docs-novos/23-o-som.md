---
title: O som da Alpha — o material de cada bloco (a frente S0; o eco e o vento, a S1 e a S2, depois)
atualizado: 20/11/2026
cobre: o som de cada material (a S0, os pacotes 1 e 2, 20/11/2026): o núcleo (som/Material, som/SonsDosMateriais: o SoundType, o abrir e o fechar de cada material, as tags devilsden_nucleo:som/*, o material de um estado; som/SomDoEstado), a decoração (o MateriaisDaMobilia gerado), as Ruínas e o Carros (o .sound(...) pelo material, o SomDoEstado no tapume, na escada prolongável, na tabela de basquete, no pilarete, no fardo, na tampa de bueiro e no calço de roda), as tags som/* e a do passo das camadas finas; lab/materiais_da_decoracao.py (a estimativa, a tabela lab/materiais_da_decoracao.tsv, o --grava e o --conferir) e lab/som_dos_materiais.py (o som de cada material medido nos arquivos do jogo), com os testes
---

# O som da Alpha (a frente S0, 20/11/2026)

O pedido do dono está em [[../design/03-alpha-jogavel]]: "Atualmente, essa questão do som é muito repetitiva: blocos metálicos fazem, ou
blocos de decoração do modpack de decoração vão fazer, barulhos metálicos. Blocos e decorações de madeira vão fazer barulho de madeira"
(`:87-89`). A S0 dá a cada bloco o som do material dele, em 2 pacotes: o 1 fez a estimativa no lab e a lista das dúvidas; o 2 gravou
os registros em Java (o núcleo, a decoração, as Ruínas e o Carros), as tags e a medida. A lista executável é a `docs/design/estudos/alpha-jogavel/lista-s0.md`; o pedido, `pedidos/S0.md`; o plano, a 2.3 do
`plano.md`. Tudo além das palavras do dono é **PROPOSTA do agente**. O eco (a S1) e o vento (a S2) entram nesta página quando chegarem.

## O som de cada material (a S0)

### Os materiais

O enum `som/Material` do núcleo tem 16 materiais (a tabela da pesquisa do som, §7.5, e o `METAL_AGUDO`, o METAL de antes). O som de cada
um sai do `SonsDosMateriais` (o pacote 2): o `tipo(Material)` dá o SoundType, o `abrir` e o `fechar` dão o som de abrir e de fechar o
que guarda. **O metal soa o metal gravado do jogo** (o METAL do jogo é a pedra no tom 1,5: o `block.metal.step` são os arquivos de
`step/stone`) e **a madeira soa madeira**. Os 10 do jogo vêm primeiro; os 5 nossos são eventos do jogo em outro tom e volume (o construtor
público do `SoundType`), sem arquivo de som novo, em campos `static final` do `SonsDosMateriais` (a JVM os cria na 1ª chamada, ainda no
início dos mods).

| material | o SoundType | o volume e o tom | o passo, o quebrar, o pôr, o bater, o cair | o abrir e o fechar |
|---|---|---|---|---|
| `ACO_PESADO` | NETHERITE_BLOCK | 1 e 1 | os do bloco de netherite | a porta de ferro |
| `CHAPA` | COPPER | 1 e 1 | os do cobre | o alçapão de ferro |
| `GRADE` | CHAIN | 1 e 1 | os da corrente | a cota de malha e o pôr da corrente |
| `METAL_MIUDO` | LANTERN | 1 e 1 | os da lanterna | a armadura de ferro e o pôr da lanterna |
| `MADEIRA` | WOOD | 1 e 1 | os da madeira | o alçapão de madeira |
| `MADEIRA_LEVE` | BAMBOO_WOOD | 1 e 1 | os da madeira de bambu | o alçapão de bambu |
| `MADEIRA_VELHA` | NETHER_WOOD | 1 e 1 | os da madeira do Nether | o baú (o rangido) |
| `TECIDO` | WOOL | 1 e 1 | os da lã | a armadura de couro e a bolsa que recebe |
| `CERAMICA` | DECORATED_POT | 1 e 1 | os do vaso decorado | o bater e o pôr do vaso |
| `VIDRO` | o nosso | 0,4 e 1 | o passo e o quebrar estilham o vidro (`GLASS_BREAK`); o pôr, o bater e o cair, os do vidro | o bater e o pôr do vidro |
| `PLASTICO` | o nosso | 0,9 e 1,1 | os do andaime de bambu (`SCAFFOLDING_*`) | o bater e o pôr do andaime |
| `PAPEL` | o nosso | 1 e 1 | o folhear (`BOOK_PAGE_TURN`) no passo e no quebrar; o livro posto (`BOOK_PUT`) no pôr e no cair; o risco da cartografia no bater | o tirar e o pôr o livro da estante entalhada |
| `BORRACHA` | o nosso | 1 e 0,85 | os do tijolo de barro (`MUD_BRICKS_*`) | o bater e o pôr do tijolo de barro |
| `ENTULHO` | STONE | 1 e 1 | os da pedra (o "fica" das Ruínas segue no som de antes: o lastro GRAVEL, o furo da malha SAND) | o bater e o pôr da pedra |
| `SACO` | o nosso | 1 e 1,1 | o passo, o bater e o cair da lã; o quebrar é a bolsa que esvazia, o pôr a bolsa que recebe | a bolsa: o tirar e o pôr |
| `METAL_AGUDO` | METAL (o de antes) | 1 e 1,5 | a pedra no tom 1,5 | o barril (o de antes) |

- **Os nossos, contra o ponto de partida da pesquisa (§7.5), pela medida** (a seção "O som medido"):
  - o PLÁSTICO saiu do BAMBOO_WOOD no tom 1,2 (os mesmos arquivos da madeira leve, só mais agudos) para o andaime de bambu no tom 1,1: o
    passo dele dura 0,47 s contra os 0,90 s da madeira de bambu (o plástico ressoa menos que a madeira);
  - a BORRACHA saiu do PACKED_MUD para o tijolo de barro no tom 0,85: o passo do barro compactado mede -58 dBA (o arquivo tem o volume 0,3
    e só graves), ~12 dB abaixo do passo da pedra, e sumiria no jogo;
  - o VIDRO do jogo pisa a pedra (o `block.glass.step` são os arquivos de `step/stone`): o nosso estala no passo, baixinho (o volume 0,4 põe
    o passo no nível do da madeira), para os cacos e as garrafas quebradas soarem vidro. A vidraça das Ruínas segue no GLASS do jogo;
  - o SACO tem o tom 1,1: o passo não é o mesmo do tecido.
- **A cerâmica** é o DECORATED_POT, o vaso inteiro. O rachado (o `DECORATED_POT_CRACKED`, que só troca o quebrar pelo estilhaçar) não
  entrou: o material é um por bloco (a linha "não feito").
- **O `METAL_AGUDO`** não é o material de nenhum bloco: fica só na regra de antes (`MateriaisDaMobilia.deHoje`, para o móvel novo fora da
  tabela).
- **As tags `devilsden_nucleo:som/<material>`** (o `SonsDosMateriais.tag`): todo bloco nosso está na do material dele; o que muda de
  material com a variante ou o estado está na de cada material que pode ter. O Sound Physics da S1 as lê (o SoundType nosso não tem nome
  lá: cai na refletividade padrão sem a linha por tag).
- **O material de um bloco no mundo** (`SonsDosMateriais.material(BlockState)`): a tag do material, desempatada pelo SoundType do estado;
  fora das tags (um bloco do jogo), o material cujo SoundType é o do estado; null quando nada bate.

### A estimativa (o `lab/materiais_da_decoracao.py`)

- **O que lê:** os JSON que o `lab/gera_decoracao.py` escreveu (os `blockstates` e os `models/block` da decoração). Para cada móvel e cada
  variante desenhada, os modelos do estado `inteiro` virado ao norte; as duas partes dos de dois blocos; a lista inteira dos que sorteiam o
  arranjo ou a cor. A variante que o móvel não tem repete os modelos da 0 e não conta. A ordem e os nomes são os do enum `Mobilia` e do
  `pt_br.json`.
- **As três medidas, por textura:**
  - o volume das caixas, em px³ (a espessura mínima 0,25), repartido entre as faces pela área: o método do levantamento do som, §2.3;
  - o que se vê de cima (o que se pisa): a grade de 0,5 px vista do alto, a face de cima mais alta de cada célula;
  - o que se vê dos lados (o que se bate): as quatro vistas de lado, a face mais perto de cada célula.
- **A nota:** 0,4 do volume, 0,3 de cima e 0,3 dos lados. Ganha a classe de material de maior nota.
- **A conta tem certeza** quando a nota do 1º passa de 0,5 e ele ganha do 2º por 0,15 ou mais. Sem certeza, o móvel precisa do ajuste do
  agente ou da dúvida do dono: o script sai com 1 e o teste reprova.
- **O material de cada textura**, nesta ordem:
  1. a tabela `TEXTURA_FIXA` (o nome que engana: a "cortina" de solda é PVC; a "camisa" é de alumínio);
  2. as palavras do nome (`PALAVRAS_DO_NOME`, pelos pedaços separados por "_");
  3. a função que a pinta, lida sem pintar nada (o `metal()`, o `plastico()`, o `madeira()`, o `tecido()` e o `concreto()` do
     `lab/gera_texturas_decoracao.py`, e as fábricas das famílias `lab/decoracao3_*.py`, pelo `__qualname__`);
  4. as palavras da docstring dessa função.

  As 680 texturas têm classe. Nenhuma fica indefinida, e o teste confere as que os modelos usam.
- **A classe vira o material:** o metal é a `CHAPA`, salvo as listas do móvel:
  - `ACO_PESADO`: o maciço e o fundido (o cofre, o fogão industrial, as máquinas);
  - `GRADE`: a cela;
  - `METAL_MIUDO`: o fino e o pequeno (o castiçal, o suporte de soro).

  A madeira é `MADEIRA`, salvo a `MADEIRA_VELHA` da igreja; a madeira leve é a do caixote, do vime, da cortiça e do compensado.
- **Os ajustes do agente** (a tabela `AJUSTES`, cada um com o porquê), onde a conta erra por um motivo conhecido:
  - o gerador pintou a carcaça da geladeira, do fogão, do freezer e da máquina de lavar com o `plastico_branco`: são chapa;
  - o volume não é o que se pisa: a mesa de escritório dá metal pelas pernas, e o tampo é de madeira;
  - o que está em cima muda com a variante, e o móvel é a estrutura (a gôndola, o porta-pallet);
  - o nome manda: o balcão de vidro, o box, o espelho.

  O ajuste vale para o móvel inteiro ou só para algumas variantes.
- **As dúvidas do dono** (a tabela `DUVIDAS`, a Q39 do plano): só o que a conta e o agente não decidem; cada uma com o padrão, que já vale
  na tabela. Hoje são 5: as camas, as mesas, o couro, a TV de tubo e a cerâmica das telhas e do azulejo (o texto está na `lista-s0.md`, a
  seção 4).
- **As Ruínas e o Carro:** os blocos registrados nos `Blocos*.java` das Ruínas e no `BlocosCarros`. O som de hoje sai do `.sound(...)` da
  expressão, do auxiliar que ela chama ou do `Classe.metodo` de outra classe, como o `Camadas.propriedades` e o `Trilho.propriedades`; sem
  nenhum, STONE, o padrão do jogo.
  - O material vem do som de hoje (`SOM_PARA_MATERIAL`; o METAL vira a chapa), salvo a tabela `FORA`: o pneu e o toco de cabo, borracha;
    o `plastico()` que soava madeira, plástico; o cartaz, papel; o trilho e a viga, aço pesado.
  - A origem de cada linha:
    - "fica": o som de hoje já é o do material (o pacote 2 não troca o `.sound(...)`, só põe na tag);
    - "muda": o pacote 2 troca o som;
    - "estado": o material muda com uma propriedade do estado.
- **As camadas finas:** o modelo de até 2 px de altura (`--camadas`), as candidatas à tag do passo.

    python lab/materiais_da_decoracao.py              # escreve o .tsv e mostra o resumo (sai com 1 se houver conta incerta sem decisão)
    python lab/materiais_da_decoracao.py --relatorio  # o detalhe de cada variante: as três medidas por classe e as texturas
    python lab/materiais_da_decoracao.py --duvidas    # as dúvidas para o dono, com os blocos
    python lab/materiais_da_decoracao.py --camadas    # as camadas finas
    python lab/materiais_da_decoracao.py --java       # o bloco static do MateriaisDaMobilia
    python lab/materiais_da_decoracao.py --grava      # grava o bloco no MateriaisDaMobilia.java, as tags som/* e a tag do passo
    python lab/materiais_da_decoracao.py --conferir   # o .tsv, o MateriaisDaMobilia.java, o Java das Ruínas e do Carro e as tags em dia
    python -m pytest lab/test_materiais_da_decoracao.py -q -p no:cacheprovider
    python lab/som_dos_materiais.py                   # o som de cada material medido (--abrir: o abrir e o fechar; --md: em Markdown)
    python -m pytest lab/test_som_dos_materiais.py -q -p no:cacheprovider

### A tabela (`lab/materiais_da_decoracao.tsv`, 20/11/2026)

- **As colunas:** o mod, o bloco, o campo Java, a variante (o número; nas Ruínas, `propriedade=valor`), o material, a origem (conta,
  agente, duvida; fica, muda, estado), o som de antes da S0 (`som_antes`; o pacote 1 o chamava `som_hoje`), o nome, a altura do modelo em
  px, a conta (as duas maiores notas), a dúvida e o porquê.
- **A decoração:** 282 móveis e 1.184 variantes; 39 móveis mudam de material com a variante.
  - A origem das variantes: 852 pela conta, 287 pelo ajuste, 45 pela dúvida.
  - Os móveis por material (a variante 0): a chapa 79, o plástico 48, a madeira 36, o tecido 26, o papel 20, o entulho 14, o aço pesado
    13, o metal miúdo 11, o vidro 8, o saco 7, a borracha 5, a madeira leve 4, a madeira velha 4, a cerâmica 4, a grade 3.
  - **137 dos 282 saem da família do som de antes** (o METAL que não é metal, a WOOD que não é madeira). O levantamento, §2.3, estimara 154,
    sem os ajustes: a geladeira, o fogão e as outras carcaças de chapa pintadas de plástico contavam como erro.
- **As Ruínas e o Carro:** 251 e 22 blocos. Fica o som de 116 (o Java segue no SoundType do jogo, que já é o do material), muda o de 150
  (o Java declara o material) e 7 têm o material no estado (o `SomDoEstado`). O som de antes dos que mudaram fica na tabela `ANTES` do
  script (sem a linha, o METAL), porque o Java não o tem mais.

### Os registros (o pacote 2)

- **O núcleo** (a família N-som): o `SonsDosMateriais` cheio (o `tipo`, o `abrir`, o `fechar`, a `tag`, o `material(BlockState)` e os 5
  SoundTypes nossos em `static final`); o `SomDoEstado` (um material por valor de uma propriedade inteira do estado, de 0 ao máximo; recusa a
  lista que não cobre os valores); o javadoc do `Material` com os exemplos da tabela (os capacetes e os engradados são plástico; o armário
  de aço é chapa).
- **A decoração** (a família D-ma): o `--grava` escreveu o `DO_MOVEL` dos 282 móveis e o `DAS_VARIANTES` dos 39 que mudam de material com
  a variante no `MateriaisDaMobilia`; o registro (o da variante 0) e o `BlocoMovel.getSoundType` (o de cada estado) já liam dele (a R-A2).
  O `MateriaisDaMobiliaTest` virou o teste da tabela (toda variante com o material do `.tsv`, nenhuma no `METAL_AGUDO`, a variante de fora
  no material do móvel). A ferramenta, a dureza e a cor do mapa seguem no `Mobilia.madeira()`.
- **As Ruínas** (a família Ru-s, só os auxiliares de som): o auxiliar de metal de cada `Blocos*.java` virou a chapa
  (`.sound(SonsDosMateriais.tipo(Material.CHAPA))`); o bloco de outro material sobrescreve no registro (o aço pesado do trilho, da viga e
  do tombador; a grade; o metal miúdo; o vidro da porta giratória; o plástico do giroflex e do orelhão; a cerâmica do isolador); o
  `plastico()` da indústria soa plástico; a telha e o azulejo, cerâmica (o padrão da Q39.5); os pneus e a correia, borracha; o miúdo dos
  militares leva o som (o rádio é chapa). O `Trilho.propriedades()` soa o aço pesado. A `PecaDaRua3` ganhou o `comSom(SomDoEstado)` e o
  `getSoundType(BlockState)`; o `use` das Ruínas segue fora (o pacote `guardam`, a L3).
- **O Carros** (a família C-r, só o som): o veículo e a parte são um bloco só, de chapa (COPPER); o `metal()` dos miúdos é a chapa, e o
  desencarcerador sobrescreve com o aço pesado e a peça de bicicleta com o metal miúdo; as malas rígidas, o luminoso de táxi e a caixa de
  isopor, plástico; as cédulas, papel; a mala de pano, a bolsa, o malote e o estojo seguem no tecido; o calço de roda tem o material pela
  cor (a madeira, o plástico, a borracha, o plástico).
- **O material no estado (os 7):** o tapume (o compensado, o zinco, o compensado pintado), a escada prolongável (o alumínio, a madeira), a
  tabela de basquete (o compensado, o acrílico, a chapa), o pilarete (o aço nas formas 0 a 4, o frade de concreto nas 5 a 9), o fardo de
  reciclável (o papelão, o PET, a lata, o filme, a sucata), a tampa de bueiro (o ferro fundido, a grelha, o concreto) e o calço de roda.
- **As tags** (o `--grava`): `data/devilsden_nucleo/tags/blocks/som/<material>.json` na decoração (15), nas Ruínas (14) e no Carros (8);
  cada mod escreve as dele, e o jogo junta as do mesmo nome.
- **A tag do passo das camadas finas** (`minecraft:combination_step_sound_blocks`, a camada soa junto com o piso, abafado): as 22 camadas
  da decoração (o modelo de até 2 px: a papelada, os jornais, os cacos de vidro e de louça, as garrafas quebradas, o lixo, o tapete, o
  colchão no chão, as roupas, os remédios, as cédulas, a faixa-guia, o forro caído...) e 4 das Ruínas (a manta de PEAD do aterro, o lixo
  do acampamento, a rede de camuflagem e os miúdos do pátio). A tinta no chão (a pintura, a vaga, a faixa) fica de fora: é o próprio piso.
  Sem a tag, o passo na camada soava só o piso de baixo (`Player.java:1586-1603`).

### O som medido (o `lab/som_dos_materiais.py`, 20/11/2026)

A medida da FONTE: o script lê o `SonsDosMateriais.java`, o `SoundType.java` e o `SoundEvents.java` do jogo (o código do Loom) e o
`sounds.json` e os `.ogg` do 1.20.1 (o cache de assets do Loom), decodifica cada arquivo pelo ffmpeg e mede, com o tom e o volume do
SoundType e o fator do jogo (o passo 0,15 do volume; o quebrar (v + 1) / 2), a mediana do centroide (Hz) e do nível (o RMS da janela de
50 ms mais forte, ponderado pela curva A, em dBA). Nada é copiado: os arquivos do jogo só se leem para a medida.

| material | o passo: o centroide e o nível | o quebrar |
|---|---|---|
| `ACO_PESADO` | 2.296 Hz, -34,7 dBA | 1.581 Hz, -23,2 dBA |
| `CHAPA` | 2.957 Hz, -42,4 dBA | 1.631 Hz, -26,8 dBA |
| `GRADE` | 4.687 Hz, -37,8 dBA | 4.280 Hz, -21,7 dBA |
| `METAL_MIUDO` | 3.379 Hz, -33,1 dBA | 2.703 Hz, -16,7 dBA |
| `MADEIRA` | 2.005 Hz, -42,2 dBA | 892 Hz, -31,4 dBA |
| `MADEIRA_LEVE` | 2.063 Hz, -42,3 dBA | 1.539 Hz, -30,5 dBA |
| `MADEIRA_VELHA` | 2.480 Hz, -35,8 dBA | 2.296 Hz, -23,7 dBA |
| `TECIDO` | 2.870 Hz, -44,3 dBA | 2.296 Hz, -28,4 dBA |
| `CERAMICA` | 2.874 Hz, -37,1 dBA | 2.160 Hz, -23,7 dBA |
| `VIDRO` | 5.187 Hz, -40,0 dBA | 4.150 Hz, -18,8 dBA |
| `PLASTICO` | 2.405 Hz, -40,3 dBA | 3.923 Hz, -20,7 dBA |
| `PAPEL` | 2.731 Hz, -42,7 dBA | 2.185 Hz, -26,5 dBA |
| `BORRACHA` | 2.771 Hz, -36,7 dBA | 1.217 Hz, -25,0 dBA |
| `ENTULHO` | 2.347 Hz, -45,8 dBA | 1.389 Hz, -28,4 dBA |
| `SACO` | 3.157 Hz, -44,1 dBA | 2.187 Hz, -26,4 dBA |
| `METAL_AGUDO` (o de antes) | 3.521 Hz, -45,1 dBA | 2.083 Hz, -26,5 dBA |

- Os 20 passos do jogo de referência (os chãos de todo dia) vão de -58,2 a -31,6 dBA: os 15 materiais caem dentro, e nenhum par de
  materiais tem o mesmo passo (os mesmos arquivos no mesmo tom). O teste `lab/test_som_dos_materiais.py` confere as duas coisas.
- O abrir e o fechar (no volume 0,5 e no tom 0,95 da L1 e da L2) vão de -40 dBA (o livro na estante, a bolsa) a -17 dBA (o baú da madeira
  velha); o barril de antes media -19 dBA. O pano e o papel abrem baixinho, como na vida (`python lab/som_dos_materiais.py --abrir`).
- **É a medida da fonte, não a do jogo:** a rodada de som (os passos gravados pelo `andar` da E1, o WAV) e o ouvido do dono decidem.

### A rodada no jogo (o roteiro `alpha-s0`, 20/11/2026)

O jogo rodando, num mundo novo (`teste_alpha_s0`, a semente 20261003; das 11:04 às 11:06), com o código do ramo `alpha-s0p2`: o bloco de
prova no ar (o `setblock`) e o `execute if block ... run say`, que só fala se o bloco está na tag.
- As 40 falas "S0 tag" esperadas saíram: as 37 amostras das 15 tags `devilsden_nucleo:som/*` (os três mods: a decoração, as Ruínas e o
  Carros) e as 3 camadas da tag do passo (a papelada, os cacos de vidro, a manta de PEAD).
- Nenhuma fala "S0 ERRO": o asfalto e o sofá ficam fora da tag do passo.
- Nenhum "Couldn't load tag" no log; nenhum erro nem exceção (os 4 avisos são do jogo e do ambiente de teste: o som do chifre de cabra,
  o sampler do shader, o caminho de recursos do dev).
- O jogo abriu e fechou com o `exit=0`: o `SomDoEstado` e o `comSom` passaram no início dos mods.
- **O que a rodada não prova:** o som em si (ninguém ouviu nada; o WAV da E1 e o ouvido do dono).

### Os contratos

- **A L1 e a L2** chamam o `abrir` e o `fechar` (a L1 pelo material da variante do móvel; a L2 com a `CHAPA` do veículo). A estante de
  livros é madeira (o alçapão de madeira); o som do livro (o `CHISELED_BOOKSHELF_*`) é o do `PAPEL`: a L1 pode chamar o `abrir(PAPEL)`
  na estante, se quiser o livro (uma linha dela).
- **A L3** toca no vasculhar o bater do SoundType do bloco (o `RuinasQueGuardam.tocarSom`, provisório até a S0): com a S0, já é o do
  material. Para o abrir do material, o `SonsDosMateriais.abrir(SonsDosMateriais.material(estado))`.
- **A V4** (a escuta) acha o material pelo SoundType com `==`: o `tipo` devolve sempre o mesmo objeto por material. O GLASS do jogo (a
  vidraça das Ruínas) não é o tipo de nenhum material: a escuta o lê como OUTRO, como antes da S0.
- **A V6** (os passos da criatura) soma o passo do material do chão: o SoundType do estado já é o do material.
- **A S1** cita as tags `#devilsden_nucleo:som/*` no Sound Physics (a refletividade e a oclusão dos materiais nossos).

### Onde quebra, e como se percebe

- **Um móvel ou uma textura nova:** o gerador da decoração mudou, e a tabela não.
  - O teste do `.tsv` reprova, e o `--conferir` também.
  - A textura sem classe reprova o teste "toda textura tem classe": entra na `TEXTURA_FIXA`, nas palavras ou no `PINTOR`.
  - A conta incerta do móvel novo faz o script sair com 1: o ajuste ou a dúvida.
- **O nome engana:** a cortina de solda é PVC, e não pano; a camisa de alumínio é metal; o saco de cimento é papel. A `TEXTURA_FIXA`
  corrige a textura, e o `AJUSTES` corrige o móvel.
- **O volume não é o que se pisa:** a nota de cima e a dos lados equilibram, e o que ainda erra vai para o ajuste.
- **O bloco das Ruínas novo:** entra pelo som que o Java declara. Só a tabela `FORA` diz que ele é outro material.
- **O Java e a tabela divergem** (alguém trocou o `.sound(...)` de um bloco, ou o material de uma linha): o `--conferir` e o teste do lab
  dizem o bloco, o que o Java declara e o que a tabela diz. O bloco das Ruínas que passa a declarar o material ganha a linha na `ANTES` se o
  som de antes não era o METAL.
- **Uma tag fora de dia:** o móvel ou o bloco novo, ou o material trocado; o `--grava` reescreve (e apaga a tag de material que o mod não
  tem mais), e o `--conferir` reprova até lá.
- **O METAL de antes de volta:** o teste do lab procura o `SoundType.METAL` no Java da decoração, das Ruínas e do Carros.

### Não feito

- **Nada foi ouvido no jogo:** a rodada de som (os passos em cada material pelo `andar` da E1, o centroide e o nível no WAV) e o ouvido
  do dono são do integrador (o WAV da E1, o pacote 2, em obra). O tom e o volume dos 5 nossos e a troca do plástico, da borracha e do vidro
  são PROPOSTA a ouvir; cada um muda numa linha do `SonsDosMateriais`.
- **A gravação orgânica** dos materiais novos (o rangido, a geladeira, o zíper, o plástico amassado do saco) fica para a Alpha 1.2, a
  frente futura do som: o som orgânico não sai do código, e a licença pede a gravação.
- **A cerâmica rachada** (o `DECORATED_POT_CRACKED`, o estilhaçar no quebrar): o material é um por bloco, e os cacos de louça soam a louça
  inteira. Entra com um material novo no fim do enum, se o dono pedir.
- **Os blocos do Terra** (o chão, as tábuas mortas, o vulcão) ficaram fora das tags: já soam o material deles (a areia, a madeira, o
  basalto) e nenhum soa o METAL de antes.
- **As legendas** (as subtitles do jogo) dos sons nossos são as do evento do jogo que tocam (o "folhear" no passo do papel, a bolsa no
  saco).
- **A mesma tag em mais de um material:** o bloco que muda de material com o estado está em mais de uma tag `som/*`; o Sound Physics da
  S1 escolhe uma (a refletividade de um dos materiais dele).
