---
title: Crítica do plano do M4A2h — a queda de avião dentro das metrópoles
atualizado: 10/10/2026
cobre: a crítica adversária do plano.md desta pasta, conferida no código de 10/10/2026 (Ruínas, Carros, dev) e no código do 1.20.1; o veredito, os pontos que o plano TEM de adotar e cada ponto com a evidência e a mudança; onde a crítica e o plano divergem, vale a crítica; só leitura
---

# Crítica do plano do M4A2h (10/10/2026)

Li o `plano.md`, os três estudos desta pasta, o pedido do dono ([[../../01-capitulo-1-ambientacao]], "A queda de avião dentro das
metrópoles"), a memória ([[queda-na-metropole]], [[nada-com-cara-de-padrao]], [[arte-texturas-e-modelos]], [[sem-mobs-comuns]],
[[agua-nao-gerada]]), as lições que tocam a queda e o código que o plano cita. O código do 1.20.1 foi lido com `python lab/fonte_mc.py`.
Não mexi em nenhum código e não abri o jogo. As abreviações são as do plano (AQ, CO, ES, PM, RO, SI, QM; EST, CA, CQ, AV; os estudos T, D
e C); onde o plano não abrevia, vai o nome do arquivo. **Tudo o que não cita o dono, o código, um doc ou uma medida é proposta do agente.
Onde esta crítica e o plano divergem, vale a crítica** (como no M4A2).

---

## O veredito

**A arquitetura fica; o algoritmo, como está escrito, quebra em vários lugares por construção.**

Conferido e certo:
- a geração só escreve no chunk e nos 8 vizinhos (MC `ChunkStatus.java`:171 cria o `WorldGenRegion` com raio 1;
  `WorldGenRegion.java`:251-279 recusa o resto): a queda tem de ser conta pura sobre a planta pronta, e cada chunk escreve a parte dele;
- a ordem no chunk (ES:148 os postes, ES:154 a Construcao, ES:157 o Mobiliario, ES:160 o metrô, ES:161 os ganchos) e o lugar do
  ObrasDaQueda entre a Construcao e o Mobiliario;
- as 13 chamadas do `Rodovias.volume` (1 nas Ruínas, 7 nos Carros, 5 no dev) e o corte achado dentro dele, antes do `computeIfAbsent`
  (RO:500-505); o desenho decidido por quem pede primeiro é o risco certo;
- o `desabar` ancorado no y 0 pelas seis faces (AQ:1372-1423) e o corte antes dele;
- os canais 1650 a 1699 livres (nada de 1650 a 1799 nas Ruínas e nos Carros, fora o `Pistas.ALCANCE`, uma distância) e os sais
  0xCA77_0018 a 001A livres;
- as ~122 metrópoles por mundo: o FerroviasTest mede 115, 132, 104, 136 e 122 em mundos de 98.304 × 98.304 blocos (`FerroviasTest.java`:48,
  811); o "~98" do texto está errado (ponto 19);
- os blocos que a queda usa já existem (`asfalto_rachado`, `concreto_queimado`, `chao_queimado`, `Peca.QUEIMADO`, os vidros quebrados), o
  `Carro` tem os campos do queimado barato (a ferrugem, o vidro, as rodas: `Carro.java`) e o `PinturasDeAviao.queimada` é público;
- as vagas cortadas saem sozinhas (o `Vagas.cabe` recusa a coluna sem o y 0: `Vagas.java`:203-205);
- a lore não fala de aviões; a regra da idade (D 9: "nada fresco") combina com ela. Nada vai para `docs/lore/`.

**O plano TEM de adotar os pontos 1 a 10 e o 14** antes de a parte a começar: o 1, o 2, o 3, o 4, o 5, o 6 e o 7 mudam a saída da parte
a; o 8 muda a fronteira da parte d; o 9 muda a chave das partes a e e; o 10 e o 14 mudam as perguntas ao dono. Os outros (11 a 13, 15 a 19)
entram nas partes indicadas.

---

## Os pontos

1. **Crítico: a asa no miolo separa o prédio do chão; o rasgo (C) e a silhueta não acontecem.**
   - O plano (3.4): "No miolo sai tudo, o aço também", e a asa é miolo ("a fenda de 3 de alto na raiz a 1 na ponta"). O `desabar` derruba
     tudo o que não se liga ao y 0 pelas seis faces, e um terço vira entulho no piso de baixo (AQ:1372-1423).
   - Os prédios de lote têm de 12 a 22 de frente e até 20 de fundo (PM:34 e PM:67); as envergaduras vão de 25,5 a 60,4 (D 3.1). A faixa
     da asa tem a largura da envergadura, e no jeito pela grade a linha cruza a 20-70° da grade: na altura da asa, a faixa cobre o corpo
     inteiro do prédio. A fenda sem aço corta todas as paredes e colunas daquela altura; o que está acima fica sem ligação e cai.
   - Depois da quebra pela W, sobra a asa até o motor + 2: ±11,3 no largo, ±7,75 no médio, ±6 no regional e no turbo-hélice (D 3.1). Um
     prédio de 12 a 16 de largura ainda fica separado.
   - O resultado: o C com os andares de cima de pé só sai depois de a asa quebrar, num prédio mais largo que o pedaço que sobrou; a
     silhueta na fachada ("o desenho inteiro do avião", com as duas asas, no PRIMEIRO rasgo: 3.5) é impossível no médio e no largo (70% das
     quedas); o alvo "rasgos 1 a 5" (4.4) e o teste a7 (a silhueta "dentro das chances") reprovam; e a classe E no chão (a fenda de 1 a 3 no
     térreo) derruba o prédio inteiro que a asa atravessa.
   - **Mudança:** a asa e a deriva são só casca: passam pelo `cortar` (AQ:1325-1339: a parede e o concreto caem; com armação, o pilar vira
     coluna de aço em 70% e a laje com viga vira viga em 80%). Só a fuselagem e os motores têm miolo. Na torre e no edifício (com armação),
     os andares de cima ficam presos no aço e a fachada mostra a fenda; na casa e no sobrado (sem armação), a fenda separa e o prédio cai,
     o que é crível: escrever em 4.4 que o E sem armação é um arrasado. **Teste novo (parte b):** em 500 quedas, a fração dos golpes C com
     os andares de cima de pé depois do `desabar`, por tipo de prédio, contra o alvo; a prova: a asa como miolo deixa essa fração perto de 0.

2. **Crítico: o núcleo vazio abre poços nos prédios de pé.**
   - O núcleo é "a faixa no chão de T a S, o assento de S, os pontos das peças soltas" (3.4, "a saída"), e no lote "as colunas do núcleo do
     chão ... ficam AR do y 0 para cima" (3.5). Os pontos das peças ficam longe da fuselagem: os motores de 6 a 20 de lado (4.7), os carros
     jogados de 2 a 10 além da faixa da fuselagem (4.8), as peças com o σ = 3 + 0,08·d cortado só na meia largura da faixa (3.9: até 30 no
     largo), e de 40 a 160 miúdos por queda (4.7).
   - No jeito pela grade, ~70% do deslize passa por lotes (as linhas da grade a cada 46 a 57, o lote a 6 do meio da rua e a 9 do da avenida:
     PM:25, PM:52-56). Um motor a 15 de lado cai num lote de prédio da classe E, ou intocado acima da altura da asa: a coluna dele fica
     vazia do y 0 até o telhado, um poço de 3 a 5 blocos atravessando todos os andares. O `desabar` não corrige (as paredes em volta seguem
     ligadas ao y 0) nem o balanço (nada fica em balanço). Cada miúdo num lote seria um poço de uma coluna.
   - E o contrário: fora do núcleo o `ChaoDaMetropole` proíbe a coluna (3.9), e a peça é recusada. Não há meio-termo no plano.
   - **Mudança:** separar o núcleo do chão (as colunas que o ObrasDaQueda reescreve) dos lugares das peças. A peça, o carro jogado e o miúdo
     só vão onde a conta já deixou a coluna aberta para o céu depois do corte (a rua, a calçada, o canteiro, o quintal, o parque, o
     estacionamento, a zona D) ou no piso de um corte B ou de um rasgo (no nível do ponto 8); fora disso, a peça escorrega para a faixa da
     fuselagem ou sai. Nenhuma coluna de lote fora da zona D vira núcleo do chão. **Teste (parte b):** nenhuma coluna do núcleo dentro da
     caixa do corpo de um prédio que não é D naquela coluna; a prova: um motor a 15 de lado num lote.

3. **Crítico: o "longe de quê" confere o deslize, mas o que cai fora dele pisa na rotatória, no metrô e além de S.**
   - A tabela 3.3 fala do deslize e do núcleo, da borda e dos montes até o raio − 24. Ficam de fora:
     - os motores até t = 1,15 (4.7): até 0,15 vez o deslize além de S (37 no largo), mais 6 a 20 de lado. O plano diz "nada sai do caminho
       conferido" (1.2): sai;
     - o campo do mergulho, de 40 a 120 para a frente de D (4.2);
     - os montes do alto cortado, de 0,3 a 1 vez a altura do corte além da fachada (4.5): a torre cortada a 60 joga o monte de 18 a 60 para
       a frente. O caminho recomendado passa "entre as torres dos quarteirões inteiros que cercam a praça" (C 4.3): o monte cai no quadrado
       da praça (PM:62, meio lado 26) ou na escada do metrô dos cantos dela (as reservas, PM:256-258);
     - as asas de fora que quebram no voo e caem ao pé do prédio da quebra (4.7; D 7.1): com a quebra sobre a praça, caem na rotatória
       que "fica de pé" (1.2);
     - a folga sobre a praça é a da linha ("o voo sobre a praça só a 25 ou mais acima do chão"). Com a rolagem de 20° e a meia envergadura
       de 30,2, a ponta da asa de baixo desce 30,2 × sen 20° ≈ 10,3, e a nacele do largo fica abaixo da barriga (D 3.2): o fundo da
       silhueta chega perto de 13, abaixo do monumento de 17 (doc 08, "A rotatória do centro");
     - "as rodovias que chegam" têm de incluir o acesso do aeroporto, que entra na lista da cidade (RO:487-497), justamente na cidade em
       que D fica do lado do aeroporto (C 4.5).
   - **Mudança:** cada linha da tabela vale para a união do que a queda escreve ou põe: o núcleo, os montes, os lugares das peças, dos
     jogados e dos miúdos, a zona à frente de S até o último motor, o campo do mergulho e os pontos onde caem as peças do voo. A folga da
     praça se mede no ponto mais baixo da silhueta girada, com as naceles: 17 + 4 ou mais. **Teste a4:** cada linha contra a união; a prova:
     um monte de torre cortada dentro da praça.
   - **A medida:** os 351 de 351, o 1,1 ms, os 34 prédios e as 4 torres (C 4.3 e 4.4) foram medidos com a meia largura da tabela do ermo (C
     3.4), só no jeito pela grade, sem a força, sem os 20-70° e sem esta união nem o ponto 4. Até a parte a medir de novo, o plano não pode
     dizer "a sorteada sempre tem a queda" (3.1) nem dar ao dono o "4 a 7 de cada 10" (seção 0) como medida do algoritmo final: escrever
     "medido no modelo do estudo". A meta da parte a: 99% ou mais achadas com 48 tentativas em cada jeito; abaixo disso, o jeito muda antes
     de a cidade ficar sem a queda.

4. **Crítico: a linha do voo pode passar por dentro do chão.**
   - A rua da metrópole sobe até 1 em 12 (PM:69: 4,76°); a descida da grade é de 4 a 8° e a da avenida de 5 a 10° (4.2). Onde o chão desce
     no rumo do avião mais depressa que a linha, ela fica debaixo dele logo antes de T: o avião "sai do chão". O plano monta E de T para
     trás (3.3, o item 6) e só confere a altura na borda e o primeiro toque: nenhuma linha da tabela confere a linha acima do chão.
   - Na borda, o chão volta ao natural de raio − 24 a raio + 16 (PM:473-487: `alvo + (natural − alvo) × volta`). A cidade ao lado de um
     morro tem o chão da borda dezenas de blocos acima do da planta, e a linha entra a ~50 do chão da planta (C 6). Fora do círculo, nada é
     conferido: o avião pode ter vindo de dentro do morro.
   - **Mudança:** (a) na parte a, uma linha nova na tabela 3.3: o fundo da silhueta girada a 2 ou mais acima do `chaoDaPlanta` em todo
     passo do voo dentro do raio − 24 (conta pura); (b) na faixa de raio − 24 a raio + 16 e em ~200 blocos de aproximação, de 10 a 20
     medidas do chão cru, só na tentativa que já passou no resto, conferidas pelos cantos das células de 4
     ([[../../../aprendizados/o-canto-da-celula-e-o-teto-da-coluna]]). O "zero medida do chão cru" (seção 0 e 4.9) vira "algumas dezenas
     por cidade sorteada, uma vez" (~2 ms cada, doc 08), e o `contar` mostra quantas. **Teste:** uma planta com a rua a 1 em 12 descendo no
     rumo e a descida de 4°; a prova: a regra (a) desligada deixa a linha debaixo do chão.

5. **Crítico: o arrasado deixa lâminas de torre de pé, e a parada no prédio contradiz o arrasado.**
   - O D (4.4) leva ao piso "a faixa da fuselagem + 3 a 6 de cada lado": uma fenda vertical de 13 a 19 de largura, do térreo ao telhado.
     O deslize pega 3 torres de 10 andares ou mais na mediana (C 4.3). Numa torre de 20 a 28 de largura, sobram de cada lado lâminas de 1 a 7
     de largura e até ~112 de alto. O balanço (3.5) mede a distância horizontal até um apoio que desce reto: a lâmina É o apoio e passa; a
     fatia fina só pega a parede de 1 de espessura. O teste b2 passa com elas de pé, e a foto mostra um prédio cortado à faca.
   - A parada no prédio (3.4: "o nariz e a frente da fuselagem de 10 a 25 blocos para dentro do térreo, a fachada de cima desabada sobre
     eles") pede um térreo com andares em cima. Mas a fuselagem no térreo é o próprio D ("o fundo da faixa da fuselagem a até 4 do piso"),
     que leva tudo ao piso: o "dentro do térreo" não existe.
   - **Mudança:** (a) a classe P, a parada: da fachada de entrada até S, o furo da fuselagem até a coroa + 1, os andares de cima pelo
     balanço e o desabamento do lado da entrada (o `desabarUmLado`, AQ:1047), como D 2.3 descreveu; (b) no D de prédio com mais de 4
     andares, a fenda abre para cima pela quebra inclinada do desabamento (de 0,5 a 2,5 andares, AQ:923), e a parte de cada lado com menos
     de 6 de largura cai e vira monte; (c) no teste b2, a fatia fina vira "nenhum pedaço de pé com menos de 6 de largura e mais de 16 de
     alto nos prédios tocados". A prova: o D de hoje numa torre de 24 de largura.

6. **Alto: no jeito pela avenida, a fuselagem sai da avenida.**
   - A avenida tem 15 de calçada a calçada (PM:53: meia 7) e o lote começa a 9 do meio (PM:56). A faixa da fuselagem do largo tem ~3,8 de
     meia largura (Ø 5,63 mais 1 de casca). A linha é reta (E, T e D em linha) e o rumo fica de 4 a 12° da avenida (4.2); D é um cruzamento
     dela, no eixo. Ao longo do deslize L, o afastamento do eixo é L·sen θ: no largo (L de 130 a 250), de 9 a 52 blocos; no regional (L de
     90 a 180) a 4°, de 6 a 13. T fica nos lotes ao lado da avenida, e o avião desliza na diagonal para dentro do cruzamento. Não é "o piloto
     tentou a avenida".
   - **Mudança:** no jeito pela avenida, o deslize segue o eixo, afastado de 0 a 4 (o "nunca exatamente no meio" de D 2.2) e torto até
     asen(4/L), de ~1 a ~2,5°; os 4 a 12° valem só para o voo, com a linha dobrando em T (dois segmentos; a força e o núcleo seguem o do
     chão). **Teste:** nesse jeito, 90% ou mais das colunas da faixa da fuselagem no deslize em cima da avenida; a prova: os 4 a 12° no
     deslize.

7. **Alto: a ordem das peças mistura o ar e o chão.**
   - A tabela 4.7 usa "o t: 0 o primeiro toque, 1 S", e o primeiro toque é o primeiro prédio batido NO AR (3.3, item 7: "o primeiro toque
     de 12 a 70 acima da rua"). Com os números medidos (C 6: 165 da borda ao primeiro prédio tocado, ~488 de voo, ~146 de deslize), T fica
     em t ≈ 0,69 na mediana, e muda de queda para queda. Com as faixas fixas, a cauda (0,55 a 0,8), a fuselagem de trás (0,6 a 0,8) e o trem
     (0,4 a 1,05) caem muitas vezes ANTES de T: uma seção de fuselagem deitada na rua debaixo de um ponto em que o avião ainda voava a 10 ou
     30 blocos do chão.
   - **Mudança:** duas escalas. As peças do ar só por um acontecimento, caindo debaixo dele: a asa de fora na quebra pela W, o motor no
     prédio que o arrancou, os painéis em cada corte, a cauda presa num prédio B (7.2 de D). As peças do chão (a fuselagem, a cauda que fica
     para trás, o trem, o tonel, o nariz, os motores jogados) numa escala u de 0 em T a 1 em S. **Teste (parte d):** nenhuma peça do chão em
     u < 0 sem um acontecimento naquele ponto; a prova: as faixas de t de hoje.

8. **Alto: falta dono para metade das escritas, e o Carros muda mais do que a parte d diz.**
   - **O chão do avião é de duas dimensões.** O `ChaoDosAvioes` dá uma altura por coluna (o `PoseNosApoios.Chao.altura(x, z)`), e a colisão
     com um prédio é a de um hangar só: `record Contexto(Predio hangar, Volume volume, boolean patio)` (`Avioes.java`:899), conferida em
     `Avioes.java`:1106-1110 e em `CenasDosAvioes.java`:671-679. A cidade pede vários prédios e três níveis: o térreo da parada (ponto 5), a
     laje cortada da cauda presa e o piso dos rasgos (ponto 13). O `Avioes.java` tem de mudar (o Contexto com a lista dos prédios e o nível
     de cada cena), e ele não está nos arquivos da parte d (5.5).
   - **O destroçado é de três donos.** O `CenasDosAvioes.destrocado` serve o aeroporto (`CenasDosAvioes.java`:547, 568, 587) e o ermo
     (`Quedas.java`:216, 243). Mudar o `tDoPapel` e o Contexto mexe nos três: o hash de antes (5.1) tem de ter também os planos dos aviões
     dos aeroportos e dos teco-tecos das pistas de terra, não só as 940 quedas do ermo; o teste d8 ganha os dois.
   - **O fogo tem dois donos.** O Carros queima o chão das cenas com fogo, menos a do acidente (`CenasDosAvioes.java`:2908:
     `fi.fogo && fi.cena != Cena.ACIDENTE`), com o raio preso em 25. Na cidade, o chão é do ObrasDaQueda (3.6): a cena da cidade fica fora
     como a do acidente, com o raio das Ruínas (22 a 35 no largo, acima do teto de 25).
   - **Fora do núcleo, escritas sem dono:** o chão queimado até o raio do fogo, maior que o núcleo; as árvores do canteiro no "miolo do voo
     baixo" (4.8: "sai inteira 70, toco 30"), que o `canteiro` decide sem a queda (ES:286-301). E o monte do arrasado que passa da linha do
     lote precisa de uma função só, lida pelo Arquiteto dentro do lote e pelo ObrasDaQueda fora, como o `Desabamento.monte` é lido pelo
     `monteNoLote` e pelo `monteNaRua` ("as duas usam a mesma altura": CO:143).
   - **Mudança:** uma tabela no plano, para cada marca (dentro e fora do núcleo), com quem escreve e em que passo; o chão queimado só nas
     colunas abertas para o céu fora dos lotes de pé, com a altura da conta e nunca a do heightmap (o braço do poste do vizinho muda o
     heightmap conforme a ordem dos chunks); o `Avioes.java` na parte d; os planos dos aeroportos e das pistas no hash de antes.

9. **Alto: a chave "todas" como estático quebra o mundo e os testes.**
   - O plano: "um estático das Ruínas, desligado; só o mod dev liga" (5.2), ligado pelo passo `chave` antes do mundo (5.6). O Rodovias é
     por mundo (`Rodovias.java`:68, o `POR_MUNDO`), mas o estático não fica salvo no mundo: abrir de novo o mundo da chave numa sessão sem o
     passo gera os chunks novos das mesmas cidades sem a queda, e a cidade sai cortada pela metade na divisa do que já estava gerado. Nos
     testes, que rodam numa JVM só, o estático ligado no teste a3 vaza para os outros.
   - Os guardados do Carros são estáticos e pela semente (`Quedas.java`:70, `Frota.java`:68): dois mundos da mesma semente na mesma sessão
     dividem a Frota, calculada com a sinalização do outro mundo.
   - **Mudança:** a chave fica no mundo (um dado salvo na criação e lido pelo `Rodovias.de`) e, nos testes, é um parâmetro do Rodovias ou
     da planta, nunca um estático mutável. O roteiro da variedade numa semente própria e noutra abertura do jogo. **Teste:** a chave lida do
     mundo; a prova: o mundo reaberto sem o passo continua com a queda.

10. **Alto: a recomendação da pergunta 2 se apoia num bloqueio que não existe e puxa contra o "muito destruída".**
    - O plano (1.2): "sem mudar a ficha na primeira versão: o estado muda o desabamento que três leitores já leem". Os três leitores
      (CO:131, SI:517, `NaCalcada.java`:227) e as vagas leem o Predio da lista da planta, e o Predio é um record (`Predio.java`:11). O passo
      6 roda dentro do `PlantaDaMetropole.de`: ele pode trocar as fichas pelas de estado mais baixo antes de a planta sair, e todos os
      leitores seguem juntos. O guardado dos desenhos é pela semente (RO:504) e ninguém viu a ficha de antes. O único cuidado: o desenho lê
      o estado (AQ:51-61), então o estado muda antes de ler os desenhos crus do caminho escolhido (as 48 tentativas usam só as caixas).
    - O dono: "Uma a cada 70 cidades vai estar muito destruída por conta da queda", "destruindo prédios e ruas. Vai ser realmente uma
      catástrofe". Com a (a), 95,5% dos prédios ficam como em qualquer outra metrópole (C 4.3: 4,5% tocados).
    - **Mudança:** a pergunta 2 mostra três opções com os números: (a) só o caminho e o bairro queimado; (b) a cidade inteira um pouco
      mais destruída; (c) o degradê em volta do caminho (o estado × 0,5 a 0,8 nos tocados e × 0,6 a 0,8 no bairro: D 4.3 e 6), proposta do
      agente. O plano não chama a (a) de necessidade técnica; a recomendação diz honestamente o quanto cada uma entrega de "muito
      destruída", e a foto de antes e depois (ponto 15) ajuda o dono a escolher.

11. **Médio: os carros debaixo da asa ficam inteiros.**
    - O filtro só tira o carro que encosta "no núcleo ou num monte" (3.8). A tabela 4.8 força o mobiliário "na faixa da asa, baixa (até 6
      acima da rua)", mas não os carros; no deslize, a asa fica a 1 a 3 do chão (3.4), a altura de um carro. A fachada atrás do carro leva a
      fenda, e o carro na frente dela fica intacto. E o esperado é ~5 carros tirados por queda (4.8), ~3 jogados com os 60%: pouco para
      "levando tudo com ele".
    - **Mudança:** o carro cuja pegada cruza a faixa da asa baixa (até onde ela quebrou) sai da rua como os do núcleo: jogado (empurrado
      para fora, de lado ou capotado) ou sumido; a contagem de 4.8 refeita; o teste d3 com a faixa da asa.

12. **Médio: o teste de sensibilidade mede a ameaça errada.**
    - O mod roda no Java 17 ([[java-do-build]]), e desde o 17 o ponto flutuante é estrito por padrão (a JEP 306): soma, produto, divisão e
      raiz dão os mesmos bits em toda máquina. O que pode mudar são o seno, o cosseno e a potência do `Math` (e a planta já usa o
      `Math.cos` nas explosões, PM:271, e o `Math.pow` no `Desabamento.monte`, AQ:886). O arredondamento a 1/256 não tira a sensibilidade
      ao limiar, só a muda de lugar; e o caminho é uma reta com custos inteiros, nada caótico. A prova do teste a6 ("sem o arredondamento,
      ao menos uma muda") quase certamente não dispara: o teste fica sem força e a parte a perde tempo procurando outra prova.
    - **Mudança:** tirar o arredondamento por passo como garantia (pode ficar, sem promessa); o `StrictMath` em toda trigonometria e
      potência das classes novas, conferido por um teste que lê o fonte delas e recusa `Math.sin`, `cos`, `tan`, `atan2`, `pow`, `exp` e
      `log`; e um hash de 500 planos de queda fixado no fim da parte a, como o hash de antes. Os riscos de verdade já têm teste: a ordem dos
      chunks, a ordem das cidades, o `HashMap` (a5 e c1).

13. **Médio: o rasgo sem nada do avião dentro lê como mais uma explosão.**
    - D 4.3 e 7.1 punham no piso de cada rasgo de 2 a 8 fileiras de poltronas, uma porta ou um painel e de 5 a 20 miúdos, "±15 de cada
      quebra e nos pisos dos rasgos". O plano largou isso sem dizer (nenhuma poltrona em 3.9 nem em 4.7), e o risco "parecer mais uma
      explosão" é dele mesmo (seção 6).
    - **Mudança:** de volta, ou marcado como cortado e por quê: em cada rasgo e no piso de cada corte B a até 6 da linha, de 0 a 2 peças
      (`PECA_POLTRONAS`, um painel) e de 3 a 12 miúdos, no nível do ponto 8. **Teste (parte d):** um rastro do avião em 70% ou mais dos
      rasgos.

14. **Médio, e decisão do dono: a silhueta na fachada repete uma imagem real.**
    - O furo com a forma do avião numa fachada de torre, com os andares de cima de pé, é a fotografia mais conhecida do 11 de setembro de
      2001. O dono pediu uma catástrofe numa cidade em ruínas; não pediu essa referência. E o desenho inteiro do avião recortado é também um
      clichê de desenho animado ([[nada-com-cara-de-padrao]]).
    - **Mudança:** fora do padrão até o dono responder; uma pergunta curta em 7.1, com a foto. Se ele quiser, só em prédios de até 6
      andares, quebrada de um lado (uma asa já perdida), em ~20% das quedas.

15. **Médio: as medidas do jogo e as fotos não fecham a trava nem a pergunta 2.**
    - O teste da caixa (5.6) só pode prever as SORTEADAS exatas; as achadas dependem da planta do jogo, cujas esquinas vêm do chão cru
      (PM:203, o `greide.chaoEm`), como no ermo ("as achadas dependem do chão do jogo", o roteiro m4a2-fg). O esperado: as sorteadas
      exatas, as achadas iguais a elas e nenhuma sem lugar; a diferença é a trava ([[../../../aprendizados/o-chao-de-mentira-se-calibra-pelo-jogo]]).
    - O `contar` ganha o tempo da primeira visita da cidade da queda contra o de uma cidade sem ela (doc 08: 5,4 s); os blocos de fluido, de
      fogo e as entidades na caixa da queda (D 12: o esperado é 0); as lâminas e os pedaços pendurados achados no mundo; e o "no_mundo"
      também nas colunas dos montes e nos pisos onde as peças se apoiam, não só no topo do núcleo.
    - **A foto de antes e depois:** a mesma cidade com a queda (o mundo da chave) e sem ela (o mundo normal da mesma semente, noutra
      abertura: ponto 9), das mesmas câmeras. É a resposta da pergunta 2 em foto.

16. **Médio-baixo: o `Estrada.limparAcima` não serve para o ObrasDaQueda.**
    - Ele deixa os blocos da estrada (o poste, o semáforo, a placa, o abrigo: ES:592-597) e, quando corta um tronco, o `derrubar` tira até
      64 troncos encostados nos chunks vizinhos (ES:549-571). O `tronco_morto` está na tag `minecraft:logs`
      (`mods/terra/src/main/resources/data/minecraft/tags/blocks/logs.json`) e é o pilar do estilo madeira (CO:84): a escrita no vizinho
      depende da ordem dos chunks.
    - **Mudança:** o ObrasDaQueda limpa as colunas dele com um laço próprio (tudo acima do topo, sem derrubar; a árvore do canteiro é de
      uma coluna só); o teste c1 com um prédio de madeira encostado no núcleo.

17. **Médio-baixo: o bairro queimado e o alto desligado.**
    - O plano desliga o alto do sorteio "no prédio cortado" (3.5), mas os prédios do bairro também recebem um corte (a queima). E o
      `estragar` tira os ruídos do alto do sorteio do próprio prédio (AQ:746-747): desligar o alto muda tudo o que vem depois no desenho.
    - **Mudança:** o alto desligado só nos prédios com golpe (B a E e a parada), nunca no A nem no bairro; a queima do bairro com sorteio
      próprio (os canais 1670 a 1679), não o do prédio, para o bairro manter o estrago de hoje.

18. **Baixo-médio: o teste b3 compara o golpe com o desenho cru.**
    - "Em cada golpe, a caixa dele tinha bloco sólido no desenho cru" é verdade por construção: o golpe sai do cru. A medida do "golpe no
      ar" também. A pergunta das fotos é se o avião bateu no que estava lá DEPOIS do estrago da guerra: as feridas, o desabamento de um
      lado, as explosões que ficaram, os buracos.
    - **Mudança:** medir contra o desenho depois do `estragar` (sem o alto) e antes do corte; a fração no ar entra na medida da parte b.

19. **Baixo: os números e o texto para o dono.**
    - O fato medido muda já, com data: o "~98 metrópoles por mundo, 37 das maiores" da memória [[queda-na-metropole]] e do capítulo
      (`docs/design/01-capitulo-1-ambientacao.md`:533) vira ~122 (de 104 a 136), 46 com metrô (o "37" era a fração, 37,4%). A escolha "1
      em 20" espera a resposta da pergunta 1.
    - A seção 0 diz, para o dono, numa linha: a queda é calculada pelo gerador quando a cidade nasce, e o jogador acha o que ficou; não é
      uma animação (as animações vêm por último, pela ordem dele: [[ordem-depois-do-m4a2]]). O "simular realmente" é o algoritmo, não um
      filme.
    - O dono disse "os grandes são gerados dentro das próprias cidades", e o agente tinha chamado de grandes "o turbo-hélice e o jato
      largo" (o capítulo, linhas 504-506). O jato médio (30%) e o regional (10%) são proposta: escrever isso em 7.2.
    - O raio do fogo do largo (22 a 35) passa do teto de 25 do Carros (ponto 8).

---

## Arquivos

- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\design\estudos\m4a2h\plano.md
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\cidade\Arquiteto.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\cidade\PlantaDaMetropole.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\cidade\Construcao.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\estrada\Estrada.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\estrada\Rodovias.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\Avioes.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\CenasDosAvioes.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\ChaoDosAvioes.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\Estacionar.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\Frota.java
- C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\Vagas.java
