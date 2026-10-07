package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.ObrasDoTrilho.Zona;
import com.devilsden.ruinas.estrada.PerfilDoTrilho.Passagem;
import com.devilsden.ruinas.estrada.PerfilDoTrilho.Tipo;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Coluna;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Cruza;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Estado;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Faixa;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Obra;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Plano;
import com.devilsden.ruinas.estrada.PlanoDaFerrovia.Rodovia;
import com.devilsden.ruinas.povoado.Desenho;
import com.devilsden.ruinas.povoado.Desenho.Dono;
import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * O plano da ferrovia no chunk (M4A1a, rodada 2), com chão de mentira, trilhos e rodovias retos (os ajudantes do
 * PerfilDoTrilhoTest): a seção (as faixas, as alturas de 4 e 8 px, o talude até 19,5), a regra do maior T (nenhum
 * dormente voando: toda coluna que um dono desenha por cima fica no T dele ou acima), e a passagem: o trilho só mexe na
 * faixa da rodovia no dono da zona de NÍVEL (embutido), por cima no POR_CIMA (sem pilar), debaixo da ponte no POR_BAIXO, e
 * nunca na CORTADA (que para antes, só com o lastro).
 */
class PlanoDaFerroviaTest {
	private static final Povoados POVOADOS = new Povoados(42, (x, z) -> false);

	/** A ferrovia de mentira: só os trilhos e as rodovias dados. */
	static FerroviaNoChao noChao(Greide g, List<Trilho> trilhos, List<Trecho> rodovias) {
		PerfilDoTrilho.FonteDeTrilhos fonte = (x0, z0, x1, z1, folga) -> {
			List<Trilho> s = new ArrayList<>();
			for (Trilho t : trilhos) {
				if (Povoados.indicesPerto(t.trecho(), x0, z0, x1, z1, folga) != null) {
					s.add(t);
				}
			}
			s.sort(Desenho.PRIORIDADE);
			return s;
		};
		PerfilDoTrilho perfil = new PerfilDoTrilho(g, (x0, z0, x1, z1, f) -> rodovias, fonte);
		return new FerroviaNoChao(POVOADOS, g, new Desgaste(POVOADOS), fonte, perfil);
	}

	static Plano plano(FerroviaNoChao f, List<Trecho> rodovias, int cx, int cz) {
		return PlanoDaFerrovia.doChunk(f, cx * 16, cz * 16, PlanoDaFerrovia.rodovias(rodovias, f.greide(), cx * 16, cz * 16));
	}

	/** Os chunks (cx, cz) a até 'folga' blocos do trilho entre as estações s0 e s1. */
	static Set<long[]> chunks(Trilho t, double s0, double s1, int folga) {
		Set<Long> vistos = new LinkedHashSet<>();
		Set<long[]> saida = new LinkedHashSet<>();
		for (double s = Math.max(0, s0); s <= Math.min(t.trecho().comprimento(), s1); s += 4) {
			double[] p = Povoados.pontoNaEstacao(t.trecho(), s);
			for (int dx = -folga; dx <= folga; dx += 8) {
				for (int dz = -folga; dz <= folga; dz += 8) {
					long cx = Math.floorDiv((long) Math.floor(p[0]) + dx, 16);
					long cz = Math.floorDiv((long) Math.floor(p[1]) + dz, 16);
					if (vistos.add(Desenho.chave((int) cx, (int) cz))) {
						saida.add(new long[] {cx, cz});
					}
				}
			}
		}
		return saida;
	}

	@Test
	void aSecaoNaReta() {
		Greide g = new Greide((x, z) -> 64 + x / 50);
		Trilho t = PerfilDoTrilhoTest.reta(g.chaoEm(0, 0) + 1, g.chaoEm(6000, 0) + 1);
		FerroviaNoChao f = noChao(g, List.of(t), List.of());
		ObrasDoTrilho o = f.obras(t);
		int colunas = 0;
		for (int cx = 62; cx <= 68; cx++) {
			for (int cz = -2; cz <= 1; cz++) {
				for (Coluna c : plano(f, List.of(), cx, cz).colunas()) {
					int a = Math.abs(c.z());
					Faixa esperada = a <= 1 ? Faixa.COROA : a == 2 ? Faixa.OMBRO : a == 3 ? Faixa.BERMA : Faixa.TALUDE;
					assertEquals(esperada, c.faixa(), "a faixa em " + c.x() + ", " + c.z());
					assertTrue(a <= 19, "coluna fora do alcance: " + c.z());
					assertEquals(c.x(), c.estacao(), 1e-9);
					if (a <= 2) {
						// na reta, a vizinha tem o T do dono da mesma estação
						assertEquals(o.topo(c.x()), c.topoDaVia(), "o T da vizinha em " + c.x() + ", " + c.z());
					}
					assertEquals(c.topoDaVia() - (a <= 1 ? 0 : a == 2 ? 4 : 8), c.topo());
					assertEquals(c.z() == 0, c.dono(), "o dono fica no eixo");
					if (c.dono()) {
						assertEquals(FormasDoTrilho.reta(0), c.forma());
						assertTrue(c.estado() == Estado.INTEIRA || o.arrancado(c.estacao()) != null);
					}
					colunas++;
				}
			}
		}
		// as faixas de -19 a 19 (39 colunas) em cada x dos 7 chunks
		assertEquals(7 * 16 * 39, colunas);
	}

	/** O passo de cada dono contra a coluna: a regra do maior T (trilho.md 2). */
	private static void nenhumDormenteVoando(FerroviaNoChao f, Trilho t, double s0, double s1, String nome) {
		ObrasDoTrilho o = f.obras(t);
		int conferidas = 0;
		int empates = 0;
		for (long[] ch : chunks(t, s0, s1, 8)) {
			int x0 = (int) ch[0] * 16;
			int z0 = (int) ch[1] * 16;
			Plano p = PlanoDaFerrovia.doChunk(f, x0, z0, null);
			Map<Long, Dono> donos = Desenho.donos(List.of(t), x0 - 3, z0 - 3, x0 + 18, z0 + 18);
			for (Coluna c : p.colunas()) {
				if (c.faixa() != Faixa.COROA && c.faixa() != Faixa.OMBRO) {
					continue;
				}
				Posicao q = Povoados.posicao(t.trecho(), c.x() + 0.5, c.z() + 0.5);
				double r = 0.5 * (Math.abs(q.dirX()) + Math.abs(q.dirZ()));
				int encostam = 0;
				for (Dono e : donos.values()) {
					if (Math.abs(e.x() - c.x()) > 3 || Math.abs(e.z() - c.z()) > 3) {
						continue;
					}
					if (Math.abs(e.estacao() - c.estacao()) < PlanoDaFerrovia.passo(e.direcao()) / 2 + r - 1e-6) {
						encostam++;
						assertTrue(c.topoDaVia() >= o.topo(e.estacao()),
								nome + ": a coluna " + c.x() + ", " + c.z() + " abaixo do dono " + e.x() + ", " + e.z());
					}
				}
				empates += encostam > 1 ? 1 : 0;
				conferidas++;
			}
		}
		assertTrue(conferidas > 100, nome + ": poucas colunas conferidas");
		System.out.printf(Locale.ROOT, "[medida] %s: %d colunas da coroa e do ombro; %d com mais de um dono encostando (o maior T)%n", nome,
				conferidas, empates);
	}

	@Test
	void nenhumDormenteVoaNaRetaNaDiagonalENaCurva() {
		Greide g = new Greide((x, z) -> 64 + Math.floorDiv(x + z, 45));
		Trilho reta = PerfilDoTrilhoTest.reta(g.chaoEm(0, 0) + 1, g.chaoEm(6000, 0) + 1);
		nenhumDormenteVoando(noChao(g, List.of(reta), List.of()), reta, 1000, 1400, "a reta");
		Trilho diagonal = PerfilDoTrilhoTest.trilho(931, Papel.LINHA, null, 0, g.chaoEm(0, 0) + 1, g.chaoEm(3000, 3000) + 1, null, 0, 0, 3000, 3000);
		nenhumDormenteVoando(noChao(g, List.of(diagonal), List.of()), diagonal, 1000, 1400, "a diagonal");
		Trilho curva = PerfilDoTrilhoTest.trilho(932, Papel.LINHA, null, 0, g.chaoEm(0, 0) + 1, g.chaoEm(3500, 4000) + 1, null, 0, 0, 2000, 0, 3500,
				1500, 3500, 4000);
		nenhumDormenteVoando(noChao(g, List.of(curva), List.of()), curva, 1700, 2600, "a curva");
	}

	/** Os cenários de passagem: o tipo esperado, o chão, a rodovia, o trilho e a obra esperada na faixa da rodovia (null: o leito). */
	private record Cenario(String nome, Tipo tipo, Greide g, Trecho rodovia, Trilho trilho, Obra obra) {
		Cenario(String nome, Tipo tipo, Greide g, Trecho rodovia, Trilho trilho) {
			this(nome, tipo, g, rodovia, trilho, null);
		}
	}

	private static List<Cenario> cenarios() {
		List<Cenario> c = new ArrayList<>();
		Greide plano = new Greide((x, z) -> 64);
		c.add(new Cenario("nível a 90°", Tipo.NIVEL, plano, PerfilDoTrilhoTest.rodovia(31, 3000, -2000, 3000, 2000), PerfilDoTrilhoTest.reta(65, 65)));
		c.add(new Cenario("nível a 45°", Tipo.NIVEL, plano, PerfilDoTrilhoTest.rodovia(33, 1500, -1500, 4500, 1500), PerfilDoTrilhoTest.reta(65, 65)));
		c.add(new Cenario("nível a 30°", Tipo.NIVEL, new Greide((x, z) -> 64 + Math.floorDiv(x + z, 61)),
				PerfilDoTrilhoTest.rodovia(34, 3000 - 1732, -1000, 3000 + 1732, 1000), PerfilDoTrilhoTest.reta(64 + 1, 64 + 6000 / 61 + 1)));
		c.add(new Cenario("por cima", Tipo.POR_CIMA, new Greide((x, z) -> Math.abs(x - 3000) < 25 ? 52 : 64),
				PerfilDoTrilhoTest.rodovia(31, 3000, -2000, 3000, 2000), PerfilDoTrilhoTest.reta(65, 65)));
		c.add(new Cenario("por baixo", Tipo.POR_BAIXO, new Greide((x, z) -> Math.abs(z) < 15 ? 58 : 64),
				PerfilDoTrilhoTest.rodovia(32, 3000, -2000, 3000, 2000), PerfilDoTrilhoTest.reta(59, 59)));
		// ⛑ 07/10/2026, a revisão: a ravina que as duas atravessam (um fosso no fundo 44, de 120 ao longo do trilho e 24 ao
		// longo da rodovia, debaixo das duas pontes): o trilho passa debaixo da ponte da rodovia em VIADUTO, sem buraco ali
		c.add(new Cenario("por baixo, em viaduto", Tipo.POR_BAIXO, new Greide((x, z) -> Math.abs(x - 3000) < 60 && Math.abs(z) < 12 ? 44 : 64),
				PerfilDoTrilhoTest.rodovia(36, 3000, -2000, 3000, 2000), PerfilDoTrilhoTest.reta(65, 65), Obra.VIADUTO));
		double ang = Math.toRadians(12);
		c.add(new Cenario("cortada a 12°", Tipo.CORTADA, plano,
				PerfilDoTrilhoTest.rodovia(51, 3000 - 2000 * Math.cos(ang), -2000 * Math.sin(ang), 3000 + 2000 * Math.cos(ang), 2000 * Math.sin(ang)),
				PerfilDoTrilhoTest.reta(65, 65)));
		return c;
	}

	@Test
	void aPassagemSoMexeNaPistaDentroDaZona() {
		for (Cenario k : cenarios()) {
			List<Trecho> rods = List.of(k.rodovia());
			FerroviaNoChao f = noChao(k.g(), List.of(k.trilho()), rods);
			ObrasDoTrilho o = f.obras(k.trilho());
			List<Passagem> ps = o.perfil().passagens();
			assertEquals(1, ps.size(), k.nome());
			assertEquals(k.tipo(), ps.get(0).tipo(), k.nome());
			Zona z = o.zonas().get(0);
			int naPista = 0;
			int sobre = 0;
			int sob = 0;
			int tocadas = 0;
			int sinais = 0;
			int conferidasSob = 0;
			for (long[] ch : chunks(k.trilho(), z.sTrilho() - z.zona() - 40, z.sTrilho() + z.zona() + 40, 24)) {
				int x0 = (int) ch[0] * 16;
				int z0 = (int) ch[1] * 16;
				Rodovia[] rs = PlanoDaFerrovia.rodovias(rods, k.g(), x0, z0);
				Plano p = PlanoDaFerrovia.doChunk(f, x0, z0, rs);
				sinais += p.sinalizacoes().size();
				for (Coluna c : p.colunas()) {
					Rodovia r = rs == null ? null : rs[(c.z() - z0) * 16 + (c.x() - x0)];
					double ar = r == null ? Double.MAX_VALUE : Math.abs(r.lado());
					if (k.tipo() == Tipo.CORTADA) {
						assertTrue(r == null || ar >= r.borda() + Estrada.TALUDE, k.nome() + ": a cortada mexeu na rodovia em " + c.x() + ", " + c.z());
						if (c.dono() && Math.abs(c.estacao() - z.sTrilho()) <= z.zona() + PlanoDaFerrovia.CORTADA_SO_LASTRO) {
							assertEquals(Estado.SO_LASTRO, c.estado(), k.nome() + ": o trilho não parou antes");
						}
						continue;
					}
					if (r == null || ar >= r.borda() + (k.tipo() == Tipo.POR_BAIXO ? 1 : 0)) {
						assertEquals(Cruza.NADA, c.cruza(), k.nome());
						continue;
					}
					tocadas++;
					assertTrue(z.contem(c.estacao()), k.nome() + ": mexeu na pista fora da zona, em " + c.x() + ", " + c.z());
					switch (k.tipo()) {
						case NIVEL -> {
							assertEquals(Cruza.PISTA, c.cruza(), k.nome());
							assertTrue(c.dono(), k.nome() + ": na pista, só o dono");
							assertEquals(PlanoDaFerrovia.naPista(r), c.extra(), k.nome() + ": a altura da pista");
							naPista++;
						}
						case POR_CIMA -> {
							assertEquals(Cruza.SOBRE, c.cruza());
							assertTrue(c.obra() == Obra.VIADUTO || c.obra() == Obra.TRELICA);
							assertTrue(c.tem(PlanoDaFerrovia.SEM_PILAR), k.nome() + ": pilar na pista");
							double topo = PerfilDoTrilho.degrau(r.altura());
							assertTrue(c.topoDaVia() >= 16 * (topo + PerfilDoTrilho.VAO_POR_CIMA) - 2, k.nome() + ": o viaduto baixo demais");
							sobre++;
						}
						case POR_BAIXO -> {
							assertEquals(Cruza.SOB_A_PONTE, c.cruza());
							assertTrue(Math.abs(c.lado()) <= PlanoDaFerrovia.OMBRO, k.nome() + ": a berma debaixo da ponte");
							assertEquals((int) Math.floor(r.altura()) - 2, c.extra(), k.nome() + ": o teto da limpeza");
							assertTrue(c.topoDaVia() + 16 * 5 <= 16 * ((int) Math.floor(r.altura()) - 1), k.nome() + ": sem os 5 de vão");
							assertEquals(k.obra() == null ? Obra.LEITO : k.obra(), c.obra(), k.nome() + ": a obra debaixo da ponte");
							assertFalse(c.tem(PlanoDaFerrovia.CAIDO) || c.tem(PlanoDaFerrovia.PARTIDO), k.nome() + ": vão caído debaixo da ponte");
							if (c.obra() == Obra.VIADUTO) {
								assertTrue(c.tem(PlanoDaFerrovia.SEM_PILAR), k.nome() + ": pilar na pista");
							}
							sob++;
						}
						default -> {
						}
					}
				}
				if (k.tipo() == Tipo.POR_BAIXO) {
					// sem buraco: toda coluna da coroa e do ombro do trilho na faixa da rodovia (mais 1) sai no plano
					Set<Long> noPlano = new HashSet<>();
					for (Coluna c : p.colunas()) {
						noPlano.add(Desenho.chave(c.x(), c.z()));
					}
					for (int lz = 0; lz < 16; lz++) {
						for (int lx = 0; lx < 16; lx++) {
							Rodovia r = rs == null ? null : rs[lz * 16 + lx];
							Posicao q = Povoados.posicao(k.trilho().trecho(), x0 + lx + 0.5, z0 + lz + 0.5);
							if (r == null || Math.abs(r.lado()) >= r.borda() + 1 || q == null || Math.abs(q.lado()) > PlanoDaFerrovia.OMBRO) {
								continue;
							}
							assertTrue(noPlano.contains(Desenho.chave(x0 + lx, z0 + lz)),
									k.nome() + ": um buraco na via debaixo da ponte, em " + (x0 + lx) + ", " + (z0 + lz));
							conferidasSob++;
						}
					}
				}
			}
			switch (k.tipo()) {
				case NIVEL -> assertTrue(naPista >= 7, k.nome() + ": só " + naPista + " donos na pista");
				case POR_CIMA -> assertTrue(sobre > 20, k.nome());
				case POR_BAIXO -> {
					assertTrue(sob > 10, k.nome());
					assertEquals(conferidasSob, sob, k.nome() + ": as colunas debaixo da ponte");
				}
				default -> assertEquals(0, tocadas);
			}
			if (k.tipo() == Tipo.NIVEL) {
				assertTrue(sinais > 0, k.nome() + ": nenhuma peça da sinalização");
			} else {
				assertEquals(0, sinais, k.nome() + ": sinalização sem passagem de nível");
			}
			System.out.printf(Locale.ROOT, "[medida] passagem %s: %d colunas na faixa da rodovia (pista %d, por cima %d, debaixo da ponte %d), %d peças de sinalização por chunk%n",
					k.nome(), tocadas, naPista, sobre, sob, sinais);
		}
	}

	@Test
	void aRampaDoNivelNaoTemDegrau() {
		// a rodovia num aterro baixo (o asfalto 2 blocos acima do chão em volta): o trilho chega nela pela rampa
		Greide g = new Greide((x, z) -> Math.abs(x - 3000) < 6 ? 66 : 64);
		Trecho r = PerfilDoTrilhoTest.rodovia(35, 3000, -2000, 3000, 2000);
		Trilho t = PerfilDoTrilhoTest.reta(65, 65);
		List<Trecho> rods = List.of(r);
		FerroviaNoChao f = noChao(g, List.of(t), rods);
		ObrasDoTrilho o = f.obras(t);
		Zona z = o.zonas().get(0);
		assertEquals(Tipo.NIVEL, z.tipo());
		int maior = 0;
		Integer antes = null;
		for (int x = (int) (z.sTrilho() - z.zona()); x <= z.sTrilho() + z.zona(); x++) {
			int cx = Math.floorDiv(x, 16);
			Coluna dono = null;
			for (Coluna c : plano(f, rods, cx, 0).colunas()) {
				if (c.x() == x && c.z() == 0) {
					dono = c;
				}
			}
			assertNotNull(dono, "sem o dono em " + x);
			int topo = dono.cruza() == Cruza.PISTA ? 16 * ((dono.extra() >> 2) + 1) + ((dono.extra() & 3) == 1 ? 8 : 0) : dono.topoDaVia();
			if (antes != null) {
				maior = Math.max(maior, Math.abs(topo - antes));
			}
			antes = topo;
		}
		// o maior é o meio bloco da própria pista: a laje da pista contra o acostamento, que é de bloco inteiro (Estrada); a
		// rampa em si sobe de 2 em 2 px
		assertTrue(maior <= 8, "um degrau de " + maior + " px ao longo da rampa");
		System.out.printf(Locale.ROOT, "[medida] a rampa da passagem de nível: o maior degrau entre donos vizinhos, %d px%n", maior);
	}
}
