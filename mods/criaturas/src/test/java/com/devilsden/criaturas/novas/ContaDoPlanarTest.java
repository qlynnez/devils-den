package com.devilsden.criaturas.novas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import java.util.UUID;

import com.devilsden.criaturas.novas.gargula.ContaDoPlanar;
import com.devilsden.criaturas.novas.gargula.ParametrosDaGargula;

import net.minecraft.world.phys.Vec3;

import org.junit.jupiter.api.Test;

/**
 * O planar da gárgula (a especificação 08, 3.4 com a correção A7; a frente novo-gargula, 04/12/2026): o módulo é a velocidade pedida; a
 * descida nunca passa de 70°; o poleiro a 40 e o alvo a 8 dão a espiral, que fica no raio (3 a 5) até a descida caber nos 70° (nunca abaixo do alvo + 4); o poleiro a 10
 * e o alvo a 12 dão a reta; os números do indivíduo ficam nas faixas.
 */
class ContaDoPlanarTest {
	static final double V = ParametrosDaGargula.PLANAR;

	@Test
	void aRetaEOModulo() {
		Vec3 de = new Vec3(0, 10, 0);
		Vec3 ate = new Vec3(12, 0.4, 0);
		assertFalse(ContaDoPlanar.emEspiral(de, ate));
		Vec3 v = ContaDoPlanar.passo(de, ate, V, 4.0, true);
		assertEquals(V, v.length(), 1e-9);
		assertTrue(v.x > 0 && v.y < 0);
	}

	@Test
	void aEspiralDoPoleiroAlto() {
		for (boolean horario : new boolean[] {true, false}) {
			Vec3 p = new Vec3(0, 40, 0);
			Vec3 alvo = new Vec3(8, 0.4, 0);
			double raio = 4.0;
			assertTrue(ContaDoPlanar.emEspiral(p, alvo));
			int tiques = 0;
			double longeMax = 0;
			while (ContaDoPlanar.emEspiral(p, alvo) && tiques < 2000) {
				Vec3 v = ContaDoPlanar.passo(p, alvo, V, raio, horario);
				assertEquals(V, v.length(), 1e-9);
				double descida = Math.toDegrees(Math.atan2(-v.y, Math.hypot(v.x, v.z)));
				assertTrue(descida <= ParametrosDaGargula.DESCIDA_MAXIMA + 1e-6, "a descida: " + descida);
				p = p.add(v);
				tiques++;
				if (tiques > 40) {
					longeMax = Math.max(longeMax, Math.abs(Math.hypot(p.x - alvo.x, p.z - alvo.z) - raio));
				}
			}
			assertTrue(tiques < 2000);
			// o fim da espiral: a descida até o alvo já cabe nos 70° (a reta dali), ainda acima do alvo + 4
			assertTrue(ContaDoPlanar.descida(p, alvo) <= ParametrosDaGargula.DESCIDA_MAXIMA + 1e-6, "a descida no fim: " + ContaDoPlanar.descida(p, alvo));
			assertTrue(p.y > alvo.y + ParametrosDaGargula.ESPIRAL_ACIMA, "a altura no fim: " + p.y);
			assertTrue(longeMax < 1.0, "fora do raio: " + longeMax);
			// dali, a reta até o alvo
			Vec3 v = ContaDoPlanar.passo(p, alvo, V, raio, horario);
			assertTrue(v.dot(alvo.subtract(p)) > 0);
		}
	}

	@Test
	void osNumerosDoIndividuo() {
		Random r = new Random(5);
		int horarios = 0;
		for (int i = 0; i < 10_000; i++) {
			UUID u = new UUID(r.nextLong(), r.nextLong());
			double raio = ParametrosDaGargula.raioDaEspiral(u);
			assertTrue(raio >= 3.0 && raio <= 5.0);
			double recuo = ParametrosDaGargula.recuo(u);
			assertTrue(recuo >= 4.0 && recuo <= 6.0);
			int espera = ParametrosDaGargula.espera(u);
			assertTrue(espera >= 60 && espera <= 100);
			horarios += ParametrosDaGargula.horario(u) ? 1 : 0;
		}
		assertEquals(0.5, horarios / 10_000.0, 0.03);
	}

	@Test
	void oYawOlhaParaOndeVai() {
		// o olhar do jogo: (−sen yaw, cos yaw)
		for (double a = -3; a <= 3; a += 0.25) {
			float y = ContaDoPlanar.yaw(Math.cos(a), Math.sin(a));
			double r = Math.toRadians(y);
			assertEquals(Math.cos(a), -Math.sin(r), 1e-5);
			assertEquals(Math.sin(a), Math.cos(r), 1e-5);
		}
	}
}
