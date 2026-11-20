package com.devilsden.criaturas.noite;

import java.util.Locale;
import java.util.function.Predicate;

import com.devilsden.criaturas.genoma.Assinaturas;
import com.devilsden.criaturas.genoma.Genoma;

import org.jetbrains.annotations.Nullable;

/**
 * A SELEÇÃO PELO CONTEXTO (a V5, pacote 1, 20/11/2026; o pedido da V5, 4.5; o plano da Alpha, 2.1 "A noite como jogo", itens 8 e 12): o
 * diretor mede o lugar do jogador ({@link Contexto}: o interior e o corredor, o alto, o buraco fechado) e pede à escolha da V2
 * ({@code Assinaturas.escolher}, a conta pura dela) a criatura que serve, ANTES do {@code addFreshEntity}:
 * <ul>
 * <li>o jogador no alto sem caminho pede <b>a que escala</b> ({@code Assinaturas.ESCALA});</li>
 * <li>o buraco fechado pede <b>a que cava</b> ({@code Assinaturas.CAVA});</li>
 * <li>no interior, <b>a pegada ≤ 1,5 × a largura do corredor</b> ({@code Assinaturas.pegadaAte}) e <b>nenhuma gigante</b>
 * ({@code Assinaturas.SEM_GIGANTES}): as gigantes só ao ar livre.</li>
 * </ul>
 * A escolha da V2 faz o resto (o contrato dela, 20/11/2026 ~03:45): a silenciosa nunca nas noites 1 e 2, nunca o temperamento da última,
 * nunca uma assinatura que o jogador já viu (a {@code Assinaturas.Memoria} dele, no {@code EstadoDaNoite}), o peso da noite (o crescer pelas
 * noites) e a distância das últimas; sem nenhuma que passe em tudo, ela afrouxa e diz a folga (o contexto por último).
 */
public final class SelecaoPeloContexto {
	/** O lugar e o jogador na hora de escolher; o degrau é a noite do jogador para a V2 (a 1ª é a 1). */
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

	/** A escolha: a semente e o porquê (o registro e o {@code /dd criatura diretor}). */
	public record Escolha(long semente, long assinatura, String porque) {
	}

	private SelecaoPeloContexto() {
	}

	/** O filtro do contexto (null: nada a pedir, ao ar livre e no chão). */
	@Nullable
	public static Predicate<Genoma> filtro(Contexto ctx) {
		Predicate<Genoma> f = null;
		if (ctx.noAlto()) {
			f = Assinaturas.ESCALA;
		}
		if (ctx.buracoFechado()) {
			f = f == null ? Assinaturas.CAVA : f.and(Assinaturas.CAVA);
		}
		if (ctx.interior()) {
			Predicate<Genoma> dentro = Assinaturas.SEM_GIGANTES.and(Assinaturas.pegadaAte(ParametrosDaNoite.PEGADA_POR_CORREDOR * ctx.corredor()));
			f = f == null ? dentro : f.and(dentro);
		}
		return f;
	}

	/** Escolhe a semente pela escolha da V2, com a memória do jogador e o filtro do contexto. */
	public static Escolha escolher(long base, Contexto ctx, Assinaturas.Memoria memoria) {
		try {
			Assinaturas.Escolha e = Assinaturas.escolher(base, Math.max(1, ctx.degrau()), memoria, filtro(ctx));
			return new Escolha(e.semente(), e.assinatura(), String.format(Locale.ROOT, "a escolha da V2 em %d candidatas, a folga %s; %s",
					e.tentativas(), e.folga().name().toLowerCase(Locale.ROOT), ctx.descrever()));
		} catch (IllegalStateException semNenhuma) {
			// a V2 não achou nenhuma nova (a memória cheia de verdade): a base, e o registro diz
			return new Escolha(base, Assinaturas.de(com.devilsden.criaturas.genoma.Genomas.sortear(base)), "nenhuma candidata nova: a base; "
					+ ctx.descrever());
		}
	}
}
