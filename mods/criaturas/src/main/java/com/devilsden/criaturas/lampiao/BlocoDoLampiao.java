package com.devilsden.criaturas.lampiao;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.goals.abrigo.LuzesQueApagam;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O LAMPIÃO ACESO (o Topo do Nether, etapa 3, 02/12/2026): do {@code LanternBlock} do jogo só o pendurar e o alagar (o
 * {@code getStateForPlacement}, o {@code canSurvive}, o {@code updateShape}); a forma, o modelo e a textura são nossos (a regra
 * [[arte-texturas-e-modelos]]: nada da Mojang). A propriedade {@link #BAIXA} é a chama baixa dos últimos 60 a 120 s (a luz 15 cai para 11).
 * <p>
 * O relógio vem do item ({@link #setPlacedBy}): o resto é a {@link Lampiao#DURACAO} menos o tempo já aceso guardado nele. O do
 * {@code setBlock} (os comandos, os GameTests) não passa por aqui: fica aceso sem fim e volta sem etiqueta (a regra das tochas da J4).
 */
public class BlocoDoLampiao extends LanternBlock {
	public static final BooleanProperty BAIXA = BooleanProperty.create("baixa");

	/** No chão: o pé (a chapa larga) e o corpo até a chaminé. */
	static final VoxelShape NO_CHAO = Shapes.or(Block.box(4.0, 0.0, 4.0, 12.0, 1.0, 12.0), Block.box(5.0, 1.0, 5.0, 11.0, 10.5, 11.0));
	/** Pendurado: o mesmo subido 4, e o gancho até encostar no bloco de cima (nada flutuando). */
	static final VoxelShape PENDURADO = Shapes.or(Block.box(4.0, 4.0, 4.0, 12.0, 5.0, 12.0), Block.box(5.0, 5.0, 5.0, 11.0, 14.5, 11.0),
			Block.box(7.5, 14.5, 7.5, 8.5, 16.0, 8.5));

	public BlocoDoLampiao(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(HANGING, false).setValue(WATERLOGGED, false).setValue(BAIXA, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> construtor) {
		super.createBlockStateDefinition(construtor);
		construtor.add(BAIXA);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter level, BlockPos pos, CollisionContext contexto) {
		return forma(estado);
	}

	static VoxelShape forma(BlockState estado) {
		return estado.getValue(HANGING) ? PENDURADO : NO_CHAO;
	}

	/**
	 * O pôr pelo item (o {@code BlockItem.place}, depois do {@code placeBlock}): o tempo do item vai ao relógio, com a janela do lampião
	 * sorteada aqui. O item que já está na janela (o resto ≤ a janela) volta JÁ com a chama baixa (a luz 11): sem isso, o
	 * {@code getStateForPlacement} põe o estado padrão (a luz 15) e a chama só baixava no 1º pulso, 2 s depois (a revisão de 02/12/2026).
	 */
	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState estado, @Nullable LivingEntity quem, ItemStack pilha) {
		super.setPlacedBy(level, pos, estado, quem, pilha);
		if (level instanceof ServerLevel servidor) {
			int resto = TempoDoLampiao.resto(TempoDoLampiao.tempoAceso(pilha.getTag()));
			int janela = TempoDoLampiao.janela(servidor.random);
			BlockState posto = estado;
			if (TempoDoLampiao.jaNaJanela(resto, janela) && !estado.getValue(BAIXA)) {
				posto = estado.setValue(BAIXA, true);
				LuzesQueApagam.trocar(servidor, pos, estado, posto);
			}
			LuzesQueApagam.darRelogio(servidor, pos, posto, resto, janela);
		}
	}
}
