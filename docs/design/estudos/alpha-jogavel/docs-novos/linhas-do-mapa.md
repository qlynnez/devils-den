# As linhas do 00-mapa.md que esperam a Q8

atualizado: 20/11/2026
cobre: as linhas da porta `docs/arquitetura/00-mapa.md` que as frentes da Alpha escreveram para os docs novos (21 a 24); elas entram no mapa, e os docs vão para `docs/arquitetura/`, depois que o dono responder a Q8 (a porta da CurseForge de 30/10/2026 tem o `00-mapa.md` modificado e fora do Git)

## A V1, o pacote 1 (19/11/2026)

```
- "como a criatura da noite vira modelo do jogo (o corpo do Trailer 3, as formas A, B e C, as poses) e em que formato a biblioteca de peças
  é escrita?" → [[21-as-criaturas]].
| [[21-as-criaturas]] | as criaturas da noite (a Alpha jogável, desde 19/11/2026; o mod Criaturas): nesta versão, o corpo do Trailer 3 convertido para o jogo (a V1, o pacote 1: os 44 ossos, os 47 caroços, as formas A, B e C e as 4 poses, conferidos contra o Blender) e o formato 1 da biblioteca de peças em `.bbmodel` (o contrato do pacote 2, da V2 e da V3) |
```

## A V0, o tronco da criatura (20/11/2026)

```
- "como a criatura da noite nasce, some e não morre (a entidade sem disco, o diretor mínimo, a noite por faixa do relógio, o sono, o /dd
  criatura) e quais são os contratos e os encaixes que a V1 a V6 completam?" → [[21-as-criaturas]] (a seção 1).
| [[21-as-criaturas]] | (a mesma linha da V1, com o tronco) as criaturas da noite (a Alpha jogável, desde 19/11/2026; o mod Criaturas): o tronco da V0 (a entidade que nunca vai para o disco, o genoma aplicado depois do construtor, o "não morre", o desenho a 96 blocos, o diretor mínimo e o EstadoDaNoite, o sono, o tipo de dano, os contratos e os encaixes da V1 à V6, o GameTest) e o corpo do Trailer 3 e o formato 1 da biblioteca de peças da V1 |
```

## A V2, o pacote 1 (20/11/2026)

```
- "como a criatura da noite nunca é a mesma duas vezes (o genoma, a assinatura grossa, a memória do jogador, os temperamentos, o crescer
  pelas noites) e como ela volta mudada do atordoamento?" → [[21-as-criaturas]] (a seção 3).
| [[21-as-criaturas]] | (a mesma linha, com a variedade) as criaturas da noite: a V2, o pacote 1 (o genoma da Alpha com os 27 eixos e os 12 encaixes, a assinatura grossa de 11,3 milhões de classes, a memória por jogador e a escolha da semente pela noite, os 5 temperamentos, o timbre, a volta mudada no formato 2 e o fenótipo, o contrato do pacote 2) |

## A L0, o tronco do loot (19/11/2026)

```
- "quais tabelas de loot existem, que id cada móvel, veículo ou bloco grava, e como se vasculha um bloco sem ficha?" → [[22-o-loot]].
| [[22-o-loot]] | o loot da Alpha jogável (a frente L0, 19/11/2026; o gerador `lab/gera_loot.py`, as Ruínas, a Terra e o dev): as 68 tabelas (os 14 ids de hoje como a mistura dos papéis do lugar, o papel × o nível, o cofre fechado, o vasculhar, os veículos, a carga), só comida, espadas, armaduras e o escudo, sempre gastos; os ids na `TabelasDoLoot`; o vasculhar comum (`Vasculhar`: a marca no anexo do chunk com o `setUnsaved`); as receitas do baú e o baú bônus fora; o censo do mundo (`/dd loot censo`) |
```

## A S0, o pacote 1 (20/11/2026)

```
- "que material (e que som) tem cada móvel da decoração, cada variante e cada bloco das Ruínas e do Carro, e como a estimativa decide?"
  → [[23-o-som]] (a seção "O som de cada material").
| [[23-o-som]] | o som da Alpha jogável (desde 20/11/2026; a S0, o pacote 1): o material de cada bloco para o som pelo `lab/materiais_da_decoracao.py` (a estimativa pelos modelos: o volume, o que se pisa e o que se bate; os ajustes do agente; as 5 dúvidas do dono; as Ruínas e o Carro pelo som de hoje, pelo nome e pelo estado; as camadas finas), a tabela `lab/materiais_da_decoracao.tsv` e o bloco do `MateriaisDaMobilia` que o pacote 2 grava |
```

## A S0, o pacote 2 (20/11/2026)

A linha do [[23-o-som]] da S0, o pacote 1, troca por esta (e a pergunta ganha a segunda):

```
- "que material (e que som) tem cada móvel da decoração, cada variante e cada bloco das Ruínas e do Carro, e como a estimativa decide?"
  → [[23-o-som]] (a seção "O som de cada material").
- "que som toca cada material (o passo, o quebrar, o abrir e o fechar), e como se mede?" → [[23-o-som]] (as seções "Os materiais" e
  "O som medido").
| [[23-o-som]] | o som da Alpha jogável (desde 20/11/2026; a S0): o material de cada bloco (o `lab/materiais_da_decoracao.py`: a estimativa pelos modelos, os ajustes, as 5 dúvidas do dono, as Ruínas e o Carro, as camadas finas; a tabela `.tsv`) e o som de cada material no núcleo (o `SonsDosMateriais`: os 10 SoundTypes do jogo e os 5 nossos, o abrir e o fechar, as tags `devilsden_nucleo:som/*`, o material de um estado; o `SomDoEstado`), o `MateriaisDaMobilia` gerado, as Ruínas e o Carros pelo material, a tag do passo das camadas finas e a medida da fonte (o `lab/som_dos_materiais.py`) |
```
