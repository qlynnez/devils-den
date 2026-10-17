# O inventário do que já existe (a decoração parte 3, etapa 1)

atualizado: 17/10/2026
cobre: tudo o que JÁ EXISTE no jogo em 17/10/2026, para as equipes de ideias da decoração parte 3 não repetirem nada e para o juiz conferir: os 138 móveis e os 37 ambientes da decoração (as receitas, a parte 2, os guardados, o lixo das calçadas); os 144 blocos das Ruínas e os objetos de cena que são só desenho de blocos (com o Material das obras e as peças do desenho dos prédios); os 35 tipos de prédio e os 23 lugares do mapa, com e sem interior mobiliado; os 103 tipos de veículo, os acessórios, as variações raras e as peças soltas; as regras e as decisões do dono que limitam as ideias; e as lacunas. Só leitura: nada foi rodado (a máquina do dono estava renderizando um vídeo)

**O pedido do dono** (17/10/2026, `docs/design/01-capitulo-1-ambientacao.md`, "Os cortes da variação e a decoração parte 3"): a parte 3 é
"focada em expansão": "explore mais recursos e conceitos que não apareceram nas duas primeiras versões"; a meta, "pelo menos 100
decorações novas", e "se, depois da auditoria, você vir que os subagentes não estão conseguindo mais ter ideias novas ou que façam
sentido, tudo bem: a gente vai com o número que der". As áreas que ele nomeou estão na seção 6.1, cada uma com o que já existe e o que
falta.

**De onde vem cada linha:** o código da pasta de trabalho (o main em `f3cf1083`; o que não está commitado são só docs e o `lab/`): a
decoração (`Mobilia`, `Ambiente`, `Interiores`, `InterioresDaIndustria`, `Guardados`, `LixoNasRuas`, `Mobiliar`), as Ruínas (os
`Blocos*`, o pacote `bloco/`, `Predio`, `Peca`, `Material`, `Sinalizacao`), o Carros (`TipoDeCarro`, `BlocosCarros`, `Variacoes`) e a
Terra; os docs [[14-a-decoracao]], [[08-cidades-e-estradas]], [[09-os-carros]], [[11-o-metro]], [[12-os-aeroportos]],
[[13-os-avioes]], [[15-a-industria]], [[16-as-bases-militares]], [[17-o-lixo-e-o-aterro]], [[18-a-energia]] e [[19-o-vidro]]; o estudo
e o plano da variação (`docs/design/estudos/variacao/`); e a memória (seção 5). Onde o doc e o código divergem, vale o que roda, e a
divergência fica na seção 1.7 para o dono decidir (a trava de coerência). **Nada aqui é ideia nova:** as lacunas (seção 6) dizem onde
falta, não o que pôr.

## Como usar (as equipes e o juiz)

- **Não é decoração nova** o objeto real que já existe: com outro nome; como ESTADO, FORMA, VARIANTE ou acessório de um bloco; como peça de
  veículo; ou como desenho de blocos dentro de um prédio (seção 2.15). Procure pelo objeto, não pelo nome ("banco", "pneu", "relógio",
  "lona", "balcão" aparecem em vários mods).
- **Não conta entre as 100** o que já está aprovado para a próxima rodada (seção 5.4).
- **Pode entrar, com a origem citada,** o que já foi proposto e nunca chegou ao jogo (seção 5.5); o juiz decide se conta como novo.
- **A variação que cria decoração nova** (os estados quebrados, caídos, espalhados, saqueados) só é nova se o estado não existir: quase
  todo móvel já tem o gasto, e metade (69 de 138) tem o tombado.
- As siglas dos estados (seção 1.2): **IGT** inteiro, gasto e tombado; **IG** inteiro e gasto (não tomba); **D** dois blocos (a cabeceira
  e os pés); **G** guardado (o inventário de 27, abre como o baú); **A** alto (a colisão de 2 blocos, pede o bloco de cima livre);
  **P** passável (não fecha o caminho); **SC** sem colisão; **V*n*** *n* variantes desenhadas; **L** na meia-laje (meio bloco abaixo);
  **PA** na parede (o bloco de cima do piso).

## 0. As contagens

| o quê | quantos | onde se confere |
|---|---|---|
| móveis da decoração | **138**: a 1ª leva 39, a 2ª 46, a 3ª 16, a 4ª 18, o comércio 3, os miúdos do lixo 6, a parte 2 10 | `Mobilia` |
| ... que tombam / guardados / de dois blocos / altos | 69 / 14 / 5 / 11 | `Mobilia.tomba`, `guardado()`, `duplo()`, `altura` |
| ... passáveis (os sem colisão entre eles) | 26 (11) | `passavel()`, `semColisao()` |
| ... com variantes desenhadas | 4, com 15 desenhos (a mesa de escritório 6, o balcão 4, a giratória 3, a mesa de bar 2) | `variantes()` |
| ambientes | **37**: 35 com receita própria, a DIRETORIA (a receita do escritório, no pós-passe) e o NENHUM | `Ambiente`, `Interiores` |
| empréstimos de outro mod / cenas raras | 3 (a luminária de teto, o varal, a mala) / 1 (a sala saqueada), mais o saque da vendinha (12% delas) | `Interiores.Emprestimo`, `Cena` |
| blocos das Ruínas | **144**: `BlocosRuinas` 94 (6 sem item), o metrô 5, o aeroporto 8, a logística 1, a polícia 5, os militares 10, o comércio 7, a coleta 4, a energia 6, o aterro 4 | `mods/ruinas/.../Blocos*.java` |
| materiais das obras (indústria, bases, aterro, energia) | 59 | `Material` |
| peças do desenho dos prédios | 107 | `Peca` |
| tipos de prédio | **35**: 24 com ambiente, 11 sem móvel nenhum | `Predio.Tipo`, `Ambiente.POR_NOME` |
| lugares do mapa | 23: 4 com a decoração, 7 com uma parte, 12 sem nada | seção 3.2 |
| tipos de veículo | **103** em 12 categorias: 15 de rua, 6 trens, 2 contêineres, 8 máquinas, 48 seções de avião (6 famílias), 19 peças, 5 militares | `TipoDeCarro` |
| blocos do Carros / variações raras | 4 (2 miúdos: a mala, a chapa retorcida) / 5 | `BlocosCarros`, `Variacoes.Variacao` |
| blocos da Terra | 4 do chão, 4 do vulcão, 4 líquidos | `BlocosTerra`, `BlocosVulcao`, `FluidosTerra` |

## 1. A decoração (o mod `devilsden_decoracao`)

### 1.1 O que todo móvel tem
- O rumo (FACING) e o ESTADO: `inteiro` (o de sempre, já velho), `gasto` (as mesmas caixas com a textura gasta: a ferrugem, o plástico
  amarelado e rachado, a madeira cinza, o tecido rasgado, a prateleira quase vazia, o vidro trincado) e, nos que tombam, `tombado` (caído
  de frente). O de dois blocos tem a PARTE; o de variante, a `variante` (0 a 5). Nenhum pega fogo. A textura: 76 materiais 16 × 16 por
  código, cada um nas duas versões (`lab/gera_texturas_decoracao.py`); os modelos de cubos (`lab/gera_decoracao.py`).
- O guardado abre na tela do baú: o que veio de um baú das Ruínas leva o mesmo loot; o que a receita põe nasce vazio (já revirado).
- A colocação (`Interiores`, conta pura): só na célula do cômodo com ar, piso firme e teto; nunca na porta, na entrada nem perto da escada;
  a densidade de 15% (o prédio destruído) a 40% (o inteiro) do piso, de 30 a 55% no mercado; das entradas se chega a 80% do piso livre; o
  tombado de 5 a 35%, o gasto de 30 a 80%. Nunca em cima de veículo, nunca voando; o prédio não muda (o mod lê o Volume pronto).

### 1.2 Os 138 móveis

**A 1ª leva (15/10/2026, 39 móveis)**

| id | o que é | onde (os ambientes) | estados |
|---|---|---|---|
| mesa_de_escritorio | a mesa com o monitor apagado | escritório, diretoria, delegacia (também a do interrogatório), agência (a do gerente), caixas, sala de controle | IG, V6: o monitor (o de antes), o notebook, os papéis empilhados com as pastas, a impressora de mesa, o telefone, a vazia (só onde há a parte 2: não na sala de controle) |
| mesa_de_baia | a mesa da baia, em fileiras | escritório | IG |
| cadeira_giratoria | a de escritório | escritório, delegacia, agência, caixas, sala de controle | IGT, V3 (cinza, azul, vinho; a cor do cômodo em 85%) |
| arquivo_de_aco | o arquivo de gavetas | escritório, delegacia, agência, caixas, sala de controle | IGT, G |
| bebedouro_de_galao | o galão vazio no pé | escritório, recepção, delegacia, agência, sala de controle | IGT |
| copiadora | a fotocopiadora | escritório | IG |
| vaso_de_planta_seca | a planta seca no vaso | escritório, recepção, restaurante, corredor do shopping, sala, agência | IGT |
| quadro_branco | sem nada escrito | escritório, sala de controle | IGT |
| papelada | o monte de papel no chão (a camada) | escritório, recepção, enfermaria, corredor do shopping, escola, delegacia, bombeiros, sala de controle, lavanderia, cabeleireiro, agência, caixas, a casa; 6% dos montes da calçada | IG, P |
| balcao | o balcão de atendimento | vendinha, farmácia, recepção, roupa, bar, restaurante, lanchonete, praça de alimentação, delegacia, refeitório (o bandejão), lavanderia, cabeleireiro | IG, V4: o de antes, a estufa de salgados, o baleiro, os papéis e o telefone da recepção (pela cara do cômodo) |
| balcao_com_caixa | o balcão com a caixa registradora | vendinha, farmácia, recepção, roupa, eletrônicos, bar, restaurante, lanchonete, praça de alimentação, lavanderia, cabeleireiro | IG |
| prateleira_de_parede | as caixinhas de cor, sem letra | vendinha, mercado (também no vidro), estoque, roupa, eletrônicos, bar, oficina, mecânica | IGT |
| freezer_horizontal | o de tampa, aberto e vazio | vendinha, mercado, estoque | IG |
| geladeira_de_bebidas | a de porta de vidro, sem marca | vendinha, mercado (no fundo), bar, restaurante, lanchonete | IGT, G |
| engradados | empilhados | vendinha, mercado, estoque, bar, lanchonete, galpão, oficina, mecânica, feira | IGT |
| banquinho | o banco alto (a banqueta) | vendinha, roupa, bar e lanchonete (do lado do freguês), feira | IGT |
| gondola | três prateleiras, os pacotes nas pontas | mercado (em corredores de través), vendinha, farmácia (a baixa) | IGT |
| caixa_de_mercado | o caixa com a esteira | mercado (em fila, a 3 da fachada) | IG |
| carrinho_de_compras | | mercado (perto dos caixas), estoque, corredor do shopping, feira | IGT |
| cesta | a de mão | mercado, farmácia | IG, P |
| banca_de_caixotes | a banca do hortifrúti | mercado | IG |
| prateleira_de_remedios | a branca, com os remédios sem letra | farmácia | IGT |
| balanca_de_farmacia | a de pé | farmácia | IGT |
| cadeira_de_espera | | farmácia, recepção (em fileiras para o balcão), enfermaria (o acompanhante), delegacia, cabeleireiro, agência | IGT |
| cama_hospitalar | | enfermaria (uma a cada 7 células) | IG, D (o gasto sem o colchão) |
| cadeira_de_rodas | | recepção, enfermaria | IGT |
| suporte_de_soro | | enfermaria (ao lado da cama) | IGT |
| biombo | | enfermaria | IGT |
| armario_de_remedios | | enfermaria | IGT, G |
| carrinho_de_emergencia | | enfermaria | IGT, G |
| cilindro_de_oxigenio | | enfermaria | IGT |
| monitor_hospitalar | apagado | enfermaria (ao lado da cama) | IGT |
| banco_de_praca | | praça, parque (na beira dos caminhos) | IG |
| lixeira_de_poste | | praça, parque (ao lado do banco), corredor do shopping, praça de alimentação, refeitório | IGT |
| balanco, escorregador, gangorra | o parquinho: sempre os três juntos, num 5 × 5 | praça, parque | IG |
| mesa_de_jogos | o tabuleiro sem letra | praça, parque | IG |
| bebedouro_seco | | praça, parque, escola (o pátio), refeitório | IG |

**A 2ª leva (15/10/2026, 46 móveis)**

| id | o que é | onde | estados |
|---|---|---|---|
| manequim | sem rosto | roupa (colado na vitrine, olhando a rua), corredor do shopping (largado) | IGT, A |
| arara_de_roupas | as roupas penduradas | roupa (também no vidro) | IGT |
| banco_de_shopping | | corredor do shopping, escola (o pátio), bombeiros, lavanderia | IG |
| escada_rolante | parada | corredor do shopping (na parede) | IG, D |
| mesa_de_lanchonete | | lanchonete, praça de alimentação | IGT |
| cadeira_de_plastico | | bar, lanchonete, praça de alimentação, lavanderia, a cela grande do presídio, feira (a dos feirantes) | IGT |
| balcao_de_vidro | o de vitrine | eletrônicos | IG |
| mesa_de_bar | | bar | IGT, V2 (a de antes; as garrafas e os copos em 35%) |
| cadeiras_empilhadas | | bar, restaurante | IGT, A |
| mesa_de_sinuca | | bar (solta) | IG, D |
| garrafas_quebradas | os cacos de garrafa no chão | bar, restaurante | IG, P |
| fogao_industrial | apagado, as bocas frias | restaurante (a cozinha do fundo), lanchonete (a chapa), praça de alimentação, refeitório | IG |
| mesa_de_restaurante | com a toalha | restaurante | IGT |
| cadeira_de_madeira | | restaurante, cozinha, quitinete, igreja (a sacristia), delegacia, bombeiros | IGT |
| carteira | com a cadeira presa | escola (em fileiras para o quadro) | IGT |
| mesa_do_professor | | escola | IG |
| quadro_negro | só as manchas do apagador | escola | IGT |
| armario_de_aco | o alto | escola, igreja (a sacristia), bombeiros, galpão, sala de controle, oficina, mecânica | IGT, G, A |
| estante_de_livros | as lombadas sem título | escola, sala | IGT |
| banco_de_igreja | | igreja (em fileiras para o altar) | IGT |
| altar | simples, com a toalha, sem símbolo | igreja (no meio do fundo) | IG |
| ambao | | igreja | IGT |
| castical | apagado | igreja (dos lados do altar) | IGT |
| pia_batismal | seca | igreja | IG |
| cama_de_casal, cama_de_solteiro | | quarto (a cabeceira na parede), quitinete | IG, D |
| criado_mudo | com o abajur | quarto (ao lado da cama) | IGT, G |
| guarda_roupa | | quarto | IGT, G, A |
| sofa | | sala (de frente para a TV, a 3 ou 4), quitinete | IGT |
| poltrona | | sala | IGT |
| tv_de_tubo | apagada, no rack | sala, quitinete, eletrônicos | IGT |
| mesa_de_centro | | sala | IGT |
| tapete_sujo | | sala, quarto | IG, P |
| fogao | apagado | cozinha (ao lado da pia), quitinete | IGT |
| geladeira | | cozinha, quitinete, refeitório | IGT, G, A |
| pia_de_cozinha | seca | cozinha, quitinete | IG |
| mesa_de_jantar | | cozinha, quitinete, bombeiros | IGT |
| privada, pia_de_banheiro, box_de_banheiro | secos | banheiro | IG |
| saco_de_lixo, sacos_de_lixo | o saco: o preto, o verde-escuro e o azul-acinzentado (pela posição) | os montes da calçada, os focos, as manchas da carga, o aterro, a feira | IG |
| entulho_solto | | calçada, galpão | IG |
| lixo_espalhado | a camada | calçada; mercado, estoque, praça, lanchonete, corredor do shopping, praça de alimentação, escola, cela, refeitório, galpão, oficina, lavanderia, cabeleireiro, agência, mecânica, feira, a casa | IG, P |
| pneu_solto | o anel redondo, cinza de pó (a arte comum do pneu) | calçada, galpão, oficina, mecânica | IG |
| caixa_de_papelao | sem marca | calçada; vendinha, mercado, estoque, roupa, eletrônicos, galpão, caixas, mecânica, feira, a casa | IGT |

**A 3ª leva (16/10/2026, 16 móveis: os guardados, a delegacia, a cela, os bombeiros, a indústria, a meia-laje)**

| id | o que é | onde | estados |
|---|---|---|---|
| gaveteiro | | caixas; o guardado da sala, da igreja, do banheiro, do quarto, da agência; o largado do esqueleto e do muro; o guardado alto debaixo de algo vira ele | IGT, G |
| armario_de_cozinha | | **só como guardado** (cozinha, bar, restaurante, lanchonete): nenhuma receita o põe | IGT, G |
| armario_de_armas | fechado e vazio | delegacia | IGT, G, A |
| armario_de_bombeiro | os três armários estreitos de veneziana (o vermelho, o verde) | bombeiros | IGT, G, A |
| bancada_de_ferramentas | a morsa e o painel vazio | galpão, sala de controle, oficina, mecânica; o baú do galpão, do armazém, do hangar | IG, G (pede o bloco de cima) |
| tambor | o de 200 litros, vazio | galpão, oficina, mecânica; o barril do galpão, do armazém, do hangar, da oficina mecânica, da feira | IGT, G |
| grade_de_cela, porta_de_cela | a grade de 2 px e a porta aberta | a cela de grade (o L de 2 ou 3 por 2 ou 3 num canto, com a privada e o beliche): 70% das salas de 40+ da delegacia; até 4 nas salas grandes do presídio | IG (a porta: P) |
| beliche | de ferro | cela (da delegacia e do presídio) | IG |
| privada_de_aco | seca | cela | IG |
| mangueira_enrolada | o rolo de pé, seco | bombeiros | IG |
| capacetes_no_gancho | sem emblema | bombeiros, galpão, sala de controle | IGT |
| prateleira_porta_pallet | quase vazia | galpão (nas paredes e em fileiras com o corredor de 4), estoque do mercado | IG, A |
| mesa_de_refeitorio | comprida, os bancos presos | refeitório (da indústria e do presídio) | IG |
| lixo_na_laje, papelada_na_laje | a camada meio bloco abaixo | a calçada de meia-laje | IG, L, P |

**A 4ª leva (16/10/2026, 18 móveis)**

| id | o que é | onde | estados |
|---|---|---|---|
| painel_de_controle | apagado, o painel de botões | sala de controle (a cadeira na frente) | IG |
| quadro_eletrico | | sala de controle, galpão, oficina, mecânica | IGT |
| pilha_de_pneus | 4 de pé; o tombado, 3 escorregados e deitados | oficina (a do posto), mecânica | IGT |
| macaco_hidraulico | | oficina, mecânica | IGT |
| carrinho_de_ferramentas | | oficina, mecânica, galpão | IGT |
| maquina_de_lavar | seca | lavanderia (em fila na parede) | IGT |
| cesto_de_roupa | de vime | lavanderia, cabeleireiro | IGT |
| cadeira_de_cabeleireiro | virada para o espelho | cabeleireiro | IGT, A |
| bancada_com_espelho | | cabeleireiro | IG (pede o bloco de cima) |
| secador_de_cabelo | o de capacete | cabeleireiro | IGT, A |
| quadro_na_parede | manchas de cor sem desenho que se reconheça | escritório, recepção, restaurante, sala, quarto, cozinha, quitinete, agência, lavanderia, cabeleireiro | IG, SC (no bloco de cima do piso) |
| vaso_decorativo | de cerâmica | escritório, recepção, restaurante, sala, quarto, quitinete, agência, corredor do shopping, cabeleireiro | IGT |
| cortina_rasgada | | as janelas do escritório, da enfermaria, do restaurante, da sala, do quarto, da cozinha, da quitinete e da agência | IG, SC |
| saco_na_laje, sacos_na_laje, caixa_na_laje, entulho_na_laje, pneu_na_laje | o lixo de volume meio bloco abaixo | a calçada de meia-laje | IG, L, P |

**O comércio (16/10/2026, 3 móveis)**

| id | o que é | onde | estados |
|---|---|---|---|
| organizador_de_fila | o poste cromado, a fita azul sem letra até o próximo | agência (duas fileiras de 3 a 5 na frente do balcão dos caixas) | IGT |
| motor_no_cavalete | o cavalete vermelho com rodinhas, sem marca | mecânica (60%) | IGT |
| compressor_de_ar | o tanque deitado, o cabeçote, o manômetro | mecânica (75%) | IGT |

**Os miúdos do lixo (a atualização de variação, frente 1L, 17/10/2026, 6 móveis)**

| id | o que é | onde | estados |
|---|---|---|---|
| sacola_rasgada, jornal_no_chao (as colunas em blocos de cinza, sem letra), garrafa_pet, garrafas_de_vidro, latas_amassadas, cacos_de_vidro (o vidro de janela) | os miúdos: de 1 a 4 px de alto | os montes da calçada, os focos em volta das lixeiras e das caçambas, a sarjeta e o meio da pista, as manchas da carga dos veículos, a frente de trabalho do aterro. **Nunca dentro de um prédio** | IG, SC, P; 2 arranjos pela posição (o espelhado); na meia-laje viram o lixo_na_laje |

**A parte 2 (a atualização de variação, frente 2D, 17/10/2026, 10 móveis)**

| id | o que é | onde (a lista `Interiores.ONDE`) | estados |
|---|---|---|---|
| cadeira_de_diretor | de couro, o encosto alto | diretoria; o salão do escritório sem diretoria; delegacia (o delegado) e agência (o gerente), uma por prédio | IGT, A |
| cadeira_fixa | a de visita | diretoria, delegacia, agência (na frente da mesa) | IGT |
| arquivo_revirado | as gavetas puxadas com as folhas; não guarda | escritório, diretoria, delegacia, agência, caixas (4 a 6%; a sala saqueada) | IGT |
| papeis_espalhados | as folhas soltas, poucas | escritório, diretoria, delegacia, agência, caixas, recepção, escola | IG, P |
| relogio_de_parede | parado (a arte do relógio da estação) | escritório, diretoria, escola, recepção, agência, delegacia, cozinha, refeitório (o do presídio), sala | IG, PA, SC |
| extintor | vermelho, no suporte, embaixo, perto da porta | 26 ambientes: todo o comércio, os públicos, a oficina e a mecânica, o refeitório do presídio (a indústria não tem a parte 2) | IG, PA, SC |
| espelho_de_banheiro | com o armarinho, sobre a pia | banheiro (61%) | IG, PA, SC |
| botijao_de_gas | azul, verde ou cinza, sem marca | cozinha, quitinete (junto do fogão) | IGT |
| cadeira_em_longarina | as vizinhas emendam a barra | recepção, delegacia, farmácia | IG |
| livros_caidos | abertos no chão | escola, sala (na frente da estante), igreja (perto dos bancos) | IG, P |

### 1.3 Os 37 ambientes: de onde cada um vem e o que a receita arruma

| ambiente | de onde vem | a receita |
|---|---|---|
| escritório | TORRE, TORRE_DE_CONTROLE, ESTACAO (todo cômodo); os andares de cima do BANCO; o escritório da frente da OFICINA | os grupos de 2 ou 3 mesas frente a frente com as giratórias de fora, ou as baias em fileira; os arquivos, o bebedouro, a copiadora, o vaso seco, o quadro branco, a papelada, os enfeites |
| diretoria | a sala de uma mesa só de 55% dos andares de escritório (só no pós-passe; nunca pela tabela do tipo) | a do escritório, com a cadeira de diretor, o tampo com o telefone, os papéis ou o notebook, as cadeiras fixas de visita (24%) |
| vendinha | LOJA (26% das caras), CONVENIENCIA, a loja do POSTO; a loja do shopping (20%) | o balcão com a caixa a 2 ou 3 da porta, as prateleiras, a geladeira, o freezer, a gôndola, os engradados, o banquinho; o saque em 12% (o tombado em 50%) |
| mercado | o maior do térreo do MERCADO | os caixas em fila a 3 da fachada, as gôndolas em corredores de través, as geladeiras no fundo, os carrinhos perto dos caixas, as cestas, a banca de caixotes |
| depósito | os outros cômodos do MERCADO (o estoque) | as prateleiras porta-pallet, os engradados, as caixas, o freezer, o carrinho |
| farmácia | FARMACIA | o balcão, as prateleiras de remédio nas paredes, a gôndola baixa, a balança, as cadeiras de espera, a cesta |
| recepção | o maior do térreo do HOSPITAL (mais de 30) | o balcão a 2 ou 3 passos da porta da frente, virado para as cadeiras; as fileiras de cadeiras viradas para ele; a cadeira de rodas, o vaso, o bebedouro, a papelada, os enfeites |
| enfermaria | todos os outros cômodos do HOSPITAL, em todos os andares | uma cama a cada 7 células com o soro ou o monitor ao lado (90%), os biombos, a cadeira do acompanhante, o armário de remédios, o carrinho, o oxigênio, a cortina |
| praça | PRACA (a praça da vila) e PARQUE (metrópole), ao ar | os bancos na beira dos caminhos com a lixeira ao lado, o parquinho (o trio), a mesa de jogos, o bebedouro seco, o lixo |
| loja de roupa | LOJA (17%); a loja do shopping (40%) | os manequins na vitrine, as araras, o balcão com a caixa, a prateleira, o banquinho, as caixas |
| eletrônicos | a loja do shopping (20%) | os balcões de vidro, as prateleiras, as TVs de tubo |
| bar | LOJA (17%) | o balcão com as banquetas, a geladeira, a prateleira, a sinuca, as mesas de bar com as cadeiras de plástico, as cadeiras empilhadas, os cacos |
| restaurante | LOJA (13%) | as mesas com a toalha e as cadeiras de madeira, a cozinha no fundo (o fogão industrial), o balcão, a geladeira, as cadeiras empilhadas, o vaso, os enfeites |
| lanchonete | LOJA (13%); a loja do shopping (20%) | o balcão com as banquetas, a chapa, a geladeira, as mesinhas com as cadeiras de plástico |
| shopping (o corredor) | o cômodo de 120 ou mais do SHOPPING e do TERMINAL | a escada rolante parada na parede, os bancos, os vasos, as lixeiras, o manequim largado, o carrinho |
| praça de alimentação | o maior de cima (40+) do SHOPPING e do TERMINAL | os balcões, as chapas, as mesinhas com as cadeiras de plástico, as lixeiras |
| escola | ESCOLA (todo cômodo) | as carteiras em fileiras para o quadro-negro, a mesa do professor, o armário, a estante; o pátio, os bancos e o bebedouro |
| igreja | IGREJA (todo cômodo) | os bancos em fileiras para o altar (no meio do fundo), os castiçais dos lados, o ambão, a pia batismal; a sacristia, o armário e a cadeira |
| sala, quarto, cozinha, banheiro, quitinete | CASA, SOBRADO, EDIFICIO, andar a andar (o maior é a sala; o banheiro, o menor de até 12 com uma porta; a cozinha, o mais perto da sala; o resto, quartos; o cômodo único de 12+, a quitinete); o andar de cima da LOJA e do posto SOBRADO | a sala: o sofá para a TV, a mesa de centro, a poltrona, o tapete, a estante; o quarto: a cama na parede com o criado-mudo, o guarda-roupa; a cozinha: o fogão e a geladeira ao lado da pia, a mesa com as cadeiras; o banheiro: a privada, a pia, o box; a quitinete: tudo junto. Mais os enfeites e o lixo de casa (a caixa, a papelada, o lixo) |
| delegacia | a sala da frente e as salas grandes da DELEGACIA | o balcão a 2 da porta da frente, os grupos de mesas, os arquivos, o armário de armas, a mesa do interrogatório, as cadeiras de espera, a papelada, a cela de grade num canto |
| cela | as salas de até 20 da DELEGACIA; todo cômodo de 4+ do PRESIDIO menos o refeitório | até 20 células: o beliche e a privada de aço (às vezes o lixo); mais de 20: até 4 celas de grade, o lixo, a cadeira de plástico |
| bombeiros | BOMBEIROS (todo cômodo) | os armários e os capacetes nas paredes, as mangueiras, o banco, a mesa com as cadeiras, o armário de aço |
| refeitório | a entrada da indústria (o térreo de 6 a 80); o maior do térreo do PRESIDIO (40+) | o balcão do bandejão, o fogão industrial, a geladeira, as mesas compridas em fileiras coladas, a lixeira, o bebedouro |
| galpão | os lotes da indústria (o cômodo de 12+ que enche 85% da caixa) e o armazém do distrito | as prateleiras porta-pallet nas paredes e em fileiras, as bancadas, os armários, os tambores, os engradados, as caixas, os carrinhos soltos, o quadro elétrico, os capacetes |
| sala de controle (`ESCRITORIO_DA_INDUSTRIA`) | o escritório da entrada da indústria; a casa de comando do lote SUBESTACAO | os painéis apagados com a cadeira na frente, os quadros elétricos, as bancadas, os arquivos, os capacetes, o quadro branco; a mesa só na de 30+ |
| oficina | o POSTO (o concreto debaixo da chapa); a mecânica pequena (menos de 16) | a bancada, as pilhas de pneus, o macaco, o carrinho, os tambores, a prateleira |
| lavanderia | LOJA (7%) | as máquinas em fila na parede, o balcão, os cestos, o banco |
| cabeleireiro | LOJA (7%) | as bancadas com o espelho e a cadeira virada para ele, o secador de capacete, a espera |
| agência | o cômodo do térreo do BANCO mais perto da fachada | a fila de organizadores, as cadeiras de espera viradas para o balcão dos caixas, as mesas dos gerentes, os arquivos, o bebedouro, o vaso, a papelada |
| caixas | os outros cômodos do térreo do BANCO | as giratórias encostadas no balcão dos caixas, os gaveteiros, os arquivos, a papelada |
| mecânica | o maior do térreo da OFICINA | o compressor, as bancadas, as pilhas de pneus, o motor no cavalete, os carrinhos, os macacos, os tambores, o quadro elétrico; os carros desmontados são do Carros |
| feira | FEIRA, ao ar (os corredores e os becos) | o lixo, os sacos, as caixas, os engradados, 1 a 3 cadeiras de plástico, o banquinho, o carrinho largado; as barracas, as bancas e a lona são das Ruínas |
| NENHUM | 11 tipos de prédio (seção 3.1) e os cômodos de menos de 4 células | só os guardados |

### 1.4 A parte 2: as quatro capacidades e a cena (o pós-passe, `Interiores.parteDois`)
- **VAR** (a variante desenhada no próprio bloco, nunca um bloco em cima de outro): os 4 móveis da seção 0, 15 desenhos.
- **CIMA** (no bloco de cima do piso, sem gastar a célula do chão, só com a parede de verdade atrás): o relógio, o extintor, o espelho; o
  quadro da 4ª leva também vai lá.
- **TETO** (o bloco debaixo do teto): só a luminária emprestada.
- **EMP** (o bloco de outro mod, como ele é): a `luminaria_de_teto` do metrô (inteira, pendurada ou caída, pelo estado do prédio; uma a
  cada 6 a 9 células; uma no meio da cozinha e da quitinete; em 28 ambientes), o `varal` dos militares (de parede a parede, na quitinete e
  na lavanderia) e a `mala` do Carros (no chão do quarto e da quitinete: deitada, de pé ou aberta, em 4 cores).
- **As trocas no lugar:** a cadeira do chefe, a longarina no lugar da fileira de espera, o arquivo revirado, o tampo, a cor da cadeira.
- **A cena rara:** a sala saqueada (0,25% dos cômodos de 16+ do escritório, da diretoria, da delegacia, da agência e dos caixas; no máximo
  uma por prédio): os arquivos revirados, as cadeiras e os gaveteiros tombados em 70%, as folhas em 30 a 50% do chão livre.
- **Fora:** a indústria inteira (o `InterioresDaIndustria` não tem o pós-passe: nenhum extintor, relógio, luminária ou variante nela).

### 1.5 Os guardados (o baú e o barril das Ruínas viram o móvel do cômodo, com o mesmo loot)
O escritório: o arquivo (60%) ou o armário; a vendinha: a geladeira de bebidas ou o armário; o mercado: a geladeira de bebidas; a farmácia e
a recepção: o armário de remédios (a enfermaria, o carrinho de emergência em 30%); o quarto: o guarda-roupa (50%), o gaveteiro ou o
criado-mudo; a cozinha: a geladeira ou o armário de cozinha; a sala, a igreja e o banheiro: o gaveteiro; o bar, o restaurante e a
lanchonete: a geladeira de bebidas ou o armário de cozinha; a escola e o shopping: o armário de aço; a delegacia: o armário de armas ou o
arquivo; os bombeiros: o armário de bombeiro; a agência: o arquivo (60%) ou o gaveteiro; os caixas: o gaveteiro (70%) ou o arquivo; o tipo
sem ambiente (o galpão, o armazém, o hangar), a oficina mecânica e a feira: o barril vira o tambor, o baú a bancada (60%) ou o armário; o
esqueleto e o muro: o gaveteiro largado. O guardado nunca sai tombado. **Não são guardados hoje:** a estante, a mesa, a bolsa e a mochila
(a lista do loot overhaul do dono: seção 5.1).

### 1.6 O lixo das calçadas (`LixoNasRuas`, com a frente 1L; [[17-o-lixo-e-o-aterro]])
- Só na **calçada** das ruas da vila e da metrópole (nunca a pista, o canteiro, a rodovia nem a ferrovia; perto do trilho, nada): 4% das
  colunas com um monte (o saco 12, os sacos 8, o lixo espalhado 12, o entulho 12, o pneu 6, a caixa 12, a papelada 6, a sacola 12, o jornal
  8, a garrafa PET 4, as garrafas de vidro 3, as latas 3, os cacos 2); na meia-laje, a camada.
- Os **focos**: 1 a 3 miúdos em volta de 90% das lixeiras cheias, caídas ou só com o poste; 2 a 6 em volta da caçamba; a **sarjeta** (1% da
  coluna de pista do meio-fio) e o meio da pista (0,1%).
- A **cota**: em cada célula de 8 de calçada, no máximo 3 coisas de lixo e 1 de volume (o dobro no foco); nenhum lado de quarteirão passa de
  10% pelo lixo novo. Medido (17/10/2026): 4,29% das colunas de calçada, o preto 24,1%.
- Também: as **manchas da carga** dos veículos (3 a 8 coisas) e o **foco grande** da frente de trabalho do aterro (~22% das colunas).

### 1.7 As divergências e os pontos de atenção (para o dono decidir; nada foi corrigido aqui)
1. **A conta dos móveis:** o [[14-a-decoracao]] (a parte 2, "132 ao todo", e o `/dd decoracao vitrine`) e o [[00-mapa]] dizem "os 132
   móveis"; o enum `Mobilia` tem **138**. A diferença são os 6 miúdos da 1L, documentados no [[17-o-lixo-e-o-aterro]] e fora da conta do doc 14 (122 + 10).
2. **A cela do presídio:** o parágrafo do PRESIDIO no [[14-a-decoracao]] ("Os cômodos", o ambiente de cada cômodo) diz que só o cômodo
   fechado de 4 a 12 ganha "a cama de solteiro e a privada" e que o corredor, a administração e a revista ficam sem móvel. O código
   (`Interiores.cela`, `Interiores.ambientes`): todo cômodo de 4+ menos o refeitório é CELA; os de até 20 ganham o **beliche e a privada de
   aço**; os de mais de 20 (o corredor dos pavilhões, a administração, a revista) ganham **até 4 celas de grade**. O parágrafo da 3ª leva do
   mesmo doc bate com o código.
3. **O minério da gôndola:** o vagão GONDOLA do Carros leva a carga desenhada "minério" em 40% (`Pinturas`; [[09-os-carros]]). Não é bloco
   de minério (é a pintura do modelo), mas o nome e a aparência encostam na regra "sem minério nenhum" ([[sem-minerios-por-enquanto]]): a
   ideia de mineradora deve tratar a carga como rocha britada e, se precisar, perguntar ao dono.
4. **Um objeto, vários desenhos** (contra a regra de um desenho por objeto real, do plano da variação): o tambor (o `tambor` de óleo das
   Ruínas e o `tambor` guardado da decoração); a pilha de pneus (o `pneus` das Ruínas, a `pilha_de_pneus` da decoração, a
   `PECA_PNEUS_EMPILHADOS` do Carros; a 1L igualou a arte); o pneu solto (o `pneu_solto` da decoração e a `PECA_RODA_DE_CARRO`); o relógio (o
   `relogio` da estação e o `relogio_de_parede`, com a mesma arte). Ideia nova não cria um quarto.

## 2. Os blocos e os objetos de cena das Ruínas (fora da decoração)

Todos no namespace `devilsden_ruinas`, com a arte 16 × 16 por código (`lab/gera_*.py`). As colunas: id, o que é, onde, os estados.

### 2.1 A construção (não são decoração, mas existem)
O asfalto (o comum, o rachado, o arenoso, o empoeirado, o com faixa) e as 4 lajes; o concreto (e o rachado); o reboco (e o rachado); o
tijolo queimado; o entulho (e a laje); a calçada (e a laje); a viga de metal; o vergalhão; a chapa enferrujada; a grade enferrujada; a
telha (a escada e a laje); a escada de concreto; a escada de tábuas mortas; a quadra (e a com faixa); a laje de concreto; a passagem (e a
laje); o lastro e o cascalho (em camadas e inclinados); o trilho (o dono, o da curva e o da passagem, de bitola larga); os vidros de antes
(`vidro_sujo`, `vidro_quebrado`, `vidro_fume`, fora da geração desde a 2G).

### 2.2 A fachada e o comércio de rua

| id | o que é | onde | estados |
|---|---|---|---|
| ar_condicionado | a caixa do aparelho | as fachadas, as sacadas, as lajes | — |
| painel_vermelho, _azul, _verde, _amarelo, _branco | o painel de fachada | as faixas dos estabelecimentos | — |
| letreiro_hospital, _farmacia, _posto, _mercado, _delegacia, _escola, _bombeiros, _loja | o desenho sem palavra (a cruz, a bomba, o carrinho, a estrela, o livro, a chama...) | as fachadas | — |
| toldo_vermelho, _verde, _azul | listrado | as lojas | o rumo |
| bomba_de_combustivel | | as ilhas do posto (algumas levaram) | a metade de baixo e a de cima |
| porta_de_aco | a de enrolar | lojas, galpões, docas | — |
| alambrado | o painel de tela | cercas, quadras, pátios | — |
| bandeira | rasgada | os mastros | sem colisão |
| pneus | os pneus empilhados | postos, galpões, hangares, pistas de terra, oficinas | — |
| tambor | o de óleo | postos, galpões, hangares, aeroportos, pátios | — |

### 2.3 A rua e a sinalização (`Sinalizacao`, `Mobiliario`)

| id | o que é | onde | estados |
|---|---|---|---|
| poste | o cano de 4 px, em pé ou deitado (o braço) | os postes de luz das ruas, os semáforos, os mastros, os pilares do abrigo, os cabos do metrô, o tubo da indústria | — |
| peca_do_poste (sem item) | as juntas | o alto e a quebra do poste | reto, cotovelo, ponta, abraçadeira, partida, toco, caído partido, caído arrancado, cruz |
| poste_torto, poste_caido | o dobrado e o deitado | ruas, rodovias | meia ou forte |
| luminaria | a cabeça apagada | postes, braços, tetos | presa no teto, no braço, no poste, no chão (caída) |
| semaforo | a cabeça apagada | parte dos cruzamentos (nenhum no anel da rotatória) | inteiro, torto, carcaça, caído; sentado ou pendurado |
| faixa_de_pedestre | o asfalto pintado | perto dos cruzamentos | o piso do bioma, a laje, 3 desgastes |
| placa_pare_escrita (STOP), placa_pedestre, placa_atencao, placa_onibus, placa_preferencia (o triângulo), placa_passagem (a da ferrovia); placa_pare (sem palavra: só para comparar) | as placas de rua | ruas, rodovias, bocas da rotatória, passagens de nível | inteira, torta, caída, toco; furada de bala; a ferrugem 1 a 3 |
| cobertura_do_ponto, banco_do_ponto | o abrigo do ônibus (com o vidro do fundo) | as avenidas e as linhas de ônibus da metrópole; os cantos da rotatória (o banco); a vila só tem a placa | a cobertura inteira ou torta (a frente); o banco inteiro ou quebrado; o abrigo inteiro, sem vidro, sem teto, só a estrutura, destruído, sumido |
| bicicletario | o arco de ferro em U | as vilas (a escola, o mercado, a igreja, as lojas da cruz), no máximo 4 por vila | inteiro, torto, caído; a ferrugem 1 a 3 |

### 2.4 A energia (a frente 1E, [[18-a-energia]])

| id | o que é | onde | estados |
|---|---|---|---|
| poste_de_madeira | o tronco de 6 px | a rede das rodovias perto das vilas | reto, toco (com as lascas); o deitado |
| poste_de_madeira_torto | o alto dobrado | idem | meia, forte |
| cruzeta | a travessa com os isoladores | o alto do poste de madeira | o meio, a ponta |
| isolador_do_poste | a mão-francesa com 2 isoladores | o poste de metal da rede (perto das metrópoles) | — |
| viga_diagonal, ponta_da_torre | a viga de canto a canto, o mastro do para-raios | as torres de alta tensão | — |
| (o block entity `fios`) | os fios desenhados no cliente | os vãos entre os postes e as torres | esticado, sem fio, partido pendurado, ao chão |

Os estados do poste da rede (não são blocos: a composição): inteiro, batido (com o carro), torto, inclinado, toco, caído, sumido, sem
cruzeta; a sequência derrubada (3 a 7 caídos seguidos com os fios na pista). As subestações (a da metrópole, as 6 formas da vila, as 3 da
planta) e as torres (inteira, sem um braço, partida com o monte de vigas, só as pernas) são obras do `Material` (seção 2.12).

### 2.5 A coleta, o lixo e o aterro (a frente 1L, [[17-o-lixo-e-o-aterro]])

| id | o que é | onde | estados |
|---|---|---|---|
| lixeira_suspensa, lixeira_de_grade, lixeira_com_tampa | as lixeiras de metal das casas | na calçada de 39% das casas e dos sobrados; no muro da casa derrubada (sempre caída) | inteira, torta, caída, só o poste (a sumida não tem bloco); a ferrugem 1 a 3; cheia (a sacola dentro) |
| cacamba_de_lixo | a plástica verde de 1.000 L | ao lado da entrada do comércio (1 a cada 5,4 prédios), na calçada, na pista ou rolada no meio da rua | inteira, gasta, tombada, sem a tampa |
| lixo_compactado, manta_de_pead, lodo_seco, tampa_de_dreno | o maciço, a manta da lagoa seca, o lodo rachado, o queimador apagado | o aterro sanitário | — |

### 2.6 A polícia, o presídio e os militares

| id | o que é | onde | estados |
|---|---|---|---|
| concertina | o arame farpado em rolo | as muralhas e as cercas do presídio e das bases; a linha dos bloqueios militares | — |
| holofote | apagado | as guaritas, as torres de luz, as torres de vigia, os ninhos | — |
| cone, cavalete | | os bloqueios policiais | em pé, caído |
| barreira_de_concreto | o "new jersey" | os bloqueios (polícia e militares) | — |
| sacos_de_areia | a parede de três fiadas | os ninhos dos bloqueios militares, as bases (casamatas, guaritas, paiol) | — |
| lona_verde, lona_areia | a lona da barraca | o acampamento dos soldados | rampa, rasgada, parede |
| vara | a estrutura da barraca | idem | o eixo |
| catre, mesa_dobravel, galoes, caixa_militar, varal, lixo_de_acampamento | | o acampamento (nos bloqueios e nas bases); o varal também emprestado à quitinete e à lavanderia | o rumo; o varal e o lixo sem colisão |

### 2.7 O comércio: o banco, a oficina e a feira (16/10/2026)

| id | o que é | onde | estados |
|---|---|---|---|
| caixa_eletronico | arrombado, embutido na fachada (2 de alto) | o banco (2 ou 3) | aberto, arrancado; a metade |
| porta_do_cofre | redonda, 2 × 2, aberta a 90 graus | o banco | a parte 0 a 3 |
| gavetas_do_cofre | abertas e vazias | as paredes do cofre | — |
| coluna_do_elevador | o elevador de carro de duas colunas | a oficina mecânica | baixo, meio, cima |
| porta_de_aco_amassada | o portão de enrolar torto e furado | a oficina mecânica | — |
| banca_da_feira | a banca de caixotes (as frutas são só o desenho) | a feira | podre, seca, vazia, balança, tombada, no chão |
| lona_da_feira | a lona desbotada da barraca | a feira | 5 cores (azul, laranja, verde, amarela, vermelha); inteira, rasgada, caída |

### 2.8 A ferrovia e a logística ([[10-a-ferrovia]])

| id | o que é | onde | estados |
|---|---|---|---|
| cancela (+ peca_da_cancela, sem item) | o mastro com a lança desenhada em qualquer ângulo | as passagens de nível | inteira, toco; a lança, a ponta e a partida (desbotadas ou não), a caixa, o contrapeso |
| sinal_da_ferrovia | as duas luzes | idem | apagado, quebrado, falta uma |
| cruz_da_ferrovia | a cruz de santo André | idem | inteira, desbotada, meia |
| para_choque | o batente do fim da linha | as pontas da linha e do metrô | o rumo (8), a altura |
| trilho_solto | o trilho arrancado | a beira da via | deitado, erguido |
| trelica | o painel da ponte de aço | as pontes da ferrovia | sobe, desce, cruz |
| conteiner | o lado e a ponta | as pilhas dos pátios de carga e do pórtico | 6 cores (azul, vermelho, verde, laranja, cinza, marrom); o lado, a porta, a aberta |
| relogio | parado | a estação (na fachada ou sob a marquise); a torre do relógio da rotatória | a hora 0 a 3 |
| letreiro_estacao | a locomotiva de frente, sem palavra | as estações | — |
| pallet | o de madeira | o armazém, o cais, o pátio de carga, o estoque e o pátio do mercado; a carga dos veículos virados | vazio, quebrado, pilha de 2 a 6, caixas, sacos, fardo, caixas caídas; na laje do cais |

### 2.9 O metrô ([[11-o-metro]])

| id | o que é | onde | estados |
|---|---|---|---|
| azulejo | o da cor da cidade | as paredes das estações | branco, creme, cinza; rachado |
| aduela | o revestimento dos tubos | a linha funda | rachada |
| borda_da_plataforma | a faixa amarela de alerta (o piso tátil) | as plataformas | — |
| luminaria_de_teto | a calha fluorescente apagada | as estações (a cada 4); emprestada aos interiores (seção 1.4) | inteira, pendurada por uma ponta, caída |
| placa_do_metro | o símbolo: a frente de um trem, sem letra | as paredes (a cada 12), o totem dos acessos | — |

### 2.10 O aeroporto ([[12-os-aeroportos]])

| id | o que é | onde | estados |
|---|---|---|---|
| placa_de_concreto | a placa da pista e do pátio | pista, taxiway, pátio; a pista da base aérea | a junta: nenhuma, x, z, xz |
| pintura_branca, pintura_amarela, faixa_amarela | a borda, o piano, os números, os chevrons, as marcas de espera; o eixo da taxiway | idem; os helipontos | — |
| concreto_queimado, chao_queimado | o pavimento e a terra queimados (o queimado estático) | os terminais e as torres que pegaram fogo; os aviões caídos; os destruídos das bases | — |
| luz_de_pista | | a beira do acostamento (a cada 20) | inteira, quebrada |
| biruta | | perto das cabeceiras; as pistas de terra | inteira, rasgada, sem o pano (a caída é o mastro deitado) |

### 2.11 O vidro (a frente 2G, [[19-o-vidro]])
A `vidraca` (a comum, suja) e a `vidraca_fume` (a do comércio e das torres): a placa de 2 px, o eixo x ou z, o ESTÁGIO (inteiro, trincado,
furado, metade, estilhaçado) e o PONTO do golpe (0 a 8, a grade de 4 px): 90 estados por material. Em todas as janelas dos prédios, da
indústria, do metrô, do abrigo do ônibus, das bases, do aterro e da energia. O golpe do jogador: 1 clique, 1 estágio (a tabela de chances).
Fora (o corte): a emenda das janelas, a fileira de furos de bala, os cacos no chão no golpe, o aramado.

### 2.12 O `Material` das obras (a indústria, as bases, o aterro, a energia: 59 entradas)
NADA e AR; os de chão e de parede (o concreto e o rachado, o reboco e o rachado, o tijolo, o entulho, a chapa, a telha, o asfalto, o
cascalho, a pintura amarela, as tábuas, as três lajes, a grade de piso: o alçapão de ferro do jogo); os de eixo (a VIGA, o TUBO: o poste
deitado ou de pé, a CORRENTE do jogo); os painéis (a grade, o vidro, o vidro quebrado, o alambrado, o portão; a treliça que sobe, a que
desce, a cruz); os virados (a escada de telha do dente de serra, a de concreto, a ESCADA DE MÃO do jogo, o pallet, o contêiner e a porta
dele); o tambor e os pneus; os das bases (os sacos de areia, a concertina, o holofote, a barreira, a pintura branca, a placa de concreto, o
chão queimado); os do acampamento (a lona, a vara, o catre, a mesa dobrável, os galões, a caixa militar, o varal, o lixo); os do aterro (o
lixo compactado, a manta, o lodo seco, o FARDO: hoje o entulho, a tampa do dreno); os da energia (a viga diagonal, a ponta da torre).
**Nenhum é água, lava nem fogo** (o `IndustriasTest` confere).

### 2.13 A `Peca` (o desenho dos prédios: 107 entradas)
O chão, o piso, as lajes, o telhado, as paredes, a BASE (o balcão, o console, o pedestal), o pilar, a faixa, a calçada; os vidros e as
grades; as vigas e o vergalhão; as escadas e as telhas; o entulho, a CHAPA, o ar-condicionado, a CHAMINÉ, o poste, a luminária, o TRONCO;
os painéis, os letreiros, os toldos, a bomba, a bandeira, o portão, o alambrado, o vidro fumê, a quadra, o asfalto, a VAGA pintada, o CANO,
o concreto, os pneus, o tambor; o BAÚ, o BARRIL e o barril deitado (o loot: viram os guardados); o queimado; a laje de concreto, a
corrente, o letreiro da estação, o relógio; o toco do poste; os pallets; as pedras dos monumentos (a pedra, a rachada, a lisa, a laje, o
muro); a concertina, o holofote; o caixa eletrônico, a porta e as gavetas do cofre, o FOSSO, o elevador, o portão amassado, a banca, os
caixotes e as 5 lonas da feira.

### 2.14 Os blocos do Carros e da Terra
- **Carros:** `carro` e `parte_do_carro` (o veículo e a colisão, sem item); a `mala` (deitada, de pé ou aberta; 4 cores) e a
  `chapa_retorcida` (dobrada, enrolada, rasgada), os miúdos dos destroços dos aviões, sem item.
- **Terra:** a areia queimada, a rocha destruída, o tronco morto (as árvores mortas), as tábuas mortas; o vulcão (o fogo radioativo, a
  escória radioativa, o respiradouro, a bomba de lava); os líquidos do ermo (a água contaminada, a água radioativa, o magma radioativo, a
  lava passageira das erupções), raros e só no chão do mundo; as crateras e os espinhos de rocha.

### 2.15 Os objetos de cena que são só desenho de blocos (sem bloco próprio: uma ideia "nova" pode já estar aqui)

| objeto | onde | de quê |
|---|---|---|
| os balcões do check-in, a esteira de bagagem | o saguão do TERMINAL | a fileira de BASE (5 de cada 7 colunas); o anel de CHAPA de 9 × 5 |
| os consoles da cabine | a TORRE_DE_CONTROLE | BASE encostada no vidro (60%) |
| as pontes de embarque | o terminal | o corredor de chapa e vidro (inteira, caída, arrancada) |
| os bancos, a bilheteria, as catracas, o totem, a cobertura do acesso | o metrô | a escada de concreto com o encosto; o balcão de concreto com o vidro e o teto baixo; a grade com os vãos; o poste com o painel da cor e a placa (caído em 25%); as vigas e a chapa ou o concreto |
| a bilheteria, os bancos da espera, a marquise, a caixa d'água em pernas de viga | a ESTACAO | a parede com a grade; o banco do ponto |
| os abrigos, os bancos, o tambor de lixo | a PLATAFORMA da estação | os postes e o telhado de chapa ou de telha |
| a fonte seca, o obelisco, a coluna com a estátua, o equestre (a espada é o vergalhão), a torre do relógio, a escultura de aço | o centro da rotatória | a pedra do jogo, o tijolo, o concreto, a viga, o relógio |
| a fonte sem água com a estátua quebrada, os caminhos, a grade com os portões | o PARQUE | idem |
| o canteiro seco, os bancos, as árvores nas covas | os cantos da rotatória | a mureta de concreto, o banco do ponto |
| o balcão dos caixas com o vidro, a portinha, o cofre | o BANCO | o concreto e o vidro até o teto |
| o fosso, o elevador | a OFICINA | o ar com o fundo de concreto; a coluna |
| as barracas (os canos, as bancas, os caixotes, a lona, a aba, o toldo rasgado), as barracas caídas | a FEIRA | o poste, a banca, a lona |
| a quadra com as traves e o alambrado, o mastro, a galeria | a ESCOLA | a quadra, o poste, o alambrado |
| o sino, a cruz da torre e do fundo, a rosácea | a IGREJA | — |
| a estrela, o mastro com a bandeira, as grades, o pátio murado | a DELEGACIA | — |
| a torre de treino, a garagem de 2 ou 3 portas | os BOMBEIROS | — |
| a cruz vermelha, o heliponto pintado, a marquise das ambulâncias | o HOSPITAL | — |
| a cobertura, as ilhas, o totem, a oficina aberta | o POSTO (8 arranjos) | a laje fina, o concreto, o letreiro |
| a casinha, a antena, o heliponto da laje; a caixa d'água e as antenas | a TORRE; o EDIFICIO | — |
| o mezanino, as treliças | o GALPAO e o ARMAZEM | — |
| a oficina num canto, o portão, os tambores e os pneus | o HANGAR | — |
| o dique, os canos, a escada de marinheiro | os TANQUES | — |
| o pórtico com o carrinho e a corrente | o PORTICO | as vigas, a chapa, a corrente do jogo |
| o dente de serra com a ponte rolante, a chaminé (inteira ou partida), o alto-forno com os regeneradores e o coletor, a esteira inclinada, os tanques na bacia seca, as torres de processo, a tubovia, o flare apagado, os silos, o elevador, a moega, o forno deitado, o pré-aquecedor, os transformadores, os pórticos, a torre de transmissão, a caixa d'água elevada, a portaria com a cancela de tubo, as listras amarelas e pretas | o distrito industrial | o `Material` |
| a cerca dupla, a portaria com as guaritas e o mastro sem bandeira, as torres de vigia (a cabine de tábuas, a escada de mão), os alojamentos, o paiol, as casamatas, o hangar, o heliponto, os tanques deitados, a pista, a linha de voo, os hangares de chapa em arco, a torre de controle pequena, o prédio bombardeado | a base militar | idem |
| o ninho de metralhadora **vazio** | os bloqueios militares | o U de sacos de areia, a caixa de munição vazia, o lixo |
| a muralha, as guaritas, os pavilhões com as celas de grade, o pátio do sol, a eclusa, a administração, a revista, o adro com o mastro, o rombo da fuga, a cerca de fora, as torres de luz, a esplanada | o PRESIDIO | — |
| a balança de chapa com a cabine, a administração, os drenos, as lagoas secas, o cinturão de árvores mortas | o aterro sanitário | — |
| a cabine com a veneziana, o pátio de alambrado, o H de dois postes; a casa de comando e as torres de chegada | as subestações | — |
| o hangarzinho (desabado em 35%), os postes, os pneus, os tambores, as tábuas de estrado, a cerca | as pistas de terra | — |
| os montes de areia, o sulco, o rastro queimado, os prédios cortados | as quedas de avião | o chão do bioma, o queimado |

## 3. Os tipos de prédio e os lugares do mapa

### 3.1 Os 35 tipos de prédio (`Predio.Tipo`) e o interior de cada um

| tipo | onde | o ambiente da decoração | mobiliado? |
|---|---|---|---|
| CASA, SOBRADO | vilas, metrópoles, ruínas soltas | sala, cozinha, quartos, banheiro, quitinete (o andar de cima: quartos) | sim |
| EDIFICIO | metrópoles | a casa andar a andar; o térreo de 40+ vira uma loja (a cara do shopping) | sim |
| TORRE | metrópoles (8 a 28 andares) | escritório, diretoria | sim |
| LOJA | vilas, metrópoles | a cara: vendinha, roupa, bar, restaurante, lanchonete, lavanderia, cabeleireiro; em cima, a casa | sim |
| FARMACIA, CONVENIENCIA | vilas, metrópoles, ruínas soltas | farmácia; vendinha | sim |
| POSTO | rodovias, ruínas soltas | vendinha (a loja), oficina, a casa (o 2º andar do SOBRADO) | sim (o restaurante do CAMINHONEIRO e a casinha do PEQUENO saem vendinha) |
| MERCADO | vilas, metrópoles, ruínas soltas | mercado, depósito | sim |
| HOSPITAL | idem | recepção, enfermaria | sim |
| DELEGACIA | idem | delegacia, cela | sim |
| ESCOLA, IGREJA | idem | escola; igreja | sim |
| SHOPPING | vilas grandes, metrópoles, ruínas soltas | corredor, lojas (roupa, lanchonete, eletrônicos, vendinha), praça de alimentação | sim |
| BOMBEIROS | vilas, metrópoles, aeroportos, ruínas soltas | bombeiros (todo cômodo) | sim |
| BANCO, OFICINA, FEIRA | metrópoles e vilas (a feira só nas vilas) | agência, caixas, escritório; mecânica, escritório; feira | sim |
| PRESIDIO | fora das metrópoles | cela, refeitório | sim (a administração e a revista entram na cela) |
| TERMINAL | aeroportos | shopping (corredor, lojas, praça de alimentação) | sim, como shopping |
| TORRE_DE_CONTROLE | aeroportos | escritório | sim, como escritório |
| ESTACAO | as vilas com trem (a estação de testa e a parada) | escritório | sim, como escritório |
| PRACA, PARQUE | o centro da vila; metrópoles | praça (ao ar) | sim |
| ESQUELETO, MURO | vilas, metrópoles, ruínas | NENHUM (o baú vira o gaveteiro largado) | **não** |
| ESTACIONAMENTO | metrópoles, aeroportos | NENHUM | **não** (a guarita vazia) |
| GALPAO | vilas, metrópoles, aeroportos (a carga), ruínas soltas | NENHUM (o tambor e a bancada dos guardados) | **não** |
| HANGAR | aeroportos; o hangarzinho das pistas de terra | NENHUM (os guardados) | **não** |
| TANQUES | aeroportos | NENHUM | **não** |
| ARMAZEM, PATIO_DE_CARGA, PORTICO | os terminais de carga | NENHUM (os guardados; os pallets, as paleteiras e as máquinas são das Ruínas e do Carros) | **não** |
| PLATAFORMA | as estações | NENHUM | **não** |
| ROTATORIA | o centro de toda metrópole | NENHUM (o monumento é desenho) | **não** |

### 3.2 Os 23 lugares do mapa

| lugar | onde e quanto (medido ou da conta) | a decoração |
|---|---|---|
| metrópole | a grade de 6.144, 50%; o raio de 380 a 520 | **sim** (os prédios, o lixo, as lixeiras e as caçambas) |
| vila | a grade de 2.048, 75%; o raio de 90 a 150 | **sim** |
| posto da rodovia | meia chance na ponta que chega numa cidade; 1/3 a cada 1.600 blocos; 8 arranjos | **sim** (a loja, a oficina, o sobrado) |
| o comércio (banco, oficina, feira) | o banco em 75% das vilas médias e nos lotes da metrópole; a oficina em 65% das vilas; a feira em 15% das vilas | **sim** |
| ruína solta | a grade de 640, 45%; 1 a 3 prédios bem destruídos; 18% com um estabelecimento sozinho | uma parte (pelo tipo; o destruído quase não tem cômodo) |
| aeroporto | ~20% das metrópoles (raio 492+); regional e internacional | uma parte (o terminal como shopping, a torre como escritório, os bombeiros; o hangar, os tanques e a carga, nada) |
| queda de avião na metrópole | 1 em 20 metrópoles | uma parte (os prédios cortados ficam com os móveis que cabem; nada no núcleo) |
| ferrovia | o pátio terminal em ~3 de 10 metrópoles; os ramais e as estações das vilas; as passagens de nível | uma parte (só a estação, como escritório) |
| distrito industrial | ~1/3 das metrópoles; 2 a 5 plantas (a metalúrgica, a química, os silos, a subestação) e o armazém | uma parte (a entrada, os galpões, a casa de comando; sem a parte 2; a guarita, a caixa d'água, os silos e a bacia vazios) |
| presídio | o sorteio de 50% das metrópoles (uma parte não acha lugar), na franja | uma parte (as celas e o refeitório) |
| aterro sanitário | 31% das metrópoles; 0,05 por caminhada de 10 km | uma parte (só o lixo da frente de trabalho; a administração, a guarita e a cabine da balança vazias) |
| rodovia | cada cidade liga às 2 mais perto, até 4.000 blocos | **não** (fora do posto; nenhum lixo: a rodovia é limpa) |
| rotatória do centro | toda metrópole: a fonte 35%, o obelisco, a coluna e o equestre 15% cada, o relógio e a escultura 10% cada | **não** |
| metrô | as metrópoles de raio 465+ (~38%); ~9 estações, ~14 acessos | **não** |
| pista de terra | perto de parte das cidades sem aeroporto | **não** |
| queda de avião no ermo | ~1 a cada 170 km² | **não** (só as seções, as peças e os miúdos do Carros) |
| base militar | ~14% das metrópoles; o posto, o batalhão, a base aérea (~1/3) | **não** (nenhum interior) |
| bloqueio militar | 42% das pontas sorteadas das entradas das metrópoles e o acesso de cada base (~1 para 8,5 da polícia) | **não** (o acampamento é das Ruínas) |
| bloqueio policial | 1 + raio/150 por metrópole; 25% das vilas; a esplanada do presídio | **não** |
| subestação das cidades | 85% das metrópoles e 60% das vilas (medido 83% e 52%), na franja | **não** |
| linha de alta tensão | 24,8% dos km de rodovia | **não** |
| vulcão | as regiões vulcânicas | **não** (nada é construído) |
| o ermo | o resto do mapa: as árvores mortas, as crateras, os espinhos, os líquidos raros | **não** (nenhum objeto solto) |

## 4. Os veículos (o mod Carros, `TipoDeCarro`: 103 tipos)

### 4.1 Os tipos por categoria e onde aparecem

| categoria | os tipos | onde |
|---|---|---|
| CARRO (5) | hatch, sedã, picape, van, picape de cabine dupla | as rodovias (a cada ~150; os engarrafamentos de 3 a 8), as ruas, as avenidas, as vagas, as bombas, a rotatória, o batido no poste, a oficina (desmontados), a fila dos bloqueios, os visitantes do presídio, o estacionamento da indústria |
| SERVICO (3) | viatura de polícia, ambulância, caminhão de bombeiro | na frente da delegacia (45%), do hospital (30%) e do quartel (10%); os bloqueios policiais; o pátio do presídio |
| ONIBUS (1) | o urbano, o rodoviário, o escolar (com o braço de parada), o de presos (com as grades) | as ruas, os pontos (15% dos abrigos, 5% das placas da vila), a escola (30%), a delegacia (8%), o presídio |
| CAMINHAO (4) | baú, tanque, aberto, basculante | as rodovias; o mercado (15%) e o galpão (20%); as docas, a química e os silos da indústria |
| MOTO (1) | a moto | as ruas (meia vaga), as calçadas, a loja, a farmácia e a conveniência (12%) |
| BICICLETA (1) | a bicicleta | as ruas, as calçadas, os bicicletários das vilas (45%) |
| TREM (6) | locomotiva, vagão fechado, vagão tanque, gôndola, plataforma, vagão do metrô | os pátios, a garganta (descarrilados), a linha (parados, em sanfona); as estações e os túneis do metrô |
| CARGA (2) | contêiner de 20 e de 40 pés | os pátios de carga, o pórtico |
| MAQUINA (8) | empilhadeira, reach stacker, auto de linha, caminhão da escada de embarque, trator de bagagem, carreta de bagagem, paleteira, caminhão de lixo | as docas, os pátios de contêineres, a via; o pátio do aeroporto; os terminais e 45% dos mercados; o meio-fio do comércio (λ 0,52 por metrópole de raio 460) |
| AVIAO (48 seções) | o jato médio (10), o teco-teco (5), o bimotor (4), o turbo-hélice regional (8), o jato regional (9), o jato largo (12); o transporte militar é o turbo-hélice pintado | os aeroportos (as cenas por grau), as quedas do ermo, a queda na metrópole, as pistas de terra (o teco-teco), a base aérea |
| PECA (19) | o truque solto; do avião: a roda, a perna, a perna larga, a fileira de 3 poltronas, o contêiner de porão, o painel do casco, a porta com o escorregador, o escombro do teto do hangar; do carro: a roda de carro, a porta, o capô, o para-choque, as miudezas (os cacos, o retrovisor, a calota), os pneus empilhados, a frente arrancada, o motor, o radiador, as engrenagens | junto dos carros sem roda, sem porta e batidos; um pneu no acostamento a cada 250 a 700 blocos; o pátio dos postos; a oficina; os destroços dos aviões |
| MILITAR (5) | jipe, caminhão militar (de tropa), blindado, helicóptero, caça | as bases (o pátio, os helipontos, a linha de voo, os hangares) e os bloqueios militares |

**O que todo veículo de rua tem:** a cor real (o branco, o preto e o prata comuns; o vermelho e o azul raros; o resto quase nunca), a
ferrugem (sempre, de pouca a muita), os vidros, as rodas (com pneu, só o aro, sem roda), uma porta aberta ou faltando, o porta-malas aberto
(4%), a pose (de rodas, capotado, de lado, na diagonal; a moto no descanso ou deitada; a bicicleta deitada; meio enterrado na areia) e os
amassados em 5 zonas (a frente, a traseira, o teto e os dois lados).

### 4.2 Os acessórios (os `extras` de cada tipo)
- hatch e sedã: o bagageiro do teto, a bicicleta no teto (a vermelha, a azul), a lona, as malas (a da frente, a de trás); a van, os mesmos
  sem a bicicleta; a picape: as cintas, a moto na caçamba (de pé, tombada); a picape dupla: a capota, o santo-antônio e os do teto.
- a viatura: o giroflex, o impulsor; a ambulância: o ar, o giroflex; o bombeiro: o canhão, a escada, o giroflex; o ônibus: o ar, o braço de
  parada, os espelhos, as grades.
- os caminhões: a carga, o defletor, os espelhos, o protetor, o quebra-sol; o aberto também os caixotes, a lona, os tambores.
- a moto: o bauleto (25%), a carenagem (15%), o baú de entrega (liso, sem marca); a bicicleta: a cesta, a garupa.
- a locomotiva: a antena, a buzina, o quebra-sol; a gôndola: o "minério" ou a sucata; o vagão do metrô: a cabine, a testa, as 6 portas
  (fechada, meio aberta, caída); a empilhadeira: o botijão; o auto de linha: o bagageiro, o giroflex; a escada de embarque: o giroflex; o
  trator de bagagem: a cabine; a carreta de bagagem: as cortinas, a lona, as malas (três montes); a paleteira: as caixas, o pallet, os sacos;
  o caminhão de lixo: o basculador, os espelhos, o giroflex, o quebra-sol, os sacos.
- os militares: o jipe (a capota, os galões, os números pintados, o para-brisa e o dobrado, o santo-antônio), o caminhão (a lona, a
  rasgada, os números), o blindado (as caixas, os números, a rede, a torre), o helicóptero (a cauda, a partida, o rotor, o torto, os
  números), o caça (o canopi, o aberto, o tanque, o trem, os números).
- as seções de avião: as cintas, o trem e o quebrado, as portas, o escorregador, as carenagens, a hélice, a ponta curva da asa.

### 4.3 As variações raras (`Variacoes`, a frente 1V) e a carga

| variação | os tipos | a chance (fora / no engarrafamento) | a forma |
|---|---|---|---|
| bagagem_no_teto | hatch, sedã, van, picape dupla | 0,32% / 1,5% | o bagageiro com as malas ou a lona e as cintas (5 combinações) |
| bicicleta_em_cima | hatch, sedã, picape dupla | 0,225% / 0,675% | a bicicleta de pé no suporte do teto |
| moto_na_cacamba | picape | 1,6% | a moto de pé com as cintas (60%) ou tombada; a tampa aberta |
| bau_de_entrega | moto | 0,7% | o baú liso na cor 2, a faixa refletiva |
| carga_espalhada | o porta-malas aberto (6% deles); os caminhões aberto e baú virados | — | as malas (1 a 5, 40% abertas), os tambores, os pallets; o lixo do caminhão de lixo de tampa levantada (a mancha) |

O preso só fica no de rodas e na diagonal; o de lado ou capotado deixa cair (a bicicleta e a moto deitadas ao lado) e espalha (as malas). A
carga publica a MANCHA que a decoração enche com o lixo e os miúdos (seção 1.6).

### 4.4 O que não existe nos veículos (os pedidos do dono de 17/10/2026)
A **moto da polícia** (a moto não tem pintura de polícia; a viatura é só o sedã), o **patinete** e qualquer veículo de **mineradora** (o
caminhão fora de estrada, a escavadeira, a pá carregadeira, a perfuratriz). Aprovados para depois ou fora (seções 5.4 e 5.5): o carro partido ao meio,
o caminhão de lixo no aterro, a bicicleta no engate, a caçamba de mudança e a de bicicleta, o motor no batido com o capô aberto.

## 5. As regras e as decisões do dono que limitam as ideias

### 5.1 As regras firmes

| regra | o que proíbe e o que deixa | a fonte |
|---|---|---|
| nenhuma palavra, letra nem logo | só imagem, forma, cor e pictograma sem texto (os letreiros já são assim: a cruz, a bomba, o carrinho, a estrela, a chama, o livro, a locomotiva, o trem); "sem país": nenhuma bandeira de país, brasão, marca nem insígnia | [[respostas-do-ajuste-m4a]], [[metro-e-aeroportos-aprovados]] |
| as exceções já aprovadas | o STOP da placa PARE (07/10/2026); os números pintados (os da pista e das posições do pátio, 07/10/2026; os dos veículos militares); o H do heliponto (o do hospital e o das bases); a cruz vermelha vale (07/10/2026) | idem; [[16-as-bases-militares]] |
| a arte é nossa | as texturas 16 × 16 por código, nunca copiadas nem recoloridas da Mojang; os modelos por código ou pelo Blockbench | [[arte-texturas-e-modelos]] |
| sem água gerada | nada com água, nem na decoração (a fonte seca, a pia seca, a privada seca, a pia batismal seca); o balde do loot funciona | [[agua-nao-gerada]] |
| sem líquido na decoração | os 4 líquidos do ermo são do chão do mundo, raros; a decoração não os usa | [[liquidos-do-ermo]] |
| sem fogo nem lava | só o queimado estático (o chão queimado, o concreto queimado, a fuligem); nada aceso nem em chamas; nos textos, "queimado", nunca "fogo" | [[sem-fogo-nem-lava]] |
| nada aceso | o mundo não tem energia: as luminárias, os semáforos, os monitores, as TVs, os holofotes, os painéis, tudo apagado | [[18-a-energia]], [[11-o-metro]] |
| sem mob nem bicho | nenhum mob comum, nenhum animal; "nada com rosto" (o manequim sem rosto) | [[sem-mobs-comuns]] |
| sem minério | 100% dos minérios fora até o dono explicar a lógica; a mineradora é a cava, a rocha, o britador, a esteira e os caminhões, sem bloco de minério (o ponto 3 da seção 1.7) | [[sem-minerios-por-enquanto]] |
| a lore é intocável | a ideia se ancora na lore (o holocausto nuclear, a energia elétrica como moeda, a mineração extremamente agressiva, as criaturas que buscam a eletricidade, Devils Den a última cidade) sem mudá-la nem completá-la | [[lore-intocavel]], `docs/lore/01-resumo-do-dono.md` |
| armas não são decoração | o armário de armas é fechado e vazio, o ninho de metralhadora é vazio, a caixa de munição é vazia; proposta do agente: as armas viram itens no futuro | o pedido da parte 3; [[16-as-bases-militares]] |
| nada com cara de padrão | a lógica pode repetir, a impressão não: cada detalhe é uma chance por objeto, com o lugar e o tamanho sorteados; nenhum detalhe obrigatório em todos de um tipo | [[nada-com-cara-de-padrao]] |
| o raro fica raro e a decoração é complementar | cada item novo em 20 a 60% dos cômodos do ambiente dele (nenhum acima de 80%, salvo o que define o ambiente); a cena rara com λ ≤ 0,5 por caminhada de 10 km, no máximo uma por prédio; cada item só nos ambientes da lista dele (o `Interiores.ONDE`) | o pedido de 16/10/2026, item 8; o plano da variação §6.2 e §11 |
| as animações por último | nada que se mexa (o ventilador que gira, a porta que abre sozinha, o fio que balança): fica para o mod das animações | [[ordem-depois-do-m4a2]] |
| o loot overhaul | o baú do jogo some: os guardados são armários, estantes, gabinetes, mesas e bolsas; os itens próprios do modpack ficam para depois | [[loot-overhaul-futuro]] |
| as peças junto dos veículos | as rodas, os pneus e as peças jogados perto, as portas caídas: já feito (seção 4.1, as PECA) | [[props-junto-dos-veiculos]] |
| os veículos do dono | as cores reais; a quantidade de carros e a ferrugem ficam como estão; a capotagem na diagonal; os amassados | [[veiculos-do-dono]] |
| Fabric 1.20.1 e os mods nossos | nenhuma outra versão nem loader; nenhum mod do mercado no lugar de um nosso | [[fabric-1-20-1]], [[ambientacao-e-a-base]] |
| os ids em português, sem acento | `devilsden_decoracao:nome_do_movel`; os novos entram no FIM dos enums (`Mobilia`, `Ambiente`, `TipoDeCarro`, `Material`, `Peca`) | [[ids-em-portugues]] |
| um desenho por objeto real | o que já existe noutro mod é emprestado como é (a mala, o varal, a luminária de teto, o pallet, o cone, o cavalete, os galões, o catre, a caixa militar, a mesa dobrável), não refeito | o plano da variação, `estudo-vidro-e-decoracao.md` C1 |

### 5.2 O que o mod de decoração sabe pôr hoje (as ideias que cabem sem capacidade nova)
No chão de um cômodo coberto, pelas receitas (a corrida na parede, o canto, a vitrine, as fileiras, a bancada virada para uma frente, o
balcão perto da entrada com as banquetas, os caixas, a ilha, o grupo de mesas, a mesa com as cadeiras, as camas na parede, o de dois blocos,
o solto, os bancos e o parquinho, a cela de grade, os corredores do mercado); ao ar (a praça, o parque, a feira); na parede (o bloco de cima
do piso); na janela (a cortina); debaixo do teto (só a luminária emprestada); na meia-laje (a camada); a variante no próprio bloco; o
empréstimo de um bloco de outro mod; o guardado com o inventário; o passável e o sem colisão; o alto de até ~29 px com a colisão de 2 blocos;
o duplo dentro de um chunk. Na calçada, pelo `LixoNasRuas` (os montes, os focos, a cota). **Não sabe hoje:** pôr fora dos `Predio`
(as bases, o metrô, o aterro, as subestações e os bloqueios não chegam ao mod), pendurar no teto outro bloco que não a luminária, pôr na
rodovia, pôr no telhado ou no quintal, nem animar.

### 5.3 Os números de hoje (para a ideia nova não estourar)
A densidade do cômodo (15 a 40%; o mercado 30 a 55%; o estoque e o galpão 25 a 50%), o caminho (80% do piso livre), o tombado (5 a 35%), o
gasto (30 a 80%), as caras da loja (vendinha 26, roupa 17, bar 17, restaurante 13, lanchonete 13, lavanderia 7, cabeleireiro 7) e do
shopping (roupa 40, lanchonete 20, eletrônicos 20, vendinha 20), o lixo da calçada (4% das colunas; a cota de 3 + 1 por célula de 8). Todos
são proposta do agente, para o dono revisar.

### 5.4 Aprovado pelo dono para a próxima rodada (não conta entre as 100)
O dono, 17/10/2026: "Sim, nós podemos fazer todos esses pontos", para "a próxima vez que a gente tiver os recursos do computador":
- **os 5 móveis da parte 2 que ficaram:** o `buffet`, a `maca`, a `tv_no_suporte`, o `colchao_no_chao` e o `tanque_de_lavar` (com a ÁREA
  DE SERVIÇO);
- **as 2 cenas:** o teto caído (os móveis tombados e o entulho debaixo do buraco do teto) e a última rodada (as garrafas e os copos em todas
  as mesas do bar, 5% dos bares);
- **o kit da vila** (a "vocação" de cada vila: a da estrada, a da igreja, a da feira, a da escola);
- **o carro partido ao meio** (`PECA_METADE_DIANTEIRA`, `PECA_METADE_TRASEIRA`);
- **o caminhão de lixo no aterro** (o `NoAterroSanitario`: 1 a 3 caminhões na rampa e na frente de trabalho).

### 5.5 Proposto antes e nunca feito (pode entrar, citando a origem; o juiz decide)
- **Os 47 blocos de prioridade B e C do estudo da parte 2** (`docs/design/estudos/variacao/estudo-vidro-e-decoracao.md`, B3; os nomes
  reservados no plano §9.1): a mesa de diretor, a mesa de reunião, o cesto de papel, as caixas de arquivo, o papel amassado, o rack de
  servidor; o mural de avisos, o split, a caixa de primeiros socorros, o ventilador de teto; a cristaleira, o ventilador de coluna, as roupas
  no chão, os brinquedos no chão (sem rosto), o berço (a pergunta 14), a toalha pendurada, o móvel coberto; o balcão refrigerado, o pebolim,
  o expositor giratório, o provador, o lavatório, o carrinho plataforma, a escada de abrir, o carrinho de pipoca, os malotes, os remédios
  espalhados; a mesinha de cama, a maca de exame, a mesa cirúrgica e o foco cirúrgico, a mochila, o bebedouro de pressão, o pórtico
  detector, a esteira de raio-x, o poste de descida, o guichê; o aparelho de ginástica, o trepa-trepa, o gira-gira, as folhas secas, o
  orelhão (a pergunta 15), a esteira de bagagem, o carrinho de bagagem; a mancha de óleo, as baterias, a talha.
- **As variantes B:** a baia (os papéis, o telefone), o gaveteiro (a impressora), a pia (a louça, o filtro de barro), o fogão (as panelas), a
  mesa de jantar (posta, bagunçada), o sofá (3 cores), a cama de casal (2 colchas), o balcão de vidro (os aparelhos), a mesa de restaurante
  (posta), as mesas da lanchonete e do refeitório (as bandejas), as cubas do bandejão, a carteira (os cadernos), a cadeira de espera (2 cores).
- **As 9 cenas raras do mesmo estudo (B5):** o cômodo barricado, o abrigo (na igreja e na escola), o acampamento dentro da casa, a casa
  fechada, o jantar interrompido, a triagem do hospital, o assalto ao banco, a sala intacta, o saque (o mercado, a farmácia, a loja de roupa).
- **Os ambientes reservados:** a sala de reunião, o consultório, o centro cirúrgico, a espera (a estação, a rodoviária, o terminal), o
  alojamento (o quartel), a administração, a revista e o parlatório (o presídio).
- **O plano da decoração** (`docs/design/estudos/expansao/decoracao.md`, seção 2): a divisória de baia, o painel de forro caído, o cofre do
  escritório, o expositor de balcão, a gôndola dupla de 2 blocos, o freezer ilha, a balança do hortifrúti, o banco de praça de concreto, o
  vaso grande seco, a lixeira dupla, o quiosque, a coifa, a mesa de bar de ferro, o quadro-negro riscado, o beliche de concreto, a mesa de
  interrogatório própria, o armário de soldado, o torno parado, a estante de peças, o colchão velho e o carrinho de compras na calçada, a
  lixeira de rua tombada, a caçamba de entulho.
- **Os cortes das frentes:** a lixeira de muro, a caçamba metálica, o fardo de reciclável (o galpão de triagem) da 1L; o braço da luminária no
  poste de madeira, o transformador de poste, a placa com o número da torre, a torre estaiada, o estai, os alimentadores da 1E; a bicicleta
  no engate, a caçamba de mudança, o motor no batido com o capô aberto da 1V; a fileira de furos de bala, os cacos no chão no golpe, o
  aramado da 2G; os cacos dentro da vitrine estilhaçada da 2D.
- **Os cortes das etapas:** a montadora, a termelétrica, a fábrica solta das vilas, o tubo com as curvas, o isolador e o transformador como
  bloco, a faixa de segurança, as paleteiras da doca e o loot da indústria ([[15-a-industria]]); o loot militar do paiol e das caixas, o
  ouriço, a trincheira, o bloqueio na cabeceira das pontes, o muro de concreto do batalhão ([[16-as-bases-militares]]); o M4c (a sucata).

## 6. As lacunas: os ambientes e os lugares sem decoração ou com pouca

### 6.1 As áreas que o dono nomeou (17/10/2026)

| área | o que existe hoje | o que não existe (a lacuna) |
|---|---|---|
| **os bombeiros** | o ambiente BOMBEIROS (os armários de veneziana, os capacetes, as mangueiras, o banco, a mesa, o armário de aço, o extintor, a luminária); o quartel das Ruínas (a garagem de 2 ou 3 portas, o escritório, o alojamento, a torre de treino); o caminhão de bombeiro (10% na frente) | a mesma receita em todo cômodo: a garagem, o alojamento (nenhuma cama) e o escritório iguais; nada na garagem nem na torre de treino; os bombeiros do aeroporto, idem |
| **a polícia** | a DELEGACIA e a CELA (seção 1.3, com a parte 2), as celas de grade, o armário de armas vazio; a fachada das Ruínas; os bloqueios (os cones, os cavaletes, a barreira, as viaturas); a viatura e o ônibus de presos | a delegacia só tem a sala de mesas e a cela (nenhuma outra sala); nada nos bloqueios além das peças de trânsito; **a moto da polícia** |
| **o presídio** | as celas (o beliche, a privada de aço), as celas de grade nas salas grandes, o refeitório; o desenho das Ruínas (seção 2.15) | a administração e a revista recebem a receita da cela; o parlatório, a enfermaria, a cozinha, a lavanderia, as guaritas, o pátio do sol e o pátio dos veículos vazios |
| **os militares e as bases** | o acampamento das Ruínas (as barracas, as varas, os catres, a mesa dobrável, as caixas, os galões, o varal, o lixo, o ninho vazio); os sacos de areia, a concertina, o holofote, a barreira; o desenho da base (seção 2.15); os 5 veículos militares e o transporte | **nenhum interior**: os alojamentos, o refeitório, o paiol, a garagem, os hangares, os hangares dos caças, a torre de controle, as guaritas e as torres de vigia ficam vazios (as obras da base não chegam à decoração); o ALOJAMENTO e a sala de rádio só têm o nome reservado |
| **as farmácias e os hospitais** ("que eu acabei não vendo nas pranchas": existem desde a 1ª leva; as prévias `decoracao_farmacia`, `_hospital_terreo`, `_hospital_quartos` e o `/dd decoracao ir farmacia`, `recepcao`, `enfermaria`) | a FARMÁCIA, a RECEPÇÃO e a ENFERMARIA (seção 1.3, com a longarina, o extintor, o relógio, a luminária); a cruz, o letreiro, o heliponto pintado; a ambulância (30%) | o hospital só tem a recepção e a enfermaria: todo outro cômodo, em todos os andares, é enfermaria (nenhum consultório, centro cirúrgico, raio-x, laboratório, copa, corredor); a maca está aprovada (seção 5.4); a farmácia não tem o saque |
| **os aeroportos: as bagagens, os assentos, os televisores, as esteiras e as filas** | o terminal com a receita do SHOPPING (os bancos de shopping, os vasos, a escada rolante, as lojas, a praça de alimentação); os balcões do check-in (blocos BASE) e a esteira (o anel de CHAPA) do desenho; a mala (1 tipo, 4 cores, 3 formas: só nos destroços, na carga dos carros, no quarto e na quitinete; e as malas desenhadas na carreta de bagagem); a carreta e o trator de bagagem e a escada de embarque (veículos); a fileira de 3 poltronas (a peça dos destroços) | a bagagem só tem a mala; nenhum assento de espera no terminal (a longarina só na recepção, na delegacia e na farmácia); nenhuma TV nem painel no terminal (a TV de tubo só na sala, na quitinete e nos eletrônicos); a esteira é um anel de chapa, sem modelo; nenhuma fila (o organizador só na agência); nada no portão de embarque nem na revista; a torre de controle é escritório |
| **as indústrias: o maquinário, as esteiras, as máquinas de processamento** | a sala de controle, o refeitório e o galpão (seção 1.3, sem a parte 2); as estruturas do `Material` (a esteira inclinada do alto-forno e a dos silos são blocos de construção; a ponte rolante com a corrente) | nenhuma máquina de chão como móvel (o torno, a prensa, a máquina de processamento da linha); nenhuma esteira de chão como objeto; nada do vestiário, do almoxarifado, do laboratório, da guarita e da caixa d'água; a química, os silos e a subestação sem interior |
| **o metrô: "posters nas paredes, coisas do gênero"** | o azulejo, a faixa da cor, a placa do símbolo, a luminária de teto, os bancos de concreto, a bilheteria e as catracas de blocos, o totem; o vagão parado | **nenhuma decoração**: nenhum poster, mapa, lixeira, relógio, extintor ou banco de verdade; a estação não é `Predio` e não chega ao mod |
| **as prateleiras de supermercado quebradas** ("com algum andar caído da prateleira, elas espalhadas no chão") | a gôndola (inteira, gasta quase vazia, tombada de lado), a prateleira de parede, a porta-pallet; a vendinha saqueada (o tombado em 50%) | a prateleira com um andar caído; os produtos espalhados no chão em volta (só o lixo espalhado e as caixas de papelão); o saque do mercado (a cena da seção 5.5) |
| **o lixo de verdade** ("latas no chão, garrafas plásticas no chão que não sejam meros pixels [...] um objeto distinguível", "os jornais jogados nas ruas") | os 6 miúdos da 1L (a sacola, o jornal sem letra, a garrafa PET, as garrafas de vidro, as latas, os cacos: sem colisão, de 1 a 4 px, 2 arranjos), os sacos em 3 cores, as caixas, o pneu, o entulho, a papelada; as lixeiras, as caçambas, os focos, a cota; o aterro | o miúdo é baixo e chato (o dono pede volume que se distinga); nenhum miúdo dentro dos prédios; nenhum lixo na rodovia, no pátio, no estacionamento, na praça (só o lixo espalhado), no metrô |
| **as mineradoras** (a chance do aterro: 31% das metrópoles) | **nada** (só o "minério" desenhado na gôndola do trem, seção 1.7) | o lugar inteiro: a cava, a rocha, o britador, as esteiras, os caminhões e as máquinas próprios, sem bloco de minério |
| **a moto da polícia e o patinete** | a moto (com o bauleto, a carenagem e o baú de entrega) e a bicicleta | os dois tipos |

### 6.2 Os tipos de prédio sem móvel nenhum (11)
O ESQUELETO e o MURO; o ESTACIONAMENTO (a guarita); o GALPAO da cidade (o mezanino, os tambores e os pneus das Ruínas); o HANGAR (a
oficina do canto) e o hangarzinho das pistas de terra; os TANQUES; o ARMAZEM, o PATIO_DE_CARGA e o PORTICO dos terminais (só os pallets, as
paleteiras e as máquinas); a PLATAFORMA da estação (o abrigo das Ruínas); a ROTATORIA (o monumento). Todos só com os guardados.

### 6.3 Os lugares sem decoração nenhuma (12, seção 3.2)
As **bases militares** (todos os prédios), os **bloqueios** militares e policiais (só as peças e o acampamento das Ruínas), o **metrô** (as
estações e os túneis), as **subestações** e as **linhas de alta tensão**, as **pistas de terra**, as **quedas no ermo** (só os destroços),
a **rotatória**, as **rodovias** (a beira: os postes, as placas, os pneus no acostamento; nenhum lixo nem objeto solto), o **vulcão** e o
**ermo** (nenhum objeto solto entre os lugares). E, dentro dos lugares com decoração: a administração, a guarita e a cabine da balança do
**aterro**; a guarita, a caixa d'água, os silos e a bacia da **indústria**; os **quintais**, os **telhados**, as **lajes** e as **sacadas**
das casas e dos edifícios; as **quadras** das escolas; o **pátio** do posto.

### 6.4 Os ambientes pobres (o número de móveis diferentes, a receita e a parte 2 juntas, sem a luminária)

| ambiente | quantos | o que tem |
|---|---|---|
| banheiro | 4 | a privada, a pia, o box, o espelho |
| cela | 6 | o beliche, a privada de aço, a grade, a porta, o lixo, a cadeira de plástico |
| eletrônicos | 6 | a prateleira, a caixa, o balcão com a caixa, o balcão de vidro, a TV de tubo, o extintor |
| praça | 8 | o banco, a lixeira, o trio do parquinho (sempre os três, na mesma disposição), a mesa de jogos, o bebedouro, o lixo |
| feira | 8 | o lixo, os dois sacos, a caixa, os engradados, a cadeira de plástico, o banquinho, o carrinho |
| loja de roupa, depósito, praça de alimentação | 8 cada | seção 1.3 |
| farmácia, igreja, bombeiros, caixas, refeitório | 9 cada | seção 1.3 |
| quarto | 11 (+ a mala) | a cama, o criado-mudo, o guarda-roupa, o tapete, os enfeites, o lixo de casa |
| cozinha | 12 | a pia, o fogão, a geladeira, a mesa, a cadeira, o botijão, o relógio, o quadro, a cortina, o lixo de casa (o armário de cozinha só como guardado) |
| a indústria (galpão 12, sala de controle 11) | — | sem a parte 2: nenhum extintor, relógio, luminária, variante |

### 6.5 Os cômodos que usam a receita de outro (o ambiente não bate com o lugar)
A **estação** e a **torre de controle** são escritório (as mesas e as giratórias na sala de espera e na cabine); o **terminal** é shopping;
o **restaurante do posto CAMINHONEIRO** e a **casinha do frentista** do PEQUENO são vendinha; a **garagem** e o **alojamento** dos bombeiros
são a receita dos bombeiros; a **administração** e a **revista** do presídio são cela; todo cômodo do **hospital** fora a recepção é
enfermaria; todo cômodo da **escola** é sala de aula (nenhuma secretaria, biblioteca, cantina); toda **sala de 4 a 20 células da
delegacia** vira cela, seja o que for no desenho; o **shopping** tem só 4 caras de loja, e a **loja de rua** 7.

### 6.6 Os lugares que não existem (não são lacuna de decoração: são lugar novo)
Só a **mineradora** foi pedida (17/10/2026). Não existem, e a ideia que dependa deles pede o lugar antes (o juiz marca): a rodoviária, o
cemitério, o estádio, o hotel e o motel, a prefeitura, a universidade, o cinema e o teatro, o museu, a biblioteca pública, a academia, o
clube, a fazenda, o porto (sem água), a usina nuclear (fora pela lore e pela regra do minério), a termelétrica e a montadora (fora da 1ª
rodada da indústria), a torre de rádio e de celular, o ferro-velho (o M4c), o pedágio, o posto policial da rodovia. **Conferido no código e
nos docs que não existe nenhum bloco nem desenho de** (na rua) orelhão (só a pergunta 15), hidrante, guard-rail, bueiro e tampa de esgoto,
caixa de correio, outdoor, marco quilométrico, banca de jornal, quiosque, parquímetro, andaime, caçamba de entulho; (dentro) ventilador.

Vizinhos: [[../../01-capitulo-1-ambientacao]] · [[14-a-decoracao]] · [[17-o-lixo-e-o-aterro]] · o estudo da parte 2,
`docs/design/estudos/variacao/estudo-vidro-e-decoracao.md`   Origem: [[nada-com-cara-de-padrao]] · [[loot-overhaul-futuro]] ·
[[props-junto-dos-veiculos]] · [[sem-minerios-por-enquanto]]
