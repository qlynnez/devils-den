package com.devilsden.decoracao.bloco;

import java.util.Locale;

import com.devilsden.decoracao.GuardaDaMobilia;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.ruinas.loot.Vasculhar;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * O móvel de DOIS BLOCOS (a cama hospitalar): a PARTE, a cabeceira (encostada na parede) e os pés (à frente dela, no rumo da facing). Cada
 * metade é um bloco: quebrar uma não quebra a outra (o móvel velho, já desmontado). No mundo, quem põe as duas é o Mobiliar; à mão, o
 * item põe as duas (os pés onde se clica, a cabeceira um bloco adiante, como a cama do jogo). Só a cabeceira solta o item (o loot). O
 * vasculhável posto à mão nasce com a cabeceira marcada como "já revirada" (a L1, 21/11/2026: o lugar do sorteio do UsoDaMobilia).
 */
public class BlocoMovelDuplo extends BlocoMovel {
	public enum Parte implements StringRepresentable {
		CABECEIRA, PES;

		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(Locale.ROOT);
		}
	}

	public static final EnumProperty<Parte> PARTE = EnumProperty.create("parte", Parte.class);

	public BlocoMovelDuplo(Mobilia mobilia, BlockBehaviour.Properties propriedades) {
		super(mobilia, propriedades);
		this.registerDefaultState(this.defaultBlockState().setValue(PARTE, Parte.CABECEIRA));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(PARTE);
	}

	@Nullable
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext contexto) {
		// os pés no bloco clicado, olhando para quem põe; a cabeceira um bloco adiante, no rumo do olhar
		Direction olhar = contexto.getHorizontalDirection();
		BlockPos cabeceira = contexto.getClickedPos().relative(olhar);
		Level level = contexto.getLevel();
		if (!level.getBlockState(cabeceira).canBeReplaced(contexto) || !level.getWorldBorder().isWithinBounds(cabeceira)) {
			return null;
		}
		return this.defaultBlockState().setValue(FACING, olhar.getOpposite()).setValue(PARTE, Parte.PES);
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState estado, @Nullable LivingEntity quem, ItemStack item) {
		super.setPlacedBy(level, pos, estado, quem, item);
		if (!level.isClientSide && estado.getValue(PARTE) == Parte.PES) {
			// a cabeceira fica atrás dos pés (os pés = a cabeceira + a FACING)
			BlockPos cabeceira = pos.relative(estado.getValue(FACING).getOpposite());
			level.setBlock(cabeceira, estado.setValue(PARTE, Parte.CABECEIRA), 3);
			// o vasculhável posto à mão nasce "já revirado" NA CABECEIRA (o conserto da revisão independente da Alpha, 21/11/2026): o gancho da
			// L0 (o Vasculhar.registrar) marca o lugar clicado, que aqui é o dos PÉS, e o UsoDaMobilia sorteia e marca na cabeceira. Só o jogador
			// passa por aqui (o Mobiliar põe o do mundo pelo setBlock): nenhuma digital muda. A prova: o GameTestsL1 da esteira posta à mão.
			if (GuardaDaMobilia.jeito(this.mobilia) == GuardaDaMobilia.Jeito.VASCULHAR) {
				Vasculhar.marcarComoVasculhado(level, cabeceira);
			}
		}
	}
}
