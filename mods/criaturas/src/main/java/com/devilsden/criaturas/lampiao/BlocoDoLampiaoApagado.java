package com.devilsden.criaturas.lampiao;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O LAMPIÃO APAGADO (o Topo do Nether, etapa 3, 02/12/2026): a luz 0, a mesma forma do aceso. O pedido do dono: "apagado, reacende com o
 * botão direito, com uma tocha acesa na mão, no lampião posto no bloco; a duração volta a 5 vezes". A tocha comum e a das almas servem e não
 * se gastam (a decisão 5). Agachado com a tocha na mão, o jogo não chama o {@code use} do bloco (o {@code ServerPlayerGameMode.useItemOn},
 * linhas 320-323): a tocha vai para o bloco vizinho, como em todo bloco que se usa.
 */
public class BlocoDoLampiaoApagado extends LanternBlock {
	public BlocoDoLampiaoApagado(BlockBehaviour.Properties propriedades) {
		super(propriedades);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter level, BlockPos pos, CollisionContext contexto) {
		return BlocoDoLampiao.forma(estado);
	}

	/** A tocha acende? (a comum e a das almas) */
	public static boolean acende(ItemStack pilha) {
		return pilha.is(Items.TORCH) || pilha.is(Items.SOUL_TORCH);
	}

	/**
	 * O clique direito com a tocha na mão: nos dois lados devolve o sucesso (sem isso, o cliente prevê a tocha posta no bloco ao lado); no
	 * servidor, reacende. Com outro item ou a mão vazia, PASS: o jogo segue.
	 */
	@Override
	@SuppressWarnings("deprecation")
	public InteractionResult use(BlockState estado, Level level, BlockPos pos, Player jogador, InteractionHand mao, BlockHitResult alvo) {
		if (!jogador.mayBuild() || !acende(jogador.getItemInHand(mao))) {
			return InteractionResult.PASS;
		}
		if (level instanceof ServerLevel servidor) {
			Lampiao.reacender(servidor, pos, estado);
		}
		return InteractionResult.sidedSuccess(level.isClientSide);
	}
}
