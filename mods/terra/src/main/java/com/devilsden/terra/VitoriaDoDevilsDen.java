package com.devilsden.terra;

import com.devilsden.terra.mixin.JogadorMudandoDeDimensaoAcessor;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.PortalShape;

/**
 * A VITÓRIA DO DEVILS DEN (o Topo do Nether, etapa 5, 03/12/2026; a especificação 05-etapa5, seção 5). O pedido do dono: "completar o portal
 * para o 'mundo real' é a vitória do modpack". A leitura do agente (a pergunta 0 ao dono): a vitória vem ao ENTRAR no portal aceso, como a
 * saída do End: o jogador some do mundo, vê a NOSSA tela ({@code TelaDaVitoria}, nunca o poema do End) e, ao fechar, renasce com tudo no ponto
 * de renascer dele, pelo caminho do jogo ({@code wonGame} e o {@code PERFORM_RESPAWN}: {@code ServerGamePacketListenerImpl}, l. 1561-1565).
 * Nada do Nether real é chamado: nem o {@code changeDimension}, nem o {@code PortalForcer}, nem o nível do Nether (só a contagem de chunks dele
 * no log, que não carrega nada).
 */
public final class VitoriaDoDevilsDen {
	/** O pacote da tela (o dia e a contagem do jogador, em varint). */
	public static final ResourceLocation CANAL = new ResourceLocation(DevilsDenTerra.MOD_ID, "vitoria"); // sem o id(): o teste puro não inicia o DevilsDenTerra

	private VitoriaDoDevilsDen() {
	}

	/** Um tique da conta: o tempo novo dentro do portal e se o jogador venceu nele. */
	public record Passo(int tempo, boolean vence) {
	}

	/**
	 * A conta pura do tempo dentro do portal ({@code VitoriaDoDevilsDenTest}), o espelho do {@code Entity.handleNetherPortal} (l. 2011-2031):
	 * dentro, o jogador fora de veículo conta até a espera ({@code portalTime++ >= i}); o passageiro segura o tempo; o que não é jogador fica em
	 * 0 e nunca vence (nada viaja); fora, desce 4 por tique até 0.
	 */
	public static Passo passo(boolean dentro, boolean passageiro, boolean ehJogador, int tempo, int espera) {
		if (!dentro) {
			return new Passo(Math.max(0, tempo - 4), false);
		}
		if (!ehJogador) {
			return new Passo(0, false);
		}
		if (passageiro) {
			return new Passo(tempo, false);
		}
		if (tempo >= espera) {
			return new Passo(espera, true);
		}
		return new Passo(tempo + 1, false);
	}

	/** O dia do mundo (1 no primeiro dia), pelo {@code dayTime}. */
	public static long dia(long dayTime) {
		return dayTime / 24000L + 1L;
	}

	/** Os chunks carregados do nível do Nether (−1 se ele não existe): a prova de que a vitória não passa por lá. */
	public static int chunksDoNether(ServerLevel s) {
		ServerLevel nether = s.getServer().getLevel(Level.NETHER);
		return nether == null ? -1 : nether.getChunkSource().getLoadedChunksCount();
	}

	/** O portal em {@code entrada} é de verdade: o bloco do portal e o quadro inteiro da moldura dos bosses em volta dele. */
	public static boolean portalDeVerdade(ServerLevel s, BlockPos entrada) {
		if (entrada == null) {
			return false;
		}
		BlockState estado = s.getBlockState(entrada);
		return estado.is(Blocks.NETHER_PORTAL) && new PortalShape(s, entrada, estado.getValue(NetherPortalBlock.AXIS)).isComplete();
	}

	/**
	 * O jogador venceu (a 5.2): confere o portal, registra no {@link VitoriasDoMundo}, escreve a linha do log, tira o jogador do mundo como a
	 * saída do End ({@code ServerPlayer.changeDimension}, l. 731-741: o {@code isChangingDimension} antes, o {@code unRide}, o
	 * {@code removePlayerImmediately} e o {@code wonGame}) e manda a tela (o nosso pacote; sem o nosso cliente, o {@code WIN_GAME} do jogo com
	 * 0, que no cliente pede o renascer na hora, sem tela: ninguém fica preso fora do mundo).
	 */
	public static boolean vencer(ServerPlayer j, ServerLevel s, BlockPos entrada) {
		if (!portalDeVerdade(s, entrada)) {
			DevilsDenTerra.LOGGER.info("[portal] portal sem o quadro dos bosses em {}: nada",
					entrada == null ? "?" : entrada.getX() + " " + entrada.getY() + " " + entrada.getZ());
			return false;
		}
		if (j.wonGame) {
			return false;
		}
		long dia = dia(s.getDayTime());
		VitoriasDoMundo registro = VitoriasDoMundo.de(s.getServer());
		VitoriasDoMundo.Vitoria v = registro.registrar(j.getUUID(), j.getGameProfile().getName(), s.getGameTime(), dia, entrada);
		int doJogador = registro.doJogador(j.getUUID());
		DevilsDenTerra.LOGGER.info("[portal] vitoria: {} no dia {} (o portal em {} {} {}; a {}a do mundo, a {}a dele); o Nether: {} chunks carregados",
				j.getGameProfile().getName(), dia, entrada.getX(), entrada.getY(), entrada.getZ(), v.ordem(), doJogador, chunksDoNether(s));
		// fora do mundo como no End: invulnerável (o isChangingDimension), sem fogo, sem montaria
		((JogadorMudandoDeDimensaoAcessor) j).devilsden$setMudandoDeDimensao(true);
		j.clearFire();
		j.unRide();
		s.removePlayerImmediately(j, Entity.RemovalReason.CHANGED_DIMENSION);
		j.wonGame = true;
		if (ServerPlayNetworking.canSend(j, CANAL)) {
			FriendlyByteBuf dados = PacketByteBufs.create();
			dados.writeVarLong(dia);
			dados.writeVarInt(doJogador);
			ServerPlayNetworking.send(j, CANAL, dados);
		} else {
			j.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.WIN_GAME, 0.0F));
		}
		return true;
	}
}
