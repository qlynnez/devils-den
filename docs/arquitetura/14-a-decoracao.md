---
title: A decoração — o mod devilsden_decoracao (a 1ª e a 2ª leva): os móveis dos interiores das cidades e o lixo das calçadas
atualizado: 16/10/2026
cobre: mods/decoracao (Mobilia, Ambiente, Comodos, Interiores, Mobiliar, LixoNasRuas, BlocosDaDecoracao, bloco/BlocoMovel, bloco/BlocoMovelDuplo, DevilsDenDecoracao, o cliente), os testes ComodosTest, InterioresTest, LixoNasRuasTest, BlocosDaDecoracaoTest e PreviaDosInterioresTest, lab/gera_decoracao.py, lab/gera_texturas_decoracao.py, o --mod decoracao do lab/previa_blocos.py, o IrNaDecoracao do devilsden_dev e os roteiros decoracao-1 e decoracao-2
---

# A decoração (mod devilsden_decoracao, a 1ª e a 2ª leva)

## O que é

O pedido do dono (15/10/2026): "Concentre-se nos interiores das cidades, como nos escritórios, nas vendinhas, nos mercados, etc. e itens
típicos de farmácias, hospitais, shoppings, praças"; antes (08/10/2026): "farmácias, hospitais, mercados, comércios, restaurantes, bares,
escolas, igrejas – além de lixo nas ruas e outros elementos". O plano (proposta do agente) está em `docs/design/estudos/expansao/decoracao.md`.
A **1ª leva** (39 móveis): o escritório, a vendinha, o mercado, a farmácia, o hospital (a recepção e os quartos) e a praça. A **2ª leva**
(o mesmo dia, mais 46 móveis, 85 ao todo): o shopping (as lojas de dentro, o corredor, a praça de alimentação, a escada rolante parada,
os manequins sem rosto), as caras da LOJA (o bar, o restaurante, a lanchonete, a loja de roupa), a escola, a igreja, a casa (a sala, o
quarto, a cozinha, o banheiro, a quitinete) e o lixo nas calçadas; e os retoques da 1ª (o escritório com as mesas agrupadas, a recepção
com o balcão perto da porta da frente e as fileiras de cadeiras, as prateleiras também no vidro). Os guardados (o overhaul do loot), as
peças junto dos carros e os tipos novos (o presídio, o quartel, a fábrica) ficam para a 3ª leva.

É um **mod próprio**, no nível 4: lê as Ruínas (os prédios desenhados, as ruas) e os Carros (para desviar dos veículos); ninguém o lê.
**Não muda nenhum prédio**: lê o Volume pronto (`Rodovias.volume`, já com o estrago e a queda) e só escreve onde o Volume e o mundo têm
ar. O hash de antes das Ruínas e dos Carros fica igual.

## Como funciona

### Os blocos
- `Mobilia` (o enum, sem o jogo): um móvel por constante, na ordem do `lab/gera_decoracao.py`; se tomba, a altura do formato, se é
  duplo (a cama hospitalar, as camas de casal e de solteiro, a escada rolante, a sinuca), se é passável (as camadas no chão: a papelada,
  o tapete, o lixo espalhado, as garrafas quebradas; e a cesta) e se é de madeira (o som e o machado). ⚑ Os novos entram no fim.
- `bloco/BlocoMovel`: a FACING (para onde a frente olha) e o ESTADO (`inteiro`, `gasto`, `tombado`); o formato em pé pela altura, uma
  caixa baixa no tombado. `bloco/BlocoMovelDuplo` acrescenta a PARTE (`cabeceira`, `pes`).
- `BlocosDaDecoracao`: registra um bloco e um item por móvel e a aba própria do criativo ("Devils Den: Decoração"). Os de madeira (e os
  de pano e de papel) soam como madeira e pedem machado; os outros, metal e picareta. Nenhum pega fogo.
- O cliente (`DevilsDenDecoracaoClient`) põe todos no recorte (o vidro sujo, as grades, as camadas, a planta seca, as roupas).

Os 39 da 1ª leva: o escritório (a mesa, a mesa de baia, a cadeira giratória, o arquivo de aço, o bebedouro de galão vazio, a copiadora, o
vaso com a planta seca, o quadro branco sem nada escrito, a papelada no chão); a vendinha (o balcão, o balcão com a caixa registradora, a
prateleira de parede, o freezer horizontal, a geladeira de bebidas, os engradados, o banquinho); o mercado (a gôndola, o caixa com a
esteira, o carrinho, a cesta, a banca de caixotes); a farmácia (a prateleira de remédios, a balança, a cadeira de espera); o hospital (a
cama de 2 blocos, a cadeira de rodas, o soro, o biombo, o armário de remédios, o carrinho de emergência, o oxigênio, o monitor apagado);
a praça (o banco, a lixeira de poste, o balanço, o escorregador, a gangorra, a mesa de jogos, o bebedouro seco).

Os 46 da 2ª leva: o shopping (o manequim sem rosto, a arara de roupas, o banco de shopping, a escada rolante parada de 2 blocos, a mesa e
a cadeira de plástico da lanchonete, o balcão de vidro); o bar e o restaurante (a mesa de bar, as cadeiras empilhadas, a sinuca de 2
blocos, as garrafas quebradas, o fogão industrial apagado, a mesa com a toalha, a cadeira de madeira); a escola (a carteira com a cadeira
presa, a mesa do professor, o quadro-negro sem nada escrito, o armário de aço, a estante de livros sem título); a igreja (o banco, o altar
simples com a toalha, sem símbolo, o ambão, o castiçal apagado, a pia batismal seca); a casa (as camas de casal e de solteiro, de 2 blocos,
o criado-mudo, o guarda-roupa, o sofá, a poltrona, a TV de tubo apagada no rack, a mesa de centro, o tapete sujo, o fogão apagado, a
geladeira, a pia seca, a mesa de jantar, a privada seca, a pia de banheiro seca, o box seco); o lixo (o saco, os sacos, o entulho solto, o
lixo espalhado, o pneu solto, a caixa de papelão). O manequim, o armário de aço, o guarda-roupa e a geladeira passam de um bloco de altura
no modelo (até 29 px); o formato fica em 16.

### Os modelos e as texturas (o lab)
- `lab/gera_texturas_decoracao.py`: 60 materiais 16 x 16 por código, cada um em duas versões (a de sempre, já velha, e a `_gasto`: a
  ferrugem, o plástico amarelado e rachado, a madeira cinza, o tecido rasgado, a prateleira quase vazia, o vidro trincado). Os de
  desenho: a tela apagada, as caixinhas de cor da prateleira (sem letra), os remédios, as garrafas, o vidro sujo, a papelada, o quadro, o
  tabuleiro, a esteira, a grade, o caixote, a planta seca, a corrente, o galão vazio; e, da 2ª leva, o quadro-negro (só as manchas do
  apagador), as lombadas dos livros (sem título), as roupas penduradas, o lixo, os cacos, o papelão (sem marca; o gasto só manchado: o
  risco cruzado parecia um sinal), o saco preto, a banda do pneu, o tampo do fogão (as bocas frias), os degraus e o azulejo.
  `--previa` salva a folha ampliada na pasta TEMP.
- `lab/gera_decoracao.py` (chama o de cima): os modelos de cubos de cada móvel (a frente no norte; o encostado com as costas em z = 16),
  o gasto (as mesmas caixas com as texturas gastas; a cama hospitalar gasta sem o colchão), o tombado (as caixas giradas 90 graus em x, a
  frente no chão: a função `tombar`), os de dois blocos (`DUPLOS`: a cabeceira e os pés), os blockstates, os modelos de item, o loot de
  cada bloco (solta a si mesmo; o de dois blocos só pela cabeceira), as tags e os nomes. A conferência do fim reprova o estado sem chave, o
  modelo ou a textura que falta e a UV fora de 0..16.
- A prévia sem o jogo: `python lab/previa_blocos.py decoracao_escritorio --mod decoracao` (e `_loja`, `_mercado`, `_farmacia`,
  `_hospital`, `_praca`, `_shopping`, `_bar`, `_escola`, `_igreja`, `_casa`, `_lixo`, ou só `decoracao` para todos): cada móvel nos três
  estados, de 3/4.

### Os cômodos (Comodos, conta pura)
Em cada y do Volume, a célula boa tem o piso firme embaixo (PISO, LAJE, as lajes com viga), o AR nela, nada sólido em cima e um teto até
3 andares acima (a regra do `lugarDeGuardar` das Ruínas). As células boas vizinhas formam o cômodo. A **porta** é o gargalo (sólido dos
dois lados num eixo, livre dos dois no outro: o vão na parede, o corredor de 1): fica fora dos cômodos e separa uma sala da outra. As
**entradas** são as células coladas numa porta ou num vão; elas e as células a 1 da escada ficam **reservadas** (nada se põe nelas). Cada
célula sabe as paredes de encostar (a mesma lista das Ruínas: não o vidro, a grade, o portão) e, desde a 2ª leva, os **vidros** (a
vitrine, a janela). A praça e o parque usam o `aoAr`: o y 1, sobre a calçada, o chão, o piso, o concreto ou o entulho, sem teto.

### O ambiente de cada cômodo (Ambiente e Interiores.ambientes)
`Ambiente.doTipo` dá o de base (switch sem default: o tipo novo das Ruínas não compila sem a linha dele): a TORRE, a TORRE_DE_CONTROLE e
a ESTACAO são escritório; a LOJA, a CONVENIENCIA e o POSTO, vendinha; o MERCADO, a FARMACIA; o HOSPITAL, recepção; o PARQUE e a PRACA,
praça; o SHOPPING e o TERMINAL, shopping; a ESCOLA; a IGREJA; a CASA, o SOBRADO e o EDIFICIO, casa. A DELEGACIA e os BOMBEIROS esperam
a 3ª leva. O PRESIDIO (M4A3, 16/10/2026; proposta do agente) é a CELA: só o cômodo fechado de 4 a 12 células (a cela com a porta de
grade fechada) ganha a cama de solteiro e a privada (às vezes a papelada); a cela arrombada se junta ao corredor e fica sem móvel, e o
corredor, a administração e a sala da revista também (o refeitório não existe no desenho: anotado para a 3ª leva). `Interiores.ambientes` resolve cômodo a cômodo (todos os sorteios com o sal das caras, à parte do dos móveis):
- o HOSPITAL: o maior cômodo do térreo (mais de 30 células) é a recepção; o resto, os quartos;
- a LOJA: a **cara** sorteada no térreo (a vendinha 30%, a roupa 20%, o bar 20%, o restaurante 15%, a lanchonete 15%; o saque, 12%, só
  na vendinha); o andar de cima é a casa do dono;
- o SHOPPING (e o TERMINAL): o cômodo de 120 células ou mais é o corredor; os outros de 8 ou mais, as lojas, cada uma com a cara dela (a
  roupa 40%, a lanchonete 20%, os eletrônicos 20%, a vendinha 20%); o maior de cima (40 ou mais), a praça de alimentação;
- a CASA, o SOBRADO e o EDIFICIO, andar a andar: o maior é a sala, o segundo a cozinha, o resto quartos, o menor de até 12 o banheiro;
  o cômodo único de 12 ou mais, a quitinete; o andar de cima da casa e do sobrado, só quartos (e o banheiro); o térreo grande do edifício
  (mais de 40), uma loja (a cara do shopping).

### As receitas e as regras (Interiores)
O sorteio é próprio (o `SAL` da decoração com a semente do prédio): não mexe no desenho. Cada cômodo tem um Arranjo, e cada móvel entra
por ele (`por`) só se:
- a célula é do cômodo, não está reservada e está vazia;
- cabe na **densidade**: os móveis que fecham o caminho cobrem no máximo de 15% (o prédio destruído) a 40% (o inteiro) do piso;
- o **caminho** continua aberto: das entradas se chega a 80% (`CAMINHO`) do piso livre; senão o móvel sai.
O estado de cada móvel: o tombado de 5% a 35% (mais no prédio destruído; 50% na vendinha saqueada), o gasto de 30% a 80%, o resto
inteiro. As receitas: a CORRIDA (móveis lado a lado numa parede, virados para dentro; as prateleiras e as araras também no vidro), o
CANTO, a VITRINE (os manequins colados no vidro, olhando a rua), as FILEIRAS ao longo do lado comprido (as gôndolas, as baias), a
BANCADA (as fileiras viradas para uma frente, com o corredor: as carteiras para o quadro, os bancos para o altar, as cadeiras da recepção
para a fachada), o BALCÃO a 2 ou 3 passos da entrada, virado para ela (na recepção, da porta da FRENTE: as entradas a até 2 da beira do
lado da fachada), com as BANQUETAS do lado do freguês no bar e na lanchonete, os CAIXAS do mercado, a ILHA (a mesa com a cadeira), o
GRUPO de mesas do escritório (2 ou 3 mesas e as de trás, frente a frente, com as cadeiras de fora), a MESA com as cadeiras em volta (o
bar, o restaurante, a lanchonete, a praça de alimentação, a cozinha), as CAMAS na parede (o soro e o monitor ao lado da hospitalar; o
criado-mudo ao lado da de casa), o de dois blocos na parede (a escada rolante) e solto (a sinuca), os BANCOS e o PARQUINHO da praça e o
SOLTO. A sala põe o sofá de frente para a TV, a 3 ou 4, com a mesa de centro no meio; a cozinha põe o fogão e a geladeira ao lado da pia;
a igreja põe o altar no meio do fundo (o encosto mais longe da porta da frente), os castiçais dos lados e o ambão.

### No mundo (Mobiliar)
O gancho `Estrada.DEPOIS` (registrado no `DevilsDenDecoracao`): em cada chunk, os prédios com ambiente que encostam nele, os móveis deles
(guardados pela semente do prédio, até 1.500 prédios; esquecidos no LOAD do mundo) que caem no chunk. Cada um só entra se o mundo tem
**ar** ali e o bloco de baixo tem a face de cima firme; nunca nas células dos veículos (o `veiculos`: os de antes do
`Estacionar.veiculosDoChunk` e o avião e os jogados do `QuedasNaMetropole.perto`), porque a ordem dos ganchos do Fabric não é garantida.
O de dois blocos entra inteiro ou não entra: o Interiores só o deixa dentro de um chunk, e o Mobiliar põe as duas metades juntas quando
passa a cabeceira (confere o ar, o apoio e o veículo das duas). Antes da revisão de 15/10/2026 cada metade conferia o ar da outra, e a
segunda achava a primeira já posta: saía meia cama. O prédio cuja conta falha fica sem móveis, e o chunk cuja conta dos veículos falha
fica com os móveis que já entraram, com um aviso no log: a geração não cai. À mão, o item do de dois blocos põe as duas metades.

### O lixo nas calçadas (LixoNasRuas)
Conta pura: em cada coluna de **calçada** das ruas das cidades (a rua da vila e a avenida; a mesma regra da Estrada, o `Leito.faixa`;
nunca a pista, o canteiro, a rodovia nem a ferrovia; a coluna é de quem a Estrada dá, o menor |lado| entre as ruas e as rodovias, então
onde a rua chega na rodovia a pista da rodovia ganha; perto do trilho, nada), com 4% de chance (`CHANCE`), um monte: os sacos (30%), o lixo espalhado (24%), o
entulho (14%), o pneu solto (12%), a caixa de papelão (12%), a papelada (8%); o rumo e o estado também saem da posição. O Mobiliar acha o
topo da calçada pela conta (o greide da rua e o `Leito.topoDaCalcada`, como os bicicletários; não o heightmap, que punha o lixo no teto do
ponto de ônibus) e só põe onde o topo é um bloco inteiro (na laje de meio bloco ficaria voando), o mundo tem ar e não há veículo.
⚠ Só nos chunks novos.

## Onde quebra, e como se percebe
- **O cubo roxo no jogo:** um móvel no enum sem os JSON (rodar `python lab/gera_decoracao.py`); o BlocosDaDecoracaoTest reprova antes.
- **Um tipo novo de prédio (o presídio, o quartel, a fábrica):** o `Ambiente.doTipo` não compila sem a linha dele (de propósito).
- **O cômodo vazio demais:** o cômodo pode ter virado passagem (o gargalo: o corredor de 1 e o vão entre a escada e a parede não recebem
  nada) ou a densidade do prédio destruído chegou no teto. A prévia mostra as entradas (os pontos verdes).
- **Pouco lixo na calçada:** a calçada com a laje de meio bloco não recebe (o topo não é inteiro); a metade das calçadas, mais ou menos.

## O que conferir antes de mexer
- Os testes: `ComodosTest` (os casos desenhados à mão), `InterioresTest` (200 prédios de cada tipo, 40 das torres, dos hospitais, dos
  edifícios e dos shoppings: o AR, o piso, as entradas, a escada, o de dois blocos inteiro e dentro de um chunk, o caminho, a densidade, o mesmo resultado duas
  vezes, os móveis de cada ambiente das duas levas; o destruído com menos móveis e mais tombados; os retoques: as mesas do escritório
  agrupadas, o balcão da recepção a até 4 da fachada, a prateleira no vidro), `LixoNasRuasTest` (só na calçada, a rodovia limpa, a pista da rodovia
  ganha da calçada da rua no encontro, de tudo um pouco), `BlocosDaDecoracaoTest` (os arquivos de cada móvel, as duas partes do de dois blocos, a madeira do Java igual à tag do
  machado) e `PreviaDosInterioresTest` (as plantas baixas, abaixo).
- **As prévias sem o jogo:** o `PreviaDosInterioresTest` escreve a planta baixa de um andar mobiliado de cada ambiente
  (`decoracao_mercado.png`, `_farmacia`, `_vendinha`, `_conveniencia`, `_hospital_terreo`, `_hospital_quartos`, `_escritorio`, `_parque`,
  `_praca`; da 2ª leva, `_loja_roupa`, `_loja_bar`, `_loja_restaurante`, `_loja_lanchonete`, `_shopping_terreo`, `_shopping_alimentacao`,
  `_escola`, `_igreja`, `_casa`, `_sobrado_cima`, `_edificio`) e a rua com o lixo (`decoracao_lixo_nas_ruas.png`), na pasta da variável
  DEVILSDEN_PREVIAS, ou em `java.io.tmpdir/devilsden-previas-decoracao`.
- **No jogo:** `/dd decoracao vitrine` (os 85, 17 por linha), `/dd decoracao ir AMBIENTE INDICE` (a câmera dentro do cômodo mais
  mobiliado), `/dd decoracao lixo INDICE` (a câmera na calçada, olhando um monte) e `/dd decoracao contar RAIO NOME` (o `IrNaDecoracao` do
  devilsden_dev); os roteiros são o `mods/dev/roteiros/decoracao-1.txt` e o `decoracao-2.txt` (mundo novo).
- Os números (a densidade, o caminho, as chances do estado, das caras e do lixo, as receitas) são proposta do agente, para o dono revisar.

Vizinhos: [[00-mapa]] · [[08-cidades-e-estradas]] · [[09-os-carros]] · [[05-ferramentas-de-teste]]   Origem: [[ambientacao-e-a-base]] · [[arte-texturas-e-modelos]] · [[nada-com-cara-de-padrao]] · [[loot-overhaul-futuro]] · [[props-junto-dos-veiculos]]
