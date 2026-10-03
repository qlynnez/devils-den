package com.devilsden.terra.vulcao;

import org.joml.Vector3f;

import com.devilsden.terra.DevilsDenTerra;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * O fogo verde: "fogo queimando material radioativo" (pedido do dono, 03/10/2026). Funciona como o
 * fogo das almas do jogo: só existe em cima da sua base (a tag devilsden_terra:base_do_fogo_radioativo,
 * a escória radioativa), queima para sempre ali, não se espalha e põe fogo em quem entrar. Solta
 * pó verde além da fumaça. A radiação dele chega com o mod de Radiação (M5).
 */
public class FogoRadioativo extends BaseFireBlock {
	public static final TagKey<Block> BASE = TagKey.create(Registries.BLOCK, DevilsDenTerra.id("base_do_fogo_radioativo"));
	/** O verde das partículas do fogo e da escória. */
	public static final Vector3f VERDE = new Vector3f(0.35F, 1.0F, 0.3F);

	public FogoRadioativo(Properties propriedades) {
		super(propriedades, 2.0F);
	}

	@Override
	public BlockState updateShape(BlockState estado, Direction direcao, BlockState vizinho, LevelAccessor level, BlockPos pos, BlockPos posVizinho) {
		return this.canSurvive(estado, level, pos) ? this.defaultBlockState() : Blocks.AIR.defaultBlockState();
	}

	@Override
	public boolean canSurvive(BlockState estado, LevelReader level, BlockPos pos) {
		return level.getBlockState(pos.below()).is(BASE);
	}

	@Override
	protected boolean canBurn(BlockState estado) {
		return true;
	}

	@Override
	public void animateTick(BlockState estado, Level level, BlockPos pos, RandomSource sorte) {
		super.animateTick(estado, level, pos, sorte);
		if (sorte.nextInt(3) == 0) {
			level.addParticle(new DustParticleOptions(VERDE, 1.0F), pos.getX() + sorte.nextDouble(),
					pos.getY() + 0.4 + sorte.nextDouble() * 0.6, pos.getZ() + sorte.nextDouble(), 0.0, 0.04, 0.0);
		}
	}
}
