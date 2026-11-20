package com.devilsden.criaturas.noite;

import java.util.Locale;

import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genomas;

/**
 * A SELEÇÃO PELO CONTEXTO (a V5, pacote 1, 20/11/2026; o pedido da V5, 4.5; o plano da Alpha, 2.1 "A noite como jogo", itens 8 e 12): entre
 * {@link ParametrosDaNoite#CANDIDATAS} sementes candidatas, o diretor escolhe a que serve ao lugar e ao jogador ANTES do
 * {@code addFreshEntity} (a semente vai na criatura e no registro da noite). Conta pura.
 * <ul>
 * <li><b>a memória:</b> nunca uma assinatura que o jogador já viu ({@link MemoriaDoJogador});</li>
 * <li><b>a silenciosa nunca na N1 e na N2</b> (a regra que nunca afrouxa: sem nenhuma, mais candidatas);</li>
 * <li><b>no interior:</b> a pegada (a largura dela) ≤ 1,5 × a largura do corredor, e nenhuma gigante (as gigantes só ao ar livre);</li>
 * <li><b>a preferência:</b> o jogador no alto sem caminho pede a que escala; o buraco fechado, a que cava.</li>
 * </ul>
 * Sem nenhuma que passe em tudo, os filtros afrouxam nesta ordem: a preferência, o interior, a memória. Os FILTROS do genoma são da V2 (o
 * pacote 1 dá "a que escala", "a que cava", "a pegada", a gigante, a silenciosa e a assinatura grossa); até ela, os {@link #PROVISORIOS}
 * leem o genoma provisório da V0 (ninguém escala, cava, é gigante ou silenciosa; a pegada é a largura da caixa).
 */
public final class SelecaoPeloContexto {
	static final long SAL_CANDIDATAS = 0xA1FA_0501L;

	/** O lugar e o jogador na hora de escolher. */
	public record Contexto(boolean interior, double corredor, boolean noAlto, boolean buracoFechado, int degrau) {
		/** Ao ar livre, no chão, sem nada a pedir. */
		public static Contexto livre(int degrau) {
			return new Contexto(false, 99.0, false, false, degrau);
		}

		public String descrever() {
			return String.format(Locale.ROOT, "%s%s%s, N%d", this.interior ? String.format(Locale.ROOT, "interior (corredor %.1f)", this.corredor)
					: "ar livre", this.noAlto ? ", no alto" : "", this.buracoFechado ? ", buraco fechado" : "", this.degrau);
		}
	}

	/** O que o diretor pergunta ao genoma (a V2 enche; os provisórios leem o da V0). */
	public interface Filtros {
		boolean escala(long semente);

		boolean cava(long semente);

		/** A largura dela, em blocos (a pegada). */
		double pegada(long semente);

		boolean gigante(long semente);

		boolean silenciosa(long semente);

		long assinatura(long semente);
	}

	/** Os filtros do genoma provisório da V0 (a V2 troca o corpo; o contrato fica). */
	public static final Filtros PROVISORIOS = new Filtros() {
		@Override
		public boolean escala(long semente) {
			return Genomas.sortear(semente).escalador();
		}

		@Override
		public boolean cava(long semente) {
			return false;
		}

		@Override
		public double pegada(long semente) {
			Genoma g = Genomas.sortear(semente);
			return g.largura();
		}

		@Override
		public boolean gigante(long semente) {
			return false;
		}

		@Override
		public boolean silenciosa(long semente) {
			return false;
		}

		@Override
		public long assinatura(long semente) {
			return Genomas.assinatura(semente);
		}
	};

	private static Filtros atuais = PROVISORIOS;

	/** Os filtros de agora (os provisórios até a V2 pôr os dela). */
	public static Filtros atuais() {
		return atuais;
	}

	/** A V2 (pacote 1) põe os filtros do genoma dela (no registro do mod); null volta aos provisórios. */
	public static void definir(Filtros f) {
		atuais = f == null ? PROVISORIOS : f;
	}

	/** A escolha: a semente, quantos filtros afrouxaram (0 a 3) e o porquê (o registro e o {@code /dd criatura diretor}). */
	public record Escolha(long semente, int afrouxou, String porque) {
	}

	private SelecaoPeloContexto() {
	}

	/** A candidata i da semente base (conta pura). */
	public static long candidata(long base, int i) {
		return Genomas.mistura(base ^ SAL_CANDIDATAS ^ Genomas.mistura(i + 1L));
	}

	/** Escolhe a semente entre as candidatas da base. */
	public static Escolha escolher(long base, Contexto ctx, MemoriaDoJogador memoria, Filtros f) {
		int n = ParametrosDaNoite.CANDIDATAS;
		for (int nivel = 0; nivel <= 3; nivel++) {
			// sem nenhuma que passe na regra que nunca afrouxa, mais candidatas (até 4 vezes)
			for (int i = 0; i < n * 4; i++) {
				if (i >= n && nivel < 3) {
					break;
				}
				long c = candidata(base, i);
				if (passa(c, ctx, memoria, f, nivel)) {
					return new Escolha(c, nivel, porque(nivel, ctx, i));
				}
			}
		}
		// nenhuma das 64 passou nem na regra da silenciosa: a 1ª (o caso não acontece com os temperamentos de 5 a 10%)
		return new Escolha(candidata(base, 0), 4, "nenhuma candidata passou; a 1ª");
	}

	static boolean passa(long c, Contexto ctx, MemoriaDoJogador memoria, Filtros f, int nivel) {
		if (ctx.degrau() < ParametrosDaNoite.SILENCIOSA_DESDE && f.silenciosa(c)) {
			return false;
		}
		if (nivel < 3 && memoria.viu(f.assinatura(c))) {
			return false;
		}
		if (nivel < 2 && ctx.interior() && (f.gigante(c) || f.pegada(c) > ParametrosDaNoite.PEGADA_POR_CORREDOR * ctx.corredor())) {
			return false;
		}
		if (nivel < 1) {
			if (ctx.noAlto() && !f.escala(c)) {
				return false;
			}
			if (ctx.buracoFechado() && !f.cava(c)) {
				return false;
			}
		}
		return true;
	}

	static String porque(int nivel, Contexto ctx, int i) {
		String afrouxou = switch (nivel) {
			case 0 -> "todos os filtros";
			case 1 -> "sem a preferência (" + (ctx.noAlto() ? "a que escala" : "") + (ctx.buracoFechado() ? " a que cava" : "") + ")";
			case 2 -> "sem a pegada do interior";
			default -> "sem a memória (todas já vistas)";
		};
		return String.format(Locale.ROOT, "a candidata %d, %s; %s", i + 1, afrouxou, ctx.descrever());
	}
}
