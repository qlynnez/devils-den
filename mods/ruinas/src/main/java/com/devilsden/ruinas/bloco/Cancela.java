package com.devilsden.ruinas.bloco;

import com.devilsden.ruinas.estrada.FichaDaCancela;

import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O pé da cancela da passagem de nível (o M4A1a; a decisão do dono de 07/10/2026, D5: "A lança pode ser desenhada
 * em qualquer ângulo, pois fica mais bonita assim"). O bloco é o pedaço de baixo do mastro (o cano de 4 pixels com
 * a base); guarda a ficha (CancelaBlockEntity) e, a partir dela, o cliente desenha a caixa do mecanismo, o
 * contrapeso e a lança listrada em qualquer rumo e altura, o pedaço que caiu e o mastro deitado (CancelaRenderer).
 * O que é desenhado é cenário: não se quebra nem se pega; quebrar o pé apaga o desenho.
 * - estado: inteira (o pé com a caixa e a lança) ou toco (o mastro partido na base: sem caixa).
 * Posta com a mão, a lança fica abaixada, para a direita de quem pôs.
 */
public class Cancela extends BaseEntityBlock {
	public enum Estado implements StringRepresentable {
		INTEIRA("inteira"), TOCO("toco");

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
	private static final VoxelShape INTEIRA = Shapes.or(Block.box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0), Block.box(4.0, 0.0, 4.0, 12.0, 2.0, 12.0));
	private static final VoxelShape TOCO = Shapes.or(Block.box(6.0, 0.0, 6.0, 10.0, 5.0, 10.0), Block.box(4.0, 0.0, 4.0, 12.0, 2.0, 12.0));

	public Cancela(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(ESTADO, Estado.INTEIRA));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(ESTADO);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return estado.getValue(ESTADO) == Estado.TOCO ? TOCO : INTEIRA;
	}

	/** O pé é um modelo de bloco comum (o BaseEntityBlock esconde o modelo, como se só o desenho contasse). */
	@Override
	public RenderShape getRenderShape(BlockState estado) {
		return RenderShape.MODEL;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState estado) {
		return new CancelaBlockEntity(pos, estado);
	}

	/** Posta com a mão: a lança abaixada, de 3,5 blocos, para a direita de quem pôs (o rumo de quem olha + 90). */
	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState estado, LivingEntity quem, ItemStack item) {
		super.setPlacedBy(level, pos, estado, quem, item);
		if (!level.isClientSide && quem != null && level.getBlockEntity(pos) instanceof CancelaBlockEntity be) {
			be.guardar(FichaDaCancela.abaixada(quem.getYRot() + 90, 3.5F));
		}
	}

	@Override
	public boolean isPathfindable(BlockState estado, BlockGetter mundo, BlockPos pos, PathComputationType tipo) {
		return false;
	}
}
