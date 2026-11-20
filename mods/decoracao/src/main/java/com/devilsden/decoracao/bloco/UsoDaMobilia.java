package com.devilsden.decoracao.bloco;

import com.devilsden.decoracao.GuardaDaMobilia;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * O USO DOS MÓVEIS SEM FICHA (a Alpha jogável, a R-A2, 19/11/2026; o plano da Alpha, 2.2): o clique com o botão direito num móvel, pelo
 * jeito de guardar dele (GuardaDaMobilia). O BlocoMovel.use chama daqui; o guardado (o BlocoGuardado e o BlocoGuardadoDuplo) abre a tela e não
 * passa por aqui.
 * <p>
 * <b>Hoje</b> nenhum móvel é VASCULHAR nem CAMA: todo clique dá PASS, o mesmo do Block do jogo (o item na mão segue o uso dele).
 * <p>
 * <b>O contrato.</b> Quem ESCREVE é só a L1 (o pacote 2: o VASCULHAR chama o Vasculhar da L0; a CAMA marca o renascer, a família D-u), nos
 * dois ramos marcados abaixo; o jeito de cada móvel muda no GuardaDaMobilia (a L1), não aqui. O registro e o BlocoMovel não mudam.
 */
public final class UsoDaMobilia {
	private UsoDaMobilia() {
	}

	/** O clique no móvel. Hoje: PASS em todos. */
	public static InteractionResult usar(BlocoMovel bloco, BlockState estado, Level mundo, BlockPos pos, Player jogador, InteractionHand mao,
			BlockHitResult acerto) {
		return switch (GuardaDaMobilia.jeito(bloco.mobilia)) {
			// ---- a L1: o vasculhar (o clique solta o que achar uma vez; o Vasculhar da L0) ----
			case VASCULHAR -> InteractionResult.PASS;
			// ---- a L1: a cama (o clique marca o renascer; nunca dorme) ----
			case CAMA -> InteractionResult.PASS;
			// o NADA não faz nada; o GUARDADO abre no BlocoGuardado e no BlocoGuardadoDuplo
			case NADA, GUARDADO -> InteractionResult.PASS;
		};
	}
}
