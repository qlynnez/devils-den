# A semana dupla: a engenharia para gastar duas cotas inteiras (19 a 26/11/2026)

atualizado: 14/11/2026
cobre: o pedido do dono de 14/11/2026 (o reinício gratuito; 100% da semanal duas vezes entre 19/11 e 26/11/2026; a engenharia, não o conteúdo); o que se mediu (o gasto por hora, a pista pesada da máquina, os arquivos que as frentes dividem, para onde vão os pontos); a fábrica proposta (o pacote com o tronco e as folhas, o trem da integração, a estação de fotos, as travas das famílias, o relógio da cota, a continuidade, a fila de reserva); a preparação (a B0) e o custo dela; o calendário; os riscos; as decisões do dono

Tudo aqui é **proposta do agente**, salvo o que está entre aspas (o dono) e as medidas, cada uma com a fonte. O conteúdo, a ordem das
etapas e o custo de cada frente seguem o [[plano]]. Este documento muda só o COMO: o jeito de a obra rodar na semana dupla.

## O pedido (o dono, 14/11/2026, ~12:00)

Colado por ele, do ditado. "Cloud" é o Claude, e "mode" é o mod: são erros da transcrição.

> Eu tenho a capacidade de utilizar um reinício gratuito da cota semanal do Cloud, o que significa que, quando a cota atingir 100%, eu
> vou poder reiniciá-la por completo.
>
> O meu plano para agora é o seguinte: dia 19, a cota reinicia, então a gente começa os trabalhos. Eu tenho esse reinício gratuito,
> como eu disse, o que significa que, entre o dia 19 e o dia 23, a gente já tem que ter gastado 100% da cota para conseguir usar outro
> reinício. Aí a gente tem que gastar tudo até o dia 26 de novo para ela ser reiniciada.
>
> Isso significa que a gente tem que se esforçar ao máximo para atingir 100% da cota duas vezes durante o período de uma semana, ou
> seja, do dia 19 até o dia 26, para fazer valer a pena esse reinício.
>
> Com isso em mente, o que eu quero que você faça para agora, antes de chegar o dia 19, é que a gente crie um planejamento sobre a
> engenharia do projeto. Não necessariamente sobre o conteúdo, planejamento de design, conteúdo mesmo do mod e ferramental necessário
> para codificar isso dentro do mod pack, mas sobre a arquitetura necessária para que a gente consiga gastar 100% da cota em só 4 dias e
> fazer isso duas vezes seguidas.
>
> Para tanto, o que eu consigo pensar é a gente trabalhar em paralelo, ou seja, colocar basicamente todas as frentes que a gente
> precisa, que são referentes a um mesmo tema.
>
> Por exemplo, pegar só a questão das portas: se, para essas portas, a gente tem, vamos dizer, 7 frentes, a gente coloca todas as 7
> para funcionar em paralelo. Depois, você tem um orquestrador que junta tudo isso e coloca dentro do mode.
>
> Também pensar nessa questão de custo, o cálculo de tokens. Por exemplo, eu consigo ver aqui que só para fechar a questão das
> decorações já vai praticamente a cota 2 vezes. Isso a gente poderia pensar em como fazer, ou a gente minimamente tentar balançar as
> duas coisas.
>
> Não sei, realmente é um brainstorm aqui para você me ajudar a pensar em como que a gente consegue fazer o trabalho render mais, ser
> mais rápido e fazer render esse reinício gratuito que eu tenho. Ou seja, o objetivo de zerar a cota semanal 2 vezes seguidas dentro
> de 7 dias

## Em uma página

**A conta.** De 19/11 (quinta) às 17:00 a 26/11 (quinta) às 17:00 são 168 h. A meta é levar a semanal a 100%, usar o reinício
gratuito e chegar a 100% de novo antes da renovação natural: 200 pontos, ~1,2 por hora em média.

**O que se mediu** (a seção 1):
1. **Gastar não é o difícil.** Com as frentes rodando, a semanal subiu de 1,3 a 3,2 pontos por hora, ~2 em média; uma frente sozinha
   com o integrador fez ~2,1. Os 100 pontos levam de ~30 a ~75 h de máquina rodando. O que derruba a meta é PARAR: a queda da
   internet (06/11), o PC desligado (11/11), a sessão que caiu (13/11), a noite esperando o dono.
2. **O que trava é a máquina.** O build inteiro e as rodadas de fotos dividem uma pista só: um build inteiro por vez, e nenhum com o
   jogo aberto. O fecho e a base, do jeito do plano, pedem de ~30 a 36 builds inteiros e de ~24 a 29 rodadas de fotos: de ~40 a 90 h
   dessa pista, sem contar os builds que morrem.
3. **A briga de arquivos é pequena e conhecida.** Nas 6 frentes da onda 4, 98% dos arquivos foram mexidos por uma frente só. Os 2%
   quentes são os docs da arquitetura, as digitais dos testes, os JSON gerados, o `/dd` e o miolo de cada família.
4. **~80% dos pontos de uma frente são o contexto relido** a cada passo. Contexto enxuto e nenhuma espera longa dentro do agente
   valem mais que qualquer outro corte.

**A fábrica** (a seção 3):
- **o pacote:** a frente cortada em pedaços de 3 a 6 pontos, cada um com um subagente do começo ao fim; o paralelo dentro de um tema
  vem pelo tronco e pelas folhas (a ideia das portas do dono, com a regra que a faz funcionar);
- **o trem:** o pacote não roda o build inteiro; a cada ~6 h, um trem junta de 3 a 6 pacotes prontos e roda UM build inteiro;
- **a estação de fotos:** uma rodada em lote por trem, as pranchas automáticas e um agente curto, os olhos, que vê as pranchas no
  lugar do pacote;
- **as travas das famílias:** a tabela de famílias do plano vira trava; só começa o pacote cujas famílias estão livres;
- **o relógio da cota:** o `get_usage` de hora em hora, o 1º 100% de dia, a pausa segura antes do reinício;
- **nada para:** o PC, a rede, o quadro da fábrica num arquivo, o disco;
- **a fila de reserva:** obra do próprio plano, só de leitura, para os vãos, sem inventar nada para gastar.

**O que a semana dupla compra.** O fecho inteiro (de 100 a 177 pontos pelo plano) e a base técnica inteira (de 52 a 92): de ~152 a
269 pontos juntos, pela régua da decoração 3. Com a fábrica, a meta é que os dois caibam nos 200. Sem a economia, cabem o fecho e o
começo da base. A fila de reserva garante que nenhum ponto da cota se perca.

**O que o dono decide:** as 6 decisões da seção 7, cada uma com o padrão.

## 1. O que se mediu

### 1.1 O gasto por hora (a semanal pelo get_usage)

| quando | o que rodava | a semanal | pontos | por hora |
|---|---|---|---|---|
| 10/11 19:14 a 11/11 01:12 (~6 h) | 3 frentes (4R, 4A, 4C) e o integrador | 63% → 82% | 19 | ~3,2 |
| 12/11 19:40 a 13/11 05:32 (~9,9 h) | 4 frentes (4A, 4R, 4C e, desde 23:35, a 4S) e o integrador | 8% → 26% | 18 | ~1,8 |
| 13/11 05:30 a 09:50 (~4,3 h) | 2 frentes (4S, 4C), o workflow do pedido da 4D e o integrador, com a sessão caída de ~06:00 a ~06:12 | 26% → 37% | 11 | ~2,5 |
| 13/11 09:50 a 16:00 (~6,2 h) | 1 frente (4D) e o integrador | 37% → 50% | 13 | ~2,1 |
| 13/11 16:30 a 14/11 01:45 (~9,3 h) | a autoauditoria, a revisão independente (12 agentes) e a reverificação (5) | 51% → 63% | 12 | ~1,3 |
| 14/11 08:20 a 10:55 (~2,6 h) | a frota da rota nova (23 agentes, só leitura) | 66% → 74% | 8 | ~3,1 |

As fontes são [[retomada-de-10-11]] e [[estimar-custo-antes]] (as medidas 16 a 21). As outras sessões do dono gastam da mesma conta e
podem estar dentro de algum período. O get_usage de 14/11/2026 mostra o plano Ultra, sem a janela de 5 h: só a semanal manda.

**O que isso diz:**
- Os 100 pontos levam de ~31 h (a 3,2 por hora) a ~77 h (a 1,3); na média de ~2, ~50 h. As duas cotas pedem ~100 h de máquina
  rodando, de 168.
- Uma frente e o integrador já gastam ~2 pontos por hora: é um agente com contexto de ~500 mil, relido a cada passo. Gastar a cota não
  pede mais agentes; pede não parar.
- As paradas que custaram:
  - em 06/11 às 07:46, a internet caiu, e as sessões da 3D e da 4C morreram com os builds; a volta foi às ~09:00;
  - em 11/11 às 01:12, o PC desligou, e o build da 4R morreu; a retomada foi em 12/11 às 19:37, já com a semanal renovada;
  - em 13/11 às ~06:00, a sessão caiu (o token da conta expirou); foram ~12 min.

### 1.2 A pista pesada da máquina

- **Uma pista só.** É um build inteiro por vez (a `vaga1`; [[vaga-um-build-por-vez]]): dois juntos levaram o da 3D a mais de 4 h 20 min
  (sozinho, ~1 h) e furaram os testes de tempo. Desde 05/11/2026, nenhum build inteiro começa com uma rodada de fotos aberta (a trava
  `cliente-modpack`, no `vaga_de_build.sh`). O build e as fotos se revezam na mesma pista.
- **O build inteiro de hoje** (14/11/2026, a autoauditoria; `docs/design/estudos/decoracao3/LEIA.md`):
  - 65 min (00:03 a 01:08; 1.266 casos) e 76 min (03:05 a 04:21; 1.269 casos);
  - o Carros, refeito sozinho porque o teste de tempo furou sob a carga, levou mais 60 min (04:29 a 05:29).

  O Carros é quase o build inteiro. ⚑ O [[plano]] dizia "~2 h 16 min" para o build de 14/11/2026: era o build somado ao Carros refeito.
  O build sozinho é de 65 a 76 min, e o plano foi corrigido nos dois lugares.
- **A rodada de fotos:** de 20 min a 1,5 h de máquina ([[estimar-custo-antes]]).
- **Na onda 4**, cada frente teve de 2 a 6 builds inteiros e de 7 a 10 rodadas. Cerca de 1 build em 3 morreu: sem memória, com o PC
  desligado ou com a pasta dividida.
- **O fecho e a base, pelo plano** (a seção 3 dele): de ~30 a 36 builds inteiros e de ~24 a 29 rodadas. A F6 não tem esse número no
  plano; contei 2 e 2.
  - Com 65 a 76 min por build e 20 a 90 min por rodada, são de ~40 a 90 h de pista pesada, sem os builds que morrem.
  - A semana tem 168 h, e as noites também precisam rodar.
- **A máquina:** o notebook tem o Ryzen 7 7735HS, 8 núcleos e 16 threads, e 22,7 GB de memória. O executor dos testes do Carros já pede
  6 GB ([[../../../aprendizados/o-build-inteiro-divide-a-pasta-e-o-executor]]). O disco C: tinha 38 GB livres de 475 (93% usado) em
  14/11/2026.

**O que isso diz:** o limite da semana dupla é a pista pesada, não os tokens. O que mais rende é cortar os builds e as rodadas por
unidade de obra.

### 1.3 Os arquivos que as frentes dividem

A medida foi o `git diff --name-only M^1...M^2` dos merges das 6 frentes da onda 4: o `0a988659` (4A), o `2478ac8c` (4R), o `01248b90`
(4S), o `0024c3b3` (a 2ª parte da 4C), o `0b0ca606` (4D) e o `712d2afc` (a autoauditoria).
- Foram 3.446 toques em 3.326 arquivos. Uma frente só mexeu em 3.261 deles (98%); 65 tiveram duas frentes ou mais, e 31, três ou mais.
- **Os quentes** (o número de frentes, de 6):
  - **os docs da arquitetura:**
    - o `11-o-metro.md` e o `05-ferramentas-de-teste.md` (6);
    - o `14-a-decoracao.md` e a `lista.md` da decoração 3 (5);
    - o 09, o 12 e o 15 (3);
  - **as digitais dos testes:**
    - o `Frente2ATest`, o `Frente3DTest` e o `Frente4ATest` (5);
    - o `InterioresTest`, o `InterioresDaIndustriaTest` e o `DigitaisDa2STest` (4);
  - **o miolo da decoração:** o `Interiores` (5), o `Guardados` e o `Ambiente` (4) e o `Mobilia` (3);
  - **o `/dd`:** o `DevilsDenDev` (4);
  - **os gerados e os geradores (3):**
    - o `pt_br.json`, o `en_us.json` e as tags `mineable`;
    - o `gera_decoracao.py` e o `gera_texturas_decoracao.py`.
- **Por que as digitais esquentam:** quem muda o que a decoração sorteia muda também a digital das amostras das outras frentes. Por
  isso cada frente remediu as digitais das outras.

**O que isso diz:** o paralelo dá certo quando cada pacote é dono dos próprios arquivos e os 2% quentes têm um dono só por vez: o trem,
a reserva ou a família.

### 1.4 Para onde vão os pontos

Pela transcrição ([[estimar-custo-antes]], de 31/10 a 06/11/2026):
- **O contexto relido** (o cache lido, a 0,1) foi ~80% do custo da 3D (536,5 M lidos, de 66,8 M eq), ~84% do da 3I e ~81% do da 3O. A
  saída foi ~8%.
- **O contexto regravado:** quando o cache vence numa espera longa (o build, a rodada de fotos), a chamada seguinte regrava o contexto
  inteiro (a 1,25). A 2C, com as esperas longas, custou quase 4 vezes a 2S.
- **A retomada:** ela relê a conversa inteira do agente. Com o contexto grande, uma tarefa pequena já custa ~0,6 M (o Trailer 2).
- **As fotos no contexto:** a 4D olhou 241 fotos, e cada passo depois delas as relê.

**O que isso diz:** o que mais rende é contexto enxuto, com pacotes menores. Também ajuda que o agente não espere o build: ele entrega,
e o trem roda. E as fotos ficam fora do contexto dele.

## 2. A meta

### 2.1 O relógio

| o marco | quando | o que acontece |
|---|---|---|
| a renovação | 19/11/2026 (quinta), 17:00 | a semanal vai a 0% |
| o 1º 100% | a meta: 21 ou 22/11, de dia | o dono aperta o reinício gratuito |
| o 2º 100% | até 26/11, 17:00 | a 2ª cota acaba |
| a renovação natural | 26/11/2026 (quinta), 17:00 | volta o teto de 75%, salvo nova palavra do dono |

- **O ritmo:** 200 pontos em 168 h dão ~1,2 por hora. Na média medida, de ~2 por hora, o 1º 100% cai ~50 h depois da renovação, na
  noite de 21/11 (sábado).
- **A data depois do reinício:** pelo que o dono descreveu, o reinício zera a semanal e a renovação seguinte fica em 26/11. Logo depois
  do reinício, o get_usage confirma a data. Se ela andar, o ritmo da 2ª cota se refaz.
- **A 2ª cota sem correria:** chegar a 100% até 26/11 às 17:00 basta. A folga do fim fica para as ressalvas do dono depois das
  pranchas.

### 2.2 O que entra

- **O padrão:**
  - o fecho inteiro: a R0, a F0 a F8 e a FA (de 100 a 177 pontos pelo plano);
  - a base inteira: a B1 a B5 (de 52 a 92), que o plano já põe depois do fecho.

  Juntos, são de ~152 a 269 pontos pela régua das frentes da decoração 3. A régua nova se mede no 1º lote.
  - Com a fábrica, a meta é que os dois caibam nos 200.
  - Sem a economia, cabem o fecho inteiro e o começo da base.
- **"Balançar as duas coisas":** a base roda AO LADO do fecho, e não só depois dele, nas famílias que o fecho não usa.
  - A B4 (as máscaras do mar, das lagoas e dos rios, na família T) começa no 1º dia.
  - A B2a e a B3 começam quando a F4 soltar a Ruínas, e a F6, o Carros.

  Assim a rota anda enquanto as decorações fecham.
- **O M8 na 2ª cota, se sobrar:** só se o dono responder antes as perguntas que travam o mapa do mundo novo:
  - P5, P9 a P11, P13 a P15, P19, P29 e P30;
  - a parte das torres da P12;
  - a P21, depois das fotos da B4.

  Com as respostas até ~23/11, a R8 (a lista do M8) e a 8.1a podem começar.

## 3. A fábrica (proposta)

### 3.1 O pacote, e a regra do tronco e das folhas

- **O que é:** um pedaço de uma frente do plano, de 3 a 6 pontos. A meta é o contexto do agente abaixo de ~250 mil. Cada pacote tem um
  subagente do começo ao fim, e a regra do dono passa a valer por pacote ([[cota-semanal-ate-75]]).
- **O que o pacote faz:**
  - o código;
  - os testes rápidos, só das classes que mudou e na pasta de build dele;
  - as prévias fora do jogo (`lab/previa_blocos.py`, `lab/previa_carros.py`);
  - a lista de tiros para a estação de fotos;
  - a nota de doc, num arquivo só dele;
  - o conserto do que o trem e os olhos devolverem, pelo SendMessage.
- **O que ele não faz:**
  - o build inteiro;
  - o jogo aberto;
  - os docs da arquitetura;
  - as digitais das outras frentes;
  - os arquivos quentes fora da família dele.
- **O tronco e as folhas.** O paralelo de um tema inteiro (as 7 frentes das portas, no exemplo do dono) funciona quando os pacotes não
  mexem nos mesmos arquivos. Por isso cada tema começa por um TRONCO: um pacote só, que abre o ponto de encaixe (os estados, a regra da
  mistura e um arquivo por peça no gerador). Depois vêm as FOLHAS em paralelo, cada uma nos arquivos dela. Alguns exemplos:
  - **a F2, o papel:**
    - o tronco: os estados do desgaste (o rasgado, o triturado, o amarelado e o marrom de umidade), a regra dos ~10 a 25% inteiros e o
      gerador lendo uma ficha por peça;
    - as folhas: o papel solto, os livros, os cadernos, as apostilas, os envelopes, os jornais e as revistas;
  - **a F3, as caixas:** o mesmo desenho, com uma folha por família de caixa;
  - **as portas do dono** (a PD1 a PD4, no M8):
    - o tronco: o sistema da porta e o encaixe nos prédios;
    - as folhas: a quebrada, a rachada, a estourada, a derrubada e a arrombada.
- **O ganho esperado:** de 20 a 40% menos pontos por unidade de obra. É estimativa, a medir no 1º lote.

### 3.2 O trem da integração

- **Quando:** a cada ~6 h, ou quando houver de 3 a 6 pacotes prontos.
- **Quem:** um agente de contexto limpo por trem, o maquinista. Ele segue o roteiro:
  1. o ramo de integração, criado do main;
  2. os merges, na ordem do quadro;
  3. os gerados (o lang, as tags, os modelos): fica a versão do main, e roda-se de novo o gerador de cada pacote. É a regra §7.4 da
     decoração 3, que o plano já usa;
  4. as digitais: o trem as remede, e cada mudança tem o pacote que a explica;
  5. os docs: as notas dos pacotes entram nos docs da arquitetura;
  6. UM build inteiro pela vaga (o `vaga_de_build.sh`), com os testes de tempo no fim e a máquina sozinha;
  7. o relatório.
- **Verde:** o integrador faz o merge no main, confere e commita.
- **Vermelho:** a falha volta ao agente do pacote dela (SendMessage), e o trem segue sem ele. Só o que ficou roda de novo, se precisar.
- **O ganho:** ~8 a 10 builds inteiros na semana, em vez de ~30 a 36.

### 3.3 A estação de fotos

- **A rodada em lote:** uma rodada por trem, com os tiros de todos os pacotes dele. O jogo abre uma vez, e o mundo nasce uma vez.
- **A lista de tiros:** cada pacote entrega a lista (os comandos `/dd` e os lugares), não as fotos.
- **As pranchas:** saem comprimidas, automáticas. Pela P28, só elas vão para o Git; as fotos cruas ficam fora do OneDrive.
- **Os olhos:** um agente curto, de contexto limpo, olha as pranchas contra a lista de cada pacote. Ele devolve o veredito em texto: o
  aprovado, ou o que consertar, com a foto. O agente do pacote nunca carrega imagem. O que falhar volta ao pacote (SendMessage) e entra
  na rodada do próximo trem.
- **Antes do jogo:** o pacote itera com as prévias fora do jogo e com os números do medidor. O jogo é a palavra final, não a prancheta.
- **O ganho:** de ~24 a 29 rodadas para ~8 a 12, uma ou duas por trem.

### 3.4 As travas das famílias e as vagas leves

- **As travas:** a tabela de famílias do plano (2.3) vira trava, no molde da `vaga1`: `vagas/familia-<nome>`, com o pacote e o PID.
  - Um pacote só começa com todas as famílias dele livres.
  - Uma folha só começa depois que o tronco dela está no main.
- **As vagas leves:** os testes rápidos dos pacotes rodam na pasta de build de cada pacote, nunca na do trem.
  - São 2 vagas (`vaga-leve-1` e `-2`), pendentes da medida da memória: o executor do Carros sozinho pede 6 GB.
  - Nada leve roda enquanto os testes de tempo do trem rodam.
- **As faixas de 19/11, às 17:00** (pelas famílias do plano):
  - L-decoração e Fi: a F1 (os presos do poste e os relógios), depois a F2 e a F3. As três dividem os geradores da decoração: vão em
    sequência, ou em folhas depois do tronco;
  - Rc-c, Rc-e, Rt e Ro: a F4 (os cortes das Ruínas);
  - C: a F5, depois a F6 (o Carros);
  - T: a B4;
  - só leitura, sem família: a F0 com o loteamento, a AR0 e a lista da R8.
- **O que vem depois:**
  - a F7 (Rt, Ro, D), depois da F4;
  - a F8 (D, Fi), depois da F7 e da F1;
  - a B2a e a B3, quando a F4 e a F6 soltarem;
  - a B2b (C, D), depois da F6 e da F8;
  - a B1 (os guardados do Rc, do C e do D), perto do fim;
  - a B5, com a máquina sozinha, numa janela quieta;
  - a FA, no fim.
- **O teto do paralelo:** o plano dizia no máximo 2 frentes ao mesmo tempo, e a onda 4 rodou 3 e 4. A proposta é começar com 4
  pacotes e subir pela medida, até 6 (⚑ D3).

### 3.5 O relógio da cota e o reinício

- **A curva:** o get_usage de hora em hora vai para o quadro da fábrica, com a curva da semanal contra a meta.
- **O 1º 100%:**
  - a meta é que caia de dia;
  - aos ~90%, o aviso ao dono, no chat e pela notificação, se ela funcionar aqui;
  - aos 97%, os pacotes param num ponto seguro: o WIP commitado, nada rodando e nenhuma trava presa;
  - o dono aperta o reinício, e todos voltam pelo SendMessage, com o contexto deles.
- **Se cair de madrugada:** a fábrica espera o dono acordar. Perdem-se umas horas, e nada quebra.
- **Depois do reinício:** o get_usage confirma a data da renovação.
- **As outras sessões do dono** (o vídeo, o conteúdo): gastam da mesma conta e contam para os 100%.

### 3.6 Nada para

- **O PC:** ligado na tomada, sem suspender, com o Windows Update pausado na semana. São configurações do sistema, e quem muda é o
  dono. O integrador pede ao app o "manter acordado".
- **A rede:** os builds já rodam `--offline`, e cada pacote commita o WIP a cada passo. Depois de uma queda, a retomada é pelo
  SendMessage, como em 06/11 e 13/11.
- **O quadro da fábrica:** o pacote, as famílias, o agente, o ramo, o estado e os pontos ficam num arquivo do backup de trabalho, fora
  do scratchpad. Uma compactação ou uma queda da sessão não perde nada.
- **O disco:** tinha 38 GB livres.
  - As cópias de trabalho dos pacotes ficam fora do OneDrive (na `.devilsden-build`).
  - Ficam também sem o `docs/design/fotos` (1,2 GB) e sem o `docs/video`, pelo sparse checkout do Git.
  - A limpeza só sai com a prova e com o sim do dono (⚑ D5).

### 3.7 A fila de reserva

- **O que entra:** obra do próprio plano que não usa a pista pesada:
  - a AR0 (o estudo da área rural);
  - a R8 (a lista e o doc do M8: de 5 a 10 pontos);
  - as leituras e as listas do M9 e do M10;
  - o assentamento dos docs (as notas dos pacotes);
  - a revisão independente do fecho, só de leitura, como a de 13/11/2026 (~3 M).
- **A regra:** nada é inventado só para gastar cota.

### 3.8 Quem orquestra

- **"O orquestrador que junta tudo"**, a ideia do dono, é o integrador junto do trem.
- **O integrador:**
  - o quadro;
  - a ordem dos pacotes, pelas travas;
  - o merge final no main;
  - as decisões e as perguntas ao dono;
  - as pranchas na pasta.
- **Os agentes de serviço**, cada um com contexto limpo por lote: o maquinista do trem e os olhos das fotos.
- **Os workflows** (muitos agentes, só leitura): a F0 com o loteamento, a AR0, as listas das etapas e a revisão independente.
- **Os pacotes:** agentes em segundo plano, cada um na sua cópia de trabalho, como na onda 4. Assim o conserto volta ao mesmo agente.
- **O que não muda:** a lista, a variação medida, as fotos, a autoauditoria e as regras do dono ([[decoracao-aprovada-replicar]]).

## 4. A preparação (a B0) e o custo

| a peça | o que faz | pontos | a pista pesada |
|---|---|---|---|
| B0.1 o trem | o roteiro e o script (o ramo de integração, os merges, os geradores, as digitais, o build pela vaga, o relatório); um ensaio com o main | 3 a 6 | 1 build |
| B0.2 a estação de fotos | a lista de tiros por pacote, a rodada em lote, as pranchas automáticas e o roteiro dos olhos; um ensaio | 3 a 6 | 1 a 2 rodadas |
| B0.3 as travas e as vagas leves | as travas das famílias, as 2 vagas leves e a medida da memória | 1 a 3 | os testes |
| B0.4 as cópias e o disco | as cópias de trabalho fora do OneDrive e sem as fotos; a lista do que pode sair do disco, com a prova | 1 a 2 | — |
| B0.5 o quadro e o relógio | o quadro da fábrica e o registro do get_usage | 1 a 2 | — |
| B0.6 o build mais curto (opcional) | o perfil do build inteiro; o Carros em 2 garfos, se a memória deixar; os testes de tempo à parte | 4 a 8 | 2 builds |
| a F0 com o loteamento | a varredura dos 35 cortes (a F0 do plano) e o corte das frentes do fecho e da base em pacotes, com os arquivos de cada um | 5 a 10 | — |
| a R0 | a reserva do fecho (a do plano) | 1 a 2 | — |
| a AR0 | o estudo da área rural (o plano, 3.8) | 2 a 4 | — |
| **o total** | | **~21 a 43** (sem a B0.6, ~17 a 35) | |

**Quando:**
- **(a) O padrão:** a partir de 19/11 às 17:00, dentro da 1ª cota, que conta para os 100% do mesmo jeito. Ocupa as primeiras ~10 a 14
  h. Junto dela, a F1 e a B4 já começam do jeito de hoje e entram no 1º trem.
- **(b) Com o sim do dono (⚑ D1):** a partir de 17 ou 18/11, com a sobra DESTA semana, parando aos 97%. A semanal está em 74% e renova
  em 19/11 às 17:00, e o que não se gastar até lá se perde. Assim a semana dupla já nasce com a fábrica pronta e as filas cheias, e os
  200 pontos vão inteiros para a obra.

**O retorno:** a B0 custa ~10 a 20% da semana dupla. A economia esperada é maior: ~25 a 65 h de pista pesada e de 20 a 40% dos pontos
por obra. É estimativa, e o 1º lote mede.

## 5. O calendário

| quando | o que roda |
|---|---|
| até 18/11 | as decisões do dono (a seção 7) e a máquina (o dono); com o sim da D1, a B0 começa em 17 ou 18/11 |
| 19/11, 17:00 | o get_usage; a B0 (se ainda não estiver feita), a F0 com o loteamento e a AR0; a F1 e a B4 já rodando |
| 20 e 21/11 | o fecho em pacotes, de 4 a 6 ao mesmo tempo; um trem a cada ~6 h, cada um com o build e a rodada; a B4 ao lado |
| ~21 ou 22/11, de dia | o 1º 100%: a pausa segura e o reinício pelo dono |
| 22 a 25/11 | o resto do fecho, a base (B2a, B3, B2b, B1, B5) e a FA; a fila de reserva nos vãos; as pranchas do dia vão ao dono |
| até 26/11, 17:00 | o 2º 100%; o salvamento (o fsck, o bundle, a memória) |
| 26/11, 17:00 | a renovação natural; volta o teto de 75%, salvo nova palavra do dono |

## 6. Os riscos

- **A qualidade, com mais paralelo:** a lógica aprovada fica (a lista, a variação medida, as fotos, a autoauditoria). No fim do fecho
  vêm a FA e a revisão independente.
- **O 100% de madrugada:** o relógio (3.5) mira o dia, e o pior caso é esperar o dono acordar.
- **A fábrica nova com defeito:** o caminho de hoje fica de reserva, com a `vaga1` e a frente fazendo o próprio build. Se o trem ou a
  estação falharem, os pacotes voltam ao jeito da onda 4.
- **A memória e o disco:** a B0 mede os 22,7 GB e os 38 GB livres.
- **Gastar sem entregar:** o quadro põe os pontos de cada pacote contra o avanço dele. O pacote que gasta sem avançar para e volta ao
  integrador.
- **As pranchas para o dono:** são ~20 a 30 pacotes na semana.
  - Elas vão numa leva por dia, sem pressa (a regra dele: "eu mesmo volto depois e vejo as fotos").
  - As ressalvas dele viram pacotes de conserto, dentro da folga do plano (de 10 a 15%).
- **A régua:** a conta de M eq por ponto não fecha entre as medidas (de ~5 a ~8). O 1º lote mede pelo get_usage, e o calendário se
  refaz.

## 7. O que o dono decide

Cada decisão tem o padrão, que vale até a resposta.

| | a decisão | o padrão |
|---|---|---|
| D1 | usar a sobra desta semana (até 19/11, 17:00) na preparação, a partir de 17 ou 18/11, parando aos 97% | não: o teto de 75% vale até a renovação |
| D2 | o "um subagente do começo ao fim" vale por pacote, com o build inteiro e as fotos como serviços da fábrica (o trem e a estação) | sim |
| D3 | de 4 a 6 pacotes ao mesmo tempo (o plano dizia no máximo 2 frentes; a onda 4 rodou 3 e 4) | sim: começar com 4 e subir pela medida |
| D4 | o horário do reinício: o dono aperta o botão; em que horas ele pode | a meta do 1º 100% entre 09:00 e 22:00 |
| D5 | a máquina: na tomada, sem suspender, com o Windows Update pausado (só o dono muda); o disco: o dono libera espaço, ou o integrador lista o que pode sair, com a prova | o integrador lista; nada sai sem o sim |
| D6 | o M8 na 2ª cota: as perguntas que travam o mapa (P5, P9 a P11, P13 a P15, a parte das torres da P12, P19, P29, P30) vão ao dono antes de 19/11 | sim, em 18/11, cada uma com o padrão |
