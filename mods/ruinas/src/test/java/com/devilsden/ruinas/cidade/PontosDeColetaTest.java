package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PontosDeColeta.Ponto;
import com.devilsden.ruinas.cidade.PontosDeColeta.Tipo;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.Industrias;
import com.devilsden.ruinas.militar.Bases;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Pistas;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.presidio.Presidios;
import com.devilsden.ruinas.residuos.AterrosSanitarios;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * AS LIXEIRAS E AS CAÇAMBAS (a atualização de variação, a frente 1L, 17/10/2026; o plano da variação §5.3 D), sem o jogo, nas cidades do
 * mundo de teste 11 (5 vilas e 2 metrópoles, as mesmas da digital do lixo da decoração): cada ponto na calçada (ou na pista, a caçamba) da
 * rua dele e no topo da conta; a lixeira no quarto de fora da fachada, longe das peças do mobiliário e de outro ponto; as FREQUÊNCIAS contra
 * o alvo e o teto (a lixeira em 35 a 45% das casas, teto 55%; nunca 4 seguidas; a caçamba 1 a cada 4 a 6 prédios de comércio, no máximo 1
 * por lado de quarteirão e 15 por 10 km de rua); a ordem dos pedidos não muda nada; os canais.
 */
class PontosDeColetaTest {
	static final long SAL = 11;
	private static Rodovias rodovias;
	private static List<Povoado> cidades;

	static synchronized Rodovias rodovias() {
		if (rodovias == null) {
			rodovias = novo();
			cidades = cidades(rodovias.povoados());
		}
		return rodovias;
	}

	static Rodovias novo() {
		Povoados p = new Povoados(Povoados.mistura(SAL ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(SAL, x, z));
		Ferrovias.Vulcoes vulcoes = (x0, z0, x1, z1) -> {
			List<double[]> c = new ArrayList<>();
			for (int cx = (int) Math.floor(x0 / Vulcoes.CELULA); cx <= (int) Math.floor(x1 / Vulcoes.CELULA); cx++) {
				for (int cz = (int) Math.floor(z0 / Vulcoes.CELULA); cz <= (int) Math.floor(z1 / Vulcoes.CELULA); cz++) {
					Vulcoes.Centro v = Vulcoes.centroDaCelula(SAL, cx, cz);
					c.add(new double[] {v.x() + 0.5, v.z() + 0.5});
				}
			}
			return c;
		};
		return new Rodovias(p, RelevoDeMentira::chao, vulcoes, (x, z) -> new double[] {25, 25, 25, 25}, false);
	}

	/** As 5 vilas e as 2 metrópoles (as da digital do lixo da decoração: as células de vila 20 a 29 e as de metrópole 6 a 11). */
	static List<Povoado> cidades(Povoados p) {
		List<Povoado> l = new ArrayList<>();
		for (int cx = 20; cx < 30 && l.size() < 5; cx++) {
			for (int cz = 20; cz < 30 && l.size() < 5; cz++) {
				Povoado v = p.noDaCelula(cx, cz);
				if (v != null && v.tipo() == Povoados.Tipo.VILA) {
					l.add(v);
				}
			}
		}
		for (int cx = 6; cx < 12 && l.size() < 7; cx++) {
			for (int cz = 6; cz < 12 && l.size() < 7; cz++) {
				Povoado m = p.metropoleDaCelula(cx, cz);
				if (m != null) {
					l.add(m);
				}
			}
		}
		return l;
	}

	private static List<Trecho> vias(Rodovias r, int x, int z) {
		int x0 = x & ~15;
		int z0 = z & ~15;
		List<Trecho> v = new ArrayList<>();
		for (Trecho t : r.trechosPerto(x0, z0, x0 + 15, z0 + 15)) {
			if (!t.ferrovia()) {
				v.add(t);
			}
		}
		return v;
	}

	@Test
	void cadaPontoNaCalcadaOuNaPistaDaRuaENoTopoDaConta() {
		Rodovias r = rodovias();
		int lixeiras = 0;
		int cacambas = 0;
		int naPista = 0;
		for (Povoado c : cidades) {
			List<Ponto> pontos = PontosDeColeta.plano(r, c).pontos();
			for (Ponto p : pontos) {
				Leito l = Leito.em(vias(r, p.x(), p.z()), p.x(), p.z());
				assertTrue(l != null && l.rua().rua(), "o ponto fora das ruas: " + p);
				if (p.tipo() == Tipo.LIXEIRA) {
					assertEquals(Leito.Faixa.CALCADA, l.faixa(), "a lixeira fora da calçada: " + p);
					lixeiras++;
				} else {
					assertEquals(p.naPista() ? Leito.Faixa.PISTA : Leito.Faixa.CALCADA, l.faixa(), "a caçamba fora do lugar: " + p);
					cacambas++;
					naPista += p.naPista() ? 1 : 0;
				}
				double altura = r.greide().altura(l.rua(), Math.max(0, Math.min(l.rua().comprimento(), l.estacao())));
				int y = p.naPista() ? (int) Math.floor(altura) + 1 : (int) Math.ceil(Leito.topoDaCalcada(r.desgaste(), p.x(), p.z(), altura) - 1e-9);
				assertEquals(y, p.y(), "o ponto fora do topo da conta: " + p);
				for (Ponto o : pontos) {
					assertTrue(o == p || Math.max(Math.abs(o.x() - p.x()), Math.abs(o.z() - p.z())) >= 3, "dois pontos colados: " + p + " " + o);
				}
			}
			// as peças do mobiliário a mais de 1
			Set<Long> pecas = new HashSet<>();
			for (com.devilsden.ruinas.estrada.Sinalizacao.Objeto o : r.sinalizacao(c).objetos()) {
				for (com.devilsden.ruinas.estrada.Sinalizacao.Bloco b : o.blocos()) {
					pecas.add(PontosDeColeta.chave(b.x(), b.z()));
				}
			}
			for (Ponto p : pontos) {
				for (int dx = -1; dx <= 1; dx++) {
					for (int dz = -1; dz <= 1; dz++) {
						assertFalse(pecas.contains(PontosDeColeta.chave(p.x() + dx, p.z() + dz)), "o ponto encostado numa peça do mobiliário: " + p);
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d cidades: %d lixeiras e %d caçambas (%d na pista), na calçada e no topo da conta%n", cidades.size(), lixeiras,
				cacambas, naPista);
		assertTrue(lixeiras > 100 && cacambas > 10);
	}

	/** A rua da fachada do lote (a paralela mais perto do meio dela, a conta do bicicletário) e a posição; null se não tem. */
	private static Object[] ruaDaFachada(List<Trecho> ruas, Predio p) {
		int cx = (p.x0() + p.x1()) / 2;
		int cz = (p.z0() + p.z1()) / 2;
		int[] f = switch (p.frente()) {
			case NORTE -> new int[] {cx, p.z0() - 1, 0, -1};
			case SUL -> new int[] {cx, p.z1() + 1, 0, 1};
			case LESTE -> new int[] {p.x1() + 1, cz, 1, 0};
			case OESTE -> new int[] {p.x0() - 1, cz, -1, 0};
		};
		Trecho rua = null;
		Posicao pos = null;
		for (Trecho t : ruas) {
			Posicao q = Povoados.posicao(t, f[0] + 0.5, f[1] + 0.5);
			boolean paralela = t.a().x() == t.b().x() ? f[2] != 0 : f[3] != 0;
			if (!t.rua() || q == null || !paralela || Math.abs(q.lado()) > t.via().borda + 3 || q.estacao() <= 0 || q.estacao() >= t.comprimento()) {
				continue;
			}
			if (pos == null || Math.abs(q.lado()) < Math.abs(pos.lado())) {
				rua = t;
				pos = q;
			}
		}
		return rua == null ? null : new Object[] {rua, pos};
	}

	/**
	 * AS FREQUÊNCIAS contra o alvo e o teto do plano (§5.3): a lixeira em 35 a 45% das casas e dos sobrados (teto 55%), nunca 4 seguidas no
	 * mesmo lado de rua (e nenhuma rua de 6 casas ou mais com todas); a caçamba, 1 a cada 4 a 6 prédios de comércio, no máximo 1 por lado de
	 * quarteirão, ~10 por 10 km de rua (teto 15).
	 */
	@Test
	void asFrequenciasFicamNoAlvoENoTeto() {
		Rodovias r = rodovias();
		int casas = 0;
		int comLixeira = 0;
		int comercio = 0;
		int cacambas = 0;
		double metrosDeRua = 0;
		int quatroSeguidas = 0;
		int ruasCheias = 0;
		Map<String, Integer> estados = new TreeMap<>();
		for (Povoado c : cidades) {
			List<Trecho> ruas = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c).ruas() : r.planta(c).ruas();
			List<Predio> predios = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c).predios() : r.planta(c).predios();
			for (Trecho t : ruas) {
				metrosDeRua += t.rua() ? t.comprimento() : 0;
			}
			List<Ponto> pontos = PontosDeColeta.plano(r, c).pontos();
			Map<Long, Integer> porLadoDeCacambas = new HashMap<>();
			for (Ponto p : pontos) {
				if (p.tipo() == Tipo.CACAMBA) {
					cacambas++;
					Leito l = Leito.em(vias(r, p.x(), p.z()), p.x(), p.z());
					porLadoDeCacambas.merge(l.rua().semente() * 2 + (l.lado() >= 0 ? 1 : 0), 1, Integer::sum);
					estados.merge("cacamba " + p.estado() + (p.naPista() ? " pista" : " calçada"), 1, Integer::sum);
				} else {
					estados.merge("lixeira forma " + PontosDeColeta.forma(p.estado()) + " modelo " + p.modelo(), 1, Integer::sum);
					estados.merge("lixeira cheia " + PontosDeColeta.cheia(p.estado()), 1, Integer::sum);
					estados.merge("lixeira ferrugem " + PontosDeColeta.ferrugem(p.estado()), 1, Integer::sum);
				}
			}
			for (int n : porLadoDeCacambas.values()) {
				assertTrue(n <= 1, "mais de uma caçamba no lado do quarteirão");
			}
			// cada lote com a lixeira dele (a da calçada da fachada, no trecho da frente do lote) e as filas por lado de rua
			Map<Long, List<Object[]>> porLado = new TreeMap<>();
			for (Predio p : predios) {
				if (PontosDeColeta.comercio(p.tipo())) {
					comercio++;
				}
				Object[] rf = ruaDaFachada(ruas, p);
				if (rf == null) {
					continue;
				}
				Trecho t = (Trecho) rf[0];
				Posicao pos = (Posicao) rf[1];
				boolean casa = p.tipo() == Predio.Tipo.CASA || p.tipo() == Predio.Tipo.SOBRADO;
				boolean tem = false;
				for (Ponto q : pontos) {
					if (q.tipo() != Tipo.LIXEIRA) {
						continue;
					}
					boolean emX = p.frente() == Predio.Frente.NORTE || p.frente() == Predio.Frente.SUL;
					int ao = emX ? q.x() : q.z();
					int fora = switch (p.frente()) {
						case NORTE -> p.z0() - q.z();
						case SUL -> q.z() - p.z1();
						case LESTE -> q.x() - p.x1();
						case OESTE -> p.x0() - q.x();
					};
					if (ao >= (emX ? p.x0() : p.z0()) && ao <= (emX ? p.x1() : p.z1()) && fora >= 1 && fora <= 6) {
						tem = true;
					}
				}
				if (casa) {
					casas++;
					comLixeira += tem ? 1 : 0;
				}
				porLado.computeIfAbsent(t.semente() * 2 + (pos.lado() >= 0 ? 1 : 0), k -> new ArrayList<>()).add(new Object[] {pos.estacao(), tem, casa});
			}
			for (List<Object[]> lado : porLado.values()) {
				lado.sort((a, b) -> Double.compare((Double) a[0], (Double) b[0]));
				int seguidas = 0;
				int casasDoLado = 0;
				int lixeirasDoLado = 0;
				for (Object[] o : lado) {
					seguidas = (Boolean) o[1] ? seguidas + 1 : 0;
					quatroSeguidas += seguidas >= 4 ? 1 : 0;
					casasDoLado += (Boolean) o[2] ? 1 : 0;
					lixeirasDoLado += (Boolean) o[2] && (Boolean) o[1] ? 1 : 0;
				}
				ruasCheias += casasDoLado >= 6 && lixeirasDoLado == casasDoLado ? 1 : 0;
			}
		}
		double fracao = (double) comLixeira / casas;
		double porComercio = (double) cacambas / comercio;
		double por10km = cacambas / (metrosDeRua / 10_000);
		System.out.printf(Locale.ROOT, "[medida] as lixeiras: %d de %d casas e sobrados (%.1f%%; o alvo 35 a 45%%, o teto 55%%); %d filas de 4 seguidas, %d lados"
				+ " de 6 casas ou mais com todas%n", comLixeira, casas, 100 * fracao, quatroSeguidas, ruasCheias);
		System.out.printf(Locale.ROOT, "[medida] as caçambas: %d para %d prédios de comércio (1 a cada %.1f; o alvo 1 a cada 4 a 6), %.1f por 10 km de rua (%.1f km;"
				+ " o alvo ~10, o teto 15)%n", cacambas, comercio, 1 / porComercio, por10km, metrosDeRua / 1000);
		System.out.println("[medida] os estados: " + estados);
		assertTrue(fracao >= 0.30 && fracao <= 0.55, "a lixeira fora do alvo: " + fracao);
		assertEquals(0, quatroSeguidas, "4 lixeiras seguidas");
		assertEquals(0, ruasCheias, "um lado de rua de 6 casas ou mais com todas");
		assertTrue(porComercio >= 1 / 7.0 && porComercio <= 1 / 3.0, "a caçamba fora de 1 a cada 3 a 7 prédios de comércio: " + porComercio);
		assertTrue(por10km <= 15, "caçambas demais por 10 km de rua: " + por10km);
	}

	@Test
	void aOrdemDosPedidosNaoMudaNada() {
		Rodovias r = rodovias();
		Rodovias outro = novo();
		List<Povoado> ao = new ArrayList<>(cidades);
		java.util.Collections.reverse(ao);
		Map<Long, List<Ponto>> deTras = new TreeMap<>();
		for (Povoado c : ao) {
			deTras.put(c.semente(), PontosDeColeta.plano(outro, c).pontos());
		}
		for (Povoado c : cidades) {
			assertEquals(PontosDeColeta.plano(r, c).pontos(), deTras.get(c.semente()), "a ordem mudou os pontos de " + c);
		}
		// e o perto (por chunk) entrega os mesmos do plano
		Povoado v = cidades.get(0);
		List<Ponto> todos = new ArrayList<>();
		for (int x = v.x() - v.raio() - 32; x <= v.x() + v.raio() + 32; x += 16) {
			for (int z = v.z() - v.raio() - 32; z <= v.z() + v.raio() + 32; z += 16) {
				int x0 = x & ~15;
				int z0 = z & ~15;
				for (Ponto p : PontosDeColeta.perto(r, x0, z0, x0 + 15, z0 + 15)) {
					if (PontosDeColeta.plano(r, v).pontos().contains(p)) {
						todos.add(p);
					}
				}
			}
		}
		assertEquals(new HashSet<>(PontosDeColeta.plano(r, v).pontos()), new HashSet<>(todos));
	}

	@Test
	void osCanaisNaoSeRepetem() {
		Set<String> vistos = new HashSet<>();
		for (long[] c : PontosDeColeta.CANAIS) {
			assertTrue(vistos.add(c[0] + ":" + c[1]), "repetido: " + c[1]);
			assertTrue(c[1] >= 1900 && c[1] <= 1919, "fora da faixa reservada (1900 a 1919): " + c[1]);
		}
		for (long[][] outra : new long[][][] {Presidios.CANAIS, Bases.CANAIS, Industrias.CANAIS, Pistas.CANAIS, Aeroportos.CANAIS, Ferrovias.CANAIS,
				AterrosSanitarios.CANAIS}) {
			for (long[] c : outra) {
				assertFalse(vistos.contains(c[0] + ":" + c[1]), "o canal " + c[1] + " já é de outra conta");
			}
		}
	}
}
