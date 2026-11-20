package com.devilsden.decoracao.bloco;

import com.devilsden.decoracao.Mobilia;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * O GUARDADO com a VARIANTE desenhada (a base 6, a variante maior: a frente 2A da decoração parte 3, 31/10/2026; a lista §3.1): o mesmo
 * guardado (o inventário pelo tamanho do móvel, a tela do tamanho) com o desenho por variante. Publicado para as frentes seguintes (o armário do soldado, o baú de
 * madeira crua); os guardados de antes não têm variante e não mudam. A propriedade é a do BlocoMovelComVariante.
 */
public class BlocoGuardadoComVariante extends BlocoGuardado {
	public BlocoGuardadoComVariante(Mobilia mobilia, BlockBehaviour.Properties propriedades) {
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
