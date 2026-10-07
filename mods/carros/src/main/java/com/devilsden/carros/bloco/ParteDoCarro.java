package com.devilsden.carros.bloco;

import com.devilsden.carros.Carro;
import com.devilsden.carros.Pegada;
import com.devilsden.carros.TipoDeCarro;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Um pedaço do carro (M4a): um bloco invisível com a altura do carro ali (ALTURA, em oitavos), só para a
 * colisão. Quem desenha o carro inteiro é o bloco do meio (BlocoCarro). Quebrar um pedaço quebra o carro
 * todo.
 */
public class ParteDoCarro extends Block {
	public static final IntegerProperty ALTURA = IntegerProperty.create("altura", 1, 8);
	private static final VoxelShape[] FORMAS = new VoxelShape[9];

	static {
		for (int i = 1; i <= 8; i++) {
			FORMAS[i] = Block.box(0, 0, 0, 16, i * 2, 16);
		}
	}

	/** Não deixa um pedaço quebrar o carro de novo enquanto o carro está sendo desmontado. */
	static boolean desmontando;

	public ParteDoCarro(Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(ALTURA, 8));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(ALTURA);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter level, BlockPos pos, CollisionContext contexto) {
		return FORMAS[estado.getValue(ALTURA)];
	}

	@Override
	public RenderShape getRenderShape(BlockState estado) {
		return RenderShape.INVISIBLE;
	}

	@Override
	public void onRemove(BlockState estado, Level level, BlockPos pos, BlockState novo, boolean movido) {
		super.onRemove(estado, level, pos, novo, movido);
		if (!level.isClientSide && !desmontando && !novo.is(this) && !(novo.getBlock() instanceof BlocoCarro)) {
			BlockPos mestre = acharMestre(level, pos);
			if (mestre != null) {
				level.destroyBlock(mestre, false);
			}
		}
	}

	/**
	 * O bloco do meio do veículo a que este pedaço pertence, ou null. Procura nos blocos com ficha (block entities) dos
	 * chunks carregados até o ALCANCE do maior veículo (a locomotiva: 11 blocos), sem limite na altura (o vagão inclinado da
	 * ponte caída, o tombado no barranco). ⛑ 07/10/2026 (M4A1b; a crítica do M4A1, 2.8) — antes, percorria o cubo de ±7 x ±4
	 * x ±7 bloco a bloco: com o alcance da locomotiva seriam 23 x 9 x 23 = 4.761 leituras por pedaço quebrado (e o
	 * getBlockEntity carrega o chunk que não está carregado). Agora: no máximo 4 chunks já carregados, e só os blocos com
	 * ficha deles (getBlockEntitiesPos: os carregados e os que ainda esperam ser criados).
	 */
	static BlockPos acharMestre(Level level, BlockPos pos) {
		int a = TipoDeCarro.ALCANCE;
		for (int cx = (pos.getX() - a) >> 4; cx <= (pos.getX() + a) >> 4; cx++) {
			for (int cz = (pos.getZ() - a) >> 4; cz <= (pos.getZ() + a) >> 4; cz++) {
				LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
				if (chunk == null) {
					continue;
				}
				for (BlockPos p : chunk.getBlockEntitiesPos()) {
					if (Math.abs(p.getX() - pos.getX()) > a || Math.abs(p.getZ() - pos.getZ()) > a) {
						continue;
					}
					BlockEntity e = chunk.getBlockEntity(p);
					if (e instanceof CarroBlockEntity be && ocupa(be.carro(), pos)) {
						return p.immutable();
					}
				}
			}
		}
		return null;
	}

	/** O veículo ocupa o bloco? (uma das células da Pegada dele) */
	static boolean ocupa(Carro c, BlockPos pos) {
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			if (cel.x() == pos.getX() && cel.y() == pos.getY() && cel.z() == pos.getZ()) {
				return true;
			}
		}
		return false;
	}

	/** Tira os pedaços do carro (sem soltar nada). */
	static void desmontar(Level level, Carro c, BlockPos mestre) {
		desmontando = true;
		try {
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				BlockPos p = new BlockPos(cel.x(), cel.y(), cel.z());
				if (!p.equals(mestre) && level.getBlockState(p).getBlock() instanceof ParteDoCarro) {
					level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
				}
			}
		} finally {
			desmontando = false;
		}
	}
}
