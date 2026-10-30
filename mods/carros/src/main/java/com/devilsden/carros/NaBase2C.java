package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.militar.BloqueiosMilitares;
import com.devilsden.ruinas.militar.DesenhosDaBase;
import com.devilsden.ruinas.militar.PlantaDaBase;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * AS BASES MILITARES DA FRENTE 2C (a decoração parte 3, a onda 2, 30/10/2026), um passo depois do NaBase (os veículos de antes saem iguais, e
 * cada coisa nova num sorteio à parte, pela semente da base ou do bloqueio):
 * <ul>
 * <li>O CAÇA EM MANUTENÇÃO (a lista §3.3, `caca_em_manutencao`, MI 24): no HANGAR DO CAÇA, NO_HANGAR dos caças ganham de 1 a 3 acessórios de solo
 * (nunca o mesmo kit: os calços, os macacos tripé com o caça erguido 6 px, a tubeira aberta sem a turbina, as vedações vermelhas com as fitas, a
 * vedação do canopi, a escada encostada); na LINHA DE VOO, a escada em 15%, os calços em 30%, as vedações em 20% (os macacos e a tubeira só no
 * hangar). As regras: os calços e a escada só com o trem; as vedações só no parado (o grau 0); nada no destruído. E no chão do hangar: a TURBINA
 * FINA no berço (o motor_no_berco, a forma do caça) em TURBINA dos hangares (com o caça da tubeira aberta em metade deles), o CANOPI SOLTO em
 * CANOPI e o TANQUE no carrinho em TANQUE.</li>
 * <li>OS PERTENCES LARGADOS NA REVISTA (a lista §3.3, `pertences_largados`, MI 34): em PERTENCES dos bloqueios das entradas (nunca no rompido: uma
 * cena por bloqueio), no acostamento entre a fila e a barreira, do lado de quem chegava: o monte de 6 a 14 malas (as novas e a de hoje, abertas
 * e fechadas) num retângulo de 3 x 3 a 4 x 5, a BICICLETA deitada em 40%, o primeiro carro da fila com o PORTA-MALAS ABERTO em 50%, e a MANCHA
 * da revista (Carga.Tipo.REVISTA: as caixas, as sacolas, os papéis e o colchão no chão, que a decoração enche). A mesa e a cadeira de campanha
 * ficam para a onda 4 (a lista).</li>
 * </ul>
 */
public final class NaBase2C {
	public static final long SAL_DO_CACA = 0xCA77_0068L;
	public static final long SAL_DOS_PERTENCES = 0xCA77_0069L;
	static final double NO_HANGAR = 0.70;
	static final double ESCADA_NA_LINHA = 0.15;
	static final double CALCOS_NA_LINHA = 0.30;
	static final double VEDACOES_NA_LINHA = 0.20;
	static final double TURBINA = 0.35;
	static final double CANOPI = 0.20;
	static final double TANQUE = 0.25;
	static final double PERTENCES = 0.20;
	static final String[] DO_HANGAR = {"trem_calcos", "trem_macaco", "tubeira_aberta", "vedacoes", "vedacao_do_canopi", "via_escada"};

	/** Os veículos e os miúdos da 2C de uma base ou de um bloqueio. */
	public record DaBase(List<Carro> veiculos, List<Miudos2C.Miudo> miudos, Carga.Mancha mancha) {
	}

	private static final Map<Long, DaBase> GUARDADAS = new ConcurrentHashMap<>();

	private NaBase2C() {
	}

	static void esquecer() {
		GUARDADAS.clear();
	}

	// ============================================================================================== a base
	/** Os veículos da base com a 2C (os caças em manutenção, as peças do hangar do caça); guardados pela base. */
	public static DaBase daBase(PlantaDaBase p, List<Carro> deAntes) {
		if (!RegraDa2C.ativa()) {
			return new DaBase(deAntes, List.of(), null);
		}
		return guardada(p.sitio().semente() ^ SAL_DO_CACA, () -> manutencao(p, deAntes));
	}

	/** O retângulo de uma parte do desenho no mundo: {x0, z0, x1, z1} (os cantos pela Colocada). */
	static double[] noMundo(PlantaDaBase p, DesenhosDaBase.Parte parte) {
		double[] a = p.obra().mundo(parte.u0(), parte.v0());
		double[] b = p.obra().mundo(parte.u1() + 1, parte.v1() + 1);
		return new double[] {Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.max(a[0], b[0]), Math.max(a[1], b[1])};
	}

	static boolean dentro(double[] r, double x, double z) {
		return x >= r[0] && x <= r[2] && z >= r[1] && z <= r[3];
	}

	static DaBase manutencao(PlantaDaBase p, List<Carro> deAntes) {
		List<double[]> hangares = new ArrayList<>();
		List<double[]> linhas = new ArrayList<>();
		for (DesenhosDaBase.Parte parte : p.desenho().partes()) {
			if (parte.nome().equals("hangar_do_caca")) {
				hangares.add(noMundo(p, parte));
			} else if (parte.nome().equals("linha_de_voo")) {
				linhas.add(noMundo(p, parte));
			}
		}
		List<Carro> saida = new ArrayList<>();
		Set<Long> ocupadas = new HashSet<>();
		for (Carro c : deAntes) {
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				ocupadas.add(((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL));
			}
		}
		List<Carro> pecas = new ArrayList<>();
		for (Carro c : deAntes) {
			if (c.tipo() != TipoDeCarro.CACA) {
				saida.add(c);
				continue;
			}
			double[] hangar = null;
			for (double[] h : hangares) {
				if (dentro(h, c.x(), c.z())) {
					hangar = h;
				}
			}
			boolean naLinha = hangar == null && linhas.stream().anyMatch(l -> dentro(l, c.x(), c.z()));
			SplittableRandom r = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL_DO_CACA));
			Carro novo = c;
			if (hangar != null) {
				novo = noHangar(c, r);
				pecas.addAll(pecasDoHangar(p, hangar, novo, r, ocupadas));
			} else if (naLinha) {
				novo = naLinha(c, r);
			}
			saida.add(novo);
		}
		saida.addAll(pecas);
		return new DaBase(List.copyOf(saida), List.of(), null);
	}

	/** O caça do hangar: de 1 a 3 acessórios de solo (NO_HANGAR deles), com as regras; erguido 6 px nos macacos. */
	static Carro noHangar(Carro c, SplittableRandom r) {
		TipoDeCarro t = TipoDeCarro.CACA;
		boolean tem = r.nextDouble() < NO_HANGAR;
		int n = 1 + r.nextInt(3);
		int ex = c.extras();
		boolean temTrem = (ex & t.bit("trem")) != 0;
		if (!tem || militarDestruido(c)) {
			return c;
		}
		List<String> pool = new ArrayList<>(List.of(DO_HANGAR));
		for (int k = 0; k < n && !pool.isEmpty(); k++) {
			String a = pool.remove(r.nextInt(pool.size()));
			ex |= t.bit(a);
		}
		return coerente(c, ex, temTrem);
	}

	/** O caça da linha de voo: a escada, os calços, as vedações (cada um no seu dado). */
	static Carro naLinha(Carro c, SplittableRandom r) {
		TipoDeCarro t = TipoDeCarro.CACA;
		int ex = c.extras();
		double ue = r.nextDouble();
		double uc = r.nextDouble();
		double uv = r.nextDouble();
		if (militarDestruido(c)) {
			return c;
		}
		ex |= ue < ESCADA_NA_LINHA ? t.bit("via_escada") : 0;
		ex |= uc < CALCOS_NA_LINHA ? t.bit("trem_calcos") : 0;
		ex |= uv < VEDACOES_NA_LINHA ? t.bit("vedacoes") : 0;
		return coerente(c, ex, (c.extras() & t.bit("trem")) != 0);
	}

	/** O caça destruído (de barriga, sem o trem, a ferrugem do destroço) não ganha nada. */
	static boolean militarDestruido(Carro c) {
		return !c.deRodas() || (c.extras() & TipoDeCarro.CACA.bit("trem")) == 0 && c.ferrugem() >= 3;
	}

	/** As regras: os calços, a escada e os macacos só com o trem; a vedação do canopi só com o canopi fechado; erguido nos macacos. */
	static Carro coerente(Carro c, int ex, boolean temTrem) {
		TipoDeCarro t = TipoDeCarro.CACA;
		if (!temTrem) {
			ex &= ~(t.bit("trem_calcos") | t.bit("via_escada") | t.bit("trem_macaco"));
		}
		if ((ex & t.bit("canopi")) == 0) {
			ex &= ~t.bit("vedacao_do_canopi");
		}
		if ((ex & t.bit("trem_macaco")) != 0) {
			// no macaco, as rodas soltas do chão: o caça sobe 6 px e os calços saem
			ex &= ~t.bit("trem_calcos");
			return c.comPintura(c.cor(), c.cor2(), ex).comChao(c.chao() + 6 / 16.0);
		}
		return c.comPintura(c.cor(), c.cor2(), ex);
	}

	/**
	 * As peças do chão do hangar do caça: a turbina fina no berço (TURBINA; o caça dela fica com a tubeira aberta), o canopi solto (CANOPI) e o
	 * tanque no carrinho (TANQUE), cada uma no primeiro lugar livre de dentro do hangar (a 1,5 da beira), sem encostar no caça nem nas outras.
	 */
	static List<Carro> pecasDoHangar(PlantaDaBase p, double[] h, Carro caca, SplittableRandom r, Set<Long> ocupadas) {
		List<Carro> saida = new ArrayList<>();
		boolean turbina = r.nextDouble() < TURBINA;
		boolean canopi = r.nextDouble() < CANOPI;
		boolean tanque = r.nextDouble() < TANQUE;
		long s = r.nextLong();
		double chao = caca.chao() - ((caca.extras() & TipoDeCarro.CACA.bit("trem_macaco")) != 0 ? 6 / 16.0 : 0);
		SplittableRandom q = new SplittableRandom(Povoados.mistura(s));
		if (turbina) {
			Carro c = new Carro(TipoDeCarro.PECA_MOTOR_DE_AVIAO, 0, 0, chao, 0, 0, 0, Postura.Apoio.CHAO, 0xC8A23A, -1, 2, 0, 0, -1, -1, 0,
					TipoDeCarro.PECA_MOTOR_DE_AVIAO.bit("turbina") | (q.nextDouble() < 0.3 ? TipoDeCarro.PECA_MOTOR_DE_AVIAO.bit("lona") : 0), 0, q.nextLong());
			porNoHangar(c, h, q, saida, ocupadas);
		}
		if (canopi) {
			Carro c = new Carro(TipoDeCarro.PECA_CANOPI, 0, 0, chao, 0, 0, q.nextDouble() < 0.4 ? 85 : 0, Postura.Apoio.CHAO, caca.cor(), -1, 2,
					q.nextInt(3), 0, -1, -1, 0, 0, 0, q.nextLong());
			porNoHangar(c, h, q, saida, ocupadas);
		}
		if (tanque) {
			Carro c = new Carro(TipoDeCarro.PECA_TANQUE_SUBALAR, 0, 0, chao, 0, 0, 0, Postura.Apoio.CHAO, caca.cor(), -1, 2, 0, 0, -1, -1, 0, 0, 0,
					q.nextLong());
			porNoHangar(c, h, q, saida, ocupadas);
		}
		return saida;
	}

	private static void porNoHangar(Carro m, double[] h, SplittableRandom q, List<Carro> saida, Set<Long> ocupadas) {
		double margem = 1.5 + Math.max(m.tipo().comprimento, m.tipo().largura) / 32.0;
		for (int k = 0; k < 24; k++) {
			double x = h[0] + margem + q.nextDouble() * Math.max(0, h[2] - h[0] - 2 * margem);
			double z = h[1] + margem + q.nextDouble() * Math.max(0, h[3] - h[1] - 2 * margem);
			float rumo = (float) (q.nextInt(4) * 90 + (q.nextDouble() - 0.5) * 20);
			Carro c = new Carro(m.tipo(), x, z, m.chao(), rumo, 0, m.rolagem(), m.apoio(), m.cor(), m.cor2(), m.ferrugem(), m.vidro(), m.rodas(), -1, -1, 0,
					m.extras(), 0, m.semente());
			Set<Long> minhas = new HashSet<>();
			boolean livre = true;
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				long kk = ((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL);
				livre &= !ocupadas.contains(kk) && cel.x() > h[0] && cel.x() < h[2] - 1 && cel.z() > h[1] && cel.z() < h[3] - 1;
				minhas.add(kk);
			}
			if (livre && !minhas.isEmpty()) {
				ocupadas.addAll(minhas);
				saida.add(c);
				return;
			}
		}
	}

	// ============================================================================================== o bloqueio
	/** Os veículos e os pertences de um bloqueio militar com a 2C; guardados pelo bloqueio. */
	public static DaBase doBloqueio(BloqueiosMilitares.Bloqueio b, List<Carro> deAntes) {
		if (!RegraDa2C.ativa() || b.t() == null || b.rompido() || !"entrada".equals(b.onde())) {
			return new DaBase(deAntes, List.of(), null);
		}
		long chave = Povoados.mistura(b.cidade().semente() ^ b.t().semente() ^ Double.doubleToLongBits(b.estacao()) * 31) ^ SAL_DOS_PERTENCES;
		return guardada(chave, () -> pertences(b, deAntes, chave));
	}

	static DaBase pertences(BloqueiosMilitares.Bloqueio b, List<Carro> deAntes, long chave) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(chave));
		if (r.nextDouble() >= PERTENCES) {
			return new DaBase(deAntes, List.of(), null);
		}
		boolean bicicleta = r.nextDouble() < 0.4;
		boolean portaMalas = r.nextDouble() < 0.5;
		int malas = 6 + r.nextInt(9);
		int w = 3 + r.nextInt(2);
		int d = 3 + r.nextInt(3);
		long sm = r.nextLong();
		// o lado de quem chegava: o dos carros civis da fila (a estação deles em relação à barreira)
		double somaS = 0;
		int civis = 0;
		BloqueiosMilitares.Veiculo primeiro = null;
		for (BloqueiosMilitares.Veiculo v : b.veiculos()) {
			if (v.civil() && v.naRodovia()) {
				somaS += v.s() - b.estacao();
				civis++;
				if (primeiro == null || Math.abs(v.s() - b.estacao()) < Math.abs(primeiro.s() - b.estacao())) {
					primeiro = v;
				}
			}
		}
		if (civis == 0) {
			return new DaBase(deAntes, List.of(), null);
		}
		int sentido = somaS >= 0 ? 1 : -1;
		double s = b.estacao() + sentido * (Math.abs(primeiro.s() - b.estacao()) * 0.5);
		double lado = Math.signum(primeiro.lado() == 0 ? 1 : primeiro.lado()) * (b.t().via().meiaPista + 1.5);
		double[] meio = Povoados.pontoNaEstacao(b.t(), s);
		double[] dir = Povoados.direcaoNaEstacao(b.t(), s);
		// a normal (para o lado positivo do trecho)
		double nx = -dir[1];
		double nz = dir[0];
		double cx = meio[0] + nx * lado;
		double cz = meio[1] + nz * lado;
		List<Carro> veiculos = new ArrayList<>(deAntes);
		Set<Long> ocupadas = new HashSet<>();
		for (Carro c : deAntes) {
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				ocupadas.add(((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL));
			}
		}
		// o porta-malas aberto do primeiro carro da fila (a revista)
		if (portaMalas) {
			for (int i = 0; i < veiculos.size(); i++) {
				Carro c = veiculos.get(i);
				if (Math.hypot(c.x() - (meio[0] + nx * primeiro.lado()), c.z() - (meio[1] + nz * primeiro.lado())) < 12 && c.deRodas()
						&& (c.tipo().portas & TipoDeCarro.TAMPA) != 0 && c.tipo().categoria.daRua()) {
					veiculos.set(i, c.comEstado(c.vidro(), 2, c.portaFaltando(), c.amassado()));
					break;
				}
			}
		}
		// o monte: as malas nas células do retângulo w x d em volta do meio, sem as colunas dos veículos
		SplittableRandom q = new SplittableRandom(Povoados.mistura(sm));
		int y = (int) Math.floor(deAntes.isEmpty() ? b.y() + 1 : chaoPerto(deAntes, cx, cz, b.y() + 1));
		List<Miudos2C.Miudo> miudos = new ArrayList<>();
		Set<Long> usadas = new HashSet<>();
		for (int k = 0; k < malas * 3 && miudos.size() < malas; k++) {
			double a = (q.nextDouble() - 0.5) * w;
			double c2 = (q.nextDouble() - 0.5) * d;
			int x = (int) Math.floor(cx + dir[0] * c2 + nx * a);
			int z = (int) Math.floor(cz + dir[1] * c2 + nz * a);
			long kk = ((long) x << 32) ^ (z & 0xFFFFFFFFL);
			if (ocupadas.contains(kk) || !usadas.add(kk)) {
				continue;
			}
			Miudos2C.Miudo m = Miudos2C.mala(x, y, z, q.nextInt(4), q);
			// as malas abertas e reviradas (a revista): metade abertas
			int forma = q.nextDouble() < 0.5 ? 2 : m.forma();
			miudos.add(new Miudos2C.Miudo(x, y, z, m.coisa(), m.coisa() == Miudos2C.Coisa.MALA_DE_BORDO && forma == 2 ? 2 : forma, m.cor(), m.rumo()));
		}
		if (bicicleta) {
			Carro bic = new Carro(TipoDeCarro.BICICLETA, cx + dir[0] * (d / 2.0 + 1.2), cz + dir[1] * (d / 2.0 + 1.2), y, (float) (q.nextDouble() * 360), 0,
					q.nextBoolean() ? -87 : 88, Postura.Apoio.CHAO, Pinturas.civil(q, 1, 1), -1, 3, 0, 0, -1, -1, 0, 0, 0, q.nextLong());
			boolean livre = true;
			for (Pegada.Celula cel : Pegada.celulas(bic)) {
				livre &= !ocupadas.contains(((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL)) && !usadas.contains(((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL));
			}
			if (livre) {
				veiculos.add(bic);
			}
		}
		Carga.Mancha mancha = new Carga.Mancha(cx, cz, Math.max(w, d) / 2.0 + 1.5, Carga.Tipo.REVISTA, q.nextLong(), List.of());
		return new DaBase(List.copyOf(veiculos), List.copyOf(miudos), mancha);
	}

	/** O chão dos veículos de perto (o assento deles na pista: o y do monte), ou o do bloqueio. */
	private static double chaoPerto(List<Carro> carros, double x, double z, double padrao) {
		Carro melhor = null;
		for (Carro c : carros) {
			if (c.tipo().categoria.daRua() && (melhor == null || Math.hypot(c.x() - x, c.z() - z) < Math.hypot(melhor.x() - x, melhor.z() - z))) {
				melhor = c;
			}
		}
		return melhor != null ? melhor.chao() : padrao;
	}

	/** As manchas da revista dos bloqueios perto do chunk (o gancho da decoração: Carga.manchasPerto). */
	static List<Carga.Mancha> manchasPerto(Rodovias rodovias, int x0, int z0) {
		List<Carga.Mancha> saida = new ArrayList<>();
		if (!RegraDa2C.ativa()) {
			return saida;
		}
		com.devilsden.ruinas.militar.BasesDoMundo mundo = com.devilsden.ruinas.militar.BasesDoMundo.de(rodovias);
		for (BloqueiosMilitares.Bloqueio b : mundo.bloqueiosPerto(x0, z0, x0 + 15, z0 + 15, 24)) {
			Carga.Mancha m = doBloqueio(b, NaBase.doBloqueio(b, rodovias)).mancha();
			if (m != null && Math.hypot(Math.max(0, Math.max(x0 - m.x(), m.x() - (x0 + 16))), Math.max(0, Math.max(z0 - m.z(), m.z() - (z0 + 16)))) <= m.raio()) {
				saida.add(m);
			}
		}
		return saida;
	}

	private static DaBase guardada(long chave, java.util.function.Supplier<DaBase> conta) {
		if (GUARDADAS.size() > 2048) {
			GUARDADAS.clear();
		}
		DaBase g = GUARDADAS.get(chave);
		if (g != null) {
			return g;
		}
		DaBase nova = conta.get();
		DaBase antes = GUARDADAS.putIfAbsent(chave, nova);
		return antes != null ? antes : nova;
	}
}
