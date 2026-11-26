package com.devilsden.criaturas.blocos;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;

/** A TOCHA QUEIMADA na parede (a D3 da J4): o toco inclinado, com a face, sem chama nem fumaça; o nome é o da do chão. */
public class TochaQueimadaNaParede extends WallTorchBlock {
	private final Block doChao;

	public TochaQueimadaNaParede(Properties propriedades, Block doChao) {
		super(propriedades, ParticleTypes.SMOKE);
		this.doChao = doChao;
	}

	@Override
	public String getDescriptionId() {
		return this.doChao.getDescriptionId();
	}

	@Override
	public void animateTick(BlockState estado, Level level, BlockPos pos, RandomSource r) {
	}
}
