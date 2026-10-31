package com.devilsden.decoracao.bloco;

import com.devilsden.decoracao.Mobilia;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * O móvel de DOIS BLOCOS com a VARIANTE desenhada (a base 6, a variante maior: a frente 2A da decoração parte 3, 31/10/2026; a lista §3.1):
 * as duas metades levam a mesma variante (o Mobiliar põe as duas com o mesmo estado; à mão, a cabeceira copia a dos pés). O raio-x da revista
 * (o túnel e a mesa de roletes) é o primeiro; a colcha do quarto de criança e a cama do leito de UTI usam o mesmo. A propriedade é a do
 * BlocoMovelComVariante (a mesma chave "variante" no blockstate); os de dois blocos de antes (as camas, a escada rolante, a sinuca, a mesa
 * cirúrgica) não têm variante e não mudam.
 */
public class BlocoMovelDuploComVariante extends BlocoMovelDuplo {
	public BlocoMovelDuploComVariante(Mobilia mobilia, BlockBehaviour.Properties propriedades) {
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
