---
title: O som da Alpha — o material de cada bloco (a frente S0; o eco e o vento, a S1 e a S2, depois)
atualizado: 20/11/2026
cobre: lab/materiais_da_decoracao.py (a estimativa do material de cada móvel da decoração e de cada variante, os ajustes do agente, as dúvidas do dono, o material dos blocos das Ruínas e do Carro, as camadas finas, a tabela lab/materiais_da_decoracao.tsv, o bloco Java do MateriaisDaMobilia que o pacote 2 grava), o teste lab/test_materiais_da_decoracao.py; o núcleo (som/Material, som/SonsDosMateriais) e a decoração (MateriaisDaMobilia) como a S0 os encontrou no main 055ac8d3
---

# O som da Alpha (a frente S0, o pacote 1, 20/11/2026)

O pedido do dono está em [[../design/03-alpha-jogavel]]: "Atualmente, essa questão do som é muito repetitiva: blocos metálicos fazem, ou
blocos de decoração do modpack de decoração vão fazer, barulhos metálicos. Blocos e decorações de madeira vão fazer barulho de madeira"
(`:87-89`). A S0 dá a cada bloco o som do material dele, em 2 pacotes: o 1 (este) é a estimativa no lab e a lista das dúvidas; o 2 grava
os registros em Java. A lista executável é a `docs/design/estudos/alpha-jogavel/lista-s0.md`; o pedido, `pedidos/S0.md`; o plano, a 2.3 do
`plano.md`. Tudo além das palavras do dono é **PROPOSTA do agente**. O eco (a S1) e o vento (a S2) entram nesta página quando chegarem.

## O som de cada material (a S0)

### Os materiais

O enum `som/Material` do núcleo tem 16 materiais (a tabela da pesquisa do som, §7.5, e o `METAL_AGUDO`, o METAL de hoje). O som de cada
um sai do `SonsDosMateriais.tipo(Material)`; hoje (a R-A1) a `MADEIRA` soa WOOD e todo o resto METAL, e o pacote 2 enche o resto: os do
jogo primeiro (o aço pesado NETHERITE_BLOCK, a chapa COPPER, a grade CHAIN, o metal miúdo LANTERN, o tecido WOOL, a cerâmica
DECORATED_POT, o vidro GLASS, a madeira WOOD, a leve BAMBOO_WOOD, a velha NETHER_WOOD, o entulho STONE, DEEPSLATE ou TUFF); os nossos (o
plástico, o papel, a borracha, o saco) com os eventos do jogo em outro tom e volume, sem arquivo novo. A tabela inteira, com o tom, o
volume e as contagens, está na `lista-s0.md` (a seção 1).

O `METAL_AGUDO` não é o material de nenhum bloco na tabela: fica só na regra de antes (`MateriaisDaMobilia.deHoje`, para o móvel fora das
tabelas).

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
    python lab/materiais_da_decoracao.py --grava      # (o pacote 2) grava o bloco no MateriaisDaMobilia.java
    python lab/materiais_da_decoracao.py --conferir   # o .tsv e o MateriaisDaMobilia.java em dia (sai com 1 se não)
    python -m pytest lab/test_materiais_da_decoracao.py -q -p no:cacheprovider

### A tabela (`lab/materiais_da_decoracao.tsv`, 20/11/2026)

- **As colunas:** o mod, o bloco, o campo Java, a variante (o número; nas Ruínas, `propriedade=valor`), o material, a origem (conta,
  agente, duvida; fica, muda, estado), o som de hoje, o nome, a altura do modelo em px, a conta (as duas maiores notas), a dúvida e o
  porquê.
- **A decoração:** 282 móveis e 1.184 variantes; 39 móveis mudam de material com a variante.
  - A origem das variantes: 852 pela conta, 287 pelo ajuste, 45 pela dúvida.
  - Os móveis por material (a variante 0): a chapa 79, o plástico 48, a madeira 36, o tecido 26, o papel 20, o entulho 14, o aço pesado
    13, o metal miúdo 11, o vidro 8, o saco 7, a borracha 5, a madeira leve 4, a madeira velha 4, a cerâmica 4, a grade 3.
  - **137 dos 282 saem da família do som de hoje** (o METAL que não é metal, a WOOD que não é madeira). O levantamento, §2.3, estimara 154,
    sem os ajustes: a geladeira, o fogão e as outras carcaças de chapa pintadas de plástico contavam como erro.
- **As Ruínas e o Carro:** 251 e 22 blocos. Fica o som de 116, muda o de 150, e 7 têm o material no estado.

### A costura com o pacote 2

- **O `MateriaisDaMobilia`:** o `--grava` escreve, da marca `// ---- a tabela gerada pela S0` até o fecho do static:
  - o `DO_MOVEL` de todos os móveis: o material mais comum das variantes; no empate, o da 0;
  - o `DAS_VARIANTES` dos 39 que mudam de material com a variante, a lista inteira.

  O resto do arquivo não muda (o `material(m)`, o `material(m, v)` e o `deHoje(m)`). O `MateriaisDaMobiliaTest` de hoje ("toda variante
  com o material de antes") troca pelo da tabela, e o `--conferir` confere que o Java e o `.tsv` estão em dia.
- **As Ruínas e o Carro:** a tabela diz o material de cada bloco, o "fica", o "muda" e o "estado". Os auxiliares de som de cada
  `Blocos*.java` viram materiais, e os 7 de material no estado ganham o `getSoundType(BlockState)` pela propriedade (a coluna variante).
- **Os exemplos do javadoc do `Material` que a tabela desmente:**
  - os capacetes no gancho são plástico pela conta (a casca do capacete), não metal miúdo;
  - a lixeira de poste e os engradados são plástico, não chapa e madeira leve;
  - o armário de aço da escola é chapa (o vestiário de chapa fina), não aço pesado.

  O javadoc é do pacote 2 (a família N-som).
- **Os nossos quatro:** os pontos de partida para ouvir estão na `lista-s0.md`, a seção 1; os eventos existem no 1.20.1 (o `fonte_mc.py`).

### Onde quebra, e como se percebe

- **Um móvel ou uma textura nova:** o gerador da decoração mudou, e a tabela não.
  - O teste do `.tsv` reprova, e o `--conferir` também.
  - A textura sem classe reprova o teste "toda textura tem classe": entra na `TEXTURA_FIXA`, nas palavras ou no `PINTOR`.
  - A conta incerta do móvel novo faz o script sair com 1: o ajuste ou a dúvida.
- **O nome engana:** a cortina de solda é PVC, e não pano; a camisa de alumínio é metal; o saco de cimento é papel. A `TEXTURA_FIXA`
  corrige a textura, e o `AJUSTES` corrige o móvel.
- **O volume não é o que se pisa:** a nota de cima e a dos lados equilibram, e o que ainda erra vai para o ajuste.
- **O bloco das Ruínas novo:** entra pelo som de hoje. Só a tabela `FORA` diz que ele é outro material.

### Não feito no pacote 1

- **Nada foi ouvido:** a rodada de som (os passos em cada material pelo `andar` da E1, o centroide e o nível) é do pacote 2.
- **Os registros em Java** são do pacote 2: o `SonsDosMateriais` cheio, o `MateriaisDaMobilia` gravado, os auxiliares das Ruínas, os
  miúdos do Carro, a tag do passo das camadas finas, o abrir e o fechar por material e as tags `devilsden_nucleo:som/*`.
- **A gravação orgânica** dos materiais novos (o rangido, a geladeira, o zíper) fica para a Alpha 1.2, a frente futura do som: o som
  orgânico não sai do código, e a licença pede a gravação.
