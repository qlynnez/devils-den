package com.devilsden.criaturas.novas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.devilsden.criaturas.novas.comum.LuzQueAfasta;
import com.devilsden.criaturas.novas.dragao.AlturaDoCeu;
import com.devilsden.criaturas.novas.dragao.ContaDoMergulho;
import com.devilsden.criaturas.novas.dragao.ContaDoMergulho.Fim;
import com.devilsden.criaturas.novas.dragao.ParametrosDoDragao;
import com.devilsden.criaturas.novas.dragao.VooDoDragao;

import net.minecraft.world.phys.Vec3;

import org.junit.jupiter.api.Test;

/**
 * O voo do dragão deformado, pelas contas puras (a especificação 08, 2.2 a 2.5 e 9.1, com a correção A3; a frente {@code novo-dragao},
 * 04/12/2026): a altura sobre o telhado mais alto das 9 amostras, presa a +72 do alvo; a subida na parede; o começo e o fim do mergulho
 * (a luz e o facho cortam antes de tudo).
 */
class VooDoDragaoTest {
	@Test
	void aAlturaSobreOTelhadoMaisAlto() {
		int[] telhados = {70, 71, 69, 120, 70, 70, 72, 70, 70};
		// o mais alto das 9 (120) + 26, abaixo do teto do alvo (64 + 72 = 136)? não: 146 > 136, vale o teto
		assertEquals(136, AlturaDoCeu.altura(telhados, 26, 64));
		// numa vila baixa, o mais alto (72) + 26
		int[] vila = {70, 71, 69, 72, 70, 70, 72, 70, 70};
		assertEquals(98, AlturaDoCeu.altura(vila, 26, 64));
		// a amostra de chunk não carregado não conta; nenhuma amostra: o y de referência + sobre
		int s = AlturaDoCeu.SEM_AMOSTRA;
		int[] meio = {s, s, s, 90, s, s, s, s, s};
		assertEquals(110, AlturaDoCeu.altura(meio, 20, 64));
		int[] nada = {s, s, s, s, s, s, s, s, s};
		assertEquals(84, AlturaDoCeu.altura(nada, 20, 64));
		// a régua: sempre de +20 a +32 sobre o telhado mais alto, nunca acima do alvo + 72
		for (int sobre = ParametrosDoDragao.SOBRE_O_TELHADO_MIN; sobre <= ParametrosDoDragao.SOBRE_O_TELHADO_MAX; sobre++) {
			for (int topo = 40; topo <= 200; topo += 7) {
				int[] t = {topo, 60, 60, 60, 60, 60, 60, 60, 60};
				int h = AlturaDoCeu.altura(t, sobre, 64);
				assertTrue(h <= 64 + ParametrosDoDragao.TETO_SOBRE_O_ALVO);
				assertEquals(Math.min(Math.max(topo, 60) + sobre, 64 + ParametrosDoDragao.TETO_SOBRE_O_ALVO), h);
			}
		}
	}

	@Test
	void asNoveAmostras() {
		assertEquals(9, AlturaDoCeu.AMOSTRAS);
		double[] c = AlturaDoCeu.ponto(0, 100, -50, 30);
		assertEquals(100, c[0], 1e-9);
		assertEquals(-50, c[1], 1e-9);
		for (int i = 1; i < 9; i++) {
			double[] p = AlturaDoCeu.ponto(i, 100, -50, 30);
			assertEquals(30, Math.hypot(p[0] - 100, p[1] + 50), 1e-6, "a amostra " + i + " no anel do círculo");
			for (int j = 1; j < i; j++) {
				double[] q = AlturaDoCeu.ponto(j, 100, -50, 30);
				assertTrue(Math.hypot(p[0] - q[0], p[1] - q[1]) > 20, "as amostras espalhadas");
			}
		}
	}

	@Test
	void aSubidaNaParede() {
		assertEquals(74.0, VooDoDragao.subidaDaParede(70.0), 1e-9);
		Vec3 ponto = VooDoDragao.pontoNaParede(new Vec3(10, 70, 10), 0F, 74.0);
		assertTrue(ponto.y > 74.0, "o ponto acima de onde bateu");
		assertEquals(10, ponto.x, 1e-6);
		// o pitch sobe e fica preso a 75°
		assertTrue(VooDoDragao.pitchParaCima(10, 1) <= ParametrosDoDragao.PITCH_MAX);
		assertTrue(VooDoDragao.pitchParaCima(-10, 1) >= -ParametrosDoDragao.PITCH_MAX);
		assertEquals(45F, VooDoDragao.pitchParaCima(5, 5), 1e-3);
		assertEquals(0F, VooDoDragao.pitchParaCima(0, 5), 1e-3);
	}

	@Test
	void oComecoDoMergulho() {
		assertTrue(ContaDoMergulho.podeMergulhar(true, true, true, false));
		assertFalse(ContaDoMergulho.podeMergulhar(true, true, true, true), "a luz");
		assertFalse(ContaDoMergulho.podeMergulhar(true, false, true, false), "debaixo do teto");
		assertFalse(ContaDoMergulho.podeMergulhar(true, true, false, false), "a linha bloqueada");
		assertFalse(ContaDoMergulho.podeMergulhar(false, true, true, false), "sem alvo");
		// o céu aberto: o topo da coluna (o MOTION_BLOCKING) na altura dos pés ou abaixo
		assertTrue(ContaDoMergulho.aCeuAberto(64, 65.62));
		assertTrue(ContaDoMergulho.aCeuAberto(66, 65.62));
		assertFalse(ContaDoMergulho.aCeuAberto(68, 65.62), "a laje acima da cabeça");
	}

	@Test
	void oFimDoMergulhoPelaLuzEPeloFacho() {
		// a luz posta >= 8 nos olhos do alvo, ou o facho (a tocha na mão olhando), corta antes de tudo: mesmo o golpe que já ia tocar
		for (int luz = 0; luz <= 15; luz++) {
			for (boolean facho : new boolean[] {false, true}) {
				boolean afasta = LuzQueAfasta.afasta(luz, facho);
				Fim f = ContaDoMergulho.fim(afasta, true, false, 0, 10);
				assertEquals(luz >= 8 || facho ? Fim.LUZ : Fim.GOLPE, f, "luz " + luz + " facho " + facho);
			}
		}
		assertEquals(Fim.PAREDE, ContaDoMergulho.fim(false, false, true, 0, 10));
		assertEquals(Fim.ACERTADO, ContaDoMergulho.fim(false, false, false, 5, 10));
		assertEquals(Fim.SEGUE, ContaDoMergulho.fim(false, false, false, 0, ParametrosDoDragao.MERGULHO_MAX - 1));
		assertEquals(Fim.TEMPO, ContaDoMergulho.fim(false, false, false, 0, ParametrosDoDragao.MERGULHO_MAX));
		// a fuga da luz: o ponto do outro lado, à distância pedida, do lado do dragão
		Vec3 luz = new Vec3(0, 64, 0);
		Vec3 longe = LuzQueAfasta.longeDaLuz(new Vec3(10, 90, 0), luz, 20);
		assertTrue(longe.x > 10, "para longe da luz: " + longe);
	}
}
