package com.devilsden.terra.agua;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.devilsden.terra.vulcao.Vulcoes;

/**
 * AS CONTAS PURAS DAS ÁGUAS SECAS (a B4 da rota nova, 28/11/2026): o Mar, as Lagoas e os Rios com ruídos de mentira (as contas com os
 * ruídos do jogo, na semente das rodadas, estão no AguasNoMundoTest das Ruínas). Nada daqui é lido pelo mundo de hoje.
 */
class AguasTest {
	static final long SAL = 0x5EED_B4B4_0000_0001L;

	// ============================================================================================== a trava dos rios

	/**
	 * Até a 10.1 (o relevo das águas), nenhum JSON de mundo lê o ruído devilsden_terra:rios: ele só existe para as contas (o AguasDoMundo, o
	 * dev e os testes), e o mundo de hoje fica igual. A 10.1 tira esta trava quando ligar o rio no relevo, pela chave da rota nova.
	 */
	@Test
	void nenhumJsonDoMundoLeOsRiosAteA101() throws IOException {
		Path dados = Path.of("src/main/resources/data");
		List<String> leem = new ArrayList<>();
		try (Stream<Path> l = Files.walk(dados)) {
			for (Path p : l.filter(f -> f.toString().endsWith(".json")).toList()) {
				String relativo = dados.relativize(p).toString().replace(java.io.File.separatorChar, '/');
				if (!relativo.equals("devilsden_terra/worldgen/noise/rios.json") && Files.readString(p, StandardCharsets.UTF_8).contains("devilsden_terra:rios")) {
					leem.add(relativo);
				}
			}
		}
		assertTrue(leem.isEmpty(), "o ruído dos rios entrou no mundo antes da 10.1: " + leem);
	}

	// ============================================================================================== o mar

	@Test
	void oLimiteDoMarEODaP21() {
		// ⚑ P21: o limite muda só com o dono (pelas fotos do mapa da B4); o padrão do plano é a borda do oceano do jogo
		assertEquals(-0.19, Mar.LIMITE, "o limite do mar (a P21): muda só com o dono");
		assertTrue(Mar.LIMITES_DAS_FOTOS.contains(Mar.LIMITE), "o padrão está nas fotos da P21");
	}

	@Test
	void oMarLeNoCantoDoQuarto() {
		List<int[]> lidos = new ArrayList<>();
		Mar mar = new Mar((x, z) -> {
			lidos.add(new int[] {x, z});
			return x < 0 ? -0.5 : 0.5;
		});
		assertTrue(mar.noMar(-1, 7));
		assertFalse(mar.noMar(3, -5));
		assertEquals(-4, lidos.get(0)[0]);
		assertEquals(4, lidos.get(0)[1]);
		assertEquals(0, lidos.get(1)[0]);
		assertEquals(-8, lidos.get(1)[1]);
		// no limite exato, terra
		assertFalse(new Mar((x, z) -> Mar.LIMITE).noMar(0, 0));
		assertTrue(new Mar((x, z) -> 0.0).comLimite(0.1).noMar(0, 0));
	}

	// ============================================================================================== as lagoas

	/** O mar de mentira: o meio-plano x < 0. */
	static final Mar MAR_A_OESTE = new Mar((x, z) -> x < 0 ? -1.0 : 1.0);

	@Test
	void aBaciaNuncaSaiDoQuadradoEAMaiorRegiaoDoVulcao() {
		assertTrue(Lagoas.MARGEM >= Lagoas.ALCANCE, "a margem " + Lagoas.MARGEM + " e o alcance " + Lagoas.ALCANCE);
		Random r = new Random(7);
		for (int i = 0; i < 4000; i++) {
			Vulcoes.Centro c = Vulcoes.centroDaCelula(r.nextLong(), r.nextInt(200) - 100, r.nextInt(200) - 100);
			double raio = Vulcoes.raioDaRegiao(c, r.nextDouble() * 2 * Math.PI);
			assertTrue(raio <= Lagoas.REGIAO_DO_VULCAO, "a região do vulcão de raio " + raio + " passa da conta das lagoas");
		}
	}

	@Test
	void asLagoasNaFrequenciaENosNumeros() {
		Lagoas lagoas = new Lagoas(SAL, new Mar((x, z) -> 1.0));
		int n = 0;
		int quadrados = 0;
		for (int cx = -30; cx < 30; cx++) {
			for (int cz = -30; cz < 30; cz++) {
				quadrados++;
				Lagoas.Lagoa l = lagoas.daCelula(cx, cz);
				if (l == null) {
					continue;
				}
				n++;
				assertTrue(l.raio() >= Lagoas.RAIO_MINIMO && l.raio() <= Lagoas.RAIO_MAXIMO, "o raio " + l.raio());
				assertTrue(l.fundo() >= Lagoas.FUNDO_MINIMO && l.fundo() <= Lagoas.FUNDO_MAXIMO, "o fundo " + l.fundo());
				assertTrue(l.x() - Lagoas.ALCANCE >= cx * Lagoas.CELULA && l.x() + Lagoas.ALCANCE < (cx + 1) * Lagoas.CELULA, "fora do quadrado: " + l);
				assertTrue(l.z() - Lagoas.ALCANCE >= cz * Lagoas.CELULA && l.z() + Lagoas.ALCANCE < (cz + 1) * Lagoas.CELULA, "fora do quadrado: " + l);
				assertTrue(Vulcoes.maisPerto(SAL, l.x(), l.z()).distancia(l.x(), l.z()) >= Lagoas.REGIAO_DO_VULCAO + l.raio() * (1 + Lagoas.ONDAS),
						"perto do vulcão: " + l);
			}
		}
		double fracao = (double) n / quadrados;
		System.out.printf(Locale.ROOT, "[medida] as lagoas sem mar: %d em %d quadrados (%.1f%%; a chance %.0f%% menos os vulcões)%n", n, quadrados, 100 * fracao,
				100 * Lagoas.CHANCE);
		assertTrue(fracao > 0.25 && fracao <= Lagoas.CHANCE + 0.05, "a fração " + fracao);
	}

	@Test
	void aBaciaOMioloEAFundura() {
		Lagoas lagoas = new Lagoas(SAL, new Mar((x, z) -> 1.0));
		Random r = new Random(11);
		int vistas = 0;
		for (int cx = -10; cx < 10; cx++) {
			for (int cz = -10; cz < 10; cz++) {
				Lagoas.Lagoa l = lagoas.daCelula(cx, cz);
				if (l == null) {
					continue;
				}
				vistas++;
				assertEquals(l.fundo(), lagoas.fundura(l.x(), l.z()), 1e-9, "o centro é o fundo");
				assertTrue(lagoas.noMiolo(l.x(), l.z()));
				for (int i = 0; i < 400; i++) {
					// dentro do quadrado da lagoa (o centro fica a MARGEM da borda): o em() só olha o quadrado do ponto
					int x = l.x() + (int) Math.round((r.nextDouble() * 2 - 1) * Lagoas.ALCANCE);
					int z = l.z() + (int) Math.round((r.nextDouble() * 2 - 1) * Lagoas.ALCANCE);
					boolean bacia = lagoas.naBacia(x, z);
					boolean miolo = lagoas.noMiolo(x, z);
					double f = lagoas.fundura(x, z);
					assertTrue(!miolo || bacia, "o miolo fora da bacia em " + x + ", " + z);
					assertEquals(bacia, f > 0, "a fundura e a bacia em " + x + ", " + z);
					assertTrue(!miolo || Math.abs(f - l.fundo()) < 1e-9, "o miolo é chato");
					assertTrue(f >= 0 && f <= l.fundo() + 1e-9, "a fundura " + f);
					assertEquals(bacia ? l : null, lagoas.em(x, z));
				}
			}
		}
		assertTrue(vistas > 20, "poucas lagoas: " + vistas);
	}

	@Test
	void nuncaNoMarNemNoVulcao() {
		Lagoas lagoas = new Lagoas(SAL, MAR_A_OESTE);
		int n = 0;
		for (int cx = -20; cx < 20; cx++) {
			for (int cz = -20; cz < 20; cz++) {
				Lagoas.Lagoa l = lagoas.daCelula(cx, cz);
				if (l == null) {
					continue;
				}
				n++;
				for (int k = 0; k < 64; k++) {
					double a = 2 * Math.PI * k / 64;
					double raio = l.raioNaDirecao(a);
					int x = (int) Math.floor(l.x() + raio * Math.cos(a));
					int z = (int) Math.floor(l.z() + raio * Math.sin(a));
					assertFalse(MAR_A_OESTE.noMar(x, z), "a bacia no mar: " + l);
					assertFalse(Vulcoes.naRegiao(SAL, x, z), "a bacia no vulcão: " + l);
				}
			}
		}
		assertTrue(n > 0);
		// o mesmo sal dá as mesmas lagoas (o mundo não depende da ordem das perguntas)
		Lagoas outras = new Lagoas(SAL, MAR_A_OESTE);
		assertEquals(lagoas.daCelula(3, -2), outras.daCelula(3, -2));
		assertNull(new Lagoas(SAL, new Mar((x, z) -> -1.0)).daCelula(3, -2), "tudo mar: nenhuma lagoa");
	}

	@Test
	void pertoAchaAsQueEncostam() {
		Lagoas lagoas = new Lagoas(SAL, new Mar((x, z) -> 1.0));
		Lagoas.Lagoa l = null;
		for (int cx = 0; l == null; cx++) {
			l = lagoas.daCelula(cx, 0);
		}
		assertNotNull(l);
		Lagoas.Lagoa achada = l;
		assertTrue(lagoas.perto(l.x() - 1, l.z() - 1, l.x() + 1, l.z() + 1).contains(achada));
		int longe = (int) Lagoas.ALCANCE + 1;
		assertFalse(lagoas.perto(l.x() + longe, l.z() + longe, l.x() + longe + 10, l.z() + longe + 10).contains(achada));
	}

	// ============================================================================================== os rios

	@Test
	void osPicosEValesSaoOsDoJogo() {
		Random r = new Random(3);
		for (int i = 0; i < 10000; i++) {
			double w = r.nextDouble() * 2.4 - 1.2;
			// o minecraft:overworld/ridges_folded do jar (o lab/gera_terra.py confere a forma): mul(-3, add(-1/3, abs(add(-2/3, abs(w)))))
			double doJogo = -3.0 * (-0.3333333333333333 + Math.abs(-0.6666666666666666 + Math.abs(w)));
			assertEquals(doJogo, Rios.picosEVales(w), 1e-15);
		}
		assertEquals(-1.0, Rios.picosEVales(0.0), 1e-12);
		assertEquals(1.0, Rios.picosEVales(2.0 / 3), 1e-12);
	}

	@Test
	void aForcaEAsFaixas() {
		assertEquals(0, Rios.forcaDaMascara(Rios.CORTE - 0.01));
		assertEquals(1, Rios.forcaDaMascara(Rios.CORTE + Rios.RAMPA + 0.01));
		Mar terra = new Mar((x, z) -> 1.0);
		long semVulcao = SAL;
		// a estranheza pela coluna: x/1000 (o PV de −1 em x = 0)
		Rios rios = new Rios((x, z) -> x / 1000.0, (x, z) -> 1.0, terra, semVulcao);
		int[] xs = {0, 16, 32, 48, 80, 200};
		for (int x : xs) {
			int z = 100000;   // longe de vulcão nenhum? confere abaixo
			if (Vulcoes.naRegiao(semVulcao, x, z)) {
				continue;
			}
			double pv = Rios.picosEVales((x & ~3) / 1000.0);
			Rios.Faixa esperada = pv >= Rios.VARZEA ? Rios.Faixa.NADA : pv < Rios.CANAL ? Rios.Faixa.CANAL : pv < Rios.MARGEM ? Rios.Faixa.MARGEM
					: Rios.Faixa.VARZEA;
			assertEquals(esperada, rios.faixa(x, z), "x " + x);
		}
		// no mar e no vulcão, nada
		Rios noMar = new Rios((x, z) -> 0.0, (x, z) -> 1.0, new Mar((x, z) -> -1.0), semVulcao);
		assertEquals(0, noMar.forca(0, 0));
		assertFalse(noMar.noCorredor(0, 0));
		Vulcoes.Centro v = Vulcoes.centroDaCelula(semVulcao, 0, 0);
		Rios rios2 = new Rios((x, z) -> 0.0, (x, z) -> 1.0, terra, semVulcao);
		assertEquals(0, rios2.forca(v.x(), v.z()), "no vulcão");
		int fora = v.x() + 700;
		while (Vulcoes.naRegiao(semVulcao, fora, v.z())) {
			fora += 64;
		}
		assertTrue(rios2.noCorredor(fora, v.z()), "fora do vulcão, o vale com a máscara cheia é rio");
	}
}
