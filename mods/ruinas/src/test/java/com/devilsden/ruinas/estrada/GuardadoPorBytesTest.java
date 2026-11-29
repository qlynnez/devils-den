package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

/**
 * O GUARDADO POR BYTES (a revisão da B1 da rota nova, 28/11/2026): as provas do LRU e do contrato das threads que as 87 digitais não dão
 * (quase nenhuma passa por uma saída). Cada prova enche o guardado ACIMA do orçamento: abaixo dele, um peso quebrado (o weigher que pesa 1)
 * passaria em todas.
 */
class GuardadoPorBytesTest {
	private static byte[] conta(long chave) {
		byte[] b = new byte[64 << 10];
		Arrays.fill(b, (byte) (chave * 31 + 7));
		b[0] = (byte) chave;
		return b;
	}

	/** O LRU solta pelo orçamento, o pedido por último fica, e o que saiu volta igual em valor (outro objeto). */
	@Test
	void oLruSoltaPeloOrcamentoEOQueVoltaEIgual() {
		GuardadoPorBytes<Long, byte[]> g = new GuardadoPorBytes<>("a prova", 1 << 20, b -> b.length);
		byte[] primeiro = g.guardar(0L, () -> conta(0));
		for (long k = 1; k < 160; k++) {
			long chave = k;
			g.guardar(chave, () -> conta(chave));
		}
		assertTrue(g.bytes() <= g.orcamento(), "o peso guardado " + g.bytes() + " passou do orçamento " + g.orcamento());
		assertTrue(g.saidas() > 0 && g.tamanho() < 160, "o LRU não soltou: " + g.saidas() + " saídas, " + g.tamanho() + " guardados");
		assertNotNull(g.get(159L), "o pedido por último ficou");
		assertEquals(null, g.get(0L), "o mais velho saiu");
		byte[] refeito = g.guardar(0L, () -> conta(0));
		assertNotSame(primeiro, refeito, "o que saiu é refeito");
		assertArrayEquals(primeiro, refeito, "o refeito é igual em valor");
		g.esquecer();
		assertEquals(0, g.saidas(), "o esquecer recomeça a conta das saídas");
	}

	/** Um peso quebrado (o Guava pesando cada valor como 1) não solta nada: a mesma conferência reprova. */
	@Test
	void oPesoQuebradoReprova() {
		GuardadoPorBytes<Long, byte[]> quebrado = new GuardadoPorBytes<>("a prova quebrada", 1 << 20, b -> 1);
		long somaDeVerdade = 0;
		for (long k = 0; k < 160; k++) {
			long chave = k;
			somaDeVerdade += quebrado.guardar(chave, () -> conta(chave)).length;
		}
		assertEquals(0, quebrado.saidas(), "o peso 1 não solta nada");
		assertTrue(somaDeVerdade > quebrado.orcamento(), "o que ficou passa do orçamento em bytes de verdade: o peso quebrado se vê pelo bytes");
	}

	/** Os volumes de verdade (o mundo 11): num orçamento pequeno, os que saem voltam iguais célula a célula. */
	@Test
	void osVolumesQueSaemVoltamIguais() {
		Rodovias r = HashDeAntes.comTudo();
		Povoado cidade = HashDeAntes.cidades(r).get(0);
		Planta planta = cidade.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(cidade) : r.planta(cidade);
		List<Predio> predios = planta.predios().subList(0, Math.min(120, planta.predios().size()));
		GuardadoPorBytes<Long, Volume> g = new GuardadoPorBytes<>("os volumes da prova", 256 << 10, PesoDosGuardados::volume);
		List<Long> antes = new ArrayList<>();
		for (Predio p : predios) {
			antes.add(digital(g.guardar(p.semente(), () -> Arquiteto.projetar(p, planta.explosoes(), r.naQueda(p)))));
		}
		assertTrue(g.saidas() > 0 && g.bytes() <= g.orcamento(), "a prova pede saídas: " + g.saidas() + ", " + g.bytes() + " bytes");
		for (int i = 0; i < predios.size(); i++) {
			Predio p = predios.get(i);
			assertEquals(antes.get(i), digital(g.guardar(p.semente(), () -> Arquiteto.projetar(p, planta.explosoes(), r.naQueda(p)))),
					"o volume do prédio " + p.semente() + " refeito igual");
		}
	}

	/** A digital de um volume: as medidas, cada célula (a peça e o rumo) e as marcas. */
	static long digital(Volume v) {
		long h = 1469598103934665603L;
		h = (h ^ v.largura) * 1099511628211L;
		h = (h ^ v.altura) * 1099511628211L;
		h = (h ^ v.profundidade) * 1099511628211L;
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					h = (h ^ v.em(x, y, z).ordinal()) * 1099511628211L;
					h = (h ^ v.rumo(x, y, z)) * 1099511628211L;
				}
			}
		}
		for (List<Volume.Marca> l : List.of(v.marcas(), v.numeros(), v.colados())) {
			for (Volume.Marca m : l) {
				h = (h ^ m.hashCode()) * 1099511628211L;
			}
		}
		return h;
	}

	/** A conta que pede o mesmo guardado reprova na hora (outra chave, a mesma chave, e o ciclo entre guardados), com o guardado cheio. */
	@Test
	void aContaQuePedeOMesmoGuardadoReprovaSemTravar() {
		GuardadoPorBytes<Long, byte[]> g = new GuardadoPorBytes<>("a prova do contrato", 1 << 20, b -> b.length);
		for (long k = 0; k < 40; k++) {
			long chave = k;
			g.guardar(chave, () -> conta(chave));
		}
		assertTimeoutPreemptively(Duration.ofSeconds(10), () -> {
			IllegalStateException outra = assertThrows(IllegalStateException.class, () -> g.guardar(100L, () -> g.guardar(101L, () -> conta(101))));
			assertTrue(outra.getMessage().contains("a prova do contrato"), outra.getMessage());
			assertThrows(IllegalStateException.class, () -> g.guardar(102L, () -> g.guardar(102L, () -> conta(102))));
			GuardadoPorBytes<Long, byte[]> h = new GuardadoPorBytes<>("a outra prova", 1 << 20, b -> b.length);
			assertThrows(IllegalStateException.class, () -> g.guardar(103L, () -> h.guardar(1L, () -> g.guardar(104L, () -> conta(104)))));
		});
		assertEquals(null, g.get(100L), "a conta que reprovou não ficou guardada");
	}

	/** A conta pode pedir OUTRO guardado (sem ciclo). */
	@Test
	void aContaPodePedirOutroGuardado() {
		GuardadoPorBytes<Long, byte[]> plantas = new GuardadoPorBytes<>("as plantas da prova", 1 << 20, b -> b.length);
		GuardadoPorBytes<Long, byte[]> sinais = new GuardadoPorBytes<>("os sinais da prova", 1 << 20, b -> b.length);
		byte[] s = sinais.guardar(1L, () -> plantas.guardar(1L, () -> conta(1)).clone());
		assertArrayEquals(conta(1), s);
		assertNotNull(plantas.get(1L));
	}

	/** No guardar, N threads pedindo a mesma chave: a conta roda uma vez e todas recebem o mesmo objeto. */
	@Test
	void aContaRodaUmaVezPorChave() throws Exception {
		GuardadoPorBytes<Long, byte[]> g = new GuardadoPorBytes<>("a prova das threads", 1 << 20, b -> b.length);
		AtomicInteger contas = new AtomicInteger();
		CountDownLatch largada = new CountDownLatch(1);
		byte[][] recebidos = new byte[8][];
		List<Thread> ts = new ArrayList<>();
		for (int i = 0; i < recebidos.length; i++) {
			int n = i;
			Thread t = new Thread(() -> {
				try {
					largada.await();
				} catch (InterruptedException e) {
					return;
				}
				recebidos[n] = g.guardar(7L, () -> {
					contas.incrementAndGet();
					try {
						Thread.sleep(50);
					} catch (InterruptedException e) {
						Thread.currentThread().interrupt();
					}
					return conta(7);
				});
			});
			t.start();
			ts.add(t);
		}
		largada.countDown();
		for (Thread t : ts) {
			t.join(10_000);
		}
		assertEquals(1, contas.get(), "a conta rodou uma vez");
		for (byte[] b : recebidos) {
			assertSame(recebidos[0], b, "todas receberam o mesmo objeto");
		}
	}

	/** No guardarSeNaoTem, a conta é feita fora (pode rodar duas vezes) e todas recebem o que ficou guardado. */
	@Test
	void oGuardarSeNaoTemDevolveOQueFicou() {
		GuardadoPorBytes<Long, byte[]> g = new GuardadoPorBytes<>("a prova do putIfAbsent", 1 << 20, b -> b.length);
		byte[] primeiro = g.guardarSeNaoTem(5L, conta(5));
		byte[] segundo = g.guardarSeNaoTem(5L, conta(5));
		assertSame(primeiro, segundo, "a segunda conta recebe a que ficou");
	}

	/** A exceção da conta sai sem o embrulho do Guava, e a conta que devolve null reprova. */
	@Test
	void aExcecaoSaiComoSaia() {
		GuardadoPorBytes<Long, byte[]> g = new GuardadoPorBytes<>("a prova das exceções", 1 << 20, b -> b.length);
		IllegalArgumentException r = new IllegalArgumentException("a conta caiu");
		assertSame(r, assertThrows(IllegalArgumentException.class, () -> g.guardar(1L, () -> {
			throw r;
		})));
		AssertionError e = new AssertionError("o erro da conta");
		assertSame(e, assertThrows(AssertionError.class, () -> g.guardar(2L, () -> {
			throw e;
		})));
		assertThrows(NullPointerException.class, () -> g.guardar(3L, () -> null));
	}
}
