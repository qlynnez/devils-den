package com.devilsden.carros.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.carros.Carro;
import com.devilsden.carros.Postura;
import com.devilsden.carros.TipoDeCarro;
import com.devilsden.ruinas.loot.TabelasDoLoot;

/**
 * O PLANO DO LOOT DOS VEÍCULOS (a L2 da Alpha jogável, o pacote 1, 20/11/2026; a lista-l2.md, seção 1): toda tabela é um id da TabelasDoLoot
 * (a L0) e cabe na tela; a chance de 15 a 45% em todo compartimento (a Q37), e a média de 20.000 lugares bate com ela; o estado esvazia (a
 * tampa já aberta, a porta, o destroço); a semente é do lugar; os sais são da faixa da L2. Conta pura.
 */
class PlanoDoLootTest {
	static final long MUNDO = 20261003L;

	static Carro carro(TipoDeCarro t, int extras, int aberta, int faltando, int rodas) {
		return new Carro(t, 0.5, 0.5, 64, 0, 0, 0, Postura.Apoio.CHAO, 0xA8AAAC, -1, 0, 0, rodas, aberta, faltando, 0, extras, 0, 0L);
	}

	@Test
	void asTabelasExistemECabemNaTela() {
		int n = 0;
		for (TipoDeCarro t : TipoDeCarro.values()) {
			for (int extras : new int[] {0, -1, t.bit("capota"), t.bit("caixotes"), t.bit("bau"), t.bit("shelter")}) {
				for (Compartimento k : CompartimentosDoVeiculo.de(t, extras)) {
					int menor = TabelasDoLoot.menor(k.tabela());
					assertTrue(menor > 0, t.nome() + " " + k.nome() + ": " + k.tabela() + " não é um id da TabelasDoLoot");
					assertTrue(k.lugares() >= menor, t.nome() + " " + k.nome() + ": " + k.lugares() + " lugares, a tabela pede " + menor);
					assertTrue(k.chance() >= 0.15 && k.chance() <= 0.45, t.nome() + " " + k.nome() + ": a chance " + k.chance() + " fora de 15 a 45%");
					n++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d compartimentos (com os acessórios) conferidos%n", n);
		assertTrue(n > 40);
	}

	@Test
	void aChanceValeNaMediaDosLugares() {
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.SEDA, TipoDeCarro.CAMINHAO_BAU, TipoDeCarro.ONIBUS, TipoDeCarro.PICAPE}) {
			Carro c = carro(t, 0, -1, -1, 0);
			List<Compartimento> ks = CompartimentosDoVeiculo.de(t, 0);
			int[] com = new int[ks.size()];
			int n = 20_000;
			for (int i = 0; i < n; i++) {
				long pos = (long) (i % 137) << 38 | (long) (i / 137) << 12 | 64;
				List<PlanoDoLoot.Plano> p = PlanoDoLoot.planejar(c, MUNDO, pos, false);
				for (int k = 0; k < ks.size(); k++) {
					com[k] += p.get(k).tabela() != null ? 1 : 0;
				}
			}
			for (int k = 0; k < ks.size(); k++) {
				double medida = (double) com[k] / n;
				System.out.printf(Locale.ROOT, "[medida] %s %s: a chance %.2f deu %.4f em %d lugares%n", t.nome(), ks.get(k).nome(), ks.get(k).chance(),
						medida, n);
				assertEquals(ks.get(k).chance(), medida, 0.015, t.nome() + " " + ks.get(k).nome());
			}
		}
	}

	@Test
	void oEstadoEsvazia() {
		Compartimento portaMalas = CompartimentosDoVeiculo.de(TipoDeCarro.SEDA, 0).get(0);
		Compartimento portaLuvas = CompartimentosDoVeiculo.de(TipoDeCarro.SEDA, 0).get(1);
		assertEquals("portamalas", portaMalas.nome());
		assertEquals(0.45, PlanoDoLoot.chance(portaMalas, carro(TipoDeCarro.SEDA, 0, -1, -1, 0)), 1e-12, "fechado: a chance do tipo");
		assertEquals(0.0, PlanoDoLoot.chance(portaMalas, carro(TipoDeCarro.SEDA, 0, 2, -1, 0)), 1e-12, "a tampa aberta: o aberto é o vazio");
		assertEquals(0.06, PlanoDoLoot.chance(portaLuvas, carro(TipoDeCarro.SEDA, 0, 2, -1, 0)), 1e-12,
				"a cabine com a tampa aberta: 30 pontos a menos, nunca abaixo de 1/5");
		assertEquals(0.15, PlanoDoLoot.chance(portaMalas, carro(TipoDeCarro.SEDA, 0, 0, -1, 0)), 1e-12, "a porta aberta: 30 pontos a menos");
		assertEquals(0.15, PlanoDoLoot.chance(portaMalas, carro(TipoDeCarro.SEDA, 0, -1, 1, 0)), 1e-12, "a porta faltando: 30 pontos a menos");
		assertEquals(0.06, PlanoDoLoot.chance(portaLuvas, carro(TipoDeCarro.SEDA, 0, 0, -1, 0)), 1e-12, "nunca abaixo de 1/5 da do tipo");
		assertEquals(PlanoDoLoot.CHANCE_DO_DESTROCO, PlanoDoLoot.chance(portaMalas, carro(TipoDeCarro.SEDA, 0, -1, -1, 2)), 1e-12,
				"o destroço: no máximo 7%");
		// o plano: a tampa aberta nunca sorteia a tabela do porta-malas
		for (int i = 0; i < 2000; i++) {
			assertNull(PlanoDoLoot.planejar(carro(TipoDeCarro.SEDA, 0, 2, -1, 0), MUNDO, i * 31L, false).get(0).tabela());
		}
		// a moto: a tampa é o banco
		Compartimento banco = CompartimentosDoVeiculo.de(TipoDeCarro.MOTO, 0).get(0);
		assertEquals(0.0, PlanoDoLoot.chance(banco, carro(TipoDeCarro.MOTO, 0, 2, -1, 0)), 1e-12);
	}

	@Test
	void aSementeEDoLugar() {
		Carro c = carro(TipoDeCarro.VAN, 0, -1, -1, 0);
		List<PlanoDoLoot.Plano> a = PlanoDoLoot.planejar(c, MUNDO, 12345L, true);
		List<PlanoDoLoot.Plano> b = PlanoDoLoot.planejar(c, MUNDO, 12345L, true);
		assertEquals(a, b, "o mesmo mundo e o mesmo lugar: o mesmo plano");
		assertNotEquals(a.get(0).semente(), PlanoDoLoot.planejar(c, MUNDO, 12346L, true).get(0).semente(), "o vizinho, outra semente");
		assertNotEquals(a.get(0).semente(), PlanoDoLoot.planejar(c, MUNDO + 1, 12345L, true).get(0).semente(), "outro mundo, outra semente");
		assertNotEquals(a.get(0).semente(), a.get(1).semente(), "cada compartimento, a sua semente");
		for (PlanoDoLoot.Plano p : a) {
			assertNotNull(p.tabela(), "cheio: todo compartimento com a tabela");
			assertNotEquals(0L, p.semente(), "a semente 0 é a do 'qualquer uma' do jogo");
		}
		// o plano só lê a ficha: a semente do sorteio do carro (que a ficha não guarda) não muda nada
		Carro outro = new Carro(c.tipo(), c.x(), c.z(), c.chao(), c.rumo(), 0, 0, Postura.Apoio.CHAO, c.cor(), -1, 0, 0, 0, -1, -1, 0, 0, 3, 987654321L);
		assertEquals(PlanoDoLoot.planejar(c, MUNDO, 777L, false), PlanoDoLoot.planejar(outro, MUNDO, 777L, false));
	}

	@Test
	void osSaisSaoDaFaixaDaL2() {
		Set<Long> sais = new HashSet<>(List.of(PlanoDoLoot.SAL_DO_LOOT_DOS_VEICULOS, PlanoDoLoot.SAL_DO_TEM_ALGO_DO_VEICULO,
				PlanoDoLoot.SAL_DA_SEMENTE_DO_VEICULO));
		assertEquals(3, sais.size(), "os sais diferentes");
		for (long s : sais) {
			assertEquals(0xA1FA_1200L, s & ~0xFFL, String.format(Locale.ROOT, "0x%X fora da faixa 0xA1FA_12NN (o SaisTest)", s));
		}
	}
}
