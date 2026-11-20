# A crítica do terror: o plano da Alpha jogável do lado de quem joga

atualizado: 19/11/2026
cobre: a crítica independente do rascunho do plano da Alpha (19/11/2026) pelo design de jogo e pelo terror — o medo na 1ª e na 10ª noite, o ritmo do diretor, as trapaças (o pilar, a caixa de blocos, a luz, o veículo, o buraco, sair e voltar, o Pacífico, o F3), o atordoamento e a volta, o loot contra o medo, o tédio sem dormir, a variedade percebida, o som, a morte e o renascer — com a gravidade, o lugar no plano, a correção com números, o custo e as perguntas novas ao dono

> Crítico independente da frota de planejamento, só leitura (o único arquivo escrito é este). **FATO** = lido no código do jogo 1.20.1
> (`python lab/fonte_mc.py`; os caminhos curtos, como `Mob.java:677`, são do jogo ou da Fabric API 0.92.12), no jar do jogo, no projeto
> ou na memória. **PROPOSTA** = do crítico, para o dono decidir; nenhum número de PROPOSTA foi medido, e o medido no jogo vale
> ([[medido-no-jogo-vale]]). As leituras da lore vão marcadas "leitura do crítico": a lore é do dono e não muda. `plano:NN` é
> `docs/design/estudos/alpha-jogavel/plano-rascunho.md:NN`; `pedido:NN` é `docs/design/03-alpha-jogavel.md:NN`.

## 0. O veredito em uma página

**O que o plano acerta, e fica:** a noite pelo relógio e não pelo `isNight()` (a trovoada); nunca nascer à vista nem a < 16 blocos; o
aviso ≥ 5 s antes do contato; sair do chão em 3 a 7 s sem tomar dano; o diretor de dois níveis (Left 4 Dead, Alien: Isolation) com o
bastidor depois do pico; o "não morre" pelo piso no `setHealth`, com o `/kill` removendo; os degraus do atordoamento com a imunidade e o
−25% contra o isqueiro em série; o `canRide` falso; a memória anti-repetição por jogador; nenhum susto de tela (Q21); as legendas vagas;
sem música de perseguição; os parâmetros num arquivo de dados (o ajuste vira uma linha).

**O que quebra.** O plano desenha a criatura e o diretor, mas não desenha a noite como jogo. Como está escrito, um jogador de Minecraft
sobrevive a TODA noite, desde a 1ª, por quatro caminhos sem custo:
1. tapar o vão da porta e as janelas com qualquer bloco duro (o mundo gera a porta como ar, `Arquiteto.java:631-639`; ela "nunca" quebra
   os blocos duros, Q15);
2. ficar a 4-6 blocos de uma fogueira acesa, que nunca apaga (`CampfireBlock.java:182`), ou de um lago de lava;
3. encará-la com a tocha na mão ou com o escudo até o medidor de presença recolhê-la (20 a 40 s, `plano:1029-1030`);
4. trocar para o Pacífico no menu, no meio da caçada (`Mob.java:677-678`).

E mais: o escuro não esconde o jogador (o "ver" do jogo ignora a luz, `LivingEntity.java:838-865`) e a luz não o entrega; o objetivo
("sobreviver às noites") não aparece na tela; na 1ª noite, metade dos jogadores não vê nada e a maioria não tem como fazer luz; a cama do
jogo não se fabrica (a lã e o barbante só vinham do loot, que a leitura estrita tira), então toda morte manda ao ponto do mundo, a ~1 km,
com o inventário sumindo em 5 min no escuro; e o medo é calibrado por um jogador imune e parado, com a única noite humana no fim (24/11),
sem tempo para mudar o desenho.

**O esperado, se nada mudar:** o medo dura 1 a 2 noites. Da 3ª em diante, a noite são 9 minutos de espera numa caixa (45% do tempo de
jogo, 1.3), e a variedade cara das criaturas (V1 e V2, ~105 M eq) passa no escuro como "uma mancha preta".

**As 7 correções que mais rendem medo por custo (PROPOSTA; quase tudo regra, quase nada de arte):**
1. **O abrigo custa:** ela rói os blocos que o JOGADOR pôs (nunca os gerados), com o tempo pela dureza, a rachadura e o som; a fogueira
   queima lenha (3 a 6 min por tora). A noite dentro do abrigo vira defesa, como no Darkwood (A1, A2).
2. **A percepção:** o escuro esconde quem fica quieto; a luz na mão protege de perto e entrega de longe; ela ouve pelas vibrações do jogo
   (agachar silencia os passos; abrir contêiner, comer e pôr bloco fazem barulho) (A3).
3. **Encarar não encerra a caçada:** a luz protege só no cone do olhar (ela flanqueia); o bote desarma o escudo; o medidor de presença
   não conta enquanto ela recua (A4).
4. **O laço visível:** "Noite N" no crepúsculo, "Noite N sobrevivida — recorde M" no amanhecer, as conquistas que ensinam as regras, a
   mensagem de morte (A5).
5. **A 1ª noite garantida:** a revelação no crepúsculo e uma caçada curta de ensino em 100% das N1, não em 50% (A6).
6. **A morte com renascer:** as camas da decoração marcam o renascer (sem dormir); o que cai de noite dura até o dia; depois de pegar o
   jogador, ela vai embora (A7).
7. **O medo se mede jogando:** o dono num mundo novo, do zero, 3 noites (~1 h), até 22/11, com 3 notas por noite; um jogador sintético que
   foge no lugar do imune parado; a navegação medida nos interiores densos (A8).

**O custo (estimativa do crítico, 6):** +60 a +95 M eq sobre o alvo de 970 (+6 a 10%), quase tudo na V4 e na V5; nenhum build a mais por
si (vai nos trens); ~2 a 3 h do dono nas duas noites humanas.

## 1. A régua

### 1.1 O que o dono pediu do medo (FATO)

- "o jogador, ele tem que ter medo da noite" (`pedido:39`); "Essa criatura não pode ser facilmente eliminada" (`pedido:39-40`); "caçam o
  jogador ali para dificultar um pouco mais a sobrevivência" (`pedido:57-58`); "O objetivo do jogador nessa versão alfa é sobreviver às
  noites" (`pedido:81-82`); "mesmo que existam camas dentro do jogo, eu quero que ele não seja capaz de dormir" (`pedido:35-36`).
- O conceito do Devils Den, nas palavras do dono no pedido da legenda de 22/10/2026: fazer com que você "jamais se sinta confortável ou
  seguro" (`docs/video/trailer-02-decoracoes.md:237`).
- A lore: as criaturas "não vai[o] parar até isso conseguir te infectar" (`docs/lore/02-o-virus-noturno.md:40-41`); "O único objetivo delas
  é [...] conseguir mais material biológico" (`:36-37`); o vírus "consegue [...] consumir recursos ali para crescer e se expandir"
  (`pedido:50-51`, o dono).

### 1.2 Os seis testes (PROPOSTA de régua, das referências que a própria frota juntou)

1. **Incerteza:** nenhum estado do jogador é seguro com certeza; a ansiedade vem da incerteza sobre a chance, a hora e a forma da ameaça
   (Grupe e Nitschke, `pesquisa-terror.md:388-389`).
2. **Risco:** a morte custa algo, sem custar a partida inteira (Frictional, lição 1; a espiral, `pesquisa-terror.md:489`).
3. **Contrajogo com custo:** sempre há resposta (luz, fogo, fuga, abrigo), e nenhuma é absoluta e barata ("o jogador trabalha contra
   você", `pesquisa-terror.md:254-256`).
4. **Legibilidade:** o jogador aprende as regras (não morre; fogo, calor e luz) sem tutorial, e o objetivo é visível.
5. **Variedade percebida:** o hábito é do estímulo (Rankin, `pesquisa-terror.md:381-384`): a novidade que conta é a que chega aos olhos e
   aos ouvidos no escuro, não a do arquivo.
6. **O tempo da noite:** sem dormir, a noite tem de ter o que fazer.

### 1.3 A conta do tempo (FATO, aritmética sobre os números da frota)

- A noite de céu limpo vai de 12.542 a 23.459 (10.919 ticks, **9,1 min**, `pesquisa-terror.md:77`); o dia, o resto (13.081 ticks, ~10,9
  min). **A noite é ~45% do tempo de jogo.** A 1ª noite chega ~10 min 27 s depois de nascer (`levantamento-entidades.md:122`).
- Sem dormir, em 1 hora de jogo o jogador passa ~27 min de noite. Se a noite for espera, quase metade da Alpha é espera.

## 2. Os problemas

| id | gravidade | onde no plano | o problema em uma linha |
|---|---|---|---|
| A1 | alta | 1.2 (`plano:211-212`); 2.1 a IA (`:329-334`); V4 #1 e #5 (`:989-1003`); Q15 (`:1628`) | um bloco duro no vão da porta vence toda noite |
| A2 | alta | 1.2 (`:211`); 2.1 as fraquezas (`:364-366`); V4 #4 (`:997-999`); Q10 (`:1623`) | a fogueira e a lava são abrigos eternos; o "apagar a fogueira" da N5 é inalcançável |
| A3 | alta | 2.1 o diretor (`:344-346`); V4 #1 (`:987-988`); 1.2 a luz (`:212`) | a percepção não está desenhada: o escuro não esconde, a luz não entrega |
| A4 | alta | 1.2 (`:212`); V5 #1 (`:1029-1030`); L0 o escudo (`:1109`); Q12, Q29 | encarar com a tocha ou o escudo encerra toda caçada sem custo |
| A5 | alta | 0.1 (`:46-64`); V0 #7 (`:850-851`); V5 #9 (`:1043-1044`) | o objetivo e as regras não aparecem no jogo |
| A6 | alta | 1.2 (`:207`); Q11 (`:1624`), Q24 (`:1637`), Q28 (`:1646`) | a 1ª noite pode não mostrar nada, e a maioria não tem luz |
| A7 | alta | 1.2 (`:213`); V0 #7; V5 #7 (`:1040`); Q19 (`:1632`), Q20 | a cama do jogo não se fabrica: a morte manda a ~1 km e o inventário some em 5 min |
| A8 | alta | E1 #2 (`:798-799`); V5 #10 (`:1045-1047`); AA #4 (`:1476-1478`); Q26 (`:1639`) | o medo se mede tarde e com o jogador errado |
| A9 | alta | V2 #1 a #7 (`:922-937`); V6 #1 (`:1073`); V5 #3 (`:1034`) | a variedade cara não chega aos olhos no escuro; falta a variedade de comportamento |
| M1 | média | 1.2 (`:207`); 2.2 o equilíbrio (`:480-487`); Q22 (`:1635`) | a 10ª noite: a escalada para na 8ª e o jogador vira tanque |
| M2 | média | 1.2 o Pacífico (`:227`); Q18 (`:1631`) | trocar para o Pacífico apaga a criatura na hora |
| M3 | média | V0 #1 (`:837`); 2.1 (`:280-281`) | o F3 é radar e o F3+B atravessa paredes |
| M4 | média | 2.4 os degraus (`:580-590`); G1 #4 (`:1353`); Q47, Q54 | o degrau gráfico muda o terror e vira botão de dificuldade |
| M5 | média | 2.1 (`:331-334`); V4 #1 (`:989-991`); V5 #3 (`:1034`); Q15 | as regras das portas e do vidro se contradizem |
| M6 | média | V5 #3 (`:1034`) | o vulto que "some" à vista é teleporte |
| M7 | média | 1.2 (`:223`); Q44 (`:1667`); S2 #2 (`:1291`); V6 #4-#5 (`:1081-1084`); Q53 | a música do jogo à noite, o vento que vira radar, a voz que lê como Warden |
| M8 | média | 2.1 a caixa (`:283-285`); Q5 (`:1618`); V4 provas (`:1007-1009`) | o corpo atravessa as paredes e a navegação nos destroços não é testada |
| M9 | média | L0 #1 (`:1111`); Q28-Q30 | a espada com Aspecto Flamejante caiu sem pergunta |
| B1 | baixa | V0 #1 (`:836-838`) | sem resistência ao recuo e sem o degrau alto |
| B2 | baixa | 2.1 os degraus (`:356-358`); V3, V4 | faltam os avisos de ritmo (o levantar, o golpe sem efeito, o bote) |
| B3 | baixa | 1.3 o fogo (`:240`); V4 | o fogo do jogador espalha na madeira morta das ruínas |
| B4 | baixa | 2.1 a janela (`:390`); S2 | o crepúsculo sem aviso e a tempestade sem papel |
| B5 | baixa | V5 #1 (`:1030`) | o grupo divide um medidor: 4 jogadores, 1 caçada |
| B6 | baixa | V5; P1 | a noite passada fora do jogo, no criativo ou com comandos conta |

### A1 — O abrigo garantido: um bloco no vão da porta vence toda noite (alta)

- **FATO:**
  - O mundo gera a porta da frente como AR, de 1 ou 2 de largura (`mods/ruinas/src/main/java/com/devilsden/ruinas/cidade/Arquiteto.java:631-639`),
    e a janela inteira e suja, quebrada ou sem nada (`:641`). Nenhum código nosso põe porta, cama ou luz do jogo (nenhum `Blocks.*` delas
    nos mods; nenhum `.nbt`).
  - O padrão da Q15: ela quebra "só a porta de madeira (da 5ª noite) e o vidro; nunca os blocos duros nem o que o mundo gerou" (`plano:1628`).
    O buraco: "atravessa o chão mole [...]; o bloco duro não"; o pilar: "se não alcança, espera no escuro, embaixo" (`plano:1000-1001`).
  - A cidade é asfalto, calçada e concreto; o Ermo, pedra (47%) e rocha destruída (32%) (`levantamento-entidades.md:423-425`).
- **O problema:** a 1ª coisa que todo jogador de Minecraft faz na 1ª noite é se fechar. Com o plano, um cômodo com o vão da porta e as
  janelas tapados por qualquer bloco duro (2 a 6 blocos) é 100% seguro em toda noite, para sempre; a caçada arranha por fora até o teto de
  90 s e vai ao bastidor. O mesmo vale para o buraco cavado na pedra e o pilar contra a que não escala. Isso contradiz o "jamais se sinta
  confortável ou seguro" do dono e o "não vai parar até [...] te infectar" da lore, e transforma a noite em espera (A tempo: 1.3).
- **A correção (PROPOSTA):**
  - **Ela rói o que o jogador pôs.** As posições dos blocos que o JOGADOR pôs ficam num anexo do chunk (a API que o plano já usa no
    "vasculhar", `AttachmentRegistry.createPersistent`), gravadas por um mixin no `BlockItem.place` (`BlockItem.java:55`) e apagadas no
    `PlayerBlockBreakEvents.AFTER` (`PlayerBlockBreakEvents.java:58`). Ela só rói essas posições; o que o mundo gerou continua intocável (o
    produto fica a salvo).
  - **O tempo pela dureza do bloco** (`getDestroySpeed`; FATO, as durezas do jogo em `Blocks.java`: terra e areia 0,5, cascalho 0,6, vidro
    0,3, lã 0,8, pedra 1,5, concreto 1,8, pedregulho, tijolo e tábua 2,0, ardósia 3,0, bloco de ferro 5,0, obsidiana 50): < 1 (terra, areia,
    cascalho, vidro, lã) 4 a 8 s; 1 a 2,5 (pedra, pedregulho, tijolo, concreto, tábua) 15 a 30 s; 2,5 a 10 (ardósia, ferro) 45 a 90 s; ≥ 10
    (a obsidiana) nunca, o abrigo caro de fim de jogo. Um bloco por vez.
  - **Na N1 ela só arranha e bate** (ensina que ela está lá fora); da N2 em diante, rói pela tabela.
  - **O aviso:** a rachadura do jogo (`ServerLevel.destroyBlockProgress`, `ServerLevel.java:900`) visível dos dois lados e o estalo molhado a
    16 blocos, desde o 1º segundo.
  - **A defesa ativa:** a luz na mão ou o fogo NA BRECHA a fazem recuar e trocar de parede; a espada a atordoa 4 a 8 s; o jogador tapa de
    novo. A luz parada (a tocha na parede de dentro) não para o roer: senão a caixa iluminada vira o novo abrigo grátis.
  - O pilar de blocos postos cai pela base; o tampão do buraco na pedra é posto, logo é roído. Uma regra só responde à caixa, ao pilar e ao
    buraco.
- **Por quê:** é o modelo do Darkwood (a noite no abrigo é o jogo, `pesquisa-terror.md:229-232`) e do "Don't Go Out" ("7+ a porta não
  segura", `pesquisa-terror.md:136`), com o limite que protege o mundo gerado. A noite ganha o que fazer: ouvir, correr à brecha, tapar,
  alimentar o fogo.
- **A prova:** GameTest (um cômodo 3×3×3 de pedregulho posto: a brecha em 15 a 30 s; o bloco gerado nunca; a tocha na brecha a faz trocar de
  parede); JUnit (o anexo grava o posto e apaga o quebrado); a noite medida (o CSV com "brecha aberta em X s").

### A2 — O calor sem custo: a fogueira e a lava viram abrigos eternos (alta)

- **FATO:**
  - A fogueira do jogo nunca apaga sozinha (`CampfireBlock.java:182`, `plano:211`); a receita é 3 gravetos, 1 carvão e 3 toras (jar
    `data/minecraft/recipes/campfire.json`).
  - O plano: o calor "repele num raio de 4 a 6 blocos" e "Da 5ª noite, ela pode apagar a tocha e a fogueira no caminho" (`plano:364-366`,
    `:997-999`). Ela não chega a < 4-6 blocos de uma fogueira acesa: a regra de apagar a fogueira é inalcançável.
  - Há lava na superfície do Ermo (`ermo_de_pedra.json:43-47`, citado em `pesquisa-terror.md:63`) e magma no vulcânico (`ermo.json:532`); o
    fogo sobre o magma não apaga nunca (`FireBlock.java:153`, a etiqueta `infiniburn`). A lore deixa os vulcões como "as áreas mais seguras
    contra o vírus" para "outro momento" (`docs/lore/02-o-virus-noturno.md:43-47`). O mundo Devils Den usa o tipo de dimensão do mundo
    normal (nenhum `dimension_type` próprio nos mods), cuja etiqueta é a pedra do Nether e o bloco de magma (jar
    `data/minecraft/tags/blocks/infiniburn_overworld.json`).
  - A própria pesquisa avisou: "A fogueira do jogo e a lava viram abrigos infinitos se o calor repelir sem custo" (`pesquisa-terror.md:484-485`).
- **O problema:** uma fogueira no abrigo é uma bolha de 4 a 6 blocos da N1 à N∞; um lago de lava, idem, de graça. E o padrão da Q10
  ("sim" à lava e ao magma) adianta, sem o dono, a ideia dele dos vulcões como abrigo.
- **A correção (PROPOSTA):**
  - **A fogueira queima lenha:** acesa, 3 a 6 min; o clique com tora, carvão ou tábua soma 2 a 4 min (teto de 12 a 15 min guardados);
    acabou, o `LIT` vira falso (o estado do jogo). Um mixin pequeno no mod das criaturas. A lenha da Floresta Morta vira o combustível da
    noite: o trabalho do dia (Don't Starve, Darkwood, `pesquisa-terror.md:229-242`).
  - **O raio de 4 a 6 blocos só vem do calor que o jogador acende e alimenta** (a fogueira com lenha). O fogo no chão, a lava e o magma
    ferem no contato e ela não pisa (o custo no caminho), mas sem raio: os vulcões ficam para o "outro momento" do dono.
  - **Sai "apagar a fogueira"**; fica "apagar a tocha e a lanterna paradas" no caminho, da N5, com o som antes.
- **A prova:** GameTest (a fogueira apaga em X s sem lenha; ela chega à parede depois; o lago de lava não faz bolha).

### A3 — A percepção não está desenhada: o escuro não esconde e a luz não entrega (alta)

- **FATO:**
  - O "ver" do jogo ignora a luz: `getVisibilityPercent` só olha o agachar (× 0,8), a invisibilidade e as cabeças de mob
    (`LivingEntity.java:838-865`). Com o alvo do jogo e o alcance de 48 (`plano:837`), o jogador no breu a 40 blocos é visto como ao meio-dia.
  - O contrapeso da pesquisa, "a luz carregada a céu aberto é vista de 48 a 64 blocos" (`pesquisa-terror.md:285`), não entrou no plano
    (`plano:212` só tem o recuo).
  - O jogo já tem a escuta que o jogador conhece (o Warden e o sculk): agachado, os passos, o pouso, o nado e o tiro não vibram
    (`VibrationSystem.java:387-393`; a etiqueta em `GameEventTagsProvider.java:69-70`; o agachar é o `isShiftKeyDown`, `Entity.java:2099-2100`);
    abrir e fechar contêiner, comer, pôr e quebrar bloco e o dano vibram (`GameEventTagsProvider.java:20-53`).
- **O problema:** "a luz protege, o escuro caça" vira regra de um lado só. Sem os sentidos, o jogador não tem o verbo central do terror
  (esconder-se), não tem o dilema (levar a luz ou ficar no escuro), e a criatura "sabe" onde ele está — a regra que o jogador descobre que
  quebra mata o medo (Frictional, lição 6, `pesquisa-terror.md:254-256`).
- **A correção (PROPOSTA; faixas de partida):**
  - **A visão pela luz no jogador:** escuro (luz de bloco ≤ 3 nos olhos, sem luz na mão) 8 blocos andando e 4 agachado; penumbra (4 a 7) 16
    a 24; claro (≥ 8) ou luz na mão 48 a 64 (a luz entrega); sempre a ≤ 3. O diretor "aponta" um ponto ao acaso a 12-24 blocos do jogador,
    nunca o bloco.
  - **A audição pelas vibrações do jogo** (um ouvinte `VibrationSystem` como o do Warden), com o raio pelo evento: andar ~12, correr ~24,
    agachado 0, pousar 12, pôr ou quebrar bloco 16, contêiner de metal 16 e de madeira ou tecido 6 a 8 (o material da S0), comer 6, a luta 24.
    De dia não há criatura: saquear nunca é punido; de noite, abrir o armário de aço às 3 h é uma escolha.
  - **O dilema:** com luz, seguro de perto e visto de longe; no escuro, escondido se quieto e indefeso se achado.
- **A prova:** GameTest (agachado no escuro a 10 blocos atrás dela: não acha; com a tocha na mão: acha; o armário de metal a 14 blocos a
  atrai, a gaveta de madeira não).

### A4 — Encarar encerra a caçada: a tocha, o escudo e o medidor de presença (alta)

- **FATO:**
  - O escudo bloqueia 100% do golpe que vem da metade da frente (`LivingEntity.java:1255-1275`); o jogo só desarma o escudo de quem bate de
    machado, 25% (`Mob.java:1380-1388`); `Player.disableShield(true)` é público e põe o escudo 5 s fora (`Player.java:1264-1275`). O
    escudo está no loot da Alpha (`plano:1109`) e se faz com 6 tábuas e 1 barra de ferro (jar `shield.json`).
  - A luz na mão: "recuar 1 a 2 s e guardar 4 a 6 blocos" (`plano:212`).
  - O medidor de presença: "20 a 40 s a < 12 blocos e à vista recolhem a criatura mesmo sem pico" (`plano:1029-1030`).
- **O problema:** quem a encara com a tocha (ela guarda 4-6 blocos) ou com o escudo (os golpes bloqueados) a mantém a < 12 blocos e à
  vista: em 20 a 40 s o diretor a recolhe, sem o jogador perder nada. Dois itens baratos encerram toda caçada; a comunidade acha na 2ª
  noite. O medidor (certo contra a presença demais, a crítica ao Alien) premia o jogador parado.
- **A correção (PROPOSTA):**
  - A luz na mão afasta só no cone do olhar (±35°) e a ≤ 8 blocos; fora do cone, ela circula a 4-6 blocos para as costas e ataca (o
    flanco). Da N5, a "+1 espreitando" (Q16) é a que flanqueia.
  - O bote (7 a 7,5 blocos/s por 1 a 1,5 s) vem depois de um aviso de 0,6 a 1,0 s (o giro da cabeça e o "achou você") e, se bate no
    escudo, chama `disableShield(true)`: 5 s sem escudo (a regra do machado, que o jogador já conhece).
  - O medidor de presença conta só o tempo a < 12 blocos, à vista E sem estar recuando; o próprio recuo a manda quebrar a vista e voltar
    por outro lado (o Alien contra o lança-chamas, `pesquisa-terror.md:180-181`).
- **A prova:** GameTest (o jogador encarando com a tocha é flanqueado em ≤ 15 s; o bote desarma o escudo; a caçada não acaba pelo medidor
  enquanto ela recua).

### A5 — O objetivo e as regras não aparecem no jogo (alta)

- **FATO:** o plano não tem a contagem das noites para o jogador, nem o recorde, nem a marca do crepúsculo e do amanhecer na tela, nem as
  conquistas, nem a mensagem de morte nossa (busca no plano: nenhuma ocorrência de "sobrevivida", "recorde", "conquista", "contador"). A
  pesquisa propôs "a marca 'noite 4 sobrevivida'" (`pesquisa-terror.md:326-327`); não entrou. O jogo da 1.20.1 tem o tipo de dano em
  dados, com a mensagem própria (jar `data/minecraft/damage_type/mob_attack.json`: `"message_id":"mob"`).
- **O problema:** o único objetivo da Alpha (`pedido:81-82`) é invisível: o jogador não sabe em que noite está nem que sobreviver conta. E
  as regras (ela não morre; fogo, calor, luz, sol) não têm canal: o jogador novo bate até morrer (4 a 7 golpes dela o matam sem armadura,
  `plano:401`) e não entende por quê.
- **A correção (PROPOSTA):**
  - **O ritual:** às 13.000, o título curto "Noite N"; às 23.459, "Noite N sobrevivida" com "recorde: M" embaixo (a maior sequência sem
    morrer, por jogador, no estado do diretor). A morte zera a sequência.
  - **As conquistas** (JSON, a aba do jogo), uma árvore "Devils Den": "A primeira noite"; "Ela voltou" (o 1º atordoamento: ensina "não
    morre"); "A luz" (o 1º recuo); "O fogo" (o 1º atordoamento pelo fogo); "No escuro" (sobreviver a uma caçada sem luz); "Noite 7";
    "Noite 30". O aviso ensina sem tutorial e continua vago.
  - **A mensagem de morte** por um tipo de dano nosso: por exemplo, "%1$s foi alcançado. Ela não morre: o fogo e a luz a afastam."
    (o texto é PROPOSTA; o dono troca).
  - A página (P0) diz "sobreviva o máximo de noites".
- **A prova:** o título nas bordas no CSV da noite; a conquista "Ela voltou" num GameTest.

### A6 — A 1ª noite pode não mostrar nada, e a maioria não terá luz (alta)

- **FATO:**
  - N1: "uma caçada curta (20 a 40 s) em ~50%" (`plano:207`).
  - A tocha é graveto + carvão (jar `torch.json`); não há carvão mineral ([[sem-minerios-por-enquanto]]); o carvão vegetal sai do tronco
    morto na fornalha, e o tronco morto só existe na Floresta Morta, 14,3% da área (`levantamento-entidades.md:163-165`, `:419`). O loot
    estrito tira a tocha, a vela, o isqueiro e o carvão (Q28, `plano:1646`). As cidades não têm nenhuma luz de bloco à noite
    (`levantamento-entidades.md:151-155`). A vila mais perto fica a ~1 km, pela conta (`levantamento-entidades.md:436-438`).
  - A criatura é quase preta (sRGB 18 a 39, `plano:303`); o vulto a 24-64 blocos, numa cidade sem luz, não tem nada atrás que recorte a
    silhueta.
- **O problema:** os primeiros 20 minutos decidem se o jogador (e quem grava vídeo) fica. Em metade das N1, só sinais que ele talvez não
  note e vultos que ele não vê; na outra metade, uma caçada sem luz nem fogo (as duas fraquezas fora de alcance): fuga pura ou morte, sem
  aprender a regra.
- **A correção (PROPOSTA):**
  - **N1 em 100%, em dois tempos.** (1) A revelação no crepúsculo (12.600 a 13.200, a única exceção ao "nada antes de 13.000"): uma
    criatura sai do chão mole a 32-48 blocos, contra o céu ainda vermelho, olha e rasteja para o escuro, sem caçada. (2) Entre 180 e 360 s,
    a caçada de ensino, de 15 a 25 s, que acaba quando o jogador quebra a vista (≥ 4 s a ≥ 12 blocos) ou pelo tempo, com o golpe de 2 a 3
    (só na N1). A N2 com ~70%, e daí o plano.
  - **A luz da 1ª noite, uma das três (o dono escolhe):** (a) um kit inicial na 1ª vez que o jogador nasce (4 tochas e 2 pães; não é loot);
    (b) o nascer na beira de uma ruína ou da Floresta Morta (Q24); (c) a tocha na cozinha (a "lanterna" da lore), fora da leitura estrita
    (a Q28 de novo, com esta consequência).
- **A prova:** a noite humana do zero (A8); o CSV da N1 com a revelação e a caçada de ensino em 100%.

### A7 — A morte sem renascer (alta)

- **FATO:**
  - A cama do jogo pede 3 lãs brancas e 3 tábuas; a lã, 4 barbantes (jar `white_bed.json`, `white_wool_from_string.json`). No projeto, a lã
    e o barbante só existem nas tabelas de loot de hoje (13 tabelas: a lã em 5 ocorrências, o barbante em 12; por exemplo
    `mods/ruinas/src/main/resources/data/devilsden_ruinas/loot_tables/chests/casa.json:169`); nenhuma estrutura põe cama, lã, tapete ou
    teia do jogo; não há ovelha nem aranha ([[sem-mobs-comuns]]). Com o loot estrito (Q28), **nenhuma cama do jogo pode existir**: o padrão
    da Q19 ("a cama marca o ponto", `plano:1632`) não faz nada, e toda morte renasce no ponto do mundo.
  - O item no chão some em 6.000 ticks, 5 min (`ItemEntity.java:34`, `:158`); a noite dura 9,1 min; a criatura que matou continua ali (ela
    "volta a mesma").
  - A decoração tem camas próprias (`CAMA_DE_SOLTEIRO`, `BELICHE`, `CAMA_HOSPITALAR`, `COLCHAO_NO_CHAO`, `MACA`...), e o jogo aceita o
    renascer "forçado" num ponto livre qualquer (`Player.java:1346-1370`, o caminho do `/spawnpoint`). O jogo tem o tempo de vida estendido
    do item (`ItemEntity.setExtendedLifetime`, `:409-411`: 10 min).
- **O problema:** morrer de noite é perder tudo (5 min, no escuro, com ela ali) e andar ~1 km de volta. O terror pede que a morte custe, não
  que custe a partida; é o abandono. A graça de 20 a 40 s (`plano:1040`) não toca nisso.
- **A correção (PROPOSTA):**
  - **As camas da decoração marcam o renascer** (o "mesmo que existam camas dentro do jogo" do dono, `pedido:35`): o clique grava o ponto
    forçado no bloco livre ao lado, com "Você vai acordar aqui" e a recusa do sono ("Não dá para dormir. A noite tem de passar.", textos de
    PROPOSTA). Escolher uma casa, o hospital ou o presídio como base ganha sentido.
  - **O que cai de noite dura até o dia:** `setExtendedLifetime` nos itens da morte noturna; a corrida até o corpo acontece no amanhecer.
  - **Depois de pegar o jogador, ela vai embora** (leitura do crítico da lore: "não vai parar até [...] te infectar"): se enterra, e aquele
    jogador só tem sinais até o amanhecer. A noite seguinte um nível abaixo (o plano) continua.
- **A prova:** GameTest (a cama da decoração marca; o renascer ali; os itens ainda no chão 8 min depois).

### A8 — O medo se mede tarde e com o jogador errado (alta)

- **FATO:**
  - As noites medidas usam "o jogador em sobrevivência e imune" (`plano:1045-1046`), com "a resistência no máximo" (`plano:798-799`); o
    roteiro não move o jogador (os passos de `Roteiro.java:38-48`, `plano:790-791`).
  - A intensidade sobe +2 por ponto de vida perdido, +15 no quase-golpe, +10 ao vê-la a < 16, +1/s (`plano:1028-1029`). Com o jogador
    imune e parado, só sobem o +1/s e o +10: toda caçada acaba em ~60 s ou pelo medidor de presença. A duração da caçada, a morte e a volta
    no CSV são artefatos do teste.
  - O único veredito humano é a noite do dono na AA, em 24/11 (`plano:143`), "ao anoitecer, perto de uma cidade, com o loot da Alpha"
    (`plano:1477`): uma noite montada, não o caminho real; os consertos em 25/11, o envio em 25-26/11.
  - O dono: "A gente sabe medir isso para que gere realmente uma sensação de terror" (`pedido:36-37`); a diversão é um U invertido do medo
    (Andersen e outros, 2020, `pesquisa-terror.md:385-387`).
- **O problema:** o CSV confere as contagens do diretor, não o medo, a letalidade, o tédio nem as trapaças; a 1ª vez que um humano joga do
  zero é o lançamento.
- **A correção (PROPOSTA):**
  - **A noite humana cedo:** o dono joga um mundo NOVO, do nascer, por 3 noites (~1 h), assim que a V0 e os esqueletos da V4 e da V5
    existirem com o modelo provisório (a mira: 21-22/11), com 3 notas por noite (medo, tédio e frustração, de 1 a 5) e o que fez, por voz.
    Uma 2ª depois dos consertos (~24/11). Substitui a Q26.
  - **O jogador sintético** no lugar do imune parado: 5 políticas simples num GameTest ou num jogador falso do servidor (parado, corredor,
    lutador, portador da tocha, encaixotado), 1.000 caçadas por política. As metas (PROPOSTA): o parado morre em 40 a 70% das caçadas da N3;
    o corredor sem luz, em 10 a 25%; com a luz e o fogo bem usados, em < 5%; o abrigo sem defesa é rompido em ≥ 50% das noites da N5.
  - **A navegação no mundo de verdade:** a perseguição nos 10 interiores mais densos (o mercado com as gôndolas, o escritório, o hospital, a
    estação do metrô, a avenida com os veículos), medindo o tempo presa (sem avançar para o alvo por > 2 s); a saída de emergência é a da
    lore: se enterrar e sair a 16-24 blocos, fora da vista.
- **A prova:** as notas; os CSV por política; o p95 do tempo presa < 1 s por minuto de perseguição.

### A9 — A variedade que o jogador não vê (alta)

- **FATO:**
  - Quase preta (sRGB 18 a 39, `plano:303`), numa cidade sem luz; sem shader, a tocha na mão não ilumina nada (`levantamento-entidades.md:165`;
    o padrão da Q54, `plano:1682`). O nível de detalhe some com os dedos e os caroços além de 12-16 blocos (`plano:894-896`).
  - A V2 julga a variedade numa prancha fora do jogo e numa no jogo "de noite, com a visão noturna" (`plano:936`); a lição do projeto: "A
    foto de noite com a visão noturna mostra a forma e mata o medo" (`levantamento-entidades.md:461`).
  - O genoma é quase todo forma; o único gene de comportamento é "escala ou não" (`plano:989`). Os 4 a 5 temperamentos da pesquisa (a que
    espreita, a corredora, a paciente, a barulhenta, a silenciosa, `pesquisa-terror.md:427-428`) não entraram.
  - A voz: 4 tomadas de 4 s, o grito e o golpe, cortados em 8 a 16 pedaços (`plano:1073`): ~30 a 60 s de som para todas as criaturas.
  - O fogo acende a entidade no brilho máximo (`EntityRenderer.java:43`: `isOnFire() ? 15`); os raios secos dão um raio a cada ~4 s por 1 a
    2 min (`docs/arquitetura/07-a-atmosfera.md:76`).
- **O problema:** o plano gasta ~105 M eq (V1 e V2) numa variedade de forma que, de noite, a 8-64 blocos e quase preta, o jogador percebe
  como "uma mancha preta que se mexe". O que se percebe no escuro é o comportamento e o som. A prancha com a visão noturna aprova variedade
  que nunca chega ao jogador (a "aveia", `pesquisa-terror.md:400-403`).
- **A correção (PROPOSTA):**
  - **A prancha nas condições de verdade:** 12 pares a 8 e a 24 blocos, sem a visão noturna, no brilho 0,5: pela lua, pela tocha a 4 blocos
    (com shader), queimando e contra o céu. Os olhos marcam os pares que leem igual; a V2 se aprova por esta, não pela de visão noturna.
  - **Os temperamentos como genes** (5, cada um com o sinal claro; as faixas do plano variam dentro de cada): a que espreita (olha e recua
    quando vista, o Bracken); a corredora (caçadas curtas e rápidas, dois botes); a paciente (lenta, segue longe, espera fora do abrigo);
    a barulhenta (se anuncia de longe: a mais fácil); a silenciosa (sem som até < 8 blocos; 5 a 10%, nunca na N1-N2). A memória da V2
    também evita o mesmo temperamento em seguida.
  - **A forma que lê no escuro** pesa mais no orçamento: o tamanho, a postura, os membros fora do contorno, a cabeça fora do eixo.
  - **A paleta da voz:** 40 a 80 pedaços (mais tomadas; Q42), e a voz de cada genoma escolhe um subconjunto; o timbre de alarme comum fica.
  - **O vulto encenado onde lê:** a linha do olhar terminando no céu (o beiral, a crista), a borda da luz do jogador, o fogo, o clarão dos
    raios secos e o crepúsculo.
- **A prova:** a prancha das condições de verdade; o teste de que nenhum temperamento passa de 35% nem fica abaixo de 5%.

### M1 — A décima noite: a escalada para na 8ª e o jogador vira tanque (média)

- **FATO:** a escalada para na N8 (2 caçando, `plano:1629`); a "noite pior a cada 7" da pesquisa (`pesquisa-terror.md:317`) e a seleção
  (Q22, "não na Alpha", `plano:1635`) ficaram fora. Uma metrópole alimenta por ~260 dias típicos (`pesquisa-loot.md:457-459`). O ferro
  tira ~45% do golpe (`pesquisa-loot.md:405-413`); a armadura perde 1 de durabilidade por golpe de 3 a 6 (o jogo: no mínimo 1, dano ÷ 4);
  com 35 a 85% dos 240 do peito de ferro, dura de 84 a 204 golpes (conta do crítico).
- **O problema:** da 8ª à 10ª noite o jogador tem armadura, comida para meses e a rotina; as noites se repetem e o hábito se instala
  ("ciclos repetidos aceleram o hábito", `pesquisa-terror.md:381-384`). A comida farta não empurra ninguém para fora do abrigo.
- **A correção (PROPOSTA):**
  - **A noite pesada:** 1 a cada 5 a 9 noites, ao acaso, desde a N4, nunca seguidas, com o presságio no pôr do sol (o vento morre de todo,
    pela S2): 2 caçando, o roer 30% mais rápido, as luzes paradas apagadas desde o início.
  - **A atração por ficar** (leitura do crítico da lore: o vírus busca material biológico): cada noite seguida a ≤ 64 blocos do mesmo ponto
    sobe a noite seguinte em +1 nível (teto +2); mudar de lugar zera. O laço nômade (saquear e seguir) volta sem tirar comida.
  - **A armadura se gasta:** o golpe dela custa × 3 de durabilidade (o "consumir recursos" do dono, `pedido:50-51`): o ferro dura ~30 a 70
    golpes e o loot de armadura continua valendo.
  - **A seleção pelo contexto, sem memória** (a lore proíbe a memória da criatura): quando o jogador está fora de alcance (alto sem caminho,
    num buraco fechado), o diretor escolhe, entre os N candidatos da V2, um que alcance (a que escala, a que cava). É um filtro barato e pode
    entrar na Alpha.
- **A prova:** 30 noites simuladas (a fatia das noites pesadas; os golpes até a armadura quebrar).

### M2 — O Pacífico como botão de fuga (média)

- **FATO:** no single-player, o dono do mundo troca a dificuldade a qualquer hora (`ServerGamePacketListenerImpl.java:1739-1743`, se não
  estiver travada); no Pacífico, todo `Monster` é apagado na checagem seguinte (`Mob.java:677-678`; `Monster.java:55-56` devolve
  verdadeiro).
- **O problema:** no meio da caçada: Esc, Opções, Pacífico, ela some, volta ao Normal. A fuga grátis que a comunidade acha no 1º dia.
- **A correção (PROPOSTA):** `shouldDespawnInPeaceful` falso na criatura; na troca para o Pacífico, ela se enterra com a animação (2,5 s) e
  o diretor para; a noite em que a dificuldade foi Pacífico em algum momento não conta na sequência (A5). O padrão da Q18 (nada nasce no
  Pacífico) fica.
- **A prova:** GameTest (a troca dá o enterrar, não o sumiço; a sequência não avança).

### M3 — O radar do F3 e das caixas (média)

- **FATO:** o F3 mostra, mesmo com a informação reduzida, as contagens de entidades, inclusive "T: <total>" (`DebugScreenOverlay.java:185-198`).
  No Devils Den não há outro mob nem animal: a contagem é o jogador, os itens no chão e as criaturas que o cliente rastreia, a até 8-10
  chunks (`plano:837`; o zumbi do jogo usa 8, `EntityType.java:519`; o Warden 16, `:499`). O F3+B desenha as caixas de toda entidade no campo de
  visão, através das paredes (o desenho só olha a distância e o campo, `EntityRenderer.java:46-60`), salvo com a informação reduzida
  (`EntityRenderDispatcher.java:165`; `Minecraft.java:2544-2546`).
- **O problema:** um radar a 128-160 blocos e um "ver através da parede" num jogo cujo medo depende de não saber onde ela está.
- **A correção (PROPOSTA):** o rastreio em 5 a 6 chunks (80 a 96 blocos: cobre os vultos a ≤ 64, e alivia o servidor); a regra
  `reducedDebugInfo` ligada nos mundos Devils Den é pergunta (ela esconde as caixas e também as coordenadas); a contagem do F3 fica (só um
  mixin a esconderia; prioridade baixa).
- **A prova:** o F3+B com a regra ligada; a contagem a 100 blocos.

### M4 — O degrau gráfico muda o terror (média)

- **FATO:** sem shader, o escuro da noite é o brilho do jogador (de 0 a 1, o padrão 0,5, `Options.java:637-646`; o mapa de luz,
  `LightTexture.java:157-159`); sem shader, a tocha na mão não ilumina (Q54); "a noite do terror" mora só no shader (`plano:1353`). O plano
  já fixou a distância de simulação em todos os degraus "para o terror ser igual para todos" (Q49).
- **O problema:** o mesmo raciocínio vale para o escuro e a luz da mão: o Mínimo (as máquinas fracas) joga outro jogo, com a noite legível
  no "Brilho" e sem a lanterna da lore; e qualquer jogador pode descer ao Mínimo para enxergar melhor de noite.
- **A correção (PROPOSTA):** o piso da luz do céu à noite, ao ar livre, no cliente da Atmosfera, igual em todos os degraus (um alvo
  medido: a rua à meia-noite com a luminância X), e o shader casando com esse alvo; dizer ao dono o custo da Q54 ("não" = o Mínimo sem
  lanterna); os pulsos de Escuridão respeitam a opção de acessibilidade (`Options.java:602-608`).
- **A prova:** a mesma cena da noite nos 5 degraus, no brilho 0,5 e 1,0, com a luminância da rua anotada.

### M5 — As portas e o vidro: regras que se contradizem (média)

- **FATO:** "abrir devagar a porta de madeira e deixá-la aberta" não tem noite, e "forçar a porta" vem da 5ª (`plano:989-990`): se ela
  abre a porta de madeira na N1, forçar na N5 não muda nada (a pesquisa tinha "N1-N4: só bate e arranha", `pesquisa-terror.md:282`). O
  mundo não gera porta (A1): "a porta que range" (`plano:1034`) só existe onde o jogador pôs uma. "Quebrar o vidro" contra "nunca o que o
  mundo gerou": o vidro das janelas é gerado (`Arquiteto.java:641`).
- **A correção (PROPOSTA):** uma tabela só, por noite: a porta de madeira na N1 só apanha (batidas); da N2, ela a abre em 6 a 10 s com o
  rangido (o sinal) e a deixa aberta; o vidro do jogador (posto) quebra em 1 a 2 s; o vidro gerado, nunca. Os sinais usam o que o mundo
  tem: o metal de um veículo, o móvel que cai (o som existe no zip do trailer), os cacos rangendo (a camada fina da S0).
- **A prova:** GameTest por número de noite.

### M6 — O vulto que "some" à vista (média)

- **FATO:** "o vulto que some quando olhado por 1 a 2 s ou quando a luz o pega" (`plano:1034`); o princípio da própria frota: "nada de
  atravessar parede dura nem teleportar na frente dele" (`pesquisa-terror.md:370`).
- **A correção (PROPOSTA):** "sumir" é sair da vista andando: descer atrás do beiral, entrar no escuro, se enterrar com a animação no chão
  mole. Nunca desaparecer no campo de visão.

### M7 — O som: a música do jogo, o vento que vira radar e a voz que lê como Warden (média)

- **FATO:** a música do jogo toca no ermo a cada 10 a 20 min, também de noite, e o padrão é "fica" (Q44, `plano:1667`). O vento cai 6 a 12 dB
  sempre que o `Medo` sobe (`plano:1291`). Sem a licença do ElevenLabs, a reserva é "a voz montada com os sons do jogo por referência", com
  os passos do Warden, do sculk e do slime (`plano:1081-1084`). Os pulsos de Escuridão são o efeito do Warden (Q53). O áudio direcional
  vem desligado (`Options.java:414-417`).
- **O problema:** a música calma do jogo às 3 h dissolve o pavor; um aviso que nunca falha vira radar (a incerteza é a ansiedade); os sons e
  o efeito do Warden fazem a criatura ler como "um mod do Warden".
- **A correção (PROPOSTA):** o padrão da Q44 trocado para "sem a música do jogo à noite" (de dia fica; o dono decide); o vento cai em ~80%
  das caçadas (a silenciosa vem sem o aviso) e às vezes cai sem caçada (≤ 1 a cada 3 min); a Q42 respondida ANTES da V6 (a voz é o caminho
  crítico do terror), e sem a licença, gravações CC0 baixadas pelo dono, não o Warden; o pulso de Escuridão só no pico (3 a 5 s), nunca
  como aviso de aproximação; `directionalAudio:true` no `options.txt` padrão (YOSBR) e "use fones" na tela da 1ª abertura (G3); os passos
  dela somam o passo do material do chão (S0) à camada molhada dela, para ouvir quando ela cruza o telhado de metal ou o piso de madeira.
- **A prova:** a rodada de som (a aproximação no metal e na madeira); o CSV com a fatia das caçadas com e sem a queda do vento.

### M8 — O corpo atravessa as paredes, e a navegação nos destroços (média)

- **FATO:** rastejando, o corpo do trailer ocupa 1,97 × 2,55 m (`levantamento-criatura.md:98`), com a caixa de 0,9; o gene do tamanho vai a
  1,4× (`levantamento-criatura.md:413`); as portas têm 1 ou 2 de largura (`Arquiteto.java:631-639`); os interiores são densos (os móveis,
  os blocos parciais, os veículos); os GameTests da V4 rodam no mundo plano (`plano:1007-1009`); o risco do caminho nas metrópoles cheias
  de blocos parciais (`levantamento-entidades.md:466`).
- **O problema:** a maior parte do medo acontece dentro dos prédios, onde os braços atravessando a parede e a criatura presa num carrinho
  leem como defeito, e o defeito descoberto mata o medo.
- **A correção (PROPOSTA):** para a caçada em interior, o diretor filtra os candidatos com a pegada ≤ 1,5× a largura do corredor do lugar;
  as gigantes (≥ 1,2×) só ao ar livre; `setMaxUpStep(1,0)` (`Entity.java:3295`) para fluir sobre o entulho e o meio-fio sem pular; a saída
  de emergência da A8 (se enterrar e sair fora da vista).
- **A prova:** o teste do tempo presa (A8); a captura em 3 interiores.

### M9 — A espada de fogo ficou fora sem pergunta (média)

- **FATO:** a pesquisa do loot propôs "Aspecto Flamejante I em 1% das espadas" do nível militar e perguntou (`pesquisa-loot.md:470`,
  `:610-611`); a lista do plano é Afiação, Proteção e Inquebrável I e II (`plano:1111`), e nenhuma pergunta a menciona. A espada encantada é
  espada do jogo: cabe até na leitura estrita ("puramente [...] espadas", `pedido:79`).
- **O problema:** o plano cortou o único item do loot que liga o dia (a busca) à fraqueza da noite (o fogo) sem ferir a regra do dono.
- **A correção (PROPOSTA):** o Aspecto Flamejante I em 1 a 3% das espadas de ferro do nível de força e militar e do cofre fechado; o −25%
  do fogo por repetição (o plano) a segura; a conquista "O fogo" (A5).
- **A prova:** o `/dd loot` em 2.000 sorteios; GameTest (o golpe acende, o atordoamento é o do fogo).

### B1 a B6 (baixa)

- **B1 — O recuo e o degrau.** FATO: o Warden tem a resistência ao recuo 1,0 (`Warden.java:78`); a V0 não dá nenhuma (`plano:836-838`).
  Sem ela, cada golpe a empurra e o jogador a "joga" na ponta da espada. PROPOSTA: resistência de 0,8 a 1,0; o atordoamento mostra o golpe.
- **B2 — Os avisos de ritmo.** PROPOSTA: 1 s de "levantar" (o tremor e o som) antes de ela voltar do atordoado; o golpe "sem efeito"
  durante a imunidade de 8 a 15 s (um baque surdo, sem o tranco vermelho), para o jogador ler "agora não adianta, corra"; o bote sempre
  depois do aviso de 0,6 a 1,0 s (A4).
- **B3 — O fogo do jogador nas ruínas.** FATO: o tronco e as tábuas mortas pegam fogo (`mods/terra/src/main/java/com/devilsden/terra/BlocosTerra.java:68-69`),
  e o fogo espalha (`FireBlock.java:188-215`); sobre o chão que não queima, ele apaga sozinho (`FireBlock.java:165-168`). PROPOSTA: medir
  onde as estruturas usam a madeira morta e dizer ao dono que o fogo contra a criatura pode queimar uma vila (a regra dele é da geração).
- **B4 — O crepúsculo e a tempestade.** FATO: sem ouro e redstone, não há relógio; a janela começa em 13.000 (`plano:390`). PROPOSTA: um
  chamado longe ~60 s antes de 13.000 (a hora de voltar ao abrigo); e a tempestade de poeira à noite como a hora dela (o vento alto mascara
  o aviso: o diretor prefere começar a caçada nela, com outro sinal).
- **B5 — O grupo.** FATO: "um grupo a < 16 blocos divide um medidor" (`plano:1030`). PROPOSTA: +1 caçando a cada 2 jogadores do grupo (teto
  3), com o flanco da A4.
- **B6 — A noite que não conta.** PROPOSTA: a sequência (A5) só conta a noite com o jogador no jogo do crepúsculo ao amanhecer (≥ 90%), em
  sobrevivência, sem o Pacífico e sem comandos de tempo.

## 3. As trapaças, uma por uma

| a trapaça | no plano hoje | o que acontece (FATO ou conta) | a correção |
|---|---|---|---|
| fechar com blocos | os duros nunca; as portas do mundo são ar | seguro em toda noite desde a N1 | A1 (rói o posto) |
| o pilar | escala, "nem todas"; se não alcança, espera embaixo (`plano:1000`); o "derruba o pé mole" da pesquisa caiu (`pesquisa-terror.md:347`) | contra a que não escala, seguro a noite inteira | A1 (a base posta cai) e M1 (o diretor escolhe a que escala) |
| cavar um buraco | atravessa o chão mole, o duro não | o buraco na pedra do Ermo ou sob o asfalto, tapado, é seguro | A1 (o tampão é posto) |
| ficar na luz | luz parada ≥ 8: evita; luz na mão: recua e guarda 4-6; fogueira: raio 4-6, eterna | o cômodo aceso com a fogueira é eterno; encarar com a tocha encerra a caçada | A2, A4 |
| a lava e o magma | raio 4-6 (Q10) | santuário grátis; o fogo sobre o magma não apaga (`FireBlock.java:153`) | A2 (só o contato) |
| o escudo | no loot; nenhuma resposta | imune pela frente (`LivingEntity.java:1255-1275`) | A4 (o bote desarma) |
| ficar num veículo | os veículos não têm interior (`levantamento-entidades.md:421`); barco e carrinho: `canRide` falso | **não é trapaça** (FATO) | — |
| sair do jogo e voltar | o diretor salva e retoma | no single-player o tempo para: **não é trapaça**; no servidor, a noite passa fora do jogo | B6 |
| o Pacífico no meio da caçada | Q18: nada nasce | ela some na hora (`Mob.java:677-678`) | M2 |
| o F3 e o F3+B | — | radar a 128-160 blocos; caixas através da parede | M3 |
| descer ao degrau Mínimo | — | a noite legível no "Brilho" | M4 |
| ficar parado no escuro | — | o "ver" do jogo não olha a luz: não esconde | A3 (passa a esconder, e vira contrajogo de verdade) |
| prendê-la num poço duro | "1 caçando" | a que está presa ocupa a vaga e a noite fica sem caçada | A8 (presa > X s: se enterra; o diretor manda outra mais tarde) |
| o isqueiro em série | imunidade e −25% | coberto | — |
| as flechas do alto | se enterra e reaparece | sem barbante não há arco (A7): quase não existe | — |
| dormir | o `ALLOW_SLEEPING` nega | coberto; sem lã, nem cama do jogo há | A7 (as camas da decoração só marcam) |

## 4. Três noites contadas

**A 1ª noite, o plano como está.** O jogador nasce no Ermo, anda ~4 min até uma vila, abre cozinhas (pão, batata), talvez ache uma espada
de pedra. Não achou a Floresta Morta: sem tocha, sem fogueira. Aos 10 min 27 s escurece numa vila sem nenhuma luz. Ele faz o que todo
jogador faz: entra numa casa e tapa o vão e as janelas com a rocha do chão. Em ~50% das noites a caçada curta vem, para do lado de fora,
arranha e vai embora; nas outras, sons longe e vultos que ele não vê. No amanhecer, nada diz que a noite acabou nem que contou. Se ficou
na rua e foi pego: 4 a 7 golpes, o renascer a ~1 km, o inventário sumindo em 5 min no escuro.

**A 1ª noite, com as correções.** No pôr do sol, a ~40 blocos, a terra racha e uma forma preta sai contra o céu vermelho, olha e rasteja
para o escuro. "Noite 1". Ele tapa a porta com terra. Aos ~4 min, o estalo molhado e a rachadura na terra: ela entra em 4 a 8 s; ele foge
pela janela de trás e, agachado atrás de um carro no escuro, ela passa a 10 blocos e não o acha; a caçada de ensino acaba em 15 a 25 s. Se
a espada a derruba e ela se levanta, "Ela voltou". No amanhecer, "Noite 1 sobrevivida". Ele aprendeu: ela não morre, a terra não segura, o
escuro esconde quem fica quieto.

**A 3ª noite, como está.** Espada de pedra, couro e malha, comida para dias e, se achou a floresta, tochas e uma fogueira. Tapa a casa com
blocos duros e acende a fogueira dentro: o raio cobre a casa para sempre. Se ela chegar perto de onde ele está, ele a encara com a tocha até
o medidor a recolher. Os 9 minutos passam arrumando o inventário. O medo acabou.

**A 3ª noite, com as correções.** A fogueira queima 3 a 6 min por tora: ele trouxe 4 toras (o trabalho do dia). Aos 2/3 da noite a lenha
baixa; o roer começa na parede de pedregulho do lado escuro (15 a 30 s); ele ouve, corre à brecha com a tocha, ela recua e muda de parede;
ele põe a última tora e tapa o buraco. Abrir o armário de aço para comer faz barulho: ele espera. "Noite 3 sobrevivida — recorde: 3".

**A 10ª noite, como está.** Malha e ferro, o escudo, uma metrópole que alimenta por meses, a rotina conhecida, duas criaturas lá fora que
não entram. A Alpha virou um saque com um intervalo de 9 minutos.

**A 10ª noite, com as correções.** Ele está na 3ª cidade: três noites na mesma casa trouxeram mais criaturas a cada noite. Hoje o vento
morreu no pôr do sol: a noite pesada. O ferro está na metade (o golpe dela gasta × 3), o bote desarmou o escudo duas vezes, e uma das duas
não faz som até 8 blocos. Ele não sabe o que vem, e a morte custa. "Noite 10 sobrevivida — recorde: 10".

## 5. Os números propostos

Todos PROPOSTA, faixas de partida; o medido no jogo e a noite humana decidem.

| o número | o plano | a proposta | por quê | como medir |
|---|---|---|---|---|
| o contato na N1 | caçada curta em ~50% | 100%: a revelação no crepúsculo (12.600 a 13.200, a 32-48 blocos, contra o céu) e a caçada de ensino de 15 a 25 s entre 180 e 360 s, golpe 2 a 3 | A6 | o CSV; a noite humana |
| a visão no escuro | o alcance de seguir, 48, sem luz | escuro 8 (agachado 4); penumbra 16-24; claro ou luz na mão 48-64; sempre ≤ 3 | A3 | GameTest |
| a audição | — | as vibrações do jogo: andar ~12, correr ~24, agachado 0, pousar 12, bloco 16, contêiner de metal 16, de madeira 6-8, comer 6, luta 24 | A3 | GameTest |
| a luz na mão | recua 1-2 s e guarda 4-6 | só no cone de ±35° e a ≤ 8; fora dele, o flanco | A4 | GameTest |
| o escudo | — | o bote o desarma (5 s), depois do aviso de 0,6 a 1,0 s | A4 | GameTest |
| o medidor de presença | 20-40 s a < 12 e à vista | só conta sem estar recuando | A4 | o jogador sintético |
| o roer do que foi posto | os duros nunca | dureza < 1: 4-8 s; 1-2,5: 15-30 s; 2,5-10: 45-90 s; ≥ 10: nunca; um por vez; da N2 | A1 | GameTest; a noite humana |
| a fogueira | eterna, raio 4-6 | 3-6 min; +2-4 min por tora, carvão ou tábua; teto 12-15 min; o raio só acesa | A2 | GameTest |
| a lava e o magma | raio 4-6 | só o contato | A2 | GameTest |
| a noite pesada | — | 1 a cada 5-9 noites, desde a N4, nunca seguidas, com o presságio | M1 | 30 noites simuladas |
| a atração por ficar | — | +1 nível por noite seguida a ≤ 64 blocos do mesmo ponto, teto +2 | M1 | a simulação |
| o gasto da armadura | 1 por golpe | × 3 | M1 | GameTest |
| os temperamentos | — | 5, cada um entre 5 e 35%; a silenciosa 5-10%, nunca na N1-N2 | A9 | 10.000 genomas |
| a paleta da voz | 8-16 pedaços | 40-80 | A9 | o teste dos arquivos |
| o rastreio | 8-10 chunks | 5-6 | M3 | — |
| o recuo | — | resistência 0,8-1,0 | B1 | GameTest |
| o degrau sem pulo | o do jogo | 1,0 | M8 | GameTest |
| o item caído de noite | 5 min | 10 min (`setExtendedLifetime`) | A7 | GameTest |
| depois de matar | a graça de 20-40 s | ela se enterra; só sinais até o amanhecer | A7 | o CSV |
| a morte por caçada (a meta) | — | parado 40-70% (da N3); fugindo sem luz 10-25%; com a luz e o fogo certos < 5%; o abrigo sem defesa rompido em ≥ 50% das noites da N5 | A8 | o jogador sintético |
| o Aspecto Flamejante | — | I em 1-3% das espadas de ferro de força, militares e do cofre fechado | M9 | `/dd loot` |
| a noite na tela | — | "Noite N" às 13.000; "Noite N sobrevivida — recorde: M" às 23.459 | A5 | o CSV |

## 6. O que muda em cada frente e quanto custa (estimativa do crítico)

| frente | o que entra | + M eq |
|---|---|---|
| V0 | `shouldDespawnInPeaceful` falso e o enterrar no Pacífico; o tipo de dano nosso (a mensagem de morte); a resistência ao recuo; o degrau 1,0; o rastreio 5-6; depois de matar, enterrar | +4 a 6 |
| V4 | a percepção (a visão pela luz, a escuta pelas vibrações); o flanco; o desarme do escudo; o roer do que foi posto (o anexo, o mixin no `BlockItem.place`, a rachadura); a fogueira com lenha; a tabela das portas e do vidro | +20 a 30 |
| V5 | a N1 encenada; o vulto encenado e o "sumir" andando; a noite pesada; a atração por ficar; a seleção pelo contexto; o medidor de presença revisto; a sequência e os títulos; o Pacífico fora da sequência; o filtro da pegada nos interiores; as políticas do jogador sintético | +15 a 22 |
| V2, V6 | os temperamentos; a prancha das condições de verdade; a paleta de 40-80 (depois da Q42) | +6 a 10 |
| L0 | o Aspecto Flamejante | +1 |
| R-A e um gancho na decoração | as camas da decoração marcam o renascer (o gancho na R-A, que é dona do `Mobilia`; o comportamento na V0) | +3 a 5 |
| S2 | o vento em ~80%; o presságio da noite pesada; o chamado do crepúsculo | +2 a 3 |
| G1, G3 | o piso da noite igual nos degraus (o cliente da Atmosfera, família A-r, com o integrador); `directionalAudio` e "use fones" | +5 a 8 |
| E1 e AA | o jogador sintético; a noite humana cedo e a 2ª; as notas | +4 a 10 |
| **total** | | **+60 a +95** (~+6 a 10% sobre o alvo de 970) |

A ordem não muda: tudo entra nas frentes que já existem. O que mais rende vai primeiro: a V4 (A1, A2, A3, A4) e a V5 (A5, A6, A7) antes
da V2 e da V3; a noite humana cedo (A8) entra no calendário em 21-22/11.

## 7. As perguntas novas ao dono

Cada uma com o padrão que vale até a resposta; nenhuma trava o começo.

| Q | a pergunta | o padrão |
|---|---|---|
| QT1 (troca a Q15) | Ela pode roer devagar o que o JOGADOR construiu (só o que ele pôs; nunca o que o mundo gerou), com a rachadura e o barulho, para que nenhum abrigo seja garantido? | sim, da 2ª noite, pela tabela da dureza |
| QT2 (completa a Q10) | A fogueira passa a queimar lenha (3 a 6 min por tora) em vez de nunca apagar? A lava e o magma da natureza só ferem no contato, sem afastar de longe (os vulcões como abrigo ficam para o "outro momento" da lore)? | sim às duas |
| QT3 | O escuro esconde o jogador (agachado e quieto, ela só o acha muito perto), e a luz na mão o protege de perto mas o entrega de longe? | sim |
| QT4 | A contagem das noites na tela ("Noite 4", "Noite 4 sobrevivida — recorde: 6") e as conquistas que ensinam as regras? | sim |
| QT5 (troca a Q19) | Sem lã no jogo, a cama do jogo não se fabrica: as camas da decoração passam a marcar onde o jogador renasce (sem dormir)? | sim |
| QT6 (completa a Q11, a Q24 e a Q28) | A 1ª noite sempre mostra a criatura (no crepúsculo, de longe, e uma caçada curta)? E a luz da 1ª noite vem de um kit inicial (4 tochas e 2 pães), do nascer perto de uma ruína ou da floresta, ou da tocha no loot da cozinha? | a revelação e a caçada curta, sim; a luz pelo kit inicial |
| QT7 (troca a Q26) | O senhor joga um mundo novo do zero por 3 noites (~1 h) por volta de 21-22/11, com 3 notas por noite (medo, tédio, frustração), e de novo depois dos consertos? | sim |
| QT8 | A noite pesada (1 a cada 5 a 9, com o vento morrendo no pôr do sol) e as criaturas que se juntam onde o jogador fica muitas noites seguidas (leitura do crítico da lore)? | sim às duas |
| QT9 | Depois de pegar o jogador, ela vai embora até o amanhecer (leitura do crítico: "não vai parar até [...] infectar"), e o que cai de noite dura até o dia? | sim às duas |
| QT10 (completa a Q44) | Sem a música do Minecraft à noite (de dia fica)? | sem a música à noite |
| QT11 | A espada com Aspecto Flamejante, rara, no loot das forças e dos militares (é espada do jogo)? | sim |
| QT12 | O golpe dela gasta a armadura 3 vezes mais (o vírus "consome recursos")? | sim |
| QT13 | Esconder as caixas do F3+B e as coordenadas nos mundos Devils Den (`reducedDebugInfo`)? | não; só o rastreio menor |

## 8. As fontes

- **O pedido e a lore:** `docs/design/03-alpha-jogavel.md` (inteiro); `docs/lore/02-o-virus-noturno.md` (só leitura);
  `docs/video/trailer-02-decoracoes.md:237` (o "jamais se sinta confortável ou seguro").
- **O plano e os relatórios desta pasta:** `plano-rascunho.md` (inteiro); `pesquisa-terror.md` (inteiro); `levantamento-entidades.md`
  (§2.3, §8, §9); `levantamento-criatura.md` (§3.1, §9); `pesquisa-loot.md` (§4, §8); `levantamento-processo.md` (§4.3, §9).
- **A memória:** `MEMORY.md`, `pedido-alpha-jogavel`, `virus-noturno-e-dia-z`, `sem-minerios-por-enquanto`, `agua-nao-gerada`,
  `sem-mobs-comuns`, `sem-restricoes-inventadas`.
- **O projeto:** `mods/ruinas/src/main/java/com/devilsden/ruinas/cidade/Arquiteto.java:628-642`;
  `mods/terra/src/main/java/com/devilsden/terra/BlocosTerra.java:68-69`; as tabelas de `mods/ruinas/src/main/resources/data/devilsden_ruinas/loot_tables/chests/`
  (a lã e o barbante); a busca nos mods por `Blocks.*` de cama, lã, teia, tocha, lanterna e fogueira (nenhum) e por `.nbt` (nenhum); as
  camas da decoração (`CAMA_DE_SOLTEIRO`, `BELICHE`, `CAMA_HOSPITALAR`, `COLCHAO_NO_CHAO`); `docs/arquitetura/07-a-atmosfera.md:72-107`.
- **O jogo 1.20.1** (`python lab/fonte_mc.py`): `Mob.java:671-700`, `:1380-1388`; `Monster.java:55-56`;
  `ServerGamePacketListenerImpl.java:1739-1752`; `DebugScreenOverlay.java:172-200`; `Minecraft.java:2544-2546`;
  `EntityRenderDispatcher.java:165`; `EntityRenderer.java:43-60`; `Options.java:414-423`, `:602-608`, `:637-646`; `LightTexture.java:95-160`;
  `Player.java:1264-1275`, `:1346-1370`; `LivingEntity.java:838-865`, `:1255-1275`; `VibrationSystem.java:378-395`;
  `GameEventTagsProvider.java:20-71`; `Entity.java:2099-2100`, `:3295`; `FireBlock.java:144-218`; `ItemEntity.java:34`, `:158`, `:409-411`;
  `Warden.java:76-80`; `EntityType.java:498-502`, `:518-520`; `Blocks.java` (as durezas de 10 blocos); `BlockItem.java:55`;
  `ServerLevel.java:900`; a Fabric API:
  `PlayerBlockBreakEvents.java:58`, `FabricEntityTypeBuilder.java:218-231`.
- **O jar do jogo:** `data/minecraft/recipes/white_bed.json`, `white_wool_from_string.json`, `campfire.json`, `torch.json`, `lantern.json`,
  `flint_and_steel.json`, `shield.json`; `data/minecraft/damage_type/mob_attack.json`; `data/minecraft/tags/damage_type/bypasses_shield.json`;
  `data/minecraft/tags/blocks/infiniburn_overworld.json`; `data/minecraft/dimension_type/overworld.json`.
- **A web:** as URLs estão na `pesquisa-terror.md` §12 (Left 4 Dead, Alien: Isolation, Darkwood, Don't Starve, Frictional, Rankin, Grupe e
  Nitschke, Andersen); nenhuma página nova foi aberta nesta crítica.
- **O que não foi feito:** nada compilou nem abriu o jogo; nenhum número de PROPOSTA foi medido; a pasta `_Produtor de Conteúdo LinkedIn/`
  não foi lida.

Vizinhos: [[../../03-alpha-jogavel]] · [[plano-rascunho]] · [[pesquisa-terror]] · [[../../../lore/02-o-virus-noturno]]
