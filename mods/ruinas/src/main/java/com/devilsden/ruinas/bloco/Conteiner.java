package com.devilsden.ruinas.bloco;

import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * O CONTÊINER do pátio de carga (M4A1b): um bloco da chapa ondulada e enferrujada, de que as pilhas são feitas (cada
 * contêiner tem 6 ou 12 de comprimento, 2 de largura e 2 de altura: PlantaDoTerminal.Pilha, escrito pela Construcao). A
 * COR (seis, desbotadas, a ferrugem escorrendo), a PARTE (o lado, a ponta da porta fechada, a porta aberta, com o escuro de
 * dentro) e a FACING (para onde a ponta da porta olha; no lado, a ondulação do teto atravessa o eixo do contêiner). É uma
 * pilha de blocos, sem BlockEntity: o contêiner que é veículo (na plataforma do vagão e na garra) é o do mod Carros.
 * Colocado à mão, a ponta fica virada para quem colocou.
 */
public class Conteiner extends HorizontalDirectionalBlock {
	/** As cores, desbotadas (os pesos das pilhas estão em PrediosDaFerrovia.PESOS_DAS_CORES, na mesma ordem). */
	public enum Cor implements StringRepresentable {
		AZUL, VERMELHO, VERDE, LARANJA, CINZA, MARROM;

		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(java.util.Locale.ROOT);
		}
	}

	/** A parte: o lado (a chapa ondulada), a porta fechada (as barras da tranca) e a porta aberta. */
	public enum Parte implements StringRepresentable {
		LADO, PORTA, ABERTA;

		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(java.util.Locale.ROOT);
		}
	}

	public static final EnumProperty<Cor> COR = EnumProperty.create("cor", Cor.class);
	public static final EnumProperty<Parte> PARTE = EnumProperty.create("parte", Parte.class);

	public Conteiner(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(COR, Cor.AZUL).setValue(PARTE, Parte.LADO));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, COR, PARTE);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext contexto) {
		return this.defaultBlockState().setValue(FACING, contexto.getHorizontalDirection().getOpposite());
	}
}
