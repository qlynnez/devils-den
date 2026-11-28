package com.devilsden.criaturas.goals.caca;

import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.noite.ParametrosDoSusto;
import com.devilsden.criaturas.noite.Sorte;

/**
 * A CENA DO SUSTO pela semente (a J3, 26/11/2026; o pedido da J3, item 11: "nunca a mesma duas vezes"; a D5 (a) do escopo). Conta pura, a
 * mesma no servidor (os tempos da meta, o lado do bote) e no cliente da vítima (a câmera, o tremor, a vinheta, o som), que recebe só a semente,
 * o lado e a criatura. A semente mistura a da criatura, o tique do mundo e a vítima: a memória da V2 já impede a mesma criatura duas vezes
 * para o mesmo jogador, e aqui o resto da cena varia junto. Nenhuma imagem fixa: a cena é a própria criatura, no mundo.
 * <ul>
 * <li><b>O lado</b> ({@link Lado}): a FRENTE (ela acaba o bote diante do rosto dele; a câmera quase não gira), as COSTAS (ela acaba do lado de
 * onde veio, e a câmera gira até ela), DE BAIXO (ela chega rente ao chão, a câmera é puxada para baixo e ela se ergue no rosto dele) e DO
 * ALTO (só a que escala: a câmera puxada para cima, ela de pé por cima dele). A FRENTE pedida com ela atrás dele (a mais de
 * {@link #FRENTE_ATE} graus do olhar) vira as COSTAS: o bote em linha reta não a leva à frente dele sem passar por ele.</li>
 * <li><b>Os tempos:</b> o aviso (12 a 20 tiques), o susto (8 a 14), o puxão da câmera (2 a 4), o começo da vinheta dentro do susto.</li>
 * <li><b>O som:</b> a variante do impacto grave e a do chiado (os feitos por código no lab) e o tom de cada um. A voz dela no 108 (o grito ou
 * o alarme dela) é do tocador da V6, pelo genoma: os outros jogadores a ouvem também, e só a vítima recebe a semente da cena.</li>
 * </ul>
 * Os pesos dos lados e as faixas são PROPOSTA (o dono muda pelo que vir).
 */
public record CenaDoSusto(long semente, Lado lado, int aviso, int susto, int puxao, float tremor, int impacto, int chiado, float tomDoImpacto,
		float tomDoChiado, float vinhetaDesde, float fracaoDaInclinacao) {

	/** De que lado a cena vem. */
	public enum Lado {
		FRENTE, COSTAS, DE_BAIXO, DO_ALTO;

		/** O lado pelo número do pacote (o de fora da faixa, a FRENTE). */
		public static Lado de(int i) {
			Lado[] v = values();
			return i >= 0 && i < v.length ? v[i] : FRENTE;
		}
	}

	static final long SAL_CENA = 0xA1FA_6201L;
	static final long SAL_VITIMA = 0xA1FA_6202L;
	/** As variantes de cada som feito por código no lab (o impacto, o chiado): as entradas do {@code sounds.json}. */
	public static final int VARIANTES = 4;
	/** A FRENTE vale com ela até este ângulo do olhar dele (no chão); além, as COSTAS. */
	public static final double FRENTE_ATE = 100.0;
	/**
	 * Os pesos dos lados na que escala e na que não escala (a FRENTE, as COSTAS, DE BAIXO, DO ALTO). PROPOSTA. ⚑ O DO ALTO saiu do sorteio na
	 * 3ª rodada j3-susto (28/11/2026): a câmera inclinada para cima, sem ela lá em cima (ela não escala até o teto no bote), olhava por cima
	 * dela, e a cena do Baixo mostrou só a parede. Ela no teto, caindo no rosto dele, fica para depois (a lista do depois); o lado segue no
	 * enum, com o peso 0.
	 */
	static final double[] PESOS_QUE_ESCALA = {0.40, 0.33, 0.27, 0.0};
	static final double[] PESOS = {0.40, 0.33, 0.27, 0.0};

	/** A semente da cena: a da criatura, o tique do mundo e a vítima (os bits altos e baixos do UUID). */
	public static long semente(long daCriatura, long tique, long vitimaAlto, long vitimaBaixo) {
		long a = Genomas.mistura(daCriatura ^ SAL_CENA);
		long b = Genomas.mistura(tique + Genomas.mistura(vitimaAlto ^ SAL_VITIMA) + vitimaBaixo);
		return Genomas.mistura(a ^ b);
	}

	/** A cena da semente; {@code escala}: a criatura escala (o gene da V2), o único jeito do DO ALTO. */
	public static CenaDoSusto de(long semente, boolean escala) {
		Sorte s = new Sorte(semente);
		double[] pesos = escala ? PESOS_QUE_ESCALA : PESOS;
		double u = s.unidade();
		Lado lado = Lado.FRENTE;
		double soma = 0.0;
		for (Lado l : Lado.values()) {
			soma += pesos[l.ordinal()];
			if (u < soma) {
				lado = l;
				break;
			}
		}
		int aviso = s.entre(ParametrosDoSusto.AVISO_MIN, ParametrosDoSusto.AVISO_MAX);
		int susto = s.entre(ParametrosDoSusto.SUSTO_MIN, ParametrosDoSusto.SUSTO_MAX);
		int puxao = s.entre(ParametrosDoSusto.PUXAO_MIN, ParametrosDoSusto.PUXAO_MAX);
		float tremor = (float) s.entre(ParametrosDoSusto.TREMOR_MIN, ParametrosDoSusto.TREMOR_MAX);
		int impacto = s.entre(0, VARIANTES - 1);
		int chiado = s.entre(0, VARIANTES - 1);
		float tomDoImpacto = (float) s.entre(0.85, 1.08);
		float tomDoChiado = (float) s.entre(0.9, 1.15);
		float vinhetaDesde = (float) s.entre(0.0, 0.35);
		float fracaoDaInclinacao = (float) s.unidade();
		return new CenaDoSusto(semente, lado, aviso, susto, puxao, tremor, impacto, chiado, tomDoImpacto, tomDoChiado, vinhetaDesde,
				fracaoDaInclinacao);
	}

	/**
	 * A inclinação a mais da câmera no começo do puxão, em graus (+ é para baixo, como o {@code xRot} do jogo), pelo lado do mundo: DE BAIXO,
	 * de 10 a 20 para baixo; DO ALTO, de 10 a 20 para cima; nos outros, de −4 a 4. Ela cai a zero na 1ª metade do susto: a câmera acaba no
	 * rosto dela (a mira já desce à cabeça de quem rasteja; a rodada de 27/11/2026: com 35 a 55, DE BAIXO passava da vertical).
	 */
	public float inclinacao() {
		float f = this.fracaoDaInclinacao;
		return switch (this.lado) {
			case DE_BAIXO -> 10.0F + 10.0F * f;
			case DO_ALTO -> -(10.0F + 10.0F * f);
			default -> -4.0F + 8.0F * f;
		};
	}

	/** O lado no mundo: a FRENTE pedida com ela atrás dele (o ângulo no chão, de 0 a 180, maior que {@link #FRENTE_ATE}) vira as COSTAS. */
	public static Lado ladoNoMundo(Lado pedido, double anguloDelaNoOlharDele) {
		return pedido == Lado.FRENTE && anguloDelaNoOlharDele > FRENTE_ATE ? Lado.COSTAS : pedido;
	}

	/** A mesma cena com o lado do mundo (o servidor manda o lado; o cliente refaz o resto pela semente). */
	public CenaDoSusto comLado(Lado novo) {
		return novo == this.lado ? this
				: new CenaDoSusto(this.semente, novo, this.aviso, this.susto, this.puxao, this.tremor, this.impacto, this.chiado, this.tomDoImpacto,
						this.tomDoChiado, this.vinhetaDesde, this.fracaoDaInclinacao);
	}

	/** Ela acaba o bote diante do rosto dele (a FRENTE e o DO ALTO), e não do lado de onde veio? */
	public boolean naFrente() {
		return this.lado == Lado.FRENTE || this.lado == Lado.DO_ALTO;
	}

	/** Ela fica de pé desde o começo do susto (todos, menos DE BAIXO, que se ergue na metade). */
	public int dePeDesde() {
		return this.lado == Lado.DE_BAIXO ? this.susto / 2 : 0;
	}
}
