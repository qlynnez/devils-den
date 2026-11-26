package com.devilsden.criaturas.noite;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * OS GANCHOS DOS GAMETESTS DA CENA NO FOGO (a Q50 (b), a J4, 26/11/2026; o molde do {@code TesteDoDiretor}): a nota do lugar da encenação e
 * o vulto encenado num lugar dado, como o diretor o encena ({@code DiretorDaNoite.encenar}), sem a busca nem a mente.
 */
public final class TesteDaEncenacao {
	private TesteDaEncenacao() {
	}

	/** A nota do lugar para o vulto (a mesma conta do diretor), ou −1 se o lugar não serve. */
	public static int nota(ServerLevel level, ServerPlayer jogador, BlockPos pes) {
		LugarDeNascer.Achado a = LugarDeNascer.avaliarEncenacao(level, jogador, pes, ParametrosDaNoite.VULTO_PERTO, false);
		return a == null ? -1 : a.nota();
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
}
