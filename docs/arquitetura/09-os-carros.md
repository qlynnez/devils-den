---
title: Os carros abandonados — o mod Carros (onde ficam, os blocos que ocupam, o desenho)
atualizado: 06/10/2026
cobre: mods/carros (DevilsDenCarros, BlocosCarros, TipoDeCarro, Carro, Frota, Vagas, Pegada, Estacionar, o pacote bloco (BlocoCarro, ParteDoCarro, CarroBlockEntity) e o client (DevilsDenCarrosClient, ModelosDosCarros, ModeloDoCarro, CarroRenderer)), os modelos e as texturas em lab/gera_carros.py, o gancho Estrada.DEPOIS das Ruínas e os comandos carros e ir_carro do devilsden_dev
---

# Os carros abandonados (mod Carros)

## O que é

O mod `devilsden_carros` é o M4 do capítulo 1, os carros abandonados. O pedido do dono, de
03/10/2026 ([[../design/01-capitulo-1-ambientacao]], "4. Carros abandonados"): carros enferrujados e
abandonados no meio da estrada; o botão direito abre o porta-malas ou as portas, com animação, para
procurar o loot; minerar o carro solta ferro, sucata de metal e outros itens. Por enquanto, decoração;
veículos que andam, no futuro. O plano em três passos é proposta do agente
([[../design/02-roteiro-capitulo-1]], "M4"). Hoje o mod tem o **M4a, os carros no mundo**:
- **quatro tipos** (hatch, sedã, picape e van), com modelos no formato do Blockbench (o `.bbmodel`,
  que o dono pode abrir e mexer) e as portas, o porta-malas e as rodas já separados;
- **onde ficam:** nas rodovias (sozinhos, na faixa ou meio no acostamento, e em engarrafamentos de 3 a
  8), nas ruas das vilas e das metrópoles (junto ao meio-fio), nas avenidas, nas vagas dos
  estacionamentos e junto das bombas dos postos;
- **nada com cara de padrão** ([[nada-com-cara-de-padrao]]): a cor desbotada, a ferrugem (sempre, de
  pouca a muita), os vidros (inteiros, trincados ou sem), as rodas (com pneu, só o aro ou sem roda),
  uma porta ou o porta-malas aberto, uma porta faltando, o batido torto na pista e o capotado;
- **o carro ocupa os blocos dele:** dá para subir em cima, não dá para atravessar; quebrar um pedaço
  quebra o carro todo (por enquanto não solta nada: a sucata é o M4c).

Depende do núcleo, da Terra e das Ruínas: os carros sabem onde ficam as estradas e os lotes pelas
Ruínas, como as Ruínas sabem dos biomas pela Terra.

## Como funciona

### Onde ficam os carros da estrada (Frota)
Cada trecho (rodovia, rua ou avenida) sorteia os carros dele uma vez, pela semente do trecho, e
guarda. Os números são proposta do agente:
- **rodovia:** um carro a cada ~150 blocos, na faixa da direita do sentido dele (anda-se pela
  direita) ou, em 25%, meio no acostamento; em 10% dos lugares, um **engarrafamento** de 3 a 8 carros
  em fila, na mesma faixa;
- **rua:** um a cada ~75, estacionado junto ao meio-fio (15% no meio da rua);
- **avenida:** um a cada ~60, numa das duas faixas de cada lado do canteiro;
- **10% batidos** (tortos, em qualquer lugar da pista) e alguns **capotados** (3% na rodovia, 1,5% na
  rua, 15% dos batidos);
- nunca nos trechos destruídos (Desgaste), nas pontas (os cruzamentos), na praça do centro (a rua que
  chega no meio da vila ou da metrópole para antes dela) nem onde a estrada sobe mais de 0,75 bloco ao
  longo do carro. Da rodovia que termina numa metrópole, só no pedaço de pé (Rodovias.faixaConstruida).

O chão do carro é o topo do asfalto, pela mesma regra da Estrada: o greide com fração de meio bloco
ou mais vira laje, e o carro fica 0,5 mais alto. Na subida, o carro inclina com a estrada.

### O estado de cada carro (Frota.sorteio)
Sorteado antes do lugar (se o carro não couber, a sequência dos outros não muda):

| o quê | como |
|---|---|
| a cor | uma de 10, desbotadas: branco, prata, preto, vermelho, azul, verde, bege, amarelo, laranja, cinza-azulado |
| a ferrugem | sempre: pouca 35%, média 40%, muita 25% (o pedido é de carros enferrujados) |
| os vidros | inteiros 35%, trincados 40%, sem 25% |
| as rodas | com pneu 70%, só o aro 15% (o carro desce 1,5 pixel), sem roda 15% (a lataria no chão, 3 pixels) |
| as portas | 4% a da esquerda aberta, 4% a da direita, 4% o porta-malas; 4% sem a da esquerda, 4% sem a da direita |
| o giro | ±5 graus; o batido, qualquer |

### Os carros dos lotes (Vagas)
- **Nas vagas** (as faixas pintadas, Peca.VAGA, de 3 em 3): o estacionamento da metrópole e o da
  frente do mercado e do shopping. Cada lote tem a sua lotação, de 10% a 45% das vagas, pela semente
  do prédio (um quase vazio, outro cheio). O carro fica no meio da vaga, ao comprido dela, de frente
  para um lado ou para o outro.
- **Nos postos:** 35% das bombas têm um carro do lado, na pista entre as ilhas.
- O carro só fica onde não há nada de pé no caminho (o poste, a pilha de pneus, a guarita, a ilha), sobre
  o chão inteiro do lote (a explosão abre buraco) e sem passar da cerca. 1% de capotados.
- As vagas saem do desenho do prédio (o Volume, já virado para a rua): a faixa corre para o rumo dela,
  e uma célula apagada no meio não a corta.

### Os blocos que o carro ocupa (Pegada, BlocoCarro, ParteDoCarro)
- O carro é um retângulo de comprimento por largura, virado para o rumo. Cada coluna que ele cobre
  (pelo menos 3 de 16 pontos) vira uma célula, com a altura do carro ali: o **perfil** do tipo (o capô,
  a cabine, o porta-malas; TipoDeCarro). Da primeira camada acima do chão até o teto, uma célula por
  bloco, com a altura em oitavos (`altura` 1 a 8 no estado do bloco).
- **O bloco do meio** (BlocoCarro, `devilsden_carros:carro`) guarda a ficha (CarroBlockEntity: o
  tipo, onde fica o meio do carro, o rumo, a inclinação e o estado) e é por ele que o cliente desenha
  o carro inteiro. **Os pedaços** (ParteDoCarro, `devilsden_carros:parte_do_carro`) são invisíveis, só
  a colisão.
- Quebrar qualquer pedaço quebra o carro todo, sem soltar nada. Duro como metal, pede picareta.
- O capotado tem a altura quase toda (as rodas para cima); o sem pneus e o sem rodas ficam mais baixos.

### Como entram no mundo (Estacionar, Estrada.DEPOIS)
As Ruínas chamam, no fim da construção de cada chunk (depois das estradas e dos prédios), os ganchos
de `Estrada.DEPOIS`; o Carros põe o dele (Estacionar) ao carregar. Cada chunk põe só as células dele:
o bloco do meio (com a ficha) e os pedaços. Assim o carro sai inteiro, gere-se primeiro o chunk que
for. Um pedaço só entra onde há ar, planta ou entulho (não derruba poste nem muro); o do meio entra
sempre. **Só nasce carro em chunk novo:** o mundo gerado antes do mod não ganha carros.

### O desenho (CarroRenderer, ModeloDoCarro, ModelosDosCarros)
- O jogo lê os `.bbmodel` em `assets/devilsden_carros/models/carro/` toda vez que carrega os recursos
  (F3+T relê): cada grupo do Blockbench vira uma parte (o pivô é o "origin" do grupo), cada cubo uma
  caixa com a caixa de UV de entidade (`uv_offset`), como os mobs do jogo (X e Y trocados de sinal, e o
  desenho desvira com a escala (-1, -1, 1)). O log diz "4 modelos de carro lidos".
- Três passadas com a mesma geometria: a **pintura** (cinza, tingida com a cor do carro), os
  **detalhes** do vidro do carro (vidro, pneu, aro, farol, grade, interior) e a **ferrugem** do grau
  dele, por cima.
- O carro gira para o rumo, inclina com a estrada, desce sem os pneus ou sem as rodas e vira se
  capotou. A porta aberta gira na dobradiça para fora; o porta-malas, o quanto o tipo pede
  (TipoDeCarro.abertura: a tampa do hatch e a porta da van sobem, a do sedã levanta, a da caçamba da
  picape desce). A porta que falta some.
- É desenhado mesmo com o bloco do meio fora da tela (o carro passa dos limites do bloco) e até 128
  blocos.

### Os modelos e as texturas (lab/gera_carros.py)
- `python lab/gera_carros.py` escreve os quatro `.bbmodel` e as texturas, por código, com arte nossa
  ([[arte-texturas-e-modelos]]). As convenções (a frente em -Z, a caixa de UV, os grupos) estão no
  começo do script; o jogo depende delas.
- Os grupos: `carro` (a raiz), `porta_esquerda`, `porta_direita`, `porta_malas` (o pivô é a
  dobradiça), `rodas` e `aros` (a roda sem o pneu, escondida no Blockbench, dentro do pneu).
- Os **arcos das rodas**: cada painel do lado (o para-lama, a porta, a traseira) que passa por cima
  de uma roda é cortado em volta dela, até 1 pixel acima do pneu; dentro do arco fica a caixa de roda
  escura. Assim a roda aparece, e o carro sem ela mostra o buraco.
- As texturas, por tipo (256 de largura; a van pede 512 de altura): `<tipo>_pintura.png`,
  `<tipo>_detalhes_<inteiro|trincado|sem>.png` e `<tipo>_ferrugem_<1|2|3>.png`. A ferrugem começa
  embaixo das laterais e nas bordas da lataria, escorre com a chuva e, no grau 3, come quase tudo; a
  pintura desbota em manchas e suja embaixo.
- O dono pode abrir o `.bbmodel` no Blockbench. **Se mexer nas medidas**, o TipoDeCarro tem de mudar
  junto (o comprimento, a largura e o perfil): o CarrosTest confere.

## Medido

### Na conta (CarrosTest, 06/10/2026)
- **Rodovias:** em 135 km, 1.139 carros (8,4 por km), 394 em engarrafamentos e 51 capotados. Tipos:
  hatch 399, sedã 345, picape 243, van 152.
- **Ruas:** em 24 km, 326 carros, 252 junto ao meio-fio.
- **Lotes:** em 240 lotes com vagas, 2.268 vagas e 473 carros (21%); em 80 postos, 317 bombas e 112
  carros.
- Nenhum carro na praça do centro (80 ruas e avenidas que chegam nela).

### No jogo (rodada m4a-carros, em quatro passadas, mundos teste_m4a e teste_m4b, semente 20261003, 06/10/2026)
- Em volta da vila de (-1625, -5331), a até 1.500 blocos (a metrópole entra no raio): 351 carros (196
  nas ruas, 122 nas avenidas, 22 na rodovia, 8 nos estacionamentos e 3 nos postos). Em volta da 1ª
  vila do mundo, longe das cidades grandes, só 37 (25 na rodovia e 12 nas ruas).
- Em volta da metrópole de (-2720, -4573), a até 600 blocos: 434 carros. Por lugar: 250 nas ruas,
  171 nas avenidas, 3 na rodovia, 8 nos estacionamentos (5 no da metrópole, 2 no do mercado, 1 no do
  shopping) e 2 nos postos. Como estão: 16 capotados, 35 batidos, 70 só com os aros, 69 sem rodas, 39
  com uma porta ou o porta-malas aberto, 34 sem uma porta; a ferrugem pouca em 137, média em 173 e
  muita em 124.
- As fotos estão em `docs/design/fotos/m4a/`.

### O que as rodadas ensinaram
- **As portas abriam para dentro da cabine e sumiam:** no modelo, o X é invertido, e o sinal da
  rotação também. Agora a da esquerda gira para +Y e a da direita para -Y
  ([[../aprendizados/o-modelo-invertido-inverte-a-rotacao]]).
- **Um carro da avenida ficou na praça do centro da metrópole:** a ponta da rua que chega no centro
  ganhou a margem da praça.
- **A ferrugem em manchas iguais pela lataria toda parecia pele de onça:** passou a começar embaixo e
  nas bordas, com escorridos, e um pouco no teto e no capô (de cima, o carro tem de parecer
  enferrujado).
- **O vidro trincado parecia camuflagem:** muitos pontos de impacto e as linhas claras. Ficaram 1 ou 2
  por vidro, com as linhas finas e acinzentadas.
- **A câmera de foto bate em tudo:** o totem do posto, o entulho de um prédio, o poste e o meio-fio
  taparam fotos. O posto visto de cima não mostra nada (a cobertura esconde os carros). A vista
  "aberta" do `/dd ir_carro` vai para o lado da porta aberta.
- **A lateral cobria a roda inteira:** só os 3 pixels de baixo do pneu apareciam, e o aro nem isso
  (a face da roda e a da lateral ficavam no mesmo plano). Entraram os arcos das rodas.

## Onde quebra, e como se percebe

- **Nenhum carro:** o mundo já existia antes do mod (só nasce carro em chunk novo), ou o gancho
  Estrada.DEPOIS não foi registrado (o log diz "[devilsden_carros] carregado").
- **Carro invisível, mas com colisão:** o modelo não carregou. O log diz quantos modelos de carro
  foram lidos (são 4) e o erro do que não abriu.
- **Carro cortado na divisa de dois chunks:** algo na Pegada ou na Frota passou a depender da ordem em
  que os chunks nascem. Só a conta pode decidir.
- **Carro flutuando ou enterrado no asfalto:** o chão do carro deixou de seguir a regra do meio bloco
  da Estrada. Na pista coberta de areia ou de cascalho (o Desgaste), o carro fica no asfalto e a
  cobertura o enterra até a metade: é de propósito (a areia juntou em volta).
- **Porta que não aparece aberta:** o sinal da rotação da porta (CarroRenderer).
- **Carro dentro de um poste ou da ilha do posto:** o Vagas.cabe deixou passar; o CarrosTest confere
  320 lotes.
- **Textura trocada no carro (o vidro no capô):** o gera_carros.py mudou a caixa de UV e o jogo leu o
  `.bbmodel` antigo, ou o contrário. Rode o script de novo e reabra o jogo.

## O que conferir antes de mexer

- **Quantos carros e onde:** as constantes de Frota (o espaço por via, as chances, a margem da praça)
  e de Vagas (a lotação, a chance nos postos). Confira pelo `/dd carros` (a contagem) e pelas fotos
  (`/dd ir_carro`).
- **As medidas de um tipo:** o gera_carros.py e o TipoDeCarro andam juntos (o CarrosTest confere).
- **O que abre:** a dobradiça é o "origin" do grupo no gera_carros.py; o quanto abre, o
  TipoDeCarro.abertura e as portas no CarroRenderer.
- **O M4b (abrir e procurar o loot) e o M4c (a sucata)** entram no bloco do meio (o clique e o
  quebrar) e na ficha (o que já foi aberto).

Vizinhos: [[00-mapa]] · [[08-cidades-e-estradas]] · [[05-ferramentas-de-teste]] · [[04-os-mods-do-pack]]   Origem: [[ambientacao-e-a-base]] · [[arte-texturas-e-modelos]] · [[nada-com-cara-de-padrao]]
