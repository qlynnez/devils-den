---
title: O som da Alpha — o material de cada bloco (a S0), o vento que não se repete (a S2), os sons da criatura (a V6) e o eco (a S1)
atualizado: 05/12/2026
cobre: o som de cada material (a S0, os pacotes 1 e 2, 20/11/2026): o núcleo (som/Material, som/SonsDosMateriais: o SoundType, o abrir e o fechar de cada material, as tags devilsden_nucleo:som/*, o material de um estado; som/SomDoEstado), a decoração (o MateriaisDaMobilia gerado), as Ruínas e o Carros (o .sound(...) pelo material, o SomDoEstado no tapume, na escada prolongável, na tabela de basquete, no pilarete, no fardo, na tampa de bueiro e no calço de roda), as tags som/* e a do passo das camadas finas; lab/materiais_da_decoracao.py (a estimativa, a tabela lab/materiais_da_decoracao.tsv, o --grava e o --conferir) e lab/som_dos_materiais.py (o som de cada material medido nos arquivos do jogo), com os testes; e o vento que não se repete (a S2, o pacote 1, 20/11/2026): o gerador lab/gera_sons.py com lab/vento/, as 4 camadas em sounds/vento/ da Atmosfera, o manifesto.json, os 88 eventos e a prova dos 10 min; e os SONS DA CRIATURA (a V6, 20/11/2026: o cliente de quem ouve decide a camada pela distância, o volume pela curva, a silenciosa muda a 8 blocos, o tom e o pedaço pelo genoma, os passos com o material do chão; o lab/sons_da_criatura.py e a lista lab/criaturas/sons_da_criatura.json; os 159 .ogg das tomadas do ElevenLabs; o portão da licença da Q15; o prompt de mais tomadas; a costura com o abrigo e o diretor; a medida no WAV do jogo); e o ECO (a S1, 20/11/2026: o Sound Physics Remastered 1.5.1 pela chave -Pdevilsden.som do jogo de teste, o preset do pack com as 15 linhas por tag, o que o mod pula, o ensaio, o RT60 com e sem o mod nos 7 lugares, os 3 presets e o kit de escuta, o custo no FPS, o Presence Footsteps, os contratos e como rodar)
---

# O som da Alpha (a frente S0, 20/11/2026)

O pedido do dono está em [[../design/03-alpha-jogavel]]: "Atualmente, essa questão do som é muito repetitiva: blocos metálicos fazem, ou
blocos de decoração do modpack de decoração vão fazer, barulhos metálicos. Blocos e decorações de madeira vão fazer barulho de madeira"
(`:87-89`). A S0 dá a cada bloco o som do material dele, em 2 pacotes: o 1 fez a estimativa no lab e a lista das dúvidas; o 2 gravou
os registros em Java (o núcleo, a decoração, as Ruínas e o Carros), as tags e a medida. A lista executável é a `docs/design/estudos/alpha-jogavel/lista-s0.md`; o pedido, `pedidos/S0.md`; o plano, a 2.3 do
`plano.md`. Tudo além das palavras do dono é **PROPOSTA do agente**. O vento (a S2), os sons da criatura (a V6) e o eco (a S1) têm a seção deles nesta página.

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
  Sem a tag, o passo na camada soava só o piso de baixo (`Player.java` l. 1586-1603).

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
- **A V5** (os sinais do mundo, o `SinaisDaNoite.toque`) também acha o vidro pelo SoundType com `==`: o `GLASS` do jogo e o `SonsDosMateriais.tipo(Material.VIDRO)` da S0 (os cacos, as garrafas, o balcão de vidro) soam como os cacos. As portas, os alçapões e os portões das tags do jogo (`#minecraft:doors`, `#minecraft:trapdoors`, `#minecraft:fence_gates`) rangem pelo bloco, antes do material; a porta giratória da 4R não está em nenhuma dessas três (é uma `PecaDaRua3` com o VIDRO da S0; está na `#devilsden_nucleo:som/vidro`, como todo bloco nosso no material dele) e soa os cacos, como o resto do vidro. A prova é o GameTest `oVidroDaS0SoaComoOsCacos` (a V5-AA-12; o integrador escreveu esta linha em 21/11/2026 e a precisou na 4ª onda, depois da 3ª reverificação).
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


## O vento que não se repete (a S2, o pacote 1)

O pedido do dono, de 19/11/2026 ([[../design/03-alpha-jogavel]], `:84-89`): o eco e a reverberação nos lugares fechados, "o barulho do
vento não ser repetitivo" e o som de cada material. Cada frente escreve a sua seção nesta página: a S0 (o som de cada material), a S1 (o
eco) e a S2 (o vento). Tudo além das palavras do dono é **PROPOSTA do agente**.

## 1. O vento que não se repete (a S2)

### 1.1 Por que repetia (FATO)

O vento de hoje é UM arquivo de 12 s (`vento.ogg`) no laço do bioma (`BiomasAtmosfera.java` de antes da S2, l. 27-28): o jogo o sorteia uma vez e o repete
sem fim, ~300 vezes por hora, no volume cheio também dentro de casa (o levantamento do som, §1.4). Medido na prova da seção 1.4: tocado em
laço por 10 min, ele dá a autocorrelação **1,00 em 12 s** (e em 24, 36, 48 s...).

### 1.2 O gerador (o pacote 1, 20/11/2026)

`python lab/gera_sons.py vento` (a síntese em `lab/vento/sintese.py`) escreve em `sounds/vento/` as 4 camadas, o `manifesto.json` e as
linhas delas no `sounds.json`; `python lab/gera_sons.py hoje` refaz os 6 sons de hoje, **iguais byte a byte** (o teste confere o SHA-1);
sem nada, os dois. Tudo é ruído (a lição `o-som-organico-nao-sai-do-codigo`): nada com voz, nenhum rangido, nenhuma gota d'água.

| camada | os arquivos | quantos | a duração | o arquivo | o evento (`devilsden_atmosfera:`) | a loudness |
|---|---|---|---|---|---|---|
| a cama (fora) | `cama_01..24.ogg` | 24 | 20,45 a 39,35 s: um número PRIMO de tiques (409 a 787), todos diferentes; 720 s ao todo | estéreo, 22.050 Hz, Vorbis q3, `stream` | `ambient.vento.cama.NN` | −19 LUFS |
| a gêmea de dentro | `dentro_01..24.ogg` | uma por segmento | a do segmento, amostra por amostra | estéreo, 8.000 Hz, q3, `stream` | `ambient.vento.dentro.NN` | −25 LUFS |
| o assobio | `assobio_31.ogg`, `_37`, `_43` | 3 | 31, 37 e 43 s exatos | mono, 16.000 Hz, q4, estático (sem `stream`) | `ambient.vento.assobio.31` (`.37`, `.43`) | −25 LUFS |
| as rajadas | `rajada_01..36.ogg` | 36 | 1,45 a 5,0 s, em tiques inteiros | mono, 22.050 Hz, q4, estático, `attenuation_distance` 48 | `vento.rajada.NN` e a família `vento.rajada` (a legenda "Rajada de vento") | −18 LUFS |

- **A cama:** o grave largo (o ruído marrom de ~40 a ~900 Hz), o meio que acende na lufada e, pelo timbre, o oco (um morro de 150 a 380 Hz:
  o vento numa abertura), o pó (600 a 3.000 Hz) ou a areia (o chiado de 2 a 8 kHz com o grão). As lufadas são curvas aleatórias suaves de 3
  tempos (9 a 18 s, 2,5 a 5 s e o tremor de 0,35 a 0,8 s), mais a deriva lenta de um lado para o outro. 4 timbres (largo, oco, poeira,
  areia: 6 de cada) × 3 forças (calmo 9, médio 10, agitado 5: a profundidade da lufada).
- **As pontas suaves:** 4 s de seno na entrada e de cosseno na saída. O motor começa o próximo segmento 80 tiques antes do fim do atual, e
  seno² + cosseno² = 1: a potência fica igual no cruzamento, sem buraco nem calombo.
- **A gêmea de dentro:** as MESMAS lufadas do seu segmento (a curva sai da semente da cama: o motor toca as duas no mesmo tique, e a lufada
  de fora chega abafada dentro ao mesmo tempo), o ruído fino PRÓPRIO (na porta, somada à cama, a onda não faz filtro de pente) e o
  passa-baixa de 4ª ordem de 500 a 800 Hz; o tremor rápido vem alisado (a parede), e os dois canais mais parecidos (o som difuso).
- **O assobio:** 6 a 8 faixas estreitas de 480 a 1.500 Hz que acendem e apagam devagar. O ruído e as curvas saem da FFT, **circulares**:
  o fim emenda no começo amostra por amostra, sem costura. 31, 37 e 43 são primos entre si: os três só voltariam juntos ao mesmo ponto
  depois de 49.321 s (13,7 h), e com o tom mexido pelo motor, nunca.
- **As rajadas:** o sopro (o ruído com o centro subindo junto com a força, pela STFT), o grave e, na com areia, o chiado dos grãos; 4 tipos
  (simples 14, dupla 7, longa 5, com areia 10).
- **A loudness** (ITU-R BS.1770-4, a nossa conta conferida com o ebur128 do ffmpeg: o vento de hoje −25,0, as rajadas de hoje −18,7, −19,8
  e −17,6) igualada por família, medida no corpo (sem as pontas) **do OGG decodificado**, ±0,15 LU. **A cama leva 6 dB de folga:** no
  volume 0,5 do motor ela soa como o vento de hoje, e o motor ainda sobe até 1,0 (+6 dB) no alto dos prédios e na tempestade.
- **O pico e o Vorbis (medido em 20/11/2026):** o ruído codificado sobe a loudness ~0,2 a 0,7 LU e o pico até +2,8 dB (a cama q3): com o teto
  de −1 dBFS antes do Vorbis, 3 segmentos decodificavam acima de 0 dBFS (cama_08 a +1,8), e o jogo corta acima de 0. Agora o gerador
  decodifica cada OGG e corrige ESSE arquivo (o ganho e o teto) até o decodificado ficar no alvo e com o pico ≤ −0,5 dBFS; o teto é um
  ganho suave (o menor da vizinhança de ±5 ms, alisado), não a onda dobrada (o tanh fazia o Vorbis tocar sino). O manifesto guarda o teto,
  o ajuste e o pico decodificado de cada um (só 4 dos 87 precisaram de teto abaixo de −1 dBFS: −1,45 a −3,14).
- **A taxa de cada arquivo** é a menor que guarda o que a camada tem (a síntese é a 44,1 kHz; a reamostragem é pela FFT, circular). Medido
  em 20/11/2026: a cama a 44,1 kHz q4 dava ~9 MB sozinha; a gêmea a 8.000 Hz estéreo saiu menor que a mono a 11.025 Hz.
- **Uma semente por arquivo** (`long`): a cama 9301 a 9324, a gêmea 9401 a 9424, o assobio 9531, 9537 e 9543, as rajadas 9601 a 9636; o
  plano (as durações, os timbres, as forças, os cortes) 9300. Rodar de novo dá os mesmos arquivos.

O tamanho medido: **8,04 MB** (o pedido: < 10 MB): a cama 4,72 MB (720 s), as gêmeas 2,64 MB, o assobio 0,16 MB e as rajadas 0,53 MB
(103 s). O jar da Atmosfera cresce isso. A cama q2 tiraria ~0,7 MB, se apertar.

### 1.3 A costura com o motor (o pacote 2)

- **O manifesto** (`sounds/vento/manifesto.json`; no jogo, `devilsden_atmosfera:sounds/vento/manifesto.json`): para cada arquivo, o id, o
  evento, os tiques, os segundos, a taxa, os canais, as amostras, a loudness, o pico, os bytes, a semente; na cama, o timbre, a força e a
  gêmea; na gêmea, o corte; no assobio, o período; na rajada, o tipo. E as regras abaixo, a paleta e o peso da força. O motor lê dali ou
  copia as constantes; o teste do lab cobra que o manifesto, os arquivos e o sounds.json casem.
- **As regras do motor** (as do pedido S2; os números entre parênteses são PROPOSTA medida na seção 1.4):
  1. **A cama:** o sorteio pela paleta do bioma × o peso da força, **sem os 4 últimos** (o pedido) **e sem repetir o par** (o segmento
     que veio depois deste da última vez fica fora: só com os 4 últimos, a prova achou o par repetido, ~60 s iguais 3 min depois, a
     textura em 0,16); o próximo começa 80 tiques antes do fim do atual, pelo relógio do motor, **que para com o jogo pausado** (nenhum
     `play` com ele pausado). PROPOSTA medida: o tom do par de 0,95 a 1,05 a cada vez (a volta do mesmo segmento já não sai igual; o
     próximo começa então `(tiques − 80) / tom` tiques depois).
  2. **A gêmea:** começa no MESMO tique do seu segmento, sempre (não há como começar um arquivo no meio sem o gancho abaixo); os volumes
     pela exposição `e` de 0 a 1 com a potência igual: fora `√e`, dentro `√(1−e)`, vezes o volume (0,5 o normal, o nível de hoje; até 1,0).
  3. **O assobio:** os 3 laços juntos, estáticos (o laço do OpenAL, sem buraco), cada um com o tom de 0,8 a 1,3 e o volume de 0 a 0,4 por
     ruído suave, independentes. **A modulação não é opcional:** parado, o assobio sozinho repete (seção 1.4, o pior caso).
  4. **As rajadas:** por Poisson (a taxa pela força do vento), **nenhuma das 12 últimas** (um terço das 36), o tom de 0,85 a 1,15, o volume de
     0,4 a 1,0, com posição a 8 a 20 blocos na direção do vento (o `attenuation_distance` 48: com o 16 do jogo, a 20 blocos a rajada calaria);
     dentro, na abertura.
  5. **A noite** mais grave: o tom da cama (0,85 a 0,9); nenhum arquivo de noite. **A tempestade:** o peso da força troca para o da
     tempestade (o calmo sai) e a taxa das rajadas sobe.
- **Os canais:** o pico de streaming é 4 (a cama e a gêmea, dobradas nos 4 s do cruzamento), mais 1 da música, dos 8 do jogo
  (`Library.java` l. 88-92). O assobio e as rajadas são estáticos: o assobio ocupa ~3,6 MB de memória decodificado (16 kHz, mono).
- **FATO do jogo:** o estático com laço e sem espera vai no laço do OpenAL (`SoundEngine.java` l. 385, `channel.setLooping(bl2 && !bl3)`), sem
  buraco; o streaming em laço reabre o arquivo (`SoundEngine.java` l. 395). O gancho da Fabric API `FabricSoundInstance.getAudioStream`
  (`FabricSoundInstance.java` l. 30-89, o fabric-sound-api-v1) deixa a instância dar o próprio fluxo de áudio: é o caminho se o motor quiser
  começar um arquivo no meio ou misturar a cama e a gêmea num canal só. O desenho de hoje não precisa dele.
- **Os eventos não estão no registro** (`SonsAtmosfera` ficou como estava): o cliente toca pelo id do sounds.json, e o `/playsound` aceita
  qualquer id (`PlaySoundCommand.java` l. 129, o `Holder.direct`): a escuta de cada arquivo já funciona, antes do motor
  (`/playsound devilsden_atmosfera:ambient.vento.cama.07 ambient @s`).
- **Com a S1 (o Sound Physics):** a cama, a gêmea e o assobio levam o `ambient.` (o Sound Physics os pula); as rajadas novas não (ele as
  processa: o abafado e o eco na abertura). O `tempestade.rajada=0` do `sound_rates` vale só para as rajadas de hoje (o `Ceu` as toca na
  posição do jogador); as novas não entram nele.
- **O que o pacote 2 tira:** o `setAmbientSound(VENTO)` de `BiomasAtmosfera.java` de antes da S2, l. 27-28; as rajadas de hoje do `Ceu` podem virar a família
  `vento.rajada` (uma linha no sounds.json, ou a troca do evento).

### 1.4 A prova (em conta pura, no lab)

`python lab/gera_sons.py prova` monta 10 min da mistura como o motor tocaria (as regras da 1.3), a partir dos OGG decodificados (o ffmpeg,
a 16 kHz), e mede duas autocorrelações: a do **envelope** (o RMS em quadros de 50 ms, o que o pedido pede) e a da **textura** (a energia de
8 faixas de 60 Hz a 7 kHz por quadro, em log, menos a média móvel de 2 s: a estrutura fina, que só se repete quando o som se repete). O
**pico** num atraso é a autocorrelação nele menos a maior das medianas dos dois lados (de 0,6 a 5 s antes e depois: a queda natural dos
primeiros segundos não conta). **Passa, pela textura:** nenhum pico ≥ 0,1 nos períodos das camadas (12, 31, 37 e 43 s e os múltiplos até
300 s: o critério do pedido), em cada caso; e, na mistura inteira (fora, na porta, dentro), nenhum pico ≥ 0,1 em atraso nenhum de 2 a 300 s.
**O controle:** o vento de hoje em laço tem de dar ≥ 0,5 em 12 s nas duas medidas, senão a medida não enxerga repetição e não vale.

**Por que o envelope vai só informado (a trava de coerência: o pedido fala do envelope):** em 10 min, o ruído da própria estimativa do
envelope chega a 0,10 a 0,15 SEM repetição nenhuma (a referência: a cama com cada segmento uma vez só, os 24 somam 720 s), porque a lufada
lenta tem poucos graus de liberdade; e ele não enxerga a repetição pequena que a textura enxerga (o assobio parado, na mistura: 0,12 no
envelope, igual ao normal; 0,08 na textura, o dobro do normal). Ele enxerga a repetição grande (o laço de hoje: 1,0). Se o dono ou o
integrador quiserem o envelope como critério, o caminho é a gravação mais longa (30 min) ou o envelope sem a lufada lenta.

O resultado (20/11/2026; 10 min por caso, 3 sementes do motor; a tabela inteira sai do `prova`): **PASSA.**

| caso | a textura: o maior pico (atraso) | a textura: nos períodos | o envelope: o maior (informado) |
|---|---|---|---|
| **o controle: o vento de hoje, 12 s em laço** | | **1,00 em 12 s** | **1,03 em 12 s** |
| fora (`e` = 1), as 3 sementes | 0,053 a 0,088 | 0,033 a 0,046 | 0,11 a 0,19 |
| na porta (0,5), as 3 | 0,053 a 0,082 | 0,032 a 0,044 | 0,11 a 0,19 |
| dentro (0), as 3 | 0,048 a 0,059 | 0,027 a 0,038 | 0,10 a 0,19 |
| a referência: a cama sem volta nenhuma (cada segmento 1 vez), as 3 | 0,059 a 0,070 | 0,040 a 0,048 | 0,11 a 0,15 |
| a cama sozinha / a gêmea sozinha / o assobio sozinho (mexido) | 0,063 / 0,073 / 0,058 | 0,056 / 0,054 / 0,044 | 0,13 / 0,15 / 0,15 |
| (esparso, informado) as rajadas sozinhas | 0,138 | 0,095 | 0,14 |
| PIOR CASO: o assobio parado (tom 1, volume 0,4), na mistura | 0,082 | **0,082** | 0,12 |
| PIOR CASO: o assobio parado, sozinho | 0,358 | **0,358** (em 37 e 43 s) | 0,42 |
| VARIANTE: só os 4 últimos, sem a regra do par (a cama sozinha) | **0,157** (193 s) | 0,037 | 0,16 |
| VARIANTE: sem os 8 últimos (a cama sozinha) | 0,094 | 0,056 | 0,16 |
| VARIANTE: o tom do par de 0,95 a 1,05 (a cama sozinha) | 0,053 | 0,042 | 0,13 |

- **O vento novo fica no chão da medida:** a mistura dá o mesmo que a referência sem repetição nenhuma; o de hoje dá 1,0.
- **Os sorteios:** 23 a 25 segmentos em 10 min, 15 a 19 diferentes; o mesmo segmento volta no mínimo 133 a 185 s depois (com a regra do
  par, nunca na mesma companhia).
- **O assobio precisa da modulação do motor:** parado, ele sozinho repete (0,36 nos períodos); na mistura, a cama o esconde (0,08, abaixo de
  0,1, mas o dobro do normal).
- **A regra do par é o que segura a cama:** sem ela, o par repetido deu 0,157 (~60 s iguais 3 min depois). O tom do par (a PROPOSTA)
  baixa ainda mais (0,053).
- **As rajadas sozinhas** são esparsas (o silêncio entre elas faz a autocorrelação contar coincidências de ~30 eventos): vão informadas.


A figura (a autocorrelação do vento de hoje contra a do novo) e o resumo (`prova.json`) ficam fora do Git, em
`C:\Users\pedro\.devilsden-build\previas\vento\`.

### 1.5 Os testes

`python -m pytest lab/vento -q -p no:cacheprovider` (depois do `gera_sons.py vento`): o plano (as contagens, os primos distintos, os
timbres, as forças, as sementes únicas, os períodos primos entre si); os arquivos contra o manifesto (a taxa, os canais e as amostras lidos
no cabeçalho do OGG; nenhum OGG fora do plano; < 10 MB); a paleta cobrindo a tag `vento`; o sounds.json (os 3 eventos de hoje intocados, os
da S2 iguais ao plano, o `ambient.` só nos fundos, o `stream` só na cama e na gêmea, a distância das rajadas, a legenda nas duas línguas); os
6 sons de hoje byte a byte; a loudness (±0,2 LU) e o pico (≤ −0,5 dBFS) de cada arquivo decodificado; as pontas no silêncio; a gêmea (quase nada acima de
1,5 kHz, a lufada lenta com a da cama, a onda diferente da dela); a emenda dos laços do assobio; a nossa loudness contra a do ffmpeg; a
síntese repetindo igual; e a prova dos 10 min. 16 casos, todos passam (20/11/2026). O sounds.json passou pelo teste leve da Atmosfera
(o `processResources` e o `NeblinaDaManhaTest`, BUILD SUCCESSFUL): o motor, no pacote 2, é quem o lê de verdade.

### 1.6 O que não foi feito (o pacote 1)

- **O motor no cliente** (a troca pelo relógio, a exposição, as rajadas por Poisson, a queda pelo `Medo`, a noite pesada, o chamado do
  crepúsculo, a música à noite fora): o pacote 2 da S2.
- **A gravação de 10 min no jogo** (o WAV da E1) e os espectrogramas, **o kit de escuta do dono** (o vento antes e depois) e a rodada de som
  (o ermo, dentro de casa, o alto de um prédio, a tempestade, a noite): o pacote 2, com o motor. A prova daqui é a conta.
- **Os detalhes do mundo** (a chapa batendo, a corrente, a placa, o vidro, o saco voando): fora do pedido S2; os que têm voz (o rangido, o
  metal que range) nunca saem do código (a gravação, a frente futura do som).
- **O humor das ruínas** (o anel 3): o pacote 2, parte 2.

### 1.7 Onde quebra, e o que conferir antes de mexer

- **Mudar a semente do plano ou o número de segmentos** muda TODOS os arquivos do vento novo (o Git troca ~8 MB); mudar a síntese de uma
  camada muda só a família dela. O teste cobra o plano, o manifesto e o sounds.json juntos.
- **Bioma novo na tag `vento`:** a linha dele na `PALETA` (o teste cobra).
- **O sounds.json:** o gerador reescreve só os eventos da S2 (`ambient.vento.*` e `vento.rajada*`); os de hoje e os que outras frentes
  puserem ficam como estão.
- **A trava de coerência:** a loudness do arquivo é a do lab; o nível no jogo depende do OpenAL (o mono no centro e o estéreo direto).
  O número medido na gravação do jogo (a E1) vale sobre o daqui.

### 1.8 O motor no cliente (o pacote 2, 20/11/2026)

O `MotorDoVento` toca o vento do pacote 1 no jogo. Ele roda no fim de cada tique do cliente (`ClientTickEvents.END_CLIENT_TICK`), depois
do `Ceu`, e lê o `manifesto.json` a cada carga dos recursos (o `CatalogoNoCliente`; sem ele, o vento fica mudo e o log avisa). A lógica
pura mora no `src/main` da Atmosfera (o pacote `com.devilsden.atmosfera.vento`, que o JUnit alcança); o que toca o jogo mora no
`src/client` (`com.devilsden.atmosfera.client.vento` e o `MusicaDaNoiteMixin`). Os números são **PROPOSTA** até a gravação no jogo.

| peça | onde | o que faz |
|---|---|---|
| o relógio | `RelogioDoVento` | o tempo REAL em tiques de 50 ms, somado só com o jogo rodando: com o `Minecraft.isPaused()`, devolve 0 e o motor não faz nada (nenhum `play`). O tempo real, e não o tique, porque o áudio anda no tempo real: o cliente que engasga perde tiques (o `runTick` roda no máximo 10 por quadro), e o próximo segmento entraria tarde, com buraco |
| a cama e a gêmea | `CamaDoVento` | o sorteio pela paleta do bioma × o peso da força, sem os 4 últimos e sem repetir o par; a CABEÇA de cada segmento anda o tom por tique, e o próximo entra quando faltam 80 tiques DO ARQUIVO (a noite e o tom do par mudam a duração, e o cruzamento acompanha); o tom do par de 0,95 a 1,05; a gêmea começa no mesmo tique, com o mesmo tom |
| a exposição | `Exposicao` e os raios no motor | ao ar livre se nada acima dos olhos barra o movimento (o mapa de alturas `MOTION_BLOCKING`: o teto e o vidro contam; o `canSeeSky` do jogo é pela luz, que passa pelo vidro); debaixo de teto, 32 raios na altura dos olhos até 24 blocos, e a direção é ABERTA quando o 1º ponto com céu se alcança sem bater em nada (o `clip` pela colisão: a parede, o vidro e a porta fechada barram; a porta aberta não). `e` = 0,6 × √(as abertas × 2/32, até 1) / (1 + (d − 1)/2); o nível geral `a` = 1 − 0,6 × (d − 1)/23; fechado, `a` = 0,5 sob até 3 blocos de teto, caindo a 0 com 16; a cama × √e, a gêmea × √(1 − e); suavizados em ~1 s |
| o volume da cama | `ClimaDoVento` | V = 0,5 × (1 + a altura + 0,8 × a tempestade, até 1): de 0,5 (o nível do vento de hoje) a 1,0 (+6 dB, a folga do arquivo). A altura: de 8 a 40 blocos acima do chão em volta (o menor de 8 pontos a 16 blocos: a rua entre os prédios, o pé do morro) |
| o assobio | `RuidoSuave` e o motor | os 3 laços juntos, estáticos; cada um com 2 ruídos suaves (o tom, de período 8 a 20 s; o volume, de 8 a 15 s), sementes da sessão: o tom de 0,8 a 1,3 e o volume de 0 a 0,4, × `a` × a presença × a queda |
| as rajadas | `Rajadas` e o motor | Poisson (o intervalo exponencial): calmo 1,5, médio 3, agitado 5 por minuto (a força do segmento que toca), +50% no alto, +15 por minuto × a tempestade; nenhuma das 12 últimas; a com areia pesa 3 na tempestade de areia, 1,5 no deserto, 0,6 no resto; o tom de 0,85 a 1,15; o volume de 0,4 a 1,0 (+30% na tempestade, até 1); com posição (`LINEAR`, o `attenuation_distance` 48): ao ar livre, a 8 a 20 blocos contra o vento (o oeste, ± 75°) em 80% e em volta em 20%, 0 a 4 blocos acima dos olhos; na tempestade, a 3 a 10; dentro (e < 0,5), na abertura mais perto, 2 a 6 blocos para fora, × (0,5 + 0,5 e); desde 21/11/2026, o volume tocado desconta a lei do Sound Physics quando o mod está no jogo (o `Rajadas.volumeDaRajada`, a 1.15) |
| a noite | `HoraDoVento` | a noite de 0 a 1 (sobe de 12.000 a 13.000, desce de 23.000 a 24.000, a curva suave); o tom da noite de 0,85 a 0,9, um por noite (o hash do número do dia); a cama e a gêmea × o tom de fora; nenhum arquivo de noite |
| a queda | `QuedaDoVento` | o Medo, o presságio e o chamado (a 1.9) |
| a música | `MusicaDaNoite` e o `MusicaDaNoiteMixin` | a 1.10 |
| o comando | `ComandoDoVento` | `ddc som` (o estado), `ddc som registro [liga\|desliga]` (as linhas `[vento]` no log), `ddc som teste medo <nível> [segundos]` (um Medo DE TESTE só do motor; o `MedoNoCliente` não muda) |

- **A presença:** fora da tag `vento` (o vulcânico mantém o som dele) o vento sai em 3 s; 5 s de silêncio (fora do vento, no fundo, no
  presságio) desligam tudo e soltam os canais; a volta começa um segmento novo, com a entrada de 4 s do próprio arquivo. A memória do
  sorteio fica: a volta também não repete.
- **A vigia:** a cada segundo, o segmento que devia tocar e não toca (o F3+T recarrega os sons e para todos; o canal que faltou) é
  trocado por um novo; o laço do assobio que sumiu volta. O canal que falta conta no `ddc som` e avisa no log ("[vento] sem canal"), no
  máximo uma vez por minuto.
- **Sai:** o `setAmbientSound(VENTO)` do `BiomasAtmosfera` (o laço de 12 s) e as rajadas da tempestade do `Ceu` (os 3 arquivos na
  posição do jogador, a cada ~3 s): a tempestade agora é do motor. O tremor fica no `Ceu`. O `ambiente.vento` e o `tempestade.rajada`
  seguem registrados, sem uso no código (o "antes" do kit de escuta).
- **A categoria:** tudo no Ambiente (`AMBIENT`), como o vento de hoje; com o Ambiente ou o geral em 0, o motor desliga.

### 1.9 A queda do vento: o Medo, o presságio e o chamado (o contrato com a V5 e a V6)

O motor só LÊ o `MedoNoCliente.nivel()` (o contrato da R-A1); quem escreve é o diretor da noite (a V5), pelo pacote do núcleo. A queda
vale para TODO o vento (a cama, a gêmea, o assobio e as rajadas).

| o que chega | o nível | o que o vento faz |
|---|---|---|
| nada | 0 | 0 dB |
| a caçada perto (a < 32 blocos), SÓ nas ~80% que tiraram o Medo do aviso e NUNCA na silenciosa (a V5-p1, 21/11/2026) | 0,4 + 0,6 × a intensidade/100 | de 6 a 12 dB (no máximo 12, mesmo no 1,0); nas outras ~20% e na silenciosa, o vento não cai |
| a queda sem caçada (o alarme falso, ≤ 1 a cada 3 min) | 0,7 por 4 a 8 s | ~8 a 10 dB, e volta com a queda do Medo |
| o aviso da caçada (em ~80% delas; a silenciosa vem sem, nem o aviso nem a caçada perto) | 0,85, segurado até 12 s depois do aviso | de 9,6 a 12 dB |
| o presságio da noite pesada | 0,9 por 30 s às 12.000 | o vento MORRE de todo (o ganho 0) em 3 a 5 s, e nenhuma rajada |
| o chamado do crepúsculo (o som da V6, às 11.800) | nada (pelo relógio) | a calmaria do entardecer: 4 a 8 dB de 11.740 a 11.800, 6 a 10 s, a volta em 5 s |

- **O alvo pelo Medo:** 0 abaixo de 0,15; de 0 a 6 dB de 0,15 a 0,4 (a cauda); de 6 a 12 dB de 0,4 a 0,85, vezes o fator do evento (0,8 a
  1,0) e preso de 6 a 12. **O evento** é a subida de ≥ 0,05: ele sorteia o fator e o ataque (2 a 4 s). **A volta** é de no máximo 1,5
  dB/s (6 dB/s abaixo de −20 dB) e segue a queda do próprio Medo (a meia-vida de 5 s): ~10 a 15 s até o vento cheio.
- **O presságio** é o Medo ≥ 0,88 no crepúsculo (o relógio de 11.500 a 12.900): nenhuma caçada nasce antes das 13.000
  (`JanelaDaNoite.CACADAS_INICIO`), e o aviso é 0,85. À noite, o mesmo nível é a caçada perto e intensa: no máximo 12 dB.
- **O chamado** sai pelo relógio porque o diretor não manda o Medo nele: a profundidade e a duração mudam por dia (nada com cara de
  padrão). Na noite pesada, o chamado (11.800) e o presságio (12.000) se emendam: a calmaria vira a morte do vento.
- **O contrato:** as horas e os níveis vêm do `ParametrosDaNoite` da V5 (o ramo `alpha-v5p1`, 20/11/2026: `CHAMADO` 11.800,
  `PRESSAGIO` 12.000 por 30 s, `MEDO_AVISO` 0,85, `MEDO_PRESSAGIO` 0,9, `MEDO_QUEDA` 0,7, a caçada 0,4 + 0,6 × a intensidade, só com o Medo do aviso e nunca na silenciosa: o `MenteDaNoite.cacadoraComVentoPerto`). Se a V5
  mudar uma hora ou um nível, as constantes da `QuedaDoVento` mudam junto (a Atmosfera não depende das Criaturas). O som do chamado é da
  V6; o motor só abre espaço.

### 1.10 A música do jogo à noite sai (a Q28)

O `MusicaDaNoiteMixin` troca o que o `Minecraft.getSituationalMusic` devolve (o `MusicManager` lê a cada tique) por uma `Music` vazia
(`SoundEvents.EMPTY`, que o jogo reconhece e não toca), só no mundo de cima e só no lugar da música do jogo (a do bioma, a de sempre, a do
criativo; o menu, os créditos, o fim e a de baixo d'água ficam):

| o relógio do dia | a música |
|---|---|
| de 0 a 9.999 e de 23.460 a 23.999 | a do jogo, como sempre |
| de 10.000 a 11.999 (o fim da tarde) | nenhuma nova começa; a que toca termina sozinha (o `replaceCurrentMusic` falso) |
| de 12.000 a 23.459 (do pôr do sol ao fim da noite das criaturas) | a vazia, que corta a que ainda toca (o `replaceCurrentMusic` verdadeiro) e não deixa nenhuma começar |

O fim da tarde sem música nova faz quase nenhuma chegar viva ao pôr do sol (o corte é seco: o jogo não tem o fade da música). Os
intervalos (12.000 a 24.000 tiques) são os da música do jogo: a 1ª música do dia vem no tempo de sempre.

### 1.11 O humor das ruínas (o pacote 2, a parte 2 declarada; o anel 3)

O pedido S2 (a seção 4, o item 5): "o `setMoodSound` com os estalos da estrutura, o entulho caindo longe, o vento pela fresta; por
código (ruído); nada de gota d'água". Feito no pacote 2 porque a cota sobrou (20/11/2026).

- **Os sons** (`python lab/gera_sons.py ruina`, a síntese em `lab/vento/ruina.py`): 24 arquivos em `sounds/ruina/`, mono, 22.050 Hz,
  Vorbis q4, uma semente por arquivo (9701 a 9724), 0,35 MB ao todo. Só ruído (a lição `o-som-organico-nao-sai-do-codigo`):

  | tipo | quantos | a duração | o que é | a loudness (decodificada) |
  |---|---|---|---|---|
  | `estalo_01..08` | 8 | 0,97 a 1,59 s | 1 a 3 rachas (2 a 6 ms), o baque grave (90 a 260 Hz), o toque curto da peça (280 a 1.900 Hz, Q 3 a 8), o eco curto da sala e, às vezes, o pó escorrendo | −28 LUFS (o transiente tem a crista alta) |
  | `entulho_01..08` | 8 | 1,86 a 3,27 s | 5 a 13 impactos abafados (o 1º forte, os outros espaçando e enfraquecendo), o cascalho escorrendo, o passa-baixa de 4ª ordem da distância e a sala (0,4 a 0,9 s) | −23 LUFS |
  | `fresta_01..08` | 8 | 2,42 a 4,25 s | uma faixa estreita de ruído (o centro de 380 a 1.300 Hz, a largura de 1/12 a 1/30 dele) que incha e some, com o centro subindo um pouco com a força, e o sopro largo bem baixo | −24 LUFS |

- **O evento** `ruina.humor` (o sounds.json): os 24, o peso 4 (o estalo), 3 (o entulho) e 3 (a fresta), o `attenuation_distance` 24 (o
  mood toca a 2 blocos além de um bloco escuro a até 8 blocos: com o 16 do jogo, a 10 blocos sobraria 37%), a legenda "Barulho na
  ruína" / "Ruins settle". **Sem o prefixo `ambient.`:** tem posição, e o Sound Physics (a S1) dá o eco da sala; o `SonsAtmosfera`
  registra o evento (o bioma pede o `Holder`).
- **No jogo:** a `BiomasAtmosfera` troca o `mood_sound` (o `ambient.cave` do jogo, que tem gotas) dos cinco biomas (a tag
  `humor_das_ruinas`) pelo `ruina.humor`, com as regras do jogo que ele troca (o `LEGACY_CAVE_SETTINGS`: o humor sobe 1/6.000 por tique
  no escuro total, cai com a luz do céu; o som a 2 blocos além do bloco escuro sorteado a até 8). Toca nos interiores fundos, nos túneis
  do metrô e nas cavernas, ~1 vez a cada 5 min de escuro contínuo.
- **Os testes** (`lab/vento/test_ruina.py`, 6 casos): o plano (8 + 8 + 8, as sementes), os arquivos (mono, 22.050 Hz, as durações, só os
  do plano, < 1 MB), a loudness de cada tipo e o pico (≤ −0,5 dBFS) no OGG decodificado, a síntese repetindo igual, o evento no
  sounds.json (os 24, a legenda nas duas línguas, sem o `ambient.`), a tag dos 5 biomas. O `test_vento.py` conta o `ruina.humor` fora
  dos 3 eventos de hoje.

### 1.12 As provas do pacote 2

- **O JUnit** (a vaga leve, `:atmosfera:compileClientJava :atmosfera:test --tests 'com.devilsden.atmosfera.*'`): as 8 classes do pacote
  `vento`, 38 casos, mais o `NeblinaDaManhaTest` e o `AgendaTest` de antes. O que cada uma confere (o mínimo e o teto da lista, a S2.6 a
  S2.15):

  | a classe | o que confere | o medido (20/11/2026) |
  |---|---|---|
  | `CatalogoDoVentoTest` | o manifesto de verdade: 24 + 3 + 36, o cruzamento 80, cada evento no sounds.json, o `ambient.` na cama, a paleta cobrindo a tag `vento`, o calmo fora na tempestade | passa (6 casos) |
  | `CamaDoVentoTest` | 10.000 sorteios por bioma sem os 4 últimos nem o par, os 24 aparecendo; nenhum calmo na tempestade; 10 min com a noite entrando: o cruzamento, nenhum buraco, nunca 3 juntos; a pausa (`dt` 0) sem andar nem começar; a parada que guarda a memória | os 4 biomas: o mais raro saiu 156 a 206 vezes em 10.000, o mais comum 586 a 614; em 10 min com a noite: 22 segmentos, 17 diferentes, o cruzamento de 79,06 a 79,98 tiques do arquivo |
  | `RelogioDoVentoTest` | 20 tiques por segundo; 0 em 10 s de pausa; o engasgo de 3 s conta 60; o tempo que volta não conta | exato |
  | `ExposicaoTest` | ao ar livre 1; fechado 0 (a = 0,5 sob 2 blocos de teto, 0 sob 16); na porta de 0,4 a 0,6; caindo com a distância e subindo com as abertas; a potência igual | exato |
  | `RuidoSuaveTest` | 18 curvas de 10 min (os períodos de 8, 12 e 20 s): de < 0,1 a > 0,9, o passo ≤ 0,03 por tique; a mesma semente, a mesma curva | todas de 0,000 a 1,000 (o esticão de 1,5 prende ~8% do tempo na ponta); o maior passo 0,006 a 0,022 |
  | `RajadasTest` | 20.000 intervalos: a média a ± 5% e o coeficiente de variação de 0,9 a 1,1 (1,5, 3, 5 e 18 por minuto); nenhuma das 12 últimas e as 36 aparecendo; mais com areia na tempestade de areia | a média de 795 a 800 tiques (1,5/min), 402 (3/min), 236 (5/min), 67 (18/min); o CV de 0,997 a 1,008 |
  | `QuedaDoVentoTest` | o aviso (0,85): de 6 a 12 dB em 40 a 80 tiques (200 sementes); a queda sem caçada e a volta a 0; nunca > 12 dB fora do presságio; o presságio: o ganho 0 em ≤ 100 tiques e a volta; o chamado: 0 às 11.500, de 4 a 8 dB às 11.800, 0 às 12.200 (60 dias); de dia, nada; a pausa não mexe | o aviso de 9,61 a 12,00 dB, o ataque de 40 a 80 tiques (200 sementes espalhadas); o presságio: o ganho 0 em 57 a 92 tiques (50) |
  | `HoraEClimaDoVentoTest` | a noite sem pulo (≤ 0,002 por tique); o tom da noite de 0,85 a 0,9, um por noite; as janelas da música; V de 0,5 a 1,0 | exato |

- **A suíte do lab** (`python -m pytest lab/vento -q -p no:cacheprovider`): 22 casos (os 16 do pacote 1 e os 6 do humor), todos passam
  (20/11/2026).
- **A rodada** (`mods/dev/roteiros/alpha-s2p2.txt`, o mundo `teste_alpha_s2`, a semente 20261003; 20/11/2026, das 11:06 às 11:14, o ermo
  de pedra em (291, 348)): as linhas `[vento]` do log, o registro e o `ddc som` em cada cena. Nenhum erro nem "Unable to play" no log.

  | a cena | o medido |
  |---|---|
  | o ermo ao meio-dia, ao ar livre | `e` 1,00, `a` 1,00, V 0,50; 12 segmentos em ~5,5 min (18, 07, 10, 08, 01, 15, 09, 17, 04, 01, 16, 09): nenhum dos 4 últimos de volta, nenhum par repetido; "tocando 2" no cruzamento |
  | a caixa fechada de pedra | `e` 0,00, `a` 0,50 (as abertas 0/32, o teto 3): só a gêmea, à metade; as rajadas lá fora, × 0,25 (0,21 a 0,24) |
  | a porta (o buraco de 1 × 2) | as abertas seguiram 0: o chão do ermo logo depois da parede barrou o raio na altura dos olhos (o roteiro; a gravação refaz com o corredor limpo) |
  | o humor das ruínas | 3 `/playsound devilsden_atmosfera:ruina.humor`: tocaram, sem aviso |
  | o alto do pilar de 41 blocos | a altura 43,6 blocos, o reforço 1,00, V 0,99 a 1,00 |
  | a tempestade de poeira | a tempestade 1,00, V 0,94; as rajadas a 16,6 e 18,1 por minuto, a 3,4 a 8,1 blocos; o segmento sorteado médio (o calmo fora); parada a tempestade, 3,1 por minuto |
  | o chamado (11.800, o relógio andando) | a queda 5,7 dB (CHAMADO) |
  | a música | SEM_NOVA às 11.708, CORTADA às 12.000 |
  | o presságio (o Medo de teste 0,9 por 30 s, às ~11.985) | 7 s depois, a queda 60 dB (PRESSAGIO), o ganho 0; 5 s depois, "o motor desligou: o silêncio"; 33 s depois, "o motor ligou" com o Medo 0,55 (a queda 39,9 dB), e a queda 12 dB com o Medo 0,17 |
  | a meia-noite | o tom de fora 0,880 (a noite 0: de 0,85 a 0,9) em todo segmento novo |
  | o aviso da caçada (o Medo de teste 0,85 por 12 s) | 5 s depois, a queda 9,9 dB (MEDO); 35 s depois, 0 dB |
  | os canais (a F3 no `ddc som`) | o streaming 2/8 (a cama e a gêmea), 3 com a música, 4 no cruzamento; o estático 3 e 4/247; sem canal 0; perdidos 0 |
- **A gravação de 10 min no jogo** (20/11/2026, das 11:16 às 11:35; o roteiro `mods/dev/roteiros/alpha-s2p2-wav.txt`, o mundo
  `teste_alpha_s2_wav`; DENTRO do `maquina_sozinha.sh` e do `som_wav.sh`: o jogo inteiro em `<BD>/som/jogo.wav`, 195 MB, 48 kHz estéreo;
  a música do jogo em 0 no `options.txt` da pasta run, só nessa rodada, e o `stopsound`): o leito seco ao meio-dia, o jogador a 40,6 blocos
  acima do chão em volta (o `ir_bioma` o pôs no alto: V 1,0), 10 min parado ao ar livre, 6 min numa caixa fechada de pedra e, no fim, a
  porta com o corredor limpo. O trecho de cada cena pelas horas das linhas `[vento]` contra a do "OpenAL initialized" (11:17:22). A medida
  é a da conta (a 1.4, pela textura), no WAV: `python lab/gera_sons.py prova --wav <BD>/som/jogo.wav --de S --ate S`, com o atraso até a
  METADE do trecho (no máximo os 300 s da conta).

  | o trecho | o medido | o resultado |
  |---|---|---|
  | o controle (o `vento.ogg` em laço, 620 s, pelo mesmo caminho: 48 kHz estéreo no WAV) | a textura 1,004 em 12 s; o envelope 1,024 | a medida enxerga a repetição |
  | **fora, 594 s** (de 75 a 669 s do WAV; os atrasos até 294,5 s) | a textura: o maior pico 0,058 (em 270 s), nos períodos 0,018 a 0,040; o envelope (informado): 0,152 (em 258 s), nos períodos 0,077 a 0,151 | **PASSA** |
  | dentro da caixa fechada, 349 s (de 680 a 1.029 s; os atrasos até 172 s) | a textura: 0,068 (em 11 s), nos períodos 0,023 a 0,029; o envelope: 0,125 | passa (informado: o trecho é curto) |
  | a porta (o corredor limpo a leste) | as abertas 1/32, a abertura a 4 blocos, `e` 0,06, `a` 0,92; a rajada "na abertura", a 8,8 blocos | a exposição vê a porta |

- **A trava de coerência (a medida dentro):** com os atrasos até 300 s, o trecho de 349 s deu 0,117 em 279 s (9 × 31 s), com só 70 s de
  sobreposição: o acaso das lufadas lentas, não repetição (até 172 s, a metade, o maior foi 0,068). Por isso a medida do WAV usa o atraso
  até a metade do trecho; a conta do pacote 1 (10 min, até 300 s) é o mesmo critério. Uma gravação de 10 min dentro tira a dúvida.
- **A medida da E1** (o `lab/analisa_som.py vento` do ramo `alpha-e1p2`, `16e437f5`), no trecho de fora: a descorrelação em 1,80 s; "o
  maior pico depois de 2 s: 0,31 em 2,0 s" é a cauda da própria queda (a conta dela não tira o vizinho); de 5 a 300 s, a curva fica entre
  −0,16 e +0,16, sem pico de laço.
- **No registro, durante a gravação:** 40 segmentos em 18 min, nenhum dos 4 últimos de volta; 43 rajadas nos 10 min de fora (4,5 por
  minuto: a altura); os canais 2/8 de streaming (4 no cruzamento) e 3 a 6/247 estáticos; sem canal 0; perdidos 0.
- **O kit de escuta do dono** (fora do Git, em `C:\Users\pedro\.devilsden-build\kit-escuta\s2p2-vento\`, o `OUVIR.txt`, pelo `kit` da E1):
  01 o vento de hoje em laço (90 s), 02 o novo ao ar livre (90 s, no alto: +6 dB), 03 o novo na caixa fechada (60 s), 04 o novo com a porta
  aberta (26 s), cada um com o WAV e o espectrograma. Medido: o de hoje tem o centroide em 203 Hz (o ronco escuro); o novo ao ar livre, em
  2.107 Hz (a cama com a poeira e a areia, o assobio, as rajadas): o vento novo é bem mais claro. É a escolha do gerador (o pacote 1): o
  dono decide ouvindo.
- **As figuras e o resumo** (fora do Git): `C:\Users\pedro\.devilsden-build\previas\vento\jogo\` (fora) e
  `C:\Users\pedro\.devilsden-build\previas\vento\dentro\jogo\` (dentro), o `autocorrelacao.png` e o `prova_wav.json`; o `fora_vento_e1.png`
  (a medida da E1). O WAV fica em `C:\Users\pedro\.devilsden-build\arquivo-alpha\s2p2-som\jogo.wav` (desde 22/11/2026) e os trechos em
  `C:\Users\pedro\.devilsden-build\previas\vento\trechos\`.

### 1.13 O que não foi feito (o pacote 2)

- **A gravação de 10 min DENTRO** (a caixa fechada teve 6 min, 349 s medidos: passa com os atrasos até a metade; a dúvida no fim da
  faixa de 300 s, a 1.12): o roteiro é o mesmo com o `esperar` de 12.000 na caixa.
- **Os espectrogramas no Git:** ficam fora (os 4 do kit e as figuras, a 1.12), porque a pasta das fotos não está no worktree (o sparse
  checkout); o integrador põe onde a estação põe os da E1, se quiser.
- **O alarme falso PRÓPRIO do vento:** não há. O vento só cai sem caçada quando o diretor manda (a queda sem caçada, 0,7 por 4 a 8 s,
  ≤ 1 a cada 3 min: a V5). Sem a V5 no main, o motor nunca cai de noite (só o chamado, pelo relógio).
- **A rajada na abertura com o Sound Physics** (a S1): o motor já põe a rajada na abertura quando o jogador está dentro; o eco e o
  abafado dela são da S1. A linha `tempestade.rajada=0` do `sound_rates` da S1 perde o sentido (o evento não toca mais).
- **Os detalhes do mundo** (a chapa batendo, a corrente, a placa, o vidro): fora do pedido S2 (a camada D da pesquisa); os que têm voz
  nunca saem do código.
- **O fade da música** no pôr do sol: o jogo não tem; o corte é seco quando uma música ainda toca às 12.000 (o fim da tarde sem música
  nova deixa isso raro).

### 1.14 Onde quebra, e o que conferir antes de mexer (o motor)

- **O vento mudo:** o manifesto não carregou (o log "[vento] o manifesto do vento não carregou"; o `ddc som` diz "SEM o manifesto"); o
  Ambiente ou o geral em 0; o bioma fora da tag `vento`; o fundo (fechado, com mais de 16 blocos de teto); o canal que faltou ("[vento]
  sem canal" no log; os canais da F3 no `ddc som`).
- **O volume 0 de uma categoria** (o integrador, 20/11/2026): o jogo para os sons da categoria em 0 e tira os canais, e o laço não volta
  sozinho. O motor confere o Ambiente e o geral a cada tique: em 0, desliga; de volta, liga de novo (um segmento novo, com a entrada de
  4 s, e os laços do assobio). A vigia cobre o volume que vai a 0 e volta entre dois tiques.
- **A pausa:** o motor não faz nada com o `isPaused()`. No jogo em rede (o servidor de fora), a pausa não pausa o jogo nem o som: o
  motor segue, como o resto.
- **Mudar a duração dos segmentos** (o gerador) não pede código: o motor lê os tiques do manifesto. Mudar o cruzamento pede o gerador e
  o manifesto juntos (as pontas de 4 s são do arquivo).
- **A V5 mudar as horas** (o chamado, o presságio) ou os níveis do Medo: as constantes da `QuedaDoVento` mudam junto (o contrato, a 1.9).
- **Bioma novo na tag `vento`:** o motor toca nele com a paleta do manifesto (a linha nova na `PALETA` do gerador); sem a linha, o peso 1
  em tudo (o `CatalogoDoVento.pesos`).
- **A exposição errada** (o vento de fora dentro de casa): a parede que não barra o movimento (a folha, a grade, a cerca) não conta. O
  `ddc som` mostra `e`, `a`, as direções abertas e a abertura.
- **O Sound Physics no jogo:** o cliente do núcleo lê o mod e o fator no início (o `SoundPhysicsNoCliente.ligar()`); mudar o
  `attenuation_factor` ou o `enabled` na configuração dele pede reabrir o jogo para as rajadas descontarem o novo (a 1.15). O `ddc som`
  diz se o mod está no jogo e o fator.

### 1.15 As rajadas com o Sound Physics no jogo (a revisão independente, 21/11/2026)

**O achado** (a revisão independente e a V6, 21/11/2026; a conta na V6, a seção V6.3): com o Sound Physics Remastered no pack (o eco da
S1), todo som com posição sobe até ~6 dB, porque o mod troca a lei da distância do jogo. As rajadas do vento sobem junto, e o equilíbrio
medido sem o mod (a rodada e a gravação de 20/11/2026, a 1.12) muda.

**A lei** (a conta do núcleo, `com.devilsden.nucleo.som.AtenuacaoDoJogo`, corrigida pela V6 em 21/11/2026, o `676f7e65`): o jogo puro dá
ao som com posição o fator 1 − d/M; com o mod, M' = M / o `attenuation_factor` e o fator da distância 2·(1 − d/M'), cortado só em 0
(acima de 1 antes de M'/2); quem corta em 1 é o AL_MAX_GAIN, no PRODUTO com o volume, não no fator sozinho (o `nivelQueSai`; a V6 mediu
no WAV do jogo). A rajada tem M = 48 (o `attenuation_distance` de todo `vento.rajada.*`) e toca de 2 a 26 blocos do ouvinte (a 8 a 20
contra o vento; 3 a 10 na tempestade; na abertura, 2 a 6 além dela). Com o fator 1, o mod DOBRA o fator do jogo puro em toda distância:
+6,02 dB de 2 a 26 blocos, onde o produto com o volume não passa de 1.

**A conta nas rajadas** (`Rajadas.volumeDaRajada`, chamado pelo `MotorDoVento` em cada rajada):
- o nível desenhado é o do jogo puro, o que se mediu: o volume da rajada (a força, a presença, `a`, a queda, a abertura) × (1 − d/48);
- o volume tocado é o `AtenuacaoDoJogo.volumePara(o nível, d, 48)`: o que chega ao mesmo nível na lei em uso (o nível que sai é o
  `nivelQueSai` dele). Sem o mod, ele volta igual ao desenhado; com o fator 1, ele é a METADE do desenhado em toda distância (−6,02 dB),
  e o nível fica o mesmo. O código só chama o `volumePara`; o nível desenhado é a lei do jogo puro por definição (o
  `ganhoSemSoundPhysics`, o produto cortado em 1);
- a distância é a do ouvinte do OpenAL: a câmera (`mc.gameRenderer.getMainCamera().getPosition()`), não os olhos;
- com o fator acima de 1 (o alcance do mod menor que 48), a partir de 48/(2·fator − 1) blocos (24 com o fator 1,5) o mod abaixa mais que
  o jogo puro: o volume que faltaria passa de 1 e fica em 1, o mais perto que dá; a rajada que cairia além do alcance não toca;
- o registro (`ddc som registro liga`) escreve o volume desenhado e o tocado de cada rajada ("volume 0,62 (tocado 0,31, o Sound
  Physics)", com o fator 1), e o `ddc som` diz se o mod está no jogo e o fator.

**O que não muda:** a cama, a gêmea e o assobio. Eles não têm posição (relativos, sem atenuação) e levam o prefixo `ambient.`, que o
mod pula (a S1.4): o nível deles é o mesmo com e sem o mod.

**A correção de 21/11/2026 ~09:10** (o ramo `alpha-aa-s2p2b`, com o `676f7e65` da V6): a conta do núcleo de antes cortava o fator da
distância em 1 ANTES do volume, e o jogo só corta o produto. Nas rajadas, onde o fator do mod passa de 1 (a menos de 24 blocos), o volume
tocado não descia o bastante, e o nível que saía ficava alto: **+5,65 dB a 2 blocos, +4,44 a 8, +3,03 a 14, +1,34 a 20, 0 de 24 em
diante** (o 20·log10(2·(1 − d/48))). Com a conta corrigida, o volume tocado desce esses mesmos dB (a metade do desenhado em toda
distância), e o nível que sai é o desenhado (0,0000 dB). O código das rajadas não mudou (o `volumePara` já era o caminho; o javadoc e o
corte explícito do produto no nível desenhado, sem mudar número); os testes passaram a medir o nível que sai pelo `nivelQueSai`.

**A prova** (o `RajadasTest`; a vaga leve 2 às 05:32 de 21/11/2026 para o `f2640aba`: os 53 casos da Atmosfera; e, para a correção, às
~09:10, com a vaga leve fechada pela medida da máquina sozinha da G3, PELA REFLEXÃO e sem o Gradle: o javac 17 e um corredor que chama
cada `@Test` com o `@AfterEach`. A fase B, com o núcleo de agora: os 9 do `RajadasTest` e os 6 do `CatalogoDoVentoTest` passam. A fase A,
com a conta de antes no mundo que o WAV mediu (o produto cortado em 1): 3 dos 9 falham, o nível a 2 blocos 0,184 em vez de 0,096):

| o teste | o que confere | o medido |
|---|---|---|
| `oAlcanceEODoSoundsJson` | todo `vento.rajada.*` do sounds.json tem o `attenuation_distance` igual ao `Rajadas.ALCANCE` (48) | passa: 48 em todas as entradas (as 36 rajadas e a família) |
| `semOSoundPhysicsOVolumeNaoMuda` | sem o mod, o volume tocado é o desenhado (os volumes de 0,1 a 1, de 2 a 26 blocos) | passa: o volume igual (± 0,00001) nos 245 casos (5 volumes × 49 distâncias) |
| `comOSoundPhysicsONivelFicaOMesmo` | com o mod (o fator 1), o nível que sai (o `nivelQueSai` do volume tocado) = o nível do jogo puro; o volume tocado é a metade do desenhado | passa: sem a conta, a rajada subia +6,02 dB em toda distância; com a conta, 0,0000 dB |
| `oRestoDaTravaDeAntes` | o que a conta de antes deixava (o fator cortado em 1 antes do volume) e o que a de agora deixa, em CADA bloco de 2 a 26 (a reverificação de 21/11/2026, os N42, N43 e N45: "de 2 a 23 blocos") | passa: antes +5,65 dB a 2, +5,46 a 3, +4,44 a 8, +3,03 a 14, +2,50 a 16, +1,34 a 20, +0,35 a 23 e 0 de 24 em diante; agora 0,0000 em todos (o `alpha-aa-s2p2c`, pela reflexão: os 22 do `RajadasTest`, do `QuedaDoVentoTest` e do `CatalogoDoVentoTest` passam) |
| `comOFatorAltoOVolumeParaEmUm` | com o fator 1,5: o nível que sai igual onde dá, e o volume em 1 (o nível abaixo) onde não dá, a partir de 24 blocos | passa: os dois casos aparecem |

**O que não foi feito:** o humor das ruínas (o `ruina.humor`, a 1.11) também tem posição e sobe com o mod (o alcance 24: a 3 a 12 blocos,
de +1,2 a +6 dB), mas quem o toca é o jogo (o `mood_sound`, com o volume 1): não há volume nosso para descontar sem um mixin no
`BiomeAmbientSoundsHandler`. Ele é raro (5 min de escuro total) e o eco da sala é do próprio mod: fica como está, PROPOSTA a conferir no
ouvido. A rodada no jogo com o mod (a medida das rajadas no WAV, com e sem o `-Pdevilsden.som`) fica para o integrador combinar: a conta é
a mesma da voz da V6, que o `RevisaoDosSonsTest` cobre.

## Os sons da criatura (a V6)

O pedido: `docs/design/estudos/alpha-jogavel/pedidos/V6.md`; a lista: `docs/design/estudos/alpha-jogavel/lista-v6.md`.

### V6.1 Onde mora cada peça (a família V-som)

| a peça | o arquivo |
|---|---|
| a LISTA (dado): as origens com a licença, as fontes, os 85 cortes, os 27 eventos com as camadas e as entradas (desde 28/11/2026, com os 8 cortes e os 2 eventos do susto da J3) | `lab/criaturas/sons_da_criatura.json` |
| o script que corta, filtra, iguala e codifica; o `--portao`; a prancha; o kit de escuta | `lab/sons_da_criatura.py` |
| os .ogg (167 desde 28/11/2026: os 159 das tomadas e os 8 do susto da J3; OGG Vorbis mono, 44,1 kHz, q4, bit a bit iguais a cada rodada), o `sounds.json`, os créditos | `mods/criaturas/src/main/resources/assets/devilsden_criaturas/sounds/criatura/<camada>/<corte>.ogg`, `.../assets/devilsden_criaturas/sounds.json`, `.../sounds/creditos.txt` |
| o catálogo (os nomes dos eventos e as camadas: o que o Java toca) | `mods/criaturas/src/main/java/com/devilsden/criaturas/som/CatalogoDosSons.java` |
| a voz pelo genoma, as camadas pela distância, a curva, a silenciosa (conta pura) | `som/VozDaCriatura.java` |
| o registro, os ganchos da V0 e os de fora (o roer, o arranhar) | `som/SonsDaCriatura.java`; o lado do cliente se põe pelo `som/OuvinteDoSom.java` |
| o abrigo da silenciosa: o tocador, a quebra calada e o mixin dela (a V6.4 e a V6.10) | `som/TocadorDoAbrigo.java`, `som/QuebraCalada.java`; o mixin `mixin/QuebraCaladaMixin.java` (no `devilsden_criaturas.mixins.json`: o `@Inject` cancelável na cabeça do `ServerLevel.levelEvent(Player, int, BlockPos, int)`, o caminho de todo evento de nível do servidor; fora da zona da silenciosa, sai na 1ª linha, e só desvia o 2001) |
| quem toca, no cliente (o relógio da voz, as fases, os passos, os eventos) | `mods/criaturas/src/client/java/com/devilsden/criaturas/client/som/TocadorDaCriatura.java`, `SomDaCriatura.java` (o som que anda com ela e a entrada escolhida), `SonsDaCriaturaClient.java` (a 2ª entrada "client" do `fabric.mod.json`) |
| as legendas | os `lang/pt_br.json` e `lang/en_us.json` do mod (as chaves `subtitles.devilsden_criaturas.*`, no fim) |
| o teste | `mods/criaturas/src/test/java/com/devilsden/criaturas/SonsDaCriaturaTest.java` |

> Desde 05/12/2026 (o ramo `sons-eleven`), a mesma pasta dos sons tem também os 124 .ogg do ElevenLabs dos 4 mobs do Nether e das 3
> criaturas novas (`sounds/nether/`, `dragao/`, `gargula/`, `anjo/`), feitos pelo `lab/sons_eleven.py`; o `lab/sons_da_criatura.py` os junta
> ao `sounds.json`, ao `assets/minecraft/sounds.json` (os sons do jogo trocados, com o `"replace": true`), ao `creditos.txt` (291 linhas) e ao
> `--portao`. Onde mora cada peça: a seção 14 do [[21-as-criaturas]]; a tabela pedido a pedido: o 07-sons do topo do Nether.

Os sais: a faixa da V6, `0xA1FA_0600L` a `0xA1FA_0604L` (o `SaisTest`).

### V6.2 Quem decide é o cliente de quem ouve

O servidor só manda o estado: a semente (o genoma), a fase, os eventos 100 a 105 e a pancada. O cliente de CADA jogador, a cada tique, para
cada criatura que conhece (o rastreio da V0 vai a 96 blocos), decide pela distância DELE (a câmera): a camada, o volume, a silenciosa, o tom
e o pedaço. Por isso os ganchos que o jogo chama no servidor ficam mudos: o `ambiente` (a voz tem o relógio do cliente), o `passo` (o
cliente conta os passos) e a `ferida` no servidor (o cliente a toca pelo `handleDamageEvent`). Dois jogadores perto dela ouvem cada um a
sua camada. O som tem posição e a atenuação linear do jogo: o eco e a reverberação dentro de casa vêm da S1 (o Sound Physics Remastered
trata todo som com posição), sem nada daqui.

### V6.3 As 3 camadas e a curva do nível

| a camada | quem ouve a | o arquivo | o `attenuation_distance` |
|---|---|---|---|
| perto | menos de 16 blocos | o corte inteiro (só o passa-alta de 60 Hz) | 24 |
| médio | 16 a 32 | o passa-baixa de 4 kHz (2ª ordem), −1,5 dB | 48 |
| longe | 32 a 96 (o evento tem o alcance fixo de 96) | o passa-baixa de 1,2 kHz (4ª ordem: o ar e a distância comem o agudo), −3 dB | 96 |

O volume de cada toque segue UMA curva: cheio até 4 blocos, −5 dB a cada distância dobrada (o expoente 0,83; −22,9 dB a 96 blocos),
descontada a atenuação linear do OpenAL da camada (o ganho 1 − d/atenuação, `SoundEngine.java` l. 338). O nível não pula na troca das
camadas (o teste: ≤ 1,5 dB a 16 e a 32 blocos) e sempre cai com a distância; perto de 96, a camada longe some.

**Com o Sound Physics Remastered** (a S1; a revisão independente, 21/11/2026, conferida no javap do `SourceMixin` do 1.5.1 e do 1.4.10): o
mod divide o alcance M pelo `attenuation_factor` (só com o `enabled`) e põe a distância de referência em M'/2 (sempre). O fator da
distância do OpenAL vira 2·(1 − d/M'): +6 dB do jogo puro em toda distância, acima de 1 antes de M'/2; o modelo do jogo é o linear sem
trava, e o AL_MAX_GAIN (1) corta o PRODUTO do volume pelo fator (MEDIDO no WAV, abaixo). A V6 desconta essa lei no lugar da do jogo puro
(`VozDaCriatura.ganhoDoJogo`; o cliente acha o mod pelo `FabricLoader` e lê o fator na configuração dele, o
`config/sound_physics_remastered/soundphysics.properties`): a curva fica a mesma com e sem o mod (o `RevisaoDosSonsTest`, ≤ 0,5 dB de 1
bloco a 90% do alcance, com o fator 1 e 2). Vale para a voz, o passo do material e o som do jogo por referência. **A conta mora no
núcleo** (21/11/2026, o pedido do integrador): a classe `com.devilsden.nucleo.som.AtenuacaoDoJogo` (o `ganhoDoJogo`, o
`ganhoSemSoundPhysics`, o `ganhoComSoundPhysics`, o `volumePara`, o `usarSoundPhysics` e o `comSoundPhysics`; o teste `AtenuacaoDoJogoTest`)
e, no cliente do núcleo, a `com.devilsden.nucleo.client.SoundPhysicsNoCliente` (o `fatorDoSoundPhysics` e o `ligar()`, chamado no início do
cliente do núcleo). A voz da V6 a chama; os sons que o diretor da V5 e as rajadas da S2 tocam com o volume 3 a 4 sobem os mesmos 6 dB com o
mod, e elas usam a mesma conta. O som que não tem a camada da
distância não toca (o bote e o alarme só até 32; o passo, o golpe sem efeito, o roer e o arranhar só até 16).

### V6.4 A voz pelo genoma (a V2 dá os genes)

- **O tom** (`voz.tom`, 0,75 a 1,25 pela idade) multiplica todo som dela, com ±3% a cada vez; o tom de cada entrada do `sounds.json` vai por
  cima (de 0,68 a 1,12). O jogo prende o tom final entre 0,5 e 2 (`SoundEngine.java` l. 422-424).
- **A faixa** (`voz.faixa`: os estalos 27%, a respiração 26%, o gemido 25%, a áspera 22%) escolhe o evento da voz; **o subconjunto** dela são
  60% das entradas da faixa (o mínimo 2), pela semente; a vez escolhe no subconjunto, nunca o mesmo pedaço duas vezes seguidas. A entrada sai
  pelo 1º número do sorteio da instância do som (`SomDaCriatura.Escolha`: o `WeighedSoundEvents.getSound` sorteia a entrada por ele), e
  quantas entradas há vem do `sounds.json` carregado: com as tomadas novas, o subconjunto cresce sozinho.
- **O relógio da voz:** na ESPREITA de 160 a 300 tiques, na PROCURA de 90 a 180, na CACA de 50 a 110, ÷ o ritmo (`voz.ritmo`, 0,7 a 1,3),
  × o temperamento (a barulhenta 0,6, a corredora 0,9, a que espreita 1,2, a paciente 1,3): de 23 a 557 tiques. Achou o jogador (a fase
  passa a CACA), a voz vem em 10 a 30 tiques. As outras fases não têm a voz do relógio: têm o som delas (V6.6).
- **O alarme** (o aviso de 0,6 a 1,0 s antes do bote, o evento 102): **o da família** nas que têm o gene `timbreDaFamilia` (70,2% medido; o
  pedido: 60 a 80%; a Q27), o guincho curto do grito que o jogador aprende; **o só dela** nas outras: a entrada é o gene `alarme` (0 a 15),
  16 receitas distintas (os rosnados das tomadas ao contrário: crescem e param de golpe).
- **A silenciosa** (o temperamento, 7,9%, nunca nas noites 1 e 2): nenhum som a 8 blocos ou mais de quem ouve: nem a voz, nem os eventos,
  nem os passos. Abaixo de 8, tudo. No abrigo, desde 21/11/2026 (a revisão independente e as duas reverificações), TUDO o que ela faz soar
  também só chega a quem está a menos de 8 blocos (`VozDaCriatura.ouveNoMundo`, pelo pacote direto do `SonsDaCriatura.tocarNoMundo` e do
  `eventoNoMundo`):
  - **os sons do tocador** (o roer, o arranhar, a batida e o rangido extra da porta, a terra antes de ela sair, o cavar): o contrato
    `SonsDoAbrigo` passa QUEM faz o som (o `RoerOAbrigo` e o `PonteDaEntidade` passam a deles), e o `TocadorDoAbrigo.calada` decide por
    ela, de forma exata (a 3ª onda, 21/11/2026, o D5 e o D6). Antes, sem saber quem chamou, ele adivinhava pela geometria: a mais perto da
    célula decidia por todas (calava a comum ao lado, o N6); depois, a regra de todas na esfera de 3 blocos deixava de fora a silenciosa na
    borda da brecha de cima (os pés a 3,04 a 3,27 blocos do meio da célula, a casa de piso elevado), e a de todas a até 64 blocos do destino
    deixava a terra dela ir a 16 blocos com uma comum se enterrando perto. O som da comum sai como sempre, mesmo com a silenciosa ao lado;
  - **a porta que ela abre** (o `RoerOAbrigo.abrirAPorta`, da V4, pacote 2, o `265846a6`; com a V6 desde a 3ª onda): o mesmo estado e o mesmo
    evento de jogo do `setOpen`, e o som da porta (o mesmo do jogo, o tom de 0,9 a 1,0, na categoria dos BLOCOS como o `setOpen`, o D14) só
    a menos de 8;
  - **o bloco que ela rói** (o `RoerOAbrigo.quebrar`): o 2001 só a menos de 8, e as partículas do bloco a quem está de 8 a 64 blocos, sem o
    som (o `QuebraCalada.blocoQueQuebra`: o limite das partículas desligado, o D15; com ele, o `sendParticles` só mandava a 32);
  - **o que quebra por tabela com o bloco dela** (o `QuebraCalada.tirar`, a zona em volta do `removeBlock` e do pilar que afunda; o mixin do
    `ServerLevel.levelEvent`; a 3ª onda, o FALTA do acréscimo da porta): a outra metade da porta de ferro, a escada, a placa, o botão e a
    alavanca presos e a planta comum em cima dele (a flor, a grama, a muda, a plantação: o `BushBlock.updateShape` dá o ar no mesmo tique),
    pelo 2001 do `Level.destroyBlock`, só a menos de 8, com as partículas de 8 a 64; a moldura, o quadro e o nó da guia que ficam sem apoio
    caem na hora (o jogo os derrubava no tique deles, com o som a 16 blocos), com o item igual e o som só a menos de 8, nas mesmas condições
    do jogo (o quadro só soa com o `doEntityDrops` ligado; o pendurado que já era calado cai mudo). No pilar que afunda (a 4ª onda), a base
    tirada vai sem a procura dos pendurados: a coluna a enche de novo no mesmo tique, e o pendurado preso nela fica, no bloco que desceu, como
    no jogo; só cai o que continuou sem apoio (a moldura no lado do topo). Fica de fora o que quebra num tique depois, pelo tique agendado
    (o `updateShape` agenda, e no tique vem o `destroyBlock`, ou, no bloco que cai, o `FallingBlockEntity.fall`: ele vira a entidade que
    cai, e o som, quando há, é o do pouso; tudo fora da zona; a lista inteira da 1.20.1, a 5ª e a 6ª onda): a cana-de-açúcar, o cacto, o
    bambu já crescido, as trepadeiras-choronas, as retorcidas e as das cavernas, a alga (e o talo de alga), a planta e a flor do coro, o
    caule da plantaforma grande, o andaime, o espeleotema pontiagudo em pé e o bloco que cai; e o que se apoia neles quebra junto, no tique
    deles, também fora da zona (por exemplo, a folha da plantaforma grande em cima do caule; a tocha, a placa, o botão, a alavanca ou a
    escada presos no bloco que cai, que estouram com o som do jogo). A muda de bambu e a trepadeira comum quebram na hora e já saem caladas.
    No abrigo, raro.
  O sinal do diretor que tocaria a voz dela é da V5 (o `algumaQueSoa` a pula). Os GameTests: a mesma porta (a comum e a silenciosa) na
  `GameTestsV6`; a porta que ela abre (separada do rangido pelo tom, o D13), o bloco roído, a borda da brecha de cima, a terra com a comum se
  enterrando, a porta de ferro, o que cai por tabela (com a papoula), o pendurado que soa como no jogo e os pendurados na base do pilar na
  `GameTestsV4Abrigo` (V6.13).

### V6.5 Os passos com o material do chão

A cada passo andado no chão (o comprimento pelo andar do genoma: 0,8, 1,1 ou 1,45 bloco, o manco alternando 0,75 e 1,5; × a raiz da escala; acima de 2,5 blocos/s o passo alonga na mesma proporção, e a cadência fica em ~3 passos
por segundo: a caçada a 5 a 6 blocos/s não vira uma metralhadora de passos),
o cliente toca **o passo do MATERIAL** do bloco debaixo (o `SoundType` do bloco, o som do jogo por referência: o metal soa metal, a madeira
soa madeira; o da S0 entra sozinho quando ela der o material de cada móvel), no tom 0,74 a 0,82 (abaixo do do jogador, pelo tom dela), e,
em 3 de 4 passos, **a camada molhada dela** (o gene `voz.passo`: o molhado, o seco, o estalado). O tapete e a neve fina soam por dentro (as
tags `inside_step_sound_blocks` e `combination_step_sound_blocks`, como o jogo faz). Só até 16 blocos.

### V6.6 Os eventos e as fases

| o que | quando | o som |
|---|---|---|
| o bote | o evento 100 | o estouro das tomadas 1 e 4 |
| o grito | o evento 101 (o fogo, o sol, a barulhenta) | o grito (`Inhuman_creature_shr_#4`), 4 cortes |
| o alarme | o evento 102 (o aviso) | V6.4 |
| o levantar | o evento 103 | a subida da tomada 4 (do silêncio ao rosnado), o gemido da 2, a respiração da 4 |
| o recuo do facho | o evento 104 | o fim do grito, a respiração, a áspera |
| o golpe sem efeito | o evento 105 | o baque surdo: o golpe no aço com o passa-baixa de 450 Hz |
| o susto (a J3, 28/11/2026) | o evento 108, o susto que mata no escuro | a voz dela pela cena, no `TocadorDaCriatura` (o grito, ou o alarme da família, ou o só dela); só para a vítima, por baixo, o impacto grave e o chiado (o `susto.impacto` e o `susto.chiado`); no aviso, a respiração dela no ouvido (a `voz.respiracao`, perto) |
| a ferida | o `handleDamageEvent` do cliente (no máximo 1 a cada 8 tiques) | os estouros curtos |
| o queimar | a ferida pelo fogo | o grito no tom 0,75 a 0,8 + o chiado do fogo do jogo por referência (`entity.generic.burn`, o tom 0,7) |
| o atordoado | a fase passa a ATORDOADA | o gemido que cai (o fim da tomada 1, a 2) |
| o sair da terra | a fase passa a EMERGINDO (ou ela aparece já saindo) | o gemido baixo + a terra do jogo por referência (`block.rooted_dirt.break`, `block.gravel.break`) |
| o enterrar | a fase passa a ENTERRANDO ou SUMIDA | o gemido que cai + a terra do jogo (`block.rooted_dirt.hit`, `block.gravel.hit`) |

Depois de um evento, a voz do relógio espera ao menos 25 tiques. Nenhum som do Warden nem do sculk (o teste e o script recusam a
referência): a criatura não pode ler como "um mod do Warden".

### V6.7 As legendas vagas

Uma por som (pt_br e en_us), sem dizer o que é: "Estalos molhados", "Uma respiração que não é a sua", "Um gemido", "Algo raspa a garganta",
"Um guincho curto" (o alarme da família), "Um rosnado que cresce" (o só dela), "Algo salta", "Um grito que não é humano", "Algo se levanta",
"Algo recua, chiando", "Um baque surdo", "Carne que estala", "Algo desaba", "Algo queima e grita", "A terra se mexe", "Algo cava", "Algo se
arrasta" (os passos), "Algo rói", "Algo arranha", "Um chamado ao longe", "Algo ao longe", "Algo se aproxima", "A noite chama". O dono troca
qualquer uma numa linha do lang.

### V6.8 As fontes, os cortes e a paleta

As fontes (o zip `Sons Eleven Labs - Trailer 3.zip` do dono, só lido: o script o lê na memória, nada dele vai para o repositório), com os
prompts do `docs/video/trailer-03-fora-das-cidades.md`:

| a fonte | o que é (medido) | os cortes |
|---|---|---|
| `Horror_movie_creatur_#1` (c1) | o rosnado gutural alto, contínuo até 2,6 s, e a cauda que cai | a áspera, os estalos, o gemido que cai, o bote, o passo molhado, a camada longa |
| `#2` (c2) | o gemido grave e sonoro (a harmonicidade 0,7 a 0,9), baixo: −38 dB | o gemido, o levantar, a camada longa |
| `#3` (c3) | a respiração rouca (o centro de 1,5 a 2,6 kHz) e um rosnado no fim | a respiração, os estalos, o passo seco, o arranhar |
| `#4` (c4) | o silêncio até 0,9 s, a subida e o rosnado com ar | a áspera, a respiração, o levantar, o bote, o passo molhado |
| `Inhuman_creature_shr_#4` (g) | o grito (de 0,4 a 2,3 s, o centro de 3,1 a 3,8 kHz) com o osso estalando | o grito, o alarme da família, o recuo, o passo estalado |
| `Monster_slamming_int_#4` (p) | o golpe no aço e o raspar da cauda | o golpe sem efeito, o arranhar, o passo estalado |

Ficam de fora: as respirações (`Panicked_heavy_breat_*`: a do jogador em pânico, com os passos dele), os móveis e a porta (sons do mundo:
o S0 e o abrigo), a narração e **a música "GHOSTEMANE - BONESAW", que nunca entra** (o script recusa pelo nome e por durar mais de 10 s; o
teste confere que nenhum arquivo, nenhum crédito e nenhuma linha da lista a citam).

**Os cortes:** cada um procura o vale do som a até 40 ms do ponto pedido, perde o silêncio das pontas (40 dB abaixo do pico), ganha as
rampas (a voz 8 e 70 ms; o curto 3 e 30; o ao contrário 60 e 20), o passa-alta de 60 Hz, o filtro da camada e o nível eficaz igual (a voz
−18 dBFS, o curto −20, a longa −20; o pico ≤ −1 dBFS). **A paleta de hoje:** 77 cortes (26 da voz em 4 faixas, 16 alarmes ao contrário, 6 do
grito, 3 do bote, 13 do passo, 4 do roer, 3 do arranhar, 2 do baque, 3 longos e 1 do levantar) em 159 .ogg (as camadas), 1,9 MB, de 0,16 a
3,72 s (20/11/2026). Desde 28/11/2026 (a J3, o susto que mata no escuro), mais 8 cortes e 2 eventos, só para a vítima: os si1 a
si4 (o impacto grave, o `susto.impacto`) e os sc1 a sc4 (o chiado, o `susto.chiado`), feitos por código no lab, nunca a voz. A paleta
passa a 85 cortes, 27 eventos e 167 .ogg. A meta do pedido (40 a 80 pedaços DE VOZ distintos) vem com as tomadas do prompt (V6.11).

### V6.9 O portão da licença (a Q15)

- **A regra** (o pedido da V6, 4.7): os sons do ElevenLabs entram no jogo de teste já; **no zip publicado, só com o sim do dono**, com o
  crédito "elevenlabs.io"; sem o sim, **a reserva são gravações CC0** que o dono baixa (o freesound filtrado por CC0, conferidas uma a uma);
  **a última reserva**, os sons do jogo por referência ao evento, em outro tom, longe do Warden e do sculk.
- **Por quê:** as tomadas saíram do plano gratuito do ElevenLabs: "only for non-commercial purposes" (os termos de 09/10/2026, §1(c)); os
  termos dos efeitos sonoros pedem o plano com uso comercial para pôr o efeito num jogo e proíbem distribuí-lo como arquivo isolado ou
  biblioteca (`docs/design/estudos/alpha-jogavel/levantamento-som.md`, 5.2). O dono, 18/10/2026: o mod é "gratuito, não comercial, sem
  implicação legal". A conferir (não é FATO): se as recompensas da CurseForge contam como uso comercial. Decisão do dono.
- **O mecanismo:** a origem de cada som é DADO, na lista (`origens`: `elevenlabs`, `cc0` e `jogo`, cada uma com o `"publica"`). O
  `python lab/sons_da_criatura.py --portao` sai com 1 se algum .ogg do mod vem de origem sem o sim e diz o que fazer; o
  `lab/monta_modpack.py` o chama antes de montar o jar de envio.
- **O estado de hoje (21/11/2026): o portão está ABERTO** pelo `51d0d00c` (o P0, 20/11/2026: o `"publica": true` na origem `elevenlabs`),
  e o `--portao` sai com 0. **A Q15 está em revisão pelo dono** (a cláusula dos termos dos efeitos sonoros voltou a ele como pergunta): a
  origem `elevenlabs` e o texto da licença no `creditos.txt` ficam como estão até a resposta.
- **Trocar, sem mexer no Java:**
  - o dono diz SIM: na lista, `"publica": true` na origem `elevenlabs`; o `--portao` abre; o crédito "elevenlabs.io" já está em cada linha
    do `creditos.txt`, que viaja no `.jar`, e vai também na página da CurseForge (o texto é da P1);
  - a reserva CC0: o dono baixa os arquivos; na lista, cada fonte nova com `"origem": "cc0"`, o `arquivo`, o `autor` e a `url`; os cortes
    apontam a fonte nova; `python lab/sons_da_criatura.py --fontes PASTA`; o teste e o `--portao` conferem;
  - a última reserva: a entrada do evento troca `{"corte": ...}` por `{"jogo": "minecraft:<evento>", "tom": 0.6}` (o `sounds.json` sai com o
    `"type": "event"`); o script e o teste recusam o Warden e o sculk. Sem as camadas filtradas (o som do jogo é um só).

### V6.10 Os contratos

| a frente | o que a V6 deixa | os nomes |
|---|---|---|
| a V0 (o tronco) | os ganchos cheios | `SonsDaCriatura.registrar()`, `ambiente(c)` e `passo(c, pos, chao)` mudos, `ferida(c, fonte)` (o cliente toca), `evento(c, id)` |
| a V2 (o genoma) | lê a voz | `VozDaCriatura.de(genoma)`: o `voz.tom`, a `voz.faixa`, o `voz.ritmo`, o `voz.passo`, o `voz.timbreDaFamilia`, o `voz.alarme`; o `andar()` e a `escala()`; a silenciosa pelo `JeitoDaCaca.de(genoma)` (o mesmo do `CriaturaDoVirus.silenciosa()`) |
| a V3 (as ações) | nada novo | ela lê os mesmos eventos (`ultimoEvento()`); os sons não dependem da animação |
| a V4, pacote 1 (a caça) | os eventos 104 e 105, as fases FUGINDO e SUMIDA | V6.6 |
| a V4, pacote 2 (o abrigo) | o roer e o arranhar nossos, no servidor; os sons do abrigo com quem os faz | `SonsDaCriatura.roer(level, pos, estado, silenciosa)`, `arranhar(level, pos, estado, silenciosa)` (o 4º argumento desde 21/11/2026: o da silenciosa vai só a quem está a menos de 8 blocos); o `SonsDoAbrigo.Tocador` com a criatura que faz o som (a 3ª onda, 21/11/2026); a `QuebraCalada` para o bloco dela e o que cai com ele; a costura abaixo |
| a V5 (o diretor) | os 4 sons do diretor (a atenuação 16: o volume que ela manda já cobre a distância) | `SonsDaCriatura.evento(Som.DIRETOR_CHAMADO, Camada.LONGE)`, e o `DIRETOR_LONGE`, o `DIRETOR_AVISO`, o `DIRETOR_PRESSAGIO`; a costura abaixo |
| a S0 (o material) | o passo dela lê o `SoundType` do bloco | quando o `getSoundType(BlockState)` do `BlocoMovel` der o material, o passo dela soa certo sem mudar nada aqui |
| a S1 (o eco) | todo som dela tem posição e a atenuação linear | o Sound Physics troca a lei da distância (a referência em M'/2: o fator 2·(1 − d/M'), +6 dB em toda distância; o AL_MAX_GAIN corta o produto com o volume); a V6 desconta pela conta do núcleo, o `AtenuacaoDoJogo` (a V6.3; a 2ª onda, 21/11/2026) |
| a S2 (o vento) | — | o silêncio antes da caçada é dela (pelo `Medo`) |

**A costura com o abrigo e o diretor** (FEITA em 20/11/2026, depois do merge do 7º expresso, `394d241e`, que trouxe a V4, pacote 2, e a
V5; os contratos deles são o `SonsDoAbrigo.trocar` e o `SonsDoDiretor.definir`, e os arquivos deles não mudam). No fim do
`SonsDaCriatura.registrar()`:

```java
SonsDoDiretor.definir(SonsDoDiretor.Som.CHAMADO, evento(Som.DIRETOR_CHAMADO, Camada.LONGE));
SonsDoDiretor.definir(SonsDoDiretor.Som.LONGE, evento(Som.DIRETOR_LONGE, Camada.LONGE));
SonsDoDiretor.definir(SonsDoDiretor.Som.AVISO, evento(Som.DIRETOR_AVISO, Camada.LONGE));
SonsDoDiretor.definir(SonsDoDiretor.Som.PRESSAGIO, evento(Som.DIRETOR_PRESSAGIO, Camada.LONGE));
SonsDoAbrigo.trocar(new TocadorDoAbrigo());
```

e a classe `som/TocadorDoAbrigo` (o `roer` e o `arranhar` são os nossos, cada um com o golpe no material do bloco por baixo, o som do jogo
por referência; o resto são sons do mundo, a porta, a terra e a fogueira, os do `SonsDoAbrigo.PROVISORIO`). ⚑ A silenciosa (21/11/2026;
desde a 3ª onda da revisão, a decisão exata): o contrato passa a criatura que faz o som (o `quem`: o `RoerOAbrigo` passa a dele, o
`PonteDaEntidade` a que se enterra), e o `calada(quem)` diz se o som é da silenciosa. Se é, o roer e o arranhar (os nossos) e a batida, o
rangido, a terra e o cavar (os sons do jogo do `PROVISORIO`) saem pelo pacote direto, só a quem está a menos de 8 blocos (o
`VozDaCriatura.ouveNoMundo`, pelo `SonsDaCriatura.tocarNoMundo` e o `eventoNoMundo`); se não é, pelo `level.playSound` e o `levelEvent`
do jogo, como antes. A fogueira que apaga ou ganha lenha não é dela e fica como está (sem o `quem`). O que ela faz soar no abrigo fora do
tocador segue a mesma regra, no `RoerOAbrigo` (do mesmo pacote desde a 3ª onda): a porta que ela abre e o bloco que ela rói só a menos de
8 blocos, e o que quebra por tabela com o bloco dela pela `som/QuebraCalada` (a V6.4). A classe, resumida (a inteira em
`som/TocadorDoAbrigo.java`):

```java
final class TocadorDoAbrigo implements SonsDoAbrigo.Tocador {
	private static final SonsDoAbrigo.Tocador MUNDO = SonsDoAbrigo.PROVISORIO;
	static boolean calada(@Nullable CriaturaDoVirus quem) { return quem != null && quem.silenciosa(); } // quem faz o som decide
	@Override public void roer(Level l, BlockPos p, BlockState e, CriaturaDoVirus quem) { SonsDaCriatura.roer(l, p, e, calada(quem)); }
	@Override public void arranhar(Level l, BlockPos p, BlockState e, CriaturaDoVirus quem) { SonsDaCriatura.arranhar(l, p, e, calada(quem)); }
	@Override public void bater(Level l, BlockPos p, BlockState e, CriaturaDoVirus quem) {
		if (calada(quem)) { // a batida do jogo, pelo pacote direto, só a menos de 8 blocos
			SonsDaCriatura.eventoNoMundo(l, TempoDeRoer.portaDeMadeira(e) ? LevelEvent.SOUND_ZOMBIE_WOODEN_DOOR
					: LevelEvent.SOUND_ZOMBIE_IRON_DOOR, p, 0, true);
		} else {
			MUNDO.bater(l, p, e, quem);
		}
	}
	// o rangido, a terra e o cavar, do mesmo jeito: calados, o som do jogo pelo SonsDaCriatura.tocarNoMundo(..., true); senão, o MUNDO
	@Override public void apagar(Level l, BlockPos p) { MUNDO.apagar(l, p); }
	@Override public void lenha(Level l, BlockPos p) { MUNDO.lenha(l, p); }
}
```

O compilador conferiu: com o main de `394d241e`, o `:criaturas:compileClientJava :criaturas:test` deu 108 de 108 nas 19 classes, e o `SaisTest` e o
`RoteiroTest` do dev ficaram verdes (a vaga leve, 12:35 e 12:40). Com a costura, o diretor deixa de escrever "(mudo até a V6)" no
registro da noite: o chamado, o aviso, o som longe e o presságio tocam os nossos.

### V6.11 O prompt de mais tomadas (para o dono)

No ElevenLabs, a ferramenta **Sound Effects** (não a de voz), a duração escrita à mão (a de cada prompt), a "prompt influence" em ~0,6, sem
o laço. Cada geração dá 4 variações: baixe TODAS (o MP3), ponha num zip só e mande. Com os 10 prompts, ~40 tomadas, ~80 pedaços: a paleta
do pedido. O que fica valendo é o que o dono ouvir e aprovar; o agente escolhe pela medida (o nível, a duração, o silêncio).

1. "Horror creature: rapid wet clicking and cracking from deep inside a broken throat, slimy, close, no voice, no music, 2 seconds"
2. "Inhuman creature breathing right next to the listener: slow, wet, rattling breaths through a ruined throat, very close, no music, 4 seconds"
3. "Horror creature sudden short alarm call: a sharp rising screech with a wet click at the end, as if it just found its prey, close, no music, 1 second"
4. "Horror creature collapsing, stunned: a falling wet groan that fades into weak twitching clicks, close, no music, 3 seconds"
5. "Horror creature getting back up: bones cracking back into place and a low guttural growl rising, close, no music, 2 seconds"
6. "Horror creature claws slowly scraping on a concrete wall and a metal door, close, no music, 3 seconds"
7. "Horror creature gnawing and chewing on a wooden door: wet bites and splintering wood, close, no music, 3 seconds"
8. "Distant inhuman creature call echoing across an empty ruined city at night, far away, long, mournful and twisted, no music, 5 seconds"
9. "Many-limbed horror creature crawling fast on concrete: wet slapping steps and dragging flesh, close, no music, 3 seconds"
10. "Horror creature low twisted moan, inhuman and slow, wet, close and unsettling, no music, 4 seconds"

A licença é a mesma (o plano gratuito: V6.9). Se o dono gerar num plano pago, essas tomadas ganham a origem própria na lista.

### V6.12 Como rodar

- `python lab/sons_da_criatura.py` (gera tudo, ~10 s; `--prancha X.png`, `--kit PASTA`, `--fontes PASTA`, `--zip ZIP`) e
  `python lab/sons_da_criatura.py --portao`.
- O teste: `gradlew.bat :criaturas:test --tests com.devilsden.criaturas.SonsDaCriaturaTest` (e `:criaturas:compileClientJava`, o cliente).
- Os GameTests (o som do abrigo da silenciosa): `gradlew.bat :dev:runGametest`, no trem, com a `GameTestsV6` no `fabric-gametest` do dev
  (o integrador a põe; a família dev-gt-v6 é da V6) e os da silenciosa na `GameTestsV4Abrigo` (a família dev-gt-v4-abrigo, com a V6 desde
  a 3ª onda); no cliente de teste, o roteiro `alpha-aa-v6c` (o `/test runall GameTestsV4Abrigo`; o resultado no log).
- No jogo de teste, cada toque escreve a linha `[som]` no log (o som, o porquê, a camada, a distância, o volume, o tom, a entrada, a
  semente, a fase; o passo com o bloco e o som do material): só com o mod do dev carregado.

### V6.13 O que o medido mostrou (20/11/2026)

| a prova | o medido |
|---|---|
| o script (`python lab/sons_da_criatura.py`, ~10 s) | 159 .ogg em 77 cortes e 25 eventos, 1,9 MB; de 0,16 a 3,72 s; o nível eficaz de −23 a −18 dBFS (a voz −18, o curto −20, as camadas médio −19,5 e longe −21), o pico ≤ −1 dBFS; rodar de novo dá os mesmos bytes (o md5 da pasta igual nas duas rodadas); a prancha dos espectrogramas em `v6-espectrogramas.jpg` (nesta pasta, `docs/design/estudos/alpha-jogavel/`): a camada longe sem o agudo |
| o `--portao` | sai com 1: "PORTÃO FECHADO: 159 .ogg de origem sem o sim do dono para o zip publicado (elevenlabs; a Q15)" |
| o `--portao` desde o `51d0d00c` (o P0, 20/11/2026; conferido em 21/11/2026) | sai com 0: o portão aberto (a origem `elevenlabs` com o `"publica": true`); a Q15 em revisão pelo dono |
| os consertos da revisão independente (21/11/2026, o ramo `alpha-aa-v6`) | o `RevisaoDosSonsTest`: os 4 testes (a silenciosa no abrigo, o Sound Physics, o portão no doc 23, a lista-v6) FALHAM no código de antes (`e1311927`, o esqueleto da API no comportamento de antes) e passam no conserto; o `:criaturas:compileClientJava :criaturas:test` inteiro, 127 de 127 nas 24 classes (a vaga leve, 03:16) |
| o WAV do jogo com e sem o Sound Physics (o roteiro `alpha-aa-v6`, a voz da 20261143 a 8, 16, 32 e 64 blocos, só os hostis; 21/11/2026, das 08:40 às 08:48, a máquina sozinha; o código de `fe79cbc6`, com o "[som] o Sound Physics Remastered no jogo ... (o fator 1.00)" no log) | sem o mod: −32,2, −38,7, −45,1 e −50,1 dBFS ativos; com o mod: −29,7, −36,2, −42,6 e −50,1. Os 6 dB de antes do conserto sumiram, mas sobravam +2,5 dB a 8, 16 e 32 blocos e 0 a 64: exatamente 20·log10(1,33), o fator 2·(1 − d/M) onde ele passa de 1 (8 no alcance 24, 16 no 48, 32 no 96; a 64 no 96 ele é 0,67). A conta cortava o fator em 1 antes do volume; o jogo corta o produto. Corrigido no núcleo (`AtenuacaoDoJogo`: o fator só cortado em 0 e o `nivelQueSai`), com o teste `oQueOWavMediu`. A rodada de confirmação, com o mod e o código corrigido (o `19d3df6c`, com o `676f7e65`; 21/11/2026, das 17:05 às 17:09, a máquina sozinha; o "[som] o Sound Physics Remastered no jogo ... (o fator 1.00)" no log; a voz a 8 blocos tocada com o volume 0,42, a conta 0,563 ÷ 1,333): −32,2, −38,7, −45,1 e −50,1 dBFS ativos, os MESMOS de sem o mod, em todos os quatro (0,0 dB; antes do conserto, +2,5 a 8, 16 e 32) |
| o N6, a silenciosa e a comum na mesma porta (a 2ª onda, 21/11/2026, o ramo `alpha-aa-v6b`) | o teste da regra (`RevisaoDosSonsTest.aSilenciosaNaoCalaAComumNaMesmaPorta`) FALHA na regra de antes (`6f46c6a7`: "a silenciosa mais perto e a comum na mesma porta: o som sai ==> expected false but was true") e passa no `0fb1d869`; o GameTest do caminho inteiro (`GameTestsV6.aSilenciosaNaPortaSoChegaAQuemEstaPerto`: do contrato ao pacote, com 2 jogadores de teste a 5 e a 12 blocos) compila; roda no trem do 18º expresso |
| o teste (`:criaturas:compileClientJava :criaturas:test --tests com.devilsden.criaturas.SonsDaCriaturaTest`, a vaga leve, 20/11/2026 08:29) | 6 de 6 verdes: 159 .ogg mono de 44,1 kHz, cada um com a linha de crédito e o "elevenlabs.io"; as 3 longas ≤ 4,0 s, as outras ≤ 2,0 s; nenhum arquivo, crédito ou linha da lista com a música do trailer; o `sounds.json`, o catálogo do Java e a lista do lab com os mesmos 46 eventos (25 sons × as camadas); as camadas de cada som com os mesmos cortes na mesma ordem; as 25 legendas nas duas línguas; em 10.000 genomas, **o timbre da família 70,2%** (a fatia: 60 a 80%), **a silenciosa 7,9%**, as faixas 26,5/26,2/25,7/21,7%, os passos 40,1/29,8/30,1%, o intervalo de 23 a 549 tiques, nenhum pedaço em mais de 75% das criaturas da faixa, os 16 alarmes só dela distintos; as camadas trocam a 16 e a 32 blocos sem pulo (≤ 1,5 dB) e o nível sempre cai |
| a curva (o nível que sai, em relação ao de 4 blocos) | 5 blocos −2,0 dB; 10, −6,6; 16, −10,0 (a troca para o médio); 32, −15,0 (a troca para o longe); 60, −19,5; 90, −24,1; a 95, nada |
| a compilação e a suíte | o comum e o cliente da V6 compilam (o `:criaturas:compileClientJava`); o `:criaturas:test` inteiro, 65 de 65 nas 12 classes (a vaga leve, 08:37, e de novo às 12:18, depois do `creditos.txt` em minúsculas e dos merges: os da V0, da V2, da V4, pacote 1, e os 6 da V6); o `SaisTest` (os sais `0xA1FA_0600L` a `0604L` sem dono repetido) e o `RoteiroTest` (10 de 10: o `alpha-v6.txt` se lê) do dev, verdes (08:44); de novo depois do merge do main (o 4º expresso) e do `alpha-e1p2` (o `volume` e o `gravar_som` do roteiro): o `SaisTest` e o `RoteiroTest` 22 de 22 (10:34) |
| o kit de escuta do dono (fora do Git: `C:\Users\pedro\.devilsden-build\kit-escuta\V6\`) | 41 faixas, 1,5 MB: cada evento na camada perto (a voz e o grito também no médio e no longe; os do diretor), e 6 criaturas, cada uma com as 6 primeiras vozes do subconjunto dela no tom dela e o alarme no fim; o `LEIA.txt` diz o que ouvir |

**A rodada 1** (o roteiro `alpha-v6`, o mundo `teste_alpha_v6`, a semente 20261003, 20/11/2026 das 10:52 às 10:58, com a máquina sozinha e
o escritor "wave": "criando o mundo" no log) — o que o LOG provou (as 119 linhas `[som]`: 71 toques e 48 passos):

| a prova | o medido |
|---|---|
| a voz pela distância (a mesma criatura, 20261143, sem IA, na fase da caça) | a 5 blocos, a camada perto, o volume 1,00; a 15, perto, 0,89; a 30, o médio, 0,50; a 60, o longe, 0,28; 6 vozes em cada janela de 24 s, as entradas 4, 5, 2, 4, 2 e 1 do subconjunto dela (nunca a mesma duas vezes seguidas), o tom de 0,85 a 0,88 |
| a silenciosa (20261170) | a 12 blocos, NENHUM toque em 18 s; a 5 blocos, a voz |
| os passos | 48: no ferro 21, nas tábuas 10, na pedra 9 e na areia queimada do Ermo 8 (o som do material de cada bloco), com a camada molhada em 35 (73%; a regra: 3 de 4) |
| os eventos | o alarme da família 2 e o só dela (o 2, da 20261131) 1; o bote 3; o grito 4; o levantar 1; o golpe sem efeito 1; a ferida 4; o queimar 5; o atordoado 2; o enterrar 2; o sair da terra 1 |
| os erros | nenhum "Failed to load model" nem "Invalid rotation"; nenhum som nosso faltando; o único erro de recurso era o nome `CREDITOS.txt` em maiúsculas ("Invalid path in mod resource-pack": o pacote de recursos só aceita minúsculas), consertado para `creditos.txt` |
| o WAV | NÃO vale para o nível: a música do jogo tocou por cima de tudo (o piano, com os picos em 330, 370, 392, 440 e 494 Hz em todas as janelas; o volume 0 só calava o vento e o tempo). A rodada 2 cala todas as categorias menos a dos hostis |

**A rodada 2** (o mesmo roteiro com todas as categorias caladas menos a dos hostis, 20/11/2026 das 12:04 às 12:11, a máquina sozinha e o
escritor "wave"; os trechos medidos pelo `python lab/analisa_som.py tudo <BD>/run/saida`; o log, 65 toques e 32 passos, repetiu a rodada 1):

| o trecho (o `gravar_som`) | o medido no WAV do jogo |
|---|---|
| sem criatura (6 s) | −99,3 dBFS: o silêncio digital (nada mais toca) |
| a voz a 5 blocos (perto) | o nível ativo −29,3 dBFS, o pico −10,0; o centroide 1.289 Hz; 6 eventos (as 6 vozes do log) |
| a 15 blocos (perto) | −36,7 dBFS (−7,4 dB; a curva pede −7,5), o pico −17,4; o centroide 1.294 Hz |
| a 30 blocos (médio) | −43,2 dBFS (−13,9 dB; a curva, −13,0), o pico −24,1; o centroide 1.141 Hz |
| a 60 blocos (longe) | −49,6 dBFS (−20,3 dB; a curva, −18,1, mais os −3 dB e o grave só da camada longe), o pico −31,0; o centroide **846 Hz** (o agudo foi embora) |
| a silenciosa a 12 blocos | **−99,3 dBFS: nada** (0 eventos) |
| a silenciosa a 5 blocos | −29,5 dBFS ativo, o pico −8,2; 4 eventos |
| a caça no ferro | o centroide **1.738 Hz** (o pico −7,8): os passos no metal são mais claros |
| a caça nas tábuas | o centroide **1.016 Hz** (o pico −7,8): os da madeira, mais surdos |
| os eventos; o grande e o fogo | 9 e 8 eventos; o centroide do fogo 3.878 Hz (o grito e o chiado) |

A prancha: `docs/design/estudos/alpha-jogavel/v6-rodada-2.png` (os 6 trechos, de 0 a 8 kHz). O kit de escuta do dono com o som do JOGO (os
10 trechos, os WAV e os espectrogramas, com o `OUVIR.txt`): `C:\Users\pedro\.devilsden-build\kit-escuta\V6-jogo\` (fora do Git).
O eco (dentro e fora de casa) não está aqui: é da S1, e o jogo de teste não tem o Sound Physics.

## O eco (a S1)

O pedido do dono, de 19/11/2026 ([[../design/03-alpha-jogavel]], `:84-86`): "dentro de um espaço fechado, o barulho dos seus passos faz
eco, e o barulho da criatura exibindo algum som também faz eco. Tem essa questão da reverberação". A S1 o faz com um mod de fora, o
**Sound Physics Remastered** (a ficha: [[../modpack/sound-physics-remastered]]), com o preset nosso; nenhum código nosso muda. O
pedido é `pedidos/S1.md`; a lista, `lista-s1.md`. Tudo além das palavras do dono é **PROPOSTA do agente**.

**Em resumo (20/11/2026):** com o mod, todo lugar fechado tem eco e o ar livre não (o EDT de um estalo de 0,07 a 1,2 s dentro, no padrão, contra
0,031 s fora; sem o mod, todo lugar soa igual ao ar livre); os passos e a voz da criatura ganham a cauda da sala; o custo no FPS é
nenhum no dispositivo de som de verdade; o preset "padrão" vai ao pack com as 15 linhas por tag dos materiais da S0; o kit dos 3
presets está com o dono (Q38); o Presence Footsteps fica fora (Q40: soma o passo dele ao da criatura).

### S1.1 Por que o jogo não tinha eco (FATO)

O 1.20.1 não usa o EFX do OpenAL (0 ocorrências de `EXTEfx`): o som só cai com a distância, em linha reta (`Channel.java` l. 113-118). A sala
fechada soa igual ao ar livre. O Sound Physics liga o EFX: 4 slots de reverberação (do curto ao longo) e os filtros passa-baixa, e acha,
por raios que saem de cada som (32 raios, 4 rebatidas), quanto de cada slot o som recebe, o quanto ele chega abafado pelos blocos no meio
do caminho e de onde ele parece vir.

### S1.2 O mod no jogo de teste (a chave `-Pdevilsden.som`)

    gradlew.bat :dev:runClient -Pdevilsden.som                 o 1.5.1 (o principal)
    gradlew.bat :dev:runClient -Pdevilsden.som=1.4.10          a reserva
    gradlew.bat :dev:runClient -Pdevilsden.som=1.5.1,passos    e o Presence Footsteps (só o teste da S1)

- O bloco "a S1" no fim do `mods/dev/build.gradle`: o `modLocalRuntime files(...)` do jar do cache dos mods de fora
  (`C:\Users\pedro\.devilsden-build\cache-mods\`, o `manifesto.json` com o sha512; a variável DEVILSDEN_CACHE_MODS troca a pasta). Nada se
  baixa: o build segue `--offline`. Sem a chave, nada muda. O jar falta, o Gradle para com "a S1: falta ... no cache".
- O `rodada_em.sh` passa a chave ao Gradle (o B0): `bash rodada_em.sh <worktree> <BD> -Pdevilsden.som <roteiro>`.
- **A config no jogo de teste** é a do `run/config/sound_physics_remastered/` da pasta de build (a `DEVILSDEN_BUILD`): o mod não lê o
  `pack/`. Desde 21/11/2026 (o A-03 da AA-1a; feito pela V6), o build a põe sozinho, com a chave: antes de o cliente abrir, o
  `:dev:runClient` faz o que o YOSBR faz no jogador, copiando do `pack/config/yosbr/config/sound_physics_remastered/` o arquivo que falta, e
  troca o que o mod escreveu sozinho numa rodada de antes (o que não tem as 15 tags de material e o preset tem). O arquivo com as tags fica
  (o kit da S1, trocado entre as aberturas). A prova no log do jogo: "[som] o Sound Physics Remastered no jogo: ... (o fator 1.00); o preset
  do Devils Den: 15 tags de material na refletividade e 15 na oclusão" (sem o preset: 0 e 0, com o aviso). Antes, as rodadas com a chave que
  não copiavam à mão rodavam sem as tags: o eco dos nossos blocos no padrão do mod (0,5 e 1,0). O `soundphysics.properties` do preset tem os
  padrões do mod, os mesmos que ele escreve sozinho (conferido no da rodada do WAV das 17:05: os mesmos valores): a lei da distância, o
  reverb e os raios não mudavam.

### S1.3 O preset do Devils Den (`pack/config/yosbr/config/sound_physics_remastered/`)

O Sound Physics lê o arquivo, junta os padrões que faltam e o reescreve inteiro, em ordem e com os comentários dele (o
`BlockSoundConfigBase.load` e o `saveSync` do 1.5.1, lidos no jar; sem data no arquivo). **O preset que vai ao pack é o arquivo como o mod
o reescreve** (copiado do `run/config` depois do ensaio): a 1ª abertura do jogador não muda nada nele.

| o arquivo | o que tem |
|---|---|
| `soundphysics.properties` | os padrões do mod, todos à vista: o `reverb_gain` 1,0 ("padrão", a Q38), os 32 raios e as 4 rebatidas, o `evaluate_ambient_sounds` falso (os fundos `ambient.*` da S2 ficam sem o eco), o `level_clone_range` 4, o `performance_logging` desligado |
| `reflectivity.properties` | os padrões por SoundType e as 15 linhas por tag (a tabela abaixo) |
| `occlusion.properties` | o mesmo, com a oclusão |
| `sound_rates.properties` | **não vai:** nada a mudar (a linha `tempestade.rajada=0` do plano perdeu o sentido: a S2 toca a rajada nova na abertura); o mod o escreve inteiro na 1ª abertura (1.530 linhas, uma por evento de som; os 50 nossos em -1, sem limite; o trovão, a chuva e os chifres de cabra do jogo em 0) |

**As linhas por tag** (as 15 tags `#devilsden_nucleo:som/*` da S0: 555 blocos nos três mods). O mod procura o id do bloco, depois a tag,
depois o SoundType e por fim o padrão (0,5 e 1,0): a tag vale sobre o SoundType. O SoundType nosso (o vidro, o plástico, o papel, a
borracha, o saco) não tem nome no mapa do mod e cairia no padrão sem a linha. **O bloco que está em mais de uma tag** (46 dos 555: o
móvel que muda de material com o estado) fica com a 1ª em ordem alfabética (o mapa das tags é ordenado pela linha:
`BlockDefinition.compareTo`): o chapa + o plástico fica chapa, o metal miúdo + o plástico fica metal miúdo.

| tag | blocos | o SoundType (S0) | o mod daria | refletividade | oclusão | por quê |
|---|---|---|---|---|---|---|
| `som/aco_pesado` | 36 | NETHERITE_BLOCK | 1,5 e 1,0 | 1,5 | 1,0 | o aço grosso reflete como a pedra (o valor do mod) |
| `som/chapa` | 181 | COPPER | 1,25 e 1,0 | 1,25 | 1,0 | a chapa reflete como o metal do mod |
| `som/grade` | 11 | CHAIN | 0,5 e 0 | 0,3 | 0 | vazada: reflete pouco e não abafa |
| `som/metal_miudo` | 26 | LANTERN | 0,5 e 1,0 | 0,75 | 0,5 | metal, mas pequeno |
| `som/madeira` | 55 | WOOD | 0,4 e 1,0 | 0,4 | 1,0 | o valor do mod |
| `som/madeira_leve` | 8 | BAMBOO_WOOD | 0,5 e 1,0 | 0,4 | 0,75 | madeira fina |
| `som/madeira_velha` | 4 | NETHER_WOOD | 0,5 e 1,0 | 0,3 | 0,8 | a madeira podre de 200 anos é porosa |
| `som/tecido` | 58 | WOOL | 0,1 e 1,5 | 0,1 | 1,5 | o estofado (o valor da lã no mod) |
| `som/ceramica` | 9 | DECORATED_POT | 0,5 e 1,0 | 1,0 | 1,0 | a louça é dura (a pesquisa, §3.9) |
| `som/vidro` | 17 | o nosso | 0,5 e 1,0 | 0,75 | 0,1 | o vidro do mod (GLASS) |
| `som/plastico` | 77 | o nosso | 0,5 e 1,0 | 0,4 | 0,5 | a pesquisa, §3.9 |
| `som/papel` | 28 | o nosso | 0,5 e 1,0 | 0,2 | 0,3 | a pesquisa, §3.9 |
| `som/borracha` | 12 | o nosso | 0,5 e 1,0 | 0,15 | 0,8 | a pesquisa, §3.9 |
| `som/saco` | 11 | o nosso | 0,5 e 1,0 | 0,2 | 1,25 | o saco de lixo e a sacola (os 7 blocos que só estão nesta tag; o saco de areia é tecido, e o de cimento, papel): macios e leves, refletem pouco e abafam como a lã, um pouco menos (PROPOSTA a ouvir). São blocos de forma parcial: o mod multiplica a oclusão deles pelo `non_full_block_occlusion_factor` 0,25 (~0,31 por bloco, menos que a parede de concreto, 1,0). Os outros 4 da tag estão em mais de uma e ficam com a 1ª em ordem alfabética: a caixa de papelão com o papel; o fardo de reciclável, a lixeira de coleta seletiva e os produtos no chão com a chapa (a reverificação, 21/11/2026) |
| `som/entulho` | 80 | STONE | 1,5 e 1,0 | 1,5 | 1,0 | o concreto, o asfalto e o entulho refletem como a pedra |

(As contagens de blocos somam 613 linhas de tag: os 46 blocos de mais de um material contam em cada.)

### S1.4 O que o mod pula, e o efeito no nosso som (FATO, lido no jar do 1.5.1)

- **Os fundos `ambient.*`:** o padrão `^[a-zA-Z0-9_\-\.]+:ambient\..*$` no id do evento, com o `evaluate_ambient_sounds` falso: a cama do
  vento, a gêmea de dentro e o assobio da S2 ficam como a S2 os fez. O log do `performance_logging` diz "Evaluated environment" também
  para eles: a linha sai antes da conta, e o pulo é dentro dela (o `evaluateEnvironment` volta ao ambiente padrão).
- **Processa:** os passos do jogador e da criatura, a voz dela, as rajadas novas da S2 (sem o `ambient.`: o abafado e o eco na abertura),
  o `ruina.humor` e os sons dos blocos.
- **O volume 0 de uma categoria** faz o JOGO não tocar o som (`SoundEngine.java` l. 344-345: "Skipped playing sound ..., volume was zero"): o mod nem o vê. Por isso as medidas do eco desligam o vento e o clima com o `volume`, e as do custo, não.

### S1.5 O ensaio (20/11/2026, 16:33 a 16:42; o roteiro `alpha-s1-ensaio`)

O jogo de teste com o 1.5.1 e o preset, o WAV do jogo (o `som_wav.sh`) e a máquina sozinha; o mundo `teste_alpha_s1_ensaio`, a semente
20261003, a tela cheia de 1.920 × 1.200 (as opções do FPS de base).

- **O mod no dev:** "Loading 69 mods" com o `sound_physics_remastered 1.20.1-1.5.1`; "OpenAL initialized on device Wave File Writer";
  "EFX Extension recognized", "Max auxiliary sends: 4", os 4 slots e "EFX ready" (o EFX funciona no escritor "wave": o eco vai ao WAV).
  **Nenhum** "Mixin apply failed", "InvalidInjectionException" nem exceção do mod; nenhum "Block definition ... not found" nem "Failed to
  parse" (as 15 linhas por tag leram).
- **O custo por som** (o `performance_logging`): 159 sons, a mediana 1,30 ms, a média 1,77, o p95 2,77, o pior 30,3 ms (o 1º, com o Java
  ainda frio); a cópia do mundo ("Level Caching"), 0,08 ms em média. A conta corre na linha do som, fora da linha do desenho.
- **O RT60 do chimbal** (o `analisa_som.py rt60`; o vento e o clima desligados; a faixa de 68 a 81 dB):

  | o lugar | o EDT | o T20 | |
  |---|---|---|---|
  | o ar livre (o ermo, (289, 338)) | 0,031 s | 0,078 s | o chimbal seco |
  | o quarto (o prédio em (-2711, -4643), 23 células, aberto de um lado) | 1,011 s | 2,829 s | |
  | a igreja (em (-2762, -4663), 79 células, de madeira) | 0,074 s | 0,214 s | a madeira absorve: a refletividade 0,4 contra os 1,5 da pedra |
  | o túnel do metrô (o terceiro trilho em (-2716,5; 54; -4639,5)) | 1,057 s | 2,859 s | |
  | a sala de prova de pedra (9 × 6 × 9) | 1,194 s | 3,009 s | |
  | o galpão de prova de pedra (31 × 12 × 31) | 0,757 s | 3,518 s | a sala grande, a cauda mais longa |

  O rojão no ar livre tem a cauda dele (o EDT 1,25 s); dentro, a 3 s do chimbal, ele caía na cauda da sala (a análise junta os dois):
  a medida passou a 5 s entre os estalos. **Nos 5 passos tocados** (0,5 s um do outro), fora saem 3 eventos com a cauda de ~0,6 s (a do
  próprio arquivo); dentro, a cauda enche o vão e os 5 viram 1 só (o T20 de 2,1 a 3,1 s). **A criatura** (a voz `criatura.voz.aspera`,
  de 1 a 2 s) toca dentro e fora, e o mod a avalia em ~1 ms; o RT60 de um som longo não é o da sala (a própria voz dura): o que prova é o
  ouvido e o espectrograma (o kit).
- **A rota:** a rua N-S em x = -2713,9 está livre de z = -4654 a -4594 (29,5 blocos em ~8 s para cada lado); para o leste e o oeste o
  jogador para na calçada. No túnel, 6 blocos livres para o oeste (para a 6,2 blocos).

### S1.6 A prova do eco: o RT60 com e sem o mod (20/11/2026, o roteiro `alpha-s1-medida`)

O mesmo roteiro duas vezes, num mundo novo cada (`teste_alpha_s1_medida`, a semente 20261003), com o WAV do jogo e a máquina sozinha: com
o mod e o preset (17:25 a 17:47) e sem ele (17:47 a 18:09). Em cada lugar: 3 chimbais e o rojão, 5 s um do outro (o vento, o clima e a
música desligados); 5 passos de pedra tocados; a criatura parada (`NoAI`, a semente 20261143, a fase CACA) a poucos blocos; o jogador
andando de verdade. Os lugares que o jogo acha: o quarto, a igreja e o mercado mais perto da avenida (`/dd decoracao ir`), o túnel do
metrô, o ar livre do ermo e as duas salas de prova de pedra feitas ali (o `fill ... hollow`).

**O RT60 dos chimbais** (a mediana dos 3; o `analisa_som.py rt60`, a integral de Schroeder; a faixa de 68 a 81 dB):

| o lugar | SEM o mod: o EDT e o T20 | COM o mod: o EDT e o T20 |
|---|---|---|
| o ar livre | 0,031 e 0,079 s | 0,031 e 0,078 s |
| o quarto | 0,031 e 0,079 s | **1,011 e 2,829 s** |
| a igreja | 0,031 e 0,079 s | **0,074 e 0,214 s** (a madeira absorve) |
| o mercado | 0,031 e 0,079 s | **0,418 e 2,920 s** |
| o túnel do metrô | 0,031 e 0,079 s | **1,156 e 3,000 s** |
| a sala de pedra (9 × 6 × 9) | 0,031 e 0,079 s | **1,194 e 3,008 s** |
| o galpão de pedra (31 × 12 × 31) | 0,031 e 0,079 s | **0,757 e 3,524 s** |

- **Sem o mod, todo lugar soa igual ao ar livre** (o chimbal seco, os mesmos 0,031 e 0,079 s): o jogo puro não tem eco. **Com o mod, todo
  lugar fechado tem a cauda maior que a do ar livre**, e o ar livre não muda. O critério da lista passa nos 6 lugares fechados; a igreja
  é a de cauda curta (2,4 vezes o EDT do ar livre; 2,7 vezes o T20).
- **Os passos tocados:** sem o mod, 3 a 5 eventos separados por trecho, com a cauda de 0,6 a 0,7 s (a do próprio arquivo); com o mod, nos
  lugares fechados a cauda enche o vão de 0,5 s e os 5 passos viram 1 evento só (o T20 de 2,2 a 3,0 s; na igreja, curto).
- **A criatura:** sem o mod, a voz dela sai igual em todo lugar (a mesma semente: o EDT 4,59 e o T20 1,67 s em todos); com o mod, o T20
  dela dentro vai a 2,0 a 3,1 s (o ar livre segue em 1,67). A voz é longa: o número é a cauda da voz mais a da sala.
- **O jogador andando** (o `andar`): o mesmo desenho; o ouvido do dono decide (o kit).
- A prancha dos espectrogramas (sem o mod à esquerda, com ele à direita; os 7 lugares):
  `docs/design/estudos/alpha-jogavel/s1-eco-com-e-sem.jpg`.

### S1.7 Os 3 presets (Q38: "sutil", "padrão" ou "catedral") e o kit de escuta

O mesmo trecho (o roteiro `alpha-s1-kit`, o mesmo do fim do `alpha-s1-medida`) com o `reverb_gain` 0,7 (sutil, 18:37), 1,0 (padrão: o
da medida com o mod) e 1,4 (catedral, 18:46); o preset é trocado no `run/config` fora do jogo, entre as aberturas. **O padrão vale até a
resposta do dono.**

| o lugar | sem o mod | sutil (0,7) | padrão (1,0) | catedral (1,4) |
|---|---|---|---|---|
| o ar livre | 0,031 / 0,079 | 0,031 / 0,079 | 0,031 / 0,078 | 0,031 / 0,078 |
| o quarto | 0,031 / 0,079 | 0,445 / 2,603 | 1,011 / 2,829 | 1,309 / 3,012 |
| a igreja | 0,031 / 0,079 | 0,047 / 0,140 | 0,074 / 0,214 | 0,091 / 0,292 |
| o mercado | 0,031 / 0,079 | 0,111 / 2,569 | 0,418 / 2,920 | 0,817 / 3,105 |
| o túnel do metrô | 0,031 / 0,079 | 0,620 / 2,805 | 1,156 / 3,000 | 1,478 / 3,156 |
| a sala de pedra | 0,031 / 0,079 | 0,647 / 2,812 | 1,194 / 3,008 | 1,523 / 3,165 |
| o galpão de pedra | 0,031 / 0,079 | 0,100 / 3,402 | 0,757 / 3,524 | 1,546 / 3,603 |

(O EDT / o T20 dos chimbais, em segundos.) **O `reverb_gain` muda o VOLUME da cauda, não o tempo dela:** o EDT (o começo da queda, onde
o som direto pesa) cresce do sutil ao catedral em todo lugar fechado; o T20 (o fim da cauda) fica perto de 2,6 a 3,6 s nos três, porque
o tempo de cada slot de reverberação é do mod. Para uma cauda mais curta, o caminho seria a refletividade (as linhas por tag e o
`default_block_reflectivity`) ou o `reverb_distance`, não o ganho (PROPOSTA: inferido do código, não medido).

**O kit de escuta** (fora do OneDrive, para o dono ouvir de fone): `C:\Users\pedro\.devilsden-build\kit-escuta\S1\` (o
`analisa_som.py kit`): os WAV e os espectrogramas numerados e o `OUVIR.txt`; o ar livre de referência e, para o quarto (os estalos e o
jogador andando), o túnel do metrô (a criatura) e o galpão (o jogador andando), a ordem sem o eco, sutil, padrão e catedral.

### S1.8 O custo no FPS

**A rota** (o roteiro `alpha-s1-custo`, a parte do FPS do `alpha-s1-medida`): o `medir_fps 300` livre (sem o VSync e sem o teto, a
interface escondida) andando a rua N-S da avenida do FPS de base em x = -2713,9 (as pernas para o norte chegam em ~8 s; as para o sul param
na calçada em z = -4623,9: a mesma coisa nas duas rodadas, o mundo é o mesmo) e, no túnel do metrô, as idas e voltas de 5 blocos. O som
ligado (o vento, os passos; a música desligada). A mesma tela cheia de 1.920 × 1.200, 12 chunks, o Detalhado.

**O 1º par, com o escritor wave** (o WAV do jogo, como as medidas do som; 18:09 a 18:37, a máquina sozinha): ⚠ **não vale como o custo do jogador** (abaixo).

| | com o mod | sem o mod | a perda |
|---|---|---|---|
| a avenida: o FPS médio | 44,7 (a mediana 21,73 ms) | 57,6 (16,81 ms) | **22%** |
| o túnel do metrô: o FPS médio | 40,0 (24,00 ms) | 54,0 (17,68 ms) | **26%** |

- A perda é a mesma em cada janela de 30 s (a avenida: 43,6 a 45,7 com, 56,4 a 59,1 sem): não é ruído nem um pedaço ruim; a distribuição
  inteira anda (o p5 de 14,7 para 18,4 ms, o p95 de 21,4 para 28,2 ms). A placa gasta o mesmo (~10 ms por quadro nos dois): o que cresce
  é o lado da CPU.
- **O que o mod mede de si** é pouco: a conta de cada som 0,72 ms em média, na linha do som ("Sound engine"), ~1,2 som por segundo; a
  cópia do mundo ("Level Caching"), 0,077 ms ~1 vez por segundo na linha do desenho. O custo que aparece no quadro não está no que o
  `performance_logging` conta.
- ⚠ **A 1ª medida do par (o `alpha-s1-medida`) não vale para o custo:** a rodada sem o mod abriu em janela de 854 × 480 (a tela cheia
  falhou; o `options.txt` dizia `fullscreen:true`), e a com o mod, na tela cheia. O par de cima foi refeito na mesma tela.
- ⚠ **O par de cima é com o escritor wave** (o `som_wav.sh`): ver as variantes, abaixo.

**As variantes** (o roteiro `alpha-s1-custo-curto`: a mesma rota, 2 min por lugar; o som no dispositivo de verdade, sem o escritor):
(21:20 a 21:52, depois da arena da V4, a máquina sozinha; o FPS médio, a mediana do quadro entre parênteses)

| | a avenida | o túnel do metrô |
|---|---|---|
| sem o mod | 57,5 (16,73 ms) | 53,3 (18,04 ms) |
| **o 1.5.1 com o preset (32 raios, 4 rebatidas)** | **58,5 (16,56 ms)** | **52,6 (18,16 ms)** |
| o 1.5.1 com 24 raios e 3 rebatidas | 57,9 (16,81 ms) | 52,7 (18,28 ms) |
| o 1.4.10 (a reserva), 32 e 4 | 58,1 (16,67 ms) | 54,0 (17,66 ms) |

- **No dispositivo de verdade, o mod não custa FPS:** de +1,7% a -1,3% contra o sem o mod (dentro do ruído; o p95 e o 1% mais lento
  também iguais). **O critério da lista (a perda abaixo de 10%) passa**, com o 1.5.1 e o preset de 32 raios e 4 rebatidas; o 24 e 3 e o
  1.4.10 não mudam nada a esta carga (~1 som por segundo). O EFX abriu nos 3 ("OpenAL initialized on device OpenAL Soft on
  Alto-falantes (Realtek(R) Audio)", "EFX ready", os 4 slots) e o mod avaliou ~420 sons em cada; nenhum erro de mixin (o 1.4.10 também).
- **O que custava os 22 a 26% era o escritor wave com o EFX junto:** sem o mod, o escritor não pesa (57,6 e 54,0 com ele, 57,5 e 53,3
  sem); com o mod, o mesmo escritor tira ~5 ms de cada quadro. **A lição:** o FPS se mede no dispositivo de verdade (sem o `som_wav.sh`);
  o escritor serve ao som gravado, não ao custo. (Por que o escritor wave do OpenAL Soft pesa tanto com o EFX: não investigado.)
- **A escolha:** o 1.5.1 fica (conserta a direção longe e o travamento com muitos sons); o 1.4.10 segue de reserva, também medido.

### S1.9 O Presence Footsteps (Q40: "entra se o teste com a criatura passar")

O jar do cache (`PresenceFootsteps-1.10.1+1.20.1.jar`, lido em 20/11/2026):

- **A licença:** o `LICENSE` do jar e o `fabric.mod.json` dizem **MIT** (Mine Little Pony, 2019); o Modrinth e o README do GitHub dizem
  PolyForm Shield 1.0.0 (a pesquisa do som, §4.2). O arquivo que entraria é MIT; a divergência vai ao dono.
- **Depende de** o Fabric API 0.91 ou mais novo e o Kirin 1.15.6 (embutido no jar: o jar-in-jar); só o cliente.
- **Ele troca o passo de TODA entidade:** o `PFConfig` começa com o `targetEntities = ALL` (o bytecode); o `locomotionmap.json` dele tem
  80 entidades do jogo, e a nossa criatura não está lá (ganha a postura padrão). Os mixins dele: `MLivingEntity`, `MSoundSystem`,
  `MClientPlayNetworkHandler` e os dos blocos. **O risco para a Alpha:** o passo da criatura é nosso (a V6: a camada molhada e o material
  do chão, tocados pelo cliente); o Presence Footsteps somaria o passo genérico dele, e **a silenciosa** (muda além de 8 blocos) ganharia
  passo de longe. O conserto seria um `locomotionmap.json` nosso com a criatura em `NONE` (um recurso num mod nosso: fora da S1).
- **E o passo do jogador:** ele troca o som do passo de cada bloco pelo da biblioteca dele (o `blockmap.json`, 868 blocos do jogo); os
  nossos 555 blocos cairiam no que ele deduz do SoundType, por cima do som de cada material da S0.
- **No jogo de teste:** a 1ª abertura (20/11/2026, 21:52) não carregou: "Mod 'Presence Footsteps' ... requires version 1.15.6+1.20.1 or
  later of kirin, which is missing!" (o Loader do jogo de teste não tira o jar de dentro de um mod do classpath) e a tela de erro do
  Fabric segurou a máquina até o jogo ser fechado à força. O bloco "a S1" passou a tirar o Kirin de dentro do jar (o `zipTree`).
- **O teste com a criatura** (20/11/2026, 22:12 a 22:22; o `alpha-s1-kit` com `-Pdevilsden.som=1.5.1,passos`, o padrão do Sound Physics;
  "Loading 71 mods" com o `kirin 1.15.6+1.20.1` e o `presencefootsteps 1.10.1+1.20.1`; nenhum erro de mixin): os sons com posição que
  tocaram em cada trecho (o log do `performance_logging`), contra o mesmo trecho sem ele (a medida com o mod):

  | o trecho (15 s ou 9 s) | sem o Presence Footsteps | com ele |
  |---|---|---|
  | a criatura andando até o jogador (de 30 blocos; o ferro, a madeira, a pedra) | 51 sons: o passo dela (`criatura.passo.molhado.perto`, 15) e o do material do chão (`block.stone.step`, 18), a voz | **89 sons:** os dela seguem (17 e 25) e **mais ~30 passos genéricos dele** (`pf_presence.stone.stone_run` 11, `pf_presence.concrete.concrete_run` 8, `stone_wander` 4...) |
  | **a silenciosa** andando até o jogador | 41 sons (o passo dela só de perto, `criatura.passo.estalado.perto`, 13) | **68 sons:** os dela e **~32 passos dele** (o concreto, a madeira, a pedra): a silenciosa ganha passo de longe (no WAV, o 1º som 1,6 s antes) |
  | o jogador andando (9 s) | o passo do bloco (o `block.stone.step`) | **o passo dele no lugar** (`pf_presence.wood.wood_walk`, `concrete_walk`): o som de cada material da S0 some do passo do jogador |

- **O veredito: o teste com a criatura REPROVA, e o Presence Footsteps fica fora da Alpha.** Ele soma o passo genérico dele ao da criatura
  (a V6 já faz o passo dela, com o material do chão) e dá passo à silenciosa (o desenho dela é vir sem aviso); e troca o passo do jogador
  pelo da biblioteca dele, por cima da S0. Para entrar um dia: um `locomotionmap.json` com a criatura em `NONE` e um `blockmap.json` dos
  nossos materiais num mod nosso, e o teste de novo (uma frente nova, com o sim do dono; a licença do Modrinth também é dele). O kit tem os
  dois pares (o 18 e o 19, o 20 e o 21) para o dono ouvir.

### S1.10 Os contratos

| com | o quê |
|---|---|
| a S0 (os materiais) | as 15 tags `#devilsden_nucleo:som/*` são a chave das linhas da refletividade e da oclusão. Um material novo no fim do enum pede a linha nos dois arquivos do preset (senão cai no padrão do mod, 0,5 e 1,0). O bloco que muda de tag muda de eco sem tocar no preset |
| a S2 (o vento) | os fundos com o `ambient.` (a cama, a gêmea, o assobio) ficam fora do mod; a rajada nova e o `ruina.humor`, sem o prefixo, ganham o eco e o abafado da sala. O prefixo é o contrato: um fundo novo sem ele passa a ecoar |
| a V6 (a criatura) | todo som dela tem posição: o mod a trata como qualquer som (a voz, os passos). (21/11/2026, a revisão independente e a 2ª onda: a referência em M'/2 que o mod põe dobra o fator da distância em toda distância, +6 dB, e o AL_MAX_GAIN corta o produto com o volume, medido no WAV; a V6 desconta pela conta do núcleo, a V6.3) |
| a P1 (o pacote) | o manifesto declara o Sound Physics Remastered (a CurseForge 535489, o arquivo 7032237 do 1.5.1; o Modrinth `qyVF9oeo`, a versão `sCsWXt85`) e o pack leva os 3 arquivos do preset em `config/yosbr/config/sound_physics_remastered/`; a página leva o aviso do Linux com o JACK (o contorno: a variável ALSOFT_DRIVERS valendo pulse) |
| a G0 e a G1 (os gráficos) | o Sound Physics não foi testado junto do Sodium e do Iris (nenhuma issue achada no Windows); o custo dele no FPS soma ao deles |
| a família build | o bloco "a S1" no fim do `mods/dev/build.gradle` (o diff na passagem); a G0 põe um bloco irmão para o Sodium e o Iris |

### S1.11 Onde quebra, e como se percebe

- **O mod não carrega** (o jar fora do cache, outra versão do Loom): o Gradle para com "a S1: falta ... no cache"; sem o "EFX ready" no log,
  o jogo abriu sem o eco.
- **Uma linha por tag com erro de digitação:** o log diz "Block definition ... not found" (a tag que não existe) ou "Failed to parse value
  of ..." (o número), e o bloco cai no SoundType.
- **O preset do pack não chega ao jogador:** o YOSBR só copia o arquivo que o jogador ainda não tem (a atualização do pack não troca um
  `config/sound_physics_remastered/` antigo). Para mudar o preset de quem já jogou, o nome do arquivo não muda: é o próprio jogador, ou o
  YOSBR com outra regra (a P1).
- **O teste com o volume 0:** a categoria em 0 faz o jogo NÃO tocar o som (`SoundEngine.java` l. 344-345): o mod nem o vê. A medida do eco
  desliga o vento e o clima; a do custo, não.
- **A tela cheia que não abre:** o `medir_fps` diz o tamanho da janela no log ("854x480" em vez de "1920x1200 tela cheia"): a medida
  dessa abertura não compara com as outras (o caso de 20/11/2026).
- **O RT60 de dois estalos perto:** a 3 s, o 2º estalo cai na cauda da sala e a análise junta os dois; 5 s entre eles.

### S1.12 Como rodar

    gradlew.bat :dev:runClient -Pdevilsden.som                 (na pasta mods/; o jogo de teste com o mod)
    bash .../maquina_sozinha.sh S1 bash .../som_wav.sh <BD> bash .../rodada_em.sh <worktree> <BD> -Pdevilsden.som alpha-s1-medida
    python lab/analisa_som.py tudo <BD>/s1/com            (o RT60 de cada trecho: o rt60.csv e o analise.csv)
    python lab/analisa_som.py kit <lista> --saida C:/Users/pedro/.devilsden-build/kit-escuta/S1

Os roteiros: `alpha-s1-ensaio` (o 1º olhar: as fotos, a rota, os lugares), `alpha-s1-medida` (o custo de 5 min e o kit), `alpha-s1-kit`
(só o kit: um preset por abertura), `alpha-s1-custo` (só o custo de 5 min) e `alpha-s1-custo-curto` (o custo de 2 min, as variantes).
O preset do jogo de teste é o `run/config/sound_physics_remastered/` da pasta de build (copiado do `pack/`, desde 21/11/2026 pelo build: a
S1.2; o `performance_logging`
ligado só lá).

### S1.13 O que não foi feito

- **O ouvido do dono:** o kit está pronto (`C:\Users\pedro\.devilsden-build\kit-escuta\S1\`); a escolha entre o sutil, o padrão e o
  catedral é a Q38 (o padrão vale até a resposta). Se a cauda de ~3 s nos cômodos pequenos soar longa demais, o caminho é a refletividade
  ou o `reverb_distance`, não o ganho (a S1.7): uma rodada a mais, com o kit de novo.
- **O Sound Physics junto do Sodium e do Iris:** não testado (a G0 e a G1 os põem; nenhuma issue achada no Windows). O custo de cada um
  soma no FPS: a medida conjunta é da G1 (ou do integrador), com o roteiro `alpha-s1-custo-curto` e a chave `-Pdevilsden.som`.
- **O FPS com muitos sons:** a medida foi a ~1 som por segundo (os passos, o vento, o humor das ruínas). A noite com várias criaturas (as
  vozes, os passos, os ataques) não foi medida com o mod: é da V5 (as noites medidas), agora com a chave.
- **Por que o escritor wave do OpenAL Soft pesa ~5 ms por quadro com o EFX:** não investigado (a medida de verdade é no dispositivo).
- **O plano B (o Sound Physics Perfected, MIT):** não precisou (o custo passou); não baixado.
- **O servidor dedicado:** o mod é do cliente; a parte do servidor (o `sound_distance_allowance`) não foi medida (o pack é jogado no
  singleplayer na Alpha). (21/11/2026, a revisão independente: o `SoundEventMixin` do mod é comum e multiplica o alcance do evento no servidor integrado do
  singleplayer também; o que se ouve é o alcance do cliente.)
- **O preset de quem já jogou:** o YOSBR não troca um arquivo que o jogador já tem (a S1.11): a troca de preset numa versão nova do pack é
  da P1.

Vizinhos: [[00-mapa]] · [[07-a-atmosfera]] (o motor do vento) · [[21-as-criaturas]] (a criatura e o diretor, que tocam os sons) ·
[[14-a-decoracao]] (o material de cada móvel) · [[09-os-carros]] (o material do Carro) · [[08-cidades-e-estradas]] (os blocos das Ruínas)
· [[22-o-loot]] · [[01-ambiente]] (os scripts do lab) · [[../modpack/sound-physics-remastered]] (o eco)   Origem: [[pedido-alpha-jogavel]] ·
[[narracao-pelo-elevenlabs]]
