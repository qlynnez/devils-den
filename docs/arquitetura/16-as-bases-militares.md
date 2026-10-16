---
title: As bases militares e os bloqueios militares das rodovias (a 1ª rodada): o sítio, a planta, os desenhos, as obras no chunk, os bloqueios e os veículos
atualizado: 16/10/2026
cobre: o pacote militar do mod Ruínas (Bases, BasesDoMundo, PlantaDaBase, DesenhosDaBase, BloqueiosMilitares, ObrasDaBase), o bloco BlocosMilitares (os sacos de areia, lab/gera_militar.py), os materiais novos do pacote industria (Material), os ganchos no Estrada.place, no DevilsDenRuinas (o terreno reservado) e no Rodovias (o vulcoes), o NaBase e a reserva da Frota no mod Carros, o IrNaBase do devilsden_dev, os testes BasesTest, BloqueiosMilitaresTest, PlantaDaBaseTest, PreviaDaBaseTest, NaBaseTest e MilitaresSemSobreposicaoTest, e o roteiro militares-bases.txt
---

# As bases militares e os bloqueios militares (a 1ª rodada, 16/10/2026)

## O que é

O pedido do dono (08/10/2026, [[../design/01-capitulo-1-ambientacao]]): "Bases militares e os veículos associados: jeeps,
helicópteros, aviões militares e caminhões militares. Essas aparições de bloqueios militares devem ser bem menos frequentes que as da
polícia nas cidades e as vamos incluir nas rodovias em pontos específicos." Em 15/10/2026 ele autorizou fazer em sequência, como base
para revisar, a velocidade acima da perfeição. Os veículos já existiam ([[09-os-carros]], "Os veículos militares": a API `Militares`);
esta rodada fez as BASES e os BLOQUEIOS. O plano é o `docs/design/estudos/expansao/militares.md`; os números e as formas daqui são
**proposta do agente**.

## Onde fica a base (Bases, a conta pura)

- QUEM TEM: a **metrópole**, pelo dado da semente dela com o sal próprio (`Bases.CHANCE`, 30%); uma parte não acha lugar. O PORTE: o
  **posto** (50%), o **batalhão** (35%) e a **base aérea** (15%, só nas metrópoles de raio 465 ou mais; nas outras, o batalhão). Os
  núcleos: o posto 76 × 80, o batalhão 120 × 96, a base aérea 196 × 128 (o comprimento da portaria para o fundo, a largura de través).
  **Medido (16/10/2026, `BasesTest`, os mundos de teste 11 e 22 da indústria, com o `Rodovias` inteiro):** 34 de 247 metrópoles com base
  (13,8%; o plano pedia ~15%), 20 postos, 11 batalhões e 3 bases aéreas.
- ONDE: a raio + folga do centro (as folgas 150, 230, 330 e 450 a partir da sorteada), num dos 16 rumos a partir do giro, o núcleo
  alinhado ao mundo e a PORTARIA na ponta de perto da cidade. O primeiro candidato que passa: longe dos vulcões (640), das outras
  cidades (raio + 140; o Voronoi com 20), das rodovias (48), dos trilhos (80) e das reservas da ferrovia (64), das ruínas (raio + 36), dos
  aeroportos (160 do alcance, 64 do acesso), das pistas de terra (64), das quedas (56), dos **distritos industriais** (48 do alcance) e
  dos postos das rodovias (32), com o ACESSO livre (a reta da portaria até a beira da rodovia mais perto, de 56 a 260 blocos, longe dos
  trilhos, das outras rodovias, das cidades e das ruínas, fora dos aeroportos, das pistas, das quedas e dos distritos) e o chão cru com
  no máximo 16 de desnível na grade de 24 (H é a mediana). **Medido:** o acesso escolhido de 188 blocos em média; o que mais recusa é o
  acesso (1.310 de 2.241 candidatos nos dois mundos).
- A ORDEM DE LEITURA (o nível 3): o sítio lê os povoados, a ferrovia, os aeroportos, as caixas das pistas de terra, das quedas, dos
  distritos industriais e dos postos, e o chão cru. **Ninguém lê as bases** (só as obras do chunk, os veículos, o terreno reservado, os
  bloqueios das entradas e o dev). Os sorteios: o sal `SAL_BASE`, os canais 1750 a 1763 (`Bases.CANAIS`).
- Desde 17/10/2026, os PRESÍDIOS fora das cidades (o nível 4) leem as bases e os bloqueios militares: o núcleo do presídio fica a 48 do
  alcance de uma base, e a junção do acesso dele, a 16 da caixa de um bloqueio militar ([[08-cidades-e-estradas]], "O presídio fora da
  cidade"). As bases não leem os presídios: nada daqui muda.
- ⚠ Achado na revisão do presídio (17/10/2026), NÃO consertado aqui: o `BasesDoMundo.trechoDaJuncao` acha o trecho da junção pelo
  `(long)` da semente guardada no `double[]` do acesso, que perde os bits de baixo
  ([[../aprendizados/a-semente-no-double-perde-os-bits]]): o trecho quase nunca é achado, e a altura da junção do acesso da base cai no
  plano B, o chão cru (e não o greide da rodovia). O conserto muda as bases de propósito (com as provas delas): fica para a rodada delas.
  O mesmo no `IndustriasDoMundo` ([[15-a-industria]]).

## A planta e os desenhos (PlantaDaBase, DesenhosDaBase)

- `PlantaDaBase` (uma por base, guardada no `BasesDoMundo`): a OBRA do núcleo inteiro (a `Obra` e a `Colocada` do pacote industria,
  com a frente para a portaria), o acesso escolhido (o primeiro candidato que não passa num posto nem na mistura de outra base), a
  altura da junção, o estado (de 0,3 a 0,9), os veículos e os marcos no mundo, o BLOQUEIO do acesso e o que cada coluna é
  (`PlantaDaBase.Chao`: o núcleo em H, o acesso de 7 de asfalto, o talude dele de 6, a mistura de 16).
- `DesenhosDaBase` desenha o núcleo inteiro (u de través, v da portaria para o fundo, a rua da portaria no meio):
  - em toda base: a **cerca dupla** (dois alambrados nos mourões, a 1 e a 4 da borda, a CONCERTINA em cima e rolos dela no chão entre os
    dois; os rasgos pelo estado), a **portaria** (a cancela de tubo, caída às vezes; o portão de uma folha só; as duas guaritas com o
    holofote apagado; os sacos de areia na frente delas e em chicana na rua; o mastro sem bandeira), a **rua** da portaria, as **torres
    de vigia** nos cantos (1 no posto, 2 no batalhão, 2 a 3 na base aérea; a viga, a treliça, o piso de grade, a cabine de tábuas, o
    teto de chapa, a escada de mão e o holofote; às vezes caída, deitada no chão), o **pátio das viaturas** (o asfalto com as vagas
    pintadas; os jipes, os caminhões e os blindados atravessados para a rua, 25% das vagas vazias, o chão queimado debaixo do
    destruído), os **alojamentos** de 2 andares (1 a 2, 2 a 4, 3 a 5), o **paiol** (o bunker de concreto com a porta de aço, o entulho
    em rampa nos lados, os sacos de areia na frente) e as **casamatas** de sacos de areia (2, 3 ou 4);
  - no batalhão e na base aérea: o **hangar** (o galpão de frente aberta, o pátio de asfalto na frente, um veículo dentro e às vezes um
    jipe na porta), o **heliponto** de 17 × 17 (a borda amarela e o H branco, o anel de cascalho do rotor; o helicóptero em 75%), o
    **refeitório** e os **tanques** de combustível deitados nos berços (vazios);
  - na base aérea: a **pista** de placas de concreto (18 de largura, as faixas brancas da cabeceira, o eixo tracejado) e o **pátio das
    aeronaves** com o avião de **transporte** (o curto ou o longo) e o **caça** na cabeceira em 60%.
  - O ESTRAGO: um prédio **bombardeado** (a cratera no alojamento ou no refeitório, o entulho em volta, fora da rua, o chão queimado;
    em 30% a 60% das bases, mais no estado ruim), a torre caída, os rasgos da cerca. Depois, o suporte da `Obra` (nada voando).
  - Os materiais novos (no fim do `Material` da indústria: o código das obras de antes não muda): `SACOS_DE_AREIA`, `CONCERTINA`,
    `HOLOFOTE`, `BARREIRA`, `PINTURA_BRANCA`, `PLACA_DE_CONCRETO`, `CHAO_QUEIMADO`. Sem água, sem fogo, sem palavra, sem insígnia: a
    letra do heliponto é a única (como a do hospital).
- **Medido (`PlantaDaBaseTest`, 60 desenhos de cada porte):** nada voando nos 180; as partes nunca se sobrepõem e cabem na cerca de
  dentro; o pátio em 60 de 60, o heliponto e o hangar sempre no batalhão e na base aérea, a pista só na base aérea; a rua da portaria
  sempre passa (2 colunas livres no mínimo); 1.884 veículos pedidos (728 jipes, 636 caminhões, 223 blindados, 205 helicópteros, 60
  transportes, 32 caças), todos no chão livre.

## Os bloqueios militares (BloqueiosMilitares)

- **Os pontos específicos:** (1) na **entrada das metrópoles**: na rodovia que chega, de 80 a 220 blocos antes da borda, em
  `CHANCE_NA_ENTRADA` (42%) das pontas sorteadas (o sorteio próprio, o sal `BloqueiosMilitares.SAL`, os canais 1790 a 1792); (2) no
  **acesso de cada base**, sempre, na estrada dela, a ~26 da junção com a rodovia. O bloqueio na cabeceira das pontes ficou no corte.
- **O que tem:** a linha de CONCERTINA atravessada antes, as BARREIRAS de concreto em chicana (uma de cada lado, desencontradas), o
  CAMINHÃO militar atravessado, o JIPE de lado (85%) e o BLINDADO (40%), os ninhos de SACOS DE AREIA nos dois acostamentos (2 de altura,
  as pontas dobradas, o holofote apagado num deles) e a FILA de carros civis parados antes, na mão de quem chegava (de 3 a 8 na rodovia,
  0 ou 1 no acesso da base).
- **Onde não:** num trecho destruído (só o miolo: o carro da fila que cair num pedaço destruído fica sem), na ponte ou no corte fundo (o
  greide a mais de 3 do chão cru), a menos de 30 de outra rodovia (a junção), a 36 de um trilho, a 24 de um posto, numa reserva da
  sinalização da rodovia, a menos de raio + 40 de uma cidade, nem a 16 do alcance das pistas de terra, das quedas, dos distritos, das
  bases e dos aeroportos, nem do acesso de um aeroporto (os acessos deles chegam na rodovia ou correm ao lado dela; o do aeroporto entrou
  na revisão de 16/10/2026).
- **"Bem menos frequentes" (medido, `BloqueiosMilitaresTest`, os mundos 11 e 22):** 128 nas entradas (de 229 pedidos) e 34 nos acessos
  das bases = 162; a polícia esperada nos dois mundos pela regra dela (1 + raio / 150 por metrópole e o do presídio, com os 94% medidos
  no `BloqueiosTest`, e 17,5% das vilas) é ~1.402: **1 militar para cada 8,7 policiais** (a meta do plano, ~1 para 8). As recusas: a ponte
  ou o corte 450, o destruído 264, o acesso de outro 101, o posto 68, a sinalização 10.
- **No mundo:** as peças são escritas no fim do `Estrada.place` (`ObrasDaBase.pecas`, depois do mobiliário: a rodovia já está
  pronta), cada uma no chão firme da própria coluna (descendo pelas folhas e troncos de uma árvore da beira). As reservas ({estação de, até, lado de, até}) vão para a Frota da rodovia
  (`BasesDoMundo.reservas`, somadas às dos bloqueios policiais no `Frota.daEstrada`): o carro sorteado ali é descartado (o sorteio não
  muda); a reserva vai de través até a meia pista + 4,1, cobrindo os ninhos de sacos de areia dos acostamentos (a revisão de 16/10/2026:
  o Estacionar não apaga os sacos, e o carro largado na beira ficaria atravessado neles). Os veículos são do mod Carros (`NaBase`).

## Os veículos (NaBase, no mod Carros)

Os da base pela `Militares.montar` (a pintura pela semente da base: os da mesma base combinam), o transporte pela `Militares.transporte`;
os do bloqueio na rodovia pela pose da Frota (`Frota.naPista`: o chão e a inclinação da pista) e, se militar, refeitos por cima com o
estado dele; os da fila, os carros comuns (o hatch, o sedã, a picape, a van, o caminhão baú); no acesso da base, o civil pelo
`NaIndustria.deServico`. Um veículo que encostaria num anterior do mesmo lugar (a Pegada) fica sem; o carro da fila que encostaria no da
frente (o caminhão baú tem 9,5 blocos e a fila anda de 7 em 7) vira um hatch no mesmo lugar (a revisão de 16/10/2026: antes, ~13% dos
veículos dos bloqueios se perdiam assim). Posto pelo gancho `Estrada.DEPOIS`,
depois dos de antes, só onde está livre. **Medido (`NaBaseTest`, o mundo 11 do `ComposicoesTest`):** 179 de 179 veículos das 26 bases
montados (nenhuma base aérea nesse mundo), nenhum par na mesma coluna; nos 85 bloqueios das entradas, 200 militares e 395 civis postos de
685 pedidos (87%) na 1ª rodada, 200 militares e 426 civis (91%) depois da revisão; 1.685 carros da Frota nas rodovias deles e nenhum em cima de um bloqueio.
**Medido (`MilitaresSemSobreposicaoTest`, a revisão de 16/10/2026, os mundos 11 e 22 do `ComposicoesTest`):** nas 54 bases e nos 213
bloqueios, nenhum veículo com a lataria num bloco sólido da obra ou numa peça do bloqueio (fora a barreira, que o Estacionar troca);
nenhum par de bloqueios encostado; nenhuma peça no alcance ou no acesso de um aeroporto; e o transporte de 4 bases aéreas (40 seções),
procurado mais longe, sem seção em cima de algo nem fora do núcleo.

## A prova de que o resto fica igual

- `BasesTest.oRestoSaiIgualComOuSemAsBases`: os aeroportos, as pistas de terra, as quedas, os distritos industriais, os postos das
  rodovias e os bloqueios policiais de 6 metrópoles de um mundo saem iguais (328 linhas do retrato desde a revisão de 16/10/2026; eram 172)
  com as bases e os bloqueios militares calculados antes e sem eles: ninguém lê as bases.
- `BasesTest.oChaoSoMexeNoAlcanceLongeDasCidades`: fora do alcance, o chão é o natural (o `alvo` devolve o natural); dentro, nenhuma
  coluna mexida a menos de raio + 10 de uma cidade (72.935 colunas conferidas, de 2 em 2).
- `NaBaseTest`: as rodovias sem bloqueio militar não recebem reserva nenhuma (190 no mundo 11): a Frota delas é a de antes; e o
  `FrotaSemAQuedaTest` (os hashes de antes e do M4A3) continua passando.
- O que mudou de propósito fora das bases: a Frota das rodovias com bloqueio (os carros em cima da reserva saem) e o terreno reservado (a
  cratera e o espinho da Terra não nascem no alcance de uma base).

## Os ganchos

As linhas nos arquivos centrais: o `Estrada.place` (o chão e a obra das bases depois dos distritos; as peças dos bloqueios depois do
mobiliário), o `DevilsDenRuinas` (o bloco e o terreno reservado), o `Rodovias` (o acessor `vulcoes` e o `bases`: o `BasesDoMundo` fica guardado no
próprio Rodovias, e não num mapa estático que o prenderia na memória), a `Frota.daEstrada` (a reserva), o `DevilsDenCarros` (o `NaBase`) e o `DevilsDenDev` (o `IrNaBase`). O pacote industria
ganhou os materiais novos e tornou públicos uns ajudantes (o `Desenhos.predioSimples`, o `galpaoSimples`, o `Industrias.pesado`...),
sem mudar o que eles fazem.

## O bloco novo

Os **sacos de areia** (`BlocosMilitares.SACOS_DE_AREIA`, a `PecaVirada`: a parede de três fiadas desencontradas ao longo de x quando a
frente é o norte), a textura da lona e o modelo saem do `lab/gera_militar.py`.

## Os testes, as prévias e o roteiro

- `BasesTest`, `BloqueiosMilitaresTest`, `PlantaDaBaseTest` (Ruínas), `NaBaseTest` e `MilitaresSemSobreposicaoTest` (Carros): os
  números acima.
- `PreviaDaBaseTest`: as prévias de cima sem o jogo (uma base de cada porte, o bloqueio do acesso de cada uma e dois das entradas), na
  pasta da variável DEVILSDEN_PREVIAS. Algumas, em `docs/design/fotos/militares/` (16/10/2026).
- `/dd base ir CENA INDICE VISTA DIST ALT`, `/dd base contar RAIO NOME`, `/dd bloqueio_militar ir INDICE VISTA DIST ALT` e
  `/dd bloqueio_militar contar RAIO NOME` (o `IrNaBase`, em [[05-ferramentas-de-teste]]).
- O roteiro `mods/dev/roteiros/militares-bases.txt`, num mundo NOVO (teste_militares): ainda não rodado (nada fotografado no jogo).

## O que ficou fraco (para a revisão do dono)

- Visto só nas prévias da conta: nenhuma foto no jogo ainda.
- A arrumação das partes é a primeira que cabe (com o começo sorteado): a base não tem ruas internas além da da portaria e às vezes fica
  com pátio vazio demais; o refeitório não coube em ~30% dos batalhões.
- O hangar usa o galpão da indústria (o telhado de telha): o de chapa curva fica para os blocos novos.
- O transporte e o caça só nas bases aéreas: o `NaBaseTest` não teve nenhuma; o `MilitaresSemSobreposicaoTest` confere 4, procuradas
  mais longe (só a lataria contra a obra; o jogo, nada).
- O bloqueio na rodovia diagonal desenha os sacos de areia em escada (as peças vão coluna a coluna).
- Fora desta rodada (o plano, "6. O tamanho e o corte"): o loot "militar" do paiol, o ouriço, a trincheira, o bloqueio na cabeceira das
  pontes e o muro de concreto do batalhão (todos com a cerca dupla de alambrado).

Vizinhos: [[08-cidades-e-estradas]] · [[09-os-carros]] · [[15-a-industria]] · [[00-mapa]]
