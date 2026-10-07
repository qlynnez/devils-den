package com.devilsden.ruinas.bloco;

import java.util.Locale;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * O AZULEJO das paredes das estações do metrô (M4A1c): os ladrilhos esmaltados, com o rejunte escuro e a sujeira de
 * décadas sem limpeza. A COR é a da cidade (branco, creme ou cinza: cada metrópole tem a sua); RACHADO tem as peças
 * trincadas e as que caíram, mostrando o reboco. Colocado à mão, sai branco e inteiro.
 */
public class Azulejo extends Block {
	public enum Cor implements StringRepresentable {
		BRANCO, CREME, CINZA;

		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(Locale.ROOT);
		}
	}

	public static final EnumProperty<Cor> COR = EnumProperty.create("cor", Cor.class);
	public static final BooleanProperty RACHADO = BooleanProperty.create("rachado");

	public Azulejo(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(COR, Cor.BRANCO).setValue(RACHADO, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(COR, RACHADO);
	}
}
