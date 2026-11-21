# As linhas do 00-mapa.md que esperam a Q8

atualizado: 21/11/2026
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
```

## A L0, o tronco do loot (19/11/2026)

```
- "quais tabelas de loot existem, que id cada móvel, veículo ou bloco grava, e como se vasculha um bloco sem ficha?" → [[22-o-loot]].
| [[22-o-loot]] | o loot da Alpha jogável (a frente L0, 19/11/2026; o gerador `lab/gera_loot.py`, as Ruínas, a Terra e o dev): as 68 tabelas (os 14 ids de hoje como a mistura dos papéis do lugar, o papel × o nível, o cofre fechado, o vasculhar, os veículos, a carga), só comida, espadas, armaduras e o escudo, sempre gastos; os ids na `TabelasDoLoot`; o vasculhar comum (`Vasculhar`: a marca no anexo do chunk com o `setUnsaved`); as receitas do baú e o baú bônus fora; o censo do mundo (`/dd loot censo`) |
```

## A S2, o pacote 1: o gerador do vento (20/11/2026)

```
- "por que o vento repetia, como o vento novo não se repete (a cama em segmentos, as gêmeas de dentro, o assobio em laços primos, as
  rajadas) e o que o motor do cliente toca?" → [[23-o-som]] (a seção 1).
| [[23-o-som]] | o som da Alpha jogável (desde 20/11/2026): nesta versão, o vento que não se repete da S2, o pacote 1 (o gerador `lab/gera_sons.py vento` com `lab/vento/`: a cama de 24 segmentos estéreo de 20 a 40 s com as pontas de potência igual, as 24 gêmeas de dentro abafadas com as mesmas lufadas, o assobio em laços circulares de 31, 37 e 43 s, as 36 rajadas com posição; o manifesto e os 88 eventos do sounds.json; a prova dos 10 min pela autocorrelação; a costura com o motor do pacote 2); a S0 (o som de cada material) e a S1 (o eco) escrevem as seções delas |
```

## A S2, o pacote 2: o motor do vento no cliente e o humor das ruínas (20/11/2026)

A linha da porta é a do pacote 1 com a descrição trocada; o pacote 2 acrescenta duas perguntas:

```
- "como o motor do cliente toca o vento (a cama, a gêmea pela exposição com as paredes, o assobio, as rajadas por Poisson, a pausa), o
  que a altura, a tempestade e a noite mudam, e como o vento cai pelo Medo, morre no presságio e abre espaço no chamado?" → [[23-o-som]]
  (as seções 1.8 a 1.10, 1.14).
- "a música do jogo toca à noite? o que o escuro das ruínas e das cavernas tocam no lugar do ambient.cave?" → [[23-o-som]] (as seções
  1.10 e 1.11).
| [[23-o-som]] | o som da Alpha jogável (desde 20/11/2026): nesta versão, o vento que não se repete da S2: o pacote 1 (o gerador `lab/gera_sons.py vento` com `lab/vento/`: a cama de 24 segmentos, as gêmeas de dentro, o assobio em laços de 31, 37 e 43 s, as 36 rajadas, o manifesto, a prova dos 10 min pela autocorrelação) e o pacote 2 (o MOTOR no cliente da Atmosfera: o `MotorDoVento` e as classes puras do pacote `vento`, o relógio que para na pausa, a exposição com as paredes, a altura, a tempestade, a noite; a queda pelo Medo, o presságio e o chamado, o contrato com a V5 e a V6; a música do jogo fora à noite, a Q28; o comando de cliente `ddc som`; o humor das ruínas no `mood_sound` dos 5 biomas, `lab/vento/ruina.py`; as provas e o não feito); a S0 (o som de cada material) e a S1 (o eco) escrevem as seções delas |

## A V6, os sons da criatura (20/11/2026)

```
- "como a criatura soa (a voz pelo genoma, as 3 camadas pela distância, a silenciosa, os passos com o material do chão), de onde vêm os
  sons e como se troca um som (o portão da licença, a Q15)?" → [[23-o-som]] (a seção da V6).
| [[23-o-som]] | o som da Alpha jogável: nesta versão, os sons da criatura (a V6, 20/11/2026: o cliente de quem ouve decide a camada, o volume pela curva, a silenciosa, o tom e o pedaço pelo genoma; os passos com o material do chão; as tomadas do ElevenLabs cortadas pelo `lab/sons_da_criatura.py` a partir da lista `lab/criaturas/sons_da_criatura.json`, 159 .ogg com os créditos) e o portão da licença (o `--portao`: o zip publicado só com o sim do dono; a reserva CC0 e a dos sons do jogo por referência) |
```

## A L3, as Ruínas guardam (20/11/2026)

A linha da porta é a mesma do doc 22 (a L0); a L3 só acrescenta a pergunta e o pedaço do fim da descrição:

```
- "que bloco das Ruínas guarda loot (o contêiner, a caixa militar, as lixeiras...), qual não guarda e por quê?" → [[22-o-loot]] (a seção da L3).
(no fim da descrição do [[22-o-loot]]:) ; as Ruínas guardam (a L3, 20/11/2026): os 23 candidatos guarda ou não e por quê, o clique pelo
`UseBlockCallback` no pacote `guardam` (a porta do contêiner 2 × 2, a banca de jornal, a caçamba de entulho e o guichê num sorteio só), o
`/dd loot ruinas`
## A V5, o pacote 1 (20/11/2026)

```
- "como o diretor faz a noite (a escalada da N1 à N8, a noite pesada, a caçada que não para e a pista dosada, os vultos e os sinais, o
  Medo, a graça) e como a noite aparece ao jogador (os títulos, as conquistas, o kit, o que cai de noite, o CSV do /dd criatura registrar)?"
  → [[21-as-criaturas]] (a seção 6).
| [[21-as-criaturas]] | (a mesma linha, com o diretor) as criaturas da noite: a V5, o pacote 1 (a mente pura e o plano por semente, a escalada, a noite pesada, a caçada que não para, a pista dosada, a graça, a encenação do vulto e da revelação, os sinais do mundo, o Medo, a Escuridão no auge, os títulos, as 8 conquistas, o kit, o que cai de noite, o registro e os comandos do diretor) |

```

## A V4, o pacote 2: o abrigo (20/11/2026)

```
- "o que a criatura faz com o abrigo do jogador (o roer só do que ele pôs, as portas e o vidro por noite, a fogueira que queima lenha, o
  caminho que foge do calor e prefere o escuro, as trapaças e a saída de emergência)?" → [[21-as-criaturas]] (a seção 4).
| [[21-as-criaturas]] | (a mesma linha, com o abrigo) as criaturas da noite: a V4, o pacote 2 (a navegação e o avaliador do calor e da luz, a fogueira com lenha, a marca do posto num anexo de chunk, o roer pela dureza da N2, as portas e o vidro por noite, as trapaças, a saída de emergência e a nota da madeira morta ao dono) |
```

## A V1, o pacote 2 (20/11/2026)

```
- "como a criatura da noite é desenhada no jogo (a biblioteca de peças lida no recarregar, a árvore por indivíduo com a forma assada, a pele
  preta em cinza × a tinta dos genes, o nível de detalhe, o custo medido) e onde o fenótipo da V2 e o animador da V3 entram?" →
  [[21-as-criaturas]] (a seção 2, de 2.6 a 2.12).
| [[21-as-criaturas]] | (a mesma linha, com o corpo no jogo) as criaturas da noite: a V1, o pacote 2 (a biblioteca lida em tempo de jogo, a árvore por indivíduo guardada por semente e volta, o rascunho para o fenótipo da V2 e a chamada vazia `MontagemDoFenotipo`, a ordem do quadro, a pele de 4 bases e 4 camadas úmidas, o nível de detalhe pelo tipo, as faces de dentro, a vitrine e o custo medido) |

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

## A S2, o pacote 1: o gerador do vento (20/11/2026)

```
- "por que o vento repetia, como o vento novo não se repete (a cama em segmentos, as gêmeas de dentro, o assobio em laços primos, as
  rajadas) e o que o motor do cliente toca?" → [[23-o-som]] (a seção 1).
| [[23-o-som]] | o som da Alpha jogável (desde 20/11/2026): nesta versão, o vento que não se repete da S2, o pacote 1 (o gerador `lab/gera_sons.py vento` com `lab/vento/`: a cama de 24 segmentos estéreo de 20 a 40 s com as pontas de potência igual, as 24 gêmeas de dentro abafadas com as mesmas lufadas, o assobio em laços circulares de 31, 37 e 43 s, as 36 rajadas com posição; o manifesto e os 88 eventos do sounds.json; a prova dos 10 min pela autocorrelação; a costura com o motor do pacote 2); a S0 (o som de cada material) e a S1 (o eco) escrevem as seções delas |

## A V5, o pacote 1 (20/11/2026)

```
- "como o diretor faz a noite (a escalada da N1 à N8, a noite pesada, a caçada que não para e a pista dosada, os vultos e os sinais, o
  Medo, a graça) e como a noite aparece ao jogador (os títulos, as conquistas, o kit, o que cai de noite, o CSV do /dd criatura registrar)?"
  → [[21-as-criaturas]] (a seção 6).
| [[21-as-criaturas]] | (a mesma linha, com o diretor) as criaturas da noite: a V5, o pacote 1 (a mente pura e o plano por semente, a escalada, a noite pesada, a caçada que não para, a pista dosada, a graça, a encenação do vulto e da revelação, os sinais do mundo, o Medo, a Escuridão no auge, os títulos, as 8 conquistas, o kit, o que cai de noite, o registro e os comandos do diretor) |

```

## A G0, os gráficos: a base (20/11/2026)

```
- "por que a cancela, os fios e os aviões sumiam com a sombra do Iris, e como a guarda do quadro abre uma passada em cada setupRender?"
  → [[24-os-graficos]] (a seção 1).
- "como pôr o Sodium e o Iris no jogo de teste (a chave -Pdevilsden.render, o cache local, as bibliotecas que o Loom tira), quanto FPS
  eles dão nas 3 cenas da E1 e o que quebra com eles (a neblina, a Atmosfera, os nossos desenhistas)?" → [[24-os-graficos]] (as seções 2 a 5).
| [[24-os-graficos]] | os gráficos da Alpha jogável (desde 20/11/2026): nesta versão, a base da G0 (a guarda do quadro consertada para a sombra do Iris, com a `ContaDaGuarda` pura e o teste, e a prova antes e depois; a chave `-Pdevilsden.render` do dev, que põe o Sodium 0.5.13 e o Iris 1.7.6 do cache local no `runClient`; o FPS das 3 cenas da E1 com cada um contra a base; as regressões lado a lado e o como medir de novo); a G1 (o shader) e a G3 (os degraus) escrevem as seções delas |
```

## A G3, os gráficos: o menu Qualidade gráfica (21/11/2026)

```
- "como o jogador escolhe a qualidade gráfica (os 5 degraus do Mínimo ao Ultra, o que cada um muda, o Personalizado), o que a 1ª abertura
  sugere pela placa, e por que nenhum degrau mexe na simulação, nas entidades ou no brilho?" → [[24-os-graficos]] (a seção 7, de 7.1 a 7.4).
- "como o Devils Den Shaders chega ao jogador e se atualiza (o zip dentro do jar do devilsden_graficos, o preLaunch, o hash, o .zip.txt
  intocado), e quais padrões o YOSBR põe na 1ª abertura?" → [[24-os-graficos]] (a seção 7, 7.5 e 7.6).
| [[24-os-graficos]] | (a mesma linha, com a G3) os gráficos da Alpha: o menu Qualidade gráfica do mod devilsden_graficos (os 5 degraus, a tela e o botão nas opções, o Personalizado, a 1ª abertura com a sugestão pela placa e o use fones, as pontes do Sodium e do Iris, a entrega do shader no preLaunch com o hash, os padrões do YOSBR, o ddc graficos, o FPS dos degraus nas 3 cenas) |
```
