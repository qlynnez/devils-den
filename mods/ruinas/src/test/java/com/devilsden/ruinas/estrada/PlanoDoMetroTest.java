package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Acesso;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Estacao;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Linha;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Coluna;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Faixa;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Material;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Plano;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * O plano do metrô no chunk (M4A1c): nem a ordem nem a divisa dos chunks mudam nada, nada sobe à superfície fora dos
 * acessos e dos afundamentos, nenhum prédio é cavado, a passagem do acesso chega na plataforma, a escada do acesso sobe
 * degrau a degrau, e as contagens de uma cidade.
 */
class PlanoDoMetroTest {
	private static final Povoados POVOADOS = new Povoados(91, (x, z) -> false);
	private static final double[] PESOS = {25, 25, 25, 25};

	private static PlantaDaMetropole planta(int raio, long semente) {
		Povoado m = new Povoado(Povoados.Tipo.METROPOLE, 5000, -3000, raio, semente);
		Greide g = new Greide((x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
		return PlantaDaMetropole.de(m, POVOADOS, g, List.of(), PESOS);
	}

	/** Os chunks (os cantos) que o metrô da cidade toca. */
	private static List<int[]> chunks(PlantaDaMetropole p) {
		Povoado c = p.metropole();
		List<int[]> lista = new ArrayList<>();
		int r = c.raio();
		for (int cx = Math.floorDiv(c.x() - r, 16); cx <= Math.floorDiv(c.x() + r, 16); cx++) {
			for (int cz = Math.floorDiv(c.z() - r, 16); cz <= Math.floorDiv(c.z() + r, 16); cz++) {
				if (p.metro().encosta(cx * 16, cz * 16, cx * 16 + 15, cz * 16 + 15)) {
					lista.add(new int[] {cx * 16, cz * 16});
				}
			}
		}
		return lista;
	}

	private static String texto(Plano plano) {
		StringBuilder b = new StringBuilder();
		for (Coluna c : plano.colunas()) {
			b.append(texto(c)).append('\n');
		}
		return b.toString();
	}

	/** A coluna em texto: o lugar, o fundo e as faixas na ordem de escrita. */
	private static String texto(Coluna c) {
		StringBuilder b = new StringBuilder();
		b.append(c.x()).append(',').append(c.z()).append('|').append(c.fundo()).append(':');
		for (Faixa f : c.faixas()) {
			b.append(f.y0()).append('-').append(f.y1()).append(f.material()).append(f.v()).append(';');
		}
		return b.toString();
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/** As colunas do plano, chunk a chunk, como o jogo pede (cada chunk feito uma vez, na primeira coluna pedida dele). */
	private static final class Colunas {
		final PlantaDoMetro m;
		final Map<Long, Coluna> feitas = new HashMap<>();
		final Set<Long> chunks = new HashSet<>();

		Colunas(PlantaDoMetro m) {
			this.m = m;
		}

		Coluna em(int x, int z) {
			int cx = Math.floorDiv(x, 16);
			int cz = Math.floorDiv(z, 16);
			if (this.chunks.add(chave(cx, cz))) {
				for (Coluna c : PlanoDoMetro.doChunk(this.m, cx * 16, cz * 16).colunas()) {
					this.feitas.put(chave(c.x(), c.z()), c);
				}
			}
			return this.feitas.get(chave(x, z));
		}
	}

	/**
	 * A planta é determinística: a mesma cidade refeita numa instância nova, com os chunks pedidos noutra ordem, dá o mesmo
	 * plano em cada chunk. (A divisa dos chunks é o oPlanoNaoDependeDaDivisaDosChunks.)
	 */
	@Test
	void aOrdemDosChunksNaoMudaNada() {
		PlantaDaMetropole a = planta(510, 31337);
		assertNotNull(a.metro());
		List<int[]> ordem = chunks(a);
		Map<String, String> primeira = new TreeMap<>();
		for (int[] c : ordem) {
			primeira.put(c[0] + "," + c[1], texto(PlanoDoMetro.doChunk(a.metro(), c[0], c[1])));
		}
		// uma instância nova (outro greide, a planta refeita), os chunks embaralhados
		PlantaDaMetropole b = planta(510, 31337);
		List<int[]> embaralhada = new ArrayList<>(ordem);
		Collections.shuffle(embaralhada, new Random(5));
		int colunas = 0;
		for (int[] c : embaralhada) {
			Plano plano = PlanoDoMetro.doChunk(b.metro(), c[0], c[1]);
			assertEquals(primeira.get(c[0] + "," + c[1]), texto(plano), "o chunk " + c[0] + "," + c[1] + " mudou");
			colunas += plano.colunas().size();
			for (Coluna col : plano.colunas()) {
				assertTrue(col.x() >= c[0] && col.x() <= c[0] + 15 && col.z() >= c[1] && col.z() <= c[1] + 15, "coluna fora do chunk");
			}
		}
		System.out.printf("[medida] a ordem dos chunks: %d chunks embaralhados numa instância nova, %d colunas iguais%n", ordem.size(), colunas);
	}

	/**
	 * A divisa dos chunks não muda nada: cada coluna feita pelo próprio chunk é igual (as faixas na mesma ordem, o fundo) à
	 * da cidade inteira feita de uma vez (PlanoDoMetro.doRetangulo, sem divisa nenhuma), e nenhuma coluna da cidade inteira
	 * fica fora dos chunks que o metrô diz tocar (o encosta). Pega o corte errado na borda do chunk, a conta que usa o canto
	 * do chunk no lugar da coluna e o elemento pulado num chunk que ele toca.
	 */
	@Test
	void oPlanoNaoDependeDaDivisaDosChunks() {
		int cidades = 0;
		int chunks = 0;
		int colunas = 0;
		Map<String, Integer> elementos = new TreeMap<>();
		for (int i = 0; i < 5; i++) {
			PlantaDaMetropole p = planta(468 + i * 12, 4100 + i * 101L);
			PlantaDoMetro m = p.metro();
			if (m == null) {
				continue;
			}
			cidades++;
			Povoado c = p.metropole();
			int r = c.raio();
			int x0 = Math.floorDiv(c.x() - r, 16) * 16;
			int z0 = Math.floorDiv(c.z() - r, 16) * 16;
			int x1 = Math.floorDiv(c.x() + r, 16) * 16 + 15;
			int z1 = Math.floorDiv(c.z() + r, 16) * 16 + 15;
			Map<Long, String> inteira = new HashMap<>();
			for (Coluna col : PlanoDoMetro.doRetangulo(m, x0, z0, x1, z1).colunas()) {
				inteira.put(chave(col.x(), col.z()), texto(col));
			}
			int feitas = 0;
			for (int[] ch : chunks(p)) {
				chunks++;
				for (Coluna col : PlanoDoMetro.doChunk(m, ch[0], ch[1]).colunas()) {
					assertEquals(inteira.get(chave(col.x(), col.z())), texto(col),
							"a coluna " + col.x() + "," + col.z() + " do chunk " + ch[0] + "," + ch[1] + " difere da cidade inteira");
					feitas++;
				}
			}
			assertEquals(inteira.size(), feitas, "colunas da cidade inteira que nenhum chunk fez");
			colunas += feitas;
			elementos.merge("acessos", m.acessos().size(), Integer::sum);
			elementos.merge("na praça", (int) m.acessos().stream().filter(Acesso::naPraca).count(), Integer::sum);
			elementos.merge("baldeações", (int) m.estacoes().stream().filter(Estacao::baldeacao).count(), Integer::sum);
			elementos.merge("pontas caídas", (int) m.estacoes().stream().filter(e -> e.pontaCaida() != 0).count(), Integer::sum);
			for (PlantaDoMetro.Desabamento d : m.desabamentos()) {
				elementos.merge(d.tipo().name().toLowerCase(), 1, Integer::sum);
			}
		}
		System.out.printf("[medida] a divisa dos chunks: %d cidades, %d chunks, %d colunas iguais às da cidade inteira de uma vez; %s%n", cidades,
				chunks, colunas, elementos);
		assertTrue(cidades >= 4);
	}

	/**
	 * O que fica solto em cima da escada (o estrago, o teto e o totem caídos) não conta para o pé nem para a cabeça. Nas
	 * colunas da escada, a laje de concreto e a chapa são só as da cobertura (o teto lá em cima, ou caído no patamar).
	 */
	private static final Set<Material> SOLTOS = EnumSet.of(Material.ENTULHO, Material.LAJE_DE_ENTULHO, Material.COBERTURA, Material.CHAPA,
			Material.LAJE_DE_CONCRETO, Material.POSTE, Material.POSTE_CAIDO, Material.PECA_DO_POSTE, Material.PAINEL, Material.PLACA,
			Material.VERGALHAO);

	/**
	 * As juntas em toda parte (07/10/2026): o totem do acesso, de pé, é o cano em pé com o painel em cima; caído, deita NO CHÃO,
	 * para dentro do lote, todo no patamar: o pé arrancado com a chapa da base (o totem não deixa toco), o cano caído e o
	 * painel. Antes, o POSTE deitado na meia altura do bloco, 6 px no ar. Pelo plano das três colunas do totem (a última
	 * faixa de cada y vence), a conferência das juntas: nenhum cano deitado no ar, nenhum cano em pé cortado reto.
	 */
	@Test
	void oTotemCaidoDeitaNoChao() {
		Map<String, Integer> medida = new TreeMap<>();
		for (int i = 0; i < 12; i++) {
			PlantaDaMetropole p = planta(470 + i * 9, 900 + i * 31L);
			PlantaDoMetro m = p.metro();
			if (m == null) {
				continue;
			}
			Colunas cols = new Colunas(m);
			for (Acesso a : m.acessos()) {
				if (a.totem() == PlantaDoMetro.EstadoDoTotem.SEM) {
					continue;
				}
				Linha l = m.linhas().get(a.linha());
				int sig = a.lado();
				int u = a.comprimento() - 1;
				int s = a.s0() + a.sentido() * u;
				ConferenciaDasJuntas g = new ConferenciaDasJuntas();
				for (int k = 0; k <= 3; k++) {
					int lado = sig * (a.ladoDe() + k);
					Coluna c = cols.em(l.x(s, lado), l.z(s, lado));
					if (c == null) {
						// a coluna da parede do lote, sem nada do plano (a do totem caído): o chão da cidade
						g.por(l.x(s, lado), a.chaoEm(u, k), l.z(s, lado), ConferenciaDasJuntas.Tipo.CHAO);
						continue;
					}
					Map<Integer, Faixa> ultima = new TreeMap<>();
					for (Faixa f : c.faixas()) {
						if (f.material() == Material.LIMPAR_ACIMA) {
							ultima.keySet().removeIf(y -> y >= f.y0());
							continue;
						}
						for (int y = f.y0(); y <= f.y1(); y++) {
							ultima.put(y, f);
						}
					}
					// o topo do chão aplainado da coluna (a.chaoEm), onde o plano não põe nada: o chão da cidade
					int gk = a.chaoEm(u, k);
					if (!ultima.containsKey(gk)) {
						g.por(c.x(), gk, c.z(), ConferenciaDasJuntas.Tipo.CHAO);
					}
					for (Map.Entry<Integer, Faixa> e : ultima.entrySet()) {
						Faixa f = e.getValue();
						int y = e.getKey();
						switch (f.material()) {
							case POSTE -> g.por(c.x(), y, c.z(), f.v() == 1 ? ConferenciaDasJuntas.Tipo.POSTE : ConferenciaDasJuntas.Tipo.BRACO,
									JuntasDoPoste.Forma.RETO, f.v() == 0 ? 1 : 0, 0);
							case POSTE_CAIDO -> g.por(c.x(), y, c.z(), ConferenciaDasJuntas.Tipo.CAIDO, JuntasDoPoste.Forma.RETO, f.v() == 0 ? 1 : 0, 0);
							case PECA_DO_POSTE -> g.por(c.x(), y, c.z(), ConferenciaDasJuntas.Tipo.PECA, JuntasDoPoste.Forma.values()[f.v() >> 2], f.v() & 3, 0);
							case PAINEL, PLACA -> g.por(c.x(), y, c.z(), ConferenciaDasJuntas.Tipo.TOPO);
							case CONCRETO, CONCRETO_RACHADO, CALCADA, ENTULHO, ATERRO -> g.por(c.x(), y, c.z(), ConferenciaDasJuntas.Tipo.CHAO);
							case LAJE_DE_CALCADA, BORDA, LAJE_DE_CONCRETO, LAJE_DE_ENTULHO -> {
								if (f.v() != 0) {
									g.por(c.x(), y, c.z(), ConferenciaDasJuntas.Tipo.CHAO);
								}
							}
							default -> {
							}
						}
					}
				}
				assertEquals(List.of(), g.defeitos(), "o totem do acesso " + a.estacao() + " (" + a.totem() + ")");
				int lado = sig * a.ladoDe();
				int x = l.x(s, lado);
				int z = l.z(s, lado);
				if (a.totem() == PlantaDoMetro.EstadoDoTotem.CAIDO) {
					// todo no patamar (gTopo), o pé arrancado na coluna seguinte, com a chapa encostada na coluna onde ele ficava
					int x1 = l.x(s, lado + sig);
					int z1 = l.z(s, lado + sig);
					ConferenciaDasJuntas.Celula pe = g.em(x1, a.topoDaEscada() + 1, z1);
					assertTrue(pe != null && pe.forma() == JuntasDoPoste.Forma.CAIDO_ARRANCADO, "o pé do totem caído: " + pe);
					ConferenciaDasJuntas.Celula ficou = g.em(x, a.chaoEm(u, 0) + 1, z);
					assertTrue(ficou == null || ficou.tipo() != ConferenciaDasJuntas.Tipo.POSTE && ficou.tipo() != ConferenciaDasJuntas.Tipo.PECA,
							"o totem caído deixou o cano em pé: " + ficou);
					medida.merge("caídos" + (a.chaoEm(u, 0) == a.topoDaEscada() ? "" : " (o chão do lote fora do patamar)"), 1, Integer::sum);
				} else {
					medida.merge("de pé", 1, Integer::sum);
				}
				g.contagem().forEach((k, n) -> medida.merge("peça " + k, n, Integer::sum));
			}
		}
		System.out.println("[medida] os totens do metrô pelas juntas: " + medida);
		assertTrue(medida.keySet().stream().anyMatch(k -> k.startsWith("caídos")) && medida.getOrDefault("de pé", 0) > 0, medida.toString());
	}

	/** A última faixa que vale no y (sem as soltas; o LIMPAR_ACIMA vale de y0 para cima), ou null (o chão de fora do plano). */
	private static Faixa faixaEm(Coluna c, int y) {
		Faixa ultima = null;
		for (Faixa f : c.faixas()) {
			if (SOLTOS.contains(f.material())) {
				continue;
			}
			if (f.material() == Material.LIMPAR_ACIMA ? y >= f.y0() : y >= f.y0() && y <= f.y1()) {
				ultima = f;
			}
		}
		return ultima;
	}

	private static boolean passa(Coluna c, int y) {
		Faixa f = faixaEm(c, y);
		return f != null && (f.material() == Material.AR || f.material() == Material.LIMPAR_ACIMA);
	}

	/**
	 * A escada do acesso inteira, de pé em pé: em cada fileira u (do patamar de baixo, u = 2, até o patamar de cima,
	 * uTopo + 1) e em cada coluna da escada (j de 1 a 3), o pé (o primeiro ar de baixo para cima) e 2 de altura em cima dele.
	 * De uma fileira para a seguinte, a subida é de meio bloco no máximo, ou de 1 bloco para cima de uma ESCADA virada para
	 * o sentido da subida (o meio degrau dela); na descida, nunca mais de meio bloco para cima. Pega o patamar do meio 1
	 * bloco alto demais (o ressalto sem escada), o degrau de cima apagado pela limpeza do céu e o patamar de cima fora da
	 * altura do último degrau.
	 */
	@Test
	void aEscadaDoAcessoSobeDegrauADegrau() {
		int acessos = 0;
		int fileiras = 0;
		int degraus = 0;
		int patamares = 0;
		for (int i = 0; i < 8; i++) {
			PlantaDaMetropole p = planta(470 + i * 7, 700 + i * 17L);
			PlantaDoMetro m = p.metro();
			if (m == null) {
				continue;
			}
			Colunas colunas = new Colunas(m);
			for (Acesso a : m.acessos()) {
				Linha l = m.linhas().get(a.linha());
				int f = (int) Math.floor(a.piso());
				int[] us = a.degraus();
				int uTopo = us[us.length - 1];
				int frente = l.norteSul() ? (a.sentido() > 0 ? 2 : 0) : (a.sentido() > 0 ? 1 : 3);
				for (int j = 1; j <= 3; j++) {
					int lado = a.lado() * (a.ladoDe() + j);
					double antes = Double.NaN;
					for (int u = 2; u <= uTopo + 1; u++) {
						int s = a.s0() + a.sentido() * u;
						String onde = "no acesso da estação " + m.estacoes().get(a.estacao()).s() + " (linha " + l.numero() + (a.naPraca() ? ", na praça" : "")
								+ ") em u " + u + ", j " + j;
						Coluna c = colunas.em(l.x(s, lado), l.z(s, lado));
						assertNotNull(c, "sem plano " + onde);
						// o pé: no patamar de baixo, o primeiro ar de baixo para cima; depois, o chão com 2 de ar em cima a até 1 do
						// pé de antes (na praça, a escada passa por cima do salão da estação, que também tem ar)
						int pe = Integer.MIN_VALUE;
						if (u == 2) {
							for (int y = f - 1; y <= a.chaoEm(u, j) + 3 && pe == Integer.MIN_VALUE; y++) {
								pe = passa(c, y) ? y : pe;
							}
						} else {
							int peAntes = (int) Math.ceil(antes - 1e-9);
							for (int y = peAntes - 1; y <= peAntes + 1 && pe == Integer.MIN_VALUE; y++) {
								pe = !passa(c, y - 1) && passa(c, y) && passa(c, y + 1) ? y : pe;
							}
						}
						assertTrue(pe != Integer.MIN_VALUE, "sem pé a até 1 do de antes " + onde + " (" + texto(c) + ")");
						assertTrue(passa(c, pe + 1), "sem 2 de altura em cima do pé " + pe + " " + onde);
						Faixa debaixo = faixaEm(c, pe - 1);
						Material md = debaixo == null ? null : debaixo.material();
						boolean escada = md == Material.ESCADA && (debaixo.v() & 4) == 0 && (debaixo.v() & 3) == frente;
						boolean laje = (md == Material.LAJE_DE_CALCADA || md == Material.LAJE_DE_CONCRETO || md == Material.BORDA) && debaixo.v() == 0;
						double altura = laje ? pe - 0.5 : pe;
						if (u > 2) {
							if (escada) {
								assertTrue(pe - antes <= 1 + 1e-9, "a escada sobe " + (pe - antes) + " de uma vez " + onde);
								degraus++;
							} else {
								assertTrue(altura - antes <= 0.5 + 1e-9, "um ressalto de " + (altura - antes) + " sem escada " + onde + " (pé " + pe + ", em cima de "
										+ md + "; f " + f + ", uTopo " + uTopo + ", chão " + a.chaoEm(u, j) + " e no meio " + a.chaoEm(u, 2) + ", antes "
										+ a.chaoEm(u - 1, j) + ")");
								if (u <= uTopo) {
									patamares++;
								}
							}
							// na descida (da rua para a estação), nunca um degrau para cima: a ESCADA vira o lado alto para cima
							assertTrue(antes - altura <= 0.5 + 1e-9, "na descida, um degrau de " + (antes - altura) + " para cima " + onde + " (pé " + pe
									+ ", chão " + a.chaoEm(u, j) + ", f " + f + ", uTopo " + uTopo + "; " + texto(c) + " | antes: "
									+ texto(colunas.em(l.x(s - a.sentido(), lado), l.z(s - a.sentido(), lado))) + ")");
						}
						antes = altura;
						fileiras++;
					}
				}
				acessos++;
			}
		}
		System.out.printf("[medida] as escadas dos acessos: %d acessos, %d fileiras de pé em pé (%d em degrau, %d nos patamares do meio), nenhum "
				+ "ressalto%n", acessos, fileiras, degraus, patamares);
		assertTrue(acessos > 80);
	}

	@Test
	void naSuperficieSoOsAcessosEOsAfundamentosENenhumPredioCavado() {
		int cidades = 0;
		Map<String, Integer> materiais = new TreeMap<>();
		long blocos = 0;
		long nanos = 0;
		int chunks = 0;
		int abertas = 0;
		long maisNumChunk = 0;
		for (int i = 0; i < 6; i++) {
			PlantaDaMetropole p = planta(470 + i * 9, 500 + i * 13L);
			PlantaDoMetro m = p.metro();
			if (m == null) {
				continue;
			}
			cidades++;
			List<int[]> livres = new ArrayList<>(m.reservas());
			livres.addAll(m.afundamentos());
			for (int[] c : chunks(p)) {
				long t = System.nanoTime();
				Plano plano = PlanoDoMetro.doChunk(m, c[0], c[1]);
				nanos += System.nanoTime() - t;
				chunks++;
				long noChunk = 0;
				for (Coluna col : plano.colunas()) {
					for (Faixa f : col.faixas()) {
						noChunk += f.y1() - f.y0() + 1;
					}
				}
				maisNumChunk = Math.max(maisNumChunk, noChunk);
				for (Coluna col : plano.colunas()) {
					// o chão aplainado; no canto da praça, o calçamento dele (na altura do canto, ⛑ 07/10/2026)
					int superficie = p.rotatoria().chaoDaPraca(col.x(), col.z()) - 1;
					boolean livre = false;
					for (int[] r : livres) {
						livre |= col.x() >= r[0] && col.x() <= r[2] && col.z() >= r[1] && col.z() <= r[3];
					}
					for (Predio pr : p.predios()) {
						// o centro da rotatória (a plataforma da ilha) fica em cima do metrô da praça: a Construcao só enche do chão até o
						// piso, nada é cavado
						if (pr.tipo() != Predio.Tipo.ROTATORIA && pr.contem(col.x(), col.z())) {
							fail("o metrô cava o prédio " + pr + " em " + col.x() + "," + col.z());
						}
					}
					// debaixo do círculo da rotatória (07/10/2026), a escada do acesso passa coberta: nem o céu se abre nem a casca chega
					// no bloco do asfalto, mesmo dentro da reserva
					boolean naRoda = p.rotatoria().naRoda(col.x(), col.z());
					int asfaltoDaRoda = (int) Math.floor(p.rotatoria().altura(col.x(), col.z()));
					for (Faixa f : col.faixas()) {
						blocos += f.y1() - f.y0() + 1;
						materiais.merge(f.material().name(), f.y1() - f.y0() + 1, Integer::sum);
						if (f.material() == Material.LIMPAR_ACIMA || f.material() == Material.AR && f.y1() >= superficie) {
							if (!livre || naRoda) {
								fail("o metrô abre o chão fora dos acessos e dos afundamentos (ou na rotatória) em " + col.x() + "," + col.z() + " (" + f
										+ ")");
							}
							abertas++;
						}
						if (!livre && f.y1() >= superficie) {
							fail("o metrô sobe à superfície em " + col.x() + "," + col.z() + ": " + f + " (chão " + superficie + ")");
						}
						if (naRoda && f.y1() >= asfaltoDaRoda) {
							fail("o metrô sobe no anel da rotatória em " + col.x() + "," + col.z() + ": " + f + " (asfalto " + asfaltoDaRoda + ")");
						}
					}
				}
			}
		}
		System.out.printf("[medida] o plano: %d cidades, %d chunks, %d faixas abertas ao céu, %d blocos (%.0f por chunk, no máximo %d), %.2f ms "
				+ "por chunk; %s%n", cidades, chunks, abertas, blocos, (double) blocos / chunks, maisNumChunk, nanos / 1e6 / chunks, materiais);
		assertTrue(cidades >= 5);
	}

	/**
	 * ⛑ 07/10/2026, a revisão: na linha do centro sem a estação da praça (nenhuma caixa afasta o desabamento), o afundamento
	 * escorregava para o meio da quadra do centro (q/2) e abria o céu na boca da rotatória. As três cidades que o código de
	 * antes errava (achadas numa busca de 6.000 metrópoles com metrô; o buraco nas laterais 2 a 5, a 22-26 do centro: na de
	 * quadra 48 o funil abria 6 faixas no círculo; nas de 49 e 51, só o retângulo encostava nele) e mais 300: nenhum
	 * afundamento encosta no círculo, e o plano dos chunks do círculo das três não sobe ao asfalto dele.
	 */
	@Test
	void oAfundamentoNuncaAbreODaRotatoria() {
		int cidades = 0;
		int afundamentos = 0;
		int colunas = 0;
		List<long[]> casos = new ArrayList<>();
		casos.add(new long[] {504, 2635});
		casos.add(new long[] {482, 1285});
		casos.add(new long[] {479, 1358});
		for (long s = 2000; s < 2300; s++) {
			casos.add(new long[] {465 + (s * 13) % 56, s});
		}
		for (int i = 0; i < casos.size(); i++) {
			PlantaDaMetropole p = planta((int) casos.get(i)[0], casos.get(i)[1]);
			PlantaDoMetro m = p.metro();
			if (m == null) {
				continue;
			}
			cidades++;
			var r = p.rotatoria();
			for (int[] b : m.afundamentos()) {
				afundamentos++;
				assertTrue(!r.encostaNaRoda(b[0], b[1], b[2], b[3]), "o afundamento abre a rotatória em " + b[0] + "," + b[1] + " a " + b[2] + ","
						+ b[3] + " (raio " + casos.get(i)[0] + ", semente " + casos.get(i)[1] + ")");
			}
			if (i >= 3) {
				continue;
			}
			// as três cidades de antes: o plano dos chunks do círculo, coluna a coluna
			int raio = r.calcada() + 1;
			for (int cx = Math.floorDiv(r.cx() - raio, 16); cx <= Math.floorDiv(r.cx() + raio, 16); cx++) {
				for (int cz = Math.floorDiv(r.cz() - raio, 16); cz <= Math.floorDiv(r.cz() + raio, 16); cz++) {
					for (Coluna col : PlanoDoMetro.doChunk(m, cx * 16, cz * 16).colunas()) {
						if (!r.naRoda(col.x(), col.z())) {
							continue;
						}
						int asfalto = (int) Math.floor(r.altura(col.x(), col.z()));
						for (Faixa f : col.faixas()) {
							assertTrue(f.y1() < asfalto, "o metrô sobe no círculo da rotatória em " + col.x() + "," + col.z() + ": " + f);
						}
						colunas++;
					}
				}
			}
		}
		System.out.printf("[medida] o afundamento e a rotatória: %d cidades com metrô, %d afundamentos, nenhum no círculo; %d colunas do "
				+ "círculo das três cidades de antes, nenhuma aberta%n", cidades, afundamentos, colunas);
		assertTrue(cidades > 100 && colunas > 0);
	}

	@Test
	void aPassagemDoAcessoChegaNaPlataformaOuNoMezanino() {
		int conferidos = 0;
		for (int i = 0; i < 6; i++) {
			PlantaDaMetropole p = planta(480 + i * 7, 900 + i * 11L);
			PlantaDoMetro m = p.metro();
			if (m == null) {
				continue;
			}
			for (Acesso a : m.acessos()) {
				Linha l = m.linhas().get(a.linha());
				Estacao e = m.estacoes().get(a.estacao());
				if (a.entulhado() || e.pontaCaida() != 0) {
					continue;   // a escada entulhada e a ponta da estação que caiu fecham a passagem de propósito
				}
				int f = (int) Math.floor(a.piso());
				// as colunas de baixo do acesso (o patamar e, na avenida, a passagem pela parede) e a de dentro da estação têm ar
				// do piso até 2 acima; o degrau de cima fica no chão
				// a coluna 7 é a plataforma da rasa e o mezanino da funda
				int dentro = 7;
				for (int u = 0; u <= 2; u++) {
					int s = a.s0() + a.sentido() * u;
					for (int lado : a.naPraca() ? new int[] {a.ladoDe() + 2} : new int[] {dentro, 8, 9, 11}) {
						// a 2R (30/10/2026): a célula com o portão sanfonado, a catraca da rasa ou a máquina do patamar (o MetroDa2RTest confere
						// que a catraca deixa passar, que o portão nunca fecha a última entrada e que a escada tem sempre uma coluna livre)
						if (PlanoDoMetro.ocupadaNoAcesso2R(m, a, u, lado - a.ladoDe())) {
							continue;
						}
						// o trilho de cima do portão sanfonado (a linha 2) no piso inteiro fica em f + 2: quem passa (1,8 de altura, de pé em f) cabe
						// debaixo dele; no piso de laje, o trilho fica em f + 3
						int[] pt = lado - a.ladoDe() == 0 ? PlanoDoMetro.portaoDoAcesso(m, a) : null;
						boolean trilho = pt != null && a.piso() - f < 0.5 - 1e-9 && PlanoDoMetro.celulaDoPortao(pt[0], pt[2] == 1 ? 2 - u : u, 2);
						int x = l.x(s, lado * a.lado());
						int z = l.z(s, lado * a.lado());
						Plano plano = PlanoDoMetro.doChunk(m, Math.floorDiv(x, 16) * 16, Math.floorDiv(z, 16) * 16);
						boolean ar = false;
						for (Coluna c : plano.colunas()) {
							if (c.x() == x && c.z() == z) {
								ar = arEntre(c, f + 1, trilho ? f + 1 : f + 2);
							}
						}
						assertTrue(ar, "sem passagem no acesso da estação " + e.s() + " (linha " + l.numero() + ") em u " + u + ", lado " + lado);
						conferidos++;
					}
				}
			}
		}
		System.out.printf("[medida] as passagens dos acessos: %d colunas conferidas, todas com ar do piso até 2 acima%n", conferidos);
		assertTrue(conferidos > 100);
	}

	/** Na coluna, depois de todas as faixas, de y0 a y1 fica ar? */
	private static boolean arEntre(Coluna c, int y0, int y1) {
		for (int y = y0; y <= y1; y++) {
			Material ultimo = null;
			for (Faixa f : c.faixas()) {
				if (y >= f.y0() && y <= f.y1()) {
					ultimo = f.material();
				}
			}
			if (ultimo != Material.AR) {
				return false;
			}
		}
		return true;
	}

	/**
	 * A VIA CONTÍNUA do metrô (o ajuste do dono de 07/10/2026): ao longo de cada via (o eixo a ±2 na rasa, ±4 na funda), o
	 * bloco dono de cada fileira (o TRILHO, ou o para-choque nas pontas), lido no plano como o ObrasDoMetro o escreve (a
	 * linha da faixa e a ALTURA dela), acaba na altura em que o da fileira seguinte começa (0 px, também na divisa dos blocos);
	 * a rampa cabe no bloco (até 2 px por fileira: 1 em 8), a estação é plana, as pontas são planas (o para-choque) e a subida
	 * nunca passa de 1 em 8. Também a lombada mais curta do greide linear do metrô, medida.
	 */
	@Test
	void aViaDoMetroNaoTemDegrau() {
		int emendas = 0, divisas = 0, cidades = 0, rampas = 0, pontas = 0, semDono = 0, noLastro = 0, lastroNaRampa = 0;
		double menorLombada = Double.POSITIVE_INFINITY;
		for (long semente : new long[] {31337, 4242, 77}) {
			PlantaDaMetropole p = planta(600, semente);
			PlantaDoMetro m = p.metro();
			if (m == null) {
				continue;
			}
			cidades++;
			Colunas cols = new Colunas(m);
			for (Linha l : m.linhas()) {
				int eixo = l.classe() == PlantaDoMetro.Classe.RASA ? 2 : 4;
				for (int lado : new int[] {-eixo, eixo}) {
					Integer saidaAntes = null;
					boolean lastroAntes = false;
					for (int s = l.de(); s <= l.ate(); s++) {
						Coluna c = cols.em(l.x(s, lado), l.z(s, lado));
						assertNotNull(c, "sem a coluna da via em " + s);
						int[] borda = bordasDoDono(c, l.norteSul());
						// o lastro contínuo (08/10/2026): o pedaço arrancado só com o lastro guarda o dono (antes, as camadas, sem dono)
						PlantaDoMetro.Arrancado ar = m.arrancadoEm(l.numero(), s);
						boolean lastro = ar != null && ar.soLastro() && s != l.de() && s != l.ate();
						if (borda == null) {
							semDono++;
							saidaAntes = null;
							continue;
						}
						if (lastro) {
							assertEquals(PlanoDoMetro.SO_LASTRO, estadoDoDono(c, l.norteSul()), "o arrancado só com o lastro sem o estado so_lastro em " + s);
							lastroNaRampa += borda[0] != borda[1] ? 1 : 0;
						}
						if (saidaAntes != null && (lastro || lastroAntes)) {
							noLastro++;
						}
						lastroAntes = lastro;
						assertEquals(16 * GeometriaDoTrilho.linhaDoDono(Math.min(borda[0], borda[1])) + GeometriaDoTrilho.nivelDoDono(Math.min(borda[0], borda[1])),
								Math.min(borda[0], borda[1]));
						if (s == l.de() || s == l.ate()) {
							assertEquals(borda[0], borda[1], "a ponta do metrô não é plana");
							pontas++;
						}
						rampas += borda[0] != borda[1] ? 1 : 0;
						if (saidaAntes != null) {
							assertEquals((int) saidaAntes, borda[0], "um degrau no trilho do metrô entre as fileiras " + (s - 1) + " e " + s);
							divisas += Math.floorDiv(saidaAntes - 2, 16) != Math.floorDiv(borda[1] - 2, 16) ? 1 : 0;
							emendas++;
						}
						saidaAntes = borda[1];
					}
				}
				// o greide da linha: a subida e a lombada mais curta (as bordas em px, fileira a fileira)
				int n = l.ate() - l.de() + 2;
				double[] ss = new double[n];
				double[] hs = new double[n];
				for (int k = 0; k < n; k++) {
					ss[k] = k;
					hs[k] = k == 0 ? l.bordaAntes(l.de()) : l.bordaDepois(l.de() + k - 1);
					if (k > 0) {
						assertTrue(Math.abs(hs[k] - hs[k - 1]) <= 2, "a subida do metrô passa de 1 em 8 na fileira " + (l.de() + k - 1));
					}
				}
				menorLombada = Math.min(menorLombada, FioEsticado.menorTrechoEntreViradas(FioEsticado.viradas(ss, hs, 0.5)));
				for (PlantaDoMetro.Estacao e : m.estacoes()) {
					if (e.linha() == l.numero()) {
						// as bordas de dentro da caixa (entre as fileiras dela): a de fora fica no meio, com a fileira vizinha
						for (int s = e.s() - PlantaDoMetro.MEIA_CAIXA; s < e.s() + PlantaDoMetro.MEIA_CAIXA; s++) {
							assertEquals(e.topo(), l.bordaDepois(s), "a estação não é plana na fileira " + s);
						}
					}
				}
			}
		}
		System.out.printf(java.util.Locale.ROOT, "[medida] a via contínua do metrô: %d cidades, %d emendas de fileira a fileira (%d na divisa dos blocos, %d "
				+ "tocando o arrancado só com o lastro, %d donos dele na rampa), %d donos na rampa, %d pontas planas, %d fileiras da via sem dono; a lombada "
				+ "mais curta do greide, %.0f fileiras%n", cidades, emendas, divisas, noLastro, lastroNaRampa, rampas, pontas, semDono, menorLombada);
		assertTrue(cidades >= 2 && emendas > 1000 && rampas > 50 && pontas >= 4, cidades + " " + emendas + " " + rampas + " " + pontas);
		// o lastro contínuo: toda fileira da via tem o dono, também o arrancado só com o lastro (antes, sem dono e com o degrau)
		assertEquals(0, semDono, "fileiras da via sem o bloco dono");
		assertTrue(noLastro > 20, "só " + noLastro + " emendas no arrancado só com o lastro");
	}

	/** Os 4 cantos (px absolutos, a ordem do CantosDoLastro) do lastro inclinado da coluna perto da linha da via, ou null. */
	private static int[] inclinado(Coluna c, int linha) {
		for (Faixa f : c.faixas()) {
			if (f.material() == Material.LASTRO_INCLINADO && f.y0() >= linha - 3 && f.y1() <= linha + 2) {
				int[] k = CantosDoLastro.noBloco(PlanoDoMetro.nivelDoInclinado(f.v()), PlanoDoMetro.cantosDoInclinado(f.v()));
				return new int[] {16 * f.y0() + k[0], 16 * f.y0() + k[1], 16 * f.y0() + k[2], 16 * f.y0() + k[3]};
			}
		}
		return null;
	}

	/**
	 * A BEIRA DO METRÔ (08/10/2026, a beira da via: as fotos do teste_m4n mostravam, no metrô, a coluna do meio da rasa com uma
	 * marca escura a cada fileira da rampa, tr_metro_so_lastro.png): toda coluna de lastro de fora do dono (as vizinhas da
	 * coroa, a coluna do meio da rasa e a de dentro do tubo da funda) leva o lastro inclinado, e os cantos da borda que duas
	 * fileiras vizinhas dividem são os mesmos (0 px, também na divisa dos blocos); com as camadas de antes (a vizinha 1 ou 2 px
	 * abaixo da borda mais baixa da fileira, de 2 em 2 px: a conta de antes, GeometriaDoTrilho.topoDaVizinha), o degrau de 2 px
	 * a cada fileira da rampa.
	 */
	@Test
	void aBeiraDoMetroNaoTemDegrau() {
		int emendas = 0, divisas = 0, naRampa = 0, colunas = 0, degrausAntes = 0, maiorAntes = 0;
		for (long semente : new long[] {31337, 4242, 77}) {
			PlantaDaMetropole p = planta(600, semente);
			PlantaDoMetro m = p.metro();
			if (m == null) {
				continue;
			}
			Colunas cols = new Colunas(m);
			for (Linha l : m.linhas()) {
				for (int lado = -8; lado <= 8; lado++) {
					int[] antes = null;
					int antesVelho = Integer.MIN_VALUE;
					for (int s = l.de(); s <= l.ate(); s++) {
						int menor = Math.min(l.bordaAntes(s), l.bordaDepois(s));
						Coluna c = cols.em(l.x(s, lado), l.z(s, lado));
						int[] k = c == null ? null : inclinado(c, GeometriaDoTrilho.linhaDoDono(menor));
						if (k == null) {
							antes = null;
							antesVelho = Integer.MIN_VALUE;
							continue;
						}
						colunas++;
						int velho = GeometriaDoTrilho.topoDaVizinha(menor);
						if (antes != null) {
							// a borda dividida: os cantos da frente da fileira de trás e os de trás desta
							int[] tras = l.norteSul() ? new int[] {antes[3], antes[2]} : new int[] {antes[1], antes[2]};
							int[] aqui = l.norteSul() ? new int[] {k[0], k[1]} : new int[] {k[0], k[3]};
							assertArrayEquals(tras, aqui, "um degrau na beira do metrô entre as fileiras " + (s - 1) + " e " + s + " (lado " + lado + ")");
							emendas++;
							divisas += CantosDoLastro.linha(Math.min(Math.min(antes[0], antes[1]), Math.min(antes[2], antes[3])))
									!= CantosDoLastro.linha(Math.min(Math.min(k[0], k[1]), Math.min(k[2], k[3]))) ? 1 : 0;
							naRampa += l.bordaAntes(s) != l.bordaDepois(s) ? 1 : 0;
							degrausAntes += velho != antesVelho ? 1 : 0;
							maiorAntes = Math.max(maiorAntes, Math.abs(velho - antesVelho));
						}
						antes = k;
						antesVelho = velho;
					}
				}
			}
		}
		System.out.printf(java.util.Locale.ROOT, "[medida] a beira do metrô: %d colunas de lastro inclinado, %d emendas de fileira a fileira (%d na rampa, %d na "
				+ "divisa dos blocos), 0 degraus; com as camadas de antes, %d degraus, o maior %d px%n", colunas, emendas, naRampa, divisas, degrausAntes,
				maiorAntes);
		assertTrue(emendas > 1000 && naRampa > 100 && divisas > 5, emendas + " " + naRampa + " " + divisas);
		assertTrue(degrausAntes > 100 && maiorAntes >= 2, "as camadas de antes não tinham degrau: o teste não separa nada");
	}

	/** O estado (PlanoDoMetro.TRILHO_INTEIRO, SO_DORMENTES, SO_LASTRO) do TRILHO da via de rumo 'norteSul' na coluna, ou −1. */
	private static int estadoDoDono(Coluna c, boolean norteSul) {
		for (Faixa f : c.faixas()) {
			if (f.material() == Material.TRILHO && PlanoDoMetro.rumoZDoTrilho(f.v()) == norteSul) {
				return PlanoDoMetro.estadoDoTrilho(f.v());
			}
		}
		return -1;
	}

	/**
	 * A coluna de lastro do lado de dentro de cada via da funda (|l| = 2, entre a parede do meio e a vizinha da coroa) fica
	 * na altura das vizinhas, nunca no plano da laje do dono nem acima dela: a laje passa 0,5 px para dentro dessa coluna
	 * (MEIA_LAJE = 24,5 px do eixo), e o topo antigo (o meio da fileira, de 2 em 2 px) ficava até 2 px acima da laje no começo
	 * de cada fileira da rampa (o serrilhado ao lado da via lisa) e no plano dela nos trechos planos (as faces brigavam) (⛑
	 * 07/10/2026, a revisão da via contínua). Desde a beira da via (08/10/2026), o lastro inclinado: os cantos de cada borda da
	 * fileira 2 px abaixo dela (PlanoDaFerrovia.canto), o mesmo plano da laje (antes, as camadas 1 ou 2 px abaixo da borda mais
	 * baixa, GeometriaDoTrilho.topoDaVizinha). Só o túnel: na estação, a coluna 2 é a borda da plataforma.
	 */
	@Test
	void aColunaDeDentroDoTuboFicaAbaixoDaLaje() {
		int conferidas = 0, naRampa = 0;
		for (long semente : new long[] {31337, 4242, 77}) {
			PlantaDaMetropole p = planta(600, semente);
			PlantaDoMetro m = p.metro();
			if (m == null) {
				continue;
			}
			Colunas cols = new Colunas(m);
			for (Linha l : m.linhas()) {
				if (l.classe() != PlantaDoMetro.Classe.FUNDA) {
					continue;
				}
				for (int s = l.de(); s <= l.ate(); s++) {
					if (m.estacaoEm(l.numero(), s) != null) {
						continue;
					}
					int menor = Math.min(l.bordaAntes(s), l.bordaDepois(s));
					int linha = GeometriaDoTrilho.linhaDoDono(menor);
					for (int lado : new int[] {-2, 2}) {
						Coluna c = cols.em(l.x(s, lado), l.z(s, lado));
						assertNotNull(c, "sem a coluna de dentro em " + s);
						// o lastro inclinado na coluna, perto do dono (a outra linha, num cruzamento, fica longe: uma debaixo da outra)
						int[] k = inclinado(c, linha);
						assertTrue(k != null, "sem o lastro inclinado na coluna de dentro em " + s);
						int antes = PlanoDaFerrovia.canto(PlanoDaFerrovia.Faixa.COROA, l.bordaAntes(s)), depois = PlanoDaFerrovia.canto(PlanoDaFerrovia.Faixa.COROA,
								l.bordaDepois(s));
						assertArrayEquals(l.norteSul() ? new int[] {antes, antes, depois, depois} : new int[] {antes, depois, depois, antes}, k,
								"a coluna de dentro em " + s + " fora da altura das vizinhas");
						for (int i = 0; i < 4; i++) {
							assertTrue(k[i] < Math.max(l.bordaAntes(s), l.bordaDepois(s)) && k[i] <= menor + 2 - PlanoDaFerrovia.VIZINHA_ABAIXO,
									"a coluna de dentro em " + s + " (" + k[i] + " px) não fica abaixo da laje (" + menor + " px)");
						}
						conferidas++;
						naRampa += l.bordaAntes(s) != l.bordaDepois(s) ? 1 : 0;
					}
				}
			}
		}
		System.out.printf(java.util.Locale.ROOT, "[medida] a coluna de dentro do tubo da funda: %d conferidas (%d na rampa), todas abaixo da laje%n", conferidas,
				naRampa);
		assertTrue(conferidas > 500 && naRampa > 50, conferidas + " " + naRampa);
	}

	/**
	 * As bordas {entrada, saída} (px do mundo) do bloco dono da via de rumo 'norteSul' na coluna (o TRILHO ou o PARA_CHOQUE: a
	 * coluna onde duas linhas se cruzam tem os dois, um debaixo do outro), ou null sem ele.
	 */
	private static int[] bordasDoDono(Coluna c, boolean norteSul) {
		for (Faixa f : c.faixas()) {
			boolean rumoZ = f.material() == Material.TRILHO ? PlanoDoMetro.rumoZDoTrilho(f.v()) : f.material() == Material.PARA_CHOQUE && (f.v() & 7) % 4 == 2;
			if (rumoZ != norteSul) {
				continue;
			}
			if (f.material() == Material.TRILHO) {
				int a = PlanoDoMetro.alturaDoTrilho(f.v());
				int nivel = GeometriaDoTrilho.nivelDaAltura(false, a), rampa = GeometriaDoTrilho.rampaDaAltura(false, a);
				int base = 16 * f.y0() + nivel;
				return new int[] {base + Math.max(0, -rampa), base + Math.max(0, rampa)};
			}
			if (f.material() == Material.PARA_CHOQUE) {
				int t = 16 * f.y0() + GeometriaDoTrilho.nivelDoParaChoque(f.v() >> 3 & 7);
				return new int[] {t, t};
			}
		}
		return null;
	}
}
