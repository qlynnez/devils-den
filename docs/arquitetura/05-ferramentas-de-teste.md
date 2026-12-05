---
title: As ferramentas de teste (devilsden_dev) — como o agente "vê" o mundo
atualizado: 05/12/2026
cobre: mods/dev (ExecutorRoteiro, Roteiro, TarefaMapa, AmostraBiomas, MapaPovoados, MalhaFerroviaria, MapaPlanta, Cores, ComandosDev, ComandosLoot, ComandosCarros, ComandosRuas, ComandosFerrovia, VitrineDaFerrovia, IrNaFerrovia, CargaNaFerrovia, TrensNaFerrovia, ComandosCancela, IrNoMetro, IrNoAeroporto, AeroportosNoMapa, VitrineDosPostes, VitrineDosAvioes e o teste VitrineDosAvioesTest; desde 08/10/2026, IrNoAviao; desde 09/10/2026, IrNaQueda e IrNaPista; desde 10/10/2026, IrNaQuedaDaMetropole e, na parte e do M4A2h, o passo chave do roteiro, ChaveDoRoteiro e os testes IrNaQuedaDaMetropoleTest e ChaveDoRoteiroTest; desde 15/10/2026, VitrineMilitar; desde 16/10/2026, IrNaIndustria, IrNaPolicia e IrNaBase; desde 16/10/2026, IrNoComercio; desde 17/10/2026, a atualização de variação: IrNaColeta, IrNoAterroSanitario, IrNaEnergia, o foco do IrNaDecoracao e as variações, a coleta e a roda de avião do IrNasPecas), os roteiros em mods/dev/roteiros/ e as saídas em C:\Users\pedro\.devilsden-build\run\; desde 17/10/2026, o medidor de repetição da atualização de variação (o pacote variedade: Caminhadas, Assinaturas, Fonte, Fontes, Medicao e Relatorio; o ComandosVariedade e o teste VariedadeTest; o roteiro variacao-pente-fino.txt); desde 25/10/2026, o conserto da onda 1 da decoração parte 3 (as buscas do IrNaDecoracao, do IrNaCidade, do IrNosVeiculos, do IrNaMineradora e do IrNaDecoracaoDeFora; o teste ConsertoDaOnda1Test; o roteiro d3-conserto.txt); desde 30/10/2026, a frente 2B da decoração parte 3 (IrNaCampanha, VitrineDaCampanha e VitrineDosFios; o teste CampanhaNasBuscasTest; o roteiro d3-2b.txt); desde 30/10/2026, a frente 2R da decoração parte 3 (IrNaRua2R; o teste Rua2RNasBuscasTest; o roteiro d3-2r.txt); desde 30/10/2026, a frente 2C da decoração parte 3 (IrNosVeiculos2C; o teste Veiculos2CNasBuscasTest; o roteiro d3-2c.txt); desde 31/10/2026, a frente 2S da decoração parte 3 (IrNaSaude2S; o teste Saude2SNasBuscasTest; os roteiros d3-2s.txt a d3-2s-f.txt); desde 31/10/2026, a frente 2A da decoração parte 3 (IrNosPublicos2A; o teste Publicos2ANasBuscasTest; os roteiros d3-2a.txt, d3-2a-b.txt e d3-2a-c.txt); desde 31/10/2026, a frente 3R da decoração parte 3 (IrNaRua3R e VitrineDa3R; o teste Rua3RNasBuscasTest; os roteiros d3-3r.txt a d3-3r_e.txt); desde 05/11/2026, o /dd decoracao3i (IrNa3I, VitrineDa3I), o Decoracao3INasBuscasTest e os roteiros d3-3i a d3-3i_j; desde 06/11/2026, o /dd decoracao3d (IrNa3D, VitrineDa3D), o Decoracao3DNasBuscasTest e os roteiros d3-3d a d3-3d_h; desde 06/11/2026, o /dd veiculos4c (IrNosVeiculos4C, VitrineDa4C: a vitrine de 39 itens e o onde), o Veiculos4CNasBuscasTest e os roteiros d3-4c a d3-4c_g; desde 10/11/2026, o /dd decoracao4a (IrNa4A, VitrineDa4A: a vitrine de 22 fileiras), o Decoracao4ANasBuscasTest e os roteiros d3-4a a d3-4a_l; desde 13/11/2026, o /dd decoracao4s (IrNa4S, VitrineDa4S: a vitrine de 34 fileiras), o Decoracao4SNasBuscasTest e os roteiros d3-4s a d3-4s_g; desde 19/11/2026, a E1 da Alpha: os passos medir_fps, brilho, sobrevivencia, limite, andar, correr e olhar (o Roteiro e o ExecutorRoteiro, com o MedidorDeQuadros, a EntradaDoRoteiro, o Quadros e o Rumo), o jogador de teste (/dd teste jogador: o JogadorDeTeste) e os ganchos da E1 no cliente (o GanchosDaE1, chamado por uma linha do DevilsDenDevClient) e os roteiros e1-ensaio, e1-ensaio-b, e1-ensaio-limite e e1-fps-base; desde 20/11/2026, o pacote 2 da E1: os passos gravar, gravar_som e volume (o Gravador, o GravadorDeSom, o TrechoDeSom, o SomDoJogo, o FundoDaCaptura e o InterfaceEscondida, no cliente; o Wav e a Captura, no comum), o WAV do jogo pelo escritor wave do OpenAL Soft (o som_wav.sh do integrador), o lab/captura.py e o lab/analisa_som.py, a estação em lote (o estacao.py do integrador) e o roteiro e1p2-ensaio; desde 28/11/2026, o /dd aguas da B4 da rota nova (ComandosAguas e MapaAguas) e os roteiros rota-b4-antes, rota-b4 e rota-b4-controle; desde 28/11/2026, os roteiros rota-ar0b e rota-ar0b-dono da AR0b da rota nova (a área grande do /dd biomas em ladrilhos); desde 02/12/2026, o Topo do Nether, etapa 2: o ComandosNether (/dd nether contagem, encher, limpar, drops, mortes, fogo, pausar e ir_longe), os GameTestsE2 e os roteiros topo-nether-e2; desde 02/12/2026, a etapa 3: o passo usar, o ComandosLampiao (/dd lampiao), os GameTestsE3 e os roteiros topo-nether-e3; desde 02/12/2026, a etapa 4: o ComandosNoiteDoNether (/dd nether noite estado, relogio e despawn), os GameTestsE4 e os roteiros topo-nether-e4; desde 03/12/2026, a etapa 5: o ComandosPortal (/dd portal dar, quadro, estado e forcar), os passos tela e fechar_tela, os GameTestsE5 e os roteiros topo-nether-e5; desde 04/12/2026, as criaturas novas (a base): o ComandosNovas (/dd novas estado, acordar, petrificar e olhar), as VitrineDoDragao, VitrineDaGargula e VitrineDoAnjo (vazias), o dragao no /dd nether encher e os GameTestsNovasBase, GameTestsDragao, GameTestsGargula e GameTestsAnjo; desde 05/12/2026, a integração das criaturas novas: o /dd dragao pular (VitrineDoDragao), o /dd novas ir_anjo (IrNoAnjo) e os roteiros novo-*; desde 28/11/2026, a memória dos testes da B1 da rota nova (como achar quem segura um executor: o log do GC, o JFR dos objetos velhos e o histograma; o executor do Carros de 3.072 MB) e os guardados por bytes (o GuardadoPorBytes, os pesos medidos e os orçamentos)
---

# Ferramentas de teste

## O que é

O mod `devilsden_dev` faz o jogo de teste **rodar sozinho**: cria um mundo com semente fixa, gera
uma área, salva um **mapa visto de cima** e uma **contagem** em números, tira **fotos** e fecha.
O agente lê as imagens e os números; o dono aprova pelas fotos. O mod nunca entra no pack.

## Como funciona

### Uma rodada, passo a passo
1. Copiar um roteiro de `mods/dev/roteiros/` para `C:\Users\pedro\.devilsden-build\run\roteiro.txt`.
2. Na pasta `mods/`: gradlew.bat :dev:runClient.
3. O jogo abre (⚠ **na tela do dono**), roda os passos e fecha sozinho. O teclado e o mouse do dono
   não chegam ao jogo enquanto o roteiro roda.
4. O roteiro vira `roteiro.feito.txt`: abrir o jogo de novo à mão não repete nada.

### Os passos do roteiro (um por linha, # comenta)

| passo | faz |
|---|---|
| mundo NOME SEMENTE [DIFICULDADE] | cria o mundo, ou abre se já existir, e espera carregar. A DIFICULDADE (desde a J1, 26/11/2026: `pacifico`, `facil`, `normal`, `dificil` ou `hardcore`; o hardcore é a Sobrevivência no Difícil com o hardcore) escolhe onde se nasce ([[06-o-chao-do-mundo]], "Onde o jogador nasce"). Sem ela, o mundo de antes (o Criativo no Normal) pede o nascer do jogo, perto da origem (a `ChaveDoRoteiro`, no LOAD do mundo principal): os roteiros de antes não mudam de lugar. Depois que o mundo abre, o log do roteiro traz a linha `[nascer]` e o bloco onde o jogador entrou |
| esperar TICKS | espera (20 ticks = 1 s) |
| comando TEXTO | roda um comando sem a barra (time set noon, dd mapa 256 m0…) |
| aguardar_arquivo CAMINHO TICKS | espera um arquivo aparecer (o PRONTO do mapa) |
| foto NOME | foto sem a interface, em screenshots/NOME.png |
| sincronizar TICKS | espera o servidor terminar todos os comandos já enviados (no máximo TICKS) |
| distancia CHUNKS | a distância de visão do jogo (2 a 32). Foto de longe pede 32; volte a 12 antes de sair |
| chave NOME | (desde o M4A2h-e, 10/10/2026) liga uma chave do mundo de teste NOVO; vem ANTES do `mundo` (o `Roteiro` recusa a chave depois dele, sem ele ou com o nome errado). Hoje há uma: `queda_em_toda_metropole` (abaixo) |
| sair | fecha o mundo e o jogo |
| entregar | (desde 19/10/2026) termina o roteiro SEM fechar o jogo: o teclado e o mouse voltam ao dono, e o roteiro vira `roteiro.feito.txt`. Desde 21/11/2026 (a revisão independente da Alpha), desliga o jogador de teste como o `sair` (ligado, ele seguia tomando o teclado do dono) e confere no log, 2 s depois, que a entrada do jogador é o teclado do dono (o `KeyboardInput`); o brilho e os volumes ficam como o roteiro pôs (a noite do dono entrega com o `brilho 0.5` de propósito). É a rodada de jogo à mão: o `mods/dev/roteiros/jogar-a-mao.txt` cria um mundo novo, leva o jogador voando ao centro da metrópole mais perto (`dd metropole ir rotatoria 0 cima 0 6`) e entrega; o dono clica na janela para o mouse voltar a girar a câmera |
| titulo | (desde a revisão da B1, 29/11/2026) salva e sai para o título sem fechar o jogo, como o botão "Salvar e sair": o servidor integrado para (o SERVER_STOPPED) e o "mundo" seguinte cria ou abre outro mundo na mesma JVM. Vem depois de um "mundo" |
| histograma NOME | (desde a revisão da B1) o histograma das classes da JVM inteira, depois de um GC completo (o mesmo do `jcmd GC.class_histogram`), em `saida/NOME.txt`; no `roteiro.log`, os vivos do `Rodovias`, dos `Povoados`, do `IndustriasDoMundo`, do `ServerLevel` e do `IntegratedServer` (o roteiro `b1-mundos`: o mundo de antes preso ao trocar de mundo) |
| ceu NOME | (desde 02/12/2026, o Topo do Nether, etapa 1) uma linha em `saida/NOME.txt` com os números do céu e do ciclo agora (a 1ª linha do arquivo é o cabeçalho). Do cliente: o `dayTime`, o `tod` (`getTimeOfDay`), a claridade (`getSkyDarken`), a cor do céu na câmera (`getSkyColor` × 255), a cor da neblina depois do `FogRenderer` (`RenderSystem.getShaderFogColor` × 255), as estrelas, o brilho do nascer (`nulo` ou `cor`), a altura das nuvens, o tipo da dimensão e o bioma nos olhos. Do servidor integrado: o escuro inteiro (`getSkyDarken`), o `isDay` e a luz do céu no bloco dos pés; e a chuva e a trovoada. Vem depois de um "mundo". Os roteiros `topo-nether-e1`, `-shader`, `-luz`, e desde a revisão de 02/12/2026 o `-antigo` (o save `antigo_overworld`, um mundo do tipo `minecraft:overworld`, sem `teste_` para o `rodada_em.sh` não apagar) e o `-degraus` (a rua nos degraus BAIXO, MÉDIO e ULTRA e o céu com a cegueira e a escuridão) ([[07-a-atmosfera]], [[24-os-graficos]]) |

**A chave da queda em toda metrópole** (o passo `chave queda_em_toda_metropole`; o plano do M4A2h, 5.6, com a crítica, 9; a chave é das
Ruínas, [[08-cidades-e-estradas]], "A queda de avião dentro da metrópole"): liga a `ChaveDaQuedaNaMetropole`, salva no mundo, e toda
metrópole dele ganha a queda de avião (o mundo da variedade; o do pack nunca a liga, e o mod dev nunca entra no pack). Como vai:
1. o executor PEDE (o `ChaveDoRoteiro`, no mod dev) antes de criar o mundo;
2. o `ServerWorldEvents.LOAD` do mundo principal LIGA (o `ChaveDaQuedaNaMetropole.ligar`: só no mundo novo, antes de qualquer chunk;
   recusa o mundo com a marca do nascimento do Rodovias, o level.dat já inicializado e o Rodovias vivo na sessão);
3. o `SERVER_STARTED` CONFERE a chave que o Rodovias do mundo leu (o `regrasDaQueda`);
4. o executor, com o mundo aberto, escreve no `roteiro.log` "ligada no mundo novo", "já estava ligada" (o mundo da chave reaberto: o
   ligar recusa e a chave salva vale; é a conferência do jogo que a parte a deixou para cá) ou "RECUSADA" (o mundo velho sem a chave), e
   aí o roteiro PARA (as fotos da variedade sairiam de cidades sem a queda): apague o mundo ou troque o nome no passo `mundo`.

### Os comandos do jogo
- `/dd mapa RAIO NOME`: gera o quadrado em volta de quem chamou, até 40 ms por tick, e salva em
  `saida/NOME/`:
  - `mapa_blocos.png`, com a cor de mapa de cada bloco e o relevo sombreado;
  - `mapa_biomas.png`, com a legenda e a porcentagem de área. Os nossos biomas têm cor fixa (ver
    Cores);
  - `mapa_altura.png`, em tons de cinza;
  - `contagem.json`: blocos de água e de lava, todos os blocos, o bloco do topo, os biomas, o
    histograma de alturas e os mobs da área;
  - `PRONTO`, sempre por último.
- `/dd ir X Z ALTURA YAW PITCH`: voa até a posição, ALTURA blocos acima do chão, olhando para onde
  pedir. Serve para posicionar a câmera das fotos.
- `/dd ir_bioma BIOMA ALTURA YAW PITCH`: acha o bioma mais perto (a mesma busca do /locate biome) e
  anda mais 48 blocos para dentro dele, para a foto não sair na borda. Mesmo assim, a câmera olhando
  para o horizonte pega os vizinhos. Para o bioma ocupar o quadro, use ALTURA 45 e PITCH 50.
  ⚠ A busca parte de onde o jogador está, e cada mundo novo nasce num ponto um pouco diferente.
  Para comparar antes e depois, use `/dd ir` com as coordenadas que a rodada anterior escreveu no
  log ("[dd] em BIOMA (x, z)").
- `/dd biomas RAIO PASSO NOME`: amostra os biomas num quadrado enorme **sem gerar terreno** e salva
  em `saida/NOME/`:
  - `biomas_amplo.png`, um pixel por amostra, com legenda, área e distância até o mais perto;
  - `biomas_amplo.json`;
  - `clima_amplo.csv`, o clima cru de cada ponto, que é o que calibra os biomas (python
    lab/gera_terra.py --calibrar).
  16×16 km a cada 32 blocos (262 mil pontos) leva cerca de 4 s. Medido de novo em 28/11/2026 (a AR0b, o código do main `6d366aba`):
  1,05 milhão de pontos de 20 a 33 s, de ~19 a ~32 µs por ponto, com a máquina dividida com outras frentes (65 mil pontos: 2,0 e
  1,7 s).
  - ⚠ O centro da amostra é quem chamou, e o centro do PNG leva um marcador branco de 5 × 5 pontos (não é bioma).
  - ⚠ O CSV tem ~50 bytes por ponto, montado num `StringBuilder` só: 16,8 milhões de pontos (o raio 16.384 a cada 8) dariam ~0,9 GB, e
    o pico de ~3 GB na memória do jogo. Para a área grande com o passo fino, ladrilhos pelo `execute positioned` (os roteiros rota-ar0b,
    abaixo).

### Os roteiros prontos (mods/dev/roteiros/)

| roteiro | para quê |
|---|---|
| m0-prova-das-ferramentas.txt | mundo comum: prova que as ferramentas funcionam |
| m1a-terreno-e-biomas.txt | primeira olhada no terreno e nos biomas |
| biomas-amplo.txt | só a amostra de 16×16 km, para calibrar |
| m1b-blocos-e-arvores.txt | biomas calibrados, blocos novos, árvores e vitrine |
| m1c-fechamento.txt | fotos de cada bioma do alto e na altura dos olhos, e a vitrine no chão |
| m1d-refinamentos.txt | líquidos, leito seco destruído, rocha destruída; vitrine com os baldes e as poças |
| m1e-ajustes.txt | biomas com 1/3 do tamanho; fotos das poças raras, com `sincronizar` |
| m1f-leito-seco.txt | espinho de rocha e cratera postos na frente da câmera com `/dd colocar` |
| m1g-ermo-sem-lajotas.txt | o ermo sem a Pedra Lisa: fotos com `/dd ir` no ponto exato das do M1e (antes e depois), e o mapa que mede a mistura |
| m1h-vulcao.txt | o bioma vulcânico: biomas em 32×32 km, mapa de 1,2 km do vulcão (minérios, crateras), fotos de longe, da caldeira, de uma cratera, de erupções e do fogo verde de dia e de noite |
| m1h-erupcao.txt | só as erupções (cratera e caldeira), no mundo do m1h-vulcao |
| m1h-lava-some.txt | a lava passageira em volta de uma cratera, logo depois da erupção e 5 min depois |
| m2-atmosfera.txt | o M2 inteiro, medido e fotografado: o portal que não acende, a neblina em quatro horas, a chuva ácida, as tempestades (fora e debaixo de teto), os raios secos, o terremoto e a grande erupção |
| m2-chuva.txt | só a chuva ácida, medida em posições fixas: plantação de 17×17 e piscina de 15 blocos a céu aberto, antes e depois de 4 min |
| m2-ajustes.txt | os ajustes do dono no M2: o céu fechado dos raios secos e a tempestade vista de dentro da caixa de vidro |
| m3a-estradas.txt | o M3a: o mapa dos povoados em 32×32 km, a estrada em cada bioma, ponte, corte, trecho destruído e coberto, de cima e no centro de uma vila |
| m3a-postes.txt | um poste inteiro de perto (`/dd ir_bloco` na luminária), no mundo do m3a-estradas |
| m3b-vilas.txt | o M3b: a planta da vila mais perto, a vila de cima e de lado, as ruas com calçada, o mapa da vila com a contagem e ruínas soltas |
| m3c1-predios.txt | o M3c1: a mesma vila, as casas e os sobrados de perto, por fora e por dentro (com a escada), um esqueleto com as vigas, uma rua e uma ruína |
| m3c2-estabelecimentos.txt | o M3c2: a lista dos estabelecimentos em volta da mesma vila, a vila de cima e de lado, cada tipo de estabelecimento na quina (o mais perto, mesmo longe), o shopping por dentro, a escola por trás (a quadra) e as bombas do posto |
| m3c2-retoques.txt | quatro fotos do M3c2 refeitas num mundo novo: a quadra coberta na altura dos olhos, uma conveniência (indo antes para perto dela com `/dd ir`), o galpão de frente e o shopping por dentro |
| m3d-loot.txt | o M3d: o sorteio de todas as tabelas (2.000 vezes cada) e a contagem dos guardados em volta da vila e da metrópole; em cada tipo de prédio, o guardado mais baixo visto de perto e aberto (a tela do baú com o loot), com a visão noturna |
| m4a-carros.txt | o M4a, no mundo teste_m4b (a vila e a metrópole por coordenada): a contagem dos carros em volta da vila e da metrópole e cada carro de perto: o engarrafamento, os quatro tipos, o capotado, a porta e o porta-malas abertos, os aros, o sem rodas, o batido, o da subida, a rua, o posto, a avenida, a rua da metrópole e o estacionamento |
| m4a-ajuste.txt | o ajuste do M4a inteiro, num mundo NOVO (teste_m4d): as fotos do m4a-ruas (o mobiliário) e as dos veículos: o batido torto na subida e o de lado, os tipos novos (o ônibus, o escolar, a polícia, a ambulância, o bombeiro, a picape dupla, os quatro caminhões, a moto e a bicicleta), os amassados (a frente na parede, na quina e na parede torta, a traseira, o engavetado, o teto, o lado, o raspado), as poses (capotado, de lado, na diagonal) e uma rua de cima; antes, as contagens em `saida/m4a_ajuste_carros_*` |
| m4a-ajuste-retoques.txt | os retoques do m4a-ajuste, num mundo NOVO (teste_m4e): o cruzamento, a PARE com e sem a palavra lado a lado, o segundo abrigo, a PARE do fim da rodovia, a placa da vila, a subida, as formas dos amassados, de lado e na diagonal, o veículo na frente do prédio e a viatura |
| m4a-ruas.txt | o ajuste do M4a, as ruas, num mundo NOVO (teste_m4c: o mobiliário só nasce no chunk gerado depois do mod; a vila e a metrópole do m4a-carros, por coordenada): a contagem do mobiliário em volta da metrópole e da vila; um cruzamento com semáforo de cima e de lado; o semáforo com braço, o torto, o amassado, o caído e o só estrutura; a faixa de pedestre; a PARE, e a PARE com a palavra ao lado (`/dd comparar_pare`); a de pedestres; dois abrigos de ônibus; a PARE onde a rodovia acaba na metrópole; a placa de ônibus da vila e a de atenção na rodovia |
| m4a-placas.txt | as placas depois das respostas do dono de 07/10/2026, num mundo NOVO (teste_m4f): a PARE do mundo com STOP (duas), a PARE com STOP ao lado da sem palavra e o mostruário da ferrugem de cada tipo de placa (`/dd placas`), no alto |
| m3c3-ajustes.txt | o ajuste do dono no M3c3: a mesma metrópole num mundo novo, de longe e de lado, cinco prédios desabados de um lado (de cima, na quina e o monte visto da rua), duas torres e as torres perto do centro, para ver o aço em qualquer andar |
| m4a2a-fatia.txt | o M4A2a, a fatia vertical dos aviões (num mundo NOVO, teste_m4p): a vitrine do jato_medio (`/dd aviao vitrine`) e as fotos a 10, 40 e 120 m de dia e no fim da tarde: o médio de 3/4, a porta com o caminhão da escada, a cena 1 e a 2 de perto e lado a lado (o "par"), de frente, de trás e de cima, o curto, o longo, o de nariz no chão, o partido, o destroçado e o queimado, e a junta a 150 e a 250 m (a crítica do M4A2, 13). Fotografado em 08/10/2026 (`docs/design/fotos/m4a2a/`), com o desgaste de antes e a cena 2 no casco em degraus; desde o desgaste refeito, a cena 2 é a ferrugem muita (a foto `m4a2a_ferrugem_muita_10`) |
| m4a2a-ferrugem.txt | o desgaste refeito dos aviões (08/10/2026; o dono: "Mais fina e menos"), num mundo NOVO (teste_m4q): a pouca, a média e a muita do parado de perto e a 40 m, a média e a muita lado a lado a 60 e a 120 m, de cima (o óxido da asa), o partido e o destroçado (o destroço) e o queimado (a 40 m, a 10 m e, desde a revisão, de cima: a fuligem com a regra dela), e o fim da tarde ([[13-os-avioes]], "O desgaste"). Nada fotografado ainda |
| m4a2b-intermunicipal.txt | o M4A2b, o intermunicipal (08/10/2026), num mundo NOVO (teste_m4r): a vitrine `/dd aviao vitrine intermunicipal` (as 20 cenas do teco-teco, do bimotor e do turbo-hélice) e as fotos de perto, a 40 m e de cima, de dia e no fim da tarde: as pinturas particulares, a hélice inteira, torta e sem, a lona rasgada, a escada do turbo-hélice, o capotado e o pilonado ([[13-os-avioes]], "O intermunicipal"). Nada fotografado ainda |
| m4a2c-nacional.txt | o M4A2c, o nacional (08/10/2026), num mundo NOVO (teste_m4a2c): a vitrine `/dd aviao vitrine nacional` (as 8 cenas do jato regional, um esquema nacional em cada), os dois comprimentos lado a lado, a escada embutida de perto, os 8 esquemas a 40 m, a destruição e o fim da tarde ([[13-os-avioes]], "A família nacional"). Nada fotografado ainda |
| m4a2d-internacional.txt | o M4A2d, o internacional (08/10/2026), num mundo NOVO (teste_m4a2d): a vitrine `/dd aviao vitrine internacional` (as 8 cenas do jato largo, de 100 x 84 blocos), a regra da vizinha nas posições de 48 m, o médio e o longo, os 12 esquemas, a destruição, a 10, 40 e 120 m, a junta a 150 e a 250 m e o fim da tarde ([[13-os-avioes]], "O internacional"). Nada fotografado ainda |
| m4a2e-cenas.txt | o M4A2e2, os aviões nos aeroportos (08/10/2026), num mundo NOVO (teste_m4a2e): a contagem (`/dd aviao contar`) antes e no fim, e as cenas pela câmera `/dd aviao ir CENA`: a posição, o hangar, o esmagado, a taxiway, a pista, fora da pista, o acidente, o atingido, o fogo e as peças de perto ([[13-os-avioes]], "Os aviões nos aeroportos"). Nada fotografado ainda |
| m4a2-integracao.txt | a integração do M4A2 (08/10/2026), num mundo NOVO (teste_m4r: apague-o se o m4a2b já rodou nele): as quatro vitrines lado a lado (o jato médio, o intermunicipal, o nacional e o internacional, cada uma no pátio dela) e as cenas nos aeroportos com as seis famílias (a posição, o hangar, a aviação geral, a taxiway, a pista, fora dela, o acidente, o esmagado e o fogo), com a contagem antes e no fim; o começo do roteiro diz que câmeras podem não achar nada perto ([[13-os-avioes]], "A integração do M4A2"). Nada fotografado ainda |
| m4a2f-quedas.txt | o M4A2f, as quedas de avião fora dos aeroportos (09/10/2026), num mundo NOVO (teste_m4a2f): a contagem (`/dd aviao contar`, a parte das quedas: o "corte_aterro" e, no fim, o "chao_no_mundo") antes e no fim, e as quedas pela câmera `/dd aviao ir CENA`: a H1 na linha da pista, a H2 no ermo, o campo de destroços, a barriga, o nariz cravado e a cauda de pé ([[12-os-aeroportos]] e [[13-os-avioes]], as quedas). Nada fotografado ainda |
| m4a2g-pistas.txt | o M4A2g, as pistas de terra (09/10/2026), num mundo NOVO (teste_m4a2g): a contagem (`/dd pista contar`) antes e no fim, e a pista de cima, de lado e da cabeceira, o hangarzinho, os aviões, a biruta, os tambores e a trilha ([[12-os-aeroportos]] e [[13-os-avioes]], as pistas de terra). Nada fotografado ainda |
| m4a2-fg.txt | a integração do M4A2f e g, refeita com a regra dos assentos das quedas (09/10/2026), num mundo NOVO (desde a junção das quantidades do dono com os retoques das quedas, 10/10/2026, o teste_m4v, a semente 20261003: o teste_m4u, o do teto do campo, já tem as quedas do assento redondo e da chance do estudo; o teste_m4t, onde o integrador mediu a regra dos assentos sem o teto, as dela; o teste_m4s, a regra do estudo; o roteiro diz o que a caixa deve mostrar, 28 quedas sorteadas, a conta exata do sorteio, presa no aCaixaDoRoteiroPelaSementeDoJogo do QuedasDoMundoTest): a medida primeiro, sem visitar (o `/dd aviao quedas 32000 ... corte` e o `/dd pista contar 8000`); as fotos em dois lugares só (o jato do ermo mais perto, a cena jato_ermo desde a revisão de 09/10/2026: de cima, de 3/4, de trás ao longo do caminho e de lado; e a queda da aproximação mais perto dali, nunca a mesma: de cima, de 3/4 e de lado), a segunda câmera de cada queda com o índice 0, a de cima a até ~100 do chão (as nuvens em y 192), a distância de visão 16, e o `/dd aviao contar 1500` em cada lugar (o "chao_no_mundo"); as fotos das pistas de terra ficam no m4a2g-pistas.txt ([[12-os-aeroportos]] e [[13-os-avioes]]). Nada fotografado ainda com a regra de hoje; a primeira versão (no teste_m4s) foi a da medida do jogo da regra antiga, a segunda (no teste_m4t), a da regra dos assentos sem o teto do campo (o campo de um teco-teco cortou 14: [[12-os-aeroportos]], "Medido no jogo"), e a terceira (no teste_m4u), a do teto do campo com o assento redondo (as fotos do assento redondo e da asa de pé, corrigidos na conta) |
| m4a2h-metropole.txt | o M4A2h-e, a queda de avião dentro da metrópole no jogo (10/10/2026), num mundo NOVO (teste_m4a2h, a semente 20261003, SEM a chave: o mundo de 1 em 20): a medida primeiro, sem visitar (`/dd metropole quedas 64000 m4a2h_quedas caminho`: o esperado, 224 metrópoles na caixa e 11 SORTEADAS, a conta exata do `aCaixaDoRoteiroPelaSementeDoJogo` do `QuedaNaMetropoleTest`; outro número é a trava de coerência; as 11 achadas e nenhuma sem lugar); depois A, a queda mais perto da origem (pelo sorteio, a cidade em (-17.096, 8.354), a ~19 km; na conta do relevo, o jato médio pela avenida): a entrada de fora com a distância de visão 32 e 4 min de espera (250 para fora da borda pela linha, 60 acima, olhando o primeiro prédio golpeado: o skyline com o degrau; e a mesma a 100, que alcança o primeiro golpe mais fundo), e com a 16 a torre cortada de perto e de lado a 150 de través (a rampa dos cortes), a rodovia, de cima, de frente no eixo (o V), o deslize, S de 3/4, a cauda, dentro de um andar rasgado e a rotatória de pé; no fim, o `/dd metropole queda contar 1500` (o "no_mundo"). Nada fotografado ainda |
| m4a2h-metropole-b.txt | o mesmo mundo do m4a2h-metropole, reaberto (rode aquele antes): B, a segunda queda mais perto da origem (o `execute positioned 0 90 0`: pelo sorteio, a cidade em (-41.577, 4.059), a ~41,8 km, também a mais perto de A; na conta do relevo, o jato largo pela grade): a entrada de fora (como em A), de cima, S de 3/4 e a rodovia, e o contar 1500. O roteiro do M4A2h ficou em dois porque cada cidade é um lugar longe e a entrada pede a distância 32 (no máximo 2 lugares longe por roteiro; cada um cabe nos 20 minutos do executor com folga: o `IrNaQuedaDaMetropoleTest` confere as esperas e os lugares). Nada fotografado ainda |
| m4a2h-variedade.txt | a variedade das quedas na metrópole (10/10/2026), num mundo NOVO com o passo `chave queda_em_toda_metropole` (teste_m4a2h_todas, a mesma semente: toda metrópole com a queda; o roteiro para se a chave não valer): a medida das cidades da caixa de 32 km (`/dd metropole quedas 16000 m4a2h_todas caminho`), e duas quedas pelo filtro do "ir", 4 fotos cada (a entrada a 150 para fora da borda, de cima, S de 3/4, a cauda) e o contar 1500: a pela grade do jato largo mais perto da origem e, dali, a pela avenida do jato médio (previstas na conta do relevo em (2.348, 8.635) e (-2.860, 14.275)). Nada fotografado ainda |
| m4a2h-variedade-b.txt | o mesmo mundo da chave, reaberto, com o passo `chave` de novo: a CONFERÊNCIA DO MUNDO DA CHAVE REABERTO (o log diz "já estava ligada"; a parte a deixou para o jogo); o mergulho do turbo-hélice e a queda mais perto da origem, qualquer (previstas em (4.295, -5.063) e (-2.720, -4.573): o jato regional parado dentro de um prédio, com a câmera do rasgo), 4 fotos cada e o contar 1500. Os dois da variedade cobrem os três jeitos e as quatro famílias. Nada fotografado ainda |
| m4a4-militares.txt | o M4A4, os VEÍCULOS MILITARES (15/10/2026), num mundo NOVO (teste_m4a4): a vitrine `/dd militar vitrine` (os 5 tipos nos 3 graus de duas bases e os 2 aviões de transporte) e as fotos de cada um, de 3/4, de lado, avariado, destruído e da 2ª base, o helicóptero e o caça de cima e os transportes ([[09-os-carros]], "Os veículos militares"). A base e o bloqueio militares virão na etapa seguinte. Nada fotografado ainda |
| industriais.txt | o M4A5, os DISTRITOS INDUSTRIAIS (16/10/2026), num mundo NOVO (teste_m4a5): a contagem (`/dd industria contar`) antes e no fim, o distrito mais perto do spawn inteiro (de 3/4, de cima e de trás), a portaria, o escritório, a caixa d'água, o acesso, cada tipo de planta de frente para a rua e os marcos (o galpão de dente de serra, a chaminé, o alto-forno, os tanques, a torre de processo, o flare, os silos, o elevador, o forno, o transformador, a torre de transmissão, o armazém) e um segundo distrito ([[15-a-industria]]). Nada fotografado ainda |
| militares-bases.txt | as BASES MILITARES e os BLOQUEIOS MILITARES das rodovias, a 2ª rodada (16/10/2026, as ressalvas do dono), num mundo NOVO (teste_militares_aerea): a contagem (`/dd base contar` e `/dd bloqueio_militar contar`) antes e no fim, a BASE AÉREA mais perto (o `/dd base_aerea ir`) inteira de 3/4 e de cima, a pista, a linha de voo com os caças em fila (de lado, ao longo e de cima), um hangar aberto com o caça dentro, a torre de controle, os helicópteros do pátio e do heliponto, o transporte, o caça na cabeceira, o acampamento de dentro e a portaria; o ACAMPAMENTO de um bloqueio (o `/dd bloqueio_militar acampamento`) de frente, de 3/4 e de cima, o de outro, e o bloqueio inteiro com ele ([[16-as-bases-militares]]). Nada fotografado ainda |
| pecas-soltas.txt | as PEÇAS SOLTAS junto dos carros (16/10/2026; as câmeras mais perto desde 16/10/2026, de 3 a 4 blocos a 2 de altura, e toda roda solta deitada), num mundo NOVO (teste_pecas, a semente 20261003, a partir da metrópole do m4a-carros): a contagem (`/dd pecas contar`) no começo e no meio, as rodas junto do carro sem rodas (de 3/4 e de cima), a roda grande, a porta caída, o capô, o para-choque, as miudezas, o pneu do acostamento e as pilhas de pneus dos postos ([[09-os-carros]], "As peças soltas junto dos carros"). Nada fotografado ainda com as câmeras novas |
| cidades-bancos-feiras.txt | o comércio das cidades (16/10/2026, a ressalva 5 do dono), num mundo NOVO (teste_comercio, a semente 20261003): a contagem primeiro (`/dd comercio contar`), o banco 0 da quina, da rua e de dentro (o balcão e o cofre), o 1 da quina e de dentro, a oficina 0 da quina, de dentro e de cima, a 1 da quina e de dentro, a feira 0 de cima, da quina e do corredor, a 1 da quina, e o banco e a oficina pelo `/dd ir_predio` ([[08-cidades-e-estradas]], "O comércio"). Nada fotografado ainda |
| m4a3.txt | o M4A3, a polícia e os presídios, com o PRESÍDIO FORA DA CIDADE (16/10/2026), num mundo NOVO (teste_presidio, a semente 20261003, a distância 20): a contagem primeiro (`/dd presidio contar` e `/dd bloqueio contar`), o presídio 0 isolado com a cidade ao fundo (de trás e alto), de lado, de cima, da quina, do portão de fora, do acesso (da junção com a rodovia), o bloqueio da esplanada e o pátio dos veículos; os presídios 1 e 2 com a cidade ao fundo e o 1 pelo fundo (o rombo e o rasgo da cerca); os bloqueios das cidades 0 a 2 e a delegacia mais perto (a viatura de 45%); a contagem dos presídios no fim. Ainda não rodado |
| variacao-correcoes.txt | a atualização de variação, a frente 1C, as correções do chão (17/10/2026), num mundo NOVO (teste_var_correcoes, a semente 20261003): os três acampamentos dos bloqueios militares pelo chão (o `/dd bloqueio_militar acampamento INDICE VISTA DIST ALT CHAO`, com CHAO corte, aterro ou plano), os sacos dos ninhos de perto, o acampamento de uma base, a junção do acesso de uma base e de um distrito de lado, a pilha de pneus de um posto ([[16-as-bases-militares]]). Ainda não rodado |
| variacao-lixo.txt | a atualização de variação, a frente 1L, o lixo (17/10/2026), num mundo NOVO (teste_var_lixo, a semente 20261003): as lixeiras das casas (`/dd coleta ir lixeira`) e as caçambas do comércio (`/dd coleta ir cacamba`) nas formas e nos modelos, de perto e de cima, os focos do lixo novo (`/dd decoracao foco`), a contagem (`/dd coleta contar`, `/dd aterro_sanitario contar`) e o aterro sanitário pelas cenas (`/dd aterro_sanitario ir CENA`) ([[17-o-lixo-e-o-aterro]]). Ainda não rodado |
| variacao-veiculos.txt | a atualização de variação, a frente 1V, os veículos (17/10/2026), num mundo NOVO (teste_var_veiculos, a semente 20261003): a contagem (`/dd pecas contar`), a roda de carro e a grande deitadas, as peças reconhecíveis e as novas (a frente, o radiador, o motor, as engrenagens), as variações raras (`/dd pecas ir variacao NOME`: a bagagem, a bicicleta, a moto na caçamba, o baú de entrega, a carga espalhada), o caminhão de lixo nas três cenas (`/dd pecas ir coleta_fechada\|coleta_levantada\|coleta_batida`) e a roda de avião de uma queda de perto ([[09-os-carros]], [[13-os-avioes]]). Ainda não rodado |
| variacao-energia.txt | a atualização de variação, a frente 1E, a energia (17/10/2026), num mundo NOVO (teste_var_energia, a semente 20261003): a contagem (`/dd energia contar`), a rodovia perto de uma metrópole (o metal com fio) e de uma vila (a madeira), os estados do poste (`/dd ir_rua poste_torto\|poste_inclinado\|poste_sem_cruzeta`), o caído com o fio ao chão e o fio partido (as famílias 500 e 600 do `/dd energia ir poste`), as subestações da metrópole e da vila, a linha de alta tensão (de longe, de perto, um vão, a torre que não está inteira) e a subestação de uma planta industrial ([[18-a-energia]]). Ainda não rodado |
| variacao-vidro.txt | a atualização de variação, a frente 2G, o vidro (17/10/2026), num mundo NOVO (teste_var_vidro, a semente 20261003): a contagem (`/dd vidro contar`), a vidraça em cada estágio (`/dd vidro ir inteiro\|trincado\|furado\|metade\|estilhacado`), de perto e de longe, o fumê da torre e do comércio, os golpes na vidraça (`/dd vidro golpe mira`: o ponto do clique, o meio e fora do meio) e a janela do estilhaçado ([[19-o-vidro]]) |
| variacao-decoracao2.txt | a atualização de variação, a frente 2D, a decoração parte 2 (17/10/2026), num mundo NOVO (teste_var_decoracao2, a semente 20261003): a vitrine dos móveis novos (`/dd decoracao vitrine parte2`), a sala do chefe (`/dd decoracao ir diretoria`), a sala saqueada (`/dd decoracao ir sala_saqueada`), os ambientes com as variantes, o de parede e o emprestado, e as 10 câmeras de perto (`/dd decoracao ir AMBIENTE INDICE MOVEL`) ([[14-a-decoracao]], "A parte 2") |
| variacao-pente-fino.txt | a atualização de variação, a frente 2P, o pente fino (17/10/2026), num mundo NOVO (teste_var_pente_fino, a semente 20261003): os postos em volta (`/dd variedade postos`) e cada um dos oito arranjos (`/dd variedade posto ARRANJO`), de cima e de frente, o mesmo arranjo em outro posto e o sobrado ([[08-cidades-e-estradas]], "Os arranjos do posto"; o medidor abaixo) |
| d3-mineradora.txt | a decoração parte 3, a frente 1M, a MINERADORA (18/10/2026), num mundo NOVO (teste_d3_1m, a semente 20261003; repetida: teste_d3_1m_b, _c): a contagem (`/dd mineradora contar`), a pequena e a grande de longe, a cava em bancadas, o britador com os volantes e a cabine, a moega, as pilhas nas 3 cores de rocha, a correia, o desabado, o silo, a oficina e o minério de ferro empobrecido nas faces, de perto (`/dd mineradora ir CENA INDICE`: só as minas que têm a cena; a câmera do lado aberto do marco) ([[20-a-mineradora]]) |
| d3-cidade.txt | a decoração parte 3, a frente 1R, a CIDADE (18/10/2026), num mundo NOVO (teste_d3_1r; repetida: teste_d3_1r_b, _c): o hidrante inteiro, torto e arrancado, o orelhão e a fileira de orelhões, o painel de anúncio no metrô, o mupi e o outdoor, o mapa do metrô, a esteira de restituição com o número da ilha, o número do portão, os números do túnel e da plataforma e três vilas de vocações diferentes (a da igreja, a da escola e a da estrada: `/dd cidade ir vocacao_*`) ([[08-cidades-e-estradas]], [[11-o-metro]], [[12-os-aeroportos]]) |
| d3-veiculos.txt | a decoração parte 3, a frente 1C, os VEÍCULOS (18/10/2026), num mundo NOVO (teste_d3_1c): a contagem (`/dd veiculos contar`), a moto da polícia na delegacia, no bloqueio, no presídio e na calçada, o patinete, o carro partido ao meio, o caminhão de lixo no aterro, a gôndola com a carga do minério de ferro empobrecido e o caminhão fora de estrada na mina com o número da frota (só com a 1M: a mina vem do `/dd mineradora ir cava`) ([[09-os-carros]]) |
| d3-fora.txt | a decoração parte 3, a frente 1F, a DECORAÇÃO DE FORA (18/10/2026), num mundo NOVO (teste_d3_1f; repetida: teste_d3_1f_b, _c): as bases por dentro (o alojamento, o paiol com o armário de armas aberto, a sala de rádio, a garagem, a torre, a guarita), a usinagem com os tornos, a plataforma e o mezanino do metrô com os miúdos, a latinha, a PET e o jornal de perto, os jornais na porta e o carrinho de bebê na calçada (`/dd decoracao_fora ir`) ([[14-a-decoracao]], [[17-o-lixo-e-o-aterro]]) |
| d3-dentro.txt | a decoração parte 3, a frente 1D, a DECORAÇÃO DE DENTRO (18/10/2026), num mundo NOVO (teste_d3_1d; repetida: teste_d3_1d_b, _c): o saguão com o check-in e os assentos, a espera, a restituição com a esteira, a revista, o hangar e a torre; o mercado com as gôndolas caídas, os produtos no chão, a caixa arrombada e o saque; o aberto e o quebrado; a área de serviço com o tanque; o berço; o buffet, a maca, a TV no suporte e o colchão no chão; as cenas do teto caído, da última rodada e do mercado saqueado, de longe e de perto (`/dd decoracao ir AMBIENTE` e `/dd decoracao cena`) ([[14-a-decoracao]]) |
| d3-conserto.txt | o CONSERTO DA ONDA 1 da decoração parte 3 (25/10/2026), num mundo NOVO (teste_d3_conserto; repetida: teste_d3_conserto_b, _c): as 5 fotos que falharam em 18/10/2026, refeitas com as buscas novas (a seção "O conserto da onda 1"): o metrô com os miúdos da decoração de fora, o aeroporto por dentro num terminal só (o saguão com o check-in, os assentos e o carrinho de bebê, a espera com a TV, a restituição, a esteira de perto e de cima), o carro partido, a mina grande e as quatro minas de cima com os arranjos diferentes (o pedido do dono de 25/10/2026); 20 fotos, 8,3 min de esperas, 7 lugares longe ([[20-a-mineradora]], [[12-os-aeroportos]], [[14-a-decoracao]]) |
| d3-2b-conserto.txt | o CONSERTO DA 2B (a revisão do integrador, 30/10/2026), num mundo NOVO (teste_d3_2b_d): a queda de nariz com a rocha nova (de perto, de lado e de cima), a parabólica nova (três lados) e a rachada do batalhão da metrópole (-41577, 4059), os ouriços do bloqueio de perto e de baixo, a queda com a rede (do lado do pano e de cima); 12 fotos, cada lugar pelo ponto do jogo ([[16-as-bases-militares]]) |
| d3-2c.txt e d3-2c-b.txt a d3-2c-n.txt | a decoração parte 3, a onda 2, a frente 2C, OS VEÍCULOS DOS PÚBLICOS E O ATENDIMENTO DE SOLO (30/10/2026), em catorze mundos NOVOS (teste_d3_2c e _b a _n): o camburão, o pátio de apreensão, o caminhão na baia, o carro de treino, o resgate, a ambulância de caixa, a da marquise e o socorro; o gerador, o rebocador, a esteira, a barra, a cena do atendimento, o motor no berço, as malas novas e o carrinho de bordo; o caça em manutenção, as peças do hangar dele e os pertences (o `/dd veiculos2c`; a seção da frente 2C, abaixo) |
| d3-2r-d.txt e d3-2r-e.txt | a 4ª e a 5ª rodada da frente 2R (30/10/2026, a revisão do integrador), em mundos NOVOS (teste_d3_2r_d e _e): a sirene inteira, a cabeça e o pé de perto (a de 4 cornetas, a de 3, a da torre), a máquina inteira por vários lados, o poço raso da regra nova ([[08-cidades-e-estradas]], [[11-o-metro]]) |
| d3-2r-c.txt | a 3ª rodada da frente 2R (30/10/2026, depois da pausa), num mundo NOVO (teste_d3_2r_c): a tampa de ferro só no asfalto (a regra nova) e a máquina de bilhetes sem a frente (a textura nova); 6 fotos ([[08-cidades-e-estradas]], [[11-o-metro]]) |
| d3-2r-b.txt | a 2ª rodada da frente 2R (30/10/2026), num mundo NOVO (teste_d3_2r_b): a tampa de ferro e a caixa da calçada, a sirene da torre e o poste de descida pelas peças do mundo, o andar de cima da delegacia pela porta, o abrigo da rodovia no quadriculado, a sirene de pé, a máquina com a frente e o sanfonado arrombado ([[08-cidades-e-estradas]], [[11-o-metro]]) |
| d3-2r.txt | a decoração parte 3, a onda 2, a frente 2R, A RUA, O METRÔ, O QUARTEL E A DELEGACIA (30/10/2026), num mundo NOVO (teste_d3_2r): a estação dos compartilhados, as tampas (o poço, a grelha, a caixa), a calçada de três lotes, a banca, a sirene e o canto de pedra portuguesa da rotatória da metrópole das rodadas; a sirene da torre e o poste de descida do quartel, o andar de cima da delegacia; no metrô, a catraca, o portão de serviço, a máquina de bilhetes, o guichê, o sanfonado (o fechado, o arrombado) e a catraca e a máquina da rasa; a praça de pedra portuguesa, o abrigo de alvenaria, o abrigo da beira da rodovia, a banca e a sirene da vila, cada um pela busca do jogo ([[08-cidades-e-estradas]], [[11-o-metro]]) |
| d3-2b.txt | a decoração parte 3, a onda 2, a frente 2B, AS BASES POR FORA (30/10/2026), num mundo NOVO (teste_d3_2b; repetida: teste_d3_2b_b, _c, _e): a vitrine dos fios (a base 7) e a dos blocos (todas as formas), o posto e o bloqueio da metrópole das rodadas, as antenas (o mastro, o caído, a sala de rádio, a parabólica, o radar), a casamata e o pátio com a rede, os bloqueios com os ouriços, o rompido e o desmontado, as barracas grandes (a inteira por dentro e as arriadas), o acampamento desmontado e as quedas do helicóptero, cada lugar longe pelo ponto que o jogo achou (a seção "A frente 2B"); 42 fotos, 7,8 min de esperas ([[16-as-bases-militares]], [[18-a-energia]], [[09-os-carros]]) |
| m3c3-metropoles.txt | o M3c3: a metrópole mais perto da vila de teste, de longe (abaixo das nuvens, com a distância de visão 24 e 3 min de espera), o centro de cima e de lado, duas torres, a torre por dentro (num andar de cima, com a visão noturna), dois edifícios, a avenida saindo da praça e a que sobe o morro (pelo lugar exato, com o `tp`), a chegada de uma rodovia, o parque e o estacionamento; a planta e a lista dela. Antes de cada `ir_predio`, a câmera volta ao centro |
| j1-a-*.txt e j1-b-*.txt | a J1 dos ajustes da Alpha (26/11/2026): ONDE O JOGADOR NASCE, pela dificuldade. Doze mundos NOVOS (teste_j1_a_* na semente 20261003 e teste_j1_b_* na do dono, -977011983113982915): o de hoje (`hoje`: o passo `mundo` sem a dificuldade, o nascer do jogo) e os 5 modos (`pacifico`, `facil`, `normal`, `dificil`, `hardcore`). Cada um: o `/dd nascer` logo depois do `mundo` (a linha `[nascer]` e o tempo da escolha no log), a foto do 1º olhar às 6h (a neblina da manhã) e ao meio-dia, do mesmo lugar, e o `/dd nascer` de novo |
| (nota da J1) alpha-v5-dono.txt e alpha-aa1b-dono2.txt | os roteiros que entregam o jogo ao dono criam o mundo com o passo `mundo` de 2 argumentos e por isso usam o NASCER DO JOGO, o de antes (o ermo perto da origem), mesmo com a J1: o comportamento deles não muda. Para o dono começar como o jogador de verdade (a cidade grande no Normal), use uma cópia com o 3º argumento: `mundo NOME SEMENTE normal` |

| beira-da-via.txt | a beira da via (08/10/2026), num mundo NOVO (teste_m4o, a semente e o lugar do teste_m4n): o só o lastro de frente e de lado, a rampa, a divisa, a rampa numa diagonal, a agulha, a beira da passagem cortada e o arrancado do metrô: o ombro e a berma sem as marcas escuras ([[10-a-ferrovia]], "A beira da via") |

### O conserto da onda 1 da decoração parte 3 (25/10/2026): as buscas e o roteiro d3-conserto
O pedido do dono (25/10/2026, [[../design/01-capitulo-1-ambientacao]], "A volta ao Max e as decisões da onda 1 da decoração 3"): primeiro
as 5 fotos que falharam nas rodadas de 18/10/2026. As cinco eram da BUSCA do `/dd`: o alvo existia no mundo e a câmera não o achava (o chat
dizia "só há 0", a câmera ficava parada e a foto saía do lugar errado; a "escura" era a câmera no subsolo). Medido no `ConsertoDaOnda1Test`
(no mundo da semente 20261003: o sal do jogo, `SementeDoJogo`, e o Rodovias inteiro no chão de relevo; a mina pequena da metrópole
(4295, -5063) sai no núcleo que o jogo mediu, e o aeroporto mais perto é o da torre que o d3-dentro achou):

| a falha (o roteiro) | a causa | o conserto |
|---|---|---|
| o aeroporto por dentro (d3-dentro, `/dd decoracao ir saguao`) | o terminal mais perto da metrópole (-2720, -4573) fica a 12.952 blocos (o internacional da metrópole (7124, 4425)); a busca de todos os prédios ia a 8.000, e já levava 14 s | os ambientes que só o terminal tem (saguao, espera, restituicao, revista: `IrNaDecoracao.DO_TERMINAL`) procuram só nos terminais, pelos aeroportos da caixa, a até 32.000 (menos de 1 s na conta) |
| a esteira (d3-cidade, `/dd cidade ir esteira`) | a busca ia pelas metrópoles do `Rodovias.metropolesPerto`, que só vê as 9 células de vila (de 2.048) em volta do meio da caixa (a conta da caixa de um chunk): a de 16.000 viu 2 metrópoles, nenhuma com aeroporto. A esteira nasce em todo terminal (a 1R está certa) | pelos aeroportos da caixa (`aeroportos().perto`), a até 24.000 |
| o carro partido (d3-veiculos, `/dd veiculos ir metade`) | raro de propósito (λ ≈ 0,15 por 10 km): nenhum a até 4.000 da metrópole; o mais perto, a 7.071; 6 na caixa de 16.000 | as buscas de 4.000, 8.000 e 16.000 (`IrNosVeiculos.buscas`; a de 16.000 leva ~8 s na conta) |
| a mina grande (d3-mineradora, `/dd mineradora ir grande`) | nenhuma a até 16.000 (na caixa de 32.000, 16 minas e 3 grandes: ~1 grande a cada 1.300 km²); a mais perto, a da metrópole (-14288, 16397), a 24.245 | as buscas de 4.000, 16.000 e 32.000 (`IrNaMineradora.BUSCAS`; a de 32.000 leva ~10 s na conta e bem mais no jogo, que mede o chão de verdade: o roteiro vai antes para perto da mina) |
| o metrô (d3-fora, `/dd decoracao_fora ir metro` e o `contar`) | os miúdos vinham da caixa de 512 em volta de QUEM CHAMA, e não da do metrô: o d3-fora chamou longe das cidades (e o contar, no ponto de nascer), e achou "o metrô {}". A decoração de fora do metrô existe (a 1F está certa) | a caixa da cidade inteira (o círculo e 32), e as metrópoles pelas células em volta (`IrNaCidade.metropolesNoRaio`, também no painel, no mapa e no número do `/dd cidade ir`): o metrô da metrópole das rodadas tem 139 miúdos (107 desde o conserto do metrô, 30/10/2026: a via ficou sem) |

**Achado no caminho (para o dono decidir):** o check-in só entra no saguão que é cômodo, e o cômodo pede teto (o `Comodos`, a até 12 blocos).
O saguão do internacional (o de 3 andares) perdeu o teto em 5 dos 8 terminais internacionais a até 32.000 (o alto cortado pelo estrago do
Arquiteto, o de sempre): a céu aberto, ele não vira cômodo, a partição do térreo (o saguão, a revista e a restituição) cai na ala, e não há
balcão nenhum (o `ConsertoDaOnda1Test.oCheckInSoNoSaguaoComTeto`; dos 6 regionais, 5 têm o check-in). O roteiro vai ao terminal regional
(3343, -31416), o único a até 32.000 com o check-in, o carrinho de bebê no saguão e a TV na espera.

**O roteiro d3-conserto** (o `ConsertoDaOnda1Test.oRoteiroAchaCadaAlvo` o segue passo a passo, de onde a câmera está em cada passo, e falha
se um comando não acha): o metrô, a partir do meio da metrópole (-2720, -4573), de cima na diagonal (3 blocos e 3 de altura), os miúdos
0, 4 e 9: desde o conserto do metrô (30/10/2026, a seção abaixo), a camada fina na plataforma de meia-laje, em (-2714, -4572), (-2716,
-4581) e (-2715, -4564) (o y da conta é o do relevo do teste; no jogo, o da estação de verdade); o aeroporto, do `dd ir 3357 -31366`: todos os `decoracao ir` (o saguão de 1.018 células, o
check-in, os assentos, o carrinho, a espera de 686 e a de 486 com a TV, a restituição de 428) e a esteira (3352, -31365) no MESMO terminal
(3343, -31416)-(3371, -31317), de dentro dele; o carro partido, do `dd ir -3800 2400`: a metade dianteira em (-3864, 2405), a 64 blocos; a
mina grande, do meio dela (-13618, 17084): o marco a 1 bloco e a oficina a 122; as três pequenas, do meio de cada uma, a até 1 bloco: a da
metrópole (-2860, 14275), a de (2348, 8635) e a de (14485, -20578). As quatro de cima têm arranjos diferentes (espelhada e trocada; espelhada
no lugar; espelhada, trocada e girada; direita, no lugar e girada). 20 fotos, 8,3 min de esperas (o orçamento, 12), 7 lugares longe. As
minas dependem do chão de verdade (o sítio mede o desnível): no jogo, o "ir" acha a mina que o chão deixou, da mesma cidade. A mina grande
de cima vai a 160 blocos (a 200, a neblina tapava), e as nuvens ficam desligadas no cliente de teste (`renderClouds:"false"` no
`run/options.txt`: na 1ª rodada, as fotos de cima saíram tapadas por elas).

### O metrô vazio nas fotos (30/10/2026): o miúdo sem chão, e a revisão do arranjo da mina
O integrador rodou o d3-conserto num mundo novo (teste_d3_conserto, a semente 20261003): o `contar` achava 139 miúdos no metrô e o `ir`
apontava cada um, mas as fotos de 3 blocos mostravam a plataforma VAZIA. O conserto de 25/10/2026 dera "a 1F está certa" só pela conta.
O save, lido bloco a bloco (um leitor de região em Python, no rascunho da sessão): nenhum miúdo de chão nas 106 seções do metrô a até ~190
blocos, só 4 relógios de parede. As duas causas:
- **A plataforma de meia-laje:** a estação de cota inteira tem a plataforma 1,5 acima do lastro, em meio bloco: a laje de calçada DE BAIXO
  (y 55 e 58 nas duas estações vistas). O `Mobiliar.cabe` pede a face firme embaixo, e a laje de baixo não tem: o miúdo nunca entrava. Na
  amostra das 4 metrópoles do `InterioresDoMetroTest`, 37 das 42 estações são de meia-laje. A base 10 avisava (`PlantaDoMetro.naLaje`), e a
  1F não usava. O conserto: na célula de meia-laje, o miúdo vira a CAMADA FINA desenhada meio bloco abaixo (`LixoNasRuas.naLaje`, a regra da
  calçada de meia-laje: o lixo, a papelada e a caixa; os `_NA_LAJE` da latinha, da PET, dos jornais e das revistas seguem reservados),
  conferida no mundo pela laje de baixo (`Mobiliar.cabeNaLaje`, o mesmo teste da calçada).
- **A via:** a base 10 dava ao lastro o y do AR de cima dele (o Y do `PlanoDoMetro`), e o miúdo ficava um bloco no ar; nem no bloco certo
  ele assenta (a beira do lastro inclinado fica 2 px abaixo do bloco, e o dono tem os trilhos e os dormentes por cima). A via fica sem
  miúdo (`InterioresDoMetro.NA_VIA` 0, era 0,02); a base 10 dá agora o bloco do topo do lastro, sem os pilares do meio da rasa.

A prova, sem o jogo: `InterioresDoMetro.assentaNoPlano` confere o miúdo no plano do chunk dele (`PlanoDoMetro.doChunk`, o que o
`ObrasDoMetro` constrói antes da decoração): o ar onde ele fica e, embaixo, a face cheia ou a laje de baixo. O
`InterioresDoMetroTest.cadaMiudoAssentaNoPlanoDoChunk`: os 609 miúdos de chão das 4 metrópoles assentam (345 de bloco inteiro, 264 na
camada fina); antes, só 345 dos 609 (e a via, nenhum). O `ConsertoDaOnda1Test.oMetroDasFotosAssenta`: o metrô da metrópole das fotos tem
107 miúdos; os 17 de chão a até 64 do ponto das fotos assentam, todos na camada fina. O `PainelDeAnuncioTest.aBase10ConfereComOPlano`
confere também o lastro (o bloco dele é o lastro inclinado ou o dono, e nada de lastro em cima). ⚑ O mundo teste_d3_conserto já tem os
chunks do metrô: as fotos novas pedem o save apagado (o "mundo" do roteiro abre o que existe).

**A revisão do arranjo da mina** (o espelho, a troca e o giro de 25/10/2026, [[20-a-mineradora]]): o determinismo (os três pela semente
da mina, no canal 2129), a prova do limite (na regra de antes, a digital de antes exata; nenhuma outra digital do build mudou), os
caminhões (os lugares pela conta espelhada, o Carros sem mudar) e as correias conferem. O defeito: a `Colocada` só gira, e na mina
ESPELHADA a guarita e a oficina iam para o lugar espelhado com o desenho de antes: a porta da guarita dava para a cerca, e não para a
pista, o portão da oficina também (e não para o pátio), e o mourão da cancela ficava do lado oposto ao da guarita. Os três desenhos
espelham com a planta (`DesenhosDaMineradora.guarita`, `cancela` e `oficina`, com o `espelhada`); o
`PlantaDaMineradoraTest.aPortaDaGuaritaEOPortaoDaOficinaDaoParaDentro` confere, no mundo, as 76 guaritas e as 17 oficinas (com o desenho
de antes, falha na primeira espelhada). A digital das minas `0xEE6A0C9F8C5FB70C` → `0x8BD07C2EB8FDD62D`; na regra de antes, a de antes
exata. E a regra de antes não lê nem guarda a planta do `MineradorasDoMundo` (a guardada valia para o teste que viesse depois).

### A frente 2B da decoração parte 3 (30/10/2026): o /dd campanha, as vitrines e o roteiro d3-2b
As bases por fora ([[16-as-bases-militares]]; a base 7 dos fios em [[18-a-energia]]). Os comandos (proposta do agente):
- `/dd campanha ir CENA INDICE VISTA DIST ALT` (o `IrNaCampanha`): a câmera a DIST da INDICE-ésima coisa mais perto e ALT acima dela, com
  a VISTA de sempre (lado, outro_lado, frente, tras, diagonal, diagonal_tras, cima). As CENAS: os marcos das bases (`mastro`,
  `mastro_partido`, `mastro_caido`, `sala_de_radio`, `parabolica`, `parabolica_rachada`, `radar`, `radar_tombado`, `barraca_grande`,
  `barraca_hospital`, `barraca_comando`, `barraca_dormitorio`, `barraca_arriada`, `barraca_rasgada`, `acampamento_desmontado`,
  `ninho_com_rede`, `casamata_com_rede`, `ouricos_da_portaria`, `rede_no_patio` e `barraca_inteira`, a barraca grande sem o marco da
  arriada nem o da rasgada), os dos bloqueios (`rompido`, `ouricos`,
  `rede_no_bloqueio`, `gerador_no_bloqueio`, `desmontado_no_bloqueio`: a lona dobrada do acampamento) e as quedas (`queda`,
  `queda_de_lado`, `queda_capotado`, `queda_de_nariz`, `queda_com_rede`). A busca é da conta (não espera o chão) e alarga: 4.000, 16.000,
  32.000 e 64.000 blocos.
- `/dd campanha contar RAIO`: quantas de cada cena a até RAIO (até 64.000) e os candidatos recusados das quedas, no chat e no log.
- `/dd campanha vitrine` (o `VitrineDaCampanha`): o tablado de concreto com as 5 linhas de TODAS as formas dos blocos militares da 2B, de
  frente para o norte, a partir de quem chama (a linha L em z + 6 + 6 L, a 1ª peça em x + 2; a coluna de quem chama fica livre).
- `/dd fios vitrine` (o `VitrineDosFios`): o tablado de 44 × 18 para o leste com a base 7 (as fitas nos cones e nos cavaletes, a partida e a
  desbotada, a fita do poste à porta e o X na porta, os enfeites no vão, o cabo do gerador no chão até a lona, o mastro com os estais).
  As duas vitrines se fotografam com o `/dd ir X Z 2 0 0` de volta à coluna de quem chamou e o `tp @s ~dx ~dy ~dz yaw pitch` relativo.

**No JOGO não são as bases da conta** (a lição das duas rodadas de 30/10/2026): o sítio e o porte de cada base medem o chão de verdade, e
o `CampanhaNasBuscasTest` usa o chão de relevo dos testes (o sal do jogo, o Rodovias inteiro, a semente 20261003). Algumas coisas caem no
mesmo lugar (o radar, os ouriços, o rompido, o acampamento desmontado da base aérea); outras não (o posto da metrópole das rodadas fica a
~260 de onde a conta o põe; a metrópole (-2385, -8151) tem a base aérea na conta e o POSTO no jogo). E a busca que varre longe é lenta no
jogo: a 1ª varredura de 64.000 levou 6,5 min (as plantas das bases no chão de verdade); a câmera fotografou antes. O que o jogo achou a
partir da metrópole das rodadas (-2720, -4573) na 1ª rodada (o log `saida_d3-2b.log`, o mundo teste_d3_2b):

| cena | onde, no jogo | a distância |
|---|---|---|
| `mastro`, `ninho_com_rede`, `ouricos_da_portaria` | o posto da metrópole (-2720, -4573): (-3373, -4565), (-3405, -4618), (-3355, -4588) | 654, 687, 636 |
| `rede_no_bloqueio`, `gerador_no_bloqueio` | o bloqueio do acesso desse posto: (-3345, -4671), (-3344, -4672) | 633 |
| `mastro_caido`, `casamata_com_rede` | o posto da metrópole (-2385, -8151): (-1684, -8352), (-1665, -8396) | 3.919, 3.966 |
| `ouricos` | o bloqueio da entrada da metrópole (4295, -5063): (4625, -4641) | 7.346 |
| `rompido` | o bloqueio da entrada da metrópole (-10334, -19337): (-10564, -18727) | 16.183 |
| `radar` | a base aérea da metrópole (14133, -1311): (13481, -974) | 16.596 |
| `desmontado_no_bloqueio` | o bloqueio da entrada da metrópole (3993, -26519): (3500, -26745) | 23.029 |
| `queda` (de nariz, o sulco de 17, o rádio largado) | (22814, -4294), a ~150 da base aérea da metrópole (23716, -4111) | 25.536 |
| `sala_de_radio`, `parabolica` | essa base aérea: (22862, -4173), (22962, -4232) | 25.585, 25.685 |
| `queda_com_rede` (o sulco de 11) | (-26825, 7429) | 26.928 |
| `barraca_dormitorio` (arriada) | o posto da metrópole (-20496, 38189): (-20672, 37445) | 45.692 |
| `rede_no_patio` | o posto da metrópole (3668, 40437): (4316, 40904) | 46.019 |
| `acampamento_desmontado` | a base aérea da metrópole (8676, 45298): (8002, 45221) | 50.935 |
| `barraca_comando` (arriada) | o batalhão da metrópole (-29726, 44839): (-30333, 45053) | 56.791 |
| `barraca_inteira` (a de comando, de pé; a 2ª rodada) | o posto da metrópole (-60136, -10260): (-60320, -9593) | 57.818 |
| `parabolica_rachada` (o roteiro curto do conserto) | o batalhão da metrópole (-41577, 4059): (-40943, 4042) | 39.182 |
| `barraca_hospital`, `queda_capotado` (e o `mastro_partido`, a `queda_de_lado`) | nenhum a até 64.000 no jogo | — |

No jogo, a até 16.000 da metrópole das rodadas (o `/dd campanha contar 16000` da 1ª rodada): 2 mastros e 1 caído, 2 ninhos e 3 casamatas
com a rede, os ouriços em 2 portarias e 3 bloqueios, a rede em 4 bloqueios, o gerador em 2; nenhuma base aérea, nenhuma barraca grande.
Na conta, o `CampanhaNasBuscasTest` imprime a mais perto de cada cena e a contagem a até 64.000 (34 bases e 110 bloqueios: o doc 16).

**O roteiro d3-2b** (o `CampanhaNasBuscasTest.oRoteiroAchaCadaAlvo` o segue passo a passo: cada `campanha ir` acha uma coisa da cena a
partir de onde a câmera está; as fotos não se repetem; as esperas cabem com folga nos 20 min da rodada): as duas vitrines em (-1200, -4660)
e (-1200, -4560), longe da cidade, com o ar em volta limpo; as cenas do posto e do bloqueio da metrópole das rodadas a partir dela (o tp);
cada lugar longe pelo `/dd ir` no ponto que o JOGO achou (a tabela acima), de onde a busca acha o alvo a até 4.000 (a `barraca_inteira`
também: na 2ª rodada, a varredura a partir da metrópole levou 6 min). 42 fotos, 7,8 min de esperas. As barracas por dentro,
no espectador com a visão noturna. As rodadas: teste_d3_2b (a 1ª: as buscas da metrópole, as vitrines no buraco do morro), teste_d3_2b_b (a
2ª: os pontos do jogo, os consertos da 1ª), teste_d3_2b_c (a 3ª: os ouriços do bloqueio de cima e as vitrines sem o graveto solto).

### A frente 2R da decoração parte 3 (30/10/2026): o /dd rua2r e o roteiro d3-2r
A rua, o metrô, o quartel e a delegacia da 2R ([[08-cidades-e-estradas]], [[11-o-metro]]). Os comandos (proposta do agente):
- `/dd rua2r ir CENA INDICE VISTA DIST ALT` (o `IrNaRua2R`): a câmera a DIST da INDICE-ésima coisa mais perto e ALT acima dela, com a
  VISTA de sempre. As CENAS: na rua, `banca` (e `banca_fechada`, `banca_aberta`, `banca_arrombada`, `banca_queimada`,
  `banca_armacao`), `sirene` (`sirene_quatro`, `sirene_tres`, `sirene_cogumelo`, `sirene_torta`), `abrigo` (`abrigo_inteiro`,
  `abrigo_sem_teto`, `abrigo_meio_desabado`, `abrigo_so_banco`), `abrigo_rodovia` e `abrigo_rodovia_trilha`, `estacao` e
  `estacao_metro`, `tampa`, `tampa_poco`, `grelha`, `caixa`; o chão, `calcada` (três lotes seguidos de materiais diferentes, nenhum
  o cimentado), `praca_pedra`, `rotatoria_pedra`; o metrô, `catraca`, `portao_de_servico`, `maquina`, `guiche`, `sanfonado`,
  `sanfonado_fechado`, `sanfonado_arrombado`, `sanfonado_caido`, `catraca_da_rasa`, `maquina_da_rasa` (pelo
  `PlanoDoMetro.pecasDa2R`, com a frente de cada peça); os prédios, `poste_de_descida`, `sirene_da_torre` e `delegacia_de_cima` (o
  desenho cru contra o da regra de antes: as células que a 2R pôs). A busca é da conta, cidade a cidade da mais perto, e alarga: 2.000,
  6.000, 16.000 e 32.000 blocos.
- `/dd rua2r contar RAIO`: quantas de cada cena nas cidades a até RAIO e a mais perto de cada uma, no chat e no log.
  Desde a 2ª rodada: `sirene_de_pe` (todas menos a caída), `maquina_inteira` (a inteira e a da tela estilhaçada); a `tampa` é só a de
  ferro no lugar (sem o poço); o poste de descida e a sirene da torre pelas peças do Volume do MUNDO (com o estrago: na 1ª, a sirene do
  desenho cru caiu numa torre que o estrago levou) e o andar de cima da delegacia pela PORTA de um cômodo (a parede nova de pé, o ar dos
  dois lados).

**No jogo, as peças da rua não são as da conta, e as cidades são** (a 1ª rodada, 30/10/2026): o lugar de cada cidade e de cada prédio é o
mesmo, mas o que mede o greide (o meio bloco, a encosta, o chão de cada coluna) muda a peça: a estação da metrópole das rodadas está no
mesmo lugar com outro sorteio (6 travas e o totem da tela estilhaçada; a conta, 8 e o inteiro), a tampa do poço a ~60 de onde a conta a
põe. A busca do jogo anda até achar; o `Rua2RNasBuscasTest` prova o caminho na conta. O que o jogo achou (a 1ª e a 2ª rodada):

| cena | no jogo |
|---|---|
| a estação (perto do metrô) | (-2726, 69, -4745), a 172 da metrópole das rodadas |
| a tampa do poço; a de ferro; a grelha; a caixa | (-2623, 71, -4656); (-2724, 63, -4601); (-2622, 71, -4660); (-2714, 65, -4645) |
| o canto de pedra da rotatória | (-2694, 66, -4547) |
| a calçada de três lotes (o concreto com junta, a terra, a lajota) | (-2601, 68, -8068), na metrópole (-2385, -8151) |
| a catraca, o portão de serviço (estação 5) | (-2823, 62, -4435); (-2857, 62, -4436) |
| o sanfonado fechado, a catraca e a máquina da rasa | na metrópole (7124, 4425): (7134, 63, 4753); (6901, 51, 4265); (6798, 53, 4285) |
| a máquina e o guichê do mezanino (estação 7) | (-15546, 61, -7121); (-15558, 62, -7119), na metrópole (-15553, -7267) |
| o sanfonado arrombado | (-19426, 56, 3402), na metrópole (-19435, 3253) |
| a banca (arrombada) e a sirene (caída) da praça | a vila (-4577, -4869): (-4581, 69, -4876); (-4577, 69, -4861) |
| a sirene de pé (4 cornetas) | a vila (-6558, -7549): (-6550, 72, -7549) |
| a praça de pedra (as ondas) e o abrigo (sem o teto, tijolo) | a vila (-5235, -6559): o centro; (-5232, 66, -6441) |
| o abrigo da beira da rodovia (inteiro, a barra azul) | (-5420, 71, -6700), perto da vila (-5235, -6559) |
| a sirene da torre; o poste de descida; o andar de cima da delegacia | o quartel da vila (-11089, -6413): (-11027, 89, -6359); o quartel da vila (-17945, -10526): (-17885, 60, -10581); a delegacia da vila (-16090, -8818): (-16104, 67, -8762) |

**Os roteiros** (o `Rua2RNasBuscasTest` segue os três passo a passo): o d3-2r (teste_d3_2r, 30 fotos, 7,0 min de esperas; a rodada
levou 10 min), o d3-2r-b (teste_d3_2r_b, 14 fotos, 5,1 min; 7 min), só o que a 1ª não provou, e o d3-2r-c (teste_d3_2r_c, 6 fotos, 1,9
min; 4 min), as duas mudanças que vieram depois da 2ª: a tampa de ferro na pista de asfalto (-2755, 61, -4570) e a máquina sem a frente
com a textura nova (-15546, 61, -7121). Pela revisão do integrador: o d3-2r-d (teste_d3_2r_d, 8 fotos; o poço da regra nova em
(-2679, 66, -4620)) e o d3-2r-e (teste_d3_2r_e, 13 fotos): a sirene de perto (o `/dd rua2r` mira o PÉ do poste; para a cabeça, a câmera
a 4 blocos e 8 acima e o `tp @s ~ ~ ~ ~ ~-60` que levanta o olhar) e a máquina inteira da estação 4 da metrópole (-15553, -7267),
(-15546, 56, -7526): a da estação 7 tem um acesso do lado, e a câmera na frente dela cai na rocha (o espectador vê através). Cada lugar pelo `/dd ir` no centro da
cidade e a busca de lá; o metrô e o andar de cima, no espectador com a visão noturna.

### A frente 2C da decoração parte 3 (30/10/2026): o /dd veiculos2c e os roteiros d3-2c
Os veículos dos públicos, as malas novas e o atendimento de solo da 2C ([[09-os-carros]], [[12-os-aeroportos]], [[16-as-bases-militares]]).
Os comandos (proposta do agente):
- `/dd veiculos2c ir COISA INDICE VISTA DIST ALT` (o `IrNosVeiculos2C`, pelo `Veiculos2C.achar` do Carros): a câmera a DIST da INDICE-ésima
  coisa mais perto DE ONDE O JOGADOR ESTÁ e ALT acima dela, com a VISTA de sempre. As COISAS (`Veiculos2C.COISAS`): `camburao` (todos),
  `camburao_na_delegacia`, `camburao_no_bloqueio`, `camburao_no_presidio`, `patio_de_apreensao`, `caminhao_na_baia`, `baia_vazia` (a
  com a mancha), `carro_de_treino`, `resgate`, `ambulancia_de_caixa` (a do hospital, a da baia e a do resgate), `ambulancia_na_marquise`,
  `socorro`, `gerador`, `rebocador`, `esteira`, `barra`, `cena_atendimento`, `motor_no_berco`, `caca_em_manutencao`, `pecas_do_hangar`,
  `pertences`, `malas_novas`, `carrinho_de_bordo`; e os miúdos de perto, `mala_rigida` (a de bordo e a grande; ou só uma, `mala_de_bordo` e
  `mala_grande`), `bolsa_de_viagem`,
  `desencarcerador` (o do resgate e o do treino), `bolsa_de_resgate` (a do socorro) e `teto_cortado` (o do resgate e o do treino). A busca é da
  conta e alarga: 2.000, 6.000, 16.000 e 32.000 blocos.
- `/dd veiculos2c contar RAIO`: quantas de cada coisa a até RAIO, no chat e no log.

**As buscas na conta** (o `Veiculos2CNasBuscasTest`, no mundo da semente 20261003, da metrópole das rodadas (-2720, -4573)): o camburão do
bloqueio a 214 blocos, o do presídio a 3.807; NENHUM camburão na frente de delegacia a até 32.000 (no raio de 16.000, 17 delegacias e
nenhuma com a viatura na frente: o NaFrente de hoje); o carro de treino a 451; a ambulância debaixo da marquise e o socorro a 72 (o mesmo
hospital); a baia vazia com a mancha a 4.681; o caça em manutenção e as peças do hangar a 4.323; o pátio de apreensão a 9.488; o motor no berço,
o gerador, a barra, as malas novas e o carrinho de bordo a ~12.600 a 13.100 (o mesmo aeroporto); o caminhão na baia a 13.698; os pertences a
13.395; a esteira, o rebocador e a cena a ~17.000; o resgate a 19.374; a ambulância de caixa a 38.741 (a do resgate: a do hospital não aparece a
até 32.000, com 2 ambulâncias na frente de 11 hospitais a até 16.000); de perto, a bolsa de resgate a 68 (o socorro), o teto cortado a 449 e o
desencarcerador a 5.240 (carros de treino), a mala rígida e a bolsa de viagem a ~12.600 (os destroços do aeroporto). O teste exige que ao menos
24 das 28 coisas se achem; acham-se 27.

**No jogo, as peças dos lotes e das rodovias não são as da conta** (o chão e o estrago mudam o que cabe): o que o jogo achou (a 1ª rodada):

| coisa | no jogo |
|---|---|
| o camburão do bloqueio | (-2716, 69, -4787), o mesmo da conta |
| o camburão do presídio | (6503, 64, 4285) (a conta: (-1740, -8252); no jogo, o desenho daquele presídio não deixa trocar) |
| o pátio de apreensão (motos e carros, 8 veículos) | (-10381..-10363, 66, 1036..1039), o mesmo |
| o caminhão na baia (o bombeiro) | (1118, 60, 8576), o mesmo |
| o carro de treino | (-2360, 71, -4302), o mesmo |
| o resgate (5 veículos, 4 miúdos) | (2191, 73, 14168), o mesmo |
| a ambulância de caixa (do resgate) | (-27891, 71, -6268) (a conta achou uma a 38.741) |
| a ambulância da marquise e o socorro | (-5360, 85, -2391) (a conta: o hospital da metrópole, a 72) |
| o gerador | (7383, 69, 3613), o mesmo |
| a bolsa de resgate do socorro | (-5356, 85, -2392), o mesmo hospital da marquise (a 4ª rodada) |
| o desencarcerador (carro de treino); o teto cortado (resgate) | (255, 64, -260); (2189, 73, 14165) |
| os pertences (8 malas, a regra nova do chão) | (-9043, 66, 4133), a busca a partir do resgate |
| a mala de bordo e a bolsa de viagem dos destroços | (7020, 67, 3409) e (7032, 68, 3412) |
| o desencarcerador do resgate (a 2ª revisão: só no topo inteiro) | as três cenas mais perto da metrópole das rodadas: (2189, 72, 14165), o ALARGADOR no chão inteiro ao lado do carro; (-11352, 71, 14190), o CORTADOR no acostamento; (14298, 72, -20813), a 3ª (a foto caiu nos chunks sem desenho) |
| a barra solta; o motor no berço (no hangar) | (7368, 69, 3578); (7543, 69, 3576), no mesmo aeroporto (a 2ª rodada, a busca de lá) |
| as malas novas (a mala grande) e o carrinho de bordo, nos destroços | (7111, 69, 3406) e (7110, 69, 3404), no mesmo aeroporto |
| o caça em manutenção (3 na linha de voo) e as peças do hangar dele | (13488..13514, 69, -853) e (13520, 69, -874): a base a ~16.000 (a 3ª rodada; a conta achou uma a 4.323) |
| o rebocador engatado, a esteira e a cena do atendimento parado | (32209, 63, -2209) e (32199, 63, -2224), o aeroporto mais perto da base do caça |
| os pertences (9 malas, num bloqueio de entrada na encosta) | (36128, 70, -27250), a busca a partir do aeroporto |

**Os roteiros:** o d3-2c (teste_d3_2c, 15 fotos: a polícia, os bombeiros, o resgate e o hospital; o limite de 20 min do roteiro acabou no
gerador, e o arquivo ficou só com o que ele fotografou), o d3-2c-b (teste_d3_2c_b, 10 fotos: o presídio de cima, o pátio de perto, o caminhão
dentro da baia no espectador e o aeroporto do gerador), o d3-2c-c (teste_d3_2c_c, 11 fotos: a base do caça, o aeroporto da esteira e os
pertences), o d3-2c-d (teste_d3_2c_d, 7 fotos: os miúdos de perto e os pertences com a regra nova do chão), o d3-2c-e (teste_d3_2c_e, 6
fotos: o teto e a porta do carro de treino, o desencarcerador e a bolsa de viagem de cima) e o d3-2c-f (teste_d3_2c_f, 4 fotos: o resgate e
os destroços com o código final). Pela revisão do integrador (30/10/2026): o d3-2c-g a -j (o resgate com o teto e as portas no chão, as
formas novas do motor, das malas, da bolsa e do desencarcerador, os pertences) e o d3-2c-k (os miúdos grandes no quadro: a câmera posta
pelo `tp @s X Y Z 135 28` a 1,4 bloco do miúdo e 0,75 acima dele, o pé do espectador 1,62 abaixo do olho; o `/dd veiculos2c` com a
distância 1 ainda deixa o miúdo pequeno: a câmera do voar põe o PÉ a 'altura' acima do alvo, e o olho fica 1,62 acima disso; com a altura
-1, o olho fica 0,62 acima). Pela 2ª revisão: o d3-2c-m (o desencarcerador nas três cenas de resgate mais perto, depois do conserto da
meia laje; o log guarda os lugares) e o d3-2c-n (o tp a 1,4 bloco de cada um, olhando 49 graus para baixo, dos dois lados). Do -b em diante, cada lugar longe é procurado uma vez e as coisas
do mesmo aeroporto e da mesma base saem da busca a partir de onde a câmera está; dentro dos prédios (a baia, o hangar), o espectador com a visão
noturna; os miúdos, com a câmera mais alta (o y da conta fica abaixo do chão do jogo fora da pista). Cada rodada levou de 7 a 21 min.

### A frente 2S da decoração parte 3 (31/10/2026): o /dd saude2s e os roteiros d3-2s
A saúde e os interiores da base da 2S ([[14-a-decoracao]], [[16-as-bases-militares]]). Os comandos (proposta do agente):
- `/dd saude2s ir COISA INDICE VISTA DIST ALT` (o `IrNaSaude2S`, pelo `Saude2S.achar` da decoração): a câmera a DIST da INDICE-ésima
  coisa mais perto DE ONDE O JOGADOR ESTÁ e ALT acima dela, com a VISTA de sempre (o `IrNaColeta.voar`). As COISAS (`Saude2S.COISAS`): os
  setores (`triagem`, `consultorio`, `laboratorio`, `farmacia_interna`, `corredor`, `centro_cirurgico`, `uti`: o meio do cômodo), as peças
  (`maca_de_exame`, `escadinha`, `regua`, `regua_pendurada`, `cortina`, `cortina_meio_aberta`, `cortina_caida`, `foco`, `foco_caido`,
  `mesa_cirurgica`, `bancada`, `capela`, `carrinho`, `placa`, `remedios`, `faixa`: o lugar do móvel; o de parede, o bloco de cima), as cenas
  (`farmacia_saqueada`, `corredor_lotado`), o `socorro` (a maca ou o cilindro da mancha da 2C) e a base (`beliche_arrumado`,
  `beliche_enrolado`, `beliche_despencado`, `bau`, `bau_arrombado`, `partida`, `paiol_arrombado`, `paiol_lacrado`, `paiol_enterrado`). As
  buscas alargam: a base a 2.000, 6.000, 16.000, 32.000 e 64.000 (o BasesDoMundo é leve); as raras do hospital (a capela, o corredor
  lotado, o foco caído) até 32.000; o resto do hospital só até 16.000.
  ⚑ A 1ª rodada travou o servidor por mais de 6 min no socorro: sem socorro a 16.000 no jogo, a busca foi às caixas de 32.000 e 64.000
  (o retrato da thread, o jstack: o `Rodovias.plantasPerto`). No jogo, a 1ª busca de 16.000 leva ~1 min 40 s; as seguintes na mesma caixa,
  ~4 s (o Rodovias guarda as plantas). Busca rara pede `sincronizar 12000` no roteiro.
- `/dd saude2s contar RAIO`: quantas de cada coisa a até RAIO, no chat e no log.
- `/dd saude2s vitrine` e `/dd saude2s vitrine ver N`: o tablado com uma fileira por bloco novo (o beliche, o baú, o carro de limpeza, a
  régua, a cortina, a maca de exame, a bancada, a capela, a mesa cirúrgica, o foco, os remédios, a faixa), cada variante inteira e depois o
  gasto, o tombado, o aberto e o quebrado; o de parede com a parede atrás, o pendurado e o do trilho com o teto em cima, o duplo com as duas
  metades; uma fileira a cada 7 blocos, e o "ver N" põe a câmera de frente para a fileira N, a 6 blocos (a fileira inteira no quadro). Com a
  câmera virada para o sul, a 1ª coluna (a variante 0) fica na DIREITA da foto. O roteiro faz a vitrine no ar (o `/dd ir X Z 14 0 0`): no
  chão, a câmera de perto ficou dentro do morro.

**As buscas na conta** (o `Saude2SNasBuscasTest`, no mundo da semente 20261003, da metrópole das rodadas (-2720, -4573), com a lista longa
de buscas): os setores e as peças do hospital da metrópole a 60 a 93 blocos; a farmácia saqueada a 312; o socorro a 68; a cortina meio
aberta, a caída e o carrinho a ~1.380; a placa a 3.430; o corredor lotado e o foco caído a ~15.310 (o mesmo hospital) e a capela a 15.954;
a base perto (os beliches, os baús, o paiol enterrado) a ~670; o paiol arrombado a 4.470; a partida a 16.679; o paiol lacrado a 45.810.

**No jogo, os prédios não ficam onde a conta diz** (o chão de relevo dos testes; o diagnóstico de 31/10/2026: na conta, o `/dd decoracao ir
triagem` acha a triagem no hospital da metrópole, a ~60 de (-2690, -4640); no jogo, a 1.313, noutro hospital; o hospital de (-1584, -5360)
da conta fica em (-1619, -5395) no jogo, ~35 blocos deslocado e com outros setores). O que o jogo achou:

| coisa | no jogo |
|---|---|
| a triagem e o consultório | o hospital de (-1619..-1596, -5395..-5372) |
| o laboratório, a farmácia interna, o corredor, o centro cirúrgico, a UTI e as peças | o hospital de (-2324..-2281, -8142..-8102) (a maca de exame (-2286, 80, -8109), a régua (-2308, 76, -8125), a mesa cirúrgica (-2284, 76, -8109), os remédios (-2289, 76, -8117), a faixa (-2295, 84, -8120), as cortinas (-2292, 81, -8116), o carrinho (-2316, 88, -8134), a placa (-2321, 80, -8127)) |
| a farmácia saqueada | a farmácia de (-4507..-4500, -4950..-4940) |
| os beliches e os baús | a base de (-3371, 75, -4617) (a da conta fica a ~670 da metrópole, noutro lugar) |
| a partida às pressas e o paiol arrombado | a base de (7837..7852, 69, 4348) |
| o paiol lacrado; o meio enterrado | (-26661, 71, 7405); (-14993, 87, 16564) |
| o socorro (a maca e o cilindro) | (-5356, 85, -2391), o hospital da marquise da 2C |
| a capela, o corredor lotado e o foco caído | NENHUM a 16.000 de (-4505, -4941) (a 2ª rodada); até 32.000 (a 4ª): a capela (gasto, meio aberta) em (-6565, 74, 13301), no laboratório de 6 células do hospital de (-6587..-6562, 13286..13311); o corredor lotado no hospital de (-24885..-24860, -4144..-4118) (166 células: 22 camas, 12 cadeiras de espera); o foco caído em (-442, 100, 15197). A 1ª busca de 32.000 levou 6 min 22 s; as outras duas, ~20 s |
| o paiol meio enterrado (com o conserto da terra) | (-3388, 75, -4576), na base perto da metrópole (a 5ª rodada) |

**Os roteiros:** o d3-2s (teste_d3_2s, a 1ª rodada, 14 fotos que valem: os setores e as peças do hospital; a vitrine no chão, o socorro e o
resto saíram dele: a rodada foi parada no socorro), o d3-2s-b (teste_d3_2s_b, a 2ª: a vitrine no ar fileira a fileira, as peças de novo
com o olho 2 acima do piso, o centro cirúrgico e o corredor pelo `/dd decoracao ir AMBIENTE 0 MOVEL`, a farmácia saqueada, a base e o
socorro; 17 min), o d3-2s-c (teste_d3_2s_c, a 3ª: a maca de exame e as cortinas a 2 blocos, de frente e de trás; os beliches de cima e de
lado; o socorro de cima e dos lados; 5 min), o d3-2s-d (teste_d3_2s_d, a 4ª: as raras até 32.000; 10 min) e o d3-2s-e (teste_d3_2s_e,
a 5ª: o paiol meio enterrado dos quatro lados e de cima, depois do conserto da terra; 2 min). Pela revisão do integrador (31/10/2026):
o d3-2s-f (teste_d3_2s_f, a 6ª: a cortina caída redesenhada na vitrine e no hospital, o beliche despencado de dentro do alojamento na
altura da cama, o paiol meio enterrado com a rampa de terra, dos quatro lados e de cima).
Dentro dos cômodos de 3 de largo, a câmera a 4 blocos na diagonal cai na parede (o espectador vê através dela): a 2 blocos, de frente ou
de trás; a peça do chão com o olho 2,1 acima do piso (a ALT 0; com a -1, o olho fica rente ao chão); a faixa de lado (ao longo do
corredor: a frente dela aponta para a parede) e de cima.

### A frente 2A da decoração parte 3 (31/10/2026): o /dd publicos2a e os roteiros d3-2a
A emergência (a delegacia, o quartel, o presídio) e o aeroporto por dentro da 2A ([[14-a-decoracao]], [[12-os-aeroportos]]). Os comandos
(o `IrNosPublicos2A`; proposta do agente):
- `/dd publicos2a origem X Z`: a ORIGEM FIXA das buscas do "ir" (sem ela, a posição do jogador). ⚑ A 1ª rodada buscava a partir da câmera,
  que andava de busca em busca: o kit saiu a 5.000 blocos do quartel da garagem e o terminal a 30.000 da metrópole. Com a origem na
  metrópole das rodadas, cada busca do jogo acha a mesma coisa que o `Publicos2ANasBuscasTest` mede (a menos do chão: abaixo).
- `/dd publicos2a ir COISA INDICE VISTA DIST ALT`: a INDICE-ésima coisa mais perto da origem. Dentro de um cômodo, a CÂMERA DE PERTO
  (`deperto`: a até 3 células na frente do móvel, ou de um lado, ou de trás, numa célula sem móvel, de 3/4 quando dá, olhando para ele na
  altura dele; o pendurado, com o olho 1,5 abaixo dele: do chão, o monitor do saguão de pé-direito duplo saía visto por baixo); o cômodo,
  da célula livre mais longe do meio (o saguão a céu aberto, de 7 acima, de cima); a fila do último voo, a 4,5 das malas da cena, 1 acima
  do chão; fora de um cômodo (a mancha da baia), a VISTA do `IrNaColeta.voar`. As COISAS: os cômodos (`garagem`, `plantao`, `alojamento`,
  `interrogatorio`, `investigadores`, `administracao`, `revista_do_presidio`, `enfermaria_do_presidio`, `oficina_do_presidio`,
  `saguao_sem_teto`), as peças (`cabideiro`, `kit`, `roupa`, `roupa_contador`, `roupa_caida`, `mancha`, `central`, `radio_na_mesa`,
  `beliche_do_alojamento`, `mesa_chumbada`, `quadro`, `quadro_despencado`, `riscos`, `marcas_de_altura`, `riscos_do_presidio`,
  `bancada_da_oficina`, `raio_x_do_presidio`, `check_in_sem_teto`, `esteira`, `esteira_boca`, `esteira_mala`, `serpentina`,
  `organizador_arrebentado`, os `carrinho*`, os `monitor*`, as `placa*`, `painel`, `painel_suspenso`, `palhetas_no_chao`, `raio_x`,
  `raio_x_arrombado`, `portico`, `portico_tombado`, `bandejas`, `balcao_do_portao`) e a cena (`fila_do_ultimo_voo`). As buscas: o terminal
  pelos aeroportos (`IrNaDecoracao.terminais`) a 4.000, 12.000, 24.000 e 32.000; o presídio pelo índice dos presídios a até 64.000; a
  delegacia, o quartel e a casa pelas plantas a 2.000, 6.000 e 16.000.
- `/dd publicos2a contar RAIO`: quantas de cada coisa a até RAIO, no chat e no log.
- `/dd publicos2a vitrine` e `/dd publicos2a vitrine ver N [PARTE]`: o tablado com uma fileira por bloco da 2A (as 16 novas, o organizador
  de fila e o 7º desenho da mesa de escritório), cada variante inteira, o gasto e o tombado; o de parede com a parede atrás, o pendurado com o
  teto em cima, o da parede no alto (a base 2) com a parede atrás a 2 do chão, o de dois blocos com as duas metades. O "ver" põe a câmera de
  frente para a fileira N, de 5 em 5 colunas (a PARTE 0, as 5 primeiras; a 1, as seguintes; até 3), de 3,5 a 5,2 blocos dela (o que cabe
  na largura da foto). Com a câmera virada para o sul, a 1ª coluna (a variante 0) fica na DIREITA da foto.

**As buscas na conta** (o `Publicos2ANasBuscasTest`, no mundo da semente 20261003, da metrópole das rodadas (-2720, -4573)): o quartel
(a garagem, o cabideiro, o plantão, o rádio na mesa, o alojamento) a ~440; a central e os riscos da delegacia a ~130; as marcas de altura a
143; o interrogatório, a mesa chumbada e os investigadores a ~3.655; o presídio (a administração, a revista, a oficina, os riscos) a ~3.810,
a enfermaria e o raio-x da revista a ~10.800; o terminal mais perto, o internacional sem o teto do saguão, a 12.952 (o check-in, a esteira,
a serpentina, os carrinhos, o monitor, as placas, o raio-x, o pórtico, as bandejas); o balcão do portão a 17.048; o painel (no pilar) a
25.865; a fila do último voo a 31.175. Nenhum painel suspenso nem palhetas caídas a até 32.000 (na amostra do Frente2ATest, sim).

**No jogo, os prédios não ficam onde a conta diz** (a lição [[../aprendizados/o-chao-de-mentira-se-calibra-pelo-jogo]]). O que o jogo achou
da origem fixa (as rodadas 2 a 4):

| coisa | no jogo |
|---|---|
| a garagem, o cabideiro, a roupa caída, o plantão, o rádio na mesa, o alojamento e o beliche | o quartel de (-2369, 70, -4318) |
| a central, o interrogatório (24 células), a mesa chumbada, os investigadores e o quadro | a delegacia de (-2640..-2632, 71..75, -4637..-4631) |
| os riscos e o quadro despencado | a delegacia de (-3319..-3308, 64, 846..847) (na conta, a 125 da metrópole) |
| as marcas de altura | o sobrado de (-2808, 76, -4686) |
| o kit e a mancha | o quartel de (257..260, 64, -253) |
| a roupa vestida (as duas) | o quartel de (6854, 65, 10392) |
| a administração e os riscos do presídio | o presídio de (-2499..-2483, 71..72, -8802..-8785) |
| a revista, o raio-x, a oficina, a bancada e a enfermaria do presídio | o presídio de (-8919..-8891, 69..73, 4218..4241) |
| o saguão a céu aberto (653 células), o check-in, a esteira, a serpentina, os carrinhos, o monitor, as placas, o raio-x, o pórtico e as bandejas | o terminal de (7187..7354, 69..75, 3640..3667) |
| o balcão do portão e o pórtico tombado | o terminal de (3320..3500, 80..84, -20457..-20446) |
| o raio-x arrombado e o painel | o terminal de (8190..8214, 71..82, -28015..-27996) |
| a fila do último voo (959 células) | o terminal de (-22654, 79, -28543) |

**Os roteiros:** o d3-2a (a 1ª rodada no teste_d3_2a, 04:01 a 04:11, que achou os problemas; a FINAL no teste_d3_2a_b, 04:25 a 04:36: a
vitrine de 5 em 5 e as 47 coisas da origem fixa), o d3-2a-b (teste_d3_2a_c, 04:39 a 04:47: os riscos e o balcão redesenhados, na vitrine e
no mundo; as fotos que saíram no céu; a roupa vestida, a bancada da oficina, o raio-x do presídio, o beliche do alojamento) e o d3-2a-c
(teste_d3_2a_d: o painel no pilar e a fila com a câmera nas malas).
⚑ A 1ª foto de um lugar longe sai no CÉU (os chunks ainda por desenhar: o saguão a céu aberto, a revista do presídio, o balcão do portão, o
raio-x arrombado e a fila da 2ª rodada): o `sincronizar` só espera os comandos do servidor; na chegada a um lugar novo, `esperar 500` (25 s).

### A frente 3O da decoração parte 3 (31/10/2026): o /dd obras3o e os roteiros d3-3o
A indústria e a energia por fora, a mina, o transformador de poste, a cerca e a porteira da 3O ([[15-a-industria]], [[18-a-energia]],
[[20-a-mineradora]], [[08-cidades-e-estradas]]). Os comandos (o `IrNasObras3O`; proposta do agente):
- `/dd obras3o origem X Z`: a ORIGEM FIXA das buscas do "ir" (a lição da 2A: sem ela, a posição do jogador).
- `/dd obras3o ir COISA INDICE VISTA DIST ALT`: a INDICE-ésima coisa mais perto da origem; a câmera a DIST dela na VISTA (`lado`,
  `outro_lado`, `frente`, `tras`, `diagonal`, `diagonal_tras`, `cima`), ALT acima, olhando para ela. ⚑ A câmera fica no mínimo 2 acima do
  topo do mundo na coluna dela, e o alvo da cerca e da porteira é o chão do jogo (a 1ª rodada saiu dentro do barranco e preta: o relevo do
  jogo não é o da conta). As COISAS: da indústria (`bobina`, `bobina_pendurada`, `moitao`, `bomba`, `recipientes`, `carretel`,
  `carretel_mesa`, `carretel_vazio`, `placa_epi`, `placa_seta`, `placa_mao`, `placa_raio`, `seccionadora`, `seccionadora_no_portico`,
  `saque_do_cobre`, `saque_patio_inteiro`, `rombo`, `picape_do_saque`), da cidade (`seccionadora_da_cidade`), da mina (`bomba_de_drenagem`,
  `torre_de_peneiramento`, `torre_desabada`, `peneira_reserva`, `telas`, `pneu_de_pe`, `pneu_deitado`, `pneu_cortado`, `pneu_marco`,
  `carretel_mina`, `placa_epi_mina`, `placa_guarita`), da rede (`transformador`, qualquer estado, e `transformador_no_poste`, `_estourado`,
  `_caido`, `_saqueado`, `_pendurado`) e da cerca (`cerca`, a inteira, `cerca_arrebentada`, `cerca_caida`, `cerca_so_mouroes`, `porteira`,
  `porteira_fechada`, `_aberta`, `_caida`, `_so_batentes`, `porteira_estrado`). As buscas alargam: a indústria e a mina a 4.000, 16.000 e
  32.000; a rede e a cerca a 2.000, 6.000 e 16.000. ⚑ A busca da mina a 32.000 leva minutos no jogo (o `d3-3o_d` gastou 3 numa só): ponha
  a origem no meio do sítio, e ela acha a coisa a até 4.000 (o `d3-3o_e`).
- `/dd obras3o contar RAIO`: quantas de cada coisa a até RAIO, no chat e no log.
- `/dd obras3o vitrine` e `/dd obras3o vitrine ver N`: o tablado com uma fileira por bloco novo (20 fileiras, uma a cada 7 em x, a 1ª a 6
  ao sul de quem chama), cada forma e variante; o "ver" põe a câmera de frente para a fileira N.

**As buscas na conta** (o `Obras3ONasBuscasTest`, no mundo da semente 20261003, da metrópole das rodadas (-2720, -4573)): o distrito de
(-2385, -8151) a ~4.300 (a bobina, o moitão, o carretel, a placa dos EPIs, a do raio, a seccionadora); a química de (2348, 8635) a ~14.900
(a bomba, os recipientes); o saque a 18.673; a mina pequena de (4295, -5063) a ~7.500 (os pneus, o carretel); a torre na grande de
(-28498, -17233) a 28.334; o transformador a 1.359; a cerca a ~1.180 e a porteira fechada a 1.183. Nenhum rombo a até 32.000 na conta.

**No jogo, os lugares não ficam onde a conta diz** (a lição [[../aprendizados/o-chao-de-mentira-se-calibra-pelo-jogo]]: a mina de
(4295, -5063) é de poço no jogo e de encosta na conta; a grande de (2006, 26392), o contrário). O que o jogo achou da origem fixa:

| coisa | no jogo |
|---|---|
| o transformador no poste | o poste de (-544, -2812), a 2.799 |
| o estourado, o caído, o saqueado, o pendurado | os postes de (1025, -1883), (-4227, -12273), (-4058, -4818) e (-8185, -4556) |
| a cerca inteira, a arrebentada, só os mourões | (-1573, 49, -4872), (-1563, 76, -4789) e (-1529, 67, -4583), a ~1.180 |
| a cerca caída | (-769, 58, -1960) e (-4805, 70, -1826) |
| a porteira fechada, a aberta com o estrado, só os batentes, a fechada com o estrado | (-1538, 64, -4629); (-11854, 71, 2686); (2771, 68, -8215); (1742, 65, -11038) |
| a seccionadora da cidade | a subestação grande da metrópole das rodadas, em (-2223, 72, -4897) |
| a bobina, o moitão, a placa dos EPIs, o carretel, a placa do raio, a seccionadora | o distrito de (-2385, -8151): (-2753, 63, -8758), (-2773, 65, -8724), (-2774, 64, -8700), (-2846, 63, -8597), (-2834, 64, -8684) e (-2853, 65, -8646) |
| a bomba, os recipientes, a seta, a mão | o distrito de (-9339, 4539), a ~11.600 (a mão boa é a de índice 1, em (-10141, 65, 4390)) |
| a bobina pendurada | a metalúrgica de (-25678, 7336), a 26.436 |
| a seccionadora no pórtico | a química de (-17096, 8354), em (-17855, 68, 8208) |
| o saque do cobre (e o pátio inteiro) | os silos de (-21186, -17412), em (-21120, 68, -18100); a química de (14485, -20578), em (13907, 69, -20949) |
| o rombo | o lote da subestação de (4485, -31729), em (5240, 72, -31744), a 28.314 |
| o meio pneu de marco, o pneu deitado, o carretel | a mina pequena de (4295, -5063), a ~7.500 |
| o pneu cortado | a mina pequena de (-22955, -8542), em (-23411, 70, -8003) |
| a placa da guarita, a bomba de drenagem | a mina pequena de (2348, 8635), em (2875, 72, 9362) e (2848, 64, 9503) |
| a torre de peneiramento, o pneu de pé, as telas | a mina grande de (2006, 26392), em (1301, 70, 26819), a ~31.600 |

Nenhuma peneira de reserva, placa dos EPIs da oficina, torre desabada nem picape do saque a até 32.000 no jogo (na amostra do
`Frente3OTest`, sim). A porteira caída de (268, 74, -1338) não aparece nas fotos (a duna: a conferir).

**Os roteiros** (cada um num mundo novo; os 20 minutos de um roteiro, o `Roteiro.TEMPO_MAXIMO_MS`, cabem ~50 fotos perto ou ~12 longe: o
`d3-3o` esgotou antes do rombo e da mina): `d3-3o` (a vitrine, a rede, a cerca e a porteira, as subestações, a indústria e o saque: 54
fotos), `d3-3o_b` (a rede com o transformador no poste, a cerca, a porteira e as seccionadoras refeitas, duas vistas por coisa: 21),
`d3-3o_c` (as placas, o saque e o rombo: 10), `d3-3o_d` (a mina: 11) e `d3-3o_e` (a origem no meio de cada sítio: o saque de cima, o
pórtico, a placa da guarita, a oficina da grande: 12).

### A frente 3R da decoração parte 3 (31/10/2026): o /dd rua3r e os roteiros d3-3r
A fita zebrada, o cartaz colado, a barricada dos moradores, o andaime com a tela, o tapume, a caçamba de entulho, o coreto, a borracharia, a
defensa, a cruz e o ponto de táxi da 3R ([[08-cidades-e-estradas]], "A rua, a obra, a praça e a rodovia da 3R"). Os comandos (o
`IrNaRua3R` e a `VitrineDa3R`; proposta do agente):
- `/dd rua3r origem X Z`: a ORIGEM FIXA das buscas do "ir" (sem ela, a posição do jogador).
- `/dd rua3r ir CENA INDICE VISTA DIST ALT`: a INDICE-ésima coisa mais perto da origem; a câmera a DIST na VISTA (`lado`, `outro_lado`,
  `frente`, `tras`, `diagonal`, `diagonal_tras`, `cima`), ALT acima. As CENAS: a fita (`fita`, `fita_esticada`, `fita_frouxa`,
  `fita_partida`, `fita_caida`, `porta_lacrada`, `interdicao`, `interdicao_picape`, `interdicao_cavaletes`, `interdicao_caida`), o cartaz
  (`cartaz_muro`, `cartaz_fachada`, `cartaz_tapume`, `cartaz_poste`), a barricada (`barricada` e os jeitos), a obra (`andaime` e os jeitos,
  `tapume`, `cacamba`, `cacamba_tombada`, `cacamba_calcada`), o coreto (`coreto`, `coreto_parque` e os estados, `coreto_chapa`), a rodovia
  (`borracharia`, `borracharia_inteira`, `borracharia_desabada`, `borracharia_so_a_placa`, `defensa`, `defensa_ponte`, `defensa_amassada`,
  `cruz`, `cruz_capelinha`, `cruz_caida`, `cruz_duas`) e o táxi (`taxi`, `taxi_hospital`, `taxi_estacao`, `taxi_rua`, `guarita_tombada`,
  `mototaxi`). As buscas vão a 2.000, 6.000 e 16.000 (as raras, a barricada, a defensa, a interdição e a porta lacrada, a 32.000); a da
  defensa mede o chão cru a cada 32 das rodovias a até 4.000.
- `/dd rua3r contar RAIO`: quantas de cada cena a até RAIO e a mais perto (a defensa só até 4.000).
- `/dd rua3r vitrine` e `/dd rua3r vitrine ver N`: as formas dos blocos novos em 8 fileiras no chão debaixo de quem chama (0 os cartazes, 1 o
  anel e o tapume, 2 o andaime, 3 a caçamba, 4 a coluna e o pneu-placa, 5 a defensa, 6 a cruz, 7 a guarita e as vagas) e a câmera de frente
  para a fileira N.
- **As mais perto da metrópole das rodadas** (-2720, -4573), no mundo da semente 20261003 pela conta (o `Rua3RNasBuscasTest`; o que lê o
  chão pode sair em outro lugar no jogo): a fachada com cartaz a 38, o táxi a 82, o anel no poste a 84, a caçamba a 103, o coreto a 121
  (o do parque), o andaime a 181, a interdição a 190, o tapume a 263, a fita a 428, o mototáxi a 1.322, a defensa numa ponte a 1.776, a
  borracharia a 4.942, a barricada a 6.520, a cruz a 6.739, a porta lacrada a 10.419.
- **Os roteiros (8 rodadas, cada uma num mundo novo, a semente 20261003, a origem fixa):** `d3-3r.txt` (`teste_d3_3r`: a vitrine no ar e
  a cidade: o coreto, o andaime, o tapume, a caçamba, o cartaz, a fita, o táxi); `d3-3r_b.txt` (`_b`: a borracharia, a defensa, a cruz, a
  barricada, a interdição, a porta lacrada, o táxi da estação); `d3-3r_c.txt` (`_c`: a vitrine de 15 em 15 e o que as duas primeiras não
  mostraram: o andaime inteiro no quadro, o cartaz de perto, o táxi de cima, a defensa longe do trilho e seguindo a pista, a porta lacrada
  pela marca da porta); `d3-3r_d.txt` a `d3-3r_h.txt` (`_d` a `_h`: o anel no poste de perto, a capelinha, a barricada, a interdição, a
  cruz caída, a defensa amassada). A câmera de 3/4 a 4 a 18 blocos (de cima, a 6 a 14, para o táxi e a barricada); a espera de 25 s na
  chegada a um lugar novo. As nuvens: o run/options.txt com renderClouds:"false".
- **O que as rodadas ensinaram (o código mudou):** a cruz no talude (a escada e a laje a recusavam) foi para a coluna de fora do
  acostamento (1ª); a barricada, a interdição e a cruz sumiam na rua de meio bloco: a laje de baixo da pista vira a laje dupla debaixo da
  peça (4ª); a cruz caída da conta não nascia porque a lâmina da defensa ocupava a mesma coluna: a cruz não nasce onde a defensa está
  (6ª); a defensa amassada do contrato caía numa rua da metrópole, a 335 do centro, e 4 das 19 cruzes da conta, dentro das cidades das
  pontas do trecho: o `Defensas.naCidadeDaPonta` (o raio e mais 40) tira as duas de lá (7ª). Não apareceram no jogo, a até 32.000: o
  táxi da estação (o mundo do teste tem uma estação só) e as duas cruzes.

### A frente 3I da decoração parte 3 (05/11/2026): o /dd decoracao3i, a vitrine e os roteiros d3-3i
A indústria por dentro, o lixo de verdade da rua com o vento e o metrô da 3I ([[14-a-decoracao]], [[15-a-industria]], [[17-o-lixo-e-o-aterro]],
[[11-o-metro]]). Os comandos (o `IrNa3I` e a `VitrineDa3I`; proposta do agente):
- `/dd decoracao3i origem X Z`: a ORIGEM FIXA das buscas do "ir" (sem ela, a posição do jogador).
- `/dd decoracao3i ir COISA INDICE VISTA DIST ALT`: a INDICE-ésima coisa mais perto da origem; a câmera a DIST dela na VISTA (`lado`,
  `outro_lado`, `frente`, `tras`, `diagonal`, `diagonal_tras`, `cima`), ALT acima, olhando para ela. As COISAS: da indústria (`usinagem`, a
  prensa e o posto no mesmo lote; `prensa`, `prensa_sem_correia`, `posto_de_solda`, `cortina_rasgada`, `esteira`, `esteira_faltando`, `epis`,
  `andar_caido`, `domino`, `galpao_desabado`, o andar caído e o dominó no mesmo lote; `turno`, `relogio`, `relogio_arrancado`,
  `cartoes_no_chao`, `placa`), da rua (`mesas`, `guarda_sol`, `guarda_sol_caido`, `guarda_sol_na_mesa`, `casco`, `copo_lanchonete`,
  `embalagem`, `bota_fora`, `colchao_em_pe`, `sacola_grade`, `sacola_cheia`, `sacola_tronco`, `sacola_muro`, `acumulado_fachada`,
  `acumulado_grade`, `acumulado_abrigo`, `folha_grade`, `folha_vidro`, `folha_poste`, `copo_ponto`, `banca`, `barricada_moveis`; do lixo da
  cota, `saco_rasgado`, o saco que o mundo troca pelo rasgado, pelo `Rua3I.rasgado`, e `guarda_chuva_calcada` e `calcado_calcada`, os
  perdidos da calçada, só no topo inteiro, onde o mundo os põe), do presídio
  (`sacola_concertina`) e do metrô (`abrigo_metro`, `acumulado_escada`, `copo_metro`, `perdido_metro`). As buscas alargam: a indústria e o
  presídio a 4.000, 16.000 e 32.000; a cidade e o metrô a 2.000, 6.000 e 16.000 (as raras até 32.000); a cidade e o distrito mais perto
  primeiro, até bastar (os itens de cada cidade, feitos uma vez e guardados: 8 cidades).
- `/dd decoracao3i contar RAIO`: quantas de cada coisa a até RAIO, com a mais perto, no chat e no log.
- `/dd decoracao3i vitrine` e `/dd decoracao3i vitrine ver N K`: o tablado (a 6 ao sul de quem chama, uma fileira a cada 7 em x, 18
  fileiras: um bloco novo por fileira, cada variante a 2 blocos da outra; o dominó a 4, com a de pé ao lado) com o que segura cada peça (a
  parede de concreto, o alambrado, a concertina no alto do alambrado, o poste de luz, o tronco morto, a parede do lado no canto); o "ver"
  põe a câmera do oeste na janela K (3 peças) da fileira N, na distância da fileira (os miúdos a 2,5; as máquinas a 7).

**As buscas na conta** (o `Decoracao3INasBuscasTest`, no mundo da semente 20261003, da metrópole das rodadas (-2720, -4573)): na metrópole
mesma, a até ~460 blocos, as mesas (147), o guarda-sol na mesa, o casco, o copo da lanchonete e do ponto, a embalagem, o bota-fora (411), a
sacola na grade, a cheia, no tronco e no muro, o lixo acumulado da fachada, da grade e do abrigo, a folha na grade, no vidro e no poste, o
pé da escada e o copo do metrô; a banca na vila de (-4577, -4869), a 1.883; o guarda-sol aberto na vila de (-5235, -6559), a 3.212; o
distrito de (-2385, -8151), a ~4.400 (o posto de solda, a cortina rasgada, a esteira, o rolete faltando, o andar caído, a placa); a usinagem
com a prensa e o posto no de (14133, -1311), a 16.466 (e os cartões no chão); a prensa sem a correia no de (19655, 3763), a 24.802; os EPIs
e o relógio no de (2348, 8635), a ~14.900; o dominó e o galpão desabado no de (14485, -20578), a 22.780; o turno no de (4051, -21126), a
18.645; o guarda-sol caído e o perdido no metrô na metrópole de (7124, 4425), a ~13.600; o colchão em pé na de (10326, -7978), a 13.103; os
móveis da barricada na vila de (-11005, 1651), a 10.467; a sacola na concertina no presídio perto de (-2917, 13700), a 18.274; o abrigo no
metrô em (-19429, 43, 3026), a 18.355; o lixo da cota na metrópole das rodadas: o saco rasgado a 52 (127 na busca), o guarda-chuva da
calçada a 54 (82) e o calçado a 60 (54). Nenhum relógio arrancado a até 32.000 (a vitrine o mostra).

**Os roteiros** (cada um num mundo novo; a origem em cada lugar que a conta achou, a busca de cada coisa a até 4.000: a lição da 3O, a
busca longa leva minutos no jogo): `d3-3i` (a vitrine: 68 fotos), `d3-3i_b` (a indústria por dentro, 6 distritos: 20), `d3-3i_c` (a rua e o
metrô da metrópole das rodadas, a banca e o guarda-sol aberto nas vilas: 29), `d3-3i_d` (as longes: o guarda-sol caído, o perdido no
metrô, o colchão em pé, a barricada, a concertina, o abrigo no metrô: 9), `d3-3i_e`, `d3-3i_f` e `d3-3i_g` (os consertos que as fotos
pediram) e `d3-3i_h` (o lixo da cota no mundo: o saco rasgado, o guarda-chuva e o calçado na calçada, pelas buscas `saco_rasgado`,
`guarda_chuva_calcada` e `calcado_calcada`, da metrópole das rodadas: 13), `d3-3i_i` (a vitrine inteira de novo, no código final: o
mesmo `vitrine ver N K` e um `tp @s ~dx ~dy ~dz yaw pitch` relativo que põe os pés no piso do tablado e a câmera de 3/4, os miúdos a ~2,4
blocos da linha das peças, as máquinas e o relógio a 3 a 3,6, a porta-pallet de duas em duas: 69) e `d3-3i_j` (as fotos do mundo de perto:
o `ir COISA K VISTA 2 0` e um passo à frente na linha do olhar, `tp @s ^ ^ ^0.6`, a coisa no meio do quadro: 32).

**No jogo, a indústria não fica onde a conta diz** (a lição [[../aprendizados/o-chao-de-mentira-se-calibra-pelo-jogo]]: os lotes dos distritos
saem outros no chão de verdade). O que o jogo achou (os saida_d3-3i_b.log, _c e _d da pasta de build, 05/11/2026):

| coisa | no jogo |
|---|---|
| a esteira, o rolete faltando, o andar caído, a placa por dentro | o distrito de (-2385, -8151): (-2770, 63, -8652), (-2833, 63, -8747), (-2761, 63, -8650), (-2763, 64, -8661) |
| o posto de solda | o distrito de (4485, -31729), em (5186, 72, -31761), a 24.795 da origem do distrito de (-2385, -8151); nenhuma cortina rasgada a até 32.000 dele |
| a usinagem com a prensa e o posto, a prensa sem a correia | o distrito de (19785, -17549): (20447, 71, -18210) e (20431, 71, -18149) |
| os EPIs | o distrito de (2348, 8635), em (2350, 64, 9346) |
| o relógio de ponto | a entrada do distrito de (-9339, 4539), em (-10072, 65, 4515) |
| os cartões e o relógio no chão | a entrada do distrito de (32102, -10732), em (31973, 64, -11459) |
| o dominó e o galpão desabado | o armazém do distrito de (1650, -40008), em (1814, 68, -40737) |
| o turno interrompido | a metalúrgica do distrito de (16571, -28452), em (16200, 67, -29248) |
| as mesas, o casco, o copo, a embalagem, o ponto, o abrigo, a grade, o tronco, o muro, a fachada, o bota-fora, o pé da escada, o copo do metrô | a metrópole das rodadas, a até ~410 blocos (as do `Decoracao3INasBuscasTest`, no y do chão do jogo) |
| a banca e o guarda-sol na mesa | a vila de (-4577, -4869) |
| o guarda-sol aberto | a vila de (-9933, -16779), a 11.218 da de (-5235, -6559), que não tem |
| o guarda-sol caído, o perdido no metrô | a metrópole de (7124, 4425): (7375, 67, 4643) e (7113, 63, 4752) |
| o colchão em pé | a metrópole de (7676, -19995), em (7869, 64, -19632) |
| os móveis da barricada | a vila de (-11005, 1651), em (-11061, 67, 1749) |
| a sacola na concertina | o presídio perto de (-2917, 13700), em (-2909, 78, 13727) |
| o abrigo no metrô | (-19428, 54, 3025), 17 peças |
| o saco rasgado, o guarda-chuva e o calçado na calçada | a metrópole das rodadas, onde a conta diz (o lixo da rua sai das vias): o saco aberto pelo nó em (-2669, 66, -4580), a 52; o guarda-chuva fechado em (-2676, 67, -4535), a 59, e a armação em (-2727, 66, -4652), a 79; o tênis em (-2752, 65, -4624), a 60, e os chinelos a 107 e 122 |

**As rodadas** (05/11/2026; cada roteiro num mundo novo, `criando o mundo` no log de cada um): `d3-3i` (a vitrine: 68 fotos; o andar caído
da porta-pallet e a pilha de pizzas saíram como o cubo roxo do modelo que falta: o giro de 12 graus), `d3-3i_b`
(a indústria: 20; a câmera atrás do pilar e dentro do teto, os galpões escuros), `d3-3i_c` (a rua: 29; a câmera dentro das casas e atrás
do ônibus), `d3-3i_d` (as longes: 9; o metrô escuro), `d3-3i_e` (o conserto: a vitrine da porta-pallet e da embalagem com o giro de 22,5, a
indústria com a visão noturna e a câmera que para antes do primeiro bloco cheio: 26), `d3-3i_f` (a rua de novo, com a vista de cima e a de
perto, e o metrô da metrópole com a visão noturna: 44), `d3-3i_g` (as longes de novo e o turno: 15; os EPIs que o turno acrescenta só
apareceram no jogo depois do conserto do retoque, WIP 7) e `d3-3i_h` (o lixo da cota no mundo: 13; o julgamento achou o saco rasgado e
o guarda-chuva e o calçado da calçada só na vitrine: a troca do saco e o passo 5 do plano da rua agora com a foto no mundo; o 1º
guarda-chuva saiu com a câmera dentro de um prédio, valem o 2º e o 3º), `d3-3i_i` e `d3-3i_j` (a revisão do integrador, 05/11/2026: as
duas pranchas da vitrine eram da 1ª rodada, com o cubo roxo do giro de 12 graus ao fundo de 32 fotos, e a câmera longe e alta; nas do mundo,
o objeto quase não aparecia em 16. A vitrine refeita inteira e as 16 de perto; nenhum "Invalid rotation" nem "Failed to load model" nos
dois logs, e a contagem dos pixels magenta, que achou as 32 velhas, dá zero nas 131). As fotos que valem, com as legendas, estão no
legendas_3i.json da pasta de build (6 pranchas, 131 fotos).

### A frente 3D da decoração parte 3 (05/11/2026): o /dd decoracao3d, a vitrine e o roteiro d3-3d
O comércio, a casa, a obra, a praça e a escola da 3D ([[14-a-decoracao]], [[08-cidades-e-estradas]]). Os comandos (o `IrNa3D` e a
`VitrineDa3D`; proposta do agente):
- `/dd decoracao3d origem X Z`: a ORIGEM FIXA das buscas do "ir" (sem ela, a posição do jogador).
- `/dd decoracao3d ir COISA INDICE VISTA DIST ALT`: a INDICE-ésima coisa mais perto da origem; a câmera a DIST dela na VISTA, ALT acima,
  olhando para ela (o de parede, o armário aéreo, no bloco de cima do piso). As COISAS: do comércio (`padaria`, `acougue`,
  `material_de_construcao`, `balcao_refrigerado`, `forno`, `manequim`, `cofre`, `caixa_eletronico`, `cedulas_caixas`, `churrascaria`,
  `rastro`), da casa (`quintal`, `varanda`, `laje`, `quarto_de_crianca`, `armario_aereo`, `rede`, `rede_varanda`, `cadeira_de_fio`,
  `cadeira_calcada`, `churrasqueira`, `bau`, `brinquedos`), da obra (`restos`, `obra`, `betoneira`, `carrinho_de_mao`, `material_de_obra`) e
  da praça e da escola (`quadra`, `patio`, `parquinho`, `coreto`, `ambulante_praca`, `ambulante_escola`, `bandeirinhas`). As buscas alargam a
  2.000, 6.000, 16.000 e 32.000; as cidades mais perto primeiro, até bastar (os achados de cada cidade, feitos uma vez e guardados: 8
  cidades; só os prédios dos tipos que a 3D toca).
- `/dd decoracao3d contar RAIO`: quantas de cada coisa a até RAIO, com a mais perto, no chat e no log.
- `/dd decoracao3d vitrine` e `/dd decoracao3d vitrine ver N K`: o tablado (a 6 ao sul de quem chama, uma fileira a cada 7 em x, 22
  fileiras: um bloco novo por fileira e as de hoje com as variantes novas) com o que segura cada peça (a parede de concreto atrás, a parede
  alta do armário aéreo, as paredes das pontas da rede, o alambrado das pontas do cordão no alto dele, a vidraça do manequim caído); o
  balcão refrigerado em filas de três (as chapas nas pontas); o "ver" põe a câmera do oeste na janela K (3 peças) da fileira N.

**O roteiro** `d3-3d` (o mundo novo `teste_d3_3d`, a semente 20261003; gerado pelo `roteiro_3d.py` do scratchpad da frente): a vitrine de perto
(o "ver N K" e o tp relativo da 3I: os pés no piso do tablado, a câmera de 3/4 do oeste, um bloco ao norte da janela, a 2,2 a 4,4 blocos da
linha das peças) e o mundo da metrópole das rodadas (-2720, -4573): dentro dos cômodos a câmera dentro, a espera de 25 s na chegada; ao ar a
4 a 8 blocos.

**As rodadas** (06/11/2026; cada uma num mundo novo, todas com "criando o mundo" e nenhum "Invalid rotation" ou "Failed to load model" no log
do cliente): `d3-3d` (a vitrine inteira e o mundo até o armário aéreo: o roteiro tem o limite de 20 min, `Roteiro.TEMPO_MAXIMO_MS`, e parou em
91 fotos), `d3-3d_b` (`teste_d3_3d_b`: as janelas da vitrine dos 5 modelos refeitos depois da 1ª, as fotos de dentro refeitas com a altura 0,
e o mundo de onde a 1ª parou; 30 fotos), `d3-3d_c` (`teste_d3_3d_c`: a obra, a praça e a escola, as longes no fim; 24) e `d3-3d_d`
(`teste_d3_3d_d`: as caras novas pelo que as define, a rede de dentro, o quintal, a obra e as bandeirinhas de perto; 12); as três últimas
geradas pelo `roteiro_3d_bc.py` do scratchpad. A câmera do `ir` procura o rumo mais livre dos oito em volta quando a parede está perto (a 1ª
rodada saía de cima, colada na parede); a padaria, o açougue e o material de construção miram o forno, o balcão refrigerado e as pilhas.
As rodadas DE PERTO (06/11/2026, a revisão do integrador depois do merge `105118e9`, como a `d3-3i_j` da 3I; o código de `607532cd`; o
`roteiro_3d_ef.py` do scratchpad; as fotos `d3d_e_*`): o `ir COISA K VISTA 3 0` (a 3 da coisa, os pés 0,4 acima dela) e um passo à frente
na linha do olhar (`tp @s ^ ^ ^0.6` a `^1.0`). `d3-3d_e` (`teste_d3_3d_e`: as fracas e as sem foto da metrópole; 19), `d3-3d_f`
(`teste_d3_3d_f`: as longes, a cadeira na calçada e o carrinho na escola da vila, as bandeirinhas de lado e de frente; 5), `d3-3d_g`
(`teste_d3_3d_g`: as que a coluna do esqueleto ou a parede ainda tapavam, por outros rumos, `lado`, `outro_lado`, `diagonal_tras` e `tras`,
e um passo maior; 13) e `d3-3d_h` (`teste_d3_3d_h`: as bandeirinhas de baixo, olhando de 35 a 40 graus para cima; 3, só o céu: o alvo da
busca é o cordão embolado no pé do alambrado, e de lá o olhar para cima não cruza o cordão). Dentro do esqueleto, a coluna tapa: o
`outro_lado` e o `lado` caem no mesmo rumo (o mais livre dos oito), e o `diagonal_tras` às vezes encosta na coluna.

**As buscas medidas** (o `Decoracao3DNasBuscasTest`, 06/11/2026, a semente 20261003 a partir de (-2720, -4573); as 35 coisas achadas): na
metrópole das rodadas, a padaria a 220 blocos (o forno), o açougue a 232 (o balcão refrigerado), o material de construção a 168 (as
pilhas), o balcão refrigerado a 95 (o canto do
açougue do mercado), o forno a 125, o manequim a 77, o cofre a 164, o caixa eletrônico a 158, as cédulas dos caixas a 58, a churrascaria
a 235, o quintal a 129, a varanda larga a 265, a laje a 181, o quarto de criança a 144, o armário aéreo a 37, a rede a 35 (a da varanda a
273), a cadeira de fio a 33, a churrasqueira a 169, o baú a 32, os brinquedos a 35, os restos a 264, a obra a 69, a betoneira a 100, o
carrinho de mão e o material de obra a 67, a quadra a 116, o parquinho a 86, o coreto a 121, o ambulante da praça a 68; nas vilas, a cadeira
na calçada a 1.237, o ambulante da escola a 1.362, o pátio da escola a 3.137, as bandeirinhas a 3.457 e o rastro do mercado saqueado a
5.906 (a cena já é rara).

### Mais comandos (desde o M1d)
- `/dd ir_fluido FLUIDO RAIO_CHUNKS ALTURA YAW PITCH`: procura o fluido anel por anel, de cima para
  baixo, e voa até o primeiro achado. ⚠ Gera os chunks que faltam, e um raio grande demora: use
  `sincronizar` depois.
- `/dd colocar FEATURE FRENTE LADO`: põe uma feature configurada (a mesma da geração natural) no
  chão, FRENTE blocos à frente e LADO à direita. O `/place feature` do jogo, mandado pelo roteiro,
  foi recusado como comando desconhecido, sem dizer o motivo (03/10/2026).
- `/dd sinal N` e o passo sincronizar: a barreira do roteiro. O `sincronizar` só termina
  quando o servidor acabou tudo o que foi mandado antes
  ([[../aprendizados/comando-do-roteiro-so-envia]]).
- **Ângulos:** YAW aceita de -360 a 360. ⛑ Um 210 com o limite antigo de 180 fez o comando falhar
  em silêncio, e a foto saiu igual à anterior.
- **No contagem.json, desde o M1d:**
  - `fluidos`: cada fluido pelo nome; a "água" é só a comum;
  - `topo_por_bioma`: os 8 blocos de topo mais comuns em cada bioma, em %.

### Os comandos do vulcão (desde o M1h)
- `/dd ir_vulcao DISTANCIA ALTURA PITCH`: põe a câmera DISTANCIA blocos ao sul do centro do vulcão
  mais perto, olhando para ele (norte). Com distância 0, fica em cima da caldeira. Escreve o
  centro no log.
- `/dd ir_bloco BLOCO RAIO_CHUNKS ALTURA YAW PITCH`: como o ir_fluido, mas para um bloco (o
  respiradouro de uma cratera, o fogo radioativo). Com pitch abaixo de 60, a câmera recua para o
  achado ficar no meio da foto.
- `/dd erupcao RAIO`: força a erupção do respiradouro mais perto, nos chunks carregados.
- `/dd erupcao_vulcao`: força a erupção grande da caldeira do vulcão mais perto.

### Os comandos de medir (desde o M2)
- `/dd bedrock RAIO NOME` (desde 02/12/2026, o Topo do Nether, etapa 1): gera os chunks inteiros num quadrado de RAIO blocos em volta de
  quem chamou, aos poucos como o mapa (até 40 ms por tique; a `TarefaBedrock`), e conta as colunas SEM bedrock no `getMinBuildHeight()`
  (y = −64). Salva em `saida/NOME.txt`, por último (o roteiro espera com o `aguardar_arquivo saida/NOME.txt TICKS`). O esperado é 0.
  Medido em 02/12/2026: o raio 512 (4.096 chunks) em ~125 s.
- `/dd vida`: escreve a vida e a velocidade de quem chamou. Mede o dano da chuva ácida e a
  lentidão da tempestade de areia: a velocidade de andar é 0,1, e com a lentidão cai para 0,06.
  ⚠ Com a regeneração natural ligada, o jogador sara mais rápido do que a chuva fere: no teste,
  use `gamerule naturalRegeneration false` e o modo sobrevivência.
- `/dd contar BLOCO DY RAIO`: conta um bloco numa camada (DY acima dos pés), num quadrado de raio
  RAIO. Mede os portais e os blocos que caem no terremoto.
- `/dd contar_em BLOCO X Y Z RAIO`: o mesmo numa posição fixa. ⛑ Use este quando o jogador puder
  se mexer entre as contagens: no teste da chuva, ao virar sobrevivência, ele desceu um bloco, e o
  contar relativo passou a olhar a camada errada.
- **Os eventos do clima** se forçam com o `/clima` do mod Atmosfera ([[07-a-atmosfera]]).

### O medidor de repetição (desde a atualização de variação, frente 2P, 17/10/2026)
O objetivo mestre do dono ("nunca ver a mesma situação, cidade ou estrutura duas vezes andando mais de 10 km") e a autoauditoria ("As
ocorrências raras precisam permanecer raras e a decoração deve ser complementar ao ambiente") medidos pela conta, sem gerar terreno
(o estudo: `docs/design/estudos/variacao/estudo-repeticao.md`, §1 e §5; o plano: `docs/design/estudos/variacao/plano.md`, §6.3 e §11). O pacote
`com.devilsden.dev.variedade`, portado das três sondas da fase 0 (`docs/design/estudos/variacao/sondas/`):
- **`Caminhadas`**: a caminhada de 10 km de rodovia em rodovia a partir de uma vila (a próxima sorteada entre as que saem do povoado, sem
  repetir trecho; os pontos de 8 em 8), a vista (160 blocos as estruturas, 64 os veículos e os cômodos, 512 as raras de longe) e os
  centros dos círculos de 5 km do censo;
- **`Assinaturas`**: o que torna duas coisas "a mesma" (no desenho cru, `Arquiteto.desenhoCru`: idêntico, fachada, silhueta, receita e
  forma; nas obras, o hash das colunas; nos veículos, idêntico, gêmeo e parecido; nos cômodos, o arranjo, o kit e o conjunto; o arranjo do
  posto, `Estabelecimentos.Arranjo` mais o lado da loja e a oficina; o kit da vila);
- **`Medicao`**: o que cada caminhada vê, por família (as estruturas e as raras, os veículos pelo `Estacionar.veiculosDoChunk`, os cômodos
  pelo `Interiores.de` com o Volume pronto, as fontes), o resumo de muitas caminhadas e os pontos do censo;
- **`Fonte`** e **`Fontes`**: a interface das frentes novas (o contrato 8 do plano: `nome()` e `coisas(r, x0, z0, x1, z1)`, com o record
  `Coisa`) e a lista com UMA LINHA RESERVADA por fonte (`lixo`, `aterro`, `postes`, `rede`, `vidro`, `decoracao2`, `veiculos_raros`,
  `integracao`). A autoauditoria 2A (17/10/2026) escreveu seis, no pacote `variedade.fontes`: `Coleta` (o `lixo`: as lixeiras, as
  caçambas e os focos do lixo novo, o `foco_solto` longe de todo ponto; desde 05/11/2026, a 3I: o `perdido` da calçada à parte), `Aterro`, `Rede` (as subestações pela forma e as torres),
  `Decoracao2` (os cômodos, os móveis novos por ambiente, o `fora:` da complementaridade e a sala saqueada), `VeiculosRaros` (cada
  variação e o caminhão de lixo, pelo rótulo) e `Integracao` (o caminhão de lixo na rua e junto da caçamba); os `postes` e o `vidro`
  ficaram vazios (o orçamento: os testes das frentes medem). O medidor chama cada fonte chunk a chunk, nos chunks a até 64 do caminho, e
  conta os pares da mesma família a até 160 (`par:`); o aterro sanitário entrou nas raras de longe e no censo;
- **`Relatorio`**: as checagens do plano §11 (os limites duros de toda caminhada, as faixas do censo e da estrada, as catracas, as correções;
  os números de "hoje" são os do estudo, do main de 16/10/2026; desde a 2A, o orçamento de saturação, `saturacao`, e a complementaridade,
  `complementaridade`, com as catracas apertadas nos números de depois das ondas: `docs/design/estudos/variacao/auditoria.md`) e o texto.
- **O `SaisTest`** (a 2A): lê o código de todos os mods e junta os donos de cada sal (as constantes `SAL...` e a série `0xCA77_` usada
  direto); nenhum sal com dois donos, salvo os quatro repetidos de antes (`0xCA77_0020`, `0x0021`, `0x0022`, `0x0030`), na lista de exceções
  com o porquê (trocá-los mudaria os mundos).

Os comandos (no mundo do jogo, pelo `Rodovias.de`; demorados, segundos: o `sincronizar` depois deles no roteiro):
- `/dd variedade [caminhadas] [km]`: as caminhadas (3 de 10 km, se nada for dito) a partir das vilas mais perto de quem chamou; as
  checagens que furaram e o resumo (o arranjo do posto, o kit da vila, o veículo gêmeo) no chat, o relatório inteiro no log;
- `/dd variedade circulo [raio]`: o censo do círculo (5.000 blocos, se nada for dito): quantas de cada família (metrópole, base, distrito,
  presídio, aeroporto, pista de terra, bloqueio militar, quedas, feira, posto...);
- `/dd variedade postos RAIO`: os postos em volta e a cara de cada um (o arranjo, o lado da loja, a oficina), no chat e no log;
- `/dd variedade posto ARRANJO INDICE VISTA DIST ALT`: a câmera no INDICE-ésimo posto mais perto do arranjo (`classico`, `de_lado`,
  `loja_na_frente`, `duas_coberturas`, `caminhoneiro`, `pequeno`, `integrado`, `sobrado`; procura a 2, 6 e 16 km), as vistas do `/dd
  coleta ir`; a frente é a rodovia. O roteiro `variacao-pente-fino.txt` (o mundo `teste_var_pente_fino`) usa este.

O teste **`VariedadeTest`** (dev; o `testImplementation` das saídas de teste das Ruínas, do Carros e da decoração no `mods/dev/build.gradle`,
pelo `RelevoDeMentira`; 1,5 GB de memória) mede nos mundos 11 e 22 (98 × 98 km, o relevo calibrado, os estilos 25/25/25/25). A amostra
PEQUENA roda no build (10 caminhadas por mundo, sem o censo): os limites duros de toda caminhada, os postos por 10 km e o arranjo do posto
com a folga da amostra (até 1,2). A CHEIA, à mão (`gradlew.bat :dev:test --tests "com.devilsden.dev.VariedadeTest" -Dvariedade=cheia`: as 60
caminhadas e os 578 círculos da sonda), confere tudo, com o arranjo do posto até 0,8. Nenhuma checagem é de tempo (o custo só é impresso).
O mesmo teste prova o posto da 2P ([[08-cidades-e-estradas]], "Os arranjos do posto"): na regra de antes, as 4 caras e o desenho de antes.
Desde 13/11/2026 (a frente 4S), o executor dos testes do dev tem 2 GB: com a 19ª classe de busca (o `Decoracao4SNasBuscasTest`), o de 1,5
GB caiu sem memória no `VitrineDosAvioesTest` (o `Roteador`, na última leva do executor; no build inteiro de 13/11/2026, 03:33), e as 6
classes depois dele ficaram sem XML; com 2 GB, as 24 classes passam (72 casos, 14 min). Quem segura memória entre as classes (as classes
rodam no mesmo executor; o `Mobiliar` guardava até 1.500 prédios mobiliados, estáticos; desde a B1 da rota nova, até 16 MB, ~3.600 prédios) fica para investigar,
como no Carros.
**O que ele não vê** (ER §5): a luz, a textura e o modelo; o que o chunk recusa no mundo; o save reaberto. A palavra final é a foto.

### A autoauditoria final da decoração parte 3 (13/11/2026): o medidor cheio, as fotos de antes e de depois e a memória dos testes
**As fontes novas do medidor** (a lista §6: "o VariedadeTest cheio com as fontes novas"). A `decoracao3_dentro` cobre a parte 3 inteira (os
blocos do `BUFFET` ao fim do enum) em todo prédio que o mundo mobília (as plantas do `Rodovias.plantasPerto`), com o que o `Mobiliar` põe
junto (os guardados, a calçada da 3D e da 4A, o térreo da 4D, as manchas das baias da 2A, o macaco debaixo das asas da 4A): o cômodo (o
denominador dos tetos: todo cômodo de 6 células ou mais com o ambiente, com ou sem móvel), o item por cômodo, o fora da lista (o
`Interiores.ONDE_DA_PARTE_3`), as duas peças que dizem a mesma coisa no mesmo cômodo (os grupos do `MESMA_COISA` e o forro caído no cômodo
da cena do teto caído), o arranjo inteiro repetido, as cenas, o bota-fora da calçada da 3I e a garagem da 4R. E seis fontes novas, no
molde das de antes: a `decoracao3_base` (a base por dentro por base: o ambiente, o item, o fora, a partida e o paiol), a `decoracao3_metro`
(o lixo e o abrigo da 3I, a lixeira da 4A, o abrigo de mangueira da 4S, o ambulante da 4D), a `decoracao3_rua` (a rua da 3I chunk a chunk, os
miúdos da 4D e o bota-fora grande por lote vazio), a `decoracao3_industria` (a indústria por dentro por obra, o turno e o dominó), a
`ruinas3` (a 2R, a 3R, a 3O, a 4R e a 2B pelos contratos das Ruínas: a sirene, a banca, a tampa, a fita zebrada, a interdição, a
barricada, o ponto de táxi, a fita de pregos, a obra parada, os sinais de mastro, a cruz, a defensa amassada, a porteira, os marcos da base,
do distrito e da mina, o bloqueio rompido, a queda do helicóptero) e a `veiculos3_ondas` (cada tipo novo do Carros com a ficha idêntica e as
cenas: o resgate, o carro-forte, a carroça, as bicicletas, o carro na fita, a rede do caminhoneiro, o articulado, o auto de linha). O
`PorChunk` guarda a conta grande (a cidade, a rodovia) indexada por chunk. O `Relatorio.parte3` confere os tetos (até 60% dos cômodos do
ambiente; até 80% o que define o cômodo, a lista `DEFINEM`; com a folga da amostra de 2 desvios, nos ambientes com 20 cômodos ou mais: o
item de um ambiente com menos cômodos na amostra não vira checagem, e os dos consertos têm a prova à parte, a lista `TETOS` do
`AutoauditoriaDecoracaoTest`), o λ de cada cena (até 0,5 por caminhada com a folga da amostra de 3 desvios, o `comFolga`: 0,774 nas 60
caminhadas; o bota-fora da 3I e o da 4D juntos, também na catraca do medido, o `Relatorio.BOTA_FORA_POR_CAMINHADA`), a complementaridade (o
fora e a mesma coisa: 0) e as repetições (o mesmo arranjo de cômodo, o mesmo veículo novo e a mesma cena rara com o mesmo jeito: 0); o
`textoDaParte3` imprime as frações. A pequena do build confere a complementaridade de limite 0.

**O censo da parte 3** (o `CensoDaParte3`, na amostra cheia). A fonte conta o que fica a até 64 blocos do caminho, e a base, o distrito
industrial e o metrô são raros e grandes: nas 60 caminhadas, nenhuma base e nenhuma obra da indústria tinham o meio a até 64 do caminho (a
`decoracao3_base` e a `decoracao3_industria` saíram vazias, e o λ das cenas delas, 0). O censo conta o mundo inteiro dos dois sais, uma vez
por lugar, pelas mesmas contas do mundo: cada base cômodo a cômodo (o `InterioresDaBase.daBase`: os móveis saem na ordem dos cômodos, e o
`ComodoDaBase.moveis` diz quantos), cada obra da indústria (a entrada e cada lote, pela `DeQue`: a obra não publica os ambientes) e cada
metrô (o abrigo da 3I). Cada obra da indústria entra cômodo a cômodo pelo `InterioresDaIndustria.porDentro` (as contas do `noMundo` e do
`daParedeNoMundo` no quadro local, com os cômodos e o ambiente de cada um; o lugar é a obra e o cômodo, "SILOS.GALPAO": a 1ª conta, por
obra, dava a esteira em 81% dos armazéns porque o armazém tem vários galpões e cada um sorteia o dele). O `Relatorio.censoDaParte3` confere
os mesmos tetos (a mesma folga e o mesmo mínimo de 20) e a complementaridade da base; o item que a ficha mede pela peça vai no `POR_PECA`
(o baú no pé da cama: 74% dos alojamentos, 29% dos beliches; a ficha MI 5 pede 30 a 50% deles); o `textoDoCenso` imprime as frações e as
cenas por lugar. O censo de 13/11/2026: 35 bases, 82 distritos e 90 metrôs nos dois mundos; ~25 s por mundo.

**A medida cheia de 13/11/2026** (os dois mundos, as 60 caminhadas e o censo; ~8 min). A 1ª, com as fontes novas e sem nenhum conserto:
77 checagens de antes, 3 furando (o caminhão de lixo por caminhada, os caminhões longe da caçamba e a cadeira de diretor na sala de provas);
com a parte 3, 12 itens acima de 60% e 3 complementaridades (o guarda-sol na quadra, o lixo acumulado no térreo aberto, o forro no teto
caído). Com a lista do que define o cômodo e a chance de cada um no código, passavam do teto de verdade a maca do consultório, a mesa
cirúrgica, a régua da UTI, a maca da sala de curativo e as estantes do coreto; e, pelo código (poucos cômodos na amostra), as bancadas do
laboratório e a mesa do interrogatório (em todos), o tanque da área de serviço (0,85) e, no censo, os bancos do vestiário (em todos).
Depois dos consertos ([[14-a-decoracao]], "A autoauditoria final"): 123 checagens, todas passam (o número muda com os tetos que entram na lista: só o item acima de 60% vira checagem). O que não muda o mundo e
mudou o medidor: o denominador dos tetos (o cômodo de 6 células ou mais com o ambiente, com ou sem móvel: a 1ª conta só via os com móvel,
e o item que mobília sozinho o cômodo saía em todos), o que define o cômodo (`DEFINEM`, até 80%), a folga da amostra (o teto mais 2
desvios da binomial) e as duas catracas do caminhão de lixo no medido (0,567 por caminhada e 0,500 longe da caçamba: a bissecção, cada
frente na regra de antes, achou 1 caminhão a mais longe da caçamba pela 2R e 1 pela 3R; o `Relatorio.CAMINHOES_POR_CAMINHADA`). O
bota-fora (o item B.11): o da calçada da 3I em 0,28 por caminhada e o grande do lote vazio da 4D em 0,42; juntos, a mesma cena, 0,70, acima
do teto de 0,5: o do lote foi de 0,01 a 0,004 por lote (o mesmo dado; na medida final, 0,10 do lote e 0,28 da calçada, 0,38 por caminhada;
em 1.518 lotes vazios, 134 peças antes e 80 hoje, cada uma de antes: o `AutoauditoriaDecoracaoTest`).

**A volta do integrador** (13/11/2026, ~22:25). A revisão independente achou que a extensão da regra de antes do Carros vazava para os
testes do dev e devolveu oito itens médios. ⛑ A reverificação (14/11/2026): o vazamento pegou só os `:dev:test` dos builds depois do commit
`27d2817b` (20:28 de 13/11), que criou a extensão: a amostra pequena do `VariedadeTest`, as buscas e as vitrines. As medidas cheias de antes
(a 2 a 6, de 17:59 a 19:13, os `variedade_medida*.xml` da pasta `logs` do build da autoauditoria) são de antes dele e rodaram com os
consertos do Carros ligados: a 6 já dava o carro-forte arrombado em 3 caminhadas de 60, o gêmeo em 0,122, a ficha idêntica em 0 e o
bota-fora em 0,383, os mesmos números da cheia nova. A medida cheia de novo, com as três regras conferidas no dev (o `VariedadeTest` confere
antes de cada medida), ~8 min: 124 checagens, todas passam (a 124ª é a catraca do bota-fora); a ficha idêntica 0, o gêmeo 0,122 (o 0,126
é o "hoje" antigo da catraca de 0,13, não uma medida de antes), o carro-forte arrombado 0,05. O build inteiro pela vaga (14/11/2026, de 00:03
a 01:08): 226 classes, 1.266 casos, 0 falhas. Na última passada (a reverificação, 14/11/2026), o mundo mudou (o desenho e o nível do
terceiro trilho, as caixas do auto de linha): a medida cheia de novo (de 02:42 a 02:53) deu as mesmas 124 checagens, linha a linha. O build
inteiro pela vaga (de 03:05 a 04:21): 228 classes, 1.269 casos e 1 falha de tempo, o `QuedasNaMetropoleTest.oCusto` (312,5 ms de CPU na
mediana sob a carga do build, contra a trava de 300: o mesmo valor do build da 4R e do das respostas), que passa sozinho com a máquina livre
(250,0 ms; a regra da lista §7.1). O teste sozinho limpa a pasta de resultados do Carros (o Gradle apaga os XML das outras classes), e o
Carros rodou de novo pela vaga, os outros módulos em dia (de 04:29 a 05:29): 59 classes, 335 casos, 0 falhas (o `oCusto` em 250,0 ms); no
total, 228 classes, 1.269 casos, 0 falhas. O que mudou no medidor:
- **O λ das cenas** é conferido até 0,5 por caminhada com a folga da amostra de 3 desvios (o `comFolga`: 0,774 nas 60 caminhadas), e o
  bota-fora de 0,70 do B.11 passava nela: a catraca nova no medido + 0,02, no molde das raras (o `Relatorio.BOTA_FORA_POR_CAMINHADA`, 0,40;
  o medido, 0,383).
- **A obra parada**: na 1ª medida, 1 caminhada de 60 furou a repetição "a mesma cena rara com o mesmo jeito" (26 obras, 13 assinaturas
  distintas pelo tipo e pelo tamanho: um par na mesma caminhada), e a assinatura tinha passado a levar as peças no lugar delas (26 de 26
  distintas: quase não furava), sem registro aqui. Agora é o jeito que o gerador sorteia, grosso como o da barricada e o da interdição: o
  tipo, o tamanho, o fundo e o lado da vala e o rumo (o `Ruinas3`): 20 distintas de 26, a repetição 0.
- **O EPI de prontidão**: as caminhadas veem a garagem 15 vezes, 14 garagens distintas (a assinatura é o prédio e o cômodo), e o bloco em
  13 delas: os mesmos números da 1ª medida e das medidas 2 a 6, de antes do conserto, que estava ligado nesta (o `AutoauditoriaDecoracaoTest`
  já media 58% na amostra dele). Com o conserto, a chance de nenhuma das 13 perder o bloco é de ~4% (0,78 elevado a 13): é a sorte da amostra
  pequena, e ela não mostra o conserto (a reverificação, 14/11/2026: a explicação de antes, "a mesma garagem em várias caminhadas", estava
  errada). A prova é o `EpiDasGaragensDoMedidorTest` do dev: nos quartéis do quadrado das caminhadas dos dois mundos do medidor (212
  garagens), o bloco em 126 (59%; na regra de antes, 155: 73%). O item de ambiente com menos de 20 cômodos na amostra não vira checagem (o
  `MIN_COMODOS`); os 9 dos consertos têm a prova à parte (a lista `TETOS` do `AutoauditoriaDecoracaoTest`).
- **Também mudou, e fica declarado agora**: o caminhão do aterro reconhecido pela semente e não pelo objeto, na `Integracao` e na
  `Veiculos3` (o caminhão da rampa da 2ª parte da 4C é outro Carro com a mesma semente: o oráculo do limite dos caminhões de lixo fora da rua
  de cidade e o da catraca dos longe da caçamba); dois pares tirados do `MESMA_COISA` depois que a 1ª medida os achou no mesmo cômodo (o
  arquivo revirado com as caixas de arquivo, as cédulas com o cofre arrombado: "contam o mesmo saque"; a decisão é do dono). E o que a
  checagem não vê: a complementaridade "nas bases" das caminhadas lê a `decoracao3_base`, vazia (nenhuma base a até 64 do caminho; a das
  bases é a do censo e, no build, o `InterioresDaBaseTest`), e as 6 cenas de base e de indústria dão ~0 por construção; a
  `cena_atendimento_parado` da 2C não tem fonte; o `LIXO_ACUMULADO` vale no ONDE para todo andar do escritório e do shopping (o gerador só
  põe no térreo); o censo não confere a complementaridade da indústria nem conta os militares da base (o `Mobiliada.militares`); e as provas
  de antes da decoração rodam com os consertos do Carros ligados (a decoração lê os veículos do Carros pelo `Estacionar.veiculosDoChunk`: o
  mundo delas não é estritamente o do main onde ela evita as células de veículo; as digitais não mudaram). E dois avisos: a recusa da UV
  fora do quadro (o `lab/uv_no_quadro.py`, o B.1) só existe nos escritores do `gera_rua` (e da 2R, da 3R e da 4R), do `gera_mineradora`, do
  `gera_militar` e do `gera_energia`, e os outros 11 geradores com escritor próprio não conferem (hoje nenhum modelo fica fora); e o gancho
  das regras de antes da autoauditoria (o `naLinhaDoTeste` público, no código do mod) só os testes chamam: no jogo, nada.

**As rodadas** (cada uma num mundo novo, a semente 20261003, com a visão noturna): `d3-aa-antes` (`teste_d3_aa_antes`: a vitrine da 3R, a
banca aberta, a máquina de bilhetes e o portão de serviço da 2R, a carroça descansando, o carro na fita, o terceiro trilho e a correia, no
main de antes dos consertos; as três buscas do carro sem rodas pela forma, `dd ir_carro TIPO+sem_rodas+frente.N`, não acharam perto),
`d3-aa-antes_b` (`teste_d3_aa_antes_b`: a vitrine de perto, pelo `tp @s ^ ^-1 ^5` a partir do "ver", a banca pelos lados e o carro sem rodas
sem o tipo, `dd ir_carro sem_rodas+frente.N`: o sedã da leve, o hatch da quina e a picape da leve "b" achados; a quina direita não) e
`d3-aa-antes_c` (`teste_d3_aa_antes_c`: os cômodos dos tetos, pelo `/dd decoracao ir AMBIENTE N`, com a `RegraDaAutoauditoria` ligada no
jogo só para a rodada, o valor de partida dela trocado e desfeito depois; o laboratório e o coreto não acharam nenhum a até 8.000 blocos, e
o interrogatório só 2: 14 das 26 fotos ficaram no lugar da anterior, fora das pranchas) e `d3-aa-depois` (`teste_d3_aa_depois`: as mesmas
câmeras e os cômodos que a `_c` achou; os três carros sem rodas pelo lugar, `dd ir X Z 1 YAW 12`, porque a forma deles mudou e a busca pela
forma não os acha mais; a máquina de bilhetes e o portão de serviço saíram: na `d3-aa-antes`, a câmera caiu no escuro e dentro da parede). O
log de cada `/dd decoracao ir` diz os móveis do cômodo: o par de antes e depois do mesmo cômodo se confere por ele. Na de depois (21:14 a 21:27,
todas as buscas acharam): os dois interrogatórios sem a mesa (as cadeiras soltas), um consultório e uma sala de curativo sem a maca, uma
UTI sem a régua; os 3 centros cirúrgicos e as áreas de serviço ficaram com a peça; a correia e a caçamba sem o pedaço roxo e o do vizinho do
atlas, o terceiro trilho com a tábua amarela à vista. Na volta do integrador (13 e 14/11/2026, de 23:31 a 00:02): `d3-aa-antes_d`, `_e`
e `_f` (`teste_d3_aa_antes_d` a `_f`, com a regra de antes do Carros ligada no jogo, o valor de partida trocado só para a rodada e
desfeito depois): a carroça descansando da vitrine da 3C na junta de -14 (a pose da reserva: no mundo da semente, nenhuma tombada, sem
roda ou da reserva a até 24.000 da metrópole das rodadas), o hatch apreendido do pátio da delegacia e os batidos na defensa sem rodas. A
`_d` e a `_e` acharam o hatch e o sedã pela conta do mundo do dev (o `VariedadeTest.mundo`), que não bate com o do jogo ali (o pátio
noutra altura, o tp de y fixo caiu no ar; o sedã da conta não está no jogo, e a busca de todos os batidos achou outro, a 3.100 blocos): a `_f` refez o hatch pelo
`dd ir` (a altura pelo chão do jogo) e os batidos pela busca nova `carro_na_defensa_sem_rodas` (os 4 mais perto, todos com a quina na
frente). A `d3-aa-depois_b` (`teste_d3_aa_depois_b`): as mesmas câmeras (os 4 sedãs com a parede), o terceiro trilho com as câmeras da
`d3-aa-antes` (do lado de fora do trilho da via) e o auto de linha com as da `d3-4c2_i` (o mesmo, em 4193,5; -21127,5; o antes são as fotos
`d4c2i_*`; a vista de lado caiu dentro da parede, fora da prancha). Na reverificação do integrador (14/11/2026, de 02:56 a 03:00), a
`d3-aa-depois_c` (`teste_d3_aa_depois_c`): o terceiro trilho de perto com os retoques do desenho, pela câmera de lado da `_b` e mais perto
e de cima (a forma 1), a tábua caída (a forma 2, pela busca nova `terceiro_trilho_tabua_caida` do `/dd decoracao4r`: o nível 14, a 272
blocos da origem) e a via na rampa (a forma 0, pela `terceiro_trilho_na_rampa`: o nível 6, a rampa 1, a 240 blocos). As tábuas caídas
ficam à vista ao lado do trilho, uma por bloco, e a tábua deitada no trilho sobe com a via; o piscar dos isoladores não aparece numa foto
parada (a prova é a conta do desenho). As legendas: `legendas_aa.json` da pasta de build (11 pranchas, 101 fotos).

**A memória dos testes.** O executor dos testes do Carros precisou de 6.144 MB e do `forkEvery` de 40 (a 2ª parte da 4C). A causa: o Carros
guarda contas de mundo em mapas estáticos pela semente (a frota da cidade, o bairro, as cenas das frentes, os planos dos aviões, das quedas
e das pistas de terra), que seguram as plantas e os volumes do mundo da classe que os encheu; o `DevilsDenCarros.esquecerOMundo` solta a
maioria, muitas classes não o chamam, e os planos dos aviões, das quedas e das pistas de terra ninguém soltava. A `EsquecerDepoisDaClasse`
(dos testes do Carros, registrada sozinha pelo `junit-platform.properties` e pelo `META-INF/services`, com a `NaRegraDeAntesDaAutoauditoria`)
solta tudo depois de cada classe. ⛑ Os recursos de teste do Carros vão também para o classpath de teste do dev (o `dev/build.gradle` põe a
saída de teste do Carros nele): as duas extensões correm nas classes do dev. A da regra de antes só põe na regra as classes do pacote
`com.devilsden.carros` (a volta do integrador, 13/11/2026: antes, o medidor e as buscas do dev mediam o Carros sem os consertos), e o
`VariedadeTest` confere as três regras antes de cada medida. A memória e o `forkEvery` ficam
como estavam ([[09-os-carros]], "A autoauditoria final"): o histograma do build inteiro de 13/11/2026 (o `histograma_executor.sh` da pasta
de build da autoauditoria: o `GC.class_histogram` de cada executor a cada 150 s, depois de um GC completo) mostrou que, mesmo com a
extensão, o vivo do executor do Carros cresce ~150 MB por minuto dentro de um fork (de 0,6 a 3,9 GB em 23 min; o fork seguinte, de 0 a 2,1
GB em 13 min), e o que cresce é o mundo das Ruínas: 7 milhões de `double[]` (1,3 GB), 5,5 milhões de `Sinalizacao$Bloco`, 4,2 milhões de
`Sinalizacao$Pintura`, 2,7 milhões de `Predio`, 1,8 milhão de `Trecho` e 1,2 milhão de `Povoado`, e os nós do JSON dos modelos. Os mundos de
cada classe ficam presos por outros guardados estáticos (há 16 mapas estáticos que não são fracos no Carros e nas Ruínas, fora os que a
extensão solta). Achar o dono pede um heap dump do executor perto do fim do fork e a análise das raízes (o caminho até o mapa): fica
para depois; o `forkEvery` de 40 é o que segura o teto. **O dono foi achado na B1 da rota nova (28/11/2026)**: o
`IndustriasDoMundo.POR_MUNDO` (um mapa fraco pelo `Rodovias` cujo valor segurava a chave) e um campo estático de teste; consertados,
o executor do Carros desceu para 3.072 MB, um só (a seção "A memória dos testes e os guardados por bytes", mais abaixo).

### Os comandos das estradas (desde o M3a)
Os três saem da conta das Ruínas ([[08-cidades-e-estradas]]): acham o lugar sem gerar terreno.
- `/dd povoados RAIO PASSO NOME`: o mapa dos povoados e das rodovias num quadrado de lado 2×RAIO,
  um pixel a cada PASSO blocos, em `saida/NOME/`:
  - `povoados.png`: os biomas apagados, as rodovias em preto, as metrópoles em vermelho, as vilas
    em laranja e as ruínas em branco, com a legenda; desde o M4A1a, também a malha ferroviária
    (MalhaFerroviaria): as linhas em vinho, os ramais em ocre tracejado, os pátios (um por metrópole com trem,
    com o tronco de onde as linhas saem) em lilás; desde o M4A1d, os aeroportos (AeroportosNoMapa, só pelo sítio, sem
    medir o chão): a cerca em azul-claro, a pista em branco e o acesso tracejado até a cidade;
  - `povoados.json`: quantos de cada (e por 100 km²), os km de rodovia e a distância de cada ponto
    até a coisa mais perto (povoado ou estrada): a média, o 95º percentil e o maior vazio; e, em
    `ferrovia`, os km de linha, de ramal e de pátio, os pátios, as metrópoles com pátio e as vilas com
    ramal e "ao lado" ([[10-a-ferrovia]]); em `aeroportos`, quantos (regionais e internacionais), as metrópoles grandes e
    os motivos dos candidatos a sítio recusados ([[12-os-aeroportos]]).
- `/dd ir_estrada ALVO VISTA DISTANCIA ALTURA PITCH`: põe a câmera na rodovia mais perto que sirva
  ao ALVO:
  - `qualquer`, `ponte`, `corte`, `aterro`, `destruida`, `coberta`, ou o nome de um bioma
    (`deserto_queimado`, `ermo_de_pedra`…);
  - `rua`: uma rua de vila (M3b) ou de metrópole, a até 400 blocos;
  - `avenida`: uma avenida de metrópole (M3c3), a até 400 blocos;
  - `chegada` (M3c3): 6 blocos antes do fim de uma rodovia que termina numa metrópole a até 1.500
    blocos, olhando para a cidade;
  - VISTA `frente`: DISTANCIA blocos para trás, no meio da pista, olhando ao longo dela;
  - VISTA `lado`: DISTANCIA blocos para o lado, olhando para a estrada;
  - ALTURA conta a partir do asfalto. O log escreve onde foi ("[dd] estrada (ALVO) em (x, z)…").
  ⚠ O alvo `ponte` mede o terreno cru: as pontes sobre crateras e ravinas não entram na busca.
- `/dd ir_povoado TIPO ALTURA YAW PITCH`: voa até o centro do povoado mais perto do TIPO (`vila`,
  `metropole` ou `ruina`), com a câmera do ir_bloco.
- `/dd nascer` (a J1, 26/11/2026): onde o jogador nasce. A linha `[nascer]` do mundo (o modo, o alvo, o ponto, as recusas, os chunks
  lidos e o tempo da escolha; a desta sessão ou a salva no mundo, `data/devilsden_nascer.dat`), o ponto do `level.dat` com o ângulo e a
  regra `spawnRadius`, onde quem chamou está e a conta de hoje (a dificuldade de AGORA: o ponto do mundo não muda com ela). Os roteiros
  `j1-*` o chamam logo depois do `mundo`.
- `/dd ir_predio TIPO INDICE VISTA DISTANCIA ALTURA PITCH` (desde o M3c1): põe a câmera no prédio de
  número INDICE (0 é o mais perto de quem chamou) do TIPO: casa, sobrado, esqueleto, muro, praca e,
  desde o M3c2, os estabelecimentos (loja, farmacia, conveniencia, posto, mercado, hospital,
  delegacia, escola, shopping, igreja, bombeiros, galpao); desde o M3c3, torre, edificio,
  estacionamento e parque; e `desabado`, qualquer prédio que desabou de um lado (a vista olha o lado
  que caiu, e o log diz o lado, o andar da quebra e quanto do prédio caiu):
  - procura nas vilas, nas ruínas (os estabelecimentos soltos) e na beira das rodovias (os postos),
    a até 1.500 blocos; se não achar, a até 4.000 e a 8.000 (⛑ 06/10/2026: na 1ª rodada do M3c2, o
    shopping, o galpão e a conveniência não estavam a 1.500 da vila). A busca longa gera nada, mas a
    ida até lá gera os chunks: `sincronizar` e `esperar` mais;
  - VISTA `fora`: DISTANCIA blocos à frente da fachada, olhando para ela. ⚠ No lote de casa, até 8 ou 9
    blocos: mais longe, a câmera cai dentro do prédio do outro lado da rua;
  - VISTA `dentro`: no meio do térreo, olhando para o fundo (onde fica a escada);
  - VISTA `fundo` (M3c2): DISTANCIA blocos atrás do prédio, olhando para ele (a quadra da escola, o
    pátio da delegacia);
  - VISTA `quina` (M3c2): na diagonal da quina da frente, olhando para o meio do prédio: mostra duas
    fachadas. ⚠ No lote de casa, a quina cai no vizinho: use `fora`;
  - VISTA `saguao` (M3c3): 5 blocos antes do meio do lote, olhando para o meio: na torre, o saguão e o
    núcleo com a porta da escada. ⚠ `dentro` na torre cai na parede do núcleo, que fica no meio;
  - ⚠ o INDICE conta do lugar de quem chamou: dois `ir_predio` seguidos, com índices diferentes, podem
    cair no mesmo prédio (⛑ 06/10/2026, rodada 1 do M3c3). Volte antes ao mesmo lugar (por exemplo,
    `/dd ir_povoado metropole 80 0 90`, que põe a câmera em cima do centro);
  - o log escreve o lote, os andares, o estilo, o estado e a fachada.
- `/dd estabelecimentos RAIO NOME` (desde o M3c2): os estabelecimentos a até RAIO blocos, sem gerar
  terreno, em `saida/NOME/estabelecimentos.json`: o tipo, de onde (`vila`, `solto` ou `rodovia`), o
  centro, o lote, os andares, o piso, o estado, a fachada e a distância; quantos de cada tipo; e o
  que aconteceu com os candidatos a posto até ali (quantos, e por que cada um ficou fora: na ponta
  ou com a estrada destruída, sem lugar do lado, pista inclinada, chão longe do asfalto, perto de
  outra coisa).
- `/dd planta NOME` (desde o M3b): a planta da vila (ou, desde o M3c3, da metrópole) mais perto, sem
  gerar terreno, com as avenidas mais largas e o canteiro, em
  `saida/NOME/`:
  - `planta.png`, 2 pixels por bloco: as ruas com a calçada, a praça, os lotes pintados pelo tipo de
    prédio (casa, sobrado, esqueleto, muro e, desde o M3c2, cada estabelecimento com a sua cor), as
    explosões em vermelho e as rodovias em preto (na metrópole, só até a primeira rua, onde terminam);
  - `planta.json`, quantos prédios de cada tipo e de cada estilo.
- Os comandos do loot (desde o M3d, em ComandosLoot):
  - `/dd loot CATEGORIA VEZES NOME`: sorteia a tabela da categoria (ou `todas`) VEZES vezes e grava em
    `saida/NOME/loot.json`, por categoria, em quantos por cento dos guardados cada item aparece, o total
    de cada um e quantas pilhas sai por guardado. Diz também se a tabela não existe;
  - `/dd baus RAIO NOME`: os guardados dos prédios a até RAIO blocos, pelo desenho de cada um (sem gerar
    terreno), em `saida/NOME/baus.json`: por tipo de prédio, quantos prédios, quantos com guardado,
    quantos guardados, quantos saqueados e quantos barris;
  - `/dd ir_bau TIPO INDICE PITCH`: a câmera 2 blocos na frente do guardado mais baixo do prédio de
    número INDICE do TIPO (só os que têm guardado), olhando para ele;
  - `/dd abrir_bau`: abre o guardado do último ir_bau, como o jogador abriria (o jogo sorteia o loot
    na primeira vez); a foto mostra a tela do baú. `/dd fechar` fecha a tela.
- Os comandos dos carros (desde o M4a, em ComandosCarros; ver [[09-os-carros]]):
  - `/dd carros RAIO NOME`: os carros a até RAIO blocos, pela conta (sem gerar terreno), em
    `saida/NOME/carros.json`: por lugar (rodovia, rua, avenida, estacionamento, mercado, shopping,
    posto), por tipo e como estão (capotados, de lado, na diagonal, batidos, em engarrafamento, sem pneus,
    sem rodas, portas, vidros, ferrugem, na laje, amassados, amassados pesados, engavetados, no poste, na
    calçada; os batidos não contam o do poste, e a laje não conta a moto da calçada: as contagens ficam
    comparáveis com as rodadas de antes de 07/10/2026);
  - `/dd ir_carro FILTRO INDICE VISTA DIST ALT`: a câmera a DIST blocos do carro de número INDICE (do
    mais perto ao mais longe) que passa no FILTRO, ALT blocos acima do chão dele, olhando para o meio
    dele. FILTRO: qualquer, rodovia, rua, avenida, estacionamento, posto; o tipo (hatch, seda, picape, van,
    picape_dupla, policia, ambulancia, onibus, caminhao_bau, caminhao_tanque, caminhao_aberto, basculante,
    bombeiro, moto, bicicleta), escolar, giroflex, duas_rodas, na_frente (o veículo na frente do prédio
    dele), no_poste (o carro batido no poste de luz), na_calcada (a moto ou a bicicleta na calçada), bicicletario (a bicicleta presa num
    bicicletário da vila); a pose
    dos de quatro rodas (capotado, de_lado, na_diagonal, virado, no_talude, no_corte,
    na_areia); fila, batido (sem o do poste), torto_na_subida, aro, sem_rodas, porta, porta_malas, sem_porta,
    sem_vidro, inclinado, laje (sem a moto da calçada); os amassados (amassado, frente_pesada,
    traseira_pesada, engavetado, teto_amassado, lado_amassado, raspado, e "zona.forma", como frente.2: o
    argumento é uma palavra, o "=" não passa).
    A mensagem diz também a pose e os amassados do carro.
    VISTA: frente, tras, esquerda, direita, diagonal, diagonal_direita, diagonal_tras, cima e aberta (do
    lado da porta aberta; por trás, se é o porta-malas). Procura a até 400 blocos; das rodovias, a até 6 km.
- Os comandos do mobiliário das ruas (desde o ajuste do M4a, em ComandosRuas; ver [[08-cidades-e-estradas]]):
  - `/dd mobiliario RAIO NOME`: o mobiliário a até RAIO blocos, pela conta (sem gerar terreno), em
    `saida/NOME/mobiliario.json`: quantas peças de cada tipo (semáforo, cruzamento, faixa, pare,
    pedestre, atencao, ponto_metropole, ponto_vila, bicicletario), como está cada uma (por estado), quantos blocos
    planejados, quantas colunas pintadas e se a PARE vai com a palavra. A conta acha também o que ainda
    não foi construído (o mobiliário só nasce no chunk gerado depois do mod);
  - `/dd ir_rua TIPO INDICE VISTA DIST ALT`: a câmera a DIST blocos da peça de número INDICE (da mais
    perto à mais longe) do TIPO, ALT blocos acima do pé dela, olhando para ela. TIPO: semaforo,
    semaforo_caido, semaforo_torto (a cabeça torta ou o poste amassado), semaforo_amassado,
    semaforo_estrutura, semaforo_braco, cruzamento (o meio de um cruzamento com semáforo), faixa, pare,
    pedestre, atencao, atencao_rodovia, pare_rodovia, ponto_metropole, ponto_vila, bicicletario e
    bicicletario_torto (algum arco torto ou caído); desde as juntas do poste (07/10/2026), semaforo_partida (a
    ponta do braço partida), semaforo_caido_toco (o caído com o pé encostado no toco), ponto_estrutura (o abrigo só com
    os pilares e a viga) e os postes de luz das rodovias, das ruas e das avenidas pelo estado: poste_inteiro (o
    cotovelo, o braço e a luminária pendurada; a frente é o lado da pista e o alvo fica 4 acima do pé), poste_caido,
    poste_toco e poste_batido; e, desde 07/10/2026, preferencia (a placa de dê a preferência das bocas da
    rotatória). VISTA: frente (a
    placa e o semáforo olham para quem chega; o abrigo, para a rua; a faixa, para fora do cruzamento),
    tras, esquerda, direita, diagonal, diagonal_esquerda e cima. Procura a até 1.500 blocos e, se não
    achar o bastante, a até 4.000;
  - `/dd comparar_pare INDICE`: ao lado da PARE inteira de número INDICE, põe a outra PARE (desde
    07/10/2026 a do mundo é a escrita, com STOP; a outra é a sem palavra), com a mesma ferrugem e a mesma
    furada, e leva a câmera para a frente das duas. ⚠ Escreve no mundo de teste;
  - `/dd postes N` (desde 07/10/2026, em VitrineDosPostes; ver [[08-cidades-e-estradas]], "As juntas do poste"): a
    vitrine das juntas do poste, 16 peças numa fileira 10 blocos à frente de quem chamou, a cada 6 blocos, numa faixa
    de calçada com o ar limpo em cima: 0 o poste de luz inteiro, 1 caído (no toco), 2 o toco, 3 e 4 o batido meio e
    forte (as peças do PostesDeLuz); 5 o semáforo com o braço da avenida (a segunda cabeça na abraçadeira), 6 o torto
    com a ponta partida (a cabeça no chão), 7 só a estrutura (a abraçadeira vazia), 8 o caído partido no toco, 9 o
    caído arrancado, 10 o sumido (o toco); 11 o abrigo só com a estrutura; 12 a luminária da praça no poste, 13 a cruz
    da igreja, 14 o poste do estacionamento, 15 o poste partido dos lotes (2 de cano e o alto com as lascas, desde a
    revisão de 07/10/2026). Desde as juntas em toda parte (07/10/2026), 25 peças: os postes da rotatória são os da rua (0
    a 4); 16 o mastro do aeroporto com a coroa de uma barra, 17 com a de duas (uma luminária caída, a abraçadeira vazia),
    18 o toco do mastro, 19 o mastro caído com a luminária caída na ponta, 20 a biruta caída (os mastros mais baixos que no
    aeroporto, pelo PlantaDoAeroporto.pecas), 21 a luz de aproximação quebrada, 22 o poste partido da cerca do aeroporto,
    23 o totem do metrô caído (o pé arrancado, o cano no chão e o painel) e 24 o mastro da passagem de nível sem o topo (o
    toco). A câmera fica de 3/4 (da frente e da esquerda) na peça N. Os desenhos que
    o blockstate sorteia pela posição variam de peça para peça. ⚠ Escreve no mundo de teste;
  - `/dd placas TIPO` (desde 07/10/2026): o mostruário da ferrugem das placas. Seis placas do TIPO (pare,
    pare_escrita, pedestre, atencao, onibus, passagem e, desde a rotatória, preferencia), 8 blocos à frente, na altura de
    quem chamou, numa faixa de
    calçada: da esquerda para a direita, a ferrugem 1, 2 e 3 e as mesmas furadas; a câmera fica de frente.
    Chamado do alto, o fundo é o céu. ⚠ Escreve no mundo de teste.
- Os comandos da ferrovia (desde o M4A1a, em ComandosFerrovia; ver [[10-a-ferrovia]]):
  - `/dd ferrovia perfil RAIO NOME`: o perfil das linhas e dos ramais a até RAIO blocos, pela conta (sem gerar
    terreno; o chão é o cru, do gerador), em `saida/NOME/ferrovia_perfil.json`: os km de linha, de ramal e de
    pátio, a parte de cada obra (leito, túnel, viaduto), os túneis por km, as passagens por tipo (nível, por
    cima, por baixo, cortada), a maior subida, o custo (as medidas do chão antes e depois, e o tempo) e cada
    trilho. Mede o relevo de verdade antes de fechar a subida de 1 em 40.
- `/dd cancela vitrine` (desde o M4A1a, em ComandosCancela; ver [[10-a-ferrovia]]): ao lado de quem chamou (para +x e
  +z), num chão plano posto pelo comando, as fileiras da sinalização da passagem de nível: a lança abaixada em 0, 17,
  33, 45, 70, 135 e 200 graus (o "qualquer ângulo" do dono); a levantada, a quebrada (o toco e o pedaço no asfalto),
  a caída no chão, a sem lança e as desbotadas; o mastro sem o topo, o derrubado e o ausente, o sinal quebrado e o que
  falta uma luz, a cruz desbotada, a meia e a torta, o mastro de 2 postes e a passagem sem cancela; a placa de aviso
  inteira, torta, caída, toco e furada. Mais duas passagens planejadas pela conta (a FECHADA, com o trilho a 60°, e a
  ABANDONADA, a 40°) numa rodovia reta de teste, com as placas de aviso nas duas mãos (o trilho é um risco de
  cascalho). Em todos os mastros, o sinal e a cruz olham para a frente da caixa de cada lança, como na passagem
  planejada (⛑ 07/10/2026: olhando todos para o norte, a vitrine escondia a lança levantada atravessando a luz). Leva a
  câmera para a frente da primeira fileira e diz onde ficam as outras. ⚠ Escreve no mundo de teste.
- `/dd perfil X Z DX DZ PASSOS NOME` (desde o M3c3): o chão ao longo de uma linha, de (X, Z), PASSOS
  passos de (DX, DZ) (cada um de -1 a 1), nos chunks já gerados, em `saida/NOME/perfil.csv`: em cada
  ponto, o topo (com os prédios), o chão firme, o chão cru do gerador, o chão aplainado que a
  metrópole pede, o prédio do lote (o tipo e o piso) e a rua mais perto (a distância e a altura do
  asfalto). O log diz quantos pontos fora dos lotes e das ruas ficaram com o chão diferente do
  aplainado. ⛑ 06/10/2026: mostrou que os degraus de terra ao lado de uma avenida eram a subida do
  morro, e não erro do aplainamento.
- Os comandos da ferrovia (desde o M4A1a, em ComandosFerrovia; ver [[10-a-ferrovia]]):
  - `/dd ferrovia vitrine`: põe todos os blocos da ferrovia numa grade a leste e ao sul de quem chamou,
    sobre um chão de cascalho, para a foto: as 76 formas do bloco dono nos níveis 2, 8 e 16 px, de madeira e
    de concreto; a passagem de nível; os para-choques; os trilhos soltos; a treliça; os trechos (as
    retas, as diagonais, a virada, a agulha) e, desde a via contínua (07/10/2026), as quatro rampas a partir de
    x + 160, z + 70 (a reta subindo 1 px por bloco, a do metrô 2 px por bloco, a diagonal e a virada de R = 48
    subindo 1 px por passo: o trilho de cada dono começa onde o de trás acaba). Desde o lastro contínuo (08/10/2026), o
    só o lastro: as 76 formas só com o lastro nos níveis 2, 8 e 16 px (três painéis a partir de z + 128) e as mesmas
    quatro rampas com o meio arrancado, a partir de x + 160, z + 108 (a reta e a do metrô em z + 108 e z + 114, a diagonal
    em x + 206, z + 104, a virada em z + 122: inteira, só os dormentes, só o lastro e inteira de novo; na virada, as curvas
    só com o lastro), para a foto do lastro sem degrau ao lado da via inteira. Desde a beira da via (08/10/2026), as oito
    rampas ganham a beira inteira (VitrineDoTrilho.beira, a conta do plano: a coroa de fora do dono, o ombro e a berma no
    lastro e no cascalho inclinados), para a foto da beira sem as marcas de 2 px. ⚠ Escreve no mundo de teste (limpa o
    ar acima).
- Os comandos da ferrovia construída (desde a rodada 2 do M4A1a, em IrNaFerrovia; ver [[10-a-ferrovia]]):
  - `/dd ferrovia ir TIPO INDICE VISTA DIST ALT`: como o `/dd ir_carro`, voa até o INDICE-ésimo lugar mais perto do
    TIPO (nos trilhos a até 1.500 blocos e, se não acha, a até 6.000) e põe a câmera a DIST blocos dele, ALT acima do
    topo do lastro, olhando para ele. TIPO: patio (o meio da via principal), passagem (ou nivel: o cruzamento de nível),
    por_cima, por_baixo, cortada, tunel (a boca), viaduto, trelica, vao_caido, boca_entulhada, ramal (a agulha),
    para_choque, reta (o meio de uma perna em x ou z), diagonal, curva (o meio de uma corda) e arrancado; desde a via
    contínua (07/10/2026), também rampa (o meio de um trecho de leito subindo a 80% ou mais da subida máxima por 64
    blocos, um a cada 200), rampa_curva (o mesmo numa corda), divisa (a borda de um passo, numa rampa, em que o dono
    muda de bloco: o trilho de cima emendando no de baixo) e crista (a virada do greide linear, com a curva vertical);
    desde o lastro contínuo (08/10/2026), so_lastro (o meio de um pedaço arrancado só com o lastro numa reta ou
    diagonal, com o lastro subindo 2 px ou mais de uma ponta à outra: onde as camadas de antes faziam o degrau) e
    so_lastro_curva (o mesmo numa corda: a curva arrancada fica sempre só com o lastro); da revisão dele (08/10/2026),
    cortada_beira (na passagem cortada, de cada lado, o primeiro dono da beira da rodovia: a laje do só o lastro acaba e
    ficam as camadas, para a laje não passar por cima do talude da rodovia; desde a beira da via, o lastro inclinado da
    coroa); desde a beira da via (08/10/2026), rampa_diagonal (a rampa numa perna diagonal: a coroa de fora do dono aparece
    além da laje, e o ombro e a berma correm em zigue-zague); o arrancado continua dando qualquer pedaço
    arrancado. VISTA: ao_longo (de trás, ao longo da via), contra, lado, outro_lado, diagonal e cima. Diz
    o trilho, a estação e a altura;
  - `/dd ferrovia contar RAIO NOME`: a ferrovia a até RAIO blocos (até 4.096), pela conta (sem gerar terreno), em
    `saida/NOME/ferrovia_contagem.json`: os km por papel e por obra (com as pontes de concreto, as sobre a rodovia e as
    treliças), as passagens por tipo, os vãos caídos, os túneis (as bocas entulhadas e os desabamentos), os pedaços
    arrancados e, pelo plano de cada chunk do quadrado (PlanoDaFerrovia), as colunas que a construção põe (por obra,
    por faixa, os donos por estado, as colunas na rodovia), os trilhos soltos e as sinalizações; e o custo (as medidas
    do chão antes e depois, e o tempo). Os números da rodada 3 saem daqui.
- Os comandos do metrô (desde o M4A1c, em IrNoMetro; ver [[11-o-metro]]):
  - `/dd metro ir TIPO INDICE VISTA DIST ALT`: como o `/dd ferrovia ir`, voa até o INDICE-ésimo lugar mais perto do
    TIPO (nas metrópoles com metrô a até 3.000 blocos; se não acha, a até 9.000 e depois a até 20.000, para o afundamento
    raro) e põe a câmera a DIST blocos dele,
    ALT acima da referência (o topo do lastro; o piso da plataforma, da ilha ou do mezanino; o chão do topo do acesso;
    o asfalto do afundamento), olhando para ele. TIPO: estacao, plataforma (a da rasa), ilha (a da funda), mezanino,
    baldeacao (a ilha da funda, onde a escada da rasa chega), tunel (a vala da rasa), tubo (o da funda), acesso (a boca
    na avenida), praca (a escada da estação da praça: desde a rotatória, 07/10/2026, a que sobe no canto da praça),
    escada (de dentro, no patamar de baixo), desabamento (o cortado), monte,
    afundamento, arrancado, so_lastro (o arrancado só com o lastro numa rampa, subindo 2 px ou mais: o lastro contínuo,
    08/10/2026), ponta_caida e fim (o para-choque do rabicho). VISTA: ao_longo (de trás, ao longo da linha),
    contra, lado, outro_lado, diagonal e cima. Debaixo da terra, DIST pequeno (a estação tem 14 de largura por dentro) e
    o modo espectador (a câmera atravessa a terra até o vão). Diz a linha, a classe, a cor e a fileira. Desde os trens
    parados do metrô (07/10/2026, VagoesDoMetro no mod Carros; [[11-o-metro]], "Os trens parados"), mais os TIPOs vagao (o
    meio de um vagão, a referência é o piso dele; diz a cena, a cabine, se está fora do trilho ou tombado e as portas de cada
    lado: F fechada, M meio aberta, C caída, A aberta), vagao_tombado, trem_do_metro (o meio de um trem, qualquer cena),
    trem_na_estacao, trem_no_tunel, trem_descarrilado e trem_no_desabamento;
  - `/dd metro contar RAIO NOME`: o metrô das metrópoles a até RAIO blocos (até 12.000), pela conta (sem gerar
    terreno; faz as plantas que faltam), em `saida/NOME/metro_contagem.json`: as metrópoles da área, as do raio do
    metrô e as com metrô; por cidade, as linhas (o eixo, a classe, a cor, o comprimento, de quanto a quanto abaixo do
    asfalto, as estações), as estações por tipo, os acessos (avenida ou praça, a cobertura, o totem, os entulhados) e o
    estrago; os trens parados de cada cidade (os pedidos, os sem lugar, os que trocaram de cena, os encurtados, as cenas, os
    trens e os vagões); o total (com os trens por cena, os vagões, os tombados, os fora do trilho e as portas por estado);
    os blocos que o plano põe, por material (PlanoDoMetro, chunk a chunk), e o custo (o tempo das plantas, as medidas do
    chão antes e depois, o tempo do plano por chunk e o dos vagões por cidade).
- Os comandos dos aeroportos (desde o M4A1d, em IrNoAeroporto; ver [[12-os-aeroportos]]):
  - `/dd aeroporto ir TIPO INDICE VISTA DIST ALT`: voa até o INDICE-ésimo lugar mais perto do TIPO (nos aeroportos a até
    4.000 blocos e, se não acha, a até 16.000) e põe a câmera a DIST blocos dele, ALT acima de H (o pavimento), olhando
    para ele. TIPO: pista (o meio), cabeceira (os números; as duas pontas), saida (a marca de espera), taxiway, patio,
    terminal, torre, hangar, carga, bombeiros, tanques, estacionamento, portao, acesso (80 blocos fora da porta), cerca (o
    meio do fundo), cratera, biruta, aproximacao (as luzes de aproximação), luz (de borda) e, desde o ajuste do M4A1
    (07/10/2026), os veículos do pátio do mod Carros (NoAeroporto): equipamento (o primeiro veículo de cada grupo: a escada ou a
    fila), escada (o caminhão da escada de embarque), escada_na_porta (a de frente para o eixo, com a plataforma na porta), fila
    (o primeiro da fila de bagagem), trator e carreta; antes, equipamento eram os blocos de 1 m da carreta e da escada; desde
    as juntas em toda parte (07/10/2026), os postes: mastro (os mastros de luz do pátio), mastro_inteiro (a coroa com as
    luminárias penduradas), mastro_toco, mastro_caido (no chão, com a luminária caída na ponta), biruta_caida,
    aproximacao_quebrada e cerca_toco (o poste partido da cerca, no trecho só com os tocos); desde o M4A2e1 (08/10/2026),
    acidente (o meio do caminho do acidente de avião: diz o tipo, o porte, o caminho, o corredor e o fogo) e aviacao_geral (o
    lugar na frente de cada hangarzinho). VISTA,
    pela pista: ao_longo (de trás, ao longo dela), contra, lado (do lado da cidade), outro_lado, diagonal e cima. Diz a classe,
    o centro, H, o comprimento da pista e os números;
  - `/dd aeroporto contar RAIO NOME`: os aeroportos a até RAIO blocos (até 16.000), pela conta (sem gerar terreno), em
    `saida/NOME/aeroporto_contagem.json`: o sítio (a folga até a cidade, o rumo, os candidatos recusados), H e o desvio do
    chão cru do gerador até ele (numa grade de 32: a média, o p90, o p99 e o maior), a pista e os números, a taxiway, os
    prédios, as explosões, as crateras por tipo, a mobília por estado, a superfície de cada coluna da cerca (o material, a
    tinta, o rachado e o buraco), os lugares de avião, os motivos dos candidatos recusados no jogo todo e o custo (as
    medidas do chão antes e depois, e o tempo). Rodado logo depois de criar o mundo perto de uma metrópole com aeroporto,
    mede a primeira visita. Desde o ajuste do M4A1, também os veículos do pátio de cada aeroporto e o total
    (`veiculos_do_patio`: por tipo, por cena, de rodas e tombados); desde o M4A2e1, o acidente de cada aeroporto (`acidente`: o
    tipo, o porte, o toque, o comprimento, a meia largura, o raio do fogo e a cratera), o total por tipo (`acidentes`), os lugares
    de avião por tipo (`lugares_de_aviao_por_tipo`) e a fuligem na superfície.
- Os comandos da rotatória do centro da metrópole (desde 07/10/2026, em IrNaRotatoria; ver [[08-cidades-e-estradas]]):
  - `/dd metropole ir TIPO INDICE VISTA DIST ALT`: voa até o INDICE-ésimo lugar mais perto do TIPO (nas metrópoles a até
    9.000 blocos e, se não acha, a até 20.000; faz as plantas que faltam) e põe a câmera a DIST blocos dele, ALT acima do
    chão dele, olhando para ele. TIPO: rotatoria (o centro da ilha, qualquer), fonte (só as fontes), monumento (qualquer
    monumento), obelisco, coluna, equestre, relogio, escultura, boca (a entrada de uma avenida, na linha de dê a
    preferência), placa (a de dê a preferência), faixa (a faixa de pedestre da boca), canto (o canteiro de um canto da
    praça), poste (um poste da calçada de fora), poste_do_canto (o de um canto) e, desde as juntas em toda parte
    (07/10/2026), poste_inteiro, poste_toco, poste_caido, poste_torto e poste_sumido (os da calçada e os dos cantos, pelo
    estado), arvore (uma da ilha), carro (um carro do anel), batido (o que bateu na ilha) e acesso (o topo da escada do
    metrô da praça). VISTA, pelo raio da rotatória que passa no lugar: fora (de fora,
    olhando para o centro), dentro (do lado do centro, olhando para fora), lado (ao longo do anel), diagonal e cima; no
    centro, "fora" é o rumo de quem chamou. Diz o centro da metrópole, o raio da ilha e o tipo do centro;
  - `/dd metropole contar RAIO NOME`: as rotatórias das metrópoles a até RAIO blocos, pela conta (sem gerar terreno), em
    `saida/NOME/rotatoria_contagem.json`: por cidade, a ilha, o anel e a calçada, o centro (o tipo, o estrago, a frente, o
    piso), os objetos por estado, as placas e as faixas das bocas, os carros do anel e os acessos do metrô da praça; e os
    totais (os centros por tipo, as placas, as faixas, os carros, os acessos).
- A polícia e os presídios (desde o M4A3, 16/10/2026, em IrNaPolicia; o presídio fora da cidade desde 16/10/2026; ver
  [[08-cidades-e-estradas]] e [[09-os-carros]]):
  - `/dd presidio ir INDICE VISTA DIST ALT`: voa até o INDICE-ésimo presídio mais perto (das metrópoles a até 20.000 blocos, da mais perto
    para a mais longe; só pede a planta das que o dado deu com presídio e para quando já achou o bastante). VISTA: cidade (atrás do
    presídio, do lado de longe da cidade, a DIST do fundo, olhando por cima dele para a frente: o presídio isolado com a cidade ao fundo),
    lado (de lado, a DIST da cerca: a cidade de um lado e o campo do outro), quina (a diagonal da quina da frente, olhando o meio), fora
    (do acesso, a DIST do portão de fora, olhando a esplanada), acesso (da junção com a rodovia, além dela, olhando o presídio), esplanada
    (perto do portão, olhando o bloqueio policial), dentro (no meio do pátio dos veículos, olhando os pavilhões), fundo (atrás da cerca do
    fundo) e cima. ALT acima do piso (no acesso, da junção). O chat diz o lote, a frente, o miolo, a folga da borda da cidade e o acesso.
    O `/dd ir_predio presidio ...` de sempre também acha o tipo;
  - `/dd presidio contar RAIO NOME`: as metrópoles a até RAIO blocos (as sorteadas, as com presídio e as sem lugar), e de cada presídio a
    cidade, o lote, a frente, o miolo, os andares, o estado, a folga da borda da cidade, o acesso e a rampa, os veículos por tipo (o pátio,
    o bloqueio, o estacionamento) e as peças do bloqueio (`saida/NOME/presidio_contagem.json`; os motivos dos candidatos no log);
  - `/dd bloqueio ir INDICE VISTA DIST ALT`: voa até o INDICE-ésimo bloqueio policial mais perto (nas vilas e metrópoles a até 16.000
    blocos, da cidade mais perto para a mais longe, parando quando já há o bastante; a revisão de 16/10/2026). VISTA: frente (ao longo da rua, de quem chega), lado (da calçada), diagonal e cima. O chat diz o
    arranjo, a via, as peças, os veículos planejados e os que couberam (o bloqueio da frente do presídio é o da esplanada dele: `/dd
    presidio ir 0 esplanada`);
  - `/dd bloqueio contar RAIO NOME`: os bloqueios das cidades a até RAIO blocos (`saida/NOME/bloqueio_contagem.json`): por bloqueio, a
    via, o arranjo, as peças (os caídos à parte), as viaturas e a fila no mundo; os totais e as recusas (os motivos dos lugares que não
    serviram).
- O comércio das cidades (desde 16/10/2026, em IrNoComercio; ver [[08-cidades-e-estradas]], "O comércio: o banco, a oficina e a feira"):
  - `/dd comercio ir TIPO INDICE VISTA DIST ALT`: voa até o INDICE-ésimo banco, oficina ou feira (TIPO) mais perto (nas vilas e
    metrópoles a até 20.000 blocos, da cidade mais perto para a mais longe, parando quando já achou o bastante; a feira só nas vilas que
    o dado deu com ela). VISTA: quina (a diagonal da quina da frente, olhando o meio), fora (da rua, olhando a fachada), dentro (a 2 + DIST
    da fachada para dentro, olhando o fundo: o balcão e o cofre, os portões e o fosso, o corredor da feira), fundo e cima. ALT acima do
    piso. O `/dd ir_predio banco|oficina|feira ...` de sempre também acha os tipos;
  - `/dd feira ir INDICE VISTA DIST ALT`: o mesmo, na feira (o atalho);
  - `/dd comercio contar RAIO NOME`: as vilas e as metrópoles a até RAIO blocos (`saida/NOME/comercio_contagem.json`): por cidade, os
    bancos, as oficinas e as feiras; de cada oficina, o lote, os carros de dentro e o do meio-fio; os totais.
- As peças soltas junto dos carros (desde 16/10/2026, em IrNasPecas; ver [[09-os-carros]], "As peças soltas junto dos carros"):
  - `/dd pecas ir TIPO INDICE VISTA DIST ALT`: voa até o INDICE-ésimo lugar SORTEADO de uma peça do TIPO (roda, roda_grande, porta,
    capo, para_choque, miudezas, acostamento, pilha ou qualquer), do mais perto ao mais longe, pela conta (as estradas a até 2.000
    blocos, os postos a até 600). VISTA: diagonal, lado ou cima. O mundo pode ter posto a peça num lugar de reserva ou recusado (o
    chão torto, a parede, o meio bloco): o chat avisa;
  - `/dd pecas contar RAIO`: as peças que estão no mundo (os blocos do meio com a ficha de uma peça, nos chunks carregados a até RAIO
    blocos), por tipo, e os outros veículos; vai para o chat e o log.
- A queda de avião dentro das metrópoles (desde o M4A2h-a, 10/10/2026, em IrNaQuedaDaMetropole; ver [[08-cidades-e-estradas]], "A
  queda de avião dentro da metrópole"):
  - `/dd metropole quedas RAIO NOME [caminho]`: as metrópoles SORTEADAS para a queda a até RAIO blocos (de 64 a 64.000; a caixa de
    lado 2 × RAIO em volta de quem chamou), só pelo dado (a semente da cidade com o sal da queda: milissegundos, sem gerar nada nem
    fazer planta), em `saida/NOME/quedas_nas_metropoles.json`: a caixa, a chave "todas" do mundo e a chance, as metrópoles da caixa, as
    sorteadas e, de cada uma, o centro, o raio, o dado, o metrô, o aeroporto e a distância. Com "caminho", a planta de cada sorteada
    (a planta inteira, na thread do servidor; sem medida no jogo ainda: a do M3c3, a primeira vez que a câmera chega perto de uma
    metrópole, foi de ~5,4 s com a planta e o terreno em volta, [[08-cidades-e-estradas]]) e o resumo do caminho da queda: o jeito (e o sorteado), a família, os tonéis, se é do aeroporto, o
    lugar de D, a tentativa, D, T, E e S, onde parou, a descida, o voo, o deslize até S, o primeiro toque acima da rua, os prédios por
    classe (A a E e P), a silhueta, a cauda, o fogo, os estados trocados do degradê, as explosões tiradas, os montes, os destroços do
    ar, as medidas do chão cru, o tempo; e as achadas, as sem lugar e os motivos das recusas da caixa (o plano de cada sorteada vem do
    `quedaSorteada()` da planta, com o sem lugar; desde a segunda revisão da parte a, 10/10/2026, o `queda()` é null nele, o contrato
    das partes b, c e d). O chat diz o resumo e se a chave
    "todas" está ligada no mundo (ela passa por cima do dado: aí toda metrópole da caixa é sorteada). O número exato de sorteadas de
    uma caixa é a trava de coerência do roteiro da parte e (a mesma conta, pela semente do jogo: o `aCaixaDoRoteiroPelaSementeDoJogo`
    do `QuedaNaMetropoleTest`, abaixo). Desde a parte e (10/10/2026), com "caminho", também o tempo da planta FRIA de cada sorteada
    (`ms_da_planta`: a planta e o plano da queda, o que a primeira visita da cidade paga além do terreno) e o da metrópole sem a queda
    mais perto dela (`sem_a_queda_mais_perto`, para comparar: o custo que a queda acrescenta), e as quedas A e B do roteiro
    (`quedas_do_roteiro`: A, a achada mais perto do centro da caixa; B, a achada mais perto de A).
  - `/dd metropole queda contar RAIO NOME` (desde a parte e, 10/10/2026): as quedas das metrópoles cujo círculo chega a até RAIO blocos
    (de 64 a 16.000), pela conta, em `saida/NOME/queda_na_metropole.json`; o chat diz o resumo. De cada cidade:
    - o centro, o raio, o metrô, o aeroporto e a distância;
    - o caminho: a família, os tonéis, o jeito (e o sorteado), o rumo do voo e o do deslize (graus, como o yaw do jogo), a descida, a
      rolagem, o lugar de D, D, T, E e S, onde parou, o voo, o deslize, o primeiro toque, a cauda, o fogo, o degradê, as explosões
      tiradas, os montes, os destroços do ar;
    - os prédios por classe (A a E e P) e por tipo, e onde ficou a silhueta;
    - o mobiliário forçado: os objetos que a queda mudou na sinalização (o `naQueda` da `Sinalizacao`, por tipo e pelo que ficou) e os
      postes de luz das ruas da extensão da queda pelo `estadoDoPoste` do plano (os que não nascem e os mudados, pelo estado);
    - os carros tirados, os varridos pelo avião, os jogados e os queimados (o `QuedasNaMetropole` do mod Carros);
    - a cena do avião: o jeito dela, se partiu, a cauda que ficou, as seções pedidas e postas, as seções, as peças, os miúdos, os
      montes de meio cobrir, os rasgos com o rastro, as recusas por motivo e as postas por papel;
    - o custo: o caminho, o plano, o avião (ms), as medidas do chão cru (o teto do teste, 1.000) e a planta fria, se o dev a pediu
      primeiro;
    - o "no_mundo", só nos chunks carregados (a crítica do plano, 15; o esperado: 0 em todos): o NÚCLEO (as colunas cujo topo no mundo,
      sem o avião, os carros e os miúdos, difere do ALTO da obra, o `ObrasDaQueda.Coluna.alto`: o topo e, desde 11/10/2026, a laje solta
      da beira em cima dele, que a própria obra põe; antes, a laje contava como o núcleo 1 acima da conta; fora das colunas dos montes
      de meio cobrir do mod Carros), os MONTES fora dos lotes (as colunas do `ObrasDaQueda.doChunk` com o topo do mundo diferente do da
      obra), os FLUIDOS E O FOGO NA PEGADA DA QUEDA (desde 11/10/2026; o plano, 3.10: a água, a lava, os líquidos do ermo, o fogo, a
      fogueira, o magma): a pegada é cada coluna que a queda escreve com o piso dela (o núcleo, do vão enchido debaixo do topo; o monte,
      do vão debaixo da base; o chão queimado; os lotes golpeados, do piso − 1; as células do avião, dos jogados, dos miúdos e dos montes
      do mod Carros), e conta o fluido na coluna da pegada do piso para cima ou encostado de lado nela acima do piso (escorreria para
      dentro); os NATURAIS da caixa (`fluidos_naturais`: os blocos, por bloco, quantos debaixo da pegada e o mais raso deles, o piso menos
      o y) ficam à parte, sem esperado (antes contava a caixa inteira, do chão da cidade − 24 para cima, e a lava das rodadas era toda das
      cavernas e dos lagos de lava debaixo da cidade); as ENTIDADES na caixa (sem os jogadores) e os PEDAÇOS SOLTOS dos prédios golpeados
      com o lote inteiro carregado (os blocos firmes do lote, sem os veículos, que não se ligam ao chão dele pelas seis faces: o desabar
      do Arquiteto conferido no mundo), com até 8 exemplos de cada;
    - desde a revisão da parte e (10/10/2026; a crítica do plano, 15: "as lâminas e os pedaços pendurados achados no mundo" e "os pisos
      onde as peças se apoiam"), também no "no_mundo": nos mesmos prédios golpeados, as LÂMINAS (`laminas`: as colunas finas no mundo,
      a regra do pedaço fino do `Balanco` das Ruínas, mais de 16 acima da base larga de 6 × 6 colunas, sem o vidro e sem o entulho solto
      pelo tipo da conta; `alem_da_conta`, as que não são finas no desenho do prédio, o `Rodovias.volume` com o corte: o esperado, 0; e
      `colunas_finas`, todas as finas do mundo, a medida, com o mastro e a torre da igreja finos de propósito) e os PENDURADOS
      (`pendurados.blocos`: os blocos da estrutura mais longe de um apoio na camada que o limite do balanço, 4 o concreto e 6 o aço, e
      que o mesmo bloco no desenho: a laje em balanço que ainda encosta por uma face, que os soltos não acham; o esperado, 0; os
      pendurados e as lâminas do próprio desenho são dos testes das Ruínas, o `Balanco`); os APOIOS do avião (`apoios`: de cada grupo
      rígido de seções do mod Carros, como o pedaço da fuselagem com as asas e a cauda com a deriva, de cada peça e de cada carro jogado
      com os chunks carregados; desde 11/10/2026 PELO DESENHO, o que o jogador vê, pela regra com que as cenas apoiam cada objeto: o ponto
      mais baixo do desenho em cada coluna contra a superfície do mundo debaixo dele, a laje de meio bloco contando meio; `pecas_com_vao`,
      as que não encostam em lugar nenhum, a mais de 0,1, o esperado 0; `maior_vao`, em blocos; `colunas_da_face_com_vao`, as colunas da
      face de baixo, as do desenho a até meio bloco do ponto mais baixo dele, com vão, a medida, o degrau da laje entra; e
      `colunas_da_face_penduradas`, as com o vão além do contrato das cenas, 0,85 mais 0,1: a seção pendurada sobre um piso cortado, o
      carro sobre o buraco da pista, o esperado 0 ⚑, com até 8 exemplos; e `pelas_celulas`, os mesmos números pelas células, como antes:
      a medida, porque a peça encostada pela beira do desenho numa coluna sem célula, a laje de meio bloco, fica com todas as células um
      bloco acima do chão); e os MONTES DO AVIÃO (`montes_do_aviao`: as colunas dos montes de meio cobrir do mod Carros, que o núcleo deixa
      de fora, com o topo do mundo no monte ou no chão debaixo dele; outro, `diferentes`, o esperado 0);
    - o total soma os números de todas, e as sorteadas sem lugar ficam contadas à parte. O chat diz, de todas: o núcleo, os montes, os
      montes do avião, os fluidos e o fogo na queda (e os naturais da caixa), as entidades, os soltos, as lâminas além da conta, os
      pendurados, as peças com vão e as colunas penduradas da face de baixo (pelo desenho).
  - `/dd metropole queda ir CENA INDICE VISTA DIST ALT [JEITO] [FAMILIA]` (desde a parte e, 10/10/2026): a câmera na INDICE-ésima queda
    mais perto (pelo centro da cidade, contado da posição do comando: com `execute positioned X Y Z run`, de lá; a até 20.000 blocos e, sem
    achar, a até 64.000; só faz as plantas que a busca precisa) com o JEITO (avenida, grade, mergulho ou qualquer) e a FAMILIA (o id do
    avião: turboelice_regional, jato_regional, jato_medio, jato_largo ou qualquer) pedidos. As CENAs:
    - principal (S, onde o nariz parou), toque (T), deslize (o meio de T a S) e cima (o meio do rasgo, do primeiro prédio golpeado a S;
      desde 11/10/2026, o ponto do rasgo aberto para o céu mais perto do meio: o meio pode ficar debaixo de um prédio de pé sobre o rasgo);
    - entrada: a borda da cidade pela linha (sem a linha entrando pela borda, E), olhando o primeiro prédio golpeado no voo (sem ele, a
      linha na borda) na altura da linha; a VISTA tras recua pela própria linha, para fora da cidade (o roteiro: DIST 250, ALT 60, o
      skyline com o degrau dos cortes; o primeiro golpe fica de 90 a 373 para dentro da borda nas 10 quedas do `IrNaQuedaDaMetropoleTest`,
      10/10/2026, e a distância de visão 32, 512 blocos, alcança 262 para dentro; a 24, só 134);
    - rodovia: o encontro da rodovia de pé (com o acesso do aeroporto) mais perto do rasgo (a linha do primeiro prédio golpeado a S),
      olhando o ponto do rasgo mais perto dele (no voo, na altura da linha); o rumo das VISTAs é o da rodovia no encontro, para dentro
      da cidade (a tangente dela nos últimos 4 blocos do pedaço de pé), e a VISTA tras recua pela rodovia (desde a revisão da parte e,
      10/10/2026: antes o rumo era o do encontro para o ponto do rasgo, de 1 a 59 graus fora da rodovia, e a câmera do roteiro, "rodovia
      0 tras 20 12", ficava de 1 a 17 blocos fora do eixo nas 40 quedas mais perto da origem do mundo de mentira; agora, a 0 nas 10 do
      `IrNaQuedaDaMetropoleTest`);
    - torre: o alto cortado de 10 andares ou mais (ou do tipo torre) mais perto de quem chamou (sem ele, qualquer alto cortado), a ALT
      contada do corte (o fundo da faixa);
    - rasgo: o meio do andar rasgado mais perto (sem rasgo, a parada no prédio), e silhueta: a fachada da entrada do prédio da silhueta;
      nos dois a ALT conta do eixo da linha (0 é o olho no eixo: "rasgo 0 tras 6 0" fica dentro do andar rasgado);
    - cauda: a seção da cauda que o mod Carros pôs (a de pé, a deitada ou a presa no prédio; desde 11/10/2026, também a do mergulho e da
      saída, que a cena do ermo põe), olhando o MEIO DAS CÉLULAS do grupo dela (a cauda, a deriva e os profundores; antes, 2 acima do chão
      debaixo do meio da seção, e a foto saía com o chão queimado);
    - metro: o núcleo sobre o túnel do metrô mais perto de S (sem ele, o ponto da linha do metrô mais perto do rasgo);
    - rotatoria: o centro da rotatória de pé, olhado na altura do monumento, com o rumo para o rasgo (a VISTA tras põe o rasgo atrás).
    As VISTAs, pelo rumo do avião ali (o do voo antes de T, o do deslize depois; na rodovia, o da rodovia no encontro, para dentro da
    cidade; na rotatória, o do centro para o rasgo): lado (o esquerdo), outro_lado, frente, tras, diagonal (3/4 da frente, do lado
    esquerdo), diagonal_tras e cima (de cima, com o avião voando da esquerda para a direita na foto). A câmera fica ABAIXO DAS NUVENS: o
    pé em y 180 no máximo (as nuvens da 1.20.1 ficam em y 192), mas nunca a menos de 3 do ponto olhado (o lugar alto: fica acima delas,
    e o chat diz). E fica FORA DOS PRÉDIOS (desde a revisão da parte e, 10/10/2026: nas 40 quedas mais perto da origem do mundo de
    mentira, o olho de 15 das ~480 câmeras dos roteiros caía num bloco de prédio, e o pé de 24): a câmera cuja caixa (0,6 × 1,8, do pé à
    cabeça) tem um bloco do desenho de um lote (o `Rodovias.volume`, com o corte), o chão da conta ou uma célula do avião ou de um carro
    jogado, ou cujo olho fica numa sala de um prédio (um bloco do desenho acima dele na coluna; nas cenas rasgo e silhueta, de dentro de
    propósito, a sala não conta), ANDA pela vista, na mesma altura, para o ponto olhado, um bloco de cada vez, até ficar livre (até 3
    dele); sem achar (ou de cima), SOBE na coluna para 2 acima do alto dela (o prédio, o chão, o avião). Ela continua olhando o lugar,
    e o chat diz onde estava e o que fez (⚑ andar primeiro é proposta do agente: a foto fica com o mesmo ângulo). As árvores, os postes
    e a mobília da rua não contam. Medido no `IrNaQuedaDaMetropoleTest` (10/10/2026): das 1.552 câmeras das 10 quedas (as 13 dos
    roteiros e a grade de toda cena e toda vista a 45 com 15 de alto e a 60 com 5), o olho de 81 caía num bloco (1 das dos roteiros) e o
    de 152 numa sala; depois do livre, nenhuma (ele andou em 202 e subiu em 12). E, desde 11/10/2026 (a primeira rodada no jogo: a
    câmera da cauda pela grade entre as paredes dos prédios, a da cidade A olhando o chão com a cauda atrás do muro), COM A LINHA LIVRE
    até o ponto olhado (`Obstaculos.linha`: nenhum bloco do desenho de um prédio nem do chão da conta na reta do olho até ele, a cada
    quarto de bloco, menos os últimos 4 antes do ponto; o que a câmera olha não tapa: o prédio olhado, a torre, o andar rasgado, a
    fachada, o primeiro golpeado da entrada, o monumento, e as células da cauda, e o avião só tapa na cena da cauda): a câmera ocupada ou
    com a linha cortada ANDA PELA VISTA, a reta do olho até o ponto em 3D, até o olho ficar no ar com a linha livre; sem achar, SOBE na
    coluna até as nuvens; sem achar, a BUSCA (a cada 4 blocos mais perto na horizontal e mais alto); sem achar, o chat diz "a linha
    continua cortada". Medido nas mesmas 1.552 câmeras: a linha cortada em 639 com a câmera de antes (só o bloco), em nenhuma depois; a
    da cauda vê a cauda em 135 de 135 (a de antes, 67). O chat diz
    a cidade (o centro, o raio, o metrô, o aeroporto, a distância), a família, os tonéis, o jeito, "S em (x, z)" (duas vistas com o mesmo
    S são a mesma queda), onde parou, os prédios tocados por classe, o lugar da cena e a câmera. A cena que a queda não tem (a torre sem
    alto cortado, o rasgo sem rasgo nem parada, a silhueta nas ~80% sem ela, a cauda que não coube, o metrô na cidade sem metrô) diz o
    motivo, e a câmera fica; sem achar a queda, "só há N quedas". Depois do primeiro "ir" de uma queda, as outras vistas dela usam o
    índice 0 com o mesmo jeito e a mesma família.
  - o `/dd aviao contar` ganha a parte `quedas_nas_metropoles` (desde a parte e, 10/10/2026): a mesma contagem do `/dd metropole queda
    contar`, com o RAIO dele, e o resumo no chat.
- O terminal de carga e as estações (desde o M4A1b, em CargaNaFerrovia; ver [[10-a-ferrovia]]):
  - `/dd ferrovia ir TIPO INDICE VISTA DIST ALT` ganha os TIPOs galpao (o meio de um armazém), terminal (a testa, na frente
    dos para-choques), conteineres (o meio de uma pilha), portico, estacao (a de testa: o prédio ou o largo) e parada (a
    plataforma da parada ao lado). A VISTA é em volta da frente do lote: ao_longo (a câmera na frente dele, olhando a
    fachada), contra, lado, outro_lado, diagonal e cima;
  - `/dd ferrovia carga RAIO NOME`: a contagem por lugar a até RAIO blocos (até 16.384), pela conta (sem gerar terreno), em
    `saida/NOME/ferrovia_carga.json`: para cada metrópole com terminal, o rumo do pátio, os lados, a cota, os galpões, os
    trens e os maquinários (a regra do dono), o pórtico, os lotes por tipo, as pilhas e os contêineres, as docas, as vias
    livres, as ruas e se a rua da cidade chega; para cada estação, o tipo, os lotes, as ruas e a altura; os totais (trens
    e maquinários por galpão, estações por tipo) e o custo. Desde a parte 2 do M4A1b, também o que o mod Carros pôs em cada
    lugar ("postos": os trens e as máquinas, os veículos, as cenas e se conferem com a planta) e os totais dos postos. Desde a
    terraplenagem do terminal (07/10/2026), também por que cada fila parou (`fins_das_filas`: cota, reta, desnivel ou
    nao_aberto), o nível do núcleo (`nivel_da_terraplenagem`, H − 1) e as medidas do chão cru da planta (`medidas_do_chao`), e
    nos totais os terminais sem galpão e os fins das filas. Desde a revisão dela (07/10/2026), também se o terminal tem a frente
    (`frente`: a testa e a rua J→K, só com a rua da cidade e fora do pontilhão do pátio), o s do primeiro lote de cada lado
    (`inicios_das_filas`: −18 com a frente, mais longe no recuo, null se a fila nem começou) e, nos totais, os terminais sem a
    frente (`terminais_sem_frente`); o fim `pontilhao` é a fila que não achou o cais fora do pontilhão. É a contagem de referência:
    os testes rodam num chão de mentira.
- Os trens e as máquinas no lugar (desde o M4A1b, parte 2, em TrensNaFerrovia; ver [[09-os-carros]] e [[10-a-ferrovia]]):
  - `/dd ferrovia ir TIPO INDICE VISTA DIST ALT` ganha os TIPOs trem (qualquer composição), parado (no pátio, com locomotiva),
    vagao_solto (no pátio, sem locomotiva), descarrilado (na garganta do pátio), sanfona, na_linha (parado nos trilhos da linha),
    empilhadeira, reach_stacker e auto_de_linha: a câmera em volta do primeiro veículo do grupo (a cabeça da composição, ou a
    máquina), com a VISTA em volta da frente dele (ao_longo: na frente do nariz, olhando para ele; contra, lado, outro_lado,
    diagonal e cima). Procura nos lugares a até 1.500 blocos e, se não acha, a até 6.000; diz o tipo, o rumo e a rolagem.
- A logística (desde o ajuste do M4A1, 07/10/2026, em LogisticaNaFerrovia; ver [[09-os-carros]] e [[10-a-ferrovia]]):
  - `/dd ferrovia ir TIPO INDICE VISTA DIST ALT` ganha os TIPOs paleteira (as dos terminais de carga), pallet (o primeiro de
    cada grupo de pallets dos lotes do terminal: o armazém, o cais, o pátio de carga), mercado_paleteira e mercado_pallet (os
    dos mercados das cidades perto): a câmera em volta dele (ao_longo: na frente da paleteira, ou ao sul do pallet; contra,
    lado, outro_lado, diagonal e cima). Procura a até 1.500 blocos e, se não acha, a até 6.000; diz o lote, os acessórios e a
    rolagem da paleteira ou a peça e a forma do pallet.
- Os aviões (desde o M4A2a, 08/10/2026, em VitrineDosAvioes; ver [[13-os-avioes]]):
  - `/dd aviao vitrine FAMILIA` (a família pelo id: jato_medio): limpa um pátio de concreto a sudeste de quem chamou (4 x 2 cenas
    de 60 x 72 blocos, o concreto 1 bloco abaixo dos pés e o ar limpo até 30 blocos de altura) e põe as 8 cenas, todos os aviões
    com o nariz para o norte: 0 o curto inteiro sem a ponta curva, a ferrugem pouca; 1 o médio inteiro com o caminhão da escada na
    porta 1E (a lança pela `NoAeroporto.lancaPara` da soleira, a porta aberta), a ferrugem média; 2 o mesmo médio (a mesma pintura e
    os mesmos tonéis) com a ferrugem muita (⛑ 08/10/2026, o desgaste refeito: era o casco em degraus, que saiu quando o dono
    escolheu as placas); 3 o longo; 4 o médio de nariz no chão (o trem do nariz quebrado); 5 o partido em 2 atrás da asa (a frente
    deitada na nacele esquerda, a traseira de barriga, girada e afastada; o destroço); 6 o destroçado (cada seção solta, espalhada
    sem se cruzar, apoiada no ponto mais baixo do desenho dela, rasgada nas juntas, sem o trem; o destroço); 7 o queimado (de
    barriga; a pintura desbotada pelo calor e a fuligem).
    As poses de 4, 5 e 7 são as dos 3 apoios com as guardas (os cantos das caixas de todas as seções) e o centro de massa
    (`PoseNosApoios`; a revisão do M4A2a, 08/10/2026: nada do desenho entra no chão; o VitrineDosAvioesTest confere os pontos do
    desenho dos .bbmodel pelo `DesenhoDoModelo`). Cada seção entra pelo `Estacionar.colocar` com o grupo dela (o meio do avião, a
    ordem e as células que são dela), em cada chunk que as células tocam. A mensagem diz as seções, as células, quantas seções
    ficaram sem o bloco do meio (tem de ser 0) e o tempo da conta. ⚠ Escreve no mundo de teste;
  - `/dd aviao ir N VISTA DIST ALT`: a câmera na cena N da última vitrine (a da sessão: o servidor reaberto pede a vitrine de
    novo), a DIST blocos do meio dela e ALT blocos acima do pátio. VISTA: lado (o lado esquerdo do avião, a oeste), outro_lado,
    frente (do nariz), tras, diagonal (3/4 da frente, do lado esquerdo), diagonal_tras, cima (ALT de altura), porta (a porta 1E,
    de 3/4 da frente) e par (o meio entre a cena N e a N+1: a ferrugem média e a muita lado a lado é "ir 1 par").
  - As vitrines das outras famílias (cada parte a dela, ao lado; as cenas estão em [[13-os-avioes]]): `/dd aviao vitrine
    intermunicipal` (VitrineIntermunicipal: 20 cenas num pátio de 384 x 128) com a câmera `/dd aviao intermunicipal N VISTA DIST ALT`;
    `/dd aviao vitrine nacional` (VitrineNacional: 8 cenas de 60 x 72) com `/dd aviao vitrine nacional ir N VISTA DIST ALT`; `/dd aviao
    vitrine internacional` (VitrineInternacional: 8 cenas de 100 x 84) com `/dd aviao ir internacional N VISTA DIST ALT`. Cada "ir" lê
    a última vitrine dele (a da sessão), e as quatro ficam lado a lado se o jogador anda entre uma e outra (o roteiro
    m4a2-integracao).
- Os veículos militares (desde o M4A4, 15/10/2026, em VitrineMilitar; ver [[09-os-carros]], "Os veículos militares"):
  - `/dd militar vitrine [SEMENTE]`: limpa um pátio de concreto a sudeste de quem chamou (120 x 180 blocos, o ar até 16) e põe os
    militares de nariz para o norte: as colunas o jipe, o caminhão, o blindado, o helicóptero e o caça; as linhas o parado, o
    avariado e o destruído de duas bases (duas famílias de cor e de camuflagem); na última faixa, os aviões de transporte (o
    turbo-hélice curto e o longo com a pintura militar). Cada um entra pelo `Militares.colocarInteiro` (o Estacionar de cada chunk).
    A mensagem diz quantos ficaram sem o bloco do meio (tem de ser 0). ⚠ Escreve no mundo de teste;
  - `/dd militar ir N VISTA DIST ALT`: a câmera no veículo N da última vitrine (0 a 29: a linha x 5 + a coluna; 30 e 31 os
    transportes), VISTA lado, frente, tras, diagonal, diagonal_tras ou cima, a DIST blocos e ALT acima do pátio.
- Os aviões nos aeroportos (desde o M4A2e2, 08/10/2026, em IrNoAviao; ver [[13-os-avioes]]):
  - `/dd aviao ir CENA INDICE VISTA DIST ALT`: a câmera a DIST blocos do avião (o INDICE-ésimo mais perto da CENA: posicao, hangar,
    aviacao_geral, taxiway, pista, fora, acidente, atingido, esmagado e fogo), ALT acima do chão dele; VISTA pelo rumo do avião (lado,
    outro_lado, frente, tras, diagonal, diagonal_tras, cima). Procura a até 4.000 blocos e, sem achar, a até 16.000; sem achar, diz
    "só há N aviões" e a câmera fica. Diz no chat a cena, a família, o grau, o jeito, a pintura e a ferrugem;
  - `/dd aviao contar RAIO NOME`: a contagem dos aviões dos aeroportos a até RAIO blocos, pela conta (sem gerar terreno), em
    `saida/NOME/avioes_contagem.json`, e o vão medido no mundo debaixo dos apoios, nos chunks carregados.
- As quedas de avião fora dos aeroportos (desde o M4A2f, 09/10/2026, em IrNaQueda; ver [[12-os-aeroportos]] e [[13-os-avioes]]):
  - `/dd aviao ir CENA INDICE VISTA DIST ALT` com as CENAs das quedas: queda (a H1, na linha de aproximação ou de decolagem de um
    aeroporto), ermo (a H2), campo (a queda inteira: o campo de destroços), barriga, cravado (o nariz cravado no buraco), cauda_de_pe,
    desde a integração do M4A2f e g (09/10/2026) queimada (qualquer queda com fogo), desde a regra dos assentos (09/10/2026)
    jato (o jato regional, o médio e o largo) e, desde a revisão dela (09/10/2026), jato_ermo (o jato do ermo, a H2: com a "queda",
    a H1, dá duas quedas que nunca são a mesma): a câmera a DIST blocos do destroço principal, ALT acima do chão dele, VISTA pela
    direção da queda (lado, outro_lado, frente, tras, diagonal, diagonal_tras, cima). Desde 09/10/2026, a câmera fica abaixo das
    nuvens (o pé em y 188 no máximo: na 1.20.1 elas ficam em y 192, `DimensionSpecialEffects.OverworldEffects.CLOUD_LEVEL`, e de cima
    delas a foto só mostra nuvem); o chat diz quando desceu. Mas, por causa das nuvens, nunca a menos de 3 do alvo (o chão do
    destroço + 2; desde a revisão): num morro de y 186 ou mais, a câmera fica acima das nuvens, e o chat diz ("o chão alto"). Depois
    do primeiro "ir" de uma queda, a mais perto da CENA é ela mesma: a segunda vista da mesma queda usa o índice 0 (o índice k de novo
    pegaria outra). O chat diz o lugar do destroço principal, "em (x, z)": duas vistas com o mesmo lugar são a mesma queda.
    Procura a até 8.000 blocos e, sem achar, a até 32.000 (a primeira vez, uns segundos: a conta dos sítios e das quedas); sem
    achar, diz "só há N quedas" e a câmera fica. Diz no chat onde, o tipo, o porte, o caminho, o fogo e o avião (o jeito:
    "destrocado_de_saida" ou "so_as_pecas" quando a cena do tipo não coube);
  - o `/dd aviao contar` ganha a parte `quedas_fora_dos_aeroportos`: as quedas a até RAIO (cada uma com onde, o tipo, o porte, o
    caminho, o fogo, o avião, as seções, as peças, os miúdos, os montes, as recusas e o "corte_aterro": o desvio da superfície
    planejada ao chão cru, desde a revisão de 09/10/2026 pelos cantos das células de 4 do gerador, `QuedasDoMundo.corteNasCelulas`:
    o "maior_nos_cantos", um PISO do maior de cada coluna, o "teto_por_coluna", o TETO, o maior que uma coluna pode ter, a média nos
    cantos e os cantos; desde o teto do campo, 09/10/2026, no chão inteiro, o núcleo e a borda, e os dois de cada PEDAÇO, o "assento",
    a "volta" e o "campo", cada um com o "teto_da_regra", 4, 6 e 3, mais as "medidas_do_chao_cru" do corte; e, desde a revisão de
    09/10/2026, o custo do teto do campo sob demanda: as "medidas_do_chao_cru_do_campo", as que a queda já tinha pedido no jogo ANTES
    do comando (o ChaoDaQueda nos chunks gerados e o plano das cenas do mod Carros; lidas antes de o comando montar o plano e medir o
    corte, que medem também), e as "medidas_do_chao_cru_do_plano_agora", as do plano montado pelo comando (0 se o jogo já o tinha
    pedido); antes, o maior a cada 4 fora dos cantos, um piso só), os totais, os motivos dos lugares recusados no jogo todo (desde a integração, com o
    "pista": a queda que cairia numa pista de terra) e, nos chunks carregados, o "chao_no_mundo" (as colunas do núcleo com o topo do
    mundo diferente do da conta; o esperado, 0); desde 09/10/2026, também a "sorteadas_na_caixa" (as sorteadas da mesma caixa, por
    porte e por tipo, como o `/dd aviao quedas`, sem a lista);
  - `/dd aviao quedas RAIO NOME [corte]` (09/10/2026, a regra dos assentos): as quedas SORTEADAS a até RAIO blocos (até 64.000) sem
    visitar nada, pela conta (só o chão cru: nenhum chunk gerado, nenhuma cena do mod Carros), em `saida/NOME/quedas_sorteadas.json`:
    a regra do chão; o total, por porte, por tipo e por lugar (a H1 e a H2), as sorteadas, as achadas, as sem lugar e os motivos de
    cada lugar recusado (o "chao_assento", o "chao_volta", o "chao_degrau", a "rodovia", o "vulcao"...); os km² por queda achada no
    ermo; cada sorteada (onde, o tipo, o porte, achada ou não, o meio do sítio do aeroporto ou da célula, o destroço principal, o
    caminho, o fogo, o assento (o raio de base e o nível; desde o contorno irregular de 09/10/2026, a "beira" e a "volta": o menor e o
    maior raio da beira e a volta mais estreita e a mais larga, em 360 ângulos), as tentativas e os motivos) e, com "corte", o corte e o aterro de cada achada pelas células do
    gerador (o "maior_nos_cantos", um piso, e o "teto_por_coluna", o teto; desde o teto do campo, 09/10/2026, no chão inteiro e os dois
    de cada PEDAÇO, o "assento", a "volta" e o "campo", com o "teto_da_regra" de cada um, 4, 6 e 3; o "corte_aterro" da caixa junta os
    de todas, o maior de cada pedaço, com as "medidas_do_chao_cru"; ⛑ a revisão de 09/10/2026: era o maior a cada 8, 1 de 64 colunas,
    um piso que tendia a não ver o maior); o tempo (a conta e o corte) e os motivos do jogo todo. O CUSTO é o do chão cru (~2 ms cada
    medida): a caixa de raio 32.000 (64 × 64 km), no relevo dos testes, ~10.800 medidas das quedas e ~600 dos sítios das pistas de
    terra (~23 s; o QuedasDoMundoTest, asSorteadasDaCaixaEOCusto: 24 sorteadas, desde a junção das quantidades do dono, ~1 queda a cada
    170 km² no ermo, com o contorno irregular do assento, 10/10/2026; na caixa do roteiro m4a2-fg, a do mundo da semente 20261003, 28
    sorteadas (o aCaixaDoRoteiroPelaSementeDoJogo, desde 10/10/2026: o sal da semente refeito como o jogo o tira), ~15.400 e
    ~1.000, ~33 s; com as quantidades do dono e o assento redondo, ~10.200 e ~600, ~21 s; com o dobro das quedas no
    ermo e a metade das pistas, 17 sorteadas, ~7.100 e ~300, ~15 s; antes das quantidades do
    dono, 9 sorteadas, ~4.500 e ~800, ~11 s), e o "corte" mais ~14.500 (~29 s; na caixa do roteiro, ~23.500, ~47 s; com o assento
    redondo, ~18.200, ~36 s; com o dobro, ~12.100, ~24 s; antes, ~8.200, ~16 s; o
    chão inteiro de cada queda, o núcleo e a borda, uma medida a cada ~19,3 colunas: ~1.270 por queda no relevo dos testes desde a
    junção, porque o assento maior e a volta mais larga já foram medidos na conferência do lugar; ~1.390 com o assento redondo,
    ~1.420 com o dobro e ~1.540 antes: a mistura do teste ganha quedas do ermo, de aviões menores; ~2,5 s, do
    teco-teco ~420 ao jato largo ~2.970, ~6 s, na thread do servidor; o QuedasDoMundoTest, oTetoDoCampoEOCusto). O chat diz o resumo (as achadas e as sorteadas de cada porte, de cada tipo e de cada lugar
    e, com o "corte", de cada pedaço o maior nos cantos e o teto por coluna, com o da regra: "o assento 4 e 4 (a regra, até 4), a volta
    4 e 5 (até 6), o campo 2 e 3 (até 3)").
- As pistas de terra (desde o M4A2g, 09/10/2026, em IrNaPista; ver [[12-os-aeroportos]] e [[13-os-avioes]]):
  - `/dd pista ir CENA INDICE VISTA DIST ALT`: a câmera a DIST blocos da coisa (a INDICE-ésima mais perto), ALT acima do chão dela.
    CENA: pista (o meio dela; a VISTA pelo eixo: frente é da cabeceira, lado é de través), hangar (o hangarzinho, pela porta), aviao
    (qualquer avião das pistas, pelo rumo dele), biruta, tambores (o estrado ou o primeiro tambor), trilha (a junção na rodovia,
    olhando para a porta do pátio) e, desde a integração do M4A2f e g (09/10/2026), amarrado (o D0 do pátio), nariz_no_chao,
    capotado e vazia (o meio de uma pista sem avião). Procura a até 4.000 blocos e, sem achar, a até 16.000; sem achar, diz "só há
    N" e a câmera fica. Diz no chat a cidade, o tamanho e o H da pista e, no avião, a cena, a família, o grau, o jeito, a pintura
    (P1 a P12: a particular) e a ferrugem;
  - `/dd pista contar RAIO NOME`: as pistas a até RAIO blocos (até 16.000), pela conta (sem gerar terreno), em
    `saida/NOME/pistas_contagem.json`: as cidades da área (as vilas, as metrópoles, as sorteadas, as elegíveis e as com pista), os
    motivos dos candidatos recusados no jogo todo, cada pista (a cidade, o meio, o tamanho, o eixo, H, a folga, as medidas do chão,
    o estado, o hangarzinho desabado ou do outro lado, a trilha, os objetos, onde ficaram os tambores, os aviões com o vão no mundo
    debaixo dos apoios nos chunks carregados, as recusas e o tempo), os totais e o custo do chão antes e depois.
- Os distritos industriais (desde o M4A5, 16/10/2026, em IrNaIndustria; ver [[15-a-industria]]):
  - `/dd industria ir CENA INDICE VISTA DIST ALT`: a câmera a DIST blocos da coisa (a INDICE-ésima mais perto), ALT acima dela. CENA:
    inteira (o meio do distrito, olhando ao longo da espinha para a portaria), portaria, acesso (a junção na rodovia), cada tipo de lote
    (metalurgica, quimica, silos, subestacao, armazem: o meio do lote, de frente para a rua) e cada marco dos desenhos (galpao, chamine,
    alto_forno, tanques, torre, flare, silos_bateria, elevador, forno, transformador, torre_de_transmissao, escritorio, caixa_dagua).
    As VISTAS e a procura são as do /dd pista; diz no chat o distrito, o lote, a descrição e o estado;
  - `/dd industria contar RAIO NOME`: os distritos a até RAIO blocos, pela conta, em `saida/NOME/industria_contagem.json`: as
    metrópoles da área (as sorteadas e as com distrito), os motivos no jogo todo, os lotes por tipo, os veículos montados (e os sem
    lugar) e cada distrito (o núcleo, H, a folga, a cerca, o acesso, os lotes com o estado e a entrada).
- As bases militares e os bloqueios militares das rodovias (desde 16/10/2026, em IrNaBase; ver [[16-as-bases-militares]]):
  - `/dd base ir CENA INDICE VISTA DIST ALT`: a câmera a DIST blocos da coisa (a INDICE-ésima mais perto), ALT acima dela. CENA: inteira,
    portaria, acesso (a junção na rodovia), bloqueio (o do acesso), patio, heliponto, hangar, pista, transporte, caca, paiol, torre,
    alojamento, refeitorio, tanques, casamata e bombardeado (os marcos da planta). As VISTAS e a procura são as do /dd industria;
  - `/dd base contar RAIO NOME`: as bases a até RAIO blocos, pela conta, em `saida/NOME/base_contagem.json`: as metrópoles da área (as
    sorteadas e as com base), os motivos no jogo todo, os portes, os veículos montados e cada base (o porte, o núcleo, H, o acesso e a
    descrição do desenho);
  - `/dd bloqueio_militar ir INDICE VISTA DIST ALT`: a câmera no INDICE-ésimo bloqueio militar mais perto (os das entradas das
    metrópoles e os dos acessos das bases);
  - `/dd bloqueio_militar contar RAIO NOME`: os bloqueios militares a até RAIO blocos, em `saida/NOME/bloqueio_militar_contagem.json`:
    onde (entrada ou base), as peças, os veículos pedidos e postos, os acampamentos (desde 16/10/2026), as recusas das metrópoles da área;
  - desde 16/10/2026 (a 2ª rodada, as ressalvas do dono): `/dd base_aerea ir CENA INDICE VISTA DIST ALT`, o mesmo do `/dd base ir` só
    nas BASES AÉREAS; as cenas novas `linha_de_voo` (os caças em fila), `hangar_do_caca` (o marco fica na boca do hangar: a vista
    `outro_lado` olha para dentro dele), `torre_de_controle`, `helicopteros` (os do pátio) e `acampamento` (o das barracas de dentro da
    base); e `/dd bloqueio_militar acampamento INDICE VISTA DIST ALT`: a câmera no acampamento dos soldados do INDICE-ésimo bloqueio
    mais perto que tem um (o meio da obra, no nível dela; a `frente` é o lado da via).
  - desde 17/10/2026 (a atualização de variação, a onda 1; o plano da variação §9.5): o `/dd bloqueio_militar acampamento` aceita o filtro
    do chão no fim (`corte`, `aterro` ou `plano`: o acampamento de um corte, de um aterro ou do plano; a frente 1C, [[16-as-bases-militares]]);
    `/dd coleta ir lixeira|cacamba INDICE VISTA DIST ALT` e `/dd coleta contar RAIO` (as lixeiras das casas e as caçambas do comércio, pela
    conta), `/dd aterro_sanitario ir CENA INDICE VISTA DIST ALT` (a cena inteiro, portaria, balanca, administracao, degraus, rampa, frente,
    drenos, lagoa ou cinturao) e `/dd aterro_sanitario contar RAIO`, `/dd decoracao foco INDICE` (o foco do lixo novo em volta de uma lixeira
    ou de uma caçamba) (a frente 1L, [[17-o-lixo-e-o-aterro]]); `/dd pecas ir frente|radiador|motor|engrenagens|roda_de_aviao INDICE VISTA
    DIST ALT` (a roda de avião: a dos destroços das quedas do ermo, a partir de onde a câmera está), `/dd pecas ir variacao NOME INDICE VISTA
    DIST ALT` (a bagagem_no_teto, a bicicleta_em_cima, a moto_na_cacamba, o bau_de_entrega, a carga_espalhada) e `/dd pecas ir
    coleta_fechada|coleta_levantada|coleta_batida INDICE VISTA DIST ALT` (o caminhão de lixo; a frente 1V, [[09-os-carros]]); `/dd energia
    ir subestacao|torre|vao|poste|linha INDICE VISTA DIST ALT` (as centenas do INDICE escolhem a família: na subestação, 100 a da metrópole
    e 200 a da vila; na torre, 100 a que não está inteira; no poste, 100 o metal com fio, 200 a madeira com fio, 300 a madeira sem fio, 400
    o da sequência derrubada, 500 o caído com o fio ao chão e 600 o de pé com um fio partido; o poste só sai se o mundo o tem) e `/dd
    energia contar RAIO` (no log), os filtros poste_torto, poste_inclinado e poste_sem_cruzeta do `/dd ir_rua` e as peças 25 a 32 do `/dd
    postes` (a frente 1E, [[18-a-energia]]).
  - desde 17/10/2026 (a atualização de variação, a onda 2; o plano da variação §9.5): `/dd vidro ir ESTAGIO INDICE VISTA DIST ALT [TIPO]`
    (a câmera no INDICE-ésimo vidro mais perto no estágio: inteiro, trincado, furado, metade ou estilhacado), `/dd vidro contar RAIO` (os
    vidros dos prédios por material e estágio, e a forma mais comum) e `/dd vidro golpe X Y Z|mira` (um golpe na vidraça, com o ponto pela
    mira; a frente 2G, [[19-o-vidro]]); `/dd decoracao vitrine parte2` (os móveis novos nos três estados), os ambientes `diretoria` e
    `sala_saqueada` do `/dd decoracao ir` e o argumento opcional `MOVEL` no fim dele (`/dd decoracao ir AMBIENTE INDICE MOVEL`: a câmera
    de perto do móvel novo, no cômodo do ambiente que o tem; a frente 2D, [[14-a-decoracao]]); o `/dd variedade` (o medidor, a frente 2P:
    a seção dele, acima).

### Os cuidados que já estão no código
- **Teclado e mouse do dono.** A janela do jogo pode roubar o foco. Enquanto o roteiro roda, o
  executor solta todas as teclas e libera o mouse no começo de cada tick. Se alguém apertar algo, o
  log avisa: "⚠ teclado ou mouse chegou à janela do jogo"
  ([[../aprendizados/a-janela-do-teste-recebe-o-teclado]]).
- **Onde saiu cada foto.** Antes de cada foto, o log escreve a posição e o ângulo da câmera: "câmera
  de NOME em (x, y, z), yaw, pitch".
- **Tela de acessibilidade e pausa automática.** O executor desliga a **pausa automática** quando a
  janela perde o foco (`mc.options.pauseOnLostFocus = false`): sem isso, o mundo de um jogador para e
  o roteiro trava. A tela de acessibilidade da 1ª abertura de uma pasta nova ele não evita: o
  `onboardAccessibility = false` dele chega tarde (o construtor do jogo já escolheu a 1ª tela, e o
  `CLIENT_STARTED` dispara depois), e o roteiro cria o mundo com ela à vista do mesmo jeito. Para ver
  o título numa pasta nova, a linha `onboardAccessibility:false` no `options.txt` antes de abrir (a
  lição [[../aprendizados/a-tela-de-acessibilidade-vem-antes-do-titulo]]; corrigido em 21/11/2026).
- **Dados dos mods ligados.** O mundo nasce com
  `ModResourcePackUtil.createDefaultDataConfiguration()`, que é o que liga os dados dos mods.
  ⚠ É uma classe interna da Fabric API, usada só aqui.
- **Altura do chão.** `chunk.getHeight(Heightmap.Types.WORLD_SURFACE, lx, lz)` já devolve o bloco
  do topo ([[../aprendizados/getheight-do-chunk-ja-e-o-topo]]).

### Medido em 03/10/2026 (roteiro m0-prova-das-ferramentas, mundo comum, semente 20261003)
- **A rodada inteira:** cerca de 1 min, do jogo abrindo ao jogo fechando.
- **O mapa:** 512×512 blocos (1.024 chunks) em cerca de 14 s.
- **Linha de base do mundo comum**, que o M1 tem de zerar:
  - 3,7 milhões de blocos de água;
  - 51% de oceano;
  - 25 zumbis e 26 esqueletos, entre outros mobs.

### A frente 3C da decoração parte 3 (31/10/2026): o /dd veiculos3c e o roteiro d3-3c
`/dd veiculos3c ir COISA INDICE VISTA DIST ALT` e `/dd veiculos3c contar RAIO` (`IrNosVeiculos3C`; a busca é o `Veiculos3C.achar`, a mesma
conta que o mundo põe). As COISAS: `escavadeira` e as cenas dela (`_descanso`, `_cavando`, `_carregando`, `_sem_cacamba`, `_lanca_partida`), `pa`
e as dela (`_enfiada`, `_no_chao`, `_levantada`, `_sem_cacamba`, `_sem_roda`), `fora_de_estrada_basculado`, `fora_de_estrada_sem_pneu`, `carroca`
e as dela (`_descansando`, `_nivelada`, `_tombada`, `_sem_roda`), `bicicleta_presa`, `_depenada`, `_encostada`, `_no_bicicletario`,
`_de_entrega`, `_empenada`, `taxi`, `taxi_no_ponto`, `mototaxi`, `carro_forte_no_banco`, `carro_forte_arrombado`, `vagao`, `carro_da_barricada`,
`picape_da_interdicao`, `carro_na_defensa`. CADA BUSCA TEM O SEU LIMITE (a lição [[../aprendizados/o-chao-de-mentira-se-calibra-pelo-jogo]]): a
mina 4.000, 16.000, 32.000 e 48.000 (a conta de cada mina guardada: `NaMineradora3C.daMina`); o arrombado da rodovia, a barricada, a interdição, a carroça sem roda e a depenada do bicicletário até
24.000; o resto da cidade 1.500, 3.000 e 6.000. Medido no `Veiculos3CNasBuscasTest` (a semente 20261003, a partir da metrópole das rodadas,
-2720, -4573): o táxi a 139 blocos, o do ponto a 82, o vagão a 138, a bicicleta presa a 168 (a empenada a 117, a encostada a 251, a de entrega a
1.364), o carro-forte no banco a 245, o mototáxi a 1.322, a carroça a 1.336, a escavadeira e a pá a ~7.570 (a mina grande mais perto fica a
~24.000: a escavadeira no descanso a 23.628), o fora de estrada sem pneu a 7.510 e o basculado a 26.987, o arrombado a 10.027, o carro na
defensa a 4.612; a busca mais cara, a da mina a 32.000, 15 s. O roteiro `d3-3c.txt` (o mundo `teste_d3_3c`): cada coisa pela busca a partir
da origem fixa; a câmera alta em cima primeiro (os chunks), depois a de 3/4 (as máquinas de lado e de 3/4 a 10 a 13 blocos; o vagão por
dentro, no corredor).

A VITRINE DA 3C (`/dd veiculos3c vitrine` e `/dd veiculos3c vitrine ver K VISTA DIST ALT`; `VitrineDa3C`): as poses da base 9 e os estados
novos lado a lado no ar, num chão de pedra de 21 × 21 (x de -2320 a cada 24 blocos, y 150, z -4573, a 400 blocos da metrópole das rodadas),
os 17 itens: a escavadeira no descanso, cavando, carregando, sem a caçamba e com a lança partida; a pá no chão (a junta virada, cheia),
levantada, sem a caçamba e sem a roda; o fora de estrada basculado e o sem pneu; a carroça descansando e a tombada; o carro-forte arrombado; a
bicicleta depenada e a de entrega; o táxi. As poses são as da conta (`NaMineradora3C.Escavadeira.alcancar`, `Mecanismo.Base9`), postas pelo
`Estacionar.colocar` chunk a chunk. O K é o índice da câmera do `/dd` (`IrNaColeta.camera`: INDICE VISTA DIST ALT). As rodadas da frente
(31/10/2026, cada uma num mundo novo da semente 20261003): `d3-3c` (`teste_d3_3c`: a rua, o banco, o arrombado e a mina de ~7.500; a busca da
mina a 32.000 sem a conta guardada travou o servidor 5,7 min e a rodada parou na 19ª foto; o vagão saiu escuro), `d3-3c_b` (`teste_d3_3c_b`: o
vagão com a visão noturna, `effect give @s minecraft:night_vision`, a carroça, as duas minas mais perto; a vitrine pedia o K e o índice e a
câmera não saiu do lugar), `d3-3c_c` (`teste_d3_3c_c`: a vitrine) e `d3-3c_d` (`teste_d3_3c_d`: os acréscimos, a barricada, a interdição e a
defensa; a busca da barricada a ~11 km levou ~4 min) e `d3-3c_e` (`teste_d3_3c_e`, no código final: o carro da defensa, a carroça
descansando e a nivelada; a tombada não se achou a até 24.000 blocos: a da 2ª rodada deixou de ser tombada quando o lugar da carroça
passou a se achar com ela de pé).

### A frente 4C da decoração parte 3 (06/11/2026): o /dd veiculos4c, a vitrine e os roteiros d3-4c
`/dd veiculos4c ir COISA INDICE VISTA DIST ALT`, `/dd veiculos4c perto COISA INDICE VISTA DIST ALT` (o "ir" só com as duas primeiras
buscas, a câmera já perto do ponto), `/dd veiculos4c onde COISA` (a busca inteira a partir do jogador, só o registro no log: a câmera não
sai do lugar) e `/dd veiculos4c contar RAIO` (`IrNosVeiculos4C`; a busca é o `Veiculos4C.achar`, a mesma conta que o mundo põe;
[[09-os-carros]], "A decoração parte 3, a frente 4C"). As COISAS (`Veiculos4C.COISAS`): a viatura (`viatura_antena`, `_antena_torta`,
`_antena_partida`, `_farol`, `_giroflex_torto`, `_giroflex_pendurado`, `_microfone`, `_colete`), as persianas (`persianas`, `_todas`,
`_caidas`), a frota (`auto_resgate`, `_aberto`, `auto_tanque`, `picape_de_comando`, `auto_resgate_no_resgate`), o auto-escada (`auto_escada`,
`_erguida`, `_janela`, `_torta`), as bases (`jipe_carregado`, `caminhao_carregado`, `blindado_carregado`, `helicoptero_amarrado`, `_resgate`,
`_escorado`, `pa_do_rotor`, `tanque_militar`, `tanque_na_linha`, `shelter_comunicacoes`, `_ambulancia`, `_apeado`, `reboque`,
`reboque_engatado`), o aeroporto (`carreta_de_conteiner`, `cci_no_quartel`, `cci_no_destroco`, `calcos`, `caixa_de_isopor`), a mina
(`perfuratriz`, `_em_pe`, `_deitada`, `_torta`, `pipa`) e a calçada (`bicicleta_infantil`, `_tombada`, `_na_escola`). CADA BUSCA TEM O SEU
LIMITE: as bases, as minas e os aeroportos 4.000, 12.000, 24.000, 32.000 e 48.000 (a conta de cada lugar guardada); as delegacias, os
quartéis e o resgate na rodovia 1.500, 3.000, 6.000, 12.000, 24.000 e 48.000; a calçada 1.500, 3.000, 6.000, 12.000 e 24.000. ⚑ A busca
da cidade vai CIDADE POR CIDADE (`Veiculos4C.plantasDasCidades`: o `Rodovias.plantasPerto` e as ruas do `trechosPerto` só veem as cidades
das células em volta do MEIO do retângulo, ~6.000 blocos; com ele, a busca de 24.000 não achava viatura nenhuma).

Medido no `Veiculos4CNasBuscasTest` (a semente 20261003, a partir da metrópole das rodadas, -2720, -4573; todas se acham, menos as
raríssimas): a bicicleta infantil a 88 blocos (na frente da escola; a tombada a 3.373), o blindado carregado e o shelter ambulância a ~700
(a base perto), o jipe carregado, os helicópteros, a pá do rotor, o shelter das comunicações e o reboque engatado a ~4.300 a 4.500, a picape
de comando a 4.676, o pipa e a perfuratriz em pé a ~7.500, a viatura com a antena e o microfone a 8.242 (a com o farol e a antena torta a
8.896; a antena partida a 18.756, o giroflex torto a 21.610, o pendurado a 17.439, o colete a 16.689), o auto-tanque a 9.863, as persianas a
10.683 (todas e o que caiu a 11.922), o caminhão carregado a 10.506, a carreta de contêiner, os calços e a caixa de isopor a ~12.900, a
perfuratriz deitada a 14.766, o auto-resgate a 16.285, o caminhão-tanque militar (e na linha de voo) a 16.620, o auto-resgate do resgate na
rodovia a 19.371, o auto-escada a 21.361 (o torto a 30.862, o erguido a 46.374), o helicóptero escorado a 24.500, o CCI no quartel a 24.955
e no destroço a 27.003, a perfuratriz torta a 28.299. As RARÍSSIMAS (o `RARISSIMAS` do teste): o auto-escada até a janela e o shelter
apeado, nenhum a até 48.000 (o Frente4CTest acha 7 e 10 na amostra dos mundos 11 e 22); a foto deles é a da VITRINE. A busca mais cara do
teste: o erguido, 45 s; a do resgate na rodovia, 61 s.

⚑ NO JOGO, O PONTO NÃO É O DO TESTE no que depende do chão (o carro da frente da delegacia, os veículos da base: o relevo do teste não é o
do jogo; a lição [[../aprendizados/o-chao-de-mentira-se-calibra-pelo-jogo]]). A passada do `onde` (os roteiros `d3-4c_d` e `_e`, a câmera
parada na metrópole das rodadas) achou no JOGO: o shelter ambulância a 681 e o blindado carregado a 701 (os mesmos do teste), a bicicleta
infantil a 1.775 (a da escola e a tombada a 3.517), a viatura com o microfone a 4.223 e com a antena a 4.474 (no teste, 8.242), a antena
torta e o farol a 8.982, o auto-tanque a 9.863 (o mesmo), a picape de comando a 11.206 (no teste, 4.676; a busca levou 517 s), as
persianas a 11.324, o jipe carregado a 13.858 (84 s; no teste, ~4.400) e o helicóptero amarrado a 25.712 (877 s; no teste, ~4.400). Do ponto
do teste, o `perto` (as duas primeiras buscas) não achou o jipe, os helicópteros, a pá nem o reboque a até 12.000 blocos, nem a picape a
3.000: as fotos foram aos pontos do jogo, e o que fica longe no jogo tem a foto da vitrine.

A VITRINE DA 4C (`/dd veiculos4c vitrine` e `/dd veiculos4c vitrine ver K VISTA DIST ALT`; `VitrineDa4C`): 39 itens no ar, num chão de
pedra de 25 × 25 (x de -2320 a cada 28 blocos, y 150, z -4633, 60 blocos ao sul da da 3C): do 0 ao 23, as três viaturas com os
acessórios, o caminhão de bombeiro com uma, três e todas as persianas abertas, o auto-resgate aberto, o auto-tanque, a picape de comando, o
auto-escada recolhido, erguido, até a janela e torto, o CCI com o canhão de lado e o nos aros, o caminhão-tanque militar, os dois shelters e
o apeado, o reboque com a torre de luz em pé e com a cozinha, a perfuratriz torta e deitada e o pipa; do 24 ao 38 (06/11/2026, no fim: os
de antes não andam), o helicóptero amarrado, o de resgate e o escorado de cauda partida, a pá do rotor inteira, partida e nos cavaletes, o
jipe com a antena, com a pá e a picareta e o de ambulância, o caminhão militar com as mochilas, com a lona enrolada e com a carga caída pela
guarda, a carreta de contêiner fechado, aberto e com o pallet, e no chão, ao lado da do aberto (o +z, o lado da câmera "diagonal"), as
caixas de isopor e os calços nas 3 formas (`VitrineDa4C.miudos`, o `Miudos2C.estado`). As poses e as trocas são as da conta (os números da
base 9 do `Bombeiros4C.poseDaEscada`, do `persianasAbertas`, do `NaMineradora4C` e do `Aeroporto4C.cciMecanismo`; os acessórios do
`NaBase4C.trocado`).

As rodadas da frente (06/11/2026, cada uma num mundo novo da semente 20261003; o executor fecha o jogo em 20 minutos):
`d3-4c` (`teste_d3_4c`, das 02:53 às 03:15: a vitrine inteira e 2 fotos do mundo, a viatura com a antena e a torta; TEMPO ESGOTADO: a busca
inteira a partir do ponto do teste levava 3 a 5 min quando a coisa não estava lá), `d3-4c_b` (`teste_d3_4c_b`, das 03:26 às 03:52, com o
`perto`: a bicicleta na escola e a tombada, o blindado carregado e o shelter ambulância, o shelter das comunicações; 5 erradas, as que o
ponto do teste não tem no jogo), `d3-4c_c` (`teste_d3_4c_c`, das 03:52 às 04:16: a perfuratriz em pé, o pipa, o auto-tanque; a picape
errada; TEMPO ESGOTADO), `d3-4c_d` e `d3-4c_e` (`teste_d3_4c_d` e `_e`, das 04:16 às 05:23: as passadas do `onde`) e `d3-4c_f`
(`teste_d3_4c_f`, das 05:24 às 05:39: a vitrine com os 39 itens, 20 fotos, e 4 do mundo nos pontos do jogo, o microfone, as persianas, a
picape e o jipe; inválidas: a viatura 1 de perto, só o céu, o chunk ainda sem desenho depois do salto de ~1.000 blocos da câmera; as
persianas de lado, a câmera dentro da parede do quartel; o jipe com a pá e a picareta do lado de lá; o caminhão com as mochilas, que a lona
esconde de cima) e `d3-4c_g` (`teste_d3_4c_g`, das 05:42 às 05:55, as refeitas: o microfone na fresta da porta, com a câmera atrás e à
esquerda pelo `tp` do jogo depois do "ver"; a viatura 1 de perto; o helicóptero escorado de lado, sem as vizinhas no ar ao fundo, que eram
as dos chunks ainda sem desenho; no mundo, o helicóptero amarrado a 25,7 km e o jipe da base do outro lado, com o reboque engatado;
inválidas: o jipe do outro lado na vitrine, a pá e a picareta ficam na esquerda e a da `_f`, de perto, já as mostrava; o caminhão com as
mochilas por trás, a lona fechada as esconde e a foto delas é a da lona enrolada; as persianas pela frente e por trás, o caminhão fica na
baia entre as paredes e a foto delas é a da vitrine). As fotos `d4c_*` em `run/screenshots/`; as inválidas em
`run/screenshots/invalidas_4c/`.

O que as rodadas ensinaram:
- o ponto do teste serve para a cidade e a mina, não para o que depende do chão: a passada do `onde` primeiro, as fotos depois;
- a busca longa roda na linha do servidor: com o TEMPO ESGOTADO no meio dela, o jogo só fecha quando ela acaba (o helicóptero amarrado:
  877 s, o jogo aberto 10 min depois do "saindo do jogo"); o roteiro põe as buscas caras por último, e a rodada que passou do tempo se fecha
  à mão (o processo do cliente);
- o build inteiro na MESMA pasta de build durante a rodada divide a máquina (com o de outra frente, eram dois builds e o jogo): na passada
  `_e`, o jogo levou 5,5 min para abrir e o mundo 7 min para nascer (na `_c`, 5 e 4,4), o servidor ficou 206 s atrás ("Can't keep up") e a
  passada esgotou o tempo na 4ª busca;
- a trava `vagas/cliente-modpack` é do `rodada_em.sh` enquanto ele roda (os roteiros seguintes da lista também): apagada à mão com a rodada
  viva, o build que esperava entrou no meio dela. Antes de dar a trava por abandonada, conferir o processo.

### A 2ª parte da frente 4C (10/11/2026): as coisas novas do /dd veiculos4c, a vitrine e os roteiros d3-4c2
As coisas dos cortes da 2ª parte entram nos mesmos `/dd veiculos4c ir|perto|onde|contar COISA` (a busca é o `Busca4C2` do Carros, as mesmas
funções que o mundo chama, as cidades célula a célula; ela vem antes da da 1ª parte, para os prefixos não trocarem de dono):
`carro_no_hidrante`, `ambulancia_de_caixa`, `pilha_de_patinetes`, `caminhao_na_rampa`, `moto_de_resgate`, `bicicleta_na_praca`,
`rede_do_caminhoneiro`, `moto_de_transito`, `patinete_no_patamar`, `porta_do_xadrez`, `picape_do_saque`, `treino_nos_tambores`,
`viatura_atras`, `armario_aberto`, `mesa_do_atendimento` e `carreta_tombada`; na retomada (12/11/2026), `bicicleta_na_doca`,
`patinete_na_zona`, `bicicleta_largada`, `fora_de_estrada_na_oficina`, `carrinho_enterrado` e `onibus_articulado`; depois,
`patinete_encostado`, `mala_rachada`, `estojo_de_violao`, `carro_na_fita`, `auto_de_linha_no_metro`, `helicoptero_no_heliponto`,
`carro_na_garagem`, `carro_na_desabada`, `bicicleta_na_garagem`, `lixao_da_vila`, `carcacas_empilhadas` e `carroca_sem_roda`. A VITRINE (`VitrineDa4C`) ganhou os itens 39 a 51 no fim da
fila (a moto de resgate e a de trânsito, o baú com a rede, a picape do saque, a van com o armário, a ambulância de caixa, a porta do xadrez, as
pilhas de 2, 3 e 4 patinetes, a carreta tombada, o treino nos tambores, a mesa e a cadeira de pé e tombadas); o 51 é um lugar só de miúdos.
Na retomada, os itens 52 a 58 (a bicicleta da frota presa, as três depenadas, o patinete da zona de pé e deitado, a largada), 59 e 60 (as
duas caixas do articulado, a de trás com a sanfona girada) e 61 (o fora de estrada nos cavaletes com os 3 carrinhos enterrados na frente);
depois, do 62 em diante, o patinete encostado no poste e na lixeira de mentira, as malas rachadas e o estojo (lugares só de miúdos), o
helicóptero no H de mentira, o carro amassado e a bicicleta na parede de mentira, as carcaças e a carroça sem roda do lixão, o carro em
cima da fita e o auto de linha nos três jeitos (o `ver K` diz o nome de cada um no log). Os testes novos: `PatinetesEncostadosTest`,
`MalasDa4C2Test`, `ViaEFita4C2Test`, `HelipontoEGaragem4C2Test` e `LixaoDaVila4C2Test`.

Os roteiros: `d3-4c2_a` (a vitrine, 17 fotos, e uma passada do `onde` de cada coisa, das mais baratas às mais caras) e `d3-4c2_b` (as fotos
do mundo nos pontos que o `onde` achou no JOGO, escritas do log da `_a` pelo `gera_roteiro_4c2.py` do agente, e as refeitas da vitrine). A
`_a` (`teste_d3_4c2_a`, 10/11/2026, das 23:04 às 23:18 de Brasília): as 16 coisas achadas no jogo, a mais cara a picape do saque (289 s, a
37.298 blocos), depois a moto de trânsito (177 s, a 13.949) e a rede do caminhoneiro (49 s, a 7.601); as de cidade em menos de 1 s.
Os testes: o `Frente4C2Test` (as medidas no mundo e a prova da regra de antes), o `Frente4C2PecasTest` (as peças) e o `Busca4C2Test` (cada
coisa achada a até 24.000 blocos de uma metrópole do mundo 11, e o alvo na lista do chunk dele; 45 s).

### A frente 4A da decoração parte 3 (10/11/2026): o /dd decoracao4a, a vitrine e os roteiros d3-4a
O aeroporto por dentro, a base, a indústria por dentro e a lixeira seletiva da 4A ([[14-a-decoracao]], [[12-os-aeroportos]],
[[16-as-bases-militares]], [[15-a-industria]], [[11-o-metro]]). Os comandos (o `IrNa4A` e a `VitrineDa4A`; proposta do agente):
- `/dd decoracao4a origem X Z`: a ORIGEM FIXA das buscas do "ir" (sem ela, a posição do jogador; a lição da 2A: a busca não anda com a
  câmera).
- `/dd decoracao4a ir COISA INDICE VISTA DIST ALT`: a INDICE-ésima coisa mais perto da origem; a câmera a DIST dela na VISTA (`lado`,
  `outro_lado`, `frente`, `tras`, `diagonal`, `diagonal_tras`, `cima`), ALT acima. As buscas alargam a 4.000, 16.000 e 32.000 blocos (o
  aeroporto, o presídio e a indústria; a base e o macaco debaixo da asa também a 48.000: as bases são poucas, e no jogo elas não caem onde o
  teste diz) e a 2.000, 6.000 e 16.000 (a cidade, o metrô e o abrigo da avenida); o lugar mais perto primeiro, até bastar. A busca é a
  conta (o `Interiores.mobiliado` do prédio, o `InterioresDaBase.daBase`, o `InterioresDaIndustria.local`, o `Rua4A.doMetro`, o
  `Rua3I.abrigo` e, para o `macaco_asa`, o `Aeroporto4A.debaixoDasAsas`, pelo plano dos aviões), a mesma que o `Mobiliar` põe; o mundo
  ainda confere a célula (o ar, o chão, o veículo, a parede atrás) e pode recusar.
- `/dd decoracao4a contar RAIO`: quantas de cada coisa a até RAIO, com a mais perto, no chat e no log.
- `/dd decoracao4a vitrine` e `/dd decoracao4a vitrine ver N K`: o tablado (`VitrineDa4A`: uma fileira por bloco novo e pelas variantes
  novas dos de hoje, 22 fileiras; uma janela a cada 3 variantes), a câmera na janela K da fileira N.

As COISAS (`IrNa4A.todas()`, 62): o AEROPORTO (`imigracao`, `cabine_estilhacada`, `free_shop`, `torre_saqueada`, `revistaria`,
`expositor_revirado`, `passarela`, `passarela_sem_vidro`, `maquina_de_embalar`, `mala_embrulhada`, `guarda_volumes`,
`guarda_volumes_arrombado`, `guarda_volumes_do_loot`, `medidor`, `mala_entalada`, `caixa_despachada`, `caixa_no_filme`,
`mochila_terminal`, `macaco`, `macaco_asa`, `plataforma_hangar`, `plataforma_tombada`, `console_torre`, `tela_arrancada`), o PRESÍDIO
(`caldeirao_presidio`), a BASE (`caldeirao_base`, `caldeirao_basculado`, `plataforma_base`, `console_base`, `central_militar`,
`armario_do_soldado`, `armario_arrombado`, `bau_madeira_crua`, `macaco_base`, `rancho`, `alojamento`, `torre_da_base`), a INDÚSTRIA
(`reator`, `reator_sem_motor`, `ensacadeira`, `saco_caido`, `silos`, `baterias`, `baterias_saqueado`, `vestiario`, `armarios_abertos`,
`laboratorio`, `caldeirao_industria`, `extintor_industria`, `carrinho_galpao`), a CIDADE (`seletiva_praca`, `seletiva_escola`,
`seletiva_shopping`, `inox_shopping`, `seletiva_tombada`, `seletiva_mercado`, `mochila_escola`, `mochila_quarto`, `mochila_aberta`), o
METRÔ (`lixeira_metro`, `inox_metro`) e a RUA (`lixeira_abrigo`).

Medido no `Decoracao4ANasBuscasTest` (10/11/2026; a semente 20261003, a partir da metrópole das rodadas, -2720, -4573, no mundo do
`VariedadeTest`, o chão de relevo dos testes): a lixeira do abrigo a 57 blocos, a seletiva do shopping a 68, a mochila do quarto a 77 e a
da escola a 85, a de inox do metrô a 138 e a do chão a 177, a mochila aberta a 275, o armário do soldado e o alojamento a ~670, a lixeira
do mercado a 1.352, a de inox do shopping a 1.896, a seletiva da escola a 3.139 e a da praça a 3.853, a entrada do distrito da indústria
(o vestiário, os armários, o extintor, as baterias, o carrinho de mão) a ~4.340, a base com o hangar do caça, o rancho, a torre, o console
e a central a ~4.400, a seletiva tombada a 7.191, o baú de madeira crua a 10.472, o terminal com a imigração, a máquina, o guarda-volumes
e as caixas a ~12.900 a 13.000 (o macaco a 13.049), o reator a 14.893 e os silos a 14.949, a ensacadeira a 16.495, o caldeirão da base a
16.723, o free shop a 16.996, o laboratório e o caldeirão da indústria a ~23.750, o console da torre a 24.807, a revistaria a 25.874, o
caldeirão do presídio a 25.910, a passarela a 28.215, o medidor a 28.310, a mala embrulhada a 30.707. Nenhum na busca: a mala entalada e
o saco caído (raros: a foto deles é a da vitrine) e o macaco debaixo da asa (a 35% na 1ª conta; com os 60%, no jogo, a 13.076).

⚑ NO JOGO, A BASE NÃO É A DO TESTE (a do teste a ~4.400, com a torre, o console e a central, não existe no jogo): no jogo, o console da
sala de rádio a 44.431 e a central a 47.056, o caldeirão e a plataforma da base a ~16.600 (o mesmo do teste: 16.723), o macaco do hangar
do caça a 25.673; a torre da base, nenhuma a até 48.000 (a foto do console da torre é a da sala de rádio e a da vitrine). O aeroporto cai onde o
teste diz (o medidor a 28.310, o macaco a 13.049); a indústria nem sempre (o reator a 11.677 no jogo e a 14.893 no teste: o distrito mais
perto é outro).

⚑ AS FOTOS DE DENTRO PEDEM A VISÃO NOTURNA (`comando effect give @s minecraft:night_vision 999999 0 true`, a lição da 2A): o hangar, o
galpão, o refeitório sem janela e o metrô saíram escuros na rodada sem ela. ⚑ O "ir" NÃO SERVE DEBAIXO DO AVIÃO: a asa fica a 2 blocos do
chão, na altura dos olhos, e a câmera do "ir" para colada no macaco, olhando de cima (a busca do caminho livre bate na asa); a foto foi
pelo `tp` absoluto no modo espectador, a 8 blocos do ponto que a busca do jogo achou, com os olhos abaixo da asa.

As rodadas da frente (10/11/2026, cada uma num mundo novo da semente 20261003; o executor fecha o jogo em 20 minutos; os roteiros gerados
pelo `gera_roteiro_4a.py` do scratchpad da frente, as refeitas à mão): `d3-4a` (`teste_d3_4a`, das 20:44 às 20:56: a vitrine inteira, 53
fotos, e o terminal, 15; o medidor e a mala entalada sem foto: a busca não achou nenhum), `d3-4a_b` (das 20:56 às 21:08: o terminal, o
hangar, a torre, o presídio e a base, 22; o console, a central e a torre da base sem foto, nenhum a até 32.000; o macaco vermelho),
`d3-4a_c` (das 21:08 às 21:22: a indústria e a cidade, 25; o saco caído sem foto; escuras: o reator, o metrô; a câmera na parede: o reator
sem o motor), `d3-4a_d` (`teste_d3_4a_d`, das 21:30 às 21:43, as refeitas: o macaco amarelo na vitrine e no mundo, o medidor nos portões,
o guarda-volumes arrombado de perto, o do loot e o caldeirão do presídio com a visão noturna, o console e a central da base a até 48.000;
a torre da base e a mala entalada sem foto), `d3-4a_e` (`teste_d3_4a_e`, das 21:43 às 21:50: a indústria e a cidade de novo, com a visão
noturna e outra vista; o reator sem o motor de novo na parede, a lixeira do mercado e a de inox do metrô não aparecem no ponto da conta,
a do abrigo não se lê) e `d3-4a_f` (`teste_d3_4a_f`, das 21:51 às 21:53: o macaco debaixo do avião pelo tp, de leste, oeste e norte; o
sul caiu dentro do avião) e `d3-4a_g` (`teste_d3_4a_g`, das 22:06 às 22:10: a de inox do metrô depois da prova no plano do chunk, caída
ao pé da parede, e o reator sem o motor visto de cima; a de aro do ponto da avenida e a lixeira do mercado de novo sem foto: no save, a
célula da do mercado tem a rocha destruída do estrago, e o mundo a recusa, certo; a do ponto caía na frente do banco, na laje do asfalto)
e `d3-4a_h` (`teste_d3_4a_h`, das 22:27 às 22:30: a de aro do ponto depois do conserto, de lado do banco na plataforma, em dois pontos);
em 12/11/2026, as refeitas do julgamento final: `d3-4a_i` (`teste_d3_4a_i`, das 21:01 às 21:10: o console de radar com a moldura redonda
e a mesa própria, na vitrine, na torre civil e na sala de rádio da base, e o expositor e a torre de perfumes tombados com a UV de cima no
leque e nos cacos, na vitrine e no free shop; a tela do console saiu um arco: a face da tela, de 7 px de altura, mostrava pela UV da
conta só a metade de cima da textura) e `d3-4a_j` (`teste_d3_4a_j`, das 21:18 às 21:25: o console com a textura inteira na face da tela,
a tela redonda inteira, na vitrine, na torre civil e na base). Uma rodada de fotos de outra frente pode começar com o build inteiro
rodando (a trava `cliente-modpack` só segura o começo do build: a 4R começou a dela às 21:11 de 12/11, um minuto depois de o build da 4A
começar). Depois da revisão das 116 fotos pelo integrador (12/11/2026, ~23:00: a peça pequena tem de ocupar boa parte do quadro, na
altura dos olhos, e os cortes que entraram sem foto), sem mexer no código: `d3-4a_k` (`teste_d3_4a_k`, das 23:05 às 23:13) e `d3-4a_l`
(`teste_d3_4a_l`, das 23:22 às 23:35). ⚑ OS PONTOS DO TP SE LEEM NO SAVE: o mundo de teste é o mesmo em toda rodada (a semente e o
código), então o bloco de cada peça (a latinha, o relógio, a cadeira de fio colada na mesa da 3I, os sacos dos silos) se acha nos saves
das rodadas de antes (o `le_regiao.py`; para um save inteiro, o leitor que só abre as seções com o nome na paleta) e a câmera vai pelo tp
no espectador. ⚑ A PEÇA PEQUENA PEDE OS OLHOS A ~1 BLOCO DO CHÃO: com os olhos a 1,6, a 2 ou 3 blocos, a latinha e os sacos ficavam
pontinhos (a `_k`); com os pés 0,6 abaixo do piso e a câmera a 1 a 2 blocos, ocupam o quadro (a `_l`). O carrinho de bebê na fila do
último voo não saiu: a busca da 2A só acha uma fila a até 32.000 (o terminal em -22651, -28544), e a fila não tem o carrinho da 4A; na
conta, todas as filas a até 48.000 estão em terminais que já têm o carrinho da 1D (a 4A só põe o dela, colado num poste da serpentina,
no terminal sem nenhum), e o primeiro da 4A fica a 52.607 blocos (14255, 45220). As fotos `d34_*` em `run/screenshots/` da pasta de build da
frente; as legendas em `legendas_4a.json` (121 fotos em 6 pranchas). O
`le_regiao.py` do integrador lê o bloco do save no ponto da conta: é o jeito de saber por que o mundo recusou.

### A frente 4S da decoração parte 3 (13/11/2026): o /dd decoracao4s, a vitrine e os roteiros d3-4s
A saúde e a emergência por dentro (o pedido e o que a frente fez: [[14-a-decoracao]], "A parte 3, a frente 4S"). O comando do dev
(`IrNa4S`, registrado no `DevilsDenDev`), no molde do da 4A:
- `/dd decoracao4s origem X Z`: a ORIGEM FIXA das buscas do "ir" (sem ela, a posição do jogador; a lição da 2A: a busca não anda com a
  câmera).
- `/dd decoracao4s ir COISA INDICE VISTA DIST ALT`: a INDICE-ésima coisa mais perto da origem; a câmera a DIST dela na VISTA (`lado`,
  `outro_lado`, `frente`, `tras`, `diagonal`, `diagonal_tras`, `cima`), ALT acima; dentro do cômodo, o mais livre dos oito rumos em volta
  (a câmera não atravessa a parede). As COISAS: o hospital (os setores novos, o raio-x, a lavanderia e o necrotério, pelo meio do cômodo; e
  as peças e as variantes que as definem), a farmácia e a conveniência, a delegacia (a sala de provas e o cartório pelo meio do cômodo, o
  espelho, a régua, o tripé, a bandeja e a grade da cela da sala grande), o presídio (a oficina de costura e a lavanderia pelo meio do
  cômodo, a bandeja, a grade e a porta arrombadas), o quartel (o EPR, o cilindro rolado, a mangueira) e o abrigo de mangueira (nos públicos
  e no comércio; no terminal; `abrigo_metro`, nas paredes de azulejo do metrô pelo `Emergencia4S.doMetro`, estação a estação;
  `abrigo_industria`, nos galpões pelo `Industria3I.daParedeNoMundo`, o distrito mais perto primeiro) e, desde a 4R no main, o POSTO DE
  SAÚDE (as salas pelo meio: `posto_espera`, `sala_de_vacina`, `sala_de_curativo`, `odontologia`, `farmacia_basica`, `consultorio_posto`;
  a cadeira de dentista, `dentista`, e o refletor pendurado, `dentista_refletor`) e a lavadora do presídio (`lavadora_presidio`, a foto de
  perto da lavanderia). As buscas alargam a 2.000, 6.000 e
  16.000 (a cidade: o hospital, a farmácia, a conveniência, a delegacia, o quartel, o shopping, o banco, o mercado, a escola) e a 4.000,
  16.000 e 32.000 (o presídio, o terminal, o metrô, a indústria e o necrotério: a primeira gaveta com o saco saiu a 13.568 blocos da
  origem, e o saco aberto não se achou a 16.000), a cidade mais perto primeiro, até bastar.
- `/dd decoracao4s contar RAIO`: quantas de cada coisa a até RAIO, com a mais perto, no chat e no log.
- `/dd decoracao4s vitrine` e `/dd decoracao4s vitrine ver N K`: o tablado (`VitrineDa4S`: uma fileira por bloco novo e pelas variantes
  novas dos de hoje, 34 fileiras; a parede de concreto atrás do encostado e do de parede; o de parede no bloco de cima do piso; o de dois
  blocos com os pés no bloco do oeste) e a câmera do oeste na janela K (3 peças) da fileira N.
- O teste `Decoracao4SNasBuscasTest` (dev): no mundo da semente 20261003, a partir da metrópole das rodadas (-2720, -4573), as coisas que o
  pedido exige se acham dentro das buscas; a saída dá o lugar e a distância de cada uma.
- Os roteiros (escritos pelo `roteiro4s.py` do scratchpad da frente): `d3-4s` (`teste_d3_4s`: a vitrine de perto, 68 fotos, de 3 em 3
  variantes), `d3-4s_b` (`teste_d3_4s_b`: a saúde no mundo, 45 fotos) e `d3-4s_c` (`teste_d3_4s_c`: a emergência no mundo, 38 fotos), cada
  um no mundo novo dele, com a visão noturna e a espera de 25 s na chegada dentro dos cômodos. As rodadas de conserto (o
  `roteiro4s_de.py`): `d3-4s_d` (`teste_d3_4s_d`: as janelas da vitrine refeitas, a mangueira meio enrolada, os filmes do negatoscópio e a
  balança; a saúde no mundo, 17 fotos) e `d3-4s_e` (`teste_d3_4s_e`: o aparelho de raio-x inteiro, a emergência, os abrigos do metrô e da
  indústria, 19 fotos); os cômodos novos de 3/4 (`diagonal 3 1`) em vez do `cima 7 7` (dentro do prédio, o "cima" esbarra no teto e a foto
  sai do chão visto de cima, sem os móveis de pé), as fotos que saíram apertadas e as que faltaram a 16.000 (pela busca longe). E a
  `d3-4s_f` (`teste_d3_4s_f`, o `roteiro4s_f.py`): o leito de UTI e a grade baixada de novo, no código final (a UTI passou a sortear antes
  se recebe os leitos). O teste das buscas roda num mundo de mentira (o relevo do `VariedadeTest`): o lugar que ele dá não é o do jogo
  (o leito mais perto saiu numa triagem a 79 blocos no teste e numa UTI a 36 no jogo); o ponto da foto se confere no log da rodada. E a
  `d3-4s_g` (`teste_d3_4s_g`, o `roteiro4s_g.py`, depois da 4R no main): o posto de saúde por dentro (cada sala de 3/4, com a visão
  noturna), a cadeira de dentista no mundo, o abrigo com o acionador de mais longe (`frente 4 0`: o de 3 saiu cortado na beira de cima) e a
  lavadora do presídio de perto (a lavanderia pelo meio deixava as lavadoras longe, atrás do entulho).

### A frente 4D da decoração parte 3 (13/11/2026): o /dd decoracao4d, a vitrine e os roteiros d3-4d
O comércio, o escritório, a casa, a praça, a igreja e a estação por dentro, e os cortes (o pedido e o que a frente fez: [[14-a-decoracao]],
"A parte 3, a frente 4D"). O comando do dev (`IrNa4D`, registrado no `DevilsDenDev`), no molde do da 4S:
- `/dd decoracao4d origem X Z`, `/dd decoracao4d ir COISA INDICE VISTA DIST ALT` e `/dd decoracao4d contar RAIO`, como os da 4S. As COISAS
  (107): cada linha e cada variante que vale mostrar (`fila_de_carrinhos`, `trilho_solto`, `expositor_tombado`, `assadeiras_leque`,
  `coifa_gordura`, `moenda_bagaco`, `chopeira`, `persiana_caida`, `cofre_fechado`, `forro_pendurado`, `computador_tela_estourada`,
  `gaveta_de_aco`, `cacos_bar`, `pingue_pongue_escola`, `pneus_minhoca`, `confessionario_tombado`, `velas_no_chao`, `balanca_plataforma`...),
  os cômodos refeitos (`garagem_latas` a `garagem_mancha`, `cabine`), os cortes (`miudos_bar`, `conserva`, `porta_pallet_desabada`,
  `torno_mecanica`, `bandejao_presidio`, `lixo_terreo`) e a rua pela conta (`obra_vala`, `obra_tapume`, `sacos_cacamba`, `bota_fora` pelo
  `Rua4D.miudos`; `ambulante_metro` pelo `Rua4D.ambulantes`). O que fica no alto (a coifa na parede, o forro pendurado) mira dois acima do
  piso, e a câmera anda na altura do piso e olha para cima (com a câmera no alto, a cabeça batia no teto e a foto saía de 1 bloco); desde a
  passada de juiz (13/11/2026), toda câmera anda no piso debaixo do alvo (o de parede fica acima dele) e passa pelos móveis da decoração (o
  `BlocoMovel`), parando no resto (a parede, o teto, o telhado de escada e de laje, o vidro), e não fica dentro de um móvel (recua para o
  alvo até o ar): com o ALT 1 e a parada em todo bloco, a cabeça batia no teto do cômodo de 3 de alto e, nos cômodos apertados, a gôndola e
  o balcão deixavam a câmera colada no alvo (as fotos pretas e as de parede da `d3-4d_b` e da `d3-4d_c`); parando só no bloco cheio, ela
  entrou no telhado da igreja; parando dentro do banco da igreja, a foto só mostrou o lado de dentro dele. As buscas
  alargam a 2.000, 6.000 e 16.000 (a cidade) e a 4.000, 16.000 e 32.000 (a rua, o presídio, a estação, o terminal e as raras: a balança da
  estação saiu a 28.525 blocos da origem no teste).
- `/dd decoracao4d vitrine` e `/dd decoracao4d vitrine ver N K`: o tablado (`VitrineDa4D`: uma fileira por bloco novo, as variantes novas
  dos de hoje e a dos tombados, 27 fileiras; a parede de concreto atrás do encostado e do de parede, a janela da persiana, o fogão debaixo da
  coifa, o teto do forro pendurado, as costas do confessionário) e a câmera do oeste na janela K (3 peças) da fileira N.
- O teste `Decoracao4DNasBuscasTest` (dev): no mundo da semente 20261003, a partir da metrópole das rodadas (-2720, -4573), as coisas que o
  pedido exige se acham dentro das buscas; a saída dá o lugar e a distância de cada uma.
- Os roteiros (escritos pelo `gera_vitrine.py` e pelo `gera_mundo.py` do scratchpad da frente), cada um no mundo novo dele, com a visão
  noturna e a espera de 25 s na chegada: `d3-4d` (`teste_d3_4d`: a vitrine de perto, 65 fotos, de 3 em 3 variantes, a câmera a 2,4 a 3,9
  blocos conforme o tamanho da peça), `d3-4d_b` (`teste_d3_4d_b`: o comércio da metrópole, 28), `d3-4d_c` (o escritório, o banco, a casa e
  os cortes de dentro, 31), `d3-4d_d` (a garagem e a cabine de dois lados com a câmera baixa, a praça, a obra, o bota-fora e a metrópole do
  terminal, 25), `d3-4d_e` (as vilas longe, 17) e `d3-4d_f` (os mais longe: a estação da vila, o presídio, as moendas e o ambulante do metrô, 11);
  a `_b` e a `_c` rodaram com a câmera de antes (o ALT 1); da `_d` em diante, o ALT 0 e o modo espectador. As de conserto (o `gera_g.py`):
  `d3-4d_g` (`teste_d3_4d_g`: a vitrine das peças refeitas e do confessionário de frente, o cofre da porta forçada, e 15 do mundo de novo,
  26) e `d3-4d_h` (`teste_d3_4d_h`: o resto do mundo de novo e a cabine da polícia pelo `tp` absoluto, da porta e na diagonal, o lugar lido
  no save da `_d`, 23) e `d3-4d_i` (`teste_d3_4d_i`: o cabide refeito de novo na vitrine e nas roupas do mundo, a máquina de café, o
  velário tombado, o expositor tombado, a coifa caída e a cabine pela porta, a oeste, e de dentro da parede do leste, no espectador; a da
  `_h` tinha mirado a parede do leste, sem a porta, 15). A vitrine do confessionário põe o rumo 0 (a frente para o oeste, a câmera; no rumo
  3 a foto só via as costas).

### O conserto das respostas do dono (05/11/2026): as vitrines e os roteiros d3-respostas
As vitrines ganharam o que as respostas pediam ver: a DA 3C, no fim (os de antes não andam), o item 17 (o carro-forte do banco com a porta de
trás aberta e os malotes) e o 18 (o arrombado capotado): agora 19 itens, do 0 ao 18; a DA 3O põe o POSTE DE MADEIRA atrás dos transformadores
pendurados (o inteiro e o estourado, nada flutuando nem na vitrine). O `tp @s ~dx ~dy ~dz YAW PITCH` do jogo, no roteiro, leva a câmera a
partir do "ver" de uma vitrine (o estourado e o inteiro lado a lado de 3/4; o painel suspenso de lado). As rodadas (cada uma num mundo novo da
semente 20261003): `d3-respostas` (`teste_d3_respostas`, das 11:41 às 11:51: as vitrines do arrombado, do transformador e do painel; o
arrombado da rodovia, o mesmo da 3C, em 6.527, -8.455, achado em ~3 min; o estourado a 4.612 da origem, a caçamba a 103, o caminhão na baia em
-11.107, -381, a placa no teto do terminal; inválidas: a vitrine 3C 18 e 19, que eram o 17 e o 18; a 3O de 10 blocos, com a fileira da
seccionadora na frente; o painel de lado, a menos de 1 bloco; o caminhão na diagonal, no teto; o painel suspenso do mundo, que o jogo não acha
a até 32.000, como na 2A; o "transformador", que acha o saqueado: o inteiro é o `transformador_no_poste`) e `d3-respostas_b`
(`teste_d3_respostas_b`, das 11:52 às 11:59: o que faltou). As fotos `dresp_*` e `dresp_b_*`; as inválidas em
`run/screenshots/invalidas_respostas/`.

### A frente 4R (10/11/2026): o /dd decoracao4r e o roteiro d3-4r
O `/dd decoracao4r` (IrNa4R): `origem X Z`, `ir COISA INDICE VISTA DIST ALT`, `contar RAIO`, `vitrine` e `vitrine ver N` (a VitrineDa4R:
uma fileira por bloco da 4R, os estados com a frente para o oeste, a parede de concreto atrás). As COISAS: os prédios (a garagem e a
desabada, o posto, a porta giratória e a estilhaçada, a gaiola, a teresa, a torre e a corda da torre, o heliponto, a tabela e a partida, a
cabine, o skate, os frades e a pipa da praça; a garagem e o posto se veem por fora, o ponto a 1,5 da porta e da fachada; a teresa e a corda,
pelo lado da parede de onde pendem), a rua e a rodovia (a fita de pregos e a partida, a pilha, o pisca, o cavalete partido, o cone esmagado, o
pilarete e o arrancado, o frade da esquina, a vala na pista e na calçada, o tapume do lote, a pipa e o tênis no poste, o sinal de mastro e o
caído, o lixão e o queimado, a pipa no fio) e as obras do mundo (a pista de obstáculos e o pórtico caído, as macas, os extintores, os
tombadores, o barrilete, os fardos, a caçamba, a malha, os miúdos do pátio, o terceiro trilho, o auto de linha). As buscas alargam a 2.000,
6.000, 16.000 e 32.000 (o fio e o terceiro trilho, até 6.000). O Frente4RNasBuscasTest mede cada uma a partir de (-2720, -4573), a semente
20261003. O roteiro `mods/dev/roteiros/d3-4r.txt` (o mundo teste_d3_4r): 26 fotos da vitrine e 48 das coisas. A 1ª rodada (10/11/2026)
esgotou os 20 minutos do roteiro na busca do sinal caído (dois minutos até 32.000, e nenhum: "TEMPO ESGOTADO"); o comando que não acha
nada não para o roteiro, mas a foto seguinte sai do lugar de antes (apague-a). O que faltava foi no `d3-4r_b` (o mundo teste_d3_4r_b), com
o sinal caído por último e as 11 fotos refeitas (a porta giratória sem o roxo da UV, a garagem e o posto por fora). No jogo, a pista de
obstáculos, o pórtico caído, as macas e o extintor dos tanques não se acharam a até 32.000 da origem (no mundo dos testes, sim): as bases
dependem do chão; essas ficam na vitrine e no Militar4RTest. A `d3-4r_c` (11/11/2026) refez o terceiro trilho com a visão noturna (no túnel, sem ela, a foto sai
escura) e achou o tombador deitado dentro de um galpão (consertado: só a céu aberto); a `d3-4r_d`, o tombador depois do conserto, de
cima. As fotos das buscas sem achado ficam fora, em `run/screenshots/descartadas_4r/` da pasta de build. Em 12/11/2026: a `d3-4r_e` (as coisas
das bases a partir da base aérea do jogo: nenhuma), a `d3-4r_v` (a vitrine de novo: com uma fileira a cada 4, a câmera ficava atrás das
paredes da fileira de antes; agora a cada 16, o corredor limpo), a `d3-4r_f` (a pilha tombada e o frade rolado, que estavam enterrados no
modelo; o tapume de cima, que não deu) e a `d3-4r_g` (o sinal de mastro depois do conserto da construção, a pipa no fio). O leitor do save
(`integrador/ler_save.py SAVE X Z RAIO Y0 Y1 filtro`) separa o bloco que falta do modelo que não aparece. Em 13/11/2026, a `d3-4r_h` (o pedido do
integrador): a vitrine de PERTO pelo `tp` no modo espectador, a 3 blocos de cada grupo de 3 variantes e na altura dos olhos (124 fotos
`d4r_vitrine_<peça>_<i>_<j>`, o canto da vitrine em -1200, 67, -4654, a mesma conta em cada rodada), a pipa da árvore pelos 4 lados (só a do
outro lado a mostra) e o terceiro trilho de lado. ⚠ O corredor de uma fileira apaga as paredes da fileira de antes onde os z coincidem.

### A E1 da Alpha (19/11/2026): as medidas e o movimento do roteiro, e o jogador de teste
O pedido é o `docs/design/estudos/alpha-jogavel/pedidos/E1.md` (o pacote 1) e a lista, o `docs/design/estudos/alpha-jogavel/lista-e1.md`: as
provas que a foto parada não dá, o que se configura (o FPS) e o que se mexe (o jogador andando, a câmera girando, o jogador de teste
fugindo da criatura). Os passos servem a todas as frentes; os roteiros de antes rodam iguais.

**Os passos novos** (o `Roteiro` lê e confere, com a linha no erro; o `ExecutorRoteiro` roda; o `medir_fps`, o `sobrevivencia`, o
`andar`, o `correr` e o `olhar` vêm depois de um `mundo`):

| passo | faz | a saída |
|---|---|---|
| `medir_fps SEGUNDOS NOME [jogador ou interface] [fundo]` | o tempo de cada quadro do cliente por SEGUNDOS (1 a 3.600), lido do `FrameTimer` do jogo, o do gráfico do F3: o intervalo entre o fim de um quadro e o do seguinte, com o tique, o desenho, a troca da tela e as esperas do VSync e do teto. **Livre** (sem opção): o VSync desligado, o teto no "ilimitado", a interface escondida (o F1) e o cronômetro da placa ligado (o do F3; com o F1 a tela do F3 não se desenha), só durante a medida, e de volta ao que eram no fim: a folga da máquina, com a amostra do "GPU: N%" do jogo uma vez por segundo. **`interface`**: o livre com a interface à vista e sem a amostra da placa. **`jogador`**: as opções como estão (o padrão do jogo é o VSync e o teto de 120; a tela de 60 Hz corta em 60). Sem `fundo`, o roteiro espera; com `fundo`, os passos seguintes rodam durante a medida, e o `sair` e o `entregar` esperam ela acabar. O TEMPO ESGOTADO corta a medida (o resumo diz `cortada`) | `saida/NOME/quadros.csv` e `saida/NOME/resumo.csv`; o resumo numa linha do `roteiro.log` |
| `brilho V` | o brilho (gamma) do jogo, de 0 a 1 (0.5 é o padrão; o jogo devolveria ao padrão calado um valor fora disso). O `sair` devolve (o `entregar` não: fica o que o roteiro pôs) o brilho de antes do primeiro `brilho` | "brilho de A para B" no log |
| `sobrevivencia` | o `/gamemode survival` e a espera do modo no cliente (até 200 tiques; sem ele, ERRO e o roteiro para). A resistência fica com quem mede (a V5 usa o dano virtual) | a vida, a comida e se está no chão |
| `limite MIN` | o limite da rodada no lugar dos 20 min (1 a 85; um só, conta desde o começo do roteiro, de onde estiver o passo). A chamada do `rodada_em.sh` fica abaixo de 90 min: abrir o jogo leva ~1 a 2 min antes do roteiro contar | "limite do roteiro" no começo do log; "TEMPO ESGOTADO (o limite de MIN min)" |
| `andar SEGUNDOS DIREÇÃO` e `correr SEGUNDOS DIREÇÃO` | a tecla segurada por SEGUNDOS (0.05 a 600), em relação a onde o jogador olha: `frente`, `tras`, `esquerda`, `direita`. Não pula: o obstáculo para o jogador. O `correr` segura a tecla de correr do jogo (as regras do jogo valem: a fome acima de 6, sem cegueira, sem usar item; para trás não corre) | "andar frente: de (x, y, z) a (x, y, z), D blocos em S s (V blocos/s)" |
| `andar SEGUNDOS X Z` e `correr SEGUNDOS X Z` | para um ponto (`~` é relativo aos pés: `~20 ~0`): vira para ele a cada tique, pula o obstáculo de 1 bloco e para a 0,7 bloco dele (ou nos SEGUNDOS) | o mesmo, com "chegou" ou "parou a D blocos" |
| `olhar SEGUNDOS YAW PITCH` e `olhar SEGUNDOS X Y Z` | gira a câmera do ângulo de agora até o pedido em SEGUNDOS (0 é na hora), pelo caminho mais curto e a cada quadro (liso). Os ângulos do `/tp`: yaw 0 é o sul, -90 o leste, 90 o oeste, 180 o norte; pitch -90 é o céu, 90 o chão; `~` é relativo ao ângulo de agora (`olhar 2 ~90 ~0`) ou, no ponto, aos pés | "olhar: yaw Y, pitch P" |

- **O movimento é a entrada do jogador** (a `EntradaDoRoteiro`, no lugar do teclado do `LocalPlayer`, pedida a cada começo de tique, antes
  do `aiStep`): o movimento, o pulo e a corrida passam pelas regras do jogo como os de uma pessoa. O `ignorarTecladoEMouse` do roteiro solta
  as teclas no começo do tique; a tecla de correr é apertada de novo depois, dentro do tique, e não conta como teclado do dono.
- **O `quadros.csv`**: `quadro,inicio_ms,ms` (o número do quadro, o começo dele em ms desde o começo da medida e o tempo dele em ms, com 3
  casas). **O `resumo.csv`**: uma linha de cabeçalho e uma de valores: `nome, modo` (livre ou jogador), `segundos_pedidos`,
  `segundos_medidos`, `quadros`, `fps_medio`, `mediana_ms`, `p95_ms`, `p99_ms`, `lento1_ms`, `fps_lento1`, `pior_ms`, `cortada`, `largura`
  e `altura` (a janela em pixels), `tela_cheia`, `vsync` e `teto_fps` (os que valeram na medida), `distancia`, `simulacao`, `graficos`,
  `nuvens`, `x, y, z, yaw, pitch`, `hora_do_dia`, `chunks_desenhados`, `entidades`, `gpu_pct_mediana` e `gpu_amostras` (o "GPU: N%" do
  jogo no livre: o tempo da placa num quadro sobre o tempo do quadro; a 1ª troca do segundo fica de fora), `gpu_ms_estimado` (a mediana do
  quadro vezes o GPU%), `o_jogo_diz` (o `fpsString` do F3 no fim: o FPS do último segundo, o teto, o VSync; fora do livre, sem o GPU%,
  que o jogo deixa velho), `placa` (o `GlUtil.getRenderer`) e `data`. O `modo` é `livre`, `livre_interface` ou `jogador`.
- **A conta** (o `Quadros`, testado pelo `RoteiroTest`): a mediana (com número par, a média dos dois do meio); o p95 e o p99 pelo posto
  mais perto (o menor quadro que deixa P% abaixo dele ou iguais); **o 1% mais lento** é a MÉDIA do 1% de quadros mais demorados (pelo
  menos um) e o `fps_lento1` é o FPS dela; o FPS médio é os quadros pelo tempo somado. Medida sem quadro é ERRO no log (o zero é defeito).
- **O jogador de teste** (`JogadorDeTeste`, no cliente): `/dd teste jogador fugir|bater|parado [RAIO] [NOME]` e `/dd teste jogador
  desligar`. A cada tique acha a entidade hostil viva mais perto até RAIO blocos (4 a 128; 32 sem dizer): qualquer `Enemy` do jogo ou dos
  mods, genérico. No `fugir`, corre para longe: conta as casas livres em linha (até 4; cada casa passável tem o pé e a cabeça livres, o chão
  até 3 abaixo e nenhum líquido, ou é um degrau de 1 bloco) no "para longe" e a ±30, ±60, ±90 e ±120 graus dele, e corre pela primeira com
  as 4 casas, ou pela de mais casas (o `Rumo.escolherFuga`); segue na direção de antes enquanto ela tem as 4 casas e fica a até 120 graus
  do "para longe" (a teima); andou menos de 1 bloco em 20 tiques, está preso, e a direção de antes e as a menos de 45 graus dela ficam de
  fora (o resumo conta as vezes: `fuga_presa`). Pula o obstáculo de 1 bloco e bate quando ela está ao
  alcance (3 blocos dos olhos até a caixa dela, a visão livre e o golpe carregado); no `bater`, vai até ela (correndo a mais de 4 blocos) e
  bate com o golpe carregado; no `parado`, não se mexe nem bate. O golpe é o do clique (`MultiPlayerGameMode.attack`). Morto, conta a
  morte e renasce depois de 2 s. Enquanto um `andar`, `correr` ou `olhar` do roteiro roda, só escreve. O comando nasce no servidor do jogo
  de um jogador (é um comando do SERVIDOR, não do cliente: nenhum `/dd` fica no cliente) e é registrado pelo cliente (o `GanchosDaE1`,
  que o `DevilsDenDevClient` chama por uma linha): o servidor dedicado não tem jogador para mover. Ligado, ele toma o
  teclado do jogador; o `desligar` (ou o fim do roteiro: o `sair` e, desde 21/11/2026, o `entregar`; ou fechar o jogo) devolve.
- **O `jogador.csv`** (em `saida/NOME/`, NOME `jogador_de_teste` sem dizer): `tique,modo,acao,x,y,z,vida,alvo,alvo_tipo,alvo_x,alvo_y,
  alvo_z,distancia,golpes`, uma linha por tique; a ação é `sem_alvo`, `fugindo`, `batendo`, `indo`, `carregando`, `parado` ou `morto`; a
  distância é a dos pés aos pés, em blocos; o alvo é o id da entidade e o tipo (`minecraft:husk`). **O `jogador_resumo.txt`** (no
  `desligar`): os modos, os tiques, os tiques com alvo e fugindo, os golpes, a distância inicial, final, mínima, média e máxima, a vida
  mínima e as mortes. Um nome novo (ou ligar de novo depois do `desligar`) começa outro CSV.
- **As receitas:**
  - o FPS de uma cena parada: o `dd ir` (ou a busca), `sincronizar`, `esperar 400` (os chunks da distância 12 chegam), e `medir_fps 60
    NOME` e `medir_fps 60 NOME_jogador jogador`;
  - o FPS andando ou voando (o chunk que carrega): `medir_fps 30 NOME fundo` e logo depois `correr 30 frente` (ou a sequência de passos);
  - a noite medida (a V5): `limite 30`, `mundo medida_alpha_v5_1 20261003` (sem `teste_`: o `rodada_em.sh` não apaga), `sobrevivencia`,
    `comando time set 13000`, `comando dd teste jogador fugir 48 noite1`, `esperar 10460` (a noite inteira, 13.000 a 23.459), `comando dd
    teste jogador desligar`, `sair`;
  - os passos num material (a S0): o `dd ir` até o piso, `olhar 0 -90 0` e `andar 5 frente` (o obstáculo para o jogador: o caminho limpo);
  - o terror no brilho padrão (sem a visão noturna): `brilho 0.5` antes da foto de noite.
- **O 1º ensaio** (19/11/2026, 23:33 a 23:41; `e1-ensaio.txt` e `e1-ensaio-limite.txt`, o mundo `teste_alpha_e1`, a semente 20261003, a
  tela cheia de 1920 x 1200 das rodadas; com outras frentes rodando, então **nenhum número de FPS daqui é a base**): o conferidor passou
  34 de 35 pontos da lista.
  - o `medir_fps`: as 5 medidas com os quadros, uma linha do CSV por quadro, os segundos a ±1% e a ordem mediana ≤ p95 ≤ p99 ≤ pior. O
    ermo ao meio-dia em (289, 338): livre 60,1 FPS (mediana 16,73 ms) e como o jogador 59,7 (16,73 ms; o pior 64 ms); a avenida em
    (-2715,5; -4623,9): livre 30,5 FPS (mediana 34,5 ms, o 1% mais lento 46,5 ms); a mesma à meia-noite com a tempestade: livre 44,8 (a
    neblina da tempestade fecha a vista); o livre no fundo, durante uma corrida: 60,4. ⚠ No ermo o livre saiu igual ao com VSync, os
    quadros alternando 15 e 18 ms em volta de 16,7 (o ritmo da tela), e na avenida o livre saiu contínuo de 17 a 46 ms: abaixo de 60 o
    livre funciona; acima, algo segurava em 60 (o 2º e o 3º ensaios, abaixo);
  - o `brilho`: a foto de noite com o 1 saiu 2,67 vezes mais clara que com o 0 (a luminância média 32,1 contra 12,0); o `sair` devolveu
    o 0,5;
  - o `sobrevivencia`: o modo virou na hora (a vida 20, a comida 20, no ar: caiu na arena);
  - o `andar 5 frente`: 21,3 blocos (4,27 blocos/s; o jogo, 4,32); o `correr 3 frente`: 16,8 blocos (5,59 blocos/s, 1,31 vez o andar); o
    `correr 10 ~-30 ~0`: chegou em 5,4 s; o `olhar 2 0 30`: yaw 0,0 e pitch 30,0; o `olhar 1 ~20 ~1 ~0`: yaw -90,0 e pitch 1,8 (a conta:
    1,78);
  - o `limite 2`: "TEMPO ESGOTADO (o limite de 2 min)" a 2 min 0 s do começo do roteiro;
  - o jogador de teste: 30 s de `fugir` de um husk a 6 blocos: a distância foi de 6,0 a 31,9 (a média 19,7), `fugindo` em 594 dos 602
    tiques, nenhum golpe recebido; **o defeito achado**: no canto da arena ele oscilou entre as duas paredes e ficou ~10 s a menos de 0,4
    bloco/s (consertado: a teima e o preso, no `Rumo.escolherFuga`); o `bater` não teve alvo (a fuga levou o husk para fora do raio: o
    roteiro, não o código); nenhuma linha de "teclado ou mouse ignorado" (a tecla de correr apertada pela entrada não conta).
- **O 2º ensaio** (20/11/2026, 01:24 a 01:30; `e1-ensaio-b.txt`, já com o main `c79d38c8`) e **o 3º** (04:32 a 04:36; `e1-ensaio-c.txt`):
  - **o livre não está preso em 60**: olhando para o céu, o livre deu 357 FPS e o jogador 60 (o VSync); o mesmo ermo em (289, 338) deu
    no livre 60 FPS às 23:35 (o 1º ensaio), 217 às 01:28 (o 2º) e 465 às 04:35 (o 3º; 428 de novo 30 s depois); no 3º, o livre com a
    interface à vista deu 463 (a interface não pesa). A diferença é a carga da máquina na hora (as outras frentes: 13 `java.exe` vivos às
    04:35), não o passo: **o número de base só vale com a máquina sozinha** (a trava `maquina-sozinha`);
  - a amostra da placa: no ermo, a placa em 61 a 85% do quadro (~1 a 3 ms); na avenida, 53% de um quadro de 25 ms (o gargalo ali é a
    CPU, não a placa); na noite com a tempestade, 43% de 37 ms;
  - o jogador de teste: o `bater` acertou 4 golpes com a espada de ferro e o husk morreu; o `parado` não se mexe (fora o embalo dos
    primeiros tiques); a fuga no mesmo canto da arena, contada em segundos abaixo de 1 bloco/s: 9 no 1º ensaio, 12 no 2º (só a teima e o
    preso, olhando 2 casas: alternava entre as diagonais a cada 8 tiques) e **0 no 3º** (as casas livres até 4 e o caminho mais longo): no
    canto ela anda a 1,3 a 4,7 blocos/s e sai ao longo da parede quando o husk chega; a distância mínima 4,2 e a média 18,7.
- **O FPS DE BASE** (20/11/2026, 08:48 a 08:56; `e1-fps-base.txt`, o worktree congelado em `862109d5`, o mundo `teste_alpha_e1_base`, a
  semente 20261003; a 680M, a tela cheia de 1920 x 1200, 12 chunks, Detalhado, as nuvens detalhadas; **com a trava `maquina-sozinha`**: antes,
  5 `java` vivos e nenhum com CPU acima de 10% de um núcleo, 9,5 GB livres; a amostra a cada ~27 s durante as medidas: nenhum `java` de fora
  com CPU, só o jogo; 3,4 a 3,6 GB livres com o jogo aberto). 60 s cada; os números vão à G0, à G3 e à V1:

  | a cena | o modo | FPS médio | mediana | p95 | p99 | o 1% mais lento | pior | a placa |
  |---|---|---|---|---|---|---|---|---|
  | (a) o ermo ao meio-dia, em (289, 338) | livre | 462,1 | 1,95 ms | 3,79 ms | 5,32 ms | 6,70 ms (149 FPS) | 21,9 ms | 81% (~1,6 ms) |
  | (a) | jogador | 59,7 | 16,69 ms | 18,69 ms | 20,91 ms | 26,36 ms (38 FPS) | 191,2 ms | — |
  | (b) a avenida da metrópole com veículos, ao meio-dia | livre | 65,9 | 14,77 ms | 18,39 ms | 25,61 ms | 31,67 ms (32 FPS) | 37,0 ms | 68% (~10,0 ms) |
  | (b) | jogador | 41,1 | 21,79 ms | 35,59 ms | 51,79 ms | 53,52 ms (19 FPS) | 56,9 ms | — |
  | (c) a mesma avenida à meia-noite, com a tempestade | livre | 61,7 | 15,14 ms | 24,54 ms | 34,52 ms | 35,87 ms (28 FPS) | 40,3 ms | 78% (~11,8 ms) |
  | (c) | jogador | 38,4 | 23,28 ms | 36,87 ms | 53,31 ms | 55,85 ms (18 FPS) | 83,2 ms | — |

  - os chunks desenhados: 322 no ermo, 411 na avenida; as 6 medidas passaram no conferidor (uma linha do CSV por quadro, os segundos a
    ±1%, a ordem mediana ≤ p95 ≤ p99 ≤ pior, o 1% ≥ p99, o VSync e o teto de cada modo); os arquivos ficam na pasta de build da base
    (`wt-alpha-e1-base-build`, fora do OneDrive): o `run/saida/base_*` e o retrato da máquina (`retrato_base.txt` e `retrato_durante.txt`);
  - **o que os números dizem:** no ermo a máquina sobra (a placa ~1,6 ms por quadro) e o jogador vê os 60 da tela; na cidade o quadro
    livre fica em ~15 ms, perto dos 16,7 da tela, e com o VSync (o padrão do jogo) cada quadro que passa disso espera a vez seguinte da tela:
    o jogador vê ~41 FPS de dia e ~38 de noite, com o 1% a ~18 FPS; a placa a 68 a 78% do quadro na cidade (o gargalo é ela, mais que a
    CPU). É a linha de base do jogo sem nada: a criatura (a V1), o Sodium e o Iris (a G0) e os degraus (a G3) se medem contra ela, com o
    mesmo roteiro e a mesma trava.

### O pacote 2 da E1 (20/11/2026): a captura, o som do jogo num WAV, o volume e a estação em lote
O pedido é o `docs/design/estudos/alpha-jogavel/pedidos/E1.md` (o pacote 2) e a lista, a seção 4 da `lista-e1.md`: o que se mexe, pela
captura (o `gravar`); o que se ouve, pela gravação (o WAV do jogo e o `gravar_som`); e a estação que roda os tiros dos pacotes num trem e
faz as pranchas para os olhos. Os passos servem a todas as frentes; os roteiros de antes rodam iguais.

**O WAV do jogo** (o escritor "wave" do OpenAL Soft): o jogo de teste usa o OpenAL Soft 1.23.0 do LWJGL 3.3.2 (o `OpenAL.dll` que o LWJGL
extrai em `%TEMP%\lwjgl_pedro\3.3.2-snapshot\x64\`; as cadeias `ALSOFT_DRIVERS`, `ALSOFT_CONF`, `Wave File Writer`, `file` e `bformat`
conferidas no próprio DLL). Com `ALSOFT_DRIVERS=wave` e o `ALSOFT_CONF` apontando um alsoft.ini com `[wave] file=...`, o mix inteiro do
jogo vai para o arquivo no lugar do alto-falante, no tempo real (o escritor conta o relógio e alcança o atraso: o arquivo tem a duração
de verdade mesmo com a máquina carregada). O ambiente chega ao jogo pelo Gradle (o daemon toma o ambiente do cliente a cada build, e o
`runClient` herda); vale só para o jogo daquela chamada (o Windows, as outras rodadas e a sessão de vídeo seguem no alto-falante; nada se
instala). **A chamada:** `bash C:/Users/pedro/.devilsden-build/integrador/som_wav.sh <DEVILSDEN_BUILD> <comando...>` (o som gravado é
medida: dentro do `maquina_sozinha.sh`):

    bash .../maquina_sozinha.sh <frente> bash .../som_wav.sh <BD> bash .../rodada_em.sh <worktree> <BD> <roteiro>

O `som_wav.sh` escreve `<BD>/som/alsoft.ini` (48 kHz, 2 canais, 16 bits), apaga o `jogo.wav` de antes e põe o ambiente (o log do OpenAL em
`<BD>/som/alsoft.log`). A prova no log do jogo: "OpenAL initialized on device Wave File Writer" (sem o escritor, "... OpenAL Soft on
Alto-falantes"). O `jogo.wav` é UM por abertura do jogo (o 2º roteiro da mesma chamada escreve por cima); os passos copiam dele o trecho
de cada um na hora. O escritor deixa os tamanhos do cabeçalho em 0xFFFFFFFF até o jogo fechar (o `Wav` e o `lab/analisa_som.py` leem até o
fim do arquivo).

**Os passos novos** (o `Roteiro` lê e confere, com a linha no erro; o `ExecutorRoteiro` roda; o `gravar` e o `gravar_som` vêm depois de
um `mundo`; o `medir_fps`, o `gravar` e o `gravar_som` podem rodar juntos, cada um com o `fundo`, e o `sair`, o `entregar` e o fim do
roteiro esperam os três):

| passo | faz | a saída |
|---|---|---|
| `gravar SEGUNDOS NOME [1, 2, 4, 5, 10 ou 20] [interface] [fundo]` | os quadros do jogo por SEGUNDOS (1 a 600; até 2.400 quadros), QPS por segundo (20 sem dizer: um por tique). Cada quadro é o quadro principal lido da placa num tique (o mesmo do `Screenshot.takeScreenshot` e da `foto`: o último desenhado); só a leitura fica na linha do desenho (o tempo dela vai no CSV), e a redução para 960 de largura (a tela cheia de 1.920 cai à metade, a média de cada 2 × 2), o espelho e o PNG vão a 2 trabalhadores do fundo, de prioridade baixa. Sem `interface`, a interface fica escondida desde 2 tiques antes do 1º quadro (a interface tem dono: o `InterfaceEscondida`, e a medida que acaba no meio da gravação não a mostra). A fila do fundo cheia (24) perde o quadro e conta. Com o WAV do jogo, o trecho do som junto | `saida/NOME/quadros/NNNNN.png`, o `gravar.csv` (`quadro,tempo_ms,leitura_ms,arquivo`: a hora desde o 1º quadro e a leitura na linha do desenho), o `gravar_resumo.csv` (os quadros, os perdidos, as vagas puladas, a janela e o PNG, a leitura (mediana, p95, pior), o PNG no fundo, os MB, a interface, o som) e o `som.wav`; a linha no log |
| `gravar_som SEGUNDOS NOME [fundo]` | o trecho do WAV do jogo (1 a 3.600 s): a posição do arquivo no começo do passo e SEGUNDOS de som depois; quando o WAV passa do fim, a cópia no fundo. A posição é o tamanho do arquivo (o escritor grava a cada ~10 ms e a biblioteca do C junta até 4 KB, ~21 ms): o trecho começa até ~30 ms antes do passo. Sem o WAV do jogo (o jogo aberto sem o `som_wav.sh`), o ERRO com o porquê, e o roteiro segue | `saida/NOME/som.wav` (o formato do jogo, o cabeçalho certo) e `saida/NOME/som.csv` (`nome,segundos_pedidos,segundos,inicio_no_wav_s,taxa,canais,bits,formato,wav_do_jogo,cortado,data`); a linha no log |
| `volume CATEGORIA V` | o volume de uma categoria de som, de 0 a 1 (as opções do jogo): `mestre`, `musica`, `discos`, `clima`, `blocos`, `hostis`, `neutros`, `jogadores`, `ambiente`, `vozes`, ou o nome do jogo (`master`, `music`, `record`, `weather`, `block`, `hostile`, `neutral`, `player`, `ambient`, `voice`). Pode vir antes do mundo. O `sair` devolve o de antes de cada categoria (o `entregar` não: fica o que o roteiro pôs) | "volume X (Y) de A para B" no log |

**Depois da rodada** (os scripts do lab; a tabela do doc 01):
- `python lab/captura.py <BD>/run/saida` (ou `saida/NOME`): a folha de 12 quadros (`folha.png`, 4 × 3, a hora em cada um, comprimida:
  o que os olhos veem e o que vai ao Git), o vídeo (`video.mp4`, H.264: o concat do ffmpeg com a duração de cada quadro pela hora do
  CSV, no ritmo pedido, com o som do trecho em AAC) e os PNG apagados depois do ffprobe (`--manter-png` guarda);
- `python lab/analisa_som.py tudo <BD>/run/saida`: em cada `saida/NOME/` com `som.wav`, o `espectrograma.png` (a frequência em escala log,
  de 40 Hz a 20 kHz, o nível embaixo, os sons achados marcados; comprimido), o `eventos.csv` (a hora, o pico, a frequência dominante e o
  centroide de cada som), o `rt60.csv` (o EDT, o T20 e o T30 de cada estalo, pela integral de Schroeder) e, no trecho de 20 s ou mais, o
  `vento.png` (a autocorrelação do envelope); o `analise.csv` da pasta, uma linha por trecho. Um por um: `eventos`, `rt60`, `centroide`,
  `vento`, `espectrograma`. As contas estão no cabeçalho do script;
- `python lab/analisa_som.py kit <lista.txt> --saida <pasta fora do OneDrive>`: o **kit de escuta** do dono (os WAV e os espectrogramas
  numerados, com o `OUVIR.txt`: o que ouvir em cada e as medidas); a lista tem uma linha `caminho | o que ouvir` por som.

**A estação em lote** (`python C:/Users/pedro/.devilsden-build/integrador/estacao.py`, fora do repo; o plano da Alpha, 4.3): os pacotes
que não fazem a própria rodada mandam a **lista de tiros** (`integrador/estacao/tiros/<pacote>.txt`: os `roteiro`, os tiros `foto`,
`video`, `som` e `fps` com `NOME | legenda | o que conferir`, o `wav` e o `geral`; o formato no cabeçalho do script, o molde é o
`E1-p2.txt`). `estacao.py confere <pacote>` confere a lista contra o worktree do trem; `estacao.py rodada <trem> <pacotes...>` apaga as
saídas de antes, roda os roteiros de todos numa chamada do `rodada_em.sh` (ou em mais, cada uma abaixo de 90 min pelos limites), dentro do
`som_wav.sh` se há tiro de som e do `maquina_sozinha.sh` se há som ou FPS, junta os vídeos e analisa os sons, copia o que cada tiro
produziu para `C:\Users\pedro\.devilsden-build\estacao\<trem>\<pacote>\`, faz as pranchas (`prancha-<pacote>-N.png`: as fotos 2 por linha,
as folhas e os espectrogramas 1 por linha, o id e a legenda; o tiro que faltou vira a caixa FALTOU) e o **pedido dos olhos**
(`olhos-<pacote>.md`: o que abrir, como ler a folha e o espectrograma, a lista com o que conferir e os números, as regras do dono que se
veem e o formato do veredito: uma linha por tiro, OK, DEFEITO ou FALTOU, e VERDE ou VERMELHO). O integrador dá o `olhos-<pacote>.md`
inteiro a um agente novo, curto, de contexto limpo; `--sem-rodada` colhe o que a pasta de build já tem (o pacote que rodou sozinho).

**As receitas:**
- o vídeo de uma perseguição: `gravar 20 NOME fundo` e logo os passos (`comando dd teste jogador fugir ...`, `esperar 400`); depois o
  `lab/captura.py`;
- o som de um material (a S0): `volume ambiente 0` e `volume clima 0` (o vento fora), `gravar_som 5 NOME fundo` e os passos (`andar 5
  frente` no piso), e o `analisa_som.py centroide`;
- o eco de uma sala (a S1): `volume ambiente 0` e `volume clima 0` antes (o vento cobre a cauda: o ensaio, abaixo), `gravar_som 14 NOME
  fundo` e os estalos 3 s um do outro (`comando playsound ... master @s ~ ~ ~ 1 1`), na sala e no ar livre; o `analisa_som.py rt60`
  compara;
- o vento (a S2): `gravar_som 600 NOME` no ermo (o `limite` cobre os 10 min), sem mexer no volume do ambiente antes (o volume 0 PARA o laço
  do vento, e ele não volta sozinho: o ensaio), e o `analisa_som.py vento --png`;
- o peso de uma coisa no FPS: o `medir_fps 20 NOME_sem` e, com ela, `medir_fps 20 NOME_com fundo` ao mesmo tempo que ela.

**O ensaio** (20/11/2026, das 09:15 às 09:21: o `e1p2-ensaio.txt` dentro do `som_wav.sh` e do `maquina_sozinha.sh`, o mundo
`teste_alpha_e1p2`, a semente 20261003, a tela cheia de 1.920 × 1.200, a máquina sozinha; às 06:54, o escritor provado antes, fora do jogo,
num Java mínimo com o mesmo `OpenAL.dll`: o tom de 440 Hz no WAV, no lugar certo):
- **o WAV do jogo**: "OpenAL initialized on device Wave File Writer" no log do jogo (o ambiente passou pelo Gradle ao `runClient`; o
  `alsoft.log` leu o ini do `som_wav.sh`); o `jogo.wav` com 57 MB (~4 min 56 s, da abertura do som ao fim). Os 11 trechos do `gravar_som`
  com os segundos pedidos, exatos. A prova: o pling do tom 1 com a frequência dominante em 370 Hz e o do tom 2 em 740 Hz; os sons a 2,08,
  2,14, 2,02 e 2,12 s um do outro (a bigorna sai em 2 eventos: a pancada e o tinido); o trecho começa a 53,2 s do WAV do jogo (o som abriu
  às 09:16:43, o passo às 09:17:36);
- **o vento do ermo é da categoria ambiente**: ao meio-dia, com tudo, -27,9 dBFS (o RMS; o centroide em 209 Hz); com o `volume ambiente 0`,
  -99,4 dBFS (o silêncio). ⚠ **O volume 0 PARA o som**: com o ambiente de volta a 1, o laço do vento não voltou em 10 s (o trecho seguinte
  mudo);
- ⚠ **o vento cobre o estalo e o passo**: com o ambiente ligado, o piso ficou em -31,6 dBFS, e a faixa dos estalos em 9 a 15 dB (sem o
  T20); o passo da madeira não passou do limiar dos eventos. O centroide com o vento por baixo saiu na ordem esperada, mas sujo (o metal
  989 Hz, a pedra 703 Hz, a madeira 608 Hz). A medida do eco e do material pede o vento desligado antes (as receitas; o `e1p2-ensaio`
  refeito assim, para a próxima rodada);
- **o `gravar`**: as 3 gravações sem quadro perdido nem falha, em 960 × 600, com o som do trecho; a folha da volta da câmera mostra o ermo
  girando e os husks andando, sem a interface. Mas saíram **357, 389 e 365 quadros de 400**: a vaga pela hora caía duas vezes na mesma
  janela de 50 ms (o tique oscila com o quadro). Consertado depois do ensaio, pelo tique (um quadro a cada 20/QPS tiques, o `RoteiroTest`);
  a prova no jogo é a próxima rodada da lista E1-p2;
- **o peso da captura no FPS** (o mesmo lugar e a mesma vista, 20 s cada):

  | | sem nada | com o `gravar` | com o `gdigrab` |
  |---|---|---|---|
  | livre: FPS médio | 448,2 | 421,5 (-6%) | 437,4 (-2%) |
  | livre: p95, 1% mais lento e pior (ms) | 4,0; 7,1; 14,7 | 5,1; 14,1; 98,5 | 4,2; 6,4; 16,7 |
  | jogador (o VSync, 60 Hz): FPS médio | 59,9 | 59,9 | — |
  | jogador: p95, 1% mais lento e pior (ms) | 19,2; 21,4; 22,2 | 26,8; 31,1; 37,0 | — |

  A leitura do quadro na linha do desenho: a mediana de 6,1 ms no livre e de 14,8 a 15,2 ms com o VSync; o PNG no fundo, de 38 a 60 ms (os
  2 trabalhadores dão conta: nenhum perdido). **O jogador segura os 60 FPS com o `gravar`, mas o quadro da captura passa dos 16,7 ms** (o p95
  de 19 para 27 ms): nunca medir o FPS durante uma gravação. A leitura assíncrona (o PBO) baixaria o peso: não feita (nenhuma frente pediu);
- **o `gdigrab` sai PRETO**: o ffmpeg gravou 25 s da janela do jogo (`title=Minecraft* 1.20.1 - Singleplayer`), 499 quadros, todos com o
  brilho médio 16,08 (o preto do vídeo): a janela OpenGL da tela cheia não chega ao GDI. Pesa pouco, mas não serve: o caminho é a leitura
  de dentro do jogo;
- **a estação e os olhos**: a lista E1-p2 colhida da rodada (`--sem-rodada`): os 17 tiros, nenhum FALTOU, 2 pranchas. Os olhos (um agente
  novo de contexto limpo, só com o `olhos-E1-p2.md`: o Sonnet, ~116 mil tokens, 25 s) devolveram o veredito no formato pedido e acharam os
  3 pontos de verdade: a vida que não aparece no vídeo do jogador (o criativo: o critério da lista estava errado, e foi consertado), o
  trecho mudo depois de devolver o ambiente (o volume 0 que para o laço) e os quadros abaixo de 400 (o conserto do tique);
- o disco: os 1.111 PNG (387 MB) apagados pelo `lab/captura.py`; ficam os 3 vídeos (4,9 MB), as 3 folhas (0,5 MB), os 11 trechos (27,6 MB
  de WAV) e os espectrogramas (0,7 MB).

### A frente B3 dos ajustes da Alpha (22/11/2026): o roteiro ajuste-b3-defensa
A defensa contínua ([[08-cidades-e-estradas]], "A defensa contínua"). O roteiro `ajuste-b3-defensa.txt` (o mundo novo
`teste_b3_defensa`, a semente do dono -977011983113982915, ao meio-dia, no espectador, a distância 12) fotografa as fileiras do save dele
(o escopo dos ajustes, a seção B3), cada uma de perto e de longe, pelo `dd ir` e o `tp` absoluto: a reta (x -4822 a -4821, z 424 a 439),
a curva torta do print (x -5041 a -5022, z 793 a 798), a subida com o degrau a cada 3 (x -5530 a -5508, z 883 a 886), a ponte com a defensa
dos dois lados (x -6307 a -6284, z 973 a 985) e a amassada (x -5721 a -5709, z 903). Depois, na ponte, o `medir_fps 20` no Baixo e no Ultra
(o `ddc graficos degrau`), com a foto de cada degrau. O ANTES roda no main num worktree à parte (o `wt-ajuste-b3-antes`, a pasta
`wt-ajuste-b3-antes-build`), o DEPOIS no ramo, os dois com o Iris (`-Pdevilsden.render=iris`) e dentro do `maquina_sozinha.sh` (o FPS).
⚠ A 1ª versão buscava a amassada pelo `dd rua3r ir defensa_amassada` (a 590 blocos da ponte): a foto saiu cinza, os chunks não tinham
chegado em 20 s; a fileira vai agora pelas coordenadas. ⚠ A 1ª rodada ANTES abriu sem degrau (a pasta de build nova, sem o shader) e a
2ª no Baixo (o degrau guardado no fim da 1ª): o roteiro fixa o `ddc graficos degrau baixo` antes das fotos. A subida de longe de lado
(-5519.5 66 897.5) ficava dentro do morro ao sul da pista: o `ajuste-b3-subida.txt` (o mundo novo `teste_b3_subida`, só essa foto, sem o
FPS: não pede a máquina sozinha) a refez do alto, sobre o meio da pista (-5502.5 72 880.5, olhando para o oeste).

### A frente B4 da rota nova (28/11/2026): o /dd aguas e os roteiros rota-b4
As águas secas ([[06-o-chao-do-mundo]], "As águas secas"). Os comandos (`ComandosAguas` e `MapaAguas`, no pacote `mapa`), só leitura das
contas do `AguasDoMundo` da Terra (nenhum chunk gerado, menos os da câmera do `ir`):
- `/dd aguas mapa RAIO PASSO NOME`: o mapa do mar nos 3 limites das fotos da P21 (o `Mar.LIMITES_DAS_FOTOS`: −0,11, −0,19 e −0,30), sem
  gerar terreno, em volta de quem chamou. Salva em `saida/NOME/`: o `aguas_limites.png` (os três juntos: o mar mais escuro é o de todos os
  limites, o mais claro só o de −0,11), um `aguas_<limite>.png` por limite (o mar, as lagoas e o corredor dos rios daquele limite, os
  povoados com um X preto no que tem o centro no mar, as rodovias, a cruz magenta na origem das rodadas e a legenda com as contas), o
  `aguas.json` (por limite: a área do mar, os povoados com o centro e com o disco no mar, as lagoas, os rios e a origem) e o `PRONTO`;
- `/dd aguas perfis NOME`: os cortes do chão de HOJE (o chão cru, o mesmo do `Rodovias`) em 8 rumos a partir de quem chamou: na 1ª costa
  do `Mar.LIMITE` (de −512 a +512, a cada 8, da terra para o mar) e no 1º canal de rio (de −256 a +256, a cada 4). Salva o `perfis.csv`,
  o `perfis.json` (o degrau da costa; a fundura e a largura do vale) e o `PRONTO`;
- `/dd aguas ir LIMITE YAW RECUO ALTURA PITCH`: anda no rumo do yaw até a costa do mar no limite (até 12 km, a cada 8) e põe a câmera a
  RECUO blocos dela, do lado da terra, ALTURA acima do chão, olhando o mar (se começou no mar, de costas para o rumo). ⚠ A terra pode ser
  mais estreita que o RECUO: na rodada da B4, a câmera do −0,11 para o norte caiu noutra mancha de mar ((−2, −1200), a continentalidade
  −0,139). E de cima a costa não aparece no chão de hoje (o Leito Seco passa dela): só a 10.1 a cava.

Os roteiros: o `rota-b4-antes.txt` (no código do main) faz a medida sem mexer nos mods (o `/dd biomas 16384 64 b4_clima`, o
`/dd biomas 2048 4 b4_vales` e o `/dd povoados 16384 64 b4_povoados`) e o `/dd mapa 384` em 3 áreas com lagos, a partir de (0, 200, 0): o
Ermo de Pedra mais perto, a Floresta Morta mais perto e o vulcão mais perto (as duas primeiras saíram 93,8% a mesma: o que a amostra
cobre está no doc 06). O `rota-b4.txt` (no ramo) repete as 3 áreas (o mundo igual
com a lista da reserva vazia), roda o `/dd aguas mapa 16384 32 b4_aguas` e o `/dd aguas perfis b4_perfis` e tira as fotos de cima da
costa nos 3 limites, para o sul e para o norte (a distância 16, as nuvens desligadas no `run/options.txt`). O `rota-b4-controle.txt`
repete as 3 áreas do DEPOIS com o mesmo código (o tamanho da variação da lava que escorre entre duas rodadas iguais) e refaz o mapa das
águas (`b4_aguas2`, com a chave das cores e a máscara dos rios calibrada). O mundo é o `teste_rn_b4`, a semente 20261003. A comparação
do ANTES, do DEPOIS e do CONTROLE (o `contagem.json` e as imagens de cada área) e o resultado estão no doc 06.

### A J2 dos ajustes da Alpha (26/11/2026): o mundo escalado nos testes, o medidor no mundo do jogo e o roteiro ajuste-j2-povoados
Os povoados 30% maiores na área ([[08-cidades-e-estradas]], "Os povoados 30% maiores, na área"). O jogo usa o `Povoados.doJogo`; o
`new Povoados(sal, proibido)` de 2 argumentos é o mapa de antes, o de todos os testes de antes e das digitais.

- **As provas do mundo escalado** (as Ruínas): o `PovoadosEscaladosTest` (64 × 64 km no sal do `PovoadosTest`: os mesmos centros, as
  folgas, toda vila com estrada, as frações pelo raio sorteado, o `pelaArea`, o texto do povoado, o mundo da semente do dono perto do
  spawn e a DIGITAL nova do mundo escalado, a linha `[medida]`), o `PlantasEscaladasTest` (o mundo 11 do `HashDeAntes` nos dois mapas:
  os prédios por km², as explosões, os estabelecimentos, os bloqueios, o metrô, a borda e o tempo da planta) e o
  `SitiosNoMundoEscaladoTest` (o mundo 11 inteiro: o aeroporto, a indústria, a base, o presídio, o aterro, a mina, a pista de terra, o
  pátio da ferrovia e as quedas do ermo, sorteados e achados nos dois mapas).
- **O medidor** (`VariedadeTest`): as medidas dele passam pelo `mundoDoJogo(sal)`, o MAPA DO JOGO, no build e na cheia
  (`-Dvariedade=cheia`); o mapa de antes, à mão, com `-Dvariedade=antes` ou `cheia-antes`. A decisão do integrador de 28/11/2026 (depois da
  parada de 27/11, quando 16 checagens da cheia furavam no mapa do jogo): as catracas por caminhada subiram ao medido no mapa do jogo (antes → depois): o arranjo do posto 0,60 → 0,633; as silhuetas
  repetidas ÷ vista da oficina 0,64 → 0,644, do galpão 0,54 → 0,590, da loja 0,39 → 0,402, da conveniência 0,27 → 0,283, da farmácia
  0,24 → 0,256 e da torre 0,83 → 0,840; o veículo gêmeo 0,13 → 0,133; a bicicleta em cima 0,34 → 0,367; o caminhão de lixo 0,567 →
  0,617; o bota-fora 0,40 → 0,417. O porquê: a caminhada de 10 km passa mais tempo dentro da cidade (o que se conta por caminhada sobe) e
  vê mais prédios (a repetição ÷ vista sobe); no galpão, também as vilas com galpão crescem ×1,8 (13,2 → 23,7%) e a metrópole ganha o 3º galpão de quarteirão (17 de 150 metrópoles) e o 2º fica mais comum (59 → 71 de 150); a escola e o mercado também estão nas 7 entradas novas, junto da subida das duas catracas deles. Depois da revisão (28/11/2026), subiram de novo ao medido a oficina 0,648, o galpão 0,614, a escola 0,195 e o mercado 0,132
  (as do dono, 25/10/2026), a bicicleta 0,383 e o bota-fora 0,467. Seguem catracas: quem melhorar aperta. Os dois duros ficam, com as regras da J2 na
  geração (os bloqueios militares: a `BasesDoMundo`; a fachada: o `FachadasDaJ2`), e o corrimão do corredor do hospital desceu de 65% para
  55% (o teto de 60% do item que não define o cômodo; a `RegraDaJ2` da decoração guarda as digitais de antes). As duas que sobravam (a
  decisão do integrador de 28/11/2026): no mapa do jogo, a fachada igual fora de casa e sobrado vai a ≤ 1 por caminhada (dois esqueletos
  de vilas a ~4,5 km, nunca à vista ao mesmo tempo; a pergunta vai ao dono, o padrão é aceitar) e a correção dos bloqueios com
  acampamento vai de 0,77 a 1 (0,778 medido: o chão torto mais longe da cidade; 80% das entradas e 71% das bases, contra 88% e 83%); no
  mapa de antes, ficam ≤ 0 e de 0,8 a 1 (o `Relatorio.duros` e o `Relatorio.correcoes` com o `mapaDoJogo`). O `mundo(sal)` de antes fica para as buscas (os `*NasBuscasTest`, o
  `ConsertoDaOnda1Test`, o `EpiDasGaragensDoMedidorTest`). ⚠ Duas vagas leves no mesmo worktree ao mesmo tempo apagam os resultados uma da
  outra (27/11/2026: o `java.io.EOFException` numa e o `NoSuchFileException` do `in-progress-results-generic.bin` na outra, e nenhum XML).
  ⚠ As cidades dos dois mapas do mesmo sal têm as mesmas sementes, e o Carros
  e a decoração guardam contas em mapas estáticos pela semente: os dois mapas do mesmo sal nunca na mesma classe de teste (o Carros
  esquece os dele depois de cada classe, o `EsquecerDepoisDaClasse`; a decoração, não).
- **O roteiro `ajuste-j2-povoados.txt`** (o mundo novo `teste_j2_povoados`, a semente do dono -977011983113982915): o `dd povoados` em
  volta do spawn, a vila e a metrópole mais perto de cima e da rua (a câmera da vila no anel novo, r ≈ 156, e a da metrópole na borda de antes, r 425, de frente para o centro; o `dd ir` põe a câmera em X, Z, sem recuo), e a 1ª visita à
  metrópole pelo `dd metropole ir rotatoria 0 cima 0 6` (o tempo: a linha "Can't keep up" do servidor). O ANTES roda no main
  (`75f4226c`) no próprio worktree da J2 (o checkout do main, o roteiro fora do Git), o DEPOIS no ramo.

### A frente AR0b da rota nova (28/11/2026): os roteiros rota-ar0b, a área grande em ladrilhos
A medida da oferta da Floresta Morta para as fazendas (o pedido em `docs/design/estudos/rota-nova/pedidos/AR0b.md`; o resultado no
[[06-o-chao-do-mundo]], "A oferta da Floresta Morta para as fazendas"). Só o `/dd biomas`, no código do main, sem mudar os mods:
- **Um roteiro por semente**, porque o executor cria um mundo só por roteiro: o `rota-ar0b.txt` (a semente das rodadas, 20261003, o mundo
  `teste_rn_ar0b_20261003`) e o `rota-ar0b-dono.txt` (a do dono, −977011983113982915, o `teste_rn_ar0b_-977011983113982915`). Uma
  chamada só leva os dois: `rodada_em.sh <worktree> <pasta de build> rota-ar0b rota-ar0b-dono`.
- **O tempo num raio pequeno primeiro:** o `/dd biomas 1024 8` em volta da origem (65.536 pontos). Ele decide o passo: a área inteira a
  cada 8 nas 2 sementes tinha de ficar abaixo de ~1 h de máquina (deu ~6 min de conta por semente).
- **A área grande em ladrilhos:** 32,8 × 32,8 km a cada 8 blocos em 16 ladrilhos de 8,2 km, cada um um
  `execute positioned X 64 Z run dd biomas 4096 8 NOME` com o centro em (−12.288 + 8.192 x, −12.288 + 8.192 z). O `execute positioned`
  troca só o centro da amostra: o jogador fica parado onde nasceu (com a `distancia 2`), e nenhum chunk se gera além dos do nascer. Os
  nomes: `ar0b_<semente>_z<j>x<i>` (o z de cima para baixo) e o `ar0b_<semente>_medida`.
- **O lab junta os ladrilhos** (`python lab/analisa_biomas.py --oferta <pasta de build>/run/saida ar0b_20261003
  ar0b_-977011983113982915 --prancha X.jpg --json X.json`): o PNG vale (a resposta da fonte do jogo); o marcador branco de cada ladrilho
  sai do clima do CSV pela regra do lab, que no resto difere do PNG só nos pontos exatamente no limite de uma caixa de bioma (o empate:
  ~0,01%). Ele mede onde cada porte cabe por dois critérios: o disco (o raio inscrito) e a cobertura da pegada quadrada (80, 90 e
  100% de Floresta). As provas: o `lab/test_analisa_biomas.py`.

### A memória dos testes e os guardados por bytes (a B1 da rota nova, 28/11/2026; a revisão, 29/11/2026)
O pedido em `docs/design/estudos/rota-nova/pedidos/B1.md`; a lista e as medidas em `docs/design/estudos/rota-nova/lista-b1.md`; os
instrumentos em `lab/memoria_do_executor/` ([[01-ambiente]]).
- **Como se mede quem segura a memória de um executor** (sem mexer no `build.gradle`): o init script `lab/memoria_do_executor/medida.gradle`,
  passado à vaga com o módulo e a pasta da medida (`-Pmedida.modulo=carros`, `-Pmedida.pasta=...`), põe no executor dos testes:
  - o log do GC de cada executor (`gc-<pid>.log`; o caminho vai relativo à pasta do módulo, porque o `:` do `C:` quebra a opção do
    `-Xlog`);
  - o JFR só com o `jdk.OldObjectSample` (o `objetos_velhos.jfc`), com o caminho até a raiz, gravado na saída de cada executor (o nome é uma
    PASTA: o JDK 17 não troca o `%p` no nome do JFR). Sem ele: `-Pmedida.jfr=nao`.

  O histograma das classes a cada N s vem do `amostra.py` (o `jcmd <pid> GC.class_histogram`, depois de um GC completo: ele força um GC
  completo a cada amostra e muda o perfil do GC; para a folga, só o log do GC). As raízes: o `raizes.py` agrupa as amostras do JFR pelo
  campo estático que as segura (a linha "CAMPO : java.lang.Class Class Name: CLASSE" do caminho do `jfr print`) e diz quem alocou. ⚠ O JFR
  conta AMOSTRAS, não bytes: o que se aloca uma vez (os desenhos dos aviões) quase não aparece. No meio de um executor, o
  `jcmd <pid> JFR.dump` com o caminho até a raiz leva ~4 s com 3,3 GB vivos. O Carros sozinho vai pela vaga1, com o `DD_TAREFAS` do `vaga_de_build.sh`.
- **O antes (a M1, 28/11/2026, das 18:06 às 19:20, no main 67d7ce83):** o `:carros:test` sozinho, com o executor de 6.144 MB e o
  `forkEvery` de 20: 68 classes, 384 casos, nenhuma falha, 72 min 16 s (o 35b, sem os instrumentos, 69 min 41 s). Foram 6 executores; o
  vivo depois de um GC completo chegava a 3.405, 3.324, 1.040, 773, 1.359 e 851 MB, com 19, 29, 11, 7, 6 e 11 `Rodovias` vivos no fim
  de cada um. No pico do 1º (aos 21 min): 5,3 milhões de `double[]`, 5,7 milhões de `Sinalizacao$Bloco`, 4,5 milhões de
  `Sinalizacao$Pintura` e 1,8 milhão de `Predio`.
- **Quem segurava** (o JFR no fim de cada executor):
  - o `IndustriasDoMundo.POR_MUNDO`: 64, 88, 72, 66, 56 e 70% das amostras dos 6 executores. Era um `WeakHashMap` estático pelo `Rodovias`
    cujo valor segurava a chave (as lambdas dos postos e da junção, `t -> r.plantaDaRodovia(t).predios()`): o mapa fraco nunca soltava, e
    todo mundo de teste que pediu os distritos ficava vivo até o fim da JVM;
  - o campo estático `mundos` do `ArticuladosNoMapaDoJogoTest` (31% no 1º executor): os mundos 11 e 22 do mapa do jogo;
  - fixos: os desenhos dos aviões. O JFR os mostrava com ~3% das amostras, mas eram 409 MB: o `DesenhoDoModelo` guardava o `.bbmodel` de
    cada avião inteiro (as árvores do gson), também no jogo, até fechar (a revisão, abaixo).
- **O conserto:** o `IndustriasDoMundo` fica no próprio `Rodovias`, pelo `sitioDaVariacao` (o javadoc dele já dizia que um mapa fraco por
  `Rodovias` o prenderia na memória); o `ArticuladosNoMapaDoJogoTest` solta os mundos no `@AfterAll`; o `PorMundo` do dev, o mesmo defeito
  na medida da variedade, saiu (os `de(r)` já guardam no `Rodovias`). O `RodoviasDoMundoSoltoTest` das Ruínas reprova um mapa estático que
  segure um `Rodovias` (a `WeakReference` e o GC num laço; o controle com o mapa fraco que lê a chave). O executor das Ruínas também
  ganhou: nas 20 primeiras classes da suíte, o vivo no fim caiu de 1.090 para 698 MB (a medida da revisão).
- **O depois (a M2, o build inteiro de 28/11/2026, com os instrumentos):** o executor do Carros com 3.072 MB, um só para as 68 classes. O
  vivo amostrado (17 histogramas, a cada 300 s) ficou entre 77 e 1.396 MB e não cresce de classe em classe (830 MB no fim); o pico caiu no
  `ArticuladosTest`, que segura os mundos 11 e 22 juntos (o GC completo aos 852 s, 16 s antes do fim dele). 1.764 casos, nenhuma falha, e
  as 87 digitais iguais às da 0.2.3.
- **O perfil do GC sem os instrumentos (a M3):** o G1 usa os 3.072 MB inteiros (o eden chega a ~1,8 GB) e marca ~20 vezes por minuto nas
  classes pesadas (o `ArticuladosTest` e os da 4C); 144 dos 197 ciclos começaram por alocação humongous (206 começos, 62 desfeitos): com o
  heap menor, a região do G1 caiu de 4 para 2 MB, e os `double[]` de 1 a 2 MB do `Roteador.rota` viraram humongous. O heap ocupado antes de
  um GC não mede a folga (o maior, 2.784 MB no `Frente4CTest`, caiu para 963 MB): a folga se lê no piso depois das mistas ou num GC
  completo. No `ArticuladosTest`, o piso depois das mistas fica entre 1.230 e 1.573 MB (até 51%). O custo: 65 s de pausas (55 s na M1 sem
  os GC completos do histograma: +17%), 139 s de marcação em segundo plano, nenhum GC completo por falta de espaço.
- **A folga e a regra:** o pico do vivo da classe mais pesada fica entre 45% (amostrado, M2) e 51% (o limite pelo log do GC, M3) do
  executor. Sem vazamento entre as classes, o `forkEvery` não baixa o pico, que é de uma classe só: a alavanca é o `maxHeapSize` (ou um
  mundo de teste menor). Antes de a megalópole entrar no mapa do jogo (o `Povoados.doJogo`, que o `ArticuladosNoMapaDoJogoTest` usa), remedir
  com o `medida.gradle` (o log do GC, sem o histograma) o piso do `ArticuladosTest` e do `ArticuladosNoMapaDoJogoTest`; acima de ~2/3 do
  executor, subir o `maxHeapSize`.
- **O tempo:** o 35b refez só o Carros (as outras tarefas de teste estavam em dia); a M2 rodou as 4 suítes juntas (o build em 86 min 43 s,
  o `:carros:test` em 85 min 51 s, o `:ruinas:test` em 84 min 58 s). O tempo limpo, como o do 35b (o build com só o `:carros:test`
  refeito, sem os instrumentos), a M3, das 21:06 às 22:17: o build em 70 min 08 s e o `:carros:test` em 69 min 54 s (o 35b: 69 min 57 s e
  69 min 41 s), as classes do Carros somando 69,8 min (69,5); 1.764 casos, nenhuma falha, as 87 digitais iguais. Com metade da memória e
  um executor só, o tempo é o mesmo (+0,3%). O `QuedasNaMetropoleTest` subiu de 341 para 377 s sem linha de orçamento que o explique (o GC
  explica ~3 s). O build inteiro da revisão (a M4, 29/11/2026, das 00:20 às 01:49, as 4 suítes juntas e sem os instrumentos): 88 min 31 s,
  o `:carros:test` em 88 min 17 s e o `:ruinas:test` em 87 min 10 s (a M2, com os instrumentos: 86 min 43 s); 1.781 casos (17 novos),
  nenhuma falha, e as 87 digitais iguais às da 0.2.3.
- **Os guardados por bytes:** o `GuardadoPorBytes` das Ruínas é o `CacheBuilder` do Guava do jogo com o `maximumWeight` e o peso de cada
  valor, num segmento só (o LRU do guardado inteiro; um valor cabe até o orçamento inteiro), seguro entre threads. O peso é uma conta
  barata, pesada uma vez, ao guardar (o que o valor monta depois não entra). A saída pelo orçamento sai no log na 1ª, 2ª, 4ª, 8ª...
  vez (as potências de 2, com a conta), e o `esquecer` recomeça a conta: cada mundo novo mostra a sua 1ª. O `GuardadoPorBytesTest` prova,
  ACIMA do orçamento, que o LRU solta pelo peso, que o pedido por último fica e que o que sai volta igual em valor (os volumes reais do
  mundo 11, célula a célula); um peso quebrado (o Guava pesando 1) reprova pela mesma conferência.
- **O contrato das threads** (o javadoc do `GuardadoPorBytes`):
  - no `guardar`, a conta roda uma vez por chave de cada vez: ela segura só o monitor da própria entrada, fora da trava do segmento, e a
    segunda thread que pede a mesma chave espera a primeira, sem prazo;
  - a conta NUNCA pede o mesmo guardado, nem outra chave dele: com o guardado cheio, o Guava copia a entrada em conta ao crescer ou ao
    soltar, e a thread passa a esperar a própria conta para sempre (a revisão mediu ~46% de travas); e duas contas que se pedem em duas
    threads travam as duas. Um guarda por thread reprova na hora, com `IllegalStateException`, a conta que pede o mesmo guardado, direto ou
    por um ciclo entre guardados na mesma thread;
  - a conta pode pedir outro guardado, se o grafo não tiver ciclo. Hoje: os carros de cada trecho pedem a cidade de cada rua, as
    sinalizações e os bloqueios; a cidade de cada rua pede as plantas; as sinalizações pedem as plantas; as plantas e os volumes só fazem
    contas puras;
  - no `guardarSeNaoTem` (os bloqueios, o mobiliado, os baús, a indústria), a conta é feita fora e pode rodar em duas threads ao mesmo
    tempo: só CPU, porque a conta é pura, e todas recebem o valor que ficou guardado;
  - a exceção da conta sai sem o embrulho do Guava, e a conta que devolve null reprova. Tudo isso no `GuardadoPorBytesTest`.
- **Os pesos e os orçamentos.** Os pesos medidos no MAPA DO JOGO (o `Povoados.doJogo`, o sal 11; a revisão): o heap depois de um GC
  completo com o guardado cheio e vazio, no `PesoDosGuardadosTest` (os 8 do `Rodovias`; os pequenos em 20 ou 40 cópias feitas pelas mesmas
  contas), no `PesoDoMobiliadoTest` (o mobiliado e os baús) e no `PesoDaFrotaTest` (os 2 da Frota). Cada um com mais de 0,5 ou 1 MB
  medido e a razão estimado ÷ medido entre 0,5 e 2. As capacidades são o orçamento ÷ o peso médio que o LRU pesa.

  | o guardado | antes | o orçamento (PROPOSTA) | o peso estimado por valor | a razão | cabem ~ | onde |
  |---|---|---|---|---|---|---|
  | os volumes | 4.000, esvaziava inteiro | 128 MB | 13,7 KB por prédio | 0,98 | 9.600 prédios | `Rodovias` |
  | as sinalizações das cidades | 2.000 cidades, inteiro | 128 MB | 143 KB (a metrópole ~1,4 MB) | 1,03 | 917 (~90 metrópoles) | `Rodovias` |
  | as sinalizações das rodovias | 2.000, inteiro | 8 MB | 2,5 KB | 0,68 | 3.200 | `Rodovias` |
  | os bloqueios das cidades | 2.000, inteiro | 4 MB | 1,0 KB (com as barricadas) | 0,89 | 4.000 | `Rodovias` |
  | as plantas das metrópoles | sem teto | 192 MB | 500 KB | 1,16 | 393 | `Rodovias` |
  | as plantas das vilas | sem teto | 64 MB | 45 KB | 1,16 | 1.470 | `Rodovias` |
  | as plantas das ruínas | sem teto | 8 MB | 0,5 KB | 1,03 | 16.100 | `Rodovias` |
  | as plantas das rodovias (os postos) | sem teto | 8 MB | 0,2 KB | 1,66 | 38.000 | `Rodovias` |
  | o mobiliado dos prédios (estático) | 1.500, inteiro | 16 MB | 4,5 KB por prédio | 0,99 | 3.600 | `Mobiliar` |
  | os baús e os móveis da indústria (estáticos) | 1.500 cada, inteiros | 2 MB cada | 0,15 KB (a entrada e a lista) | 0,72 (os baús) | 14.000 | `Mobiliar` |
  | os carros de cada trecho (estático) | 8.192 trechos, inteiro | 16 MB | 0,19 KB por trecho | 0,80 | 88.000 | `Frota` |
  | a cidade de cada rua (estático) | 8.192 ruas, inteiro | 1 MB | 96 bytes | 0,84 | 10.900 | `Frota` |

  A soma é 577 MB, e o `OrcamentoDosGuardadosTest` (a decoração) a confere contra o teto, lida das 13 instâncias: um orçamento maior ou um
  guardado novo entra sozinho. Os desenhos dos aviões, fixos, somam 38,5 MB (o `PesoDosDesenhosTest`, o teto de 64 MB; eram 409 MB).
  **O teto (PROPOSTA):** os guardados por bytes somam até 10% do heap do jogo; com 6 GB (a RAM que a P1 vai medir), 614 MB. Os do
  `Rodovias` (540 MB) são POR MUNDO ABERTO; desde a revisão, o mundo de antes sai no `SERVER_STOPPED` (abaixo), então a conta vale para a
  sessão inteira: um mundo aberto de cada vez, mais os estáticos (o `Mobiliar` e a `Frota`, 37 MB) e os aviões. Se a P1 der menos, os
  orçamentos descem juntos, MENOS os das plantas das metrópoles e das vilas (o item seguinte).
- **⚠ As plantas e a identidade das ruas.** A planta que sai do LRU e volta refeita tem ruas NOVAS (o `Trecho` é um registro com
  `double[]`, comparados pela referência), e a rua velha que outro guardado ainda segura deixava de se achar: o `Frota.cidade` e o
  `NaCalcada.bairro` procuravam a rua na lista das ruas da planta pelo equals do registro. Quem passa uma rua de planta a eles: o `Bloqueio.t` (o `NoBloqueio`, os
  `Camburoes`, as `MotosDaPolicia`, o `CarroNaFita`), o `Barricada.t` e o `Interdicao.t` (o `Acrescimos3C`) e o `FitaDePregos.t` (o
  `CarroNaFita`); só os bloqueios vivem mais que as plantas. O `ChaoDaMetropole` compara só as ruas da própria planta: não quebra. Desde a
  revisão, as duas contas acham a rua pela semente (o `Frota.temARua`), e o `RuaVelhaDoBloqueioTest` do Carros prova no mapa do jogo, numa
  metrópole e numa vila: com a planta, a sinalização e os volumes fora do guardado, os bloqueios guardados e o Carros esquecido, os chunks
  dos bloqueios saem iguais aos do mundo sem a saída (com a conta pela identidade, as viaturas saíam com a pintura de outra cidade e a moto
  da polícia sumia). **Os orçamentos das plantas das metrópoles e das vilas só descem depois de toda conta que compara ruas de planta ir
  pela semente, e nunca junto com os outros.** O cenário que chega lá: um servidor dedicado com um pré-gerado grande (~1.500 vilas novas
  numa sessão).
- **O mundo de antes no jogo** (a revisão): o `Rodovias.POR_MUNDO` era um `WeakHashMap` pelo `ServerLevel` cujo valor lê o próprio mundo
  (o chão do greide), e cada "salvar e sair para o título" deixava o mundo de antes vivo, com o servidor integrado inteiro. Desde a
  revisão, o `SERVER_STOPPED` esquece os `Rodovias` e os `Povoados` dos mundos (o `Rodovias.esquecerOsMundos` e o
  `SalDosPovoados.esquecerOsMundos`). A prova no jogo é o roteiro `b1-mundos` (o mundo A, o título, o mundo B e o passo `histograma`):
  com o B aberto, antes 2 `Rodovias`, 2 `Povoados`, 2 `IndustriasDoMundo`, 6 `ServerLevel` e 2 `IntegratedServer` vivos; depois 1, 1, 1,
  3 e 1. Sem o jogo, o `RodoviasDoMundoSoltoTest` (o mundo e o `Rodovias` saem depois do `esquecerOsMundos`).
- **O que ficou para depois** (o dono e o gatilho):
  - os outros guardados com teto por contagem (~23 nas Ruínas, ~61 no Carros e ~2 na decoração, pelo padrão "size() > N ... clear()",
    29/11/2026): a frente que tocar cada arquivo; antes da megalópole, que mede o heap na 8.5g;
  - os mundos de teste em campos estáticos das Ruínas e da decoração (688 MB vivos no fim das 20 classes medidas pela revisão: o
    `MineradorasTest` 279 MB, o `EstacoesTest` 99, o `FerroviasTest` 81, o `MundoDaBase` 54, o `AterrosSanitariosTest` 48, o
    `MundoDoPresidio` 44, o `AeroportosTest` 38, o `Rua2RTest` 24, o `HidrantesTest`, o `PlantaDoAeroportoTest` e o `PontosDeColetaTest`
    ~7 cada; na decoração, o `LixoNasRuasTest`): o integrador, numa frente das Ruínas antes da megalópole (que faz esses mundos crescerem);
    os divididos entre classes pedem uma extensão como o `EsquecerDepoisDaClasse`, nas Ruínas e na decoração (o `Mobiliar`);
  - os mapas `DA_VITRINE` do `Garagens4C2`, dos `Helipontos4C2` e dos `PatinetesEncostados`: só a vitrine os enche, pequenos;
  - o heap do jogo (a P1, a 8.5g e a 8.23), com uma troca de 3 mundos na mesma sessão;
  - a tabela de memória do `vaga_leve.sh` (o Carros com 3 GB): o integrador.
### O Topo do Nether, etapa 2 (02/12/2026): o /dd nether, os GameTestsE2 e os roteiros topo-nether-e2

O `ComandosNether` (registrado no `DevilsDenDev`), debaixo de `/dd nether` ([[21-as-criaturas]], seção 10):

| comando | o que faz | a saída |
|---|---|---|
| `contagem RAIO NOME` | todos os mobs a até RAIO blocos (no plano) de quem chama: por tipo, por bioma, por povoado (o tipo, o centro e o raio) e "fora", por altura (`rua`, `coberto`, `telhado`: a céu aberto e 4 ou mais acima do mais baixo em volta), por distância do ponto de nascer (0-100, 100-128, 128-200, 200+); os marcados do diretor, os persistentes, os bebês, os `zombified_piglin` e os `zoglin`; os "outros mobs" (fora os 4); os itens no chão; os inimigos (`Enemy`) a menos de 100 do ponto e a bolha (a `ProtecaoDoInicio`); os alvos de quem chama, a vida dele e as espadas de madeira no inventário; desde a revisão de 02/12/2026, os piglins com o `ATTACK_TARGET` em quem chama (`piglins_com_alvo_em_quem_chama`, a foto do instante), o equipamento e o inventário dos piglins, o inventário de quem chama (as armaduras incluídas) e o `itens_no_chao_quantidade` (os ITENS; o `itens_no_chao` conta as ENTIDADES, e o jogo junta os itens iguais perto) | `saida/NOME/nether.json` e a linha `[dd] nether contagem` no log |
| `encher TIPO N [PERTO LONGE]` | N do tipo (`piglin`, `hoglin`, `wither`, `ghast`) a 6 a 10 blocos (ou de PERTO a LONGE), no topo da coluna (na metrópole, muitas vezes um telhado), pelo `DiretorDoNether.criar` (adulto, armado, a marca), fora das regras do lugar; desde a revisão, até 4 N tentativas para chegar a N | a linha no log (`N de N`) |
| `limpar` | o `discard` dos marcados carregados | a linha no log |
| `drops N NOME` | a tabela `entities/piglin` rolada N vezes no lugar de quem chama e N vezes no Nether real (o contexto de morte, sem matar) | `saida/NOME/drops.json` (os itens, as rolagens com carne, as vazias, a carne por tipo em %, a obsidiana) |
| `mortes N NOME` | N piglins de verdade postos e mortos (o `kill`) a 3 blocos: o que caiu no chão (a tabela, o equipamento, o inventário) | `saida/NOME/mortes.json` |
| `fogo RAIO NOME` | o fogo (a tag `fire`) e os blocos que não são ar num cubo de RAIO: rodado antes e depois das bolas de fogo do ghast | `saida/NOME/fogo.json` |
| `pausar on` / `off` | pausa o diretor (a contagem segue) | a linha no log |
| `ir_longe BIOMA DIST` | voa ao ponto mais perto (em espiral, de 64 em 64, até 12.000) no miolo do bioma (ele e as 4 amostras a 96 blocos no bioma) (`vulcao_borda`: fora do vulcão, com ele a 16) a DIST ou mais da borda de toda cidade e ruína | a linha no log |

- **O `medir_tique` da especificação (7.3) não virou passo novo:** o `dd criatura tique SEGUNDOS NOME` (o `MedidorDoTique`, da V5) já grava
  o `tique.csv` e o `tique_resumo.csv` (a média, a mediana, o p95, o p99 e o pior). O roteiro o chama e espera 1.300 tiques, como o
  `alpha-aa-tique`.
- **Os `GameTestsE2`** (`fabric-gametest`), cada teste num lote só dele, com a chave `RegrasDoNether.forcarNosTestes` ligada no
  `@BeforeBatch` e desligada no `@AfterBatch` (o controle, `e2_controle`, a desliga): o piglin mira o jogador de peitoral de ouro
  (`e2_ouro`), não pega o lingote (`e2_lingote`), o `mobInteract` com o lingote dá PASS (`e2_troca`), pega o porkchop (`e2_comida`), sem a
  chave não ataca quem usa ouro (`e2_controle`) e a espada do kit (`e2_kit`). O piglin dos testes com o `setImmuneToZombification(true)`.
  Desde a revisão de 02/12/2026, mais 3: o `OuvidoDaCriatura.doNether` (`e2_ouvido`: o piglin, o ghast, a flecha do piglin e a bola do
  ghast sim; o zumbi, o jogador, a flecha dele e a sem dono não), a bola de fogo do ghast no ermo (`e2_bola`: o piglin atingido perde vida,
  0 fogo, nenhum bloco a menos) e a MEDIDA do piglin que veste uma armadura do chão e fica persistente (`e2_persistente`). São 223.
- **O passo `entidades NOME`** (o `ExecutorRoteiro`, desde a revisão de 02/12/2026): o que o CLIENTE conhece e o que desenharia pela
  distância (o `Entity.shouldRender` da câmera: a caixa × 64 × o `viewScale`, sem o recorte da tela), por tipo, em `saida/NOME.txt`: as
  conhecidas, as desenháveis, a mais perto, a mais longe e o limite do desenho; a 1ª linha traz a distância efetiva e o `viewScale`.
- **Os roteiros** (`mods/dev/roteiros/`): `topo-nether-e2-criacao` (o Normal) e `topo-nether-e2-criacao-dificil` (a bolha e a espada num
  mundo novo), `topo-nether-e2-cidades` (a metrópole de dia e de noite, a vila, a ruína e o ermo), `topo-nether-e2-biomas` (os 5 biomas e a
  borda do vulcão), `topo-nether-e2-troca` (o ataque com o ouro, o lingote no chão, o drop e o ghast sem fogo), `topo-nether-e2-antigo` (o
  mundo do tipo `minecraft:overworld`: o save `antigo_overworld_e2`, cópia do `antigo_overworld` da etapa 1), `topo-nether-e2-desempenho`
  (o tique com 0, 12, 24 e 48 piglins, os outros 11 e o diretor ligado; o FPS; desde a revisão, 12 piglins caçando o jogador em
  sobrevivência com a Resistência V) e `topo-nether-e2-jogo` (o jogador com o kit batendo por 3 min na metrópole; desde a revisão, 4
  piglins postos a 10 a 16 com o jogador batendo 60 s e parado 30 s). Desde a revisão, o `criacao` mede as `entidades` no ponto nas
  distâncias 6, 12 e 16 e a 1ª noite parada no ponto; o `troca`, a carne entre piglins e a morte do jogador de ouro com 1 piglin perto. Rodam pelo `rodada_em.sh`; os números medidos estão em [[21-as-criaturas]], 10.6.

### O Topo do Nether, etapa 3 (02/12/2026): o passo `usar`, o /dd lampiao, os GameTestsE3 e os roteiros topo-nether-e3

- **O passo `usar X Y Z FACE [secundaria]`** (o `Roteiro` e o `ExecutorRoteiro`; o `RoteiroTest.oPassoUsar`): o clique direito de
  VERDADE, pelo cliente: olha o centro da FACE (`down`, `up`, `north`, `south`, `west`, `east`) do bloco X Y Z e chama o
  `MultiPlayerGameMode.useItemOn` (o pacote ao servidor, o mesmo caminho do mouse), com a mão principal ou a secundária, mais o balanço do
  braço quando o jogo o pede. As coordenadas aceitam o `~`. Não agacha (agachado, o jogo pula o `use` do bloco). No log: o resultado e o
  item na mão antes e depois. É o que prova o pôr pelo item (o `setPlacedBy`) e o reacender sem a tocha ir ao bloco ao lado.
  ⚑ O alcance (desde a revisão da etapa 5 do Topo do Nether, 03/12/2026): o servidor descarta EM SILÊNCIO o uso quando a distância do
  olho ao CENTRO do bloco passa de 6 (`ServerGamePacketListenerImpl.handleUseItemOn`, l. 1086 do 1.20.1, `MAX_INTERACTION_DISTANCE`), e o
  resultado do cliente (`SUCCESS`) é só a previsão dele. Fora desse alcance o passo não usa e escreve `ERRO usar X Y Z FACE: fora do
  alcance do servidor (D blocos ...)`. Foi a causa do isqueiro que "não pôs o fogo" a 7,04 blocos no `topo-nether-e5-antigo`.
- **O `ComandosLampiao`** (registrado no `DevilsDenDev`), debaixo de `/dd lampiao` ([[21-as-criaturas]], 4.16):
  - `estado RAIO NOME`: `saida/NOME/lampiao.json`, cada lampião a até RAIO blocos (o estado aceso, baixa ou apagado; pendurado; a `luz`,
    que é a EMISSÃO do estado, e, desde a revisão de 02/12/2026, a `luz_do_lugar`, a luz de bloco que o motor de luz do mundo tem ali;
    o resto, a janela e a idade do relógio; as tochas nos 6 vizinhos), os relógios do anexo no raio e as tochas no raio;
  - `luz NOME`: `saida/NOME/luz.json`, a luz de bloco (`getBrightness(LightLayer.BLOCK)`) de 0 a 10 blocos a leste de cada lampião a até
    16 blocos;
  - `dar TEMPO_ACESO` e `dar apagado`: o item na mão principal (com o `tempo_aceso` na etiqueta; 0, sem etiqueta);
  - `quebrar X Y Z`: a quebra de sobrevivência do próprio jogador (`ServerPlayerGameMode.destroyBlock`), com o loot;
  - `inventario NOME`: `saida/NOME/inventario.json`, os lampiões do inventário (o `tempo_aceso` de cada pilha) e as tochas;
  - `encher N`: N lampiões acesos com o relógio cheio numa grade em volta (só para o desempenho).
- **Os GameTestsE3** (`mods/dev/.../gametest/GameTestsE3.java`, a família dev-gt-e3, um lote por teste `e3_*`): os 11 da especificação,
  7.1 (o item põe com o tempo, a chama baixa, o apagar no chão e pendurado, o reacender com a comum e a das almas, sem tocha nada, o quebrado
  guarda o tempo, o do `setBlock` volta cheio, a chuva não apaga, a luz na mão, o pilar, a forma própria) e 2 da revisão de 02/12/2026 (o
  item no fim põe JÁ com a chama baixa, `oItemNoFimPoeComAChamaBaixa`; o aceso, inteiro ou baixo, é fogo para o `LugarDeNascer.ehFogo` e o
  `pertoDoFogo`, o apagado não, `oAcesoEFogoEOApagadoNao`). ⚑ O `GameTestHelper.destroyBlock` não solta o item: a quebra com o loot é o
  `getLevel().destroyBlock(abs, true)`. ⚑ Nenhum teste deixa lampião aceso (o `tirarTudo` no fim): o trem põe os lotes lado a lado sem limpar
  a área entre eles, e a luz 15 chega a 12 blocos (os GameTestsSusto pedem o escuro). O `apagaNoTempo` mede a LUZ DO LUGAR: 15 aceso e, apagado,
  a luz que o lugar tinha antes do lampião. ⚑ O `aChuvaNaoApaga` não consegue falhar pela escolha da chuva: o lampião sobe o heightmap, e o
  `isRainingAt` do lugar dele é sempre falso (quem guarda a decisão é o `LuzesQueApagamTest`). ⚑ O `oAcesoEFogoEOApagadoNao` roda numa
  caixa fechada de pedra: no cliente, o `/test run` põe um FAROL (a luz 15) em (−1, −1, −1) de cada teste que termina, e o do teste
  anterior, no mesmo lugar, dava a luz 6 no pé (a rodada de 22:55).
- **Os roteiros** (`mods/dev/roteiros/`): `topo-nether-e3-lampiao` e `-shader` (as fotos lado a lado com a lanterna do jogo, de dia e de
  noite, de perto; a luz medida de 3 lampiões sozinhos), `topo-nether-e3-tempo` (o item guarda o tempo: pôr, 5 min, quebrar, pegar, de
  novo), `topo-nether-e3-duracao` (o lampião e uma tocha postos no mesmo instante, ~30,7 min: as idades no log), `topo-nether-e3-reacender`
  (as 4 tochas seguem 4; a mão vazia e o graveto não reacendem; a das almas sim), `topo-nether-e3-mao` e `-shader` (a sala fechada à
  meia-noite: o chão com cada coisa na mão), `topo-nether-e3-drops` (as 2.000 rolagens e as 200 mortes), `topo-nether-e3-desempenho` (o
  tique com 256 lampiões) `topo-nether-e3-gametests` (os 13 no cliente) e, desde a revisão de 02/12/2026, `topo-nether-e3-troca` (a troca no mundo, sem
  `setBlock`: dois lampiões postos pelo `usar`, um com o resto 2.500, que nasce inteiro, baixa e apaga, e um com o resto 200, que nasce JÁ
  baixo e apaga; a `luz_do_lugar` e o `dd lampiao luz` em cada passo). As fotos se medem com o `lab/mede_lampiao.py` (a luma dos
  recortes: o dono é daltônico). Os números medidos estão em [[21-as-criaturas]], 4.16.

### O Topo do Nether, etapa 4 (02/12/2026): o /dd nether noite, os GameTestsE4 e os roteiros topo-nether-e4

- **`/dd nether noite estado RAIO NOME`** (o `ComandosNoiteDoNether`): `saida/NOME/noite.json`, por mob marcado a até RAIO (no plano) de
  quem chama: o tipo, o estado da noite, a distância, o abrigo (a posição, a luz do céu, a de bloco, a distância), `abrigado` pela posição,
  `ate_abrigar_s`, `a_ceu_aberto`, `vel_bps` (a velocidade de agora), persistente, nomeado, `rastreadores` (a conta do despawn) e o alvo; o
  `resumo`: os estados, os abrigados (e os a até 64), os a céu aberto (e fora os SEM_ABRIGO), a mediana e o p90 até abrigar, os descartados,
  os soltos no chão, as presas escolhidas, os mortos por pesadelo e os abrigados entre eles. `/dd nether noite relogio N|off` (o relógio
  forçado da noite, o dos GameTests) e `/dd nether noite despawn on|off`. Desde 03/12/2026 (a revisão): o `uuid` de cada mob e a lista `removidos` (cada marcado que saiu do mundo na janela da noite desde o começo do servidor, até 512: o `uuid`, o tipo, o motivo do jogo (`DISCARDED`, `KILLED`, `UNLOADED_TO_CHUNK`...), a causa da morte (o `msgId` e o tipo de quem matou), onde, o tique e a distância ao jogador mais perto).
- **Os GameTestsE4** (10, um lote por teste: o abrigo, o revide na fuga, o pesadelo sem revide, o wither, o despawn que solta o que pegou,
  a regra da hora, a presa, o ghast que sobe, o controle de dia e, desde a revisão de 03/12/2026, o revide que dura 200 tiques e o acuado contado do abrigo). Cada lote liga a chave dos testes, o relógio forçado e DESLIGA o despawn
  (o servidor dos testes não tem jogador).
- **Os roteiros** (`mods/dev/roteiros/`): `topo-nether-e4-gametests` (os 10 no cliente; o jogador espectador 30 acima de cada teste,
  olhando o céu), `-panico` (a fuga na metrópole de 11.950 a 13.000: o `noite.json` a cada 5 s, 3 fotos e a gravação de 50 s; desde a revisão, a câmera
  gira para o abrigo mais perto, a ~40 blocos, sem mover o jogador),
  `-pesadelos` (as criaturas ligadas no degrau 5, 12 piglins na rua, 3 min), `-despawn` (a distância 12, o jogador a 160 e de volta, a
  distância 5; um piglin nomeado e um persistente com o capacete de queda garantida), `-amanhecer` (de 22.700 a 600), `-desempenho` (59
  marcados postos 2 s antes de cada medida: o tique ao meio-dia, no anoitecer e, desde a revisão de 03/12/2026, na tarde da noite com as
  criaturas do diretor, o jogador em sobrevivência numa caixa de pedra; 2 vezes) e `-antigo` (o save `antigo_overworld_e4`, o tipo `minecraft:overworld`: nada
  muda). A série se junta com o `lab/mede_noite_nether.py`. Os números medidos estão em [[21-as-criaturas]], 11.7.

### O Topo do Nether, etapa 5 (03/12/2026): o /dd portal, os passos tela e fechar_tela, os GameTestsE5 e os roteiros topo-nether-e5

- **O `ComandosPortal`** (registrado no `DevilsDenDev`), debaixo de `/dd portal` ([[06-o-chao-do-mundo]], "O portal dos bosses"):

| comando | faz | grava |
|---|---|---|
| `dar [N]` | N (10 sem dizer) obsidianas dos bosses no inventário de quem chama | a linha no log |
| `quadro X Y Z EIXO TIPO [cantos]` | o quadro 2 × 3 por dentro, com o canto de baixo à esquerda POR DENTRO em X Y Z, no eixo `x` ou `z`; `TIPO`: `bosses`, `comum` ou `misto` (9 dos bosses e a comum no 1º de cima); `cantos`: os 4 cantos do mesmo tipo (sem a palavra, ar); o miolo limpo | a linha no log |
| `estado RAIO NOME` | os blocos de portal a até RAIO, o `fogo` (desde a revisão, 03/12/2026: os blocos com a tag `minecraft:fire` no mesmo cubo; o "portais 0" da obsidiana comum só prova com o fogo de pé no miolo), a regra (`regra_ativa`, `forcar`), os piglins zumbis e as obsidianas dos bosses no chão no raio, os piglins e os hoglins no raio (a posição, vivo, o nível), as vitórias do `VitoriasDoMundo`, o jogador (o nível, a posição, o `won_game`, removido, vivo, a vida, as pilhas e os itens), o nível do Nether (`existe`, `chunks_carregados`, `entidades` e o TIQUE: `tique_medio_ms`, `tique_maximo_ms` e o do overworld, medidos pelo `START_WORLD_TICK`/`END_WORLD_TICK` desde o estado anterior) e a pasta `DIM-1` do mundo (a lista com os tamanhos) | `saida/NOME/portal.json` e a linha `[dd] portal estado` |
| `forcar on\|off` | a chave `PortalDosBosses.forcarNosTestes` num mundo que não é do Devils Den | a linha no log |

- **Os passos `tela NOME` e `fechar_tela`** (o `Roteiro`, o `ExecutorRoteiro` e o `RoteiroTest.osPassosDaTela`; depois do `mundo`): o `tela`
  escreve no `roteiro.log` a linha `tela NOME: <classe da tela aberta>` (ou `nenhuma`); o `fechar_tela` chama o `onClose()` da tela aberta,
  no fio do cliente (a da vitória pede o renascer ao servidor), e escreve a classe fechada; sem tela, a linha `ERRO fechar_tela` (o roteiro
  segue).
- **Os GameTestsE5** (15, um lote por teste, a chave `PortalDosBosses.forcarNosTestes`; os 2 controles sem a chave): o comum, os bosses, o
  isqueiro pelo chão e pela coluna, o misto, os cantos, a quebra, a troca pela comum, o pistão, a vitória pelo `doTick` de verdade, o
  `setblock` que não vence, o piglin que não viaja, o piglin zumbi (com o doMobSpawning ligado) e o controle dele, o jogador fora do mundo
  que não apanha e o controle fora do Devils Den. Cada teste confere que os chunks carregados do Nether não mudaram.
- **Os roteiros** (`mods/dev/roteiros/`): `topo-nether-e5-comum` (o comum, o comum com os cantos e o misto: 0), `-bosses` (acende, a
  quebra com a picareta de madeira e a mão vazia, o repor pela mão), `-vitoria` e `-vitoria-shader` (o jogador anda até o portal; a tela,
  a gravação, o `fechar_tela`, o estado depois), `-mobs` (o piglin e o hoglin no portal, numa cerca de vidro, 400 tiques), `-antigo` (o save
  `antigo_overworld_e5`, a cópia do `antigo_overworld_e4`) e `-gametests` (no cliente, sem os 2 controles). Depois do `sair`,
  `python lab/confere_portal.py <save> <log> --nomes <antes>,<depois>` ([[01-ambiente]]; o `--nomes` só lê os `portal.json` da rodada).
  ⚑ O `-mobs` NÃO prova o "sem piglin zumbi": 12 blocos de portal por 400 tiques no `randomTickSpeed` 3 dão ~3,5 `randomTick` no portal,
  e cada um põe o zumbi com a chance de 1 em 2.000 por nível de dificuldade: o 0 sairia mesmo sem o mixin. A prova é o GameTest
  `semPiglinZumbiDoPortal` (4.000 `randomTick` no Difícil) com o controle `oControleDoPiglinZumbi`, que só roda no trem (o Superplano).


### A retexturização das criaturas do Nether (03/12/2026): o /dd tex, o /ddc tex e os roteiros tex-*

- **O `ComandosTexturas`** (registrado no `DevilsDenDev`), debaixo de `/dd tex` ([[21-as-criaturas]], 12.1): `vitrine TIPO X Y Z YAW N
  [opções]`, com o TIPO `piglin`, `bruto`, `ghast`, `hoglin` ou `wither`: N mobs em fileiras de 6 (1,5 bloco entre eles, 2,5 entre as
  fileiras), de frente para o YAW, sem IA e persistentes, imunes a virar zumbi; a variante na ordem 0..N−1, cada uma achada sorteando
  UUIDs pela MESMA conta do cliente (a `Aparencia<Criatura>`, até 1.000.000 de tentativas). As opções: `equipado` (o `equipar` da
  vitrine da criatura: no piglin, os pares de besta, os ímpares de espada de ouro, o nº 2 com a armadura de ouro inteira, o nº 5 só com o
  capacete, o nº 7 de mão vazia), `ai` (com a IA) e os traços (`maximo`, `minimo`, `presas=0|1|2`, `tumor`, `estaca`, `ombreira`, `tanga`,
  `sem_mangas`, `orelhas`, `torta`). Grava `saida/tex_vitrine.json`. A vitrine de cada criatura é uma classe `Vitrine<Criatura>` (as do
  ghast, do hoglin e do wither nascem vazias; cada frente preenche a sua).
- **O `ComandosTexturasCliente`** (registrado no `DevilsDenDevClient`), debaixo de `/ddc tex`: `estado RAIO NOME` grava
  `saida/NOME/tex.json` (cada piglin, bruto, ghast, hoglin e wither a até RAIO da câmera: o tipo, o UUID, a classe do renderizador, a
  textura, a variante, as partes ligadas, a expressão, os cubos e os vértices pela conta, o item na mão, a armadura, o agressivo; o resumo
  por tipo: a fração com o renderizador nosso, as variantes vistas, a média e o máximo dos vértices, as texturas fora das nossas);
  `expressao TIPO PALAVRA|livre` força a expressão (qualquer palavra; o piglin entende `calmo`, `agressivo` e `panico`); `variante TIPO
  N|livre [2x]` força a textura N (o `2x` usa a cópia de densidade dobrada do mod dev, `devilsden_dev:textures/entity/nether/...`).
- **Os roteiros** (`mods/dev/roteiros/`): `tex-piglin` e `-shader` (a vitrine das 12, a do máximo e a do mínimo; de dia e à meia-noite;
  os rostos de perto com as 3 expressões; a armadura, o capacete, a besta e a espada; 4 piglins e 1 bruto com a IA contra 1 wither
  skeleton sem IA; o `/ddc tex estado`), `tex-comparar-escala` e `-shader` (a textura 1× contra a 2×, de perto e a 6 blocos),
  `tex-desempenho` e `-shader` (só o `summon`, para rodar também no main: 0, 12, 24, 48 e 60 piglins e a "cidade cheia", cada uma com o
  `medir_fps 30`; com o arquivo `devilsden_medir_criaturas` na `run`, o `MedidorDoDesenho` escreve a linha `o desenho do Nether`) e
  `tex-cidade` e `-shader` (a metrópole com o diretor ligado na hora do pânico; roda na integração). As frentes acrescentam os
  `tex-ghast*`, `tex-hoglin*` e `tex-wither*`; o ghast também o `tex-desempenho-ghast` e `-shader` (04/12/2026, só o `summon`, para
  rodar também no main: 0, 3, 7, 14 e 21 ghasts sem IA, cada uma com o `medir_fps 30`; o [[21-as-criaturas]], 12.3). Os do shader têm o `comando ddc graficos degrau alto` e o `esperar 600`
  ([[../aprendizados/a-rodada-de-shader-so-vale-com-o-shader-em-uso]]).

### As criaturas novas (04/12/2026, a base): o /dd novas, as vitrines novas e os GameTests

- **O `ComandosNovas`** (registrado no `DevilsDenDev`), debaixo de `/dd novas` ([[21-as-criaturas]], 13.1):
  - `estado RAIO NOME`: grava `saida/NOME/novas.json`, com cada dragão, gárgula e anjo a até RAIO (o tipo, o UUID, o estado, a casa (o
    poleiro, a origem ou a âncora), o congelado, o alvo, a posição, no chão, a vida, a persistência, se é estátua da geração) e o
    resumo (a marca das estátuas ligada ou não, o relógio, as contagens por tipo e por estado);
  - `acordar RAIO` e `petrificar RAIO`: forçam as estátuas a até RAIO (só para as fotos);
  - `olhar`: o relatório do orçamento e do relógio do olhar do anjo (vazio até a frente do anjo).
- **As vitrines:** o `/dd tex vitrine` aceita os tipos `dragao`, `gargula` e `anjo` (as `Vitrine<Criatura>` nascem vazias; cada frente
  preenche a sua), e o `/ddc tex estado` lista os 3 tipos novos.
- **O diretor:** `/dd nether encher dragao N [perto longe]` põe N dragões a +24 do `MOTION_BLOCKING`.
- **Os GameTests** (na lista do `fabric-gametest`, um lote por teste): o `GameTestsNovasBase` (os 3 tipos registrados, as estátuas
  persistentes, a estátua que fica no Pacífico, o dragão fora da fuga com o relógio forçado em 13.000, as estátuas sem mudar bloco, a
  criação fora da thread) e o 1º teste de cada criatura (`GameTestsDragao`, `GameTestsGargula`, `GameTestsAnjo`: o tipo registrado com
  a vida da especificação). As frentes acrescentam os seus; os roteiros `novo-*` entram na integração.

### As criaturas novas na integração (05/12/2026): os roteiros novo-*, o /dd dragao pular e o /dd novas ir_anjo

- **Os GameTests das frentes** (um lote por teste; os números do 45º expresso, 05/12/2026): o `GameTestsDragao` 8, o `GameTestsGargula`
  14, o `GameTestsAnjo` 10 e o `GameTestsNovasBase` 6, dentro dos 300 do `:dev:runGametest` ([[21-as-criaturas]], 13.2 a 13.5). ⚑ O
  `aParedeEscondeOVidroNao` roda numa caixa de pedra desde 05/12/2026: sem ela o anjo descia do chão de 5 de largura e contornava a
  parede pela ponta, à vista (o teste instável do expresso; 13.5).
- **`/dd dragao pular N`** (o `VitrineDoDragao`, a revisão de 04/12/2026): avança o RELÓGIO do jogo (o `gameTime`, não a hora do dia) em
  N tiques (1 a 1.000.000) no mundo de quem chama; o `u` do dragão muda a cada janela de 6.000 tiques, e o comando pula para a janela
  seguinte sem esperar 5 min de jogo. Só para os roteiros de medida.
- **`/dd novas ir_anjo igreja|praca|parque INDICE VISTA DIST ALT`** (o `IrNoAnjo`, 05/12/2026): leva a câmera a DIST blocos do
  INDICE-ésimo anjo gerado mais perto (a conta do `LugaresDosAnjos`, a até 8.000 blocos, nas vilas e nas metrópoles; se o anjo já está
  no mundo, pela posição e pelo giro dele; senão, pela conta: o roteiro chama 2 vezes, a 1ª carrega os chunks), ALT acima dos pés; a
  VISTA como no `/dd coleta ir`, a partir da direção do meio do prédio para o anjo.
- **Os roteiros** (`mods/dev/roteiros/`, rodam pelo `rodada_em.sh`):
  - `novo-dragao` e `-shader` (a revisão de 04/12/2026; a semente 20261003): o mergulho do dragão sozinho em 30 quadros com o `/dd novas
    estado`, de dia e à meia-noite sem luz; as peças uma a uma de lado, de cima e de 3/4; as poses; a distância do v6 e do v0 contra o céu
    (8 a 96 blocos); a vitrine das 8;
  - `novo-dragao-raridade`: em 6 pontos (a metrópole, a vila, o deserto queimado, o vulcão, a floresta morta, o leito seco), 12 janelas
    cada, com o `/dd dragao pular 6000`, o `kill` dos dragões e dos ghasts e, 20 s depois, o `/dd nether contagem 128` (o prefixo
    `nova_dragao_rar2_`); no fim, 8 janelas na metrópole sem o `kill` (o `nova_dragao_acu_`). A conta no `lab/mede_noite_nether.py
    --raridade` ([[01-ambiente]]);
  - `novo-gargula-recon` (onde a geração pôs as gárgulas na metrópole da semente 20261003, pelo `/dd novas estado`), `novo-gargula` e
    `-shader` (o prédio de verdade ao meio-dia com as gárgulas da geração, a vitrine das 8 na laje, as poses, os chifres, o máximo e o
    mínimo, e a noite no poleiro de 12: acordar, planar, o golpe, a volta à pedra);
  - `novo-anjo` e `-shader` (a semente 20261204): a vitrine das 8 texturas, as 4 poses do sono, os rostos e as asas; a prova do olhar (a
    cena B: olhado dorme, de costas anda, a foto o pega congelado); desde a revisão de 05/12/2026, os rostos a 48 e a 64 blocos e os anjos
    gerados na igreja, na praça e no parque pelo `/dd novas ir_anjo`.
  Os números medidos estão em [[21-as-criaturas]], 13.2 a 13.4.

## Onde quebra, e como se percebe

- **Foto preta ou vazia**: a janela estava minimizada. Ela pode ficar atrás de outras, mas não
  minimizada.
- **O roteiro para no passo do mundo**: veja `saida/roteiro.log`, que registra cada passo com a
  hora. Erro de leitura do roteiro vira `roteiro.erro.txt`.
- **Mapa com "ar" no bloco do topo**: é sinal de altura lida errada. O caso real está na lição
  getheight-do-chunk-ja-e-o-topo.
- **Rodada que não fecha**: há um limite de 20 minutos (ou o do passo `limite`, desde a E1), e depois o jogo fecha sozinho.
- **O `medir_fps` com o VSync desligado depois da rodada** (a E1): a rodada foi morta no meio da medida livre (o jogo salva as opções em
  vários pontos); o `resumo.csv` diz o que valeu, e o `options.txt` da pasta de build se conserta à mão (`enableVsync:true`, `maxFps:120`).
- **O `andar` que não anda** (a E1): o jogador está voando no criativo (anda no ar, mais rápido), bate num obstáculo (na direção, não
  pula), ou a fome está em 6 ou menos (o `correr` não corre). O log diz de onde a onde e a velocidade.
- **O `gravar_som` com ERRO "o jogo abriu sem o ALSOFT_CONF"** (o pacote 2 da E1): a rodada não foi chamada pelo `som_wav.sh`; com o
  "não é deste jogo", o OpenAL não abriu o escritor (o `<BD>/som/alsoft.log` e a linha "OpenAL initialized on device" do log do jogo dizem
  o aparelho). O `gravar` sem o WAV grava o vídeo mudo e diz "sem o som" no log.
- **O jogo mudo na rodada** (o pacote 2 da E1): é o escritor do WAV ligado (o `som_wav.sh`): o som está no `<BD>/som/jogo.wav`.
- **Quadros perdidos no `gravar`** (o pacote 2 da E1): a fila do fundo encheu (24 quadros: a máquina ocupada com outra coisa); o
  `gravar_resumo.csv` conta os perdidos e as vagas puladas (o tique atrasado), e o vídeo junta pela hora de cada quadro, sem esticar.
- **A interface no vídeo** (o pacote 2 da E1): o `gravar` com a opção `interface`, ou a interface devolvida por outro dono antes da hora
  (o `InterfaceEscondida` só a devolve quando o último dono sai: a foto, o `medir_fps` livre e o `gravar` usam).
- **O jogador de teste parado com a hostil perto** (a E1): a hostil está a mais de RAIO blocos, não é `Enemy`, ou um passo de movimento
  do roteiro está rodando (o CSV diz a ação). O comando não existe no servidor dedicado (é registrado pelo cliente).
- **Um quadrado lilás, chapado e de frente para a câmera** (duas fotos do velário da 4D; a autoauditoria final, 13/11/2026, o item B.10): é
  a cinza do ar, a partícula `WHITE_ASH` do jogo que a Atmosfera põe nos biomas da tag `cinzas_no_ar` (o `BiomasAtmosfera`, a densidade
  0,006), passando perto da câmera; não é textura nem modelo. A prova: a cor da foto, 184, 175, 192 (uma só, sem desenho), é a da partícula
  (o `javap` do `WhiteAshParticle` do jogo: 0,7294, 0,6941 e 0,7608, ou 186, 177 e 194). Nada a consertar; a foto que precisa sem ela se
  refaz (a partícula passa).
- **O roteiro da variedade para logo depois do mundo** (desde o M4A2h-e): o log diz "a chave queda_em_toda_metropole RECUSADA": o mundo
  já existia sem a chave (ela só liga no mundo novo, antes de qualquer chunk). Apague o mundo ou troque o nome no passo `mundo`. Se o
  log disser "não chegou ao mundo", o `ServerWorldEvents.LOAD` do mod dev não rodou (o `ChaveDoRoteiro` não está registrado no
  `DevilsDenDev`).
- **A foto da queda na metrópole igual à anterior**: o "ir" não achou a cena (a torre, o rasgo, a silhueta, a cauda, o metrô) ou a
  queda; o chat e o log do servidor dizem o motivo. O `no_mundo` do `/dd metropole queda contar` diferente de 0: o mundo não bate com a
  conta (o núcleo, os montes ou os montes do avião escritos por outra coisa, um fluido ou fogo na pegada da queda, uma entidade, um
  pedaço solto, uma lâmina ou um pendurado num prédio golpeado além do desenho, uma peça do avião pairando ou pendurada sobre um piso que
  o mundo não tem); os exemplos dizem onde. O bloco de terreno (o cascalho, a lama seca, a rocha destruída, o pedregulho, o tufo) acima
  do chão da obra, com ar embaixo: uma cratera ou um espinho do chunk vizinho escreveu depois dela
  ([[../aprendizados/a-feature-do-vizinho-escreve-no-chao-de-antes]]). A câmera que "andou", "subiu" ou "foi para" (o chat): ela caía
  num prédio, no chão ou no avião, ou não via o ponto; "a linha continua cortada": o ponto ficou escondido de todo lugar da busca.

## O que conferir antes de mexer

- **Lógica pura tem teste**, 59 casos ao todo (contados no build de 11/10/2026: 42 no dev, 6 no Terra e 11 na Atmosfera):
  - RoteiroTest (23: desde o M4A2h-e, 10/10/2026, o passo `chave` antes do `mundo` e todo roteiro pronto lido pelo `Roteiro`; desde a
    J1, 26/11/2026, a dificuldade do `mundo`; desde a E1
    da Alpha, 19/11/2026, os passos novos, a conta do `medir_fps`, as contas de direção e a escolha da fuga; desde o pacote 2 da E1,
    20/11/2026, o `gravar`, o `gravar_som` e o `volume`, o WAV do escritor do OpenAL Soft e o trecho, e a redução do quadro), CoresTest
    (6) e, desde o M4A2a, VitrineDosAvioesTest (4: as cenas cabem no pátio e cada seção ganha o bloco do meio; a ferrugem de cada cena;
    nada do desenho entra no chão nem fica solto, e as seções não se cruzam; o tempo da conta de um avião), e as vitrines das famílias:
    VitrineIntermunicipalTest (1: as cenas cabem, encostam no chão e não se cruzam), VitrineNacionalTest (2: as cenas cabem, nada entra no
    chão e as seções não se cruzam; o esquema nacional e a ferrugem de cada cena) e VitrineInternacionalTest (3: as cenas cabem, ganham
    o bloco do meio, nada entra no chão nem se cruza; os dois curtos da cena 0 não se encostam; a ferrugem e os doze esquemas);
  - desde o M4A2h-e (10/10/2026), IrNaQuedaDaMetropoleTest (14, num mundo de mentira com a chave: cada cena acha o lugar dela, e só a que
    a queda não tem falha, a cauda e a rodovia conferidas por outro caminho, as medidas da cena do mod Carros e as rodovias de pé; a
    câmera abaixo das nuvens e olhando o lugar; a entrada de trás fora da cidade; desde a revisão da parte e, a câmera de trás da
    rodovia no eixo dela e a câmera fora dos prédios, cada uma com a prova, a câmera de antes; os comandos da queda nos roteiros m4a2h
    existem; cada roteiro m4a2h cabe nos 20 minutos, com as esperas no orçamento de 12 e no máximo 2 lugares longe; a contagem com as
    chaves que este doc promete; desde a revisão, os prédios golpeados num mundo igual à conta sem soltos, lâminas nem pendurados, com
    as provas do térreo tirado, da lâmina e do bloco voando, e os apoios do avião, com as provas da peça pairando e da pendurada; desde
    a primeira rodada no jogo, 11/10/2026, a câmera com a linha livre e a da cauda vendo a cauda, com a prova da câmera de antes; o
    núcleo e os montes pelo alto da obra, com a prova da conta pelo topo do plano, a laje solta; os fluidos pela pegada, com a prova da
    caixa inteira; e os apoios pelo desenho na conta, com as provas da peça 1 acima do chão e da coluna da face 2 abaixo) e
    ChaveDoRoteiroTest (2: vale a chave que o Rodovias leu; só pede a chave que existe);
  - no Terra, VulcoesTest (6: tamanho, raridade e altura do vulcão);
  - na Atmosfera, NeblinaDaManhaTest (5) e AgendaTest (6). Mudou o formato do
  roteiro ou as cores? Ajuste o teste junto.
- **Mapa de raio grande demora:** raio 512 dá 4.096 chunks, cerca de 1 min no mundo comum.

Vizinhos: [[00-mapa]] · [[04-os-mods-do-pack]] · [[10-a-ferrovia]] · [[21-as-criaturas]] (o /dd criatura, os GameTests e os roteiros da Alpha) · [[22-o-loot]] (o censo e as medidas do loot)   Origem: [[ambientacao-e-a-base]] · [[arte-texturas-e-modelos]]
