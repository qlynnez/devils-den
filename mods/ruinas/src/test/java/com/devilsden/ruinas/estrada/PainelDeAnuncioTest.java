package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Estacao;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Linha;
import com.devilsden.ruinas.cidade.RegraDaParte3;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Coluna;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Faixa;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Material;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Plano;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * A PAREDE DA PARTE 3 DO METRÔ (a decoração parte 3, a frente 1R, 18/10/2026): o painel de anúncio sai inteiro (as 6 peças de 3 × 2, a mesma
 * imagem e o mesmo estado) na casca da parede de azulejo, e nenhum vão (o acesso, a baldeação) o fura; o número, o orelhão e a faixa do
 * mapa nas colunas certas; a base 10 (o chão e as paredes para os outros mods) coerente com o plano; e a PROVA DO LIMITE: o plano do metrô
 * na regra de antes é o de hoje sem as peças novas, coluna a coluna (só as células com o material novo mudam). 12 metrópoles de raio 500
 * (o mundo do PlanoDoMetroTest). Nenhuma checagem é de tempo.
 */
class PainelDeAnuncioTest {
	private static final Povoados POVOADOS = new Povoados(91, (x, z) -> false);
	private static final double[] PESOS = {25, 25, 25, 25};
	static final Set<Material> NOVOS = EnumSet.of(Material.ANUNCIO, Material.MAPA, Material.NUMERO, Material.ORELHAO);

	static List<PlantaDoMetro> metros(int quantas) {
		List<PlantaDoMetro> l = new ArrayList<>();
		for (long semente = 1; l.size() < quantas && semente < 60; semente++) {
			Povoado m = new Povoado(Povoados.Tipo.METROPOLE, 5000, -3000, 470 + (int) (semente * 7 % 50), semente);
			Greide g = new Greide((x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
			PlantaDaMetropole p = PlantaDaMetropole.de(m, POVOADOS, g, List.of(), PESOS);
			if (p.metro() != null) {
				l.add(p.metro());
			}
		}
		return l;
	}

	/** O retângulo da caixa da estação no mundo (as fileiras s ± 24, as colunas ± 9). */
	static int[] caixa(PlantaDoMetro m, Estacao e) {
		Linha l = m.linhas().get(e.linha());
		int xa = l.x(e.s() - 24, -9);
		int xb = l.x(e.s() + 24, 9);
		int za = l.z(e.s() - 24, -9);
		int zb = l.z(e.s() + 24, 9);
		return new int[] {Math.min(xa, xb), Math.min(za, zb), Math.max(xa, xb), Math.max(za, zb)};
	}

	/** O material que fica no y da coluna (a última faixa que o cobre), ou null. */
	static Material material(Coluna c, int y) {
		Material m = null;
		for (Faixa f : c.faixas()) {
			if (y >= f.y0() && y <= f.y1()) {
				m = f.material();
			}
		}
		return m;
	}

	@Test
	void oPainelSaiInteiroENenhumVaoOFura() {
		int paineis = 0;
		int estacoes = 0;
		int numeros = 0;
		int orelhoes = 0;
		int mapas = 0;
		int soterrados = 0;
		Map<String, Integer> estados = new TreeMap<>();
		for (PlantaDoMetro m : metros(12)) {
			for (Estacao e : m.estacoes()) {
				estacoes++;
				int[] b = caixa(m, e);
				Plano p = PlanoDoMetro.doRetangulo(m, b[0], b[1], b[2], b[3]);
				Map<String, Integer> pecas = new HashMap<>();
				Linha li = m.linhas().get(e.linha());
				for (Coluna c : p.colunas()) {
					// só os painéis desta linha (a frente de través dela): na baldeação, a caixa pega a parede da outra linha pela metade
					boolean daEstacao = true;
					for (Faixa f : c.faixas()) {
						if (!daEstacao) {
							continue;
						}
						if (!NOVOS.contains(f.material())) {
							continue;
						}
						// a peça da parede (a casca) fica: nenhum vão (o ar) nem outra peça depois dela no mesmo y; o número e o orelhão na frente da
						// parede podem ficar debaixo do entulho da ponta caída ou do desabamento (somem; nunca voam)
						if (f.material() == Material.ANUNCIO || f.material() == Material.MAPA) {
							assertEquals(f.material(), material(c, f.y0()), "a peça nova foi coberta em " + c.x() + "," + f.y0() + "," + c.z());
						} else if (material(c, f.y0()) != f.material()) {
							soterrados++;
							continue;
						}
						if (f.material() == Material.ANUNCIO && ((f.v() >> 10 & 1) == 1) == li.norteSul()) {
							int v = f.v();
							// o painel: a imagem, o estado e a frente; a peça de 0 a 5
							String chave = (v >> 3 & 15) + "/" + (v >> 7 & 7) + "/" + (v >> 10 & 3) + "/" + (f.y0() - (v & 7) / 3);
							pecas.merge(chave + "#" + (v & 7), 1, Integer::sum);
							if ((v & 7) == 0) {
								paineis++;
								estados.merge("estado " + (v >> 7 & 7), 1, Integer::sum);
							}
						} else if (f.material() == Material.NUMERO) {
							numeros++;
						} else if (f.material() == Material.ORELHAO && (f.v() >> 5 & 1) == 0) {
							orelhoes++;
						} else if (f.material() == Material.MAPA) {
							mapas++;
						}
					}
				}
				// cada painel com as 6 peças (as peças de um painel não se repetem na mesma estação: os vizinhos têm a imagem diferente)
				Map<String, Integer> porPainel = new HashMap<>();
				for (Map.Entry<String, Integer> x : pecas.entrySet()) {
					porPainel.merge(x.getKey().split("#")[0], 1, Integer::sum);
				}
				for (Map.Entry<String, Integer> x : porPainel.entrySet()) {
					assertEquals(0, x.getValue() % 6 == 0 ? 0 : x.getValue(), "o painel " + x.getKey() + " saiu com " + x.getValue() + " peças");
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o metrô de 12 metrópoles: %d estações, %d painéis (%.1f por estação), %d ladrilhos de mapa, %d números, %d "
				+ "orelhões no mezanino (%d debaixo do entulho); %s%n", estacoes, paineis, paineis / (double) estacoes, mapas, numeros, orelhoes, soterrados,
				estados);
		assertTrue(paineis >= 4 * estacoes, "o painel é comum: " + paineis + " em " + estacoes + " estações");
		assertTrue(mapas > 0 && numeros > 0, "sem mapa ou sem número");
	}

	@Test
	void naRegraDeAntesOPlanoEOMesmoSemAsPecasNovas() {
		int colunas = 0;
		int mudaram = 0;
		for (PlantaDoMetro m : metros(6)) {
			for (Estacao e : m.estacoes()) {
				int[] b = caixa(m, e);
				// a prova da 1R é com a 2R desligada (a da 2R é o MetroDa2RTest)
				Plano hoje = com.devilsden.ruinas.cidade.RegraDa2R.naRegraDeAntes(() -> PlanoDoMetro.doRetangulo(m, b[0], b[1], b[2], b[3]));
				Plano antes = RegraDaParte3.naRegraDeAntes(() -> PlanoDoMetro.doRetangulo(m, b[0], b[1], b[2], b[3]));
				assertEquals(antes.colunas().size(), hoje.colunas().size());
				for (int i = 0; i < hoje.colunas().size(); i++) {
					Coluna h = hoje.colunas().get(i);
					Coluna a = antes.colunas().get(i);
					List<Faixa> semNovas = new ArrayList<>();
					for (Faixa f : h.faixas()) {
						if (!NOVOS.contains(f.material())) {
							semNovas.add(f);
						}
					}
					assertEquals(a.faixas(), semNovas, "a coluna " + h.x() + "," + h.z() + " mudou além das peças novas");
					assertEquals(a.fundo(), h.fundo());
					colunas++;
					mudaram += semNovas.size() != h.faixas().size() ? 1 : 0;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova do limite do metrô: %d colunas, %d com as peças novas e o resto igual%n", colunas, mudaram);
		assertTrue(mudaram > 0);
	}

	@Test
	void aBase10ConfereComOPlano() {
		Map<PlantaDoMetro.Chao, Integer> conta = new TreeMap<>();
		int paredes = 0;
		Map<Material, Integer> lastros = new TreeMap<>();
		for (PlantaDoMetro m : metros(4)) {
			for (Estacao e : m.estacoes()) {
				int[] b = caixa(m, e);
				Plano p = PlanoDoMetro.doRetangulo(m, b[0] - 4, b[1] - 4, b[2] + 4, b[3] + 4);
				Map<Long, Coluna> porXZ = new HashMap<>();
				for (Coluna c : p.colunas()) {
					porXZ.put(((long) c.x() << 32) ^ (c.z() & 0xFFFFFFFFL), c);
				}
				for (PlantaDoMetro.ChaoDoMetro c : m.chaoEm(b[0], b[1], b[2], b[3])) {
					conta.merge(c.chao(), 1, Integer::sum);
					if (c.chao() == PlantaDoMetro.Chao.PATAMAR || c.chao() == PlantaDoMetro.Chao.PASSAGEM) {
						continue;
					}
					Coluna col = porXZ.get(((long) c.x() << 32) ^ (c.z() & 0xFFFFFFFFL));
					assertTrue(col != null, "o chão fora do plano: " + c);
					Material piso = material(col, c.y());
					Material emCima = material(col, c.y() + 1);
					if (c.chao() == PlantaDoMetro.Chao.LASTRO) {
						// o conserto do metrô (30/10/2026): o y do lastro é o bloco do topo dele (dava o do ar de cima, um acima)
						lastros.merge(piso == null ? Material.AR : piso, 1, Integer::sum);
						assertTrue(piso == Material.LASTRO || piso == Material.LASTRO_INCLINADO || piso == Material.TRILHO, () -> "o lastro fora do lastro: " + c
								+ " (" + piso + "; a cota " + m.estacoes().get(c.estacao()).cota() + ", " + m.linhas().get(c.linha()).classe() + ", o lado "
								+ m.linhas().get(c.linha()).lado(c.x(), c.z()) + "; " + col.faixas().stream().filter(f -> f.y1() >= c.y() - 2 && f.y0() <= c.y() + 2)
										.map(f -> f.y0() + "-" + f.y1() + ":" + f.material() + "/" + f.v()).toList() + ")");
						assertTrue(emCima != Material.LASTRO && emCima != Material.LASTRO_INCLINADO && emCima != Material.TRILHO, "lastro em cima do lastro: "
								+ c + " (" + emCima + ")");
						assertFalse(m.naLaje(c), "o lastro na laje: " + c);
						continue;
					}
					assertTrue(piso != null && piso != Material.AR, "o piso não é firme: " + c + " (" + piso + ")");
					assertTrue(emCima == null || emCima == Material.AR, "o chão tem algo em cima: " + c + " (" + emCima + ")");
					double pl = m.estacoes().get(c.estacao()).plataforma();
					boolean meio = c.chao() != PlantaDoMetro.Chao.MEZANINO && pl - Math.floor(pl) >= 0.5;
					assertEquals(meio, m.naLaje(c), "a laje de meio bloco: " + c + " " + piso);
				}
				for (PlantaDoMetro.ParedeDeAzulejo w : m.paredesEm(b[0], b[1], b[2], b[3])) {
					paredes++;
					int[] f = Sinalizacao.passo(w.rumo());
					Coluna atras = porXZ.get(((long) (w.x() + f[0]) << 32) ^ (w.z() + f[1] & 0xFFFFFFFFL));
					assertTrue(atras != null, "a parede fora do plano: " + w);
					assertEquals(Material.AZULEJO, material(atras, w.y() + 1), "atrás da célula não é o azulejo: " + w);
					assertTrue(w.altura() >= 3, "a altura livre: " + w);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a base 10 em 4 metrópoles: %s; %d células de parede livres; o bloco do lastro: %s%n", conta, paredes,
				lastros);
		assertTrue(conta.getOrDefault(PlantaDoMetro.Chao.LASTRO, 0) > 0 && conta.getOrDefault(PlantaDoMetro.Chao.PATAMAR, 0) > 0);
		assertTrue(conta.getOrDefault(PlantaDoMetro.Chao.PLATAFORMA, 0) + conta.getOrDefault(PlantaDoMetro.Chao.ILHA, 0) > 0);
		assertTrue(paredes > 0);
		assertFalse(conta.isEmpty());
	}
}
