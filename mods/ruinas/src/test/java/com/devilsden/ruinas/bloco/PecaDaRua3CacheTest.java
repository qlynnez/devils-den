package com.devilsden.ruinas.bloco;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.junit.jupiter.api.Test;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O CACHE DAS FORMAS DA PecaDaRua3 (a revisão independente da Alpha, 21/11/2026, o achado 1 confirmado pelo cético), o MECANISMO, sem o jogo:
 * a forma girada era guardada só pela VoxelShape do norte, que não tem equals nem hashCode; a peça cuja forma faz a caixa na hora (sem o
 * memo: o porta_objetos e mais 14) punha uma entrada nova a cada getShape, para sempre. O cache agora é pelo estado (um objeto único, em
 * número fixo). A peça de verdade (o Block precisa do registro do jogo, que o JUnit não tem) é o GameTestsL3.oCacheDasFormasNaoCresce, no
 * trem: o porta_objetos e as 66 outras PecaDaRua3 do registro.
 */
class PecaDaRua3CacheTest {
	/** A forma do porta-objetos (Block.box(3, 2, 10, 13, 12, 16)), feita na hora como o lambda dele faz: um objeto novo a cada chamada. */
	private static VoxelShape portaObjetosNaHora() {
		return Shapes.box(3 / 16.0, 2 / 16.0, 10 / 16.0, 13 / 16.0, 12 / 16.0, 1.0);
	}

	@Test
	void aFormaFeitaNaHoraEUmaChaveNovaACadaVez() {
		VoxelShape a = portaObjetosNaHora();
		VoxelShape b = portaObjetosNaHora();
		assertEquals(a.toAabbs(), b.toAabbs(), "a mesma caixa");
		assertNotEquals(a, b, "a VoxelShape não tem equals: a mesma caixa, outra chave");
	}

	/** O ANTES (o código de antes está no commit 29311c66): o cache pela forma do norte cresce a cada chamada do mesmo estado. */
	@Test
	void oCacheDeAntesPelaFormaDoNorteCresciaACadaChamada() {
		Map<VoxelShape, VoxelShape> deAntes = new HashMap<>();
		for (int i = 0; i < 1000; i++) {
			deAntes.computeIfAbsent(portaObjetosNaHora(), n -> Formas.girar(n, Direction.EAST));
		}
		System.out.printf(Locale.ROOT, "[medida] o cache de antes (pela forma do norte), 1.000 chamadas do mesmo estado: %d formas%n", deAntes.size());
		assertEquals(1000, deAntes.size(), "o mecanismo do defeito: a VoxelShape nova de cada chamada é uma chave nova");
	}

	/**
	 * O DEPOIS (o mecanismo do PecaDaRua3.getShape de agora): a chave é o estado, um objeto único por estado (aqui, um objeto por estado como
	 * o BlockState): 1.000 chamadas do mesmo estado guardam uma forma, e a forma é a mesma girada de antes.
	 */
	@Test
	void oCachePeloEstadoGuardaUmaFormaPorEstado() {
		Object estado = new Object();
		Map<Object, VoxelShape> porEstado = new ConcurrentHashMap<>();
		int[] feitas = {0};
		for (int i = 0; i < 1000; i++) {
			porEstado.computeIfAbsent(estado, e -> {
				feitas[0]++;
				return Formas.girar(portaObjetosNaHora(), Direction.EAST);
			});
		}
		System.out.printf(Locale.ROOT, "[medida] o cache pelo estado, 1.000 chamadas do mesmo estado: %d forma, feita %d vez%n", porEstado.size(),
				feitas[0]);
		assertEquals(1, porEstado.size(), "uma forma por estado");
		assertEquals(1, feitas[0], "a forma do estado feita uma vez");
		assertEquals(Formas.girar(portaObjetosNaHora(), Direction.EAST).toAabbs(), porEstado.get(estado).toAabbs(), "a mesma girada de antes");
	}
}
