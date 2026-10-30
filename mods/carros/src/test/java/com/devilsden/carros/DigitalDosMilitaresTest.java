package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.militar.BloqueiosMilitares;
import com.devilsden.ruinas.militar.Campanha;
import com.devilsden.ruinas.militar.PlantaDaBase;
import com.devilsden.ruinas.militar.QuedasDeHelicoptero;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * OS VEÍCULOS MILITARES E A FRENTE 2B DA DECORAÇÃO PARTE 3 (30/10/2026; o mínimo que os itens "+2C" pedem ao Carros): a digital dos veículos
 * das bases e dos bloqueios militares dos mundos 11 e 22 (o NaBase, a conta pura), tirada no main antes da frente (15810e67). A PROVA: na
 * regra de antes da frente (Campanha.naRegraDeAntes, num mundo novo), as quatro saem exatas; com a frente, os veículos das BASES ficam os
 * mesmos (a frente não pede veículo novo no núcleo) e só os dos BLOQUEIOS ROMPIDOS mudam (o carro batido na barreira, o caminhão na diagonal,
 * a fila do outro lado). O HELICÓPTERO DA QUEDA no ermo (NaBase.daQueda): o destruído, sem o rotor, no jeito da queda.
 */
class DigitalDosMilitaresTest {
	static final long[] DE_ANTES = {0x779408F4D10D9AFDL, 0x590DCA2ACF7950DAL, 0xEDB3E74E7EFF8249L, 0xDA7714FB8FB56366L};

	static long fnv(String s) {
		long h = 0xcbf29ce484222325L;
		for (byte b : s.getBytes(StandardCharsets.UTF_8)) {
			h ^= b & 0xFF;
			h *= 0x100000001b3L;
		}
		return h;
	}

	/** {as bases do 11, os bloqueios do 11, as bases do 22, os bloqueios do 22}; com 'soNaoRompidos', os bloqueios rompidos ficam de fora. */
	static long[] digitais(boolean soNaoRompidos) {
		long[] d = new long[4];
		int i = 0;
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			BasesDoMundo mundo = BasesDoMundo.de(r);
			StringBuilder bases = new StringBuilder();
			StringBuilder bloqueios = new StringBuilder();
			for (int cx = 0; cx < 16; cx++) {
				for (int cz = 0; cz < 16; cz++) {
					Povoado m = r.povoados().metropoleDaCelula(cx, cz);
					if (m == null) {
						continue;
					}
					PlantaDaBase p = mundo.planta(m);
					if (p != null) {
						bases.append(NaBase.montarDaBase(p)).append('\n');
						if (p.bloqueio() != null) {
							bloqueios.append(NaBase.sortear(p.bloqueio(), r.greide(), r.desgaste())).append('\n');
						}
					}
					for (BloqueiosMilitares.Bloqueio b : mundo.bloqueios(m).lista()) {
						if (!(soNaoRompidos && b.rompido())) {
							bloqueios.append(NaBase.sortear(b, r.greide(), r.desgaste())).append('\n');
						}
					}
				}
			}
			d[i++] = fnv(bases.toString());
			d[i++] = fnv(bloqueios.toString());
		}
		return d;
	}

	@Test
	void naRegraDeAntesOsVeiculosSaoOsDeAntes() {
		long[] d = Campanha.naRegraDeAntes(() -> digitais(false));
		System.out.printf(Locale.ROOT, "[medida] na regra de antes: 0x%016XL 0x%016XL 0x%016XL 0x%016XL%n", d[0], d[1], d[2], d[3]);
		for (int i = 0; i < 4; i++) {
			assertEquals(DE_ANTES[i], d[i], "a digital " + i + " na regra de antes");
		}
	}

	/** Com a frente: as bases iguais; os bloqueios sem os rompidos, iguais aos de antes sem os mesmos (a lista de antes, tirada sem eles). */
	@Test
	void soOsRompidosMudam() {
		long[] d = digitais(false);
		assertEquals(DE_ANTES[0], d[0], "os veículos das bases do 11 mudaram");
		assertEquals(DE_ANTES[2], d[2], "os veículos das bases do 22 mudaram");
		// os bloqueios que não romperam: o mesmo texto com e sem a frente
		long[] semRompidos = digitais(true);
		long[] antesSemRompidos = new long[4];
		int i = 0;
		for (long sal : new long[] {11, 22}) {
			Rodovias novo = ComposicoesTest.mundo(sal);
			Rodovias velho = Campanha.naRegraDeAntes(() -> ComposicoesTest.mundo(sal));
			StringBuilder s = new StringBuilder();
			int rompidos = 0;
			for (int cx = 0; cx < 16; cx++) {
				for (int cz = 0; cz < 16; cz++) {
					Povoado m = novo.povoados().metropoleDaCelula(cx, cz);
					if (m == null) {
						continue;
					}
					PlantaDaBase p = Campanha.naRegraDeAntes(() -> BasesDoMundo.de(velho).planta(m));
					if (p != null && p.bloqueio() != null) {
						s.append(Campanha.naRegraDeAntes(() -> NaBase.sortear(p.bloqueio(), velho.greide(), velho.desgaste()))).append('\n');
					}
					List<BloqueiosMilitares.Bloqueio> agora = BasesDoMundo.de(novo).bloqueios(m).lista();
					List<BloqueiosMilitares.Bloqueio> antes = Campanha.naRegraDeAntes(() -> BasesDoMundo.de(velho).bloqueios(m).lista());
					for (int j = 0; j < antes.size(); j++) {
						if (agora.get(j).rompido()) {
							rompidos++;
							continue;
						}
						BloqueiosMilitares.Bloqueio b = antes.get(j);
						s.append(Campanha.naRegraDeAntes(() -> NaBase.sortear(b, velho.greide(), velho.desgaste()))).append('\n');
					}
				}
			}
			antesSemRompidos[i + 1] = fnv(s.toString());
			System.out.printf(Locale.ROOT, "[medida] o mundo %d: %d bloqueios rompidos; os veículos dos outros iguais aos de antes%n", sal, rompidos);
			assertTrue(rompidos > 0, "nenhum rompido no mundo " + sal);
			i += 2;
		}
		assertEquals(antesSemRompidos[1], semRompidos[1], "os veículos de um bloqueio que não rompeu mudaram (11)");
		assertEquals(antesSemRompidos[3], semRompidos[3], "os veículos de um bloqueio que não rompeu mudaram (22)");
	}

	@Test
	void oCarroBatidoEOHelicopteroDaQueda() {
		Rodovias r = ComposicoesTest.mundo(11);
		BasesDoMundo mundo = BasesDoMundo.de(r);
		int batidos = 0;
		int quedas = 0;
		for (int cx = 0; cx < 16; cx++) {
			for (int cz = 0; cz < 16; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m == null) {
					continue;
				}
				for (BloqueiosMilitares.Bloqueio b : mundo.bloqueios(m).lista()) {
					if (!b.rompido()) {
						continue;
					}
					List<Carro> carros = NaBase.sortear(b, r.greide(), r.desgaste());
					for (BloqueiosMilitares.Veiculo v : b.veiculos()) {
						if (v.batido()) {
							batidos++;
						}
					}
					assertTrue(carros.stream().anyMatch(c -> c.amassado() != 0 && !Militares.militar(c.tipo())), "o rompido sem o carro amassado");
				}
				PlantaDaBase p = mundo.planta(m);
				QuedasDeHelicoptero.Queda q = p == null ? null : QuedasDeHelicoptero.de(r).daBase(p);
				if (q != null) {
					quedas++;
					Carro h = NaBase.daQueda(q);
					assertEquals(TipoDeCarro.HELICOPTERO, h.tipo());
					assertEquals(0, h.extras() & (h.tipo().bit("rotor") | h.tipo().bit("rotor_torto")), "o helicóptero da queda com o rotor");
					assertEquals(q.y() + 1, h.chao(), 1e-9);
					float rol = Math.abs(h.rolagem());
					assertTrue(switch (q.jeito()) {
						case CAPOTADO -> rol == 180;
						case DE_NARIZ -> h.inclinacao() < -20;
						default -> rol == 90;
					}, "o jeito " + q.jeito() + " com a rolagem " + h.rolagem() + " e a inclinação " + h.inclinacao());
					assertTrue(NaBase.perto(r, mundo, q.x(), q.z(), q.x(), q.z()).stream().anyMatch(c -> c.tipo() == TipoDeCarro.HELICOPTERO
							&& Math.abs(c.x() - (q.x() + 0.5)) < 1e-6), "o helicóptero da queda fora do perto");
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o mundo 11: %d carros batidos nos rompidos, %d helicópteros de queda%n", batidos, quedas);
		assertTrue(batidos > 0);
	}
}
