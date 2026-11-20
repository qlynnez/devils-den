package com.devilsden.ruinas.bloco;

import java.util.Locale;

import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SonsDosMateriais;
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
 * dormentes) ou os trilhos e os dormentes (SO_LASTRO, 08/10/2026: o trecho que ficou só com o lastro guarda o dono e a laje
 * da via contínua, sem degrau contra os vizinhos; antes, ali ficavam as camadas de 2 em 2 px). O DORMENTE é de madeira (as
 * linhas velhas) ou de concreto (no so_lastro não aparece).
 *
 * A colisão é a caixa do lastro até o nível (anda-se por cima dos trilhos, como no trilho do jogo); o contorno vai até o
 * topo do trilho na borda mais alta. A oclusão é a caixa do lastro cortada em 15 px (GeometriaDoTrilho.topoDaOclusao): com
 * o nível 16 ou 17 ela seria o bloco cheio, o jogo trataria o dono como opaco (luz 0 na posição dele) e o modelo sairia
 * escuro. Não solta nada por enquanto: a sucata é o M4c, como a do carro.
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

	/**
	 * O estado da via no dono da reta. ⚑ Só se acrescenta no fim (o nome fica salvo no chunk). SO_LASTRO (08/10/2026): sem os
	 * trilhos e sem os dormentes, só a laje do lastro da via contínua (GeometriaDoTrilho.soOLastro). Na curva não há o
	 * SO_DORMENTES, e o só o lastro é o DORMENTE nenhum do TRILHO_NA_CURVA.
	 */
	public enum Estado implements StringRepresentable {
		INTEIRO, SO_DORMENTES, SO_LASTRO;

		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(Locale.ROOT);
		}
	}

	/**
	 * O dormente. NENHUM (08/10/2026) só existe no TRILHO_NA_CURVA (TrilhoNaCurva.DORMENTE): a curva só com o lastro. O TRILHO
	 * e o PARA_CHOQUE usam o {@link #DORMENTE}, só de madeira e de concreto.
	 */
	public enum Dormente implements StringRepresentable {
		MADEIRA, CONCRETO, NENHUM;

		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(Locale.ROOT);
		}
	}

	public static final EnumProperty<Rumo> RUMO = EnumProperty.create("rumo", Rumo.class);
	/** O nível e a rampa do dono da reta (GeometriaDoTrilho.altura(false, nivel, rampa)): 80 valores. */
	public static final IntegerProperty ALTURA = IntegerProperty.create("altura", 0, GeometriaDoTrilho.alturas(false) - 1);
	public static final EnumProperty<Estado> ESTADO = EnumProperty.create("estado", Estado.class);
	/** O dormente do TRILHO e do PARA_CHOQUE: madeira ou concreto (o NENHUM é só da curva). */
	public static final EnumProperty<Dormente> DORMENTE = EnumProperty.create("dormente", Dormente.class, Dormente.MADEIRA, Dormente.CONCRETO);

	/**
	 * A caixa do lastro (a colisão e o apoio), a da oclusão (cortada em 15 px: nunca opaca) e o contorno (até o topo do
	 * trilho na borda mais alta; só com o lastro, até a borda mais alta do lastro) de cada altura, na reta [0] e na curva [1].
	 */
	static final VoxelShape[][] LASTRO = new VoxelShape[2][];
	static final VoxelShape[][] OCLUSAO = new VoxelShape[2][];
	static final VoxelShape[][] CONTORNO = new VoxelShape[2][];
	static final VoxelShape[][] CONTORNO_DO_LASTRO = new VoxelShape[2][];

	static {
		for (int k = 0; k < 2; k++) {
			boolean curva = k == 1;
			int n = GeometriaDoTrilho.alturas(curva);
			LASTRO[k] = new VoxelShape[n];
			OCLUSAO[k] = new VoxelShape[n];
			CONTORNO[k] = new VoxelShape[n];
			CONTORNO_DO_LASTRO[k] = new VoxelShape[n];
			for (int a = 0; a < n; a++) {
				int nivel = GeometriaDoTrilho.nivelDaAltura(curva, a), rampa = GeometriaDoTrilho.rampaDaAltura(curva, a);
				LASTRO[k][a] = lastro(nivel);
				OCLUSAO[k][a] = oclusao(nivel);
				CONTORNO[k][a] = Block.box(0.0, 0.0, 0.0, 16.0, GeometriaDoTrilho.topoDoContorno(nivel, rampa), 16.0);
				CONTORNO_DO_LASTRO[k][a] = Block.box(0.0, 0.0, 0.0, 16.0, GeometriaDoTrilho.topoDoContornoDoLastro(nivel, rampa), 16.0);
			}
		}
	}

	/** A caixa do lastro (a colisão e o apoio) de um dono de nível n px (até o bloco cheio). */
	static VoxelShape lastro(int nivel) {
		return Block.box(0.0, 0.0, 0.0, 16.0, Math.min(16, nivel), 16.0);
	}

	/**
	 * A caixa da oclusão de um dono de nível n px: a do lastro cortada em GeometriaDoTrilho.TOPO_DA_OCLUSAO, nunca o bloco
	 * cheio (⛑ 07/10/2026, a revisão da via contínua: o nível 16 ou 17 deixava o dono opaco e o modelo escuro).
	 */
	static VoxelShape oclusao(int nivel) {
		return Block.box(0.0, 0.0, 0.0, 16.0, GeometriaDoTrilho.topoDaOclusao(nivel), 16.0);
	}

	public Trilho(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(RUMO, Rumo.X).setValue(ALTURA, GeometriaDoTrilho.altura(false, 16, 0)).setValue(ESTADO, Estado.INTEIRO)
				.setValue(DORMENTE, Dormente.MADEIRA));
	}

	/** O aço da via: picareta, o som do aço pesado (a S0), chão firme para a Estrada; não solta nada (a sucata é o M4c). */
	public static BlockBehaviour.Properties propriedades() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).requiresCorrectToolForDrops().strength(2.0F, 6.0F)
				.sound(SonsDosMateriais.tipo(Material.ACO_PESADO)).forceSolidOn().noLootTable();
	}

	/**
	 * O estado do bloco dono de uma forma global (FormasDoTrilho): a reta no TRILHO, a corda e a dobra no TRILHO_NA_CURVA,
	 * com o nível (2 a 17 px: GeometriaDoTrilho.nivelDoDono), a rampa (px, saída − entrada: até 2 na reta, 1 na curva) e o
	 * estado da via. SO_LASTRO (08/10/2026): na reta, o ESTADO so_lastro; na curva, o DORMENTE nenhum (TrilhoNaCurva.DORMENTE).
	 * ⚠ Só os dormentes (SO_DORMENTES) só existe na reta: na curva arrancada sobra só o lastro (trilho.md 10). Pedir a curva
	 * com SO_DORMENTES lança IllegalArgumentException (⛑ 07/10/2026, a revisão da rodada 1b: antes, a curva arrancada saía
	 * com os trilhos, sem aviso); quem chama pede o SO_LASTRO.
	 */
	public static BlockState estado(int forma, int nivel, int rampa, Estado estado, boolean madeira) {
		Dormente d = madeira ? Dormente.MADEIRA : Dormente.CONCRETO;
		if (FormasDoTrilho.eReta(forma)) {
			return BlocosRuinas.TRILHO.defaultBlockState().setValue(RUMO, Rumo.values()[forma]).setValue(ALTURA, GeometriaDoTrilho.altura(false, nivel, rampa))
					.setValue(ESTADO, estado).setValue(DORMENTE, d);
		}
		if (estado == Estado.SO_DORMENTES) {
			throw new IllegalArgumentException("a forma " + forma + " é de curva: arrancada, sobra só o lastro (não há TRILHO_NA_CURVA só com os dormentes)");
		}
		return BlocosRuinas.TRILHO_NA_CURVA.defaultBlockState().setValue(TrilhoNaCurva.FORMA, FormasDoTrilho.naCurva(forma))
				.setValue(TrilhoNaCurva.ALTURA, GeometriaDoTrilho.altura(true, nivel, rampa))
				.setValue(TrilhoNaCurva.DORMENTE, estado == Estado.SO_LASTRO ? Dormente.NENHUM : d);
	}

	/** O mesmo, com ou sem os trilhos (sem: SO_DORMENTES, só na reta). */
	public static BlockState estado(int forma, int nivel, int rampa, boolean trilhos, boolean madeira) {
		return estado(forma, nivel, rampa, trilhos ? Estado.INTEIRO : Estado.SO_DORMENTES, madeira);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(RUMO, ALTURA, ESTADO, DORMENTE);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return (estado.getValue(ESTADO) == Estado.SO_LASTRO ? CONTORNO_DO_LASTRO : CONTORNO)[0][estado.getValue(ALTURA)];
	}

	@Override
	public VoxelShape getCollisionShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return LASTRO[0][estado.getValue(ALTURA)];
	}

	@Override
	public VoxelShape getOcclusionShape(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return OCLUSAO[0][estado.getValue(ALTURA)];
	}

	@Override
	public VoxelShape getBlockSupportShape(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return LASTRO[0][estado.getValue(ALTURA)];
	}

	/**
	 * A luz do céu desce sempre pelo dono, como pelo ar (a luz da via, ⛑ 07/10/2026). O jogo a seguraria quando o contorno é o
	 * bloco cheio (GeometriaDoTrilho.topoDoContorno em 16 px: o nível 13 plano, o 12 com 1 px de rampa, o 11 com 2), e a
	 * posição do dono, de onde o modelo tira a luz das faces (GeometriaDoTrilho.inclinarParaALuz), ficaria com 14 a céu aberto
	 * em vez de 15: um bloco mais escuro a cada 16 px de rampa. Nos outros estados o jogo já a deixava descer (o contorno
	 * passa do bloco ou não chega ao topo dele): só esses mudam.
	 */
	@Override
	public boolean propagatesSkylightDown(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return true;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext contexto) {
		return this.defaultBlockState().setValue(RUMO, contexto.getHorizontalDirection().getAxis() == Direction.Axis.Z ? Rumo.Z : Rumo.X);
	}

	/**
	 * Girar 90° troca x com z e as duas diagonais; a rampa (saída − entrada no +u da forma) troca de sinal quando o +u
	 * girado aponta para o −u da reta nova, sempre no giro de 180° (FormasDoTrilho.retaTransformada): o lado alto da via
	 * fica onde estava (⛑ 07/10/2026, a revisão da via contínua: antes, o trecho girado descia onde subia).
	 */
	@Override
	public BlockState rotate(BlockState estado, Rotation rotacao) {
		return switch (rotacao) {
			case CLOCKWISE_90 -> transformar(estado, FormasDoTrilho.GIRO_HORARIO);
			case COUNTERCLOCKWISE_90 -> transformar(estado, FormasDoTrilho.GIRO_ANTI_HORARIO);
			case CLOCKWISE_180 -> transformar(estado, FormasDoTrilho.MEIA_VOLTA);
			default -> estado;
		};
	}

	/** O espelho troca as duas diagonais (as retas de x e z ficam) e acerta o sinal da rampa como o giro. */
	@Override
	public BlockState mirror(BlockState estado, Mirror espelho) {
		return switch (espelho) {
			case LEFT_RIGHT -> transformar(estado, FormasDoTrilho.ESPELHO_EM_Z);
			case FRONT_BACK -> transformar(estado, FormasDoTrilho.ESPELHO_EM_X);
			default -> estado;
		};
	}

	/** O estado levado pela matriz (x, z) do mundo: o rumo novo e a rampa com o sinal da reta nova; o nível fica. */
	private static BlockState transformar(BlockState estado, int[] matriz) {
		int[] r = FormasDoTrilho.retaTransformada(estado.getValue(RUMO).forma(), matriz);
		int a = estado.getValue(ALTURA);
		int nivel = GeometriaDoTrilho.nivelDaAltura(false, a), rampa = GeometriaDoTrilho.rampaDaAltura(false, a);
		return estado.setValue(RUMO, Rumo.values()[r[0]]).setValue(ALTURA, GeometriaDoTrilho.altura(false, nivel, r[1] * rampa));
	}
}
