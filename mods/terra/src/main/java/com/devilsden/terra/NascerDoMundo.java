package com.devilsden.terra;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * ONDE O JOGADOR NASCE NO MUNDO NOVO (a frente J1 dos ajustes da Alpha, 26/11/2026; o pedido do dono de 22/11/2026: "foi muito chato o
 * começo do jogo de verdade, porque eu praticamente fiquei andando dois dias seguidos até conseguir encontrar uma cidade"). O
 * NascerPelaDificuldadeMixin chama a escolha daqui no MinecraftServer.setInitialSpawn, só no mundo novo do Devils Den; quem escolhe são
 * as Ruínas (a cidade grande, a vila ou o meio do nada, pela dificuldade), inscritas no onInitialize delas, porque a Terra não enxerga as
 * Ruínas (como o TerrenoReservado). Sem escolha inscrita (os testes, o mundo sem as Ruínas) ou com a escolha nula, o caminho do jogo.
 * Como funciona: docs/arquitetura/06-o-chao-do-mundo.md, "Onde o jogador nasce".
 */
public final class NascerDoMundo {
	/** A escolha do ponto do mundo novo: os pés do jogador e o rumo, ou null (o caminho do jogo, o de antes). Roda na thread do servidor. */
	@FunctionalInterface
	public interface Escolha {
		Ponto escolher(ServerLevel level);
	}

	/**
	 * O ponto escolhido: os PÉS (o bloco de ar em cima do apoio de face cheia, sem nada acima: com o spawnRadius 0, o jogo põe o jogador
	 * exatamente nele) e o ângulo gravado com o ponto do mundo (o yaw, em graus).
	 */
	public record Ponto(BlockPos pes, float angulo) {
	}

	private static volatile Escolha escolha;

	private NascerDoMundo() {
	}

	/** As Ruínas inscrevem a escolha (uma só: a última vale). */
	public static void registrar(Escolha nova) {
		escolha = nova;
	}

	/** A escolha inscrita, ou null. */
	public static Escolha escolha() {
		return escolha;
	}
}
