package com.devilsden.ruinas.bloco;

import java.util.Locale;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * As peças do desenho da cancela (o M4A1a): a caixa do mecanismo, o contrapeso e os gomos da lança (a listrada, a
 * ponta com o refletor e a ponta partida, cada uma também desbotada). Não tem item e nunca é posta no mundo: o
 * CancelaRenderer desenha os modelos dela, girados em qualquer ângulo, em volta do pé (o bloco cancela). Os nomes
 * são os de PoseDaCancela.Peca.
 */
public class PecaDaCancela extends Block {
	public enum Parte implements StringRepresentable {
		CAIXA, CONTRAPESO, LANCA, LANCA_DESBOTADA, PONTA, PONTA_DESBOTADA, PARTIDA, PARTIDA_DESBOTADA;

		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(Locale.ROOT);
		}
	}

	public static final EnumProperty<Parte> PARTE = EnumProperty.create("parte", Parte.class);

	public PecaDaCancela(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(PARTE, Parte.LANCA));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(PARTE);
	}
}
