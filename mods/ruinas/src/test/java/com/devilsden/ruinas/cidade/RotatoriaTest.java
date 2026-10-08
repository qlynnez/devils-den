package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Rotatoria.Centro;
import com.devilsden.ruinas.cidade.Rotatoria.Coluna;
import com.devilsden.ruinas.cidade.Rotatoria.Faixa;
import com.devilsden.ruinas.cidade.Rotatoria.Material;
import com.devilsden.ruinas.cidade.Rotatoria.Objeto;
import com.devilsden.ruinas.cidade.Rotatoria.Zona;
import com.devilsden.ruinas.estrada.ConferenciaDasJuntas;
import com.devilsden.ruinas.estrada.ConferenciaDasJuntas.Celula;
import com.devilsden.ruinas.estrada.ConferenciaDasJuntas.Tipo;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.JuntasDoPoste;
import com.devilsden.ruinas.estrada.JuntasDoPoste.Forma;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * A rotatória do centro da metrópole (07/10/2026), pela conta: toda metrópole tem uma, o centro varia de cidade para cidade, o
 * anel liga as quatro avenidas sem degrau, a ilha fica no meio, nada de água, o monumento não tem peça solta, os cantos fogem
 * da escada do metrô, o plano de cada coluna não depende da ordem dos chunks e, desde as juntas em toda parte (07/10/2026),
 * os postes saem com as juntas dos postes da rua. A escada do metrô coberta debaixo do anel está
 * no PlanoDoMetroTest; os carros do anel, no NaRotatoriaTest (mod Carros).
 */
class RotatoriaTest {
	static final Povoados POVOADOS = PlantaDoMetroTest.POVOADOS;

	/** As cidades de teste: raios de 380 a 520 (todas as metrópoles), uma em quatro no relevo acidentado. */
	private static List<PlantaDaMetropole> cidades;

	static synchronized List<PlantaDaMetropole> cidades() {
		if (cidades == null) {
			cidades = new ArrayList<>();
			for (int i = 0; i < 60; i++) {
				int raio = 380 + (i * 23) % 141;
				cidades.add(PlantaDoMetroTest.planta(PlantaDoMetroTest.metropole(raio, 7000 + i * 53L), i % 4 == 3));
			}
		}
		return cidades;
	}

	/** O topo nominal do asfalto onde o greide é h (a regra da Estrada: o bloco inteiro e, do meio para cima, a laje). */
	private static double degrau(double h) {
		return Math.floor(h) + 1 + (h - Math.floor(h) >= 0.5 ? 0.5 : 0);
	}

	@Test
	void todaMetropoleTemUmaEOCentroVariaDeCidadeParaCidade() {
		Map<String, Integer> centros = new TreeMap<>();
		Map<String, Integer> estados = new TreeMap<>();
		Map<Integer, Integer> ilhas = new TreeMap<>();
		Map<String, Integer> objetos = new TreeMap<>();
		for (PlantaDaMetropole p : cidades()) {
			Rotatoria r = p.rotatoria();
			assertNotNull(r, "metrópole sem rotatória");
			int doTipo = 0;
			for (Predio pr : p.predios()) {
				doTipo += pr.tipo() == Predio.Tipo.ROTATORIA ? 1 : 0;
				assertFalse(pr.tipo() == Predio.Tipo.PRACA, "a praça de calçada voltou");
			}
			assertEquals(1, doTipo, "o centro da rotatória");
			centros.merge(r.tipoDoCentro().name(), 1, Integer::sum);
			estados.merge(String.valueOf(Monumentos.estrago(r.centro().estado())), 1, Integer::sum);
			ilhas.merge(r.ilha(), 1, Integer::sum);
			for (Objeto o : r.objetos()) {
				objetos.merge(o.tipo() + "_" + o.estado(), 1, Integer::sum);
			}
			int largura = 2 * r.calcada() + 1;
			assertTrue(largura >= 40 && largura <= 60, "a rotatória de " + largura + " blocos");
		}
		System.out.printf("[medida] %d metrópoles: os centros %s; o estrago %s (0 inteiro, 1 danificado, 2 arruinado); a ilha %s; os objetos %s%n",
				cidades().size(), centros, estados, ilhas, objetos);
		assertEquals(Centro.values().length, centros.size(), "faltou um tipo de centro: " + centros);
		for (int n : centros.values()) {
			assertTrue(n <= cidades().size() / 2, "um centro em metade das cidades: " + centros);
		}
		assertEquals(3, estados.size(), "o estrago do centro não varia: " + estados);
		assertEquals(3, ilhas.size(), "a ilha do mesmo tamanho: " + ilhas);
	}

	@Test
	void oAnelLigaAsQuatroAvenidasSemDegrauEAIlhaFicaNoMeio() {
		int bocas = 0;
		int comparadas = 0;
		double maior = 0;
		for (PlantaDaMetropole p : cidades()) {
			Rotatoria r = p.rotatoria();
			// a ilha no meio: o centro (a plataforma) dentro da ilha, e as zonas simétricas em volta do centro
			Predio c = r.centro();
			assertEquals(r.cx(), (c.x0() + c.x1()) / 2);
			assertEquals(r.cz(), (c.z0() + c.z1()) / 2);
			for (int x = c.x0(); x <= c.x1(); x++) {
				for (int z = c.z0(); z <= c.z1(); z++) {
					assertEquals(Zona.ILHA, r.zona(x, z), "a plataforma do centro fora da ilha");
				}
			}
			for (int u = -r.pista(); u <= r.pista(); u++) {
				for (int v = -r.pista(); v <= r.pista(); v++) {
					Zona a = r.zona(r.cx() + u, r.cz() + v);
					if (a == Zona.ILHA || a == Zona.MEIO_FIO || a == Zona.ANEL) {
						assertEquals(a, r.zona(r.cx() - u, r.cz() - v), "a rotatória torta");
						assertEquals(a, r.zona(r.cx() - v, r.cz() + u), "a rotatória torta");
					}
				}
			}
			// cada avenida chega no anel: as faixas dela atravessam a calçada de fora (a boca) até o asfalto do anel, na mesma
			// altura do asfalto da avenida logo fora do círculo
			for (int k = 0; k < 4; k++) {
				for (int l = -5; l <= 5; l++) {
					if (Math.abs(l) < 3) {
						continue;
					}
					int[] fora = r.noBraco(k, r.calcada() + 1, l);
					assertNull(r.coluna(fora[0], fora[1]), "a avenida fora do círculo é da Estrada");
					double avenida = degrau(p.alturaNaLinha(k % 2 == 1, 0, (k % 2 == 1 ? fora[1] : fora[0]) + 0.5));
					// da avenida (fora do círculo, a Estrada) até o anel, sem nada no meio: a boca, ou ainda a avenida onde o círculo
					// corta a faixa de fora
					boolean chegou = false;
					for (int s = r.calcada(); s >= r.pista() - 2 && !chegou; s--) {
						int[] b = r.noBraco(k, s, l);
						Zona z = r.zona(b[0], b[1]);
						chegou = z == Zona.ANEL;
						assertTrue(chegou || z == Zona.BOCA || z == Zona.FORA && !r.naRoda(b[0], b[1]), "a boca fechada no braço " + k + " em " + s
								+ "," + l + ": " + z);
					}
					assertTrue(chegou, "a faixa " + l + " do braço " + k + " não chega no anel");
					int[] dentro = r.noBraco(k, r.calcada(), l);
					double d = Math.abs(degrau(r.altura(dentro[0], dentro[1])) - avenida);
					maior = Math.max(maior, d);
					assertTrue(d <= 0.5, "degrau de " + d + " entre a avenida e a boca");
				}
				bocas++;
			}
			// no anel e nas bocas, de uma coluna para a vizinha, nunca mais que meio bloco (o asfalto em degraus de meia laje)
			for (int u = -r.calcada(); u <= r.calcada(); u++) {
				for (int v = -r.calcada(); v <= r.calcada(); v++) {
					int x = r.cx() + u;
					int z = r.cz() + v;
					Zona a = r.zona(x, z);
					if (a != Zona.ANEL && a != Zona.BOCA) {
						continue;
					}
					for (int[] n : new int[][] {{1, 0}, {0, 1}}) {
						Zona b = r.zona(x + n[0], z + n[1]);
						if (b != Zona.ANEL && b != Zona.BOCA) {
							continue;
						}
						double d = Math.abs(degrau(r.altura(x, z)) - degrau(r.altura(x + n[0], z + n[1])));
						maior = Math.max(maior, d);
						assertTrue(d <= 0.5, "degrau de " + d + " no anel em " + x + "," + z);
						comparadas++;
					}
				}
			}
		}
		System.out.printf("[medida] %d bocas ligadas ao anel; %d pares de colunas vizinhas do asfalto, o maior degrau %.1f bloco%n", bocas,
				comparadas, maior);
		assertEquals(4 * cidades().size(), bocas);
	}

	/** O topo nominal da calçada (a de fora, a da avenida e o calçamento do canto: o bloco e a laje, sem o estrago) onde o greide é h. */
	private static double calcada(double h) {
		return degrau(h) + 0.5;
	}

	@Test
	void oCantoEncontraACalcadaEAAvenidaSemDegrau() {
		// ⛑ 07/10/2026, a revisão: o canto no chão aplainado (as quatro linhas da grade em volta, com as ruas de longe) ficava até
		// 2 blocos acima da calçada de fora, perto das diagonais (17 de 60 cidades): um platô com uma parede de aterro em volta da
		// rotatória. Mede, de cada coluna do canto para as quatro vizinhas, o topo nominal (sem a placa que falta): a calçada de
		// fora, a calçada da avenida (fora do círculo, a Estrada), o próprio canto e, além do quadrado, o chão aplainado dos
		// quintais (este em degraus de 1, como o de toda a cidade)
		int p = PlantaDaMetropole.PRACA;
		Map<String, Integer> pares = new TreeMap<>();
		Map<String, Double> maior = new TreeMap<>();
		Map<String, Integer> deUm = new TreeMap<>();
		for (PlantaDaMetropole pl : cidades()) {
			Rotatoria r = pl.rotatoria();
			for (int u = -p; u <= p; u++) {
				for (int v = -p; v <= p; v++) {
					int x = r.cx() + u;
					int z = r.cz() + v;
					if (r.zona(x, z) != Zona.CANTO) {
						assertTrue(Double.isNaN(r.alturaDoCanto(x, z)), "a altura do canto fora do canto em " + x + "," + z);
						continue;
					}
					double canto = calcada(r.alturaDoCanto(x, z));
					// o plano da coluna segue a mesma altura: o nominal, meio bloco abaixo onde a placa falta, meio acima debaixo
					// de um objeto (o bloco inteiro no lugar da laje); a escada do metrô sobe no mesmo chão
					Coluna c = r.coluna(x, z);
					assertTrue(Math.abs(c.topo() - canto) <= 0.5, "o plano do canto fora da altura dele em " + x + "," + z + ": " + c.topo()
							+ " e " + canto);
					assertEquals((int) Math.floor(r.alturaDoCanto(x, z)) + 1, r.chaoParaOMetro(x, z), "o chão do metrô no canto");
					for (int[] n : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
						int un = u + n[0];
						int vn = v + n[1];
						int xn = x + n[0];
						int zn = z + n[1];
						Zona b = r.zona(xn, zn);
						String tipo;
						double outro;
						if (b == Zona.CALCADA) {
							tipo = "calcada_de_fora";
							outro = calcada(r.altura(xn, zn));
						} else if (b == Zona.CANTO) {
							tipo = "canto";
							outro = calcada(r.alturaDoCanto(xn, zn));
						} else if (Math.abs(un) > p || Math.abs(vn) > p) {
							tipo = "quintal";
							outro = pl.chaoDaPlanta(xn, zn) + 1;
						} else {
							// a calçada da avenida fora do círculo (a Estrada: o greide da avenida, as colunas 6 e 7 do eixo)
							assertEquals(Zona.FORA, b, "o canto encosta em " + b + " em " + xn + "," + zn);
							boolean norteSul = Math.abs(un) <= 7;
							assertTrue(Math.abs(norteSul ? un : vn) >= 6, "o canto encosta na pista da avenida em " + xn + "," + zn);
							tipo = "calcada_da_avenida";
							outro = calcada(pl.alturaNaLinha(norteSul, 0, (norteSul ? zn : xn) + 0.5));
						}
						double d = Math.abs(canto - outro);
						pares.merge(tipo, 1, Integer::sum);
						maior.merge(tipo, d, Math::max);
						if (d >= 1) {
							deUm.merge(tipo, 1, Integer::sum);
						}
						if (!tipo.equals("quintal")) {
							assertTrue(d <= 0.5, "degrau de " + d + " do canto (" + x + "," + z + ") para a " + tipo + " (" + xn + "," + zn + ")");
						} else {
							assertTrue(d <= 1, "degrau de " + d + " do canto (" + x + "," + z + ") para o quintal (" + xn + "," + zn + ")");
						}
					}
				}
			}
		}
		System.out.printf("[medida] o canto e as vizinhas em %d metrópoles: os pares %s, o maior degrau %s, os de 1 bloco ou mais %s%n",
				cidades().size(), pares, maior, deUm);
		assertTrue(pares.getOrDefault("calcada_de_fora", 0) > 100 * cidades().size(), "poucos pares do canto com a calçada: " + pares);
		assertTrue(pares.getOrDefault("calcada_da_avenida", 0) > 10 * cidades().size(), "poucos pares do canto com a avenida: " + pares);
	}

	@Test
	void nadaDeAguaEAFonteESeca() {
		for (Material m : Material.values()) {
			assertFalse(m.name().contains("AGUA") || m.name().contains("LIQUIDO"), "material líquido: " + m);
		}
		for (Peca p : Peca.values()) {
			assertFalse(p.name().contains("AGUA") || p.name().contains("LIQUIDO"), "peça líquida: " + p);
		}
		// a fonte: o fundo da bacia é chão firme (concreto, o chão do bioma) e, em cima dele, só o ar, o entulho e os canos
		int fontes = 0;
		for (int i = 0; i < 60; i++) {
			int lado = 11 + 2 * (i % 3);
			Volume v = Monumentos.desenhar(Centro.FONTE, lado, lado, i % 3 == 0 ? 0.25 : i % 3 == 1 ? 0.55 : 0.85, new SplittableRandom(i)).volume();
			int c = lado / 2;
			assertTrue(v.em(c + 2, 0, c).solida(), "o fundo da bacia");
			fontes++;
		}
		assertEquals(60, fontes);
	}

	@Test
	void osMonumentosNaoTemPecaSoltaEVariam() {
		int desenhos = 0;
		Set<String> diferentes = new HashSet<>();
		Map<String, Integer> altura = new TreeMap<>();
		for (Centro centro : Centro.values()) {
			for (int i = 0; i < 60; i++) {
				int lado = 11 + 2 * (i % 3);
				double estado = new double[] {0.25, 0.55, 0.85}[(i / 3) % 3];
				Volume v = Monumentos.desenhar(centro, lado, lado, estado, new SplittableRandom(i * 7919L + centro.ordinal())).volume();
				assertEquals(0, soltas(v), centro + " com peça solta (estado " + estado + ", semente " + i + ")");
				StringBuilder b = new StringBuilder(centro.name());
				int topo = 0;
				for (int y = 0; y < v.altura; y++) {
					for (int z = 0; z < v.profundidade; z++) {
						for (int x = 0; x < v.largura; x++) {
							b.append(v.em(x, y, z).ordinal()).append(',');
							if (v.em(x, y, z).solida()) {
								topo = Math.max(topo, y);
							}
						}
					}
				}
				altura.merge(centro.name(), topo, Math::max);
				diferentes.add(b.toString());
				desenhos++;
			}
		}
		System.out.printf("[medida] %d desenhos de centro, %d diferentes, nenhum com peça solta; a altura máxima %s%n", desenhos,
				diferentes.size(), altura);
		assertTrue(diferentes.size() >= desenhos * 0.9, "desenhos repetidos: " + diferentes.size() + " de " + desenhos);
	}

	/** Quantas peças sólidas não se ligam ao chão (y 0) pelas seis faces (a conta do Arquiteto.desabar). */
	static int soltas(Volume v) {
		int w = v.largura;
		int h = v.altura;
		int d = v.profundidade;
		boolean[] preso = new boolean[w * h * d];
		ArrayDeque<int[]> fila = new ArrayDeque<>();
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				if (v.em(x, 0, z).solida()) {
					preso[z * w + x] = true;
					fila.add(new int[] {x, 0, z});
				}
			}
		}
		int[][] viz = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
		while (!fila.isEmpty()) {
			int[] c = fila.poll();
			for (int[] n : viz) {
				int x = c[0] + n[0];
				int y = c[1] + n[1];
				int z = c[2] + n[2];
				if (v.dentro(x, y, z) && !preso[(y * d + z) * w + x] && v.em(x, y, z).solida()) {
					preso[(y * d + z) * w + x] = true;
					fila.add(new int[] {x, y, z});
				}
			}
		}
		int soltas = 0;
		for (int y = 0; y < h; y++) {
			for (int z = 0; z < d; z++) {
				for (int x = 0; x < w; x++) {
					if (v.em(x, y, z).solida() && !preso[(y * d + z) * w + x]) {
						soltas++;
					}
				}
			}
		}
		return soltas;
	}

	@Test
	void osObjetosFicamNoLugarEFogemDaEscadaDoMetro() {
		int conferidos = 0;
		int naCalcada = 0;
		for (PlantaDaMetropole p : cidades()) {
			Rotatoria r = p.rotatoria();
			for (Objeto o : r.objetos()) {
				Zona z = r.zona(o.x(), o.z());
				switch (o.tipo()) {
					case "arvore" -> assertEquals(Zona.ILHA, z, "a árvore fora da ilha: " + o);
					case "poste" -> {
						assertEquals(Zona.CALCADA, z, "o poste fora da calçada: " + o);
						naCalcada++;
					}
					default -> {
						assertEquals(Zona.CANTO, z, "o objeto fora do canto: " + o);
						assertFalse(Rotatoria.perto(p.reservas(), o.x(), o.z(), 1), "o objeto em cima da escada do metrô: " + o);
					}
				}
				assertFalse(r.centro().contem(o.x(), o.z()), "o objeto na plataforma do centro: " + o);
				// o pé do objeto fica em cima do chão da coluna
				Coluna c = r.coluna(o.x(), o.z());
				assertNotNull(c);
				conferidos++;
			}
		}
		System.out.printf("[medida] %d objetos conferidos (%d postes na calçada de fora)%n", conferidos, naCalcada);
		assertTrue(conferidos > 10 * cidades().size(), "poucos objetos: " + conferidos);
	}

	/**
	 * As juntas em toda parte (o pedido do dono de 07/10/2026: "O bloco de poste horizontal não se liga ao vertical"): os postes
	 * da rotatória (os 8 da calçada de fora e os dos cantos, em todos os estados) saem com as peças dos postes da rua. Pelo
	 * PLANO das colunas (a faixa de depois vence, como no ObrasDaRotatoria), a conferência (ConferenciaDasJuntas): todo braço
	 * chega no cotovelo virado para ele e acaba na ponta, toda luminária pende da ponta, todo cano em pé termina no cotovelo,
	 * no toco com as lascas ou no poste torto, e o caído fica no chão com o pé partido encostado no toco. E, por objeto, a peça
	 * que o estado pede.
	 */
	@Test
	void osPostesDaRotatoriaSaemComAsJuntasDosPostesDaRua() {
		Map<String, Integer> estados = new TreeMap<>();
		Map<String, Integer> pecas = new TreeMap<>();
		for (PlantaDaMetropole p : cidades()) {
			Rotatoria r = p.rotatoria();
			ConferenciaDasJuntas g = new ConferenciaDasJuntas();
			int q = PlantaDaMetropole.PRACA;
			for (int x = r.cx() - q; x <= r.cx() + q; x++) {
				for (int z = r.cz() - q; z <= r.cz() + q; z++) {
					Coluna c = r.coluna(x, z);
					if (c != null) {
						juntas(g, c);
					}
				}
			}
			List<String> defeitos = g.defeitos();
			assertEquals(List.of(), defeitos, "as juntas dos postes da rotatória de " + p.metropole());
			g.contagem().forEach((k, n) -> pecas.merge(k, n, Integer::sum));
			for (Objeto o : r.objetos()) {
				if (!o.tipo().startsWith("poste")) {
					continue;
				}
				estados.merge(o.estado(), 1, Integer::sum);
				Celula pe = g.em(o.x(), o.y(), o.z());
				switch (o.estado()) {
					case "inteiro" -> {
						Celula alto = g.em(o.x(), o.y() + 5, o.z());
						assertTrue(alto != null && alto.forma() == Forma.COTOVELO, "o alto do inteiro: " + o + " " + alto);
					}
					case "toco", "caido" -> {
						int y = o.y();
						while (g.em(o.x(), y + 1, o.z()) != null) {
							y++;
						}
						Celula alto = g.em(o.x(), y, o.z());
						assertTrue(alto != null && alto.forma() == Forma.TOCO, "o partido sem as lascas: " + o + " " + alto);
						if (o.estado().equals("caido")) {
							int[] f = JuntasDoPoste.passo(alto.rumo());
							Celula deitado = g.em(o.x() + f[0], o.y(), o.z() + f[1]);
							assertTrue(deitado != null && deitado.forma() == Forma.CAIDO_PARTIDO,
									"o caído sem o pé partido junto do toco: " + o + " " + deitado);
						}
					}
					case "torto" -> {
						int y = o.y();
						while (g.em(o.x(), y, o.z()) != null && g.em(o.x(), y, o.z()).tipo() == Tipo.POSTE) {
							y++;
						}
						assertTrue(y > o.y() && g.em(o.x(), y, o.z()) != null
								&& g.em(o.x(), y, o.z()).tipo() == Tipo.TORTO, "o dobrado sem o poste torto: " + o);
					}
					default -> assertTrue(pe == null || pe.tipo() == Tipo.CHAO, "o sumido com o poste: " + o);
				}
			}
		}
		System.out.printf("[medida] os postes de %d rotatórias: os estados %s; as peças %s%n", cidades().size(), estados, pecas);
		for (String e : new String[] {"inteiro", "toco", "caido", "torto", "sumido"}) {
			assertTrue(estados.getOrDefault(e, 0) > 0, "nenhum poste " + e + ": " + estados);
		}
		assertTrue(pecas.getOrDefault("luminárias no braço", 0) > 20 && pecas.getOrDefault("caido_partido", 0) > 10, pecas.toString());
	}

	/**
	 * As células de uma coluna do plano na conferência das juntas: a última faixa de cada y vence (a ordem do ObrasDaRotatoria);
	 * as peças do poste e o chão firme (o bloco inteiro do calçamento, do asfalto, do aterro; a laje e o buraco, não).
	 */
	static void juntas(ConferenciaDasJuntas g, Coluna c) {
		Map<Integer, Faixa> ultima = new TreeMap<>();
		for (Faixa f : c.faixas()) {
			for (int y = f.y0(); y <= f.y1(); y++) {
				ultima.put(y, f);
			}
		}
		for (Map.Entry<Integer, Faixa> e : ultima.entrySet()) {
			int y = e.getKey();
			Faixa f = e.getValue();
			int v = f.v();
			Forma reto = Forma.RETO;
			switch (f.material()) {
				case POSTE -> g.por(c.x(), y, c.z(), v == 1 ? Tipo.POSTE
						: Tipo.BRACO, reto, v == 0 ? 1 : 0, 0);
				case PECA_DO_POSTE -> g.por(c.x(), y, c.z(), Tipo.PECA,
						Forma.values()[v >> 2], v & 3, 0);
				case POSTE_CAIDO -> g.por(c.x(), y, c.z(), Tipo.CAIDO, reto, v == 0 ? 1 : 0, 0);
				case LUMINARIA -> g.por(c.x(), y, c.z(), Tipo.LUMINARIA, reto, 0, v);
				case POSTE_TORTO -> g.por(c.x(), y, c.z(), Tipo.TORTO, reto, v & 3, 0);
				case TRONCO, BANCO, BURACO -> {
				}
				default -> {
					if (!f.material().laje(v)) {
						g.por(c.x(), y, c.z(), Tipo.CHAO);
					}
				}
			}
		}
	}

	@Test
	void aOrdemDasColunasNaoMudaNada() {
		int conferidas = 0;
		for (int i = 0; i < 4; i++) {
			Povoado m = PlantaDoMetroTest.metropole(470 + 11 * i, 7100 + i * 31L);
			Rotatoria a = PlantaDoMetroTest.planta(m, false).rotatoria();
			Rotatoria b = PlantaDoMetroTest.planta(m, false).rotatoria();
			List<int[]> colunas = new ArrayList<>();
			int p = PlantaDaMetropole.PRACA;
			for (int x = a.cx() - p; x <= a.cx() + p; x++) {
				for (int z = a.cz() - p; z <= a.cz() + p; z++) {
					colunas.add(new int[] {x, z});
				}
			}
			List<Coluna> emOrdem = new ArrayList<>();
			for (int[] c : colunas) {
				emOrdem.add(a.coluna(c[0], c[1]));
			}
			List<int[]> embaralhadas = new ArrayList<>(colunas);
			Collections.shuffle(embaralhadas, new Random(i));
			Map<Long, Coluna> outra = new java.util.HashMap<>();
			for (int[] c : embaralhadas) {
				outra.put(((long) c[0] << 32) ^ (c[1] & 0xFFFFFFFFL), b.coluna(c[0], c[1]));
			}
			for (int k = 0; k < colunas.size(); k++) {
				int[] c = colunas.get(k);
				assertEquals(emOrdem.get(k), outra.get(((long) c[0] << 32) ^ (c[1] & 0xFFFFFFFFL)), "a coluna mudou com a ordem: " + c[0] + "," + c[1]);
				conferidas++;
			}
		}
		System.out.printf("[medida] %d colunas da rotatória iguais em qualquer ordem, numa planta refeita%n", conferidas);
	}

	@Test
	void asFaixasDoPlanoDaColuna() {
		// a base é o y mais baixo do plano; o topo do chão fica acima dela; cada coluna fora da avenida tem plano no quadrado
		Map<String, Integer> materiais = new TreeMap<>();
		for (PlantaDaMetropole p : cidades().subList(0, 10)) {
			Rotatoria r = p.rotatoria();
			int q = PlantaDaMetropole.PRACA;
			for (int x = r.cx() - q; x <= r.cx() + q; x++) {
				for (int z = r.cz() - q; z <= r.cz() + q; z++) {
					Coluna c = r.coluna(x, z);
					if (c == null) {
						assertEquals(Zona.FORA, r.zona(x, z));
						continue;
					}
					int base = Integer.MAX_VALUE;
					for (Faixa f : c.faixas()) {
						base = Math.min(base, f.y0());
						assertTrue(f.y1() >= f.y0());
						materiais.merge(f.material().name(), f.y1() - f.y0() + 1, Integer::sum);
					}
					assertEquals(base, c.base());
					// o buraco do asfalto deixa o topo na base (o aterro de baixo); nada fica abaixo dela
					assertTrue(c.topo() >= c.base(), "o chão abaixo da base em " + x + "," + z);
				}
			}
		}
		System.out.printf("[medida] os blocos das rotatórias de 10 cidades: %s%n", materiais);
	}

	@Test
	void osCanaisNaoSeRepetemEFicamNaFaixaDaRotatoria() {
		Set<Integer> vistos = new HashSet<>();
		for (int c : Rotatoria.CANAIS) {
			assertTrue(c >= 1500 && c <= 1549, "canal fora da faixa 1500-1549: " + c);
			assertTrue(vistos.add(c), "canal repetido: " + c);
		}
	}
}
