package com.devilsden.ruinas.bloco;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.junit.jupiter.api.Test;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O CACHE DAS FORMAS (a revisão independente da Alpha, 21/11/2026; a reverificação: o teste de antes simulava o mapa e passaria com o
 * cache antigo de volta): exercita a CacheDeFormas DE VERDADE, a mesma classe que o PecaDaRua3.getShape usa, sem o jogo (o Block precisa do
 * registro; a peça inteira, em todos os estados, é o GameTestsL3.oCacheDasFormasNaoCresce, no trem). Os estados aqui são objetos simples,
 * como o BlockState (um objeto único por estado); a forma do norte é feita na hora a cada chamada, como o lambda do porta_objetos.
 */
class CacheDeFormasTest {
	/** Um estado: a frente e a variante (o "estado" do porta-objetos, fechado ou aberto). */
	private record Estado(Direction frente, int variante) {
	}

	/** Os 8 estados do porta-objetos: as 4 frentes x fechado e aberto. */
	private static final List<Estado> ESTADOS = List.of(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST).stream()
			.flatMap(d -> java.util.stream.Stream.of(new Estado(d, 0), new Estado(d, 1))).toList();

	/** A forma do porta-objetos (Block.box(3, 2, 10, 13, 12, 16)), feita na hora a cada chamada: uma VoxelShape nova, sem equals. */
	private static VoxelShape portaObjetosNaHora() {
		return Shapes.box(3 / 16.0, 2 / 16.0, 10 / 16.0, 13 / 16.0, 12 / 16.0, 1.0);
	}

	@Test
	void aFormaFeitaNaHoraEUmaChaveNovaACadaVez() {
		VoxelShape a = portaObjetosNaHora();
		VoxelShape b = portaObjetosNaHora();
		assertEquals(a.toAabbs(), b.toAabbs(), "a mesma caixa");
		assertNotEquals(a, b, "a VoxelShape não tem equals: a mesma caixa, outra chave (o defeito do cache pela forma do norte)");
	}

	@Test
	void milChamadasDoMesmoEstadoGuardamUmaFormaFeitaUmaVez() {
		int[] feitas = {0};
		CacheDeFormas<Estado> cache = new CacheDeFormas<>(e -> {
			feitas[0]++;
			return portaObjetosNaHora();
		}, Estado::frente);
		Estado estado = new Estado(Direction.EAST, 0);
		VoxelShape primeira = cache.forma(estado);
		for (int i = 0; i < 1000; i++) {
			assertSame(primeira, cache.forma(estado), "a forma do mesmo estado é a guardada");
		}
		System.out.printf(Locale.ROOT, "[medida] 1.001 chamadas do mesmo estado: %d forma no cache, feita %d vez%n", cache.guardadas(), feitas[0]);
		assertEquals(1, cache.guardadas(), "o cache cresce a cada chamada (o vazamento)");
		assertEquals(1, feitas[0], "a forma do estado feita uma vez");
	}

	@Test
	void todosOsEstadosNoMaximoUmaFormaCadaEAGiradaDeAntes() {
		CacheDeFormas<Estado> cache = new CacheDeFormas<>(e -> portaObjetosNaHora(), Estado::frente);
		for (int volta = 0; volta < 50; volta++) {
			for (Estado e : ESTADOS) {
				cache.forma(e);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] 50 voltas pelos %d estados: %d formas no cache%n", ESTADOS.size(), cache.guardadas());
		assertEquals(ESTADOS.size(), cache.guardadas(), "uma forma por estado");
		for (Estado e : ESTADOS) {
			assertEquals(Formas.girar(portaObjetosNaHora(), e.frente()).toAabbs(), cache.forma(e).toAabbs(), "a forma de " + e + " mudou");
		}
	}

	/** O memo dos Blocos* (a mesma forma do norte para os estados de mesma forma): a mesma girada repartida, uma por frente. */
	@Test
	void aFormaDoMemoERepartidaEntreOsEstados() {
		Map<Integer, VoxelShape> memo = new HashMap<>();
		CacheDeFormas<Estado> cache = new CacheDeFormas<>(e -> memo.computeIfAbsent(e.variante(), v -> portaObjetosNaHora()), Estado::frente);
		for (Estado e : ESTADOS) {
			cache.forma(e);
		}
		assertSame(cache.forma(new Estado(Direction.EAST, 0)), cache.forma(ESTADOS.get(2)), "o mesmo estado, a mesma forma");
		assertEquals(ESTADOS.size(), cache.guardadas(), "uma por estado (as giradas: 4 frentes x 2 formas)");
	}

	@Test
	void semAFormaEOCuboInteiro() {
		CacheDeFormas<Estado> cache = new CacheDeFormas<>(e -> null, Estado::frente);
		assertSame(Shapes.block(), cache.forma(new Estado(Direction.SOUTH, 0)), "a forma null é o cubo inteiro");
	}
}
