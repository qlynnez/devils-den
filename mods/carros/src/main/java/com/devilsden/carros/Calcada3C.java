package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.cidade.PontosDeColeta;
import com.devilsden.ruinas.estrada.PostesDeLuz;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A CALÇADA DA FRENTE 3C (a decoração parte 3, a onda 3, 31/10/2026): a CARROÇA DE CATADOR (a linha carroca_de_catador, RU 13) e a BICICLETA NO
 * POSTE (a bicicleta_estados_novos, RU 17: a presa, com o cadeado, quase sempre depenada; a encostada, inteira), sorteadas uma vez por rua (o
 * sal de cada uma), depois dos de antes: cada uma confere a Frota da rua, os veículos da calçada e os da parte 3 (NaCalcada.daParte3), e passa
 * pelas travas da calçada (o NaCalcada: a calçada da própria rua, a laje, o mobiliário, a esquina, o monte, a mesma altura).
 * <ul>
 * <li>a CARROÇA: nas ruas da vila e da metrópole, metade junto de uma CAÇAMBA do PontosDeColeta (a 14% delas) e o resto solta (uma a cada ~4,5
 * km de calçada); descansando nos varais (a base 9: a caixa girada até as pontas no chão), nivelada num caixote, TOMBADA (de lado: a carga
 * espalhada é a mancha do lixo de verdade, que a decoração enche) ou SEM UMA RODA; as 3 cores; a carga cheia, pela metade, só o bag, vazia,
 * a de sucata e a de garrafas;</li>
 * <li>a BICICLETA no POSTE DE LUZ inteiro (4,5% deles na metrópole, 3% na vila), com a roda da frente encostada nele: a PRESA (o cadeado em U
 * ou o cabo; 70% depenadas: sem a roda da frente, sem as duas, sem o selim, sem o guidão, a corrente caída; a roda solta e o selim no chão do
 * lado, os miúdos) e a ENCOSTADA (inteira).</li>
 * </ul>
 */
public final class Calcada3C {
	public static final long SAL_DA_CARROCA = 0xCA77_0072L;
	public static final long SAL_DA_BICICLETA = 0xCA77_0077L;
	/** As carroças soltas (por bloco de rua, os dois lados). */
	static final double CARROCAS_POR_BLOCO = 1 / 1200.0;
	/** A carroça junto de uma caçamba. */
	static final double CARROCA_NA_CACAMBA = 0.3;
	static final double BICICLETA_NO_POSTE_METROPOLE = 0.045;
	static final double BICICLETA_NO_POSTE_VILA = 0.03;
	private static final int[] CORES_DA_CARROCA = {0x3A6C9C, 0x4E7A44, 0x9A3A30};
	private static final int MADEIRA = 0x8A6A44;

	/** Uma coisa da calçada da 3C: o veículo, a pose, a cena, a mancha (a carroça tombada) e os miúdos. */
	public record Item(Carro carro, Mecanismo mecanismo, String cena, Carga.Mancha mancha, List<Miudos2C.Miudo> miudos) {
	}

	private static final Map<Long, List<Item>> GUARDADOS = new ConcurrentHashMap<>();

	private Calcada3C() {
	}

	static void esquecer() {
		GUARDADOS.clear();
	}

	/** As coisas da 3C na calçada da rua 't', sorteadas uma vez e guardadas. */
	public static List<Item> daRua(Rodovias rodovias, Trecho t) {
		if (!t.rua() || !RegraDa3C.ativa()) {
			return List.of();
		}
		if (GUARDADOS.size() > 8192) {
			GUARDADOS.clear();
		}
		List<Item> l = GUARDADOS.get(t.semente());
		if (l != null) {
			return l;
		}
		List<Item> novos = sortear(rodovias, t);
		List<Item> antes = GUARDADOS.putIfAbsent(t.semente(), novos);
		return antes != null ? antes : novos;
	}

	/** As coisas da 3C das ruas que encostam no retângulo (o meio no retângulo alargado). */
	public static List<Item> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Item> l = new ArrayList<>();
		if (!RegraDa3C.ativa()) {
			return l;
		}
		int a = TipoDeCarro.ALCANCE_DA_RUA + 2;
		for (Trecho t : rodovias.trechosPerto(x0 - a, z0 - a, x1 + a, z1 + a)) {
			for (Item i : daRua(rodovias, t)) {
				Carro c = i.carro();
				if (c.x() >= x0 - a && c.x() <= x1 + 1 + a && c.z() >= z0 - a && c.z() <= z1 + 1 + a) {
					l.add(i);
				}
			}
		}
		return l;
	}

	/**
	 * As carroças da rua 't' que ficaram DESCANSANDO NA RESERVA (a tombada e a sem roda que não cabem no lugar da de pé; descansandoNaReserva):
	 * a mesma conta do sortear, sem guardar (a busca do /dd veiculos3c, carroca_na_reserva, e as provas; a autoauditoria final, a volta do
	 * integrador, 13/11/2026). Os mesmos itens que o daRua dá.
	 */
	public static List<Item> naReserva(Rodovias rodovias, Trecho t) {
		if (!t.rua() || !RegraDa3C.ativa()) {
			return List.of();
		}
		List<Item> reserva = new ArrayList<>();
		sortear(rodovias, t, reserva);
		return reserva;
	}

	private static List<Item> sortear(Rodovias rodovias, Trecho t) {
		return sortear(rodovias, t, null);
	}

	/** O sorteio da rua; 'reserva' (as provas e a busca; null no mundo) recebe as carroças que ficaram descansando na reserva. */
	private static List<Item> sortear(Rodovias rodovias, Trecho t, List<Item> reserva) {
		NaCalcada.Bairro b = NaCalcada.bairro(rodovias, t);
		if (b == null) {
			return List.of();
		}
		List<Carro> outros = new ArrayList<>(Frota.daEstrada(rodovias, t));
		outros.addAll(NaCalcada.daParte3(rodovias, t));
		List<Item> itens = new ArrayList<>();
		// a carroça: junto das caçambas da rua e solta
		SplittableRandom r = new SplittableRandom(Povoados.mistura(t.semente() ^ SAL_DA_CARROCA));
		List<double[]> lugares = new ArrayList<>();
		double[] ca = {Math.min(t.a().x(), t.b().x()) - 8, Math.min(t.a().z(), t.b().z()) - 8, Math.max(t.a().x(), t.b().x()) + 8,
				Math.max(t.a().z(), t.b().z()) + 8};
		for (PontosDeColeta.Ponto q : PontosDeColeta.perto(rodovias, (int) ca[0], (int) ca[1], (int) ca[2], (int) ca[3])) {
			if (q.tipo() != PontosDeColeta.Tipo.CACAMBA) {
				continue;
			}
			Povoados.Posicao pos = Povoados.posicao(t, q.x() + 0.5, q.z() + 0.5);
			SplittableRandom rq = new SplittableRandom(Povoados.mistura(((long) q.x() << 32) ^ (q.z() & 0xFFFFFFFFL) ^ SAL_DA_CARROCA));
			if (pos == null || Math.abs(pos.lado()) > 9 || rq.nextDouble() >= CARROCA_NA_CACAMBA) {
				continue;
			}
			lugares.add(new double[] {pos.estacao() + (rq.nextBoolean() ? 2.5 : -2.5), pos.lado() >= 0 ? 1 : -1});
		}
		int n = NaCalcada.poisson(r, t.comprimento() * CARROCAS_POR_BLOCO);
		for (int i = 0; i < n; i++) {
			lugares.add(new double[] {r.nextDouble() * t.comprimento(), r.nextBoolean() ? 1 : -1});
		}
		for (double[] l : lugares) {
			SplittableRandom q = new SplittableRandom(r.nextLong());
			Object[] molde = carroca(q);
			Carro m0 = (Carro) molde[0];
			String cena = (String) molde[2];
			Mecanismo mecanismo = (Mecanismo) molde[1];
			int sentido = q.nextBoolean() ? 1 : -1;
			double giro = (q.nextDouble() * 2 - 1) * 12;
			double meio = q.nextDouble();
			// O LUGAR SE ACHA COM A CARROÇA DE PÉ e a cena entra depois, no mesmo lugar (31/10/2026): a de pé é a mais larga na calçada, e a
			// tombada, deitada, cabe onde ela cabe. Antes, cada cena procurava o lugar com a pose dela: a de pé era recusada em ~7 de 10 lugares e
			// a tombada saía em 40% das carroças (o Frente3CTest). A que não cabe no lugar da de pé fica descansando nos varais
			Carro dePe = m0.rolagem() == 0 ? m0 : m0.comGiro(m0.rumo(), m0.inclinacao(), 0);
			Carro c = NaCalcada.naCalcadaDaParte3(rodovias, t, b, l[0], (int) l[1], sentido, giro, meio, dePe, outros);
			if (c == null) {
				continue;
			}
			boolean naReserva = false;
			if (m0.rolagem() != 0) {
				Carro naCena = NaCalcada.naCalcadaDaParte3(rodovias, t, b, l[0], (int) l[1], sentido, giro, meio, m0, outros);
				if (naCena != null) {
					c = naCena;
				} else {
					cena = "descansando";
					mecanismo = descansandoNaReserva();
					naReserva = true;
				}
			}
			outros.add(c);
			Carga.Mancha mancha = cena.equals("tombada") ? new Carga.Mancha(c.x(), c.z(), 1.8 + 0.8 * q.nextDouble(), Carga.Tipo.LIXO, q.nextLong(),
					List.of()) : null;
			Item item = new Item(c, mecanismo, cena, mancha, List.of());
			itens.add(item);
			if (naReserva && reserva != null) {
				reserva.add(item);
			}
		}
		// a bicicleta no poste
		SplittableRandom rb = new SplittableRandom(Povoados.mistura(t.semente() ^ SAL_DA_BICICLETA));
		double chance = b.metropole() ? BICICLETA_NO_POSTE_METROPOLE : BICICLETA_NO_POSTE_VILA;
		for (PostesDeLuz.Poste p : PostesDeLuz.doTrecho(t, rodovias.desgaste())) {
			SplittableRandom q = new SplittableRandom(rb.nextLong());
			if (p.estado() != PostesDeLuz.Estado.INTEIRO || q.nextDouble() >= chance) {
				continue;
			}
			Object[] molde = bicicleta(q, b.metropole());
			Carro c = NaCalcada.aoPoste(rodovias, t, b, p, (Carro) molde[0], outros);
			if (c == null) {
				continue;
			}
			outros.add(c);
			Mecanismo m = (Mecanismo) molde[1];
			List<Miudos2C.Miudo> miudos = new ArrayList<>();
			// a roda e o selim que sobraram, no chão do lado (a metade das depenadas)
			if (m.base9().faltando() != 0 && q.nextDouble() < 0.5) {
				double[] o = Postura.matriz(c).noMundo(0.9, 0, 0);
				int y = (int) Math.floor(c.chao() + 0.01);
				int forma = m.base9().falta(2) && q.nextBoolean() ? 2 : q.nextDouble() < 0.3 ? 1 : 0;
				miudos.add(new Miudos2C.Miudo((int) Math.floor(c.x() + o[0]), y, (int) Math.floor(c.z() + o[2]), Miudos2C.Coisa.PECA_DE_BICICLETA, forma,
						q.nextInt(4), q.nextInt(4)));
			}
			itens.add(new Item(c, m, (String) molde[2], null, miudos));
		}
		return List.copyOf(itens);
	}

	/**
	 * A junta da caixa da carroça DESCANSANDO (graus; a frente desce até a pega encostar no chão, com as duas rodas no chão): a conta do .bbmodel
	 * no espaço do jogo (o AutoauditoriaCarrosTest acha -18,148 e confere a pega a até 0,05 px do chão; a autoauditoria final, 13/11/2026).
	 */
	public static final float JUNTA_DESCANSANDO = -18.14F;

	/**
	 * A pose da carroça que fica DESCANSANDO NA RESERVA (a tombada e a sem roda que não cabem no lugar da de pé: de pé, com as duas rodas).
	 * ⛑ 13/11/2026 (a autoauditoria final da decoração parte 3, o item B.3, a volta do integrador): a junta era -14, com a pega 1,8 px no ar;
	 * agora a JUNTA_DESCANSANDO, a pega no chão (nada se sorteia aqui: nada mais anda). Na regra de antes da autoauditoria, a de -14.
	 */
	static Mecanismo descansandoNaReserva() {
		return Mecanismo.daBase9(new Mecanismo.Base9(0, RegraDaAutoauditoria.ativa() ? JUNTA_DESCANSANDO : -14, 0, 0, 0, 0, 0, 0));
	}

	/** A carroça (o molde: o lugar é da calçada): {o Carro, o Mecanismo, a cena}. */
	static Object[] carroca(SplittableRandom q) {
		TipoDeCarro t = TipoDeCarro.CARROCA_DE_CATADOR;
		Frota.Sorteio so = Frota.sorteio(q, 0, false);
		double u = q.nextDouble();
		String cena = u < 0.55 ? "descansando" : u < 0.77 ? "nivelada" : u < 0.92 ? "tombada" : "sem_roda";
		double c = q.nextDouble();
		int extras = c < 0.3 ? t.bit("bag") | t.bit("papelao") | (q.nextBoolean() ? t.bit("latinhas") : 0)
				: c < 0.5 ? t.bit("bag") | t.bit("latinhas") : c < 0.68 ? t.bit("bag") : c < 0.8 ? t.bit("sucata") : c < 0.9 ? t.bit("garrafas") : 0;
		if (extras != 0 && q.nextDouble() < 0.15) {
			extras |= t.bit("cadeira");
		}
		if (cena.equals("nivelada")) {
			extras |= t.bit("caixote");
		}
		float rolagem = cena.equals("tombada") ? (q.nextBoolean() ? 90 : -88) : cena.equals("sem_roda") ? -14 : 0;
		// ⛑ 13/11/2026 (a autoauditoria final da decoração parte 3, o item B.3): a junta de -13 a -16 graus deixava a pega de 0,9 a 2,2 px no
		// ar (o .bbmodel na conta do jogo, o AutoauditoriaCarrosTest); a pega encosta no chão com as duas rodas em JUNTA_DESCANSANDO. O dado de
		// antes segue tirado (a cor e a madeira, depois, não andam)
		float junta = cena.equals("descansando") ? -13 - q.nextInt(4) : 0;
		Mecanismo.Base9 b9 = new Mecanismo.Base9(0, junta == 0 ? 0 : RegraDaAutoauditoria.ativa() ? JUNTA_DESCANSANDO : junta, 0, 0, 0, 0, 0,
				cena.equals("sem_roda") ? 1 : 0);
		Carro carro = new Carro(t, 0, 0, 0, 0, 0, rolagem, Postura.Apoio.CHAO, Veiculos3C.tom(CORES_DA_CARROCA[q.nextInt(3)], q), Veiculos3C.tom(MADEIRA, q),
				Math.max(1, so.ferrugem()), 2, 0, -1,
				-1, 0, extras, 0, so.semente());
		return new Object[] {carro, Mecanismo.daBase9(b9), cena};
	}

	/** A bicicleta do poste (o molde): {o Carro, o Mecanismo, a cena}. A presa é a de peças (a depenada); a encostada, a de hoje. */
	static Object[] bicicleta(SplittableRandom q, boolean metropole) {
		Frota.Sorteio so = Frota.sorteio(q, 0, false);
		boolean presa = q.nextDouble() < (metropole ? 0.85 : 0.5);
		int cor = Veiculos3C.tom(new int[] {0x8E3328, 0x2E4A6E, 0x3A3A3A, 0x4E7A44, 0xC8A640, 0xD8D6CE}[q.nextInt(6)], q);
		float rolagem = (float) ((q.nextBoolean() ? 1 : -1) * (5 + q.nextDouble() * 5));
		if (!presa) {
			Carro c = new Carro(TipoDeCarro.BICICLETA, 0, 0, 0, 0, 0, rolagem, Postura.Apoio.BICICLETARIO, cor, -1, so.ferrugem(), 0, 0, -1, -1, 0,
					q.nextDouble() < 0.3 ? TipoDeCarro.BICICLETA.bit("garupa") : 0, 0, so.semente());
			return new Object[] {c, Mecanismo.REPOUSO, "encostada"};
		}
		TipoDeCarro t = TipoDeCarro.BICICLETA_DEPENADA;
		int extras = q.nextBoolean() ? t.bit("trava_u") : t.bit("trava_cabo");
		int faltando = 0;
		String cena = "presa";
		if (q.nextDouble() < 0.7) {
			cena = "depenada";
			double d = q.nextDouble();
			faltando = d < 0.4 ? 1 : d < 0.6 ? 3 : d < 0.8 ? 4 : 8;
			if (q.nextDouble() < 0.3) {
				faltando |= 4;
			}
			if (q.nextDouble() < 0.4) {
				extras |= t.bit("corrente_caida");
			}
		}
		if (q.nextDouble() < 0.3) {
			extras |= t.bit("garupa");
		}
		// sem a roda da frente, a frente desce até o garfo no chão (a roda de 5 px no entre-eixos de 18: ~15 graus)
		float inclinacao = (faltando & 1) != 0 && (faltando & 2) == 0 ? -15 : 0;
		Carro c = new Carro(t, 0, 0, 0, 0, inclinacao, rolagem, Postura.Apoio.BICICLETARIO, cor, -1, Math.max(1, so.ferrugem()), 0, 0, -1, -1, 0, extras, 0,
				so.semente());
		return new Object[] {c, Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, faltando)), cena};
	}
}
