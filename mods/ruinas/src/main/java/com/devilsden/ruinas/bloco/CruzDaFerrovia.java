package com.devilsden.ruinas.bloco;

import net.minecraft.core.BlockPos;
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
 * A cruz da ferrovia (o M4A1a), no alto do mastro da passagem de nível: o X de duas tábuas brancas de borda
 * vermelha, sem palavra nenhuma (a regra "sem palavras, sem país" dos letreiros), desenho nosso. A chapa tem 20
 * pixels (passa 2 de cada lado do bloco e 4 para cima) e fica na frente do mastro; o verso é a chapa cinza
 * enferrujada, recortada igual. Gira em 16 passos (NoMastro), virada para quem chega; o recorte do X é o
 * transparente da textura (camada cutout).
 * - estado: inteira, desbotada (o vermelho virou rosado, o branco encardiu) ou meia (um braço caiu: sobra o "\" e o
 *   parafuso do outro).
 * O mesmo nome dos estados da ficha (FichaDaCancela.Cruz): o mastro deitado desenha este bloco.
 */
public class CruzDaFerrovia extends NoMastro {
	public enum Estado implements StringRepresentable {
		INTEIRA("inteira"), DESBOTADA("desbotada"), MEIA("meia");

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
	private static final VoxelShape CONTORNO = Shapes.or(Block.box(6.0, 0.0, 6.0, 10.0, 9.0, 10.0), Block.box(0.0, 0.0, 0.0, 16.0, 20.0, 16.0));

	public CruzDaFerrovia(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(ROTACAO, 0).setValue(ESTADO, Estado.INTEIRA));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(ROTACAO, ESTADO);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return CONTORNO;
	}
}
