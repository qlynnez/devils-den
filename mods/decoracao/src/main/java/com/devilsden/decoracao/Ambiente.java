package com.devilsden.decoracao;

import java.util.Map;

import com.devilsden.ruinas.cidade.Predio;

/**
 * Os AMBIENTES da decoração (a 1ª leva, 15/10/2026; proposta do agente para o pedido do dono: "Concentre-se nos interiores das cidades,
 * como nos escritórios, nas vendinhas, nos mercados, etc. e itens típicos de farmácias, hospitais, shoppings, praças"; a 2ª leva, no mesmo
 * dia: o shopping, as caras da loja, a escola, a igreja e a casa): o que cada cômodo era. O tipo do prédio dá o ambiente de BASE (doTipo);
 * o andar, o tamanho do cômodo, o sorteio da cara da loja e a ordem dos cômodos do andar dão o do cômodo (Interiores.ambientes).
 */
public enum Ambiente {
	/** As mesas (a baia ou as mesas agrupadas da sala), as cadeiras giratórias, os arquivos, o bebedouro, o vaso seco, a copiadora. */
	ESCRITORIO,
	/** A vendinha, a loja de conveniência, a lojinha do posto: o balcão com a caixa, as prateleiras, a geladeira, o freezer, os engradados. */
	VENDINHA,
	/** A gôndola em fileiras, os caixas na frente, as geladeiras no fundo, os carrinhos e as cestas largados, a banca do hortifrúti. */
	MERCADO,
	/** O balcão, as prateleiras brancas de remédio nas paredes, a gôndola baixa, a balança, as cadeiras de espera. */
	FARMACIA,
	/** O térreo do hospital: o balcão da recepção perto da porta, as fileiras de cadeiras de espera, a cadeira de rodas largada. */
	RECEPCAO,
	/** Os quartos do hospital: as camas na parede, o soro, o monitor apagado, o biombo, o armário de remédios, o carrinho, o oxigênio. */
	ENFERMARIA,
	/** A praça e o parque, a céu aberto: os bancos na beira dos caminhos, as lixeiras, o parquinho, a mesa de jogos, o bebedouro seco. */
	PRACA,
	// ------------------------------------------------------------------------------------------------ a 2ª leva (15/10/2026)
	/** A cara da loja (e a loja do shopping): as araras de roupa, os manequins sem rosto, o balcão com a caixa, o banquinho. */
	LOJA_DE_ROUPA,
	/** A loja de vitrine do shopping (os eletrônicos, os relógios): os balcões de vidro, as prateleiras, as TVs de tubo apagadas. */
	ELETRONICOS,
	/** A cara da loja: o balcão com as banquetas, a geladeira de bebidas, as mesas de bar e as cadeiras de plástico, a sinuca, os cacos. */
	BAR,
	/** A cara da loja: as mesas com a toalha e as cadeiras de madeira, a cozinha no fundo (o fogão industrial), as cadeiras empilhadas. */
	RESTAURANTE,
	/** A cara da loja (e a loja do shopping): o balcão com as banquetas, a chapa (o fogão industrial), as mesinhas de lanchonete. */
	LANCHONETE,
	/** O corredor do shopping (e o saguão do terminal): os bancos, os vasos secos, a escada rolante parada, o manequim largado. */
	SHOPPING,
	/** A praça de alimentação do shopping: as mesas de lanchonete com as cadeiras de plástico, as lixeiras, o lixo. */
	PRACA_DE_ALIMENTACAO,
	/** A sala de aula: as carteiras em fileiras viradas para o quadro-negro, a mesa do professor, os armários de aço, a estante. */
	ESCOLA,
	/** A nave da igreja: os bancos em fileiras virados para o altar, o ambão, os castiçais apagados, a pia batismal seca. */
	IGREJA,
	/** A sala da casa: o sofá, a poltrona, a TV de tubo, a mesa de centro, o tapete sujo. */
	SALA,
	/** O quarto: a cama (de casal ou de solteiro) com a cabeceira na parede, o criado-mudo, o guarda-roupa. */
	QUARTO,
	/** A cozinha: o fogão, a geladeira e a pia na parede, a mesa de jantar com as cadeiras. */
	COZINHA,
	/** O banheiro: a privada, a pia e o box, secos. */
	BANHEIRO,
	/** A casa de um cômodo só (a quitinete): a cama, o fogão, a geladeira, o sofá e a TV juntos. */
	QUITINETE,
	// ------------------------------------------------------------------------------------------------ a 3ª leva (16/10/2026)
	/** A delegacia: o balcão perto da porta, as mesas agrupadas, os arquivos, o armário de armas (vazio, fechado), a cela de grade no canto. */
	DELEGACIA,
	/** A cela (a sala pequena da delegacia; o bloco de celas do presídio): o beliche, a privada de aço e, na sala grande, as grades. */
	CELA,
	/** O quartel dos bombeiros: os armários vermelhos, os capacetes no gancho, as mangueiras enroladas (secas), o banco, a mesa. */
	BOMBEIROS,
	/** O refeitório (o da indústria e o do presídio): as mesas compridas com os bancos presos, o balcão, o fogão industrial, a geladeira. */
	REFEITORIO,
	/** O galpão da indústria: as prateleiras porta-pallet em fileiras, as bancadas de ferramentas, os tambores, os engradados. */
	GALPAO,
	// ------------------------------------------------------------------------------------------------ a 4ª leva (16/10/2026)
	/** O escritório da INDÚSTRIA (a sala de controle): os painéis de controle apagados, os quadros elétricos, as bancadas, os arquivos. */
	ESCRITORIO_DA_INDUSTRIA,
	/** A oficina do posto (o piso de concreto debaixo da chapa): a bancada, as pilhas de pneus, o macaco, o carrinho de ferramentas. */
	OFICINA,
	/** A cara da loja: as máquinas de lavar (secas) em fila na parede, o balcão, os cestos de roupa, o banco de espera. */
	LAVANDERIA,
	/** A cara da loja: as bancadas com o espelho na parede, as cadeiras de cabeleireiro na frente delas, o secador de capacete. */
	CABELEIREIRO,
	/** O estoque do fundo do mercado: as prateleiras porta-pallet, os engradados, as caixas, os tambores. */
	DEPOSITO,
	// --------------------------------------------------------------------- o comércio das cidades (a ressalva 5 do dono, 16/10/2026)
	/**
	 * O salão da AGÊNCIA do banco (o cômodo do térreo mais perto da fachada): os organizadores de fila em frente do balcão dos caixas, as
	 * fileiras de cadeiras de espera viradas para ele, as mesas dos gerentes com as cadeiras, os arquivos, o bebedouro, a papelada.
	 */
	AGENCIA,
	/** Os CAIXAS do banco (atrás do balcão de vidro): as cadeiras giratórias viradas para o balcão, os gaveteiros, os arquivos, a papelada. */
	CAIXAS,
	/**
	 * A OFICINA MECÂNICA da rua (o galpão; a do posto continua a OFICINA): as bancadas, as pilhas de pneus, o compressor, o motor no
	 * cavalete, o macaco, os carrinhos de ferramentas, os tambores, os pneus soltos; os carros desmontados são do mod Carros.
	 */
	MECANICA,
	/** A FEIRA a céu aberto (nos corredores e nos becos): o lixo, os sacos, as caixas de papelão, os engradados, as cadeiras dos feirantes. */
	FEIRA,
	/** Sem móvel (o depósito pequeno demais, o prédio sem interior). */
	NENHUM,
	// ---------------------------------------------------------------- a atualização de variação (a frente 2D, 17/10/2026; o plano §9.2: no fim)
	/**
	 * A DIRETORIA (a cara nova da parte 2; o pedido do dono: "a cadeira do chefe diferente da dos funcionários"): a sala de uma mesa só do
	 * escritório, promovida no PÓS-PASSE (a receita do cômodo é a do escritório, que não muda): a cadeira de diretor na mesa, as cadeiras
	 * fixas de visita na frente dela, o tampo com os papéis, o telefone ou o notebook. Uma por andar de escritório, em ~55% deles; nunca pela
	 * tabela do tipo (Interiores.parteDois). A ÁREA DE SERVIÇO ficou no corte 2 (o plano §12), reservada para depois desta.
	 */
	DIRETORIA,
	// ================================================================ a decoração parte 3, onda 1 (o commit de reserva da onda 1 da decoração parte 3, 18/10/2026; a lista §7.4)
	// Os ambientes da onda, em blocos por frente. A 1D trocou as linhas do TERMINAL (o SAGUAO), do HANGAR e da TORRE_DE_CONTROLE (a sala de
	// controle) no POR_NOME (18/10/2026; nenhum dos três está na amostra da digital das receitas: ela não muda).
	// ---- o bloco da 1D (a decoração de dentro) ----
	/** A ÁREA DE SERVIÇO (a pendência da parte 2): o tanque de lavar, a máquina, o varal e o cesto, colada na cozinha. */
	AREA_DE_SERVICO,
	/** O SAGUÃO do terminal: a linha do check-in a 6 da fachada da frente, as ilhas de assentos; o fundo é a RESTITUICAO. */
	SAGUAO,
	/** A ESPERA (a sala de embarque do andar de cima): os assentos virados para o vidro do pátio, o balcão do portão. */
	ESPERA,
	/** A RESTITUIÇÃO: o fundo do saguão, em volta das esteiras. */
	RESTITUICAO,
	/** A REVISTA (a do terminal; a do presídio é a mesma, na onda 2). */
	REVISTA,
	/** O HANGAR do aeroporto (o grande e o hangarzinho): a corrida de bancadas e armários na parede, longe do meio. */
	HANGAR,
	// ---- a divisa entre o bloco da 1D e o da 1F: nenhuma frente edita estas três linhas ----
	//
	// ---- o bloco da 1F (a decoração de fora: as obras das bases, a usinagem e o metrô) ----
	/** O ALOJAMENTO da base militar (o dos bombeiros é outro nome, ALOJAMENTO_DOS_BOMBEIROS, reservado para a onda 2). */
	ALOJAMENTO,
	/** As outras partes da base: a sala de rádio, o paiol, a garagem, o hangar do caça, a torre e a guarita da portaria. */
	SALA_DE_RADIO, PAIOL, GARAGEM_MILITAR, HANGAR_DO_CACA, TORRE_DA_BASE, GUARITA_MILITAR,
	/** A USINAGEM (o galpão pela planta): os tornos em fileira com o corredor. */
	USINAGEM,
	/** O metrô, fora dos Predio: a plataforma (a rasa e a ilha), o mezanino, o acesso (os patamares, as passagens) e a via (o lastro). */
	PLATAFORMA_DO_METRO, MEZANINO_DO_METRO, ACESSO_DO_METRO, VIA_DO_METRO,
	// ================================================================ a decoração parte 3, onda 2 (a frente 2S, 30/10/2026; a lista §3.4, setores_do_hospital)
	// Os SETORES DO HOSPITAL, promovidos no pós-passe (InterioresDaSaude.setores): o Interiores.ambientes não muda (o hospital continua a
	// recepção e os quartos), e a sala promovida troca a receita pela do setor. O RAIO_X, a LAVANDERIA_HOSPITALAR e o NECROTERIO nascem na
	// onda 4, com as máquinas deles (a lista).
	/** O CORREDOR de cada andar de cima (o corredor, o hall da escada e as 2 primeiras salas): o posto de enfermagem, a espera curta, as macas. */
	CORREDOR_DO_HOSPITAL,
	/** A TRIAGEM (a sala de emergência do térreo, as 2 salas mais perto do saguão): as macas de exame, a cama, o carrinho, o biombo. */
	TRIAGEM,
	/** O CONSULTÓRIO (o do hospital; o do posto de saúde, na onda 4, é o mesmo): a maca de exame, a mesa do médico, a cadeira do paciente. */
	CONSULTORIO,
	/** O LABORATÓRIO do hospital (o da indústria e o da mina, fundidos, ficam para a 3I): a corrida de bancadas, a capela, o armário. */
	LABORATORIO,
	/** A FARMÁCIA INTERNA do hospital: as prateleiras de remédio nas paredes, o armário, a bancada, o balcão de entrega. */
	FARMACIA_INTERNA,
	/** O CENTRO CIRÚRGICO (o 1º andar): a mesa cirúrgica no meio, o foco no teto, o carrinho de emergência, o monitor, o soro, o cilindro. */
	CENTRO_CIRURGICO,
	/** A UTI (as salas vizinhas do centro cirúrgico): as camas com a régua de gases na cabeceira, os monitores, o soro, a cortina de trilho. */
	UTI,
	// ================================================================ a decoração parte 3, onda 2 (a frente 2A, 31/10/2026; a lista §3.1 e §3.2: os cômodos do quartel, da delegacia e do presídio)
	// Promovidos no pós-passe (InterioresDaEmergencia.comodos), como os setores da 2S: o Interiores.ambientes não muda, e a sala promovida é
	// refeita com a receita dela e o sorteio da 2A. A REVISTA do presídio é a mesma do terminal; a ENFERMARIA do presídio, a de sempre. A
	// SALA_DE_PROVAS e o CARTORIO da delegacia nascem na onda 4 (a lista), com o armário de provas e a máquina de escrever.
	/** A GARAGEM do quartel (o cômodo do térreo das baias): os armários e os capacetes na parede, o EPI de prontidão ao lado da baia, a roupa de produtos perigosos. */
	GARAGEM_DOS_BOMBEIROS,
	/** O PLANTÃO do quartel (a sala do lado da garagem, o escritório do desenho): a central de rádio, o mapa na parede, a mesa. */
	PLANTAO,
	/** O ALOJAMENTO do quartel (o andar de cima): os beliches de ferro, os armários, a mesa, o sofá com a TV de tubo (o da base é o ALOJAMENTO). */
	ALOJAMENTO_DOS_BOMBEIROS,
	/** O INTERROGATÓRIO da delegacia de 2 andares (uma das salas de cima): a mesa chumbada com a argola, as duas cadeiras. */
	INTERROGATORIO,
	/** A ADMINISTRAÇÃO do presídio (o térreo do prédio da eclusa): o escritório e a diretoria, a sala saqueada às vezes. */
	ADMINISTRACAO,
	/** A OFICINA do presídio (a de marcenaria, o térreo grande de um pavilhão): as bancadas, os engradados, as caixas (a de costura na onda 4). */
	OFICINA_DO_PRESIDIO,
	// ================================================================ a decoração parte 3, onda 3 (a frente 3D, 05/11/2026; a lista §3.12 a §3.16)
	// As CARAS NOVAS da loja e o QUARTO DE CRIANÇA são promovidos no pós-passe (Interiores3D.refazer), como os setores da 2S: o
	// Interiores.ambientes não muda (a digital das receitas fica a de hoje). Os pedaços AO AR (o quintal, a varanda e a laje da casa; a quadra,
	// o pátio e a frente da escola, a base 5; o piso do coreto; o cofre do banco) vão no FIM do Interiores.comodos e nascem com o ambiente
	// deles (a zona); nenhum móvel deles nas receitas: todos refeitos no pós-passe com o sorteio da 3D. O ESQUELETO é a OBRA e o MURO os
	// RESTOS (o doNome), na 3D.
	/** A PADARIA (a cara nova da loja): o balcão com a estufa e as banquetas, o forno de lastro no fundo, o balcão refrigerado dos frios. */
	PADARIA,
	/** O AÇOUGUE (a cara nova da loja): o balcão refrigerado em fila de frente para a porta, o freezer, a bancada, o balcão com a caixa. */
	ACOUGUE,
	/** O MATERIAL DE CONSTRUÇÃO (a cara nova da loja): as prateleiras, os sacos de cimento, os tijolos, os carrinhos de mão, o balcão. */
	MATERIAL_DE_CONSTRUCAO,
	/** O QUARTO DE CRIANÇA (a cara nova do quarto: o menor das casas de 2 quartos ou mais): a cama com a colcha, o baú, os brinquedos, o berço. */
	QUARTO_DE_CRIANCA,
	/** O QUINTAL da casa e do sobrado (o CHAO do lote, a céu aberto: a frente, o corredor do lado, o fundo), fora do caminho da porta. */
	QUINTAL,
	/** A VARANDA LARGA da casa (a fileira do quintal colada na fachada, debaixo da laje de telha: os lados da porta). */
	VARANDA,
	/** A LAJE do sobrado (o terraço dentro da mureta, em cima do telhado de laje). */
	LAJE_DA_CASA,
	/** A OBRA parada (o esqueleto: o térreo e os andares com a laje em cima): a betoneira, o material, o carrinho de mão, o entulho. */
	OBRA,
	/** Os RESTOS da casa derrubada (o muro: o piso de dentro do contorno, a céu aberto): os móveis que sobraram no entulho. */
	RESTOS,
	/** A QUADRA da escola, a céu aberto (a base 5): as bandeirinhas da festa junina. */
	QUADRA,
	/** O PÁTIO de terra da escola (entre o bloco das salas e a quadra, a céu aberto, e o concreto do fundo sem quadra: a base 5): o parquinho. */
	PATIO_DA_ESCOLA,
	/** O CORETO da praça e do parque (o piso da plataforma, o y 2): as estantes de partitura, as cadeiras. */
	CORETO,
	/** O COFRE do banco (o chão de concreto atrás da porta redonda) e o pé do caixa eletrônico: as cédulas espalhadas. */
	COFRE,
	// ================================================================ a decoração parte 3, onda 4 (a frente 4A, 06/11/2026; a lista §3.5 e §3.6)
	// Os PEDAÇOS DAS ALAS DE CIMA do terminal (Aeroporto4A.cortar: o terminal não tem lojas de parede; a imigração, o free shop e a revistaria
	// são pedaços cortados da ala, no FIM do Interiores.comodos; as receitas de sempre leem a ala inteira, e nada delas anda) e o VESTIÁRIO da
	// entrada do distrito (promovido e refeito, Industria4A). Nenhum móvel deles nas receitas de sempre: todos refeitos com o sorteio da 4A.
	/** A IMIGRAÇÃO do internacional (a faixa da ala de cima perto do alto da escada): a fileira de cabines sem país, a fila na frente. */
	IMIGRACAO,
	/** O FREE SHOP do internacional (um canto da ala de cima, depois da imigração): as torres de perfume em ilhas e na parede, o caixa. */
	FREE_SHOP,
	/** A REVISTARIA (um canto da ala de cima, no regional e no internacional): os expositores em degraus nas paredes e em ilhas, o caixa. */
	REVISTARIA,
	/** O VESTIÁRIO da entrada do distrito (o cômodo pequeno do térreo colado no refeitório): os bancos com o cabideiro, os armários. */
	VESTIARIO,
	// ================================================================ a decoração parte 3, onda 4 (a frente 4R, 06/11/2026; a lista §3.4 e §3.14)
	// As caras que as Ruínas da 4R desenham e a decoração ainda não mobília (NASCEM VAZIAS: a 4D e a 4S as enchem): a GARAGEM da casa (o
	// cômodo de dentro da garagem, Obras4R.garagem) e as salas do POSTO DE SAÚDE (PostosDeSaude.salas; o consultório do posto é o
	// CONSULTORIO da 2S). O Comodos4R marca a zona do cômodo; o Interiores.ambientes a respeita.
	/** A GARAGEM da casa (a 4R): o carro (o Carros, a 4C) e a tralha (a 4D). */
	GARAGEM,
	/** A ESPERA do posto de saúde (a 4R): as longarinas, o balcão de recepção, a TV, o bebedouro (a 4S). */
	ESPERA_DO_POSTO,
	/** A SALA DE VACINA do posto (a 4R): a geladeira de vacinas, a mesa, a cadeira de coleta (a 4S). */
	SALA_DE_VACINA,
	/** A SALA DE CURATIVO do posto (a 4R): a maca de exame, o carrinho de curativo (a 4S). */
	SALA_DE_CURATIVO,
	/** A ODONTOLOGIA do posto (a 4R): a cadeira de dentista (a 4S). */
	ODONTOLOGIA,
	/** A FARMÁCIA BÁSICA do posto (a 4R): o balcão, as prateleiras de remédio, o armário (a 4S). */
	FARMACIA_BASICA,
	// ================================================================ a decoração parte 3, onda 4 (a frente 4S, 12/11/2026; a lista §3.1 e §3.4)
	// Os SETORES do hospital que a 2S deixou para a onda 4 (o RAIO_X, a LAVANDERIA_HOSPITALAR e o NECROTERIO, com as máquinas deles) e os
	// CÔMODOS da delegacia e do presídio que a 2A deixou (a SALA_DE_PROVAS e o CARTORIO, com o armário de provas e a máquina de escrever; a
	// OFICINA_DE_COSTURA, com a máquina de costura; e a LAVANDERIA_DO_PRESIDIO, com a lavadora), promovidos no pós-passe e refeitos com o
	// sorteio da 4S (Saude4S, Emergencia4S), como os setores da 2S: o Interiores.ambientes não muda; nenhum móvel deles nas receitas de sempre.
	/** O RAIO-X do hospital (a sala do térreo logo depois da triagem): o aparelho de raio-x, o negatoscópio, o biombo, a cadeira de rodas. */
	RAIO_X,
	/** A LAVANDERIA do hospital (uma sala do fundo do térreo): as lavadoras industriais em fila na parede, os cestos, o balcão de dobrar. */
	LAVANDERIA_HOSPITALAR,
	/** O NECROTÉRIO do hospital (a sala mais do fundo do térreo): a câmara fria de gavetas na parede, a maca, a lixeira de pedal. */
	NECROTERIO,
	/** A SALA DE PROVAS da delegacia de 2 andares (uma das salas de cima): os armários-gaiola com os sacos, os arquivos, as caixas. */
	SALA_DE_PROVAS,
	/** O CARTÓRIO da delegacia de 2 andares (uma das salas de cima): as mesas do escrivão com a máquina de escrever, os arquivos, o balcão. */
	CARTORIO,
	/** A OFICINA DE COSTURA do presídio (a oficina do 2º pavilhão, numa parte dos presídios): as máquinas de costura em fileira, os cestos. */
	OFICINA_DE_COSTURA,
	/** A LAVANDERIA do presídio (o térreo grande do 3º pavilhão): as lavadoras industriais na parede, os cestos, as mesas de dobrar. */
	LAVANDERIA_DO_PRESIDIO,
	// ================================================================ a decoração parte 3, onda 4 (a frente 4D, 13/11/2026; a lista §3.1, §3.17 e o corte 11)
	// A CABINE DA POLÍCIA da praça e do parque (a base comunitária da 4R: o cômodo de dentro dela, Obras4R.cabine), refeita com a receita
	// dela e o sorteio da 4D (Praca4D.cabines): o Interiores.ambientes não muda (o cômodo de 2 células segue a PRACA na base). A PLATAFORMA
	// da estação e o ARMAZÉM do terminal (os tipos das Ruínas que eram NENHUM): as caras novas da 4D pelo Ambiente.doNome (a balança
	// decimal, a divergência 1 do pedido: "as linhas novas da PLATAFORMA (ao ar) e do ARMAZEM"); nenhum móvel deles nas receitas de sempre,
	// todos refeitos com o sorteio da 4D; o guardado deles, o de antes (o do tipo sem ambiente).
	/** A CABINE DA POLÍCIA (a base comunitária da praça e do parque): o balcão, a cadeira, a central de rádio. */
	BASE_COMUNITARIA,
	/** A PLATAFORMA da estação (ao ar, debaixo do abrigo): a balança decimal de pesar carga. */
	PLATAFORMA_DA_ESTACAO,
	/** O ARMAZÉM do terminal de carga (o galpão da ferrovia): a balança decimal junto da porta do cais. */
	ARMAZEM;

	/**
	 * O ambiente de BASE de cada tipo de prédio, PELO NOME do tipo (a 3ª leva, 16/10/2026): o tipo novo das Ruínas que ainda não existe no main
	 * (o PRESIDIO do M4A3, feito ao mesmo tempo) já tem a linha e se liga sozinho quando o tipo nascer. O InterioresTest reprova o tipo das
	 * Ruínas sem linha aqui (antes era o switch sem default que não compilava).
	 */
	static final Map<String, Ambiente> POR_NOME = Map.ofEntries(
			// a parte 3 (a 1D, 18/10/2026): a torre de controle é a sala de controle (os painéis, os quadros elétricos), não o escritório
			Map.entry("TORRE", ESCRITORIO), Map.entry("TORRE_DE_CONTROLE", ESCRITORIO_DA_INDUSTRIA), Map.entry("ESTACAO", ESCRITORIO),
			Map.entry("CONVENIENCIA", VENDINHA), Map.entry("POSTO", VENDINHA),
			// a LOJA ganha a cara pelo sorteio (a vendinha, a roupa, o bar, o restaurante, a lanchonete)
			Map.entry("LOJA", VENDINHA), Map.entry("MERCADO", MERCADO), Map.entry("FARMACIA", FARMACIA), Map.entry("HOSPITAL", RECEPCAO),
			// a parte 3 (a 1D): o terminal deixa de ser o shopping (o saguão, a revista, a restituição e a espera: InterioresDoAeroporto)
			Map.entry("PARQUE", PRACA), Map.entry("PRACA", PRACA), Map.entry("SHOPPING", SHOPPING), Map.entry("TERMINAL", SAGUAO),
			Map.entry("ESCOLA", ESCOLA), Map.entry("IGREJA", IGREJA), Map.entry("CASA", SALA), Map.entry("SOBRADO", SALA), Map.entry("EDIFICIO", SALA),
			// a 3ª leva: a delegacia e os bombeiros; o presídio do M4A3 (ainda não existe no main: liga pelo nome quando nascer)
			Map.entry("DELEGACIA", DELEGACIA), Map.entry("BOMBEIROS", BOMBEIROS), Map.entry("PRESIDIO", CELA),
			// o comércio (16/10/2026): a agência do banco, a oficina mecânica e a feira a céu aberto
			Map.entry("BANCO", AGENCIA), Map.entry("OFICINA", MECANICA), Map.entry("FEIRA", FEIRA),
			// a borracharia de beira de estrada (a 3R, 31/10/2026): a OFICINA do posto (as bancadas, os pneus, o compressor)
			Map.entry("BORRACHARIA", OFICINA),
			// o posto de saúde (a 4R, 06/11/2026): a espera; as salas pela zona (Comodos4R)
			Map.entry("POSTO_DE_SAUDE", ESPERA_DO_POSTO),
			// os que não têm interior de morar nem de comprar (o galpão da cidade e o armazém da ferrovia: os guardados viram a bancada)
			Map.entry("ESQUELETO", NENHUM), Map.entry("MURO", NENHUM), Map.entry("ESTACIONAMENTO", NENHUM), Map.entry("GALPAO", NENHUM),
			// a parte 3 (a 1D): o hangar ganha a oficina na parede (o ambiente HANGAR)
			Map.entry("HANGAR", HANGAR), Map.entry("TANQUES", NENHUM), Map.entry("ARMAZEM", NENHUM), Map.entry("PATIO_DE_CARGA", NENHUM),
			Map.entry("PORTICO", NENHUM), Map.entry("PLATAFORMA", NENHUM), Map.entry("ROTATORIA", NENHUM));

	/** O ambiente de BASE do tipo do prédio (pelo nome; o tipo sem linha fica sem móvel, e o InterioresTest reprova). */
	public static Ambiente doTipo(Predio.Tipo tipo) {
		return doNome(tipo.name());
	}

	/** O ambiente de base pelo nome do tipo (o PRESIDIO já tem a linha). */
	public static Ambiente doNome(String nome) {
		Ambiente a = POR_NOME.getOrDefault(nome, NENHUM);
		// a 3D (05/11/2026; a lista §3.15): o ESQUELETO deixa de ser NENHUM e é a OBRA (o tipo mais numeroso sem móvel); o MURO, os RESTOS (ao
		// ar); na regra de antes da 3D e no mundo sem a parte 3, os de antes
		if (a == NENHUM && ("ESQUELETO".equals(nome) || "MURO".equals(nome)) && RegraDa3D.ativa()) {
			return "ESQUELETO".equals(nome) ? OBRA : RESTOS;
		}
		// a 4D (13/11/2026; a divergência 1): a PLATAFORMA da estação (ao ar) e o ARMAZEM do terminal deixam de ser NENHUM (a balança decimal); na
		// regra de antes da 4D e no mundo sem a parte 3, os de antes
		if (a == NENHUM && ("PLATAFORMA".equals(nome) || "ARMAZEM".equals(nome)) && RegraDa4D.ativa()) {
			return "PLATAFORMA".equals(nome) ? PLATAFORMA_DA_ESTACAO : ARMAZEM;
		}
		return a;
	}

	/** O ambiente é de um pedaço ao ar da 3D (o quintal, a varanda, a laje, a quadra, o pátio da escola, o coreto, o cofre)? */
	public boolean aoArDa3D() {
		return this == QUINTAL || this == VARANDA || this == LAJE_DA_CASA || this == QUADRA || this == PATIO_DA_ESCOLA || this == CORETO
				|| this == COFRE;
	}

	/** O ambiente é da 3D (os pedaços ao ar, a OBRA e os RESTOS, as caras novas, o quarto de criança): nenhum móvel nas receitas de sempre. */
	public boolean da3D() {
		return this.aoArDa3D() || this == OBRA || this == RESTOS || this == PADARIA || this == ACOUGUE || this == MATERIAL_DE_CONSTRUCAO
				|| this == QUARTO_DE_CRIANCA;
	}

	/** O ambiente é de um pedaço da ala de cima do terminal (a 4A: a imigração, o free shop, a revistaria): nenhum móvel nas receitas de sempre. */
	public boolean da4A() {
		return this == IMIGRACAO || this == FREE_SHOP || this == REVISTARIA;
	}

	/** O ambiente é da 4R (a garagem e as salas do posto de saúde: nascem vazios, a decoração da onda 4 os enche)? */
	public boolean da4R() {
		return this == GARAGEM || this == ESPERA_DO_POSTO || this == SALA_DE_VACINA || this == SALA_DE_CURATIVO || this == ODONTOLOGIA
				|| this == FARMACIA_BASICA;
	}

	/** O ambiente é da 4S (os setores e os cômodos promovidos por ela): nenhum móvel nas receitas de sempre. */
	public boolean da4S() {
		return this == RAIO_X || this == LAVANDERIA_HOSPITALAR || this == NECROTERIO || this == SALA_DE_PROVAS || this == CARTORIO
				|| this == OFICINA_DE_COSTURA || this == LAVANDERIA_DO_PRESIDIO;
	}

	/**
	 * O ambiente é da 4D (a cabine da polícia, a plataforma da estação, o armazém do terminal): nenhum móvel nas receitas de sempre (refeitos
	 * com o sorteio da 4D).
	 */
	public boolean da4D() {
		return this == BASE_COMUNITARIA || this == PLATAFORMA_DA_ESTACAO || this == ARMAZEM;
	}

	/** O tipo das Ruínas tem a linha na tabela (mesmo que seja NENHUM)? */
	public static boolean conhecido(String nome) {
		return POR_NOME.containsKey(nome);
	}

	/** O ambiente é da casa (a sala, o quarto, a cozinha, o banheiro, a quitinete)? */
	public boolean daCasa() {
		return this == SALA || this == QUARTO || this == COZINHA || this == BANHEIRO || this == QUITINETE;
	}
}
