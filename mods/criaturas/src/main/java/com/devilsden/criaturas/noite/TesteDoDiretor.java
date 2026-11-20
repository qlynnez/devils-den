package com.devilsden.criaturas.noite;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.noite.MenteDaNoite.Papel;
import com.devilsden.criaturas.noite.MenteDaNoite.Vaga;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import org.jetbrains.annotations.Nullable;

/**
 * Os GANCHOS DE TESTE do diretor (a V5, pacote 1, 20/11/2026): só os GameTests da V5 ({@code GameTestsV5}, no dev) chamam. O GameTest roda
 * no mundo plano, que não é o do Devils Den: o diretor do mundo não roda lá sozinho, e o teste o move tique a tique por aqui.
 */
public final class TesteDoDiretor {
	private TesteDoDiretor() {
	}

	/** Um tique do diretor no mundo do teste (o mesmo do mundo Devils Den, sem o portão). */
	public static void tique(ServerLevel level) {
		DiretorDaNoite.tiqueNoMundo(level);
	}

	/** Esquece o relógio de antes (o teste põe o relógio com o {@code setDayTime}: não é o comando de tempo do jogador). */
	public static void esquecerRelogio(ServerLevel level) {
		DiretorDaNoite.mundo(level).dayTimeAntes = Long.MIN_VALUE;
	}

	/** O estado do jogador no mundo do teste. */
	public static EstadoDaNoite.Jogador jogador(ServerLevel level, UUID jogador) {
		return EstadoDaNoite.de(level).jogador(jogador);
	}

	/** Abre a conta da noite de hoje para o jogador (como o 1º passo da mente faria). */
	public static void abrirNoite(ServerLevel level, ServerPlayer jogador) {
		EstadoDaNoite estado = EstadoDaNoite.de(level);
		DiretorDaNoite.abrirNoite(level, estado, DiretorDaNoite.mundo(level), estado.jogador(jogador.getUUID()), jogador,
				JanelaDaNoite.noite(level.getDayTime()));
	}

	/** A presença cheia na noite aberta e sem o salto (a noite inteira jogada, sem esperar 9 minutos). */
	public static void presencaCheia(ServerLevel level, UUID jogador) {
		EstadoDaNoite.Jogador ej = EstadoDaNoite.de(level).jogador(jogador);
		ej.presenca = ParametrosDaNoite.TIQUES_DA_NOITE;
		ej.salto = false;
	}

	/** Põe a criatura da vaga principal do jogador, como o diretor poria, no lugar dado (sem a busca). */
	@Nullable
	public static CriaturaDoVirus porCacadora(ServerLevel level, ServerPlayer jogador, BlockPos lugar) {
		EstadoDaNoite estado = EstadoDaNoite.de(level);
		DiretorDaNoite.DoMundo m = DiretorDaNoite.mundo(level);
		// a criatura posta, direto (a V5, pacote 2: o EstadoDaNoite.ativa só a acha depois que o chunk dela carrega)
		return DiretorDaNoite.nascerA(level, estado, m, jogador, Vaga.PRINCIPAL, Papel.CACADORA, 0,
				new LugarDeNascer.Achado(lugar, 0, false, false, false, "o GameTest"));
	}

	/** O último título que o diretor mandou ao jogador ("comeco N" ou "fim N M"), ou null. */
	@Nullable
	public static String ultimoTitulo(ServerLevel level, UUID jogador) {
		return DiretorDaNoite.mundo(level).ultimoTitulo.get(jogador);
	}

	/** O jogador morreu de noite (a graça, sem o portão do mundo Devils Den do {@code MorteNaNoite}). */
	public static void pego(ServerLevel level, ServerPlayer jogador) {
		DiretorDaNoite.pego(level, jogador, "o GameTest");
	}

	/** Esquece o jogador do teste (o estado e a mente). */
	public static void esquecer(ServerLevel level, UUID jogador) {
		EstadoDaNoite.de(level).jogadores().remove(jogador);
		DiretorDaNoite.mundo(level).mentes.remove(jogador);
	}

	/**
	 * As criaturas do jogador no mundo, as das vagas e as encenadas (a V5, pacote 2: o GameTest da calibração as tira no fim de cada caçada do
	 * jogador sintético).
	 */
	public static List<CriaturaDoVirus> criaturasDe(ServerLevel level, UUID jogador) {
		List<CriaturaDoVirus> l = new ArrayList<>();
		EstadoDaNoite estado = EstadoDaNoite.de(level);
		for (Vaga v : Vaga.values()) {
			CriaturaDoVirus c = estado.ativa(level, jogador, v);
			if (c != null) {
				l.add(c);
			}
		}
		for (Encenacao e : DiretorDaNoite.mundo(level).encenacoes) {
			if (e.jogador.equals(jogador) && !e.criatura.isRemoved()) {
				l.add(e.criatura);
			}
		}
		return l;
	}

	/** O resumo do plano da noite do jogador (null: sem a mente). */
	@Nullable
	public static String plano(ServerLevel level, UUID jogador) {
		MenteDaNoite m = DiretorDaNoite.mundo(level).mentes.get(jogador);
		return m == null ? null : m.plano.resumo();
	}
}
