package com.devilsden.decoracao;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Os MÓVEIS da decoração (a 1ª e a 2ª leva, 15/10/2026; a 3ª, 16/10/2026: os guardados, a delegacia, a cela, os bombeiros, o galpão, o
 * refeitório e o lixo na meia-laje; a 4ª, no mesmo dia: a sala de controle da indústria, a oficina do posto, a lavanderia, o cabeleireiro,
 * o quadro, o vaso e a cortina, o lixo de volume na meia-laje; e a ALTURA de verdade dos altos, que dá a colisão de 2 blocos; e, em
 * 16/10/2026, o comércio: o organizador de fila do banco, o motor no cavalete e o compressor da oficina), sem o jogo: o nome do bloco (o id em minúsculas), se tomba (o estado TOMBADO: o
 * móvel caído de frente), se é DUPLO (dois blocos, a cabeceira e os pés: as camas, a escada rolante, a sinuca), se é PASSÁVEL (as camadas
 * no chão e a cesta não fecham o caminho) e a ALTURA do formato (px). A ORDEM é a do lab/gera_decoracao.py (o BlocosDaDecoracaoTest confere os arquivos de cada um).
 * ⚑ Os novos entram no FIM.
 */
public enum Mobilia {
	// o escritório
	MESA_DE_ESCRITORIO(false, 12), MESA_DE_BAIA(false, 16), CADEIRA_GIRATORIA(true, 14), ARQUIVO_DE_ACO(true, 15), BEBEDOURO_DE_GALAO(true, 16),
	COPIADORA(false, 11), VASO_DE_PLANTA_SECA(true, 14), QUADRO_BRANCO(true, 14), PAPELADA(false, 1),
	// a vendinha e a loja
	BALCAO(false, 14), BALCAO_COM_CAIXA(false, 16), PRATELEIRA_DE_PAREDE(true, 16), FREEZER_HORIZONTAL(false, 11),
	GELADEIRA_DE_BEBIDAS(true, 16), ENGRADADOS(true, 14), BANQUINHO(true, 10),
	// o mercado
	GONDOLA(true, 16), CAIXA_DE_MERCADO(false, 12), CARRINHO_DE_COMPRAS(true, 15), CESTA(false, 5), BANCA_DE_CAIXOTES(false, 11),
	// a farmácia
	PRATELEIRA_DE_REMEDIOS(true, 16), BALANCA_DE_FARMACIA(true, 16), CADEIRA_DE_ESPERA(true, 14),
	// o hospital
	CAMA_HOSPITALAR(false, 11), CADEIRA_DE_RODAS(true, 15), SUPORTE_DE_SORO(true, 16), BIOMBO(true, 15), ARMARIO_DE_REMEDIOS(true, 16),
	CARRINHO_DE_EMERGENCIA(true, 14), CILINDRO_DE_OXIGENIO(true, 15), MONITOR_HOSPITALAR(true, 16),
	// a praça
	BANCO_DE_PRACA(false, 13), LIXEIRA_DE_POSTE(true, 14), BALANCO(false, 16), ESCORREGADOR(false, 16), GANGORRA(false, 7),
	MESA_DE_JOGOS(false, 12), BEBEDOURO_SECO(false, 13),
	// ------------------------------------------------------------------------------------------------ a 2ª leva (15/10/2026)
	// o shopping
	MANEQUIM(true, 28), ARARA_DE_ROUPAS(true, 15), BANCO_DE_SHOPPING(false, 9), ESCADA_ROLANTE(false, 16), MESA_DE_LANCHONETE(true, 12),
	CADEIRA_DE_PLASTICO(true, 15), BALCAO_DE_VIDRO(false, 12),
	// o restaurante e o bar
	MESA_DE_BAR(true, 12), CADEIRAS_EMPILHADAS(true, 21), MESA_DE_SINUCA(false, 13), GARRAFAS_QUEBRADAS(false, 1), FOGAO_INDUSTRIAL(false, 16),
	MESA_DE_RESTAURANTE(true, 12), CADEIRA_DE_MADEIRA(true, 16),
	// a escola
	CARTEIRA(true, 14), MESA_DO_PROFESSOR(false, 12), QUADRO_NEGRO(true, 14), ARMARIO_DE_ACO(true, 26), ESTANTE_DE_LIVROS(true, 16),
	// a igreja
	BANCO_DE_IGREJA(true, 15), ALTAR(false, 15), AMBAO(true, 14), CASTICAL(true, 16), PIA_BATISMAL(false, 13),
	// a casa
	CAMA_DE_CASAL(false, 11), CAMA_DE_SOLTEIRO(false, 11), CRIADO_MUDO(true, 10), GUARDA_ROUPA(true, 29), SOFA(true, 15), POLTRONA(true, 16),
	TV_DE_TUBO(true, 15), MESA_DE_CENTRO(true, 6), TAPETE_SUJO(false, 1), FOGAO(true, 14), GELADEIRA(true, 28), PIA_DE_COZINHA(false, 14),
	MESA_DE_JANTAR(true, 13), PRIVADA(false, 15), PIA_DE_BANHEIRO(false, 13), BOX_DE_BANHEIRO(false, 16),
	// o lixo das ruas (e dos cômodos)
	SACO_DE_LIXO(false, 10), SACOS_DE_LIXO(false, 11), ENTULHO_SOLTO(false, 6), LIXO_ESPALHADO(false, 1), PNEU_SOLTO(false, 4),
	CAIXA_DE_PAPELAO(true, 11),
	// ------------------------------------------------------------------------------------------------ a 3ª leva (16/10/2026)
	// os guardados novos (o overhaul do loot: o baú e o barril viram o móvel do cômodo)
	GAVETEIRO(true, 13), ARMARIO_DE_COZINHA(true, 16), ARMARIO_DE_ARMAS(true, 26), ARMARIO_DE_BOMBEIRO(true, 26),
	BANCADA_DE_FERRAMENTAS(false, 14), TAMBOR(true, 15),
	// a delegacia e o presídio
	GRADE_DE_CELA(false, 16), PORTA_DE_CELA(false, 16), BELICHE(false, 16), PRIVADA_DE_ACO(false, 12),
	// os bombeiros
	MANGUEIRA_ENROLADA(false, 5), CAPACETES_NO_GANCHO(true, 14),
	// o galpão e o refeitório (as indústrias)
	PRATELEIRA_PORTA_PALLET(false, 26), MESA_DE_REFEITORIO(false, 12),
	// o lixo na calçada de meia-laje (a camada fina, meio bloco abaixo: em cima da laje)
	LIXO_NA_LAJE(false, 1), PAPELADA_NA_LAJE(false, 1),
	// ------------------------------------------------------------------------------------------------ a 4ª leva (16/10/2026)
	// o escritório da indústria (a sala de controle) e o quadro elétrico
	PAINEL_DE_CONTROLE(false, 14), QUADRO_ELETRICO(true, 16),
	// a oficina do posto
	PILHA_DE_PNEUS(true, 16), MACACO_HIDRAULICO(true, 6), CARRINHO_DE_FERRAMENTAS(true, 14),
	// a lavanderia e o cabeleireiro (as caras novas da loja)
	MAQUINA_DE_LAVAR(true, 15), CESTO_DE_ROUPA(true, 9), CADEIRA_DE_CABELEIREIRO(true, 20), BANCADA_COM_ESPELHO(false, 13),
	SECADOR_DE_CABELO(true, 24),
	// as paredes e as janelas: o quadro sem desenho, o vaso, a cortina rasgada (o quadro e a cortina não fecham o caminho)
	QUADRO_NA_PAREDE(false, 1), VASO_DECORATIVO(true, 12), CORTINA_RASGADA(false, 1),
	// o lixo de volume na calçada de meia-laje (meio bloco abaixo, em cima da laje)
	SACO_NA_LAJE(false, 2), SACOS_NA_LAJE(false, 3), CAIXA_NA_LAJE(false, 3), ENTULHO_NA_LAJE(false, 1), PNEU_NA_LAJE(false, 1),
	// ---------------------------------------------------------------- o comércio das cidades (a ressalva 5 do dono, 16/10/2026)
	// o salão do banco: o organizador de fila (o poste cromado com a fita até o próximo); a oficina mecânica: o motor no cavalete e o
	// compressor de ar
	ORGANIZADOR_DE_FILA(true, 15), MOTOR_NO_CAVALETE(true, 14), COMPRESSOR_DE_AR(true, 14),
	// ---------------------------------------------------------------- a atualização de variação (a frente 1L, 17/10/2026; o plano §9.2)
	// o lixo novo das ruas, os MIÚDOS (o pedido do dono: "sacolas plásticas, jornais, papel, vidro quebrado, garrafas, latas"): a sacola
	// rasgada, o jornal no chão (sem letra), a garrafa PET, as garrafas de vidro, as latas amassadas e os cacos do vidro de janela (as
	// GARRAFAS_QUEBRADAS são os cacos de garrafa); passáveis, sem colisão, dois arranjos pela posição; na meia-laje, o LIXO_NA_LAJE
	SACOLA_RASGADA(false, 4), JORNAL_NO_CHAO(false, 1), GARRAFA_PET(false, 3), GARRAFAS_DE_VIDRO(false, 3), LATAS_AMASSADAS(false, 2),
	CACOS_DE_VIDRO(false, 1),
	// ---------------------------------------------------------------- a atualização de variação (a frente 2D, 17/10/2026; o plano §9.2, com o
	// corte 2 do §12: 10 dos 15 blocos de prioridade A; o buffet, a maca, a TV no suporte, o colchão e o tanque de lavar ficam reservados,
	// nesta ordem, para depois destes). O pedido do dono: "identificar itens complementares aos já existentes"; no escritório, "a cadeira
	// do chefe diferente da dos funcionários" e os papéis no chão. Os de PAREDE (o relógio, o extintor, o espelho: naParede) vão no bloco de
	// cima do piso sem gastar a célula do chão (a capacidade CIMA do pós-passe, Interiores.parteDois)
	CADEIRA_DE_DIRETOR(true, 20), CADEIRA_FIXA(true, 15), ARQUIVO_REVIRADO(true, 15), PAPEIS_ESPALHADOS(false, 1), RELOGIO_DE_PAREDE(false, 1),
	EXTINTOR(false, 1), ESPELHO_DE_BANHEIRO(false, 1), BOTIJAO_DE_GAS(true, 9), CADEIRA_EM_LONGARINA(false, 14), LIVROS_CAIDOS(false, 2),
	// ================================================================ a decoração parte 3, onda 1 (o commit de reserva da onda 1 da decoração parte 3, 18/10/2026; a lista §7.4)
	// Os ids da onda, em blocos por frente, com os modelos e as texturas PROVISÓRIOS (a caixa lisa dos módulos lab/decoracao3_*.py): cada
	// frente troca só as linhas do bloco dela (o tomba, a altura) e a ficha dela no fim deste arquivo. O plano: o plano-onda1 da pasta
	// docs/design/estudos/decoracao3.
	// ---- o bloco da 1D (a decoração de dentro): as 5 pendências da parte 2 (na ordem reservada), o aeroporto, o mercado e o berço ----
	BUFFET(false, 15), MACA(true, 12), TV_NO_SUPORTE(false, 1), COLCHAO_NO_CHAO(false, 2), TANQUE_DE_LAVAR(false, 14),
	BALCAO_DE_CHECK_IN(false, 16), ASSENTO_DE_EMBARQUE(true, 14), PRATELEIRAS_CAIDAS(false, 2), PRODUTOS_NO_CHAO(false, 3), BERCO(true, 14),
	// ---- a divisa entre o bloco da 1D e o da 1F: nenhuma frente edita estas três linhas (o git junta os dois ramos sem conflito) ----
	//
	// ---- o bloco da 1F (a decoração de fora): o torno da usinagem, os miúdos de verdade das ruas e o carrinho de bebê vazio ----
	TORNO_MECANICO(false, 16), LATINHA(false, 3), JORNAL_ENROLADO(false, 3), PILHA_DE_JORNAIS(false, 6), REVISTAS(false, 1),
	CARRINHO_DE_BEBE(true, 15),
	// ================================================================ a decoração parte 3, onda 2 (a frente 2S, 30/10/2026; a lista §3.3 e §3.4)
	// ---- o bloco da 2S (a saúde e os interiores da base): o baú de pé de cama do alojamento; o carrinho da limpeza, a régua de gases, a
	// cortina de trilho, a maca de exame, a bancada de laboratório e a capela, a mesa cirúrgica e o foco, os remédios espalhados e a
	// faixa-guia do piso (os desenhos no lab/decoracao3_saude.py) ----
	BAU_DE_PE_DE_CAMA(true, 9), CARRO_DE_LIMPEZA(true, 14), REGUA_DE_GASES(false, 1), CORTINA_DE_TRILHO(false, 1), MACA_DE_EXAME(false, 10),
	BANCADA_DE_LABORATORIO(false, 13), CAPELA_DE_EXAUSTAO(false, 26), MESA_CIRURGICA(false, 13), FOCO_CIRURGICO(true, 1),
	REMEDIOS_ESPALHADOS(false, 1), FAIXA_GUIA_NO_PISO(false, 1),
	// ================================================================ a decoração parte 3, onda 2 (a frente 2A, 31/10/2026; a lista §3.1, §3.2 e §3.5)
	// ---- o bloco da 2A (a emergência e o aeroporto por dentro; os desenhos no lab/decoracao3_2a.py): a mesa chumbada do interrogatório, a
	// central de rádio, o quadro da investigação e os riscos na parede da cela; o EPI de prontidão e a roupa de produtos perigosos do quartel
	// e a mancha da baia vazia (o contrato das baias da 2C); a esteira de bagagem do check-in, o raio-x (de dois blocos) com as bandejas e o
	// pórtico da revista, o balcão do portão, o painel de palhetas, o monitor de voo e a placa de pictograma (os do teto e da parede no alto)
	// e o carrinho de bagagem ----
	MESA_DE_INTERROGATORIO(false, 12), CENTRAL_DE_RADIO(true, 20), QUADRO_DE_INVESTIGACAO(false, 1), RISCOS_NA_PAREDE(false, 1),
	EPI_DE_PRONTIDAO(true, 28), ROUPA_DE_PROTECAO_QUIMICA(true, 28), MANCHA_NA_BAIA(false, 1), ESTEIRA_DE_BAGAGEM(false, 8),
	ESTEIRA_DE_RAIO_X(false, 20), BANDEJAS_DA_REVISTA(false, 6), PORTICO_DETECTOR(true, 30), BALCAO_DO_PORTAO(true, 18),
	PAINEL_DE_PALHETAS(true, 1), MONITOR_DE_VOO(true, 1), PLACA_DE_PICTOGRAMA(true, 1), CARRINHO_DE_BAGAGEM(true, 15),
	// ================================================================ a decoração parte 3, onda 3 (a frente 3I, 05/11/2026; a lista §3.6, §3.8, §3.11 e §3.12)
	// ---- o bloco da 3I (a decoração de fora; os desenhos no lab/decoracao3_3i.py): a prensa excêntrica, o posto de solda, a esteira de
	// roletes, o relógio de ponto e os EPIs largados da indústria por dentro; o saco de lixo rasgado, o casco de garrafa, o copo
	// descartável, a embalagem de comida, a sacola enganchada, o lixo acumulado, o guarda-chuva e os objetos perdidos da rua; o guarda-sol
	// das mesas na calçada; a folha de jornal presa (a 1F a deixou para a onda 3, com o vento) ----
	PRENSA_EXCENTRICA(false, 31), POSTO_DE_SOLDA(false, 26), ESTEIRA_DE_ROLETES(false, 11), RELOGIO_DE_PONTO(false, 1), EPIS_LARGADOS(false, 3),
	SACO_DE_LIXO_RASGADO(false, 8), CASCO_DE_GARRAFA(false, 3), COPO_DESCARTAVEL(false, 3), EMBALAGEM_DE_COMIDA(false, 3),
	SACOLA_ENGANCHADA(false, 1), LIXO_ACUMULADO(false, 8), GUARDA_CHUVA(false, 3), OBJETO_PERDIDO(false, 3), GUARDA_SOL(false, 28),
	FOLHA_PRESA(false, 1),
	// ================================================================ a decoração parte 3, onda 3 (a frente 3D, 05/11/2026; a lista §3.9, §3.12 a §3.16)
	// ---- o bloco da 3D (a decoração de dentro; os desenhos no lab/decoracao3_3d.py): o balcão refrigerado e o forno da padaria e do açougue,
	// o manequim desmontado da loja de roupa, as cédulas do banco; o armário aéreo da cozinha, a cadeira de fio, a rede, a churrasqueira, o
	// baú e os brinquedos do quarto de criança, a mesinha infantil; a betoneira, o carrinho de mão e o material da obra parada; as
	// bandeirinhas e a lenha (apagada) da festa junina, o carrinho ambulante da praça e a estante de partitura do coreto ----
	BALCAO_REFRIGERADO(false, 13), FORNO_DE_PADARIA(false, 26), MANEQUIM_DESMONTADO(false, 3), CEDULAS_ESPALHADAS(false, 1),
	ARMARIO_AEREO(false, 1), CADEIRA_DE_FIO(true, 15), REDE_DE_DORMIR(false, 1), CHURRASQUEIRA(false, 28), BAU_DE_BRINQUEDOS(true, 9),
	BRINQUEDOS_NO_CHAO(false, 2), MESINHA_INFANTIL(true, 10), BETONEIRA(false, 24), CARRINHO_DE_MAO(true, 9), MATERIAL_DE_OBRA(false, 12),
	BANDEIRINHAS(false, 1), LENHA_EMPILHADA(false, 9), CARRINHO_AMBULANTE(false, 28), ESTANTE_DE_PARTITURA(true, 16),
	// ================================================================ a decoração parte 3, onda 4 (a frente 4A, 06/11/2026; a lista §3.3, §3.5, §3.6 e §3.8)
	// ---- o bloco da 4A (o aeroporto por dentro, a base, a indústria por dentro e a rua; os desenhos no lab/decoracao3_4a.py): o caldeirão
	// basculante do rancho, a plataforma de manutenção e o console de radar da base (e do hangar e da torre civis); a passarela rolante, a
	// máquina de embalar malas, o guarda-volumes (o guardado do terminal), a torre de perfumes do free shop, o expositor da revistaria, a
	// cabine da imigração, o macaco de avião, o medidor de bagagem e a mochila do terminal; o reator, a ensacadeira, o banco de baterias, o
	// banco do vestiário e os miúdos dos silos da indústria; a lixeira de coleta seletiva da rua ----
	CALDEIRAO_BASCULANTE(false, 16), PLATAFORMA_DE_MANUTENCAO(false, 30), CONSOLE_DE_RADAR(true, 16), ESTEIRA_ROLANTE_PLANA(false, 16),
	MAQUINA_DE_EMBALAR_MALAS(false, 28), GUARDA_VOLUMES(false, 30), TORRE_DE_PERFUMES(false, 28), EXPOSITOR_DE_REVISTAS(false, 24),
	CABINE_DE_IMIGRACAO(false, 30), MACACO_DE_AVIAO(false, 28), MEDIDOR_DE_BAGAGEM(true, 13), MOCHILA(false, 8), REATOR_DE_AGITACAO(false, 28),
	ENSACADEIRA(false, 28), BANCO_DE_BATERIAS(false, 16), BANCO_DE_VESTIARIO(false, 14), MIUDOS_DOS_SILOS(false, 3),
	LIXEIRA_DE_COLETA_SELETIVA(true, 14),
	// ================================================================ a decoração parte 3, onda 4 (a frente 4S, 12/11/2026; a lista §3.1, §3.2 e §3.4)
	// ---- o bloco da 4S (a saúde e a emergência por dentro; os desenhos no lab/decoracao3_4s.py): o armário de provas, o espelho do
	// interrogatório, a régua de altura e o tripé da identificação, a máquina de costura e a bandeja da cela; o suporte de EPR, o abrigo de
	// mangueira e a mangueira estendida dos bombeiros; a cadeira de aferir pressão, a geladeira de vacinas, o expositor giratório, o
	// corrimão de parede, o porta-prontuários, o carro de medicação, o respirador, o carrinho de curativo, o negatoscópio, o aparelho de
	// raio-x, a cadeira de coleta, o carro de anestesia, o lavabo cirúrgico, a lavadora industrial, a câmara fria de gavetas, a balança
	// antropométrica, a cadeira de dentista e a lixeira de pedal da saúde ----
	ARMARIO_DE_PROVAS(true, 28), ESPELHO_FALSO(false, 1), REGUA_DE_ALTURA(false, 1), TRIPE_DE_CAMERA(false, 26), MAQUINA_DE_COSTURA(true, 16),
	BANDEJA_DA_CELA(false, 3), SUPORTE_DE_EPR(false, 15), ABRIGO_DE_MANGUEIRA(false, 1), MANGUEIRA_ESTENDIDA(false, 1),
	CADEIRA_DE_PRESSAO(true, 14), GELADEIRA_DE_VACINAS(true, 26), EXPOSITOR_GIRATORIO(false, 24), CORRIMAO_DE_PAREDE(false, 1),
	PORTA_PRONTUARIOS(false, 1), CARRO_DE_MEDICACAO(true, 15), RESPIRADOR(true, 22), CARRINHO_DE_CURATIVO(true, 14), NEGATOSCOPIO(false, 1),
	APARELHO_DE_RAIO_X(false, 30), CADEIRA_DE_COLETA(true, 16), CARRO_DE_ANESTESIA(true, 26), LAVABO_CIRURGICO(false, 14),
	LAVADORA_INDUSTRIAL(false, 22), CAMARA_FRIA_DE_GAVETAS(false, 30), BALANCA_ANTROPOMETRICA(true, 30), CADEIRA_DE_DENTISTA(false, 28),
	LIXEIRA_DE_PEDAL(true, 11),
	// ================================================================ a decoração parte 3, onda 4 (a frente 4D, 13/11/2026; a lista §3.12 a §3.17)
	// ---- o bloco da 4D (o comércio, o escritório, a casa, a praça, a igreja e a estação por dentro; os desenhos no lab/decoracao3_4d.py): o
	// trilho de ganchos do açougue, o expositor de pães, o carrinho de assadeiras, as latas de tinta, a bancada de inox, a coifa, a garapeira,
	// as roupas no chão; a persiana, as caixas de arquivo, o cofre arrombado, o forro caído e o pendurado, o computador no chão; a gaveta e os
	// cacos de louça; a mesa de pingue-pongue, o confessionário, o velário e a fuligem dele, o pneu pintado do parquinho, a balança decimal e
	// o skate largado ----
	TRILHO_DE_GANCHOS(false, 1), EXPOSITOR_DE_PAES(true, 16), CARRINHO_DE_ASSADEIRAS(false, 26), LATAS_DE_TINTA(false, 14),
	BANCADA_DE_INOX(false, 16), COIFA(true, 1), MOENDA_DE_CANA(false, 20), ROUPAS_NO_CHAO(false, 2), PERSIANA(false, 1),
	CAIXAS_DE_ARQUIVO(false, 12), COFRE_ARROMBADO(false, 14), FORRO_CAIDO(false, 1), FORRO_PENDURADO(false, 1), COMPUTADOR_NO_CHAO(false, 9),
	GAVETA_NO_CHAO(false, 3), CACOS_DE_LOUCA(false, 2), MESA_DE_PINGUE_PONGUE(false, 13), CONFESSIONARIO(false, 28), VELARIO(false, 16),
	FULIGEM_NA_PAREDE(false, 1), PNEU_PINTADO(false, 8), BALANCA_DECIMAL(false, 22), SKATE(false, 3);

	/** Pode tombar (há o modelo deitado)? */
	public final boolean tomba;
	/** A altura do formato do bloco (px). */
	public final int altura;

	Mobilia(boolean tomba, int altura) {
		this.tomba = tomba;
		this.altura = altura;
	}

	/** O nome do bloco (devilsden_decoracao:id). */
	public String id() {
		return this.name().toLowerCase(Locale.ROOT);
	}

	/** Dois blocos (a cabeceira na parede e os pés à frente: as camas, a escada rolante, a sinuca)? */
	public boolean duplo() {
		return this == CAMA_HOSPITALAR || this == ESCADA_ROLANTE || this == MESA_DE_SINUCA || this == CAMA_DE_CASAL || this == CAMA_DE_SOLTEIRO
				|| DUPLOS_2S.contains(this) || DUPLOS_2A.contains(this) || DUPLOS_4S.contains(this) || DUPLOS_4D.contains(this);
		// a 4A não tem de dois blocos (o tombado comprido da plataforma, do macaco, da torre e do expositor é a variante que avança meio
		// bloco na célula da frente, livre na conta)
	}

	/** Não fecha o caminho (as camadas no chão: a papelada, o tapete, o lixo, os cacos; a cesta baixa: o jogador passa por cima)? */
	public boolean passavel() {
		return this == PAPELADA || this == CESTA || this == TAPETE_SUJO || this == LIXO_ESPALHADO || this == GARRAFAS_QUEBRADAS
				|| this == PORTA_DE_CELA || this == PAPEIS_ESPALHADOS || this == LIVROS_CAIDOS || this.naLaje() || this.semColisao()
				|| PASSAVEIS_2A.contains(this) || PASSAVEIS_4D.contains(this);
	}

	/**
	 * Sem colisão nenhuma (a 4ª leva): o quadro pendurado na parede e a cortina rasgada na janela; e, desde a atualização de variação
	 * (17/10/2026), os miúdos do lixo novo (o jogador passa por cima); só o contorno fino para quebrar.
	 */
	public boolean semColisao() {
		return this == QUADRO_NA_PAREDE || this == CORTINA_RASGADA || this.miudo() || this.naParede() || SEM_COLISAO_1D.contains(this)
				|| SEM_COLISAO_1F.contains(this) || SEM_COLISAO_2S.contains(this) || SEM_COLISAO_2A.contains(this) || SEM_COLISAO_3I.contains(this)
				|| SEM_COLISAO_3D.contains(this) || SEM_COLISAO_4A.contains(this) || SEM_COLISAO_4S.contains(this) || SEM_COLISAO_4D.contains(this);
	}

	/**
	 * Vai NA PAREDE, no bloco de cima do piso, sem gastar a célula do chão (a capacidade CIMA da parte 2, 17/10/2026): o relógio, o extintor e
	 * o espelho do banheiro, pendurados acima do móvel baixo (a pia, a mesa) ou da célula livre. O Mobiliar só os põe onde o bloco de cima tem
	 * ar e a parede de trás está lá; sem colisão (não prendem quem passa rente à parede).
	 */
	public boolean naParede() {
		return this == RELOGIO_DE_PAREDE || this == EXTINTOR || this == ESPELHO_DE_BANHEIRO || NA_PAREDE_1D.contains(this)
				|| NA_PAREDE_1F.contains(this) || NA_PAREDE_2S.contains(this) || NA_PAREDE_2A.contains(this) || NA_PAREDE_3I.contains(this)
				|| NA_PAREDE_3D.contains(this) || NA_PAREDE_4S.contains(this) || NA_PAREDE_4D.contains(this);
	}

	/**
	 * O de parede que, NESTA VARIANTE, fica no CHÃO da célula (a frente 3D, 05/11/2026): o armário aéreo caído no chão com os cacos (a
	 * variante 6). O modelo dele é do chão (de y 0), e o Mobiliar o põe no bloco do piso, como os outros do chão, sem colisão.
	 */
	public boolean noChaoNaVariante(int variante) {
		// a 4S (12/11/2026): o porta-prontuários caído no chão com as pastas (a 3) e o filme do negatoscópio caído (a 5)
		return this == ARMARIO_AEREO && variante == 6 || this == PORTA_PRONTUARIOS && variante == 3 || this == NEGATOSCOPIO && variante == 5
				// a 4D (13/11/2026): os ganchos do trilho caídos no chão (a 5)
				|| this == TRILHO_DE_GANCHOS && variante == 5;
	}

	/**
	 * Vai PENDURADO NO TETO (a base 1, a frente 2S, 30/10/2026; o TETO da parte 2 só punha a luminária emprestada): no bloco debaixo do teto
	 * da célula, só onde ele tem ar e o teto, a face de baixo firme (Interiores.Sala.noTeto; no mundo, o Mobiliar.porNoTeto). O foco cirúrgico
	 * da 2S; a 2A acrescenta os dela na ficha dela (a placa de pictograma suspensa, o monitor de voo, o painel de palhetas). O TOMBADO de um
	 * pendurado é o caído no chão: vai no chão, como os outros.
	 */
	public boolean noTeto() {
		return NO_TETO_2S.contains(this) || NO_TETO_2A.contains(this) || NO_TETO_4D.contains(this);
	}

	/**
	 * O pendurado que, NESTA VARIANTE, vai na PAREDE em vez do teto (a frente 2A, 31/10/2026; a base 2, a parede no alto): o painel de
	 * palhetas no alto da parede do saguão (as variantes 0 a 4; a 5 e a 6 são o suspenso, no teto) e a placa de pictograma presa na parede (a
	 * 14 e a 15). Vai no bloco DELE, como o do teto (o y do Movel é o dele): o ar nele e a parede de trás firme na altura dele
	 * (Interiores.Sala.naParedeAlta; no mundo, o Mobiliar.porNaParedeAlta). Sem colisão. O TOMBADO é o caído no chão, como o do teto.
	 */
	public boolean naParedeNaVariante(int variante) {
		// a 4D (13/11/2026): a coifa em cima do fogão industrial, no bloco debaixo do teto, presa na parede atrás do fogão (o duto encosta no
		// teto: o telhado do restaurante não é firme para pendurar, a parede é)
		return this == PAINEL_DE_PALHETAS && variante <= 4 || this == PLACA_DE_PICTOGRAMA && variante >= 14 || this == COIFA;
	}

	/**
	 * A altura do formato NESTA VARIANTE (a 2A: o EPI de prontidão é o cabideiro alto nas variantes 0 a 2 e o kit de saída rápida, baixo, no
	 * chão, nas 3 a 5): o BlocoMovelComVariante dá a colisão por ela; os outros, a altura do móvel.
	 */
	public int alturaDaVariante(int variante) {
		// a 3I (05/11/2026): o posto de solda (a cortina alta, a caída, a máquina, o carrinho), o lixo acumulado (o alto e o baixo, em degraus
		// que não fecham o caminho) e o guarda-sol (o mastro; a mesa; o caído)
		return switch (this) {
			case EPI_DE_PRONTIDAO -> variante >= 3 ? 10 : this.altura;
			case POSTO_DE_SOLDA -> variante == 5 ? 2 : variante >= 6 && variante <= 9 ? 11 : variante == 10 || variante == 11 ? 16 : variante == 12 ? 5
					: this.altura;
			case LIXO_ACUMULADO -> (variante & 1) == 1 ? 4 : this.altura;
			case GUARDA_SOL -> variante == 8 || variante == 9 ? 2 : variante >= 10 ? 12 : this.altura;
			// a 3D (05/11/2026): o forno pequeno de uma porta; a churrasqueira desmoronada, as de tambor e de ferro, as tombadas; a betoneira
			// tombada; o material baixo (a pilha de 2, o saco desfeito, o leque, as telhas, a desmoronada); o carrinho ambulante revirado e
			// tombado; o carrinho de mão encostado de pé (as alças para cima) e de cabeça para baixo
			case FORNO_DE_PADARIA -> variante >= 4 ? 16 : this.altura;
			case CHURRASQUEIRA -> variante == 2 ? 10 : variante == 4 || variante == 6 ? 14 : variante == 5 || variante == 7 ? 6 : variante == 3 ? 26
					: this.altura;
			case BETONEIRA -> variante == 5 ? 11 : this.altura;
			case MATERIAL_DE_OBRA -> variante == 1 || variante == 2 || variante == 3 ? 6 : variante == 7 ? 5 : variante == 8 ? 4 : this.altura;
			case CARRINHO_AMBULANTE -> variante == 9 ? 14 : variante == 10 ? 12 : this.altura;
			case CARRINHO_DE_MAO -> variante == 4 ? 16 : variante == 5 ? 12 : this.altura;
			// a 4A (06/11/2026): os tombados compridos no chão (a plataforma, a máquina de embalar, a torre, o expositor, o macaco), o caldeirão
			// basculado até o fim, o banco do vestiário com o cabideiro e o quebrado, a lixeira de inox caída
			// (as alturas medidas no modelo do lab/decoracao3_4a.py, 10/11/2026: o tombado de frente pelo tombar do gerador)
			case PLATAFORMA_DE_MANUTENCAO -> variante == 4 ? 15 : this.altura;
			case MAQUINA_DE_EMBALAR_MALAS -> variante == 4 ? 4 : this.altura;
			case TORRE_DE_PERFUMES -> variante == 5 ? 12 : this.altura;
			case EXPOSITOR_DE_REVISTAS -> variante == 5 ? 8 : this.altura;
			case MACACO_DE_AVIAO -> variante == 3 ? 13 : variante == 4 ? 9 : this.altura;
			case BANCO_DE_VESTIARIO -> variante >= 2 && variante <= 5 ? 26 : variante == 6 ? 8 : this.altura;
			case LIXEIRA_DE_COLETA_SELETIVA -> variante == 10 ? 7 : this.altura;
			// a 4S (12/11/2026): o tripé caído no chão; o cilindro de EPR rolado; o expositor tombado; a cadeira de rodas dobrada (a de pé
			// com as manoplas, a caída de lado baixa); a balança sem a haste
			case TRIPE_DE_CAMERA -> variante == 2 ? 3 : this.altura;
			case SUPORTE_DE_EPR -> variante == 6 ? 4 : this.altura;
			case EXPOSITOR_GIRATORIO -> variante == 4 ? 10 : this.altura;
			case CADEIRA_DE_RODAS -> variante == 3 ? 6 : variante >= 1 ? 16 : this.altura;
			case BALANCA_ANTROPOMETRICA -> variante == 1 ? 22 : this.altura;
			// a 4D (13/11/2026): o carrinho de assadeiras tombado (o leque no chão); as latas lado a lado, a aberta, a tombada e a amassada; a
			// garapeira tombada; as caixas de arquivo desabadas; o cofre virado de costas; o velário tombado e as velas no chão; a balança
			// tombada e a de coluna partida; o pneu arrancado, deitado; o carrinho de compras amassado
			case CARRINHO_DE_ASSADEIRAS -> variante == 3 || variante == 7 ? 6 : this.altura;
			case LATAS_DE_TINTA -> variante == 2 ? 7 : variante == 3 || variante == 4 ? 9 : variante == 5 || variante == 6 ? 6 : variante == 7 ? 5 : this.altura;
			case MOENDA_DE_CANA -> variante == 2 ? 9 : this.altura;
			case CAIXAS_DE_ARQUIVO -> variante == 3 ? 6 : this.altura;
			case COFRE_ARROMBADO -> variante == 2 ? 10 : this.altura;
			case VELARIO -> variante == 2 ? 8 : variante == 3 ? 3 : this.altura;
			case BALANCA_DECIMAL -> variante == 2 ? 7 : variante == 3 ? 12 : this.altura;
			case PNEU_PINTADO -> variante >= 12 ? 4 : this.altura;
			case CARRINHO_DE_COMPRAS -> variante == 6 ? 13 : this.altura;
			default -> this.altura;
		};
	}

	/**
	 * Vai no TRILHO do teto, de 3 de alto (a cortina de trilho da 2S): só no pé-direito de 3, no bloco do MEIO (o modelo desce até 4 px do
	 * chão e sobe até o teto); a célula do chão fica livre de móvel (o pano passa por ela, sem colisão).
	 */
	public boolean doTrilho() {
		return DO_TRILHO_2S.contains(this);
	}

	/** Um MIÚDO do lixo novo das ruas (a atualização de variação, 17/10/2026): a sacola rasgada, o jornal, as garrafas, as latas, os cacos? */
	public boolean miudo() {
		return this.ordinal() >= SACOLA_RASGADA.ordinal() && this.ordinal() <= CACOS_DE_VIDRO.ordinal() || MIUDOS_1F.contains(this) || MIUDOS_3I.contains(this);
	}

	/** Lixo de VOLUME (a cota do lixo: 1 por célula de 8 blocos de calçada): o saco, os sacos, a caixa, o pneu, o entulho? */
	public boolean volume() {
		return this == SACO_DE_LIXO || this == SACOS_DE_LIXO || this == CAIXA_DE_PAPELAO || this == PNEU_SOLTO || this == ENTULHO_SOLTO;
	}

	/**
	 * Precisa do bloco de CIMA livre (a revisão da 4ª leva, 16/10/2026): o formato passa de 1 bloco (os altos, que desde a 4ª leva seguram
	 * até 2 blocos) ou o modelo sobe pela parede (as bancadas com o painel e o espelho, a cortina). Onde o mundo tem algo em cima (o teto
	 * baixo, o entulho, a laje que caiu), o Mobiliar não põe: o móvel atravessava o teto.
	 */
	public boolean precisaDoDeCima() {
		return this.altura > 16 || this == BANCADA_DE_FERRAMENTAS || this == BANCADA_COM_ESPELHO || this == CORTINA_RASGADA
				|| PEDEM_O_DE_CIMA_1D.contains(this) || PEDEM_O_DE_CIMA_1F.contains(this) || PEDEM_O_DE_CIMA_2S.contains(this)
				|| PEDEM_O_DE_CIMA_2A.contains(this) || PEDEM_O_DE_CIMA_3I.contains(this) || PEDEM_O_DE_CIMA_3D.contains(this)
				|| PEDEM_O_DE_CIMA_4A.contains(this) || PEDEM_O_DE_CIMA_4S.contains(this) || PEDEM_O_DE_CIMA_4D.contains(this);
	}

	/**
	 * Os de 1 bloco cujo modelo ainda passa um pouco do bloco (o monitor da mesa, a caixa registradora, a torneira, o pavio do castiçal, a
	 * estufa e o baleiro do balcão, as garrafas da mesa de bar; de 16,2 a 20 px: a conta do lab/gera_decoracao.py, conferida pelo
	 * BlocosDaDecoracaoTest): a parte 2 não pendura o extintor, o espelho nem o varal em cima deles.
	 */
	private static final Set<Mobilia> PASSAM_DO_BLOCO = Set.of(ARMARIO_DE_COZINHA, BALCAO_COM_CAIXA, BALCAO, CAIXA_DE_MERCADO, CASTICAL,
			CRIADO_MUDO, FOGAO, FREEZER_HORIZONTAL, GONDOLA, MESA_DE_BAIA, MESA_DE_BAR, MESA_DE_ESCRITORIO, PAINEL_DE_CONTROLE, PIA_DE_COZINHA,
			// a parte 2: o arquivo revirado tombado (a gaveta puxada fica para cima)
			ARQUIVO_REVIRADO);

	/** O modelo (de alguma variante) passa de 16 px: o bloco de cima não fica livre de todo (a parte 2, 17/10/2026)? */
	public boolean passaDoBloco() {
		return this.precisaDoDeCima() || this.duplo() || PASSAM_DO_BLOCO.contains(this) || PASSAM_DO_BLOCO_1D.contains(this)
				|| PASSAM_DO_BLOCO_1F.contains(this) || PASSAM_DO_BLOCO_2S.contains(this) || PASSAM_DO_BLOCO_2A.contains(this)
				|| PASSAM_DO_BLOCO_3I.contains(this) || PASSAM_DO_BLOCO_3D.contains(this) || PASSAM_DO_BLOCO_4A.contains(this)
				|| PASSAM_DO_BLOCO_4S.contains(this) || PASSAM_DO_BLOCO_4D.contains(this);
	}

	/** Vai no bloco de cima do piso (o quadro, na altura da parede: a revisão da 4ª leva), não no bloco do chão. */
	public boolean noBlocoDeCima() {
		return this == QUADRO_NA_PAREDE;
	}

	/** A camada que fica meio bloco abaixo (em cima da laje de meio bloco da calçada: a 3ª leva)? */
	public boolean naLaje() {
		return this == LIXO_NA_LAJE || this == PAPELADA_NA_LAJE || this == SACO_NA_LAJE || this == SACOS_NA_LAJE || this == CAIXA_NA_LAJE
				|| this == ENTULHO_NA_LAJE || this == PNEU_NA_LAJE;
	}

	/**
	 * Os GUARDADOS (a 3ª leva, 16/10/2026; o overhaul do loot, [[loot-overhaul-futuro]]): têm o inventário de 27 e abrem como o baú. O baú e o
	 * barril que a Construcao põe viram um deles, com a mesma tabela de loot (Guardados); os que o Interiores põe nascem vazios (já revirados).
	 */
	private static final Set<Mobilia> GUARDADOS = Set.of(ARQUIVO_DE_ACO, ARMARIO_DE_REMEDIOS, CARRINHO_DE_EMERGENCIA, GELADEIRA_DE_BEBIDAS,
			ARMARIO_DE_ACO, CRIADO_MUDO, GUARDA_ROUPA, GELADEIRA, GAVETEIRO, ARMARIO_DE_COZINHA, ARMARIO_DE_ARMAS, ARMARIO_DE_BOMBEIRO,
			BANCADA_DE_FERRAMENTAS, TAMBOR);

	/**
	 * Tem o inventário (abre na tela)? Desde a R-A2 da Alpha (19/11/2026), quem diz é o GuardaDaMobilia (o jeito GUARDADO), que parte da
	 * lista de antes ({@link #naListaDosGuardados}); hoje os dois dão o mesmo.
	 */
	public boolean guardado() {
		return GuardaDaMobilia.temFicha(this);
	}

	/**
	 * Está na LISTA DOS GUARDADOS de antes (o GUARDADOS da 3ª leva e as fichas das frentes, os GUARDADOS_*)? O ponto de partida do
	 * GuardaDaMobilia (a R-A2): os de hoje, com 27 lugares. Os novos entram pelo GuardaDaMobilia (a L1), não aqui.
	 */
	boolean naListaDosGuardados() {
		return GUARDADOS.contains(this) || GUARDADOS_1D.contains(this) || GUARDADOS_1F.contains(this) || GUARDADOS_2S.contains(this)
				|| GUARDADOS_2A.contains(this) || GUARDADOS_3D.contains(this) || GUARDADOS_4A.contains(this) || GUARDADOS_4S.contains(this)
				|| GUARDADOS_4D.contains(this);
		// a 3I não tem guardado novo
	}

	/**
	 * Os de madeira (e os de pano e de papel): o machado (a tag "axe" do lab/gera_decoracao.py; o teste confere), a dureza e a cor do mapa;
	 * o som sai do MateriaisDaMobilia (a tabela que a S0 gerou, móvel a móvel); daqui sai só a reserva dele, o deHoje do móvel fora da tabela.
	 */
	private static final Set<Mobilia> DE_MADEIRA = Set.of(MESA_DE_ESCRITORIO, MESA_DE_BAIA, PAPELADA, BALCAO,
			BALCAO_COM_CAIXA, BANQUINHO, BANCA_DE_CAIXOTES,
			// a 2ª leva
			MESA_DE_SINUCA, MESA_DE_RESTAURANTE, CADEIRA_DE_MADEIRA, MESA_DO_PROFESSOR, QUADRO_NEGRO,
			ESTANTE_DE_LIVROS, BANCO_DE_IGREJA, ALTAR, AMBAO, CAMA_DE_CASAL, CAMA_DE_SOLTEIRO,
			CRIADO_MUDO, GUARDA_ROUPA, SOFA, POLTRONA, MESA_DE_CENTRO, TAPETE_SUJO,
			PIA_DE_COZINHA, MESA_DE_JANTAR, SACO_DE_LIXO, SACOS_DE_LIXO, LIXO_ESPALHADO,
			CAIXA_DE_PAPELAO,
			// a 3ª leva
			GAVETEIRO, ARMARIO_DE_COZINHA, BANCADA_DE_FERRAMENTAS, LIXO_NA_LAJE, PAPELADA_NA_LAJE,
			// a 4ª leva
			BANCADA_COM_ESPELHO, QUADRO_NA_PAREDE, CORTINA_RASGADA, CESTO_DE_ROUPA, SACO_NA_LAJE, SACOS_NA_LAJE, CAIXA_NA_LAJE,
			// a atualização de variação (17/10/2026): o plástico fino e o papel do lixo novo
			SACOLA_RASGADA, JORNAL_NO_CHAO,
			// a parte 2 (a frente 2D, 17/10/2026): as folhas soltas e os livros caídos
			PAPEIS_ESPALHADOS, LIVROS_CAIDOS);

	/** De madeira (o machado, a dureza e a cor do mapa; o som, pelo MateriaisDaMobilia)? */
	public boolean madeira() {
		return DE_MADEIRA.contains(this) || DE_MADEIRA_1D.contains(this) || DE_MADEIRA_1F.contains(this) || DE_MADEIRA_2S.contains(this)
				|| DE_MADEIRA_2A.contains(this) || DE_MADEIRA_3I.contains(this) || DE_MADEIRA_3D.contains(this) || DE_MADEIRA_4A.contains(this)
				|| DE_MADEIRA_4S.contains(this) || DE_MADEIRA_4D.contains(this);
	}

	/**
	 * Quantas VARIANTES desenhadas o móvel tem (a capacidade VAR da parte 2, 17/10/2026; o bloco é o BlocoMovelComVariante, a variante 0 é o
	 * desenho de antes): a mesa de escritório 6 (o monitor de hoje, o notebook, os papéis empilhados com as pastas, a impressora de mesa, o
	 * telefone, a vazia), a cadeira giratória 3 (as cores do tecido), o balcão 4 (o de antes, a estufa de salgados, o baleiro, os papéis e o
	 * telefone da recepção), a mesa de bar 2 (a de antes, as garrafas e os copos); os outros, 1.
	 */
	public int variantes() {
		return switch (this) {
			// a 2A (31/10/2026; a base 6): o 7º desenho da mesa, o rádio de base da central_de_radio
			// a 4S (12/11/2026): o 8º ao 11º, a máquina de escrever do escrivão (com a folha no rolo, sem a folha com a pilha, coberta pela capa,
			// a folha e a pilha)
			case MESA_DE_ESCRITORIO -> 11;
			case CADEIRA_GIRATORIA -> 3;
			// a 4D (13/11/2026): o 5º ao 8º desenho, a chopeira (inteira e sem uma torneira) e a máquina de café (com as xícaras e sem, o porta-filtro
			// solto): as variantes 4 a 7 (a ficha CO 21 pedia a 4 e a 5, de quando o teto era 5; desde a base 6 da 2A, o teto é 15)
			case BALCAO -> 8;
			case MESA_DE_BAR -> 2;
			// a 3I (05/11/2026): o colchão no chão da 1D ganha o em pé (a 2); a porta-pallet e o tapete, pela ficha da 3I
			case COLCHAO_NO_CHAO -> 3;
			// a parte 3: pelas fichas das frentes (abaixo); sem linha, 1
			// a 4A (06/11/2026): a ficha dela (os novos e as variantes novas do armário de aço, da caixa de papelão, do baú de pé de cama e do
			// monitor de voo) vem antes das outras (os de hoje que ela muda têm a linha só nela)
			// a 4S (12/11/2026): a ficha dela vem antes de todas (os de hoje que ela muda têm a linha só nela)
			// a 4D (13/11/2026): a ficha dela vem antes de todas (os de hoje que ela muda têm a linha só nela: o carrinho de compras, a latinha)
			default -> VARIANTES_4D.getOrDefault(this, VARIANTES_4S.getOrDefault(this, VARIANTES_4A.getOrDefault(this, VARIANTES_1D.getOrDefault(this,
					VARIANTES_1F.getOrDefault(this, VARIANTES_2S.getOrDefault(this, VARIANTES_2A.getOrDefault(this, VARIANTES_3I.getOrDefault(this,
					VARIANTES_3D.getOrDefault(this, 1)))))))));
		};
	}

	// ================================================================ as fichas da parte 3 (o commit de reserva da onda 1 da decoração parte 3, 18/10/2026)
	// O que o tomba e a altura não dizem dos ids da onda (e dos de antes que a frente muda: a gôndola e os balcões da 1D, a garrafa PET e o
	// jornal da 1F), numa ficha por frente: cada uma mexe só nas linhas dela; os métodos de cima leem as duas. Vazias: o de sempre.
	// ---- a ficha da 1D (só a 1D mexe nestas linhas) ----
	// a frente 1D (18/10/2026): o colchão, as prateleiras caídas e os produtos no chão são camadas (o jogador passa por cima); a TV no suporte
	// é de parede (o CIMA da parte 2); o tanque passa do bloco (a torneira); o berço e o colchão são de madeira e de pano (o machado)
	private static final Set<Mobilia> SEM_COLISAO_1D = Set.of(COLCHAO_NO_CHAO, PRATELEIRAS_CAIDAS, PRODUTOS_NO_CHAO);
	private static final Set<Mobilia> NA_PAREDE_1D = Set.of(TV_NO_SUPORTE);
	private static final Set<Mobilia> PEDEM_O_DE_CIMA_1D = Set.of();
	private static final Set<Mobilia> PASSAM_DO_BLOCO_1D = Set.of(TANQUE_DE_LAVAR);
	private static final Set<Mobilia> GUARDADOS_1D = Set.of();
	private static final Set<Mobilia> DE_MADEIRA_1D = Set.of(BERCO, COLCHAO_NO_CHAO);
	/**
	 * As variantes da 1D (o desenho de cada uma no lab/decoracao3_dentro.py; a 0 é a de antes): a gôndola 6 (de hoje, o andar de cima caído,
	 * os dois em V, o esqueleto, os últimos produtos, o último sozinho), a prateleira de parede 3 (de hoje, a tábua pendurada, os últimos), a
	 * de remédios 4 (de hoje, o andar do meio caído, o de cima, os dois), o balcão com caixa 4 (de hoje, a gaveta puxada, a gaveta caída, a
	 * registradora arrancada), o caixa de mercado 2 (de hoje, a gaveta pendurada e a esteira cortada); e os novos: o check-in 6, o assento 6,
	 * as prateleiras caídas 4, os produtos 5, o berço 3, a TV no suporte 2 (com a TV, só o suporte), o colchão 2 (largado, dobrado).
	 */
	private static final Map<Mobilia, Integer> VARIANTES_1D = Map.ofEntries(Map.entry(GONDOLA, 6), Map.entry(PRATELEIRA_DE_PAREDE, 3),
			Map.entry(PRATELEIRA_DE_REMEDIOS, 4), Map.entry(BALCAO_COM_CAIXA, 4), Map.entry(CAIXA_DE_MERCADO, 2), Map.entry(BALCAO_DE_CHECK_IN, 6),
			Map.entry(ASSENTO_DE_EMBARQUE, 6), Map.entry(PRATELEIRAS_CAIDAS, 4), Map.entry(PRODUTOS_NO_CHAO, 5), Map.entry(BERCO, 3),
			Map.entry(TV_NO_SUPORTE, 2), Map.entry(COLCHAO_NO_CHAO, 2));
	/**
	 * Os que ABREM (o estado ABERTO da 1D: as portas e as gavetas abertas, o aberto é o vazio): as geladeiras, o guarda-roupa, os armários, o
	 * gaveteiro, o arquivo, o criado-mudo e o armarinho do espelho; o armário de armas também (o desenho dele aberto, com as armas à mostra, é
	 * da 1F nesta onda: até ela, o modelo do aberto é o fechado).
	 */
	private static final Set<Mobilia> ABREM_1D = Set.of(GELADEIRA, GELADEIRA_DE_BEBIDAS, GUARDA_ROUPA, ARMARIO_DE_ACO, ARMARIO_DE_COZINHA,
			GAVETEIRO, ARQUIVO_DE_ACO, CRIADO_MUDO, ARMARIO_DE_REMEDIOS, ARMARIO_DE_BOMBEIRO, ESPELHO_DE_BANHEIRO, ARMARIO_DE_ARMAS);
	/**
	 * Os que QUEBRAM (o estado QUEBRADO da 1D, o terceiro jeito de o tempo agir): as três mesas mancas, a cadeira desmontada, o sofá afundado,
	 * a TV estourada, a privada sem a tampa, o box sem o vidro, o balcão de vidro estourado e as camas de estrado partido (as duas metades).
	 */
	private static final Set<Mobilia> QUEBRAM_1D = Set.of(MESA_DE_JANTAR, MESA_DE_RESTAURANTE, MESA_DE_BAR, CADEIRA_DE_MADEIRA, SOFA, TV_DE_TUBO,
			PRIVADA, BOX_DE_BANHEIRO, BALCAO_DE_VIDRO, CAMA_DE_CASAL, CAMA_DE_SOLTEIRO);

	/** Tem o estado ABERTO desenhado (a parte 3, a 1D)? */
	public boolean abre() {
		return ABREM_1D.contains(this) || ABREM_2S.contains(this);
	}

	/** Tem o estado QUEBRADO desenhado (a parte 3, a 1D; e os da 2S)? */
	public boolean quebra() {
		return QUEBRAM_1D.contains(this) || QUEBRAM_2S.contains(this);
	}
	// ---- a divisa entre a ficha da 1D e a da 1F: nenhuma frente edita estas três linhas ----
	//
	// ---- a ficha da 1F (só a 1F mexe nestas linhas) ----
	// (a frente 1F, 18/10/2026: a latinha, o jornal enrolado, a pilha de jornais e as revistas são MIÚDOS do lixo de verdade, sem colisão,
	// no sorteio do monte; o papel pede o machado; as variantes desenhadas pelo lab/decoracao3_fora.py: o torno 6, a latinha 6, a garrafa
	// PET 6 (a 0 é a de antes refeita), o jornal no chão 4 (o de antes, o dobrado, o amarelado, o enrugado), o enrolado 5 (1, 2 e 3 rolos,
	// os jornais na porta, o amarelo), a pilha 3, as revistas 3, o carrinho de bebê 6)
	private static final Set<Mobilia> SEM_COLISAO_1F = Set.of();
	private static final Set<Mobilia> NA_PAREDE_1F = Set.of();
	private static final Set<Mobilia> MIUDOS_1F = Set.of(LATINHA, JORNAL_ENROLADO, PILHA_DE_JORNAIS, REVISTAS);
	private static final Set<Mobilia> PEDEM_O_DE_CIMA_1F = Set.of();
	private static final Set<Mobilia> PASSAM_DO_BLOCO_1F = Set.of();
	private static final Set<Mobilia> GUARDADOS_1F = Set.of();
	private static final Set<Mobilia> DE_MADEIRA_1F = Set.of(JORNAL_ENROLADO, PILHA_DE_JORNAIS, REVISTAS);
	private static final Map<Mobilia, Integer> VARIANTES_1F = Map.of(TORNO_MECANICO, 6, LATINHA, 6, GARRAFA_PET, 6, JORNAL_NO_CHAO, 4,
			JORNAL_ENROLADO, 5, PILHA_DE_JORNAIS, 3, REVISTAS, 3, CARRINHO_DE_BEBE, 6);
	// ---- a ficha da 2S (a onda 2, 30/10/2026; só a 2S mexe nestas linhas; os desenhos no lab/decoracao3_saude.py) ----
	// os remédios espalhados e a faixa-guia são camadas (o jogador passa por cima); o foco e a cortina não prendem quem passa (o foco
	// fica no alto; a cortina é pano); a régua de gases é de parede (o CIMA, encostada na cabeceira); o foco vai no TETO e a cortina no
	// trilho do teto (a base 1); a capela passa de 1 bloco (o duto até o teto) e a cortina sobe 2 blocos acima do bloco dela; o carrinho
	// (o cabo do esfregão) e a bancada (o microscópio) passam um pouco do bloco; o baú é o guardado do alojamento (abre e é arrombado: o
	// quebrado); a mesa cirúrgica é de dois blocos (o quebrado: um braço caído); o beliche ganha as variantes do quartel (a 0 é o de hoje)
	private static final Set<Mobilia> SEM_COLISAO_2S = Set.of(REMEDIOS_ESPALHADOS, FAIXA_GUIA_NO_PISO, FOCO_CIRURGICO, CORTINA_DE_TRILHO);
	private static final Set<Mobilia> NA_PAREDE_2S = Set.of(REGUA_DE_GASES);
	private static final Set<Mobilia> NO_TETO_2S = Set.of(FOCO_CIRURGICO, CORTINA_DE_TRILHO);
	private static final Set<Mobilia> DO_TRILHO_2S = Set.of(CORTINA_DE_TRILHO);
	private static final Set<Mobilia> PEDEM_O_DE_CIMA_2S = Set.of(CAPELA_DE_EXAUSTAO, CORTINA_DE_TRILHO);
	private static final Set<Mobilia> PASSAM_DO_BLOCO_2S = Set.of(CARRO_DE_LIMPEZA, BANCADA_DE_LABORATORIO);
	private static final Set<Mobilia> GUARDADOS_2S = Set.of(BAU_DE_PE_DE_CAMA);
	private static final Set<Mobilia> DE_MADEIRA_2S = Set.of(BAU_DE_PE_DE_CAMA, CORTINA_DE_TRILHO, REMEDIOS_ESPALHADOS, FAIXA_GUIA_NO_PISO);
	private static final Set<Mobilia> DUPLOS_2S = Set.of(MESA_CIRURGICA);
	private static final Set<Mobilia> ABREM_2S = Set.of(BAU_DE_PE_DE_CAMA);
	private static final Set<Mobilia> QUEBRAM_2S = Set.of(BAU_DE_PE_DE_CAMA, MESA_CIRURGICA);
	/**
	 * As variantes da 2S (a 0 é o desenho do moveis do lab): o beliche 5 (o de hoje, o da cela; o arrumado com o cobertor oliva; o colchão
	 * enrolado no estrado nu; o desfeito com o cobertor pendurado; o DESPENCADO, o estrado de cima em diagonal), o carrinho da limpeza 4
	 * (completo; sem o esfregão; a placa de piso de pé, sozinha; a placa caída), a régua 5 (completa; só as tomadas; rachada; pendurada de uma
	 * ponta; só os furos e um resto de calha), a cortina 6 (fechada verde-água, azul-clara e bege de quadradinhos; meio aberta; caída de uma
	 * ponta; só o trilho com o pano no chão), a maca de exame 6 (com o papel; sem; o papel rasgado pendurado; só a armação; a escadinha; a
	 * escadinha tombada), a bancada 6 (o microscópio; os tubos de ensaio; a vidraria e os frascos âmbar; a balança de precisão; a
	 * centrífuga; a vazia), a capela 3 (a janela fechada, meio aberta, estilhaçada), o foco 4 (1 cúpula; 2; o torto de 1; o torto de 2), os
	 * remédios 4 (o monte; o rastro; só as cartelas e os frascos; o monte espelhado), a faixa 6 (a reta azul, a verde, a amarela; a seta
	 * azul, a verde, a amarela).
	 */
	private static final Map<Mobilia, Integer> VARIANTES_2S = Map.of(BELICHE, 5, CARRO_DE_LIMPEZA, 4, REGUA_DE_GASES, 5, CORTINA_DE_TRILHO, 6,
			MACA_DE_EXAME, 6, BANCADA_DE_LABORATORIO, 6, CAPELA_DE_EXAUSTAO, 3, FOCO_CIRURGICO, 4, REMEDIOS_ESPALHADOS, 4, FAIXA_GUIA_NO_PISO, 6);
	// ---- a ficha da 2A (a onda 2, 31/10/2026; só a 2A mexe nestas linhas; os desenhos no lab/decoracao3_2a.py) ----
	// o quadro da investigação e os riscos são de parede (o CIMA); o painel de palhetas, o monitor de voo e a placa de pictograma são os
	// pendurados (a base 1, o teto; o painel e a placa também na parede, por variante: naParedeNaVariante), sem colisão; a mancha da baia e as
	// bandejas são camadas (o jogador passa por cima); o pórtico passa pelo vão (a colisão é só a dos dois painéis: BlocoMovel); o raio-x é de
	// dois blocos (o túnel e a mesa de roletes) com as variantes (a base 6); o quadro de cortiça e a roupa e o EPI (de pano) pedem o machado
	private static final Set<Mobilia> SEM_COLISAO_2A = Set.of(QUADRO_DE_INVESTIGACAO, RISCOS_NA_PAREDE, MANCHA_NA_BAIA, BANDEJAS_DA_REVISTA,
			PAINEL_DE_PALHETAS, MONITOR_DE_VOO, PLACA_DE_PICTOGRAMA);
	private static final Set<Mobilia> NA_PAREDE_2A = Set.of(QUADRO_DE_INVESTIGACAO, RISCOS_NA_PAREDE);
	private static final Set<Mobilia> NO_TETO_2A = Set.of(PAINEL_DE_PALHETAS, MONITOR_DE_VOO, PLACA_DE_PICTOGRAMA);
	private static final Set<Mobilia> PASSAVEIS_2A = Set.of(PORTICO_DETECTOR);
	/** A 4D (13/11/2026): o pneu pintado meio enterrado (8 px à mostra: o jogador passa por cima, como a cesta; com a colisão baixa). */
	private static final Set<Mobilia> PASSAVEIS_4D = Set.of(PNEU_PINTADO);
	private static final Set<Mobilia> PEDEM_O_DE_CIMA_2A = Set.of();
	private static final Set<Mobilia> PASSAM_DO_BLOCO_2A = Set.of(ESTEIRA_DE_BAGAGEM, CARRINHO_DE_BAGAGEM);
	private static final Set<Mobilia> GUARDADOS_2A = Set.of();
	private static final Set<Mobilia> DE_MADEIRA_2A = Set.of(QUADRO_DE_INVESTIGACAO, RISCOS_NA_PAREDE, EPI_DE_PRONTIDAO, ROUPA_DE_PROTECAO_QUIMICA);
	private static final Set<Mobilia> DUPLOS_2A = Set.of(ESTEIRA_DE_RAIO_X);
	/**
	 * As variantes da 2A (a 0 é o desenho do moveis do lab; a do organizador de fila e a da mesa são as de hoje): a mesa de interrogatório 4
	 * (só a argola; as algemas abertas na argola; a pasta e o copinho; as algemas e a pasta), a central de rádio 5 (cheia; os nichos vazios com
	 * os cabos; o microfone pendurado até o chão; a militar, oliva com a chave de Morse; a militar saqueada), o quadro 6 (o mapa só; com os
	 * alfinetes; as fotos e o barbante; meio despencado; rasgado; despencado com as fotos caídas no chão), os riscos 7 (poucos; a parede cheia;
	 * o sol e a casinha; a contagem riscada em X; a carvão; apagados pela metade; as marcas de altura da casa), o EPI 6 (o cabideiro cheio,
	 * meio vazio, vazio com o capacete; o kit inteiro, com a bota tombada, com o casaco jogado), a roupa 6 (a amarela; a laranja; rasgada; duas
	 * lado a lado; o cabide vazio com o contador sozinho; a amarela com o contador), a mancha 3 (com os dois calços; só a mancha; um calço
	 * caído), a esteira 6 (a reta; a curva; a boca com a cortina; a boca com as tiras faltando; a reta sem a lona; a reta com a mala), o
	 * raio-x 6 (inteiro; a cortina rasgada; o painel arrombado; a mala presa; as bandejas em pilha na mesa; a bandeja com os pertences), as
	 * bandejas 5 (a pilha alta; caídas em leque; com os pertences; a virada; a pilha baixa), o pórtico 4 (o bege; o cinza; sem um painel; com a
	 * fita de interdição), o balcão do portão 4 (inteiro; sem o monitor; com os papéis; o microfone torto), o painel 7 (todo preto; com as
	 * palhetas faltando; com as tortas; a moldura vazia; pendurado torto: os cinco na parede; o suspenso; o suspenso com as faltando), o monitor
	 * 5 (as duas apagadas; uma trincada; uma faltando com os cabos; as duas faltando; o torto por um cabo), a placa 16 (os 6 pictogramas no
	 * amarelo e no azul, suspensos; pendurada por um cabo, amarela e azul; na parede, amarela e azul), o carrinho 6 (vazio; com a mala e a
	 * bolsa; com a mochila; a fila de três encaixados; sem uma roda; o vazio gasto de lado), o organizador de fila 6 (a fita azul de hoje; a
	 * vermelha; a preta; a arrebentada pendurada; sem a fita; só a base).
	 */
	private static final Map<Mobilia, Integer> VARIANTES_2A = Map.ofEntries(Map.entry(MESA_DE_INTERROGATORIO, 4), Map.entry(CENTRAL_DE_RADIO, 5),
			Map.entry(QUADRO_DE_INVESTIGACAO, 6), Map.entry(RISCOS_NA_PAREDE, 7), Map.entry(EPI_DE_PRONTIDAO, 6), Map.entry(ROUPA_DE_PROTECAO_QUIMICA, 6),
			Map.entry(MANCHA_NA_BAIA, 3), Map.entry(ESTEIRA_DE_BAGAGEM, 6), Map.entry(ESTEIRA_DE_RAIO_X, 6), Map.entry(BANDEJAS_DA_REVISTA, 5),
			Map.entry(PORTICO_DETECTOR, 4), Map.entry(BALCAO_DO_PORTAO, 4), Map.entry(PAINEL_DE_PALHETAS, 7), Map.entry(MONITOR_DE_VOO, 5),
			Map.entry(PLACA_DE_PICTOGRAMA, 16), Map.entry(CARRINHO_DE_BAGAGEM, 6), Map.entry(ORGANIZADOR_DE_FILA, 6));
	// ---- a ficha da 3I (a onda 3, 05/11/2026; só a 3I mexe nestas linhas; os desenhos no lab/decoracao3_3i.py) ----
	// os miúdos (o jogador passa por cima): os EPIs, o casco, o copo, a embalagem, o guarda-chuva e o objeto perdido; a sacola enganchada e a
	// folha presa encostam no que as segura (sem colisão); o relógio de ponto é de parede (o CIMA); o guarda-sol tem a lona no bloco de cima
	// (a colisão é só a do mastro: BlocoMovel); o papel, o plástico fino, o pano e o lixo pedem o machado
	private static final Set<Mobilia> SEM_COLISAO_3I = Set.of(SACOLA_ENGANCHADA, FOLHA_PRESA, EPIS_LARGADOS, CASCO_DE_GARRAFA, COPO_DESCARTAVEL,
			EMBALAGEM_DE_COMIDA, GUARDA_CHUVA, OBJETO_PERDIDO);
	private static final Set<Mobilia> NA_PAREDE_3I = Set.of(RELOGIO_DE_PONTO);
	/** Os MIÚDOS do monte (o sorteio do LixoNasRuas): nenhum da 3I (os dela vão pelos focos e pelas bases; os montes de hoje ficam como estão). */
	private static final Set<Mobilia> MIUDOS_3I = Set.of();
	private static final Set<Mobilia> PEDEM_O_DE_CIMA_3I = Set.of(GUARDA_SOL);
	/** A esteira com a bombona passa um pouco do bloco (17 px). */
	private static final Set<Mobilia> PASSAM_DO_BLOCO_3I = Set.of(ESTEIRA_DE_ROLETES);
	private static final Set<Mobilia> DE_MADEIRA_3I = Set.of(SACO_DE_LIXO_RASGADO, COPO_DESCARTAVEL, EMBALAGEM_DE_COMIDA, SACOLA_ENGANCHADA,
			LIXO_ACUMULADO, GUARDA_CHUVA, OBJETO_PERDIDO, GUARDA_SOL, FOLHA_PRESA);
	/**
	 * As variantes da 3I (a 0 é o desenho do moveis do lab; a da prateleira porta-pallet e a do tapete são as de hoje; o colchão no chão
	 * tem o em pé no switch do variantes): a prensa 8 (0 o corpo em C verde, com a correia e a grade; 1 o laranja sem a correia, caída no
	 * chão; 2 o petróleo sem o volante, a grade aberta; 3 o verde com a grade arrancada no chão da frente e a chapa; 4 o laranja com a
	 * chapa; 5 a de duas colunas petróleo; 6 a de duas colunas laranja com a chapa; 7 o petróleo com a grade aberta), o posto de solda 13
	 * (0 a 2 a cortina vermelha, âmbar e verde; 3 e 4 as rasgadas; 5 a caída; 6 e 7 a máquina azul e a laranja com os cabos; 8 a azul sem
	 * os cabos; 9 a laranja aberta; 10 o carrinho de oxicorte; 11 com um cilindro; 12 tombado), a esteira de roletes 10 (0 vazia; 1 a
	 * caixa; 2 o saco; 3 a bombona; 4 a curva; 5 a ponta; 6 a gasta; 7 a caída; 8 a caixa caída do lado; 9 o trecho solto de lado), o
	 * relógio de ponto 12 (na parede: 0 bege cheio; 1 bege pela metade; 2 cinza cheio; 3 cinza vazio; 4 bege sem o vidro; 5 cinza sem o
	 * vidro; 6 arrancado bege, só os furos e o porta-cartões; 7 arrancado cinza; no CHÃO, a célula debaixo dele: 8 dois cartões; 9 cinco;
	 * 10 o relógio bege caído e um cartão; 11 o cinza e seis: o de parede não desce para o chão, a regra da 2A), a prateleira porta-pallet 10 (0 a de hoje; 1 o andar de baixo caído com as caixas; 2 o de cima; 3 a longarina
	 * caída inteira; 4 o de baixo com os sacos; 5 o de cima vazio; o dominó: 6 a 22,5 e 7 a 45 graus para o leste, 8 e 9 para o oeste),
	 * os EPIs 13 (0 as botinas; 1 a 5 o capacete emborcado branco, amarelo, azul, verde, vermelho; 6 as luvas; 7 e 8 o abafador laranja e
	 * verde; 9 a botina e o capacete; 10 as luvas e o abafador; 11 os quatro; 12 o gasto), o saco rasgado 12 (o rasgado de lado, o aberto
	 * pelo nó, o murcho e o grupo com um rasgado, cada um no preto, no verde e no azul), o casco 12 (0 a 600 de pé; 1 deitada; 2 a long
	 * neck verde; 3 a long neck marrom deitada; 4 a de vinho; 5 a de cachaça; 6 o gargalo partido; 7 só o gargalo; 8 o fundo com os
	 * dentes; 9 e 10 os cacos marrons e verdes; 11 as duas deitadas), o copo 14 (0 o copinho; 1 amassado; 2 tombado; 3 a pilha; 4 a 7 o de
	 * tampa e canudo nas 4 cores; 8 e 9 o tombado; 10 o amassado; 11 o americano inteiro; 12 quebrado; 13 os dois copinhos), a embalagem 14
	 * (0 a pizza fechada; 1 entreaberta; 2 aberta; 3 a pilha; 4 a marmita fechada; 5 aberta; 6 partida; 7 o saco de papel; 8 amassado; 9 a
	 * 11 a caixinha de pé, de pé, deitada; 12 pisada; 13 a pizza aberta com a caixinha), a sacola 12 (0 a 3 na grade, branca, azul, preta,
	 * leitosa; 4 alta; 5 duas; 6 na concertina; 7 e 8 no tronco; 9 a cheia pendurada no portão; 10 e 11 a cheia no chão), o lixo
	 * acumulado 16 (4 × o chão: a areia, o pó, a terra, a cinza; + a forma: 0 na parede alto, 1 na parede baixo, 2 no canto alto, 3 no
	 * canto baixo), o guarda-chuva 8 (0 e 1 fechado preto e azul-marinho; 2 a 4 aberto de boca para cima, preto, cinza, listrado; 5 e 6
	 * virado pelo vento; 7 só a armação), o objeto perdido 11 (0 a 3 o chinelo azul, preto, amarelo, verde; 4 e 5 o tênis de lado; 6 de
	 * sola para cima; 7 o sapato; 8 e 9 o boné; 10 o boné virado), o guarda-sol 13 (0 a 3 aberto no pé, vermelho, amarelo, azul, branco; 4
	 * rasgado; 5 e 6 fechado; 7 só as varetas; 8 e 9 caído atravessado; 10 e 11 na mesa; 12 fechado na mesa), a folha presa 6 (0 e 1 na
	 * grade; 2 a pequena; 3 e 4 no poste; 5 na parede), o tapete 2 (o de hoje, o enrolado).
	 */
	private static final Map<Mobilia, Integer> VARIANTES_3I = Map.ofEntries(Map.entry(PRENSA_EXCENTRICA, 8), Map.entry(POSTO_DE_SOLDA, 13),
			Map.entry(ESTEIRA_DE_ROLETES, 10), Map.entry(RELOGIO_DE_PONTO, 12), Map.entry(PRATELEIRA_PORTA_PALLET, 8), Map.entry(EPIS_LARGADOS, 13),
			Map.entry(SACO_DE_LIXO_RASGADO, 12), Map.entry(CASCO_DE_GARRAFA, 12), Map.entry(COPO_DESCARTAVEL, 14), Map.entry(EMBALAGEM_DE_COMIDA, 14),
			Map.entry(SACOLA_ENGANCHADA, 12), Map.entry(LIXO_ACUMULADO, 16), Map.entry(GUARDA_CHUVA, 8), Map.entry(OBJETO_PERDIDO, 11),
			Map.entry(GUARDA_SOL, 13), Map.entry(FOLHA_PRESA, 6), Map.entry(TAPETE_SUJO, 2));
	// ---- a ficha da 3D (a onda 3, 05/11/2026; só a 3D mexe nestas linhas; os desenhos no lab/decoracao3_3d.py) ----
	// as camadas e os miúdos do chão (o jogador passa por cima): o manequim desmontado, as cédulas, os brinquedos; a rede e as bandeirinhas
	// não prendem quem passa (o pano e o cordão); o armário aéreo é de parede (o CIMA: de 4 a 16 px do bloco de cima, acima da torneira; a
	// variante 6, o caído, vai no chão: noChaoNaVariante); a rede sobe até o gancho no bloco de cima, e o carrinho de mão encostado de pé
	// também; o baú de brinquedos é o guardado do quarto de criança (com as cores e a tampa pela variante: a base 6); o papel, o pano, a
	// madeira pintada e a lenha pedem o machado
	private static final Set<Mobilia> SEM_COLISAO_3D = Set.of(MANEQUIM_DESMONTADO, CEDULAS_ESPALHADAS, REDE_DE_DORMIR, BRINQUEDOS_NO_CHAO,
			BANDEIRINHAS);
	private static final Set<Mobilia> NA_PAREDE_3D = Set.of(ARMARIO_AEREO);
	private static final Set<Mobilia> PEDEM_O_DE_CIMA_3D = Set.of(REDE_DE_DORMIR, CARRINHO_DE_MAO);
	// (o baú de brinquedos aberto: a tampa em pé na dobradiça de trás vai a 18,8 px)
	private static final Set<Mobilia> PASSAM_DO_BLOCO_3D = Set.of(BALCAO_REFRIGERADO, CADEIRA_DE_FIO, ESTANTE_DE_PARTITURA, BAU_DE_BRINQUEDOS);
	private static final Set<Mobilia> GUARDADOS_3D = Set.of(BAU_DE_BRINQUEDOS);
	private static final Set<Mobilia> DE_MADEIRA_3D = Set.of(CEDULAS_ESPALHADAS, ARMARIO_AEREO, REDE_DE_DORMIR, BAU_DE_BRINQUEDOS, BRINQUEDOS_NO_CHAO,
			BANDEIRINHAS, LENHA_EMPILHADA);
	/**
	 * As variantes da 3D (a 0 é o desenho do moveis do lab; a da cama de solteiro, do balanço, do escorregador e da gangorra são as de hoje):
	 * o balcão refrigerado 16 (o estado × 4 + a ponta: o estado 0 inteiro com as bandejas, 1 sem as bandejas, 2 o vidro estourado com os
	 * cacos dentro e na frente, 3 com a borracha da porta de trás pendurada; a ponta 0 o módulo do meio, aberto dos dois lados para emendar,
	 * 1 a da esquerda fechada com a chapa, 2 a da direita, 3 o módulo sozinho, as duas chapas), o forno 6 (0 as três portas
	 * fechadas; 1 a do meio aberta com a assadeira; 2 a de baixo aberta, a pedra vazia; 3 a de cima caída na frente; 4 o pequeno de uma porta;
	 * 5 o pequeno aberto), o manequim desmontado 9 (0 a 2 o tronco e a cabeça, a blusa vermelha, azul e branca; 3 a 5 o tronco, o braço e a
	 * cabeça longe; 6 só o pé com a haste; 7 e 8 o tronco caído contra o vidro), as cédulas 6 (0 poucas; 1 algumas; 2 muitas, cobrindo o chão;
	 * 3 os maços empilhados; 4 o maço aberto com as soltas; 5 com a papelada), o armário aéreo 7 (0 fechado de fórmica bege; 1 de madeira
	 * clara; 2 uma porta pendurada; 3 e 4 sem as portas, a louça que ficou; 5 despencado de um lado; 6 caído no chão com os cacos), a cadeira
	 * de fio 5 (0 a 3 o fio vermelho, azul, amarelo e verde; 4 só a armação), a rede 8 (0 a ponta, do gancho ao pano; 1 o meio, a barriga; 2
	 * o meio rasgado; 3 e 4 a ponta e o meio da verde e branca; 5 a ponta solta, o pano até o chão; 6 o pano no chão; 7 o monte), a
	 * churrasqueira 9 (0 de alvenaria com a grelha e a chaminé; 1 sem a grelha, os tijolos rachados; 2 a desmoronada; 3 a pré-moldada; 4 a de
	 * tambor de pé; 5 a de tambor tombada, o carvão e a cinza; 6 a de ferro de pé; 7 a de ferro tombada; 8 a de alvenaria com o espeto e a
	 * grelha largados), o baú de brinquedos 12 (0 a 3 fechado, azul, rosa, amarelo e verde; 4 a 7 a tampa aberta com os brinquedos; 8 a 11
	 * aberto e vazio), os brinquedos 8 (0 e 1 a bola vermelha e a azul; 2 os blocos; 3 o carrinho e o xilofone; 4 o tapete de EVA; 5 o tapete
	 * faltando a peça, a peça solta; 6 a bola e os blocos; 7 o carrinho e a bola), a mesinha 3, a betoneira 8 (0 a 2 de boca para cima,
	 * laranja, amarela e vermelha; 3 e 4 de boca para baixo com o monte empedrado; 5 tombada, a panela solta; 6 sem o motor; 7 sem o motor de
	 * boca para baixo), o carrinho de mão 7 (0 vazio; 1 o entulho; 2 a massa empedrada; 3 o saco de cimento; 4 encostado de pé; 5 de cabeça
	 * para baixo, encostado; 6 sem a roda), o material de obra 11 (0 a pilha de sacos empedrados; 1 a de 2; 2 o saco desfeito; 3 o leque; 4 o
	 * tijolo baiano; 5 o tijolo pela metade; 6 o bloco de concreto; 7 as telhas de fibrocimento; 8 a desmoronada; 9 os sacos no pallet; 10 os
	 * tijolos no pallet), as bandeirinhas 16 (0 a ponta presa no apoio; 1 o reto no alto; 2 descendo; 3 o reto do meio; 4 descendo mais; 5 o
	 * reto de baixo; 6 a 11 os mesmos sem as bandeirinhas, só o barbante; 12 o partido pendurado no apoio, do alto; 13 o pendurado, o meio; 14 o
	 * embolado no chão do pé do apoio; 15 o embolado no chão), a lenha 3, o carrinho ambulante 11 (0 o de pipoca fechado; 1 aberto e vazio; 2
	 * o vidro quebrado; 3 sem as rodas, num tijolo; 4 o de cachorro-quente fechado; 5 aberto; 6 com o guarda-sol rasgado; 7 o de picolé com o
	 * guarda-sol aberto; 8 fechado; 9 revirado, sem o guarda-sol; 10 o de pipoca tombado de frente), a estante de partitura 3 (0 de pé; 1 com a
	 * partitura; 2 a haste torta); e as de hoje: a cama de solteiro 5 (0 a de hoje; 1 a colcha de estrelas; 2 de quadrados; 3 de listras; 4 o
	 * estrado sem o colchão), o balanço 6 (0 o de hoje; 1 por uma corrente; 2 o assento no chão; 3 sem as correntes; 4 a trave torta; 5 o
	 * pórtico tombado), o escorregador 5 (0 o de hoje; 1 a rampa solta deitada ao lado; 2 furado; 3 sem a escada; 4 tombado de lado), a
	 * gangorra 4 (0 a de hoje; 1 partida, uma metade no chão; 2 sem um assento; 3 caída do eixo).
	 */
	private static final Map<Mobilia, Integer> VARIANTES_3D = Map.ofEntries(Map.entry(BALCAO_REFRIGERADO, 16), Map.entry(FORNO_DE_PADARIA, 6),
			Map.entry(MANEQUIM_DESMONTADO, 9), Map.entry(CEDULAS_ESPALHADAS, 6), Map.entry(ARMARIO_AEREO, 7), Map.entry(CADEIRA_DE_FIO, 5),
			Map.entry(REDE_DE_DORMIR, 8), Map.entry(CHURRASQUEIRA, 9), Map.entry(BAU_DE_BRINQUEDOS, 12), Map.entry(BRINQUEDOS_NO_CHAO, 8),
			Map.entry(MESINHA_INFANTIL, 3), Map.entry(BETONEIRA, 8), Map.entry(CARRINHO_DE_MAO, 7), Map.entry(MATERIAL_DE_OBRA, 11),
			Map.entry(BANDEIRINHAS, 16), Map.entry(LENHA_EMPILHADA, 3), Map.entry(CARRINHO_AMBULANTE, 11), Map.entry(ESTANTE_DE_PARTITURA, 3),
			Map.entry(CAMA_DE_SOLTEIRO, 5), Map.entry(BALANCO, 6), Map.entry(ESCORREGADOR, 5), Map.entry(GANGORRA, 4));
	// ---- a ficha da 4A (a onda 4, 06/11/2026; só a 4A mexe nestas linhas; os desenhos no lab/decoracao3_4a.py) ----
	// a mochila e os miúdos dos silos são do chão (o jogador passa por cima); o caldeirão (a tampa aberta de pé atrás, até 28 px) e o banco
	// do vestiário (o cabideiro, 26 px) pedem o bloco de cima; o console passa um pouco do bloco (o capuz da tela); o guarda-volumes é o
	// guardado do terminal (com as variantes: a base 6); o pano da mochila e as ripas do banco pedem o machado
	private static final Set<Mobilia> SEM_COLISAO_4A = Set.of(MOCHILA, MIUDOS_DOS_SILOS);
	private static final Set<Mobilia> PEDEM_O_DE_CIMA_4A = Set.of(CALDEIRAO_BASCULANTE, BANCO_DE_VESTIARIO);
	private static final Set<Mobilia> PASSAM_DO_BLOCO_4A = Set.of(CONSOLE_DE_RADAR);
	private static final Set<Mobilia> GUARDADOS_4A = Set.of(GUARDA_VOLUMES);
	private static final Set<Mobilia> DE_MADEIRA_4A = Set.of(MOCHILA, BANCO_DE_VESTIARIO);
	/**
	 * As variantes da 4A (a 0 é o desenho do moveis do lab; a do armário de aço e a da caixa de papelão são as de hoje): o caldeirão 5 (0 de pé
	 * com a tampa aberta; 1 basculado 22,5 graus; 2 sem a tampa; 3 sem o volante; 4 basculado até o fim, a tampa caída no chão), a plataforma 6
	 * (0 a amarela; 1 a cinza; 2 a amarela sem o guarda-corpo de um lado; 3 a cinza com um degrau faltando; 4 a tombada de frente, deitada,
	 * avançando na célula da frente; 5 a amarela desbotada com um degrau faltando), o console 4 (0 inteiro com o capuz; 1 a tela trincada; 2 a
	 * tela arrancada, o buraco com os fios; 3 o de duas telas), a passarela rolante 6 (0 o meio; 1 a ponta com o pente; 2 o meio sem o vidro
	 * de um lado, os cacos no piso; 3 o meio com o corrimão arrancado e enrolado; 4 a ponta sem o pente, o fosso; 5 o meio com a mala de bordo
	 * esquecida), a máquina de embalar 5 (0 inteira; 1 o filme rasgado pendurado; 2 o rolo sumido; 3 a mala embrulhada no prato; 4 tombada, o
	 * mastro deitado e o rolo solto), o guarda-volumes 12 (o estado × 3 + a cor: 0 a 2 fechado cinza, laranja e azul; 3 a 5 metade arrombada;
	 * 6 a 8 todas arrombadas; 9 a 11 todas arrombadas com as portinhas no chão), a torre de perfumes 6 (0 cheia; 1 saqueada; 2 quebrada; 3 a de
	 * parede cheia; 4 a de parede saqueada; 5 tombada com os frascos espalhados), o expositor 6 (0 cheio; 1 revirado; 2 vazio; 3 o de ilha; 4
	 * o de ilha revirado; 5 tombado de frente com as revistas em leque), a cabine 5 (0 inteira; 1 o vidro estilhaçado; 2 a portinhola
	 * arrancada; 3 os papéis espalhados; 4 revirada), o macaco 6 (0 aberto de pé; 1 erguido; 2 dobrado encostado na parede; 3 sem uma perna,
	 * caído de lado; 4 tombado, deitado; 5 erguido debaixo da asa, a sapata no alto), o medidor 12 (a cor × 3 + o estado: o azul, o vermelho,
	 * o amarelo, o cinza; vazio, com a mala entalada, torto), a mochila 12 (0 a 3 a escolar de pé, preta, azul, vermelha, verde; 4 e 5
	 * deitada; 6 e 7 aberta com as coisas saindo; 8 e 9 a cargueira de pé; 10 e 11 a cargueira tombada), o reator 5 (0 inteiro com a boca
	 * aberta; 1 a boca fechada; 2 gasto, a camisa meio arrancada; 3 sem o motor; 4 sem a escadinha), a ensacadeira 6 (0 o saco no bico, o pó
	 * cinza; 1 o saco no bico, o pó bege; 2 sem o saco; 3 o saco caído no pé; 4 gasta, a balança torta; 5 o funil caído no chão), o banco de
	 * baterias 6 (0 inteiro; 1 gasto; 2 a 4 saqueado, três jeitos; 5 dois elementos caídos na frente), o banco do vestiário 7 (0 e 1 o banco
	 * cinza e bege; 2 com o cabideiro vazio; 3 e 4 o macacão azul-marinho e cinza; 5 a toalha; 6 quebrado), os miúdos dos silos 8 (0 um saco
	 * com o papel; 1 dois sacos meio descascados; 2 três, só a pedra; 3 duas canecas; 4 quatro canecas; 5 o saco e as canecas; 6 e 7 os
	 * espelhados), a lixeira 11 (0 a seletiva de 4 cores; 1 com um cesto virado; 2 com um faltando; 3 a de aro com o saco; 4 o saco rasgado
	 * com o lixo no pé; 5 sem o saco; 6 o poste torto; 7 a de inox na parede; 8 a portinhola aberta; 9 amassada; 10 caída no chão); e as de
	 * hoje: o armário de aço 4 (0 o azul de hoje; 1 o oliva do soldado fechado, com o porta-cadeado; 2 o oliva aberto e revirado, a farda no
	 * pé; 3 o oliva arrombado, uma porta arrancada e a outra torta), a caixa de papelão 6 (0 a de hoje; 1 amarrada com a corda azul; 2 com
	 * o barbante; 3 a fita em cruz e a etiqueta lisa; 4 embrulhada no filme verde; 5 a amarrada rasgada, a aba aberta), o armário de
	 * bombeiro 5 (0 o vermelho de hoje; 1 e 2 o do vestiário da fábrica, cinza e bege, fechados; 3 e 4 os mesmos abertos e vazios, as
	 * portas escancaradas).
	 */
	private static final Map<Mobilia, Integer> VARIANTES_4A = Map.ofEntries(Map.entry(CALDEIRAO_BASCULANTE, 5),
			Map.entry(PLATAFORMA_DE_MANUTENCAO, 6), Map.entry(CONSOLE_DE_RADAR, 4), Map.entry(ESTEIRA_ROLANTE_PLANA, 6),
			Map.entry(MAQUINA_DE_EMBALAR_MALAS, 5), Map.entry(GUARDA_VOLUMES, 12), Map.entry(TORRE_DE_PERFUMES, 6), Map.entry(EXPOSITOR_DE_REVISTAS, 6),
			Map.entry(CABINE_DE_IMIGRACAO, 5), Map.entry(MACACO_DE_AVIAO, 6), Map.entry(MEDIDOR_DE_BAGAGEM, 12), Map.entry(MOCHILA, 12),
			Map.entry(REATOR_DE_AGITACAO, 5), Map.entry(ENSACADEIRA, 6), Map.entry(BANCO_DE_BATERIAS, 6), Map.entry(BANCO_DE_VESTIARIO, 7),
			Map.entry(MIUDOS_DOS_SILOS, 8), Map.entry(LIXEIRA_DE_COLETA_SELETIVA, 11), Map.entry(ARMARIO_DE_ACO, 4), Map.entry(CAIXA_DE_PAPELAO, 6),
			// o vestiário da fábrica (IN 25): os armários de veneziana de hoje na cor dele (a base 6 no guardado)
			Map.entry(ARMARIO_DE_BOMBEIRO, 5),
			// o corte da 2S (o baú de madeira crua: a base 6 no guardado): 0 o oliva de hoje, 1 o de madeira crua
			Map.entry(BAU_DE_PE_DE_CAMA, 2));

	// ---- a ficha da 4S (a onda 4, 12/11/2026; só a 4S mexe nestas linhas; os desenhos no lab/decoracao3_4s.py) ----
	// sem colisão: o espelho, o abrigo de mangueira, o porta-prontuários e o negatoscópio (de parede, o CIMA), a régua de altura e o corrimão
	// (colados na parede de trás da célula do chão), a mangueira estendida (a camada) e a bandeja (o miúdo da cela); pedem o bloco de cima
	// a régua (até 30 px), a máquina de costura (a cabeça e o carretel, até 21 px) e o lavabo (a torneira alta); passam um pouco do bloco a
	// cadeira de pressão (o encosto), o carrinho de curativo (os potes), a cadeira de coleta (o apoio de cabeça) e a lixeira aberta (a
	// tampa erguida); a geladeira de vacinas é o guardado da farmácia; o aparelho de raio-x e a cadeira de dentista são de dois blocos;
	// a régua (o adesivo) e a mangueira (a lona) pedem o machado
	private static final Set<Mobilia> SEM_COLISAO_4S = Set.of(ESPELHO_FALSO, ABRIGO_DE_MANGUEIRA, PORTA_PRONTUARIOS, NEGATOSCOPIO, REGUA_DE_ALTURA,
			CORRIMAO_DE_PAREDE, MANGUEIRA_ESTENDIDA, BANDEJA_DA_CELA);
	private static final Set<Mobilia> NA_PAREDE_4S = Set.of(ESPELHO_FALSO, ABRIGO_DE_MANGUEIRA, PORTA_PRONTUARIOS, NEGATOSCOPIO);
	private static final Set<Mobilia> PEDEM_O_DE_CIMA_4S = Set.of(REGUA_DE_ALTURA, MAQUINA_DE_COSTURA, LAVABO_CIRURGICO);
	private static final Set<Mobilia> PASSAM_DO_BLOCO_4S = Set.of(CADEIRA_DE_PRESSAO, CARRINHO_DE_CURATIVO, CADEIRA_DE_COLETA, LIXEIRA_DE_PEDAL);
	// (o carrinho de emergência com o desfibrilador é o carrinho baixo: o conjunto fica em 16 px e não entra aqui, senão a regra do de parede de
	// cima mudaria também na regra de antes da 4S)
	private static final Set<Mobilia> GUARDADOS_4S = Set.of(GELADEIRA_DE_VACINAS);
	private static final Set<Mobilia> DE_MADEIRA_4S = Set.of(REGUA_DE_ALTURA, MANGUEIRA_ESTENDIDA);
	private static final Set<Mobilia> DUPLOS_4S = Set.of(APARELHO_DE_RAIO_X, CADEIRA_DE_DENTISTA);
	/**
	 * As variantes da 4S (a 0 é o desenho do moveis do lab; a da grade e da porta da cela, da cadeira de rodas, da cama hospitalar, do
	 * suporte de soro e do carrinho de emergência são as de hoje): o armário de provas 4 (0 cheio e fechado; 1 arrombado, a tela rasgada e
	 * os sacos no chão; 2 vazio; 3 meio cheio), o espelho 13 (o estado x 4 + a ponta: o inteiro, o trincado e o estilhaçado; o sozinho, a
	 * esquerda, o meio e a direita; 12 o torto pendurado por uma ponta), a régua 2 (0 a régua com os números; 1 o painel de faixas), o
	 * tripé 3 (0 com a câmera; 1 sem a câmera; 2 caído no chão), a máquina de costura 7 (0 a industrial; 1 a industrial com a cabeça caída;
	 * 2 a de pedal; 3 a de pedal com a cabeça caída; 4 a industrial coberta; 5 e 6 a industrial e a de pedal com os retalhos), a bandeja 7
	 * (0 de pé encostada; 1 virada; 2 com a caneca; 3 só a caneca caída; 4 duas empilhadas; 5 três; 6 com a sacola de roupas), o suporte de
	 * EPR 7 (0 cheio; 1 e 2 com um e com dois lugares vazios; 3 um conjunto caído na frente; 4 o visor trincado; 5 vazio; 6 só o cilindro
	 * rolado no chão), o abrigo 7 (0 fechado; 1 o vidro quebrado; 2 aberto e vazio; 3 sem a porta; 4 a mangueira meio para fora; 5 com o
	 * acionador; 6 desbotado), a mangueira 10 (0 a reta; 1 a curva; 2 o S; 3 a ponta com o esguicho; 4 o engate; 5 meio enrolada; 6 a
	 * rasgada; 7 a reta suja; 8 a curva suja; 9 a ponta suja), a cadeira de pressão 4 (0 o petróleo; 1 o vinho; 2 e 3 sem o anel), a
	 * geladeira 2 (0 inteira; 1 entreaberta e vazia), o expositor 5 (0 os óculos; 1 os pentes; 2 e 3 meio vazios; 4 tombado com os óculos
	 * no chão), o corrimão 11 (o estilo x 4 + a ponta: o cromado com a faixa bege e o bege com a azul; o meio, a esquerda, a direita e o
	 * sozinho; 8 o rachado; 9 a ponta solta caída; 10 só os suportes), o porta-prontuários 4 (0 cheio; 1 meio vazio; 2 vazio; 3 caído no
	 * chão), o carro de medicação 3 (0 fechado; 1 as gavetinhas puxadas; 2 vazio), o respirador 3 (0 inteiro com os tubos em laço; 1 os
	 * tubos soltos no chão; 2 sem o braço), o carrinho de curativo 3 (0 o de curativo; 1 o de instrumental; 2 vazio), o negatoscópio 6 (0
	 * vazio; 1 o tórax; 2 a mão; 3 o joelho; 4 rachado com o tórax; 5 o filme caído no chão), o raio-x 4 (0 completo; 1 o cabeçote
	 * pendurado; 2 a coluna tombada sobre a mesa; 3 só a mesa), a cadeira de coleta 3 (0 com uma prancha; 1 com as duas; 2 a prancha
	 * solta), o carro de anestesia 3 (0 inteiro; 1 o fole murcho; 2 sem o monitor), o lavabo 6 (0 sozinho; 1 a esquerda; 2 o meio; 3 a
	 * direita; 4 sem a torneira; 5 amassado), a lavadora 4 (0 fechada; 1 a porta aberta; 2 o vidro estilhaçado; 3 a porta caída no chão), a
	 * câmara fria 7 (0 fechada; 1 a de baixo aberta, vazia; 2 a do meio com o saco fechado; 3 as duas abertas; 4 a porta de baixo caída; 5
	 * a de baixo com o lençol; 6 a de cima com o saco aberto e o esqueleto), a balança 3 (0 inteira; 1 sem a haste; 2 os cursores caídos),
	 * a cadeira de dentista 6 (0 verde-água; 1 azul; 2 o refletor pendurado; 3 azul sem o refletor; 4 e 5 o vinil rasgado), a lixeira 5 (0
	 * branca; 1 de inox; 2 a tampa vermelha; 3 e 4 abertas com o saco); e as de hoje: a grade da cela 4 (0 a de hoje; 1 as barras
	 * entortadas; 2 a serrada; 3 a ferrugem forte), a porta da cela 4 (0 a de hoje; 1 arrancada no chão; 2 entortada; 3 a ferrugem forte),
	 * a cadeira de rodas 4 (0 a de hoje; 1 dobrada de pé; 2 a fila de duas dobradas; 3 dobrada e caída de lado), a cama hospitalar 3 (0 a
	 * de hoje; 1 o leito de UTI erguido com as grades; 2 com uma grade baixada), o suporte de soro 3 (0 o de hoje; 1 com duas bombas; 2 com
	 * três), o carrinho de emergência 3 (0 o de hoje; 1 com o desfibrilador; 2 o desfibrilador caído). A mesa de escritório tem a linha
	 * dela no variantes (o 8º ao 11º desenho, a máquina de escrever).
	 */
	private static final Map<Mobilia, Integer> VARIANTES_4S = Map.ofEntries(Map.entry(ARMARIO_DE_PROVAS, 4), Map.entry(ESPELHO_FALSO, 13),
			Map.entry(REGUA_DE_ALTURA, 2), Map.entry(TRIPE_DE_CAMERA, 3), Map.entry(MAQUINA_DE_COSTURA, 7), Map.entry(BANDEJA_DA_CELA, 7),
			Map.entry(SUPORTE_DE_EPR, 7), Map.entry(ABRIGO_DE_MANGUEIRA, 7), Map.entry(MANGUEIRA_ESTENDIDA, 10), Map.entry(CADEIRA_DE_PRESSAO, 4),
			Map.entry(GELADEIRA_DE_VACINAS, 2), Map.entry(EXPOSITOR_GIRATORIO, 5), Map.entry(CORRIMAO_DE_PAREDE, 11), Map.entry(PORTA_PRONTUARIOS, 4),
			Map.entry(CARRO_DE_MEDICACAO, 3), Map.entry(RESPIRADOR, 3), Map.entry(CARRINHO_DE_CURATIVO, 3), Map.entry(NEGATOSCOPIO, 6),
			Map.entry(APARELHO_DE_RAIO_X, 4), Map.entry(CADEIRA_DE_COLETA, 3), Map.entry(CARRO_DE_ANESTESIA, 3), Map.entry(LAVABO_CIRURGICO, 6),
			Map.entry(LAVADORA_INDUSTRIAL, 4), Map.entry(CAMARA_FRIA_DE_GAVETAS, 7), Map.entry(BALANCA_ANTROPOMETRICA, 3),
			Map.entry(CADEIRA_DE_DENTISTA, 6), Map.entry(LIXEIRA_DE_PEDAL, 5), Map.entry(GRADE_DE_CELA, 4), Map.entry(PORTA_DE_CELA, 4),
			Map.entry(CADEIRA_DE_RODAS, 4), Map.entry(CAMA_HOSPITALAR, 3), Map.entry(SUPORTE_DE_SORO, 3), Map.entry(CARRINHO_DE_EMERGENCIA, 3));

	// ---- a ficha da 4D (a onda 4, 13/11/2026; só a 4D mexe nestas linhas; os desenhos no lab/decoracao3_4d.py) ----
	// sem colisão: as camadas do chão (as roupas, o forro caído, o computador esvaziado, a gaveta, os cacos de louça, o skate), a persiana
	// (na janela, como a cortina), os pendurados (a coifa e a placa do forro, no TETO: a base 1) e os de parede (o trilho de ganchos e a
	// fuligem do velário: o CIMA); a persiana sobe ao bloco de cima (como a cortina); o cofre é o guardado (o fechado é o raríssimo, para o
	// loot overhaul: o inventário dele nasce vazio); a mesa de pingue-pongue e o confessionário são de dois blocos; a madeira, o vime, o
	// papelão, o pano e o shape do skate pedem o machado
	private static final Set<Mobilia> SEM_COLISAO_4D = Set.of(COIFA, ROUPAS_NO_CHAO, PERSIANA, FORRO_CAIDO, FORRO_PENDURADO, COMPUTADOR_NO_CHAO,
			GAVETA_NO_CHAO, CACOS_DE_LOUCA, SKATE);
	private static final Set<Mobilia> NA_PAREDE_4D = Set.of(TRILHO_DE_GANCHOS, FULIGEM_NA_PAREDE);
	private static final Set<Mobilia> NO_TETO_4D = Set.of(COIFA, FORRO_PENDURADO);
	private static final Set<Mobilia> PEDEM_O_DE_CIMA_4D = Set.of(PERSIANA);
	private static final Set<Mobilia> PASSAM_DO_BLOCO_4D = Set.of();
	private static final Set<Mobilia> GUARDADOS_4D = Set.of(COFRE_ARROMBADO);
	private static final Set<Mobilia> DE_MADEIRA_4D = Set.of(EXPOSITOR_DE_PAES, ROUPAS_NO_CHAO, CAIXAS_DE_ARQUIVO, GAVETA_NO_CHAO, CONFESSIONARIO, SKATE);
	private static final Set<Mobilia> DUPLOS_4D = Set.of(MESA_DE_PINGUE_PONGUE, CONFESSIONARIO);
	/**
	 * As variantes da 4D (a 0 é o desenho do moveis do lab; a do carrinho de compras e a da latinha são as de hoje; o balcão tem a linha dele no
	 * variantes): o trilho de ganchos 7 (0 a barra com três ganchos; 1 com cinco; 2 faltando ganchos, os furos; 3 solta de uma ponta, os ganchos
	 * escorregados; 4 a ferrugem escorrida na parede; 5 os ganchos caídos no CHÃO; 6 a barra vazia), o expositor 3 (0 os três cestos; 1 um
	 * faltando; 2 o cesto caído de boca para baixo na frente), o carrinho de assadeiras 8 (0 cheio; 1 pela metade; 2 vazio, só os trilhos; 3
	 * tombado com as assadeiras em leque; 4 adernado sem uma roda; 5 cheio de bandejas; 6 as bandejas pela metade; 7 tombado com as bandejas),
	 * as latas de tinta 8 (0 e 1 a pilha de 2 fechadas, o escorrido azul e o vermelho; 2 três lado a lado; 3 e 4 a aberta com a crosta e o
	 * pincel, a cinza e a amarela; 5 e 6 tombada com a mancha seca, a azul e a verde; 7 a vazia amassada), a bancada de inox 5 (0 com as
	 * panelas; 1 vazia; 2 com a tábua e o escorredor; 3 a prateleira de baixo caída torta; 4 uma panela tombada no chão), a coifa 4 (0 inteira;
	 * 1 torta, um lado despencado; 2 sem os filtros; 3 a gordura escorrida), a garapeira 7 (0 a verde com o feixe; 1 a vermelha sem o motor;
	 * 2 tombada, o volante solto; 3 a manual vermelha; 4 a verde com o bagaço espalhado; 5 a vermelha com o feixe; 6 a manual verde com o
	 * bagaço), as roupas 6 (0 só os cabides; 1 o monte com os cabides; 2 uma blusa aberta; 3 o monte de cores frias; 4 o monte alto encostado;
	 * 5 os cabides e uma blusa), a persiana 6 (0 bege baixada; 1 branca a meia altura; 2 cinza torta; 3 bege caída de uma ponta; 4 branca
	 * baixada; 5 cinza a meia altura), as caixas de arquivo 5 (0 a pilha azul; 1 a amarela; 2 a de papelão pardo mofado; 3 a desabada; 4 a
	 * azul e a amarela), o cofre 5 (0 a porta aberta e vazio; 1 a porta arrancada no chão; 2 virado de costas; 3 o dial arrancado; 4 fechado e
	 * intacto), o forro caído 5 (0 uma placa; 1 duas sobrepostas; 2 os pedaços com o pó; 3 com o perfil torto; 4 a placa e os pedaços), o
	 * forro pendurado 3 (0 por um canto; 1 pelo perfil torto; 2 meio solto), o computador 6 (0 o gabinete de pé aberto; 1 deitado com o
	 * monitor de bruços; 2 o monitor de tela estourada para cima; 3 o teclado e o estabilizador; 4 o gabinete deitado e o teclado; 5 o monitor
	 * de bruços e o estabilizador), a gaveta 5 (0 de boca para baixo; 1 de lado com a roupa; 2 duas empilhadas tortas; 3 a de aço do arquivo
	 * com as pastas; 4 de boca para baixo, a clara), os cacos de louça 6 (0 o prato em leque, o friso azul; 1 a xícara e os cacos; 2 o copo
	 * americano e os cacos; 3 a pilha de pratos escorregada; 4 o prato em leque, o friso verde; 5 a xícara deitada e os cacos), a mesa de
	 * pingue-pongue 5 (0 inteira; 1 sem a rede; 2 rachada, uma metade caída; 3 sem tinta; 4 com os miúdos do lixo), o confessionário 7 (0 a
	 * cortina roxa; 1 a vinho desbotada; 2 a cortina rasgada; 3 a porta arrancada; 4 sem o genuflexório; 5 a madeira rachada; 6 tombado de
	 * costas), o velário 4 (0 cheio de tocos; 1 vazio; 2 tombado com os copinhos quebrados; 3 as velas derretidas no chão), a fuligem 3 (0 a
	 * mancha alta; 1 a larga; 2 com os pingos de cera), o pneu pintado 16 (0 a 5 de pé, o amarelo, o vermelho, o azul, o verde, o branco e o
	 * laranja; 6 a 11 os mesmos girados 45 graus; 12 a 15 arrancados e deitados ao lado, o amarelo, o azul, o vermelho e o verde), a balança 6
	 * (0 com os pesos, a verde; 1 sem os pesos, a preta; 2 tombada; 3 a coluna partida com o travessão no chão; 4 com o saco de juta; 5 com
	 * os pesos, a preta), o skate 8 (0 de rodas no chão; 1 de cabeça para baixo; 2 partido; 3 sem as rodas; 4 os patins; 5 o capacete; 6 de
	 * rodas no chão, o amarelo; 7 de cabeça para baixo, o preto); e as de hoje: o carrinho de compras 7 (0 o de hoje; 1 a fila de três
	 * encaixados; 2 a fila de dois; 3 a fila torta; 4 com as compras; 5 sem uma roda; 6 amassado) e a latinha 10 (0 a 5 as de hoje; 6 a de
	 * conserva aberta com a tampa levantada; 7 deitada; 8 amassada; 9 enferrujada, sem o rótulo).
	 */
	private static final Map<Mobilia, Integer> VARIANTES_4D = Map.ofEntries(Map.entry(TRILHO_DE_GANCHOS, 7), Map.entry(EXPOSITOR_DE_PAES, 3),
			Map.entry(CARRINHO_DE_ASSADEIRAS, 8), Map.entry(LATAS_DE_TINTA, 8), Map.entry(BANCADA_DE_INOX, 5), Map.entry(COIFA, 4),
			Map.entry(MOENDA_DE_CANA, 7), Map.entry(ROUPAS_NO_CHAO, 6), Map.entry(PERSIANA, 6), Map.entry(CAIXAS_DE_ARQUIVO, 5),
			Map.entry(COFRE_ARROMBADO, 5), Map.entry(FORRO_CAIDO, 5), Map.entry(FORRO_PENDURADO, 3), Map.entry(COMPUTADOR_NO_CHAO, 6),
			Map.entry(GAVETA_NO_CHAO, 5), Map.entry(CACOS_DE_LOUCA, 6), Map.entry(MESA_DE_PINGUE_PONGUE, 5), Map.entry(CONFESSIONARIO, 7),
			Map.entry(VELARIO, 4), Map.entry(FULIGEM_NA_PAREDE, 3), Map.entry(PNEU_PINTADO, 16), Map.entry(BALANCA_DECIMAL, 6), Map.entry(SKATE, 8),
			Map.entry(CARRINHO_DE_COMPRAS, 7), Map.entry(LATINHA, 10));

	/** O de chão que avança meio bloco na célula da FRENTE (a 4A: o tombado comprido): a célula da frente tem de estar livre e fica reservada. */
	public boolean avancaNaFrente(int variante) {
		return this == PLATAFORMA_DE_MANUTENCAO && variante == 4 || this == TORRE_DE_PERFUMES && variante == 5
				|| this == EXPOSITOR_DE_REVISTAS && variante == 5 || this == MACACO_DE_AVIAO && variante == 4
				|| this == MAQUINA_DE_EMBALAR_MALAS && variante == 4
				// a 4S (12/11/2026): a câmara fria com a gaveta aberta (a bandeja puxada para a frente)
				|| this == CAMARA_FRIA_DE_GAVETAS && variante != 0 && variante != 4
				// a 4D (13/11/2026): o carrinho de assadeiras tombado (as assadeiras e as bandejas em leque) e o adernado sem uma roda; o cofre de porta
				// aberta e o de porta arrancada no chão da frente
				|| this == CARRINHO_DE_ASSADEIRAS && (variante == 3 || variante == 4 || variante == 7)
				|| this == COFRE_ARROMBADO && (variante == 0 || variante == 1);
	}

	/**
	 * O estado do móvel: o de sempre (já velho), o gasto e o tombado; e, desde a parte 3 (a 1D, 18/10/2026), o ABERTO (as portas e as gavetas
	 * abertas: só os que abrem) e o QUEBRADO (só os que quebram). A ordem é a do BlocoMovel.EstadoDoMovel (os de antes não mudam).
	 */
	public enum Estado {
		INTEIRO, GASTO, TOMBADO, ABERTO, QUEBRADO
	}
}
