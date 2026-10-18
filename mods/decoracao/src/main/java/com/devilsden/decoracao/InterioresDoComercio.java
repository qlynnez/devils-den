package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

/**
 * OS INTERIORES DO COMÉRCIO E DOS PÚBLICOS (a decoração parte 3, a frente 1D, 18/10/2026): o mercado quebrado e saqueado (o pedido do dono:
 * as prateleiras de supermercado quebradas, "com algum andar caído da prateleira, elas espalhadas no chão"), a caixa registradora arrombada, o
 * bar da última rodada e as pendências da parte 2 dos públicos (o buffet, a maca, a TV no suporte). Tudo no PÓS-PASSE da parte 3, com o
 * sorteio dela (o Arranjo 'tres' do cômodo: o SAL_PARTE_3): as receitas de hoje não mudam; a gôndola, as prateleiras e os caixas só ganham a
 * variante desenhada no lugar, e os novos entram onde a densidade e o caminho ainda deixam. Nenhum ambiente novo na onda 1 (o MERCADO, a
 * VENDINHA, o DEPOSITO, a FARMACIA e o BAR de hoje). Os números são proposta do agente.
 */
public final class InterioresDoComercio {
	/**
	 * Os ambientes de cada móvel novo da família (o teste da 1D reprova o móvel fora da lista dele): o buffet no restaurante e no refeitório;
	 * a maca na recepção do hospital e nos bombeiros; a TV no suporte no bar, na lanchonete, na recepção, no refeitório e na praça de
	 * alimentação (a da espera do terminal é do InterioresDoAeroporto); as prateleiras caídas na frente da gôndola e da prateleira de remédios
	 * quebradas (o mercado, a vendinha, a farmácia: a faixa delas é por prateleira quebrada, 85%); os produtos no mercado, na vendinha e no
	 * estoque.
	 */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.of(
			Mobilia.BUFFET, EnumSet.of(Ambiente.RESTAURANTE, Ambiente.REFEITORIO),
			Mobilia.MACA, EnumSet.of(Ambiente.RECEPCAO, Ambiente.BOMBEIROS),
			Mobilia.TV_NO_SUPORTE, EnumSet.of(Ambiente.BAR, Ambiente.LANCHONETE, Ambiente.RECEPCAO, Ambiente.REFEITORIO, Ambiente.PRACA_DE_ALIMENTACAO),
			Mobilia.PRATELEIRAS_CAIDAS, EnumSet.of(Ambiente.MERCADO, Ambiente.VENDINHA, Ambiente.FARMACIA),
			Mobilia.PRODUTOS_NO_CHAO, EnumSet.of(Ambiente.MERCADO, Ambiente.VENDINHA, Ambiente.DEPOSITO));

	/** A chance do cômodo com as gôndolas quebradas (de 1 a 4 delas): o alvo, 40 a 55% dos salões. */
	static final double GONDOLAS_QUEBRADAS = 0.48;
	/** A chance de cada gôndola inteira com os últimos produtos (as variantes 4 e 5): o alvo, 30 a 45% das gôndolas. */
	static final double ULTIMOS_PRODUTOS = 0.38;
	/**
	 * A chance das prateleiras caídas na frente da gôndola quebrada: o alvo, 85% delas (a revisão da 1D, 18/10/2026: com 0,88 saíam 79%, porque
	 * a célula da frente e a de trás às vezes não estão livres; com 0,95, perto de 85%).
	 */
	static final double CAIDAS_NA_FRENTE = 0.95;
	/** A chance dos produtos no chão no cômodo: o alvo, 35 a 50% dos salões. */
	static final double PRODUTOS = 0.45;
	/** A chance de cada caixa arrombado: o alvo, 20 a 35% dos caixas (70 a 80% no saque). */
	static final double ARROMBADA = 0.27;
	/** A chance do buffet no restaurante (o alvo, 1 em 2 deles: os que não têm o balcão liso nem lugar para a fileira ficam sem). */
	static final double BUFFET_NO_RESTAURANTE = 0.7;

	private InterioresDoComercio() {
	}

	/** A receita do cômodo do ambiente (nenhum ambiente novo do comércio na onda 1). */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
	}

	/** O pós-passe da parte 3 do comércio no cômodo (fora das cenas: a cena faz o dela). */
	static void parteTres(Interiores.Sala s, Interiores.Arranjo tres, Interiores.Cena cena) {
		Ambiente am = s.ambiente;
		if (cena == Interiores.Cena.MERCADO_SAQUEADO) {
			return;
		}
		if (am == Ambiente.MERCADO || am == Ambiente.VENDINHA || am == Ambiente.DEPOSITO || am == Ambiente.FARMACIA) {
			prateleiras(s, tres, GONDOLAS_QUEBRADAS, ULTIMOS_PRODUTOS);
		}
		caixas(s, tres, ARROMBADA);
		if ((am == Ambiente.MERCADO || am == Ambiente.VENDINHA || am == Ambiente.DEPOSITO) && tres.r.nextDouble() < PRODUTOS) {
			produtos(s, tres, 1 + s.c.tamanho() / 40, 0);
		}
		// o buffet no lugar dos balcões lisos (o restaurante, 1 em 2; o refeitório: o balcão do bandejão). A revisão da 1D (18/10/2026): com
		// 0,5 saía em 34% dos restaurantes (o balcão liso falta em 1 de 3 e a fileira esbarra na densidade); com 0,7, perto de 1 em 2
		if (am == Ambiente.RESTAURANTE && tres.r.nextDouble() < BUFFET_NO_RESTAURANTE || am == Ambiente.REFEITORIO && tres.r.nextDouble() < 0.45) {
			for (int i : s.onde(Mobilia.BALCAO)) {
				// a troca no lugar e no rumo, com o sorteio da parte 3 (o da parte 2 do cômodo não anda)
				s.a.ocupa[i] = Mobilia.BUFFET;
				s.a.variante[i] = 0;
				s.a.estado[i] = tres.sortear(Mobilia.BUFFET);
			}
			// a revisão da 1D (18/10/2026): o balcão liso do restaurante é uma célula só, colada no caixa (e falta em 1 de 3); a fileira do "por
			// quilo", de 2 ou 3 na parede (as vizinhas emendam), onde a densidade e o caminho ainda deixam
			if (am == Ambiente.RESTAURANTE && s.c.tamanho() >= 12) {
				tres.corrida(Mobilia.BUFFET, 2 + tres.r.nextInt(2));
			}
		}
		// a maca de rodas (a recepção do hospital, os bombeiros): uma, solta ou num canto
		if (ONDE.get(Mobilia.MACA).contains(am) && s.c.tamanho() >= 10 && tres.r.nextDouble() < 0.38) {
			if (!tres.canto(Mobilia.MACA)) {
				tres.solto(Mobilia.MACA);
			}
		}
		// a TV de tubo no suporte, no alto da parede (o CIMA)
		if (ONDE.get(Mobilia.TV_NO_SUPORTE).contains(am) && s.c.tamanho() >= 8 && tres.r.nextDouble() < 0.38) {
			for (int k = s.c.tamanho() >= 40 ? 2 : 1; k > 0; k--) {
				s.naParedeDaParteTres(Mobilia.TV_NO_SUPORTE, tres, tres.r.nextDouble() < 0.85 ? 0 : 1);
			}
		}
	}

	/**
	 * As GÔNDOLAS e as PRATELEIRAS: em 'quebradas' dos cômodos, de 1 a 4 gôndolas com o andar caído (a variante 1, o de cima; 2, os dois em V;
	 * 3, o esqueleto) e as prateleiras caídas na frente delas; as outras com os últimos produtos ('ultimos': a variante 4 ou a 5, o último
	 * sozinho); a prateleira de parede com a tábua pendurada (12%) ou os últimos (25%); a de remédios com um andar caído (em 'quebradas' dos
	 * cômodos, de 1 a 3: o do meio, o de cima, os dois), com as tábuas caídas na frente.
	 */
	static void prateleiras(Interiores.Sala s, Interiores.Arranjo tres, double quebradas, double ultimos) {
		SplittableRandom r = tres.r;
		List<Integer> gondolas = new ArrayList<>();
		for (int i : s.onde(Mobilia.GONDOLA)) {
			if (s.a.estado[i] != Mobilia.Estado.TOMBADO) {
				gondolas.add(i);
			}
		}
		List<Integer> caidas = new ArrayList<>();
		if (!gondolas.isEmpty() && r.nextDouble() < quebradas) {
			for (int q = 1 + r.nextInt(Math.min(4, gondolas.size())); q > 0 && !gondolas.isEmpty(); q--) {
				int i = gondolas.remove(r.nextInt(gondolas.size()));
				double u = r.nextDouble();
				s.a.variante[i] = u < 0.5 ? 1 : u < 0.75 ? 2 : 3;
				caidas.add(i);
			}
		}
		for (int i : gondolas) {
			if (s.a.variante[i] == 0 && r.nextDouble() < ultimos) {
				s.a.variante[i] = r.nextDouble() < 0.7 ? 4 : 5;
			}
		}
		for (int i : s.onde(Mobilia.PRATELEIRA_DE_PAREDE)) {
			double u = r.nextDouble();
			s.a.variante[i] = u < 0.12 ? 1 : u < 0.37 ? 2 : 0;
		}
		List<Integer> remedios = s.onde(Mobilia.PRATELEIRA_DE_REMEDIOS);
		if (!remedios.isEmpty() && r.nextDouble() < quebradas) {
			for (int q = 1 + r.nextInt(Math.min(3, remedios.size())); q > 0 && !remedios.isEmpty(); q--) {
				int i = remedios.remove(r.nextInt(remedios.size()));
				s.a.variante[i] = 1 + r.nextInt(3);
				caidas.add(i);
			}
		}
		for (int i : caidas) {
			if (r.nextDouble() < CAIDAS_NA_FRENTE) {
				naFrente(s, tres, i, Mobilia.PRATELEIRAS_CAIDAS, r.nextInt(4));
			}
		}
	}

	/** O novo do chão na célula da frente do móvel da célula i (a gôndola é dos dois lados: a de trás, se a da frente não está livre). */
	static boolean naFrente(Interiores.Sala s, Interiores.Arranjo tres, int i, Mobilia m, int variante) {
		int f = s.a.rumo[i];
		int x = i % s.w;
		int z = i / s.w;
		for (int lado : new int[] {f, (f + 2) & 3}) {
			int nx = x + Comodos.DX[lado];
			int nz = z + Comodos.DZ[lado];
			if (tres.por(nx, nz, m, tres.r.nextInt(4))) {
				s.a.variante[nz * s.w + nx] = variante;
				return true;
			}
			if (s.a.ocupa[i] != Mobilia.GONDOLA) {
				break;
			}
		}
		return false;
	}

	/**
	 * Os CAIXAS ARROMBADOS: cada balcão com caixa em 'chance' (a variante 1, a gaveta puxada e vazia, 50%; 2, a gaveta caída, 30%; 3, a
	 * registradora arrancada, 20%) e cada caixa de mercado em 'chance' (a variante 1, a gaveta pendurada e a esteira cortada).
	 */
	static void caixas(Interiores.Sala s, Interiores.Arranjo tres, double chance) {
		SplittableRandom r = tres.r;
		for (int i : s.onde(Mobilia.BALCAO_COM_CAIXA)) {
			if (r.nextDouble() < chance) {
				double u = r.nextDouble();
				s.a.variante[i] = u < 0.5 ? 1 : u < 0.8 ? 2 : 3;
			}
		}
		for (int i : s.onde(Mobilia.CAIXA_DE_MERCADO)) {
			if (r.nextDouble() < chance) {
				s.a.variante[i] = 1;
			}
		}
	}

	/**
	 * Os PRODUTOS NO CHÃO: 'quantos' montes na frente das gôndolas e das prateleiras (ou soltos, se não há lugar), cada um num dos 5 desenhos
	 * (as latas, o pacote rasgado com o grão, as caixinhas, a mistura, o fardo); com 'fracao' maior que 0 (o saque), essa fração das células
	 * livres na frente delas.
	 */
	static void produtos(Interiores.Sala s, Interiores.Arranjo tres, int quantos, double fracao) {
		SplittableRandom r = tres.r;
		List<Integer> frentes = new ArrayList<>();
		for (int i : s.c.celulas) {
			Mobilia m = s.emprestada[i] ? null : s.a.ocupa[i];
			if (m == Mobilia.GONDOLA || m == Mobilia.PRATELEIRA_DE_PAREDE || m == Mobilia.PRATELEIRA_PORTA_PALLET || m == Mobilia.GELADEIRA_DE_BEBIDAS) {
				frentes.add(i);
			}
		}
		if (fracao > 0) {
			for (int i : frentes) {
				if (r.nextDouble() < fracao) {
					naFrente(s, tres, i, Mobilia.PRODUTOS_NO_CHAO, desenhoDosProdutos(r));
				}
			}
			return;
		}
		for (int t = 0; t < quantos * 3 && quantos > 0; t++) {
			if (!frentes.isEmpty() ? naFrente(s, tres, frentes.get(r.nextInt(frentes.size())), Mobilia.PRODUTOS_NO_CHAO, desenhoDosProdutos(r))
					: soltoComVariante(s, tres, Mobilia.PRODUTOS_NO_CHAO, desenhoDosProdutos(r))) {
				quantos--;
			}
		}
	}

	private static int desenhoDosProdutos(SplittableRandom r) {
		double u = r.nextDouble();
		return u < 0.3 ? 0 : u < 0.5 ? 1 : u < 0.7 ? 2 : u < 0.9 ? 3 : 4;
	}

	/** Solto numa célula livre, com a variante dada. */
	static boolean soltoComVariante(Interiores.Sala s, Interiores.Arranjo tres, Mobilia m, int variante) {
		for (int t = 0; t < 10; t++) {
			int i = s.c.celulas[tres.r.nextInt(s.c.celulas.length)];
			if (tres.por(i % s.w, i / s.w, m, tres.r.nextInt(4))) {
				s.a.variante[i] = variante;
				return true;
			}
		}
		return false;
	}

	// ----------------------------------------------------------------------------------------------------------------- as cenas

	/**
	 * O MERCADO SAQUEADO (a cena rara: 3% dos mercados, uma por prédio): o saque leve (o fundo, as geladeiras e os caixas) ou o pesado (o
	 * salão inteiro: 55%); as geladeiras abertas, as gôndolas quebradas (65% no pesado, 35% no leve) e, em 30%, o dominó (três gôndolas
	 * vizinhas tombadas no mesmo rumo); as prateleiras caídas na frente das quebradas, os caixas arrombados (75%), os produtos no chão na
	 * frente das prateleiras (40% no pesado, 15% no leve), os carrinhos tombados.
	 */
	static void mercadoSaqueado(Interiores.Sala s, Interiores.Arranjo tres) {
		SplittableRandom r = tres.r;
		boolean pesado = r.nextDouble() < 0.55;
		for (int i : s.c.celulas) {
			Mobilia m = s.emprestada[i] ? null : s.a.ocupa[i];
			if (m == null) {
				continue;
			}
			if (m.abre() && s.a.estado[i] != Mobilia.Estado.TOMBADO && r.nextDouble() < 0.8) {
				s.a.estado[i] = Mobilia.Estado.ABERTO;
			} else if ((m == Mobilia.CARRINHO_DE_COMPRAS || m == Mobilia.ENGRADADOS || m == Mobilia.BANQUINHO) && r.nextDouble() < 0.6) {
				s.a.estado[i] = Mobilia.Estado.TOMBADO;
			}
		}
		if (r.nextDouble() < 0.3) {
			domino(s, r);
		}
		prateleiras(s, tres, 1.0, 0.6);
		for (int i : s.onde(Mobilia.GONDOLA)) {
			if (s.a.estado[i] != Mobilia.Estado.TOMBADO && s.a.variante[i] == 0 && r.nextDouble() < (pesado ? 0.65 : 0.35)) {
				s.a.variante[i] = 1 + r.nextInt(3);
				if (r.nextDouble() < CAIDAS_NA_FRENTE) {
					naFrente(s, tres, i, Mobilia.PRATELEIRAS_CAIDAS, r.nextInt(4));
				}
			}
		}
		caixas(s, tres, 0.75);
		produtos(s, tres, 0, pesado ? 0.4 : 0.15);
	}

	/** O DOMINÓ: três gôndolas vizinhas (lado a lado ou uma atrás da outra) no mesmo rumo, tombadas para o mesmo lado. */
	private static void domino(Interiores.Sala s, SplittableRandom r) {
		List<Integer> gondolas = s.onde(Mobilia.GONDOLA);
		java.util.Collections.shuffle(gondolas, new java.util.Random(r.nextLong()));
		for (int i : gondolas) {
			int f = s.a.rumo[i];
			for (int eixo : new int[] {(f + 1) & 3, f}) {
				int[] tres = {i, i + Comodos.DX[eixo] + Comodos.DZ[eixo] * s.w, i + 2 * (Comodos.DX[eixo] + Comodos.DZ[eixo] * s.w)};
				boolean serve = true;
				for (int k = 1; k < 3 && serve; k++) {
					int x = i % s.w + k * Comodos.DX[eixo];
					int z = i / s.w + k * Comodos.DZ[eixo];
					serve = s.c.contem(x, z) && s.de(z * s.w + x, Mobilia.GONDOLA) && (s.a.rumo[z * s.w + x] & 1) == (f & 1);
				}
				if (serve) {
					for (int j : tres) {
						s.a.estado[j] = Mobilia.Estado.TOMBADO;
						s.a.rumo[j] = f;
						s.a.variante[j] = 0;
					}
					return;
				}
			}
		}
	}

	/**
	 * A ÚLTIMA RODADA (a cena rara: 5% dos bares, uma por prédio): as garrafas e os copos em todas as mesas de bar (a variante 1 de hoje; as
	 * mesas de pé), as cadeiras e as banquetas tombadas (60%), os cacos de garrafa em 25% do chão livre.
	 */
	static void ultimaRodada(Interiores.Sala s, Interiores.Arranjo tres) {
		SplittableRandom r = tres.r;
		for (int i : s.c.celulas) {
			Mobilia m = s.emprestada[i] ? null : s.a.ocupa[i];
			if (m == Mobilia.MESA_DE_BAR) {
				s.a.variante[i] = 1;
				if (s.a.estado[i] == Mobilia.Estado.TOMBADO) {
					s.a.estado[i] = Mobilia.Estado.GASTO;
				}
			} else if ((m == Mobilia.CADEIRA_DE_PLASTICO || m == Mobilia.BANQUINHO) && r.nextDouble() < 0.6) {
				s.a.estado[i] = Mobilia.Estado.TOMBADO;
			}
		}
		for (int i : s.c.celulas) {
			if (tres.livre(i % s.w, i / s.w) && r.nextDouble() < 0.25) {
				tres.por(i % s.w, i / s.w, Mobilia.GARRAFAS_QUEBRADAS, r.nextInt(4));
			}
		}
	}

	/**
	 * As mesas da ÚLTIMA RODADA de pé, depois dos estados da parte 3 (a revisão da 1D, 18/10/2026): o desenho do quebrado (a mesa manca) vale em
	 * toda variante e não tem as garrafas; na cena, todas as mesas ficam com elas (a manca e a tombada voltam ao gasto).
	 */
	static void mesasDePe(Interiores.Sala s) {
		for (int i : s.onde(Mobilia.MESA_DE_BAR)) {
			if (s.a.estado[i] == Mobilia.Estado.QUEBRADO || s.a.estado[i] == Mobilia.Estado.TOMBADO) {
				s.a.estado[i] = Mobilia.Estado.GASTO;
			}
		}
	}
}
