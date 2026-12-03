---
title: A atmosfera — o mod Atmosfera (neblina da manhã, cinzas, sons, chuva ácida e os eventos do clima)
atualizado: 02/12/2026
cobre: mods/atmosfera (DevilsDenAtmosfera, TagsAtmosfera, BiomasAtmosfera, SonsAtmosfera, ParticulasAtmosfera, ComandoClima, NeblinaDaManha, os pacotes evento, chuva, rede, vento e client, com o client.vento: o motor do vento que não se repete da Alpha, o comando de cliente ddc som; os mixins ChuvaNoChao, Neblina, Tremor, CeuNublado e MusicaDaNoite; desde 02/12/2026, o céu do Topo do Nether: o CorDoCeu, o ciclo/Ciclo e os mixins CicloMeioAMeio, CeuDoErmo, SemAstros, EfeitosDoErmo e NeblinaDaNoite), lab/gera_sons.py (com lab/vento/: os OGG de sounds/vento/ e o manifesto) e a parte da Atmosfera em lab/gera_texturas.py
---

# A atmosfera (mod Atmosfera)

## O que é

O mod `devilsden_atmosfera` é o clima do Devils Den, o M2 pedido pelo dono em 03/10/2026
([[../design/01-capitulo-1-ambientacao]], "O M2 em detalhe"):
- a **neblina densa da manhã**, com a cor de cada bioma, que dissipa até o meio-dia;
- **cinzas no ar** e o **vento** de fundo, que não se repete (o motor do cliente, desde a Alpha);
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
| vento | os quatro não vulcânicos | onde o motor do vento toca (o vulcânico mantém o som dele) |
| cinzas_no_ar | os quatro não vulcânicos | cinzas leves no ar (o vulcânico tem as dele, mais densas) |
| humor_das_ruinas | os cinco | o humor do escuro: o estalo da estrutura, o entulho longe, o vento pela fresta (no lugar do `ambient.cave`) |

As entradas são `"required": false`: sem a Terra, as tags ficam vazias.

### O que muda nos biomas (BiomasAtmosfera)
A Fabric Biome Modification muda os biomas da Terra sem mexer nos arquivos dela:
- liga a chuva na tag chuva_acida;
- põe cinzas brancas leves no ar (0,006);
- troca o humor do escuro (o `ambient.cave` do jogo, o `mood_sound`) pelo humor das ruínas (`devilsden_atmosfera:ruina.humor`),
  na tag humor_das_ruinas (os cinco biomas), com as mesmas regras do jogo (~5 min de escuro total; a S2 da Alpha, 20/11/2026).

Até 20/11/2026 ela também punha o vento (`devilsden_atmosfera:ambiente.vento`) como o laço de fundo do bioma: o mesmo arquivo
de 12 s, ~300 vezes por hora, no volume cheio também dentro de casa. Desde a S2 da Alpha (o pacote 2), o vento é o motor do cliente
(a seção "O vento que não se repete", abaixo).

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
| tempestade de areia | deserto | 2 a 4 min | 20 a 40 min | ao ar livre, anda 40% mais devagar | ao ar livre: vê-se até 9 blocos, cor de areia, grãos voando; o motor do vento: mais rajadas, mais perto, mais com areia |
| tempestade de poeira | ermo | 2 a 4 min | 20 a 40 min | nada (só visão: proposta) | ao ar livre: vê-se até 18 blocos, cor cinza, poeira voando; o motor do vento: mais rajadas e a cama mais forte |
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
- **Sons:** até 20/11/2026, as rajadas soavam abafadas (40%). Desde o motor do vento, quem decide é a exposição dele (a gêmea
  abafada, as paredes contam; a seção "O vento que não se repete").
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

### O céu do Topo do Nether: o céu por bioma, o ciclo 50/50, sem sol, lua e estrelas (a etapa 1, 02/12/2026)

O pedido do dono está em `docs/design/estudos/topo-do-nether/00-pedido.md` (a lore nova, [[../lore/03-o-teto-do-nether]]); a especificação
com as decisões e as correções dos críticos, em `docs/design/estudos/topo-do-nether/01-etapa1-especificacao.md`.

- **O sinal "este é o mundo do Devils Den"** é o tipo de dimensão `devilsden_terra:ermo` (o mod Terra, [[06-o-chao-do-mundo]], "O tipo
  de mundo"): `DevilsDenTerra.ehTipoDoErmo(level)`, que vale no servidor e no cliente desde o construtor do `Level`. **Todo o código
  desta seção só age com ele.** Nos mundos criados antes (o tipo `minecraft:overworld`), no Superplano dos GameTests, no Nether e no End,
  o ciclo, as misturas e os astros seguem o jogo. ⚑ **A paleta, não:** as cores moram nos JSON dos biomas, que o jogo relê do datapack a
  cada carga (o `level.dat` guarda os biomas só pelo nome), então o mundo de antes também ganha o céu vermelho, amarelado e roxo, mas com
  as misturas do jogo. Medido na revisão de 02/12/2026 (o roteiro `topo-nether-e1-antigo`, o save `antigo_overworld`: a cópia do mundo
  novo com o `type` trocado para `minecraft:overworld`): o ermo 140; 74; 63 ao meio-dia e 0; 0; 0 à meia-noite; a neblina da noite
  6,40; 3,38; 4,30 (R/B 1,49, azulada); a manhã cinza às 23.000 (83; 64; 60); as estrelas 0,5, o nascer, as nuvens a 192 e a lua (+227 de
  luma); 7 das 15 fotos falham a regra do bioma. Vai ao dono (a especificação, decisão 3). Com o shader, além disso, o céu do Nether vale
  em todo overworld (o shader não sabe o tipo).
- **O ciclo 50/50** (`ciclo/Ciclo` e o `mixin/CicloMeioAMeioMixin`, um `@Inject` no método default `getTimeOfDay` da interface
  `LevelTimeAccess`, nos dois lados): `tod = frac(d − A·sin(2πd))`, com `d = frac(dayTime/24000 − 0,25)` e `A = 0,25 − acos(0,15)/(2π)
  = 0,0239637`. A claridade da tela (o `getSkyDarken`) passa de 0,6 exatamente nos tiques 0 e 12.000: o claro de 0 a 11.999 e o escuro
  de 12.000 a 23.999. O meio-dia e a meia-noite não mudam; os relógios do projeto (a noite das criaturas, a neblina da manhã, o vento, a
  música) leem o `dayTime` e não mudam. O `isDay` (a cama) vale de 12.313 a 23.687; no tique 0, onde a cama acorda, já é dia.
  ⚑ **A exceção é a `Percepcao` das criaturas** ([[21-as-criaturas]]): ela lê a luz nos olhos pelo `getMaxLocalRawBrightness`, que desconta
  o escuro do céu do servidor, e esse muda com a curva. No céu aberto, dentro da janela das criaturas, 394 tiques passam de "claro" (48 a
  64 blocos de visão) para "penumbra" (16 a 24): de 12.991 a 13.187 e de 22.813 a 23.009; o alcance muda em 2.199 tiques (a luz cai até 2
  pontos: às 22.500, de 6 para 4). Contado pelas fórmulas do `Ciclo` (a especificação, 3.3); a decisão é do dono.
- **O céu e a neblina** de cada bioma são os do JSON (a paleta, [[06-o-chao-do-mundo]], "Os biomas"). **As misturas mantêm a cor do
  bioma** (o `CorDoCeu`, puro, usado pelo `Ceu.cor`, pelo `CeuNubladoMixin` e pelo `CeuDoErmoMixin`): o alvo de cada mistura é a própria
  cor escalada, com a força de antes. A manhã: a cor × 1,25 (cada canal até 1; não clareia a noite). Os raios secos: a neblina vai a
  cor × (1 − 0,275 n) e o céu a cor × (1 − 0,4125 n). A chuva e a trovoada do jogo: no `getSkyColor`, entram como escala (× (1 − 0,3
  chuva) e × (1 − 0,6 trovoada)) em vez do cinza; no `FogRenderer.setupColor`, o azul escurece igual aos outros (a constante 0,4 vira
  0,5, no `NeblinaMixin`). A poeira, a areia e as cinzas seguem como eram (a decisão 4).
- **A noite** (o `CeuDoErmoMixin` e o `NeblinaDaNoiteMixin`): o céu nunca fica abaixo de 6% da cor (o `Ciclo.PISO_DA_NOITE`, no único
  `Mth.clamp` do `getSkyColor`); a neblina escurece os 3 canais por igual (o overworld puxava o azul e apagava o vermelho).
- **Sem astros** (o `SemAstrosMixin`, o `CeuDoErmoMixin` e o `EfeitosDoErmoMixin`): o 2º e o 3º `BufferUploader.drawWithShader` do
  `renderSky` (o sol e a lua) soltam o buffer sem desenhar; o `getStarBrightness` é 0; o `getSunriseColor` é nulo (sem o leque do nascer
  e sem o laranja da neblina olhando para o sol); o `getCloudHeight` é NaN (sem as nuvens brancas do jogo). O disco do céu fica: a sonda
  do shader lê a cor dele ([[24-os-graficos]], 7.3 e 9).
- **Medido no jogo em 02/12/2026** (o roteiro `topo-nether-e1`, o mundo novo `teste_nether_e1`, a semente 20261003; os números no fim da
  seção 9 de [[24-os-graficos]] e na especificação): as 36 linhas do passo `ceu` (3 biomas × 12 horas) batem com a tabela do ciclo
  (a claridade ± 0,01, a luz exata) e passam nas regras de cor, no céu e na neblina; ao meio-dia o céu é a cor do JSON (o ermo 140, 74,
  63) e à meia-noite 6% dela (8,4; 4,44; 3,78); as estrelas 0, o nascer nulo e as nuvens NaN em todas as horas; nas 36 fotos, a média
  dos 15% de cima passa na regra do bioma (o `lab/cor_do_ceu.py`) e nenhuma foto tem disco (o pixel mais claro fica a no máximo 1,3 de
  luma acima da média; a régua é 10). A neblina da manhã não clareia a noite: às 22.500, a luma da neblina é 1,04 vez a da meia-noite;
  às 23.000, 5,4 vezes, pelo amanhecer do próprio jogo (o `h` do céu já é 0,27), com só +6% da manhã (a régua de 1,3 às 23.000 fica para
  o dono: a especificação, a situação no topo).

- **A etapa 2 (os mobs do Nether, 02/12/2026)** usa o mesmo sinal, o `ehTipoDoErmo`, mas não mexe no céu nem no ciclo: o diretor do
  Nether põe os piglins, os hoglins, os wither skeletons e os ghasts a qualquer hora e com qualquer luz (o dono não deu regra; a noite é a
  etapa 4). O como funciona está em [[21-as-criaturas]], seção 10.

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
- **O vento que não se repete** (a S2 da Alpha jogável, 20/11/2026): o pacote 1 gerou os sons (o `python lab/gera_sons.py
  vento`, a síntese em `lab/vento/sintese.py`, em `sounds/vento/`, com o `manifesto.json`); o pacote 2 é o motor que os toca (a
  seção abaixo). Os 6 sons de hoje ficam, iguais byte a byte; o `ambiente.vento` e o `tempestade.rajada` seguem no registro, sem
  uso no código (o "antes" do kit de escuta: `/playsound devilsden_atmosfera:ambiente.vento ambient @s`).
- **O humor das ruínas** (a S2 da Alpha, o pacote 2, a parte 2; 20/11/2026): o `python lab/gera_sons.py ruina` (a síntese em
  `lab/vento/ruina.py`) escreve em `sounds/ruina/` 24 sons de ruído, mono, curtos: 8 estalos da estrutura (o transiente, o baque, o
  toque curto da peça, o eco da sala), 8 entulhos caindo longe (os impactos abafados e o cascalho) e 8 ventos pela fresta (a faixa
  estreita que incha e some); nenhum rangido, nenhuma gota d'água. O evento `ruina.humor` (o peso 4, 3 e 3 por tipo, o alcance 24, a
  legenda "Barulho na ruína") é o `mood_sound` dos cinco biomas. Sem o prefixo `ambient.`: tem posição, e o Sound Physics (a S1) dá o
  eco da sala.
- **As partículas:** areia (grão pequeno e rápido), poeira (maior e lenta) e cinza (floco escuro
  que cai). Uma classe só, ParticulaAoVento, com texturas nossas de 8×8.
- **O tremor da câmera** (TremorMixin) gira e desloca a câmera com ondas rápidas antes do
  balanço de dano do jogo. Vale com ou sem a opção "balanço da visão".

### O vento que não se repete: o motor do cliente (a S2 da Alpha jogável, o pacote 2, 20/11/2026)
O pedido do dono (19/11/2026): "o barulho do vento não ser repetitivo". O `MotorDoVento` (`client/vento/`) roda no fim de cada tique
do cliente, depois do `Ceu`, e toca as 4 camadas do `sounds/vento/` pelas regras do `manifesto.json` (lido a cada carga dos recursos,
o `CatalogoNoCliente`). A lógica pura fica no pacote `vento/` do `src/main` (o JUnit a alcança). Tudo além do pedido é PROPOSTA.

| camada | como toca | o que muda |
|---|---|---|
| a cama (fora) e a gêmea (dentro, abafada) | sem posição, em `stream`; a gêmea começa no MESMO tique da sua cama; o próximo segmento entra 80 tiques DO ARQUIVO antes do fim (a cabeça anda o tom: a noite e o tom do par mudam a duração); o sorteio sem os 4 últimos e sem repetir o par (`CamaDoVento`) | a exposição `e` (fora √e, dentro √(1 − e), a potência igual); o volume V de 0,5 a 1,0 (a altura e a tempestade); a paleta do bioma; o tom do par 0,95 a 1,05; o tom da noite 0,85 a 0,9 |
| o assobio | os 3 laços (31, 37, 43 s), estáticos, no laço do OpenAL | o tom 0,8 a 1,3 e o volume 0 a 0,4 por ruído suave (`RuidoSuave`): a modulação é obrigatória |
| as rajadas | Poisson (`Rajadas`): calmo 1,5, médio 3, agitado 5 por minuto, +50% no alto, +15 por minuto na tempestade; nenhuma das 12 últimas | com posição: a 8 a 20 blocos contra o vento (o oeste) ou em volta; dentro, na abertura; na tempestade, a 3 a 10 |

- **O relógio** (`RelogioDoVento`) é o tempo real, só com o jogo rodando: com o menu de pausa, o jogo pausa os canais, e o motor não
  anda nem toca nada. O tique do cliente que engasga não tira o motor do compasso do áudio.
- **A exposição** (`Exposicao`): ao ar livre se nada acima dos olhos barra o movimento (o mapa de alturas: o vidro e o teto contam);
  debaixo de teto, 32 raios na altura dos olhos até 24 blocos, e a direção só é aberta se o céu se alcança sem bater em nada (a
  colisão: a parede, o vidro e a porta fechada barram). A medida do `Ceu` (a neblina) não olha as paredes; a do vento olha.
- **O nível geral** `a`: 1 perto da abertura, 0,4 a 24 blocos dela; fechado, 0,5 sob até 3 blocos de teto, e 0 no fundo (a caverna:
  o vento some). Fora da tag `vento` o vento sai em 3 s; 5 s de silêncio desligam tudo e soltam os canais.
- **A queda pelo Medo** (`QuedaDoVento`; o `MedoNoCliente` do núcleo, que o diretor da noite escreve): de 6 a 12 dB em 2 a 4 s quando
  o Medo sobe; no presságio da noite pesada (o Medo ≥ 0,88 entre 11.500 e 12.900), o vento morre de todo; no chamado do crepúsculo
  (11.800), a calmaria de 4 a 8 dB, pelo relógio.
- **A música do jogo à noite sai** (a Q28; o `MusicaDaNoiteMixin` no `Minecraft.getSituationalMusic`): de 10.000 nenhuma nova
  começa; de 12.000 a 23.460 a música vazia (`SoundEvents.EMPTY`) corta a que toca; de dia, a do jogo.
- **As rajadas da tempestade** do `Ceu` (os 3 arquivos na posição do jogador) passaram ao motor; o tremor fica no `Ceu`.
- **Os canais:** o streaming do vento é 2 (a cama e a gêmea), 4 nos 4 s do cruzamento, mais a música; o assobio e as rajadas são
  estáticos. O canal que falta deixa o som mudo sem erro: o motor avisa no log ("sem canal") e conta no `ddc som`.
- **O comando de cliente** `ddc som` (a raiz nunca é `dd`): o estado (o segmento, `e`, `a`, V, o Medo, a queda, a noite, os canais da
  F3, a música); `ddc som registro liga|desliga` (as linhas `[vento]` no log a cada segmento, rajada e troca); `ddc som teste medo
  <nível> [segundos]` (um Medo de teste só do motor: o do núcleo não muda).
- **Medido no jogo (20/11/2026):** a rodada `alpha-s2p2` (fora `e` 1 e V 0,5; a caixa fechada `e` 0 e `a` 0,5; o alto V 1,0; a
  tempestade V 0,94 e ~17 rajadas por minuto; o chamado 5,7 dB; o presságio, o ganho 0; a noite, o tom 0,88; o aviso, 9,9 dB; a música
  cortada às 12.000; o streaming 2 a 4 de 8) e a gravação de 10 min no jogo (o WAV, a máquina sozinha): a autocorrelação da textura no
  máximo 0,058, sem pico de repetição (o vento de hoje em laço dá 1,0 em 12 s).
- O como inteiro, as provas e o contrato com a V5 e a V6: [[23-o-som]], a seção 1.8.

### Medido em 03/10/2026 (rodadas m2-atmosfera e m2-chuva, mundo teste_m2, semente 20261003)

| pedido | medida |
|---|---|
| o Nether desligado | portal de obsidiana com fogo dentro: 0 blocos de portal (histórico: desde a etapa 5 do Topo do Nether, 03/12/2026, o portal acende com a obsidiana dos bosses: [[06-o-chao-do-mundo]]) |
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
- **O vento mudo:** o manifesto não carregou (o log: "[vento] o manifesto do vento não carregou"; o `ddc som` diz "SEM o
  manifesto"); o volume do Ambiente (ou o geral) em 0; o jogador fora da tag `vento` (o vulcânico) ou no fundo, sem abertura e com
  mais de 16 blocos de teto (a caverna); o canal que faltou ("[vento] sem canal" no log; os canais no `ddc som`).
- **O vento no volume de fora dentro de casa:** a parede que não barra o movimento não conta (a folha, a grade, a cerca: a direção
  sai aberta). O `ddc som` mostra `e`, `a`, as direções abertas e a distância da abertura.
- **A música tocando de noite:** só fora do mundo de cima, no menu, nos créditos e debaixo d'água (de propósito); senão, o mixin não
  entrou (o log do Mixin) ou o relógio do dia está congelado de dia.

- **O céu preto à noite, a neblina azulada, a manhã cinza, o sol e as estrelas num mundo do Devils Den:** o mundo foi criado antes da
  etapa 1 (o tipo `minecraft:overworld` no `level.dat`: a paleta nova chega, as misturas não), ou o preset perdeu o
  `"type": "devilsden_terra:ermo"`. O passo `ceu` do roteiro escreve o tipo (a coluna `tipo`).
- **O sol de volta:** o `SemAstrosMixin` não aplicou (o log do Mixin) ou outro mod mexeu na ordem dos `drawWithShader` do `renderSky`.

## O que conferir antes de mexer

- **Tempos dos eventos:** TipoDeEvento (durações e intervalos). O AgendaTest confere as faixas.
- **O ciclo e as cores do céu:** o `CicloTest` (o 50/50, o `isDay`, a tabela da especificação) e o `CorDoCeuTest` (as misturas mantêm
  R/G, R/B e B/G nas 10 cores da paleta). A paleta é do `lab/gera_terra.py` (o `PaletaDoCeuTest` da Terra confere as regras).
- **Até onde se vê com cada efeito:** as constantes VISAO_* do Ceu.
- **Dano e ritmo da chuva:** ChuvaAcida (DANO, INTERVALO).
- **Novo bioma com chuva ou tempestade:** basta pô-lo na tag; nenhum código muda.
- **Os sons:** o `python -m pytest lab/vento -q -p no:cacheprovider` confere os 6 de hoje byte a byte, o vento novo contra o
  manifesto e o sounds.json, e a prova dos 10 min (a autocorrelação). Bioma novo na tag `vento`: ganha a linha dele na `PALETA` do
  `lab/vento/sintese.py` (o teste cobra).
- **O motor do vento:** os testes das classes puras (`gradlew.bat :atmosfera:test --tests 'com.devilsden.atmosfera.vento.*'`: o
  sorteio, o cruzamento, o relógio na pausa, a exposição, o ruído, o Poisson, a queda, a hora, a música) e o `CatalogoDoVentoTest`,
  que lê o manifesto de verdade contra o sounds.json. Mudar as horas do presságio ou do chamado na V5 (o `ParametrosDaNoite`) pede
  mudar as constantes da `QuedaDoVento` junto. Os números do motor são PROPOSTA até a gravação de 10 min no jogo (o WAV da E1).

Vizinhos: [[00-mapa]] · [[06-o-chao-do-mundo]] · [[05-ferramentas-de-teste]] · [[04-os-mods-do-pack]] · [[21-as-criaturas]] (o Medo do diretor, que o vento lê) · [[24-os-graficos]] (a neblina e o céu debaixo do shader)   Origem: [[ambientacao-e-a-base]] · [[arte-texturas-e-modelos]]
