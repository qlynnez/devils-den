package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.devilsden.criaturas.entidade.EventosDaCriatura;
import com.devilsden.criaturas.goals.caca.Caca;
import com.devilsden.criaturas.navegacao.CustosDoCaminho;
import com.devilsden.criaturas.percepcao.Percepcao;
import com.devilsden.criaturas.percepcao.RaiosDaEscuta;
import com.devilsden.criaturas.percepcao.RaiosDaEscuta.Classe;
import com.devilsden.criaturas.percepcao.RaiosDaEscuta.Tipo;
import com.devilsden.nucleo.som.Material;

import net.minecraft.world.phys.Vec3;

import org.junit.jupiter.api.Test;

/**
 * A PERCEPÇÃO PELA LUZ e os RAIOS DA ESCUTA, sem o jogo (a V4, pacote 1; a {@code lista-v4p1.md}, P-01 a P-05): as faixas da visão (o
 * escuro, a penumbra, o claro, a luz na mão, o agachar, o "sempre a 3"), o ângulo no chão do flanco, a tabela dos raios e o material.
 */
class PercepcaoEEscutaTest {
	static final double E = 1.0E-9;

	@Test
	void aVisaoPelaLuz() {
		assertEquals(8.0, Percepcao.alcance(0, 0, false), E, "o escuro");
		assertEquals(4.0, Percepcao.alcance(3, 0, true), E, "o escuro agachado");
		assertEquals(8.0, Percepcao.alcance(3, 0, false), E, "a borda do escuro (3)");
		assertEquals(16.0, Percepcao.alcance(4, 0, false), E, "a penumbra começa (a céu aberto à meia-noite)");
		assertEquals(24.0, Percepcao.alcance(7, 0, false), E, "a penumbra acaba");
		assertEquals(12.0, Percepcao.alcance(4, 0, true), E, "a penumbra agachado × 0,75");
		assertEquals(48.0, Percepcao.alcance(8, 0, false), E, "o claro começa");
		assertEquals(64.0, Percepcao.alcance(15, 0, false), E, "o claro acaba");
		assertEquals(48.0, Percepcao.alcance(8, 0, true), E, "no claro, agachar não esconde");
		assertEquals(Percepcao.CLARO_MIN + 16.0 * 6 / 7, Percepcao.alcance(0, 14, true), E, "a tocha na mão (14) no escuro, agachado: a luz entrega");
		assertEquals(64.0, Percepcao.alcance(0, 15, false), E, "a lanterna na mão");
		assertEquals(8.0, Percepcao.alcance(0, 7, false), E, "a tocha de redstone (7) não conta");
		assertTrue(Percepcao.alcance(0, 0, true) >= Percepcao.SEMPRE, "sempre a 3");
		for (int luz = 0; luz <= 15; luz++) {
			for (int mao = 0; mao <= 15; mao++) {
				double a = Percepcao.alcance(luz, mao, false);
				assertTrue(a >= Percepcao.SEMPRE && a <= Percepcao.CLARO_MAX, luz + "/" + mao + ": " + a);
				assertTrue(Percepcao.alcance(luz, mao, true) <= a, "agachar nunca aumenta");
				if (luz > 0) {
					assertTrue(a >= Percepcao.alcance(luz - 1, mao, false), "mais luz, mais longe: " + luz);
				}
			}
		}
	}

	@Test
	void oAnguloNoChaoDoFlanco() {
		// o giro 0 olha para +z (o sul)
		assertEquals(0.0, Percepcao.anguloNoChao(0.0, 5.0, 0.0F), 1.0E-6, "bem na frente");
		assertEquals(180.0, Percepcao.anguloNoChao(0.0, -5.0, 0.0F), 1.0E-6, "bem nas costas");
		assertEquals(90.0, Percepcao.anguloNoChao(5.0, 0.0, 0.0F), 1.0E-6, "do lado");
		assertEquals(90.0, Percepcao.anguloNoChao(-5.0, 0.0, 0.0F), 1.0E-6, "do outro lado");
		assertEquals(0.0, Percepcao.anguloNoChao(5.0, 0.0, -90.0F), 1.0E-6, "o giro −90 olha para +x");
		assertEquals(0.0, Percepcao.anguloNoChao(0.0, 5.0, 720.0F), 1.0E-6, "o giro dá voltas");
		assertEquals(180.0, Percepcao.anguloNoChao(0.0, 5.0, 180.0F), 1.0E-6);
	}

	@Test
	void osRaiosDaEscuta() {
		assertEquals(12.0, RaiosDaEscuta.raio(Tipo.PASSO, false, Classe.OUTRO), E, "andar");
		assertEquals(24.0, RaiosDaEscuta.raio(Tipo.PASSO, true, Classe.OUTRO), E, "correr");
		assertEquals(12.0, RaiosDaEscuta.raio(Tipo.POUSO, false, Classe.OUTRO), E, "pousar");
		assertEquals(16.0, RaiosDaEscuta.raio(Tipo.BLOCO, false, Classe.OUTRO), E, "pôr e quebrar bloco");
		assertEquals(16.0, RaiosDaEscuta.raio(Tipo.CONTEINER, false, Classe.METAL), E, "o contêiner de metal");
		double madeira = RaiosDaEscuta.raio(Tipo.CONTEINER, false, Classe.MADEIRA_OU_TECIDO);
		assertTrue(madeira >= 6.0 && madeira <= 8.0, "o de madeira ou tecido, de 6 a 8: " + madeira);
		assertEquals(6.0, RaiosDaEscuta.raio(Tipo.COMER, false, Classe.OUTRO), E, "comer");
		assertEquals(24.0, RaiosDaEscuta.raio(Tipo.LUTA, false, Classe.OUTRO), E, "a luta");
		assertTrue(RaiosDaEscuta.raio(Tipo.PORTA, false, Classe.METAL) > RaiosDaEscuta.raio(Tipo.PORTA, false, Classe.MADEIRA_OU_TECIDO),
				"a porta de metal soa mais longe que a de madeira");
		for (Tipo t : Tipo.values()) {
			for (Classe c : Classe.values()) {
				double r = RaiosDaEscuta.raio(t, false, c);
				assertTrue(r > 0.0 && r <= RaiosDaEscuta.MAIOR, t + "/" + c + ": " + r);
				assertTrue(RaiosDaEscuta.raio(t, true, c) <= RaiosDaEscuta.raioMaximo(t), "o corte rápido nunca corta de menos: " + t);
			}
		}
		// a regra que o teste P-G2 confere: o armário de metal a 14 blocos chama; a gaveta de madeira a 14 não
		assertTrue(RaiosDaEscuta.raio(Tipo.CONTEINER, false, Classe.METAL) >= 14.0);
		assertTrue(RaiosDaEscuta.raio(Tipo.CONTEINER, false, Classe.MADEIRA_OU_TECIDO) < 14.0);
	}

	@Test
	void oMaterialDoNucleo() {
		assertEquals(Classe.METAL, RaiosDaEscuta.classe(Material.ACO_PESADO));
		assertEquals(Classe.METAL, RaiosDaEscuta.classe(Material.CHAPA));
		assertEquals(Classe.METAL, RaiosDaEscuta.classe(Material.METAL_AGUDO), "o metal de hoje da decoração");
		assertEquals(Classe.MADEIRA_OU_TECIDO, RaiosDaEscuta.classe(Material.MADEIRA));
		assertEquals(Classe.MADEIRA_OU_TECIDO, RaiosDaEscuta.classe(Material.TECIDO));
		assertEquals(Classe.OUTRO, RaiosDaEscuta.classe(Material.CERAMICA));
		for (Material m : Material.values()) {
			RaiosDaEscuta.classe(m);
		}
	}

	@Test
	void osEventosNovosNaoColidem() {
		assertEquals(104, EventosDaCriatura.RECUO);
		assertEquals(105, EventosDaCriatura.SEM_EFEITO);
		assertEquals(106, EventosDaCriatura.ROER, "reservado para o abrigo");
		assertEquals(107, EventosDaCriatura.BATER, "reservado para o abrigo");
		assertTrue(EventosDaCriatura.nosso(EventosDaCriatura.ROER) && EventosDaCriatura.nosso(EventosDaCriatura.BATER));
		assertTrue(EventosDaCriatura.nosso(EventosDaCriatura.RECUO) && EventosDaCriatura.nosso(EventosDaCriatura.SEM_EFEITO));
	}

	/**
	 * A fogueira no meio (a revisão independente, 21/11/2026): a reta dela até ele passa pelo raio quando o meio da célula da fogueira está a ≤ R
	 * do segmento; a conta do segmento (as pontas, o meio, de lado) e o raio pela semente na faixa de 4 a 6 do caminho.
	 */
	@Test
	void aRetaPassaPeloRaioDaFogueira() {
		Vec3 dela = new Vec3(0.5, 64.0, 10.5);
		Vec3 dele = new Vec3(0.5, 64.0, 0.5);
		// a fogueira bem no meio do caminho: a 0 do segmento
		assertEquals(0.0, Caca.distanciaAoSegmentoSq(new Vec3(0.5, 64.0, 5.5), dela, dele), 1.0E-9);
		// de lado, a 4,9 blocos do meio do caminho: dentro do raio 5, fora do raio 4
		double deLado = Caca.distanciaAoSegmentoSq(new Vec3(5.4, 64.0, 5.5), dela, dele);
		assertTrue(deLado <= 5.0 * 5.0 && deLado > 4.0 * 4.0, "de lado: " + deLado);
		// atrás dele (além da ponta): a distância é até a ponta, não até a reta infinita
		assertEquals(9.0, Caca.distanciaAoSegmentoSq(new Vec3(0.5, 64.0, -2.5), dela, dele), 1.0E-9);
		// o segmento de comprimento zero: a distância ao ponto
		assertEquals(25.0, Caca.distanciaAoSegmentoSq(new Vec3(3.5, 64.0, 4.5), dele, dele), 1.0E-9);
		int[] vistos = new int[7];
		for (long s = 0; s < 3000; s++) {
			int r = CustosDoCaminho.raioDaFogueira(s);
			assertTrue(r >= 4 && r <= 6, "o raio fora de 4 a 6: " + r);
			vistos[r]++;
		}
		assertTrue(vistos[4] > 0 && vistos[5] > 0 && vistos[6] > 0, "falta um raio: as sementes dos GameTests da fogueira (4, 5 e 6)");
	}
}
