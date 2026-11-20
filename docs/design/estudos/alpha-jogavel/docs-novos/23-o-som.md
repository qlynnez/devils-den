---
title: O som da Alpha — o vento que não se repete (nesta versão, o gerador da S2, o pacote 1)
atualizado: 20/11/2026
cobre: o som da Alpha jogável (o pedido 3 do dono, 19/11/2026); nesta versão, a seção 1, da frente S2, o pacote 1 (20/11/2026): o GERADOR do vento que não se repete (lab/gera_sons.py com lab/vento/sintese.py), as 4 camadas em mods/atmosfera/src/main/resources/assets/devilsden_atmosfera/sounds/vento/ (a cama, as gêmeas de dentro, o assobio, as rajadas), o manifesto.json, os 88 eventos novos do sounds.json, a prova dos 10 min pela autocorrelação (lab/vento/prova.py), os testes (lab/vento/test_vento.py) e a costura com o motor do cliente (o pacote 2 da S2); as outras frentes (a S0, o som de cada material; a S1, o eco; o pacote 2 da S2, o motor) escrevem as seções delas
---

# O som da Alpha

O pedido do dono, de 19/11/2026 ([[../design/03-alpha-jogavel]], `:84-89`): o eco e a reverberação nos lugares fechados, "o barulho do
vento não ser repetitivo" e o som de cada material. Cada frente escreve a sua seção nesta página: a S0 (o som de cada material), a S1 (o
eco) e a S2 (o vento). Tudo além das palavras do dono é **PROPOSTA do agente**.

## 1. O vento que não se repete (a S2)

### 1.1 Por que repetia (FATO)

O vento de hoje é UM arquivo de 12 s (`vento.ogg`) no laço do bioma (`BiomasAtmosfera.java:27-28`): o jogo o sorteia uma vez e o repete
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
  e −17,6) igualada por família, medida no corpo (sem as pontas). **A cama leva 6 dB de folga:** no volume 0,5 do motor ela soa como o vento
  de hoje, e o motor ainda sobe até 1,0 (+6 dB) no alto dos prédios e na tempestade. O teto do pico é −1 dBFS (macio).
- **A taxa de cada arquivo** é a menor que guarda o que a camada tem (a síntese é a 44,1 kHz; a reamostragem é pela FFT, circular). Medido
  em 20/11/2026: a cama a 44,1 kHz q4 dava ~9 MB sozinha; a gêmea a 8.000 Hz estéreo saiu menor que a mono a 11.025 Hz.
- **Uma semente por arquivo** (`long`): a cama 9301 a 9324, a gêmea 9401 a 9424, o assobio 9531, 9537 e 9543, as rajadas 9601 a 9636; o
  plano (as durações, os timbres, as forças, os cortes) 9300. Rodar de novo dá os mesmos arquivos.

O tamanho medido: **TAMANHO_TOTAL** (o pedido: < 10 MB). A cama q2 tiraria ~0,7 MB, se apertar.

### 1.3 A costura com o motor (o pacote 2)

- **O manifesto** (`sounds/vento/manifesto.json`; no jogo, `devilsden_atmosfera:sounds/vento/manifesto.json`): para cada arquivo, o id, o
  evento, os tiques, os segundos, a taxa, os canais, as amostras, a loudness, o pico, os bytes, a semente; na cama, o timbre, a força e a
  gêmea; na gêmea, o corte; no assobio, o período; na rajada, o tipo. E as regras abaixo, a paleta e o peso da força. O motor lê dali ou
  copia as constantes; o teste do lab cobra que o manifesto, os arquivos e o sounds.json casem.
- **As regras do motor** (as do pedido S2; os números entre parênteses são PROPOSTA medida na seção 1.4):
  1. **A cama:** o sorteio pela paleta do bioma × o peso da força, **sem os 4 últimos**; o próximo começa 80 tiques antes do fim do atual,
     pelo relógio do motor, **que para com o jogo pausado** (nenhum `play` com ele pausado).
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
  (`Library.java:88-92`). O assobio e as rajadas são estáticos: o assobio ocupa ~3,6 MB de memória decodificado (16 kHz, mono).
- **FATO do jogo:** o estático com laço e sem espera vai no laço do OpenAL (`SoundEngine.java:385`, `channel.setLooping(bl2 && !bl3)`), sem
  buraco; o streaming em laço reabre o arquivo (`SoundEngine.java:395`). O gancho da Fabric API `FabricSoundInstance.getAudioStream`
  (`FabricSoundInstance.java:30-89`, o fabric-sound-api-v1) deixa a instância dar o próprio fluxo de áudio: é o caminho se o motor quiser
  começar um arquivo no meio ou misturar a cama e a gêmea num canal só. O desenho de hoje não precisa dele.
- **Os eventos não estão no registro** (`SonsAtmosfera` ficou como estava): o cliente toca pelo id do sounds.json, e o `/playsound` aceita
  qualquer id (`PlaySoundCommand.java:129`, o `Holder.direct`): a escuta de cada arquivo já funciona, antes do motor
  (`/playsound devilsden_atmosfera:ambient.vento.cama.07 ambient @s`).
- **Com a S1 (o Sound Physics):** a cama, a gêmea e o assobio levam o `ambient.` (o Sound Physics os pula); as rajadas novas não (ele as
  processa: o abafado e o eco na abertura). O `tempestade.rajada=0` do `sound_rates` vale só para as rajadas de hoje (o `Ceu` as toca na
  posição do jogador); as novas não entram nele.
- **O que o pacote 2 tira:** o `setAmbientSound(VENTO)` de `BiomasAtmosfera.java:27-28`; as rajadas de hoje do `Ceu` podem virar a família
  `vento.rajada` (uma linha no sounds.json, ou a troca do evento).

### 1.4 A prova (em conta pura, no lab)

`python lab/gera_sons.py prova` monta 10 min da mistura como o motor tocaria (as regras da 1.3), a partir dos OGG decodificados (o ffmpeg,
a 16 kHz), e mede duas autocorrelações: a do **envelope** (o RMS em quadros de 50 ms, o que o pedido pede) e a da **textura** (a energia de
8 faixas de 60 Hz a 7 kHz por quadro, em log, menos a média móvel de 2 s: a estrutura fina, que só se repete quando o som se repete). O
**pico** num atraso é a autocorrelação nele menos a maior das medianas dos dois lados (de 0,6 a 5 s antes e depois). **Passa:** nenhum pico
≥ 0,1 de 2 a 300 s. **O controle:** o vento de hoje em laço tem de dar ≥ 0,5 em 12 s, senão a medida não enxerga repetição e não vale.

RESULTADOS_DA_PROVA

A figura (a autocorrelação do vento de hoje contra a do novo) e o resumo (`prova.json`) ficam fora do Git, em
`C:\Users\pedro\.devilsden-build\previas\vento\`.

### 1.5 Os testes

`python -m pytest lab/vento -q -p no:cacheprovider` (depois do `gera_sons.py vento`): o plano (as contagens, os primos distintos, os
timbres, as forças, as sementes únicas, os períodos primos entre si); os arquivos contra o manifesto (a taxa, os canais e as amostras lidos
no cabeçalho do OGG; nenhum OGG fora do plano; < 10 MB); a paleta cobrindo a tag `vento`; o sounds.json (os 3 eventos de hoje intocados, os
da S2 iguais ao plano, o `ambient.` só nos fundos, o `stream` só na cama e na gêmea, a distância das rajadas, a legenda nas duas línguas); os
6 sons de hoje byte a byte; a loudness (±0,5 LU) e o pico de cada arquivo decodificado; as pontas no silêncio; a gêmea (quase nada acima de
1,5 kHz, a lufada lenta com a da cama, a onda diferente da dela); a emenda dos laços do assobio; a nossa loudness contra a do ffmpeg; a
síntese repetindo igual; e a prova dos 10 min.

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

Vizinhos: [[07-a-atmosfera]] · [[01-ambiente]] · [[21-as-criaturas]] · [[22-o-loot]]
