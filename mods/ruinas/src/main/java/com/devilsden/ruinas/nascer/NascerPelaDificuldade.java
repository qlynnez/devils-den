package com.devilsden.ruinas.nascer;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.stream.Collectors;

import com.devilsden.ruinas.DevilsDenRuinas;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.nascer.OndeONascer.Alvo;
import com.devilsden.ruinas.nascer.OndeONascer.Cidade;
import com.devilsden.ruinas.nascer.OndeONascer.Modo;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.terra.DevilsDenTerra;
import com.devilsden.terra.NascerDoMundo;
import com.devilsden.terra.TerrenoReservado;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * ONDE O JOGADOR NASCE NO MUNDO NOVO, PELA DIFICULDADE (a frente J1 dos ajustes da Alpha, 26/11/2026): a escolha que a Terra chama no
 * setInitialSpawn (o NascerDoMundo, inscrito aqui pelo DevilsDenRuinas). A tabela e a conta estão no OndeONascer; o meio do nada, no
 * LongeDeTudo; o ponto seguro, no LugarSeguro. A ordem: os candidatos do 1º alvo (até CANDIDATOS pontos sorteados, cada um com a espiral
 * de até COLUNAS colunas testadas no mundo), depois os do 2º alvo e, por fim, o caminho do jogo (null). Uma linha "[nascer]" no log diz o
 * modo, o alvo, o ponto, as recusas e o tempo da escolha (o "Time elapsed" do jogo mede só os 441 chunks de depois, fora dela).
 * <p>
 * O lugar é escolhido UMA VEZ, na criação: mudar a dificuldade depois não o move. O que a escolha decidiu fica salvo no mundo (o
 * Registro: o /dd nascer de outra sessão lê dali) e, na cidade, o 1º olhar vira ao longo da rua, para o lado do centro (a PROPOSTA da
 * frente, o pedido 3.7: na 1ª entrada do jogador, sem tempo de jogo, parado no ponto).
 * <p>
 * As rodadas antigas do integrador pedem o nascer do jogo pelo mod dev (pedirONascerDoJogo, no LOAD do mundo principal, como a chave da
 * queda): nenhum roteiro antigo muda de lugar.
 */
public final class NascerPelaDificuldade {
	/** Os pontos sorteados por alvo (a cidade) ou testados no mundo (o ermo). */
	static final int CANDIDATOS = 6;
	/** As colunas testadas no mundo por candidato, e o raio da espiral. */
	static final int COLUNAS = 48;
	static final int ESPIRAL = 8;
	/** Os pontos do anel do Hardcore que a conta olha (pela simulação do escopo, ~29% passam só pelas cidades e as rodovias). */
	static final int PONTOS_DO_ERMO = 400;

	private static final Set<ServerLevel> PEDIDOS_DO_JOGO = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
	private static final Map<ServerLevel, String> RESULTADOS = Collections.synchronizedMap(new WeakHashMap<>());

	private NascerPelaDificuldade() {
	}

	/** O DevilsDenRuinas inscreve a escolha na Terra e a virada do 1º olhar. */
	public static void registrar() {
		NascerDoMundo.registrar(NascerPelaDificuldade::escolher);
		ServerPlayConnectionEvents.JOIN.register((handler, sender, servidor) -> virarNaPrimeiraEntrada(handler.getPlayer()));
	}

	/** O mod dev pede o nascer do jogo (o de antes) para este mundo, no LOAD dele: as rodadas antigas não mudam de lugar. */
	public static void pedirONascerDoJogo(ServerLevel level) {
		PEDIDOS_DO_JOGO.add(level);
	}

	/** A linha "[nascer]" do mundo criado NESTA SESSÃO (só a memória: qualquer thread), ou null. */
	public static String resultado(ServerLevel level) {
		return RESULTADOS.get(level);
	}

	/** A linha "[nascer]" do mundo: a desta sessão, ou a salva nele (só na thread do servidor); null se ele não nasceu por aqui. */
	public static String resultadoSalvo(ServerLevel level) {
		String r = RESULTADOS.get(level);
		if (r != null) {
			return r;
		}
		Registro salvo = level.getDataStorage().get(Registro::carregar, Registro.NOME);
		return salvo == null || salvo.texto.isEmpty() ? null : salvo.texto + " (salva no mundo)";
	}

	// ======================================================================================= a escolha
	static NascerDoMundo.Ponto escolher(ServerLevel level) {
		long t0 = System.nanoTime();
		if (PEDIDOS_DO_JOGO.remove(level)) {
			guardar(level, "[nascer] o nascer do jogo, pedido pelo roteiro (o mod dev): o caminho de antes, perto da origem", false);
			DevilsDenRuinas.LOGGER.info(RESULTADOS.get(level));
			return null;
		}
		Modo modo = OndeONascer.modo(level.getDifficulty(), level.getServer().isHardcore());
		Alvo alvo = OndeONascer.alvo(modo);
		Rodovias rodovias = Rodovias.de(level);
		MundoDoJogo mundo = new MundoDoJogo(level);
		Busca busca = new Busca();
		Escolhido e = alvo == Alvo.ERMO ? noErmo(level, rodovias, mundo, busca) : naCidade(rodovias, alvo, mundo, busca);
		long ms = (System.nanoTime() - t0) / 1_000_000L;
		String texto = linha(modo, alvo, e, busca, mundo.chunks(), ms);
		DevilsDenRuinas.LOGGER.info(texto);
		guardar(level, texto, e != null && e.cidade() != null);
		return e == null ? null : new NascerDoMundo.Ponto(new BlockPos(e.x(), e.pes(), e.z()), e.angulo());
	}

	/** O que a busca contou: os alvos e os candidatos tentados e as recusas (no mundo e, no ermo, pela conta). */
	static final class Busca {
		int alvos;
		int candidatos;
		final Map<LugarSeguro.Recusa, Integer> recusas = new EnumMap<>(LugarSeguro.Recusa.class);
		final Map<String, Integer> longe = new LinkedHashMap<>();

		int testadas() {
			return this.recusas.values().stream().mapToInt(Integer::intValue).sum();
		}
	}

	/** O ponto escolhido: os pés, o ângulo, a cidade (null no ermo) e qual alvo e qual candidato deram certo. */
	record Escolhido(int x, int pes, int z, float angulo, Povoado cidade, int qualAlvo) {
	}

	private static Escolhido naCidade(Rodovias rodovias, Alvo alvo, MundoDoJogo mundo, Busca busca) {
		List<Povoado> alvos = OndeONascer.maisPerto(rodovias.povoados(), alvo, 0, 0, 2);
		for (int n = 0; n < alvos.size(); n++) {
			Povoado cidade = alvos.get(n);
			busca.alvos++;
			Cidade c = alvo == Alvo.METROPOLE
					? OndeONascer.metropole(rodovias.plantaDaMetropole(cidade), rodovias.greide(), rodovias.desgaste())
					: OndeONascer.vila(rodovias.planta(cidade), rodovias.rodoviasDaCidade(cidade), rodovias.greide(), rodovias.desgaste());
			for (int k = 0; k < CANDIDATOS; k++) {
				busca.candidatos++;
				int[] p = OndeONascer.naCalcada(c, OndeONascer.pontoNoMiolo(c, k));
				LugarSeguro.Achado a = LugarSeguro.buscar(mundo, p[0], p[1], ESPIRAL, COLUNAS, (x, z) -> OndeONascer.pesDaConta(c, x, z), false,
						busca.recusas);
				if (a != null) {
					return new Escolhido(a.x(), a.pes(), a.z(), OndeONascer.yawNaCidade(c, a.x(), a.z()), cidade, n);
				}
			}
		}
		return null;
	}

	private static Escolhido noErmo(ServerLevel level, Rodovias rodovias, MundoDoJogo mundo, Busca busca) {
		LongeDeTudo.Reservas reservas = (x0, z0, x1, z1) -> TerrenoReservado.reservado(level, x0, z0, x1, z1);
		Povoados povoados = rodovias.povoados();
		for (int k = 0; k < PONTOS_DO_ERMO && busca.candidatos < CANDIDATOS; k++) {
			int[] p = OndeONascer.pontoDoErmo(povoados, k);
			String recusa = LongeDeTudo.recusa(rodovias, reservas, p[0], p[1]);
			if (recusa != null) {
				busca.longe.merge(recusa, 1, Integer::sum);
				continue;
			}
			busca.candidatos++;
			LugarSeguro.Achado a = LugarSeguro.buscar(mundo, p[0], p[1], ESPIRAL, COLUNAS, (x, z) -> LugarSeguro.QUALQUER, true, busca.recusas);
			if (a != null) {
				return new Escolhido(a.x(), a.pes(), a.z(), 0.0F, null, -1);
			}
		}
		return null;
	}

	/** A linha "[nascer]" do log. */
	static String linha(Modo modo, Alvo alvo, Escolhido e, Busca b, int chunks, long ms) {
		StringBuilder s = new StringBuilder("[nascer] ").append(nome(modo)).append(" → ");
		if (e == null) {
			s.append(alvo == Alvo.ERMO ? "o ermo" : nome(alvo)).append(": NENHUM ponto seguro, segue o caminho do jogo");
		} else if (e.cidade() == null) {
			s.append(String.format(Locale.ROOT, "o ermo: os pés em (%d, %d, %d), a %.0f da origem", e.x(), e.pes(), e.z(), Math.hypot(e.x(), e.z())));
		} else {
			Povoado c = e.cidade();
			s.append(String.format(Locale.ROOT, "%s%s (%d, %d), raio %d, a %.0f da origem: os pés em (%d, %d, %d), a %.0f do centro, olhando ao longo da rua para o lado dele (yaw %.0f)",
					e.qualAlvo() == 0 ? "" : "o 2º alvo, ", nome(alvo), c.x(), c.z(), c.raio(), Math.hypot(c.x(), c.z()), e.x(), e.pes(), e.z(),
					c.distancia(e.x(), e.z()), e.angulo()));
		}
		if (!b.longe.isEmpty()) {
			int n = b.longe.values().stream().mapToInt(Integer::intValue).sum();
			s.append("; ").append(n).append(" pontos do anel recusados pela conta (").append(texto(b.longe)).append(")");
		}
		s.append(String.format(Locale.ROOT, "; %d alvo(s), %d candidato(s), %d coluna(s) recusada(s) no mundo", b.alvos, b.candidatos, b.testadas()));
		if (!b.recusas.isEmpty()) {
			Map<String, Integer> r = new LinkedHashMap<>();
			b.recusas.forEach((k, v) -> r.put(k.texto, v));
			s.append(" (").append(texto(r)).append(")");
		}
		s.append(String.format(Locale.ROOT, "; %d chunks lidos; a escolha em %d ms", chunks, ms));
		return s.toString();
	}

	private static String texto(Map<String, Integer> m) {
		return m.entrySet().stream().map(x -> x.getKey() + " " + x.getValue()).collect(Collectors.joining(", "));
	}

	static String nome(Modo modo) {
		return switch (modo) {
			case PACIFICO -> "Pacífico";
			case FACIL -> "Fácil";
			case NORMAL -> "Normal";
			case DIFICIL -> "Difícil";
			case HARDCORE -> "Hardcore";
		};
	}

	static String nome(Alvo alvo) {
		return switch (alvo) {
			case METROPOLE -> "a metrópole";
			case VILA -> "a vila";
			case ERMO -> "o ermo";
		};
	}

	/**
	 * A conta de hoje, sem o mundo (o /dd nascer do mundo de outra sessão): o modo pela dificuldade de AGORA e os alvos que ela daria. O
	 * ponto do mundo não muda com ela.
	 */
	public static String contaDeHoje(ServerLevel level) {
		Modo modo = OndeONascer.modo(level.getDifficulty(), level.getServer().isHardcore());
		Alvo alvo = OndeONascer.alvo(modo);
		if (alvo == Alvo.ERMO) {
			return "a conta de hoje: " + nome(modo) + " → o ermo (o anel de 2 a 10 km, longe de tudo)";
		}
		List<Povoado> alvos = OndeONascer.maisPerto(Rodovias.de(level).povoados(), alvo, 0, 0, 2);
		return "a conta de hoje: " + nome(modo) + " → " + nome(alvo) + " " + alvos.stream()
				.map(p -> String.format(Locale.ROOT, "(%d, %d) raio %d a %.0f", p.x(), p.z(), p.raio(), Math.hypot(p.x(), p.z())))
				.collect(Collectors.joining(", depois "));
	}

	// =========================================================================== o que fica salvo
	private static void guardar(ServerLevel level, String texto, boolean virar) {
		RESULTADOS.put(level, texto);
		Registro r = level.getDataStorage().computeIfAbsent(Registro::carregar, Registro::new, Registro.NOME);
		r.texto = texto;
		r.virar = virar;
		r.setDirty();
	}

	/** O que a escolha decidiu, salvo no mundo (data/devilsden_nascer.dat): a linha e se o 1º olhar vira para o centro. */
	static final class Registro extends SavedData {
		static final String NOME = "devilsden_nascer";
		String texto = "";
		boolean virar;

		static Registro carregar(CompoundTag dados) {
			Registro r = new Registro();
			r.texto = dados.getString("texto");
			r.virar = dados.getBoolean("virar");
			return r;
		}

		@Override
		public CompoundTag save(CompoundTag dados) {
			dados.putString("texto", this.texto);
			dados.putBoolean("virar", this.virar);
			return dados;
		}
	}

	/**
	 * A PROPOSTA da frente (o pedido 3.7): na 1ª entrada do jogador no mundo que nasceu na cidade (sem nenhum tempo de jogo, parado no
	 * ponto), o olhar vira para o ângulo gravado com o ponto (ao longo da rua, para o lado do centro: o OndeONascer.yawNaCidade). O jogo
	 * sempre põe o 1º olhar para o sul (o fudgeSpawnLocation), que pode dar numa parede.
	 */
	static void virarNaPrimeiraEntrada(ServerPlayer jogador) {
		ServerLevel mundo = jogador.server.overworld();
		if (jogador.serverLevel() != mundo || !DevilsDenTerra.ehMundoDevilsDen(mundo)) {
			return;
		}
		Registro r = mundo.getDataStorage().get(Registro::carregar, Registro.NOME);
		if (r == null || !r.virar || jogador.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME)) > 0) {
			return;
		}
		BlockPos p = mundo.getSharedSpawnPos();
		if (Math.abs(jogador.getBlockX() - p.getX()) > 1 || Math.abs(jogador.getBlockZ() - p.getZ()) > 1) {
			return;
		}
		jogador.connection.teleport(jogador.getX(), jogador.getY(), jogador.getZ(), mundo.getSharedSpawnAngle(), 0.0F);
	}
}
