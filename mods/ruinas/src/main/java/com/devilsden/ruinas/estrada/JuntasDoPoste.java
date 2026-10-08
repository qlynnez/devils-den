package com.devilsden.ruinas.estrada;

import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Volume;

/**
 * AS JUNTAS DO POSTE (o pedido do dono de 07/10/2026, antes do M4A2: "O bloco de poste horizontal não se liga ao
 * vertical, assim como o bloco do semáforo não se conecta ao poste horizontal. Embora sejam objetos diferentes, eles
 * deveriam se unir de forma semelhante aos trilhos, o que é crucial"). Conta pura, sem nada do Minecraft.
 *
 * O defeito: o poste é um cano de 4 px no meio do bloco (6 a 10) e vai até o alto dele; o braço (o POSTE deitado) é o
 * mesmo cano na MEIA ALTURA (y 6 a 10) e ocupa o bloco vizinho inteiro (0 a 16). No cotovelo sobravam 6 px de vão entre
 * a face do poste e o começo do braço, e o poste passava 6 px acima dele; a luminária (11 a 16 do bloco de baixo) ficava
 * 6 px abaixo do braço.
 *
 * O conserto, como as cercas e o trilho: a peça de cada lugar sai da vizinhança, pela regra única daqui (a Sinalizacao,
 * os postes de luz da Estrada e os postes dos lotes no Construcao perguntam a ela; a regra lê o PLANO, nunca o mundo, e a
 * peça sai igual seja qual for o chunk gerado primeiro):
 * - o POSTE em pé sem poste em cima e com um braço ao lado, na mesma altura, apontando para ele, vira o COTOVELO: o cano
 *   sobe só até o alto do braço (10) e dobra para o lado dele até a face do bloco, na mesma seção (6 a 10): o braço do
 *   vizinho começa exatamente ali;
 * - com dois braços opostos (a cruz da igreja, o T), a CRUZ: o cano inteiro com os dois tocos até as faces;
 * - o braço com algo pendurado embaixo (a luminária, a cabeça do semáforo) e a ponta livre vira a PONTA: o cano termina
 *   2 px depois do meio, com a tampa, e a ABRAÇADEIRA no meio, onde o gancho da cabeça (ou o pescoço da luminária) entra;
 *   no meio do braço, só a abraçadeira;
 * - o braço em cima do poste, no fim de uma barra (a trave do gol), também é COTOVELO, virado para dentro da barra.
 * As peças quebradas (a ponta PARTIDA do braço, o TOCO arrancado, o pé do poste CAÍDO, partido junto do toco ou
 * arrancado com a chapa da base) não saem da vizinhança: quem planeja o estrago as escolhe.
 *
 * O bloco é o PecaDoPoste (mod Ruínas), na ordem desta Forma; a RETA é o próprio POSTE. Os modelos, em
 * lab/gera_mobiliario.py ("as juntas do poste"); o JuntasDoPosteTest confere a geometria dos modelos e as juntas no plano.
 */
public final class JuntasDoPoste {
	/** A forma da peça (a ordem é a do PecaDoPoste.Forma; acrescente no fim). */
	public enum Forma { RETO, COTOVELO, PONTA, ABRACADEIRA, PARTIDA, TOCO, CAIDO_PARTIDO, CAIDO_ARRANCADO, CRUZ }

	/** O que há numa célula, para a regra. */
	public enum Tipo {
		NADA,
		/** o cano em pé (o POSTE de eixo Y) */
		POSTE,
		/** o braço (o POSTE deitado) ao longo de X */
		BRACO_X,
		/** o braço ao longo de Z */
		BRACO_Z,
		/** o que pende de um braço: a luminária, a cabeça do semáforo pendurada */
		PENDURADO,
		OUTRO;

		boolean braco() {
			return this == BRACO_X || this == BRACO_Z;
		}
	}

	/** O plano em volta: o que há em cada célula. */
	public interface Grade {
		Tipo em(int x, int y, int z);
	}

	/** A peça de um lugar: a forma e o rumo (0 norte, 1 leste, 2 sul, 3 oeste; ver cada forma). */
	public record Junta(Forma forma, int rumo) {
		public static final Junta RETA = new Junta(Forma.RETO, 0);
	}

	private static final int[][] PASSOS = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};

	private JuntasDoPoste() {
	}

	/** O passo de um bloco no rumo: {dx, dz} (0 norte, 1 leste, 2 sul, 3 oeste). */
	public static int[] passo(int rumo) {
		return PASSOS[rumo & 3];
	}

	/** O braço deitado nesse eixo aponta para o rumo? (rumo ímpar: leste-oeste, eixo X) */
	private static boolean noEixo(Tipo t, int rumo) {
		return (rumo & 1) == 1 ? t == Tipo.BRACO_X : t == Tipo.BRACO_Z;
	}

	/**
	 * A junta do lugar (x, y, z), pela vizinhança. Para o POSTE em pé: o COTOVELO (o rumo é para onde o braço sai), a
	 * CRUZ (o rumo dá o eixo dos braços) ou a reta. Para o braço: a PONTA (o rumo é o da ponta livre, para fora do
	 * poste), a ABRAÇADEIRA (o rumo dá o eixo), o COTOVELO da barra em cima do poste (o rumo é para dentro da barra) ou o
	 * reto. Qualquer outra coisa: a reta.
	 */
	public static Junta junta(Grade g, int x, int y, int z) {
		Tipo aqui = g.em(x, y, z);
		if (aqui == Tipo.POSTE) {
			int primeiro = -1;
			int bracos = 0;
			boolean opostos = false;
			for (int r = 0; r < 4; r++) {
				int[] p = PASSOS[r];
				if (noEixo(g.em(x + p[0], y, z + p[1]), r)) {
					if (primeiro >= 0 && (r - primeiro) == 2) {
						opostos = true;
					}
					primeiro = primeiro < 0 ? r : primeiro;
					bracos++;
				}
			}
			if (bracos == 0) {
				return Junta.RETA;
			}
			if (bracos == 2 && opostos) {
				return new Junta(Forma.CRUZ, primeiro);
			}
			// o poste continua para cima: o braço de um lado só fica sem junta (não há caso nas ruas)
			return g.em(x, y + 1, z) == Tipo.POSTE ? Junta.RETA : new Junta(Forma.COTOVELO, primeiro);
		}
		if (!aqui.braco()) {
			return Junta.RETA;
		}
		int r1 = aqui == Tipo.BRACO_X ? 1 : 0;
		int r2 = r1 + 2;
		boolean a = ligado(g, x, y, z, r1, aqui);
		boolean b = ligado(g, x, y, z, r2, aqui);
		Tipo embaixo = g.em(x, y - 1, z);
		if (a != b && embaixo == Tipo.POSTE) {
			// o fim da barra em cima do poste (a trave): o cano do poste sobe e dobra para dentro da barra
			return new Junta(Forma.COTOVELO, a ? r1 : r2);
		}
		if (embaixo != Tipo.PENDURADO) {
			return Junta.RETA;
		}
		if (a && b) {
			return new Junta(Forma.ABRACADEIRA, r1);
		}
		if (a || b) {
			return new Junta(Forma.PONTA, a ? r2 : r1);
		}
		return new Junta(Forma.ABRACADEIRA, r1);
	}

	/** Do lado 'rumo' do braço há onde ele se prende (outro braço no mesmo eixo ou o poste em pé)? */
	private static boolean ligado(Grade g, int x, int y, int z, int rumo, Tipo eixo) {
		int[] p = PASSOS[rumo];
		Tipo t = g.em(x + p[0], y, z + p[1]);
		return t == eixo || t == Tipo.POSTE;
	}

	/** O que pende no lugar está debaixo de um braço? (a luminária pendurada, com o pescoço até o braço) */
	public static boolean debaixoDoBraco(Grade g, int x, int y, int z) {
		return g.em(x, y + 1, z).braco();
	}

	/** O que pende no lugar está em cima de um poste em pé? (a luminária sentada no alto do poste) */
	public static boolean emCimaDoPoste(Grade g, int x, int y, int z) {
		return g.em(x, y - 1, z) == Tipo.POSTE;
	}

	/**
	 * A grade de um prédio desenhado (o Volume do Arquiteto): o POSTE em pé, o CANO deitado (o rumo dá o eixo: ímpar é X,
	 * como no Construcao) e a LUMINÁRIA, que pende. O resto é NADA (o ar) ou OUTRO.
	 */
	public static Grade doVolume(Volume v) {
		return (x, y, z) -> {
			Peca p = v.em(x, y, z);
			return switch (p) {
				case POSTE -> Tipo.POSTE;
				case CANO -> (v.rumo(x, y, z) & 1) == 1 ? Tipo.BRACO_X : Tipo.BRACO_Z;
				case LUMINARIA -> Tipo.PENDURADO;
				case NADA, AR -> Tipo.NADA;
				default -> Tipo.OUTRO;
			};
		};
	}
}
