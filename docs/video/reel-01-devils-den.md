---
title: Reel 01 — o Devils Den em um vídeo vertical (o pedido, a análise, o plano e o material)
atualizado: 18/10/2026
cobre: o primeiro vídeo do Devils Den para o Instagram: o pedido do dono, a análise, o plano cena a cena sobre a música medida, o levantamento do material da máquina, a estimativa de custo e o registro do que foi feito
---

# Reel 01 — Devils Den

> **Estado em 18/10/2026: FECHADO pelo dono** ("a voz ficou ótima, o Reel 01 está fechado"), depois da revisão 1 (a seção 7). O
> dono amou ("simplesmente incrível") e pediu duas mudanças, as duas feitas: o brilho do símbolo sem o quadrado (conferido no mp4) e
> a voz do ElevenLabs no lugar da do edge-tts, limpa, sem o rádio (as falas escolhidas pela medida, sem ouvir, e aprovadas por ele
> na prévia de celular). Os vídeos: `reels/reel-01-devils-den/reel-01-devils-den.mp4`
> (com a música) e `reel-01-devils-den-sem-musica.mp4`, 1080 x 1920, 24 quadros/s, 39,8 s, ~15 Mbps, 74 MB cada; a prancha dos
> quadros prontos: `reels/reel-01-devils-den/prancha-reel-01.jpg`. A primeira entrega (01:45) está guardada em
> `C:\Users\pedro\.devilsden-build-video\video\reel-01\entregas\v1-18-10-2026\`. O dono escolheu (a seção 5): a versão **completa**,
> **~40 s** pela música, a voz neural da Microsoft (trocada pelo ElevenLabs na revisão 1), a **fonte em pixel nossa** e as cenas pelo
> **jogo + Blender**. A receita para os próximos vídeos: [[01-como-fazemos-um-video]].

## 1. O pedido (o dono, 17/10/2026)

Um vídeo vertical para os Reels do Instagram, "o mais cinematográfico e artístico possível",
apresentando o modpack Devils Den: o que é, como está funcionando e em que pé está. Sincronizado
com a música "ANTI-SOCIAL MASOCHISTIC RAGE (ASMR)", do Ghostemane (o dono ditou "Ghostman"). Deixar
claro que todo o conteúdo mostrado é gerado dentro do próprio jogo, sem nada inventado.

Os tempos que o dono passou:

| segundos | parte |
|---|---|
| 0 a 9 | introdução |
| 10 a 11 | transição 1 |
| 11 a 33 | música |
| 33 a 34 | finalização |

- **Introdução** (não precisa ser cena do jogo): a câmera se aproxima da janela de uma casa; lá fora,
  um campo, com o cogumelo de uma explosão nuclear ao fundo, no laranja do fim de tarde. Narração:
  "O fim chegou quando nós menos esperávamos, e agora não sobrou mais nada."
- **Corpo** (da transição da música em diante): cenas no Blender recriando o mundo do jogo, com as
  fotos tiradas no jogo como referência. Câmera em primeira pessoa, andando com naturalidade:
  vasculhando lixeiras e carros, olhando pelos vidros quebrados dos prédios, aviões caídos no meio da
  cidade; a ambientação geral e os biomas, cortando na batida. O personagem não aparece.
- **Encerramento** (por volta de 33–34 s, na virada da música): uma foto real do jogo com o fundo
  desfocado; o texto "Minecraft Devils Den" na fonte do Minecraft, com "Devils Den" em vermelho, sangue
  escorrendo, e uma caveira com o símbolo radioativo atrás (inspiração: a caveira do jogo Fallen
  Earth). Embaixo: "Disponível em breve na CurseForge".
- **O vídeo inteiro**: o @ do dono fixo na parte de baixo, `@qlynnez_was_taken`.
- **Direção de arte**: luz e materiais perto de um videogame atual (realismo, a luz refratando nas
  superfícies) e um filtro VHS na pós-produção.
- **Formato**: vertical. Uma versão horizontal pode ser pedida depois.
- **Arquivos**: uma subpasta de vídeo em `docs/`, com subpastas e documentos do que já foi feito
  ([[00-videos]]). O vídeo final fica lá.

## 2. A análise

**O que a medida mostrou e muda o pedido:**
- **A duração não fecha em 30 s.** Os tempos do dono vão até 33–34 s, e o encerramento precisa de
  uns 4 a 6 s para dar tempo de ler o título. Seguindo a música, o vídeo fica com ~40 s (a seção 3).
  Para caber em 30 s, é preciso tirar 3 compassos do meio da música (dá para emendar sem ouvir o
  corte, porque a batida é regular). Decisão do dono (a seção 5).
- **A música bate com os tempos do dono.** Medida em 17/10/2026 (os primeiros 60 s, os ataques e a
  energia por faixa): introdução calma até 10,0 s; a subida de 10,0 s a 11,4 s; a batida entra em
  **11,425 s** a **84,6 BPM** (uma batida a cada 0,7095 s, 66 ataques na grade, desvio de 4,6 ms); o
  9º compasso, a "finalização" do dono, cai em **34,128 s**. Há uma pancada isolada em ~5,5 s, dentro
  da introdução. O mapa: `material-bruto/reel-01-devils-den/mapa-da-musica.png`.
- **"Nada inventado" pede o mundo de verdade, não uma maquete.** Em vez de modelar no Blender cenas
  parecidas com as fotos, a proposta é **levar o mundo salvo do jogo para o Blender bloco a bloco**: os
  62 mundos do jogo de teste estão no disco, com as metrópoles, o avião caído, os carros, o lixo e os
  biomas, e o projeto já tem o código que monta blocos e veículos como o jogo monta (as prévias do
  `lab/`). O Blender só põe a luz, a neblina e a câmera. Assim cada bloco que aparece foi gerado pelo
  mod. Proposta do agente.
- **A introdução pode ser de fora do jogo**, mas em blocos ela casa com o resto: o mundo de antes
  (verde, a casa de madeira, o trigo) morre no clarão, e o Devils Den nasce no corte. Proposta do agente.
- **A placa de vídeo é a integrada** (Radeon 680M). O Cycles (o render mais realista do Blender)
  levaria dias; o **EEVEE** (o render de tempo real) foi medido em ~5,6 s por quadro no tamanho do
  Reel, com neblina, reflexos e ~400 mil faces. Dá o visual de jogo atual com "shaders".
- **A fonte do Minecraft é arte da Mojang** (fica dentro do jogo). A regra do projeto é nunca copiar
  arte da Mojang ([[arte-texturas-e-modelos]]); por isso a pergunta na seção 5.
- **A caveira do Fallen Earth é inspiração**: a nossa é desenhada do zero (caveira em pixel, o símbolo
  radioativo brilhando atrás).
- **A música é do Ghostemane, com direito autoral.** O Instagram pode silenciar ou bloquear um Reel com
  música de fora da biblioteca dele. A entrega terá duas versões: com a música e sem a música (para pôr
  a faixa pela biblioteca do Instagram, se for preciso).
- **O pacote .zip de skills é um catálogo**: 309 links para repositórios no GitHub, nenhuma skill
  dentro. Não precisamos de nenhuma: o caminho é Blender, Python e ffmpeg, que já estão na máquina (o
  próprio catálogo diz que um vídeo promocional simples não precisa de skill).
- **O Instagram cobre as bordas**: o @ fica na parte de baixo, mas acima da legenda do aplicativo, para
  não sumir atrás dela (~1500 px de 1920). Os textos do encerramento ficam no miolo.

## 3. O plano

### A linha do tempo (sobre a música medida)

24 quadros por segundo, o que dá **17,03 quadros por batida**: os cortes caem no quadro certo.

| parte | da música | quadros (24/s) | o que se vê |
|---|---|---|---|
| introdução | 0,000 a 10,000 s | 0 a 240 | a casa, a janela, o campo, o cogumelo; a narração; na pancada de ~5,5 s, o clarão e o tremor |
| transição | 10,000 a 11,425 s | 240 a 274 | a onda de choque chega: o vidro trinca e estoura, o branco, a falha de VHS |
| corpo, compasso 1 | 11,425 s | 274 | o dia seguinte: a rodovia com o engarrafamento abandonado |
| compasso 2 | 14,263 s | 342 | vasculhando: a porta aberta de um carro; a caçamba de lixo |
| compasso 3 | 17,101 s | 410 | de dentro de um prédio, os vidros quebrados e a cidade lá fora |
| compasso 4 | 19,939 s | 479 | a avenida da metrópole; o avião aparece no fim da rua |
| compasso 5 | 22,777 s | 547 | o avião caído de perto, os prédios rasgados |
| compasso 6 | 25,615 s | 615 | os biomas, um por batida: deserto queimado, terras vulcânicas, leito seco, floresta morta |
| compasso 7 | 28,452 s | 683 | o resto do mundo, dois por compasso: a ferrovia, o metrô, o aeroporto, a base militar, a indústria |
| compasso 8 | 31,290 s | 751 | do alto, a metrópole morta no fim de tarde; a câmera sobe para o céu |
| encerramento | 34,128 a 39,804 s | 819 a 955 | a foto real desfocada, a caveira, o título, "Disponível em breve na CurseForge"; o som some no fim |

O @ `@qlynnez_was_taken` fica fixo do quadro 0 ao 955. Proposta do agente: no compasso 1, uma linha
pequena em pixel no alto, "TUDO GERADO PELO PRÓPRIO JOGO", para deixar claro o "nada inventado".

### Como se faz

1. **O importador do mundo** (Python, no `lab/`): lê os arquivos de região do mundo salvo, monta os
   blocos (os cubos e os modelos JSON do mod e do jogo, escondendo as faces que ninguém vê), os veículos
   e os aviões (pelos modelos do Blockbench, com a cor, a ferrugem e os amassados gravados no mundo) e
   entrega a malha ao Blender, com as texturas em pixel nítido.
2. **As cenas no Blender** (pelo MCP): a luz do sol baixo, o céu, a neblina e a poeira em caixas de
   volume, os materiais (vidro que refrata, metal, concreto áspero), e a câmera em primeira pessoa com o
   balanço do passo e a mão que treme.
3. **O render** (o Blender em segundo plano, pela linha de comando, para não travar a janela do dono):
   EEVEE, 1080 x 1920, ~820 quadros em 3D. Os quadros vão para
   `C:\Users\pedro\.devilsden-build-video\video\reel-01\`, fora do OneDrive.
4. **A pós-produção** (Python e ffmpeg): os cortes na batida, o filtro VHS (o borrão de cor, as linhas,
   o ruído, a falha nas viradas), o encerramento (a foto, o desfoque, a caveira, o título com o sangue
   escorrendo), a narração tratada (o rádio velho, o eco), os sons (o estrondo, o vidro, o vento, gerados
   por código como os do jogo) e a mistura com a música.
5. **A entrega**: `docs/video/reels/reel-01-devils-den/`, o vídeo com música e o sem música, e uma
   prancha com os quadros-chave para o dono aprovar.

### As versões e o custo (estimativa de 17/10/2026)

Pela tabela de custos medidos ([[estimar-custo-antes]]), contando os tokens do agente.

| versão | o que entra | tokens | tempo |
|---|---|---|---|
| **completa** | tudo da linha do tempo: ~14 cenas, a janela estourando, um importador com quase todo bloco do jogo, uma rodada de ajustes | **4,5 a 7 M** | 13 a 20 h (1,5 a 2 dias), 2 a 4 h delas com o render ocupando a máquina |
| **enxuta** | a mesma linha do tempo com 8 cenas (uma por compasso; a avenida e o avião numa tomada só; 2 biomas); a transição é o clarão com a falha de VHS, sem o vidro estourando | **3 a 4,5 M** | 8 a 12 h (~1 dia), 1,5 a 3 h de render |
| **mínima** | sem o mundo no Blender: o corpo é feito com as fotos reais do acervo (854 x 480), com movimento de câmera sobre a foto e o VHS; a introdução simples no Blender | **1,3 a 1,8 M** | 4 a 6 h |

O que mais pesa: o importador (~1/3 do total) e as cenas com prévia de render. O render em si quase
não gasta tokens: gasta máquina.

| parte | completa | enxuta |
|---|---|---|
| a pasta, este documento, as perguntas | ~0,2 M (feito) | ~0,2 M (feito) |
| o importador do mundo | 1,2 a 1,8 M | 1,0 a 1,4 M |
| a introdução | 0,8 a 1,2 M | 0,5 a 0,7 M |
| as cenas do corpo | 1,2 a 1,8 M | 0,7 a 1,0 M |
| o encerramento, o VHS, o som e a montagem | 0,6 a 0,9 M | 0,5 a 0,7 M |
| o render | ~0,05 M | ~0,05 M |
| uma rodada de ajustes depois de o dono assistir | 0,5 a 1,0 M | 0,3 a 0,6 M |

## 4. O levantamento do material (17/10/2026)

| recurso | estado | onde, e o que se mediu |
|---|---|---|
| a música | ok | MP3 de 194 s, 128 kbps (Downloads); a cópia de trabalho fica fora do Git |
| o pacote .zip de skills | é só um catálogo | nenhuma skill dentro; não é preciso (a seção 2) |
| o Blender e o MCP | ok | Blender 5.2.2 LTS, conectado; o arquivo aberto do dono não foi alterado (a cena de teste foi apagada) |
| a placa de vídeo | integrada | AMD Radeon 680M; EEVEE medido a ~5,6 s por quadro 1080 x 1920 |
| os mundos do jogo | ok | 62 mundos em `C:\Users\pedro\.devilsden-build\run\saves\`; o avião na metrópole em teste_m4a2h_v3, a indústria em teste_m4a5, os militares, o lixo, os veículos e a energia nos mundos de 16 e 17/10/2026 |
| as texturas e os modelos | ok | os do mod (gerados por código no `lab/`) e os do jogo (o jar do Minecraft 1.20.1 no cache do Gradle) |
| o código que monta blocos e veículos | ok, aproveitável | `lab/previa_blocos.py` e `lab/previa_carros.py` |
| as fotos reais do jogo | ok | ~800 em `docs/design/fotos/` (854 x 480): referência e fundo do encerramento |
| o ffmpeg | ok | 9.0.1 |
| o Python | ok | 3.14, com numpy, scipy e Pillow |
| a voz da narração | **falta** | só as vozes antigas do Windows (Maria e Daniel, em português, robóticas) |
| a fonte do Minecraft | **falta decidir** | não está instalada; a do jogo é arte da Mojang |
| a caveira radioativa | a fazer | arte nossa |
| o disco | ok | 93 GB livres; os quadros do render ocupam ~3 a 5 GB, fora do OneDrive |

## 5. O que o dono decidiu (17/10/2026)

| pergunta | as opções | a escolha |
|---|---|---|
| a versão (o custo) | completa, enxuta ou mínima | **completa** (4,5 a 7 M tokens, 1,5 a 2 dias) |
| a duração | ~40 s pela música, ou 30 s cortando 3 compassos | **~40 s pela música** (até 39,804 s, o quadro 955) |
| a voz da narração | o dono grava, a voz neural da Microsoft ou a voz antiga do Windows | **a voz neural da Microsoft**: o pacote edge-tts (do PyPI), que manda só a frase ao serviço online da Microsoft |
| a fonte do título | pixel desenhada por código, ou a do próprio jogo | **a pixel nossa**, no estilo da do Minecraft, sem copiar a da Mojang |
| de onde saem as cenas (17/10/2026, depois da prova do importador) | jogo + Blender, só o jogo, ou só o Blender | **jogo + Blender**: uma instância do jogo só do vídeo gera um mundo novo com a versão atual do mod, acha os locais e tira as fotos reais; as cenas saem no Blender desse mundo, pelo importador |

O dono duvidou do importador ("acredito que talvez não funcione"). A prova, em 17/10/2026: a mesma área da queda do jato
médio, a foto do jogo e o Blender lado a lado (`material-bruto/reel-01-devils-den/prova-importador-jogo-x-blender.png`): as
mesmas ruas, o mesmo anel queimado, o mesmo avião.

**A instância do jogo do vídeo** (o pedido do dono: não conflitar com o outro agente, que desenvolve o mod com o jogo aberto):
tudo dela fica em `C:\Users\pedro\.devilsden-build-video\`: a cópia do código do último commit (`fonte\`, sem mexer no Git nem
nas pastas do outro), a compilação, o cache do projeto e o jogo de teste (`run\`). O build do projeto já prevê isso: a variável
DEVILSDEN_BUILD troca a pasta de saída e a do jogo; o cache do projeto vai pelo --project-cache-dir. O outro agente usa
`C:\Users\pedro\.devilsden-build-var-raras\`. A janela do jogo do vídeo leva o título marcado.

## 6. O registro

- **17/10/2026** — o pedido chegou. O levantamento: a música medida, a grade das batidas, o catálogo do
  .zip, o Blender e a placa, as vozes, as fontes, os mundos e as fotos. O teste de render no EEVEE. A
  pasta `docs/video/` e este documento.
- **17/10/2026, o que o teste ensinou:** no Blender 5.2 a neblina no "mundo" apaga o céu e o sol; o Blender do dono é em
  português (o nó pelo tipo). Viraram as lições [[../aprendizados/a-neblina-do-blender-vai-numa-caixa]] e
  [[../aprendizados/o-blender-por-codigo-confia-no-tipo]].
- **17/10/2026, a narração:** as falas geradas pelo edge-tts em 3 vozes (Antonio, Francisca, Thalita; a fala 1 ~2,7 s, a fala 2
  ~1,9 s); o vídeo usa a do Antonio, tratada como rádio velho (`lab/video/narracao.py`, `lab/video/som.py`).
- **17/10/2026, o importador do mundo** (`lab/video/mundo.py`): lê o mundo salvo e monta blocos e veículos como o jogo. O dono
  duvidou dele; a prova (a seção 5) mostrou o mesmo lugar no jogo e no Blender.
- **17/10/2026, a instância do jogo do vídeo:** duas rodadas de roteiro num mundo novo (video_reel01, a semente 20261003 com a
  chave da queda em toda metrópole; o código do commit 9c6163d1): 25 fotos com a posição de cada câmera. Acharam a metrópole com o
  jato médio caído na avenida (a cidade em (-9339, 4539)), o engarrafamento na rodovia (-13540, 7242; o hatch sem a porta direita e
  com o porta-malas aberto), os quatro biomas, a metalúrgica, o bloqueio militar, um jato regional caído no ermo, a linha de energia e
  um aeroporto com acidente; o trem descarrilado não existe a 6 km. A foto real do encerramento: o sol do fim da tarde atrás das torres
  (vid_fim_torre). A sessão "Modpack Dev" combinou as regras das duas instâncias ([[00-videos]]); ela indicou depois o commit estável
  f3cf1083 (os vídeos seguintes saem dele; este fica no 9c6163d1, porque as câmeras já estavam acertadas).
- **17/10/2026, os planos** (os testes, a prancha acima): a introdução (o quarto em blocos do mundo de antes, o cogumelo pela
  janela, o clarão, a onda, os 192 cacos), C1 a rodovia, C2a o carro sem porta, C2b a caçamba, C3 o corredor da torre rasgada, C4 a
  cauda do avião, C5 a fuselagem no rastro, C6 os quatro biomas (um por batida), C7 a metalúrgica e o bloqueio militar, C8 a cidade
  no pôr do sol; o encerramento em pixel. ⛑ O que deu errado no caminho: o Cycles derrubou o Blender (as cenas não salvas se
  perderam; refeitas pelos scripts); o vidro por transmissão saiu leitoso; a câmera foi parar debaixo do chão (a cena não reavaliada);
  o ponto "rasgo" do jogo era a câmera voando, não um piso. Viraram as lições [[../aprendizados/o-volume-longe-se-faz-em-miniatura]] e
  [[../aprendizados/o-vidro-do-eevee-e-transparencia]].
- **17 e 18/10/2026, o render** (`lab/video/fila_render.py`, retomável; o vigia `lab/video/depois_da_fila.py` montou o vídeo
  sozinho no fim): 819 quadros em 3D (EEVEE, 1080 x 1920, 48 amostras, o desfoque de movimento), de 13:25 a 01:19, **~12 h**:
  a rodovia ~13 s por quadro, a cidade ~25 a 40 s, os biomas ~10 s, e a **introdução ~104 s** (7 h 53 min: a poeira do quarto,
  a de fora, a parede da onda, a placa do cogumelo com transparência e os 192 cacos). ⛑ A estimativa era de 2 a 4 h: os testes da
  introdução foram em 35 % e 16 amostras, e o final é ~24 vezes isso (o tamanho ao quadrado vezes as amostras); a medida certa é UM
  quadro de cada cena no tamanho e nas amostras finais antes de prometer a hora (a memória estimar-custo-antes). A pós
  (`lab/video/pos.py`): 18 min (o VHS, os cortes com a falha da fita, o clarão, o branco da onda, a legenda, o encerramento e o @).
  ⛑ O primeiro mp4 saiu com 385 MB (CRF 17: o chiado do VHS, novo a cada quadro, quase não comprime); refeito com CRF 21 e teto de
  16 Mbps: 74 MB, o que o Instagram recomprime de qualquer jeito.
- **18/10/2026, conferido na prancha dos quadros prontos:** a introdução (o quarto, o cogumelo pela janela, o clarão, o branco), os
  14 planos do corpo com o VHS e os cortes, a legenda no C1, o encerramento (o tranco, o título, o sangue, o escuro) e o @ em todo
  quadro. ⚠ A parede de poeira da onda quase não aparece antes do branco (a câmera já está colada na janela). A trilha: −15,2 LUFS,
  o pico em −1 dBFS, 39,8 s; não foi ouvida.

## 7. A revisão 1: a voz do ElevenLabs e o brilho do símbolo (18/10/2026)

### 7.1 O pedido (o dono, 18/10/2026, depois de assistir)

O dono gostou muito ("simplesmente incrível": os cortes na batida, os efeitos, a logo) e pediu duas mudanças:
1. **A voz.** A do edge-tts ficou robótica. Ele vai gerar a narração no **ElevenLabs** (plano gratuito, gerações limitadas), que
   aceita instruções de emoção entre colchetes. Pediu o prompt pronto para colar: o texto da fala, "não sobrou mais nada"
   **sussurrado** e as emoções entre colchetes (pausa dramática, surpresa...). Ele manda o áudio e eu edito. **Sem o efeito de
   rádio**: o áudio entra limpo.
2. **O símbolo.** Aparece um quadrado recortado em volta da caveira com o símbolo radioativo: o brilho amarelo de trás é cortado
   por um quadrado e parece edição malfeita. Tirar a mancha ou ajustar o brilho para a luz não ser cortada.

E mais: registrar na memória que o vídeo foi muito bem aceito, com os aprendizados (o que podia ter sido mais rápido ou melhor), e
documentar o processo para repetir nos próximos vídeos.

**Depois (18/10/2026, ~08:00):** o dono mandou duas gerações do ElevenLabs (a voz Amanda Kelly, "Sweet, Warm and Clear", o modelo
v4) e pediu para encaixar o áudio e commitar tudo de uma vez só.

### 7.2 A análise

- **O quadrado tem causa medida.** O brilho é o alfa do símbolo desfocado (`_brilho` em `lab/video/pos.py`, desfoque de 28 px) na
  mesma tela de 620 px do símbolo, e o círculo amarelo vai até 12 px da borda dessa tela. A luz, que devia se espalhar uns 80 px,
  para seca na borda: um quadrado de luz fraca em volta do símbolo. O conserto é aumentar a tela antes de desfocar (3 vezes o raio
  de cada lado) e colar o brilho maior, com o mesmo centro. Não é preciso renderizar nada no Blender: o encerramento é montado na pós
  (os quadros 819 a 955).
- **O ElevenLabs** (conferido em 18/10/2026 na documentação dele): as tags de áudio entre colchetes funcionam nos modelos Eleven v3 e
  v4 (a documentação recomenda o v4); as tags vão em inglês, o texto em português; o modelo não aceita a pausa por SSML (`<break>`),
  a pausa vem da tag `[pause]`, das reticências e da quebra de linha; maiúsculas dão ênfase; a voz escolhida pesa mais que as tags
  (uma voz sem alcance emocional pode ler a tag em voz alta); a estabilidade "Creative" ou "Natural" obedece mais às tags que a
  "Robust"; textos muito curtos saem instáveis (o guia sugere mais de 250 caracteres). O plano gratuito dá ~10.000 créditos por mês
  (fontes de fora, não a página de preços), não tem licença comercial e pede o crédito "elevenlabs.io" no título do que for publicado
  ([a central de ajuda](https://elevenlabs.io/docs/help-center/legal/can-i-publish-the-content-i-generate-on-the-platform)).
- **Uma geração, duas leituras.** Para gastar menos gerações e passar dos 250 caracteres, o prompt traz a fala inteira duas vezes,
  com emoções diferentes: cada geração já dá duas tomadas da mesma voz, e eu escolho a melhor de cada frase (dá para misturar as
  duas, porque a voz é a mesma). Proposta do agente.
- **Os tempos que a voz tem de caber** (a imagem não muda): a fala 1 começa em 1,10 s e tem de acabar antes do clarão de 5,50 s
  (até ~4,2 s de fala); a fala 2 começa em 6,30 s e tem de acabar antes do estrondo de 10,42 s (até ~3,9 s). Se a leitura vier mais
  longa, a fala 1 pode começar em ~0,6 s; esticar ou apertar a voz mais que uns 5 % soa artificial, então nesse caso é melhor outra
  tomada.
- **Sem rádio**: a voz entra só cortada nos silêncios, no volume certo e com a música abaixando embaixo dela, como antes. Sai a
  faixa estreita, a saturação, o eco e a sala de `som.py`.

### 7.3 O plano

1. O prompt do ElevenLabs (abaixo, na 7.5) e o jeito de usar: o modelo, a voz, a estabilidade, o que mandar de volta.
2. O brilho: a tela maior antes do desfoque, o desfoque em ponto flutuante (sem degraus no fim da luz), conferido num quadro antes e
   depois e pela medida (a luz tem de cair até zero sem degrau).
3. Refazer só o encerramento (`python lab/video/pos.py reel-01 819 955`) e codificar de novo os dois mp4 com os ajustes da entrega
   (CRF 21, teto de 16 Mbps), agora pelo próprio `pos.py`. A voz antiga fica até o áudio do dono chegar.
4. Quando o áudio chegar: cortar as duas falas, pôr nos tempos, tirar o rádio de `som.py`, misturar e codificar de novo.
5. A memória (a aprovação e os aprendizados) e o documento do processo para os próximos vídeos ([[01-como-fazemos-um-video]]).

Custo estimado: ~0,3 M tokens e ~30 min agora (o encerramento são 137 quadros na pós, ~5 min de máquina); a troca da voz depois,
~0,1 M e ~10 min.

### 7.4 O levantamento do material (18/10/2026)

| recurso | estado |
|---|---|
| os quadros prontos da introdução e do corpo | ok: 274 e 545 quadros em `C:\Users\pedro\.devilsden-build-video\video\reel-01\quadros\` (o encerramento é refeito, o resto não muda) |
| a foto real do encerramento (vid_fim_torre) | ok |
| o som de trabalho (com e sem a música) | ok; a narração muda quando o áudio do dono chegar |
| a conta do ElevenLabs | é do dono (plano gratuito); o agente não entra nela, só escreve o prompt |
| Python, numpy, scipy, Pillow, ffmpeg | ok |

### 7.5 O registro

- **18/10/2026, o prompt do ElevenLabs** (o que foi para o dono colar):

  ```
  [slowly] [sorrowful] O fim chegou... [pause] quando nós MENOS esperávamos.

  [long pause] [exhales] E agora... [whispers] não sobrou mais nada.

  [long pause]

  [quietly] [in disbelief] O fim chegou... quando nós menos esperávamos.

  [long pause] [sighs] E agora... [pause] [whispers] não sobrou... mais nada...
  ```

  O jeito de usar: o modelo mais novo que aparecer (v4; senão v3), uma voz masculina grave de narrador da biblioteca, com sotaque
  do Brasil, a estabilidade em "Natural" (em "Creative" se as tags não pegarem), e o MP3 inteiro de volta, sem cortar.
- **18/10/2026, o brilho consertado** (`lab/video/pos.py`, o `_brilho`): a tela do halo cresce 4 raios de cada lado (114 px) antes
  do desfoque, que agora é em ponto flutuante e fica guardado por escala (o alfa do símbolo é o disco inteiro, que não muda ao
  girar). Conferido com o contraste puxado 3 vezes: antes, o quadrado nítido; depois, a luz cai até zero em volta do círculo, nos
  quadros da batida e entre elas, nos da entrada (o símbolo maior) e no próprio mp4. Os 137 quadros do encerramento refeitos em
  2 min 11 s (0,9 s por quadro); os dois mp4 codificados de novo pelo `pos.py codificar` (agora com os ajustes da entrega: CRF 21,
  teto de 16 Mbps), 74 MB cada, 39,804 s; a prancha e a prévia de celular refeitas. A primeira entrega ficou guardada em
  `entregas\v1-18-10-2026\`. Virou a lição [[../aprendizados/o-brilho-precisa-de-margem]].
- **18/10/2026, a memória e a receita:** a aprovação e os aprendizados ([[reel-01-bem-aceito]]), a regra da voz
  ([[narracao-pelo-elevenlabs]]) e o processo inteiro para os próximos vídeos ([[01-como-fazemos-um-video]]).
- **18/10/2026, a voz do ElevenLabs** (`lab/video/som.py`): as duas gravações do dono (18,4 s e 18,2 s, mono, 44,1 kHz; os
  nomes dizem a voz Amanda Kelly, o modelo v4, a velocidade 100, a estabilidade 50 e a semelhança 75), guardadas em
  `material-bruto/reel-01-devils-den/narracao-elevenlabs-1.mp3` e `-2.mp3` (fora do Git). Ninguém aqui ouve: o mapa de cada uma
  (`python lab/video/som.py falas ARQUIVO`: os trechos com som, o nível e a fração com tom de voz) mostrou as duas seguindo o prompt,
  sem tag lida em voz alta: a fala 1 com a pausa, o fôlego, "E agora", o sussurro (fala sem tom: 0,06 a 0,24) e a segunda leitura
  inteira. **Escolhidas pela medida**, as duas da gravação 2 (a mesma geração, a mesma voz): a fala 1 da 1ª leitura (0,18 a 4,41 s,
  com a pausa dramática de 0,67 s e o MENOS; a 2ª leitura quase não pausa) e a fala 2 da 2ª leitura (14,40 a 18,11 s: o suspiro,
  "E agora...", "não sobrou..." e "mais nada..." com a pausa). No vídeo: a fala 1 de 1,00 a 5,23 s (acaba antes do clarão) e a
  fala 2 de 6,15 a 9,86 s (acaba antes do estrondo de 10,42 s). **Limpa**, como o dono pediu: só o corte (15 ms de entrada, 80 ms de
  saída), um ganho (a fala 1 em −15 dBFS nos trechos com voz) e o sussurro subindo como o fader de quem mixa (+6 dB em "não
  sobrou...", +9 dB em "mais nada...": na gravação ele vem 8 a 13 dB abaixo da fala). A música abaixa ~5 dB embaixo da voz e ~9 dB
  embaixo do sussurro (o quase silêncio antes da onda). ⛑ Na primeira mistura, só com ~5 dB a menos de música, o "mais nada..."
  ficou 0,6 dB acima do fundo (a música e a onda chegando): sumiria. Medido na mistura final, a voz acima da música com os efeitos:
  "O fim chegou..." +7,1 dB, "quando nós MENOS esperávamos" +9,6, "E agora..." +6,9, "não sobrou..." +8,2, "mais nada..." +5,8 (o
  suspiro fica embaixo do fim da pancada da música, −9,5). A trilha: −14,8 LUFS com a música (−17,7 sem), o pico em −0,9 dBFS. Os
  dois mp4 codificados de novo (74 MB cada, 39,804 s, −14,9 LUFS no mp4) e a prévia de celular refeita. Para trocar uma leitura (se o
  dono preferir outra ao ouvir): a lista FALAS do `som.py`, depois `python lab/video/som.py` e `python lab/video/pos.py codificar`
  (~5 min).
- **18/10/2026, o commit e o fechamento:** todo o trabalho de vídeo de 17 e 18/10/2026 entrou num commit único no main (79760e2a),
  como o dono pediu. O dono ouviu a prévia de celular e fechou o Reel 01: "a voz ficou ótima, o Reel 01 está fechado".

## 8. A legenda do Instagram: o Trailer 1 (18/10/2026)

### 8.1 O pedido

O dono quer a legenda do post, pronta para copiar e colar. Os vídeos viram uma série de trailers ("Trailer 1", "Trailer 2"...), e o
post diz que o Devils Den está na versão alfa ("basicamente um Alfa 1.0": não é o alfa puro, já tem bastante conteúdo). Ele passou a
estrutura de lançamentos (Alpha 1.0, Urban Explorer 1 a 3, Fear The Reaper) e o letreiro dos vídeos, e pediu para registrar a lógica
de nomeação de cada post ([[02-nomes-e-legendas]]). O primeiro post explica o que é o Devils Den (200 anos depois de um holocausto
nuclear global, o mundo em esquecimento e abandono; a decadência e o ambiente são os desafios), com um suspense ("Ou será que é só
isso mesmo?"). Depois vem o Diário de Desenvolvimento, baseado no vídeo: os biomas, cada um pelo nome, e as modificações. O que não
apareceu no vídeo (bombeiros, polícia, bases militares, variações de veículos, aeroportos) fica para os próximos posts. Os próximos
passos: as decorações dos ambientes urbanos (lanchonetes, restaurantes, farmácias, hospitais).

### 8.2 A análise

- **O alfa vem antes do beta**: o "Alpha 1.0" está certo.
- **Os "200 anos" não estão na lore**: o resumo do dono ([[../lore/01-resumo-do-dono]]) não diz quanto tempo passou. A legenda usa o
  número que o dono deu agora, sem mexer no cânone.
- **Os biomas, medidos no mundo do vídeo** (a paleta de biomas dos chunks de cada locação, 18/10/2026): os quatro planos dos biomas
  mostram o Deserto Queimado, as Terras Vulcânicas, o Leito Seco e a Floresta Morta; o bloqueio militar está no Ermo de Pedra; a
  rodovia, a cidade e a metalúrgica ficam no Deserto Queimado e no Leito Seco. Os 5 biomas do mod aparecem no vídeo (os nomes do
  `pt_br.json` do mod Terra).
- **As modificações** saem das decisões do dono na memória: nenhum mob ([[sem-mobs-comuns]]), nenhuma água gerada
  ([[agua-nao-gerada]]), o Nether desligado ([[nether-desligado]]). Os minérios ficam de fora: estão mudando (a 1ª exceção é de
  18/10/2026).
- **O Instagram** corta a legenda em 2.200 caracteres e mostra só o começo (~125) antes do "mais": o título e o gancho vêm primeiro.
- **O crédito do ElevenLabs** ("elevenlabs.io") vai no rodapé: o plano gratuito pede no que for publicado.
- **A Mojang**: as diretrizes pedem que nada pareça oficial e pedem o aviso "não é um produto oficial"; a legenda diz "um modpack
  para Minecraft" e traz o aviso. A logo oficial no letreiro fica para o dono decidir (a análise em [[02-nomes-e-legendas]]).
- **O "nada inventado"** vale na legenda: o rodapé diz que as cenas saíram de mundos gerados pelo modpack, renderizadas, e que a
  abertura é cinematográfica (fora do jogo).

### 8.3 O plano, o levantamento e o registro

A lógica dos nomes e o modelo fixo da legenda num documento novo ([[02-nomes-e-legendas]]); a legenda abaixo; a estrutura de
lançamentos na memória ([[lancamentos-e-trailers]]). O material: a lore, o `pt_br.json` do mod Terra, o mundo salvo do vídeo, a
lista dos planos (a seção 6) e as decisões na memória; nada falta. Custo: ~0,15 M tokens, ~20 min. **18/10/2026:** a legenda escrita,
1.882 caracteres (o limite é 2.200), 5 hashtags.

### 8.4 A legenda (pronta para colar)

```
☢️ DEVILS DEN · TRAILER 1 | Alpha 1.0

200 anos depois do holocausto nuclear que varreu o planeta, o mundo caiu no esquecimento. Cidades abandonadas, estradas paradas no tempo, aviões caídos no meio das avenidas. E ninguém voltou para reconstruir.

Devils Den é um modpack para Minecraft sobre sobreviver ao que sobrou. Aqui, a decadência e o próprio ambiente são os seus maiores desafios. Nenhuma criatura anda por essas terras: o perigo é o mundo.

Ou será que é só isso mesmo? 👁️

📓 DIÁRIO DE DESENVOLVIMENTO · Alpha 1.0
Estamos na versão alfa. O mundo já tem bastante conteúdo, e muita coisa ainda vai entrar.

🌍 Biomas
• Ermo de Pedra
• Deserto Queimado
• Terras Vulcânicas
• Leito Seco
• Floresta Morta

🏙️ O mundo depois do fim
• Metrópoles abandonadas, com torres rasgadas e vidraças estilhaçadas
• Aviões caídos dentro das cidades, com o rastro de destroços
• Rodovias com engarrafamentos abandonados: carros enferrujados e amassados, de portas abertas ou arrancadas
• Lixo e caçambas espalhados pelas ruas
• Plantas industriais e bloqueios militares deixados para trás

⚙️ Modificações
• Nenhum mob: o perigo é o ambiente
• Nenhuma água gerada no mundo
• O Nether foi desligado

🔜 Próximos passos
Nos próximos trailers vamos mostrar o que ainda não apareceu, começando pelas decorações dos ambientes urbanos: lanchonetes, restaurantes, farmácias e hospitais. Depois, vamos expandir ainda mais.

🎬 Cenas renderizadas a partir de mundos gerados pelo próprio modpack, bloco a bloco: nenhum cenário foi montado à mão. A abertura é cinematográfica.
🧱 Minecraft Java 1.20.1 · Fabric
📦 Em breve na CurseForge
🎵 Ghostemane: ANTI-SOCIAL MASOCHISTIC RAGE (ASMR)
🎙️ Narração gerada no ElevenLabs (elevenlabs.io)
Não é um produto oficial do Minecraft. Não é aprovado pela Mojang nem pela Microsoft, nem associado a elas.

#DevilsDen #Minecraft #Modpack #MinecraftMods #PosApocaliptico
```

Vizinhos: [[00-videos]] · [[../design/00-capitulos]] · [[../arquitetura/05-ferramentas-de-teste]]   Origem: [[pedido-dos-videos]] · [[estimar-custo-antes]]
