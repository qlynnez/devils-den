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
		// o nível que sai é o do núcleo (o nivelQueSai: o volume × o fator da distância, o PRODUTO cortado em 1 pelo AL_MAX_GAIN; a V6 mediu no
		// WAV, o 676f7e65): com o fator 1, o mod dobra o fator do jogo puro em toda distância, e o volume tocado é a metade do desenhado
		AtenuacaoDoJogo.usarSoundPhysics(true, 1.0);
		double maiorSubida = 0;
		double maiorErro = 0;
		for (float v : new float[] {0.1F, 0.25F, 0.5F, 0.8F, 1.0F}) {
			for (double d = PERTO; d <= LONGE; d += 0.5) {
				double desenhado = v * (1.0 - d / Rajadas.ALCANCE);
				float tocado = Rajadas.volumeDaRajada(v, d);
				double semConta = AtenuacaoDoJogo.nivelQueSai(v, d, Rajadas.ALCANCE);
				double comConta = AtenuacaoDoJogo.nivelQueSai(tocado, d, Rajadas.ALCANCE);
				maiorSubida = Math.max(maiorSubida, 20.0 * Math.log10(semConta / desenhado));
				maiorErro = Math.max(maiorErro, Math.abs(20.0 * Math.log10(comConta / desenhado)));
				assertEquals(desenhado, comConta, 1e-5, "o nível com o mod e a conta, o volume " + v + " a " + d + " blocos");
				assertEquals(v / 2.0, tocado, 1e-5, "com o fator 1, o volume tocado é a metade, o volume " + v + " a " + d + " blocos");
			}
		}
		System.out.printf(java.util.Locale.ROOT,
				"[medida] o Sound Physics (o fator 1), de %.0f a %.0f blocos: sem a conta, a rajada subia até %.2f dB; com a conta, %.4f dB%n",
				PERTO, LONGE, maiorSubida, maiorErro);
		assertEquals(6.02, maiorSubida, 0.01, "a lei do mod dobra o fator do jogo puro (+6,02 dB, onde o produto não passa de 1)");
		assertTrue(maiorErro < 0.01, "o nível com a conta: " + maiorErro + " dB");
	}

	/**
	 * O resto da conta do núcleo de ANTES do 676f7e65 (o fator da distância cortado em 1 antes do volume): onde o fator do mod passa de 1
	 * (a rajada a menos de 24 blocos), o volume tocado não descia o bastante, e o nível que sai ficava alto: 20·log10(2·(1 − d/48)). Com a
	 * conta de agora, 0 dB em toda distância.
	 */
	@Test
	void oRestoDaTravaDeAntes() {
		// cada bloco de 2 a 26 (a reverificação de 21/11/2026, os N42 a N45: "de 2 a 23 blocos"); o resto de antes é 20·log10(2·(1 − d/48))
		// onde o fator do mod passa de 1 (até 24 blocos) e 0 depois; o de agora, 0 em todo bloco
		AtenuacaoDoJogo.usarSoundPhysics(true, 1.0);
		StringBuilder medida = new StringBuilder("[medida] o resto da trava de antes (o volume 0,5):");
		double maiorAgora = 0;
		for (int d = 2; d <= 26; d++) {
			double v = 0.5;
			double desenhado = v * (1.0 - d / Rajadas.ALCANCE);
			double fator = AtenuacaoDoJogo.ganhoComSoundPhysics(d, Rajadas.ALCANCE, 1.0);
			double volumeAntes = Math.min(1.0, desenhado / Math.min(1.0, fator));
			double dBAntes = 20.0 * Math.log10(Math.min(1.0, volumeAntes * fator) / desenhado);
			double dBAgora = 20.0 * Math.log10(AtenuacaoDoJogo.nivelQueSai(Rajadas.volumeDaRajada((float) v, d), d, Rajadas.ALCANCE) / desenhado);
			double esperado = d < 24 ? 20.0 * Math.log10(2.0 * (1.0 - d / Rajadas.ALCANCE)) : 0.0;
			medida.append(String.format(java.util.Locale.ROOT, " %d:+%.2f", d, dBAntes));
			maiorAgora = Math.max(maiorAgora, Math.abs(dBAgora));
			assertEquals(esperado, dBAntes, 0.001, "o resto de antes a " + d + " blocos");
			assertEquals(0.0, dBAgora, 0.001, "o resto de agora a " + d + " blocos");
		}
		medida.append(String.format(java.util.Locale.ROOT, " dB; agora, o maior %.4f dB", maiorAgora));
		System.out.println(medida);
		assertEquals(5.65, 20.0 * Math.log10(2.0 * (1.0 - 2.0 / Rajadas.ALCANCE)), 0.01, "a 2 blocos");
		assertEquals(4.44, 20.0 * Math.log10(2.0 * (1.0 - 8.0 / Rajadas.ALCANCE)), 0.01, "a 8 blocos");
	}

	@Test
	void comOFatorAltoOVolumeParaEmUm() {
		// o fator 1,5 (o alcance 32): a partir de 48/(2·1,5 − 1) = 24 blocos, o mod abaixa mais que o jogo puro; o volume que faltaria passa
		// de 1 e fica em 1 (o mais perto que dá); antes disso, o nível é o mesmo
		AtenuacaoDoJogo.usarSoundPhysics(true, 1.5);
		int iguais = 0;
		int presos = 0;
		for (float v : new float[] {0.25F, 0.5F, 1.0F}) {
			for (double d = PERTO; d <= LONGE; d += 0.5) {
				double desenhado = v * (1.0 - d / Rajadas.ALCANCE);
				double fator = AtenuacaoDoJogo.ganhoComSoundPhysics(d, Rajadas.ALCANCE, 1.5);
				float tocado = Rajadas.volumeDaRajada(v, d);
				double sai = AtenuacaoDoJogo.nivelQueSai(tocado, d, Rajadas.ALCANCE);
				if (desenhado / fator <= 1.0) {
					assertEquals(desenhado, sai, 1e-5, "o volume " + v + " a " + d + " blocos");
					iguais++;
				} else {
					assertEquals(1.0F, tocado, 1e-6, "o volume preso em 1, " + v + " a " + d + " blocos");
					assertTrue(sai < desenhado, "o nível abaixo do desenhado, " + v + " a " + d + " blocos");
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
