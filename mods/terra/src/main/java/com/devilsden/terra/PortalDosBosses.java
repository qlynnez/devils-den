package com.devilsden.terra;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * O PORTAL DOS BOSSES (o Topo do Nether, etapa 5, 03/12/2026; a especificação docs/design/estudos/topo-do-nether/05-etapa5-especificacao.md,
 * seção 3). O pedido do dono (02/12/2026): "os portais do Nether voltam a funcionar, mas só acendem com a obsidiana dos bosses".
 * <p>
 * O portal é o do jogo (o {@code NetherPortalBlock} e a conta do {@code PortalShape}); muda só a pergunta "este bloco serve de moldura?",
 * que no {@code PortalShape} é o campo {@code FRAME} (lido em 5 lugares; o {@code PortalDosBossesMixin} troca as 5 leituras por
 * {@link #MOLDURA}). A mesma troca vale no acender ({@code BaseFireBlock.onPlace}), no apagar ({@code NetherPortalBlock.updateShape}) e na
 * conferência da vitória ({@link VitoriaDoDevilsDen}).
 * <p>
 * A {@link #MOLDURA} aceita a obsidiana dos bosses SEMPRE e só recusa a comum onde a regra vale: assim o cliente, que também roda o
 * {@code updateShape}, nunca apaga na tela o portal que o servidor acendeu (nos mundos da 0.2.4 o cliente não sabe que é o Devils Den e aceita
 * as duas; o servidor nunca acende um quadro comum lá).
 * Como funciona: docs/arquitetura/06-o-chao-do-mundo.md ("O portal dos bosses").
 */
public final class PortalDosBosses {
	/** Só o mod dev liga (os GameTests no Superplano e o /dd portal forcar); cada GameTest desliga no fim. */
	public static volatile boolean forcarNosTestes;
	/** O quadro mínimo do jogo, 2 × 3 por dentro, SEM os 4 cantos (o jogo nunca olha os cantos): 10 blocos (a pergunta 1 ao dono). */
	public static final int QUADRO_MINIMO = 10;

	private PortalDosBosses() {
	}

	/**
	 * A regra do portal dos bosses vale aqui? No servidor, o mundo gerado com o terreno do Devils Den (o mesmo teste do Nether desligado de
	 * antes: os mundos da 0.2.4 também); no cliente, só o tipo do ermo chega a ele; o resto (o {@code WorldGenRegion}) é o jogo.
	 */
	public static boolean ativo(BlockGetter mundo) {
		if (forcarNosTestes) {
			return true;
		}
		if (mundo instanceof ServerLevel s) {
			return DevilsDenTerra.ehMundoDevilsDen(s);
		}
		if (mundo instanceof Level l) {
			return DevilsDenTerra.ehTipoDoErmo(l);
		}
		return false;
	}

	/** A conta pura (o {@code MolduraDoPortalTest}): este bloco serve de moldura? */
	public static boolean serveDeMoldura(boolean ehDosBosses, boolean ehComum, boolean regraAtiva) {
		return ehDosBosses || ehComum && !regraAtiva;
	}

	/** O {@code FRAME} do {@code PortalShape} no Devils Den: a dos bosses sempre; a comum só onde a regra não vale. */
	public static final BlockBehaviour.StatePredicate MOLDURA = (estado, mundo, pos) -> {
		boolean dosBosses = estado.is(BlocosTerra.OBSIDIANA_DOS_BOSSES);
		boolean comum = estado.is(Blocks.OBSIDIAN);
		return (dosBosses || comum) && serveDeMoldura(dosBosses, comum, comum && ativo(mundo));
	};
}
