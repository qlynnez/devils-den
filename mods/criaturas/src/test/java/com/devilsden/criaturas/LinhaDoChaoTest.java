package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.devilsden.criaturas.noite.LugarDeNascer;
import com.devilsden.criaturas.noite.LugarDeNascer.Chao;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import org.junit.jupiter.api.Test;

/**
 * A linha do chão do lugar do ensino (o A-11d, 22/11/2026: o {@code LugarDeNascer.chaoAte}, a conta pura) num chão de mentira: a rua com
 * os pés em y 0; um prédio de 2 andares de x 20 a 30, com as paredes de pedra de y 0 a 8 nas pontas e, por dentro, a laje do 2º andar em
 * y 3 e o telhado em y 7 (os pés em 0, 4 e 8: os andares de 4 do Devils Den, a 10ª onda); uma vala de x 40 a 50 com o fundo em y -20; e,
 * depois de x 80, o chunk que não tica.
 */
class LinhaDoChaoTest {
	static final Chao MUNDO = (x, y, z) -> x > 80 ? -1
			: x == 20 || x == 30 ? (y < 9 ? 1 : 0)
			: x > 20 && x < 30 ? (y < 0 || y == 3 || y == 7 ? 1 : 0)
			: x >= 40 && x <= 50 ? (y < -20 ? 1 : 0)
			: y < 0 ? 1 : 0;

	/** A volta da altura (o integrador, 22/11/2026): depois da metade da busca sem lugar, quem está no telhado ganha o ensino na rua. */
	@Test
	void aVoltaDaAlturaDaOEnsinoNaRuaAQuemEstaNoTelhado() {
		Vec3 noTelhado = new Vec3(25.5, 8.0, 0.5);
		BlockPos naRua = new BlockPos(0, 0, 0);
		assertFalse(LugarDeNascer.chaoAte(naRua, noTelhado, true, MUNDO), "com a altura, a rua serviu a quem está no telhado");
		assertTrue(LugarDeNascer.chaoAte(naRua, noTelhado, false, MUNDO), "sem a altura (a volta), a rua não serviu a quem está no telhado");
	}

	/** A queda recusa com e sem a altura (a ravina segue coberta); o fundo da vala só cai pela altura (o limite da volta). */
	@Test
	void aQuedaRecusaSempreEOFundoSoPelaAltura() {
		Vec3 ele = new Vec3(60.5, 0.0, 0.5);
		for (boolean altura : new boolean[] { true, false }) {
			assertFalse(LugarDeNascer.chaoAte(new BlockPos(35, 0, 0), ele, altura, MUNDO), "do outro lado da vala serviu (a altura " + altura + ")");
			assertTrue(LugarDeNascer.chaoAte(new BlockPos(55, 0, 0), ele, altura, MUNDO), "do lado dele não serviu (a altura " + altura + ")");
			assertFalse(LugarDeNascer.chaoAte(new BlockPos(90, 0, 0), ele, altura, MUNDO), "a linha pelo chunk que não tica serviu");
		}
		assertFalse(LugarDeNascer.chaoAte(new BlockPos(45, -20, 0), ele, true, MUNDO), "com a altura, o fundo da vala serviu");
		assertTrue(LugarDeNascer.chaoAte(new BlockPos(45, -20, 0), ele, false, MUNDO), "sem a altura, o fundo da vala (a parede) não serviu");
	}

	/**
	 * O prédio de andares não vira escada (a 10ª onda, o achado 3): a linha segue o chão mais PERTO, com os 2 blocos livres da altura dela,
	 * e não sobe pela laje de cada andar. A rua de um lado ao outro do prédio serve, e o jogador no térreo, dentro, também.
	 */
	@Test
	void oPredioDeAndaresNaoViraEscada() {
		assertTrue(LugarDeNascer.chaoAte(new BlockPos(35, 0, 0), new Vec3(15.5, 0.0, 0.5), true, MUNDO),
				"a linha que atravessa o prédio subiu os andares e recusou a rua do outro lado");
		assertTrue(LugarDeNascer.chaoAte(new BlockPos(0, 0, 0), new Vec3(25.5, 0.0, 0.5), true, MUNDO),
				"o jogador no térreo, dentro do prédio: a linha subiu os andares e não chegou à altura dele");
	}
}
