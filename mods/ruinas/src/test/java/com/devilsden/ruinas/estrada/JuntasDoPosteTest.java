package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.JuntasDoPoste.Forma;
import com.devilsden.ruinas.estrada.JuntasDoPoste.Tipo;
import com.devilsden.ruinas.estrada.Sinalizacao.Bloco;
import com.devilsden.ruinas.estrada.Sinalizacao.Coisa;
import com.devilsden.ruinas.estrada.Sinalizacao.Objeto;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * As juntas do poste (o pedido do dono de 07/10/2026, antes do M4A2: "O bloco de poste horizontal não se liga ao
 * vertical, assim como o bloco do semáforo não se conecta ao poste horizontal. Embora sejam objetos diferentes, eles
 * deveriam se unir de forma semelhante aos trilhos, o que é crucial"):
 * - a GEOMETRIA dos modelos que o lab/gera_mobiliario.py escreve, lida dos JSON (com o giro do blockstate): o toco do
 *   cotovelo acaba na face do bloco com a mesma seção do braço do vizinho (vão de 0 px) e o poste não passa do braço; a
 *   ponta e a abraçadeira recebem o gancho da cabeça e o pescoço da luminária (encostam, 0 px); o pé do caído encosta no
 *   toco; a luminária da praça senta no poste. O controle: o poste reto no lugar do cotovelo mede o defeito de antes
 *   (6 px de vão e 6 px acima do braço);
 * - a REGRA (JuntasDoPoste) em grades feitas à mão;
 * - as juntas NO PLANO: nos semáforos e nos abrigos de 4 metrópoles e 13 vilas (todo braço chega num cotovelo, toda cabeça
 *   pendurada tem a ponta ou a abraçadeira em cima, toda ponta de braço é a ponta ou a partida), nos postes de luz das
 *   rodovias, das ruas e das avenidas, e nos postes dos lotes (o estacionamento, a praça, a igreja, a estação...);
 * - desde a revisão de 07/10/2026: logo abaixo de todo cotovelo, o cano (a escora da mão-francesa desce no bloco de baixo
 *   e cortaria uma cabeça sentada ali); as lascas do toco do caído para o lado da queda; e, nos lotes, nenhum poste
 *   partido de 2 ou 3 blocos cortado reto (o alto é o TOCO_DO_POSTE, com as lascas).
 */
class JuntasDoPosteTest {
	private static final Path RECURSOS = Path.of("src/main/resources/assets/devilsden_ruinas");
	private static final double[] PESOS = {25, 25, 25, 25};

	// =========================================================================================== a geometria
	/** Uma caixa do modelo, em pixels do bloco (pode passar dele: de -16 a 32). */
	private record Caixa(double x0, double y0, double z0, double x1, double y1, double z1, boolean girada) {
		Caixa mover(double dx, double dy, double dz) {
			return new Caixa(this.x0 + dx, this.y0 + dy, this.z0 + dz, this.x1 + dx, this.y1 + dy, this.z1 + dz, this.girada);
		}

		/** A seção (o retângulo) na face de x, de z ou de y: as duas outras medidas. */
		boolean secao(double a0, double a1, double b0, double b1, char eixo) {
			return switch (eixo) {
				case 'x' -> perto(this.y0, a0) && perto(this.y1, a1) && perto(this.z0, b0) && perto(this.z1, b1);
				case 'z' -> perto(this.x0, a0) && perto(this.x1, a1) && perto(this.y0, b0) && perto(this.y1, b1);
				default -> perto(this.x0, a0) && perto(this.x1, a1) && perto(this.z0, b0) && perto(this.z1, b1);
			};
		}
	}

	private static boolean perto(double a, double b) {
		return Math.abs(a - b) < 1e-3;
	}

	private static JsonObject ler(Path arquivo) {
		try (Reader r = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
			return JsonParser.parseReader(r).getAsJsonObject();
		} catch (IOException e) {
			throw new AssertionError("não leu " + arquivo, e);
		}
	}

	/** Os modelos (sem o namespace) da chave do blockstate, na ordem da lista (o sorteio pela posição). */
	private static List<JsonObject> variantes(String bloco, String chave) {
		JsonElement v = ler(RECURSOS.resolve("blockstates/" + bloco + ".json")).getAsJsonObject("variants").get(chave);
		assertNotNull(v, bloco + ": sem a chave " + chave);
		List<JsonObject> lista = new ArrayList<>();
		if (v.isJsonArray()) {
			v.getAsJsonArray().forEach(e -> lista.add(e.getAsJsonObject()));
		} else {
			lista.add(v.getAsJsonObject());
		}
		return lista;
	}

	private static double[] giro(double[] p, String eixo, double graus, double[] o) {
		double a = Math.toRadians(graus);
		double c = Math.cos(a);
		double s = Math.sin(a);
		double x = p[0] - o[0];
		double y = p[1] - o[1];
		double z = p[2] - o[2];
		return switch (eixo) {
			// pela mão direita, como o FaceBakery do 1.20.1
			case "x" -> new double[] {x + o[0], y * c - z * s + o[1], y * s + z * c + o[2]};
			case "y" -> new double[] {x * c + z * s + o[0], y + o[1], -x * s + z * c + o[2]};
			default -> new double[] {x * c - y * s + o[0], x * s + y * c + o[1], z + o[2]};
		};
	}

	/**
	 * As caixas do modelo (os elementos; o girado vira a caixa das pontas giradas), com o giro do blockstate (o
	 * BlockModelRotation: -x em X, depois -y em Y, em volta do meio do bloco).
	 */
	private static List<Caixa> caixas(String modelo, int rx, int ry) {
		JsonObject m = ler(RECURSOS.resolve("models/block/" + modelo + ".json"));
		JsonArray elementos = m.getAsJsonArray("elements");
		if (elementos == null) {
			String pai = m.get("parent").getAsString();
			return caixas(pai.substring(pai.indexOf("block/") + 6), rx, ry);
		}
		double[] meio = {8, 8, 8};
		List<Caixa> saida = new ArrayList<>();
		for (JsonElement el : elementos) {
			JsonObject e = el.getAsJsonObject();
			double[] de = numeros(e.getAsJsonArray("from"));
			double[] ate = numeros(e.getAsJsonArray("to"));
			JsonObject rot = e.getAsJsonObject("rotation");
			boolean girada = rot != null && rot.get("angle").getAsDouble() != 0;
			double[] min = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
			double[] max = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
			for (int i = 0; i < 8; i++) {
				double[] p = {(i & 1) == 0 ? de[0] : ate[0], (i & 2) == 0 ? de[1] : ate[1], (i & 4) == 0 ? de[2] : ate[2]};
				if (girada) {
					p = giro(p, rot.get("axis").getAsString(), rot.get("angle").getAsDouble(), numeros(rot.getAsJsonArray("origin")));
				}
				p = giro(giro(p, "x", -rx, meio), "y", -ry, meio);
				for (int k = 0; k < 3; k++) {
					min[k] = Math.min(min[k], p[k]);
					max[k] = Math.max(max[k], p[k]);
				}
			}
			saida.add(new Caixa(r(min[0]), r(min[1]), r(min[2]), r(max[0]), r(max[1]), r(max[2]), girada));
		}
		return saida;
	}

	private static double r(double v) {
		return Math.round(v * 1000) / 1000.0;
	}

	private static double[] numeros(JsonArray a) {
		return new double[] {a.get(0).getAsDouble(), a.get(1).getAsDouble(), a.get(2).getAsDouble()};
	}

	private static String nome(JsonObject variante) {
		String m = variante.get("model").getAsString();
		return m.substring(m.indexOf("block/") + 6);
	}

	/** O braço deitado de norte a sul (o POSTE de eixo z, x 90), no bloco do norte: em pixels do bloco de referência. */
	private static Caixa bracoAoNorte() {
		List<Caixa> c = caixas("poste", 90, 0);
		assertEquals(1, c.size());
		return c.get(0).mover(0, 0, -16);
	}

	/** A caixa sem giro de seção [a0, a1] x [b0, b1] (pela face do eixo) mais perto do valor de 'face' nesse eixo. */
	private static Caixa comSecao(List<Caixa> caixas, double a0, double a1, double b0, double b1, char eixo) {
		for (Caixa c : caixas) {
			if (!c.girada() && c.secao(a0, a1, b0, b1, eixo)) {
				return c;
			}
		}
		return null;
	}

	/** O vão entre o fim do toco do cotovelo (o norte dele) e o começo do braço do vizinho; e quanto o alto passa do braço. */
	private static double[] vaoEAcima(List<Caixa> alto) {
		Caixa braco = bracoAoNorte();
		double vao = Double.MAX_VALUE;
		double topo = -Double.MAX_VALUE;
		for (Caixa c : alto) {
			if (!c.girada() && perto(c.x0(), braco.x0()) && perto(c.x1(), braco.x1()) && c.y0() <= braco.y0() + 1e-3 && c.y1() >= braco.y1() - 1e-3) {
				// a caixa que cobre a seção do braço: o vão é da face norte dela até a face sul do braço
				vao = Math.min(vao, c.z0() - braco.z1());
			}
			topo = Math.max(topo, c.y1());
		}
		return new double[] {vao, topo - braco.y1()};
	}

	@Test
	void oControleMedeODefeitoDeAntes() {
		// o poste reto no alto, com o braço no bloco do norte (como era): 6 px de vão e 6 px acima do braço
		double[] antes = vaoEAcima(caixas("poste", 0, 0));
		System.out.printf("[medida] antes (o POSTE reto no alto): vão de %.1f px até o braço, o poste %.1f px acima dele%n", antes[0], antes[1]);
		assertEquals(6.0, antes[0], 1e-3);
		assertEquals(6.0, antes[1], 1e-3);
		// a luminária de antes (no teto) e o braço em cima: 6 px de vão
		double topoDaLuminaria = caixas("luminaria", 0, 0).stream().mapToDouble(Caixa::y1).max().orElseThrow();
		assertEquals(6.0, bracoAoNorte().y0() + 16 - topoDaLuminaria, 1e-3);
	}

	@Test
	void oCotoveloEncostaNoBracoENaoPassaDele() {
		for (String rumo : new String[] {"north", "east", "south", "west"}) {
			int ry = switch (rumo) {
				case "east" -> 90;
				case "south" -> 180;
				case "west" -> 270;
				default -> 0;
			};
			for (JsonObject v : variantes("peca_do_poste", "facing=" + rumo + ",forma=cotovelo")) {
				assertEquals(ry, v.has("y") ? v.get("y").getAsInt() : 0, "o cotovelo " + rumo + " gira errado");
				// no quadro do modelo (o norte): o toco acaba na face norte, com a seção do braço; o cano em pé vem do pé do bloco
				List<Caixa> c = caixas(nome(v), 0, 0);
				double[] medida = vaoEAcima(c);
				assertEquals(0.0, medida[0], 1e-3, nome(v) + ": vão até o braço");
				assertTrue(medida[1] <= 0.5 + 1e-3, nome(v) + ": o alto passa " + medida[1] + " px do braço");
				assertNotNull(comSecao(c, 6, 10, 6, 10, 'y'), nome(v) + ": sem o cano em pé de seção 6 a 10");
				assertTrue(c.stream().anyMatch(k -> !k.girada() && perto(k.y0(), 0) && k.secao(6, 10, 6, 10, 'y')), nome(v) + ": não vem do pé do bloco");
			}
		}
		// a cruz: os dois tocos até as faces, na seção do braço
		List<Caixa> cruz = caixas("peca_do_poste_cruz", 0, 0);
		assertTrue(cruz.stream().anyMatch(k -> perto(k.z0(), 0) && k.secao(6, 10, 6, 10, 'z')), "a cruz não chega na face norte");
		assertTrue(cruz.stream().anyMatch(k -> perto(k.z1(), 16) && k.secao(6, 10, 6, 10, 'z')), "a cruz não chega na face sul");
	}

	/** O gancho (a caixa que sobe acima do bloco: y de 16 a 22) dos modelos da lista, no quadro do bloco de cima. */
	private static List<Caixa> ganchos(String bloco, String chave) {
		List<Caixa> g = new ArrayList<>();
		for (JsonObject v : variantes(bloco, chave)) {
			int ry = v.has("y") ? v.get("y").getAsInt() : 0;
			Caixa alto = null;
			for (Caixa c : caixas(nome(v), 0, ry)) {
				if (alto == null || c.y1() > alto.y1()) {
					alto = c;
				}
			}
			g.add(alto.mover(0, -16, 0));
		}
		return g;
	}

	@Test
	void aPontaEAAbracadeiraSeguramACabecaEALuminaria() {
		List<Caixa> pendentes = new ArrayList<>();
		for (String rumo : new String[] {"north", "east", "south", "west"}) {
			for (String estado : new String[] {"inteiro", "carcaca"}) {
				pendentes.addAll(ganchos("semaforo", "estado=" + estado + ",facing=" + rumo + ",pendurado=true"));
			}
		}
		pendentes.addAll(ganchos("luminaria", "presa=braco"));
		for (String forma : new String[] {"ponta", "abracadeira"}) {
			for (JsonObject v : variantes("peca_do_poste", "facing=north,forma=" + forma)) {
				List<Caixa> c = caixas(nome(v), 0, 0);
				// a emenda com o braço de trás (ou com o cotovelo): a face sul, na seção do braço
				assertTrue(c.stream().anyMatch(k -> !k.girada() && perto(k.z1(), 16) && k.secao(6, 10, 6, 10, 'z')), nome(v) + ": não chega na face de trás");
				if (forma.equals("abracadeira")) {
					assertTrue(c.stream().anyMatch(k -> perto(k.z0(), 0) && perto(k.z1(), 16) && k.secao(6, 10, 6, 10, 'z')), nome(v) + ": não vai de face a face");
				}
				// a abraçadeira: em volta do braço, no meio do bloco
				Caixa anel = comSecao(c, 5.5, 10.5, 7, 9, 'y');
				assertNotNull(anel, nome(v) + ": sem a abraçadeira no meio");
				for (Caixa g : pendentes) {
					// o gancho encosta por baixo (o alto dele entre o fundo da abraçadeira e o fundo do braço: 0 px de vão) e cabe nela
					assertTrue(g.y1() >= anel.y0() - 1e-3 && g.y1() <= 6 + 1e-3, nome(v) + ": o gancho acaba em " + g.y1());
					assertTrue(g.x0() >= anel.x0() - 1e-3 && g.x1() <= anel.x1() + 1e-3 && g.z0() >= anel.z0() - 1e-3 && g.z1() <= anel.z1() + 1e-3,
							nome(v) + ": o gancho sai da abraçadeira " + g);
				}
			}
		}
		// as cabeças tortas balançam pendurados no fundo do braço (o giro em y 22, no meio)
		for (String m : new String[] {"semaforo_torto_esquerda", "semaforo_torto_direita"}) {
			JsonObject e = ler(RECURSOS.resolve("models/block/" + m + ".json")).getAsJsonArray("elements").get(0).getAsJsonObject();
			double[] o = numeros(e.getAsJsonObject("rotation").getAsJsonArray("origin"));
			assertEquals(22.0, o[1], 1e-3, m + ": o pivô fora do fundo do braço");
			assertEquals(8.0, o[0], 1e-3);
			assertEquals(8.0, o[2], 1e-3);
		}
		System.out.printf("[medida] %d ganchos e pescoços conferidos em cada ponta e abraçadeira: encostam (0 px) e cabem no anel%n", pendentes.size());
	}

	@Test
	void oCaidoEncostaNoTocoEALuminariaSentaNoPoste() {
		// o pé do caído (caiu para o norte): o cano no chão até a face do toco, que fica no bloco do sul (z 6 a 10 de lá)
		for (JsonObject v : variantes("peca_do_poste", "facing=north,forma=caido_partido")) {
			List<Caixa> c = caixas(nome(v), 0, 0);
			Caixa deitado = comSecao(c, 6, 10, 0, 4, 'z');
			assertNotNull(deitado, nome(v) + ": sem o cano no chão");
			for (JsonObject t : variantes("peca_do_poste", "facing=north,forma=toco")) {
				Caixa toco = comSecao(caixas(nome(t), 0, 0), 6, 10, 6, 10, 'y');
				assertNotNull(toco, nome(t));
				assertEquals(0.0, toco.mover(0, 0, 16).z0() - deitado.z1(), 1e-3, nome(v) + " e " + nome(t) + ": o vão até o toco");
				assertEquals(0.0, toco.y0(), 1e-3);
			}
		}
		// a luminária da praça: o soquete na seção do poste, no pé do bloco (o alto do poste de baixo)
		List<Caixa> praca = caixas("luminaria_no_poste", 0, 0);
		assertTrue(praca.stream().anyMatch(k -> perto(k.y0(), 0) && k.secao(6, 10, 6, 10, 'y')), "a luminária da praça não senta no poste");
		// o colar do poste torto cobre a dobra (a cunha do giro, até 1,4 px) em volta do cano
		for (String m : new String[] {"poste_torto_meia", "poste_torto_forte"}) {
			assertTrue(caixas(m, 0, 0).stream().anyMatch(k -> !k.girada() && k.y0() <= -0.5 + 1e-3 && k.y1() >= 1.5 && k.x0() <= 6 && k.x1() >= 10
					&& k.z0() <= 6 && k.z1() >= 10), m + ": sem o colar na dobra");
		}
	}

	// =========================================================================================== a regra
	/** Uma grade feita à mão: {x, y, z, tipo}. */
	private static JuntasDoPoste.Grade grade(Object[]... celulas) {
		Map<String, Tipo> m = new HashMap<>();
		for (Object[] c : celulas) {
			m.put(c[0] + ":" + c[1] + ":" + c[2], (Tipo) c[3]);
		}
		return (x, y, z) -> m.getOrDefault(x + ":" + y + ":" + z, Tipo.NADA);
	}

	@Test
	void aRegraNasGradesFeitasAMao() {
		// o poste de luz: o poste em pé até y 5, o braço para o oeste (x -1, -2) e a luminária debaixo da ponta
		List<Object[]> c = new ArrayList<>();
		for (int y = 0; y <= 5; y++) {
			c.add(new Object[] {0, y, 0, Tipo.POSTE});
		}
		c.add(new Object[] {-1, 5, 0, Tipo.BRACO_X});
		c.add(new Object[] {-2, 5, 0, Tipo.BRACO_X});
		c.add(new Object[] {-2, 4, 0, Tipo.PENDURADO});
		JuntasDoPoste.Grade g = grade(c.toArray(new Object[0][]));
		assertEquals(new JuntasDoPoste.Junta(Forma.COTOVELO, 3), JuntasDoPoste.junta(g, 0, 5, 0));
		assertEquals(Forma.RETO, JuntasDoPoste.junta(g, 0, 4, 0).forma());
		assertEquals(Forma.RETO, JuntasDoPoste.junta(g, -1, 5, 0).forma());
		assertEquals(new JuntasDoPoste.Junta(Forma.PONTA, 3), JuntasDoPoste.junta(g, -2, 5, 0));
		assertTrue(JuntasDoPoste.debaixoDoBraco(g, -2, 4, 0));
		// a cabeça no meio do braço: a abraçadeira
		c.add(new Object[] {-1, 4, 0, Tipo.PENDURADO});
		assertEquals(Forma.ABRACADEIRA, JuntasDoPoste.junta(grade(c.toArray(new Object[0][])), -1, 5, 0).forma());
		// a cruz da igreja: o poste continua acima, os braços dos dois lados (norte e sul)
		JuntasDoPoste.Grade cruz = grade(new Object[] {0, 0, 0, Tipo.POSTE}, new Object[] {0, 1, 0, Tipo.POSTE}, new Object[] {0, 2, 0, Tipo.POSTE},
				new Object[] {0, 1, -1, Tipo.BRACO_Z}, new Object[] {0, 1, 1, Tipo.BRACO_Z});
		assertEquals(new JuntasDoPoste.Junta(Forma.CRUZ, 0), JuntasDoPoste.junta(cruz, 0, 1, 0));
		// o braço de lado no poste que continua (não há nas ruas): sem junta; o braço no outro eixo não conta
		assertEquals(Forma.RETO, JuntasDoPoste.junta(grade(new Object[] {0, 0, 0, Tipo.POSTE}, new Object[] {0, 1, 0, Tipo.POSTE},
				new Object[] {1, 0, 0, Tipo.BRACO_X}), 0, 0, 0).forma());
		assertEquals(Forma.RETO, JuntasDoPoste.junta(grade(new Object[] {0, 0, 0, Tipo.POSTE}, new Object[] {1, 0, 0, Tipo.BRACO_Z}), 0, 0, 0).forma());
		// a trave do gol: a barra em cima dos dois postes; as pontas dela dobram para dentro
		List<Object[]> trave = new ArrayList<>();
		for (int k = -2; k <= 2; k++) {
			trave.add(new Object[] {k, 3, 0, Tipo.BRACO_X});
		}
		for (int y = 1; y <= 2; y++) {
			trave.add(new Object[] {-2, y, 0, Tipo.POSTE});
			trave.add(new Object[] {2, y, 0, Tipo.POSTE});
		}
		JuntasDoPoste.Grade gol = grade(trave.toArray(new Object[0][]));
		assertEquals(new JuntasDoPoste.Junta(Forma.COTOVELO, 1), JuntasDoPoste.junta(gol, -2, 3, 0));
		assertEquals(new JuntasDoPoste.Junta(Forma.COTOVELO, 3), JuntasDoPoste.junta(gol, 2, 3, 0));
		assertEquals(Forma.RETO, JuntasDoPoste.junta(gol, 0, 3, 0).forma());
		// a luminária em cima do poste (a da praça)
		assertTrue(JuntasDoPoste.emCimaDoPoste(grade(new Object[] {0, 0, 0, Tipo.POSTE}, new Object[] {0, 1, 0, Tipo.PENDURADO}), 0, 1, 0));
	}

	// =========================================================================================== no plano
	private static Sinalizacao metropole(Povoados sal, Povoado m, List<Trecho> rodovias) {
		Greide g = new Greide((x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
		PlantaDaMetropole p = PlantaDaMetropole.de(m, sal, g, rodovias, PESOS);
		return Sinalizacao.daMetropole(p, sal, g, new Desgaste(sal), rodovias);
	}

	private static Sinalizacao vila(Povoados sal, Povoado v, List<Trecho> rodovias) {
		Greide g = new Greide((x, z) -> 64 + (int) (6 * Math.sin(x / 40.0) + 5 * Math.cos(z / 55.0)));
		PlantaDaVila p = PlantaDaVila.de(v, sal, g, rodovias, PESOS);
		return Sinalizacao.daVila(p, sal, g, new Desgaste(sal), rodovias);
	}

	/** As 4 metrópoles e as 13 vilas do PlacasTest. */
	private static List<Sinalizacao> cidades() {
		Povoados metro = new Povoados(91, (x, z) -> false);
		Povoados vilas = new Povoados(77, (x, z) -> false);
		Povoado m = new Povoado(Povoados.Tipo.METROPOLE, 5000, -3000, 460, 777);
		Povoado v = new Povoado(Povoados.Tipo.VILA, 1000, 2000, 130, 4242);
		List<Sinalizacao> todas = new ArrayList<>();
		todas.add(metropole(metro, m, List.of(metro.trecho(new Povoado(Povoados.Tipo.VILA, 8000, -6000, 120, 3), m))));
		for (int i = 1; i <= 3; i++) {
			todas.add(metropole(metro, new Povoado(Povoados.Tipo.METROPOLE, 5000 + i * 20000, -3000, 400 + i * 30, 777 + i), List.of()));
		}
		todas.add(vila(vilas, v, List.of(vilas.trecho(new Povoado(Povoados.Tipo.VILA, -1500, 300, 100, 1), v))));
		for (int i = 0; i < 12; i++) {
			todas.add(vila(vilas, new Povoado(Povoados.Tipo.VILA, 1000 + i * 4096, 2000, 100 + i * 4, 4242 + i), List.of()));
		}
		return todas;
	}

	private static String lugar(int x, int y, int z) {
		return x + ":" + y + ":" + z;
	}

	private static boolean forma(Bloco b, Forma f) {
		return b != null && b.estado() == f.ordinal();
	}

	/** Um pedaço do braço ou do poste (onde o braço se prende). */
	private static boolean preso(Bloco b) {
		return b != null && (b.coisa() == Coisa.BRACO || b.coisa() == Coisa.POSTE);
	}

	@Test
	void nosSemaforosENosAbrigosTodoBracoSeLigaETodaCabecaPende() {
		Map<String, Integer> medida = new TreeMap<>();
		for (Sinalizacao s : cidades()) {
			for (Objeto o : s.objetos()) {
				if (o.tipo() != Sinalizacao.Tipo.SEMAFORO && o.tipo() != Sinalizacao.Tipo.PONTO_METROPOLE) {
					continue;
				}
				Map<String, Bloco> aqui = new HashMap<>();
				for (Bloco b : o.blocos()) {
					if (b.y() != Sinalizacao.NO_CHAO) {
						aqui.put(lugar(b.x(), b.y(), b.z()), b);
					}
				}
				for (Bloco b : o.blocos()) {
					String qual = o.tipo() + " " + o.estado() + " " + b;
					if (b.coisa() == Coisa.BRACO) {
						medida.merge("braços", 1, Integer::sum);
						// ao longo do eixo, para os dois lados: o braço continua ou chega num cotovelo (ou acaba na ponta)
						boolean emX = (b.rumo() & 1) == 1;
						int dx = emX ? 1 : 0;
						int dz = emX ? 0 : 1;
						boolean chegaNoCotovelo = false;
						for (int lado : new int[] {1, -1}) {
							int x = b.x();
							int z = b.z();
							while (true) {
								x += dx * lado;
								z += dz * lado;
								Bloco n = aqui.get(lugar(x, b.y(), z));
								if (n == null || n.coisa() != Coisa.BRACO) {
									if (n != null && n.coisa() == Coisa.POSTE && (forma(n, Forma.COTOVELO) || forma(n, Forma.CRUZ))) {
										int[] p = JuntasDoPoste.passo(n.rumo());
										assertEquals(-dx * lado, p[0], "o cotovelo não vira para o braço: " + qual + " " + n);
										assertEquals(-dz * lado, p[1], "o cotovelo não vira para o braço: " + qual + " " + n);
										chegaNoCotovelo = true;
									}
									break;
								}
							}
						}
						assertTrue(chegaNoCotovelo, "braço solto, sem o cotovelo do poste: " + qual);
						Bloco embaixo = aqui.get(lugar(b.x(), b.y() - 1, b.z()));
						if (embaixo != null && embaixo.coisa() == Coisa.SEMAFORO && embaixo.marca()) {
							assertTrue(forma(b, Forma.PONTA) || forma(b, Forma.ABRACADEIRA), "a cabeça pende de um braço sem abraçadeira: " + qual);
						}
						if (o.tipo() == Sinalizacao.Tipo.SEMAFORO) {
							// a última do braço: de um dos lados do eixo não há braço nem poste
							Bloco frente = aqui.get(lugar(b.x() + dx, b.y(), b.z() + dz));
							Bloco tras = aqui.get(lugar(b.x() - dx, b.y(), b.z() - dz));
							boolean ultimo = !(preso(frente) && preso(tras));
							if (ultimo) {
								assertTrue(forma(b, Forma.PONTA) || forma(b, Forma.PARTIDA), "a ponta do braço sem a ponta nem a partida: " + qual);
								// a ponta corre para fora do poste: na frente dela não há nada do braço
								int[] f = JuntasDoPoste.passo(b.rumo());
								assertFalse(preso(aqui.get(lugar(b.x() + f[0], b.y(), b.z() + f[1]))), "a ponta virada para o poste: " + qual);
								medida.merge(forma(b, Forma.PONTA) ? "pontas" : "partidas", 1, Integer::sum);
							} else {
								assertFalse(forma(b, Forma.PONTA) || forma(b, Forma.PARTIDA), "a ponta no meio do braço: " + qual);
								if (forma(b, Forma.ABRACADEIRA)) {
									medida.merge("abraçadeiras no meio", 1, Integer::sum);
								}
							}
						}
					}
					if (b.coisa() == Coisa.POSTE && forma(b, Forma.COTOVELO)) {
						medida.merge("cotovelos (" + o.tipo().name().toLowerCase() + ")", 1, Integer::sum);
						int[] p = JuntasDoPoste.passo(b.rumo());
						Bloco braco = aqui.get(lugar(b.x() + p[0], b.y(), b.z() + p[1]));
						assertTrue(braco != null && braco.coisa() == Coisa.BRACO, "cotovelo sem o braço: " + qual);
						Bloco acima = aqui.get(lugar(b.x(), b.y() + 1, b.z()));
						assertTrue(acima == null || acima.coisa() != Coisa.POSTE, "cotovelo com o poste continuando: " + qual);
						// logo abaixo do cotovelo, o cano: a escora da mão-francesa desce 2,7 px no bloco de baixo, do lado do braço
						// (o lado para onde a cabeça sentada olha); uma cabeça ali seria cortada por ela (a revisão de 07/10/2026)
						Bloco logoAbaixo = aqui.get(lugar(b.x(), b.y() - 1, b.z()));
						assertTrue(logoAbaixo != null && logoAbaixo.coisa() == Coisa.POSTE && logoAbaixo.estado() == 0,
								"cabeça (ou outra coisa) sentada logo abaixo do cotovelo: " + qual + " (embaixo " + logoAbaixo + ")");
						// o cano desce inteiro até o pé (as cabeças sentadas no meio dele contam): embaixo, a sapata, o piso ou nada
						int y = b.y() - 1;
						int canos = 0;
						for (Bloco abaixo = aqui.get(lugar(b.x(), y, b.z())); abaixo != null && (abaixo.coisa() == Coisa.POSTE && abaixo.estado() == 0
								|| abaixo.coisa() == Coisa.SEMAFORO); abaixo = aqui.get(lugar(b.x(), --y, b.z()))) {
							canos++;
						}
						Bloco pe = aqui.get(lugar(b.x(), y, b.z()));
						assertTrue(canos >= 2 && (pe == null || pe.coisa() == Coisa.SAPATA || pe.coisa() == Coisa.PLATAFORMA),
								"o poste do cotovelo não desce até o pé: " + qual + " (" + canos + " canos, embaixo " + pe + ")");
					}
					if (b.coisa() == Coisa.SEMAFORO && b.marca()) {
						medida.merge("cabeças penduradas", 1, Integer::sum);
						Bloco acima = aqui.get(lugar(b.x(), b.y() + 1, b.z()));
						assertTrue(acima != null && acima.coisa() == Coisa.BRACO && (forma(acima, Forma.PONTA) || forma(acima, Forma.ABRACADEIRA)),
								"cabeça pendurada sem a ponta ou a abraçadeira em cima: " + qual);
					}
					if (b.coisa() == Coisa.POSTE_CAIDO && b.estado() > 0) {
						int[] p = JuntasDoPoste.passo(b.rumo());
						Bloco pe = null;
						for (Bloco t : o.blocos()) {
							if (t.coisa() == Coisa.POSTE && t.x() == b.x() - p[0] && t.z() == b.z() - p[1]) {
								pe = t;
							}
						}
						if (forma(b, Forma.CAIDO_PARTIDO)) {
							assertTrue(pe != null && forma(pe, Forma.TOCO), "o caído partido sem o toco atrás: " + qual);
							// as lascas do toco dobram para o lado em que o resto caiu (a revisão de 07/10/2026)
							assertEquals(b.rumo(), pe.rumo(), "as lascas do toco não olham para o lado da queda: " + qual + " " + pe);
							medida.merge(b.y() == Sinalizacao.NO_CHAO ? "caídos partidos (na pista, abaixo do toco)" : "caídos partidos (na calçada, no toco)", 1,
									Integer::sum);
						} else {
							assertTrue(forma(b, Forma.CAIDO_ARRANCADO), "o pé do caído com outra forma: " + qual);
							assertTrue(pe == null, "o caído arrancado com o toco: " + qual);
							medida.merge("caídos arrancados", 1, Integer::sum);
						}
					}
					if (b.coisa() == Coisa.POSTE && forma(b, Forma.TOCO)) {
						medida.merge("tocos", 1, Integer::sum);
					}
				}
			}
		}
		System.out.println("[medida] as juntas nos semáforos e abrigos de 4 metrópoles e 13 vilas: " + medida);
		assertTrue(medida.getOrDefault("pontas", 0) > 20 && medida.getOrDefault("partidas", 0) > 0 && medida.getOrDefault("cabeças penduradas", 0) > 20,
				"poucos casos: " + medida);
		assertTrue(medida.getOrDefault("cotovelos (ponto_metropole)", 0) > 0, "nenhum abrigo só com a estrutura: " + medida);
		assertTrue(medida.getOrDefault("caídos arrancados", 0) > 0 && medida.getOrDefault("tocos", 0) > 0, medida.toString());
	}

	@Test
	void nosPostesDeLuzOBracoSaiDoCotoveloEALuminariaPendeDaPonta() {
		Povoados sal = new Povoados(4242, (x, z) -> false);
		Desgaste d = new Desgaste(sal);
		Map<String, Integer> medida = new TreeMap<>();
		for (int i = 0; i < 40; i++) {
			List<Trecho> trechos = List.of(
					sal.trecho(new Povoado(Povoados.Tipo.VILA, i * 5000, 0, 100, 10 + i), new Povoado(Povoados.Tipo.VILA, i * 5000 + 3000, 1500, 100, 1000 + i)),
					i % 3 == 0 ? Povoados.avenida(new Povoado(Povoados.Tipo.CRUZAMENTO, i * 100, 0, 0, 77 + i), new Povoado(Povoados.Tipo.CRUZAMENTO, i * 100, 400, 0, 177 + i))
							: Povoados.rua(new Povoado(Povoados.Tipo.CRUZAMENTO, i * 100, 0, 0, 77 + i), new Povoado(Povoados.Tipo.CRUZAMENTO, i * 100, 400, 0, 177 + i)));
			for (Trecho t : trechos) {
				for (PostesDeLuz.Poste p : PostesDeLuz.doTrecho(t, d)) {
					List<PostesDeLuz.Peca> pecas = PostesDeLuz.pecas(p);
					if (p.feitio() == PostesDeLuz.Feitio.MADEIRA) {
						// a rede da rodovia (a atualização de variação, 17/10/2026): o poste de madeira tem as peças dele (daMadeira)
						madeira(p, pecas, medida);
						continue;
					}
					medida.merge(p.estado().name().toLowerCase(), 1, Integer::sum);
					switch (p.estado()) {
						case INTEIRO -> {
							assertEquals(PostesDeLuz.BRACO + 1 + Estrada.ALTURA_POSTE, pecas.size(), "o inteiro: " + pecas);
							PostesDeLuz.Peca alto = pecas.get(Estrada.ALTURA_POSTE - 1);
							assertEquals(Forma.COTOVELO, alto.forma(), "o alto do poste: " + alto);
							int[] f = JuntasDoPoste.passo(alto.rumo());
							// o braço sai para a pista (o contrário de fora) e o cotovelo vira para ele
							assertTrue(f[0] * p.foraX() + f[1] * p.foraZ() < 0, "o braço não vai para a pista: " + p);
							PostesDeLuz.Peca b1 = pecas.get(Estrada.ALTURA_POSTE);
							PostesDeLuz.Peca b2 = pecas.get(Estrada.ALTURA_POSTE + 1);
							assertEquals(f[0], b1.dx());
							assertEquals(f[1], b1.dz());
							assertEquals(alto.dy(), b1.dy());
							assertEquals(Forma.RETO, b1.forma());
							assertEquals(Forma.PONTA, b2.forma());
							assertEquals(alto.rumo(), b2.rumo(), "a ponta corre para fora do poste");
							PostesDeLuz.Peca luz = pecas.get(Estrada.ALTURA_POSTE + 2);
							assertEquals(PostesDeLuz.Parte.LUMINARIA, luz.parte());
							assertTrue(luz.presaNoBraco(), "a luminária não pende do braço");
							assertEquals(b2.dx(), luz.dx());
							assertEquals(b2.dz(), luz.dz());
							assertEquals(b2.dy() - 1, luz.dy());
						}
						case TOCO -> assertEquals(Forma.TOCO, pecas.get(pecas.size() - 1).forma(), "o toco sem as lascas: " + pecas);
						case CAIDO -> {
							assertEquals(Forma.TOCO, pecas.get(0).forma());
							PostesDeLuz.Peca pe = pecas.get(1);
							assertEquals(PostesDeLuz.Parte.DEITADO, pe.parte());
							assertEquals(Forma.CAIDO_PARTIDO, pe.forma());
							assertEquals(pe.rumo(), pecas.get(0).rumo(), "as lascas do toco não olham para o lado da queda");
							int[] f = JuntasDoPoste.passo(pe.rumo());
							assertEquals(f[0], pe.dx(), "o pé do caído não encosta no toco");
							assertEquals(f[1], pe.dz(), "o pé do caído não encosta no toco");
							assertEquals(0, pe.dy());
							for (int k = 2; k < pecas.size(); k++) {
								assertEquals(Forma.RETO, pecas.get(k).forma());
								assertEquals(0, pecas.get(k).dy(), "o caído fora do chão");
							}
						}
						case BATIDO, TORTO -> assertEquals(PostesDeLuz.Parte.TORTO, pecas.get(pecas.size() - 1).parte());
						case SUMIDO, INCLINADO, SEM_CRUZETA -> assertTrue(pecas.isEmpty() || p.estado() != PostesDeLuz.Estado.SUMIDO);
					}
				}
			}
		}
		System.out.println("[medida] os postes de luz de 40 rodovias e 40 ruas e avenidas, pelas peças: " + medida);
		assertTrue(medida.getOrDefault("inteiro", 0) > 100 && medida.getOrDefault("caido", 0) > 50, medida.toString());
		assertTrue(medida.getOrDefault("madeira inteiro", 0) > 20, "a madeira da rede: " + medida);
	}

	/**
	 * As peças do poste de MADEIRA da rede da rodovia (a atualização de variação, 17/10/2026): o inteiro, o tronco e a cruzeta de 3 no último
	 * bloco (o meio RETO e as pontas PONTA, de través da estrada, para fora e para dentro); o sem cruzeta, só o tronco; o toco, as lascas no
	 * alto; o caído, o toco e os deitados ao longo da estrada, no chão; o inclinado e o batido, o alto dobrado para fora da pista.
	 */
	private static void madeira(PostesDeLuz.Poste p, List<PostesDeLuz.Peca> pecas, Map<String, Integer> medida) {
		medida.merge("madeira " + p.estado().name().toLowerCase(), 1, Integer::sum);
		switch (p.estado()) {
			case INTEIRO -> {
				assertEquals(p.toco() + 2, pecas.size(), "o inteiro de madeira: " + pecas);
				for (int k = 0; k < p.toco() - 1; k++) {
					assertEquals(PostesDeLuz.Parte.POSTE, pecas.get(k).parte());
				}
				PostesDeLuz.Peca meio = pecas.get(p.toco() - 1);
				assertEquals(PostesDeLuz.Parte.BRACO, meio.parte(), "a cruzeta no alto");
				assertEquals(Forma.RETO, meio.forma());
				int[] f = JuntasDoPoste.passo(meio.rumo());
				assertTrue(Math.abs(f[0] * p.foraX() + f[1] * p.foraZ()) > 0.5, "a cruzeta não fica de través da estrada: " + p);
				for (PostesDeLuz.Peca ponta : pecas.subList(p.toco(), p.toco() + 2)) {
					assertEquals(Forma.PONTA, ponta.forma());
					assertEquals(meio.dy(), ponta.dy());
					assertEquals(1, Math.abs(ponta.dx()) + Math.abs(ponta.dz()), "a ponta não encosta no meio");
				}
			}
			case SEM_CRUZETA -> assertTrue(pecas.stream().allMatch(c -> c.parte() == PostesDeLuz.Parte.POSTE && c.forma() == Forma.RETO));
			case TOCO -> assertEquals(Forma.TOCO, pecas.get(pecas.size() - 1).forma());
			case CAIDO -> {
				assertEquals(Forma.TOCO, pecas.get(0).forma());
				for (int k = 1; k < pecas.size(); k++) {
					assertEquals(PostesDeLuz.Parte.DEITADO, pecas.get(k).parte());
					assertEquals(0, pecas.get(k).dy(), "o caído fora do chão");
				}
			}
			case INCLINADO, BATIDO, TORTO -> assertEquals(PostesDeLuz.Parte.TORTO, pecas.get(pecas.size() - 1).parte());
			case SUMIDO -> assertTrue(pecas.isEmpty());
		}
	}

	@Test
	void nosLotesOsPostesTambemSeLigam() {
		Predio.Tipo[] tipos = {Predio.Tipo.ESTACIONAMENTO, Predio.Tipo.PRACA, Predio.Tipo.IGREJA, Predio.Tipo.MERCADO, Predio.Tipo.ESCOLA,
				Predio.Tipo.PARQUE, Predio.Tipo.ESTACAO, Predio.Tipo.PLATAFORMA, Predio.Tipo.PATIO_DE_CARGA};
		SplittableRandom r = new SplittableRandom(707);
		Map<String, Integer> medida = new TreeMap<>();
		for (int i = 0; i < 360; i++) {
			Predio.Tipo tipo = tipos[i % tipos.length];
			int largura = 15 + r.nextInt(26);
			int fundo = 15 + r.nextInt(26);
			Predio p = new Predio(tipo, 100, 200, 100 + largura - 1, 200 + fundo - 1, 1, 70, Predio.Estilo.values()[r.nextInt(4)],
					Predio.Frente.values()[r.nextInt(4)], 0.97, r.nextLong());
			Volume v = Arquiteto.projetar(p, List.of());
			JuntasDoPoste.Grade g = JuntasDoPoste.doVolume(v);
			for (int y = 0; y < v.altura; y++) {
				for (int z = 0; z < v.profundidade; z++) {
					for (int x = 0; x < v.largura; x++) {
						Peca peca = v.em(x, y, z);
						if (peca == Peca.LUMINARIA) {
							boolean braco = JuntasDoPoste.debaixoDoBraco(g, x, y, z);
							boolean poste = JuntasDoPoste.emCimaDoPoste(g, x, y, z);
							medida.merge(braco ? "luminárias no braço" : poste ? "luminárias no poste" : "luminárias no teto", 1, Integer::sum);
							if (braco) {
								JuntasDoPoste.Junta j = JuntasDoPoste.junta(g, x, y + 1, z);
								assertTrue(j.forma() == Forma.PONTA || j.forma() == Forma.ABRACADEIRA, tipo + ": a luminária pende de um braço sem abraçadeira " + j);
							}
						}
						if (peca == Peca.POSTE || peca == Peca.CANO) {
							// logo abaixo de todo cotovelo, o cano (a escora da mão-francesa desce no bloco de baixo)
							if (JuntasDoPoste.junta(g, x, y, z).forma() == Forma.COTOVELO) {
								assertEquals(Tipo.POSTE, g.em(x, y - 1, z), tipo + ": o cotovelo sem o cano embaixo");
							}
						}
						if (peca == Peca.TOCO_DO_POSTE) {
							// o alto do poste partido, com as lascas: em cima do cano, com nada em cima
							medida.merge("postes partidos com as lascas (" + tipo.name().toLowerCase() + ")", 1, Integer::sum);
							assertEquals(Peca.POSTE, v.em(x, y - 1, z), tipo + ": o toco sem o cano embaixo");
							assertFalse(v.em(x, y + 1, z).solida(), tipo + ": algo em cima do toco");
						}
						if (peca == Peca.POSTE && v.em(x, y - 1, z) != Peca.POSTE) {
							// o pé de uma coluna: o poste solto (nada ao lado em toda a altura, nem no bloco de cima) de 2 ou 3
							// blocos com o alto livre é um poste partido cortado reto, sem a quebra (a revisão de 07/10/2026); o
							// mastro da bandeira passa de 3, e o poste da cerca tem a tela ao lado ou a até 2 blocos (o vão
							// da tela que caiu: o poste da cerca é inteiro, o alto reto é dele)
							int alto = y;
							while (v.em(x, alto + 1, z) == Peca.POSTE) {
								alto++;
							}
							boolean sozinho = true;
							boolean daCerca = false;
							for (int k = y; k <= alto + 1; k++) {
								for (int rumo = 0; rumo < 4; rumo++) {
									int[] f = JuntasDoPoste.passo(rumo);
									sozinho &= !v.em(x + f[0], k, z + f[1]).solida();
									for (int passo = 1; passo <= 2; passo++) {
										Peca ao = v.em(x + f[0] * passo, k, z + f[1] * passo);
										daCerca |= ao == Peca.ALAMBRADO || ao == Peca.GRADE_X || ao == Peca.GRADE_Z;
									}
								}
							}
							if (sozinho && !daCerca && !v.em(x, alto + 1, z).solida() && alto - y + 1 <= 3) {
								medida.merge("postes partidos cortados retos (" + tipo.name().toLowerCase() + " " + x + "," + y + "," + z + " de " + (alto - y + 1) + ")", 1, Integer::sum);
							}
						}
						if (peca == Peca.CANO) {
							// o cano (o braço) que encosta num poste em pé na mesma altura: o poste dobra para ele (ou é a cruz)
							int eixo = (v.rumo(x, y, z) & 1) == 1 ? 1 : 0;
							for (int rumo : new int[] {eixo, eixo + 2}) {
								int[] f = JuntasDoPoste.passo(rumo);
								if (g.em(x + f[0], y, z + f[1]) == Tipo.POSTE) {
									JuntasDoPoste.Junta j = JuntasDoPoste.junta(g, x + f[0], y, z + f[1]);
									boolean continua = g.em(x + f[0], y + 1, z + f[1]) == Tipo.POSTE;
									assertTrue(j.forma() == Forma.COTOVELO || j.forma() == Forma.CRUZ || continua, tipo + ": o braço não se liga ao poste " + j);
									if (j.forma() == Forma.COTOVELO) {
										int[] q = JuntasDoPoste.passo(j.rumo());
										assertEquals(-f[0], q[0], tipo + ": o cotovelo não vira para o braço");
										assertEquals(-f[1], q[1], tipo + ": o cotovelo não vira para o braço");
									}
									medida.merge(j.forma().name().toLowerCase() + " (" + tipo.name().toLowerCase() + ")", 1, Integer::sum);
								}
							}
						}
					}
				}
			}
		}
		System.out.println("[medida] as juntas nos lotes (360 prédios): " + medida);
		assertTrue(medida.getOrDefault("luminárias no braço", 0) > 20, medida.toString());
		assertFalse(medida.containsKey("luminárias no teto"), "luminária de lote solta, sem braço nem poste: " + medida);
		assertFalse(medida.keySet().stream().anyMatch(k -> k.startsWith("postes partidos cortados retos")), "poste partido de lote sem a quebra (as lascas): " + medida);
		for (String tipo : new String[] {"estacionamento", "mercado", "parque", "praca", "plataforma"}) {
			assertTrue(medida.getOrDefault("postes partidos com as lascas (" + tipo + ")", 0) > 0, "nenhum poste partido com as lascas: " + tipo + " " + medida);
		}
	}
}
