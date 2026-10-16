package com.devilsden.ruinas.bloco;

import java.util.Map;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A PORTA DO COFRE do banco, redonda e aberta (a ressalva 5 do dono, 17/10/2026; proposta do agente): o disco de aço de 2 m (2 × 2
 * blocos) e meio metro de grosso, com os pinos da tranca na borda, o volante no meio e a dobradiça. Fica em pé, de lado para a parede do
 * cofre (aberta a 90 graus). A FACING é para onde a face de fora olha; a PARTE (0 a 3) é o quarto do disco: a coluna (0 ou 1, andando para
 * a direita da FACING girada: o leste quando a frente é o norte) mais 2 na fileira de cima. A Construcao acha a parte pela vizinhança no
 * desenho; à mão, a peça põe as quatro (se couberem). Os modelos e as texturas saem do lab/gera_comercio.py.
 */
public class PortaDoCofre extends Letreiro {
	public static final IntegerProperty PARTE = IntegerProperty.create("parte", 0, 3);
	/** O disco no quadro do norte: o meio (16, 16) dos 32 × 32 px das quatro partes, o raio e a espessura (z de 4 a 12). */
	public static final double RAIO = 15.5;
	public static final double Z0 = 4;
	public static final double Z1 = 12;
	@SuppressWarnings("unchecked")
	private static final Map<Direction, VoxelShape>[] FORMATOS = new Map[4];

	static {
		for (int parte = 0; parte < 4; parte++) {
			int col = parte & 1;
			int fila = parte >> 1;
			VoxelShape s = Shapes.empty();
			// faixas de 2 px na altura: a largura do círculo em cada uma, cortada no bloco da parte
			for (int y = 0; y < 16; y += 2) {
				double meioY = fila * 16 + y + 1 - 16;
				double meiaLargura = Math.sqrt(Math.max(0, RAIO * RAIO - meioY * meioY));
				double x0 = Math.max(col * 16, 16 - meiaLargura) - col * 16;
				double x1 = Math.min(col * 16 + 16, 16 + meiaLargura) - col * 16;
				if (x1 - x0 >= 0.5) {
					s = Shapes.or(s, Block.box(x0, y, Z0, x1, y + 2, Z1));
				}
			}
			FORMATOS[parte] = Formas.nasQuatro(s);
		}
	}

	public PortaDoCofre(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PARTE, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, PARTE);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return FORMATOS[estado.getValue(PARTE)].get(estado.getValue(FACING));
	}

	/** O rumo da coluna 0 para a 1 (a direita da frente girada: o leste quando a frente é o norte). */
	public static Direction direitaDa(Direction frente) {
		return frente.getClockWise();
	}

	/** À mão: a peça posta é a parte 0; as outras três entram se o lugar delas está livre. */
	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState estado, @Nullable LivingEntity quem, ItemStack item) {
		Direction direita = direitaDa(estado.getValue(FACING));
		BlockPos[] outras = {pos.relative(direita), pos.above(), pos.relative(direita).above()};
		for (BlockPos p : outras) {
			if (!level.getBlockState(p).canBeReplaced()) {
				return;
			}
		}
		for (int k = 0; k < 3; k++) {
			level.setBlock(outras[k], estado.setValue(PARTE, k + 1), 3);
		}
	}
}
