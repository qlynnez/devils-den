package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * OS INTERIORES DO AEROPORTO (a decoração parte 3, a frente 1D, 18/10/2026; o pedido do dono de 17/10/2026 e a lista da parte 3, os
 * ambientes_do_aeroporto, o balcao_de_check_in e o assento_de_embarque; proposta do agente): o TERMINAL deixa de ser o shopping e ganha os
 * cômodos dele, o HANGAR ganha a oficina na parede e a TORRE vira a sala de controle (a linha do Ambiente.POR_NOME).
 * <ul>
 * <li>O térreo grande do terminal (o maior do y 1, de 120 células ou mais) é PARTIDO (comodos): a metade da frente (a profundidade a partir
 * da fachada da cidade) é o SAGUAO, com a fileira do check-in; a metade do fundo é a RESTITUICAO, em volta dos anéis das esteiras; o fundo
 * da ala baixa (debaixo da laje do mezanino) do lado da escada é a REVISTA (o caminho para o embarque). A beira entre os pedaços é o vão
 * aberto (as entradas deles).</li>
 * <li>O andar de cima (as alas, onde chegam as pontes de embarque) é a ESPERA: os assentos em fileiras virados para o vidro do pátio; no
 * internacional, a segunda ala é a praça de alimentação em metade deles.</li>
 * <li>O HANGAR: o maior cômodo do térreo é o hangar (a oficina na parede: as bancadas, os armários, os pneus, o compressor; o meio fica
 * livre); a oficina de canto (fechada) é o escritório.</li>
 * </ul>
 * O contrato com a 1R (PrediosDoAeroporto.fileiraDoCheckIn e aneisDaRestituicao, o plano-onda1 §3, item 4), ligado na costura da integração
 * da onda 1 (18/10/2026): a fileira é a das marcas do desenho (a BASE que a 1R tira: o balcão fica no lugar dela, virado para o passageiro) e
 * os anéis, a caixa das marcas do anel. Sem o contrato (a regra de antes da 1R, só nas provas: a BASE de pé), a fileira sai da célula do lado
 * do passageiro de cada BASE e os anéis, das peças do anel no y 1 (a CHAPA ou a esteira). Os números são proposta do agente.
 */
public final class InterioresDoAeroporto {
	/**
	 * Os ambientes de cada móvel novo da família (o teste da 1D reprova o móvel fora da lista dele): o check-in no saguão; os assentos no
	 * saguão, na espera e na restituição; o carrinho de bebê (a arte é da 1F) nos três; a TV no suporte na espera.
	 */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.of(
			Mobilia.BALCAO_DE_CHECK_IN, EnumSet.of(Ambiente.SAGUAO),
			Mobilia.ASSENTO_DE_EMBARQUE, EnumSet.of(Ambiente.SAGUAO, Ambiente.ESPERA, Ambiente.RESTITUICAO),
			Mobilia.CARRINHO_DE_BEBE, EnumSet.of(Ambiente.SAGUAO, Ambiente.ESPERA, Ambiente.RESTITUICAO),
			Mobilia.TV_NO_SUPORTE, EnumSet.of(Ambiente.ESPERA));

	/** Até onde se procura o teto no hangar (o arco e o teto plano vão de 11 a 22 de pé-direito). */
	static final int ALCANCE_DO_HANGAR = 24;
	/** O pedaço de um ambiente com menos células que isto fica sem móvel (o resto que a escada e os pilares cortam). */
	static final int PEDACO_MINIMO = 8;
	/** A chance do carrinho de bebê vazio num terminal (no máximo um por terminal: a resposta 5 do dono). */
	static final double CARRINHO_DE_BEBE = 0.5;
	/** A chance da praça de alimentação na segunda ala do internacional. */
	static final double PRACA_NO_INTERNACIONAL = 0.5;

	private InterioresDoAeroporto() {
	}

	// ----------------------------------------------------------------------------------------------- os cômodos e os ambientes

	/** O rumo da fachada da cidade (a frente do prédio). */
	static int rumoDaFrente(Predio p) {
		return switch (p.frente()) {
			case NORTE -> 0;
			case LESTE -> 1;
			case SUL -> 2;
			case OESTE -> 3;
		};
	}

	/**
	 * Os cômodos do TERMINAL: os de sempre, com o térreo grande partido em saguão, revista e restituição (cada pedaço com a zona e os
	 * lugares dele: a fileira do check-in no saguão, os anéis na restituição).
	 */
	static List<Comodo> comodos(Predio p, Volume v) {
		List<Comodo> todos = Comodos.de(v);
		int maior = -1;
		for (int k = 0; k < todos.size(); k++) {
			Comodo c = todos.get(k);
			if (c.y == 1 && c.tamanho() >= Interiores.CORREDOR_DO_SHOPPING && (maior < 0 || c.tamanho() > todos.get(maior).tamanho())) {
				maior = k;
			}
		}
		if (maior < 0) {
			return todos;
		}
		Comodo t = todos.get(maior);
		int w = t.largura;
		int rumo = rumoDaFrente(p);
		int linha = Integer.MAX_VALUE;
		int fundo = Integer.MIN_VALUE;
		for (int i : t.celulas) {
			int d = Interiores.Arranjo.profundidade(rumo, i % w, i / w);
			linha = Math.min(linha, d);
			fundo = Math.max(fundo, d);
		}
		int meio = (fundo - linha) / 2;
		// a escada (a ala da revista): o lado dela, pela coordenada de través
		double soma = 0;
		int degraus = 0;
		for (int z = 0; z < v.profundidade; z++) {
			for (int x = 0; x < v.largura; x++) {
				if (v.em(x, 1, z).escada()) {
					soma += Interiores.Arranjo.lateral(rumo, x, z);
					degraus++;
				}
			}
		}
		int lat0 = Integer.MAX_VALUE;
		int lat1 = Integer.MIN_VALUE;
		for (int i : t.celulas) {
			int l = Interiores.Arranjo.lateral(rumo, i % w, i / w);
			lat0 = Math.min(lat0, l);
			lat1 = Math.max(lat1, l);
		}
		double meioLateral = (lat0 + lat1) / 2.0;
		int ladoDaEscada = degraus == 0 ? 0 : soma / degraus < meioLateral ? -1 : 1;
		Map<Ambiente, List<Integer>> porZona = new EnumMap<>(Ambiente.class);
		Ambiente[] zona = new Ambiente[t.entrada.length];
		for (int i : t.celulas) {
			int d = Interiores.Arranjo.profundidade(rumo, i % w, i / w) - linha;
			int l = Interiores.Arranjo.lateral(rumo, i % w, i / w);
			boolean baixo = t.teto[i] > 0 && t.teto[i] <= 4;
			boolean doLadoDaEscada = ladoDaEscada != 0 && (l - meioLateral) * ladoDaEscada > 0;
			zona[i] = d <= meio ? Ambiente.SAGUAO : baixo && doLadoDaEscada ? Ambiente.REVISTA : Ambiente.RESTITUICAO;
		}
		// cada zona em pedaços ligados (a escada e os pilares podem cortar); o pedaço pequeno fica sem móvel
		List<Comodo> pedacos = new ArrayList<>();
		boolean[] visto = new boolean[zona.length];
		// a revisão da 1D (18/10/2026): os anéis em volta do salão inteiro (o saguão e a revista também podem encostar na esteira)
		List<int[]> aneisDoSalao = aneis(p, v, t);
		for (int i : t.celulas) {
			if (visto[i]) {
				continue;
			}
			List<Integer> celulas = new ArrayList<>();
			List<Integer> fila = new ArrayList<>();
			fila.add(i);
			visto[i] = true;
			for (int q = 0; q < fila.size(); q++) {
				int a = fila.get(q);
				celulas.add(a);
				for (int k = 0; k < 4; k++) {
					int nx = a % w + Comodos.DX[k];
					int nz = a / w + Comodos.DZ[k];
					int ni = nz * w + nx;
					if (t.contem(nx, nz) && !visto[ni] && zona[ni] == zona[i]) {
						visto[ni] = true;
						fila.add(ni);
					}
				}
			}
			java.util.Collections.sort(celulas);
			Comodo c = Comodos.pedaco(t, celulas, celulas.size() < PEDACO_MINIMO ? Ambiente.NENHUM : zona[i]);
			c.aneis = aneisDoSalao;
			if (c.zona == Ambiente.SAGUAO) {
				c.lugares = fileira(p, v, c, rumo, linha);
			} else if (c.zona == Ambiente.RESTITUICAO) {
				c.lugares = aneisDoSalao;
			}
			pedacos.add(c);
		}
		List<Comodo> saida = new ArrayList<>(todos.subList(0, maior));
		saida.addAll(pedacos);
		saida.addAll(todos.subList(maior + 1, todos.size()));
		return saida;
	}

	/**
	 * A fileira do check-in do saguão ({x, z, rumo do lado do passageiro}): a do contrato da 1R; sem ela no cômodo (a regra de antes da 1R, nas
	 * provas: a BASE de pé), a célula do saguão do lado do passageiro de cada BASE do desenho (a fileira a 6 da fachada: a profundidade de 3 a 8 a partir da linha da frente).
	 */
	static List<int[]> fileira(Predio p, Volume v, Comodo saguao, int rumo, int linha) {
		List<int[]> lista = new ArrayList<>();
		for (int[] f : fileiraDoContrato(p)) {
			if (saguao.contem(f[0], f[1])) {
				lista.add(f);
			}
		}
		if (!lista.isEmpty()) {
			return lista;
		}
		int w = saguao.largura;
		for (int i : saguao.celulas) {
			int x = i % w;
			int z = i / w;
			int d = Interiores.Arranjo.profundidade(rumo, x, z) - linha;
			if (d >= 3 && d <= 8 && v.em(x - Comodos.DX[rumo], 1, z - Comodos.DZ[rumo]) == Peca.BASE) {
				lista.add(new int[] {x, z, rumo});
			}
		}
		return lista;
	}

	/**
	 * Os anéis das esteiras da restituição ({x0, z0, x1, z1}): os do contrato da 1R; sem eles (fora do terminal), as caixas das peças do anel no
	 * y 1 em volta do pedaço (a CHAPA de hoje ou a esteira da 1R), de 3 por 3 ou mais.
	 */
	static List<int[]> aneis(Predio p, Volume v, Comodo restituicao) {
		List<int[]> doContrato = aneisDoContrato(p);
		if (!doContrato.isEmpty()) {
			return doContrato;
		}
		int w = v.largura;
		int d = v.profundidade;
		boolean[] anel = new boolean[w * d];
		for (int i : restituicao.celulas) {
			for (int k = 0; k < 4; k++) {
				int nx = i % w + Comodos.DX[k];
				int nz = i / w + Comodos.DZ[k];
				if (nx >= 0 && nz >= 0 && nx < w && nz < d && deAnel(v.em(nx, 1, nz))) {
					anel[nz * w + nx] = true;
				}
			}
		}
		// as caixas dos grupos (as peças do anel ligadas também pelos cantos, e as de dentro do anel junto)
		boolean[] visto = new boolean[w * d];
		List<int[]> lista = new ArrayList<>();
		for (int s = 0; s < w * d; s++) {
			if (!anel[s] || visto[s]) {
				continue;
			}
			int[] caixa = {s % w, s / w, s % w, s / w};
			List<Integer> fila = new ArrayList<>();
			fila.add(s);
			visto[s] = true;
			for (int q = 0; q < fila.size(); q++) {
				int a = fila.get(q);
				caixa[0] = Math.min(caixa[0], a % w);
				caixa[1] = Math.min(caixa[1], a / w);
				caixa[2] = Math.max(caixa[2], a % w);
				caixa[3] = Math.max(caixa[3], a / w);
				for (int dx = -1; dx <= 1; dx++) {
					for (int dz = -1; dz <= 1; dz++) {
						int nx = a % w + dx;
						int nz = a / w + dz;
						if (nx >= 0 && nz >= 0 && nx < w && nz < d && !visto[nz * w + nx] && deAnel(v.em(nx, 1, nz))) {
							visto[nz * w + nx] = true;
							fila.add(nz * w + nx);
						}
					}
				}
			}
			if (caixa[2] - caixa[0] >= 2 && caixa[3] - caixa[1] >= 2) {
				lista.add(caixa);
			}
		}
		return lista;
	}

	/** A peça do anel da esteira (a chapa da regra de antes; a esteira de restituição da 1R). */
	private static boolean deAnel(Peca peca) {
		return peca == Peca.CHAPA || peca == Peca.ESTEIRA_DE_RESTITUICAO;
	}

	/**
	 * A COSTURA com a 1R (o plano-onda1 §3, item 4; a integração da onda 1, 18/10/2026): o PrediosDoAeroporto.fileiraDoCheckIn(p), a fileira
	 * das marcas do desenho ({x, z, rumo do lado do passageiro}, no quadro do Volume, girada com o prédio).
	 */
	static List<int[]> fileiraDoContrato(Predio p) {
		return com.devilsden.ruinas.cidade.PrediosDoAeroporto.fileiraDoCheckIn(p);
	}

	/** A costura com a 1R: o PrediosDoAeroporto.aneisDaRestituicao(p) (a caixa das marcas do anel, no y 1). */
	static List<int[]> aneisDoContrato(Predio p) {
		return com.devilsden.ruinas.cidade.PrediosDoAeroporto.aneisDaRestituicao(p);
	}

	/**
	 * O ambiente de cada cômodo do TERMINAL (a base SAGUAO) e do HANGAR (chamado no fim do Interiores.ambientes): o pedaço do térreo pela zona
	 * dele; o cômodo pequeno do térreo debaixo do pé-direito alto (o miolo do anel da esteira) sem móvel; as outras salas do térreo, as lojas
	 * (a cara do shopping); o andar de cima, a ESPERA (no internacional, a segunda ala é a praça de alimentação em metade deles). O hangar: o
	 * maior do térreo; a oficina de canto (fechada), o escritório.
	 */
	static void ambientes(Predio p, List<Comodo> comodos, Ambiente[] a) {
		Ambiente base = Ambiente.doTipo(p.tipo());
		if (base == Ambiente.HANGAR) {
			int maior = -1;
			for (int k = 0; k < comodos.size(); k++) {
				Comodo c = comodos.get(k);
				if (c.y == 1 && (maior < 0 || c.tamanho() > comodos.get(maior).tamanho())) {
					maior = k;
				}
			}
			for (int k = 0; k < comodos.size(); k++) {
				int n = comodos.get(k).tamanho();
				a[k] = k == maior && n >= 12 ? Ambiente.HANGAR : n >= 6 ? Ambiente.ESCRITORIO : Ambiente.NENHUM;
			}
			return;
		}
		int segunda = -1;
		int primeira = -1;
		for (int k = 0; k < comodos.size(); k++) {
			Comodo c = comodos.get(k);
			if (c.y <= 1 || c.tamanho() < 40) {
				continue;
			}
			if (primeira < 0 || c.tamanho() > comodos.get(primeira).tamanho()) {
				segunda = primeira;
				primeira = k;
			} else if (segunda < 0 || c.tamanho() > comodos.get(segunda).tamanho()) {
				segunda = k;
			}
		}
		boolean praca = p.andares() >= 3 && segunda >= 0 && Interiores.dado(p.semente(), Interiores.SAL_DAS_CARAS, 0xAE20_0001L) < PRACA_NO_INTERNACIONAL;
		for (int k = 0; k < comodos.size(); k++) {
			Comodo c = comodos.get(k);
			int n = c.tamanho();
			if (c.zona != null) {
				a[k] = c.zona;
			} else if (c.y == 1) {
				boolean alto = true;
				for (int i : c.celulas) {
					alto &= c.teto[i] == 0 || c.teto[i] > 4;
				}
				long hash = Povoados.mistura(p.semente() ^ Interiores.SAL_DAS_CARAS ^ ((long) c.y << 32) ^ c.celulas[0]);
				double u = (hash >>> 11) * 0x1.0p-53;
				a[k] = n < 8 || alto && n <= 40 ? Ambiente.NENHUM : Interiores.caraDoShopping(u);
			} else {
				a[k] = n < PEDACO_MINIMO ? Ambiente.NENHUM : praca && k == segunda ? Ambiente.PRACA_DE_ALIMENTACAO : Ambiente.ESPERA;
			}
		}
	}

	// ----------------------------------------------------------------------------------------------------------------- as receitas

	/** A receita do cômodo do ambiente (o Arranjo de hoje, n células). */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
		switch (amb) {
			case SAGUAO -> saguao(a, n);
			case ESPERA -> espera(a, n);
			case RESTITUICAO -> restituicao(a, n);
			case REVISTA -> revista(a, n);
			case HANGAR -> hangar(a, n);
			default -> {
			}
		}
	}

	/**
	 * O SAGUÃO: o balcão do check-in em cada lugar da fileira (virado para o passageiro: as vizinhas emendam), a fila (os organizadores na
	 * frente de um balcão sim, outro não, em metade dos saguões), as ilhas de assentos no meio (60%: as fileiras viradas para a fachada, a
	 * partir de 9 da frente, com o corredor a cada 7), os vasos, as lixeiras e o lixo.
	 */
	private static void saguao(Interiores.Arranjo a, int n) {
		if (n < 12) {
			a.canto(Mobilia.VASO_DE_PLANTA_SECA);
			beiraLivre(a, false);
			return;
		}
		int rumo = a.rumoDaFrente();
		List<int[]> postos = new ArrayList<>();
		for (int[] l : a.c.lugares) {
			if (a.por(l[0], l[1], Mobilia.BALCAO_DE_CHECK_IN, l[2])) {
				postos.add(l);
			}
		}
		if (!postos.isEmpty() && a.r.nextDouble() < 0.5) {
			for (int k = 0; k < postos.size(); k += 2) {
				int[] l = postos.get(k);
				a.por(l[0] + 2 * Comodos.DX[l[2]], l[1] + 2 * Comodos.DZ[l[2]], Mobilia.ORGANIZADOR_DE_FILA, (l[2] + 1) & 3);
			}
		}
		if (a.r.nextDouble() < 0.6) {
			a.bancada(Mobilia.ASSENTO_DE_EMBARQUE, rumo, a.linhaDaFrente(), 9, 3, a.meioLateral(rumo), 7, 6 + n / 25);
		}
		for (int k = 1 + n / 150; k > 0; k--) {
			a.canto(Mobilia.VASO_DE_PLANTA_SECA);
		}
		for (int k = 1 + n / 200; k > 0; k--) {
			a.solto(Mobilia.LIXEIRA_DE_POSTE);
		}
		if (a.r.nextDouble() < 0.5) {
			a.canto(Mobilia.VASO_DECORATIVO);
		}
		for (int k = n / 90; k > 0; k--) {
			a.solto(a.r.nextBoolean() ? Mobilia.LIXO_ESPALHADO : Mobilia.PAPELADA);
		}
		beiraLivre(a, false);
	}

	/**
	 * A ESPERA (a sala de embarque, no andar de cima): as fileiras de assentos viradas para o vidro do pátio (a fachada do fundo), a partir de
	 * 2 dele, a cada 3, com o corredor a cada 7; as lixeiras, o vaso seco, o lixo. A TV no suporte entra no pós-passe da parte 3.
	 */
	private static void espera(Interiores.Arranjo a, int n) {
		if (n < 12) {
			a.corrida(Mobilia.ASSENTO_DE_EMBARQUE, 2);
			return;
		}
		int rumo = (a.rumoDaFrente() + 2) & 3;
		int linha = Integer.MAX_VALUE;
		for (int i : a.c.celulas) {
			linha = Math.min(linha, Interiores.Arranjo.profundidade(rumo, i % a.w, i / a.w));
		}
		a.bancada(Mobilia.ASSENTO_DE_EMBARQUE, rumo, linha, 2, 3, a.meioLateral(rumo), 7, 8 + n / 12);
		for (int k = 1 + n / 120; k > 0; k--) {
			a.canto(Mobilia.LIXEIRA_DE_POSTE);
		}
		if (a.r.nextDouble() < 0.6) {
			a.canto(Mobilia.VASO_DE_PLANTA_SECA);
		}
		for (int k = n / 70; k > 0; k--) {
			a.solto(a.r.nextBoolean() ? Mobilia.LIXO_ESPALHADO : Mobilia.PAPELADA);
		}
	}

	/**
	 * A RESTITUIÇÃO (o fundo do saguão, em volta das esteiras): os assentos encostados nas paredes (de 3 a 6 por corrida), a caixa de papelão
	 * esquecida, as lixeiras, os vasos e o lixo; o meio fica livre em volta dos anéis.
	 */
	private static void restituicao(Interiores.Arranjo a, int n) {
		if (n < 12) {
			a.canto(Mobilia.LIXEIRA_DE_POSTE);
			beiraLivre(a, true);
			return;
		}
		for (int k = 1 + n / 120; k > 0; k--) {
			a.corrida(Mobilia.ASSENTO_DE_EMBARQUE, 3 + a.r.nextInt(4));
		}
		for (int k = 1 + n / 200; k > 0; k--) {
			a.canto(Mobilia.LIXEIRA_DE_POSTE);
		}
		a.canto(Mobilia.VASO_DE_PLANTA_SECA);
		if (a.r.nextDouble() < 0.4) {
			a.solto(Mobilia.CAIXA_DE_PAPELAO);
		}
		for (int k = n / 80; k > 0; k--) {
			a.solto(a.r.nextBoolean() ? Mobilia.LIXO_ESPALHADO : Mobilia.PAPELADA);
		}
		beiraLivre(a, true);
	}

	/**
	 * A chave da beira dos anéis no SAL_PARTE_3 da 1D (a revisão da 1D, 18/10/2026: o sorteio próprio da reposição dos assentos; nenhum sal
	 * novo fora do registro do plano-onda1 §2.4; o sorteio das receitas do prédio não anda).
	 */
	static final long CHAVE_DA_BEIRA = 0xBE1A_0001L;

	/**
	 * A BEIRA DOS ANÉIS livre (a revisão da 1D, 18/10/2026): a peça do anel é sólida e a corrida a tomava por parede (na amostra da digital,
	 * 84 dos 209 móveis da restituição encostavam na esteira). Quem espera a mala fica em volta dela: no FIM da receita (o sorteio das
	 * receitas é um só para o prédio inteiro e anda como antes: os cômodos depois da restituição não mudam), o que ficou a até 1 da caixa de
	 * cada anel sai, a beira fica reservada (o pós-passe também não põe nada nela) e os assentos que saíram voltam em corridas nas paredes, com
	 * o sorteio próprio do cômodo (o SAL_PARTE_3 com a CHAVE_DA_BEIRA e o que a receita pôs: cada prédio o seu). Vale para todo pedaço do térreo (o saguão e a
	 * revista também podem encostar no anel); os assentos voltam só na restituição ('repor').
	 */
	static void beiraLivre(Interiores.Arranjo a, boolean repor) {
		Comodo c = a.c;
		if (c.aneis.isEmpty()) {
			return;
		}
		int w = c.largura;
		int assentos = 0;
		long h = Interiores.chaveDoComodo(c);
		for (int i : c.celulas) {
			int x = i % w;
			int z = i / w;
			Mobilia m = a.ocupa[i];
			h = h * 31 + (m == null ? 0 : m.ordinal() * 4 + a.rumo[i] + 1);
			boolean beira = false;
			for (int[] an : c.aneis) {
				beira |= x >= an[0] - 1 && x <= an[2] + 1 && z >= an[1] - 1 && z <= an[3] + 1;
			}
			if (!beira) {
				continue;
			}
			if (m != null) {
				assentos += m == Mobilia.ASSENTO_DE_EMBARQUE ? 1 : 0;
				a.postos -= m.passavel() ? 0 : 1;
				a.ocupa[i] = null;
			}
			c.reservada[i] = true;
		}
		if (assentos == 0 || !repor) {
			return;
		}
		Interiores.Arranjo b = new Interiores.Arranjo(a, new java.util.SplittableRandom(Povoados.mistura(h ^ Interiores.SAL_PARTE_3 ^ CHAVE_DA_BEIRA)));
		for (int k = (assentos + 3) / 4; k > 0; k--) {
			b.corrida(Mobilia.ASSENTO_DE_EMBARQUE, 3 + b.r.nextInt(4));
		}
	}

	/**
	 * A REVISTA (a do terminal; o raio-x e o pórtico chegam na onda 2): a fila dos organizadores em fileiras (a serpentina), as mesas de
	 * revista (o balcão) numa parede, as cadeiras, a caixa do que ficou, a lixeira.
	 */
	private static void revista(Interiores.Arranjo a, int n) {
		if (n < 12) {
			a.corrida(Mobilia.BALCAO, 2);
			beiraLivre(a, false);
			return;
		}
		a.fileiras(Mobilia.ORGANIZADOR_DE_FILA, 2, null, 4 + n / 15);
		a.corrida(Mobilia.BALCAO, 2 + a.r.nextInt(3));
		a.corrida(Mobilia.CADEIRA_DE_ESPERA, 2 + a.r.nextInt(2));
		a.canto(Mobilia.CAIXA_DE_PAPELAO);
		a.canto(Mobilia.LIXEIRA_DE_POSTE);
		for (int k = n / 60; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
		beiraLivre(a, false);
	}

	/**
	 * O HANGAR: a oficina na parede, longe do meio (onde ficam os aviões): as bancadas em corridas, os armários de aço, o quadro elétrico, as
	 * pilhas de pneus, o compressor, o carrinho de ferramentas, o macaco, os tambores e as caixas nos cantos. Nada solto no meio.
	 */
	private static void hangar(Interiores.Arranjo a, int n) {
		if (n < 12) {
			a.canto(Mobilia.TAMBOR);
			return;
		}
		for (int k = 1 + n / 500; k > 0; k--) {
			a.corrida(Mobilia.BANCADA_DE_FERRAMENTAS, 2 + a.r.nextInt(3));
		}
		a.corrida(Mobilia.ARMARIO_DE_ACO, 1 + a.r.nextInt(3));
		if (a.r.nextDouble() < 0.6) {
			a.corrida(Mobilia.QUADRO_ELETRICO, 1);
		}
		for (int k = 1 + a.r.nextInt(2); k > 0; k--) {
			if (!a.canto(Mobilia.PILHA_DE_PNEUS)) {
				a.corrida(Mobilia.PILHA_DE_PNEUS, 2);
			}
		}
		if (a.r.nextDouble() < 0.6) {
			a.corrida(Mobilia.COMPRESSOR_DE_AR, 1);
		}
		if (a.r.nextDouble() < 0.7) {
			a.corrida(Mobilia.CARRINHO_DE_FERRAMENTAS, 1);
		}
		if (a.r.nextDouble() < 0.5) {
			a.corrida(Mobilia.MACACO_HIDRAULICO, 1);
		}
		a.corrida(Mobilia.TAMBOR, 1 + a.r.nextInt(3));
		if (!a.canto(Mobilia.ENGRADADOS)) {
			a.corrida(Mobilia.ENGRADADOS, 1);
		}
		if (a.r.nextDouble() < 0.5) {
			a.corrida(Mobilia.CAIXA_DE_PAPELAO, 1 + a.r.nextInt(2));
		}
	}

	// ------------------------------------------------------------------------------------------------- o pós-passe da parte 3

	/** A chance da fileira do check-in saqueada (de 40 a 70% dos balcões sem o monitor) por saguão. */
	static final double FILEIRA_SAQUEADA = 0.3;

	/**
	 * O pós-passe da parte 3 do terminal no cômodo: as variantes do check-in (o monitor arrancado em 20%; na fileira saqueada, de 40 a 70% sem
	 * o monitor ou sem nada; a impressora com o rolo; a balança arrancada; a ponta da fileira com a divisória de vidro fosco), a cor dos
	 * assentos do cômodo (o perfurado, o estofado azul, o preto) e os deles (a mesinha, sem os assentos, de um lado só) e a TV de tubo no
	 * suporte, no alto da parede da espera (55% delas: de 1 a 3).
	 */
	static void parteTres(Interiores.Sala s, Interiores.Arranjo tres) {
		java.util.SplittableRandom r = tres.r;
		if (s.ambiente == Ambiente.SAGUAO) {
			boolean saqueada = r.nextDouble() < FILEIRA_SAQUEADA;
			double semMonitor = saqueada ? 0.4 + 0.3 * r.nextDouble() : 0.2;
			for (int i : s.onde(Mobilia.BALCAO_DE_CHECK_IN)) {
				double u = r.nextDouble();
				int v = u < semMonitor ? (r.nextDouble() < 0.7 ? 1 : 5) : u < semMonitor + 0.12 ? 2 : u < semMonitor + 0.2 ? 3 : 0;
				int lado = (s.a.rumo[i] + 1) & 3;
				boolean ponta = false;
				for (int k : new int[] {lado, (lado + 2) & 3}) {
					int x = i % s.w + Comodos.DX[k];
					int z = i / s.w + Comodos.DZ[k];
					ponta |= !s.c.contem(x, z) || !s.de(z * s.w + x, Mobilia.BALCAO_DE_CHECK_IN);
				}
				s.a.variante[i] = v == 0 && ponta && r.nextDouble() < 0.5 ? 4 : v;
			}
		}
		if (s.ambiente == Ambiente.SAGUAO || s.ambiente == Ambiente.ESPERA || s.ambiente == Ambiente.RESTITUICAO) {
			double u = r.nextDouble();
			int cor = u < 0.5 ? 0 : u < 0.8 ? 1 : 2;
			for (int i : s.onde(Mobilia.ASSENTO_DE_EMBARQUE)) {
				double w = r.nextDouble();
				s.a.variante[i] = w < 0.08 ? 3 : w < 0.14 ? 4 : w < 0.22 ? 5 : cor;
			}
		}
		if (s.ambiente == Ambiente.ESPERA && s.c.tamanho() >= 12 && tres.r.nextDouble() < 0.55) {
			for (int k = 1 + Math.min(2, s.c.tamanho() / 150); k > 0; k--) {
				s.naParedeDaParteTres(Mobilia.TV_NO_SUPORTE, tres, tres.r.nextDouble() < 0.85 ? 0 : 1);
			}
		}
	}

	/**
	 * O CARRINHO DE BEBÊ vazio (a resposta 5 do dono; o id e a arte são da 1F): no máximo um por terminal, em metade deles, solto num dos
	 * cômodos do saguão, da espera ou da restituição (o primeiro que o dado escolhe e onde cabe).
	 */
	static void carrinhoDeBebe(Predio p, List<Comodo> comodos, Interiores.Sala[] salas, Interiores.Arranjo[] tres) {
		if (Ambiente.doTipo(p.tipo()) != Ambiente.SAGUAO || Interiores.dado(p.semente(), Interiores.SAL_PARTE_3, 0xBEBE_0001L) >= CARRINHO_DE_BEBE) {
			return;
		}
		List<Integer> onde = new ArrayList<>();
		for (int k = 0; k < salas.length; k++) {
			if (salas[k] != null && tres[k] != null && ONDE.get(Mobilia.CARRINHO_DE_BEBE).contains(salas[k].ambiente) && comodos.get(k).tamanho() >= 12) {
				onde.add(k);
			}
		}
		onde.sort(java.util.Comparator.comparingDouble(k -> Interiores.dado(p.semente(), Interiores.SAL_PARTE_3, Interiores.chaveDoComodo(comodos.get(k)))));
		for (int k : onde) {
			if (tres[k].solto(Mobilia.CARRINHO_DE_BEBE)) {
				return;
			}
		}
	}
}
