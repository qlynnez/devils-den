package com.devilsden.carros;

/**
 * As PEÇAS QUE SE MEXEM dos trens e das máquinas (M4A1b), além das portas dos carros: o que o bloco do meio guarda a mais
 * (CarroBlockEntity, a tag "mecanismo") e o desenho aplica (CarroRenderer, com as partes do modelo achadas pelo nome:
 * ModeloDoCarro). A ficha sem a tag fica no REPOUSO: os truques retos e no lugar, a porta que corre toda aberta (quando a
 * porta está aberta), o garfo embaixo e a lança abaixada. Conta pura. Os números de cada veículo saem da geração (o lugar
 * dos trens é outra rodada); estes são só os limites.
 * <p>
 * OS SENTIDOS, num lugar só (⛑ 07/10/2026, a revisão do M4A1b; a crítica do M4A1, 3.9), no espaço do veículo (o do gerador e
 * do Blockbench: a frente em -z, a direita em +x, y para cima). O modelo do jogo tem o X e o Y trocados de sinal, e a rotação
 * de uma parte em volta de X e de Y troca de sentido (S·R·S; docs/aprendizados/o-modelo-invertido-inverte-a-rotacao.md): o
 * CarroRenderer põe os números abaixo com o sinal que dá estes sentidos, e o TrensTest confere a conta nos cantos.
 * <ul>
 * <li>o giro POSITIVO do truque leva a ponta da frente dele para a DIREITA do veículo (+x): o sentido horário, visto de
 * cima. Numa curva para a direita, o truque da frente gira positivo e o de trás, negativo (cada um segue o trilho debaixo
 * dele, e o corpo fica na corda). No modelo, yRot = +giro;</li>
 * <li>a lança POSITIVA sobe a ponta (a garra, em -z); no modelo, xRot = a do arquivo - lança, e a garra, filha dela, gira
 * +lança (fica de nível);</li>
 * <li>o garfo positivo sobe (no modelo, y - garfo); a corrida leva a porta para trás (+z, que o modelo não troca).</li>
 * <li>a inclinação POSITIVA do truque (a via contínua, 07/10/2026) sobe a ponta da frente dele (-z), em volta do pivô, depois
 * do corpo: o truque segue o trilho debaixo dele onde a rampa muda, e as rodas ficam nos trilhos. No modelo, xRot =
 * -inclinação (aplicada antes do giro: ModelPart, rotationZYX).</li>
 * </ul>
 *
 * @param giroTruque0 o giro do truque da frente ("truque_0"), em graus, em volta do pivô dele (o truque torto do
 *        descarrilado: até uns 35 graus; o sentido: acima)
 * @param giroTruque1 o giro do truque de trás ("truque_1")
 * @param soltos os truques que FALTAM (o bit k: o truque k; ele vira um veículo TRUQUE jogado ao lado)
 * @param corrida quanto a porta que corre anda, de 0 (fechada) a 1 (toda aberta: TipoDeCarro.corre), quando a porta está
 *        aberta (Carro.portaAberta)
 * @param garfo a altura do garfo da empilhadeira (px, de 0 a GARFO_MAXIMO)
 * @param lanca o quanto a lança do reach stacker sobe acima da abaixada (graus, de 0 a LANCA_MAXIMA; a garra fica de nível)
 * @param inclinaTruque0 a inclinação do truque da frente (graus, em relação ao corpo; positiva sobe a ponta da frente dele)
 * @param inclinaTruque1 a do truque de trás
 * @param base9 as juntas da BASE 9 (a decoração parte 3, a frente 3C, 31/10/2026): a casa, a lança, o braço, a caçamba, a articulação, a
 *        torre, a caçamba basculada e as peças que faltam (Base9; Base9.NADA nos de antes)
 */
public record Mecanismo(float giroTruque0, float giroTruque1, int soltos, float corrida, float garfo, float lanca, float inclinaTruque0,
		float inclinaTruque1, Base9 base9) {
	/** Os truques retos e no lugar, a porta toda aberta (se aberta), o garfo embaixo, a lança abaixada. */
	public static final Mecanismo REPOUSO = new Mecanismo(0, 0, 0, 1, 0, 0);
	/** O quanto o garfo sobe pela torre (px; lab/veiculos/empilhadeira.py). */
	public static final float GARFO_MAXIMO = 24;
	/** O quanto a lança sobe (graus; o reach stacker empilha até o 4º contêiner com uns 40). */
	public static final float LANCA_MAXIMA = 45;
	/** O giro maior de um truque torto (graus). */
	public static final float GIRO_MAXIMO = 40;
	/** A inclinação maior de um truque (graus): a rampa do metrô (1 em 8) muda até uns 14 graus de uma vez. */
	public static final float INCLINA_MAXIMA = 20;

	public Mecanismo(float giroTruque0, float giroTruque1, int soltos, float corrida, float garfo, float lanca) {
		this(giroTruque0, giroTruque1, soltos, corrida, garfo, lanca, 0, 0);
	}

	public Mecanismo(float giroTruque0, float giroTruque1, int soltos, float corrida, float garfo, float lanca, float inclinaTruque0,
			float inclinaTruque1) {
		this(giroTruque0, giroTruque1, soltos, corrida, garfo, lanca, inclinaTruque0, inclinaTruque1, Base9.NADA);
	}

	/** Só a base 9 (a máquina da mina, a caçamba basculada, a peça que falta): o resto no repouso. */
	public static Mecanismo daBase9(Base9 b) {
		return b == null || b.equals(Base9.NADA) ? REPOUSO : new Mecanismo(0, 0, 0, 1, 0, 0, 0, 0, b);
	}

	public Mecanismo {
		base9 = base9 == null ? Base9.NADA : base9;
		giroTruque0 = limitar(giroTruque0, -GIRO_MAXIMO, GIRO_MAXIMO);
		giroTruque1 = limitar(giroTruque1, -GIRO_MAXIMO, GIRO_MAXIMO);
		inclinaTruque0 = Float.isNaN(inclinaTruque0) ? 0 : limitar(inclinaTruque0, -INCLINA_MAXIMA, INCLINA_MAXIMA);
		inclinaTruque1 = Float.isNaN(inclinaTruque1) ? 0 : limitar(inclinaTruque1, -INCLINA_MAXIMA, INCLINA_MAXIMA);
		soltos &= 3;
		corrida = limitar(corrida, 0, 1);
		garfo = limitar(garfo, 0, GARFO_MAXIMO);
		lanca = limitar(lanca, 0, LANCA_MAXIMA);
	}

	/** O giro do truque k (graus). */
	public float giro(int k) {
		return k == 0 ? this.giroTruque0 : this.giroTruque1;
	}

	/** A inclinação do truque k (graus, em relação ao corpo). */
	public float inclina(int k) {
		return k == 0 ? this.inclinaTruque0 : this.inclinaTruque1;
	}

	/** O mesmo, com as inclinações dos truques. */
	public Mecanismo comInclinacoes(float frente, float tras) {
		return new Mecanismo(this.giroTruque0, this.giroTruque1, this.soltos, this.corrida, this.garfo, this.lanca, frente, tras, this.base9);
	}

	/** O truque k falta (foi arrancado)? */
	public boolean solto(int k) {
		return (this.soltos >> k & 1) != 0;
	}

	public boolean repouso() {
		return this.equals(REPOUSO);
	}

	private static float limitar(float v, float a, float b) {
		return Float.isNaN(v) ? a : Math.max(a, Math.min(b, v));
	}

	/**
	 * A BASE 9 (a decoração parte 3, a frente 3C, 31/10/2026; a lista §3.7 e o julgamento-1, "O Mecanismo novo dos veículos"): a POSE PARADA
	 * das máquinas (nada se mexe: as animações ficam por último), cada número aplicado a uma parte do modelo achada pelo nome (o CarroRenderer e
	 * o ModeloDoCarro), em volta do pivô dela, por cima da rotação do arquivo. Os sentidos, no espaço do gerador (a frente em -z, a direita em
	 * +x, y para cima), num lugar só:
	 * <ul>
	 * <li>o GIRO DA CASA (a parte "casa": a casa da escavadeira em cima das esteiras) e a ARTICULAÇÃO ("articulada": a frente da pá
	 * carregadeira em volta da junta do meio): o positivo leva a ponta da frente para a DIREITA (+x), o horário visto de cima, como o giro do
	 * truque (no modelo, yRot = +giro);</li>
	 * <li>as três JUNTAS ("junta_lanca", "junta_braco", "junta_cacamba", cada uma filha da de antes), a TORRE ("torre": a perfuratriz da 4C,
	 * de 0 a 90) e a CAÇAMBA BASCULADA ("basculante": a caçamba do fora de estrada, presa atrás): o positivo SOBE a ponta da frente (-z), como
	 * a lança de hoje (no modelo, xRot = a do arquivo - o número);</li>
	 * <li>AS PEÇAS QUE FALTAM ("falta_0" a "falta_7": a roda da pá, o pneu do fora de estrada, a caçamba da escavadeira; desde a frente 4C,
	 * 05/11/2026, as 8 persianas do caminhão de bombeiro): o bit k some com a parte "falta_k" (como o truque solto).</li>
	 * </ul>
	 * O CORPO INTEIRO INCLINADO (o tombador da 4R, o caminhão de lixo na rampa) é a inclinação do próprio Carro (a Pegada e o assento seguem);
	 * a EXCEÇÃO DO RAIO (a escada erguida do auto-escada, 4C) é o desenho da ficha (TipoDeCarro.desenho): a parte só de desenho pode passar dos
	 * 10 m, a colisão e o ALCANCE não mudam. Conta pura; os limites abaixo. A conta das juntas no mundo (onde a ponta vai parar) é a Juntas.
	 *
	 * @param giroCasa o giro da casa (graus, de -180 a 180)
	 * @param lanca a junta da lança (graus, de -60 a 85, sobre a do arquivo)
	 * @param braco a junta do braço (graus, de -160 a 160, sobre a do arquivo)
	 * @param cacamba a junta da caçamba (graus, de -180 a 180, sobre a do arquivo)
	 * @param articulacao a junta do meio da pá carregadeira (graus, de -40 a 40)
	 * @param torre a torre da perfuratriz (graus, de 0 a 90)
	 * @param basculada a caçamba basculada (graus, de 0 a 60)
	 * @param faltando as peças que faltam (o bit k: a parte "falta_k", de 0 a 7; o byte da ficha guarda as 8)
	 * @param extensao a EXTENSÃO da escada (a frente 4C, 05/11/2026: o auto-escada, EM 36), em px, de 0 a EXTENSAO_MAXIMA: os lances "lance_1" a
	 *        "lance_3" correm um dentro do outro, cada um um terço dela para a ponta da frente (-z, no espaço da junta da lança: no modelo, o z
	 *        menos o terço; o z o modelo não troca); 0 nos de antes (a ficha de antes não tem a chave)
	 */
	public record Base9(float giroCasa, float lanca, float braco, float cacamba, float articulacao, float torre, float basculada, int faltando,
			float extensao) {
		/** Nada da base 9 (os veículos de antes). */
		public static final Base9 NADA = new Base9(0, 0, 0, 0, 0, 0, 0, 0);
		public static final float LANCA_MINIMA = -60;
		public static final float LANCA_MAXIMA = 85;
		public static final float BRACO_MAXIMO = 160;
		public static final float CACAMBA_MAXIMA = 180;
		public static final float ARTICULACAO_MAXIMA = 40;
		public static final float TORRE_MAXIMA = 90;
		public static final float BASCULADA_MAXIMA = 60;
		/** A extensão maior da escada (px: os três lances, 22,5 m a mais; a frente 4C). */
		public static final float EXTENSAO_MAXIMA = 360;

		/** A base 9 sem a extensão (as máquinas da 3C e todos os de antes). */
		public Base9(float giroCasa, float lanca, float braco, float cacamba, float articulacao, float torre, float basculada, int faltando) {
			this(giroCasa, lanca, braco, cacamba, articulacao, torre, basculada, faltando, 0);
		}

		public Base9 {
			giroCasa = Float.isNaN(giroCasa) ? 0 : (float) (((giroCasa % 360) + 540) % 360 - 180);
			lanca = limitar(lanca, LANCA_MINIMA, LANCA_MAXIMA);
			braco = limitar(braco, -BRACO_MAXIMO, BRACO_MAXIMO);
			cacamba = limitar(cacamba, -CACAMBA_MAXIMA, CACAMBA_MAXIMA);
			articulacao = limitar(articulacao, -ARTICULACAO_MAXIMA, ARTICULACAO_MAXIMA);
			torre = limitar(torre, 0, TORRE_MAXIMA);
			basculada = limitar(basculada, 0, BASCULADA_MAXIMA);
			// ⛑ 05/11/2026 (a frente 4C): de 4 para 8 peças (as persianas do bombeiro); o byte da ficha (CarroBlockEntity) volta negativo
			// acima de 127, e a máscara o desfaz
			faltando &= 0xFF;
			extensao = limitar(extensao, 0, EXTENSAO_MAXIMA);
		}

		/** As peças que faltam no máximo (os grupos "falta_0" a "falta_7"). */
		public static final int FALTAS = 8;

		/** A parte "falta_k" falta? */
		public boolean falta(int k) {
			return (this.faltando >> k & 1) != 0;
		}

		/** O mesmo, com as juntas da máquina (a casa, a lança, o braço, a caçamba). */
		public static Base9 juntas(float giroCasa, float lanca, float braco, float cacamba, int faltando) {
			return new Base9(giroCasa, lanca, braco, cacamba, 0, 0, 0, faltando);
		}

		private static float limitar(float v, float a, float b) {
			return Float.isNaN(v) ? 0 : Math.max(a, Math.min(b, v));
		}
	}
}
