package com.devilsden.ruinas.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A PECA COM VARIANTE QUE GUARDA FIOS (a decoração parte 3, a frente 3O, 31/10/2026): a PecaComVariante com o FiosBlockEntity (o do
 * isolador, da cruzeta e da âncora): o TRANSFORMADOR DE POSTE (as quedas das buchas até a cruzeta) e o MOURÃO da cerca da rodovia (os
 * fios de arame farpado até o mourão seguinte). O modelo é o do blockstate (o block entity só desenha os fios, no FiosRenderer).
 */
public class PecaComFios extends PecaComVariante implements EntityBlock {
	public PecaComFios(BlockBehaviour.Properties propriedades, VoxelShape[] contornos, VoxelShape[] colisoes) {
		super(propriedades, contornos, colisoes);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState estado) {
		return new FiosBlockEntity(pos, estado);
	}
}
