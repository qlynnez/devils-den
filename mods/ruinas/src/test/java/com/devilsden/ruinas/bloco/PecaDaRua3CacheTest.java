package com.devilsden.ruinas.bloco;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;

import org.junit.jupiter.api.Test;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O CACHE DAS FORMAS DA PecaDaRua3 (a revisão independente da Alpha, 21/11/2026, o achado 1 confirmado pelo cético): a forma girada era
 * guardada pela VoxelShape do norte, que não tem equals nem hashCode; a peça cuja forma é um lambda que chama o Block.box na hora (sem o
 * memo: o porta_objetos e mais 14) punha uma entrada nova a cada getShape, para sempre. O cache agora é por estado: no máximo uma entrada
 * por estado, e a forma de cada estado é a mesma de antes (a girada da forma do norte).
 */
class PecaDaRua3CacheTest {
	/** O estado do porta-objetos (fechado, aberto): a mesma forma de antes, um Block.box novo a cada chamada. */
	private static final IntegerProperty ESTADO = IntegerProperty.create("estado", 0, 1);

	private static PecaDaRua3 comoOPortaObjetos() {
		return PecaDaRua3.de(BlockBehaviour.Properties.of(), e -> Block.box(3, 2, 10, 13, 12, 16), ESTADO);
	}

	/**
	 * O ANTES, reproduzido (o mecanismo do defeito, para a mesma rodada mostrar o antes e o depois; o código de antes está no commit
	 * 29311c66, com a mesma medida): a cache pela forma do norte, um HashMap cuja chave é a VoxelShape (sem equals nem hashCode), cresce a
	 * cada chamada quando a forma é feita na hora.
	 */
	@Test
	void oCacheDeAntesPelaFormaDoNorteCresciaACadaChamada() {
		java.util.Map<VoxelShape, VoxelShape> deAntes = new java.util.HashMap<>();
		for (int i = 0; i < 1000; i++) {
			VoxelShape norte = Block.box(3, 2, 10, 13, 12, 16);
			deAntes.computeIfAbsent(norte, n -> Formas.girar(n, Direction.EAST));
		}
		System.out.printf(Locale.ROOT, "[medida] o cache de antes (pela forma do norte), 1.000 chamadas do mesmo estado: %d formas%n", deAntes.size());
		assertEquals(1000, deAntes.size(), "o mecanismo do defeito: a VoxelShape nova de cada chamada é uma chave nova");
	}

	@Test
	void milGetShapeDoMesmoEstadoGuardamUmaForma() {
		PecaDaRua3 peca = comoOPortaObjetos();
		BlockState estado = peca.defaultBlockState();
		VoxelShape primeira = peca.getShape(estado, null, BlockPos.ZERO, null);
		for (int i = 0; i < 1000; i++) {
			peca.getShape(estado, null, BlockPos.ZERO, null);
		}
		System.out.printf(Locale.ROOT, "[medida] 1.001 getShape do mesmo estado: %d formas no cache%n", peca.formasGuardadas());
		assertEquals(1, peca.formasGuardadas(), "o cache cresce a cada getShape (o vazamento)");
		assertEquals(primeira.toAabbs(), peca.getShape(estado, null, BlockPos.ZERO, null).toAabbs(), "a forma do mesmo estado mudou");
	}

	@Test
	void cadaEstadoTemNoMaximoUmaFormaEAFormaDeAntes() {
		PecaDaRua3 peca = comoOPortaObjetos();
		int estados = peca.getStateDefinition().getPossibleStates().size();
		for (int volta = 0; volta < 50; volta++) {
			for (BlockState s : peca.getStateDefinition().getPossibleStates()) {
				peca.getShape(s, null, BlockPos.ZERO, null);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] 50 voltas pelos %d estados: %d formas no cache%n", estados, peca.formasGuardadas());
		assertTrue(peca.formasGuardadas() <= estados, "mais formas no cache (" + peca.formasGuardadas() + ") que estados (" + estados + ")");
		// a forma de cada estado é a girada da forma do norte pela FACING (a mesma conta de antes do cache por estado)
		VoxelShape norte = Block.box(3, 2, 10, 13, 12, 16);
		for (BlockState s : peca.getStateDefinition().getPossibleStates()) {
			Direction d = s.getValue(HorizontalDirectionalBlock.FACING);
			assertEquals(Formas.girar(norte, d).toAabbs(), peca.getShape(s, null, BlockPos.ZERO, null).toAabbs(), "a forma de " + s);
		}
	}
}
