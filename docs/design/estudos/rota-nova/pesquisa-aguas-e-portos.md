# Pesquisa "águas e portos" (14/11/2026)

Escopo: leitos secos de rios, lagos e oceanos; barcos e navios encalhados; portos, terminais de contêiner, guindastes, cais, farol, quebra-mar, marina; mercados de peixe; decorações que o fundo seco abre.

Convenções: 1 bloco = 1 m; mundo de -64 a 320; peça com 16 px por bloco. Tudo o que é ideia minha vem marcado PROPOSTA. Número sem URL é "sem fonte" (conhecimento geral, a conferir). Regras do dono respeitadas: sem água, sem fogo nem lava, nada flutuando, nada de marca real, nada com cara de padrão, tudo envelhecido ~200 anos, animações por último, lore intocável.

Nota sobre a web: as buscas funcionaram. A busca sobre canais secos de rio (arroyo, wadi) não devolveu nada útil, e a de farol não foi feita (altura de farol é "sem fonte"). A ficha do porto de Santos em PDF não pôde ser lida (PDF comprimido), então os dados de Santos vêm só das notícias abaixo.

---

## 1. O mundo seco: como escalar as profundidades

### 1.1 Referência real
- A quebra da plataforma continental fica em torno de 120 a 135 m de profundidade, com ~130 m como valor mais comum; a plataforma é rasa e plana (https://pressbooks.ccconline.org/introduction-to-oceanography/chapter/1-2-continental-margins/ e https://courses.ems.psu.edu/earth107/book/export/html/557).
- O talude começa na quebra e é bem mais íngreme: inclinação média ~4 graus, com trechos de até 20 graus; a base fica entre 1,5 e 5 km de profundidade conforme a fonte (mesmas fontes).
- A planície abissal fica em ~4.000 a 6.000 m (mesmas fontes; as fontes divergem, tratar como faixa).
- Fundo de lago seco (playa): lama argilosa racha em polígonos; sal cristaliza nas rachaduras e forma cristas poligonais; areia se junta em canais e fendas (https://www.britannica.com/science/playa e https://nbviewer.org/github/JanaLasser/salt-polygons-are-caused-by-convection/blob/master/salt_polygons_are_caused_by_convection.ipynb). Rachaduras gigantes de seca prolongada chegam a ~90 m de diâmetro (resumo do Science News achado na busca: https://www.sciencenews.org/?p=3123029).
- Referência visual de "mar que secou": o mar de Aral, com cemitério de navios em Moynaq, cascos enferrujados, hélices meio enterradas na areia, giz e grafite nos cascos, margem a ~150 km (https://www.wheresidewalksend.com/moynaq-rusting-ships-aral-sea/ e https://www.remotelands.com/travelogues/moynaq-desert-ships-on-the-forgotten-aral-sea/). Fontes de turismo, não científicas.

### 1.2 Tradução para 1.20.1 (PROPOSTA)
Escalar profundidade real 1:1 não cabe: 130 m de plataforma já passariam o piso do mundo. O mundo tem 384 blocos de altura útil; o nível do antigo mar fica em Y 63 (o padrão do jogo; confirmar com o código do mundo). Proposta de perfil vertical comprimido (só na profundidade; navios, guindastes e prédios ficam em escala 1:1):

| zona | profundidade real (fonte) | proposta em blocos abaixo do antigo nível do mar | Y aproximado |
|---|---|---|---|
| praia seca e baixio | 0 a poucos m | 0 a 4 | 63 a 59 |
| plataforma continental (larga, quase plana, 1 a 2 graus) | até ~130 m | 4 a 24 | 59 a 39 |
| quebra da plataforma | ~130 m | ~24 | ~39 |
| talude (mais íngreme, com cânions) | 130 m a alguns km | 24 a 70 | 39 a -7 |
| planície abissal | 4 a 6 km | ~70 a 80 | ~-7 a -17 |
| fossas e cânions no fundo | mais fundo | até ~100 | até ~-37 |

Isso deixa ~27 blocos de rocha até o bedrock (-64) para o piso nunca ficar fino. Largura horizontal: a plataforma real tem dezenas de km; no jogo, PROPOSTA de 300 a 800 blocos de largura (para o jogador atravessar o fundo seco em alguns minutos e ver o porto de longe, a céu aberto), talude com 150 a 300 blocos, planície abissal ampla e quase plana, com o resto do "oceano" pela conta do dono (qual a fração de mundo é mar: pergunta 1).

Efeito de escala que o jogador sente: um navio porta-contêiner de 366 m (item 3) em escala 1:1 é o maior objeto do pack e cabe só em oceano grande; PROPOSTA manter a escala 1:1 nos navios grandes por serem poucos e impressionantes (como o dono pediu "grotescamente maior" para o aeroporto), mas ter a opção de navios médios para cidades portuárias comuns.

### 1.3 Leitos de rios e riachos secos (PROPOSTA de conteúdo; formas e objetos sem fonte)
- Forma: canal com 3 a 12 blocos de largura em riachos, 15 a 60 em rios grandes; margem ("barranca") de 2 a 6 blocos de desnível; meandros com a parte de fora escavada (barranco alto) e a de dentro com banco de areia; trechos entrelaçados nos rios largos.
- Materiais: areia, cascalho, argila rachada em polígonos, pedras roladas nos trechos de montanha, crosta branca de sal onde a água era parada. Na floresta/ruína, galhos e troncos secos caídos no leito.
- Lixo no fundo (decoração comum de cidade, reaproveitada): pneus, carrinhos de supermercado, carcaças de carro, geladeiras, bicicletas, sacos rasgados, canos, caixas (já com a deterioração pedida em 14/11/2026), ossos de animais (sem mob comum, só osso).
- Pontes por cima: já existem pontes de rodovia no pack (conferir no 00-mapa); o desafio é o vão sob elas passar a ter o leito seco com o lixo e o grafite nos pilares. Pontes antigas de arco e de ferro, com tabuleiro caído em parte. Passarelas e canos de esgoto desembocando no ar da margem (apoiados na parede da galeria, nunca soltos).
- Variações para fugir do padrão: rio de leito de areia limpa; de lama rachada; de pedras; de lixo denso perto de cidade; com bancos de areia com vegetação seca; com "poças" de lama escura sem água (PROPOSTA: apenas o chão escuro, sem líquido).
- Raridade: o rio/riacho vem do mapa; os objetos do leito em chance baixa por trecho (PROPOSTA 1 objeto a cada 20 a 40 blocos de leito).

### 1.4 Lagos secos
- Bacia em forma de prato: borda com anel de "terraços" (as antigas linhas d'água em degraus de 1 a 3 blocos), centro de lama rachada, borda de sal branco. Playa real: polígonos e cristas de sal (fonte no item 1.1).
- Estruturas que o lago seco abre (todas sem fonte, PROPOSTA):
  - píer de madeira que agora termina no ar: as tábuas acabam num ponto sobre a lama, sobre pilares que chegam ao chão (nada flutua; o píer é sempre sustentado por estacas até o fundo);
  - pedalinhos de cisne encalhados (comuns em lago de parque; branco amarelado, rachado, com a cabeça do cisne quebrada ou caída), 2 a 3 m;
  - barco a remo virado, bote de pesca com o motor de popa, bóias, boias de corda, rede de pesca seca;
  - casas de beira de lago: palafitas (as estacas ficam longas e secas, a casa em cima ainda de pé ou desabada), casa de barcos com porta para a bacia, quiosque-bar;
  - barragens de lago artificial e um pequeno vertedouro seco (liga com o item de hidrelétricas, que é de outro pesquisador);
  - esculturas e cabines de fundo de parque, pista de caminhada que desce para o leito.
- Raridade: lago seco vem do mapa; pedalinho em ~30% dos lagos com cidade perto (PROPOSTA); píer em ~40% dos lagos grandes.

### 1.5 Mares e oceanos secos
Feições do fundo (todas PROPOSTA de ambientação; feições reais por oceanografia básica):
- Plataforma: areia clara, ondulações (marcas de ondas, "ripples") de 1 bloco, trechos de cascalho de concha, algas secas enrijecidas, recifes mortos.
- Recifes de coral mortos: formas ramificadas e em cabeça, cor bege, branca e cinza, esqueletos quebrados, com buracos; em escala de blocos grandes (3 a 20 blocos). Nada de cor viva (o recife morreu e secou).
- Conchas: caracóis, mariscos e ostras em campo; bancos de concha em camadas (decoração pequena, `chance` alta, mas variável).
- Sal: crosta branca em manchas e em polígonos; "campos de sal" onde o mar evaporou; pilares de sal nos pontos mais fundos (formas de 2 a 8 blocos).
- Cânions submarinos e talude: cortes de 20 a 60 blocos de profundidade e 10 a 80 de largura, com paredes em camadas de sedimento e blocos de rocha caídos.
- Planície abissal: lama escura cinza, quase plana, com ossos de grandes animais marinhos (baleia: costelas de 10 a 20 blocos, crânio; ver nota sobre "mobs"), formações de nódulos escuros e fendas.
- Naufrágios expostos: ver itens 3 e 4; cemitério de navios do mar de Aral como referência (item 1.1).
- Ossadas de animais marinhos: ok, são decoração (não são mobs); conferir com o dono se o osso de baleia entra (pergunta 5).
- O que não pode: água, gelo derretendo, nada brilhando de bioluminescência viva (sem mob e sem "vida"); coral colorido do jogo (corais do jogo são vivos e precisam de água; usar blocos próprios, secos e mortos). Alerta: os biomas de oceano do jogo geram água e corais vanilla; a geração do dono precisa trocá-los (alerta 1).

### 1.6 Escala de raridade do relevo submarino (PROPOSTA)
Cânion a cada ~1 a 2 km de talude; recife morto em ~25% da plataforma; naufrágio pequeno a cada ~400 blocos de plataforma; naufrágio grande (cargueiro) a cada ~2 a 4 km, com no máximo um por região para continuar raro.

---

## 2. Embarcações pequenas e médias (fundo seco, lago, porto)

Medidas "sem fonte", exceto onde há URL. Todos já "mortos": casco ferrugem/ rachado/ tinta descascada, vidro quebrado, nada de vela inteira.

| elemento | como é na vida real | depois de 200 anos, seco | em blocos (PROPOSTA) | exclusivo? | raridade |
|---|---|---|---|---|---|
| jet ski | 3 a 3,5 m x 1,2 m, casco de fibra, assento, guidão, 1 a 3 lugares | fibra desbotada e rachada, assento aberto, cor lavada | 3x1x1; deitado de lado ou em pé preso na areia | exclusivo das águas (marina, praia, lago); não se reaproveita em cidade | média, em marinas e lagos |
| lancha | 6 a 12 m, casco branco, cabine, motor de popa ou central, para-brisa | casco rachado, para-brisa quebrado, cabine aberta, motor enferrujado | 7 a 12 de comprimento, 3 a 4 de altura | exclusivo | média |
| barco a remo e bote | 3 a 5 m, madeira ou alumínio | madeira podre, alumínio amassado | 4x1x1 | exclusivo | alta, é comum |
| barco de pesca (pesqueiro) | 10 a 25 m, casco de aço ou madeira, cabine à frente, guincho e rede atrás, mastro com antena | casco corroído em placas, rede podre, mastro tombado | 12 a 25 de comprimento | exclusivo; ligado ao mercado de peixe | média |
| rebocador | 20 a 35 m, casco curto e largo, chaminé alta, defensas de pneu no bordo | pneus das defensas ainda, casco enferrujado | 25 a 35 | exclusivo do porto | média-baixa |
| veleiro | 8 a 20 m, casco e mastro | mastro quebrado, velas em trapos | 10 a 20 | exclusivo da marina | média |
| pedalinho de cisne | ver item 1.4 | | 2 a 3 | exclusivo do lago | média |
| barco de passeio / balsa | 15 a 40 m, deck aberto, rampa para carros | rampa caída, deck rachado | 20 a 40 | exclusivo; também da travessia de rio | baixa |

Tradução para o jogo: casco em camadas de blocos (quilha, costelas, chapas), nunca um bloco liso; a parte debaixo do casco se apoia no leito por escoras de madeira ou "berço" de areia (nada flutuando: o barco ou está deitado no leito ou apoiado em cavaletes de estaleiro). Variações: de pé, tombado para um bordo (30 a 60 graus), virado de quilha para cima, quebrado ao meio, afundado até a linha d'água (meio enterrado na areia), com a hélice exposta.

---

## 3. Navios grandes (porta-contêiner, petroleiro, graneleiro) encalhados

### 3.1 Medidas reais
- Porta-contêiner Panamax: ~294 m x ~32,3 m, calado ~12 m (https://Www.Wikipedia.org/wiki/Panamax).
- Neopanamax: até ~366 m, boca de 49 a 51 m (as fontes divergem), calado ~15,2 m (https://www.marineinsight.com/the-ultimate-guide-to-ship-sizes/ e a mesma da Panamax).
- Ultra Large (ULCV): ~390 a 400 m, boca ~58 a 61,5 m, calado ~15,5 a 17 m (https://www.marineinsight.com/the-ultimate-guide-to-ship-sizes/ e https://www.dhl.com/gb-en/home/our-divisions/global-forwarding/forwarding-insights/cargo-vessel-types-dimensions.html).
- Petroleiro VLCC: ~330 a 333 m x 60 m, calado ~22,6 m (https://www.kotc.com.kw/FleetDev/Pages/KnowledgeCentre.aspx; fonte fraca para o calado).
- Graneleiro Capesize: ~290 m x 45 m, calado ~17,5 m (fonte fraca, de cartões de estudo: https://api.brainscape.com/flashcards/ship-sizes-6855614/packs/10910273).
- Altura da quilha ao convés principal e da superestrutura: sem fonte (porta-contêiner grande: ~30 m de quilha ao convés; ponte de comando de 5 a 8 andares).

### 3.2 Partes
Proa bulbosa; casco de chapas pintadas (vermelho antiincrustante embaixo, cor escura em cima, a "linha d'água" visível); convés com tampas de porão (graneleiro), tanques e tubulações (petroleiro), ou pilhas de contêineres seguradas por guias (porta-contêiner); superestrutura (ponte, cabines) à popa; chaminé; guindastes do próprio navio (graneleiro); hélice e leme sob a popa; âncoras e correntes.

### 3.3 Depois de 200 anos, sem água
Casco cavado de ferrugem em placas e furos; tinta vermelha do fundo exposta e descascada; guias e contêineres do convés caídos e espalhados para um lado; a ponte com vidros quebrados e sinais de rádio caídos; âncoras e correntes afundadas na areia; hélice e leme à mostra, empenados; crosta de sal e concha seca no casco abaixo da linha d'água; grafite e giz nos cascos (como em Moynaq, https://www.wheresidewalksend.com/moynaq-rusting-ships-aral-sea/). Sem fogo: nada queimado ardendo; só o "queimado" (preto de fuligem) se o dono quiser.

### 3.4 Em Minecraft (PROPOSTA)
- Estrutura gerada por seção (proa, meio, popa) para caber em chunks; o casco precisa ser apoiado: o navio está sempre ou (a) deitado sobre a quilha em berço de lama e rocha de escora, ou (b) tombado de lado apoiado no costado, ou (c) partido em dois, cada pedaço assentado.
- Tamanhos: três classes para não ter cara de padrão: pequeno (60 a 120 m, cabotagem/pesqueiro grande), médio (150 a 250 m, graneleiro e petroleiro médios), grande (290 a 400 m). O de 400 m é lendário.
- Altura: um casco de ~30 m com superestrutura de ~25 m chega a ~55 m acima da quilha; em perfil de Y, cabe com folga.
- Interior ("uma peça aberta mostra o de dentro"): sala de máquinas com o motor enorme, convés de cabines, ponte, porões com contêineres soltos e carga caída (graneleiro com grão compactado seco, petroleiro com tanques de ferro vazios e manchas escuras de óleo seco; PROPOSTA: óleo seco só como bloco escuro no chão, sem líquido).
- Variações: com e sem contêineres no convés; cores dos contêineres sorteadas (ver item 4); grafite; torre de comando caída; navio com o casco aberto por rasgo.
- Exclusivo das águas: sim. Raridade: um por região de fundo seco grande (item 1.6); cada tamanho com chance própria; o de ULCV muito raro (PROPOSTA ~1 a cada 10 a 20 km de costa). Nomes dos navios: inventados e sem marca real.

---

## 4. Contêineres e caminhões de contêiner

### 4.1 Medidas reais
- ISO 20 pés: 6,058 m comprimento externo; 40 pés: 12,192 m; largura 2,438 m; altura 2,591 m (padrão) ou 2,896 m (high cube); 20 pés = 1 TEU, 40 pés = 2 TEU; peso bruto máximo ~30.480 kg (https://www.dhl.com/us-en/home/global-forwarding/freight-forwarding-education-center/cargo-container-sizes-and-types.html e https://www.eveoncontainers.com/en-CA/shipping-container-dimensions). A fonte tem pequenas diferenças (12,192 versus 12,129), a norma é a ISO 6346.
- Material: aço corrugado (Corten), cantoneiras com furos para travas ("twistlocks"), portas de dupla folha com barras de travamento, piso de madeira.
- Cores de linha: sem fonte, mas são as cores de armadores (vermelho, azul, laranja, cinza, verde); no pack, cores livres e sem marca (o dono liberou cores e símbolos; só não pode nome real). PROPOSTA: letras inventadas ("KRTZ", "DDXU") para o código de 4 letras, números de série plausíveis.

### 4.2 Depois de 200 anos
Aço de contêiner (Corten) vira ferrugem alaranjada e perfurada; portas empenadas ou abertas; piso de madeira podre; carga: caixas apodrecidas, pallets, bicicletas, sofás, peças de carro, pneus; contêineres antigos de pilha caídos como dominó.

### 4.3 Em Minecraft (PROPOSTA)
- Bloco-contêiner de 6 (20 pés) ou 12 (40 pés) x 2,4 → 3 x 3 (ou 2 x 2,5) blocos; arredondar: 20 pés = 6x3x3, 40 pés = 12x3x3, high cube = 12x3x4. Respeitar 1 bloco = 1 m: 2,4 largura vira 2 ou 3 blocos; PROPOSTA 3 de largura por legibilidade de peça de 16 px (decisão do dono: pergunta 6).
- Textura: chapa corrugada (16 px: linhas verticais de 2 px), com cor base sorteada e envelhecimento (ferrugem em 30 a 70% das peças, algumas quase novas) e letras/códigos pintados (liberados).
- Pilhas: de 1 a 6 em altura, com travas visíveis; pilhas que pendem para um lado só se apoiando (nada flutuando; o contêiner de cima precisa ter pelo menos 2 cantos apoiados).
- Variações: aberto (mostra o de dentro), com porta caída, tombado, com buraco de ferrugem, "contêiner-casa" usado como abrigo por sobreviventes (rede/colchão/lareira apagada, sem fogo).
- Em cidades: o contêiner é comum de cidade e de obra (reaproveitar), mas com o conteúdo do porto exclusivo (pátio e pilhas altas).
- Caminhão carregado de contêiner: carreta de eixo duplo/triplo com chassi esqueleto ("sider" de 40 pés), cavalo mecânico (já existe caminhão no pack; conferir no catálogo do mod carros); o contêiner sobre o chassi com as 4 travas; carreta de prancha com 2 contêineres de 20 pés; variações: sem cavalo (só a carreta), tombado na rodovia, com contêiner aberto. Liga com o desejo do dono de rodovias com tráfego. Raridade: 1 a cada 20 a 40 carros parados numa via de acesso ao porto; raro em rodovia comum.

---

## 5. A cidade portuária (referência: Santos)

### 5.1 Fatos de Santos (notícias, mai a nov/2026)
- Tecon Santos, o maior terminal de contêineres da América do Sul, na margem esquerda; o cais acostável total de 1.510 m após uma ampliação de 220 m de obras contratadas (https://mundologistica.com.br/noticias/santos-brasil-fecha-contrato-de-obra-para-ampliar-cais-do-tecon-santos). Plano posterior de mais 400 m de cais e 200.000 m² de pátio (https://agenciainfra.com/blog/?p=49932; as duas ampliações são projetos distintos e a fonte pede cautela).
- O porto inteiro: cais de 5.021 m, incluindo 301 m na Ilha Barnabé (https://ric.cps.sp.gov.br/bitstream/123456789/35972/1/portos_2025_1_nicolassoares_aarma%c3%a7%c3%a3odecont%c3%aaineresnosetoroperacionaldoportodesantos.pdf; número possivelmente defasado).
- Guindastes de cais (portêineres) e de pátio (RTG) elétricos em compra na China; portêineres "double hoist" que movem 2 contêineres de 40 pés ao mesmo tempo (https://mundologistica.com.br/noticias/santos-brasil-guindastes-eletricos).
- Porte de referência: um terminal de 3,5 milhões de TEU por ano está em licitação (TECON Santos 10; mesma busca).

### 5.2 O que é uma "cidade portuária" no jogo (PROPOSTA)
Uma cidade grande ou metrópole **na borda do antigo mar**, com a frente de cais virada para o fundo seco. Zonas (da água para o interior): (1) a linha de cais e os pátios de contêiner; (2) o cinturão de armazéns, silos, tanques e a ferrovia (o pack já tem ferrovia e galpões; reaproveitar); (3) a cidade comum (que o pack já gera) com o bairro de marinheiros/comércio; (4) a marina e a orla com calçadão (a orla já é cenário comum de cidade litorânea).
- Porte: um terminal grande de contêiner tem cais de 400 a 1.500 m (referência Santos, item 5.1); PROPOSTA: o porto de metrópole com 600 a 1.500 blocos de cais; o de cidade média com 200 a 400.
- Raridade (PROPOSTA): toda metrópole costeira tem cais; ~1 em 3 cidades grandes costeiras tem porto de contêiner; o resto, porto pequeno/pesqueiro. Pergunta 2: Santos-like é cidade a parte ou bairro da megalópole?

---

## 6. O porto por dentro

### 6.1 Portêiner (guindaste de cais, STS)
- Medidas reais (fabricantes): vão entre trilhos (bitola) 30 m (Monobox) a 35,5 m (Doublebox); alcance sobre a água 65 m (Monobox) a 75 m (Doublebox); alcance para trás 25 a 30 m; altura de elevação sob o espaçador 52,5 m a 57,5 m acima do trilho; folga sob a viga do portal 12 a 18 m (https://www-assets.liebherr.com/media/bu-media/lhbu-mcc/downloads-and-brochures/brochures/lcc/liebherr-sts-cranes-technical-description.pdf, https://www.konecranes.com/system/files/2024-04/7593_sts_monobox_technical_doc_v2.pdf). Modelos antigos: bitola de 12 a 16 m, menor alcance (resumo da busca; fonte secundária).
- Partes: duas pernas de aço em cada lado (portal), viga da lança (boom) que sobe e se inclina "para cima" quando o navio vai embora (a lança levantada num ângulo, em repouso), carrinho (trolley) com cabine do operador, espaçador (spreader), cabos, sala de máquinas, escada de manutenção. Cor típica: azul, cinza e laranja (sem fonte).
- Depois de 200 anos: tinta descascada, cabos podres e caídos, lança em repouso levantada e (variação) quebrada; perna dobrada; cabine com vidro quebrado; trilhos tortos e cobertos de areia; guindaste tombado sobre o cais.
- Em blocos (PROPOSTA): portal 30 de largura x 40 a 60 de altura (modelo comum), lança de 60 a 75 para o lado do mar; pernas de 3x3 blocos; escada. Altura total com a lança levantada ~80 a 90 blocos (cabe no mundo; o cais fica em Y 63 + 90 = 153). Peça grande: gerar como estrutura (não bloco), em linha dos trilhos.
- Variações: 3 modelos (antigo menor; Panamax; super), de pé / lança levantada / lança baixada / lança caída / tombado / meio desabado; pintura de cores diferentes e símbolos sem marca. Nada flutuando: a lança levantada só pelos tirantes de cabo (cabos grossos, que são blocos de "corrente"/ barras presas ao topo do portal).
- Exclusivo do porto. Raridade: 2 a 12 por cais, com espaçamento irregular (não uma fila perfeitamente regular) e variação de estado.

### 6.2 Transtêiner (guindaste de pátio, RTG) e RMG
- Medidas: o RTG sobre pneus tem vão de 20,8 m (5 contêineres de largura) a 32,4 m (9 de largura) e altura de elevação de 12,3 m (1 sobre 3) a 21 m (1 sobre 6) (https://www-assets.liebherr.com/media/bu-media/lhbu-mcc/downloads-and-brochures/brochures/lcc/liebherr-rtg-cranes-technical-description.pdf; https://d7.konecranes.com/node/276451). Bitola das rodas 9,2 m.
- Variação sobre trilhos (RMG): mesma ideia, com trilhos no chão (https://www.liebherr.com/en/aut/products/maritime-cranes/port-equipment/rail-mounted-stacking-cranes/rail-mounted-gantry-cranes.html).
- Depois de 200 anos: pneus podres, pórtico enferrujado, cabos soltos, tombado em cima de uma pilha.
- Blocos (PROPOSTA): pórtico de 24 a 30 de vão, 20 a 24 de altura, pernas de 2x2 com 4 pneus (rodas) de 2 blocos. Pilhas de contêiner debaixo (item 4). Exclusivo do pátio de contêiner.
- Raridade: 4 a 20 por pátio.

### 6.3 Empilhadeira de contêiner e reach stacker
- Reach stacker (carregador frontal com lança telescópica): ~11,2 x 4,1 x 3,9 m, ~40 t, altura de elevação ~16,2 m (https://www.exapro.com/kalmar-drf100-54s6-p260814133/ e https://www.lectura-specs.com/en/model/forklifts/reach-stacker-kalmar/drg140-54s6-11761741).
- Empilhadeira de contêiner vazio (empty handler, com mastro): altura sob as travas ~16 a 18,7 m, capacidade ~10 a 11 t (https://www.hyster.com/4a4384/globalassets/coms/hyster/apac/product%20brochures/container-handler/rs45-b921-tg-v1r1-apic-0826-rev.pdf).
- Blocos: reach stacker 11x4x4 com lança de 8 a 14 blocos levantada; empilhadeira vazia 8x4x16. Cores: amarelo, laranja, vermelho. Já existe paleteira e carreta de bagagem de aeroporto no pack; criar a empilhadeira de contêiner como peça nova só se o pátio de contêiner não funcionar sem ela (ele funciona só com os pórticos; é BOM DE TER).
- Também: caminhão "terminal tractor" (cavalo curto sem carroceria) com carreta de 40 pés (sem fonte; extensão do caminhão que já existe).

### 6.4 Cais: cabeços, defensas, trilhos
- Cabeço (bollard) de amarração: de aço fundido, corpo de 0,5 a 1 m de altura; cargas de tração de dezenas a centenas de toneladas; os de tempestade acima de 250 t; afastado ≥ 50 cm da borda do cais (https://www.scribd.com/document/423670599/Bollard-Catalog-pdf e https://repository.tudelft.nl/file/File_15bd6019-8f75-43b9-87ae-05992bd2e95b?preview=1; fontes de catálogo).
- Defensas (fenders): colchões de borracha ou pneus gigantes fixados no costado do cais (sem fonte, mas comum). No fundo seco: as defensas ficam penduradas na parede do cais com correntes (presas, nada flutuando), a borracha rachada e esfarelando.
- Altura do cais acima do nível d'água: sem fonte; PROPOSTA: cais com 4 a 10 blocos de altura da borda ao fundo seco logo abaixo (porque a plataforma desce) e uma parede de concreto desbotada com marcas de maré/sal e crostas de conchas secas no costado (a "linha de maré" a ~2 blocos da borda).
- Trilhos de guindaste dentro do piso, bitola 30 m, pavimento de concreto rachado; juntas e poças de areia.
- Escadas de acesso ao fundo (ferro, enferrujadas, com degraus faltando); escotilhas; argolas; tubulações de abastecimento de navios (diesel, água: "hidrantes" secos).
- Exclusivo do porto. Alta densidade: cabeço a cada 15 a 25 blocos de cais.

### 6.5 Armazéns, silos, carregadores de navio, tanques
- Armazéns (galpões) com portões de rolar, docas de carga, empilhadeiras, tetos de chapa desabados: o pack já tem galpões do pátio ferroviário; reaproveitar com variações portuárias (cheiro de "salgado": manchas brancas de sal, ferrugem grossa).
- Silos de grão: cilindros de concreto de 8 a 20 m de diâmetro e 30 a 60 m de altura em baterias de 6 a 24; "torre de carga" (marinete) e esteiras elevadas (transportadoras cobertas) até o cais, e o "carregador de navio" (ship loader: uma lança giratória e telescópica sobre trilhos no cais). Sem fonte; Santos é um grande porto de grãos e fertilizantes, conforme conhecimento geral. Depois de 200 anos: concreto lascado, esteiras caídas, lança dobrada. PROPOSTA: silo como cilindro de 9 a 15 blocos de diâmetro com tampa cônica e pernas de apoio nunca no ar; esteiras sobre pórticos de treliça apoiados a cada 12 blocos.
- Tanques de combustível e produtos químicos: cilindros de aço de 10 a 30 m de diâmetro com diques de contenção de concreto; vazios, enferrujados, com portinholas abertas e escadas em espiral. Sem fogo.
- Terminal de passageiros / cruzeiro (PROPOSTA): prédio comprido e baixo, passarela telescópica caída; BOM DE TER.
- Balança de caminhões (balança rodoviária), guaritas, cancelas (já há cancelas), portaria do terminal (já há guarita) e cerca de arame; scanner de contêiner (pórtico de raio-X): LUXO.
- Pátio de caminhões e fila de carretas; oficina de contêineres.

### 6.6 Farol
- Torre de 20 a 50 m (sem fonte), troncônica ou cilíndrica, listras (branca e vermelha/preta; cores livres), galeria e lanterna de vidro no topo; casa do faroleiro anexa. Depois de 200 anos: o vidro da lanterna quebrado, a tinta desbotada, torre em pé ou com o topo caído, escada interna com trechos faltando (a escada em caracol é sempre apoiada nas paredes).
- Blocos (PROPOSTA): 22 a 40 de altura, 6 a 10 de diâmetro na base; a lanterna é peça decorativa. Em escala do nosso mundo, o farol na ponta do quebra-mar, no fim de um molhe, ou no alto de uma pedra (a pedra é apoio). Exclusivo da costa. Raridade: 1 por porto grande, 1 a cada ~5 a 10 km de costa isolada.

### 6.7 Quebra-mar (molhe)
- Estrutura: um dique longo, com núcleo de pedras, camada de rochas maiores e a capa de peças de concreto: tetrápodes (pés de 4 pontas), acropodes e cubos. Um tetrápode comercial mede ~1,6 x 1,6 x 1,5 m (62x62x58 polegadas) e pesa ~720 kg (https://betonblock.com/us/products/tetrapods/tetrapod-bbtp-1-5) e um maior 78x78x72 pol. (~2 m; mesma loja). O acropode é de camada única, desde 1981 (https://EN.wikipedia.com/wiki/Accropode).
- Depois de 200 anos, sem mar: o quebra-mar é um longo muro de pedra e concreto no fundo seco, enorme e pouco danificado (peças tombadas, areia soterrando a base), sem sentido sem a água: bom para o jogador caminhar.
- Blocos (PROPOSTA): 8 a 20 de largura, 6 a 15 de altura, comprimento de 150 a 600; capa de "tetrápodes" montados com blocos de 2x2x2 em forma de "X" (nada flutuando: cada peça apoiada em outra). Caminho no topo, farol na ponta.
- Exclusivo da costa. Raridade: 1 por porto e 1 por cidade pesqueira grande.

### 6.8 Marina
- Cais flutuante em fingers (ancoradouros), píers de madeira sobre estacas, galpão de barcos (guardaria), guindaste de barcos (travelift), carrinho de varar barcos, rampa de lançamento de barcos, posto de combustível náutico, clube. Barcos a motor e veleiros (item 2) em "cavaletes" na seca.
- Depois de 200 anos, seco: os píeres flutuantes (de flutuadores) estão no chão, tortos, apoiados no leito; os barcos ou nos cavaletes (tombados) ou deitados no leito.
- Variação: marina grande de bairro rico (com 30 a 80 vagas e vários barcos; contraste social da megalópole), marina simples de bairro pobre.
- Exclusivo da costa e do lago. Raridade: 1 por cidade costeira média ou maior; marina de lago em ~20 a 30% dos lagos com cidade.

### 6.9 Estaleiro e doca seca (PROPOSTA)
- Doca seca: bacia de concreto com comportas, onde navios eram consertados; no jogo isso é natural (tudo está seco): um navio grande já dentro, preso em escoras e cavaletes; BOM DE TER/LUXO. Guindaste de pórtico de estaleiro (Goliath, 60 a 100 m de altura, sem fonte). Casco em construção com chapas e costelas expostas é uma peça de grande impacto visual (mostra o de dentro). Raridade: 1 por região portuária grande.

---

## 7. Mercado de peixe

### 7.1 Referência real
Mercado de Peixe do Ver-o-Peso (Belém, "Mercado de Ferro"): 94 permissionários vendendo peixes, camarões e lanches; reforma entregue em set/2025 com duas máquinas de gelo; balanças para conferir o peso em frente ao comprador (https://www.oliberal.com/play/fatosdodia/permission%C3%A1rios-celebram-entrega-do-novo-mercado-de-peixe-no-ver-o-peso-em-bel%C3%A9m-1.1023339, https://diariodopara.com.br/belem/mercado-de-peixe-do-ver-o-peso-e-reaberto-com-nova-estrutura-e-foco-na-cop30/). Capacidade das máquinas de gelo diverge entre notícias (1 t/dia contra mil t/dia), não usar o número. A busca não achou câmara fria no mercado; fila de caminhões frigoríficos de madrugada é parte do cenário.

### 7.2 Partes e decoração (PROPOSTA; medidas sem fonte)
- O prédio: galpão de estrutura de ferro (como o "Mercado de Ferro", de ferro pré-fabricado do século XIX), com cobertura de telha metálica, piso lavável com ralos, bancas em fileiras; ao lado, o cais de descarga dos barcos e a "feira" de rua.
- Bancas: bancada de azulejo ou aço inox, 2 a 3 m de largura, com cuba, tábuas de corte, facas e machados de peixeiro, cestos e caixas de isopor/plástico (caixas de gelo), balança de prato e balança digital, ganchos de aço pendurados em barra, toldo de lona colorido, letreiro pintado à mão (nomes inventados; letras liberadas).
- Câmaras frias: contêiner refrigerado ou sala de painéis isolantes com porta pesada de alavanca, gerador, motor de condensação no teto; depois de 200 anos: porta aberta, painéis de isopor amarelado, ferrugem, mofo; cheiro de nada (sem mob). Máquina de gelo em escamas e silo de gelo: aço inoxidável corroído.
- Estado depois de 200 anos: bancadas com azulejo faltando, telhado com buracos, vigas enferrujadas, caixas de isopor farelentas; o peixe virou osso e escama seca (esqueletos de peixe, espinhas, escamas prateadas viraram cinza opaco; sem mob nem comida podre viva); anzóis, redes e boias penduradas apodrecidas.
- Peças pequenas: caixas de gelo, balanças, ganchos, facas, tábuas, tinas, baldes (o balde do loot funciona, mas aqui sem água), cestos, cavaletes, carrinhos de mão, pesos de balança.
- Variações: mercado coberto grande de porto; barraca de beira de cais; banca de peixe de rua (já cabe nas feiras que o pack provavelmente tem; reaproveitar toldos e bancas); "peixaria" de bairro com câmara fria e vitrine.
- Em blocos: galpão de 24 a 60 x 16 a 30 x 8 a 12 de altura, bancas de 2x1x1; objetos 1 a 2 blocos.
- Exclusivo parcialmente: a banca e a balança são comuns de feira/mercado; os ganchos, as redes, as caixas de gelo e a câmara fria de peixe são exclusivos do porto/costa e da cidade pesqueira. Raridade: 1 por cidade portuária; 1 por vila costeira pequena (banca simples).

---

## 8. Outras decorações que o fundo seco abre

PROPOSTA; sem fonte (conhecimento geral), todas apoiadas no solo ou no cais:
- Esqueleto de baleia (costelas e crânio de 10 a 20 blocos) e ossos de tubarão, peixe grande (item 1.5; pergunta 5).
- Âncoras gigantes (3 a 8 m) cravadas e meio enterradas; correntes de elos de 0,5 a 1 bloco; hélices de navio de 4 a 8 m caídas (sem fonte para as medidas).
- Boias de sinalização (vermelha e verde, 2 a 3 m), balizas e bóias de canal, caídas no leito.
- Redes de pesca e armadilhas (covos) esticadas e apodrecidas; carretéis de cabo; gaiolas de criação de peixe (aquicultura) quebradas.
- Plataformas de petróleo e de prospecção: estruturas de treliça (jaqueta) com "pernas" que chegam ao fundo, com a plataforma no alto (80 a 150 m de altura); a plataforma só existe sobre as pernas, nada flutuando; LUXO; liga com o contexto pós-apocalíptico do dono. Sem fonte para o tamanho.
- Cabos submarinos e oleodutos expostos, dutos de esgoto de emissário submarino aparecendo no fundo seco.
- Faróis de aviso e torres de sinalização na planície; "marco de naufrágio".
- Aviões e helicópteros caídos no fundo (o pack já tem queda de avião fora de aeroporto; ver o doc 12-os-aeroportos): quedas de avião no fundo seco são uma extensão natural (reaproveitar).
- Submarinos e navios militares (grandes cascos cinza), lançadores, torpedos: LUXO; conferir com o dono se entra militar naval (pergunta 7). O pack já tem bases militares e veículos militares.
- Mergulhadores: esqueletos com roupa de mergulho e cilindros de ar (o cilindro vazio é decoração).
- Containers soltos que caíram de navios, cargas à deriva espalhadas por quilômetros do fundo (contêineres abertos, com a carga a mostra).
- Cidades afundadas: bairros ou ruínas que o mar cobria na costa, agora a seco (dependendo da lore; lore intocável: só propor se o dono confirmar; pergunta 8).
- Sal minerado: salinas (tanques quadrados de evaporação com divisórias, montes de sal branco, moinhos de vento de drenagem), que são naturais em costa seca; BOM DE TER.
- Vilas de pescadores sobre estacas (palafitas), com cais de madeira e barcos em cavaletes (item 1.4); BOM DE TER.
- Praça de ancoragem de rio e balsa: rampas de concreto que descem ao leito, para travessia de veículos.

---

## 9. Regras de variação e de deterioração (resumo)
- Nada obrigatório em todos: um porto pode não ter farol; outro pode não ter silo; os guindastes variam em número, modelo e estado (de pé, quebrados, tombados); pilhas de contêiner de alturas e cores diferentes; navios em posição diferente.
- Ferrugem e sal: percentual sorteado por peça (PROPOSTA: ferrugem pesada em 40 a 60%, leve em 30%, quase nova em 10% nos cascos pintados).
- Nunca flutuando: todo navio e toda lança têm apoio (berço, escora, pernas, tirantes) e toda estrutura de treliça chega ao chão.
- Interior sempre visível (cascos abertos, contêineres abertos, câmaras frias abertas).
- Sem água: nenhuma bacia, tanque ou rio com líquido; poças são só "lama escura".
- Sem fogo: tochas e fogueiras não entram; só fuligem e queimado.

---

## 10. Lista priorizada

### ESSENCIAL (dá identidade ao lugar)
1. O perfil submarino seco (plataforma, talude, planície abissal) com a compressão de profundidade (item 1.2) e a troca dos biomas de oceano que geram água.
2. Navios encalhados em três classes (item 3), com o interior à mostra e apoio no leito.
3. Cidade portuária com linha de cais, cabeços, defensas e parede com linha de maré (itens 5 e 6.4).
4. Portêiner (guindaste de cais) em 3 modelos e estados (item 6.1).
5. Contêineres em pilhas, soltos e abertos (item 4) e o transtêiner de pátio (6.2).
6. Caminhão com contêiner (item 4.3).
7. Barcos pequenos: lancha, pesqueiro, bote, jet ski (item 2).
8. Leito seco de rio e lago, com lixo e pontes (itens 1.3 e 1.4).
9. Mercado de peixe com bancas, ganchos, balanças e caixas de gelo (item 7).
10. Farol e quebra-mar (itens 6.6 e 6.7).

### BOM DE TER
- Armazéns portuários, silos com esteira e carregador de navio, tanques (6.5).
- Reach stacker e empilhadeira de contêiner vazia (6.3).
- Marina e píer de lago, pedalinho de cisne, palafitas (1.4, 6.8).
- Rebocador, veleiro, barco de passeio e balsa (item 2).
- Recife morto, conchas, campos de sal, cânions, ossadas (1.5).
- Salinas, vila de pescadores (item 8).
- Terminal de passageiros de cruzeiro (6.5).

### LUXO
- Doca seca com navio e estaleiro com Goliath (6.9).
- Plataforma de petróleo no fundo, submarino e navio militar (8).
- Navio ULCV de 400 m (3.1).
- Scanner de contêiner, grande cidade afundada (8).
- Esqueleto de baleia gigante.

---

## 11. Perguntas que só o dono responde
1. Quanto do mundo é mar seco (fração e onde)? O dono quer um oceano de largura de quilômetros ou "baías" menores?
2. A cidade portuária (Santos) é um tipo de cidade separado, ou o bairro litorâneo da megalópole? Pode haver mais de uma megalópole portuária?
3. A compressão vertical do fundo (item 1.2: ~80 blocos de profundidade no lugar de 4.000 m) é aceita?
4. Navios em escala 1:1 (400 m) são aceitos como estruturas do pack ou prefere limitar a ~250 m para caber em geração mais rápida?
5. Osso de baleia e outros animais marinhos entram (não são mobs)?
6. Largura do contêiner: 3 blocos (mais legível) ou 2 (mais fiel a 2,44 m)?
7. Entra militar naval (submarino, navio de guerra) e plataformas de petróleo?
8. Entra cidade afundada (bairros que o mar cobria) e isso encaixa na lore (a lore é intocável)?
9. Entra mobilidade de animação (guindaste mexendo)? O dono já disse que animação fica por último; confirmar que todo guindaste, farol e esteira ficam parados por enquanto.
10. Quanto de risco/"perigo" o fundo seco deve ter (areia movediça, lama que afunda, fendas)? O pack já tem o ambiente como perigo (sem mobs comuns).

---

## 12. Fontes (todas consultadas em 14/11/2026)
- Guindastes de cais: https://www-assets.liebherr.com/media/bu-media/lhbu-mcc/downloads-and-brochures/brochures/lcc/liebherr-sts-cranes-technical-description.pdf; https://www.konecranes.com/system/files/2024-04/7593_sts_monobox_technical_doc_v2.pdf
- RTG: https://www-assets.liebherr.com/media/bu-media/lhbu-mcc/downloads-and-brochures/brochures/lcc/liebherr-rtg-cranes-technical-description.pdf; https://d7.konecranes.com/node/276451
- Navios: https://Www.Wikipedia.org/wiki/Panamax; https://www.marineinsight.com/the-ultimate-guide-to-ship-sizes/; https://www.dhl.com/gb-en/home/our-divisions/global-forwarding/forwarding-insights/cargo-vessel-types-dimensions.html; https://www.kotc.com.kw/FleetDev/Pages/KnowledgeCentre.aspx
- Contêineres: https://www.dhl.com/us-en/home/global-forwarding/freight-forwarding-education-center/cargo-container-sizes-and-types.html; https://www.eveoncontainers.com/en-CA/shipping-container-dimensions
- Santos: https://mundologistica.com.br/noticias/santos-brasil-fecha-contrato-de-obra-para-ampliar-cais-do-tecon-santos; https://mundologistica.com.br/noticias/santos-brasil-guindastes-eletricos; https://agenciainfra.com/blog/?p=49932
- Plataforma continental: https://pressbooks.ccconline.org/introduction-to-oceanography/chapter/1-2-continental-margins/
- Aral: https://www.wheresidewalksend.com/moynaq-rusting-ships-aral-sea/
- Mercado de peixe: https://www.oliberal.com/play/fatosdodia/permission%C3%A1rios-celebram-entrega-do-novo-mercado-de-peixe-no-ver-o-peso-em-bel%C3%A9m-1.1023339
- Reach stacker: https://www.exapro.com/kalmar-drf100-54s6-p260814133/
- Quebra-mar: https://betonblock.com/us/products/tetrapods/tetrapod-bbtp-1-5
- Playa: https://www.britannica.com/science/playa
