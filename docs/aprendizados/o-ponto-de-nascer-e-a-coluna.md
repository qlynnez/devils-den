---
title: O ponto de nascer é a coluna, não o bloco: o jogo põe o jogador no 1º bloco de face cheia de cima para baixo
atualizado: 28/11/2026
forca: FORTE
tema: jogo
responde: "vamos mudar onde o jogador nasce" · "o jogador nasceu dentro da laje" · "nasceu no telhado" · "o spawn caiu longe do ponto" · "o jogador nasce olhando para a parede" · "quanto custa criar o mundo?"
---

## A regra
**O que o jogo faz.** O 1.20.1 não usa o y do ponto de nascer. O `ServerPlayer.fudgeSpawnLocation` sorteia uma coluna a até
`spawnRadius` blocos do ponto (o padrão é 10). Nela, o `PlayerRespawnLogic.getOverworldRespawnPos` parte do topo que segura o passo (o
`MOTION_BLOCKING`: o fio e a placa, que não seguram, ficam de fora) e desce até o 1º bloco com a FACE DE CIMA CHEIA; os pés vão em cima
dele. A laje de baixo não tem a face cheia: os pés caem DENTRO dela. O 1º olhar é sempre o sul (o fudge zera o yaw).

**O que se faz para o jogador nascer onde a conta quer:**
- escolha uma coluna cujo topo que segura o passo tenha a face de cima cheia (nunca a laje);
- ponha a regra `spawnRadius` em 0 (com 10, o jogo espalha o jogador e o põe no topo de outra coluna: o telhado, o poste);
- vire o olhar só depois que ele entra (o `ServerPlayConnectionEvents.JOIN`).

A J1 exige mais que o jogo, de propósito: nada acima dos pés (o céu à vista: o fio acima também recusa a coluna), os 3 blocos debaixo do
apoio cheios e a altura da conta ([[../arquitetura/06-o-chao-do-mundo]], "Onde o jogador nasce").

## O que foi medido
- **26 a 28/11/2026, a frente J1 (onde o jogador nasce, pela dificuldade):** nos 12 mundos novos da rodada `j1-*`, com o ponto numa
  coluna de apoio cheio e o `spawnRadius` 0, o jogador entrou exatamente no bloco do ponto, nas duas sementes. Nos 2 mundos de hoje (o
  `spawnRadius` 10), ele entrou a 3 e a 12 blocos do ponto do `level.dat`.
- **A calçada da cidade:** com a laje de cima (a `LAJE_DE_CALCADA`, meio bloco), o 1º bloco de face cheia é a calçada de baixo, e os pés
  cairiam dentro da laje. A conta da J1 recusa essa coluna antes de gerar qualquer chunk (o `Leito.topoDaCalcada` não inteiro). Sobram a
  calçada sem a laje e a de meio bloco; na metrópole, os 6 candidatos de cada semente tiveram coluna (o `OndeONascerTest`).
- **O 1º olhar:** olhar direto para o centro da metrópole encostou a câmera na fachada a 2 blocos (a semente do dono, o Normal, yaw 19).
  Ao longo da rua, o 1º olhar mostra a rua e os prédios dos dois lados.
- **O tempo:** o "Time elapsed" do jogo mede só os 441 chunks DEPOIS do ponto escolhido. O caminho do próprio jogo antes dele (o clima
  e a geração dos chunks da espiral perto da origem) levou 13 a 15 s (a máquina sozinha, 28/11/2026). O tempo de criar o mundo se mede do
  "criando o mundo" ao jogador entrar.

## Como usar
- **Mudar onde se nasce** (a megalópole do Fácil, o renascer, a cama): escolha a COLUNA pela regra do jogo (o apoio cheio no topo, nada
  acima), confira no mundo gerado (o `LugarSeguro`) e ponha o `spawnRadius` 0.
- **"Nasceu dentro da laje" ou "no telhado":** confira o `spawnRadius` e o topo da coluna antes de mexer na conta do ponto.
- **Medir o custo de criar o mundo:** do "criando o mundo" ao "joined the game", com a máquina sozinha; nunca só o "Time elapsed".

## Os limites
- Medido nas duas sementes da J1 e no mundo de mentira do teste. O modo Aventura não espalha (o fudge põe o jogador no ponto e sobe até
  caber); o Devils Den não usa esse modo.

## De onde veio
O `NascerPelaDificuldadeMixin` e o pacote `nascer` das Ruínas · [[../arquitetura/06-o-chao-do-mundo]], "Onde o jogador nasce" ·
[[getheight-do-chunk-ja-e-o-topo]] · [[a-conta-nao-e-o-mundo]] · a lista da J1 em
`docs/design/estudos/alpha-jogavel/ajustes-22-11/lista-j1.md`
