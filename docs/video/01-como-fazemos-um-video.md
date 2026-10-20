---
title: Como fazemos um vídeo — a receita do Reel 01, para repetir
atualizado: 18/10/2026
cobre: o processo inteiro de um vídeo do Devils Den, do pedido à entrega (o documento da peça, a música, a voz, os locais no jogo, o mundo e as cenas no Blender, o render, a pós, a conferência e a entrega), com as ferramentas do lab/video, os tempos medidos e o que o Reel 01 ensinou
---

# Como fazemos um vídeo

Comece aqui quando a pergunta for "como faço o próximo vídeo?" ou "por onde começo?". A receita saiu do Reel 01 (17 e
18/10/2026), que o dono aprovou: "simplesmente incrível" ([[reel-01-bem-aceito]]). **O que ele elogiou não muda sem ele pedir:**
os cortes na batida, os efeitos (o VHS, a falha de fita nos cortes, o clarão, o vidro estourando) e a logo.

## A receita em 9 passos

| passo | o que se faz | ferramenta | medido no Reel 01 |
|---|---|---|---|
| 1. o documento da peça | o pedido, a análise, o plano e o levantamento, ANTES de executar; a estimativa de tokens e de tempo; as perguntas ao dono | `docs/video/<peça>.md` (o molde: [[reel-01-devils-den]]) | ~0,2 M tokens |
| 2. a música | medir a batida e desenhar a linha do tempo na grade: cada corte cai num quadro de batida | a análise em Python (não ficou no `lab/`: guardar no próximo) | minutos |
| 3. a voz | o prompt do ElevenLabs; o dono gera e manda; a voz aprovada ANTES do render | [[narracao-pelo-elevenlabs]] | depende do dono |
| 4. os locais no jogo | a instância do vídeo, num mundo novo; o mapa visto de cima acha os lugares; as fotos guardam a posição de cada câmera | `lab/video/rodar_jogo_do_video.ps1` | 20 min a 1,5 h por rodada |
| 5. o mundo no Blender | o importador escreve a malha de cada área, bloco a bloco; o Blender a carrega com os materiais | `lab/video/mundo.py`, `lab/video/blender_mundo.py` | minutos por área |
| 6. as cenas | uma cena por locação: a luz, o céu, a poeira em caixa, a câmera em primeira pessoa; o .blend salvo | `lab/video/blender_cena.py`, `lab/video/blender_camera.py`; o molde `lab/video/reel01_corpo.py` | a maior parte dos tokens |
| 7. o render | UM quadro final de cada cena antes de prometer a hora; a fila em segundo plano, retomável; o vigia monta o vídeo no fim | `lab/video/teste_rapido.py`, `lab/video/fila_render.py`, `lab/video/depois_da_fila.py` | ~12 h para 819 quadros |
| 8. a pós | o VHS, os cortes com a falha, os clarões, a legenda, o encerramento, o @; o som; o mp4 | `lab/video/pos.py`, `lab/video/titulos.py`, `lab/video/som.py` | 18 min; o mp4, ~2 min |
| 9. a conferência e a entrega | a prancha dos quadros (também com o contraste puxado), a prévia de celular com o som, os dois mp4 na pasta da entrega | `python lab/video/pos.py codificar` | minutos |

## 1. O documento da peça e o custo

Todo pedido de vídeo começa por um documento em `docs/video/` com 1. o pedido, 2. a análise, 3. o plano e 4. o levantamento do
material; faltando recurso, pergunta-se ao dono antes; se a máquina não der conta, decide-se junto ([[pedido-dos-videos]]). Junto vai
a estimativa de tokens e de horas, pela tabela medida ([[estimar-custo-antes]]), com as versões mais baratas. As perguntas que o
Reel 01 precisou: a versão (o custo), a duração, a voz, a fonte do título e de onde saem as cenas. Depois vêm 5. as decisões do dono
e 6. o registro; uma revisão pedida depois de assistir ganha uma seção nova, com as mesmas quatro partes.

## 2. A música manda no corte

- **Medir antes de desenhar.** No Reel 01: a batida entra em 11,425 s, a 84,6 BPM (uma batida a cada 0,70948 s, medida em 66
  ataques com desvio de 4,6 ms). A 24 quadros/s, cada batida tem 17,03 quadros; o quadro da batida k é 24 × (11,425 + k × 0,70948),
  arredondado. O mapa da música (a energia e os ataques) fica no material bruto da peça.
- **Os cortes caem nos compassos** (4 batidas) e, nos trechos rápidos, em cada batida (os quatro biomas do Reel 01). Foi o que o
  dono mais elogiou.
- **Cada plano é renderizado com os números de quadro do vídeo final** (o plano que cobre 274 a 341 grava os quadros 274 a 341):
  a montagem só procura o quadro na pasta certa.
- **Música com direito autoral sai em duas versões**, com e sem a música (o Instagram pode calar a faixa de fora da biblioteca dele).

## 3. A voz

A narração vem do **ElevenLabs**, gerada pelo dono com o prompt que o agente escreve ([[narracao-pelo-elevenlabs]]): as tags de
emoção em inglês entre colchetes, o texto em português, a fala inteira duas vezes com emoções diferentes (duas tomadas por geração).
Antes de mandar o prompt, medir a janela de cada fala na linha do tempo (no Reel 01: a fala 1 até o clarão de 5,50 s; a fala 2 até
o estrondo de 10,42 s). **A voz é aprovada antes do render**: no Reel 01 ela só foi ouvida depois de ~12 h de render, e foi a maior
queixa.

Quando o áudio chega, o agente não ouve: escolhe pela medida. O mapa de cada gravação (`python lab/video/som.py falas ARQUIVO`)
mostra os trechos com som, o nível e a fração com tom de voz: a fala fica acima de 0,4, o sussurro e o suspiro perto de 0, e uma
tag lida em voz alta aparece como um trecho a mais onde devia haver pausa. Os cortes vão na lista FALAS do `lab/video/som.py`. A voz
entra **limpa**: só o corte, um ganho e o fader. O sussurro vem 8 a 13 dB abaixo da fala e some embaixo da música: ele sobe uns 6 a
9 dB, e a música abaixa mais embaixo dele. Antes de entregar, medir a voz contra o fundo em cada frase: no Reel 01, +6 a +10 dB.

## 4. Os locais no jogo

- **A instância do vídeo**, nunca a do desenvolvimento: a pasta `C:\Users\pedro\.devilsden-build-video`, o código de um commit
  estável que a sessão do modpack indica (o f3cf1083 para os próximos), o sinal de jogo aberto nas vagas e a janela com o título
  marcado. As regras estão em [[00-videos]] e em [[instancia-do-jogo-separada]].
- **Num mundo novo**: o save reaberto guarda o que o código antigo gerou ([[../aprendizados/foto-de-mudanca-so-em-mundo-novo]]).
- **O mapa antes das fotos.** O importador escreve o mapa visto de cima de cada área (`NOME_mapa.png`): os lugares se acham nele, e a
  rodada no jogo só confirma e tira as fotos. No Reel 01 foram duas rodadas; com o mapa, uma basta.

## 5. O mundo no Blender

O importador lê a área do mundo salvo e monta cada bloco como o jogo monta (os modelos, as variantes, as texturas, as faces
escondidas cortadas) e cada veículo pela ficha gravada no mundo (`python lab/video/mundo.py MUNDO X0 Z0 X1 Z1`); o Blender carrega a
malha com os materiais de atlas, o vidro e o metal (`lab/video/blender_mundo.py`). É o "nada inventado" do dono: a prova lado a lado
(o jogo e o Blender, o mesmo lugar) está no material bruto do Reel 01. O que o Blender 5.2 ensinou, nesta máquina:
- a neblina vai numa caixa, nunca no "mundo" ([[../aprendizados/a-neblina-do-blender-vai-numa-caixa]]);
- o vidro é transparência com reflexo, não transmissão ([[../aprendizados/o-vidro-do-eevee-e-transparencia]]);
- o volume longe (a nuvem, a explosão) se faz em miniatura e entra como placa; o Cycles derruba o Blender na Radeon 680M
  ([[../aprendizados/o-volume-longe-se-faz-em-miniatura]]);
- por código, o nó se acha pelo tipo e a cena se reavalia antes de medir ([[../aprendizados/o-blender-por-codigo-confia-no-tipo]]).

## 6. As cenas

Uma cena por locação, com a luz dela (o amanhecer, a cidade, os biomas, o pôr do sol), o céu de poeira, a poeira em caixa e uma
câmera por plano; os marcadores da linha do tempo trocam a câmera no corte. A câmera em primeira pessoa anda pelo chão do mundo, com
o passo, o balanço e a mão que treme, na altura do olho do jogo (1,62), com o desfoque de movimento; o personagem não aparece. O
molde é o `lab/video/reel01_corpo.py` (as locações e as luzes) e o `lab/video/reel01_intro.py` (uma cena de fora do jogo).
**Salve o .blend antes de qualquer render**: no Reel 01, o Blender caiu e as cenas não salvas se perderam.

## 7. O render

- **O tempo se mede no quadro final**: UM quadro de cada cena no tamanho e nas amostras finais (1080 x 1920, 48 amostras), o pior
  primeiro. Os testes em 25 a 35 % e 16 amostras enganam ~24 vezes. Medido no Reel 01 (EEVEE, por quadro): a rodovia ~13 s, a
  cidade 25 a 40 s, os biomas ~10 s, a introdução ~104 s (os volumes e os 192 cacos de vidro: 7 h 53 min).
- **A fila em segundo plano** (`blender -b`, sem a janela do Blender): o "não sobrescrever" e o "reservar o quadro" fazem a fila
  continuar de onde parou; ela roda desacoplada (Start-Process), e o vigia monta o vídeo sozinho quando ela acaba.

## 8. A pós

Tudo em Python e ffmpeg, sem programa de edição (`lab/video/pos.py`):
- **o VHS**: a imagem amaciada como a fita, a cor deslocada, as linhas, o ruído, a faixa da troca de cabeça e, em cada corte, a
  falha de tracking por 2 quadros;
- **os momentos da introdução**: o clarão, o branco da onda e a fita que falha até o corte;
- **a legenda** "Tudo gerado pelo próprio jogo" no primeiro plano do jogo, fora das bordas que o Instagram cobre;
- **o encerramento**: a foto real do jogo desfocada e escurecida, o símbolo radioativo com a caveira (os olhos acendem na batida), o
  título em pixel nosso com o sangue escorrendo (`lab/video/titulos.py`) e a linha da CurseForge. Todo brilho em 2D ganha margem
  antes do desfoque ([[../aprendizados/o-brilho-precisa-de-margem]]);
- **o @ do dono por cima de tudo, depois do VHS**, legível em todo quadro;
- **o som** (`lab/video/som.py`): a música cortada na duração, abaixando embaixo da voz e sumindo no fim; os efeitos gerados por
  código (o vento, o estrondo, a onda, o vidro, o chiado, o baque do título); o pico em −1 dBFS; com e sem a música;
- **o mp4**: CRF 21 com teto de 16 Mbps (o chiado do VHS não comprime: o CRF 17 deu 385 MB; assim, 74 MB).

Para refazer um trecho sem renderizar de novo: `python lab/video/pos.py reel-01 819 955` refaz só os quadros prontos daquele
trecho, e `python lab/video/pos.py codificar` gera os dois mp4 dos quadros prontos e do som atual.

## 9. A conferência e a entrega

- **A prancha dos quadros-chave** (24 quadros: a introdução, um por plano, o encerramento) e **a mesma prancha com o contraste
  puxado 3 vezes**: a mancha fraca que a prancha normal esconde aparece (o quadrado do brilho do Reel 01 só apareceu assim).
- **A prévia de celular** (540 x 960, com o som) vai para o dono: o celular mostra o que a prancha não mostra, e o agente não ouve
  o som.
- **A entrega** em `docs/video/reels/<peça>/`: o mp4 com e sem a música, a prancha e o LEIA.md. Os mp4 ficam fora do Git. A versão
  anterior, antes de ser substituída, vai para `C:\Users\pedro\.devilsden-build-video\video\<peça>\entregas\`.
- **Antes de dar por terminado**: `python lab/t_docs.py`, e o `python lab/backup_memoria.py` se a memória mudou.

## O atalho: um vídeo a partir de uma gravação do jogo (19/10/2026)

Quando o dono grava a tela andando pelo jogo, não há Blender nem render ([[demo-alpha-1-0]], `lab/video/demo.py`):
1. **O mapa da gravação**: um quadro a cada 4 s em folhas com o tempo (uma gravação de 8 min dá 4 folhas). Nele se acham os temas e o
   que evitar: o chat dos comandos, as dicas de item, os anéis de carregamento, alguém andando no fundo.
2. **Os cortes** numa lista (o segundo e a duração), conferidos numa folha com o começo, o meio e o fim de cada trecho, já no recorte
   vertical do meio da tela (sem a barra da janela, a hotbar e a barra de tarefas).
3. **Um quadro de teste com todos os efeitos** antes de rodar: no primeiro, o foco da lanterna cobria a tela inteira e não parecia
   noite.
4. **O render desacoplado** (Start-Process), os três vídeos em paralelo, direto para o mp4: se a cota de tokens acabar, eles saem
   sozinhos.

## O que o Reel 01 ensinou (para o próximo sair mais rápido)

| o que aconteceu | o que fazer |
|---|---|
| a voz robótica só apareceu depois de ~12 h de render | a voz aprovada pelo dono no começo, com a prévia de celular |
| o render estimado em 2 a 4 h levou ~12 h | UM quadro final de cada cena antes de prometer a hora |
| o quadrado do brilho passou na prancha e o dono viu no celular | a prancha também com o contraste puxado; a margem antes do desfoque |
| o Cycles derrubou o Blender e as cenas não salvas se perderam | salvar o .blend antes; nada de Cycles na 680M |
| duas rodadas no jogo para achar os locais | o mapa visto de cima do importador antes da rodada |
| o primeiro mp4 com 385 MB | CRF 21 e teto de 16 Mbps desde o começo |
| a análise da música não ficou no `lab/` | guardar o script da análise no próximo vídeo |

## As regras de todo vídeo

Estão na porta: [[00-videos]] (o que aparece do jogo sai do jogo, o @ fixo, a arte nossa, a lore manda no tom, os textos fora das
bordas do Instagram).

Vizinhos: [[00-videos]] · [[reel-01-devils-den]] · [[../arquitetura/01-ambiente]]   Origem: [[pedido-dos-videos]] · [[reel-01-bem-aceito]]
