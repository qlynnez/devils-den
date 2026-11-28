package com.devilsden.criaturas.noite;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;

/**
 * OS NÚMEROS DO SUSTO QUE MATA NO ESCURO (a J3 da jogabilidade, 26/11/2026; o pedido do dono de 22/11/2026: "Caso o cara fique no escuro ou
 * andando durante a noite sem iluminação nenhuma e tiver uma criatura por perto, ela nem ataque ele. Ela deu um jump scare [...] e aí ele
 * morra"; a decisão dele: "desde a 1ª noite"; o pedido da frente: {@code docs/design/estudos/alpha-jogavel/ajustes-22-11/pedidos/J3.md}).
 * Uma classe só do susto: o {@link ParametrosDaNoite} é da J4 nesta leva. Cada número é PROPOSTA (o padrão do escopo, a seção G3), trocável
 * numa linha; o dono muda pelo que vir e ouvir na cena.
 * <p>
 * <b>A regra de jogo</b> {@code /gamerule sustoNoEscuro} (a D8 (a)): ligada, o susto vale; desligada, a caçada é a de antes (o aviso, o bote e
 * o golpe). PROPOSTA do agente: no servidor dos GameTests (a propriedade {@code -Dfabric-api.gametest} do {@code :dev:runGametest}) ela nasce
 * DESLIGADA, para os GameTests de antes (a V0, a V4, a V5, a V6) seguirem medindo a caçada de sempre no mundo plano à meia-noite, que é o
 * escuro do susto; os GameTests do susto ({@code GameTestsSusto}) e as arenas ({@code GameTestsV5Calibracao}) a ligam no lote deles. No
 * jogo (o cliente, o servidor dedicado), ela nasce ligada.
 */
public final class ParametrosDoSusto {
	/** O servidor do GameTest (a Fabric API põe a propriedade no {@code runGametest}): a regra nasce desligada lá. */
	static final boolean SERVIDOR_DE_TESTE = System.getProperty("fabric-api.gametest") != null;

	/** A regra {@code /gamerule sustoNoEscuro}: ligada no jogo; desligada no servidor dos GameTests (acima). */
	public static final GameRules.Key<GameRules.BooleanValue> REGRA = GameRuleRegistry.register("sustoNoEscuro", GameRules.Category.MOBS,
			GameRuleFactory.createBooleanRule(!SERVIDOR_DE_TESTE));

	// ---------------------------------------------------------------- os passos da meta (em tiques)

	/** O aviso do susto: de 12 a 20 tiques (0,6 a 1,0 s), o tempo do aviso da investida. Quem acende a luz ou a atordoa nele escapa. */
	public static final int AVISO_MIN = 12;
	public static final int AVISO_MAX = 20;
	/** O bote ao rosto: até ~1,2 bloco dele (de centro a centro, no chão), na velocidade do bote dela (7,0 a 7,5 blocos/s, o genoma). */
	public static final double ROSTO = 1.2;
	/** O teto do bote (o da investida): sem chegar ao rosto nem ao alcance do golpe nesse tempo, ela volta à investida. */
	public static final int BOTE_TETO = 30;
	/** O alcance em que o bote que não chegou ao rosto ainda vira o susto (o do golpe, com a linha do golpe). */
	public static final double ALCANCE = 2.2;
	/** O susto, ela de pé no rosto dele: de 8 a 14 tiques (0,4 a 0,7 s). Daqui só o fogo nela salva. */
	public static final int SUSTO_MIN = 8;
	public static final int SUSTO_MAX = 14;
	/** Depois do bote que não chegou (ou do susto que não matou: o totem), o recobrar: nenhum susto novo dela por 10 a 20 tiques. */
	public static final int RECOBRAR_MIN = 10;
	public static final int RECOBRAR_MAX = 20;
	/** No susto, mais longe que isto do rosto, ela volta a ele na velocidade do bote (ele andou). */
	public static final double ROSTO_FOLGA = 1.6;

	// ---------------------------------------------------------------- o diretor e a morte

	/** O silêncio antes (o vento morre de vez): o Medo 1,0, segurado do aviso ao fim da cena. */
	public static final float MEDO_DO_SILENCIO = 1.0F;
	/** O que sobra no dano além da vida cheia e da absorção (PROPOSTA: o dano é finito, para o CSV das arenas não ganhar 3,4 × 10^38). */
	public static final float DANO_A_MAIS = 1.0F;

	// ---------------------------------------------------------------- a cena no cliente (a D5 (a))

	/** O puxão da câmera para o rosto dela: de 2 a 4 tiques (~0,15 s). */
	public static final int PUXAO_MIN = 2;
	public static final int PUXAO_MAX = 4;
	/**
	 * A luz de bloco do desenho dela no auge da cena (vale só sem o shader). Desligada (0): a leitura nos 3 degraus é a do emissivo na cor da
	 * pele ({@code CamadaDoSusto}, o cliente), a mesma com e sem o shader. As rodadas: com 11 e sem o emissivo, pálida no Mínimo e preta no
	 * Baixo e no Ultra; com 7 e o emissivo cinza, cinza médio no Mínimo e marrom no Ultra. Fica o botão, para o dono.
	 */
	public static final int LUZ_NO_DESENHO = 0;
	/** O tremor da câmera no fim do susto, em graus, × o {@code screenEffectScale} do jogo (0 desliga). */
	public static final float TREMOR_MIN = 1.5F;
	public static final float TREMOR_MAX = 3.0F;
	/** Sem a tela de morte até tantos tiques depois do fim do susto (o modo de medida, o totem), a cena se desfaz sozinha. */
	public static final int SEM_MORTE = 30;
	/** O teto da cena inteira no cliente (o pacote do fim perdido): depois disso ela se desfaz. */
	public static final int CENA_TETO = 80;

	private ParametrosDoSusto() {
	}

	/** Carrega a classe (a regra de jogo se registra no carregar): o {@code DiretorDaNoite.iniciar} chama. */
	public static void iniciar() {
		// nada: o registro da regra está no inicializador estático acima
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
