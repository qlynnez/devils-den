# As ideias das lacunas (a decoração parte 3, a equipe do generalista)

atualizado: 17/10/2026
cobre: as 40 ideias novas da equipe das lacunas para a decoração parte 3 — o que falta nos lugares que as outras sete equipes não cobrem: a obra parada (o esqueleto e o muro), a energia (as subestações, as torres, a rede), a estação e a via, o aterro e a reciclagem, o posto e a rodovia, o banco por dentro, a feira, a escola e a praça, a igreja, o presídio por dentro, a casa e a rua, e as cenas raras novas; cada uma com o onde, o tipo, a forma, as variações, a raridade, o porquê, a prova de que não existe (o [[inventario]]) e do que depende. Mais as capacidades que elas pedem, a reserva (as ideias boas que ficaram fora das 40) e os pontos para o dono. Só leitura e este arquivo: nada foi rodado (a máquina do dono está renderizando um vídeo)

**O pedido do dono** (17/10/2026, [[../../01-capitulo-1-ambientacao]], "Os cortes da variação e a decoração parte 3"): a parte 3 é
"focada em expansão": "explore mais recursos e conceitos que não apareceram nas duas primeiras versões"; "pelo menos 100 decorações
novas"; e as variações que criam decoração nova ("com algum andar caído da prateleira, elas espalhadas no chão"). **O foco desta equipe:**
as lacunas — os lugares sem decoração do inventário (3.2, 6.2, 6.3), as estações, os armazéns, o presídio por dentro, o aterro, as
subestações, os postos, o banco, a feira, a escola, a igreja, as cenas raras e os conceitos que ninguém pediu mas que fazem o mundo
parecer infinito. **Tudo aqui é proposta do agente**, os números também; os medidos têm a fonte e a data.

**Como foi lido:** o [[inventario]] inteiro; os docs [[08-cidades-e-estradas]] (o esqueleto, o muro, o posto, o banco, a feira, o
presídio), [[10-a-ferrovia]] (a estação, a plataforma, o armazém), [[14-a-decoracao]] (as receitas e o que o mod sabe pôr),
[[17-o-lixo-e-o-aterro]] e [[18-a-energia]]; o estudo da parte 2 (`docs/design/estudos/variacao/estudo-vidro-e-decoracao.md`, B3 a B6), o
da rua (`estudo-rua-e-energia.md`, o dado dos lixões) e a autoauditoria (`auditoria.md`); a lore ([[01-resumo-do-dono]]), sem mudá-la.
Nenhuma linha de código foi aberta: as dúvidas se resolveram nos docs.

**As regras que as 40 respeitam:** nenhuma palavra, letra nem logo (nenhuma usa número; as imagens são pictogramas); as texturas 16 × 16
por código (o outdoor também: uma textura de 16 × 16 por bloco da face); nada de água nem de líquido (a moenda, os latões e a pia secos);
nada aceso nem em chamas (só o queimado estático: a fuligem do velário, da churrasqueira, do transformador estourado, do lixão); nenhum
mob nem bicho; nenhum minério; a lore intocada; nenhuma arma; nada com cara de padrão (cada uma com a chance, o lugar e a forma
sorteados, nenhuma obrigatória em todos de um tipo); o raro fica raro (os itens em 20 a 60% dos cômodos do ambiente deles; as cenas com
λ ≤ 0,5 por caminhada de 10 km e no máximo uma por prédio); um desenho por objeto real (o pneu, o tambor, o botijão, a vidraça, o colchão,
o pallet, a mala e a luminária são emprestados como são: nenhum quarto desenho de pneu nem de tambor).

## 1. A lista

O custo é a conta do agente (baixo: só o modelo e a linha na receita; médio: uma capacidade ou uma peça no desenho; alto: um lugar ou um
veículo novo).

| nº | id | o quê | onde | tipo | raridade | custo |
|---|---|---|---|---|---|---|
| **A. A obra parada** | | | | | | |
| 1 | `betoneira` | a betoneira parada | a obra (o esqueleto) | bloco | comum na obra | médio |
| 2 | `carrinho_de_mao` | o carrinho de mão de pedreiro | a obra, o muro, o quintal, a feira, o aterro | bloco | comum na obra | baixo |
| 3 | `material_de_obra` | o cimento empedrado, o tijolo baiano, o bloco, a telha de fibrocimento | a obra, a calçada da reforma | bloco | comum na obra | médio |
| 4 | `cacamba_de_entulho` | a caçamba estacionária de aço | a frente do esqueleto e do muro, o lote vazio | bloco | ocasional | médio |
| 5 | `andaime_com_tela` | o andaime com a tela verde rasgada | a fachada do esqueleto, a reforma | estrutura | ocasional | alto |
| 6 | `restos_no_muro` | os móveis que sobraram no entulho | o muro (a casa derrubada) | capacidade | comum | baixo |
| **B. A energia** | | | | | | |
| 7 | `placa_de_alta_tensao` | a placa do raio, sem palavra | as subestações, as torres | objeto pequeno | comum na energia | baixo |
| 8 | `transformador_de_poste` | o transformador inteiro, estourado, caído e saqueado | a rede de madeira perto das vilas | bloco | ocasional | médio |
| 9 | `bobina_de_cabo` | o carretel de madeira | as subestações, a obra, o pátio de carga | bloco | comum na subestação | baixo |
| **C. A ferrovia** | | | | | | |
| 10 | `balanca_decimal` | a balança de ferro de pesar carga | a estação, a plataforma, o armazém | bloco | ocasional | baixo |
| 11 | `sinal_de_mastro` | o sinal da via (as luzes e o braço) | a chegada das estações, a garganta do pátio | bloco | ocasional | médio |
| **D. O aterro e a reciclagem** | | | | | | |
| 12 | `fardo_de_reciclavel` | o fardo prensado (papelão, PET, lata, filme) | o aterro, o lixão, o armazém | bloco | comum no aterro | baixo |
| 13 | `carrinho_de_catador` | a carroça de mão do reciclador | as ruas, o aterro, o lixão | veículo | rara | alto |
| 14 | `lixao_da_vila` | o vazadouro a céu aberto | a franja de ~10% das vilas | estrutura | rara | alto |
| **E. O posto e a rodovia** | | | | | | |
| 15 | `gaiola_de_botijoes` | o depósito de gás da porta | o posto, a vendinha, o mercado | bloco | ocasional | médio |
| 16 | `borracharia_de_estrada` | a borracharia com o pneu branco no poste | a beira das rodovias | estrutura | ocasional | alto |
| 17 | `defensa_metalica` | o guard-rail | as pontes, os aterros altos, as curvas | bloco | comum na estrutura | médio |
| 18 | `cerca_e_porteira` | a cerca de arame farpado e a porteira | a beira das rodovias entre as cidades | estrutura | comum (a porteira ocasional) | alto |
| 19 | `cruz_de_beira_de_estrada` | a cruz com as flores e a capelinha | o acostamento | bloco | rara | baixo |
| 20 | `outdoor` | a placa grande só com a imagem | a chegada das cidades, os lotes vazios, os telhados | estrutura | ocasional | alto |
| **F. O banco** | | | | | | |
| 21 | `porta_giratoria` | a porta giratória com o porta-objetos | a entrada do banco | bloco | comum no banco | médio |
| 22 | `cedulas_espalhadas` | o dinheiro que não vale nada | o cofre, os caixas, o caixa eletrônico | objeto pequeno | ocasional | baixo |
| 23 | `carro_forte` | o carro-forte e o arrombado da estrada | a frente do banco, a rodovia | veículo | rara (a cena raríssima) | alto |
| **G. A feira** | | | | | | |
| 24 | `moenda_de_cana` | a garapeira | a feira | bloco | ocasional | baixo |
| 25 | `guarda_sol` | o guarda-sol de bar e de feira | a calçada do bar, a feira, o quintal | bloco | ocasional | médio |
| **H. A escola e a praça** | | | | | | |
| 26 | `mesa_de_pingue_pongue` | a mesa de concreto | o pátio da escola, a praça, o parque | bloco | ocasional | baixo |
| 27 | `tabela_de_basquete` | a tabela com o aro sem rede | as quadras (escola, presídio, parque) | bloco | comum nas quadras | médio |
| 28 | `pneus_pintados_enterrados` | o parquinho de pneu | o pátio da escola, a praça | variante | ocasional | baixo |
| 29 | `parquinho_quebrado` | o balanço, o escorregador e a gangorra quebrados | a praça, o parque, a escola | variante | comum | baixo |
| 30 | `bandeirinhas` | a festa junina que não aconteceu | a quadra da escola, a rua da vila | cena | raríssima | médio |
| **I. A igreja** | | | | | | |
| 31 | `confessionario` | o confessionário | a nave | bloco | ocasional | baixo |
| 32 | `velario` | a estante de velas apagada | a nave | bloco | comum na igreja | baixo |
| **J. O presídio por dentro** | | | | | | |
| 33 | `comodos_do_presidio` | a administração, a revista, a enfermaria e a oficina | o presídio | capacidade | comum (define o cômodo) | médio |
| 34 | `maquina_de_costura` | a industrial e a de pedal | a oficina do presídio, a loja de roupa, a casa | bloco | comum na oficina | baixo |
| 35 | `riscos_na_parede` | a contagem dos dias (e as marcas de altura) | a cela, o quarto | objeto pequeno | ocasional | baixo |
| 36 | `corda_de_lencois` | a fuga pela muralha | a muralha, a cela, a cerca | cena | raríssima | médio |
| **K. A casa e a rua** | | | | | | |
| 37 | `churrasqueira` | a de tijolo, a pré-moldada e a de tambor | o quintal, a laje, o fundo do bar | bloco | ocasional | médio |
| 38 | `banca_de_jornal` | a banca de jornal | a calçada da avenida, a praça da vila | estrutura | ocasional | médio |
| 39 | `preso_no_fio` | a pipa e o tênis no fio | os fios perto das vilas, os postes, as árvores | objeto pequeno | rara | médio |
| 40 | `barricada_dos_moradores` | a rua fechada com o que havia | uma rua de vila | cena | raríssima | alto |

**As contas:** 40 ideias — 24 blocos e objetos pequenos (com 1 a 6 formas cada), 2 variantes de coisas que existem, 6 estruturas, 4
cenas (mais a do carro-forte, dentro do item 23), 2 veículos e 2 capacidades. Quase todas trazem os estados quebrados, caídos,
espalhados ou saqueados (a variação que cria decoração nova).

## 2. As fichas

### A. A obra parada (o esqueleto e o muro: 63 a 68 esqueletos e 60 a 74 muros por metrópole, 14 e 16 por vila de raio 130, todos sem móvel)

Os números são os medidos do doc 08 ("Medido", 04/10 e 06/10/2026). O esqueleto do desenho é uma obra ("pilares em grade, lajes com
buracos, paredes de tijolo começadas, vergalhões para fora, escada", doc 08) e o loot dele já é o "obra"; por dentro, nada.

#### 1. `betoneira` — a betoneira parada
- **Onde:** a OBRA (o ambiente novo do ESQUELETO: o térreo e o 1º andar com a laje em cima); raramente o quintal da casa em reforma.
- **Como é:** a betoneira de 400 litros. Um bloco de base (16 × 16 px): o quadro de aço com as duas rodas murchas (Ø 7 px) e o cambão;
  a panela (Ø 12 px) inclinada a 30°, a boca passando 3 px para a frente; a caixa do motor com a capa da correia e o volante. 24 px de
  alto (A: pede o bloco de cima). Aço pintado de laranja, amarelo ou vermelho, desbotado, a ferrugem nas soldas; a crosta cinza de
  cimento endurecido escorrida na panela e no chão em volta.
- **Variações:** a panela de boca para cima com o concreto empedrado dentro; a panela de boca para baixo, com o monte de concreto
  empedrado na frente; tombada de lado, a panela solta; sem o motor (a caixa aberta e vazia: o cobre levado); as cores (laranja 50%,
  amarela 35%, vermelha 15%).
- **Raridade:** comum na obra: uma em 35% dos esqueletos, no térreo, nunca duas no mesmo prédio; com a cor e o estado sorteados, não
  forma padrão.
- **O que acrescenta:** diz "obra parada no dia em que tudo parou" de longe e põe uma cor quente na paleta cinza da cidade.
- **Por que não existe:** o ESQUELETO e o MURO são NENHUM (inventário 3.1 e 6.2: "só os guardados"); nenhuma máquina de obra existe em
  mod nenhum (inventário 4.1: as MAQUINA são do porto, do aeroporto e do lixo).
- **Depende de:** o ambiente novo OBRA (a linha do ESQUELETO no `Ambiente.POR_NOME`; o `Comodos` já acha o piso com a laje em cima); o
  modelo e as texturas no `lab/gera_decoracao.py` (o aço laranja, a crosta de cimento).

#### 2. `carrinho_de_mao` — o carrinho de mão de pedreiro
- **Onde:** a OBRA; os RESTOS do muro (item 6); o quintal (a capacidade QUINTAL, item 37); a feira (o do carregador); a frente de
  trabalho do aterro e o lixão.
- **Como é:** a caçamba de chapa de 60 litros (12 × 10 px, 5 px de fundo), galvanizada ou pintada de laranja, no quadro de tubo com os
  dois braços e os pés; a roda da frente com o pneu maciço rachado (Ø 6 px). 14 × 16 px de base, 9 px de alto. A massa empedrada no
  fundo, a ferrugem na borda.
- **Variações:** de pé e vazio; cheio de entulho; com a massa empedrada; tombado com o entulho no chão; de cabeça para baixo, encostado
  na parede (como se guarda); sem a roda (o eixo no chão).
- **Raridade:** comum na obra (1 ou 2 em 45% dos esqueletos); ocasional fora: 10% dos muros, 3% dos quintais, 1 em 40% das feiras, 1 a
  3 no lixão e na frente de trabalho do aterro.
- **O que acrescenta:** o objeto mais reconhecível de uma obra; um desenho só liga a obra, o quintal, a feira e o aterro.
- **Por que não existe:** inventário 1.2 (os carrinhos são o de compras, o de ferramentas e o de emergência) e 5.5 (o B3 propôs o de
  plataforma, o de bagagem e o de pipoca); nenhum carrinho de mão.
- **Depende de:** o ambiente OBRA (item 1); o RESTOS (item 6); a QUINTAL (item 37); na feira e no aterro, as listas de hoje.

#### 3. `material_de_obra` — o material de obra empilhado
- **Onde:** a OBRA (o térreo e os andares); a calçada da casa em reforma, junto da caçamba (item 4); raramente o depósito do mercado.
- **Como é:** um bloco com a FORMA (como o pallet): (a) os sacos de cimento — 8 a 10 sacos de kraft de 50 kg (12 × 6 × 3 px cada)
  cruzados em 3 ou 4 camadas, endurecidos em pedra, o papel rasgado mostrando o cinza, um estourado com o cone de pó empedrado; (b) o
  tijolo baiano — o cerâmico laranja de oito furos num cubo de 14 × 14 × 12 px, a grade dos furos na face, os cacos no pé; (c) o bloco
  de concreto vazado em pilha; (d) as telhas onduladas de fibrocimento deitadas (2 px cada), as quinas lascadas; (e) a pilha desmoronada,
  espalhada no chão. Nenhuma marca nos sacos.
- **Variações:** as cinco formas; a pilha pela metade; em cima do pallet das Ruínas (emprestado embaixo); o saco desfeito, só a pedra
  com a forma dele.
- **Raridade:** comum na obra (1 a 3 pilhas em 50% dos esqueletos); rara fora (a calçada da reforma; 5% dos depósitos de mercado).
- **O que acrescenta:** o laranja do tijolo e o bege do kraft contam a obra parada; o tijolo baiano é a cara da construção no Brasil.
- **Por que não existe:** inventário 2.8 (o pallet tem as caixas, os sacos de ráfia e o fardo); nenhuma pilha de material de obra; o
  loot "obra" dá tijolos como item (doc 08), não como cena.
- **Depende de:** o ambiente OBRA; as texturas novas (o kraft empedrado, o tijolo de oito furos, o bloco, o fibrocimento); o pallet
  emprestado (EMP).

#### 4. `cacamba_de_entulho` — a caçamba de entulho
- **Onde:** a calçada da frente do ESQUELETO e do MURO (a demolição), a frente da casa em reforma, o lote vazio da metrópole; o lixão.
- **Como é:** a caçamba estacionária de 5 m³ que o poliguindaste deixa: a caixa de chapa trapezoidal, as pontas inclinadas, 3 × 2 blocos
  de base (48 × 28 px), 20 px de alto, as alças nos cantos, as nervuras; amarela, laranja, azul, verde ou vermelha, desbotada, sem letra
  (o nome da locadora some), a ferrugem no fundo, os amassados.
- **Variações:** cheia até a boca (o entulho e o lixo por cima: "o povo jogou lixo nela"); pela metade; vazia, o fundo enferrujado;
  tombada com o entulho espalhado na rua; furada e amassada; as cores (35, 25, 20, 15 e 5%).
- **Raridade:** ocasional: 25% dos esqueletos e 8% dos muros, no máximo uma por lado de quarteirão (a regra da caçamba de lixo); ~6 a 10
  por metrópole.
- **O que acrescenta:** grande, colorida, de rua: conta a reforma e a demolição interrompidas e enche a frente do esqueleto e do lote
  vazio.
- **Por que não existe:** proposta no plano da expansão (`docs/design/estudos/expansao/decoracao.md`, seção 2, o lixo nas ruas) e
  conferida como inexistente no inventário 6.6; nunca feita. A que existe é a de lixo, plástica, de 1.000 L (2.5); a "caçamba metálica"
  cortada da 1L (5.5) também é de lixo.
- **Depende de:** o ponto novo no plano da coleta (`PontosDeColeta`: a frente do esqueleto e do muro, o mesmo contrato `perto`) e o bloco
  de 3 × 2 nas Ruínas (o molde da porta do cofre de 2 × 2); o foco do `LixoNasRuas` em volta.

#### 5. `andaime_com_tela` — o andaime com a tela de proteção rasgada
- **Onde:** a fachada dos ESQUELETOs de 3 andares ou mais; o EDIFICIO e a IGREJA em reforma (raro).
- **Como é:** os quadros de tubo (o poste de 4 px das Ruínas com as abraçadeiras da `peca_do_poste`, emprestados) a 1 bloco da parede,
  de 2 em 2 blocos; um piso de pranchas a cada 2 blocos de altura (as tábuas mortas ou a prancha de aço furada, 3 px); as diagonais. E a
  TELA: a malha verde, azul ou laranja (o painel de 1 px de trama aberta, translúcido, como o alambrado) pendurada do alto, rasgada em
  tiras embaixo, furada, um pedaço embolado no pé.
- **Variações:** inteiro com a tela; a tela só em cima, as tiras penduradas; sem tela; desabado em parte (os tubos tortos, as pranchas no
  chão, a tela embolada); só os dois primeiros níveis; as cores da tela (verde 55%, azul 30%, laranja 15%).
- **Raridade:** ocasional: 20% dos esqueletos de 3+ andares, 3% dos edifícios, 5% das igrejas; nunca em dois vizinhos.
- **O que acrescenta:** a tela verde rasgada é a imagem da obra parada nas cidades brasileiras; muda a silhueta e a cor da fachada de
  longe (o esqueleto é sempre o mesmo cinza).
- **Por que não existe:** inventário 6.6 ("conferido... que não existe nenhum bloco nem desenho de... andaime"); os tubos e as
  abraçadeiras existem (2.3).
- **Depende de:** o fim do desenho do ESQUELETO nas Ruínas com o sorteio próprio (o molde dos pallets do mercado: a sequência do desenho
  não muda, o hash dos desenhos muda de propósito, com a prova do limite); os blocos da tela e da prancha.

#### 6. `restos_no_muro` — os móveis que sobraram no entulho
- **Onde:** o MURO (a casa derrubada até o contorno baixo); o mesmo jeito serve aos descartes do lixão (item 14).
- **Como é:** o MURO ganha o ambiente RESTOS, ao ar (como a praça e a feira): de 1 a 4 móveis da casa que já existem — a geladeira, o
  fogão, a pia, a privada e a pia de banheiro, a cama de solteiro, o sofá, a mesa de jantar, a cadeira de madeira, a TV de tubo, o
  guarda-roupa —, sempre gastos e 60% tombados, colados nos montes de entulho (meio soterrados), com o lixo espalhado, a papelada, os
  livros caídos e o tapete. A chaminé de pé que o desenho já tem puxa o fogão para junto dela; a privada e a pia ficam de pé num canto,
  onde era o banheiro. Nenhuma arte nova.
- **Variações:** a cozinha que sobrou (o fogão e a geladeira junto da chaminé); o banheiro que sobrou (a privada e a pia de pé no meio
  do nada); o quarto (a cama e o guarda-roupa tombado); a sala (o sofá e a TV); só o lixo e um móvel; nada (40% dos muros).
- **Raridade:** comum: 60% dos muros, de 1 a 4 móveis; a privada sozinha de pé em 8% dos muros.
- **O que acrescenta:** a geladeira de pé numa casa que caiu, a privada no meio do nada: a imagem mais forte de desastre, de graça.
- **Por que não existe:** inventário 3.1 e 6.2 (o MURO é NENHUM: "o baú vira o gaveteiro largado"); nenhum móvel ao ar fora da praça e
  da feira (5.2).
- **Depende de:** a linha MURO → RESTOS no `Ambiente.POR_NOME`, ao ar pelo `Comodos.aoAr`; a receita nova (o SOLTO junto do entulho, a
  cozinha junto da chaminé, o banheiro num canto); o RESTOS na lista `ONDE` dos móveis da casa.

### B. A energia (as subestações, as torres e a rede: nenhum objeto solto hoje, inventário 6.3)

#### 7. `placa_de_alta_tensao` — a placa de perigo de alta tensão
- **Onde:** o alambrado das subestações das cidades e do lote SUBESTACAO da indústria (a cada 8 a 12 blocos e no portão); o pé das torres
  de alta tensão; a porta da casa de comando; o poste do transformador (item 8).
- **Como é:** a placa de chapa esmaltada: o triângulo amarelo de borda preta com o raio preto (8 × 8 px) ou o retângulo branco com o
  raio vermelho (10 × 7 px), 1 px, os quatro rebites; o esmalte lascado, os pontos de ferrugem, desbotado para o creme. Só o raio.
- **Variações:** o triângulo; o retângulo; desbotada quase branca; furada de bala (como as placas da rua); torta, pendurada por um
  rebite; caída no pé da cerca (sem colisão).
- **Raridade:** comum na energia: 70% dos lados de cerca de cada subestação, 60% das torres; nunca em casa nem em loja.
- **O que acrescenta:** a lore gira em torno da eletricidade (a energia é a moeda; as criaturas buscam a eletricidade): o raio avisa de
  longe "aqui havia energia". É o primeiro pictograma da energia.
- **Por que não existe:** doc 18 e inventário 2.4 (os blocos da energia saíram "sem palavra, sem pictograma"); as placas da rua (2.3) não
  têm nenhuma da energia.
- **Depende de:** o bloco nas Ruínas (o molde das placas: a `PecaDeRua` ou a `PecaVirada`); o fim do desenho das subestações e das torres
  (`DesenhosDaEnergia`) com o sorteio próprio: as digitais das obras da energia mudam de propósito, com a prova do limite.

#### 8. `transformador_de_poste` — o transformador de poste
- **Onde:** os postes de madeira com fio da rede da rodovia, na zona das vilas; o pé do poste caído; a carcaça no lixão e no pátio da
  subestação.
- **Como é:** o cilindro de chapa cinza-esverdeada (Ø 10 px, 12 px de alto) com as aletas do radiador (1 px), as três buchas de
  porcelana marrom (2 × 4 px) em cima, no suporte 1 bloco abaixo da cruzeta; os fios das buchas à cruzeta (as quedas curtas). A
  ferrugem escorrida, a tinta descascada.
- **Variações:** no poste, inteiro; estourado (a tampa aberta, a fuligem preta escorrida: o queimado estático, nada aceso; uma bucha
  partida); caído no pé do poste, amassado; caído e saqueado (a carcaça aberta e vazia: as bobinas de cobre arrancadas, as aletas no
  chão); no poste inclinado, pendurado por um lado.
- **Raridade:** ocasional: 1 a cada 6 a 10 postes de madeira inteiros, nunca em dois seguidos; o caído só junto do poste caído ou da
  sequência derrubada; o estourado em 15% dos de pé.
- **O que acrescenta:** quebra o ritmo da rede, igual de poste em poste, e conta o furto do cobre (doc 18: "a energia como moeda da lore
  combina com o furto de cabo").
- **Por que não existe:** o nome está reservado e nunca foi feito (doc 18, "os nomes da reserva que ficaram para depois"; os cortes da
  1E, inventário 5.5: "se sobrar"); proposto de novo, com os estados.
- **Depende de:** o bloco nas Ruínas (`BlocosDaEnergia`); o sorteio próprio por poste na rede (`RedeDaRodovia`, `PostesDeLuz`, canais
  novos, o DADO 31 de cada poste intacto); o `FiosRenderer` com as quedas curtas.

#### 9. `bobina_de_cabo` — a bobina de cabo (o carretel de madeira)
- **Onde:** o pátio das subestações das cidades; a OBRA; o PATIO_DE_CARGA do terminal; o lote SUBESTACAO da indústria; o lixão; deitada
  como mesa na feira e no lixão.
- **Como é:** dois discos de tábua de eucalipto cinza (Ø 20 px) no tambor do meio, os parafusos enferrujados; de pé, 12 px de largura e
  20 px de alto (A); o cabo preto enrolado, ou nada. Deitada, a mesa redonda de 20 × 20 px a 12 px do chão.
- **Variações:** com o cabo; vazia (o cabo levado: o cobre); deitada como mesa, com 1 ou 2 cadeiras de plástico; quebrada (um disco
  caído, as tábuas soltas); rolada, encostada na diagonal; a pequena (Ø 12 px).
- **Raridade:** comum na subestação (1 a 3 em 50% delas); ocasional fora: 20% das obras, 15% dos pátios de carga; a mesa rara (15% das
  feiras, o lixão).
- **O que acrescenta:** liga a energia à lore (a bobina vazia) e dá às subestações o primeiro sinal de gente; a silhueta redonda
  quebra o quadrado do mundo.
- **Por que não existe:** inventário 2.4 e 6.3 (a energia sem objeto solto); o "pátio de bobinas" da metalúrgica
  (`docs/design/estudos/expansao/industriais.md`) é de bobina de aço, outro objeto.
- **Depende de:** o bloco nas Ruínas e a entrada BOBINA no `Material` (como o tambor e os pneus: a obra da subestação a põe, porque a
  decoração não alcança as obras da energia, inventário 5.2); na obra e na feira, o empréstimo (EMP).

### C. A ferrovia (a estação é um escritório, a plataforma e o armazém não têm ambiente: inventário 6.2 e 6.5)

#### 10. `balanca_decimal` — a balança decimal de plataforma
- **Onde:** a ESTACAO (o despacho, ao lado da bilheteria); a PLATAFORMA (debaixo do abrigo); o ARMAZEM (junto da porta do cais); o
  depósito do mercado; a feira (a dos sacos).
- **Como é:** a balança de ferro fundido de pesar carga: a plataforma de chapa xadrez (12 × 10 × 3 px), a coluna atrás (2 × 2 × 18 px)
  com o travessão de latão (10 px: os traços, sem número) e o cursor, os pesos redondos no gancho; 22 px (A). A tinta verde-escura ou
  preta descascando, o latão escuro.
- **Variações:** com os pesos; sem os pesos (2 a 4 espalhados no chão); tombada de costas; a coluna partida, o travessão no chão; com um
  saco de juta largado em cima.
- **Raridade:** ocasional: 60% das estações, 30% dos armazéns, 10% dos depósitos de mercado, 20% das feiras.
- **O que acrescenta:** diz "ferrovia antiga, despacho de carga" sem palavra; o ferro fundido fica de pé quando o resto cai.
- **Por que não existe:** inventário 1.2 (a balança de farmácia), 2.7 (a pequena da banca da feira) e 5.5 (a do hortifrúti, proposta);
  nenhuma balança de carga.
- **Depende de:** a lista da ESTACAO (o ambiente ESPERA está reservado, inventário 5.5; ou só esta linha na lista do escritório da
  estação); as linhas novas da PLATAFORMA (ao ar, como a feira) e do ARMAZEM (a receita do galpão, a proposta do B4).

#### 11. `sinal_de_mastro` — o sinal da via (o mastro de luzes e o semáforo de braço)
- **Onde:** a beira da linha, de 150 a 300 blocos antes de cada estação (a de testa e a parada); a garganta do pátio do terminal; as
  pontas da via de carga.
- **Como é:** o mastro de 4 px (o poste das Ruínas, preto) de 5 blocos, a escada de marinheiro e a plataformazinha no alto; a cabeça de
  6 × 10 px, a caixa preta com 2 ou 3 lentes (Ø 3 px: o verde, o amarelo e o vermelho foscos, apagados) e as palas. Ou o semáforo de
  braço antigo: a pá vermelha de faixa branca (12 × 2 px) no pivô, parada na horizontal ou a 45°.
- **Variações:** o de 3 lentes; o de 2; o de braço (horizontal ou 45°); as lentes quebradas; torto (como o poste torto); caído no lastro,
  a cabeça partida.
- **Raridade:** ocasional: 1 por chegada de estação e 1 ou 2 na garganta (~3 a 5 por linha de metrópole); o caído em 20%.
- **O que acrescenta:** a linha de 400 a 3.000 blocos só tem o trilho, os trens e as passagens; o sinal avisa "a estação vem aí" de longe,
  e o braço parado num ângulo é a cara da ferrovia abandonada.
- **Por que não existe:** inventário 2.8 (o `sinal_da_ferrovia` são as luzes da passagem de nível) e 2.3 (o `semaforo` é o da rua); na
  beira da linha só há o trilho solto, o para-choque e a treliça.
- **Depende de:** o bloco nas Ruínas (o mastro do poste e da escada); o ponto na conta da ferrovia (`Estacoes`, `Terminais`: a s antes
  da estação, do lado de fora, no ombro), escrito pelo `ObrasDoTrilho` depois do trilho, como a cancela.

### D. O aterro e a reciclagem (o aterro só tem o lixo da frente de trabalho; as vilas não têm lugar de lixo: inventário 3.2)

#### 12. `fardo_de_reciclavel` — o fardo de reciclável
- **Onde:** o aterro sanitário (o pátio da administração e a beira da frente de trabalho: o lugar do FARDO do desenho); o lixão; o
  ARMAZEM (junto da porta); o depósito do mercado; o PATIO_DE_CARGA.
- **Como é:** o cubo prensado de 14 × 14 × 12 px, amarrado por 3 arames enferrujados ou cintas pretas (1 px); as faces: as camadas de
  papelão de bordas desfiadas; o mosaico de PET amassado (a transparente, a verde, a marrom, a azul, sem rótulo); as latas cinza-prata
  amassadas; ou o filme leitoso com manchas de cor. Desbotado, a terra nas quinas.
- **Variações:** as quatro matérias; empilhado 2 ou 3; desmanchado (a cinta arrebentada e o conteúdo espalhado com os miúdos do lixo);
  tombado; queimado (o queimado estático, só no lixão).
- **Raridade:** comum no aterro (6 a 20 no pátio de triagem); ocasional fora: 2 a 6 no lixão, 1 a 3 em 25% dos armazéns, 15% dos
  depósitos de mercado.
- **O que acrescenta:** hoje o FARDO do aterro é o entulho; o de verdade conta a reciclagem e põe cor num lugar marrom e cinza.
- **Por que não existe:** corte da 1L (inventário 5.5: "o fardo de reciclável (o galpão de triagem)"; doc 17: "o fardo, fora desta
  rodada, fica o entulho").
- **Depende de:** o bloco nas Ruínas (`BlocosDoAterroSanitario`) e o `Material.FARDO` apontando para ele; as texturas novas; o
  empréstimo no armazém e no mercado (EMP).

#### 13. `carrinho_de_catador` — o carrinho de catador
- **Onde:** as ruas das cidades (no meio-fio, perto das caçambas e das lixeiras); o fundo do mercado e da vendinha; a portaria do
  aterro; o lixão.
- **Como é:** a carroça de mão do reciclador: a caixa de tábua e tela de aço (1,5 bloco de largura, 3 de comprido, os lados de 20 px),
  2 rodas de moto (Ø 10 px) num eixo, o varal comprido de puxar; os lados pintados de azul, vermelho ou amarelo, desbotados, às vezes
  com listras (nenhuma palavra); a carga de papelão amarrado, os sacos de garrafa, a sucata.
- **Variações:** de papelão; de garrafas; de sucata; vazio; tombado com a carga espalhada (a mancha da carga, que a decoração enche);
  sem uma roda.
- **Raridade:** rara: 0 a 2 por metrópole e 10% das vilas; λ ≤ 0,4 por caminhada; nunca dois a menos de 160.
- **O que acrescenta:** uma das figuras mais reconhecíveis das cidades brasileiras; conversa com o lixo e as caçambas (a integração, o
  item 7 do pedido de 16/10/2026) e é um veículo novo sem motor.
- **Por que não existe:** inventário 4.1 e 4.4 (nenhum veículo de tração humana fora a bicicleta).
- **Depende de:** o tipo novo no fim do `TipoDeCarro`; a `Mistura` (a vaga de meio-fio, como a moto); a `Carga` com a mancha nova
  "reciclável"; o modelo no Carros.

#### 14. `lixao_da_vila` — o lixão da vila
- **Onde:** a franja de ~10% das vilas, no fim de uma estrada de terra de 60 a 300 blocos; nunca numa vila a menos de 2.000 de um aterro.
- **Como é:** a área irregular de 30 a 60 × 25 a 50 blocos, sem engenharia: os montes de lixo de 2 a 5 blocos (o lixo compactado à
  mostra, com os sacos, as sacolas e os miúdos por cima: o foco grande da frente de trabalho, reusado); os descartes (a geladeira, o
  fogão, o sofá, o colchão, a TV de tubo, gastos e 70% tombados); os pneus; os montes de entulho; a carcaça de um carro sem rodas; as
  manchas do chão queimado (a queima que já acabou: o queimado estático); a cerca caída; o barraco do catador (pallets e lona
  emprestados); o carrinho de catador e os fardos.
- **Variações:** o pequeno; o grande com o barraco e os fardos; o queimado (40% do chão); o meio coberto pela terra do bioma; o da beira
  da rodovia (sem a estrada de terra).
- **Raridade:** rara: no máximo um a até 512 numa caminhada; λ ≤ 0,12 por caminhada (o teto do aterro). O dado real: o SNIS 2023 (dados
  de 2022; Poder360, 02/08/2024) conta 1.593 municípios com lixão contra 3.085 com aterro sanitário (o estudo da rua, §3.1), 29% dos
  5.570; cortado para ~10% das vilas pela raridade.
- **O que acrescenta:** a vila não tem aterro (só a metrópole sorteia, doc 17); o lixão é o par feio da vila e o lugar onde os móveis e
  os eletrodomésticos aparecem jogados fora.
- **Por que não existe:** o aterro (doc 17) é só das metrópoles; o estudo da rua usou os lixões só como dado.
- **Depende de:** um sítio novo nas Ruínas (o molde do aterro, mais simples: sem terraplenagem, nível 5, lido por ninguém); a decoração
  (o foco grande reusado; os descartes pela receita dos restos, item 6); a carcaça do Carros.

### E. O posto e a rodovia (o pátio do posto e a beira da rodovia não têm nada: inventário 3.2 e 6.3)

#### 15. `gaiola_de_botijoes` — a gaiola de botijões
- **Onde:** o POSTO (encostada na loja, do lado de fora); a VENDINHA e a conveniência (na calçada, encostada na fachada); o pátio da doca
  do MERCADO.
- **Como é:** a gaiola de grade soldada (2 × 1 blocos, 20 px: A), vermelha, amarela ou branca, desbotada, sem marca; a porta com o
  cadeado; dentro, 4 a 8 botijões de 13 kg (o botijão da decoração: um desenho por objeto).
- **Variações:** cheia; pela metade; vazia com a porta arrancada (o gás foi o primeiro a sumir); aberta, os botijões tombados no chão;
  tombada de frente; só a gaiola amassada.
- **Raridade:** ocasional: 45% dos postos, 20% das vendinhas e conveniências, 10% dos mercados; nunca duas na mesma fachada.
- **O que acrescenta:** o posto é o lugar mais visto da estrada (4,78 por caminhada: a auditoria 2A); a gaiola é a cara do comércio
  pequeno do Brasil e o saque dela conta a pressa.
- **Por que não existe:** inventário 1.2 (o `botijao_de_gas` é o solto junto do fogão) e 6.3 (o pátio do posto sem decoração).
- **Depende de:** a peça nova no fim do desenho do posto e da loja nas Ruínas (os 8 arranjos "usam as mesmas peças": a peça nova pede a
  prova do limite do hash) ou a capacidade nova FACHADA (o encostado na parede de fora, na calçada do lote); o botijão emprestado.

#### 16. `borracharia_de_estrada` — a borracharia de beira de estrada
- **Onde:** a beira das rodovias, entre as cidades.
- **Como é:** o barraco de 5 a 7 × 4 a 5 blocos e 3 de alto, de tábua morta, chapa enferrujada ou tijolo sem reboco, o telhado de chapa,
  a frente aberta. A placa é o pneu comum (a arte do 1L) pintado de branco, pendurado num poste de madeira na beira da pista: o sinal
  que todo brasileiro lê, sem palavra. O pátio de terra com as pilhas de pneus e o tambor; dentro, a receita da oficina do posto e o
  compressor.
- **Variações:** de tábua; de chapa; de tijolo à vista; desabada (o telhado no chão, o pneu-placa caído); com a carcaça de um carro no
  pátio; só o pneu-placa e o chão de terra.
- **Raridade:** ocasional: 1 a cada 8 a 15 km de rodovia (λ ~0,8), nunca a menos de 600 de um posto, de outra ou de uma cidade.
- **O que acrescenta:** a construção mais comum da beira de estrada brasileira, um lugar novo entre os postos.
- **Por que não existe:** inventário 3.2 ("rodovia... não (fora do posto...)") e 6.6 (os lugares que faltam: o pedágio, o posto
  policial; não a borracharia).
- **Depende de:** o lugar novo na `PlantaDaRodovia` (o molde do posto), o desenho pequeno e o tipo novo no fim do `Predio.Tipo`
  (BORRACHARIA) com a linha no `Ambiente.POR_NOME` (a OFICINA de hoje); o pneu-placa é o pneu comum pintado.

#### 17. `defensa_metalica` — a defensa metálica (o guard-rail)
- **Onde:** as pontes da rodovia e da avenida; os aterros altos (o asfalto a 3 ou mais do chão cru); as curvas fechadas; parte dos
  canteiros de avenida.
- **Como é:** a lâmina em W (4 px de alto, a 8 px do chão), galvanizada com os escorridos de ferrugem, nos postes de perfil C (2 × 2
  px) a cada bloco; as pontas enroladas para o chão. Emenda como a cerca.
- **Variações:** inteira; amassada para fora (a cena nova do carro batido nela); arrancada (2 a 6 faltando, um pedaço pendurado na
  encosta); a lâmina no chão, os postes de pé; os postes tortos; a ferrugem forte.
- **Raridade:** comum na estrutura, nunca em todas: 80% das pontes, 60% dos aterros altos, 15% das curvas, 10% dos canteiros; o estado
  a cada trecho de 4 a 12 (o amassado 8%, o arrancado 6%).
- **O que acrescenta:** a peça mais comum de uma estrada de verdade, e uma cena nova de carro batido.
- **Por que não existe:** inventário 6.6 ("conferido... que não existe nenhum bloco nem desenho de... guard-rail").
- **Depende de:** o bloco nas Ruínas (o painel que emenda); a `Estrada` (o greide alto e as pontes; nenhum bloco da pista muda); o
  Carros para a cena (o molde do `NoPoste`).

#### 18. `cerca_e_porteira` — a cerca de arame farpado e a porteira
- **Onde:** a beira das rodovias entre as cidades (fora das zonas delas), a 8 a 20 do eixo; a porteira com a estrada de terra.
- **Como é:** os mourões de eucalipto cinza rachado (4 × 4 × 20 px) a cada 3 blocos, com 3 ou 4 fios de arame farpado (1 px, as farpas
  a cada 2 px). A PORTEIRA: o portão de fazenda de 4 blocos, de tábua com a diagonal, nos mourões grossos de 6 px; a estrada de terra
  que entra de 20 a 80 blocos no ermo e some (ou chega à ruína solta mais perto: a casa da fazenda); em 20%, o estrado do leite (o
  tablado de 1 × 2 blocos com 1 a 3 latões de alumínio vazios e amassados, 6 × 6 × 10 px).
- **Variações:** inteira; caída (os mourões deitados, o arame no chão); arrebentada; só os mourões; a porteira aberta, fechada, caída
  ou só os batentes; com o estrado dos latões.
- **Raridade:** comum: a cerca em ~30% dos km de rodovia entre as cidades, de um lado (10% dos dois); a porteira a cada 600 a 1.500
  blocos de cerca (λ ~1 por caminhada).
- **O que acrescenta:** a cerca conta que ali houve pasto e lavoura antes da mineração destruir o resto (a lore); a porteira com a
  estrada que some no ermo é o convite a explorar ("sempre tem mais o que explorar", o objetivo mestre de 16/10/2026).
- **Por que não existe:** inventário 3.2 (a rodovia sem objeto solto) e 6.6 (a fazenda não existe: aqui só a cerca e a porteira); a
  concertina (2.6) é o rolo das muralhas.
- **Depende de:** uma obra linear nova nas Ruínas, no molde da `RedeDaRodovia` (os pedaços, o lado, o sorteio próprio); os mourões fogem
  dos postes, das placas, dos postos e das passagens; o bloco do arame, a porteira (o molde da cancela); a estrada lê as ruínas soltas
  perto (`PlantaDaRuina`).

#### 19. `cruz_de_beira_de_estrada` — a cruz de beira de estrada (e a capelinha)
- **Onde:** o acostamento das rodovias (perto das curvas, das pontes e de parte dos batidos no poste); a entrada das vilas.
- **Como é:** a cruz branca de madeira ou de cano (4 × 20 px, os braços de 10 px) num montinho de pedras, a coroa de flores de plástico
  desbotadas pendurada; às vezes duas ou três. Ou a capelinha: a casinha de 1 bloco (20 px) de concreto ou tijolo com o telhadinho, o
  nicho vazio de vidro quebrado (nenhuma imagem, nenhum rosto), os tocos de vela apagados e as flores secas. Nenhum nome, nenhuma data.
- **Variações:** uma cruz; duas ou três; caída, as flores espalhadas; sem tinta (a madeira cinza); a capelinha inteira; a capelinha sem
  o vidro, a cera escorrida.
- **Raridade:** rara: 1 a cada 15 a 25 km de rodovia (λ ~0,5); metade perto de uma curva, de uma ponte ou de um batido no poste; a
  capelinha em 25%.
- **O que acrescenta:** a marca mais triste e mais brasileira da estrada: quem morreu antes do fim do mundo, que apagou o resto.
- **Por que não existe:** inventário 2.15 (as cruzes são as da igreja, desenho) e 3.2 (a rodovia sem objeto solto).
- **Depende de:** o bloco nas Ruínas (a peça do acostamento, como as placas da `Sinalizacao`); a posição dos batidos (`NoPoste`, só
  lida).

#### 20. `outdoor` — o outdoor
- **Onde:** a beira das rodovias na chegada das metrópoles (de 300 a 1.500 além do raio); os lotes vazios da metrópole; o telhado dos
  edifícios baixos e dos galpões.
- **Como é:** o painel de 8 × 3 blocos na armação de viga, em 1 ou 2 pernas de 3 a 5 blocos, a passarela de grade com as luminárias
  apagadas (emprestadas); a imagem na lona, desbotada até o pastel, só pictograma e forma (a silhueta de um carro, de uma garrafa, de uma
  casa, de um telefone, o sol sobre os morros, um campo de cor), rasgada em tiras, as camadas velhas aparecendo. Em 24 texturas de 16 ×
  16 por código (uma por bloco da face).
- **Variações:** a imagem inteira; rasgada, as tiras penduradas; as camadas velhas (os retalhos de cor); em branco; só a armação; tombado
  (a armação no chão, a lona embolada).
- **Raridade:** ocasional: 1 a 3 por chegada de metrópole (em 50% das rodovias), 15% das chegadas de vila, 4% dos lotes vazios, 2% dos
  telhados de edifício de até 6 andares; ~1 a 2 por caminhada.
- **O que acrescenta:** a maior superfície de imagem possível sem palavra; muda a chegada da cidade e conta o consumo que acabou.
- **Por que não existe:** inventário 6.6 ("conferido... que não existe nenhum bloco nem desenho de... outdoor").
- **Depende de:** o desenho nas Ruínas (a viga e o poste que existem; os blocos da face); o lugar na `PlantaDaRodovia` (o molde do
  posto) e o fim do desenho dos lotes e telhados; as 4 a 6 imagens aprovadas pelo dono.

### F. O banco (o cofre fica vazio; a porta é a de vidro de sempre: inventário 1.3 e 2.7)

#### 21. `porta_giratoria` — a porta giratória do banco
- **Onde:** a entrada do BANCO, no lugar da porta de vidro de hoje, em 60% dos bancos.
- **Como é:** o cilindro de 2 × 2 blocos e 3 de alto, a base e a cobertura de inox, as 3 ou 4 folhas de vidro (a vidraça fumê da 2G), o
  quadro do detector; ao lado, na parede de dentro, o porta-objetos (a caixinha de inox com as portinholas).
- **Variações:** inteira e travada; o vidro trincado ou estilhaçado (os estágios da 2G); só o cilindro (as folhas arrancadas); caída
  para dentro; arrombada (o aço amassado); o porta-objetos aberto.
- **Raridade:** comum no banco (60%).
- **O que acrescenta:** a assinatura do banco brasileiro, de dentro e de fora; quebra a forma repetida do banco (28%: o estudo da
  repetição) e conta a segurança que não serviu de nada.
- **Por que não existe:** doc 08 ("O BANCO") e inventário 2.7: a porta é "a PORTA DE VIDRO QUEBRADA (duas folhas...)".
- **Depende de:** a peça nova no fim do desenho do banco (`PrediosDoComercio`, com o sorteio próprio; as provas de antes rodam com o
  `semComercio`, e o limite é o `ComercioNaCidadeTest`); o multibloco (o molde da porta do cofre); a vidraça da 2G.

#### 22. `cedulas_espalhadas` — o dinheiro que não vale nada
- **Onde:** o cofre do BANCO; os CAIXAS; o pé do caixa eletrônico arrancado; o carro-forte arrombado (item 23); a sala saqueada da
  agência.
- **Como é:** a camada passável de 1 px: as notas (3 × 2 px) nas cores do dinheiro (o azul, o roxo-marrom, o verde, o laranja, o
  vermelho), sem rosto, sem número e sem letra (só os blocos de cor e o oval claro da marca d'água); soltas e em maços com a cinta;
  desbotadas, misturadas com os papéis.
- **Variações:** poucas; muitas, cobrindo o chão do cofre; os maços empilhados; com os malotes do B3 (se feitos); com a papelada.
- **Raridade:** ocasional: o cofre de 35% dos bancos, os caixas de 15%, o pé de 20% dos caixas eletrônicos arrancados; sempre no
  carro-forte arrombado.
- **O que acrescenta:** a moeda agora é a energia (a lore): o dinheiro largado no chão do cofre explica o mundo sem uma palavra.
- **Por que não existe:** inventário 2.7 e 1.3 (o cofre só tem as gavetas; "nem os móveis nem o loot entram"); 5.5 (os malotes do B3
  são sacos vazios); as camadas de papel são folhas brancas.
- **Depende de:** o cofre como lugar da camada (hoje não é cômodo: a exceção no `Interiores`); a textura nova; o pé do caixa eletrônico
  pela calçada (`LixoNasRuas`).

#### 23. `carro_forte` — o carro-forte (e o arrombado da estrada)
- **Onde:** a frente do BANCO (na marquise); a rua do comércio da metrópole; a rodovia (a cena do arrombado).
- **Como é:** o caminhão blindado de valores: o baú médio (3 × 7 blocos, 3,5 de alto, o molde do caminhão baú) cinza, branco ou preto
  com uma faixa escura, sem logo nem letra; as janelinhas grossas, as seteiras redondas, a porta de trás pesada, os para-choques
  reforçados; a ferrugem e os amassados de sempre.
- **Variações:** parado inteiro; a porta de trás aberta com os malotes no chão; o ARROMBADO (a porta de trás arrancada a 1 a 3 blocos, a
  lateral rasgada, o queimado estático em volta da porta e no asfalto, as cédulas na pista, os furos de bala na lataria como nas placas,
  em 40% a viatura batida atrás; nenhuma arma); capotado no acostamento; as cores (50, 30 e 20%).
- **Raridade:** rara: 5% dos bancos; a cena raríssima, 1 a cada 60 a 80 km de rodovia (λ ~0,15), nunca a menos de 1.000 de outra cena
  rara da estrada.
- **O que acrescenta:** um veículo de rua que ninguém viu, com uma cena que conta a história inteira (o roubo, a fuga, o dinheiro largado
  porque já não valia nada): a integração veículo + decoração.
- **Por que não existe:** inventário 4.1 (o SERVICO tem a viatura, a ambulância e o bombeiro) e 4.4.
- **Depende de:** o tipo novo no fim do `TipoDeCarro` (SERVICO) e o modelo; a `Carga` com a mancha "cédulas" (o item 22); a cena na
  `Frota` (o molde do batido no poste).

### G. A feira (8 itens, todos de caixa e lixo: inventário 6.4)

#### 24. `moenda_de_cana` — a garapeira
- **Onde:** a FEIRA (a barraca da garapa); raramente a calçada da praça da vila.
- **Como é:** o quadro de ferro fundido com os três rolos no cavalete (1 bloco, 20 px: A), o volante grande (Ø 14 px) com a manivela, a
  bica seca, a caixa do motor; verde ou vermelha, desbotada e enferrujada. Ao lado, o feixe de cana seca (os paus cor de palha
  amarrados) e o monte de bagaço seco.
- **Variações:** com o feixe encostado; sem o motor (levaram); tombada, o volante solto; a manual (só o volante e a manivela); o bagaço
  espalhado em volta.
- **Raridade:** ocasional: 50% das feiras (a feira já é de 15% das vilas); fora dela, quase nunca.
- **O que acrescenta:** o objeto que só a feira brasileira tem, com uma silhueta (o volante) que se lê de longe.
- **Por que não existe:** inventário 1.2 e 2.7 (a banca, a lona, os caixotes, os engradados, as cadeiras e o carrinho); o B3 (5.5) só
  propôs o botijão e o carrinho de pipoca para a feira.
- **Depende de:** a lista da FEIRA (o ao ar de hoje); o modelo e as texturas.

#### 25. `guarda_sol` — o guarda-sol de bar e de feira
- **Onde:** a calçada do BAR e da LANCHONETE (com a mesa de bar e as cadeiras de plástico debaixo: a calçada do boteco); a FEIRA (no
  beco); o quintal (item 37).
- **Como é:** o mastro de 2 px no pé redondo de concreto (Ø 8 px), o pano de Ø 40 px (2,5 blocos) em gomos a 36 px do chão, vermelho,
  amarelo, azul, verde ou branco, desbotado e sem marca (a cerveja some); fechado, dobrado no mastro (2 blocos).
- **Variações:** aberto; aberto rasgado (as varetas à mostra); fechado; tombado no chão, aberto de lado; só as varetas; sem o pé,
  deitado.
- **Raridade:** ocasional: 25% dos bares e lanchonetes (1 ou 2), 30% das feiras (1 a 3), 3% dos quintais; o tombado em 35%.
- **O que acrescenta:** cor e uma silhueta redonda no comércio de rua; a mesa de plástico na calçada debaixo do guarda-sol é uma das
  imagens mais brasileiras que existem, e hoje o bar acaba na porta.
- **Por que não existe:** inventário 2.2 (o toldo é a lona da parede), 2.7 (a lona é o teto da barraca) e 5.2 (a decoração não põe nada
  na calçada fora o lixo).
- **Depende de:** o modelo grande (a colisão só no pé); a capacidade nova CALÇADA DA LOJA (o ao ar defronte do bar e da lanchonete,
  fora do caminho e da cota do lixo); a QUINTAL; na feira, o ao ar de hoje.

### H. A escola e a praça (o parquinho é sempre o mesmo trio: o B6 e o inventário 6.4)

#### 26. `mesa_de_pingue_pongue` — a mesa de pingue-pongue de concreto
- **Onde:** o pátio da ESCOLA (a galeria e a quadra); a PRACA e o PARQUE.
- **Como é:** o tampo de 30 × 15 px a 12 px do chão (2 × 1 blocos: D), verde desbotado para o verde-cinza, as linhas brancas gastas, nos
  dois pés grossos de concreto; a rede de chapa perfurada.
- **Variações:** inteira; sem a rede; rachada ao meio (uma metade caída, inclinada); a tinta toda saída; com os miúdos do lixo em cima.
- **Raridade:** ocasional: 35% das escolas, 25% das praças, 50% dos parques; nunca duas na mesma praça.
- **O que acrescenta:** a peça mais comum dos pátios e das praças públicas do Brasil; não tomba nem some.
- **Por que não existe:** inventário 1.2 (a `mesa_de_jogos` é o tabuleiro) e 5.5 (o pebolim do B3 é de bar).
- **Depende de:** a lista do item (o pátio coberto já é cômodo; a quadra e a praça pelo ao ar); o modelo de 2 blocos (o molde da
  sinuca).

#### 27. `tabela_de_basquete` — a tabela de basquete
- **Onde:** a quadra da ESCOLA; o pátio do sol do PRESIDIO (a quadra); a quadra do PARQUE.
- **Como é:** a tabela (16 × 12 px) de compensado branco rachado, de acrílico encardido ou de chapa furada, o quadrado pintado (só as
  linhas), o aro laranja (Ø 9 px) torto e sem rede, no poste de aço de 4 px em L de 3 blocos, na linha do fundo.
- **Variações:** sem a rede; o aro torto para baixo; a tabela partida, só o aro; o poste torto; caída (o poste deitado na quadra); a do
  presídio, de chapa furada com a rede de corrente.
- **Raridade:** comum nas quadras: 60% das de escola (1 ou 2), 70% dos pátios do sol, 40% das de parque; caída em 15%.
- **O que acrescenta:** a silhueta vertical que diz "quadra" de longe, e o primeiro objeto do pátio do sol do presídio (inventário 6.1).
- **Por que não existe:** inventário 2.15 (a quadra tem as traves e o alambrado; o pátio do sol, a quadra, o alambrado e a concertina).
- **Depende de:** a peça no fim do desenho da quadra nas Ruínas (a escola, o presídio, o parque), com o sorteio próprio e a prova do
  limite; o bloco (o molde do cotovelo das juntas do poste).

#### 28. `pneus_pintados_enterrados` — o parquinho de pneu
- **Onde:** o pátio de terra e a beira da quadra da ESCOLA; a PRACA da vila; o PARQUE.
- **Como é:** fileiras de 3 a 7 pneus de pé, metade enterrada (7 px à mostra), cada um de uma cor viva (o amarelo, o vermelho, o azul, o
  verde, o branco), desbotada e lascada. É o mesmo pneu comum do 1L, só pintado e meio enterrado.
- **Variações:** a fileira reta; o arco; a minhoca em zigue-zague; um que falta (o buraco na fila); um arrancado ao lado; as cores quase
  brancas.
- **Raridade:** ocasional: 30% das escolas e 15% das praças de vila; quando há os pneus, sai uma peça do trio do parquinho.
- **O que acrescenta:** a marca das escolas e das creches públicas do Brasil; quebra o trio repetido com cor.
- **Por que não existe:** inventário 1.7, ponto 4: o pneu já tem 2 a 3 desenhos e "ideia nova não cria um quarto" — por isso é o pneu
  comum num estado novo; nenhum pneu assim existe.
- **Depende de:** um bloco da decoração com o modelo e a textura do pneu comum, descido meio bloco (o molde da meia-laje, o `uvdy`), e a
  tinta em 6 cores; a escola e a praça ao ar; a receita do parquinho que troca uma peça.

#### 29. `parquinho_quebrado` — o balanço, o escorregador e a gangorra quebrados
- **Onde:** a PRACA e o PARQUE; o pátio da ESCOLA.
- **Como é:** os três brinquedos (hoje IG: não tombam) ganham o terceiro estado, desenhado quebrado: o balanço com um assento pendurado
  por uma corrente só, ou sem os assentos (os tocos de corrente); o escorregador só com a escada, ou com a rampa caída ao lado; a
  gangorra com a tábua partida em duas junto do eixo, ou só o eixo. A ferrugem forte, a tinta saída.
- **Variações:** as seis formas; o trio desmontado (1 ou 2 peças de pé); o pórtico do balanço tombado; tudo sem tinta.
- **Raridade:** comum: 45% dos parquinhos com 1 ou 2 peças quebradas; com o sorteio de 1 a 3 de 5 do B6, nenhum igual na caminhada.
- **O que acrescenta:** exatamente a variação que cria decoração nova que o dono pediu, no lugar mais repetido da praça.
- **Por que não existe:** inventário 1.2 (os três são IG, sempre juntos num 5 × 5); nenhum estado quebrado.
- **Depende de:** os modelos no `lab/gera_decoracao.py` (o estado `tombado`, que os três não usam, vira o quebrado, com o desenho
  próprio); as formas a mais pela variante (VAR); a receita do B6.

#### 30. `bandeirinhas` — a festa junina que não aconteceu
- **Onde:** a quadra e o pátio da ESCOLA (a cena); a rua da vila (os cordões de casa a casa); a praça da vila.
- **Como é:** o barbante de 1 px com as bandeirinhas de papel de 3 × 3 px a cada 2 px, de muitas cores, desbotadas, umas faltando,
  outras rasgadas, de parede a parede ou de poste a poste, com a flecha de 1 a 2 blocos. A cena: a quadra cruzada por 4 a 8 cordões, 2 a
  4 barraquinhas (a banca e a lona da feira emprestadas), as cadeiras de plástico em fileira e, se o dono quiser, a lenha empilhada da
  fogueira, nunca acesa.
- **Variações:** o cordão colorido; desbotado; partido, pendurado de um lado; caído e embolado; só o barbante; a cena da rua (3 a 6
  cordões atravessando a rua).
- **Raridade:** raríssima: 3% das escolas, no máximo uma por cidade; a da rua em 1% das vilas; λ ≤ 0,15; o cordão só existe na cena.
- **O que acrescenta:** cor no mundo cinza e uma história (a festa preparada que nunca aconteceu); a imagem mais brasileira de escola e
  de rua de bairro.
- **Por que não existe:** inventário 2.2 (a `bandeira` é a do mastro), 2.6 (o `varal` é o de roupa), 5.5 (nenhuma cena de festa no B5) e
  1.4 (a única cena feita é a sala saqueada).
- **Depende de:** o bloco do cordão (o molde do varal: de parede a parede, no ar, sem colisão; de poste a poste); o `SAL_CENAS` da parte
  2 (no máximo uma por prédio); a quadra ao ar; a rua da vila pelo plano das ruas.

### I. A igreja (9 itens: inventário 6.4)

#### 31. `confessionario` — o confessionário
- **Onde:** a nave da IGREJA, numa parede lateral, a frente para o corredor.
- **Como é:** a cabine de madeira escura envernizada (2 × 1 blocos: D, 28 px: A): a do padre com a porta e a cortina e, ao lado, o
  genuflexório com a treliça; o telhadinho com a moldura; o verniz rachado; sem símbolo (como o altar).
- **Variações:** com a cortina (o roxo ou o vinho desbotado); a cortina rasgada; a porta arrancada no chão; tombado de costas; a cabine
  sem o genuflexório; a madeira rachada e comida.
- **Raridade:** ocasional: 40% das igrejas (as de nave de 12 ou mais de fundo), uma por igreja.
- **O que acrescenta:** o maior móvel de madeira da igreja, com a silhueta própria, numa nave que é sempre bancos e altar.
- **Por que não existe:** inventário 1.2 (o banco, o altar, o ambão, o castiçal, a pia batismal; na sacristia, o armário e a cadeira).
- **Depende de:** a receita da igreja (a CORRIDA na parede lateral, fora do corredor e da frente do altar); o modelo D com o bloco de
  cima.

#### 32. `velario` — o velário apagado
- **Onde:** a nave da IGREJA, perto da porta da frente ou num canto.
- **Como é:** a estante de ferro de 1 bloco e 16 px: 3 degraus inclinados, cada um com 5 copinhos de vidro (2 × 2 px, o vermelho e o
  transparente, sujos) com os tocos de cera; a cera escorrida e congelada pelos degraus; na parede acima, a mancha de fuligem (o
  queimado estático). Nada aceso.
- **Variações:** cheio de tocos; vazio; tombado, os copinhos quebrados no chão; a fuligem na parede; as velas derretidas direto no chão
  de um canto, sem a estante.
- **Raridade:** comum na igreja: 55% delas; a fuligem em 40%.
- **O que acrescenta:** o que mais diz "aqui rezavam": a última vez que alguém pediu alguma coisa ali, sem fogo nenhum.
- **Por que não existe:** inventário 1.2 (o `castical` é o do altar); nenhum velário.
- **Depende de:** a receita da igreja; a fuligem como de parede (CIMA, sem colisão); as texturas da cera e do copinho.

### J. O presídio por dentro (a administração e a revista recebem a receita da cela: inventário 6.5)

#### 33. `comodos_do_presidio` — a administração, a revista, a enfermaria e a oficina
- **Onde:** o PRESIDIO: a administração de 2 andares (à esquerda da eclusa), a revista (à direita), o 2º andar da administração (a
  enfermaria) e um cômodo grande do térreo de um pavilhão (a oficina).
- **Como é:** a decoração passa a saber os cômodos do presídio pelo desenho: a ADMINISTRACAO com a receita do escritório e a diretoria
  (a cadeira de diretor da parte 2); a REVISTA com o balcão atravessado, a cadeira em longarina dos visitantes, as cestas e as caixas dos
  pertences (e o pórtico do B3, se feito); a ENFERMARIA do presídio com a receita da enfermaria, menor (2 a 4 camas, o armário de
  remédios, o biombo); a OFICINA com as máquinas de costura em fileira (item 34), as bancadas, as caixas e os engradados. Quase nada de
  arte nova.
- **Variações:** a administração com a diretoria; a revista com o pórtico; a enfermaria (50%); a oficina de costura (60%) ou de
  marcenaria (40%: as bancadas e as tábuas); a sala saqueada na administração (a mesma regra rara).
- **Raridade:** comum, porque define o cômodo: a administração e a revista em todo presídio; a enfermaria em 50%, a oficina em 70%; cada
  móvel nos 20 a 60% da regra.
- **O que acrescenta:** hoje o jogador entra na sala do diretor e acha celas de grade; isto conserta o presídio por dentro com o que já
  existe.
- **Por que não existe:** os nomes ADMINISTRACAO, REVISTA e PARLATORIO estão reservados e nunca foram feitos (inventário 5.5); a
  enfermaria e a oficina do presídio são novas. ⚠ A divergência 2 do inventário (1.7) fica para o dono decidir antes: o doc 14 diz "a
  cama de solteiro e a privada" e a administração e a revista sem móvel; o código põe o beliche e as celas de grade (a trava de
  coerência).
- **Depende de:** o contrato novo nas Ruínas (o `PrediosDoPresidio` publica os retângulos da administração, da revista e dos pavilhões,
  como já publica o `patioDosVeiculos`); as linhas no `Interiores.ambientes` (o PRESIDIO deixa de ser CELA em todo cômodo); o item 34.

#### 34. `maquina_de_costura` — a máquina de costura
- **Onde:** a OFICINA do presídio (item 33); o canto dos ajustes da LOJA DE ROUPA; o QUARTO e a SALA da casa (a costureira do bairro).
- **Como é:** dois desenhos (a variante): a industrial (a mesa de fórmica no pé de aço, o tampo de 16 × 10 px a 12 px, a cabeça de 8 ×
  5 × 4 px preta ou bege, o motor embaixo, o porta-carretel) e a de pedal antiga (o pé de ferro fundido vazado, o tampo de madeira, a
  cabeça preta com os frisos dourados sem letra, o pedal de grade e a roda). Sem marca.
- **Variações:** a industrial; a de pedal; a cabeça caída no chão; tombada; com os retalhos de pano no chão (a camada colorida); coberta
  com um pano.
- **Raridade:** comum na oficina do presídio (4 a 10 em fileira); ocasional na loja de roupa (25%); rara na casa (3% dos quartos e
  salas).
- **O que acrescenta:** a oficina que o pedido citou; e na casa, um objeto de família que não é o de sempre (o quarto repete em 0,541: a
  auditoria 2A).
- **Por que não existe:** inventário 1.2 (nenhuma máquina de costura).
- **Depende de:** a variante desenhada (VAR, 2 desenhos); o item 33; as listas da loja de roupa e da casa.

#### 35. `riscos_na_parede` — a contagem dos dias
- **Onde:** a CELA (do presídio e da delegacia); as cenas do abrigo e do acampamento do B5, se feitas; a parede ao lado da porta do
  quarto da casa (as marcas de altura).
- **Como é:** o decalque de 12 × 10 px no bloco de cima do piso: os grupos de quatro riscos cortados por um na diagonal, em 1 a 6
  fileiras, brancos (riscados na tinta) ou pretos (a carvão). Na casa, os tracinhos horizontais da altura das crianças, a três alturas,
  sem número.
- **Variações:** poucos; a parede cheia; a giz; a carvão; as marcas de altura; apagados pela metade.
- **Raridade:** ocasional: 30% das celas; 4% dos quartos de casa; sempre nas cenas do abrigo.
- **O que acrescenta:** um decalque barato que conta o tempo de alguém ali: a cela vira lugar com história.
- **Por que não existe:** inventário 1.2 (o `quadro_na_parede` são manchas de cor) e 6.4 (a cela tem 6 móveis).
- **Depende de:** o de parede (CIMA, sem colisão: a capacidade da parte 2), com a parede de verdade atrás; a textura por código.

#### 36. `corda_de_lencois` — a fuga pela muralha
- **Onde:** o PRESIDIO: a muralha (por dentro e por fora), a janela gradeada de uma cela do pavilhão, a cerca de fora.
- **Como é:** a corda de lençóis amarrados (a faixa de pano de 4 px, branca, azul ou listrada, um nó a cada bloco) pendurada do alto da
  muralha (presa na concertina) ou da janela de uma cela até o chão, de 4 a 8 blocos; o colchão aprovado (a mesma arte) dobrado por cima
  da concertina, o arame amassado debaixo; no pé, outro colchão no chão e a grade da janela entortada.
- **Variações:** a corda da cela até o pátio; a corda pela muralha com o colchão na concertina; só o colchão na cerca de fora; a corda
  partida (o pedaço de baixo no chão); junto do rombo da fuga (que 40% dos presídios têm).
- **Raridade:** raríssima: uma cena em 25% dos presídios; o presídio já é raro (0,374 por círculo de 5 km: a auditoria 2A): λ ~0,05.
- **O que acrescenta:** a história mais forte de um presídio abandonado, que casa com o rombo que o desenho já tem.
- **Por que não existe:** inventário 2.15 (o rombo é desenho) e 5.4 (o colchão no chão está aprovado; o dobrado sobre o arame é novo).
- **Depende de:** o bloco da corda (o pendurado na face da parede, o molde da escada de mão do jogo); o estado dobrado do colchão; o fim
  do desenho do presídio nas Ruínas, com o sorteio próprio (a decoração não alcança a muralha de fora).

### K. A casa e a rua (os quintais e as lajes sem nada; a calçada só com o ponto, os postes e o lixo: inventário 6.3)

#### 37. `churrasqueira` — a churrasqueira
- **Onde:** o quintal da CASA e do SOBRADO (o fundo do lote); a laje com mureta; o fundo do BAR.
- **Como é:** três desenhos: a de alvenaria (a caixa de tijolo queimado de 1 bloco, a grelha preta a 10 px, a coifa e o cano até 24 px:
  A); a pré-moldada de concreto cinza com a chaminé em pirâmide; a de tambor (o tambor das Ruínas cortado ao meio no comprido, em pernas
  de vergalhão). Todas apagadas: o carvão morto e a cinza dentro, a fuligem na coifa.
- **Variações:** as três; a de tambor tombada; a de alvenaria desmoronada (os tijolos no chão, a grelha solta); com o espeto e a grelha
  largados em cima.
- **Raridade:** ocasional: 20% dos quintais de 2 ou mais de fundo, 10% das lajes de sobrado, 15% dos fundos de bar.
- **O que acrescenta:** o objeto mais brasileiro da casa, num quintal que hoje não tem nada.
- **Por que não existe:** inventário 1.2 (o fogão e o industrial são da cozinha), 6.3 (os quintais e as lajes) e 5.2 ("Não sabe hoje:
  ... pôr no telhado ou no quintal").
- **Depende de:** a capacidade nova QUINTAL e LAJE (o ao ar dentro do lote, fora das paredes; o topo da laje com mureta: a regra do
  `Comodos.aoAr`); o tambor emprestado na forma.

#### 38. `banca_de_jornal` — a banca de jornal
- **Onde:** a calçada das avenidas da metrópole (perto das esquinas e da rotatória); a praça da vila.
- **Como é:** a banca de chapa pintada (2 × 3 blocos, 3 de alto), verde, azul-escuro ou cinza, desbotada, a ferrugem embaixo; a
  marquise; as abas que abrem para cima; dentro, as prateleiras em degrau com os montes de jornal (a arte do `jornal_no_chao`, sem
  letra) e as revistas (retângulos de cor); o balcãozinho, o cadeado.
- **Variações:** fechada; aberta e saqueada (os jornais e as revistas no chão em volta: o foco); arrombada (uma aba no chão); tombada na
  calçada; queimada (o queimado estático); só a armação.
- **Raridade:** ocasional: 1 a cada 6 a 10 quarteirões de avenida (~6 a 12 por metrópole); 30% das vilas; nunca duas a menos de 80.
- **O que acrescenta:** uma estrutura de rua que se lê de longe; o jornal velho em volta casa com o lixo de verdade que o dono pediu.
- **Por que não existe:** inventário 6.6 ("conferido... que não existe nenhum bloco nem desenho de... banca de jornal").
- **Depende de:** a peça grande de rua no `Mobiliario` das Ruínas (o molde do abrigo do ônibus, com as reservas da `Sinalizacao`); o
  foco do `LixoNasRuas` em volta; as texturas.

#### 39. `preso_no_fio` — a pipa e o tênis no fio
- **Onde:** os fios da rede de madeira na zona das vilas (o meio do vão); o alto dos postes das ruas da vila; as árvores mortas da praça
  e dos canteiros.
- **Como é:** a pipa (o losango de papel de 8 × 10 px, desbotado e rasgado, as varetas em cruz, a rabiola de 6 a 12 px de plástico)
  enroscada no fio com a linha dando voltas; o par de tênis pendurado pelos cadarços (4 × 2 × 2 px cada, sem marca); a sacola presa (a
  arte da sacola rasgada).
- **Variações:** a pipa inteira; só a armação; a pipa na árvore morta; o tênis; a sacola; a linha da pipa pendurada até o chão.
- **Raridade:** rara de propósito: 1 a cada 1.500 a 3.000 blocos de fio perto das vilas (~1 por caminhada); 15% das praças (na árvore);
  nunca duas no mesmo vão.
- **O que acrescenta:** o detalhe que surpreende e faz o jogador olhar para cima (a pipa é a brincadeira de rua do Brasil).
- **Por que não existe:** inventário 2.4 (os fios, nada preso neles) e 1.2 (a sacola é miúdo do chão).
- **Depende de:** o `FiosRenderer` com o enfeite no vão (o BE guarda o tipo e o ponto t; um quad na parábola, o molde do partido
  pendurado); o bloco pequeno sem colisão para o poste e a árvore.

#### 40. `barricada_dos_moradores` — a rua fechada com o que havia
- **Onde:** uma rua de vila (não a avenida), perto da borda, na chegada de uma rodovia; raramente uma rua do anel de fora da metrópole.
- **Como é:** a parede atravessada de calçada a calçada (9 blocos), de 1 a 2 de alto: 1 ou 2 carros (capotado, de lado), os móveis das
  casas (o sofá, a geladeira, o guarda-roupa, a mesa, tombados e gastos), os pallets, as pilhas de pneus, os tambores, um painel de
  alambrado, um portão de casa arrancado, os sacos de areia num trecho, o colchão de pé, o entulho; uma passagem de 1 ou 2 num lado; o
  lixo em volta.
- **Variações:** a dos carros; a dos móveis; a dos pneus e tambores; rompida (um carro empurrado, os móveis espalhados na pista); dupla
  (duas linhas a 6 blocos).
- **Raridade:** raríssima: 6% das vilas, no máximo uma; nunca na vila com o bloqueio policial (25% delas) nem a menos de 400 de um
  bloqueio militar; λ ≤ 0,15.
- **O que acrescenta:** os bloqueios de hoje são da polícia e dos militares; este conta que as pessoas tentaram se defender sozinhas — a
  integração veículo + decoração na rua, com peças que já existem.
- **Por que não existe:** inventário 5.5 (o "cômodo barricado" do B5 é dentro de uma sala) e 2.6 e 3.2 (os bloqueios são da polícia e
  dos militares).
- **Depende de:** a conta dos bloqueios policiais (`Bloqueios`) com um tipo novo (as reservas para a `Frota`, as recusas de hoje); o
  Carros (o molde do `NoBloqueio`); a decoração com os móveis grandes na pista (o `LixoNasRuas` já põe na sarjeta e no meio da pista).

## 3. As capacidades novas que as ideias pedem

| capacidade | o que é | os itens |
|---|---|---|
| OBRA | o ambiente do ESQUELETO (a linha no `Ambiente.POR_NOME`; o `Comodos` já acha o piso com a laje) | 1, 2, 3, 9 |
| RESTOS | o ambiente do MURO, ao ar (o `Comodos.aoAr`), com a receita SOLTO junto do entulho | 6, 14 |
| ESTACAO, PLATAFORMA e ARMAZEM | a lista da estação (a ESPERA reservada); a plataforma ao ar; o armazém pela receita do galpão (o B4) | 10, 12 |
| QUINTAL e LAJE | o ao ar dentro do lote da casa, fora das paredes; o topo da laje com mureta | 2, 25, 37 |
| CALÇADA DA LOJA | o ao ar na calçada defronte do bar e da lanchonete, fora do caminho e da cota do lixo | 25 |
| FACHADA | o encostado na parede de fora, na calçada do lote (o molde da lixeira das casas) | 15 |
| a quadra ao ar | a quadra da escola, do presídio e do parque como células da decoração | 26, 27, 28, 30 |
| o cofre | o chão de concreto do cofre aceita a camada | 22 |
| o enfeite no vão | o `FiosRenderer` desenha a coisa presa no ponto t | 39 |
| os cômodos do presídio | o `PrediosDoPresidio` publica os retângulos (o molde do `patioDosVeiculos`) | 33, 34 |
| os móveis na pista | o móvel grande na rua (o `LixoNasRuas` já põe na sarjeta e no meio) | 40 |
| as peças novas no desenho (Ruínas) | o fim do desenho com o sorteio próprio e a prova do limite do hash | 5, 7, 15, 21, 27, 36 |
| os lugares novos (Ruínas) | a busca de sítio ou de beira (o molde do posto, do aterro, da rede, do abrigo do ônibus) | 4, 11, 14, 16, 17, 18, 19, 20, 38 |
| os veículos (Carros) | o tipo novo no fim do `TipoDeCarro`, a `Mistura`, a `Carga` com a mancha nova (13, 23); os carros de hoje num lugar novo, o molde do `NoBloqueio` (40) | 13, 23, 40 |

## 4. A reserva (ideias boas que ficaram fora das 40; para o juiz, se faltar)

- **A rua:** o hidrante (inventário 6.6; a equipe dos bombeiros pode tê-lo); a tampa de bueiro e a boca de lobo (6.6); a caixa de
  correio do muro; a caixa do medidor de energia na fachada, aberta e sem o medidor, com o "gato" de fios até o poste (o medidor era
  nome da frente da rede: a tabela C1 do estudo da parte 2).
- **A obra:** as escoras de eucalipto debaixo da laje (a "floresta de escoras": pede a coluna do piso ao teto, a mesma do poste de
  descida do B3).
- **O posto e a mecânica:** o calibrador de pneus da ilha; o extintor sobre rodas (o posto, o armazém, o hangar); a desmontadora e a
  balanceadora de pneus; a parede de calotas (a calota do Carros, pendurada).
- **A ferrovia e o armazém:** o carrinho de bagagem de madeira da estação (⚠ não confundir com o CARRINHO_PLATAFORMA reservado do B3); a
  pilha de dormentes soltos na beira da linha; a chave de agulha (o aparelho de mudança de via); o trole de linha (o veículo de mão do
  trilho); o guarda-volumes (a estação, a revista, o banco); o carrinho de carga de duas rodas; a cortina de tiras de PVC (a porta do
  estoque e a doca); o bag de ráfia de uma tonelada.
- **A energia:** a cadeia de isoladores caída no pé das torres partidas e sem um braço.
- **O presídio:** os pesos de lata com cimento e a barra do pátio do sol; o carrinho de refeição de inox do corredor do pavilhão; o
  beliche com a cortina de lençol (a variante).
- **A casa:** a antena parabólica (o quintal, o telhado da vila); a rede de dormir (a varanda, o quarto); a casinha de cachorro vazia (o
  objeto sem o bicho: perguntar ao dono); a amarelinha pintada (o pátio, a calçada).
- **As cenas:** a mudança interrompida (o caminhão baú de ré na porta, os móveis na calçada: diferente da "casa fechada" do B5); o
  casamento interrompido (os laços de fita nos bancos, as flores secas, a passadeira); o acampamento debaixo da ponte (o barraco de
  lona e pallet); a barraca de beira de estrada (a banca da feira sozinha na rodovia).
- **Os lugares novos** (inventário 6.6; o juiz marca): o cemitério da vila; o pedágio; as caras novas da loja (as autopeças e baterias;
  a academia de bairro; o dentista).

## 5. Para o dono decidir

1. **A cruz e a capelinha** (item 19): o símbolo religioso fora da igreja, sem nome nem data.
2. **O dinheiro e o carro-forte** (itens 22 e 23): as notas sem rosto nem número; os furos de bala na lataria, como nas placas; nenhuma
   arma.
3. **As imagens do outdoor** (item 20): só pictogramas — quais (o carro, a garrafa, a casa, o telefone, a paisagem, o campo de cor).
4. **O lixão** (item 14): ~10% das vilas pelo SNIS cortado, ou menos.
5. **A divergência 2 do inventário** (o presídio) antes do item 33.
6. **A lenha da festa junina** (item 30): a pilha nunca acesa, ou nada.
7. **O pneu** (itens 16 e 28): o mesmo desenho comum em dois estados novos (o pneu-placa branco e o meio enterrado pintado), nenhum
   quarto desenho.

Vizinhos: [[inventario]] · [[14-a-decoracao]] · [[08-cidades-e-estradas]] · [[17-o-lixo-e-o-aterro]] · [[18-a-energia]] ·
[[10-a-ferrovia]]   Origem: [[nada-com-cara-de-padrao]] · [[sem-fogo-nem-lava]] · [[agua-nao-gerada]] · [[sem-minerios-por-enquanto]] ·
[[lore-intocavel]]
