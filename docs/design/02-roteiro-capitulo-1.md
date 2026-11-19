---
title: Roteiro do capítulo 1 — os mods, como conversam, e os marcos
atualizado: 14/11/2026
cobre: o plano de construção da ambientação (mods, dependências, estrutura do código, marcos com critério de pronto e situação de cada um)
---

# Roteiro do capítulo 1

O pedido está em [[01-capitulo-1-ambientacao]]. Este documento é o **plano**: o que vamos
construir, em que ordem, e como saber que ficou pronto. Ele é atualizado ao fim de cada marco. O
que já existe e funciona vai para [[../arquitetura/00-mapa]].

## Os mods

Vários mods que se conversam, como o dono pediu. Nomes internos em português, sem acento
([[ids-em-portugues]]).

| mod (id) | nome no jogo | faz | depende de |
|---|---|---|---|
| devilsden_nucleo | Devils Den: Núcleo | o relógio das estações; o registro de **zonas** (cratera, cidade, área radioativa); utilidades comuns | Fabric API |
| devilsden_terra | Devils Den: Terra | o tipo de mundo, o terreno sem água, os biomas, os blocos de base (areia queimada, madeira morta) e as árvores mortas | núcleo |
| devilsden_atmosfera | Devils Den: Atmosfera | neblina da manhã na cor do bioma; cinzas e vento; chuva ácida só na Floresta Morta e no Leito Seco; tempestades de areia e de poeira, raios secos, terremotos e a grande erupção | núcleo, terra |
| devilsden_ruinas | Devils Den: Ruínas | cidades, estradas, prédios, postes, entulho e carros abandonados | núcleo, terra |
| devilsden_crateras | Devils Den: Crateras | as zonas de impacto, raras, que sobrescrevem as cidades | núcleo, terra |
| devilsden_radiacao | Devils Den: Radiação | a exposição, o acúmulo e os efeitos, somando as fontes registradas no núcleo | núcleo |
| devilsden_temperatura | Devils Den: Temperatura | a temperatura do jogador por bioma, estação, hora, altitude e abrigo; o calor e o frio que matam | núcleo |
| devilsden_flora | Devils Den: Flora (proposta do agente) | plantas mutantes, carnívoras, fungos que se espalham | núcleo, terra |
| devilsden_dev | (só para testes, **fora do pack**) | cria o mundo sozinho, gera o mapa visto de cima, conta blocos, tira fotos e força eventos | todos |

### Como eles conversam

- **Pelo núcleo, e não um direto no outro.** A exceção é a Terra, que é a base de blocos e biomas.
  - "Que estação é agora?" → o núcleo responde.
  - "Este lugar é zona de quê?" → o núcleo guarda o registro de zonas. As Crateras registram as
    delas. As Ruínas perguntam antes de construir, e é assim que a cratera "sobrescreve" a
    cidade. A Radiação soma todas as fontes.
  - A Temperatura pergunta ao núcleo os modificadores de ambiente que outros registram (por
    exemplo, a tempestade de areia esquenta).
- **Por tags de bioma e de bloco (dados).** Exemplo: uma tag "desértico" diz à Atmosfera onde há
  tempestade de areia.
- **Por quê:** assim um mod pode sair do pack sem quebrar os outros, e cada um pode ser testado
  sozinho.

### A estrutura do código (proposta do agente)

- `mods/` vira um **build Gradle multi-projeto**: um subprojeto por mod, cada um gerando o próprio
  jar, com as versões num único `gradle.properties`.
- O `devilsden_dev` é quem abre o jogo de teste com todos os mods juntos.
- O `lab/mod-teste/` continua como está: é a prova do ambiente.
- Técnica, pela pesquisa de 03/10/2026:
  - dependência entre subprojetos pela configuração namedElements, mais a saída do conjunto
    `client` à parte;
  - nunca usar modImplementation entre subprojetos (issue 1049 do Loom).

### O que copiar como técnica (inspiração, sem dependência)

- **Do Lost Cities:**
  - a cidade é uma *feature* que roda chunk a chunk, numa grade de chunks;
  - prédios alinhados ao chunk, com andares fixos;
  - paletas com variante "danificada";
  - explosões sorteadas por chunk, que espalham destroços para os vizinhos;
  - ruínas que cortam o topo dos prédios.
- **Do RoadWeaver:** planejar a rede de estradas ligando os vizinhos mais próximos, e só depois
  traçar.
- **Do próprio Minecraft 1.20.1:**
  - os processadores de estrutura block_rot (deterioração) e rule (troca aleatória de blocos),
    os mesmos das ruínas vanilla;
  - o sistema de animação do camelo, para os carros;
  - funções de densidade, para cavar as crateras no próprio terreno.

## Como eu "vejo" o mundo (para mostrar ao dono)

O `devilsden_dev` faz tudo sozinho: cria um mundo com semente fixa, gera uma área, salva um
**mapa visto de cima** (blocos e biomas, em PNG), salva uma **contagem** (blocos de água, de lava,
área de cada bioma, alturas, mobs) e tira **fotos** em pontos marcados. O agente lê as imagens e
os números, e o dono aprova pelas fotos.

⚠ Cada rodada abre a janela do Minecraft na tela do dono por alguns minutos.

## Os marcos

Ao fim de cada marco: os documentos de arquitetura do que foi feito, a memória datada, a lição
(se houver), `python lab/t_docs.py` passando, e um commit.

### M0 — Fundação · ✅ concluído em 03/10/2026
- **Resultado:**
  - build com núcleo, terra e dev em 57 s, e 12 testes passando;
  - uma rodada automática gerou mapa, contagem e foto de um mundo comum em cerca de 1 min;
  - de quebra, duas lições: o OneDrive trava pastas de build (tudo que é gerado saiu dele), e a
    altura do chunk já é o topo.
- **Como funciona hoje:** [[../arquitetura/04-os-mods-do-pack]] · [[../arquitetura/05-ferramentas-de-teste]].
- O plano original do marco, mantido como registro:
- O multi-projeto em `mods/`, com núcleo, terra (vazio) e dev. O build gera os jars.
- O `devilsden_dev` com:
  - mundo automático (semente fixa);
  - mapa PNG visto de cima (blocos, biomas e altura);
  - contagem em JSON;
  - fotos automáticas;
  - saída do jogo sozinho ao terminar.
- Testes de lógica pura (JUnit) rodando no build.
- **Pronto quando:** gradlew.bat build passa com todos os jars, e uma rodada automática gera mapa,
  contagem e fotos de um mundo comum, que o agente lê.

### M1 — O chão do mundo (Terra) · ✅ APROVADO pelo dono em 03/10/2026
- **Medido:**
  - 0 blocos de água em 1.024×1.024 blocos, em três rodadas;
  - os 5 biomas em proporção calibrada (35/24/17/16/8%), todos a até 544 m do início;
  - 94% do chão entre Y 48 e 79;
  - nenhum mob (só blocos caindo).
- **Fotos (aprovadas):** `docs/design/fotos/m1/prancha-m1.png`. Os refinamentos que o dono pediu
  ao aprovar viraram o M1d, logo abaixo.
- **Achados do marco:** o mundo pedia backup a cada abertura (resolvido no Terra), e os biomas no
  chute deram 70% de ermo (agora são calibrados).
- **Em aberto para o dono:** as manchas de granito, diorito e cobre na pedra do ermo (0,4% da
  superfície); e se ele quer mais montanhas (hoje quase não há).
- **Como funciona:** [[../arquitetura/06-o-chao-do-mundo]].
- O plano original do marco, mantido como registro:
- **Tipo de mundo Devils Den** como padrão da tela de criação e do servidor.
- **Terreno:**
  - nível do mar no fundo do mundo, sem reservas de água subterrâneas, sem nascentes e sem
    nenhuma feature que ponha água;
  - plano, com poucas montanhas.
- **Biomas v1 (proposta do agente; o dono confirma pelas fotos):**
  - **Ermo de Pedra:** pedra lisa, pedregulho e cascalho; plano. ("Pedra lisa" aqui é a pedra
    comum: ver a correção do dono no M1d.)
  - **Deserto Queimado:** areia queimada, dunas baixas.
  - **Terras Vulcânicas:** basalto, pedra-negra, magma e lava.
  - **Leito Seco:** antigo fundo de mar, com cascalho (a argila saiu em 07/10/2026, a pedido do dono); são as "praias de cascalho".
  - **Floresta Morta:** as árvores mortas.
  - Cada um com a própria cor de neblina e de céu.
- **Blocos:**
  - **areia queimada:** cai como areia e vira vidro no forno;
  - **tronco morto** e **tábuas mortas:** funcionam em todas as receitas de madeira;
  - texturas geradas por código.
- **Árvores mortas** sem folhas.
- **Nenhum mob comum.** Isso inclui phantoms, mercadores e patrulhas. Nenhuma estrutura vanilla.
- **Pronto quando:**
  - **0 blocos de água** contados numa área de 1024×1024 blocos;
  - os 5 biomas aparecem no mapa;
  - nenhum mob comum na contagem;
  - a maior parte do terreno é plana, pelo histograma de altura (a meta exata se fecha com as
    primeiras fotos);
  - **o dono aprova as fotos** de cada bioma.

### M1d — Refinamentos pedidos pelo dono · ✅ feito em 03/10/2026, aguardando o retorno do dono
- **O pedido:** [[01-capitulo-1-ambientacao]], seção "Pedidos depois de aprovar o M1".
- **Feito:**
  - os quatro líquidos (água contaminada, água radioativa, lava, magma radioativo), com baldes e
    raridades;
  - o leito seco destruído (ravinas 5×, crateras, espinhos de rocha);
  - a rocha destruída e a mistura nova do chão do ermo;
  - biomas com cerca de 1/3 do tamanho do jogo.
- **Medido:**
  - água comum 0;
  - mobs 0;
  - biomas 31/27/16/16/10%;
  - troca de bioma a cada 224 blocos (52 s andando);
  - 9 manchas da torre (32 chunks);
  - ermo com pedra 39%, rocha 32%, cascalho 12%, pedra lisa 8% e pedregulho 7%.
- **Fotos:** `docs/design/fotos/m1d/prancha-m1d.png`.
- **Respondido pelo dono (03/10/2026):** a "pedra lisa" era a pedra comum. As lajotas (o bloco Pedra
  Lisa do jogo) saíram, e o ermo ficou com quatro blocos. Medido na rodada M1g: pedra 47%, rocha
  destruída 32%, cascalho 12% e pedregulho 7%, e nenhuma Pedra Lisa. Antes e depois:
  `docs/design/fotos/m1g/antes-e-depois.png`.
- **Para o dono decidir:**
  - o tamanho dos biomas: menor (mais variedade da torre, mas trocas rápidas) ou fica?
  - os espinhos: forma e frequência;
  - os efeitos provisórios dos líquidos;
  - as manchas de minério na pedra do ermo (pendente do M1): cerca de 2% do chão na rodada M1g,
    somando granito, andesito, diorito, carvão e cobre.
- **Também pendente:** o brainstorm de blocos novos, sem prioridade.
- **Como funciona:** [[../arquitetura/06-o-chao-do-mundo]].

### M1h — O vulcão, a proporção nova e o mundo sem minérios · ✅ feito em 03/10/2026, aguardando o retorno do dono
- **O pedido:** [[01-capitulo-1-ambientacao]], seção "O bioma vulcânico e a nova proporção". Ele
  respondeu às perguntas do M1d:
  - espinhos, crateras e líquidos ficam como estão;
  - os minérios saem todos;
  - as montanhas ficam como estão, exceto o vulcão;
  - o tamanho dos biomas virou a escala de raridade.
- **Feito:**
  - o bioma vulcânico por geometria: um vulcão por quadrado de 4 km, região de ~1 km, cone de 100
    blocos;
  - a caldeira de magma radioativo;
  - crateras de lava com erupções (bombas e lava passageira que some);
  - o fogo verde sobre a escória radioativa e a coluna de fumaça;
  - a proporção nova, calibrada;
  - zero minério.
- **Medido:**
  - biomas em 33×33 km: leito 41,6%, deserto 20,2%, ermo 18,8%, floresta 14,3%, vulcânico 5,1%
    (pedido: 40/20/20/15/5);
  - região vulcânica atravessada em 896 blocos (mediana);
  - topo do vulcão em Y 172, com o chão em volta na média Y 77;
  - 124 crateras por vulcão;
  - 0 minério, 0 água comum e 0 mobs em 1.200×1.200 blocos.
- **Fotos:** `docs/design/fotos/m1h/prancha-m1h.png`.
- **Respondido pelo dono (03/10/2026):**
  - os minérios voltam no futuro, como minérios do próprio mod;
  - o Nether "será desligado completamente" (feito no M2, abaixo);
  - o evento do vulcão (a grande erupção) entrou no M2.
- **Pendente do M1d:** o brainstorm de blocos novos, sem prioridade.

### M2 — Atmosfera e clima · ✅ feito em 03/10/2026, aguardando o retorno do dono
- **O pedido:** [[01-capitulo-1-ambientacao]], seção "O M2 em detalhe":
  - neblina densa na cor do bioma, só de manhã, dissipando ao longo do dia;
  - cinzas no ar e sons de ambiente;
  - chuva ácida só na Floresta Morta e no Leito Seco: fere o jogador e os mobs passivos, mata
    plantação exposta, contamina a água;
  - eventos: tempestade de areia (deserto; tira visão e velocidade, menos em ambiente fechado),
    tempestade de poeira (ermo), raios secos e terremoto (qualquer bioma), e a grande erupção do
    vulcão (cinzas que tapam a visão, tremor, crateras de lava);
  - o Nether desligado.
- **Feito:**
  - o mod novo `devilsden_atmosfera`, que fala com a Terra pelas tags de bioma;
  - sons e partículas nossos;
  - o comando /clima, que força cada evento;
  - o Nether desligado na Terra.
- **Como funciona:** [[../arquitetura/07-a-atmosfera]].
- **Pronto quando:** o dono aprova as fotos de cada evento e o que mede cada pedido.
- **Ajustes do dono (04/10/2026), feitos no mesmo dia:**
  - os raios secos fecham e escurecem o céu;
  - debaixo de teto, o interior fica limpo e a tempestade continua do lado de fora do vidro.
  - Fotos: `docs/design/fotos/m2/` (raios_antes, raios_ceu_fechado, areia_de_dentro,
    areia_de_fora).
  - O dono: "com esses dois ajustes, a gente pode seguir para o M3".

### M3 — Cidades e estradas · em andamento (o dono mandou seguir em 04/10/2026)
- **O pedido:** [[01-capitulo-1-ambientacao]], seções "3. Cidades, estradas e ruínas" e "O M3 em
  detalhe".
- **O mod novo `devilsden_ruinas`** (núcleo, terra). Ele põe as estradas e os povoados nos biomas
  da Terra por modificação de bioma, sem mexer nos arquivos dela, como a Atmosfera.
- **Proposta do agente: quatro passos, cada um com fotos para o dono:**
  - **M3a — Povoados e estradas:**
    - onde nasce cada povoado: grades sorteadas pela semente, como os vulcões, para preencher o
      mapa sem amontoar nem deixar vazio. Proposta de densidade: ruína ~1 a cada km², vila ~1 a
      cada 2 a 3 km, metrópole ~1 a cada 8 a 9 km; nada dentro dos vulcões;
    - as rodovias ligando cada vila ou metrópole às duas mais perto;
    - asfalto que muda com o bioma (arenoso no deserto, empoeirado no ermo);
    - buracos, trechos sumidos, postes quebrados, aterro, corte e pontes com pilares.
  - **M3b — As ruínas e as vilas:** cascas de prédios, paredes de pé, entulho; ruas com calçada
    nas vilas.
  - **M3c — Os prédios especiais e as metrópoles:** posto, loja de conveniência, mercado,
    hospital, delegacia, escola e shopping, soltos pelo caminho e nas cidades; prédios altos e
    quebrados nas metrópoles.
  - **M3d — O loot: APROVADO pelo dono em 06/10/2026** (o detalhe está mais abaixo, depois do M3c).
    Com ele, o M3 inteiro está aprovado.
- **Pronto quando:** o dono aprova as fotos de cada passo.
- **M3a APROVADO pelo dono em 04/10/2026** ("Gostei das estradas, pode seguir para o M3b"), sem
  mudar nenhum número. Como funciona: [[../arquitetura/08-cidades-e-estradas]].
  - **O que ficou:**
    - o mapa dos povoados (ruínas, vilas e metrópoles), por enquanto só o lugar de cada um;
    - as rodovias ligando cada vila e metrópole às duas mais perto, construídas no mundo, com
      asfalto arenoso no deserto, empoeirado no ermo e rachado no leito e na floresta;
    - buracos, borda esfarelada, trechos destruídos e cobertos pelo bioma, faixa amarela apagada;
    - aterro, corte com rampas, pontes de concreto com pilares e mureta quebrada;
    - postes inteiros, quebrados, caídos ou sumidos, com a luminária apagada.
  - **Medido** (rodada m3a-estradas, mundo teste_m3c, semente 20261003; mapa de 32×32 km):
    - 12 metrópoles, 164 vilas, 1.002 ruínas e 381,7 km de rodovia;
    - de qualquer ponto até a estrada ou o povoado mais perto: 382 blocos em média, 833 em 95%
      dos pontos; o maior vazio, 1.466 blocos;
    - a subida da estrada nunca passa de 1 bloco a cada 3 (GreideTest).
  - **A 1a rodada achou defeitos**, corrigidos antes das fotos finais:
    - o asfalto do deserto e o do ermo, claros demais, sumiam no chão;
    - na encosta íngreme, a estrada virava escada;
    - o galho da árvore cortada ficava voando;
    - o estrago cobria demais a pista.
  - **Fotos:** `docs/design/fotos/m3a/prancha-m3a.png` e o mapa `mapa-povoados.png`.
  - A densidade (das ruínas, das vilas e das metrópoles), a largura da pista (7 blocos), o estrago
    e a cor dos asfaltos eram proposta do agente; o dono aprovou como estão.
- **M3b feito em 04/10/2026, aguardando o dono.** Como funciona: [[../arquitetura/08-cidades-e-estradas]].
  Fotos: `docs/design/fotos/m3b/prancha-m3b.png` e a planta `planta-da-vila.png`. Medido: uma vila
  de raio 106 com 55 trechos de rua, 50 prédios e a praça; ruínas com 1,9 prédio em média. Duas
  rodadas: na 1ª, quase nenhum prédio tinha telhado; na 2ª, 12% sobram quase inteiros.
  A proposta (o dono mandou seguir em 04/10/2026), a partir do pedido
  ("prédios em ruínas e pedaços destruídos: entulho que o jogador nem reconhece, porque houve
  explosões"; "calçadas, postes de iluminação quebrados no caminho, elementos urbanos"):
  - **As vilas:**
    - ruas em grade dentro do círculo da vila, com uma praça no centro, onde as rodovias chegam;
    - quarteirões de 32 a 40 blocos;
    - ruas de 5 blocos de asfalto, com calçada de 2 de cada lado (meio bloco acima da rua, o
      meio-fio) e postes.
  - **Os prédios:** casas de 1 ou 2 andares, sobrados de 2 a 4, esqueletos de concreto (só pilares
    e lajes) e lotes onde só sobrou o muro. Estilo misto, sem país. O material muda com o bioma:
    reboco, tijolo queimado, concreto, madeira morta.
  - **O estrago:**
    - o alto dos prédios cortado e as paredes caídas;
    - janelas sem vidro ou com vidro quebrado;
    - explosões que arrancam pedaços dos prédios e espalham entulho em volta.
  - **As ruínas soltas:** 1 a 3 prédios bem destruídos e entulho, no meio do nada.
  - **Sem bloco voando:** a parede só fica em pé onde a de baixo ficou; a laje, só onde há parede
    dos lados.
  - **O loot fica para o M3d** (os baús).
- **M3b APROVADO pelo dono em 06/10/2026**: a quantidade, os prédios e os estilos de cada bioma. O
  pedido seguinte está em [[01-capitulo-1-ambientacao]], "Depois do M3b: prédios de verdade".
- **O M3c refeito em três passos (proposta do agente, 06/10/2026):**
  - **M3c1 — Prédios completos e variados: APROVADO pelo dono em 06/10/2026** ("Gostei dos
    prédios, pode seguir para o M3c2"). Fotos:
    `docs/design/fotos/m3c1/prancha-m3c1.png`. Medido: 200 casas do mesmo tamanho, 200 desenhos
    diferentes; 400 prédios sorteados sem nenhuma peça solta; a escada chega em todos os andares.
    O que foi feito:
    - um gerador novo que desenha o prédio inteiro antes de pôr no mundo: paredes, lajes, telhado,
      escada interna entre os andares, janelas com restos de vidro, porta;
    - variedade de verdade: largura, altura, telhado (duas águas com telha, laje com mureta),
      padrão de janelas, sacadas, chaminé, caixa d'água, ar-condicionado, muro com portão;
    - o estrago: onde o concreto caiu, ficam as vigas de metal e os vergalhões; dentro, entulho;
    - sem bloco voando: o que ficar solto depois do estrago cai e vira entulho no andar de baixo.
  - **M3c2 — Os estabelecimentos: APROVADO pelo dono em 06/10/2026** ("Gostei dos estabelecimentos,
    pode seguir para o M3c3"), sem pedir mudança: os doze tipos, as quantidades e os letreiros só com
    desenho ficam como propostos. Fotos:
    `docs/design/fotos/m3c2/prancha-m3c2.png`. Como funciona: [[../arquitetura/08-cidades-e-estradas]].
    O que foi feito:
    - doze tipos, cada um com a cara do que era: loja de rua, farmácia, loja de conveniência, posto
      de gasolina, mercado, hospital, delegacia, escola e shopping, mais igreja, corpo de bombeiros e
      galpão (os três, proposta do agente). O posto tem a cobertura, as ilhas com as bombas, a loja e
      o totem; o hospital, a cruz vermelha, a marquise das ambulâncias e o heliponto; a escola, a
      galeria e a quadra com as traves; o shopping, o átrio e as lojas por dentro;
    - diferentes das casas no tamanho (os grandes ocupam um quarteirão inteiro), no material (o
      hospital é branco, o galpão é de chapa, a escola de tijolo ou reboco) e na cara (a faixa de
      painel colorido, o letreiro, o vidro fumê, a porta de aço, o toldo);
    - onde ficam: os grandes nos quarteirões das vilas; as lojas de rua, as farmácias e as
      conveniências nos lotes da rua principal e perto da praça; os postos na beira das rodovias
      (na entrada das vilas e no caminho); e, em 18% dos lugares de ruína, um estabelecimento sozinho
      no ermo, "como se realmente tudo em volta fosse completamente evaporado e só sobrassem elas";
    - 25 blocos novos: o painel de fachada em cinco cores, oito letreiros sem palavras (a cruz
      vermelha, a cruz verde, a bomba, o carrinho, a estrela, o livro, a chama e a etiqueta de preço),
      o toldo listrado em três cores, a bomba de combustível, a porta de aço, o alambrado, o vidro
      fumê, o piso da quadra e a faixa dela, a bandeira rasgada, os pneus e o tambor;
    - continuam valendo os pedidos do M3c1: a escada até os andares de cima, o vidro nas janelas, o
      entulho dentro (agora em montes) e nada voando.
    - Medido: 600 estabelecimentos sorteados sem nenhuma peça solta; 100 postos (e 100 mercados,
      e 100 lojas) do mesmo tamanho, 100 desenhos diferentes; a escada chega em todos os andares; a
      até 4 km da vila de teste, 46 estabelecimentos (38 nas vilas, 6 soltos no ermo e 2 postos).
    - Foram três rodadas no jogo e uma de retoques. A 1ª achou um monte de terra na frente da
      delegacia (a faixa de chão que sobra entre a rua e o quarteirão da praça:
      [[../aprendizados/a-faixa-que-sobra-mostra-o-morro]]); a 2ª e a 3ª, a escola sem lugar para a
      quadra, o entulho espalhado demais no shopping (agora em montes) e poucos postos. Na prévia das
      texturas, o livro e a sacola liam como outra coisa ([[../aprendizados/o-icone-pequeno-engana]]).
  - **M3c3 — As metrópoles: APROVADO pelo dono em 06/10/2026, com o ajuste** ("Gostei do ajuste,
    excelente trabalho. Pode seguir para o M3d"). Antes, ele tinha aprovado a avenida, as torres, as
    zonas e a cidade no morro e pedido o ajuste no estrago. O pedido está em
    [[01-capitulo-1-ambientacao]], "O M3c3 visto pelo dono". O ajuste (proposta do agente):
    - o aço não aparece mais em todas as torres nem só no alto: cada prédio de andares sorteia o
      estrago pelo índice de destruição (1 − estado): o alto que cai (até 75%), as feridas em
      qualquer andar (um trecho de 1 a 3 andares de uma fachada sem o concreto, com as vigas à
      mostra) e, às vezes, o desabamento de um lado (até 15%: de 30% a 65% do prédio cai a partir
      de um andar qualquer, com o aço para fora na quebra e o monte de entulho no meio da rua);
    - medido: em 120 torres, 76 com o aço no alto, 81 com o aço nos andares de baixo e 13 sem aço
      à mostra; 6,6% dos prédios de andares desabados de um lado; 25 na metrópole de teste. Fotos:
      `docs/design/fotos/m3c3/prancha-m3c3-ajuste.png`.
    Antes do ajuste: o pedido do dono foi "raramente, colocar metrópoles, cidades grandes"
    (04/10/2026) e os "prédios altos e quebrados" do M3; o resto é proposta do agente. Fotos:
    `docs/design/fotos/m3c3/prancha-m3c3.png`, com a planta da metrópole. Como funciona:
    [[../arquitetura/08-cidades-e-estradas]]. O que foi feito:
    - a cidade grande em grade, com quarteirões de 46 a 57 blocos, as avenidas largas (a cruz do
      centro e cada terceira linha, com o canteiro central e as árvores mortas) e a praça grande no
      cruzamento delas;
    - do centro para fora: as torres de 10 a 28 andares (com pele de vidro ou janelas em fita, o
      saguão, o núcleo com a escada e o poço do elevador, às vezes escalonadas ou com heliponto), os
      edifícios de apartamentos (com sacadas, aparelhos de ar e o térreo de lojas, pilotis ou
      portaria), depois os sobrados e as casas, e os galpões na borda;
    - os quarteirões inteiros: torres na praça seca perto do centro, os estabelecimentos grandes do
      M3c2, parques secos (a fonte vazia, os caminhos, as árvores mortas) e estacionamentos;
    - o estrago: no alto dos prédios altos, sobrava só o esqueleto de aço (o pedido do M3c; o ajuste
      tirou o "sempre no alto"), e as explosões são mais e mais altas que as das vilas;
    - o chão da cidade aplainado (as ruas sobem no máximo 1 bloco a cada 12, e o chão entre elas
      acompanha), e as rodovias que chegam terminam na primeira rua, em vez de cortar a cidade.
    - Medido: numa metrópole de teste, 202 edifícios e 57 torres (17 delas de 10 andares ou mais no
      centro); 60 torres do mesmo tamanho, 60 desenhos diferentes; o chão aplainado sem degrau de
      mais de 1 bloco entre vizinhos. No mundo de teste, a metrópole de raio 485 tem 238 edifícios e
      64 torres. Na primeira vez que a câmera chega perto dela, o servidor para uns 5 s.
    - Foram duas rodadas no jogo e uma de retoques. A 1ª achou as rodovias cortando o centro na
      diagonal até a praça e a cidade sobre o morro (montes de terra entre a calçada e os prédios, o
      parque num caixote acima da rua): entraram o fim da rodovia na primeira rua e o chão
      aplainado. Os retoques refizeram duas fotos.

### M3d — O loot (APROVADO pelo dono em 06/10/2026)
O dono: "por enquanto, está ótimo já ter trabalhado na lógica de distribuição do loot pelo mapa". O
loot passará por um **overhaul**: sem os baús do jogo, só móveis (armários, estantes, gabinetes,
mesas, bolsas) com os itens exclusivos do modpack ([[loot-overhaul-futuro]]). O que fica é a lógica
de onde e quantos.
Fotos: `docs/design/fotos/m3d/prancha-m3d.png`. Como funciona: [[../arquitetura/08-cidades-e-estradas]],
"O loot". Medido: por prédio quase inteiro, a casa tem 0,5 guardado em média e o shopping 6,4; o
prédio destruído guarda quase metade do inteiro; cada guardado traz de 2 a 5 pilhas (o mercado, mais);
a metrópole de teste tem 967 guardados em 979 prédios, 16% saqueados. A proposta (o dono mandou
seguir em 06/10/2026):
O pedido do dono (04/10/2026): "baús com itens comuns do jogo por tipo de prédio, trocados pelos itens
próprios quando existirem". O resto é **proposta do agente**:
- **Onde:** dentro dos prédios, em cima do piso, encostados numa parede, em andares sorteados (nunca
  na escada nem a céu aberto). Baú na casa, no apartamento, no escritório, na escola, na igreja, na
  delegacia, na farmácia e no hospital; barril (em pé ou caído) no mercado, na conveniência, no
  posto, no galpão e nos bombeiros, misturado com baús.
- **Quantos:** pelo tamanho e pelo tipo, com sorteio (nem todo prédio tem): a casa, um baú em pouco
  mais da metade; o edifício e a torre, perto de um a cada três andares; o mercado, o hospital e o
  shopping, vários. O prédio mais destruído perde parte deles, e uns 15% estão vazios (já saqueados).
- **O quê, por tipo de prédio** (itens do jogo, numa tabela por categoria, para trocar depois pelos
  itens próprios): comida em casa e no mercado (a comida vem do loot: não há animais); remédio na
  farmácia e no hospital (poções, mel, leite, água engarrafada, lã para curativo); combustível no
  posto (carvão vegetal, balde); armas gastas na delegacia; papel e livros na escola e no
  escritório; ferramentas, sucata de ferro e corrente no galpão; balde, machado e couro nos
  bombeiros; vela e livro na igreja; restos de obra no esqueleto e sucata no entulho.
- **Raro:** o balde de água (a água só não é gerada: [[agua-nao-gerada]]), o leite, as poções e as
  ferramentas de ferro. **Nunca:** minério, diamante, esmeralda nem ouro em barra
  ([[sem-minerios-por-enquanto]]: o metal vem da sucata, em pedaços).

### Depois do M3 (ordem proposta; o dono seguiu para o M4 em 06/10/2026)
- **M4 — Carros abandonados (em andamento desde 06/10/2026):** o detalhe está logo abaixo; antes do
  M4b, o ajuste do M4a, o M4A1 (ferrovias, metrô, aeroportos) e o M4A2 (aviões), pedidos pelo dono.
- **M5 — Radiação e crateras:** a mecânica de radiação; crateras raras e gigantes que sobrescrevem
  cidades, com radiação extrema e o melhor loot.
- **M6 — Estações e temperatura:** o relógio das estações; verão que mata, inverno nuclear com
  neve, a regra do deserto.
- **M7 — Flora mutante:** plantas mutantes, plantas carnívoras, fungos que se espalham.

### A ordem depois do M4A2 (o dono, 08/10/2026; [[01-capitulo-1-ambientacao]], "A ordem depois do M4A2, e as animações por último")
As animações (antes previstas no M4b) vão para o fim: são as mais trabalhosas, levam mais tempo e pedem mais do computador. A
ordem do dono depois do M4A2 (os nomes dos marcos são proposta do agente):
1. **M4A3 — Polícia e presídios:** as prisões e os presídios, o ônibus dos presidiários e mais polícia nas ruas, com viaturas
   fazendo bloqueios.
   Situação (16/10/2026): **feito, para o dono revisar** (o plano em `docs/design/estudos/expansao/m4a3-policia-presidios.md`; tudo além do pedido é
   proposta do agente): o PRESÍDIO num quarteirão do anel de fora de ~50% das metrópoles (a muralha com a concertina ou o semiaberto, as
   guaritas com o holofote apagado, a portaria com a eclusa, a administração, os pavilhões das celas, o pátio do banho de sol, o pátio dos
   veículos, o rombo da fuga); o ÔNIBUS DE PRESOS (branco com a faixa da farda e as grades) no pátio de ~60% dos presídios e em 8% das
   delegacias; os BLOQUEIOS POLICIAIS (2 ou 3 viaturas atravessadas, os cones, os cavaletes, a barreira, a fila de carros) nas ruas e
   avenidas das metrópoles (1 + raio / 150, mais um na fachada do presídio) e em 25% das vilas; a viatura na delegacia de 25% para 45%;
   as celas mobiliadas (a cama e a privada). [[../arquitetura/08-cidades-e-estradas]] e [[../arquitetura/09-os-carros]]. Falta rodar o
   roteiro `m4a3` num mundo novo e as fotos. O comboio na rodovia ficou no corte (o plano, 6).
   Situação (16/10/2026): o dono viu as pranchas e achou o presídio excelente, com a ressalva 1 ([[01-capitulo-1-ambientacao]], "As
   ressalvas do dono depois da corrida"): o presídio periférico, como uma base militar, e não no meio de prédios comerciais. **Feito na
   conta, para o dono revisar:** o presídio SAIU do quarteirão da metrópole (a planta da cidade voltou à de antes do M4A3, e o hash dos
   planos da queda voltou ao número de antes) e fica na FRANJA da cidade (de 40 a 140 blocos da borda, ~89 em média), com a frente virada
   para ela, longe das rodovias, das ruínas, dos aeroportos, das pistas, das quedas, dos distritos industriais e das bases militares; em
   volta, a CERCA DE FORA com a concertina e as torres de luz, a FAIXA DE SEGURANÇA aberta e a ESPLANADA com o estacionamento dos
   visitantes, a guarita de fora e o BLOQUEIO POLICIAL (que antes ficava na rua da fachada); o ACESSO asfaltado próprio até a rodovia mais
   perto (reto ou com a curva, em rampa suave). O presídio murado (a muralha, as guaritas, os pavilhões, as celas mobiliadas, o pátio com o
   ônibus de presos) é o mesmo desenho de antes. A frequência: o mesmo dado de ~50%; medido, ~38% das metrópoles (79% das sorteadas
   acharam lugar; antes, no quarteirão, 42,5%). Todos os números são proposta do agente. Revisado no mesmo dia (16/10/2026): o acesso
   termina na altura do asfalto da rodovia (antes, na do chão cru), nunca num pedaço destruído dela, e sai do portão afastando-se do
   lote (antes podia correr colado na cerca da frente); nenhum cone ou cavalete do bloqueio debaixo de uma viatura. Vistos só nas prévias
   da conta; falta rodar o roteiro `m4a3` (refeito, num mundo novo: o presídio isolado com a cidade ao fundo) e as fotos.
2. **M4A4 — As forças militares:** as bases militares e os veículos (jipes, helicópteros, aviões militares, caminhões militares);
   os bloqueios militares bem menos frequentes que os da polícia, nas rodovias, em pontos específicos.
   Situação (15/10/2026): os **veículos** feitos, para o dono revisar (o jipe, o caminhão de tropa, o blindado leve, o helicóptero e
   o caça, na categoria MILITAR fora do trânsito, com a camuflagem, os números pintados, a ferrugem e os amassados; o avião de
   transporte é o turbo-hélice com a pintura militar; a API `Militares` para as etapas seguintes;
   [[../arquitetura/09-os-carros]], "Os veículos militares"); falta rodar o roteiro `m4a4-militares` no jogo e as fotos.
   Situação (16/10/2026): as **bases** e os **bloqueios das rodovias** feitos na conta (a 1ª rodada), para o dono revisar: a base
   militar em ~15% das metrópoles, fora da cidade (o posto, o batalhão e a base aérea com a pista curta e o transporte; a cerca dupla
   com a concertina, a portaria com a cancela e as guaritas, as torres de vigia, os alojamentos, o paiol, o pátio das viaturas
   paradas, avariadas e destruídas, o hangar, o heliponto com o helicóptero, os tanques, os sacos de areia, o estrago), o acesso até a
   rodovia; os bloqueios militares na entrada das metrópoles e no acesso de cada base, ~1 para cada 8 da polícia (as barreiras, os
   sacos de areia, os veículos atravessados, a fila de carros civis antes) ([[../arquitetura/16-as-bases-militares]]). Vistos só nas
   prévias da conta; falta rodar o roteiro `militares-bases` no jogo e as fotos.
   Situação (16/10/2026): a **2ª rodada**, pelas ressalvas do dono depois da corrida ([[01-capitulo-1-ambientacao]], "As ressalvas do
   dono depois da corrida"), feita na conta, para o dono revisar: a **base aérea** mais comum (a metrópole sorteada tenta a base aérea
   primeiro: ~1/3 das bases no relevo dos testes, em qualquer metrópole) e mais marcante (a pista de ~210, a pista de taxiamento, a
   linha de voo com os caças em fila, alguns destruídos, os hangares de chapa em arco com o caça dentro, a torre de controle, os
   helicópteros no pátio e no heliponto, o avião de transporte); o **acampamento** dos soldados (as barracas de lona verde ou areia,
   rasgadas, com as varas, os catres, a mesa dobrável, as caixas, os galões, o varal e o lixo; o ninho de metralhadora vazio) ao lado de
   ~85% dos bloqueios das entradas e de ~2/3 dos dos acessos das bases, e dentro de toda base; a **roda solta** sempre deitada (a ressalva 4,
   [[../arquitetura/09-os-carros]], "As peças soltas"). Os números são proposta do agente. Revisada em 16/10/2026 (o acampamento do
   acesso da base cortado na divisa do chunk, o terreno reservado e o talude da ferrovia; a prova de que a Frota e as peças das rodovias
   saem iguais ao main de antes: [[../arquitetura/16-as-bases-militares]], "A revisão da 2ª rodada"). Vistos só nas prévias da conta;
   falta rodar os roteiros `militares-bases` (num mundo novo, a base aérea e o bloqueio com o acampamento) e `pecas-soltas` (as câmeras
   mais perto).
3. **A fase industrial:** as plantas industriais, um lugar no mapa com fábricas e estruturas industriais (mapear as plantas e os
   componentes).
   Situação (16/10/2026): a **1ª rodada** feita na conta, para o dono revisar (o M4A5, nome do agente; o mapa das plantas no plano
   `docs/design/estudos/expansao/industriais.md`): o distrito industrial em ~1/3 das metrópoles, do lado de uma rodovia de saída (a
   cerca, a portaria, a entrada com o escritório, o refeitório, a caixa d'água e o estacionamento, a espinha e às vezes a cruz, o
   acesso asfaltado até a rodovia), de 2 a 5 plantas (a metalúrgica com o galpão de dente de serra, a chaminé e o alto-forno frio; a
   química com os tanques na bacia seca, as torres, a tubovia e o flare apagado; os silos de grãos ou de cimento com o elevador, a
   esteira e o forno deitado; a subestação com os transformadores, os pórticos e a torre de transmissão) e o armazém, o estado arruinado
   e os veículos parados ([[../arquitetura/15-a-industria]]). Vistos só nas prévias da conta; falta rodar o roteiro `industriais` no
   jogo e as fotos. A montadora, a termelétrica, a fábrica solta das vilas e os blocos novos ficam para a 2ª rodada.
4. **O mod de props:** os blocos de decoração de todas as estruturas das cidades (farmácias, hospitais, mercados, comércios,
   restaurantes, bares, escolas, igrejas), o lixo nas ruas e outros elementos; o loot em móveis ([[loot-overhaul-futuro]]) e os
   interiores ficam aqui.
   Situação (15/10/2026): a **1ª e a 2ª leva** feitas, para o dono revisar (o mod `mods/decoracao`: 85 móveis; o escritório, a
   vendinha, o mercado, a farmácia, o hospital e a praça; o shopping, as caras da loja (o bar, o restaurante, a lanchonete, a loja de
   roupa), a escola, a igreja, a casa e o lixo nas calçadas; [[../arquitetura/14-a-decoracao]]); falta rodar os roteiros `decoracao-1`
   e `decoracao-2` no jogo e as fotos. A **3ª leva** (16/10/2026, 101 móveis): os guardados viram os móveis com o mesmo loot, a
   delegacia, a cela, os bombeiros, o escritório, o refeitório e os galpões das indústrias, o lixo na meia-laje e as cadeiras da
   recepção viradas para o balcão; o presídio liga pelo nome quando o M4A3 trouxer o tipo; falta o roteiro `decoracao-3` no jogo. As
   peças junto dos carros, os itens próprios do loot e o quartel dos militares não começaram. A **4ª leva** (16/10/2026, 119 móveis):
   os pontos fracos das fotos da 3ª (o mercado em corredores de gôndolas, a enfermaria cheia, a sala de controle e os galpões da
   indústria, a colisão de 2 blocos dos altos, a casa com o banheiro de uma porta) e a oficina do posto, a lavanderia, o cabeleireiro,
   os quadros, os vasos e as cortinas; falta o roteiro `decoracao-4` no jogo.
5. **As animações**, por último (o abrir do porta-malas e das portas do M4b, com o Blender: perguntar antes de instalar).

O M4c (a sucata) e os M5 a M7 não entraram na lista do dono: a posição deles fica para perguntar quando chegarem.

### A ressalva 5 do dono: os bancos, as oficinas e as feiras (16/10/2026; [[01-capitulo-1-ambientacao]], "As ressalvas do dono depois da corrida")
O pedido: "gostaria de adicionar bancos e oficinas mecânicas nas cidades, além de adicionar uma estrutura com ocorrência baixa nas cidades
menores: as 'feirinhas', onde geralmente são vendidas frutas, comida, etc.".
Situação (16/10/2026): **feito na conta, para o dono revisar** (o desenho, o lugar e todos os números são proposta do agente): a AGÊNCIA
do BANCO (a fachada de pedra lisa com a faixa colorida sem letra, a porta de vidro quebrada, os caixas eletrônicos arrombados, o balcão
dos caixas com o vidro, o cofre com as gavetas vazias e a porta redonda aberta) em ~6 lotes por metrópole e em 75% das vilas médias; a
OFICINA MECÂNICA (os portões de enrolar abertos, amassados ou arrancados, o fosso, o elevador de duas colunas, o escritório, os pneus) em
~10 lotes por metrópole e em 65% das vilas, com os carros desmontados dentro, no pátio e no meio-fio e as rodas sempre deitadas; a
FEIRA (as fileiras de barracas de lona desbotada nos canos, as bancas de caixotes com as frutas podres e secas, a balança, as barracas
caídas, os pallets nos becos) num quarteirão de 15% das vilas; os móveis da agência, dos caixas, da oficina e da feira (122 móveis)
([[../arquitetura/08-cidades-e-estradas]], [[../arquitetura/09-os-carros]], [[../arquitetura/14-a-decoracao]]). Vistos só nas prévias
da conta; falta rodar o roteiro `cidades-bancos-feiras` num mundo novo e as fotos. Revisado em 16/10/2026: a porta do cofre com o cofre
à direita tinha a dobradiça longe da parede (virada para o sul agora) e o entulho do desabar podia ficar voando sobre o fosso da oficina
(raro; agora o tapa); o carro desmontado do meio-fio da oficina ainda podia ter a roda solta de pé (agora deitada, como as de dentro);
todos os tamanhos de lote, os móveis e os carros conferidos sem exceção nem peça voando.

### A atualização de variação (o dono, 16/10/2026; [[01-capitulo-1-ambientacao]], "A atualização de variação")
O objetivo do dono: "nunca ver a mesma situação, cidade ou estrutura duas vezes andando mais de 10 km". O plano, as frentes e as ondas:
`docs/design/estudos/variacao/LEIA.md` e `plano.md` (tudo além do pedido é proposta do agente).
Situação (17/10/2026): **as duas ondas feitas e integradas, para o dono revisar.** A onda 1 (no `main` desde 17/10/2026): as CORREÇÕES DO CHÃO (o
acampamento dos bloqueios militares no nível do terreno, os sacos num nível só, a barraca longe do ninho, a junção dos acessos das bases e
dos distritos, o pneu; [[../arquitetura/16-as-bases-militares]]), o LIXO (as lixeiras de metal das casas, as caçambas verdes do comércio, o
lixo novo das calçadas com os focos e a cota, o aterro sanitário regional; [[../arquitetura/17-o-lixo-e-o-aterro]]), os VEÍCULOS (a roda de
avião deitada, as peças reconhecíveis e as novas, as variações raras, a carga espalhada, o caminhão de lixo junto das caçambas;
[[../arquitetura/09-os-carros]], [[../arquitetura/13-os-avioes]]) e a ENERGIA (os postes das rodovias por regime com os fios, as
subestações das cidades, as linhas de alta tensão, a subestação de cada planta; [[../arquitetura/18-a-energia]],
[[../arquitetura/15-a-industria]]); as fotos e as pranchas da onda 1 tiradas em mundos novos em 17/10/2026
(`docs/design/fotos/variacao-onda1/`). A onda 2 (no ramo `variacao/integracao-onda2`, 17/10/2026): o VIDRO (a vidraça que trinca, fura,
parte ao meio ou estilhaça no ponto do golpe, nas fachadas e nas obras; [[../arquitetura/19-o-vidro]]), a DECORAÇÃO PARTE 2 (as variantes
das mesas, das cadeiras e dos balcões, os de parede, a cadeira do chefe, os emprestados e a sala saqueada; [[../arquitetura/14-a-decoracao]]),
o PENTE FINO (os oito arranjos do posto e o medidor de repetição; [[../arquitetura/08-cidades-e-estradas]],
[[../arquitetura/05-ferramentas-de-teste]]) e a AUTOAUDITORIA (`docs/design/estudos/variacao/auditoria.md`: as 73 checagens do medidor passam,
a sala saqueada ficou mais rara; três pontos para o dono). Vistos só nas prévias e nos
testes; **faltam as fotos da onda 2** (os roteiros `variacao-vidro`, `variacao-decoracao2` e `variacao-pente-fino`, cada um no seu mundo
novo `teste_var_*`, e o `variacao-onda2`) e as pranchas.

### A decoração parte 3 (o dono, 17/10/2026; [[01-capitulo-1-ambientacao]], "Os cortes da variação e a decoração parte 3")
O pedido do dono: a parte 3 "focada em expansão", com "pelo menos 100 decorações novas", e a lista que "é justamente o que vai ser seguido,
riscado e executado"; e as respostas de 18/10/2026 ("Sem restrições inventadas, as 13 respostas e a área rural"). A porta, a lista, o plano
e as ondas: `docs/design/estudos/decoracao3/LEIA.md`, `lista.md` e `plano-onda1.md` (tudo além do pedido é proposta do agente).
Situação (18/10/2026): **a onda 1 feita e integrada, para o dono revisar** (o ramo `d3/integracao-onda1`; o merge no `main` depois dos
arquivos da sessão de vídeo): as 47 linhas das 5 frentes riscadas na lista: a MINERADORA com o minério de ferro empobrecido
([[../arquitetura/20-a-mineradora]]); a CIDADE (o hidrante, o orelhão, o painel de anúncio, o mapa do metrô, os números pintados, a esteira
de restituição e a vocação da vila; [[../arquitetura/08-cidades-e-estradas]], [[../arquitetura/11-o-metro]], [[../arquitetura/12-os-aeroportos]]);
os VEÍCULOS (a moto da polícia, o patinete, o fora de estrada com o número da frota, o carro partido, o caminhão de lixo no aterro, a carga
da gôndola; [[../arquitetura/09-os-carros]]); a DECORAÇÃO DE FORA (as bases por dentro com o armário de armas aberto, a usinagem com o torno,
o metrô, os miúdos de verdade, os jornais na porta, o carrinho de bebê) e a DE DENTRO (o aeroporto por dentro, o mercado quebrado e
saqueado, os estados aberto e quebrado, o buffet, a maca, a TV no suporte, o colchão no chão, a área de serviço, as cenas do teto caído e da
última rodada, o berço; [[../arquitetura/14-a-decoracao]]). O build inteiro passou (os 7 mods, 1.011 casos); cada digital que uma frente mudou de propósito tem a prova do limite, e a única que duas frentes mudaram (o aeroporto por dentro) foi tirada de novo com as duas provas. Vistos só nas prévias e nos testes; **faltam as fotos da onda 1**
(os roteiros `d3-mineradora`, `d3-cidade`, `d3-veiculos`, `d3-fora` e `d3-dentro`, cada um no seu mundo novo `teste_d3_*`) e as pranchas;
o kit da vila na amostra cheia (0,467 por caminhada, a meta ≤ 0,4) espera o dono. As ondas 2 a 4 esperam a aprovação do custo.

Situação (14/11/2026): **a parte 3 INTEIRA no main, para o dono revisar**: as 314 linhas da lista nas ondas 1 a 4 (20 frentes, cada uma
com um agente do começo ao fim) e a autoauditoria final (o medidor cheio, os tetos, a complementaridade e os consertos; o merge
`712d2afc`). As pranchas estão em `docs/design/fotos/decoracao3-*`, e o que ficou para o dono decidir, no fim do LEIA da decoração 3 ("A
autoauditoria final").
Situação (14/11/2026, ~08:10): **o dono APROVOU a parte 3** ("muito mais variações do que o esperado", a lógica de criação a
replicar), com 3 ressalvas (o tênis do poste da vila, o papel e as caixas sempre inteiros, os relógios perfeitos), e mandou
implementar TODOS os cortes e manter as divergências como estão: tudo isso é o fecho da rota nova, logo abaixo.

### A rota nova (o dono, 14/11/2026; [[01-capitulo-1-ambientacao]], "A rota nova: as megalópoles, as estruturas fora das cidades e as águas secas")
O pedido do dono:
- primeiro, as 3 ressalvas da decoração e todos os cortes;
- depois, as megalópoles, as estruturas fora das cidades (os parques, os cemitérios, a usina nuclear, a eólica, as hidrelétricas)
  e as águas secas com os portos;
- por fim, a fase do jogador.
O plano antigo (o M4b, o M4c, o overhaul do loot, as animações por último e os M5 a M7) não foi descartado: espera em
[[plano-antigo-em-espera]].
A porta, o plano e os 18 relatórios da frota que o montou estão em `docs/design/estudos/rota-nova/LEIA.md` e `plano.md`; tudo além
do pedido é proposta do agente. Também são proposta os nomes das etapas: o fecho da decoração, a base técnica, o M8 das megalópoles, o
M9 das estruturas fora das cidades e o M10 das águas secas. Os M5 a M7 seguem reservados ao plano antigo.
Situação (14/11/2026): **o plano está feito e espera o dono** (o sim, a versão e as perguntas, cada uma com o padrão).
- São 82 frentes em 5 etapas, de ~870 a 1.520 pontos da semanal com tudo: de ~13 a 23 semanas a ~65 pontos por semana. A versão
  mínima custa de ~730 a 1.270.
- A primeira frente só começa na renovação de 19/11/2026, pelo teto de 75% (a semanal fechou o dia em 74%).
Situação (14/11/2026, ~11:30): **o dono respondeu e acrescentou** ([[01-capitulo-1-ambientacao]], "As respostas do dono e os detalhes
que ficaram de fora").
- As respostas:
  - a versão completa;
  - o "5 vezes" na área;
  - uma megalópole por célula de 100 km²;
  - o centro da cidade grande na horizontal;
  - nenhuma turbina girando;
  - os padrões do fecho;
  - as fotos só em prancha.
- Os acréscimos: as portas, as escadas e o elevador dos prédios, os veículos por dentro e as passarelas. São 7 frentes, de ~77 a 141
  pontos; o plano inteiro fica em ~950 a 1.660 pontos, de ~14,5 a 25,5 semanas.
- O começo é na renovação de 19/11/2026, às 17:00 ("vamos começar quando tivermos mais cota").
Situação (14/11/2026, ~11:44): **a área rural entrou na rota** (o pedido de 18/10/2026 e o de 14/11/2026: as fazendas e os silos na
Floresta Morta, as grandes plantações, os tratores, as carroças, as colheitadeiras). Ela está no plano, na seção 3.8, no M9, e o estudo
dela roda na renovação. O plano inteiro fica com 94 frentes, de ~1.000 a 1.775 pontos.
Situação (14/11/2026, ~12:00): **a semana dupla.** O dono tem um reinício gratuito da semanal: de 19/11 às 17:00 a 26/11 às 17:00, a
meta é gastar a cota inteira duas vezes. A proposta da engenharia (a fábrica, o calendário e as 6 decisões dele) está em
`docs/design/estudos/rota-nova/semana-dupla.md`. O conteúdo e a ordem seguem o plano; o padrão da semana é o fecho e a base.
Situação (19/11/2026): **em espera.** O dono passou para a Alpha jogável ([[03-alpha-jogavel]]); a rota inteira, o plano antigo e a
semana dupla estão compactados em [[ambientacao-guardada-para-depois]], para voltar depois.

### M4 — Carros abandonados (em andamento desde 06/10/2026)
O pedido do dono (03/10/2026, [[01-capitulo-1-ambientacao]], "4. Carros abandonados"): carros
enferrujados e abandonados no meio da estrada; o botão direito abre o porta-malas ou as portas, com
animação, para procurar o loot; minerar o carro dropa ferro, sucata de metal e outros itens.
Decoração agora; veículos que andam, no futuro. O resto é **proposta do agente**, em três passos,
cada um com fotos:
- **O mod novo `devilsden_carros`** (núcleo, terra, ruínas): os carros sabem onde ficam as estradas
  pelas Ruínas, como as Ruínas sabem dos biomas pela Terra.
- **M4a — Os carros no mundo:**
  - os modelos no formato do Blockbench (o arquivo .bbmodel, que o dono pode abrir e mexer), feitos
    pelo agente por código, e o jogo desenha o carro a partir deles: hatch, sedã, picape e van (e,
    se couber, o ônibus); as portas e o porta-malas já separados, para a animação do M4b;
  - nada com cara de padrão ([[nada-com-cara-de-padrao]]): a cor desbotada sorteada, a ferrugem
    (pouca ou muita), os vidros (inteiros, trincados ou sem), as rodas (com pneu, só o aro ou sem
    roda, o carro no chão), uma porta faltando, e de vez em quando um capotado;
  - onde ficam: nas rodovias (sozinhos, tortos no acostamento, e às vezes um engarrafamento de
    vários), nas ruas das vilas e das metrópoles, nos estacionamentos e nos postos;
  - o carro ocupa os blocos dele: dá para subir em cima, não dá para atravessar.
  - **Situação (06/10/2026): feito, esperando o dono** (as fotos em `fotos/m4a/`; como funciona em
    [[../arquitetura/09-os-carros]]). Entrou tudo do plano menos o ônibus, que fica para depois se o
    dono quiser. A mais do plano: a porta ou o porta-malas às vezes já abertos (o mesmo desenho que o
    M4b vai animar), e a sujeira embaixo da lataria. Na pista coberta de areia ou de cascalho, o carro
    fica enterrado até a metade (a areia juntou em volta).
- **Ajuste do M4a (feito em 06/10/2026, esperando o dono).** O dono viu as fotos e pediu mais
  ([[01-capitulo-1-ambientacao]], "O M4a visto pelo dono"; [[veiculos-do-dono]]). Ficam como estão a
  quantidade de carros, a ferrugem e o carro enterrado na areia. O plano do agente (**proposta**),
  com os números a acertar nas fotos:
  - **a inclinação certa:** o carro da subida inclinava para o lado contrário da rua;
  - **as cores da vida real** (os civis): branco, preto e prata/cinza quase sempre; vermelho e azul
    raros; verde, roxo, laranja e rosa raríssimos;
  - **os tipos novos:** ônibus, uma segunda picape (cabine dupla), polícia, ambulância, caminhões de
    carga (baú, tanque e carroceria aberta), bombeiros, motos e bicicletas. Os de serviço têm
    pintura própria e ficam também perto dos prédios deles (a polícia na delegacia, a ambulância no
    hospital, os bombeiros no quartel); o ônibus nas avenidas e nos pontos; o caminhão nas rodovias,
    nos postos e nos galpões; as motos e as bicicletas nas ruas;
  - **as poses:** de rodas para cima, de lado e na diagonal (apoiado no barranco da rodovia ou meio
    enterrado), para todos; as motos e as bicicletas deitadas ou apoiadas;
  - **os amassados:** por zona (a frente, a traseira, o teto, os lados, as portas), leves ou
    pesados, e coerentes com a batida (o carro torto bate de frente; no engarrafamento, um bate na
    traseira do outro; o capotado tem o teto amassado);
  - **o mobiliário das ruas** (no mod Ruínas): pontos de ônibus (o abrigo na metrópole, só a placa
    na vila), semáforos apagados e estragados (inteiros, tortos, caídos ou só a estrutura), faixas de
    pedestre e placas (pare, pedestres, atenção), cada coisa só numa parte das ruas.
  - **Situação (06/10/2026): feito, esperando o dono** (as fotos em `fotos/m4a-ajuste/`; como funciona em
    [[../arquitetura/09-os-carros]] e, o mobiliário, em [[../arquitetura/08-cidades-e-estradas]]). Entrou tudo
    do plano, com estas diferenças:
    - os veículos compridos (o ônibus, os caminhões, o bombeiro) só amassam os lados e o teto leve: a frente
      reta não mostra a batida, e cada forma custa textura (proposta, para o dono decidir);
    - a mais do plano: o ônibus parado em parte dos pontos, o escolar, a farda da polícia e a cor do ônibus
      por cidade, a segunda tomada ("b") das formas de amassado mais comuns;
    - ficou de fora: a moto na calçada, as motos em grupo nas vagas e o batido no poste (o desenho existe);
    - a revisão da conta achou e corrigiu o sinal da rolagem do carro torto na subida (uma roda no ar), o
      batido no canteiro da avenida e a fila que sobrepunha o veículo comprido.
    - Perguntas ao dono: a PARE com ou sem a palavra; a cruz vermelha do hospital (emblema protegido); os
      compridos só amassarem os lados; as cores da moto e da bicicleta; o braço de parada do escolar; a
      memória de textura (86 MB).
  - **Retoques do ajuste (07/10/2026), com as respostas do dono** ([[01-capitulo-1-ambientacao]], "O ajuste
    do M4a visto pelo dono, e as decisões do M4A1"; [[respostas-do-ajuste-m4a]]). Feitos:
    - a PARE com STOP (a única palavra das placas) e a ferrugem dos veículos em todas as placas (3 graus,
      2 desenhos de mancha);
    - a cruz vermelha na ambulância, no lugar do batimento;
    - a frente dos compridos com os detalhes da batida (o para-choque pendurado ou caído, o vidro
      estourado, o radiador à mostra), sem recuo;
    - as portas do ônibus em duas folhas que dobram para dentro;
    - o check-up do ônibus "levitando": era a pose, não o modelo. O asfalto sobe em degraus de meio bloco,
      e o veículo apoiava a caixa no degrau mais alto (6 de 8 ônibus e ~30% dos carros com uma roda no
      ar). Agora todo veículo de rodas se apoia nas quatro rodas (a suspensão);
    - a ferrugem da moto e da bicicleta com os três graus distintos;
    - os carros batidos nos postes (o poste dobrado para fora da pista), as motos e as bicicletas nas
      calçadas (cerca de um terço dos veículos da rua) e os bicicletários de ferro nas vilas, alguns com a
      bicicleta presa;
    - os postes de luz das ruas: um defeito antigo fazia ~40% deles não nascerem (a laje da calçada não
      segura o poste); o dono mandou consertar, e todos nascem na sapata de concreto.
- **M4A1 — Os outros meios de transporte (pedido do dono, 06/10/2026; [[transportes-m4a1]]).** Antes
  do M4b. As cinco decisões do dono (07/10/2026; o plano em `estudos/m4a1/plano-m4a1a.md`): o trilho de 3
  blocos de largura num bloco próprio; a linha termina num pátio fora da cidade, em ~3 de cada 10
  metrópoles; o metrô só nas maiores; os galpões só no pátio da borda da metrópole; a lança da cancela
  desenhada em qualquer ângulo. **Situação (07/10/2026): o M4A1 inteiro feito e visto no jogo, esperando o dono; o M4A1a feito e visto no jogo** (as fotos em
  `fotos/m4a1a/`; como funciona em [[../arquitetura/10-a-ferrovia]]): a malha com um pátio por metrópole com trem
  (~3 a cada 10), as linhas e os ramais, o trilho de 3 blocos sobre o lastro, as obras (aterro, corte, viaduto,
  treliça, túnel, pontilhão), o estrago (trilho arrancado, vão caído, boca entulhada) e as passagens de nível com a
  cancela. Os números são proposta do agente. O M4A1c (o metrô) e o M4A1d (os aeroportos) também foram feitos e
  vistos no jogo (abaixo). Em seguida: o M4A1b (os galpões no pátio, as estações nas vilas, os trens e o
  maquinário). O plano do agente (**proposta**), em quatro partes, cada uma com fotos:
  - **onde mora cada coisa:** a ferrovia, o metrô, o aeroporto e o mobiliário das ruas entram no mapa
    do mod Ruínas, como a rodovia, porque a planta das vilas, dos postos e das ruínas soltas precisa
    saber por onde passa a linha (os lotes não podem cair nos trilhos); os trens (e, no M4A2, os
    aviões) são veículos, no mod Carros;
  - **M4A1a — A malha ferroviária:** poucas linhas, ligando as metrópoles (uma rede rala, não todas
    com todas), com desvios que levam a algumas vilas perto da linha; o trilho enferrujado sobre os
    dormentes e o lastro, com subidas suaves, cortes, aterros e pontes; trechos destruídos (trilho
    arrancado, ponte caída); onde a linha cruza a rodovia, a passagem de nível com as cancelas
    (abaixadas, levantadas, quebradas ou caídas) e a placa da cruz;
  - **M4A1b — Os pátios, as estações e os trens:** os galpões de carga junto da linha (o destino da
    mercadoria), as estações de passageiros raras nas vilas da linha (nas metrópoles, não), e os
    trens (locomotiva e vagões) e o maquinário, descarrilados e enferrujados, na proporção do dono:
    a cada 10 galpões, 2 trens e 2 maquinários. **Situação (07/10/2026): a parte 1 feita na conta, sem fotos** (o
    terminal de carga no pátio de cada metrópole cardinal, as estações de testa e as paradas nas vilas, a proporção por
    lugar; [[../arquitetura/10-a-ferrovia]]); **a parte 2 feita na conta em 07/10/2026, sem fotos** (os trens e as
    máquinas no lugar, no mod Carros: parados no pátio, descarrilados na garganta, em sanfona ou parados na linha, a
    empilhadeira, o reach stacker e o auto de linha, na conta exata de cada lugar; [[../arquitetura/09-os-carros]]).
    **Visto no jogo em 07/10/2026** (as fotos em `fotos/m4a1b/`, mundos teste_m4j e teste_m4k). A primeira contagem no
    jogo desmentiu a dos testes: 12 de 19 terminais sem galpão (o chão de verdade é mais acidentado que o de mentira).
    Veio a terraplenagem do terminal (o chão aplainado, com o talude), e a contagem no jogo, dos mesmos 7 pontos, deu 2 de 19
    sem galpão, 70 galpões, 13 trens e 15 máquinas (`fotos/m4a1b/contagem/`). O pátio diagonal (~20%) fica sem galpão:
    decisão para o dono;
  - **M4A1c — O metrô:** só nas maiores metrópoles, as linhas subterrâneas sob as avenidas, as
    estações com a escada na calçada, os túneis escuros e desabados em partes, alguns trens parados.
    **Situação (07/10/2026): feito e visto no jogo** (as fotos em `fotos/m4a1c/`, mundo teste_m4i;
    [[../arquitetura/11-o-metro]]): as metrópoles de raio 465 ou mais (~38%), de 1 a 3 linhas rasas e fundas, as
    estações, as baldeações, os acessos e o estrago. A escada fica num lote reservado logo depois da calçada (a da
    avenida tem só 2 blocos), não na calçada. O afundamento da pista é raro e não apareceu a até 20 km do mundo das
    fotos. **Os trens parados: feitos na conta em 07/10/2026, sem fotos** (o vagão do metrô no mod Carros, com as portas,
    a cabine nas pontas, a faixa da cor da linha, a ferrugem e o vidro quebrado; os trens parados na estação, no túnel,
    descarrilados e contra o entulho de um desabamento; [[../arquitetura/11-o-metro]], "Os trens parados"), **vistos no
    jogo em 07/10/2026** (`fotos/m4a1c/prancha-m4a1c-trens-do-metro.png`, mundo teste_m4k);
  - **M4A1d — Os aeroportos:** em ~20% das metrópoles (as maiores primeiro), fora da cidade e ligados
    a ela por uma estrada: a pista, o pátio, o terminal, a torre de controle e os hangares, sem
    aviões. **Situação (07/10/2026): feito e visto no jogo** (as fotos em `fotos/m4a1d/`, mundo teste_m4i;
    [[../arquitetura/12-os-aeroportos]]): as metrópoles de raio 492 ou mais (20,4%), regional ou internacional, o
    chão de dentro da cerca num nível só, a pista com o piano e os números, a taxiway, o pátio, o terminal, a torre,
    os hangares, os tanques, o acesso até a primeira rua, a cerca, as crateras e o estrago. Os dois aeroportos
    perto do mundo das fotos não têm as luzes de aproximação (25% não têm).
- **Os ajustes do dono antes do M4A2 (07/10/2026; o pedido em [[01-capitulo-1-ambientacao]], "O M4A1 visto pelo dono, e os
  ajustes antes do M4A2"; [[ajustes-antes-do-m4a2]]).** O dono deu o M4A1 por finalizado e pediu seis ajustes.
  **Situação (08/10/2026): feitos e vistos no jogo, esperando o dono** (as fotos em `fotos/ajustes-m4a2/`, mundos teste_m4l
  e teste_m4m):
  - a escada de embarque, o trator e as carretas de bagagem em escala real, como veículos ([[../arquitetura/12-os-aeroportos]]);
  - o trilho contínuo nos desníveis (o trilho, o dormente e o lastro inclinam dentro do bloco e emendam no próximo; o greide
    sem lombada curta, a rodovia indo até a cota do trilho na passagem de nível; a luz das faces da via; o lastro contínuo nos
    trechos arrancados) ([[../arquitetura/10-a-ferrovia]]);
  - os postes e os semáforos ligados (o cotovelo, a ponta com a luminária ou a cabeça pendurada, o toco com as lascas, o caído
    encostado no toco), também na rotatória, no aeroporto, no totem do metrô e no mastro da passagem
    ([[../arquitetura/08-cidades-e-estradas]]);
  - a rotatória no centro da metrópole, com a fonte seca ou um monumento (obelisco, coluna, estátua equestre, torre do relógio,
    escultura de aço), variando de cidade para cidade ([[../arquitetura/08-cidades-e-estradas]]);
  - a argila fora do Leito Seco ([[../arquitetura/06-o-chao-do-mundo]]);
  - as paleteiras (veículo) e os pallets nos terminais de carga e, menos, nos mercados ([[../arquitetura/10-a-ferrovia]],
    [[../arquitetura/09-os-carros]]).
- **M4A2 — Os aviões** (pedido do dono): nos aeroportos; e a revisão da taxa de 20%.
  **Situação (08/10/2026): a parte M4A2a (a base técnica e a fatia vertical, a família jato_medio nos 3 comprimentos) feita e
  fotografada** (a vitrine `/dd aviao vitrine`, as fotos em `fotos/m4a2a/`; [[../arquitetura/13-os-avioes]]); o dono escolheu o
  casco de placas e a ferrugem "Mais fina e menos" ([[01-capitulo-1-ambientacao]]). **O desgaste refeito na conta no mesmo dia**
  (o parado com a pintura desbotada e suja e a ferrugem em pontos e escorridos; a ferrugem pesada só no destroço; o queimado com a
  fuligem, sem laranja, e, na revisão, com a regra dela: sobe das janelas, das portas e da coroa, numa camada própria; o tonel em
  degraus fora do código), **esperando as fotos no jogo** (o roteiro `mods/dev/roteiros/m4a2a-ferrugem.txt`; o queimado, proposta do
  agente, o dono vê antes de a parte e2 usar o fogo). As outras partes seguem o plano (`docs/design/estudos/m4a2/plano.md`, 8.3).
  **Situação (08/10/2026, a integração): as partes M4A2b (o intermunicipal: o teco-teco, o bimotor e o turbo-hélice), M4A2c (o
  nacional: o jato regional), M4A2d (o internacional: o jato largo) e M4A2e2 (as cenas nos aeroportos, as peças soltas e os miúdos)
  feitas na conta e juntadas** (o build inteiro passa: [[../arquitetura/13-os-avioes]], "A integração do M4A2"); **há aviões nos
  aeroportos, das seis famílias, esperando as fotos no jogo** (os roteiros `mods/dev/roteiros/m4a2b-intermunicipal.txt`,
  `m4a2c-nacional.txt`, `m4a2d-internacional.txt`, `m4a2e-cenas.txt` e o da integração, `m4a2-integracao.txt`, que faz as quatro
  vitrines e as cenas num mundo só). Para o dono: o queimado (o fogo das cenas já liga, e ele ainda não viu), a P1 (a textura: as
  partes mediram 11,87 + 12,78 + 8,84 + 15,77 + 2,39 = ~51,7 MB, contra os 60 pedidos; o turbo-hélice passa 0,40 MB do teto dele), a
  escada do pátio na porta aberta do jato regional e o nariz enterrado fora da pista ("O que o dono decide" de cada parte, no doc 13).
  **Visto no jogo em 09/10/2026** (o roteiro `m4a2-integracao.txt`, mundo teste_m4r; as pranchas em `fotos/m4a2/`: as famílias nas
  vitrines e os aviões nos aeroportos). Faltavam então as quedas fora dos aeroportos (a parte f) e as pistas de terra (a parte g),
  que o dono aprovou em 08/10/2026, e a revisão da taxa de 20%.
  **Situação (09/10/2026, a integração do M4A2f e g): as quedas fora dos aeroportos (a parte f: a H1 na linha de aproximação e a H2
  no ermo, os quatro tipos de queda, o chão da queda e os destroços) e as pistas de terra (a parte g: o sítio perto das cidades sem
  aeroporto, a planta, o hangarzinho, a mobília e os teco-tecos) feitas na conta e juntadas** (o build inteiro passa; na integração,
  a queda passou a fugir da pista de terra: [[../arquitetura/12-os-aeroportos]] e [[../arquitetura/13-os-avioes]], "A integração do
  M4A2f e g"); vistas no jogo em 09/10/2026 (o roteiro das duas juntas, `mods/dev/roteiros/m4a2-fg.txt`, no mundo novo teste_m4u),
  e dois defeitos das fotos corrigidos na conta no mesmo dia (o assento redondo do destroço principal, com os anéis da volta, e a asa
  inteira do teco-teco de pé como um poste: [[../arquitetura/12-os-aeroportos]], "O chão", e [[../arquitetura/13-os-avioes]], "As
  seções soltas ficam deitadas"), refeitos na revisão do mesmo dia (o assento ainda saía um círculo deslocado; a deriva em T e a
  cabine do teco-teco ainda ficavam de lado) e na segunda revisão (os degraus da volta ainda eram anéis paralelos à beira, e as seções
  soltas ainda ficavam equilibradas numa ponta: o perfil da volta e a seção solta acomodada) e na terceira (as soltas ainda pairavam
  encostadas na beira de um degrau, em ~1 de cada 6 quedas: a seção solta apoiada no chão de verdade); **esperando as fotos de novo** (as
  propostas do agente para o dono julgar). Para o
  dono, as propostas das duas partes (as taxas, as distâncias, as cenas, a variedade das pistas: o "O que o dono decide" de cada uma,
  nos docs 12 e 13). Ainda falta a revisão da taxa de 20%.
  **As quantidades vistas pelo dono em 09/10/2026** (a prancha das pistas de terra e a provisória das quedas; [[01-capitulo-1-ambientacao]],
  "As pistas de terra e as quedas vistas pelo dono"): **menos pistas** (a metade, ~1 em cada 20 cidades sem aeroporto) e **o dobro das
  quedas no ermo**, aplicados no mesmo dia (o build passa; [[../arquitetura/12-os-aeroportos]], "O que o dono decide" das pistas e das
  quedas). À trava de coerência dos ~170 km² da opção (o dobro aplicado dava ~1 queda a cada ~270 km² na média), o dono respondeu no
  mesmo dia "~1 a cada 170 km²": **aplicado em 09/10/2026, 41% das células do ermo, ~1 queda a cada ~170 km² na média** (o build
  passa; nos mundos de teste, ~1 a cada 176; [[../arquitetura/12-os-aeroportos]], "Medido com ~1 queda a cada 170 km² no ermo").
  **A junção das quantidades com os retoques das fotos (10/10/2026):** o build inteiro passa como juntou; ~1 queda a cada ~173 km² no
  ermo dos testes (181 nos mundos de teste), as cenas em 935 de 940 quedas e nenhuma seção solta de pé ou fora do apoio
  ([[../arquitetura/12-os-aeroportos]] e [[../arquitetura/13-os-avioes]], "Medido", a junção). **Visto no jogo em 10/10/2026** (o
  mundo novo teste_m4v): a caixa de raio 32.000 mostrou as 28 sorteadas previstas e 22 achadas (o ermo 22 de 27; o teco-teco 13 de
  13, o bimotor 3 de 3, o jato médio 4 de 4, o jato regional 2 de 4, o turbo-hélice 0 de 2, o jato largo 0 de 2), o corte e o aterro
  dentro dos tetos (o assento 4, a volta 6, o campo 3); nas fotos, nenhum círculo, anel ou peça de pé. A prancha final mandada ao
  dono: `docs/design/fotos/m4a2f/prancha-m4a2f-quedas.png`. Observação do agente: no chão do jogo, os aviões grandes (o turbo-hélice
  e o jato largo) ainda acham lugar menos que no relevo dos testes.
  **Situação (10/10/2026, o M4A2h, a queda de avião dentro das metrópoles, o pedido do dono do mesmo dia: [[01-capitulo-1-ambientacao]],
  "A queda de avião dentro das metrópoles"): as partes a (o plano), b (os prédios cortados), c (o chão, os postes e o mobiliário) e d (o
  avião e os carros) feitas na conta e juntadas na integração** (o build inteiro passa: [[../arquitetura/08-cidades-e-estradas]], "A
  queda de avião dentro da metrópole (M4A2h)", e [[../arquitetura/13-os-avioes]], "O avião e os carros da queda na metrópole"), com as
  decisões que cruzavam as partes tomadas pela medida (propostas do agente para o dono julgar nas fotos) e revistas em 11/10/2026 (o leito
  da cauda presa sem a cara de corte à faca e nunca vazio, a laje solta só na pista, os 3 apoios medidos na pose posta; e de novo no
  mesmo dia: a beira do leito que sobe em degraus até o corte, sem parede de 2 andares, e o grupo da cauda sem perder a deriva); **falta a parte
  e** (os comandos do `/dd` e os roteiros, em paralelo) **e a rodada no jogo**.
- **M4b — Procurar o loot** (⚑ as animações vão para o fim, decisão do dono de 08/10/2026; ver "A ordem depois do M4A2"):
  o botão direito abre o porta-malas (por trás) ou a porta (pelo lado),
  com a animação (o dono prevê o Blender, "até o braço do personagem abrindo a porta"), e mostra o que tem dentro: o loot provisório do jogo, como o do M3d, até os itens
  próprios ([[loot-overhaul-futuro]]); uns vazios, já saqueados.
- **M4c — A sucata:** minerar o carro (com picareta, demora como metal) solta ferro em pedaços, a
  **sucata de metal** (o primeiro item próprio do modpack) e outros restos (vidro, borracha).

Vizinhos: [[00-capitulos]] · [[01-capitulo-1-ambientacao]]   Origem: [[ambientacao-e-a-base]] · [[fabric-1-20-1]]
