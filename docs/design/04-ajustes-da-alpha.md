---
title: Os ajustes da Alpha — o que o dono pediu depois de jogar (22/11/2026)
atualizado: 26/11/2026
cobre: o que o dono pediu em 22/11/2026, depois de jogar a Alpha 0.2.0 pelo perfil da CurseForge (das 17:16 às 18:00): as respostas da Q46 à Q54, os 5 defeitos dos prints, o nascimento pela dificuldade, os assentamentos 30% maiores, o susto que mata no escuro, as tochas que apagam e o som aprovado; o começo da jogabilidade e da versão 0.2.1, com os padrões adotados (26/11/2026)
---

# Os ajustes da Alpha (22/11/2026)

> ⚑ Palavras do dono, ditadas por voz depois da 1ª partida dele na Alpha 0.2.0, pelo perfil da CurseForge (`docs/design/estudos/alpha-jogavel/guia-para-jogar.md`).
> O agente organiza; o que for ideia do agente entra marcado como **proposta do agente**. O escopo de cada item (a causa, o conserto, o
> custo) sai do workflow só de leitura `wf_a7047263-b7c`, de 22/11/2026, e vai ao dono antes de qualquer código.

## As respostas das perguntas (a Q46 à Q54)

As perguntas estão no `docs/design/estudos/alpha-jogavel/perguntas-ao-dono.md`. "No geral, a maior parte das perguntas respondidas vão ficar do jeito
que estão, com a única diferença da questão do recurso novo de a tocha se apagar."

| pergunta | a resposta | as palavras do dono |
|---|---|---|
| Q46 (a licença dos sons) | (a) | "deixa do jeito que está. Eu assumo risco." |
| Q47 (as noites) | (b) | "deixa do jeito que está." |
| Q48 (o loot dos baús trocados) | (a), os ~85% | "pode deixar do jeito que está também, com 85%, porque, querendo ou não, eu acabei de jogar e eu também entendi que está na medida certa." |
| Q49 (os outros mundos) | (b) | "a tela deve mostrar só o mundo do Devils Den"; confirmado às ~18:25 ("(b) Só o mundo Devils Den") |
| Q50 (o fogo na cena) | (b) | "letra B, a cena no fogo fica"; confirmado às ~18:25 ("(b) A cena no fogo volta"), junto das tochas que apagam (abaixo) |
| Q51 (ela sabe onde o senhor está?) | (a) | "ela nasce sabendo onde você está" |
| Q52 (a criatura longe, nos degraus) | (b) | "pode deixar como tá." |
| Q53 (o Baixo no notebook) | (a) | "fica como tá." |
| Q54 (a pele com o shader) | (a) | "pode deixar do jeito que tá." |

## Os 5 defeitos dos prints

"Tirando esses cinco ajustes, eu diria que, em termos de bugs e pontos a serem corrigidos em termos de conteúdo, seriam esses." Os prints
estão em `estudos/alpha-jogavel/ajustes-22-11/`; os originais, em PNG, na pasta `screenshots` do perfil da CurseForge.

1. **Os blocos do solo flutuando** (`1-flutuantes-17.30.43.webp`): "mostra alguns blocos do solo flutuando e isso precisa ser ajustado."
2. **A vila pequena no topo da montanha** (`2-vila-na-montanha-17.31.36.webp`): "duas casas, no que era para ser uma vila pequena, tentaram
   ser geradas no topo de uma montanha. Acabou dando esse resultado bizarro, que precisa ser tirado fora, porque, sério, é muito estranho
   você ver duas casas sozinhas geradas na beira de uma montanha. Não faz muito sentido."
3. **Os guard rails da pista** (`3-guard-rails-17.33.40.webp`): "eles são blocos que não se conectam. Eles são colocados na diagonal,
   assim como os trilhos dos trens, que a gente passou por um período de otimização em que ficam mais fluidos e se conectam. Eu queria ver
   a mesma coisa com esses guard rails."
4. **O extintor dentro da cadeira** (`4-extintor-na-cadeira-17.38.26.webp`): "um extintor de incêndio que está entrando dentro de uma
   cadeira e, do lado dessa cadeira, parece que tem outro objeto. Eu não sei se é parte da cadeira, isso. Eu acho que não, mas seria preciso
   colocar uma lógica dentro da geração dos blocos de decoração em que um objeto não pode entrar dentro do outro."
5. **O porta-malas levitando** (`5-porta-malas-17.42.09.webp`): "o porta-malas do carro fica literalmente levitando. Ele fica flutuando no
   ar e é uma cena muito bizarra. Isso aqui também precisa de um ajuste."

## A jogabilidade

### Onde o jogador nasce, pela dificuldade (o "ponto crítico")

"Meu, sério, foi muito chato, chato, o começo do jogo de verdade, porque eu praticamente fiquei andando dois dias seguidos até conseguir
encontrar uma cidade." "De verdade, eu quase desisti de jogar o jogo de tão tedioso que estava ter que andar por aqueles cenários sem nada."

- "Futuramente, quando as megalópoles lançarem", no modo fácil o jogador nasce no centro de uma megalópole.
- "Como elas não existem ainda, no modo fácil e no modo médio a pessoa vai spawnar numa cidade grande."
- "No modo difícil ela vai spawnar numa vila."
- "No modo hardcore ela vai spawnar no meio do nada, aleatoriamente, sem cidade, sem nada."

### Os assentamentos 30% maiores

"Sendo brutalmente sincero, cara, eu tive a sensação de que o mapa está meio vazio." "Fazer com que as cidades sejam pelo menos 30% maiores
do que elas são hoje, incluindo as vilas, cidades, cidades grandes, enfim, todas as cidades, qualquer tipo de assentamento humano no mapa.
Ele seja 30% maior, porque eu tive muito a sensação, cara, de que ele estava vazio, sabe? Muito vazio mesmo."

### O susto que mata no escuro

"Caso o cara fique no escuro ou andando durante a noite sem iluminação nenhuma e tiver uma criatura por perto, ela nem ataque ele. Ela deu
um jump scare, ou seja, assusta o jogador, e aí ele morra, né, com esse jump scare. Eu acho que seria interessante para adicionar na questão
do terror."

### As tochas que apagam

"Uma lógica em que as tochas apagam na chuva e apagam depois de algum tempo, quando você deixa elas colocadas no chão (porque eu estava
jogando aqui e percebi que, se você só colocar uma tocha, a criatura só foge, então não é tão interessante)." Junto, a Q50 (b): a cena no
fogo volta.

## As decisões de 22/11/2026, ~19:05 (depois do escopo)

O escopo de cada item (o workflow `wf_a7047263-b7c`, só leitura) está em `estudos/alpha-jogavel/ajustes-22-11/escopo.md`. Numa pergunta,
o dono decidiu:

- **"Só os 5 defeitos primeiro":** as frentes B1 a B5 começam agora (os pedidos em `estudos/alpha-jogavel/ajustes-22-11/pedidos/`). O
  nascer pela dificuldade, os assentamentos, o susto e as tochas vêm depois.
- **Os 30% na ÁREA** (o raio cresce ~14%).
- **O susto que mata vale desde a 1ª noite.**
- **"Pode alisar":** o conserto dos flutuantes alisa também os pináculos e os arcos de ~8% do mapa.

As outras escolhas menores seguem o padrão proposto no escopo, até o dono mudar.

## 26/11/2026: a jogabilidade e a versão 0.2.1

"Comece a jogabilidade e a versão 0.2.1" (o dono, 26/11/2026 ~19:15, depois do aviso de que os 5 defeitos estavam no main).

- **A versão 0.2.1** é o `mod_version` 0.2.1 sobre o main `208991b0`, com os 5 defeitos consertados. Ela sai do 33º expresso, e o jar e o
  zip de teste vão para o perfil da CurseForge.
- **As frentes J1 a J4** são o G1 a G4 do escopo; o "G" colide com as frentes dos gráficos da Alpha. Os pedidos estão em
  `estudos/alpha-jogavel/ajustes-22-11/pedidos/` (o `comum-jogabilidade.md` e os `J1.md` a `J4.md`).

Os padrões que o integrador adotou saem das propostas do escopo e valem até o dono mudar:

- **J1, o nascer:**
  - o Pacífico nasce como o Fácil;
  - dentro da cidade, um ponto sorteado numa calçada do miolo, e não o centro exato;
  - o Hardcore pela semente, de 2 a 10 km da origem e longe de tudo;
  - o lugar é escolhido uma vez, na criação do mundo.
- **J2, os assentamentos:**
  - a escala num construtor novo: os mesmos centros, só os discos crescem;
  - o metrô em ~38% e o aeroporto em ~20% ficam (os limiares pelo raio de antes);
  - o que cresce junto mantém a densidade de hoje, e a ruína ganha prédios;
  - a frequência e os sítios de fora ficam como estão;
  - o mundo novo, sem chave do mundo.
- **J3, o susto:**
  - o escuro é a luz de bloco ≤ 3 nos olhos, sem nada aceso nas mãos;
  - o perto é o alcance do aviso e do bote da caçada;
  - vale sempre que as condições batem;
  - a cena é no mundo, sem imagem 2D;
  - a mensagem é "%1$s morreu de medo no escuro.";
  - é igual em todas as dificuldades, com a regra de jogo `sustoNoEscuro` para desligar.
  - **Desde a 1ª noite** (a decisão do dono): o ensino da N1 também assusta no escuro, e os golpes dele seguem sem matar.
- **J4, as tochas:**
  - de 3 a 6 min por tocha posta;
  - a chuva apaga a tocha exposta;
  - o toco queimado fica e solta um graveto;
  - a tocha acesa arrancada vira graveto, com 3 s de perdão;
  - a chama baixa antes de apagar;
  - a tocha na mão fica como hoje;
  - a lanterna e a abóbora acesa queimam mais devagar;
  - a Q50 (b) com o +2 perto do fogo e o recuo do calor.

## O som: aprovado

"Falando da questão sonora, cara, está 10/10, nota máxima de verdade. A engenharia de som está muito bem feita, adiciona muito pro elemento
de terror e também para a ambientação. Gostei demais e está aprovada."
