package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaRodovia;
import com.devilsden.ruinas.cidade.PlantaDaRuina;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Plano;
import com.devilsden.ruinas.povoado.Desenho;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * A ferrovia construída num mundo de teste (M4A1a, rodada 2): a malha de verdade (Povoados, Ferrovias, com os vulcões) num
 * chão de mentira ondulado. Confere que o plano de 300 chunks sai igual em instâncias novas e em ordem embaralhada (a ordem
 * dos chunks não muda nada), que nenhum poste de luz fica no trilho nem na cancela, que nenhum lote de posto ou de ruína
 * fica no corredor de um trilho, e mede o custo da primeira visita perto do pátio de uma metrópole com trem.
 */
class FerroviaNoMundoTest {
	private static final long SAL = 11;
	/** A área procurada: de (0, 0) a (LADO, LADO). */
	private static final int LADO = 40000;

	/** Um mundo de teste, com o contador das medidas do chão cru (no jogo, ~2 ms cada: Greide.PASSO). */
	private record Mundo(Povoados povoados, Greide greide, Ferrovias ferrovias, FerroviaNoChao noChao, AtomicLong medidas) {
	}

	/** O chão de mentira: ondas longas de ±10 e ±8 e morrotes de ±3 (para sair aterro, corte, túnel e viaduto). */
	static int chao(int x, int z) {
		return 64 + (int) Math.round(10 * Math.sin(x / 300.0) + 8 * Math.cos(z / 250.0) + 3 * Math.sin((x + z) / 60.0));
	}

	private static Mundo mundo() {
		Povoados p = new Povoados(Povoados.mistura(SAL ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(SAL, x, z));
		AtomicLong medidas = new AtomicLong();
		Greide g = new Greide((x, z) -> {
			medidas.incrementAndGet();
			return chao(x, z);
		});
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
		Ferrovias f = new Ferrovias(p, (x, z) -> g.chaoEm(x, z), vulcoes);
		PerfilDoTrilho perfil = new PerfilDoTrilho(g, p, f);
		return new Mundo(p, g, f, new FerroviaNoChao(p, g, new Desgaste(p), f::trilhosPerto, perfil), medidas);
	}

	private static Plano plano(Mundo m, int cx, int cz) {
		return PlanoDaFerrovia.doChunk(m.noChao(), cx * 16, cz * 16, PlanoDaFerrovia.rodovias(m.povoados(), m.greide(), cx * 16, cz * 16));
	}

	/** A altura do asfalto (o greide final, com as cotas das passagens de nível) em cada coluna de rodovia do chunk (NaN: nenhuma). */
	private static double[] asfalto(Mundo m, int cx, int cz) {
		PlanoDaFerrovia.Rodovia[] rs = PlanoDaFerrovia.rodovias(m.povoados(), m.greide(), cx * 16, cz * 16);
		double[] a = new double[256];
		for (int i = 0; i < 256; i++) {
			a[i] = rs == null || rs[i] == null ? Double.NaN : rs[i].altura();
		}
		return a;
	}

	/** Os chunks de teste: ao longo de alguns trilhos (linhas, vias de pátio, ramais) e em volta dos cruzamentos com as rodovias. */
	private static List<int[]> chunksDeTeste(Mundo m, int quantos) {
		List<Trilho> trilhos = m.ferrovias().trilhosPerto(0, 0, LADO, LADO, 0);
		assertFalse(trilhos.isEmpty(), "nenhum trilho no mundo de teste");
		Map<Long, int[]> chunks = new LinkedHashMap<>();
		int linhas = 0;
		for (Trilho t : trilhos) {
			if (t.papel() == Papel.LINHA && linhas++ >= 2) {
				continue;
			}
			// as linhas (de 150 em 150: os pátios e os ramais também entram), as vias dos pátios e os ramais
			double passo = t.papel() == Papel.LINHA ? 150 : t.papel() == Papel.PATIO ? 23 : 60;
			for (double s = 0; s <= t.trecho().comprimento() && chunks.size() < quantos; s += passo) {
				double[] p = Povoados.pontoNaEstacao(t.trecho(), s);
				int cx = Math.floorDiv((int) Math.floor(p[0]), 16);
				int cz = Math.floorDiv((int) Math.floor(p[1]), 16);
				chunks.putIfAbsent(Desenho.chave(cx, cz), new int[] {cx, cz});
			}
			if (chunks.size() >= quantos) {
				break;
			}
		}
		return new ArrayList<>(chunks.values());
	}

	@Test
	void aOrdemDosChunksNaoMudaNada() {
		Mundo a = mundo();
		List<int[]> chunks = chunksDeTeste(a, 300);
		assertTrue(chunks.size() >= 200, "poucos chunks: " + chunks.size());
		List<Plano> planosA = new ArrayList<>();
		List<double[]> asfaltosA = new ArrayList<>();
		int colunas = 0;
		for (int[] c : chunks) {
			Plano p = plano(a, c[0], c[1]);
			planosA.add(p);
			asfaltosA.add(asfalto(a, c[0], c[1]));
			colunas += p.colunas().size();
		}
		Mundo b = mundo();
		List<Integer> ordem = new ArrayList<>();
		for (int i = 0; i < chunks.size(); i++) {
			ordem.add(i);
		}
		Collections.shuffle(ordem, new Random(7));
		for (int i : ordem) {
			int[] c = chunks.get(i);
			// a rodovia antes do trilho, em ordem embaralhada: as cotas das passagens de nível já estão nela (crítica 3.2)
			assertArrayEquals(asfaltosA.get(i), asfalto(b, c[0], c[1]), "o asfalto do chunk " + c[0] + ", " + c[1]);
			Plano p = plano(b, c[0], c[1]);
			Plano q = planosA.get(i);
			assertEquals(q.colunas(), p.colunas(), "as colunas do chunk " + c[0] + ", " + c[1]);
			assertEquals(q.soltos(), p.soltos(), "os soltos do chunk " + c[0] + ", " + c[1]);
			assertEquals(q.sementesDasSinalizacoes(), p.sementesDasSinalizacoes(), "a sinalização do chunk " + c[0] + ", " + c[1]);
		}
		assertTrue(colunas > 10_000, "poucas colunas planejadas: " + colunas);
		System.out.printf(Locale.ROOT, "[medida] a ordem dos chunks: %d chunks embaralhados em instâncias novas, %d colunas iguais%n", chunks.size(),
				colunas);
	}

	@Test
	void aPrimeiraVisitaPertoDeUmPatio() {
		Mundo m = mundo();
		Trilho principal = null;
		for (Trilho t : m.ferrovias().trilhosPerto(0, 0, LADO, LADO, 0)) {
			if (t.papel() == Papel.PATIO && t.ordem() == 1) {
				principal = t;
				break;
			}
		}
		assertNotNull(principal, "nenhum pátio no mundo de teste");
		// um mundo novo, chegando no pátio: os 12 × 12 chunks em volta da porta (o para-choque da via principal) e, noutro
		// mundo novo, em volta da garganta (onde a linha chega: o perfil dela e o das rodovias que ela cruza)
		double[] porta = Povoados.pontoNaEstacao(principal.trecho(), principal.trecho().comprimento());
		double[] garganta = Povoados.pontoNaEstacao(principal.trecho(), 0);
		int total = 0;
		for (double[] lugar : new double[][] {porta, garganta}) {
			Mundo novo = mundo();
			int cx0 = Math.floorDiv((int) Math.floor(lugar[0]), 16) - 6;
			int cz0 = Math.floorDiv((int) Math.floor(lugar[1]), 16) - 6;
			long antes = novo.medidas().get();
			long inicio = System.nanoTime();
			int colunas = 0;
			for (int cx = cx0; cx < cx0 + 12; cx++) {
				for (int cz = cz0; cz < cz0 + 12; cz++) {
					colunas += plano(novo, cx, cz).colunas().size();
				}
			}
			double ms = (System.nanoTime() - inicio) / 1e6;
			long medidas = novo.medidas().get() - antes;
			System.out.printf(Locale.ROOT,
					"[medida] a primeira visita ao pátio, 12 x 12 chunks em volta da %s: %d colunas, %d medidas do chão cru (~%.1f s no jogo, a ~2 ms cada) e %.0f ms de conta%n",
					lugar == porta ? "porta" : "garganta", colunas, medidas, medidas * 0.002, ms);
			total += colunas;
		}
		assertTrue(total > 1000, "o pátio não saiu no plano: " + total);
	}

	/**
	 * O custo da cota do trilho (o ajuste do dono de 07/10/2026): num mundo novo, a primeira pergunta à altura de uma rodovia
	 * com passagem de nível mede o chão do greide base dela e, para as cotas, o perfil dos trilhos que a cruzam (o chão deles e
	 * o greide base das rodovias que eles cruzam). Antes da cota, só o primeiro.
	 */
	@Test
	void aPrimeiraPerguntaAUmaRodoviaComPassagem() {
		Mundo m = mundo();
		Trecho comPassagem = null;
		int rodovias = 0;
		long somaBase = 0;
		long somaCotas = 0;
		java.util.Set<Long> vistas = new java.util.HashSet<>();
		for (Trilho t : m.ferrovias().trilhosPerto(0, 0, LADO, LADO, 0)) {
			if (t.papel() == Papel.PATIO) {
				continue;
			}
			for (PerfilDoTrilho.Passagem pa : m.noChao().obras(t).perfil().passagens()) {
				if (pa.tipo() != PerfilDoTrilho.Tipo.NIVEL || pa.cruzamento().trilho() || !vistas.add(pa.cruzamento().outro().semente()) || rodovias >= 6) {
					continue;
				}
				comPassagem = pa.cruzamento().outro();
				Mundo novo = mundo();
				long a0 = novo.medidas().get();
				novo.greide().alturaBase(comPassagem, 0);
				long base = novo.medidas().get() - a0;
				long b0 = novo.medidas().get();
				novo.greide().altura(comPassagem, 0);
				somaBase += base;
				somaCotas += novo.medidas().get() - b0;
				rodovias++;
			}
		}
		assertNotNull(comPassagem, "nenhuma passagem de nível no mundo de teste");
		System.out.printf(Locale.ROOT, "[medida] a primeira pergunta a uma rodovia com passagem de nível (%d rodovias, num mundo novo cada): o greide "
				+ "base mede o chão %.0f vezes (~%.1f s no jogo); as cotas, mais %.0f (~%.1f s: o perfil dos trilhos que a cruzam)%n", rodovias,
				(double) somaBase / rodovias, 0.002 * somaBase / rodovias, (double) somaCotas / rodovias, 0.002 * somaCotas / rodovias);
	}

	/** As rodovias a até 'folga' dos trilhos dados (pela semente). */
	private static List<Trecho> rodoviasPerto(Mundo m, List<Trilho> trilhos, double folga) {
		Map<Long, Trecho> r = new LinkedHashMap<>();
		for (Trilho t : trilhos) {
			for (double s0 = 0; s0 < t.trecho().comprimento(); s0 += 512) {
				double[] c = PassagensDaRodovia.caixa(t.trecho(), s0, Math.min(t.trecho().comprimento(), s0 + 512));
				for (Trecho rod : m.povoados().trechosPerto((int) c[0], (int) c[1], (int) c[2], (int) c[3], folga)) {
					if (Povoados.indicesPerto(rod, c[0], c[1], c[2], c[3], folga) != null) {
						r.putIfAbsent(rod.semente(), rod);
					}
				}
			}
		}
		return new ArrayList<>(r.values());
	}

	@Test
	void nenhumPosteNoTrilhoNemNaCancela() {
		Mundo m = mundo();
		List<Trilho> trilhos = m.ferrovias().trilhosPerto(0, 0, LADO, LADO, 0);
		int cruzamentos = 0;
		int apagados = 0;
		int postes = 0;
		int placas = 0;
		Desgaste d = new Desgaste(m.povoados());
		for (Trecho r : rodoviasPerto(m, trilhos, 32)) {
			PassagensDaRodovia p = m.noChao().passagens(r);
			cruzamentos += p.cruzamentos().size();
			if (p.cruzamentos().isEmpty()) {
				continue;
			}
			for (PostesDeLuz.Poste poste : PostesDeLuz.doTrecho(r, d)) {
				postes++;
				if (p.apagaPoste(poste)) {
					apagados++;
					continue;
				}
				double x = poste.x() + 0.5;
				double z = poste.z() + 0.5;
				double perto = PassagensDaRodovia.distancia(m.ferrovias().trilhosPerto(poste.x() - 8, poste.z() - 8, poste.x() + 8, poste.z() + 8, 16), x,
						z, 16);
				assertTrue(perto >= Ferrovias.MEIA_LARGURA + PassagensDaRodovia.LONGE_DO_POSTE,
						"o poste em " + poste.x() + ", " + poste.z() + " a " + perto + " do trilho");
				Posicao q = Povoados.posicao(r, x, z);
				assertFalse(p.reservado(q.estacao() - 0.5, q.estacao() + 0.5, q.lado() - 0.5, q.lado() + 0.5, 0.5), "o poste em cima da cancela");
			}
			for (PassagensDaRodovia.Cruzamento c : p.cruzamentos()) {
				assertEquals(c.teta() >= PerfilDoTrilho.ANGULO_NIVEL, c.plano() != null);
			}
			// as placas da rodovia ficam a 16 ou mais das passagens e fora das reservas da cancela
			Sinalizacao s = Sinalizacao.daRodovia(r, m.povoados(), m.greide(), d, List.of(), p.evitar(), p.reservas());
			for (Sinalizacao.Objeto o : s.objetos()) {
				double so = Povoados.posicao(r, o.x() + 0.5, o.z() + 0.5).estacao();
				for (double[] e : p.evitar()) {
					assertFalse(so > e[0] + 1 && so < e[1] - 1, "a placa " + o.tipo() + " em " + so + " perto da passagem");
				}
				placas++;
			}
			assertEquals(s.reservas(r).size() >= p.reservas().size(), true, "as reservas da cancela não entraram nas da rodovia");
		}
		assertTrue(cruzamentos > 0, "nenhum cruzamento no mundo de teste");
		System.out.printf(Locale.ROOT,
				"[medida] os postes das rodovias com cruzamento: %d cruzamentos, %d de %d postes pulados (o trilho e a cancela); %d placas da rodovia, nenhuma a menos de 16 das passagens%n",
				cruzamentos, apagados, postes, placas);
	}

	/** O lote fica a Trilho.folga() ou mais do eixo de todo trilho (o contorno, coluna a coluna). */
	private static void foraDoCorredor(Mundo m, Predio p, String nome) {
		int[] r = {p.x0(), p.z0(), p.x1(), p.z1()};
		for (Trilho t : m.ferrovias().trilhosPerto(r[0], r[1], r[2], r[3], 30)) {
			for (int x = r[0]; x <= r[2] + 1; x++) {
				for (int z = r[1]; z <= r[3] + 1; z++) {
					if (x != r[0] && x != r[2] + 1 && z != r[1] && z != r[3] + 1) {
						continue;
					}
					Posicao q = Povoados.posicao(t.trecho(), x, z);
					assertTrue(Math.abs(q.lado()) >= t.folga() - 0.5, nome + " a " + Math.abs(q.lado()) + " do trilho, em " + x + ", " + z);
				}
			}
		}
	}

	@Test
	void nenhumLoteNoCorredorDoTrilho() {
		Mundo m = mundo();
		List<Trilho> trilhos = m.ferrovias().trilhosPerto(0, 0, LADO, LADO, 0);
		Desgaste d = new Desgaste(m.povoados());
		int postos = 0;
		int postosSem = 0;
		for (Trecho r : rodoviasPerto(m, trilhos, 64)) {
			PlantaDaRodovia com = PlantaDaRodovia.de(r, m.povoados(), m.greide(), d, m.ferrovias()::trilhosPerto);
			PlantaDaRodovia sem = PlantaDaRodovia.de(r, m.povoados(), m.greide(), d);
			postosSem += sem.predios().size();
			for (Predio p : com.predios()) {
				postos++;
				foraDoCorredor(m, p, "o posto");
			}
		}
		// as ruínas perto dos trilhos
		int ruinas = 0;
		int predios = 0;
		for (Trilho t : trilhos) {
			for (double s = 0; s <= t.trecho().comprimento(); s += Povoados.CELULA_RUINA / 2.0) {
				double[] pt = Povoados.pontoNaEstacao(t.trecho(), s);
				Povoado ruina = m.povoados().ruinaDaCelula(Math.floorDiv((int) pt[0], Povoados.CELULA_RUINA), Math.floorDiv((int) pt[1], Povoados.CELULA_RUINA));
				if (ruina == null || Math.hypot(ruina.x() - pt[0], ruina.z() - pt[1]) > ruina.raio() + 60) {
					continue;
				}
				int rr = ruina.raio() + 32;
				List<Trecho> rods = m.povoados().trechosPerto(ruina.x() - rr, ruina.z() - rr, ruina.x() + rr, ruina.z() + rr, 0);
				PlantaDaRuina planta = PlantaDaRuina.de(ruina, m.povoados(), m.greide(), rods, new double[] {25, 25, 25, 25}, m.ferrovias()::trilhosPerto);
				ruinas++;
				for (Predio p : planta.predios()) {
					predios++;
					foraDoCorredor(m, p, "o prédio da ruína");
				}
			}
		}
		System.out.printf(Locale.ROOT,
				"[medida] o corredor do trilho: %d postos nas rodovias perto dos trilhos (%d sem o corredor); %d ruínas perto dos trilhos, %d prédios, nenhum no corredor%n",
				postos, postosSem, ruinas, predios);
	}
}
