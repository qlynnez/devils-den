package com.devilsden.atmosfera;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.devilsden.atmosfera.ciclo.Ciclo;

/**
 * AS MISTURAS DO CÉU E DA NEBLINA NO TIPO DO ERMO MANTÊM A COR DO BIOMA (o Topo do Nether, etapa 1, 02/12/2026; a especificação, 2.4, 2.5
 * e 6.2, e as correções dos críticos). Para as 10 cores da paleta (o céu e a neblina dos 5 biomas), a manhã cheia, os raios secos cheios,
 * a noite (o piso de 6%), a neblina da noite, a chuva e a trovoada deixam R/G, R/B e B/G iguais aos da cor de entrada (± 1e-4). Fora do
 * ermo, as misturas seguem as de antes (os cinzas fixos). Os eventos (a poeira, a areia, as cinzas) ficam como estavam e não entram aqui.
 */
class CorDoCeuTest {
	/** O céu e a neblina novos dos 5 biomas (lab/gera_terra.py, biomas()). */
	private static final int[] PALETA = {
			0x8C4A3F, 0x7D4238, // ermo_de_pedra
			0x9E5747, 0x8F4F41, // leito_seco
			0x703A32, 0x60322B, // floresta_morta
			0xB8963F, 0xA88A3C, // deserto_queimado
			0x5C2E60, 0x4B2650, // terras_vulcanicas
	};

	private static float[] rgb(int c) {
		return new float[] {(c >> 16 & 0xFF) / 255F, (c >> 8 & 0xFF) / 255F, (c & 0xFF) / 255F};
	}

	private static void mesmasRazoes(float[] antes, double r, double g, double b, String o) {
		assertEquals(antes[0] / antes[1], r / g, 1e-4, o + " R/G");
		assertEquals(antes[0] / antes[2], r / b, 1e-4, o + " R/B");
		assertEquals(antes[2] / antes[1], b / g, 1e-4, o + " B/G");
	}

	@Test
	void aManhaCheiaMantemACor() {
		for (int c : PALETA) {
			float[] cor = rgb(c);
			float[] f = CorDoCeu.neblina(cor[0], cor[1], cor[2], 0, 1, 0, 0, 0, true);
			mesmasRazoes(cor, f[0], f[1], f[2], "manhã " + Integer.toHexString(c));
			assertTrue(f[0] > cor[0], "a manhã clareia de dia");
		}
	}

	@Test
	void aManhaNaoClareiaANoite() {
		// a meia-noite do ermo (6%): a manhã cheia sobe no máximo 1,0625 (25% de força para a cor × 1,25), nunca para o brilho fixo 0,8
		for (int c : PALETA) {
			float[] cor = rgb(c);
			float[] noite = {cor[0] * 0.06F, cor[1] * 0.06F, cor[2] * 0.06F};
			float[] f = CorDoCeu.neblina(noite[0], noite[1], noite[2], 0, 1, 0, 0, 0, true);
			double luma = 0.3 * noite[0] + 0.59 * noite[1] + 0.11 * noite[2];
			double lumaManha = 0.3 * f[0] + 0.59 * f[1] + 0.11 * f[2];
			assertTrue(lumaManha <= 1.3 * luma, "a manhã clareou a noite de " + luma + " para " + lumaManha);
			mesmasRazoes(noite, f[0], f[1], f[2], "manhã na noite");
		}
	}

	@Test
	void osRaiosSecosMantemACor() {
		for (int c : PALETA) {
			float[] cor = rgb(c);
			float[] f = CorDoCeu.neblina(cor[0], cor[1], cor[2], 1, 0, 0, 0, 0, true);
			mesmasRazoes(cor, f[0], f[1], f[2], "neblina dos raios secos");
			assertEquals(cor[0] * (1 - 0.275), f[0], 1e-5, "a neblina vai a cor × (1 − 0,275·n)");
			double[] ceu = CorDoCeu.ceuFechado(cor[0], cor[1], cor[2], 1, true);
			mesmasRazoes(cor, ceu[0], ceu[1], ceu[2], "céu dos raios secos");
			assertEquals(cor[0] * (1 - 0.4125), ceu[0], 1e-5, "o céu vai a cor × (1 − 0,4125·n)");
			// a manhã e os raios secos juntos
			float[] junto = CorDoCeu.neblina(cor[0], cor[1], cor[2], 1, 1, 0, 0, 0, true);
			mesmasRazoes(cor, junto[0], junto[1], junto[2], "manhã e raios secos");
		}
	}

	@Test
	void aNoiteComOPiso() {
		for (int c : PALETA) {
			float[] cor = rgb(c);
			float e = CorDoCeu.escalaDoCeu(0, 0, 0);
			assertEquals(Ciclo.PISO_DA_NOITE, e, 1e-6, "o céu nunca fica preto");
			mesmasRazoes(cor, cor[0] * e, cor[1] * e, cor[2] * e, "noite");
			float y = CorDoCeu.escalaDaNeblina(0);
			assertEquals(0.06F, y, 1e-6);
			mesmasRazoes(cor, cor[0] * y, cor[1] * y, cor[2] * y, "neblina da noite");
		}
		assertEquals(1.0F, CorDoCeu.escalaDoCeu(1, 0, 0), 1e-6, "de dia, a cor cheia");
		assertEquals(0.5F, CorDoCeu.escalaDoCeu(0.5F, 0, 0), 1e-6);
	}

	@Test
	void aChuvaEATrovoadaEscalamACor() {
		// o jogo: alvo cinza (luma × 0,6) com força 0,75·chuva; aqui, alvo = cor × 0,6, a mesma força: escala 1 − 0,3·chuva
		assertEquals(0.7F, CorDoCeu.escalaDoCeu(1, 1, 0), 1e-6);
		// a trovoada: alvo = cor × 0,2, força 0,75: escala 1 − 0,6·trovoada
		assertEquals(0.4F, CorDoCeu.escalaDoCeu(1, 0, 1), 1e-6);
		assertEquals(0.7F * 0.4F, CorDoCeu.escalaDoCeu(1, 1, 1), 1e-6);
		// a chuva na neblina: os 3 canais por igual
		assertEquals(0.5F, CorDoCeu.chuvaNaNeblina(1), 1e-6);
		for (int c : PALETA) {
			float[] cor = rgb(c);
			float e = CorDoCeu.escalaDoCeu(0.3F, 0.7F, 0.4F);
			mesmasRazoes(cor, cor[0] * e, cor[1] * e, cor[2] * e, "chuva e trovoada");
		}
	}

	@Test
	void foraDoErmoComoAntes() {
		float[] f = CorDoCeu.neblina(0.5F, 0.4F, 0.3F, 0, 1, 0, 0, 0, false);
		// a manhã de antes: 25% para (0,80; 0,80; 0,78)
		assertArrayEquals(new float[] {0.5F + 0.25F * 0.3F, 0.4F + 0.25F * 0.4F, 0.3F + 0.25F * 0.48F}, f, 1e-6F);
		double[] ceu = CorDoCeu.ceuFechado(0.5, 0.4, 0.3, 1, false);
		double cinza = (0.5 * 0.3 + 0.4 * 0.59 + 0.3 * 0.11) * 0.45;
		assertEquals(0.5 + 0.75 * (cinza - 0.5), ceu[0], 1e-9);
		assertEquals(0.3 + 0.75 * (cinza * 1.05 - 0.3), ceu[2], 1e-9);
	}
}
