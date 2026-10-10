package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaEstacao;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.PlantaDoTerminal;
import com.devilsden.ruinas.cidade.Rotatoria;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Forma;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Impacto;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Marca;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Onde;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Ponto;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Queda;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Tipo;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Aeroportos.Classe;
import com.devilsden.ruinas.povoado.Aeroportos.Medidas;
import com.devilsden.ruinas.povoado.Aeroportos.Sitio;
import com.devilsden.ruinas.povoado.Estacoes;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Pistas;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Terminais;
import com.devilsden.terra.vulcao.Vulcoes;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import it.unimi.dsi.fastutil.doubles.DoubleArrayList;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;

/**
 * AS QUEDAS DE AVIÃO FORA DOS AEROPORTOS (M4A2f, 09/10/2026; QuedasDoMundo; o plano do M4A2, 5 e 8.3, a crítica, 7 e 19, e o estudo da
 * destruição, 4.2 e 6). Nos mundos do FerroviasTest (com os vulcões, a malha ferroviária e os aeroportos) e num mundo vazio (as chances,
 * com centenas de quedas), desde 09/10/2026 no chão de relevo (chao), confere:
 * - os canais: nenhum par (sal, canal) repetido, e nenhum canal das outras tabelas das Ruínas;
 * - as chances (a ±3σ: a crítica, 14): a H1 em 15% dos aeroportos, a H2 em 41% das células de 8.192 (a decisão do dono de 09/10/2026,
 *   ~1 queda achada a cada 170 km² na média: as chances de antes, 13% do estudo e 26% do dobro, reprovam a contagem), os tipos, os
 *   portes e o fogo; e quantas acham lugar;
 * - longe de tudo, pela conta DAQUI (a distância de verdade da beira do chão da queda, o núcleo e a borda, até cada coisa: não a conta da
 *   QuedasDoMundo, nem os pré-filtros dela: as rodovias, os trilhos, as reservas, os aeroportos e as pistas de terra do mundo inteiro):
 *   as rodovias e os acessos, os trilhos, as reservas, os povoados, as ruínas, os vulcões, os outros aeroportos, as outras quedas e,
 *   desde a integração do M4A2f e g (09/10/2026), as pistas de terra (o chão delas e as trilhas), cada coisa medida ao menos uma vez; na
 *   H1, o alcance da planta do próprio aeroporto (16) e nenhuma luz de aproximação nem coluna do chão da planta no chão da queda;
 * - a conta da pista de terra da QuedasDoMundo (pertoDaPista) contra a distância de verdade, e o mesmo mundo sem as pistas: as quedas
 *   que cairiam numa pista (impresso);
 * - a superfície e a marca: a regra dos assentos pela conta daqui (desde a revisão de 09/10/2026, nas células de 4 do gerador: o
 *   assento plano com o corte e o aterro até 4 em cada coluna, a volta até 6 em cada coluna, o degrau do caminho), a superfície passando
 *   pelos nós de 16 fora do assento, o corteEAterro igual à conta daqui, o topo é a superfície mais a marca, o sulco só na queda inteira
 *   e na barriga, o buraco do nariz na inclinação dele, o chão queimado no círculo do fogo; no chão áspero, nenhuma queda; em chãos mais
 *   ásperos, quantas acham lugar nas duas regras (impresso); o teto de cada coluna no chão das células do gerador (oCorteDeCadaColunaTemTeto:
 *   o assento e a volta, e o piso e o teto do corteNasCelulas do /dd aviao contar);
 * - o assento não é redondo e a volta não faz anéis (desde as fotos do jogo de 09/10/2026: o contorno irregular, sem espelho em volta
 *   do rumo; desde a revisão do mesmo dia, a beira e os degraus da volta longe da forma regular mais perto, o círculo, a elipse e a
 *   cápsula de centro livre; oAssentoNaoERedondoNemAVoltaFazAneis, com a prova do assento redondo de antes, do círculo deslocado e do
 *   contorno da primeira versão; desde a segunda revisão do mesmo dia, os degraus da volta não paralelos, o espaçamento entre vizinhos
 *   variando em volta, com a prova da volta sem o perfil, e a volta subindo sempre ao longo do raio);
 * - a H1 no cone da faixa (desde a revisão de 09/10/2026: nenhuma mais torta que o canto da faixa do estudo, 20,6 graus);
 * - o CHÃO DOS TESTES É O DO JOGO (desde 09/10/2026: o chão é o RelevoDeMentira, calibrado pelo jogo; no chão suave de antes, a regra do
 *   estudo achava lugar para toda queda, e no jogo 5 de 8 ficaram sem lugar): a regra do estudo no chão daqui dá a ordem do jogo, e no
 *   suave não (a calibração: oChaoDasQuedasEDoJogo; a parte do chão nos lugares recusados, nos mundos com os povoados, desde a revisão
 *   de 09/10/2026); a regra dos assentos acha lugar para ~90% das quedas de cada porte e de cada tipo
 *   no relevo (aRegraDosAssentosAchaLugarParaTodoPorte, com o chão suave e a regra do estudo ao lado, impressos); os três mundos de
 *   novo no chão suave (osMundosNoChaoSuave: as contagens e o longe de tudo, impressos ao lado);
 * - as sorteadas de uma caixa (o /dd aviao quedas: as mesmas achadas da conta do mundo) e o custo da caixa de raio 32.000;
 * - a caixa do roteiro m4a2-fg pela semente do jogo (desde 10/10/2026, aCaixaDoRoteiroPelaSementeDoJogo: a semente 20261003, o sal
 *   refeito do ruído do jogo; o vulcão e as sorteadas que o jogo mediu, e as 28 sorteadas que o roteiro espera);
 * - a ordem dos chunks não muda nada (outra instância, os chunks embaralhados);
 * - as contagens por mundo e o custo (impressos: docs/arquitetura/12-os-aeroportos.md).
 * Cada conferência tem a prova de que sabe falhar (o dado estragado de propósito, no fim de cada teste).
 */
class QuedasDoMundoTest {
	private static final long[] SAIS = {11, 22, 33};
	private static final int LADO = 98304;
	private static final double[] PESOS = {25, 25, 25, 25};
	/** A medida de folga das distâncias (o meio da coluna da beira e a beira de verdade do chão). */
	private static final double TOLERANCIA = 1.5;

	private record Mundo(long sal, Povoados povoados, Ferrovias ferrovias, Aeroportos aeroportos, Ferrovias.Vulcoes vulcoes, Greide greide,
			Desgaste desgaste, QuedasDoMundo quedas, List<Sitio> sitios, List<Queda> todas, long medidas, double segundos, Pistas pistas,
			long medidasDasPistas) {
	}

	private static final List<Mundo> MUNDOS = new ArrayList<>();
	/** O mundo vazio (sem povoados, sem vulcões, o chão de mentira): as chances. */
	private static final List<Queda> ERMO = new ArrayList<>();
	private static final List<Queda> APROXIMACAO = new ArrayList<>();
	/** As sorteadas do mundo vazio (achadas ou sem lugar), para a conta por porte e por tipo. */
	private static final List<QuedasDoMundo.Sorteada> SORTEADAS_DO_ERMO = new ArrayList<>();
	private static final List<QuedasDoMundo.Sorteada> SORTEADAS_DA_APROXIMACAO = new ArrayList<>();
	private static final List<Sitio> SINTETICOS = new ArrayList<>();
	private static Povoados vazio;
	private static Ferrovias semTrem;
	private static Greide greideVazio;
	private static Desgaste desgasteVazio;
	private static Map<String, Long> motivosDoErmo;
	private static Map<String, Long> motivosDaAproximacao;
	private static int celulasDoErmo;
	private static double msPorQuedaDoErmo;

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

	/**
	 * O CHÃO DOS TESTES DAS QUEDAS: o de RELEVO (RelevoDeMentira, calibrado pelo jogo; ⛑ 09/10/2026, a medida do jogo no mundo teste_m4s:
	 * no chão suave de antes, a regra do estudo achava lugar para todas as quedas, e no jogo 5 de 8 ficaram sem lugar e as achadas eram
	 * todas de teco-teco). O oChaoDasQuedasEDoJogo falha se ele ficar suave de novo.
	 */
	static int chao(int x, int z) {
		return RelevoDeMentira.chao(x, z);
	}

	/** O chão SUAVE de antes (o do FerroviasTest): só a comparação, impressa, e a prova da calibração. */
	static int suave(int x, int z) {
		return 64 + (int) Math.round(4 * Math.sin(x / 700.0) + 3 * Math.cos(z / 900.0));
	}

	static Mundo mundo(long sal) {
		return mundo(sal, QuedasDoMundoTest::chao, "o relevo");
	}

	/** O mundo de teste no chão dado (o relevo, o dos testes; o suave, só a comparação). */
	static Mundo mundo(long sal, Greide.Chao chao, String nome) {
		long inicio = System.nanoTime();
		Povoados p = povoados(sal);
		Ferrovias.Vulcoes v = vulcoes(sal);
		Ferrovias f = new Ferrovias(p, chao::em, v);
		Aeroportos a = new Aeroportos(p, f, v);
		AtomicLong medidas = new AtomicLong();
		Greide g = new Greide((x, z) -> {
			medidas.incrementAndGet();
			return chao.em(x, z);
		});
		Desgaste d = new Desgaste(p);
		// as pistas de terra do mundo (o mesmo chão cru, contado à parte: o sítio de uma pista mede o chão uma vez, e a queda o pede)
		AtomicLong medidasDasPistas = new AtomicLong();
		Pistas pi = new Pistas(p, f, a, v, (x, z) -> {
			medidasDasPistas.incrementAndGet();
			return chao.em(x, z);
		});
		QuedasDoMundo q = new QuedasDoMundo(p, f, a, v, g, d, pi);
		List<Sitio> sitios = new ArrayList<>();
		List<Queda> todas = new ArrayList<>();
		for (int cx = 0; cx < LADO / Povoados.CELULA_METROPOLE; cx++) {
			for (int cz = 0; cz < LADO / Povoados.CELULA_METROPOLE; cz++) {
				Povoado m = p.metropoleDaCelula(cx, cz);
				Sitio s = m == null ? null : a.sitio(m);
				if (s != null) {
					sitios.add(s);
				}
			}
		}
		long antes = medidas.get();
		long antesDasPistas = medidasDasPistas.get();
		long t0 = System.nanoTime();
		for (Sitio s : sitios) {
			Queda h1 = q.daAproximacao(s);
			if (h1 != null) {
				todas.add(h1);
			}
		}
		for (int cx = 0; cx < LADO / QuedasDoMundo.CELULA_ERMO; cx++) {
			for (int cz = 0; cz < LADO / QuedasDoMundo.CELULA_ERMO; cz++) {
				Queda h2 = q.doErmo(cx, cz);
				if (h2 != null) {
					todas.add(h2);
				}
			}
		}
		double s = (System.nanoTime() - t0) / 1e9;
		long dasPistas = medidasDasPistas.get() - antesDasPistas;
		System.out.printf(Locale.ROOT, "[medida] mundo %d (%s): %d aeroportos, %d quedas (%d na aproximação, %d no ermo); as quedas em %.2f s, %d medidas do "
				+ "chão cru e mais %d dos sítios das pistas de terra perto (o mundo todo, %.1f s); os motivos %s%n", sal, nome, sitios.size(), todas.size(),
				todas.stream().filter(k -> k.onde() == Onde.APROXIMACAO).count(), todas.stream().filter(k -> k.onde() == Onde.ERMO).count(), s,
				medidas.get() - antes, dasPistas, (System.nanoTime() - inicio) / 1e9, q.motivos());
		return new Mundo(sal, p, f, a, v, g, d, q, sitios, todas, medidas.get() - antes, s, pi, dasPistas);
	}

	/** Um sítio sintético (o do PlantaDoAeroportoTest), com a metrópole em (deslocamento, 0). */
	static Sitio sintetico(Random r, int deslocamento) {
		Classe c = r.nextBoolean() ? Classe.REGIONAL : Classe.INTERNACIONAL;
		Povoado m = new Povoado(Povoados.Tipo.METROPOLE, deslocamento, 0, c == Classe.REGIONAL ? 495 : 512, r.nextLong());
		Medidas md = Medidas.de(c, r.nextDouble(), r.nextDouble());
		boolean emX = r.nextBoolean();
		int distancia = m.raio() + 300 + md.vFrente();
		int cx = deslocamento + (emX ? 0 : -distancia);
		int cz = emX ? -distancia : 0;
		int limite = md.meiaU() - md.la() / 2 - 140;
		int uT = r.nextInt(2 * limite + 1) - limite;
		int uG = uT + (r.nextBoolean() ? 1 : -1) * md.la() / 4;
		return new Sitio(m, c, md, cx, cz, emX, 1, 300, emX ? 270 : 180, uT, uG, 0, Aeroportos.semente(m));
	}

	@BeforeAll
	static void medir() {
		for (long sal : SAIS) {
			MUNDOS.add(mundo(sal));
		}
		vazio = new Povoados(77, (x, z) -> true);
		semTrem = new Ferrovias(vazio, (x, z) -> 64, Ferrovias.SEM_VULCOES);
		greideVazio = new Greide(QuedasDoMundoTest::chao);
		desgasteVazio = new Desgaste(vazio);
		Aeroportos semAeroportos = new Aeroportos(vazio, semTrem, Ferrovias.SEM_VULCOES);
		QuedasDoMundo ermo = new QuedasDoMundo(vazio, semTrem, semAeroportos, Ferrovias.SEM_VULCOES, greideVazio, desgasteVazio);
		long t0 = System.nanoTime();
		for (int cx = 0; cx < 60; cx++) {
			for (int cz = 0; cz < 60; cz++) {
				celulasDoErmo++;
				QuedasDoMundo.Sorteada so = ermo.sorteadaDoErmo(cx, cz);
				if (so != null) {
					SORTEADAS_DO_ERMO.add(so);
				}
				if (so != null && so.achada()) {
					ERMO.add(so.queda());
				}
			}
		}
		motivosDoErmo = ermo.motivos();
		msPorQuedaDoErmo = (System.nanoTime() - t0) / 1e6 / Math.max(1, motivosDoErmo.get("sorteadas"));
		QuedasDoMundo aproximacao = new QuedasDoMundo(vazio, semTrem, semAeroportos, Ferrovias.SEM_VULCOES, greideVazio, desgasteVazio);
		Random r = new Random(23);
		for (int k = 0; k < 600; k++) {
			Sitio s = sintetico(r, k * 40000);
			SINTETICOS.add(s);
			QuedasDoMundo.Sorteada so = aproximacao.sorteadaDaAproximacao(s);
			if (so != null) {
				SORTEADAS_DA_APROXIMACAO.add(so);
			}
			if (so != null && so.achada()) {
				APROXIMACAO.add(so.queda());
			}
		}
		motivosDaAproximacao = aproximacao.motivos();
		System.out.printf(Locale.ROOT, "[medida] o mundo vazio: %d células do ermo, %s (%.2f ms por queda sorteada); 600 aeroportos sintéticos, %s%n",
				celulasDoErmo, motivosDoErmo, msPorQuedaDoErmo, motivosDaAproximacao);
	}

	@AfterAll
	static void soltar() {
		MUNDOS.clear();
		COISAS.clear();
		ERMO.clear();
		APROXIMACAO.clear();
		SORTEADAS_DO_ERMO.clear();
		SORTEADAS_DA_APROXIMACAO.clear();
		SINTETICOS.clear();
		vazio = null;
		semTrem = null;
		greideVazio = null;
		desgasteVazio = null;
	}

	/** A contagem 'contados' de 'n' fica a até 3 desvios padrão da chance p (a crítica do M4A2, 14)? */
	static boolean dentroDe3Sigma(int contados, int n, double p) {
		double sigma = Math.sqrt(p * (1 - p) / n);
		return Math.abs((double) contados / n - p) <= 3 * sigma + 1e-9;
	}

	// ============================================================================================== os canais

	/** Os pares repetidos da tabela e os canais dela que outras tabelas usam. */
	static List<String> canaisRuins(long[][] tabela, Set<Long> deOutros) {
		List<String> p = new ArrayList<>();
		Set<String> pares = new HashSet<>();
		for (long[] c : tabela) {
			if (!pares.add(c[0] + "/" + c[1])) {
				p.add("o par (" + c[0] + ", " + c[1] + ") repetido");
			}
			if (c[1] < 1600 || c[1] > 1649) {
				p.add("o canal " + c[1] + " fora da faixa 1600-1649");
			}
			if (deOutros.contains(c[1])) {
				p.add("o canal " + c[1] + " é de outra tabela");
			}
		}
		return p;
	}

	@Test
	void osCanaisNaoSeRepetemNemSaoDosOutros() {
		Set<Long> outros = new HashSet<>();
		for (long[][] t : List.of(Aeroportos.CANAIS, Ferrovias.CANAIS, Estacoes.CANAIS, Terminais.CANAIS, PlantaDaEstacao.CANAIS, PlantaDoTerminal.CANAIS,
				ObrasDoTrilho.CANAIS)) {
			for (long[] c : t) {
				outros.add(c[1]);
			}
		}
		for (int c : PlantaDoMetro.CANAIS) {
			outros.add((long) c);
		}
		for (int c : Rotatoria.CANAIS) {
			outros.add((long) c);
		}
		List<String> p = canaisRuins(QuedasDoMundo.CANAIS, outros);
		assertTrue(p.isEmpty(), p.toString());
		// a prova: um par repetido e um canal do aeroporto
		long[][] estragada = {{QuedasDoMundo.SAL_ERMO, QuedasDoMundo.C_TEM}, {QuedasDoMundo.SAL_ERMO, QuedasDoMundo.C_TEM},
				{QuedasDoMundo.SAL_ERMO, Aeroportos.C_ACIDENTE}};
		assertEquals(3, canaisRuins(estragada, outros).size());
	}

	// ============================================================================================== as chances

	/** A proporção esperada de cada tipo, pelos portes (os pequenos não têm a CAUDA: ela vira NARIZ). */
	static double[] tiposEsperados(double[] tipos, double pequenos) {
		double queda = tipos[0];
		double barriga = tipos[1] - tipos[0];
		double nariz = tipos[2] - tipos[1];
		double cauda = 1 - tipos[2];
		return new double[] {queda, barriga, nariz + cauda * pequenos, cauda * (1 - pequenos)};
	}

	/** Os problemas das proporções dos tipos e do fogo nas quedas achadas. */
	static List<String> proporcoes(String nome, List<Queda> qs, double[] tipos, double pequenos, double desvioDeProva) {
		List<String> p = new ArrayList<>();
		double[] esperado = tiposEsperados(tipos, pequenos);
		int[] contados = new int[4];
		int fogos = 0;
		double fogoEsperado = 0;
		double variancia = 0;
		for (Queda q : qs) {
			contados[q.tipo().ordinal()]++;
			fogos += q.raioDoFogo() > 0 ? 1 : 0;
			double f = QuedasDoMundo.FOGO[q.tipo().ordinal()];
			fogoEsperado += f;
			variancia += f * (1 - f);
		}
		for (Tipo t : Tipo.values()) {
			double e = Math.min(1, Math.max(0, esperado[t.ordinal()] + desvioDeProva));
			if (!dentroDe3Sigma(contados[t.ordinal()], qs.size(), e)) {
				p.add(String.format(Locale.ROOT, "%s: %s em %d de %d (a chance %.3f)", nome, t, contados[t.ordinal()], qs.size(), e));
			}
		}
		if (Math.abs(fogos - fogoEsperado - desvioDeProva * qs.size()) > 3 * Math.sqrt(variancia) + 1e-9) {
			p.add(String.format(Locale.ROOT, "%s: o fogo em %d (o esperado %.1f ± %.1f)", nome, fogos, fogoEsperado, Math.sqrt(variancia)));
		}
		System.out.printf(Locale.ROOT, "[medida] %s: %d quedas; os tipos %s (o esperado %.2f/%.2f/%.2f/%.2f); o fogo em %d (o esperado %.1f)%n", nome, qs.size(),
				java.util.Arrays.toString(contados), esperado[0], esperado[1], esperado[2], esperado[3], fogos, fogoEsperado);
		return p;
	}

	/** Os problemas da proporção dos portes (acumulados) nas quedas achadas. */
	static List<String> portes(String nome, List<Queda> qs, double[] acumulados) {
		List<String> p = new ArrayList<>();
		Map<String, Integer> contados = new TreeMap<>();
		for (Queda q : qs) {
			contados.merge(q.porte(), 1, Integer::sum);
		}
		for (int i = 0; i < QuedasDoMundo.PORTES.length; i++) {
			double chance = acumulados[i] - (i == 0 ? 0 : acumulados[i - 1]);
			int n = contados.getOrDefault(QuedasDoMundo.PORTES[i], 0);
			if (!dentroDe3Sigma(n, qs.size(), chance)) {
				p.add(String.format(Locale.ROOT, "%s: o porte %s em %d de %d (a chance %.2f)", nome, QuedasDoMundo.PORTES[i], n, qs.size(), chance));
			}
		}
		System.out.println("[medida] " + nome + ": os portes " + contados);
		return p;
	}

	@Test
	void asChancesBatemEQuaseTodaQuedaAchaLugar() {
		long sorteadasErmo = motivosDoErmo.get("sorteadas");
		long sorteadasAproximacao = motivosDaAproximacao.get("sorteadas");
		assertTrue(dentroDe3Sigma((int) sorteadasErmo, celulasDoErmo, QuedasDoMundo.CHANCE_ERMO), "o ermo: " + sorteadasErmo + " de " + celulasDoErmo);
		assertTrue(dentroDe3Sigma((int) sorteadasAproximacao, SINTETICOS.size(), QuedasDoMundo.CHANCE_APROXIMACAO),
				"a aproximação: " + sorteadasAproximacao + " de " + SINTETICOS.size());
		// no mundo vazio só o chão confere (e, na aproximação, a planta): no relevo, quase toda queda acha lugar (a medida por porte e por
		// tipo é a do aRegraDosAssentosAchaLugarParaTodoPorte)
		assertTrue(ERMO.size() >= 0.9 * sorteadasErmo, "o ermo vazio sem lugar: " + motivosDoErmo);
		assertTrue(APROXIMACAO.size() >= 0.85 * sorteadasAproximacao, "a aproximação sem lugar: " + motivosDaAproximacao);
		List<String> p = new ArrayList<>();
		p.addAll(proporcoes("o ermo", ERMO, QuedasDoMundo.TIPOS_DO_ERMO, QuedasDoMundo.PORTES_DO_ERMO[1], 0));
		p.addAll(portes("o ermo", ERMO, QuedasDoMundo.PORTES_DO_ERMO));
		double pequenosNaAproximacao = 0;
		for (Queda q : APROXIMACAO) {
			pequenosNaAproximacao += q.internacional() ? 0 : QuedasDoMundo.PORTES_DO_REGIONAL[1];
		}
		pequenosNaAproximacao /= Math.max(1, APROXIMACAO.size());
		p.addAll(proporcoes("a aproximação", APROXIMACAO, QuedasDoMundo.TIPOS_DA_APROXIMACAO, pequenosNaAproximacao, 0));
		assertTrue(p.isEmpty(), p.toString());
		assertTrue(ERMO.size() > 300, "poucas quedas no ermo vazio: " + ERMO.size());
		// a prova: as mesmas contagens contra as chances 15 pontos acima, e o ermo contra as chances de antes da decisão do dono (09/10/2026:
		// ~1 achada a cada 170 km²; antes, 13% do estudo e 26% do dobro)
		assertFalse(dentroDe3Sigma((int) sorteadasErmo, celulasDoErmo, QuedasDoMundo.CHANCE_ERMO + 0.15));
		assertFalse(dentroDe3Sigma((int) sorteadasErmo, celulasDoErmo, CHANCE_DO_ESTUDO), "o ermo na chance do estudo: " + sorteadasErmo);
		assertFalse(dentroDe3Sigma((int) sorteadasErmo, celulasDoErmo, CHANCE_DO_DOBRO), "o ermo na chance do dobro: " + sorteadasErmo);
		assertFalse(proporcoes("o ermo (a prova)", ERMO, QuedasDoMundo.TIPOS_DO_ERMO, QuedasDoMundo.PORTES_DO_ERMO[1], 0.15).isEmpty());
	}

	// ============================================================================================== longe de tudo

	static double aoSegmento(double px, double pz, double ax, double az, double bx, double bz) {
		double vx = bx - ax;
		double vz = bz - az;
		double l2 = vx * vx + vz * vz;
		double t = l2 == 0 ? 0 : Math.max(0, Math.min(1, ((px - ax) * vx + (pz - az) * vz) / l2));
		return Math.hypot(px - ax - vx * t, pz - az - vz * t);
	}

	/** As colunas da beira do chão da queda (o núcleo e a borda): as do chão com um vizinho fora dele. */
	static List<int[]> beira(Queda q) {
		List<int[]> b = new ArrayList<>();
		int[] c = q.caixa();
		for (int x = c[0]; x <= c[2]; x++) {
			for (int z = c[1]; z <= c[3]; z++) {
				if (q.noChao(x, z) && (!q.noChao(x + 1, z) || !q.noChao(x - 1, z) || !q.noChao(x, z + 1) || !q.noChao(x, z - 1))) {
					b.add(new int[] {x, z});
				}
			}
		}
		return b;
	}

	/** A menor distância da beira até a curva (só os segmentos perto da caixa). */
	static double aCurva(List<int[]> beira, int[] caixa, Trecho t, double alcance) {
		double menor = Double.MAX_VALUE;
		for (int i = 0; i + 1 < t.xs().length; i++) {
			double ax = t.xs()[i];
			double az = t.zs()[i];
			double bx = t.xs()[i + 1];
			double bz = t.zs()[i + 1];
			if (Math.max(ax, bx) < caixa[0] - alcance || Math.min(ax, bx) > caixa[2] + alcance || Math.max(az, bz) < caixa[1] - alcance
					|| Math.min(az, bz) > caixa[3] + alcance) {
				continue;
			}
			for (int[] k : beira) {
				menor = Math.min(menor, aoSegmento(k[0] + 0.5, k[1] + 0.5, ax, az, bx, bz));
			}
		}
		return menor;
	}

	/** A menor distância da beira até o retângulo de colunas (e 0 se um canto do retângulo fica no chão da queda). */
	static double aoRetangulo(Queda q, List<int[]> beira, int[] r) {
		if (q.noChao(r[0], r[1]) || q.noChao(r[2], r[3]) || q.noChao(r[0], r[3]) || q.noChao(r[2], r[1])) {
			return 0;
		}
		double menor = Double.MAX_VALUE;
		for (int[] k : beira) {
			menor = Math.min(menor, Aeroportos.distancia(r, k[0] + 0.5, k[1] + 0.5));
		}
		return menor;
	}

	/** A menor distância da beira até o ponto (0 se ele fica no chão da queda). */
	static double aoPonto(Queda q, List<int[]> beira, double x, double z) {
		if (q.noChao((int) Math.floor(x), (int) Math.floor(z))) {
			return 0;
		}
		double menor = Double.MAX_VALUE;
		for (int[] k : beira) {
			menor = Math.min(menor, Math.hypot(k[0] + 0.5 - x, k[1] + 0.5 - z));
		}
		return menor;
	}

	/**
	 * TUDO O QUE HÁ NUM MUNDO DE TESTE, numa busca larga e independente dos pré-filtros da QuedasDoMundo (⛑ 09/10/2026, a revisão do
	 * M4A2f: o teste usava os mesmos trilhosPerto, reservasPerto e sitiosPerto, com as mesmas folgas, e um erro neles passaria nos dois
	 * lados; nas 62 quedas, o trilho, a reserva, o acesso e o outro aeroporto nunca eram medidos): as rodovias, os trilhos e as reservas
	 * do mundo inteiro mais 2.000 em volta (o retângulo grande: a conta direta, sem as regiões guardadas), os sítios de todas as
	 * células de metrópole, mais 2 em volta, e (desde a integração do M4A2f e g, 09/10/2026) as pistas de terra de todas as cidades
	 * (cada célula de vila, mais 2 em volta: não o Pistas.sitiosPerto da QuedasDoMundo).
	 */
	private record Coisas(List<Trecho> rodovias, List<Ferrovias.Trilho> trilhos, List<Terminais.Reserva> reservas, List<Sitio> sitios,
			List<Pistas.Sitio> pistas) {
	}

	private static final Map<Mundo, Coisas> COISAS = java.util.Collections.synchronizedMap(new java.util.IdentityHashMap<>());
	/** Até onde da caixa da queda cada coisa é medida de verdade (bem além de todo exigido: o maior, o vulcão, 640). */
	static final double LONGE = 2000;

	static Coisas coisas(Mundo w) {
		return COISAS.computeIfAbsent(w, k -> {
			int a = -(int) LONGE;
			int b = LADO + (int) LONGE;
			List<Sitio> sitios = new ArrayList<>();
			for (int cx = -2; cx < LADO / Povoados.CELULA_METROPOLE + 2; cx++) {
				for (int cz = -2; cz < LADO / Povoados.CELULA_METROPOLE + 2; cz++) {
					Povoado m = w.povoados().metropoleDaCelula(cx, cz);
					Sitio s = m == null ? null : w.aeroportos().sitio(m);
					if (s != null) {
						sitios.add(s);
					}
				}
			}
			List<Pistas.Sitio> pistas = new ArrayList<>();
			for (int cx = -2; cx < LADO / Povoados.CELULA_VILA + 2; cx++) {
				for (int cz = -2; cz < LADO / Povoados.CELULA_VILA + 2; cz++) {
					Povoado c = w.povoados().noDaCelula(cx, cz);
					Pistas.Sitio s = c == null ? null : w.pistas().sitio(c);
					if (s != null) {
						pistas.add(s);
					}
				}
			}
			return new Coisas(w.povoados().trechosPerto(a, a, b, b, 0), w.ferrovias().trilhosPerto(a, a, b, b, 0),
					w.ferrovias().reservasPerto(a, a, b, b, 0), sitios, pistas);
		});
	}

	/**
	 * A menor distância da beira do chão da queda até o CHÃO DA PISTA DE TERRA (o núcleo dela mais a mistura de Pistas.MISTURA), pela
	 * distância exata de cada coluna da beira até o núcleo (Pistas.Sitio.distanciaAoNucleo); 0 se o meio da pista, um canto do lote do
	 * hangarzinho ou o meio do pátio fica no chão da queda (uma parte da pista inteira dentro dele, sem cruzar a beira).
	 */
	static double aoChaoDaPista(Queda q, List<int[]> beira, Pistas.Sitio s) {
		int[] l = s.lote();
		double[] pa = s.patio();
		double[] pc = s.noMundo((pa[0] + pa[1]) / 2, (pa[2] + pa[3]) / 2);
		if (q.noChao((int) Math.floor(s.cx()), (int) Math.floor(s.cz())) || q.noChao(l[0], l[1]) || q.noChao((int) Math.floor(pc[0]), (int) Math.floor(pc[1]))) {
			return 0;
		}
		double menor = Double.MAX_VALUE;
		for (int[] k : beira) {
			menor = Math.min(menor, Math.max(0, s.distanciaAoNucleo(k[0] + 0.5, k[1] + 0.5) - Pistas.MISTURA));
		}
		return menor;
	}

	/** A menor distância da beira do chão da queda até a reta da trilha {px, pz, jx, jz} (0 se um ponto dela fica no chão da queda). */
	static double aTrilha(Queda q, List<int[]> beira, double[] t) {
		int n = Math.max(1, (int) Math.ceil(Math.hypot(t[2] - t[0], t[3] - t[1]) / 2));
		for (int i = 0; i <= n; i++) {
			double x = t[0] + (t[2] - t[0]) * i / n;
			double z = t[1] + (t[3] - t[1]) * i / n;
			if (q.noChao((int) Math.floor(x), (int) Math.floor(z))) {
				return 0;
			}
		}
		double menor = Double.MAX_VALUE;
		for (int[] k : beira) {
			menor = Math.min(menor, aoSegmento(k[0] + 0.5, k[1] + 0.5, t[0], t[1], t[2], t[3]));
		}
		return menor;
	}

	/** A distância da caixa {x0, z0, x1, z1} ao retângulo (0 se eles se cruzam): o corte barato do que fica longe. */
	static double entreCaixas(int[] a, int[] r) {
		double dx = Math.max(0, Math.max(r[0] - a[2], a[0] - r[2]));
		double dz = Math.max(0, Math.max(r[1] - a[3], a[1] - r[3]));
		return Math.hypot(dx, dz);
	}

	/**
	 * LONGE DE TUDO, a conta daqui: a distância da beira do chão da queda (o núcleo e a borda) até cada coisa, contra o estudo (6.4; a
	 * distância conta da beira da borda): as rodovias e os acessos dos aeroportos, os trilhos (mais a folga de cada um), as reservas, os
	 * povoados (raio + 200), as ruínas (raio + 60), os vulcões (640), os outros aeroportos (o alcance + 300), na H1, o próprio (o alcance +
	 * 16) e as pistas de terra (a regra da integração do M4A2f e g: o chão da pista, o núcleo e a mistura, e cada trilha candidata, a 64
	 * na H1 e 200 na H2, como a rodovia). As rodovias, os trilhos, as reservas, os aeroportos e as pistas vêm da busca larga (coisas),
	 * medidos a até LONGE da caixa. 'menores' recebe a menor folga de cada coisa (o que sobra além do exigido).
	 */
	static List<String> longeDeTudo(Mundo w, Queda q, Map<String, Double> menores) {
		List<String> p = new ArrayList<>();
		boolean h1 = q.onde() == Onde.APROXIMACAO;
		List<int[]> b = beira(q);
		int[] c = q.caixa();
		double rodovia = h1 ? 64 : 200;
		double trilho = h1 ? 40 : 150;
		double reserva = h1 ? 30 : 64;
		double pista = h1 ? 64 : 200;
		Coisas tudo = coisas(w);
		for (Pistas.Sitio s : tudo.pistas()) {
			if (entreCaixas(c, s.alcance()) > LONGE) {
				continue;
			}
			conferir(p, menores, q, "pista", aoChaoDaPista(q, b, s), pista);
			for (double[] t : s.trilhas()) {
				conferir(p, menores, q, "trilha_da_pista", aTrilha(q, b, t), pista);
			}
		}
		for (Trecho t : tudo.rodovias()) {
			conferir(p, menores, q, "rodovia", aCurva(b, c, t, LONGE), rodovia);
		}
		for (Sitio s : tudo.sitios()) {
			conferir(p, menores, q, "acesso", aCurva(b, c, s.acesso(), LONGE), rodovia);
			boolean meu = h1 && s.metropole().equals(q.sitio().metropole());
			if (meu || entreCaixas(c, s.alcance()) <= LONGE) {
				conferir(p, menores, q, meu ? "a_propria_planta" : "aeroporto", aoRetangulo(q, b, s.alcance()), meu ? 16 : 300);
			}
		}
		if (h1) {
			conferir(p, menores, q, "a_propria_planta", aoRetangulo(q, b, q.sitio().alcance()), 16);
		}
		for (Ferrovias.Trilho t : tudo.trilhos()) {
			conferir(p, menores, q, "trilho", aCurva(b, c, t.trecho(), LONGE), trilho + t.folga());
		}
		for (Terminais.Reserva r : tudo.reservas()) {
			int[] rr = {r.x0(), r.z0(), r.x1(), r.z1()};
			if (entreCaixas(c, rr) <= LONGE) {
				conferir(p, menores, q, "reserva", aoRetangulo(q, b, rr), reserva);
			}
		}
		double[] meio = q.principal();
		for (Povoado no : w.povoados().nosPerto((int) meio[0], (int) meio[1], 2)) {
			conferir(p, menores, q, "povoado", aoPonto(q, b, no.x(), no.z()) - no.raio(), 200);
		}
		for (int i = Math.floorDiv(c[0] - 200, Povoados.CELULA_RUINA); i <= Math.floorDiv(c[2] + 200, Povoados.CELULA_RUINA); i++) {
			for (int j = Math.floorDiv(c[1] - 200, Povoados.CELULA_RUINA); j <= Math.floorDiv(c[3] + 200, Povoados.CELULA_RUINA); j++) {
				Povoado ru = w.povoados().ruinaDaCelula(i, j);
				if (ru != null) {
					conferir(p, menores, q, "ruina", aoPonto(q, b, ru.x(), ru.z()) - ru.raio(), 60);
				}
			}
		}
		for (double[] v : w.vulcoes().centros(c[0] - 700, c[1] - 700, c[2] + 700, c[3] + 700)) {
			conferir(p, menores, q, "vulcao", aoPonto(q, b, v[0], v[1]), 640);
		}
		return p;
	}

	private static void conferir(List<String> p, Map<String, Double> menores, Queda q, String coisa, double distancia, double exigido) {
		if (distancia == Double.MAX_VALUE) {
			// a curva não passa perto da caixa
			return;
		}
		menores.merge(coisa, distancia - exigido, Math::min);
		if (distancia < exigido - TOLERANCIA) {
			p.add(String.format(Locale.ROOT, "%s: a %.1f de %s (o exigido %.0f)", q, distancia, coisa, exigido));
		}
	}

	/** As quedas de um mundo, duas a duas: a beira de uma a pelo menos 64 (as duas na aproximação) ou 300 (uma no ermo) da beira da outra. */
	static List<String> entreElas(List<Queda> qs) {
		List<String> p = new ArrayList<>();
		for (int i = 0; i < qs.size(); i++) {
			for (int j = i + 1; j < qs.size(); j++) {
				Queda a = qs.get(i);
				Queda b = qs.get(j);
				double exigido = a.onde() == Onde.APROXIMACAO && b.onde() == Onde.APROXIMACAO ? 64 : 300;
				int[] ca = a.caixa();
				int[] cb = b.caixa();
				if (ca[0] - exigido > cb[2] || cb[0] - exigido > ca[2] || ca[1] - exigido > cb[3] || cb[1] - exigido > ca[3]) {
					continue;
				}
				List<int[]> ba = beira(a);
				List<int[]> bb = beira(b);
				double menor = Double.MAX_VALUE;
				for (int[] k : ba) {
					for (int[] l : bb) {
						menor = Math.min(menor, Math.hypot(k[0] - l[0], k[1] - l[1]));
					}
				}
				if (menor < exigido - TOLERANCIA) {
					p.add(String.format(Locale.ROOT, "%s a %.1f de %s", a, menor, b));
				}
			}
		}
		return p;
	}

	@Test
	void longeDeTudoPelaContaDaqui() {
		List<String> p = new ArrayList<>();
		Map<String, Double> menores = new TreeMap<>();
		int quedas = 0;
		for (Mundo w : MUNDOS) {
			for (Queda q : w.todas()) {
				quedas++;
				p.addAll(longeDeTudo(w, q, menores));
			}
			p.addAll(entreElas(w.todas()));
		}
		System.out.printf(Locale.ROOT, "[medida] longe de tudo: %d quedas; a menor folga além do exigido, por coisa: %s%n", quedas, arredondar(menores));
		assertTrue(p.isEmpty(), p.size() + " problemas: " + p.subList(0, Math.min(10, p.size())));
		assertTrue(quedas > 20, "poucas quedas nos mundos: " + quedas);
		// cada coisa foi medida ao menos uma vez (senão a conferência dela não conferiu nada)
		for (String coisa : List.of("rodovia", "acesso", "aeroporto", "a_propria_planta", "trilho", "reserva", "povoado", "ruina", "vulcao", "pista",
				"trilha_da_pista")) {
			assertTrue(menores.containsKey(coisa), "nenhuma medida de " + coisa + ": " + menores.keySet());
		}
		// as provas: uma queda de mentira no meio de uma rodovia, de um trilho, de uma reserva e de um acesso do mundo 11, e uma no meio
		// de um aeroporto, são pegas
		Mundo w = MUNDOS.get(0);
		Coisas tudo = coisas(w);
		Trecho rodovia = null;
		for (Trecho t : tudo.rodovias()) {
			if (t.comprimento() > 2000) {
				rodovia = t;
				break;
			}
		}
		assertTrue(rodovia != null, "o mundo 11 sem rodovia longa");
		provar(w, rodovia.xs()[rodovia.xs().length / 2], rodovia.zs()[rodovia.xs().length / 2], "rodovia");
		Ferrovias.Trilho trilho = null;
		for (Ferrovias.Trilho t : tudo.trilhos()) {
			if (t.papel() == Ferrovias.Papel.LINHA && t.trecho().comprimento() > 2000) {
				trilho = t;
				break;
			}
		}
		assertTrue(trilho != null, "o mundo 11 sem linha de trem longa");
		provar(w, trilho.trecho().xs()[trilho.trecho().xs().length / 2], trilho.trecho().zs()[trilho.trecho().xs().length / 2], "trilho");
		assertFalse(tudo.reservas().isEmpty(), "o mundo 11 sem reserva");
		Terminais.Reserva r = tudo.reservas().get(tudo.reservas().size() / 2);
		provar(w, (r.x0() + r.x1()) / 2.0, (r.z0() + r.z1()) / 2.0, "reserva");
		Sitio s = tudo.sitios().get(0);
		Trecho acesso = s.acesso();
		provar(w, acesso.xs()[acesso.xs().length / 2], acesso.zs()[acesso.xs().length / 2], "acesso");
		provar(w, s.cx() + 0.5, s.cz() + 0.5, "aeroporto");
		// e uma no meio de uma pista de terra e uma no meio da trilha dela
		Pistas.Sitio ps = null;
		for (Pistas.Sitio k : tudo.pistas()) {
			if (!k.trilhas().isEmpty()) {
				ps = k;
				break;
			}
		}
		assertTrue(ps != null, "o mundo 11 sem pista de terra com trilha");
		provar(w, ps.cx(), ps.cz(), "pista");
		double[] t = ps.trilhas().get(0);
		provar(w, (t[0] + t[2]) / 2, (t[1] + t[3]) / 2, "trilha_da_pista");
	}

	/** As quedas de uma QuedasDoMundo nos aeroportos e nas células do ermo do mundo 'w' (a mesma ordem do mundo()). */
	static List<Queda> quedasDe(QuedasDoMundo q, Mundo w) {
		List<Queda> todas = new ArrayList<>();
		for (Sitio s : w.sitios()) {
			Queda h1 = q.daAproximacao(s);
			if (h1 != null) {
				todas.add(h1);
			}
		}
		for (int cx = 0; cx < LADO / QuedasDoMundo.CELULA_ERMO; cx++) {
			for (int cz = 0; cz < LADO / QuedasDoMundo.CELULA_ERMO; cz++) {
				Queda h2 = q.doErmo(cx, cz);
				if (h2 != null) {
					todas.add(h2);
				}
			}
		}
		return todas;
	}

	/** O que identifica uma queda (o lugar, o rumo e o caminho): a mesma queda nas duas contas dá o mesmo texto. */
	static String identidade(Queda q) {
		double[] p = q.principal();
		double[] d = q.direcao();
		return String.format(Locale.ROOT, "%s %s %s %.3f,%.3f %.5f,%.5f %.3f", q.onde(), q.tipo(), q.porte(), p[0], p[1], d[0], d[1], q.comprimento());
	}

	/**
	 * A DISTÂNCIA DE VERDADE do núcleo da forma 'f' (que não encosta na pista) até o chão da pista (o núcleo mais a MISTURA) e até as
	 * trilhas candidatas: a menor, nos pontos da BEIRA dos discos que formam o núcleo (o caminho a cada 1 bloco, cada disco a cada 2
	 * graus: a beira do núcleo fica neles), pela distância exata até o núcleo da pista e até cada segmento de trilha. Fica até ~1,3 acima
	 * da de verdade (as amostras). Independente da conta da QuedasDoMundo (que anda o caminho e soma a folga).
	 */
	static double ateAPista(Forma f, Pistas.Sitio s) {
		double menor = Double.MAX_VALUE;
		int n = (int) Math.ceil(f.comprimento());
		for (int k = 0; k <= n; k++) {
			double t = (double) k / n;
			double[] c = f.em(t);
			double w = f.meia(t);
			for (int g = 0; g < 180; g++) {
				double x = c[0] + w * Math.cos(Math.PI * g / 90);
				double z = c[1] + w * Math.sin(Math.PI * g / 90);
				menor = Math.min(menor, Math.max(0, s.distanciaAoNucleo(x, z) - Pistas.MISTURA));
				for (double[] tr : s.trilhas()) {
					menor = Math.min(menor, aoSegmento(x, z, tr[0], tr[1], tr[2], tr[3]));
				}
			}
		}
		return menor;
	}

	/**
	 * A conta da pista da QuedasDoMundo (pertoDaPista, com a 'folgaDaConta') contra a distância de verdade (ateAPista), nas formas
	 * 'formas' em volta da pista 's': a que fica a menos de folga − 0,5 tem de ser pega; a que fica a mais de folga + 5, não (a conta
	 * soma 2 e amostra o caminho a cada 2; a distância daqui, até 1,3 acima). Devolve os problemas; 'casos' recebe {pegas, livres}.
	 */
	static List<String> contaDaPista(List<Forma> formas, Pistas.Sitio s, double folga, double folgaDaConta, int[] casos) {
		List<String> p = new ArrayList<>();
		for (Forma f : formas) {
			double d = ateAPista(f, s);
			boolean perto = QuedasDoMundo.pertoDaPista(f, s, folgaDaConta);
			if (d < folga - 0.5) {
				casos[0]++;
				if (!perto) {
					p.add(String.format(Locale.ROOT, "a forma a %.1f da pista %s não foi pega (a folga %.0f)", d, s, folga));
				}
			} else if (d > folga + 5) {
				casos[1]++;
				if (perto) {
					p.add(String.format(Locale.ROOT, "a forma a %.1f da pista %s foi pega (a folga %.0f)", d, s, folga));
				}
			}
		}
		return p;
	}

	/**
	 * A QUEDA FOGE DAS PISTAS DE TERRA (a integração do M4A2f e g, 09/10/2026):
	 * - a conta da QuedasDoMundo (pertoDaPista) contra a distância de verdade: formas de 3 meias larguras, alargando ou não, e 2 rumos em
	 *   volta de 8 pistas do mundo 11 (16 direções, a distância de 0,5 a 1,3 vez a folga), a da H2 (200 + a BORDA); a prova: a conta com
	 *   a folga 20 menor deixa passar as que ficam perto;
	 * - o mesmo mundo SEM as pistas (o Pistas com um chão que reprova todo sítio): as quedas que cairiam perto de uma pista, pela conta
	 *   daqui, saem do lugar (ou somem) no mundo com as pistas; impresso, com quantas quedas mudaram.
	 */
	@Test
	void aQuedaFogeDasPistasDeTerra() {
		Mundo w11 = MUNDOS.get(0);
		List<Pistas.Sitio> pistas = new ArrayList<>();
		for (Pistas.Sitio s : coisas(w11).pistas()) {
			if (!s.trilhas().isEmpty() && pistas.size() < 8) {
				pistas.add(s);
			}
		}
		assertTrue(pistas.size() >= 4, "poucas pistas de terra no mundo 11: " + pistas.size());
		double folga = QuedasDoMundo.PISTA_H2 + QuedasDoMundo.BORDA;
		List<String> p = new ArrayList<>();
		List<String> prova = new ArrayList<>();
		int[] casos = new int[2];
		int[] casosDaProva = new int[2];
		for (Pistas.Sitio s : pistas) {
			List<Forma> formas = new ArrayList<>();
			for (int k = 0; k < 16; k++) {
				double a = Math.PI * 2 * k / 16;
				for (double frac : new double[] {0.5, 0.8, 0.9, 0.95, 1.05, 1.1, 1.3}) {
					// do meio da pista para fora, na direção a; a forma começa onde o núcleo da pista fica a frac × (folga + a mistura) + w0
					// (o núcleo da forma nunca encosta no chão da pista: a distância de verdade fica na beira dos discos)
					double w0 = 22 + 6 * (k % 3);
					double w1 = w0 + (k % 2 == 0 ? 0 : 20);
					double alvo = frac * (folga + Pistas.MISTURA) + w0;
					double r = 0;
					while (r < 4000 && s.distanciaAoNucleo(s.cx() + Math.cos(a) * r, s.cz() + Math.sin(a) * r) < alvo) {
						r += 1;
					}
					double sx = s.cx() + Math.cos(a) * r;
					double sz = s.cz() + Math.sin(a) * r;
					// o caminho para fora (k par) ou de lado (k ímpar)
					double dir = k % 2 == 0 ? a : a + Math.PI / 2;
					formas.add(new Forma(sx, sz, Math.cos(dir), Math.sin(dir), 40, w0, w1));
				}
			}
			p.addAll(contaDaPista(formas, s, folga, folga, casos));
			prova.addAll(contaDaPista(formas, s, folga, folga - 20, casosDaProva));
		}
		System.out.printf(Locale.ROOT, "[medida] a conta da pista de terra (pertoDaPista, a folga %.0f): %d pistas do mundo 11, %d formas perto (pegas) e %d longe "
				+ "(livres) pela distância de verdade; com a folga 20 menor, %d problemas%n", folga, pistas.size(), casos[0], casos[1], prova.size());
		assertTrue(p.isEmpty(), p.size() + " problemas: " + p.subList(0, Math.min(10, p.size())));
		assertTrue(casos[0] > 100 && casos[1] > 100, "poucos casos: " + casos[0] + " / " + casos[1]);
		// a prova: a conta com a folga 20 menor deixa passar formas que ficam perto
		assertFalse(prova.isEmpty(), "a conta com a folga menor passou");
		// o mesmo mundo sem as pistas: as quedas que cairiam perto de uma pista mudam de lugar com as pistas
		StringBuilder t = new StringBuilder();
		int pertoNosMundos = 0;
		for (Mundo w : MUNDOS) {
			Pistas nenhuma = new Pistas(w.povoados(), w.ferrovias(), w.aeroportos(), w.vulcoes(), (x, z) -> 64 + 40 * (Math.floorMod(x * 31 + z * 17, 3) - 1));
			QuedasDoMundo semPistas = new QuedasDoMundo(w.povoados(), w.ferrovias(), w.aeroportos(), w.vulcoes(), w.greide(), w.desgaste(), nenhuma);
			List<Queda> antes = quedasDe(semPistas, w);
			Set<String> com = new HashSet<>();
			for (Queda q : w.todas()) {
				com.add(identidade(q));
			}
			int perto = 0;
			int mudaram = 0;
			for (Queda q : antes) {
				Map<String, Double> m = new TreeMap<>();
				List<String> problemas = longeDeTudo(w, q, m);
				List<String> daPista = problemas.stream().filter(k -> k.contains(" de pista ") || k.contains(" de trilha_da_pista ")).toList();
				boolean naPista = !daPista.isEmpty();
				boolean mudou = !com.contains(identidade(q));
				if (naPista) {
					System.out.println("[medida] sem as pistas, no mundo " + w.sal() + ": " + daPista);
				}
				perto += naPista ? 1 : 0;
				mudaram += mudou ? 1 : 0;
				if (naPista && !mudou) {
					p.add(w.sal() + ": a queda perto da pista ficou no mesmo lugar: " + q);
				}
			}
			assertTrue(semPistas.motivos().get("pista") == 0, "o mundo sem pistas recusou por pista: " + semPistas.motivos());
			pertoNosMundos += perto;
			t.append(String.format(Locale.ROOT, "mundo %d: %d quedas sem as pistas, %d perto de uma pista pela conta daqui, %d mudaram com as pistas (agora %d; "
					+ "os lugares recusados por pista %d); ", w.sal(), antes.size(), perto, mudaram, w.todas().size(), w.quedas().motivos().get("pista")));
		}
		System.out.println("[medida] o mundo sem as pistas de terra: " + t);
		assertTrue(p.isEmpty(), p.toString());
		// a prova pelo código de produção: sem as pistas (a regra de antes da integração), alguma queda dos mundos cai perto de uma pista, e
		// o longe de tudo a reprova; com elas, a mesma queda muda de lugar (acima)
		assertTrue(pertoNosMundos > 0, "nenhuma queda do mundo sem as pistas cai perto de uma pista: a prova não prova nada");
	}

	/** A prova: a queda de mentira em (x, z) é pega pelo longe de tudo, e pela coisa dita. */
	static void provar(Mundo w, double x, double z, String coisa) {
		List<String> provas = longeDeTudo(w, falsa(x, z, 1, 0, w.desgaste()), new TreeMap<>());
		assertTrue(provas.stream().anyMatch(k -> k.contains(" de " + coisa + " ")), "a queda em cima de " + coisa + " não foi pega: " + provas);
	}

	static Map<String, Double> arredondar(Map<String, Double> m) {
		Map<String, Double> s = new TreeMap<>();
		m.forEach((k, v) -> s.put(k, Math.round(v * 10) / 10.0));
		return s;
	}

	/** Uma queda de mentira (a prova): o caminho de 60 a partir de (x, z), na direção (dx, dz), o chão plano em 64. */
	static Queda falsa(double x, double z, double dx, double dz, Desgaste d) {
		Forma f = new Forma(x, z, dx, dz, 60, 20, 20);
		return new Queda(Onde.ERMO, Tipo.QUEDA, "jato_medio", false, 1, 0, f, 0.8, 0, 0, List.of(), 0, 1, null, 0, 0, new int[] {0, 0, 1, 1},
				new int[] {64}, null, null, d);
	}

	// ============================================================================================== a aproximação e a planta

	/**
	 * A H1 fica além da planta: a beira do chão dela a 16 ou mais do alcance do aeroporto (a cerca, a mistura do chão e as luzes de
	 * aproximação), nenhuma luz de aproximação (o objeto da planta) no chão da queda nem a menos de 16 dela, e nenhuma coluna do chão
	 * da planta (PlantaDoAeroporto.noChao: a mistura e o corredor do acidente) no chão da queda.
	 */
	static List<String> alemDaPlanta(Queda q, PlantaDoAeroporto planta, double[] menor) {
		List<String> p = new ArrayList<>();
		List<int[]> b = beira(q);
		double d = aoRetangulo(q, b, q.sitio().alcance());
		menor[0] = Math.min(menor[0], d);
		if (d < 16 - TOLERANCIA) {
			p.add(String.format(Locale.ROOT, "%s a %.1f do alcance da planta", q, d));
		}
		for (PlantaDoAeroporto.Objeto o : planta.objetos()) {
			if (o.coisa() == PlantaDoAeroporto.Coisa.APROXIMACAO && aoPonto(q, b, o.x() + 0.5, o.z() + 0.5) < 16) {
				p.add(q + ": a luz de aproximação em (" + o.x() + ", " + o.z() + ") a menos de 16");
			}
		}
		for (int[] k : b) {
			if (planta.noChao(k[0], k[1])) {
				p.add(q + ": a coluna (" + k[0] + ", " + k[1] + ") é do chão da planta");
				break;
			}
		}
		return p;
	}

	/**
	 * O destroço principal da H1 a 'daCabeceira' da cabeceira e 'v' do eixo fica fora do cone da faixa (a lateral até max(LATERAL,
	 * CONE × a distância), no máximo LATERAL_ABERTA; 1 de folga)?
	 */
	static boolean foraDoCone(double daCabeceira, double v) {
		return Math.abs(v) > Math.max(QuedasDoMundo.LATERAL, Math.min(QuedasDoMundo.LATERAL_ABERTA, QuedasDoMundo.CONE * daCabeceira)) + 1;
	}

	@Test
	void aAproximacaoFicaAlemDaPlantaEDasLuzes() {
		List<String> p = new ArrayList<>();
		double[] menor = {Double.MAX_VALUE};
		int conferidas = 0;
		int abertas = 0;
		double angulo = 0;
		// a mais torta: a distância da cabeceira e o lado
		double[] maisTorta = new double[2];
		int[] pousando = new int[2];
		for (Mundo w : MUNDOS) {
			for (Queda q : w.todas()) {
				if (q.onde() != Onde.APROXIMACAO) {
					continue;
				}
				PlantaDoAeroporto planta = PlantaDoAeroporto.de(q.sitio(), w.povoados(), w.ferrovias(), w.greide(), w.desgaste(), PESOS);
				p.addAll(alemDaPlanta(q, planta, menor));
				conferidas++;
			}
		}
		for (int k = 0; k < APROXIMACAO.size(); k++) {
			Queda q = APROXIMACAO.get(k);
			if (k < 60) {
				PlantaDoAeroporto planta = PlantaDoAeroporto.de(q.sitio(), vazio, semTrem, greideVazio, desgasteVazio, PESOS);
				p.addAll(alemDaPlanta(q, planta, menor));
				conferidas++;
			}
			// a distância do destroço principal à cabeceira, ao longo do eixo, e o lado de cá ou de lá (pousando ou decolando)
			Sitio s = q.sitio();
			double[] pr = q.principal();
			double u = s.emX() ? pr[0] - 0.5 - s.cx() : pr[1] - 0.5 - s.cz();
			double v = s.emX() ? (pr[1] - 0.5 - s.cz()) * s.sv() : (pr[0] - 0.5 - s.cx()) * s.sv();
			double daCabeceira = Math.abs(u) - s.medidas().lp() / 2.0;
			if (daCabeceira < QuedasDoMundo.PERTO_DA_CABECEIRA - 1 || daCabeceira > QuedasDoMundo.LONGE_DA_CABECEIRA + QuedasDoMundo.MAIS_LONGE + 1
					|| foraDoCone(daCabeceira, v)) {
				p.add(String.format(Locale.ROOT, "%s: o destroço principal a %.0f da cabeceira e %.0f do eixo", q, daCabeceira, v));
			}
			double esteAngulo = Math.toDegrees(Math.atan2(Math.abs(v), daCabeceira));
			if (esteAngulo > angulo) {
				angulo = esteAngulo;
				maisTorta[0] = daCabeceira;
				maisTorta[1] = v;
			}
			// além da faixa do estudo (as tentativas depois das NA_LINHA primeiras: a faixa aberta)
			abertas += daCabeceira > QuedasDoMundo.LONGE_DA_CABECEIRA + 1 || Math.abs(v) > QuedasDoMundo.LATERAL + 1 ? 1 : 0;
			double[] d = q.direcao();
			double aoLongo = s.emX() ? d[0] : d[1];
			pousando[aoLongo * Math.signum(u) < 0 ? 0 : 1]++;
		}
		System.out.printf(Locale.ROOT, "[medida] a aproximação: %d conferidas com a planta; a menor distância ao alcance da planta %.1f (o exigido 16); "
				+ "pousando %d, decolando %d; %d de %d além da faixa do estudo (a faixa aberta, depois das %d primeiras tentativas); o mais torto a %.1f graus "
				+ "do eixo, a %.0f da cabeceira e %.0f de lado (o canto da faixa do estudo, %.1f)%n", conferidas, menor[0], pousando[0], pousando[1], abertas,
				APROXIMACAO.size(), QuedasDoMundo.NA_LINHA, angulo, maisTorta[0], Math.abs(maisTorta[1]),
				Math.toDegrees(Math.atan2(QuedasDoMundo.LATERAL, QuedasDoMundo.PERTO_DA_CABECEIRA)));
		assertTrue(p.isEmpty(), p.size() + " problemas: " + p.subList(0, Math.min(10, p.size())));
		assertTrue(angulo <= Math.toDegrees(Math.atan2(QuedasDoMundo.LATERAL + 1, QuedasDoMundo.PERTO_DA_CABECEIRA - 1)), "o mais torto: " + angulo);
		// a prova do cone (⛑ 09/10/2026, a revisão): a faixa aberta da primeira versão (±600 em qualquer distância) punha o destroço a 400
		// da cabeceira e 600 de lado, e o cone o pega; o canto da faixa do estudo e a ponta do cone, não
		assertTrue(foraDoCone(400, 600), "o lugar de 400 e 600 de lado ficou no cone");
		assertFalse(foraDoCone(400, QuedasDoMundo.LATERAL) || foraDoCone(5000, QuedasDoMundo.LATERAL_ABERTA));
		assertTrue(dentroDe3Sigma(pousando[0], APROXIMACAO.size(), QuedasDoMundo.POUSANDO), "pousando: " + pousando[0] + " de " + APROXIMACAO.size());
		// a prova: a queda de mentira em cima da cabeceira do primeiro sintético é pega
		Sitio s = SINTETICOS.get(0);
		double[] cabeceira = QuedasDoMundo.noMundo(s, s.medidas().lp() / 2.0, 0);
		Forma f = new Forma(cabeceira[0], cabeceira[1], 1, 0, 60, 20, 20);
		Queda falsa = new Queda(Onde.APROXIMACAO, Tipo.QUEDA, "jato_medio", false, 1, 0, f, 0.8, 0, 0, List.of(), 0, 1, s, 0, 0, new int[] {0, 0, 1, 1},
				new int[] {64}, null, null, desgasteVazio);
		PlantaDoAeroporto planta = PlantaDoAeroporto.de(s, vazio, semTrem, greideVazio, desgasteVazio, PESOS);
		assertFalse(alemDaPlanta(falsa, planta, new double[] {Double.MAX_VALUE}).isEmpty());
	}

	// ============================================================================================== a superfície e a marca

	/** Os problemas da superfície e da marca de uma queda (numa grade de 2 colunas); 'maiorCorte' recebe o maior |planejado − cru|. */
	static List<String> superficie(Queda q, Greide.Chao cru, int[] maiorCorte, int[] contagem) {
		return superficie(q, cru, maiorCorte, contagem, q.raioDoFogo());
	}

	/** O mesmo, conferindo o queimado contra o fogo de raio 'raioDoFogo' (a prova: outro raio). */
	static List<String> superficie(Queda q, Greide.Chao cru, int[] maiorCorte, int[] contagem, double raioDoFogo) {
		List<String> p = new ArrayList<>();
		int[] c = q.caixa();
		double[] pr = q.principal();
		int maisFundo = 0;
		int fuligens = 0;
		for (int x = c[0]; x <= c[2]; x += 2) {
			for (int z = c[1]; z <= c[3]; z += 2) {
				if (!q.noNucleo(x, z)) {
					if (q.topo(x, z) != null || q.marca(x, z) != null) {
						p.add(q + ": o topo ou a marca fora do núcleo em (" + x + ", " + z + ")");
					}
					continue;
				}
				int liso = q.alvoLiso(x, z);
				maiorCorte[0] = Math.max(maiorCorte[0], Math.abs(liso - cru.em(x, z)));
				Marca m = q.marca(x, z);
				int delta = m == null ? 0 : m.delta();
				if (q.topo(x, z) != liso + delta) {
					p.add(q + ": o topo em (" + x + ", " + z + ") não é a superfície mais a marca");
				}
				if (q.alvo(x, z, 999) != liso) {
					p.add(q + ": o alvo do núcleo depende do chão de agora em (" + x + ", " + z + ")");
				}
				if (m == null) {
					continue;
				}
				contagem[0]++;
				maisFundo = Math.min(maisFundo, delta);
				if (delta < -5 || delta > 1) {
					p.add(q + ": a marca " + delta + " em (" + x + ", " + z + ")");
				}
				if (m.fuligem()) {
					fuligens++;
					if (Math.hypot(x + 0.5 - pr[0], z + 0.5 - pr[1]) > raioDoFogo * 1.25 + 1e-9) {
						p.add(q + ": o queimado longe do fogo em (" + x + ", " + z + ")");
					}
				}
				// o sulco (sem ponto de impacto) só na queda inteira e na barriga
				boolean noPonto = false;
				for (Ponto k : q.pontos()) {
					noPonto |= k.impacto() != Impacto.SEM && Math.hypot(x + 0.5 - k.x(), z + 0.5 - k.z()) < k.raio() + 4;
				}
				if (delta != 0 && !noPonto && q.tipo() != Tipo.QUEDA && q.tipo() != Tipo.BARRIGA) {
					p.add(q + ": o sulco num tipo sem sulco em (" + x + ", " + z + ")");
				}
			}
		}
		if (raioDoFogo > 0 && fuligens == 0) {
			p.add(q + ": com fogo e sem o chão queimado");
		}
		if (raioDoFogo == 0 && fuligens > 0) {
			p.add(q + ": sem fogo e com o chão queimado");
		}
		if (q.tipo() == Tipo.NARIZ) {
			Ponto b = q.pontos().get(0);
			double esperado = q.inclinacao() >= QuedasDoMundo.ENGOLE_MAIS ? QuedasDoMundo.FUNDURA_DO_BURACO[1] : QuedasDoMundo.FUNDURA_DO_BURACO[0];
			if (b.impacto() != Impacto.BURACO || Math.abs(b.fundura() - esperado) > 1e-9 || q.inclinacao() < 20 || q.inclinacao() > 35) {
				p.add(q + ": o buraco do nariz fora da inclinação dele");
			}
			// o fundo plano: logo atrás da parede da frente e no meio do comprimento do buraco
			double[] d = q.direcao();
			for (double atras : new double[] {0.6, b.raio() / 2}) {
				int x = (int) Math.floor(b.x() - d[0] * atras);
				int z = (int) Math.floor(b.z() - d[1] * atras);
				Marca m = q.marca(x, z);
				if (m == null || m.delta() != -(int) Math.round(b.fundura())) {
					p.add(q + ": o buraco do nariz sem o fundo plano a " + atras + " da parede (" + (m == null ? "nada" : m.delta()) + ")");
				}
			}
		}
		if (q.tipo() == Tipo.CAUDA && (q.pontos().size() < 2 || q.pontos().size() > 3 || q.pontos().get(0).impacto() != Impacto.SEM)) {
			p.add(q + ": a cauda sem os pedaços nas craterinhas");
		}
		return p;
	}

	@Test
	void aSuperficieSegueOChaoCruEAMarcaFicaOndeDeve() {
		List<String> p = new ArrayList<>();
		int[] maiorCorte = {0};
		int[] marcas = {0};
		List<Queda> todas = new ArrayList<>(ERMO.subList(0, Math.min(150, ERMO.size())));
		todas.addAll(APROXIMACAO.subList(0, Math.min(40, APROXIMACAO.size())));
		for (Mundo w : MUNDOS) {
			todas.addAll(w.todas());
		}
		for (Queda q : todas) {
			p.addAll(superficie(q, QuedasDoMundoTest::chao, maiorCorte, marcas));
		}
		// o corte e o aterro, separados, em cada coluna do chão: no assento (o plano), na volta e no campo (o chão suavizado com o teto)
		double[] noAssento = new double[4];
		double[] naVolta = new double[4];
		double[] fora = new double[4];
		for (Queda k : todas) {
			corteSeparado(k, QuedasDoMundoTest::chao, noAssento, naVolta, fora);
		}
		System.out.printf(Locale.ROOT, "[medida] a superfície de %d quedas (o chão de relevo): o maior |planejado − cru| no núcleo %d (numa grade de 2); em cada "
				+ "coluna do chão, no assento o maior %.0f e a média %.2f (%.0f colunas, %.0f acima de %d), na volta o maior %.0f e a média %.2f (%.0f colunas, %.0f "
				+ "acima de %d), no campo (o resto do núcleo e a borda) o maior %.0f e a média %.2f (%.0f colunas, %.0f acima de %d); %d colunas marcadas (numa grade "
				+ "de 2)%n", todas.size(), maiorCorte[0], noAssento[0], noAssento[1] / Math.max(1, noAssento[2]), noAssento[2], noAssento[3],
				QuedasDoMundo.CORTE_DO_ASSENTO, naVolta[0], naVolta[1] / Math.max(1, naVolta[2]), naVolta[2], naVolta[3], QuedasDoMundo.TETO_DA_VOLTA, fora[0],
				fora[1] / Math.max(1, fora[2]), fora[2], fora[3], QuedasDoMundo.TETO_DO_CAMPO, marcas[0]);
		assertTrue(p.isEmpty(), p.size() + " problemas: " + p.subList(0, Math.min(10, p.size())));
		// o maior corte ou aterro de uma coluna (entre os pontos medidos, o relevo abaixo da grade): a guarda da medida (impressa no
		// docs/arquitetura/12-os-aeroportos.md); nos pontos medidos, o limite é o da regra (abaixo)
		assertTrue(maiorCorte[0] <= CORTE_DE_GUARDA, "a terraplenagem: " + maiorCorte[0]);
		// a regra dos assentos, pela conta daqui (o assento, a volta, o degrau do caminho e a superfície nos nós de 16)
		List<String> regra = new ArrayList<>();
		for (Queda k : todas) {
			regra.addAll(regraDosAssentos(k, QuedasDoMundoTest::chao));
		}
		assertTrue(regra.isEmpty(), regra.size() + " fora da regra dos assentos: " + regra.subList(0, Math.min(10, regra.size())));
		// o corte e o aterro do /dd aviao contar (QuedasDoMundo.corteEAterro) são os desta conta: nas quedas do mundo 11, o mesmo maior
		Mundo w11 = MUNDOS.get(0);
		for (Queda k : w11.todas()) {
			int[] daqui = {0};
			superficie(k, QuedasDoMundoTest::chao, daqui, new int[1]);
			double[] ca = w11.quedas().corteEAterro(k, 2);
			assertEquals(daqui[0], (int) ca[0], k + ": o corteEAterro " + ca[0] + " e a conta daqui " + daqui[0]);
			assertTrue(ca[2] > 0 && ca[1] <= ca[0], k + ": " + java.util.Arrays.toString(ca));
		}
		// a prova do chão: no chão áspero (morros de 25 a cada ~190 blocos), nenhuma queda do ermo acha lugar (o chão reprova)
		Greide aspero = new Greide((x, z) -> 64 + (int) Math.round(25 * Math.sin(x / 30.0) * Math.cos(z / 30.0)));
		QuedasDoMundo q = new QuedasDoMundo(vazio, semTrem, new Aeroportos(vazio, semTrem, Ferrovias.SEM_VULCOES), Ferrovias.SEM_VULCOES, aspero,
				desgasteVazio);
		int achadas = 0;
		for (int cx = 0; cx < 20; cx++) {
			for (int cz = 0; cz < 20; cz++) {
				achadas += q.doErmo(cx, cz) != null ? 1 : 0;
			}
		}
		assertEquals(0, achadas, "no chão áspero: " + q.motivos());
		assertTrue(q.motivos().get("chao") > 0);
		// a prova da conferência: o chão cru 5 acima do de verdade reprova a terraplenagem; e a queda com fogo, sem o fogo na conta da
		// superfície (o raio 0 com as marcas de fogo dela), reprova o queimado
		int[] corte = {0};
		superficie(todas.get(0), (x, z) -> chao(x, z) + 5, corte, new int[1]);
		assertTrue(corte[0] > 2);
		// e o corteEAterro com o chão cru 5 acima (outra QuedasDoMundo, a mesma queda) dá 4 ou mais (o planejado fica a até 1 do cru de
		// verdade); a regra do estudo, num morro de 12
		// debaixo da queda, reprova
		QuedasDoMundo acima = new QuedasDoMundo(vazio, semTrem, new Aeroportos(vazio, semTrem, Ferrovias.SEM_VULCOES), Ferrovias.SEM_VULCOES,
				new Greide((x, z) -> chao(x, z) + 5), desgasteVazio);
		assertTrue(acima.corteEAterro(todas.get(0), 2)[0] >= 4, "o corteEAterro não viu o chão 5 acima");
		double[] pr = todas.get(0).principal();
		assertFalse(regraDosAssentos(todas.get(0), (x, z) -> chao(x, z) + (Math.hypot(x - pr[0], z - pr[1]) < 20 ? 12 : 0)).isEmpty());
		// e um degrau de 12 no caminho, longe do assento (a metade de lá do núcleo 12 acima), também
		Queda longa = null;
		for (Queda k : todas) {
			if (k.comprimento() > 150) {
				longa = k;
				break;
			}
		}
		assertTrue(longa != null);
		double[] meioDoCaminho = longa.toque();
		double[] rumo = longa.direcao();
		assertFalse(regraDosAssentos(longa, (x, z) -> chao(x, z)
				+ ((x - meioDoCaminho[0]) * rumo[0] + (z - meioDoCaminho[1]) * rumo[1] < 40 ? 12 : 0)).isEmpty(), "o degrau de 12 no caminho passou");
		Queda comFogo = null;
		for (Queda k : todas) {
			if (k.raioDoFogo() > 0) {
				comFogo = k;
				break;
			}
		}
		assertTrue(comFogo != null);
		assertTrue(superficie(comFogo, QuedasDoMundoTest::chao, new int[1], new int[1], 0).stream().anyMatch(k -> k.contains("sem fogo e com o chão queimado")));
		assertTrue(superficie(comFogo, QuedasDoMundoTest::chao, new int[1], new int[1], 1).stream().anyMatch(k -> k.contains("o queimado longe do fogo")));
	}

	/**
	 * O DEGRAU NOS QUATRO LADOS (⛑ 09/10/2026, a revisão do M4A2f: o laço só partia do nó perto do núcleo e só olhava o de cima e o da
	 * direita, e o vizinho de longe no lado −x ou −z nunca era conferido): numa grade de 3 × 3 com só o nó do meio perto do núcleo, o
	 * degrau de DEGRAU_DO_CHAO + 1 em cada um dos quatro vizinhos dele reprova; o mesmo degrau entre dois nós longe, não. A prova: o laço
	 * de antes (aqui, a conta antiga) não via o degrau à esquerda nem o de baixo.
	 */
	@Test
	void oDegrauEConferidoNosQuatroLados() {
		boolean[] perto = new boolean[9];
		perto[4] = true;
		int[] vizinhos = {1, 3, 5, 7};
		for (int v : vizinhos) {
			int[] nos = new int[9];
			java.util.Arrays.fill(nos, 64);
			nos[v] = 64 + QuedasDoMundo.DEGRAU_DO_CHAO + 1;
			assertTrue(QuedasDoMundo.degrauDemais(nos, perto, 3, 3), "o degrau no vizinho " + v + " do nó do meio");
		}
		int[] longe = new int[9];
		java.util.Arrays.fill(longe, 64);
		longe[0] = 64 + QuedasDoMundo.DEGRAU_DO_CHAO + 1;
		assertFalse(QuedasDoMundo.degrauDemais(longe, perto, 3, 3), "o degrau entre dois nós longe do núcleo");
		// a prova: a conta de antes (só do nó perto, só para cima e para a direita) deixa passar o degrau à esquerda (1) e o de baixo (3)
		int pegos = 0;
		for (int v : vizinhos) {
			int[] nos = new int[9];
			java.util.Arrays.fill(nos, 64);
			nos[v] = 64 + QuedasDoMundo.DEGRAU_DO_CHAO + 1;
			boolean antes = false;
			for (int i = 0; i < 3; i++) {
				for (int j = 0; j < 3; j++) {
					int k = i * 3 + j;
					if (perto[k] && (i + 1 < 3 && Math.abs(nos[k + 3] - nos[k]) > QuedasDoMundo.DEGRAU_DO_CHAO
							|| j + 1 < 3 && Math.abs(nos[k + 1] - nos[k]) > QuedasDoMundo.DEGRAU_DO_CHAO)) {
						antes = true;
					}
				}
			}
			pegos += antes ? 1 : 0;
		}
		assertEquals(2, pegos, "a conta de antes pegava só 2 dos 4 lados");
	}

	/** O maior corte ou aterro de uma coluna no relevo (a guarda da medida: entre os pontos medidos, o relevo abaixo da grade). */
	static final int CORTE_DE_GUARDA = 12;

	/**
	 * O corte e o aterro de uma queda em CADA COLUNA do chão (o núcleo e a borda: a superfície planejada), separados: no ASSENTO (as
	 * colunas dentro do raio dele), na VOLTA (até VOLTA_DO_ASSENTO além dele) e no CAMPO (o resto); cada um {o maior, a soma, as colunas,
	 * as colunas acima do teto da regra do pedaço, CorteDoChao.tetoDaRegra: CORTE_DO_ASSENTO, TETO_DA_VOLTA e TETO_DO_CAMPO, 4, 6 e 3}.
	 */
	static void corteSeparado(Queda q, Greide.Chao cru, double[] noAssento, double[] naVolta, double[] fora) {
		int[] c = q.caixa();
		QuedasDoMundo.Assento a = q.assento();
		for (int x = c[0]; x <= c[2]; x++) {
			for (int z = c[1]; z <= c[3]; z++) {
				if (!q.noChao(x, z)) {
					continue;
				}
				int d = Math.abs(q.alvoLiso(x, z) - cru.em(x, z));
				int pe = QuedasDoMundo.pedaco(a, x, z);
				double[] m = pe == QuedasDoMundo.ASSENTO ? noAssento : pe == QuedasDoMundo.VOLTA ? naVolta : fora;
				m[0] = Math.max(m[0], d);
				m[1] += d;
				m[2]++;
				m[3] += d > QuedasDoMundo.CorteDoChao.tetoDaRegra(pe) ? 1 : 0;
			}
		}
	}

	/** O chão das células do gerador sobre os cantos dados: em cada coluna, a interpolação (bilinear, arredondada) dos 4 cantos da célula de 4. */
	static Greide.Chao nasCelulas(Greide.Chao cantos) {
		return (x, z) -> RelevoDeMentira.nasCelulas(cantos, x, z);
	}

	/** O relevo serrilhado (RelevoDeMentira.serrilhado: os dentes das serras) nas células do gerador. */
	static int serrilhadoNasCelulas(int x, int z) {
		return RelevoDeMentira.nasCelulas(RelevoDeMentira::serrilhado, x, z);
	}

	/**
	 * O corte e o aterro de CADA COLUNA do chão de uma queda (o núcleo e a borda) contra o teto da regra de cada pedaço (no assento,
	 * CORTE_DO_ASSENTO; na volta, TETO_DA_VOLTA; no campo, desde a segunda medida do jogo de 09/10/2026, TETO_DO_CAMPO) e, de cada pedaço,
	 * o maior de verdade contra o piso e o teto do QuedasDoMundo.corteNasCelulas (o /dd aviao quedas ... corte): os problemas; 'maior'
	 * recebe {o maior do assento, o da volta, o do campo}.
	 */
	static List<String> cadaColuna(QuedasDoMundo qm, Queda q, Greide.Chao cru, int[] maior) {
		List<String> p = new ArrayList<>();
		QuedasDoMundo.Assento a = q.assento();
		int[] c = q.caixa();
		int[] deVerdade = new int[3];
		boolean[] tem = new boolean[3];
		for (int x = c[0]; x <= c[2]; x++) {
			for (int z = c[1]; z <= c[3]; z++) {
				if (!q.noChao(x, z)) {
					continue;
				}
				int d = Math.abs(q.alvoLiso(x, z) - cru.em(x, z));
				int pe = QuedasDoMundo.pedaco(a, x, z);
				deVerdade[pe] = Math.max(deVerdade[pe], d);
				tem[pe] = true;
				maior[pe] = Math.max(maior[pe], d);
				if (d > QuedasDoMundo.CorteDoChao.tetoDaRegra(pe)) {
					p.add(String.format(Locale.ROOT, "%s: %s a coluna (%d, %d) cortada ou aterrada %d", q, QuedasDoMundo.CorteDoChao.PEDACOS[pe], x, z, d));
				}
			}
		}
		QuedasDoMundo.CorteDoChao nc = qm.corteNasCelulas(q);
		for (int pe = 0; pe < 3; pe++) {
			if (tem[pe] && (deVerdade[pe] > nc.teto()[pe] || deVerdade[pe] < nc.piso()[pe])) {
				p.add(String.format(Locale.ROOT, "%s: %s, o maior de verdade %d fora do piso %d e do teto %d", q, QuedasDoMundo.CorteDoChao.PEDACOS[pe],
						deVerdade[pe], nc.piso()[pe], nc.teto()[pe]));
			}
		}
		return p;
	}

	/** As quedas do ermo (30 × 30 células) e da aproximação (300 aeroportos sintéticos, a semente 31) de uma QuedasDoMundo de mundo vazio. */
	static List<Queda> quedasDoTeto(QuedasDoMundo qm, List<int[]> celulasComQueda) {
		List<Queda> qs = new ArrayList<>();
		for (int cx = 0; cx < 30; cx++) {
			for (int cz = 0; cz < 30; cz++) {
				Queda q = qm.doErmo(cx, cz);
				if (q != null) {
					qs.add(q);
					if (celulasComQueda != null) {
						celulasComQueda.add(new int[] {cx, cz});
					}
				}
			}
		}
		Random r = new Random(31);
		for (int k = 0; k < 300; k++) {
			Queda q = qm.daAproximacao(sintetico(r, k * 40000));
			if (q != null) {
				qs.add(q);
			}
		}
		return qs;
	}

	/**
	 * O teto de cada coluna num chão, nas duas regras (a dos assentos, a do jogo, e a dos assentos sem o teto do campo, a de antes da
	 * segunda medida do jogo): as mesmas quedas (o lugar não muda), {os problemas da regra do jogo, os da de antes}, e o maior de cada
	 * pedaço de cada uma em maiores[0] e maiores[1]. Impresso.
	 */
	static List<List<String>> tetoNasDuasRegras(String nome, Greide.Chao chao, int[][] maiores) {
		Aeroportos semAeroportos = new Aeroportos(vazio, semTrem, Ferrovias.SEM_VULCOES);
		List<List<String>> saida = new ArrayList<>();
		List<Queda> antes = null;
		for (QuedasDoMundo.Regra regra : List.of(QuedasDoMundo.Regra.ASSENTOS, QuedasDoMundo.Regra.ASSENTOS_SEM_TETO)) {
			QuedasDoMundo qm = new QuedasDoMundo(vazio, semTrem, semAeroportos, Ferrovias.SEM_VULCOES, new Greide(chao), desgasteVazio, regra);
			List<Queda> qs = quedasDoTeto(qm, null);
			List<String> p = new ArrayList<>();
			int[] maior = maiores[saida.size()];
			for (Queda q : qs) {
				p.addAll(cadaColuna(qm, q, chao, maior));
			}
			if (antes != null) {
				assertEquals(antes.size(), qs.size(), nome + ": as quedas das duas regras");
				for (int i = 0; i < qs.size(); i++) {
					assertTrue(java.util.Arrays.equals(antes.get(i).principal(), qs.get(i).principal()), nome + ": o lugar mudou com a regra: " + qs.get(i));
				}
			}
			antes = qs;
			// a escolha (c) do teto do campo, recusar o lugar (só a medida, impressa): na regra de antes, as quedas com um canto do campo além
			// do teto (o piso) e as com uma coluna do campo que os cantos da célula não garantem até o teto
			String recusar = "";
			if (regra == QuedasDoMundo.Regra.ASSENTOS_SEM_TETO) {
				int peloPiso = 0;
				int peloTeto = 0;
				for (Queda q : qs) {
					int[] k = campoNosCantos(q, chao);
					peloPiso += k[0] > QuedasDoMundo.TETO_DO_CAMPO ? 1 : 0;
					peloTeto += k[1] > QuedasDoMundo.TETO_DO_CAMPO ? 1 : 0;
				}
				recusar = String.format(Locale.ROOT, "; recusar o lugar (a escolha c) tiraria %d quedas pelos cantos do campo e %d pelo teto de cada coluna dele", peloPiso,
						peloTeto);
			}
			System.out.printf(Locale.ROOT, "[medida] o teto de cada coluna (%s, %d quedas), a regra %s: o maior corte ou aterro no assento %d (o teto %d), na volta %d "
					+ "(o teto %d), no campo, o resto do núcleo e a borda, %d (o teto %d); %d colunas além do teto%s%n", nome, qs.size(), qm.regra(), maior[0],
					QuedasDoMundo.CORTE_DO_ASSENTO, maior[1], QuedasDoMundo.TETO_DA_VOLTA, maior[2], QuedasDoMundo.TETO_DO_CAMPO, p.size(), recusar);
			saida.add(p);
		}
		return saida;
	}

	/**
	 * O campo de uma queda pelos cantos das células (a escolha c do teto do campo, recusar o lugar): {o maior |alvoLiso − cru| nos cantos
	 * que ficam no campo, o maior que os cantos garantem numa coluna do campo (alvoLiso − o canto mais baixo e o mais alto − alvoLiso)}.
	 */
	static int[] campoNosCantos(Queda q, Greide.Chao chao) {
		int[] c = q.caixa();
		int[] maior = new int[2];
		for (int x = c[0]; x <= c[2]; x++) {
			for (int z = c[1]; z <= c[3]; z++) {
				if (!q.noChao(x, z) || QuedasDoMundo.pedaco(q.assento(), x, z) != QuedasDoMundo.CAMPO) {
					continue;
				}
				int x0 = Math.floorDiv(x, 4) * 4;
				int z0 = Math.floorDiv(z, 4) * 4;
				int[] k = {chao.em(x0, z0), chao.em(x0 + 4, z0), chao.em(x0, z0 + 4), chao.em(x0 + 4, z0 + 4)};
				int alvo = q.alvoLiso(x, z);
				int baixo = Math.min(Math.min(k[0], k[1]), Math.min(k[2], k[3]));
				int alto = Math.max(Math.max(k[0], k[1]), Math.max(k[2], k[3]));
				maior[1] = Math.max(maior[1], Math.max(alvo - baixo, alto - alvo));
				if (x == x0 && z == z0) {
					maior[0] = Math.max(maior[0], Math.abs(alvo - k[0]));
				}
			}
		}
		return maior;
	}

	/**
	 * O CORTE E O ATERRO DE CADA COLUNA TÊM TETO (09/10/2026, a revisão: o limite da regra dos assentos valia só nos pontos medidos, a grade
	 * de 8 do assento e os nós de 16 da volta; no relevo dos testes, até 6 numa coluna do assento). No chão das células do gerador (o
	 * RelevoDeMentira.nasCelulas: o chão de cada coluna entre os 4 cantos da célula de 4 dela, como o gerador do 1.20.1 dá), o ermo do mundo
	 * vazio (30 × 30 células) e 300 aeroportos sintéticos: em cada coluna do chão (o núcleo e a borda), o assento até CORTE_DO_ASSENTO, a
	 * volta até TETO_DA_VOLTA e, desde a segunda medida do jogo (09/10/2026), o campo até TETO_DO_CAMPO, e o maior de verdade de cada
	 * pedaço entre o piso e o teto do corteNasCelulas (o /dd aviao quedas ... corte). O teto do campo nas duas regras, com as mesmas quedas:
	 * no relevo nas células, a regra de antes (Regra.ASSENTOS_SEM_TETO) fica em 3 no campo (o relevo é liso abaixo da oitava de 32: ele não
	 * mostra o 14 do jogo; o caso do jogo é o oCampoDeitaNoChaoDeVerdadeNaCrista); no relevo SERRILHADO (os dentes das serras, mais áspero),
	 * a de antes passa do teto do campo, e a do jogo não. As provas: (a) um morrote de 9 num canto da grade de 4 que a de 8 não vê, debaixo
	 * do assento de uma queda, a tira do lugar (e a grade de 8, a da primeira versão, via o mesmo chão do lugar inteiro); (b) uma coluna 20
	 * acima no meio de uma célula do assento (um chão que o gerador não dá) passa do teto, e a conta daqui a pega; (c) a regra de antes no
	 * serrilhado passa do teto do campo.
	 */
	@Test
	void oCorteDeCadaColunaTemTeto() {
		Greide.Chao celulas = RelevoDeMentira::nasCelulas;
		Aeroportos semAeroportos = new Aeroportos(vazio, semTrem, Ferrovias.SEM_VULCOES);
		QuedasDoMundo qm = new QuedasDoMundo(vazio, semTrem, semAeroportos, Ferrovias.SEM_VULCOES, new Greide(celulas), desgasteVazio);
		List<String> p = new ArrayList<>();
		int[] maior = new int[3];
		List<int[]> celulasComQueda = new ArrayList<>();
		List<Queda> todas = quedasDoTeto(qm, celulasComQueda);
		for (Queda q : todas) {
			p.addAll(cadaColuna(qm, q, celulas, maior));
		}
		int quedas = todas.size();
		System.out.printf(Locale.ROOT, "[medida] o teto de cada coluna (o chão nas células do gerador, %d quedas): o maior corte ou aterro no assento %d (o teto %d), "
				+ "na volta %d (o teto %d), no campo %d (o teto %d)%n", quedas, maior[0], QuedasDoMundo.CORTE_DO_ASSENTO, maior[1], QuedasDoMundo.TETO_DA_VOLTA, maior[2],
				QuedasDoMundo.TETO_DO_CAMPO);
		assertTrue(quedas > 50, "poucas quedas: " + quedas);
		assertTrue(p.isEmpty(), p.size() + " colunas além do teto: " + p.subList(0, Math.min(10, p.size())));
		// O TETO DO CAMPO (a segunda medida do jogo, 09/10/2026), nas duas regras, com as mesmas quedas: no chão das células do relevo e no
		// relevo serrilhado (os dentes das serras), a regra do jogo sem nenhuma coluna além do teto de cada pedaço; a prova (c): no
		// serrilhado, a de antes (o campo sem teto) passa do teto do campo (no relevo liso, ela fica nele: impresso)
		int[][] noRelevo = new int[2][3];
		List<List<String>> relevo = tetoNasDuasRegras("o relevo nas células do gerador", celulas, noRelevo);
		int[][] naSerra = new int[2][3];
		List<List<String>> serra = tetoNasDuasRegras("o relevo serrilhado nas células do gerador", QuedasDoMundoTest::serrilhadoNasCelulas, naSerra);
		assertTrue(relevo.get(0).isEmpty(), "o relevo, a regra do jogo: " + relevo.get(0).subList(0, Math.min(10, relevo.get(0).size())));
		assertTrue(serra.get(0).isEmpty(), "o serrilhado, a regra do jogo: " + serra.get(0).subList(0, Math.min(10, serra.get(0).size())));
		assertTrue(naSerra[1][QuedasDoMundo.CAMPO] > QuedasDoMundo.TETO_DO_CAMPO + 2, "o serrilhado, sem o teto do campo: " + naSerra[1][QuedasDoMundo.CAMPO]);
		assertTrue(serra.get(1).stream().anyMatch(k -> k.contains(": campo a coluna")), "a regra de antes sem coluna do campo além do teto no serrilhado");
		assertTrue(serra.get(1).stream().noneMatch(k -> k.contains(": assento a coluna") || k.contains(": volta a coluna")),
				"a regra de antes mudou o assento ou a volta: " + serra.get(1).subList(0, Math.min(5, serra.get(1).size())));
		// a prova (a): o morrote de 9 num canto ímpar da grade de 4 (fora da grade de 8), a até r − 6 do assento da primeira queda que tem um
		Queda alvo = null;
		int[] celula = null;
		int[] canto = null;
		for (int[] ce : celulasComQueda) {
			Queda q = qm.doErmo(ce[0], ce[1]);
			QuedasDoMundo.Assento a = q.assento();
			double[] pr = q.principal();
			for (int x = Math.floorDiv((int) pr[0], 8) * 8 - 8; canto == null && x <= pr[0] + 8; x += 4) {
				for (int z = Math.floorDiv((int) pr[1], 8) * 8 - 8; canto == null && z <= pr[1] + 8; z += 4) {
					if ((Math.floorMod(x, 8) != 0 || Math.floorMod(z, 8) != 0) && a.alem(x, z) <= -6) {
						canto = new int[] {x, z};
					}
				}
			}
			if (canto != null) {
				alvo = q;
				celula = ce;
				break;
			}
		}
		assertTrue(alvo != null, "nenhum assento com um canto ímpar perto do destroço principal");
		int[] g = canto;
		Greide.Chao comMorrote = nasCelulas((x, z) -> RelevoDeMentira.chao(x, z) + (x == g[0] && z == g[1] ? 9 : 0));
		// a grade de 8 (a da primeira versão) não vê o morrote: o mesmo chão em todo ponto dela
		QuedasDoMundo.Assento a = alvo.assento();
		for (int x = Math.floorDiv((int) a.x0(), 8) * 8 - 48; x <= a.x0() + 48; x += 8) {
			for (int z = Math.floorDiv((int) a.z0(), 8) * 8 - 48; z <= a.z0() + 48; z += 8) {
				assertEquals(celulas.em(x, z), comMorrote.em(x, z), "a grade de 8 viu o morrote em " + x + ", " + z);
			}
		}
		assertTrue(Math.abs(comMorrote.em(g[0], g[1]) - a.nivel()) > QuedasDoMundo.CORTE_DO_ASSENTO, "o morrote não passa do corte do assento");
		QuedasDoMundo outra = new QuedasDoMundo(vazio, semTrem, semAeroportos, Ferrovias.SEM_VULCOES, new Greide(comMorrote), desgasteVazio);
		QuedasDoMundo.Sorteada so = outra.sorteadaDoErmo(celula[0], celula[1]);
		assertTrue(so.queda() == null || !java.util.Arrays.equals(so.queda().principal(), alvo.principal()),
				"o morrote de 9 debaixo do assento ficou: " + so.recusas());
		assertTrue(so.recusas().contains("chao_assento"), "sem a recusa do assento: " + so.recusas());
		// a prova (b): uma coluna 20 acima no meio de uma célula do assento passa do teto (a conta daqui pega)
		int sx = Math.floorDiv((int) a.x0(), 4) * 4 + 2;
		int sz = Math.floorDiv((int) a.z0(), 4) * 4 + 2;
		Greide.Chao comPico = (x, z) -> celulas.em(x, z) + (x == sx && z == sz ? 20 : 0);
		assertFalse(cadaColuna(qm, alvo, comPico, new int[3]).isEmpty(), "a coluna 20 acima no assento passou");
	}

	/** A altura da crista do caso do jogo (o campo de uma queda de teco-teco cortado 14 nos cantos no mundo teste_m4t, 09/10/2026). */
	static final int CRISTA = 14;
	/** A fundura da boca de caverna de mentira ao lado da crista (as colunas de fora dos cantos abaixo do chão das células). */
	static final int BOCA = 20;

	/**
	 * A linha x = 16k + 8 (entre dois nós de 16) que atravessa o núcleo da queda no campo e fica longe do assento e da volta (nenhuma
	 * coluna deles a até 8 dela: as células que usam os cantos da linha são as de x − 4 a x + 3), ou null.
	 */
	static Integer linhaDaCrista(Queda q) {
		int[] c = q.caixa();
		QuedasDoMundo.Assento a = q.assento();
		for (int xr = Math.floorDiv(c[0], 16) * 16 + 8; xr <= c[2]; xr += 16) {
			boolean noCampo = false;
			boolean perto = false;
			for (int x = xr - 8; x <= xr + 7 && !perto; x++) {
				for (int z = c[1]; z <= c[3]; z++) {
					if (!q.noChao(x, z)) {
						continue;
					}
					if (QuedasDoMundo.pedaco(a, x, z) != QuedasDoMundo.CAMPO) {
						perto = true;
						break;
					}
					noCampo |= x == xr && q.noNucleo(x, z);
				}
			}
			if (noCampo && !perto) {
				return xr;
			}
		}
		return null;
	}

	/**
	 * O CAMPO DEITA NO CHÃO DE VERDADE (o teto do campo, 09/10/2026; a segunda medida do jogo, no mundo teste_m4t: o campo de uma queda de
	 * teco-teco cortou 14 nos cantos das células, e nas fotos do teste_m4s a queda de teco-teco de corte 14 era uma vala estreita de paredes
	 * de pedra em degrau ao lado do avião). O caso do jogo, de mentira: no chão das células do relevo, uma CRISTA de CRISTA blocos nos
	 * cantos da linha x = 16k + 8 (entre dois nós de 16: a superfície dos nós não a vê), atravessando o campo de uma queda inteira do ermo,
	 * longe do assento e da volta. O lugar é o mesmo nas duas regras (a conferência não a vê), e:
	 * - na regra de antes (Regra.ASSENTOS_SEM_TETO), o campo passa por baixo da crista: a vala, o corte de CRISTA − 2 ou mais;
	 * - na regra do jogo, cada coluna do chão fica no teto do pedaço dela (o campo a até TETO_DO_CAMPO do chão de verdade: ele sobe a
	 *   crista), e o assento é o mesmo nas duas regras;
	 * - o corteNasCelulas (o /dd aviao quedas ... corte) diz o mesmo pelo campo: o piso dele na regra de antes passa de CRISTA − 4, e na do
	 *   jogo o piso e o teto ficam no TETO_DO_CAMPO;
	 * - a BOCA DE CAVERNA ao lado da crista (as duas colunas de fora dos cantos logo depois dela, BOCA abaixo do chão das células: no 1.20.1,
	 *   só uma caverna que abre na superfície põe a coluna abaixo do canto mais baixo da célula dela) é um buraco a tapar, como as ravinas:
	 *   o campo fica a até TETO_DO_CAMPO do canto mais baixo e não desce para dentro dela (seguir o chão cru da coluna seria o fundo da
	 *   caverna, BOCA − TETO_DO_CAMPO abaixo).
	 * A prova é a regra de antes (e, à mão, o campo sem o Math.max do canto mais baixo: a boca de caverna reprova).
	 */
	@Test
	void oCampoDeitaNoChaoDeVerdadeNaCrista() {
		Aeroportos semAeroportos = new Aeroportos(vazio, semTrem, Ferrovias.SEM_VULCOES);
		QuedasDoMundo qm = new QuedasDoMundo(vazio, semTrem, semAeroportos, Ferrovias.SEM_VULCOES, new Greide(RelevoDeMentira::nasCelulas), desgasteVazio);
		int casos = 0;
		int[] valas = new int[2];
		int[] pisos = new int[2];
		valas[1] = Integer.MAX_VALUE;
		StringBuilder t = new StringBuilder();
		for (int cx = 0; cx < 30 && casos < 8; cx++) {
			for (int cz = 0; cz < 30 && casos < 8; cz++) {
				Queda q = qm.doErmo(cx, cz);
				Integer linha = q == null || q.tipo() != Tipo.QUEDA ? null : linhaDaCrista(q);
				if (linha == null) {
					continue;
				}
				int xr = linha;
				Greide.Chao crista = nasCelulas((x, z) -> RelevoDeMentira.chao(x, z) + (x == xr ? CRISTA : 0));
				QuedasDoMundo velha = new QuedasDoMundo(vazio, semTrem, semAeroportos, Ferrovias.SEM_VULCOES, new Greide(crista), desgasteVazio,
						QuedasDoMundo.Regra.ASSENTOS_SEM_TETO);
				QuedasDoMundo nova = new QuedasDoMundo(vazio, semTrem, semAeroportos, Ferrovias.SEM_VULCOES, new Greide(crista), desgasteVazio);
				Queda qv = velha.doErmo(cx, cz);
				Queda qn = nova.doErmo(cx, cz);
				assertTrue(qv != null && qn != null && java.util.Arrays.equals(qv.principal(), q.principal())
						&& java.util.Arrays.equals(qn.principal(), q.principal()), q + ": a crista mudou o lugar");
				casos++;
				int[] maiorVelha = new int[3];
				int[] maiorNova = new int[3];
				List<String> pv = cadaColuna(velha, qv, crista, maiorVelha);
				List<String> pn = cadaColuna(nova, qn, crista, maiorNova);
				assertTrue(pn.isEmpty(), q + ", a crista em x = " + xr + ": " + pn.subList(0, Math.min(10, pn.size())));
				assertTrue(maiorVelha[QuedasDoMundo.CAMPO] >= CRISTA - 2, q + ": a regra de antes não cavou a vala (" + maiorVelha[QuedasDoMundo.CAMPO] + ")");
				assertFalse(pv.isEmpty());
				// o assento é o mesmo nas duas regras; o campo sobe a crista
				int[] c = q.caixa();
				for (int x = c[0]; x <= c[2]; x++) {
					for (int z = c[1]; z <= c[3]; z++) {
						if (!q.noChao(x, z)) {
							continue;
						}
						int pe = QuedasDoMundo.pedaco(qn.assento(), x, z);
						if (pe == QuedasDoMundo.ASSENTO) {
							assertEquals(qv.alvoLiso(x, z), qn.alvoLiso(x, z), q + ": o assento mudou com o teto do campo em (" + x + ", " + z + ")");
						}
						if (x == xr && pe == QuedasDoMundo.CAMPO) {
							assertTrue(qn.alvoLiso(x, z) >= crista.em(x, z) - QuedasDoMundo.TETO_DO_CAMPO, q + ": o campo não subiu a crista em z = " + z);
						}
					}
				}
				// o /dd aviao quedas ... corte: o campo de cada regra
				QuedasDoMundo.CorteDoChao cv = velha.corteNasCelulas(qv);
				QuedasDoMundo.CorteDoChao cn = nova.corteNasCelulas(qn);
				assertTrue(cv.piso()[QuedasDoMundo.CAMPO] >= CRISTA - 4, q + ": o corte da regra de antes não viu a vala: " + cv.piso()[QuedasDoMundo.CAMPO]);
				assertTrue(cn.piso()[QuedasDoMundo.CAMPO] <= QuedasDoMundo.TETO_DO_CAMPO && cn.teto()[QuedasDoMundo.CAMPO] <= QuedasDoMundo.TETO_DO_CAMPO,
						q + ": o corte da regra do jogo, o campo " + cn.piso()[QuedasDoMundo.CAMPO] + " e " + cn.teto()[QuedasDoMundo.CAMPO]);
				// a boca de caverna logo depois da crista (x = xr + 1 e xr + 2, fora dos cantos): o campo não desce para dentro dela
				Greide.Chao comBoca = (x, z) -> crista.em(x, z) - (x == xr + 1 || x == xr + 2 ? BOCA : 0);
				QuedasDoMundo comCaverna = new QuedasDoMundo(vazio, semTrem, semAeroportos, Ferrovias.SEM_VULCOES, new Greide(comBoca), desgasteVazio);
				Queda qb = comCaverna.doErmo(cx, cz);
				assertTrue(qb != null && java.util.Arrays.equals(qb.principal(), q.principal()), q + ": a boca de caverna mudou o lugar");
				int naBoca = 0;
				for (int x = xr + 1; x <= xr + 2; x++) {
					for (int z = c[1]; z <= c[3]; z++) {
						if (!qb.noNucleo(x, z) || QuedasDoMundo.pedaco(qb.assento(), x, z) != QuedasDoMundo.CAMPO) {
							continue;
						}
						int x0 = Math.floorDiv(x, 4) * 4;
						int z0 = Math.floorDiv(z, 4) * 4;
						int baixo = Math.min(Math.min(comBoca.em(x0, z0), comBoca.em(x0 + 4, z0)), Math.min(comBoca.em(x0, z0 + 4), comBoca.em(x0 + 4, z0 + 4)));
						assertTrue(comBoca.em(x, z) < baixo - QuedasDoMundo.TETO_DO_CAMPO, "a boca não fica abaixo do canto mais baixo em (" + x + ", " + z + ")");
						assertTrue(qb.alvoLiso(x, z) >= baixo - QuedasDoMundo.TETO_DO_CAMPO, q + ": o campo desceu na boca de caverna em (" + x + ", " + z + "): "
								+ qb.alvoLiso(x, z) + ", o canto mais baixo " + baixo);
						naBoca++;
					}
				}
				assertTrue(naBoca > 0, q + ": nenhuma coluna da boca de caverna no campo");
				assertTrue(comCaverna.corteNasCelulas(qb).teto()[QuedasDoMundo.CAMPO] <= QuedasDoMundo.TETO_DO_CAMPO, q + ": o corte com a boca de caverna");
				valas[0] = Math.max(valas[0], maiorVelha[QuedasDoMundo.CAMPO]);
				valas[1] = Math.min(valas[1], maiorVelha[QuedasDoMundo.CAMPO]);
				pisos[0] = Math.max(pisos[0], cv.piso()[QuedasDoMundo.CAMPO]);
				pisos[1] = Math.max(pisos[1], cn.teto()[QuedasDoMundo.CAMPO]);
				t.append(String.format(Locale.ROOT, "%s %s (a crista em x = %d): a vala %d, o campo com o teto %d; ", q.porte(), q.tipo(), xr,
						maiorVelha[QuedasDoMundo.CAMPO], maiorNova[QuedasDoMundo.CAMPO]));
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a crista de %d entre os nós de 16 (o caso do jogo), em %d quedas inteiras do ermo: na regra de antes, a vala de %d a "
				+ "%d (o piso do campo no corte, até %d); na do jogo, o campo até %d em cada coluna (o teto do corte, %d); %s%n", CRISTA, casos, valas[1], valas[0],
				pisos[0], QuedasDoMundo.TETO_DO_CAMPO, pisos[1], t);
		assertTrue(casos >= 3, "poucas quedas com a crista no campo: " + casos);
	}

	/** Os raios que saem do centro do assento, na medida do contorno (de 5 em 5 graus a partir do rumo da queda). */
	static final int RAIOS_DO_CONTORNO = 72;
	/**
	 * O menor ESPELHO da beira e da volta (a diferença média entre o ângulo θ e o −θ, o espelho em volta do rumo, sobre a média): o disco, a
	 * cápsula e qualquer forma desenhada em volta do caminho dão 0.
	 */
	static final double ESPELHO_MINIMO = 0.015;
	/**
	 * O DESVIO MÍNIMO da FORMA REGULAR MAIS PERTO (⚑ proposta do agente; a revisão de 09/10/2026): o rms da distância da beira ao círculo, à
	 * elipse e à cápsula mais perto (o centro, o eixo e as medidas livres: desvioDaFormaRegular) fica ao menos {DESVIO_MINIMO[0] blocos,
	 * DESVIO_MINIMO[1] do raio de base}, o maior dos dois; o de cada degrau da volta num chão plano 5 acima do nível (como nas fotos), ao
	 * menos {DESVIO_DOS_DEGRAUS[0] blocos, DESVIO_DOS_DEGRAUS[1] do raio de base} (a largura da volta, sorteada à parte, às vezes desfaz um
	 * pouco a beira nos degraus de fora: no relevo, um degrau de um jato médio a 0,83 bloco com a beira a 1,35). Um círculo deslocado dá 0,
	 * o assento redondo de antes dá 0, e o contorno de antes da revisão (os harmônicos de 1 a 4 com o peso dividido por k), ~0,2 a 0,5 bloco.
	 */
	static final double[] DESVIO_MINIMO = {0.75, 0.05};
	static final double[] DESVIO_DOS_DEGRAUS = {0.75, 0.03};
	/** A meta de cada tipo: a mediana do desvio da beira à forma regular mais perto, ao menos esta fração do raio de base. */
	static final double DESVIO_MEDIANO = 0.08;
	/** Os degraus da volta num chão plano 5 acima do nível (a superfície planejada arredondada: o nível mais 1, mais 2... mais 5). */
	static final int DEGRAUS_DA_VOLTA = 5;
	/**
	 * O PARALELISMO MÍNIMO dos degraus da volta (a segunda revisão de 09/10/2026; ⚑ proposta do agente): a variação em volta do
	 * espaçamento entre degraus vizinhos (paralelismo: o desvio padrão sobre a média, a média dos 5 pares) ao menos isto em toda queda.
	 * Os degraus paralelos à beira (a volta sem o perfil, o mesmo k em todo ângulo) ficam na variação da largura da volta, até ~0,10.
	 */
	static final double PARALELISMO_MINIMO = 0.2;

	/** O primeiro r de 'de' a 'ate' em que f(r) passa de 0 (f cresce ao longo do raio), pela bisseção; 'ate' se não passa. */
	static double cruza(java.util.function.DoubleUnaryOperator f, double de, double ate) {
		if (f.applyAsDouble(ate) <= 0) {
			return ate;
		}
		double a = de;
		double b = ate;
		for (int i = 0; i < 40; i++) {
			double m = (a + b) / 2;
			if (f.applyAsDouble(m) <= 0) {
				a = m;
			} else {
				b = m;
			}
		}
		return (a + b) / 2;
	}

	/** O k do smoothstep (k²(3 − 2k)) que dá 'alvo' (de 0 a 1), pela bisseção. */
	static double smoothstepInverso(double alvo) {
		double a = 0;
		double b = 1;
		for (int i = 0; i < 50; i++) {
			double m = (a + b) / 2;
			if (m * m * (3 - 2 * m) < alvo) {
				a = m;
			} else {
				b = m;
			}
		}
		return (a + b) / 2;
	}

	/**
	 * As CURVAS de um assento, em RAIOS_DO_CONTORNO raios a partir do centro dele (o ângulo θ a partir do rumo da queda 'd'), {x, z}
	 * seguidos: a BEIRA (o raio em que a conta sai do assento, Assento.alem) e os DEGRAUS_DA_VOLTA degraus da superfície planejada num chão
	 * plano 5 acima do nível (o arredondado sobe de 1 onde a mistura da volta, Assento.mistura, passa de (j − 0,5) / 5; sem o perfil da
	 * volta, a beira mais k_j vezes a largura da volta naquele ângulo). A conta é a do alvoLiso (o que o ChaoDaQueda escreve), sem o
	 * serrilhado dos blocos; a mistura sobe sempre ao longo do raio (aVoltaSobeSempre), e a bisseção acha o degrau.
	 */
	static double[][] curvasDoAssento(QuedasDoMundo.Assento a, double[] d) {
		double[] c = a.centro();
		double[] fx = a.faixas();
		double longe = fx[1] + fx[3] + 8;
		int n = RAIOS_DO_CONTORNO;
		double[][] curvas = new double[1 + DEGRAUS_DA_VOLTA][2 * n];
		for (int i = 0; i < n; i++) {
			double th = 2 * Math.PI * i / n;
			double ux = d[0] * Math.cos(th) - d[1] * Math.sin(th);
			double uz = d[1] * Math.cos(th) + d[0] * Math.sin(th);
			for (int j = 0; j <= DEGRAUS_DA_VOLTA; j++) {
				double alvo = (j - 0.5) / DEGRAUS_DA_VOLTA;
				double r = j == 0 ? cruza(t -> a.alem(c[0] + ux * t, c[1] + uz * t), 0, longe)
						: cruza(t -> a.mistura(c[0] + ux * t, c[1] + uz * t) - alvo, 0, longe);
				curvas[j][2 * i] = c[0] + ux * r;
				curvas[j][2 * i + 1] = c[1] + uz * r;
			}
		}
		return curvas;
	}

	/**
	 * O PARALELISMO dos degraus da volta (a segunda revisão de 09/10/2026): para cada par de curvas vizinhas (a beira e o 1º degrau, o 1º e
	 * o 2º... o 4º e o 5º: curvasDoAssento), o coeficiente de variação, em volta, do espaçamento entre elas ao longo de cada raio (o desvio
	 * padrão sobre a média, nos RAIOS_DO_CONTORNO raios); {a média dos pares, o menor, o maior}. Os degraus paralelos à beira (o mesmo k em
	 * todo ângulo) dão a variação da largura da volta só (~0,08); 0, os anéis concêntricos de um disco.
	 */
	static double[] paralelismo(QuedasDoMundo.Assento a, double[] d) {
		double[][] cv = curvasDoAssento(a, d);
		double[] c = a.centro();
		int n = RAIOS_DO_CONTORNO;
		double soma = 0;
		double menor = Double.MAX_VALUE;
		double maior = 0;
		for (int j = 0; j < cv.length - 1; j++) {
			double s = 0;
			double s2 = 0;
			for (int i = 0; i < n; i++) {
				double r1 = Math.hypot(cv[j][2 * i] - c[0], cv[j][2 * i + 1] - c[1]);
				double r2 = Math.hypot(cv[j + 1][2 * i] - c[0], cv[j + 1][2 * i + 1] - c[1]);
				s += r2 - r1;
				s2 += (r2 - r1) * (r2 - r1);
			}
			double m = s / n;
			double cvj = Math.sqrt(Math.max(0, s2 / n - m * m)) / m;
			soma += cvj;
			menor = Math.min(menor, cvj);
			maior = Math.max(maior, cvj);
		}
		return new double[] {soma / (cv.length - 1), menor, maior};
	}

	/**
	 * A VOLTA SOBE SEMPRE ao longo do raio (a segunda revisão: o perfil da volta não faz poço nem calombo num chão plano): em
	 * RAIOS_DO_CONTORNO raios, a mistura de 0,05 em 0,05 bloco da beira ao fim da volta; {o maior quanto ela desce entre dois passos (0: só
	 * sobe), a maior inclinação dela vezes a largura da volta SEM O PERFIL naquele ângulo (semPerfil: a do smoothstep de antes, 1,5)}.
	 */
	static double[] subida(QuedasDoMundo.Assento a, double[] d) {
		double[] c = a.centro();
		double[] fx = a.faixas();
		double longe = fx[1] + fx[3] + 2;
		double desce = 0;
		double inclinacao = 0;
		QuedasDoMundo.Assento sem = a.contorno() == null ? a
				: new QuedasDoMundo.Assento(a.x0(), a.z0(), a.x1(), a.z1(), a.raio(), a.volta(), a.nivel(), semPerfil(a.contorno()));
		for (int i = 0; i < RAIOS_DO_CONTORNO; i++) {
			double th = 2 * Math.PI * i / RAIOS_DO_CONTORNO;
			double ux = d[0] * Math.cos(th) - d[1] * Math.sin(th);
			double uz = d[1] * Math.cos(th) + d[0] * Math.sin(th);
			double antes = 0;
			double r0 = cruza(t -> a.alem(c[0] + ux * t, c[1] + uz * t), 0, longe);
			double largura = sem.voltaEm(c[0] + ux * (r0 + 0.01), c[1] + uz * (r0 + 0.01));
			for (double t = r0; t <= longe; t += 0.05) {
				double m = a.mistura(c[0] + ux * t, c[1] + uz * t);
				desce = Math.max(desce, antes - m);
				inclinacao = Math.max(inclinacao, (m - antes) / 0.05 * largura);
				antes = m;
			}
		}
		return new double[] {desce, inclinacao};
	}

	/** O mesmo contorno sem o perfil da volta (a volta da primeira revisão: o mesmo k em todo ângulo; a prova do paralelismo). */
	static QuedasDoMundo.Contorno semPerfil(QuedasDoMundo.Contorno k) {
		return new QuedasDoMundo.Contorno(k.dx(), k.dz(), k.ar(), k.br(), k.faixaR(), k.irregular(), k.expoente(), k.av(), k.bv(), k.faixaV(),
				k.irregularDaVolta(), k.atras(), k.frente(), k.lobo(), k.loboC(), k.loboS(), k.ap(), k.bp(), k.faixaP(), 0, k.sal(), 0);
	}

	/** O mínimo de f pelo simplex de Nelder e Mead, a partir de x0 com os passos dados: {o ponto..., o valor}. */
	static double[] nelderMead(java.util.function.ToDoubleFunction<double[]> f, double[] x0, double[] passo) {
		int n = x0.length;
		double[][] s = new double[n + 1][];
		double[] v = new double[n + 1];
		for (int i = 0; i <= n; i++) {
			s[i] = x0.clone();
			if (i > 0) {
				s[i][i - 1] += passo[i - 1];
			}
			v[i] = f.applyAsDouble(s[i]);
		}
		for (int it = 0; it < 4000; it++) {
			// ordena
			for (int i = 1; i <= n; i++) {
				for (int j = i; j > 0 && v[j] < v[j - 1]; j--) {
					double tv = v[j];
					v[j] = v[j - 1];
					v[j - 1] = tv;
					double[] ts = s[j];
					s[j] = s[j - 1];
					s[j - 1] = ts;
				}
			}
			if (v[n] - v[0] < 1e-10 * (1 + Math.abs(v[0]))) {
				break;
			}
			double[] m = new double[n];
			for (int i = 0; i < n; i++) {
				for (int k = 0; k < n; k++) {
					m[k] += s[i][k] / n;
				}
			}
			double[] r = new double[n];
			for (int k = 0; k < n; k++) {
				r[k] = m[k] + (m[k] - s[n][k]);
			}
			double vr = f.applyAsDouble(r);
			if (vr < v[0]) {
				double[] e = new double[n];
				for (int k = 0; k < n; k++) {
					e[k] = m[k] + 2 * (m[k] - s[n][k]);
				}
				double ve = f.applyAsDouble(e);
				s[n] = ve < vr ? e : r;
				v[n] = Math.min(ve, vr);
			} else if (vr < v[n - 1]) {
				s[n] = r;
				v[n] = vr;
			} else {
				double[] ct = new double[n];
				for (int k = 0; k < n; k++) {
					ct[k] = m[k] + 0.5 * (s[n][k] - m[k]);
				}
				double vc = f.applyAsDouble(ct);
				if (vc < v[n]) {
					s[n] = ct;
					v[n] = vc;
				} else {
					for (int i = 1; i <= n; i++) {
						for (int k = 0; k < n; k++) {
							s[i][k] = s[0][k] + 0.5 * (s[i][k] - s[0][k]);
						}
						v[i] = f.applyAsDouble(s[i]);
					}
				}
			}
		}
		int melhor = 0;
		for (int i = 1; i <= n; i++) {
			melhor = v[i] < v[melhor] ? i : melhor;
		}
		double[] saida = java.util.Arrays.copyOf(s[melhor], n + 1);
		saida[n] = v[melhor];
		return saida;
	}

	/** A soma dos quadrados da distância dos pontos {x, z} seguidos ao círculo {cx, cz, r}. */
	static double aoCirculo(double[] p, double[] q) {
		double soma = 0;
		for (int i = 0; i < p.length; i += 2) {
			double e = Math.hypot(p[i] - q[0], p[i + 1] - q[1]) - q[2];
			soma += e * e;
		}
		return soma;
	}

	/** A soma dos quadrados da distância (a de Sampson, a primeira ordem) dos pontos à elipse {cx, cz, a, b, o ângulo}. */
	static double aElipse(double[] p, double[] q) {
		double ca = Math.cos(q[4]);
		double sa = Math.sin(q[4]);
		double a2 = q[2] * q[2] + 1e-9;
		double b2 = q[3] * q[3] + 1e-9;
		double soma = 0;
		for (int i = 0; i < p.length; i += 2) {
			double u = (p[i] - q[0]) * ca + (p[i + 1] - q[1]) * sa;
			double v = -(p[i] - q[0]) * sa + (p[i + 1] - q[1]) * ca;
			double f = u * u / a2 + v * v / b2 - 1;
			double gu = 2 * u / a2;
			double gv = 2 * v / b2;
			soma += f * f / (gu * gu + gv * gv + 1e-12);
		}
		return soma;
	}

	/** A soma dos quadrados da distância dos pontos à cápsula {cx, cz, o ângulo, a meia distância do segmento, o raio}. */
	static double aCapsula(double[] p, double[] q) {
		double ca = Math.cos(q[2]);
		double sa = Math.sin(q[2]);
		double h = Math.abs(q[3]);
		double soma = 0;
		for (int i = 0; i < p.length; i += 2) {
			double u = (p[i] - q[0]) * ca + (p[i + 1] - q[1]) * sa;
			double v = -(p[i] - q[0]) * sa + (p[i + 1] - q[1]) * ca;
			double t = Math.max(-h, Math.min(h, u));
			double e = Math.hypot(u - t, v) - q[4];
			soma += e * e;
		}
		return soma;
	}

	/**
	 * O DESVIO DA FORMA REGULAR MAIS PERTO de uma curva fechada ({x, z} seguidos): o rms da distância ao círculo, à elipse e à cápsula de
	 * centro, eixo e medidas livres que melhor passam por ela (Nelder e Mead, de alguns começos), {o menor, o do círculo}. O círculo
	 * deslocado, o disco, a cápsula e a elipse, de qualquer lado e tamanho, dão 0.
	 */
	static double[] desvioDaFormaRegular(double[] p) {
		int n = p.length / 2;
		double mx = 0;
		double mz = 0;
		for (int i = 0; i < p.length; i += 2) {
			mx += p[i] / n;
			mz += p[i + 1] / n;
		}
		double rm = 0;
		for (int i = 0; i < p.length; i += 2) {
			rm += Math.hypot(p[i] - mx, p[i + 1] - mz) / n;
		}
		double circulo = nelderMead(q -> aoCirculo(p, q), new double[] {mx, mz, rm}, new double[] {1, 1, 1})[3];
		double menor = circulo;
		for (int k = 0; k < 4; k++) {
			double ang = k * Math.PI / 4;
			menor = Math.min(menor, nelderMead(q -> aElipse(p, q), new double[] {mx, mz, rm * 1.1, rm * 0.9, ang}, new double[] {1, 1, 1, 1, 0.3})[5]);
			for (double h : new double[] {0.15, 0.5}) {
				menor = Math.min(menor, nelderMead(q -> aCapsula(p, q), new double[] {mx, mz, ang, rm * h, rm * (1 - h / 2)}, new double[] {1, 1, 0.3, 1, 1})[5]);
			}
		}
		return new double[] {Math.sqrt(menor / n), Math.sqrt(circulo / n)};
	}

	/** O limite do desvio da forma regular mais perto de um assento de raio de base 'raio' ('limite': DESVIO_MINIMO ou DESVIO_DOS_DEGRAUS). */
	static double desvioMinimo(double raio, double[] limite) {
		return Math.max(limite[0], limite[1] * raio);
	}

	/** Reprova o desvio {da beira, do degrau mais regular} de um assento de raio de base 'raio'? */
	static boolean regular(double beira, double degrau, double raio) {
		return beira < desvioMinimo(raio, DESVIO_MINIMO) || degrau < desvioMinimo(raio, DESVIO_DOS_DEGRAUS);
	}

	/**
	 * O CONTORNO de um assento (o rumo da queda 'd'): {o espelho da beira, o da largura da volta, o desvio da beira à forma regular mais
	 * perto (blocos), o mesmo ao círculo mais perto, o menor desvio dos degraus da volta à forma regular mais perto, o mesmo ao círculo}.
	 */
	static double[] contornoDoAssento(QuedasDoMundo.Assento a, double[] d) {
		double[][] curvas = curvasDoAssento(a, d);
		int n = RAIOS_DO_CONTORNO;
		double[] c = a.centro();
		double[] beira = new double[n];
		double[] volta = new double[n];
		for (int i = 0; i < n; i++) {
			beira[i] = Math.hypot(curvas[0][2 * i] - c[0], curvas[0][2 * i + 1] - c[1]);
			volta[i] = a.voltaEm(curvas[0][2 * i], curvas[0][2 * i + 1]);
		}
		double[] daBeira = desvioDaFormaRegular(curvas[0]);
		double degrau = Double.MAX_VALUE;
		double degrauCirculo = Double.MAX_VALUE;
		for (int j = 1; j <= DEGRAUS_DA_VOLTA; j++) {
			double[] k = desvioDaFormaRegular(curvas[j]);
			degrau = Math.min(degrau, k[0]);
			degrauCirculo = Math.min(degrauCirculo, k[1]);
		}
		return new double[] {espelho(beira), espelho(volta), daBeira[0], daBeira[1], degrau, degrauCirculo};
	}

	static double media(double[] v) {
		return java.util.Arrays.stream(v).average().orElse(0);
	}

	/** O ESPELHO de um contorno de RAIOS_DO_CONTORNO raios: a média de |v(θ) − v(−θ)| sobre a média de v. */
	static double espelho(double[] v) {
		int n = v.length;
		double soma = 0;
		for (int i = 0; i < n; i++) {
			soma += Math.abs(v[i] - v[(n - i) % n]);
		}
		return soma / n / media(v);
	}

	/** O valor de um vetor ordenado na fração 'f' (a mediana com 0,5). */
	static double naFracao(List<Double> v, double f) {
		List<Double> s = new ArrayList<>(v);
		Collections.sort(s);
		return s.isEmpty() ? Double.NaN : s.get(Math.min(s.size() - 1, (int) Math.floor(f * s.size())));
	}

	/**
	 * O CONTORNO DE ANTES DA REVISÃO de 09/10/2026 (a prova): os harmônicos de 1 a 4 com o peso de meio a 1 dividido por k, a fase longe do
	 * rumo, o ruído direto (o expoente 1) com a amplitude de 0,25, a volta de 12 a 16,8 e o alongado só na queda inteira (0,3) e na barriga
	 * (0,2), sem lobo; os sorteios de 'r'.
	 */
	static QuedasDoMundo.Contorno contornoDeAntes(Random r, Tipo tipo, double[] dir) {
		double[] ar = new double[4];
		double[] br = new double[4];
		double[] av = new double[4];
		double[] bv = new double[4];
		for (int k = 1; k <= 4; k++) {
			double[] h = QuedasDoMundo.harmonico(k, r.nextDouble(), r.nextDouble(), r.nextDouble());
			ar[k - 1] = h[0];
			br[k - 1] = h[1];
			h = QuedasDoMundo.harmonico(k, r.nextDouble(), r.nextDouble(), r.nextDouble());
			av[k - 1] = h[0];
			bv[k - 1] = h[1];
		}
		double[] atras = {0.3, 0.2, 0, 0};
		return new QuedasDoMundo.Contorno(dir[0], dir[1], ar, br, QuedasDoMundo.faixa(ar, br), 0.25, 1, av, bv, QuedasDoMundo.faixa(av, bv), 0.4,
				atras[tipo.ordinal()], 0, 0, 1, 0, new double[4], new double[4], new double[] {0, 1}, 0, 0, 0);
	}

	/**
	 * O ASSENTO NÃO É REDONDO, E A VOLTA NÃO FAZ ANÉIS (09/10/2026, as fotos do jogo no mundo teste_m4u: o assento do destroço principal
	 * era um disco perfeito, e os degraus da volta smoothstep, anéis concêntricos: uma plataforma redonda de obra; o contorno irregular,
	 * QuedasDoMundo.Contorno, ⚑ proposta do agente). No relevo dos testes, as quedas do ermo (30 × 30 células) e da aproximação (300
	 * aeroportos sintéticos), na regra do jogo e na do assento redondo de antes (Regra.ASSENTOS_REDONDOS, a prova), em RAIOS_DO_CONTORNO
	 * raios a partir do centro do assento (curvasDoAssento):
	 * - na regra do jogo, a BEIRA de toda queda e cada um dos DEGRAUS_DA_VOLTA degraus da volta num chão plano 5 acima do nível (o caso das
	 *   fotos) longe da forma regular mais perto (o círculo, a elipse e a cápsula de centro, eixo e medidas livres: o rms da distância ao
	 *   menos desvioMinimo do raio de base, desvioDaFormaRegular; ⛑ a revisão de 09/10/2026: o teste de antes media o espelho e o maior raio
	 *   sobre o menor a partir do centro do segmento, e um círculo deslocado de lado passava); a mediana de cada tipo ao menos
	 *   DESVIO_MEDIANO do raio de base; e a beira e a largura da volta sem espelho em volta do rumo (ESPELHO_MINIMO);
	 * - impressos, por regra e por tipo: o desvio da beira e o dos degraus (à forma regular mais perto e ao círculo mais perto, a medida da
	 *   revisão), o espelho, as faixas da beira e da volta; e quantas acham lugar (a regra do jogo contra a de antes; o
	 *   aRegraDosAssentosAchaLugarParaTodoPorte confere o porte e o tipo);
	 * - as provas: no assento redondo de antes, toda queda reprova (o desvio 0); um círculo perfeito deslocado 1,5 bloco de lado reprova; e o
	 *   contorno de antes da revisão (contornoDeAntes, nas mesmas quedas) reprova em quase toda queda, e em toda cauda;
	 * - desde a segunda revisão do mesmo dia (⛑ a trava de coerência: o Contorno dizia "um anel não repete o outro", e os degraus ficavam
	 *   aninhados e quase paralelos, o espaçamento entre vizinhos variando de 7% a 10% em volta), os DEGRAUS NÃO PARALELOS: na regra do
	 *   jogo, a variação em volta do espaçamento entre degraus vizinhos (paralelismo, a média dos 5 pares: a beira e o 1º degrau... o 4º e o
	 *   5º) ao menos PARALELISMO_MINIMO em toda queda, e a VOLTA SOBE SEMPRE ao longo do raio (subida: nenhum poço nem calombo do perfil
	 *   num chão plano); impressas a maior inclinação da volta vezes a largura sem o perfil (o smoothstep de antes, 1,5); a prova: a mesma
	 *   volta sem o perfil (semPerfil: o mesmo k em todo ângulo) reprova em toda queda.
	 * O mesmo assento dá o chão do ChaoDaQueda e o que o mod Carros lê (Queda.alvoLiso: a mesma conta); o teto de cada coluna do assento,
	 * da volta e do campo é o do oCorteDeCadaColunaTemTeto e do regraDosAssentos, com o contorno.
	 */
	@Test
	void oAssentoNaoERedondoNemAVoltaFazAneis() {
		Aeroportos semAeroportos = new Aeroportos(vazio, semTrem, Ferrovias.SEM_VULCOES);
		Map<String, List<String>> problemas = new java.util.LinkedHashMap<>();
		Map<String, Integer> quantas = new TreeMap<>();
		StringBuilder t = new StringBuilder();
		List<Queda> doJogo = null;
		int[] paralelasSemPerfil = new int[2];
		for (QuedasDoMundo.Regra regra : List.of(QuedasDoMundo.Regra.ASSENTOS, QuedasDoMundo.Regra.ASSENTOS_REDONDOS)) {
			QuedasDoMundo qm = new QuedasDoMundo(vazio, semTrem, semAeroportos, Ferrovias.SEM_VULCOES, new Greide(QuedasDoMundoTest::chao), desgasteVazio, regra);
			List<Queda> qs = quedasDoTeto(qm, null);
			if (regra == QuedasDoMundo.Regra.ASSENTOS) {
				doJogo = qs;
			}
			List<String> p = new ArrayList<>();
			Map<String, List<Double>> medidas = new TreeMap<>();
			Map<String, double[]> faixasPorTipo = new TreeMap<>();
			for (Queda q : qs) {
				QuedasDoMundo.Assento a = q.assento();
				double[] m = contornoDoAssento(a, q.direcao());
				String tp = q.tipo().name();
				medidas.computeIfAbsent(tp + " a beira à forma regular (blocos)", k -> new ArrayList<>()).add(m[2]);
				medidas.computeIfAbsent(tp + " a beira à forma regular (do raio)", k -> new ArrayList<>()).add(m[2] / a.raio());
				medidas.computeIfAbsent(tp + " a beira ao círculo (blocos)", k -> new ArrayList<>()).add(m[3]);
				medidas.computeIfAbsent(tp + " o degrau mais regular à forma regular (blocos)", k -> new ArrayList<>()).add(m[4]);
				medidas.computeIfAbsent(tp + " o degrau mais regular à forma regular (do raio)", k -> new ArrayList<>()).add(m[4] / a.raio());
				medidas.computeIfAbsent(tp + " o degrau mais regular ao círculo (blocos)", k -> new ArrayList<>()).add(m[5]);
				medidas.computeIfAbsent("o espelho da beira", k -> new ArrayList<>()).add(m[0]);
				medidas.computeIfAbsent("o espelho da volta", k -> new ArrayList<>()).add(m[1]);
				if (regular(m[2], m[4], a.raio())) {
					p.add(String.format(Locale.ROOT, "%s: a beira a %.2f (o limite %.2f) e o degrau mais regular a %.2f (o limite %.2f) da forma regular mais perto", q,
							m[2], desvioMinimo(a.raio(), DESVIO_MINIMO), m[4], desvioMinimo(a.raio(), DESVIO_DOS_DEGRAUS)));
				}
				if (m[0] < ESPELHO_MINIMO || m[1] < ESPELHO_MINIMO) {
					p.add(String.format(Locale.ROOT, "%s: o espelho da beira %.4f e o da volta %.4f", q, m[0], m[1]));
				}
				if (regra == QuedasDoMundo.Regra.ASSENTOS) {
					// os degraus da volta não paralelos e a volta subindo sempre (a segunda revisão); a prova, a mesma volta sem o perfil
					double[] pa = paralelismo(a, q.direcao());
					double[] sb = subida(a, q.direcao());
					double[] semP = paralelismo(new QuedasDoMundo.Assento(a.x0(), a.z0(), a.x1(), a.z1(), a.raio(), a.volta(), a.nivel(), semPerfil(a.contorno())),
							q.direcao());
					medidas.computeIfAbsent(tp + " o espaçamento dos degraus vizinhos, a variação em volta (a média dos 5 pares)", k -> new ArrayList<>()).add(pa[0]);
					medidas.computeIfAbsent(tp + " o par de degraus mais paralelo (a variação em volta)", k -> new ArrayList<>()).add(pa[1]);
					medidas.computeIfAbsent("sem o perfil da volta, a variação em volta (a média dos 5 pares)", k -> new ArrayList<>()).add(semP[0]);
					medidas.computeIfAbsent("sem o perfil da volta, o par mais variado", k -> new ArrayList<>()).add(semP[2]);
					medidas.computeIfAbsent("a volta desce (a mistura, entre dois passos de 0,05)", k -> new ArrayList<>()).add(sb[0]);
					medidas.computeIfAbsent("a maior inclinação da volta vezes a largura (o smoothstep de antes, 1,5)", k -> new ArrayList<>()).add(sb[1]);
					if (pa[0] < PARALELISMO_MINIMO) {
						p.add(String.format(Locale.ROOT, "%s: os degraus da volta quase paralelos (a variação do espaçamento em volta, %.3f na média dos pares; o "
								+ "mínimo %.2f)", q, pa[0], PARALELISMO_MINIMO));
					}
					if (sb[0] > 1e-9) {
						p.add(String.format(Locale.ROOT, "%s: a volta desce %.4f ao longo de um raio (um poço ou um calombo no chão plano)", q, sb[0]));
					}
					paralelasSemPerfil[0] += semP[0] < PARALELISMO_MINIMO ? 1 : 0;
					paralelasSemPerfil[1]++;
				}
				// a beira e a volta, sobre o raio e a volta de antes: o menor e o maior de cada tipo
				double[] fx = a.faixas();
				double[] f = faixasPorTipo.computeIfAbsent(tp, k -> new double[] {Double.MAX_VALUE, 0, Double.MAX_VALUE, 0});
				f[0] = Math.min(f[0], fx[0] / a.raio());
				f[1] = Math.max(f[1], fx[1] / a.raio());
				f[2] = Math.min(f[2], fx[2]);
				f[3] = Math.max(f[3], fx[3]);
			}
			if (regra == QuedasDoMundo.Regra.ASSENTOS) {
				// a meta de cada tipo: a mediana do desvio da beira à forma regular mais perto
				for (Tipo tipo : Tipo.values()) {
					List<Double> v = medidas.get(tipo.name() + " a beira à forma regular (do raio)");
					if (v != null && naFracao(v, 0.5) < DESVIO_MEDIANO) {
						p.add(String.format(Locale.ROOT, "o tipo %s com a mediana do desvio da beira a %.3f do raio de base (a meta %.2f)", tipo, naFracao(v, 0.5),
								DESVIO_MEDIANO));
					}
				}
			}
			problemas.put(qm.regra(), p);
			quantas.put(qm.regra(), qs.size());
			t.append(String.format(Locale.ROOT, "a regra %s, %d quedas (%d de %d sorteadas acharam lugar): ", qm.regra(), qs.size(), qm.motivos().get("achadas"),
					qm.motivos().get("sorteadas")));
			medidas.forEach((k, v) -> t.append(String.format(Locale.ROOT, "%s de %.3f a %.3f (a mediana %.3f); ", k, naFracao(v, 0), naFracao(v, 0.999),
					naFracao(v, 0.5))));
			faixasPorTipo.forEach((k, f) -> t.append(String.format(Locale.ROOT, "%s a beira de %.2f a %.2f do raio de base, a volta de %.1f a %.1f; ", k, f[0], f[1],
					f[2], f[3])));
			t.append("| ");
		}
		// a prova do contorno de antes da revisão: as mesmas quedas do jogo (o segmento, o raio e o nível), o contorno de antes
		Random r = new Random(1618);
		int reprovadas = 0;
		int caudas = 0;
		int caudasReprovadas = 0;
		List<Double> deAntes = new ArrayList<>();
		for (Queda q : doJogo) {
			QuedasDoMundo.Assento a = q.assento();
			QuedasDoMundo.Assento antes = new QuedasDoMundo.Assento(a.x0(), a.z0(), a.x1(), a.z1(), a.raio(), a.volta(), a.nivel(),
					contornoDeAntes(r, q.tipo(), q.direcao()));
			double[] m = contornoDoAssento(antes, q.direcao());
			boolean reprova = regular(m[2], m[4], a.raio());
			reprovadas += reprova ? 1 : 0;
			deAntes.add(m[2]);
			if (q.tipo() == Tipo.CAUDA) {
				caudas++;
				caudasReprovadas += reprova ? 1 : 0;
			}
		}
		// a prova do círculo deslocado: um círculo perfeito de raio 15, o centro 1,5 bloco de lado do centro do assento
		double[] deslocado = new double[2 * RAIOS_DO_CONTORNO];
		for (int i = 0; i < RAIOS_DO_CONTORNO; i++) {
			double th = 2 * Math.PI * i / RAIOS_DO_CONTORNO;
			deslocado[2 * i] = 1.5 + 15 * Math.cos(th);
			deslocado[2 * i + 1] = 15 * Math.sin(th);
		}
		double[] circulo = desvioDaFormaRegular(deslocado);
		System.out.printf(Locale.ROOT, "[medida] o contorno do assento (o relevo, %d raios; o limite do desvio da beira, o maior de %.2f bloco e %.2f do raio de "
				+ "base, e o dos degraus, de %.2f e %.2f; a meta da mediana, %.2f): %s; o contorno de antes da revisão nas mesmas quedas: %d de %d reprovadas (as caudas, "
				+ "%d de %d), o desvio da beira de %.3f a %.3f (a mediana %.3f); o círculo deslocado 1,5: %.4f; a volta sem o perfil (a primeira revisão), os "
				+ "degraus quase paralelos em %d de %d (o mínimo da variação, %.2f)%n", RAIOS_DO_CONTORNO, DESVIO_MINIMO[0], DESVIO_MINIMO[1], DESVIO_DOS_DEGRAUS[0],
				DESVIO_DOS_DEGRAUS[1], DESVIO_MEDIANO, t, reprovadas, doJogo.size(), caudasReprovadas, caudas, naFracao(deAntes, 0), naFracao(deAntes, 0.999),
				naFracao(deAntes, 0.5), circulo[0], paralelasSemPerfil[0], paralelasSemPerfil[1], PARALELISMO_MINIMO);
		List<String> doJogoP = problemas.get("assentos");
		assertTrue(doJogoP.isEmpty(), doJogoP.size() + " assentos com cara de padrão: " + doJogoP.subList(0, Math.min(10, doJogoP.size())));
		assertTrue(quantas.get("assentos") > 100, "poucas quedas: " + quantas);
		// a prova do paralelismo: a mesma volta sem o perfil (o mesmo k em todo ângulo, a primeira revisão) reprova em toda queda
		assertEquals(paralelasSemPerfil[1], paralelasSemPerfil[0], "a volta sem o perfil passou em alguma queda (os degraus paralelos)");
		// as provas: o assento redondo de antes reprova em toda queda (a forma regular), o círculo deslocado reprova, e o contorno de antes da
		// revisão reprova em toda cauda e em quase toda queda
		long regulares = problemas.get("assentos_redondos").stream().filter(k -> k.contains("da forma regular mais perto")).count();
		assertEquals((long) quantas.get("assentos_redondos"), regulares, "o assento redondo de antes passou em alguma queda");
		assertTrue(circulo[0] < DESVIO_MINIMO[0], "o círculo deslocado passou: " + circulo[0]);
		assertTrue(caudas > 10 && caudasReprovadas == caudas, "o contorno de antes passou numa cauda: " + caudasReprovadas + " de " + caudas);
		assertTrue(reprovadas >= 0.9 * doJogo.size(), "o contorno de antes passou em muitas quedas: " + reprovadas + " de " + doJogo.size());
	}

	/**
	 * O CUSTO DO TETO DO CAMPO (09/10/2026; cada medida do chão cru, ~2 ms no jogo), nas quedas do ermo (30 × 30 células) e da aproximação
	 * (300 aeroportos sintéticos), no relevo e no relevo serrilhado:
	 * - as medidas da conferência do lugar, na regra do jogo e na de antes (o campo sem teto): as mesmas quedas, e a do jogo mede só as
	 *   colunas da volta que os cantos não certificam (impressas: quase as mesmas);
	 * - as do chão inteiro de cada queda (o que o ChaoDaQueda pede quando todos os chunks dela são gerados, chunk a chunk: os cantos das
	 *   células do chão e as colunas que eles não certificam), por porte, e o pior chunk (o que um chunk paga de uma vez);
	 * - a conta guardada da queda (Queda.medidasDoCampo) é a mesma que a contada no chão cru.
	 * O teto do teste: até 1 medida a cada 10 colunas do chão em média, e a conferência do lugar até 10% mais cara que a de antes.
	 */
	@Test
	void oTetoDoCampoEOCusto() {
		Aeroportos semAeroportos = new Aeroportos(vazio, semTrem, Ferrovias.SEM_VULCOES);
		Map<String, Greide.Chao> chaos = new java.util.LinkedHashMap<>();
		chaos.put("o relevo", QuedasDoMundoTest::chao);
		chaos.put("o relevo serrilhado", RelevoDeMentira::serrilhado);
		for (Map.Entry<String, Greide.Chao> e : chaos.entrySet()) {
			long[] doLugar = new long[2];
			long[] sorteadas = new long[2];
			Map<String, long[]> porPorte = new TreeMap<>();
			long colunas = 0;
			long doChao = 0;
			long piorChunk = 0;
			int quedas = 0;
			for (QuedasDoMundo.Regra regra : List.of(QuedasDoMundo.Regra.ASSENTOS, QuedasDoMundo.Regra.ASSENTOS_SEM_TETO)) {
				AtomicLong medidas = new AtomicLong();
				Greide.Chao chao = e.getValue();
				QuedasDoMundo qm = new QuedasDoMundo(vazio, semTrem, semAeroportos, Ferrovias.SEM_VULCOES, new Greide((x, z) -> {
					medidas.incrementAndGet();
					return chao.em(x, z);
				}), desgasteVazio, regra);
				List<Queda> qs = quedasDoTeto(qm, null);
				int k = regra == QuedasDoMundo.Regra.ASSENTOS ? 0 : 1;
				doLugar[k] = medidas.get();
				sorteadas[k] = qm.motivos().get("sorteadas");
				if (k == 1) {
					continue;
				}
				quedas = qs.size();
				for (Queda q : qs) {
					long antes = medidas.get();
					int[] c = q.caixa();
					long daQueda = 0;
					for (int x0 = Math.floorDiv(c[0], 16) * 16; x0 <= c[2]; x0 += 16) {
						for (int z0 = Math.floorDiv(c[1], 16) * 16; z0 <= c[3]; z0 += 16) {
							long antesDoChunk = medidas.get();
							for (int x = x0; x < x0 + 16; x++) {
								for (int z = z0; z < z0 + 16; z++) {
									if (q.noChao(x, z)) {
										q.alvo(x, z, 64);
										colunas++;
										daQueda++;
									}
								}
							}
							piorChunk = Math.max(piorChunk, medidas.get() - antesDoChunk);
						}
					}
					long m = medidas.get() - antes;
					assertEquals(m, q.medidasDoCampo(), q + ": as medidas guardadas da queda e as contadas");
					doChao += m;
					long[] pp = porPorte.computeIfAbsent(q.porte(), kk -> new long[3]);
					pp[0]++;
					pp[1] += m;
					pp[2] += daQueda;
				}
			}
			StringBuilder t = new StringBuilder();
			porPorte.forEach((k, v) -> t.append(String.format(Locale.ROOT, "%s %.0f (%.0f colunas); ", k, (double) v[1] / v[0], (double) v[2] / v[0])));
			System.out.printf(Locale.ROOT, "[medida] o custo do teto do campo (%s, %d quedas): a conferência do lugar %.0f medidas por queda sorteada (a regra de antes, "
					+ "%.0f); o chão inteiro de cada queda, %.0f medidas (%.1f s no jogo, a ~2 ms; 1 a cada %.1f colunas), o pior chunk %d (%.0f ms); por porte %s%n",
					e.getKey(), quedas, (double) doLugar[0] / sorteadas[0], (double) doLugar[1] / sorteadas[1], (double) doChao / quedas, doChao * 0.002 / quedas,
					(double) colunas / doChao, piorChunk, piorChunk * 2.0, t);
			assertEquals(sorteadas[0], sorteadas[1]);
			assertTrue(doChao * 10 <= colunas, e.getKey() + ": o chão inteiro custa " + doChao + " medidas para " + colunas + " colunas");
			assertTrue(doLugar[0] <= 1.10 * doLugar[1], e.getKey() + ": a conferência do lugar custa " + doLugar[0] + " (antes, " + doLugar[1] + ")");
		}
	}

	/**
	 * A REGRA DOS ASSENTOS pela conta DAQUI (09/10/2026; a QuedasDoMundo.medirComAssento refeita sem ela; desde a revisão do mesmo dia, nas
	 * células do gerador; desde o contorno irregular, também de 09/10/2026, o assento até a beira de cada ângulo e a volta até a largura
	 * dela ali: Assento.alem e voltaEm): o nível do assento a até CORTE_DO_ASSENTO do chão cru em cada canto (os múltiplos de 4) de cada
	 * célula de 4 × 4 com o meio de uma coluna no assento; os nós da grade de 16 da volta (até a largura dela além da beira) a até TETO_DA_VOLTA do
	 * nível; cada coluna da volta no chão da queda com a superfície planejada a até TETO_DA_VOLTA do canto mais baixo e do mais alto da
	 * célula dela; dois nós vizinhos da grade de 16, um deles bem perto do núcleo (a até 15: a conta da QuedasDoMundo usa 16 no ponto do
	 * nó) e não os dois no assento, a até DEGRAU_DO_CAMINHO; e a superfície planejada nas colunas dos nós de 16 do núcleo, fora do assento
	 * e da volta, a até 1 do cru (a interpolação passa pelos nós; o meio da coluna fica a meio bloco deles).
	 */
	static List<String> regraDosAssentos(Queda q, Greide.Chao cru) {
		List<String> p = new ArrayList<>();
		QuedasDoMundo.Assento a = q.assento();
		if (a == null) {
			return List.of(q + ": sem assento");
		}
		// desde o contorno irregular (09/10/2026): o assento até a beira de cada ângulo (Assento.alem) e a volta até a largura dela ali
		double[] centro = a.centro();
		double[] faixas = a.faixas();
		double alcance = faixas[1] + faixas[3] + 2;
		int tetoDaVolta = QuedasDoMundo.CORTE_DO_ASSENTO + QuedasDoMundo.MAIS_NA_VOLTA;
		// as células de 4 em volta do assento e da volta: no assento, os 4 cantos a até CORTE_DO_ASSENTO do nível; na volta, cada coluna
		for (int x = Math.floorDiv((int) Math.floor(centro[0] - alcance), 4) * 4 - 4; x <= centro[0] + alcance + 4; x += 4) {
			for (int z = Math.floorDiv((int) Math.floor(centro[1] - alcance), 4) * 4 - 4; z <= centro[1] + alcance + 4; z += 4) {
				int[] k = {cru.em(x, z), cru.em(x + 4, z), cru.em(x, z + 4), cru.em(x + 4, z + 4)};
				int baixo = Math.min(Math.min(k[0], k[1]), Math.min(k[2], k[3]));
				int alto = Math.max(Math.max(k[0], k[1]), Math.max(k[2], k[3]));
				boolean noAssento = false;
				for (int u = 0; u < 4; u++) {
					for (int v = 0; v < 4; v++) {
						double d = a.alem(x + u + 0.5, z + v + 0.5);
						noAssento |= d <= 0;
						if (d > 0 && d <= a.voltaEm(x + u + 0.5, z + v + 0.5) && q.noChao(x + u, z + v)) {
							int alvo = q.alvoLiso(x + u, z + v);
							if (Math.max(alvo - baixo, alto - alvo) > tetoDaVolta) {
								p.add(String.format(Locale.ROOT, "%s: a volta na coluna (%d, %d) a até %d dos cantos da célula", q, x + u, z + v,
										Math.max(alvo - baixo, alto - alvo)));
							}
						}
					}
				}
				if (noAssento && (alto - a.nivel() > QuedasDoMundo.CORTE_DO_ASSENTO || a.nivel() - baixo > QuedasDoMundo.CORTE_DO_ASSENTO)) {
					p.add(String.format(Locale.ROOT, "%s: o assento a %d e %d dos cantos da célula (%d, %d)", q, baixo - a.nivel(), alto - a.nivel(), x, z));
				}
			}
		}
		int[] c = q.caixa();
		for (int x = Math.floorDiv(c[0], 16) * 16 - 16; x <= c[2] + 16; x += 16) {
			for (int z = Math.floorDiv(c[1], 16) * 16 - 16; z <= c[3] + 16; z += 16) {
				double d = a.alem(x, z);
				int y = cru.em(x, z);
				if (d <= a.voltaEm(x, z) && Math.abs(y - a.nivel()) > tetoDaVolta) {
					p.add(String.format(Locale.ROOT, "%s: a volta a %d do nível em (%d, %d)", q, y - a.nivel(), x, z));
				}
				for (int[] v : new int[][] {{x + 16, z}, {x, z + 16}}) {
					if (d <= 0 && a.alem(v[0], v[1]) <= 0 || q.fora(x, z) > 15 && q.fora(v[0], v[1]) > 15) {
						continue;
					}
					if (Math.abs(cru.em(v[0], v[1]) - y) > QuedasDoMundo.DEGRAU_DO_CAMINHO) {
						p.add(String.format(Locale.ROOT, "%s: o degrau de %d entre (%d, %d) e (%d, %d)", q, cru.em(v[0], v[1]) - y, x, z, v[0], v[1]));
					}
				}
				if (QuedasDoMundo.pedaco(a, x, z) == QuedasDoMundo.CAMPO && d > a.voltaEm(x, z) + 1 && q.noNucleo(x, z) && Math.abs(q.alvoLiso(x, z) - y) > 1) {
					p.add(String.format(Locale.ROOT, "%s: a superfície a %d do nó (%d, %d)", q, q.alvoLiso(x, z) - y, x, z));
				}
			}
		}
		return p;
	}

	/**
	 * A REGRA DO CHÃO DO ESTUDO (6.1: "o cru numa grade de 16 dentro do corredor variar ≤ 8"), pela conta daqui: os nós da grade de 16
	 * a 1 ou mais dentro do núcleo (a QuedasDoMundo confere os nós do núcleo, a beira inclusive), o maior menos o menor do cru.
	 */
	static List<String> regraDoEstudo(Queda q, Greide.Chao cru) {
		int[] c = q.caixa();
		int menor = Integer.MAX_VALUE;
		int maior = Integer.MIN_VALUE;
		for (int x = Math.floorDiv(c[0], 16) * 16; x <= c[2]; x += 16) {
			for (int z = Math.floorDiv(c[1], 16) * 16; z <= c[3]; z += 16) {
				if (q.fora(x, z) > -1) {
					continue;
				}
				int y = cru.em(x, z);
				menor = Math.min(menor, y);
				maior = Math.max(maior, y);
			}
		}
		return maior - menor > 8 ? List.of(q + ": o cru varia " + (maior - menor) + " nos nós de 16 do núcleo") : List.of();
	}

	/**
	 * QUANTAS ACHAM LUGAR EM CHÃOS MAIS ÁSPEROS (a medida da regra do chão: impressa para o docs/arquitetura/12-os-aeroportos.md), nas
	 * duas regras (a do estudo e a dos assentos, desde 09/10/2026): o ermo do mundo vazio (20 × 20 células) em cinco chãos: o suave, o
	 * ondulado do FerroviaNoMundoTest (as ondas de ±10 e ±8 e as de ±3 a cada ~380), o de morrotes (as ondas longas de ±6 e os morrotes de
	 * ±3 a cada ~40 blocos: menores que a grade de 32), o de morros (±6 a cada ~100) e o de relevo (o dos testes, calibrado pelo jogo); de
	 * cada um, as achadas, as recusadas pelo chão e o maior corte ou aterro (o corteEAterro, numa grade de 2). No suave, todas acham lugar.
	 */
	@Test
	void quantasAchamLugarEmChaosMaisAsperos() {
		Map<String, Greide.Chao> chaos = new java.util.LinkedHashMap<>();
		chaos.put("suave", QuedasDoMundoTest::suave);
		chaos.put("ondulado", (x, z) -> 64 + (int) Math.round(10 * Math.sin(x / 300.0) + 8 * Math.cos(z / 250.0) + 3 * Math.sin((x + z) / 60.0)));
		chaos.put("morrotes", (x, z) -> 64 + (int) Math.round(6 * Math.sin(x / 400.0) + 3 * Math.sin(x / 6.5) * Math.cos(z / 7.5)));
		chaos.put("morros", (x, z) -> 64 + (int) Math.round(6 * Math.sin(x / 400.0) + 6 * Math.sin(x / 16.0) * Math.cos(z / 18.0)));
		chaos.put("relevo", QuedasDoMundoTest::chao);
		StringBuilder t = new StringBuilder();
		for (QuedasDoMundo.Regra regra : QuedasDoMundo.Regra.values()) {
			t.append(regra).append(": ");
			for (Map.Entry<String, Greide.Chao> e : chaos.entrySet()) {
				t.append(e.getKey()).append(": ").append(achamLugar(regra, e.getKey(), e.getValue())).append("; ");
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o chão nas duas regras (o estudo: a grade de %d, até %d no núcleo, %d entre vizinhos; os assentos: o assento "
				+ "até %d, a volta até %d, %d entre vizinhos do caminho): %s%n", QuedasDoMundo.PASSO_DO_CHAO, QuedasDoMundo.VARIACAO_DO_CHAO,
				QuedasDoMundo.DEGRAU_DO_CHAO, QuedasDoMundo.CORTE_DO_ASSENTO, QuedasDoMundo.CORTE_DO_ASSENTO + QuedasDoMundo.MAIS_NA_VOLTA,
				QuedasDoMundo.DEGRAU_DO_CAMINHO, t);
	}

	/** As quedas do ermo do mundo vazio (20 × 20 células) na regra e no chão dados: as achadas, as recusadas pelo chão e o corte ou aterro. */
	static String achamLugar(QuedasDoMundo.Regra regra, String nome, Greide.Chao chao) {
		QuedasDoMundo qm = new QuedasDoMundo(vazio, semTrem, new Aeroportos(vazio, semTrem, Ferrovias.SEM_VULCOES), Ferrovias.SEM_VULCOES, new Greide(chao),
				desgasteVazio, regra);
		int achadas = 0;
		int maior = 0;
		double soma = 0;
		int colunas = 0;
		for (int cx = 0; cx < 20; cx++) {
			for (int cz = 0; cz < 20; cz++) {
				Queda q = qm.doErmo(cx, cz);
				if (q == null) {
					continue;
				}
				achadas++;
				double[] ca = qm.corteEAterro(q, 2);
				maior = Math.max(maior, (int) ca[0]);
				soma += ca[1] * ca[2];
				colunas += (int) ca[2];
			}
		}
		Map<String, Long> mo = qm.motivos();
		if (nome.equals("suave")) {
			assertEquals((long) achadas, mo.get("sorteadas"), "no chão suave, uma queda sem lugar: " + mo);
		}
		return String.format(Locale.ROOT, "%d de %d sorteadas (%d sem lugar; %d lugares recusados pelo chão de %d), o corte ou aterro até %d (a média %.2f)",
				achadas, mo.get("sorteadas"), mo.get("sem_lugar"), mo.get("chao"), mo.get("lugares"), maior, soma / Math.max(1, colunas));
	}

	// ============================================================================================== o chão dos testes é o do jogo

	/** Uma regra num chão: as sorteadas da H2 (o ermo do mundo vazio) e da H1 (os aeroportos sintéticos) e as medidas do chão cru. */
	private record NoChao(List<QuedasDoMundo.Sorteada> ermo, List<QuedasDoMundo.Sorteada> aproximacao, long medidasDoErmo, long medidasDaAproximacao,
			QuedasDoMundo quedas, QuedasDoMundo quedasDaAproximacao) {
	}

	/**
	 * As sorteadas da regra no chão: o ermo do mundo vazio ('celulas' × 'celulas' células) e a aproximação de 'aeroportos' aeroportos
	 * sintéticos (a semente 29: outros que os do medir), com as medidas do chão cru contadas à parte.
	 */
	static NoChao noChao(QuedasDoMundo.Regra regra, Greide.Chao chao, int celulas, int aeroportos) {
		AtomicLong medidas = new AtomicLong();
		Greide g = new Greide((x, z) -> {
			medidas.incrementAndGet();
			return chao.em(x, z);
		});
		QuedasDoMundo q = new QuedasDoMundo(vazio, semTrem, new Aeroportos(vazio, semTrem, Ferrovias.SEM_VULCOES), Ferrovias.SEM_VULCOES, g, desgasteVazio,
				regra);
		List<QuedasDoMundo.Sorteada> ermo = new ArrayList<>();
		for (int cx = 0; cx < celulas; cx++) {
			for (int cz = 0; cz < celulas; cz++) {
				QuedasDoMundo.Sorteada so = q.sorteadaDoErmo(cx, cz);
				if (so != null) {
					ermo.add(so);
				}
			}
		}
		long doErmo = medidas.get();
		QuedasDoMundo q1 = new QuedasDoMundo(vazio, semTrem, new Aeroportos(vazio, semTrem, Ferrovias.SEM_VULCOES), Ferrovias.SEM_VULCOES, g, desgasteVazio,
				regra);
		List<QuedasDoMundo.Sorteada> aproximacao = new ArrayList<>();
		Random r = new Random(29);
		for (int k = 0; k < aeroportos; k++) {
			QuedasDoMundo.Sorteada so = q1.sorteadaDaAproximacao(sintetico(r, k * 40000));
			if (so != null) {
				aproximacao.add(so);
			}
		}
		return new NoChao(ermo, aproximacao, doErmo, medidas.get() - doErmo, q, q1);
	}

	/**
	 * Os achados de cada PORTE e de cada TIPO de uma lista de sorteadas, impressos: a fração achada de cada um e a fração dele nas achadas
	 * contra a nas sorteadas. Devolve os problemas: um porte ou um tipo com ao menos 30 sorteadas e menos de 'minimo' achadas, ou um porte
	 * com a fração nas achadas a mais de 'desvio' da fração nas sorteadas (os portes achados longe dos sorteados).
	 */
	static List<String> achadasPorPorte(String nome, List<QuedasDoMundo.Sorteada> todas, double minimo, double desvio) {
		List<String> p = new ArrayList<>();
		Map<String, int[]> porPorte = new TreeMap<>();
		Map<String, int[]> porTipo = new TreeMap<>();
		int achadas = 0;
		for (QuedasDoMundo.Sorteada so : todas) {
			int[] a = porPorte.computeIfAbsent(so.porte(), k -> new int[2]);
			int[] b = porTipo.computeIfAbsent(so.tipo().name(), k -> new int[2]);
			a[0]++;
			b[0]++;
			if (so.achada()) {
				a[1]++;
				b[1]++;
				achadas++;
			}
		}
		StringBuilder t = new StringBuilder();
		for (Map.Entry<String, int[]> e : porPorte.entrySet()) {
			int[] v = e.getValue();
			double daSorteada = (double) v[0] / todas.size();
			double daAchada = (double) v[1] / Math.max(1, achadas);
			t.append(String.format(Locale.ROOT, "%s %d/%d (%.0f%%; %.1f%% das achadas, %.1f%% das sorteadas); ", e.getKey(), v[1], v[0], 100.0 * v[1] / v[0],
					100 * daAchada, 100 * daSorteada));
			if (v[0] >= 30 && v[1] < minimo * v[0]) {
				p.add(String.format(Locale.ROOT, "%s: o porte %s achou lugar em %d de %d", nome, e.getKey(), v[1], v[0]));
			}
			if (Math.abs(daAchada - daSorteada) > desvio) {
				p.add(String.format(Locale.ROOT, "%s: o porte %s é %.1f%% das achadas e %.1f%% das sorteadas", nome, e.getKey(), 100 * daAchada, 100 * daSorteada));
			}
		}
		t.append("| ");
		for (Map.Entry<String, int[]> e : porTipo.entrySet()) {
			int[] v = e.getValue();
			t.append(String.format(Locale.ROOT, "%s %d/%d (%.0f%%); ", e.getKey(), v[1], v[0], 100.0 * v[1] / v[0]));
			if (v[0] >= 30 && v[1] < minimo * v[0]) {
				p.add(String.format(Locale.ROOT, "%s: o tipo %s achou lugar em %d de %d", nome, e.getKey(), v[1], v[0]));
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %s: %d sorteadas, %d achadas (%.1f%%); por porte %sos portes%n", nome, todas.size(), achadas,
				100.0 * achadas / Math.max(1, todas.size()), t);
		return p;
	}

	/**
	 * A ORDEM DO JOGO pela REGRA DO ESTUDO (Regra.ESTUDO) num chão, no ermo do mundo vazio (40 × 40 células) e na aproximação de 600
	 * aeroportos sintéticos. A medida do jogo (09/10/2026; o mundo teste_m4s, a semente 20261003; o /dd aviao contar 16000 na origem e as
	 * buscas do /dd aviao ir a até 32.000 blocos): 8 quedas sorteadas e 3 achadas (5 sem lugar, 63%), 34 de 57 lugares recusados pelo chão;
	 * as achadas (as 3 e as 4 das buscas) todas de teco-teco, nenhuma barriga, nenhuma cauda, nenhuma H1. A ordem, aqui: (a) ao menos 40%
	 * das sorteadas sem lugar; (b) os jatos grandes (o médio e o largo) filtrados: a fração achada deles até 0,6 da do teco-teco. A parte
	 * dos lugares recusados pelo chão (c) fica nos mundos com os povoados (fracaoDoChao: no mundo vazio, o chão e a planta são os únicos
	 * motivos, e ela sai perto de 100% em qualquer chão que reprove algo; ⛑ 09/10/2026, a revisão). Devolve os problemas (vazio: o chão dá a
	 * ordem do jogo).
	 */
	static List<String> ordemDoJogo(String nome, Greide.Chao chao) {
		NoChao n = noChao(QuedasDoMundo.Regra.ESTUDO, chao, 40, 600);
		List<QuedasDoMundo.Sorteada> todas = new ArrayList<>(n.ermo());
		todas.addAll(n.aproximacao());
		int semLugar = 0;
		int[] teco = new int[2];
		int[] grandes = new int[2];
		for (QuedasDoMundo.Sorteada so : todas) {
			semLugar += so.achada() ? 0 : 1;
			int[] c = so.porte().equals("teco_teco") ? teco : so.porte().equals("jato_medio") || so.porte().equals("jato_largo") ? grandes : null;
			if (c != null) {
				c[0]++;
				c[1] += so.achada() ? 1 : 0;
			}
		}
		achadasPorPorte("a regra do estudo no chão " + nome, todas, 0, 1);
		long lugares = 0;
		long chaoRecusou = 0;
		for (QuedasDoMundo q : List.of(n.quedas(), n.quedasDaAproximacao())) {
			lugares += q.motivos().get("lugares") - q.motivos().get("achadas");
			chaoRecusou += q.motivos().get("chao");
		}
		double fTeco = (double) teco[1] / Math.max(1, teco[0]);
		double fGrandes = (double) grandes[1] / Math.max(1, grandes[0]);
		System.out.printf(Locale.ROOT, "[medida] a regra do estudo no chão %s (o mundo vazio): %d de %d sorteadas sem lugar (%.0f%%; no jogo, 5 de 8); achados o "
				+ "teco-teco %.0f%%, o jato médio e o largo %.0f%%; %d de %d lugares recusados pelo chão (sem os povoados: só o chão e a planta recusam)%n", nome,
				semLugar, todas.size(), 100.0 * semLugar / todas.size(), 100 * fTeco, 100 * fGrandes, chaoRecusou, lugares);
		List<String> p = new ArrayList<>();
		if (semLugar < 0.40 * todas.size()) {
			p.add(String.format(Locale.ROOT, "só %d de %d sorteadas sem lugar (o jogo: 5 de 8)", semLugar, todas.size()));
		}
		if (fGrandes > 0.6 * fTeco) {
			p.add(String.format(Locale.ROOT, "os jatos grandes acham lugar em %.0f%%, o teco-teco em %.0f%% (o jogo: só teco-tecos)", 100 * fGrandes, 100 * fTeco));
		}
		return p;
	}

	/** A PARTE DO CHÃO nos lugares recusados do jogo (09/10/2026: 34 de 57) e a faixa de 3 desvios padrão dela (57 lugares: de 40% a 79%). */
	static final double CHAO_NO_JOGO = 34.0 / 57;
	static final double[] FAIXA_DO_CHAO = {CHAO_NO_JOGO - 3 * Math.sqrt(CHAO_NO_JOGO * (1 - CHAO_NO_JOGO) / 57),
			CHAO_NO_JOGO + 3 * Math.sqrt(CHAO_NO_JOGO * (1 - CHAO_NO_JOGO) / 57)};

	/** {os recusados pelo chão, os recusados} dentro da FAIXA_DO_CHAO? */
	static boolean dentroDaFaixaDoChao(long[] c) {
		double f = (double) c[0] / Math.max(1, c[1]);
		return c[1] > 0 && f >= FAIXA_DO_CHAO[0] && f <= FAIXA_DO_CHAO[1];
	}

	/**
	 * (c) A PARTE DOS LUGARES RECUSADOS PELO CHÃO, pela regra do estudo, nos mundos dados (com os povoados, as rodovias, os vulcões, as
	 * ruínas e os aeroportos, como no jogo): {os recusados pelo chão, os recusados}. A ordem do jogo: a fração dentro da FAIXA_DO_CHAO.
	 */
	static long[] fracaoDoChao(List<Mundo> mundos) {
		long chao = 0;
		long recusados = 0;
		for (Mundo w : mundos) {
			QuedasDoMundo estudo = new QuedasDoMundo(w.povoados(), w.ferrovias(), w.aeroportos(), w.vulcoes(), w.greide(), w.desgaste(), w.pistas(),
					QuedasDoMundo.Regra.ESTUDO);
			quedasDe(estudo, w);
			chao += estudo.motivos().get("chao");
			recusados += estudo.motivos().get("lugares") - estudo.motivos().get("achadas");
		}
		return new long[] {chao, recusados};
	}

	/**
	 * O CHÃO DAS QUEDAS É O DO JOGO (a calibração, 09/10/2026; a lição o-chao-de-mentira-se-calibra-pelo-jogo, o passo 3): a regra do
	 * estudo, a do jogo até a medida, no chão dos testes daqui (QuedasDoMundoTest.chao), dá a ordem que o jogo deu (ordemDoJogo); no chão
	 * suave de antes, não (a prova: lá a regra do estudo achava lugar para todas, e a medida enganava). Falha se o chão dos testes ficar
	 * suave de novo. (c), a parte dos lugares recusados pelo chão, nos mundos de teste (com os povoados, as rodovias e os vulcões, como no
	 * jogo: 34 de 57, na FAIXA_DO_CHAO); a prova dela, o mundo 11 no chão suave (o chão quase não recusa). Impressa também a regra do estudo
	 * nos mundos de teste.
	 */
	@Test
	void oChaoDasQuedasEDoJogo() {
		List<String> relevo = ordemDoJogo("dos testes (o relevo)", QuedasDoMundoTest::chao);
		assertTrue(relevo.isEmpty(), "a regra do estudo no chão dos testes não dá a ordem do jogo (o chão ficou suave?): " + relevo);
		List<String> suave = ordemDoJogo("suave (o de antes)", QuedasDoMundoTest::suave);
		assertFalse(suave.isEmpty(), "no chão suave a regra do estudo deu a ordem do jogo: a calibração não prova nada");
		// (c) nos mundos de relevo, e a prova no mundo 11 suave
		long[] c = fracaoDoChao(MUNDOS);
		Mundo w11suave = mundo(SAIS[0], QuedasDoMundoTest::suave, "o suave");
		long[] cs = fracaoDoChao(List.of(w11suave));
		COISAS.remove(w11suave);
		System.out.printf(Locale.ROOT, "[medida] a regra do estudo nos mundos (c): o chão recusou %d de %d lugares (%.0f%%; no jogo, 34 de 57, 60%%: a faixa de "
				+ "%.0f%% a %.0f%%); no mundo 11 suave, %d de %d%n", c[0], c[1], 100.0 * c[0] / Math.max(1, c[1]), 100 * FAIXA_DO_CHAO[0], 100 * FAIXA_DO_CHAO[1],
				cs[0], cs[1]);
		assertTrue(dentroDaFaixaDoChao(c), "a parte do chão nos lugares recusados dos mundos de relevo: " + c[0] + " de " + c[1]);
		assertFalse(dentroDaFaixaDoChao(cs), "no mundo suave, a parte do chão deu a do jogo: " + cs[0] + " de " + cs[1]);
		for (Mundo w : MUNDOS) {
			QuedasDoMundo estudo = new QuedasDoMundo(w.povoados(), w.ferrovias(), w.aeroportos(), w.vulcoes(), w.greide(), w.desgaste(), w.pistas(),
					QuedasDoMundo.Regra.ESTUDO);
			Map<String, Integer> portes = new TreeMap<>();
			for (Queda q : quedasDe(estudo, w)) {
				portes.merge(q.porte(), 1, Integer::sum);
			}
			System.out.printf(Locale.ROOT, "[medida] a regra do estudo no mundo %d (o relevo): os portes achados %s; os motivos %s (a regra dos assentos: %s)%n",
					w.sal(), portes, estudo.motivos(), w.quedas().motivos());
		}
	}

	/**
	 * A REGRA DOS ASSENTOS ACHA LUGAR PARA TODO PORTE E TODO TIPO NO RELEVO (09/10/2026; o pedido do dono do M4A2: os aviões destruídos, "as
	 * partes espalhadas pelo ambiente", de todos os tipos): no mundo vazio (o ermo, 60 × 60 células; a aproximação de 3.000 aeroportos
	 * sintéticos), cada porte e cada tipo com ao menos 30 sorteadas acha lugar em ao menos 85%, na H2 e na H1, e a fração de cada porte nas
	 * achadas fica a até 3 pontos da fração nas sorteadas. Impressos ao lado (a tabela do docs/arquitetura/12-os-aeroportos.md): o chão
	 * suave nas duas regras e a regra do estudo no relevo, e as medidas do chão cru por queda sorteada. A prova: a regra do estudo no relevo
	 * reprova (os jatos ficam sem lugar).
	 */
	@Test
	void aRegraDosAssentosAchaLugarParaTodoPorte() {
		NoChao assentos = noChao(QuedasDoMundo.Regra.ASSENTOS, QuedasDoMundoTest::chao, 60, 3000);
		List<String> p = new ArrayList<>(achadasPorPorte("H2 (o ermo), a regra dos assentos, o relevo", assentos.ermo(), 0.85, 0.03));
		p.addAll(achadasPorPorte("H1 (a aproximação), a regra dos assentos, o relevo", assentos.aproximacao(), 0.85, 0.03));
		System.out.printf(Locale.ROOT, "[medida] a regra dos assentos no relevo: %.0f medidas do chão cru por queda sorteada no ermo, %.0f na aproximação; os "
				+ "motivos do ermo %s; da aproximação %s%n", (double) assentos.medidasDoErmo() / Math.max(1, assentos.ermo().size()),
				(double) assentos.medidasDaAproximacao() / Math.max(1, assentos.aproximacao().size()), assentos.quedas().motivos(),
				assentos.quedasDaAproximacao().motivos());
		assertTrue(p.isEmpty(), p.toString());
		// ao lado: o chão suave nas duas regras e a regra do estudo no relevo
		for (Object[] c : new Object[][] {{QuedasDoMundo.Regra.ASSENTOS, "o suave", (Greide.Chao) QuedasDoMundoTest::suave},
				{QuedasDoMundo.Regra.ESTUDO, "o suave", (Greide.Chao) QuedasDoMundoTest::suave}}) {
			NoChao n = noChao((QuedasDoMundo.Regra) c[0], (Greide.Chao) c[2], 60, 3000);
			achadasPorPorte("H2 (o ermo), a regra " + c[0] + ", " + c[1], n.ermo(), 0, 1);
			achadasPorPorte("H1 (a aproximação), a regra " + c[0] + ", " + c[1], n.aproximacao(), 0, 1);
			System.out.printf(Locale.ROOT, "[medida] a regra %s no chão %s: %.0f medidas do chão cru por queda sorteada no ermo, %.0f na aproximação%n", c[0],
					c[1], (double) n.medidasDoErmo() / Math.max(1, n.ermo().size()), (double) n.medidasDaAproximacao() / Math.max(1, n.aproximacao().size()));
		}
		// a prova: a regra do estudo no relevo deixa os jatos sem lugar
		NoChao estudo = noChao(QuedasDoMundo.Regra.ESTUDO, QuedasDoMundoTest::chao, 60, 3000);
		List<String> prova = new ArrayList<>(achadasPorPorte("H2 (o ermo), a regra ESTUDO, o relevo", estudo.ermo(), 0.85, 0.03));
		prova.addAll(achadasPorPorte("H1 (a aproximação), a regra ESTUDO, o relevo", estudo.aproximacao(), 0.85, 0.03));
		System.out.printf(Locale.ROOT, "[medida] a regra do estudo no relevo: %.0f medidas do chão cru por queda sorteada no ermo, %.0f na aproximação%n",
				(double) estudo.medidasDoErmo() / Math.max(1, estudo.ermo().size()), (double) estudo.medidasDaAproximacao() / Math.max(1, estudo.aproximacao().size()));
		assertFalse(prova.isEmpty(), "a regra do estudo achou lugar no relevo: a medida não prova nada");
	}

	/**
	 * OS MUNDOS NO CHÃO SUAVE (a comparação, 09/10/2026: o chão dos testes de antes): os três mundos de novo, a regra dos assentos no chão
	 * suave; as contagens, o longe de tudo, o corte ou aterro e o custo, impressos ao lado dos do relevo (docs/arquitetura/12-os-aeroportos.md).
	 * Cada mundo é solto depois de medido (a memória do executor).
	 */
	@Test
	void osMundosNoChaoSuave() {
		List<String> p = new ArrayList<>();
		Map<String, Double> menores = new TreeMap<>();
		int h1 = 0;
		int h2 = 0;
		int aeroportos = 0;
		long medidas = 0;
		int maior = 0;
		for (long sal : SAIS) {
			Mundo w = mundo(sal, QuedasDoMundoTest::suave, "o suave");
			for (Queda q : w.todas()) {
				p.addAll(longeDeTudo(w, q, menores));
				h1 += q.onde() == Onde.APROXIMACAO ? 1 : 0;
				h2 += q.onde() == Onde.ERMO ? 1 : 0;
				maior = Math.max(maior, (int) w.quedas().corteEAterro(q, 2)[0]);
			}
			p.addAll(entreElas(w.todas()));
			aeroportos += w.sitios().size();
			medidas += w.medidas();
			COISAS.remove(w);
		}
		System.out.printf(Locale.ROOT, "[medida] os três mundos no chão suave (a regra dos assentos): %d quedas na aproximação (%d aeroportos), %d no ermo (1 a "
				+ "cada %.0f km²); o maior corte ou aterro %d; %d medidas do chão cru; longe de tudo, a menor folga além do exigido %s%n", h1, aeroportos, h2,
				LADO / 1000.0 * LADO / 1000.0 * SAIS.length / Math.max(1, h2), maior, medidas, arredondar(menores));
		assertTrue(p.isEmpty(), p.size() + " problemas: " + p.subList(0, Math.min(10, p.size())));
	}

	/**
	 * AS SORTEADAS DE UMA CAIXA (o /dd aviao quedas, 09/10/2026): a caixa do mundo 11 inteiro dá as mesmas achadas que a conta do mundo (a
	 * H1 de cada aeroporto e a H2 de cada célula), e cada sorteada uma vez; e O CUSTO da caixa de raio 32.000 (a de 64 × 64 km no meio do
	 * mundo, numa instância nova, sem nada guardado): as medidas do chão cru das quedas e as dos sítios das pistas de terra que elas pedem
	 * (impressas; ~2 ms cada no jogo). A prova: a caixa de metade do mundo dá menos.
	 */
	@Test
	void asSorteadasDaCaixaEOCusto() {
		Mundo w = MUNDOS.get(0);
		List<QuedasDoMundo.Sorteada> todas = w.quedas().sorteadasNaCaixa(0, 0, LADO - 1, LADO - 1);
		Set<String> daCaixa = new HashSet<>();
		Set<String> sorteadas = new HashSet<>();
		for (QuedasDoMundo.Sorteada so : todas) {
			assertTrue(sorteadas.add(so.onde() + " " + so.x() + "," + so.z()), "a sorteada repetida em " + so.x() + ", " + so.z());
			if (so.achada()) {
				daCaixa.add(identidade(so.queda()));
			}
		}
		// a conta do mundo, por fora da caixa: a H1 de cada metrópole (as células do mundo e 2 em volta) com o meio do sítio no mundo, e a
		// H2 de cada célula do ermo dele
		Set<String> doMundo = new HashSet<>();
		for (int cx = -2; cx < LADO / Povoados.CELULA_METROPOLE + 2; cx++) {
			for (int cz = -2; cz < LADO / Povoados.CELULA_METROPOLE + 2; cz++) {
				Povoado m = w.povoados().metropoleDaCelula(cx, cz);
				Sitio s = m == null ? null : w.aeroportos().sitio(m);
				Queda q = s == null || s.cx() < 0 || s.cx() >= LADO || s.cz() < 0 || s.cz() >= LADO ? null : w.quedas().daAproximacao(s);
				if (q != null) {
					doMundo.add(identidade(q));
				}
			}
		}
		for (int cx = 0; cx < LADO / QuedasDoMundo.CELULA_ERMO; cx++) {
			for (int cz = 0; cz < LADO / QuedasDoMundo.CELULA_ERMO; cz++) {
				Queda q = w.quedas().doErmo(cx, cz);
				if (q != null) {
					doMundo.add(identidade(q));
				}
			}
		}
		assertEquals(doMundo, daCaixa, "a caixa do mundo inteiro e a conta do mundo");
		// a prova: a caixa de metade do mundo dá menos
		assertTrue(w.quedas().sorteadasNaCaixa(0, 0, LADO / 2, LADO - 1).size() < todas.size());
		// o custo da caixa de raio 32.000, numa instância nova
		AtomicLong medidas = new AtomicLong();
		AtomicLong dasPistas = new AtomicLong();
		Greide g = new Greide((x, z) -> {
			medidas.incrementAndGet();
			return chao(x, z);
		});
		Pistas pi = new Pistas(w.povoados(), w.ferrovias(), w.aeroportos(), w.vulcoes(), (x, z) -> {
			dasPistas.incrementAndGet();
			return chao(x, z);
		});
		QuedasDoMundo nova = new QuedasDoMundo(w.povoados(), w.ferrovias(), w.aeroportos(), w.vulcoes(), g, w.desgaste(), pi);
		long t0 = System.nanoTime();
		List<QuedasDoMundo.Sorteada> caixa = nova.sorteadasNaCaixa(LADO / 2 - 32000, LADO / 2 - 32000, LADO / 2 + 32000, LADO / 2 + 32000);
		double s = (System.nanoTime() - t0) / 1e9;
		long achadas = caixa.stream().filter(QuedasDoMundo.Sorteada::achada).count();
		System.out.printf(Locale.ROOT, "[medida] o /dd aviao quedas 32000 (o mundo 11, a caixa de 64 × 64 km, o relevo): %d sorteadas, %d achadas; %d medidas do chão "
				+ "cru das quedas e %d dos sítios das pistas de terra (%.0f s no jogo, a ~2 ms cada); a conta, %.2f s%n", caixa.size(), achadas, medidas.get(),
				dasPistas.get(), (medidas.get() + dasPistas.get()) * 0.002, s);
		assertTrue(caixa.size() > 0);
		// o "corte" da caixa (o corteNasCelulas de cada achada: os cantos das células do núcleo) e, ao lado, a amostra a cada 8 da primeira
		// versão: as medidas e o maior de cada um
		long antes = medidas.get();
		double piso = 0;
		double teto = 0;
		int[] pisos = new int[3];
		int[] tetos = new int[3];
		for (QuedasDoMundo.Sorteada so : caixa) {
			if (so.achada()) {
				QuedasDoMundo.CorteDoChao nc = nova.corteNasCelulas(so.queda());
				piso = Math.max(piso, nc.pisoMaior());
				teto = Math.max(teto, nc.tetoMaior());
				for (int k = 0; k < 3; k++) {
					pisos[k] = Math.max(pisos[k], nc.piso()[k]);
					tetos[k] = Math.max(tetos[k], nc.teto()[k]);
					assertTrue(nc.teto()[k] <= QuedasDoMundo.CorteDoChao.tetoDaRegra(k), so.queda() + ": o " + QuedasDoMundo.CorteDoChao.PEDACOS[k]
							+ " passa do teto da regra no corte: " + nc.teto()[k]);
				}
			}
		}
		long nasCelulas = medidas.get() - antes;
		System.out.printf(Locale.ROOT, "[medida] o /dd aviao quedas 32000 ... corte, por pedaço (o piso e o teto; o da regra): o assento %d e %d (%d), a volta %d e %d "
				+ "(%d), o campo %d e %d (%d)%n", pisos[0], tetos[0], QuedasDoMundo.CORTE_DO_ASSENTO, pisos[1], tetos[1], QuedasDoMundo.TETO_DA_VOLTA, pisos[2], tetos[2],
				QuedasDoMundo.TETO_DO_CAMPO);
		antes = medidas.get();
		double aCada8 = 0;
		for (QuedasDoMundo.Sorteada so : caixa) {
			if (so.achada()) {
				aCada8 = Math.max(aCada8, nova.corteEAterro(so.queda(), 8)[0]);
			}
		}
		long medidasACada8 = medidas.get() - antes;
		System.out.printf(Locale.ROOT, "[medida] o /dd aviao quedas 32000 ... corte: nas células, %d medidas (%.0f s no jogo), o piso %.0f e o teto %.0f; a cada 8 (a "
				+ "primeira versão), %d medidas (%.0f s), o maior %.0f%n", nasCelulas, nasCelulas * 0.002, piso, teto, medidasACada8, medidasACada8 * 0.002, aCada8);
		assertTrue(piso <= teto, "o piso " + piso + " e o teto " + teto);
	}

	// ============================================================================================== a caixa do roteiro

	/** A semente do mundo dos roteiros das quedas (o teste_m4s, o teste_m4t, o teste_m4u e o teste_m4v do roteiro m4a2-fg). */
	static final long SEMENTE_DO_ROTEIRO = 20261003L;
	/** O raio da caixa do roteiro: o /dd aviao quedas 32000 na origem (o "dd ir 0 0" antes dele). */
	static final int RAIO_DA_CAIXA_DO_ROTEIRO = 32000;
	/**
	 * O que o jogo mediu na caixa do roteiro com a chance do estudo (09/10/2026, o teste_m4t; a "Medido no jogo" do doc 12): as 14 sorteadas
	 * do ermo, por porte, e a H1 (sem lugar no jogo).
	 */
	static final Map<String, Integer> ERMO_DO_TESTE_M4T = new TreeMap<>(Map.of("teco_teco", 8, "bimotor", 2, "turboelice_regional", 2, "jato_regional", 1,
			"jato_medio", 1));
	static final List<String> H1_DO_TESTE_M4T = List.of("jato_regional");
	/**
	 * O que o roteiro m4a2-fg espera na caixa com a CHANCE_ERMO (o "28 SORTEADAS NA CAIXA" dele e do doc 12, "Medido", a junção): 27 no
	 * ermo e a H1. Mudou a chance ou o sorteio, mudam os três juntos.
	 */
	static final int ERMO_DO_ROTEIRO = 27;
	static final int SORTEADAS_DO_ROTEIRO = 28;

	/**
	 * O sal dos vulcões do mundo da 'semente', pela conta do jogo (o 1.20.1: o RandomState e o Noises.instantiate): o algoritmo do
	 * noise_settings devilsden_terra:ermo (o Xoroshiro: sem o legacy_random_source), o fromHashOf do nome do ruído devilsden_terra:vulcao
	 * (o SalDosVulcoes.RUIDO), o NormalNoise com os parâmetros do vulcao.json (normalNoise) e as três amostras do Vulcoes.salDoRuido (a
	 * conta do SalDosVulcoes). Os dois JSON são lidos do mod Terra: o que mudar lá muda aqui.
	 */
	static long salDoJogo(long semente) throws IOException {
		Path worldgen = Path.of("../terra/src/main/resources/data/devilsden_terra/worldgen");
		JsonObject terreno = JsonParser.parseString(Files.readString(worldgen.resolve("noise_settings/ermo.json"), StandardCharsets.UTF_8)).getAsJsonObject();
		JsonObject ruido = JsonParser.parseString(Files.readString(worldgen.resolve("noise/vulcao.json"), StandardCharsets.UTF_8)).getAsJsonObject();
		WorldgenRandom.Algorithm algoritmo = terreno.get("legacy_random_source").getAsBoolean() ? WorldgenRandom.Algorithm.LEGACY
				: WorldgenRandom.Algorithm.XOROSHIRO;
		JsonArray a = ruido.getAsJsonArray("amplitudes");
		double[] amplitudes = new double[a.size()];
		for (int i = 0; i < amplitudes.length; i++) {
			amplitudes[i] = a.get(i).getAsDouble();
		}
		RandomSource gerador = algoritmo.newInstance(semente).forkPositional().fromHashOf(new ResourceLocation("devilsden_terra", "vulcao"));
		return Vulcoes.salDoRuido(normalNoise(gerador, ruido.get("firstOctave").getAsInt(), amplitudes));
	}

	/** O fator da entrada da segunda amostra do NormalNoise do 1.20.1 (o INPUT_FACTOR dele). */
	static final double ENTRADA_DO_NORMAL_NOISE = 1.0181268882175227;

	/**
	 * O NormalNoise.create do 1.20.1, pelos PerlinNoise do jogo: dois PerlinNoise.create do mesmo gerador, a segunda amostra com a entrada
	 * vezes ENTRADA_DO_NORMAL_NOISE, e a soma vezes 1/6 sobre o desvio esperado, 0,1 × (1 + 1 / (k − j + 1)), j e k a primeira e a última
	 * oitava de amplitude não nula, como no construtor dele. Refeito aqui porque o NormalNoise.NoiseParameters pede o Bootstrap do jogo (os
	 * registros), que os testes não têm. A prova de que a conta é a do jogo: o aCaixaDoRoteiroPelaSementeDoJogo (o vulcão e as sorteadas
	 * que o jogo mediu).
	 */
	static Vulcoes.Ruido normalNoise(RandomSource gerador, int primeiraOitava, double[] amplitudes) {
		PerlinNoise primeiro = PerlinNoise.create(gerador, primeiraOitava, new DoubleArrayList(amplitudes));
		PerlinNoise segundo = PerlinNoise.create(gerador, primeiraOitava, new DoubleArrayList(amplitudes));
		int menor = Integer.MAX_VALUE;
		int maior = Integer.MIN_VALUE;
		for (int i = 0; i < amplitudes.length; i++) {
			if (amplitudes[i] != 0.0) {
				menor = Math.min(menor, i);
				maior = Math.max(maior, i);
			}
		}
		double fator = 0.16666666666666666 / (0.1 * (1.0 + 1.0 / (maior - menor + 1)));
		return (x, y, z) -> (primeiro.getValue(x, y, z) + segundo.getValue(x * ENTRADA_DO_NORMAL_NOISE, y * ENTRADA_DO_NORMAL_NOISE,
				z * ENTRADA_DO_NORMAL_NOISE)) * fator;
	}

	/** O mundo de uma semente pelas contas do jogo (as do Rodovias.de: o SalDosPovoados e os centrosDosVulcoes), no chão de relevo. */
	private record MundoDaSemente(long sal, Povoados povoados, QuedasDoMundo quedas, AtomicLong medidas, AtomicLong dasPistas) {
	}

	static MundoDaSemente mundoDaSemente(long semente) throws IOException {
		long sal = salDoJogo(semente);
		Povoados p = povoados(sal);
		Ferrovias.Vulcoes v = (x0, z0, x1, z1) -> Rodovias.centrosDosVulcoes(sal, x0, z0, x1, z1);
		Ferrovias f = new Ferrovias(p, QuedasDoMundoTest::chao, v);
		Aeroportos a = new Aeroportos(p, f, v);
		AtomicLong medidas = new AtomicLong();
		AtomicLong dasPistas = new AtomicLong();
		Greide g = new Greide((x, z) -> {
			medidas.incrementAndGet();
			return chao(x, z);
		});
		Pistas pi = new Pistas(p, f, a, v, (x, z) -> {
			dasPistas.incrementAndGet();
			return chao(x, z);
		});
		return new MundoDaSemente(sal, p, new QuedasDoMundo(p, f, a, v, g, new Desgaste(p), pi), medidas, dasPistas);
	}

	/** As sorteadas do ermo da caixa com o dado da célula abaixo de 'chance' (as que a chance de antes sorteava), por porte. */
	static Map<String, Integer> doErmoAbaixoDe(MundoDaSemente w, List<QuedasDoMundo.Sorteada> caixa, double chance) {
		Map<String, Integer> portes = new TreeMap<>();
		for (QuedasDoMundo.Sorteada so : caixa) {
			if (so.onde() == Onde.ERMO && dadoDaCelula(w.povoados(), Math.floorDiv(so.x(), QuedasDoMundo.CELULA_ERMO),
					Math.floorDiv(so.z(), QuedasDoMundo.CELULA_ERMO)) < chance) {
				portes.merge(so.porte(), 1, Integer::sum);
			}
		}
		return portes;
	}

	/** Os portes das H1 sorteadas da caixa, em ordem. */
	static List<String> h1DaCaixa(List<QuedasDoMundo.Sorteada> caixa) {
		return caixa.stream().filter(so -> so.onde() == Onde.APROXIMACAO).map(QuedasDoMundo.Sorteada::porte).sorted().toList();
	}

	/** "CAUDA jato_medio": o tipo e o porte da sorteada do ermo da célula do ponto (x, z) da caixa ("nada": nenhuma). */
	static String daCelulaDoPonto(List<QuedasDoMundo.Sorteada> caixa, int x, int z) {
		int cx = Math.floorDiv(x, QuedasDoMundo.CELULA_ERMO);
		int cz = Math.floorDiv(z, QuedasDoMundo.CELULA_ERMO);
		for (QuedasDoMundo.Sorteada so : caixa) {
			if (so.onde() == Onde.ERMO && Math.floorDiv(so.x(), QuedasDoMundo.CELULA_ERMO) == cx && Math.floorDiv(so.z(), QuedasDoMundo.CELULA_ERMO) == cz) {
				return so.tipo() + " " + so.porte();
			}
		}
		return "nada";
	}

	/**
	 * A CAIXA DO ROTEIRO PELA SEMENTE DO JOGO (10/10/2026, a revisão da junção das quantidades do dono com os retoques: o 28 do roteiro
	 * m4a2-fg vinha de uma conta à mão, fora do repositório). O /dd aviao quedas 32000 na origem do mundo da semente 20261003 (o do
	 * teste_m4t, do teste_m4u e do teste_m4v), pelo sal que o jogo tira dessa semente (salDoJogo) e as contas de sempre, no chão de
	 * relevo. O SORTEIO (a H1 de cada aeroporto e a H2 de cada célula com o meio na caixa) não depende do chão, e o jogo o mediu: a
	 * caldeira do vulcão desta semente em (-967, 934) (03/10/2026, a lição semente-no-terreno-vem-de-um-ruido); no teste_m4t (09/10/2026,
	 * a chance do estudo), 14 sorteadas no ermo (o teco-teco 8, o bimotor 2, o turbo-hélice 2, o jato regional 1 e o médio 1) e a H1 (o
	 * jato regional); no teste_m4u, a cauda de pé do jato regional em (-22.972, 2.322) e a do jato médio em (1.620, -1.620). Conferido
	 * isso pelo dado das células (abaixo de 13%), o que o roteiro espera com a CHANCE_ERMO: 27 sorteadas no ermo e a H1, 28 na caixa. As
	 * achadas e o custo dependem do chão (impressos: na conta do relevo e no jogo). A prova: a semente seguinte não dá a caixa do jogo.
	 */
	@Test
	void aCaixaDoRoteiroPelaSementeDoJogo() throws IOException {
		int r = RAIO_DA_CAIXA_DO_ROTEIRO;
		MundoDaSemente w = mundoDaSemente(SEMENTE_DO_ROTEIRO);
		Vulcoes.Centro vulcao = Vulcoes.centro(w.sal(), -967, 934);
		assertEquals("-967, 934", vulcao.x() + ", " + vulcao.z(), "o vulcão da semente " + SEMENTE_DO_ROTEIRO + " (a caldeira medida no jogo)");
		long t0 = System.nanoTime();
		List<QuedasDoMundo.Sorteada> caixa = w.quedas().sorteadasNaCaixa(-r, -r, r, r);
		double segundos = (System.nanoTime() - t0) / 1e9;
		long dasQuedas = w.medidas().get();
		long dasPistas = w.dasPistas().get();
		// o que o jogo mediu (a chance do estudo): a prova de que a conta do sal e do sorteio é a do jogo
		Map<String, Integer> doEstudo = doErmoAbaixoDe(w, caixa, CHANCE_DO_ESTUDO);
		assertEquals(ERMO_DO_TESTE_M4T, doEstudo, "as sorteadas do ermo com a chance do estudo (o jogo, o teste_m4t)");
		assertEquals(H1_DO_TESTE_M4T, h1DaCaixa(caixa), "a H1 da caixa (o jogo, o teste_m4t)");
		assertEquals("CAUDA jato_regional", daCelulaDoPonto(caixa, -22972, 2322), "a cauda de pé das fotos do teste_m4u em (-22.972, 2.322)");
		assertEquals("CAUDA jato_medio", daCelulaDoPonto(caixa, 1620, -1620), "a cauda de pé das fotos do teste_m4u em (1.620, -1.620)");
		// o que o roteiro espera (a CHANCE_ERMO)
		Map<String, Integer> portes = new TreeMap<>();
		Map<String, Integer> tipos = new TreeMap<>();
		List<String> semLugar = new ArrayList<>();
		int ermo = 0;
		int achadasNoErmo = 0;
		int jatos = 0;
		for (QuedasDoMundo.Sorteada so : caixa) {
			if (so.onde() != Onde.ERMO) {
				continue;
			}
			ermo++;
			achadasNoErmo += so.achada() ? 1 : 0;
			jatos += so.porte().startsWith("jato") ? 1 : 0;
			portes.merge(so.porte(), 1, Integer::sum);
			tipos.merge(so.tipo().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			if (!so.achada()) {
				semLugar.add(String.format(Locale.ROOT, "%s %s da célula (%d, %d)", so.tipo(), so.porte(), Math.floorDiv(so.x(), QuedasDoMundo.CELULA_ERMO),
						Math.floorDiv(so.z(), QuedasDoMundo.CELULA_ERMO)));
			}
		}
		long achadasH1 = caixa.stream().filter(so -> so.onde() == Onde.APROXIMACAO && so.achada()).count();
		// o "corte" (o corteNasCelulas de cada achada)
		long antes = w.medidas().get();
		for (QuedasDoMundo.Sorteada so : caixa) {
			if (so.achada()) {
				w.quedas().corteNasCelulas(so.queda());
			}
		}
		long doCorte = w.medidas().get() - antes;
		System.out.printf(Locale.ROOT, "[medida] a caixa do roteiro (o /dd aviao quedas %d na origem do mundo da semente %d, o sal %d; a caldeira em (%d, %d)): "
				+ "com a chance do estudo, no ermo %s (o jogo, o teste_m4t: %s) e a H1 %s; com a chance %.0f%%, %d sorteadas (%d no ermo: %s; %s; %d jatos; "
				+ "e a H1), %d achadas no ermo na conta do relevo (sem lugar: %s) e %d H1; %d medidas das quedas e %d dos sítios das pistas (%.0f s no jogo, "
				+ "a ~2 ms cada) e, com o \"corte\", mais %d (%.0f s); a conta, %.2f s%n", r, SEMENTE_DO_ROTEIRO, w.sal(), vulcao.x(), vulcao.z(), doEstudo,
				ERMO_DO_TESTE_M4T, h1DaCaixa(caixa), 100 * QuedasDoMundo.CHANCE_ERMO, caixa.size(), ermo, portes, tipos, jatos, achadasNoErmo, semLugar, achadasH1,
				dasQuedas, dasPistas, (dasQuedas + dasPistas) * 0.002, doCorte, doCorte * 0.002, segundos);
		assertEquals(ERMO_DO_ROTEIRO, ermo, "as sorteadas do ermo da caixa do roteiro (o roteiro m4a2-fg e o doc 12 dizem " + ERMO_DO_ROTEIRO + ")");
		assertEquals(SORTEADAS_DO_ROTEIRO, caixa.size(), "as sorteadas da caixa do roteiro (o roteiro m4a2-fg e o doc 12 dizem " + SORTEADAS_DO_ROTEIRO + ")");
		// a prova: a semente seguinte não dá a caixa do jogo (nem o vulcão, nem as sorteadas da chance do estudo)
		MundoDaSemente outra = mundoDaSemente(SEMENTE_DO_ROTEIRO + 1);
		Vulcoes.Centro outroVulcao = Vulcoes.centro(outra.sal(), -967, 934);
		List<QuedasDoMundo.Sorteada> outraCaixa = outra.quedas().sorteadasNaCaixa(-r, -r, r, r);
		assertFalse(outroVulcao.x() == -967 && outroVulcao.z() == 934, "o vulcão da semente seguinte no lugar do jogo");
		assertFalse(doErmoAbaixoDe(outra, outraCaixa, CHANCE_DO_ESTUDO).equals(ERMO_DO_TESTE_M4T) && h1DaCaixa(outraCaixa).equals(H1_DO_TESTE_M4T),
				"a semente seguinte deu a caixa do jogo");
	}

	/**
	 * O DEGRAU DO CAMINHO (a regra dos assentos: cada nó conferido assim que é medido, com os vizinhos já medidos): numa grade de 3 × 3 com
	 * só o nó do meio perto do núcleo, o degrau de DEGRAU_DO_CAMINHO + 1 em cada um dos quatro vizinhos reprova, medido o meio por último
	 * ou o vizinho por último; o degrau de DEGRAU_DO_CAMINHO, não; o par com um nó no assento e o outro fora conta (desde a revisão de
	 * 09/10/2026), o par com os dois no assento não; dois nós longe do núcleo, não; o vizinho ainda não medido, não.
	 */
	@Test
	void oDegrauDoCaminhoEConferidoNosQuatroLados() {
		boolean[] perto = new boolean[9];
		perto[4] = true;
		boolean[] semAssento = new boolean[9];
		int d = QuedasDoMundo.DEGRAU_DO_CAMINHO;
		for (int v : new int[] {1, 3, 5, 7}) {
			int[] medidos = new int[9];
			java.util.Arrays.fill(medidos, 64);
			medidos[v] = 64 + d + 1;
			assertTrue(QuedasDoMundo.degrauComOsVizinhos(medidos, perto, semAssento, 3, 3, 4), "o degrau no vizinho " + v + ", o meio por último");
			assertTrue(QuedasDoMundo.degrauComOsVizinhos(medidos, perto, semAssento, 3, 3, v), "o degrau no vizinho " + v + ", o vizinho por último");
			medidos[v] = 64 + d;
			assertFalse(QuedasDoMundo.degrauComOsVizinhos(medidos, perto, semAssento, 3, 3, 4), "o degrau do limite no vizinho " + v);
			medidos[v] = 64 + d + 1;
			boolean[] noAssento = new boolean[9];
			noAssento[v] = true;
			// ⛑ 09/10/2026, a revisão: o par de um nó do assento com um de fora conta (o suavizado entre os dois é caminho); os dois no
			// assento, não (o assento é plano)
			assertTrue(QuedasDoMundo.degrauComOsVizinhos(medidos, perto, noAssento, 3, 3, 4), "o vizinho " + v + " no assento e o meio fora");
			noAssento[4] = true;
			assertFalse(QuedasDoMundo.degrauComOsVizinhos(medidos, perto, noAssento, 3, 3, 4), "o vizinho " + v + " e o meio no assento");
			medidos[v] = Integer.MIN_VALUE;
			assertFalse(QuedasDoMundo.degrauComOsVizinhos(medidos, perto, semAssento, 3, 3, 4), "o vizinho " + v + " sem medida");
		}
		int[] longe = new int[9];
		java.util.Arrays.fill(longe, 64);
		longe[0] = 64 + d + 1;
		assertFalse(QuedasDoMundo.degrauComOsVizinhos(longe, perto, semAssento, 3, 3, 0), "o degrau entre dois nós longe do núcleo");
		assertFalse(QuedasDoMundo.degrauComOsVizinhos(longe, perto, semAssento, 3, 3, 1), "o degrau entre dois nós longe do núcleo");
	}

	// ============================================================================================== a ordem dos chunks

	/** O que a conta diz de cada coluna dos chunks: a semente das quedas que encostam, a superfície, o alvo e a marca. */
	static List<String> colunas(QuedasDoMundo qm, List<int[]> chunks) {
		List<String> s = new ArrayList<>();
		for (int[] ch : chunks) {
			List<Queda> perto = qm.perto(ch[0], ch[1], ch[0] + 15, ch[1] + 15, 0);
			List<Long> sementes = new ArrayList<>();
			for (Queda q : perto) {
				sementes.add(q.semente());
			}
			Collections.sort(sementes);
			StringBuilder t = new StringBuilder(ch[0] + "," + ch[1] + ":" + sementes);
			for (Queda q : perto) {
				for (int x = ch[0]; x <= ch[0] + 15; x++) {
					for (int z = ch[1]; z <= ch[1] + 15; z++) {
						if (q.noChao(x, z)) {
							t.append(';').append(q.alvo(x, z, chao(x, z) + 5)).append('/').append(q.marca(x, z));
						}
					}
				}
			}
			s.add(t.toString());
		}
		return s;
	}

	@Test
	void aOrdemDosChunksNaoMudaNada() {
		Mundo w = MUNDOS.get(0);
		List<int[]> chunks = new ArrayList<>();
		int k = 0;
		for (Queda q : w.todas()) {
			if (k++ >= 6) {
				break;
			}
			int[] c = q.caixa();
			for (int x = Math.floorDiv(c[0], 16) * 16; x <= c[2]; x += 16) {
				for (int z = Math.floorDiv(c[1], 16) * 16; z <= c[3]; z += 16) {
					chunks.add(new int[] {x, z});
				}
			}
		}
		assertTrue(chunks.size() > 100, "poucos chunks: " + chunks.size());
		List<String> emOrdem = colunas(w.quedas(), chunks);
		// outra instância, do mesmo mundo, com os chunks embaralhados
		Povoados p = povoados(w.sal());
		Ferrovias.Vulcoes v = vulcoes(w.sal());
		Ferrovias f = new Ferrovias(p, QuedasDoMundoTest::chao, v);
		QuedasDoMundo outra = new QuedasDoMundo(p, f, new Aeroportos(p, f, v), v, new Greide(QuedasDoMundoTest::chao), new Desgaste(p));
		List<Integer> ordem = new ArrayList<>();
		for (int i = 0; i < chunks.size(); i++) {
			ordem.add(i);
		}
		Collections.shuffle(ordem, new Random(5));
		List<int[]> embaralhados = new ArrayList<>();
		for (int i : ordem) {
			embaralhados.add(chunks.get(i));
		}
		List<String> fora = colunas(outra, embaralhados);
		int iguais = 0;
		for (int i = 0; i < ordem.size(); i++) {
			assertEquals(emOrdem.get(ordem.get(i)), fora.get(i), "o chunk " + chunks.get(ordem.get(i))[0] + ", " + chunks.get(ordem.get(i))[1]);
			iguais++;
		}
		System.out.printf(Locale.ROOT, "[medida] a ordem dos chunks: %d chunks iguais (6 quedas do mundo %d)%n", iguais, w.sal());
		// a prova: o mundo 22 nos mesmos chunks dá outra coisa
		List<String> outroMundo = colunas(MUNDOS.get(1).quedas(), chunks);
		assertFalse(outroMundo.equals(emOrdem));
	}

	// ============================================================================================== as contagens e o custo

	@Test
	void asContagensPorMundoEOCusto() {
		double km2 = LADO / 1000.0 * LADO / 1000.0;
		int h1 = 0;
		int h2 = 0;
		int aeroportos = 0;
		double segundos = 0;
		for (Mundo w : MUNDOS) {
			Map<String, Integer> tipos = new TreeMap<>();
			Map<String, Integer> portes = new TreeMap<>();
			int fogos = 0;
			for (Queda q : w.todas()) {
				tipos.merge(q.onde() + "_" + q.tipo(), 1, Integer::sum);
				portes.merge(q.porte(), 1, Integer::sum);
				fogos += q.raioDoFogo() > 0 ? 1 : 0;
				if (q.onde() == Onde.APROXIMACAO) {
					h1++;
				} else {
					h2++;
				}
			}
			aeroportos += w.sitios().size();
			segundos += w.segundos();
			System.out.printf(Locale.ROOT, "[medida] mundo %d (%.0f km²): %s; os portes %s; %d com fogo; %d medidas do chão cru das quedas e %d dos sítios das "
					+ "pistas de terra que elas pediram%n", w.sal(), km2, tipos, portes, fogos, w.medidas(), w.medidasDasPistas());
		}
		System.out.printf(Locale.ROOT, "[medida] nos %d mundos: %d quedas na aproximação (%d aeroportos: %.1f%%), %d no ermo (1 a cada %.0f km²); "
				+ "a conta de todas as quedas, %.2f s por mundo%n", MUNDOS.size(), h1, aeroportos, 100.0 * h1 / aeroportos, h2, km2 * MUNDOS.size() / Math.max(1, h2),
				segundos / MUNDOS.size());
		assertTrue(h2 > 0 && h1 > 0, "sem quedas: " + h1 + " / " + h2);
		// o custo da conta, no mundo vazio (o chão de mentira é de graça): por queda sorteada
		assertTrue(msPorQuedaDoErmo < 50, "a conta do ermo: " + msPorQuedaDoErmo + " ms por queda");
		// e as medidas do chão cru por queda achada (~2 ms cada no jogo)
		for (Mundo w : MUNDOS) {
			assertTrue(w.medidas() < 1500L * Math.max(1, w.todas().size()) + 4000, "as medidas do chão cru: " + w.medidas());
		}
	}

	/** O dado do "tem" da célula (cx, cz) do ermo: a mesma conta do QuedasDoMundo (o sal da célula, o canal C_TEM, o dado dos povoados). */
	static double dadoDaCelula(Povoados p, int cx, int cz) {
		return p.dado(Povoados.mistura(QuedasDoMundo.SAL_ERMO ^ cx * 0x632BE59BD9B4E019L ^ cz * 0x9E3779B97F4A7C15L), 0, QuedasDoMundo.C_TEM);
	}

	/**
	 * As chances do ermo de antes da decisão do dono (09/10/2026), para as provas: a do estudo (13%) e a do dobro (26%: o "Mais comuns"
	 * aplicado primeiro, antes da resposta do dono à trava de coerência).
	 */
	static final double CHANCE_DO_ESTUDO = 0.13;
	static final double CHANCE_DO_DOBRO = 0.26;
	/** A faixa da decisão do dono (os km² por queda ACHADA no ermo, nos três mundos de relevo): ~170, de 145 a 200. */
	static final double KM2_POR_ACHADA_MIN = 145;
	static final double KM2_POR_ACHADA_MAX = 200;

	static boolean naFaixaDoDono(double km2PorAchada) {
		return km2PorAchada >= KM2_POR_ACHADA_MIN && km2PorAchada <= KM2_POR_ACHADA_MAX;
	}

	/**
	 * UMA QUEDA A CADA ~170 KM² NO ERMO, NA MÉDIA (a decisão do dono, 09/10/2026, docs/design/01-capitulo-1-ambientacao.md, "As pistas de
	 * terra e as quedas vistas pelo dono": "Mais comuns" e, à trava de coerência, "~1 a cada 170 km²"; era o oDobroDasQuedasNoErmo, do
	 * dobro aplicado antes da resposta): nos três mundos de relevo (com os povoados, a ferrovia, os aeroportos e as pistas de terra), a
	 * célula é sorteada exatamente quando o dado dela fica abaixo da CHANCE_ERMO (a conta daqui é a do código), as sorteadas ficam a ±3σ
	 * dela, e a decisão presa num número que não segue a constante: de 145 a 200 km² por queda achada nestes mundos (~170; conferida antes
	 * das outras contas, para a prova pelo código de produção cair nela); as de antes (o dado abaixo de 13%, a chance do estudo, e de 26%,
	 * a do dobro) continuam sorteadas, a ±3σ de cada chance de antes. Impressos: as achadas por km², as de cada chance de antes e o que o
	 * jogo deve mostrar por 4.096 km² (a caixa do /dd aviao quedas 32000). As provas: as sorteadas de antes, contra a chance de agora,
	 * reprovam, e a densidade delas (~550 e ~270 km²) sai da faixa.
	 */
	@Test
	void umaQuedaACada170Km2NoErmo() {
		double[] chancesDeAntes = {CHANCE_DO_ESTUDO, CHANCE_DO_DOBRO};
		int celulas = 0;
		int sorteadas = 0;
		int achadas = 0;
		int[] deAntes = new int[chancesDeAntes.length];
		int[] achadasDeAntes = new int[chancesDeAntes.length];
		Map<String, int[]> porPorte = new TreeMap<>();
		for (Mundo w : MUNDOS) {
			for (int cx = 0; cx < LADO / QuedasDoMundo.CELULA_ERMO; cx++) {
				for (int cz = 0; cz < LADO / QuedasDoMundo.CELULA_ERMO; cz++) {
					celulas++;
					double dado = dadoDaCelula(w.povoados(), cx, cz);
					QuedasDoMundo.Sorteada so = w.quedas().sorteadaDoErmo(cx, cz);
					assertEquals(dado < QuedasDoMundo.CHANCE_ERMO, so != null, "a célula (" + cx + ", " + cz + ") do mundo " + w.sal() + ", o dado " + dado);
					if (so == null) {
						continue;
					}
					sorteadas++;
					achadas += so.achada() ? 1 : 0;
					int[] n = porPorte.computeIfAbsent(so.porte(), k -> new int[2]);
					n[0]++;
					n[1] += so.achada() ? 1 : 0;
					for (int i = 0; i < chancesDeAntes.length; i++) {
						if (dado < chancesDeAntes[i]) {
							deAntes[i]++;
							achadasDeAntes[i] += so.achada() ? 1 : 0;
						}
					}
				}
			}
		}
		double km2 = celulas * (QuedasDoMundo.CELULA_ERMO / 1000.0) * (QuedasDoMundo.CELULA_ERMO / 1000.0);
		double celulasPorCaixa = 4096.0 / ((QuedasDoMundo.CELULA_ERMO / 1000.0) * (QuedasDoMundo.CELULA_ERMO / 1000.0));
		double achaLugar = (double) achadas / Math.max(1, sorteadas);
		StringBuilder portes = new StringBuilder();
		for (Map.Entry<String, int[]> e : porPorte.entrySet()) {
			portes.append(String.format(Locale.ROOT, "%s %d/%d; ", e.getKey(), e.getValue()[1], e.getValue()[0]));
		}
		StringBuilder antes = new StringBuilder();
		for (int i = 0; i < chancesDeAntes.length; i++) {
			antes.append(String.format(Locale.ROOT, "o dado abaixo de %.0f%%: %d sorteadas, %d achadas (1 a cada %.0f km²); ", 100 * chancesDeAntes[i], deAntes[i],
					achadasDeAntes[i], km2 / Math.max(1, achadasDeAntes[i])));
		}
		System.out.printf(Locale.ROOT, "[medida] uma queda a cada ~170 km² no ermo (os %d mundos de relevo, %d células, %.0f km²): %d sorteadas (%.1f%%; a chance %.0f%%), "
				+ "%d achadas (%.1f%%; 1 a cada %.1f km²); as de antes: %spor porte, as achadas de cada sorteada: %s%n", MUNDOS.size(), celulas, km2, sorteadas,
				100.0 * sorteadas / celulas, 100 * QuedasDoMundo.CHANCE_ERMO, achadas, 100 * achaLugar, km2 / Math.max(1, achadas), antes, portes);
		System.out.printf(Locale.ROOT, "[medida] o que o jogo deve mostrar por 4.096 km² (a caixa do /dd aviao quedas 32000: %.1f células do ermo): %.1f sorteadas "
				+ "no ermo (a chance) e ~%.1f achadas (a fração destes mundos, %.1f%%); nestes mundos, %.1f achadas por 4.096 km²%n", celulasPorCaixa,
				celulasPorCaixa * QuedasDoMundo.CHANCE_ERMO, celulasPorCaixa * QuedasDoMundo.CHANCE_ERMO * achaLugar, 100 * achaLugar, achadas * 4096 / km2);
		assertTrue(dentroDe3Sigma(sorteadas, celulas, QuedasDoMundo.CHANCE_ERMO), "as sorteadas do ermo nos mundos: " + sorteadas + " de " + celulas);
		// a decisão do dono presa num número (as contas acima seguem a constante; esta não): ~1 achada a cada ~170 km² na média (13% dava
		// ~550 e 26%, ~270)
		double km2PorAchada = km2 / Math.max(1, achadas);
		assertTrue(naFaixaDoDono(km2PorAchada), "1 achada a cada " + km2PorAchada + " km² (a faixa do dono, de " + KM2_POR_ACHADA_MIN + " a "
				+ KM2_POR_ACHADA_MAX + ")");
		assertTrue(achadas >= 0.85 * sorteadas, "as achadas do ermo nos mundos: " + achadas + " de " + sorteadas);
		for (int i = 0; i < chancesDeAntes.length; i++) {
			assertTrue(dentroDe3Sigma(deAntes[i], celulas, chancesDeAntes[i]), "as de antes (" + chancesDeAntes[i] + "): " + deAntes[i] + " de " + celulas);
			// as provas: as sorteadas de antes contra a chance de agora reprovam, e a densidade delas sai da faixa
			assertFalse(dentroDe3Sigma(deAntes[i], celulas, QuedasDoMundo.CHANCE_ERMO), "as de antes (" + chancesDeAntes[i] + ") passariam pela chance de agora: "
					+ deAntes[i]);
			double km2PorAchadaDeAntes = km2 / Math.max(1, achadasDeAntes[i]);
			assertFalse(naFaixaDoDono(km2PorAchadaDeAntes), "as de antes (" + chancesDeAntes[i] + ") passariam: 1 a cada " + km2PorAchadaDeAntes + " km²");
		}
	}
}
