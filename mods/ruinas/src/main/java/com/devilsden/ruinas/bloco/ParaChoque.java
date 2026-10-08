package com.devilsden.ruinas.bloco;

import com.devilsden.ruinas.estrada.GeometriaDoTrilho;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Caixa;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Peca;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O PARA_CHOQUE (M4A1a): o fim da via, no fim das linhas dos pátios e dos ramais. É o dono do passo seguinte ao último
 * trilho: o modelo (feito em código, GeometriaDoTrilho.doParaChoque) desenha os dormentes e os trilhos que acabam, os dois
 * postes sobre os trilhos e a viga atravessada, na altura do engate. RUMO (0 a 7, de 45 em 45 graus a partir de +x,
 * girando para +z) é para onde o trem pararia: a via chega do lado oposto. A ALTURA a (0 a 7) põe o topo do lastro, plano,
 * em 2 + 2a px (GeometriaDoTrilho.nivelDoParaChoque: o fim da via é sempre plano, no pátio e na plataforma do ramal, de 2
 * em 2 px); o DORMENTE como no TRILHO.
 * A colisão é a viga e os postes (passam para as colunas dos lados, os postes até 6 px e a viga até 12, como a cerca
 * passa para cima); na diagonal, a viga vira uma caixa no meio do bloco.
 */
public class ParaChoque extends Block {
	public static final IntegerProperty RUMO = IntegerProperty.create("rumo", 0, 7);
	public static final IntegerProperty ALTURA = IntegerProperty.create("altura", 0, GeometriaDoTrilho.ALTURAS_DO_PARA_CHOQUE - 1);
	private static final VoxelShape[][] FORMA = new VoxelShape[8][GeometriaDoTrilho.ALTURAS_DO_PARA_CHOQUE];
	private static final VoxelShape[] LASTRO = new VoxelShape[GeometriaDoTrilho.ALTURAS_DO_PARA_CHOQUE];
	/** A oclusão: a caixa do lastro cortada em 15 px (a altura 7, 16 px, deixaria o bloco opaco e o modelo escuro). */
	static final VoxelShape[] OCLUSAO = new VoxelShape[GeometriaDoTrilho.ALTURAS_DO_PARA_CHOQUE];

	static {
		for (int n = 0; n < GeometriaDoTrilho.ALTURAS_DO_PARA_CHOQUE; n++) {
			LASTRO[n] = Trilho.lastro(GeometriaDoTrilho.nivelDoParaChoque(n));
			OCLUSAO[n] = Trilho.oclusao(GeometriaDoTrilho.nivelDoParaChoque(n));
		}
		for (int r = 0; r < 8; r++) {
			for (int n = 0; n < GeometriaDoTrilho.ALTURAS_DO_PARA_CHOQUE; n++) {
				VoxelShape s = LASTRO[n];
				for (Caixa c : GeometriaDoTrilho.doParaChoque(r, n)) {
					if (c.peca() == Peca.POSTE || c.peca() == Peca.VIGA) {
						s = Shapes.or(s, caixa(c, r % 2 == 1 && c.peca() == Peca.VIGA));
					}
				}
				FORMA[r][n] = s.optimize();
			}
		}
	}

	public ParaChoque(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(RUMO, 0).setValue(ALTURA, 7).setValue(Trilho.DORMENTE,
				Trilho.Dormente.MADEIRA));
	}

	/** A caixa alinhada que cobre a peça (vista de cima, pelos cantos); a viga diagonal fica no meio do bloco. */
	private static VoxelShape caixa(Caixa c, boolean noMeio) {
		double y1 = c.y0() + c.altura();
		if (noMeio) {
			return Block.box(4.0, c.y0(), 4.0, 12.0, y1, 12.0);
		}
		double x0 = Double.MAX_VALUE, x1 = -Double.MAX_VALUE, z0 = Double.MAX_VALUE, z1 = -Double.MAX_VALUE;
		for (double[] p : c.cantos()) {
			x0 = Math.min(x0, p[0]);
			x1 = Math.max(x1, p[0]);
			z0 = Math.min(z0, p[1]);
			z1 = Math.max(z1, p[1]);
		}
		return Block.box(x0, c.y0(), z0, x1, y1, z1);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(RUMO, ALTURA, Trilho.DORMENTE);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return FORMA[estado.getValue(RUMO)][estado.getValue(ALTURA)];
	}

	@Override
	public VoxelShape getOcclusionShape(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return OCLUSAO[estado.getValue(ALTURA)];
	}

	/** Virado para onde o jogador olha: a viga fica de frente para ele, a via vem dele. */
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext contexto) {
		float yaw = contexto.getRotation();
		double x = -Mth.sin(yaw * Mth.DEG_TO_RAD), z = Mth.cos(yaw * Mth.DEG_TO_RAD);
		int rumo = Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(z, x)) / 45.0), 8);
		return this.defaultBlockState().setValue(RUMO, rumo);
	}
}
