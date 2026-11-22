# O escopo dos ajustes de 22/11/2026 (só leitura)

atualizado: 22/11/2026
cobre: o resultado do workflow `wf_a7047263-b7c` (10 agentes só de leitura, ~38 min): a causa, o conserto proposto, as digitais, os riscos, as decisões do dono e o custo de cada ajuste pedido pelo dono depois de jogar a Alpha (o pedido: `docs/design/04-ajustes-da-alpha.md`)

> Tudo o que está em "o conserto proposto" e nas decisões é **proposta do agente**, até o dono responder. Os números de custo são do
> agente de cada item (M eq, a régua da Alpha). Os arquivos de apoio de cada agente (as cópias, os scripts, os mapas) ficaram no
> scratchpad da sessão de 22/11, que pode sumir.

## B1, os blocos do solo flutuando (print 2026-11-22_17.30.43)

- **A confiança:** alta; **o custo:** 8 a 18 M eq, 2 a 4 h; **a frente:** Terra: o relevo (as funções de densidade do ermo, geradas pelo lab/gera_terra.py)

### O que se vê

Dois pedaços de chão do Leito Seco soltos no céu. Achei os dois na cópia do save. Varri as 57 regiões (37.212 chunks prontos) e contei como solto todo bloco sem ligação com o chão pelas 6 faces.
- O pedaço grande tem 47 blocos: 43 de lama seca (packed_mud), 3 de cascalho por baixo e 1 de rocha destruída. Fica em x −2857..−2855, y 182..186, z 568..576, de 120 a 140 blocos acima do chão (y ~45 a 62).
- O "L" tem 4 blocos de lama seca, em x −2848, y 160..162, z 568..569.

O print bate com essa posição. A câmera estava em ~(−2790, 170, 567), olhando para oeste, quase na horizontal (FOV 70, conta minha):
- o tamanho: os 9 blocos em z dão 117 px na conta e 111 px no print; o L dá 44 px na conta e 46 no print;
- a altura na tela põe o olho em y ~170 para os dois pedaços;
- a cor: o que se vê são as faces de baixo, a 50% de luz. A lama seca mede (73,54,41) no print e dá (72,55,41) na conta; o cascalho mede (65,63,62) e dá (66,64,64).

O 2º print (17:31:36) mostra o mesmo tipo de terreno: pináculos com um pedaço solto acima.

### A causa

É o RELEVO do mod. Não é estrutura, nem avião, nem cratera.

**Onde está no código:**
- O `lab/gera_terra.py:110-113` monta o `devilsden_terra:ermo/sloped_cheese` copiando o do jogo e troca só duas coisas: o depth (o offset achatado, :95-103) e a jaggedness (×0,3, :104-105).
- Ficaram os do jogo: o `minecraft:overworld/factor` (`sloped_cheese.json:27`; no router, `noise_settings/ermo.json:234`) e o `minecraft:overworld/base_3d_noise` (`sloped_cheese.json:31`).
- O factor do jogo vale 0,625 nas zonas "estilhaçadas" (o windswept savanna do vanilla): continentalidade −0,15..0,03, erosão 0,45..0,55, weirdness > 0,1 e PV > −0,69 (`TerrainProvider.java:127-130`; o valor 0.625 aparece 6 vezes no `factor.json` do jar).
- Acima do chão base, a densidade é depth×factor + base_3d_noise. Com factor 0,625 ela cai só 0,0049 por bloco, e o ruído 3D (até ~±1, `BlendedNoise.java:128`) vence a mais de 100 blocos de altura.

**Como provei:** refiz o ruído do 1.20.1 em Python (Xoroshiro, o MD5 do fromHashOf, Perlin, NormalNoise, o shift e as splines).
- Conferi contra os biomas salvos: 5.071 de 5.072 amostras iguais. A única diferente tem continentalidade −0,0461, na borda de −0,046.
- No ponto (−2856, 184, 572): factor 0,625, depth −0,916, base_3d 0,582, sloped_cheese +0,0093, ou seja, sólido.
  - Nos cantos vizinhos (x±4, y±8) o valor sai levemente negativo; em z 568 e 576 sai positivo.
  - A interpolação nas células 4×8×4 dá exatamente a lente 3×5×9 que está no save.
  - Em (−2848, 160, 568) sai +0,0035: é o L.
- A simulação em blocos (sem as cavernas) reproduz os flutuantes do save: a ilha de 1.111 blocos em y 87..106 perto de (−2730, 897) sai com 914 blocos, no mesmo y; a de 145 em (−6862, 792) sai com 145; a de 38 em (−1684, 424) sai com 38.

**Por que é "solo":** a regra de superfície (`gera_terra.py:181-187`, dentro do `above_preliminary_surface` de :200) pinta o topo de lama seca e o fundo de cascalho.

**Detalhe:** no vanilla puro esse ponto dá −0,017 (não sólido). O ACHATAMENTO sobe o offset baixo (−0,520 → −0,478) e empurra o pico do ruído para cima de zero. A raiz continua sendo o factor baixo: com factor 3,5, o mesmo ponto pediria um base_3d de 3,2.

**No save inteiro**, peças de terreno soltas com vão ≥ 20:
- do ruído: 10 peças com 1.212 blocos, as grandes e altas;
- de outras fontes: 171 peças com 461 blocos, média de 2,7 blocos (detalhe nas notas).

### O conserto proposto

PROPOSTA do agente: um PISO no factor do relevo, no gerador do mod Terra.

**O que mudar no `lab/gera_terra.py`:**
1. Criar a constante FATOR_MINIMO (proposta: 3,5), com o porquê no comentário.
2. Escrever `density_function/ermo/factor.json` = {"type":"minecraft:max","argument1":FATOR_MINIMO,"argument2":"minecraft:overworld/factor"}.
3. Trocar "minecraft:overworld/factor" por "devilsden_terra:ermo/factor" em dois lugares:
   - no sloped_cheese, junto das trocas de :111-112;
   - no router, junto de :214-215, para o initial_density_without_jaggedness (a superfície preliminar, `ermo.json:234`) ficar coerente.
4. Rodar `python lab/gera_terra.py`.

**A medida que escolheu o 3,5.** Simulei o sloped_cheese, sem as cavernas, em 40 áreas de 160×160 sorteadas nas zonas de factor baixo de 32×32 km da semente do dono:

| piso | flutuantes | blocos | o mais alto |
|---|---|---|---|
| o do jogo | 71 | 12.068 | y 193 |
| 2,67 | 8 | 50 | y 89 |
| 3,25 | 8 | 34 | — |
| 3,5 | 3 | 8 | y 80, rente ao chão |
| 3,95 | 15 | 208 | — |
| 4,69 | 2 | 7 | — |

- Não é monótono: um piso alto pode cortar o pescoço de um pináculo e soltar a cabeça. Por isso o valor se confirma medindo, e não no chute.
- Com 3,5, os pontos do save foram a 0: o print, as ilhas de 1.111, 158 e 145 blocos, a de 38 e a de (−5341, 248). Sobrou 1 peça de 2 blocos rente ao chão.

**O que muda no mundo:** o relevo de 8,0% do mapa (as zonas de factor < 3,5; seria 3,1% com 2,67). Ali o ruído 3D esculpe menos: os pináculos, os arcos e os beirais viram morros. A altura média (o offset) não muda.

**A prova:**
- o build;
- um mundo NOVO com a semente −977011983113982915 (lição `foto-de-mudanca-so-em-mundo-novo`), com fotos em (−2856, 184, 572), (−2730, 100, 897) e (−3360, 85, 1126);
- a varredura do save novo, com os meus scripts levados para o lab/ (proposta).

**Os docs:**
- `06-o-chao-do-mundo.md`, seção "O relevo";
- uma lição nova (o factor do jogo solta o chão), com as duas linhas do índice e a contagem de 83 para 84;
- a memória.

**Alternativa**, se o dono quiser manter os pináculos: uma feature no último passo que derruba o pedaço sem ligação com o chão (a regra da lição `o-que-ficou-solto-desaba`). Custa mais: a busca fica presa à janela de 3×3 chunks e pesa na geração. Estimo ~25 a 50 M eq.

### As digitais

Não, pela leitura do código. A prova é o trem.
- As 79 saem de contas nos testes com o RelevoDeMentira (`HashDeAntes.java:194` e `:199`), não do terreno.
- O único dado do terreno que um teste lê é o legacy_random_source do `ermo.json` (`QuedasDoMundoTest.java:2846`), e ele não muda.
- Os GameTests rodam no mundo plano (`GameTestServer.java:94`).

O mundo de verdade muda, só nos chunks novos, em ~8% do mapa. Ali muda o chão cru que as Ruínas leem (o getBaseHeight, `Rodovias.java:254`), e com ele a altura e o lugar das rodovias e dos povoados dessas zonas. Nada disso entra nas 79 digitais.

### Os riscos

1. O piso alisa também os pináculos, os arcos e os paredões das zonas estilhaçadas. O terreno da "vila na montanha" do 2º print parece ser esse; o B2 pode mudar junto.
2. A medida não é monótona: o 3,95 deu mais flutuantes que o 3,5. O valor final se confirma medindo.
3. O save de teste atual guarda os flutuantes já gerados. Nos chunks novos, a emenda com o terreno velho vira degrau nas zonas que mudaram. Usar um mundo novo.
4. Se a região de um vulcão cair em factor < 3,5, o cone fica mais liso; remedir o "topo em Y 172".
5. Os números do relevo citados nos docs (94% das colunas entre Y 48 e 79) precisam ser remedidos.
6. Sobram os flutuantes pequenos de outras fontes, rente ao chão (as notas detalham): ~500 peças e ~1.500 blocos com vão ≥ 8 no save, a maioria de 1 a 3 blocos.
7. Hoje o chão cru das Ruínas conta o topo do flutuante como chão (getBaseHeight com WORLD_SURFACE_WG: `NoiseBasedChunkGenerator.java:117-118` e `:196-216`, `Heightmap.java:138`). O piso tira esse caso também, mas muda as obras planejadas nessas zonas.

### As decisões do dono

- O conserto tira os flutuantes, mas também alisa os pináculos, os arcos e os paredões das zonas 'estilhaçadas' (~1% do mapa forte, até 8% de leve), dentro do relevo plano pedido no M1. O senhor aceita? Ou prefere manter os pináculos com o derrubador de pedaços soltos (mais caro, ~25 a 50 M eq)?
- O mundo de teste: o conserto só vale nos chunks novos. Os flutuantes já gerados ficam no save atual; recomeçar num mundo novo?
- Os flutuantes pequenos rente ao chão (as tampas finas de lama seca sobre as ravinas do Leito Seco, os degraus dos espinhos de rocha, o escombro das crateras): tratar agora, num conserto separado (~15 a 30 M eq), ou depois?

### Depende de

- Nenhuma dependência para o conserto. Coordenar com o B2 (a vila na montanha do print 17:31:36): o terreno ali parece o mesmo estilhaçado, e o piso do factor muda aquele relevo.

### Os arquivos

- `lab/gera_terra.py`
- `mods/terra/src/main/resources/data/devilsden_terra/worldgen/density_function/ermo/sloped_cheese.json`
- `mods/terra/src/main/resources/data/devilsden_terra/worldgen/density_function/ermo/factor.json (novo, gerado)`
- `mods/terra/src/main/resources/data/devilsden_terra/worldgen/noise_settings/ermo.json`
- `docs/arquitetura/06-o-chao-do-mundo.md`
- `docs/aprendizados/00-indice.md (e a lição nova)`
- `docs/arquitetura/01-ambiente.md (se o leitor de flutuantes do save virar ferramenta do lab/)`

### As notas

**A regra do dono:** "queremos evitar blocos flutuantes ao máximo" (memória `respostas-dos-75.md:22`; `plano.md:801`, "nada flutuando").

**As outras fontes de solo solto, fora do print.** Ficam de fora do piso do factor.
- **As tampas das ravinas.** O canyon do jogo corta reto em cima: o laço de y vai só até floor(centro+raio)+1 (`WorldCarver.java:85`, `:102`), com parede quase vertical (`CanyonWorldCarver.java:133-136`). No relevo achatado, a lombada 1 a 2 blocos acima do corte fica solta sobre a ravina.
  - Exemplo: 37 blocos de lama seca em x −1266..−1259, y 71..72, z 333..342, sobre 36 a 42 blocos de vão. O factor ali é 5,87: não é ruído.
  - O Leito Seco tem duas ravinas: a do jogo e a ravina_leito, com probabilidade 0,05 (5×) e espessura até 8 (`leito_seco.json:32-33`).
  - No save, com vão ≥ 8: 311 peças e 664 blocos só de solo de superfície.
- **Os degraus dos espinhos de rocha.** A placa inclinada anda até 0,7 bloco por camada, com espessura ≥ 0,5 (`EspinhoDeRocha.java:51-77`), e há camadas que só se tocam pela aresta. No save: 44 peças e 231 blocos com tufo.
- **O escombro das crateras**, posto em topo+1 pelo WORLD_SURFACE_WG (`Cratera.java:48`, `:57-61`).
- **As árvores mortas**: 8.170 peças de galho ligadas só na diagonal. É o desenho normal da árvore, não solo.

**A hora do print.** Pela geometria, o jogador estava em x ~−2790 às 17:30:43, 88 s depois do criativo. Então ele já tinha andado para oeste no sobrevivência antes de 17:29. Não muda nada no achado.

**Os scripts, só no scratchpad** (`C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\B1\`). Servem de base para a prova e para a ferramenta do lab/:
- `nbtler.py` e `local.py`: o leitor de Anvil/NBT;
- `varre_flutuantes.py`: a varredura, com o resultado em `flutuantes_tudo.json` (13.182 peças);
- `ruido_mc.py` e `valida_clima.py`: o ruído do 1.20.1 refeito e a conferência contra os biomas salvos;
- `simula_3d.py`, `simula_amostra.py` e `classifica_ruido.py`: as simulações, com o resultado em `classe_ruido.json`;
- a cópia do save está em `save\`.

Não mexi no repositório nem na instância.

## B2

- **A confiança:** alta; **o custo:** 7 a 14 M eq, 3 a 6 h; **a frente:** Ruínas (devilsden_ruinas: cidade/PlantaDaRuina)

### O que se vê

No print 2026-11-22_17.31.36 o dono voa no criativo a ~3,1 km a oeste do spawn, na reta do log entre (-48, 152) e (-4.669, 1.308): sprint voando a ~22 blocos/s, de 17:29:15 a 17:31:36. Aparece um espigão de ~65 blocos (do chão em y 68 ao topo em 133) com uma casa encravada perto do topo e outra no pé, em cima de um pedestal.

Conferi no save, só lendo. As casas estão nos chunks (-191,56), (-190,55) e (-190,56). Num raio de ~256 blocos não há asfalto, calçada nem rua. Ou seja, não é vila: é uma RUÍNA SOLTA (a PlantaDaRuina, de 1 a 3 prédios).

- **Casa A** (CASA de reboco, com telha e mobiliada): lote x -3048..-3038, z 902..911, piso em y 78. O chão em volta vai de 70 a 103. Dá aterro de até 8 (a base de concreto rachado de y 72 a 77 é o pedestal do print) e corte de até 25 (o entalhe no espigão).
- **Casa B** (CASA de tijolo, quase toda caída): lote x -3036..-3029, z 889..895, piso em y 119. O chão em volta vai de 104 a 133. Dá corte de até 14 (o paredão ao norte) e aterro de até 15 (a base de pedregulho de y 113 a 118, pendurada no flanco sul).

Nos cantos das células de 4 em volta de cada lote, o chão varia 41 (A) e 43 (B) blocos. Ao sul ficou o entulho das explosões da ruína (os chunks de z 57).

### A causa

São três buracos somados.

1. **O lugar do povoado não olha o relevo.** O `Povoados.sortear` (mods/ruinas/src/main/java/com/devilsden/ruinas/povoado/Povoados.java:150-164) tira o ponto da célula só pela semente. Os únicos filtros são o vulcão (Povoados.java:160) e, na ruína, a folga das vilas e metrópoles (Povoados.java:220-231).

2. **Os prédios da ruína solta também não olham o relevo.** A `PlantaDaRuina.de` (cidade/PlantaDaRuina.java:80-107) sorteia de 1 a 3 prédios de 7 a 12 de lado em qualquer ponto do disco, com até 8 tentativas (:82). Aceita a primeira que não encosta em outro prédio, num trilho ou numa rodovia (o `livre`, :147-171). O piso é o chão cru do MEIO do lote (:102). Não há conta de declive; o doc 08 diz "na altura do chão do seu centro" (docs/arquitetura/08-cidades-e-estradas.md:269). Só o estabelecimento solto confere o chão, e só em 4 cantos, a até 5 do piso (PlantaDaRuina.java:135-140).

3. **A Construcao assenta qualquer piso, sem limite.**
   - Enche do chão até o piso; o próprio comentário diz que a fundação "fica à mostra, como um muro de arrimo" (Construcao.java:49-53 e 257-263).
   - Tira tudo acima do piso nas colunas do lote (Construcao.java:266, chamando `Estrada.limparAcima`, Estrada.java:685-703, que não tem teto).
   - No espigão: o meio de A caiu no flanco, e saiu um pedestal de 8 de um lado e um entalhe de 25 do outro. O meio de B caiu perto do topo, e saiu um paredão de 14 e uma fundação pendurada de 15.

**Nas vilas é parecido, mas preso às ruas.**
- O lote pega o piso da rua da frente (PlantaDaVila.java:609-611).
- O `cabe` não olha o chão (PlantaDaVila.java:643-689).
- Só os estabelecimentos grandes pedem o chão a até 6, em 5 pontos (PlantaDaVila.java:336-339).
- As esquinas sobem até 1 em 3 (PlantaDaVila.java:173-191).

A metrópole não tem o problema: o chão dela é aplainado antes (a Terraplenagem).

### O conserto proposto

PROPOSTA DO AGENTE: a regra vale por PRÉDIO, nunca por povoado. O Povoado da ruína fica como está; assim os 8 leitores do `ruinaDaCelula` (quedas, bases, pistas, presídios, mineradoras, aterros, indústrias, postos) não mudam.

**A regra, na `PlantaDaRuina.de`, depois do `livre` de cada tentativa:**
1. Medir o chão cru (`greide.chaoEm`) nos cantos das células de 4 do gerador (`QuedasDoMundo.CELULA_DO_GERADOR`, pública) que cobrem o lote com 1 bloco de folga. Os cantos ficam guardados num mapa da ruína, e as tentativas os reaproveitam.
2. O lugar vale se o corte e o aterro de cada coluna ficam até `DECLIVE = 4`. Pela lição o-canto-da-celula-e-o-teto-da-coluna, os cantos dão o teto de cada coluna.
3. O piso fica o de hoje (o chão do meio) quando ele já cabe. Quando não cabe, vira o meio entre o canto mais alto e o mais baixo (o mesmo nível do assento das quedas, `CORTE_DO_ASSENTO = 4`).
4. Se nem assim cabe, vai para a próxima tentativa. As tentativas passam de 8 para 16; as 8 primeiras saem com os sorteios de hoje (`k*131 + t*7` não colide até t = 15).
5. A ruína que ficar sem prédio guarda só o entulho das explosões.

O estabelecimento solto continua como está (opcional: conferir os cantos das células, a até 5). As vilas não mudam (ver as decisões).

**Os testes, no PlantaDaRuinaTest:**
- (a) No chão plano, as 200 plantas iguais às de antes, pelo hash tirado antes do conserto.
- (b) No RelevoDeMentira e no relevo serrilhado: nenhum prédio com canto a mais de 4 do piso, pelo menos 90% dos prédios de hoje, e nenhuma medida zero (a lição um-zero-na-medida-e-defeito).
- (c) A calibração: a regra de hoje, no relevo de teste, tem de dar prédios acima de 4 (no mundo do dono deu 30%); se não der, o chão de teste ficou suave.

**A prova no jogo, num mundo NOVO:** com a semente do dono, -977011983113982915, ir a (-3043, 120, 906): as duas casas somem ou mudam de lugar. Depois, ler o save com os scripts deste escopo e medir o corte e o aterro dos prédios de ruína da área gerada.

**Os docs:** o 08 (As ruínas soltas, Medido e Onde quebra), o "O que foi medido" da lição do canto da célula, o 04-ajustes-da-alpha e a memória.

### As digitais

Previsão: NENHUMA das 79 muda. Quem confirma é o build.

1. Fora da PlantaDaRuina, quem lê a ruína lê o Povoado (`ruinaDaCelula`), e ele não muda.
2. As digitais feitas no RelevoDeMentira não guardam prédio de ruína: o HidrantesTest (a rua, as vilas e os 300 desenhos), o HashDeAntes, o mundo 11 do AvioesDeAntesTest, o QuedasTest e o PlantaDaMineradoraTest.
3. As do Carros que andam pelos chunks (VariacoesTest, RodoviasDeAntesTest, FrotaSemAQuedaTest) usam o `ComposicoesTest.mundo(11)`, de chão suave: varia ≲ 2 num lote. Ali nenhum prédio é recusado e o piso fica o de hoje. É por isso que o piso só muda quando o de hoje não cabe: o meio do intervalo para todos poderia mexer 1 bloco nos pisos das ruínas desse mundo e, por eles, nos carros das garagens.
4. As da decoração saem de prédios sintéticos (`DigitaisDa2STest.amostra`), não do lugar no mundo.

Se o dono pedir a regra também nas vilas, mudam pelo menos as vilas do HidrantesTest (0xB485EB0B5C252E75L e 0x19D443350724E72AL) e as 2 vilas do HashDeAntes. Aí entra a RegraDaB2 com a regra de antes.

### Os riscos

1. **O mundo de hoje do dono** guarda as casas do espigão nos chunks já gerados, e uma ruína gerada pela metade pode sair cortada na divisa com o chunk novo (a lição foto-de-mudanca-so-em-mundo-novo). Jogar e fotografar num mundo novo.

2. **Um pouco menos de ruína:** ~4,5% menos prédios, e ~3% dos lugares de ruína ficam só com entulho, quase todos na montanha. O morro fica mais vazio de ruína; o dono quer cidades e estruturas nas montanhas no futuro (01-capitulo-1-ambientacao.md:162). Piora pouco a G2.

3. **A conta mede o chão cru.** A cratera, a ravina e a boca de caverna, que vêm depois, ainda podem deixar um aterro maior no mundo (a lição a-conta-nao-e-o-mundo).

4. **O custo:** ~80 a 100 medidas do chão cru por ruína, a ~2 ms cada, ou seja ~0,2 s uma vez por ruína, na thread da geração, dentro do `computeIfAbsent` dela. Hoje são ~3 a 5 medidas.

5. **O VariedadeTest** (o medidor, no RelevoDeMentira) conta as CASA, ESQUELETO e MURO das ruínas: a contagem cai um pouco. Conferir as travas dele no build.

6. **O tamanho dos prédios:** o lote pequeno cabe mais vezes (a lição a-variante-que-procura-o-lugar-muda-a-chance). A área média medida cai 2% (de 88,7 para 86,7). Se incomodar, conferir o declive com o lote de 12×12.

7. **O solto** continua conferindo só 4 cantos, o que pela lição é só um piso: um entalhe raro ainda pode aparecer nele.

### As decisões do dono

- O limite do corte e do aterro do prédio da ruína: 4 (proposta: igual ao assento das quedas e ao posto da rodovia), 5 (igual ao solto) ou 6 (igual aos estabelecimentos da vila). No relevo do mundo dele, com 16 tentativas, o 4 guarda ~95% dos prédios de hoje e o 5, ~97%.
- A ruína que fica sem prédio (~3% dos lugares, quase todos no morro): fica só o entulho das explosões (proposta) ou some de vez.
- As vilas: a regra vale também para os lotes de casa? Proposta: não agora. Ele aprovou 'a cidade acompanhando o morro', e lote vazio no morro piora o 'mapa vazio'. Se quiser, entra junto da G2, com a RegraDaB2 e as digitais novas das vilas (+10 a 20 M eq).
- Descartar o povoado inteiro (a ruína ou a vila) no morro: proposta NÃO. No relevo do mundo dele, o chão varia mais de 16 em 56% dos discos de raio 30 e em 100% dos de raio 90: sumiria a maior parte das ruínas e das vilas. Além disso, a vila é nó das rodovias, e mudaria a malha e dezenas de digitais.
- O estabelecimento solto passa a conferir os cantos das células (hoje confere 4 cantos, a até 5)? Opcional.
- Depois do conserto, jogar e fotografar num mundo novo: o save de hoje guarda o espigão.

### Depende de

- G2 (os assentamentos 30% maiores) mexe no mesmo arquivo, no raio e no número de prédios da PlantaDaRuina. A B2 entra antes ou na mesma frente, e a G2 já herda a regra. Raio maior dá mais espaço para achar chão plano.

### Os arquivos

- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\cidade\PlantaDaRuina.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\test\java\com\devilsden\ruinas\cidade\PlantaDaRuinaTest.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\arquitetura\08-cidades-e-estradas.md`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\aprendizados\o-canto-da-celula-e-o-teto-da-coluna.md`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\design\04-ajustes-da-alpha.md`
- `(só se o dono estender às vilas) C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\cidade\PlantaDaVila.java`

### As notas

**MEDIDO no mundo do dono**, só lendo: 37.212 chunks completos. Simulei 6.000 ruínas com o mesmo sorteio da PlantaDaRuina, longe de toda obra. Usei como chão o heightmap OCEAN_FLOOR, uma aproximação do chão cru.

- **Hoje:** 1,86 prédios por ruína (o PlantaDaRuinaTest dá 1,9). O corte ou o aterro nas colunas do lote passa de 4 em 30% dos prédios, de 8 em 13%, de 15 em 7% e de 20 em 4,8%. O espigão do print está no fim dessa lista: 25 e 15.
- **Com a regra** (piso no meio do intervalo, limite 4):

| tentativas | limite | prédios guardados | ruínas sem prédio |
|---|---|---|---|
| 8 | 4 | 89,6% | 4,5% |
| 16 | 4 | 95,5% | 2,8% |
| 16 | 5 | 97,4% | 1,9% |

  Com 16 tentativas e limite 4 são ~100 medidas do chão cru por ruína, sem guardar os cantos. Com o piso sempre no chão do meio (o de hoje, sem o meio do intervalo), 8 tentativas guardam só 82,6%.
- **Por povoado:** num disco de raio 30 o chão varia mais de 16 em 56% dos lugares; no de raio 90, em 100%.
- **A frequência:** as vilas não mudam (16 por 100 km², 08-cidades-e-estradas.md:1872). As ruínas continuam nos mesmos 98 lugares por 100 km², com ~4,5% menos prédios.

**Os scripts e as tabelas:**
- C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\B2\acha_telhas.py (acha as telhas no save)
- C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\B2\le_area.py e C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\B2\mapa.py (os blocos e o mapa do espigão; saem em C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\B2\espigao_topo.tsv e C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\B2\espigao_construcao.tsv)
- C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\B2\relevo_do_save.py, C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\B2\variantes.py e C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\B2\variantes2.py (a simulação; o relevo guardado em C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\B2\relevo.pkl)

**Onde fica:** semente -977011983113982915; a casa A em (-3043, 78, 906), a B em (-3032, 119, 892). A gravação desse print está em docs/design/estudos/alpha-jogavel/ajustes-22-11/2-vila-na-montanha-17.31.36.webp.

**Se o dono estender às vilas:** +10 a 20 M eq e +2 a 4 h. Entram a RegraDaB2, a regra de antes, as digitais novas das vilas, e o lote no morro também sai dos `lotesVazios()` da 4R, senão o posto de saúde e a obra parada vão para ele.

**Alternativa maior,** para a G2: assentar a casa num patamar com talude (como a volta do assento das quedas) em vez do muro vertical. Custaria 15 a 30 M eq.

**FORA DO ESCOPO**, não investigado: a ~45 blocos do espigão, em x -2999..-2994, z 846..851, y 72..90, há 61 blocos de lava na superfície (uma cascata de lava). Vale conferir contra a regra "nada gerado aceso".

## B3 — os guard rails (a defensa metálica) da rodovia não se emendam na diagonal

- **A confiança:** alta; **o custo:** 25 a 40 M eq, 8 a 12 h; **a frente:** Ruínas: a rodovia (a defensa da 3R, estrada/Defensas e Estrada) e o cliente das Ruínas

### O que se vê

Na rodovia que não corre no eixo do mundo, a defensa vira uma fileira de pedaços soltos. Cada bloco desenha a sua lâmina girada de 22,5° e presa ao meio do próprio bloco, então cada pedaço começa de lado em relação ao fim do anterior: é o dente de serra do print. Onde a faixa de fora pega dois blocos no mesmo x, saem duas lâminas lado a lado (a escada). Nas subidas, a lâmina pula um bloco inteiro de altura.

Medido no save do dono (li cópias dos .mca no scratchpad, sem tocar na instância):
- 856 blocos de defensa em 107 fileiras.
- 71% deles (610) têm a lâmina a ±22,5°, 29% estão no eixo e nenhum está a 45°.
- Das 661 emendas entre lâminas inteiras vizinhas, 504 (76%) abrem; 497 delas ficam nas fileiras tortas.
- No eixo, 144 de 160 emendas fecham. As 14 abertas são degraus de 1 bloco.
- 52 emendas (8%) têm o degrau de altura. Na fileira de x −5530 a −5508 há um degrau a cada 3 blocos.

A fileira do print é muito provavelmente a de x −5041 a −5022, z 793 a 798. O log põe o jogador em x −5.000 a −5.200, z ~800, entre 17:33:03 e 17:33:25, e o print é das 17:33:40. Nessa fileira:
- a rodovia corre a 14,7° e as lâminas estão a 22,5°, em fileiras de 4 blocos;
- dentro de cada fileira, a lâmina seguinte começa 6,4 px de lado;
- na troca de fileira, ela salta 9,1 px para o outro lado;
- em x −5039 há dois blocos (z 797 e 798), com 13,1 px entre as lâminas.

### A causa

Três causas juntas, todas no código.

1. O modelo não sabe onde a linha passa. A lâmina é a mesma caixa em todo bloco, presa ao meio dele: de x 0 a 16, z 3 a 5, com o poste em 7–9 (lab/gera_rua_3r.py:782-783). Ela só gira (gera_rua_3r.py:775, ANGULOS = [45, 22.5, 0, -22.5]; e :804, girar em volta de (8,8,8) com o rescale). Na rodovia torta, o bloco é a coluna rasterizada, e o meio dele fica até 8 px fora da reta. O pedaço de cada bloco carrega esse erro, e as pontas não se encontram.

2. O ângulo é arredondado a 22,5°. Defensas.estado (Defensas.java:137-157) arredonda o rumo para a pista em 16 direções: k = round(graus/22,5) na linha :143, e o FACING e o ANGULO 0-3 nas linhas :144-156. É o limite do JSON: o elemento só gira 0, ±22,5 e ±45 graus (a lição o-giro-do-modelo-so-tem-cinco-angulos; 10-a-ferrovia.md:439-441). O FaceBakery do 1.20.1 gira em volta da origem e depois estica 1/cos nos eixos x e z (FaceBakery.java:24-25, 163-199 e 207-210). Por isso a lâmina de 22,5° cobre exatamente 16 px no eixo maior e 6,63 px no menor. Ela só emendaria numa rodovia a 22,5° com os blocos em cima da reta, e isso nunca acontece: a rodovia é a curva suave do Povoados.curva (Povoados.java:343-370), em qualquer ângulo. A 45°, a diagonal de 8 vizinhos emenda (conferi a conta), mas o save não tem nenhum bloco a 45°.

3. A coluna é uma faixa, não uma linha. Defensas.naColuna põe a defensa em toda coluna com |lado| em [borda − 1, borda) (Defensas.java:116-119), e o lado é medido no meio da coluna (Estrada.java:231-243). Na diagonal, essa faixa às vezes pega dois blocos no mesmo x: a escada de 4 vizinhos, com lâmina e poste duplos.

Por cima disso, a altura. O bloco fica em h + 1, em cima do acostamento cheio (Estrada.java:296-300 na ponte; 310-315 no aterro e na curva), e a lâmina pula 16 px a cada degrau do greide.

Divergência com o doc: 08-cidades-e-estradas.md:865 diz "com a escala do jogo: os blocos vizinhos na diagonal emendam". Isso só vale para 0°, 90° e a diagonal exata de 45°. O medido desmente; pela regra do dono, vale o medido, e o doc tem de ser corrigido junto com o conserto.

Como os trilhos ficaram contínuos: não com peças fixas por bloco, mas com o DONO.
- Cada bloco desenha o seu pedaço da linha verdadeira, em 16 direções primitivas e 76 formas com o desvio do dono (10-a-ferrovia.md:351-366).
- O modelo é feito em código, porque o JSON não gira em qualquer ângulo (ModelosDosTrilhos, :439-447).
- O desenho passa até 1,62 bloco para as colunas vizinhas sem escrever bloco nelas (:341).
- A emenda é um número dividido: a borda onde o de trás termina é a mesma onde o da frente começa (:394, :636-638).
- A via contínua de 07/10/2026 (commits 454bb49a e 164aae85) levou isso para a vertical (:602-650).

Os "postes conectados" de 07/10 (commits 48ac6275 e 3805a350) foram outra coisa: as juntas do poste, o braço preso no poste e a cabeça presa no braço. Não tratam de linha na diagonal.

O que já desenha uma linha da rodovia em qualquer ângulo e altura:
- a cerca de arame farpado da 3O (CercaDaRodovia.java:30-48), com o arame desenhado pelo FiosRenderer de mourão a mourão;
- a lança da cancela: a ficha fica no block entity e o CancelaRenderer desenha (10-a-ferrovia.md:545-556).

### O conserto proposto

PROPOSTA DO AGENTE. O princípio é o dos trilhos: um dono por passo da linha verdadeira, e a emenda pela borda dividida.

1. O TRAÇADO SEM ESCADA (em Defensas.naColuna)
- A linha da defensa é a paralela à rodovia em |lado| = borda − 0,5, o meio da faixa de fora. É a mesma linha que o poste de luz e a cruz já usam (PostesDeLuz.java:379-381; Rua3R.java:868).
- A rodovia se divide em faixas de 1 bloco no eixo maior dela naquele ponto: x se |dirX| ≥ |dirZ|, senão z.
- A coluna dona de cada faixa é a que contém o ponto da linha no meio da faixa. Sai um bloco por faixa, numa linha de 8 vizinhos, nunca dois no mesmo x.
- Todo dono fica a até 0,5 bloco da linha, dentro da faixa [borda − 1, borda] de hoje. Nenhuma coluna nova é usada.
- Cada dono guarda a ENTRADA e a SAÍDA: onde a linha cruza as duas bordas da faixa. A conta usa só o x da borda, então as duas colunas vizinhas acham o mesmo número.
- onde, temNoPedaco, forma e amassadas ficam como estão. O contrato da 3C, a cruz e as buscas do dev não mudam.
- Na vista de cima da fileira do print, sai uma linha só, com dobras de no máximo 6,5°.

2. A LÂMINA DE BORDA A BORDA
As "peças de diagonal e de canto" viram uma peça só, em qualquer ângulo. A lâmina vai do ponto de entrada ao de saída, deslocada 4 px para a pista. Assim a face fica onde está hoje e o carro batido da 3C continua encostado nela (Acrescimos3C.java:136-141). O poste fica no meio do pedaço, atrás da lâmina. Perto de 45°, o eixo das faixas troca de x para z; o dono do ponto de troca vai da última borda de x à primeira de z. Há três formas de desenhar:

B (recomendada): a FICHA DA DEFENSA, como a lança da cancela e o arame da cerca.
- O dono ganha um block entity com os dois pontos em float (x, z e altura). A altura sai do greide contínuo, então a lâmina também sobe sem degrau, como a via contínua.
- O block entity guarda também a forma e a ferrugem. Ele é escrito na geração como o CercaDaRodovia.java:521 já faz.
- Um renderizador no cliente desenha a lâmina e o poste.
- Ganhos: qualquer ângulo; a troca de eixo sem estado novo; a altura contínua sem custo extra; e as pontas cortadas quando falta o vizinho, como o "faltou" do FiosRenderer.
- Custos:
  - O desenho acontece a cada quadro. É pouco: ~45 defensas por km² no save; numa ponte longa, ~200 à vista.
  - O jogo para de desenhar a 64 blocos (BlockEntityRenderer.java:18-23); é preciso subir para 256, como nas torres.
  - Usar a GuardaDoQuadro.
  - Desenhar numa passada só (a lição o-iris-inverte-as-passadas-do-block-entity).

A (alternativa, o caminho do ViaContinua): o modelo assado em código, um por estado.
- O estado guarda FACING, ENTRADA e SAÍDA, estas de 2 em 2 px (16 valores cada, de −8 a 22 px).
- Ganhos: custo zero por quadro e nenhum limite de distância.
- Custos:
  - Com a inteira e a amassada, são 4.096 estados novos. A ~2,5 a 4 KB por estado, isso dá ~10 a 16 MB. O motivo do peso: cada estado guarda um ArrayTable com o índice de todos os valores de todas as propriedades (StateHolder.java:134-151), por isso nunca uma propriedade de centenas de valores.
  - O canto da troca de eixo pede estados a mais.
  - O degrau de altura continua.

C (não recomendada): a conexão da cerca. O poste fica no meio do bloco, e braços retos ou de 45° vão até os vizinhos. Emenda, mas na rodovia torta vira um serrote de retas e 45° (ver a vista de cima). Não fica fluida como os trilhos.

3. O RESTO
- A PONTA enrolada para o chão (forma 5) no começo e no fim de cada fileira. Ela está desenhada no gerador mas nunca é posta: Defensas.forma não a devolve (Defensas.java:76-102), e o save não tem nenhuma.
- O poste de luz da rodovia usa a mesma linha. Hoje ele some quando cai na coluna da lâmina, porque ela não é firme por cima (Estrada.java:504-512). Isso deve virar uma regra da conta.
- Corrigir o doc 08:865.
- Um teste de emendas: em N trechos, todo par de donos vizinhos tem a mesma borda, a menos de 1e-6; um dono por faixa; todo dono cai numa coluna de acostamento ou de ponte; a troca de eixo funciona; com B, a altura não tem degrau.
- Um GameTest.
- A vitrine da 3R com a diagonal, o canto e a rampa.
- Fotos num mundo novo, da fileira torta e de uma rampa como a de x −5530.

ONDE MAIS AS BARREIRAS APARECEM
- A mureta das pontes sem defensa (20% delas): blocos de concreto cheios, com falhas (Estrada.java:302-307). Na diagonal fazem a escada normal de blocos; não há lâmina para emendar.
- Os bloqueios militares das rodovias (BloqueiosMilitares.java:407-433): a concertina atravessada, as barreiras de concreto em chicana e os sacos de areia ao longo da via. Todos usam o rumo de 4 direções, "na diagonal, o eixo maior" (:381-387). Na rodovia torta ficam até 45° fora da via e em escada. É o mesmo defeito.
- Os bloqueios policiais (Bloqueios.java:293, Sinalizacao.rumo, também de 4 direções): ficam nas ruas das cidades, no eixo, sem defeito.
- O alambrado do aeroporto (PlantaDoAeroporto.Cerca, sempre em x ou z) e o dos prédios: ficam no eixo e emendam.
- A cerca de arame farpado da rodovia já segue a curva. É o molde da opção B.

### As digitais

Não (confiança alta; a prova final é o trem com as 79 iguais).

- Nenhuma das 79 linhas [medida] (digitais-e6c8c78b.txt) lê o bloco da defensa. Elas medem os desenhos, as frotas, os bloqueios, as quedas, as minas, o lixo e os veículos.
- O Carros só lê o contrato Defensas.amassadas (Acrescimos3C.java:119). O grep não acha outro mod que leia o bloco.
- As buscas e o medidor do dev leem onde, temNoPedaco, forma e amassadas. A proposta mantém essas quatro funções.
- Os carros dos chunks das metrópoles não encontram defensa, porque Defensas.naCidadeDaPonta a tira de dentro das cidades.

O que muda é só o mundo: os blocos da defensa na faixa de fora (um por faixa) e, por tabela, os postes de luz que hoje somem quando caem na coluna da lâmina. Nenhuma digital mede isso, já que os postes da conta são os mesmos.

Os chunks já gerados ficam como estão; o conserto só aparece num mundo novo (a lição foto-de-mudanca-so-em-mundo-novo).

### Os riscos

Riscos da opção B:
- A distância: o jogo para de desenhar o BER a 64 blocos. É preciso subir para 256, senão a defensa some de longe.
- O custo por quadro: medir numa ponte com defensa dos dois lados.
- A sombra do Iris e o desenho que passa do bloco: usar a GuardaDoQuadro.
- A camada por cima: desenhar numa passada só (a lição o-iris-inverte-as-passadas-do-block-entity). A ferrugem deve ser outra textura, não uma camada a mais.
- O BER acende com uma luz só e não tem a oclusão de ambiente; numa chapa de metal fina, isso passa.
- A colisão tem de seguir a corda.

Riscos da opção A:
- Os estados: 4.096 estados a ~2,5 a 4 KB cada. Nunca usar uma propriedade de muitos valores.
- O canto da troca de eixo pede estados.
- O degrau de altura continua.
- A luz da face de lado (a lição a-face-paralela-pega-a-luz-do-vizinho), a UV explícita (a-uv-fora-do-quadro-le-o-vizinho) e as faces no mesmo plano na emenda (duas-faces-no-mesmo-plano-piscam).

Riscos das duas:
- A faixa da Estrada e a linha da defensa têm de concordar na borda. O lado do Povoados.posicao é a distância ao segmento mais perto, e a paralela com juntas em meia-esquadria difere uns milésimos nos vértices. Se discordarem, o dono cai numa coluna de talude e fica um buraco. O teste precisa conferir que todo dono cai numa coluna de acostamento ou de ponte.
- As bordas têm de sair só do x ou do z da borda, sem depender da estação da coluna. Senão, dois chunks arredondam diferente.
- A amassada (pedaços de 8) precisa da transição nas pontas, senão fica um degrau de 2 px.
- O poste de luz na mesma linha pode atravessar a lâmina, se nascer na coluna vizinha à do dono.
- Mudar o critério do chão da ponta, do chão do mundo para o chaoEm do greide, muda algumas colunas. Nenhuma digital mede isso.
- A vitrine, as buscas e o medidor dependem da API de hoje.

Risco da opção C: o resultado continua em serrote, e o dono pode pedir de novo.

### As decisões do dono

- Qual desenho: B, a lâmina contínua de cima e também nas subidas, desenhada como a lança da cancela e o arame da cerca, com um custo pequeno por quadro (a recomendada); A, contínua de cima, mas o degrau de 1 bloco nas subidas fica; ou C, a conexão da cerca, que emenda mas fica em serrote na rodovia torta.
- Nas subidas, a lâmina também deve subir sem degrau, como a via contínua dos trilhos? No save dele, 8% das emendas têm o degrau; na fileira de x −5530 a −5508, há um degrau a cada 3 blocos.
- Os postes da defensa: um em cada bloco, como hoje, ou um a cada 2 blocos, como nas defensas de verdade (proposta do agente)?
- As pontas: pôr a lâmina enrolada para o chão no começo e no fim de cada trecho de defensa? A peça já existe e nunca foi posta (proposta do agente).
- O poste de luz no trecho com defensa: some, como acontece hoje quase sempre, ou fica atrás da lâmina?
- Os bloqueios militares nas rodovias tortas (a concertina, as barreiras em chicana e os sacos de areia, hoje em 4 direções e em escada): o mesmo conserto agora ou num item à parte?

### Depende de

- a escolha do dono entre B, A e C, e se a lâmina deve subir sem degrau
- a vaga de build (um build inteiro por vez, ~65 a 76 min), uma rodada de fotos num mundo novo e a medida de FPS numa ponte com defensa (opção B)

### Os arquivos

- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\estrada\Defensas.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\estrada\Estrada.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\BlocosDaRua3R.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\bloco\PecaDaRua3.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\bloco\ (novo: o block entity da ficha da defensa, no molde do CancelaBlockEntity/FiosBlockEntity)`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\client\java\com\devilsden\ruinas\client\ (novo: o renderizador da defensa, com a GuardaDoQuadro; ou, na opção A, os modelos em código no molde do ModelosDosTrilhos) e DevilsDenRuinasClient.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\estrada\PostesDeLuz.java (só a regra do poste de luz no pedaço com defensa)`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\lab\gera_rua_3r.py`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\resources\assets\devilsden_ruinas\blockstates\defensa_metalica.json e models\block\defensa_metalica_*.json (gerados)`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\test\java\com\devilsden\ruinas\estrada\Frente3RTest.java (e um teste novo de emendas)`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\dev\src\main\java\com\devilsden\dev\VitrineDa3R.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\dev\src\main\java\com\devilsden\dev\IrNaRua3R.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\arquitetura\08-cidades-e-estradas.md (a linha 865)`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\arquitetura\05-ferramentas-de-teste.md`

### As notas

CUSTOS (M eq = milhões de tokens equivalentes):
- B: 25 a 40 M eq, 8 a 12 h (é o número dos campos acima).
- A: também 25 a 40 M eq, 8 a 12 h. Para a subida sem degrau depois, mais 10 a 20 M eq, e os estados multiplicam.
- C: 10 a 18 M eq, 4 a 6 h.
- As horas incluem 1 a 2 builds inteiros, a rodada de fotos e a revisão.

PROVAS NO SCRATCHPAD (tudo em C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\B3-guard-rails\):
- save-copia\: as 73 regiões copiadas da instância (218 MB; pode apagar depois).
- defensas.json: as 856 defensas do save, com os estados.
- scripts\ler_defensas.py: o leitor NBT/Anvil.
- scripts\analisar.py: as fileiras.
- scripts\simular.py: a conta do FaceBakery do 1.20.1, lâmina por lâmina.
- scripts\medir_emendas.py: as 661 emendas.
- vista-de-cima-fileira-do-print.png (gerada por scripts\vista_de_cima.py): a fileira do print de cima, hoje, na proposta A (as dobras de 6,5° no máximo) e na opção C (o serrote).

DIVERGÊNCIA (trava de coerência): o doc 08:865 afirma que os vizinhos na diagonal emendam; o medido desmente. Pela regra do dono, vale o medido. Não editei nada; fica para quem implementar corrigir o doc.

DE ONDE VEIO CADA DADO:
- O print é do mesmo arquivo copiado em docs\design\estudos\alpha-jogavel\ajustes-22-11\3-guard-rails-17.33.40.webp.
- A fileira do print foi identificada pelo log (latest.log, as cargas de chunk das 17:33) e pelo padrão de 4 blocos por fileira. É provável, não certo.
- Confirmado no código do jogo (lab/fonte_mc.py): o FaceBakery (o rescale aplicado depois do giro), o StateHolder.populateNeighbours (o ArrayTable por estado) e o BlockEntityRenderer.getViewDistance (64).
- A estimativa de ~2,5 a 4 KB por estado é minha, conferida contra os ~4 KB que o doc 10 mediu para os trilhos.

NÚMEROS DO SAVE:
- As formas: inteira 722, amassada 55, lâmina no chão 24, poste torto 30, só o poste 15, pendurada 10, ponta 0.
- Nas fileiras no eixo, as lâminas já emendam (144 de 160); o defeito é só da rodovia torta e dos degraus.

OUTROS:
- Ninguém notou antes porque as fotos da 3R (d3-3r_b a _h) mostraram a defensa de perto. A vitrine põe as lâminas em fila no eixo, que emenda.
- A instância e o repositório não foram tocados.

## B4: o extintor dentro da cadeira (a cadeira de pressão da farmácia, com o extintor da parede no bloco de cima)

- **A confiança:** alta; **o custo:** 25 a 45 M eq, 10 a 18 h; **a frente:** decoração: a conta dos interiores (Interiores, a parte 2 e a parte 3, Aeroporto4A/Interiores4S) e os modelos (o lab gera a caixa real)

### O que se vê

Achado no save do dono, só por leitura dos arquivos (saves/New World, r.-10.1.mca, chunk lido em 22/11/2026). O print 2026-11-22_17.38.26 é numa FARMÁCIA.

- A CADEIRA é a `devilsden_decoracao:cadeira_de_pressao` [estado=inteiro, facing=north, variante=0], em (-4854, 67, 841). A variante 0 é a cor petróleo com o anel.
- O EXTINTOR é o `devilsden_decoracao:extintor` [estado=inteiro, facing=north], no bloco de cima, (-4854, 68, 841). Está pendurado na parede `reboco_rachado` em (-4854, 68, 842).
- O chão é `concreto` em y 66. A janela (`vidraca`) fica em (-4855, 68, 842) e a luminária de teto em (-4854, 69, 840).
- O encosto da cadeira vai até 17 px (modelo cadeira_de_pressao.json:81-86, de [3, 7.5, 12] a [12, 17, 14.5]). O corpo do extintor começa no y 0 do bloco dele (extintor.json:80-85, de [6, 0, 11.4] a [10, 9, 15.2]).
- Resultado: o pé do extintor fica 1,0 px dentro do alto do encosto, numa área de 4 × 2,5 px. Medi com as caixas dos dois modelos, nos 4 rumos. Visto de cima e de frente, parece que o extintor está plantado na cadeira.

O "OUTRO OBJETO" ao lado É PARTE DA CADEIRA: é o aparelho de pressão de farmácia, desenhado no mesmo bloco (x de 12 a 16 do modelo, linhas 421-902).
- A caixa branca é `plastico_branco` [12,5,3]-[16,9,13].
- O retângulo preto é a tela (`tela`, [12.6,11,8.8]-[15.4,14.4,9]), no monitor [12.4,9,9]-[15.6,15,12.5].
- A abertura preta é o anel do braço (`d4s_gaveta_dentro`, de [12,9,2.5] a [16,13.4,8]).
- A cadeira está virada para o norte e a câmera olha para o sul, por isso o aparelho aparece à esquerda e o braço branco à direita. Bate com o print.
- Mais à esquerda, a estante com as caixinhas coloridas é outro bloco: `prateleira_de_remedios`, em (-4853, 67, 841). Ela não entra na cadeira: o aparelho termina em x = 16 e só encosta.

No mundo todo do dono há só 2 cadeiras de pressão. Uma delas tem o extintor em cima.

### A causa

CAUSA (certa): é a ordem dos passes, e falta uma checagem no passe de depois.

1. Parte 2. O `Sala.completar()` (Interiores.java:2422) põe o extintor na parede (Interiores.java:2494-2496). A FARMACIA está na lista ONDE do EXTINTOR (Interiores.java:1605-1607). O caminho é `naParede(m, pertoDaPorta)` (Interiores.java:2776: até 3 passos de uma porta) e depois `naParede(i, m, rumo)` (Interiores.java:2763). Esse passe confere `livreEmCima(x, z, true)` (Interiores.java:2750-2755): o extintor não vai em cima de móvel que passa do bloco. Só que a conferência olha o móvel do chão que existe NAQUELA HORA, e a célula estava vazia. Por isso marca `naParede[i] = true`.

2. Parte 3, que vem depois (Interiores.java:1858-1863: primeiro o completar, depois o parteTres). O caminho até a cadeira é:
   - Interiores.java:2025 (`Interiores4S.parteTres`);
   - Saude4S.parteTres (Saude4S.java:494-505), no caso FARMACIA, com 35% de chance (`PRESSAO_NA_FARMACIA`, Saude4S.java:95);
   - `cadeiraDePressao` (Saude4S.java:634-638), que chama `Interiores4S.encostado(s, q, CADEIRA_DE_PRESSAO, v, 4)` (Interiores4S.java:94-116): encostada numa parede, até 4 passos da entrada;
   - `Aeroporto4A.por` (Aeroporto4A.java:149-183) e, dentro dele, `Arranjo.livre` (Interiores.java:3109-3115), que só olha `reservada` e `ocupa`.

   Nenhum desses lê `Sala.naParede[i]`. O `Aeroporto4A.por` só confere o bloco de cima no Volume e só para `precisaDoDeCima()` (altura acima de 16). A cadeira tem altura 14 (Mobilia.java:159) e está em `PASSAM_DO_BLOCO_4S` (Mobilia.java:751), ou seja, o código já sabe que ela passa do bloco. Mas o pôr da parte 3 não usa o `passaDoBloco()`.

3. No mundo, o `Mobiliar.porNaParede` (Mobiliar.java:807-821) não confere de novo. O comentário diz "O móvel do chão embaixo, se houver, fica".

4. Os testes não pegam:
   - O `InterioresTest.conferir` (InterioresTest.java:197 em diante) e o `Frente4STest.aRegraDoMundoNaConta` (Frente4STest.java:404-446) conferem um por célula, a parede atrás, o alto contra o Volume e o que avança. Nenhum confere "o de parede em cima do que passa do bloco".
   - Essa conferência só existe para a indústria (Frente3ITest.java:127-129).

Por que não é só azar: os dois procuram a mesma faixa de parede perto da porta (o extintor a até 3 passos, a cadeira a até 4).

O mesmo erro em outro lugar: o armário aéreo da 3D usa a regra do relógio (`naParedeDa3D`, Interiores.java:2980-2993, com `livreEmCima(x, z, false)`). Ela parte da premissa de que "o armário começa a 4 px do bloco de cima" (comentário em Interiores.java:2977). A variante 5 ("despencado", lab/decoracao3_3d.py:790-793) tem 10 elementos girados, e a quina desce até 0,11 px. No mundo do dono, ela entra no fogão (0,89 px) e na pia (0,41 px).

O QUE O CÓDIGO SABE HOJE SOBRE MODELO QUE PASSA DO BLOCO:
- só o lado de cima: `passaDoBloco` e `precisaDoDeCima` (Mobilia.java:339-363);
- o duplo;
- a frente de 9 variantes (`avancaNaFrente`, Mobilia.java:854-863);
- a laje e o trilho.

O QUE ELE NÃO SABE:
- o TOMBADO que cai na célula da frente: `Arranjo.sortear`, Interiores.java:3116-3123;
- a porta ABERTA: `estadosDaParteTres`, Interiores.java:2853-2883, que muda o estado sem olhar a frente nem os lados;
- os lados e o de baixo.

O teste do modelo (BlocosDaDecoracaoTest.java:126-168) lê só o "to" em y e ignora o giro. Por isso escapou o carrinho_de_compras v5, que passa 2,45 px para cima.

### O conserto proposto

Tudo abaixo é PROPOSTA do agente.

A regra geral "nada dentro de nada", em 3 camadas:

(A) A CAIXA REAL DE CADA MODELO, gerada a partir dos modelos.
- Para cada Mobilia × estado × variante: as caixas dos elementos com o giro aplicado, conferido nos 8 cantos girados (como no Presos3ITest e na lição o-tombado-gira-na-beira-do-lado-da-queda).
- Cada caixa é cortada nas 27 células: a dele e as 26 vizinhas. Assim fica a lista do que entra em cada vizinha, relativa ao rumo norte, e se gira pelo rumo.
- O lab escreve a tabela (o gera_decoracao.py e os decoracao3_*.py, ou um lab/caixas_reais.py novo) num arquivo de dados. O BlocosDaDecoracaoTest recalcula a tabela a partir dos JSON e falha se ela estiver velha. Isso também conserta o teste de hoje, que não vê o giro.

(B) UM PASSE FINAL ÚNICO na conta, antes da saída de cada cômodo (no fim do parteDois, Interiores.java:1863-1876, antes do `Sala.saida`, Interiores.java:2958).
- Junta todas as peças: as do chão, as de parede (`deParede`), as do teto, as do ar e as emprestadas.
- Acha cada par que se penetra mais de 0,05 px. Encostar não conta: a convenção de 0,3 px fica livre.
- Resolve cada briga numa ordem fixa, sem sortear de novo (o "só tira, o sorteio não anda" do `Interiores4S.regraDoMundo`, Interiores4S.java:170-198):
  1. primeiro o estado volta (tombado vira gasto, aberto vira fechado, a variante que avança vira a fechada);
  2. se ainda brigar, sai a peça de menor prioridade. Proposta de prioridade: o duplo e o grande do chão ficam; saem antes o de parede e o miúdo.
- A mesma função vale para as outras listas de saída: a base, a indústria, o metrô e a rua (LixoNasRuas, Rua3I/4A/4D, Praca3D/4D, Obra3D).
- Um lugar só cobre todas as frentes (a parte 2, a 1D, a 2S, a 2A, a 3D, a 4A, a 4S, a 4D e o refazer), sem mexer nas mais de 20 funções de pôr.
- É conta pura, pelo prédio inteiro: não depende da ordem dos chunks.

(C) O TESTE NadaDentroDeNadaTest.
- Na amostra do InterioresTest (todos os tipos) e na da base, da indústria e da rua: zero pares com mais de 0,05 px entre peças da decoração.
- O mínimo, pela lição um-zero-na-medida-e-defeito: a amostra precisa ter peças que passam da célula, de cada família.
- A asserção "o de parede em cima do que passa do bloco" no InterioresTest.conferir, como a do Frente3ITest.java:127-129.

Tudo atrás de uma `RegraDaSobreposicao` nova (o molde da RegraDa4S), com a prova de que na regra de antes as digitais são as do main.

OPÇÃO MÍNIMA, só a família do print:
- no `Aeroporto4A.por`, recusar a peça com `m.passaDoBloco()` onde `s.naParede[i]` já está marcado;
- no `naParedeDa3D`, usar `soBaixo = true` na variante 5 do armário;
- e a asserção no conferir.
Custo: cerca de 8 a 15 M eq e 4 a 7 h. Não resolve as outras 4 famílias medidas.

MEDIDA NO MUNDO DO DONO, que é o que a regra geral resolve: 3.108 blocos da decoração e 20 pares objeto dentro de objeto.
- 8 portas abertas. A da geladeira entra na mesa de jantar (7,9 e 6,9 px), no sofá (7,5) e no colchão (3,5). As do guarda-roupa entram de 0,28 a 0,91 px.
- 6 tombados entrando na célula da frente. O guarda-roupa deitado entra na cama de casal (8,2 e 6,6 px), na caixa (7,4) e no criado-mudo (9,4).
- 3 de parede em cima do que passa do bloco: o print, mais o armário despencado sobre o fogão e sobre a pia.
- 2 cédulas no balcão (0,13 px).
- 1 quadro de investigação dentro do relógio (0,25 px).

### As digitais

Sim, mas só as da decoração dos prédios onde a amostra tem uma briga, e com a regra ligada.
- Quais mudam: as receitas dos cômodos medidas no InterioresTest, no DigitaisDa2STest, no Frente2A, 3D, 4A, 4S e 4D, e na base e na indústria se a função valer lá. Pelo mundo do dono, os tipos mais prováveis são a farmácia, as casas e os apartamentos (a cozinha e o quarto).
- Quais não mudam: o terreno, as cidades, as rodovias, os veículos, as bases e o resto.
- Quantas das 79: só o build diz (o teste imprime "mudaram ..."). Não medi.
- Com a regra atrás de uma RegraDaSobreposicao, na regra de antes as 79 ficam iguais à base, e essa é a prova.
- O mundo já gerado do dono não muda: a regra vale só para chunk novo ou mundo novo.

### Os riscos

- Tirar uma peça ou trocar o estado dela mexe nas contagens que os testes das frentes cobram (os mínimos e a complementaridade da autoauditoria). A taxa medida é baixa (20 em 3.108, 0,64%), mas algum mínimo pode cair na amostra. Conferir antes do build.
- Quem perde a briga muda o que o jogador vê. Se perde a cadeira de pressão, a farmácia fica sem a peça da 4S. Se perde o extintor, sai um extintor. Na porta aberta e no tombado, a proposta é voltar o estado, não tirar a peça, e assim o loot do móvel fica.
- A tabela da caixa real precisa acompanhar todo modelo novo. Sem o teste que recalcula a partir dos JSON, ela envelhece calada. O teste de hoje já falhou assim: lê só o "to" em y e não viu o carrinho de compras v5.
- Os elementos girados: o envelope de uma caixa inclinada é maior que ela (a lição o-envelope-do-cubo-inclinado-e-maior-que-o-cubo). A conta tem de ser feita no espaço da caixa ou pelos 8 cantos, senão aparece briga falsa.
- O de propósito tem de ficar fora da regra, como exceção declarada:
  - o pneu pintado meio enterrado (7 px no chão, lab/decoracao3_4d.py:1891-1893);
  - as fileiras que emendam (o assento de embarque passa 0,2 px de cada lado);
  - o dominó da porta-pallet ("as tombadas se apertam 1,2 px");
  - a cortina de trilho de 3 blocos;
  - o duplo.
- Objeto dentro da obra (a parede, o chão, o entulho) é outra família, da conta contra o Volume e do mundo, não da decoração contra a decoração. No mundo do dono são 56 de lado (quase todos abaixo de 1 px) e 20 no chão. A regra proposta não cobre esses.
- Os props das Ruínas (a luminária de teto caída, o entulho) não estão na conta da decoração. A porta da geladeira entrou 2,17 px numa luminária caída, e isso fica fora.
- Build longo (65 a 76 min cada). Fazer com uma vaga só.

### As decisões do dono

- D1: a regra vale só para objeto dentro de objeto (o pedido; 20 pares no mundo dele) ou também para objeto dentro da parede e do chão (56 de lado, quase todos abaixo de 1 px, e 20 no chão)?
- D2: quando dois brigam, quem fica? Proposta: primeiro volta o estado (tombado vira de pé, aberto vira fechado); se ainda brigar, fica o móvel grande do chão e sai o de parede ou o miúdo. No caso do print, sairia o extintor e a cadeira de pressão ficaria.
- D3: o que é de propósito fica fora da regra? O pneu pintado meio enterrado, as fileiras que emendam, o dominó da porta-pallet, a cortina de trilho de 3 blocos.
- D4: o guarda-roupa tombado em cima da cama (até 9,4 px) e a porta da geladeira aberta dentro da mesa (até 7,9 px) entram nesta frente? São os maiores casos medidos e são do mesmo tipo. Proposta: sim.
- D5: a regra geral (25 a 45 M eq) ou só a opção mínima da família do print (8 a 15 M eq), e em que ordem entre os ajustes de 22/11?
- D6: o armário aéreo despencado (variante 5): mudar a regra (não vai em cima do fogão e da pia) ou redesenhar a quina que desce até 0,11 px?

### Depende de


### Os arquivos

- `mods/decoracao/src/main/java/com/devilsden/decoracao/Interiores.java (o passe final antes do saida, linhas 1858-1876 e 2958; o livreEmCima 2750-2755; o naParedeDa3D 2980-2993; o estadosDaParteTres 2853-2883; o Arranjo.sortear 3116-3123)`
- `mods/decoracao/src/main/java/com/devilsden/decoracao/Aeroporto4A.java (o por, 149-183; na opção mínima, a recusa por naParede[i])`
- `mods/decoracao/src/main/java/com/devilsden/decoracao/Mobilia.java (o acesso à caixa real; passaDoBloco 351-363; avancaNaFrente 854-863)`
- `mods/decoracao/src/main/java/com/devilsden/decoracao/CaixasDaMobilia.java (proposta: a tabela gerada e a pergunta 'entra na vizinha?')`
- `mods/decoracao/src/main/java/com/devilsden/decoracao/RegraDaSobreposicao.java (proposta: a chave da regra de antes)`
- `mods/decoracao/src/main/resources/data/devilsden_decoracao/caixas_reais.json (proposta: os dados gerados pelo lab)`
- `lab/gera_decoracao.py e lab/decoracao3_*.py, ou um lab/caixas_reais.py novo (escrever a tabela com o giro)`
- `lab/decoracao3_3d.py (o armário aéreo despencado, variante 5, se o dono preferir redesenhar em vez de mudar a regra)`
- `mods/decoracao/src/test/java/com/devilsden/decoracao/InterioresTest.java (a asserção no conferir)`
- `mods/decoracao/src/test/java/com/devilsden/decoracao/BlocosDaDecoracaoTest.java (o topo com o giro e a tabela em dia, 126-168)`
- `mods/decoracao/src/test/java/com/devilsden/decoracao/NadaDentroDeNadaTest.java (proposta: zero pares e os mínimos)`
- `mods/decoracao/src/main/java/com/devilsden/decoracao/InterioresDaBase.java, InterioresDaIndustria.java, InterioresDoMetro.java, LixoNasRuas.java (a mesma função no fim de cada lista de saída)`
- `docs/aprendizados/ (uma lição nova: o que passa do bloco se confere no fim, contra tudo o que já está) e 00-indice.md; docs/arquitetura/14-a-decoracao.md`

### As notas

CENSO DOS MODELOS (dos JSON do repo; os modelos e os blockstates do jar 0.2.0 da instância são iguais em conteúdo, conferido por JSON):
- 2.818 modelos usados pelos 282 blockstates da decoração. Destes, 1.114 (39,5%) passam da própria célula mais de 0,05 px, contando o giro dos elementos.
- Por direção, no modelo virado para o norte: para cima 680, para a frente 299, para trás 129, para o oeste 119, para o leste 127, para baixo 98.
- Por bloco: 154 dos 282 (55%) têm algum modelo que passa. Para cima 90, para a frente 75, para o leste 31, para o oeste 30, para trás 28, para baixo 22.
- Por estado, nas entradas viradas para o norte (2.933 por estado): o inteiro passa para a frente em 137; o tombado em 462 (67 blocos caem na célula da frente); o aberto em 175, mais uns 30 blocos que abrem para os lados.
- O passaDoBloco cobre todo o lado de cima, menos o carrinho_de_compras v5 (2,45 px, elementos girados).

ONDE JÁ HÁ CHECAGEM:
- Mobilia.passaDoBloco e precisaDoDeCima (Mobilia.java:339-363) e BlocosDaDecoracaoTest.java:126-146.
- Sala.livreEmCima (Interiores.java:2750-2755), na parte 2.
- Aeroporto4A.por (Aeroporto4A.java:149-183): o Volume de cima e a frente do que avança.
- Interiores4S.regraDoMundo (Interiores4S.java:175-198).
- Interiores4D.porSemSala (Interiores4D.java:197-212) e Base4A.java:153: tiram as células com peça de parede, só na base e na indústria.
- Industria3I.java:785/807/836, Industria4A.java:403/697, Emergencia4S.java:621, InterioresDaBase.java:667, Praca3D.java:523.
- Mobiliar.cabe, ondePor e cabeNaLaje (Mobiliar.java:671-689 e 789-801).
- Os Presos*Test e o PenduradosPresosTest: nada flutuando, pelos cantos girados.
- O MilitaresSemSobreposicaoTest (carros), que é o precedente de um teste de sobreposição.

VARREDURA DO SAVE (r.*.mca, só leitura, 2,8 s):
- 3.108 blocos da decoração; 1.030 com modelo que passa da célula; 96 pares que se penetram:
  - 20 objeto dentro de objeto;
  - 56 dentro da parede ou de lado;
  - 20 no chão.
- Achados de passagem, fora do pedido:
  - a embalagem_de_comida v1 (a caixa de pizza aberta) entra 4,81 px no chão;
  - as prateleiras_caidas v3 entram 2,87 px no chão;
  - o guarda_chuva v5 a v7 entra de 1,2 a 1,76 px no chão;
  - um lixo_na_laje está em cima de pedregulho inteiro, e não da laje, e afunda 8 px;
  - a cadeira_de_fio passa 0,17 px na diagonal pelos pés.

ESTIMATIVA: a opção mínima custa 8 a 15 M eq e 4 a 7 h. A geral (A + B + C, com a base, a indústria e a rua) custa 25 a 45 M eq e 10 a 18 h. A régua é a da Alpha, com 1 ou 2 builds de 65 a 76 min.

Se outro ajuste de 22/11 (por exemplo o B1, os flutuantes) mexer no Interiores.java ou no Mobiliar.java, convém fazer no mesmo ramo.

ARQUIVOS DE APOIO (scratchpad, só leitura):
- C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\B4\censo_modelos.tsv
- C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\B4\censo_blocos.tsv
- C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\B4\pares_decoracao.json
- C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\B4\zoom_cadeira.png (o print clareado)
- os scripts em C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\B4\scripts\ (modelos.py, varre_mundo.py, censo.py, censo_estados.py, resume_pares.py). O lab pode usar esses scripts como molde do gerador da tabela.

## B5, o porta-malas levitando (o print 2026-11-22_17.42.09)

- **A confiança:** alta; **o custo:** 10 a 18 M eq, 2.5 a 4 h; **a frente:** carros (o modelo do hatch no gerador e o sinal da tampa da L2, o loot nos veículos)

### O que se vê

O print, clareado: um HATCH enferrujado e sem vidro. O teto fica nas colunas e os bancos aparecem pelas janelas. Atrás dele, na altura do teto (~1,4 bloco), a chapa de baixo da tampa traseira, com o rebaixo escuro da placa no meio, boia ~0,56 bloco atrás da beira do teto, sem nada que a ligue ao carro.

É o carro que o save mostra a 4 blocos de onde o log põe o jogador: o hatch da ficha (-4876, 63, 784), rumo 2,0, vidro 2 (sem), rodas 0, porta_aberta 2. O compartimento "portamalas" foi aberto pelo dono, com 0 itens; o porta-luvas também.

No save inteiro (lido só para leitura) o dono abriu por trás 5 hatches. 3 deles estão sem vidro, e os 3 ficaram com a tampa no ar: (-4904,61,782), (-4876,63,784) e (-5710,73,902).

### A causa

A tampa traseira do hatch não tem moldura. Ela se liga à dobradiça só pelo vidro, que é um plano de espessura 0.

1. O desenho. O gerador monta a tampa assim (lab/gera_carros.py:330-334): o grupo porta_malas tem a dobradiça em (0, 22, 25), no alto do teto (:331). O "tampa_vidro" é um plano de y 13 a 22, de espessura 0 (:332). A "tampa" pintada vai de y 3 a 13 (:333-334). Não há coluna nem travessa em volta do vidro.

2. As texturas. Nas faces do vidro, o hatch_detalhes_inteiro e o _trincado são opacos (130/130 e 104/104 px). O hatch_detalhes_sem, a pintura e as 3 ferrugens são transparentes (0 px). Com o vidro "sem" (vidro 2), a parte visível mais perto da dobradiça fica a 9 px (0,56 bloco) dela.

3. O giro. Com a tampa aberta (porta_aberta 2 e |rolagem| < 30), o CarroRenderer gira o porta_malas em X pela abertura 1,5 rad (CarroRenderer.java:210-213; ModeloDoCarro.java:147). A chapa fica deitada atrás do teto, de z 34 a 44 px do meio do carro, em y ~21 a 24 px. Entre a beira do teto (z 25) e ela fica um vão vazio de 9 px. Conta da rotação conferida no ModelPart.translateAndRotate do 1.20.1. O desenho plano no scratchpad reproduz o print.

4. Por que ficou comum. A L2 (20/11/2026) passou a abrir a tampa do porta-malas do hatch quando o jogador o abre: a tampa=true (CompartimentosDoVeiculo.java:124 e :349-351) leva ao AbrirVeiculo.java:69-71, que chama o CarroBlockEntity.sinalDaTampa (:283-293). Antes, só a geração abria: 4% de tampa aberta (Frota.java:503) vezes 25% sem vidro (Frota.java:499), ~1% dos hatches desde o M4a.

5. O hatch do teto cortado. O lab/veiculos/_sem_teto.py:50 tira o tampa_vidro, o teto e as colunas, mas a dobradiça continua em y 22, 7 px acima dos tocos (CINTURA+TOCO = 15). Aberta pela L2 (CompartimentosDoVeiculo.java:212), a meia tampa boia sempre, com qualquer vidro.

6. A medida dos 25 tipos com tampa que abre (o bit TAMPA e abertura diferente de 0), pelo .bbmodel e pelos PNG, nos 3 estados de vidro: só o HATCH (9 px sem vidro) e o HATCH_SEM_TETO (9 px sempre) têm vão. Os outros 23 têm a parte sólida visível encostada na dobradiça (0 px).

7. Mesmo com vidro, a ligação é o plano de espessura 0. Aberto quase na altura do olho, ele quase some de lado. É o caso da lição FORTE o-pendurado-preso-de-verdade.

8. Caso menor: no teto amassado pesado (formas 2 a 4), o tampa_vidro_p1 não existe, e mesmo com vidro sobra um vão de 4 px.

### O conserto proposto

Tudo abaixo é PROPOSTA do agente.

(A) O HATCH ganha uma moldura de verdade na tampa, na cor do carro, com 1 px ou mais em todas as medidas. São as duas colunas (x ±11 a ±13, y 13 a 22) e a travessa de cima (y 20 a 22), em z 24 a 25, no grupo porta_malas, encostadas na dobradiça e na chapa de baixo. O vidro encolhe para o vão da moldura (x -11 a 11, y 13 a 20).
- Onde: hatch() no lab/gera_carros.py:330-334. Depois, gerar de novo o hatch (o gera_carros e o lab/amassados.py: as formas da traseira e do teto, que hoje partem o tampa_vidro em _p1).
- Por que dentro de z ≤ 25 e y ≤ 22: o perfil do HATCH é manual (lab/tipos_java.py:31-32), e o CarrosTest confere a largura, o comprimento e a altura do modelo contra a ficha. Assim nem a ficha nem a Pegada mudam.
- No _sem_teto.cortar (lab/veiculos/_sem_teto.py:50), tirar também a moldura, junto com o tampa_vidro.

(B) O HATCH_SEM_TETO para de levantar a meia tampa (a dobradiça foi junto com o teto): a abertura 0 no META (lab/veiculos/_sem_teto.py:84) e no enum (TipoDeCarro.java:683-684), pelo tipos_java. A abertura só é lida no CarroRenderer.java:211, então os sem teto já abertos também ficam certos. Opcional: a tampa=false no CompartimentosDoVeiculo.java:212, para não gravar o sinal à toa.

(C) Um teste novo de modelo e textura, reusando os ajudantes do Frente3CTest (cubos, camadas, opaca): em todo tipo com o bit TAMPA e abertura diferente de 0, em cada vidro (0, 1, 2) e em cada forma da traseira e do teto que deixa abrir, a parte sólida visível do porta_malas encosta no eixo da dobradiça (0 px). Hoje ele falharia exatamente no HATCH e no HATCH_SEM_TETO.

(D) As fotos e os docs. Fotos pelo /dd loot veiculos (vitrine e provar), com o contraste puxado: o hatch sem vidro e com vidro, de tampa aberta, da altura do olho e de cima; o sem teto aberto. Nos docs: o 09-os-carros.md (a tampa do hatch; o sinal sem o sem teto), a lista-l2.md e uma linha na lição o-pendurado-preso-de-verdade (a tampa presa só pelo vidro).

Plano mais barato, de reserva: no CarroRenderer.java:211, não girar a tampa do HATCH com vidro 2 nem a do HATCH_SEM_TETO. Custa ~5 a 8 M eq, mas esconde o sinal do "já vasculhado" em ~1/4 dos hatches e não resolve o vidro que some de lado.

O save do dono não precisa mudar: o conserto é só de desenho, e os 3 hatches que já estão no ar ficam presos quando o jogo carregar o mod novo.

### As digitais

Não. Muda só o desenho: o .bbmodel e os PNG do hatch e do sem teto, dentro do mesmo perfil manual (tipos_java.py:31-32), e a abertura do HATCH_SEM_TETO, que só o CarroRenderer.java:211 lê. Nenhum sorteio, sal, lugar, Pegada ou colisão muda.

O risco existe só se a moldura passar de z 25 ou de y 23. Aí o CarrosTest cai, e um perfil recalculado mudaria a Pegada. Por isso a moldura vai dentro do perfil.

### Os riscos

- Gerar de novo os 7 PNG do hatch e os 7 do sem teto (o sem teto sai do gc.hatch()) remonta a UV e pode redistribuir a ferrugem e a pintura de todos os hatches. É só visual, mas as fotos de divulgação antigas ficam um pouco diferentes.
- O lab/amassados.py tem de deformar e partir a moldura como faz com o tampa_vidro: a traseira nas formas 1 e 5, que deixam abrir, e o teto nas formas 0, 1 e 5. Nas formas pesadas do teto, a moldura pode atravessar o teto afundado. O teste e as fotos têm de cobrir isso.
- O táxi hatch usa o mesmo modelo; o luminoso e a faixa xadrez (z 9 a 24) não podem mudar.
- Se o _sem_teto.cortar não tirar a moldura, sobram colunas em pé até y 22 no carro cortado.
- Todos os hatches mudam um pouco de cara: a tampa ganha uma borda pintada em volta do vidro traseiro.
- O plano de reserva esconde o sinal do "já vasculhado" em ~25% dos hatches.

### As decisões do dono

- Aprovar a moldura pintada em volta do vidro traseiro do hatch (proposta): muda um pouco o desenho de todos os hatches, que hoje têm o vidro traseiro sem borda
- No hatch do teto cortado, a meia tampa não levanta mais e o porta-malas abre só pela tela (proposta)? Ou o dono prefere outra cena, como a meia tampa caída no chão (peça nova, custa mais)?
- Se preferir o conserto mais barato (a tampa do hatch sem vidro não levanta no desenho), aceitar que o sinal do 'já vasculhado' some em ~1/4 dos hatches

### Depende de


### Os arquivos

- `lab/gera_carros.py`
- `lab/veiculos/_sem_teto.py`
- `mods/carros/src/main/java/com/devilsden/carros/TipoDeCarro.java`
- `mods/carros/src/main/java/com/devilsden/carros/loot/CompartimentosDoVeiculo.java`
- `mods/carros/src/main/resources/assets/devilsden_carros/models/carro/hatch.bbmodel`
- `mods/carros/src/main/resources/assets/devilsden_carros/models/carro/hatch_sem_teto.bbmodel`
- `mods/carros/src/main/resources/assets/devilsden_carros/textures/carro/hatch_*.png (7, gerados)`
- `mods/carros/src/main/resources/assets/devilsden_carros/textures/carro/hatch_sem_teto_*.png (7, gerados)`
- `mods/carros/src/test/java/com/devilsden/carros/ (teste novo da tampa presa na dobradiça)`
- `mods/carros/src/client/java/com/devilsden/carros/client/CarroRenderer.java (só no plano de reserva)`
- `docs/arquitetura/09-os-carros.md`
- `docs/design/estudos/alpha-jogavel/lista-l2.md`
- `docs/aprendizados/o-pendurado-preso-de-verdade.md`

### As notas

Quantos tipos e cenas têm o mesmo defeito:
- Tipos: 2 dos 25 com tampa que abre. O HATCH, que inclui o táxi hatch (mesmo modelo), e o HATCH_SEM_TETO. Os outros 23 medidos estão presos: SEDA, POLICIA, PICAPE, PICAPE_DUPLA, VAN, AMBULANCIA, ONIBUS, ONIBUS_ARTICULADO_TRAS, os 5 caminhões (baú, tanque, aberto, basculante, de lixo), BOMBEIRO, MOTO, VAGAO_TANQUE, os 2 contêineres, CAMINHAO_MILITAR, BLINDADO, SEDA_SEM_TETO, CARRO_FORTE e PICAPE_DE_COMANDO.
- Cenas na geração, sempre com vidro sem (25%, Frota.java:499; 50% no teto afundado, Amassado.java:415) e de rodas (|rolagem| < 30):
  1. o sorteio comum da Frota, 4% de tampa aberta (Frota.java:503), com a carga espalhada (Variacoes.java:179);
  2. o desmontado na frente da oficina, 30% (NaFrente.java:124-128);
  3. os carros dentro da oficina, 35% (NaOficina.java:51 e :77);
  4. a revista do bloqueio, o primeiro carro da fila (NaBase2C.java:286-295).
- Cenas pelo jogador: toda abertura do porta-malas de um hatch de rodas, sem outra porta aberta e sem a traseira amassada pesada.
- O sem teto, só pelo jogador (ele nasce fechado: Resgates.java:51-54 e :92-94), sempre com o defeito, nas 3 cenas dele: o resgate na rodovia (Resgates), o treino do quartel (NoQuartel.java:271) e o pátio da delegacia (NoPatioDaDelegacia.java:166).

O que mais foi conferido:
- A rodada da L2-p2 conferiu que a ficha do sem teto passa à porta aberta 2, mas a foto só mostrou o contêiner.
- O sentido do giro está certo: a tampa abre para fora (lição o-modelo-invertido-inverte-a-rotacao).
- Nas ruínas e na decoração não há tampa de veículo; o defeito é só do mod Carros.
- Nada foi editado no repositório nem na instância.

O que está no scratchpad (C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\B5\):
- clara.png e zoom_tampa.png: o print clareado;
- hatch_comparacao.png: o desenho plano com vidro e sem vidro, tampa aberta, que reproduz o print;
- censo_save.txt: o censo do save;
- tampas.json: a medida por tipo;
- os scripts analisar_tampas.py, vao_solido.py, censo_tampas.py, achar_carros.py, desenhar_hatch.py e nbt.py.

## G1, onde o jogador nasce, pela dificuldade. Junto vai a Q49 (b), que o dono já confirmou às ~18:25 (docs/design/04-ajustes-da-alpha.md:23): a tela de criar mundo mostra só o tipo Devils Den.

- **A confiança:** alta; **o custo:** 12 a 30 M eq, 4 a 9 h; **a frente:** G1, nova e pequena. Mexe na Terra (o gancho no setInitialSpawn e as tags da Q49), nas Ruínas (a escolha do alvo e o ponto seguro) e no dev (o passo do roteiro, o pedido do nascer do jogo e o /dd nascer).

### O que se vê

O jogador nasce no ermo, perto da origem, e não vê nenhum povoado. Precisa andar ou voar até achar um.

Na partida do dono de 22/11/2026 (o perfil da CurseForge, semente -977011983113982915, dificuldade Normal):
- O ponto do mundo era (-48, 78, 144), segundo o level.dat.
- Ele entrou às 17:23:04 em (-48,5; 79; 152,5) (logs/latest.log:192).
- Abriu o jogo para LAN e passou ao Criativo às 17:29:15 (:229).
- Só às 17:33 voltou ao Sobrevivência, dentro de uma vila a ~4,8 km a oeste: a vila (-4.810, 732), raio 138. A revelação da criatura aconteceu ali (-4.688, 62, 907) (:378).

Refiz para essa semente a conta das grades do mod. Ela foi conferida contra a semente 20261003 (ver as notas). Resultado:
- Havia uma vila a 441 blocos do ponto, para o LESTE: (359, 314), raio 140, a borda a ~300 blocos. Ela estava invisível na neblina da manhã.
- A metrópole mais perto fica a ~5,9 km: (-2.866, -5.124), raio 425.

### A causa

1) O ponto de nascer é o do próprio jogo. Nenhum código nosso o escolhe nem o move: nada nos mods chama setSpawn, setDefaultSpawnPos ou spawnRadius. Só a criatura (LugarDeNascer.java:191 e :259) e os GameTests leem o getSharedSpawnPos.

Como o 1.20.1 escolhe o ponto:
- O MinecraftServer.createLevels chama o setInitialSpawn só no mundo novo (MinecraftServer.java:353-356).
- O setInitialSpawn procura pelo clima o ponto que bate com o spawn_target, numa busca em volta de (0,0) que pune a distância e vai até ~2.560 blocos (Climate.java:475-525). O nosso ermo.json:356 usa o spawn_target do jogo.
- Depois anda numa espiral de 11×11 chunks até achar um chão firme (MinecraftServer.java:413-444; PlayerRespawnLogic.java:16-62).
- Quando o jogador entra, o fudgeSpawnLocation o espalha a até spawnRadius blocos (a regra, padrão 10). Em cada coluna, põe o jogador no bloco mais alto que tem a face de cima cheia (ServerPlayer.java:264-302; MinecraftServer.java:1300-1302; o log do dono mostra o desvio: o ponto em z 144, o jogador em z 152,5).

Assim o mundo nasce sempre perto da origem, e ali a grade não garante nada.

2) As grades do mod Ruínas (Povoados.java:96-101): metrópole em células de 6.144 blocos com chance de 50%; vila em células de 2.048 com 75%; ruína em células de 640 com 45%. Medi pela conta em 300 mundos sorteados, a partir do ponto de hoje:
- a vila mais perto: mediana 1,1 km, p90 1,7 km;
- a metrópole mais perto: mediana 4,0 km, p90 6,2 km, p99 10,3 km.

3) O que o mod soma ao começo:
- O mundo abre às 6h (relógio 0), com a neblina da manhã cheia: das 5h às 7h, 40 blocos de vista, dissipando até o meio-dia (docs/arquitetura/07-a-atmosfera.md:52-56).
- O kit dá 4 tochas e 2 pães na 1ª entrada (KitDaPrimeiraNoite.java:25-49, pelo JOIN em DiretorDaNoite.java:153) e não mexe no lugar.

Com o chão plano e a neblina, uma vila a 300-400 blocos não se vê. Sem rumo, o jogador anda para o lado errado, como o dono andou.

### O conserto proposto

Tudo abaixo é PROPOSTA; os nomes são sugestão.

1) O gancho. Um mixin no MinecraftServer.setInitialSpawn (private static, MinecraftServer.java:408), injetado no HEAD e cancelável.
- Só age quando DevilsDenTerra.ehMundoDevilsDen(level) é verdadeiro (DevilsDenTerra.java:63-65) e o mundo não é o de depuração. Se a escolha falhar, segue o caminho do jogo.
- Onde mora: o mixin fica na Terra, ao lado do MundoEstavelMixin (devilsden_terra.mixins.json). Ele chama um gancho `NascerDoMundo` que as Ruínas preenchem no onInitialize, porque a Terra não enxerga as Ruínas. A alternativa é uma devilsden_ruinas.mixins.json nova nas Ruínas.
- A dificuldade e o Hardcore já estão no mundo nessa hora: level.getDifficulty() e server.isHardcore() (MinecraftServer.java:514-516). Vêm da tela (CreateWorldScreen.java:263-276: Modo de jogo e Dificuldade, :597-622; o padrão é Sobrevivência + Normal, WorldCreationUiState.java:34-35; o Hardcore trava o Difícil, :122-127) ou do server.properties no servidor dedicado (server/Main.java:172-180). O loadLevel roda createLevels → forceDifficulty → prepareLevels (MinecraftServer.java:315-317).
- O mundo já inicializado nunca passa por aqui: nenhum save existente muda.

2) A tabela da dificuldade:
- Hardcore: o meio do nada.
- Difícil: uma vila.
- Normal e Fácil: uma cidade grande, a metrópole.
- Pacífico: como o Fácil (decisão do dono). No Pacífico não há criatura nenhuma (DiretorDaNoite.java:197, :218).
- Quando a megalópole existir, o Fácil passa para ela: muda uma linha.

3) Achar o alvo, pela conta pura do Povoados, sem gerar chunk:
- A metrópole mais perto de (0,0): pelas células de 6.144 em anéis (metropoleDaCelula, Povoados.java:166-168). O metropolePerto só olha 3×3 células (:171-184) e falha em ~0,3% dos mundos (1 em 300 na simulação); daí os anéis, como pede a lição a-busca-larga-ve-so-o-meio.
- A vila mais perto: pelas células de 2.048 em anéis (noDaCelula, :190-217, só o tipo VILA). É a mesma conta do /dd ir_povoado (ComandosDev.java:1012-1046).
- A planta do alvo: Rodovias.de(level) (Rodovias.java:241-257), depois plantaDaMetropole (:639) ou planta da vila (:629).
- O Hardcore: pontos sorteados pela semente num anel de 2 a 10 km da origem (proposta). Cada ponto é recusado se cair:
  - na região do vulcão (Povoados.proibido);
  - a menos de 1.000 blocos da borda de uma vila ou metrópole (nosPerto);
  - a menos de 200 de uma ruína (ruinaDaCelula);
  - a menos de 300 de uma rodovia (trechosPerto, :422) ou de um trilho (Ferrovias);
  - a menos de 200 de outro sítio (plantasPerto, :872).
  Pela simulação, ~29% dos pontos passam: 3 a 4 tentativas, em média.

4) O ponto seguro, conferido no mundo e não na conta (a lição a-conta-nao-e-o-mundo). Gera o chunk do candidato (level.getChunk, como a espiral do jogo já faz) e anda em espiral pelas colunas candidatas:
- na metrópole: a calçada das avenidas e ruas do miolo (as ruas da planta; a calçada vai de meiaPista até borda, Povoados.java:45-59) ou a calçada de fora e os cantos da rotatória;
- na vila: a praça de 19 × 19 (PlantaDaVila.java:47, PRACA = 9);
- no ermo: o próprio ponto.

A coluna serve se:
- o bloco de apoio tem a face de cima cheia (o critério do jogo, PlayerRespawnLogic.java:38) e há 3 blocos sólidos embaixo dele (tira o telhado, a ponte, a boca do metrô e o buraco);
- os pés e a cabeça estão sem colisão e sem líquido;
- canSeeSky é verdadeiro nos pés (não está dentro de prédio);
- os pés ficam a ±1 do chão da planta: chaoDaPlanta na metrópole (PlantaDaMetropole.java:413); a altura da praça na vila; no ermo, todo o quadrado 7×7 em ±2. Isso tira o telhado, o monumento, o coreto, o carro e o monte de entulho;
- não há líquido, magma, fogo nem lava no 5×5 (o ermo tem lava em 1/200 e magma radioativo em 1/700).

Se N colunas falharem, passa ao próximo candidato, depois ao 2º alvo e, por fim, ao caminho do jogo. Uma linha "[nascer]" no log registra o modo, o alvo, o ponto e as recusas.

5) Fixar o ponto. Grava setSpawn com os pés e põe a regra spawnRadius em 0 no mundo novo do Devils Den (só se ela estiver no padrão, 10).
- Sem isso, o jogo espalha o jogador por 10 blocos e, em cada coluna, o põe no bloco mais alto: o telhado, o topo do obelisco, a árvore morta (ServerPlayer.java:283-293).
- Com 0, a coluna escolhida vale no 1º nascer e em todo renascer sem cama (PlayerList.java:466-513).
- A alternativa é um mixin no fudgeSpawnLocation que espalha só por colunas seguras. É mais código.

6) Depois da criação, nada muda. O lugar é escolhido uma vez. Mudar a dificuldade não move o ponto, seja pelo menu, pelo /difficulty ou pelo server.properties, que o servidor reaplica a cada partida (DedicatedServer.java:228-229). Mover o ponto no meio do jogo geraria 441 chunks novos com o jogo parado e mandaria o renascer sem cama para longe: não recomendo.

7) As rodadas do integrador. O passo "mundo" do roteiro cria o mundo no Normal (ExecutorRoteiro.java:336-349), então passaria a nascer na metrópole.
- O passo ganha a dificuldade e o Hardcore.
- O mod dev pede o nascer do jogo para as rodadas antigas, do mesmo jeito que já pede a chave da queda (ChaveDoRoteiro.java).
- Um /dd nascer mostra o modo, o alvo, o ponto e as recusas.

8) A prova:
- o teste da conta: as sementes 20261003 e a do dono dão o alvo certo em cada modo; em 200 sais sorteados, a busca sempre acha; o ponto do Hardcore fica longe de tudo; a mesma semente dá o mesmo lugar;
- o build inteiro com os GameTests. O servidor de GameTest é Superplano (GameTestServer.java:93-96), então o gancho não roda nele;
- a rodada no jogo: 5 mundos novos (Pacífico, Fácil, Normal, Difícil, Hardcore) em 2 sementes, cada um com a linha [nascer], o "Time elapsed" e a foto do 1º olhar.

9) A Q49 (b), sem Java:
- O lab/gera_terra.py ganha uma função ao lado do tipo_de_mundo (:384-390). Ela grava data/minecraft/tags/worldgen/world_preset/normal.json e extended.json com "replace": true e só "minecraft:normal".
- A tela monta as listas de tipo de mundo por essas duas tags (WorldCreationUiState.java:238-242; com o Alt, a lista extended, CreateWorldScreen.java:758-771). As tags do jogo listam normal, flat, large_biomes, amplified e single_biome_surface, e a extended soma o debug_all_block_states.
- NÃO sobrescrever o JSON do preset flat: o servidor de GameTest o pede pelo nome.
- O botão Personalizar fica inativo (o tipo normal não tem editor, :726-728). O Baú bônus segue sem efeito (o bonus_chest.json do mod é no_op).

### As digitais

Não. As 79 digitais são impressões da conta pura da geração (as plantas, os desenhos, os veículos), conferidas pelos testes.
- O G1 só LÊ o Povoados, as plantas e os blocos já gerados, e grava o ponto e a regra spawnRadius no level.dat.
- A Q49 só troca duas tags da tela de criar mundo.
- A mesma semente gera o mesmo mundo. Muda onde o jogador aparece e quais chunks nascem primeiro: a cidade em vez do ermo da origem.

### Os riscos

1) O tempo de criar o mundo cresce. Nascer em cidade custa uma planta de metrópole (~3 a 4 s, com a tela parada em 0%) mais os 441 chunks do miolo, mais pesados que os do ermo. Minha estimativa: +8 a +25 s no Fácil e no Normal, +2 a +8 s no Difícil, nada no Hardcore. Hoje o mundo nasce em ~25 a 45 s nesta máquina. Precisa medir na rodada.

2) Os 441 chunks do ponto ficam carregados a partida inteira (o ticket START de raio 11, MinecraftServer.java:481-483). Hoje é ermo; passa a ser o miolo da cidade, com mais memória.

3) No servidor dedicado com operadores, o spawn-protection (padrão 16) impede quem não é operador de usar blocos num quadrado de 33×33 em volta do ponto: abrir os móveis com loot, por exemplo (DedicatedServer.java:366-388; ServerLevel.java:748; ServerGamePacketListenerImpl.java:1096). A fumaça do servidor usa difficulty=easy e spawn-protection=16. O guia do servidor deve recomendar spawn-protection=0.

4) "Nada com cara de padrão": se todo mundo nasce sempre na rotatória da metrópole ou na praça da vila, o começo vira padrão. O ponto sorteado no miolo resolve (decisão 2).

5) O centro pode estar estragado: as explosões das cidades, a queda de avião (1 em 20 metrópoles), as bocas do metrô. Por isso a busca em espiral e as quedas para o 2º alvo e para o caminho do jogo.

6) Com spawnRadius 0, todos nascem no mesmo bloco. Quem puser a regra de volta em 10 reabre o risco do telhado. Se o dono preferir o espalhamento, é o mixin no fudgeSpawnLocation.

7) As rodadas de medida da noite (o jogador "parado no ponto de nascer" da aa-1b) mudariam de lugar sem querer se o pedido do nascer do jogo pelo mod dev faltar. Toda rodada nova também levaria +10 a +25 s.

8) A criatura nunca nasce a menos de 24 blocos do ponto do mundo (LugarDeNascer.java:191, ParametrosDaNoite.java:153). Na cidade, esse anel fica no centro, como hoje fica no ermo.

9) O 1º olhar sai virado para o sul, porque o fudge põe a rotação em 0 (ServerPlayer.java:289). Pode dar para uma parede. Virar o jogador para o centro no 1º JOIN, junto do kit, é opcional.

10) A Q49 tira os outros tipos só da tela. O level-type do server.properties ainda pede o flat. Tirar o Superplano de vez quebraria o servidor de GameTest.

11) A megalópole (a rota nova, em espera) ainda não existe. O Fácil fica na metrópole até ela chegar.

### As decisões do dono

- O Pacífico (sem criatura nenhuma) nasce como o Fácil, na cidade grande? Proposta: sim.
- Dentro da cidade grande e da vila: (a) o centro exato, a rotatória com o monumento ou a praça da vila; ou (b) um ponto sorteado da calçada no miolo, a até ~1/3 do raio, para cada mundo começar diferente (a regra 'nada com cara de padrão')? Proposta: (b).
- O Hardcore 'aleatório': o mesmo lugar para a mesma semente (como o jogo faz hoje; dá para repetir um mundo) ou um lugar novo a cada mundo? E as distâncias propostas: de 2 a 10 km da origem, a 1 km ou mais de vila e metrópole, 200 blocos de ruína e de qualquer obra, 300 de rodovia e de trilho. Proposta: pela semente, com esses números.
- Mudar a dificuldade depois não muda o lugar de nascer: o ponto é escolhido uma vez, na criação. Confirma? Proposta: sim.
- A Q49 (b) tira os outros tipos só da tela; o servidor dedicado ainda pode pedir outro tipo pelo level-type do server.properties. Fica assim? Proposta: sim, porque apagar o Superplano quebraria o servidor de GameTest.

### Depende de

- Nenhum item precisa vir antes: o G1 só lê o código das cidades.
- Se o ajuste dos assentamentos 30% maiores (pedido em 22/11) entrar na mesma onda, a rodada de prova do G1 roda depois dele, porque o tempo de criar o mundo e as fotos mudam com o tamanho da cidade.
- A megalópole (a rota nova, em espera) só muda a linha do Fácil quando existir.

### Os arquivos

- `mods/terra/src/main/java/com/devilsden/terra/mixin/NascerPelaDificuldadeMixin.java (novo)`
- `mods/terra/src/main/java/com/devilsden/terra/NascerDoMundo.java (novo: o gancho que as Ruínas preenchem)`
- `mods/terra/src/main/resources/devilsden_terra.mixins.json`
- `mods/ruinas/src/main/java/com/devilsden/ruinas/nascer/OndeONascer.java (novo: a tabela, os anéis de células, o Hardcore)`
- `mods/ruinas/src/main/java/com/devilsden/ruinas/nascer/LugarSeguro.java (novo: a coluna segura no mundo)`
- `mods/ruinas/src/main/java/com/devilsden/ruinas/DevilsDenRuinas.java`
- `mods/ruinas/src/test/java/com/devilsden/ruinas/nascer/OndeONascerTest.java (novo; pode usar o salDoJogo do QuedasDoMundoTest)`
- `mods/dev/src/main/java/com/devilsden/dev/roteiro/Roteiro.java`
- `mods/dev/src/client/java/com/devilsden/dev/client/ExecutorRoteiro.java`
- `mods/dev/src/main/java/com/devilsden/dev/ChaveDoRoteiro.java (ou uma ChaveDoNascer nova)`
- `mods/dev/src/main/java/com/devilsden/dev/ComandosDev.java (o /dd nascer)`
- `mods/dev/roteiros/g1-nascer.txt (novo)`
- `lab/gera_terra.py`
- `mods/terra/src/main/resources/data/minecraft/tags/worldgen/world_preset/normal.json (novo, gerado)`
- `mods/terra/src/main/resources/data/minecraft/tags/worldgen/world_preset/extended.json (novo, gerado)`
- `docs/arquitetura/06-o-chao-do-mundo.md`
- `docs/arquitetura/08-cidades-e-estradas.md`
- `docs/arquitetura/05-ferramentas-de-teste.md`
- `docs/design/estudos/alpha-jogavel/guia-para-jogar.md`
- `docs/design/04-ajustes-da-alpha.md`

### As notas

A CONTA DA SEMENTE, feita sem abrir o jogo.
- Portei para Python o sal do mundo (o Xoroshiro, o MD5 do fromHashOf, o ImprovedNoise, o PerlinNoise e o NormalNoise do 1.20.1, copiados do código do jogo pelo lab/fonte_mc.py) e as grades (Povoados, SalDosPovoados, Vulcoes).
- A prova: a semente 20261003 sai com o vulcão em (-967, 934), a metrópole das rodadas em (-2720, -4573) com raio 485 e a vila (-5235, -6559) com raio 144. As três batem com o jogo e com os docs.
- Os arquivos:
  - C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\G1\scripts\povoados_da_semente.py (uso: semente x z);
  - C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\G1\scripts\simula_distancias.py (a simulação de 300 mundos);
  - C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\G1\dados\level.dat (a cópia do save do dono: Difficulty 2, hardcore 0, spawnRadius 10, Spawn (-48, 78, 144)).

OS ALVOS QUE O G1 ESCOLHERIA, pela origem:
- Semente do dono: no Fácil e no Normal, a metrópole (-2.866, -5.124), raio 425, a 5,9 km; no Difícil, a vila (359, 314), raio 140, a 477 blocos.
- Semente 20261003: a metrópole (-2720, -4573) e a vila (-615, -887), raio 106.

A SIMULAÇÃO, 300 mundos:
- Em 1 de 300 mundos não há metrópole nas 3×3 células: a busca precisa do 2º anel.
- O "meio do nada" (sem contar os trilhos e os sítios) é 48% do mapa a 500 blocos ou mais das cidades e 29% a 1.000 ou mais.

OS TEMPOS MEDIDOS:
- O "Time elapsed" no ermo foi de 9,0 a 20,4 s, mediana 10,0 s, em 20 rodadas (levantamento-cliente-e-pacote.md:381-383).
- Na partida do dono, foi de 11,4 s, e o servidor levou 17 s entre o "Starting integrated" e o "Preparing start region" (latest.log:163-189).
- Nas rodadas da Alpha (C:\Users\pedro\.devilsden-build\arquivo-alpha\aa-build-logs\), esse trecho levou 13 a 31 s.
- A 1ª visita ao centro pelo /dd metropole ir parou o servidor por 11,4 s e 15,3 s (saida_alpha-aa-dia.log:202; saida_alpha-aa-raros.log:187). Essa visita monta as 4 plantas das metrópoles a até 9 km, o que dá ~3 a 4 s por planta.
- O censo de 1.024 chunks do miolo levou 20 s e 29 s (saida_alpha-aa-censo2.log:190; saida_alpha-aa-dia.log:210).
- O tempo de gerar os 441 chunks de cidade no nascer nunca foi medido. A rodada do G1 mede.

A PARTIDA DO DONO, PELO LOG: o "dois dias seguidos" foram ~6 min a pé (17:23 a 17:29) e ~4 min de voo no Criativo até a vila (-4.810, 732).

O CUSTO:
- G1: ~11 a 27 M eq. São ~400 a 700 linhas com os testes, 1 build inteiro de 60 a 85 min de máquina, a rodada de 10 mundos e a revisão.
- Q49: ~1 a 3 M eq, no mesmo build.
- Total: 12 a 30 M eq e 4 a 9 h (uma 2ª rodada, se a 1ª achar defeito, leva ao teto).

O QUE NÃO FOI FEITO: não rodei o jogo nem o Gradle. A API citada foi conferida no código do 1.20.1 pelo lab/fonte_mc.py.

## G2 — os assentamentos 30% maiores (as vilas, as cidades grandes e as ruínas): o que o dono viu, de onde vem o vazio, o que os 30% mudam e quanto custam

- **A confiança:** alta; **o custo:** 25 a 55 M eq, 6 a 12 h; **a frente:** G2, o mapa dos povoados. No mod Ruínas: o Povoados, o SalDosPovoados e as plantas da vila, da metrópole e da ruína, e quem lê o raio (o metrô, o aeroporto, o comércio, os bloqueios, a sinalização). No Carros, o NaColeta. No dev, as buscas e o medidor da variedade.

### O que se vê

A sessão do dono (lida só por leitura no save e nos logs): 37 min de jogo (play_time 44.190 ticks em saves/New World/stats), no mundo de semente −977011983113982915. Ele voou 7,5 km no criativo (fly_one_cm 748.928; o criativo foi ligado às 17:29:15, latest.log:230) e andou 2,3 km a pé (walk 105.873 + sprint 121.294 cm).

Pelas regiões do save (a varredura de 52.362 chunks, scratchpad G2\chunks.csv e G2\mapa-do-save.png):
- 37.212 chunks completos (~9,5 km²);
- só 392 deles (1,05%) têm a calçada das ruas de vila ou metrópole, e 790 (2,1%) têm asfalto.

Ele achou 2 vilas:
- a de ~(−4.809, 733), raio ~150, onde dormiu (o spawn da cama em (−4.887, 715), no playerdata);
- a de ~(−6.712, 1.102), raio ~105, perto de onde saiu (−6.694, 101, 1.007).

Não achou nenhuma metrópole. Em 9,5 km², o esperado era ~0,11.

O spawn do mundo (−48, 78, 144, no level.dat) ficava a 309 blocos da borda de uma vila a LESTE (a primeira calçada em (248, 232)). Ele nunca foi lá: foi para oeste e atravessou 4,75 km (x de −4.544 a 207; 22.616 chunks, ~5,8 km²) sem uma rodovia nem uma rua. Não havia vulcão no caminho: nenhum chunk de terras_vulcanicas no save inteiro.

As palavras dele:
- "fiquei andando dois dias seguidos até conseguir encontrar uma cidade" (docs/design/04-ajustes-da-alpha.md:52-53);
- "o mapa está meio vazio" (:62).

Os 5 prints são os defeitos 1 a 5 e não mostram o vazio.

### A causa

A sensação vem muito mais da DISTÂNCIA entre os povoados (a frequência) do que do TAMANHO deles. Confiança alta: o porte em Python do Povoados.java e do Vulcoes.java (scratchpad G2\simula_povoados.py) bate exato com o PovoadosTest: 665 vilas, 58 metrópoles, a vizinha média a 1.660 e a menor a 635, 723 ruínas (doc 08:1858-1861).

**Os números de hoje** são proposta do agente de 04/10/2026, nunca revistos pelo dono no mapa (Povoados.java:26-27; doc 08:65):

| povoado | célula | chance | raio | onde no código |
|---|---|---|---|---|
| metrópole | 6.144 | 50% | 380-520 | Povoados.java:96-97, 167 |
| vila | 2.048 | 75% | 90-150 | Povoados.java:98-99, 216 |
| ruína | 640 | 45% | 14-34 | Povoados.java:100-101, 221 |

- A vila some da célula a menos de raio + 1.229 de uma metrópole (:212).
- A ruína fica a 60 blocos de folga de vila e metrópole (:226).

**O que isso dá** (simulação minha, 3 mundos de 40 × 40 km com os vulcões):
- por 100 km², 1,21 metrópole, 15,1 vilas e 100 ruínas (o jogo mediu 1,2, 16 e 98: doc 08:1872);
- só 1,67% do mapa fica dentro de um povoado (metrópole 0,74%, vila 0,74%, ruína 0,19%);
- de um ponto qualquer até a BORDA da vila ou metrópole mais perto: 922 blocos em média (mediana 887, p95 1.821, o maior ~3.060);
- até a metrópole mais perto, 3,6 km;
- a vila vizinha fica a 1.638 blocos centro a centro (1.382 borda a borda); a metrópole vizinha, a 5,5 km (4,6 km borda a borda).
- Andando em linha reta, a cidade só aparece (a 256 blocos da borda dela) depois de 5,2 km em média (mediana 4,2 km, ~16 min a pé, ~0,8 dia do jogo). Os 4,75 km do dono são o caso típico, não azar.
- Os "382 blocos até algo" do doc 08:1873 parecem pouco porque contam as ruínas e as rodovias como "algo" (MapaPovoados.java:123-157; PovoadosTest.java:180-205).

**O que os 30% fazem** (os mesmos centros):

| cenário | área ocupada | até a cidade mais perto | caminhada mediana |
|---|---|---|---|
| hoje | 1,67% | 922 | 4,2 km |
| +30% no raio | 2,73% (+63%) | 879 (−4,6%) | 3,6 km (−15%) |
| +30% na área | 2,12% | 902 (−2,1%) | 3,9 km (−6%) |
| vilas em 100% das células (era 75%) | 1,91% | 767 (−17%) | 3,0 km (−29%) |
| +30% no raio e vilas em 100% | 3,16% | 728 (−21%) | 2,6 km (−38%) |

**As hipóteses, em ordem:**
1. A distância entre os povoados (os números acima).
2. O nascimento: o spawn a 309 blocos de uma vila que ele não viu, e o rumo contrário. É o item do nascimento pela dificuldade.
3. A vista longa mostra o ermo inteiro. A 1ª abertura aplicou o degrau Mínimo, com 6 chunks (latest.log:159); o options.txt das 17:58 diz renderDistance 32. O log não diz quando ele mudou.
4. Dentro da vila, a densidade: a borda tem casas, muros e lotes vazios (doc 08:214-215). O tamanho não muda a densidade.

### O conserto proposto

⚑ PROPOSTA do agente: nada de código antes do sim do dono.

**1. A escala num construtor novo do Povoados.**
- O new Povoados(sal, proibido) de hoje (Povoados.java:127) fica sendo o mundo de antes: o dos testes e o do HashDeAntes.
- O jogo passa a usar o novo, no SalDosPovoados.java:23-28.
- O raio é sorteado como hoje e multiplicado DEPOIS de achar o centro (Povoados.java:155-163). Ficam os mesmos centros, as mesmas rodovias de centro a centro (:339-341) e os mesmos vulcões; só os discos crescem.
- Mexer nas faixas direto no sortear muda a margem (:156-157) e anda TODO povoado de lugar.

**2. Os números:**

| leitura | vila | metrópole | ruína |
|---|---|---|---|
| no raio (×1,3) | 117-195 | 494-676 | 18-44 |
| na área (raio ×1,14) | 103-171 | 433-593 | 16-39 |

- No raio, a área e os prédios crescem ~69%: a vila de raio 130 tinha 102 prédios (doc 08:1883); a metrópole de 485, 979 (doc 08:1976). Uma de 630 teria ~1.650.
- Só o raio cresce. As ruas ficam como estão (5 + 2 + 2, e a avenida de 15: Povoados.java:45-59), e também os quarteirões (32-40 na vila, PlantaDaVila.java:132; 46-57 na metrópole, PlantaDaMetropole.java:184), os lotes e os prédios. A grade enche o disco maior (PlantaDaVila.java:133; PlantaDaMetropole.java:185).
- Escalar tudo por 1,3 daria o mesmo número de prédios, mais espaçados: mais vazio.

**3. As proporções aprovadas** (metrô ~38%, aeroporto ~20% em 2 tamanhos; a memória metro-e-aeroportos-aprovados) passam a valer pelo raio de antes (raio ÷ escala):
- o metrô a partir de 465 (PlantaDoMetro.java:48, 493) e as chances de 2 e 3 linhas (:510-511);
- o aeroporto a partir de 492 e o internacional a partir de 506 (Aeroportos.java:50-52, 340, 345);
- as buscas do dev (IrNoMetro.java:105, 345; IrNaQuedaDaMetropole.java:330; IrNaCidade.java:111).
- Equivale a 605, 640 e 658 no raio, ou 530, 561 e 577 na área.
- Sem isso, no raio, 100% das metrópoles teriam metrô e aeroporto, ~94% deles internacionais.

**4. O que cresce pela área** (o padrão que proponho; o dono decide):
- os quarteirões inteiros, 6 + raio/60 (PlantaDaMetropole.java:699);
- os estabelecimentos da vila, 1 + raio/45 (PlantaDaVila.java:354, 481);
- as explosões, 2 + raio/40 e 8 + raio/25 (PlantaDaVila.java:236; PlantaDaMetropole.java:312);
- os bloqueios, 1 + raio/150 (Bloqueios.java:172);
- os caminhões de lixo, pela referência 460 (NaColeta.java:45);
- a sinalização (Sinalizacao.java:1207);
- e os limiares da vila: o shopping a partir de 120 e o hospital a partir de 100 (PlantaDaVila.java:373, 484); o banco a partir de 115 e 135 e a 2ª oficina a partir de 120 (ComercioDaCidade.java:35-40, 129-134).
- A RUÍNA precisa do número de prédios pela área. Hoje são 1 a 3 (PlantaDaRuina.java:80); no raio maior, os mesmos 1 a 3 só ficam mais espalhados (:87).

**5. A regra das vilas perto da metrópole** (Povoados.java:212):
- pelo raio novo, somem ~1,3 a 1,8% das vilas;
- pelo raio de antes, ficam todas, e a menor folga entre vila e metrópole cai de 374 para 182 blocos (5 mundos de 64 km; nenhuma sobreposta).

**6. As provas:**
- uma classe nova no mundo escalado: as contagens, as folgas, nenhuma sobreposição, toda vila com estrada, o metrô em ~38%, o aeroporto em ~20% e a digital nova;
- o construtor de hoje continua igual ao de antes;
- o medidor (VariedadeTest.java:80-82) e as proporções dos sítios medidos de novo no mundo escalado;
- os docs 08, 10, 11, 12, 15 a 20 e 05, e a memória.

**7. O save:** um mundo novo para o dono, ou a chave do mundo no molde da ChaveDaQuedaNaMetropole (+5 a 10 M eq).

**8. O vazio de verdade** (decisão do dono): a frequência (as vilas em 100% das células, Povoados.java:99, ou uma célula menor) e o nascimento pela dificuldade. O G2 sozinho não tira os ~4 km de caminhada.

### As digitais

Depende do jeito.

**Pela proposta** (a escala num construtor novo; o de hoje fica intocado para os testes e para o HashDeAntes): NENHUMA das 79 muda, por construção. Nasce uma digital nova, a do mundo escalado.

**Mexendo nas faixas do Povoados direto**, 23 das 79 linhas mudam: as que leem o mapa.
- AvioesDeAntesTest (2, a parte do mundo 11);
- BloqueiosMilitaresTest (1);
- DigitaisMilitaresTest (2);
- DigitalDosMilitaresTest (1);
- FrotaSemAQuedaTest (3: a metrópole de raio 509 em (2252, 4192) anda);
- HidrantesTest (2);
- LixoNasRuasTest (1);
- PlantaDaMineradoraTest (1);
- QuedaNaMetropoleTest (1);
- QuedasTest (1);
- RodoviasDeAntesTest (3);
- VariacoesTest (5).

As outras 56 não mudam: são os desenhos sintéticos, que sorteiam prédios soltos sem o mapa (InterioresTest.predio; DigitaisDa2STest.java:83-92).
- DigitaisDa2STest (4);
- DigitalDosInterioresDaBaseTest (1);
- Frente2ATest (5);
- Frente3DTest (21);
- Frente4ATest (10);
- Frente4DTest (2);
- Frente4STest (12);
- Varandas3DTest (1).

Nesse caminho, o HashDeAntes (que escolhe as 3 metrópoles pelos raios 492 e 465: HashDeAntes.java:21-24) e boa parte das 231 constantes das 28 classes pediriam a regra de antes (uma RegraDaG2).

Os 184 GameTests rodam num mundo plano novo (mods/dev/build.gradle:124-141) e não dependem do mapa.

### Os riscos

1. **As proporções aprovadas.** Elas quebram se os limiares ficarem absolutos: no raio, o metrô e o aeroporto iriam para 100% das metrópoles.

2. **O medidor da variedade.** A caminhada de 10 km do VariedadeTest passa mais tempo dentro de cidade. As catracas por 10 km podem estourar no mundo escalado; o caminhão de lixo já passou do teto de 0,8 uma vez (NaColeta.java:39-41).

3. **Os sítios da franja acham menos lugar.** O aeroporto, a indústria (~1/3), a base (14,2%), o presídio, o aterro (~31%) e a mina (~31%) disputam espaço com as vilas maiores. O aeroporto pede a cerca a raio + 148 de cada vila (Aeroportos.java:57-58). A "metrópole sem aeroporto", nunca vista nos mundos medidos (doc 12), pode aparecer.

4. **A vila no morro.** A vila não aplaina o chão: só a metrópole tem a Terraplenagem (doc 08:437-441). A vila maior chega mais vezes ao morro e repete o defeito 2, as casas na encosta.

5. **A 1ª visita a uma metrópole.**
   - Ela parava o servidor 5,4 s (doc 08:1943, em 06/10/2026, raio 485, antes do M4).
   - A planta cresce com a área: estimo +50 a 70% no raio e +25 a 30% na área. Nunca foi medido de novo.
   - A conta fria da queda já roda em 250 a 312,5 ms contra a trava de 300 (doc 05:868-871). Ela cresce junto se o teste passar para o mundo escalado.

6. **A memória.** As plantas são guardadas sem teto e crescem com a área. O teto dos desenhos (4.000, Rodovias.java:126) fica acima dos ~1.650 prédios da metrópole maior.

7. **O save do dono.** O mundo de 22/11 ganharia emendas na borda dos chunks já gerados (a lição foto-de-mudanca-so-em-mundo-novo).

8. **A ruína.** Com o raio maior, ela fica MAIS vazia se o número de prédios não subir.

9. **O caminho errado.** Mudar as faixas no sortear move todo povoado de lugar (Povoados.java:156-159): é outro mundo para a mesma semente.

10. **A rota nova guardada.** O tamanho da megalópole muda (ver as notas).

### As decisões do dono

- 1. A leitura dos 30%: no RAIO (vila 117-195, metrópole 494-676, ruína 18-44; +69% de área e de prédios) ou na ÁREA (raio ×1,14: vila 103-171, metrópole 433-593, ruína 16-39). O precedente é a P6 da rota nova, em que o senhor respondeu 'Área' ao '5 vezes'.
- 2. Só o tamanho, ou também a frequência? Contra o vazio, o tamanho tira ~5% da distância até a cidade mais perto. As vilas em 100% das células (era 75%) tiram ~17%, e os dois juntos ~21%, levando a caminhada mediana de 4,2 para 2,6 km. O pedido de 04/10/2026 foi 'cidades menores a cada poucos quilômetros ... áreas desérticas entre elas' e 'sem ... deixar espaços vazios' (01-capitulo-1-ambientacao.md:213-218).
- 3. Manter as proporções aprovadas (o metrô em ~38%, o aeroporto em ~20%, em 2 tamanhos), escalando os limiares? Padrão proposto: sim.
- 4. O que cresce junto com a cidade (os estabelecimentos da vila, os quarteirões inteiros da metrópole, as explosões, os bloqueios): pela área, com a mesma densidade (o padrão proposto), ou pelo raio, como hoje (menos por área)? E as vilas maiores ganham shopping, hospital e banco mais vezes (os limiares fixos) ou ficam as mesmas de hoje?
- 5. Quem entra: a metrópole, a vila e a ruína (a ruína pelo número de prédios, não só pelo raio)? Os sítios de fora (o aeroporto, a base, o presídio, a indústria, o aterro, a mina) e o estabelecimento solto não são povoados: ficam como estão? (CONFIRMAR)
- 6. O mundo de 22/11: um mundo novo (sem custo) ou a chave do mundo, para o save velho continuar com as cidades de antes (+5 a 10 M eq)?
- 7. A rota nova guardada: a megalópole de '5 vezes a área da maior cidade grande' passa a contar a metrópole nova (1.512 a 1.810 no raio; 1.326 a 1.587 na área) ou fica em 1.170 a 1.400? No 2º caso, no raio, ela seria só 3,0 a 4,3 vezes a maior.
- 8. A ordem com o defeito 2 (a vila na montanha) e com o nascimento pela dificuldade.

### Depende de

- As respostas do dono às decisões 1 a 5: a leitura dos 30% e a frequência dimensionam todo o resto.
- O defeito 2, a vila na montanha: as vilas maiores chegam mais vezes ao morro, e o arquivo é o mesmo (PlantaDaVila).
- O item do nascimento pela dificuldade: ele escolhe a cidade grande ou a vila pelo mapa dos povoados; fazer depois do G2 ou junto.

### Os arquivos

- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\povoado\Povoados.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\povoado\SalDosPovoados.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\cidade\PlantaDaVila.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\cidade\PlantaDaMetropole.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\cidade\PlantaDaRuina.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\cidade\PlantaDoMetro.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\povoado\Aeroportos.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\cidade\ComercioDaCidade.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\estrada\Bloqueios.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\estrada\Sinalizacao.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\estrada\Rodovias.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\cidade\Construcao.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\estrada\ChaveDaQuedaNaMetropole.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\NaColeta.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\dev\src\main\java\com\devilsden\dev\IrNoMetro.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\dev\src\main\java\com\devilsden\dev\IrNaQuedaDaMetropole.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\dev\src\main\java\com\devilsden\dev\IrNaCidade.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\dev\src\test\java\com\devilsden\dev\VariedadeTest.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\test\java\com\devilsden\ruinas\cidade\HashDeAntes.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\test\java\com\devilsden\ruinas\povoado\PovoadosTest.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\arquitetura\08-cidades-e-estradas.md`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\arquitetura\11-o-metro.md`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\arquitetura\12-os-aeroportos.md`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\design\04-ajustes-da-alpha.md`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\design\01-capitulo-1-ambientacao.md`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\design\estudos\rota-nova\plano.md`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\design\estudos\rota-nova\levantamento-povoados-e-escala.md`
- `C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\G2\mapa-do-save.png`
- `C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\G2\chunks.csv`
- `C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\G2\simula_povoados.py`
- `C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\G2\simulacao.txt`
- `C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\G2\frequencia.txt`

### As notas

**O custo (estimativa, a régua da Alpha):**
- o núcleo: 20 a 40 M eq. É o Povoados com a escala, os limiares pelo raio de antes, as provas no mundo escalado, os docs e a memória, 2 builds de ~75 min, o GameTest e a revisão;
- a rodada no jogo: 5 a 10 M eq. Um mundo novo, o /dd povoados, uma vila e uma metrópole, e o tempo da 1ª visita medido de novo;
- a chave do mundo, se o dono quiser: +5 a 10 M eq;
- a alavanca da frequência, se ele quiser: +10 a 20 M eq. Ela muda as ligações das rodovias, porque cada nó liga às 2 vizinhas mais perto (Povoados.java:251-256).
- No total, 25 a 55 M eq e de 6 a 12 h, com os builds.

**O tempo de geração** (não existe medida do chunk de cidade no jogo):
- os chunks por cidade crescem ×1,69 no raio e ×1,3 na área: a metrópole média passa de ~2.500 para ~4.200 chunks, e a vila de ~180 para ~300;
- no mapa, os chunks de cidade vão de ~1,7% para ~2,7% (raio) ou ~2,1% (área). Na sessão do dono, só 1,05% dos chunks tinham rua;
- os laços que percorrem a cidade inteira em cada chunk crescem junto, mas são pequenos: as ruas no trechosPerto (Rodovias.java:434-446), e os prédios e os desabamentos na Construcao (Construcao.java:125-129, 156-162);
- a parada da 1ª visita está nos riscos.

**As 79 digitais:** a base é o digitais-e6c8c78b.txt do último trem; uma cópia está no scratchpad, em G2.

**A rota nova guardada:**
- a megalópole: a P6 a mediu contra a maior metrópole (520). Com 676 no raio, ela vai a 1.512-1.810. Isso fica perto do teto de ~1.900 das buscas de alcance 1 e cabe entre os vulcões em menos células: era 100% até 1.600 e 79% a 1.900 (levantamento-povoados-e-escala.md §3.3 e §5.1);
- a supressão das metrópoles perto da megalópole passa de R + 520 + 1.500 para R + 676 + 1.500;
- a P5 (as avenidas de ~25 e as ruas de ~15) tira lotes da cidade grande, e o G2 compensa em parte;
- a P9 (a vila grande, "se passar de 150") parte de 195 ou de 171;
- as contas do M8 partiram da metrópole de 979 prédios.
- ⚑ PROPOSTA: em vez de uma chave por mudança, uma versão da geração gravada em cada mundo: v1 hoje, v2 o G2, v3 a rota nova.

**Os prédios:** a decisão 4 é a que muda o número; a ruína é o caso da decisão 5. Os números de cada um estão no conserto proposto, itens 2 e 4.

**Os números de apoio** (simulação, scratchpad G2):
- o andar em linha reta até ver uma cidade, na mediana: ~16 min a pé hoje, 13,7 no raio e 11,5 com as vilas em 100%;
- a metrópole vizinha fica a 5,46 km centro a centro; borda a borda, 4,56 km hoje, 4,29 no raio e 4,44 na área;
- entre vilas, a folga mínima vai de 343 para 261 blocos (folgas.py);
- as ruínas caem ~1,7%.

**Os arquivos no scratchpad:** C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\G2\
- varre_regioes.py e chunks.csv: a varredura do save;
- mapa_save.py e mapa-do-save.png: o mapa da sessão;
- nbt_le.py: o leitor do level.dat e do playerdata;
- simula_povoados.py e valida_porte.py: o porte e a prova dele;
- simulacao.txt e frequencia.txt: os números;
- folgas.py: as folgas entre os povoados.

**O que fiz e o que não fiz:** nada foi editado no repositório nem na instância. Não rodei o Gradle, o jogo nem os scripts do integrador. As citações arquivo:linha no texto são relativas a C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den.

## G3, o susto que mata no escuro (o pedido do dono de 22/11/2026, docs/design/04-ajustes-da-alpha.md:66-70)

- **A confiança:** alta; **o custo:** 15 a 40 M eq, 5 a 10 h; **a frente:** As criaturas, a família V. Mexe em cinco partes:
- a caça da V4: a meta nova e a percepção;
- o diretor da V5: a permissão, o Medo antes do susto e a graça;
- o som da V6: o evento novo e o impacto por código;
- as ações da V3: o gatilho do evento 108;
- o cliente: o pacote e a cena.

Proposta: uma frente nova, "V7, o susto", com a faixa de sais 0xA1FA_07NN. O id "G3" deste item já é o da frente do menu "Qualidade gráfica" (a Q52 e a faixa 0xA1FA_33NN, LEIA.md).

### O que se vê

Hoje não existe susto nenhum. No escuro, a caçadora da N2 em diante (que nasce sabendo onde o jogador está: a Q51 foi respondida (a) em 22/11, perguntas-ao-dono.md:9 e :22) chega, faz o aviso (12 a 20 tiques, parada, o giro e o alarme; MetaDaInvestida.java:56-57, :377-385), o bote (7,0 a 7,5 blocos/s) e os golpes de 3 a 6 (MetaDaInvestida.java:419-430; CriaturaDoVirus.java:635-660). A armadura conta e gasta 3 vezes mais. Ela bate até ele morrer, com a mensagem "%1$s foi alcançado. Ela não morre: o fogo e a luz a afastam." (lang/pt_br.json:3-5), ou até ele fugir ou atordoá-la. Na tela, só há dois efeitos: o pulso de Escuridão no auge, com a intensidade ≥ 85 e ela a ≤ 12 blocos (MenteDaNoite.java:1039-1055; DiretorDaNoite.java:630-631), e o vento que cai pelo Medo (DiretorDaNoite.java:625-626). O escuro só muda a visão dela: 8 blocos, ou 4 agachado (Percepcao.java:65-79).

Na partida do dono (o latest.log do perfil da CurseForge), ele não viu uma caçada de verdade:
- na N1, o ensino fez contato a 15,3 blocos e acabou pela vista quebrada, sem golpe (linhas 459-467);
- na N2, só os vultos; um passou a 8,8 blocos, perto de uma tocha (luz 9), e se enterrou porque não saiu da vista a tempo (linha 547);
- a caçadora da N2 estava marcada para o relógio 19.400 (linha 485), mas a noite foi pulada pelo /time set às 18.648 (linhas 625-626).

### A causa

Não é defeito: o susto nunca foi feito, por uma escolha do plano.
- O plano pôs "Nenhum susto de tela: o susto vem do mundo" entre os padrões que seguem sem pergunta (plano.md:1292, seção 5.4; era a antiga Q21 do rascunho, plano-rascunho.md:1634). O dono nunca respondeu a isso.
- A pesquisa dizia que o susto de tela era escolha do dono (pesquisa-terror.md:376 e :510).
- O pedido da V5 lista "nenhum susto de tela" entre "as regras do dono" (pedidos/V5.md:27). Isso diverge: a regra era padrão do agente. Pela trava de coerência, a D5 pede ao dono que confirme a troca do padrão.

No código:
- a meta da investida só conhece o aviso, o bote e o golpe (MetaDaInvestida.java:275-297);
- não há nenhuma condição de "sem luz" que mude o ataque; a luz só muda o alcance da visão (Percepcao.java:65-79) e o facho (:199-212);
- não há tipo de dano para o susto (só o devilsden_criaturas:criatura, DanoDaCriatura.java:15; damage_type/criatura.json);
- não há evento de susto (os eventos 100 a 107, EventosDaCriatura.java:13-32);
- não há rede no cliente das criaturas (DevilsDenCriaturasClient.java:16-22).

### O conserto proposto

PROPOSTA DO AGENTE. Nada disto existe no código; as palavras do dono estão em 04-ajustes-da-alpha.md:66-70. Os arquivos sem caminho são de mods/criaturas/src; os marcados (jogo) foram lidos pelo lab/fonte_mc.py, no 1.20.1.

A REGRA EM UMA LINHA. Na caçada, se o jogador está sem iluminação nenhuma (D1) e a criatura que o caça chega perto (D2), ela não faz o aviso, o bote nem o golpe: faz o susto, e ele morre (D6). Nunca na N1, a noite que ensina (D3).

1. O "ESCURO SEM ILUMINAÇÃO", MEDIDO COMO O JOGO MEDE
- A conta: a luz de bloco nos olhos ≤ 3 (o mesmo level.getBrightness(LightLayer.BLOCK) que o RegistroDaNoite.java:80 já põe no log) e nada que acende nas duas mãos.
- A luz na mão: o Percepcao.luzNaMao (Percepcao.java:92-108), com o mínimo 8 do facho (:52).
- O céu da noite não conta. À meia-noite a céu aberto, o jogo dá 4: o escurecer é 11 (Level.java:582-587, jogo; LevelReader.java:166-174, jogo).
- A lua também não conta. A fase dela não entra na luz: só pesa no slime, no gato e na dificuldade regional (Slime.java:280, Cat.java:350, LevelTimeAccess.java:8, jogo).
- Assim, "ficar no escuro" e "andar de noite sem tocha" contam. A tocha a ~11 blocos ou menos protege.
- Uma função nova: Percepcao.semLuz(jogador).
- Hoje há duas regras de "luz na mão": a da percepção (≥ 8, Percepcao.java:52) e a da conquista "No escuro" (qualquer emissão, DiretorDaNoite.java:1012-1018). O susto usa a do facho: quem segura o que a afasta está com luz.

2. ONDE ENTRA NO SERVIDOR
- A caçada: uma meta nova, goals/caca/MetaDoSusto.
  - Fica no MetasDaCaca.java:28-34, na prioridade 3: acima da investida (4) e abaixo do abrigo (1 e 2). O boiar, também na 3, só usa o pulo (:16-21).
  - Abre com o mesmo teste que hoje abre o aviso: de 3 a 7 blocos (MetaDaInvestida.java:49-50), até 5 contra quem foge (:55), encostada até 2,2 (:77), com a linha do golpe e sem a fogueira acesa (:275-297).
  - Fica à parte porque a investida já passou por muitos consertos (21-as-criaturas.md:1418-1430).
- Os passos da meta:
  1. O aviso do susto: 12 a 20 tiques, o tempo do aviso de hoje (:56-57). Ela para; a respiração dela soa no ouvido. Quem acende a luz, entra na luz ou a atordoa nesse tempo escapa, e a investida volta.
  2. O bote ao rosto: 7,0 a 7,5 blocos/s, até ~1,2 bloco dele. Sem teleporte (o princípio 4 da pesquisa-terror.md, §7).
  3. O susto: o evento 108, a marca DE_PE, ela de frente, por 8 a 14 tiques. Daqui não há escape, salvo o fogo nela.
  4. A morte.
- O evento: o 108, "o susto", em EventosDaCriatura.java:13-32, e no TODOS.
- A permissão vem do diretor: um campo novo no Contexto (ContextoDaNoite.java:56-84), escrito no nascer (DiretorDaNoite.java:837).
  - É falso para o ensino, o vulto e a revelação (as encenadas já ficam paradas: ContextoDaNoite.java:141-144) e para a VÍTIMA que está na N1.
  - A criatura sem diretor (o /summon) fica com a N3 (ContextoDaNoite.java:53).
- O silêncio antes do susto: o vento morre de vez pelo Medo 1,0 (Medo.java:47-51). Pelo contrato, só o diretor escreve o Medo (Medo.java:14-16); a meta chama um método novo do diretor.
- A morte: o tipo de dano novo devilsden_criaturas:susto.
  - A 2ª chave no DanoDaCriatura.java:15 e o data/devilsden_criaturas/damage_type/susto.json.
  - As tags bypasses_armor, _shield, _enchantments, _resistance e _effects em data/minecraft/tags/damage_type/ (DamageTypeTags.java:9-15, jogo).
  - A criatura é a fonte. O MorteNaNoite lê fonte.getEntity() (MorteNaNoite.java:53), e o morteDeNoite dá a graça (DiretorDaNoite.java:1119-1140 e :1163-1205): as dela se enterram, até o dia só sinais, a noite seguinte um degrau abaixo, e o que cai dura até o dia.
  - O modo de medida já trata o susto como morte virtual, pela fonte (ModoDeMedida.java:172).
  - A mensagem vai nas 3 chaves do lang (a simples, a .player e a .item), como as de hoje (pt_br.json:3-5, e o en_us).
- O log: a linha [noite] susto, com a luz, a mão e a distância.

3. A REDE E O CLIENTE
- Um pacote do servidor SÓ para a vítima, devilsden_criaturas:susto, com a criatura e a semente da cena. É o molde do Medo.java:47-51 e do DevilsDenNucleoClient.java:17-20.
- No cliente, uma classe nova (client/SustoNaTela) faz a cena:
  - a câmera é puxada para o rosto dela em ~0,15 s; a 1ª pessoa é forçada (Options.setCameraType, Options.java:1457, jogo) e a tela aberta (o inventário) fecha;
  - só ela se acende no desenho: o DesenhistaDaCriatura sobrescreve o getBlockLightLevel (EntityRenderer.java:42, jogo) durante a cena; nada se acende no mundo;
  - o tremor e a vinheta que fecha no preto são feitos por código, pelo HudRenderCallback da Fabric API (HudRenderCallback.java:23);
  - tudo segue a acessibilidade do jogo: o hideLightningFlash (Options.java:96) e o screenEffectScale (:583).
- A animação, com as ações que já existem: o gatilho "evento:108" no acoes/grito.json e a marca DE_PE do acoes/de_pe.json; o animador acha a ação pelo evento (AnimadorDaCriatura.java:249-258). A outra saída é uma ação nova, "susto", assada no Blender (lab/criaturas/acoes.py).

4. O SOM (sem copiar nenhum jogo)
- A voz dela, que já vem do genoma: o grito, ou o alarme da família, ou o alarme só dela. Os eventos tocam em TocadorDaCriatura.java:223-236. As tomadas são do ElevenLabs, que a Q46 (a) deixou com o risco do dono.
- Por baixo, um impacto grave e um chiado feitos por código no lab: é o que a lição o-som-organico-nao-sai-do-codigo permite (o ruído e o baque; a voz, nunca).
- Algumas variantes, pela semente. Os eventos novos entram no sounds.json e no creditos.txt pelo lab/sons_da_criatura.py.

5. NUNCA A MESMA DUAS VEZES
- A cena usa a própria criatura: o genoma dela, e a memória do jogador já impede repetir a assinatura.
- Varia pela semente: o lado (a frente; as costas, com o giro da câmera; de baixo, saindo do chão; do alto, na que escala), os tempos e o som.
- Nenhuma imagem fixa.
- No máximo um susto por noite para cada jogador: a morte dá a graça.

6. OS CONFLITOS COM O QUE VALE HOJE
- "A 1ª noite ensina e nunca mata": fica. O ensino nunca assusta, e a trava da vida segue (ContextoDaNoite.java:152-211).
- "Só atordoam": o pedido de 19/11 fala dela ("só deixá-la meio atordoada", 03-alpha-jogavel.md:39-41). Ela segue sem morrer, e o jogador já morria pelo golpe (a Q16). A frase "só atordoam" do índice da memória é ambígua; o texto do dono é sobre o jogador atordoar a criatura. O que muda é que, no escuro, atordoá-la só dá nos 0,6 a 1,0 s do aviso.
- A fuga da luz: fica coerente. A luz na mão, a tocha perto e a fogueira acesa impedem o susto. A luz no desenho dela não é luz no mundo.
- "Nunca a mesma duas vezes": vale pelo item 5.
- A Q51 (a), "ela nasce sabendo": quem passa a caçada no escuro é achado e morre no 1º contato. "O escuro esconde quem fica quieto e agachado" (Q18 e Q19; 21-as-criaturas.md:1309) passa a valer só contra a que procura, depois de perdê-lo.
- "Nenhum susto de tela" (plano.md:1292): o pedido do dono troca esse padrão. A D5 (a) faz o susto no mundo, sem imagem de tela.

7. AS PROVAS
- Os testes sem o jogo:
  - a luz 0, 3, 4, 7 e 8;
  - as duas mãos e a tocha de redstone (7);
  - a permissão: a N1, o ensino, as encenadas, a vítima na N1 dentro do grupo;
  - as variantes da cena pela semente.
- Os GameTests, cada um num lote só dele e de noite:
  - na N2, no escuro, ela assusta, ele morre com o tipo novo e a graça vem;
  - não assusta com a tocha em qualquer das mãos;
  - nem com a luz 4 (a tocha a 10 blocos);
  - nem perto da fogueira acesa;
  - nem através do vidro ou da parede;
  - nem na N1, nem no ensino;
  - a armadura e a Resistência V não salvam;
  - o fogo nela durante o aviso cancela o susto;
  - o modo de medida conta a morte virtual;
  - com 2 jogadores, o pacote só vai à vítima.
- Os GameTests da V4 e da V5 seguem verdes.
- As arenas da V5-p2 de novo (GameTestsV5Calibracao.java:104-112).
- Uma rodada no cliente (o roteiro alpha-susto, com as fotos e o WAV da E1) nos degraus Mínimo, Baixo e Ultra. O dono vê e ouve a cena antes do main.

### As digitais

Não. Nenhuma geração do mundo muda. O trabalho mexe só no comportamento da criatura, no diretor, no cliente, nos sons e nos dados (o tipo de dano novo, as tags de dano e o lang). As 79 digitais ficam iguais, e o build confere, como em todo expresso.

### Os riscos

1. A NOITE BINÁRIA. Com a Q51 (a), quem passa a caçada no escuro é achado e morre no 1º contato. Com a tocha na mão, a arena mediu 0% de mortes (21-as-criaturas.md:1458). A tocha na mão vira obrigação, e o resto do jogo perde a graça. As linhas sem luz devem ir a perto de 100% de mortes; isto é hipótese, a medir (hoje: PARADO 100%, CORREDOR 37 a 49%, LUTADOR 74 a 77%; :1456-1459). Medir junto com o pedido das tochas que apagam: o dono já achou que "se você só colocar uma tocha, a criatura só foge" (04-ajustes-da-alpha.md:75).

2. O ATORDOAR NO ESCURO. Antes do susto, só dá nos 0,6 a 1,0 s do aviso. Sem luz, lutar vira morrer.

3. A LEITURA DA CENA. A criatura é quase preta e fica mais escura com o shader (a Q54). Sem o truque da luz só nela, a cena vira tela preta com grito. Com o shader, a luz de bloco no modelo pode sair alaranjada. A rodada nos degraus Mínimo, Baixo e Ultra decide. O F1 esconde o que é desenhado pelo HUD.

4. O HÁBITO. O susto em série perde o efeito (pesquisa-terror.md:149-151). O limite natural é 1 por noite (a morte dá a graça), e a cena tem de variar.

5. A ACESSIBILIDADE. O clarão e o tremor podem incomodar quem tem fotossensibilidade. A cena segue as opções do jogo.

6. A GEOMETRIA DO BOTE AO ROSTO. Os casos difíceis:
- o vão de 1 bloco e o teto baixo (de pé, a caixa vai a 2,2);
- a 3ª pessoa;
- o inventário aberto.
O GameTest não vê o cliente; só a rodada com a captura (as fotos e o WAV) prova a cena.

7. A REDE. O servidor mata 0,4 a 0,7 s depois do susto. Com lag, a cena e a tela de morte podem descasar. Quem sai do jogo no meio da cena não morre: padrão do agente, a confirmar.

8. O MULTIJOGADOR. Só a vítima recebe a cena; os outros veem a criatura de pé no rosto dele. Vale a noite da vítima: quem está na 1ª noite não leva o susto da criatura do outro.

9. OS ROTEIROS E OS TESTES ANTIGOS. O jogador imune pela Resistência V passa a morrer no escuro. Os roteiros alpha-v4p1 e alpha-v5 mudam de resultado. O modo de medida já trata o susto como morte virtual (ModoDeMedida.java:172).

10. A SILENCIOSA. Vem em 7,9% das criaturas, nunca nas 2 primeiras noites do calendário. Não tem o aviso da caçada; no escuro, só os 0,6 a 1,0 s antes da morte.

11. A REGRESSÃO. A meta nova fica na prioridade 3, acima da investida. Se o canUse vazar para o claro, ela tira o aviso e o bote com luz. Os GameTests da V4 e da V5 têm de seguir verdes.

12. A LICENÇA (a Q46 (a)). O susto usa as tomadas do ElevenLabs, e o dono assumiu o risco. Tomadas novas entram no mesmo risco.

13. O NOME. O id G3 colide com o da frente do menu gráfico. Ver a frente.

### As decisões do dono

- D1, o que é 'sem iluminação nenhuma'. PADRÃO (a): a luz de bloco nos olhos ≤ 3 (nenhuma tocha, fogueira, fogo ou lava a ~11 blocos ou menos) e nada que acende nas duas mãos. 'Acende' é o que afasta no facho: a tocha, a lanterna e a tocha das almas, com emissão ≥ 8; a tocha de redstone não conta. O céu da noite e a lua não contam (o jogo não muda a luz com a lua: Level.java:582-587). Assim, andar a céu aberto sem tocha e ficar num lugar escuro contam. (b) Só a luz 0, a ~14 blocos ou mais da tocha mais perto. (c) Até 7: a tocha a 8 a 11 blocos já não protege.
- D2, o que é 'perto'. PADRÃO (a): a criatura que o caça chega ao alcance de hoje do aviso e do bote: de 3 a 7 blocos, até 5 contra quem foge, encostada até 2,2. Precisa da linha do golpe (sem parede, porta fechada ou vidro no meio) e estar fora do raio da fogueira acesa. No escuro, o susto toma o lugar do aviso, do bote e do golpe. (b) Qualquer criatura a até 6 blocos, mesmo a que só ronda. O vulto e a revelação ficam fora nas duas.
- D3, desde que noite. PADRÃO (a): nunca na N1, a noite que ensina e nunca mata (a criatura do ensino nunca assusta). Da N2 em diante, pelo degrau, como as regras da Q47 (b); no Difícil, a 1ª noite já é a N2. Vale a noite da VÍTIMA: no grupo, quem está na N1 não leva o susto. (b) Pela noite do calendário, da 2ª em diante; o Difícil e o ficar na base não adiantam. (c) A N1 também, sem matar: o ensino dá o susto e deixa meio coração, para ensinar a regra (+3 a 6 M eq).
- D4, sempre ou às vezes. PADRÃO (a): sempre que as condições batem ("ela nem ataque ele"). (b) 1 em 2; nas outras, a caçada de hoje (o aviso, o bote e o golpe de 3 a 6).
- D5, a cena; ela troca o padrão 'nenhum susto de tela' do plano (plano.md:1292). PADRÃO (a), o susto no mundo: 0,6 a 1,0 s antes, o vento morre de vez e a respiração dela soa no ouvido (quem acende a luz ou a queima nesse tempo escapa). Depois ela vem ao rosto no bote, sem teleporte, e se ergue a ~1 bloco. A câmera é puxada para ela, só ela se acende no desenho, a tela treme e soa o grito dela com um impacto grave feito por código. Em 0,4 a 0,7 s, o preto fecha pelas bordas e vem a tela de morte. A cena varia pela criatura, pelo lado, pelos tempos e pelo som. (b) O rosto dela em tela cheia, desenhado pelo próprio modelo do indivíduo (InventoryScreen.renderEntityInInventory, InventoryScreen.java:129-151, jogo): não depende das paredes nem do shader. (c) As duas. Uma imagem 2D fixa fica fora, porque repetiria a mesma figura.
- D6, a morte e a mensagem. PADRÃO (a): o tipo de dano novo devilsden_criaturas:susto, que a armadura, o escudo, a Resistência e os encantamentos não seguram. Conta como 'ela o pegou', como hoje: a graça, a noite seguinte um degrau abaixo e o que cai dura até o dia. A mensagem PROPOSTA: '%1$s morreu de medo no escuro.' (en_us: '%1$s was scared to death in the dark.'). Outras: '%1$s morreu de susto. No escuro, ela não precisa tocar.' ou '%1$s viu de perto o que o escuro escondia.'
- D7, as dificuldades. PADRÃO (a): o susto é igual no Fácil, no Normal, no Difícil e no Hardcore; o Pacífico não tem criatura. (b) No Fácil, o susto deixa meio coração em vez de matar.
- D8, a acessibilidade e a chave. PADRÃO (a): o tremor segue a opção de efeitos de distorção do jogo (screenEffectScale) e o clarão, a de ocultar os clarões de raio (hideLightningFlash). Uma regra de jogo, sustoNoEscuro, ligada, desliga o susto num servidor e nos testes. (b) Sem a regra.
- D9, junto das tochas que apagam (o outro pedido de 22/11). PADRÃO (a): o susto lê a luz do momento; a tocha posta que apagou deixa o lugar escuro, e a tocha apagada na mão não é luz. As duas frentes se medem juntas nas arenas. (b) As tochas primeiro, o susto depois.

### Depende de

- As respostas do dono às decisões D1 a D9. Antes do código, pelo menos a D5 (a cena, que troca o padrão 'nenhum susto de tela') e a D6 (a mensagem); as outras podem seguir o padrão.
- O item das tochas que apagam: os dois usam a mesma regra de luz, e o susto lê a tocha apagada. Medir os dois juntos nas arenas da V5-p2.
- A vaga de build única (um build inteiro por vez) e a máquina do dono para a rodada no cliente, com a captura da cena (as fotos e o WAV da E1). As outras frentes dos ajustes de 22/11 disputam a mesma fila.
- Nada a baixar: a Fabric API e as tomadas do ElevenLabs já estão no pack, liberadas pela Q46 (a).

### Os arquivos

- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\design\04-ajustes-da-alpha.md`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\main\java\com\devilsden\criaturas\goals\caca\MetaDaInvestida.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\main\java\com\devilsden\criaturas\goals\caca\MetasDaCaca.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\main\java\com\devilsden\criaturas\goals\caca\MetaDoSusto.java (novo, proposta)`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\main\java\com\devilsden\criaturas\percepcao\Percepcao.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\main\java\com\devilsden\criaturas\noite\ContextoDaNoite.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\main\java\com\devilsden\criaturas\noite\DiretorDaNoite.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\main\java\com\devilsden\criaturas\noite\ParametrosDaNoite.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\main\java\com\devilsden\criaturas\noite\DanoDaCriatura.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\main\java\com\devilsden\criaturas\noite\MorteNaNoite.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\main\java\com\devilsden\criaturas\noite\MenteDaNoite.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\main\java\com\devilsden\criaturas\noite\ModoDeMedida.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\main\java\com\devilsden\criaturas\noite\RegistroDaNoite.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\main\java\com\devilsden\criaturas\entidade\EventosDaCriatura.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\main\java\com\devilsden\criaturas\entidade\CriaturaDoVirus.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\main\resources\data\devilsden_criaturas\damage_type\criatura.json (e o susto.json novo; as tags em data\minecraft\tags\damage_type\)`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\main\resources\assets\devilsden_criaturas\lang\pt_br.json`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\main\resources\assets\devilsden_criaturas\lang\en_us.json`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\main\resources\assets\devilsden_criaturas\sounds.json`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\main\resources\assets\devilsden_criaturas\sounds\creditos.txt`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\main\resources\assets\devilsden_criaturas\acoes\grito.json`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\main\resources\assets\devilsden_criaturas\acoes\de_pe.json`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\client\java\com\devilsden\criaturas\client\DevilsDenCriaturasClient.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\client\java\com\devilsden\criaturas\client\DesenhistaDaCriatura.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\client\java\com\devilsden\criaturas\client\AnimadorDaCriatura.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\client\java\com\devilsden\criaturas\client\som\TocadorDaCriatura.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\criaturas\src\client\java\com\devilsden\criaturas\client\SustoNaTela.java (novo, proposta)`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\nucleo\src\main\java\com\devilsden\nucleo\Medo.java (só o contrato; sem mudança)`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\dev\src\main\java\com\devilsden\dev\gametest\GameTestsV5Calibracao.java`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\lab\sons_da_criatura.py`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\lab\criaturas\sons_da_criatura.json`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\arquitetura\21-as-criaturas.md`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\design\estudos\alpha-jogavel\plano.md`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\design\estudos\alpha-jogavel\pedidos\V5.md`
- `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\design\estudos\alpha-jogavel\perguntas-ao-dono.md`
- `C:\Users\pedro\curseforge\minecraft\Instances\Devils Den teste 20261122\logs\latest.log`

### As notas

1. O MAIN ANDOU. Durante a análise, o main foi de 3df82bdd para ef6e1cd7. O commit novo é só de docs (o 04-ajustes-da-alpha.md e as respostas da Q46 à Q54); o código segue o do 2287cc2b. As respostas que pesam aqui:
- Q51 (a): ela nasce sabendo onde o jogador está.
- Q47 (b): as regras seguem contando pelo degrau.
- Q50 (b): a cena no fogo volta.
- Q46 (a): o dono assume o risco dos sons.
Fontes: perguntas-ao-dono.md:9 e :22; 04-ajustes-da-alpha.md:14-30.

2. O DONO AINDA NÃO VIU UMA CAÇADA DE VERDADE. Viu o ensino da N1, que nunca mata, e os vultos. O vulto sempre vai embora por desenho (a encenação), com tocha ou sem; isso pesa na leitura dele de que "a criatura só foge" (04-ajustes-da-alpha.md:75). Fonte: latest.log, linhas 459-467, 485, 547 e 625-626.

3. A TRAVA DE COERÊNCIA. O pedido da V5 (pedidos/V5.md:27) põe "nenhum susto de tela" entre as regras do dono, mas a origem é um padrão do agente (plano.md:1292). O pedido de 22/11 troca o padrão; a D5 pede a confirmação.

4. A LORE. Não precisa mudar. Ela diz que o vírus é "muito sensível a calor e à luz" e que a criatura persegue até infectar (docs/lore/02-o-virus-noturno.md). O susto é o lado humano: ele morre de medo quando ela o alcança no escuro.

5. O QUE FICA DE FORA. A mente da noite (MenteDaNoite) quase não muda: o susto roda no tique da meta, e a mente só passa uma vez por segundo. A encenação (o vulto e a revelação) também fica de fora.

6. O CUSTO, EM M EQ.
- O caminho padrão, de 15 a 25: a meta, a regra e a morte no servidor, de 4 a 8; o cliente, de 4 a 8; o impacto por código no lab, de 1 a 3; os testes e o trem, de 3 a 6; a rodada com a captura, de 2 a 4; as arenas, de 2 a 4; os docs, de 1 a 2.
- O caminho cheio chega a 40: a ação nova assada no Blender, a rodada nos 3 degraus, 2 builds, 2 rodadas das arenas e a revisão independente com os céticos e uma onda de conserto.
- A mais: de 3 a 6 com a D3 (c); de 5 a 10 com a D5 (b) ou (c).

7. AS HORAS são de relógio. Cada build inteiro leva de 65 a 85 min, cada rodada das arenas de 30 a 40 min, e a revisão ~1 h.

8. O QUE NÃO FOI MEDIDO. Nada disto foi rodado. O efeito nas arenas e a cena com o shader são hipóteses; a medida no jogo vale.

## G4 (as tochas que apagam na chuva e com o tempo, quando ficam postas) e a Q50 de volta à (b), a cena no fogo

- **A confiança:** alta; **o custo:** 18 a 38 M eq, 4 a 8 h; **a frente:** V4 (o abrigo e as luzes do jogador, a família V-f, onde já mora a fogueira que queima lenha) e V5 (o diretor e a encenação), no mod devilsden_criaturas, com os GameTests e o /dd no mod dev. Proposta: um expresso só para o G4 e a Q50.

### O que se vê

A sessão do dono (22/11/2026, 17:16 a 18:00, o perfil da CurseForge, no degrau Mínimo, sem shader: latest.log:159), lida no log, no save e nas estatísticas:
- As tochas: ele pôs tocha 19 vezes, quebrou 15 (9 no chão, 6 na parede) e pegou 15 de volta (stats: minecraft:used torch 19; mined torch 9 e wall_torch 6; picked_up torch 15). Ou seja, andou com as 4 do kit, pondo e tirando. Ficaram 4 acesas no save, no Leito Seco: na parede em (-6082, 63, 933) e (-6023, 60, 925), no chão em (-6081, 65, 936) e (-6088, 65, 939).
- N1 (Leito Seco): a revelação e o vulto foram embora "para o escuro" (latest.log:376-379 e 442-445). A caçada de ensino nasceu a 25 blocos, chegou a 15,3 e acabou 13 s depois: ficou presa 2 s, usou a saída de emergência e o ensino acabou pela vista quebrada (latest.log:459-467; a regra do fim: MenteDaNoite.java:28 e 681). A luz nele era 12 às 17:39:58 (uma tocha posta perto) e 0 durante a caçada.
- N2 (Leito Seco): ele ficou na luz 12 das tochas (latest.log:532-536). O vulto chegou a 11,6 blocos, "anda para (-6076, 59, 935), fora da vista e para o escuro", e a 8,8 blocos se enterrou à vista (latest.log:538 e 547). A caçadora estava marcada para as 19.400 (latest.log:485), mas às 17:58:23 ele foi para o criativo e às 17:58:57 pôs o dia (latest.log:549 e 623). A caçada da N2 não aconteceu.
- Chovia e trovejava na N2 (o level.dat_old, salvo às 17:58: raining 1, thundering 1). O Leito Seco é um dos 2 biomas onde chove (o bioma foi lido do save nas posições do log). Às 17:59:38 ele limpou o tempo (latest.log:675). As tochas seguiram acesas na chuva.
- O que ele viu "fugir" foram as cenas do diretor e o fim do ensino. O vulto sempre vai embora para o escuro (Encenacao.java:26-29 e 113-129; LugarDeNascer.java:371). A caçada de verdade não foge da tocha POSTA (veja a causa), e ele não chegou a enfrentar uma caçada com tocha.

### A causa

Hoje a tocha posta é eterna, e a luz funciona como um muro para tudo o que o diretor encena.
1) A tocha do jogo no 1.20.1 (lida no código pelo lab/fonte_mc.py):
- não tem bloco de entidade, estado aceso nem tique (TorchBlock.java:17-54; a WallTorchBlock herda). A luz é 14 (Blocks.java:1131-1150).
- a das almas tem luz 10 (Blocks.java:2098-2112). Não há alma no mundo: o Nether está desligado e nenhum mod gera areia ou terra das almas.
- a lanterna tem luz 15 (a das almas, 10) e também não tem estado aceso (Blocks.java:5683-5710).
- quebrada, a tocha volta inteira (data/minecraft/loot_tables/blocks/torch.json no jar). A receita é 1 carvão ou carvão vegetal + 1 graveto = 4 tochas (recipes/torch.json).
- no Devils Den, o carvão vem do tronco morto no forno (terra: tags/items/logs_that_burn.json). A tocha saiu do loot (Q33), e o kit da N1 dá 4 (KitDaPrimeiraNoite.java:45; ParametrosDaNoite.java:299).
O que apaga no jogo:
- o fogo do chão, na chuva: 20% + 3% por idade a cada tique dele, olhando o próprio bloco e os 4 vizinhos (FireBlock.java:155-156 e 220-225);
- a fogueira, pela água e pela pá (CampfireBlock.java:182-195);
- a tocha de redstone, pelo "burnout" (RedstoneTorchBlock.java:59).
No Devils Den a fogueira já queima lenha e apaga sozinha: 3 a 6 min ao acender, +2 a 4 por lenha, teto de 12 a 15 (Fogueiras.java:48-56 e 71-100). O tique vem do FogueiraMixin.java:38-41 e só corre com o chunk ticando. A tocha não tem nada disso.
2) A criatura e a luz POSTA (luz de bloco ≥ 8):
- o caminho paga 1,5 por nó na luz de 8 a 11 e 3 na de 12 a 15: ela prefere o escuro, mas passa (CustosDoCaminho.java:18-21 e 36-41; AvaliadorDaCriatura.java:197-217).
- com luz ≥ 8 nos pés, a caça anda 30 a 50% mais devagar (Caca.java:182-186; NumerosDaCaca.java:48-49 e 98-101).
- o rondar, a volta da terra e a saída do cavar procuram o escuro (MetaDeRondar.java:98-112; CriaturaDoVirus.java:778; LugaresDeSair.java:136-140).
- a caçada só nasce na luz 0 (LugarDeNascer.java:241-252).
- a encenação nunca acontece na luz ≥ 8, no raio de 6 da fogueira acesa ou a ≤ 4 do fogo do chão. É a Q50 (a): LugarDeNascer.java:200-204; ParametrosDaNoite.java:141-146. A saída da encenação vai para o escuro (LugarDeNascer.java:349-371).
- a luz nova no cubo da brecha a faz largar a parede por 45 s, e a célula que segura uma luz acesa não se rói (RoerOAbrigo.java:52-58; TempoDeRoer.java:212-221).
- na caçada, porém, a tocha posta não impede o aviso nem o bote. Só a fogueira acesa e o facho impedem (MetaDaInvestida.java:272-290).
- quem está na luz é visto de 48 a 64 blocos (Percepcao.java:22-23 e 41-43).
3) O fogo:
- a fogueira acesa fecha o caminho num raio de 4 a 6 blocos, que varia por criatura (CustosDoCaminho.java:22-24 e 48-52). A varredura só acha fogueiras (FontesDeCalor.java:152-179).
- dentro desse raio, ela sai (FugirDoCalor.java:17-21 e 43-76), e o aviso e o bote ficam bloqueados (MetaDaInvestida.java:35-38).
- o dano de fogo a atordoa: ela foge por 1,5 a 3 s e some por 45 a 120 s (Caca.java:79-85).
- o sol a faz gritar e se enterrar (Caca.java:199-201).
4) A tocha na mão:
- conta se o bloco do item emite ≥ 8 (a tocha 14, a lanterna 15; a de redstone, com 7, não conta), em qualquer das mãos (Percepcao.java:51-52 e 92-108).
- o facho de ±35°, a ≤ 8 blocos, a faz recuar 1 a 2 s e flanquear, com 3 a 5 s entre os recuos (Percepcao.java:199-212; MetaDaInvestida.java:28-29, 62-66 e 246-264).
- encarada com a luz a ≤ 12 blocos, ela flanqueia; com a presença estourada, dá o bote mesmo no facho (MetaDaInvestida.java:34).
- a ≤ 3 blocos da brecha, ela larga a parede (RoerOAbrigo.java:81-84 e 724).
- a tocha na mão não acende o mundo (sem o LambDynamicLights, Q45). Com o shader, a luz é só visual (shaders.properties:133).
5) A chuva:
- os 5 biomas da Terra vêm sem chuva (has_precipitation false nos 5 JSON de worldgen/biome).
- a Atmosfera liga a chuva só na Floresta Morta e no Leito Seco (BiomasAtmosfera.java:37-38; a tag chuva_acida.json; ChuvaAcida.java:26-34 e 69-72). Isso cobre ~56% do mapa (41,6% + 14,3%: 06-o-chao-do-mundo.md:69-72).
- o ciclo é o do jogo: 12.000 a 180.000 tiques secos e 12.000 a 24.000 de chuva, ~16% do tempo (ServerLevel.java:166-167 e 605-645).
- o isRainingAt pede o céu à vista e o bioma com chuva (Level.java:761-776).
A memória clima-do-devils-den confere com o código.

### O conserto proposto

Tudo aqui é PROPOSTA do agente, e os números são de partida.
A) G4, as tochas que apagam (no mod criaturas, junto da fogueira, na família V-f):
1. O relógio. Vale só para a tocha que o JOGADOR põe (a comum e a das almas, no chão e na parede). O gancho já existe: ele pega todo bloco posto pelo jogador (BlocoPostoMixin.java:22-30 → MarcaDoPosto.aoPor, MarcaDoPosto.java:57-70).
   - Cada tocha sorteia a sua duração: 3 a 6 min, a mesma faixa da fogueira sem lenha (Fogueiras.java:49-50).
   - O tempo restante fica num anexo persistente do chunk, no molde do MarcaDoPosto.java:39-40 e 140-144.
   - Um pulso a cada 2 s pelo tique agendado do bloco desconta o tempo. O jogo salva o atraso relativo (SavedTick.java:66 e 74), então a conta para com o chunk parado, como a lenha da fogueira.
   - A TorchBlock não tem tique (TorchBlock.java:17-54). Duas saídas: um mixin que dá o tick a ela (a WallTorchBlock herda; a de redstone tem o dela, RedstoneTorchBlock.java:59), ou um laço do servidor sobre um índice das tochas dos chunks carregados.
2. A chuva. A cada pulso, se level.isRainingAt(pos) for verdadeiro (Level.java:761-776), há 25% de chance de apagar: ~5 s na mediana, quase todas em 20 s. O molde é o fogo do jogo (FireBlock.java:155-156). Debaixo de teto e nos 3 biomas secos, só o tempo apaga.
3. O apagar.
   - A tocha vira a TOCHA QUEIMADA: 2 blocos novos (no chão e na parede, com o FACING), luz 0.
   - A textura é feita por código: a ponta carbonizada e a fuligem subindo pelo cabo. Não envelhece: a tocha é feita agora pelo jogador.
   - Ao apagar, toca o chiado que a fogueira já usa (SonsDoAbrigo.java:87-90), com a fumaça.
   - Sai o aviso TOCHA_APAGOU no AvisosDoAbrigo, para o log e o CSV da V5.
   - O shader não muda: a queimada fica fora do block.properties e não brilha. A tocha acesa segue no 10036 (pack/shaderpacks/DevilsDenShaders/shaders/block.properties:106).
4. Quebrar.
   - A tocha queimada solta um graveto.
   - A acesa arrancada também solta um graveto, com 3 s de perdão para o clique errado. Isso se faz sobrescrevendo o loot de data/minecraft/loot_tables/blocks/torch.json e soul_torch.json, ou com um gancho no quebrar.
   - Sem isso, o "pega e põe" do dono recomeça o relógio.
5. O pilar que afunda leva o relógio junto. É no RoerOAbrigo.porDeVolta (RoerOAbrigo.java:625-647), onde a marca já muda de lugar (643-646).
6. Os testes:
   - JUnit da duração e da chance;
   - GameTests: a tocha posta apaga no tempo; na chuva, a exposta apaga e a coberta não; a arrancada e a queimada dão graveto; o pilar leva o relógio; a tocha posta por setBlock (a dos GameTests de hoje) não ganha relógio;
   - o /dd para ver e pôr o relógio;
   - as fotos da tocha queimada no chão e na parede.
7. Os docs: uma seção nova no 21-as-criaturas.md (as luzes do jogador), o perguntas-ao-dono.md, a lista da frente e o guia-para-jogar.md.
B) A Q50 de volta à (b), a cena no fogo (no diretor, a V5):
1. No LugarDeNascer.avaliarEncenacao, tirar o "luz ≥ 8 ou raio da fogueira ou fogo do chão a ≤ 4 → nulo" (LugarDeNascer.java:200-204).
   - Devolver o "+2 perto do fogo" que saiu no commit 66dda177 (21/11/2026, o 15º expresso, merge ec74279c): o fogo e a fogueira acesa a ≤ 4 blocos, com o ", perto do fogo" no porquê. A versão de antes está em 66dda177^, LugarDeNascer.java:201-209, com a nota (fogo ? 2 : 0).
   - O fogo é a tag minecraft:fire, que já inclui o fogo verde do vulcão (terra: data/minecraft/tags/blocks/fire.json).
   - Proposta: a tocha e a lanterna acesas também contam.
2. Nunca DENTRO do fogo. A caixa dela não pode ter bloco de fogo: o serve (LugarDeNascer.java:241-256) só olha a colisão e o líquido, e o fogo não colide. Dentro dele, o dano a atordoaria no meio da cena.
3. O FugirDoCalor.canUse passa a olhar o c.caca().livre() (FugirDoCalor.java:43-51; Caca.java:761-763). Hoje ele não olha a encenada, e no raio da fogueira a cena viraria fuga no meio do olhar. Proposta: ela recua do calor (a ação "recuo", que já existe) antes de ir para o escuro.
4. A caçada continua nascendo só na luz 0 (LugarDeNascer.java:241-252). A (b) vale só para a encenação.
5. Os testes e os docs:
   - o GameTest aEncenacaoNuncaNaLuzNemNoFogo (GameTestsV5.java:527-600) é invertido: o lugar na luz e no raio serve, e a nota sobe com o fogo;
   - o javadoc e as constantes do ParametrosDaNoite.java:141-146 e do LugarDeNascer.java:36-42;
   - o perguntas-ao-dono.md:19 (a resposta (b), de 22/11/2026), o plano.md:422-427, o pedidos/V5.md:100-105, o 21-as-criaturas.md:1626-1630 e a lista-v5.md:93.
Proposta de entrega: A e B num expresso só, com um build e uma revisão.

### As digitais

Não. As 79 digitais são as impressões das plantas da geração: os desenhos e os planos, comparados pelo texto dos componentes. Nenhuma lê o número do bloco no registro. O G4 só age no que o jogador põe durante o jogo: nenhuma tocha é gerada ("nada gerado aceso"), e a busca no código dos mods só acha tochas nos GameTests. A Q50 só mexe no diretor da noite. Os 2 blocos novos entram no registro sem tocar em nenhuma planta, e o build confere as 79 de qualquer jeito.

### Os riscos

- O "pega e põe". Se a tocha acesa arrancada voltar inteira, o relógio recomeça e a tocha nunca acaba. O dono pôs 19 e pegou 15 na sessão. Daí a D4.
- A luz eterna muda de lugar. A lanterna (pepitas do ferro derretido + uma tocha) e a abóbora acesa ficam eternas e viram a nova zona segura. As sementes de abóbora estão no loot de comida (ruinas: loot_tables/chests/comida_t0.json:219). Também a lava num balde vazio, tirada dos lagos de lava do Ermo. Daí a D7.
- O pilar que afunda. O RoerOAbrigo.porDeVolta (:625-647) recoloca a tocha com setBlock. Se o relógio não for junto, a tocha que desceu fica eterna ou perde o relógio.
- A chuva é rara: ~16% do tempo (o ciclo do jogo) e só em ~56% do mapa. Quem freia de verdade é o tempo. Depois de um /weather clear, o jogo segura a chuva (o clearWeatherTime estava em 36.709 no save do dono).
- A Q50 (b) com o +2. Se o fogo ganhar sempre, o vulto aparece sempre nas tochas do jogador, com cara de padrão. É preciso medir a fração das encenações no fogo (o [medida] da V5) e baixar para +1 se passar de ~1 em 3.
- Sem o portão do livre() no FugirDoCalor, a encenada no raio da fogueira corre no meio do olhar. Sem conferir o fogo na caixa, ela sai DENTRO do fogo do chão, e o dano a atordoa na cena.
- O tempo curto demais frustra. O kit (4 tochas) todo posto de uma vez apaga em 3 a 6 min, e a N1 tem 8 min 20 s de caçada (JanelaDaNoite.java:21-24). Vale medir nas próximas noites do dono (o medo, o tédio, a frustração).
- O mod criaturas ainda não registra blocos. Falta o registro e a camada recortada no cliente; sem ela, o fundo da textura sai preto. A textura tem de ler como tocha queimada de longe (as lições o-icone-pequeno-engana e a-mancha-grande-vira-pele-de-onca: o fogo é a fuligem que sobe).
- O mixin que dá o tick à TorchBlock. Nenhum mod do pack mexe na tocha (Fabric API, Sodium, Iris, Sound Physics, YOSBR). O sal novo sai pelo grep (a lição o-sal-novo-se-le-no-codigo).
- Os GameTests de hoje que põem tochas por setBlock (GameTestsV4Abrigo.java:547-567, 1164-1201 e 1654-1743; GameTestsV4Corrida.java:1341) não mudam, desde que o relógio nasça só no BlockItem.place do jogador.

### As decisões do dono

- D1, o tempo da tocha posta. Proposta: 3 a 6 min, sorteado por tocha (a faixa da fogueira sem lenha). Para o terror: a luz vira contagem regressiva. As 4 do kit cobrem a N1 (8 min 20 s de caçada) só se forem postas uma a uma; todas juntas, a 2ª metade da noite fica no escuro. Mais curto (2 a 4 min) aperta, mas cansa; a noite inteira (8 a 10 min) quase não muda nada.
- D2, a chuva. Proposta: apaga a tocha exposta (com o céu à vista) na Floresta Morta e no Leito Seco em ~5 s na mediana, quase todas em 20 s; debaixo de teto, nada acontece. Para o terror: a noite de chuva vira a noite rara em que a luz de fora morre (~16% do tempo, em ~56% do mapa) e empurra o jogador para debaixo de um teto, junto com a chuva ácida que fere. As tempestades de areia e de poeira também apagariam? Proposta: não, por ora (+3 a 6 M eq).
- D3, o que sobra da tocha. Proposta: o toco queimado fica no lugar, com luz 0 e a ponta carbonizada (sem envelhecer, porque a tocha é feita agora), e solta um graveto. Alternativas: o toco some, ou pode ser aceso de novo (pela pederneira, por uma tocha acesa na mão ou pela fogueira). Para o terror: o toco é o rastro da luz que já houve; acender de novo barateia a luz e tira a pressão.
- D4, a tocha acesa arrancada. Proposta: vira graveto, com 3 s de perdão para o clique errado. Sem isso, ela volta inteira, o relógio recomeça e a tocha nunca acaba (na sessão, o senhor pôs 19 e pegou 15 de volta). Para o terror: a luz vira compromisso, e a pergunta passa a ser onde gastá-la.
- D5, o aviso antes de apagar. Proposta: nos últimos 20 a 40 s a chama baixa (a luz cai de 14 para 10, com fumaça e estalo), e o círculo de luz ≥ 8 encolhe de ~6 para ~2 blocos. Custa +3 a 6 M eq e põe o bloco novo no block.properties do shader. Para o terror: o pavor de ver o escuro chegar, com tempo para reagir.
- D6, a tocha na mão. Proposta: fica como hoje. Alternativas: na chuva ela não conta como luz e a chuva consome uma tocha da pilha a cada 10 a 20 s (+3 a 5 M eq); ou ela queima também na mão (uma tocha nova com durabilidade, que pede uma frente própria). Para o terror: na chuva, a última defesa some.
- D7, as outras luzes feitas com tocha: a lanterna e a abóbora acesa. Hoje ficam eternas e viram a nova zona segura. Proposta: queimam também, mais devagar. A lanterna duraria 10 a 15 min e não apagaria na chuva; a abóbora acesa voltaria a ser a abóbora entalhada do jogo. Custa +5 a 10 M eq; a alternativa é deixar como hoje.
- D8, os detalhes da Q50 (b). (1) O '+2 perto do fogo' vale também para a tocha e a lanterna acesas? Proposta: sim, e a tocha que ficou para trás vira o palco do vulto; a alternativa é só o fogo e a fogueira, como era antes de 21/11. (2) Ela recua do calor antes de ir? Proposta: sim, com a ação 'recuo'; a alternativa é só olhar e ir. (3) Confirma que a caçada continua nascendo só no escuro (luz 0)?

### Depende de

- As respostas do dono de D1 a D8. Sem elas, vale o padrão proposto; a D4 e a D7 mudam o desenho, as outras só os números.
- Nenhuma frente aberta no main 3df82bdd. Se outro ajuste desta leva mexer no LugarDeNascer, no DiretorDaNoite ou no Encenacao (a V5), ou no RoerOAbrigo e no MarcaDoPosto (a V4), entra no mesmo expresso ou em série, nunca em paralelo.
- A G1 (o shader) só entra se a D5, a chama baixa, for sim.

### Os arquivos

- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/criaturas/src/main/java/com/devilsden/criaturas/mixin/BlocoPostoMixin.java`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/criaturas/src/main/java/com/devilsden/criaturas/goals/abrigo/MarcaDoPosto.java`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/criaturas/src/main/java/com/devilsden/criaturas/goals/abrigo/Fogueiras.java`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/criaturas/src/main/java/com/devilsden/criaturas/mixin/FogueiraMixin.java`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/criaturas/src/main/java/com/devilsden/criaturas/goals/abrigo/SonsDoAbrigo.java`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/criaturas/src/main/java/com/devilsden/criaturas/goals/abrigo/AvisosDoAbrigo.java`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/criaturas/src/main/java/com/devilsden/criaturas/goals/abrigo/RoerOAbrigo.java`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/criaturas/src/main/java/com/devilsden/criaturas/goals/abrigo/TempoDeRoer.java`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/criaturas/src/main/java/com/devilsden/criaturas/goals/abrigo/FugirDoCalor.java`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/criaturas/src/main/java/com/devilsden/criaturas/noite/LugarDeNascer.java`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/criaturas/src/main/java/com/devilsden/criaturas/noite/ParametrosDaNoite.java`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/criaturas/src/main/java/com/devilsden/criaturas/noite/Encenacao.java`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/criaturas/src/main/java/com/devilsden/criaturas/DevilsDenCriaturas.java`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/criaturas/src/client/java/com/devilsden/criaturas/client/DevilsDenCriaturasClient.java`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/criaturas/src/main/resources/devilsden_criaturas.mixins.json`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/criaturas/src/main/resources/assets/devilsden_criaturas/ (novos: blockstates, models, textures da tocha queimada; lang pt_br e en_us)`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/criaturas/src/main/resources/data/minecraft/loot_tables/blocks/torch.json (novo, sobrescreve o do jogo) e soul_torch.json`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/criaturas/src/main/java/com/devilsden/criaturas/percepcao/Percepcao.java (só se a D6 mudar a tocha na mão)`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/dev/src/main/java/com/devilsden/dev/gametest/GameTestsV5.java`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/dev/src/main/java/com/devilsden/dev/gametest/GameTestsV4Abrigo.java`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/dev/src/main/java/com/devilsden/dev/ComandosCriatura.java`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/pack/shaderpacks/DevilsDenShaders/shaders/block.properties (só se a D5, a chama baixa, for sim)`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/atmosfera/src/main/java/com/devilsden/atmosfera/BiomasAtmosfera.java (só leitura: onde chove)`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/mods/atmosfera/src/main/java/com/devilsden/atmosfera/chuva/ChuvaAcida.java (só leitura)`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/docs/arquitetura/21-as-criaturas.md`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/docs/design/estudos/alpha-jogavel/perguntas-ao-dono.md`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/docs/design/estudos/alpha-jogavel/plano.md`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/docs/design/estudos/alpha-jogavel/pedidos/V5.md`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/docs/design/estudos/alpha-jogavel/lista-v5.md`
- `C:/Users/pedro/OneDrive/Documentos/Claude Code/Minecraft Devils Den/docs/design/estudos/alpha-jogavel/guia-para-jogar.md`
- `C:/Users/pedro/curseforge/minecraft/Instances/Devils Den teste 20261122/logs/latest.log (só leitura: a sessão)`
- `C:/Users/pedro/AppData/Local/Temp/claude/2fdf3ebc2d030456/b17923b7-3d31-4f92-89a6-10f38094789e/scratchpad/escopo/G4-tochas/ (nbt.py, bioma.py, tochas.py: os leitores do save)`

### As notas

- O custo por parte: o G4 sozinho fica em 14 a 30 M eq (3 a 6 h), e a Q50 (b) sozinha em 5 a 10 M eq (1 a 2 h). Juntos, num expresso com um build e uma revisão, ficam em 18 a 38 M eq (4 a 8 h). As opções somam: D5 +3 a 6; D6 +3 a 5; D7 +5 a 10; as tempestades apagando +3 a 6 (essa lê o estado do clima da Atmosfera).
- O terror, em resumo. Hoje a tocha posta funciona como um interruptor de segurança: o jogador põe e fica a salvo de tudo o que é encenado, e o dono sentiu isso.
  - O relógio transforma a luz em contagem regressiva: o pavor de ver a luz morrer, como no Darkwood e no Don't Starve da pesquisa do terror.
  - A chuva cria a noite rara em que a luz de fora morre.
  - O toco queimado deixa o rastro de onde o jogador esteve.
  - A D4 faz da luz um compromisso, e a D5 dá o aviso e o círculo que encolhe.
  - A Q50 (b) quebra a crença "luz = segurança" pelo outro lado: a luz passa a MOSTRAR a criatura em vez de impedi-la. A melhor leitura da forma é a criatura preta contra o chão aceso pela tocha (21-as-criaturas.md:861).
  - Junto com o G4, a tocha que ficou para trás, a 24 a 64 blocos, vira o palco do vulto antes de apagar.
  - A lore ("muito sensível a calor e à luz", docs/lore/02-o-virus-noturno.md:30) segue honrada se ela não ficar na luz: olha, recua e vai para o escuro.
- O G4 leva o jogo ao Trailer 3 ("a criatura avança quando elas apagam": trailer-03-fora-das-cidades.md:85-86; a legenda pronta diz que a luz pode apagar, :477). Ele respeita o "ela nunca apaga nada" da Q12: quem apaga é o tempo e a chuva. A crítica do terror tinha proposto ela apagar as tochas a partir da N5, e o plano recusou (plano.md:1413); o G4 segue pelo caminho que o plano deixou aberto.
- Não é preciso lógica nova de "avançar quando apaga". Sem a luz, o caminho deixa de pagar, o freio some, e a encenação e a volta da terra passam a caber ali. O efeito é emergente.
- Uma medida que já existe mostra a força da luz: o jogador sintético com a tocha na mão e o fogo aos pés morreu em 0% das 104 caçadas (21-as-criaturas.md:2311; a política em GameTestsV5Calibracao.java:70).
- Uma observação fora deste item: o fim da caçada de ensino pela vista quebrada (MenteDaNoite.java:681) também contribuiu para o "só foge" da N1.
- A API do 1.20.1 foi conferida no código do jogo pelo lab/fonte_mc.py: TorchBlock, WallTorchBlock, RedstoneTorchBlock, Blocks, CampfireBlock, FireBlock, Level.isRainingAt, ServerLevel (o ciclo da chuva e o tickBlock, :707-711), SavedTick e LevelAccessor.scheduleTick, além do loot e da receita da tocha no jar. A tag do bloco no shader foi conferida no repositório (block.properties:106 e 127; item.properties:52).
- Nada foi escrito no repositório nem na instância. Os leitores do save (NBT, bioma e tochas postas) ficaram em C:/Users/pedro/AppData/Local/Temp/claude/2fdf3ebc2d030456/b17923b7-3d31-4f92-89a6-10f38094789e/scratchpad/escopo/G4-tochas/.

## S1 — a partida do dono (22/11/2026, 17:16 a 18:00): o log da instância e o mundo 'New World'

- **A confiança:** alta; **o custo:** 1 a 3 M eq, 0.5 a 1.5 h; **a frente:** P1: a instalação limpa (as partes D, E e F da seção 1 da lista-p1). Dá dados ao plano da Alpha: o começo (o tédio) e o mapa vazio.

### O que se vê

Lidos: o latest.log e o stdout-logs.txt da instância (os mesmos 615 eventos; o stdout acaba em '[EXIT] code=0'), o level.dat, o level.dat_old (o autosave das 17:58:25), o playerdata, as stats, as conquistas, o data/devilsden_*.dat e os 60 arquivos de região. Tudo copiado para o scratchpad e lido com Python -I.

1) A SESSÃO. O jogo abriu às 17:15:29. A tela da qualidade apareceu às 17:16:22 e o Mínimo foi escolhido às 17:16:28. Ele ficou ~6 min no menu. O mundo foi criado às 17:22:34 com semente ALEATÓRIA (-977011983113982915; não é a 20261003 nem a 20261122). Ficou no mundo das 17:23:04 às 18:00:15 (36 min 50 s, 44.190 tiques). Saiu normal: nenhuma exceção, nenhum crash-reports. Às 17:23:30 subiu a distância de visão de 6 para 32 (latest.log:207). Ligou o cheat pelo 'Abrir para LAN' (17:29:10) e usou /gamemode creative (17:29:15 e 17:58:23), /gamemode survival (17:33:14), /time set 1000 (17:58:57) e /weather clear (17:59:38).

2) AS NOITES: uma inteira e ~5 min de outra.
- N1: abriu às 17:33:10 (relógio 11706, 10 min depois de nascer). SOBREVIVIDA às 17:42:58, com 'Noite 1 sobrevivida — recorde: 1', presença 100% e a conquista (latest.log:470-473).
- N2: abriu às 17:53:10. Ele ficou nela no sobrevivência até 17:58:23. O /time set 1000 a fechou 'sem a borda (não conta)', com presença 50%, e voltou o relógio do dia 1 ao dia 0 ('salto', latest.log:625-627).
- Nenhuma morte: time_since_death = play_time; devilsden_noite.dat 'morreu 0'.

3) A CRIATURA. O diretor cumpriu o plano na hora.
N1 (o plano em latest.log:302):
- 17:33:15: o chamado.
- 17:34:03: a revelação a 37,1 blocos, contra o céu do crepúsculo, 'interior (corredor 7.0)'. Ficou à vista só 0,1 s e saiu andando.
- 17:34:15: o título Noite 1.
- 17:35:48: o alarme falso (a 1ª pista).
- 17:38:17: o sinal.
- 17:38:56: o vulto a 30,4 blocos (0,8 s à vista).
- 17:39:58: o aviso do ensino, com o Medo 0,85 por 20,3 s.
- A CAÇADA DE ENSINO:
  - 17:40:07: nasceu a 25 blocos, no chão mole;
  - 4 pistas;
  - 17:40:10: '[abrigo] sem brecha: sem ponto';
  - 17:40:12: o contato (< 16 blocos, 4 s depois de nascer);
  - 17:40:17: a saída de emergência;
  - 17:40:20: 'o fim do ensino: a vista quebrada'. Durou 13 s, contra os 23 s do plano.
- 17:42:24: o alarme falso de metal.
- Ele não viu a criatura da N1 pela conta do jogo: nenhuma linha 'memoria' na N1.
N2:
- 17:53:15: o chamado; 17:54:15: o título; 17:55:49: o alarme falso; 17:57:00: o sinal.
- 17:57:28: o vulto a 47,7 blocos, criatura nova (a 'memoria' a guardou). Ficou 12,1 s à vista, chegou a 8,8 blocos dele e se enterrou ali, à vista ('não saiu da vista a tempo').
- 17:58:35: outro vulto. Ele já voava no criativo e ficou a 161 blocos.
- A caçadora do plano, às 19400, não chegou.
Golpes:
- Ela não acertou NENHUM. O HurtByTimestamp do jogador está 0 no level.dat e no playerdata. O jogo o grava em qualquer golpe de ser vivo (LivingEntity.java:1120-1124 e 429-435; salvo em :688).
- Ele não a atordoou ('atordoado 0', nenhum 'atordoamento').
- Nenhuma morte de lado nenhum.

4) A TOCHA.
- O kit deu 4 tochas e 2 pães (latest.log:193).
- Ele pôs tocha 19 vezes e recolheu 15 (9 de chão e 6 de parede). Ficou sem tocha no inventário.
- As 4 ficaram no acampamento da N2: (-6088,65,939) e (-6081,65,936) no chão; (-6082,63,933) e (-6023,60,925) na parede, esta num barro que ele pôs.
- A luz de bloco nos pés dele (RegistroDaNoite.java:79-81: bloco/céu):
  - N1: 0 em 23 das 25 linhas; 12 só no aviso do ensino (17:39:58). Ao nascer o ensino, 9 s depois, estava em 0.
  - N2: 12 junto das tochas, das 17:55:49 às 17:57:28; os vultos vieram assim mesmo; depois 0, 9 e 10.
- O log não tem nenhum evento ligado à luz (brecha, contida, fogueira, escuridão).

5) ERROS E AVISOS. Nenhum ERROR.
- Os mods: 336 WARN 'Tried to load a block entity', todos em poste_de_madeira RETO (262) e cruzeta PONTA (74), em 12 rajadas. Mais 1 '[vento] o segmento cama_14 parou de tocar antes da hora' às 17:35:59, 8 s depois da troca do shader.
- De fora: 8 'Force-disabling mixin' do Sodium pelo Iris; 2 'Missing sound' da cabra e 1 'Sampler2' do jogo; 10 'Unable to resolve shader pack option menu element' e 8 'error' do pré-processador. O shader NÃO falhou: não aparece 'Failed to create shader rendering pipeline'.

6) MEMÓRIA E FPS: não aparecem.
- Ele não fez o F3 + L: nenhuma linha de profiling, nenhuma pasta debug/.
- A telemetria do jogo só tem world_loaded e world_unloaded (opt_in false).
- O servidor não deu nenhum 'Can't keep up' em 37 min, com 6.144 MB (-Xmx6144m, instance_audit.txt), a distância 32 e, desde 17:35:51, o shader no Médio.

7) O LOOT.
- O inventário no fim: 21 batatas, 1 batata venenosa, 1 maçã, 1 pão, 1 batata assada, 1 garrafa de mel, 1 balde de ÁGUA, 1 espada de pedra (dano 71 de 131), 3 gravetos, 8 barros, e a calça de couro vestida (dano 62 de 75).
- Ele comeu 14 batatas cruas, 9 algas secas, 4 biscoitos, 2 pães, 1 maçã e 1 batata assada. O peitoral e as botas de couro QUEBRARAM.
- De onde veio:
  - 19 veículos abertos (33 compartimentos: 10 porta-malas, 9 cabines, 7 porta-luvas, 6 caçambas e 1 carga), todos deixados vazios;
  - 47 lugares vasculhados (o anexo 'vasculhados'), que renderam pouco no chão: 2 biscoitos, até 3 batatas e 1 batata assada;
  - os 'guardados' abertos não dá para contar.
- As 32 batatas da mão às 17:33:40 vieram quase certo da carga do caminhão baú em (-4733,66,989), a única carga aberta.
- Só comida, espada, couro e um balde. Nenhum baú do jogo nem água no mundo gerado.

8) DO NASCER À 1ª CIDADE.
- O nascer: (-48.5, 79.0, 152.5), no leito seco (latest.log:192).
- A 1ª cidade é uma VILA, não uma metrópole: ~300 × 290 blocos e prédios até y ~95. A caixa vai de x -4960 a -4657 e de z 592 a 879; o centro fica em ~(-4810, 734).
- Em linha reta: 4.643 blocos até a borda e 4.797 até o centro.
- O tempo: ~10 min de relógio, das 17:23:04 a ~17:33:14.
  - ~6 min a pé para o oeste: (-278,75,-34) às ~17:24:31 (a areia que ele pôs) e (-780..-777,64,0) às ~17:27 (os 4 barros que pôs). Às ~17:29 estava a ≥ ~1,5 km do nascer (estimativa pela borda da geração).
  - Depois ~4 min voando no criativo, ~3,3 km.
- Sem o criativo, no passo dele, chegaria só pelas ~17:45, já dentro da N1.
- O que havia perto e ele não foi: uma ruína a ~160 blocos (OSO) e uma vila a ~300 (LSE).
- No total: 2,3 km no chão (andar 1,06, correr 1,21, agachado 0,04) e 7,5 km no ar (o voo e os 864 pulos); 234 m de queda; 30,6 de vida de dano já com a armadura.

9) AS PARTES DA LISTA-P1.
- D, só em parte:
  - o loot: sim;
  - a metrópole da semente 20261003, o eco, os 5 degraus com os fps, o F3 + L e o clima: não feitos. No clima, nenhum evento aconteceu (devilsden_clima.dat).
- E, quase toda:
  - o chamado ~1 min antes, o título, a revelação no crepúsculo, a caçada entre 3 e 6 min de noite e a 'Noite 1 sobrevivida': sim;
  - 'ela cai com a espada ou o fogo e volta': não houve;
  - a cama: ele usou uma cama da decoração, que só marca o renascer (UsoDaMobilia.java:107-121, o SpawnForced em (-4887,57,715)).
- F: não feita, só com 6 GB.
- P1-9 confere:
  - 'Loading 74 mods' com o devilsden e os 8 módulos;
  - as 5 linhas 'Applying default options' do YOSBR;
  - 'a entrega do shader: COPIADO';
  - '142 modelos de carro lidos';
  - nenhum erro de mixin.

### A causa

(a) OS 4,7 KM ATÉ A 1ª VILA.
- O nascer é o do jogo, no leito seco, e nada aponta para um povoado.
- O código põe vila em 75% das células de 2.048 blocos e ruína em 45% das de 640 (Povoados.java:96-101). Nesta semente o povoado mais perto estava a ~160 e a ~300 blocos, mas do lado oposto ao que ele tomou.
- Para o oeste, de x -512 a x -4.096 (4,4 km² gerados): nenhum chunk de asfalto e só 4 ruínas pequenas, de 1 a 3 chunks.
- O vazio foi o rumo, não a falta de povoados. Depois de ~6 min a pé, ele trocou para o criativo e voou.

(b) NENHUM GOLPE NA CAÇADA DE ENSINO.
- Ela nasceu na beira de um buraco de ~17 blocos de fundo (o chão a y 40-43 e a rua a 60-61, em volta de (-4921,777)).
- Ficou sem caminho até ele: '[abrigo] sem brecha: sem ponto', latest.log:462. Fez a saída de emergência: 'presa: se enterrou e saiu longe', AvisosDoAbrigo.java:35-36; latest.log:466.
- O ensino acabou pela vista quebrada, ≥ 4 s fora da vista a ≥ 12 blocos (MenteDaNoite.java:686-706), e não pelo último golpe (ContextoDaNoite.java:178-181).
- A prova de que nada o feriu: o HurtByTimestamp está 0 (LivingEntity.java:1120-1124, 429-435 e 688). O tipo 'devilsden_criaturas:criatura' não está no no_anger.

(c) O DANO E A ARMADURA QUEBRADA: hipótese forte, por eliminação.
- As únicas fontes de dano dos mods são a chuva ácida e o golpe dela (o grep de '.hurt(').
- A chuva ácida dá 1 de dano a cada 40 tiques a quem está fora de teto no leito seco e na floresta morta (ChuvaAcida.java:38-39, 65 e 69). O tipo dela não pula a armadura (DamageTypeTagsProvider.java:19-39), e cada golpe gasta 1 de cada peça (Inventory.java:496-510). A queda pula a armadura (:30) e não a gasta.
- O autosave das 17:58:25 tem raining 1, thundering 1 e rainTime 17.799. Pelo RAIN_DURATION de 12.000 a 24.000 (ServerLevel.java:167), a chuva começou entre ~17:53:15 e 17:58:25, na N2, no leito seco do acampamento das tochas.
- O couro do loot já vem gasto (a calça com 62 de 75).

(d) OS AVISOS.
- Os 336 do bloco são o ruído já investigado: o RETO e a PONTA não criam o BE (docs/arquitetura/18-a-energia.md:76).
- Os do shader vêm do Photon cru (docs/arquitetura/24-os-graficos.md:519-521).
- O da cabra e o do Sampler2 são do jogo: saem iguais no lab/mod-teste/run/logs/latest.log:93-94 e 106, sem os nossos mods.
- O do vento é a guarda que recomeça o segmento (MotorDoVento.java:429-442).

(e) O SHADER LIGADO COM O 'MÍNIMO' GUARDADO.
- Ele ligou o shader pelo menu do próprio Iris: 17:35:30 no perfil ALTO e 17:35:51 no MEDIO (latest.log:383-419).
- Não usou a nossa tela, que grava o graficos.json e escreve 'o degrau X aplicado' (AplicaDegrau.java:121-125). O graficos.json ficou 'minimo, 17:16'.

### O conserto proposto

Este item é a leitura da partida: não há código a consertar por ele.

PROPOSTA 1: registrar os dados, sem build (1 a 3 M eq):
- uma nota ⚑ na seção 1 da docs/design/estudos/alpha-jogavel/lista-p1.md, com o que esta partida cobriu das partes D, E e F e o que falta (a metrópole, o eco, os 5 degraus com os fps, o F3 + L, o clima, e o 4 e 8 GB);
- o registro da partida no guia-para-jogar.md ('O registro da instalação limpa');
- um fato na memória (andamento-da-alpha), mais o backup_memoria e o t_docs.
- Se o integrador quiser, um doc curto em docs/design/estudos/alpha-jogavel/ com a linha do tempo e o mapa (o png do scratchpad).

PROPOSTA 2: para o plano. São itens à parte, e o dono decide.
- (a) O começo:
  - nascer à vista de um povoado: o ponto de nascer escolhido pela conta pura dos Povoados (Povoados.nosPerto e metropolePerto), a ≤ ~300 a 500 blocos da borda da vila ou metrópole mais perta e fora dos vulcões (~20 a 40 M eq, 3 a 6 h, com GameTest e revisão);
  - ou uma pista do rumo no kit ou no chamado;
  - ou deixar como está.
- (b) A frente da criatura confere se o ensino pode nascer na beira de um buraco sem caminho até o jogador. Aqui acabou em 13 s, sem golpe. Se for defeito, ~5 a 15 M eq.
- (c) A frente G decide se a nossa tela deve ler o shader que o jogador ligou pelo menu do Iris.

### As digitais

Não. O registro mexe só em documentos e na memória. As propostas também não mexem na geração: o ponto de nascer e o kit não mudam o que os chunks geram. Se forem feitas, isso se confere no build.

### Os riscos

Três pontos são estimativa; o resto vem direto do log e do save.
- O trecho a pé antes do voo (~1,5 km às ~17:29):
  - sai da borda da geração, que é o LastUpdate dos chunks recém-gerados, com a distância 32, e da conta da fome;
  - o InhabitedTime não serve de caminho completo: ele não marca o chunk (ChunkAccess.java:365-367), e o jogo só grava o chunk que mudou (ChunkMap.java:810). O azul do mapa é uma amostra.
- A causa do dano e da armadura quebrada, a chuva ácida, é por eliminação.
- Os móveis 'guardados' abertos não se contam: o aberto e esvaziado e o vazio de nascença gravam igual, Items [] (LootNosMoveis.java:269-276). A razão com tabela na vila 1 (32%) fica perto da vila não visitada (35%), então foram poucos.
- 'Ele não foi à vila nem à ruína perto do nascer' se apoia em quatro coisas: nenhuma marca de vasculhado ou bloco posto ali; o guardado da ruína ainda com a tabela; nenhum item de loot antes das 17:33:19; o rumo dos blocos que ele pôs.
- O dono não seguiu o roteiro da lista-p1: semente, /tp, degraus, F3 + L, clima e 4/8 GB. Esta partida não fecha D nem F.

### As decisões do dono

- Se esta partida vale como as partes D e E da instalação limpa (cobriu a noite e o loot) ou se ele refaz o que faltou: a metrópole da semente 20261003, o eco, os 5 degraus com os fps, o F3 + L e o clima. A parte F (4 e 8 GB) não foi feita: se a RAM recomendada (P1-10) fica nos 6 GB que rodaram 37 min sem travar, ou se ele mede as 3.
- O começo: aceitar que o jogador pode cair a ~4,7 km do 1º povoado no rumo que escolher (nesta semente havia ruína a ~160 e vila a ~300 blocos, do outro lado) ou pedir uma ajuda (PROPOSTA: nascer à vista de um povoado, ou uma pista do rumo no kit ou no chamado).
- As respostas da parte G, que o log não tem: o medo, o tédio e a frustração de 1 a 5, se ouviu o eco, os fps, e se viu a criatura (pela conta do jogo, só a viu na N2).
- Se o ensino nascer na beira de um buraco sem caminho e acabar em 13 s sem golpe é aceitável ou vira defeito para a frente da criatura.
- Se a nossa tela 'Graphics Quality' deve refletir o shader ligado pelo menu do Iris (hoje o graficos.json diz Mínimo com o shader no Médio).

### Depende de

- As respostas do dono da parte G da lista-p1 (o medo, o tédio, a frustração, o eco, os fps), que nenhum log tem.
- Para fechar as partes D e F: outra sessão roteirizada do dono (a semente 20261003 com o /tp, os 5 degraus com o F3, o F3 + L, o /clima, e o perfil em 4.096 e 8.192 MB).

### Os arquivos

- `C:\Users\pedro\curseforge\minecraft\Instances\Devils Den teste 20261122\logs\latest.log (as linhas 192-193, 207, 227-230, 301-627, 675-691)`
- `C:\Users\pedro\curseforge\minecraft\Instances\Devils Den teste 20261122\logs\stdout-logs.txt`
- `C:\Users\pedro\curseforge\minecraft\Instances\Devils Den teste 20261122\saves\New World (level.dat, level.dat_old, playerdata, stats, advancements, data\devilsden_noite.dat, data\devilsden_clima.dat, region)`
- `C:\Users\pedro\curseforge\minecraft\Instances\Devils Den teste 20261122\options.txt, config\iris.properties, config\devilsden\graficos.json, shaderpacks\DevilsDenShaders.zip.txt, logs\instance_audit.txt`
- `mods/criaturas/src/main/java/com/devilsden/criaturas/noite/RegistroDaNoite.java:79-86`
- `mods/criaturas/src/main/java/com/devilsden/criaturas/noite/MenteDaNoite.java:686-706`
- `mods/criaturas/src/main/java/com/devilsden/criaturas/noite/ContextoDaNoite.java:160-181`
- `mods/criaturas/src/main/java/com/devilsden/criaturas/noite/PlanoDaNoite.java:398-413`
- `mods/criaturas/src/main/java/com/devilsden/criaturas/entidade/CriaturaDoVirus.java:633-657`
- `mods/criaturas/src/main/java/com/devilsden/criaturas/goals/abrigo/AvisosDoAbrigo.java:35-36`
- `mods/criaturas/src/main/java/com/devilsden/criaturas/goals/abrigo/MarcaDoPosto.java:20-39`
- `mods/atmosfera/src/main/java/com/devilsden/atmosfera/chuva/ChuvaAcida.java:38-39,65,69`
- `mods/atmosfera/src/client/java/com/devilsden/atmosfera/client/vento/MotorDoVento.java:429-442`
- `mods/ruinas/src/main/java/com/devilsden/ruinas/loot/Vasculhar.java:121`
- `mods/decoracao/src/main/java/com/devilsden/decoracao/GuardaDaMobilia.java:89`
- `mods/decoracao/src/main/java/com/devilsden/decoracao/LootNosMoveis.java:269-276`
- `mods/carros/src/main/java/com/devilsden/carros/loot/LootDoVeiculo.java:38-39`
- `mods/decoracao/src/main/java/com/devilsden/decoracao/bloco/UsoDaMobilia.java:107-121`
- `mods/ruinas/src/main/java/com/devilsden/ruinas/povoado/Povoados.java:96-101`
- `mods/graficos/src/client/java/com/devilsden/graficos/client/AplicaDegrau.java:121-125`
- `o jogo (python lab/fonte_mc.py): LivingEntity.java:429-435,618-621,688,1099-1124; ChunkAccess.java:365-367; ChunkMap.java:810,1016-1023; Inventory.java:496-510; DamageTypeTagsProvider.java:19-39; ServerLevel.java:166-167`
- `docs/arquitetura/18-a-energia.md:76`
- `docs/arquitetura/24-os-graficos.md:519-521`
- `docs/design/estudos/alpha-jogavel/lista-p1.md (seção 1)`
- `docs/design/estudos/alpha-jogavel/guia-para-jogar.md`
- `C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\S1\mapa_da_partida.png`
- `C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\S1\copia\logs\latest.log.utf8.txt`
- `C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\S1\scripts\ (nbt.py, varre.py, varredura.pkl e as análises)`

### As notas

A LINHA DO TEMPO (o relógio da máquina):
- 17:23:04: nasceu, com o kit.
- 17:24:31: pegou a areia queimada e a pôs em (-278,75,-34).
- 17:25:36: comeu um pão.
- 17:26:11: pegou o barro; pôs 4 em (-780..-777,64,0) às ~17:27.
- 17:28:35: os gravetos.
- 17:29:15: criativo.
- 17:30:43 e 17:31:36: prints em voo. Um mostra um torrão de terra flutuando no céu; o outro, a casa de uma ruína encaixada num pináculo de rocha (provavelmente a ruína de (-3037,899)).
- 17:33:14: voltou ao sobrevivência, na rodovia ao sul da vila.
- 17:33:19: as batatas.
- 17:33:40: o print com 18/20 de vida, 16/20 de fome, 4 tochas, 3 gravetos e 32 batatas.
- 17:38:26 e 17:42:09: prints da N1, uma cadeira de escritório por dentro e um carro enferrujado na rua.
- No dia 2 (17:43 a 17:53), ele andou para o oeste pela rodovia abrindo veículos (de x -5001 a -5837).
- No fim, voou até a 2ª vila, em ~(-6714,1104), e saiu em (-6694.5,101.8,1007.5).

O MAPA VAZIO EM NÚMEROS:
- 37.212 chunks inteiros gerados, 9,5 km² (a distância 32 gerou um corredor de ~1 km em volta do caminho).
- A vila perto do nascer foi cortada pela borda do gerado em x 303.

OUTRAS COISAS VISTAS (fora do item; para o integrador):
- O volume geral em 27% e a música em 0. A língua ficou em inglês, em tela cheia, com 120 fps e vsync.
- O 'salto' do /time set 1000: o devilsden_noite.dat ficou com degrau 2, recorde 1, noites contadas 1 e ensino_feito 0.
- O renascer forçado ficou ao lado de uma cama da decoração, em (-4887,57,715).
- 66 cascalhos foram gravados no meio da queda (Time 0) em 4 lugares, perto de (-4670,53,508), (-4500,56,803), (-4483,56,827) e (20,58,321): cascalho do terreno sobre o vazio, nas bordas.
- Na N1, a criatura nasceu e o [abrigo] diz 'a 0.0 blocos de onde acha que ele está' (latest.log:462). Vale a frente da criatura olhar.

OS ARQUIVOS DO SCRATCHPAD:
- o mapa anotado: C:\Users\pedro\AppData\Local\Temp\claude\2fdf3ebc2d030456\b17923b7-3d31-4f92-89a6-10f38094789e\scratchpad\escopo\S1\mapa_da_partida.png
- a cópia do mundo e dos logs: ...\scratchpad\escopo\S1\copia\
- os prints reduzidos: ...\scratchpad\escopo\S1\prints\
- os scripts (o leitor de NBT e as varreduras): ...\scratchpad\escopo\S1\scripts\

Nada foi escrito no repositório nem na instância. O lab/fonte_mc.py só foi usado para ler o código do jogo.

## O total

146 a 301 M eq; 45.0 a 84.5 h de agente (somados os 10 itens, sem a integração).
