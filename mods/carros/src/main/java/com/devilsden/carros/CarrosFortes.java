package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados.Via;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * O CARRO-FORTE DA FRENTE 3C (a decoração parte 3, a onda 3, 31/10/2026; a linha carro_forte da lista, LA 23): o caminhão blindado de valores,
 * sem logo nem letra, nas cores 50/30/20 (o cinza, o branco, o preto) com a faixa escura.
 * <ul>
 * <li>na FRENTE DO BANCO (em 20% dos bancos, no meio-fio da rua da fachada, como a viatura na delegacia): parado inteiro, ou com a PORTA DE
 * TRÁS ABERTA e os MALOTES no piso e no chão atrás;</li>
 * <li>a CENA DO ARROMBADO NA RODOVIA (raríssima: 1 caminhão sozinho de rodas da Frota da rodovia em ~140 vira o carro-forte, no lugar dele:
 * λ medido no Frente3CTest): a PORTA DE TRÁS ARRANCADA (a peça solta no chão, a 1 a 3 blocos: o JuntoDosCarros, no chão que o mundo tem), a
 * lateral rasgada, o QUEIMADO estático em volta da porta, os FUROS DE BALA, as CÉDULAS e os malotes no chão de topo inteiro atrás (os miúdos:
 * a nota de dinheiro do lab/gera_miudos_3c.py), em 40% a VIATURA batida atrás; capotado no acostamento em 15%. Nenhuma arma.</li>
 * </ul>
 */
public final class CarrosFortes {
	public static final long SAL_DO_BANCO = 0xCA77_0073L;
	public static final long SAL_DA_ESTRADA = 0xCA77_0074L;
	static final double NO_BANCO = 0.2;
	/** A parte dos caminhões sozinhos de rodas da rodovia que vira o arrombado. */
	static final double ARROMBADO = 1 / 140.0;
	private static final int[] CORES = {0x8C8E8E, 0xD8D6CE, 0x2E2F31};
	private static final Map<Long, Cena> DA_RODOVIA = new ConcurrentHashMap<>();

	/** A cena do arrombado: o carro-forte (no lugar do caminhão 'sai'), a viatura, a porta solta (os lugares) e os miúdos. */
	public record Cena(long sai, Carro carroForte, Carro viatura, JuntoDosCarros.Solta porta, List<Miudos2C.Miudo> miudos) {
	}

	private CarrosFortes() {
	}

	static void esquecer() {
		DA_RODOVIA.clear();
	}

	/** A pintura do carro-forte: a cor (50, 30, 20%; com o tom, Veiculos3C.tom) e a faixa escura. */
	static Carro pintado(Carro c, SplittableRandom q, int extras) {
		double u = q.nextDouble();
		int k = u < 0.5 ? 0 : u < 0.8 ? 1 : 2;
		return c.comPintura(Veiculos3C.tom(CORES[k], q), k == 2 ? 0x5A5C5E : 0x2E3032, extras);
	}

	// ============================================================================================ na frente do banco
	/** O carro-forte na frente do banco (zero ou um). Conta pura pelo prédio. */
	public static List<Carro> doBanco(Rodovias rodovias, Predio p) {
		if (!RegraDa3C.ativa() || p.tipo() != Predio.Tipo.BANCO) {
			return List.of();
		}
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL_DO_BANCO));
		if (r.nextDouble() >= NO_BANCO) {
			return List.of();
		}
		TipoDeCarro tipo = TipoDeCarro.CARRO_FORTE;
		int[] m = NaFrente.fachada(p);
		Trecho rua = null;
		Povoados.Posicao pos = null;
		for (Trecho t : rodovias.trechosPerto(m[0] - 14, m[1] - 14, m[0] + 14, m[1] + 14)) {
			if (!t.rua()) {
				continue;
			}
			Povoados.Posicao q = Povoados.posicao(t, m[0] + 0.5, m[1] + 0.5);
			if (q == null || Math.abs(q.lado()) > 12 || q.estacao() < 6 || q.estacao() > t.comprimento() - 6) {
				continue;
			}
			double[] dir = Povoados.direcaoNaEstacao(t, q.estacao());
			if (Math.abs(dir[0] * m[2] + dir[1] * m[3]) > 0.3) {
				continue;
			}
			if (pos == null || Math.abs(q.lado()) < Math.abs(pos.lado())) {
				rua = t;
				pos = q;
			}
		}
		if (rua == null) {
			return List.of();
		}
		Via via = rua.via();
		int ladoDoPredio = pos.lado() >= 0 ? 1 : -1;
		double lado = ladoDoPredio * (via == Via.AVENIDA ? Math.min(4.4, via.meiaPista - tipo.largura / 32.0 - 0.1)
				: Math.min(1.55, via.meiaPista - tipo.largura / 32.0 + 0.05));
		boolean aberta = r.nextDouble() < 0.4;
		Frota.Sorteio so = Frota.sorteio(r, 0, false);
		so = new Frota.Sorteio(so.cor(), so.cor2(), so.ferrugem(), so.vidro(), 0, aberta ? 2 : -1, -1, 0, false, so.giro(), so.semente());
		List<Carro> outros = new ArrayList<>(Frota.daEstrada(rodovias, rua));
		List<double[]> reservas = new ArrayList<>(rodovias.sinalizacaoDe(rua) != null ? rodovias.sinalizacaoDe(rua).reservas(rua) : List.of());
		Frota.Cidade cidade = Frota.cidade(rodovias, rua);
		for (double passo : new double[] {0, 5, -5, 10, -10}) {
			Carro c = Frota.naPista(rua, rodovias.greide(), rodovias.desgaste(), so, tipo, pos.estacao() + passo, lado, ladoDoPredio,
					via == Via.AVENIDA ? Mistura.Lugar.AVENIDA : Mistura.Lugar.RUA_METROPOLE, cidade);
			if (c == null || Frota.encosta(c, rua, reservas) || NaFrente.encostaEmAlgum(c, outros)) {
				continue;
			}
			return List.of(pintado(c, r, aberta ? tipo.bit("malotes") : 0));
		}
		return List.of();
	}

	/** Os carros-fortes dos bancos cujo meio fica no retângulo (alargado). */
	public static List<Carro> dosBancosPerto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Carro> l = new ArrayList<>();
		if (!RegraDa3C.ativa()) {
			return l;
		}
		int a = 12 + TipoDeCarro.ALCANCE;
		for (Planta planta : rodovias.plantasPerto(x0 - a, z0 - a, x1 + a, z1 + a)) {
			for (Predio p : planta.predios()) {
				if (p.tipo() != Predio.Tipo.BANCO || !p.encosta(x0, z0, x1, z1, a)) {
					continue;
				}
				int b = TipoDeCarro.ALCANCE;
				for (Carro c : doBanco(rodovias, p)) {
					if (c.x() >= x0 - b && c.x() <= x1 + 1 + b && c.z() >= z0 - b && c.z() <= z1 + 1 + b) {
						l.add(c);
					}
				}
			}
		}
		return l;
	}

	// ============================================================================================ o arrombado na rodovia
	/** A viatura batida atrás do arrombado (a lista §3.11 da 3C: 40%; o capotado nunca). */
	static final double VIATURA_ATRAS = 0.4;

	/** É o caminhão da troca: o sozinho de rodas da rodovia, do tamanho do carro-forte ou maior, com o dado dele abaixo da parte. */
	static boolean daTroca(Carro c) {
		boolean tipo = c.tipo() == TipoDeCarro.CAMINHAO_BAU || c.tipo() == TipoDeCarro.CAMINHAO_ABERTO || c.tipo() == TipoDeCarro.CAMINHAO_TANQUE
				|| c.tipo() == TipoDeCarro.BASCULANTE;
		return tipo && c.fila() == 0 && c.deRodas() && new SplittableRandom(Povoados.mistura(c.semente() ^ SAL_DA_ESTRADA)).nextDouble() < ARROMBADO;
	}

	/**
	 * As cenas do arrombado da rodovia 't' (zero, uma, raramente duas), sorteadas uma vez e guardadas: as do plano (doPlano) cujo carro-forte
	 * fica no pedaço de pé da rodovia (dePe).
	 */
	public static List<Cena> daRodovia(Rodovias rodovias, Trecho t) {
		List<Cena> l = new ArrayList<>();
		for (Cena c : doPlano(rodovias, t)) {
			if (!RegraDaAutoauditoria.ativa() || dePe(rodovias, t, c.carroForte())) {
				l.add(c);
			}
		}
		return l;
	}

	/**
	 * O carro-forte no pedaço de pé da rodovia (a autoauditoria final da decoração parte 3, 13/11/2026, o item B.2): a rodovia que chega numa
	 * metrópole termina na primeira rua dela (Rodovias.faixaConstruida), e a Frota não põe carro no pedaço de fora; o arrombado nascia ali, no
	 * lote ou na calçada da beira da metrópole, em 5 de 37 cenas (13,5%; a medida da 2ª parte da 4C). Pelo chunk do meio do carro-forte, a mesma
	 * conta do Frota.perto, do Resgates.perto e do Busca4C2.
	 */
	static boolean dePe(Rodovias rodovias, Trecho t, Carro c) {
		int x0 = Math.floorDiv((int) Math.floor(c.x()), 16) * 16;
		int z0 = Math.floorDiv((int) Math.floor(c.z()), 16) * 16;
		double[] faixa = rodovias.faixaConstruida(t, x0, z0, x0 + 15, z0 + 15);
		if (faixa == null) {
			return true;
		}
		Povoados.Posicao pos = Povoados.posicao(t, c.x(), c.z());
		return pos == null || pos.estacao() >= faixa[0] && pos.estacao() <= faixa[1];
	}

	/** As cenas do PLANO da rodovia, antes do corte do pedaço de pé (o de antes da B.2: o teste prova que só as de fora saem). */
	static List<Cena> doPlano(Rodovias rodovias, Trecho t) {
		if (!RegraDa3C.ativa() || t.rua() || t.ferrovia()) {
			return List.of();
		}
		List<Cena> l = new ArrayList<>();
		for (Carro c : Frota.daEstrada(rodovias, t)) {
			if (!daTroca(c)) {
				continue;
			}
			if (DA_RODOVIA.size() > 4096) {
				DA_RODOVIA.clear();
			}
			// ⛑ 10/11/2026 (a 2ª parte da 4C): a chave lembra a RegraDa4C2 (a viatura atrás tenta mais lugares com ela; a conta guardada de uma
			// regra não serve à outra)
			Cena cena = DA_RODOVIA.computeIfAbsent(c.semente() ^ (RegraDa4C2.ativa() ? 0x4C2L : 0), k -> cena(rodovias, t, c));
			if (cena != null && cena.carroForte() != null) {
				l.add(cena);
			}
		}
		return l;
	}

	private static Cena cena(Rodovias rodovias, Trecho t, Carro antes) {
		TipoDeCarro tipo = TipoDeCarro.CARRO_FORTE;
		SplittableRandom q = new SplittableRandom(Povoados.mistura(antes.semente() ^ SAL_DA_ESTRADA ^ 0xF07EL));
		boolean capotado = q.nextDouble() < 0.15;
		// ⛑ 05/11/2026 (o conserto das respostas do dono: as poses que abrem o carro-forte): o capotado não leva os malotes no baú (de cabeça
		// para baixo, ficavam colados no piso, que vira o teto: no ar); os dele estão no chão, com as cédulas. O dado é tirado do mesmo jeito
		int extras = tipo.bit("furos") | (q.nextDouble() < 0.6 ? tipo.bit("queimado") : 0) | (q.nextDouble() < 0.5 ? tipo.bit("lateral_rasgada") : 0)
				| (q.nextDouble() < 0.5 && !capotado ? tipo.bit("malotes") : 0);
		Carro c = new Carro(tipo, antes.x(), antes.z(), antes.chao(), antes.rumo(), 0, capotado ? 180 : 0, Postura.Apoio.CHAO, 0, 0,
				Math.max(2, antes.ferrugem()), q.nextDouble() < 0.6 ? 1 : 2, 0, -1, -1, 0, 0, 0, antes.semente());
		c = Frota.assentarNaPista(c, t, rodovias.greide(), rodovias.desgaste());
		if (c == null) {
			return new Cena(antes.semente(), null, null, null, List.of());
		}
		c = pintado(c, q, extras);
		// a porta de trás arrancada, deitada atrás, a 1 a 3 blocos (os lugares: o mundo escolhe o primeiro que serve)
		double[] f = Postura.matriz(c).noMundo(0, 0, 1);
		double[] o = Postura.matriz(c).noMundo(0, 0, 0);
		double tx = f[0] - o[0];
		double tz = f[2] - o[2];
		List<Carro> lugares = new ArrayList<>();
		for (double d : new double[] {4.6, 5.4, 6.2, 4.6}) {
			double lat = (lugares.size() - 1.5) * 0.7;
			double x = c.x() + tx * d - tz * lat;
			double z = c.z() + tz * d + tx * lat;
			lugares.add(new Carro(TipoDeCarro.PECA_PORTA_DO_CARRO_FORTE, x, z, c.chao(), (float) (c.rumo() + q.nextInt(50) - 25), 0, 0, Postura.Apoio.CHAO,
					c.cor(), -1, c.ferrugem(), 0, 0, -1, -1, 0, 0, 0, c.semente() ^ 0xD00AL));
		}
		// a viatura batida atrás (40%): na pista, 7,5 blocos atrás, a frente amassada
		Carro viatura = null;
		Povoados.Posicao pos = Povoados.posicao(t, c.x(), c.z());
		if (!capotado && pos != null && q.nextDouble() < VIATURA_ATRAS) {
			double[] dir = Povoados.direcaoNaEstacao(t, pos.estacao());
			int sentido = dir[0] * tx + dir[1] * tz > 0 ? -1 : 1;
			Frota.Sorteio so = Frota.sorteio(q, 0, false);
			so = new Frota.Sorteio(so.cor(), so.cor2(), so.ferrugem(), 1, 0, 0, -1, 0, false, so.giro(), so.semente());
			Carro v = Frota.naPista(t, rodovias.greide(), rodovias.desgaste(), so, TipoDeCarro.POLICIA, pos.estacao() - sentido * 7.5, pos.lado(), sentido,
					Mistura.Lugar.RODOVIA, Frota.cidade(rodovias, t));
			if (v != null && !NaFrente.encostaEmAlgum(v, List.of(c)) && !NaFrente.encostaEmAlgum(v, Frota.daEstrada(rodovias, t))) {
				viatura = v.comAmassado(Amassado.com(v.amassado(), Amassado.Zona.FRENTE, 2));
			}
			// ⛑ 10/11/2026 (a 2ª parte da 4C, o corte da 3C: "0 em 2 na amostra"; a RegraDa4C2): a lista da Frota ainda tem o caminhão que o
			// carro-forte trocou (o baú e o tanque, de 152 px, passam meio bloco da traseira dele): sem ele na conta, e mais para trás, na mesma
			// faixa, se ali não cabe; o mesmo sorteio da viatura (a cor, a ferrugem), nenhum dado a mais do 'q'
			if (viatura == null && RegraDa4C2.ativa()) {
				List<Carro> semOAntes = new ArrayList<>();
				for (Carro outro : Frota.daEstrada(rodovias, t)) {
					if (outro.semente() != antes.semente()) {
						semOAntes.add(outro);
					}
				}
				for (double atras : new double[] {7.5, 8.5, 9.5, 11}) {
					Carro w = Frota.naPista(t, rodovias.greide(), rodovias.desgaste(), so, TipoDeCarro.POLICIA, pos.estacao() - sentido * atras, pos.lado(),
							sentido, Mistura.Lugar.RODOVIA, Frota.cidade(rodovias, t));
					if (w != null && !NaFrente.encostaEmAlgum(w, List.of(c)) && !NaFrente.encostaEmAlgum(w, semOAntes)) {
						viatura = w.comAmassado(Amassado.com(w.amassado(), Amassado.Zona.FRENTE, 2));
						break;
					}
				}
			}
		}
		// as cédulas e os malotes no chão de topo inteiro atrás (a pista sobe em meia laje: o miúdo só no acostamento e no chão de fora)
		List<Miudos2C.Miudo> miudos = new ArrayList<>();
		int n = 5 + q.nextInt(6);
		for (int i = 0; i < n * 3 && miudos.size() < n; i++) {
			double d = 3.5 + q.nextDouble() * 5;
			double lat = (q.nextDouble() - 0.5) * 6;
			int bx = (int) Math.floor(c.x() + tx * d - tz * lat);
			int bz = (int) Math.floor(c.z() + tz * d + tx * lat);
			Integer y = Resgates.chaoInteiro(t, rodovias.greide(), bx, bz);
			if (y == null) {
				continue;
			}
			boolean malote = q.nextDouble() < 0.18;
			miudos.add(new Miudos2C.Miudo(bx, y, bz, malote ? Miudos2C.Coisa.MALOTE : Miudos2C.Coisa.CEDULAS, malote ? 2 : q.nextDouble() < 0.6 ? 0 : 2,
					q.nextInt(4), q.nextInt(4)));
		}
		return new Cena(antes.semente(), c, viatura, new JuntoDosCarros.Solta(List.copyOf(lugares)), List.copyOf(miudos));
	}

	/** As cenas das rodovias que encostam no retângulo (o carro-forte no retângulo alargado). */
	public static List<Cena> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Cena> l = new ArrayList<>();
		if (!RegraDa3C.ativa()) {
			return l;
		}
		int a = TipoDeCarro.ALCANCE + 8;
		for (Trecho t : rodovias.trechosPerto(x0 - a, z0 - a, x1 + a, z1 + a)) {
			for (Cena c : daRodovia(rodovias, t)) {
				Carro v = c.carroForte();
				if (v.x() >= x0 - a && v.x() <= x1 + 1 + a && v.z() >= z0 - a && v.z() <= z1 + 1 + a) {
					l.add(c);
				}
			}
		}
		return l;
	}
}
