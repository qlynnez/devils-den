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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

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

	/**
	 * Para o GameTest do A-11d: a criatura da caçada de ensino posta, com a mente do jogador esperando o nascer dela, como no nascer de
	 * verdade (no passo seguinte, a vaga fica ATIVA, sem contato e sem a vista vista: a pista exata vai a ela a cada segundo, até o contato;
	 * a 10ª onda: antes, adotada, ela já contava a vista quebrada e, atrás da parede de um prédio, se enterrava em 4 s). Null se não coube.
	 */
	@Nullable
	public static CriaturaDoVirus porEnsino(ServerLevel level, ServerPlayer jogador, BlockPos lugar) {
		EstadoDaNoite estado = EstadoDaNoite.de(level);
		DiretorDaNoite.DoMundo m = DiretorDaNoite.mundo(level);
		long dt = level.getDayTime();
		MenteDaNoite mente = DiretorDaNoite.mente(level, m, estado.jogador(jogador.getUUID()), jogador, JanelaDaNoite.noite(dt));
		mente.esperarONascer(Vaga.PRINCIPAL, Papel.ENSINO, JanelaDaNoite.relogio(dt));
		return DiretorDaNoite.nascerA(level, estado, m, jogador, Vaga.PRINCIPAL, Papel.ENSINO, ParametrosDaNoite.ENSINO_GOLPE_MAX,
				new LugarDeNascer.Achado(lugar, 0, false, false, false, "o GameTest"));
	}

	/**
	 * Para o GameTest do A-11d: um sorteio do lugar do ensino na faixa de 24 a 32, o do diretor (com a linha do chão) ou, com {@code comOChao}
	 * falso, o de antes (só o da caçada). Null se o sorteio não serviu.
	 */
	@Nullable
	public static BlockPos lugarDoEnsino(ServerLevel level, ServerPlayer jogador, boolean comOChao) {
		LugarDeNascer.Achado a = comOChao
				? LugarDeNascer.doEnsino(level, jogador, level.random, ParametrosDaNoite.ENSINO_NASCE_PERTO, ParametrosDaNoite.ENSINO_NASCE_LONGE,
						true, false)
				: LugarDeNascer.daCacada(level, jogador, level.random, ParametrosDaNoite.ENSINO_NASCE_PERTO, ParametrosDaNoite.ENSINO_NASCE_LONGE);
		return a == null ? null : a.pos();
	}

	/**
	 * Para o GameTest do poço (a 10ª onda): o pedido de nascer do ensino, cumprido pelo diretor como o da mente (a busca do lugar), com a
	 * principal esperando o nascer. A 2ª chamada com a busca de antes ainda de pé é o nascer de novo depois de uma busca sem lugar.
	 */
	public static void buscarEnsino(ServerLevel level, ServerPlayer jogador) {
		EstadoDaNoite estado = EstadoDaNoite.de(level);
		DiretorDaNoite.DoMundo m = DiretorDaNoite.mundo(level);
		EstadoDaNoite.Jogador ej = estado.jogador(jogador.getUUID());
		long dt = level.getDayTime();
		MenteDaNoite mente = DiretorDaNoite.mente(level, m, ej, jogador, JanelaDaNoite.noite(dt));
		mente.esperarONascer(Vaga.PRINCIPAL, Papel.ENSINO, JanelaDaNoite.relogio(dt));
		DiretorDaNoite.cumprir(level, estado, m, ej, mente, jogador, new MenteDaNoite.Pedido(MenteDaNoite.Tipo.NASCER, Vaga.PRINCIPAL,
				Papel.ENSINO, 0F, ParametrosDaNoite.ENSINO_GOLPE_MAX, 0.0, "o GameTest"));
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

	/**
	 * O jogador morreu, pela fonte dada, como o {@code MorteNaNoite} trataria no mundo Devils Den (a sequência zera; de noite, a graça só se
	 * ela o pegou). Sem matar o jogador do teste (a revisão independente, 21/11/2026).
	 */
	public static void morreu(ServerLevel level, ServerPlayer jogador, DamageSource fonte) {
		MorteNaNoite.depois(level, jogador, fonte);
	}

	/** O lugar (os pés) serve à encenação, à vista do jogador (o vulto: a ≥ 24 dele)? O porquê, ou null se não serve. */
	@Nullable
	public static String lugarDaEncenacao(ServerLevel level, ServerPlayer jogador, BlockPos pes) {
		LugarDeNascer.Achado a = LugarDeNascer.avaliarEncenacao(level, jogador, pes, ParametrosDaNoite.VULTO_PERTO, false);
		return a == null ? null : a.porque();
	}

	/**
	 * Um sinal de verdade agora (o da mente: o som perto de uma criatura dele que soa, ou longe ao acaso), como o diretor o cumpre. Devolve o
	 * lugar do som (o GameTest confere que nunca é o da silenciosa).
	 */
	public static Vec3 sinal(ServerLevel level, ServerPlayer jogador) {
		EstadoDaNoite estado = EstadoDaNoite.de(level);
		DiretorDaNoite.DoMundo m = DiretorDaNoite.mundo(level);
		long dia = JanelaDaNoite.noite(level.getDayTime());
		MenteDaNoite mente = DiretorDaNoite.mente(level, m, estado.jogador(jogador.getUUID()), jogador, dia);
		return DiretorDaNoite.sinal(level, estado, m, mente, jogador, MenteDaNoite.Pedido.de(MenteDaNoite.Tipo.SINAL, "o GameTest"));
	}

	/**
	 * A escolha da semente que o diretor faria agora para a vaga (o porquê, com o contexto: "N{degrau} (a noite {n} do jogador)"): a linha
	 * que liga a noite do calendário do jogador à escolha da V2 (a reverificação, 21/11/2026, N9).
	 */
	public static String escolha(ServerLevel level, ServerPlayer jogador, Vaga vaga) {
		EstadoDaNoite.Jogador ej = EstadoDaNoite.de(level).jogador(jogador.getUUID());
		return DiretorDaNoite.escolher(level, ej, jogador, vaga, JanelaDaNoite.noite(level.getDayTime()), false).porque();
	}

	/** O estado da vaga na mente do jogador ("LIVRE", "AVISO", "NASCENDO", "ATIVA"...), ou null sem a mente. */
	@Nullable
	public static String estadoDaVaga(ServerLevel level, UUID jogador, Vaga vaga) {
		MenteDaNoite m = DiretorDaNoite.mundo(level).mentes.get(jogador);
		return m == null ? null : m.estado(vaga).name();
	}

	/** Quantas buscas de lugar do tipo ("CACADA", "VULTO", "REVELACAO") o jogador tem agora (a 4ª reverificação: a volta tira as do vulto). */
	public static int buscas(ServerLevel level, UUID jogador, String tipo) {
		int n = 0;
		for (DiretorDaNoite.Busca b : DiretorDaNoite.mundo(level).buscas) {
			if (b.jogador.equals(jogador) && b.tipo.name().equals(tipo)) {
				n++;
			}
		}
		return n;
	}

	/**
	 * Para o GameTest do A-10 (a AA-1a): a criatura vira a da caçada de ensino, sem o diretor: o teto do dano e o de golpes (no último ela se
	 * enterra). Devolve o contexto, para o teste ler os golpes dados.
	 */
	public static ContextoDaNoite.Contexto comoEnsino(CriaturaDoVirus c, float golpe, int golpes) {
		ContextoDaNoite.Contexto x = new ContextoDaNoite.Contexto(null, Vaga.PRINCIPAL, Papel.ENSINO, 1, false, ParametrosDaNoite.NORMAL);
		x.golpeMaximo = golpe;
		x.golpesMaximos = golpes;
		ContextoDaNoite.por(c, x);
		return x;
	}

	/** O lugar serve para GUARDAR (só a linha livre, fora do olhar: o A-11a)? O porquê, ou null. */
	@Nullable
	public static String lugarGuardado(ServerLevel level, ServerPlayer jogador, BlockPos pes) {
		LugarDeNascer.Achado a = LugarDeNascer.avaliarEncenacao(level, jogador, pes, ParametrosDaNoite.VULTO_PERTO, false, false);
		return a == null ? null : a.porque();
	}

	/** Para o GameTest do A-11a: a busca do vulto do plano, com o lugar {@code pes} já guardado (o sorteio em toda a volta o acharia). */
	public static boolean vultoGuardado(ServerLevel level, ServerPlayer jogador, BlockPos pes) {
		DiretorDaNoite.Busca b = DiretorDaNoite.buscaDoVulto(jogador.getUUID(), level.getGameTime());
		b.guardado = LugarDeNascer.avaliarEncenacao(level, jogador, pes, ParametrosDaNoite.VULTO_PERTO, false, false);
		DiretorDaNoite.trocarBusca(DiretorDaNoite.mundo(level), b);
		return b.guardado != null;
	}

	/** O lugar guardado da busca do vulto do jogador agora (a 8ª onda: o GameTest o lê antes da virada), ou null. */
	@Nullable
	public static BlockPos guardadoDoVulto(ServerLevel level, UUID jogador) {
		for (DiretorDaNoite.Busca b : DiretorDaNoite.mundo(level).buscas) {
			if (b.jogador.equals(jogador) && b.tipo == DiretorDaNoite.TipoDeBusca.VULTO && b.guardado != null) {
				return b.guardado.pos();
			}
		}
		return null;
	}

	/** O prazo da vaga na mente do jogador (no relógio do dia), ou null sem a mente. */
	@Nullable
	public static Integer prazoDaVaga(ServerLevel level, UUID jogador, Vaga vaga) {
		MenteDaNoite m = DiretorDaNoite.mundo(level).mentes.get(jogador);
		return m == null ? null : m.prazo(vaga);
	}

	/** O sinal que o bloco daria (o nome do toque: "os cacos", "o metal"...), ou null se ele não soa. */
	@Nullable
	public static String toque(BlockState estado) {
		SinaisDaNoite.Toque t = SinaisDaNoite.toque(estado);
		return t == null ? null : t.nome();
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
