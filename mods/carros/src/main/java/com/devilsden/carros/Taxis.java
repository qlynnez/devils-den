package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Rua3R;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * O TÁXI DA FRENTE 3C (a decoração parte 3, a onda 3, 31/10/2026; a linha taxi da lista, RU 20, ?1 respondida): o hatch e o sedã na COR DOS
 * TÁXIS DA CIDADE (uma por cidade: o branco, o amarelo, o laranja, o vinho, o azul-claro, o verde), com o LUMINOSO do teto (a caixinha com a
 * faixa xadrez, sem palavra; sem ele, o luminoso caído no chão ao lado em metade) e a FAIXA XADREZ na lataria de trás.
 * <ul>
 * <li>na RUA da metrópole: 2,5% dos hatches e dos sedãs de rodas da Frota viram táxi (a troca no lugar: a quantidade de carros não muda;
 * o carro, o lugar e o estado ficam, só a pintura e os acessórios trocam);</li>
 * <li>no PONTO DE TÁXI da 3R (o contrato Rua3R.pontosDeTaxi: a frente do hospital, da estação, os cantos da rotatória): a FILA nas vagas
 * pintadas (vazio 25%, um só 35%, de 2 a 3 o resto), um com a porta do motorista aberta, a guarita da 3R junto;</li>
 * <li>no PONTO DE MOTOTÁXI da praça da vila: as MOTOS de hoje nas vagas, no descanso, cada uma com o COLETE laranja pendurado no guidão e o
 * NÚMERO pintado nas costas (a resposta 1 do dono, os números valem: de 1 a 9, um por moto).</li>
 * </ul>
 */
public final class Taxis {
	public static final long SAL = 0xCA77_0075L;
	public static final long SAL_DO_PONTO = 0xCA77_0076L;
	/** A parte dos hatches e dos sedãs da rua da metrópole que é táxi. */
	static final double TAXIS_NA_RUA = 0.025;
	private static final int[] CORES = {0xE6E6E0, 0xE2B83A, 0xD8782E, 0x7A2A30, 0x7AB4D8, 0x4A8A54};
	private static final Map<Long, List<Carro>> DOS_PONTOS = new ConcurrentHashMap<>();
	private static final Map<Long, List<Miudos2C.Miudo>> CAIDOS = new ConcurrentHashMap<>();

	private Taxis() {
	}

	static void esquecer() {
		DOS_PONTOS.clear();
		CAIDOS.clear();
	}

	/** A cor dos táxis da cidade. */
	static int corDaCidade(long cidade) {
		return CORES[(int) Math.floorMod(Povoados.mistura(cidade ^ SAL), CORES.length)];
	}

	/** O carro como táxi da cidade (o luminoso em 80%, a faixa em 65%). */
	static Carro taxi(Carro c, long cidade, SplittableRandom q) {
		int e = c.extras();
		if (q.nextDouble() < 0.8) {
			e |= c.tipo().bit("xadrez_luminoso");
		}
		if (q.nextDouble() < 0.65) {
			e |= c.tipo().bit("xadrez_portas");
		}
		return c.comPintura(Veiculos3C.tom(corDaCidade(cidade), q), c.cor2(), e);
	}

	/** É da troca: o hatch ou o sedã de rodas, inteiro, com o dado dele abaixo da parte dos táxis. */
	static boolean daTroca(Carro c) {
		if ((c.tipo() != TipoDeCarro.HATCH && c.tipo() != TipoDeCarro.SEDA) || !c.deRodas() || c.rodas() != 0) {
			return false;
		}
		return new SplittableRandom(Povoados.mistura(c.semente() ^ SAL)).nextDouble() < TAXIS_NA_RUA;
	}

	/**
	 * A TROCA NA RUA DA METRÓPOLE: os carros de 'carros' que são de uma rua da metrópole (a Frota dela) e da troca viram táxi; o luminoso caído
	 * vai para 'miudos'. As ruas: as que encostam no chunk.
	 */
	static void trocarNaRua(Rodovias rodovias, int x0, int z0, List<Carro> carros, List<Miudos2C.Miudo> miudos) {
		int a = TipoDeCarro.ALCANCE_DA_RUA;
		Map<Long, Long> daMetropole = new HashMap<>();
		for (Trecho t : rodovias.trechosPerto(x0 - a, z0 - a, x0 + 15 + a, z0 + 15 + a)) {
			if (!t.rua()) {
				continue;
			}
			Frota.Cidade cidade = Frota.cidade(rodovias, t);
			if (cidade == null || !cidade.metropole()) {
				continue;
			}
			for (Carro c : Frota.daEstrada(rodovias, t)) {
				if (daTroca(c)) {
					daMetropole.put(c.semente(), cidade.semente());
				}
			}
		}
		if (daMetropole.isEmpty()) {
			return;
		}
		for (int i = 0; i < carros.size(); i++) {
			Carro c = carros.get(i);
			Long cidade = daMetropole.get(c.semente());
			if (cidade == null || !daTroca(c)) {
				continue;
			}
			SplittableRandom q = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL ^ 0x7A11L));
			Carro t = taxi(c, cidade, q);
			carros.set(i, t);
			if ((t.extras() & t.tipo().bit("xadrez_luminoso")) == 0 && q.nextBoolean()) {
				miudos.add(luminosoCaido(t, q, corDaCidade(cidade)));
			}
		}
	}

	/** O luminoso caído no chão do lado do motorista, a 1 bloco da porta. */
	static Miudos2C.Miudo luminosoCaido(Carro c, SplittableRandom q, int cor) {
		double[] o = Postura.matriz(c).noMundo(-1.6, 0, q.nextDouble() - 0.5);
		int forma = q.nextDouble() < 0.5 ? 0 : q.nextDouble() < 0.6 ? 1 : 2;
		int k = 0;
		for (int i = 0; i < CORES.length; i++) {
			k = CORES[i] == cor ? Math.min(3, i) : k;
		}
		return new Miudos2C.Miudo((int) Math.floor(c.x() + o[0]), (int) Math.floor(c.chao() + 0.01), (int) Math.floor(c.z() + o[2]),
				Miudos2C.Coisa.LUMINOSO_DE_TAXI, forma, q.nextDouble() < 0.5 ? 0 : k, q.nextInt(4));
	}

	/** Os veículos dos pontos de táxi e de mototáxi da cidade, sorteados uma vez e guardados. */
	public static List<Carro> dosPontos(Rodovias rodovias, Povoado cidade) {
		if (!RegraDa3C.ativa()) {
			return List.of();
		}
		if (DOS_PONTOS.size() > 4096) {
			DOS_PONTOS.clear();
		}
		long k = ((long) cidade.x() << 32) ^ (cidade.z() & 0xFFFFFFFFL);
		List<Carro> l = DOS_PONTOS.get(k);
		if (l != null) {
			return l;
		}
		List<Carro> novos = sortearPontos(rodovias, cidade);
		List<Carro> antes = DOS_PONTOS.putIfAbsent(k, novos);
		return antes != null ? antes : novos;
	}

	private static List<Carro> sortearPontos(Rodovias rodovias, Povoado cidade) {
		List<Carro> l = new ArrayList<>();
		long semente = ((long) cidade.x() << 32) ^ (cidade.z() & 0xFFFFFFFFL);
		for (Rua3R.PontoDeTaxi p : Rua3R.pontosDeTaxi(rodovias, cidade)) {
			SplittableRandom r = new SplittableRandom(Povoados.mistura(semente ^ ((long) p.x() * 31 + p.z()) ^ SAL_DO_PONTO));
			if (p.tipo() == Rua3R.TipoDoPonto.TAXI && p.t() != null) {
				double u = r.nextDouble();
				int n = u < 0.25 ? 0 : u < 0.6 ? 1 : 2 + r.nextInt(2);
				n = Math.min(n, p.vagas());
				Trecho t = p.t();
				Frota.Cidade fc = Frota.cidade(rodovias, t);
				List<Carro> outros = new ArrayList<>(Frota.daEstrada(rodovias, t));
				List<double[]> reservas = new ArrayList<>();
				int aberta = n > 0 ? r.nextInt(n) : -1;
				double passo = p.comprimento() / Math.max(1, p.vagas());
				int sentido = p.rumo() >= 0 ? 1 : -1;
				for (int i = 0; i < n; i++) {
					Frota.Sorteio so = Frota.sorteio(r, 0, false);
					so = new Frota.Sorteio(so.cor(), so.cor2(), so.ferrugem(), so.vidro(), 0, i == aberta ? 0 : -1, -1, 0, false, so.giro(), so.semente());
					TipoDeCarro tipo = r.nextBoolean() ? TipoDeCarro.SEDA : TipoDeCarro.HATCH;
					Carro c = Frota.naPista(t, rodovias.greide(), rodovias.desgaste(), so, tipo, p.estacao() + (i + 0.5) * passo, p.lado() * p.coluna(), sentido,
							Mistura.Lugar.RUA_METROPOLE, fc);
					if (c == null || NaFrente.encostaEmAlgum(c, outros) || Frota.encosta(c, t, reservas)) {
						continue;
					}
					c = taxi(c.comPintura(c.cor(), c.cor2(), 0), semente, r);
					outros.add(c);
					l.add(c);
				}
			} else if (p.tipo() == Rua3R.TipoDoPonto.MOTOTAXI) {
				Predio praca = pracaDe(rodovias, cidade, p.x(), p.z());
				if (praca == null) {
					continue;
				}
				int[][] ao = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
				int[] d = ao[Math.floorMod(p.rumo(), 4)];
				// as motos de frente para a beira (o lado do ponto), de lado umas das outras ao longo dela
				int[] fora = ao[Math.floorMod(p.lado(), 4)];
				float rumo = Calcada3CRumos.yaw(fora[0], fora[1]);
				int motos = Math.max(0, p.vagas() - (r.nextDouble() < 0.3 ? 1 : 0));
				int numero = 1 + r.nextInt(5);
				for (int i = 0; i < motos; i++) {
					Frota.Sorteio so = Frota.sorteio(r, 0, false);
					float rolagem = (float) (-12 + (r.nextDouble() - 0.5) * 1.5);
					int extras = TipoDeCarro.MOTO.bit("mototaxi") | TipoDeCarro.MOTO.bit("mototaxi_n" + (numero + i) % 10);
					double x = p.x() + d[0] * i + 0.5;
					double z = p.z() + d[1] * i + 0.5;
					// o tom da cor (o medidor da variedade: as motos do ponto têm os acessórios fixos, e duas de pontos diferentes saíam com a ficha
					// idêntica)
					l.add(new Carro(TipoDeCarro.MOTO, x, z, praca.piso() + 1, rumo, 0, rolagem, Postura.Apoio.DESCANSO, Veiculos3C.tom(so.cor(), r), -1,
							so.ferrugem(), so.vidro(), 0,
							-1, -1, 0, extras, 0, so.semente()));
				}
			}
		}
		return List.copyOf(l);
	}

	/** A praça (o lote PRACA) da cidade que tem a coluna (x, z). */
	static Predio pracaDe(Rodovias rodovias, Povoado cidade, int x, int z) {
		for (Planta planta : rodovias.plantasPerto(x - 1, z - 1, x + 1, z + 1)) {
			for (Predio p : planta.predios()) {
				if (p.tipo() == Predio.Tipo.PRACA && x >= p.x0() && x <= p.x1() && z >= p.z0() && z <= p.z1()) {
					return p;
				}
			}
		}
		return null;
	}

	/** Os veículos dos pontos cujo meio fica no retângulo (alargado do alcance da rua), das cidades perto. */
	public static List<Carro> dosPontosPerto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Carro> l = new ArrayList<>();
		if (!RegraDa3C.ativa()) {
			return l;
		}
		int a = TipoDeCarro.ALCANCE_DA_RUA;
		// as cidades do quadrado inteiro (no chunk, as das 9 células do meio; na câmera do /dd, as do quadrado grande)
		for (Povoado c : rodovias.povoados().nosPerto(Math.floorDiv(x0 + x1, 2), Math.floorDiv(z0 + z1, 2), Math.max(1, (Math.max(x1 - x0, z1 - z0) / 2 + 3000) / com.devilsden.ruinas.povoado.Povoados.CELULA_VILA + 1))) {
			if (c.tipo() != Povoados.Tipo.VILA && c.tipo() != Povoados.Tipo.METROPOLE) {
				continue;
			}
			double dx = Math.max(0, Math.max(x0 - a - c.x(), c.x() - x1 - a));
			double dz = Math.max(0, Math.max(z0 - a - c.z(), c.z() - z1 - a));
			if (Math.hypot(dx, dz) > c.raio() + 24) {
				continue;
			}
			for (Carro v : dosPontos(rodovias, c)) {
				if (v.x() >= x0 - a && v.x() <= x1 + 1 + a && v.z() >= z0 - a && v.z() <= z1 + 1 + a) {
					l.add(v);
				}
			}
		}
		return l;
	}

	/** O rumo do jogo de quem olha para (dx, dz). */
	static final class Calcada3CRumos {
		private Calcada3CRumos() {
		}

		static float yaw(double dx, double dz) {
			return NaMineradora3C.rumoPara(dx, dz);
		}
	}
}
