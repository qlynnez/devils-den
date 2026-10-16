---
title: A decoração — o mod devilsden_decoracao (a 1ª leva): os móveis dos interiores das cidades
atualizado: 15/10/2026
cobre: mods/decoracao (Mobilia, Ambiente, Comodos, Interiores, Mobiliar, BlocosDaDecoracao, bloco/BlocoMovel, bloco/BlocoMovelDuplo, DevilsDenDecoracao, o cliente), os testes ComodosTest, InterioresTest, BlocosDaDecoracaoTest e PreviaDosInterioresTest, lab/gera_decoracao.py, lab/gera_texturas_decoracao.py, o --mod decoracao do lab/previa_blocos.py, o IrNaDecoracao do devilsden_dev e o roteiro decoracao-1
---

# A decoração (mod devilsden_decoracao, a 1ª leva)

## O que é

O pedido do dono (15/10/2026): "Concentre-se nos interiores das cidades, como nos escritórios, nas vendinhas, nos mercados, etc. e itens
típicos de farmácias, hospitais, shoppings, praças". O plano (proposta do agente) está em
`docs/design/estudos/expansao/decoracao.md`; esta é a **1ª leva**, a base para o dono revisar: 39 móveis e seis ambientes (o escritório, a
vendinha, o mercado, a farmácia, o hospital com a recepção e os quartos, e a praça). A casa (o quarto e a cozinha), o shopping, o bar,
a escola, a igreja, o lixo nas ruas, os guardados (o overhaul do loot) e as peças junto dos carros ficam para as levas seguintes.

É um **mod próprio**, no nível 4: lê as Ruínas (os prédios desenhados) e os Carros (para desviar dos veículos); ninguém o lê. **Não muda
nenhum prédio**: lê o Volume pronto (`Rodovias.volume`, já com o estrago e a queda) e só escreve onde o Volume e o mundo têm ar. O hash
de antes das Ruínas e dos Carros fica igual.

## Como funciona

### Os blocos
- `Mobilia` (o enum, sem o jogo): um móvel por constante, na ordem do `lab/gera_decoracao.py`; se tomba, a altura do formato, se é
  duplo (a cama hospitalar) e se é passável (a papelada e a cesta não fecham o caminho). ⚑ Os novos entram no fim.
- `bloco/BlocoMovel`: a FACING (para onde a frente olha) e o ESTADO (`inteiro`, `gasto`, `tombado`); o formato em pé pela altura, uma
  caixa baixa no tombado. `bloco/BlocoMovelDuplo` acrescenta a PARTE (`cabeceira`, `pes`).
- `BlocosDaDecoracao`: registra um bloco e um item por móvel e a aba própria do criativo ("Devils Den: Decoração"). Os de madeira soam
  como madeira e pedem machado; os outros, metal e picareta. Nenhum pega fogo.
- O cliente (`DevilsDenDecoracaoClient`) põe todos no recorte (o vidro sujo, a grade do carrinho, a papelada, a planta seca, a corrente).

Os 39 móveis: o escritório (a mesa, a mesa de baia com a divisória, a cadeira giratória, o arquivo de aço, o bebedouro de galão vazio, a
copiadora, o vaso com a planta seca, o quadro branco sem nada escrito, a papelada no chão); a vendinha (o balcão, o balcão com a caixa
registradora, a prateleira de parede, o freezer horizontal com a tampa aberta, a geladeira de bebidas, os engradados, o banquinho); o
mercado (a gôndola dupla, o caixa com a esteira, o carrinho de compras, a cesta, a banca de caixotes); a farmácia (a prateleira de
remédios, a balança de pé, a cadeira de espera); o hospital (a cama de 2 blocos, a cadeira de rodas, o suporte de soro, o biombo, o
armário de remédios de vidro, o carrinho de emergência, o cilindro de oxigênio, o monitor apagado); a praça (o banco, a lixeira de poste,
o balanço, o escorregador, a gangorra, a mesa de jogos de concreto com o tabuleiro, o bebedouro seco).

### Os modelos e as texturas (o lab)
- `lab/gera_texturas_decoracao.py`: 38 materiais 16 x 16 por código, cada um em duas versões (a de sempre, já velha, e a `_gasto`: a
  ferrugem, o plástico amarelado e rachado, a madeira cinza, o tecido rasgado, a prateleira quase vazia, o vidro trincado). Os de
  desenho: a tela apagada, as caixinhas de cor da prateleira (sem letra), os remédios, as garrafas, o vidro sujo, a papelada, o quadro, o
  tabuleiro, a esteira, a grade, o caixote, a planta seca, a corrente, o galão vazio. `--previa` salva a folha ampliada na pasta TEMP.
- `lab/gera_decoracao.py` (chama o de cima): os modelos de cubos de cada móvel (a frente no norte; o encostado com as costas em z = 16),
  o gasto (as mesmas caixas com as texturas gastas; a cama gasta sem o colchão), o tombado (as caixas giradas 90 graus em x, a frente no
  chão: a função `tombar`), os blockstates, os modelos de item, o loot de cada bloco (solta a si mesmo; a cama só pela cabeceira, os pés
  não soltam nada), as tags e os nomes. A
  conferência do fim reprova o estado sem chave, o modelo ou a textura que falta e a UV fora de 0..16.
- A prévia sem o jogo: `python lab/previa_blocos.py decoracao_escritorio --mod decoracao` (e `_loja`, `_mercado`, `_farmacia`,
  `_hospital`, `_praca`, ou só `decoracao` para todos): cada móvel nos três estados, de 3/4.

### Os cômodos (Comodos, conta pura)
Em cada y do Volume, a célula boa tem o piso firme embaixo (PISO, LAJE, as lajes com viga), o AR nela, nada sólido em cima e um teto até
3 andares acima (a regra do `lugarDeGuardar` das Ruínas). As células boas vizinhas formam o cômodo. A **porta** é o gargalo (sólido dos
dois lados num eixo, livre dos dois no outro: o vão na parede, o corredor de 1): fica fora dos cômodos e separa uma sala da outra. As
**entradas** são as células coladas numa porta ou num vão; elas e as células a 1 da escada ficam **reservadas** (nada se põe nelas). Cada
célula sabe as paredes de encostar (a mesma lista das Ruínas: não o vidro, a grade, o portão). A praça e o parque usam o `aoAr`: o y 1,
sobre a calçada, o chão, o piso, o concreto ou o entulho, sem teto.

### O ambiente de cada cômodo (Ambiente)
`Ambiente.doTipo` (switch sem default: o tipo novo das Ruínas não compila sem a linha dele): a TORRE, a TORRE_DE_CONTROLE e a ESTACAO
são escritório; a LOJA, a CONVENIENCIA e o POSTO, vendinha; o MERCADO, a FARMACIA; o HOSPITAL, recepção no térreo grande (mais de 30
células) e enfermaria no resto (`doComodo`); o PARQUE e a PRACA, praça. O resto é NENHUM nesta leva.

### As receitas e as regras (Interiores)
O sorteio é próprio (o `SAL` da decoração com a semente do prédio): não mexe no desenho. Cada cômodo tem um Arranjo, e cada móvel entra
por ele (`por`) só se:
- a célula é do cômodo, não está reservada e está vazia;
- cabe na **densidade**: os móveis que fecham o caminho cobrem no máximo de 15% (o prédio destruído) a 40% (o inteiro) do piso;
- o **caminho** continua aberto: das entradas se chega a 80% (`CAMINHO`) do piso livre; senão o móvel sai.
O estado de cada móvel: o tombado de 5% a 35% (mais no prédio destruído; 50% na vendinha saqueada, 12% delas), o gasto de 30% a 80%, o
resto inteiro. As receitas: a CORRIDA (móveis lado a lado numa parede, virados para dentro: as prateleiras, as geladeiras, os arquivos),
o CANTO (o vaso, o bebedouro, o cilindro), as FILEIRAS ao longo do lado comprido, longe 2 das paredes, com uma brecha a cada 5 a 8 (as
gôndolas; as baias com a cadeira na frente; as cadeiras de espera, no máximo 6 + n/25), o BALCÃO a 2 ou 3 passos da entrada, virado
para ela, os CAIXAS do mercado a 3 passos, de 2 em 2, a ILHA (a mesa com a cadeira), as CAMAS na parede com o soro ou o monitor ao lado
da cabeceira, os BANCOS da praça na beira do caminho (a calçada colada no chão de terra), o PARQUINHO (o balanço, o escorregador e a
gangorra num pedaço de 5 x 5 livre) e o SOLTO.

### No mundo (Mobiliar)
O gancho `Estrada.DEPOIS` (registrado no `DevilsDenDecoracao`): em cada chunk, os prédios com ambiente que encostam nele, os móveis deles
(guardados pela semente do prédio, até 1.500 prédios; esquecidos no LOAD do mundo) que caem no chunk. Cada um só entra se o mundo tem
**ar** ali e o bloco de baixo tem a face de cima firme; nunca nas células dos veículos (o `veiculos`: os de antes do
`Estacionar.veiculosDoChunk` e o avião e os jogados do `QuedasNaMetropole.perto`), porque a ordem dos ganchos do Fabric não é garantida.
A **cama** só entra se a outra metade também cabe (no mesmo chunk: o ar, o apoio e o veículo; no vizinho, só o veículo, porque o mundo de
lá pode ainda não estar feito). O prédio cuja conta falha fica sem móveis, com um aviso no log: a geração não cai. À mão, o item da cama
põe as duas metades (os pés onde se clica, a cabeceira adiante).
⚠ Só nos chunks novos.

## Onde quebra, e como se percebe
- **O cubo roxo no jogo:** um móvel no enum sem os JSON (rodar `python lab/gera_decoracao.py`); o BlocosDaDecoracaoTest reprova antes.
- **Um tipo novo de prédio (o presídio, o quartel, a fábrica):** o `Ambiente.doTipo` não compila sem a linha dele (de propósito).
- **O cômodo vazio demais:** o cômodo pode ter virado passagem (o gargalo: o corredor de 1 e o vão entre a escada e a parede não recebem
  nada) ou a densidade do prédio destruído chegou no teto. A prévia mostra as entradas (os pontos verdes).

## O que conferir antes de mexer
- Os testes: `ComodosTest` (os casos desenhados à mão), `InterioresTest` (200 prédios de cada tipo, 40 das torres e dos hospitais: o AR,
  o piso, as entradas, a escada, a cama inteira, o caminho, a densidade, o mesmo resultado duas vezes, os móveis de cada ambiente; o
  destruído com menos móveis e mais tombados), `BlocosDaDecoracaoTest` (os arquivos de cada móvel) e `PreviaDosInterioresTest` (as
  plantas baixas, abaixo).
- **As prévias sem o jogo:** o `PreviaDosInterioresTest` escreve a planta baixa de um andar mobiliado de cada ambiente
  (`decoracao_mercado.png`, `_farmacia`, `_vendinha`, `_conveniencia`, `_hospital_terreo`, `_hospital_quartos`, `_escritorio`, `_parque`,
  `_praca`) na pasta da variável DEVILSDEN_PREVIAS, ou em `java.io.tmpdir/devilsden-previas-decoracao`.
- **No jogo:** `/dd decoracao vitrine`, `/dd decoracao ir AMBIENTE INDICE` (a câmera dentro do cômodo mais mobiliado) e
  `/dd decoracao contar RAIO NOME` (o `IrNaDecoracao` do devilsden_dev); o roteiro é o `mods/dev/roteiros/decoracao-1.txt` (mundo novo).
- Os números (a densidade, o caminho, as chances do estado, as receitas) são proposta do agente, para o dono revisar.

Vizinhos: [[00-mapa]] · [[08-cidades-e-estradas]] · [[09-os-carros]] · [[05-ferramentas-de-teste]]   Origem: [[ambientacao-e-a-base]] · [[arte-texturas-e-modelos]] · [[nada-com-cara-de-padrao]] · [[loot-overhaul-futuro]] · [[props-junto-dos-veiculos]]
