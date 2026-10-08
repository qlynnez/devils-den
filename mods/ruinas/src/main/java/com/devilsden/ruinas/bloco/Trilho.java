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
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O TRILHO (M4A1a): o bloco DONO das retas. Em cada passo do eixo da linha, uma coluna recebe este bloco, e o modelo
 * dele (feito em código, ModelosDosTrilhos) desenha a via inteira, na bitola larga que o dono escolheu em 07/10/2026:
 * os dois trilhos, os dormentes e o lastro de cima, sobre 3 colunas (5 na diagonal). As vizinhas só têm LASTRO.
 *
 * O RUMO é a reta: ao longo de x, a diagonal noroeste-sudeste ((1, 1)), ao longo de z e a nordeste-sudoeste ((−1, 1)),
 * na ordem das formas globais 0 a 3 (FormasDoTrilho). A ALTURA (desde a via contínua, o ajuste do dono de 07/10/2026) é o
 * NÍVEL, o topo do lastro mais baixo das duas bordas do passo (de 2 a 17 px acima do pé do bloco), e a RAMPA, quanto a
 * borda de saída fica acima da de entrada (de −2 a 2 px; GeometriaDoTrilho.altura): o modelo sobe em linha reta de uma
 * borda à outra, e o dono vizinho começa onde este acaba. O ESTADO tira os trilhos (o trilho arrancado: sobram os
 * dormentes). O DORMENTE é de madeira (as linhas velhas) ou de concreto.
 *
 * A colisão é a caixa do lastro até o nível (anda-se por cima dos trilhos, como no trilho do jogo); o contorno vai até o
 * topo do trilho na borda mais alta. A oclusão também é só a caixa do lastro. Não solta nada por enquanto: a sucata é o
 * M4c, como a do carro.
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
	/** O nível e a rampa do dono da reta (GeometriaDoTrilho.altura(false, nivel, rampa)): 80 valores. */
	public static final IntegerProperty ALTURA = IntegerProperty.create("altura", 0, GeometriaDoTrilho.alturas(false) - 1);
	public static final EnumProperty<Estado> ESTADO = EnumProperty.create("estado", Estado.class);
	public static final EnumProperty<Dormente> DORMENTE = EnumProperty.create("dormente", Dormente.class);

	/** A caixa do lastro e o contorno (até o topo do trilho na borda mais alta) de cada altura, na reta [0] e na curva [1]. */
	static final VoxelShape[][] LASTRO = new VoxelShape[2][];
	static final VoxelShape[][] CONTORNO = new VoxelShape[2][];

	static {
		for (int k = 0; k < 2; k++) {
			boolean curva = k == 1;
			int n = GeometriaDoTrilho.alturas(curva);
			LASTRO[k] = new VoxelShape[n];
			CONTORNO[k] = new VoxelShape[n];
			for (int a = 0; a < n; a++) {
				int nivel = GeometriaDoTrilho.nivelDaAltura(curva, a), rampa = GeometriaDoTrilho.rampaDaAltura(curva, a);
				LASTRO[k][a] = lastro(nivel);
				CONTORNO[k][a] = Block.box(0.0, 0.0, 0.0, 16.0, Math.min(24, nivel + Math.abs(rampa) + GeometriaDoTrilho.TOPO_DO_TRILHO), 16.0);
			}
		}
	}

	/** A caixa do lastro (a colisão e a oclusão) de um dono de nível n px (até o bloco cheio). */
	static VoxelShape lastro(int nivel) {
		return Block.box(0.0, 0.0, 0.0, 16.0, Math.min(16, nivel), 16.0);
	}

	public Trilho(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(RUMO, Rumo.X).setValue(ALTURA, GeometriaDoTrilho.altura(false, 16, 0)).setValue(ESTADO, Estado.INTEIRO)
				.setValue(DORMENTE, Dormente.MADEIRA));
	}

	/** O aço da via: picareta, som de metal, chão firme para a Estrada; não solta nada (a sucata é o M4c). */
	public static BlockBehaviour.Properties propriedades() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).requiresCorrectToolForDrops().strength(2.0F, 6.0F)
				.sound(SoundType.METAL).forceSolidOn().noLootTable();
	}

	/**
	 * O estado do bloco dono de uma forma global (FormasDoTrilho): a reta no TRILHO, a corda e a dobra no TRILHO_NA_CURVA,
	 * com o nível (2 a 17 px: GeometriaDoTrilho.nivelDoDono) e a rampa (px, saída − entrada: até 2 na reta, 1 na curva).
	 * ⚠ O trilho arrancado ('trilhos' falso) só existe na reta: na curva sobra só o lastro (trilho.md 10), e o
	 * TRILHO_NA_CURVA não tem estado sem trilhos. Pedir a curva sem trilhos lança IllegalArgumentException: quem chama põe
	 * o LASTRO em camadas em vez do dono (⛑ 07/10/2026, a revisão da rodada 1b: antes, a curva arrancada saía com os
	 * trilhos, sem aviso).
	 */
	public static BlockState estado(int forma, int nivel, int rampa, boolean trilhos, boolean madeira) {
		Dormente d = madeira ? Dormente.MADEIRA : Dormente.CONCRETO;
		if (FormasDoTrilho.eReta(forma)) {
			return BlocosRuinas.TRILHO.defaultBlockState().setValue(RUMO, Rumo.values()[forma]).setValue(ALTURA, GeometriaDoTrilho.altura(false, nivel, rampa))
					.setValue(ESTADO, trilhos ? Estado.INTEIRO : Estado.SO_DORMENTES).setValue(DORMENTE, d);
		}
		if (!trilhos) {
			throw new IllegalArgumentException("a forma " + forma + " é de curva: arrancada, sobra só o lastro (não há TRILHO_NA_CURVA sem trilhos)");
		}
		return BlocosRuinas.TRILHO_NA_CURVA.defaultBlockState().setValue(TrilhoNaCurva.FORMA, FormasDoTrilho.naCurva(forma))
				.setValue(TrilhoNaCurva.ALTURA, GeometriaDoTrilho.altura(true, nivel, rampa)).setValue(DORMENTE, d);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(RUMO, ALTURA, ESTADO, DORMENTE);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return CONTORNO[0][estado.getValue(ALTURA)];
	}

	@Override
	public VoxelShape getCollisionShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return LASTRO[0][estado.getValue(ALTURA)];
	}

	@Override
	public VoxelShape getOcclusionShape(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return LASTRO[0][estado.getValue(ALTURA)];
	}

	@Override
	public VoxelShape getBlockSupportShape(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return LASTRO[0][estado.getValue(ALTURA)];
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
