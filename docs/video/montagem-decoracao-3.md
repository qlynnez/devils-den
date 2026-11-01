---
title: A montagem da decoração parte 3 — as fotos das ondas 2 e 3 cortadas na batida da música
atualizado: 01/11/2026
cobre: o pedido, a análise, o plano, o levantamento e o registro do post sobre a decoração parte 3: as ~300 fotos das pranchas das ondas 2 e 3 (o zip do dono), agrupadas por tema, cortadas na batida de "I Believe You, But My Tommy Gun Don't" (Ghostemane), com o texto do tema, o VHS de vez em quando e os cortes secos
---

# A montagem da decoração parte 3

## 1. O pedido (o dono, 01/11/2026)

Um post focado na **decoração**, "onde estamos gastando mais tempo e recursos". O material é do dono: o zip `Conteúdo.zip` com as
"imagens únicas das pranchas" que a sessão do desenvolvimento gerou (mais de 400) e a música de fundo, "I Believe You, But My Tommy
Gun Don't" (Ghostemane). Nas palavras dele: "a ideia não é fazer algo muito complexo como nas últimas vezes, mas apenas uma edição que
siga a batida da música, exibindo as fotos por onda", com "um texto simples indicando o tema da sequência: ambulâncias, hospitais,
mineradoras, aeroportos, etc." e a edição simples: "às vezes um efeito VHS, às vezes um corte abrupto, com transições entre várias
fotos". O que cada onda representa: o agente do desenvolvimento explica (o dono sugeriu perguntar a ele). Durante o levantamento, o
dono liberou o teto de 75% da cota semanal **só para esta criação** ([[cota-semanal-ate-75]]).

## 2. A análise

- **As ondas, de onde saíram.** O LEIA da decoração parte 3 (`docs/design/estudos/decoracao3/LEIA.md`), escrito pelo próprio agente
  do desenvolvimento e pelo integrador, descreve cada frente linha a linha. Por isso não mandei mensagem à sessão "Modpack Dev": a
  resposta já está escrita, e um turno dela gastaria a mesma cota semanal. Se algum tema abaixo estiver errado, o dono corrige e eu
  troco o texto.
  - **Onda 2:** a 2B (as bases militares por fora: as barracas, os bloqueios, a queda do helicóptero, o radar, a parabólica), a 2R
    (a rua e o metrô: a sirene, a banca, o abrigo, a calçada, a estação, a catraca, o guichê, a tampa de bueiro, o sanfonado), a 2C
    (os veículos dos serviços públicos: a ambulância, o camburão, o pátio de apreensão, o desencarcerador, e no aeroporto o caça, o
    rebocador e as malas), a 2S (a saúde: os setores do hospital; e os interiores da base: o beliche, o baú, os paióis) e a 2A (a
    emergência: os bombeiros, a delegacia e o presídio; e o aeroporto por dentro: a esteira, o raio-x, o pórtico, o painel, a fila do
    último voo).
  - **Onda 3:** a 3O (a indústria e a energia por fora, a mina, a cerca e a porteira), a 3R (a rua, a obra, a praça e a rodovia: a
    fita, o cartaz, a barricada, o andaime, a caçamba, o coreto, a borracharia, a defensa, a cruz, o ponto de táxi) e a 3C (os
    veículos: a escavadeira e a pá carregadeira na mina, a carroça, as bicicletas, o táxi e o mototáxi, o vagão do metrô por dentro,
    o carro-forte).
  - A onda 1 não está no zip.
- **O zip**: 411 imagens. **307 fotos de cena** (960 x 600 quase todas; 48 de 854 x 480 e 25 de 960 x 540), **68 "vitrines"** (o
  objeto exposto numa bancada de teste no deserto, todas as variantes lado a lado) e **36 pranchas** (as folhas montadas para o
  dono, com as legendas do desenvolvimento em letra miúda).
- **A música**: 2 min 31,8 s, **120 batidas por minuto** (uma batida a cada 0,5 s = 12 quadros a 24 quadros/s, a conta fecha
  inteira). As partes, pela energia medida: a introdução calma até 16 s; a **pancada aos 16 s**, cheia até 80 s; uma **pausa quase
  em silêncio de 80 a 84 s**; cheia de novo de 84 a 132 s; e o fim em queda de 132 a 151,8 s.
- **O formato vertical** (1080 x 1920): as fotos são deitadas (16:10). Cortá-las para ficarem em pé perderia 2/3 da foto. Por isso
  a foto entra **inteira, na largura do vídeo** (1080 x 675, no meio), e o resto da tela é a mesma foto ampliada, desfocada e
  escurecida. O texto do tema fica acima da foto e o @ do dono abaixo, dentro da área que o Instagram não cobre.
- **O texto**: a nossa fonte em pixel (`lab/video/titulos.py`), em minúsculas com a primeira maiúscula, porque as maiúsculas da
  fonte não têm acento. Ganha as letras que faltam (â, ê, ô, ú, a vírgula).
- **Sem voz e sem efeito sonoro**: só a música, como o dono pediu ("não algo muito complexo").

## 3. O plano

`lab/video/montagem_d3.py`, em Python (numpy, Pillow, scipy) e ffmpeg, com o VHS de `pos.py` e a fonte e o logo de `titulos.py`.
O trabalho fica em `C:\Users\pedro\.devilsden-build-video\video\decoracao-3\` (fora do Git e do OneDrive). A entrega vai para
`docs/video/reels/montagem-decoracao-3/`.

**Os temas, na ordem das ondas** (o texto que aparece; as fotos de cada um, pelo nome do arquivo):

| # | onda | o texto na tela | fotos no vídeo | tempo |
|---|---|---|---|---|
| 1 | 2B e 2S | Bases militares | 39 | 16,1 a 30,1 s |
| 2 | 2R | Ruas e metrô | 36 | 30,1 a 44,1 s |
| 3 | 2C | Ambulâncias e viaturas | 17 | 44,1 a 50,1 s |
| 4 | 2S | Hospitais | 24 | 50,1 a 58,1 s |
| 5 | 2A | Bombeiros, delegacias e presídios | 21 | 58,1 a 66,1 s |
| 6 | 2A e 2C | Aeroportos | 40 | 66,1 a 80,1 s |
| 7 | 3O | Indústria e energia | 25 | 84,1 a 96,1 s |
| 8 | 3O e 3C | Mineradoras | 12 | 96,1 a 102,1 s |
| 9 | 3O e 3R | Rodovias | 20 | 102,1 a 112,1 s |
| 10 | 3R | Obras, praças e barricadas | 23 | 112,1 a 122,1 s |
| 11 | 3C e 3R | Táxis, bicicletas e carroças | 21 | 122,1 a 132,1 s |

Mais as 8 fotos da introdução (8 a 16 s) e as 8 do fim (132 a 140 s): **294 fotos**, todas as de cena do zip (as vitrines e as
pranchas ficam de fora). A foto que abre cada tema e as da introdução e do fim saíram da conferência das folhas de contato (as listas
`ABRE`, `INTRO` e `FIM` do script).

**A montagem na música:**
- **0 a 16 s (a introdução):** o chiado da fita, o logo do Devils Den e "Decoração · parte 3", com o VHS forte; depois umas fotos
  lentas (2 batidas cada), crescendo até a pancada.
- **16 a 132 s (as partes cheias):** os 11 temas em sequência. Cada tema entra com o texto e uma falha de VHS. Depois as fotos
  **cortam na batida**. Duas fotos do mesmo objeto (de frente e de cima, de um lado e do outro) cortam em meia batida, e as famílias
  de variantes (os coretos, as sirenes, as tampas, as porteiras) passam em **rajada**, em quarto de batida. A cada 4 compassos, um
  compasso de VHS; a cada outros 4, um clarão no corte. Cada foto ganha um empurrão curto no corte e um deslize lento, para não ficar
  parada.
- **80 a 84 s (a pausa):** a imagem congela com o VHS (o tracking falhando, o chiado). A música volta e o tema seguinte entra de
  pancada.
- **132 a 151,8 s (o fim):** as últimas fotos mais lentas, o logo, "Em desenvolvimento" e o @, apagando com a música.

**Escolhas padrão, que o dono pode trocar na revisão:**
1. **As vitrines ficam de fora** (as 68 e as 13 "blocos" da 2B, os objetos em fila no asfalto): têm cara de bancada de teste, e as
   ~290 fotos de cena já enchem a música. Mudança feita na conferência das folhas de contato, depois do plano, que as punha em
   rajadas no fim de cada tema; se o dono quiser, entram assim.
2. **As pranchas ficam de fora**: são as mesmas fotos, com as legendas miúdas do desenvolvimento, ilegíveis no celular.
3. **A música inteira (2 min 32 s)**: cabem as ~300 fotos. Um corte curto (até a pausa, ~84 s) mostraria ~180.
4. **O nome do post** (para a legenda, que vem depois): pela regra do dono, um trailer é "Trailer N" em sequência. Esta montagem
   não é cinema, é o desenvolvimento. Fica a pergunta: Trailer 4 (e os biomas passam a ser o 5), ou um tipo novo (por exemplo,
   "Diário de Desenvolvimento" ou "Bastidores")? O vídeo não depende disso, porque não mostra o número.

## 4. O levantamento

- **Na máquina**: as fotos (extraídas em `decoracao-3\fotos\Conteúdo\`, 411 arquivos), a música (`decoracao-3\musica.mp3`), o
  ffmpeg, o Python com numpy, Pillow e scipy, o VHS e a fonte. Não falta nada: nenhum download, nenhuma voz, nenhum som do ElevenLabs.
- **A máquina**: sem Blender. O render é ~3.650 quadros de 1080 x 1920 em Python, ~10 a 20 min.
- **A estimativa (01/11/2026, 10:10)**: **~1,0 a 1,5 M tokens** e **~1,5 a 2 h** até o mp4, mais a revisão. Na cota semanal,
  **~4 a 8 pontos** (estava em 70%; o teto de 75% foi liberado pelo dono só para esta criação).

## 5. O registro

- **01/11/2026, o levantamento:** as fotos extraídas e agrupadas pelos 11 temas (pelo nome do arquivo e o LEIA da decoração 3); a
  música medida (120 bpm, as partes); três amostras vistas (uma foto de cena, uma vitrine, uma prancha).
- **01/11/2026, a montagem:** a grade medida pelo fluxo espectral (119,99 bpm, a batida 0 em 0,086 s; a pancada na batida 32, a pausa
  da 160 à 168, a queda na 264; a caixa no 3º tempo de cada compasso). As folhas de contato dos 11 temas (`decoracao-3\folhas\`)
  acharam duas fotos fora do lugar, a cena do atendimento do avião e a barra de reboque, que eram da 2C mas são do aeroporto, e as 13
  "blocos" da 2B, que são vitrines; delas saíram a foto de abertura de cada tema e as 8 da introdução e as 8 do fim. Os 16 quadros
  de teste: a foto subiu para 110% da largura (enchia pouco a tela) e o texto subiu junto. A fonte ganhou â, é, ê, ô, ú e a vírgula.
- **01/11/2026, 10:04 a 10:13, o render** (9 min 23 s, direto para o mp4, 7 processos): `reels/montagem-decoracao-3/`,
  `montagem-decoracao-3.mp4` (2 min 31,8 s, 3.643 quadros, 1080 x 1920, 304 MB) e `-sem-musica.mp4` (300 MB); a prévia de celular em
  `decoracao-3\previa_540x960.mp4` (14 MB). Conferido numa folha de 22 quadros tirados do mp4: o logo, o texto de cada tema e da
  onda, a pausa com "Onda 3", o letreiro do fim apagando. ⚠ Não conferido: o movimento e o sincronismo dos cortes com a batida (a
  folha só tem quadros parados; aqui ninguém ouve). A conta põe cada corte no quadro da batida medida. O dono confere na prévia.
- **O custo medido:** a semanal foi de 70% (09:47) a 71% (10:15); a conversa chegou a ~320 mil tokens de contexto.
- **01/11/2026, aprovada pelo dono** depois de ver a prévia ("Aprovado, commitar"). Continuam em aberto o nome do post (para a
  legenda) e as vitrines, que ficaram de fora.

Vizinhos: [[00-videos]] · [[02-nomes-e-legendas]] · [[trailer-02-decoracoes]] · [[../design/00-capitulos]]   Origem:
[[pedido-dos-videos]] · [[estimar-custo-antes]]
