package com.devilsden.decoracao.bloco;

import org.jetbrains.annotations.Nullable;

import com.devilsden.decoracao.GuardaDaMobilia;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.ruinas.loot.TabelasDoLoot;
import com.devilsden.ruinas.loot.Vasculhar;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * O USO DOS MÓVEIS SEM FICHA (a Alpha jogável, a R-A2, 19/11/2026; o plano da Alpha, 2.2): o clique com o botão direito num móvel, pelo
 * jeito de guardar dele (GuardaDaMobilia). O BlocoMovel.use chama daqui; o guardado (o BlocoGuardado e o BlocoGuardadoDuplo) abre a tela e não
 * passa por aqui.
 * <p>
 * <b>Desde a L1, o pacote 2</b> (20/11/2026; a lista em docs/design/estudos/alpha-jogavel/lista-l1p2.md):
 * <ul>
 * <li>o <b>VASCULHAR</b> chama o Vasculhar da L0: a tabela do papel (vasculhar/PAPEL) ou a do lixo, a chance do
 * {@link GuardaDaMobilia#CHANCE_DO_VASCULHAR}; o vazio pelo desenho (o aberto, o tombado, o quebrado, as variantes vazias) dá "Já foi
 * revirado." sem sortear; a forma aberta (a mesma peça aberta, sem animação: a troca do estado é a marca) quando o desenho a tem, senão a
 * marca no anexo do chunk. O de dois blocos marca na cabeceira (as duas metades são um lugar só) e nunca troca de forma;</li>
 * <li>a <b>CAMA</b> grava o renascer FORÇADO do jogador no bloco livre ao lado (o caminho do /spawnpoint: Player.java:1361-1368, o bloco e o
 * de cima sem nada sólido nem líquido), o mais perto de quem clicou; nunca dorme. A mensagem é PROPOSTA (a Q22).</li>
 * </ul>
 * O NADA não faz nada (o PASS, o mesmo do Block do jogo: o item na mão segue o uso dele).
 */
public final class UsoDaMobilia {
	/**
	 * A CHAVE da mensagem da cama que marcou o renascer (PROPOSTA; a Q22 do dono): "Você vai acordar aqui." / "You will wake up here.". Desde
	 * a revisão independente da Alpha (21/11/2026), nenhuma mensagem ao jogador fica fixa em português: o texto mora nos dois arquivos de
	 * língua (o lab/gera_decoracao.py, MENSAGENS), e o ChavesDeTraducaoTest confere.
	 */
	public static final String VAI_ACORDAR_AQUI = "devilsden_decoracao.cama.vai_acordar_aqui";
	/** A CHAVE da mensagem da cama sem um bloco livre ao lado (PROPOSTA): "Não há lugar livre ao lado." / "There is no free space beside it.". */
	public static final String SEM_LUGAR_LIVRE = "devilsden_decoracao.cama.sem_lugar_livre";

	private UsoDaMobilia() {
	}

	/** O clique no móvel, pelo jeito de guardar dele. */
	public static InteractionResult usar(BlocoMovel bloco, BlockState estado, Level mundo, BlockPos pos, Player jogador, InteractionHand mao,
			BlockHitResult acerto) {
		return switch (GuardaDaMobilia.jeito(bloco.mobilia)) {
			case VASCULHAR -> vasculhar(bloco.mobilia, estado, mundo, pos, jogador, acerto);
			case CAMA -> cama(estado, mundo, pos, jogador);
			// o NADA não faz nada; o GUARDADO abre no BlocoGuardado e no BlocoGuardadoDuplo
			case NADA, GUARDADO -> InteractionResult.PASS;
		};
	}

	// ------------------------------------------------------------------------------------------------ o vasculhar

	/** O vasculhar do móvel (o Vasculhar da L0 faz o sorteio, o soltar e a marca). */
	static InteractionResult vasculhar(Mobilia m, BlockState estado, Level mundo, BlockPos pos, Player jogador, BlockHitResult acerto) {
		boolean duplo = estado.hasProperty(BlocoMovelDuplo.PARTE);
		BlockPos lugar = duplo ? BlocoGuardadoDuplo.cabeceira(estado, pos) : pos;
		if (!mundo.isClientSide && vazioPeloDesenho(m, estado)) {
			// o aberto é o vazio: a marca primeiro, e o Vasculhar responde "Já foi revirado." sem sortear
			Vasculhar.marcarComoVasculhado(mundo, lugar);
		}
		return Vasculhar.usar(mundo, lugar, jogador, acerto, tabela(m), GuardaDaMobilia.CHANCE_DO_VASCULHAR, duplo ? null : formaAberta(m, estado));
	}

	/** A tabela do vasculhável: vasculhar/lixo nos do lixo; senão vasculhar/PAPEL (os papéis da decoração têm o nome dos da TabelasDoLoot). */
	public static ResourceLocation tabela(Mobilia m) {
		return GuardaDaMobilia.doLixo(m) ? TabelasDoLoot.LIXO
				: TabelasDoLoot.vasculhar(TabelasDoLoot.Papel.valueOf(GuardaDaMobilia.papel(m).name()));
	}

	/** O estado do bloco é o vazio pelo desenho (o aberto, o tombado, o quebrado, a variante vazia)? */
	public static boolean vazioPeloDesenho(Mobilia m, BlockState estado) {
		return GuardaDaMobilia.vazioPeloDesenho(m, Mobilia.Estado.values()[estado.getValue(BlocoMovel.ESTADO).ordinal()], BlocoMovel.variante(estado));
	}

	/**
	 * A forma aberta do estado (o mesmo móvel, o mesmo rumo): o estado ABERTO no que o tem desenhado (o armarinho do espelho), ou a variante
	 * aberta do GuardaDaMobilia; null sem ela (a marca vai no anexo do chunk).
	 */
	@Nullable
	public static BlockState formaAberta(Mobilia m, BlockState estado) {
		BlocoMovel.EstadoDoMovel e = estado.getValue(BlocoMovel.ESTADO);
		if (m.abre() && (e == BlocoMovel.EstadoDoMovel.INTEIRO || e == BlocoMovel.EstadoDoMovel.GASTO)) {
			return estado.setValue(BlocoMovel.ESTADO, BlocoMovel.EstadoDoMovel.ABERTO);
		}
		if (!estado.hasProperty(BlocoMovelComVariante.VARIANTE)) {
			return null;
		}
		int aberta = GuardaDaMobilia.varianteAberta(m, estado.getValue(BlocoMovelComVariante.VARIANTE));
		return aberta < 0 ? null : estado.setValue(BlocoMovelComVariante.VARIANTE, aberta);
	}

	// ------------------------------------------------------------------------------------------------ a cama

	/** A cama: marca o renascer forçado do jogador no bloco livre ao lado; nunca dorme. */
	static InteractionResult cama(BlockState estado, Level mundo, BlockPos pos, Player jogador) {
		if (mundo.isClientSide) {
			return InteractionResult.SUCCESS;
		}
		if (!(jogador instanceof ServerPlayer servidor)) {
			return InteractionResult.PASS;
		}
		BlockPos livre = lugarParaAcordar(mundo, estado, pos, jogador.position());
		if (livre == null) {
			jogador.displayClientMessage(Component.translatable(SEM_LUGAR_LIVRE), true);
			return InteractionResult.CONSUME;
		}
		servidor.setRespawnPosition(mundo.dimension(), livre, jogador.getYRot(), true, false);
		jogador.displayClientMessage(Component.translatable(VAI_ACORDAR_AQUI), true);
		return InteractionResult.CONSUME;
	}

	/**
	 * O bloco livre ao lado da cama (dos 4 rumos de cada metade, no nível dela) mais perto do ponto dado (quem clicou), onde o renascer forçado
	 * acontece ({@link #daParaAcordar}); null se não há nenhum. As metades da própria cama não contam.
	 */
	@Nullable
	public static BlockPos lugarParaAcordar(Level mundo, BlockState estado, BlockPos pos, Vec3 perto) {
		BlockPos outra = null;
		if (estado.hasProperty(BlocoMovelDuplo.PARTE)) {
			BlockPos cabeceira = BlocoGuardadoDuplo.cabeceira(estado, pos);
			// os pés = a cabeceira + a FACING (o BlocoMovelDuplo)
			outra = cabeceira.equals(pos) ? pos.relative(estado.getValue(BlocoMovel.FACING)) : cabeceira;
		}
		BlockPos melhor = null;
		double menor = Double.MAX_VALUE;
		for (BlockPos parte : outra == null ? new BlockPos[] {pos} : new BlockPos[] {pos, outra}) {
			for (Direction rumo : Direction.Plane.HORIZONTAL) {
				BlockPos c = parte.relative(rumo);
				if (c.equals(pos) || c.equals(outra) || !daParaAcordar(mundo, c)) {
					continue;
				}
				double d = c.distToCenterSqr(perto);
				if (d < menor) {
					menor = d;
					melhor = c;
				}
			}
		}
		return melhor;
	}

	/**
	 * Dá para acordar no bloco? O mesmo que o renascer forçado confere (Player.findRespawnPositionAndUseSpawnBlock: o bloco e o de cima com o
	 * Block.isPossibleToRespawnInThis, nada sólido nem líquido), mais o chão firme embaixo (para não acordar caindo).
	 */
	public static boolean daParaAcordar(Level mundo, BlockPos c) {
		BlockState aqui = mundo.getBlockState(c);
		BlockState cima = mundo.getBlockState(c.above());
		return aqui.getBlock().isPossibleToRespawnInThis(aqui) && cima.getBlock().isPossibleToRespawnInThis(cima)
				&& mundo.getBlockState(c.below()).isFaceSturdy(mundo, c.below(), Direction.UP);
	}
}
