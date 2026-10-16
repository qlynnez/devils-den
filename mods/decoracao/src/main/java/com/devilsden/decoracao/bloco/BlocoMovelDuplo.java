package com.devilsden.decoracao.bloco;

import java.util.Locale;

import com.devilsden.decoracao.Mobilia;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * O móvel de DOIS BLOCOS (a cama hospitalar): a PARTE, a cabeceira (encostada na parede) e os pés (à frente dela, no rumo da facing). Cada
 * metade é um bloco: quebrar uma não quebra a outra (o móvel velho, já desmontado). Quem põe as duas é o Mobiliar.
 */
public class BlocoMovelDuplo extends BlocoMovel {
	public enum Parte implements StringRepresentable {
		CABECEIRA, PES;

		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(Locale.ROOT);
		}
	}

	public static final EnumProperty<Parte> PARTE = EnumProperty.create("parte", Parte.class);

	public BlocoMovelDuplo(Mobilia mobilia, BlockBehaviour.Properties propriedades) {
		super(mobilia, propriedades);
		this.registerDefaultState(this.defaultBlockState().setValue(PARTE, Parte.CABECEIRA));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(PARTE);
	}
}
