package com.devilsden.criaturas.novas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.SplittableRandom;
import java.util.UUID;

import com.devilsden.criaturas.goals.caca.NumerosDaCaca;
import com.devilsden.criaturas.novas.comum.LuzQueAfasta;
import com.devilsden.criaturas.percepcao.Percepcao;

import net.minecraft.world.phys.Vec3;

import org.junit.jupiter.api.Test;

/**
 * A LUZ QUE AFASTA o dragão e a gárgula (as criaturas novas, 04/12/2026; a especificação 08, 2.5, 3.7 e 9.1): as regras dos pesadelos. A luz
 * de bloco nos olhos do alvo a partir de 8 afasta; abaixo, só o facho; o freio fica entre 0,30 e 0,50 e só vale com os pés na luz; o ponto
 * para longe da luz fica do lado da criatura, à distância pedida.
 */
class LuzQueAfastaTest {
	@Test
	void aLuzPostaAfastaEAMaoSoNoFacho() {
		assertEquals(8, Percepcao.CLARO_DESDE, "a régua dos pesadelos");
		for (int luz = 0; luz <= 15; luz++) {
			assertEquals(luz >= 8, LuzQueAfasta.afasta(luz, false), "a luz posta " + luz);
			assertTrue(LuzQueAfasta.afasta(luz, true), "o facho afasta com qualquer luz posta");
		}
	}

	@Test
	void oFreioPeloUuid() {
		SplittableRandom r = new SplittableRandom(3L);
		double menor = 1.0;
		double maior = 0.0;
		for (int i = 0; i < 20_000; i++) {
			double f = LuzQueAfasta.freio(new UUID(r.nextLong(), r.nextLong()));
			assertTrue(f >= NumerosDaCaca.FREIO_MIN && f <= NumerosDaCaca.FREIO_MAX, "o freio " + f);
			menor = Math.min(menor, f);
			maior = Math.max(maior, f);
		}
		assertTrue(menor < 0.31 && maior > 0.49, "a faixa inteira: " + menor + " a " + maior);
		assertEquals(0.5, LuzQueAfasta.comFreio(1.0, 8, 0.5), 1e-12);
		assertEquals(1.0, LuzQueAfasta.comFreio(1.0, 7, 0.5), 1e-12, "fora da luz, sem freio");
	}

	@Test
	void oPontoLongeDaLuz() {
		Vec3 p = LuzQueAfasta.longeDaLuz(new Vec3(10, 70, 0), new Vec3(0, 64, 0), 20.0);
		assertEquals(20.0, p.x, 1e-9);
		assertEquals(0.0, p.z, 1e-9);
		assertEquals(70.0, p.y, 1e-9, "a altura da criatura");
		Vec3 q = LuzQueAfasta.longeDaLuz(new Vec3(0, 70, 0), new Vec3(0, 64, 0), 16.0);
		assertEquals(16.0, Math.hypot(q.x, q.z), 1e-9, "em cima da luz: para algum lado, à distância pedida");
		assertFalse(Double.isNaN(q.x));
	}
}
