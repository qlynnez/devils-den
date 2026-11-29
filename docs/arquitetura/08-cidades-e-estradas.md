---
title: As cidades e as estradas — o mod Ruínas (os povoados, as rodovias, as vilas e as ruínas)
atualizado: 28/11/2026
cobre: mods/ruinas (DevilsDenRuinas, BlocosRuinas, BlocosDaPolicia, TagsRuinas, os pacotes povoado (Povoados, SalDosPovoados), estrada (Rodovias, Greide, Desgaste, Piso, Estrada, PostesDeLuz, JuntasDoPoste, Leito, Sinalizacao, Mobiliario, ObrasDaRotatoria), a frente 3R da decoração parte 3 (RegraDa3R, Obras3R, Borracharias, estrada/Rua3R, estrada/Defensas, BlocosDaRua3R, lab/gera_rua_3r.py), cidade (PlantaDaVila, PlantaDaMetropole, Rotatoria, Monumentos, PlantaDaRuina, PlantaDaRodovia, Planta, Predio, Explosao, Arquiteto, Estabelecimentos, PrediosDaMetropole, Volume, Peca, Construcao, Terraplenagem) e bloco (AsfaltoComFaixa, Poste, Luminaria, Viga, Vergalhao, Letreiro, Toldo, Bomba, Bandeira, Forma, FaixaDePedestre, Semaforo, PosteTorto, PosteCaido, PecaDoPoste, Placa, Cobertura, Banco, Bicicletario, Formas), e o client DevilsDenRuinasClient), os testes RotatoriaTest e PreviaDaRotatoriaTest, as partes das rodovias, das vilas, dos estabelecimentos e do mobiliário das ruas em lab/gera_texturas.py, o lab/gera_mobiliario.py (e as juntas do poste, com a prévia lab/previa_blocos.py), o teste JuntasDoPosteTest e os comandos povoados, planta, estabelecimentos, ir_estrada, ir_povoado, ir_predio, mobiliario, ir_rua, comparar_pare, placas, postes (VitrineDosPostes) e metropole (IrNaRotatoria) do devilsden_dev; as juntas em toda parte de 07/10/2026 (o PostesDeLuz.pecas por estado, a peça LUMINARIA_CAIDA, a luminária presa no chão; os postes da rotatória pelas peças da rua; o teste ConferenciaDasJuntasTest e a conferência ConferenciaDasJuntas, usada também pelo RotatoriaTest, pelo PlantaDoAeroportoTest, pelo PlanoDoMetroTest e pelo SinalizacaoDaPassagemTest; as cenas aeroporto e outros da prévia; as peças 16 a 24 do /dd postes); desde 10/10/2026, a queda de avião dentro da metrópole (M4A2h-a: cidade/QuedaNaMetropole e cidade/FaixaDoAviao, o passo 6 da PlantaDaMetropole, o Arquiteto.desenhoCru, o sítio do aeroporto e a chave no Rodovias, estrada/ChaveDaQuedaNaMetropole; os testes QuedaNaMetropoleTest, PreviaDaQuedaNaMetropoleTest e ChaveDaQuedaNaMetropoleTest e o HashDeAntes dos testes; o comando metropole quedas, IrNaQuedaDaMetropole, do devilsden_dev; desde a primeira rodada no jogo, 11/10/2026, a reserva do terreno da Terra para as metrópoles, Rodovias.chaoDeMetropoleEncosta, e o teste TerrenoReservadoTest); desde 16/10/2026, a polícia e os presídios (M4A3: cidade/PrediosDoPresidio, estrada/Bloqueios, os blocos bloco/PecaDeRua e bloco/PecaVirada, o lab/gera_policia.py; os testes PrediosDoPresidioTest, PreviaDoPresidioTest e BloqueiosTest; os comandos presidio e bloqueio, IrNaPolicia, do devilsden_dev); desde 16/10/2026, o presídio fora da cidade (o pacote presidio: Presidios, PresidiosDoMundo, PlantaDoPresidio e ObrasDoPresidio; os ganchos no Rodovias (presidios, plantasPerto), no Estrada.place e no DevilsDenRuinas; os testes PresidiosTest e PreviaDosPresidiosTest; o roteiro m4a3.txt); desde 16/10/2026, o comércio das cidades (a ressalva 5 do dono: cidade/PrediosDoComercio, cidade/ComercioDaCidade, cidade/ComercioNaConstrucao, o passo 4b da PlantaDaVila e o 7 da PlantaDaMetropole, o Rodovias.semComercio, o BlocosDoComercio e os blocos bloco/CaixaEletronico, bloco/PortaDoCofre, bloco/ColunaDoElevador, bloco/BancaDaFeira e bloco/LonaDaFeira, o lab/gera_comercio.py e a cena comercio do lab/previa_blocos.py; os testes PrediosDoComercioTest, ComercioNaCidadeTest e PreviaDoComercioTest; os comandos comercio e feira, IrNoComercio, do devilsden_dev); a decoração parte 3 (a frente 1R, 18/10/2026): a rua da parte 3 (o hidrante e o orelhão na lista à parte da Sinalizacao, o hidrantesPerto, o BlocosDaRua e o bloco/PecaDaRua3, o lab/gera_rua.py, o HidrantesTest), a vocação da vila (PlantaDaVila, a RegraDaParte3 e o semParte3 do Rodovias, as provas no PlantaDaVilaTest) e o /dd cidade (IrNaCidade, o roteiro d3-cidade.txt); a frente 3D (05/11/2026): a varanda larga da casa (cidade/Varandas3D, o gancho no Arquiteto.projetar, o Varandas3DTest); a frente 4R (10/11/2026): cidade/RegraDa4R, cidade/Obras4R, cidade/PostosDeSaude, BlocosDa4R, estrada/Rua4R, estrada/Lixao4R, o enfeite da FichaDosFios, lab/gera_4r.py e os r4_*.py, o Frente4RTest e o /dd decoracao4r (IrNa4R, VitrineDa4R); desde 13/11/2026, o posto de saúde por dentro (o Saude4S da decoração, a frente 4S); desde 20/11/2026, os blocos que guardam (o pacote guardam: CandidatosDasRuinas e RuinasQueGuardam, a frente L3 da Alpha) e a CacheDeFormas do bloco (o cache das formas da PecaDaRua3, 21/11/2026)
---

# As cidades e as estradas (mod Ruínas)

## O que é

O mod `devilsden_ruinas` é o M3 do capítulo 1, as cidades e as estradas, pedido pelo dono em
04/10/2026 ([[../design/01-capitulo-1-ambientacao]], "O M3 em detalhe"). Hoje ele tem:
- **o mapa dos povoados (M3a):** onde ficam as ruínas, as vilas e as metrópoles;
- **as rodovias (M3a)** entre as vilas e as metrópoles, construídas no mundo. O asfalto muda com o
  bioma, a estrada tem estrago, aterro, corte, ponte com pilares e postes quebrados;
- **as vilas e as ruínas (M3b):** ruas em grade com calçada, a praça, os prédios (casas, sobrados,
  esqueletos de concreto, muros), as explosões e o entulho; e as ruínas soltas no ermo;
- **os prédios completos e variados (M3c1):** cada prédio desenhado inteiro (Arquiteto), com telhado,
  escada interna, vidro nas janelas, entulho dentro e as vigas de aço onde o concreto caiu;
- **os estabelecimentos (M3c2):** loja de rua, farmácia, loja de conveniência, posto, mercado,
  hospital, delegacia, escola, shopping, igreja, bombeiros e galpão, cada um com a cara do que era.
  Ficam nos quarteirões e nos lotes das vilas, na beira das rodovias (os postos) e soltos no meio do
  nada;
- **as metrópoles (M3c3):** as cidades grandes (raio de 380 a 520), com avenidas largas, a rotatória
  do centro (desde 07/10/2026, no lugar da praça de calçada: o anel, a ilha com a fonte seca ou o monumento, os cantos
  calçados), as torres de até 28 andares com o esqueleto de aço no alto, os edifícios de
  apartamentos, os estabelecimentos, os parques secos e os estacionamentos, sobre o chão aplainado;
  a rodovia que chega termina na primeira rua;
- **o loot (M3d):** baús e barris dentro dos prédios, com itens do jogo por tipo de prédio;
- **o mobiliário das ruas (o ajuste do M4a):** os semáforos apagados (em parte dos cruzamentos, cada
  um num estado), as faixas de pedestre, as placas (PARE, pedestres, atenção) e os pontos de ônibus
  (o abrigo nas metrópoles, a placa nas vilas); na rodovia, a placa de atenção e a PARE da chegada na
  metrópole; nas vilas, os bicicletários de ferro (07/10/2026);
- **as juntas do poste (07/10/2026, o pedido do dono antes do M4A2):** o braço sai do alto do poste num
  cotovelo, a cabeça do semáforo e a luminária pendem de uma abraçadeira no braço, e o poste quebrado
  (o toco, o caído, a ponta do braço arrancada) mostra a quebra. Ver "As juntas do poste";
- **a queda de avião dentro das metrópoles (M4A2h, desde 10/10/2026, o pedido do dono):** em 1 de cada 20 metrópoles, o plano
  da queda (a parte a: a conta, o degradê em volta do caminho e as explosões tiradas da faixa; o corte dos prédios, o chão e o
  avião vêm nas partes b, c e d). Ver "A queda de avião dentro da metrópole".
- **o comércio (desde 16/10/2026, a ressalva 5 do dono):** a agência do BANCO (na metrópole e nas vilas médias), a OFICINA mecânica
  (nas metrópoles e nas vilas) e a FEIRA a céu aberto (só nas vilas, pouca). Ver "O comércio: o banco, a oficina e a feira".

Depende do núcleo e da Terra (os biomas, os blocos de chão e o sal dos vulcões, onde nada é
construído). Fala com a Terra **pelas tags de bioma**, como a Atmosfera.

## Como funciona

### Onde ficam os povoados (Povoados, SalDosPovoados)
Três grades sobrepostas, como a dos vulcões. Cada quadrado de cada grade tem no máximo um povoado,
num ponto sorteado pela semente, longe da borda o bastante para o raio caber. Por isso eles não se
amontoam, e nenhum pedaço do mapa fica longe demais de algo.

| tipo | quadrado da grade | chance por quadrado | raio |
|---|---|---|---|
| metrópole | 6.144 blocos | 50% | 380 a 520 |
| vila | 2.048 blocos | 75% | 90 a 150 |
| ruína | 640 blocos | 45% | 14 a 34 |

- **A metrópole** ocupa o quadrado de vila onde cai. Os quadrados de vila perto demais dela
  ficam vazios.
- **A ruína** nunca cai dentro de uma vila ou metrópole: precisa de 60 blocos de folga.
- **Nada nasce nas regiões vulcânicas** (Vulcoes.naRegiao).
- **O sal** é o mesmo número dos vulcões (SalDosVulcoes), misturado com um número nosso. Os
  povoados não seguem os vulcões ([[../aprendizados/semente-no-terreno-vem-de-um-ruido]]).
- ⚑ **Os números são proposta do agente**, para o dono ajustar pelo mapa e pelas fotos.
- **Onde o jogador nasce lê este mapa** (a J1 dos ajustes da Alpha, 26/11/2026; o pacote `nascer`): a metrópole e a vila mais perto da
  origem pelas células em anéis, o ponto sorteado na calçada do miolo (a conta da `Estrada`: o `Leito`) e o meio do nada do Hardcore
  (longe das cidades, das ruínas, das rodovias, dos trilhos e dos sítios). Ele só LÊ, pelo `Rodovias.de(level)`: nenhuma planta nem
  digital muda. Como funciona: [[06-o-chao-do-mundo]], "Onde o jogador nasce".
- **O mar, as lagoas e os rios secos (a B4 da rota nova, 28/11/2026): ninguém de hoje os lê.** As máscaras são contas puras da Terra
  (`com.devilsden.terra.agua`: o `Mar`, as `Lagoas` e os `Rios`; [[06-o-chao-do-mundo]], "As águas secas"), uma por mundo pelo
  `AguasDoMundo.de(level)` (o mesmo amostrador do clima que o `Rodovias.de` já tem). O `proibido` de hoje continua só o vulcão, e o mundo
  de hoje fica igual. O que vem: a 8.1b põe o mar (`Mar.noMar`) e o miolo das lagoas (`Lagoas.noMiolo`) no `proibido` dos povoados do
  mundo NOVO (a chave da rota nova). Pelo `proibido` de hoje, isso apaga o povoado com o CENTRO no mar (Povoados.java:273) e a rodovia
  que cruza o mar num ponto qualquer (Povoados.java:310), e não confere o disco: com o padrão −0,19, no censo da semente 20261003, 9 das
  12 metrópoles têm o disco encostando no mar e 179 das 220 rodovias o cruzam (o doc 06); os planejadores novos (a megalópole, os parques, a usina) leem as três desde o 1º dia; a megalópole
  (8.4a) e os sítios (9.1) se inscrevem na `TerrenoReservado.RESERVAS_DA_ROTA_NOVA` (vazia hoje), onde os lagos de lava e de magma não
  nascem. Quantos povoados de hoje cairiam no mar em cada limite da P21, e as origens dos roteiros: o `AguasNoMundoTest` (o mundo da
  semente 20261003, com os ruídos do jogo refeitos pelo `AguasDoJogo`; os números no doc 06).

### Os povoados 30% maiores, na área (a J2, 26/11/2026)
O dono, depois de jogar a Alpha (22/11/2026): "eu tive a sensação de que o mapa está meio vazio"; as cidades "pelo menos 30% maiores",
todo assentamento. Ele escolheu os 30% **na área** (o raio × √1,3 ≈ 1,14) às ~19:05 ([[../design/04-ajustes-da-alpha]]; o pedido e a
lista em `docs/design/estudos/alpha-jogavel/ajustes-22-11/pedidos/J2.md` e `lista-j2.md`).

- **O construtor novo:** o `Povoados.doJogo(sal, proibido)` (a `ESCALA_DO_JOGO` 1,3) é o mapa do jogo, pelo `SalDosPovoados`. O `new
  Povoados(sal, proibido)` de 2 argumentos é o MUNDO DE ANTES (a escala 1): o dos testes, das digitais e do `HashDeAntes`.
- **Os mesmos centros:** o `sortear` acha o raio e o centro como antes (a margem pelo raio sorteado) e só no fim faz o disco =
  `round(raio × √1,3)`. As mesmas sementes, as mesmas rodovias de centro a centro, os mesmos vulcões; só os discos crescem. O raio da
  tabela de cima é o SORTEADO; o disco no jogo:

  | tipo | o raio sorteado | o disco no jogo |
  |---|---|---|
  | metrópole | 380 a 520 | 433 a 593 |
  | vila | 90 a 150 | 103 a 171 |
  | ruína | 14 a 34 | 16 a 39 |
- **O `Povoado` guarda os dois raios:** o `raio` é o do disco; o `raioSorteado`, o de antes da escala (o construtor de 5 argumentos põe os
  dois iguais: as esquinas, os sítios, os testes sintéticos). O texto do povoado e o do `HashDeAntes` ficam os de antes quando os dois são
  iguais (as digitais).
- **Os três leitores do raio:**
  - a **geometria** (o disco, a borda, a folga até a borda, a grade das ruas, os sítios de fora a raio + folga) lê o disco: a grade enche
    o disco maior, com as ruas, os quarteirões, os lotes e os prédios do tamanho de antes;
  - a **proporção** lê o raio sorteado: o metrô a partir de 465 e as chances de 2 e 3 linhas ([[11-o-metro]]), o aeroporto a partir de
    492 e o internacional a partir de 506 ([[12-os-aeroportos]]), o shopping (120) e o hospital (100) da vila, o banco (115 e 135) e a 2ª
    oficina (120). A fração de cidades com cada coisa fica a aprovada (a memória `metro-e-aeroportos-aprovados`). As buscas do dev também
    (o `PlantaDoMetro.porteDoMetro`);
  - a **densidade** (as contas que subiam com o raio): a conta de antes pelo raio sorteado, vezes a escala da área do povoado
    (`Povoado.pelaArea`: a parte quebrada vira a chance de mais um, no sal `0xA1FA_6100`, por conta do enum `Povoados.Densidade`). São os
    estabelecimentos grandes da vila (1 + raio/45), as explosões da vila (2 + raio/40) e da metrópole (8 + raio/25), os quarteirões inteiros
    (6 + raio/60), os bloqueios da metrópole (1 + raio/150), as estações dos compartilhados (de 6 a 9), os prédios (de 1 a 3) e as
    explosões (1 ou 2) da ruína, e o λ do caminhão de lixo da vila (o da metrópole já era pelo raio²).
- **Ficam como estavam:** a frequência (as células e as chances); a vila que some perto da metrópole (pelo raio SORTEADO dela: nenhuma
  vila some); os sítios de fora (o tamanho e o sorteio; o lugar fica a raio + folga do disco maior); o estabelecimento solto; o bloqueio
  da vila (25%, um por vila); a regra B2 da ruína.
- **A ruína da beira:** ela fica a 60 de folga dos DISCOS, os maiores; a que encostaria neles some.
- **O save velho:** A emenda fica na divisa dos chunks já gerados, onde ela passar, também no miolo: a cidade gerada pela metade sai com a outra metade de outra planta, com prédios e crateras cortados (o tipo dos lotes pela distância ÷ o disco, os estabelecimentos e as explosões pela área, as fachadas); os sítios de fora (o aeroporto, a base, o presídio, o aterro, a mina) também andam com o disco, e os bloqueios militares que a regra da J2 tira somem só nos chunks novos. Nada de chave do mundo: use um mundo novo ([[../aprendizados/foto-de-mudanca-so-em-mundo-novo]]).
- **A revisão (28/11/2026):** a vila escolhe os n = 1 + sorteado/45 primeiros como antes e as vagas a mais pulam o hospital e o shopping
  (as frações deles no `kitPlanejado` ficam as de antes: 14,4% e 8,7%); o total dos estabelecimentos grandes da vila cresce ×1,15 a ×1,19 (o medido; não ×1,3: as vagas a mais pulam o hospital e o shopping, e as chances cortam), e a mistura muda (os bombeiros e o galpão quase dobram). ⚑ Vai ao dono pelo integrador, com o padrão (A), deixar assim; até ele responder, a catraca no total (o `PlantasEscaladasTest`, ≥ ×1,15) não deixa o número cair calado (o kit 3,09 → 3,56). A
  metrópole do jogo ganha 7 entradas no fim da ordem dos quarteirões inteiros (12,58 → 16,17, ×1,285); as estações dos compartilhados
  6,83 → 8,67. A vila que encostaria numa metrópole é aparada a 16 do disco dela (`Povoados.aparada`: 5 em 2.000 × 2.000 células). As
  buscas da ferrovia e das pistas usam o `Povoados.MAIOR_DISCO` (593). O gancho da fachada (o `FachadasDaJ2`) já entrou nas plantas, antes
  da queda; a planta da metrópole no teste, com ele, de 159 para 313 ms (a maior, de 374 para 762 ms), só impressa.
- **A lição:** [[../aprendizados/crescer-o-mundo-separa-os-leitores-do-tamanho]].
- **Medido em 26/11/2026** (os testes `PovoadosEscaladosTest`, `PlantasEscaladasTest` e `SitiosNoMundoEscaladoTest`; [[05-ferramentas-de-teste]]):
  - 64 × 64 km no sal do `PovoadosTest`: os 723 nós (665 vilas e 58 metrópoles) e as 926 rodovias iguais às de antes, todos com estrada;
    os discos de 103 a 171, 434 a 593 e 16 a 39; 4.574 ruínas, 36 a menos (0,8%: encostavam no disco maior); a digital nova
    `0xA768CCB6F5D7C2D5L`;
  - as menores folgas de borda a borda (antes → no jogo): vila-vila 369 → 332, vila-metrópole 405 → 322, metrópole-metrópole
    1.982 → 1.843, ruína-nó 60 → 60, ruína-ruína 97 → 90. Nenhum disco sobre outro;
  - as proporções (330 metrópoles e 4.089 vilas, iguais nos dois mapas): o porte do metrô 39,4%, o aeroporto 18,2% (60% dele
    internacional); pelo disco, o metrô iria a 80%;
  - a escala da área de 5.297 povoados: a média 1,3014, de 1,249 a 1,361 (a ruína pequena arredonda mais);
  - as plantas do mundo 11 (antes → no jogo): as 200 ruínas de 339 para 429 prédios (+27%) e de 1,40 para 1,80 explosões; as 40 vilas
    de 2.868 para 3.922 prédios (+37%; 1.529 → 1.607 por km²), de 4,53 para 5,90 explosões, de 3,00 para 3,65 estabelecimentos
    grandes; as 12 metrópoles de 9.668 para 12.742 prédios (+32%; 1.207 → 1.224 por km²), de 25,8 para 33,6 explosões, de 3,42 para
    4,58 bloqueios, o metrô em 5 nos dois; a planta da metrópole de 218 para 295 ms (+35%; a maior, de 575 para 752 ms);
  - os sítios de fora no mundo 11 (115 metrópoles; o sorteio é o mesmo, o lugar achado antes → no jogo): o aeroporto 24 → 24, a
    indústria 39 → 39, a base 17 → 20, o presídio 48 → 42, o aterro 40 → 32, a mina 38 → 37, a pista de terra 85 → 81, o pátio da
    ferrovia 29 → 29, as quedas do ermo (98 × 98 km) 53 → 53. O aterro e o presídio perdem lugar na franja (o risco 3 do escopo G2);
  - o medidor (o `VariedadeTest`) mede o mapa do jogo. Na parada de 27/11/2026, 16 checagens da cheia furavam nele; a decisão do
    integrador (28/11/2026): as 11 catracas por caminhada subiram ao medido, os bloqueios militares voltaram a 2 (a regra da J2 na
    `BasesDoMundo`), a fachada igual não se repete à vista (o `FachadasDaJ2`) e o corrimão do hospital desceu a 55%. Na cheia final,
    furam só a fachada (1: dois esqueletos de vilas a ~4,5 km) e os bloqueios com acampamento (0,778): vão ao integrador
    ([[05-ferramentas-de-teste]]);
  - a rodada no jogo (28/11/2026, a 2ª, com as câmeras da revisão: o `dd ir` põe a câmera em X, Z sem recuo; o roteiro `ajuste-j2-povoados`, a semente do dono, mundo novo; ANTES o main `75f4226c`, DEPOIS o ramo): o `dd povoados` de 16 × 16 km em volta do spawn, antes → depois: 4 → 4 metrópoles, 39 → 39 vilas, 270 → 266 ruínas, 115,0 → 115,0 km de rodovia, o maior vazio 1411 → 1411 blocos; a 1ª visita à metrópole M1 (o `dd metropole ir rotatoria 0 cima 0 6`) parou o servidor 11,5 s antes e 14,5 s depois (a linha "Can't keep up"; uma medida de cada lado, com a máquina dividida; a 1ª rodada deu 12,9 e 11,9 s; o de 06/10/2026 era 5,4 s); a prancha `docs/design/estudos/alpha-jogavel/ajustes-22-11/j2-povoados-antes-depois.jpg`.

### A regra da J2 da fachada (28/11/2026)
Com os povoados 30% maiores na área, o medidor viu a mesma fachada em dois prédios do mesmo tipo fora da casa e do sobrado (o duro
"fachadas iguais fora de casa e sobrado" aceita 0). A decisão do integrador (28/11/2026): "ela não se repete no alcance da vista. Quando
ia repetir, sorteia de novo pela semente".

- **A regra** (`cidade.FachadasDaJ2.naoRepetir`, na lista dos prédios de uma planta): dois prédios do mesmo tipo, fora a casa, o sobrado, a
  praça e a rotatória, com as caixas a até `ALCANCE` (320: os dois a até os 160 do medidor de um mesmo ponto) não ficam com a mesma
  fachada. Na ordem da lista, o de depois sorteia de novo a semente (o sal `0xA1FA_6120` e a tentativa, até `TENTATIVAS`, 24); só a
  semente muda (o lote, os andares, o estilo, a frente e o estado ficam); sem saída, fica o de antes. O desenho só é feito para quem tem
  com quem repetir (o mesmo tipo, estilo e largura de frente para o norte, à vista).
- **A fachada** é a do medidor (`FachadasDaJ2.fachada`, a mesma conta do nível 1 das `Assinaturas` do dev): conferida em 34.250 prédios
  das 60 caminhadas do mapa do jogo, nenhuma diferente.
- **Só no mapa do jogo** (a escala da área do povoado maior que 1); no mapa de antes, nada muda.
- **O gancho nas plantas** (no jogo desde a J2, 28/11/2026): a regra roda no fim do `PlantaDaVila.de` e, no `PlantaDaMetropole.de`,
  antes do plano da queda de avião e de novo no fim (o `naoRepetirSo`, só nos prédios que o comércio trocou). Vale também na metrópole
  com a queda: nas 15 metrópoles com queda dos mundos de teste, 0 pares (o `FachadasDaJ2Test`).
- **Medido** (28/11/2026): o `FachadasDaJ2Test` (a regra nas plantas do mapa do jogo dos mundos 11 e 22: as 428 cidades, todas as
  metrópoles e as vilas de uma janela de 24 × 24 km, 262.310 prédios): 4 pares com a mesma fachada à vista antes, 0 depois; 4 prédios
  sortearam de novo, nenhum sem saída. Na simulação nas 60 caminhadas da cheia (a sonda da J2-duros), o par de galpões da mesma metrópole
  (mundo 11, caminhada 15, a ~73 blocos) some; o par de esqueletos de duas vilas a ~4,5 km (mundo 22, caminhada 23; as vilas a 2 saltos
  de rodovia) fica: um está fora da vista do outro, e só a memória de 10 km da caminhada os junta. A cheia segue com 1 nesse duro: a
  decisão é do integrador.

### As rodovias (Povoados.trecho, Rodovias)
- **Quem liga com quem:** cada vila e cada metrópole liga às duas mais perto, até 4.000 blocos.
- **O desenho:** a rodovia vai de centro a centro, numa curva suave (um arco de até 6% do
  comprimento e um "S" de até 3%). Os pontos da curva ficam a cada 4 blocos.
- **Rodovia que cruzaria uma região vulcânica não existe.**
- **Um objeto por mundo (Rodovias):** guarda as rodovias perto de cada quadrado de 256 blocos, o
  greide e o desgaste. A geração roda em várias threads, e todas usam o mesmo.

### A altura do asfalto (Greide)
O perfil de cada rodovia é calculado inteiro, na primeira vez que um chunk pergunta:
1. o chão é medido no meio da pista a cada 16 blocos, no máximo. É o terreno "cru" do gerador
   (getBaseHeight), sem as crateras e as ravinas, que vêm depois e a estrada atravessa por cima;
2. cada medida vira a mediana das 5 em volta: some o vale estreito, de até 32 blocos (vira
   ponte), e o morrote estreito (vira corte);
3. o perfil é a média das medianas em ±32 blocos, com mais peso no meio;
4. perto de cada ponta, soma-se a diferença até a altura do povoado, sumindo em 40 blocos. Todas
   as estradas chegam no povoado na mesma altura;
5. a subida nunca passa de 1 bloco a cada 3 andados. Onde o terreno é mais íngreme, a estrada corta
   o morro ou passa de ponte.

Esse é o greide BASE (o chão e os povoados). Desde 07/10/2026 (o ajuste do dono antes do M4A2: o trilho sem lombada), o greide
FINAL, que a Estrada e todo o resto leem (`Greide.altura`), tem também as COTAS das passagens de nível: na passagem, quem manda
é o trilho (a subida de 1 em 40), e a rodovia vai até ele. Cada cota é um trecho plano no bloco inteiro do asfalto, sem laje, na
altura que o perfil do trilho escolheu; fora dele, a rodovia fica a até 1 em 4 de distância da cota (o cone, `RAMPA_DA_PASSAGEM`)
e volta ao greide base a até 48 blocos (`ALCANCE_DA_RAMPA`); ela sobe ou desce no máximo 3 blocos (`AJUSTE_NA_PASSAGEM`) no
trecho plano. A subida máxima de 1 em 3 continua valendo. Medido (07/10/2026, 146 passagens de teste): o ajuste em média 1,67 e
no máximo 2,91 blocos, a maior subida 0,25 por bloco, nenhum degrau. Desde a revisão de 08/10/2026, o greide final tem também os
TRECHOS FIXOS: debaixo do viaduto do trilho (POR_CIMA) e em cima do trilho que passa por baixo (POR_BAIXO), a rodovia fica como o
trilho a mediu, e nenhuma cota encosta ali (a rampa de outra passagem apertava o vão e virava a ponte em aterro). A conta é a
`Greide.Montagem`: as exigências dos trilhos (os fixos e as cotas) entram uma a uma, trilho a trilho pela prioridade; e duas cotas
só se comparam (o cone) se as regiões delas se encostam. O dono das exigências é o perfil do trilho, que lê o greide base e o
perfil dos trilhos de mais prioridade (sem ciclo; nunca o greide final), e se liga ao greide ao nascer, antes de qualquer chunk
(`ligarCotas` recusa ligar depois de alguém ler a rodovia: a crítica 3.2). Como funciona, em [[10-a-ferrovia]], "A cota do
trilho" e "Dois trilhos na mesma rodovia".

O chão cru sai da semente e da posição. Por isso o greide de um ponto é o mesmo, seja qual for o
chunk gerado primeiro (e as cotas também: o perfil do trilho é conta pura).

### A construção, chunk a chunk (Estrada)
A feature roda uma vez em cada chunk, no último passo da geração (TOP_LAYER_MODIFICATION), depois
das árvores, das crateras e dos lagos. Ela só mexe nas colunas do próprio chunk; o braço do poste
pode passar 2 blocos para o vizinho. Em cada coluna, olha a rodovia mais perto e a altura do
asfalto ali:

| faixa | distância do meio da pista | o que é |
|---|---|---|
| pista | até 3,5 (7 blocos) | o asfalto do bioma, a faixa amarela tracejada no meio e a laje quando o greide está no meio bloco |
| acostamento | de 3,5 a 4,5 | o chão do bioma (não há calçada); na ponte, concreto com mureta quebrada |
| talude | de 4,5 a 12,5 | a rampa de 45°, descendo do aterro ou subindo para o morro |

- **Por baixo do asfalto:**
  - com até 4 blocos de vão até o chão, ATERRO;
  - com mais, PONTE: o tabuleiro de concreto e um par de pilares a cada 16 blocos, a 2,5 do meio,
    descendo até o chão.
- **Por cima:** sai tudo o que estiver acima do asfalto (o morro, as árvores, os arbustos), menos o
  que a própria estrada pôs. Se a estrada corta um tronco, o resto da árvore cai junto (até 64
  troncos encostados): o galho de fora do corte não fica voando.
- **Trecho destruído:** a pista some e sobra o aterro com entulho. Na ponte, sobra o vão e os
  pilares, mais baixos.
- **Os postes:** um a cada 36 blocos, alternando o lado, no acostamento, longe dos povoados. 35%
  inteiros (6 blocos, o alto dobrando no cotovelo para o braço de 2, e a luminária apagada pendurada
  na ponta dele), 25% um toco de 1 a 3 (o de cima com as lascas), 20% caídos ao longo da estrada (no
  chão, só em chão firme, com o pé encostado no toco) e 20% sumidos. As peças de cada um saem da conta
  (`PostesDeLuz.pecas`, com as juntas do poste; a Estrada só escreve). Desde 07/10/2026, 1 em cada 10 inteiros é **batido**
  (3,5% dos postes; ~0,9 por km de rodovia; proposta do agente, para o pedido do dono "veículos batidos
  nos postes"): o toco de 1 ou 2 e o poste dobrado para fora da pista (o poste torto, meia ou forte), sem
  a luminária; o carro que bateu é do mod dos carros ([[09-os-carros]], NoPoste).
  - A regra (a estação, o lado, a coluna e o estado) é conta pura, num lugar só: `PostesDeLuz`. A Estrada
    (o mundo: a coluna é do chunk e do trecho, o chão é firme), a Sinalizacao (o mobiliário desvia dos
    postes) e os carros perguntam a ela.
  - O poste só nasce em chão firme, e a laje da calçada não é firme por cima. Só o batido força a base:
    a laje debaixo dele vira concreto (a sapata, como a do semáforo).
  - Desde o M4A1a (07/10/2026), o poste a menos de meia largura + 2,5 (6) do eixo de um trilho, ou em cima da cancela
    da passagem de nível, não nasce (`PassagensDaRodovia.apagaPoste`, só geometria: [[10-a-ferrovia]]).
  - **A rede da rodovia** (desde 17/10/2026, a atualização de variação, a frente 1E; o pedido do dono: "de metal nas grandes cidades e de
    madeira nas pequenas, com fiação visível, e desgaste"): na RODOVIA, o poste é o do regime do pedaço (`RedeDaRodovia`): o de metal de
    hoje com o isolador no alto e os 2 fios perto das metrópoles (a ILUMINADA), o de madeira com a cruzeta e os 3 ou 4 fios perto das vilas e
    em 45% do meio (a MADEIRA), a madeira sem fio (15% do meio) e nenhum (40% do meio); de um lado só por pedaço, nas mesmas estações (a
    madeira só nas pares), o mesmo dado 31 de cada poste com os cortes do regime (o torto, o inclinado e o sem cruzeta no fim do
    `PostesDeLuz.Estado`), e os FIOS desenhados no cliente (`FichaDosFios`, `FiosBlockEntity`, `FiosRenderer`). As RUAS e as AVENIDAS não
    mudam (o `PostesDeLuzTest`). O poste num bloqueio militar ou no alcance de um sítio não nasce (`RedeDaRodovia.apagaNoMundo`). Como
    funciona, as medidas e as provas: [[18-a-energia]].
- **Depois das estradas e dos prédios,** os ganchos de `Estrada.DEPOIS`: outro mod constrói no mesmo
  chunk, sempre nesta ordem (desde o M4a, os carros abandonados: [[09-os-carros]]).
- **A rotatória do centro da metrópole** (desde 07/10/2026, `ObrasDaRotatoria`): logo depois do chão do terminal e antes das
  ruas, as colunas da rotatória saem da lista das ruas (a avenida e os postes dela não entram ali) e são feitas pelo plano de
  cada coluna (Rotatoria); ver "A rotatória do centro", abaixo.
- **A ordem no chunk** (desde o M4A1a, plano §3.5): Terraplenagem → as rodovias → os TRILHOS (`Trilhos`: a via, as
  obras e a passagem de nível com o mastro da cancela; [[10-a-ferrovia]]) → os postes (pulam o trilho e a cancela) →
  Construcao → Mobiliario → o METRÔ (desde o M4A1c: `ObrasDoMetro`, [[11-o-metro]]) → DEPOIS (os carros). O trilho nunca mexe na faixa de uma rodovia, a não ser na passagem dela;
  o mastro da cancela (a cancela, o sinal e a cruz) conta no `daEstrada`: o chão e o corte não o tratam como chão.
  Desde o M4A1d (07/10/2026, [[12-os-aeroportos]]): o chão do aeroporto logo depois da Terraplenagem (o chão em H, o
  pavimento, as pinturas, as dunas e as crateras) e a mobília dele (a cerca, os mastros, as luzes, as birutas, os
  equipamentos) depois dos postes e antes da Construcao. Desde a terraplenagem do terminal de carga (07/10/2026,
  [[10-a-ferrovia]]): o chão do terminal logo depois do chão do aeroporto (ChaoDoTerminal: o núcleo em H − 1, onde ficam os
  lotes e as ruas do terminal, e o talude de 45° de volta ao chão cru), antes das ruas; para isso as colunas das rodovias
  (a conta pura) saem antes de qualquer bloco. O talude do terminal nunca entra na faixa de uma rua de fora (no talude dela,
  vem antes e a rampa da Estrada se assenta em cima) nem no miolo da cidade (até raio + 8), e morre nas duas (a revisão de
  07/10/2026): perto do miolo, encontra o chão que fica; perto de uma rua de fora, fica no cone de 45° do asfalto dela e nunca
  acorda a rampa num pedaço e a deixa dormindo no vizinho, onde a Estrada faz a ponte (o chão a mais de VAO_DA_PONTE + 1 abaixo).

### O asfalto de cada bioma (Piso, tags piso_*)
| bioma | asfalto | acostamento e talude | aterro | coberto por |
|---|---|---|---|---|
| Deserto Queimado | arenoso (levemente amarelado) e, em manchas, rachado | areia queimada | areia queimada | areia queimada, com montes |
| Ermo de Pedra | empoeirado (cinza apagado) e, em manchas, rachado | cascalho | rocha destruída | cascalho, com pedregulho |
| Leito Seco | rachado e comum | lama seca | lama seca | lama seca |
| Floresta Morta | rachado e comum | terra grossa | terra | terra grossa, com arbustos mortos |

### O estrago (Desgaste)
| estrago | como | quanto |
|---|---|---|
| trecho destruído | em cada 80 blocos, um pedaço sem asfalto | 30% de chance, de 5 a 23 blocos |
| trecho coberto | em cada 56 blocos, o bioma cobre parte da pista | 25% de chance, até 3/4 da pista no meio do pedaço |
| buraco | manchas de 1 a 3 blocos | cerca de 3% da pista |
| borda esfarelada | a última fileira de cada lado vira chão | cerca de 20% dela |
| faixa apagada | a faixa é tracejada (6 pintados, 6 não) | 30% dos traços sumiram |

- Perto dos povoados (80 blocos), a estrada fica inteira.
- Tudo sai da semente e da posição: o mesmo mundo dá sempre o mesmo estrago.
- ⚑ **As chances são proposta do agente.**

### Os blocos (BlocosRuinas, texturas em lab/gera_texturas.py)
Todos são duros como pedra e pedem picareta:
- **asfalto**: o comum, o rachado, o arenoso e o empoeirado;
- **asfalto com faixa**: gira para seguir a estrada (eixo X ou Z);
- **as quatro lajes de asfalto**: cada laje dupla vira duas ao quebrar;
- **concreto e concreto rachado**: as pontes;
- **poste**: um cano de 4 pixels, em pé ou deitado; as **peças do poste** (07/10/2026: o cotovelo, a ponta e a
  abraçadeira do braço, a ponta partida, o toco, o pé do caído e a cruz) unem o cano, ver "As juntas do poste";
- **luminária apagada**: sem energia no ermo; presa no teto (a de sempre), pendurada no braço (com o
  pescoço até a abraçadeira) ou sentada no alto do poste (a da praça).

### As vilas (PlantaDaVila, M3b)
A planta de cada vila é feita uma vez e guardada (Rodovias.planta; desde a B1 da rota nova, 28/11/2026, num LRU por bytes: a planta que sai
volta refeita, igual em valor e com ruas NOVAS, então nenhuma conta compara ruas de planta pela referência, só pela semente; o doc 05, "A
memória dos testes e os guardados por bytes"):
- **As ruas** formam uma grade dentro do círculo da vila, alinhada ao mundo: a cruz principal pelo
  centro e ruas paralelas a cada 32 a 40 blocos (sorteado), algumas mais curtas. Cada trecho entre
  duas esquinas é uma rua de 5 blocos de asfalto e 2 de calçada de cada lado, meio bloco acima da
  pista (o meio-fio), com postes a cada 20 blocos. A rua usa a mesma construção da rodovia (Estrada),
  com outro corte.
- **A altura das esquinas** sai do chão de cada uma e é combinada com as vizinhas para nenhuma rua
  subir mais que 1 bloco a cada 3. O centro fica na altura da vila, a mesma das rodovias que chegam
  nele. A rua vai em linha reta entre as duas esquinas.
- **A praça** é um quadrado de 19 blocos de calçada no centro, onde as rodovias chegam.
- **Os lotes** se enfileiram dos dois lados de cada rua, com 8 a 13 blocos de frente e 8 a 12 de
  fundo, a partir do 6º bloco do meio da rua (sobra 1 de quintal). As esquinas ficam com as ruas
  norte-sul. Nenhum lote sai do círculo, encosta na praça, na faixa de uma rua ou numa rodovia.
- **Os prédios:** mais perto do centro, mais lotes ocupados e mais sobrados; na borda, casas, muros
  e lotes vazios.

| tipo | andares | como é |
|---|---|---|
| casa | 1 ou 2 | paredes do estilo, janelas de 1 bloco a cada 3, a porta na fachada |
| sobrado | 2 a 4 | pilares de concreto a cada 4 blocos, janelas largas e mais altas |
| esqueleto | 2 a 5 | só a estrutura de concreto: pilares e lajes |
| muro | — | o muro baixo, com falhas, e entulho dentro |

- **O estilo** sai do bioma no centro da vila (Piso.estilos), sorteado prédio a prédio. ⚑ Proposta
  do agente:

| bioma | reboco | tijolo queimado | concreto | madeira morta |
|---|---|---|---|---|
| Deserto Queimado | 50 | 15 | 30 | 5 |
| Ermo de Pedra | 25 | 25 | 45 | 5 |
| Leito Seco | 35 | 35 | 20 | 10 |
| Floresta Morta | 20 | 30 | 15 | 35 |

- **O quanto sobrou** (o estado, de 0 a 1): cada vila sorteia um estado entre 0,35 e 0,8, e cada
  prédio varia ±0,3 em volta dele; 12% sobram quase inteiros, com telhado.
- **As explosões:** 2 + raio/40 esferas de raio 7 a 16, soltas pela vila.

### A vocação da vila (PlantaDaVila.Vocacao; a decoração parte 3, a frente 1R, 18/10/2026)
A pendência da variação que o dono aprovou em 17/10/2026 (o kit da vila, o plano da variação em docs/design/estudos/variacao/plano.md, §6.3 C; a lista da
decoração parte 3, §1): antes, toda vila sorteava os estabelecimentos grandes na mesma ordem e com as mesmas chances (a igreja, o mercado,
a escola...), e o mesmo kit aparecia 1,13 vez por caminhada de 10 km. Agora cada vila tem uma VOCAÇÃO (⚑ os números são proposta do
agente):

| vocação | a ordem (o primeiro é o marco dela) |
|---|---|
| a da estrada | o mercado, a delegacia, a escola, a igreja, os bombeiros, o galpão, o hospital, o shopping |
| a da igreja | a igreja, o mercado, a escola, a delegacia, o hospital, o galpão, os bombeiros, o shopping |
| a da feira | o mercado, o shopping, a igreja, a escola, o galpão, a delegacia, o hospital, os bombeiros |
| a da escola | a escola, o mercado, a igreja, o hospital, a delegacia, o shopping, os bombeiros, o galpão |

- **A ordem de cada vila:** a vocação sorteada (`SAL_VOCACAO`, os canais 2060 a 2063); depois do primeiro, os vizinhos da lista trocam
  de lugar dois a dois (40% cada par); as chances de cada lugar são da vocação (o primeiro, 95%; o mercado fica em 90% das vilas, como
  antes, por causa das caçambas). Quantos: os de sempre (1 + raio/45, até os quarteirões livres acabarem). Os escolhidos pegam os
  quarteirões na ordem de antes (a igreja primeiro, o mais perto do centro; o galpão e os bombeiros, os de fora): cada tipo fica no lugar
  de sempre, só o conjunto muda (com a ordem da vocação também nos quarteirões, o medidor viu a forma da igreja e a silhueta do galpão
  se repetirem mais). O resto da planta é o de antes: as ruas, os lotes, as explosões, o comércio.
- **Nenhuma vila com o kit da vizinha:** o kit planejado (`kitPlanejado()`: os estabelecimentos sem a planta) de cada vila é comparado
  com o das vilas das 8 células em volta que mandam nela (a prioridade pela semente); se for igual a algum, ela tenta a próxima vocação,
  até 8 vezes (`tentativa()`, guardada por mundo: a conta das vizinhas é recursiva, cada vila uma vez).
- **A regra de antes** (`RegraDaParte3.naRegraDeAntes`, e o mundo `semParte3()` do Rodovias): a ordem e as chances fixas de antes, o mesmo
  sorteio; só para as provas (o hash de antes das vilas e dos 300 desenhos sai o de antes; o PlantaDaVilaTest mostra que só os quarteirões
  do kit mudam).
- **O /dd:** `/dd cidade ir vocacao INDICE VISTA DIST ALT` (a vila, a vocação, a tentativa e o kit dela, no chat; `vocacao_estrada`,
  `vocacao_igreja`, `vocacao_feira` ou `vocacao_escola` só as daquela vocação: o roteiro `d3-cidade.txt` pega três diferentes, a revisão
  de 18/10/2026; o `orelhao_fileira`, a fileira de dois) e a contagem por vocação no `/dd cidade contar` ([[05-ferramentas-de-teste]]).

### As ruínas soltas (PlantaDaRuina, M3b)
Em cada ruína do mapa, de 1 a 3 prédios bem destruídos (estado de 0,1 a 0,5): casa, esqueleto ou
muro, de 7 a 12 blocos de lado, na altura do chão do seu centro, sem se encostar e longe das
rodovias. Mais 1 ou 2 explosões que espalham entulho em volta: "pedaços destruídos que o jogador
nem reconhece" (o dono).

**O declive de cada prédio (a B2 dos ajustes da Alpha, 22/11/2026).** "Duas casas sozinhas geradas na beira de uma montanha" (o dono,
o print `2-vila-na-montanha` em `docs/design/estudos/alpha-jogavel/ajustes-22-11/`): o prédio ia para o primeiro lugar livre do disco,
com o piso no chão cru do meio do lote, e a Construcao assenta qualquer piso (a fundação à mostra, o morro tirado acima dele). No
espigão do print (no relevo do main), uma casa num pedestal de 8 com um entalhe de 25, e outra com um paredão de 15 e a fundação
pendurada de 24. Agora:
- depois do `livre` de cada tentativa, o `assento` mede o chão cru nos cantos das células de 4 do gerador
  (`QuedasDoMundo.CELULA_DO_GERADOR`) que limitam as colunas do lote com 1 bloco de folga, cada canto uma vez por ruína, os 4 de fora
  primeiro. Só os cantos que limitam alguma coluna: a coluna num múltiplo de 4 é ela mesma um canto, e a fileira seguinte não entra
  (desde a revisão da junção 30, 22/11/2026: a conta de antes media uma fileira a mais em +x e +z, a até 5 blocos do lote);
- o lugar vale se nenhum canto fica a mais de `DECLIVE` (4, o do assento das quedas de avião) do piso: pela lição
  [[../aprendizados/o-canto-da-celula-e-o-teto-da-coluna]], o corte e o aterro de CADA coluna do lote e da folga ficam até 4;
- o piso é o de antes (o chão do meio do lote) quando cabe; senão, o meio entre o canto mais alto e o mais baixo; se os cantos variam
  mais que 8, nenhum piso cabe e o prédio tenta outro lugar;
- o prédio que o declive recusou ganha mais tentativas (`TENTATIVAS_NO_MORRO`, 16 em vez de 8; as 8 primeiras com os sorteios de
  antes). ⚑ Proposta do agente: só ele; o que só esbarra no `livre` fica com as 8 de antes. Assim, onde nenhum canto fica a mais de 4
  do piso de antes (o chão plano; o chão de ondas dos mundos das digitais, que varia até ~2 nos cantos), nada é recusado, o piso fica o
  de antes e a planta sai idêntica à de antes, bit a bit ([[../aprendizados/a-regra-de-lugar-compensa-so-quem-ela-recusa]]). Onde o
  piso de antes não cabe, ele muda mesmo sem recusa (o meio do intervalo);
- a ruína que fica sem prédio guarda só o entulho das explosões (elas não dependem dos prédios).

Não mudaram: o `Povoado` da ruína (e os 8 leitores do `ruinaDaCelula`), o estabelecimento solto (os 4 cantos a até 5 do piso) e as
vilas (o lote pega o piso da rua da frente). A regra de antes fica no `deAntes`, só para as provas do `PlantaDaRuinaTest`.

### O prédio desenhado inteiro (Arquiteto, Volume, Peca; M3c1)
O pedido do dono (06/10/2026): prédios que pareçam completos, com escada interna, restos de vidro e de
blocos dentro, e variações de verdade, sem "Ctrl+C / Ctrl+V". Cada prédio é desenhado inteiro, peça
por peça (um Volume de Peca), uma vez só, e guardado (Rodovias.volume). O desenho sai com a frente
para o norte e gira para a rua do lote; tudo sai da semente do prédio.

| tipo | o que sorteia |
|---|---|
| casa | o quintal (1 a 3 blocos na frente); telhado de duas águas com telha (60%, a cumeeira em X ou em Z) ou laje com mureta; janelas simples, duplas ou altas; porta de 1 ou 2; rodapé de pedra; varanda com postes; chaminé; ar-condicionado na parede; uma parede por dentro; muro, grade com portão ou nada; com 2 andares, a escada |
| sobrado | pilares a cada 3 ou 4; faixa de concreto nas lajes; janelas em faixa, em pares ou simples; sacadas com grade; loja no térreo (vitrine); ar-condicionado na fachada; escada em zigue-zague até a laje, com a casinha da escada; caixa d'água, ar-condicionado e antena em cima; a parede entre os apartamentos |
| esqueleto | pilares em grade (também por dentro), lajes com buracos, paredes de tijolo começadas, vergalhões para fora, escada; sempre de concreto |
| muro | o contorno baixo com falhas, o piso, entulho e, às vezes, a chaminé de pé |
| praça | calçada com placas quebradas, o monumento, bancos, canteiros com árvore morta e postes |

**O estrago**, depois do desenho:
1. o alto cai, com a borda irregular: no prédio comum, quando o estado está abaixo de 0,6; no prédio
   de andares, pelo sorteio dele (ver "O estrago do prédio de andares", abaixo). Ali o concreto cai:
   na laje com viga, fica a viga de aço; no pilar, a coluna de aço;
2. as explosões da planta arrancam pedaços (no miolo, até o aço);
3. buracos nas paredes e nas lajes, paredes gastas, vergalhões para fora no alto dos pilares
   cortados;
4. **desabar:** o que ficou sem ligação com o chão cai, e um terço vira entulho no andar de baixo
   ([[../aprendizados/o-que-ficou-solto-desaba]]);
5. entulho em montes pelos pisos (raio 1 ou 2, mais alto no meio, lajes na borda) e uns pedaços
   soltos, mais no prédio mais destruído (nunca na escada). ⛑ Até o M3c2, espalhado por igual, ele
   virava um campo de cubos soltos no salão grande do shopping.

**O vidro** de cada janela é sorteado: inteiro e sujo (mais no prédio inteiro), quebrado ou vazio.

**O estrago do prédio de andares** (torre, edifício e esqueleto de 4 andares ou mais; Arquiteto.estrago,
ajuste do dono no M3c3, 06/10/2026). O pedido: o aço não pode aparecer em todas as torres nem só no
alto, um índice de destruição de 0 a 1 para cada prédio, e de vez em quando um prédio "que metade
dele caiu". O índice de destruição é 1 − estado (o estado é sorteado para cada prédio em volta do da
cidade). Os números são proposta do agente:

| o quê | a chance | como fica |
|---|---|---|
| o alto cai | 1,1 × índice − 0,1, até 75% | acima do corte, o aço por 4 a 14 blocos; dali para cima, nada |
| feridas | 0,3 + 2,2 × índice, em média | de 1 a 3 andares de uma fachada, num andar qualquer, perdem o concreto até 2 a 6 blocos para dentro (às vezes dobrando a quina): ficam as vigas e as colunas de aço, e os andares de cima seguem presos nelas |
| desabamento de um lado (6 andares ou mais) | 0,16 × índice − 0,01, até 15% | de 30% a 65% do prédio, do lado da frente (60%) ou de um dos lados, cai a partir de um andar dos 70% de baixo, com a quebra inclinada (0,5 a 2,5 andares) e irregular; o aço fica para fora na borda que ficou, há entulho em cima do toco, e o monte de entulho no pé sai do lote e entra na calçada e na rua |

O sorteio é do prédio (não do desenho), e por isso a Construcao refaz o mesmo e põe a parte do monte
que fica fora do lote (monteNaRua): na calçada e na rua, em cima do chão firme perto do nível do pé
do prédio, nunca dentro de outro lote. A altura do monte (até 2 a 5 blocos, num raio de 4 a 10) é a
mesma conta dos dois lados (Desabamento.monte): o monte sai inteiro, gere-se primeiro o chunk que for.

### Os estabelecimentos (Estabelecimentos; M3c2)
O pedido do dono (06/10/2026): "estruturas que realmente lembrem estabelecimentos da vida real,
postos de gasolina, lojas de conveniência, mercados, hospitais, delegacias, escolas, shoppings e
outras construções que fazem parte da sociedade", diferentes das casas na largura, no tamanho e no
material. O Arquiteto desenha cada um com a cara do que era; tudo sai da semente do prédio (os
tamanhos, as cores, o que tem e o que não tem). A igreja, os bombeiros e o galpão são proposta do
agente.

| tipo | a cara dele |
|---|---|
| loja de rua | no lote de casa, até a calçada: uma ou duas frentes de loja (vitrine com a porta, porta de aço fechada ou meio aberta, ou arrombada), a faixa de painel colorido, às vezes o toldo listrado e o letreiro da etiqueta; com 2 andares, a casa de cima, com a escada |
| farmácia | a mesma loja, com a faixa verde ou branca, a cruz verde na faixa e outra para fora, na quina; às vezes a cruz verde grande na fachada de cima |
| loja de conveniência | a frente toda de vidro, a faixa e o letreiro |
| posto | (desde 17/10/2026, oito arranjos: "Os arranjos do posto", abaixo; este é o CLASSICO) o pátio de asfalto; a cobertura (a laje fina sobre os pilares, com a faixa funda nas duas cores da bandeira e o letreiro da bomba); as ilhas de concreto, cada uma com o pilar e as bombas nas pontas (algumas levaram); a loja de conveniência no fundo; às vezes a oficina aberta, com os pneus; o totem com o letreiro na beira da estrada |
| mercado | a caixa grande de 5 ou 6 de pé-direito, com colunas por dentro; a frente de vidro, a entrada larga, a faixa da bandeira até a mureta com os letreiros do carrinho; a marquise; a doca de carga com a porta de aço; o estoque; o estacionamento com as vagas e os postes; desde o ajuste do M4A1 (07/10/2026), os pallets (ver abaixo) |
| hospital | 3 a 5 andares de estrutura aparente, janelas em fita (vidro sujo ou fumê); a marquise das ambulâncias com o letreiro; a cruz vermelha num quadrado branco na fachada; o corredor de ponta a ponta com os quartos; a escada até a laje; o heliponto pintado |
| delegacia | a faixa azul e a mureta branca, a porta com a marquise e a estrela; grades nas janelas do térreo; as celas no fundo; o mastro com a bandeira; o pátio murado com alambrado em cima e o portão de aço |
| escola | as salas em fila, com as janelas grandes e a faixa colorida em cada andar; a galeria aberta no fundo (pilares e guarda-corpo); o letreiro do livro; a grade da frente e o mastro; atrás, a quadra com as faixas, as traves e o alambrado, às vezes coberta |
| shopping | o vidro fumê no meio da fachada e os lados revestidos de painel em duas cores; a marquise com os letreiros; por dentro, o átrio vazado com o guarda-corpo (em cima dele, só a armação de aço) e as lojas dos dois lados, com a vitrine ou a porta de aço e a faixa do nome; a escada até a laje; o estacionamento |
| igreja | a nave alta de duas águas, as pilastras e as janelas compridas, a rosácea; a torre com os vãos do sino, o sino e a cruz (na frente ou do lado); o altar e a cruz na parede do fundo; a grade em volta |
| bombeiros | a garagem com 2 ou 3 portas largas, a faixa vermelha com a chama, o escritório; o alojamento em cima, com a escada; a torre de treino |
| galpão | a parede baixa e a chapa ondulada até o alto, os pilares, o telhado de chapa sobre as treliças de aço, o portão grande; às vezes o mezanino com a escada; tambores e pneus |

- **O material** não segue sempre a vila: o hospital é de reboco (branco) ou de concreto; o mercado,
  o shopping, o posto e a conveniência, de reboco ou concreto; o galpão, de concreto; a delegacia e
  os bombeiros, de reboco, concreto ou tijolo; a escola, de tijolo, reboco ou concreto. A igreja e a
  loja de rua seguem a vila (na floresta, há capela de madeira).
- **O estrago** é o dos prédios, com duas diferenças: o estabelecimento de 1 andar não perde o alto
  (sumiriam a cobertura do posto e a faixa do mercado): perde pedaços do teto, em manchas, mais
  quanto pior o estado, e as vigas ficam; e o painel cai aos pedaços. A bomba que perdeu uma metade
  sai inteira (consertarBombas).
- **As peças com direção** (o letreiro, o toldo, a bomba, a bandeira, a porta de aço, o alambrado, o
  vidro fumê, as faixas e o cano) guardam a direção no rumo da célula do Volume, que gira junto com
  o prédio.
- **Os pallets do mercado** (o ajuste do M4A1, 07/10/2026; o dono: "nas áreas de terminais de trem – e, em menor escala, nos
  mercados das cidades – as paleteiras e os blocos de pallet"): no fim do desenho, com o sorteio próprio (Logistica, pela
  semente do prédio: o resto do desenho não muda), de 0 a 2 grupos pequenos no estoque do fundo (longe da porta de carga e da
  porta do estoque, que ficam livres), às vezes um no pátio de concreto do lado de fora da porta de carga (40%, nas pontas) e no
  canto do estacionamento junto da fachada (20%). O bloco, as formas e os do terminal de carga estão em [[10-a-ferrovia]] ("Os
  pallets e as paleteiras"); a paleteira (o veículo do mod Carros) fica em 45% dos mercados, quase sempre ao lado de um pallet
  ([[09-os-carros]], "As paleteiras no mundo"). Os carros das vagas e a paleteira leem o desenho e fogem dos pallets. A decoração
  de dentro, mais a fundo, fica para a atualização dos props. Medido (LogisticaTest, 07/10/2026): em 300 mercados sorteados, 2,1
  pallets por mercado (244 com algum; no armazém do terminal, 17,4), nenhum na frente da porta de carga nem numa vaga; a paleteira
  em 26 de 60 mercados das metrópoles do PaleteirasTest.

### Os arranjos do posto (Estabelecimentos.Arranjo; a atualização de variação, frente 2P, 17/10/2026)
O pedido do dono (16/10/2026, a atualização de variação): "nunca ver a mesma situação, cidade ou estrutura duas vezes andando mais de 10
km", e a "operação de pente fino". O estudo da repetição (`docs/design/estudos/variacao/estudo-repeticao.md`, §4) achou o posto o repetidor nº 1:
4 caras (a loja de um lado ou do outro, com ou sem a oficina), o mesmo arranjo 2,23 vezes por caminhada de 10 km. Desde 17/10/2026 são
**oito arranjos** (⚑ os arranjos, as medidas e as chances são proposta do agente; a palavra final é a foto):

| arranjo | a cara | o peso |
|---|---|---|
| `CLASSICO` | o de antes, sorteio a sorteio: a cobertura na frente, a loja no fundo de um lado, às vezes a oficina do outro | 16 |
| `DE_LADO` | a cobertura funda, da frente para o fundo, de um lado; a loja no fundo do outro; o totem na frente da loja | 12 |
| `LOJA_NA_FRENTE` | a loja na beira, de frente para a pista, e a cobertura do lado; no fundo, o pátio de terra com os tambores e os pneus | 12 |
| `DUAS_COBERTURAS` | duas coberturas pequenas na frente, o totem no vão entre elas; a loja no fundo | 12 |
| `CAMINHONEIRO` | a cobertura alta (o teto no 7) com as ilhas largas das carretas; o pátio de asfalto com as faixas apagadas; o restaurante comprido e baixo no fundo; o totem alto | 12 |
| `PEQUENO` | uma ilha só (a bomba que ficou sempre fica) debaixo da cobertura curta; a casinha do frentista; o chão de terra; às vezes sem muro | 12 |
| `INTEGRADO` | a cobertura colada na frente da loja: um teto só da beira até a vitrine | 12 |
| `SOBRADO` | a cobertura na frente; a loja de dois andares (a casa do dono em cima, com as janelas e a escada encostada na parede cheia do fundo); às vezes a oficina | 12 |

- **O que não muda:** o lugar, o lote (18 a 26 × 16 a 20) e a frente de cada posto (a `PlantaDaRodovia` e o estabelecimento solto das
  ruínas são os de antes). Só o desenho.
- **O sorteio:** o arranjo sai da semente do prédio com o `SAL_ARRANJO_DO_POSTO` (`0x9057_0A22_A410_2040L`, o canal 2040; o plano da variação,
  §9.4: 2040 a 2059), fora do sorteio do desenho; os novos saem desenhados com a loja à esquerda e, em metade, no espelho
  (`Estabelecimentos.espelhado`: o leste e o oeste trocam nos rumos, nas escadas e nas telhas). O lote menor que 18 × 16 (só nos testes
  sintéticos) fica no `CLASSICO`. Cada cobertura guarda pelo menos uma bomba.
- **A regra de antes** (`Estabelecimentos.naRegraDeAntes`, só as provas: um ThreadLocal): todo posto no `CLASSICO`, o desenho de antes. Quem
  chama esquece os guardados que dependem do desenho do posto (os carros das bombas e as pilhas de pneus do mod Carros).
- **Quem lê o desenho do posto:** o mod Carros (os carros nas bombas, `Vagas.bombas`: a bomba em cima da ilha de concreto; as pilhas de pneus
  do pátio, `JuntoDosCarros.doPosto`) e a decoração (a loja vira a VENDINHA, a oficina a OFICINA: `Comodos.comOficina`). Os arranjos novos usam
  as mesmas peças (nenhuma peça nem bloco novo), e os três leem cada um como leem o clássico.
- **Para o medidor e as câmeras:** `Estabelecimentos.arranjoDoPosto(Predio)` (público) e o `/dd variedade posto ARRANJO ...`
  ([[05-ferramentas-de-teste]], "O medidor de repetição"); o roteiro `variacao-pente-fino.txt` no mundo `teste_var_pente_fino`.

### Onde ficam os estabelecimentos (M3c2)
- **Na vila (PlantaDaVila):** os grandes ocupam um quarteirão inteiro, o miolo entre as quatro ruas
  (menos o recuo), de frente para a rua que existe mais perto do centro. Ficam fora o quarteirão que
  sai do círculo, o que uma rodovia corta e o de morro (o chão a mais de 6 blocos do piso). O do canto
  da praça perde a faixa dela, fica de frente para a outra rua principal e só vale se a faixa de chão
  que sobra for plana. Quantos: 1 + raio/45, sorteados em ordem, cada um com a sua chance: igreja
  80%, mercado 90%, escola 85%, delegacia 60%, hospital 45% (vila de raio 100 ou mais), shopping 25%
  (raio 120 ou mais), bombeiros 35%, galpão 40%. Os primeiros pegam os quarteirões de dentro (a escola
  e o shopping, um com 22 de fundo; o mercado, 19); o galpão e os bombeiros, os de fora.
- **Nos lotes de casa:** as lojas de rua, as farmácias e as conveniências. Viram comércio 45% dos
  lotes construídos na cruz das ruas principais (até 0,7 do raio), 22% perto do centro (até 0,45) e 6%
  no resto: loja de rua 62%, conveniência 18%, farmácia 20%.
- **Na beira da rodovia (PlantaDaRodovia):** os postos. Em cada ponta que chega numa vila ou
  metrópole, metade de chance de um posto logo antes da entrada (de 35 a 125 blocos depois da
  borda); no caminho, um terço de chance a cada 1.600 blocos. De frente para a pista, com o pátio a 5
  blocos do meio dela, na altura do asfalto. Fica fora onde a pista sobe (mais de 2 blocos em 24),
  onde o chão foge mais de 3 blocos do asfalto, onde a estrada sumiu ali perto, perto de outra
  rodovia, de vila, de ruína ou de vulcão. Desde o M4A1a (07/10/2026), também no corredor de um trilho (até
  `Trilho.folga()`, 22 na linha: `CorredorDoTrilho`, [[10-a-ferrovia]]); os prédios das ruínas soltas, idem. As vilas e
  as metrópoles não mudam: o pátio do trem fica fora da cidade.
- **Soltos no meio do nada (PlantaDaRuina):** 18% dos lugares de ruína têm um estabelecimento
  sozinho, mais inteiro (estado de 0,45 a 0,95), "como se realmente tudo em volta fosse completamente
  evaporado e só sobrassem elas" (o dono). O sorteio: conveniência 14, posto 12, mercado 12, hospital
  10, escola 10, galpão 10, delegacia 9, igreja 8, shopping 7, bombeiros 6, farmácia 4. Precisa de chão
  plano (os cantos a até 5 blocos do piso) e de distância das rodovias; senão, fica a ruína de sempre.

### As metrópoles (PlantaDaMetropole, PrediosDaMetropole; M3c3)
O pedido do dono (04/10/2026): "raramente, colocar metrópoles, cidades grandes"; o roteiro do M3 pôs
nelas os "prédios altos e quebrados". O resto é proposta do agente. A planta é a da vila em escala
maior (conta pura, feita uma vez por metrópole e guardada):
- **As ruas em grade**, com quarteirões de 46 a 57 blocos. A cruz do centro e cada terceira linha são
  AVENIDAS (ver abaixo); as outras, ruas como as da vila. As linhas vão quase até a borda do círculo
  (85% a 100% da corda). As esquinas são combinadas como na vila, com a subida máxima mais suave: 1
  bloco a cada 12 andados (INCLINACAO; a da vila e a da rodovia é 1 a cada 3). O centro fica na
  altura da metrópole.
- **As rodovias que chegam** terminam na primeira rua da grade, vindo de fora (o encontro): o resto
  delas, até o centro, não é construído (Rodovias.faixaConstruida, que a Estrada e o mapa da planta
  consultam). As duas esquinas da rua do encontro ficam presas na altura da rodovia ali, e as
  outras se combinam com elas; o perfil da rodovia não depende da planta, e por isso o encontro não
  tem degrau, gere-se primeiro o chunk que for. Desde o M4A1d, a metrópole com aeroporto recebe mais uma, o acesso do
  aeroporto (a última da lista, `Rodovias.rodoviasDaCidade`, a mesma para a planta, a sinalização e as duas rodas da
  calçada: [[12-os-aeroportos]]); as ruínas que cairiam no aeroporto não nascem.
- **O chão aplainado** (Terraplenagem, em cada chunk antes das ruas e dos prédios): cada coluna vai
  para um bloco acima do asfalto combinado das quatro linhas da grade em volta (a altura de cada uma
  no ponto dela mais perto, com peso 1/d²), a altura do quintal dos lotes; corta o morro ou aterra o
  buraco, e o topo fica com o bloco que já era o do chão ali. Em cima da rua, é a altura dela. Da
  borda do círculo menos 24 blocos até 16 além dela, volta aos poucos ao chão natural. Desde 07/10/2026, na metrópole com
  terminal de carga, o talude do terminal ([[10-a-ferrovia]], "A terraplenagem do terminal") pode chegar até raio + 8: ali ele
  vem depois e lê este chão como o natural (a cidade, até raio + 8, nunca muda), e chega no círculo raio + 8 no chão de lá (a
  divisa do miolo). A planta do terminal lê a esquina da ponta da avenida da cruz (o nó E) desta planta: sem a rua da cidade até
  o terminal (a subida de E a J não cabe), o terminal fica sem a frente.
- **A rotatória do centro** (desde 07/10/2026; era a praça de calçada de 33 por 33): o quadrado da praça tem o meio lado
  `PlantaDaMetropole.PRACA` = 26 (53 por 53), com o círculo da rotatória dentro (ver "A rotatória do centro", abaixo).
  Nenhum lote nem quarteirão entra nele; os carros e o mobiliário das ruas ficam longe dele (a margem do centro, PRACA·√2 + 4).
- **Os quarteirões inteiros** (6 + raio/60): perto da praça, as TORRES maiores (16 a 28 andares, no
  meio de uma praça seca com canteiros de árvore morta); depois, numa lista em ordem, cada um com a
  sua chance: shopping, hospital (4 a 8 andares), parque, igreja, mercado, escola, estacionamento,
  delegacia, bombeiros, galpões (estes e os bombeiros nos quarteirões de fora), e alguns de novo. A
  escola e o shopping pedem quarteirão de 22 de fundo; o mercado, de 19. O quarteirão inteiro fica no
  piso da rua da frente, e o chão aplainado nos cantos e no meio dele não pode passar 3 blocos acima
  nem abaixo desse piso.
- **Os lotes** dos dois lados das ruas, de 12 a 22 de frente. O fundo vai até o meio do quarteirão
  (até 20); na metade de dentro da cidade, o lote usa o fundo todo. O lote fica a 6 blocos do meio da
  rua e a 9 do meio da avenida.
- **O metrô** (desde o M4A1c, 07/10/2026; [[11-o-metro]]): na metrópole de raio 465 ou mais, a planta faz o metrô
  depois dos quarteirões inteiros e antes dos lotes; os lotes das escadas dos acessos ficam reservados, e nenhum lote
  encosta neles. O metrô fica debaixo das avenidas e da praça: nenhum prédio é cavado.
- **As zonas**, pela distância ao centro (de 0 a 1):

| zona | os prédios |
|---|---|
| até 0,28 (o centro) | torre de 10 a 24 andares (50%), edifício de 8 a 14 (25%), esqueleto de 6 a 15 (10%), comércio (10%) |
| até 0,55 | torre de 8 a 14 (20%), edifício de 5 a 10 (40%), sobrado (15%), comércio (12%), esqueleto de 3 a 8 |
| até 0,8 | edifício de 4 a 7 (25%), sobrado (30%), casa (20%), comércio (8%), esqueleto, muro |
| a borda | casa (40%), sobrado, galpão, muro e lotes vazios |

  Na avenida, o comércio dobra. A torre pede lote de 14 por 14 (senão vira edifício); o galpão, de 15.
- **O estrago:** 8 + raio/25 explosões de raio 8 a 22, até 70 blocos acima do chão; o estado da
  cidade fica entre 0,25 e 0,65 (10% dos prédios quase inteiros). As torres e os edifícios seguem o
  estrago do prédio de andares (ver "O prédio desenhado inteiro", acima): o alto que cai, as feridas
  em qualquer andar e o desabamento de um lado. A explosão que não alcança a caixa de um prédio fica
  fora da conta dele.

**Os prédios da metrópole (PrediosDaMetropole):**

| tipo | o que tem |
|---|---|
| torre | 8 a 28 andares sobre a estrutura de concreto, com pele de vidro (fumê ou sujo) ou janelas em fita; às vezes escalonada (o alto mais estreito, com o terraço); o saguão de vidro com a marquise; no meio, o núcleo de paredes com a escada de todos os andares e o poço do elevador vazio; pilares por dentro; na laje, a casinha, o ar-condicionado, a antena e, às vezes, o heliponto |
| edifício | 4 a 14 andares de apartamentos, estrutura aparente, janelas em pares, simples ou em faixa; sacadas com grade (em todas as janelas da frente ou alternadas) ou aparelhos de ar; o térreo de pilotis, de lojas (vitrine, porta de aço, toldo) ou com a portaria; o núcleo com a escada e o elevador; a parede entre os apartamentos; a caixa d'água e as antenas |
| estacionamento | o asfalto do bioma com as fileiras de vagas e os corredores, os postes, a guarita, a cerca de alambrado e a mureta da frente com a entrada |
| parque | o chão do bioma com os caminhos de calçada em cruz e em volta, as árvores mortas, os bancos, a fonte sem água com a estátua quebrada, os postes e a grade com os portões |

### A rotatória do centro (Rotatoria, Monumentos, ObrasDaRotatoria; 07/10/2026)
O pedido do dono (07/10/2026, [[../design/01-capitulo-1-ambientacao]], "O M4A1 visto pelo dono"): "Em toda metrópole que
você mostrou até agora, há um grande quadrado de pedra no centro ao qual todas as ruas convergem, mas ele parece
desconectado. Em vez de um bloco de cimento sem contexto, proponho substituir por uma rotatória que pode ter variações de
apresentar uma fonte ao centro ou um monumento, variando de cidade para cidade". O resto é proposta do agente (⚑), para o dono
julgar pelas fotos.

**A conta** (`Rotatoria`, pura, feita uma vez dentro da planta da metrópole, depois das alturas das esquinas; o mobiliário dos
cantos depois do metrô) dá, para cada coluna do quadrado da praça, o PLANO: a zona, a base e as faixas (o material e a
variante), como o PlanoDoMetro. O `ObrasDaRotatoria` escreve o plano no passo das ruas do `Estrada.place` (o aterro do bioma
do chão até a base, a limpeza de cima, as faixas), e a coluna sai da lista das ruas (a avenida e os postes dela não entram).
Só a própria coluna: o bloco que passa de uma coluna para a outra (o braço do poste, o tronco caído) está no plano de cada
uma. Do centro (o cruzamento das duas avenidas da cruz) para fora, pela distância do meio da coluna:

| zona | de / até | o que é |
|---|---|---|
| ilha | até o raio da ilha (10, 11 ou 12, sorteado por cidade) | o chão seco do bioma rente ao meio-fio; o calçamento em volta do centro (até o meio lado da plataforma + 1,5), com placas faltando; o anel de árvores mortas a 2 do meio-fio (uma a cada ~5 blocos, 75% delas: de pé, de 2 a 5, só o toco ou caída deitada ao longo do anel); entulho solto |
| meio-fio | o raio da ilha | o concreto (ou rachado), um bloco acima do asfalto; aqui e ali (6%) sem o de cima |
| anel | as 8 colunas seguintes | duas faixas de 4 (como as da avenida), no sentido anti-horário visto de cima (a mão direita); o asfalto do bioma (e a alternativa em manchas, a regra da Estrada) de meio em meio bloco; o tracejado amarelo entre as faixas (o asfalto com faixa da estrada; traços de 3, 30% apagados, só no bloco inteiro); os buracos (o mesmo ruído da estrada), a borda esfarelada junto do meio-fio e da calçada, o chão do bioma tomando o anel em manchas (até 32%, mais na cidade mais destruída) e o entulho solto |
| calçada de fora | as 3 colunas seguintes | a regra da calçada da rua (o mesmo ruído: sem a placa de cima, ou sem nada); os 8 postes de luz (dois em cada quarto, a 30° e 60° das avenidas, junto do anel, o braço para o centro): inteiro 40%, toco 25%, caído ao longo da calçada 15%, dobrado 10%, sumido 10%, na sapata de concreto; desde as juntas em toda parte (07/10/2026), com as peças dos postes da rua (abaixo, "As juntas em toda parte") |
| boca | na calçada de fora, nas faixas da avenida (até 5,5 do eixo) | o asfalto da avenida chegando no anel; a ilha DIVISORA no meio (o canteiro da avenida, alargando de 1,5 para 2,5 até o anel); na entrada (a mão direita de quem chega), a linha de dê a preferência na primeira fileira: a tinta branca da faixa de pedestre de través, um bloco sim, um não (sem palavra) |
| canto | o resto do quadrado da praça (meio lado 26), fora das avenidas | o calçamento quebrado, feito como a calçada (o bloco e a laje de cima), na altura do canto (ver "A altura"): o chão do bioma ou o concreto rachado onde a placa falta (meio bloco abaixo), o entulho; debaixo de cada objeto, o bloco inteiro no lugar da laje; em cada canto, o canteiro seco de 3 por 3 (85%: a mureta de concreto com falhas, o chão do bioma e, em 60%, a árvore morta), 0 a 2 bancos virados para a rotatória (o banco do ponto de ônibus, 35% quebrados), 1 a 4 árvores mortas nas covas do calçamento (25% só o toco) e o poste (70%) perto da quina de fora |

- **A altura:** o anel segue as avenidas, sem degrau: em cada coluna, a altura de cada uma das quatro avenidas na projeção da
  coluna nela, com pesos pelo ângulo (só ela até 25° dela, nada a partir de 65°). Na boca, só a avenida dela pesa: o anel
  encontra o asfalto da avenida na mesma altura (o RotatoriaTest mede: de coluna para coluna, nunca mais que meio bloco). O
  canto (`Rotatoria.alturaDoCanto`) parte da altura do anel junto do círculo (a mesma da calçada de fora e, ao longo da
  avenida, a do greide dela) e chega na do chão aplainado (o dos quintais de fora) na última coluna do quadrado, com a
  mistura suave (smoothstep) pela distância ao longo do raio. ⛑ 07/10/2026, a revisão: o canto ficava todo no chão aplainado
  (a média das quatro linhas da grade em volta, com as ruas de longe), e perto das diagonais subia até 2 blocos acima da
  calçada de fora (em 17 de 60 cidades): um platô com uma parede de aterro em volta da rotatória. O RotatoriaTest mede o
  canto contra a calçada de fora, a calçada da avenida e o próprio canto (nunca mais que meio bloco) e contra o chão de fora
  do quadrado (até 1 bloco, os degraus do próprio chão aplainado).
- **O centro** (`Monumentos`; o Predio ROTATORIA, a plataforma calçada de 11 a 15 de lado no meio da ilha, no piso mais alto do
  chão dela; a Construcao enche a fundação e põe o desenho; os 'andares' do Predio guardam o tipo). O tipo de cada cidade:
  FONTE 35%, OBELISCO 15%, COLUNA 15%, EQUESTRE 15%, RELOGIO 10%, ESCULTURA 10%; o estrago: inteiro, danificado ou arruinado
  (mais arruinado na cidade mais destruída); a frente, sorteada. A explosão da cidade não o toca (o estrago é o do desenho);
  o Arquiteto só faz desabar o que ficasse solto (o teste mede: nenhum).

| centro | como é (cada detalhe com a sua chance) |
|---|---|
| fonte | a bacia redonda de borda de pedra, SECA (nunca há água: [[agua-nao-gerada]]); o fundo rachado de concreto com o chão do bioma que o vento trouxe e o entulho; os canos enferrujados à mostra no fundo; o pedestal (2 a 4) com a taça e, em metade, a coluna fina com a segunda taça e o remate, ou a bica de cano; as bicas da borda (4 ou 8: o pilarzinho com o cano para dentro), algumas quebradas; às vezes a bacia de dentro, mais alta. No arruinado, o pedestal partido e a taça no fundo |
| obelisco | a base de dois degraus (5 por 5 e 3 por 3), o fuste de 3 por 3 (9 a 13) e a ponta fina; danificado, o alto quebrado; arruinado, partido no terço de baixo; o pedaço caído deitado na plataforma, o entulho no pé |
| coluna | a base, o fuste em cruz de pedra (7 a 10), o capitel e a estátua de pedra (as pernas, o corpo, os braços, um às vezes erguido, a cabeça); danificado, sem a cabeça (e às vezes sem um braço), caídos na plataforma; arruinado, só as pernas, ou a coluna partida e o resto no chão |
| equestre | o pedestal comprido (3 por 9, 4 de altura) e o cavalo de pedra de pé ou empinado (35%), com o rabo, a cabeça, o cavaleiro e a espada erguida (o vergalhão enferrujado); sem placa nem letra nenhuma; no estrago, a espada caída, o cavaleiro no chão, às vezes o cavalo sem a cabeça |
| relogio | a torre de tijolo (60%) ou de concreto, 10 a 13 de altura, com as frestas, os quatro relógios parados no alto (o bloco do relógio da estação, a hora pela semente), a laje, a telha e o remate; danificado, um relógio caído no pé; arruinado, o alto desabado e os tijolos no chão |
| escultura | o aço enferrujado: a base de concreto, o pilar de viga (9 a 12), as chapas em espiral em volta e os braços de viga; no estrago, chapas no chão e, no arruinado, o alto cortado e deitado |

- **A pedra** dos monumentos: os blocos de pedra do jogo (os tijolos de pedra e os rachados, a pedra lisa, a laje e o muro),
  cinza como o concreto da cidade (Peca.PEDRA*: a Construcao os põe; nenhuma textura nova). ⚑ Para o dono julgar pela foto.
- **O mobiliário das bocas** (Sinalizacao, ver "O mobiliário das ruas"): a placa de dê a preferência e a faixa de pedestre.
  Nenhum semáforo no anel (o centro nunca foi cruzamento para a Sinalizacao).
- **Os carros do anel** e o que bateu na ilha são do mod Carros (NaRotatoria, [[09-os-carros]]).
- **O metrô da praça** sobe nos cantos ([[11-o-metro]], "Os acessos"): debaixo do círculo a escada é sempre coberta (o plano
  dela fica um abaixo do asfalto), no canto ela sobe no calçamento dele (`Rotatoria.chaoDaPraca`, a altura do canto), e o
  mobiliário dos cantos foge do lote dela. Nenhum afundamento do metrô abre o círculo (`Rotatoria.encostaNaRoda`: vira
  monte).
- **Os sorteios:** a semente da metrópole com o sal da rotatória (Rotatoria.SAL), nos canais 1500 a 1549 (a tabela CANAIS;
  o RotatoriaTest confere); os ruídos de coluna também nessa faixa; a calçada e os buracos usam os ruídos da estrada (14 e
  18), para a calçada de fora e o anel casarem com as da avenida.

### A avenida (Povoados.Via, Estrada; M3c3)
Cada trecho tem a sua via, com as larguras a partir do meio dela:

| via | asfalto | do lado | de uma borda à outra |
|---|---|---|---|
| rodovia | 7 blocos, com a faixa | 1 de acostamento | 9 |
| rua (vila e metrópole) | 5 | 2 de calçada (o meio-fio) | 9 |
| avenida (metrópole) | 4 de cada lado do canteiro de 3 (calçada levantada, uma árvore morta a cada 12) | 2 de calçada | 15 |

Na avenida, os postes ficam a cada 24 blocos, na beira da calçada. A estrada mexe no mundo até 16,5
blocos do meio da via (a avenida com o talude).

Desde o M4A1a há uma quarta via, a FERROVIA (o lastro até 2,5 do meio e a berma até 3,5), que a Estrada não
constrói: é o trilho, com a malha e o perfil próprios ([[10-a-ferrovia]]). O `Trecho` diz `rua()` só para a rua e a
avenida, e `ferrovia()` para o trilho; a rodovia não é nenhum dos dois.

### A construção dos prédios (Construcao)
Roda no mesmo chunk, logo depois das estradas, coluna por coluna do lote:
- a **fundação** enche do chão até o piso (no prédio, com a base do estilo; no quintal, com o aterro
  do bioma). Na encosta fica à mostra, como um muro de arrimo;
- acima do piso, sai o morro e a árvore (com o "derrubar" das estradas);
- o desenho, peça por peça, com o bloco do estilo (o esqueleto é sempre de concreto); o chão do
  quintal é o do bioma; o asfalto do estacionamento e do posto, o da pista do bioma;
- **fora dos lotes**, em volta de cada explosão (até 1,7 raio), entulho espalhado no chão firme.
As plantas de um chunk são as das vilas e das ruínas perto, desde o M3c2 as das rodovias que passam
a até uns 50 blocos (os postos) e, desde o M3c3, as das metrópoles. Desde o M4A1b, também as do terminal de carga e das
estações (PlantaDoTerminal, PlantaDaEstacao, [[10-a-ferrovia]]); as pilhas de contêineres do terminal são escritas logo depois
dos lotes, em cima do piso do pátio de carga, bloco a bloco (o bloco `conteiner`), parando no primeiro bloco que não cabe (o
entulho do desabar ela troca). O relógio parado da estação ganha a hora pela semente do prédio.

### Os prédios da ferrovia (PrediosDaFerrovia; M4A1b)
Cinco tipos no fim do `Predio.Tipo` (desde 07/10/2026; o metrô e o aeroporto também acrescentam no fim), desenhados de frente
para o norte (a rua de carga ou a vila; o fundo é o trilho) e estragados pelo Arquiteto como os outros (o alto, as explosões,
os buracos, o desabar). Proposta do agente; os pedidos do dono e os números estão em [[10-a-ferrovia]]:

| tipo | o que é | loot; guardados |
|---|---|---|
| ARMAZEM | o pátio de manobra na frente (o asfalto rachado, as vagas dos caminhões de 3 em 3, de 12 ou 13 de fundo), o corpo de tijolo ou de concreto (às vezes a chapa ondulada em cima, os pilares, as janelas altas), as treliças, o telhado de chapa reto, de duas águas (telha) ou em dente de serra, as portas de aço na frente e no fundo, o CAIS no fundo (o deque de concreto de 3 com a laje: o topo a 1,5 do piso), o beiral sobre o cais (70%), o mezanino (30%), o vão desabado com o entulho (35% dos de estado abaixo de 0,75) e o telheiro (15%: a cobertura sobre os pilares, sem paredes) | galpao; 3 a 7 |
| PATIO_DE_CARGA | o asfalto rachado com as faixas de concreto, os montes de sucata (o entulho, a chapa, a viga), os tambores e os pneus, o cais (60%) ou a rampa no fundo, as vagas de caminhão (40%, sorteio próprio: as faixas de z = 2 a 10, o caminhão de 9,5 cabe, sem a sucata nelas), a guarita (25%), o poste; em 45%, as pilhas de contêineres (blocos, a Construcao; o desenho deixa o lugar livre e os corredores de 6 entre os blocos de duas fileiras; com as vagas, as pilhas só de z = 13 em diante) | galpao; 0 ou 1 |
| PORTICO | o pátio de contêineres grande (sempre com as pilhas, até 4 de altura) com o pórtico: dois quadros de vigas (as pernas na frente e no fundo, a viga atravessada de 12 a 16 de altura), as vigas ao longo, o carrinho de chapa e a corrente (a do jogo) pendurada acima das pilhas; às vezes uma perna caída (o alto preso nas vigas, o resto no chão) | nenhum |
| ESTACAO | o largo de calçada na frente (os bancos, o poste), o prédio de tijolo, reboco ou madeira, de 1 andar (ou 2), o telhado de duas águas (60%) ou a laje com a mureta, a porta larga na frente e a do fundo, a bilheteria (a parede com a grade), os bancos da sala de espera, a marquise no fundo em pilares de viga (80%), o relógio parado (na fachada 50%, sob a marquise 30%), o letreiro com a locomotiva (60%) e a caixa d'água em pernas de viga (25%) | escritorio; 1 a 3 |
| PLATAFORMA | o deque de concreto (as falhas mostram o chão), a borda amarela junto do trilho (70%), 1 ou 2 abrigos (os postes no fundo, o telhado de chapa ou de telha, os bancos; às vezes caído pela metade), os postes, o tambor de lixo e o letreiro da estação num poste da ponta (60%) | nenhum |

As peças novas (`Peca`, no fim): LAJE_DE_CONCRETO, CORRENTE, LETREIRO_ESTACAO e RELOGIO. O que os carros e os trens leem do
desenho (o cais, o pátio de manobra, as pilhas, os corredores) sai das contas do `PrediosDaFerrovia` com sorteios próprios
(`planoDoArmazem`, `pilhas`), nunca da sequência do desenho; `noMundo` leva a coluna do desenho para o mundo, com o mesmo giro
do `Volume.girado`. O PlantaDoTerminalTest confere 1.000 desenhos (nenhuma peça solta, o cais, as pernas, o relógio e o
letreiro em parte das estações, o lugar das pilhas livre).

### O loot (Arquiteto.guardar, Construcao.encher, lab/gera_loot.py; M3d)
O pedido do dono (04/10/2026): "baús com itens comuns do jogo por tipo de prédio, trocados pelos itens
próprios quando existirem". O resto é proposta do agente. ⚑ Provisório: o loot passará por um
overhaul ([[loot-overhaul-futuro]]): sem baús do jogo, só móveis (armários, estantes, gabinetes, mesas,
bolsas) com os itens exclusivos do modpack; a lógica de onde e quantos é o que fica.
- **Os guardados** são peças do desenho (BAU, BARRIL em pé, BARRIL_DEITADO), postos no fim do
  estrago: em cima do piso (piso ou laje), com o vão livre em cima, debaixo de um teto até 3 andares
  acima (menos no muro, a ruína aberta), longe da escada e encostados numa parede de verdade (não no
  vidro nem na grade), com a tampa para longe dela. Um por andar sorteado; nunca dois colados (viram o
  baú duplo do jogo). Sorteio próprio do prédio: não mexe no resto do desenho.
- **Quantos**, antes do estrago (Arquiteto.quantosGuardados): a casa, um em 55% (às vezes dois); o
  sobrado, de 0,25 a 0,75 por andar; o edifício, de 0,15 a 0,45; a torre, de 0,12 a 0,37; o esqueleto,
  um em 25%; o muro, em 20%; a loja, 1 ou 2; a farmácia e a conveniência, 1 a 3; o posto e a igreja,
  1 ou 2; o mercado, 3 a 6; o hospital, 2 mais 0,3 a 0,7 por andar; a delegacia e os bombeiros, 2 a 4;
  a escola e o galpão, 2 a 5; o shopping, 4 a 10; a guarita do estacionamento, um em 30%. No máximo 12.
  Cada um fica com a chance 0,45 + 0,55 × estado: o prédio mais destruído perdeu parte deles.
- **Baú ou barril:** o mercado, a conveniência, o posto, o galpão, o estacionamento e os bombeiros
  guardam também em barris (60%, um em cada 5 deitado); os outros, só em baús.
- **O loot** (Construcao.encher): o bloco recebe a tabela da categoria do prédio, com a semente do
  lugar; o jogo sorteia os itens na primeira vez que alguém abre. Uns 15% ficam vazios, já saqueados
  (Construcao.saqueado).
- **As tabelas** saem de lab/gera_loot.py, em `data/devilsden_ruinas/loot_tables/chests/`, uma por categoria (o id que a Construcao
  grava). ⚑ Desde a Alpha jogável (a frente L0, 19/11/2026: "puramente [...] espadas, armadura e comida", o pedido do dono), os 14 ids são
  os mesmos e cada um é a MISTURA dos papéis do lugar (comida, roupa, arma, geral, remédio, no nível do prédio): só a comida do jogo, as
  espadas, as armaduras e o escudo, sempre gastos; o balde de água e as sementes, raros, só na comida. As tabelas de antes (o papel, o
  barbante, a vela, as pepitas, as ferramentas, os discos) saíram. As categorias, os pesos e as faixas estão no doc 22 ([[22-o-loot]]).
- **Os blocos das Ruínas que guardam** (a frente L3 da Alpha, 20/11/2026: "Todos os blocos de decoração que, teoricamente, conseguem guardar
  um item dentro deles também vão ter loot", o pedido do dono): nenhum é contêiner; o clique (o `UseBlockCallback`, no pacote `guardam`:
  a `RuinasQueGuardam` e os dados na `CandidatosDasRuinas`) vasculha 13 deles pelo `Vasculhar` da L0 (a porta fechada do contêiner, a caixa
  militar fechada, a mochila do soldado, as gavetas do cofre, o porta-objetos, as lixeiras cheias, as caçambas, a banca de jornal, a banca
  da feira e o guichê) e passa à forma aberta ou marca o lugar; os outros 10 não guardam pela razão do desenho. O bloco que o jogador põe
  nasce marcado. Os 23, a chance e o porquê de cada um estão no doc 22 (a seção da L3).

### Os blocos das vilas (M3b, M3c1 e M3c2)
- **M3b:** reboco e reboco rachado (as lascas mostram o tijolo), tijolo queimado, entulho (e a laje,
  para os montes), vidro quebrado (painel translúcido com furos; só sai com toque de seda) e calçada
  (e a laje, que faz o meio-fio).
- **M3c1:** a viga de metal (perfil I, em pé ou deitada), o vergalhão, a chapa enferrujada, a grade
  enferrujada, o vidro sujo (o que sobrou inteiro), a telha (com a escada e a laje dela), as escadas
  de concreto e de tábuas mortas e o ar-condicionado.
- **M3c2 (25 blocos):**
  - o painel de fachada em cinco cores (vermelho, azul, verde, amarelo e branco), com a junta e os
    escorridos de chuva;
  - os letreiros, um por estabelecimento, sem palavra nenhuma (o estilo é "sem país"): a cruz
    vermelha do hospital, a cruz verde da farmácia, a bomba do posto, o carrinho do mercado, a estrela
    da delegacia, o livro da escola, a chama dos bombeiros e a etiqueta de preço da loja (e do
    shopping). O desenho fica nas duas faces, para servir também de placa para fora da parede;
  - o toldo listrado (vermelho, verde ou azul), rasgado: a lona fina descendo 22,5° da parede;
  - a bomba de combustível, de dois blocos, como a porta do jogo: quebrou uma metade, a outra cai
    junto, e o item sai só da de baixo;
  - a porta de aço de enrolar, o alambrado e o vidro fumê (painéis, como a vidraça; o fumê só sai com
    toque de seda);
  - o piso da quadra e a faixa dela (gira para seguir a linha);
  - a bandeira rasgada (sem colisão), a pilha de pneus e o tambor de óleo.
- Texturas em lab/gera_texturas.py; os modelos, os estados e o loot saem de um script do agente
  (recursos_ruinas.py, do scratchpad), e os JSON ficam no mod.

### O mobiliário das ruas (Sinalizacao, Mobiliario, Leito; o ajuste do M4a)
O pedido do dono (06/10/2026, [[../design/01-capitulo-1-ambientacao]], "O M4a visto pelo dono", "As
ruas"): pontos de ônibus pelas metrópoles e, nas vilas, "apenas um símbolo ou placa na rua";
semáforos desativados, "mas não em toda esquina"; faixas de pedestre "aqui e ali, mas sem saturar";
placas de vez em quando (PARE, pedestres, atenção). Os números são proposta do agente (⚑).

**Como funciona.** Uma conta pura (Sinalizacao) planeja o mobiliário de uma cidade inteira, ou de
uma rodovia, de uma vez, e fica guardada (Rodovias.sinalizacao, sinalizacaoDaRodovia). Ela diz qual
bloco vai em qual lugar; o Mobiliario escreve, chunk a chunk, a parte de cada peça que cai no chunk,
na Estrada.place, depois dos prédios (o entulho já caiu) e antes dos carros. Tudo sai da semente
(canais 801 a 864 do Povoados.dado; os bicicletários, 870 a 874) e da altura do asfalto (Greide), nunca do mundo: o braço do
semáforo, o poste caído e o abrigo, que passam de um chunk para o outro, ficam iguais, gere-se primeiro
o chunk que for. Onde fica a calçada e a pista sai do Leito, a mesma regra da Estrada (que passou a
usar o Leito.faixa). A altura da peça em pé repete a da calçada: sem a laje, em cima da calçada; com a
laje, a laje vira concreto (a sapata), e o poste não fica meio bloco no ar. Só a peça deitada na pista
lê o chão da própria coluna (o buraco, a areia).

| o quê | onde e quanto (⚑) |
|---|---|
| semáforo | em parte dos cruzamentos de 3 ou 4 ruas, longe das rodovias (30 blocos) e fora do centro: na metrópole, 80% dos de avenida com avenida, 40% dos de avenida com rua, 7% dos de rua com rua (no T, menos; da 0,8 do raio para fora, metade); na vila, 20% dos da cruz principal até 0,55 do raio. De 2 a 4 postes (o primeiro par na diagonal, servindo os 4 sentidos), cada um na esquina à direita de quem chega, depois do cruzamento, numa coluna sorteada do quadrado 2x2 da esquina |
| o poste | a coluna simples (a cabeça no alto, às vezes outra embaixo dela) ou, só na metrópole, com o braço sobre a rua que cruza e a cabeça pendurada no meio da faixa (70% sobre a avenida; na avenida, às vezes outra cabeça); a altura varia 1 bloco. O estado: apagado (30%; as lentes quebradas sorteadas pela posição), torto (20%: a cabeça balançando ou tombada, a outra virada; às vezes a ponta do braço caiu com a cabeça), amassado (12%: o toco e o poste dobrado para fora, a cabeça no chão), caído (14%: o poste deitado no chão para dentro do cruzamento, a cabeça na ponta), só a estrutura (17%: sem as cabeças ou só a carcaça) e sumido (7%: o toco). Perto de uma explosão, e em 15% dos cruzamentos ("arrasados"), só caído, sumido ou estrutura. As juntas (07/10/2026): o alto do poste com braço é o cotovelo; a ponta do braço, a ponta com a abraçadeira (vazia, sem as cabeças); a cabeça do meio da avenida pende de uma abraçadeira; a ponta que caiu deixa a ponta partida; o caído deita com o pé encostado no toco partido (60%, as lascas para o lado em que caiu) ou arrancado com a chapa da base (40%); o sumido é o toco com as lascas. Com o braço, a cabeça sentada fica pelo menos um bloco de cano abaixo do cotovelo (na rua sem o bloco a mais, a 2 do pé; antes a 3, logo abaixo dele) |
| faixa de pedestre | o asfalto do bioma pintado (o bloco faixa_de_pedestre, com a laje na rua de meio bloco), na primeira janela de linhas junto do cruzamento em que a pista é toda da rua (2 linhas na rua, 3 na avenida). Nos cruzamentos com semáforo, cada rua com 55%; nos outros, 30% (avenida com avenida), 25% (avenida com rua) e 10% (rua com rua) dos cruzamentos da metrópole, numa ou duas ruas; na vila, 15% (cruz principal) e 4%, numa rua. A tinta gasta de 15% a 60% em cada faixa |
| PARE | sem semáforo: a perna do T (30%); a rua que chega na avenida (metade dos cruzamentos, 70% de cada rua); a rua que chega na cruz principal da vila (25%); nos cruzamentos de rua com rua, 10% (8% na vila), na rua que não é a preferencial. Na calçada, à direita de quem chega, antes da faixa, olhando para quem chega. Com a palavra STOP, em inglês: o dono, 07/10/2026, "Você pode escrever a palavra 'stop'; isso é válido" (Sinalizacao.PARE_COM_PALAVRA, a placa_pare_escrita; a placa_pare, sem palavra, segue registrada para o `/dd comparar_pare`) |
| pedestres e atenção | a de pedestres antes de uma faixa sem semáforo (35%), nunca com a PARE; a de atenção em 3% dos cruzamentos sem semáforo |
| a placa | inteira (45%), torta (22%), caída de costas atrás do pé (15%), só o toco (12%) ou sumida (6%); 30% furadas de bala (só os furos, longe do desenho e do contorno, sem um encostar no outro) |
| a ferrugem da placa | o dono, 07/10/2026: "aplique a mesma lógica do efeito de ferrugem em todas as placas, da mesma forma que temos nos veículos". Toda placa tem: pouca (35%), média (40%) ou muita (25%), as chances dos veículos (Sinalizacao.grauDaFerrugem, pela coluna do pé, canal 864); o toco e a caída levam a da placa. Os graus são cumulativos (o 2 contém o 1), começam pelo contorno e por baixo, com a tinta descascando em volta, e escorrem do 2 para cima; o desenho (a palavra, o símbolo) enferruja pouco, e STOP se lê no 3. Dois desenhos de mancha por grau, sorteados pela posição ([[nada-com-cara-de-padrao]]) |
| ponto de ônibus da metrópole | as avenidas e 30% das linhas de rua são linhas de ônibus; por trecho e lado, 18% na avenida, 12% na rua de linha, 1,5% nas outras; longe das esquinas (12 blocos mais a borda da rua que cruza), da praça, dos postes de luz, das rodovias e de outro ponto do mesmo lado da linha (40). O abrigo, de 3 ou 4 blocos: o piso de calçada inteira, os pilares atrás, o vidro do fundo, o banco, a cobertura com a testeira e a placa no meio-fio. O estado: inteiro (25%), sem vidro (25%), sem teto (15%, as chapas no chão), só a estrutura (15%), destruído (12%) e sumido (8%: só o banco ou só a placa). Some onde o monte de um prédio desabado passa de 2 blocos. Só a estrutura: os pilares das pontas dobram no alto (o cotovelo) para a viga de cano (07/10/2026) |
| ponto de ônibus da vila | só a placa na calçada: na cruz principal (8% por trecho e lado), numa linha sorteada (6%, em metade das vilas) e no resto (1%); em 35%, a faixa amarela da parada no meio-fio, depois da placa |
| bicicletário (só nas vilas; pedido do dono de 07/10/2026) | na calçada da frente da escola (60%), do mercado (40%), da igreja (15%) e das lojas, farmácias e conveniências da cruz principal (8%), e na cruz principal logo depois da praça (35% das vilas); no máximo 4 por vila, nenhum na metrópole. De 2 ou 3 arcos em fila, paralelo à rua, na coluna de dentro da calçada (a do quintal; a do meio-fio fica para a bicicleta presa), com a frente para a rua; longe das esquinas (a borda da outra rua e 8 blocos, pelo menos 12), dos postes de luz (do pé e, a 1 bloco, do poste caído da Estrada, que deita na mesma coluna do arco nas 4 estações depois do pé; ⛑ 07/10/2026, a revisão: 3,8% dos bicicletários caíam em cima de um), das rodovias, do ponto de ônibus (9 blocos) e de qualquer peça a menos de 1 bloco. Cada arco inteiro (88%), torto (9%) ou caído (3%; perto de uma explosão, 15/35/50%); a ferrugem, uma por bicicletário, a dos veículos (pouca 35%, média 40%, muita 25%). Na laje, o arco fica na sapata de concreto |
| a rotatória do centro da metrópole (07/10/2026) | em cada boca, a placa de dê a preferência (o triângulo de ponta para baixo, sem palavra; a placa_preferencia) na calçada de fora, à direita de quem entra, olhando para quem chega (90% das bocas), e às vezes outra na ponta da ilha divisora (35%); os estados e a ferrugem das outras placas, sem a caída (vira o toco: a placa deita pela regra do Leito, que não conhece a calçada da rotatória). A faixa de pedestre de 3 linhas atravessando a avenida logo depois da calçada da rotatória (70% das bocas), com a ilha divisora de refúgio; a tinta gasta de 15% a 60%. Os canais são os da rotatória (1540 a 1545). Nenhum semáforo no anel |
| na rodovia | a de atenção no acostamento, à direita de quem vai para o perigo: na entrada das cidades (45%), antes de um trecho destruído (6% em cada sentido) e antes de uma descida forte (25%); a PARE a 8-16 blocos de onde a rodovia acaba na metrópole (50%; esta, da sinalização da metrópole, que tem a planta: a da rodovia nunca pede a planta da metrópole, que custa segundos). No máximo uma de atenção a cada 150 blocos de cada lado; nunca a menos de 40 de um posto, junto de um poste de luz, no trecho destruído nem na ponte; desde o M4A1a, nunca a menos de 16 de uma passagem da ferrovia nem das reservas da cancela (PassagensDaRodovia.evitar, [[10-a-ferrovia]]) |

**Os blocos** (13, todos com a arte nossa, por código; os JSON saem do lab/gera_mobiliario.py): a
faixa de pedestre (o piso de cada bioma, a laje e 3 desgastes sorteados pela posição), o semáforo (a
cabeça: inteira, torta, carcaça ou caída; sentada no poste ou pendurada no braço), o poste torto (22,5°
ou 45°) e o poste caído (o cano no chão; o POSTE deitado é o braço, na meia altura), as placas de PARE,
PARE escrita, pedestres, atenção, ônibus e, desde 07/10/2026, dê a preferência (o triângulo branco de ponta para baixo com a
borda vermelha de 2 pixels, sem palavra nem símbolo; a forma `triangulo_invertido` e as sementes 9471 a 9474 do
lab/gera_texturas.py) (o bloco fica um acima do pé; o modelo desce a haste até o
chão e põe a chapa de 2 a 3 metros; as propriedades: estado, furada e ferrugem, de 1 a 3; a textura de
cada grau, lisa e furada, em 2 desenhos de mancha, e a frente limpa no ícone do item), a cobertura e o
banco do ponto e o bicicletário (o arco de ferro em U
invertido, de cano de 2 pixels: inteiro, com ou sem a travessa, torto 22,5° para a rua ou para trás, ou caído,
arrancado do pé; a ferrugem de 1 a 3 é a propriedade "ferrugem", cumulativa como a dos veículos, em 2 desenhos
sorteados pela posição; o caído dá 1 a 3 pepitas de ferro, os outros saem inteiros). O poste e o braço do semáforo e os
pilares do abrigo são o POSTE da iluminação, com as peças do poste nas juntas (07/10/2026, abaixo); o vidro do abrigo,
o vidro sujo e o quebrado.

### A rua da parte 3: o hidrante e o orelhão (a decoração parte 3, a frente 1R, 18/10/2026)
O pedido do dono ([[../design/01-capitulo-1-ambientacao]], "Os cortes da variação e a decoração parte 3" e "Sem restrições inventadas";
o orelhão liberado na resposta 8): a lista executável os pôs na 1R (o `hidrante_de_coluna`, EM 33; o `orelhao`, RU 37). ⚑ Os números são
proposta do agente, para o dono julgar nas fotos.

**Como funciona.** Depois de todo o mobiliário de antes, a mesma conta da cidade (Sinalizacao, o `rua3()` do plano) põe os hidrantes e
os orelhões numa lista À PARTE (`parte3()`; os blocos por chunk no `parte3NoChunk()`), com o sal próprio (`SAL_DA_RUA_3`, os canais
2150 a 2179): a lista de antes (os objetos, as reservas dos carros) e o hash de antes ficam iguais (o HidrantesTest confere nas 3
metrópoles do hash). O Mobiliario põe as duas listas, com as regras de sempre (a peça em pé troca o ar, a planta e o entulho; o
hidrante e o poste do orelhão, como o arco do bicicletário, só em chão firme, na sapata se a calçada tem a laje; a concha de cima só em
cima do poste dela).

| o quê | onde e quanto (⚑) |
|---|---|
| o hidrante | no meio-fio (a primeira coluna da calçada), de frente para a rua: por trecho e lado, 45% na avenida, 10% na rua da metrópole, 18% na cruz principal da vila e 4% nas outras ruas dela; e na frente do quartel dos bombeiros (60%), do hospital, do shopping, da escola, do mercado e do galpão (25% cada), 2 a 5 blocos para um lado do meio da fachada |
| o estado do hidrante | inteiro 40%, desbotado 25%, sem as tampas (a corrente pendurada) 15%, torto (o batido: o mod Carros põe o carro encostado em 1 de cada 4, pelo `hidrantesPerto()`) 12%, arrancado (deitado com o toco) 8%; perto de uma explosão, desbotado 25%, torto 35%, arrancado 40%. Prata 5% (o resto vermelho); a ferrugem a dos veículos (pouca 35%, média 40%, muita 25%) |
| o orelhão | no meio-fio, com a abertura para a calçada (quem fala fica de pé na coluna de dentro): perto das esquinas (por trecho e lado: 10% na avenida e na cruz da vila, 4% na rua, 2% nas outras ruas da vila), na frente do hospital e da escola (30%), em 30% das praças da vila e 3 blocos depois de 15% dos abrigos da metrópole; a fileira de dois em 25% dos do hospital, da escola e da praça |
| o estado do orelhão | inteiro 25%, o fone pendurado pelo fio 20%, sem o fone 18%, sem o aparelho (só os parafusos) 12%, a concha rachada com o furo 12%, o poste torto 8%, caído 5% (o poste deitado para a calçada e a concha no chão na coluna da frente); perto de uma explosão, rachado, torto ou caído. Laranja 70%, azul 18%, verde 8%, amarelo 4%. Mudo |
| longe de quê | das esquinas (a margem do bicicletário), dos postes de luz (o pé e o caído), das rodovias (20), dos pontos de ônibus (3 blocos de cada ponta), do monte de entulho e de qualquer peça (a de antes ou a nova) a menos de um bloco; na cidade da queda, nunca no núcleo nem nos montes |

**Os blocos** (no BlocosDaRua; as texturas 16 × 16, os modelos e os blockstates do `lab/gera_rua.py`, com a prévia ampliada): o
`hidrante_de_coluna` (o estado de 0 a 4, prata, a ferrugem de 1 a 3; o torto é o corpo inclinado 22,5° para trás, o arrancado o corpo
deitado e o toco) e o `orelhao` (dois blocos: o de baixo é o poste, o de cima a concha com o aparelho de teclas sem número escrito; o
estado de 0 a 6 e a cor de 0 a 3). **Os carros ainda não desviam deles**: as peças da parte 3 não entram nas reservas de antes (a Frota
e as digitais do mod Carros ficam iguais); o `reservasDaParte3()` dá as caixas, para o NaCalcada (a moto e a bicicleta na calçada) e o
integrador.

### A rua, o quartel e a delegacia da 2R (a decoração parte 3, a onda 2, a frente 2R, 30/10/2026)
O pedido do dono ([[../design/01-capitulo-1-ambientacao]], "Os cortes da variação e a decoração parte 3"): a lista executável
(`docs/design/estudos/decoracao3/lista.md`) pôs na 2R a sirene, o poste de descida, a banca, o abrigo de alvenaria, a tampa de bueiro, a
calçada de cada lote, a estação dos compartilhados, a catraca, a máquina de bilhetes, o portão sanfonado e a base 11. ⚑ Os números são
proposta do agente, para o dono julgar nas fotos. A chave de tudo é a `RegraDa2R` (cidade): na regra de antes (o ThreadLocal dos testes,
e sempre que a regra de antes da parte 3 vale), nada da 2R nasce, e cada digital volta à de antes, exata.

**A rua (Sinalizacao, o `rua2R()` do plano).** Depois do mobiliário de antes e da parte 3, a mesma conta da cidade põe numa lista À
PARTE (`parte2R()`; os blocos por chunk no `parte2RNoChunk()`), com o sal próprio (`SAL_DA_RUA_2R`, os canais 2250 a 2269), as tampas
(`tampas()`, por chunk no `tampasNoChunk()`) e as estações de aluguel (`estacoes(trecho)`, o contrato com o mod Carros, a 3C). A lista de
antes, a da parte 3 e o hash de antes ficam iguais; as reservas dos carros ganham só os poços das tampas sumidas, no fim da lista de cada
trecho (os carros desviam deles; as reservas de antes ficam na mesma ordem). O Mobiliario põe a lista (o `tampar` põe as tampas).

| o quê | onde e quanto (⚑) |
|---|---|
| a banca de jornal | na praça da vila (35%: a beira sorteada, a 3 a 5 do meio dela) e num canto da rotatória da metrópole (40%); a chapa de 3 × 2, de frente para a calçada; fechada 32%, aberta e revirada 30%, arrombada (a porta no chão) 16%, queimada (o queimado estático) 11%, só a armação 11%; verde, azul ou cinza, desbotada em 40%. O gancho dos jornais e das revistas (a 3I): `parte2R(Tipo.BANCA)` |
| a sirene de alerta | na praça da vila (20%, na beira de frente à da banca) e na rotatória (50%); o poste de 8 a 10 com a cabeça e a caixa de comando no pé; as 4 cornetas 40%, 3 com uma caída no pé 20%, o cogumelo 20%, o poste torto 8%, caída com a cabeça no chão 12%; a caixa aberta (os fios cortados) em 40%. Muda e apagada. A da torre do quartel é a do desenho (abaixo) |
| o abrigo de alvenaria | nos pontos de placa da vila (o sorteio de 50%; cabe em ~60%): 3 ou 4 de comprimento, logo depois ou antes da placa, na plataforma de concreto, as paredes de trás e das pontas, o banco de concreto e o teto de laje (ou de telha); de reboco, rachado, tijolo, pintado (amarelo, verde ou a barra azul) ou, na vila da Floresta Morta (1 casa de madeira em 4), das tábuas mortas; inteiro 55%, sem o teto 20%, meio desabado (o entulho solto) 15%, só o banco 10%; o pictograma pintado do ônibus na parede do lado |
| o abrigo da beira da rodovia | na rodovia que chega numa vila (70% de cada ponta de vila, de 200 a 1.400 blocos dela, fora do círculo das duas cidades e mais 40; até 2 por rodovia): a baia de asfalto ou concreto (o aterro na beira), o abrigo atrás dela no quadriculado (o eixo mais perto da rodovia; na 1ª rodada, a rodovia em diagonal o fechava num bloco), de frente para a pista; inteiro 50%, sem o teto 20%, meio desabado 15%, só o banco 15%; a trilha de terra batida até o mato em 50%; longe dos postos (60) |
| a tampa de bueiro | na pista de toda rua (a cada 20 a 50 blocos, fora do meio bloco da laje e só onde a Estrada põe o asfalto: nem a cobertura de chão, nem o buraco, nem a borda esfarelada; a 2ª rodada de fotos achou a da conta sumida na rua coberta de terra): inteira 40%, rachada 25%, afundada 15%, deslocada 15% e SUMIDA 5% (o poço de 1 ou 2 blocos com o anel de concreto, o degrau de ferro e o fundo; raso, sem perigo; perto do metrô vira deslocada); a grelha na sarjeta de cada ponta do cruzamento (40% de cada lado: inteira 55%, entupida 25%, sem uma barra 15%, sumida 5%); a tampa da caixa na calçada de cima inteira (a cada 30 a 60: fechada 50%, aberta e vazia 30%, sem a tampa 20%). O bloco do asfalto e da calçada pelo piso do bioma (o `PISO`) |
| a estação dos compartilhados | nas calçadas da metrópole (6 a 9: perto dos acessos do metrô, 60% de cada um, até a metade delas; o resto nas avenidas, 70% de cada uma; a 60 uma da outra): 6 a 12 travas no meio-fio (as arrancadas sorteadas), o totem (inteiro 20%, a tela estilhaçada 30%, sem o painel solar 30%, caído 12%, só a chapa 8%), a zona dos patinetes de 2 × 4 pintada no chão (a borda, o canto, o pictograma; apagada em parte), o poste de recarga (40%); a bicicleta e os patinetes são do mod Carros (a 3C, pelo `estacoes(trecho)`) |
| longe de quê | das esquinas (a margem do bicicletário), dos postes de luz (o pé e o caído), dos pontos de ônibus (2 blocos), das outras peças (3 × 3), das rodovias (20), da calçada soterrada e do núcleo da queda |

**A calçada de cada lote (◆, CalcadaDosLotes).** Cada prédio dá o pedaço da calçada da rua da fachada dele (a projeção do lote no
trecho); o material sorteado lote a lote (o cimentado de hoje 40%, o ladrilho 15% (4 desenhos × 3 cores), a pedra portuguesa 12% (as ondas
e a geométrica), a lajota 10%, o caco 10%, o concreto com junta 8%, a terra 5%; os pesos variam ±30% por cidade; o sorteio de cada lote é
dele) e o desgaste (inteiro, com peças faltando, rachado, remendado). A `Estrada` troca só o bloco de CIMA da
calçada pelo do lote (a laje fica laje, o cubo fica cubo, na mesma altura: o `CalcadaDoLote` e o `LajeDaCalcadaDoLote`, laje de baixo do
jogo); o topo da calçada pela conta (o `Leito.topoDaCalcada`, o que a Sinalizacao, o LixoNasRuas e o NaCalcada leem) é o de antes; a
sapata dos postes continua de concreto (a sapata aceita as duas lajes: o `BlocosDaRua2R.lajeDeCalcada`). A praça da vila de pedra
portuguesa em 30% (a Construcao) e os cantos da rotatória em 30% (o ObrasDaRotatoria). ⚑ Fora: o degrau entre os lotes.

**O quartel e a delegacia (◆, QuartelEDelegacia, no fim do desenho dos Estabelecimentos, sem sortear com o r do desenho).** O poste de
descida em 50% dos quartéis (no fundo da garagem, a 3 da parede do lado: o cano de latão do chão até o andar de cima, o tapete, o furo na
laje com o guarda-corpo; inteiro 50%, arrancado (o cano deitado no chão da garagem e o furo aberto: o jogador pode cair) 20%, o furo
tapado com as tábuas mortas 12%, só o tapete 10%, o guarda-corpo torto 8%); a sirene no alto da torre de treino em 40% (as 4 cornetas,
3 ou o cogumelo). As paredes de dentro do andar de cima da delegacia de 2 andares: a do hall da escada e a do meio, com uma porta de cada
cômodo.

**A base 11 (os retângulos que as Ruínas publicam, QuartelEDelegacia).** `patioDeTrasDaDelegacia`, `baiasDoQuartel` (da porta de aço de
cada baia ao primeiro obstáculo: a escada, o poste de descida, o entulho; o escritório do lado não é baia), `patioDeTrasDoQuartel`,
`administracaoDoPresidio`, `revistaDoPresidio` e `pavilhoesDoPresidio`: o `Retangulo` no mundo (x0, z0, x1, z1, o y do chão e o eixo),
dentro do lote, o chão firme e livre (o QuartelEDelegaciaTest confere cada um no Volume do mundo).
**Quem lê a base 11 (a frente 2A da decoração, 31/10/2026; nada daqui muda):** a decoração promove os cômodos por ela
(`InterioresDaEmergencia.promocao`): o cômodo do térreo com as células das `baiasDoQuartel` é a garagem dos bombeiros (as baias
reservadas, o caminhão e a mancha de óleo da baia vazia); as salas de cima da delegacia de 2 andares (as paredes de dentro, acima) são o
interrogatório e os investigadores; a `administracaoDoPresidio`, a `revistaDoPresidio` e os `pavilhoesDoPresidio` dão a administração, a
enfermaria, a revista e a oficina do presídio ([[14-a-decoracao]], "A parte 3, a frente 2A").

**Os blocos** (o `BlocosDaRua2R`; as texturas 16 × 16 por código, os modelos e os blockstates do `lab/gera_rua_2r.py`, com a prévia
ampliada): a `sirene_de_alerta` e a `caixa_de_comando`, a `banca_de_jornal` (as partes, a cor, o estado), o `pictograma_pintado` e a
`pintura_no_chao` (a zona e o ônibus, sem letra), a `trava_de_bicicleta`, o `totem_de_aluguel`, o `poste_de_recarga`, a
`tampa_de_bueiro` (o piso, a forma e o estado; o cubo inteiro) e o `fundo_de_bueiro` (o degrau, escalável), o `poste_de_descida`, a
`catraca`, o `portao_de_servico`, a `maquina_de_bilhetes`, o `guiche`, o `portao_sanfonado`, a `calcada_do_lote` e a
`laje_da_calcada_do_lote`. As formas do `PecaDaRua3` guardadas por estado: desde 21/11/2026 (a revisão independente da Alpha), a
cache é pelo `BlockState`, no máximo uma forma girada por estado (antes era pela forma do norte, uma `VoxelShape` sem `equals`: nas 15 peças
sem o `memo`, como o `porta_objetos`, crescia a cada `getShape`, para sempre). A lógica mora na `CacheDeFormas`, que a peça usa: o
`CacheDeFormasTest` a exercita sem o jogo, e o `GameTestsL3.oCacheDasFormasNaoCresce` passa por todos os estados de toda `PecaDaRua3` do
registro, no trem.

### A cerca e a porteira da rodovia (CercaDaRodovia; a decoração parte 3, a frente 3O, 31/10/2026)
O pedido do dono (a lista executável, a §3.17: `cerca_e_porteira`, a ficha LA 18). ⚑ Os números são proposta do agente, para o dono julgar
nas fotos. Uma obra LINEAR no molde da `RedeDaRodovia` (os pedaços pela conta do trecho, o lado, o sorteio próprio: os canais 2300 a 2315);
na `RegraDa3O` de antes, nada.
- **Os pedaços.** Só no meio da rodovia, fora das zonas das cidades (as da rede, mais 40), em pedaços de 300 a 900; 30% com cerca, de um
  lado (10% dos dois); cada pedaço com a distância ao eixo (13,5 a 17,5: fora do talude da pista), 3 ou 4 fios, o tom do mourão (o
  eucalipto cinza 75%, o tratado escuro) e o estado em trechos de 50 a 100: INTEIRA 55%, ARREBENTADA 22% (vãos com um ou dois fios partidos
  pendurados), CAÍDA 10% (os mourões deitados, o arame no chão) e SÓ OS MOURÕES 13%.
- **Os mourões** a cada 3 ao longo do eixo; 3% faltam, 3% são tocos e 4% tombando. O ARAME é desenhado no cliente (o `FiosRenderer`, o
  material ARAME da `FichaDosFios`: o fio enferrujado com as farpas), guardado no mourão de cá de cada vão (o bloco `mourao` é uma
  `PecaComFios`) até o de lá: o que falta deixa o arame pendurado; sem fio no vão que sobe ou desce mais de 2.
- **A porteira** (o bloco `porteira`, no molde da cancela): tentada a cada 400 a 1.000 blocos de cerca (as aceitas, uma a cada ~1.000: a
  ficha pede de 600 a 1.500), onde a cerca corre perto de um eixo do mundo (até 35°) e o vão de 4 está no chão plano (até 2 de desnível):
  os dois mourões grossos e a folha de tábua com a diagonal FECHADA (40%), ABERTA para fora (30%), CAÍDA no chão (20%) ou SÓ OS BATENTES
  (10%); a ESTRADA DE TERRA que entra de 20 a 80 no ermo e some (a terra grossa cada vez mais rala) e a ligação até o talude da pista; em
  20%, o ESTRADO DO LEITE do lado da pista (o tablado de 1 × 2 com 1 a 3 latões vazios e amassados, o bloco `latao_de_leite`).
- **A recusa** (a mesma conta no teste e no mundo): o mourão e a porteira fogem das outras vias (as rodovias, as ruas e o trilho, a 14 do
  eixo), dos sítios (o distrito, a base e os bloqueios, o presídio, o aterro, a subestação, a linha, a mina, a queda do helicóptero, o chão
  da metrópole) e dos prédios (os postos e as ruínas da beira, a 3). No mundo, o mourão só nasce no chão natural (o topo na altura do chão
  cru e o ar em cima: a cratera, o lago e o tronco o recusam). O gancho: `CercaDaRodovia.construir`, no `Estrada.place` depois dos trilhos.
  Os blocos em `BlocosDaCerca`.
- **Medido** (o `Frente3OTest`, 31/10/2026): a cerca em 49,8 km de 135,7 km do meio das rodovias (37%), 6,2 km dos dois lados; 17.929
  mourões (554 recusados, 3,1%; 1.370 deitados), os estados {INTEIRA 10.160, ARREBENTADA 3.856, CAIDA 1.733, SO_MOUROES 2.180}; 41.818 fios
  esticados, 2.806 pontas partidas, 1.653 vãos caídos; 54 porteiras {FECHADA 23, ABERTA 15, CAIDA 8, SO_BATENTES 8}, 7 com o estrado, uma a
  cada 1.037 blocos de cerca: λ 0,75 por caminhada de 10 km (a ficha, ~1). O custo: o plano 0,001 ms por rodovia (guardado), a recusa 0,62
  ms por chunk com mourão; nenhum laço por todos os trechos. A cerca não entra em nenhuma fonte do medidor (o `VariedadeTest` e as catracas
  ficam iguais).

### A rua, a obra, a praça e a rodovia da 3R (a decoração parte 3, a onda 3, a frente 3R, 31/10/2026)
O pedido do dono (a lista executável, `docs/design/estudos/decoracao3/lista.md`: a fita zebrada, §3.1; o cartaz colado e a barricada dos
moradores, §3.9; o andaime com a tela e a caçamba de entulho, §3.15; o coreto, §3.16; a borracharia, a defensa e a cruz, §3.17; e a parte das
Ruínas na linha do táxi, §3.10, o acréscimo do integrador). ⚑ Os números são proposta do agente, para o dono julgar nas fotos. A chave de tudo
é a `RegraDa3R` (cidade): na regra de antes (o ThreadLocal dos testes, e sempre que a regra de antes da parte 3 vale), nada da 3R nasce, e
cada digital volta à de antes, exata. Os sais e os canais são próprios: o `Obras3R` (2400 a 2419), as `Borracharias` (2420 a 2429), a
`Rua3R` (2430 a 2441), a barricada (2442 a 2449), a caçamba de entulho (2450 a 2459) e a `Defensas` (2460 a 2469).

**O fim do projetar (Obras3R.depoisDoEstrago).** O andaime, o tapume, o coreto e os cartazes entram DEPOIS de todo o estrago do prédio, no
Volume já girado, com o sal próprio: no desenho, as células novas mudavam o sorteio do estrago (o entulho que cai), e o limite não fechava.
Assim o desenho cru é o de antes (a queda na metrópole e o medidor não veem nada da 3R) e só as células da 3R mudam. No prédio que a queda
de avião pegou, nada da 3R.
| o quê | onde e quanto (⚑) |
|---|---|
| o andaime com a tela (LA 5 ◆) | na fileira do quintal da frente do esqueleto (a 1 da fachada), em 42% dos de 3 andares ou mais e 22% dos de 2; em cada coluna, até 1 acima do mais alto da fachada que ficou de pé ali (a fachada cortada leva o andaime junto); o tubo de pé de 2 em 2 e nas pontas, a prancha a cada 2 de altura, a tela de fora (verde 55%, azul 30%, laranja 15%); o jeito: inteiro com a tela (12% furada) 32%, a tela só em cima com as tiras penduradas embaixo 20%, sem a tela 14%, desabado de um lado (um terço a metade da largura: os tubos tortos, as pranchas e a tela embolada no chão) 17%, só os dois primeiros níveis 17% |
| o tapume de obra | na frente de 35% dos muros (a casa derrubada), 2 de alto, com o vão do portão no meio (70%); o compensado 45%, o zinco 35%, o compensado pintado 20%; 12% das chapas com uma tábua arrancada; o cartaz colado por cima em 55% dos tapumes, em 45% das chapas deles (de 3 em 3 a mesma imagem; com 45% das chapas de todos os tapumes, 92% saíam com cartaz, acima do teto de 80%; o de baixo rasgado até a altura da mão) |
| o coreto (RU 38) | no meio da praça da vila, pela vocação dela (a da igreja 60%, a da feira 40%, a da escola 35%, a da estrada 20%: a `PlantaDaVila` marca a praça nos andares, 1 o de telha e 2 o de chapa), e no de 20% dos parques da metrópole; a plataforma octogonal de 7 × 7 erguida 1 bloco (a beira de pedra, o piso de ladrilho hidráulico ou de pedra portuguesa: o material da calçada de cada lote), a escada de um lado (60%) ou dos dois, as 8 colunas de ferro pintadas (verde, branca, vermelho-óxido) com o capitel, o guarda-corpo, o forro de tábuas e o telhado em pirâmide de telha (ou de chapa, 35%), o pináculo onde cabe; o estado: inteiro (10% das telhas faltando) 30%, sem o telhado (as telhas no piso) 18%, meio desabado (uma metade no piso e no chão) 18%, faltando 2 ou 3 colunas (o toco; o telhado em volta caído) 16%, a grade arrancada 10%, a escada quebrada 8%. Cabe no Volume de antes (a praça tem 8 de alto). As estantes e o que vai dentro são da decoração (a 3D) |
| o cartaz colado (RU 35) | numa lista à parte do Volume (os colados, como os números: nenhuma célula muda), nas faces cegas do térreo (y 1 e 2) do muro, da casa, do sobrado, do edifício, da loja, da oficina, do galpão, da escola, do mercado e dos pilares do esqueleto: a célula de fora vazia e ao ar, a 2 de uma janela, porta ou grade; o prédio tem 1 grupo com a chance 1 − e^(−n/k) (n as faces; k 80 no muro, 22 na casa e no sobrado, 60 nos outros), às vezes 2; o grupo solitário (35%) ou de 3 a 8, uma ou duas imagens repetidas; a forma pela altura: no y 1 (a altura da mão) rasgado 42%, em camadas 20%, inteiro 20%, desbotado 12%, enrugado 6%; no y 2 inteiro 32%, girado 15%, em camadas 15%, desbotado 22%, enrugado 16%. As 12 imagens são as do painel de anúncio (o mesmo jogo de imagens, num retrato de 10 × 14); os 6 pictogramas de saúde ficam no bloco para a 4S |
| o X da fita na porta da delegacia (EM 5) | em 10% das delegacias: a marca `Volume.PORTA` no desenho dela (nenhuma célula muda) e, na Construcao, o nó dos fios no alto da folha de cá com as duas fitas em X (a base 7) e o de baixo da folha de lá (a ponta que o cliente confere) |

**A rua (Rua3R, à parte da Sinalizacao, dos Bloqueios e da coleta, que ela lê e não muda; guardada por cidade e por rodovia no
`sitioDaVariacao`; o Mobiliario não muda: a `Estrada` a chama depois da coleta). Debaixo de cada peça, a laje da calçada vira o bloco
inteiro de calçada e a laje de baixo da pista (a rua de meio bloco) vira a laje dupla do mesmo material: a 4ª rodada de fotos achou a
barricada, a interdição e a cruz sumidas na rua de meio bloco.**
| o quê | onde e quanto (⚑) |
|---|---|
| a fita zebrada nos bloqueios (EM 5) | em 40% dos bloqueios policiais, entre os cones e os cavaletes de pé vizinhos (de 1,5 a 6,5; 75% dos pares): esticada 35%, frouxa 33%, partida (o pedaço pendurado de um lado) 17%, caída no asfalto 15%; vermelha e branca 60%, amarela e preta 40%; desbotada em 30% dos bloqueios. O nó dos fios no alto do cone de cá, a ponta de lá no mundo (ou pela conta, no chunk vizinho: o cliente a confere e, sem o cone, a fita cai) |
| a interdição do prédio caído | na frente de 12,5% dos prédios com desabamento da metrópole (no máximo uma por rua), na calçada ao longo do meio-fio, de 2,5 antes a 2,5 depois do monte: com a picape (os cavaletes nas pontas, os cones no meio e a fita entre eles; a picape dos bombeiros é do Carros pelo contrato `interdicoes`) 35%, só os cavaletes e a fita 40%, só a fita caída (desbotada) 25% |
| o ponto de táxi (+3R, RU 20) | na frente de 40% dos hospitais, dos shoppings e das estações (a planta da estação; a rua de acesso curta, de 12 a 29, com a margem de 3) e numa ou duas ruas de cada metrópole: de 2 a 6 vagas de 4 na faixa junto do meio-fio (o canto e a linha pintados, o pictograma do carro no meio de cada vaga; 35% apagadas) e a guarita na calçada da primeira (inteira 55%, sem a porta 30%, tombada ao longo da calçada 15%); nunca num ponto de ônibus, numa reserva, num bloqueio, num trecho destruído nem no núcleo da queda |
| o ponto de mototáxi (+3R) | em 32% das praças das vilas (cabe em ~30%; com 25%, 18%): de 2 a 5 vagas da moto pintadas na 2ª fileira de um lado da praça e o banco no fim |
| o cartaz no poste (RU 35) | o anel de papel na altura da mão (o 2º bloco do poste) em 25% dos postes de luz inteiros das avenidas do centro da metrópole (a até 0,55 do raio) e da cruz da vila; rasgado em 40% |
| a cruz de beira de estrada (LA 19) | na rodovia, no bloco da coluna de fora do acostamento (o chão firme da Estrada; no talude, a escada e a laje a recusavam: a 1ª rodada de fotos), de frente para a pista, e nunca onde a defensa está (a mesma coluna: a 6ª rodada achou a cruz caída recusada pela lâmina) nem dentro das cidades das pontas do trecho (o raio e mais 40: lá a coluna é da rua): perto de um poste BATIDO (7% de cada um; a posição é a dos PostesDeLuz, a que o NoPoste do Carros lê), numa curva (a cada 400, a direção virando mais de 12 graus em 80: 20%) e solta (2,5% a cada 1.000); nunca a menos de 300 de outra; a de madeira branca 25%, a de cano 10%, a sem tinta 10%, duas (e a terceira ao lado em 50%) 15%, caída com as flores espalhadas 15%, a capelinha com o nicho vazio 15%, a capelinha sem o vidro com a cera escorrida 10%. Sem nome nem data |
| a barricada dos moradores (LA 40) | a conta é dos `Bloqueios` (o tipo BARRICADA, numa lista à parte, `barricadas()`): em 8,5% das vilas sem o bloqueio policial, numa rua de fora (a ponta mais longe do centro primeiro), a parede atravessada de calçada a calçada com a passagem de 1 ou 2 num lado: a dos carros (os lugares dos carros atravessados, o papel CARRO_DA_BARRICADA, para a 3C; entre eles os pneus, o entulho, os tambores, o portão) 25%, a dos móveis (os lugares dos móveis grandes `moveis()`, para a 3I; entre eles os pallets, o portão arrancado, o alambrado) 20%, a dos pneus e dos tambores (com os sacos de areia) 25%, a rompida (o vão de 3 no meio, um carro empurrado a 45 graus e o que foi espalhado na pista) 17%, a dupla (duas linhas a 6, as passagens dos lados opostos) 13%. As reservas dela entram no fim das do trecho (a Frota descarta o carro que encosta) |

**A coleta: a caçamba de entulho (LA 4; PontosDeColeta, o Tipo.ENTULHO).** Depois de todos os pontos de antes (eles ficam os de antes),
com o sal próprio, na frente de 55% dos esqueletos e de 18% dos muros (a tentativa; a de 3 × 2 cabe em ~40%), no máximo uma por lado de
quarteirão: 3 ao longo da rua e 2 de fundo, na pista junto do meio-fio (60%) ou na calçada, as 6 células livres no mesmo y, a frente para o
meio da rua; a cor (amarela 35, laranja 25, azul 20, verde 15, vermelha 5: o tinto do cliente) e o estado (cheia até a boca 32, pela metade
26, vazia com o fundo enferrujado 16, tombada de lado com o entulho espalhado na pista 12, furada e amassada 14). O ponto é a parte 0; as
outras pelo `celulas(ponto)`. Os ganchos mínimos fora da família: o `NaColeta.colunas` do Carros põe as 6 células nas que o carro evita, e o
`LixoNasRuas.foco` da decoração não faz o foco dela (o foco em volta é da 3I). ⚑ Com a resposta do dono (01/11/2026; o conserto de
05/11/2026): os esqueletos do dado entre 0,55 e 0,62 tentam de novo numa 2ª passada, depois de todas as de antes (a `RegraDasRespostas`):
a caçamba vai a ~20% dos esqueletos, e as de antes e a do muro ficam onde estavam ([[17-o-lixo-e-o-aterro]], "A caçamba de entulho").

**A rodovia.**
| o quê | onde e quanto (⚑) |
|---|---|
| a borracharia de beira de estrada (LA 16) | um lugar novo na `PlantaDaRodovia`, depois dos postos e no fim da lista dos prédios (os postos e o sorteio deles ficam os de antes; quem lê os prédios da rodovia, a cerca, as placas e a pista de terra, foge dela como foge do posto): a cada 1.200 blocos, 80% de tentar; nunca a menos de 600 de um posto, de outra ou da beira de uma cidade; o lote de 10 a 12 por 9 a 11 a 7 do meio da pista, a pista plana, o chão a até 3 do piso; o tipo novo `Predio.Tipo.BORRACHARIA` (a decoração a mobília como a OFICINA do posto); o desenho no `Borracharias` |
| a defensa metálica (LA 17) | na coluna de fora do acostamento da rodovia, um bloco acima dele (`Defensas.naColuna`, chamada da `Estrada` coluna a coluna, com o chão que a Estrada lê; desde a defensa contínua, só na coluna dona de um pedaço da linha): na ponte, no lugar da mureta, em 80% dos pedaços de 64; no aterro alto (o asfalto a 3 ou mais do chão) em 60%; na curva fechada (mais de 25 graus em 40) em 15%. O estado em pedaços de 8: inteira; amassada para fora 8%; arrancada 6% (de 2 a 6 faltando, os postes que sobraram e um pedaço pendurado); a lâmina no chão com os postes de pé 5%; os postes tortos 5%; a ferrugem forte em 25% dos pedaços de 64. Nenhum bloco da pista muda. ⚑ Desde 22/11/2026 é a DEFENSA CONTÍNUA (a frente B3 dos ajustes da Alpha, a seção abaixo): um bloco por pedaço da linha, a lâmina desenhada de junta a junta. Antes, a lâmina olhava para a pista no ângulo dela (o FACING e o ângulo fino de 22,5 graus), e este doc dizia "os blocos vizinhos na diagonal emendam": o medido no save do dono (o escopo dos ajustes, a seção B3) desmentiu; só emendavam a 0°, a 90° e na diagonal exata de 45°. O contrato `amassadas(rodovias, trecho)` dá à 3C os pedaços amassados que existem pela conta (o chão cru do greide no meio de cada um), fora das cidades das pontas (o `Defensas.naCidadeDaPonta`: a 7ª rodada de fotos achou a amassada da conta numa rua da metrópole) |

**Os blocos** (o `BlocosDaRua3R`; as texturas 16 × 16 por código, os modelos e os blockstates do `lab/gera_rua_3r.py`, com a prévia
ampliada; a vitrine `/dd rua3r vitrine`): o `cartaz_colado` (as 18 imagens, as 6 formas), o `cartaz_no_poste`, o `tapume` (com o cartaz
por cima), o `andaime` e o `andaime_caido`, a `cacamba_de_entulho` (3 × 2), a `coluna_do_coreto`, o `pneu_placa` (o pneu comum de hoje, os
`pneus_topo` e `pneus_lado`, pintado de branco: nenhum desenho novo de pneu), a `defensa_metalica`, a `cruz_de_beira_de_estrada`, a
`guarita_de_taxi` e a `vaga_pintada`. A fita é o material da base 7 (sem bloco próprio). Nenhuma letra.

### A defensa contínua (TracadoDaDefensa, FichaDaDefensa, DesenhoDaDefensa; a frente B3 dos ajustes da Alpha, 22/11/2026)
O pedido do dono depois de jogar a Alpha ([[../design/04-ajustes-da-alpha]], o defeito 3): "eles são blocos que não se conectam. Eles são
colocados na diagonal, assim como os trilhos dos trens [...] Eu queria ver a mesma coisa com esses guard rails". A causa (o escopo,
`docs/design/estudos/alpha-jogavel/ajustes-22-11/escopo.md`, a seção B3): a lâmina era a mesma caixa em todo bloco, presa ao meio dele e
girada de 22,5 em 22,5 graus (o limite do JSON: [[../aprendizados/o-giro-do-modelo-so-tem-cinco-angulos]]); a defensa ia em toda coluna da
faixa de fora, e na rodovia torta saía a escada (dois blocos no mesmo x) e o dente de serra (76% das emendas do save abriam); nas subidas,
o degrau de 1 bloco (8%). O conserto é o princípio dos trilhos ([[10-a-ferrovia]]: o dono de cada passo e a emenda pela borda dividida) com
o desenho da lança da cancela e do arame da cerca (a opção B do escopo; o padrão do integrador no `pedidos/B3.md`). A regra geral:
[[../aprendizados/a-linha-em-qualquer-angulo-tem-dono-por-faixa]].

- **A linha** (`TracadoDaDefensa`, conta pura): a paralela em meia-esquadria ao eixo do trecho a |lado| = borda − 0,5 (4,0 na rodovia: o
  meio do acostamento de 1; a linha do poste de luz e da cruz). O vértice i é o ponto do eixo mais σ·L·(n₀ + n₁)/(1 + n₀·n₁).
- **As juntas:** no segmento da linha de eixo maior x, cada x inteiro que ele corta; no de z, cada z inteiro (o começo entra, o fim não). A
  junta sai só dos dois vértices do segmento: os dois vizinhos acham o mesmo número, no mesmo bit, em qualquer chunk.
- **Os pedaços e o dono:** um pedaço vai de uma junta à seguinte. O comum (de um inteiro ao seguinte, a faixa de 1 bloco) tem por dono a
  coluna do ponto da linha no meio da faixa (a até 0,5 da linha: no acostamento). O da troca de eixo (perto de 45°: da última junta de x à
  primeira de z) e o comum cujo dono cairia fora do acostamento escolhem, entre as colunas perto da corda, a primeira no acostamento que
  não é a de um vizinho. Um bloco por pedaço: nunca dois na mesma faixa, nenhuma escada.
- **A existência** (`Defensas.situacao`): a estação do meio entre 8 e o comprimento − 8, fora da cidade da ponta, o `onde` pelo CHÃO DO
  MUNDO da coluna dona (o h, o chão e a ponte que a `Estrada` já leu nela, como antes da B3), o `temNoPedaco` e a `forma` de antes. A
  pista destruída, o pedaço sem dono e a arrancada não têm bloco. ⚑ A 1ª versão (22/11/2026, o merge da junção 30) decidia pelo chão
  cru do greide (o `getBaseHeight`): a revisão da junção 30 achou que ele não vê os carvers (o cânion, a ravina) nem as crateras, e a
  defensa sumia das pontes deles (a curva torta do print perdeu um pedaço, que virou mureta); e que ele custava ~2 ms por coluna dona de
  toda rodovia (~32 medidas por chunk, ~64 a 200 ms). O chão do mundo da própria coluna não custa nada e vê a ponte que a Estrada fez.
- **A ficha** (`FichaDaDefensa`, no block entity do dono, o `DefensaBlockEntity`): a entrada, o meio e a saída (relativos ao bloco), o
  NÍVEL (o greide contínuo + 0,75: a pista com a laje, a ±4 px; a lâmina sobe sem degrau), a normal para a pista em cada junta (a
  meia-esquadria: o canto de um é o do vizinho), o amassado (a amassada e o poste torto como um afundamento contínuo, o seno do pedaço de
  8: ⚑ proposta do agente), o fim PADRÃO de cada ponta (o que vale sem o vizinho), o bloco dono de cada vizinho e o poste. A ficha não lê
  o chão do vizinho: o chunk dele pode nem existir.
- **Os fins, pelo vizinho que está** (no cliente, o `DesenhoDaDefensa.fim`, conferido a cada 40 tiques): as duas lâminas de pé
  CONTINUAM; o vizinho estragado (o só o poste, a pendurada, a deitada) dá o CORTE (a deitada nunca continua: ela fica no chão do próprio
  bloco, e na subida o vizinho está um bloco acima; cada pedaço caído fica tampado); sem o vizinho, o padrão da
  ficha: o CORTE se ele é estrago pela conta pura (a arrancada que falta, a pista destruída), a PONTA se não (a lâmina desce até o chão: o
  trecho acaba, ou a coluna é de outra estrada, ou o jogador a quebrou). O chunk do vizinho ainda não carregado: continua. Os dois lados de
  uma emenda acham o mesmo. A colisão (o servidor não confere o vizinho) é a das duas pontas continuando.
- **Os postes:** um a cada 2 pedaços (a faixa par; o da troca sempre), como nas defensas de verdade; o só o poste e a pendurada, o deles.
- **O bloco** (`DefensaMetalica`, a `PecaDaRua3` com o `EntityBlock`): o estado `continua` (o da geração) tem o modelo vazio; o de antes
  (os saves velhos, a vitrine, o item) fica com o modelo de antes. A forma de colisão segue a corda (as caixas do `DesenhoDaDefensa`,
  guardadas no block entity; a forma dinâmica); a luz, a oclusão e o apoio não leem o block entity (o fio da luz e o da malha).
- **O desenho** (`DefensaRenderer`, pelo `DesenhoDaDefensa`, puro): a lâmina de 2 px de junta a junta pelo meio, de 5 a 10 px acima do
  nível, de 3 a 5 px da linha para a pista; o poste de C atrás dela. A seção de cada junta é cortada pela linha da faixa (o x ou o z inteiro
  da junta, pela direção da linha ali; os dois vizinhos cortam igual): a lâmina de um dono não sai da faixa dele (antes, a quina passava
  até 0,23 bloco para dentro da coluna seguinte: na ponta, no cubo da mureta); a ponta que não continua recua 0,005 (a tampa fora do
  plano da face do bloco vizinho). UMA passada (o recorte das entidades no atlas dos blocos, sem o descarte
  das faces de trás): a ferrugem é a outra textura ([[../aprendizados/o-iris-inverte-as-passadas-do-block-entity]]). A `GuardaDoQuadro` e
  até 256 blocos (a defensa some só com o chão).
- **A mureta** (a revisão da junção 30): na ponte, a outra coluna do acostamento num pedaço com a defensa (o naColuna dá null porque
  ela não é a dona) fica SEM a mureta (`Defensas.semMureta`: o pedaço da linha que passa por ela, o `TracadoDaDefensa.daColuna`, tem o bloco
  pelo chão dela); antes, o cubo de concreto ficava atravessado pela lâmina (de 3% das colunas do acostamento a 15° a 28% a 44°). A mureta
  fica só nos pedaços sem a defensa (as pontes sem ela, 20%, e os vãos da arrancada), como antes da B3.
- **O poste de luz** no trecho com a defensa: some, como antes (o padrão do integrador). Antes sumia porque a lâmina não era firme por
  cima (`Estrada.postes`); agora é a mesma regra da mureta (`Defensas.tiraOPoste`: o pedaço da linha que passa pela coluna do poste tem o
  bloco pelo chão dela, o que a `Estrada` leu antes de construí-la). A conta dos postes e dos fios não muda (⚠ o fio do vizinho de um poste
  tirado acaba no meio do vão: já era assim antes da B3; está na lista do depois).
- **O custo da geração:** nenhuma medida do chão cru (o `Rodovias.custo()`); o traçado é conta de geometria (~35 pedaços por coluna do
  acostamento, sem mundo).
- **As provas:** o `DefensaContinuaTest` (o traçado sem escada nas rodovias do hash, a junta pelos dois vizinhos em janelas diferentes, a
  ficha pelo NBT, os fins pelo vizinho, e o conjunto com a Estrada: as colunas de verdade dela numa ponte em toda a rodovia, nenhum cubo da
  mureta nem poste de luz onde a lâmina passa, os cantos de cada emenda, a altura sem degrau e nenhuma medida do chão cru); o roteiro `ajuste-b3-defensa`
  (o mundo novo da semente do dono: a reta, a curva torta do print, a subida, a ponte e a amassada, de perto e de longe, ANTES e DEPOIS, e o
  FPS na ponte no Baixo e no Ultra, com a máquina sozinha) e a prancha da frente ([[05-ferramentas-de-teste]]).
- **O medido em 22/11/2026:** o `DefensaContinuaTest` nas 13 rodovias do hash: 48.048 pedaços, 12 da troca de eixo, nenhum sem dono,
  repetido ou fora do acostamento; 47.263 juntas iguais pelos dois vizinhos. O conjunto com a Estrada (depois da revisão da junção 30: as
  colunas da Estrada em 2.608 chunks, a ponte em toda a rodovia): 26.404 donas, 3.433 colunas do acostamento sem a mureta e 14.217 com
  ela; nenhum ponto da lâmina dentro de um cubo da mureta; 23.722 emendas com o pior canto a 6e-8 bloco; a maior inclinação 0,334 (a do
  greide); 234 dos 410 postes de luz tirados e nenhum onde a lâmina passa; nenhuma medida do chão cru. No jogo (o roteiro
  `ajuste-b3-custo`, o mesmo caminho num mundo novo da semente do dono): o main fez 26.566 medidas do chão cru em 55,9 s; o ramo, depois
  da revisão, 24.745 em 53,4 s (a diferença é a dos chunks que cada rodada gera; a defensa não soma nenhuma). O FPS na ponte com o código
  final: 483 no Baixo (1,86 ms) e 49,1 no Ultra (19,8 ms), dentro das rodadas de antes. O FPS na ponte (x -6305, z 981; o `medir_fps 20` livre, a janela de 854 × 480, a
  placa integrada), duas rodadas de cada lado: no Baixo (247 chunks), ANTES 442 e 503 FPS (a mediana 2,06 e 1,81 ms), DEPOIS 428 e 472
  (2,14 e 1,95 ms); no Ultra (935 chunks, o shader), ANTES 39,5 e 42,9 (24,3 e 22,7 ms), DEPOIS 50,2 e 45,8 (19,1 e 21,3 ms). A diferença
  fica dentro da variação entre rodadas do mesmo lado (13% no Baixo): o desenho da lâmina não pesa de um jeito que a medida veja. As
  pranchas: `docs/design/estudos/alpha-jogavel/ajustes-22-11/b3-defensa-1.jpg` (a reta, a curva torta e a subida) e `b3-defensa-2.jpg`
  (a ponte, a amassada e o Ultra), ANTES à esquerda, DEPOIS à direita, no Baixo.
- **Fora:** os bloqueios militares nas rodovias tortas (a concertina, as barreiras e os sacos, em 4 direções e em escada:
  `BloqueiosMilitares`) têm o mesmo defeito; ficam na lista do depois. A mureta das pontes sem defensa (20%) é de blocos cheios.

### A varanda larga da casa (Varandas3D; a decoração parte 3, a onda 3, a frente 3D, 05/11/2026)
O único gancho da frente 3D nas Ruínas (a linha `quintal_e_varanda`, CO 36 ◆; ⚑ proposta do agente, para o dono julgar nas fotos): a
varanda de hoje do `Arquiteto.casa` (os dois pilares e a laje de telha sobre a porta) é só o abrigo da porta, e ali é o caminho; a LARGA
corre a fachada: a laje de telha (`TELHA_LAJE`) no y 3 na fileira do quintal colada na fachada, presa na parede (só onde ela ficou de pé no
y 3 ou no 4), os pilares (`PILAR`, do y 1 ao 2) nas pontas de cada trecho, ao lado da porta (o caminho dela fica livre) e a cada 3; os
trechos de 3 ou mais. Em 30% das casas (`VARANDA_LARGA`; o desenho ainda recusa o quintal raso e a fachada caída), DEPOIS de todo o estrago
e de todo o sorteio do prédio (uma linha no `Arquiteto.projetar`, depois do `Obras3R.depoisDoEstrago`), com o sal próprio
(`SAL_DA_VARANDA`, os canais 3300 e 3301): o desenho cru e o sorteio do estrago ficam os de antes, e só as células da varanda mudam. Na
regra de antes (`Varandas3D.naRegraDeAntes`; o `RegraDa3D` da decoração a liga junto) e no mundo sem a parte 3, nada; no prédio que a queda
de avião pegou, nada (como a 3R). A decoração lê o Volume: o CHAO embaixo e a laje de telha em cima é a VARANDA (a cadeira de fio, a rede
entre os pilares, a churrasqueira de ferro; em [[14-a-decoracao]]). A prova é o `Varandas3DTest`: na regra de antes, as 600 casas da amostra
dão a digital do main 2abd32d7, exata (`0xDFF02807E643D8ED`, medida num worktree temporário do main); com ela, só a fileira da fachada muda,
só para a laje de telha e os pilares, onde antes havia o vazio ou a varanda pequena, só nas casas. Medido (06/11/2026): a varanda larga em
102 das 600 casas (17,0%: o sorteio de 30% menos o quintal raso e a fachada caída), 807 células de laje de telha e 698 de pilar. A varanda
não cobre a coluna do cartaz colado da 3R (a célula de ar colada na parede: o `Volume.colados`); por isso as provas das Ruínas que comparam
os desenhos com e sem uma regra (o `HidrantesTest.asDigitaisDaParte3`, o `CorteDaQuedaTest.semCorteODeHoje`, o
`QuedaNaMetropoleTest.asOutrasDezenoveFicamIguais`, o `Frente3RTest`) rodam na regra de antes dela, como já rodavam na da 2R e na da 3R.

### As juntas do poste (JuntasDoPoste, PecaDoPoste; o pedido do dono de 07/10/2026)
O dono, ao aprovar o M4A1 ([[../design/01-capitulo-1-ambientacao]], "O M4A1 visto pelo dono, e os ajustes antes do
M4A2"): "O bloco de poste horizontal não se liga ao vertical, assim como o bloco do semáforo não se conecta ao poste
horizontal. Embora sejam objetos diferentes, eles deveriam se unir de forma semelhante aos trilhos, o que é crucial".

**O defeito.** O poste é um cano de 4 px no meio do bloco (6 a 10) e vai até o alto dele; o braço (o POSTE deitado) é o
mesmo cano na MEIA ALTURA do bloco vizinho (y 6 a 10), de face a face. No cotovelo sobravam 6 px de vão entre a face do
poste e o começo do braço, e o poste passava 6 px acima dele; a luminária (11 a 16 do bloco de baixo) ficava 6 px abaixo
do braço; o poste caído da rodovia era o POSTE deitado, 6 px no ar. O JuntasDoPosteTest mede os dois (o controle: 6 px
e 6 px).

**O conserto, como as cercas e o trilho.** A peça de cada lugar sai da vizinhança no PLANO (nunca no mundo, e por isso
sai igual seja qual for o chunk gerado primeiro), pela regra única `JuntasDoPoste.junta`; a Sinalizacao (o
`Sinalizacao.ligar`, em cada semáforo e em cada abrigo), os postes de luz (`PostesDeLuz.pecas`) e os postes dos lotes (o
Construcao, pelo desenho do prédio: `JuntasDoPoste.doVolume`) perguntam a ela:

| peça | onde | como encosta |
|---|---|---|
| cotovelo | o alto do poste sem poste em cima, com um braço ao lado na mesma altura (e o fim da barra em cima de um poste, a trave do gol) | o cano sobe até 10 (o alto do braço) e o toco sai até a face do bloco na seção 6 a 10: o braço do vizinho começa ali, 0 px de vão; nada passa do braço mais que a luva (0,5 px). Três desenhos sorteados pela posição: a luva na dobra (2), a mão-francesa, a escora de 2 px a 45° do poste ao braço (2), e o liso (1) |
| ponta | o fim do braço onde pende a cabeça ou a luminária (no semáforo, sempre: a abraçadeira fica vazia sem a cabeça) | o cano vem da face do lado do poste e acaba 2 px depois do meio, com a tampa (3) ou aberta (1); a abraçadeira no meio (5,5 a 10,5, z 7 a 9) recebe o gancho da cabeça (y 16 a 22 do bloco de baixo) e o pescoço da luminária: encostam (0 px) e cabem nela |
| abraçadeira | o meio do braço com uma cabeça embaixo (a segunda da avenida) | o braço inteiro com a abraçadeira |
| partida | a ponta do braço do semáforo torto que caiu com a cabeça | o cano rasgado: pendendo 22,5° com as lascas, ou reto com as lascas em alturas diferentes |
| toco | o toco do poste de luz (o de cima), o do semáforo caído e o do sumido; desde a revisão de 07/10/2026, o alto do poste partido dos lotes (o TOCO_DO_POSTE do desenho: o estacionamento, o parque, a praça, a plataforma) | o cano de 8 a 12 px com as lascas para cima (dois desenhos); o FACING vira as lascas para o lado em que o resto caiu (no caído, o lado escolhido para a queda; no lote, o do braço que se foi) |
| caído partido / arrancado | o primeiro pedaço do poste caído (o de luz e o do semáforo) | no chão (y 0 a 4); o partido volta 6 px para o bloco do toco e encosta na face dele (0 px), com o cano rasgado; o arrancado (o semáforo sem toco, 40%) leva a chapa da base em pé na raiz |
| cruz | o poste com dois braços opostos (a cruz da igreja) | o cano inteiro com os dois tocos até as faces |

- A **luminária** tem a propriedade `presa`: teto (a de sempre: o túnel do metrô, a laje, o aeroporto), braco (o pescoço de
  2 px de y 16 a 22 sobe até o braço e entra na abraçadeira da ponta) e poste (sentada no alto do poste: o soquete na
  seção do cano, o globo e o chapéu; a da praça das vilas, que antes ficava 11 px acima do poste). A Estrada e o
  Construcao escolhem pela vizinhança; posta à mão, ela olha o bloco de cima e o de baixo.
- O **poste torto** (o amassado do semáforo e o batido do carro) ganhou o colar amassado na dobra: o giro de 22,5° ou 45°
  em volta do pé abria uma cunha de até 1,4 px em cima do toco.
- As **cabeças do semáforo** já tinham o gancho até o fundo do braço (y 22) e as tortas balançam com o pivô ali (y 22):
  agora o gancho entra na abraçadeira.
- O bloco `peca_do_poste` não tem item (só a geração põe) e, quebrado, solta o POSTE. A ferrugem é a da textura do poste.
- Os modelos saem do lab/gera_mobiliario.py ("as juntas do poste" e "a luminária presa"; a conferência dele reprova a UV
  fora de 0 a 16, porque o pedaço que passa do bloco pegaria o sprite vizinho do atlas). A prévia sem o jogo: `python
  lab/previa_blocos.py rua|semaforo|quebrados|abrigo|lotes|antes` ([[01-ambiente]]); no jogo, `/dd postes N` e os tipos
  novos do `/dd ir_rua` ([[05-ferramentas-de-teste]]).
- O mastro da passagem de nível ([[10-a-ferrovia]]) não tem braço: o sinal e a cruz trazem o próprio pedaço do mastro,
  alinhado com o POSTE de cima e de baixo. A placa de rua (a haste de 2 px atrás da chapa) e os pilares do abrigo com a
  cobertura já encostavam; o abrigo só com a estrutura (a viga) é que ganhou o cotovelo.
- Ficaram de fora, nesse dia, os outros escritores (a rotatória, o aeroporto, o metrô, a passagem de nível): vieram logo
  depois, em "As juntas em toda parte", abaixo.
- **A revisão de 07/10/2026** (achados da revisão do código, conferidos e consertados):
  - a escora da mão-francesa (um dos três desenhos do cotovelo) desce 2,7 px no bloco de baixo, do lado do braço, que é o
    lado para onde a cabeça sentada olha. Na rua sem o bloco a mais, a cabeça ficava logo abaixo do cotovelo (y do pé + 3,
    o braço em + 4), e a escora cortava a pala de cima dela. Agora a cabeça sentada fica pelo menos um bloco de cano
    abaixo do cotovelo (`Math.min(pé + 3, topo - 2)`: nesse caso, a 2 do pé). O desenho é sorteado pelo blockstate
    conforme a posição, por isso o conserto é na altura, não no modelo;
  - o toco do semáforo caído recebia o rumo de quem chega antes de se saber para onde o poste caiu (em parte dos casos,
    as lascas apontavam para o lado errado); agora ele entra depois da escolha do lado da queda, com o rumo dela, como o
    do poste de luz;
  - o bloco `peca_do_poste` ganhou o nome nos dois idiomas ("Peça do Poste", "Lamp Post Joint"; o NomesDosBlocosTest
    confere que todo blockstate do mod tem nome);
  - os postes partidos dos lotes (os de 2 ou 3 blocos, sem braço: uns 30% no estacionamento, no parque e na plataforma, e
    a praça com 2) acabavam cortados retos e pareciam pilaretes ao lado do toco da rua. O desenho agora marca o alto
    partido com a peça TOCO_DO_POSTE (`Estabelecimentos.postePartido`, sem sortear nada: o resto do lote não muda), e o
    Construcao escreve o toco com as lascas. Debaixo de alguma coisa (o telhado do abrigo da plataforma), o cano chega
    inteiro e a segura. O mastro da bandeira, as antenas e os postes das cercas não entram (não estão partidos).

### As juntas em toda parte (o resto do pedido do dono de 07/10/2026)
Depois das juntas do poste da rua, alguns escritores ainda faziam o poste do jeito de antes, e o defeito que o dono viu
continuava neles. Agora todos usam as peças e a regra única (os números novos são proposta do agente, ⚑):

| quem escreve | o que era | o que é |
|---|---|---|
| a rotatória (`Rotatoria.poste`, `ObrasDaRotatoria`): os 8 postes da calçada de fora e os dos cantos | o POSTE reto até o alto, o braço deitado no vizinho (6 px de vão), a luminária no teto do bloco (6 px abaixo do braço), o toco cortado reto, o caído flutuando 6 px acima da calçada | as peças dos postes da rua (`PostesDeLuz.pecas` pelo estado, a altura, o rumo de fora e o da queda): o cotovelo, a ponta com a luminária pendurada pelo pescoço, o toco com as lascas, o caído no chão com o pé partido encostado no toco (as lascas para a queda), o dobrado (o batido da rua). O plano ganhou os materiais PECA_DO_POSTE (a forma × 4 + o rumo) e POSTE_CAIDO, e a LUMINARIA diz onde está presa; os estados, os dados e os objetos são os mesmos |
| o aeroporto (`ChaoDoAeroporto`, `PlantaDoAeroporto.pecas`; o como, em [[12-os-aeroportos]]) | os mastros com 3 luminárias do teto soltas em volta do alto (10 px longe do cano; a do lado do chunk vizinho não nascia); o toco, a biruta e a luz de aproximação quebradas cortados retos; o mastro e a biruta caídos com o POSTE deitado na meia altura e a luminária do teto na ponta | a COROA do mastro inteiro: a cruz no alto com a ponta dos dois lados e a luminária pendurada em cada ponta; em 55%, a segunda barra logo abaixo, no outro eixo (4 luminárias); cada luminária cai em 25% e deixa a abraçadeira vazia. O toco com as lascas no alto do partido. O caído: o toco, o pé partido e o cano no chão, e a luminária caída (presa no chão) na ponta do mastro deitado inteiro. O poste partido da cerca (o trecho só com os tocos) com as lascas |
| o metrô (`PlanoDoMetro.totem`, `ObrasDoMetro`; [[11-o-metro]]) | o totem caído: o POSTE deitado na meia altura, com o pé no chão do lote, que fica até 1 bloco fora do patamar | arrancado e deitado no patamar: o pé com a chapa da base (encostada na coluna onde ele ficava), o cano no chão e o painel |
| a passagem de nível (`SinalizacaoDaPassagem`, `EscritorDaPassagem`; [[10-a-ferrovia]]) | o mastro sem o topo cortado reto | o alto é o toco com as lascas para o lado em que o topo caiu (sem a peça deitada, para longe do trilho) |

- **A luminária caída** (a propriedade `presa` ganhou o chao): a caixa tombada de lado no chão, o vidro para um lado e o
  pescoço arrancado para o outro; a torta, girada 22,5°, e as duas em 4 giros, sorteados pela posição. O modelo sai do
  lab/gera_mobiliario.py; a peça LUMINARIA_CAIDA do `PostesDeLuz.Parte` (só o aeroporto a usa).
- **O inventário** (todo uso direto do POSTE, da LUMINARIA, do POSTE_TORTO e do POSTE_CAIDO, 07/10/2026), o que ficou
  como era e por quê:
  - os pilares e o braço do semáforo e do abrigo (`Sinalizacao`, `Mobiliario`), os postes de luz das ruas (`Estrada`,
    `PostesDeLuz`) e os postes dos lotes (`Construcao`, pelo desenho: o estacionamento, a praça, a igreja, o parque, a
    estação, a plataforma, o pátio de carga, o terminal): já estavam nas juntas (acima);
  - o mastro da passagem de nível inteiro e o pé da passagem sem cancela: sem braço, o sinal e a cruz trazem o pedaço do
    mastro; o pé de baixo segura o resto;
  - a cerca do aeroporto (o poste inteiro, a cada 4) e as cercas dos lotes: o poste da cerca, inteiro, sem braço; o alto
    reto é o dele (os tocos da cerca do aeroporto é que ganharam as lascas);
  - o poste da biruta de pé e o de aproximação inteiro: sem braço; a biruta (o pino de 2 px) e a luz de pista (a base de 6
    px) sentam no alto do cano;
  - o totem do metrô de pé: o cano com o painel (um bloco inteiro) em cima;
  - o POSTE deitado dos cabos do metrô (ao longo do túnel, na passarela) e a luminária do túnel (no teto do túnel, que
    encosta nela): não são postes, e a luminária de teto é a de sempre;
  - as antenas (o POSTE com o vergalhão em cima), o cano da fonte e as bicas dos monumentos, o corrimão do aeroporto: não
    são postes de luz (o desenho do prédio; o Construcao passa pela regra mesmo assim);
  - os modelos que desenham o POSTE por dentro (o para-choque da ferrovia, o mastro da cancela no CancelaRenderer): não são
    blocos;
  - o mod dos carros só lê os postes (o batido no poste, os desvios), não escreve.
- **Os testes** (na conta, pelo PLANO de cada escritor, nunca pelo mundo): a conferência das juntas (`ConferenciaDasJuntas`,
  dos testes: a grade das peças e as regras: todo braço chega no cotovelo virado para ele ou na cruz e acaba na ponta ou na
  partida; todo cotovelo tem o braço na frente e o cano embaixo; toda luminária presa no braço, no poste ou no chão; todo
  cano em pé termina em alguma coisa, nunca cortado reto; nada em cima do toco; o pé do caído partido no chão e encostado
  no toco, com as lascas para a queda; todo cano caído no chão e chegando no pé). O ConferenciaDasJuntasTest prova que ela
  reprova os postes de antes (o inteiro, o toco, o caído, o mastro e o mastro caído de antes) e aprova os da rua, e que a
  luminária caída encosta no chão em todos os giros. O RotatoriaTest, o PlantaDoAeroportoTest, o PlanoDoMetroTest e o
  SinalizacaoDaPassagemTest a usam (abaixo, "Medido").
- **As fotos** (para o integrador): `/dd postes 16` a `24` (a vitrine: as coroas, o toco, o caído, a biruta caída, a luz
  de aproximação quebrada, o toco da cerca, o totem caído e o mastro sem o topo), `/dd metropole ir` com poste_inteiro,
  poste_toco, poste_caido, poste_torto, poste_sumido e poste_do_canto, e `/dd aeroporto ir` com mastro, mastro_inteiro,
  mastro_toco, mastro_caido, biruta_caida, aproximacao_quebrada e cerca_toco ([[05-ferramentas-de-teste]]). Sem o jogo:
  `python lab/previa_blocos.py aeroporto` e `outros` (os postes da rotatória são os da rua: a cena rua).

**Para o mod dos carros:** Rodovias.sinalizacaoDe(trecho) acha a sinalização de uma rua ou rodovia;
nela, pontosDeOnibus(trecho) dá cada ponto ({estação, comprimento, lado, abrigo}) para o ônibus parado,
e reservas(trecho) os retângulos ({estação de, até, lado de, até}) onde há peça do mobiliário (na rodovia, desde o
M4A1a, também as da cancela da passagem de nível);
bicicletarios(trecho) dá cada bicicletário ({estação do primeiro arco, arcos, lado, coluna, os inteiros}) para a
bicicleta presa ([[09-os-carros]]).

### A queda de avião dentro da metrópole (M4A2h)
O pedido do dono (10/10/2026, [[../design/01-capitulo-1-ambientacao]], "A queda de avião dentro das metrópoles"; a memória
[[queda-na-metropole]]): um avião grande caindo dentro de 1 em cada 20 metrópoles, "quando a cidade já está de pé", "levando tudo
com ele"; o ermo fica como está, sem mod novo. As respostas dele ao plano (10/10/2026): manter 1 em 20; o "muito destruída" é o
"Degradê em volta do rasgo"; a silhueta do avião na fachada, "em poucas quedas". O estudo, o plano e a crítica estão em
`docs/design/estudos/m4a2h/` (onde o plano e a crítica divergem, vale a crítica). Todo número que não é do dono é proposta do agente
(⚑), para calibrar na medida e julgar nas fotos.

São cinco partes: **a**, o plano (abaixo, feita em 10/10/2026); **b**, os prédios cortados (o Arquiteto); **c**, o chão, os postes e o
mobiliário; **d**, o avião e os carros, no mod Carros ([[13-os-avioes]]); **e**, as ferramentas e o roteiro ([[05-ferramentas-de-teste]]).
Até a parte b, o jogo não mostra o avião nem o rasgo: o plano é só conta. Na cidade da queda já aparecem o degradê (as fichas dos
prédios em volta do caminho, mais destruídos) e a falta das explosões tiradas da faixa; as outras 19 de cada 20 são as de antes, bloco
a bloco.

#### O plano da queda (QuedaNaMetropole, FaixaDoAviao; M4A2h-a, 10/10/2026)
- **Onde roda:** é o passo 6 da planta da metrópole (`PlantaDaMetropole.de`, depois das explosões): conta pura, uma vez por cidade,
  dentro do mapa das plantas do Rodovias, nenhum bloco. O `queda()` da planta devolve o plano, ou null: nas outras 19 de cada 20 E na
  sorteada que não achou lugar em nenhum jeito (a segunda revisão da parte a, 10/10/2026: o plano sem lugar não tem linha, e a API dele
  dava NullPointerException; a planta dele é a de antes, nada trocado nem tirado). É o contrato de b, c e d: `queda() != null` é a
  cidade com o avião. O `quedaSorteada()` mostra também o sem lugar, só para as medidas e o `/dd metropole quedas` (dele, só o resumo
  responde: os motivos das recusas, o jeito, a família). O
  Rodovias passa à planta o sítio do aeroporto da metrópole (pedido antes, como as rodovias: um computeIfAbsent nunca chama outro no
  mesmo mapa) e as rodovias da cidade (`rodoviasDaCidade`, com o acesso do aeroporto). A planta sem o Rodovias (os testes antigos) usa
  as regras do jogo e nenhum aeroporto.
- **Quem tem:** o dado da semente da metrópole com o sal próprio (`SAL_QUEDA_NA_METROPOLE`), no canal 1650, abaixo de 1/20. É só a
  ficha: sem a queda, nenhum outro sorteio da cidade muda (o hash de antes confere: abaixo, "Medido").
- **A chave "todas"** (o mundo de teste em que toda metrópole tem a queda; a crítica, 9): fica NO MUNDO, nunca num estático. É a
  `ChaveDaQuedaNaMetropole` (os dados salvos do overworld, no arquivo `devilsden_queda_na_metropole`, as etiquetas `toda_metropole` e
  `rodovias_nasceu`), desligada no mundo novo; só o mod dev a liga (a parte e). Desde a revisão da parte a (10/10/2026):
  - **lida na thread do servidor**, no `ServerWorldEvents.LOAD` do mundo principal (o `DevilsDenRuinas` registra): o armazém dos dados
    salvos do 1.20.1 (o `DimensionDataStorage`) é um HashMap sem trava, e lido das threads da geração ele corria com o autosave e com o
    `EstadoDoClima` da Atmosfera. O LOAD vem antes de qualquer chunk (o `MinecraftServer.createLevels` põe o mundo no mapa e a Fabric
    chama o LOAD ali; o `setInitialSpawn` e o `prepareLevels` vêm depois). O Rodovias, de qualquer thread, só lê a chave que ficou
    guardada, uma vez, quando nasce, e marca `rodovias_nasceu` no arquivo (o `setDirty` pela thread do servidor); o `regrasDaQueda()`
    diz como ficou;
  - **o `ligar` só no mundo novo** (no LOAD do mundo de teste, antes do `setInitialSpawn`): recusa o mundo com a marca do nascimento, o
    mundo já inicializado (o level.dat; o mundo reaberto, mesmo o de antes da marca) e o Rodovias vivo nesta sessão (`podeLigar`, a
    conta pura). Antes, só o Rodovias vivo na memória recusava, e o mundo reaberto numa sessão nova, sem nenhum Rodovias até o primeiro
    chunk novo, deixava ligar a chave com as metrópoles já em parte geradas sem a queda;
  - **a ligação pura** (a segunda revisão, 10/10/2026): o `ligar(ServerLevel)` e o nascimento do Rodovias só tiram do mundo três valores
    (a chave guardada no LOAD, o `Rodovias.jaNasceu`, o `isInitialized` do level.dat) e passam pela conta pura com a chave inteira:
    `ligar(chave, o Rodovias vivo, o level.dat, as recusas)` e `aoNascer(chave, o servidor)`. As recusas do jogo são todas (`RECUSAS`); só
    a prova do teste passa as de antes;
  - **o teste** (ChaveDaQuedaNaMetropoleTest): o arquivo salvo e lido (a chave e a marca), a regra do mundo novo e a ligação inteira com a
    chave lida do arquivo (o mundo novo liga; o Rodovias nasce, marca e lê a ligada; o mundo reaberto continua ligado e não liga de novo;
    o do pack reaberto não liga, e a recusa não mexe na chave; sem a chave do LOAD, a desligada). A prova é a própria produção com as
    recusas de antes (só o Rodovias vivo), que liga o mundo do pack reaberto (antes da segunda revisão, a prova era uma cópia da regra
    antiga escrita no teste). Também o Rodovias com e sem a chave e o fonte sem estático mutável. Os três valores que o mundo devolve
    (a leitura no LOAD, a marca salva no jogo, o level.dat) ficam para o roteiro da parte e (o mundo da chave reaberto).
- **O avião:** a família (o jato largo 40%, o médio 30%, o turbo-hélice 20%, o regional 10%; na cidade com aeroporto, metade das quedas
  tem a mistura de famílias do aeroporto e o destroço do lado dele, a ±60° do rumo da cerca), a variante (os tonéis, o comprimento e a
  meia envergadura dos modelos do Carros: a `FaixaDoAviao`, que dá a silhueta de cada lâmina, a fuselagem, o motor, a asa e a deriva,
  com o miolo e a casca; desde a integração, também onde cada lâmina e o tonel da asa ficam atrás da ponta do nariz, por variante, tirados
  do desenho), a força e o fogo (80%; o centro, desde a integração, nunca mais perto de S que a ponta do nariz até o tonel da asa).
- **O jeito e o caminho:** pela avenida (35%), pela grade (45%) ou o mergulho (20%). Até 48 lugares por jeito, cada um com os seus
  sorteios (o lugar k é o mesmo se o k − 1 não serve); sem lugar no jeito sorteado, os outros (a crítica, 3). Na segunda metade das
  tentativas, o deslize encolhe e o rumo da grade fica livre. O destroço principal planejado D fica a 0,15 a 0,65 do raio, num
  cruzamento de avenidas (50%), de avenida com rua (30%) ou num parque ou estacionamento (20%); a descida, de 5 a 10° na avenida, de 4
  a 8° na grade e de 25 a 50° no mergulho; o deslize de T a D, de 70 a 250 pela família. A linha: a entrada E (onde a linha passa 130
  acima do chão, ou sai do círculo), o toque T, D e a parada S.
- **O longe de quê** (a tabela 3.3 do plano, na UNIÃO do que a queda escreve ou põe: o núcleo, os montes, a faixa das peças e a zona à
  frente de S, o campo do mergulho; a crítica, 3 e 4). Cada regra pode ser desligada só na prova de um teste, nunca no jogo:

| regra | o que pede |
|---|---|
| BORDA | nada da queda além do raio − 24 (o chão aplainado inteiro) |
| PRACA | nada no quadrado da praça mais 4 |
| `VOO_SOBRE_A_PRACA` | o ponto mais baixo da silhueta girada a 17 + 4 ou mais acima do chão do centro (o monumento mais alto) |
| ESTACOES | o que cava a 12 ou mais das caixas das estações do metrô |
| RESERVAS | o que cava e os montes a 2 ou mais das reservas dos acessos do metrô |
| `CRATERA_LONGE_DO_METRO` | a cratera do mergulho a 3 ou mais de todo túnel |
| RODOVIAS | a 16 mais a meia largura, ou mais, do pedaço de pé das rodovias que chegam (com o acesso do aeroporto) |
| `LINHA_ACIMA_DO_CHAO` | o fundo da silhueta girada acima do chão da planta até T (a folga cresce com a distância até T, até 2) |
| `CHAO_CRU` | a linha antes de E (o ponto mais baixo da silhueta girada) a 2 + 4 ou mais acima do TETO de cada célula de 4 do gerador debaixo do EIXO e debaixo da PONTA DA ASA DE BAIXO, a cada bloco, da beira do chão aplainado até 200 além dela (o teto: o maior dos 4 cantos, acima do qual nenhuma coluna da célula passa: [[../aprendizados/o-canto-da-celula-e-o-teto-da-coluna]]; cada canto medido uma vez por cidade, só na tentativa que passou no resto: ~2 ms por medida no jogo). É um **teto** nas duas linhas; entre elas (o meio da asa, mais alto que a ponta de baixo) não há medida, e lá é um piso. Desde a revisão de 10/10/2026; antes, um canto só a cada 20 blocos no eixo (um piso: a crista estreita entre duas amostras passava; o `aCristaEntreAsAmostrasRecusaOLugar` prova) |
| RASANTES | 2 prédios ou mais antes de T (nas caixas e, depois da varredura, no desenho), o primeiro toque de 12 a 70 acima da rua |

- **O degradê** (o dono; os números são do estudo da destruição, 4.3, e da crítica, 10, ⚑ a medir): os prédios tocados pelo caminho
  ficam com o estado × 0,5 a 0,8; os de perto do rasgo (a linha a até 30 do chão e o deslize), até o raio do bairro da família (30 a
  110), × 0,6 a 0,8, subindo até 1 com a distância (smoothstep); o estado mínimo 0,05. A planta troca as fichas (`trocarPredios`) só
  quando o lugar é aceito, antes de sair: o Arquiteto, a sinalização e os carros seguem juntos.
- **A varredura:** o desenho CRU dos prédios do caminho (`Arquiteto.desenhoCru`: o mesmo desenho de antes do estrago; o `projetar`
  chama a mesma função, e os 300 desenhos do hash de antes não mudaram), sem o vidro, contra a silhueta arrastada pela linha (o avião
  rígido: a asa, o motor e a deriva chegam cada um no lugar dele atrás da ponta do nariz, o da variante, tirado do desenho; ⛑ até a
  integração, 0,45, 0,40 e 0,88 do comprimento em toda família, e a asa e o motor do jato largo de 4 e 5 tonéis ficavam ~9 blocos na
  frente dos do desenho). As asas quebram pela resistência de cada uma,
  os motores saem (no prédio que os arrancou, com 6 blocos de miolo do motor somados nele, por lado; ou, o que chega preso ao chão, de
  20 a 60 depois de T), a raiz da asa quebra em T em metade das quedas pela grade; a força se gasta SÓ NO CHÃO, de T em diante (o atrito
  e os blocos: o miolo custa 2, a casca 1), e o avião para em S (em D, ou antes). ⛑ Até a segunda revisão (10/10/2026), o miolo do motor
  era contado só dentro de cada grupo de mesmo τ: o τ é contínuo (cada grupo tem um ou dois blocos), e nenhum motor saía num prédio; o
  miolo dele cortava, aço inclusive, todos os prédios do voo (a regra `MOTOR_NO_PREDIO` desligada volta à conta de antes, só na prova).
- **As classes dos prédios:** A, o sopro (a faixa passa perto); B, o alto cortado (até a coroa da fuselagem mais 2; o prédio de mais
  de 20 de fundo ao longo da linha também, até o alto); C, o rasgo; D, o arrasado (a fuselagem a até 4 do piso, ou o disco do
  mergulho); E, só a asa; P, a parada (S dentro do prédio). **O E sem armação é o arrasado da asa** (a crítica, 1; a segunda revisão,
  10/10/2026): na casa, na lojinha (a loja, a farmácia, a conveniência), na igreja e no muro, sem o aço que segura os andares de cima, a
  fenda da asa separa o prédio e ele cai. O plano o classifica como D (`Corte.separado`), e o `em(...)` tira o lote inteiro do fundo da
  fenda para cima (o que a fenda separou; o entulho vai para o monte do arrasado); o núcleo, os montes e os lugares das peças seguem a
  classe. Com armação (a torre, o edifício, o sobrado, o esqueleto), os andares de cima ficam presos no aço e a fachada mostra a fenda:
  fica E. O parque e o estacionamento não têm o que cair. A silhueta (o dono): num rasgo elegível (até 6 andares, com armação, uma asa
  perdida e a outra inteira), sorteada em 90% das quedas que têm um (era 66% até o motor sair no prédio: os rasgos caíram), ~20% de
  todas; quando nenhuma asa quebrou antes, uma quebra forçada antes do prédio. Desde a integração (10/10/2026), entre os elegíveis vale o
  de maior NOTA, a SILHUETA LEGÍVEL (abaixo, "A integração"): de frente e com a deriva inteira debaixo do telhado, só de frente, os outros;
  a quebra forçada também vale quando o rasgo de asas inteiras tem a nota maior. **O lote aberto** (o parque, o estacionamento; a
  revisão, 10/10/2026): onde a faixa da fuselagem
  passa no chão (de T a S, a até o raio + 1), ele é arrasado, golpeado ou não, e o avião parado nele parou no aberto, nunca a parada no
  prédio (não há térreo nem fachada para desabar sobre o nariz). Antes, o parque em que a força acabou nas árvores virava a parada, e o
  estacionamento de S = D, o alto cortado: o núcleo, as peças e os miúdos (o `podeCavar` e o `lugarDePeca` só aceitam o arrasado) não
  entravam no lugar aberto onde o avião parou.
- **Pela avenida** (a crítica, 6): o deslize no eixo da avenida, afastado até 4 de D e de T, e o voo torto de 4 a 12°: a linha dobra em
  T. O `peloEixoDaAvenida` confere, em toda queda pela avenida, 90% ou mais das colunas da faixa da fuselagem no deslize em cima da
  avenida (a prova: o deslize com o rumo torto do voo, `DESLIZE_NA_AVENIDA` desligada).
- **O que o plano deixa para as outras partes:** o núcleo (as colunas que o chão da queda reescreve), a marca, a base e o topo de cada
  coluna, os montes fora dos lotes (com a máscara: nunca num lote intocado, na praça, nas reservas, além do raio − 24), as zonas do
  mobiliário forçado e o estado forçado de cada objeto, os destroços do ar (a asa de fora, a asa inteira, o motor: onde soltaram e a
  coluna livre onde caem), a cauda (de pé, deitada ou presa num prédio), os pontos para o mod Carros, o fogo e o bairro queimado, e o
  índice por chunk.
- **As explosões da cidade** que encostam na faixa varrida ou no núcleo saem da planta (`tirarExplosoes`), só na cidade da queda.
- **A API do plano** (a parte a a entrega inteira; b, c e d só leem): os cortes (`corte(...)`, pelo prédio ou pela semente: a classe, a caixa
  golpeada, o fundo da faixa, a altura do corte, a silhueta, o alto desligado), o golpe de cada bloco (`faixa(...)` e `em(...)`: a
  lâmina e a parte), o estado da silhueta em cada τ, os estados trocados; o chão (`nucleo`, `marca`, `base`, `topo`, `montes`, `monte`, `zona`,
  `estadoDoObjeto`, `engole`, `lugarDePeca`); os postes de luz da rua (`estadoDoPoste`, `apagaPoste`: abaixo); o avião (E, T, D, S,
  `eixo(s)`, `rolagem(s)`, os rumos, a descida, `destrocos`, `cauda`, `pontos`, `fogo`, `noFogo`, `noBairro`, os estilhaços); o índice
  (`porChunk`, `chunks`, `extensao`); as medidas (os motivos das recusas, o tempo, as medidas do chão cru). Tudo isso só no plano que o
  `queda()` da planta devolve (o sem lugar não sai por ele).
- **Os postes de luz da rua** (o plano, 2.2 e 3.7; a segunda revisão, 10/10/2026: antes a parte a só entregava o `estadoDoObjeto`, que
  olha a coluna do pé, e o braço ou o caído sobre o núcleo dependeria da ordem dos chunks): `estadoDoPoste(poste)` devolve o poste como
  a queda o deixa, ou null (não nasce), e `apagaPoste(poste)` é o null. Pela ordem: o estado forçado da zona do PÉ (a tabela 4.8, o
  POSTE: no núcleo e no monte não nasce; no voo baixo, na asa baixa e no fogo, o sumido, o caído ou o toco; o "no mínimo" do fogo deixa o
  que já estava assim ou pior; o toco novo de 1 a 3 de alto, o do batido fica); o CAÍDO cujo comprimento encosta no núcleo ou num monte
  deita para o outro lado da rua (a direção e o lado trocados: o "fora" fica o mesmo), e, se os dois lados encostam, fica o toco; por
  fim, a PEGADA inteira (as colunas das `PostesDeLuz.pecas`: o pé, os 2 do braço do inteiro, os 4 do caído) que ainda encosta no núcleo
  ou num monte: não nasce. A parte c chama aqui no passo dos postes (ao lado do `apagaPoste` da ferrovia), e o NoPoste do Carros lê o
  mesmo.
- **Os sorteios:** o sal próprio com a semente da metrópole; os canais 1650 a 1669 são do plano; 1670 a 1679 ficam RESERVADOS para os
  prédios cortados (a parte b: a queima do bairro com sorteio próprio, a crítica, 17), 1680 a 1689 para o chão (a parte c) e 1690 a 1699
  de reserva. A tabela é a `CANAIS`, e b e c não a editam.
- **O determinismo** (a crítica, 12): todo seno, cosseno, arco e potência pelo StrictMath (o teste lê o fonte), nenhuma iteração de
  HashMap decide nada, e o hash de 500 planos fica fixo no teste: o plano não muda sem querer.

**Quem escreve cada marca** (a crítica, 8, que pede "uma tabela ... para cada marca (dentro e fora do núcleo), com quem escreve e em que
passo"; escrita na revisão da parte a, 10/10/2026, pelo plano, 2.2, 2.4 e 3.5 a 3.9, com a crítica, 2, 8, 11, 13 e 16). É o contrato
das partes b, c e d: cada marca tem UM dono, e o que não está aqui ninguém escreve. A ordem no chunk é a do plano, 2.4: as ruas → os
postes → a Construcao (os prédios já cortados) → o ObrasDaQueda → o Mobiliario → o metrô → os ganchos (os carros e o avião).

| a marca | onde | quem escreve (a parte) | em que passo | o que lê do plano |
|---|---|---|---|---|
| o degradê (as fichas dos prédios em volta do rasgo) | a planta | o plano (a, feito) | o passo 6 do `PlantaDaMetropole.de` | — |
| as explosões tiradas da faixa | a planta | o plano (a, feito) | o passo 6 | — |
| o prédio golpeado: o corte, a fuligem, o vidro, o alto desligado, o núcleo vazio, o balanço | dentro do lote golpeado | o Arquiteto (b) | o desenho (`Rodovias.volume`), posto pela Construcao | `corte`, `faixa`, `em`, `nucleo` |
| o bairro queimado: os telhados, as plumas, o vidro | os prédios a até o bairro, com golpe ou não (⛑ a integração, 10/10/2026: o plano, 3.5, dizia "sem corte"; vale o código da parte b, abaixo, "A integração") | o Arquiteto (b), com o sorteio próprio (1670 a 1679) | o desenho | `noBairro`, `fogo` |
| o monte dentro do lote | só no lote com golpe | o Arquiteto (b) | o desenho | `monte(x, z)`, a mesma função do lado de fora |
| o núcleo: o sulco, a bacia, a cratera, os riscos, a terra empurrada, o asfalto rachado, o rastro do combustível; a coluna inteira (limpa acima, enche abaixo, o topo pela conta); desde a integração, a laje solta de asfalto rachado da beira, em cima do topo | as colunas do núcleo (a rua, a calçada, o canteiro e a zona do arrasado dos lotes) | o ObrasDaQueda (c), com o laço próprio (a crítica, 16: sem o `limparAcima` nem o `derrubar`) | no `Estrada.place`, depois da Construcao e antes do Mobiliario | `nucleo`, `marca`, `base`, `topo`, `lajeSolta` |
| o monte fora dos lotes | a rua, a calçada, o canteiro (nunca a praça, as reservas nem além do raio − 24); desde 11/10/2026, a coluna limpa da base para cima antes dos pedaços (a árvore morta do terreno, o monte do desabamento, o entulho das explosões) | o ObrasDaQueda (c) | o mesmo passo | `monte(x, z)` |
| o chão queimado fora do núcleo | as colunas abertas para o céu fora dos prédios de pé, a até o raio do fogo: o chão, o lote aberto, a zona do arrasado e o quintal aberto do lote de pé (lido do desenho do prédio); nunca a calçada nem o canteiro (⛑ a integração, 10/10/2026: a linha dizia "fora dos lotes de pé", e o quintal queima desde a segunda revisão da parte c) | o ObrasDaQueda (c), na altura da conta, nunca a do heightmap (a crítica, 8) | o mesmo passo | `noFogo`, `base`, `noArrasado`, `alcanceDoFogo` e o desenho do lote |
| o poste de luz: não nasce, o estado forçado, o caído para fora do núcleo | as ruas | os postes do `Estrada.place` (c) | o passo dos postes, antes da Construcao | `estadoDoPoste`, `apagaPoste` (a pegada inteira: o pé, o braço, o caído; a parte a decide, desde a segunda revisão) |
| o semáforo, a placa, o abrigo, o bicicletário; a faixa de pedestre não pintada no núcleo | as ruas | a `Sinalizacao.daMetropole` (c), posta pelo Mobiliario | o Mobiliario | `estadoDoObjeto`, `nucleo`, `zona` |
| a árvore do canteiro: sai inteira, o toco | o canteiro | o `canteiro` do `Estrada.place` (c) | o passo das ruas | `estadoDoObjeto(ARVORE, ...)` |
| os carros de antes: saem os que encostam no núcleo, num monte, no voo baixo ou na asa baixa | as ruas, as vagas, a frente dos prédios, a calçada | o Estacionar e o NaCalcada (d) | os ganchos | `engole` |
| os carros jogados e os queimados | onde o `lugarDePeca` deixa | o Estacionar (d, o sal 0xCA77_0019) | os ganchos, depois do avião | `lugarDePeca`, `noFogo` |
| o leito da cauda presa: a laje do andar de baixo do corte, sem nada em cima | as colunas do leito do plano no prédio da cauda presa (`Cauda.noLeito`) | o Arquiteto (b) | o desenho | `cauda` (o leito: desde a integração) |
| o avião: as seções, as peças do chão, os miúdos, os destroços do ar, a cauda (presa no prédio B) | onde o `lugarDePeca` deixa; a cauda presa, no leito do plano, na laje do Volume cortado | o QuedasNaMetropole (d, os sais 0xCA77_0018 e 001A) | os ganchos, no laço dos aviões | `toque`, `parada`, `eixo`, `destrocos`, `cauda`, `pontos`, `lugarDePeca`, `lajeSolta` |
| o fogo no chão do mod Carros | ninguém: a cena da cidade fica fora, como a do acidente (o chão queimado é do ObrasDaQueda) | — | — | — |

#### Os prédios cortados (M4A2h-b)
Feita em 10/10/2026 (o plano, 5.3, com a crítica, 1, 2, 5, 13, 17 e 18; ⚑ todo número que não é do dono é proposta do agente, a julgar
nas fotos da parte e). O código: o `Arquiteto` (o `projetar` com o `NaQueda`, a classe `CorteDoAviao` e as `RegraDoCorte`), o `Balanco`
(novo) e o `Rodovias.volume`; os testes `CorteDaQuedaTest` (novo) e a vista das fachadas da prévia (`asFachadas`).

- **Quem acha a queda é o `Rodovias.volume`, antes do computeIfAbsent dos volumes** (a crítica, o risco do "desenho decidido por quem pede
  primeiro"): pelo meio do lote, a metrópole do círculo, o dado "tem queda" dela (o nível 0, sem pedir a planta) e só então o `queda()` da
  planta (de outro mapa: um computeIfAbsent nunca chama outro no mesmo mapa). O `naQueda` devolve o `NaQueda` (o plano, o corte do prédio,
  se o lote fica no bairro queimado) para o prédio com corte, no bairro ou ao alcance da onda do vidro (abaixo), ou null: as 13 chamadas
  de hoje (a Construcao, as vagas, as paleteiras, os aviões, as máquinas, o dev) seguem iguais e recebem o mesmo Volume, peça quem pedir
  primeiro. Só os prédios da planta da cidade (o centro da rotatória, as vilas, o aeroporto e o terminal ficam de fora).
- **Sem a queda, o de antes, sem nenhum sorteio a mais:** o `projetar(p, explosoes)` é o `projetar` com o `NaQueda` null; as 19 de cada
  20 cidades e o ermo saem bloco a bloco iguais (os 300 desenhos do hash de antes, pelo `projetar` e pelo `Rodovias.volume`).
- **A ordem no desenho golpeado** (o plano, 3.5): o desenho → o estrago de hoje, **sem o alto que cai do sorteio só nos prédios com
  golpe** (B a E e a parada; nunca no sopro nem no bairro: a crítica, 17; as feridas e o desabamento de um lado ficam) → o **corte** → a
  fuligem e o vidro → o núcleo vazio → o `desabar` → o **balanço** (com o desabar de novo, até nada mais cair) → o núcleo vazio de novo →
  o monte do desabamento, o **monte da queda**, o entulho, as bombas e os guardados (depois do corte: nenhum baú no ar). Os sorteios da
  queda saem dos canais que a parte a reservou (1670 o corte, 1671 a fuligem, 1672 o vidro, 1673 o bairro, 1674 o balanço, 1675 a fenda,
  1676 a parada, 1677 o monte; a tabela `CANAIS` não mudou), com a semente da queda e a do prédio: o sorteio do prédio só segue no
  desabar, no entulho e nos guardados, como sempre.
- **O corte** (o `Plano.em` de cada bloco sólido, pela classe): o miolo tira tudo, o aço também; a casca passa pelo `cortar` (o concreto
  cai; com armação, o pilar vira coluna de aço em 70% e a laje com viga vira viga em 80%). **A asa e a deriva são só casca** (a crítica, 1,
  já na `FaixaDoAviao`): na torre e no edifício, os andares de cima ficam presos no aço da fenda. Por classe:
  - **B, o alto cortado:** em cada coluna que a faixa pega, tudo o que fica acima do primeiro bloco cortado sai (⛑ 10/10/2026, a primeira
    medida: com a rolagem, a largura da faixa no plano de través girado deixava de fora o alto de algumas colunas da torre, de pé sobre o
    corte: 82 colunas de uma torre de 16 andares); o corte com ±1 de ruído em trechos de 2 a 4 (o mesmo de prédio para prédio), o aço para
    fora de 1 a 4 acima dele e, com armação, o **ferro puxado**: em 30% das colunas de aço que ficaram, o alto dobra no rumo do avião, de 1 a
    3 blocos de viga deitada;
  - **C, o rasgo** e **E, só a asa:** a silhueta varrida; os andares de cima ficam pelo balanço;
  - **D, o arrasado:** a faixa da fuselagem mais 3 a 6 de cada lado ao piso (a fundação fica); no mergulho, o disco em volta da cratera
    (a cratera mais o arrasado do mergulho). **No de mais de 4 andares, em todo jeito, a fenda abre para cima** (a crítica, 5b): para longe
    da beira do arrasado, a quebra sobe a inclinação do desabamento (0,5 a 2,5 andares, sorteada) a cada 6 blocos, com o ruído; acima dela
    cai, e o aço fica de 1 a 3 acima (o entulho em cima do toco em 40%). A beira: no rasante, a faixa (a linha dentro do lote, da entrada à
    saída), com uma inclinação de cada lado; no mergulho, o disco, com a inclinação pelo ângulo ao rumo do voo, da de trás à da frente, sem
    degrau (⛑ 10/10/2026, a revisão: o mergulho ficava sem a fenda, e o disco cortava o prédio como um cilindro do piso ao telhado, com o
    resto de pé na altura inteira: a face cortada à faca, medida abaixo). **No arrasado que a linha pegou no voo e que passa de T**, o
    `Plano.em` arrasa o lote também pelo deslize, e a beira segue por ele: a faixa de T ao último s arrasado do lote, com as pontas retas,
    e a inclinação do lado dela (⛑ 10/10/2026, a segunda revisão: a entrada e a saída do corte desse lote vão só até T, e a fenda subia com
    a distância a T ao lado do arrasado do deslize, um degrau de até 30 de pé ao lado da coluna arrasada, medido abaixo). As lâminas que
    sobram, o pedaço fino derruba. O arrasado da asa (o E sem armação) tira o lote do fundo da fenda para cima (a parte a);
  - **P, a parada** (a crítica, 5a): o furo da fuselagem da fachada da entrada até S (o `Plano.em`) e os andares de cima desabados sobre o
    nariz, pelo desabamento de um lado (o `desabarUmLado`): o lado da fachada mais perto de onde a linha entra, a fração do quanto o nariz
    entrou mais 0,1 (de 0,3 a 0,65), a quebra logo acima do furo (a coroa da fuselagem mais 1), a inclinação de 0,5 a 2,5 andares;
  - **a borda quebrada** (proposta do agente): fora do prédio da silhueta, a beira do que o corte tirou se esfarela (o primeiro bloco em
    45%, o segundo em 20%, pelo cortar), para o furo não repetir o desenho do avião em todo rasgo e em toda fenda; **a silhueta do dono**
    (~20% das quedas, a parte a escolhe o prédio) fica com a borda limpa.
- **O balanço, o pedaço fino e a parede sozinha** (o `Balanco`; o estudo da destruição, 4.2, e a crítica, 5c; só nos prédios com golpe):
  - o **balanço:** em camadas de baixo para cima, o APOIO é o bloco com o de baixo firme, e a distância é a do caminho pelos blocos da
    camada até um apoio; o concreto a mais de 4 e o aço (a viga, o vergalhão) a mais de 6 caem. ⚑ A conta é a do que o corte **piorou**:
    o desenho de antes do corte já tem vãos maiores (a laje de uma sala de 12 sem pilar no meio fica a 5 da parede), aprovados pelo dono; o
    bloco cai se passa do limite E da distância de antes (o bloco novo, como o entulho, só pelo limite);
  - o **pedaço fino:** a coluna que sobe mais de 16 acima da **base larga** dela (a altura até onde ela faz parte de um bloco de 6 × 6
    colunas) cai de uma quebra de 4 a 12 acima da base (a lâmina do lado da fenda do arrasado, a ponta da torre que a asa não pegou); o aço
    para fora do corte e o entulho no telhado não passam disso; a coluna que já era fina antes do corte (o mastro, a torre da igreja) fica;
  - a **parede sozinha:** o pedaço acima de 8 sem dois por dois de colunas (a parede de 1, o pilar, a chaminé) que não se liga ao resto e
    passa de 12 desce até 8 (a que já era assim antes do corte fica);
  - o que cai vira entulho como no desabar (um terço, no primeiro bloco firme embaixo);
  - **o vidro não segura nada** (⛑ 10/10/2026, a revisão): nas três contas, o vidro (o inteiro, o quebrado, o fumê) não é apoio, nem
    caminho na camada, nem pedaço, nem o alto da coluna, no desenho de antes do corte e no de agora; ele mesmo fica ou cai pelo desabar,
    ligado à moldura. Com o vidro contando, o passo do vidro (que vem antes do balanço) esvaziava janelas longe do corte, e a verga, a borda
    da laje e a parede que se apoiavam nelas caíam no prédio golpeado e ficavam de pé no vizinho sem golpe (medido abaixo).
- **O núcleo vazio, sem poço** (a crítica, 2): as colunas do núcleo do plano ficam AR do y 0 para cima, só no lote cujo corte é o
  arrasado (o núcleo do plano só entra na zona do arrasado: a parte a). O chão da coluna é do chão da queda (a parte c).
- **O fogo nas fachadas, que sobe** (D 6; [[../aprendizados/a-mancha-grande-vira-pele-de-onca]]), só na queda com fogo: as **aberturas**
  são o vão de cima de cada janela, porta ou buraco com a parede **de pé** logo acima, que se vê de fora numa direção e tem o vão de dentro
  atrás (debaixo da marquise e da sacada não conta; ⛑ 10/10/2026, a revisão: a laje, o piso e o telhado não contam como a parede de cima,
  senão cada andar aberto da face cortada virava uma abertura, e a pluma queimava só a borda da laje, uma listra preta por andar em toda a
  face; a janela da fachada tem a faixa ou a parede em cima, nunca a laje); de cada uma, a **pluma** de 2 a 6 blocos de parede para cima
  vira o `QUEIMADO` (o concreto queimado), abrindo 1 a cada 2 até 1 de cada lado (⚑ mais larga, as plumas das janelas vizinhas se
  juntavam numa parede inteira preta), parando na abertura de cima; a chance, de 90% no centro do fogo a 20% na beira dele; nada embaixo.
  A borda de cima de 70% dos rasgos, de 2 a 4 queimados; a coroa de 40% dos altos cortados, de 1 a 3 logo abaixo do corte.
- **O bairro queimado** (D 6; os prédios a até o raio do bairro do centro do fogo, com golpe ou não, sem corte a mais): os telhados de
  telha e os toldos somem em manchas, de 90% perto do fogo a 60% na beira do bairro; as plumas em 60% a 30% das aberturas; o piso logo
  atrás das aberturas queimado em 40% a 20%; o vidro vazio em 80%.
- **O vidro** (D 4.3), em todo prédio da queda: na faixa e até 6 dela (a distância à caixa da silhueta no plano de través) e no raio do
  fogo, vazio 70 / quebrado 30; na onda (a distância à linha, até 20 a 40, sorteada por prédio), inteiro 10 / quebrado 40 / vazio 50; além,
  no bairro, vazio 80; fora disso, o do desenho. **A onda chega também aos prédios sem corte fora do bairro** (⛑ 10/10/2026, a segunda
  revisão: o `naQueda` devolvia null para eles, e o vidro ao lado do deslize ficava inteiro na queda sem fogo): o lote a até 40 da linha
  na horizontal (no voo, 40 × √(1 + sen² da descida), porque a conta do vidro mede o s do voo na horizontal) recebe o `NaQueda` sem corte,
  que só passa o vidro; o lote a mais não muda nada (o vidro dele fica longe da onda, e o desabar e o sorteio do prédio seguem iguais).
- **O monte da queda dentro do lote** (o plano, 3.6; a crítica, 8: uma função só, a do lado de fora é da parte c): a altura do
  `Plano.monte` onde o chão do lote está a céu aberto acima do monte; quase sempre entulho, às vezes concreto ou uma viga caída no rumo.
- **A menor extensão da API da parte a** (dita aqui, porque as partes rodam em paralelo): o `noPlanoDeTraves` do Plano (pacote), o ponto
  no plano de través do voo ou do deslize, a mesma conta do `faixa`; o vidro mede ali a distância à faixa e à linha.
- **As regras do corte** (`RegraDoCorte`), desligadas só nas provas, nunca no jogo: o corte antes do desabar, o balanço, o alto
  desligado, o sorteio próprio, o núcleo vazio, os guardados no fim, o fogo que sobe, a asa só casca, a fenda, o vidro que não apoia, o
  passo do vidro (desligado só para medir o que ele derruba), a abertura na parede de pé, a onda sem corte e a beira pelo deslize.

**Medido** (`CorteDaQuedaTest`, 10/10/2026, na conta, refeito depois da segunda revisão; sem rodada no jogo): as 500 primeiras quedas
dos mundos 11, 22, 33, 44 e 55 do FerroviasTest, com a chave "todas" (o relevo de mentira, os aeroportos, o Rodovias de verdade), 6.467
prédios golpeados, desenhados pelo caminho do jogo (~140 a 155 s); as provas, nos golpeados das 40 primeiras (529), menos a do degrau
(nas 500). Cada linha com a prova pela produção (a regra desligada):

| o quê | medida |
|---|---|
| os golpeados | B 1.433, C 599, D 2.056, E 2.337, P 42 |
| 1. nada solto | 0 peças soltas nos 6.467. A prova: o corte depois do desabar e do balanço, 155 soltas em 20 golpeados |
| 2. nada pendurado | 0 blocos em balanço (no que o corte piorou), 0 colunas finas de pé, 0 paredes sozinhas. A prova: sem o Balanco, 12.750 blocos pendurados ou finos nos 529 |
| 2. nada cortado à faca (a revisão) | a coluna de pé com mais de 16 de alto e 80% ou mais do alto de antes, a até 2 de uma coluna do corpo (com peça em metade ou mais das faixas de andar) que passava de 16 e ficou com 2 ou menos, nos arrasados de mais de 4 andares: o mergulho 0 de 272, a grade 0 de 678 (antes da segunda revisão, 1, de 21 de alto), a avenida 0 de 5 (o teste pede até 3% em cada jeito). A prova: a fenda desligada no mergulho, 6 de 10 (até 49 de alto). ⛑ A primeira medida contava como "coluna alta arrasada" o poço do elevador com a casinha em cima, o ar-condicionado da fachada e a laje sozinha: as 10 faces que sobravam no mergulho eram todas assim |
| 2. nenhum degrau ao lado do arrasado (a segunda revisão) | a coluna de pé mais de 16 acima de uma das 8 vizinhas que é do corpo, passava de 16 e ficou com 2 ou menos (sem os 80% do alto de antes da faca), nos arrasados de mais de 4 andares: o mergulho 0 de 272, a grade 0 de 678, a avenida 0 de 5; dos 44 arrasados que a linha pegou no voo e que o `Plano.em` arrasa também pelo deslize, 0 (o teste pede 0). A prova: a beira da fenda até T (a regra de antes), 2 dos 44 com o degrau, 19 colunas, o maior de 30 (a torre de 22 andares do lote [14689..14733]×[95091..95132], 7 colunas: a mesma da revisão; com a beira pelo deslize, a fenda sobe em rampa dos dois lados, conferida na fachada e no mapa dos altos) |
| 2. o vidro não segura nada (a revisão) | a mais de 8 do que o `Plano.em` tira, o passo do vidro derruba 14 blocos da estrutura ligados ao chão sem o vidro, em 5 dos 529 golpeados, contra o ruído de 10 (o sentido inverso: os sorteios do desabar andam diferente; o teste pede até o ruído mais 20), e 160 pendurados só no vidro (o ar-condicionado, o toldo, a escada, o aço preso na janela), que o desabar derruba quando ele some, como no prédio sem golpe; nos 2.803 prédios sem golpe das 40 quedas (com os da onda, a segunda revisão), a regra do balanço marcaria 23 blocos em 18. A prova: o vidro como apoio (a regra de antes), 1.668 ligados em 156 prédios (o ruído, 17) e, sem golpe, 7.314 blocos em 727 |
| 2. a onda do vidro nos prédios sem corte (a segunda revisão) | nos prédios sem corte fora do bairro das 40 quedas (11 sem fogo), o vidro inteiro comum (o que quebra) do desenho sem a queda a até 20 da linha, contado como no vidro (o plano de través do voo e do deslize): 92 prédios, 1.271 vidros (1.226 do deslize, 45 do voo), 97,2% esvaziados ou quebrados (do deslize 97,8%, do voo 80,0%; nas quedas sem fogo, 747 de 774; mais que os 90% da onda porque parte deles fica a até 6 da caixa da faixa, vazio 70 / quebrado 30). O teste pede 80%. A prova: o filtro de antes (só o corte e o bairro), 0,0%. O exemplo da revisão, a torre de 13 andares do lote [4441..4458]×[29471..29486] na avenida: dos 108 vidros a até 20 da linha, os 45 inteiros saem todos (na prova, ficam os 45) |
| 3. o golpe acha o prédio | no desenho DEPOIS do estrago e antes do corte (a crítica, 18), 11 golpes no ar de 6.467 (0,2%: B 2, C 1, D 2, E 6); o alto cortado no fundo da faixa (±1; o alto que sobrou entre o corte e a peça do desenho cru logo abaixo dele, o buraco do estrago numa laje fora) em 95,4% das 216.337 colunas de 1.366 altos cortados (o teste pede 90%). A prova: o alto do sorteio ligado nos golpeados, 80,3% |
| 4. o mesmo prédio por qualquer caminho | 73 prédios de uma cidade da queda (17 golpeados) iguais pelo caminho dos Carros (os estacionamentos primeiro, depois do fim para o começo) e pelo da Construcao, noutra instância, e iguais ao `projetar` com o `NaQueda`. A prova: o corte passado por quem chama (o caminho dos Carros passa null), 36 diferentes |
| 5. sem corte, o de hoje | os 300 desenhos do hash de antes iguais pelo `projetar` e pelo `Rodovias.volume`. A prova: o sorteio próprio desligado muda o hash; com a chave, o `Rodovias` acha a queda em 24 dos 300 (19 antes da onda nos prédios sem corte) |
| 6. o núcleo vazio, sem poço | 0 colunas do núcleo com peça, 0 poços (a coluna esvaziada dentro do corpo, com peça que o corte não tira, cercada em todas as 8 direções a até 6 numa altura de laje), nos 2.056 arrasados. As provas: sem o núcleo vazio, 78 colunas com peça; o núcleo do plano de antes da crítica, 2 (o motor que saiu num prédio, a até 1 da coluna dele), 277 poços em 66 motores |
| 7. nenhum baú no ar | 0 guardados sem piso firme ou sem teto (a regra do guardar). A prova: os guardados antes do corte, 27 |
| 8. o fogo sobe | nos 271 prédios do fogo e do bairro das 40 primeiras quedas (892 fachadas), o queimado em 41,7% das paredes nos 3 acima das aberturas e em 1,4% nas 3 abaixo do peitoril (sem as que ficam acima de outra abertura: as janelas empilhadas), a razão 28,8 (o teste pede 5); a maior mancha queimada ligada, 17,0% de uma fachada (o teto, 50%). A prova: a esfera do aeroporto no lugar das plumas, a razão 0,9 e a mancha 61,5% |
| 8. sem as listras (a revisão) | a borda de laje à vista entre dois andares abertos (a peça deitada do desenho de antes, com vão logo embaixo e logo em cima): 55 de 4.644 queimadas (1,2%: as outras queimas que chegam à laje, a borda de cima do rasgo, a coroa e o piso do bairro, não separadas na medida), 1 prédio com 4 ou mais (o teste pede até 5%). A prova: a laje como a parede de cima da abertura, 1.714 de 4.791 (35,8%), 114 prédios |
| 9. o custo | o desenho de um golpeado (com as cópias das etapas), 3,3 a 4,1 ms na mediana em quatro rodadas (p90 8 a 11, o maior 111 a 341, o de 341 com o build inteiro rodando junto; o tipo mais caro, o hospital, 20 a 30 ms na média); os golpeados de uma cidade, sem as etapas, 42 a 65 ms na mediana (p90 88 a 146, o maior 160 a 267; a máquina ocupada pesa) contra o teto do plano, 300 ms (o teste pede a mediana até 300 e o pior até 600); os prédios sem golpe que a queda muda (o sopro, o bairro e, desde a segunda revisão, a onda: o vidro e o fogo), 45 a 62 ms por cidade na mediana (p90 75 a 95), contra 41 a 55 ms dos mesmos sem a queda |
| o rasgo com os andares de cima de pé (a crítica, 1) | metade ou mais do que havia acima da caixa do golpe ficou: 465 de 574 rasgos com armação (81,0%; o edifício 327 de 396, a torre 87 de 101, o sobrado 40 de 61); sem armação, 9 de 25. A prova: a asa como miolo, 26 de 45 (57,8%). ⛑ A crítica previa "perto de 0": quando o rasgo vem, a asa daquele lado em geral já quebrou nos prédios de antes, e a fenda não atravessa o corpo inteiro |
| os blocos tirados por classe (do desenho depois do estrago ao pronto, na mediana) | B 581, C 320, D 1.076 (a fenda no mergulho), E 63, P 1.028 (o entulho do desabar e do estado mais baixo do degradê às vezes soma mais do que o corte tira: o p10 do E é −54) |

As prévias (`asFachadas`, os PNG na pasta da variável DEVILSDEN_PREVIAS): 10 quedas, cada golpeado em ordem de τ, visto olhando no
rumo do avião, em cima o desenho depois do estrago e embaixo o pronto. Conferidas pelo agente em 10/10/2026: o B corta as torres numa
linha, com o aço para fora e o ferro puxado; o D de mais de 4 andares sai em rampa dos dois lados (a fenda que abre para cima), e a
torre alta arrasada na base quase some; no mergulho, depois da revisão, a torre de 9 e o edifício de 10 arrasados saem em rampa baixa
com o aço, e não mais de pé na altura inteira ao lado do disco (as prévias 08 e 09); pela avenida, o E deixa a fenda da asa no térreo de
cada lado; o C fica com os andares de cima presos no aço; a P desaba do lado da entrada; as plumas sobem das janelas, em riscos curtos. O
que lê mal, para a foto no jogo (a parte e):
- **a silhueta do dono** (a parte a escolhe o prédio: o primeiro rasgo elegível) fica no prédio de até 6 andares, e a deriva do jato largo
  (11,3 acima do eixo) passa do telhado quando o eixo está a mais de ~12 do piso: o contorno do avião aparece (a fenda da asa, o furo da
  fuselagem, a fenda da deriva), mas sem o telhado em cima da deriva; e pela avenida o avião bate na fachada quase de raspão (4 a 12° da
  avenida), e o desenho sai esticado. Fica para a integração decidir com as fotos (a escolha é da parte a; ⛑ decidido na integração,
  10/10/2026: a escolha pela nota, abaixo, "A integração");
- **o fogo em toda janela** do prédio no centro do fogo (90%) fica denso de perto, um risco preto acima de cada janela; a face cortada
  não tem mais a listra por andar (a revisão), mas a torre de 9 da prévia 08 ainda mostra uma linha preta de ~6 blocos num andar (uma
  das queimas que chegam à laje; de qual delas, não separei).

#### O chão, os postes e o mobiliário (M4A2h-c)
Feita em 10/10/2026 (o plano, 3.6, 3.7 e 5.4, com a crítica, 2, 3, 8 e 16). Nenhum bloco novo, nenhum líquido nem fogo do jogo; ⚑ os
números que não são do plano são proposta do agente.
- **Onde roda:** o `ObrasDaQueda`, uma linha no `Estrada.place` depois da `Construcao` (os prédios já cortados: antes, a fundação
  encheria a vala e a rua viraria ponte em cima dela) e antes do `Mobiliario`. É a conta pura do chunk (`doChunk`: cada coluna com as
  FAIXAS na ordem de escrita, sem nada do Minecraft; o desenho de cada lote chega como função, o `Rodovias.volume` no jogo) e a escrita
  fina dela (`construir`), só nas colunas do próprio chunk; o mundo só é lido nelas (o bioma, o vão debaixo do topo, o bloco que
  queima). Nada no índice da queda (`porChunk`), nada aqui.
- **O núcleo** (a zona NUCLEO do índice): o TOPO é o `topo` do plano, a mesma função que o mod Carros lê; o vão de baixo (a caverna, o
  buraco da pista, o meio bloco de uma laje) enche com a terra do bioma até 12 (primeiro: a areia e o cascalho do topo nunca ficam no
  ar), o topo é escrito e tudo de cima sai, pelo laço próprio (a crítica, 16: nada do `limparAcima` nem do "derrubar", que tira troncos
  dos chunks vizinhos conforme a ordem deles; a árvore do canteiro é de uma coluna só e sai inteira com ela). O material pela marca: a
  terra revirada do bioma (`Piso.aterro`) no fundo e na terra jogada; o asfalto rachado onde era a pista; a calçada, sem a laje de
  cima, onde era a calçada e o canteiro (o canteiro esmagado); o chão do bioma no lote arrasado; o concreto queimado (o pavimento) e o
  chão queimado (a terra) no fogo e no rastro do combustível; e A IDADE (o estudo da destruição, 9, "nada fresco"): o fundo coberto pela
  areia do bioma (`Piso.cobertura`) em 20 a 40% do comprimento, em trechos ao longo do sulco, do lado do vento da cidade (no mergulho, a
  cratera do lado do vento, em faixas atravessadas a ele). As bordas saem pelo ruído (a revisão, 10/10/2026: os trechos de 8 cortados
  reto no eixo liam como estêncil, contra a regra do dono "nada com cara de padrão"): ⚑ os trechos de 5 a 12, a ponta de cada um em
  dente (a coluna anda até 1,25 ao longo do sulco), a beira do lado em onda (até 1,5 para os dois lados do eixo, um nó a cada 6) e o
  dente de cada coluna (± 0,5). O RASTRO do combustível (a marca queimada do plano fora do fogo, retângulos da largura do sulco com as
  pontas retas) sai com as pontas desfiadas (a chance de queimar sobe de 1/4 a 1 nos 3 blocos da ponta, pela distância, ao longo do
  sulco, até a primeira coluna do eixo sem a marca) e a beira do sulco queimada pela metade, pelo ruído da coluna; quem desenha a borda
  é a parte c (o material), e a marca do plano fica a mesma. Os canais da parte c: 1680 (a idade), 1681 (os trechos), 1682 (os pedaços
  do monte), 1683 (as pontas do rastro), 1684 (o comprimento dos trechos), 1685 (o dente das bordas), 1686 (a onda da beira).
- **Os montes fora dos lotes** (a zona MONTE fora de todo lote; o do lote golpeado é do Arquiteto, a parte b): a altura do `monte` do
  plano em blocos inteiros e a laje de entulho no meio bloco que sobra (como o monte do desabamento, o `Construcao.monteNaRua`), os
  pedaços como os dele (a viga 8%, deitada no rumo do deslize; o concreto rachado 22%; o entulho), em cima da SUPERFÍCIE pela conta
  (`ObrasDaQueda.superficie`: a regra da Estrada pela faixa do `Leito` e o greide, a laje da calçada e a do meio bloco trocadas pelo
  primeiro pedaço; fora da rua, o chão da planta), nunca a do heightmap; o vão debaixo da base (o buraco da pista) enche com a terra.
  Desde 11/10/2026 (a primeira rodada no jogo, abaixo), a coluna limpa da base para cima antes dos pedaços, pelo mesmo laço próprio do
  núcleo (`Regra.MONTE_LIMPO`): o que estava em cima da superfície ficava por cima do monte, 1 a 2 acima da conta.
- **O chão queimado fora do núcleo** (a crítica, 8; refeito na revisão de 10/10/2026): as colunas a até o raio do fogo (o `noFogo`, com
  a beira pelo ruído), longe da praça e dentro do chão aplainado, abertas para o céu fora dos prédios de pé, na altura da conta e nunca a
  do heightmap (a linha da tabela do contrato, acima, diz "fora dos lotes de pé": o quintal aberto do lote de pé queima desde a segunda
  revisão, e a linha fica para a integração acertar; ⛑ acertada na integração, 10/10/2026). QUEM QUEIMA E O TOM SAEM DA CONTA
  (`ObrasDaQueda.queimada`, a faixa QUEIMAR com o
  tom), nunca do formato do bloco:
  - **nos lotes**, no piso, o que não está de pé: o lote aberto (o parque, o estacionamento, o muro), a zona do arrasado
    (`Plano.noArrasado`: o corte da parte b leva tudo do piso para cima) e, no lote de pé, o QUINTAL ABERTO (`quintalAberto`, lido do
    desenho do prédio, o `Volume` que a `Construcao` escreve, pelo `Rodovias.volume`, puro e guardado, que o `doChunk` recebe como função:
    no y 0, o chão do quintal, a calçada ou o pavimento do pátio, o asfalto, a vaga e o concreto, que o `queimar` leva ao concreto
    queimado como o do estacionamento; nada por cima). O prédio de pé fica (o telhado e o vidro queimados são da parte b), e também o piso
    dele sem teto, a base e a quadra (o `queimar` as levaria ao chão queimado). ⛑ Antes da revisão, nenhum lote queimava: a zona do
    arrasado ficava sem fogo, e a cratera do mergulho no meio do lote arrasado tinha o queimado só em tiras na calçada (a revisão mediu
    47.116 de 137.994 colunas no fogo em lotes, 34%, nenhuma queimando). ⛑ Depois dela, o quintal do lote de pé seguia sem fogo e o chão de
    fora dos lotes queimava até a divisa: o fogo saía em riscos pretos retos de 1 a 2 blocos contornando cada lote, quintal, risco,
    quintal (a segunda revisão mediu, em 120 quedas dos mundos 11 e 22, 27% do chão queimado de fora em faixas de 1 bloco e 38% de até 2,
    e 4.532 das 18.111 bordas dele encostadas num quintal aberto). O que se escreveu então, que queimar o quintal dependia da parte b,
    estava errado: o `Rodovias.volume` já estava no main, e o Carros já o lia; com o corte da parte b, o desenho cortado entra sozinho;
  - **nas ruas**, a calçada e o canteiro não queimam (não há laje queimada, e o bloco inteiro e a laje se alternam na rampa: a borda fica
    no meio-fio); a PISTA queima num tom só por rua (`tomDaPista`): o concreto queimado se a pista dela no alcance do fogo
    (`Plano.alcanceDoFogo`, mais a meia pista) é toda de bloco inteiro (o greide da rua vai em reta: bastam as duas pontas do pedaço);
    senão, o bloco inteiro e a laje no asfalto rachado (o mesmo tom). A emenda entre as ruas fica no cruzamento, onde o `Leito` troca de
    rua. ⛑ A primeira prévia (10/10/2026) pegou as listras de preto e cinza na pista em rampa, e o conserto de então (a laje do asfalto
    escurecida) não as tirou: o formato do bloco seguia decidindo, e a revisão mediu 1.323 trocas entre queimado e claro na calçada e no
    canteiro, em 42 de 60 quedas do mundo 11, e o preto contra o cinza na pista;
  - **fora deles** (o talude, o chão da planta), o bloco da superfície vira o chão queimado.
  O escritor (`queimar`): o bloco aberto para o céu vira queimado (o pavimento, o concreto queimado; a terra, o chão queimado); a laje do
  asfalto, a do asfalto rachado (a altura não muda, e os carros e o mobiliário seguem apoiados nela); no tom rachado, o asfalto inteiro
  vira o asfalto rachado. O asfalto rachado e o asfalto têm a mesma cor (a média da textura, 61, 62, 64): no bioma comum, a pista
  rachada no fogo não muda de cor (só a faixa pintada some); no arenoso e no empoeirado, ela escurece. Aberto para o céu: o ar, a planta
  e as PEÇAS DA ESTRADA (`Estrada.daEstrada`, agora visível no pacote): o caído do poste do vizinho deita até 4 blocos, passa a divisa e
  só deita em chão firme, e o queimado é firme como o asfalto: o mesmo mundo em qualquer ordem dos chunks. ⛑ Antes, a peça por cima
  segurava o bloco (a revisão mediu 11 peças de caído sobre o queimado de outro chunk, em 5 de 120 quedas).
- **Os postes de luz:** o `Estrada.postes` pergunta ao `ObrasDaQueda.poste`, que é o `estadoDoPoste` do plano (a pegada inteira: o pé, o
  braço, o caído), pela conta; o que não nasce sai antes do mundo ser lido.
- **As árvores do canteiro:** a regra da árvore morta do canteiro foi para o `Leito.arvoreDoCanteiro` (a conta, sem o mundo), e o
  `Estrada.canteiro` pergunta ao `ObrasDaQueda.arvore`: no núcleo, num monte, no voo baixo e na asa baixa ela sai inteira ou fica o toco de
  1 (a tabela 4.8; no fogo, como está). Nunca meia árvore.
- **O mobiliário** (a `Sinalizacao.daMetropole`, que lê o `queda` da planta pronta): nenhuma outra decisão muda (o lugar, o sorteio e a
  vizinha de cada peça são os de antes; a placa e a faixa que a queda levou contam como postas). O objeto cuja pegada (o pé e o braço do
  semáforo, o pé da placa, as duas fileiras do abrigo) encosta no núcleo ou num monte não nasce; o de perto nasce no estado da tabela 4.8
  pela coluna mais atingida da pegada (o sorteio do `estadoDoObjeto` dela), no fogo "o mínimo ou pior" (no semáforo, ⚑ a ordem do estrago:
  o apagado e o torto viram a estrutura; o amassado, o caído e o sumido ficam). O caído deita para fora do núcleo: o semáforo troca o lado
  e, se os dois encostam, fica o toco cortado; a placa fica no toco. A faixa de pedestre não é pintada no núcleo nem nos montes. O abrigo
  que não nasce deixa o ponto da linha (o ônibus é do mod Carros, que tira o que a queda engole). O que a queda mudou fica anotado
  (`naQueda`: o tipo, a coluna, a zona, o estado de antes, o da tabela e o que ficou), para as medidas e o `/dd` da parte e.
- **O que a parte c mudou na API do plano** (o `QuedaNaMetropole`; o hash dos 500 planos não muda, a assinatura não tem as marcas): a base
  do núcleo dentro do lote é o PISO dele (era o chão da planta, de 3 abaixo a 3 acima do piso: a beira saía num degrau de até 4 no chão do
  lote arrasado); a base na rua é o asfalto que a Estrada põe (o greide da rua do `Leito`, o `Cidade.asfalto`; o chão da planta menos 1
  errava de 1 em 5% das colunas da rua no núcleo); a beira fecha as PONTAS do sulco (só corria dos lados, e o fundo de 2 do fim do sulco
  encostava no canteiro da avenida: o degrau de 3); e, sobre a linha rasa do metrô, nenhuma marca cava mais que 1 (só o sulco tinha a
  regra, e a bacia em T cavava 2 em cima do túnel raso). Cada uma com a regra dela, desligada só na prova (PISO_DO_LOTE, ASFALTO_DA_RUA,
  PONTAS_DO_SULCO, FUNDO_SOBRE_O_METRO). O mod Carros lê o mesmo `topo`: segue junto. Na revisão (10/10/2026), só leitura, sem mudar
  plano nenhum: `noArrasado(x, z)` (a coluna é da zona do arrasado de um lote, a mesma do `podeCavar` e do `lugarDePeca`) e
  `alcanceDoFogo()` (o raio do fogo vezes a beira mais larga do `noFogo`).
- **As regras da prova da parte c** (`ObrasDaQueda.Regra`, nunca no jogo): LIMPAR_ACIMA, MONTE_FORA_DOS_LOTES e MOBILIARIO (os postes, o
  mobiliário e as árvores sem ler a queda); desde a revisão (10/10/2026), LOTES_ABERTOS (nenhum lote queima), QUEIMA_PELA_FAIXA (o
  formato do bloco decide: as listras), PECAS_DA_ESTRADA (a peça da estrada por cima segura o bloco), IDADE_COM_RUIDO (os trechos de 8
  cortados no eixo) e BORDA_DO_RASTRO (o rastro em retângulo); desde a segunda revisão (10/10/2026), QUINTAL_ABERTO (o lote de pé
  inteiro sem fogo: os riscos contornando os lotes); desde a primeira rodada no jogo (11/10/2026), MONTE_LIMPO (o monte sem limpar
  acima: o tronco e o monte do desabamento por cima dele).
- **O que ficou de fora:** a laje de asfalto rachado solta na borda do núcleo (o plano, 4.5, "15 a 30%, só na borda"): toda coluna da beira
  é lugar de peça do mod Carros (o `lugarDePeca`), e o plano pede só bloco inteiro onde o Carros põe peça (3.6); a laje em cima do topo
  deixaria a peça meio bloco enterrada. Fica para a integração com a parte d decidir (⛑ decidido na integração, 10/10/2026: a laje entra,
  e o chão do mod Carros a conta como a laje da rua; abaixo, "A integração"). A laje da calçada e a do canteiro não queimam, e a
  pista em rampa fica no asfalto rachado (não há laje queimada: bloco novo, pergunta ao dono). Na conta, 91 das 1.343 ruas no fogo das
  500 quedas são pretas (6.255 colunas da pista) e 1.252 rachadas (93.576): o asfalto rachado tem o tom do asfalto de antes (a média
  60 a 61 de cinza), e no bioma comum a pista no fogo fica como estava (só a faixa pintada some); só no arenoso e no empoeirado ela
  escurece. Com uma laje queimada, a pista inteira pode ir ao preto. No lote de pé, o piso sem teto, a base e a quadra ficam sem queimar
  (o `queimar` as levaria ao chão queimado, a terra: o material errado). O chão da zona do arrasado queima no piso, depois da
  Construcao: o que a parte b deixar ali (o entulho fora do monte, a fuligem) fica por cima, e o bloco debaixo não queima (só o aberto
  para o céu); se o entulho do arrasado for da parte b, a altura dele se combina na integração.

Medido (ObrasDaQuedaTest, 10/10/2026, na conta: as 500 primeiras metrópoles dos 5 mundos do FerroviasTest com a chave "todas", 75.887
chunks, de 50 a 105 s com um mundo por thread; sem rodada no jogo; refeito nas duas revisões do mesmo dia). Cada linha com a prova (a regra
da produção desligada, ou a ordem trocada):

| o quê | medida |
|---|---|
| 1. a ordem dos chunks | 1.355 chunks de 8 quedas embaralhados em instâncias novas: as obras (21.256 colunas, cada instância com o próprio `Rodovias.volume`), os postes e o mobiliário de cada chunk iguais; o mundo que os postes e a obra escrevem (o simulador das escritas que cruzam a divisa e, desde a revisão, do queimado, que lê o bloco de cima: 4.856 blocos queimados, os quintais inclusive) igual nas duas ordens. A prova: o poste sem a conta da queda (MOBILIARIO) muda o mundo com a ordem (1 de 40 quedas: o braço do vizinho por cima da vala, cortado ou no ar). Só pelo pé (a regra de antes da segunda revisão da parte a), 0 de 20: perto do sulco a asa já derruba o poste, e o caído que entra no núcleo sai cortado nas duas ordens. O queimado com a peça da estrada segurando o bloco (PECAS_DA_ESTRADA): 0 de 250 quedas mudam (com a faixa decidindo, o caído deita na calçada, que não queima); a prova, na calçada que queimava (as duas regras de antes), 1 de 250 (raro: no fogo o poste vira toco), e o controle (só a faixa de antes, a peça não contando), 0 de 250. O prédio de madeira encostado no núcleo (a crítica, 16): 59 quedas com troncos de lote (o pilar e a faixa do estilo madeira, a árvore do parque) a 1 coluna do núcleo, 2.302 troncos, 1.560 no próprio núcleo acima do topo; com o laço próprio, nenhum tronco fora do núcleo muda, em nenhuma ordem. A prova: o limpar com o "derrubar" da Estrada (ES:560, no simulador), 276 troncos fora do núcleo saem, e o mundo muda com a ordem em 2 quedas |
| 2. o topo é um só | 491.115 colunas do núcleo nas 500 quedas, todas do índice e com o `topo` do plano; a coluna simulada (a de antes pela conta: a laje, a árvore, o chão; as faixas da obra) acaba no topo em todas. As marcas: −6 a −3 (a cratera) 10.331, −2 185.668, −1 153.803, 0 46.897, +1 88.466, +2 5.950; os materiais: terra 230.458, chão queimado 185.473, areia da idade 45.152, asfalto rachado 9.616, chão 7.858, concreto queimado 6.571, calçada 5.987 (o rastro desfiado devolve à terra, ao asfalto e à calçada o que ele não queima). A prova: sem limpar acima, 10.350 colunas de 10 quedas acabam fora do topo |
| 3. nenhum limiar acordado | nas 117.906 beiras do núcleo fora da cratera, o degrau criado (com a obra menos sem ela) de −2 a 2 (2.610 beiras com 2); na pista plana, 0 de 6.738 beiras com degrau; na rampa da cratera (7.814), até 2. Nenhuma das 325.469 colunas do núcleo na rua vira ponte na ordem do `Estrada.place` (lida do fonte: as ruas, a Construcao, a obra, o Mobiliario). As provas: a obra antes das ruas, 82 pontes e 229.883 valas aterradas; a base do lote pelo chão da planta, o degrau criado até 4 (65 de 3); as pontas do sulco abertas (pela avenida), até 3 (44); a base da rua pelo chão da planta, 9 de 294 beiras da pista plana com degrau |
| 4. o metrô | 2.392 colunas do núcleo sobre a linha rasa (em 18 quedas): nenhuma cava mais que 1, nenhuma no teto do túnel (o topo do lastro + 7) ou abaixo; nenhuma coluna da cratera a menos de 3 de uma linha; nenhuma coluna do núcleo nem dos montes nas reservas dos acessos e nos afundamentos. A prova: o fundo de cada marca sobre a rasa, 286 colunas cavando 2 em 5 quedas |
| 5. nada de pé no núcleo nem nos montes | 160.262 postes perto das quedas: 1.395 não nascem, 1.837 mudados, nenhuma peça (o pé, o braço, o caído) no núcleo ou num monte; 249.089 objetos do mobiliário, nenhum bloco nem linha de faixa neles. Não nasceram 693 semáforos, 212 abrigos e 119 placas (as do ponto de ônibus inclusive); 232 faixas inteiras e 724 em parte apagadas. A prova: o mobiliário sem ler a queda, em 20 quedas, 293 peças de poste, 424 blocos e 690 linhas de faixa no núcleo ou num monte |
| 6. os estados forçados | todo objeto na zona forçada num estado da tabela 4.8 (o fogo, o mínimo ou pior), e as chances a 3 desvios: o poste na asa baixa (1.465) toco 576, caído 609, sumido 280; o semáforo na asa baixa (437) estrutura 161, caído 186, sumido 90, no voo baixo (71) caído 30, sumido 41; a placa na asa baixa (285) toco 109, caído 113, sumido 63; o abrigo na asa baixa (168) destruído 80, estrutura 88; a árvore no voo baixo (248) saiu 181, toco 67, na asa baixa (423) saiu 230, toco 193. A prova: o mobiliário sem ler a queda, em 30 quedas, 99 objetos fora da tabela (o poste inteiro na asa baixa, o semáforo apagado, o abrigo inteiro) |
| 7. os montes | 342.442 colunas de monte fora dos lotes: nenhuma num lote, nenhuma além do raio − 24; o monte do plano em nenhum lote intocado; 252.660 colunas de chão queimado fora do núcleo. A prova: sem a regra do lote, 6.167 colunas de monte em lotes de 20 quedas |
| 7b. o chão queimado (as duas revisões) | 444.787 colunas no fogo fora do núcleo e dos montes (dentro do chão aplainado, fora da praça), 252.660 queimam (no mergulho, 58.051 de 78.351). Por tipo, queimam: o chão 80.314 de 80.314; o lote aberto 19.331 de 19.331; a zona do arrasado 27.037 de 27.037; o quintal aberto do lote de pé (lido do desenho pela conta do teste) 26.147 de 26.147 (o chão 22.759, a calçada 2.714, o asfalto 340, o concreto 277, a vaga 57); o resto do lote de pé 0 de 108.354 (o coberto 103.910; abertos para o céu, o piso 3.253, a base 647, a quadra 544); a calçada 0 de 59.064; o canteiro 0 de 24.709; a pista preta 6.255 (91 ruas) e a rachada 93.576 (1.252 ruas), todas; nenhuma coluna da pista preta com laje; nenhuma listra nas 278.927 vizinhas da mesma faixa da mesma rua. O chão queimado de fora dos lotes e das ruas: 80.314 colunas, 8% em riscos de 1 bloco (a menor corrida queimada que passa pela coluna, em x ou em z) e 23% de até 2; das 38.767 bordas dele com o que não queima, nenhuma com um quintal aberto sem queimar (os riscos que sobram ficam entre o prédio, a calçada e a pista). As provas (20 quedas cada): sem os lotes (LOTES_ABERTOS), 2.963 de 2.963 colunas do lote aberto sem queimar; pelo formato do bloco (QUEIMA_PELA_FAIXA), 880 listras em 13.423 vizinhas, 3.963 calçadas e canteiros queimados e 2.697 colunas da pista preta com laje; sem o quintal (QUINTAL_ABERTO, 40 quedas), 3.065 de 3.065 colunas de quintal sem queimar, 2.711 das 7.333 bordas do chão queimado encostadas num quintal, e os riscos de 1 bloco em 23% do chão queimado e de até 2 em 40% (com a regra, nas mesmas quedas: 0 bordas, 8% e 26%). O desenho que os testes passam ao `doChunk` (a conta do `Rodovias.volume` guardada só por queda: guardada nos 5 mundos do teste, ela estourou a memória da JVM dos testes no build inteiro) é o do `Rodovias.volume` em 1.425 de 1.425 lotes da extensão de 5 quedas; a prova (o desenho do lote seguinte), 1.425 diferentes |
| 7c. a idade e o rastro (a revisão) | a idade: 275.610 colunas de terra revirada, 45.152 cobertas (16%: 20 a 40% do comprimento, de um lado só), 3.454 do lado de lá do eixo; 622 corridas ao longo do sulco, 47% com o comprimento múltiplo de 8 (± 1; no sorteio de 5 a 12, 3 dos 8 comprimentos). O rastro: 116.404 colunas fora do fogo, 81.902 queimam; 2.767 de 16.080 fatias cheias, 1.952 de 2.036 pontas desfiadas. As provas (40 quedas cada): a idade de antes (IDADE_COM_RUIDO), 0 de 4.363 do lado de lá e 100% de 64 corridas em múltiplos de 8; o rastro de antes (BORDA_DO_RASTRO), 1.460 de 1.460 fatias cheias, 0 de 194 pontas desfiadas |
| o escritor (a revisão; a crítica, 16) | os testes rodam a conta; o escritor, que só o jogo roda, fica preso no fonte (`oEscritorSoMexeNaColuna`, como a ordem do place): nada do `limparAcima`, do `derrubar` nem do `Estrada.chao`, o heightmap só no limite do LIMPAR_ACIMA, toda posição da própria coluna. 0 violações; as provas (o fonte trocado: o laço pelo limpar da Estrada, o queimado lendo o heightmap, a posição do vizinho), 1 violação cada |
| 8. nenhuma meia árvore | 3.719 árvores do canteiro nas zonas (540 nos montes): 2.067 saem com o núcleo, 540 com o monte, no voo baixo 181 saem e 67 ficam no toco, na asa baixa 230 e 193, no fogo 441 ficam; nenhuma meia árvore. A prova: a árvore sem ler a queda, 14 meias árvores (o tronco furando o monte) em 10 quedas |
| 9. o custo | a conta do chunk de 0,03 a 0,05 ms na mediana conforme a rodada (p99 de 0,8 a 1 ms; o teto do plano, 4.9: 1 ms a mais por chunk); desde a segunda revisão, de 0,03 a 0,05 ms na mediana e p99 de 1,2 a 1,5 ms: o teste desenha o prédio no primeiro chunk do lote, e no jogo a `Construcao` já o desenhou no mesmo chunk (o `Rodovias.volume` guardado). A sinalização da cidade da queda igual à de sem ela (de −3 a +9% conforme a rodada, 5 a 9 ms; o teto: + 20%). Por queda: 923 colunas do núcleo na mediana (de 197 a 2.255), o corte mais fundo 2 (até 6, a cratera), 647 colunas de monte (até 2.352), 379 queimadas fora do núcleo (até 2.231) |

A prévia (`PreviaDasObrasDaQuedaTest`, os PNG na pasta da variável DEVILSDEN_PREVIAS): 2 quedas de cada jeito do mundo 11, inteira e de
perto (o núcleo com 20 em volta): o núcleo pelo material e pela fundura, os montes pela altura, o chão queimado, as ruas, os lotes (desde
a segunda revisão, o prédio, lido do desenho, mais escuro que o quintal aberto), as árvores do canteiro, os postes e o mobiliário (de pé,
mudados, os que não nasceram); o queimado pelo tom da conta: o preto; a pista rachada na cor da pista de antes, com um ponto claro de
perto (no bioma comum, a cor dela não muda no jogo: o asfalto rachado e o asfalto têm a mesma média; ⛑ até a segunda revisão, a prévia a
pintava num cinza mais escuro, que lia como fogo). Conferidas pelo agente em 10/10/2026, de novo depois de cada revisão: pela avenida, o
sulco corre no canteiro e come a avenida de calçada a calçada, e no fogo do fim o chão entre os lotes e o quintal deles queimam até o pé
dos prédios (os riscos contornando os lotes, que a segunda revisão pegou, saíram), a calçada e os prédios ficam, e a pista em volta segue
na cor de antes; pela grade, a diagonal pelos quarteirões com os montes nas fachadas e no cruzamento do fim, as manchas do rastro desfiadas e a
areia da idade em manchas de borda irregular, passando do eixo; o mergulho (2982, 78058), a cratera no meio do lote arrasado com o
queimado em volta dela no chão do lote (o disco do arrasado no fogo), e o outro (7249, 53695), a cratera no cruzamento com os cantos dos
lotes arrasados queimados; a pista em volta é a rachada, que no jogo fica com a cor de antes (só a faixa pintada some); sem monte nos
dois (o plano não põe monte no mergulho). ⛑ A descrição de antes da revisão ("a cratera no cruzamento com o queimado em volta") não
valia para o primeiro mergulho: o queimado eram tiras na calçada; e a da primeira revisão ("a pista em volta no tom rachado") lia o
cinza da prévia como fogo. O que olhar nas fotos do jogo (a parte e): a calçada clara dentro do fogo (a borda no meio-fio), a pista em
rampa no fogo como estava, o quintal queimado até a parede do prédio, a idade lida como areia e não como mancha, o degrau de 2 do fim
do sulco no canteiro.

Onde quebra: **degrau de 3 ou mais na beira do sulco** (a base do plano deixou de ser a superfície da Estrada, ou a beira deixou de fechar
uma ponta: o `nenhumLimiarAcordado`); **a vala aterrada ou a rua em ponte por cima dela** (o `ObrasDaQueda.construir` saiu de depois da
Construcao: o teste lê a ordem no fonte); **meio semáforo ou meia placa na beira da vala** (o objeto passou a ser decidido sem a pegada
inteira, ou alguém escreve o mobiliário no núcleo: o `nadaDePeNoNucleo`); **galho de árvore voando em cima do monte** (o canteiro deixou
de perguntar ao `ObrasDaQueda.arvore`); **a areia ou o cascalho do fundo caindo** (o vão debaixo do topo deixou de ser enchido antes do
topo); **listras de claro e preto na rua em rampa dentro do fogo** (o formato do bloco voltou a decidir quem queima: o `oChaoQueimado`);
**o lote aberto ou a zona do arrasado sem fogo, ou o prédio de pé queimado** (o `oChaoQueimado`); **riscos pretos contornando os lotes,
com o quintal claro dos dois lados** (o quintal aberto deixou de ler o desenho do prédio: o `oChaoQueimado`); **o chão queimado debaixo
do caído do poste dependendo da ordem dos chunks** (o queimar voltou a respeitar a peça da estrada: o `aOrdemDosChunks`); **a areia da idade em
retângulos de 8 cortados no eixo, ou o rastro em retângulo** (o `aIdadeEORastroSemPadrao`); **o pilar de madeira do prédio do lado
sumindo** (o escritor voltou a chamar o `limparAcima` ou o `derrubar`: o `oEscritorSoMexeNaColuna`); **o tronco ou o monte do desabamento
em cima do monte da queda** (a coluna do monte deixou de limpar da base para cima: o `oMonteAcabaNoTopo`); **o cascalho, a lama seca ou a
rocha destruída voando sobre a rua, o núcleo ou dentro dos prédios** (a cratera ou o espinho do leito seco deixou de perguntar ao terreno
reservado: o `TerrenoReservadoTest`).

#### A integração (M4A2h, 10/10/2026: as partes a, b, c e d juntas)
As partes b, c e d correram em paralelo sobre a parte a e foram juntadas sem o build inteiro. A integração rodou o build com tudo junto,
achou a causa de cada teste que caiu entre as partes e decidiu as pendências que cruzavam as partes, cada uma pela medida; as escolhas
que o dono vê nas fotos ficam como ⚑ proposta do agente. As do avião (o mod Carros) estão no [[13-os-avioes]], "A integração do M4A2h".

O que caiu juntando, e a causa:
- **O desenho da obra e o do jogo** (`ObrasDaQuedaTest`, 273 lotes diferentes): o teste da parte c desenhava o lote sem o corte da parte b
  (o `Arquiteto.projetar` sem o `NaQueda`), e o jogo, pelo `Rodovias.volume`, desenha com ele. O teste passou a desenhar com o
  `Arquiteto.naQueda` da planta, como o jogo.
- **O pilar de madeira encostado no núcleo** (`aOrdemDosChunks`): o pior caso da parte c (o tronco do lote no núcleo, que o laço próprio
  não pode derrubar para fora dele) sumiu do desenho do jogo: a parte b esvazia o núcleo do arrasado (o núcleo vazio), e no desenho
  cortado nenhum tronco fica nele. O pior caso agora sai do desenho sem o corte (o que prova o laço próprio), e o teste confere que o
  desenho cortado deixa 0 troncos no núcleo.
- **A memória dos testes das Ruínas** (o build inteiro caiu por falta de memória): o `ObrasDaQuedaTest` guardava os 5 mundos dele até o
  fim da JVM dos testes (512 MB), e com os desenhos cortados da parte b ao lado não cabia. Os mundos saem no fim da classe (`@AfterAll`).

As decisões (a medida de cada uma):
- **A silhueta legível** (a pendência da parte b; a escolha é do plano, `Regra.SILHUETA_LEGIVEL`): o plano escolhia o primeiro rasgo
  elegível, e a silhueta saía onde não se lê: a deriva do jato largo (11,3 acima do eixo) passando do telhado, ou, pela avenida, o
  avião batendo de raspão na fachada (4 a 12°), o desenho esticado. Agora cada elegível tem uma NOTA: 2, de frente (o eixo entra a até
  45° da normal da fachada, `ANGULO_DA_SILHUETA`, pelo `anguloDaEntrada`) e com a deriva inteira debaixo do telhado (com 1 de folga,
  `FOLGA_DA_DERIVA`, pela lâmina da deriva da `FaixaDoAviao`); 1, só de frente; 0, os outros. Vale o de maior nota (no empate, o
  primeiro), e a quebra forçada (nenhuma asa quebrada antes) também vale quando o rasgo de asas inteiras tem a nota maior. Medido nas 609
  quedas: a silhueta em 126 (20,7%; o dono pede ~20%): de frente com a deriva debaixo do telhado 12, só de frente 60, de raspão (ou o eixo
  ao lado do lote) 54; o ângulo da entrada, 11° na mediana (p90 42°). A prova (a escolha de antes, 120 quedas): 2 com a nota menor que a
  de outro elegível. ⚑ Proposta do agente: a nota prefere, não exige. Como regra dura, a silhueta cairia a 12 das 609 (2%, as de frente
  com a deriva debaixo do telhado) ou a 72 (11,8%, só de frente): ela se perderia nas 54 quedas em que nenhum rasgo elegível é de frente
  (todos de raspão, ou com o eixo ao lado do lote), e não por causa da avenida. ⛑ A revisão da integração (11/10/2026): este texto dizia
  que pela avenida o rumo corre ao longo das fachadas e o de frente quase não existe; o medido (`aSilhuetaDoDono`) diz o contrário: pela
  avenida, 55 dos 98 rasgos elegíveis são de frente (56%), e pela grade, 27 de 52 (52%); o raro, nos dois, é o de frente com a deriva
  debaixo do telhado (6 e 7). A prévia das fachadas (olhada pelo agente na integração, 10/10/2026) mostra o porquê da nota: a silhueta
  do edifício de 6 pela avenida (a primeira das prévias, de raspão) sai como um furo no alto, com o aço para fora, e não se lê como um
  avião. As fotos decidem (a parte e).
- **O bairro queimado** (o texto contra o código): o plano, 3.5, diz "os prédios a até o raio dele, sem corte"; o código da parte b
  queima o bairro em todo prédio a até o raio, com golpe ou não. Vale o código: o golpeado no bairro fica mais perto do fogo que o
  vizinho de pé, e sem o bairro o telhado de telha dele ficaria inteiro ao lado dos vizinhos sem telhado. Medido: 1.733 dos 6.395
  golpeados das 500 quedas ficam no bairro, 46 deles com telha no desenho de antes do corte. O "sem corte" do plano fica lido como
  "também os sem corte"; a linha do contrato, acima, diz "com golpe ou não".
- **A linha do contrato do chão queimado** (a parte c): "fora dos prédios de pé", com o quintal aberto do lote de pé, como a conta faz
  desde a segunda revisão dela.
- **A tabela da `FaixaDoAviao`** (a trava de coerência da parte d): o topo da deriva do jato médio, 7,33 (o desenho; era 7,93), o
  comprimento de toda variante até a ponta da deriva (o do jato largo era o da fuselagem até o fim do cone, 55, 61,5 e 68: agora 58,3,
  64,8 e 71,3), e, por variante, a asa, o motor, a deriva e o tonel da asa atrás da ponta do nariz e o grupo da cauda (o comprimento e a
  meia largura), no lugar das frações de toda família. A varredura arrasta cada lâmina pelo lugar dela (a asa e o motor do jato largo de
  4 e 5 tonéis ficavam ~7 a 9 blocos na frente dos do desenho). O hash dos 500 primeiros planos mudou (0x3DCEB016F0A3AD67).
- **O centro do fogo** (`Regra.FOGO_ATRAS_DO_NARIZ`): o plano sorteava o centro de 0,8 a 0,95 de T a S sem saber do avião, e o tonel da
  asa do mod Carros (que fica na ponta do nariz até o tonel atrás do nariz, com o nariz até S) passava de meio raio do centro em ~metade
  das quedas com fogo. Agora o centro nunca fica mais perto de S que a ponta do nariz até o tonel da variante (e nunca antes de T). Medido:
  401 rasantes com fogo, 254 com o centro puxado para trás, nenhum até T (o deslize mais curto que a ponta até o tonel); a prova (o sorteio de antes, 60 quedas), 36 com o centro
  na frente do que o tonel alcança. No mod Carros, o tonel a até meio raio do centro em 25 de 37 (antes, 17 de 38; na revisão da integração, 26 de 38).
- **A laje solta da beira** (a pendência da parte c, 4.5 do plano: "15 a 30%, só na borda"): entra. O plano diz onde (`lajeSolta`: a
  coluna da beira do núcleo com o topo no ASFALTO RACHADO, isto é, a PISTA da rua pela faixa do Leito, a mesma que a parte c lê para o
  material do topo, sem a marca queimada e sem a terra jogada; a fração da queda sorteada de 15 a 30%, `LAJE_NA_BEIRA`, pelo ruído da
  coluna; `Regra.LAJE_SOLTA`), a parte c escreve a laje de asfalto rachado em cima do topo (`Material.LAJE_RACHADA`), e o chão do mod
  Carros (`ChaoDaMetropole`) a conta como a laje da rua: o chão meio bloco acima, a peça deita nela e o miúdo não vai nela. ⛑ A revisão
  da integração (11/10/2026): o `lajeSolta` pedia só a rua da marca, e 63% das lajes ficavam fora do asfalto (a sonda da revisão, 577
  lajes em 60 quedas: no asfalto rachado 214, na calçada esmagada 180, no concreto queimado 176, no chão 7); o teste contava toda beira
  da rua como "no asfalto" (as 22.326). Agora (`Regra.LAJE_NA_PISTA`): 1.640 das 9.364 colunas da beira na pista com a laje (17,5%),
  todas em cima do asfalto rachado, nenhuma da obra fora do plano (`oTopoEUmSo`; a prova, a regra de antes em 10 quedas, 91 lajes fora
  do asfalto); no plano, nas 10 primeiras quedas guardadas, 50 de 239 (20,9%), cada uma na pista pelo Leito das ruas da planta, e
  nenhuma sem a `Regra.LAJE_SOLTA` (`oLeitoEALajeDoPlano`); no mod Carros, 7 objetos deitados nela, em 6 quedas (a prova pelo
  contrato, desde a revisão da revisão: a cena sem a regra no mundo 22 deixa 3 objetos dentro da laje em 3 das 55 quedas refeitas; o
  [[13-os-avioes]]). A prévia das obras pinta a laje por cima do topo (olhada pelo agente: na beira
  da pista, ao lado do asfalto rachado). ⚑ Proposta do agente: a laje entra (o plano a pedia) e o Carros a conta, em vez de tirá-la de
  toda coluna onde ele pode pôr peça.
- **O leito da cauda presa** (a parte b, `RegraDoCorte.LEITO_DA_CAUDA`; o plano, `Cauda.noLeito`): nenhuma cauda presa aparecia com o
  corte (0 de 19 pedidas: o topo do alto cortado é de paredes, de aço para fora e de lajes de andares diferentes). O plano escolhe o
  prédio da presa só com o LEITO (o eixo do voo cruza o corpo do prédio de 3 a 8 andares, antes de T, com a laje de todo andar debaixo do
  grupo da cauda da variante e 2 de folga; com a `Regra.LEITO_DA_CAUDA` desligada, a presa de antes e leito nenhum: ⛑ a revisão da
  integração, 11/10/2026, a regra desligada ainda devolvia o leito do último alto cortado quando ele tinha um), e a parte b desce o corte
  até a laje do andar de baixo nas colunas do leito (o entulho que cai nele sai no fim, e a laje só se fecha onde tem apoio embaixo).
  ⛑ A revisão da integração (11/10/2026): o leito saía cortado à faca (o retângulo girado de chão plano e paredes retas de 1 a 4 andares,
  sem o aço para fora: na sonda da revisão, o vizinho de fora 1 andar ou mais acima em 77 a 97% das colunas da beira, e no mapa de alturas
  uma vala reta de 11 a 12 colunas). Agora, em volta do retângulo, a BEIRA quebrada (`RegraDoCorte.BEIRA_DO_LEITO`; ⚑ proposta do
  agente): o corte em degraus que SOBEM PARA FORA até a altura do corte de antes (também no telhado que a faixa não cortou, ao lado do
  leito mais largo que o furo), o aço para fora de 1 a 4 e o ferro puxado, e o andar esmagado escorrendo para cada degrau numa rampa de
  entulho. ⛑ A revisão da revisão (11/10/2026): a beira sorteava o alcance de 1 a 3 sem olhar o alto do corte e só fazia a rampa no
  andar logo acima do leito; a medida de antes olhava só o primeiro anel em volta do chão plano, e a rampa de entulho escondia a parede
  de pé logo atrás dela (no edifício de 8 do mundo 11, um salto de 8 a 14 blocos a 2 ou 3 colunas da borda, paralelo ao retângulo: a
  parede reta só empurrada para fora). Agora, depois de uma MARGEM plana de 1 bloco (`MARGEM_DO_LEITO`: com a subida desde a borda, a
  presa do sobrado de 4 do mundo 22 saía dos 3 apoios nos 5 lugares do leito, o grupo girado apoiado na subida), o ALCANCE vem do alto
  do corte (a subida de `SUBIDA_DA_BEIRA`, 2,5 blocos por coluna, de 0,7 a 1,3 dela em manchas de 2: o contorno pelo ruído), até a
  `BEIRA_DO_LEITO` (de 3 para 6 blocos), o degrau é a fração do alto pela distância (±1 bloco de ruído por coluna), e a rampa de
  entulho vai em todo degrau (só no ar: o baú, a escada e o vidro ficam). O retângulo segue inteiro plano: com o chão plano só no
  grupo da cauda e 1 de folga, a cena não achou a presa em nenhuma das 3 quedas que a pedem nos mundos 11, 22 e 33 (o centro de massa
  do grupo não é o meio do retângulo, e a rampa ficava debaixo dos profundores). Medido (o leito em todas as 609 quedas, desde a
  revisão da revisão: nas 500, eram 3 prédios): 4 prédios, 535 colunas do leito, 508 planas e firmes (95,0%; a prova, sem o leito,
  283); a beira pelos RAIOS (de cada coluna da borda do leito, para fora pela normal do lado mais perto, até 8 fora dele, 2 além da
  beira; o entulho da rampa conta como chão), nos 3 leitos com o poço (o quarto fica no telhado, sem parede nenhuma): 25 de 120 raios
  com a parede de 1 andar ou mais (20,8%; a trava, 40%), nenhum com a de 2 andares (a trava, 5%), o maior degrau 7, o aço para fora
  em 95 colunas da beira; a beira de antes, pelos raios até 5, 40 de 120 (33,3%) e 9 com a de 2 andares; a prova (o leito à faca),
  96 de 120 (80,0%) e 30 com a de 2 andares (25,0%), o maior degrau 12, o aço em 64. A prévia (`queda_leito_da_cauda_*`, o prédio de
  cima e em dois cortes, antes do corte, à faca e pronto), olhada de novo pelo agente: a margem plana em volta do leito e a rampa de
  entulho subindo dela até a fachada em degraus, o aço em volta. ⚠ A presa fica rara e SÓ NO TURBO-HÉLICE: a cauda das 609 quedas, de pé 267, deitada 338 e presa 4 (antes,
  presa 88, quase todas sem lugar para a cauda); as 4 são do turboelice_regional (4 dos 118 rasantes dele; o jato largo 0 de 174, o
  médio 0 de 148 e o regional 0 de 55: o grupo da cauda dos jatos não cabe com a laje de todo andar debaixo dele; sem a regra, a presa de
  antes volta em 81 das 250 quedas refeitas, das quatro famílias, nenhuma com o leito; `oLeitoEALajeDoPlano`), e uma delas (o hospital
  de 6 andares) fica no telhado inteiro (o corte só tirou o que estava acima da laje do teto); as outras, de 3 a 4 andares abaixo do teto
  (o edifício de 8, duas vezes, e o sobrado de 4, até o térreo): o "O que o dono decide" do [[13-os-avioes]].
- **O chão da parte c debaixo do avião e a altura dos montes:** o chão do mod Carros (`ChaoDaMetropole`) lê o mesmo plano que a obra
  (o `topo`, o `monte`, a `lajeSolta`); o `oChaoDaParteC` (no mod Carros, novo) o confere contra o `ObrasDaQueda.doChunk`: nas 30
  primeiras quedas do mundo 11, as 30.525 colunas do núcleo na mesma altura (o topo, e a laje meio bloco acima), e nas 20.461 colunas de
  monte o obstáculo do Carros nunca abaixo do monte da obra (na mesma altura em 3.029; acima no resto, o de sobra: a coluna proibida
  fica alta). As provas: o chão do Carros sem a laje solta, 101 colunas do núcleo diferentes da obra (eram 342 com a laje em toda beira
  da rua, antes da revisão da integração); e 18.343 montes acima da rua debaixo deles (o chão sem o monte ficaria abaixo dele).
- **Os postes e o mobiliário da parte c com os carros de antes** (o `NoPoste` e o `NaCalcada`): o `oMobiliarioDaParteC` (no mod Carros,
  novo) confere os veículos que o Estacionar põe nos chunks de 20 quedas (4.240) contra os postes no estado que a parte c escreve (o
  `estadoDoPoste`: o caído forçado, o virado para fora do núcleo, o que não nasce): nenhum numa peça de baixo de um poste (o pé, o toco, o
  caído deitado), nem sem o filtro único; e os 163 carros batidos no poste, todos num poste que a queda deixa batido (o
  `NoPoste.batidoDePe`). A prova: pela regra de antes (o `NoPoste.conferir` sem perguntar à queda) e com o filtro, 13 batidos num poste
  que a queda derruba, apaga ou deixa no toco, em 40 quedas. O semáforo, a placa e o abrigo entram nas reservas da Frota pela mesma
  `Sinalizacao` que o Mobiliario escreve (a da planta com a queda): o estado forçado de cada um é o mesmo objeto.

A REVISÃO DA INTEGRAÇÃO (11/10/2026; a sonda de quem revisou, conferida e refeita aqui, cada correção com a prova pela produção):
- o leito da cauda presa à faca → a beira quebrada (acima, "O leito da cauda presa"; `CorteDaQuedaTest.oLeitoDaCaudaPresa`);
- o leito vazio quando a presa não coube → a cauda deitada no leito (o [[13-os-avioes]]; `aCaudaPresaNoLeito`);
- a laje solta fora do asfalto → só na pista, sem a marca queimada (acima; `ObrasDaQuedaTest.oTopoEUmSo`, `oLeitoEALajeDoPlano`);
- os 3 apoios da presa conferidos pelo número da própria produção → medidos na pose posta (o [[13-os-avioes]]; `apoiosDaPose`);
- a `Regra.LEITO_DA_CAUDA` desligada ainda com o leito, e as regras do leito e da laje sem prova → `oLeitoEALajeDoPlano`;
- o porquê da silhueta como preferência, contra o medido → reescrito (acima, "A silhueta legível");
- a presa só no turbo-hélice e o leito no telhado, fora do que o dono decide → no [[13-os-avioes]], "O que o dono decide";
- a tabela da parte a e a contagem dos testes desatualizadas → atualizadas no lugar (abaixo, "Medido");
- nenhuma prévia da laje nem do leito → a laje na prévia das obras e o prédio da presa (`queda_leito_da_cauda_*`), olhadas.

A REVISÃO DA REVISÃO (11/10/2026; a sonda de quem revisou, conferida aqui):
- a beira do leito medida só no primeiro anel, com a rampa de entulho escondendo a parede de pé atrás dela → a medida pelos raios até
  2 além da beira, e a beira que sobe pelo alto do corte com a rampa em todo degrau (acima, "O leito da cauda presa"; a parede de 2
  andares de 9 raios para nenhum);
- a cauda deitada no leito perdia as seções sem lugar nele (a deriva também) → cada uma tenta o tombo no leito e depois o chão do sulco
  (o [[13-os-avioes]]; `aCaudaPresaNoLeito`, a `Regra.SOBRA_DO_LEITO`);
- a prova da laje solta no contrato do Carros, que repetia o contrato → o [[13-os-avioes]], "A integração do M4A2h";
- duas datas da prévia das obras (10/10 no lugar de 11/10/2026) → corrigidas.

#### A primeira rodada no jogo (11/10/2026: o que o no_mundo achou, a causa de cada um)
A rodada m4a2h (os mundos teste_m4a2h, de 1 em 20, e teste_m4a2h_todas, com a chave; a semente 20261003; a caixa bateu com o teste: 224
metrópoles e 11 sorteadas) achou no "no_mundo" do `/dd metropole queda contar` o que não devia estar lá. A causa de cada um, achada no
código e no mundo salvo (`run/saves/teste_m4a2h*`, lido com um leitor de Anvil em Python, sem abrir o jogo), e o que mudou (cada um com o
teste e a prova pela produção, abaixo, "Medido"):
- **A lava na caixa da queda** (132 blocos na cidade A; 28 na B; 106 pela grade; 13 pela avenida; 69 na de perto, quase toda corrente):
  toda das cavernas, dos lagos de lava e das fontes do terreno debaixo da cidade, de y 30 a 78, debaixo da rua e dos prédios (na cidade A,
  o mais raso, um lago de 121 fontes a 7 abaixo da laje da calçada, a ~15 blocos do toque), nenhuma aberta para o céu, nenhuma no rasgo
  nem encostada nele. O no_mundo contava a caixa inteira dos chunks da queda, do chão da cidade − 24 para cima. Agora conta só a
  PEGADA da queda (o que ela escreve: o núcleo, os montes, o chão queimado, os lotes golpeados e as células do avião, do piso de cada
  coluna para cima, e o encostado de lado nela), e os naturais da caixa à parte ([[05-ferramentas-de-teste]]). O mundo não muda: a
  queda não cava em fluido (o vão debaixo do topo, o ENCHER, troca o fluido pela terra do bioma até o primeiro bloco firme; a beira de 0
  a 2 cerca o sulco e a bacia, e entre as colunas do núcleo o degrau não passa de 2).
- **O núcleo acima da conta** (40 de 1.239 colunas na A, 3 de 1.628 pela grade, 7 de 1.019 pela avenida), duas causas:
  1. a LAJE SOLTA DA BEIRA: a obra põe a laje de asfalto rachado em cima do topo (a integração), e o no_mundo conferia o topo do plano.
     As 7 da avenida, a da grade e 3 dos 8 exemplos da A, lidas no mundo, são a laje (o asfalto rachado no topo da conta e a laje 1
     acima).
     Agora o no_mundo confere o ALTO da obra (`ObrasDaQueda.Coluna.alto`: o topo, e a laje em cima dele);
  2. o ESCOMBRO DA CRATERA DO CHUNK VIZINHO (os outros 5 exemplos da A, perto de T: a lama seca, o cascalho, a rocha destruída e o
     pedregulho de 59 a 61, com o ar embaixo, em cima do núcleo de 56 e 57): a cratera do leito seco passa até 13 blocos para o chunk vizinho, e o
     vizinho decorado depois da cidade escreve nela pelo heightmap da geração, congelado no chão de antes da terraplenagem
     ([[../aprendizados/a-feature-do-vizinho-escreve-no-chao-de-antes]]). Não é da queda: na cidade A, 177 blocos do escombro voando a
     até 8 acima do chão na faixa de 90 × 280 em volta dela. Agora a cratera e o espinho do leito seco não nascem no chão aplainado das
     metrópoles (o `TerrenoReservado` da Terra, que as Ruínas reservam: `Rodovias.chaoDeMetropoleEncosta`, o círculo mais
     `FORA_DO_CHAO` mais 1; [[06-o-chao-do-mundo]]). Vale para as 20 de cada 20 metrópoles (o escombro voava em todas); os hashes de antes
     não mudam (são a conta, e a conta não tem feature do terreno).
- **Os montes acima da conta** (7 de 1.292 pela grade, 6 de 105 pela avenida), duas causas, as duas de antes da obra no mesmo chunk:
  1. o TRONCO DA ÁRVORE MORTA do terreno de pé no chão que a terraplenagem não mexe (a `Terraplenagem` pula a coluna que já está no
     alvo, e a árvore fica): o monte de meio bloco é só a laje de entulho, que não troca o tronco (pela grade, (2.467, 8.675): o tronco de
     86 a 88 em cima da terra, a conta 86);
  2. o MONTE DO DESABAMENTO do prédio ao lado e o ENTULHO DAS EXPLOSÕES (a `Construcao`, antes da obra): a laje de entulho dele 1 acima
     dos pedaços da queda (pela grade, (2.496, 8.560) a (2.496, 8.562): a laje a 77, a conta 76; pela avenida, (-2.731, 14.413)).
  Agora a coluna do monte limpa da base para cima antes dos pedaços (`Regra.MONTE_LIMPO`, o laço próprio do núcleo: a crítica, 16).
- **Os pendurados e o solto do sobrado rasgado** (13 e 1 na A: o lote [-17.268..-17.255]×[8.110..8.123] e o prédio golpeado vizinho, de
  z 8.126 em diante): o escombro da cratera do vizinho, o cascalho, a rocha destruída e o pedregulho a 58 e 59, com o piso de tábuas a
  56 (nenhum do corte do Arquiteto). Some com o terreno reservado.
- **As peças com o vão de 1 bloco, as colunas penduradas da face de baixo e a cauda do mergulho**: do mod Carros e da conta delas no
  no_mundo ([[13-os-avioes]], "A primeira rodada no jogo da queda na metrópole").
- **As câmeras** (a da cauda pela grade entre as paredes dos prédios; a da cidade A olhando o chão queimado, com a cauda atrás do muro):
  a linha livre até o ponto olhado e a cauda pelo meio das células dela ([[05-ferramentas-de-teste]]).

Medido (na conta, 11/10/2026, cada um com a prova pela produção; a rodada no jogo é a próxima):
- **O terreno reservado** (`TerrenoReservadoTest`, novo; as 13 metrópoles das células de -2 a 2 do mundo 22, o relevo de mentira): 4.160
  colunas a até o raio + 16 (o chão aplainado inteiro), todas reservadas; 1.664 longe de toda metrópole, nenhuma; das 3.328 colunas que a
  terraplenagem muda, 1.235 ficam fora do círculo (a prova: a reserva só do círculo as perderia); 0,001 ms por pergunta. A cratera e o
  espinho perguntam à reserva com o alcance inteiro antes do primeiro bloco, pelo fonte da Terra (as features só o jogo roda): 0
  violações; as provas (a cratera sem a pergunta, a cratera com o retângulo só da tigela, o espinho que pergunta depois das placas)
  reprovam.
- **O monte acaba no topo** (`ObrasDaQuedaTest.oMonteAcabaNoTopo`, novo): nas 20 primeiras quedas, as 14.522 colunas de monte com o que
  pode estar em cima da superfície antes da obra (3 blocos de tronco numa coluna; 2 de entulho e a laje na outra), com as faixas da obra:
  nenhuma fora do topo. A prova (`MONTE_LIMPO` desligada): 13.039.
- **O núcleo e os montes pelo alto da obra** (`IrNaQuedaDaMetropoleTest`, o mundo de mentira da chave, 5 quedas): no mundo que a obra
  escreve, 0 de 7.293 colunas do núcleo e 0 de 3.383 de monte diferentes da conta. A prova (pelo topo do plano): 36, as 36 lajes soltas.
- **Os fluidos pela pegada** (o mesmo teste): a pegada de 5.553 a 10.852 colunas por queda (de 12 a 27 lotes golpeados, de 907 a 2.083
  células do avião); toda célula do avião dentro dela; dos 4 fluidos de prova, os 2 da queda (no ar acima do piso, encostado de lado) na
  queda e os 2 naturais (7 abaixo do piso, longe) à parte. A prova (a caixa inteira, a regra de antes): os 4 na queda.
- **Os apoios pelo desenho** e **a câmera com a linha livre**: no [[05-ferramentas-de-teste]] e no [[13-os-avioes]].

#### A catástrofe (a passada visual, 11 e 15/10/2026; ⚑ proposta do agente, para o dono julgar nas fotos)
A primeira rodada no jogo mostrou, de cima, a queda como uma estrada de terra reta e estreita, o avião quase sumido e poucos prédios
destruídos. A passada visual (`QuedaNaMetropole`, a seção "a catástrofe"; as regras `FAIXA_LARGA`, `FOGO_ESPALHADO`, `DEGRADE_FORTE`,
`ASA_ARRANCA` e `CAMA_DA_CAUDA`):
- **A faixa larga**: o impacto com a envergadura inteira em T, a asa que arrasta no deslize e o LEQUE de destroços, que abre do raio da
  fuselagem até 2,4 × a meia envergadura (pelo menos 28 de cada lado) e passa de S, fechando em arco. A beira em onda (± 35% da meia
  largura, nós a cada 13 blocos, um sorteio por lado) e o dente de cada coluna: nunca uma faixa reta. Os lotes debaixo do impacto e da
  asa ficam arrasados; no miolo do leque, os de até 5 andares, o parque e o estacionamento. O chão dela: os riscos alongados no rumo, as
  valetas, a terra jogada, o entulho, o concreto rachado e as placas de asfalto soltas, e os montes do leque (1 a cada 160 blocos², de 10
  a 70).
- **O fogo espalhado**: de 5 a 9 manchas de queimado ao longo do deslize, até 0,8 da meia envergadura de lado, e as dos tanques das asas,
  cada uma de 0,3 a 0,55 do raio do fogo (0,3 a 0,5 nas asas; maiores, juntavam-se num lençol preto no jato largo, a revisão de 15/10/2026).
  Só a marca estática (o chão queimado, a fuligem, o concreto queimado): nenhum bloco de fogo nem de lava.
- **O degradê forte**: o tocado × 0,2 a 0,45 do estado, o vizinho × 0,3 a 0,55 subindo até 1 em 2 vezes o raio do bairro.
- **A cama da cauda de pé** de 0,6 a 0,76 do deslize, ao lado do sulco; o carro jogado pode ficar no chão plano do leque
  (`QuedasNaMetropole.noSulco`).
- **A prévia de cima** (`PreviaDaQuedaDeCimaTest`, o `MapaDeCima` do mod Carros): o mundo juntado visto de cima, 3 quedas de cada jeito do
  mundo 11, inteira e de perto, e as medidas (`medidas.tsv`), na pasta de `DEVILSDEN_PREVIAS`. Medido (15/10/2026): a largura destruída no
  deslize de 31 a 67 de mediana (até 123 no jato largo), o fim do leque 1,5 a 2 vezes o começo. As sondas `SondaDaFaixaTest` e
  `SondaDasParedesTest` medem a faixa e as paredes.
- **As tolerâncias novas** (⚑ pendência, a rodada no jogo decide): o degrau ao lado do arrasado em até 2,5% dos arrasados de mais de 4
  andares, até 30 blocos de parede sozinha ou em balanço nos golpeados, o grupo da cauda menor que a conta de antes em até 3 quedas, os
  jogados de volta em 10% dos varridos (a maioria some debaixo do entulho do leque).
- **As 19 de 20 metrópoles sem queda e o ermo** não mudam (os hashes de antes: `FrotaSemAQuedaTest`, `AvioesDeAntesTest`, `HashDeAntes`).

### O presídio fora da cidade (o pacote presidio e PrediosDoPresidio; M4A3, 16/10/2026; fora da cidade desde 16/10/2026)
O pedido do dono (08/10/2026, [[../design/01-capitulo-1-ambientacao]]): "Prisões e presídios: incluir o ônibus dos presidiários e mais
presença nas ruas da polícia, como viaturas fazendo bloqueios". A ressalva dele depois da corrida (16/10/2026): "bem como uma base
militar, seria interessante que o presídio ficasse periférico à cidade, porque obviamente na vida real jamais seria construído um presídio
no meio de prédios comerciais". Até 16/10/2026 o presídio ocupava um quarteirão do anel de fora da metrópole (o passo 4c da
`PlantaDaMetropole`); agora ele fica FORA do tecido urbano, na franja da cidade, com o terreno aberto em volta e um acesso asfaltado próprio
até a rodovia, no molde das bases militares ([[16-as-bases-militares]]). O desenho, o lugar e os números são **proposta do agente** (o
plano de antes: `docs/design/estudos/expansao/m4a3-policia-presidios.md`).
- **A cidade volta à planta de antes:** o passo 4c saiu da `PlantaDaMetropole` (o arquivo é o de antes do M4A3, linha a linha), e o
  bloqueio da rua da fachada saiu dos `Bloqueios`. A prova: o `HASH_DOS_PLANOS` da queda na metrópole VOLTOU ao número de antes do M4A3
  (`QuedaNaMetropoleTest`), e a planta de cada metrópole com o M4A3 ligado é a do mundo sem ele (`PresidiosTest.aCidadeVoltaAPlantaDeAntes`;
  o `asOutrasDezenoveFicamIguais`).
- **Quem tem** (`Presidios`, a conta pura): a metrópole, pelo MESMO dado do M4A3 (`Presidios.sorteada`: o sal `SAL_PRESIDIO`, o canal 1700,
  `CHANCE` 50%): as mesmas metrópoles sorteiam; uma parte não acha lugar. As vilas ficam sem: a delegacia delas tem as celas. Os outros
  sorteios nos canais 1701 a 1709 (`Presidios.CANAIS`: a folga, os andares, o giro, o tamanho do miolo, o estado, os ruídos do chão).
- **Onde** (`Presidios.sitio`): o NÚCLEO (o lote do prédio, alinhado ao mundo) a raio + folga do centro (`FOLGAS`: 40, 64, 96 ou 140, a
  partir da sorteada: a franja da cidade ou logo além), num dos 16 rumos a partir do giro, com a FRENTE (a portaria de fora) virada para a
  cidade. O primeiro candidato que passa: longe dos vulcões (640), das outras cidades (raio + 100; o Voronoi com 20), das rodovias (40), dos
  trilhos (64) e das reservas da ferrovia (48), das ruínas (raio + 36), dos aeroportos (96 do alcance, 48 do acesso), das pistas de terra,
  das quedas, dos distritos industriais e das BASES MILITARES (48 do alcance), dos postos (32); o chão cru com no máximo 16 de desnível na
  grade de 16 (H é a mediana). O ACESSO (`Presidios.acessos`): da portaria de fora até a beira de uma das 3 rodovias mais perto (a junção a
  raio + 40 do centro ou mais; também a mais perto entre as que ficam tão longe do centro quanto a portaria, para o acesso não mergulhar
  na cidade), reto ou com a SAÍDA reta de 14 ou 28 para fora e a curva, de 16 a 300 blocos, longe das cidades (raio + 32: o talude não
  entra no chão aplainado), das ruínas, das reservas da ferrovia, dos aeroportos e dos acessos deles, das pistas, das quedas, dos distritos
  e das bases (11 da caixa: o asfalto e o talude inteiros fora), das outras rodovias, dos trilhos, dos POSTOS (11) e dos BLOQUEIOS
  MILITARES (16 da caixa: a junção não cai num deles); o acesso se AFASTA do lote (`SAIDA_DO_LOTE`: da portaria, meio bloco de afastamento
  por bloco andado, uns 30°, até `LONGE_DO_LOTE`, 9,5; o resto do acesso, sempre a 9,5 do núcleo: nada de asfalto colado na cerca); a
  junção na altura do ASFALTO da rodovia (o greide do trecho), com a rodovia no chão ali (o greide a até 4 do chão cru: nem ponte nem corte
  fundo) e INTEIRA (nenhum pedaço destruído do `Desgaste` a até 11,5 da junção: `PresidiosDoMundo.alturaDaJuncao`), e a RAMPA de no
  máximo 1 em 4 e 14 no todo.
- **⛑ A revisão (16/10/2026, no mesmo dia):** quatro defeitos da primeira versão, consertados na conta (os números de "A polícia e os
  presídios", abaixo, já são os de depois):
  - **a junção na altura do chão cru:** a semente do trecho ia no `double[]` do acesso, e o `(long) a[6]` do `trechoDaJuncao` nunca dava
    a semente de 64 bits; o trecho não era achado, a junção caía na altura do chão cru (não na do asfalto) e a conferência "a rodovia no
    chão" não conferia nada. Agora compara como double ([[../aprendizados/a-semente-no-double-perde-os-bits]]); o mesmo defeito está no
    `BasesDoMundo` e no `IndustriasDoMundo`, não mexidos aqui (as bases e os distritos geram igual);
  - **o acesso colado na cerca:** o acesso direto da portaria podia sair quase paralelo à frente (26 de 94 a menos de 20°, até 34 blocos
    de asfalto rente à cerca, subindo ou descendo ao lado do lote em H); agora sai a uns 30° ou mais, e o acesso com a saída reta e a
    curva passou de 19 (de 94) para 40 (de 93);
  - **o acesso num buraco da rodovia:** a junção podia cair num pedaço destruído da rodovia (o `Desgaste`); agora não;
  - **as peças debaixo das viaturas:** 33 de 297 viaturas do bloqueio da esplanada cobriam um cavalete ou um cone (a peça atravessada no
    carro); agora a peça que cairia debaixo de uma viatura fica de fora (`PrediosDoPresidio.MEIA_VIATURA`, os sorteios seguem iguais), e o
    `NoPresidioTest` confere com a Pegada de verdade que nenhum veículo fica em cima de uma peça. E a folga do acesso às caixas das pistas,
    das quedas, dos distritos e das bases passou de 8 para 11 (com 8, o talude de 9,5 entrava até 1,5 bloco no chão de quem já o fez).
- **A ordem de leitura (o nível 4):** o sítio lê os povoados, a ferrovia, os aeroportos, as pistas de terra, as quedas, os distritos (uma
  `Industrias` própria, como as bases), as bases e os bloqueios militares (o `BasesDoMundo` do Rodovias), os postos, o chão cru e o greide na
  junção; a planta (`PlantaDoPresidio`) lê o sítio e os sítios dos outros presídios (o acesso desvia deles). **Ninguém lê os presídios**:
  só o `Rodovias.plantasPerto` (que entrega o prédio à `Construcao`, ao mod Carros e ao mod Decoração), as obras do chunk, o terreno
  reservado e o dev. O `PresidiosDoMundo` fica guardado no próprio Rodovias (`Rodovias.presidios`), e no mundo sem o M4A3 (`semM4A3`) é o
  `NENHUM`.
- **A planta** (`PlantaDoPresidio`, uma por presídio, implementa `Planta`): o prédio `Tipo.PRESIDIO` do lote inteiro (o piso em H, a frente
  para a cidade, o estado de 0,3 a 0,9, o estilo concreto ou reboco), sem explosões; o acesso escolhido ({a portaria, a curva, a junção, a
  rodovia, a estação, a altura da junção}); o que cada coluna é (`chao`: o núcleo em H, o acesso de 7 de asfalto em rampa pelo comprimento,
  o talude dele de 6, a MISTURA de 12 voltando ao natural) e o `alvo`.
- **O chão no chunk** (`ObrasDoPresidio.construir`, no `Estrada.place` depois das bases militares e antes das ruas: a rodovia faz o talude
  dela por cima da junção): o núcleo aterrado ou cortado até H, o acesso de asfalto (rachado e manchado), o talude e a mistura; o prédio é
  da `Construcao` depois, como todo prédio. As peças do bloqueio (`ObrasDoPresidio.pecas`, depois do mobiliário). O terreno reservado da
  Terra (`PresidiosDoMundo.reservado`, no `DevilsDenRuinas`): a cratera e o espinho não nascem no alcance.
- **O sítio desenhado** (`PrediosDoPresidio.desenhar`, de frente para o norte, a portaria de fora em z = 0): a CERCA DE FORA no contorno do
  lote (o alambrado de 4 nos postes a cada 4, a CONCERTINA por cima, o portão de fora aberto, de 9, na largura do acesso), as TORRES DE LUZ
  nos 4 cantos (o poste de 8 com o holofote apagado; 25% partidas), os RASGOS da cerca (na frente de cada rombo da muralha: a fuga passou
  por ali; sem rombo, um em 25%); a FAIXA DE SEGURANÇA (`FAIXA`, 9 dos lados e do fundo: o chão aberto, nada de pé); a ESPLANADA da frente
  (`ESPLANADA`, 30): a pista de asfalto de 7 do portão até o adro, os postes de luz dos dois lados a cada 10, o ESTACIONAMENTO dos visitantes
  de um lado (6 de fundo, as vagas de 3 pintadas) e a GUARITA DE FORA do outro, junto do portão; e o MIOLO, o presídio murado de antes
  (`PrediosDoPresidio.miolo`, o mesmo desenho do M4A3, sorteado primeiro: bloco a bloco o de antes) em (`FAIXA`, `ESPLANADA`), de 34 a 50 de
  fachada e 38 a 52 de fundo (o lote inteiro de 52 × 77 a 68 × 91). O de fora sai de um sorteio próprio (`SAL_DE_FORA`): o sorteio do prédio
  segue para o estrago como antes.
- **O BLOQUEIO POLICIAL na frente** (`PrediosDoPresidio.bloqueio`; antes, na rua da fachada): na pista da esplanada, 2 VIATURAS atravessadas
  (o arranjo do bloqueio da rua: em V 40%, em linha 35%, uma de lado 25%; a porta do motorista aberta em 55%; a primeira batida em 20%), o
  leque de 4 a 6 CONES do lado de quem chega pelo portão (30% caídos), 2 ou 3 CAVALETES de través (20% caídos) e, em 35%, a BARREIRA de
  concreto atrás das viaturas (a peça que cairia debaixo de uma viatura fica de fora: `MEIA_VIATURA`, 2,6 × 1,6 de meia em volta do meio
  dela); os CARROS LARGADOS no estacionamento (`PrediosDoPresidio.estacionados`: cada vaga em 35%). As viaturas, o
  ônibus e os carros são do mod Carros ([[09-os-carros]], `NoPresidio`).
- **O miolo** (`PrediosDoPresidio.miolo`, de frente para o norte): o adro com o mastro; a muralha de concreto de 6 a 8 com a
  CONCERTINA por cima (no semiaberto, 25%, o alambrado de 4); a portaria no meio da fachada (a eclusa coberta entre dois portões de aço,
  `Estabelecimentos.portaDeAco`); a administração de 2 andares à esquerda (as janelas gradeadas, a faixa azul, a escada) e a sala da
  revista à direita, com as portas para a eclusa; o PÁTIO DOS VEÍCULOS (o asfalto de `PATIO_Z0` a `PATIO_Z1`, livre: o mod Carros o lê
  por `PrediosDoPresidio.patioDosVeiculos`); o muro de dentro com o portão; 1 ou 2 PAVILHÕES (`pavilhao`: 2 ou 3 andares, o corredor de 3
  no meio, as celas de 3 x 3 dos dois lados com a frente de grade, a porta de grade fechada ou ARROMBADA (de 10% a 40%, pelo estado), a
  janelinha gradeada, a escada no fundo do corredor); o pátio do banho de sol (`patioDoSol`: a quadra, o alambrado de 4 e a concertina);
  com dois pavilhões, às vezes o corredor coberto; as GUARITAS (2 a 4, os cantos do fundo primeiro: a torre maciça, a cabine de grade e
  vidro, o HOLOFOTE apagado no teto; uma caída em 30%); o ROMBO da fuga (40%: 1 ou 2 pedaços de 3 a 5 da muralha no chão, com o entulho
  por dentro). Depois, o estrago de todo prédio (`Arquiteto.estragar`), o loot ("presidio" no `lab/gera_loot.py`, provisório: mais pobre
  que a delegacia) e os móveis das celas ([[14-a-decoracao]]).
- **Os blocos novos** (`BlocosDaPolicia`, o `lab/gera_policia.py`: as texturas 16 x 16 por código e os JSON): a CONCERTINA (o painel do
  jogo, como o alambrado), o HOLOFOTE (`PecaVirada`), o CONE e o CAVALETE (`PecaDeRua`: em pé ou caído) e a BARREIRA de concreto. As peças
  do desenho: `Peca.CONCERTINA` e `Peca.HOLOFOTE`. A prévia sem o jogo: `python lab/previa_blocos.py bloqueio`.

### Os bloqueios policiais (Bloqueios; M4A3, 16/10/2026)
- **A conta** (`Bloqueios`, pura, guardada no `Rodovias.bloqueios` por cidade, À PARTE da `Sinalizacao`, que ela só lê): na metrópole,
  1 + raio / 150 bloqueios (60% em avenida, 40% em rua); em `CHANCE_NA_VILA` (25%) das vilas, um. (Até 16/10/2026, mais um na rua da
  fachada do presídio; com o presídio fora da cidade, o da frente dele é o da esplanada: acima.)
  Cada um: 2 ou 3 viaturas atravessadas (o arranjo `V`, `LINHA` ou `DE_LADO`; na avenida, na diagonal, uma atrás da outra, e às vezes a
  terceira parada atrás da barreira), os CONES em leque antes delas (30% caídos), os CAVALETES junto (20% caídos), às vezes a BARREIRA de
  concreto (só na avenida) e a FILA de 1 ou 2 carros parados antes dos cones. Na rua fecha a pista inteira (os cones dos dois lados); na
  avenida, um lado do canteiro (em 25%, os dois). A viatura do primeiro lado sai batida em 20%.
- **Onde não** (as recusas, contadas em `recusas()`): a menos de `LONGE_DA_ESQUINA` (12) de uma ponta do trecho, num ponto de ônibus, numa
  reserva do mobiliário (com o afundamento do metrô), num trecho destruído, na rua que chega na rotatória, a menos de 40 de outro bloqueio, nem na zona da queda na metrópole (o núcleo, os
  montes, o voo baixo, a asa baixa, o fogo: `QuedaNaMetropole.Plano.zona`). O sorteio é próprio (`Bloqueios.SAL`).
- **No mundo:** as peças são `Sinalizacao.Bloco` deitados no chão (y `NO_CHAO`) das coisas novas `Coisa.CONE`, `CAVALETE` e `BARREIRA`; o
  `Mobiliario` as escreve no fim, com as mesmas regras da peça deitada (o chão firme da própria coluna), pelo `Rodovias.bloqueiosPerto`. As
  reservas ({estação de, até, lado de, até}) vão para a Frota (`Rodovias.reservasDosBloqueios`): o carro da rua sorteado ali é descartado.
  As viaturas e a fila são do mod Carros ([[09-os-carros]], `NoBloqueio`). O tipo `MILITAR` fica para os bloqueios militares.

### O comércio: o banco, a oficina e a feira (PrediosDoComercio, ComercioDaCidade; a ressalva 5 do dono, 16/10/2026)
O pedido do dono (16/10/2026, [[../design/01-capitulo-1-ambientacao]], "As ressalvas do dono depois da corrida"): "gostaria de adicionar
bancos e oficinas mecânicas nas cidades, além de adicionar uma estrutura com ocorrência baixa nas cidades menores: as 'feirinhas', onde
geralmente são vendidas frutas, comida, etc.". O desenho, o lugar e **todos os números são proposta do agente**, para o dono ajustar pelas
fotos. Os três tipos novos (`Tipo.BANCO`, `Tipo.OFICINA`, `Tipo.FEIRA`) ficam no fim do enum e contam como estabelecimento; as peças
novas, no fim do `Peca` (o hash do Volume lê o ordinal: as de antes não mudam).

**Onde (`ComercioDaCidade`, conta pura, o sal próprio `SAL`; ⚑ proposta do agente):**

| o quê | onde | quanto |
|---|---|---|
| a feira | a vila (o passo 4b da `PlantaDaVila`, depois dos lotes): um dos três quarteirões que sobraram dos estabelecimentos grandes mais perto do centro (15 por 15 ou mais); os lotes que caíram nele saem, como no presídio | `FEIRA_NA_VILA` 15% das vilas (o dado; sem quarteirão livre, fica sem) |
| o banco na vila | as vilas médias (raio de `RAIO_DO_BANCO`, 115, para cima; a vila vai de 90 a 150): um lote trocado de 10 de frente e 9 de fundo ou mais, até 0,7 do raio, primeiro os da cruz das ruas principais (`naCruz`), pelo menor dado de cada lote | `BANCO_NA_VILA` 75%; a de raio 135 ou mais, o segundo em 30% (a 30 do primeiro) |
| a oficina na vila | um lote trocado de 10 por 9 ou mais, de 0,3 a 0,95 do raio | `OFICINA_NA_VILA` 65%; a de raio 120 ou mais, a segunda em 35% (a 40 da primeira) |
| o banco e a oficina na metrópole | o passo 7 da `PlantaDaMetropole`, DEPOIS da queda de avião (o plano dela não muda): cada lote de casa (nunca a torre nem um quarteirão inteiro: até 24 de lado) vira um deles pelo dado DELE (um lote a mais ou a menos não muda os outros); o lote que a queda toca (`Arquiteto.naQueda`) fica como estava | o banco 3,5% no centro, 2% até 0,55 do raio, 0,7% até 0,8, nada na borda; a oficina 0,6% até 0,55, 1,5% até 0,8, 2,2% na borda (`BANCO_NA_METROPOLE`, `OFICINA_NA_METROPOLE`) |

- **O lote trocado** (`trocado`) guarda o retângulo, a semente, o piso, a frente e o estado; só o tipo, os andares (o banco de 2 andares
  em 60% na metrópole e 25% na vila, só no lote de 11 de fundo ou mais) e o estilo (`Estabelecimentos.estilo`) mudam. Viram banco a casa,
  o sobrado, o esqueleto, o muro, a loja, a farmácia, a conveniência e o edifício; oficina, a casa, o sobrado, o esqueleto, o muro, a
  loja, o edifício de até 7 andares e o galpão de lote (na metrópole; o galpão da vila é sempre um quarteirão inteiro).
- **A chave do mundo** (`Rodovias.semComercio`, como o `semM4A3`): só as provas dos hashes de antes desligam o comércio. Sem ele, as
  plantas são as de antes, bloco a bloco: o `HashDeAntes` (o `mundo()` e o `comOM4A3()`) e o `FrotaSemAQuedaTest` rodam sem ele, com os
  hashes de antes iguais; o limite da mudança é o `ComercioNaCidadeTest` (em "Medido").

**O desenho (`PrediosDoComercio`, de frente para o norte; o `Arquiteto` gira e estraga):**
- **O BANCO** (10 x 9 ou mais; o corpo até 16 de largura e 15 de fundo): a calçada da frente; a fachada sóbria de PEDRA LISA com as
  pilastras de concreto ao lado da porta e a cada 4, a FAIXA colorida na linha do andar, sem letra (o azul 35%, o vermelho 25%, o amarelo
  20%, o verde 15%, o branco 5%: `corDoBanco`); a PORTA DE VIDRO QUEBRADA (duas folhas: uma arrancada, a outra quebrada no lugar ou
  sumida; o vidro quebrado em cima); 2 ou 3 CAIXAS ELETRÔNICOS arrombados embutidos na fachada, do lado da porta (dois blocos de alto, a
  tela para a rua); a MARQUISE de meia laje de concreto sobre a porta e os caixas; as janelas do salão (o vidro fumê em 55%, ou o sujo) e
  as janelas gradeadas dos lados. Dentro: o SALÃO na frente; o BALCÃO DOS CAIXAS atravessado (o concreto com o vidro em cima até o teto:
  inteiro, quebrado ou o vão) com a PORTINHA dos funcionários na ponta; atrás dele, a área dos caixas e o COFRE num canto do fundo (de 2
  a 4 de largura, as paredes e o chão de CONCRETO: nem os móveis nem o loot entram), com as GAVETAS abertas e vazias forrando a parede de
  fora (e a do fundo, no cofre de 3 de fundo ou mais) e a boca de 2 x 2 na parede de dentro; a PORTA REDONDA do cofre (2 x 2 blocos)
  ABERTA a 90 graus, em pé na área dos caixas, com a dobradiça na beira de trás da boca. Com 2 andares, a escada atrás do balcão
  (subindo junto da parede da portinha) e os escritórios em cima, com as janelas em todo o contorno; o ar-condicionado na laje. O loot
  é o do escritório.
- **A OFICINA** (10 x 9 ou mais): o PÁTIO de concreto da frente (de 1 a 6 de fundo: 4 ou mais no lote fundo da metrópole, onde cabe o
  carro); o galpão de rua: a parede baixa e a CHAPA até o alto, o telhado de chapa (sem treliça: a decoração só reconhece o cômodo de
  concreto debaixo da chapa), o concreto liso no chão das vagas (o entulho do estrago só cai no piso dos lados e do fundo, a vaga fica
  livre para o carro) e o piso do estilo no resto (só o concreto e o reboco); de 1 a 3 VAGAS de 4 com os PORTÕES de enrolar (`portao`: ABERTO 45%, só a última lâmina em cima; AMASSADO 35%,
  meio descido, torto e furado, com a beira de baixo irregular; ARRANCADO 20%, um pedaço amassado pendurado), com o pilar entre elas e a
  FAIXA colorida em cima, sem letra; o FOSSO de inspeção numa vaga (na oficina de uma vaga só, em 70%: de 2 a 4 de comprido e o degrau na
  ponta) e o ELEVADOR de duas colunas noutra (a coluna de 3 de alto de cada lado da vaga, os braços apontando um para o outro); o
  ESCRITÓRIO no canto da frente que sobra (4 de largura ou mais: a janela e a porta para a rua, a porta para a oficina, a laje dele); as
  janelas altas; as pilhas de PNEUS e os TAMBORES no fundo e no pátio (nunca na frente dos portões). O loot é o do galpão (e os barris).
- **A FEIRA** (o quarteirão, 15 x 15 ou mais): o largo de calçada (com as manchas de chão); as FILAS DUPLAS ao comprido do lado maior (a
  barraca de 2, o corredor de 3, a barraca de 2 e o beco de 2 até a próxima); as BARRACAS de 3 ou 4, às vezes com 1 de folga: os quatro
  CANOS (o poste) de 2 de alto, as BANCAS na frente viradas para o corredor (6% tombadas) e, atrás, os CAIXOTES (45%) ou outra banca
  (25%); a LONA no alto (uma cor por barraca: o azul, o laranja, o verde, o amarelo, o vermelho, desbotados), em 60% com a beira por cima
  do corredor, com os FUROS (de 6% a 21%, pelo estado); em 30%, a ABA pendurada debaixo da beira; em 20% das que têm a beira, o TOLDO
  rasgado no lugar dela. As BARRACAS CAÍDAS (de 10% a 30%, pelo estado: um ou dois canos, às vezes partidos, a lona no chão, a banca
  tombada, os caixotes) e as VAGAS VAZIAS (de 6% a 12%: os montes de caixotes); os pallets e os caixotes nos becos; as árvores mortas nos
  cantos e dois postes no meio de dois lados. Nada é comida de verdade: as frutas são o desenho da banca. A feira não guarda loot.

**As peças e os blocos (`BlocosDoComercio`; o `lab/gera_comercio.py`: as texturas 16 x 16 por código, os modelos, os blockstates, o loot,
os nomes e as tags; sem palavra, sem logo):**

| peça (`Peca`) | bloco | como a Construcao o escolhe (`ComercioNaConstrucao`) |
|---|---|---|
| `CAIXA_ELETRONICO` | `caixa_eletronico` (FACING, a metade, a FORMA aberto ou arrancado) | a metade de cima é a que tem outro embaixo; a forma pela coluna (arrancado 40%) |
| `PORTA_DO_COFRE` | `porta_do_cofre` (FACING, a PARTE de 0 a 3) | a parte pela vizinhança (a coluna 1 tem outra parte à esquerda; a fileira 1, outra embaixo); o rumo é o norte com o cofre à esquerda e o sul com ele à direita, para a coluna 0 (a da dobradiça do modelo) ficar sempre colada na parede do cofre (⛑ a revisão de 16/10/2026: virada sempre para o norte, a dobradiça do cofre da direita ficava na ponta de fora) |
| `GAVETAS_DO_COFRE` | `gavetas_do_cofre` (`PecaVirada`, o cubo inteiro) | o rumo |
| `ELEVADOR` | `coluna_do_elevador` (FACING, a PARTE baixo, meio ou cima) | a de baixo sem coluna embaixo, a de cima sem coluna em cima |
| `PORTAO_AMASSADO` | `porta_de_aco_amassada` (o painel, como a porta de aço) | corre como o PORTAO |
| `BANCA`, `BANCA_TOMBADA`, `CAIXOTES` | `banca_da_feira` (FACING, a FORMA podre, seca, vazia, balanca, tombada ou chao) | a banca de pé pela posição (as podres 38%, as secas 27%, vazia 20%, a balança 15%) |
| `LONA_AZUL` a `LONA_VERMELHA` | `lona_da_feira` (LonaDaFeira: FACING, a COR, a FORMA inteira, rasgada ou caida; não é a `lona_verde` nem a `lona_areia` das barracas dos soldados, [[16-as-bases-militares]]) | debaixo de outra lona, a aba CAIDA; senão rasgada em 30% |
| `FOSSO`, `FOSSO_DEGRAU` | (o ar) | a Construcao cava o piso e o bloco de baixo, com o fundo de concreto; no degrau, só o piso; a coluna colada no fosso fica com o bloco de baixo de concreto; a célula do fosso com algo em cima vira ENTULHO (`Arquiteto.taparOFosso`) |

- O estrago leva as peças de várias partes inteiras ou nenhuma (`Arquiteto.consertarComercio`, no banco: o caixa sem a outra metade e a
  porta do cofre fora de um 2 x 2 saem). Na oficina, o `Arquiteto.taparOFosso` (⛑ a revisão de 16/10/2026): no desenho o FOSSO é peça
  sólida, e o desabar podia deixar o entulho do telhado em cima dele, que no mundo voaria sobre o buraco; a célula do fosso com algo
  sólido em cima vira o ENTULHO que tapou o buraco ali (não sorteia nada). O cliente põe a lona, a banca, a porta amassada, o caixa, a coluna e a porta do cofre no recorte.
- A prévia sem o jogo: `python lab/previa_blocos.py comercio` (os dois caixas, a porta do cofre com as gavetas, o elevador, as seis formas
  da banca e uma barraca com a aba e a lona no chão); os desenhos inteiros, pelo `PreviaDoComercioTest`.
- **Os de fora das Ruínas:** os móveis (o salão da agência, os caixas, a oficina mecânica, a feira a céu aberto) em [[14-a-decoracao]]; os
  carros desmontados da oficina (em cima do fosso, entre as colunas do elevador, no pátio e no meio-fio) e as peças (as rodas DEITADAS, o
  capô, as pilhas de pneus) em [[09-os-carros]]. No jogo: `/dd comercio ir banco|oficina|feira`, `/dd feira ir`, `/dd comercio contar` e
  o `/dd ir_predio banco|oficina` ([[05-ferramentas-de-teste]]); o roteiro é o `mods/dev/roteiros/cidades-bancos-feiras.txt` (mundo NOVO).

## Medido

### Na conta (PovoadosTest e GreideTest, 04/10/2026, sal de teste)
| o quê | medida |
|---|---|
| povoados em 64×64 km | 665 vilas e 58 metrópoles |
| a vila mais perto de cada vila | 1.660 blocos em média; a mais perto de todas, 635 |
| povoados com estrada | 723 de 723 |
| ruínas em 40×40 quadrados de 640 blocos | 723 (45%) |
| distância de qualquer ponto até a borda do povoado mais perto | 364 blocos em média; o maior vazio, 1.385 |
| greide num vale de 16 blocos de largura e 20 de fundura | a estrada não desce (fica acima de 68,5 num chão de 70) |
| greide num penhasco de 40 blocos | sobe no máximo 1/3 de bloco por bloco, e chega nos povoados na altura deles |
| a cota de uma passagem de nível numa encosta (o `aCotaDaPassagemDeNivel`, 07/10/2026) | plana na cota, no cone de 1 em 4 e de volta ao greide base a 15 blocos dela; a maior subida 0,25 por bloco; a segunda cota que não cabe no cone fica de fora |
| o trecho fixo perto da cota (o `oFixoSeguraARodovia`, 08/10/2026) | o fixo de antes recusa a cota cuja rampa encosta nele (a rodovia fica no base); o fixo de depois e o fixo longe não mudam a cota |

### No jogo (rodada m3a-estradas, mundo teste_m3c, semente 20261003, 04/10/2026)
| o quê | medida |
|---|---|
| mapa de 32×32 km (`/dd povoados 16000 32`) | 12 metrópoles, 164 vilas, 1.002 ruínas e 381,7 km de rodovia |
| por 100 km² | 1,2 metrópole, 16 vilas e 98 ruínas |
| de qualquer ponto até a estrada ou o povoado mais perto | 382 blocos em média; 833 em 95% dos pontos; o maior vazio, 1.466 |
| o custo de uma medida do chão cru (getBaseHeight) | ~2,1 ms; uma rodovia de 2 km pede ~145 medidas (0,3 s de geração, uma vez só) |
| blocos da estrada num quadrado de 256 blocos em volta dela, no deserto | 715 de asfalto rachado, 555 de arenoso, 239 de empoeirado, 220 de comum, 687 lajes, 235 de concreto, 59 com faixa, 35 de poste e 3 luminárias |

As fotos estão em `docs/design/fotos/m3a/` (a prancha: `prancha-m3a.png`; o mapa:
`mapa-povoados.png`).

### As vilas e as ruínas (M3b, 04/10/2026)
| o quê | medida |
|---|---|
| uma vila de raio 130 (PlantaDaVilaTest, conta pura) | 84 trechos de rua, 50 casas, 22 sobrados, 14 esqueletos, 16 muros e a praça |
| 200 ruínas (PlantaDaRuinaTest) | 372 prédios, 1,9 por ruína |
| a vila em (-615, -887), raio 106, no Leito Seco (rodada m3b-vilas, mundo teste_m3e) | 55 trechos de rua; 33 casas, 4 sobrados, 7 esqueletos, 6 muros e a praça; 18 de tijolo, 15 de reboco, 10 de concreto e 7 de madeira; 4 explosões |
| blocos num quadrado de 320 blocos em volta dela | 5.942 de calçada e 2.169 lajes de calçada; 984 de tijolo queimado; 859 de reboco (357 rachado); 819 de entulho e 361 lajes; 185 vidros quebrados; 91 de poste e 9 luminárias |

As fotos estão em `docs/design/fotos/m3b/` (a prancha: `prancha-m3b.png`; a planta da vila:
`planta-da-vila.png`). Na 1ª rodada, quase nenhum prédio tinha telhado; na 2ª, 12% sobram quase
inteiros.

### A ruína no morro (a B2 dos ajustes da Alpha, 22/11/2026)
Na conta (o `PlantaDaRuinaTest`, com os cantos da revisão da junção 30; as 1.593 ruínas de verdade do `Povoados.ruinaDaCelula` num
quadrado de 38 × 38 km, cada relevo nas células do gerador; "acima de 4" é o pior corte ou aterro das colunas do lote; o estabelecimento
solto fica fora da conta; com a B2, o pior canto que limita uma coluna do lote ou da folga, contado coluna a coluna, e a pior coluna do
lote e da folga):

| o relevo | a regra de antes: os prédios, acima de 4 / 8 / 15 (a pior coluna do lote) | com a B2: os prédios (dos de antes), as ruínas sem prédio | o pior canto e a pior coluna | as medidas do chão cru por ruína |
|---|---|---|---|---|
| o chão plano (as 200 do teste de sempre) | 337 (1,7 por ruína; 34 soltos) | as mesmas 200 plantas, bit a bit | 0 | ~3 |
| o relevo (RelevoDeMentira) | 2.443; 2,8% / 0,0% / 0 (9) | 2.412 (98,7%); 12 (0,9%) | 4 e 4 | 32,2 (eram 3,2) |
| o serrilhado | 2.530; 13,9% / 1,2% / 0 (14) | 2.366 (93,5%); 40 (2,9%) | 4 e 4 | 37,5 |
| o morro (o serrilhado de dentes 42) | 2.575; 26,8% / 19,1% / 8,0% (37) | 1.958 (76,0%); 292 (20,8%) | 4 e 4 | 43,3 |

No relevo do save do dono (o `simula_b2.py` da frente sobre o heightmap OCEAN_FLOOR de 37.212 chunks que o escopo leu, com o sorteio
de 6.000 ruínas dele): a regra de antes, 1,86 prédios por ruína, 30,7% acima de 4, 13,7% acima de 8, 7,0% acima de 15 e 4,8% acima de
20; com a B2, 94,4% dos prédios, 2,2% das ruínas sem prédio e ~45 cantos medidos por ruína (~0,1 s no jogo, uma vez por ruína; com
a fileira a mais de cantos, antes da revisão da junção 30, eram 93,5%, 2,8% e ~51). A variante do escopo (16 tentativas para todo
prédio) guarda 96,4%. No heightmap do save, que é o mundo e não o chão cru, 9,4% dos prédios da B2 ainda têm uma coluna a mais de 4 do
piso (1,5% a mais de 8, eram 13,7%): o que vem depois do chão cru (as crateras,
as ravinas, os arcos e os pináculos) não está nos cantos. O morro do teste tem o mesmo tanto de prédios acima de 4 que o mundo do dono,
mas na contagem é mais duro (a serra de dentes altos não tem chão plano no disco); a contagem calibrada é a do serrilhado.

No jogo, **SÓ A B2, NO RELEVO DO MAIN** (sem a B1; o roteiro `ajuste-b2-ruina`, a 1ª rodada, 22/11/2026 das ~19:40 às ~20:17, num
mundo NOVO com a semente do dono, -977011983113982915; o assento ainda com a fileira a mais de cantos, de antes da revisão da junção
30; o lote e o piso pelo `/dd ir_predio`, o chão em volta lido do save, no anel de 1 bloco fora do lote):
- **com o main** (9307c7ee), o espigão do print: a casa de reboco no lote (-3048, 902) a (-3038, 910), o piso 78, o chão em volta de 70
  a 103 (o entalhe de 25 e o pedestal de 8); a de tijolo no lote (-3038, 889) a (-3029, 895), o piso 118, o chão de 94 a 133 (o paredão
  de 15 e a fundação pendurada de 24);
- **com a B2**, nenhuma casa no espigão (a mais perto ficou a 400 blocos): a ruína guardou um muro de reboco no ombro a sudeste do topo,
  o lote (-3024, 907) a (-3017, 913), o piso 103, o chão em volta de 99 a 107 (o corte e o aterro até 4), e o entulho das explosões; no
  quadrado de 90 × 90 em volta do espigão, 138 blocos das Ruínas (eram 628);
- a prancha: `docs/design/estudos/alpha-jogavel/ajustes-22-11/b2-ruina-antes-depois.jpg`.

⚑ **Na junção com a B1, este lugar muda** (a revisão da junção 30, 22/11/2026): o piso do factor da B1 faz do espigão um morro (o topo
das colunas em volta cai de Y 100–133 para Y 62–83: [[06-o-chao-do-mundo]], "O relevo"); o assento lê ali outro chão cru, e o muro do
piso 103 não sai. Pela leitura do save da B1 (o verificador da junção 30; uma estimativa, não medida no jogo), os cantos em volta dos
dois lotes do print variam de 69 a 76 e de 71 a 74: as duas casas devem voltar ao lugar do print, num morro baixo, com o corte e o aterro
até 4. A prova da B1 + B2 é a rodada do integrador no HEAD da junção, com o mesmo roteiro (os alvos refeitos para o morro novo).

**A prova B1 + B2, feita** (o integrador, 23/11/2026 01:05 a 01:13; o roteiro `ajuste-b2-ruina` no worktree da junção 31, `af0ea93b`,
o mesmo código do main `e5262ca5`; um mundo novo com a semente do dono; a pasta `wt-alpha-int-build`): o espigão virou um morro baixo, e
as duas casas do print voltaram ao lugar dele, assentadas no ombro do morro, sem o entalhe nem a fundação pendurada; o entulho em volta. A
previsão do verificador se confirmou no jogo. A prancha: `docs/design/estudos/alpha-jogavel/ajustes-22-11/b2-juncao-b1-b2.jpg`.

### Os prédios completos (M3c1, 06/10/2026)
| o quê | medida |
|---|---|
| 400 prédios sorteados, de todos os tipos, com e sem explosão (ArquitetoTest) | nenhuma peça solta |
| 200 casas do mesmo tamanho | 200 desenhos diferentes; 125 com telhado de duas águas |
| 100 casas inteiras (estado 0,97) | todas com vidro nas janelas e telhado |
| 50 sobrados destruídos (estado 0,2) | todos com vigas de aço à mostra |
| sobrados e casas de 2 andares | a escada chega em todos os andares (e na laje do sobrado) |

Fotos da mesma vila do M3b, com o gerador novo: `docs/design/fotos/m3c1/prancha-m3c1.png` (rodada
m3c1-predios, mundo teste_m3g). Na 1ª rodada, um esqueleto saiu de madeira (o estilo da vila); agora
a estrutura é sempre de concreto.

### Os estabelecimentos (M3c2, 06/10/2026)
| o quê | medida |
|---|---|
| 600 estabelecimentos sorteados, de todos os tipos e tamanhos, com e sem explosão (ArquitetoTest) | nenhuma peça solta |
| 180 de vários andares (hospital, escola, shopping, bombeiros, delegacia, loja) | a escada chega em todos os andares |
| 240 quase inteiros (estado 0,97) | cada um com a sua cara: o letreiro e a faixa, as bombas do posto, a cruz do hospital, a grade da delegacia, a quadra da escola de 22 de fundo, a cruz e o sino da igreja, a chapa e as treliças do galpão |
| 300 postos sorteados, com e sem explosão | 1.090 bombas inteiras, nenhuma pela metade |
| 100 postos, 100 mercados e 100 lojas do mesmo tamanho | 100 desenhos diferentes de cada |
| 12 vilas de raio 100 a 144 (PlantaDaVilaTest) | 38 estabelecimentos grandes (3,2 por vila) e 98 lojas de rua (8,2 por vila) |
| 129 km de rodovia no plano (PlantaDaRodoviaTest) | 77 postos (1 a cada 1,7 km), todos fora da pista, de frente para ela e na altura do asfalto |
| 200 lugares de ruína (PlantaDaRuinaTest) | 34 com um estabelecimento solto (17%) |
| a até 4 km da vila em (-615, -887), no jogo (rodada 3, mundo teste_m3j) | 46 estabelecimentos: 38 nas vilas (12 grandes: 3 escolas, 3 igrejas, 3 mercados, 2 delegacias e 1 hospital; e 26 lojas de rua, farmácias e conveniências), 6 soltos no ermo e 2 postos |
| os candidatos a posto ali (o terreno do Leito Seco) | 22 candidatos, 9 postos; ficaram fora 7 pelo chão longe do asfalto, 3 pela pista inclinada e 3 pela estrada destruída |

Fotos: `docs/design/fotos/m3c2/prancha-m3c2.png` (rodadas m3c2-estabelecimentos e m3c2-retoques).
Foram três rodadas e uma de retoques (mundos teste_m3h, teste_m3i, teste_m3j e teste_m3k):
- **a 1ª** achou um monte de terra na frente da delegacia: a faixa de chão que sobra entre a rua e o
  quarteirão da praça ([[../aprendizados/a-faixa-que-sobra-mostra-o-morro]]). E a busca do
  `/dd ir_predio`, de 1.500 blocos, não achou o shopping, o galpão nem a conveniência;
- **a 2ª**: a escola sem lugar para a quadra no quarteirão de 21 de fundo (as salas ficaram mais
  rasas no lote raso); o entulho espalhado por igual no salão do shopping (agora junta em montes); e
  poucos postos (de 6 em 18 candidatos: as chances subiram e o terreno ficou mais tolerante);
- **a 3ª** tirou as fotos finais e mostrou que o entulho, com o ruído suave, ainda saía espalhado:
  agora ele junta em montes;
- **os retoques** refizeram quatro fotos (a quadra coberta na altura dos olhos, uma conveniência sem
  prédio na frente, o galpão de frente e o shopping por dentro, com os montes).
Antes do jogo, a prévia das texturas trocou dois desenhos ([[../aprendizados/o-icone-pequeno-engana]]).

### As metrópoles (M3c3, 06/10/2026)
| o quê | medida |
|---|---|
| metrópole de raio 460 no relevo de teste (PlantaDaMetropoleTest) | 538 trechos de rua (176 de avenida), 26 explosões, a torre mais alta com 26 andares, 17 torres de 10 andares ou mais no centro; 202 edifícios, 57 torres, 221 casas, 167 sobrados, 63 esqueletos, 60 muros, 63 lojas, 21 farmácias, 9 conveniências, 6 galpões, 2 parques, 2 escolas, 1 mercado, 1 hospital, 1 delegacia, 1 shopping e 1 igreja |
| a rodovia de teste, de 4.303 blocos | termina numa avenida a 412 blocos do centro (raio 460), na altura dela |
| o chão aplainado no relevo de teste | 6.270 pontos em cima das ruas, todos a 1 bloco do asfalto; o maior degrau entre dois vizinhos, 1 bloco (dentro, na borda e fora do círculo) |
| 60 torres do mesmo tamanho (ArquitetoTest) | 60 desenhos diferentes |
| 40 torres de 18 andares (72 blocos) destruídas, estado 0,25 | todas com o aço à mostra no alto; 59 blocos de altura em média |
| a metrópole do mundo de teste, em (-2720, -4573), raio 485 (rodada 2, mundo teste_m3m) | 588 trechos de rua; 238 edifícios, 64 torres, 231 casas, 181 sobrados, 68 esqueletos, 74 muros, 74 lojas, 20 farmácias, 11 conveniências, 7 galpões, 2 mercados, 2 parques, 1 escola, 1 hospital, 1 delegacia, 1 shopping, 1 igreja, 1 bombeiros e 1 estacionamento |
| o chão ali (`/dd perfil`, 4 linhas em volta de uma avenida, 563 pontos) | fora dos lotes e das ruas, nenhum ponto diferente do chão aplainado; a avenida sobe 11 blocos em 144 (1 a cada 13) |
| a primeira vez que a câmera chega perto da metrópole | o servidor para 5,4 s (a planta e o terreno em volta; 7,3 s na rodada 1, que media o chão cru em cada canto de quarteirão) |
| 120 torres de 18 andares, estado 0,2 a 0,8, com o estrago do ajuste (ArquitetoTest) | 76 com o aço no terço de cima, 81 com o aço nos dois terços de baixo, 13 sem aço à mostra; o aço mais baixo de cada uma, no terço de baixo em 51, no do meio em 42 e no de cima em 25 |
| 500 prédios de andares, estado 0,15 a 0,85 | 33 desabados de um lado (6,6%), nenhum com peça solta; acima da quebra, o lado que caiu ficou sem nada do concreto |
| a metrópole do mundo de teste, com o estrago do ajuste (mundo teste_m3n) | 25 prédios desabados de um lado (torres, edifícios e esqueletos) |

Fotos: `docs/design/fotos/m3c3/prancha-m3c3.png`, com a planta (`planta-da-metropole.png`) e a lista
dos estabelecimentos. Foram duas rodadas e uma de retoques (mundos teste_m3l e teste_m3m):
- **a 1ª** achou as rodovias indo até a praça na diagonal, com uma faixa de quarteirões vazios no
  centro ([[../aprendizados/a-ligacao-termina-na-primeira-rua]]), e a cidade sobre o morro natural:
  montes de terra entre a calçada e os prédios, o parque num caixote acima da rua, ruas de subida 1
  em 3 ([[../aprendizados/a-faixa-que-sobra-mostra-o-morro]]). Na câmera, a foto de longe saiu acima das nuvens
  do jogo (Y 192), a torre por dentro caiu na parede do núcleo e "torre 0" e "torre 2" deram o mesmo
  prédio (o índice conta de onde a câmera está);
- **a 2ª**, com a rodovia terminando na primeira rua, o chão aplainado e a subida de 1 em 12, saiu
  com o chão plano entre os prédios. Os degraus de terra ao lado de uma avenida eram a subida do
  morro (o `/dd perfil` mediu);
- **os retoques** refizeram a torre por dentro (num andar de cima, com a visão noturna: o saguão sem
  luz saía preto) e o segundo edifício (a câmera da quina caiu dentro do vizinho).

**O ajuste do dono** (06/10/2026, mundo teste_m3n, roteiro m3c3-ajustes, fotos em
`docs/design/fotos/m3c3/prancha-m3c3-ajuste.png`): o aço deixou de aparecer em todas as torres e só
no alto ([[../aprendizados/o-detalhe-de-todos-vira-padrao]]). A torre de 28 andares da rodada 2
ganhou uma ferida no meio da fachada; os desabados mostram o lado caído, a quebra inclinada com o aço
para fora e o monte no meio da rua. A câmera da quina e a da rua caíram dentro de prédios vizinhos
duas vezes: na metrópole, os prédios de perto escondem a vista (as fotos boas são as de cima e da
quina a 14 blocos).

### O loot (M3d, 06/10/2026)
| o quê | medida |
|---|---|
| 720 prédios quase inteiros, de 18 tipos (LootTest) | todo guardado em cima do piso, com o vão livre, nenhum colado em outro, de costas para a parede; por prédio, em média: casa 0,5 (de 0 a 2), sobrado 1,5, edifício 2,5, torre 3,1, mercado 3,5, hospital 4,0, shopping 6,4, muro 0,3 |
| 80 edifícios de 10 andares | 232 guardados quase inteiros (estado 0,95), 124 destruídos (estado 0,15) |
| as 13 tabelas, sorteadas 2.000 vezes cada no jogo (`/dd loot`) | de 1,7 (o entulho) a 4,8 (o mercado) pilhas por guardado; o item mais comum de cada uma: o pão na casa (33%), o papel na escola e no escritório (51% e 55%), a flecha na delegacia (54%), o carvão vegetal no posto (49%), a pepita de ferro no galpão (61%), a garrafa na farmácia (56%) |
| a metrópole do mundo de teste (`/dd baus 700`, mundo teste_m3o) | 979 prédios, 604 com guardado, 967 guardados (30 barris), 158 saqueados (16%) |
| em volta da vila de teste (`/dd baus 1500`) | 55 prédios, 22 com guardado, 32 guardados, 5 saqueados |

Fotos: `docs/design/fotos/m3d/prancha-m3d.png`, com o sorteio das tabelas (`loot-sorteado.json`) e a
contagem da metrópole (`baus-da-metropole.json`). Foram uma rodada e uma de retoques (mundo teste_m3o):
a 1ª achou o muro sem nenhum baú (no lote aberto, o vão em cima do piso é NADA, e não AR) e, no jogo,
a delegacia mais perto saqueada e nenhum galpão com guardado a 4 km (a busca do ir_bau passou a ir a
8 km); os retoques fotografaram outra delegacia, o galpão e a conveniência da metrópole.

### O mobiliário das ruas (o ajuste do M4a, 06/10/2026, na conta)
| o quê | medida |
|---|---|
| a metrópole de raio 460 do PlantaDaMetropoleTest (SinalizacaoTest) | 251 cruzamentos, 51 com semáforo (20%): de avenida com avenida, 15 de 28 (54%); de avenida com rua, 29 de 107 (27%); de rua com rua, 7 de 116 (6%); 155 postes. Planejada em 120 a 135 ms |
| a mesma metrópole | 151 faixas de pedestre em 1.000 ruas que chegam num cruzamento (15%), 2.616 colunas pintadas; 58 placas de PARE nos cruzamentos (e 1 no fim da rodovia que chega), 19 de pedestres e 2 de atenção; 86 abrigos de ônibus (64 nas avenidas); 662 reservas para os carros; 2.888 blocos conferidos, todos na calçada, na pista ou no alto, nenhum num lote |
| as 13 vilas do PlantaDaVilaTest | 370 cruzamentos, 12 com semáforo; 57 faixas em 1.454 ruas que chegam (4%); 28 placas de ônibus (10 com a faixa amarela) e nenhum abrigo |
| os estados, em 4 metrópoles e 13 vilas | postes: apagado 145, caído 125, estrutura 127, torto 113, sumido 65, amassado 51 (o caído e o sumido acima do sorteio: as explosões e os cruzamentos arrasados); placas: inteira 195, torta 87, caída 85, toco 38, sumida 20; abrigos: inteiro 74, sem vidro 75, sem teto 52, destruído 45, estrutura 40, sumido 36 |
| 40 rodovias de 3,2 km no plano | 68 placas de atenção em 129 km (1 a cada 1,9 km): 51 antes de um trecho destruído, 17 na entrada das vilas. ⛑ Com 12% antes do trecho destruído (a proposta do desenho), saíram 102 (1 a cada 1,3 km); ficou 6% |
| a ferrugem das placas, em 4 metrópoles e 13 vilas (PlacasTest, 07/10/2026) | 698 placas, nenhuma sem ferrugem: pouca 249 (36%), média 293 (42%), muita 156 (22%); o toco e a caída com a da placa; os 353 blocos de PARE são a placa_pare_escrita (STOP) |
| os bicicletários (BicicletarioTest, 07/10/2026) | nas 13 vilas, 17 (por vila: 0 0 1 2 0 1 1 2 0 1 2 4 3; 9 vilas com algum): 6 no mercado, 5 na escola, 4 nas lojas, 1 na igreja, 1 na praça; 10 de 2 arcos e 7 de 3; dos 41 arcos, 34 inteiros, 3 tortos, 4 caídos. Na metrópole, nenhum. Em 53 vilas, 78, com a ferrugem pouca/média/muita 28/38/12. Em 163 vilas, 254 bicicletários (626 arcos), nenhum arco em cima de um poste caído nem a 1 bloco dele; 40 a menos de 8 blocos de um |

Ainda sem rodada no jogo: o roteiro é o m4a-ruas e, para a PARE com STOP e a ferrugem das placas (07/10/2026), o m4a-placas ([[05-ferramentas-de-teste]]).

### Os postes de luz (07/10/2026, na conta: PostesDeLuzTest)
| o quê | medida |
|---|---|
| 40 rodovias, 40 ruas e avenidas retas e a metrópole de raio 460 | 5.198 postes, a mesma estação, lado, coluna e sorteio da regra antiga da Estrada (e a mesma resposta da cópia antiga da Sinalizacao): inteiro 1.628, batido 180, toco 1.246, caído 1.080, sumido 1.064; batidos na rodovia, 0,86 por km |
| a metrópole de raio 460 do SinalizacaoTest | 1.066 postes desenhados nas ruas e avenidas, 1.064 na calçada da própria rua; a coluna é firme em 596 (56%); dos que não sumiram, nascem 490 de 829 (59%: os firmes e os batidos); 43 batidos, 24 em chão firme e 19 na laje (a sapata; o teste confere que o batido sem chão firme está sempre na laje) |
| as 13 vilas do SinalizacaoTest | 1.152 desenhados, 1.121 na calçada da própria rua; firmes 674 (60%); dos que não sumiram, nascem 566 de 905 (63%); 43 batidos, 24 em chão firme e 19 na laje |

⛑ **Os postes das ruas (07/10/2026):** em cerca de 4 de cada 10 colunas de poste das ruas e das avenidas,
o poste não nascia. A Estrada só põe o poste em chão firme, e a laje da calçada (o meio bloco de cima, onde
o greide não está no meio bloco) não é firme por cima (conferido no código do 1.20.1: SupportType.FULL). O
dono mandou consertar ("Pode consertar os postes"): a Estrada troca a laje pela sapata de concreto em todo
poste que não sumiu, como no semáforo. A leitura do código de 07/10/2026 de manhã, sem medida, estimava
80%; medido na conta, eram ~40% (o meio bloco, cerca de metade das colunas, também é firme).

### As juntas do poste (07/10/2026, na conta: JuntasDoPosteTest; sem rodada no jogo)
| o quê | medida |
|---|---|
| os modelos lidos dos JSON (com o giro do blockstate) | o cotovelo (os 3 desenhos, nos 4 rumos): 0 px de vão até o braço e no máximo 0,5 px acima dele (a luva); antes, o poste reto: 6 px de vão e 6 px acima. 17 ganchos e pescoços (as cabeças inteiras e as carcaças nos 4 rumos e a luminária) encostam (0 px) e cabem na abraçadeira da ponta e do meio; o pé do caído encosta no toco (0 px); a luminária da praça senta na seção do poste |
| os semáforos e os abrigos de 4 metrópoles e 13 vilas | 702 blocos de braço, todos chegando num cotovelo virado para eles; 209 cotovelos de semáforo e 80 de abrigo (só a estrutura), todos com o cano logo abaixo (desde a revisão; antes, 25 cotovelos de semáforo tinham uma cabeça sentada ali, pela sonda da revisão de 07/10/2026); 202 cabeças penduradas, todas com a ponta ou a abraçadeira em cima; 197 pontas e 12 partidas, nenhuma no meio do braço; 41 abraçadeiras no meio; 142 tocos; 75 caídos partidos (56 na calçada, no toco; 19 na pista, abaixo dele), todos com as lascas do toco para o lado da queda, e 46 arrancados |
| os postes de luz de 40 rodovias e 40 ruas e avenidas | inteiro 1.300 (o cotovelo virado para a pista, o braço, a ponta e a luminária pendurada debaixo dela), toco 960, caído 873 (o toco e o pé encostado nele, no chão), sumido 861, batido 138 |
| 360 lotes (estacionamento, praça, igreja, mercado, escola, parque, estação, plataforma, pátio de carga) | cotovelos: 106 no estacionamento, 66 no parque, 49 na plataforma, 31 na estação, 31 no mercado, 23 no pátio de carga; 160 cruzes nas igrejas; 301 luminárias no braço (todas com a ponta ou a abraçadeira) e 76 no alto do poste; nenhuma solta. Desde a revisão: 169 postes partidos com as lascas (50 na praça, 43 no estacionamento, 38 no parque, 25 no mercado, 13 na plataforma), todos em cima do cano e com nada em cima; nenhum poste solto de 2 ou 3 blocos cortado reto (antes, 158, fora 2 postes de cerca que perderam a tela dos dois lados) |

O teste falha de verdade (provado em 07/10/2026): sem a regra na Sinalizacao, "braço solto, sem o cotovelo do poste";
com o toco do cotovelo 1 px antes da face, o vão do cotovelo. As regras da revisão também: antes do conserto, "as lascas do
toco não olham para o lado da queda", "cabeça (ou outra coisa) sentada logo abaixo do cotovelo" e "poste partido de lote
sem a quebra"; o NomesDosBlocosTest, sem a linha do peca_do_poste.

### As juntas em toda parte (07/10/2026, na conta; sem rodada no jogo)
| o quê | medida |
|---|---|
| os postes de 60 rotatórias (RotatoriaTest) | os mesmos estados de antes (os dados não mudaram): inteiro 254, toco 187, caído 80, torto 65, sumido 63 (a calçada de fora e os cantos); as peças: 254 cotovelos, cada um com o braço reto e a ponta (254) e a luminária pendurada nela (254, nenhuma no teto); 267 tocos com as lascas (os partidos e os pés dos caídos); 80 pés partidos encostados no toco, com as lascas para a queda, e 129 canos caídos no chão; 65 postes tortos em cima do cano; nenhum defeito na conferência |
| os postes de 14 aeroportos (PlantaDoAeroportoTest) | ver [[12-os-aeroportos]], "Medido": 36 coroas (13 de uma barra, 23 de duas), 85 luminárias no braço e 33 abraçadeiras vazias; 97 tocos; 33 caídos (23 com a luminária caída na ponta); 659 postes partidos da cerca com as lascas; nenhum defeito |
| os totens do metrô de 12 metrópoles (PlanoDoMetroTest) | 123 de pé (o cano com o painel em cima) e 32 caídos, todos no patamar com o pé arrancado e o cano no chão (1 deles com o chão do lote 1 bloco fora do patamar: antes, o caído partia ali); nenhum defeito |
| os mastros de 3.000 passagens de nível (SinalizacaoDaPassagemTest) | 4.652 inteiros (o cano até o sinal); 725 sem o topo, todos acabando no toco: 503 com o topo deitado (as lascas para ele) e 222 com o topo sumido (para longe do trilho); nenhum cano cortado reto |
| os postes da rua (ConferenciaDasJuntasTest) | os 5 estados nos rumos (40 postes) aprovados; os postes de antes reprovados: o inteiro com 6 defeitos (o cano cortado reto, o braço solto e cortado reto nos 2 blocos, a luminária no teto), o toco cortado reto, o caído na meia altura, o mastro com 3 luminárias soltas e o mastro caído; a luminária caída encosta no chão nos 8 giros |

Os testes falham de verdade (provado em 07/10/2026): com a regra das juntas desligada na rotatória (as peças retas), o
RotatoriaTest reprova ("o braço solto, sem o cotovelo do poste nem a cruz", "o braço acaba cortado reto", "a luminária
solta"); com a luminária do mastro no teto, o PlantaDoAeroportoTest reprova ("a luminária solta"); antes do conserto do
totem (o pé no chão do lote), o PlanoDoMetroTest reprovava ("o cano caído solto, longe do pé do caído", num totem com o chão
do lote 1 bloco fora do patamar). O controle fica no ConferenciaDasJuntasTest (os postes de antes).

### A rotatória do centro (07/10/2026, na conta: RotatoriaTest, SinalizacaoTest, PlacasTest)
Sem rodada no jogo ainda: as fotos saem do `/dd metropole ir` num mundo novo (só nasce no chunk gerado depois do mod).

| o quê | medida |
|---|---|
| 60 metrópoles de raio 380 a 520 (uma em quatro no relevo acidentado) | todas com a rotatória e o centro (nenhuma praça de calçada); os centros FONTE 15, COLUNA 15, EQUESTRE 11, OBELISCO 7, ESCULTURA 7, RELOGIO 5; o estrago inteiro 14, danificado 30, arruinado 16; a ilha de raio 10, 11 e 12 em 18, 24 e 18; de 43 a 47 blocos de uma calçada à outra |
| as bocas e a altura | as 240 bocas chegam no anel (a faixa da avenida atravessa a calçada até o asfalto do anel) e o asfalto da boca fica no máximo meio bloco do da avenida logo fora do círculo; nos 94.800 pares de colunas vizinhas do anel e das bocas, o maior degrau é meio bloco |
| o canto e as vizinhas (desde a revisão de 07/10/2026) | de cada coluna do canto para as quatro vizinhas, o topo da calçada sem o estrago: 6.720 pares com a calçada de fora, 2.400 com a calçada da avenida e 208.992 de canto para canto, o maior degrau meio bloco; 9.120 com o chão aplainado de fora do quadrado, o maior 1 bloco (262 pares: os degraus do próprio chão aplainado). Antes (o canto no chão aplainado), a revisão mediu degraus de 1,5 a 2 blocos em 178 pares de 17 cidades; com o canto no chão aplainado, o teste novo reprova (conferido) |
| os objetos | 1.599 conferidos: as árvores da ilha (de pé 270, toco 58, caídas 47), os postes da calçada de fora (inteiro 185, toco 142, caído 55, torto 47, sumido 49), os dos cantos (inteiro 69, toco 45, caído 25, torto 18, sumido 14), os bancos (inteiros 154, quebrados 72), os canteiros (com a árvore 83, secos 51) e as árvores das covas dos cantos (de pé 166, toco 49); nenhum objeto do canto a menos de 1 bloco da escada do metrô |
| os centros desenhados | 360 (os seis tipos, os três estragos, os três tamanhos), todos diferentes, nenhum com peça solta (antes do desabar do Arquiteto); a altura máxima: obelisco e coluna 17, torre do relógio 16, equestre e escultura 12, fonte 9 |
| a ordem das colunas | 11.236 colunas de 4 rotatórias iguais em qualquer ordem, numa planta refeita |
| os blocos de 10 rotatórias (com o canto na altura dele) | calçada 19.477 (e 5.906 lajes), asfalto 7.416 (e 3.360 lajes), aterro 3.338, chão do bioma 2.417, concreto 1.067 (e 1.184 rachado), coberto 547, entulho 447, tronco 330, buraco 273, tracejado amarelo 144, tinta de dê a preferência 74, banco 34; os postes (desde as juntas em toda parte): o cano 334, as peças do poste 158, o cano caído 18, o torto 6, a luminária 47 (antes, 510 de POSTE) |
| o mobiliário das bocas (a metrópole de teste do SinalizacaoTest e do PlacasTest) | 21 blocos de placa de dê a preferência nas 4 metrópoles do PlacasTest; as placas delas na calçada de fora ou na ilha divisora; a ferrugem de todas as placas: 715 (pouca 36%, média 42%, muita 23%) |

As prévias (PreviaDaRotatoriaTest, os PNG na pasta da variável DEVILSDEN_PREVIAS): a planta de três rotatórias vista de cima
(cada coluna pela cor do topo do plano) e as fachadas dos seis centros nos três estragos. Conferidas pelo agente em
07/10/2026; duas mudanças saíram delas: o calçamento da ilha cobria quase toda ela (agora só em volta do centro, e o chão
seco com as árvores no resto) e a estátua equestre era pequena perto das torres (o pedestal e o cavalo cresceram: 12 de altura).
Cada material do plano tem a sua cor (`cadaMaterialDoPlanoTemCor`, desde 07/10/2026): na revisão das juntas em toda parte, o
PECA_DO_POSTE e o POSTE_CAIDO estavam sem cor e todos os postes saíam no magenta de "material desconhecido"; o material novo
sem cor agora reprova o build.

### A queda de avião dentro da metrópole (M4A2h-a, 10/10/2026, na conta: QuedaNaMetropoleTest; sem rodada no jogo)
Nos 5 mundos do FerroviasTest (os sais 11 a 55, 98 × 98 km cada, o relevo de mentira dos testes, com os vulcões e o Rodovias de verdade:
as rodovias da cidade com o acesso do aeroporto, o sítio dele), 609 metrópoles, todas com a chave "todas" (~98 s); as sorteadas pelo dado,
à parte. Cada linha com "a prova" é um teste que falha com a regra quebrada de propósito (no código de produção: a regra desligada).
Os números são os da segunda revisão da parte a (10/10/2026, no mesmo dia: o motor que sai no prédio, o E sem armação como o arrasado da
asa, a silhueta recalibrada, os postes pela pegada inteira, o plano sem lugar fora do `queda()`, a ligação pura da chave), depois da
primeira (o chão cru pelo teto das células, o lote aberto arrasado, a chave lida no LOAD); o que cada uma mudou está dito em cada linha.
⛑ As linhas que a integração (10/10/2026) mudou (onde parou, o motor, o arrasado da asa, os postes, a variedade, a silhueta e os
prédios) estão atualizadas no lugar desde a revisão dela (11/10/2026), com o número de antes ao lado; o resumo do estado juntado fica
em "A queda juntada", abaixo.

| o quê | medida |
|---|---|
| uma em vinte (o dado, sem a chave) | **31 de 609 (5,09%), 6,2 por mundo**: 4 de 115, 11 de 132, 4 de 104, 5 de 136 e 7 de 122 (a faixa do teste: 5% a 3 desvios, de 2,4 a 7,6%). A prova: a chance em 10% reprova |
| as outras 19 de cada 20 ficam iguais | o hash de antes, tirado no main antes de qualquer mudança: as plantas (os prédios, as explosões, as ruas, as reservas) e a sinalização de 3 metrópoles sem a queda (uma de raio 492 ou mais, uma de 465 a 491, uma menor) e de 2 vilas, e 300 desenhos delas, iguais; no mod Carros, os planos das 940 quedas do ermo (QuedasTest), a Frota de uma cidade sem a queda (FrotaSemAQuedaTest) e, desde a revisão (a crítica, 8: o `destrocado` e o Contexto servem aos três donos), os planos dos aviões de 20 aeroportos sintéticos, de 40 pistas de terra sintéticas e dos 3 primeiros aeroportos e 3 primeiras pistas do mundo 11 (AvioesDeAntesTest: 183 aviões; tirado no main 6dee75c exportado pelo `git archive`, com o mod Carros sem mudança), iguais. A prova: com a chave "todas", as 3 plantas mudam (o hash pega a queda na planta). O plano, 5.2, pedia como prova o dado "tem queda" tirado num canal comum; o `Povoados.dado` é uma conta sem estado, e tirá-lo noutro canal não mexe em nenhum outro sorteio: aquela prova não reprovaria, e o teste nunca a fez (o doc dizia que fazia até a segunda revisão, 10/10/2026) |
| toda sorteada acha caminho | 609 de 609 com a chave (as 31 sorteadas, todas); o jeito sorteado achou em 224 de 226 pela avenida (99,1%), 267 de 269 pela grade (99,3%) e 114 de 114 no mergulho. As recusas, em todas as tentativas: a praça 1.253, a reserva do metrô 471, a linha no chão 362, a borda 236, a estação 148, o primeiro toque 66, o chão cru 18 (eram 14 com um canto só a cada 20), a rodovia 9, o rasante sem prédios 6 (e 6 no desenho; eram 5 antes do motor sair no prédio), o voo baixo na praça 3, a cratera no metrô 2. O teste pede a meta da crítica, 3: 99% ou mais em cada jeito (até a segunda revisão, aceitava 97%). A prova: com 1 tentativa e sem trocar de jeito, alguma fica sem lugar |
| o plano sem lugar (a segunda revisão) | com 1 tentativa e sem trocar de jeito, nas 40 primeiras metrópoles do mundo 11: 28 sem lugar, todas com o `queda()` da planta null e a planta igual à da mesma cidade sem a queda (o hash de antes), e o resumo respondendo pelo `quedaSorteada()`; as 12 achadas saem pelo `queda()`. A prova: os planos sem lugar existem (um `queda()` que os devolvesse reprova) |
| o longe de quê | nenhum problema nas 609 (a conta do teste, pela API: as colunas do núcleo, dos montes, das peças e de onde caem as do voo, as cápsulas das caixas, o voo sobre a praça, a linha e o chão cru; o chão cru, desde a revisão, coluna a coluna, a cada bloco, debaixo do eixo e da ponta da asa de baixo). A prova: cada uma das 9 regras, desligada, deixa passar o que proíbe (a rodovia, com as regras de depois dela desligadas também: o lugar recusado por ela fica na beira, e o voo dele é recusado logo depois pela linha ou pelo chão cru) |
| o chão cru pelo teto das células (a crítica, 4b) | no chão das células do gerador (o `RelevoDeMentira.nasCelulas`), a crista de 3 fileiras de cantos atravessada à linha de antes de E de um lugar aceito, a meio caminho entre duas amostras da regra de antes, fora do chão aplainado e longe das rodovias (a planta sem a queda igual): em 2 de 2 cidades, a regra de agora recusa aquele lugar pelo chão cru, e a de antes (um canto só a cada 20) aceita o mesmo plano com a linha passando por dentro da crista (`aCristaEntreAsAmostrasRecusaOLugar`) |
| pela avenida, o deslize na avenida (a crítica, 6) | nas 226 quedas pela avenida, a faixa da fuselagem no deslize (as colunas a até o raio + 1, de T a S) inteira em cima da avenida em 221, e a menor fração 98,8% (o teste pede 90% ou mais em cada uma: `peloEixoDaAvenida`). A prova: o deslize com o rumo torto do voo (`DESLIZE_NA_AVENIDA` desligada) em 10 quedas do mundo 11: 40% na mediana, a menor 14% |
| onde o avião parou (S) | na rua 519 das 609; num parque 30 e num estacionamento 16 (todos arrasados, nenhum como a parada no prédio); num lote de prédio 44 (o edifício 15, a torre 9, a loja 8, o sobrado 6, o esqueleto 3, a casa, a conveniência e o hospital 1), os 44 da parada no prédio; S é lugar de peça em 468 de 468 em D e em 97 de 97 parados antes, na rua (os 44 dentro do prédio ficam com o térreo: a parte d). ⛑ A integração (10/10/2026; a linha atualizada na revisão dela, 11/10/2026): a tabela da faixa pelo desenho mudou os planos; antes, na rua 515 e num lote 48 (o edifício 17, o sobrado 9). A prova: sem a regra do lote aberto, 11 dos 46 S em parque ou estacionamento ficam como a parada ou o alto cortado, ou sem o lugar de peça |
| o motor sai no prédio (D 3.2; a segunda revisão) | 944 motores soltos num prédio (913 com o nariz antes de T) e 115 no chão, nas 609 quedas (⛑ desde a integração, 10/10/2026: eram 950 e 924); algum motor num prédio em 479 dos 495 rasantes (97%; o teste pede 25% ou mais); cada um num prédio golpeado do plano, com o golpe antes do motor. A prova: a conta de antes, só dentro de cada grupo de mesmo τ (`MOTOR_NO_PREDIO` desligada), solta 0 num prédio em 35 rasantes do mundo 11 (a sonda da revisão: 0 de 402 motores em 286 rasantes dos mundos 11, 22 e 33) |
| o E sem armação, o arrasado da asa (a crítica, 1; a segunda revisão) | 408 prédios nas 609 quedas (a casa, a lojinha, a igreja, o muro; eram 428 antes da integração); nenhum só a asa golpeado sem armação fora do lote aberto, e o `em(...)` tira os quatro cantos do lote no fundo e no alto da fenda. A prova: sem a regra (`ASA_SEPARA`), o só a asa sem armação fica de pé |
| os postes da rua (o plano, 3.7; a segunda revisão) | perto das 40 quedas guardadas, 12.866 postes: 111 não nascem, 156 mudados pela queda (o inteiro: 13 caídos, 13 sumidos, 34 tocos; desde a integração; eram 109 e 160; 10 caídos virados para fora do núcleo); nenhum que nasce com o pé, o braço ou o caído no núcleo ou num monte, e a mesma resposta duas vezes. A prova: só a coluna do pé (`PEGADA_DO_POSTE` desligada) deixa o braço ou o caído no núcleo ou num monte |
| a mesma queda em qualquer ordem | 8 quedas iguais com as cidades pedidas na ordem inversa, noutra instância; o índice por chunk igual à conta em 525.056 colunas de 2.051 chunks |
| a conta igual em toda máquina | nenhum seno, cosseno, arco ou potência do Math nas duas classes; o hash dos 500 primeiros planos fixo no teste (0x81597FAAD8C3BE7C desde a segunda revisão: o motor no prédio, o arrasado da asa e a silhueta recalibrada; era 0x9C78E9801E65EB70; ⛑ desde a integração, 0x3DCEB016F0A3AD67: a tabela da faixa pelo desenho, a silhueta legível, o fogo atrás do nariz, o leito da cauda e a laje solta, abaixo) |
| a variedade | os jeitos: avenida 226, grade 269, mergulho 114; as famílias: o jato largo 217, o médio 186, o turbo-hélice 144, o regional 62; D num cruzamento de avenidas 275, de avenida com rua 284, num parque ou estacionamento 50; nos 495 rasantes, o avião parou em D em 72% e dentro de um prédio em 9% (os 44, todos pela grade: pela avenida o deslize corre na rua; eram 48 antes da integração, 57 antes do lote aberto e 51 antes do motor sair no prédio); a cauda de pé 267, deitada 338, presa num prédio 4 (⛑ desde a integração, 10/10/2026, a presa só com o leito, e só no turbo-hélice: "A integração", acima; antes, deitada 254 e presa 88, quase todas sem lugar para a cauda); o rumo da grade sempre de 20 a 70° das linhas. A prova: o jeito fixo reprova |
| a silhueta (o dono: "em poucas quedas") | em 126 das 609 (20,7%), sorteada em 562 (a chance de 0,9 nas que têm o rasgo elegível; desde a integração, no de maior nota: "A integração", acima; antes dela, 125, 20,5%). Com o motor saindo no prédio, os rasgos caíram e, com a chance de antes (0,66), a silhueta ficava em 90 (14,8%): recalibrada |
| o caminho (só medida) | a tentativa que achou, a 2ª na mediana (p90 a 11ª, a pior a 88ª, já noutro jeito); o voo de E a T, 357 na mediana (p10 156, p90 531, o maior 694); o deslize de T a S, 136 (p90 194, o maior 249; 0 no mergulho); da borda do círculo ao primeiro prédio golpeado, 191 (p10 89, p90 283); os golpeados por tipo, nas 609: edifício 3.527, torre 1.495, sobrado 1.093, loja 528, esqueleto 427, casa 218, farmácia 151, conveniência 109, parque 72, escola 60, estacionamento 50, hospital 46, shopping 43, mercado 37, igreja 34, muro 30, delegacia 28; alguma torre golpeada em 500 das 609 (menos golpeados que na primeira revisão: o motor que saiu não corta mais) |
| a linha se lê e o avião para no chão | nos 495 rasantes, o primeiro toque a 25,5 acima da rua na mediana (p10 15,3, p90 38,2, o maior 61,6); o corte de cada alto cortado entre o fundo e a coroa da silhueta (o fundo onde a linha passa mais baixo pelo lote: a saída do voo e, no lote que o deslize também cruza, o chão do deslize até S; desde a revisão, quando um lugar novo pegou uma torre no motor a 1 do piso, no deslize depois de T); S sempre de T em diante, no chão. As provas: a força gasta no voo (algum S fica no ar) e os rasantes desligados |
| os prédios | 12 golpeados por queda na mediana (p10 6, p90 21, o maior 33); nas 609: o sopro 19.576, o alto cortado 1.765, o rasgo 699, o arrasado 2.523 (408 deles o arrasado da asa), só a asa 2.817, a parada 44 (desde a integração; eram 19.538, 1.766, 703, 2.542, 2.889 e 48) (na primeira revisão, com o miolo do motor cortando todos os prédios do voo: B 2.299, C 1.088, D 2.107, E 2.764); os montes, 7 por queda na mediana (até 21); os destroços do ar, 4 (até 9); o fogo em 495 (81%) |
| o degradê (o dono) | 106 prédios trocados por queda na mediana (p10 48, p90 205, o maior 316); o estado novo sobre o antigo: os golpeados 0,65, os vizinhos até 1/3 do bairro 0,72, de 1/3 a 2/3 0,85, de 2/3 ao bairro 0,97; nenhum mudado além do bairro; nos 4.482 conferidos de 40 quedas, nenhum fora da regra. A prova: o degradê desligado |
| as explosões da cidade | 0,7 tiradas por queda (a mediana 0, p90 2, o maior 5); nenhuma das que ficaram encostando na faixa ou no núcleo. A prova: o filtro desligado |
| o custo (no teste, sem as 10 primeiras) | o caminho, 1,0 ms na mediana (p90 3,2, o maior 14,4); o plano inteiro, 46 ms (p90 95, o maior 167; no build inteiro, com os testes dos outros mods ao lado); no pior, as 5 cidades mais lentas de cada um medidas de novo (a menor de 3 rodadas: sem a pausa do coletor e as outras threads do build), o caminho 17,5 ms e o plano 130 ms, contra os tetos do plano (4.9), 50 e 300 ms (desde a revisão; antes o teste aceitava 250 ms no caminho, cinco vezes o teto). O chão cru, pelo teto das células, 300 medidas por cidade na mediana (p10 195, p90 340, o maior 795; eram 13, um canto só a cada 20): a ~2 ms cada no jogo, ~0,6 s na primeira visita de uma cidade sorteada (~1,6 s no pior), uma vez |
| a chave "todas" (ChaveDaQuedaNaMetropoleTest) | salva e lida de novo, ligada (a chave e a marca do nascimento); o arquivo sem ela, desligada; só liga num mundo novo (a marca, o mundo inicializado e o Rodovias vivo recusam); a ligação pura com a chave lida do arquivo, a sessão inteira (desde a segunda revisão). A prova, pela própria produção: as recusas de antes (só o Rodovias vivo) ligam o mundo reaberto; o Rodovias com a chave dá a queda a toda metrópole, sem ela só às sorteadas; nenhum estático mutável no fonte da queda, da planta, do Rodovias e da chave. O que o mundo devolve (a chave do LOAD, o `Rodovias.jaNasceu`, o level.dat) fica para o roteiro da parte e |

As prévias (PreviaDaQuedaNaMetropoleTest, os PNG na pasta da variável DEVILSDEN_PREVIAS): 18 quedas dos mundos 11 e 22, 6 de cada
jeito, de cima (os lotes pela classe, o degradê, o núcleo, os montes, as zonas, o fogo, a linha, D, T, E e S, os destroços do ar, as
explosões) e de lado (a linha contra os prédios do caminho), e a silhueta de cada família de frente. Conferidas pelo agente em
10/10/2026: pela avenida, o deslize corre no eixo e a asa raspa os prédios dos dois lados (só a asa) por todo o deslize, porque a meia
envergadura do largo passa da meia largura da avenida; pela grade, o corte em diagonal pelos quarteirões, com os altos cortados e os
rasgos antes de T e os arrasados depois; o mergulho, a cratera com os arrasados em volta. Três mudanças saíram delas, só na prévia: a
legenda das cores (sem ela, a classe e o degradê não se liam), o sopro em cor clara (a faixa de 30 de cada lado era a maior mancha e
apagava os golpes) e, de lado, o alto cortado e o arrasado só com o contorno acima do corte (pareciam inteiros, com a linha passando
através); e o título dizia "D , parou". Na segunda revisão (10/10/2026), a prévia ganhou o arrasado da asa num vermelho claro e o
motor que saiu num prédio num círculo cheio; olhadas de novo uma grade do largo e uma do turbo-hélice, uma avenida e um mergulho: os
motores saem nos primeiros prédios golpeados à altura deles, bem antes de T (por isso quase não sobram os riscos dos motores no chão),
e o arrasado da asa aparece nas casas e lojinhas da beira da faixa.

### A queda juntada (a integração do M4A2h, 10/10/2026, refeita na revisão dela, 11/10/2026, no build inteiro; sem rodada no jogo)
As partes a, b, c e d juntas, no build inteiro (o que mudou e por quê: "A integração", acima). O resumo do estado juntado (as linhas
da tabela da parte a que a integração mudou estão atualizadas nela); os do avião, no [[13-os-avioes]], "A integração do M4A2h".

| o quê | medida |
|---|---|
| o plano (QuedaNaMetropoleTest, as 609 quedas dos 5 mundos) | a silhueta em 126 (20,7%; sorteada em 562), de frente com a deriva debaixo do telhado 12, só de frente 60, de raspão 54 (a prova da nota: a escolha de antes, em 120 quedas, 2 com a nota menor que a de outro elegível); onde parou: na rua 519, num parque 30, num estacionamento 16, num lote de prédio 44 (a parada no prédio; eram 48); a cauda de pé 267, deitada 338, presa 4 (eram 254 e 88: a presa só com o leito); o fogo em 495, o centro puxado para trás do tonel em 254 de 401 rasantes com fogo; os motores, 944 soltos num prédio, algum num prédio em 479 dos 495 rasantes; o arrasado da asa em 408 prédios; a presa por família (a revisão): o turbo-hélice 4 de 118 rasantes, o jato largo, o médio e o regional 0 de 377, uma no telhado (o hospital de 6); a prova (sem a `Regra.LEITO_DA_CAUDA`, 250 quedas refeitas), 81 presas de antes, nenhuma com o leito; a laje solta no plano, 50 de 239 beiras na pista (20,9%, as 10 primeiras quedas), nenhuma sem a `Regra.LAJE_SOLTA`; o hash dos 500 primeiros planos 0x3DCEB016F0A3AD67 (a revisão não o mudou: a laje não é do hash, e o leito com a regra ligada é o mesmo); o custo, o caminho 0,8 ms e o plano 40 ms na mediana (p90 83), no pior (o menor de 3) 12,4 e 134 ms, contra os tetos de 50 e 300 (na integração, 52 ms na mediana e 150 no pior: a máquina) |
| os prédios cortados (CorteDaQuedaTest, 500 quedas, 6.395 golpeados) | nada solto (0 peças), nada pendurado (0 blocos em balanço, 0 colunas finas, 0 paredes sozinhas), nenhum baú no ar, o golpe no ar em 12 (0,2%); o leito da cauda presa (em todas as 609 quedas) em 4 prédios, 508 de 535 colunas planas e firmes (a prova, 283); a beira do leito (a revisão da revisão: os raios até 2 além da beira, nos 3 leitos com o poço), 25 de 120 raios com a parede de 1 andar ou mais (20,8%), nenhum com a de 2, o aço para fora em 95 (a prova, à faca: 96 de 120, 80,0%, e 30 com a de 2 andares); o bairro queimado em 1.733 golpeados (46 com telha) |
| a obra (ObrasDaQuedaTest, 500 quedas) | o topo é um só: 491.208 colunas do núcleo, todas com o topo do plano; a laje solta (a revisão: só na pista) em 1.640 das 9.364 beiras na pista (17,5%), todas em cima do asfalto rachado, nenhuma fora do plano (a prova, a regra de antes em 10 quedas: 91 fora do asfalto; antes da revisão, 5.133 lajes em toda beira da rua, 63% fora do asfalto); o desenho dos testes igual ao do jogo (o cortado) em 1.425 de 1.425 lotes (a prova, o lote seguinte: 1.425 diferentes); o pilar de madeira, no desenho sem o corte, 2.301 troncos a 1 do núcleo em 58 quedas, e no cortado 0 no núcleo; o chão queimado, 248.368 de 433.392 colunas no fogo (o lote arrasado 29.284, o quintal aberto 29.014, a calçada e o canteiro 0); a ordem dos chunks, 21.134 colunas iguais em 1.349 chunks; nada de pé no núcleo nem nos montes (160.262 postes, 249.097 objetos); a conta do chunk, 0,05 ms na mediana; as provas, as mesmas da tabela da parte c, todas pegando |
| o avião (QuedasNaMetropoleTest, o mundo 11, 115 quedas) | o contrato com os prédios cortados e o chão da parte c: 2.540 objetos (2.530 antes da revisão da revisão: a beira nova), nada flutua nem entra no chão, nenhuma célula dentro de prédio de pé (645 com o meio num lote); a laje solta debaixo de 7 objetos (a prova pelo contrato, a cena sem a regra no mundo 22: 3 objetos dentro da laje em 3 das 55 quedas refeitas); a cauda presa em 2 das 4 quedas que a pedem nos mundos 11, 22, 33 e 55, com os 3 apoios da pose posta medidos no teste, e as outras deitadas no leito (o leito nunca vazio, o grupo da cauda nunca menor que pela conta de antes); o chão da parte c (`oChaoDaParteC`) e os postes dela (`oMobiliarioDaParteC`) conferidos, acima (o resto no [[13-os-avioes]]) |

### A polícia e os presídios (M4A3, 16/10/2026; o presídio fora da cidade, 16/10/2026; na conta, sem rodada no jogo)
- **Antes, no quarteirão** (16/10/2026, o teste que saiu): 85 de 200 metrópoles sintéticas com o presídio (42,5%).
- **O presídio fora da cidade** (`PresidiosTest`, os mundos 11 e 22 com o Rodovias inteiro, 16/10/2026, depois da revisão): 93 de 247
  metrópoles com o presídio (37,7%; 118 sorteadas pelo dado de 50%, 79% delas acharam lugar; antes da revisão, 97, 39,3%); as folgas da
  borda 40 (10), 64 (33), 96 (27) e 140 (23); da borda da cidade até a cerca de fora, 90 blocos em média; o que mais recusa candidato é o
  acesso (1.482 de 2.569 candidatos nos dois mundos), depois o chão (304), as rodovias (231) e os vulcões (185); 93 acessos (40 com a
  saída reta e a curva), 192 blocos em média, a maior rampa de 14; todas as folgas conferidas contra os pontos de verdade (as rodovias, as
  outras cidades, os trilhos, os aeroportos, as pistas, as quedas, os distritos, as bases, os postos, as ruínas; o acesso fora das
  cidades, afastado do lote, e a junção achada, na altura do asfalto, na rodovia inteira e longe dos bloqueios militares); a ordem dos
  pedidos não muda nada; O RESTO IGUAL (538 linhas do retrato: os aeroportos, as pistas, as quedas, os distritos, as bases, os bloqueios
  militares e policiais, os postos e as plantas das cidades, com os presídios calculados antes e sem eles); A CIDADE COM A PLANTA DE ANTES
  (12 metrópoles, 5 delas sorteadas, iguais ao mundo sem o M4A3, nenhum PRESIDIO dentro); o chão do presídio só no alcance e fora das
  cidades (148.104 colunas, de 2 em 2); o plantasPerto entrega o presídio sozinho no lote. O custo: com as bases e os distritos já
  feitos, os presídios das 115 metrópoles do mundo 11 em 2,7 s (~23 ms por metrópole, uma vez; a `Industrias` própria refaz os distritos).
- **O desenho** (`PrediosDoPresidioTest`, 200 sementes): o miolo IGUAL ao desenho de antes, bloco a bloco, em 200 presídios (6,1 milhões
  de células), e o sorteio do prédio segue igual para o estrago; o rombo em 91 de 200, 30% das portas das celas arrombadas (3.060
  celas), o pátio sempre livre; a cerca de fora fechada menos o portão e os rasgos, rasgada em 111 de 200, e os 103 rombos com o rasgo
  na frente; a faixa e a pista da esplanada livres; o bloqueio em 160 presídios: 801 cones, 373 cavaletes (eram 406: os 33 debaixo de uma
  viatura saíram na revisão), a barreira em 52 (32%), 320 viaturas, tudo no asfalto livre; 318 carros no estacionamento; nada voando em
  120 projetados com o estrago. No mod Carros (`NoPresidioTest`, 80 presídios): o ônibus em 46, 145 de 160 viaturas do bloqueio couberam,
  nenhuma célula de veículo em cima de uma peça do bloqueio.
- **A queda na metrópole** (`QuedaNaMetropoleTest`): o `HASH_DOS_PLANOS` dos 500 planos voltou a 0x1670BCC282AA849EL, o de antes do M4A3
  (no quarteirão, o presídio mudava a queda das cidades com ele: 0x026869165C23D581L). A Frota da cidade do hash (`FrotaSemAQuedaTest`)
  ficou igual (a cidade não sorteou o presídio): 3 de 661 ruas mudam, todas com bloqueio.
- **Os bloqueios das cidades** (`BloqueiosTest`, 30 metrópoles, sem o da fachada desde 16/10/2026): 102 de 105 pedidos, os arranjos LINHA
  44, V 36, DE_LADO 22, avenida 56 e rua 46, 762 cones (238 caídos), 64 carros na fila; nas vilas, 14 de 80 com um (17,5%); nas
  metrópoles com a queda, nenhuma peça na zona dela (190 conferidas).
- **As prévias** (`PreviaDoPresidioTest`: a planta de cima, a fachada do portão de fora e o corte de 4 sítios, com as peças e as viaturas
  do bloqueio e os carros do estacionamento por cima; `PreviaDosPresidiosTest`: 3 presídios do mundo 11 de cima numa janela de 640 blocos
  com a cidade, as ruas, os lotes, as rodovias e o acesso): o presídio lê como isolado, na franja da cidade, com o campo aberto em volta;
  conferidas pelo agente, a palavra final é a foto no jogo.
- **O build inteiro** (16/10/2026, com a máquina dividida com outros dois builds): passa, menos os dois testes de TEMPO do mod Carros: o
  `AvioesBaseTest.oDesmontar...` (5,58 ms contra 5; passou sozinho logo depois) e o `QuedasNaMetropoleTest.oCusto` (a primeira conta
  fria, 359 ms de CPU contra a trava de 300). O `oCusto` falha igual no commit de antes desta mudança (f19eb59), rodado na mesma carga
  (343,8 ms; o avião sozinho 140,6 ms contra 109,4 aqui): é a medida de tempo, não a conta. Na revisão (16/10/2026, o mesmo dia, com a
  máquina dividida com outros builds): o build inteiro PASSOU, todos os testes de todos os mods, os dois de tempo também (a primeira
  conta fria do `oCusto`, 234 ms de CPU na mediana), em 40 min.

### O comércio (16/10/2026, na conta; sem rodada no jogo)
- **Onde** (`ComercioNaCidadeTest`): em 300 vilas sintéticas (raio de 90 a 150), o banco em 133 de 177 vilas médias (75%; 149 bancos,
  146 na cruz das ruas principais), a oficina em 192 (64%; 222 oficinas) e a feira em 41 (13,7%; o dado deu 42, uma sem quarteirão
  livre); em 40 metrópoles sintéticas (raio de 380 a 520), 5,8 bancos e 9,8 oficinas por cidade (por zona, do centro para fora, 33,
  158, 250 e 181 lotes trocados; de edifícios 173, casas 155, sobrados 139, esqueletos 50, muros 46, lojas 36, farmácias 9, galpões 9,
  conveniências 5). O LIMITE conferido em todas: a planta com o comércio é a de antes com os lotes trocados (o mesmo lugar, a mesma
  semente, o mesmo piso, a mesma frente, o mesmo estado) e, na vila da feira, menos os lotes do quarteirão dela, mais ela; as ruas, as
  explosões e o presídio iguais. Nas 6 metrópoles do mundo 11 com a queda de avião (a chave "todas"), o plano da queda igual com e sem o
  comércio, e nenhum dos 76 lotes trocados tocado por ela. No mundo 11 do jogo (as 3 metrópoles e as 2 vilas do hash de antes), 16
  bancos, 34 oficinas e nenhuma feira, o resto igual; e a Frota das 661 ruas da primeira metrópole sem a queda, igual com e sem o
  comércio (`NaOficinaTest`: nenhum lote trocado tinha o desabamento que mudaria o mobiliário de perto).
- **O desenho** (`PrediosDoComercioTest`): 300 bancos com os 2 ou 3 caixas inteiros na fachada, a porta do cofre de 2 x 2 (de pé nos
  300 com o estrago sem explosão; com uma explosão dentro, inteira ou nenhuma), as gavetas, o balcão, a porta da rua, nada voando; 300
  oficinas com o fosso (e o degrau) ou o elevador (as duas colunas de 3, os braços um para o outro) e o telhado de chapa (o fosso em
  295, o elevador em 285, o escritório em 67); 200 feiras
  com as barracas, as bancas viradas para o corredor livre e a aba sempre debaixo de outra lona (18.596 lonas no alto e 2.391 no chão).
- **As prévias** (`PreviaDoComercioTest`, a planta de cima, o térreo, a fachada e o corte de 3 de cada, e o mapa de uma vila com os
  três; `python lab/previa_blocos.py comercio`): conferidas pelo agente, a palavra final é a foto no jogo.
- **A revisão** (`RevisaoDoComercioTest`, 16/10/2026): o que o `PrediosDoComercioTest` não via, porque olha o desenho e não o mundo (o
  FOSSO conta como apoio no desenho, e no mundo é AR). Com a explosão em cima do fosso, 4 de 5.857 oficinas ficavam com o entulho voando
  sobre o buraco: com o `taparOFosso`, nenhuma. A porta do cofre com o cofre à direita tinha a dobradiça na ponta de fora: agora a coluna
  0 encosta na parede nos dois lados (210 à esquerda e 190 à direita em 400 bancos). Todos os tamanhos que a escolha aceita (o banco e a
  oficina de 10 x 9 a 24 x 24, a feira de 15 x 15 a 40 x 40, as quatro frentes, com o estrago e as explosões): 1.156 desenhos sem exceção
  nem peça voando no mundo. No mundo 11 com o comércio (86 cidades das primeiras células): 138 bancos, 227 oficinas e 6 feiras, sem nada
  voando, sem peça partida e nenhum lote do comércio sobreposto a outro prédio (nem à praça). Os móveis (`InterioresDoComercioTest`, em
  [[14-a-decoracao]]) e os carros (`NaOficinaEmTodosOsTamanhosTest`, em [[09-os-carros]]) nos mesmos tamanhos.

### Os arranjos do posto (a frente 2P, 17/10/2026, na conta: VariedadeTest e VariacoesTest; sem rodada no jogo)
| o quê | o resultado |
|---|---|
| a repetição do arranjo do posto, nas 60 caminhadas de 10 km da sonda (os mundos 11 e 22), pelo medidor ([[05-ferramentas-de-teste]]) | **0,58 repetição por caminhada** (a meta da 2P: até 0,8); na regra de antes, **2,23**, o número do estudo, nas mesmas caminhadas (a prova de que o medidor é o da sonda); 20 caras vistas em 287 postos (eram 4); a silhueta do posto repetida em 2,8% (eram 10%) |
| os postos vistos por caminhada | 4,78, na regra de antes e na nova (o lugar e o lote não mudaram; as contagens das 60 caminhadas iguais, uma a uma) |
| 2.000 postos sorteados do tamanho dos da estrada, em todas as frentes | os arranjos perto dos pesos (o CLASSICO 319, os outros de 206 a 269); todos com a bomba inteira na ilha de concreto, os dois letreiros do posto e o da loja, nada solto no desenho do mundo (o projetar); 2.000 desenhos diferentes; 20 caras; os carros nas bombas em todos os arranjos (de 0,6 por posto no PEQUENO a 1,7 no INTEGRADO) |
| o CLASSICO de hoje | o desenho de antes, célula a célula (400 postos sorteados) |
| os veículos dos chunks de 2 metrópoles do mundo 11 e das rodovias em volta (o VariacoesTest, mod Carros) | na regra de antes do posto, as duas digitais de antes, exatas; com os arranjos, `0x968B8EF2CDCE0BD8L` (7.651 carros, eram 7.645: os carros das bombas dos postos novos). A lição: [[../aprendizados/quem-le-o-desenho-muda-junto]] |
| as outras digitais (os desenhos e as plantas das vilas e das metrópoles do HashDeAntes, a Frota, as peças, os pneus, os distritos, os bloqueios) | iguais: os 300 desenhos do QuedaNaMetropoleTest não têm posto |

### A parte 3 da cidade (a decoração parte 3, a frente 1R, 18/10/2026, na conta; sem rodada no jogo)
- **A rua** (o HidrantesTest, as 5 cidades do hash de antes, o mundo 11 com tudo): 667 hidrantes (24 prata, 3,6%) e 236 orelhões, 903
  peças; os hidrantes inteiros 251, desbotados 157, sem as tampas 120, tortos 86, arrancados 53; os orelhões inteiros 51, o fone
  pendurado 38, sem o fone 48, sem o aparelho 28, rachados 24, tortos 31, caídos 16. Cada peça na calçada da própria rua, nenhuma a menos
  de um bloco de outra (a de antes ou a nova); a mesma conta duas vezes, a mesma rua; na regra de antes, nenhuma peça nova, e nas 3
  metrópoles a lista de antes e as reservas dos carros iguais. O custo: a sinalização de uma metrópole passa de 15,6 para 26,0 ms de CPU
  (o oCustoDaParte3, a máquina com outros dois builds; a primeira versão, que perguntava o Leito a todas as ruas da cidade, custava 169
  ms e furava a trava do custo da queda no mod Carros, 300 ms: agora a calçada é a da rua do trecho, e a fachada só pergunta às ruas
  cuja caixa encosta nela).
- **A vocação** (o PlantaDaVilaTest, as 997 vilas de 40 × 40 células do mundo 11, pelo kit planejado): da estrada 305, da igreja 248, da
  escola 214, da feira 241, da igreja 243, da estrada 299; vizinhas com o mesmo kit 12 de 2.453 pares (antes 604: as 12 são as que
  esgotaram as 8 tentativas); a igreja em 67% das vilas, o mercado em 90%, a escola em 69% (antes 81, 90 e 84%); o mesmo kit numa
  caminhada de 10 km pela rede (de vila em vila vizinha, 4,3 vilas por caminhada, 600 caminhadas) 0,31 vez (antes 1,34). A prova do
  limite: 11 de 12 vilas mudaram, só nos quarteirões do kit (os estabelecimentos grandes e o que fica em volta deles); as ruas e as
  explosões iguais.
- **O medidor** (a amostra cheia, 60 caminhadas de 10 km, 18/10/2026; ⚠ para o dono e o integrador): o kit da vila caiu de 1,133 para
  0,467 repetição por caminhada (a meta do plano era ≤ 0,4: não chegou). E quatro catracas da 2A se mexem com a vocação: a silhueta da
  escola 0,182 (o teto 0,18), a do mercado 0,125 (o teto 0,12), os caminhões de lixo longe da caçamba 0,455 (o teto 0,43), e a forma da
  igreja melhorou (0,187; era 0,230). Sem a vocação, as quatro passam (a mesma amostra). A amostra pequena do build (20 caminhadas)
  passa. As duas primeiras versões: com o galpão de marco da estrada, 0,40 no kit e a silhueta do galpão 0,618 (o teto 0,54); com a
  delegacia, 0,40 e uma fachada repetida fora de casa e sobrado (o limite duro, 0).
- **A decisão do dono (25/10/2026,** [[../design/01-capitulo-1-ambientacao]]**, "A volta ao Max e as decisões da onda 1 da decoração 3"):** o
  kit da vila FICA em 0,467 por caminhada (a meta era 0,4; as vilas não mudam; a catraca dele fica a de antes, e a do `PlantaDaVilaTest`, a
  caminhada de vila em vila, mede 0,31 e fica em 0,4); os três limites que a vocação passou SOBEM para o valor medido na amostra cheia (o
  `Relatorio`: `SILHUETA_DA_ESCOLA` 0,182, o medido 2/11 = 0,1818; `SILHUETA_DO_MERCADO` 0,125, o medido 0,1246;
  `CAMINHOES_LONGE_DA_CACAMBA` 0,455, o medido 5/11 = 0,4545). A amostra cheia, refeita em 25/10/2026 com a planta da mina variando (o
  conserto da onda 1, [[20-a-mineradora]]): as 76 checagens passam.

### A frente 2R da cidade (a decoração parte 3, a onda 2, 30/10/2026, na conta; as fotos no doc 05)
- **A rua** (o Rua2RTest, as 79 cidades: as 5 do hash de antes, 67 vilas e 12 metrópoles do mundo 11 com tudo): a banca em 21 das 67 vilas
  (31%) e em 8 das 12 metrópoles (o sorteio da rotatória é de 40%; a amostra é pequena); a sirene em 16 vilas (24%) e 4 metrópoles; o
  abrigo de alvenaria em 30 dos 103 pontos de placa (29%); em 427.532 blocos de rua, 3.910 tampas de ferro (uma a cada ~110 blocos; 200
  poços, 5%), 5.499 grelhas e 4.199 caixas (com a regra do asfalto, [[../aprendizados/a-conta-nao-e-o-mundo]]; antes dela, 4.251, 218 e 7.366); os estados: o abrigo inteiro 17, sem o teto 4, meio desabado 5, só o banco 4; a banca fechada
  9, aberta e revirada 6, arrombada 2, queimada 5, só a armação 7; a sirene de 4 cornetas 6, de 3 7, o cogumelo 3, o poste torto 4. Cada
  peça na calçada (ou na praça) da própria rua, longe das outras; a pintura da zona só onde a obra põe a laje. O abrigo da beira da
  rodovia: 60 em 106 rodovias que chegam nas vilas, 30% das 199 pontas de vila (221 km; 31 com a trilha), todos fora do círculo das
  duas cidades da rodovia (a 1ª busca do `/dd rua2r` achou um no meio da metrópole: o passo da busca passava da ponta). **O custo**: a
  sinalização de uma metrópole do hash, de 5,2 ms de CPU sem a parte 3 para 15,6 com a parte 3 e a 2R (o `oCustoDaParte3`, no build
  inteiro de 30/10/2026; numa rodada de antes, com a máquina ocupada, 13,0 e 28,6); a 1ª versão da 2R, que perguntava o Leito a TODAS as
  ruas da cidade em cada uma das ~20 mil colunas, custava 330,7: agora o índice das ruas por célula de 32, o `leito2R`, dá o mesmo Leito,
  as mesmas peças ([[../aprendizados/o-leito-de-todas-as-ruas-estoura-o-custo]]). **A Frota** (o FrotaSemAQuedaTest, a metrópole sem a queda do mundo 11): com a 2R, 6 das 661 ruas mudam, todas com o
  poço nas reservas (39 ruas têm o poço; o carro sorteado em cima dele sai), o `HASH_DA_FROTA_COM_A_2R` 0x11E46DBAC4C3BB73; na regra de
  antes, os hashes de antes exatos (o VariacoesTest também, na regra de antes). **A decoração** (o InterioresTest): com a 2R só os móveis do
  quartel mudam (o poste de descida no fundo da garagem), a `DIGITAL_DAS_RECEITAS_COM_A_2R` 0x242CE44FF1F3CE23 em 161.294 móveis; as
  paredes de cima da delegacia não mudam os móveis de antes do pós-passe.
- **As estações dos compartilhados**: 79 nas 12 metrópoles (17 perto do metrô), 658 travas (539 inteiras), os totens inteiro 11, a tela
  estilhaçada 22, sem o painel 23, caído 13, só a chapa 10; 632 células da zona pintada (321 na laje, desenhadas meio bloco abaixo).
- **A prova do limite da rua**: nas 5 cidades do hash, na regra de antes nenhuma peça da 2R; a lista de antes e a da parte 3 iguais; as
  reservas dos 1.918 trechos as de antes, mais 120 poços no fim.
- **A calçada de cada lote** (o CalcadaDosLotesTest): 2.889 lotes nas 5 cidades (o cimentado 1.049, 36%; o ladrilho 498, a lajota 367, a
  terra 341, o concreto com junta 282, a pedra portuguesa 189, o caco 163); a maior fila do mesmo material, 2 (nenhuma de 5); de 48.853
  colunas de calçada, 10.115 (21%) com o material de um lote; a pedra portuguesa em 30% das praças da vila e 29% das rotatórias. A prova:
  na regra de antes nenhuma cidade tem a calçada dos lotes, e o topo da calçada pela conta é igual em 1.189 colunas.
- **O quartel e a delegacia** (o QuartelEDelegaciaTest, 600 quartéis e 600 delegacias de lote sorteado): o poste de descida em 48% (inteiro
  138, arrancado 62, tapado 35, só o tapete 35, torto 19), a sirene da torre em 43% (4 cornetas 126, 3 64, o cogumelo 65); 5.605 blocos de
  parede de cima em 416 delegacias de 2 andares. A prova do limite (400 de cada): só as células do poste, da sirene e das paredes mudam;
  o hospital e a escola (800) iguais; nos 300 desenhos do hash de antes (o CorteDaQuedaTest), um a um, só o quartel e a delegacia
  mudam; os 300 desenhos com a parte 3 (o HidrantesTest), na regra de antes da 2R o `DIGITAL_DOS_DESENHOS_COM_A_PARTE_3` exato, e com
  ela o `DIGITAL_DOS_DESENHOS_COM_A_2R`. Quem lê o desenho cru (a varredura da queda na metrópole e o medidor de variedade) o lê SEM a
  2R (o `Arquiteto.desenhoCruSemA2R`): os planos da queda e as silhuetas ficam os de antes
  ([[../aprendizados/o-desenho-cru-tem-leitores]]).
- **A base 11**: 209 pátios de delegacia em 240; 549 baias em 240 quartéis (por quartel: 0 baia 1, 1 baia 38, 2 baias 92, 3 baias 109;
  o fundo livre de 1 a 11, 88 baias de 9 ou mais: o caminhão inteiro), 208 pátios de quartel; nos 60 presídios, 60 administrações, 55
  revistas e 108 pavilhões. Cada retângulo dentro do lote, o chão firme e livre no Volume do mundo.

### A frente 3R da cidade (a decoração parte 3, a onda 3, 31/10/2026, na conta; as fotos no doc 05)
- **O mundo do Frente3RTest:** o mundo 11 no chão de relevo (o HashDeAntes.comTudo), as 5 cidades do hash e mais vilas e metrópoles (122
  vilas e 15 metrópoles), e as 194 rodovias delas (400 km).
- **A prova do limite:** na regra de antes (RegraDa3R), nenhuma peça da 3R em nenhum desenho, nenhum cartaz, nenhuma caçamba de entulho,
  nenhuma barricada, nenhuma borracharia, nenhuma cruz, nenhuma defensa. Com a 3R, os prédios das 5 cidades do hash um a um, célula a célula:
  só mudam 64 esqueletos (as células do andaime), 71 muros (as do tapume), uma praça e um parque (o meio do coreto); 2.757 prédios iguais. Os
  300 desenhos do hash com a 3R: `0x304AD94AE1E4A9B1L` (o `DIGITAL_DOS_DESENHOS_COM_A_3R`); na regra de antes, o `DIGITAL_DOS_DESENHOS_COM_A_2R`
  do HidrantesTest, exato. Os testes de antes que liam o que a 3R muda (o CorteDaQuedaTest, o QuedaNaMetropoleTest, o PlantaDaVilaTest, o
  PlantaDaRodoviaTest, o HidrantesTest; no Carros, o VariacoesTest; na decoração, o InterioresTest, o DigitaisDa2STest e o Frente2ATest) leem a regra de antes dela, e as digitais
  de antes saem exatas. Na decoração, com a 3R só os móveis do parque mudam (o coreto: o `DIGITAL_DAS_RECEITAS_COM_A_3R` `0xBD8BFA62484D1A60`
  em 161.210 móveis).
- **A obra:** o andaime em 575 de 1.579 esqueletos de 2 andares ou mais (36%): inteiro 181, a tela só em cima 117 (todos com as tiras), sem a
  tela 91, desabado 86 (todos com o caído no chão), só os dois primeiros níveis 100; a tela verde 320, azul 176, laranja 79. O tapume em 688
  de 1.999 muros (34%), 353 com cartaz (51%). A caçamba de entulho em 291 dos 1.579 esqueletos (18%) e 141 dos 1.999 muros (7%), 198 na pista e 216
  na calçada; cheia 127, pela metade 117, vazia 53, tombada 16, furada 101. ⚑ Com a resposta do dono (o conserto de 05/11/2026; a faixa
  nova do teste, de 19 a 22%): 317 dos 1.579 esqueletos (20,1%), 142 muros, 206 na pista e 234 na calçada; cheia 134, pela metade 126, vazia
  59, tombada 16, furada 105. O limite: 12 caçambas novas nas 70 primeiras cidades, os 1.854 pontos de coleta de antes iguais e a rua da 3R
  igual (`Frente3RTest.aRespostaDoDonoSoAcrescentaCacambasNosEsqueletos`); os 300 desenhos do hash com a 3R, os mesmos `0x304AD94AE1E4A9B1L`.
- **O coreto:** em 41 das 122 praças (34%) e em 2 dos 16 parques; inteiro 7 (com o telhado), sem o telhado 11 (as telhas no piso), meio
  desabado 4, faltando colunas 7 (19 tocos), a grade arrancada 3, a escada quebrada 9; de chapa 14.
- **O cartaz colado:** em 1.036 dos 1.999 muros (52%), 1.586 das 6.444 casas (25%), 452 dos 3.553 sobrados (13%) e 854 dos 1.579 esqueletos;
  as formas inteiro 2.611, girado 479, rasgado até a mão 3.515 (todos no y 1), em camadas 2.081, desbotado 1.626, enrugado 955. O anel no
  poste em 174 postes das 137 cidades. A porta lacrada em 7 das 43 delegacias (16%).
- **A fita:** em 20 dos 78 bloqueios (26%): esticada 14, frouxa 6, partida 10, caída 5. A interdição em 5 dos 197 desabamentos das 15
  metrópoles (com a picape 1, só os cavaletes 1, só a fita caída 3).
- **O táxi:** na frente de 5 hospitais e 2 shoppings, e 21 nas ruas das metrópoles; as guaritas inteira 13, sem a porta 8, tombada 7; o
  mototáxi em 37 das 122 praças (30%).
- **A barricada:** em 5 das 122 vilas (os carros 2, os móveis 1, os pneus e os tambores 1, a dupla 1), nenhuma na metrópole nem na vila do
  bloqueio policial; λ ≈ 0,2 por caminhada de 10 km (uma vila a cada 2 km). As reservas dela estão nas do trecho.
- **A rodovia:** 17 borracharias em 400 km (λ 0,43 por caminhada de 10 km; a ficha pedia ~0,8): inteira 9, desabada 3 (o telhado no chão),
  só o pneu-placa 4, o pátio vazio 1; nenhuma a menos de 600 de um posto, o chão dos cantos a até 3 do piso. 14 cruzes (λ 0,35): perto de um
  batido 12, solta 2; as que cairiam numa cidade das pontas (4) ou na coluna da defensa (1) não nascem; as 7 formas (a de madeira
  branca 4, a de cano 2, a sem tinta 2, as duas 1, a caída 2, a capelinha 2, a sem o vidro 1). A defensa em 787 dos 1.182 pedaços de 64 que a pedem (no aterro 440, na ponte 347); as formas
  por estação: inteira 79%, amassada 8%, a lâmina no chão 5%, o poste torto 5%, só o poste 1%, pendurada 0,7%, faltando 1,3%.
- **O custo:** o plano da rua da 3R das 137 cidades em ~6 s no teste (a metrópole lê os desabamentos que a Sinalizacao também lê); as cruzes das
  194 rodovias em 8 a 40 ms; a defensa é conta de coluna (sem laço nenhum: o estado pela estação, o ângulo pela direção ali) e não pergunta
  a outros trechos nem a outros postes.

### A frente 4R da cidade (a decoração parte 3, a onda 4, 10/11/2026, na conta; as fotos no doc 05)
- **A chave:** a `RegraDa4R` (desligada na regra de antes e no mundo sem a parte 3). Os desenhos: o `Obras4R.depoisDoEstrago` (depois da 3R,
  antes da varanda da 3D) e o `PostosDeSaude` (o tipo novo `POSTO_DE_SAUDE`, no fim do enum, nos lotes vazios da cruz da vila, em qualquer
  lote vazio, no muro ou na casa térrea da cruz; de 2 a 4 por metrópole sem a queda). A rua: a `estrada/Rua4R` (a conta à parte, guardada pela
  cidade, chamada pela Estrada depois da Rua3R), o `Lixao4R` e os sinais de mastro. O fio: o enfeite da base 7 na `FichaDosFios.doPoste`.
- **O mundo do Frente4RTest:** o HashDeAntes.comTudo, 125 vilas e 20 metrópoles (os presídios delas, as rodovias), 806 km de rua.
- **A prova do limite:** na regra de antes, nenhuma peça da 4R, nenhum posto, nenhuma garagem, nenhum heliponto. Com a 4R, nos desenhos só
  mudam os tipos das linhas dela (a casa, o banco, o posto, o mercado, a delegacia, o presídio, o quartel, o hospital, a escola, a praça, o
  parque) e o posto novo no fim da lista (o lote que vira posto troca de tipo no lugar).
- **Os prédios:** a garagem em 1.233 das 5.930 casas de corpo largo (20,8%; fechada 380, meio aberta 236, sem a porta 194, depósito 246,
  desabada 177, todas sem o teto no meio); o posto de saúde em 55 das 109 vilas sem hospital (50%) e de 2 a 4 em cada uma das 23 metrópoles
  (122 postos, 120 com o letreiro); a porta giratória em 129 dos 213 bancos (os 6 estados), o porta-objetos em 71; a gaiola de botijões em 44
  dos 146 postos e 5 dos 118 mercados; a teresa em 2 das 49 delegacias (o lugar dela em 6 dos 7 presídios); a torre de treino em 9 dos 21
  quartéis (as mangueiras 5, a corda 4, a escada 3); o heliponto em 26 dos 36 hospitais (a biruta 18, as luzes 13, a tela 9); a tabela em 71
  das 107 escolas e 5 dos 7 presídios (inteira 44, o aro torto 10, partida 14, o poste torto 6, caída 17); a cabine da polícia em 19 das 122
  praças e 7 dos 27 parques; a pista de skate em 11 dos 27 parques; os frades na beira de 29 praças e a pipa na árvore morta de 10.
- **O posto por dentro (a frente 4S da decoração, 13/11/2026; [[14-a-decoracao]], "a frente 4S"):** as salas que o `PostosDeSaude.salas`
  dá (a zona do `Comodos4R`) nascem vazias e a 4S as refaz no refazer dela (`Saude4S.posto`, o sorteio da 4S de cada sala): a espera pela
  recepção de hoje (o balcão, as cadeiras de espera em fileiras, o bebedouro) com o porta-prontuários e a TV; a sala de vacina com a
  geladeira de vacinas; a de curativo com a maca de exame e o carrinho de curativo; a odontologia com a cadeira de dentista; a farmácia
  básica com as prateleiras de remédio; a lixeira de pedal em todas. O consultório do posto é o CONSULTORIO da 2S, com a receita dela.
- **A rua:** a fita de pregos em 34 dos 106 bloqueios (32%: esticada 15, meio recolhida 7, arrastada torta 8, partida 4; desbotada 12); o
  bloqueio pela metade em 27 (a pilha de 2, de 3, de 4, tombada, com um caído); o cavalete com o pisca 62, de lente quebrada 18, partido 16; o
  cone esmagado 17. Os pilaretes na frente de 488 torres, 57 bancos, 13 hospitais e 12 shoppings (40% dos prédios grandes) e em ~11% das pontas
  das avenidas (os frades em 35% delas); listrado, cinza, torto, arrancado, caído, os frades de cone, de bola, de cilindro, rachado, rolado. A
  obra parada: 140 valas em 806 km de rua (1,74 por 10 km: na calçada 87, na pista 53; de fundo 1 104 e 2 36), o tapume em 35 dos 290 lotes
  vazios do meio da metrópole (12%). A pipa no alto de 90 dos 3.347 postes das ruas das vilas (2,7%: a pipa 44, a armação 18, o tênis 20, a
  sacola 8). **Os presos do poste presos de verdade (a F1 da rota nova, 27/11/2026; o dono, 14/11/2026: o tênis "parece flutuar", "lembra um
  balão", "o tamanho está grotesco"):** o apoio fino fica no MEIO do bloco vizinho, não na divisa: o braço deitado é a barra de y 22 a 26 e
  z 6 a 10 no bloco do tênis e da sacola (de través dele), e o cano em pé, a de x 6 a 10 e z 22 a 26 no da pipa e da armação; a 4R supunha
  o y 16 e o z 16, e as quatro formas ficavam a 6 px dele, no ar. O modelo (`lab/r4_obras.py`, a `pipa`) abraça o apoio: o TÊNIS é um par
  de `calcado.tenis_pendurado` (cada pé com 4,5 × 2 × 2 px, de bico para baixo, a sola clara de 0,75 px do lado de fora, a biqueira, a
  língua e a boca escura; torcido 22,5 graus no cadarço; o par com ~5 × 5 px, a boca a 4 px do braço, menor que a cúpula da luminária), e
  os dois CADARÇOS de 1 px no cinza do cabo da fiação (`r4_cadarco`, RGB 56: a P1 do dono) sobem girados 22,5 graus, dão a volta no braço
  (os lados a 0,3 px das faces, deitados na de cima) e se amarram no nó em cima dele; a SACOLA sobe para 3 px do braço, com a alça na
  mesma volta; a PIPA e a ARMAÇÃO mandam a linha esticada até o cano e dão a volta nele (o vão por dentro de x 5,7 a 10,3 e de z 21,7 a
  26: os lados e a frente a 0,3 px das faces, a de trás deitada na face dele, puxada pela pipa; a linha no barbante velho de 200 anos);
  na árvore da praça, o tronco é cheio e começa no z 16: o que passa fica dentro dele (um modelo serve aos dois apoios; o ícone do item
  é a pipa sem a linha, o `pipa_presa_item`). Desde a revisão da F1 (28/11/2026), a sola do tênis tem o solado desenhado (o salto, duas
  ranhuras e a borda escura, onde a UV lê) e a armação, os restos de papel presos nas varetas (soltos desde a 4R). O `PresosDa4RTest` confere os modelos (os voxels de 1/4 de px: nada dentro do apoio, o abraço dos dois
  lados, o encosto na face do peso e nenhum pedaço solto) e a amostra (cada preso no apoio que o modelo supõe). A conta não mudou (as
  mesmas digitais). As reservas da vala vão para a Frota e para a calçada do Carros (`Rua4R.reservas`): desde 12/11/2026, a conta barata, o
  retângulo de cada uma das 8 tentativas da vala da rua sorteada, sem o plano da cidade (antes, a Frota pagava a 4R da cidade inteira e a
  1ª conta da queda foi a 421,9 ms contra a trava de 300); a vala feita é uma delas (o Frente4RTest confere cada uma).
- **A rodovia e a ferrovia:** o enfeite no vão da rede de madeira perto das vilas, um a cada ~1.600 a 2.000 blocos de rede (a pipa, a armação,
  o tênis, a sacola; a linha até o chão em 45% das pipas). Os sinais de mastro: 4 por estação (o de entrada a 150 a 300, o de aviso a 450 a
  650), 32 nas 28 estações do mundo de amostra (de 3 lentes 9, de 2 8, o braço 6 e 3, caído 3, torto 3, de lente quebrada 11). O lixão em 10
  das 122 vilas (8%: grande 8, pequeno 2, queimado 4), a mancha de ~790 colunas, os montes de 1 a 4, os fardos no grande.
- **Os contratos:** `Rua4R.fitasDePregos`, `Rua4R.obrasParadas`, `Rua4R.reservas`, `Lixao4R.lixao`, `Obras4R.garagem` e `garagemNoVolume`,
  `Obras4R.heliponto`, `cabine`, `pistaDeSkate`, `PostosDeSaude.salas` e `caraEm`, `PlantaDaVila.lotesVazios` e `PlantaDaMetropole.lotesVazios`.
- **A fachada do posto varia pela semente:** as janelas altas a cada 3 ou a cada 2 (a partir de 2 ou de 1), a marquise curta, longa ou
  nenhuma, a faixa azul ou verde, o muro baixo em 35%. O medidor de repetição (o VariedadeTest do 1º build com a 4R, 12/11/2026) pegou dois
  postos da mesma largura com a mesma fachada na mesma caminhada, quando só a faixa e o muro variavam.
- **Os modelos (o `lab/gera_4r.py`):** o elemento que passa do bloco (de -16 a 32: as folhas da porta giratória, a escada, a tabela) leva a
  UV explícita dentro de 0 a 16 (`r4_base.uv_dentro`); a conferência do gerador recusa a face com a UV fora do quadro (10/11/2026: sem ela, a
  metade de baixo das folhas da porta saía roxa e preta, o vizinho do atlas).

### O que as rodadas ensinaram
Foram três rodadas no jogo (mundos teste_m3, teste_m3b e teste_m3c). A 1a achou:
- **o asfalto do deserto e o do ermo, claros demais,** sumiam no chão. Ficaram mais escuros que a
  areia e a pedra, com o amarelado e a poeira só no tom;
- **a estrada virava escada na encosta íngreme:** entrou a subida máxima (1/3);
- **o galho da árvore cortada ficava voando:** entrou o "derrubar"
  ([[../aprendizados/quem-corta-o-terreno-derruba-a-arvore]]);
- **o estrago cobria demais a pista,** e de cima ela parecia estreita. A cobertura passou a ir até
  3/4 da pista, com menos buracos e menos borda esfarelada;
- **a faixa saía dobrada na estrada em diagonal:** agora é uma coluna só por estação;
- **o mapa grande só achava as estradas do meio:** a busca passou a crescer com a área.
A 2a mediu o custo do chão cru (~2 ms por medida), e a medida passou de 8 em 8 blocos para 16 em 16.

## Onde quebra, e como se percebe

- **Nenhuma estrada no mundo:** a tag tem_estradas não achou os biomas. A Terra saiu do pack, ou
  um id de bioma mudou.
- **Degrau ou buraco na divisa de dois chunks:** algo na Estrada passou a depender da ordem em que
  os chunks nascem. Só o greide e a posição podem decidir.
- **Estrada que some no chão:** o asfalto ficou da cor do bioma. As texturas do deserto e do ermo
  já passaram por isso (ver "O que as rodadas ensinaram", acima).
- **"Feature order cycle" ao criar o mundo:** outra feature entrou no mesmo passo, em ordem
  diferente em cada bioma.
- **O /dd ir_estrada ponte não acha as pontes sobre crateras e ravinas:** ele mede o chão cru, que
  não tem crateras nem ravinas.
- **Degrau entre a avenida e a rotatória, ou no anel:** os pesos pelo ângulo da Rotatoria.altura mudaram (a boca tem de
  pesar só a avenida dela) ou a avenida deixou de ir em linha reta entre as esquinas. O RotatoriaTest mede a boca e cada par
  de colunas vizinhas do asfalto (nunca mais que meio bloco).
- **O canto da praça num platô, com uma parede de aterro em volta da calçada da rotatória:** a Rotatoria.alturaDoCanto
  deixou de partir da altura do anel junto do círculo (o canto voltou para o chão aplainado das quatro linhas da grade). O
  RotatoriaTest (`oCantoEncontraACalcadaEAAvenidaSemDegrau`) mede cada vizinha do canto.
- **A avenida passando por cima do anel, ou um poste no meio do anel:** a coluna da rotatória não saiu da lista das ruas (o
  ObrasDaRotatoria roda antes do laço das ruas no Estrada.place e apaga a coluna).
- **Peça solta no monumento:** um desenho dos Monumentos deixou algo sem apoio; o Arquiteto faz desabar (vira entulho), e o
  RotatoriaTest reprova (360 desenhos conferidos antes do desabar).
- **Água na fonte:** não pode haver (nenhum material da rotatória nem peça do desenho é líquido; o RotatoriaTest confere).
- **A peça no mundo e nada na foto (só uma lasca no chão):** o modelo deitado por código ficou abaixo do chão (o deitar leva o z para o y: a
  pilha de cones tombada e a com um caído saíam de -10 a 0, o frade rolado meio enterrado; 12/11/2026). O leitor do save
  (`integrador/ler_save.py`) separa: o bloco no lugar e o modelo enterrado. O `gera_4r` recusa a peça sem giro inteira abaixo do chão.
- **Roxo e preto em parte de um bloco (não o cubo inteiro):** uma face de um elemento que passa do bloco ficou sem a `uv`, e a UV pela posição
  saiu de 0 a 16: o jogo lê o vizinho dela no atlas (a porta giratória da 4R, 10/11/2026). Os blocos da 4R já saem com a UV dentro (o
  `gera_4r` recusa); em 10/11/2026 ainda havia 106 modelos de outras frentes com face passando mais de 1 px (a banca de jornal, a caçamba de
  entulho, a correia, a defensa metálica, a máquina de bilhetes).
- **Prédio no meio da rua:** algum lote encostou na faixa de uma rua. O PlantaDaVilaTest confere
  todas as colunas de todos os prédios.
- **Bloco voando num prédio:** o desabar do Arquiteto deixou passar algo. O ArquitetoTest confere 400
  prédios sorteados; se aparecer no jogo, foi peça posta depois dele (o entulho de fora fica só em
  chão firme).
- **Casa da ruína solta pendurada no morro, com a fundação à mostra ou o morro cortado em paredão:** o `assento` da PlantaDaRuina
  deixou de rodar, ou o `DECLIVE` subiu (a B2 dos ajustes da Alpha, 22/11/2026, ver "As ruínas soltas"). O PlantaDaRuinaTest confere,
  no relevo, no serrilhado e no morro, cada canto das células e cada coluna do lote a até 4 do piso. Num mundo já gerado, a ruína de
  antes fica (só o mundo novo prova). A conta mede o chão cru: a cratera, a ravina e o arco, que vêm depois, ainda podem deixar um corte
  ou um aterro maior ([[../aprendizados/a-conta-nao-e-o-mundo]]). A casa da VILA no morro é outra coisa: o lote pega o piso da rua.
- **Uma coluna da ruína solta com o corte de 5 a 8, ao lado de uma boca de túnel:** o noodle do ermo fica fora do interpolated do
  final_density (o `ermo.json` do mod Terra); o túnel que abre na superfície exatamente num canto rebaixa o chão cru do canto, e as colunas
  de dentro da célula, sem o túnel, ficam acima do que o `assento` viu. Raro; fica como o buraco que vem depois (a revisão da junção 30,
  22/11/2026; a lição [[../aprendizados/o-canto-da-celula-e-o-teto-da-coluna]], "Os limites").
- **Ruína sem prédio, só com o entulho:** o declive recusou os lugares do disco (no relevo do save do dono, 2,8% das ruínas, quase todas
  no morro). É o padrão do pedido; o povoado continua no mapa.
- **Vila com um lado vazio:** é o corredor da rodovia que passa por ela (nenhum lote encosta).
- **Prédio com o piso fora da rua:** o piso sai da altura da rua da frente; se mudar o greide das
  ruas, o piso muda junto.
- **Letreiro ou toldo virado para a parede:** o rumo não girou com o prédio. O Volume.girado soma as
  voltas ao rumo (ArquitetoTest.girarGiraORumoDasPecas).
- **Bomba de combustível pela metade:** a metade sozinha some no primeiro toque do jogo. O
  consertarBombas tira a que ficou sem a outra (ArquitetoTest, 300 postos).
- **Posto dentro da pista ou de costas para ela:** o PlantaDaRodoviaTest confere o recuo e a fachada.
- **Monte de terra na frente de um estabelecimento:** é a faixa de chão entre a rua e um lote aparado
  ([[../aprendizados/a-faixa-que-sobra-mostra-o-morro]]).
- **Rodovia cortando a metrópole até a praça, com quarteirões vazios em volta:** a planta não achou o
  encontro, ou a Estrada deixou de olhar a faixaConstruida
  ([[../aprendizados/a-ligacao-termina-na-primeira-rua]]). O PlantaDaMetropoleTest confere onde a
  rodovia termina e a altura da rua ali.
- **Monte de terra ou degrau no meio da metrópole:** o chão aplainado não rodou (a Terraplenagem vem
  antes das estradas na Estrada.place) ou discorda da rua. O PlantaDaMetropoleTest confere que, em
  cima da rua, o chão fica 1 bloco acima do asfalto e que dois blocos vizinhos não passam de 1 de
  diferença.
- **Paredão de terra na borda da metrópole:** é a volta do chão aplainado ao natural (40 blocos). Num
  morro muito alto, a volta fica íngreme.
- **Baú sempre vazio:** a tabela não carregou (ao abrir o mundo, o log do jogo reclama do JSON, e o
  `/dd loot` diz que não há a tabela), ou o nome da categoria e o do arquivo não batem (o LootTest
  confere).
- **Baú duplo onde não devia:** dois guardados colados viram um baú duplo no jogo; o guardar evita, e
  o LootTest confere.
- **Semáforo, placa ou abrigo cortado na divisa de dois chunks:** algo do mobiliário passou a depender
  do mundo (só a peça deitada na pista lê o chão, e só o da própria coluna). O SinalizacaoTest confere
  que todo bloco cai no balde do chunk dele.
- **Poste ou placa meio bloco no ar:** a sapata não trocou a laje (a coluna mudou depois da Estrada: o
  monte do desabamento troca a laje por entulho, e aí o poste fica em cima dele, sem vão), ou a altura
  da calçada mudou na Estrada.calcada e não no Sinalizacao.base.
- **Peça do mobiliário dentro de um prédio, na pista ou no canteiro:** a regra da Estrada mudou e o
  Leito não (a Estrada usa o Leito.faixa; o empate entre duas ruas vai para a primeira da planta). O
  LeitoTest confere o mapa do cruzamento e o SinalizacaoTest, cada bloco.
- **Placa ou poste faltando no jogo (a conta diz que está lá):** o escritor não troca o que é firme
  (o monte de um prédio, o poste de luz). O `/dd mobiliario` conta pela conta; a foto mostra o mundo.
- **Poste de luz faltando na calçada da rua:** a laje da calçada não é firme; a Estrada põe a sapata
  no lugar dela (07/10/2026). Se faltar de novo, conferir esse caminho. Carro batido sem o poste: a regra do PostesDeLuz
  mudou de um lado só (a Estrada e os carros perguntam a ela; o NoPosteTest confere).
- **O braço solto do poste, ou a cabeça (a luminária) sem tocar no braço:** a peça saiu reta onde devia ser a junta.
  A regra é uma só (`JuntasDoPoste.junta`); quem a chama é a Sinalizacao (`Sinalizacao.ligar`), o
  `PostesDeLuz.pecas` (a rua e a rotatória), o `PlantaDoAeroporto.pecas` (os mastros) e o Construcao. Peça nova com braço
  que não passa por um deles fica sem junta; escritor novo de poste: monte a grade dele na `ConferenciaDasJuntas` (dos testes). Modelo
  mexido: o JuntasDoPosteTest mede o vão (rode o lab/gera_mobiliario.py antes).
- **Mancha de outra textura numa peça do poste:** a UV saiu de 0 a 16 (o pedaço que passa do bloco); o
  lab/gera_mobiliario.py reprova, e o cano() volta a UV para dentro.
- **A faixa de pedestre some na rua:** ela só pinta um dos quatro asfaltos; o coberto de areia, o
  buraco e a borda esfarelada ficam sem tinta, e a faixa amarela da parada some na rua de meio bloco.
- **Uma metrópole SEM a queda mudou (um prédio, uma explosão, a sinalização), ou o ermo e a Frota mudaram:** o dado "tem queda"
  saiu de um canal comum, o passo 6 sorteou algo antes de saber se a cidade tem a queda, ou a extração do desenho cru mexeu num
  desenho. O QuedaNaMetropoleTest (`asOutrasDezenoveFicamIguais`) compara com o hash de antes, tirado no main antes da queda, e o
  QuedasTest, o FrotaSemAQuedaTest e o AvioesDeAntesTest do mod Carros, com o das 940 quedas do ermo, o da Frota e o dos aviões dos
  aeroportos e dos teco-tecos das pistas de terra.
- **O plano da queda mudou sem ninguém mexer nele (outra máquina, outra ordem de chunks):** um Math no lugar do StrictMath, ou uma
  iteração de HashMap decidindo. O QuedaNaMetropoleTest lê o fonte e fixa o hash de 500 planos.
- **Toda metrópole com a queda num mundo comum, ou nenhuma no mundo de teste:** a chave "todas" do mundo (o arquivo
  `devilsden_queda_na_metropole` dos dados do overworld, lido no `ServerWorldEvents.LOAD`). O Rodovias a lê uma vez, quando nasce, e
  marca o nascimento no arquivo; o `ligar` devolve false no mundo com a marca, no mundo já inicializado (o level.dat) e com o Rodovias
  vivo, e por isso a chave só liga no LOAD de um mundo novo, antes do primeiro chunk. "A chave não foi lida no LOAD do mundo" no log: o
  Rodovias nasceu sem o LOAD (o registro do evento no `DevilsDenRuinas` sumiu), e a chave ficou desligada.
- **A cidade da queda com o avião parado num parque sem nada no chão:** a regra do lote aberto (`LOTE_ABERTO`); o `aApiDoPlanoEInteira`
  confere S.
- **Uma explosão da cidade dentro do rasgo:** o filtro das explosões (o plano tira as que encostam na faixa ou no núcleo) não rodou.
- **A silhueta do avião com a deriva acima do telhado, ou esticada de raspão, havendo outro rasgo de frente:** a escolha voltou a ser o
  primeiro elegível (`SILHUETA_LEGIVEL`); o `aSilhuetaDoDono` confere que a silhueta tem a maior nota dos elegíveis.
- **O tonel da asa do avião longe do fogo, com o fogo à frente do nariz:** o centro do fogo voltou a ser sorteado sem a variante
  (`FOGO_ATRAS_DO_NARIZ`); o `oFogoAtrasDoNariz` pega.
- **A cauda presa no ar, num topo de paredes e aço, ou nenhuma presa:** o leito do plano (`Cauda.noLeito`) e o corte da parte b
  (`LEITO_DA_CAUDA`) desencontraram; o `CorteDaQuedaTest.oLeitoDaCaudaPresa` confere a laje plana e firme nas colunas do leito.
- **A peça meio bloco dentro da laje solta da beira do núcleo, ou a laje fora do plano:** a obra escreveu a laje onde o plano não diz
  (`ObrasDaQuedaTest.oTopoEUmSo`) ou o chão do mod Carros deixou de contá-la (o `oChaoDaParteC` do mod Carros).
- **A laje de asfalto rachado em cima da calçada esmagada, do concreto queimado ou do chão:** o `lajeSolta` voltou a pedir só a rua da
  marca (sem a faixa da pista e sem a marca queimada); o `ObrasDaQuedaTest.oTopoEUmSo` pega (o topo debaixo de toda laje é o asfalto
  rachado; a prova desliga a `Regra.LAJE_NA_PISTA`) e o `QuedaNaMetropoleTest.oLeitoEALajeDoPlano` confere a pista pelo Leito.
- **O leito da cauda presa como uma vala reta de paredes lisas:** a beira do leito voltou à faca (o retângulo inteiro descendo, sem o
  degrau que sobe para fora, a rampa de entulho e o aço para fora), ou a parede reta só foi empurrada para fora (o alcance da beira sem
  olhar o alto do corte, a rampa só no andar de baixo); o `CorteDaQuedaTest.oLeitoDaCaudaPresa` pega (os raios da borda do leito até 2
  além da beira com a parede de 1 andar ou mais, e os com a de 2 andares; a prova desliga a `RegraDoCorte.BEIRA_DO_LEITO`). A prévia
  `queda_leito_da_cauda_*` mostra o prédio de cima e em dois cortes.
- **O leito da cauda sem a regra, ou a presa sem leito:** o `cauda()` do plano voltou a devolver o leito com a `Regra.LEITO_DA_CAUDA`
  desligada (ou a presa sem ele com ela ligada); o `oLeitoEALajeDoPlano` pega.
- **A suíte das Ruínas para no meio, com o "Java heap space"** (o "Gradle Test Executor ... OutOfMemoryError"), e as classes de depois
  não rodam (as falhas delas ficam escondidas): o executor voltou ao padrão de 512 MB. O `mods/ruinas/build.gradle` dá a ele 1.536 MB
  desde a revisão do M4A2h-e (10/10/2026); o maior conjunto vivo, pelo log do coletor (o que sobra depois das coletas mistas do G1), é
  ~658 MB no TerraplenagemDoTerminalTest, ~590 no FerroviasTest, ~521 no QuedasDoMundoTest e ~492 no BeiraDaViaTest. Com 512 MB a suíte
  caía no TerraplenagemDoTerminalTest (no main de antes, 374 testes de 53 classes) e, com a caixa do roteiro no QuedaNaMetropoleTest, no
  BeiraDaViaTest (165 testes de 23 classes); com 1.536 MB, as 59 classes (431 testes). Cada classe que guarda os mundos solta no
  `@AfterAll`.
- **Um prédio dentro do presídio, ou o presídio colado na cidade** (16/10/2026): alguém novo nasce fora das cidades sem que o sítio do
  presídio o leia (o presídio é o nível 4: lê tudo o que está fora das cidades), ou uma folga do `Presidios` encolheu. O
  `PresidiosTest.oPlantasPertoEntregaOPresidioSozinhoNoLote` e o `asFolgasNuncaSaoVioladas` pegam; uma conta nova fora das cidades entra
  nos `Obstaculos` do `Presidios` (e na conferência do teste).
- **O presídio sem estrada**: todos os acessos candidatos cortam outro presídio (o `PresidiosDoMundo.lotesAEvitar`) e a planta fica com
  o acesso null; o `PresidiosTest.oAcessoEscolhidoNaoCortaOutroPresidioNemBaseNemDistrito` reprova.
- **A cidade com um presídio dentro de novo, ou a planta dela mudada**: o `HASH_DOS_PLANOS` do `QuedaNaMetropoleTest` e o
  `PresidiosTest.aCidadeVoltaAPlantaDeAntes` pegam (a planta da metrópole não lê o presídio).

## O que conferir antes de mexer

- **A distribuição:** as constantes de Povoados, o PovoadosTest e o mapa do `/dd povoados`.
- **A largura, as pontes e os postes:** as constantes de Estrada; a regra dos postes (o espaço, o lado,
  a coluna e os estados), em PostesDeLuz (o PostesDeLuzTest confere a regra e mede os que a laje recusa).
- **A subida máxima e a suavidade:** as constantes de Greide (o GreideTest confere).
- **O greide base e o final** (desde 07/10/2026): só o perfil do trilho lê o base (`alturaBase` e, desde 08/10/2026, a
  `montagem`); tudo o que constrói ou põe algo na rodovia lê o final (`altura`, com as cotas das passagens de nível e os trechos
  fixos). As constantes das cotas (`AJUSTE_NA_PASSAGEM`, `RAMPA_DA_PASSAGEM`, `ALCANCE_DA_RAMPA`, `NO_BLOCO`, `ENCOSTA`) são do
  trilho também, e a `Greide.Montagem` é a mesma conta para o trilho perguntar e para a rodovia fazer ([[10-a-ferrovia]], "A cota
  do trilho").
- **O estrago:** as constantes de Desgaste.
- **O material de cada bioma:** Piso e as tags piso_*. Um bioma novo com estrada entra na tag
  tem_estradas e numa piso_*; nenhum código muda.
- **O traçado das vilas:** as constantes de PlantaDaVila (MEIA_RUA, RECUO, PRACA) e o sorteio do
  quarteirão; confira pela planta (`/dd planta`) antes de gerar o mundo.
- **O desenho e o estrago dos prédios:** o Arquiteto (cada tipo tem a sua função; o estrago, o
  desabar e o entulho no fim) e os estados em PlantaDaVila e PlantaDaRuina. Confira pelas fotos do
  `/dd ir_predio` (por fora e por dentro).
- **O loot:** onde e quantos guardados, em Arquiteto (guardar, quantosGuardados, categoriaDoLoot); os
  itens, em lab/gera_loot.py (rode-o depois de mudar, e o LootTest confere as tabelas); o saqueado, em
  Construcao.SAQUEADO. Confira pelo `/dd baus` (quantos em volta), pelo `/dd loot` (o que sai) e pelas
  fotos (`/dd ir_bau` e `/dd abrir_bau`).
- **As metrópoles:** o traçado, as zonas, os quarteirões inteiros, o estrago, o encontro das rodovias
  e o chão aplainado ficam em PlantaDaMetropole (a Terraplenagem só aplica o chão); os desenhos da
  torre, do edifício, do estacionamento e do parque, em PrediosDaMetropole. Confira pela planta
  (`/dd planta` perto de uma metrópole: a rodovia aparece só até o encontro) e pelas fotos (roteiro
  m3c3-metropoles). Mudar a INCLINACAO muda o piso de todos os prédios da metrópole e o tanto de
  corte e aterro na borda.
- **A rotatória do centro:** as medidas (a ilha, o anel, a calçada, o meio lado da praça, PlantaDaMetropole.PRACA), as zonas,
  a altura e o plano de cada coluna em Rotatoria (a do canto em alturaDoCanto); os desenhos do centro em Monumentos (as chances de cada tipo em CHANCES); a
  escrita em ObrasDaRotatoria; as placas e as faixas das bocas em Sinalizacao.rotatoria; os carros em NaRotatoria (o mod
  Carros). Mudar o PRACA muda os quarteirões perto do centro (o aparado), a margem dos lotes, a dos carros e a do mobiliário, e
  o lugar da escada do metrô da praça. Confira pelo RotatoriaTest, pelas prévias (PreviaDaRotatoriaTest: a planta de cima e as
  fachadas dos centros, na pasta da variável DEVILSDEN_PREVIAS) e pelas fotos (`/dd metropole ir`, num mundo novo).
- **O mobiliário das ruas:** onde e quanto, em Sinalizacao (as chances estão no código, comentadas, e o
  SinalizacaoTest mede); a PARE com ou sem a palavra, em Sinalizacao.PARE_COM_PALAVRA (o bloco de cada
  placa sai de Sinalizacao.blocoDaPlaca, e o Mobiliario o busca pelo nome); o grau da ferrugem das placas,
  em Sinalizacao.grauDaFerrugem (o PlacasTest mede); os blocos, em BlocosRuinas e no pacote bloco; os
  JSON, no lab/gera_mobiliario.py (rode-o, e ele confere, também se cada textura citada existe); as
  texturas, na seção do mobiliário do lab/gera_texturas.py (a ferrugem das placas em _enferrujar: a
  cobertura de cada grau e o número de escorridos). Confira pelo `/dd mobiliario`, pelo `/dd placas` e
  pelas fotos (roteiros m4a-ruas e m4a-placas), num mundo novo.
- **As juntas do poste:** a regra, em JuntasDoPoste (a ordem da Forma é a do PecaDoPoste.Forma: acrescente no
  fim; a rotatória, o metrô e a passagem guardam a forma pelo ordinal no plano); as peças quebradas, na Sinalizacao (o
  poste do semáforo), no PostesDeLuz.pecas (a rua e a rotatória), no PlantaDoAeroporto.pecas, no PlanoDoMetro.totem, na
  SinalizacaoDaPassagem (o mastro sem o topo) e, nos lotes, no
  Estabelecimentos.postePartido (o TOCO_DO_POSTE do desenho); os modelos, no
  lab/gera_mobiliario.py (as medidas que o JuntasDoPosteTest confere estão no comentário de lá). Confira pela
  prévia (lab/previa_blocos.py), pelo teste e pela vitrine (`/dd postes N`).
- **A queda de avião dentro da metrópole:** os números em QuedaNaMetropole (a chance é do dono; o resto é proposta, comentada com a
  fonte do estudo); a silhueta de cada família na FaixaDoAviao (as medidas dos modelos do Carros: mudou o modelo, muda a tabela); um
  sorteio novo só num canal da faixa da parte dele (a tabela `CANAIS`). Qualquer mudança na conta muda o hash dos 500 planos do
  QuedaNaMetropoleTest: o número novo vai no teste, com o porquê. Confira pelas medidas do teste (as linhas [medida]), pela prévia
  (PreviaDaQuedaNaMetropoleTest, na pasta da variável DEVILSDEN_PREVIAS) e pelo `/dd metropole quedas` ([[05-ferramentas-de-teste]]).
- **Os estabelecimentos:** os desenhos, o estilo, os andares, os lotes e o sorteio dos soltos ficam em
  Estabelecimentos; o lugar, em PlantaDaVila.estabelecimentos, PlantaDaRodovia e PlantaDaRuina.SOLTO.
  Confira pela lista (`/dd estabelecimentos`, que conta também por que os candidatos a posto ficaram
  fora) e pelas fotos (`/dd ir_predio TIPO 0 quina ...`).

Vizinhos: [[00-mapa]] · [[06-o-chao-do-mundo]] · [[07-a-atmosfera]] · [[09-os-carros]] · [[10-a-ferrovia]] · [[05-ferramentas-de-teste]] · [[04-os-mods-do-pack]] · [[23-o-som]] (o material e o som dos blocos das Ruínas, a S0)   Origem: [[ambientacao-e-a-base]] · [[arte-texturas-e-modelos]]

> **A reverificação da J2 (28/11/2026):** a regra da 1R também nas vagas a mais (a vila não repete o kit completo de uma vizinha de
> prioridade maior), a planta da vila igual ao planejado; a 1ª visita custa mais na metrópole maior: 11,5 → 14,5 s (+26%) na 2ª rodada, que bate com a conta da planta da metrópole no teste (+35%, de 218 para 295 ms; com o gancho da fachada, de 159 para 313 ms) e com a sonda da reverificação; a 1ª rodada (12,9 → 11,9 s) teve a máquina dividida com as outras frentes; a vila aparada pode ficar MENOR que no mapa de antes: até 0,53 da área (10 das 23 aparadas nos 5 sais da reverificação; no sal do teste, o disco 84 contra o sorteado 106, com 33 prédios contra 59); é ~1 vila em 1,3 milhão (a colada numa metrópole). ⚑ Vai ao dono com o padrão: a vila aparada, sem sobreposição e sem sumir; as 7 entradas a mais da metrópole entram antes
> do metrô e tiram 4 estações e 16 acessos em 150 metrópoles (a lista da J2, §9).
