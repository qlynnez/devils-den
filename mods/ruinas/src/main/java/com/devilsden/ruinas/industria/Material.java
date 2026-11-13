package com.devilsden.ruinas.industria;

/**
 * O QUE VAI EM CADA BLOCO DAS ESTRUTURAS DA INDÚSTRIA (M4A5, 16/10/2026), sem dizer ainda de que bloco do jogo: a ObrasDaIndustria escolhe
 * (só blocos das Ruínas e da Terra, e uns poucos do jogo que o projeto já usa: a corrente, a escada de mão, o alçapão de ferro, o
 * cascalho). Nenhum é água, lava nem fogo (a regra do dono): o IndustriasTest confere a lista.
 * <p>
 * O JEITO de cada um diz o que o 'dir' da célula quer dizer (Obra): SIMPLES (nada), EIXO (0 o eixo u, 1 o y, 2 o v), PAINEL (o painel
 * corre ao longo de u, 0, ou de v, 2), VIRADO (0 norte = a frente, −v; 1 leste, +u; 2 sul, +v; 3 oeste, −u) e TRELICA (o eixo, como o
 * painel; a barra SOBE para o + do eixo). O 'extra' (de 0 a 15) é a forma do pallet e a cor do contêiner.
 */
public enum Material {
	/** Nada: a célula não mexe no mundo. */
	NADA(Jeito.SIMPLES, false),
	/** O ar de propósito (o vão aberto dentro de uma estrutura que corta o que estava ali). */
	AR(Jeito.SIMPLES, false),
	CONCRETO(Jeito.SIMPLES, true), CONCRETO_RACHADO(Jeito.SIMPLES, true), REBOCO(Jeito.SIMPLES, true), REBOCO_RACHADO(Jeito.SIMPLES, true),
	TIJOLO(Jeito.SIMPLES, true), ENTULHO(Jeito.SIMPLES, true), CHAPA(Jeito.SIMPLES, true), TELHA(Jeito.SIMPLES, true),
	ASFALTO(Jeito.SIMPLES, true), CASCALHO(Jeito.SIMPLES, true), PINTURA_AMARELA(Jeito.SIMPLES, true), TAMBOR(Jeito.SIMPLES, false),
	PNEUS(Jeito.SIMPLES, false), TABUAS(Jeito.SIMPLES, true),
	/** As lajes (a metade de baixo do bloco). */
	LAJE_CONCRETO(Jeito.SIMPLES, false), LAJE_ENTULHO(Jeito.SIMPLES, false), LAJE_TELHA(Jeito.SIMPLES, false),
	/** A grade do piso das plataformas (o alçapão de ferro fechado, na metade de cima). */
	GRADE_DE_PISO(Jeito.SIMPLES, false),
	/** A viga de aço, o tubo (o poste deitado ou de pé) e a corrente. */
	VIGA(Jeito.EIXO, true), TUBO(Jeito.EIXO, false), CORRENTE(Jeito.EIXO, false),
	/** Os painéis: a grade enferrujada (o guarda-corpo, as aletas do transformador), o vidro sujo, o quebrado, o alambrado e o portão. */
	GRADE(Jeito.PAINEL, false), VIDRO(Jeito.PAINEL, false), VIDRO_QUEBRADO(Jeito.PAINEL, false), ALAMBRADO(Jeito.PAINEL, false),
	PORTAO(Jeito.PAINEL, false),
	/** A treliça (o painel com a barra diagonal): a que sobe, a que desce e a cruz. */
	TRELICA_SOBE(Jeito.TRELICA, false), TRELICA_DESCE(Jeito.TRELICA, false), TRELICA_CRUZ(Jeito.TRELICA, false),
	/** A escada de telha (o dente de serra), a de concreto, a escada de mão, o pallet e o contêiner (a chapa e a porta). */
	ESCADA_TELHA(Jeito.VIRADO, false), ESCADA_CONCRETO(Jeito.VIRADO, false), ESCADA_DE_MAO(Jeito.VIRADO, false), PALLET(Jeito.VIRADO, false),
	CONTEINER(Jeito.VIRADO, true), CONTEINER_PORTA(Jeito.VIRADO, true),
	/**
	 * Os das BASES MILITARES (16/10/2026, o pacote militar; no fim do enum: o código das células das obras de antes não muda): os sacos de
	 * areia (virados: a parede corre ao longo do u local quando o dir é 0), a concertina (o painel), o holofote apagado e a barreira de
	 * concreto (virados), a pintura branca do heliponto, a placa de concreto da pista e o chão queimado (o estrago, sem fogo).
	 */
	SACOS_DE_AREIA(Jeito.VIRADO, true), CONCERTINA(Jeito.PAINEL, false), HOLOFOTE(Jeito.VIRADO, false), BARREIRA(Jeito.VIRADO, false),
	PINTURA_BRANCA(Jeito.SIMPLES, true), PLACA_DE_CONCRETO(Jeito.SIMPLES, true), CHAO_QUEIMADO(Jeito.SIMPLES, true),
	/**
	 * O ACAMPAMENTO DOS SOLDADOS (16/10/2026, a ressalva do dono das tendas; no fim do enum: o código das células de antes não muda): a
	 * LONA da barraca (virada: o dir é o lado para onde a rampa SOBE; o extra diz a cor no bit 0, 0 a verde e 1 a areia, e a forma nos bits 1
	 * e 2: 0 a rampa, 1 a rasgada, 2 a parede, que corre ao longo do u local com o dir 0), a VARA (o eixo), o CATRE (o comprido ao longo do
	 * u local com o dir 0), a MESA dobrável, os GALÕES, a CAIXA militar, o VARAL (a corda ao longo do u local com o dir 0) e o LIXO do
	 * acampamento (virados).
	 */
	LONA(Jeito.VIRADO, false), VARA(Jeito.EIXO, false), CATRE(Jeito.VIRADO, false), MESA_DOBRAVEL(Jeito.VIRADO, false), GALOES(Jeito.VIRADO, false),
	CAIXA_MILITAR(Jeito.VIRADO, false), VARAL(Jeito.VIRADO, false), LIXO_DE_ACAMPAMENTO(Jeito.VIRADO, false),
	/**
	 * O ATERRO SANITÁRIO (a atualização de variação, o bloco da frente 1L; reservado no commit de reserva, 16/10/2026, o plano da variação
	 * §4 item 3 e §9.2; no fim do enum: o código das células de antes não muda): o lixo compactado do maciço, a manta da lagoa seca, o lodo
	 * seco rachado, o fardo de reciclável (virado) e a tampa do dreno de gás. Desde 17/10/2026 (a 1L), o bloco do jogo de cada um é o do
	 * BlocosDoAterroSanitario (o fardo, fora desta rodada, fica o entulho); o maciço e as lagoas são postos coluna a coluna pelo
	 * ObrasDoAterroSanitario, e as obras pequenas do aterro usam os de sempre. A 1L mexe só nas linhas deste bloco.
	 */
	LIXO_COMPACTADO(Jeito.SIMPLES, true), MANTA(Jeito.SIMPLES, false), LODO_SECO(Jeito.SIMPLES, true), FARDO(Jeito.VIRADO, true),
	TAMPA_DE_DRENO(Jeito.SIMPLES, false),
	// ---- a divisa entre o bloco da 1L e o da 1E (o commit de reserva da atualização de variação, 16/10/2026): nenhuma frente edita estas
	// três linhas, para o git juntar o ramo da 1L e o da 1E sem conflito (o plano da variação, §7.1, as três exceções); cada frente mexe só
	// nas linhas do bloco dela ----
	/**
	 * A ENERGIA (a atualização de variação, o bloco da frente 1E; reservado no commit de reserva, 16/10/2026, o plano da variação §4 item 3
	 * e §9.2): a viga diagonal da torre de alta tensão (virada) e a ponta da torre. Nenhuma obra os usa ainda; o bloco do jogo de cada um é
	 * provisório na ObrasDaIndustria.estado (a 1E troca). A 1E mexe só nas linhas deste bloco (o Jeito e o cheio também, se precisar).
	 */
	VIGA_DIAGONAL(Jeito.VIRADO, false), PONTA_DA_TORRE(Jeito.SIMPLES, false),
	// ---- a divisa da decoração parte 3 (a onda 1, 18/10/2026): as entradas novas da frente 1M; nenhuma outra frente mexe neste bloco ----
	/**
	 * A MINERADORA (a decoração parte 3, a frente 1M, 18/10/2026; no fim do enum: o código das células de antes não muda): a rocha da cava,
	 * o rachão e o pó de pedra (o extra: 0 o granito, 1 o basalto, 2 o calcário), o minério de ferro empobrecido do dono, o volante do
	 * britador (virado: o dir é para onde a face de fora olha; o extra, a parte de 0 a 3) e o trecho de correia plano (virado: o dir dá o
	 * eixo; o extra, o estado: 0 a inteira, 1 o esqueleto, 2 a rasgada, 3 com a brita, 4 no chão). Os blocos do jogo são os do
	 * BlocosDaMineradora (ObrasDaIndustria.estado).
	 */
	MINA_ROCHA(Jeito.SIMPLES, true), MINA_RACHAO(Jeito.SIMPLES, true), MINA_PO_DE_PEDRA(Jeito.SIMPLES, true), MINA_MINERIO(Jeito.SIMPLES, true),
	MINA_VOLANTE(Jeito.VIRADO, false), MINA_CORREIA(Jeito.VIRADO, false),
	// ---- a divisa da decoração parte 3, a onda 2 (30/10/2026): as entradas novas da frente 2B; nenhuma outra frente mexe neste bloco ----
	/**
	 * AS BASES POR FORA (a decoração parte 3, a frente 2B, 30/10/2026; no fim do enum: o código das células de antes não muda): o OURIÇO, a
	 * REDE de camuflagem, o MAPA de operações, o GERADOR de campanha, os COTURNOS, o EQUIPAMENTO do soldado, o RÁDIO de campanha, os CUNHETES,
	 * a CONCERTINA CORTADA e a BARREIRA TOMBADA (virados: o extra é a forma do bloco, a PecaComForma), o MASTRO de treliça (o eixo), a ÂNCORA
	 * do estai e o NÓ dos fios (a base 7: o bloco de ar que guarda os fios de pontas soltas). Os de antes que ganharam a forma pelo extra: a
	 * CAIXA_MILITAR, os SACOS_DE_AREIA, o CATRE e a MESA_DOBRAVEL (o extra 0 é o de antes); a LONA, as formas novas nos bits 1 a 3.
	 */
	OURICO(Jeito.VIRADO, false), REDE(Jeito.VIRADO, false), MAPA(Jeito.VIRADO, false), GERADOR(Jeito.VIRADO, false), COTURNOS(Jeito.VIRADO, false),
	EQUIPAMENTO(Jeito.VIRADO, false), RADIO_DE_CAMPANHA(Jeito.VIRADO, false), CUNHETES(Jeito.VIRADO, false), CONCERTINA_CORTADA(Jeito.VIRADO, false),
	BARREIRA_TOMBADA(Jeito.VIRADO, false), MASTRO(Jeito.EIXO, false), ANCORA_DO_ESTAI(Jeito.SIMPLES, false), NO_DOS_FIOS(Jeito.SIMPLES, false),
	// ---- a divisa da decoração parte 3, a onda 3 (31/10/2026): as entradas novas da frente 3O; nenhuma outra frente mexe neste bloco ----
	/**
	 * A INDÚSTRIA E A ENERGIA POR FORA, A MINA (a decoração parte 3, a frente 3O, 31/10/2026; no fim do enum: o código das células de antes
	 * não muda), todos virados: o extra é a FORMA (os bits 0 a 2) e o bit baixo da VARIANTE (o bit 3: extra3O); o material terminado em _2
	 * soma 2 à variante (a cor 2 e 3 da bomba, a ferrugem forte da bobina, a peneira verde, as partes de cima do pneu gigante). As placas: na
	 * parede, no alambrado (a chapa no mourão ou na tela do bloco de trás) e caída no chão. Os blocos são os do BlocosDaIndustria, do
	 * BlocosDaEnergia e do BlocosDaMineradora (ObrasDaIndustria.estado).
	 */
	BOBINA(Jeito.VIRADO, false), BOBINA_2(Jeito.VIRADO, false), MOITAO(Jeito.VIRADO, false), BOMBA(Jeito.VIRADO, false), BOMBA_2(Jeito.VIRADO, false),
	CONTENTOR(Jeito.VIRADO, false), BOMBONA(Jeito.VIRADO, false), BOMBONA_2(Jeito.VIRADO, false), CARRETEL(Jeito.VIRADO, false),
	CADEIRA(Jeito.VIRADO, false), PLACA(Jeito.VIRADO, false), PLACA_2(Jeito.VIRADO, false), PLACA_NO_ALAMBRADO(Jeito.VIRADO, false),
	PLACA_NO_ALAMBRADO_2(Jeito.VIRADO, false), PLACA_CAIDA(Jeito.VIRADO, false), TAMPA_DA_CANALETA(Jeito.VIRADO, false), TOCO_DE_CABO(Jeito.VIRADO, false),
	SECCIONADORA(Jeito.VIRADO, false), PENEIRA(Jeito.VIRADO, false), PENEIRA_2(Jeito.VIRADO, false), PNEU_GIGANTE(Jeito.VIRADO, false),
	PNEU_GIGANTE_2(Jeito.VIRADO, false),
	// ---- a divisa da decoração parte 3, a onda 4 (10/11/2026): as entradas novas da frente 4R (os blocos do BlocosDa4R; o extra de 4 bits
	// de cada uma no ObrasDaIndustria.estado); nenhuma outra frente mexe neste bloco ----
	OBSTACULO(Jeito.VIRADO, false), MACA(Jeito.VIRADO, false), CADEIRA_DE_CAMPANHA(Jeito.VIRADO, false), EXTINTOR(Jeito.VIRADO, false),
	TOMBADOR(Jeito.VIRADO, false), TOMBADOR_INCLINADO(Jeito.VIRADO, false), VALVULA(Jeito.VIRADO, false), CACAMBA(Jeito.VIRADO, false),
	CACAMBA_GASTA(Jeito.VIRADO, false), CACAMBA_SEM_DENTES(Jeito.VIRADO, false), DENTES(Jeito.VIRADO, false), FURO(Jeito.VIRADO, false),
	FARDO_PRENSADO(Jeito.VIRADO, false), FARDO_ESTRAGADO(Jeito.VIRADO, false);

	/** O extra da 3O: a forma (0 a 7) e o bit baixo da variante. */
	public static int extra3O(int forma, int variante) {
		return (forma & 7) | (variante & 1) << 3;
	}

	/**
	 * O extra da LONA: a cor (0 a verde, 1 a areia) e a forma (0 a rampa, 1 a rasgada, 2 a parede; desde a frente 2B da decoração parte 3,
	 * 3 a cruz, 4 a dobrada, 5 a arriada no chão, 6 a arriada sobre o catre: os bits 1 a 3, os de antes com o mesmo número).
	 */
	public static int lona(int cor, int forma) {
		return (cor & 1) | (forma & 7) << 1;
	}

	/** O extra da REDE de camuflagem (2B): a cor (0 a verde, 1 a areia) e o jeito (0 o teto, 1 o rasgado, 2 a parede, 3 a caída). */
	public static int rede(int cor, int jeito) {
		return (cor & 1) * 4 + (jeito & 3);
	}

	/** O que o 'dir' da célula quer dizer. */
	public enum Jeito {
		SIMPLES, EIXO, PAINEL, VIRADO, TRELICA
	}

	public final Jeito jeito;
	/** É um bloco cheio (que segura o que vem em cima e o que encosta do lado)? */
	public final boolean cheio;

	Material(Jeito jeito, boolean cheio) {
		this.jeito = jeito;
		this.cheio = cheio;
	}

	/** Põe alguma coisa no mundo (não é NADA)? */
	public boolean poe() {
		return this != NADA;
	}

	/** Um bloco sólido de verdade (não é NADA nem AR)? */
	public boolean solido() {
		return this != NADA && this != AR;
	}
}
