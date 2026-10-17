package com.devilsden.ruinas.energia;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * AS SUBESTAÇÕES DAS CIDADES (a atualização de variação, a frente 1E, 17/10/2026; o pedido do dono: "torres de alta tensão e subestações em
 * cada cidade (algumas podem não ter)"; o plano da variação §5.4 C), pela conta pura: 85% das metrópoles e 60% das vilas (o padrão da
 * pergunta 5). O lugar: na FRANJA, como o presídio, na beira da rodovia que leva a linha (LinhasDeTransmissao: a primeira rodovia da cidade
 * com linha; sem linha, a primeira), a raio + 30, 50, 80, 120 ou 170 do centro, do lado da linha, de frente para a rodovia (a 16 a 28 do eixo,
 * nenhum canto a menos de 14), o chão na altura da pista na estação (o acesso curto de cascalho até o acostamento, na mesma altura). O
 * lugar só serve longe de tudo (livre: as outras vias, as cidades, os prédios, os sítios, os bloqueios, as pistas, as quedas, os aeroportos,
 * os vulcões) e com o chão cru a até DESNIVEL da pista; sem lugar, a cidade fica sem (o SubestacoesTest mede). O desenho: DesenhosDaEnergia.
 * <p>
 * O nível 5,5: lê os sítios de antes e o aterro sanitário (a 1L); as linhas leem estas; ninguém de antes as lê. Os sorteios: a semente da
 * cidade com SAL_SUBESTACAO, nos canais 1960 a 1979 (o plano §9.4; CANAIS).
 */
public final class SubestacoesDasCidades {
	/** O sal das contas das subestações das cidades (plano §9.4); os canais 1960 a 1979. */
	public static final long SAL_SUBESTACAO = 0x5B57_AC40_E1E7_1960L;

	/** A chance de a cidade ter a subestação (o padrão da pergunta 5; ⚑ proposta do agente). */
	public static final double CHANCE_METROPOLE = 0.85;
	public static final double CHANCE_VILA = 0.60;
	/** Da borda da cidade até o meio da subestação, ao longo da rodovia, na ordem da busca. */
	static final int[] FOLGAS = {30, 50, 80, 120, 170, 240, 320};
	/** A beira mais perto da subestação fica a isto do eixo da rodovia (e nenhum canto a menos de PERTO_DO_EIXO). */
	static final int[] AFASTAMENTOS = {16, 20, 24, 28};
	static final double PERTO_DO_EIXO = 14;
	/** O chão volta ao natural em MISTURA blocos fora da cerca. */
	public static final int MISTURA = 6;
	/** O chão cru pode ficar até isto acima ou abaixo da pista (o resto é aplainado): na vila e na metrópole (a obra grande). */
	static final int DESNIVEL = 6;
	static final int DESNIVEL_DA_METROPOLE = 8;
	/** A meia largura do acesso (o cascalho do portão ao acostamento). */
	static final int MEIO_ACESSO = 2;
	/**
	 * A sobra além do corredor do trilho (CorredorDoTrilho: a berma, o talude e a folga, 22 do eixo na linha): o pé da torre e a subestação a
	 * mais de 30 do eixo do trilho (o plano da variação §5.4 D; a revisão da 1E, 17/10/2026: o livre não olhava o trilho).
	 */
	static final int LONGE_DO_TRILHO = 8;

	static final long C_TEM = 1960;
	static final long C_LADO = 1961;
	static final long C_DESENHO = 1962;
	static final long C_ESTADO = 1963;
	/** Os canais (o SubestacoesTest confere: nenhum se repete, todos na faixa 1960 a 1979). */
	public static final long[] CANAIS = {C_TEM, C_LADO, C_DESENHO, C_ESTADO};

	/** O que aconteceu com os candidatos (a contagem do jogo e dos testes: motivos). */
	private static final String[] MOTIVOS = {"candidatos", "perto_do_eixo", "chao", "via", "cidade", "predio", "sitio", "bloqueio", "vulcao", "achado"};
	private static final java.util.concurrent.atomic.AtomicLongArray CONTAGEM = new java.util.concurrent.atomic.AtomicLongArray(MOTIVOS.length);
	static final int M_CANDIDATO = 0;
	static final int M_EIXO = 1;
	static final int M_CHAO = 2;
	static final int M_LIVRE = 3;
	static final int M_ACHADO = 9;

	/** "candidatos 40, perto_do_eixo 3, ...": o que aconteceu com os candidatos até agora, neste jogo. */
	public static String motivos() {
		StringBuilder b = new StringBuilder();
		for (int i = 0; i < MOTIVOS.length; i++) {
			b.append(i == 0 ? "" : ", ").append(MOTIVOS[i]).append(' ').append(CONTAGEM.get(i));
		}
		return b.toString();
	}

	/**
	 * O sítio de uma subestação: a cidade, a rodovia e a estação, o lado, a obra posta (a Colocada: x0, z0, y0 e a frente para a rodovia),
	 * o desenho, o estado (o que sobrou) e o acesso {x0, z0, x1, z1}. A 'chegada': onde a linha prende (no mundo, {x, y, z}).
	 */
	public record Sitio(Povoado cidade, Trecho trecho, double estacao, int lado, Colocada colocada, DesenhosDaEnergia.Desenho desenho, double estado,
			int[] acesso, List<double[]> chegada) {
		/** O retângulo da cerca {x0, z0, x1, z1}. */
		public int[] retangulo() {
			return this.colocada.retangulo();
		}

		/** O que a subestação mexe {x0, z0, x1, z1}: a cerca com a mistura e o acesso. */
		public int[] alcance() {
			int[] r = this.retangulo();
			return new int[] {Math.min(r[0] - MISTURA, this.acesso[0]), Math.min(r[1] - MISTURA, this.acesso[1]), Math.max(r[2] + MISTURA, this.acesso[2]),
					Math.max(r[3] + MISTURA, this.acesso[3])};
		}

		/** O fundo (a profundidade de través da rodovia), para a linha passar atrás. */
		public int fundo() {
			return this.colocada.obra().lv();
		}

		/** A forma (a catraca da repetição: o nome do desenho). */
		public String forma() {
			return this.desenho.forma();
		}
	}

	private final Rodovias rodovias;
	private final Map<Long, Optional<Sitio>> sitios = new ConcurrentHashMap<>();

	SubestacoesDasCidades(Rodovias rodovias) {
		this.rodovias = rodovias;
	}

	public Rodovias rodovias() {
		return this.rodovias;
	}

	/** O dado da cidade (a semente dela com o sal). */
	double dado(Povoado c, long canal) {
		return this.rodovias.povoados().dado(Povoados.mistura(c.semente() ^ SAL_SUBESTACAO), canal, 0);
	}

	/** A cidade sorteou a subestação? (85% das metrópoles, 60% das vilas; nenhuma outra) */
	public boolean tem(Povoado c) {
		if (c.tipo() != Povoados.Tipo.METROPOLE && c.tipo() != Povoados.Tipo.VILA) {
			return false;
		}
		return this.dado(c, C_TEM) < (c.tipo() == Povoados.Tipo.METROPOLE ? CHANCE_METROPOLE : CHANCE_VILA);
	}

	/** As rodovias da cidade (as que têm uma ponta nela), na ordem da semente. */
	List<Trecho> rodoviasDe(Povoado c) {
		List<Trecho> lista = new ArrayList<>();
		for (Trecho t : this.rodovias.rodoviasDaCidade(c)) {
			if (!t.rua() && !t.ferrovia() && (t.a().semente() == c.semente() || t.b().semente() == c.semente())) {
				lista.add(t);
			}
		}
		lista.sort(Comparator.comparingLong(Trecho::semente));
		return lista;
	}

	/** O sítio da subestação da cidade (null se ela não tem: não sorteou ou não coube), guardado. */
	public Sitio sitio(Povoado c) {
		if (!this.tem(c)) {
			return null;
		}
		Optional<Sitio> guardado = this.sitios.get(c.semente());
		if (guardado != null) {
			return guardado.orElse(null);
		}
		if (this.sitios.size() > 512) {
			this.sitios.clear();
		}
		Sitio s = this.achar(c);
		this.sitios.putIfAbsent(c.semente(), Optional.ofNullable(s));
		return s;
	}

	/** A rodovia da subestação: a primeira da cidade com linha; sem linha, a primeira. */
	Trecho trechoDa(Povoado c, LinhasDeTransmissao linhas) {
		List<Trecho> rs = this.rodoviasDe(c);
		for (Trecho t : rs) {
			if (linhas.temLinha(t)) {
				return t;
			}
		}
		return rs.isEmpty() ? null : rs.get(0);
	}

	/**
	 * O lugar: primeiro na rodovia da linha (do lado dela), da folga menor para a maior; sem lugar ali, nas outras rodovias da cidade (dos
	 * dois lados): a subestação fica sem a linha (a linha daquela rodovia acaba na torre de ancoragem da beira da cidade).
	 */
	private Sitio achar(Povoado c) {
		LinhasDeTransmissao linhas = new LinhasDeTransmissao(this);
		Trecho primeira = this.trechoDa(c, linhas);
		if (primeira == null) {
			return null;
		}
		boolean metropole = c.tipo() == Povoados.Tipo.METROPOLE;
		double estado = 0.35 + 0.6 * this.dado(c, C_ESTADO);
		DesenhosDaEnergia.Desenho d = DesenhosDaEnergia.subestacao(metropole, Povoados.mistura(c.semente() ^ SAL_SUBESTACAO ^ C_DESENHO), estado);
		List<Trecho> ordem = new ArrayList<>();
		ordem.add(primeira);
		for (Trecho t : this.rodoviasDe(c)) {
			if (t.semente() != primeira.semente()) {
				ordem.add(t);
			}
		}
		for (Trecho t : ordem) {
			boolean comLinha = t == primeira && linhas.temLinha(t);
			int ladoDaLinha = comLinha ? linhas.lado(t) : this.dado(c, C_LADO) < 0.5 ? 1 : -1;
			int[] lados = comLinha ? new int[] {ladoDaLinha} : new int[] {ladoDaLinha, -ladoDaLinha};
			boolean naPontaA = t.a().semente() == c.semente();
			for (int folga : FOLGAS) {
				double s = naPontaA ? c.raio() + folga : t.comprimento() - c.raio() - folga;
				if (s < 40 || s > t.comprimento() - 40) {
					continue;
				}
				for (int lado : lados) {
					Sitio sitio = this.noLugar(c, t, s, lado, d, estado);
					if (sitio != null) {
						return sitio;
					}
				}
			}
		}
		return null;
	}

	/** A subestação na estação s, do lado: a obra de frente para a rodovia, o acesso e as conferências; null se ali não serve. */
	private Sitio noLugar(Povoado c, Trecho t, double s, int lado, DesenhosDaEnergia.Desenho d, double estado) {
		double[] p = Povoados.pontoNaEstacao(t, s);
		double[] dir = Povoados.direcaoNaEstacao(t, s);
		double nx = -dir[1] * lado;
		double nz = dir[0] * lado;
		Frente frente = Frente.values()[0];
		int rumoDaRua = Sinalizacao.rumo(-nx, -nz);
		frente = switch (rumoDaRua) {
			case 1 -> Frente.LESTE;
			case 2 -> Frente.SUL;
			case 3 -> Frente.OESTE;
			default -> Frente.NORTE;
		};
		int y0 = (int) Math.floor(this.rodovias.greide().altura(t, s));
		for (int afastamento : AFASTAMENTOS) {
			Colocada provisoria = new Colocada(d.obra(), 0, 0, y0, frente);
			int wx = provisoria.wx();
			int wz = provisoria.wz();
			double fundo = rumoDaRua == 0 || rumoDaRua == 2 ? wz : wx;
			double cx = p[0] + nx * (afastamento + fundo / 2);
			double cz = p[1] + nz * (afastamento + fundo / 2);
			int x0 = (int) Math.round(cx - wx / 2.0);
			int z0 = (int) Math.round(cz - wz / 2.0);
			Colocada col = new Colocada(d.obra(), x0, z0, y0, frente);
			int[] r = col.retangulo();
			CONTAGEM.incrementAndGet(M_CANDIDATO);
			boolean perto = false;
			for (int[] q : new int[][] {{r[0], r[1]}, {r[2], r[1]}, {r[0], r[3]}, {r[2], r[3]}}) {
				if (Math.abs(Povoados.posicao(t, q[0] + 0.5, q[1] + 0.5).lado()) < PERTO_DO_EIXO) {
					perto = true;
				}
			}
			if (perto) {
				CONTAGEM.incrementAndGet(M_EIXO);
				continue;
			}
			// o acesso: do portão (o meio da frente) até a beira do acostamento, reto, para o lado da rodovia
			double[] g = col.mundo(d.portao() + 0.5, 0.5);
			int ax0 = (int) Math.floor(g[0]);
			int az0 = (int) Math.floor(g[1]);
			int ax1 = ax0;
			int az1 = az0;
			int[] passo = Sinalizacao.passo(rumoDaRua);
			int qx = ax0;
			int qz = az0;
			for (int i = 0; i < 40 && Math.abs(Povoados.posicao(t, qx + 0.5, qz + 0.5).lado()) > t.via().borda; i++) {
				qx += passo[0];
				qz += passo[1];
			}
			ax0 = Math.min(ax0, qx) - (passo[0] == 0 ? MEIO_ACESSO : 0);
			ax1 = Math.max(ax1, qx) + (passo[0] == 0 ? MEIO_ACESSO : 0);
			az0 = Math.min(az0, qz) - (passo[1] == 0 ? MEIO_ACESSO : 0);
			az1 = Math.max(az1, qz) + (passo[1] == 0 ? MEIO_ACESSO : 0);
			int[] acesso = {ax0, az0, ax1, az1};
			if (!this.chaoServe(r, y0, c.tipo() == Povoados.Tipo.METROPOLE ? DESNIVEL_DA_METROPOLE : DESNIVEL)) {
				CONTAGEM.incrementAndGet(M_CHAO);
				continue;
			}
			int motivo = motivo(this.rodovias, r[0] - MISTURA, r[1] - MISTURA, r[2] + MISTURA, r[3] + MISTURA, t, PERTO_DO_EIXO - MISTURA);
			if (motivo >= 0) {
				CONTAGEM.incrementAndGet(motivo);
				continue;
			}
			CONTAGEM.incrementAndGet(M_ACHADO);
			List<double[]> chegada = new ArrayList<>();
			for (int[] k : d.chegada()) {
				double[] w = col.mundo(k[0] + 0.5, k[2] + 0.5);
				chegada.add(new double[] {w[0], y0 + k[1] + 0.5, w[1]});
			}
			return new Sitio(c, t, s, lado, col, d, estado, acesso, chegada);
		}
		return null;
	}

	/** O chão cru nos cantos e no meio a até DESNIVEL da pista. */
	private boolean chaoServe(int[] r, int y0, int desnivel) {
		for (int[] q : new int[][] {{r[0], r[1]}, {r[2], r[1]}, {r[0], r[3]}, {r[2], r[3]}, {(r[0] + r[2]) / 2, (r[1] + r[3]) / 2}}) {
			if (Math.abs(this.rodovias.greide().chaoEm(q[0], q[1]) - y0) > desnivel) {
				return false;
			}
		}
		return true;
	}

	/**
	 * O retângulo está LIVRE para uma obra da energia (a subestação, o pé da torre)? Longe das outras vias (o eixo de cada rodovia e rua a
	 * mais que a borda dela + 12; a 'proprio' só a mais que 'longeDoProprio'; o trilho, o corredor dele + LONGE_DO_TRILHO, e as reservas dos
	 * terminais e das estações: CorredorDoTrilho), fora das cidades (o círculo + 24), sem encostar em
	 * prédio nenhum (as plantas: os postos, as vilas, as metrópoles, os aeroportos, os terminais, as estações, as pistas, os presídios, as
	 * ruínas), fora do alcance dos sítios (os distritos, as bases, os presídios, o aterro sanitário), dos bloqueios militares, das pistas de
	 * terra, das quedas, dos aeroportos e a 640 dos vulcões.
	 */
	static boolean livre(Rodovias r, int x0, int z0, int x1, int z1, Trecho proprio, double longeDoProprio) {
		return motivo(r, x0, z0, x1, z1, proprio, longeDoProprio) < 0;
	}

	/** O motivo de o retângulo não estar livre (o índice dos MOTIVOS), ou −1 se está. */
	static int motivo(Rodovias r, int x0, int z0, int x1, int z1, Trecho proprio, double longeDoProprio) {
		for (Trecho t : r.povoados().trechosPerto(x0 - 24, z0 - 24, x1 + 24, z1 + 24, 0)) {
			double longe = t == proprio || proprio != null && t.semente() == proprio.semente() ? longeDoProprio : t.via().borda + 12;
			for (int x = x0; x <= x1; x += Math.max(1, Math.min(4, x1 - x0))) {
				for (int z = z0; z <= z1; z += Math.max(1, Math.min(4, z1 - z0))) {
					Povoados.Posicao q = Povoados.posicao(t, x + 0.5, z + 0.5);
					if (q != null && q.estacao() > 0 && q.estacao() < t.comprimento() && Math.abs(q.lado()) < longe) {
						return 3;
					}
				}
			}
		}
		// os trilhos não são trechos do Povoados: o corredor deles (e as reservas dos terminais e das estações) pela Ferrovias
		if (!com.devilsden.ruinas.estrada.CorredorDoTrilho.longe(new int[] {x0 - LONGE_DO_TRILHO, z0 - LONGE_DO_TRILHO, x1 + LONGE_DO_TRILHO,
				z1 + LONGE_DO_TRILHO}, r.ferroviaNoChao().fonteDeTrilhos())) {
			return 3;
		}
		int mx = (x0 + x1) / 2;
		int mz = (z0 + z1) / 2;
		double meio = Math.hypot(x1 - x0, z1 - z0) / 2;
		for (Povoado c : r.povoados().nosPerto(mx, mz, 2)) {
			if ((c.tipo() == Povoados.Tipo.METROPOLE || c.tipo() == Povoados.Tipo.VILA) && c.distancia(mx, mz) < c.raio() + 24 + meio) {
				return 4;
			}
		}
		for (Planta p : r.plantasPerto(x0, z0, x1, z1)) {
			for (Predio q : p.predios()) {
				if (q.x0() <= x1 + 4 && q.x1() >= x0 - 4 && q.z0() <= z1 + 4 && q.z1() >= z0 - 4) {
					return 5;
				}
			}
		}
		if (com.devilsden.ruinas.industria.IndustriasDoMundo.de(r, r.vulcoes()).reservado(x0, z0, x1, z1)
				|| com.devilsden.ruinas.militar.BasesDoMundo.de(r).reservado(x0, z0, x1, z1) || r.presidios().reservado(x0, z0, x1, z1)
				|| com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo.de(r).ocupa(x0, z0, x1, z1)
				|| !r.pistas().pistas().sitiosPerto(x0, z0, x1, z1, 16).isEmpty() || !r.quedas().perto(x0, z0, x1, z1, 16).isEmpty()
				|| r.aeroportos().cobre(mx, mz, (int) Math.ceil(meio), 24)) {
			return 6;
		}
		for (com.devilsden.ruinas.militar.BloqueiosMilitares.Bloqueio b : com.devilsden.ruinas.militar.BasesDoMundo.de(r).bloqueiosPerto(x0, z0, x1, z1, 16)) {
			int[] c = b.caixa();
			if (c[0] <= x1 + 8 && c[2] >= x0 - 8 && c[1] <= z1 + 8 && c[3] >= z0 - 8) {
				return 7;
			}
		}
		for (double[] v : r.vulcoes().centros(x0 - 640, z0 - 640, x1 + 640, z1 + 640)) {
			if (Math.hypot(v[0] - mx, v[1] - mz) < 640) {
				return 8;
			}
		}
		return -1;
	}

	/** As subestações das cidades cujo alcance encosta no retângulo alargado de 'folga' (as cidades a até ~4 km do retângulo). */
	public List<Sitio> sitiosPerto(int x0, int z0, int x1, int z1, double folga) {
		List<Sitio> saida = new ArrayList<>();
		int mx = (x0 + x1) / 2;
		int mz = (z0 + z1) / 2;
		int alcance = 2 + (int) Math.ceil(Math.max(x1 - x0, z1 - z0) / 2.0 / Povoados.CELULA_VILA);
		for (Povoado c : this.rodovias.povoados().nosPerto(mx, mz, alcance)) {
			if (c.distancia(mx, mz) > c.raio() + 600 + Math.max(x1 - x0, z1 - z0)) {
				continue;
			}
			Sitio s = this.sitio(c);
			if (s == null) {
				continue;
			}
			int[] a = s.alcance();
			if (a[0] - folga <= x1 && a[2] + folga >= x0 && a[1] - folga <= z1 && a[3] + folga >= z0) {
				saida.add(s);
			}
		}
		return saida;
	}
}
