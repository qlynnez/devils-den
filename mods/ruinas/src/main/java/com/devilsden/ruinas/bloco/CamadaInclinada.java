package com.devilsden.ruinas.bloco;

import com.devilsden.ruinas.estrada.CantosDoLastro;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O LASTRO INCLINADO e o CASCALHO INCLINADO (a beira da via, 08/10/2026: o pendente das fotos finais do teste_m4n): as colunas
 * de fora do dono (as vizinhas da coroa e o ombro, de lastro; a berma, de cascalho), no lugar das camadas de 2 em 2 px. O topo
 * passa pelos 4 cantos da coluna (CantosDoLastro), na altura que o plano dá a cada canto pelo lastro contínuo da via: o vizinho
 * divide o canto, e a beira sobe sem degrau junto da laje do dono. Só a geração põe (sem item); quebrado, solta as camadas do
 * bloco base (o lastro ou o cascalho), como as camadas de igual altura.
 *
 * O NÍVEL é o canto mais baixo (1 a 16 px acima do pé do bloco), os CANTOS o padrão dos outros (até CantosDoLastro.SUBIDA px
 * acima). A colisão e o apoio vão até o nível (como o dono: o canto mais alto fica até 2 px acima do pé de quem anda); o
 * contorno, até o canto mais alto. A oclusão é cortada em 15 px (nunca opaco: o modelo, sem a oclusão de ambiente, acende os
 * lados pela posição do bloco), e a luz do céu desce sempre, como no dono (Trilho.propagatesSkylightDown).
 */
public class CamadaInclinada extends Block {
	public static final IntegerProperty NIVEL = IntegerProperty.create("nivel", CantosDoLastro.NIVEL_DE, CantosDoLastro.NIVEL_DE + CantosDoLastro.NIVEIS - 1);
	public static final IntegerProperty CANTOS = IntegerProperty.create("cantos", 0, CantosDoLastro.PADROES - 1);
	private static final VoxelShape[] COLISAO = new VoxelShape[CantosDoLastro.NIVEIS + CantosDoLastro.NIVEL_DE];
	private static final VoxelShape[] OCLUSAO = new VoxelShape[CantosDoLastro.NIVEIS + CantosDoLastro.NIVEL_DE];
	private static final VoxelShape[] CONTORNO = new VoxelShape[CantosDoLastro.NIVEIS + CantosDoLastro.NIVEL_DE + CantosDoLastro.SUBIDA];

	static {
		for (int n = CantosDoLastro.NIVEL_DE; n < COLISAO.length; n++) {
			COLISAO[n] = Block.box(0.0, 0.0, 0.0, 16.0, Math.min(16, n), 16.0);
			OCLUSAO[n] = Block.box(0.0, 0.0, 0.0, 16.0, CantosDoLastro.topoDaOclusao(n), 16.0);
		}
		for (int t = CantosDoLastro.NIVEL_DE; t < CONTORNO.length; t++) {
			CONTORNO[t] = Block.box(0.0, 0.0, 0.0, 16.0, t, 16.0);
		}
	}

	/** O bloco das camadas de mesmo material (o lastro, o cascalho): o que ele solta e o que o creative pega. */
	private final Block base;

	public CamadaInclinada(BlockBehaviour.Properties propriedades, Block base) {
		super(propriedades);
		this.base = base;
		this.registerDefaultState(this.stateDefinition.any().setValue(NIVEL, 16).setValue(CANTOS, 0));
	}

	/** O estado do canto mais baixo 'nivel' (1 a 16 px acima do pé do bloco) com o padrão 'cantos' (CantosDoLastro.padrao). */
	public BlockState estado(int nivel, int cantos) {
		return this.defaultBlockState().setValue(NIVEL, nivel).setValue(CANTOS, cantos);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(NIVEL, CANTOS);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return CONTORNO[CantosDoLastro.topo(estado.getValue(NIVEL), estado.getValue(CANTOS))];
	}

	@Override
	public VoxelShape getCollisionShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return COLISAO[estado.getValue(NIVEL)];
	}

	@Override
	public VoxelShape getBlockSupportShape(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return COLISAO[estado.getValue(NIVEL)];
	}

	@Override
	public VoxelShape getVisualShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return COLISAO[estado.getValue(NIVEL)];
	}

	@Override
	public VoxelShape getOcclusionShape(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return OCLUSAO[estado.getValue(NIVEL)];
	}

	@Override
	public boolean useShapeForLightOcclusion(BlockState estado) {
		return true;
	}

	/** A luz do céu desce sempre, como no dono: a posição do bloco acende os lados do modelo (a luz da via). */
	@Override
	public boolean propagatesSkylightDown(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return true;
	}

	/** Nunca a sombra do bloco cheio na oclusão de ambiente dos vizinhos (o nível 16 tem a colisão cheia). */
	@Override
	public float getShadeBrightness(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return 1.0F;
	}

	@Override
	public ItemStack getCloneItemStack(BlockGetter mundo, BlockPos pos, BlockState estado) {
		return new ItemStack(this.base);
	}
}
