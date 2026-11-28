package com.devilsden.criaturas.noite;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;

/**
 * A REGRA DE JOGO DO SUSTO QUE MATA NO ESCURO (a J3, 26/11/2026; a D8 (a) do escopo): {@code /gamerule sustoNoEscuro}. Ligada, o susto vale;
 * desligada, a caçada é a de antes (o aviso, o bote e o golpe da investida). Numa classe só dela: o registro da regra roda no carregar da
 * classe, e os números do {@link ParametrosDoSusto} ficam contas puras (o teste sem o jogo os lê sem registrar nada).
 * <p>
 * PROPOSTA do agente: no servidor dos GameTests (a propriedade {@code -Dfabric-api.gametest} do {@code :dev:runGametest}) ela nasce
 * DESLIGADA, para os GameTests de antes (a V0, a V4, a V5, a V6) seguirem medindo a caçada de sempre no mundo plano à meia-noite, que é o
 * escuro do susto; os GameTests do susto ({@code GameTestsSusto}) a ligam no {@code @BeforeBatch} do lote deles e a desligam no
 * {@code @AfterBatch}, e as arenas ({@code GameTestsV5Calibracao}) a põem pela chave {@code susto}. No jogo (o cliente, o servidor dedicado),
 * ela nasce ligada (a lição {@code comportamento-novo-nasce-desligado-no-gametest}).
 */
public final class RegraDoSusto {
	/** O servidor do GameTest (a Fabric API põe a propriedade no {@code runGametest}): a regra nasce desligada lá. */
	static final boolean SERVIDOR_DE_TESTE = System.getProperty("fabric-api.gametest") != null;

	/** A regra {@code /gamerule sustoNoEscuro}: ligada no jogo; desligada no servidor dos GameTests (acima). */
	public static final GameRules.Key<GameRules.BooleanValue> REGRA = GameRuleRegistry.register("sustoNoEscuro", GameRules.Category.MOBS,
			GameRuleFactory.createBooleanRule(!SERVIDOR_DE_TESTE));

	private RegraDoSusto() {
	}

	/** Carrega a classe (a regra se registra no carregar): o {@code DiretorDaNoite.iniciar} chama. */
	public static void iniciar() {
		// nada: o registro está no inicializador estático acima
	}

	/** A regra está ligada neste mundo? */
	public static boolean ligado(ServerLevel level) {
		return level.getGameRules().getBoolean(REGRA);
	}

	/** Liga ou desliga a regra (os GameTests do susto e as arenas). */
	public static void definir(ServerLevel level, boolean ligado) {
		level.getGameRules().getRule(REGRA).set(ligado, level.getServer());
	}
}
