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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A LIXEIRA DE METAL NA FRENTE DA CASA (a atualização de variação, a frente 1L, 17/10/2026; o pedido do dono de 16/10/2026: "lixeiras nas
 * casas, como as do Brasil mesmo, que são estruturas metálicas na frente das casas"): o cesto de ferro no poste, na calçada, com a FACING
 * olhando para a rua. Três modelos, um bloco cada (BlocosDaColeta): a SUSPENSA (o cesto aramado redondo no poste), a DE GRADE (o cesto
 * retangular de grade no poste) e a COM TAMPA (a caixa de grade com a tampa de chapa, em dois pés). O ESTADO: inteira, torta (o poste
 * dobrado 22,5°), caída (o poste quebrado e o cesto no chão, junto do pé) e só o poste (o cesto sumiu); a FERRUGEM de 1 a 3, como a dos
 * veículos (em ponto, linha e escorrido: a lição da pele de onça); CHEIA, com a sacola dentro. O modelo passa de 16 px (até 21): quem põe
 * (o ColetaNoChunk) pede o bloco de cima livre. As texturas e os JSON saem do lab/gera_coleta.py.
 */
public class Lixeira extends Letreiro {
	public enum Estado implements StringRepresentable {
		INTEIRA("inteira"), TORTA("torta"), CAIDA("caida"), SO_POSTE("so_poste");

		private final String nome;

		Estado(String nome) {
			this.nome = nome;
		}

		@Override
		public String getSerializedName() {
			return this.nome;
		}
	}

	public static final EnumProperty<Estado> ESTADO = EnumProperty.create("estado", Estado.class);
	public static final IntegerProperty FERRUGEM = IntegerProperty.create("ferrugem", 1, 3);
	public static final BooleanProperty CHEIA = BooleanProperty.create("cheia");
	/** De pé: o poste no meio e o cesto em cima (cortado em 16 px: a colisão não passa do bloco). */
	private static final Map<Direction, VoxelShape> DE_PE = Formas.nasQuatro(Shapes.or(Block.box(7, 0, 7, 9, 12, 9), Block.box(2, 11, 3, 14, 16, 13)));
	/** Torta: o poste e o cesto inclinados para a rua; a caixa cobre os dois. */
	private static final Map<Direction, VoxelShape> TORTA = Formas.nasQuatro(Shapes.or(Block.box(7, 0, 6, 9, 10, 9), Block.box(2, 9, 0, 14, 16, 11)));
	/** Caída: o toco do poste e o cesto deitado no chão, para a rua. */
	private static final Map<Direction, VoxelShape> CAIDA = Formas.nasQuatro(Shapes.or(Block.box(7, 0, 7, 9, 5, 9), Block.box(2, 0, 0, 14, 7, 7)));
	/** Só o poste. */
	private static final Map<Direction, VoxelShape> POSTE = Formas.nasQuatro(Block.box(7, 0, 7, 9, 14, 9));

	public Lixeira(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ESTADO, Estado.INTEIRA).setValue(FERRUGEM, 1)
				.setValue(CHEIA, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, ESTADO, FERRUGEM, CHEIA);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		Direction frente = estado.getValue(FACING);
		return switch (estado.getValue(ESTADO)) {
			case INTEIRA -> DE_PE.get(frente);
			case TORTA -> TORTA.get(frente);
			case CAIDA -> CAIDA.get(frente);
			case SO_POSTE -> POSTE.get(frente);
		};
	}
}
