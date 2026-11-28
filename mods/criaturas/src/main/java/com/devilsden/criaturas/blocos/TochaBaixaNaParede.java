package com.devilsden.criaturas.blocos;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A TOCHA BAIXA na parede (a D5 da J4): a mesma chama baixa da {@link TochaBaixa}, na ponta da tocha inclinada (o deslocamento da
 * {@code WallTorchBlock} do jogo, um pouco mais baixo: a chama encolheu). O nome é o da do chão (a {@code WallTorchBlock} pediria o do item,
 * e ela não tem item).
 */
public class TochaBaixaNaParede extends WallTorchBlock {
	private final Block doChao;

	public TochaBaixaNaParede(Properties propriedades, ParticleOptions chama, Block doChao) {
		super(propriedades, chama);
		this.doChao = doChao;
	}

	@Override
	public String getDescriptionId() {
		return this.doChao.getDescriptionId();
	}

	@Override
	public void animateTick(BlockState estado, Level level, BlockPos pos, RandomSource r) {
		Direction fora = estado.getValue(FACING).getOpposite();
		TochaBaixa.baixa(level, pos.getX() + 0.5 + 0.27 * fora.getStepX(), pos.getY() + 0.86, pos.getZ() + 0.5 + 0.27 * fora.getStepZ(),
				this.flameParticle, r);
	}
}
