package com.devilsden.nucleo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * O contrato do {@link Medo} (a Alpha jogável, a R-A1, 19/11/2026): o nível fica entre 0 e 1, cai à metade a cada meia-vida, zera abaixo
 * do piso, e o pacote leva o nível e o segurar sem mudar nada no caminho.
 */
class MedoTest {
	@Test
	void oNivelFicaEntreZeroEUm() {
		assertEquals(0F, Medo.limitar(-0.5F));
		assertEquals(0F, Medo.limitar(Float.NaN));
		assertEquals(1F, Medo.limitar(3F));
		assertEquals(0.4F, Medo.limitar(0.4F));
		assertEquals(0F, new Medo.Recado(Float.NaN, -7).nivel());
		assertEquals(0, new Medo.Recado(0.5F, -7).segurarTiques());
	}

	@Test
	void caiAMetadeACadaMeiaVida() {
		assertEquals(0.8F, Medo.decair(0.8F, 0));
		assertEquals(0.4F, Medo.decair(0.8F, Medo.MEIA_VIDA_TIQUES), 1e-5F);
		assertEquals(0.2F, Medo.decair(0.8F, 2 * Medo.MEIA_VIDA_TIQUES), 1e-5F);
		// tique a tique dá o mesmo que de uma vez
		float n = 0.8F;
		for (int i = 0; i < Medo.MEIA_VIDA_TIQUES; i++) {
			n = Medo.decair(n, 1);
		}
		assertEquals(0.4F, n, 1e-4F);
	}

	@Test
	void zeraAbaixoDoPiso() {
		assertEquals(0F, Medo.decair(Medo.PISO * 1.5F, Medo.MEIA_VIDA_TIQUES));
		assertEquals(0F, Medo.decair(1F, 20 * Medo.MEIA_VIDA_TIQUES));
	}

	@Test
	void oPacoteLevaONivelEOSegurar() {
		Medo.Recado ida = new Medo.Recado(0.73F, 240);
		Medo.Recado volta = Medo.ler(Medo.montar(ida));
		assertEquals(ida, volta);
	}
}
