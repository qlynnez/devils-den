package com.devilsden.terra;

/**
 * As cores da tela da vitória (o Topo do Nether, etapa 5, 03/12/2026; a especificação 05-etapa5, 5.3; PROPOSTA, o dono aprova pela foto).
 * O dono é daltônico: o texto se separa do fundo pelo BRILHO, conferido por número (o {@code TelaDaVitoriaCoresTest}: o contraste WCAG pela
 * luminância relativa, pelo menos 10:1). Fica numa classe sem o cliente, para o teste não iniciar o jogo.
 */
public final class CoresDaVitoria {
	/** O fundo cheio: quase preto, puxado ao vermelho do ermo. */
	public static final int FUNDO = 0xFF0C0808;
	/** O título ("Vitória"), com escala 2. */
	public static final int TITULO = 0xFFECE2DC;
	/** As linhas (o subtítulo e o dia). */
	public static final int LINHA = 0xFFC8BCB4;
	/** O contraste mínimo do texto contra o fundo. */
	public static final double CONTRASTE_MINIMO = 10.0;

	private CoresDaVitoria() {
	}

	/** A luminância relativa (WCAG 2.x) de uma cor 0xAARRGGBB. */
	public static double luminancia(int argb) {
		return 0.2126 * canal((argb >> 16) & 0xFF) + 0.7152 * canal((argb >> 8) & 0xFF) + 0.0722 * canal(argb & 0xFF);
	}

	private static double canal(int c) {
		double v = c / 255.0;
		return v <= 0.03928 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
	}

	/** O contraste WCAG entre duas cores (1 a 21). */
	public static double contraste(int a, int b) {
		double la = luminancia(a);
		double lb = luminancia(b);
		return (Math.max(la, lb) + 0.05) / (Math.min(la, lb) + 0.05);
	}
}
