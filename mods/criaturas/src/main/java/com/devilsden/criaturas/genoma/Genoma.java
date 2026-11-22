package com.devilsden.criaturas.genoma;

import java.util.List;

import com.devilsden.criaturas.corpo.Ossos;
import com.devilsden.criaturas.genoma.Temperamentos.Temperamento;

/**
 * O GENOMA de uma criatura: o que a semente decide sobre o corpo e o jeito dela (a Alpha jogável; o plano da Alpha, 2.1 "O genoma"; o genoma
 * da Alpha é da V2, pacote 1, 20/11/2026: {@code docs/design/estudos/alpha-jogavel/lista-v2.md}).
 * <p>
 * O CONTRATO (da V0, 19/11/2026, que fica): o genoma sai SÓ da semente ({@link Genomas#sortear(long)}, conta pura, no lado comum), a semente é
 * {@code long} (nunca {@code double}: a lição a-semente-no-double-perde-os-bits), a entidade o aplica DEPOIS do construtor
 * ({@code CriaturaDoVirus.aplicarGenoma()}), e ficam o {@link #largura()}, o {@link #altura(boolean)}, o {@link #alcance()}, o
 * {@link #escala()}, a {@link #velocidade()}, o {@link #escalador()} e a {@link #letraDaForma()}, que o tronco e o desenho usam.
 * <p>
 * A V2 deu os 27 eixos da Alpha (o pedido da V2, 4.1): o plano, a idade, os braços em 12 encaixes (as juntas, o comprimento, a grossura, a
 * abertura, os dedos, o apoio), a quebra do tronco, a cabeça (quantas, o lugar, o giro, o pescoço), a boca, a massa e os tumores, o lado, o
 * ritmo do passo, as mãos, a espinha, os brotos, a pele (o preto e a umidade), a voz (a faixa, o tom, o timbre da família), o temperamento,
 * a que escala, a que cava e o vestígio do hospedeiro (raro). Nenhum traço em 100% (o medidor confere: o {@code VariedadeDaCriaturaTest}).
 * A igualdade é por valor (as listas são imutáveis): o mesmo genoma para a mesma semente, em qualquer máquina.
 *
 * @param semente      a semente de onde tudo sai
 * @param forma        a forma do corpo do trailer (os 47 caroços da V1): 0 = A, 1 = B (a massa à esquerda), 2 = C (a massa à direita); sai do
 *                     {@link #lado()}
 * @param escala       o tamanho, × o desenho e × a caixa (de 0,70 a 1,40; a caixa tem o teto {@link #LARGURA_MAXIMA})
 * @param velocidade   × a velocidade de partida (o modificador do atributo; de 0,92 a 1,08, pela idade)
 * @param alcance      quanto o corpo desenhado passa da caixa, em blocos, para cada lado (a caixa de recorte do desenho)
 * @param escalador    a que escala (a navegação da aranha; a V4)
 * @param plano        o plano do corpo (o trailer, a aranha de braços, a arrastada sem pernas)
 * @param idade        jovem, adulta ou velha (puxa o tamanho, os braços, a massa, a velocidade e o tom)
 * @param bracos       os braços, de 2 a 9, cada um num encaixe diferente (na ordem de {@link #ENCAIXES})
 * @param quebra       a quebra do tronco
 * @param cabeca       a cabeça: quantas (0 e 2 raras), o lugar, o giro e o pescoço
 * @param boca         a boca
 * @param massa        a grossura do tronco, de magra (0,75) a inchada (1,35)
 * @param tumores      os tumores, de 0 a 12
 * @param lado         o lado da massa, dos tumores, dos brotos e dos braços a mais
 * @param passo        o ritmo do passo (a V3 o usa no rastejar procedural)
 * @param maos         a base das mãos (cada braço tem os dedos dele)
 * @param espinha      as vértebras saltadas, os espinhos e as costelas
 * @param brotos       os brotos de braço novo, de 0 a 3, nos encaixes sem braço
 * @param pele         o preto, a umidade, as manchas e a textura
 * @param voz          a faixa da voz, o tom, o ritmo, o som do passo e o timbre da família (a V6 lê)
 * @param temperamento o temperamento (o comportamento é da V4)
 * @param cavadora     a que cava até o jogador num buraco fechado (a V4)
 * @param vestigio     o vestígio do hospedeiro (raro; a pergunta Q31)
 */
public record Genoma(long semente, int forma, float escala, float velocidade, float alcance, boolean escalador, Plano plano, Idade idade,
		List<Braco> bracos, Quebra quebra, Cabeca cabeca, Boca boca, float massa, List<Tumor> tumores, Lado lado, Passo passo, Maos maos,
		Espinha espinha, List<Broto> brotos, Pele pele, Voz voz, Temperamento temperamento, boolean cavadora, Vestigio vestigio) {
	/** As formas do corpo do trailer (A, B, C). */
	public static final int FORMAS = 3;
	/** A caixa de partida (o plano da Alpha, 2.1): 0,9 de largura; 1,25 de altura rastejando e 2,2 de pé. */
	public static final float LARGURA = 0.9F;
	public static final float ALTURA_RASTEJANDO = 1.25F;
	public static final float ALTURA_DE_PE = 2.2F;
	/**
	 * O teto da largura da caixa: ela passa no vão de 1 bloco (e na porta aberta) em qualquer escala; a caixa não segue o desenho. 0,89 desde
	 * 22/11/2026 (a decisão do integrador, a 7ª onda da revisão): a maior largura MEDIDA passando no vão de 1 × 2 sem porta, em 49 tiques; a
	 * 0,99 de antes cabia com 0,005 de cada lado e ficava presa na boca do vão até a saída de emergência a levar.
	 */
	public static final float LARGURA_MAXIMA = 0.89F;
	/** A escala: de 0,70 a 1,40 (o pedido da V2, 4.1); a gigante a partir de 1,25. */
	public static final float ESCALA_MIN = 0.70F;
	public static final float ESCALA_MAX = 1.40F;
	public static final float GIGANTE = 1.25F;
	/** A maior caixa possível (o diretor confere o lugar de nascer por ela, ou pela do genoma escolhido). */
	public static final float ALTURA_MAXIMA_RASTEJANDO = ALTURA_RASTEJANDO * ESCALA_MAX;

	/**
	 * Os 12 ENCAIXES dos braços: os 6 do trailer (na ordem do {@link Ossos#ENCAIXES}) e os 6 novos. {@code _e} é a esquerda da criatura,
	 * {@code _d} a direita. Os ossos dos braços seguem o nome {@code braco_<encaixe>_<n>} e {@code mao_<encaixe>} ({@link Ossos#braco}).
	 */
	public static final List<String> ENCAIXES = List.of(
			"a_e", "a_d", // os ombros (o tronco_b)
			"b_e", "b_d", // as costas baixas (o tronco_a)
			"c_d", "c_e", // a barriga (o tronco_a)
			"d_e", "d_d", // as costas altas (o tronco_b), novos
			"e_e", "e_d", // o quadril, novos
			"f", // a nuca (o pescoco_a), novo
			"g"); // o peito (o tronco_b, na frente), novo

	public enum Plano {
		/** O do trailer: o tronco quebrado, as 2 pernas e os braços. */
		TRAILER,
		/** A aranha de braços: só braços, 6 a 8 apoios, o tronco suspenso, sem pernas. */
		ARANHA,
		/** A arrastada: sem pernas, a metade de baixo é massa, puxa-se com 2 a 4 braços. */
		ARRASTADA
	}

	public enum Idade {
		JOVEM, ADULTA, VELHA
	}

	public enum Lado {
		ESQUERDA, DIREITA, OS_DOIS, NENHUM
	}

	/** Onde o tronco quebra. */
	public enum Onde {
		/** O tronco reto (nem o "tronco quebrado" em 100%). */
		NENHUMA,
		/** Na cintura (o {@code tronco_a} gira sobre o quadril). */
		CINTURA,
		/** No peito (o {@code tronco_b} gira sobre o {@code tronco_a}). */
		PEITO,
		/** As duas, em "Z" (a cintura para um lado, o peito para o outro). */
		AS_DUAS
	}

	/** Para onde o tronco quebra. */
	public enum Direcao {
		FRENTE, LADO_ESQUERDO, LADO_DIREITO, TRAS
	}

	/** O lugar da cabeça. */
	public enum Lugar {
		EM_CIMA, NO_PEITO, NAS_COSTAS, PENDURADA
	}

	public enum TipoDeBoca {
		/** A mandíbula pendurada (10 a 60°). */
		PENDURADA,
		/** A mandíbula partida em duas. */
		PARTIDA,
		/** Uma boca vertical no peito (a única das criaturas sem cabeça). */
		NO_PEITO,
		NENHUMA
	}

	/** O andar grosso (o da assinatura), do ritmo do passo. */
	public enum Andar {
		CURTO_E_RAPIDO, MEDIO, LONGO_E_LENTO, MANCO
	}

	/** A faixa da voz (o subconjunto dos pedaços de som; a V6). */
	public enum FaixaDaVoz {
		ESTALOS, RESPIRACAO, GEMIDO, ASPERA
	}

	public enum SomDoPasso {
		MOLHADO, SECO, ESTALADO
	}

	public enum TipoDeVestigio {
		NENHUM, BOTA, CAPACETE, ALCA
	}

	/**
	 * Um braço.
	 *
	 * @param encaixe        o encaixe (um de {@link #ENCAIXES})
	 * @param segmentos      as juntas: de 2 a 6 segmentos
	 * @param comprimento    × o comprimento do encaixe ({@link #referenciaDoComprimento}), de 0,60 a 1,60
	 * @param grossura       × a grossura do encaixe, de 0,70 a 1,40
	 * @param aberturaFrente o ângulo de base para a frente (+) ou para trás (−), de −25 a 25°
	 * @param aberturaLado   o ângulo de base para fora (+) ou para dentro (−), de −20 a 20°
	 * @param dedos          os dedos da mão, de 2 a 8
	 * @param apoio          se toca o chão no passo (os apoios do rastejar)
	 */
	public record Braco(String encaixe, int segmentos, float comprimento, float grossura, float aberturaFrente, float aberturaLado, int dedos,
			boolean apoio) {
		public String ancora() {
			return Genoma.ancora(this.encaixe);
		}

		/** O comprimento até o punho, em px do modelo. */
		public float comprimentoPx() {
			return this.comprimento * referenciaDoComprimento(this.encaixe);
		}
	}

	/**
	 * A quebra do tronco.
	 *
	 * @param quanto o ângulo, de 20 a 110° (0 na {@link Onde#NENHUMA})
	 * @param torcao a torção, de −60 a 60°
	 */
	public record Quebra(Onde onde, float quanto, Direcao direcao, float torcao) {
	}

	/**
	 * A cabeça.
	 *
	 * @param numero    0 (só a boca no tronco), 1 ou 2 (a 2ª atrofiada); 0 e 2 raras
	 * @param lugar     onde fica a cabeça (a principal)
	 * @param giro      o giro em torno do eixo da frente, de 60 a 180° (o sinal é o lado); 0 sem cabeça
	 * @param pescoco   os segmentos do pescoço, de 0 a 5
	 * @param pescocoPx o comprimento do pescoço, de 0 a 12 px
	 */
	public record Cabeca(int numero, Lugar lugar, float giro, int pescoco, float pescocoPx) {
	}

	/** A boca: o tipo e o ângulo da mandíbula pendurada (10 a 60°; 0 nas outras). */
	public record Boca(TipoDeBoca tipo, float angulo) {
	}

	/**
	 * Um tumor.
	 *
	 * @param osso    a âncora: um osso do trailer ou o 1º segmento de um braço ({@code braco_<encaixe>_1})
	 * @param aoLongo onde, ao longo do osso (0 a 1, da base à ponta)
	 * @param emVolta onde, em volta do osso (0 a 1: 0 a frente, 0,25 a esquerda, 0,5 trás, 0,75 a direita)
	 * @param tamanho de 1,5 a 6 px
	 * @param peca    a peça da família (0 a 3)
	 */
	public record Tumor(String osso, float aoLongo, float emVolta, float tamanho, int peca) {
	}

	/**
	 * O ritmo do passo (a V3, o rastejar procedural).
	 *
	 * @param ordem       a ordem dos apoios, de 0 a 719 (a permutação de 6; a V3 a estende a mais apoios)
	 * @param noChao      o tempo no chão, de 0,5 a 0,8 da volta
	 * @param comprimento o passo, de 3 a 12 px
	 * @param altura      a altura do passo, de 2 a 6 px
	 * @param cadencia    × as voltas por segundo, de 0,8 a 1,25
	 * @param manco       o apoio que nunca toca o chão (o índice na lista dos apoios: as pernas primeiro e depois os braços de apoio, na
	 *                    ordem dos encaixes), ou −1
	 */
	public record Passo(int ordem, float noChao, float comprimento, float altura, float cadencia, int manco) {
		/** O andar grosso: manco, ou pelo passo (curto até 6 px, longo acima de 9). */
		public Andar andar() {
			if (this.manco >= 0) {
				return Andar.MANCO;
			}
			return this.comprimento < 6.0F ? Andar.CURTO_E_RAPIDO : this.comprimento > 9.0F ? Andar.LONGO_E_LENTO : Andar.MEDIO;
		}
	}

	/** A base das mãos: os dedos da criatura (cada braço varia ±1), o comprimento dos dedos (1,5 a 6 px), em leque, com unha. */
	public record Maos(int dedos, float comprimentoDosDedos, boolean leque, boolean unhas) {
	}

	/** A espinha: as vértebras saltadas (0 a 10), os espinhos (o comprimento, 1 a 4 px; 0 sem), as costelas para fora. */
	public record Espinha(int vertebras, float espinhos, boolean costelas) {
	}

	/** Um broto de braço novo: o encaixe (sem braço) e o crescimento de partida (0,10 a 0,90). */
	public record Broto(String encaixe, float crescimento) {
	}

	/**
	 * A pele, sempre preta (a lore): a textura (0 a 7; o pacote 2 usa o resto pelo número de texturas da V1), o preto (0 o mais escuro, sRGB
	 * ~15; 1 o menos escuro, sRGB ~40), a umidade (0 a 1) e as manchas úmidas (10 a 40).
	 */
	public record Pele(int textura, float preto, float umidade, int manchas) {
	}

	/**
	 * A voz (a V6 lê).
	 *
	 * @param faixa           o subconjunto dos pedaços de som
	 * @param tom             o tom, de 0,75 a 1,25 (pela idade)
	 * @param ritmo           o ritmo dos estalos e da respiração, de 0,7 a 1,3
	 * @param passo           o som do passo dela (somado ao do material do chão)
	 * @param timbreDaFamilia se tem o timbre de alarme da família (60 a 80%: a pergunta Q27)
	 * @param alarme          o alarme só dela, de 0 a 15, quando não tem o da família
	 */
	public record Voz(FaixaDaVoz faixa, float tom, float ritmo, SomDoPasso passo, boolean timbreDaFamilia, int alarme) {
	}

	/** O vestígio do hospedeiro (raro, preto: Q31): o tipo, o osso, onde nele e o giro (0 a 360°). */
	public record Vestigio(TipoDeVestigio tipo, String osso, float aoLongo, float emVolta, float giro) {
		public static final Vestigio NENHUM = new Vestigio(TipoDeVestigio.NENHUM, "", 0.0F, 0.0F, 0.0F);

		public boolean existe() {
			return this.tipo != TipoDeVestigio.NENHUM;
		}
	}

	// ---------------------------------------------------------------- a caixa e o desenho (o contrato da V0)

	/** A largura da caixa (rastejando e de pé): 0,9 × a escala, com o teto {@link #LARGURA_MAXIMA} (passa no vão de 1 bloco). */
	public float largura() {
		return Math.min(LARGURA * this.escala, LARGURA_MAXIMA);
	}

	/** A altura da caixa: de pé ou rastejando (a postura é a marca {@link Marcas#DE_PE}). */
	public float altura(boolean dePe) {
		return (dePe ? ALTURA_DE_PE : ALTURA_RASTEJANDO) * this.escala;
	}

	/** A letra da forma, como a biblioteca de peças a chama ({@code forma_a}, {@code forma_b}, {@code forma_c}). */
	public char letraDaForma() {
		return (char) ('a' + this.forma);
	}

	// ---------------------------------------------------------------- o que a V5 e a V4 perguntam

	/** A gigante (a escala ≥ 1,25): só ao ar livre (o filtro da V5). */
	public boolean gigante() {
		return this.escala >= GIGANTE;
	}

	/**
	 * A pegada, em blocos: a largura do corpo rastejando (o trailer mede 1,97 m com os braços de comprimento 1), × a escala, × o braço médio dos
	 * apoios, × o plano (a aranha abre mais, a arrastada menos). ESTIMATIVA da conta; o pacote 2 mede no desenho. A V5 filtra os interiores por
	 * ela (a pegada ≤ 1,5 × a largura do corredor).
	 */
	public float pegada() {
		float soma = 0.0F;
		int n = 0;
		for (Braco b : this.bracos) {
			if (b.apoio()) {
				soma += b.comprimento();
				n++;
			}
		}
		float base = n == 0 ? 0.9F : 0.55F + 1.42F * (soma / n);
		float plano = this.plano == Plano.ARANHA ? 1.15F : this.plano == Plano.ARRASTADA ? 0.85F : 1.0F;
		return base * plano * this.escala;
	}

	/** Os apoios do passo: as pernas (2 no plano do trailer) e os braços de apoio. */
	public int apoios() {
		int n = this.plano == Plano.TRAILER ? 2 : 0;
		for (Braco b : this.bracos) {
			if (b.apoio()) {
				n++;
			}
		}
		return n;
	}

	/** O braço do encaixe, ou null. */
	public Braco braco(String encaixe) {
		for (Braco b : this.bracos) {
			if (b.encaixe().equals(encaixe)) {
				return b;
			}
		}
		return null;
	}

	public boolean temBraco(String encaixe) {
		return this.braco(encaixe) != null;
	}

	/** O broto do genoma no encaixe, ou null. */
	public Broto broto(String encaixe) {
		for (Broto b : this.brotos) {
			if (b.encaixe().equals(encaixe)) {
				return b;
			}
		}
		return null;
	}

	/** O andar grosso (o da assinatura). */
	public Andar andar() {
		return this.passo.andar();
	}

	/** Tem o timbre de alarme da família? (a V6) */
	public boolean timbreDaFamilia() {
		return this.voz.timbreDaFamilia();
	}

	// ---------------------------------------------------------------- os encaixes

	/** O osso onde o encaixe se prende. */
	public static String ancora(String encaixe) {
		return switch (encaixe.charAt(0)) {
			case 'a', 'd', 'g' -> Ossos.TRONCO_B;
			case 'b', 'c' -> Ossos.TRONCO_A;
			case 'e' -> Ossos.QUADRIL;
			case 'f' -> Ossos.PESCOCO_A;
			default -> throw new IllegalArgumentException("encaixe desconhecido: " + encaixe);
		};
	}

	/** O índice do encaixe em {@link #ENCAIXES} (de 0 a 11). */
	public static int indiceDoEncaixe(String encaixe) {
		int i = ENCAIXES.indexOf(encaixe);
		if (i < 0) {
			throw new IllegalArgumentException("encaixe desconhecido: " + encaixe);
		}
		return i;
	}

	/** O lado do encaixe: −1 a direita, +1 a esquerda, 0 no meio (a nuca e o peito). */
	public static int ladoDoEncaixe(String encaixe) {
		return encaixe.endsWith("_e") ? 1 : encaixe.endsWith("_d") ? -1 : 0;
	}

	/** O comprimento de referência do braço do encaixe, em px: 21 (os grandes, os do trailer a e b), 8 (a barriga), 12 (a nuca e o peito). */
	public static float referenciaDoComprimento(String encaixe) {
		return switch (encaixe.charAt(0)) {
			case 'c' -> 8.0F;
			case 'f', 'g' -> 12.0F;
			default -> 21.0F;
		};
	}

	/** A grossura de referência do braço do encaixe, em px (o trailer: 1,6 a 2,4 nos grandes, 0,9 a 1,1 na barriga). */
	public static float referenciaDaGrossura(String encaixe) {
		return switch (encaixe.charAt(0)) {
			case 'c' -> 1.0F;
			case 'f', 'g' -> 1.4F;
			default -> 2.0F;
		};
	}

	/** Os segmentos do braço do trailer no encaixe (4 nos pares a e b, 3 no c; 0 nos encaixes novos). */
	public static int segmentosDoTrailer(String encaixe) {
		return switch (encaixe.charAt(0)) {
			case 'a', 'b' -> 4;
			case 'c' -> 3;
			default -> 0;
		};
	}
}
