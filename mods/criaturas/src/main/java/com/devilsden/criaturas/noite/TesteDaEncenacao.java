package com.devilsden.criaturas.noite;

import static com.devilsden.criaturas.noite.ParametrosDaNoite.*;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Ordem;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

/**
 * OS GANCHOS DOS GAMETESTS DA CENA NO FOGO (a Q50 (b), a J4, 26/11/2026; o molde do {@code TesteDoDiretor}): a nota do lugar da encenação, o
 * vulto encenado num lugar dado como o diretor o encena ({@code DiretorDaNoite.encenar}), a criatura dada encenada (a semente que o teste
 * escolhe), o sorteio e a escolha do lugar como o diretor (a medida da fração perto do fogo, a revisão da J4, 28/11/2026) e o lugar da
 * caçada (a B4: só no escuro).
 */
public final class TesteDaEncenacao {
	/** O preferir da busca, em tiques: o vulto, a {@code ENCENAR_BUSCA / 2} do {@code DiretorDaNoite}; a revelação, 2 s. */
	public static final int PREFERIR_DO_VULTO = ENCENAR_BUSCA / 2;
	public static final int PREFERIR_DA_REVELACAO = 2 * SEGUNDO;

	/** O lugar que a escolha do diretor tomou (null se nenhum sorteio serviu) e o tique em que tomou. */
	public record Escolha(@Nullable LugarDeNascer.Achado lugar, int tique) {
	}

	private TesteDaEncenacao() {
	}

	/** A nota do lugar para o vulto (a mesma conta do diretor), ou −1 se o lugar não serve. */
	public static int nota(ServerLevel level, ServerPlayer jogador, BlockPos pes) {
		LugarDeNascer.Achado a = LugarDeNascer.avaliarEncenacao(level, jogador, pes, ParametrosDaNoite.VULTO_PERTO, false);
		return a == null ? -1 : a.nota();
	}

	/** O lugar serve à caçada (o {@code LugarDeNascer.serve} com a luz 0: a B4 da J4, a caçada nasce só no escuro)? */
	public static boolean servePraCacada(ServerLevel level, BlockPos pes) {
		return LugarDeNascer.serve(level, pes, true);
	}

	/** O vulto encenado nos pés dados, para o jogador; null se o lugar não serve ou a vaga principal está em uso. */
	@Nullable
	public static CriaturaDoVirus vultoEm(ServerLevel level, ServerPlayer jogador, BlockPos pes) {
		LugarDeNascer.Achado a = LugarDeNascer.avaliarEncenacao(level, jogador, pes, ParametrosDaNoite.VULTO_PERTO, false);
		if (a == null) {
			return null;
		}
		DiretorDaNoite.DoMundo m = DiretorDaNoite.mundo(level);
		if (!DiretorDaNoite.encenar(level, EstadoDaNoite.de(level), m, jogador, MenteDaNoite.Papel.VULTO, a)) {
			return null;
		}
		return m.encenacoes.get(m.encenacoes.size() - 1).criatura;
	}

	/**
	 * A criatura dada (o GameTest a cria com a semente que escolhe: o raio da fogueira dela) encenada como o vulto do jogador, como o
	 * {@code DiretorDaNoite.encenar} faz depois de escolher o lugar e a semente (o contexto da encenada, a marca do estado e a encenação na
	 * lista), olhando {@code olhar} tiques. O {@link #tique} a anda; o {@link #tirar} a solta.
	 */
	public static void encenarAqui(ServerLevel level, ServerPlayer jogador, CriaturaDoVirus c, int olhar) {
		EstadoDaNoite estado = EstadoDaNoite.de(level);
		EstadoDaNoite.Jogador ej = estado.jogador(jogador.getUUID());
		c.emergir();
		c.ordenar(Ordem.RONDAR);
		DiretorDaNoite.aplicar(c, new ContextoDaNoite.Contexto(jogador.getUUID(), null, MenteDaNoite.Papel.VULTO, ej.degrauDaNoite, ej.pesadaHoje,
				level.getDifficulty().getId()));
		estado.encenar(c.getUUID());
		DiretorDaNoite.mundo(level).encenacoes.add(new Encenacao(c, jogador.getUUID(), MenteDaNoite.Papel.VULTO, false, olhar, null));
	}

	/** Um tique só das encenações do mundo (sem a mente e sem as buscas). */
	public static void tique(ServerLevel level) {
		DiretorDaNoite.mundo(level).encenacoes.removeIf(e -> !e.tique(level, level.random));
	}

	/** O passo da encenação da criatura ("OLHANDO", "RECUANDO", ...), ou null se ela não está mais encenada. */
	@Nullable
	public static String passo(ServerLevel level, CriaturaDoVirus c) {
		for (Encenacao e : DiretorDaNoite.mundo(level).encenacoes) {
			if (e.criatura == c) {
				return e.passo.name();
			}
		}
		return null;
	}

	/** Tira a encenação e a criatura do diretor (o fim do teste; a criatura sai pelo teste). */
	public static void tirar(ServerLevel level, CriaturaDoVirus c) {
		DiretorDaNoite.mundo(level).encenacoes.removeIf(e -> e.criatura == c);
		DiretorDaNoite.tirar(level, c);
	}

	// ---------------------------------------------------------------- a medida da fração perto do fogo (a revisão da J4, 28/11/2026)

	/**
	 * Um sorteio do lugar como o diretor o faz: o vulto (de 24 a 64 blocos, o cone de 45° do olhar, de noite) ou a revelação (de 32 a 48, o
	 * crepúsculo: o diretor passa o {@code crep} verdadeiro a ela). Null quando a coluna sorteada não serve (o diretor conta o sorteio igual).
	 */
	@Nullable
	public static LugarDeNascer.Achado sorteio(ServerLevel level, ServerPlayer jogador, RandomSource r, boolean revelacao) {
		return revelacao ? LugarDeNascer.daEncenacao(level, jogador, r, REVELACAO_PERTO, REVELACAO_LONGE, true)
				: LugarDeNascer.daEncenacao(level, jogador, r, VULTO_PERTO, VULTO_LONGE, false);
	}

	/**
	 * A ESCOLHA DO DIRETOR sobre uma sequência de sorteios (o laço das buscas do {@code DiretorDaNoite}: a cada tique, 3 sorteios, o
	 * {@code k = min(orçamento, 3)}; fica o de nota MAIOR, estrita; o lugar se toma quando a nota do melhor chega a 5, o "boa" da encenação, ou
	 * no tique do {@code preferir}). A nota do lugar perto do fogo leva {@code bonus} no lugar do {@link ParametrosDaNoite#NOTA_PERTO_DO_FOGO}:
	 * a medida compara o +2, o +1 e o +0 nos MESMOS sorteios. Os nulos contam como sorteio perdido.
	 */
	public static Escolha escolher(List<LugarDeNascer.Achado> sorteios, int preferir, int bonus) {
		LugarDeNascer.Achado melhor = null;
		int notaMelhor = Integer.MIN_VALUE;
		for (int t = 0; t <= preferir; t++) {
			for (int i = 0; i < 3; i++) {
				int k = t * 3 + i;
				LugarDeNascer.Achado a = k < sorteios.size() ? sorteios.get(k) : null;
				if (a == null) {
					continue;
				}
				int nota = a.nota() - (a.fogo() ? NOTA_PERTO_DO_FOGO - bonus : 0);
				if (melhor == null || nota > notaMelhor) {
					melhor = a;
					notaMelhor = nota;
				}
			}
			if (melhor != null && (t >= preferir || notaMelhor >= 5)) {
				return new Escolha(melhor, t);
			}
		}
		return new Escolha(melhor, preferir);
	}
}
