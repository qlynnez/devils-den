package com.devilsden.atmosfera.vento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.devilsden.atmosfera.vento.CatalogoDoVento.Rajada;
import com.devilsden.nucleo.som.AtenuacaoDoJogo;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * As rajadas: Poisson de verdade (o intervalo exponencial, nunca fixo), nenhuma das 12 últimas e, desde a revisão independente de
 * 21/11/2026, o MESMO nível com e sem o Sound Physics Remastered (a lei dele sobe até 6 dB a rajada com posição).
 */
class RajadasTest {
	/** As distâncias em que a rajada toca: de 2 (a abertura colada) a 26 blocos (a abertura a 20 e 6 para fora), em passos de 0,5. */
	static final double PERTO = 2.0;
	static final double LONGE = 26.0;

	@AfterEach
	void semOSoundPhysics() {
		AtenuacaoDoJogo.usarSoundPhysics(false, 1.0);
	}
	@Test
	void oIntervaloEPoisson() {
		for (double taxa : new double[] {1.5, 3.0, 5.0, 18.0}) {
			Rajadas r = new Rajadas(new Random((long) (taxa * 1000)));
			int n = 20_000;
			double soma = 0;
			double soma2 = 0;
			for (int i = 0; i < n; i++) {
				double x = r.intervalo(taxa);
				assertTrue(x > 0, "um intervalo zero ou negativo");
				soma += x;
				soma2 += x * x;
			}
			double media = soma / n;
			double desvio = Math.sqrt(soma2 / n - media * media);
			double esperado = 1200.0 / taxa;
			assertEquals(esperado, media, 0.05 * esperado, "a média do intervalo com " + taxa + " por minuto");
			double cv = desvio / media;
			System.out.printf(java.util.Locale.ROOT, "[medida] %.1f por minuto: a média %.1f tiques (esperado %.1f), o CV %.3f%n", taxa, media, esperado, cv);
			assertTrue(cv >= 0.9 && cv <= 1.1, "o coeficiente de variação " + cv + " (Poisson: 1) com " + taxa + " por minuto");
		}
	}

	@Test
	void aTaxaPelaForcaAAlturaEATempestade() {
		assertEquals(Rajadas.CALMO, Rajadas.porMinuto("calmo", 0, 0), 1e-9);
		assertEquals(Rajadas.MEDIO, Rajadas.porMinuto("medio", 0, 0), 1e-9);
		assertEquals(Rajadas.AGITADO, Rajadas.porMinuto("agitado", 0, 0), 1e-9);
		assertEquals(Rajadas.MEDIO * 1.5, Rajadas.porMinuto("medio", 1, 0), 1e-9);
		assertEquals(Rajadas.MEDIO + Rajadas.NA_TEMPESTADE, Rajadas.porMinuto("medio", 0, 1), 1e-9);
		assertEquals(Rajadas.MEDIO, Rajadas.porMinuto(null, 0, 0), 1e-9);
	}

	@Test
	void nenhumaDas12UltimasEAs36Aparecem() {
		CatalogoDoVento c = CatalogoDoVentoTest.catalogo();
		for (int caso = 0; caso < 3; caso++) {
			boolean areia = caso == 1;
			boolean deserto = caso == 2;
			Rajadas r = new Rajadas(new Random(99 + caso));
			List<String> saiu = new ArrayList<>();
			Map<String, Integer> vezes = new HashMap<>();
			for (int i = 0; i < 6_000; i++) {
				Rajada x = r.sortear(c.rajadas(), k -> Rajadas.pesoDoTipo(k.tipo(), areia, deserto));
				int de = Math.max(0, saiu.size() - Rajadas.SEM_AS_ULTIMAS);
				assertFalse(saiu.subList(de, saiu.size()).contains(x.id()), "voltou uma das 12 últimas no sorteio " + i);
				saiu.add(x.id());
				vezes.merge(x.id(), 1, Integer::sum);
			}
			assertEquals(36, vezes.size(), "as 36 aparecem (caso " + caso + "): " + vezes);
		}
	}

	@Test
	void naTempestadeDeAreiaMaisAreia() {
		CatalogoDoVento c = CatalogoDoVentoTest.catalogo();
		int comAreiaNormal = contarAreia(c, false, false);
		int comAreiaNaTempestade = contarAreia(c, true, false);
		assertTrue(comAreiaNaTempestade > comAreiaNormal * 1.5, "a com areia: " + comAreiaNormal + " no normal, " + comAreiaNaTempestade
				+ " na tempestade de areia");
	}

	@Test
	void oAlcanceEODoSoundsJson() {
		JsonObject sons = CatalogoDoVentoTest.json("/assets/devilsden_atmosfera/sounds.json");
		int vistas = 0;
		for (String evento : sons.keySet()) {
			if (!evento.startsWith("vento.rajada")) {
				continue;
			}
			for (JsonElement el : sons.getAsJsonObject(evento).getAsJsonArray("sounds")) {
				assertEquals(Rajadas.ALCANCE, el.getAsJsonObject().get("attenuation_distance").getAsDouble(), 0.0, evento);
				vistas++;
			}
		}
		assertTrue(vistas >= 72, "as 36 rajadas e a família: " + vistas);
	}

	@Test
	void semOSoundPhysicsOVolumeNaoMuda() {
		AtenuacaoDoJogo.usarSoundPhysics(false, 1.0);
		for (float v : new float[] {0.1F, 0.25F, 0.5F, 0.8F, 1.0F}) {
			for (double d = PERTO; d <= LONGE; d += 0.5) {
				assertEquals(v, Rajadas.volumeDaRajada(v, d), 1e-5, "o volume " + v + " a " + d + " blocos");
			}
		}
	}

	@Test
	void comOSoundPhysicsONivelFicaOMesmo() {
		double maiorSubida = 0;
		double maiorErro = 0;
		for (float v : new float[] {0.1F, 0.25F, 0.5F, 0.8F, 1.0F}) {
			for (double d = PERTO; d <= LONGE; d += 0.5) {
				double desenhado = v * (1.0 - d / Rajadas.ALCANCE);
				AtenuacaoDoJogo.usarSoundPhysics(true, 1.0);
				double semConta = v * AtenuacaoDoJogo.ganhoComSoundPhysics(d, Rajadas.ALCANCE, 1.0);
				double comConta = Rajadas.volumeDaRajada(v, d) * AtenuacaoDoJogo.ganhoComSoundPhysics(d, Rajadas.ALCANCE, 1.0);
				maiorSubida = Math.max(maiorSubida, 20.0 * Math.log10(semConta / desenhado));
				maiorErro = Math.max(maiorErro, Math.abs(20.0 * Math.log10(comConta / desenhado)));
				assertEquals(desenhado, comConta, 1e-5, "o nível com o mod e a conta, o volume " + v + " a " + d + " blocos");
				assertTrue(Rajadas.volumeDaRajada(v, d) <= v + 1e-6, "a conta nunca sobe o volume com o fator 1");
			}
		}
		System.out.printf(java.util.Locale.ROOT,
				"[medida] o Sound Physics (o fator 1), de %.0f a %.0f blocos: sem a conta, a rajada subia até %.2f dB; com a conta, %.4f dB%n",
				PERTO, LONGE, maiorSubida, maiorErro);
		assertTrue(maiorSubida > 4.0, "a lei do mod sobe a rajada até +6 dB (de 24 blocos em diante): " + maiorSubida);
		assertTrue(maiorErro < 0.01, "o nível com a conta: " + maiorErro + " dB");
	}

	@Test
	void comOFatorAltoOVolumeParaEmUm() {
		// o fator 1,5 (o alcance 32): o nível cheio até 16 blocos e, depois, o mod abaixa mais que o jogo puro; o volume que faltaria passa
		// de 1 e fica em 1 (o mais perto que dá); antes disso, o nível é o mesmo
		AtenuacaoDoJogo.usarSoundPhysics(true, 1.5);
		int iguais = 0;
		int presos = 0;
		for (float v : new float[] {0.25F, 0.5F, 1.0F}) {
			for (double d = PERTO; d <= LONGE; d += 0.5) {
				double desenhado = v * (1.0 - d / Rajadas.ALCANCE);
				double ganho = AtenuacaoDoJogo.ganhoComSoundPhysics(d, Rajadas.ALCANCE, 1.5);
				float tocado = Rajadas.volumeDaRajada(v, d);
				if (desenhado / ganho <= 1.0) {
					assertEquals(desenhado, tocado * ganho, 1e-5, "o volume " + v + " a " + d + " blocos");
					iguais++;
				} else {
					assertEquals(1.0F, tocado, 1e-6, "o volume preso em 1, " + v + " a " + d + " blocos");
					presos++;
				}
			}
		}
		assertTrue(iguais > 0 && presos > 0, "os dois casos: " + iguais + " iguais, " + presos + " presos");
	}

	private static int contarAreia(CatalogoDoVento c, boolean areia, boolean deserto) {
		Rajadas r = new Rajadas(new Random(5));
		int n = 0;
		for (int i = 0; i < 6_000; i++) {
			if (r.sortear(c.rajadas(), k -> Rajadas.pesoDoTipo(k.tipo(), areia, deserto)).tipo().equals("com_areia")) {
				n++;
			}
		}
		return n;
	}
}
