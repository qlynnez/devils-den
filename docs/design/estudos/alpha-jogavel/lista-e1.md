# A lista da E1, pacote 1: os passos novos do roteiro e o jogador de teste

atualizado: 19/11/2026
cobre: a lista executável do pacote 1 da frente E1 da Alpha jogável (o pedido em `pedidos/E1.md`, seção 4, "Pacote 1"): cada passo novo do roteiro do mod dev (o `medir_fps`, o `brilho`, o `sobrevivencia`, o `limite`, o `andar`, o `correr`, o `olhar`) e o jogador de teste (`/dd teste jogador`), com a sintaxe, a saída, o ensaio e o critério que a rodada confere; o FPS de base (as 3 cenas) fica pronto para a janela da máquina sozinha

**O pedido do dono** (19/11/2026, `docs/design/03-alpha-jogavel.md`): as provas que a foto parada não dá; a criatura que "persegue o jogador"
(`:32`) e o terror que "a gente sabe medir" (`:36-37`). **Tudo o mais aqui é proposta do agente** (a E1), para o integrador conferir antes do
código pesado.

**As regras desta lista.** Os passos novos servem a todas as frentes (o contrato, a seção 6 do pedido); os roteiros de antes rodam iguais (os
passos de hoje não mudam); um zero na medida é defeito (o passo escreve ERRO no `roteiro.log`, nunca um número vazio); o número medido no
jogo vale e se anota; nenhum teste afirma tempo. O ensaio só prova que o passo funciona; **o número de base pede a trava `maquina-sozinha`**.

## 1. Os passos do roteiro

| id | o passo | a saída | o ensaio (`e1-ensaio.txt`) | o critério |
|---|---|---|---|---|
| E1-1 | `medir_fps SEGUNDOS NOME [jogador] [fundo]` (SEGUNDOS de 1 a 3.600; NOME de letras, números, `_` e `-`): o tempo de cada quadro do cliente, lido do `FrameTimer` do jogo (o mesmo do gráfico do F3: o intervalo entre o fim de um quadro e o do seguinte). Sem opção, **livre**: o VSync desligado e o teto de FPS no "ilimitado" durante a medida (a folga da máquina), e de volta ao que eram no fim; com `jogador`, as opções como estão (o padrão do jogo: o VSync e o teto de 120; a tela de 60 Hz corta em 60). Sem `fundo`, o roteiro espera a medida acabar; com `fundo`, os passos seguintes rodam durante a medida (a medida andando), e o `sair` espera ela acabar | `saida/NOME/quadros.csv` (`quadro,inicio_ms,ms`: um quadro por linha) e `saida/NOME/resumo.csv` (uma linha: os quadros, os segundos medidos, o FPS médio, a mediana, o p95, o p99, o 1% mais lento, o pior quadro, a janela em pixels, a tela cheia, o VSync e o teto usados, a distância, os gráficos, a posição, a hora, os chunks desenhados, a placa); o resumo numa linha do `roteiro.log` | 10 s livre e 10 s `jogador` no ermo ao meio-dia; 5 s `fundo` durante um `correr` | os quadros > 0 (zero é ERRO); os segundos medidos a ±10% do pedido; mediana ≤ p95 ≤ p99 ≤ pior; o 1% mais lento ≥ p99; no `jogador`, o FPS médio ≤ 62 (a tela de 60 Hz); o VSync e o teto de volta ao que eram (o `resumo.csv` diz o que valeu) |
| E1-2 | **o FPS de base** (`e1-fps-base.txt`): o jogo sem nada, nas 3 cenas fixas, 60 s cada, no padrão do jogo (12 chunks, Detalhado): (a) o ermo ao meio-dia; (b) a avenida da metrópole com veículos, ao meio-dia; (c) a mesma avenida à meia-noite com a tempestade de poeira e os raios secos. Cada cena duas vezes: livre (a folga) e `jogador` (o que o jogador vê com o VSync) | 6 pastas `saida/base_*` | **não roda no ensaio**: pede a janela da máquina sozinha (sem build, sem outro cliente, sem o Blender) | os 6 resumos anotados no doc 05 e no quadro; vão à G0, à G3 e à V1 |
| E1-3 | `brilho V` (V de 0 a 1, com ponto: o `gamma` do jogo, 0,5 é o padrão) | a linha no log (de quanto para quanto); o `sair` devolve o brilho de antes | de noite, a foto com `brilho 0` e com `brilho 1` | a foto do 1 mais clara que a do 0 (a luminância média ≥ 1,2 vez); V fora de 0 a 1 reprova no `Roteiro` |
| E1-4 | `sobrevivencia` (depois do `mundo`): o jogador no modo sobrevivência; a resistência fica a cargo de quem mede (a V5 usa o dano virtual) | a linha no log com a vida e a comida | depois da pista, antes de andar | o modo do cliente vira sobrevivência em até 200 tiques; senão ERRO e o roteiro para |
| E1-5 | `limite MIN` (1 a 85; um só por roteiro, de onde estiver): o limite da rodada no lugar dos 20 min fixos (a chamada inteira do `rodada_em.sh` fica abaixo de 90 min: ~1 a 2 min de abrir o jogo mais o limite) | "limite do roteiro: MIN min" no começo do log; "TEMPO ESGOTADO (o limite de MIN min)" se passar | `e1-ensaio-limite.txt`: `limite 2` e uma espera de 3 min | o TEMPO ESGOTADO a 2 min (±20 s) do começo do roteiro; MIN fora de 1 a 85, ou dois `limite`, reprova no `Roteiro` |
| E1-6 | `andar SEGUNDOS DIREÇÃO` e `correr SEGUNDOS DIREÇÃO` (DIREÇÃO: `frente`, `tras`, `esquerda` ou `direita`, a tecla segurada em relação a onde o jogador olha; não pula: o obstáculo para o jogador); `andar SEGUNDOS X Z` e `correr SEGUNDOS X Z` (para um ponto; `~` é relativo a onde o jogador está: `~20 ~0`): vira para o ponto a cada tique, pula o obstáculo de 1 bloco e para ao chegar (a 0,7 bloco). O `correr` segura a tecla de correr do jogo (as regras do jogo valem: a fome acima de 6, sem cegueira). O roteiro espera os SEGUNDOS (ou a chegada) | a linha no log: de onde, até onde, a distância e o tempo | na pista de pedra do ensaio, no modo sobrevivência: `andar 5 frente`, `correr 3 frente`, `correr 10 ~-30 ~0` | o andar de 5 s anda 17 a 26 blocos (o jogo: 4,3 blocos/s); o correr anda ≥ 1,2 vez mais por segundo que o andar; o para-um-ponto chega a ≤ 1 bloco, ou o log diz onde parou |
| E1-7 | `olhar SEGUNDOS YAW PITCH` (os ângulos do `/tp`: yaw 0 é o sul, -90 o leste; pitch de -90, o céu, a 90, o chão) e `olhar SEGUNDOS X Y Z` (para um ponto; `~` relativo aos pés): gira a câmera do ângulo de agora até o pedido em SEGUNDOS (0 é na hora; o giro por quadro, liso, pelo caminho mais curto) | a linha no log com o yaw e o pitch finais | `olhar 2 -90 0` (o giro), `olhar 1 ~20 ~1 ~0` (o ponto) | o yaw e o pitch finais a ≤ 0,5° do pedido |
| E1-8 | o `RoteiroTest` com os passos novos | — | `gradlew.bat :dev:test --tests RoteiroTest` | verde; cada passo novo lido, cada erro de sintaxe com a linha; os roteiros prontos (o `roteiros/*.txt`) seguem se lendo |

## 2. O jogador de teste (`/dd teste jogador`)

| id | o comando | o que faz a cada tique | a saída | o ensaio | o critério |
|---|---|---|---|---|---|
| E1-9 | `/dd teste jogador fugir [RAIO] [NOME]` | acha a entidade hostil mais perto (a interface `Enemy` do jogo: genérico, não conhece a criatura) até RAIO blocos (4 a 128; 32 sem dizer); corre para longe dela (a direção mais próxima do "para longe" que esteja livre: o chão até 3 blocos abaixo, sem líquido, a cabeça livre), pula o obstáculo de 1 bloco, e bate nela quando está ao alcance (3 blocos dos olhos à caixa dela, com a visão livre e o golpe carregado) | `saida/NOME/jogador.csv` (NOME `jogador_de_teste` sem dizer): uma linha por tique (`tique,modo,acao,x,y,z,vida,alvo,alvo_tipo,alvo_x,alvo_y,alvo_z,distancia,golpes`); `saida/NOME/jogador_resumo.txt` no `desligar` | no modo sobrevivência, uma espada de ferro na mão, um husk (o zumbi do deserto, que não queima ao sol: a entidade de teste) a 6 blocos; 30 s de `fugir` | ~600 linhas (±10%); a distância média > 6 e a final > a inicial; a ação `fugindo` em ≥ 50% dos tiques com alvo |
| E1-10 | `/dd teste jogador bater [RAIO] [NOME]` | vai até a hostil mais perto (correndo se está a mais de 4 blocos), pula o obstáculo de 1 bloco, e bate quando o golpe está carregado | o mesmo CSV (a coluna `modo`) | depois da fuga, 20 s de `bater` no mesmo husk | `golpes` ≥ 1; o husk morre (o CSV volta a `sem_alvo`) |
| E1-11 | `/dd teste jogador parado [RAIO] [NOME]` | não se mexe nem bate; só escreve o CSV (a linha de base da V5: o jogador parado) | o mesmo CSV | 5 s depois da luta | a posição não muda |
| E1-12 | `/dd teste jogador desligar` | solta o teclado do jogador e fecha o CSV com o resumo | o `jogador_resumo.txt` (os tiques, os golpes, a distância mínima, média e máxima, a vida mínima, as mortes) | no fim do ensaio | o resumo existe e bate com o CSV |

- **Onde roda:** no cliente (é a entrada do jogador, como as teclas: o movimento, a corrida, o pulo e o golpe passam pelas regras do jogo e
  pelo servidor como os de uma pessoa); o comando nasce no servidor do jogo de um jogador e só existe no cliente (registrado no
  `GanchosDaE1`, chamado por uma linha do `DevilsDenDevClient`: o servidor dedicado não tem jogador para mover; é um comando do servidor, não
  do cliente, então nenhum `/dd` fica no cliente). O roteiro manda pelo `comando dd teste jogador fugir`.
- **A morte:** se o jogador morrer, o jogador de teste conta a morte no resumo e renasce sozinho depois de 2 s (a noite medida segue).
- **O movimento do roteiro tem a vez:** enquanto um `andar`, `correr` ou `olhar` roda, o jogador de teste só escreve o CSV.

## 3. O que NÃO entra no pacote 1 (o pacote 2, outro subagente, depois deste no main)

O `gravar SEGUNDOS NOME` e a folha; o WAV do OpenAL; o `lab/analisa_som.py`; a estação em lote e os olhos; o kit de escuta. O FPS de base
(E1-2) roda na janela da máquina sozinha que o integrador reserva, com este mesmo subagente.
