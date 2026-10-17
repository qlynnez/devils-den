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
 * A CAÇAMBA VERDE DO COMÉRCIO (a atualização de variação, a frente 1L, 17/10/2026; o pedido do dono de 16/10/2026: "pequenas caçambas verdes
 * na calçada e no meio da rua onde há comércio"): o contêiner plástico de 1.000 L com as quatro rodinhas e a tampa, verde e liso (sem
 * palavra nem marca), de 1 bloco de chão e 20 px de altura (quem põe, o ColetaNoChunk, pede o bloco de cima livre). A FACING é a frente
 * (o lado da tampa que abre). O ESTADO: inteira, gasta (o verde desbotado, os amassados, a tampa entreaberta), tombada (deitada de lado,
 * com a tampa aberta no chão: só na pista) e sem a tampa. Nada aceso (a derretida não entra: a pergunta 10 ao dono). As texturas e os JSON
 * saem do lab/gera_coleta.py. A metálica (cacamba_de_lixo_metalica) fica reservada, fora desta rodada (o corte).
 */
public class Cacamba extends Letreiro {
	public enum Estado implements StringRepresentable {
		INTEIRA("inteira"), GASTA("gasta"), TOMBADA("tombada"), SEM_TAMPA("sem_tampa");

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
	private static final Map<Direction, VoxelShape> DE_PE = Formas.nasQuatro(Block.box(1, 0, 2, 15, 16, 14));
	private static final Map<Direction, VoxelShape> TOMBADA = Formas.nasQuatro(Shapes.or(Block.box(0, 0, 1, 16, 13, 15)));

	public Cacamba(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ESTADO, Estado.INTEIRA));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, ESTADO);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return (estado.getValue(ESTADO) == Estado.TOMBADA ? TOMBADA : DE_PE).get(estado.getValue(FACING));
	}
}
