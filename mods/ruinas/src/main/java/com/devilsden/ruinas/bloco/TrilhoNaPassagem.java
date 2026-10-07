package com.devilsden.ruinas.bloco;

import java.util.Locale;

import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.estrada.FormasDoTrilho;

import net.minecraft.core.BlockPos;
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
 * O TRILHO_NA_PASSAGEM (M4A1a): o trilho embutido na pista, na passagem de nível. É o bloco do topo da pista na coluna
 * do dono: o PISO da rodovia (o asfalto lido na própria coluna, ou o painel de concreto e borracha da passagem com
 * painel, a decisão da crítica 2.4) com os boletos embutidos 0,1 px acima dele e o sulco escuro do lado de dentro, na
 * geometria das 76 formas (FORMA é a forma global de FormasDoTrilho; ⚑ contrato salvo no chunk) e na bitola larga. Com
 * METADE, é a laje (a pista de meio bloco). Cheio como o asfalto; sem item e sem soltar nada (a sucata é o M4c).
 */
public class TrilhoNaPassagem extends Block {
	public enum PisoDaPassagem implements StringRepresentable {
		ASFALTO, RACHADO, ARENOSO, EMPOEIRADO, PAINEL;

		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(Locale.ROOT);
		}

		/**
		 * O piso do bloco lido na coluna da pista (a regra da cancela.md 4): o asfalto e as lajes dele, a faixa amarela conta
		 * como o rachado, o painel é a PASSAGEM; outro bloco (o buraco) dá null, e quem chama usa o asfalto do bioma.
		 */
		public static PisoDaPassagem de(Block bloco) {
			if (bloco == BlocosRuinas.ASFALTO || bloco == BlocosRuinas.LAJE_DE_ASFALTO) {
				return ASFALTO;
			}
			if (bloco == BlocosRuinas.ASFALTO_RACHADO || bloco == BlocosRuinas.LAJE_DE_ASFALTO_RACHADO || bloco == BlocosRuinas.ASFALTO_COM_FAIXA) {
				return RACHADO;
			}
			if (bloco == BlocosRuinas.ASFALTO_ARENOSO || bloco == BlocosRuinas.LAJE_DE_ASFALTO_ARENOSO) {
				return ARENOSO;
			}
			if (bloco == BlocosRuinas.ASFALTO_EMPOEIRADO || bloco == BlocosRuinas.LAJE_DE_ASFALTO_EMPOEIRADO) {
				return EMPOEIRADO;
			}
			if (bloco == BlocosRuinas.PASSAGEM || bloco == BlocosRuinas.LAJE_DE_PASSAGEM) {
				return PAINEL;
			}
			return null;
		}

		/** O bloco cheio deste piso (o vizinho da passagem na pista). */
		public Block bloco() {
			return switch (this) {
				case ASFALTO -> BlocosRuinas.ASFALTO;
				case RACHADO -> BlocosRuinas.ASFALTO_RACHADO;
				case ARENOSO -> BlocosRuinas.ASFALTO_ARENOSO;
				case EMPOEIRADO -> BlocosRuinas.ASFALTO_EMPOEIRADO;
				case PAINEL -> BlocosRuinas.PASSAGEM;
			};
		}

		/** A laje deste piso (o vizinho da passagem na pista de meio bloco). */
		public Block laje() {
			return this == PAINEL ? BlocosRuinas.LAJE_DE_PASSAGEM : BlocosRuinas.lajeDe(this.bloco());
		}
	}

	public static final IntegerProperty FORMA = IntegerProperty.create("forma", 0, FormasDoTrilho.TODAS - 1);
	public static final BooleanProperty METADE = BooleanProperty.create("metade");
	public static final EnumProperty<PisoDaPassagem> PISO = EnumProperty.create("piso", PisoDaPassagem.class);
	private static final VoxelShape MEIO = Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);

	public TrilhoNaPassagem(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FORMA, 0).setValue(METADE, false).setValue(PISO, PisoDaPassagem.ASFALTO));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FORMA, METADE, PISO);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return estado.getValue(METADE) ? MEIO : Shapes.block();
	}

	@Override
	public boolean useShapeForLightOcclusion(BlockState estado) {
		return estado.getValue(METADE);
	}
}
