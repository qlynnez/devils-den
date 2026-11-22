package com.devilsden.dev.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.goals.abrigo.SonsDoAbrigo;
import com.devilsden.criaturas.goals.caca.JeitoDaCaca;
import com.mojang.authlib.GameProfile;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Os GameTests da V6 (os sons da criatura; a 2ª onda da revisão independente, 21/11/2026, o N6; a 3ª onda, a decisão por quem faz o som).
 * A família dev-gt-v6: SÓ a V6 escreve aqui. Rodam no trem, depois do build ({@code gradlew.bat :dev:runGametest}); o integrador põe a classe
 * no {@code fabric-gametest} do dev.
 * <p>
 * O CAMINHO INTEIRO DO SOM DO ABRIGO DA SILENCIOSA: do contrato que o {@code RoerOAbrigo} chama ({@code SonsDoAbrigo.tocador()}: a batida e
 * o rangido da porta, o arranhar e o roer, na célula, com o estado do bloco e QUEM faz o som, como ele chama) até o pacote que chega a cada
 * jogador. As criaturas são de verdade (a semente antes do {@code addFreshEntity}, o {@link GameTestsV0#criatura}), e os dois jogadores de
 * teste estão no mundo (o {@code placeNewPlayer}), a 5 e a 12 blocos da célula, com a conexão falsa que guarda o que o servidor manda a eles
 * ({@link ConexaoQueGuarda}). Se o {@code TocadorDoAbrigo.calada} voltasse a dar sempre falso (a silenciosa ouvida a 16 blocos) ou a calar a
 * comum ao lado dela, este teste fica vermelho.
 * <p>
 * O resto da silenciosa no abrigo tem os GameTests dele na {@code GameTestsV4Abrigo} (desde a 3ª onda, do mesmo pacote): a porta que ela
 * abre (o som da porta, separado do rangido pelo tom), o bloco que ela rói (o 2001), a borda da brecha de cima, a terra com a comum se
 * enterrando, a porta de ferro e o que cai por tabela com o bloco dela.
 */
public class GameTestsV6 implements FabricGameTest {
	/** Os sons do abrigo que o {@code RoerOAbrigo} toca (o nome, para a mensagem). */
	private static final String[] SONS = {"a batida da porta", "o rangido da porta", "o arranhar", "o roer"};

	/**
	 * A silenciosa e a comum na mesma porta (a silenciosa MAIS PERTO da célula, o caso do N6). Cada som decide por quem o faz (a 3ª onda): o
	 * da comum sai como sempre, e o jogador a 12 blocos ouve o mesmo que o de 5; o da silenciosa, com a comum ali do lado, chega igual ao de 5
	 * e nada ao de 12.
	 */
	@GameTest(template = EMPTY_STRUCTURE, batch = "v6_abrigo_silenciosa", timeoutTicks = 100)
	public void aSilenciosaNaPortaSoChegaAQuemEstaPerto(GameTestHelper ajudante) {
		ServerLevel level = ajudante.getLevel();
		ajudante.assertTrue(SonsDoAbrigo.tocador() != SonsDoAbrigo.PROVISORIO, "o abrigo toca o PROVISORIO: o tocador da V6 não entrou");
		BlockPos cel = ajudante.absolutePos(new BlockPos(2, 1, 2));
		BlockState porta = Blocks.OAK_DOOR.defaultBlockState();
		// nenhuma criatura de antes perto da célula (o teste é só destas duas)
		for (CriaturaDoVirus velha : level.getEntitiesOfClass(CriaturaDoVirus.class, new AABB(cel).inflate(16.0))) {
			velha.discard();
		}
		ConexaoQueGuarda ouvidoPerto = new ConexaoQueGuarda();
		ConexaoQueGuarda ouvidoLonge = new ConexaoQueGuarda();
		List<ServerPlayer> jogadores = new ArrayList<>();
		List<CriaturaDoVirus> criaturas = new ArrayList<>();
		try {
			// os dois jogadores de teste: a 5 blocos da célula (menos de 8) e a 12 (de 8 a 16: o som do jogo chega, o da silenciosa não)
			jogadores.add(GameTestsV0.soDoTeste(ajudante, ouvinte(level, ouvidoPerto, "ouve-perto", cel.offset(5, 0, 0))));
			jogadores.add(GameTestsV0.soDoTeste(ajudante, ouvinte(level, ouvidoLonge, "ouve-longe", cel.offset(12, 0, 0))));
			// a silenciosa a 1 bloco da célula (a mais perto), a comum a 2 blocos, do outro lado: a mesma porta
			CriaturaDoVirus silenciosa = GameTestsV0.criatura(ajudante, new BlockPos(2, 1, 3), semente(ajudante, true, 0xA1FA_0601L));
			criaturas.add(silenciosa);
			CriaturaDoVirus comum = GameTestsV0.criatura(ajudante, new BlockPos(2, 1, 0), semente(ajudante, false, 0xA1FA_0602L));
			criaturas.add(comum);
			ajudante.assertTrue(silenciosa.silenciosa(), "a semente da silenciosa deu outro jeito: " + silenciosa.jeito());
			ajudante.assertFalse(comum.silenciosa(), "a semente da comum deu a silenciosa");
			ajudante.assertTrue(silenciosa.distanceToSqr(Vec3.atCenterOf(cel)) < comum.distanceToSqr(Vec3.atCenterOf(cel)),
					"a silenciosa não é a mais perto da célula");

			for (int i = 0; i < SONS.length; i++) {
				// o som da comum, com a silenciosa mais perto da célula
				tocar(i, level, cel, porta, comum, ouvidoPerto, ouvidoLonge);
				int daComum = ouvidoPerto.naCelula(cel);
				int l = ouvidoLonge.naCelula(cel);
				ajudante.assertTrue(daComum > 0, "a comum na porta: " + SONS[i] + " não chegou ao jogador a 5 blocos");
				ajudante.assertTrue(l == daComum, "a comum na porta (a silenciosa mais perto): " + SONS[i] + " chegou " + l + " vez(es) ao jogador a 12"
						+ " blocos, e " + daComum + " ao de 5 (a comum calada junto com ela)");
				// o mesmo som, da silenciosa, com a comum ali do lado
				tocar(i, level, cel, porta, silenciosa, ouvidoPerto, ouvidoLonge);
				int p = ouvidoPerto.naCelula(cel);
				l = ouvidoLonge.naCelula(cel);
				ajudante.assertTrue(p == daComum, "a silenciosa na porta: " + SONS[i] + " chegou " + p + " vez(es) ao jogador a 5 blocos, e o da comum "
						+ daComum);
				ajudante.assertTrue(l == 0, "a silenciosa na porta, com a comum do lado: " + SONS[i] + " chegou " + l + " vez(es) ao jogador a 12"
						+ " blocos (o calada falhou)");
			}
			ajudante.succeed();
		} finally {
			for (CriaturaDoVirus c : criaturas) {
				c.discard();
			}
			// o jogador de teste não sai sozinho (a conexão é falsa)
			for (ServerPlayer j : jogadores) {
				level.getServer().getPlayerList().remove(j);
			}
		}
	}

	/** Toca o som {@code i} do abrigo pelo contrato, como o {@code RoerOAbrigo} toca (com quem o faz), com os ouvidos limpos antes. */
	private static void tocar(int i, ServerLevel level, BlockPos cel, BlockState estado, CriaturaDoVirus quem, ConexaoQueGuarda... ouvidos) {
		for (ConexaoQueGuarda o : ouvidos) {
			o.limpar();
		}
		SonsDoAbrigo.Tocador t = SonsDoAbrigo.tocador();
		switch (i) {
			case 0 -> t.bater(level, cel, estado, quem);
			case 1 -> t.rangido(level, cel, quem);
			case 2 -> t.arranhar(level, cel, estado, quem);
			default -> t.roer(level, cel, estado, quem);
		}
	}

	/**
	 * A 1ª semente a partir de {@code sal} cuja criatura é (ou não é) a silenciosa (o jeito pelo genoma, como o {@code silenciosa()}); a
	 * busca tem fim (o gene do temperamento desligado não trava o servidor de teste: falha).
	 */
	static long semente(GameTestHelper ajudante, boolean silenciosa, long sal) {
		for (long k = sal; k < sal + 10_000L; k++) {
			long s = Genomas.mistura(k);
			if ((JeitoDaCaca.de(Genomas.sortear(s)) == JeitoDaCaca.SILENCIOSA) == silenciosa) {
				return s;
			}
		}
		ajudante.fail("nenhuma semente " + (silenciosa ? "silenciosa" : "comum") + " em 10.000 (o gene do temperamento desligado?)");
		return 0L;
	}

	/** Um jogador de teste no mundo (o {@code placeNewPlayer}, como o {@code makeMockServerPlayerInLevel}), no meio do bloco, com o ouvido. */
	static ServerPlayer ouvinte(ServerLevel level, ConexaoQueGuarda ouvido, String nome, BlockPos onde) {
		ServerPlayer j = new ServerPlayer(level.getServer(), level, new GameProfile(UUID.randomUUID(), nome)) {
			@Override
			public boolean isSpectator() {
				return false;
			}

			@Override
			public boolean isCreative() {
				return true;
			}
		};
		level.getServer().getPlayerList().placeNewPlayer(ouvido, j);
		j.moveTo(onde.getX() + 0.5, onde.getY(), onde.getZ() + 0.5, 0.0F, 0.0F);
		return j;
	}

	/**
	 * A conexão falsa que GUARDA o que o servidor manda ao jogador de teste. A do jogo ({@code new Connection(PacketFlow.SERVERBOUND)}, sem o
	 * canal) enfileira tudo sem mostrar ({@code Connection.java:176-183}); esta guarda cada pacote numa lista. Todo envio ao jogador passa
	 * pelo {@code send(Packet, PacketSendListener)} ({@code ServerGamePacketListenerImpl.java:1200-1209}): o {@code level.playSound} e o
	 * {@code levelEvent} (pelo {@code PlayerList.broadcast}) e o pacote direto da silenciosa.
	 */
	static final class ConexaoQueGuarda extends Connection {
		private final List<Packet<?>> pacotes = new CopyOnWriteArrayList<>();

		ConexaoQueGuarda() {
			super(PacketFlow.SERVERBOUND);
		}

		@Override
		public void send(Packet<?> pacote, PacketSendListener depois) {
			this.pacotes.add(pacote);
		}

		void limpar() {
			this.pacotes.clear();
		}

		/** Os sons que chegaram no lugar da célula: o som com posição no meio dela e o evento de nível (a batida) nela. */
		int naCelula(BlockPos cel) {
			Vec3 c = Vec3.atCenterOf(cel);
			int n = 0;
			for (Packet<?> p : this.pacotes) {
				if (p instanceof ClientboundSoundPacket s) {
					if (Math.abs(s.getX() - c.x) < 0.6 && Math.abs(s.getY() - c.y) < 0.6 && Math.abs(s.getZ() - c.z) < 0.6) {
						n++;
					}
				} else if (p instanceof ClientboundLevelEventPacket e && e.getPos().equals(cel)) {
					n++;
				}
			}
			return n;
		}
	}
}
