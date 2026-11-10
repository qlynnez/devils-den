package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A BICICLETA INFANTIL NA CALÇADA (a decoração parte 3, a onda 4, a frente 4C, 05/11/2026; a lista §3.10, `bicicleta_infantil`, RU 16: "as
 * calçadas da vila, as praças, a frente da escola · rara"), sorteada uma vez por rua (o SAL), depois dos de antes, da parte 3 e da 3C (a Frota
 * da rua, os da calçada, a carroça e a bicicleta no poste: nenhum anda), pelas travas da calçada de sempre (NaCalcada.naCalcadaDaParte3: a
 * calçada da própria rua, a laje, o mobiliário, a esquina, o poste). Proposta do agente, os números da ficha RU 16:
 * <ul>
 * <li>na RUA DA VILA: uma a cada ~1.200 blocos de rua (Poisson; ⛑ 06/11/2026, o julgamento da 4C: com 1/350 eram 13,5 por 10 km, rara não);
 * na metrópole, a calçada da rua não é lugar dela (o julgamento: "cada item só nos lugares da lista dele"); na FRENTE DA ESCOLA (da vila e
 * da metrópole), em NA_ESCOLA das escolas, no meio da fachada, na calçada da rua dela. A praça da vila ficou de fora (o relatório da 4C: o
 * lote PRACA fica entre as rodovias que chegam no centro, sem calçada de rua; na amostra, 0 de 123);</li>
 * <li>DE PÉ NAS RODINHAS (55%: a única bicicleta que fica de pé sozinha), APOIADA NUMA RODINHA (20%: tombada de leve para um lado) ou TOMBADA SEM
 * UMA RODINHA (25%: deitada, a do lado de baixo arrancada); com a cestinha em 30%; as 5 cores (o rosa, o azul, o vermelho, o verde, o roxo),
 * no tom de cada uma.</li>
 * </ul>
 * A encostada no muro ficou de fora (o relatório da 4C). Conta pura, guardada.
 */
public final class Calcada4C {
	public static final long SAL = 0xCA77_0089L;
	static final double POR_BLOCO_VILA = 1 / 1200.0;
	static final double NA_ESCOLA = 0.35;
	private static final int[] CORES = {0xD86A9A, 0x3A8AD0, 0xD8402A, 0x8AC040, 0x8A5AC0};

	/** A bicicleta, a cena dela ("de_pe", "apoiada", "tombada") e o onde ("rua", a calçada da vila; "escola", a frente dela). */
	public record Item(Carro carro, String cena, String onde) {
	}

	private static final Map<Long, List<Item>> GUARDADOS = new ConcurrentHashMap<>();

	private Calcada4C() {
	}

	static void esquecer() {
		GUARDADOS.clear();
	}

	/** As bicicletas da rua 't', sorteadas uma vez e guardadas. */
	public static List<Item> daRua(Rodovias rodovias, Trecho t) {
		if (!t.rua() || !RegraDa4C.ativa()) {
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

	/** As bicicletas das ruas que encostam no retângulo (o meio no retângulo alargado). */
	public static List<Item> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Item> l = new ArrayList<>();
		if (!RegraDa4C.ativa()) {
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

	private static List<Item> sortear(Rodovias rodovias, Trecho t) {
		NaCalcada.Bairro b = NaCalcada.bairro(rodovias, t);
		if (b == null) {
			return List.of();
		}
		List<Carro> outros = new ArrayList<>(Frota.daEstrada(rodovias, t));
		outros.addAll(NaCalcada.daParte3(rodovias, t));
		if (RegraDa3C.ativa()) {
			for (Calcada3C.Item it : Calcada3C.daRua(rodovias, t)) {
				outros.add(it.carro());
			}
		}
		SplittableRandom r = new SplittableRandom(Povoados.mistura(t.semente() ^ SAL));
		List<double[]> lugares = new ArrayList<>();
		int n = b.metropole() ? 0 : NaCalcada.poisson(r, t.comprimento() * POR_BLOCO_VILA);
		for (int i = 0; i < n; i++) {
			lugares.add(new double[] {r.nextDouble() * t.comprimento(), r.nextBoolean() ? 1 : -1, 0});
		}
		// a frente da escola: o meio da fachada, na calçada do lado dela
		int x0 = (int) Math.min(t.a().x(), t.b().x()) - 14;
		int z0 = (int) Math.min(t.a().z(), t.b().z()) - 14;
		int x1 = (int) Math.max(t.a().x(), t.b().x()) + 14;
		int z1 = (int) Math.max(t.a().z(), t.b().z()) + 14;
		for (Planta planta : rodovias.plantasPerto(x0, z0, x1, z1)) {
			for (Predio p : planta.predios()) {
				if (p.tipo() != Predio.Tipo.ESCOLA) {
					continue;
				}
				int[] m = NaFrente.fachada(p);
				Povoados.Posicao pos = Povoados.posicao(t, m[0] + 0.5, m[1] + 0.5);
				SplittableRandom q = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL));
				if (pos == null || Math.abs(pos.lado()) > 12 || q.nextDouble() >= NA_ESCOLA) {
					continue;
				}
				double[] dir = Povoados.direcaoNaEstacao(t, pos.estacao());
				if (Math.abs(dir[0] * m[2] + dir[1] * m[3]) > 0.3) {
					continue;
				}
				lugares.add(new double[] {pos.estacao() + (q.nextDouble() - 0.5) * 4, pos.lado() >= 0 ? 1 : -1, 1});
			}
		}
		List<Item> itens = new ArrayList<>();
		for (double[] l : lugares) {
			SplittableRandom q = new SplittableRandom(r.nextLong());
			Object[] molde = bicicleta(q);
			Carro m0 = (Carro) molde[0];
			int sentido = q.nextBoolean() ? 1 : -1;
			double giro = (q.nextDouble() * 2 - 1) * 25;
			double meio = 0.2 + q.nextDouble() * 0.6;
			Carro c = NaCalcada.naCalcadaDaParte3(rodovias, t, b, l[0], (int) l[1], sentido, giro, meio, m0, outros);
			if (c == null) {
				continue;
			}
			outros.add(c);
			itens.add(new Item(c, (String) molde[1], l[2] > 0 ? "escola" : "rua"));
		}
		return List.copyOf(itens);
	}

	/** A bicicleta pelo sorteio: a cena, a cor no tom, a cestinha, as rodinhas. {o molde, a cena}. */
	static Object[] bicicleta(SplittableRandom q) {
		TipoDeCarro t = TipoDeCarro.BICICLETA_INFANTIL;
		double u = q.nextDouble();
		boolean direita = q.nextBoolean();
		int cor = Veiculos3C.tom(CORES[q.nextInt(CORES.length)], q);
		int e = t.bit("rodinha_e") | t.bit("rodinha_d") | (q.nextDouble() < 0.3 ? t.bit("cestinha") : 0);
		int ferrugem = 1 + q.nextInt(3);
		float rolagem;
		String cena;
		if (u < 0.55) {
			rolagem = 0;
			cena = "de_pe";
		} else if (u < 0.75) {
			rolagem = direita ? 7 : -7;
			cena = "apoiada";
		} else {
			// deitada do lado direito (+): a rodinha da direita, a de baixo, arrancada
			rolagem = direita ? 84 : -84;
			e &= ~t.bit(direita ? "rodinha_d" : "rodinha_e");
			cena = "tombada";
		}
		Carro c = new Carro(t, 0, 0, 0, 0, 0, rolagem, Postura.Apoio.CHAO, cor, -1, ferrugem, 0, 0, -1, -1, 0, e, 0, q.nextLong());
		return new Object[] {c, cena};
	}
}
