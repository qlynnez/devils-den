package com.devilsden.criaturas.novas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import com.devilsden.criaturas.novas.anjo.OlharSobreOAnjo;
import com.devilsden.criaturas.novas.anjo.OlharSobreOAnjo.Olhador;
import com.devilsden.criaturas.novas.anjo.OrcamentoDoOlhar;
import com.devilsden.criaturas.novas.anjo.ParametrosDoAnjo;

import net.minecraft.world.phys.Vec3;

import org.junit.jupiter.api.Test;

/**
 * A CONTA DO OLHAR SOBRE O ANJO, pura (as criaturas novas, 04/12/2026; a especificação 08, 4.3, com a correção A4; a frente
 * {@code novo-anjo}): o cone de 80° (o 79° vê, o 81° não), o olhar previsto 2 tiques à frente, a memória de 6 tiques, o cego e o espectador
 * não contam, a parede (o raio) esconde, o orçamento esgotado conta como olhado, os 128 blocos.
 */
class OlharSobreOAnjoTest {
	private static final OlharSobreOAnjo.Raio LIVRE = (o, p) -> true;
	private static final OlharSobreOAnjo.Raio PAREDE = (o, p) -> false;
	private static final Vec3 OLHO = new Vec3(0.0, 1.62, 0.0);

	private static Vec3[] pontosA(double graus, double dist) {
		double a = Math.toRadians(graus);
		// o anjo no plano, a 'graus' do +z (o olhar do yRot 0)
		Vec3 p = new Vec3(Math.sin(a) * dist, 1.62, Math.cos(a) * dist);
		return new Vec3[] {p};
	}

	private static Olhador olhando(float yRot) {
		Vec3 v = OlharSobreOAnjo.vetor(0.0F, yRot);
		return new Olhador(OLHO, v, v, false, false);
	}

	private static OrcamentoDoOlhar.Tique farto() {
		return new OrcamentoDoOlhar.Tique(64);
	}

	@Test
	void oConeDe80Graus() {
		assertTrue(OlharSobreOAnjo.olhado(List.of(olhando(0.0F)), pontosA(79.0, 10.0), LIVRE, farto()));
		assertFalse(OlharSobreOAnjo.olhado(List.of(olhando(0.0F)), pontosA(81.0, 10.0), LIVRE, farto()));
		assertFalse(OlharSobreOAnjo.olhado(List.of(olhando(0.0F)), pontosA(180.0, 10.0), LIVRE, farto()));
	}

	@Test
	void oOlharPrevisto() {
		// virando a cabeça 20° por tique: o anjo a 110° ainda não está na tela agora, mas estará em 2 tiques
		Vec3 agora = OlharSobreOAnjo.vetor(0.0F, 0.0F);
		Vec3 depois = OlharSobreOAnjo.previsto(0.0F, 0.0F, 0.0F, -20.0F, ParametrosDoAnjo.PREVISAO);
		Olhador o = new Olhador(OLHO, agora, depois, false, false);
		assertTrue(OlharSobreOAnjo.olhado(List.of(o), pontosA(110.0, 10.0), LIVRE, farto()));
		assertFalse(OlharSobreOAnjo.olhado(List.of(olhando(0.0F)), pontosA(110.0, 10.0), LIVRE, farto()));
	}

	@Test
	void aMemoriaDe6Tiques() {
		assertTrue(OlharSobreOAnjo.congelado(100, 100));
		assertTrue(OlharSobreOAnjo.congelado(106, 100));
		assertFalse(OlharSobreOAnjo.congelado(107, 100));
	}

	@Test
	void oCegoEOEspectadorNaoContam() {
		Vec3 v = OlharSobreOAnjo.vetor(0.0F, 0.0F);
		assertFalse(OlharSobreOAnjo.olhado(List.of(new Olhador(OLHO, v, v, true, false)), pontosA(0.0, 10.0), LIVRE, farto()));
		assertFalse(OlharSobreOAnjo.olhado(List.of(new Olhador(OLHO, v, v, false, true)), pontosA(0.0, 10.0), LIVRE, farto()));
	}

	@Test
	void aParedeEsconde() {
		assertFalse(OlharSobreOAnjo.olhado(List.of(olhando(0.0F)), pontosA(0.0, 10.0), PAREDE, farto()));
	}

	@Test
	void longeDemaisNaoConta() {
		assertTrue(OlharSobreOAnjo.olhado(List.of(olhando(0.0F)), pontosA(0.0, ParametrosDoAnjo.OLHAR_ATE - 1.0), LIVRE, farto()));
		assertFalse(OlharSobreOAnjo.olhado(List.of(olhando(0.0F)), pontosA(0.0, ParametrosDoAnjo.OLHAR_ATE + 1.0), LIVRE, farto()));
	}

	@Test
	void oOrcamentoEsgotadoCongela() {
		OrcamentoDoOlhar.Tique t = new OrcamentoDoOlhar.Tique(2);
		assertTrue(t.gastar());
		assertTrue(t.gastar());
		assertFalse(t.gastar());
		// sem raio no orçamento, na dúvida congela (mesmo atrás da parede)
		assertTrue(OlharSobreOAnjo.olhado(List.of(olhando(0.0F)), pontosA(0.0, 10.0), PAREDE, new OrcamentoDoOlhar.Tique(0)));
		// fora do cone não gasta raio
		OrcamentoDoOlhar.Tique u = new OrcamentoDoOlhar.Tique(64);
		OlharSobreOAnjo.olhado(List.of(olhando(0.0F)), pontosA(180.0, 10.0), LIVRE, u);
		assertEquals(0, u.gastos());
	}
}
