package com.devilsden.criaturas.noite;

import java.util.Locale;
import java.util.function.Predicate;

import com.devilsden.criaturas.genoma.Assinaturas;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.goals.caca.JeitoDaCaca;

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
 * <p>
 * <b>As duas noites</b> (a revisão independente, 21/11/2026): a V2 recebe uma noite só, e o diretor tem duas. O DEGRAU da noite (o do
 * jogador, +1 no Difícil, +0 a +2 da atração por ficar) segue no peso do crescer, como antes; a silenciosa se filtra pela NOITE DO
 * CALENDÁRIO (as noites abertas: a Q26 no padrão, "nunca nas 2 primeiras noites"), e esse filtro nunca afrouxa: ele entra no filtro do
 * contexto e, se a V2 ainda devolver a silenciosa pela folga do contexto, a escolha se refaz com a noite do calendário (a V2 nunca afrouxa a
 * silenciosa). Se o dono, na pergunta das noites reais (o pacote 2), mandar trocar o degrau pela noite, é só o {@code degrau} do
 * {@link Contexto}.
 */
public final class SelecaoPeloContexto {
	/**
	 * O lugar e o jogador na hora de escolher.
	 *
	 * @param degrau o degrau da noite (o do jogador, +1 no Difícil, +0 a +2 da atração): o peso do crescer da V2
	 * @param noite  a noite do calendário do jogador (a 1ª é a 1; as noites abertas): o filtro da silenciosa
	 */
	public record Contexto(boolean interior, double corredor, boolean noAlto, boolean buracoFechado, int degrau, int noite) {
		/** Ao ar livre, no chão, sem nada a pedir; o degrau e a noite iguais (sem o Difícil e sem a atração). */
		public static Contexto livre(int degrau) {
			return livre(degrau, degrau);
		}

		/** Ao ar livre, no chão, sem nada a pedir. */
		public static Contexto livre(int degrau, int noite) {
			return new Contexto(false, 99.0, false, false, degrau, noite);
		}

		public String descrever() {
			return String.format(Locale.ROOT, "%s%s%s, N%d (a noite %d do jogador)", this.interior ? String.format(Locale.ROOT,
					"interior (corredor %.1f)", this.corredor) : "ar livre", this.noAlto ? ", no alto" : "", this.buracoFechado ? ", buraco fechado"
							: "", this.degrau, this.noite);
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

	/**
	 * Escolhe a semente pela escolha da V2, com a memória do jogador e o filtro do contexto. O degrau vai ao peso do crescer; a noite do
	 * calendário, ao filtro da silenciosa, que nunca afrouxa (a classe, "As duas noites").
	 */
	public static Escolha escolher(long base, Contexto ctx, Assinaturas.Memoria memoria) {
		return escolher(base, ctx, memoria, false);
	}

	/**
	 * A escolha; com {@code ensino} (a criatura da noite do ensino, o A-11d, 22/11/2026), nunca a que espreita nem a paciente: com ele
	 * olhando para ela, a que espreita recua e a paciente fica a 10 a 14 blocos, e o ensino não bate (o doc 21 8.9: "ela vem, bate de 2 a
	 * 3"). Isso nunca afrouxa: a folga do contexto se refaz de outra base, só com esse filtro e a noite do calendário (como a silenciosa).
	 */
	public static Escolha escolher(long base, Contexto ctx, Assinaturas.Memoria memoria, boolean ensino) {
		int noite = Math.max(1, ctx.noite());
		Predicate<Genoma> doLugar = filtro(ctx);
		if (ensino) {
			doLugar = doLugar == null ? SelecaoPeloContexto::bateVista : doLugar.and(SelecaoPeloContexto::bateVista);
		}
		Predicate<Genoma> daNoite = g -> Assinaturas.permitidaNaNoite(g, noite);
		try {
			Assinaturas.Escolha e = Assinaturas.escolher(base, Math.max(1, ctx.degrau()), memoria, doLugar == null ? daNoite : daNoite.and(doLugar));
			String refeita = "";
			if (!Assinaturas.permitidaNaNoite(e.genoma(), noite)) {
				// só pela folga do contexto (nenhuma candidata passou no filtro): de novo, com a noite do calendário, que a V2 nunca afrouxa
				e = Assinaturas.escolher(base, noite, memoria, doLugar);
				refeita = "; refeita pela noite do calendário (a silenciosa)";
			}
			for (int i = 1; ensino && !bateVista(e.genoma()) && i <= 8; i++) {
				// só pela folga do contexto (o lugar já afrouxou): de outra base, só com o jeito que bate, e a noite do calendário (a silenciosa)
				e = Assinaturas.escolher(Genomas.mistura(base + i), noite, memoria, SelecaoPeloContexto::bateVista);
				refeita = "; refeita para o ensino (nem a que espreita nem a paciente)";
			}
			return new Escolha(e.semente(), e.assinatura(), String.format(Locale.ROOT, "a escolha da V2 em %d candidatas, a folga %s%s; %s",
					e.tentativas(), e.folga().name().toLowerCase(Locale.ROOT), refeita, ctx.descrever()));
		} catch (IllegalStateException semNenhuma) {
			// a V2 não achou nenhuma nova (a memória cheia de verdade): a base, e o registro diz
			return new Escolha(base, Assinaturas.de(com.devilsden.criaturas.genoma.Genomas.sortear(base)), "nenhuma candidata nova: a base; "
					+ ctx.descrever());
		}
	}

	/** A que bate com ele olhando: nem a que espreita nem a paciente (o jeito da V4 pelo gene da V2). */
	public static boolean bateVista(Genoma g) {
		JeitoDaCaca j = JeitoDaCaca.de(g);
		return j != JeitoDaCaca.QUE_ESPREITA && j != JeitoDaCaca.PACIENTE;
	}
}
