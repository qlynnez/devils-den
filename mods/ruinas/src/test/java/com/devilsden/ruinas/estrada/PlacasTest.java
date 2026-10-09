package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.estrada.Sinalizacao.Bloco;
import com.devilsden.ruinas.estrada.Sinalizacao.Coisa;
import com.devilsden.ruinas.estrada.Sinalizacao.Objeto;
import com.devilsden.ruinas.estrada.Sinalizacao.Tipo;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * As placas de rua depois do pedido do dono de 07/10/2026 ("Você pode escrever a palavra 'stop'; isso é
 * válido. Use o termo em inglês e aplique a mesma lógica do efeito de ferrugem em todas as placas, da mesma
 * forma que temos nos veículos"): toda placa tem ferrugem de 1 a 3, com as chances dos veículos (35%, 40%,
 * 25%); o toco e a placa caída da mesma placa têm a mesma; as outras peças, nenhuma; a PARE do mundo é a
 * escrita, e cada placa tem o blockstate com os 3 graus. As cidades são as do SinalizacaoTest (a metrópole
 * e as 13 vilas), mais 3 metrópoles para a conta das chances ter número.
 */
class PlacasTest {
	private static final Povoados METRO_SAL = new Povoados(91, (x, z) -> false);
	private static final Povoado METRO = new Povoado(Povoados.Tipo.METROPOLE, 5000, -3000, 460, 777);
	private static final Trecho RODOVIA_DA_METRO = METRO_SAL.trecho(new Povoado(Povoados.Tipo.VILA, 8000, -6000, 120, 3), METRO);
	private static final Povoados VILA_SAL = new Povoados(77, (x, z) -> false);
	private static final Povoado VILA = new Povoado(Povoados.Tipo.VILA, 1000, 2000, 130, 4242);
	private static final Trecho RODOVIA_DA_VILA = VILA_SAL.trecho(new Povoado(Povoados.Tipo.VILA, -1500, 300, 100, 1), VILA);
	private static final double[] PESOS = {25, 25, 25, 25};
	private static final Path BLOCKSTATES = Path.of("src/main/resources/assets/devilsden_ruinas/blockstates");

	private static Greide terrenoDaMetropole() {
		return new Greide((x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
	}

	private static Greide terrenoDaVila() {
		return new Greide((x, z) -> 64 + (int) (6 * Math.sin(x / 40.0) + 5 * Math.cos(z / 55.0)));
	}

	private static Sinalizacao metropole(Povoado m, List<Trecho> rodovias) {
		Greide g = terrenoDaMetropole();
		PlantaDaMetropole p = PlantaDaMetropole.de(m, METRO_SAL, g, rodovias, PESOS);
		return Sinalizacao.daMetropole(p, METRO_SAL, g, new Desgaste(METRO_SAL), rodovias);
	}

	private static Sinalizacao vila(Povoado vila, List<Trecho> rodovias) {
		Greide g = terrenoDaVila();
		PlantaDaVila p = PlantaDaVila.de(vila, VILA_SAL, g, rodovias, PESOS);
		return Sinalizacao.daVila(p, VILA_SAL, g, new Desgaste(VILA_SAL), rodovias);
	}

	private static List<Sinalizacao> cidades;

	/** A metrópole e as 13 vilas do SinalizacaoTest e mais 3 metrópoles (as do osEstadosVariam), planejadas uma vez. */
	private static synchronized List<Sinalizacao> cidades() {
		if (cidades != null) {
			return cidades;
		}
		List<Sinalizacao> todas = new ArrayList<>();
		todas.add(metropole(METRO, List.of(RODOVIA_DA_METRO)));
		for (int i = 1; i <= 3; i++) {
			todas.add(metropole(new Povoado(Povoados.Tipo.METROPOLE, 5000 + i * 20000, -3000, 400 + i * 30, 777 + i), List.of()));
		}
		todas.add(vila(VILA, List.of(RODOVIA_DA_VILA)));
		for (int i = 0; i < 12; i++) {
			todas.add(vila(new Povoado(Povoados.Tipo.VILA, 1000 + i * 4096, 2000, 100 + i * 4, 4242 + i), List.of()));
		}
		cidades = todas;
		return todas;
	}

	@Test
	void todaPlacaEnferrujaComAsChancesDosVeiculos() {
		int[] porGrau = new int[4];
		int pares = 0;
		for (Sinalizacao s : cidades()) {
			for (Objeto o : s.objetos()) {
				TreeSet<Integer> graus = new TreeSet<>();
				for (Bloco b : o.blocos()) {
					if (!b.coisa().placa()) {
						assertEquals(0, b.ferrugem(), "ferrugem fora de uma placa: " + o.tipo() + " " + b);
						continue;
					}
					assertTrue(b.ferrugem() >= 1 && b.ferrugem() <= 3, "placa sem o grau da ferrugem: " + o.tipo() + " " + b);
					graus.add(b.ferrugem());
					if (b.coisa() == Coisa.PLACA_PARE) {
						pares++;
					}
				}
				// o toco e a placa caída são a mesma placa: a mesma ferrugem
				assertTrue(graus.size() <= 1, "uma placa com dois graus de ferrugem: " + o.tipo() + " " + o.estado() + " " + graus);
				if (!graus.isEmpty()) {
					porGrau[graus.first()]++;
				}
			}
		}
		int total = porGrau[1] + porGrau[2] + porGrau[3];
		System.out.printf("[medida] ferrugem das placas, em 4 metrópoles e 13 vilas: %d placas; pouca %d (%.0f%%), média %d (%.0f%%), muita %d (%.0f%%);"
				+ " %d blocos de PARE%n", total, porGrau[1], 100.0 * porGrau[1] / total, porGrau[2], 100.0 * porGrau[2] / total, porGrau[3],
				100.0 * porGrau[3] / total, pares);
		assertTrue(total > 200, "placas: " + total);
		double[] esperado = {0, 0.35, 0.40, 0.25};
		for (int g = 1; g <= 3; g++) {
			double fracao = (double) porGrau[g] / total;
			assertTrue(Math.abs(fracao - esperado[g]) < 0.08, "grau " + g + ": " + fracao + " (esperado " + esperado[g] + ")");
		}
		assertTrue(pares > 0);
	}

	@Test
	void aPareDoMundoEAEscritaECadaPlacaTemOsTresGraus() throws IOException {
		assertTrue(Sinalizacao.PARE_COM_PALAVRA);
		Map<String, Integer> porBloco = new TreeMap<>();
		for (Sinalizacao s : cidades()) {
			for (Objeto o : s.objetos()) {
				for (Bloco b : o.blocos()) {
					if (b.coisa().placa()) {
						String nome = Sinalizacao.blocoDaPlaca(b.coisa());
						porBloco.merge(nome, 1, Integer::sum);
						if (o.tipo() == Tipo.PARE) {
							assertEquals("placa_pare_escrita", nome, "PARE sem a palavra no mundo: " + b);
						}
					}
				}
			}
		}
		System.out.printf("[medida] blocos de placa no plano, por bloco do jogo: %s%n", porBloco);
		assertTrue(!porBloco.containsKey("placa_pare"), "a PARE sem palavra no plano: " + porBloco);
		// o Mobiliario busca o bloco pelo nome: cada nome tem o blockstate, com os 3 graus
		for (Coisa c : Coisa.values()) {
			if (!c.placa()) {
				continue;
			}
			String json = Files.readString(BLOCKSTATES.resolve(Sinalizacao.blocoDaPlaca(c) + ".json"), StandardCharsets.UTF_8).replace("\r\n", "\n");
			for (int g = 1; g <= 3; g++) {
				assertTrue(json.contains("ferrugem=" + g), Sinalizacao.blocoDaPlaca(c) + " sem a ferrugem " + g);
			}
		}
	}

	@Test
	void oGrauDaFerrugem() {
		assertEquals(1, Sinalizacao.grauDaFerrugem(0.0));
		assertEquals(1, Sinalizacao.grauDaFerrugem(0.3499));
		assertEquals(2, Sinalizacao.grauDaFerrugem(0.35));
		assertEquals(2, Sinalizacao.grauDaFerrugem(0.7499));
		assertEquals(3, Sinalizacao.grauDaFerrugem(0.75));
		assertEquals(3, Sinalizacao.grauDaFerrugem(0.9999));
	}
}
