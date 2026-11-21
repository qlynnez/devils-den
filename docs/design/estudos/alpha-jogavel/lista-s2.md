# A lista da S2: o vento que não se repete (o pacote 1, o gerador; o pacote 2, o motor)

atualizado: 21/11/2026
cobre: a 1ª tarefa da frente S2, o pacote 1 (o gerador no lab): cada camada do vento novo (a cama, as gêmeas de dentro, o assobio, as rajadas), os arquivos, as durações, os eventos do sounds.json, os alvos de loudness, o tamanho, as regras que o motor do cliente (o pacote 2) segue e o critério da medida (a autocorrelação de 10 min, em conta pura); e, na seção 7, a lista do pacote 2 (o motor no cliente da Atmosfera: o relógio que para na pausa, a cama, a gêmea pela exposição com as paredes, o assobio, as rajadas por Poisson, a altura, o bioma, a tempestade, a noite, a queda pelo Medo, o presságio, o chamado do crepúsculo, a música à noite, o comando ddc som), com o mínimo e o teto que cada teste confere

> O que está aqui é **PROPOSTA do agente** (os números, os nomes, os pesos), salvo as palavras do dono ("o barulho do vento não ser
> repetitivo", `docs/design/03-alpha-jogavel.md:86-87`) e o pedido da frente (`pedidos/S2.md`, a seção 4, o pacote 1). A fonte de tudo é o
> `lab/gera_sons.py` (com a síntese em `lab/vento/`): ninguém edita à mão os OGG novos, o manifesto nem as linhas novas do `sounds.json`.

## 1. As camadas

Os arquivos ficam em `mods/atmosfera/src/main/resources/assets/devilsden_atmosfera/sounds/vento/`; os eventos no espaço `devilsden_atmosfera`.

| id | camada | os arquivos | quantos | a duração | o formato | o evento | o alvo | o teste confere |
|---|---|---|---|---|---|---|---|---|
| S2.1 | a cama (fora) | `cama_01..24.ogg` | 24 (o pedido: 16 a 24) | 20 a 40 s; um número PRIMO de tiques, todos diferentes | estéreo, 22.050 Hz, Vorbis q3, `stream`; as pontas suaves de 4 s (seno na entrada, cosseno na saída: a potência fica igual no cruzamento) | `ambient.vento.cama.NN` | −19 LUFS (o vento de hoje, −25, mais 6 dB de folga) | 16 a 24; 400 a 800 tiques, primos e distintos; estéreo; ±0,2 LU no decodificado; o pico decodificado ≤ −0,5 dBFS; a ponta começa e acaba no silêncio |
| S2.2 | as gêmeas de dentro | `dentro_01..24.ogg` | uma por segmento da cama | a da cama, amostra por amostra | estéreo, 8.000 Hz, q3, `stream`, as mesmas pontas; o passa-baixa de 500 a 800 Hz (4ª ordem); as MESMAS lufadas da cama e o ruído fino próprio | `ambient.vento.dentro.NN` | −25 LUFS (6 dB abaixo da cama) | a duração igual; quase nada acima de 1,5 kHz (< −30 dB); a lufada lenta igual à da cama (correlação ≥ 0,8); a onda diferente (correlação ≤ 0,2: sem filtro de pente na porta) |
| S2.3 | o assobio | `assobio_31.ogg`, `assobio_37.ogg`, `assobio_43.ogg` | 3 | 31, 37 e 43 s exatos (primos entre si: os três só voltariam juntos ao mesmo ponto em 13,7 h) | mono, 16.000 Hz, q4; laço circular (o fim emenda no começo); sem `stream` (estático: não gasta canal de streaming) | `ambient.vento.assobio.31`, `.37`, `.43` | −25 LUFS | a duração exata; a emenda sem degrau; mono |
| S2.4 | as rajadas | `rajada_01..36.ogg` | 36 (o pedido: 24 a 48) | 1,4 a 5 s, em tiques inteiros | mono, 22.050 Hz, q4 (tocam com posição); `attenuation_distance` 48 | `vento.rajada.NN` e a família `vento.rajada` (sem o `ambient.`: o Sound Physics as processa) | −18 LUFS (as de hoje: −17,6 a −19,8) | 24 a 48; mono; ±0,2 LU no decodificado; os 4 tipos presentes |
| S2.5 | o manifesto | `vento/manifesto.json` | 1 | | JSON | | | cada linha casa com um arquivo e um evento |

- **Os tipos:** a cama tem 4 timbres (largo, oco, poeira, areia: 6 de cada) e 3 forças (calmo 9, médio 10, agitado 5); a gêmea herda os
  dois. A rajada tem 4 tipos (simples, dupla, longa, com areia). O manifesto leva a paleta de cada bioma da tag `vento` (o peso de cada
  timbre: 2 nos dois do bioma, 1 nos outros; nenhum fora, para o sorteio não encolher) e o peso da força (o normal: calmo 2, médio 2,
  agitado 1; a tempestade: 0, 1 e 2). **Mudou na medida (20/11/2026):** os pesos de 1 a 9 da 1ª versão concentravam o sorteio (16
  segmentos diferentes em 25); ficaram brandos.
- **A taxa de cada arquivo** é a menor que guarda o que a camada tem (a síntese é a 44,1 kHz; a reamostragem pela FFT, circular).
  **Mudou na medida:** tudo a 44,1 kHz q4 dava ~16 MB (a cama sozinha ~9 MB).
- **Uma semente por arquivo**, todas `long`: a cama 9301 a 9324, a gêmea 9401 a 9424 (a lufada sai da semente da cama), o assobio 9531,
  9537 e 9543, a rajada 9601 a 9636; o plano (as durações, os timbres) 9300.
- **Só ruído** (a lição `o-som-organico-nao-sai-do-codigo`): nada com voz, nenhum rangido, nenhuma gota d'água.

## 2. O que fica igual

- Os 6 sons de hoje (`vento.ogg`, `rajada_1..3.ogg`, `tremor_1..2.ogg`) e os eventos `ambiente.vento`, `tempestade.rajada` e
  `terremoto.tremor`, **byte a byte**: o gerador os refaz iguais (conferido em 20/11/2026) e o teste confere o SHA-1 de cada um. O clima de
  hoje não muda até o pacote 2 tirar o laço do bioma.
- Nenhuma digital muda (só sons).

## 3. O tamanho

Tudo junto abaixo de 10 MB (o pedido); o medido vai no manifesto, e o teste confere.

## 4. As regras do motor (o pacote 2), que o gerador já prepara

1. **A cama:** o sorteio por peso (a paleta do bioma × a força) sem os 4 últimos (o pedido) **e sem repetir o par** (o segmento que veio
   depois deste da última vez fica fora: a medida achou o par repetido, ~60 s iguais 3 min depois, com só os 4 últimos); o próximo começa
   80 tiques (4 s) antes do fim do atual, pelo relógio do motor, que para com o jogo pausado. PROPOSTA medida: o tom do par de 0,95 a 1,05
   a cada vez.
2. **A gêmea:** começa no MESMO tique do seu segmento; os volumes pela exposição `e` com a potência igual: fora `√e`, dentro `√(1−e)`, vezes
   o volume normal 0,5 (o nível do vento de hoje; até 1,0 na altura e na tempestade).
3. **O assobio:** os 3 laços juntos, cada um com o tom de 0,8 a 1,3 e o volume de 0 a 0,4 por ruído suave, independentes.
4. **As rajadas:** por Poisson; nenhuma das 12 últimas (um terço das 36); o tom de 0,85 a 1,15; o volume de 0,4 a 1,0; com posição, a 8 a
   20 blocos.
5. **Os canais:** o pico de streaming é 4 (a cama e a gêmea, dobradas no cruzamento); o assobio e as rajadas são estáticos.

## 5. O critério da medida (a prova do pacote 1, em conta pura)

- **A mistura:** 10 min como o motor tocaria (as regras da seção 4), feita a partir dos OGG decodificados, em 3 casos: fora (`e` = 1), na
  porta (0,5) e dentro (0).
- **As medidas:** a autocorrelação do envelope (o RMS em quadros de 50 ms) e a da textura (a energia de 8 faixas por quadro, menos a média
  móvel de 2 s: a estrutura fina, que repete exatamente quando o som repete).
- **O pico** num atraso = a autocorrelação nele menos a maior das medianas dos dois lados (de 0,6 a 5 s antes e depois: a queda natural
  dos primeiros segundos não conta como pico).
- **Passa, pela textura:** nenhum pico ≥ 0,1 nos períodos das camadas (31, 37 e 43 s e os múltiplos até 300 s; os 12 s de hoje), em cada
  caso; e, na mistura inteira (fora, porta, dentro), nenhum pico ≥ 0,1 em atraso nenhum de 2 a 300 s.
- **O envelope vai informado. Mudou na medida (20/11/2026):** a 1ª versão contava também o envelope, mas em 10 min o ruído da própria
  estimativa dele chega a ~0,1 a 0,2 sem repetição nenhuma (a referência, a cama com cada segmento uma vez só, dá isso), e ele não enxerga
  a repetição pequena que a textura enxerga (o assobio parado, na mistura). Ele segue no relatório, com o controle e a referência.
- **O controle:** o vento de hoje (o arquivo de 12 s) em laço por 10 min tem de dar pico ≥ 0,5 em 12 s. Se não der, a medida não enxerga
  repetição, e a prova não vale.
- **O pior caso, informado:** o assobio sem o tom e o volume mexidos (o motor que largasse a modulação).

## 6. O medido (20/11/2026)

- **Os arquivos:** 87 (24 + 24 + 3 + 36), **8,04 MB** (a cama 4,72; as gêmeas 2,64; o assobio 0,16; as rajadas 0,53); a loudness
  decodificada a ±0,15 LU do alvo; o pico decodificado ≤ −0,51 dBFS. Os 6 de hoje, byte a byte. 88 eventos novos no sounds.json.
- **Mudou na medida:** o Vorbis sobe ~0,2 a 0,7 LU e até +2,8 dB de pico no ruído (3 segmentos da cama decodificavam acima de 0 dBFS):
  o gerador agora confere o OGG decodificado e corrige cada arquivo (o ganho e o teto); o teto é um ganho suave, não a onda dobrada.
- **A prova (10 min, 3 sementes): PASSA.** O controle dá 1,00 (textura) e 1,03 (envelope) em 12 s. A mistura inteira (fora, porta,
  dentro): a textura no máximo 0,088, e nos períodos no máximo 0,046; a referência sem repetição nenhuma dá 0,059 a 0,070. O pior caso (o
  assobio parado) sozinho dá 0,358; na mistura, 0,082. Sem a regra do par, a cama sozinha dá 0,157 (o par repetido). O envelope (informado)
  fica de 0,10 a 0,19, no mesmo chão da referência (0,11 a 0,15).
- **Os testes:** `python -m pytest lab/vento -q -p no:cacheprovider`, 16 casos, todos passam.
- **O teste leve da Atmosfera** (o sounds.json mudou): `:atmosfera:test --tests NeblinaDaManhaTest` pela vaga leve 1 às 08:13 (depois do
  build inteiro do trem), BUILD SUCCESSFUL em 1 min 4 s; o `processResources` copiou os 88 arquivos de `sounds/vento/`.

## 7. O pacote 2: o motor no cliente (a lista, 20/11/2026)

> **PROPOSTA do agente** (os números, os nomes, as faixas), salvo o pedido da frente (`pedidos/S2.md`, a seção 4, o pacote 2) e as regras do
> manifesto (a seção 4 acima). A lógica pura fica no `src/main` da Atmosfera (`com.devilsden.atmosfera.vento`: o JUnit a alcança); o que
> toca o jogo (o tique, as instâncias de som, os raios, o mixin da música, o comando) fica no `src/client` (`com.devilsden.atmosfera.client.vento`).

| id | o nome | onde | a regra (a chance, a faixa) | as variações | o que o teste confere (o mínimo e o teto) |
|---|---|---|---|---|---|
| S2.6 | o relógio do motor | `RelogioDoVento` (puro) | o tempo REAL (o `Util.getNanos`) somado só com o jogo rodando: o `Minecraft.isPaused()` para o relógio, e nada toca (nenhum `play`) com ele parado | | parado na pausa: 0 tique em 10 s de pausa; rodando: 20 tiques por segundo; a 1ª chamada não pula; o tempo que volta não conta |
| S2.7 | a cama no cliente | `CamaDoVento` (pura) e `MotorDoVento` | o sorteio pela paleta do bioma × o peso da força, sem os 4 últimos e sem repetir o par; o próximo começa 80 tiques DO ARQUIVO antes do fim do atual (a cabeça de cada segmento anda o tom por tique: a noite e o tom do par mudam a duração, e o cruzamento acompanha) | o tom do par de 0,95 a 1,05 a cada segmento; o tom da noite de 0,85 a 0,9 (um por noite) | 10.000 sorteios: nenhum dos 4 últimos, nenhum par repetido; os 24 aparecem (nenhum zero); na tempestade, nenhum calmo; o cruzamento de 80 tiques do arquivo (no máximo um passo, 1,05, abaixo) em 10 min com a noite entrando; nenhum buraco; 15 a 24 segmentos diferentes em 10 min |
| S2.8 | a gêmea e a exposição | `Exposicao` (pura) e os raios no `MotorDoVento` | `e` = 1 ao ar livre (nada que barre o movimento acima dos olhos, pelo mapa de alturas: o vidro e o teto contam); dentro, 32 raios na altura dos olhos até 24 blocos: a direção ABERTA acha o céu sem bater em nada (o `clip` pela colisão: a parede, o vidro e a porta fechada barram, a porta aberta não); `e` = 0,6 × √(abertas × 2/32, no máximo 1) / (1 + (d − 1)/2), com `d` a abertura mais perto; o nível geral `a` = 1 − 0,6 × (d − 1)/23; fechado (nenhuma aberta), `a` = 0,5 sob até 3 blocos de teto, caindo a 0 com 16 (a caverna); a cama √e, a gêmea √(1 − e), as duas × `a`; suavizados em ~1 s | | ao ar livre 1 e 1; fechado, `e` = 0; na porta (d = 1, 12 a 16 das 32 direções abertas) `e` de 0,4 a 0,6; `e` cai com `d` e sobe com as abertas; a potência igual (√e² + √(1 − e)² = 1) |
| S2.9 | o assobio | `RuidoSuave` (puro) e o `MotorDoVento` | os 3 laços juntos, estáticos (o laço do OpenAL); cada um com o tom de 0,8 a 1,3 e o volume de 0 a 0,4 por ruído suave (2 ruídos por laço, sementes da sessão), × o nível geral × a queda | os períodos do ruído de 8 a 20 s (o tom) e de 8 a 15 s (o volume), sorteados | o valor em [0, 1]; em 10 min o mínimo < 0,1 e o máximo > 0,9 (cobre a faixa); o passo por tique ≤ 0,03 (sem pulo); a mesma semente, a mesma curva |
| S2.10 | as rajadas | `Rajadas` (pura) e o `MotorDoVento` | Poisson pela força da cama (calmo 1,5, médio 3, agitado 5 por minuto), +50% no alto, +15 por minuto × a tempestade; nenhuma das 12 últimas; a com areia com peso 3 na tempestade de areia, 1,5 no deserto, 0,6 no resto; o tom de 0,85 a 1,15; o volume de 0,4 a 1,0; com posição: a 8 a 20 blocos contra o vento (de onde ele vem, o oeste, ± 75°) em 80%, em qualquer direção em 20%, de 0 a 4 blocos acima dos olhos; dentro, na abertura mais perto, 2 a 6 blocos para fora; na tempestade, mais perto (3 a 10) | o tipo, o tom, o volume, a direção | 20.000 intervalos: a média a ± 5% de 60/λ e o coeficiente de variação de 0,9 a 1,1 (Poisson); nenhuma das 12 últimas; as 36 aparecem |
| S2.11 | a altura, o bioma, a tempestade, a noite | `HoraDoVento` e `ClimaDoVento` (puros) e o `MotorDoVento` | o volume da cama V = 0,5 × (1 + reforço), o reforço = a altura (de 8 a 40 blocos acima do chão: o menor de 8 pontos a 16 blocos) + 0,8 × a tempestade, até 1; a paleta do bioma pelo manifesto (o bioma fora da tag `vento`: o vento some em ~3 s); a tempestade troca o peso da força (o calmo sai) a partir de 0,5; a noite: 0 de dia, sobe de 12.000 a 13.000, 1 até 23.000, desce até 24.000 | o tom da noite por noite | V de 0,5 a 1,0; a noite 0 ao meio-dia, 1 à meia-noite, sem pulo no crepúsculo; o tom da noite de 0,85 a 0,9 e diferente entre noites |
| S2.12 | a queda pelo Medo | `QuedaDoVento` (pura) | o alvo pelo nível `m` do `MedoNoCliente`: 0 abaixo de 0,15; de 0 a 6 dB de 0,15 a 0,4; de 6 a 12 dB de 0,4 a 0,85, vezes um fator do evento (0,8 a 1,0) e preso de 6 a 12; o ataque em 2 a 4 s (sorteado a cada subida de ≥ 0,05); a volta no máximo 1,5 dB/s (6 dB/s abaixo de −20 dB); toda camada cai (a cama, a gêmea, o assobio, as rajadas) | a profundidade e o ataque por evento | o aviso (0,85): de 6 a 12 dB em 40 a 80 tiques; a queda sem caçada (0,7 por 4 a 8 s): 6 a 12 dB; nunca mais de 12 dB fora do presságio; com `m` = 0 volta a 0 dB |
| S2.13 | o presságio da noite pesada | `QuedaDoVento` | `m` ≥ 0,88 no crepúsculo (o relógio de 11.500 a 12.900: nenhuma caçada antes das 13.000) = o vento morre de todo (o ganho 0) em 3 a 5 s, e nenhuma rajada | | às 12.000 com 0,9: o ganho 0 em ≤ 100 tiques; à meia-noite com 0,9 (a caçada): ≤ 12 dB |
| S2.14 | o chamado do crepúsculo | `QuedaDoVento` | a calmaria do entardecer: o vento cai de 4 a 8 dB de 11.740 a 11.800 (o chamado da V6), fica 6 a 10 s e volta em ~5 s; a profundidade e a duração por dia | por dia | às 11.800 a queda de 4 a 8 dB; às 11.500 e às 12.200, 0 |
| S2.15 | a música à noite sai (Q28) | `MusicaDaNoite` (pura) e o `MusicaDaNoiteMixin` (o `Minecraft.getSituationalMusic`) | de 10.000 nenhuma música nova começa (a que toca termina); de 12.000 a 23.460 a `Music` vazia (`SoundEvents.EMPTY`) que corta a que ainda toca; de dia, a do jogo; só no mundo de cima e só no lugar da música do jogo (o menu, os créditos e a de baixo d'água ficam) | | as janelas: 9.999 a do jogo; 10.000 sem nova; 12.000 e 0:00 cortada; 23.460 a do jogo |
| S2.16 | o laço do bioma sai | `BiomasAtmosfera` e o `Ceu` | sai o `setAmbientSound(VENTO)`; as rajadas da tempestade do `Ceu` (os 3 arquivos na posição do jogador) passam ao motor; o tremor fica; o evento `ambiente.vento` e o `vento.ogg` ficam (o "antes" do kit de escuta) | | a rodada: nenhum `ambiente.vento` tocando |
| S2.17 | o comando de cliente | `ComandoDoVento` (`ddc som`; nunca a raiz `dd`) | `ddc som` (o estado: o segmento, `e`, `a`, V, o Medo, a queda, a noite, os canais da F3, a música), `ddc som registro` (liga e desliga as linhas `[vento]` no log), `ddc som teste medo <nível> [segundos]` (um Medo DE TESTE só do motor, que cai como o do núcleo: o `MedoNoCliente` não muda) | | o roteiro chega a ele (o `comando ddc som`) |
| S2.18 | a rodada | `mods/dev/roteiros/alpha-s2p2.txt` | o ermo de dia, ao ar livre e dentro de uma construção, o alto, a tempestade de poeira, o crepúsculo (o chamado), a noite (o tom), o Medo de teste (0,85 e o presságio às 12.000), a música à noite | | as linhas `[vento]`: os segmentos trocando sem os 4 últimos, a gêmea, `e` dentro < 0,6 e fora 1, as rajadas, a queda, o ganho 0 no presságio, o tom da noite; o streaming ≤ 4 do vento (a F3); nenhum erro |
| S2.19 | a gravação de 10 min (o WAV; feita, a 7.1) | o roteiro `alpha-s2p2-wav.txt` dentro do `maquina_sozinha.sh` e do `som_wav.sh` (a E1, o pacote 2); a medida pelo `python lab/gera_sons.py prova --wav` (a mesma da conta) e, informada, pelo `lab/analisa_som.py vento` da E1 | o integrador liberou (20/11/2026 ~09:40) | | a autocorrelação de 10 min ao ar livre sem pico de repetição (o critério da seção 5, pela textura, com o atraso até a metade do trecho); o controle (o vento de hoje em laço) ≥ 0,5 em 12 s |
| S2.20 | o humor das ruínas (o anel 3; feito, a cota sobrou) | `lab/vento/ruina.py` (o `gera_sons.py ruina`), `sounds/ruina/`, o `ruina.humor`, a tag `humor_das_ruinas`, o `mood_sound` na `BiomasAtmosfera` | o `mood_sound` do jogo (o `ambient.cave` dos 5 biomas) troca: o estalo da estrutura, o entulho caindo longe, o vento pela fresta; só ruído, nenhuma gota | 8 estalos, 8 entulhos, 8 frestas; o peso 4, 3 e 3 | os 24 (8 + 8 + 8), mono, 22.050 Hz, < 1 MB; a loudness por tipo ±0,2 LU e o pico ≤ −0,5 dBFS no decodificado; o evento com os 24 e a legenda; a tag com os 5 biomas |
| S2.21 | as rajadas com o Sound Physics no jogo (a revisão independente, 21/11/2026) | `Rajadas.volumeDaRajada` (a conta do núcleo, o `AtenuacaoDoJogo`) e o `MotorDoVento` | o nível da rajada é o do jogo puro (o volume × (1 − d/48), o medido de 20/11); com o mod no jogo, o volume tocado desce para o mesmo nível (com o fator 1, a metade); o nível que sai pelo `nivelQueSai` (o produto cortado em 1: a correção da V6, 21/11 ~09:00); a distância da câmera (o ouvinte) | o fator do mod (o `attenuation_factor`) | sem o mod, o volume igual; com o fator 1, o nível que sai igual (< 0,01 dB) de 2 a 26 blocos e o volume na metade; o resto da conta de antes (+5,65 dB a 2 blocos a 0 de 24 em diante) medido e zerado; com o fator 1,5, igual onde dá e o volume em 1 onde não dá; o `attenuation_distance` 48 de todo `vento.rajada.*` no sounds.json |

### 7.1 O medido do pacote 2 (20/11/2026)

- **O JUnit** (a vaga leve, 49 casos da Atmosfera: os 38 do pacote `vento` e os 11 de antes; o cliente compila): passa. A cama: em
  10.000 sorteios por bioma, o mais raro saiu 156 a 206 vezes (nenhum zero), o mais comum 586 a 614; 10 min com a noite entrando:
  22 segmentos, 17 diferentes, o cruzamento de 79,06 a 79,98 tiques do arquivo. O ruído: de 0,000 a 1,000, o maior passo 0,022. As
  rajadas: a média a menos de 2% de 60/λ, o CV de 0,997 a 1,008. A queda: o aviso de 9,61 a 12 dB em 40 a 80 tiques; o presságio, o
  ganho 0 em 57 a 92 tiques; o chamado de 4 a 8 dB às 11.800.
- **Mudou na medida:** o ruído do assobio com o esticão de 1,3 deixava 2% das curvas sem cobrir a faixa (1.200 curvas de 10 min no
  lab); com 1,5, 0,3%. O `java.util.Random` de sementes pequenas seguidas repete o 1º sorteio (o teste da queda varria só 11,35 dB): o
  teste espalha a semente (o motor já semeia com um `long` inteiro).
- **O lab:** 22 casos (os 16 do pacote 1 e os 6 do humor das ruínas), todos passam.
- **A rodada** (`alpha-s2p2`, o mundo `teste_alpha_s2`, 20/11/2026 das 11:06 às 11:14): passa, salvo a porta. Fora: `e` 1, `a` 1, V 0,5,
  12 segmentos sem os 4 últimos e sem par repetido; a caixa fechada: `e` 0, `a` 0,5; o alto: V 1,0; a tempestade: V 0,94 e 16,6 a 18,1
  rajadas por minuto a 3,4 a 8,1 blocos; o chamado 5,7 dB; a música SEM_NOVA às 11.708 e CORTADA às 12.000; o presságio: 60 dB, o ganho
  0, o motor desligado e de volta 33 s depois; a noite: o tom 0,880; o aviso: 9,9 dB em 5 s; o streaming 2 a 4 de 8; nenhum erro. **A
  porta não abriu** (as abertas 0): o chão do ermo barrou o raio depois da parede; o roteiro da gravação limpa o corredor.
- **A gravação de 10 min no jogo** (`alpha-s2p2-wav`, 20/11/2026 das 11:16 às 11:35, dentro do `maquina_sozinha.sh` e do `som_wav.sh`; o
  leito seco, o jogador no alto, V 1,0): **PASSA**. Fora, 594 s: a textura no máximo 0,058 (em 270 s), nos períodos 0,018 a 0,040 (o
  controle, o vento de hoje em laço pelo mesmo caminho: 1,004 em 12 s); o envelope informado, 0,152. Dentro da caixa fechada, 349 s: 0,068
  (os atrasos até a metade do trecho, 172 s). A porta com o corredor limpo: 1 direção aberta, a 4 blocos, `e` 0,06, `a` 0,92, a rajada na
  abertura. **Mudou na medida:** a medida do WAV leva o atraso até a METADE do trecho (com até 300 s, a caixa de 349 s deu 0,117 em 279 s,
  com 70 s de sobreposição: o acaso). O kit de escuta do dono (o antes e o depois) em `C:\Users\pedro\.devilsden-build\kit-escuta\s2p2-vento\`.

### 7.2 O medido de 21/11/2026 (as rajadas com o Sound Physics, a S2.21)

- **O JUnit** (a vaga leve 2, 21/11/2026 às 05:32; o cliente compila): os 53 casos da Atmosfera passam, 4 novos no `RajadasTest` (o alcance 48 no sounds.json, o volume igual sem o mod, o nível igual com o mod no fator 1, o volume preso em 1 no fator 1,5). ⚑ Os números desta linha saíram da conta de antes (o fator cortado em 1 sozinho, até o `676f7e65`): o "sem a conta, +1,6 dB a 8, +3,0 a 14, +4,7 a 20" e o "com a conta, 0,0000 dB" valiam só naquele modelo. O certo (o produto cortado em 1, o que o WAV da V6 mediu) está na correção abaixo: sem a conta, +6,02 dB em toda distância; com a conta de antes, +5,65 dB a 2 blocos até 0 de 24 em diante; com a de agora, 0,0000 dB.
- **O que fica:** a cama, a gêmea e o assobio não mudam (sem posição e `ambient.`); o humor das ruínas sobe com o mod (+1,2 a +6 dB a 3 a 12 blocos) e fica sem desconto: quem o toca é o jogo (o `mood_sound`). A rodada com o mod no jogo (as rajadas no WAV, com e sem o `-Pdevilsden.som`) fica para o integrador combinar.
- **A correção de 21/11/2026 ~09:10** (o ramo `alpha-aa-s2p2b`: o main `15c04011` com o `676f7e65` da V6, o AL_MAX_GAIN cortando o
  produto do volume pelo fator, não o fator sozinho): com a conta de antes, a rajada com o mod ficava alta a menos de 24 blocos, **+5,65
  dB a 2, +4,44 a 8, +3,03 a 14, +1,34 a 20, 0 de 24 em diante**; agora, 0,0000 dB (o volume tocado é a metade do desenhado com o fator 1).
  O código das rajadas não mudou de número; os testes medem o nível que sai pelo `nivelQueSai` e ganharam o `oRestoDaTravaDeAntes`. A
  vaga leve fechada (a máquina sozinha da G3): PELA REFLEXÃO e sem o Gradle, a fase B (o núcleo de agora) passa os 9 do `RajadasTest` e os
  6 do `CatalogoDoVentoTest`; a fase A (a conta de antes, no mundo que o WAV mediu) falha 3 dos 9.
- **A reverificação de 21/11/2026 ~10:00** (os N42, N43 e N45 sobre a junção 17 `4437c628`, que não tinha o `676f7e65` nem o `e63a956e`;
  o ramo `alpha-aa-s2p2c`): os números de 2 a 23 blocos, os testes pelo produto cortado, o doc 23 (a 1.15) e a javadoc do `Rajadas` já
  fechavam no `e63a956e`; faltava esta 7.2 (o 1º item com os números da conta de antes, agora marcados). O `oRestoDaTravaDeAntes` mede
  agora CADA bloco de 2 a 26: antes de +5,65 dB (2) a +0,35 dB (23) e 0 de 24 em diante; agora 0,0000 em todos. O N37 também: a javadoc
  da `QuedaDoVento` e o contrato no doc 23 (a 1.9) dizem que o vento da caçada perto é só nas ~80% com o Medo do aviso e nunca na
  silenciosa. Pela reflexão (a vaga leve fechada pela máquina sozinha da G3): 22 casos, 0 falha.
