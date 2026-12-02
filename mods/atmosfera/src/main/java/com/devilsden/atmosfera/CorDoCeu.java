package com.devilsden.atmosfera;

import com.devilsden.atmosfera.ciclo.Ciclo;

/**
 * AS MISTURAS POR CIMA DA COR DO BIOMA (o céu e a neblina), contas puras usadas pelo {@code Ceu.cor} (a neblina), pelo
 * {@code CeuNubladoMixin} (o céu dos raios secos) e pelo {@code CeuDoErmoMixin} (a noite e a chuva do céu).
 * <p>
 * ⚑ O Topo do Nether, etapa 1 (02/12/2026; docs/design/estudos/topo-do-nether/01-etapa1-especificacao.md, 2.4 e 2.5, e as correções dos
 * críticos): no tipo do ermo, nenhuma mistura puxa mais a cor para um cinza fixo, que apagaria o vermelho, o amarelo e o roxo do bioma. O
 * alvo de cada mistura passa a ser a PRÓPRIA cor escalada ("alvo = cor × k"), com a mesma força de antes: as razões R/G, R/B e B/G ficam as
 * da cor de entrada (o CorDoCeuTest confere). Fora do ermo (os mundos de antes), tudo segue como era.
 * <ul>
 * <li>a manhã (a neblina): alvo = cor × 1,25, cada canal até 1 (não clareia a noite: relativa à cor, nunca o brilho fixo 0,8);</li>
 * <li>os raios secos na neblina: alvo = cor × 0,5, força {@code nublado·0,55};</li>
 * <li>os raios secos no céu: alvo = cor × 0,45, força {@code nublado·0,75};</li>
 * <li>a noite do céu: o piso {@link Ciclo#PISO_DA_NOITE} (6%) na escala do jogo;</li>
 * <li>a noite da neblina: os 3 canais × (y·0,94 + 0,06), por igual (o jogo puxa o azul com 0,91/0,09);</li>
 * <li>a chuva e a trovoada do jogo no céu: alvo = cor × 0,6 e cor × 0,2, as forças do jogo (0,75); na neblina, a chuva escurece os 3
 * canais por igual (× (1 − 0,5·chuva); o jogo deixava o azul com 0,4).</li>
 * </ul>
 * A poeira, a areia e as cinzas (os eventos) ficam como estavam nesta etapa (a decisão 4).
 */
public final class CorDoCeu {
	/** A neblina da manhã no ermo: o alvo é a cor × esta escala (cada canal até 1). */
	public static final float MANHA_NO_ERMO = 1.25F;
	public static final float NUBLADO_NA_NEBLINA = 0.5F;
	public static final float NUBLADO_NO_CEU = 0.45F;
	public static final float CHUVA_NO_CEU = 0.6F;
	public static final float TROVOADA_NO_CEU = 0.2F;

	private CorDoCeu() {
	}

	/**
	 * A cor da neblina com as misturas de agora (cada força de 0 a 1), a partir da cor que o jogo daria. {@code ermo}: o tipo do ermo, com
	 * as misturas que mantêm as razões; senão, as de antes.
	 */
	public static float[] neblina(float r, float g, float b, float nublado, float manha, float poeira, float areia, float cinzas, boolean ermo) {
		float[] cor = {r, g, b};
		if (ermo) {
			misturar(cor, r * NUBLADO_NA_NEBLINA, g * NUBLADO_NA_NEBLINA, b * NUBLADO_NA_NEBLINA, nublado * 0.55F);
			misturar(cor, Math.min(1, cor[0] * MANHA_NO_ERMO), Math.min(1, cor[1] * MANHA_NO_ERMO), Math.min(1, cor[2] * MANHA_NO_ERMO), manha * 0.25F);
		} else {
			misturar(cor, 0.30F, 0.31F, 0.33F, nublado * 0.55F);
			misturar(cor, 0.80F, 0.80F, 0.78F, manha * 0.25F);
		}
		misturar(cor, 0.55F, 0.55F, 0.52F, poeira * 0.85F);
		misturar(cor, 0.79F, 0.63F, 0.45F, areia * 0.9F);
		misturar(cor, 0.09F, 0.08F, 0.07F, cinzas * 0.95F);
		return cor;
	}

	/** O céu dos raios secos ({@code n} de 0 a 1) sobre a cor {r, g, b} que o jogo deu. */
	public static double[] ceuFechado(double r, double g, double b, float n, boolean ermo) {
		double quanto = n * 0.75;
		if (ermo) {
			double k = 1 - quanto * (1 - NUBLADO_NO_CEU);
			return new double[] {r * k, g * k, b * k};
		}
		double cinza = (r * 0.3 + g * 0.59 + b * 0.11) * 0.45;
		return new double[] {lerp(quanto, r, cinza), lerp(quanto, g, cinza), lerp(quanto, b, cinza * 1.05)};
	}

	/**
	 * A escala do céu no ermo (o {@code h} do ClientLevel.getSkyColor), com o piso da noite e a chuva e a trovoada do jogo dobradas nela
	 * (o alvo cinza vira a própria cor × 0,6 e × 0,2, com a força 0,75 do jogo). Como é uma escala única nos 3 canais, as razões ficam.
	 */
	public static float escalaDoCeu(float h, float chuva, float trovoada) {
		float e = Math.max(h, Ciclo.PISO_DA_NOITE);
		e *= 1 - chuva * 0.75F * (1 - CHUVA_NO_CEU);
		e *= 1 - trovoada * 0.75F * (1 - TROVOADA_NO_CEU);
		return e;
	}

	/** A escala da neblina pela claridade {@code y} (0 a 1) no ermo: os 3 canais por igual. */
	public static float escalaDaNeblina(float y) {
		return y * 0.94F + 0.06F;
	}

	/** A escala da chuva na neblina do ermo, a mesma nos 3 canais (o jogo: 1 − 0,5·chuva no R e no G, 1 − 0,4·chuva no B). */
	public static float chuvaNaNeblina(float chuva) {
		return 1 - chuva * 0.5F;
	}

	private static void misturar(float[] cor, float r, float g, float b, float quanto) {
		cor[0] = cor[0] + quanto * (r - cor[0]);
		cor[1] = cor[1] + quanto * (g - cor[1]);
		cor[2] = cor[2] + quanto * (b - cor[2]);
	}

	private static double lerp(double t, double a, double b) {
		return a + t * (b - a);
	}
}
