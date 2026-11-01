---
title: Trailer 3 — Fora das cidades (a noite, o vírus noturno e a fuga) — o roteiro
atualizado: 28/10/2026
cobre: o roteiro do Trailer 3 do Devils Den (Alpha 1.0), reescrito e aprovado em 22/10/2026 com o pedido do dono — as estruturas de fora das cidades à noite, a busca por recursos, a criatura do vírus noturno vista só de relance, a fogueira e a mão na porta na pausa da música, a fuga, a voz do ElevenLabs, a música "Bonesaw" medida, o fotorrealismo e a máquina, o custo e as dúvidas
---

# Trailer 3 — Fora das cidades

> **Estado em 24/10/2026: PRONTO PARA O RENDER.** Os 36 planos estão montados no Blender, conferidos em resolução cheia e
> medidos: o render leva **73,5 h (~3,1 dias de máquina)**, o EEVEE 47,5 h e o Cycles 26,0 h (a seção 11). O render só roda quando
> o dono pedir; depois vem a pós. A primeira versão (20/10/2026: o terror só sugerido, sem criatura) está no Git, no commit 3d7adcb2. O plano dos três
> trailers: [[trailers-2-3-4]]. A lore que o trailer segue: [[../lore/02-o-virus-noturno]].

## 1. O pedido (o dono, 22/10/2026)

- **O alvo**: o Trailer 3 tem de fazer mais sucesso que o Trailer 1. Tem de ser o que melhor mostra a combinação de uma
  ambientação muito bem desenvolvida, decorações muito bem feitas, animações muito bem executadas e uma jogabilidade muito
  criativa. A jogabilidade e as animações não precisam existir no jogo: "que sejam replicáveis dentro do Blender".
- **O terror** é o conceito, de noite, nas estruturas de fora das cidades. Aparecem **todas** as estruturas de fora, com
  explorações que entram nelas. O personagem explora em busca de recursos e foge de uma criatura que ainda não existe no jogo: a do
  vírus noturno, a lore que o dono ditou junto ([[../lore/02-o-virus-noturno]]).
- **A criatura**: "uma figura toda preta, mas ela não tem uma forma humanoide necessariamente. É todo horrendo: o tronco
  quebrado, a cabeça girada, vários braços, várias formas que são irreconhecíveis". Ela produz "um som bizarro, um som de uma
  criatura mesmo de filme de terror", persegue de noite e "não vai parar até isso conseguir te infectar".
- **A fuga**: o personagem correndo por um corredor, jogando para trás o que acha no caminho (armários, cadeiras, mesas) para
  bloquear a criatura, fechando uma porta atrás de si. O efeito de desespero, sincronizado de vez em quando com a batida, e a
  lanterna apagando.
- **A visão noturna em terceira pessoa**: "a batida da música, de vez em quando, tem um som que é único". Nesses momentos, um corte
  rápido para a visão noturna, mostrando o jogador explorando com a criatura ali. "Não mostrar muito dela: a gente só mostra
  algumas demonstrações de segundos dela aparecendo na visão noturna." O jogador só conta com uma lanterna. (A transcrição
  registrou "só vai construir ali uma lanterna"; a leitura é do agente.)
- **A música**: "Bonesaw", Ghostemane (o arquivo do dono). Ela começa no segundo 8, com um começo quieto e sem voz do cantor.
  Nessa janela entra uma voz masculina madura do ElevenLabs, dizendo algo como: "E aqueles que foram tomados pela fome ou pela sede
  e que partiram antes de nós, que sejam abençoados, porque o que restou para nós são apenas as coisas que vêm das sombras." A
  frase tem de caber no intervalo antes de o cantor começar.
- **A pausa perto dos 49 s**: o jogador sentado, descansando, dentro de um prédio, com uma fogueira quase se apagando. Ele olha para
  a esquerda: uma porta se abre, rangendo devagar, e uma mão completamente preta se apoia nela. Quando a batida volta, o resto é
  desespero, adrenalina e ansiedade: correndo, derrubando objetos, explorando, com cortes para a visão noturna mostrando a criatura.
- **O fotorrealismo**: o máximo possível, "por mais que isso consuma mais do meu processador, por mais que isso demore mais tempo
  para renderizar". Nas palavras do dono: "a gente não deve poupar recursos" para que o trailer seja uma obra de arte.

## 2. A análise

### A música, medida em 22/10/2026 (sem ouvir: o nível, as bandas, a fração com tom de voz e a grade das batidas)

O arquivo do dono (`GHOSTEMANE - BONESAW (OFFICIAL VIDEO).mp3`, 122,0 s) tem a cópia de trabalho em
`C:\Users\pedro\.devilsden-build-video\video\trailer-03\musica.mp3`. A dos Downloads sumiu uma vez no meio da pós do Trailer 2.

| na música | no trailer | o que é |
|---|---|---|
| 0 a 8,0 s | — | silêncio digital (o começo do vídeo oficial): fica fora |
| 8,0 a 20,3 s | 0 a 12,3 s | **a introdução**: só os graves, um a cada 2 batidas (8,31, 10,03, 11,74, 13,46, 15,17, 16,88, 18,60 e 20,31 s), o fundo baixinho e nenhuma voz. É a janela da narração |
| 20,3 a 21,17 s | 12,3 a 13,17 s | a subida; a batida inteira e o cantor entram em 21,17 s |
| 21,17 a 49,6 s | 13,17 a 41,6 s | **a 1ª estrofe**: 70 batidas por minuto (0,857 s por batida; 140 em meio tempo), o compasso de 3,43 s. Em quatro compassos, a batida some por ~0,6 s e volta com uma pancada: de 23,05 a 23,75, de 26,90 a 27,60, de 30,00 a 30,60 e de 34,70 a 35,65 s. O ataque mais diferente da música inteira (a forma do espectro mais longe da média) é o duplo de 27,59 e 27,74 s, que só se repete aos 111,6 s |
| 49,6 a 51,17 s | 41,6 a 43,17 s | **a pausa** que o dono ouviu "perto dos 49": o grave some por 1,5 s, e a batida volta inteira em 51,17 s |
| 51,17 a 69,3 s | 43,17 a 61,3 s | a 2ª parte: um buraco curto de 59,45 a 59,70 s; o grave sai e fica só a voz de 62,6 a 64,7 s e de 65,9 a 67,0 s |
| 69,3 a 71,74 s | 61,3 a 63,74 s | a queda mais longa (2,4 s, só a voz); a batida volta em 71,74 s |
| 76,45 a 78,6 s | 68,45 a 70,6 s | a música desaba no intervalo longo (de 78 a 91 s, só os graves, como a introdução) |

A grade: a batida k cai em 21,165 + k × 0,857143 s da música; no trailer, 8,0 s antes.

### O que a medida muda no pedido

- **A janela da voz** tem ~11,5 s: do 1º grave (8,3 s) até a subida (20,3 s), menos uma folga. O texto do dono, lido devagar como
  uma oração, passa disso: são ~56 sílabas, de 12 a 14 s. O prompt pede duas tomadas, o texto do dono inteiro e uma versão mais
  curta com o mesmo sentido (~34 sílabas, ~9 s), e a medida da gravação escolhe (a seção 6).
- **A pausa dos 49 s** (a correção do dono, 22/10/2026): "eu disse explicitamente para você parar a música, cortar tudo e fazer a
  cena da fogueira, onde o único som estridente é o da porta antiga rangindo enquanto é aberta pela criatura. Depois dessa cena, aí
  sim, a música volta normal." Então:
  - a música **para** em 49,6 s, no começo da pausa dela (41,6 s do trailer);
  - a cena da fogueira corre em silêncio por ~8 s: só a brasa baixinho e o **rangido da porta**, o único som forte;
  - a música volta de onde parou: o resto da pausa (1,57 s) sobre a mão na porta, e a batida inteira em 51,17 s, a fuga;
  - depois da fogueira, o tempo do trailer passa a ser o mesmo da música (t = m).
- **Os "sons únicos" da batida**: os quatro buracos da 1ª estrofe (a batida some e volta com a pancada) e o ataque duplo de 27,6
  s. Proposta: o corte para a visão noturna entra no buraco e sai na pancada; no ataque duplo fica a aparição mais clara do 1º ato.
  O dono aprovou em 22/10/2026.
- **A duração**: o trailer vai de 8,0 a ~80 s da música, mais os ~8 s da fogueira em silêncio: **~80 s** (o Trailer 1 teve 39,8 s; o
  2, 46,8 s). O dono aprovou ~72 s antes da correção da pausa; os 8 s a mais são a cena que ele pediu em silêncio. O fim cai no
  colapso da própria música. Se precisar encurtar, o 1º ato perde compassos (cada um, 3,4 s).

### A lore e o jogo

- **A criatura é cinema.** Ela não existe no jogo ([[sem-mobs-comuns]]), como o dono pediu; a legenda e o aviso dizem que as
  animações são cinematográficas.
- **A regra do trailer vem da lore nova: a luz protege, o escuro caça.** A lanterna e a fogueira são a defesa, e a criatura avança
  quando elas apagam. A fogueira quase apagando é por que a porta se abre.
- **Todas as estruturas de fora das cidades** do inventário ([[trailers-2-3-4]], a seção 3):
  - o posto de estrada e a ruína solta;
  - a ferrovia: o trem descarrilado, os contêineres, a cancela;
  - o aeroporto (o hangar, a torre, a pista) e o avião caído no ermo;
  - a base militar: a torre de vigia, o paiol, a garagem;
  - o presídio;
  - o distrito industrial: a sala de controle, os silos, a subestação;
  - a mineradora, o aterro e as linhas de alta tensão.

  O metrô é da cidade e sai.
- **A busca por recursos também é cinema** (o overhaul do loot é futuro, [[loot-overhaul-futuro]]). A mão força um armário com o
  pé de cabra e tira uma bateria (a energia é a moeda, [[../lore/01-resumo-do-dono]]); pega a munição do paiol; arranca um fusível
  da sala de controle. Os itens são arte nossa.
- **A fogueira**: fogo de verdade dentro de um prédio, pedido do dono. A regra do "sem fogo" vale só para os aviões caídos
  ([[sem-fogo-nem-lava]]). O modelo da fogueira é nosso, porque a do jogo é arte da Mojang ([[arte-texturas-e-modelos]]).

### A máquina (o que decide o fotorrealismo)

O computador do dono é um notebook: o Ryzen 7 7735HS (8 núcleos), a Radeon 680M integrada e 23 GB de memória, sem placa de vídeo
dedicada. O Cycles pela placa integrada derrubou o Blender ([[../aprendizados/o-volume-longe-se-faz-em-miniatura]]): aqui o Cycles
roda pelo processador.

**A medida (22/10/2026)**: um quadro de uma cena do Trailer 2 (o palco, o quadro 222), virado noite, com a lanterna presa à câmera
e a poeira, em 1080 x 1920 e 128 amostras:

| motor | tempo por quadro |
|---|---|
| o EEVEE no máximo | **115,5 s** |
| o Cycles pelo processador | **482,8 s** (4,2 vezes mais) |

Lado a lado, no tamanho do celular, os dois quase não se distinguem: o Cycles dá a luz rebatida um pouco mais suave e as sombras de
contato mais escuras. As imagens estão em `C:\Users\pedro\.devilsden-build-video\video\trailer-03\medida\` (a comparação:
`comparacao.png`).

## 3. A ficha

| | |
|---|---|
| nome | DEVILS DEN · TRAILER 3 \| Alpha 1.0 (o subtítulo inclinado: Fora das cidades) |
| formato | vertical 1080 x 1920, 24 quadros/s, ~80 s |
| música | "Bonesaw", Ghostemane, de 8,0 a ~80 s, parada em 49,6 s durante a fogueira; os cortes na grade medida |
| a voz | o ElevenLabs, a voz "Leonardo - Deep & Resonant" (v4), a tomada curta, de ~1,2 a ~10,6 s (a seção 6) |
| hora | a noite sem lua, com um luar azul fraquíssimo só para as silhuetas. Nada aceso nas estruturas: as luzes são a lanterna, a fogueira e o infravermelho da visão noturna |
| as câmeras | três olhares: **a primeira pessoa** (o braço em blocos do soldado com a lanterna, nervosa, o feixe procurando); **a visão noturna em terceira pessoa** (verde, granulada, de longe ou de cima, o jogador pequeno no quadro e a criatura de relance); **a câmera de cinema** nos planos abertos da introdução, na fogueira e num plano da fuga |
| o personagem | o soldado inteiro em blocos (a farda, o capacete, a mochila), visto na visão noturna e na fogueira; na primeira pessoa, só o braço (o `lab/video/braco.py` já faz o braço) |
| a criatura | só de relance: no máximo ~1 s por aparição e ~5 s no trailer inteiro (a seção 4) |
| o aviso | por cima da introdução (de 0 a 2,5 s), em letra pequena no alto: "As animações deste trailer são cinematográficas"; e na legenda |
| a pós | sem VHS. O glitch da câmera velha, mais forte na fuga e quando a lanterna falha. A visão noturna: o verde, o brilho estourado, o grão, a vinheta, o ruído. O letreiro |
| ritmo | a introdução (0 a 13,17 s) · I. A busca (13,17 a 41,6 s) · II. A fogueira, em silêncio (41,6 a 51,17 s) · III. A fuga (51,17 a 71,74 s) · o letreiro (71,74 a ~80 s) |

## 4. A criatura

- **O que o dono descreveu** ([[../lore/02-o-virus-noturno]]): toda preta, não necessariamente humanoide, o tronco quebrado, a
  cabeça girada, vários braços, formas irreconhecíveis; o som bizarro; persegue e não para.
- **A proposta do agente**: feita de blocos como tudo no jogo, para poder virar entidade do jogo um dia, mas deformada.
  - Os blocos são pretos, foscos e úmidos: o material quase não devolve luz, a lanterna mal a desenha e a visão noturna sim.
  - Ela tem mais braços do que devia (4 a 6, compridos, com articulações demais).
  - O tronco fica dobrado num ângulo errado e a cabeça, virada de lado ou de cabeça para baixo.
  - O volume muda entre uma aparição e outra (o vírus gera material): os blocos crescem e se rearranjam.
  - Sem olhos que brilham, que seriam clichê e quebrariam o "toda preta". Na visão noturna ela aparece como um vazio que não
    reflete o infravermelho.
- **Os relances, na ordem**:
  1. uma forma no telhado do posto (0,7 s);
  2. a cabeça que gira em cima do vagão (no ataque duplo da música);
  3. algo que cruza a pista do aeroporto;
  4. o chão que se mexe e ela saindo da terra (elas se enterram);
  5. **a mão na porta** (a pausa);
  6. os braços dobrando a esquina do corredor;
  7. ela no teto, em cima do jogador;
  8. o bote na câmera, o único quadro de frente (0,5 s), antes do letreiro.
- **A luz a fere**: quando o feixe da lanterna a pega, ela recua e se encolhe. Por isso ela só aparece onde a lanterna não está.

## 5. A decupagem

Os tempos estão no trailer (t) e na música (m). "VN" é a visão noturna em terceira pessoa. Todo corte cai na grade medida.

**A introdução: as estruturas em silhueta, um plano por grave, com a narração por cima**

| nº | t (s) | m (s) | onde | câmera | o que acontece |
|---|---|---|---|---|---|
| 1 | 0 a 2,03 | 8,0 a 10,03 | as linhas de alta tensão no ermo | aberta, parada, subindo devagar | as torres e os cabos contra o céu um pouco mais claro; um cabo solto balança. O aviso no alto; a voz começa em ~0,6 s |
| 2 | 2,03 a 3,74 | 10,03 a 11,74 | o aterro | aberta, de longe | as montanhas de lixo em silhueta; um saco plástico voa |
| 3 | 3,74 a 5,46 | 11,74 a 13,46 | a mineradora | à beira da cava, a câmera inclina para baixo | a cava some no preto; uma pedrinha cai |
| 4 | 5,46 a 7,17 | 13,46 a 15,17 | o avião caído no ermo | travelling lateral lento | a fuselagem partida e a asa no chão (só o queimado) |
| 5 | 7,17 a 8,88 | 15,17 a 16,88 | o aeroporto | baixa | a torre de controle apagada contra o céu |
| 6 | 8,88 a 10,60 | 16,88 a 18,60 | o presídio | aberta | o muro, a torre de vigia, o arame |
| 7 | 10,60 a 12,31 | 18,60 a 20,31 | a base militar | baixa, parada | o portão e a torre de vigia; a voz termina |
| 8 | 12,31 a 13,17 | 20,31 a 21,17 | o posto de estrada | preto, o clique | no último grave, a lanterna acende de perto na bomba de combustível; a música sobe |

**I. A busca: um compasso por estrutura, a VN nos buracos da batida**

| nº | t (s) | m (s) | onde | câmera | o que acontece |
|---|---|---|---|---|---|
| 9 | 13,17 a 15,05 | 21,17 a 23,05 | o posto: a loja | 1ª pessoa | a batida entra; o feixe varre as prateleiras; o pé de cabra força o armário; a mão tira uma bateria |
| 10 | 15,05 a 15,75 | 23,05 a 23,75 (o 1º buraco) | o posto, de fora | VN, de longe, pela vitrine | o jogador pequeno lá dentro, com o feixe; no telhado, uma forma preta que não estava lá |
| 11 | 15,75 a 16,59 | 23,75 a 24,59 | a loja | 1ª pessoa | na pancada, a mão guarda a bateria na mochila; o feixe vira para a porta |
| 12 | 16,59 a 18,90 | 24,59 a 26,90 | a ferrovia | 1ª pessoa, ao longo do trem | o feixe corre pelos vagões tombados; a mão abre a porta de um contêiner |
| 13 | 18,90 a 19,74 | 26,90 a 27,74 (o 2º buraco e o ataque duplo) | a ferrovia | VN, de cima | o jogador entre os vagões; em cima do vagão de trás, a criatura gira a cabeça para ele nos dois golpes do ataque duplo |
| 14 | 19,74 a 22,0 | 27,74 a 30,0 | o aeroporto | 1ª pessoa | o hangar; a escada da torre de controle, subindo correndo |
| 15 | 22,0 a 22,6 | 30,0 a 30,6 (o 3º buraco) | o aeroporto | VN, do alto da torre | a pista escura; uma forma cruza a pista, rápida demais |
| 16 | 22,6 a 26,7 | 30,6 a 34,7 | o distrito industrial | 1ª pessoa | a sala de controle com os painéis apagados; a mão arranca um fusível grande; os silos vistos de baixo |
| 17 | 26,7 a 27,65 | 34,7 a 35,65 (o 4º buraco) | o pátio da indústria | VN, de longe | o chão de terra se mexe atrás do jogador: a criatura sai de dentro da terra |
| 18 | 27,65 a 30,31 | 35,65 a 38,31 | a base militar | 1ª pessoa | o paiol, o armário de armas aberto; a mão pega a caixa de munição; a garagem com os veículos |
| 19 | 30,31 a 33,74 | 38,31 a 41,74 | o presídio | 1ª pessoa, devagar | o corredor das celas abertas; a lanterna falha na batida; uma porta de cela se mexe sozinha |
| 20 | 33,74 a 37,17 | 41,74 a 45,17 | um prédio de escritórios (a ruína solta) | 1ª pessoa | ele entra e sobe a escada; o feixe acha uma sala no fim do corredor |
| 21 | 37,17 a 41,6 | 45,17 a 49,6 | a sala | 1ª pessoa | ele quebra uma cadeira, junta os pés no chão e acende a fogueira; senta de costas para a parede |

**II. A fogueira, em silêncio (a correção do dono): a música para em 49,6 s e volta de onde parou**

| nº | t (s) | m (s) | onde | câmera | o que acontece | som |
|---|---|---|---|---|---|---|
| 22 | 41,6 a 44,1 | — (a música parada) | a sala | cinema: aberta, baixa, parada | o soldado sentado no chão, a fogueira quase apagando; ele fecha os olhos | o corte seco para o silêncio; só a brasa, baixinho |
| 23 | 44,1 a 48,6 | — | a sala | o rosto em meio perfil, depois a porta | a porta à esquerda começa a abrir sozinha, devagar, no escuro; ele vira a cabeça | **o rangido da porta** (5 s), o único som forte |
| 24 | 48,6 a 49,6 | — | a porta | parada, a fogueira de lado | a última chama ilumina a fresta: uma mão toda preta, de dedos demais, se apoia na borda da porta | silêncio |
| 25 | 49,6 a 51,17 | 49,6 a 51,17 (a música volta: o resto da pausa) | a porta | parada, mais perto | a mão aperta a porta; na fresta, a forma da cabeça girada | o som da criatura, baixo |

Daqui em diante, t = m.

**III. A fuga: desespero, a batida inteira**

| nº | t = m (s) | onde | câmera | o que acontece |
|---|---|---|---|---|
| 26 | 51,17 a 54,6 | a sala e o corredor | 1ª pessoa | a batida volta inteira: ele pega a lanterna, chuta a fogueira (as brasas voam) e sai correndo pela outra porta |
| 27 | 54,6 a 58,02 | o corredor | 1ª pessoa correndo, o feixe balançando | a mão derruba um arquivo de aço atrás dele, joga uma cadeira, arrasta uma mesa (a física de verdade) |
| 28 | 58,02 a 59,45 | o corredor | cinema, de trás, baixa | os móveis caindo no corredor; ele vira a esquina |
| 29 | 59,45 a 59,7 (o buraco) | o corredor | VN de trás | os braços da criatura dobrando a esquina, por cima dos móveis |
| 30 | 59,7 a 62,6 | a porta de aço | 1ª pessoa | ele passa e bate a porta atrás de si; a porta leva um golpe do outro lado e entorta |
| 31 | 62,6 a 64,66 (só a voz) | a escada | preto | a lanterna morre: só a respiração, o clique e o som da criatura; ele bate na lanterna |
| 32 | 64,66 a 65,9 | a escada | 1ª pessoa | a lanterna volta; ele desce correndo |
| 33 | 65,9 a 67,02 (só a voz) | a escada | VN de cima | a criatura no teto, em cima dele, descendo junto |
| 34 | 67,02 a 69,3 | a saída, o ermo | 1ª pessoa | ele estoura a porta da saída e corre para o ermo escuro; a lanterna falha |
| 35 | 69,3 a 71,2 (a queda longa) | o ermo | preto, depois VN | a lanterna apaga de vez; no preto, o som; a VN liga: ele de costas, correndo, e ela atrás, muito perto, em seis apoios |
| 36 | 71,2 a 71,74 | — | VN de frente | o bote: a criatura vem para a câmera (o único quadro de frente) e a imagem se desfaz no glitch |

**O letreiro**

| nº | t = m (s) | o que acontece |
|---|---|---|
| 37 | 71,74 a 78,6 | a batida volta e o letreiro entra de pancada: a caveira na frente do símbolo nuclear, MINECRAFT, DEVILS DEN com o sangue, "TRAILER 3", o subtítulo inclinado "Alpha 1.0 · Fora das cidades", "Disponível em breve na CurseForge", o @. A música desaba em 76,45 s |
| 38 | 78,6 a ~80 | no grave de 78,6 s, o preto; a última coisa é o som da criatura, perto |

## 6. A voz (o prompt do ElevenLabs, para o dono gerar)

Como no Reel 01 ([[narracao-pelo-elevenlabs]]): as tags em inglês entre colchetes, o texto em português, as reticências para as
pausas e a fala duas vezes no mesmo prompt, porque cada geração dá duas tomadas da mesma voz e passa dos ~250 caracteres que deixam
a leitura estável. A 1ª tomada é o texto do dono inteiro; a 2ª, a versão curta, que cabe com folga na janela de ~11,5 s.

```
[solemn] [slowly] E aqueles que foram tomados pela fome... ou pela sede... e que partiram antes de nós...
[pause] que sejam abençoados.
[low voice] Porque o que restou para nós...
[whispers] são apenas as coisas que vêm das sombras.

[pause]

[grave] [slowly] Benditos os que partiram antes de nós... levados pela fome... ou pela sede.
[pause] Para nós...
[whispers] só restou o que vem das sombras.
```

- **A voz**: masculina, madura (de 50 a 70 anos), grave e um pouco rouca, com sotaque do Brasil; o tom de uma oração fúnebre, sem
  pressa. Na biblioteca de vozes: "Portuguese", "Brazilian", "old", "deep", "narrator".
- **Os ajustes**: o modelo mais novo (v4; senão v3), a estabilidade "Natural" ("Creative" se as tags não pegarem), a semelhança 75,
  e o MP3 inteiro de volta.
- **A escolha**: pela medida (`python lab/video/som.py falas ARQUIVO`). Fica a tomada que couber entre 0,6 e 11,8 s do trailer sem
  esticar mais que ~5 %. O sussurro final sobe no fader, se precisar.
- O plano gratuito pede o crédito "elevenlabs.io" e não tem licença comercial: o dono decide antes de publicar.

**A escolha (22/10/2026).** O dono gerou duas vezes, com a voz **"Leonardo - Deep & Resonant"**, o modelo v4, a estabilidade 50 e a
semelhança 75. Os arquivos estão em `trailer-03\sons\original\`. A medida (`som.py falas`):

| tomada | 1ª geração | 2ª geração | cabe na janela de ~12 s? |
|---|---|---|---|
| a 1ª, o texto do dono inteiro | 0,14 a 14,23 s: **14,1 s** | 0,16 a 14,37 s: 14,2 s | não, só espremendo as pausas |
| a 2ª, a versão curta | 14,77 a 24,19 s: **9,4 s** | 15,17 a 24,70 s: 9,5 s | sim, com as pausas naturais |

Fica **a 2ª tomada da 1ª geração**: o sussurro final ("só restou o que vem das sombras") veio 3 dB mais alto que o da 2ª geração
(-32,4 contra -35,2 dB). Ela entra de ~1,2 a ~10,6 s do trailer.

## 7. Os sons

A lição do Trailer 2 vale aqui: **o som orgânico não sai do código** ([[../aprendizados/o-som-organico-nao-sai-do-codigo]]). Os
rangidos por código ficaram "horríveis", e este trailer depende de uma porta que range.

**Pelo gerador de efeitos do ElevenLabs** (o dono gera, de 2 a 3 tomadas de cada; os prompts em inglês):
1. **a porta da fogueira**: "Old heavy wooden door slowly creaking open in an empty concrete room at night, long eerie hinge creak, close, 5 seconds, no music"
2. **a criatura**: "Horror movie creature sound: wet guttural clicking, distorted inhuman breathing and a twisted low moan, close and unsettling, 4 seconds, no music"
3. **a criatura atacando**: "Inhuman creature shriek layered with cracking bones, violent and close, horror, 3 seconds, no music"
4. **o golpe na porta de aço**: "Monster slamming into a heavy steel door from the other side, metal denting, scraping, 3 seconds, no music"
5. **os móveis**: "Metal filing cabinet and office chairs crashing onto a concrete floor in a corridor, chaotic, 3 seconds, no music"
6. **a respiração e os passos**: "Panicked heavy breathing and fast footsteps running on concrete, close, 5 seconds, no music"

**Recebidos do dono em 22/10/2026** (`trailer-03\sons\original\`, do zip "Sons Eleven Labs"; o dono mandou mais de uma
opção de alguns, para variar quando o som se repete):

| som | arquivos | onde entra |
|---|---|---|
| a porta rangendo | `Old_heavy_wooden_doo_#3` (5 s) | o plano 23, o único som forte da fogueira |
| a criatura | `Horror_movie_creatur_#1` a `#4` (4 s cada) | os relances na visão noturna, a mão na porta, o preto da fuga, o fim |
| o grito | `Inhuman_creature_shr_#4` (3 s) | o bote (o plano 36) |
| o golpe na porta de aço | `Monster_slamming_int_#4` (3 s) | o plano 30 |
| os móveis | `Metal_filing_cabinet_#3` e `#4` (3 s) | os planos 27 e 28 |
| a respiração e os passos | `Panicked_heavy_breat_#1` a `#4` (5 s cada) | a fuga, e sozinha no preto do plano 31 |

**Por código** (o que é ruído): o crepitar da fogueira (na fogueira, baixinho), os cliques e o zumbido da lanterna falhando, o chiado da visão noturna, o
chiado do glitch e o vento do ermo.

**A mistura**: a voz de abertura 6 a 10 dB acima do fundo (o fundo da introdução é baixo); a música para em 41,6 s do trailer, e a
fogueira fica em silêncio, com a brasa baixinho e o rangido da porta como o único som forte; a música volta em 49,6 s, de onde
parou; dali em diante, a música inteira com os golpes e os móveis encaixados nas pancadas.

## 8. O fotorrealismo

O fotorrealismo não depende só do motor. Em todos os planos vão:
- **os materiais**: cada textura do jogo ganha o relevo (o mapa de normais tirado do brilho), a aspereza por tipo (o metal, o
  concreto, a madeira, o vidro, o tecido), a sujeira e a umidade (o orvalho da noite no metal). A textura de 16 x 16 fica; o que muda
  é como a luz bate nela;
- **a luz em unidades físicas**: a lanterna com o cone e a queda de uma lanterna de verdade (a borda e o anel do refletor); a
  fogueira como uma luz que tremula, com a chama e o volume da fumaça; o luar fraquíssimo;
- **o ar**: a poeira presa à câmera, que o feixe atravessa ([[../aprendizados/a-neblina-do-blender-vai-numa-caixa]]);
- **a lente**: o desfoque de profundidade, o borrão de movimento, a aberração cromática leve, a vinheta e o grão de sensor no
  escuro.

**O motor: as opções.** As horas vêm do quadro de prova, para ~1.500 quadros renderizados (dos ~1.730 do trailer, o letreiro e
os pretos não renderizam):

| opção | o quê | a máquina |
|---|---|---|
| A | o EEVEE no máximo em tudo (128 amostras, o volume fino) | ~48 h (~2 dias) |
| B | o EEVEE alto, ajustado por plano (a visão noturna e os planos rápidos com menos amostras) | ~16 a 24 h (a medir na fase 1) |
| C | **a escolha do dono (22/10/2026)**: o EEVEE no máximo e o **Cycles na fogueira e na mão na porta** (os planos 22 a 25, ~9,6 s, onde o fogo rebatendo nas paredes faz a diferença) | ~63 h na conta de 72 s; **~76 h (~3,2 dias)** com a fogueira em silêncio (~1.430 quadros no EEVEE e ~230 no Cycles) |
| D | o Cycles em tudo | ~200 h (~8 dias): não recomendado nesta máquina |

As horas são da prova: a fase 1 mede UM quadro final da cena de verdade antes de prometer, como manda [[estimar-custo-antes]]. Durante
o render, o processador fica no máximo: o dono escolhe quando rodar (a fila retoma de onde parou, `lab/video/fila_render_t2.py`).

## 9. O levantamento, as fases e o custo

**O que precisa existir antes do render**

- **As locações no jogo**: o posto (`/dd ir_predio`), o aterro (`/dd aterro_sanitario ir`), a mineradora (`/dd mineradora ir`), a
  ferrovia com o trem descarrilado (`/dd ferrovia ir`), o aeroporto (`/dd aeroporto ir`), o avião caído no ermo, a indústria
  (`/dd industria ir`), a base militar (`/dd base ir`), o presídio, as linhas de alta tensão e um prédio de escritórios com
  corredor e escada (a ruína solta, ou um prédio da franja da cidade). São ~12 áreas, numa rodada de 1 a 2 h no jogo do vídeo.
- **O personagem inteiro**: o soldado em blocos, com uma pele nossa (a farda, o capacete, a mochila) e o esqueleto; as animações
  de andar, correr, forçar com o pé de cabra, jogar um móvel, sentar, olhar, levantar e bater a porta. O braço da primeira pessoa
  já existe (`lab/video/braco.py`).
- **A criatura**: o modelo em blocos (a seção 4), o esqueleto com braços demais e as animações de rastejar, girar a cabeça, sair
  da terra, andar no teto, agarrar a porta e dar o bote.
- **Os objetos**: a lanterna, o pé de cabra, a bateria, o fusível, a caixa de munição, a fogueira (as achas, a chama, as brasas, a
  fumaça) e os móveis do corredor soltos para a física (do importador, com `--separar`).
- **A pós**: a visão noturna, a lanterna falhando, o glitch, o letreiro "TRAILER 3" (a fonte ganha o 3) e a mistura.
- **Do dono**: a voz (seção 6) e os 6 efeitos (seção 7).

**As fases** (cada uma termina com o dono olhando, antes de seguir):

| fase | o que | custo (estimado em 22/10/2026) |
|---|---|---|
| 0 | o dono gera a voz e os efeitos no ElevenLabs; o agente mede e escolhe | quase nada em tokens; do dono, ~20 min |
| 1 | **a prova do visual**: o personagem, a criatura e UMA cena noturna (a fogueira com a mão na porta) no fotorrealismo, com UM quadro final medido; o dono aprova o visual antes de modelar o resto | ~0,8 a 1,2 M tokens de agente; 4 a 6 pontos da semanal |
| 2 | as locações no jogo e a modelagem dos 36 planos (as cenas, as animações, a física, os enquadramentos), com a conferência em baixa | ~3 a 5 M tokens; 15 a 25 pontos da semanal; 1 a 2 h de jogo |
| 3 | o render | o plano C (o dono, 22/10/2026): **~3,2 dias de máquina** (~76 h); tokens, quase nada |
| 4 | a pós (a montagem na grade, a VN, o glitch, o letreiro, a mistura) e uma rodada de revisão | ~0,6 a 1 M tokens; 3 a 5 pontos da semanal |
| **total** | | **~4,5 a 7 M tokens, ~22 a 36 pontos da semanal** (hoje em 5%; zera em 29/10/2026) e **~3,2 dias de máquina** no render |

A base da conta é o Trailer 2 ([[estimar-custo-antes]]): a modelagem dele custou ~1,9 M tokens e ~9 pontos da semanal. O Trailer 3
tem o dobro de planos, mais locações, dois personagens com esqueleto, a física, o fogo e a visão noturna, e o fotorrealismo pede
mais rodadas de conferência. A produção vai para um agente de contexto limpo, como no Trailer 2.

## 10. As respostas do dono (22/10/2026)

1. **A lore**: o vírus é o vírus noturno e o dia da catástrofe é o Dia Z; as "criaturas que buscam a eletricidade" foram
   descartadas ([[../lore/02-o-virus-noturno]]).
2. **A pausa**: a música para e a fogueira corre em silêncio, com a porta rangendo (a seção 2).
3. **A duração**: ~72 s estava bom; com a fogueira em silêncio, ~80 s.
4. **Os sons únicos**: aprovados (os buracos da 1ª estrofe e o ataque duplo).
5. **A estrutura**: aprovada ("Nós podemos fazer exatamente isso").
6. **O render**: o plano C.
7. **A criatura**: o dono não escolheu entre os blocos e o orgânico; vale a proposta (em blocos deformados, a seção 4), que ele vê na
   produção.

## 11. O registro da produção

O pedido do dono (22/10/2026): commitar e começar a produção no Blender, "até nós termos tudo criado dentro do Blender, pronto para
renderização", trabalhando durante a noite. **A guarda da cota**: se o uso da conta chegar a 92% (a janela de 5 h ou a semanal), o
trabalho para num ponto seguro e espera a cota zerar; um despertador por script retoma depois. O render fica para quando o dono pedir.

**Como foi feita (22 a 24/10/2026).** Em lotes, cada um feito por um agente de contexto limpo; o agente principal só disparou,
conferiu as folhas e vigiou a cota. A passagem de um lote para o outro foi o diário
`C:\Users\pedro\.devilsden-build-video\video\trailer-03\producao.md` (as regras, o que cada lote fez, os tempos, os tropeços).

| lote | o quê |
|---|---|
| 1 | a rodada de locação no jogo do vídeo (4 rodadas, 46 fotos, 13 locações importadas) e o soldado inteiro (`lab/video/soldado.py`: a pele nossa, o esqueleto, 8 ações) |
| 2a, 2b, 2c | a criatura (`lab/video/criatura.py`: em blocos, 5 e 6 braços, a mão do close com 7 dedos, 7 ações) e a cena da fogueira (`trailer03_fogueira.py`), com o acerto da noite, do fogo e da mão |
| 3a, 3b1, 3b2a, 3b2b | a introdução e o 1º ato: a linha, o aterro, a mineradora, o avião, o posto, o aeroporto, o presídio, a base, a ferrovia e a indústria (um script por locação, `trailer03_<locação>.py`) e as peças comuns da noite em `trailer03.py` |
| 4, 4b | a fuga (`trailer03_fuga.py`): o corredor com a física assada, o arquivo que tomba, a porta de aço que entorta, a escada, o saguão, o ermo |
| 5a, 5b, 5c | a qualidade: um quadro em resolução cheia de cada plano (um Blender por quadro), os acertos, a mesma noite em todas as locações (a tabela `HARMONIA`), a fila de render (`lab/video/fila_render_t3.py`) e a conta do render |

**O render** (a medida de 24/10/2026, `trailer-03\quadros\previa_total.txt`): **1.663 quadros, 73,5 h**: o EEVEE no máximo 47,5 h
e o Cycles pelo processador 26,0 h (só a fogueira, os planos 22 a 25). A fogueira inteira leva 35,8 h, o prédio da fuga 18,9 h e as
outras locações de 0,25 a 3,6 h cada. O preto (o plano 31 e o meio do 35) não renderiza: a pós põe o preto. O comando, só quando o
dono pedir: `python lab/video/fila_render_t3.py rodar` (retoma de onde parou se for interrompido).

**A folha do trailer inteiro** (um quadro em resolução cheia de cada plano, na ordem): `trailer-03\conferencia\qa_trailer3.png`.

**O que mudou do roteiro, porque o jogo é assim** (nada foi inventado de cenário; o que é cinema está marcado):
- **A ferrovia (12, 13)**: não existe o trem descarrilado; o terminal de carga tem um trem parado, de vagões comidos pela ferrugem
  (só o esqueleto). A porta que a mão abre é de um contêiner da pilha (a folha e a carga são nossas).
- **A base (7, 18)**: não tem torre de vigia (a guarita com o holofote faz o papel) nem garagem perto (o pátio das viaturas faz);
  a lua de lado acende um pouco o portão, que deixou de ser silhueta pura; a lata de munição é nossa (as caixas do jogo ficam a 40 m).
- **O presídio (6, 19)**: não tem torre de vigia (o poste do holofote faz o papel).
- **A indústria (16, 17)**: os "silos" são os tanques da química; o fusível é nosso.
- **O aterro (2)** é um platô em degraus, sem "montanhas"; **a cava da mineradora (3)** tem ~7 m de fundo.
- **O prédio** não tem porta nenhuma: a porta de madeira da fogueira, a porta de aço do 30 e a porta de vidro do saguão do 34 são
  cinema, nossas. O arquivo de aço do 27 também é cinema (não havia no corredor) e cai animado à mão.
- **A fuga**: no 28 a mesa tomba e a câmera fica baixa, de trás; no 29 a criatura aparece por cima das mesas (não dobrando a
  esquina); no 33 ela anda no teto (não desce junto); o 36 termina com o horizonte torto.
- **A linha (1)**: os cabos são nossos (os fios do jogo não vêm no importador).

**Para o dono decidir** (nada disso trava o render):
1. **A criatura do 15** fica pequena na pista (~60 px), vista do alto da torre: lê como "algo que passou". Uma lente mais longa a
   aumenta, mas tira do quadro o telhado do hangar, que mostra que estamos no alto.
2. **A cabeça do 25**, na fresta, lê como uma massa de blocos cor de brasa, não claramente como uma cabeça.
3. **As torres de vigia** do presídio e da base não existem no jogo; o vídeo usa o que existe.
4. **A poeira no feixe** vira pequenas cruzes no quadro parado (o borrão de movimento); em movimento, é poeira.
5. Mais fracos no quadro parado, de propósito ou quase: a pedrinha do 3 (só lê na borda da cava), o saco do 2 (uma folha de plástico
   escura), o 19 (o mais escuro da lanterna), a mesa que tomba no 28 (lê como "algo grande caindo"), o clarão do vidro no 34.

**O custo**: ~5,0 M tokens dos 13 agentes (a estimativa era de 4,5 a 7 M). Na cota da conta, a semanal do plano antigo foi de 7% a
67% (60 pontos, com as outras sessões do dono na mesma conta: passou da estimativa de 22 a 36 pontos, e o dono foi avisado); depois
da mudança de plano do dono (24/10/2026), de 6% a 13%. O relógio: de 22/10 20:31 a 24/10 05:47, com as esperas da cota no meio.

### O render em blocos de horas (28/10/2026)

**O pedido do dono:** não dá para deixar o computador ligado 3 dias, só algumas horas por vez; renderizar aos poucos e juntar tudo
num vídeo; o render tem de acabar em **30/10/2026 às 07:30**; e se ele mandar parar antes, parar com segurança, sem corromper nem
perder qualidade. Ele falou em "cerca de 35 horas de render": as 35 h são o relógio até o prazo (28/10 20:22 a 30/10 07:30, 35,1 h);
o render completo é 73,5 h.

**O que foi feito** (`lab/video/render_blocos_t3.py`, testado em 28/10/2026 numa pasta à parte):
- **Blocos**: `iniciar --horas 3` (ou `--ate 23:30`) roda um bloco; os quadros ficam em `quadros\<cena>\`, os mesmos da fila, então o
  próximo bloco pula o que está pronto e "juntar tudo" é juntar a pasta (`juntar`: o vídeo bruto com a música, quadro que falta em
  preto). `agendar "2026-10-28 22:00" 4` marca um bloco (acorda o computador).
- **Parada segura**: dentro do Blender, depois de gravar cada quadro, ele decide se o PRÓXIMO cabe antes do limite (o menor entre o
  fim do bloco e o prazo, com 10 % de folga) e se existe o arquivo `render\PARAR`; senão sai com o quadro já gravado. Testado: o
  PARAR parou depois do quadro 136, o bloco de 2 min parou sozinho sem começar quadro que não cabia, e o bloco seguinte recomeçou no 137.
  `parar` espera o quadro em andamento (até ~9 min nos do Cycles); `parar --forcar` mata na hora e só o quadro em andamento se perde.
- **Integridade**: antes de cada bloco, todo PNG vazio ou sem o fecho `IEND` (cortado por um kill) é apagado e refeito.
- **O prazo**: duas tarefas do Windows (`DevilsDen_Render_PARAR_prazo` às 07:30 e `DevilsDen_Render_FORCAR_prazo` às 07:45 do dia 30);
  o controlador também recusa iniciar depois do prazo e mata um Blender que passe 10 min do limite.
- **Atalhos** (na área de trabalho, pasta "Render Trailer 3", e em `trailer-03\render\`): `RENDER_1_INICIAR_BLOCO`, `RENDER_2_PARAR`,
  `RENDER_2b_PARAR_AGORA`, `RENDER_3_STATUS`, `RENDER_4_JUNTAR_VIDEO`. Funcionam sem o Claude.
- **Perfis de qualidade** (medidos em 28/10/2026, `render\perfis.json`): final (128 amostras) 73,5 h; **equilibrado** (EEVEE 64, Cycles
  64) ~35,6 h; **rápido** (EEVEE 48, Cycles 32) ~25,4 h. Fatores sobre o final: EEVEE 0,38 (48) e 0,45 (64); Cycles 0,28 (32) e 0,54
  (64). Lado a lado, a diferença é quase invisível nos quadros da fogueira (`medida\perfis\comparacao.png`). Cada quadro grava o perfil
  em `render\frames.jsonl`; rodar de novo num perfil maior refaz só os quadros de perfil menor ("melhorar").

### A pós (29/10/2026)

`lab/video/pos_t3.py`, no molde do `pos_t2.py`. Os 1.663 quadros do render (perfil rápido) entram pelo número do quadro (= o tempo, 24 qps);
o plano 31 e o meio do 35 são preto; o letreiro (37 e 38) é feito na pós. **80,00 s, 1.920 quadros, vídeo e áudio com a mesma
duração.** A visão noturna é verde fósforo (a luminância, as altas luzes estouradas com bloom, grão que muda a cada quadro, vinheta,
linhas finas), nos planos 10, 13, 15, 17, 29, 33, 35 (de 1680 em diante) e 36; a criatura segue um vazio preto. O glitch vem em
rajadas (165 quadros): raro na introdução, mais na busca, quase nada na fogueira, forte na fuga e nos cortes dela, mais ainda quando
a lanterna falha (19, 34, 35); o bote do 36 se desfaz até o letreiro, que entra de pancada em 71,75 s (quadro 1722) sobre o último
quadro do 36 desfocado e escurecido; o preto vem em 78,6 s (quadro 1886), com a criatura perto no fim. A música para em 41,58 s
(o quadro 998, m = 49,58) e volta em 49,6 s; a voz é a 2ª tomada curta, de ~1,2 a ~10,6 s, 6,5 dB acima do fundo da introdução. Os
níveis medidos estão no diário (`producao.md`) e em `trailer-03\som
iveis.txt`. Os mp4 (fora do Git): `docs/video/reels/trailer-03-terror/`.
**Ficou fraco / a decidir:** o som foi medido, não ouvido (o dono ouve primeiro); a porta rangendo e o crepitar saem baixos em
valor absoluto, mas são o som mais forte da pausa; a mesa que tomba (28) tem o efeito ~18 dB abaixo da música no pico dela.

### A legenda do Instagram (29/10/2026)

**O pedido do dono:** a legenda do post, "seguindo exatamente a mesma estrutura de legenda que nós utilizamos para os outros dois
trailers" ([[02-nomes-e-legendas]]): o título, o gancho dentro dos ~125 caracteres, o contexto, a pergunta de suspense (que puxa o
Trailer 4), o Diário de Desenvolvimento só com o que aparece no vídeo, o rodapé e as 5 hashtags. **1772 caracteres** (o limite é 2.200).

**O que ficou de fora de propósito:** a lore do vírus noturno e o Dia Z (o dono só disse que o jogo "ainda não tem" a criatura; a
legenda a trata como cinema e não conta a origem: se ele quiser, entra no contexto); os biomas e as modificações (sem novidade neste
vídeo: a seção sai, como manda o molde). O que é cinema está dito no rodapé (o soldado, a criatura, a fogueira, as portas, os objetos,
as animações), para o "nada inventado" do dono valer também aqui. O crédito do ElevenLabs cobre a narração e os efeitos sonoros.
Os lugares da lista são os que aparecem nos 36 planos; o metrô não aparece e não entra.

```
☢️ DEVILS DEN · TRAILER 3 | Alpha 1.0

Quando o sol some, as estruturas esquecidas fora das cidades deixam de estar vazias. Uma lanterna, um corredor escuro... e algo que não quer ser visto.

Este trailer sai das cidades e entra nos lugares que o mundo abandonou depois do holocausto nuclear: o posto da estrada, o aeroporto, o presídio, a base militar, a ferrovia, a indústria. À noite, a única luz é a que você carrega. E ela pode apagar.

E o que acontece quando o sol volta a nascer? 👁️

📓 DIÁRIO DE DESENVOLVIMENTO · Alpha 1.0

🏙️ O mundo depois do fim
Os lugares fora das cidades:
• Linhas de alta tensão
• Aterro sanitário
• Mineradora, com a cava
• Avião caído no ermo
• Aeroporto, com a torre de controle e o hangar
• Presídio, com o alambrado e as celas
• Base militar, com o portão, o paiol e o pátio das viaturas
• Posto de estrada, com a loja e as bombas
• Ferrovia, com o terminal de carga e os contêineres
• Distrito industrial, com a sala de controle e os tanques
• Prédio de escritórios, com a escada e os corredores

🔜 Próximos passos
O Trailer 4 mostra os biomas e as catástrofes que moldam o mundo, do amanhecer à erupção. O terror da noite, o Fear The Reaper, vem depois.

🎬 Os cenários vêm de mundos gerados pelo próprio modpack, bloco a bloco: nenhum foi montado à mão. O soldado, a criatura, a fogueira, as portas e os objetos que ele usa são cinematográficos, e as animações deste trailer também: nada disso existe no jogo ainda.
🧱 Minecraft Java 1.20.1 · Fabric
📦 Em breve na CurseForge
🎵 Ghostemane: Bonesaw
🎙️ Narração e sons gerados no ElevenLabs (elevenlabs.io)
Não é um produto oficial do Minecraft. Não é aprovado pela Mojang nem pela Microsoft, nem associado a elas.

#DevilsDen #Minecraft #Modpack #MinecraftMods #PosApocaliptico
```

Vizinhos: [[trailers-2-3-4]] · [[trailer-02-decoracoes]] · [[trailer-04-biomas]] · [[../lore/02-o-virus-noturno]]   Origem: [[lancamentos-e-trailers]] · [[virus-noturno-e-dia-z]]
