package com.devilsden.decoracao.bloco;

import com.devilsden.decoracao.Mobilia;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * O GUARDADO DE DOIS BLOCOS com a VARIANTE desenhada (a Alpha jogável, a R-A2, 19/11/2026): o BlocoGuardadoDuplo com a variante do
 * BlocoMovelDuploComVariante (a mesma chave "variante" no blockstate, as duas metades com a mesma). Hoje nenhum móvel o usa.
 */
public class BlocoGuardadoDuploComVariante extends BlocoGuardadoDuplo {
	public BlocoGuardadoDuploComVariante(Mobilia mobilia, BlockBehaviour.Properties propriedades) {
		super(mobilia, propriedades);
		this.registerDefaultState(this.defaultBlockState().setValue(BlocoMovelComVariante.VARIANTE, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(BlocoMovelComVariante.VARIANTE);
	}

	@Override
	public BlockState estado(int rumo, Mobilia.Estado estado, int variante) {
		return this.estado(rumo, estado).setValue(BlocoMovelComVariante.VARIANTE,
				Math.max(0, Math.min(Math.min(BlocoMovelComVariante.MAXIMO, this.mobilia.variantes() - 1), variante)));
	}
}
