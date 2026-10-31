package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A REDE ELÉTRICA DA RODOVIA (a atualização de variação, a frente 1E, 17/10/2026; o pedido do dono, o item 3: "postes de iluminação nas
 * rodovias, de metal nas grandes cidades e de madeira nas pequenas, com fiação visível, e desgaste (caídos, tortos, quebrados, fios no chão,
 * alguns sem fiação)"; o plano da variação, §5.4 A), pela conta pura do trecho: cada rodovia em PEDAÇOS, cada um com o seu REGIME e o seu
 * lado (um lado só por pedaço: o fio visível pede os postes seguidos do mesmo lado; o padrão da pergunta 8 do plano):
 * <ul>
 * <li>ILUMINADA: o poste de metal de hoje (com o braço e a luminária apagada) e o isolador no alto, os 2 fios; da metrópole (o centro, a
 * ponta do trecho) até o raio + 500 a 1.400 dela;</li>
 * <li>MADEIRA: o poste de madeira tratada de 7 ou 8, a cruzeta de 3 blocos com os 3 isoladores, os 3 ou 4 fios; da vila até o raio + 200 a
 * 700 dela, e em 45% dos pedaços do meio;</li>
 * <li>MADEIRA_SEM_FIO: a mesma madeira, sem os fios (o furto de cabo); 15% do meio;</li>
 * <li>VAZIA: nenhum poste; 40% do meio.</li>
 * </ul>
 * O meio (entre as zonas das pontas) em pedaços de 400 a 1.200 (o último engole o resto curto). Os postes ficam nas estações de hoje (o
 * passo de 36, o dado 31 de cada um: o regime só muda os cortes; a madeira usa só as estações pares, o passo de 72). A SEQUÊNCIA DERRUBADA:
 * em 1 de cada 12 pedaços de madeira com fio, de 3 a 7 postes seguidos no chão, com os fios na pista. As ruas e as avenidas não mudam (o
 * PostesDeLuz nem pergunta aqui).
 * <p>
 * A REGRA DE ANTES (naRegraDeAntes, só as provas das digitais: o plano §10, "com a regra velha dos postes, as digitais velhas"): o trecho
 * inteiro num pedaço só, ANTIGA, e o PostesDeLuz faz a conta de antes (o lado alternado, o passo de 36, os cortes de antes, o metal sem o
 * isolador). Um ThreadLocal: só a linha que pediu a prova a vê.
 * <p>
 * Os sorteios: o Desgaste.dado (o Povoados.dado) com a semente do trecho, nos canais 2000 a 2019 (o plano §9.4; CANAIS).
 */
public final class RedeDaRodovia {
	/** O regime de um pedaço da rodovia. ANTIGA é a regra de antes (só nas provas: naRegraDeAntes). */
	public enum Regime { ILUMINADA, MADEIRA, MADEIRA_SEM_FIO, VAZIA, ANTIGA }

	/**
	 * Um pedaço do trecho: de s0 a s1 (a estação), o regime, o lado dos postes (+1 ou −1, o da normal), quantos fios (2 no metal, 3 ou 4 na
	 * madeira com fio, 0 sem) e a sequência derrubada (de derrubada0 a derrubada1; sem ela, os dois −1).
	 */
	public record Pedaco(double s0, double s1, Regime regime, int lado, int fios, double derrubada0, double derrubada1) {
		/** A estação s está no pedaço ([s0, s1))? */
		public boolean tem(double s) {
			return s >= this.s0 && s < this.s1;
		}

		/** A estação s está na sequência derrubada? */
		public boolean derrubado(double s) {
			return this.derrubada0 >= 0 && s >= this.derrubada0 && s <= this.derrubada1;
		}

		/** O pedaço leva fio (a rede viva antes)? */
		public boolean comFio() {
			return this.fios > 0;
		}
	}

	/** A chance de cada regime nos pedaços do meio: a madeira com fio, a madeira sem fio e o vazio (o resto). ⚑ O plano §5.4 A. */
	static final double MEIO_MADEIRA = 0.45;
	static final double MEIO_SEM_FIO = 0.15;
	/** O comprimento dos pedaços do meio (de PEDACO_MENOR a PEDACO_MENOR + PEDACO_MAIS). */
	static final double PEDACO_MENOR = 400;
	static final double PEDACO_MAIS = 800;
	/**
	 * A zona da metrópole (do raio: + 500 a 1.400) e a da vila (+ 200 a 700: o plano dizia 300 a 900; calibrada pela cobertura de 85 a 88% da
	 * rodovia com poste, medida no RedeDaRodoviaTest em 17/10/2026: com 300 a 900, 89,8%).
	 */
	static final double METAL_MENOR = 500;
	static final double METAL_MAIS = 900;
	static final double MADEIRA_MENOR = 200;
	static final double MADEIRA_MAIS = 500;
	/** A sequência derrubada: 1 em 12 pedaços de madeira com fio, de 3 a 7 postes. */
	static final double CHANCE_DERRUBADA = 1.0 / 12;
	/** A chance de a madeira com fio ter o neutro (o 4º fio, 1 abaixo da cruzeta). */
	static final double CHANCE_NEUTRO = 0.5;

	/** Os canais (o Desgaste.dado com a semente do trecho; o plano §9.4: 2000 a 2019). */
	static final long C_PONTA_A = 2000;
	static final long C_PONTA_B = 2001;
	static final long C_PEDACO = 2002;
	static final long C_REGIME = 2003;
	static final long C_LADO = 2004;
	static final long C_DERRUBADA = 2005;
	static final long C_DERRUBADA_ONDE = 2006;
	static final long C_DERRUBADA_QUANTOS = 2007;
	public static final long C_ALTURA = 2008;
	public static final long C_VAO = 2009;
	public static final long C_FIO_PARTIDO = 2010;
	public static final long C_FLECHA = 2011;
	public static final long C_INCLINADO = 2012;
	static final long C_NEUTRO = 2013;
	/** O transformador de poste (a decoração parte 3, a frente 3O, 31/10/2026): se o poste tem, o estado e o lado dele. */
	public static final long C_TRANSFORMADOR = 2014;
	public static final long C_TRANSFORMADOR_ESTADO = 2015;
	public static final long C_TRANSFORMADOR_LADO = 2016;
	/** Todos os canais da rede (o RedeDaRodoviaTest confere: nenhum se repete, nenhum é de outra tabela). */
	public static final long[] CANAIS = {C_PONTA_A, C_PONTA_B, C_PEDACO, C_REGIME, C_LADO, C_DERRUBADA, C_DERRUBADA_ONDE, C_DERRUBADA_QUANTOS, C_ALTURA,
			C_VAO, C_FIO_PARTIDO, C_FLECHA, C_INCLINADO, C_NEUTRO, C_TRANSFORMADOR, C_TRANSFORMADOR_ESTADO, C_TRANSFORMADOR_LADO};

	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RedeDaRodovia() {
	}

	/**
	 * Faz a conta com a REGRA DE ANTES (a prova das digitais: os postes de antes, sem a rede) nesta linha, e volta à de hoje no fim. Quem
	 * chama esquece os guardados que dependem dos postes (a Frota guarda os carros por trecho) antes e depois.
	 */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** A conta está na regra de antes (naRegraDeAntes)? */
	public static boolean naRegraDeAntes() {
		return ANTES.get();
	}

	/** O regime da zona da ponta do trecho: metal na metrópole, madeira na vila. */
	static Regime regimeDaPonta(Povoado p) {
		return p.tipo() == Povoados.Tipo.METROPOLE ? Regime.ILUMINADA : Regime.MADEIRA;
	}

	/** Até onde vai a zona da ponta (do centro do povoado, ao longo do trecho): o raio + a folga sorteada; 0 se a ponta não é cidade. */
	static double zona(Povoado p, double u) {
		return switch (p.tipo()) {
			case METROPOLE -> p.raio() + METAL_MENOR + METAL_MAIS * u;
			case VILA -> p.raio() + MADEIRA_MENOR + MADEIRA_MAIS * u;
			default -> 0;
		};
	}

	/** Os pedaços do trecho (uma rodovia), de 0 ao comprimento, na ordem. Na regra de antes, um pedaço só, ANTIGA. */
	public static List<Pedaco> pedacos(Trecho t, Desgaste d) {
		double l = t.comprimento();
		if (ANTES.get() || t.rua() || t.ferrovia()) {
			return List.of(new Pedaco(0, l, Regime.ANTIGA, 0, 0, -1, -1));
		}
		long s = t.semente();
		double za = zona(t.a(), d.dado(s, 0, C_PONTA_A));
		double zb = zona(t.b(), d.dado(s, 0, C_PONTA_B));
		Regime ra = za > 0 ? regimeDaPonta(t.a()) : null;
		Regime rb = zb > 0 ? regimeDaPonta(t.b()) : null;
		List<double[]> cortes = new ArrayList<>();
		List<Regime> regimes = new ArrayList<>();
		if (za + zb >= l && ra != null && rb != null) {
			// as zonas das pontas se encontram: o mesmo regime vira um pedaço só; senão, a divisa na proporção das zonas
			if (ra == rb) {
				cortes.add(new double[] {0, l});
				regimes.add(ra);
			} else {
				double m = l * za / (za + zb);
				cortes.add(new double[] {0, m});
				regimes.add(ra);
				cortes.add(new double[] {m, l});
				regimes.add(rb);
			}
		} else {
			double inicio = ra != null ? Math.min(za, l) : 0;
			double fim = rb != null ? Math.max(inicio, l - zb) : l;
			if (ra != null) {
				cortes.add(new double[] {0, inicio});
				regimes.add(ra);
			}
			double s0 = inicio;
			for (int i = 1; s0 < fim - 1e-9; i++) {
				double s1 = s0 + PEDACO_MENOR + PEDACO_MAIS * d.dado(s, i, C_PEDACO);
				if (s1 > fim - PEDACO_MENOR) {
					s1 = fim;
				}
				double u = d.dado(s, i, C_REGIME);
				cortes.add(new double[] {s0, s1});
				regimes.add(u < MEIO_MADEIRA ? Regime.MADEIRA : u < MEIO_MADEIRA + MEIO_SEM_FIO ? Regime.MADEIRA_SEM_FIO : Regime.VAZIA);
				s0 = s1;
			}
			if (rb != null) {
				cortes.add(new double[] {fim, l});
				regimes.add(rb);
			}
		}
		List<Pedaco> pedacos = new ArrayList<>();
		for (int i = 0; i < cortes.size(); i++) {
			double[] c = cortes.get(i);
			Regime r = regimes.get(i);
			int lado = d.dado(s, i, C_LADO) < 0.5 ? 1 : -1;
			int fios = switch (r) {
				case ILUMINADA -> 2;
				case MADEIRA -> d.dado(s, i, C_NEUTRO) < CHANCE_NEUTRO ? 4 : 3;
				default -> 0;
			};
			double d0 = -1;
			double d1 = -1;
			if (r == Regime.MADEIRA && d.dado(s, i, C_DERRUBADA) < CHANCE_DERRUBADA) {
				// de 3 a 7 postes de madeira seguidos (o passo de 72), num lugar sorteado dentro do pedaço
				int quantos = 3 + (int) (5 * d.dado(s, i, C_DERRUBADA_QUANTOS));
				double comprimento = (quantos - 1) * 2 * Estrada.ESPACO_POSTE;
				double folga = c[1] - c[0] - comprimento - 2 * Estrada.ESPACO_POSTE;
				if (folga > 0) {
					d0 = c[0] + Estrada.ESPACO_POSTE + folga * d.dado(s, i, C_DERRUBADA_ONDE);
					d1 = d0 + comprimento + Estrada.ESPACO_POSTE;
				}
			}
			pedacos.add(new Pedaco(c[0], c[1], r, lado, fios, d0, d1));
		}
		return pedacos;
	}

	/** O pedaço da estação s (o último, se s passa do fim). */
	public static Pedaco em(List<Pedaco> pedacos, double s) {
		for (Pedaco p : pedacos) {
			if (p.tem(s)) {
				return p;
			}
		}
		return pedacos.get(pedacos.size() - 1);
	}

	/**
	 * O poste da conta que o MUNDO não tem (o plano da variação §5.4, as provas do RedeDaRodoviaTest): a pegada dele (o pé, a cruzeta e o
	 * caído) encosta num BLOQUEIO MILITAR (a caixa dele: as peças, o acampamento e os veículos) ou no alcance de um SÍTIO (o núcleo e o
	 * acesso até a beira da rodovia: o distrito industrial, a base, o presídio, o aterro sanitário e a subestação). A Estrada não o põe, e o
	 * vão para ele termina no vizinho (FichaDosFios: o 'apagado'). Na regra de antes, nenhum (a conta de antes não lia os sítios).
	 */
	public static boolean apagaNoMundo(Rodovias r, PostesDeLuz.Poste p) {
		if (ANTES.get() || p.feitio() == PostesDeLuz.Feitio.SIMPLES) {
			return false;
		}
		int folga = p.estado() == PostesDeLuz.Estado.CAIDO ? PostesDeLuz.CAIDO_DE_MADEIRA + 1 : 1;
		int x0 = p.x() - folga;
		int z0 = p.z() - folga;
		int x1 = p.x() + folga;
		int z1 = p.z() + folga;
		for (com.devilsden.ruinas.militar.BloqueiosMilitares.Bloqueio b : com.devilsden.ruinas.militar.BasesDoMundo.de(r).bloqueiosPerto(x0, z0, x1, z1, 0)) {
			int[] c = b.caixa();
			if (c[0] <= x1 && c[2] >= x0 && c[1] <= z1 && c[3] >= z0) {
				return true;
			}
		}
		return com.devilsden.ruinas.industria.IndustriasDoMundo.de(r, r.vulcoes()).reservado(x0, z0, x1, z1)
				|| com.devilsden.ruinas.militar.BasesDoMundo.de(r).reservado(x0, z0, x1, z1) || r.presidios().reservado(x0, z0, x1, z1)
				|| com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo.de(r).ocupa(x0, z0, x1, z1)
				|| com.devilsden.ruinas.energia.SubestacoesDoMundo.de(r).ocupa(x0, z0, x1, z1);
	}

	// ============================================================================================ o transformador de poste (a 3O)
	/** O estado do transformador de poste: no poste inteiro, estourado (o queimado estático), caído amassado, caído e saqueado, pendurado. */
	public enum Transformador { NO_POSTE, ESTOURADO, CAIDO, SAQUEADO, PENDURADO }

	/** A chance de um poste de madeira da zona da vila ter o transformador (a ficha: 1 a cada 6 a 10 postes, nunca em dois seguidos). */
	public static final double CHANCE_DO_TRANSFORMADOR = 0.13;

	/**
	 * O TRANSFORMADOR DE POSTE do poste p (a decoração parte 3, a frente 3O, 31/10/2026; a ficha LA 8; proposta do agente), pela conta do
	 * trecho, no sorteio PRÓPRIO do poste (os canais 2014 a 2016: o dado 31 dele não anda): só na madeira com fio da zona de uma vila (o
	 * pedaço da ponta), nunca em dois postes de madeira seguidos; no poste inteiro, o de pé (85%) ou o estourado (15%); no inclinado, o
	 * pendurado; no caído (e na sequência derrubada), o caído amassado (60%) ou o saqueado (40%); nos outros, nenhum. Null: sem transformador
	 * (e sempre na regra de antes da rede ou da 3O).
	 */
	public static Transformador transformador(Trecho t, Desgaste d, List<Pedaco> pedacos, PostesDeLuz.Poste p) {
		if (ANTES.get() || !com.devilsden.ruinas.industria.RegraDa3O.ativa() || p.feitio() != PostesDeLuz.Feitio.MADEIRA || t.rua() || t.ferrovia()) {
			return null;
		}
		Pedaco pe = em(pedacos, p.estacao());
		if (pe.regime() != Regime.MADEIRA || !daVila(t, pe) || !sorteado(t, d, p.k()) || sorteado(t, d, p.k() - 2)) {
			return null;
		}
		double u = d.dado(t.semente(), p.k(), C_TRANSFORMADOR_ESTADO);
		return switch (p.estado()) {
			case INTEIRO -> u < 0.15 ? Transformador.ESTOURADO : Transformador.NO_POSTE;
			case INCLINADO -> Transformador.PENDURADO;
			case CAIDO -> u < 0.4 ? Transformador.SAQUEADO : Transformador.CAIDO;
			default -> null;
		};
	}

	/** O poste k foi sorteado para o transformador (antes da regra dos dois seguidos)? */
	static boolean sorteado(Trecho t, Desgaste d, long k) {
		return d.dado(t.semente(), k, C_TRANSFORMADOR) < CHANCE_DO_TRANSFORMADOR;
	}

	/** O pedaço é a zona de uma vila (o da ponta a ou o da ponta b, quando ela é vila)? */
	static boolean daVila(Trecho t, Pedaco pe) {
		return pe.s0() <= 1e-9 && t.a().tipo() == Povoados.Tipo.VILA || pe.s1() >= t.comprimento() - 1e-6 && t.b().tipo() == Povoados.Tipo.VILA;
	}

	/** O regime da estação s do trecho (a rodovia; a rua e a avenida são ANTIGA). */
	public static Regime regime(Trecho t, Desgaste d, double s) {
		return em(pedacos(t, d), s).regime();
	}
}
