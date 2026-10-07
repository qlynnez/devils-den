package com.devilsden.ruinas.bloco;

import java.util.Locale;

import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.estrada.FormasDoTrilho;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O TRILHO (M4A1a): o bloco DONO das retas. Em cada passo do eixo da linha, uma coluna recebe este bloco, e o modelo
 * dele (feito em código, ModelosDosTrilhos) desenha a via inteira, na bitola larga que o dono escolheu em 07/10/2026:
 * os dois trilhos, os dormentes e o lastro de cima, sobre 3 colunas (5 na diagonal). As vizinhas só têm LASTRO.
 *
 * O RUMO é a reta: ao longo de x, a diagonal noroeste-sudeste ((1, 1)), ao longo de z e a nordeste-sudoeste ((−1, 1)),
 * na ordem das formas globais 0 a 3 (FormasDoTrilho). O NIVEL (0 a 7) é o topo do lastro em camadas de 2 px dentro do
 * bloco: com 0, o modelo é só dormentes e trilhos, apoiados no bloco cheio de baixo. O ESTADO tira os trilhos (o
 * trilho arrancado: sobram os dormentes). O DORMENTE é de madeira (as linhas velhas) ou de concreto.
 *
 * A colisão é a caixa do lastro (nenhuma com nível 0: anda-se por cima dos trilhos, como no trilho do jogo); o contorno
 * vai até o topo do trilho. A oclusão também é só a caixa do lastro (com nível 0 o bloco de baixo continua visível). Não
 * solta nada por enquanto: a sucata é o M4c, como a do carro.
 */
public class Trilho extends Block {
	public enum Rumo implements StringRepresentable {
		X("x"), NOROESTE("noroeste"), Z("z"), NORDESTE("nordeste");

		private final String nome;

		Rumo(String nome) {
			this.nome = nome;
		}

		@Override
		public String getSerializedName() {
			return this.nome;
		}

		/** A forma global da reta (FormasDoTrilho): o próprio índice. */
		public int forma() {
			return this.ordinal();
		}
	}

	public enum Estado implements StringRepresentable {
		INTEIRO, SO_DORMENTES;

		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(Locale.ROOT);
		}
	}

	public enum Dormente implements StringRepresentable {
		MADEIRA, CONCRETO;

		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(Locale.ROOT);
		}
	}

	public static final EnumProperty<Rumo> RUMO = EnumProperty.create("rumo", Rumo.class);
	public static final IntegerProperty NIVEL = IntegerProperty.create("nivel", 0, GeometriaDoTrilho.NIVEIS - 1);
	public static final EnumProperty<Estado> ESTADO = EnumProperty.create("estado", Estado.class);
	public static final EnumProperty<Dormente> DORMENTE = EnumProperty.create("dormente", Dormente.class);

	/** A caixa do lastro de cada nível (vazia no 0) e o contorno (até o topo do trilho). */
	static final VoxelShape[] LASTRO = new VoxelShape[GeometriaDoTrilho.NIVEIS];
	static final VoxelShape[] CONTORNO = new VoxelShape[GeometriaDoTrilho.NIVEIS];

	static {
		for (int n = 0; n < GeometriaDoTrilho.NIVEIS; n++) {
			int topo = GeometriaDoTrilho.CAMADA * n;
			LASTRO[n] = n == 0 ? Shapes.empty() : Block.box(0.0, 0.0, 0.0, 16.0, topo, 16.0);
			CONTORNO[n] = Block.box(0.0, 0.0, 0.0, 16.0, topo + GeometriaDoTrilho.TOPO_DO_TRILHO, 16.0);
		}
	}

	public Trilho(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(RUMO, Rumo.X).setValue(NIVEL, 0).setValue(ESTADO, Estado.INTEIRO)
				.setValue(DORMENTE, Dormente.MADEIRA));
	}

	/** O aço da via: picareta, som de metal, chão firme para a Estrada; não solta nada (a sucata é o M4c). */
	public static BlockBehaviour.Properties propriedades() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).requiresCorrectToolForDrops().strength(2.0F, 6.0F)
				.sound(SoundType.METAL).forceSolidOn().noLootTable();
	}

	/**
	 * O estado do bloco dono de uma forma global (FormasDoTrilho): a reta no TRILHO, a corda e a dobra no TRILHO_NA_CURVA.
	 * ⚠ O trilho arrancado ('trilhos' falso) só existe na reta: na curva sobra só o lastro (trilho.md 10), e o
	 * TRILHO_NA_CURVA não tem estado sem trilhos. Pedir a curva sem trilhos lança IllegalArgumentException: quem chama põe
	 * o LASTRO no nível em vez do dono (Camadas; no nível 0, nada: basta o bloco cheio de baixo) (⛑ 07/10/2026, a revisão
	 * da rodada 1b: antes, a curva arrancada saía com os trilhos, sem aviso).
	 */
	public static BlockState estado(int forma, int nivel, boolean trilhos, boolean madeira) {
		Dormente d = madeira ? Dormente.MADEIRA : Dormente.CONCRETO;
		if (FormasDoTrilho.eReta(forma)) {
			return BlocosRuinas.TRILHO.defaultBlockState().setValue(RUMO, Rumo.values()[forma]).setValue(NIVEL, nivel)
					.setValue(ESTADO, trilhos ? Estado.INTEIRO : Estado.SO_DORMENTES).setValue(DORMENTE, d);
		}
		if (!trilhos) {
			throw new IllegalArgumentException("a forma " + forma + " é de curva: arrancada, sobra só o lastro (não há TRILHO_NA_CURVA sem trilhos)");
		}
		return BlocosRuinas.TRILHO_NA_CURVA.defaultBlockState().setValue(TrilhoNaCurva.FORMA, FormasDoTrilho.naCurva(forma))
				.setValue(NIVEL, nivel).setValue(DORMENTE, d);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(RUMO, NIVEL, ESTADO, DORMENTE);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return CONTORNO[estado.getValue(NIVEL)];
	}

	@Override
	public VoxelShape getCollisionShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return LASTRO[estado.getValue(NIVEL)];
	}

	@Override
	public VoxelShape getOcclusionShape(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return LASTRO[estado.getValue(NIVEL)];
	}

	@Override
	public VoxelShape getBlockSupportShape(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return LASTRO[estado.getValue(NIVEL)];
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext contexto) {
		return this.defaultBlockState().setValue(RUMO, contexto.getHorizontalDirection().getAxis() == Direction.Axis.Z ? Rumo.Z : Rumo.X);
	}

	/** Girar 90° troca x com z e as duas diagonais; 180° não muda a linha. */
	@Override
	public BlockState rotate(BlockState estado, Rotation rotacao) {
		if (rotacao == Rotation.CLOCKWISE_90 || rotacao == Rotation.COUNTERCLOCKWISE_90) {
			return estado.setValue(RUMO, switch (estado.getValue(RUMO)) {
				case X -> Rumo.Z;
				case Z -> Rumo.X;
				case NOROESTE -> Rumo.NORDESTE;
				case NORDESTE -> Rumo.NOROESTE;
			});
		}
		return estado;
	}

	/** O espelho troca as duas diagonais; as retas de x e z ficam. */
	@Override
	public BlockState mirror(BlockState estado, Mirror espelho) {
		if (espelho == Mirror.NONE) {
			return estado;
		}
		return estado.setValue(RUMO, switch (estado.getValue(RUMO)) {
			case NOROESTE -> Rumo.NORDESTE;
			case NORDESTE -> Rumo.NOROESTE;
			default -> estado.getValue(RUMO);
		});
	}
}
