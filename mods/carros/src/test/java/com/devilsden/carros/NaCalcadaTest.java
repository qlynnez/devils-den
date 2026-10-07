package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.PostesDeLuz;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * As motos e as bicicletas na calçada (NaCalcada, o pedido do dono de 07/10/2026): de vez em quando, em cima da calçada
 * da própria rua, na altura dela, longe dos postes de luz e do mobiliário das ruas (e do piso dele), sem encostar em
 * outro veículo, espalhadas ao longo da quadra, e a mesma conta dá as mesmas. Na metrópole de raio 460 e nas 13 vilas do
 * SinalizacaoTest. A calçada é contada inteira: as duas, o comprimento das ruas duas vezes.
 */
class NaCalcadaTest {
	private static final double[] PESOS = {25, 25, 25, 25};

	/** Uma cidade: as ruas, o terreno, o estrago, o mobiliário, a cidade da Frota e o bairro. */
	private record Cidade(String nome, List<Trecho> ruas, Greide g, Desgaste d, Sinalizacao sinais, Frota.Cidade cidade, NaCalcada.Bairro bairro) {
		/** As colunas "x,z" do piso do mobiliário (a PLATAFORMA e a SAPATA: a laje vira a calçada inteira ou o concreto). */
		Set<String> pisos() {
			Set<String> pisos = new HashSet<>();
			for (Sinalizacao.Objeto o : this.sinais.objetos()) {
				for (Sinalizacao.Bloco b : o.blocos()) {
					if (b.coisa() == Sinalizacao.Coisa.PLATAFORMA || b.coisa() == Sinalizacao.Coisa.SAPATA) {
						pisos.add(b.x() + "," + b.z());
					}
				}
			}
			return pisos;
		}
	}

	private static List<Cidade> cidades() {
		List<Cidade> cidades = new ArrayList<>();
		Povoados sal = new Povoados(91, (x, z) -> false);
		Povoado metro = new Povoado(Povoados.Tipo.METROPOLE, 5000, -3000, 460, 777);
		Trecho rodovia = sal.trecho(new Povoado(Povoados.Tipo.VILA, 8000, -6000, 120, 3), metro);
		Greide gm = new Greide((x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
		Desgaste dm = new Desgaste(sal);
		PlantaDaMetropole planta = PlantaDaMetropole.de(metro, sal, gm, List.of(rodovia), PESOS);
		Sinalizacao sinais = Sinalizacao.daMetropole(planta, sal, gm, dm, List.of(rodovia));
		cidades.add(new Cidade("metrópole", planta.ruas(), gm, dm, sinais, new Frota.Cidade(metro.semente(), true),
				NaCalcada.daMetropole(planta, List.of(rodovia), sinais)));
		Povoados salDaVila = new Povoados(77, (x, z) -> false);
		Greide gv = new Greide((x, z) -> 64 + (int) (6 * Math.sin(x / 40.0) + 5 * Math.cos(z / 55.0)));
		Desgaste dv = new Desgaste(salDaVila);
		for (int i = -1; i < 12; i++) {
			Povoado vila = i < 0 ? new Povoado(Povoados.Tipo.VILA, 1000, 2000, 130, 4242)
					: new Povoado(Povoados.Tipo.VILA, 1000 + i * 4096, 2000, 100 + i * 4, 4242 + i);
			List<Trecho> rodovias = i < 0 ? List.of(salDaVila.trecho(new Povoado(Povoados.Tipo.VILA, -1500, 300, 100, 1), vila)) : List.of();
			PlantaDaVila pv = PlantaDaVila.de(vila, salDaVila, gv, rodovias, PESOS);
			Sinalizacao sv = Sinalizacao.daVila(pv, salDaVila, gv, dv, rodovias);
			cidades.add(new Cidade("vilas", pv.ruas(), gv, dv, sv, new Frota.Cidade(vila.semente(), false), NaCalcada.daVila(pv, rodovias, sv)));
		}
		return cidades;
	}

	/** Onde a calçada da quadra começa, a partir da ponta 'no' da rua: a beira da rua que cruza ali (ou a da praça). */
	private static double quadra(NaCalcada.Bairro b, Povoado no, Trecho t) {
		return no.equals(b.centro()) ? b.praca() : b.margem(no, t) - NaCalcada.ESQUINA;
	}

	/** Os carros da rua como o daEstrada os faz: os da Frota e, depois, os da calçada. */
	private static List<Carro> daRua(Cidade c, Trecho t) {
		List<Carro> carros = Frota.sortear(t, c.g(), c.d(), c.cidade(), c.sinais().reservas(t), c.sinais().pontosDeOnibus(t));
		NoPoste.conferir(t, c.bairro(), carros);
		NaCalcada.estacionar(t, c.g(), c.d(), c.cidade(), c.bairro(), c.sinais().reservas(t), carros);
		return carros;
	}

	@Test
	void asMotosEAsBicicletasFicamNaCalcadaLongeDeTudo() {
		Map<String, int[]> porCidade = new TreeMap<>();
		// a calçada inteira (as duas: o comprimento das ruas duas vezes) e a parte dela entre as margens das esquinas
		Map<String, Double> metros = new TreeMap<>();
		Map<String, Double> entreAsMargens = new TreeMap<>();
		Map<String, Integer> noMeio = new TreeMap<>();
		Map<String, Integer> poses = new TreeMap<>();
		for (Cidade cidade : cidades()) {
			Set<String> pisos = cidade.pisos();
			for (Trecho t : cidade.ruas()) {
				List<Carro> carros = daRua(cidade, t);
				assertEquals(carros, daRua(cidade, t), "a mesma rua, as mesmas motos");
				metros.merge(cidade.nome(), 2 * t.comprimento(), Double::sum);
				double calcada = Math.max(0, t.comprimento() - cidade.bairro().margem(t.a(), t) - cidade.bairro().margem(t.b(), t));
				entreAsMargens.merge(cidade.nome(), 2 * calcada, Double::sum);
				int[] n = porCidade.computeIfAbsent(cidade.nome(), k -> new int[3]);
				List<PostesDeLuz.Poste> postes = PostesDeLuz.doTrecho(t, cidade.d());
				for (Carro c : carros) {
					if (!NaCalcada.naCalcada(c, t)) {
						// os da rua (a Frota, o batido no poste), para comparar
						n[2]++;
						continue;
					}
					n[c.tipo() == TipoDeCarro.MOTO ? 0 : 1]++;
					poses.merge(c.tipo().nome() + (c.apoio() == Postura.Apoio.DESCANSO ? " no descanso" : " deitada"), 1, Integer::sum);
					Povoados.Posicao meio = Povoados.posicao(t, c.x(), c.z());
					// no meio da quadra: nos 30% do meio da calçada que fica entre as ruas que cruzam (ou a praça)
					double qa = quadra(cidade.bairro(), t.a(), t);
					double qb = t.comprimento() - quadra(cidade.bairro(), t.b(), t);
					noMeio.merge(cidade.nome(), Math.abs((meio.estacao() - qa) / (qb - qa) - 0.5) < 0.15 ? 1 : 0, Integer::sum);
					int lado = meio.lado() > 0 ? 1 : -1;
					// cada coluna é calçada da própria rua, toda na mesma altura, e o veículo fica em cima dela
					double topo = Double.NaN;
					for (Pegada.Celula cel : Pegada.celulas(c)) {
						Leito l = Leito.em(cidade.ruas(), cel.x(), cel.z());
						assertNotNull(l, "fora da rua: " + c);
						assertEquals(t.semente(), l.rua().semente(), "na calçada de outra rua: " + c);
						assertEquals(Leito.Faixa.CALCADA, l.faixa(), "fora da calçada: " + c);
						assertEquals(lado, l.lado() > 0 ? 1 : -1, "nas duas calçadas: " + c);
						// nem no piso do mobiliário (o do abrigo, a sapata): a calçada inteira, mais alta que a laje
						assertFalse(pisos.contains(cel.x() + "," + cel.z()), "no piso do mobiliário: " + c);
						double aqui = Leito.topoDaCalcada(cidade.d(), cel.x(), cel.z(), cidade.g().altura(t, l.estacao()));
						assertTrue(Double.isNaN(topo) || aqui == topo, "a calçada em duas alturas debaixo dele: " + c);
						topo = aqui;
						// a quina da caixa da colisão pode descer um pixel ou dois na laje: o Estacionar não põe esse pedaço
						// (a laje não está livre); o bloco do meio, que ele põe sempre, fica acima (conferido abaixo)
						assertTrue(cel.y() >= Math.ceil(topo - 1e-9) - 1, "um bloco dele dentro da calçada: " + c);
						// longe dos postes de luz do mesmo lado (o caído fica deitado ao longo da rua, até 4 blocos)
						Povoados.Posicao q = Povoados.posicao(t, cel.x() + 0.5, cel.z() + 0.5);
						for (PostesDeLuz.Poste p : postes) {
							double fim = p.estado() == PostesDeLuz.Estado.CAIDO ? p.estacao() + PostesDeLuz.CAIDO : p.estacao();
							assertFalse(p.lado() == lado && q.estacao() > p.estacao() - 1 && q.estacao() < fim + 1, "junto de um poste de luz: " + c);
						}
					}
					assertTrue(c.chao() >= topo && c.chao() <= topo + 0.071, "fora da altura da calçada (" + topo + "): " + c);
					assertTrue(c.mestreY() >= Math.ceil(topo - 1e-9), "o bloco do meio come a calçada: " + c);
					assertFalse(Frota.encosta(c, t, cidade.sinais().reservas(t)), "em cima do mobiliário: " + c);
					List<Carro> outros = new ArrayList<>(carros);
					outros.remove(c);
					assertFalse(NaFrente.encostaEmAlgum(c, outros), "encostada em outro veículo: " + c);
					double giro = Math.toDegrees(Math.acos(Math.min(1, Math.abs(-Math.sin(Math.toRadians(c.rumo())) * meio.dirX()
							+ Math.cos(Math.toRadians(c.rumo())) * meio.dirZ()))));
					assertTrue(giro <= NaCalcada.GIRO + 0.5, "atravessada na calçada: " + giro);
				}
			}
		}
		StringBuilder s = new StringBuilder();
		porCidade.forEach((nome, n) -> {
			int todas = Math.max(1, n[0] + n[1]);
			s.append(String.format("%s: %d motos e %d bicicletas em %.1f km de calçada inteira (uma a cada %.0f blocos), %.1f km entre as margens das esquinas "
					+ "(%.0f%%, uma a cada %.0f), %.0f%% no meio da quadra (os 30%% do meio da calçada entre as ruas que cruzam), e %d veículos na rua; ", nome,
					n[0], n[1], metros.get(nome) / 1000, metros.get(nome) / todas,
					entreAsMargens.get(nome) / 1000, 100 * entreAsMargens.get(nome) / metros.get(nome), entreAsMargens.get(nome) / todas,
					100.0 * noMeio.get(nome) / todas, n[2]));
		});
		System.out.printf("[medida] na calçada: %s as poses %s%n", s, poses);
		int[] m = porCidade.get("metrópole");
		int[] v = porCidade.get("vilas");
		assertTrue(m[0] > m[1], "na metrópole, mais motos: " + m[0] + " e " + m[1]);
		assertTrue(v[1] > v[0], "nas vilas, mais bicicletas: " + v[0] + " e " + v[1]);
		for (String nome : List.of("metrópole", "vilas")) {
			int[] n = porCidade.get(nome);
			double cada = metros.get(nome) / (n[0] + n[1]);
			assertTrue(cada > 250 && cada < 900, "uma a cada " + cada + " blocos de calçada inteira na " + nome);
			// cerca de um terço dos veículos da rua (o dono acha a quantidade de carros "ótima")
			assertTrue(n[0] + n[1] > n[2] * 0.15 && n[0] + n[1] < n[2] * 0.5, "na calçada " + (n[0] + n[1]) + " para " + n[2] + " na rua, na " + nome);
			// espalhadas pela quadra, e não sempre no meio dela ([[nada-com-cara-de-padrao]])
			double meio = (double) noMeio.get(nome) / (n[0] + n[1]);
			assertTrue(meio < 0.6, "no meio da quadra, " + meio + " na " + nome);
		}
	}
}
