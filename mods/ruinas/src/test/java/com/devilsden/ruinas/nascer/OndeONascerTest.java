package com.devilsden.ruinas.nascer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.SementeDoJogo;
import com.devilsden.ruinas.nascer.LugarSeguro.Bloco;
import com.devilsden.ruinas.nascer.LugarSeguro.Recusa;
import com.devilsden.ruinas.nascer.OndeONascer.Alvo;
import com.devilsden.ruinas.nascer.OndeONascer.Cidade;
import com.devilsden.ruinas.nascer.OndeONascer.Modo;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

import net.minecraft.world.Difficulty;

import org.junit.jupiter.api.Test;

/**
 * A CONTA DE ONDE SE NASCE (a frente J1, 26/11/2026; o pedido J1, 5): a tabela; os alvos das sementes das rodadas (20261003) e do dono
 * (−977011983113982915), pelos centros que o escopo (G1, as notas) tirou da conta da semente portada e conferida contra o jogo; os 200
 * sais (os anéis acham e batem com a busca bruta; o Hardcore acha e passa pela conta do LongeDeTudo, sem as reservas do terreno, que
 * pedem o mundo; o anel, o vulcão, as cidades, as ruínas, as rodovias da rede e os trilhos são medidos de novo aqui, com o
 * LongeDeTudo.distancia e as constantes dele; as plantas de perto e as quedas de avião passam só pela conta, e as reservas, pela reserva de
 * mentira do aReservaDoTerrenoRecusaOPonto e pela rodada no jogo); a mesma semente dá o mesmo lugar; os candidatos ficam na calçada da
 * conta; e o ponto seguro no mundo de mentira. NENHUM RAIO FIXO: a J2 cresce os raios e mantém os centros (o comum-jogabilidade, item 6).
 */
class OndeONascerTest {
	static final long SEMENTE_DAS_RODADAS = 20261003L;
	static final long SEMENTE_DO_DONO = -977011983113982915L;

	/** O mundo das contas de um sal (os povoados do jogo, no relevo de mentira: as plantas saem do greide dele). */
	static Rodovias mundo(long sal) {
		return new Rodovias(HashDeAntes.povoados(sal), RelevoDeMentira::chao, HashDeAntes.vulcoes(sal), (x, z) -> HashDeAntes.PESOS);
	}

	// =============================================================================== a tabela
	@Test
	void aTabelaDaDificuldade() {
		assertEquals(Modo.PACIFICO, OndeONascer.modo(Difficulty.PEACEFUL, false));
		assertEquals(Modo.FACIL, OndeONascer.modo(Difficulty.EASY, false));
		assertEquals(Modo.NORMAL, OndeONascer.modo(Difficulty.NORMAL, false));
		assertEquals(Modo.DIFICIL, OndeONascer.modo(Difficulty.HARD, false));
		for (Difficulty d : Difficulty.values()) {
			assertEquals(Modo.HARDCORE, OndeONascer.modo(d, true), "o hardcore manda em qualquer dificuldade");
		}
		assertEquals(Alvo.ERMO, OndeONascer.alvo(Modo.HARDCORE));
		assertEquals(Alvo.VILA, OndeONascer.alvo(Modo.DIFICIL));
		assertEquals(Alvo.METROPOLE, OndeONascer.alvo(Modo.NORMAL));
		assertEquals(Alvo.METROPOLE, OndeONascer.alvo(Modo.FACIL));
		assertEquals(Alvo.METROPOLE, OndeONascer.alvo(Modo.PACIFICO), "o Pacífico nasce como o Fácil (o padrão do integrador)");
	}

	// ======================================================================= as duas sementes
	@Test
	void asSementesDasRodadasEDoDono() throws IOException {
		Map<Long, int[][]> esperados = new LinkedHashMap<>();
		// {a metrópole, a vila}: os centros do escopo (G1, "os alvos que o G1 escolheria"); a 20261003 conferida contra o jogo
		esperados.put(SEMENTE_DAS_RODADAS, new int[][] {{-2720, -4573}, {-615, -887}});
		esperados.put(SEMENTE_DO_DONO, new int[][] {{-2866, -5124}, {359, 314}});
		for (Map.Entry<Long, int[][]> e : esperados.entrySet()) {
			Rodovias r = mundo(SementeDoJogo.salDosVulcoes(e.getKey()));
			for (Modo modo : Modo.values()) {
				Alvo alvo = OndeONascer.alvo(modo);
				if (alvo == Alvo.ERMO) {
					int[] p = ermo(r);
					assertNotNull(p, "o Hardcore da semente " + e.getKey());
					conferirLongeDeTudo(r, p);
					System.out.printf(Locale.ROOT, "[medida] semente %d, %s: o ermo em (%d, %d), a %.0f da origem%n", e.getKey(), modo, p[0], p[1],
							Math.hypot(p[0], p[1]));
					continue;
				}
				int[] centro = e.getValue()[alvo == Alvo.METROPOLE ? 0 : 1];
				List<Povoado> alvos = OndeONascer.maisPerto(r.povoados(), alvo, 0, 0, 2);
				assertEquals(2, alvos.size());
				assertEquals(centro[0], alvos.get(0).x(), "o x do alvo de " + modo + " na semente " + e.getKey());
				assertEquals(centro[1], alvos.get(0).z(), "o z do alvo de " + modo + " na semente " + e.getKey());
				assertTrue(alvos.get(1).distancia(0, 0) >= alvos.get(0).distancia(0, 0));
				System.out.printf(Locale.ROOT, "[medida] semente %d, %s: %s (%d, %d) a %.0f; o 2º alvo (%d, %d) a %.0f%n", e.getKey(), modo, alvo,
						alvos.get(0).x(), alvos.get(0).z(), alvos.get(0).distancia(0, 0), alvos.get(1).x(), alvos.get(1).z(),
						alvos.get(1).distancia(0, 0));
			}
		}
	}

	// ============================================================================== os 200 sais
	@Test
	void emDuzentosSaisABuscaSempreAcha() {
		SplittableRandom dado = new SplittableRandom(26112026L);
		double[] metro = new double[200];
		double[] vila = new double[200];
		int[] tentativas = new int[200];
		Map<String, Integer> recusas = new LinkedHashMap<>();
		for (int i = 0; i < 200; i++) {
			long sal = dado.nextLong();
			Rodovias r = mundo(sal);
			Povoados p = r.povoados();
			Povoado m = OndeONascer.maisPerto(p, Alvo.METROPOLE, 0, 0, 1).get(0);
			Povoado v = OndeONascer.maisPerto(p, Alvo.VILA, 0, 0, 1).get(0);
			assertEquals(bruta(p, Alvo.METROPOLE, 3), m, "a metrópole do sal " + sal);
			assertEquals(bruta(p, Alvo.VILA, 4), v, "a vila do sal " + sal);
			metro[i] = m.distancia(0, 0);
			vila[i] = v.distancia(0, 0);
			int k = 0;
			int[] ponto = null;
			for (; k < NascerPelaDificuldade.PONTOS_DO_ERMO && ponto == null; k++) {
				int[] c = OndeONascer.pontoDoErmo(p, k);
				String porque = LongeDeTudo.recusa(r, LongeDeTudo.Reservas.NENHUMA, c[0], c[1]);
				if (porque == null) {
					ponto = c;
				} else {
					recusas.merge(porque, 1, Integer::sum);
				}
			}
			assertNotNull(ponto, "o Hardcore do sal " + sal + " não achou o meio do nada");
			tentativas[i] = k;
			conferirLongeDeTudo(r, ponto);
		}
		java.util.Arrays.sort(metro);
		java.util.Arrays.sort(vila);
		java.util.Arrays.sort(tentativas);
		System.out.printf(Locale.ROOT, "[medida] 200 sais: a metrópole mais perto, mediana %.0f, p90 %.0f, máximo %.0f; a vila, mediana %.0f, p90 %.0f, "
				+ "máximo %.0f; o Hardcore, tentativas mediana %d, p90 %d, máximo %d; as recusas pela conta %s%n", metro[100], metro[180], metro[199],
				vila[100], vila[180], vila[199], tentativas[100], tentativas[180], tentativas[199], recusas);
	}

	/** A busca bruta: o povoado do alvo mais perto da origem nas células de -n a n (a mesma ordem do maisPerto no empate). */
	static Povoado bruta(Povoados p, Alvo alvo, int n) {
		Povoado melhor = null;
		for (int i = -n; i <= n; i++) {
			for (int j = -n; j <= n; j++) {
				Povoado c = alvo == Alvo.METROPOLE ? p.metropoleDaCelula(i, j) : p.noDaCelula(i, j);
				if (c == null || (alvo == Alvo.VILA && c.tipo() != Povoados.Tipo.VILA)) {
					continue;
				}
				if (melhor == null || c.distancia(0, 0) < melhor.distancia(0, 0)
						|| (c.distancia(0, 0) == melhor.distancia(0, 0) && (c.x() < melhor.x() || (c.x() == melhor.x() && c.z() < melhor.z())))) {
					melhor = c;
				}
			}
		}
		return melhor;
	}

	/** O 1º ponto do anel que o LongeDeTudo aceita (sem as reservas do terreno, que pedem o mundo). */
	static int[] ermo(Rodovias r) {
		for (int k = 0; k < NascerPelaDificuldade.PONTOS_DO_ERMO; k++) {
			int[] c = OndeONascer.pontoDoErmo(r.povoados(), k);
			if (LongeDeTudo.recusa(r, LongeDeTudo.Reservas.NENHUMA, c[0], c[1]) == null) {
				return c;
			}
		}
		return null;
	}

	/**
	 * As distâncias do Hardcore medidas de novo, fora do LongeDeTudo.recusa (com o LongeDeTudo.distancia e as constantes dele): o anel, o
	 * vulcão, as cidades, as ruínas (as 3 × 3 células em volta), as rodovias da rede (o Povoados.trechosPerto, sem as ruas e os acessos) e
	 * os trilhos. As plantas, as quedas de avião e as reservas não são medidas aqui.
	 */
	static void conferirLongeDeTudo(Rodovias r, int[] ponto) {
		int x = ponto[0];
		int z = ponto[1];
		Povoados p = r.povoados();
		double daOrigem = Math.hypot(x, z);
		assertTrue(daOrigem >= OndeONascer.ERMO_DE - 1 && daOrigem <= OndeONascer.ERMO_ATE + 1, "fora do anel: " + daOrigem);
		assertFalse(p.proibido(x, z), "no vulcão");
		for (Povoado no : p.nosPerto(x, z, 2)) {
			assertTrue(no.distancia(x, z) - no.raio() >= LongeDeTudo.DAS_CIDADES, "perto de " + no);
		}
		for (int cx = Math.floorDiv(x, Povoados.CELULA_RUINA) - 1; cx <= Math.floorDiv(x, Povoados.CELULA_RUINA) + 1; cx++) {
			for (int cz = Math.floorDiv(z, Povoados.CELULA_RUINA) - 1; cz <= Math.floorDiv(z, Povoados.CELULA_RUINA) + 1; cz++) {
				Povoado ruina = p.ruinaDaCelula(cx, cz);
				assertTrue(ruina == null || ruina.distancia(x, z) - ruina.raio() >= LongeDeTudo.DAS_RUINAS, "perto da ruína " + ruina);
			}
		}
		int caixa = LongeDeTudo.DAS_VIAS + 100;
		for (Trecho t : p.trechosPerto(x - caixa, z - caixa, x + caixa, z + caixa, 0)) {
			assertTrue(LongeDeTudo.distancia(t, x, z) >= LongeDeTudo.DAS_VIAS, "perto da rodovia");
		}
		for (Ferrovias.Trilho t : r.ferrovias().trilhosPerto(x - caixa, z - caixa, x + caixa, z + caixa, 0)) {
			assertTrue(LongeDeTudo.distancia(t.trecho(), x, z) >= LongeDeTudo.DAS_VIAS, "perto do trilho");
		}
	}

	/**
	 * A RESERVA DO TERRENO RECUSA O PONTO (a revisão independente, 28/11/2026: o ramo das reservas não rodava em teste nenhum). Uma reserva
	 * de mentira, um sítio de 1 bloco no 1º ponto que o anel aceita sem reservas: o LongeDeTudo o recusa como "um sítio (a reserva do
	 * terreno)" e o ponto escolhido passa a ser o seguinte. Cobre o retângulo de DOS_SITIOS em volta do ponto, não o lambda do jogo (o
	 * NascerPelaDificuldade.noErmo, provado na rodada).
	 */
	@Test
	void aReservaDoTerrenoRecusaOPonto() throws IOException {
		Rodovias r = mundo(SementeDoJogo.salDosVulcoes(SEMENTE_DO_DONO));
		List<int[]> aceitos = new java.util.ArrayList<>();
		for (int k = 0; k < NascerPelaDificuldade.PONTOS_DO_ERMO && aceitos.size() < 2; k++) {
			int[] c = OndeONascer.pontoDoErmo(r.povoados(), k);
			if (LongeDeTudo.recusa(r, LongeDeTudo.Reservas.NENHUMA, c[0], c[1]) == null) {
				aceitos.add(c);
			}
		}
		assertEquals(2, aceitos.size());
		int[] primeiro = aceitos.get(0);
		LongeDeTudo.Reservas sitio = (x0, z0, x1, z1) -> x0 <= primeiro[0] && primeiro[0] <= x1 && z0 <= primeiro[1] && primeiro[1] <= z1;
		assertEquals("um sítio (a reserva do terreno)", LongeDeTudo.recusa(r, sitio, primeiro[0], primeiro[1]));
		int[] escolhido = null;
		for (int k = 0; k < NascerPelaDificuldade.PONTOS_DO_ERMO && escolhido == null; k++) {
			int[] c = OndeONascer.pontoDoErmo(r.povoados(), k);
			if (LongeDeTudo.recusa(r, sitio, c[0], c[1]) == null) {
				escolhido = c;
			}
		}
		assertArrayEquals2(aceitos.get(1), escolhido);
	}

	// ======================================================================= a mesma semente
	@Test
	void aMesmaSementeDaOMesmoLugar() throws IOException {
		long sal = SementeDoJogo.salDosVulcoes(SEMENTE_DO_DONO);
		Rodovias a = mundo(sal);
		Rodovias b = mundo(sal);
		assertEquals(OndeONascer.maisPerto(a.povoados(), Alvo.METROPOLE, 0, 0, 2), OndeONascer.maisPerto(b.povoados(), Alvo.METROPOLE, 0, 0, 2));
		assertEquals(OndeONascer.maisPerto(a.povoados(), Alvo.VILA, 0, 0, 2), OndeONascer.maisPerto(b.povoados(), Alvo.VILA, 0, 0, 2));
		assertArrayEquals2(ermo(a), ermo(b));
		Povoado vila = OndeONascer.maisPerto(a.povoados(), Alvo.VILA, 0, 0, 1).get(0);
		Cidade ca = OndeONascer.vila(a.planta(vila), a.rodoviasDaCidade(vila), a.greide(), a.desgaste());
		Cidade cb = OndeONascer.vila(b.planta(vila), b.rodoviasDaCidade(vila), b.greide(), b.desgaste());
		for (int k = 0; k < NascerPelaDificuldade.CANDIDATOS; k++) {
			assertArrayEquals2(OndeONascer.naCalcada(ca, OndeONascer.pontoNoMiolo(ca, k)), OndeONascer.naCalcada(cb, OndeONascer.pontoNoMiolo(cb, k)));
		}
		// outra semente, outro lugar
		Rodovias c = mundo(SementeDoJogo.salDosVulcoes(SEMENTE_DAS_RODADAS));
		assertNotEquals(ermo(a)[0], ermo(c)[0]);
	}

	private static void assertArrayEquals2(int[] a, int[] b) {
		assertNotNull(a);
		assertNotNull(b);
		assertEquals(a[0], b[0]);
		assertEquals(a[1], b[1]);
	}

	// ================================================================= os candidatos na calçada
	@Test
	void osCandidatosFicamNaCalcadaDoMiolo() throws IOException {
		for (long semente : new long[] {SEMENTE_DAS_RODADAS, SEMENTE_DO_DONO}) {
			Rodovias r = mundo(SementeDoJogo.salDosVulcoes(semente));
			Povoado metro = OndeONascer.maisPerto(r.povoados(), Alvo.METROPOLE, 0, 0, 1).get(0);
			Povoado vila = OndeONascer.maisPerto(r.povoados(), Alvo.VILA, 0, 0, 1).get(0);
			Cidade cm = OndeONascer.metropole(r.plantaDaMetropole(metro), r.greide(), r.desgaste());
			Cidade cv = OndeONascer.vila(r.planta(vila), r.rodoviasDaCidade(vila), r.greide(), r.desgaste());
			for (Cidade c : List.of(cm, cv)) {
				Set<Long> pontos = new HashSet<>();
				int comCandidato = 0;
				int naPraca = 0;
				int colunas = 0;
				for (int k = 0; k < NascerPelaDificuldade.CANDIDATOS; k++) {
					int[] bruto = OndeONascer.pontoNoMiolo(c, k);
					double d = c.centro().distancia(bruto[0], bruto[1]);
					assertTrue(d >= OndeONascer.dMin(c) - 1 && d <= OndeONascer.dMax(c) + 1, "o ponto sorteado fora do miolo: " + d);
					pontos.add(((long) bruto[0] << 32) ^ (bruto[1] & 0xFFFFFFFFL));
					int[] s = OndeONascer.naCalcada(c, bruto);
					boolean achou = false;
					for (int[] col : LugarSeguro.espiral(s[0], s[1], NascerPelaDificuldade.ESPIRAL)) {
						int pes = OndeONascer.pesDaConta(c, col[0], col[1]);
						if (pes == LugarSeguro.NAO_E) {
							continue;
						}
						achou = true;
						colunas++;
						double dc = c.centro().distancia(col[0], col[1]);
						assertTrue(dc >= OndeONascer.dMin(c) && dc <= OndeONascer.dMax(c) + 2, "a coluna fora do miolo");
						assertFalse(col[0] == c.centro().x() && col[1] == c.centro().z(), "o centro exato");
						int cheb = Math.max(Math.abs(col[0] - c.centro().x()), Math.abs(col[1] - c.centro().z()));
						if (c.vila() && cheb <= PlantaDaVila.PRACA) {
							naPraca++;
							assertEquals(c.pisoDaPraca() + 1, pes);
							assertTrue(cheb > OndeONascer.MONUMENTO, "no monumento");
						} else {
							Leito l = Leito.em(c.ruas(), col[0], col[1]);
							assertNotNull(l);
							assertEquals(Leito.Faixa.CALCADA, l.faixa(), "a coluna candidata fora da calçada");
							assertTrue(l.rua().rua(), "a calçada de uma rua de povoado");
							double topo = Leito.topoDaCalcada(c.desgaste(), col[0], col[1], c.greide().altura(l.rua(), l.estacao()));
							assertEquals(topo, pes, 0.0, "os pés no topo inteiro da calçada");
							int chao = (int) Math.floor(c.greide().altura(l.rua(), l.estacao())) + 1;
							assertTrue(Math.abs(pes - chao) <= 1, "os pés a ±1 do chão da rua");
							// o 1º olhar: ao longo da rua (paralelo a ela) e para o lado do centro
							double yaw = Math.toRadians(OndeONascer.yawNaCidade(c, col[0], col[1]));
							double vx = -Math.sin(yaw);
							double vz = Math.cos(yaw);
							double[] rumo = Povoados.direcaoNaEstacao(l.rua(), l.estacao());
							assertEquals(1.0, Math.abs(vx * rumo[0] + vz * rumo[1]), 1e-6, "o olhar fora da rua");
							assertTrue(vx * (c.centro().x() - col[0]) + vz * (c.centro().z() - col[1]) >= 0, "o olhar de costas para o centro");
						}
					}
					if (achou) {
						comCandidato++;
					}
				}
				assertEquals(NascerPelaDificuldade.CANDIDATOS, pontos.size(), "os pontos sorteados se repetem");
				assertTrue(comCandidato >= NascerPelaDificuldade.CANDIDATOS - 1, "candidatos sem nenhuma coluna na espiral: "
						+ (NascerPelaDificuldade.CANDIDATOS - comCandidato));
				System.out.printf(Locale.ROOT, "[medida] semente %d, %s (%d, %d): %d de %d candidatos com coluna, %d colunas da conta (%d na praça)%n",
						semente, c.vila() ? "a vila" : "a metrópole", c.centro().x(), c.centro().z(), comCandidato, NascerPelaDificuldade.CANDIDATOS,
						colunas, naPraca);
			}
		}
	}

	// ================================================================ o ponto seguro no mundo de mentira
	/** O mundo de mentira: o chão cheio até y = 64 e as colunas trocadas à mão. */
	static final class MundoDeMentira implements LugarSeguro.Mundo {
		final Map<Long, Map<Integer, Bloco>> trocados = new HashMap<>();
		/** Os blocos que seguram o passo sem a face de cima cheia (a laje de baixo): contam no topoFirme. */
		final Set<String> firmes = new HashSet<>();
		static final int CHAO = 64;

		void por(int x, int y, int z, Bloco b) {
			this.trocados.computeIfAbsent(chave(x, z), k -> new HashMap<>()).put(y, b);
		}

		void porFirme(int x, int y, int z, Bloco b) {
			this.por(x, y, z, b);
			this.firmes.add(x + "," + y + "," + z);
		}

		static long chave(int x, int z) {
			return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
		}

		@Override
		public Bloco bloco(int x, int y, int z) {
			Map<Integer, Bloco> c = this.trocados.get(chave(x, z));
			if (c != null && c.containsKey(y)) {
				return c.get(y);
			}
			return y <= CHAO ? Bloco.CHEIO : Bloco.AR;
		}

		@Override
		public int topo(int x, int z) {
			for (int y = 200; y > -64; y--) {
				if (this.bloco(x, y, z) != Bloco.AR) {
					return y;
				}
			}
			return -64;
		}

		@Override
		public int topoFirme(int x, int z) {
			for (int y = 200; y > -64; y--) {
				Bloco b = this.bloco(x, y, z);
				if (b.cubo() || b.faceDeCima() || b.liquido() || this.firmes.contains(x + "," + y + "," + z)) {
					return y;
				}
			}
			return -64;
		}
	}

	static final Bloco LAJE = new Bloco(false, false, false, false);
	static final Bloco FIO = new Bloco(false, false, false, false);
	static final Bloco LAVA = new Bloco(false, false, true, false);
	static final Bloco MAGMA = new Bloco(true, true, false, true);

	@Test
	void oPontoSeguroRecusaOTelhadoOBuracoEALava() {
		MundoDeMentira m = new MundoDeMentira();
		int pes = MundoDeMentira.CHAO + 1;
		// a coluna boa: o chão cheio, nada acima
		assertTrue(LugarSeguro.coluna(m, 0, 0, pes, false).serve());
		assertEquals(pes, LugarSeguro.coluna(m, 0, 0, pes, false).pes());
		// o telhado: um bloco cheio a 6 acima do chão, oco embaixo
		m.por(10, 70, 0, Bloco.CHEIO);
		assertEquals(Recusa.ALTURA, LugarSeguro.coluna(m, 10, 0, pes, false).recusa(), "o telhado na cidade");
		assertEquals(Recusa.BURACO, LugarSeguro.coluna(m, 10, 0, LugarSeguro.QUALQUER, false).recusa(), "o telhado: o oco embaixo");
		// o buraco: o chão de cima inteiro, mas o oco 2 abaixo
		m.por(20, 62, 0, Bloco.AR);
		assertEquals(Recusa.BURACO, LugarSeguro.coluna(m, 20, 0, pes, false).recusa(), "o oco debaixo do apoio");
		// a lava no 5 × 5
		m.por(32, MundoDeMentira.CHAO, 2, LAVA);
		assertEquals(Recusa.PERIGO, LugarSeguro.coluna(m, 30, 0, pes, false).recusa(), "a lava em volta");
		m.por(40, MundoDeMentira.CHAO, 0, MAGMA);
		assertEquals(Recusa.PERIGO, LugarSeguro.coluna(m, 40, 0, pes, false).recusa(), "o magma de apoio");
		// a lava no topo
		m.por(50, MundoDeMentira.CHAO + 1, 0, LAVA);
		assertEquals(Recusa.LIQUIDO, LugarSeguro.coluna(m, 50, 0, pes, false).recusa(), "a lava no topo");
		// a laje da calçada: o topo sem a face cheia
		m.porFirme(60, MundoDeMentira.CHAO + 1, 0, LAJE);
		assertEquals(Recusa.SEM_FACE, LugarSeguro.coluna(m, 60, 0, pes + 1, false).recusa(), "a laje");
		// o fio acima: o topo não firme por cima do chão firme
		m.por(70, MundoDeMentira.CHAO + 6, 0, FIO);
		assertEquals(Recusa.ALGO_ACIMA, LugarSeguro.coluna(m, 70, 0, pes, false).recusa(), "debaixo do fio");
		// o ermo acidentado: um vizinho do 7 × 7 a 3 acima
		m.por(83, MundoDeMentira.CHAO + 1, 0, Bloco.CHEIO);
		m.por(83, MundoDeMentira.CHAO + 2, 0, Bloco.CHEIO);
		m.por(83, MundoDeMentira.CHAO + 3, 0, Bloco.CHEIO);
		assertEquals(Recusa.ACIDENTADO, LugarSeguro.coluna(m, 80, 0, LugarSeguro.QUALQUER, true).recusa(), "o morro do lado");
		assertTrue(LugarSeguro.coluna(m, 80, 0, LugarSeguro.QUALQUER, false).serve(), "na cidade o 7 × 7 não conta");
		// a beira do lago de lava no ermo (a revisão independente, 28/11/2026): a lava 2 abaixo do apoio, na coluna do lado, com o ar em cima;
		// o 7 × 7 aceita (a coluna dela fica a -2), e o 5 × 5 tem de ver
		m.por(91, MundoDeMentira.CHAO - 2, 0, LAVA);
		m.por(91, MundoDeMentira.CHAO - 1, 0, Bloco.AR);
		m.por(91, MundoDeMentira.CHAO, 0, Bloco.AR);
		assertEquals(Recusa.PERIGO, LugarSeguro.coluna(m, 90, 0, LugarSeguro.QUALQUER, true).recusa(), "a lava 2 abaixo, do lado");
	}

	@Test
	void aEspiralEABusca() {
		List<int[]> e = LugarSeguro.espiral(5, -3, 8);
		assertEquals(17 * 17, e.size());
		assertEquals(5, e.get(0)[0]);
		assertEquals(-3, e.get(0)[1]);
		Set<Long> vistas = new HashSet<>();
		int anel = 0;
		for (int[] c : e) {
			assertTrue(vistas.add(MundoDeMentira.chave(c[0], c[1])), "coluna repetida");
			int v = Math.max(Math.abs(c[0] - 5), Math.abs(c[1] + 3));
			assertTrue(v >= anel, "a espiral voltou para dentro");
			anel = v;
		}
		// a busca pula o que a conta não aceita, para no máximo e devolve a 1ª que serve
		MundoDeMentira m = new MundoDeMentira();
		m.por(0, 70, 0, Bloco.CHEIO);
		Map<Recusa, Integer> recusas = new EnumMap<>(Recusa.class);
		LugarSeguro.Achado a = LugarSeguro.buscar(m, 0, 0, 8, 48, (x, z) -> x == 0 && z == 0 || x == 3 && z == 3 ? MundoDeMentira.CHAO + 1
				: LugarSeguro.NAO_E, false, recusas);
		assertNotNull(a);
		assertEquals(3, a.x());
		assertEquals(3, a.z());
		assertEquals(2, a.testadas());
		assertEquals(Map.of(Recusa.ALTURA, 1), recusas);
		recusas.clear();
		assertNull(LugarSeguro.buscar(m, 0, 0, 8, 1, (x, z) -> x == 0 && z == 0 || x == 3 && z == 3 ? MundoDeMentira.CHAO + 1 : LugarSeguro.NAO_E,
				false, recusas), "o máximo de colunas");
	}
}
