package com.devilsden.atmosfera.vento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

/** A noite (o tom mais grave, um por noite), a música do jogo que sai à noite (a Q28) e o volume da cama pela altura e pela tempestade. */
class HoraEClimaDoVentoTest {
	@Test
	void aNoiteSemPulo() {
		assertEquals(0F, HoraDoVento.noite(6_000), 1e-6, "o meio-dia");
		assertEquals(1F, HoraDoVento.noite(18_000), 1e-6, "a meia-noite");
		assertEquals(0F, HoraDoVento.noite(24_000 + 1_000), 1e-6, "a manhã do dia seguinte");
		float antes = HoraDoVento.noite(11_999);
		for (long t = 12_000; t <= 24_000 + 500; t++) {
			float n = HoraDoVento.noite(t);
			assertTrue(Math.abs(n - antes) <= 0.002F, "um pulo na noite em " + t + ": " + antes + " → " + n);
			antes = n;
		}
	}

	@Test
	void oTomDaNoiteUmPorNoite() {
		Set<Float> tons = new HashSet<>();
		for (long dia = 0; dia < 40; dia++) {
			float tom = HoraDoVento.tomDaNoite(dia * 24_000 + 18_000);
			assertTrue(tom >= HoraDoVento.TOM_DA_NOITE_MIN && tom <= HoraDoVento.TOM_DA_NOITE_MAX, "o tom da noite " + dia + ": " + tom);
			assertEquals(tom, HoraDoVento.tomDaNoite(dia * 24_000 + 12_500), 0F, "o tom mudou dentro da noite " + dia);
			tons.add(tom);
			assertEquals(1F, HoraDoVento.tomDeFora(dia * 24_000 + 6_000), 1e-6, "de dia, o tom 1");
			assertEquals(tom, HoraDoVento.tomDeFora(dia * 24_000 + 18_000), 1e-6, "à meia-noite, o tom da noite");
		}
		assertTrue(tons.size() >= 35, "noites com o mesmo tom: só " + tons.size() + " diferentes em 40");
	}

	@Test
	void aMusicaANoiteSai() {
		assertEquals(MusicaDaNoite.Estado.DO_JOGO, MusicaDaNoite.estado(9_999));
		assertEquals(MusicaDaNoite.Estado.SEM_NOVA, MusicaDaNoite.estado(10_000));
		assertEquals(MusicaDaNoite.Estado.SEM_NOVA, MusicaDaNoite.estado(11_999));
		assertEquals(MusicaDaNoite.Estado.CORTADA, MusicaDaNoite.estado(12_000));
		assertEquals(MusicaDaNoite.Estado.CORTADA, MusicaDaNoite.estado(18_000));
		assertEquals(MusicaDaNoite.Estado.CORTADA, MusicaDaNoite.estado(23_459));
		assertEquals(MusicaDaNoite.Estado.DO_JOGO, MusicaDaNoite.estado(23_460));
		assertEquals(MusicaDaNoite.Estado.DO_JOGO, MusicaDaNoite.estado(24_000 + 6_000));
		assertEquals(MusicaDaNoite.Estado.CORTADA, MusicaDaNoite.estado(5 * 24_000L + 18_000));
		assertEquals(MusicaDaNoite.Estado.CORTADA, MusicaDaNoite.estado(-6_000), "o relógio negativo também");
	}

	@Test
	void oVolumeDaCamaDe05a1() {
		assertEquals(0.5F, ClimaDoVento.volumeDaCama(0.5, 0F, 0F), 1e-6, "no chão, sem tempestade: o vento de hoje");
		assertEquals(1F, ClimaDoVento.volumeDaCama(0.5, 1F, 0F), 1e-6, "no alto: +6 dB");
		assertEquals(0.9F, ClimaDoVento.volumeDaCama(0.5, 0F, 1F), 1e-6, "na tempestade cheia");
		assertEquals(1F, ClimaDoVento.volumeDaCama(0.5, 1F, 1F), 1e-6, "no alto, na tempestade: o teto");
		assertEquals(0F, ClimaDoVento.reforcoDaAltura(3.0), 1e-6);
		assertEquals(0F, ClimaDoVento.reforcoDaAltura(-20.0), 1e-6);
		assertEquals(0.5F, ClimaDoVento.reforcoDaAltura(24.0), 1e-6);
		assertEquals(1F, ClimaDoVento.reforcoDaAltura(90.0), 1e-6);
	}
}
