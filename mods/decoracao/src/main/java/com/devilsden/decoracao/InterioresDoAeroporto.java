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
		List<Comodo> saida = comodosDeAntes(p, v);
		// a frente 2A (31/10/2026; o acréscimo do dono, a lista §1.2): o saguão a céu aberto, no FIM (as receitas dos de antes não andam)
		List<Comodo> aCeuAberto = saguaoACeuAberto(p, v, saida);
		if (aCeuAberto.isEmpty()) {
			return saida;
		}
		List<Comodo> todos = new ArrayList<>(saida);
		todos.addAll(aCeuAberto);
		return todos;
	}

	/** Os cômodos do terminal de antes da 2A (o térreo grande partido). */
	private static List<Comodo> comodosDeAntes(Predio p, Volume v) {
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

	/**
	 * O SAGUÃO A CÉU ABERTO (a frente 2A, 31/10/2026; o acréscimo do dono de 25/10/2026, a lista §1.2: "Sim, mobilia o saguão a céu aberto na
	 * onda 2"): o terminal em que NENHUM cômodo tem a fileira do check-in (o saguão do internacional que perdeu o teto no corte dos andares)
	 * ganha o saguão sem teto (Comodos.aCeuAberto, a partir das células da fileira), partido como o de sempre: a metade da frente é o SAGUAO
	 * (com a fileira), a do fundo é a RESTITUICAO (com os anéis); sem a revista (debaixo do céu não há a laje baixa do mezanino). Os pedaços
	 * vão no fim da lista: as receitas dos cômodos de antes saem iguais (o sorteio delas é um só para o prédio, na ordem da lista). Vazio com
	 * o saguão coberto, na regra de antes ou fora do terminal.
	 */
	static List<Comodo> saguaoACeuAberto(Predio p, Volume v, List<Comodo> comodos) {
		if (!RegraDa2A.ativa() || Ambiente.doTipo(p.tipo()) != Ambiente.SAGUAO) {
			return List.of();
		}
		List<int[]> fileira = fileiraDoContrato(p);
		if (fileira.isEmpty()) {
			return List.of();
		}
		for (Comodo c : comodos) {
			for (int[] f : fileira) {
				if (c.y == 1 && c.contem(f[0], f[1])) {
					return List.of();
				}
			}
		}
		List<Integer> partida = new ArrayList<>();
		for (int[] f : fileira) {
			if (f[0] >= 0 && f[1] >= 0 && f[0] < v.largura && f[1] < v.profundidade) {
				partida.add(f[1] * v.largura + f[0]);
			}
		}
		boolean[] deOutro = new boolean[v.largura * v.profundidade];
		for (Comodo c : comodos) {
			if (c.y == 1) {
				for (int i : c.celulas) {
					deOutro[i] = true;
				}
			}
		}
		Comodo t = Comodos.aCeuAberto(v, 1, partida, deOutro);
		if (t == null || t.tamanho() < 40) {
			return List.of();
		}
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
		Ambiente[] zona = new Ambiente[t.entrada.length];
		for (int i : t.celulas) {
			zona[i] = Interiores.Arranjo.profundidade(rumo, i % w, i / w) - linha <= meio ? Ambiente.SAGUAO : Ambiente.RESTITUICAO;
		}
		List<int[]> aneisDoSalao = aneis(p, v, t);
		List<Comodo> pedacos = new ArrayList<>();
		boolean[] visto = new boolean[zona.length];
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
		return pedacos;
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
			// a 4A (06/11/2026): a ala cortada conta com o tamanho de antes do corte, e os pedaços da 4A não entram (a praça de alimentação e a
			// espera ficam nas mesmas alas)
			if (c.y <= 1 || tamanhoDeAntes(c) < 40 || c.zona != null && c.zona.da4A()) {
				continue;
			}
			if (primeira < 0 || tamanhoDeAntes(c) > tamanhoDeAntes(comodos.get(primeira))) {
				segunda = primeira;
				primeira = k;
			} else if (segunda < 0 || tamanhoDeAntes(c) > tamanhoDeAntes(comodos.get(segunda))) {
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
				a[k] = tamanhoDeAntes(c) < PEDACO_MINIMO ? Ambiente.NENHUM : praca && k == segunda ? Ambiente.PRACA_DE_ALIMENTACAO : Ambiente.ESPERA;
			}
		}
	}

	/** O tamanho do cômodo antes do corte da 4A (a ala de cima cortada conta inteira); o de sempre no resto. */
	static int tamanhoDeAntes(Comodo c) {
		return c.antesDoCorte != null ? c.antesDoCorte.tamanho() : c.tamanho();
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

	// ================================================================================== a frente 2A (a onda 2, 31/10/2026; a lista §3.5)
	// O pedido do dono (a decoração parte 3; as fichas AE 2, 5, 6, 9, 11, 14, 15, 16 e 21): o aeroporto por dentro com as esteiras, a revista,
	// o portão, os painéis e as telas de voo, a sinalização sem palavra, os carrinhos e as filas. Tudo no pós-passe, com o sorteio da 2A (o
	// InterioresDaEmergencia.SAL) em cada cômodo: os móveis de antes não andam; a REVISTA é refeita (InterioresDaEmergencia.comodos). Só com a
	// RegraDa2A ativa. Os números são proposta do agente, para o dono julgar nas fotos.

	/** Os ambientes de cada peça do aeroporto da 2A (a complementaridade; o organizador de fila também onde já estava: a agência). */
	static final Map<Mobilia, Set<Ambiente>> ONDE_DA_2A = Map.ofEntries(
			Map.entry(Mobilia.ESTEIRA_DE_BAGAGEM, EnumSet.of(Ambiente.SAGUAO)),
			Map.entry(Mobilia.ESTEIRA_DE_RAIO_X, EnumSet.of(Ambiente.REVISTA)),
			Map.entry(Mobilia.BANDEJAS_DA_REVISTA, EnumSet.of(Ambiente.REVISTA)),
			Map.entry(Mobilia.PORTICO_DETECTOR, EnumSet.of(Ambiente.REVISTA)),
			Map.entry(Mobilia.BALCAO_DO_PORTAO, EnumSet.of(Ambiente.ESPERA)),
			Map.entry(Mobilia.PAINEL_DE_PALHETAS, EnumSet.of(Ambiente.SAGUAO, Ambiente.RESTITUICAO)),
			Map.entry(Mobilia.MONITOR_DE_VOO, EnumSet.of(Ambiente.SAGUAO, Ambiente.ESPERA, Ambiente.RESTITUICAO, Ambiente.REVISTA)),
			Map.entry(Mobilia.PLACA_DE_PICTOGRAMA, EnumSet.of(Ambiente.SAGUAO, Ambiente.ESPERA, Ambiente.RESTITUICAO, Ambiente.REVISTA)),
			Map.entry(Mobilia.CARRINHO_DE_BAGAGEM, EnumSet.of(Ambiente.SAGUAO, Ambiente.RESTITUICAO)),
			Map.entry(Mobilia.ORGANIZADOR_DE_FILA, EnumSet.of(Ambiente.AGENCIA, Ambiente.SAGUAO, Ambiente.REVISTA, Ambiente.ESPERA)));

	/**
	 * O TETO FIRME para o pendurado (a base 1 da 2S): as peças que a Construcao escreve em bloco inteiro, a face de baixo firme
	 * (InterioresDaSaude.TETO_FIRME); para os da 2A (o monitor, a placa, o painel suspenso), também o TELHADO (a laje de cima do prédio: o
	 * concreto, o concreto rachado ou as tábuas, em bloco inteiro; o terminal e a espera têm o telhado por teto). Os da 2S ficam como estão.
	 */
	static boolean tetoFirme(Mobilia m, Peca p) {
		return InterioresDaSaude.TETO_FIRME.contains(p) || p == Peca.TELHADO && (m == Mobilia.MONITOR_DE_VOO || m == Mobilia.PLACA_DE_PICTOGRAMA
				|| m == Mobilia.PAINEL_DE_PALHETAS);
	}

	/** As chaves dos sorteios da 2A no aeroporto (o pós-passe de cada cômodo; o painel do terminal) e a da cena no SAL_CENAS. */
	static final long CHAVE_DO_TERMINAL = 0x2A11L;
	static final long CHAVE_DO_PAINEL = 0x2A13L;
	static final long CHAVE_FILA_DO_ULTIMO_VOO = 0xD3C0_0006L;

	// ---------------------------------------------------------------------------------------- as chances (proposta do agente, das fichas)
	static final double ESTEIRA_NA_FILEIRA = 0.8;
	static final double SERPENTINA = 0.55;
	static final double SERPENTINA_DERRUBADA = 0.25;
	static final double CARRINHOS_NO_SAGUAO = 0.6;
	static final double CARRINHOS_NA_RESTITUICAO = 0.6;
	static final double MONITOR_NO_INTERNACIONAL = 0.6;
	static final double MONITOR_NO_REGIONAL = 0.35;
	static final double PLACAS = 0.6;
	static final double PAINEL_NO_REGIONAL = 0.6;
	static final double PAINEL_NO_INTERNACIONAL = 0.25;
	static final double PALHETAS_NO_CHAO = 0.4;
	/** O painel pequeno no pilar, quando nenhuma parede de verdade sobe no saguão nem na restituição (antes do suspenso). */
	static final double PAINEL_NO_PILAR = 0.6;
	static final double BALCAO_NO_PORTAO = 0.85;
	static final double FILA_NO_PORTAO = 0.5;
	static final double RAIO_X = 0.85;
	static final double RAIO_X_NO_PRESIDIO = 0.6;
	static final double PORTICO_NO_PRESIDIO = 0.7;
	/** A fila do último voo, por saguão com a fileira (a ficha: 25% dos terminais, uma por terminal). */
	public static final double FILA_DO_ULTIMO_VOO = 0.25;

	/** Os pictogramas da placa (o VAR, de 0 a 5; + 6 no azul): o avião subindo, o descendo, a mala na esteira, o sanitário, o garfo e a faca, a seta. */
	static final int EMBARQUE = 0, DESEMBARQUE = 1, RESTITUICAO_DA_MALA = 2, SANITARIO = 3, ALIMENTACAO = 4, SETA = 5;

	/** O sorteio da 2A num cômodo do terminal. */
	static java.util.SplittableRandom sorteio2A(long semente, Comodo c, long chave) {
		return InterioresDaEmergencia.sorteio(semente, c, chave);
	}

	/** A cor da fita dos organizadores do terminal (a da companhia: a azul de hoje 50%, a vermelha 25%, a preta 25%). */
	static int corDaFita(Predio p) {
		double u = Interiores.dado(p.semente(), InterioresDaEmergencia.SAL, 0x2A15_0001L);
		return u < 0.5 ? 0 : u < 0.75 ? 1 : 2;
	}

	/** A cor das placas do terminal (0 o fundo amarelo 60%, 1 o azul 40%). */
	static int corDaPlaca(Predio p) {
		return Interiores.dado(p.semente(), InterioresDaEmergencia.SAL, 0x2A15_0002L) < 0.6 ? 0 : 1;
	}

	/** A CENA da 2A no cômodo (a fila do último voo, no saguão com a fileira de 4 balcões ou mais), ou null. */
	static Interiores.Cena cena2A(long semente, Comodo c, Interiores.Sala s) {
		if (!RegraDa2A.ativa() || s.ambiente != Ambiente.SAGUAO || c.tamanho() < 40 || c.lugares.size() < 4) {
			return null;
		}
		return Interiores.dadoDaCena(semente, CHAVE_FILA_DO_ULTIMO_VOO, c) < FILA_DO_ULTIMO_VOO ? Interiores.Cena.FILA_DO_ULTIMO_VOO : null;
	}

	/**
	 * O PÓS-PASSE DA 2A no cômodo do terminal (depois do da 1D e do da 2S): no saguão, a esteira de bagagem atrás do check-in, a serpentina (ou
	 * a fila do último voo, a cena), os carrinhos de bagagem, os monitores sobre a fileira e as placas; na restituição, os carrinhos, o monitor
	 * de cada anel e as placas; na revista, o monitor e as placas; na espera, o balcão de cada portão, o monitor e a fila reta, e as placas;
	 * em todos, as variantes dos organizadores (a cor da fita do terminal; a arrebentada, sem a fita, só a base). No saguão a céu aberto, os
	 * móveis gastos pelo tempo.
	 */
	static void parteTres2A(Predio p, Interiores.Sala s, Interiores.Cena cena) {
		// a sala de controle da torre (a lista: a central de rádio também na sala de controle; 30% delas)
		if (RegraDa2A.ativa() && p.tipo() == Predio.Tipo.TORRE_DE_CONTROLE && s.ambiente == Ambiente.ESCRITORIO_DA_INDUSTRIA && s.c.tamanho() >= 8) {
			Interiores.Arranjo q = new Interiores.Arranjo(s.a, sorteio2A(p.semente(), s.c, CHAVE_DO_TERMINAL));
			if (q.r.nextDouble() < 0.3) {
				InterioresDaEmergencia.central(q, false);
			}
			return;
		}
		if (!RegraDa2A.ativa() || Ambiente.doTipo(p.tipo()) != Ambiente.SAGUAO || s.ambiente == Ambiente.NENHUM) {
			return;
		}
		Interiores.Arranjo q = new Interiores.Arranjo(s.a, sorteio2A(p.semente(), s.c, CHAVE_DO_TERMINAL));
		int n = s.c.tamanho();
		boolean internacional = p.andares() >= 3;
		int fita = corDaFita(p);
		int cor = corDaPlaca(p);
		switch (s.ambiente) {
			case SAGUAO -> {
				if (n >= 12) {
					esteiras(s, q);
					if (cena == Interiores.Cena.FILA_DO_ULTIMO_VOO) {
						serpentina(s, q, fita, false, true);
					} else if (q.r.nextDouble() < SERPENTINA) {
						serpentina(s, q, fita, q.r.nextDouble() < SERPENTINA_DERRUBADA, false);
					}
					if (q.r.nextDouble() < CARRINHOS_NO_SAGUAO) {
						carrinhos(s, q, 2 + q.r.nextInt(7), 1 + q.r.nextInt(2));
					}
					if (q.r.nextDouble() < (internacional ? MONITOR_NO_INTERNACIONAL : MONITOR_NO_REGIONAL)) {
						monitoresDoCheckIn(s, q, internacional ? 2 + q.r.nextInt(5) : 1 + q.r.nextInt(3));
					}
					placas(s, q, cor, new int[] {SETA, EMBARQUE, ALIMENTACAO, SANITARIO, DESEMBARQUE});
				}
			}
			case RESTITUICAO -> {
				if (n >= 12) {
					if (q.r.nextDouble() < CARRINHOS_NA_RESTITUICAO) {
						carrinhos(s, q, 1 + q.r.nextInt(4), q.r.nextDouble() < 0.5 ? 1 : 0);
					}
					monitoresDosAneis(s, q);
					placas(s, q, cor, new int[] {RESTITUICAO_DA_MALA, DESEMBARQUE, SETA, SANITARIO});
				}
			}
			case REVISTA -> {
				if (n >= 12) {
					if (q.r.nextDouble() < 0.5) {
						monitorSolto(s, q);
					}
					placas(s, q, cor, new int[] {EMBARQUE, SETA});
				}
			}
			case ESPERA -> {
				monitoresDosPortoes(s, q);
				if (n >= 12) {
					placas(s, q, cor, new int[] {EMBARQUE, SANITARIO, ALIMENTACAO, SETA});
				}
			}
			default -> {
			}
		}
		organizadores(s, q, fita);
		if (s.c.aCeuAberto) {
			gastos(s, q);
		}
	}

	/** O sorteio de uma variante pelas chances acumuladas ('chances': a de cada variante, na ordem; o que sobra é a última). */
	private static int sortear(java.util.SplittableRandom r, int[] variantes, double... chances) {
		double u = r.nextDouble();
		for (int k = 0; k < chances.length; k++) {
			if (u < chances[k]) {
				return variantes[k];
			}
			u -= chances[k];
		}
		return variantes[variantes.length - 1];
	}

	/**
	 * A ESTEIRA DE BAGAGEM (AE 2, ⚑; 80% dos saguões com o check-in): atrás de cada balcão (do lado de dentro, o oposto ao do passageiro), a
	 * esteira coletora ao longo da fileira (a reta; a reta sem a lona 15%; a reta com a mala esquecida 4%, no máximo 2 por terminal); em cada
	 * trecho de balcões emendados, numa ponta, a CURVA para dentro e a BOCA no piso com a cortina de tiras (a inteira 70%, a com as tiras
	 * faltando 30%); sem lugar para a curva, a boca na ponta.
	 */
	static void esteiras(Interiores.Sala s, Interiores.Arranjo q) {
		List<Integer> balcoes = s.onde(Mobilia.BALCAO_DE_CHECK_IN);
		if (balcoes.isEmpty() || q.r.nextDouble() >= ESTEIRA_NA_FILEIRA) {
			return;
		}
		int rumo = s.a.rumo[balcoes.get(0)];
		int atras = (rumo + 2) & 3;
		int lado = (rumo + 1) & 3;
		int malas = 0;
		// os trechos de balcões emendados (vizinhos ao longo da fileira), cada um com a sua esteira
		boolean[] visto = new boolean[s.a.ocupa.length];
		for (int b : balcoes) {
			if (visto[b] || s.a.rumo[b] != rumo) {
				continue;
			}
			List<Integer> trecho = new ArrayList<>();
			int x = b % s.w;
			int z = b / s.w;
			while (s.c.contem(x - Comodos.DX[lado], z - Comodos.DZ[lado]) && s.de((z - Comodos.DZ[lado]) * s.w + x - Comodos.DX[lado], Mobilia.BALCAO_DE_CHECK_IN)) {
				x -= Comodos.DX[lado];
				z -= Comodos.DZ[lado];
			}
			while (s.c.contem(x, z) && s.de(z * s.w + x, Mobilia.BALCAO_DE_CHECK_IN)) {
				visto[z * s.w + x] = true;
				trecho.add(z * s.w + x);
				x += Comodos.DX[lado];
				z += Comodos.DZ[lado];
			}
			List<Integer> postas = new ArrayList<>();
			for (int i : trecho) {
				int ex = i % s.w + Comodos.DX[atras];
				int ez = i / s.w + Comodos.DZ[atras];
				if (q.por(ex, ez, Mobilia.ESTEIRA_DE_BAGAGEM, rumo)) {
					int j = ez * s.w + ex;
					double u = q.r.nextDouble();
					s.a.variante[j] = u < 0.15 ? 4 : u < 0.19 && malas < 2 ? 5 : 0;
					malas += s.a.variante[j] == 5 ? 1 : 0;
					s.a.estado[j] = s.a.estado[j] == Mobilia.Estado.INTEIRO ? Mobilia.Estado.INTEIRO : Mobilia.Estado.GASTO;
					postas.add(j);
				}
			}
			if (postas.isEmpty()) {
				continue;
			}
			// a ponta: a última no sentido do 'lado' (a curva olha o rumo) ou a primeira (a curva olha o rumo + 3)
			boolean doFim = q.r.nextBoolean();
			int ponta = doFim ? postas.get(postas.size() - 1) : postas.get(0);
			int bx = ponta % s.w + Comodos.DX[atras];
			int bz = ponta / s.w + Comodos.DZ[atras];
			int boca = q.r.nextDouble() < 0.7 ? 2 : 3;
			if (q.por(bx, bz, Mobilia.ESTEIRA_DE_BAGAGEM, rumo)) {
				s.a.variante[ponta] = 1;
				s.a.rumo[ponta] = doFim ? rumo : (rumo + 3) & 3;
				s.a.variante[bz * s.w + bx] = boca;
				s.a.estado[bz * s.w + bx] = Mobilia.Estado.GASTO;
			} else {
				s.a.variante[ponta] = boca;
				s.a.rumo[ponta] = doFim ? lado : (lado + 2) & 3;
			}
		}
	}

	/**
	 * A SERPENTINA (AE 9): na frente de um trecho de balcões (do lado do passageiro), as fileiras de postes a 2, 4 e 6 passos (as voltas: a 3
	 * e a 5 ficam livres), cada fileira com a fita ao longo dela e a ponta aberta alternando (o poste da ponta sem a fita); a derrubada, com 40
	 * a 70% dos postes tombados; na FILA DO ÚLTIMO VOO (a cena), as malas, as bolsas e um ou dois carrinhos de bagagem largados nas voltas.
	 */
	static void serpentina(Interiores.Sala s, Interiores.Arranjo q, int fita, boolean derrubada, boolean ultimoVoo) {
		List<Integer> balcoes = s.onde(Mobilia.BALCAO_DE_CHECK_IN);
		if (balcoes.size() < 3) {
			return;
		}
		int rumo = s.a.rumo[balcoes.get(0)];
		int lado = (rumo + 1) & 3;
		// o trecho: a lateral mínima e a máxima dos balcões de uma ponta (o primeiro sorteado e os emendados)
		int b = balcoes.get(q.r.nextInt(balcoes.size()));
		int x0 = b % s.w;
		int z0 = b / s.w;
		while (s.c.contem(x0 - Comodos.DX[lado], z0 - Comodos.DZ[lado]) && s.de((z0 - Comodos.DZ[lado]) * s.w + x0 - Comodos.DX[lado], Mobilia.BALCAO_DE_CHECK_IN)) {
			x0 -= Comodos.DX[lado];
			z0 -= Comodos.DZ[lado];
		}
		int comprimento = 0;
		while (s.c.contem(x0 + comprimento * Comodos.DX[lado], z0 + comprimento * Comodos.DZ[lado])
				&& s.de((z0 + comprimento * Comodos.DZ[lado]) * s.w + x0 + comprimento * Comodos.DX[lado], Mobilia.BALCAO_DE_CHECK_IN)) {
			comprimento++;
		}
		comprimento = Math.max(comprimento, 4);
		double tombados = derrubada ? 0.4 + 0.3 * q.r.nextDouble() : 0;
		int voltas = comprimento >= 5 ? 3 : 2;
		List<int[]> livres = new ArrayList<>();
		for (int f = 0; f < voltas; f++) {
			int d = 2 + 2 * f;
			boolean abertaNoFim = f % 2 == 0;
			for (int k = 0; k < comprimento; k++) {
				int x = x0 + k * Comodos.DX[lado] + d * Comodos.DX[rumo];
				int z = z0 + k * Comodos.DZ[lado] + d * Comodos.DZ[rumo];
				// o último poste não tem para onde levar a fita; na fileira aberta no começo, o primeiro também fica sem ela (a volta)
				boolean ponta = k == comprimento - 1 || !abertaNoFim && k == 0;
				int i = z * s.w + x;
				if (s.c.contem(x, z) && s.de(i, Mobilia.ORGANIZADOR_DE_FILA)) {
					s.a.variante[i] = ponta ? 4 : fita;
				} else if (q.por(x, z, Mobilia.ORGANIZADOR_DE_FILA, rumo)) {
					// o rumo do balcão: a fita do poste corre para o rumo + 1 (o 'lado': ao longo da fileira)
					s.a.variante[i] = ponta ? 4 : fita;
					s.a.estado[i] = q.r.nextDouble() < tombados ? Mobilia.Estado.TOMBADO
							: s.a.estado[i] == Mobilia.Estado.TOMBADO ? Mobilia.Estado.GASTO : s.a.estado[i];
				}
				// a volta de depois desta fileira
				int vx = x + Comodos.DX[rumo];
				int vz = z + Comodos.DZ[rumo];
				if (s.c.contem(vx, vz)) {
					livres.add(new int[] {vx, vz});
				}
			}
		}
		if (!ultimoVoo) {
			return;
		}
		// a fila do último voo: de 3 a 8 malas e bolsas nas voltas, na ordem da fila, e 1 ou 2 carrinhos de bagagem carregados
		int malas = 3 + q.r.nextInt(6);
		int carrinhos = 1 + q.r.nextInt(2);
		for (int[] c : livres) {
			if (malas <= 0 && carrinhos <= 0) {
				break;
			}
			if (carrinhos > 0 && q.r.nextDouble() < 0.25) {
				if (q.por(c[0], c[1], Mobilia.CARRINHO_DE_BAGAGEM, lado)) {
					s.a.variante[c[1] * s.w + c[0]] = q.r.nextDouble() < 0.7 ? 1 : 2;
					carrinhos--;
				}
				continue;
			}
			if (malas > 0 && q.r.nextDouble() < 0.6) {
				com.devilsden.carros.Miudos2C.Miudo m = com.devilsden.carros.Miudos2C.mala(0, 0, 0, q.r.nextInt(4), q.r);
				if (s.emprestarNoChao(c[0], c[1], Interiores.Emprestimo.MIUDO_DOS_CARROS, m.rumo(), m.coisa().ordinal() * 16 + m.forma() * 4 + m.cor())) {
					malas--;
				}
			}
		}
	}

	/**
	 * Os CARRINHOS DE BAGAGEM (AE 21): 'soltos' pelo cômodo (o vazio 70%, com a mala e a bolsa 15%, com a mochila 5%, sem uma roda 5%, o vazio
	 * gasto de lado 5%; o tombado pelo estado) e 'filas' de 2 a 4 encaixados perto da porta da frente (a fila de três por bloco: as vizinhas
	 * emendam a fila de 6 a 12).
	 */
	static void carrinhos(Interiores.Sala s, Interiores.Arranjo q, int soltos, int filas) {
		for (int k = 0; k < soltos; k++) {
			int antes = s.onde(Mobilia.CARRINHO_DE_BAGAGEM).size();
			if (!q.solto(Mobilia.CARRINHO_DE_BAGAGEM)) {
				continue;
			}
			for (int i : s.onde(Mobilia.CARRINHO_DE_BAGAGEM)) {
				if (s.a.variante[i] == 0 && antes >= 0) {
					s.a.variante[i] = sortear(q.r, new int[] {0, 1, 2, 4, 5}, 0.7, 0.15, 0.05, 0.05);
					break;
				}
			}
		}
		int[] dist = q.distanciasDaFrente();
		List<Integer> perto = new ArrayList<>();
		for (int i : s.c.celulas) {
			if (dist[i] >= 1 && dist[i] <= 4 && q.livre(i % s.w, i / s.w)) {
				perto.add(i);
			}
		}
		for (int f = 0; f < filas && !perto.isEmpty(); f++) {
			for (int t = 0; t < 6; t++) {
				int i = perto.get(q.r.nextInt(perto.size()));
				int r = q.r.nextInt(4);
				int quantos = 2 + q.r.nextInt(3);
				int postos = 0;
				int x = i % s.w;
				int z = i / s.w;
				while (postos < quantos && q.por(x, z, Mobilia.CARRINHO_DE_BAGAGEM, r)) {
					s.a.variante[z * s.w + x] = 3;
					if (s.a.estado[z * s.w + x] == Mobilia.Estado.TOMBADO) {
						s.a.estado[z * s.w + x] = Mobilia.Estado.GASTO;
					}
					postos++;
					x += Comodos.DX[r];
					z += Comodos.DZ[r];
				}
				if (postos > 0) {
					break;
				}
			}
		}
	}

	/** A variante do monitor de voo: as duas apagadas 50%, uma trincada 20%, uma faltando 15%, as duas faltando 5%, o torto por um cabo 10%. */
	private static int varianteDoMonitor(java.util.SplittableRandom r) {
		return sortear(r, new int[] {0, 1, 2, 3, 4}, 0.5, 0.2, 0.15, 0.05);
	}

	/** Um MONITOR DE VOO pendurado na célula i (a base 1), ou caído no chão (8%: o tombado). Devolve se pôs. */
	private static boolean monitor(Interiores.Sala s, Interiores.Arranjo q, int i, int rumo) {
		if (q.r.nextDouble() < 0.08) {
			if (q.por(i % s.w, i / s.w, Mobilia.MONITOR_DE_VOO, rumo)) {
				s.a.estado[i] = Mobilia.Estado.TOMBADO;
				s.a.variante[i] = varianteDoMonitor(q.r);
				return true;
			}
			return false;
		}
		return s.noTeto(i, Mobilia.MONITOR_DE_VOO, rumo, varianteDoMonitor(q.r), q);
	}

	/** Os MONITORES DE VOO sobre o check-in (AE 15): pendurados na frente dos balcões, do lado do passageiro, de 'quantos' em fileira. */
	static void monitoresDoCheckIn(Interiores.Sala s, Interiores.Arranjo q, int quantos) {
		List<Integer> balcoes = s.onde(Mobilia.BALCAO_DE_CHECK_IN);
		java.util.Collections.shuffle(balcoes, new java.util.Random(q.r.nextLong()));
		int postos = 0;
		for (int b : balcoes) {
			if (postos >= quantos) {
				break;
			}
			int r = s.a.rumo[b];
			int x = b % s.w + Comodos.DX[r];
			int z = b / s.w + Comodos.DZ[r];
			if (s.c.contem(x, z) && monitor(s, q, z * s.w + x, r)) {
				postos++;
			}
		}
	}

	/** O MONITOR de cada anel da restituição: pendurado a 2 da caixa do anel, num lado sorteado. */
	static void monitoresDosAneis(Interiores.Sala s, Interiores.Arranjo q) {
		for (int[] an : s.c.aneis) {
			for (int t = 0; t < 6; t++) {
				int k = q.r.nextInt(4);
				int x = k == 1 ? an[2] + 2 : k == 3 ? an[0] - 2 : an[0] + q.r.nextInt(Math.max(1, an[2] - an[0] + 1));
				int z = k == 0 ? an[1] - 2 : k == 2 ? an[3] + 2 : an[1] + q.r.nextInt(Math.max(1, an[3] - an[1] + 1));
				if (s.c.contem(x, z) && monitor(s, q, z * s.w + x, (k + 2) & 3)) {
					break;
				}
			}
		}
	}

	/** Um MONITOR pendurado num lugar qualquer do cômodo (a revista). */
	static void monitorSolto(Interiores.Sala s, Interiores.Arranjo q) {
		for (int t = 0; t < 8; t++) {
			int i = s.c.celulas[q.r.nextInt(s.c.celulas.length)];
			if (monitor(s, q, i, q.r.nextInt(4))) {
				return;
			}
		}
	}

	/**
	 * As PLACAS DE PICTOGRAMA (AE 16; 60% dos cômodos): de 1 a 3 suspensas (a base 1), o pictograma pelo cômodo e a cor do terminal; pendurada
	 * por um cabo (20%), caída no chão (15%: o tombado, a figura para cima), presa na parede no alto (10%).
	 */
	static void placas(Interiores.Sala s, Interiores.Arranjo q, int cor, int[] pictos) {
		if (q.r.nextDouble() >= PLACAS) {
			return;
		}
		int quantas = 1 + Math.min(2, s.c.tamanho() / 120);
		for (int k = 0; k < quantas; k++) {
			int picto = pictos[q.r.nextInt(pictos.length)];
			double u = q.r.nextDouble();
			for (int t = 0; t < 8; t++) {
				int i = s.c.celulas[q.r.nextInt(s.c.celulas.length)];
				int rumo = q.r.nextInt(4);
				boolean pos;
				if (u < 0.15) {
					pos = q.por(i % s.w, i / s.w, Mobilia.PLACA_DE_PICTOGRAMA, rumo);
					if (pos) {
						s.a.estado[i] = Mobilia.Estado.TOMBADO;
						s.a.variante[i] = picto + 6 * cor;
					}
				} else if (u < 0.25) {
					pos = false;
					for (int d = 0; d < 4 && !pos; d++) {
						if ((s.c.paredes[i] & (1 << d)) != 0) {
							pos = s.naParedeAlta(i, Mobilia.PLACA_DE_PICTOGRAMA, (d + 2) & 3, 14 + cor, 2, q);
						}
					}
				} else {
					pos = s.noTeto(i, Mobilia.PLACA_DE_PICTOGRAMA, rumo, u < 0.45 ? 12 + cor : picto + 6 * cor, q);
				}
				if (pos) {
					break;
				}
			}
		}
	}

	/** As marcas dos portões (a porta de cada ponte de embarque: a 1R pintou o número em cima dela) que dão para o cômodo 'c'. */
	static List<com.devilsden.ruinas.cidade.Volume.Marca> portoesDo(Predio p, Comodo c) {
		List<com.devilsden.ruinas.cidade.Volume.Marca> l = new ArrayList<>();
		if (p.tipo() != Predio.Tipo.TERMINAL) {
			return l;
		}
		for (com.devilsden.ruinas.cidade.Volume.Marca m : com.devilsden.ruinas.cidade.Arquiteto.desenhoCru(p).volume().marcas()) {
			int r = m.rumo() & 3;
			if (m.tipo() == com.devilsden.ruinas.cidade.Volume.PORTAO && m.y() - 2 == c.y
					&& (c.contem(m.x() + Comodos.DX[r], m.z() + Comodos.DZ[r]) || c.contem(m.x(), m.z()))) {
				l.add(m);
			}
		}
		return l;
	}

	/**
	 * A ESPERA COM O PORTÃO (AE 11; refeita pela 2A: InterioresDaEmergencia.comodos): em cada porta de ponte de embarque, ANTES das fileiras
	 * de assentos (senão a primeira fileira, a 2 do vidro, toma o lugar dele), o BALCÃO DO PORTÃO ao lado da porta, virado para a sala (85%;
	 * inteiro 55%, sem o monitor 20%, com os papéis 15%, o microfone torto 10%; o tombado pelo estado) e a FILA RETA de 2 fileiras de
	 * organizadores na frente da porta (50%); depois, a receita da espera de sempre (as fileiras de assentos, as lixeiras, o vaso, o lixo).
	 */
	static void espera2A(Interiores.Arranjo a, int n, Predio p) {
		int fita = corDaFita(p);
		for (com.devilsden.ruinas.cidade.Volume.Marca m : portoesDo(p, a.c)) {
			int r = m.rumo() & 3;
			int lat = (r + 1) & 3;
			if (a.r.nextDouble() < BALCAO_NO_PORTAO) {
				posto:
				for (int d = 1; d <= 2; d++) {
					for (int off : new int[] {2, -2, 3, -3, 1, -1}) {
						int x = m.x() + off * Comodos.DX[lat] + d * Comodos.DX[r];
						int z = m.z() + off * Comodos.DZ[lat] + d * Comodos.DZ[r];
						if (a.por(x, z, Mobilia.BALCAO_DO_PORTAO, r)) {
							a.variante[z * a.w + x] = sortear(a.r, new int[] {0, 1, 2, 3}, 0.55, 0.2, 0.15);
							break posto;
						}
					}
				}
			}
			if (a.r.nextDouble() < FILA_NO_PORTAO) {
				for (int l : new int[] {1, -1}) {
					for (int d = 2; d <= 4; d++) {
						int x = m.x() + l * Comodos.DX[lat] + d * Comodos.DX[r];
						int z = m.z() + l * Comodos.DZ[lat] + d * Comodos.DZ[r];
						// a fita do poste corre para o rumo + 1: o rumo - 1 a deixa ao longo da fila (para dentro da sala)
						if (a.por(x, z, Mobilia.ORGANIZADOR_DE_FILA, (r + 3) & 3)) {
							a.variante[z * a.w + x] = d == 4 ? 4 : fita;
						}
					}
				}
			}
		}
		espera(a, n);
	}

	/** O MONITOR pendurado em cima do balcão do portão (50%). */
	static void monitoresDosPortoes(Interiores.Sala s, Interiores.Arranjo q) {
		for (int i : s.onde(Mobilia.BALCAO_DO_PORTAO)) {
			if (q.r.nextDouble() < 0.5) {
				s.noTeto(i, Mobilia.MONITOR_DE_VOO, s.a.rumo[i], varianteDoMonitor(q.r), q);
			}
		}
	}

	/**
	 * As VARIANTES DOS ORGANIZADORES do cômodo do terminal (AE 9; o desenho 0 é o de hoje, a agência não muda): a cor da fita do terminal; a
	 * arrebentada pendurada (20%), sem a fita (10%), só a base (5%). O poste da ponta da serpentina (sem a fita) fica.
	 */
	static void organizadores(Interiores.Sala s, Interiores.Arranjo q, int fita) {
		for (int i : s.onde(Mobilia.ORGANIZADOR_DE_FILA)) {
			if (s.a.variante[i] == 4) {
				continue;
			}
			double u = q.r.nextDouble();
			s.a.variante[i] = u < 0.2 ? 3 : u < 0.3 ? 4 : u < 0.35 ? 5 : fita;
		}
	}

	/** O SAGUÃO A CÉU ABERTO gasto pelo tempo: o inteiro vira o gasto (85%), e o que tomba, tombado (mais 10%). */
	static void gastos(Interiores.Sala s, Interiores.Arranjo q) {
		for (int i : s.c.celulas) {
			Mobilia m = s.emprestada[i] ? null : s.a.ocupa[i];
			if (m == null || s.a.pes[i] || m.duplo()) {
				continue;
			}
			if (m.tomba && s.a.estado[i] != Mobilia.Estado.TOMBADO && q.r.nextDouble() < 0.1) {
				s.a.estado[i] = Mobilia.Estado.TOMBADO;
			} else if (s.a.estado[i] == Mobilia.Estado.INTEIRO && q.r.nextDouble() < 0.85) {
				s.a.estado[i] = Mobilia.Estado.GASTO;
			}
		}
	}

	/**
	 * O PAINEL DE PALHETAS do terminal (AE 14, ⚑; um por terminal em 60% dos regionais e 25% dos internacionais): no saguão do check-in, de 3 a
	 * 6 blocos de largura (de 1 ou 2 de altura), NO ALTO DA PAREDE (a base 2: no 2º e no 3º bloco acima do piso, onde a parede de verdade
	 * sobe), de preferência na de trás, virado para a frente; sem parede, o pequeno na da restituição; sem ela, o de 1 bloco NO ALTO DE UM
	 * PILAR (60%: o saguão não tem parede de verdade no alto, só os pilares e o vidro; a 2ª rodada de fotos, 31/10/2026: na amostra, nenhum
	 * painel ficava na parede, e as variantes de 0 a 4 não apareciam); senão, SUSPENSO na frente da fileira (a base 1). Cada bloco: todo preto
	 * (50%), com as palhetas faltando (30%), com as tortas (15%), a moldura vazia (5%); o pendurado torto (10%). Embaixo, as palhetas caídas no
	 * chão (40%: o tombado, de 1 a 4).
	 */
	static void doTerminal2A(Predio p, List<Comodo> comodos, Interiores.Sala[] salas) {
		if (!RegraDa2A.ativa() || Ambiente.doTipo(p.tipo()) != Ambiente.SAGUAO) {
			return;
		}
		boolean internacional = p.andares() >= 3;
		if (Interiores.dado(p.semente(), InterioresDaEmergencia.SAL, 0x2A16_0001L) >= (internacional ? PAINEL_NO_INTERNACIONAL : PAINEL_NO_REGIONAL)) {
			return;
		}
		Interiores.Sala s = null;
		for (Interiores.Sala x : salas) {
			if (x != null && x.ambiente == Ambiente.SAGUAO && (s == null || x.onde(Mobilia.BALCAO_DE_CHECK_IN).size() > s.onde(Mobilia.BALCAO_DE_CHECK_IN).size()
					|| x.onde(Mobilia.BALCAO_DE_CHECK_IN).size() == s.onde(Mobilia.BALCAO_DE_CHECK_IN).size() && x.c.tamanho() > s.c.tamanho())) {
				s = x;
			}
		}
		if (s == null) {
			return;
		}
		Interiores.Arranjo q = new Interiores.Arranjo(s.a, sorteio2A(p.semente(), s.c, CHAVE_DO_PAINEL));
		List<Integer> balcoes = s.onde(Mobilia.BALCAO_DE_CHECK_IN);
		int rumoDoCheckIn = balcoes.isEmpty() ? rumoDaFrente(p) : s.a.rumo[balcoes.get(0)];
		int largura = 3 + q.r.nextInt(4);
		boolean torto = q.r.nextDouble() < 0.1;
		int alturas = !torto && q.r.nextDouble() < 0.4 ? 2 : 1;
		if (torto) {
			largura = 2;
		}
		List<int[]> postas = naParedeAlta(s, q, largura, alturas, rumoDoCheckIn, torto);
		// a ficha (AE 14): o saguão sem a parede no alto (o vidro, o vão para as alas), o painel pequeno, de 2 ou 3 blocos, na parede da
		// restituição; e só então o suspenso
		for (int k = 0; k < salas.length && postas.isEmpty(); k++) {
			Interiores.Sala r = salas[k];
			if (r != null && r.ambiente == Ambiente.RESTITUICAO && r.c.tamanho() >= 12) {
				Interiores.Arranjo qr = new Interiores.Arranjo(r.a, sorteio2A(p.semente(), r.c, CHAVE_DO_PAINEL));
				postas = naParedeAlta(r, qr, 2 + qr.r.nextInt(2), 1, rumoDoCheckIn, false);
				if (!postas.isEmpty()) {
					s = r;
					q = qr;
				}
			}
		}
		if (postas.isEmpty() && q.r.nextDouble() < PAINEL_NO_PILAR) {
			postas = naParedeAlta(s, q, 1, 1, rumoDoCheckIn, torto);
		}
		if (postas.isEmpty()) {
			postas = suspenso(s, q, balcoes, largura, rumoDoCheckIn);
		}
		if (postas.isEmpty() || q.r.nextDouble() >= PALHETAS_NO_CHAO) {
			return;
		}
		// as palhetas caídas no chão, embaixo do painel (o tombado: a camada)
		for (int k = 1 + q.r.nextInt(Math.min(4, postas.size())); k > 0; k--) {
			int[] e = postas.get(q.r.nextInt(postas.size()));
			int x = e[0] + Comodos.DX[e[2]];
			int z = e[1] + Comodos.DZ[e[2]];
			for (int[] c : new int[][] {{e[0], e[1]}, {x, z}}) {
				if (q.por(c[0], c[1], Mobilia.PAINEL_DE_PALHETAS, e[2])) {
					s.a.estado[c[1] * s.w + c[0]] = Mobilia.Estado.TOMBADO;
					break;
				}
			}
		}
	}

	/** A variante de um bloco do painel: todo preto 50%, com as palhetas faltando 30%, com as tortas 15%, a moldura vazia 5%. */
	private static int varianteDoPainel(java.util.SplittableRandom r) {
		return sortear(r, new int[] {0, 1, 2, 3}, 0.5, 0.3, 0.15);
	}

	/**
	 * O painel no alto da parede (a base 2): as corridas de 'largura' células do saguão com a parede de verdade atrás, no 2º bloco acima do
	 * piso (e no 3º, com 'alturas' 2), de preferência virado para o rumo do check-in (a parede de trás); devolve os blocos postos ({x, z, rumo}).
	 */
	private static List<int[]> naParedeAlta(Interiores.Sala s, Interiores.Arranjo q, int largura, int alturas, int preferido, boolean torto) {
		List<int[]> postas = new ArrayList<>();
		List<int[]> corridas = new ArrayList<>();
		List<int[]> outras = new ArrayList<>();
		for (int i : s.c.celulas) {
			for (int k = 0; k < 4; k++) {
				if ((s.c.paredes[i] & (1 << k)) == 0) {
					continue;
				}
				int rumo = (k + 2) & 3;
				int lado = (rumo + 1) & 3;
				boolean cabe = true;
				for (int j = 0; j < largura && cabe; j++) {
					int x = i % s.w + j * Comodos.DX[lado];
					int z = i / s.w + j * Comodos.DZ[lado];
					cabe = s.c.contem(x, z) && !s.c.reservada[z * s.w + x] && (s.c.paredes[z * s.w + x] & (1 << k)) != 0;
					for (int h = 2; h < 2 + alturas && cabe; h++) {
						int teto = s.c.teto[z * s.w + x];
						cabe = (teto == 0 || h < teto) && !s.v.em(x, s.c.y + h, z).solida()
								&& Comodos.encostavel(s.v.em(x + Comodos.DX[k], s.c.y + h, z + Comodos.DZ[k]));
					}
				}
				if (cabe) {
					(rumo == preferido ? corridas : outras).add(new int[] {i, rumo});
				}
			}
		}
		List<int[]> lista = corridas.isEmpty() ? outras : corridas;
		if (lista.isEmpty()) {
			return postas;
		}
		int[] e = lista.get(q.r.nextInt(lista.size()));
		int lado = (e[1] + 1) & 3;
		for (int j = 0; j < largura; j++) {
			int x = e[0] % s.w + j * Comodos.DX[lado];
			int z = e[0] / s.w + j * Comodos.DZ[lado];
			for (int h = 2; h < 2 + alturas; h++) {
				if (s.naParedeAlta(z * s.w + x, Mobilia.PAINEL_DE_PALHETAS, e[1], torto ? 4 : varianteDoPainel(q.r), h, q) && h == 2) {
					postas.add(new int[] {x, z, e[1]});
				}
			}
		}
		return postas;
	}

	/** O painel SUSPENSO (a base 1): na frente da fileira, a 2 do balcão, de 'largura' blocos ao longo dela (o suspenso, 5; com as faltando, 6). */
	private static List<int[]> suspenso(Interiores.Sala s, Interiores.Arranjo q, List<Integer> balcoes, int largura, int rumo) {
		List<int[]> postas = new ArrayList<>();
		if (balcoes.isEmpty()) {
			return postas;
		}
		int lado = (rumo + 1) & 3;
		for (int t = 0; t < 6 && postas.isEmpty(); t++) {
			int b = balcoes.get(q.r.nextInt(balcoes.size()));
			for (int j = 0; j < largura; j++) {
				int x = b % s.w + 2 * Comodos.DX[rumo] + j * Comodos.DX[lado];
				int z = b / s.w + 2 * Comodos.DZ[rumo] + j * Comodos.DZ[lado];
				if (s.c.contem(x, z) && s.noTeto(z * s.w + x, Mobilia.PAINEL_DE_PALHETAS, rumo, q.r.nextDouble() < 0.7 ? 5 : 6, q)) {
					postas.add(new int[] {x, z, rumo});
				}
			}
		}
		return postas;
	}

	/**
	 * A REVISTA DA 2A (AE 5 e 6; a do terminal e a do presídio, refeitas: InterioresDaEmergencia.comodos): a LINHA DO RAIO-X (o túnel na
	 * parede, a mesa de roletes para dentro: o de dois blocos com a variante) com o PÓRTICO ao lado do túnel (o vão no sentido da esteira) e as
	 * BANDEJAS no chão; 1 linha no regional e no presídio, 2 ou 3 no internacional, em 85% dos terminais (no presídio, o raio-x em 60% e o
	 * pórtico em 70%); a serpentina dos organizadores, as mesas da revista, as cadeiras, a caixa, a lixeira e a papelada.
	 */
	static void revista2A(Interiores.Arranjo a, int n, boolean presidio) {
		if (n < 12) {
			a.corrida(Mobilia.BALCAO, 2);
			if (!presidio) {
				beiraLivre(a, false);
			}
			return;
		}
		boolean comRaioX = a.r.nextDouble() < (presidio ? RAIO_X_NO_PRESIDIO : RAIO_X);
		boolean comPortico = !presidio || a.r.nextDouble() < PORTICO_NO_PRESIDIO;
		int linhas = presidio ? 1 : n >= 160 ? 3 : n >= 80 ? 2 : 1;
		for (int k = 0; k < linhas && (comRaioX || comPortico); k++) {
			int[] t = comRaioX ? raioX(a) : null;
			if (comPortico) {
				portico(a, t);
			}
			if (t != null && a.r.nextDouble() < 0.7) {
				bandejas(a, t);
			}
		}
		if (!presidio) {
			a.fileiras(Mobilia.ORGANIZADOR_DE_FILA, 2, null, 4 + n / 15);
		}
		a.corrida(Mobilia.BALCAO, 2 + a.r.nextInt(3));
		a.corrida(Mobilia.CADEIRA_DE_ESPERA, 2 + a.r.nextInt(2));
		if (presidio) {
			a.corrida(Mobilia.CAIXA_DE_PAPELAO, 1 + a.r.nextInt(2));
			a.solto(Mobilia.CESTA);
		}
		a.canto(Mobilia.CAIXA_DE_PAPELAO);
		a.canto(Mobilia.LIXEIRA_DE_POSTE);
		for (int k = n / 60; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
		if (!presidio) {
			beiraLivre(a, false);
		}
	}

	/**
	 * O RAIO-X (o de dois blocos): o túnel com a cabeceira na parede (ou solto) e a mesa de roletes à frente; a mesma variante nas duas metades
	 * (inteiro 35%, a cortina rasgada 15%, o painel arrombado com os fios para fora 25%, a mala presa no túnel 5%, as bandejas em pilha na mesa
	 * 12%, a bandeja com os pertences 8%). Devolve o túnel ({x, z, rumo}), ou null.
	 */
	static int[] raioX(Interiores.Arranjo a) {
		java.util.Set<Integer> antes = new java.util.HashSet<>();
		for (int i : a.c.celulas) {
			if (a.ocupa[i] == Mobilia.ESTEIRA_DE_RAIO_X && !a.pes[i]) {
				antes.add(i);
			}
		}
		if (!a.duploNaParede(Mobilia.ESTEIRA_DE_RAIO_X) && !a.duploSolto(Mobilia.ESTEIRA_DE_RAIO_X)) {
			return null;
		}
		for (int i : a.c.celulas) {
			if (a.ocupa[i] != Mobilia.ESTEIRA_DE_RAIO_X || a.pes[i] || antes.contains(i)) {
				continue;
			}
			int v = sortear(a.r, new int[] {0, 1, 2, 3, 4, 5}, 0.35, 0.15, 0.25, 0.05, 0.12);
			a.variante[i] = v;
			int px = i % a.w + Comodos.DX[a.rumo[i]];
			int pz = i / a.w + Comodos.DZ[a.rumo[i]];
			if (a.c.contem(px, pz)) {
				a.variante[pz * a.w + px] = v;
				if (a.estado[pz * a.w + px] != a.estado[i]) {
					a.estado[pz * a.w + px] = a.estado[i];
				}
			}
			return new int[] {i % a.w, i / a.w, a.rumo[i]};
		}
		return null;
	}

	/** O PÓRTICO DETECTOR ao lado do túnel (o vão no sentido da esteira), ou solto (o bege 50%, o cinza 25%, sem um painel 10%, com a fita 15%). */
	static void portico(Interiores.Arranjo a, int[] t) {
		int v = sortear(a.r, new int[] {0, 1, 2, 3}, 0.5, 0.25, 0.1);
		if (t != null) {
			for (int lado : new int[] {(t[2] + 1) & 3, (t[2] + 3) & 3}) {
				int x = t[0] + Comodos.DX[lado];
				int z = t[1] + Comodos.DZ[lado];
				if (a.por(x, z, Mobilia.PORTICO_DETECTOR, t[2])) {
					a.variante[z * a.w + x] = v;
					return;
				}
			}
		}
		for (int k = 0; k < 10; k++) {
			int i = a.c.celulas[a.r.nextInt(a.c.celulas.length)];
			int r = a.r.nextInt(4);
			if (a.c.paredes[i] == 0 && a.por(i % a.w, i / a.w, Mobilia.PORTICO_DETECTOR, r)) {
				a.variante[i] = v;
				return;
			}
		}
	}

	/** As BANDEJAS no chão perto da linha (a pilha alta, a baixa, caídas em leque, com os pertences, a virada): de 1 a 3, em volta do raio-x. */
	static void bandejas(Interiores.Arranjo a, int[] t) {
		int quantas = 1 + a.r.nextInt(3);
		int px = t[0] + Comodos.DX[t[2]];
		int pz = t[1] + Comodos.DZ[t[2]];
		int[][] perto = {{px + Comodos.DX[t[2]], pz + Comodos.DZ[t[2]]}, {px + Comodos.DX[(t[2] + 1) & 3], pz + Comodos.DZ[(t[2] + 1) & 3]},
				{px + Comodos.DX[(t[2] + 3) & 3], pz + Comodos.DZ[(t[2] + 3) & 3]}, {t[0] + Comodos.DX[(t[2] + 1) & 3], t[1] + Comodos.DZ[(t[2] + 1) & 3]}};
		for (int[] c : perto) {
			if (quantas <= 0) {
				break;
			}
			if (a.por(c[0], c[1], Mobilia.BANDEJAS_DA_REVISTA, a.r.nextInt(4))) {
				a.variante[c[1] * a.w + c[0]] = sortear(a.r, new int[] {0, 4, 1, 2, 3}, 0.35, 0.15, 0.3, 0.1);
				quantas--;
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
