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

## A V6, os sons da criatura (20/11/2026)

```
- "como a criatura soa (a voz pelo genoma, as 3 camadas pela distância, a silenciosa, os passos com o material do chão), de onde vêm os
  sons e como se troca um som (o portão da licença, a Q15)?" → [[23-o-som]] (a seção 1).
| [[23-o-som]] | o som da Alpha jogável: nesta versão, os sons da criatura (a V6, 20/11/2026: o cliente de quem ouve decide a camada, o volume pela curva, a silenciosa, o tom e o pedaço pelo genoma; os passos com o material do chão; as tomadas do ElevenLabs cortadas pelo `lab/sons_da_criatura.py` a partir da lista `lab/criaturas/sons_da_criatura.json`, 159 .ogg com os créditos) e o portão da licença (o `--portao`: o zip publicado só com o sim do dono; a reserva CC0 e a dos sons do jogo por referência) |
```

## A L3, as Ruínas guardam (20/11/2026)

A linha da porta é a mesma do doc 22 (a L0); a L3 só acrescenta a pergunta e o pedaço do fim da descrição:

```
- "que bloco das Ruínas guarda loot (o contêiner, a caixa militar, as lixeiras...), qual não guarda e por quê?" → [[22-o-loot]] (a seção da L3).
(no fim da descrição do [[22-o-loot]]:) ; as Ruínas guardam (a L3, 20/11/2026): os 23 candidatos guarda ou não e por quê, o clique pelo
`UseBlockCallback` no pacote `guardam` (a porta do contêiner 2 × 2, a banca de jornal, a caçamba de entulho e o guichê num sorteio só), o
`/dd loot ruinas`
```
