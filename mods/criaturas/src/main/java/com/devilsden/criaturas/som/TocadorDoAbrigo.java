package com.devilsden.criaturas.som;

import com.devilsden.criaturas.goals.abrigo.SonsDoAbrigo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Os sons do ABRIGO com os da V6 (a costura de 20/11/2026; o contrato da V4, pacote 2: {@code SonsDoAbrigo.trocar}, sem mexer nas metas).
 * O que é da criatura (o roer, o estalo molhado; o arranhar) sai das tomadas gravadas ({@link SonsDaCriatura#roer},
 * {@link SonsDaCriatura#arranhar}, com o golpe no material do bloco por referência por baixo); o que é do mundo (a batida e o rangido da porta,
 * a terra, o cavar, a fogueira) fica o som do jogo do {@link SonsDoAbrigo#PROVISORIO}, que é dele.
 */
final class TocadorDoAbrigo implements SonsDoAbrigo.Tocador {
	private static final SonsDoAbrigo.Tocador MUNDO = SonsDoAbrigo.PROVISORIO;

	@Override
	public void roer(Level level, BlockPos pos, BlockState estado) {
		SonsDaCriatura.roer(level, pos, estado);
	}

	@Override
	public void arranhar(Level level, BlockPos pos, BlockState estado) {
		SonsDaCriatura.arranhar(level, pos, estado);
	}

	@Override
	public void bater(Level level, BlockPos pos, BlockState estado) {
		MUNDO.bater(level, pos, estado);
	}

	@Override
	public void rangido(Level level, BlockPos pos) {
		MUNDO.rangido(level, pos);
	}

	@Override
	public void terra(Level level, BlockPos pos) {
		MUNDO.terra(level, pos);
	}

	@Override
	public void cavar(Level level, BlockPos pos) {
		MUNDO.cavar(level, pos);
	}

	@Override
	public void apagar(Level level, BlockPos pos) {
		MUNDO.apagar(level, pos);
	}

	@Override
	public void lenha(Level level, BlockPos pos) {
		MUNDO.lenha(level, pos);
	}
}
