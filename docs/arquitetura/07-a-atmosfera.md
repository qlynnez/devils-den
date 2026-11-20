---
title: A atmosfera — o mod Atmosfera (neblina da manhã, cinzas, sons, chuva ácida e os eventos do clima)
atualizado: 20/11/2026
cobre: mods/atmosfera (DevilsDenAtmosfera, TagsAtmosfera, BiomasAtmosfera, SonsAtmosfera, ParticulasAtmosfera, ComandoClima, NeblinaDaManha, os pacotes evento, chuva, rede e client, os mixins ChuvaNoChao, Neblina, Tremor e CeuNublado), lab/gera_sons.py (com lab/vento/: o vento que não se repete da Alpha, os OGG de sounds/vento/ e o manifesto) e a parte da Atmosfera em lab/gera_texturas.py
---

# A atmosfera (mod Atmosfera)

## O que é

O mod `devilsden_atmosfera` é o clima do Devils Den, o M2 pedido pelo dono em 03/10/2026
([[../design/01-capitulo-1-ambientacao]], "O M2 em detalhe"):
- a **neblina densa da manhã**, com a cor de cada bioma, que dissipa até o meio-dia;
- **cinzas no ar** e o **vento** de fundo;
- a **chuva ácida**, só na Floresta Morta e no Leito Seco;
- os **eventos**: tempestade de areia, tempestade de poeira, raios secos, terremoto e a grande
  erupção do vulcão.

Depende do núcleo e da Terra (os biomas e os vulcões). Fala com a Terra **pelas tags de bioma**:
se a Terra sair do pack, a Atmosfera fica sem onde agir, mas nada quebra.

![O M2 pelas fotos](../design/fotos/m2/prancha-m2.png)

## Como funciona

### As tags (data/devilsden_atmosfera/tags/worldgen/biome/)

| tag | biomas | para quê |
|---|---|---|
| chuva_acida | Floresta Morta, Leito Seco | onde chove, e a chuva fere |
| tempestade_de_areia | Deserto Queimado | onde vale a tempestade de areia |
| tempestade_de_poeira | Ermo de Pedra | onde vale a tempestade de poeira |
| grande_erupcao | Terras Vulcânicas | onde caem as cinzas e treme na grande erupção |
| neblina_da_manha | os cinco | onde há neblina de manhã |
| vento | os quatro não vulcânicos | o som de fundo (o vulcânico mantém o dele) |
| cinzas_no_ar | os quatro não vulcânicos | cinzas leves no ar (o vulcânico tem as dele, mais densas) |

As entradas são `"required": false`: sem a Terra, as tags ficam vazias.

### O que muda nos biomas (BiomasAtmosfera)
A Fabric Biome Modification muda os biomas da Terra sem mexer nos arquivos dela:
- liga a chuva na tag chuva_acida;
- põe o vento (`devilsden_atmosfera:ambiente.vento`) como som de fundo;
- põe cinzas brancas leves no ar (0,006).

### A neblina da manhã (NeblinaDaManha, Ceu, NeblinaMixin)
- **Pela hora do dia:** forma-se das 3h30 às 5h, fica cheia das 5h às 7h e dissipa até o meio-dia.
  À tarde e à noite, nada. A conta é pura e testada (NeblinaDaManhaTest).
- **Cheia, vê-se até 40 blocos**, na cor de neblina do bioma, um pouco clareada.
- O NeblinaMixin encurta a distância da neblina do jogo e puxa a cor depois que o jogo as
  calculou. Debaixo d'água, na lava, na neve em pó e com cegueira, o jogo decide sozinho.

### A chuva ácida (ChuvaAcida, ChuvaNoChaoMixin)
- **Dano:** a cada 2 s, quem está na chuva (jogador ou mob que não é inimigo) leva 1 de dano
  (meio coração), com o dano próprio "chuva ácida". Debaixo de teto, nada.
- **No chão:** quando chove, o jogo sorteia uma coluna por chunk a cada ~16 ticks e chama
  `handlePrecipitation` no bloco mais alto (é assim que a chuva enche caldeirões). O
  ChuvaNoChaoMixin usa essa mesma gota:
  - a plantação em cima morre, sem drop e com um chiado;
  - a água comum parada vira água contaminada.
- **A textura da chuva é nossa**: riscos verde-amarelados (`assets/minecraft/textures/environment/rain.png`
  no mod, gerada por lab/gera_texturas.py).

### Os eventos (TipoDeEvento, Agenda, Eventos, EstadoDoClima)
- **A Agenda** (pura, testada por AgendaTest) guarda, por evento, até quando ele dura e quando
  pode voltar. É salva com o mundo (`devilsden_clima.dat`).
- **A cada segundo**, o servidor encerra o que acabou e começa o que pode. Cada evento sorteia a
  duração e o intervalo nas faixas abaixo. Na primeira vez num mundo, sorteia quando cada um
  começa.
- **Cada mudança vai para os jogadores** (PacoteDoClima). O cliente desenha o resto.

| evento | onde | dura | volta a cada | no servidor | no cliente (Ceu) |
|---|---|---|---|---|---|
| tempestade de areia | deserto | 2 a 4 min | 20 a 40 min | ao ar livre, anda 40% mais devagar | ao ar livre: vê-se até 9 blocos, cor de areia, grãos voando, rajadas |
| tempestade de poeira | ermo | 2 a 4 min | 20 a 40 min | nada (só visão: proposta) | ao ar livre: vê-se até 18 blocos, cor cinza, poeira voando, rajadas |
| raios secos | qualquer bioma | 1 a 2 min | 25 a 50 min | um raio a cada ~4 s perto de cada jogador (6 a 80 blocos), sem chuva | o raio do jogo |
| terremoto | qualquer bioma | 15 a 30 s | 40 a 80 min | blocos inteiros sem apoio embaixo caem perto do jogador; poeira sobe do chão | a câmera treme; ronco |
| grande erupção | região vulcânica | 60 a 90 s | 60 a 120 min, só com alguém a até 700 blocos de um vulcão | a caldeira explode a cada 2 s; a cada 5 s abre uma cratera de lava a 10–36 blocos de quem está na região | ao ar livre: vê-se até 2,5 blocos, cinzas caindo; a câmera treme |

- ⚑ **Os tempos e as forças são proposta do agente**, para o dono ajustar.
- **"Debaixo de teto"** é não ver o céu: a luz do céu na cabeça não chega ao máximo
  (`Level.canSeeSky`). Paredes de vidro com teto de pedra contam como dentro.

### Debaixo de teto: limpo dentro, tempestade fora (ajuste do dono, 04/10/2026)
- **O pedido:** "só dentro dos blocos onde ele está que ele deve ter visão clara. Fora, deve
  continuar nublado". Antes, debaixo de teto, a neblina sumia toda, e pelo vidro se via o lado de
  fora limpo.
- **Como:** a neblina do jogo é medida pela distância até a câmera. Debaixo de teto, o Ceu
  procura, em 16 direções na altura dos olhos, a menor distância até um ponto que vê o céu (a
  janela, a porta, o lado de fora do vidro). A neblina começa ali e fecha logo depois. Dentro fica
  limpo; pela janela, a tempestade continua.
- **Onde vale:** a tempestade, as cinzas e a neblina da manhã. Sem céu aberto até 24 blocos (uma
  caverna, um porão), o clima não chega.
- **Partículas:** só nascem onde se vê o céu. De dentro, a areia aparece do lado de fora do vidro.
- **Sons:** as rajadas soam abafadas (40%).
- **Medido no jogo:** de dentro da caixa de vidro com teto de pedra, o interior ficou limpo e a
  areia fechou a vista logo depois do vidro. Do lado de fora, a tempestade continuou.

### O céu fechado dos raios secos (ajuste do dono, 04/10/2026)
- **O pedido:** "o céu fica um pouco mais escuro, o céu fecha e fica um pouco mais nublado".
- **Como (CeuNubladoMixin):** o jogo só escurece o céu com chuva. Enquanto duram os raios secos,
  sem chuva:
  - o céu puxa para um cinza escuro (75%);
  - as nuvens escurecem (55%);
  - a luz do dia cai até 25%.
  O efeito entra e sai em ~5 s.
- **Medido no jogo:** fotos antes, durante e depois no ermo, ao meio-dia (`m2-ajustes.txt`).

### O comando /clima (operador)
- `/clima evento <tipo> [segundos]`: começa agora. A erupção vai para o vulcão mais perto.
- `/clima parar <tipo>`: encerra agora.
- `/clima estado`: o que está acontecendo e quando cada evento volta.
- `/clima raio`: um raio seco 15 blocos à frente.

### Os sons e as partículas (lab/gera_sons.py, ParticulaAoVento)
- **Os sons são nossos**, gerados por código (ruído filtrado). O ffmpeg converte para OGG:
  - `vento.ogg`, 12 s, o fundo, que emenda sem pulo;
  - `rajada_1..3.ogg`, as rajadas;
  - `tremor_1..2.ogg`, o ronco. Tem corpo entre 90 e 260 Hz para soar em caixa de notebook.
- **O vento que não se repete** (a S2 da Alpha jogável, o pacote 1, 20/11/2026): o `python lab/gera_sons.py vento` (a
  síntese em `lab/vento/sintese.py`) escreve em `sounds/vento/` as 4 camadas que o motor do cliente (o pacote 2 da S2) vai tocar
  e misturar: a cama (24 segmentos estéreo de 20 a 40 s, `ambient.vento.cama.NN`), as gêmeas de dentro, abafadas
  (`ambient.vento.dentro.NN`), o assobio (os laços de 31, 37 e 43 s, `ambient.vento.assobio.P`) e as rajadas (36, com posição:
  `vento.rajada.NN` e a família `vento.rajada`), mais o `sounds/vento/manifesto.json` (as durações, os alvos de loudness e as
  regras do motor). **Até o pacote 2, nada toca esses sons:** o fundo segue o `vento.ogg` no laço do bioma, e os 6 sons de hoje
  saem do gerador iguais byte a byte. O como e as provas estão no doc do som,
  `docs/design/estudos/alpha-jogavel/docs-novos/23-o-som.md` (até a Q8).
- **As partículas:** areia (grão pequeno e rápido), poeira (maior e lenta) e cinza (floco escuro
  que cai). Uma classe só, ParticulaAoVento, com texturas nossas de 8×8.
- **O tremor da câmera** (TremorMixin) gira e desloca a câmera com ondas rápidas antes do
  balanço de dano do jogo. Vale com ou sem a opção "balanço da visão".

### Medido em 03/10/2026 (rodadas m2-atmosfera e m2-chuva, mundo teste_m2, semente 20261003)

| pedido | medida |
|---|---|
| o Nether desligado | portal de obsidiana com fogo dentro: 0 blocos de portal |
| neblina só de manhã | densa às 5h30, dissipando às 8h30 e 10h30, só a névoa normal de distância às 14h; no deserto, na cor do bioma |
| a chuva fere | vida 19 → 14 em 10 s de chuva (1 a cada 2 s), no modo sobrevivência e sem regeneração natural |
| a chuva destrói a plantação | 141 → 47 trigos em 3,7 min (67%); 47 → 15 em mais 4 min (68%) |
| a chuva contamina a água | 15 blocos de água a céu aberto: 11 viraram água contaminada em 4 min (73%); água debaixo do terreno não muda |
| a areia deixa lento | velocidade 0,100 → 0,060 ao ar livre; debaixo de teto, 0,100 |
| a areia e a poeira tiram a visão | ao ar livre, vê-se poucos blocos; debaixo de teto, tudo limpo |
| raios secos | raio sem chuva, com fogo no chão |
| terremoto: blocos caem | 5 de 25 tijolos de uma laje solta caíram em 30 s |
| grande erupção | visão quase toda preta ao ar livre; 3 crateras novas de lava em 45 s (respiradouros 1 → 4, lava 282 → 830 num quadrado de 96 blocos) |
| sons e partículas | carregaram sem erro no log do jogo |

⚠ **Medir a chuva pede posições fixas e céu aberto:**
- no modo sobrevivência, o jogador desce até a terra arada, e uma contagem relativa aos pés olha a
  camada errada;
- uma piscina abaixo do terreno não recebe chuva.
O roteiro m2-chuva faz certo (`/dd contar_em`, área limpa antes, espera o chunk carregar).

## Onde quebra, e como se percebe

- **Não chove em lugar nenhum:** a tag chuva_acida não achou os biomas. A Terra saiu do pack, ou
  um id de bioma mudou.
- **Neblina em lugar errado ou que não some:** a hora do dia está congelada
  (`doDaylightCycle false`), e a neblina segue a hora, não o tempo que passa.
- **Evento que não aparece:** confira com `/clima estado`. A tempestade de areia só vale no
  deserto e ao ar livre; a erupção, só na região vulcânica.
- **A grande erupção nunca começa sozinha:** ela espera alguém a até 700 blocos de um vulcão.

## O que conferir antes de mexer

- **Tempos dos eventos:** TipoDeEvento (durações e intervalos). O AgendaTest confere as faixas.
- **Até onde se vê com cada efeito:** as constantes VISAO_* do Ceu.
- **Dano e ritmo da chuva:** ChuvaAcida (DANO, INTERVALO).
- **Novo bioma com chuva ou tempestade:** basta pô-lo na tag; nenhum código muda.
- **Os sons:** o `python -m pytest lab/vento -q -p no:cacheprovider` confere os 6 de hoje byte a byte, o vento novo contra o
  manifesto e o sounds.json, e a prova dos 10 min (a autocorrelação). Bioma novo na tag `vento`: ganha a linha dele na `PALETA` do
  `lab/vento/sintese.py` (o teste cobra).

Vizinhos: [[00-mapa]] · [[06-o-chao-do-mundo]] · [[05-ferramentas-de-teste]] · [[04-os-mods-do-pack]]   Origem: [[ambientacao-e-a-base]] · [[arte-texturas-e-modelos]]
