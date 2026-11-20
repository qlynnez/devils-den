# A lista da S2: o vento que não se repete (o pacote 1, o gerador)

atualizado: 20/11/2026
cobre: a 1ª tarefa da frente S2, o pacote 1 (o gerador no lab): cada camada do vento novo (a cama, as gêmeas de dentro, o assobio, as rajadas), os arquivos, as durações, os eventos do sounds.json, os alvos de loudness, o tamanho, as regras que o motor do cliente (o pacote 2) segue e o critério da medida (a autocorrelação de 10 min, em conta pura)

> O que está aqui é **PROPOSTA do agente** (os números, os nomes, os pesos), salvo as palavras do dono ("o barulho do vento não ser
> repetitivo", `docs/design/03-alpha-jogavel.md:86-87`) e o pedido da frente (`pedidos/S2.md`, a seção 4, o pacote 1). A fonte de tudo é o
> `lab/gera_sons.py` (com a síntese em `lab/vento/`): ninguém edita à mão os OGG novos, o manifesto nem as linhas novas do `sounds.json`.

## 1. As camadas

Os arquivos ficam em `mods/atmosfera/src/main/resources/assets/devilsden_atmosfera/sounds/vento/`; os eventos no espaço `devilsden_atmosfera`.

| id | camada | os arquivos | quantos | a duração | o formato | o evento | o alvo | o teste confere |
|---|---|---|---|---|---|---|---|---|
| S2.1 | a cama (fora) | `cama_01..24.ogg` | 24 (o pedido: 16 a 24) | 20 a 40 s; um número PRIMO de tiques, todos diferentes | estéreo, `stream`; as pontas suaves de 4 s (seno na entrada, cosseno na saída: a potência fica igual no cruzamento) | `ambient.vento.cama.NN` | −19 LUFS (o vento de hoje, −25, mais 6 dB de folga) | 16 a 24; 400 a 800 tiques, primos e distintos; estéreo; ±0,5 LU; a ponta começa e acaba no silêncio |
| S2.2 | as gêmeas de dentro | `dentro_01..24.ogg` | uma por segmento da cama | a da cama, amostra por amostra | estéreo, `stream`, as mesmas pontas; o passa-baixa de 500 a 800 Hz (4ª ordem); as MESMAS lufadas da cama e o ruído fino próprio | `ambient.vento.dentro.NN` | −25 LUFS (6 dB abaixo da cama) | a duração igual; quase nada acima de 1,5 kHz (< −30 dB); a lufada lenta igual à da cama (correlação ≥ 0,8); a onda diferente (correlação ≤ 0,2: sem filtro de pente na porta) |
| S2.3 | o assobio | `assobio_31.ogg`, `assobio_37.ogg`, `assobio_43.ogg` | 3 | 31, 37 e 43 s exatos (primos entre si: os três só voltariam juntos ao mesmo ponto em 13,7 h) | mono; laço circular (o fim emenda no começo); sem `stream` (estático: não gasta canal de streaming) | `ambient.vento.assobio.31`, `.37`, `.43` | −25 LUFS | a duração exata; a emenda sem degrau; mono |
| S2.4 | as rajadas | `rajada_01..36.ogg` | 36 (o pedido: 24 a 48) | 1,4 a 5 s, em tiques inteiros | mono (tocam com posição); `attenuation_distance` 48 | `vento.rajada.NN` e a família `vento.rajada` (sem o `ambient.`: o Sound Physics as processa) | −18 LUFS (as de hoje: −17,6 a −19,8) | 24 a 48; mono; ±0,5 LU; os 4 tipos presentes |
| S2.5 | o manifesto | `vento/manifesto.json` | 1 | | JSON | | | cada linha casa com um arquivo e um evento |

- **Os tipos:** a cama tem 4 timbres (largo, oco, poeira, areia: 6 de cada) e 3 forças (calmo 9, médio 10, agitado 5); a gêmea herda os
  dois. A rajada tem 4 tipos (simples, dupla, longa, com areia). O manifesto leva a paleta de cada bioma da tag `vento` (o peso de cada
  timbre; nenhum timbre fora, para o sorteio não encolher).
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

1. **A cama:** o sorteio por peso (a paleta do bioma) sem os 4 últimos; o próximo começa 80 tiques (4 s) antes do fim do atual, pelo relógio
   do motor, que para com o jogo pausado.
2. **A gêmea:** começa no MESMO tique do seu segmento; os volumes pela exposição `e` com a potência igual: fora `√e`, dentro `√(1−e)`, vezes
   o volume normal 0,5 (o nível do vento de hoje; até 1,0 na altura e na tempestade).
3. **O assobio:** os 3 laços juntos, cada um com o tom de 0,8 a 1,3 e o volume de 0 a 0,4 por ruído suave, independentes.
4. **As rajadas:** por Poisson; nenhuma das 6 últimas; o tom de 0,85 a 1,15; o volume de 0,4 a 1,0; com posição, a 8 a 20 blocos.
5. **Os canais:** o pico de streaming é 4 (a cama e a gêmea, dobradas no cruzamento); o assobio e as rajadas são estáticos.

## 5. O critério da medida (a prova do pacote 1, em conta pura)

- **A mistura:** 10 min como o motor tocaria (as regras da seção 4), feita a partir dos OGG decodificados, em 3 casos: fora (`e` = 1), na
  porta (0,5) e dentro (0).
- **As medidas:** a autocorrelação do envelope (o RMS em quadros de 50 ms) e a da textura (a energia de 8 faixas por quadro, menos a média
  móvel de 2 s: a estrutura fina, que repete exatamente quando o som repete).
- **O pico** num atraso = a autocorrelação nele menos a mediana da vizinhança (±5 s).
- **Passa:** nenhum pico ≥ 0,1 de 2 a 300 s, nem nos períodos das camadas (31, 37 e 43 s e os múltiplos; os 12 s de hoje).
- **O controle:** o vento de hoje (o arquivo de 12 s) em laço por 10 min tem de dar pico ≥ 0,5 em 12 s. Se não der, a medida não enxerga
  repetição, e a prova não vale.
- **O pior caso, informado:** o assobio sem o tom e o volume mexidos (o motor que largasse a modulação).
