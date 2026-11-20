package com.devilsden.carros.bloco;

import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.devilsden.carros.loot.MiudosQueGuardam;
import com.devilsden.ruinas.bloco.Formas;
import com.devilsden.ruinas.loot.Vasculhar;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Um BLOCO MIÚDO dos destroços de avião (M4A2e2, 08/10/2026; o plano do M4A2, 4.3): a mala e a chapa retorcida que o Avioes espalha em
 * volta do avião partido e do destroçado, por último no chunk (Estacionar). A FACING (para onde a frente do modelo olha), a FORMA (de 0 a
 * 2: a mala deitada, de pé ou aberta; a chapa dobrada, enrolada ou rasgada) e a COR (de 0 a 3: a cor da mala; a pintura da chapa, o
 * alumínio ou a branca, de duas em duas). O formato da colisão segue a forma (o de cada forma, desenhado para o norte, girado pela
 * facing). Os modelos e as texturas saem do lab/gera_destrocos.py. Sem item: nasce com o mundo, como o carro.
 */
public class BlocoMiudo extends HorizontalDirectionalBlock {
	public static final IntegerProperty FORMA = IntegerProperty.create("forma", 0, 2);
	public static final IntegerProperty COR = IntegerProperty.create("cor", 0, 3);
	private final Map<Direction, VoxelShape>[] formatos;
	/** A regra do loot (MiudosQueGuardam), lida na primeira vez. */
	@Nullable
	private MiudosQueGuardam.Regra regra;
	private boolean regraLida;

	/** O bloco com o formato de cada forma ('norte': o da forma 0, 1 e 2, desenhado para o norte). */
	@SuppressWarnings("unchecked")
	public BlocoMiudo(BlockBehaviour.Properties propriedades, VoxelShape... norte) {
		super(propriedades);
		this.formatos = new Map[norte.length];
		for (int i = 0; i < norte.length; i++) {
			this.formatos[i] = Formas.nasQuatro(norte[i]);
		}
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(FORMA, 0).setValue(COR, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, FORMA, COR);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		int f = Math.min(estado.getValue(FORMA), this.formatos.length - 1);
		return this.formatos[f].get(estado.getValue(FACING));
	}

	/**
	 * O clique (a L2 da Alpha jogável, o pacote 2, 20/11/2026): o miúdo que guarda (MiudosQueGuardam) se vasculha pelo Vasculhar da L0 (o
	 * clique solta até 3 pilhas e passa à forma aberta, ou marca no anexo do chunk); a forma que já é o vazio pelo desenho responde "Já foi
	 * revirado." sem sortear. O que não guarda deixa a mão fazer o de sempre.
	 */
	@Override
	public InteractionResult use(BlockState estado, Level level, BlockPos pos, Player jogador, InteractionHand mao, BlockHitResult hit) {
		MiudosQueGuardam.Regra r = this.regra();
		if (r == null) {
			return InteractionResult.PASS;
		}
		int forma = estado.getValue(FORMA);
		boolean vazia = r.vazia(forma);
		if (vazia && !level.isClientSide) {
			// o aberto é o vazio: a marca primeiro, e o Vasculhar responde "Já foi revirado." sem sortear
			Vasculhar.marcarComoVasculhado(level, pos);
		}
		BlockState aberta = vazia || r.formaAberta() < 0 ? null : estado.setValue(FORMA, r.formaAberta());
		return Vasculhar.usar(level, pos, jogador, hit, r.tabela(), r.chance(), aberta);
	}

	/** A regra deste miúdo (pelo nome do registro; lida na primeira vez: no construtor o bloco ainda não tem nome), ou null. */
	@Nullable
	public MiudosQueGuardam.Regra regra() {
		if (!this.regraLida) {
			this.regra = MiudosQueGuardam.de(BuiltInRegistries.BLOCK.getKey(this).getPath());
			this.regraLida = true;
		}
		return this.regra;
	}

	/** O estado do miúdo: a forma, a cor e o rumo (0 norte, 1 leste, 2 sul, 3 oeste). */
	public BlockState estado(int forma, int cor, int rumo) {
		Direction d = switch (rumo & 3) {
			case 1 -> Direction.EAST;
			case 2 -> Direction.SOUTH;
			case 3 -> Direction.WEST;
			default -> Direction.NORTH;
		};
		return this.defaultBlockState().setValue(FACING, d).setValue(FORMA, Math.max(0, Math.min(2, forma))).setValue(COR, cor & 3);
	}
}
