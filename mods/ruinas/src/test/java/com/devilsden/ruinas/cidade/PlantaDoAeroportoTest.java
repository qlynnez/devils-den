package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Coisa;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Cratera;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Lugar;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Objeto;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Tinta;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Aeroportos.Classe;
import com.devilsden.ruinas.povoado.Aeroportos.Medidas;
import com.devilsden.ruinas.povoado.Aeroportos.Sitio;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * A planta do aeroporto (M4A1d) confere com o desenho do estudo e com o contrato do plano: os números das cabeceiras se
 * leem do pouso e diferem 18, o piano tem 8 ou 12 faixas, os lotes ficam dentro da cerca sem encostar nas ruas nem nas
 * faixas da pista e da taxiway, as crateras e a mobília fogem dos lotes e das ruas, o chão é H dentro da cerca e volta ao
 * natural em 48, o acesso chega na porta em H e a rua do encontro na metrópole fica presa na altura dele (também pedido
 * primeiro pelo Rodovias, e com 8 threads pedindo a planta da metrópole), a ordem dos chunks não muda nada, o caído tem o
 * comprimento da planta, e o estrago (as crateras, o hangar desabado, a torre partida, as dunas) aparece na proporção do
 * desenho. O chão é de mentira (ondulado): os números do jogo saem do /dd aeroporto contar.
 */
class PlantaDoAeroportoTest {
	private static final long SAL = 11;
	private static final int LADO = 98304;
	private static final double[] PESOS = {25, 25, 25, 25};
	private static Mundo mundo;

	/** Um mundo de teste: os povoados (com os vulcões), a ferrovia, os aeroportos, o greide de mentira e as plantas. */
	record Mundo(Povoados povoados, Ferrovias ferrovias, Aeroportos aeroportos, Greide greide, Desgaste desgaste,
			List<PlantaDoAeroporto> plantas, AtomicInteger medidas) {
	}

	static int chao(int x, int z) {
		return 66 + (int) Math.round(6 * Math.sin(x / 310.0) + 4 * Math.cos(z / 260.0) + 2 * Math.sin((x + z) / 90.0));
	}

	static Povoados povoados(long sal) {
		return new Povoados(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(sal, x, z));
	}

	static Ferrovias.Vulcoes vulcoes(long sal) {
		return (x0, z0, x1, z1) -> {
			List<double[]> c = new ArrayList<>();
			for (int cx = (int) Math.floor(x0 / Vulcoes.CELULA); cx <= (int) Math.floor(x1 / Vulcoes.CELULA); cx++) {
				for (int cz = (int) Math.floor(z0 / Vulcoes.CELULA); cz <= (int) Math.floor(z1 / Vulcoes.CELULA); cz++) {
					Vulcoes.Centro v = Vulcoes.centroDaCelula(sal, cx, cz);
					c.add(new double[] {v.x() + 0.5, v.z() + 0.5});
				}
			}
			return c;
		};
	}

	/** Um mundo novo (instâncias novas de tudo), com as plantas dos primeiros 'quantos' aeroportos da área. */
	static Mundo mundo(int quantos) {
		Povoados p = povoados(SAL);
		AtomicInteger medidas = new AtomicInteger();
		Greide g = new Greide((x, z) -> {
			medidas.incrementAndGet();
			return chao(x, z);
		});
		Ferrovias f = new Ferrovias(p, (x, z) -> chao(x, z), vulcoes(SAL));
		Aeroportos a = new Aeroportos(p, f, vulcoes(SAL));
		Desgaste d = new Desgaste(p);
		List<PlantaDoAeroporto> plantas = new ArrayList<>();
		for (int cx = 0; cx < LADO / Povoados.CELULA_METROPOLE && plantas.size() < quantos; cx++) {
			for (int cz = 0; cz < LADO / Povoados.CELULA_METROPOLE && plantas.size() < quantos; cz++) {
				Povoado m = p.metropoleDaCelula(cx, cz);
				Sitio s = m == null ? null : a.sitio(m);
				if (s != null) {
					plantas.add(PlantaDoAeroporto.de(s, p, f, g, d, PESOS));
				}
			}
		}
		return new Mundo(p, f, a, g, d, plantas, medidas);
	}

	@BeforeAll
	static void preparar() {
		long inicio = System.nanoTime();
		mundo = mundo(14);
		System.out.printf(Locale.ROOT, "[medida] %d aeroportos do mundo %d em %.1f s%n", mundo.plantas().size(), SAL, (System.nanoTime() - inicio) / 1e9);
		for (PlantaDoAeroporto p : mundo.plantas()) {
			System.out.println("[medida]   " + p);
		}
	}

	// ------------------------------------------------------------------------------------------------ a pista
	@Test
	void osNumerosDasCabeceirasSeLeemDoPousoEDiferem18() {
		for (PlantaDoAeroporto p : mundo.plantas()) {
			Sitio s = p.sitio();
			int[] n = p.numeros();
			assertEquals(18, Math.floorMod(n[1] - n[0], 36), "as duas pontas diferem 18: " + p);
			// quem pousa na ponta −u anda para +u: o rumo dele (bússola: 0 norte, 90 leste) bate com o número (± a declinação)
			int[] mais = s.noMundo(1, 0);
			double rumo = (Math.toDegrees(Math.atan2(mais[0], -mais[1])) + 360) % 360;
			int esperado = (int) Math.round(rumo / 10);
			int dif = Math.floorMod(n[0] - (esperado == 0 ? 36 : esperado) + 18, 36) - 18;
			assertTrue(Math.abs(dif) <= 1, "o número " + n[0] + " para o rumo " + rumo + ": " + p);
			// e se lê: refaz o desenho pelo lado do piloto, no mundo (a esquerda de quem anda para (hx, hz) é (hz, −hx))
			for (int ponta = -1; ponta <= 1; ponta += 2) {
				int[] h = s.noMundo(-ponta, 0);
				int[] esquerdaDoMundo = {h[1], -h[0]};
				int numero = ponta < 0 ? n[0] : n[1];
				String lido = ler(p, ponta, esquerdaDoMundo);
				assertEquals(String.format(Locale.ROOT, "%02d", numero), lido, "a cabeceira " + ponta + " de " + p);
			}
		}
	}

	/**
	 * Lê os dois dígitos pintados na cabeceira 'ponta' (−1: a do lado −u), como o piloto que pousa ali os vê: a linha de cima
	 * longe da cabeceira, a coluna da esquerda do lado 'esquerda' do mundo. Compara cada dígito com os 10 da fonte.
	 */
	private static String ler(PlantaDoAeroporto p, int ponta, int[] esquerda) {
		Sitio s = p.sitio();
		Medidas m = s.medidas();
		boolean grande = s.classe() == Classe.INTERNACIONAL;
		int topo = grande ? 61 : 56;
		int largura = grande ? 8 : 5;
		int perto = grande ? 4 : 3;
		StringBuilder texto = new StringBuilder();
		for (int qual = 0; qual < 2; qual++) {
			boolean[][] desenho = new boolean[9][5];
			for (int a = 48; a <= topo; a++) {
				int u = ponta * (m.lp() / 2 - a);
				for (int v = -m.meia() + 1; v < m.meia(); v++) {
					int x = s.x(u, v);
					int z = s.z(u, v);
					int x0 = s.x(u, 0);
					int z0 = s.z(u, 0);
					// quanto a coluna fica à esquerda do eixo, no mundo
					int p2 = (x - x0) * esquerda[0] + (z - z0) * esquerda[1];
					int c;
					if (qual == 0 && p2 >= perto && p2 < perto + largura) {
						c = (perto + largura - 1 - p2) * 5 / largura;
					} else if (qual == 1 && p2 <= -perto && p2 > -perto - largura) {
						c = (-perto - p2) * 5 / largura;
					} else {
						continue;
					}
					int linha = (topo - a) * 9 / (topo - 48 + 1);
					if (p.tintaDaPista(u, v) == Tinta.BRANCA) {
						desenho[linha][c] = true;
					}
				}
			}
			int achado = -1;
			for (int d = 0; d < 10; d++) {
				boolean igual = true;
				for (int linha = 0; linha < 9 && igual; linha++) {
					for (int c = 0; c < 5 && igual; c++) {
						igual = desenho[linha][c] == (PlantaDoAeroporto.DIGITO[d][linha].charAt(c) == '#');
					}
				}
				if (igual) {
					achado = d;
				}
			}
			texto.append(achado < 0 ? "?" : Integer.toString(achado));
		}
		return texto.toString();
	}

	@Test
	void oPianoTemOitoOuDozeFaixas() {
		for (PlantaDoAeroporto p : mundo.plantas()) {
			Medidas m = p.sitio().medidas();
			int u = -m.lp() / 2 + 20;
			int faixas = 0;
			boolean antes = false;
			for (int v = -m.meia() + 1; v < m.meia(); v++) {
				boolean branca = p.tintaDaPista(u, v) == Tinta.BRANCA;
				if (branca && !antes) {
					faixas++;
				}
				antes = branca;
			}
			assertEquals(p.sitio().classe() == Classe.INTERNACIONAL ? 12 : 8, faixas, "o piano de " + p);
		}
	}

	// ------------------------------------------------------------------------------------------ os lotes e as ruas
	@Test
	void osLotesFicamDentroDaCercaLongeDasRuasEDasFaixas() {
		int lotes = 0;
		for (PlantaDoAeroporto p : mundo.plantas()) {
			Medidas m = p.sitio().medidas();
			List<int[]> l = p.lotes();
			int borda = m.meia() + m.acostamento();
			int[] taxi = p.taxiway();
			for (int i = 0; i < l.size(); i++) {
				int[] a = l.get(i);
				assertTrue(a[0] > -m.meiaU() && a[2] < m.meiaU() && a[1] > m.vFundo() && a[3] < m.vFrente(), "lote fora da cerca em " + p);
				assertTrue(a[1] > borda, "lote na pista em " + p);
				assertTrue(a[1] > m.vTaxi() + m.meiaTaxi() + m.acostamentoTaxi() || a[2] < taxi[0] || a[0] > taxi[1], "lote na taxiway em " + p);
				for (int j = i + 1; j < l.size(); j++) {
					int[] b = l.get(j);
					assertFalse(a[0] <= b[2] + 1 && b[0] <= a[2] + 1 && a[1] <= b[3] + 1 && b[1] <= a[3] + 1, "lotes colados em " + p);
				}
				for (int u = a[0]; u <= a[2]; u += 2) {
					for (int v = a[1]; v <= a[3]; v += 2) {
						assertFalse(p.pertoDeRua(u, v, 1), "lote na rua em " + p);
					}
				}
				lotes++;
			}
			// os prédios que todo aeroporto tem: o terminal e um hangar ao menos; a torre no internacional
			assertTrue(p.predios().stream().anyMatch(q -> q.tipo() == Tipo.TERMINAL), "sem terminal: " + p);
			assertTrue(p.predios().stream().anyMatch(q -> q.tipo() == Tipo.HANGAR), "sem hangar: " + p);
			if (p.sitio().classe() == Classe.INTERNACIONAL) {
				assertTrue(p.predios().stream().anyMatch(q -> q.tipo() == Tipo.TORRE_DE_CONTROLE), "sem torre: " + p);
			}
			// as ruas na altura H
			for (Trecho t : p.ruas()) {
				assertEquals(p.altura(), mundo.greide().altura(t, t.comprimento() / 2), 1e-9);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d lotes em %d aeroportos%n", lotes, mundo.plantas().size());
	}

	@Test
	void asCraterasEAMobiliaFogemDosLotesEDasRuas() {
		int crateras = 0;
		int objetos = 0;
		for (PlantaDoAeroporto p : mundo.plantas()) {
			Sitio s = p.sitio();
			for (Cratera c : p.crateras()) {
				int u = s.u((int) Math.floor(c.x()), (int) Math.floor(c.z()));
				int v = s.v((int) Math.floor(c.x()), (int) Math.floor(c.z()));
				assertFalse(p.pertoDeLote(u, v, (int) Math.ceil(c.raio()) + 2), "cratera num lote em " + p);
				assertFalse(p.pertoDeRua(u, v, c.raio() + 5), "cratera na rua em " + p);
				assertTrue(s.dentro((int) Math.floor(c.x()), (int) Math.floor(c.z())), "cratera fora da cerca em " + p);
				crateras++;
			}
			for (Objeto o : p.objetos()) {
				int u = s.u(o.x(), o.z());
				int v = s.v(o.x(), o.z());
				assertFalse(p.pertoDeLote(u, v, 0), o + " num lote em " + p);
				if (!o.fora()) {
					assertFalse(p.pertoDeRua(u, v, 0), o + " na rua em " + p);
					assertTrue(s.dentro(o.x(), o.z()), o + " fora da cerca em " + p);
				}
				objetos++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d crateras e %d objetos em %d aeroportos%n", crateras, objetos, mundo.plantas().size());
	}

	// ----------------------------------------------------------------------------------------------- o chão
	@Test
	void oChaoEHDentroDaCercaEVoltaAoNaturalEm48() {
		for (PlantaDoAeroporto p : mundo.plantas()) {
			Sitio s = p.sitio();
			int[] c = s.cerca();
			int h = p.altura();
			// uma linha que atravessa a cerca, com o natural 30 acima de H: os vizinhos não passam de 2 de diferença
			int z = (c[1] + c[3]) / 2;
			int antes = Integer.MIN_VALUE;
			for (int x = c[0] - 80; x <= c[0] + 40; x++) {
				int alvo = p.alvo(x, z, h + 30);
				if (s.dentro(x, z)) {
					assertEquals(h, alvo);
				} else if (s.distanciaACerca(x + 0.5, z + 0.5) >= Aeroportos.MISTURA) {
					assertEquals(h + 30, alvo);
				}
				if (antes != Integer.MIN_VALUE) {
					assertTrue(Math.abs(alvo - antes) <= 2, "degrau de " + (alvo - antes) + " em " + p);
				}
				antes = alvo;
			}
		}
	}

	// ----------------------------------------------------------------------------------------------- o acesso
	@Test
	void oAcessoChegaNaPortaEmHEPrendeARuaDoEncontro() {
		int presas = 0;
		int jaPresas = 0;
		for (PlantaDoAeroporto p : mundo.plantas()) {
			Trecho acesso = p.acesso();
			assertEquals(p.altura(), mundo.greide().alturaDoNo(acesso.a()), 1e-9, "a porta em H");
			assertEquals(p.altura(), mundo.greide().altura(acesso, 0), 1e-9, "o asfalto na porta em H");
			Povoado metro = p.sitio().metropole();
			int r = metro.raio() + 32;
			List<Trecho> rodovias = new ArrayList<>(mundo.povoados().trechosPerto(metro.x() - r, metro.z() - r, metro.x() + r, metro.z() + r, 0));
			int daRede = rodovias.size();
			rodovias.add(acesso);
			PlantaDaMetropole planta = PlantaDaMetropole.de(metro, mundo.povoados(), mundo.greide(), rodovias, PESOS);
			double[] pe = planta.rodoviaConstruida(acesso);
			assertNotNull(pe, "o acesso não achou a primeira rua de " + metro);
			assertEquals(0, pe[0], 1e-9);
			double[] ponto = Povoados.pontoNaEstacao(acesso, pe[1]);
			double h = mundo.greide().altura(acesso, pe[1]);
			// a rua do encontro: a que passa no ponto; as duas esquinas dela na altura do acesso ali (se nenhuma rodovia da rede
			// a prendeu antes)
			Trecho rua = null;
			double melhor = Double.MAX_VALUE;
			for (Trecho t : planta.ruas()) {
				Povoados.Posicao q = Povoados.posicao(t, ponto[0], ponto[1]);
				if (q != null && Math.abs(q.lado()) < melhor) {
					melhor = Math.abs(q.lado());
					rua = t;
				}
			}
			assertNotNull(rua);
			boolean presaPelaRede = false;
			for (int k = 0; k < daRede; k++) {
				double[] outra = planta.rodoviaConstruida(rodovias.get(k));
				if (outra == null) {
					continue;
				}
				Trecho t = rodovias.get(k);
				double[] q = Povoados.pontoNaEstacao(t, t.b().equals(metro) ? outra[1] : outra[0]);
				Povoados.Posicao pr = Povoados.posicao(rua, q[0], q[1]);
				presaPelaRede |= pr != null && Math.abs(pr.lado()) < 1 && pr.estacao() > -1 && pr.estacao() < rua.comprimento() + 1;
			}
			if (presaPelaRede) {
				jaPresas++;
			} else {
				assertEquals(h, mundo.greide().alturaDoNo(rua.a()), 1e-6, "a esquina A da rua do encontro de " + metro);
				assertEquals(h, mundo.greide().alturaDoNo(rua.b()), 1e-6, "a esquina B da rua do encontro de " + metro);
				presas++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d ruas do encontro presas na altura do acesso, %d já presas por uma rodovia da rede%n", presas, jaPresas);
		assertEquals(0, jaPresas, "a mesma rua presa por uma rodovia e pelo acesso");
	}

	@Test
	void oPerfilDoAcessoNaoDependeDaOrdem() {
		Mundo outro = mundo(4);
		for (int i = 0; i < outro.plantas().size(); i++) {
			PlantaDoAeroporto a = mundo.plantas().get(i);
			PlantaDoAeroporto b = outro.plantas().get(i);
			assertEquals(a.acesso().semente(), b.acesso().semente());
			// no outro mundo, a planta da metrópole antes de perguntar o perfil
			Povoado metro = b.sitio().metropole();
			int r = metro.raio() + 32;
			List<Trecho> rodovias = new ArrayList<>(outro.povoados().trechosPerto(metro.x() - r, metro.z() - r, metro.x() + r, metro.z() + r, 0));
			rodovias.add(b.acesso());
			PlantaDaMetropole.de(metro, outro.povoados(), outro.greide(), rodovias, PESOS);
			for (double s = 0; s <= a.acesso().comprimento(); s += 7) {
				assertEquals(mundo.greide().altura(a.acesso(), s), outro.greide().altura(b.acesso(), s), 1e-9, "o perfil do acesso em " + s);
			}
		}
	}

	/** Uma instância nova do Rodovias com o chão de mentira (os estilos direto: o Piso lê os blocos, que pedem o Minecraft). */
	static Rodovias rodovias() {
		return new Rodovias(povoados(SAL), PlantaDoAeroportoTest::chao, vulcoes(SAL), (x, z) -> PESOS);
	}

	/**
	 * A crítica 3.2 pelo caminho do jogo: numa instância nova do Rodovias, a primeira pergunta é a do chunk da porta (a da
	 * Estrada e a da Frota: o trechosPerto, as regiões com os acessos), e o asfalto do acesso ali já sai em H. O controle:
	 * noutra instância, o perfil do acesso do sítio pedido direto, antes da planta, sai do chão e não de H (é o que este
	 * teste pega se o acesso voltar a sair de fora da planta).
	 */
	@Test
	void oAcessoPedidoPeloRodoviasAntesDaPlantaJaSaiEmH() {
		int n = Math.min(4, mundo.plantas().size());
		int foraDeH = 0;
		for (int i = 0; i < n; i++) {
			PlantaDoAeroporto p = mundo.plantas().get(i);
			Povoado metro = p.sitio().metropole();
			Povoado porta = p.acesso().a();
			int x0 = Math.floorDiv(porta.x(), 16) * 16;
			int z0 = Math.floorDiv(porta.z(), 16) * 16;
			Rodovias r = rodovias();
			Trecho acesso = null;
			for (Trecho t : r.trechosPerto(x0, z0, x0 + 15, z0 + 15)) {
				if (t.semente() == p.acesso().semente()) {
					acesso = t;
				}
			}
			assertNotNull(acesso, "o acesso no chunk da porta de " + p);
			assertEquals(p.altura(), r.greide().altura(acesso, 0), 1e-9, "o asfalto na porta, pedido primeiro pelo Rodovias, em " + p);
			assertEquals(p.altura(), r.greide().alturaDoNo(acesso.a()), 1e-9);
			assertEquals(p.altura(), r.aeroportos().planta(metro).altura());
			// o controle: o acesso direto do sítio, antes da planta
			Rodovias errado = rodovias();
			Sitio s = errado.aeroportos().aeroportos().sitio(metro);
			double antes = errado.greide().altura(s.acesso(), 0);
			foraDeH += Math.abs(antes - p.altura()) > 0.5 ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] o acesso pedido primeiro pelo Rodovias: %d de %d em H; o controle (o perfil antes da planta): %d fora de H%n",
				n, n, foraDeH);
		assertTrue(foraDeH > 0, "o controle: o perfil pedido antes da planta tem de sair fora de H em algum aeroporto");
	}

	/**
	 * A crítica 3.3: 8 threads pedindo, cada uma numa ordem, a planta da metrópole com aeroporto, a sinalização dela, a
	 * lista de rodovias dela, a planta do aeroporto e os trechos do chunk da porta e do centro. Nada de "Recursive update"
	 * nem de trava, a mesma planta em todas, e a porta em H.
	 */
	@Test
	void oitoThreadsPedemAPlantaDaMetropoleComAeroporto() throws Exception {
		PlantaDoAeroporto p = mundo.plantas().get(0);
		Povoado metro = p.sitio().metropole();
		Povoado porta = p.acesso().a();
		Rodovias r = rodovias();
		int threads = 8;
		ExecutorService pool = Executors.newFixedThreadPool(threads);
		CountDownLatch largada = new CountDownLatch(1);
		List<Future<PlantaDaMetropole>> fins = new ArrayList<>();
		long inicio = System.nanoTime();
		PlantaDaMetropole primeira;
		try {
			for (int k = 0; k < threads; k++) {
				int ordem = k;
				fins.add(pool.submit(() -> {
					largada.await();
					List<Runnable> pedidos = new ArrayList<>();
					pedidos.add(() -> r.plantaDaMetropole(metro));
					pedidos.add(() -> r.sinalizacao(metro));
					pedidos.add(() -> r.trechosPerto(porta.x(), porta.z(), porta.x() + 15, porta.z() + 15));
					pedidos.add(() -> r.trechosPerto(metro.x(), metro.z(), metro.x() + 15, metro.z() + 15));
					pedidos.add(() -> r.aeroportos().planta(metro));
					pedidos.add(() -> r.rodoviasDaCidade(metro));
					Collections.rotate(pedidos, ordem);
					if (ordem % 2 == 1) {
						Collections.reverse(pedidos);
					}
					for (Runnable pedido : pedidos) {
						pedido.run();
					}
					return r.plantaDaMetropole(metro);
				}));
			}
			largada.countDown();
			primeira = fins.get(0).get(5, TimeUnit.MINUTES);
			for (Future<PlantaDaMetropole> f : fins) {
				assertTrue(primeira == f.get(5, TimeUnit.MINUTES), "a mesma planta da metrópole em todas as threads");
			}
		} finally {
			pool.shutdownNow();
		}
		Trecho acesso = r.aeroportos().acesso(metro);
		assertNotNull(primeira.rodoviaConstruida(acesso), "o acesso na planta da metrópole");
		assertEquals(p.altura(), r.greide().altura(acesso, 0), 1e-9, "a porta em H");
		System.out.printf(Locale.ROOT, "[medida] 8 threads na metrópole com aeroporto: %.1f s, a mesma planta em todas%n", (System.nanoTime() - inicio) / 1e9);
	}

	// --------------------------------------------------------------------------------------- os lugares de avião
	@Test
	void osLugaresDeAviaoFicamNoPatioENosHangares() {
		for (PlantaDoAeroporto p : mundo.plantas()) {
			Sitio s = p.sitio();
			Medidas m = s.medidas();
			int posicoes = 0;
			for (Lugar l : p.lugaresDeAviao()) {
				int u = s.u((int) Math.floor(l.x()), (int) Math.floor(l.z()));
				int v = s.v((int) Math.floor(l.x()), (int) Math.floor(l.z()));
				assertTrue(s.dentro((int) Math.floor(l.x()), (int) Math.floor(l.z())), "lugar fora da cerca em " + p);
				switch (l.onde()) {
					case POSICAO -> {
						posicoes++;
						assertTrue(v > m.vTaxi() && v < m.vTerminal0() && Math.abs(u - s.uT()) <= m.la() / 2, "posição fora do pátio em " + p);
						// o nariz para o terminal (+v)
						int[] mais = s.noMundo(0, 1);
						double rumo = Math.toRadians(l.rumo());
						assertEquals(mais[0], -Math.sin(rumo), 1e-9);
						assertEquals(mais[1], Math.cos(rumo), 1e-9);
					}
					case HANGAR -> assertTrue(p.pertoDeLote(u, v, 0), "lugar de hangar fora do hangar em " + p);
					case PISTA -> assertEquals(0, v);
					default -> {
					}
				}
			}
			assertEquals(m.posicoes(), posicoes);
		}
	}

	// ------------------------------------------------------------------------------------------- a ordem dos chunks
	@Test
	void aOrdemDosChunksNaoMudaNada() {
		Mundo outro = mundo(2);
		for (int i = 0; i < outro.plantas().size(); i++) {
			PlantaDoAeroporto a = mundo.plantas().get(i);
			PlantaDoAeroporto b = outro.plantas().get(i);
			int[] c = a.sitio().alcance();
			List<int[]> chunks = new ArrayList<>();
			for (int cx = Math.floorDiv(c[0], 16); cx <= Math.floorDiv(c[2], 16); cx += 3) {
				for (int cz = Math.floorDiv(c[1], 16); cz <= Math.floorDiv(c[3], 16); cz += 3) {
					chunks.add(new int[] {cx, cz});
				}
			}
			Collections.shuffle(chunks, new Random(3));
			int colunas = 0;
			for (int[] ch : chunks) {
				int x0 = ch[0] * 16;
				int z0 = ch[1] * 16;
				assertEquals(a.objetosEm(x0, z0, x0 + 15, z0 + 15), b.objetosEm(x0, z0, x0 + 15, z0 + 15));
				for (int x = x0; x < x0 + 16; x++) {
					for (int z = z0; z < z0 + 16; z++) {
						assertEquals(a.superficie(x, z), b.superficie(x, z));
						assertEquals(a.cerca(x, z), b.cerca(x, z));
						assertEquals(a.alvo(x, z, chao(x, z)), b.alvo(x, z, chao(x, z)));
						assertEquals(a.duna(x, z, true), b.duna(x, z, true), 0);
						int[] ca = a.crateraEm(x, z);
						int[] cb = b.crateraEm(x, z);
						assertEquals(ca == null ? null : java.util.Arrays.toString(ca), cb == null ? null : java.util.Arrays.toString(cb));
						// o acidente de avião (M4A2e1): a marca, o chão do aeroporto e o dos destroços
						assertEquals(a.marca(x, z), b.marca(x, z));
						assertEquals(a.noChao(x, z), b.noChao(x, z));
						assertEquals(java.util.Arrays.toString(a.chaoDoDestroco(x, z)), java.util.Arrays.toString(b.chaoDoDestroco(x, z)));
						colunas++;
					}
				}
			}
			assertEquals(a.predios(), b.predios());
			assertEquals(a.explosoes(), b.explosoes());
			assertEquals(a.acidentes(), b.acidentes());
			assertEquals(a.lugaresDeAviao(), b.lugaresDeAviao());
			System.out.printf(Locale.ROOT, "[medida] a ordem dos chunks: %d chunks embaralhados, %d colunas iguais%n", chunks.size(), colunas);
		}
	}

	/**
	 * O caído (o mastro de luz e o poste da biruta) tem o comprimento decidido na planta: cada coluna do caminho é chão firme
	 * e livre em H pela conta (deitavel), nenhuma é de outro objeto nem de outro caído, e o comprimento não passa do inteiro.
	 * No mundo, cada chunk põe só o pedaço dele, sem parar no que o chunk vizinho viu (a ponta solta, a revisão de 07/10/2026).
	 */
	@Test
	void oCaidoTemOComprimentoDaPlantaENaoDoChunk() {
		int caidos = 0;
		int inteiros = 0;
		int colunas = 0;
		for (PlantaDoAeroporto p : mundo.plantas()) {
			Set<Long> tomadas = new HashSet<>();
			for (Objeto o : p.objetos()) {
				tomadas.add(chave(o.x(), o.z()));
			}
			for (Objeto o : p.objetos()) {
				if (o.inteiro() == 0) {
					assertEquals(0, o.deitado(), o + " em pé com o comprimento deitado");
					continue;
				}
				caidos++;
				assertTrue(o.deitado() >= 0 && o.deitado() <= o.inteiro(), o + " em " + p);
				inteiros += o.deitado() == o.inteiro() ? 1 : 0;
				int[] d = PlantaDoAeroporto.passo(o.rumo());
				for (int i = 1; i <= o.deitado(); i++) {
					int x = o.x() + d[0] * i;
					int z = o.z() + d[1] * i;
					assertTrue(p.deitavel(x, z), o + " deitado numa coluna que não serve, em " + p);
					assertTrue(tomadas.add(chave(x, z)), o + " deitado em cima de outro objeto, em " + p);
					colunas++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d caídos em %d aeroportos: %d deitados inteiros, %d cortados pela conta, %d colunas deitadas%n", caidos,
				mundo.plantas().size(), inteiros, caidos - inteiros, colunas);
		assertTrue(caidos > 0, "nenhum caído na amostra");
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/**
	 * As juntas em toda parte (o pedido do dono de 07/10/2026: "O bloco de poste horizontal não se liga ao vertical"): os postes
	 * da mobília (o mastro de luz, o da biruta, o de aproximação) saem das peças da planta (PlantaDoAeroporto.pecas) com a
	 * regra dos postes da rua. Por aeroporto, numa grade só (com o chão firme em H pela conta, firmeEmH, e o natural fora da
	 * cerca), a conferência (ConferenciaDasJuntas): a coroa do mastro inteiro com cada luminária pendurada na ponta de um braço
	 * que sai da cruz; o toco com as lascas no alto do partido; o caído no chão, com o pé partido encostado no toco e a
	 * luminária caída na ponta do deitado inteiro; nenhuma peça em cima da de outro objeto. E o chunk de cada peça vê o objeto
	 * (objetosEm: a coroa passa para o vizinho), e o toco da cerca tem as lascas.
	 */
	@Test
	void osPostesDoAeroportoSaemComAsJuntasDosPostesDaRua() {
		java.util.Map<String, Integer> medida = new java.util.TreeMap<>();
		for (PlantaDoAeroporto p : mundo.plantas()) {
			int h = p.altura();
			com.devilsden.ruinas.estrada.ConferenciaDasJuntas g = new com.devilsden.ruinas.estrada.ConferenciaDasJuntas();
			java.util.Map<Long, Objeto> dono = new java.util.HashMap<>();
			for (Objeto o : p.objetos()) {
				if (o.coisa() == Coisa.LUZ || o.coisa() == Coisa.TAMBOR || o.coisa() == Coisa.PNEUS) {
					continue;
				}
				int chao = o.fora() ? chao(o.x(), o.z()) : h;
				int alto = o.coisa() != Coisa.APROXIMACAO ? o.altura() : o.estado() == 0 ? Math.max(chao + 3, h + 3) - chao - 1 : 1 + ((o.x() + o.z()) & 1);
				boolean coroa = o.coisa() == Coisa.MASTRO && o.estado() == 0;
				if (coroa && !p.firmeEmH(o.x(), o.z())) {
					// a conta diz que o pé não é firme em H: o mastro não fica de pé (nem a coroa no chunk vizinho)
					medida.merge("mastros inteiros sem chão firme (não nascem)", 1, Integer::sum);
					continue;
				}
				List<com.devilsden.ruinas.estrada.PostesDeLuz.Peca> pecas = PlantaDoAeroporto.pecas(o, alto);
				assertFalse(pecas.isEmpty(), "sem peças: " + o);
				for (com.devilsden.ruinas.estrada.PostesDeLuz.Peca c : pecas) {
					int x = o.x() + c.dx();
					int z = o.z() + c.dz();
					int y = chao + 1 + c.dy();
					Objeto outro = dono.put(((long) x << 40) ^ ((long) (y & 0xFFFF) << 24) ^ (z & 0xFFFFFFL), o);
					assertTrue(outro == null, "duas peças no mesmo lugar: " + o + " e " + outro);
					g.por(o.x(), chao + 1, o.z(), c);
					// o chão debaixo das peças deitadas (no pé do poste, o chão firme da conta ou o natural de fora)
					if (c.dy() == 0 && (o.fora() || p.firmeEmH(x, z))) {
						g.por(x, chao, z, com.devilsden.ruinas.estrada.ConferenciaDasJuntas.Tipo.CHAO);
					}
					// o chunk da peça vê o objeto
					int x0 = Math.floorDiv(x, 16) * 16;
					int z0 = Math.floorDiv(z, 16) * 16;
					assertTrue(p.objetosEm(x0, z0, x0 + 15, z0 + 15).contains(o), "o chunk de uma peça não vê o objeto: " + o + " em " + x + "," + z);
				}
				if (o.coisa() == Coisa.BIRUTA && o.estado() != 3 || o.coisa() == Coisa.APROXIMACAO && o.estado() == 0) {
					g.por(o.x(), chao + 1 + alto, o.z(), com.devilsden.ruinas.estrada.ConferenciaDasJuntas.Tipo.TOPO);
				}
				com.devilsden.ruinas.estrada.ConferenciaDasJuntas.Celula alto1 = g.em(o.x(), chao + alto, o.z());
				String nome = o.coisa().name().toLowerCase(Locale.ROOT) + "_" + o.estado();
				medida.merge(nome, 1, Integer::sum);
				// a de aproximação caída: no caminho do acidente de avião (M4A2e1)
				boolean caido = o.coisa() == Coisa.MASTRO && o.estado() == 2 || o.coisa() == Coisa.BIRUTA && o.estado() == 3
						|| o.coisa() == Coisa.APROXIMACAO && o.estado() == 2;
				boolean partido = o.coisa() == Coisa.MASTRO && o.estado() == 1 || o.coisa() == Coisa.APROXIMACAO && o.estado() == 1;
				if (coroa) {
					assertEquals(com.devilsden.ruinas.estrada.JuntasDoPoste.Forma.CRUZ, alto1.forma(), "o alto do mastro inteiro sem a coroa: " + o);
					long luminarias = pecas.stream().filter(c -> c.parte() == com.devilsden.ruinas.estrada.PostesDeLuz.Parte.LUMINARIA).count();
					long pontas = pecas.stream().filter(c -> c.forma() == com.devilsden.ruinas.estrada.JuntasDoPoste.Forma.PONTA).count();
					assertEquals((o.jeito() & 1) != 0 ? 4 : 2, pontas, "as pontas da coroa: " + o);
					medida.merge("coroas de " + pontas / 2 + " barra(s)", 1, Integer::sum);
					medida.merge("abraçadeiras vazias (a luminária caiu)", (int) (pontas - luminarias), Integer::sum);
				} else if (partido) {
					assertEquals(com.devilsden.ruinas.estrada.JuntasDoPoste.Forma.TOCO, alto1.forma(), "o partido sem as lascas: " + o);
				} else if (caido) {
					com.devilsden.ruinas.estrada.ConferenciaDasJuntas.Celula pe = g.em(o.x(), chao + 1, o.z());
					assertEquals(com.devilsden.ruinas.estrada.JuntasDoPoste.Forma.TOCO, pe.forma(), "o caído sem o toco: " + o);
					assertEquals(o.rumo(), pe.rumo(), "as lascas do toco do caído: " + o);
					boolean comLuminaria = pecas.stream().anyMatch(c -> c.parte() == com.devilsden.ruinas.estrada.PostesDeLuz.Parte.LUMINARIA_CAIDA);
					assertEquals(o.coisa() == Coisa.MASTRO && o.deitado() == o.inteiro(), comLuminaria, "a luminária caída na ponta: " + o);
					medida.merge(comLuminaria ? "caídos com a luminária na ponta" : "caídos sem ela", 1, Integer::sum);
				}
			}
			List<String> defeitos = g.defeitos();
			assertEquals(List.of(), defeitos, "as juntas dos postes de " + p);
			g.contagem().forEach((k, n) -> medida.merge("peça " + k, n, Integer::sum));
			// o toco da cerca: as lascas no trecho só com os tocos; o poste inteiro, sem
			Medidas m = p.sitio().medidas();
			Sitio s = p.sitio();
			for (int u = -m.meiaU(); u <= m.meiaU(); u++) {
				for (int v : new int[] {m.vFundo(), m.vFrente()}) {
					PlantaDoAeroporto.Cerca c = p.cerca(s.x(u, v), s.z(u, v));
					if (c != null && c.poste() > 0) {
						assertEquals(c.poste() == 1 && c.painel() == 0, c.toco(), "o toco da cerca: " + c);
						assertTrue(c.lascas() >= -1 && c.lascas() <= 3);
						medida.merge(c.toco() ? "postes da cerca partidos (com as lascas)" : "postes da cerca inteiros", 1, Integer::sum);
					}
				}
			}
		}
		System.out.println("[medida] os postes de " + mundo.plantas().size() + " aeroportos: " + medida);
		assertTrue(medida.getOrDefault("peça luminárias no braço", 0) > 20, medida.toString());
		assertTrue(medida.getOrDefault("peça caido_partido", 0) > 0 && medida.getOrDefault("peça toco", 0) > 0, medida.toString());
		assertTrue(medida.getOrDefault("postes da cerca partidos (com as lascas)", 0) > 0, medida.toString());
		assertFalse(medida.containsKey("peça luminárias no teto"), medida.toString());
	}

	// ---------------------------------------------------------------------------------------------- o estrago
	@Test
	void oEstragoAparecePorObjetoNaProporcaoDoDesenho() {
		// num mundo vazio (sem povoados nem ferrovia), 400 sítios sintéticos de cada classe e orientação
		Povoados vazio = new Povoados(77, (x, z) -> true);
		Ferrovias semTrem = new Ferrovias(vazio, (x, z) -> 64, Ferrovias.SEM_VULCOES);
		Greide g = new Greide((x, z) -> 64);
		Desgaste d = new Desgaste(vazio);
		Random r = new Random(17);
		int n = 400;
		int bombardeio = 0;
		int grande = 0;
		int hangares = 0;
		int desabados = 0;
		int torres = 0;
		int partidas = 0;
		int comPontes = 0;
		int crateras = 0;
		int[] faixasComDuna = new int[2];
		int[] faixas = new int[2];
		long inicio = System.nanoTime();
		for (int k = 0; k < n; k++) {
			PlantaDoAeroporto p = PlantaDoAeroporto.de(sintetico(r, vazio), vazio, semTrem, g, d, PESOS);
			Medidas m = p.sitio().medidas();
			boolean fileira = p.crateras().stream().filter(c -> c.tipo() == 0).count() > 0;
			bombardeio += fileira ? 1 : 0;
			grande += p.crateras().stream().anyMatch(c -> c.tipo() == 2) ? 1 : 0;
			crateras += p.crateras().size();
			for (Predio q : p.predios()) {
				if (q.tipo() == Tipo.HANGAR && q.largura() >= 24 && q.profundidade() >= 24) {
					hangares++;
					boolean desabou = false;
					for (Explosao e : p.explosoes()) {
						desabou |= e.raio() > 10 && q.contem((int) Math.floor(e.x()), (int) Math.floor(e.z()));
					}
					desabados += desabou ? 1 : 0;
				}
				if (q.tipo() == Tipo.TORRE_DE_CONTROLE) {
					torres++;
					boolean partida = false;
					for (Explosao e : p.explosoes()) {
						partida |= e.raio() == 4 && q.contem((int) Math.floor(e.x()), (int) Math.floor(e.z()));
					}
					partidas += partida ? 1 : 0;
				}
				if (q.tipo() == Tipo.TERMINAL && q.profundidade() + q.largura() > 0) {
					int fundo = p.sitio().emX() ? q.profundidade() : q.largura();
					comPontes += fundo > (p.sitio().classe() == Classe.INTERNACIONAL ? PrediosDoAeroporto.CORPO_INTERNACIONAL
							: PrediosDoAeroporto.CORPO_REGIONAL) ? 1 : 0;
				}
			}
			// as dunas: por faixa de 64 ao longo de u (no deserto e fora dele)
			for (int u = -m.meiaU() + 32; u < m.meiaU(); u += 64) {
				int x = p.sitio().x(u, 0);
				int z = p.sitio().z(u, 0);
				for (int arenoso = 0; arenoso < 2; arenoso++) {
					boolean tem = false;
					for (int du = -32; du < 32 && !tem; du += 2) {
						int[] passo = p.sitio().noMundo(du, 0);
						tem = p.duna(x + passo[0], z + passo[1], arenoso == 1) > 0;
					}
					faixas[arenoso]++;
					faixasComDuna[arenoso] += tem ? 1 : 0;
				}
			}
		}
		System.out.printf(Locale.ROOT,
				"[medida] %d aeroportos sintéticos em %.1f s: a fileira de crateras em %d (%.0f%%), a cratera grande em %d (%.0f%%), %.1f crateras por aeroporto;"
						+ " %d de %d hangares grandes desabados (%.0f%%), %d de %d torres partidas (%.0f%%), %d terminais com pontes; dunas em %.0f%% das"
						+ " faixas fora do deserto e %.0f%% no deserto%n",
				n, (System.nanoTime() - inicio) / 1e9, bombardeio, 100.0 * bombardeio / n, grande, 100.0 * grande / n, (double) crateras / n, desabados,
				hangares, 100.0 * desabados / hangares, partidas, torres, 100.0 * partidas / torres, comPontes, 100.0 * faixasComDuna[0] / faixas[0],
				100.0 * faixasComDuna[1] / faixas[1]);
		assertTrue(bombardeio > 0.6 * n && bombardeio < 0.8 * n, "fileiras: " + bombardeio);
		assertTrue(grande > 0.12 * n && grande < 0.28 * n, "grandes: " + grande);
		assertTrue(desabados > 0.2 * hangares && desabados < 0.4 * hangares, "desabados: " + desabados);
		assertTrue(partidas > 0.06 * torres && partidas < 0.2 * torres, "partidas: " + partidas);
		assertTrue(faixasComDuna[1] > faixasComDuna[0], "mais dunas no deserto");
	}

	/** Um sítio sintético (a metrópole em (0, 0), o aeroporto ao norte ou a oeste dela), com tudo sorteado. */
	static Sitio sintetico(Random r, Povoados p) {
		Classe c = r.nextBoolean() ? Classe.REGIONAL : Classe.INTERNACIONAL;
		Povoado m = new Povoado(Povoados.Tipo.METROPOLE, 0, 0, c == Classe.REGIONAL ? 495 : 512, r.nextLong());
		Medidas md = Medidas.de(c, r.nextDouble(), r.nextDouble());
		boolean emX = r.nextBoolean();
		int distancia = m.raio() + 300 + md.vFrente();
		int cx = emX ? 0 : -distancia;
		int cz = emX ? -distancia : 0;
		int limite = md.meiaU() - md.la() / 2 - 140;
		int uT = r.nextInt(2 * limite + 1) - limite;
		int uG = uT + (r.nextBoolean() ? 1 : -1) * md.la() / 4;
		return new Sitio(m, c, md, cx, cz, emX, 1, 300, emX ? 270 : 180, uT, uG, 0, Aeroportos.semente(m));
	}

	@Test
	void oCustoDaPrimeiraVisita() {
		// o chão cru que a planta mede (a altura H), e o do acesso (o greide dele): ~2,1 ms cada no jogo
		Mundo w = mundo(0);
		List<Sitio> sitios = new ArrayList<>();
		for (int cx = 0; cx < LADO / Povoados.CELULA_METROPOLE && sitios.size() < 6; cx++) {
			for (int cz = 0; cz < LADO / Povoados.CELULA_METROPOLE && sitios.size() < 6; cz++) {
				Povoado m = w.povoados().metropoleDaCelula(cx, cz);
				Sitio s = m == null ? null : w.aeroportos().sitio(m);
				if (s != null) {
					sitios.add(s);
				}
			}
		}
		for (Sitio s : sitios) {
			int antes = w.medidas().get();
			long t0 = System.nanoTime();
			PlantaDoAeroporto p = PlantaDoAeroporto.de(s, w.povoados(), w.ferrovias(), w.greide(), w.desgaste(), PESOS);
			long t1 = System.nanoTime();
			int daPlanta = w.medidas().get() - antes;
			w.greide().altura(p.acesso(), 0);
			int doAcesso = w.medidas().get() - antes - daPlanta;
			System.out.printf(Locale.ROOT,
					"[medida] %s: %d medidas do chão cru para H (%.2f s no jogo), %d para o perfil do acesso (%.2f s), a conta em %.0f ms%n",
					s.classe(), daPlanta, daPlanta * 0.0021, doAcesso, doAcesso * 0.0021, (t1 - t0) / 1e6);
			assertEquals(daPlanta, p.medidasDoChao());
		}
	}

	@Test
	void nenhumaPecaSoltaNaCercaNemNasLuzesDeAproximacaoForaDoAlcance() {
		for (PlantaDoAeroporto p : mundo.plantas()) {
			int[] a = p.sitio().alcance();
			for (Objeto o : p.objetos()) {
				assertTrue(o.x() >= a[0] && o.x() <= a[2] && o.z() >= a[1] && o.z() <= a[3], o + " fora do alcance de " + p);
				if (o.coisa() == Coisa.APROXIMACAO && o.fora()) {
					assertFalse(p.sitio().dentro(o.x(), o.z()));
				}
			}
			// a porta: sem cerca no meio dela
			Sitio s = p.sitio();
			int gx = s.x(s.uG(), s.medidas().vFrente());
			int gz = s.z(s.uG(), s.medidas().vFrente());
			assertEquals(null, p.cerca(gx, gz), "a cerca fecha a porta de " + p);
		}
	}
}
