package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.PrediosDoPresidio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A FRENTE DO HOSPITAL DA FRENTE 2C (a decoração parte 3, a onda 2, 30/10/2026): a ambulância que o NaFrente pôs no meio-fio (30% dos
 * hospitais) passa por três sorteios à parte (o SAL, pela semente do hospital: nenhum sorteio de antes muda; a ambulância de antes sai e a nova
 * entra no lugar dela, se cabe):
 * <ul>
 * <li>A MARQUISE (a lista §3.4, `socorro_na_marquise`, SA 37): em NA_MARQUISE delas, a ambulância de hoje (a van) vai para debaixo da marquise
 * das ambulâncias (o desenho do hospital de 18 de fundo ou mais: a laje no alto, os dois pilares), AO COMPRIDO dela, encostada na fachada (⚑ a
 * ficha pedia "de ré, a traseira a 1 bloco da porta": a van de 5,5 blocos não cabe de ré nos 4 de fundo do lote, e passaria da calçada).</li>
 * <li>A AMBULÂNCIA DE CAIXA (a lista §3.4, `ambulancia_de_caixa`, SA 40): a que fica no meio-fio vira a de caixa em CAIXA_NA_METROPOLE (e
 * CAIXA_NA_VILA), na mesma pose (o lugar e o rumo), se a pegada maior não encosta nos carros da rua nem nas reservas dela. As folhas de trás
 * fechadas ou abertas, a porta de correr aberta em 25%, de 0 a 3 armários de fora abertos, o giroflex em 80%, a maca dentro.</li>
 * <li>O SOCORRO INTERROMPIDO (SA 37): em SOCORRO delas (~2,4% dos hospitais), a porta de trás aberta (a van: o porta-malas; a de caixa: as duas
 * folhas, sem a maca: ela está no chão), a BOLSA DE RESGATE aberta no chão, atrás, e a MANCHA do socorro (Carga.Tipo.SOCORRO): o gancho para
 * a frente 2S pôr a maca de rodas (tombada ou de pé) e o cilindro de oxigênio; até ela, a decoração enche a mancha como a da bagagem.</li>
 * </ul>
 * Conta pura, guardada pelo hospital.
 */
public final class NoHospital {
	public static final long SAL = 0xCA77_0065L;
	static final double NA_MARQUISE = 0.40;
	static final double CAIXA_NA_METROPOLE = 0.35;
	static final double CAIXA_NA_VILA = 0.10;
	static final double SOCORRO = 0.08;

	/** A frente do hospital: os veículos (a lista do NaFrente com a troca), os miúdos (a bolsa do socorro) e a mancha do socorro (ou null). */
	public record Frente(List<Carro> veiculos, List<Miudos2C.Miudo> miudos, Carga.Mancha socorro, boolean naMarquise) {
	}

	private static final Map<Long, Frente> GUARDADOS = new ConcurrentHashMap<>();

	private NoHospital() {
	}

	static void esquecer() {
		GUARDADOS.clear();
	}

	/** A frente do hospital com a 2C (a lista do NaFrente: a ambulância; sem ela, a mesma lista). */
	public static Frente doPredio(Rodovias rodovias, Planta planta, Predio p, List<Carro> daFrente) {
		if (p.tipo() != Predio.Tipo.HOSPITAL || !RegraDa2C.ativa() || daFrente.isEmpty()) {
			return new Frente(daFrente, List.of(), null, false);
		}
		Frente g = GUARDADOS.get(p.semente());
		if (g != null) {
			return g;
		}
		if (GUARDADOS.size() > 2048) {
			GUARDADOS.clear();
		}
		Frente nova = sortear(rodovias, planta, p, daFrente);
		Frente antes = GUARDADOS.putIfAbsent(p.semente(), nova);
		return antes != null ? antes : nova;
	}

	static Frente sortear(Rodovias rodovias, Planta planta, Predio p, List<Carro> daFrente) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL));
		boolean marquise = r.nextDouble() < NA_MARQUISE;
		double uCaixa = r.nextDouble();
		boolean socorro = r.nextDouble() < SOCORRO;
		long sv = r.nextLong();
		Carro amb = daFrente.get(0);
		Frota.Cidade cidade = NoPatioDaDelegacia.cidadeDa(planta, p.semente());
		SplittableRandom q = new SplittableRandom(Povoados.mistura(sv));
		Carro nova = null;
		boolean naMarquise = false;
		if (marquise) {
			nova = naMarquise(p, rodovias.volume(p, planta.explosoes()), amb);
			naMarquise = nova != null;
		}
		if (nova == null && uCaixa < (cidade.metropole() ? CAIXA_NA_METROPOLE : CAIXA_NA_VILA)) {
			Carro caixa = deCaixa(amb, cidade, q, socorro);
			if (cabeNaRua(rodovias, p, caixa)) {
				nova = caixa;
			}
		}
		if (nova == null) {
			nova = amb;
		}
		if (socorro && nova.tipo() == TipoDeCarro.AMBULANCIA) {
			nova = nova.comEstado(nova.vidro(), 2, -1, nova.amassado());
		}
		List<Carro> veiculos = new ArrayList<>(daFrente);
		veiculos.set(0, nova);
		List<Miudos2C.Miudo> miudos = new ArrayList<>();
		Carga.Mancha mancha = null;
		if (socorro) {
			// atrás da ambulância, a 1 bloco da traseira: a bolsa e a mancha
			double yaw = Math.toRadians(nova.rumo());
			double fx = -Math.sin(yaw);
			double fz = Math.cos(yaw);
			double atras = nova.tipo().comprimento / 32.0 + 0.9;
			double bx = nova.x() - fx * atras;
			double bz = nova.z() - fz * atras;
			int y = (int) Math.floor(nova.chao() + 0.01);
			int forma = q.nextDouble() < 0.6 ? 1 : q.nextBoolean() ? 0 : 2;
			miudos.add(new Miudos2C.Miudo((int) Math.floor(bx - fz * 0.7), y, (int) Math.floor(bz + fx * 0.7), Miudos2C.Coisa.BOLSA_DE_RESGATE, forma,
					q.nextInt(4), Resgates.rumoDoBloco(nova.rumo())));
			mancha = new Carga.Mancha(bx, bz, 1.5, Carga.Tipo.SOCORRO, q.nextLong(), List.of());
		}
		return new Frente(List.copyOf(veiculos), List.copyOf(miudos), mancha, naMarquise);
	}

	/** A ambulância de caixa no lugar da de hoje: a mesma pose, a pintura da ambulância de caixa, os acessórios sorteados. */
	static Carro deCaixa(Carro amb, Frota.Cidade cidade, SplittableRandom q, boolean socorro) {
		TipoDeCarro t = TipoDeCarro.AMBULANCIA_DE_CAIXA;
		Pinturas.Pintura p = Pinturas.ambulanciaDeCaixa(cidade.semente(), false, q);
		boolean abertas = socorro || amb.portaAberta() == 2 || q.nextDouble() < 0.3;
		int ex = abertas ? t.bit("folhas_abertas") : t.bit("folhas_fechadas");
		ex |= q.nextDouble() < 0.25 ? t.bit("porta_lateral_aberta") : t.bit("porta_lateral_fechada");
		int armarios = q.nextDouble() < 0.5 ? 0 : 1 + q.nextInt(3);
		for (int k = 1; k <= armarios; k++) {
			ex |= t.bit("armario_" + k);
		}
		ex |= q.nextDouble() < 0.8 ? t.bit("giroflex") : 0;
		ex |= socorro ? 0 : t.bit("maca");
		return new Carro(t, amb.x(), amb.z(), amb.chao(), amb.rumo(), amb.inclinacao(), amb.rolagem(), amb.apoio(), p.cor(), p.cor2(), amb.ferrugem(),
				amb.vidro(), amb.rodas(), -1, -1, t.filtrar(amb.amassado()), ex, 0, amb.semente());
	}

	/** A ambulância de caixa na rua da fachada: sem encostar nos carros nem nas reservas dos trechos perto (a mesma conta do camburão). */
	static boolean cabeNaRua(Rodovias rodovias, Predio p, Carro c) {
		if (!Pegada.temMeio(c)) {
			return false;
		}
		int[] m = NaFrente.fachada(p);
		List<Trecho> ruas = rodovias.trechosPerto(m[0] - 12, m[1] - 12, m[0] + 12, m[1] + 12);
		List<Carro> outros = new ArrayList<>();
		for (Trecho t : ruas) {
			outros.addAll(Frota.daEstrada(rodovias, t));
			com.devilsden.ruinas.estrada.Sinalizacao s = rodovias.sinalizacaoDe(t);
			List<double[]> res = new ArrayList<>(s != null ? s.reservas(t) : List.of());
			res.addAll(rodovias.reservasDosBloqueios(t));
			if (Frota.encosta(c, t, res)) {
				return false;
			}
		}
		return !NaFrente.encostaEmAlgum(c, outros);
	}

	/**
	 * A van debaixo da marquise das ambulâncias (o desenho do hospital: a laje em y 4 de meio − 3 a meio + 3 e de 0 a 3 de fundo, os pilares em
	 * meio ± 3 na fileira 0): ao comprido da fachada, de z 1 a 3 (a lateral a 1 da fachada), no meio; só se a laje e os pilares estão de pé no
	 * mundo (o Volume com o estrago) e a van cabe no desenho (Vagas.cabe). Null se não serve.
	 */
	static Carro naMarquise(Predio p, Volume v, Carro amb) {
		boolean troca = p.frente() == Predio.Frente.LESTE || p.frente() == Predio.Frente.OESTE;
		int wd = troca ? p.profundidade() : p.largura();
		int dd = troca ? p.largura() : p.profundidade();
		if (dd < 18) {
			return null;
		}
		int bx0 = 1;
		int bx1 = wd - 2;
		int meio = (bx0 + bx1) / 2;
		for (int x = meio - 2; x <= meio + 2; x++) {
			if (em(p, v, x, 4, 2) != Peca.LAJE) {
				return null;
			}
		}
		if (!em(p, v, meio - 3, 2, 0).solida() || !em(p, v, meio + 3, 2, 0).solida()) {
			return null;
		}
		// o meio da van no desenho: (meio + 0,5, 2,0); o rumo pela direção do eixo x do desenho no mundo
		double[] a = centro(p, meio, 1);
		double[] b = centro(p, meio, 2);
		double[] e = centro(p, meio + 1, 1);
		double cx = (a[0] + b[0]) / 2;
		double cz = (a[1] + b[1]) / 2;
		double dx = e[0] - a[0];
		double dz = e[1] - a[1];
		for (int sentido : new int[] {1, -1}) {
			float rumo = Trens.rumo(dx * sentido, dz * sentido);
			Carro c = new Carro(amb.tipo(), cx, cz, p.piso() + 1, rumo, 0, 0, Postura.Apoio.CHAO, amb.cor(), amb.cor2(), amb.ferrugem(), amb.vidro(),
					amb.rodas(), -1, -1, amb.amassado(), amb.extras(), 0, amb.semente());
			if (Pegada.temMeio(c) && Vagas.cabe(c, p, v, List.of())) {
				return c;
			}
		}
		return null;
	}

	private static Peca em(Predio p, Volume v, int xd, int y, int zd) {
		int[] w = PrediosDoPresidio.noMundo(p, xd, zd);
		return v.em(w[0] - p.x0(), y, w[1] - p.z0());
	}

	private static double[] centro(Predio p, int xd, int zd) {
		int[] w = PrediosDoPresidio.noMundo(p, xd, zd);
		return new double[] {w[0] + 0.5, w[1] + 0.5};
	}

	/** Os miúdos (a bolsa de resgate do socorro) dos hospitais perto que caem no chunk. */
	static List<Miudos2C.Miudo> miudosPerto(Rodovias rodovias, int x0, int z0) {
		List<Miudos2C.Miudo> saida = new ArrayList<>();
		if (!RegraDa2C.ativa()) {
			return saida;
		}
		for (Planta planta : rodovias.plantasPerto(x0, z0, x0 + 15, z0 + 15)) {
			for (Predio p : planta.predios()) {
				if (p.tipo() == Predio.Tipo.HOSPITAL && p.encosta(x0, z0, x0 + 15, z0 + 15, 16)) {
					for (Miudos2C.Miudo m : doPredio(rodovias, planta, p, NaFrente.doPredio(rodovias, p)).miudos()) {
						if (m.x() >= x0 && m.x() <= x0 + 15 && m.z() >= z0 && m.z() <= z0 + 15) {
							saida.add(m);
						}
					}
				}
			}
		}
		return saida;
	}

	/** As manchas do socorro dos hospitais perto do chunk (o gancho da decoração: Carga.manchasPerto). */
	static List<Carga.Mancha> manchasPerto(Rodovias rodovias, int x0, int z0) {
		List<Carga.Mancha> saida = new ArrayList<>();
		if (!RegraDa2C.ativa()) {
			return saida;
		}
		for (Planta planta : rodovias.plantasPerto(x0, z0, x0 + 15, z0 + 15)) {
			for (Predio p : planta.predios()) {
				if (p.tipo() == Predio.Tipo.HOSPITAL && p.encosta(x0, z0, x0 + 15, z0 + 15, 16)) {
					Carga.Mancha m = doPredio(rodovias, planta, p, NaFrente.doPredio(rodovias, p)).socorro();
					if (m != null) {
						saida.add(m);
					}
				}
			}
		}
		return saida;
	}
}
