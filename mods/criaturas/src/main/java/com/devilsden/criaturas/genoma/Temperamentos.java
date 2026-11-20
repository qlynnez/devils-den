package com.devilsden.criaturas.genoma;

/**
 * Os TEMPERAMENTOS da criatura, como genes (a V2, pacote 1, 20/11/2026; o pedido da V2, 4.2; o plano da Alpha, 2.1 "A noite como jogo" 11; a
 * pesquisa do terror, 8.4: "o comportamento varia dentro de regras aprendíveis", como os monstros do Lethal Company).
 * <p>
 * Cada criatura tem UM temperamento, sorteado pela semente ({@link Genomas#sortear(long)}), cada um entre 5 e 35% (a silenciosa de 5 a 10%).
 * O comportamento de cada um é da V4 (as metas), o som da V6. A silenciosa nunca nasce nas noites 1 e 2 ({@link #permitidoNaNoite}): o filtro
 * mora na escolha da semente ({@link Assinaturas#escolher}), e a V5 a usa. A memória do jogador nunca põe o mesmo temperamento duas vezes em
 * seguida.
 * <p>
 * A pergunta Q26 ao dono ("os temperamentos?"): o padrão do plano é o sim, trocável numa linha ({@link Genomas#Q26_TEMPERAMENTOS}).
 */
public final class Temperamentos {
	/** Os 5 temperamentos (a ordem é a do sorteio e a da assinatura: o tipo novo vai no fim). */
	public enum Temperamento {
		/** A que espreita: olha e recua quando vista (a V4). */
		ESPREITA,
		/** A corredora: caçadas curtas e dois botes (a V4). */
		CORREDORA,
		/** A paciente: lenta, segue longe e espera fora do abrigo (a V4). */
		PACIENTE,
		/** A barulhenta: se anuncia de longe (a V4 e a V6). */
		BARULHENTA,
		/** A silenciosa: sem som até menos de 8 blocos (a V6); a rara, nunca nas noites 1 e 2. */
		SILENCIOSA
	}

	/** Os pesos do sorteio, em %, na ordem do {@link Temperamento} (PROPOSTA; o medidor confere cada um de 5 a 35%). */
	static final int[] PESOS = {25, 24, 22, 21, 8};

	/** A silenciosa não nasce até esta noite (inclusive): as noites 1 e 2 ensinam pelo som. */
	public static final int SILENCIOSA_SO_DEPOIS_DA_NOITE = 2;

	private Temperamentos() {
	}

	/** O temperamento pode nascer na noite {@code noite} do jogador (a 1ª é a 1)? */
	public static boolean permitidoNaNoite(Temperamento t, int noite) {
		return t != Temperamento.SILENCIOSA || noite > SILENCIOSA_SO_DEPOIS_DA_NOITE;
	}

	/** O peso (em %) do temperamento no sorteio. */
	public static int peso(Temperamento t) {
		return PESOS[t.ordinal()];
	}
}
