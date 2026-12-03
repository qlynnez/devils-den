---
title: Aprendizados — a porta de entrada
atualizado: 02/12/2026
cobre: lições transferíveis, uma regra por arquivo. Leia a coluna "a regra" ANTES de investigar uma ideia nova
---

# Aprendizados

Comece aqui quando a pergunta for "essa ideia já tem resposta?" ou "já tentamos isso?". Leia a
coluna **a regra** antes de investigar qualquer coisa nova. São **96 lições** hoje.

Força: **FUNDAMENTAL** decide sozinha (a proposta que a contraria morre ali) · **FORTE** decide
quase sempre · **ÚTIL** poupa trabalho.

## As regras

| lição | a regra, em uma frase | força | tema |
|---|---|---|---|
| [[gradle-no-25-mod-no-17]] | o Gradle roda no Java 25, o mod compila e roda no 17: são dois Javas com papéis diferentes | FUNDAMENTAL | build |
| [[yarn-nao-e-mojmap]] | nosso código usa nomes Mojmap; tutorial com Identifier, Registries ou Item.Settings é Yarn e precisa tradução | FORTE | fontes |
| [[mcp-devolve-a-versao-mais-nova]] | a busca de docs do MCP devolve a 26.x primeiro e não filtra versão; conferir a versão de cada resultado | FORTE | fontes |
| [[o-que-veio-depois-do-1-20-1]] | o que a documentação mostra do 1.20.5 em diante não existe no 1.20.1; conferir no código do jogo com `python lab/fonte_mc.py` | FORTE | fontes |
| [[gerado-fora-do-onedrive]] | tudo que o build gera (build, cache, jogo de teste) fica em C:\Users\pedro\.devilsden-build; o código fica no OneDrive | FUNDAMENTAL | build |
| [[getheight-do-chunk-ja-e-o-topo]] | ChunkAccess.getHeight devolve o bloco do topo; Level.getHeight devolve o ar acima (topo + 1) | ÚTIL | jogo |
| [[biomas-proprios-viram-experimental]] | overworld com biomas próprios vira "experimental" (aviso + backup a cada abertura); o MundoEstavelMixin resolve | FORTE | jogo |
| [[calibrar-biomas-pelo-clima-medido]] | a proporção dos biomas se acerta medindo o clima no jogo (/dd biomas) e calibrando, nunca no chute | FORTE | jogo |
| [[fluido-na-familia-agua-herda-tudo]] | líquido novo na tag water ou lava herda TODO o comportamento, inclusive os furos (frasco enche de água limpa; contagem pela tag erra) | FORTE | jogo |
| [[comando-do-roteiro-so-envia]] | no roteiro, "comando" só envia; depois de comando demorado, "sincronizar" antes da foto | ÚTIL | build |
| [[foto-de-mudanca-so-em-mundo-novo]] | a foto que prova uma mudança na geração só vale num mundo NOVO: o save reaberto guarda os chunks do código antigo | FORTE | build |
| [[a-janela-do-teste-recebe-o-teclado]] | a janela do teste pode roubar o foco do dono; o executor ignora teclado e mouse, e o log diz onde cada foto saiu | ÚTIL | build |
| [[o-build-inteiro-divide-a-pasta-e-o-executor]] | parar o bash da vaga não para o gradle (o daemon segue na mesma pasta e quebra o build seguinte): pare os java da pasta e a vaga; o daemon morto no meio deixa a trava do Loom "disowned" (apague a trava e o `loom-cache`); e o mundo num campo estático de teste vive até o fim da suíte do módulo: solte-o no @AfterAll; um WeakHashMap cujo valor segura a chave nunca solta (o que é do mundo fica no mundo; quem segura se acha pelo JFR) | ÚTIL | build |
| [[a-ficha-identica-derruba-o-medidor]] | dois veículos com a ficha idêntica (a cor e os acessórios; a pose não entra) numa caminhada de 10 km derrubam o medidor da variedade: tom da cor em todo veículo novo e o lado no sorteio do que nasce em par | ÚTIL | build |
| [[a-variante-que-procura-o-lugar-muda-a-chance]] | a variante que procura o lugar com a própria pose muda a chance (a mais estreita cabe mais): o lugar se acha com a forma mais larga e a variante entra depois | FORTE | jogo |
| [[semente-no-terreno-vem-de-um-ruido]] | função de densidade não recebe a semente: um ruído próprio vira o "sal", e terreno e features chegam ao mesmo ruído | FORTE | jogo |
| [[bioma-por-geometria-pela-temperatura]] | bioma por geometria (raro, redondo, com tamanho mínimo) entra trocando a temperatura no roteador por um valor que só ele aceita | FORTE | jogo |
| [[dentro-de-casa-e-nao-ver-o-ceu]] | abrigado é não ver o céu (canSeeSky); para limpo dentro e tempo ruim fora, a neblina começa na distância até o céu aberto | ÚTIL | jogo |
| [[emendar-somando-a-diferenca]] | para emendar uma altura num valor fixo, some a diferença que vai a zero; misturar achata e depois empina (até 1,69 vez a subida) | ÚTIL | jogo |
| [[quem-corta-o-terreno-derruba-a-arvore]] | feature que corta o terreno derruba a árvore inteira (os troncos encostados), senão o galho de fora fica voando | ÚTIL | jogo |
| [[o-que-ficou-solto-desaba]] | desenhe a estrutura inteira, estrague, e no fim derrube o que ficou sem ligação com o chão (busca pelas seis faces); parte vira entulho embaixo | FORTE | jogo |
| [[a-faixa-que-sobra-mostra-o-morro]] | a faixa entre a rua e o lote que nenhum prédio cobre fica com o chão natural e o talude da rua: no morro, vira monte; encolha o lote só onde a faixa é plana e, na cidade grande, aplaine o chão antes | FORTE | jogo |
| [[o-icone-pequeno-engana]] | o desenho de 12 pixels lê como outra coisa (o livro virou "88", a sacola virou cadeado; a ferrugem e o furo na letra fizeram STOP ler "STOI"): silhueta simples, proteger o desenho e conferir na prévia ampliada | ÚTIL | jogo |
| [[a-ligacao-termina-na-primeira-rua]] | a ligação entre povoados desenhada de centro a centro corta a cidade grande: termine-a na primeira rua, vindo de fora, com a rua presa na altura dela | ÚTIL | jogo |
| [[o-detalhe-de-todos-vira-padrao]] | o detalhe que todos de um tipo têm, no mesmo lugar, vira padrão visível: faça dele uma chance por objeto, com lugar e tamanho sorteados, e meça a variedade | FORTE | jogo |
| [[a-mancha-grande-vira-pele-de-onca]] | o desgaste em manchas grandes e iguais pela superfície lê como camuflagem: o objeto parado se desgasta em ponto, linha e escorrido nos lugares de onde vem (as emendas, as bordas, o aço, embaixo), o grau muda a quantidade e não o tamanho, e a mancha pesada fica para o destroço; o fogo é a fuligem que sobe das aberturas, não a mancha pintada de preto; meça a maior mancha ligada | FORTE | jogo |
| [[o-modelo-invertido-inverte-a-rotacao]] | no modelo de entidade (X e Y invertidos, como os mobs), a rotação das partes também inverte, e o cubo girado vira uma sub-parte: faça a conta da ponta e confira a peça aberta numa foto | ÚTIL | jogo |
| [[a-convencao-do-sinal-mora-num-lugar-so]] | cada pose tem uma convenção de sinal num lugar só (a Postura); a fórmula de fora é convertida para ela e conferida pelos cantos num caso torto, não pelo caso fácil | FORTE | jogo |
| [[duas-faces-no-mesmo-plano-piscam]] | duas faces pintadas de peças diferentes no mesmo plano piscam no jogo (a prévia não mostra): a peça encostada fica a 0,3 px ou a face escondida é "nada", sem mudar o tamanho dela | FORTE | jogo |
| [[o-chao-de-mentira-se-calibra-pelo-jogo]] | regra que depende do relevo, medida num chão de mentira suave, mede o chão: calibre o chão de teste por uma contagem do jogo e deixe um teste que falhe se ele ficar suave; o lugar também: o teste prova o alcance da busca, o roteiro de fotos vai aos pontos que o jogo achou | FORTE | jogo |
| [[o-canto-da-celula-e-o-teto-da-coluna]] | o chão cru do 1.20.1 vem interpolado em células de 4: o de cada coluna nunca passa do canto mais alto da célula dela, e um limite de terraplenagem só vale por coluna conferido nos cantos de toda célula da obra; uma grade mais rala (8, 16) dá só um piso | FORTE | jogo |
| [[a-obra-nova-nao-acorda-o-limiar-pela-metade]] | a terraplenagem nova morre em toda divisa que pula e nunca acorda pela metade a regra de limiar da obra vizinha (o pontilhão do trilho, a ponte da rua); o degrau da divisa se mede com e sem ela | FORTE | jogo |
| [[a-face-paralela-pega-a-luz-do-vizinho]] | sem a oclusão de ambiente, a face paralela ao lado do bloco que fica no lado ou além dele (e toda face paralela, se a colisão é o cubo cheio) pega a luz do vizinho: vizinho opaco, face preta; incline a face de lado 1/128 px, com a aresta para dentro (para fora abre fresta), e ela pega a luz do próprio bloco; antes, meça se a peça escura não é a textura | FORTE | jogo |
| [[a-feature-do-vizinho-escreve-no-chao-de-antes]] | a feature que passa para o chunk vizinho escreve depois da obra do último passo quando o vizinho é decorado depois, e pelo heightmap da geração (o chão de antes da obra): o escombro fica voando; reserve o terreno da obra pela conta e a feature que encosta não nasce inteira | FORTE | jogo |
| [[a-semente-no-double-perde-os-bits]] | a semente de 64 bits posta num double[] volta outra (o double guarda 53): compare como double ou guarde o objeto, e a busca por chave com plano B tem um teste que falha quando o plano B roda | FORTE | jogo |
| [[o-acessorio-e-a-cadeia-de-grupos]] | no lab/, o acessório é o grupo extra_ e tudo debaixo dele (os subgrupos do modelo embutido): "é acessório?" se pergunta pela cadeia de pais do grupo do cubo, e a ficha do tipo com acessório novo só pode mudar nos .extras e nos trechos com o bit | FORTE | arte |
| [[a-rua-varrida-em-meio-bloco-conta-a-coluna-duas-vezes]] | a rua varrida pela estação e pelo lado contínuos (de meio em meio bloco) visita o mesmo bloco duas vezes: a conta que divide pelo número de colunas (o teto por lado de quarteirão, a cobertura, a cota) guarda o conjunto das colunas vistas, por bloco | FORTE | jogo |
| [[a-frequencia-por-km-se-mede-na-regiao-inteira]] | a frequência por km de rodovia (com poste, com linha, com fio) se mede em todas as rodovias de uma região de ~24 × 24 km, não só perto das metrópoles (lá o pedaço de metrópole pesa demais); a amostra perto das metrópoles fica para as digitais | FORTE | jogo |
| [[quem-le-o-desenho-muda-junto]] | o desenho de um prédio é lido por outros mods (os carros das bombas, as pilhas de pneus, os cômodos): mudar o desenho anda a digital deles, com o lugar e o lote intactos; procure quem lê o tipo antes de dizer "o resto igual", e prove com a regra de antes do desenho | FORTE | build |
| [[o-escritor-e-quem-chama]] | quem escreve um bloco no mundo é quem chama o método que o escreve, não só o `case` dele: antes de dizer "os N escritores" ou "o arquivo é só meu", procure os chamadores do ajudante compartilhado (o `ObrasDaIndustria.estado`, o `Mobiliario.estado`); o que o `case` precisa a mais (a posição, a semente) só chega pelos arquivos deles | ÚTIL | build |
| [[a-parede-do-piso-nao-e-a-de-cima]] | o que se pendura na parede (o quadro, o relógio, o extintor, o espelho, o varal) confere a parede no bloco onde fica, não a do piso: a janela começa no bloco de cima; no Volume, a peça de trás no y dele; no mundo, a face firme só no mesmo chunk (no vizinho vale a conta) | FORTE | jogo |
| [[a-conta-nao-e-o-mundo]] | contar o que o plano quer pôr não prova o que o mundo recebe: a regra de colocação (a face firme, o chão que a obra fez) recusa em silêncio; o teste passa cada item pela regra do mundo, no chão da obra, ou lê o save | FORTE | build |
| [[o-leito-de-todas-as-ruas-estoura-o-custo]] | peça da rua que pergunta o Leito a todas as ruas, coluna por coluna, estoura o custo (169 ms na 1R, 330,7 na 2R): pergunte só às ruas da célula, num índice que guarda a ordem da planta (o mesmo empate, as mesmas digitais) | FORTE | jogo |
| [[o-desenho-cru-tem-leitores]] | o desenho cru do Arquiteto é lido pela varredura da queda e pelo medidor de silhuetas: peça nova no desenho entra de um jeito que eles não vejam (o desenho sem ela), senão os planos da queda e as silhuetas mudam | FORTE | jogo |
| [[ao-ar-nao-e-fora-do-comodo]] | a decoração conta como cômodo o pátio sem teto entre as células com teto (a até 16 blocos): quem põe peça no pátio de uma obra usa antes a mesma conta (a máscara) e prova com as digitais da decoração exatas | FORTE | jogo |
| [[um-zero-na-medida-e-defeito]] | os testes de proteção (não encosta, não sobrepõe, é raro) passam com zero itens: todo item novo tem um teste que exige ao menos um no mundo de amostra, e um zero na medida é defeito a explicar antes do build | FORTE | build |
| [[a-troca-no-lugar-confere-so-o-que-e-novo]] | o veículo novo que entra no lugar de um de hoje confere só o que acrescenta: a reserva que o de hoje já ocupa não pode barrar a troca, senão ela nunca acontece e nenhum teste percebe | FORTE | jogo |
| [[o-decalque-no-ar]] | o decalque (plano em parte transparente: os furos, a fuligem, o rasgo) só vale colado a 0,3–0,7 px de uma chapa que aparece sempre junto; na peça que pode faltar, ele vai com a peça; o furo de bala é marca opaca | FORTE | jogo |
| [[o-pendurado-preso-de-verdade]] | o pendurado só existe preso de verdade: o apoio firme (o teto acima, a parede atrás) e o modelo encostado nele por peças de 1 px ou mais, sem ar (o fio de 0,3 px some de longe); o apoio fino fica no meio do bloco: encoste no apoio medido no modelo, nunca na divisa | FORTE | jogo |
| [[o-giro-do-modelo-so-tem-cinco-angulos]] | o giro do elemento no modelo de bloco só vale em 0, ±22,5 e ±45 graus; com outro, o jogo recusa o modelo inteiro e a variante vira o cubo roxo (nenhum teste da conta vê) | FORTE | jogo |
| [[a-linha-em-qualquer-angulo-tem-dono-por-faixa]] | o que segue a estrada em qualquer ângulo (a defensa, a mureta, a barreira) não emenda com a peça presa ao meio do bloco: a linha, as juntas onde ela corta cada x (ou z) inteiro, um dono por faixa e a altura contínua; a existência pelo chão da própria coluna (nunca o chão cru por coluna) e a ponta pelo vizinho que está; o desenho é do block entity ou do modelo em código | FORTE | jogo |
| [[o-tombado-gira-na-beira-do-lado-da-queda]] | o móvel inclinado gira sobre a beira de baixo do lado para onde cai, e o que se apoia no vizinho escorrega o pé (a altura × sen do ângulo); com a origem do outro lado, a quina afunda e o topo atravessa | FORTE | jogo |
| [[o-nada-do-volume-tambem-e-ar]] | no Volume do prédio há dois vazios, o AR e o NADA: a busca da célula vazia aceita os dois; a do chão firme pede a peça sólida | ÚTIL | jogo |
| [[a-neblina-do-blender-vai-numa-caixa]] | no Blender 5.2 a neblina posta no "mundo" é infinita e engole o céu e o sol (render preto): ela vai numa caixa de volume do tamanho da cena | FORTE | video |
| [[o-volume-longe-se-faz-em-miniatura]] | volume a mais de 1 km vira bloco no EEVEE: faça em miniatura, com a câmera perto, e ponha na cena como placa; o Cycles pela HIP da 680M derrubou o Blender | FORTE | video |
| [[o-blender-por-codigo-confia-no-tipo]] | por código, reavalie a cena antes de medir (o objeto novo não tem posição), ache o nó pelo tipo (o Blender do dono é em português) e regrave a chave no mesmo quadro (a Action do 5.x não tem fcurves) | ÚTIL | video |
| [[o-vidro-do-eevee-e-transparencia]] | o vidro por transmissão sai leitoso no EEVEE; o vidro de jogo atual é transparência (alfa ~0,14) com reflexo, e o furo do quebrado continua furo | ÚTIL | video |
| [[o-brilho-precisa-de-margem]] | o brilho, a sombra ou o desfoque em 2D se fazem numa tela maior (3 a 4 raios de margem de cada lado, antes de desfocar): na tela do tamanho do desenho a luz bate na borda e vira um quadrado; confira com o contraste puxado | ÚTIL | video |
| [[a-noite-de-mentira-pede-profundidade]] | a gravação de dia vira noite com lanterna só se a luz cair com a distância de cada ponto (um modelo de profundidade local): o perto claro, o fundo e o céu quase pretos; o círculo desenhado na tela parece pós-edição | ÚTIL | video |
| [[o-som-organico-nao-sai-do-codigo]] | o som por código serve para o que já é ruído (o vento, o ronco, o vidro, o baque); o rangido, a voz da criatura e a respiração saem falsos: vêm do gerador de efeitos do ElevenLabs ou de gravação livre | FORTE | video |
| [[um-blender-por-quadro-na-medida]] | a medida do render em resolução cheia é um Blender novo por quadro, com a máquina só para isso: na mesma sessão o 2º quadro sai preto, e dois Blenders juntos inflam os tempos até 2,5 vezes | FORTE | video |
| [[a-busca-larga-ve-so-o-meio]] | a busca larga pelas plantas de perto (o `plantasPerto`, o `trechosPerto`) vê só ~6.000 blocos em volta do meio do retângulo: para buscar longe, peça a planta de cada cidade, célula por célula | FORTE | build |
| [[o-sal-novo-se-le-no-codigo]] | o sal de uma frente nova se escolhe lendo o código inteiro (o grep dos `0xCA77_`), não a faixa da frente de antes: dois sorteios com o mesmo sal saem presos, e só o `SaisTest` do dev acusa | ÚTIL | build |
| [[a-copia-do-arranjo-nao-conta-o-comodo]] | o pós-passe que põe móvel num cômodo já mobiliado confere a densidade no cômodo de verdade, pela regra do mundo (o `InterioresTest.conferir`), não na cópia do Arranjo da receita | ÚTIL | jogo |
| [[o-corte-do-comodo-limpa-a-beira]] | quem corta um cômodo em pedaços (o `Comodos.pedaco`) tira da beira nova os móveis das receitas de sempre, senão eles ficam na entrada da sala nova | ÚTIL | jogo |
| [[a-foto-de-dentro-pede-a-visao-noturna]] | toda foto de dentro leva a visão noturna no começo do roteiro; debaixo de um teto baixo (a asa do avião), o "ir" para colado na peça: vá pelo `tp` absoluto no espectador | ÚTIL | build |
| [[o-lugar-da-ficha-e-o-denominador]] | a medida de uma linha divide pelo lugar que a ficha nomeia, não por todo cômodo com o mesmo nome no código (o banco de baterias: 48 de 415 era 48 de 80) | ÚTIL | build |
| [[a-uv-fora-do-quadro-le-o-vizinho]] | a face sem a `uv` de um elemento que passa do bloco pega a UV pela posição, fora de 0 a 16, e o jogo lê o vizinho no atlas (o roxo e preto): a `uv` explícita dentro do quadro, e o gerador recusa o resto | FORTE | jogo |
| [[a-peca-no-save-e-nada-na-foto]] | a conta põe a peça e a foto não mostra: leia o save antes de mexer no código; sem o bloco, o defeito é a construção; com o bloco, o modelo ou a foto | ÚTIL | jogo |
| [[a-decoracao-que-o-carros-nao-ve]] | onde a decoração também põe coisa, a peça solta do Carros não a vê e não toma o bloco dela: só a conferência no jogo diz se entrou; prefira os lugares que a decoração não usa | ÚTIL | build |
| [[o-marco-de-altura-zero-e-o-piso]] | o y do marco de altura 0 de outra frente é o bloco do piso: o chão do veículo é y + 1, e a prova confere isso | ÚTIL | jogo |
| [[o-acrescimo-vem-depois-de-todos]] | o acréscimo a uma cena de outra frente entra depois de tudo, numa passada própria, e a cena só anota: senão quem lê a cena muda e as peças de antes andam | ÚTIL | build |
| [[a-caminhada-nao-ve-o-lugar-raro]] | a caminhada do medidor só vê o que fica a até 64 blocos da estrada: o lugar raro e longe (a base, a indústria, o metrô) sai com a fonte vazia e a cena em 0; ele se conta num censo do mundo inteiro, cômodo a cômodo | FORTE | build |
| [[o-recurso-de-teste-vaza-pelo-classpath]] | a saída de teste de um módulo no classpath de outro leva os recursos (o `junit-platform.properties`, o `META-INF/services`): a extensão registrada sozinha roda lá também; ela olha o pacote, e quem mede confere as regras antes de medir | FORTE | build |
| [[o-sorteio-do-predio-e-um-so]] | as receitas de sempre tiram de um sorteio só por prédio: o conserto que tira uma peça anda os cômodos de depois; use o dado do cômodo, ou a prova do limite aceita só os de depois no mesmo ambiente | ÚTIL | jogo |
| [[o-envelope-do-cubo-inclinado-e-maior-que-o-cubo]] | o envelope do mundo de um cubo comprido e inclinado cresce o comprimento × o seno e acha o que não encosta: confira a colisão em pedaços curtos ou no espaço do cubo | ÚTIL | jogo |
| [[o-que-passa-do-bloco-se-confere-no-fim]] | quem põe um móvel confere só o que existe naquela hora: a briga de dois modelos se confere uma vez, no fim, contra tudo o que foi posto, pela caixa real com o giro; e a penetração é a distância de empurrar para fora, não a interseção | FORTE | jogo |
| [[o-iris-inverte-as-passadas-do-block-entity]] | com o Iris, mesmo sem shader, os tipos de desenho de um block entity saem na ordem INVERSA (só as entidades vêm num grupo da fila dele): a camada de cima na mesma geometria some; abra o grupo da fila do Iris em volta das passadas, como ele faz com as entidades (a `OrdemDasPassadas`) | FORTE | jogo |
| [[a-base-nova-confere-todas-as-emendas]] | ao mudar a base de uma animação (a pose de partida), confira a emenda de TODAS as ações com ela, nas duas mãos (a destra e a canhota espelhada), e não só a da ação que motivou a mudança | FORTE | jogo |
| [[a-tela-de-acessibilidade-vem-antes-do-titulo]] | numa pasta nova, o 1.20.1 abre a tela de acessibilidade antes do título: a tela nossa sobre o título só vem depois do "Continuar" dela; no teste, a linha `onboardAccessibility:false` no `options.txt` | ÚTIL | jogo |
| [[a-tela-cheia-cai-com-a-sessao-bloqueada]] | a medida de FPS em tela cheia falhou com a sessão do Windows bloqueada (o `LockApp.exe`) e um 2º monitor ligado, as duas juntas (não se separou qual derruba; pelo código do jogo, o monitor sozinho não derruba): a reserva é a janela do tamanho da tela pelo `override` do `options.txt` (~2% menos pixels), dita no resultado; a tela também muda no meio do lote: confira o tamanho de cada medida e de cada foto (a janela com o 2º monitor mediu ~18% menos que a tela cheia sem ele, uma medida de cada) | ÚTIL | jogo |
| [[a-neblina-do-jogo-so-chega-aos-gbuffers]] | com o Iris, a neblina do jogo só chega aos `gbuffers` (os composites e o final recebem o `FogMode.OFF`): o pós-processamento lê o estado do jogo por uma sonda num `gbuffers` (que ignora as estrelas, desenhadas sem neblina) ou pelo mapa de luz como `customTexture`, e aplica a neblina no `depthtex1` | FORTE | jogo |
| [[a-rodada-de-shader-so-vale-com-o-shader-em-uso]] | o shader que não compila não para o jogo: o Iris o desliga e segue sem ele; a rodada só vale com "Using shaderpack" e sem "Failed to create shader rendering pipeline" no log, e a combinação nova de opções de um shader de terceiros se abre uma vez antes de medir | FORTE | jogo |
| [[o-script-que-roda-nao-se-edita]] | o bash lê o script aos pedaços enquanto roda: editar o `.sh` que roda corrompe a rodada; escreva o script novo com outro nome | FORTE | build |
| [[a-noite-se-compara-no-mesmo-degrau]] | a luma da noite muda com o degrau de desenho (o Mínimo a 6 chunks mede de 3% a 4% mais escuro que o Sodium a 12): compare a noite no mesmo degrau e na mesma tela, e diga a referência | ÚTIL | jogo |
| [[o-factor-baixo-solta-o-chao]] | o factor baixo do relevo do jogo (0,625 nas zonas "estilhaçadas") deixa o ruído 3D vencer a mais de 100 blocos e solta ilhas de chão no céu: o conserto é um piso no factor, escolhido medindo (a curva não é monótona), e a prova é a varredura de um mundo novo (`lab/varre_flutuantes.py`) | FORTE | jogo |
| [[a-regra-de-lugar-compensa-so-quem-ela-recusa]] | a regra nova que recusa um lugar sorteado entra depois das conferências de antes, devolve o valor de antes quando ele cabe e dá tentativas a mais só a quem ela recusou: onde o valor de antes cabe em todo lugar tentado, a planta e as digitais ficam as de antes, bit a bit | ÚTIL | build |
| [[o-ponto-de-nascer-e-a-coluna]] | o jogo põe o jogador no 1º bloco de face cheia de cima para baixo da coluna do ponto (o y não conta) e espalha por `spawnRadius`: escolha a coluna de apoio cheio no topo, ponha o `spawnRadius` 0 e vire o olhar só no JOIN | FORTE | jogo |
| [[o-bloco-que-muda-com-o-tempo-vai-no-tique-agendado]] | o bloco do jogo que muda com o tempo (a tocha que apaga) vai no tique agendado do jogo (um `@Inject` no `ServerLevel.tickBlock`), com o dado num anexo do chunk: o tempo para com o chunk parado de graça; o que o jogador pega de volta se decide na tabela de loot com uma condição | ÚTIL | jogo |
| [[o-dropslike-pede-o-bloco-ja-registrado]] | o `getLootTable()` guarda o nome na 1ª chamada, e antes do registro é o do ar: o `dropsLike` da variante criada antes do registro deixa os dois sem loot; registre cada bloco na hora em que ele nasce | ÚTIL | jogo |
| [[o-indice-da-feature-no-passo-e-a-semente-dela]] | a feature nasce com a semente do índice dela no passo, recortado de UMA ordem para todos os passos e todos os biomas: só a cópia no mesmo lugar de todas as listas é segura; pôr, tirar ou trocar uma feature (até no fim do passo) pode mudar a semente de outros passos (o `OrdemDasFeaturesTest`) | FORTE | jogo |
| [[comportamento-novo-nasce-desligado-no-gametest]] | o comportamento novo que mudaria os GameTests de antes ganha uma regra de jogo que nasce desligada no servidor do GameTest (a propriedade fabric-api.gametest); os testes novos a ligam no @BeforeBatch e desligam no @AfterBatch, que roda também na falha | FORTE | build |
| [[o-relativepos-do-gametest-nao-desfaz-o-absolutepos]] | no 1.20.1, o `relativePos` do GameTest gira 180° a mais: com a rotação NONE, ir e voltar dá o espelho pela origem; o lugar absoluto vira relativo pela diferença da origem (`absolutePos(BlockPos.ZERO)`), conferida na volta | ÚTIL | build |
| [[o-gametest-que-le-longe-forca-e-espera-o-chunk]] | o que o jogo só lê em chunk que tica (o céu atrás, as fontes de calor) depende do arranjo do servidor no GameTest: force todos os chunks da conta, até o fim da linha mais longa, e espere que tiquem antes do 1º passo | ÚTIL | build |
| [[crescer-o-mundo-separa-os-leitores-do-tamanho]] | crescer um tamanho do mundo separa quem o lê: a geometria lê o novo, a proporção (os limiares) lê o de antes e a densidade multiplica pela área; o mundo de antes fica num construtor próprio, com o texto dos records igual | FORTE | jogo |
| [[o-iris-le-a-luz-na-mao-pelo-bloco-do-item]] | com o shader, a luz na mão é a emissão do ESTADO PADRÃO do bloco do item (o aceso e o apagado são dois blocos com dois itens), e só o jogador local a vê; sem o shader, nada (as criaturas leem a mesma conta no servidor) | FORTE | jogo |

Temas: **build** (compilar, empacotar, Java, Gradle) · **fontes** (documentação, MCP, tutoriais)
· **conflito** (mods que brigam entre si) · **jogo** (comportamento dentro do Minecraft) · **video** (os vídeos: o Blender, o
render e a pós).

## Busca reversa

| se a proposta é do tipo… | leia |
|---|---|
| "vamos usar só um Java" / "o build reclamou do Java" | [[gradle-no-25-mod-no-17]] |
| "copiei do tutorial/wiki e não compila" / "cannot find symbol" em Identifier, Registries ou Item.Settings | [[yarn-nao-e-mojmap]] |
| "o método não existe" / exemplo que parece de outra versão | [[mcp-devolve-a-versao-mais-nova]] e [[o-que-veio-depois-do-1-20-1]] |
| "vi isso num vídeo/mod novo, vamos fazer igual" | [[o-que-veio-depois-do-1-20-1]] |
| "qual o impacto de a documentação ser de outra versão?" | [[o-que-veio-depois-do-1-20-1]] |
| "Unable to delete directory" / build que falha na segunda vez | [[gerado-fora-do-onedrive]] |
| "vamos pôr o run/ ou o build/ na pasta do projeto" | [[gerado-fora-do-onedrive]] |
| altura do chão errada por 1 / "ar" no topo / jogador dentro do chão | [[getheight-do-chunk-ja-e-o-topo]] |
| "aparece aviso de configurações experimentais" / "pede backup ao abrir o mundo" | [[biomas-proprios-viram-experimental]] |
| "quero mais (ou menos) deste bioma" / "o bioma está longe demais" | [[calibrar-biomas-pelo-clima-medido]] |
| "vamos fazer um líquido novo" / "a contagem de água subiu" / "dá para beber isso?" | [[fluido-na-familia-agua-herda-tudo]] |
| "a foto saiu antes de a câmera chegar" / "a foto saiu igual à anterior" | [[comando-do-roteiro-so-envia]] |
| "a foto não mostra o conserto" / "o mundo foi regenerado?" | [[foto-de-mudanca-so-em-mundo-novo]] |
| "a foto saiu em outro lugar" / "o jogador andou sozinho" / "posso usar o computador durante o teste?" | [[a-janela-do-teste-recebe-o-teclado]] |
| "matei o build e o seguinte deu NoClassDefFoundError" / "o build caiu sem memória nas últimas classes" / "como paro um build da vaga?" / "Failed to remap 55 mods" / "Failed to setup mappings" / "quem segura a memória do executor?" / "guardo isto num WeakHashMap pelo mundo?" | [[o-build-inteiro-divide-a-pasta-e-o-executor]] |
| "o medidor da variedade falhou e não diz qual carro" / "o VariedadeTest caiu depois do veículo novo" / "o mesmo sorteio nos dois lados" | [[a-ficha-identica-derruba-o-medidor]] |
| "a variante saiu muito mais do que o sorteio" / "a variante nunca aparece" / "a chance medida não bate com a ficha" | [[a-variante-que-procura-o-lugar-muda-a-chance]] |
| "sortear onde fica cada vulcão (cidade, cratera)" / "o terreno e a feature precisam concordar no lugar" | [[semente-no-terreno-vem-de-um-ruido]] |
| "quero um bioma raro, redondo, em volta de algo" / "o bioma tem de ter tamanho mínimo" | [[bioma-por-geometria-pela-temperatura]] |
| "o clima não deve entrar em casa" / "de dentro, o lado de fora continua feio" / "o jogador está abrigado?" | [[dentro-de-casa-e-nao-ver-o-ceu]] |
| "a estrada (o terreno) tem de chegar na altura do povoado" / "nivelar o chão em volta do prédio" / "a subida empinou perto da ponta" | [[emendar-somando-a-diferenca]] |
| "a obra abre espaço no terreno" / "tem bloco solto no ar perto da estrada" / "como limpar o chão para construir?" | [[quem-corta-o-terreno-derruba-a-arvore]] |
| "vamos explodir (desmoronar) prédios na geração" / "tem pedaço de parede, laje ou viga voando" | [[o-que-ficou-solto-desaba]] |
| "tem chão (lama, pedra, areia) flutuando no céu" / "vamos mexer no relevo (achatar, picos, montanhas)" / "vamos tirar os blocos soltos com uma feature" | [[o-factor-baixo-solta-o-chao]] |
| "o prédio grande encolhe para desviar da praça" / "monte de terra na frente do prédio" / "quarteirões da metrópole" / "a cidade ficou sobre o morro" | [[a-faixa-que-sobra-mostra-o-morro]] |
| "vamos fazer um letreiro (símbolo, ícone)" / "o desenho não se entende" / "a textura parece outra coisa" | [[o-icone-pequeno-engana]] |
| "a rodovia corta a cidade" / "quarteirões vazios em diagonal" / "trilho, linha de energia ou duto entre as cidades" | [[a-ligacao-termina-na-primeira-rua]] |
| "todas as torres com…" / "todo X tem Y" / "isso está com cara de padrão" | [[o-detalhe-de-todos-vira-padrao]] |
| "vamos pôr ferrugem (sujeira, desgaste) em X" / "a ferrugem parece camuflagem" / "mais enferrujado" / "o veículo novo precisa de ferrugem" / "o queimado (a fuligem) parece camuflagem" | [[a-mancha-grande-vira-pele-de-onca]] |
| "a porta (a tampa, o braço) gira para o lado errado" / "a parte aberta sumiu dentro do modelo" / "vamos animar o porta-malas" / "girei um cubo no Blockbench" | [[o-modelo-invertido-inverte-a-rotacao]] |
| "a fórmula do desenho diz +, o código diz -" / "o carro ficou com uma roda no ar" / "vamos inclinar (girar) mais uma coisa" | [[a-convencao-do-sinal-mora-num-lugar-so]] |
| "a peça pisca (fica pontilhada) no jogo" / "na prévia está certo" / "vou encostar esta peça na parede (no piso)" | [[duas-faces-no-mesmo-plano-piscam]] |
| "no teste dava certo e no jogo não" / "o lote cabe no terreno?" / "vamos medir a regra num mundo de mentira" / "quantas quedas de avião acham lugar?" / "a base que o teste achou não está no jogo" / "para onde o roteiro manda a câmera?" | [[o-chao-de-mentira-se-calibra-pelo-jogo]] |
| "vamos aplainar o chão em volta de X" / "o talude encosta na rua (no trilho, na cidade)" / "sobrou um paredão na borda da obra" | [[a-obra-nova-nao-acorda-o-limiar-pela-metade]] |
| "o corte (o aterro) fica até N" / "vamos medir o chão a cada 8" / "o limite vale em toda coluna?" / "o maior medido foi X, está garantido" / "fora do assento a obra segue o chão, não precisa de teto" | [[o-canto-da-celula-e-o-teto-da-coluna]] |
| "uma face do modelo saiu preta (escura) no jogo" / "o modelo feito em código passa do bloco" / "um prop (veículo) em bloco maior que o bloco" / "é buraco ou é luz?" / "é luz ou é a textura escura?" / "vou deslocar um vértice de leve" | [[a-face-paralela-pega-a-luz-do-vizinho]] |
| "tem cascalho (pedra, lama) voando em cima da rua (dentro do prédio)" / "o chão da obra ficou acima da conta" / "o mundo muda com a ordem dos chunks" / "vamos pôr uma feature nova no terreno" | [[a-feature-do-vizinho-escreve-no-chao-de-antes]] |
| "guardo a semente (a chave) no double[] do candidato" / "o trecho (a cidade) não foi achado pela semente" / "a junção ficou na altura do chão, não na da rodovia" | [[a-semente-no-double-perde-os-bits]] |
| "embuti a bicicleta (a moto, outro modelo) num acessório do carro" / "o teto afundado (o afunda da ficha) mudou sem eu mexer no teto" / "o acessório amassou junto com a lataria" | [[o-acessorio-e-a-cadeia-de-grupos]] |
| "vou contar as colunas da calçada (da pista) andando pela rua" / "o teto por lado de quarteirão (a cota) passou e não devia" / "varrer a rua de meio em meio bloco" | [[a-rua-varrida-em-meio-bloco-conta-a-coluna-duas-vezes]] |
| "a cobertura bate no teste mas não no mapa" / "quantos km de rodovia têm X?" / "a amostra do RodoviasDeAntesTest serve para medir?" / "o alvo por km saiu fora" | [[a-frequencia-por-km-se-mede-na-regiao-inteira]] |
| "mudei só o desenho do prédio, por que a digital do outro mod mudou?" / "o plano diz que a digital fica igual" / "quais digitais um desenho novo muda?" | [[quem-le-o-desenho-muda-junto]] |
| "quem põe este bloco no mundo?" / "troquei o bloco e as bases (o aterro) mudaram junto" / "o mapa de conflitos diz que o arquivo é só meu" / "o método não tem a posição" | [[o-escritor-e-quem-chama]] |
| "vou pendurar algo na parede (o quadro, o relógio, o extintor, o espelho, a TV)" / "o enfeite de parede ficou no ar, na frente da janela" / "o cômodo diz que a célula encosta na parede" / "o varal vai de parede a parede" | [[a-parede-do-piso-nao-e-a-de-cima]] |
| "a conta diz que tem N, a foto mostra vazio" / "o teste conta os itens do plano" / "o item novo está no mundo?" | [[a-conta-nao-e-o-mundo]] |
| "a sinalização ficou lenta" / "o custo da queda estourou no Carros" / "vamos perguntar a todas as ruas da cidade" | [[o-leito-de-todas-as-ruas-estoura-o-custo]] |
| "vamos pôr a peça no desenho do prédio" / "os planos da queda mudaram" / "a silhueta mudou sem a gente mexer nela" | [[o-desenho-cru-tem-leitores]] |
| "é a céu aberto, a decoração não chega lá" / "a peça no pátio mudou os móveis do galpão" / "as digitais da decoração mudaram sem a gente mexer nela" | [[ao-ar-nao-e-fora-do-comodo]] |
| "os testes passaram, mas não aparece nenhum" / "a medida deu 0" / "é só raro" | [[um-zero-na-medida-e-defeito]] |
| "a troca deu zero" / "o veículo novo entra no lugar do de hoje" / "por que a troca nunca acontece?" | [[a-troca-no-lugar-confere-so-o-que-e-novo]] |
| "a traseira ficou invisível" / "vejo através do carro" / "os furos estão boiando" / "vou pôr o furo na porta" | [[o-decalque-no-ar]] |
| "o painel está flutuando" / "o cabo não aparece" / "vou pendurar por um fio fino" / "tem um vão entre a peça e o teto" / "a tampa aberta boia atrás do carro" / "o tênis fica longe do poste" | [[o-pendurado-preso-de-verdade]] |
| "o bloco virou um cubo roxo e preto" / "a variante sumiu no jogo" / "Invalid rotation found" / "posso girar 12 graus?" | [[o-giro-do-modelo-so-tem-cinco-angulos]] |
| "a defensa não se conecta na diagonal" / "na estrada torta saiu a escada" / "vou girar a peça de 22,5 em 22,5 para seguir a rodovia" / "nas subidas sobra o degrau" | [[a-linha-em-qualquer-angulo-tem-dono-por-faixa]] |
| "a quina afundou no chão" / "o tombado atravessa o vizinho" / "o colchão em pé entra na parede" / "como desenhar o dominó?" | [[o-tombado-gira-na-beira-do-lado-da-queda]] |
| "o parque não tem nenhum" / "a árvore nunca recebe" / "a busca das células vazias acha pouco" | [[o-nada-do-volume-tambem-e-ar]] |
| "o render saiu preto" / "vamos pôr neblina (poeira) na cena do vídeo" / "o céu sumiu no Blender" | [[a-neblina-do-blender-vai-numa-caixa]] |
| "vamos pôr uma explosão (nuvem, fumaça) no horizonte" / "o volume saiu em blocos" / "vamos renderizar no Cycles" | [[o-volume-longe-se-faz-em-miniatura]] |
| "a câmera foi parar debaixo do chão" / "o nó Principled BSDF não existe" / "action.fcurves deu erro" | [[o-blender-por-codigo-confia-no-tipo]] |
| "o vidro saiu leitoso" / "não se vê nada pela janela no render" | [[o-vidro-do-eevee-e-transparencia]] |
| "apareceu um quadrado (uma mancha) em volta do brilho" / "a luz está cortada" / "vamos pôr um brilho (sombra, halo) atrás do título" | [[o-brilho-precisa-de-margem]] |
| "vamos escurecer o vídeo e pôr uma lanterna" / "a lanterna parece pós-edição" / "transformar o dia em noite" | [[a-noite-de-mentira-pede-profundidade]] |
| "vamos gerar o rangido (a porta, a dobradiça) por código" / "o som da criatura" / "a respiração, os passos" | [[o-som-organico-nao-sai-do-codigo]] |
| "vamos medir o tempo de um quadro de cada plano" / "o quadro de medida saiu preto" / "o tempo saiu alto demais" | [[um-blender-por-quadro-na-medida]] |
| "a busca do /dd não achou nenhum" / "vou buscar a 24.000 blocos" / "a busca está lenta" | [[a-busca-larga-ve-so-o-meio]] |
| "qual sal eu uso?" / "o sorteio saiu preso ao de outra frente" / "o SaisTest acusou dois donos" | [[o-sal-novo-se-le-no-codigo]] |
| "o pós-passe pode pôr mais um?" / "o cômodo saiu denso demais" / "os testes da frente passam, a rodada do módulo não" | [[a-copia-do-arranjo-nao-conta-o-comodo]] |
| "vou cortar uma sala em pedaços" / "o móvel ficou na entrada da sala nova" | [[o-corte-do-comodo-limpa-a-beira]] |
| "a foto saiu escura" / "a câmera parou colada na peça, olhando de cima" / "a foto debaixo do avião" | [[a-foto-de-dentro-pede-a-visao-noturna]] |
| "a raridade saiu muito abaixo da lista" / "em quantos % dos lugares?" / "12% das salas" | [[o-lugar-da-ficha-e-o-denominador]] |
| "apareceu roxo e preto num pedaço do modelo" / "o elemento passa da borda do bloco" / "a textura saiu de outro bloco" | [[a-uv-fora-do-quadro-le-o-vizinho]] |
| "a peça não apareceu na foto" / "a busca achou, mas a foto mostra o chão" / "a peça está mesmo no mundo?" | [[a-peca-no-save-e-nada-na-foto]] |
| "a conta diz que a peça do Carros está lá, a foto não" / "o Carros e a decoração no mesmo lugar" | [[a-decoracao-que-o-carros-nao-ve]] |
| "o veículo saiu enterrado" / "o y do marco" / "o chão do veículo no lote de outra frente" | [[o-marco-de-altura-zero-e-o-piso]] |
| "vou pôr mais uma peça numa cena de outra frente" / "as peças da cena de antes andaram" | [[o-acrescimo-vem-depois-de-todos]] |
| "a fonte do medidor deu zero" / "a cena da base ou da indústria mediu 0 por caminhada" / "o medidor cobre o lugar raro?" | [[a-caminhada-nao-ve-o-lugar-raro]] |
| "uma extensão do JUnit registrada sozinha" / "o medidor mede o que não está no jogo" / "o build verde não disse nada" | [[o-recurso-de-teste-vaza-pelo-classpath]] |
| "o conserto mudou um cômodo que não devia" / "por que o consultório de depois mudou?" | [[o-sorteio-do-predio-e-um-so]] |
| "a conferência de colisão acha o que não encosta" / "o painel inclinado bate no que passa por cima" | [[o-envelope-do-cubo-inclinado-e-maior-que-o-cubo]] |
| "o extintor dentro da cadeira" / "um móvel entrou no outro" / "a porta aberta atravessa a mesa" / "a frente nova confere o vizinho no pôr?" / "quanto uma caixa entra na outra?" | [[o-que-passa-do-bloco-se-confere-no-fim]] |
| "com o Iris (ou o shader), a camada de cima sumiu" / "a ferrugem some só com o Iris" / "com o Sodium aparece, com o Iris não" / "vou desenhar o block entity em duas passadas" | [[o-iris-inverte-as-passadas-do-block-entity]] |
| "vou mudar a pose de partida (a base) da animação" / "a ação passou a espelhar" / "o conserto de uma ação mexe nas outras?" / "a criatura dá um salto no começo ou no fim da ação" | [[a-base-nova-confere-todas-as-emendas]] |
| "a tela da 1ª abertura não apareceu" / "o roteiro da pasta nova não viu a nossa tela" / "vou abrir uma tela nossa sobre o título" | [[a-tela-de-acessibilidade-vem-antes-do-titulo]] |
| "o FPS saiu numa janela menor que a tela" / "o fullscreen:true não pegou" / "vou medir o FPS de madrugada, com a máquina sozinha" | [[a-tela-cheia-cai-com-a-sessao-bloqueada]] |
| "a neblina (o céu, o escuro) do mod sumiu com o shader" / "vou ler o fogColor no composite" / "as partículas furam a neblina do shader" | [[a-neblina-do-jogo-so-chega-aos-gbuffers]] |
| "o perfil novo ficou leve demais" / "o FPS subiu muito com um corte" / "a noite do perfil saiu igual à do Mínimo" / "vou medir uma combinação nova de opções do shader" | [[a-rodada-de-shader-so-vale-com-o-shader-em-uso]] |
| "vou acertar o lote enquanto ele roda" / "o lote fez uma coisa que não está no script" / "o .sh parou no meio com um erro estranho" | [[o-script-que-roda-nao-se-edita]] |
| "o perfil clareia a noite em X% contra o Mínimo" / "a G1 e a G3 deram números diferentes para a mesma noite" / "vou calibrar a noite de um degrau" | [[a-noite-se-compara-no-mesmo-degrau]] |
| "a regra nova tira prédios: vamos subir as tentativas" / "o declive vai mudar as digitais?" / "vamos pôr o declive também nas vilas" | [[a-regra-de-lugar-compensa-so-quem-ela-recusa]] |
| "vou tirar o spring_lava só do bioma novo" / "vou pôr um filtro no lago do jogo" / "vou pôr uma feature nova no fim do passo" / "um bioma novo com outra lista muda o mundo?" / "a lava contada mudou entre o antes e o depois" | [[o-indice-da-feature-no-passo-e-a-semente-dela]] |
| "o MCP mostrou este código, vou usar" | [[mcp-devolve-a-versao-mais-nova]] e [[yarn-nao-e-mojmap]] |
| "vamos mudar onde o jogador nasce" / "nasceu dentro da laje" / "nasceu no telhado" / "nasce olhando a parede" / "quanto custa criar o mundo?" | [[o-ponto-de-nascer-e-a-coluna]] |
| "vamos fazer X apagar (queimar, apodrecer) com o tempo" / "o bloco do jogo não tem tique" / "o jogador pega de volta e o relógio recomeça" | [[o-bloco-que-muda-com-o-tempo-vai-no-tique-agendado]] |
| "a variante de parede solta como a do chão" / "o bloco quebrado não solta nada" / "a tabela de loot existe e não é usada" | [[o-dropslike-pede-o-bloco-ja-registrado]] |
| "o comportamento novo quebra os GameTests das outras frentes" / "ligo a regra no começo do meu teste e desligo no fim" | [[comportamento-novo-nasce-desligado-no-gametest]] |
| "a criatura do GameTest nasceu longe do lugar" / "converti o lugar absoluto com o relativePos" | [[o-relativepos-do-gametest-nao-desfaz-o-absolutepos]] |
| "passa no ramo sozinho e falha no trem" / "a nota mudou entre dois passos sem nada mudar" | [[o-gametest-que-le-longe-forca-e-espera-o-chunk]] |
| "vamos fazer as cidades (a megalópole, a vila grande, o sítio) maiores" / "o metrô foi para quase toda metrópole" / "pus um campo num record e as digitais mudaram" | [[crescer-o-mundo-separa-os-leitores-do-tamanho]] |
| "o item novo vai iluminar na mão?" / "a lanterna apagada ilumina na mão" / "um bloco só com a propriedade aceso/apagado" / "o outro jogador vê a luz da minha mão?" | [[o-iris-le-a-luz-na-mao-pelo-bloco-do-item]] |

Outros acervos: [[../arquitetura/00-mapa]] · [[../modpack/00-catalogo]] · [[../lore/00-canone]]
