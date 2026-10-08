package com.devilsden.carros.bloco;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.carros.Carro;
import com.devilsden.carros.Montagem;
import com.devilsden.carros.Pegada;
import com.devilsden.carros.TipoDeCarro;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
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
 * todo. Do avião (M4A2a), quebrar um pedaço tira só a SEÇÃO dona dele (o plano do M4A2, P5): cada célula do avião tem um dono só (a
 * crítica, 4; Montagem.ganha: o de mais raios na coluna, e no empate a ordem menor), e o desmontar não apaga a célula de outra seção.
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
	 * getBlockEntity carrega o chunk que não está carregado). Agora: só os chunks já carregados, e só os blocos com ficha deles
	 * (getBlockEntitiesPos: os carregados e os que ainda esperam ser criados). ⛑ 08/10/2026 (M4A2a; o plano do M4A2, 1): com o
	 * alcance 11, a janela de 23 blocos toca até 3 chunks por eixo, ou seja, 9 chunks (o comentário dizia 4).
	 * Do avião, entre as seções que têm a célula fica a dona (Montagem.ganha), a mesma regra da geração.
	 */
	static BlockPos acharMestre(Level level, BlockPos pos) {
		List<CarroBlockEntity> achados = blocosComFicha(level, pos.getX(), pos.getZ(), TipoDeCarro.ALCANCE);
		BlockPos melhor = null;
		int raiosMelhor = -1;
		int ordemMelhor = Integer.MAX_VALUE;
		for (CarroBlockEntity be : achados) {
			Carro c = be.carro();
			if (!ocupa(c, pos)) {
				continue;
			}
			if (!c.tipo().aviao()) {
				// o carro (o de antes): o primeiro que tem a célula
				return be.getBlockPos().immutable();
			}
			int raios = Pegada.raios(c, pos.getX(), pos.getZ());
			if (melhor == null || Montagem.ganha(raios, ordemDe(be), raiosMelhor, ordemMelhor)) {
				melhor = be.getBlockPos().immutable();
				raiosMelhor = raios;
				ordemMelhor = ordemDe(be);
			}
		}
		return melhor;
	}

	/** A ordem da seção no avião (a sem grupo fica por último no desempate). */
	private static int ordemDe(CarroBlockEntity be) {
		return be.ordem() < 0 ? Integer.MAX_VALUE : be.ordem();
	}

	/** Os blocos com ficha dos chunks carregados a até 'alcance' (x, z) do ponto. */
	private static List<CarroBlockEntity> blocosComFicha(Level level, int x, int z, int alcance) {
		List<CarroBlockEntity> saida = new ArrayList<>();
		for (int cx = (x - alcance) >> 4; cx <= (x + alcance) >> 4; cx++) {
			for (int cz = (z - alcance) >> 4; cz <= (z + alcance) >> 4; cz++) {
				LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
				if (chunk == null) {
					continue;
				}
				for (BlockPos p : chunk.getBlockEntitiesPos()) {
					if (Math.abs(p.getX() - x) > alcance || Math.abs(p.getZ() - z) > alcance) {
						continue;
					}
					if (chunk.getBlockEntity(p) instanceof CarroBlockEntity be) {
						saida.add(be);
					}
				}
			}
		}
		return saida;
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

	/**
	 * Tira os pedaços do carro (sem soltar nada). Da seção de avião ('ordem' a dela, ou -1), só as células que são dela: a célula que
	 * uma seção vizinha também tem e que é da vizinha (Montagem.ganha) fica.
	 */
	static void desmontar(Level level, Carro c, BlockPos mestre, int ordem) {
		List<CarroBlockEntity> vizinhas = new ArrayList<>();
		if (c.tipo().aviao()) {
			for (CarroBlockEntity be : blocosComFicha(level, mestre.getX(), mestre.getZ(), 2 * TipoDeCarro.ALCANCE + 1)) {
				if (!be.getBlockPos().equals(mestre) && be.carro().tipo().aviao()) {
					vizinhas.add(be);
				}
			}
		}
		int minha = ordem < 0 ? Integer.MAX_VALUE : ordem;
		desmontando = true;
		try {
			for (int[] cel : Pegada.celulasComRaios(c)) {
				BlockPos p = new BlockPos(cel[0], cel[1], cel[2]);
				if (p.equals(mestre) || !(level.getBlockState(p).getBlock() instanceof ParteDoCarro)) {
					continue;
				}
				if (deOutra(vizinhas, p, cel[4], minha)) {
					continue;
				}
				level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
			}
		} finally {
			desmontando = false;
		}
	}

	/** A célula é de outra seção (uma vizinha que a tem e ganha dela)? */
	private static boolean deOutra(List<CarroBlockEntity> vizinhas, BlockPos p, int meusRaios, int minhaOrdem) {
		for (CarroBlockEntity be : vizinhas) {
			Carro o = be.carro();
			if (ocupa(o, p) && Montagem.ganha(Pegada.raios(o, p.getX(), p.getZ()), ordemDe(be), meusRaios, minhaOrdem)) {
				return true;
			}
		}
		return false;
	}
}
