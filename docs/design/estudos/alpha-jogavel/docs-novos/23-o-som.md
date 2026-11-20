---
title: O som da Alpha — o vento que não se repete (nesta versão, a S2: o gerador, o pacote 1, e o motor no cliente, o pacote 2)
atualizado: 20/11/2026
cobre: o som da Alpha jogável (o pedido 3 do dono, 19/11/2026); nesta versão, a seção 1, da frente S2, o pacote 1 (20/11/2026): o GERADOR do vento que não se repete (lab/gera_sons.py com lab/vento/sintese.py), as 4 camadas em mods/atmosfera/src/main/resources/assets/devilsden_atmosfera/sounds/vento/ (a cama, as gêmeas de dentro, o assobio, as rajadas), o manifesto.json, os 88 eventos novos do sounds.json, a prova dos 10 min pela autocorrelação (lab/vento/prova.py), os testes (lab/vento/test_vento.py) e a costura com o motor do cliente; e o pacote 2 (20/11/2026): o MOTOR no cliente da Atmosfera (o MotorDoVento e as classes puras do pacote vento: o relógio que para na pausa, a cama, a gêmea pela exposição com as paredes, o assobio, as rajadas por Poisson, a altura, o bioma, a tempestade, a noite), a queda pelo Medo, o presságio e o chamado (o contrato com a V5 e a V6), a música do jogo à noite (a Q28, o MusicaDaNoiteMixin), o comando de cliente ddc som, o humor das ruínas (a parte 2: lab/vento/ruina.py, os 24 sons de sounds/ruina/, o mood_sound dos 5 biomas), as provas e o não feito; as outras frentes (a S0, o som de cada material; a S1, o eco) escrevem as seções delas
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
  e −17,6) igualada por família, medida no corpo (sem as pontas) **do OGG decodificado**, ±0,15 LU. **A cama leva 6 dB de folga:** no
  volume 0,5 do motor ela soa como o vento de hoje, e o motor ainda sobe até 1,0 (+6 dB) no alto dos prédios e na tempestade.
- **O pico e o Vorbis (medido em 20/11/2026):** o ruído codificado sobe a loudness ~0,2 a 0,7 LU e o pico até +2,8 dB (a cama q3): com o teto
  de −1 dBFS antes do Vorbis, 3 segmentos decodificavam acima de 0 dBFS (cama_08 a +1,8), e o jogo corta acima de 0. Agora o gerador
  decodifica cada OGG e corrige ESSE arquivo (o ganho e o teto) até o decodificado ficar no alvo e com o pico ≤ −0,5 dBFS; o teto é um
  ganho suave (o menor da vizinhança de ±5 ms, alisado), não a onda dobrada (o tanh fazia o Vorbis tocar sino). O manifesto guarda o teto,
  o ajuste e o pico decodificado de cada um (só 4 dos 87 precisaram de teto abaixo de −1 dBFS: −1,45 a −3,14).
- **A taxa de cada arquivo** é a menor que guarda o que a camada tem (a síntese é a 44,1 kHz; a reamostragem é pela FFT, circular). Medido
  em 20/11/2026: a cama a 44,1 kHz q4 dava ~9 MB sozinha; a gêmea a 8.000 Hz estéreo saiu menor que a mono a 11.025 Hz.
- **Uma semente por arquivo** (`long`): a cama 9301 a 9324, a gêmea 9401 a 9424, o assobio 9531, 9537 e 9543, as rajadas 9601 a 9636; o
  plano (as durações, os timbres, as forças, os cortes) 9300. Rodar de novo dá os mesmos arquivos.

O tamanho medido: **8,04 MB** (o pedido: < 10 MB): a cama 4,72 MB (720 s), as gêmeas 2,64 MB, o assobio 0,16 MB e as rajadas 0,53 MB
(103 s). O jar da Atmosfera cresce isso. A cama q2 tiraria ~0,7 MB, se apertar.

### 1.3 A costura com o motor (o pacote 2)

- **O manifesto** (`sounds/vento/manifesto.json`; no jogo, `devilsden_atmosfera:sounds/vento/manifesto.json`): para cada arquivo, o id, o
  evento, os tiques, os segundos, a taxa, os canais, as amostras, a loudness, o pico, os bytes, a semente; na cama, o timbre, a força e a
  gêmea; na gêmea, o corte; no assobio, o período; na rajada, o tipo. E as regras abaixo, a paleta e o peso da força. O motor lê dali ou
  copia as constantes; o teste do lab cobra que o manifesto, os arquivos e o sounds.json casem.
- **As regras do motor** (as do pedido S2; os números entre parênteses são PROPOSTA medida na seção 1.4):
  1. **A cama:** o sorteio pela paleta do bioma × o peso da força, **sem os 4 últimos** (o pedido) **e sem repetir o par** (o segmento
     que veio depois deste da última vez fica fora: só com os 4 últimos, a prova achou o par repetido, ~60 s iguais 3 min depois, a
     textura em 0,16); o próximo começa 80 tiques antes do fim do atual, pelo relógio do motor, **que para com o jogo pausado** (nenhum
     `play` com ele pausado). PROPOSTA medida: o tom do par de 0,95 a 1,05 a cada vez (a volta do mesmo segmento já não sai igual; o
     próximo começa então `(tiques − 80) / tom` tiques depois).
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
**pico** num atraso é a autocorrelação nele menos a maior das medianas dos dois lados (de 0,6 a 5 s antes e depois: a queda natural dos
primeiros segundos não conta). **Passa, pela textura:** nenhum pico ≥ 0,1 nos períodos das camadas (12, 31, 37 e 43 s e os múltiplos até
300 s: o critério do pedido), em cada caso; e, na mistura inteira (fora, na porta, dentro), nenhum pico ≥ 0,1 em atraso nenhum de 2 a 300 s.
**O controle:** o vento de hoje em laço tem de dar ≥ 0,5 em 12 s nas duas medidas, senão a medida não enxerga repetição e não vale.

**Por que o envelope vai só informado (a trava de coerência: o pedido fala do envelope):** em 10 min, o ruído da própria estimativa do
envelope chega a 0,10 a 0,15 SEM repetição nenhuma (a referência: a cama com cada segmento uma vez só, os 24 somam 720 s), porque a lufada
lenta tem poucos graus de liberdade; e ele não enxerga a repetição pequena que a textura enxerga (o assobio parado, na mistura: 0,12 no
envelope, igual ao normal; 0,08 na textura, o dobro do normal). Ele enxerga a repetição grande (o laço de hoje: 1,0). Se o dono ou o
integrador quiserem o envelope como critério, o caminho é a gravação mais longa (30 min) ou o envelope sem a lufada lenta.

O resultado (20/11/2026; 10 min por caso, 3 sementes do motor; a tabela inteira sai do `prova`): **PASSA.**

| caso | a textura: o maior pico (atraso) | a textura: nos períodos | o envelope: o maior (informado) |
|---|---|---|---|
| **o controle: o vento de hoje, 12 s em laço** | | **1,00 em 12 s** | **1,03 em 12 s** |
| fora (`e` = 1), as 3 sementes | 0,053 a 0,088 | 0,033 a 0,046 | 0,11 a 0,19 |
| na porta (0,5), as 3 | 0,053 a 0,082 | 0,032 a 0,044 | 0,11 a 0,19 |
| dentro (0), as 3 | 0,048 a 0,059 | 0,027 a 0,038 | 0,10 a 0,19 |
| a referência: a cama sem volta nenhuma (cada segmento 1 vez), as 3 | 0,059 a 0,070 | 0,040 a 0,048 | 0,11 a 0,15 |
| a cama sozinha / a gêmea sozinha / o assobio sozinho (mexido) | 0,063 / 0,073 / 0,058 | 0,056 / 0,054 / 0,044 | 0,13 / 0,15 / 0,15 |
| (esparso, informado) as rajadas sozinhas | 0,138 | 0,095 | 0,14 |
| PIOR CASO: o assobio parado (tom 1, volume 0,4), na mistura | 0,082 | **0,082** | 0,12 |
| PIOR CASO: o assobio parado, sozinho | 0,358 | **0,358** (em 37 e 43 s) | 0,42 |
| VARIANTE: só os 4 últimos, sem a regra do par (a cama sozinha) | **0,157** (193 s) | 0,037 | 0,16 |
| VARIANTE: sem os 8 últimos (a cama sozinha) | 0,094 | 0,056 | 0,16 |
| VARIANTE: o tom do par de 0,95 a 1,05 (a cama sozinha) | 0,053 | 0,042 | 0,13 |

- **O vento novo fica no chão da medida:** a mistura dá o mesmo que a referência sem repetição nenhuma; o de hoje dá 1,0.
- **Os sorteios:** 23 a 25 segmentos em 10 min, 15 a 19 diferentes; o mesmo segmento volta no mínimo 133 a 185 s depois (com a regra do
  par, nunca na mesma companhia).
- **O assobio precisa da modulação do motor:** parado, ele sozinho repete (0,36 nos períodos); na mistura, a cama o esconde (0,08, abaixo de
  0,1, mas o dobro do normal).
- **A regra do par é o que segura a cama:** sem ela, o par repetido deu 0,157 (~60 s iguais 3 min depois). O tom do par (a PROPOSTA)
  baixa ainda mais (0,053).
- **As rajadas sozinhas** são esparsas (o silêncio entre elas faz a autocorrelação contar coincidências de ~30 eventos): vão informadas.


A figura (a autocorrelação do vento de hoje contra a do novo) e o resumo (`prova.json`) ficam fora do Git, em
`C:\Users\pedro\.devilsden-build\previas\vento\`.

### 1.5 Os testes

`python -m pytest lab/vento -q -p no:cacheprovider` (depois do `gera_sons.py vento`): o plano (as contagens, os primos distintos, os
timbres, as forças, as sementes únicas, os períodos primos entre si); os arquivos contra o manifesto (a taxa, os canais e as amostras lidos
no cabeçalho do OGG; nenhum OGG fora do plano; < 10 MB); a paleta cobrindo a tag `vento`; o sounds.json (os 3 eventos de hoje intocados, os
da S2 iguais ao plano, o `ambient.` só nos fundos, o `stream` só na cama e na gêmea, a distância das rajadas, a legenda nas duas línguas); os
6 sons de hoje byte a byte; a loudness (±0,2 LU) e o pico (≤ −0,5 dBFS) de cada arquivo decodificado; as pontas no silêncio; a gêmea (quase nada acima de
1,5 kHz, a lufada lenta com a da cama, a onda diferente da dela); a emenda dos laços do assobio; a nossa loudness contra a do ffmpeg; a
síntese repetindo igual; e a prova dos 10 min. 16 casos, todos passam (20/11/2026). O sounds.json passou pelo teste leve da Atmosfera
(o `processResources` e o `NeblinaDaManhaTest`, BUILD SUCCESSFUL): o motor, no pacote 2, é quem o lê de verdade.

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

### 1.8 O motor no cliente (o pacote 2, 20/11/2026)

O `MotorDoVento` toca o vento do pacote 1 no jogo. Ele roda no fim de cada tique do cliente (`ClientTickEvents.END_CLIENT_TICK`), depois
do `Ceu`, e lê o `manifesto.json` a cada carga dos recursos (o `CatalogoNoCliente`; sem ele, o vento fica mudo e o log avisa). A lógica
pura mora no `src/main` da Atmosfera (o pacote `com.devilsden.atmosfera.vento`, que o JUnit alcança); o que toca o jogo mora no
`src/client` (`com.devilsden.atmosfera.client.vento` e o `MusicaDaNoiteMixin`). Os números são **PROPOSTA** até a gravação no jogo.

| peça | onde | o que faz |
|---|---|---|
| o relógio | `RelogioDoVento` | o tempo REAL em tiques de 50 ms, somado só com o jogo rodando: com o `Minecraft.isPaused()`, devolve 0 e o motor não faz nada (nenhum `play`). O tempo real, e não o tique, porque o áudio anda no tempo real: o cliente que engasga perde tiques (o `runTick` roda no máximo 10 por quadro), e o próximo segmento entraria tarde, com buraco |
| a cama e a gêmea | `CamaDoVento` | o sorteio pela paleta do bioma × o peso da força, sem os 4 últimos e sem repetir o par; a CABEÇA de cada segmento anda o tom por tique, e o próximo entra quando faltam 80 tiques DO ARQUIVO (a noite e o tom do par mudam a duração, e o cruzamento acompanha); o tom do par de 0,95 a 1,05; a gêmea começa no mesmo tique, com o mesmo tom |
| a exposição | `Exposicao` e os raios no motor | ao ar livre se nada acima dos olhos barra o movimento (o mapa de alturas `MOTION_BLOCKING`: o teto e o vidro contam; o `canSeeSky` do jogo é pela luz, que passa pelo vidro); debaixo de teto, 32 raios na altura dos olhos até 24 blocos, e a direção é ABERTA quando o 1º ponto com céu se alcança sem bater em nada (o `clip` pela colisão: a parede, o vidro e a porta fechada barram; a porta aberta não). `e` = 0,6 × √(as abertas × 2/32, até 1) / (1 + (d − 1)/2); o nível geral `a` = 1 − 0,6 × (d − 1)/23; fechado, `a` = 0,5 sob até 3 blocos de teto, caindo a 0 com 16; a cama × √e, a gêmea × √(1 − e); suavizados em ~1 s |
| o volume da cama | `ClimaDoVento` | V = 0,5 × (1 + a altura + 0,8 × a tempestade, até 1): de 0,5 (o nível do vento de hoje) a 1,0 (+6 dB, a folga do arquivo). A altura: de 8 a 40 blocos acima do chão em volta (o menor de 8 pontos a 16 blocos: a rua entre os prédios, o pé do morro) |
| o assobio | `RuidoSuave` e o motor | os 3 laços juntos, estáticos; cada um com 2 ruídos suaves (o tom, de período 8 a 20 s; o volume, de 8 a 15 s), sementes da sessão: o tom de 0,8 a 1,3 e o volume de 0 a 0,4, × `a` × a presença × a queda |
| as rajadas | `Rajadas` e o motor | Poisson (o intervalo exponencial): calmo 1,5, médio 3, agitado 5 por minuto (a força do segmento que toca), +50% no alto, +15 por minuto × a tempestade; nenhuma das 12 últimas; a com areia pesa 3 na tempestade de areia, 1,5 no deserto, 0,6 no resto; o tom de 0,85 a 1,15; o volume de 0,4 a 1,0 (+30% na tempestade, até 1); com posição (`LINEAR`, o `attenuation_distance` 48): ao ar livre, a 8 a 20 blocos contra o vento (o oeste, ± 75°) em 80% e em volta em 20%, 0 a 4 blocos acima dos olhos; na tempestade, a 3 a 10; dentro (e < 0,5), na abertura mais perto, 2 a 6 blocos para fora, × (0,5 + 0,5 e) |
| a noite | `HoraDoVento` | a noite de 0 a 1 (sobe de 12.000 a 13.000, desce de 23.000 a 24.000, a curva suave); o tom da noite de 0,85 a 0,9, um por noite (o hash do número do dia); a cama e a gêmea × o tom de fora; nenhum arquivo de noite |
| a queda | `QuedaDoVento` | o Medo, o presságio e o chamado (a 1.9) |
| a música | `MusicaDaNoite` e o `MusicaDaNoiteMixin` | a 1.10 |
| o comando | `ComandoDoVento` | `ddc som` (o estado), `ddc som registro [liga\|desliga]` (as linhas `[vento]` no log), `ddc som teste medo <nível> [segundos]` (um Medo DE TESTE só do motor; o `MedoNoCliente` não muda) |

- **A presença:** fora da tag `vento` (o vulcânico mantém o som dele) o vento sai em 3 s; 5 s de silêncio (fora do vento, no fundo, no
  presságio) desligam tudo e soltam os canais; a volta começa um segmento novo, com a entrada de 4 s do próprio arquivo. A memória do
  sorteio fica: a volta também não repete.
- **A vigia:** a cada segundo, o segmento que devia tocar e não toca (o F3+T recarrega os sons e para todos; o canal que faltou) é
  trocado por um novo; o laço do assobio que sumiu volta. O canal que falta conta no `ddc som` e avisa no log ("[vento] sem canal"), no
  máximo uma vez por minuto.
- **Sai:** o `setAmbientSound(VENTO)` do `BiomasAtmosfera` (o laço de 12 s) e as rajadas da tempestade do `Ceu` (os 3 arquivos na
  posição do jogador, a cada ~3 s): a tempestade agora é do motor. O tremor fica no `Ceu`. O `ambiente.vento` e o `tempestade.rajada`
  seguem registrados, sem uso no código (o "antes" do kit de escuta).
- **A categoria:** tudo no Ambiente (`AMBIENT`), como o vento de hoje; com o Ambiente ou o geral em 0, o motor desliga.

### 1.9 A queda do vento: o Medo, o presságio e o chamado (o contrato com a V5 e a V6)

O motor só LÊ o `MedoNoCliente.nivel()` (o contrato da R-A1); quem escreve é o diretor da noite (a V5), pelo pacote do núcleo. A queda
vale para TODO o vento (a cama, a gêmea, o assobio e as rajadas).

| o que chega | o nível | o que o vento faz |
|---|---|---|
| nada | 0 | 0 dB |
| a caçada perto (a < 32 blocos) | 0,4 + 0,6 × a intensidade/100 | de 6 a 12 dB (no máximo 12, mesmo no 1,0) |
| a queda sem caçada (o alarme falso, ≤ 1 a cada 3 min) | 0,7 por 4 a 8 s | ~8 a 10 dB, e volta com a queda do Medo |
| o aviso da caçada (em ~80% delas; a silenciosa vem sem) | 0,85, segurado até 12 s depois do aviso | de 9,6 a 12 dB |
| o presságio da noite pesada | 0,9 por 30 s às 12.000 | o vento MORRE de todo (o ganho 0) em 3 a 5 s, e nenhuma rajada |
| o chamado do crepúsculo (o som da V6, às 11.800) | nada (pelo relógio) | a calmaria do entardecer: 4 a 8 dB de 11.740 a 11.800, 6 a 10 s, a volta em 5 s |

- **O alvo pelo Medo:** 0 abaixo de 0,15; de 0 a 6 dB de 0,15 a 0,4 (a cauda); de 6 a 12 dB de 0,4 a 0,85, vezes o fator do evento (0,8 a
  1,0) e preso de 6 a 12. **O evento** é a subida de ≥ 0,05: ele sorteia o fator e o ataque (2 a 4 s). **A volta** é de no máximo 1,5
  dB/s (6 dB/s abaixo de −20 dB) e segue a queda do próprio Medo (a meia-vida de 5 s): ~10 a 15 s até o vento cheio.
- **O presságio** é o Medo ≥ 0,88 no crepúsculo (o relógio de 11.500 a 12.900): nenhuma caçada nasce antes das 13.000
  (`JanelaDaNoite.CACADAS_INICIO`), e o aviso é 0,85. À noite, o mesmo nível é a caçada perto e intensa: no máximo 12 dB.
- **O chamado** sai pelo relógio porque o diretor não manda o Medo nele: a profundidade e a duração mudam por dia (nada com cara de
  padrão). Na noite pesada, o chamado (11.800) e o presságio (12.000) se emendam: a calmaria vira a morte do vento.
- **O contrato:** as horas e os níveis vêm do `ParametrosDaNoite` da V5 (o ramo `alpha-v5p1`, 20/11/2026: `CHAMADO` 11.800,
  `PRESSAGIO` 12.000 por 30 s, `MEDO_AVISO` 0,85, `MEDO_PRESSAGIO` 0,9, `MEDO_QUEDA` 0,7, a caçada 0,4 + 0,6 × a intensidade). Se a V5
  mudar uma hora ou um nível, as constantes da `QuedaDoVento` mudam junto (a Atmosfera não depende das Criaturas). O som do chamado é da
  V6; o motor só abre espaço.

### 1.10 A música do jogo à noite sai (a Q28)

O `MusicaDaNoiteMixin` troca o que o `Minecraft.getSituationalMusic` devolve (o `MusicManager` lê a cada tique) por uma `Music` vazia
(`SoundEvents.EMPTY`, que o jogo reconhece e não toca), só no mundo de cima e só no lugar da música do jogo (a do bioma, a de sempre, a do
criativo; o menu, os créditos, o fim e a de baixo d'água ficam):

| o relógio do dia | a música |
|---|---|
| de 0 a 9.999 e de 23.460 a 23.999 | a do jogo, como sempre |
| de 10.000 a 11.999 (o fim da tarde) | nenhuma nova começa; a que toca termina sozinha (o `replaceCurrentMusic` falso) |
| de 12.000 a 23.459 (do pôr do sol ao fim da noite das criaturas) | a vazia, que corta a que ainda toca (o `replaceCurrentMusic` verdadeiro) e não deixa nenhuma começar |

O fim da tarde sem música nova faz quase nenhuma chegar viva ao pôr do sol (o corte é seco: o jogo não tem o fade da música). Os
intervalos (12.000 a 24.000 tiques) são os da música do jogo: a 1ª música do dia vem no tempo de sempre.

### 1.11 O humor das ruínas (o pacote 2, a parte 2 declarada; o anel 3)

O pedido S2 (a seção 4, o item 5): "o `setMoodSound` com os estalos da estrutura, o entulho caindo longe, o vento pela fresta; por
código (ruído); nada de gota d'água". Feito no pacote 2 porque a cota sobrou (20/11/2026).

- **Os sons** (`python lab/gera_sons.py ruina`, a síntese em `lab/vento/ruina.py`): 24 arquivos em `sounds/ruina/`, mono, 22.050 Hz,
  Vorbis q4, uma semente por arquivo (9701 a 9724), 0,35 MB ao todo. Só ruído (a lição `o-som-organico-nao-sai-do-codigo`):

  | tipo | quantos | a duração | o que é | a loudness (decodificada) |
  |---|---|---|---|---|
  | `estalo_01..08` | 8 | 0,97 a 1,59 s | 1 a 3 rachas (2 a 6 ms), o baque grave (90 a 260 Hz), o toque curto da peça (280 a 1.900 Hz, Q 3 a 8), o eco curto da sala e, às vezes, o pó escorrendo | −28 LUFS (o transiente tem a crista alta) |
  | `entulho_01..08` | 8 | 1,86 a 3,27 s | 5 a 13 impactos abafados (o 1º forte, os outros espaçando e enfraquecendo), o cascalho escorrendo, o passa-baixa de 4ª ordem da distância e a sala (0,4 a 0,9 s) | −23 LUFS |
  | `fresta_01..08` | 8 | 2,42 a 4,25 s | uma faixa estreita de ruído (o centro de 380 a 1.300 Hz, a largura de 1/12 a 1/30 dele) que incha e some, com o centro subindo um pouco com a força, e o sopro largo bem baixo | −24 LUFS |

- **O evento** `ruina.humor` (o sounds.json): os 24, o peso 4 (o estalo), 3 (o entulho) e 3 (a fresta), o `attenuation_distance` 24 (o
  mood toca a 2 blocos além de um bloco escuro a até 8 blocos: com o 16 do jogo, a 10 blocos sobraria 37%), a legenda "Barulho na
  ruína" / "Ruins settle". **Sem o prefixo `ambient.`:** tem posição, e o Sound Physics (a S1) dá o eco da sala; o `SonsAtmosfera`
  registra o evento (o bioma pede o `Holder`).
- **No jogo:** a `BiomasAtmosfera` troca o `mood_sound` (o `ambient.cave` do jogo, que tem gotas) dos cinco biomas (a tag
  `humor_das_ruinas`) pelo `ruina.humor`, com as regras do jogo que ele troca (o `LEGACY_CAVE_SETTINGS`: o humor sobe 1/6.000 por tique
  no escuro total, cai com a luz do céu; o som a 2 blocos além do bloco escuro sorteado a até 8). Toca nos interiores fundos, nos túneis
  do metrô e nas cavernas, ~1 vez a cada 5 min de escuro contínuo.
- **Os testes** (`lab/vento/test_ruina.py`, 6 casos): o plano (8 + 8 + 8, as sementes), os arquivos (mono, 22.050 Hz, as durações, só os
  do plano, < 1 MB), a loudness de cada tipo e o pico (≤ −0,5 dBFS) no OGG decodificado, a síntese repetindo igual, o evento no
  sounds.json (os 24, a legenda nas duas línguas, sem o `ambient.`), a tag dos 5 biomas. O `test_vento.py` conta o `ruina.humor` fora
  dos 3 eventos de hoje.

### 1.12 As provas do pacote 2

- **O JUnit** (a vaga leve, `:atmosfera:compileClientJava :atmosfera:test --tests 'com.devilsden.atmosfera.*'`): as 8 classes do pacote
  `vento`, 38 casos, mais o `NeblinaDaManhaTest` e o `AgendaTest` de antes. O que cada uma confere (o mínimo e o teto da lista, a S2.6 a
  S2.15):

  | a classe | o que confere | o medido (20/11/2026) |
  |---|---|---|
  | `CatalogoDoVentoTest` | o manifesto de verdade: 24 + 3 + 36, o cruzamento 80, cada evento no sounds.json, o `ambient.` na cama, a paleta cobrindo a tag `vento`, o calmo fora na tempestade | passa (6 casos) |
  | `CamaDoVentoTest` | 10.000 sorteios por bioma sem os 4 últimos nem o par, os 24 aparecendo; nenhum calmo na tempestade; 10 min com a noite entrando: o cruzamento, nenhum buraco, nunca 3 juntos; a pausa (`dt` 0) sem andar nem começar; a parada que guarda a memória | os 4 biomas: o mais raro saiu 156 a 206 vezes em 10.000, o mais comum 586 a 614; em 10 min com a noite: 22 segmentos, 17 diferentes, o cruzamento de 79,06 a 79,98 tiques do arquivo |
  | `RelogioDoVentoTest` | 20 tiques por segundo; 0 em 10 s de pausa; o engasgo de 3 s conta 60; o tempo que volta não conta | exato |
  | `ExposicaoTest` | ao ar livre 1; fechado 0 (a = 0,5 sob 2 blocos de teto, 0 sob 16); na porta de 0,4 a 0,6; caindo com a distância e subindo com as abertas; a potência igual | exato |
  | `RuidoSuaveTest` | 18 curvas de 10 min (os períodos de 8, 12 e 20 s): de < 0,1 a > 0,9, o passo ≤ 0,03 por tique; a mesma semente, a mesma curva | todas de 0,000 a 1,000 (o esticão de 1,5 prende ~8% do tempo na ponta); o maior passo 0,006 a 0,022 |
  | `RajadasTest` | 20.000 intervalos: a média a ± 5% e o coeficiente de variação de 0,9 a 1,1 (1,5, 3, 5 e 18 por minuto); nenhuma das 12 últimas e as 36 aparecendo; mais com areia na tempestade de areia | a média de 795 a 800 tiques (1,5/min), 402 (3/min), 236 (5/min), 67 (18/min); o CV de 0,997 a 1,008 |
  | `QuedaDoVentoTest` | o aviso (0,85): de 6 a 12 dB em 40 a 80 tiques (200 sementes); a queda sem caçada e a volta a 0; nunca > 12 dB fora do presságio; o presságio: o ganho 0 em ≤ 100 tiques e a volta; o chamado: 0 às 11.500, de 4 a 8 dB às 11.800, 0 às 12.200 (60 dias); de dia, nada; a pausa não mexe | o aviso de 9,61 a 12,00 dB, o ataque de 40 a 80 tiques (200 sementes espalhadas); o presságio: o ganho 0 em 57 a 92 tiques (50) |
  | `HoraEClimaDoVentoTest` | a noite sem pulo (≤ 0,002 por tique); o tom da noite de 0,85 a 0,9, um por noite; as janelas da música; V de 0,5 a 1,0 | exato |

- **A suíte do lab** (`python -m pytest lab/vento -q -p no:cacheprovider`): 22 casos (os 16 do pacote 1 e os 6 do humor), todos passam
  (20/11/2026).
- **A rodada** (`mods/dev/roteiros/alpha-s2p2.txt`, o mundo `teste_alpha_s2`, a semente 20261003; 20/11/2026, das 11:06 às 11:14, o ermo
  de pedra em (291, 348)): as linhas `[vento]` do log, o registro e o `ddc som` em cada cena. Nenhum erro nem "Unable to play" no log.

  | a cena | o medido |
  |---|---|
  | o ermo ao meio-dia, ao ar livre | `e` 1,00, `a` 1,00, V 0,50; 12 segmentos em ~5,5 min (18, 07, 10, 08, 01, 15, 09, 17, 04, 01, 16, 09): nenhum dos 4 últimos de volta, nenhum par repetido; "tocando 2" no cruzamento |
  | a caixa fechada de pedra | `e` 0,00, `a` 0,50 (as abertas 0/32, o teto 3): só a gêmea, à metade; as rajadas lá fora, × 0,25 (0,21 a 0,24) |
  | a porta (o buraco de 1 × 2) | as abertas seguiram 0: o chão do ermo logo depois da parede barrou o raio na altura dos olhos (o roteiro; a gravação refaz com o corredor limpo) |
  | o humor das ruínas | 3 `/playsound devilsden_atmosfera:ruina.humor`: tocaram, sem aviso |
  | o alto do pilar de 41 blocos | a altura 43,6 blocos, o reforço 1,00, V 0,99 a 1,00 |
  | a tempestade de poeira | a tempestade 1,00, V 0,94; as rajadas a 16,6 e 18,1 por minuto, a 3,4 a 8,1 blocos; o segmento sorteado médio (o calmo fora); parada a tempestade, 3,1 por minuto |
  | o chamado (11.800, o relógio andando) | a queda 5,7 dB (CHAMADO) |
  | a música | SEM_NOVA às 11.708, CORTADA às 12.000 |
  | o presságio (o Medo de teste 0,9 por 30 s, às ~11.985) | 7 s depois, a queda 60 dB (PRESSAGIO), o ganho 0; 5 s depois, "o motor desligou: o silêncio"; 33 s depois, "o motor ligou" com o Medo 0,55 (a queda 39,9 dB), e a queda 12 dB com o Medo 0,17 |
  | a meia-noite | o tom de fora 0,880 (a noite 0: de 0,85 a 0,9) em todo segmento novo |
  | o aviso da caçada (o Medo de teste 0,85 por 12 s) | 5 s depois, a queda 9,9 dB (MEDO); 35 s depois, 0 dB |
  | os canais (a F3 no `ddc som`) | o streaming 2/8 (a cama e a gêmea), 3 com a música, 4 no cruzamento; o estático 3 e 4/247; sem canal 0; perdidos 0 |
- **A gravação de 10 min no jogo** (20/11/2026, das 11:16 às 11:35; o roteiro `mods/dev/roteiros/alpha-s2p2-wav.txt`, o mundo
  `teste_alpha_s2_wav`; DENTRO do `maquina_sozinha.sh` e do `som_wav.sh`: o jogo inteiro em `<BD>/som/jogo.wav`, 195 MB, 48 kHz estéreo;
  a música do jogo em 0 no `options.txt` da pasta run, só nessa rodada, e o `stopsound`): o leito seco ao meio-dia, o jogador a 40,6 blocos
  acima do chão em volta (o `ir_bioma` o pôs no alto: V 1,0), 10 min parado ao ar livre, 6 min numa caixa fechada de pedra e, no fim, a
  porta com o corredor limpo. O trecho de cada cena pelas horas das linhas `[vento]` contra a do "OpenAL initialized" (11:17:22). A medida
  é a da conta (a 1.4, pela textura), no WAV: `python lab/gera_sons.py prova --wav <BD>/som/jogo.wav --de S --ate S`, com o atraso até a
  METADE do trecho (no máximo os 300 s da conta).

  | o trecho | o medido | o resultado |
  |---|---|---|
  | o controle (o `vento.ogg` em laço, 620 s, pelo mesmo caminho: 48 kHz estéreo no WAV) | a textura 1,004 em 12 s; o envelope 1,024 | a medida enxerga a repetição |
  | **fora, 594 s** (de 75 a 669 s do WAV; os atrasos até 294,5 s) | a textura: o maior pico 0,058 (em 270 s), nos períodos 0,018 a 0,040; o envelope (informado): 0,152 (em 258 s), nos períodos 0,077 a 0,151 | **PASSA** |
  | dentro da caixa fechada, 349 s (de 680 a 1.029 s; os atrasos até 172 s) | a textura: 0,068 (em 11 s), nos períodos 0,023 a 0,029; o envelope: 0,125 | passa (informado: o trecho é curto) |
  | a porta (o corredor limpo a leste) | as abertas 1/32, a abertura a 4 blocos, `e` 0,06, `a` 0,92; a rajada "na abertura", a 8,8 blocos | a exposição vê a porta |

- **A trava de coerência (a medida dentro):** com os atrasos até 300 s, o trecho de 349 s deu 0,117 em 279 s (9 × 31 s), com só 70 s de
  sobreposição: o acaso das lufadas lentas, não repetição (até 172 s, a metade, o maior foi 0,068). Por isso a medida do WAV usa o atraso
  até a metade do trecho; a conta do pacote 1 (10 min, até 300 s) é o mesmo critério. Uma gravação de 10 min dentro tira a dúvida.
- **A medida da E1** (o `lab/analisa_som.py vento` do ramo `alpha-e1p2`, `16e437f5`), no trecho de fora: a descorrelação em 1,80 s; "o
  maior pico depois de 2 s: 0,31 em 2,0 s" é a cauda da própria queda (a conta dela não tira o vizinho); de 5 a 300 s, a curva fica entre
  −0,16 e +0,16, sem pico de laço.
- **No registro, durante a gravação:** 40 segmentos em 18 min, nenhum dos 4 últimos de volta; 43 rajadas nos 10 min de fora (4,5 por
  minuto: a altura); os canais 2/8 de streaming (4 no cruzamento) e 3 a 6/247 estáticos; sem canal 0; perdidos 0.
- **O kit de escuta do dono** (fora do Git, em `C:\Users\pedro\.devilsden-build\kit-escuta\s2p2-vento\`, o `OUVIR.txt`, pelo `kit` da E1):
  01 o vento de hoje em laço (90 s), 02 o novo ao ar livre (90 s, no alto: +6 dB), 03 o novo na caixa fechada (60 s), 04 o novo com a porta
  aberta (26 s), cada um com o WAV e o espectrograma. Medido: o de hoje tem o centroide em 203 Hz (o ronco escuro); o novo ao ar livre, em
  2.107 Hz (a cama com a poeira e a areia, o assobio, as rajadas): o vento novo é bem mais claro. É a escolha do gerador (o pacote 1): o
  dono decide ouvindo.
- **As figuras e o resumo** (fora do Git): `C:\Users\pedro\.devilsden-build\previas\vento\jogo\` (fora) e
  `C:\Users\pedro\.devilsden-build\previas\vento\dentro\jogo\` (dentro), o `autocorrelacao.png` e o `prova_wav.json`; o `fora_vento_e1.png`
  (a medida da E1). O WAV fica em `C:\Users\pedro\.devilsden-build\wt-alpha-s2p2-build\som\jogo.wav` e os trechos em
  `C:\Users\pedro\.devilsden-build\previas\vento\trechos\`.

### 1.13 O que não foi feito (o pacote 2)

- **A gravação de 10 min DENTRO** (a caixa fechada teve 6 min, 349 s medidos: passa com os atrasos até a metade; a dúvida no fim da
  faixa de 300 s, a 1.12): o roteiro é o mesmo com o `esperar` de 12.000 na caixa.
- **Os espectrogramas no Git:** ficam fora (os 4 do kit e as figuras, a 1.12), porque a pasta das fotos não está no worktree (o sparse
  checkout); o integrador põe onde a estação põe os da E1, se quiser.
- **O alarme falso PRÓPRIO do vento:** não há. O vento só cai sem caçada quando o diretor manda (a queda sem caçada, 0,7 por 4 a 8 s,
  ≤ 1 a cada 3 min: a V5). Sem a V5 no main, o motor nunca cai de noite (só o chamado, pelo relógio).
- **A rajada na abertura com o Sound Physics** (a S1): o motor já põe a rajada na abertura quando o jogador está dentro; o eco e o
  abafado dela são da S1. A linha `tempestade.rajada=0` do `sound_rates` da S1 perde o sentido (o evento não toca mais).
- **Os detalhes do mundo** (a chapa batendo, a corrente, a placa, o vidro): fora do pedido S2 (a camada D da pesquisa); os que têm voz
  nunca saem do código.
- **O fade da música** no pôr do sol: o jogo não tem; o corte é seco quando uma música ainda toca às 12.000 (o fim da tarde sem música
  nova deixa isso raro).

### 1.14 Onde quebra, e o que conferir antes de mexer (o motor)

- **O vento mudo:** o manifesto não carregou (o log "[vento] o manifesto do vento não carregou"; o `ddc som` diz "SEM o manifesto"); o
  Ambiente ou o geral em 0; o bioma fora da tag `vento`; o fundo (fechado, com mais de 16 blocos de teto); o canal que faltou ("[vento]
  sem canal" no log; os canais da F3 no `ddc som`).
- **O volume 0 de uma categoria** (o integrador, 20/11/2026): o jogo para os sons da categoria em 0 e tira os canais, e o laço não volta
  sozinho. O motor confere o Ambiente e o geral a cada tique: em 0, desliga; de volta, liga de novo (um segmento novo, com a entrada de
  4 s, e os laços do assobio). A vigia cobre o volume que vai a 0 e volta entre dois tiques.
- **A pausa:** o motor não faz nada com o `isPaused()`. No jogo em rede (o servidor de fora), a pausa não pausa o jogo nem o som: o
  motor segue, como o resto.
- **Mudar a duração dos segmentos** (o gerador) não pede código: o motor lê os tiques do manifesto. Mudar o cruzamento pede o gerador e
  o manifesto juntos (as pontas de 4 s são do arquivo).
- **A V5 mudar as horas** (o chamado, o presságio) ou os níveis do Medo: as constantes da `QuedaDoVento` mudam junto (o contrato, a 1.9).
- **Bioma novo na tag `vento`:** o motor toca nele com a paleta do manifesto (a linha nova na `PALETA` do gerador); sem a linha, o peso 1
  em tudo (o `CatalogoDoVento.pesos`).
- **A exposição errada** (o vento de fora dentro de casa): a parede que não barra o movimento (a folha, a grade, a cerca) não conta. O
  `ddc som` mostra `e`, `a`, as direções abertas e a abertura.

Vizinhos: [[07-a-atmosfera]] · [[01-ambiente]] · [[21-as-criaturas]] · [[22-o-loot]]
