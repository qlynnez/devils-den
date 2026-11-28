# A lista da frente F3 da rota nova: as caixas

atualizado: 28/11/2026
cobre: a 1ª tarefa da frente F3 (o pedido em `pedidos/F3.md`; o pedido completo na seção "F3 — As caixas" do `plano.md`): o que muda, onde (o arquivo:linha do ramo `rota-f3`, saído da junção 34 `8d30cd7c`) e a prova de cada linha; o que fica de fora, com a razão; as divergências achadas

> O dono, 14/11/2026: "Aplicar o mesmo princípio às caixas de papelão e a qualquer tipo de caixa" e "o objetivo é variação, não deteriorar
> tudo. Alguns itens continuam inteiros, para o jogador não ver sempre o mesmo padrão". A P3 (14/11/2026 ~11:30, "Exatamente"): a caixa murcha
> ou desmanchada pela conta fica de fora, e as caixas de metal também. Por isso não há `RegraDaF3` nem digital nova: só os desgastes do
> MESMO VOLUME, pela lista do blockstate, que o cliente sorteia pela posição (o piloto da F1). O resto é o padrão do plano; onde dito,
> **PROPOSTA do agente**. O medido no jogo vale sobre o número daqui.

## As linhas

| # | o que muda | onde | a prova |
|---|---|---|---|
| 1 | **O motor da mistura das caixas** (novo, um só para os três mods): lê os blockstates e os modelos que os geradores ACABARAM de escrever e, em cada chave de cada caixa da tabela, troca o modelo pela LISTA com o peso: o de antes (o inteiro) e os desgastes. Os desgastes por TEXTURA são modelos-filho (o `parent` e só as texturas trocadas, POR MODELO: o `plastico_vermelho` só troca nos engradados); as texturas de desgaste saem do PNG de base, pelo nome (a semente do nome: rodar de novo dá o mesmo PNG). Os DESENHADOS são modelos inteiros com os mesmos elementos: o RASGADO (o papelão solto: a face de cima do corpo mostra o de dentro, e a da frente o rasgo com o escuro de dentro, como a `d4d_caixa_aberta`) e o SEM CANTO (o plástico e o isopor: o canto de cima cortado em até 6 caixas contidas na de antes, as faces do corte no mesmo material). A UV das faces cortadas segue a do jogo (o `BlockElement` do 1.20.1), para a textura não andar | `lab/mistura_das_caixas.py` (novo) | o medidor (linha 7); a caixa real (linha 8); a conferência do próprio motor (os modelos e as texturas que ele cita existem, a UV em 0..16) |
| 2 | **Os desgastes por material** (o plano): o PAPELÃO desbotado, úmido escurecido, rasgado e desmanchando (a capa descolada mostrando a onda do miolo); a MADEIRA cinza do tempo, apodrecida (escura, úmida, o mofo) e lascada (a ripa quebrada ou faltando: no caixote vazado, o pedaço da ripa some, como as frestas de hoje; na tábua cheia, a rachadura e o lasco pintados com o escuro de dentro, sem furo para o vazio); o PLÁSTICO desbotado, rachado (a trinca com a marca branca do esforço) e sem canto. O ISOPOR, rachado e sem canto (a cor do servidor já dá o encardido e o amarelado). Cada desgaste comum com 2 desenhos na caixa solta (as sementes diferentes; "nada com cara de padrão"); nas caixas desenhadas dentro de outro móvel, 1 desenho (PROPOSTA: o detalhe pequeno) | `lab/mistura_das_caixas.py` (os pintores e a tabela `FAMILIAS`) | a prévia ampliada antes do jogo (as texturas de cada desgaste, 8×, no scratchpad); a foto da vitrine |
| 3 | **Os pesos** (PROPOSTA do agente; o medido vale): UMA lista por material em TODOS os estados (o inteiro, o gasto, o tombado, o aberto e o quebrado), para a caixa não trocar de desgaste ao abrir (o baú de pé de cama vai do INTEIRO e do GASTO para o ABERTO; a caixa de papelão 1 vira a 5). O papelão solto: inteiro 20%, desbotado 25%, úmido 25%, rasgado 15%, desmanchando 15%; o papelão dentro de outro móvel: inteiro 20%, desbotado 30%, úmido 25%, desmanchando 25%; a madeira: inteiro 30%, cinza 25%, podre 25%, lascado 20%; o plástico: inteiro 35%, desbotado 30%, rachado 20%, sem canto 15%; o isopor: inteiro 45%, rachado 30%, sem canto 25%. O estado GASTO já soma a mancha da textura `_gasto`: o inteiro de verdade fica perto de 4 a 15% do papelão do mundo (a P2, "o papel inteiro em ~10 a 25%", vale para o papel; o papelão segue o espírito) | `lab/mistura_das_caixas.py` (`FAMILIAS`) | o medidor: a faixa do inteiro em cada chave (± 4 pontos), nenhum zero, nenhum visual acima de 50% |
| 4 | **A decoração na mistura** (o gancho no fim do `gerar()`, antes do `conferir()`): PAPELÃO SOLTO, com o rasgado: a `caixa_de_papelao` (os desenhos 0 a 3 e 5; o 4, o do filme verde, não mostra o papelão), a `caixa_na_laje` e a pilha parda das `caixas_de_arquivo` (a 2). PAPELÃO DENTRO DE OUTRO MÓVEL, só a textura: a `prateleira_porta_pallet` (a caixa esquecida), a `esteira_de_roletes` (as caixas na esteira), a `embalagem_de_comida` (a pizza e o de dentro dela), os pacotes da `gondola`, da `prateleira_de_parede` (os produtos e os últimos), das `prateleiras_caidas`, dos `produtos_no_chao` e do `carrinho_de_compras`. MADEIRA: a `banca_de_caixotes` (o caixote), o `bau_de_pe_de_cama` (o oliva e a madeira crua da variante 1) e o `bau_de_brinquedos` (as 4 cores e o de dentro). PLÁSTICO: os `engradados` (o vermelho e o amarelo, só neles) e a polionda azul e amarela das `caixas_de_arquivo` (o lado e a frente) | `lab/gera_decoracao.py` (o fim do `gerar()`, `:1854`; a tabela das caixas da decoração) | o `conferir()` do gerador (lê as listas e segue os pais); o `BlocosDaDecoracaoTest`; o medidor |
| 5 | **As Ruínas na mistura** (o gancho no fim de cada gerador, depois do `conferir()` dele, que lê só a chave de um modelo): o `ruinas:pallet` (o papelão da carga, só a textura), a `ruinas:banca_da_feira` (o caixote e o fundo dele), a `ruinas:caixa_militar` (a madeira e o de dentro) e os `ruinas:dentes_soltos` (a caixa de madeira) | `lab/gera_galpoes.py` (o `__main__`, `:360-367`), `lab/gera_comercio.py` (`:652-662`), `lab/gera_militar.py` (`:464-477`, depois do `militar_2b`, que escreve o blockstate da caixa: `militar_2b.py:372`), `lab/gera_4r.py` (`:128-138`, o `r4_obras` escreve os dentes) | a conferência do motor; o medidor lendo as Ruínas |
| 6 | **O Carros na mistura:** a `carros:caixa_de_isopor` (as 4 cores; o rachado e o sem canto) | `lab/gera_miudos_4c.py` (o fim do `gerar()`, `:198`) | a conferência do motor; o medidor lendo o Carros |
| 7 | **O medidor estendido às caixas** (o `MisturaDoClienteTest` da F1, com a regra do cliente conferida no código do jogo e no Sodium): em todas as chaves e nas 4 facings de cada caixa, a faixa do inteiro (± 4 pontos), nenhum desgaste nem modelo com zero, nenhum visual acima de 50% da família; o ABERTO IGUAL AO FECHADO na mesma posição (o `abre()` do INTEIRO e do GASTO para o ABERTO, e as formas abertas do `GuardaDaMobilia`: a mesma ordem, os mesmos pesos e o mesmo desgaste em cada índice, e o sorteio igual nas 20.000 posições); e a COLISÃO: nenhum modelo da lista passa da caixa do reto (a do 1º da lista) nem tem o topo mais baixo que ele | `mods/decoracao/src/test/java/com/devilsden/decoracao/MisturaDoClienteTest.java` | na vaga leve; o número medido vai para o doc 14 |
| 8 | **A caixa real** (a B4): o `python lab/caixas_reais.py` de novo; os desgastes por textura e o rasgado têm a geometria do de antes, e o sem canto, caixas contidas nela: a tabela sai IGUAL à da junção, byte a byte | `mods/decoracao/src/main/resources/data/devilsden_decoracao/caixas_reais.json` | o `git diff` vazio contra `8d30cd7c`; o `--confere`; o `BlocosDaDecoracaoTest` (o `aTabelaDasCaixasEstaEmDia`) e o `NadaDentroDeNadaTest` verdes |
| 9 | **O `--sem-mistura`** em todos os ganchos: o gerador escreve as listas de antes (a caixa sem lista) | os seis geradores das linhas 4 a 6 | rodar com a chave e ver os blockstates iguais aos da junção |
| 10 | **A vitrine das caixas** (o dev): `/dd caixas` põe num tablado no ar as grades 4 × 4 do mesmo estado de cada caixa (onde a mistura aparece); `/dd caixas ver G D` leva a câmera a D blocos da grade G; `/dd caixas perto BLOCO RAIO D` mira a caixa mais perto nos chunks carregados (o mercado, o depósito, a feira, a calçada, a base) | `mods/dev/src/main/java/com/devilsden/dev/VitrineDasCaixas.java` (nova), registrada no `DevilsDenDev` (uma linha) | o compilador; as fotos |
| 11 | **As fotos**, no mundo novo `teste_rn_f3` (a semente 20261003): a vitrine a 3 e a 5 blocos; o mercado, o depósito (a porta-pallet), a feira, a calçada e a base militar, de perto; o ANTES com os blockstates da junção (o `--sem-mistura`, ou os recursos da junção postos só durante a rodada, como na F1) e o DEPOIS com tudo, o mesmo roteiro | `mods/dev/roteiros/rota-f3.txt` (novo) | as pranchas ANTES e DEPOIS em `docs/design/estudos/rota-nova/f3-*.jpg`; nenhum "Invalid rotation" nem "Failed to load model" no log; nenhum cubo roxo |
| 12 | **O tempo de abrir o jogo** antes e depois (os modelos-filho se assam ao abrir) | os logs das duas rodadas | o número das duas rodadas no relatório |
| 13 | **As digitais:** nenhuma muda (só o cliente sorteia; as digitais da decoração hasheiam o `Movel`, não o modelo; o loot lê a variante do servidor) | nenhum arquivo | o build inteiro do trem sem mudar constante; a tabela das caixas igual (linha 8) |
| 14 | **Os docs:** o 14 (a seção nova "A mistura pelo cliente nas caixas": o motor, os desgastes, os pesos, o medidor e o número medido) e o `05` se o medidor mudar de forma; as linhas do mapa e da memória vão ao integrador | `docs/arquitetura/14-a-decoracao.md` | o `python lab/t_docs.py` (só as 2 falhas conhecidas do sparse) |

## O que fica de fora (com a razão)

- **A caixa murcha ou desmanchada pela conta** (a que baixa a peça): a P3, "Exatamente". Ela pediria a `RegraDaF3` e as digitais novas.
- **As caixas de metal** (a P3): a caixa de comando, o quadro elétrico, o baú de metal; e, pelo código, o CUNHETE (o `d3f_cunhete` é o
  `metal(...)`, `decoracao3_fora.py:288`; os `ruinas:cunhetes_vazios` são as "Empty Ammo Cans" de picareta, `militar_2b.py:613-619`) e o
  `armario_de_armas` (o armário de aço onde o cunhete fica). Ver as divergências.
- **A caixa de papelão 4** (o filme verde embrulhado): o papelão não aparece; fica sem lista.
- **O rasgado nas caixas desenhadas dentro de outro móvel:** o pedido diz "só com a troca de textura"; o rasgado é desenhado.
- **O pallet de madeira** (as tábuas do `ruinas:pallet`): o pedido põe o pallet no papelão (a carga); o pallet não é caixa.

## As divergências achadas (a trava de coerência: o código vale, e se anota)

- **Quem escreve as caixas das Ruínas:** o pedido aponta os `lab/r4_*.py`; o código diz o `gera_galpoes.py` (o pallet, `:248-272`), o
  `gera_comercio.py` (a banca da feira, `:551-578`), o `gera_militar.py` com o `militar_2b.py` (a caixa militar: o blockstate é o do
  `militar_2b.py:372`, que troca o de antes) e o `r4_obras.py` pelo `gera_4r.py` (os dentes soltos, `:831`). As famílias tomadas seguem o
  código: `L-galpoes`, `L-comercio`, `L-militar` e `L-ruinas-r4`.
- **O cunhete:** o plano o põe na madeira; o código diz metal (a textura, a ferramenta e o nome em inglês). Fica de fora pela P3 ("as caixas
  de metal fora"), sem pergunta nova.
- **O baú de pé de cama:** o pedido diz "na 4a"; o desenho é do `decoracao3_saude.py` (`bau(g)`), e a 4A só troca o material da variante 1.
  Não muda nada: a mistura é do motor, que lê os JSON escritos, e nenhum `decoracao3_*.py` precisa mudar.
- **O isopor:** o plano diz `gera_carros.py`; o código diz `gera_miudos_4c.py` (o pedido já anotou).

## A situação (28/11/2026, ~05:10)

- **Feitas: as linhas 1 a 14.** O motor (`lab/mistura_das_caixas.py`) e os ganchos nos seis geradores: 20 caixas, 2.604 chaves com lista,
  800 modelos de desgaste (668 da decoração, 84 das Ruínas, 48 do Carros) e 285 texturas (244, 33 e 8). Rodar os geradores de novo só muda
  os 20 blockstates das caixas (o resto sai igual, a menos do fim de linha do Git).
- **A caixa real:** a tabela saiu IGUAL à da junção 34, byte a byte (o `git diff` vazio contra `8d30cd7c`; 1.209 geometrias, 12.344
  caixas, 490 que passam da célula); o `--confere` diz "em dia".
- **As provas na vaga leve** (28/11/2026, 04:43): o `MisturaDoClienteTest` (as 4 provas novas das caixas e as 5 da F1), o
  `BlocosDaDecoracaoTest`, o `GiroDosModelosTest`, o `NadaDentroDeNadaTest` e o `PenduradosPresosTest` verdes; o `:dev:compileJava`
  compila. Medido (20.000 posições): o papelão solto, inteiro 19,9%, desbotado 25,3%, úmido 24,5%, rasgado 15,2%, desmanchando 15,0%; o de
  dentro, 19,7/29,8/25,2/25,3; a madeira, inteiro 30,3%, cinza 25,0%, podre 24,7%, lascado 20,0%; o plástico, inteiro 35,2%, desbotado
  29,6%, rachado 20,1%, sem canto 15,0%; o isopor, inteiro 45,2%, rachado 29,7%, sem canto 25,1%; nenhum visual acima de 50%; 176 pares de
  abrir sem nenhuma troca de desgaste; 800 modelos de desgaste dentro da caixa do de antes, com o mesmo topo.
- **As fotos** (o `rota-f3`, o mundo novo `teste_rn_f3` nas duas): o ANTES de 04:46 a 04:55, com os 20 blockstates da junção postos só
  durante a rodada (o `git checkout 8d30cd7c --` e a volta ao `HEAD` depois, como a F1); o DEPOIS de 04:56 a 05:05. Nenhum "Failed to load
  model" nem "Invalid rotation" nas duas; nenhum cubo roxo. As pranchas: `f3-papelao.jpg`, `f3-madeira-plastico.jpg`,
  `f3-dentro-de-moveis.jpg` e `f3-no-mundo.jpg`, nesta pasta.
- **O tempo de abrir o jogo** (com as outras frentes na máquina, sem a máquina sozinha): o recarregar dos recursos, 11 s no ANTES e 12 s
  no DEPOIS; do início do log ao som e ao atlas, 36 e 43 s (a diferença está antes do recarregar, na carga dos mods).
- **Achados no caminho (o código vale):**
  - o `/dd caixas perto ruinas:id` falhava calado no `rota-f3` (o Brigadier não aceita o ":" num argumento sem aspas): as 4 caixas das
    Ruínas no mundo ficaram sem foto ali; o comando aceita agora o "ruinas.id", e o `rota-f3-b` refaz esses lugares (o ANTES e o DEPOIS);
  - os engradados não nascem no mercado (o `Comercio3D`: a padaria, o açougue e o material de construção): a busca larga do `rota-f3-b`;
  - o gerador do pallet põe o papelão no mapa de texturas de todo modelo, mesmo do pallet vazio: o motor só troca a textura que alguma
    face usa (senão o pallet vazio ganharia um desgaste invisível);
  - a pilha de arquivo desabada não tem caixa no canto de cima à direita: o sem canto usa o canto da caixa mais alta.
- **O complemento `rota-f3-b`** (o mundo novo `teste_rn_f3b` nas duas; o ANTES de 05:27 a 05:33, com os blockstates da junção postos só
  durante a rodada; o DEPOIS de 06:49 a 06:54, depois do trem 34, que reservou a pista às 05:33): os engradados (gastos, perto da
  metrópole), o pallet com as caixas, a banca da feira caída no chão e a caixa militar (as formas 4 e 3, no paiol e no alojamento). Nenhum
  "Failed to load model" nem "Invalid rotation". A prancha: `f3-ruinas-no-mundo.jpg`. Os dentes soltos não estão a até 160 blocos da
  metrópole (ficam só na vitrine), e o pallet perto da feira é a pilha vazia (sem papelão: sem lista).
- **As famílias:** soltas às ~05:45 (todas as 11; a `L-texturas-decoracao` sem mudança: as texturas de desgaste saem do motor).
- **Um tropeço do processo, sem efeito:** o `git checkout 8d30cd7c --` do ANTES põe os blockstates da junção também no índice, e um commit
  de docs feito durante a espera os levou junto; ele foi desfeito com `git reset --soft` antes de a rodada usar o `HEAD`, e o commit certo
  (`d75beccb`) leva só os docs e o dev. Na próxima frente: o commit só depois da volta ao `HEAD`, ou o `git commit <caminhos>`.
