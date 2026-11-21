# A lista da L1, pacote 2: os móveis que guardam (os novos e os usos)

atualizado: 20/11/2026
cobre: cada um dos 282 móveis da decoração com o jeito de guardar (GUARDADO com o tamanho, VASCULHAR, CAMA ou NADA), o papel, o vazio
pelo desenho, a forma aberta e o porquê; a chance do vasculhar; o que o teste confere; os contratos com o pacote 1, a L0, a S0 e a R-A2

> A 1ª tarefa do pacote 2 da L1 (o pedido: `pedidos/L1.md`, o pacote 2; o plano: `plano.md` 2.2). Tudo além das palavras do dono é
> **PROPOSTA do agente**. O código lê a mesma tabela: `GuardaDaMobilia` (a família D-gu), conferida pelo `GuardaDaMobiliaTest`.

## 0. O resumo

- **282 móveis:** 23 GUARDADOS (os 19 de antes, agora com o tamanho, e 4 novos), 75 VASCULHAM, 7 CAMAS e 177 NADA.
- **O critério** (o pedido, o pacote 2, item 2): os grandes e fechados, que não são numerosos, GUARDAM (a tela; o jogador pode guardar de
  volta); os pequenos, os numerosos e os abertos VASCULHAM (o clique solta até 3 pilhas, uma vez; nenhuma ficha a mais); o que não tem
  onde guardar, ou cujo desenho é o vazio de sempre, é NADA. As camas marcam o renascer (Q22).
- **Os tamanhos** (a pesquisa do loot, §2.4): 5 (o funil, `HopperMenu`), 9 (o ejetor, `DispenserMenu`), 18 (o baú de 2 fileiras,
  `ChestMenu` `GENERIC_9x2`), 27 (`ChestMenu.threeRows`). Nenhuma tabela dá mais que 5 pilhas (`TabelasDoLoot.MENOR_DO_GUARDADO`).
- **O vazio pelo desenho** ("o aberto é o vazio"): todo móvel no estado ABERTO, TOMBADO ou QUEBRADO, e as variantes desenhadas
  abertas, arrombadas, saqueadas ou sem o que guardar (a coluna "vazio"). No vasculhável, o clique nelas dá "Já foi revirado.";
  no guardado, é o pacote 1 que não grava a tabela nelas (`GuardaDaMobilia.vazioPeloDesenho`).
- **A forma aberta** (o plano 2.2): o vasculhável com o desenho aberto da mesma cor e do mesmo modelo passa a ele depois de revirado
  (sem animação: a troca do estado é a marca); os outros marcam no anexo do chunk (o `Vasculhar` da L0). Toda forma aberta é vazia
  pelo desenho (o teste confere: senão o móvel soltaria de novo). O de dois blocos marca na cabeceira e nunca troca de forma.
- **A chance do vasculhar:** 25% por lugar (`GuardaDaMobilia.CHANCE_DO_VASCULHAR`, a Q37: "20 a 35%"; o padrão se troca numa
  linha); a tabela tem o vazio dela por cima (a L0). A conta por lugar revirado: COMIDA ~2,8 pontos de comida; REMÉDIO ~1,8; GERAL
  ~0,9; ROUPA ~0,3 e 11% de armadura; LIXO ~0,4 (os alvos da L0 × 0,25).
- **As tabelas:** `vasculhar/<papel>` pelo papel; `vasculhar/lixo` nos do LIXO (as lixeiras, os sacos, a embalagem). Os guardados
  gravam `chests/<papel>_<nivel>` pelo pacote 1 (a família D-g1).
- **A tag** `devilsden_ruinas:vasculhaveis`: os 75 vasculháveis, no `data/devilsden_ruinas/tags/blocks/vasculhaveis.json` da decoração
  (o posto à mão nasce "já revirado" pelo gancho da L0; o censo os conta).

**O que o teste confere** (o `GuardaDaMobiliaTest`): os números acima (23, 75, 7, 177); os 19 de antes seguem GUARDADOS; todo tamanho
tem a tela (5, 9, 18, 27, 36, 45 ou 54); nenhum de dois blocos guarda; todo vasculhável tem ao menos uma variante que guarda (um
zero é defeito); toda variante citada existe; toda forma aberta é vazia; a tag igual à lista; os papéis com o mesmo nome dos da
`TabelasDoLoot`; a tabela de cada vasculhável é um id da L0. **No jogo** (a rodada `alpha-l1p2`): a tela de cada tamanho, o
vasculhar de uma mochila e de uma prateleira que não solta de novo depois de o chunk descarregar, e a cama que marca o renascer.

## 1. Os GUARDADOS (23)

| móvel | lugares (a tela) | papel | vazio pelo desenho (variantes) | porquê |
|---|---|---|---|---|
| `criado_mudo` | 5 (o funil) | GERAL | — | uma gaveta: o funil (5) |
| `arquivo_de_aco` | 9 (3 × 3) | GERAL | — | as gavetas do arquivo: 3 × 3 |
| `armario_de_remedios` | 9 (3 × 3) | REMEDIO | — | o armarinho de remédios |
| `carrinho_de_emergencia` | 9 (3 × 3) | REMEDIO | — | as gavetas do carrinho |
| `gaveteiro` | 9 (3 × 3) | GERAL | — | as gavetas: 3 × 3 |
| `armario_de_cozinha` | 9 (3 × 3) | COMIDA | — | o armário baixo da cozinha |
| `bancada_de_ferramentas` | 9 (3 × 3) | GERAL | — | as gavetas da bancada |
| `carrinho_de_ferramentas` (novo) | 9 (3 × 3) | GERAL | — | NOVO: as gavetas fechadas do carrinho da oficina (1 por oficina, não é numeroso) |
| `bau_de_pe_de_cama` | 9 (3 × 3) | ROUPA | — | o baú de pé de cama do alojamento |
| `bau_de_brinquedos` | 9 (3 × 3) | GERAL | 4 a 11 (a tampa aberta: o aberto é o vazio) | o baú pequeno do quarto de criança |
| `geladeira_de_vacinas` | 9 (3 × 3) | REMEDIO | 1 (entreaberta e vazia) | a geladeira pequena de vacinas |
| `cofre_arrombado` | 9 (3 × 3) | ARMA | 0 a 3 (os arrombados; o 4 é o fechado, o raro do pacote 1) | o cofre: pequeno por dentro |
| `freezer_horizontal` (novo) | 18 (2 fileiras) | COMIDA | — | NOVO: o freezer de tampa é um baú de verdade (1 a 3 por loja, não é numeroso) |
| `geladeira_de_bebidas` | 18 (2 fileiras) | COMIDA | — | a geladeira de bebidas: 2 fileiras |
| `armario_de_aco` | 18 (2 fileiras) | ROUPA | 2 e 3 (o oliva aberto e revirado; o arrombado) | o armário do vestiário: 2 fileiras |
| `estante_de_livros` (novo) | 18 (2 fileiras) | GERAL | — | NOVO: a estante grande (o dono citou "estantes"; 1 a 2 por sala, escola ou escritório) |
| `guarda_roupa` | 18 (2 fileiras) | ROUPA | — | o guarda-roupa: 2 fileiras |
| `geladeira` | 18 (2 fileiras) | COMIDA | — | a geladeira de casa: 2 fileiras |
| `armario_de_armas` | 18 (2 fileiras) | ARMA | — | o armário de armas: 2 fileiras |
| `armario_de_bombeiro` | 18 (2 fileiras) | ROUPA | 3 e 4 (abertos e vazios) | o armário de veneziana: 2 fileiras |
| `tambor` | 18 (2 fileiras) | GERAL | — | o tambor de 200 litros (o barril de antes) |
| `armario_de_provas` (novo) | 18 (2 fileiras) | ARMA | 1 e 2 (arrombado; vazio) | NOVO: o armário de provas da delegacia (T3, a pesquisa §4.6) |
| `guarda_volumes` | 27 (3 fileiras) | ROUPA | 6 a 11 (todas arrombadas) | a parede de armários do terminal: 3 fileiras |

Os 19 de antes tinham 27 lugares. ⚠ Num mundo de antes, o item guardado num lugar além do tamanho novo se perde ao carregar (o
`ContainerHelper.loadAllItems` ignora o lugar que não cabe); nada está publicado, e o guardado da geração só sorteia na 1ª abertura.

## 2. Os que VASCULHAM (75)

**a comida (`vasculhar/comida`): 14**

| móvel | variantes | vazio pelo desenho | forma aberta | porquê |
|---|---|---|---|---|
| `engradados` | 1 | — | o anexo do chunk | os engradados da vendinha |
| `gondola` | 6 | 3 (o esqueleto) | o anexo do chunk | a prateleira do mercado (numerosa) |
| `carrinho_de_compras` | 7 | todas menos a 4 (com as compras) | 4→0 | o carrinho mostra o de dentro: só o com as compras guarda |
| `banca_de_caixotes` | 1 | — | o anexo do chunk | os caixotes da feira |
| `fogao_industrial` | 1 | — | o anexo do chunk | o forno do fogão industrial |
| `fogao` | 1 | — | o anexo do chunk | o forno do fogão |
| `produtos_no_chao` | 5 | — | o anexo do chunk | as latas de conserva no chão do mercado |
| `balcao_refrigerado` | 16 | 4 a 11 (sem as bandejas; o vidro estourado) | o anexo do chunk | o balcão da padaria e do açougue (os módulos em fila) |
| `forno_de_padaria` | 6 | 1, 2, 3 e 5 (as portas abertas ou caídas) | 0→2, 4→5 | as portas do forno |
| `armario_aereo` | 7 | 2 a 6 (porta pendurada, sem portas, despencado, caído) | o anexo do chunk | o armário de parede da cozinha (⚠ o contorno de 1 px: pedido à D-r) |
| `carrinho_ambulante` | 11 | 1, 2, 5, 9 e 10 (abertos, quebrado, revirado, tombado) | 0→1, 4→5 | o carrinho de pipoca, de cachorro-quente e de picolé |
| `expositor_de_paes` | 3 | 2 (o cesto caído de boca para baixo) | o anexo do chunk | os cestos de pão |
| `carrinho_de_assadeiras` | 8 | 2, 3 e 7 (vazio; tombados) | o anexo do chunk | as assadeiras da padaria |
| `bancada_de_inox` | 5 | 1 (a vazia) | o anexo do chunk | a prateleira de baixo da bancada da cozinha |

**a roupa (`vasculhar/roupa`): 18**

| móvel | variantes | vazio pelo desenho | forma aberta | porquê |
|---|---|---|---|---|
| `arara_de_roupas` | 1 | — | o anexo do chunk | as roupas no cabide da loja |
| `capacetes_no_gancho` | 1 | — | o anexo do chunk | os capacetes dos bombeiros no gancho |
| `maquina_de_lavar` | 1 | — | o anexo do chunk | o tambor da máquina (numerosa na lavanderia) |
| `cesto_de_roupa` | 1 | — | o anexo do chunk | o cesto de roupa (a lista do pedido) |
| `epi_de_prontidao` | 6 | — | o anexo do chunk | o cabideiro e o kit de saída do quartel |
| `roupa_de_protecao_quimica` | 6 | 4 (o cabide vazio) | 5→4 | a roupa pendurada no cabide |
| `esteira_de_bagagem` | 6 | 0 a 4 (sem mala) | 5→0 | só a esteira com a mala guarda |
| `carrinho_de_bagagem` | 6 | 0, 3, 4 e 5 (vazios) | 1→0, 2→0 | só o carrinho com a mala, a bolsa ou a mochila guarda |
| `epis_largados` | 13 | — | o anexo do chunk | as botinas e os capacetes largados (o objeto perdido da indústria) |
| `objeto_perdido` | 11 | — | o anexo do chunk | o chinelo, o tênis, o sapato, o boné (a lista do pedido) |
| `esteira_rolante_plana` | 6 | 0 a 4 (sem mala) | 5→0 | só a passarela com a mala de bordo esquecida guarda |
| `maquina_de_embalar_malas` | 5 | 0, 1, 2 e 4 (sem mala) | 3→0 | só a com a mala embrulhada guarda |
| `medidor_de_bagagem` | 12 | as de resto 0 e 2 da conta (cor × 3 + estado: só o estado 1 guarda) | 1→0, 4→3, 7→6, 10→9 | só o com a mala entalada guarda |
| `banco_de_vestiario` | 7 | 0, 1, 2, 5 e 6 | 3→2, 4→2 | só o com o macacão pendurado guarda |
| `maquina_de_costura` | 7 | — | o anexo do chunk | a gaveta e os retalhos da oficina de costura |
| `bandeja_da_cela` | 7 | 0 a 5 | o anexo do chunk | só a com a sacola de roupas guarda |
| `lavadora_industrial` | 4 | 1, 2 e 3 (aberta, estilhaçada, sem porta) | 0→1 | o tambor da lavadora do hospital |
| `roupas_no_chao` | 6 | 0 (só os cabides) | o anexo do chunk | o monte de roupas no chão da loja |

**o geral (`vasculhar/geral`): 26**

| móvel | variantes | vazio pelo desenho | forma aberta | porquê |
|---|---|---|---|---|
| `mesa_de_escritorio` | 11 | — | o anexo do chunk | as gavetas da mesa (numerosa) |
| `mesa_de_baia` | 1 | — | o anexo do chunk | o gaveteiro da baia (numerosa) |
| `balcao` | 8 | — | o anexo do chunk | as prateleiras de trás do balcão |
| `balcao_com_caixa` | 4 | 1, 2 e 3 (a gaveta puxada, caída; a registradora arrancada) | 0→1 | a gaveta do caixa |
| `prateleira_de_parede` | 3 | — | o anexo do chunk | a prateleira da vendinha e da loja (numerosa) |
| `caixa_de_mercado` | 2 | 1 (a gaveta pendurada) | o anexo do chunk | a gaveta do caixa do mercado |
| `balcao_de_vidro` | 1 | — | o anexo do chunk | o expositor de vidro (o que sobrou dentro) |
| `carteira` | 1 | — | o anexo do chunk | o porta-livros debaixo do tampo (numerosa) |
| `mesa_do_professor` | 1 | — | o anexo do chunk | as gavetas da mesa do professor |
| `pia_de_cozinha` | 1 | — | o anexo do chunk | o gabinete debaixo da pia |
| `caixa_de_papelao` | 6 | 5 (a amarrada rasgada, a aba aberta) | 1→5 | a caixa de papelão (a lista do pedido: as caixas) |
| `prateleira_porta_pallet` | 8 | — | o anexo do chunk | as caixas e os sacos do porta-pallet (numerosa no galpão) |
| `bancada_com_espelho` | 1 | — | o anexo do chunk | as gavetas da bancada do cabeleireiro |
| `caixa_na_laje` | 1 | — | o anexo do chunk | a caixa de papelão em cima da meia-laje |
| `balcao_de_check_in` | 6 | — | o anexo do chunk | as gavetas do balcão de check-in |
| `carro_de_limpeza` | 4 | 2 e 3 (só a placa de piso) | o anexo do chunk | o saco e o balde do carrinho da limpeza |
| `esteira_de_raio_x` | 6 | 0, 1, 2 e 4 | o anexo do chunk | de dois blocos (a marca na cabeceira; posta à mão, a cabeceira marcada no `setPlacedBy`, 21/11/2026): só a com a mala presa ou os pertences guarda |
| `bandejas_da_revista` | 5 | 0, 1, 3 e 4 | o anexo do chunk | só a bandeja com os pertences guarda |
| `balcao_do_portao` | 4 | — | o anexo do chunk | as gavetas do balcão do portão |
| `torre_de_perfumes` | 6 | 1, 2, 4 e 5 (saqueadas, quebrada, tombada) | 0→1, 3→4 | a torre do free shop |
| `expositor_de_revistas` | 6 | 1, 2, 4 e 5 (revirados, vazio, tombado) | 0→1, 3→4 | a revistaria (as balas e os lanches do balcão) |
| `cabine_de_imigracao` | 5 | 4 (revirada) | o anexo do chunk | as gavetas da cabine |
| `mochila` | 12 | 6 e 7 (as abertas) | 0→6 (a preta), 3→7 (a verde) | a mochila (a lista do dono: "mochilas"; a marmita da escolar) |
| `expositor_giratorio` | 5 | 4 (tombado, os óculos no chão) | o anexo do chunk | o expositor da farmácia |
| `caixas_de_arquivo` | 5 | 3 (desabada) | o anexo do chunk | as caixas de arquivo (a lista do pedido: as caixas) |
| `gaveta_no_chao` | 5 | — | o anexo do chunk | a gaveta largada (a lista do pedido: as gavetas) |

**o remédio (`vasculhar/remedio`): 7**

| móvel | variantes | vazio pelo desenho | forma aberta | porquê |
|---|---|---|---|---|
| `prateleira_de_remedios` | 4 | — | o anexo do chunk | a prateleira da farmácia (numerosa) |
| `espelho_de_banheiro` | 1 | — | o estado ABERTO (o desenho tem) | o armarinho do espelho (de parede) |
| `bancada_de_laboratorio` | 6 | — | o anexo do chunk | as gavetas da bancada do laboratório |
| `remedios_espalhados` | 4 | 2 (só as cartelas e os frascos) | o anexo do chunk | os remédios no chão |
| `carro_de_medicacao` | 3 | 1 e 2 (puxadas; vazio) | 0→1 | as gavetinhas do carro de medicação |
| `carrinho_de_curativo` | 3 | 2 (vazio) | o anexo do chunk | o carrinho de curativo |
| `carro_de_anestesia` | 3 | — | o anexo do chunk | as gavetas do carro de anestesia |

**o lixo (`vasculhar/lixo`): 10**

| móvel | variantes | vazio pelo desenho | forma aberta | porquê |
|---|---|---|---|---|
| `lixeira_de_poste` | 1 | — | o anexo do chunk | a lixeira (a lista do pedido) |
| `saco_de_lixo` | 1 | — | o anexo do chunk | o saco de lixo da calçada |
| `sacos_de_lixo` | 1 | — | o anexo do chunk | os sacos de lixo da calçada |
| `saco_na_laje` | 1 | — | o anexo do chunk | o saco de lixo em cima da meia-laje |
| `sacos_na_laje` | 1 | — | o anexo do chunk | os sacos em cima da meia-laje |
| `saco_de_lixo_rasgado` | 12 | — | o anexo do chunk | o saco rasgado ainda tem lixo |
| `embalagem_de_comida` | 14 | 1, 2, 5, 6, 8 e 12 (abertos, partidos, amassados) | 0→2, 4→5 | a caixa de pizza, a marmita e o saco fechados |
| `sacola_enganchada` | 12 | 0 a 8 (as vazias, presas) | o anexo do chunk | só a sacola cheia guarda |
| `lixeira_de_coleta_seletiva` | 11 | 1, 5, 8 e 10 (cesto virado, sem saco, aberta, caída) | 7→8 | a lixeira da rua |
| `lixeira_de_pedal` | 5 | — | o anexo do chunk | a lixeira de pedal da saúde |

## 3. As CAMAS (7)

O clique grava o renascer FORÇADO do jogador (`ServerPlayer.setRespawnPosition`, o forçado: o caminho do `/spawnpoint`,
o `Player.findRespawnPositionAndUseSpawnBlock` do jogo, as linhas 1361 a 1368) no bloco livre ao lado da cama mais perto do jogador (o bloco e o de cima sem colisão sólida nem líquido, o
chão firme embaixo; nos de dois blocos, em volta das duas metades). A mensagem PROPOSTA: "Você vai acordar aqui."; sem lugar livre,
"Não há lugar livre ao lado.". Nunca dorme. Todo estado marca (o quebrado também: o colchão segue ali).

| móvel | porquê |
|---|---|
| `cama_hospitalar` | a lista do pedido |
| `cama_de_casal` | a lista do pedido |
| `cama_de_solteiro` | a lista do pedido |
| `beliche` | a lista do pedido |
| `maca` | a lista do pedido |
| `colchao_no_chao` | a lista do pedido |
| `rede_de_dormir` | PROPOSTA: a rede é de dormir (a Q22) |

## 4. NADA (177)

| porquê | móveis |
|---|---|
| assento: não tem onde guardar (22) | `cadeira_giratoria`, `banquinho`, `cadeira_de_espera`, `cadeira_de_rodas`, `banco_de_praca`, `banco_de_shopping`, `cadeira_de_plastico`, `cadeiras_empilhadas`, `cadeira_de_madeira`, `banco_de_igreja`, `sofa`, `poltrona`, `cadeira_de_cabeleireiro`, `cadeira_de_diretor`, `cadeira_fixa`, `cadeira_em_longarina`, `assento_de_embarque`, `cadeira_de_fio`, `mesinha_infantil`, `cadeira_de_pressao`, `cadeira_de_coleta`, `cadeira_de_dentista` |
| a água e a louça: sem compartimento (nenhuma água gerada) (9) | `bebedouro_de_galao`, `bebedouro_seco`, `pia_batismal`, `privada`, `pia_de_banheiro`, `box_de_banheiro`, `privada_de_aco`, `tanque_de_lavar`, `lavabo_cirurgico` |
| máquina ou aparelho: sem compartimento de guardar (36) | `copiadora`, `balanca_de_farmacia`, `monitor_hospitalar`, `tv_de_tubo`, `painel_de_controle`, `quadro_eletrico`, `macaco_hidraulico`, `secador_de_cabelo`, `motor_no_cavalete`, `compressor_de_ar`, `tv_no_suporte`, `torno_mecanico`, `capela_de_exaustao`, `foco_cirurgico`, `central_de_radio`, `portico_detector`, `prensa_excentrica`, `posto_de_solda`, `esteira_de_roletes`, `relogio_de_ponto`, `betoneira`, `caldeirao_basculante`, `plataforma_de_manutencao`, `console_de_radar`, `macaco_de_aviao`, `reator_de_agitacao`, `ensacadeira`, `banco_de_baterias`, `tripe_de_camera`, `respirador`, `negatoscopio`, `aparelho_de_raio_x`, `balanca_antropometrica`, `coifa`, `moenda_de_cana`, `balanca_decimal` |
| objeto ou estrutura sem lugar de guardar (31) | `vaso_de_planta_seca`, `suporte_de_soro`, `cilindro_de_oxigenio`, `balanco`, `escorregador`, `gangorra`, `manequim`, `escada_rolante`, `altar`, `ambao`, `castical`, `grade_de_cela`, `porta_de_cela`, `mangueira_enrolada`, `pilha_de_pneus`, `vaso_decorativo`, `organizador_de_fila`, `botijao_de_gas`, `berco`, `guarda_chuva`, `guarda_sol`, `churrasqueira`, `material_de_obra`, `bandeirinhas`, `lenha_empilhada`, `estante_de_partitura`, `latas_de_tinta`, `confessionario`, `velario`, `pneu_pintado`, `skate` |
| da parede, do teto ou da janela: não guarda (23) | `quadro_branco`, `biombo`, `quadro_negro`, `quadro_na_parede`, `cortina_rasgada`, `relogio_de_parede`, `extintor`, `regua_de_gases`, `cortina_de_trilho`, `quadro_de_investigacao`, `riscos_na_parede`, `painel_de_palhetas`, `monitor_de_voo`, `placa_de_pictograma`, `espelho_falso`, `regua_de_altura`, `abrigo_de_mangueira`, `corrimao_de_parede`, `porta_prontuarios`, `trilho_de_ganchos`, `persiana`, `forro_pendurado`, `fuligem_na_parede` |
| camada ou miúdo do chão: o que se vê é o lixo (o papel, o vidro, a lata vazia) (37) | `papelada`, `garrafas_quebradas`, `tapete_sujo`, `entulho_solto`, `lixo_espalhado`, `pneu_solto`, `lixo_na_laje`, `papelada_na_laje`, `entulho_na_laje`, `pneu_na_laje`, `sacola_rasgada`, `jornal_no_chao`, `garrafa_pet`, `garrafas_de_vidro`, `latas_amassadas`, `cacos_de_vidro`, `papeis_espalhados`, `livros_caidos`, `prateleiras_caidas`, `latinha`, `jornal_enrolado`, `pilha_de_jornais`, `revistas`, `faixa_guia_no_piso`, `mancha_na_baia`, `casco_de_garrafa`, `copo_descartavel`, `lixo_acumulado`, `folha_presa`, `manequim_desmontado`, `cedulas_espalhadas`, `brinquedos_no_chao`, `miudos_dos_silos`, `mangueira_estendida`, `forro_caido`, `computador_no_chao`, `cacos_de_louca` |
| a cesta aberta, desenhada vazia (o que se vê é o que tem) (1) | `cesta` |
| mesa sem gaveta (o que fica em cima é desenho) (12) | `mesa_de_jogos`, `mesa_de_lanchonete`, `mesa_de_bar`, `mesa_de_sinuca`, `mesa_de_restaurante`, `mesa_de_centro`, `mesa_de_jantar`, `mesa_de_refeitorio`, `maca_de_exame`, `mesa_cirurgica`, `mesa_de_interrogatorio`, `mesa_de_pingue_pongue` |
| o revirado: o desenho já é o vasculhado (1) | `arquivo_revirado` |
| as cubas desenhadas vazias (a peça aberta mostra o de dentro) (1) | `buffet` |
| o carrinho de bebê vazio (o nome do desenho) (1) | `carrinho_de_bebe` |
| aberto: o que se vê (o entulho, a massa, o cimento) não é loot (1) | `carrinho_de_mao` |
| o cilindro de ar não é loot da Alpha (1) | `suporte_de_epr` |
| o necrotério: a gaveta guarda corpo, não item (1) | `camara_fria_de_gavetas` |

## 5. Os contratos, os riscos e as perguntas

- **Com o pacote 1** (D-g1): o ajudante do loot lê o `GuardaDaMobilia.temFicha(m)` e o `papel(m)` (não uma lista própria), para os 4
  guardados novos ganharem loot; e o `GuardaDaMobilia.vazioPeloDesenho(m, estado, variante)` para não gravar a tabela no aberto, no
  tombado, no quebrado e nas variantes vazias. O tamanho é só do pacote 2.
- **Com a L0:** as tabelas `vasculhar/*` e `vasculhar/lixo` e o `Vasculhar.usar` (a marca do anexo; o posto à mão pela tag).
- **Com a S0:** o abrir e o fechar pelo `SonsDosMateriais.abrir/fechar(MateriaisDaMobilia.material(m, variante))` (até a S0, o barril).
- **Com a R-A2 (D-r):** ⚠ o `armario_aereo` tem o contorno de 1 px (`BlocoMovel.formaEmPe`, o padrão com a altura 1): o jogador quase
  não consegue mirar nele. O pedido: uma linha no `formaEmPe` (a caixa de 4 a 16 px encostada na parede). Até lá, ele vasculha só se
  o jogador acertar o contorno.
- **Os riscos:** o volume (75 vasculháveis, muitos numerosos: a gôndola, a carteira, a mesa de escritório): a chance de 25% e o vazio
  das tabelas seguram; a medida no jogo diz. A troca do tamanho num mundo de antes (acima).
- **As perguntas do dono** que tocam aqui seguem o padrão do plano: Q22 (as camas marcam: sim, e a rede como PROPOSTA), Q36 (quem
  abre a tela e quem se vasculha: esta lista), Q37 (a chance: 25%).

## 6. O medido (20/11/2026, as rodadas `alpha-l1p2` e `alpha-l1p2-b`; a semente 20261003)

- **As telas:** 5 (o criado-mudo, o funil), 9 (o gaveteiro, o armário de remédios, o de cozinha: o ejetor), 18 (a geladeira, o
  guarda-roupa, o armário de armas, a estante nova), 27 (o guarda-volumes do terminal); os 5 papéis com o loot do pacote 1 dentro.
- **O vasculhar** (40 lugares de cada, o `/dd loot moveis amostra`): a gôndola 28%, o fogão 20%, a mesa de baia 18%, a arara 28%, a
  prateleira de remédios 13%, o saco de lixo 8% (a conta: de ~6 a ~24%). A marca no anexo sobreviveu ao chunk descarregar e voltar.
- **A cama:** marcou o renascer ao lado; o jogador renasceu ali.
- **O contar** (729 chunks no centro da metrópole): 18 tipos de guardado (3.194), 52 de vasculhável (8.551), as 7 camas (636); as fichas
  por chunk: a mediana 3, o p99 25, o máximo 29. Nenhum zero de desenho: os 4 "só nas formas vazias" tinham 1 na amostra (o carro de
  limpeza, o forno, a lavadora) ou são o raro de 1 em 10 (o cofre fechado).

## 7. O conserto da revisão independente (21/11/2026)

- O vasculhável de dois blocos posto à mão: o gancho da L0 marcava só os pés (o lugar clicado) e o sorteio é na cabeceira. O
  `BlocoMovelDuplo.setPlacedBy` marca a cabeceira; o `GameTestsL1.aEsteiraPostaAMaoNasceReviradaNaCabeceira` reprovava antes e passa depois.
  Nenhuma digital muda (o `Mobiliar` não chama o `setPlacedBy`).

