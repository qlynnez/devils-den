package com.devilsden.ruinas.bloco;

import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A PLACA DE SEGURANÇA, só com o pictograma (a decoração parte 3, a frente 3O, 31/10/2026; a lista 3.6, IN 23; nenhuma letra: a regra do
 * dono): a chapa de 12 × 12 px. A FORMA é o pictograma (0 o triângulo amarelo com o raio, 1 o capacete, 2 a bota, 3 a luva e 4 o protetor
 * auricular no círculo azul, 5 a seta no quadrado verde, 6 a mão com a barra no círculo vermelho, 7 o retângulo branco com o raio vermelho e
 * o triângulo, o da alta tensão); a VARIANTE, o estado (0 inteira, 1 desbotada, 2 furada de bala, 3 torta, presa por um parafuso); o
 * SUPORTE, onde ela está: na PAREDE (a chapa encostada na face de trás do bloco), no ALAMBRADO (a chapa 6 px além da face de trás, presa na
 * tela ou no mourão do bloco vizinho) ou caída no CHAO. A frente (FACING) olha para quem lê. Sem colisão: a placa não segura ninguém.
 */
public class PlacaDeSeguranca extends PecaComVariante {
	public enum Suporte implements StringRepresentable {
		PAREDE, ALAMBRADO, CHAO;

		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(java.util.Locale.ROOT);
		}
	}

	public static final EnumProperty<Suporte> SUPORTE = EnumProperty.create("suporte", Suporte.class);
	private static final Map<Direction, VoxelShape> NA_PAREDE = Formas.nasQuatro(Block.box(2, 2, 15, 14, 14, 16));
	private static final Map<Direction, VoxelShape> NO_ALAMBRADO = Formas.nasQuatro(Block.box(2, 2, 14, 14, 14, 16));
	private static final Map<Direction, VoxelShape> NO_CHAO = Formas.nasQuatro(Block.box(2, 0, 2, 14, 1, 14));

	public PlacaDeSeguranca(BlockBehaviour.Properties propriedades) {
		super(propriedades, new VoxelShape[] {Block.box(2, 2, 15, 14, 14, 16)}, new VoxelShape[] {Shapes.empty()});
		this.registerDefaultState(this.defaultBlockState().setValue(SUPORTE, Suporte.PAREDE));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(SUPORTE);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		Map<Direction, VoxelShape> m = switch (estado.getValue(SUPORTE)) {
			case PAREDE -> NA_PAREDE;
			case ALAMBRADO -> NO_ALAMBRADO;
			case CHAO -> NO_CHAO;
		};
		return m.get(estado.getValue(FACING));
	}

	@Override
	public VoxelShape getCollisionShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return Shapes.empty();
	}
}
