package com.devilsden.ruinas.nether;

import static com.devilsden.ruinas.nether.ParametrosDoNether.*;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

import com.devilsden.ruinas.nether.PopulacaoDoNether.Alvos;
import com.devilsden.ruinas.nether.PopulacaoDoNether.Biomas;
import com.devilsden.ruinas.nether.PopulacaoDoNether.Mob;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.terra.DevilsDenTerra;
import com.devilsden.terra.NoiteDoNether;
import com.devilsden.terra.ProtecaoDoInicio;
import com.devilsden.terra.RegrasDoNether;
import com.devilsden.terra.mixin.MetasDoMobAcessor;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

/**
 * O DIRETOR DOS MOBS DO NETHER (o Topo do Nether, etapa 2, 02/12/2026; a especificação, seções 0, 3 e 4; o pedido do dono: o piglin nas
 * cidades, "quanto maior a cidade, mais piglins"; o hoglin fora delas, nos 5 biomas; o wither skeleton nos vulcões e arredores; o ghast
 * principalmente nos desertos). Os biomas seguem com os spawners vazios (a regra sem-mobs-comuns): quem põe os 4 no mundo é este diretor,
 * no molde do {@code DiretorDaNoite}, porque a cidade não é bioma, a regra da luz do jogo esvaziaria a rua de dia, e o teto de 70 MONSTER
 * seria dividido com as criaturas da noite.
 * <ul>
 * <li>só no tipo do ermo ({@code DevilsDenTerra.ehTipoDoErmo}: os saves da 0.2.4 não ganham mob do Nether), no overworld, com o
 * doMobSpawning ligado e sem a pausa do {@code /dd nether pausar};</li>
 * <li>uma vez por segundo por jogador (a fase pelo UUID, como a noite): os alvos ({@link PopulacaoDoNether}) e os vivos com a marca
 * {@link RegrasDoNether#MARCA} a até 128 blocos dele; para cada tipo abaixo do alvo, e com o {@link ParametrosDoNether#TETO_GLOBAL}
 * deixando, 1 evento de nascer;</li>
 * <li>a cada tique, no máximo {@link ParametrosDoNether#LUGARES_POR_TIQUE} colunas entre os eventos ({@link LugarDoNether#achar});</li>
 * <li>com o lugar: o {@code finalizeSpawn} do jogo (o equipamento: a besta ou a espada de ouro do piglin, a espada de pedra do wither), o
 * piglin e o hoglin sempre adultos (o piglin com a arma: a decisão 4), o wither sem pegar item, a marca e o
 * {@code addFreshEntityWithPassengers}. Nunca {@code setPersistenceRequired}: o despawn é o do jogo (a mais de 128, na hora);</li>
 * <li>o teto global por um contador (o carregar e o descarregar das entidades marcadas), sem varrer o mundo;</li>
 * <li>o relógio: o próprio custo ({@code System.nanoTime}) no log a cada 60 s, a média e o pior.</li>
 * </ul>
 * A NOITE (a etapa 4, 02/12/2026; a especificação 04-etapa4): na janela [12.000, 23.459] o diretor não põe ninguém (o
 * {@link RegraDaHora#FORA_DA_NOITE}, o padrão provisório; a pergunta 5) e a fila se esvazia; o {@link FugaDoNether} conduz os marcados aos
 * abrigos a cada tique e o {@link DespawnDaNoite} tira os que saem do alcance de rastreio; o wither e o ghast marcados ganham a
 * {@link MetaDoAbrigoDoNether} no {@code ENTITY_LOAD}; o {@code ENTITY_UNLOAD} solta a reserva (todo motivo de remoção: a morte, o descarte,
 * o chunk descarregado) e o {@code SERVER_STOPPED} limpa tudo. Nos GameTests (a chave {@link RegrasDoNether#forcarNosTestes}, num mundo que
 * não é do tipo do ermo) só a noite roda, pelo relógio forçado ({@link NoiteDoNether#relogioDosTestes}).
 * <p>
 * O DRAGÃO DEFORMADO (as criaturas novas, 04/12/2026; a especificação 08, 2.6 e 5, com a correção A3 da crítica) é o 5º tipo: o alvo
 * ({@code floor(ghasts / 3 + u)}), o lugar no céu sobre as cidades, a marca, o teto global, a bolha e o aquecer valem como para os 4. Ele
 * caça de noite: na janela da noite o diretor põe SÓ o dragão (a fila guarda só os eventos dele e o passo do jogador só agenda o dele), o
 * {@link FugaDoNether} o pula e o {@link DespawnDaNoite} vale para ele (o alcance de 160 do tipo). O tipo vem do registro pelo id (o
 * {@link LugarDoNether#tipo}); sem o mod criaturas, o dragão fica desligado.
 */
public final class DiretorDoNether {
	/** A pausa do {@code /dd nether pausar} (o mod dev; a medida do desempenho). */
	public static volatile boolean pausado;
	/** O gancho da noite (a etapa 4, 02/12/2026): não nasce na janela da noite (o padrão provisório; os GameTests trocam). */
	public static volatile RegraDaHora regraDaHora = RegraDaHora.FORA_DA_NOITE;
	/** Os mobs que já ganharam a meta da noite (o wither e o ghast; o ENTITY_LOAD pode vir de novo para a mesma instância). */
	private static final Set<net.minecraft.world.entity.Mob> COM_META = Collections.newSetFromMap(new WeakHashMap<>());

	/** Um evento de nascer: o jogador, o tipo, os discos de perto (lidos no agendamento) e as colunas que restam. */
	static final class Evento {
		final UUID jogador;
		final Mob mob;
		final List<Povoado> discos;
		int tentativas = TENTATIVAS_POR_EVENTO;

		Evento(UUID jogador, Mob mob, List<Povoado> discos) {
			this.jogador = jogador;
			this.mob = mob;
			this.discos = discos;
		}
	}

	/** O estado do diretor num mundo. */
	static final class DoMundo {
		/** Os vivos marcados e carregados (o contador do teto global e da contagem por jogador). */
		final Set<net.minecraft.world.entity.Mob> vivos = Collections.newSetFromMap(new WeakHashMap<>());
		final ArrayDeque<Evento> fila = new ArrayDeque<>();
		final Map<UUID, Alvos> alvos = new HashMap<>();
		final Map<Mob, Integer> postos = new EnumMap<>(Mob.class);
		long nanos;
		long pior;
		int tiradosDaBolha;
		int tiques;
	}

	private static final Map<ServerLevel, DoMundo> MUNDOS = new WeakHashMap<>();

	private DiretorDoNether() {
	}

	public static void iniciar() {
		ServerEntityEvents.ENTITY_LOAD.register((entidade, mundo) -> {
			if (entidade instanceof net.minecraft.world.entity.Mob m && entidade.getTags().contains(RegrasDoNether.MARCA)) {
				mundo(mundo).vivos.add(m);
				FugaDoNether.esquecerACaca(m);
				if ((m instanceof WitherSkeleton || m instanceof Ghast) && COM_META.add(m)) {
					((MetasDoMobAcessor) m).devilsden$metas().addGoal(0, new MetaDoAbrigoDoNether(m));
				}
			}
		});
		ServerEntityEvents.ENTITY_UNLOAD.register((entidade, mundo) -> {
			if (entidade instanceof net.minecraft.world.entity.Mob m) {
				DoMundo dm = MUNDOS.get(mundo);
				if (dm != null) {
					dm.vivos.remove(m);
				}
				FugaDoNether.saiu(mundo, m);
				// a correção dos críticos: a reserva se solta em todo motivo de remoção (o chunk descarregado incluído)
				NoiteDoNether.esquecer(m);
			}
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((entidade, fonte) -> {
			if (entidade instanceof net.minecraft.world.entity.Mob m && RegrasDoNether.marcado(m)) {
				FugaDoNether.morreu(m, fonte);
			}
			if (entidade instanceof net.minecraft.world.entity.Mob m && RegrasDoNether.marcado(m) && RegrasDoNether.pesadelo(fonte.getEntity())) {
				NoiteDoNether.mortosPorPesadelo++;
				if (NoiteDoNether.abrigado(m)) {
					NoiteDoNether.mortosAbrigados++;
				}
			}
		});
		ServerTickEvents.END_WORLD_TICK.register(DiretorDoNether::tique);
		ServerLifecycleEvents.SERVER_STARTED.register(servidor -> aquecer(servidor.overworld()));
		ServerLifecycleEvents.SERVER_STOPPED.register(servidor -> {
			MUNDOS.clear();
			pausado = false;
			NoiteDoNether.limpar();
			FugaDoNether.limpar();
		});
	}

	/**
	 * O AQUECIMENTO (medido em 02/12/2026: o 1º piglin da sessão custou 471 ms num tique só, a "busca das colunas", e nunca mais; o carregar
	 * das classes e o cérebro do piglin na 1ª vez). No mundo do tipo do ermo, ao abrir o servidor (atrás da tela de carregar), cria e solta um
	 * de cada um dos 4, sem pôr no mundo: o custo sai do jogo. Desde a revisão de 02/12/2026 (o pior do 1º minuto ainda a 48 ms), o
	 * aquecimento passa também pelo resto do caminho do nascer: o {@code finalizeSpawn} e os ajustes, a regra do lugar ({@link
	 * LugarDoNether#serve}), a linha de vista (o {@code clip}) e o bioma pelos dois caminhos (o chunk carregado e a conta do clima).
	 */
	static void aquecer(ServerLevel level) {
		if (level == null || !DevilsDenTerra.ehTipoDoErmo(level)) {
			return;
		}
		long t0 = System.nanoTime();
		BlockPos ponto = level.getSharedSpawnPos();
		for (Mob mob : Mob.values()) {
			EntityType<? extends net.minecraft.world.entity.Mob> tipo = LugarDoNether.tipo(mob);
			net.minecraft.world.entity.Mob e = tipo == null ? null : tipo.create(level);
			if (e != null) {
				e.moveTo(ponto.getX() + 0.5, ponto.getY(), ponto.getZ() + 0.5, 0.0F, 0.0F);
				try {
					e.finalizeSpawn(level, level.getCurrentDifficultyAt(ponto), MobSpawnType.NATURAL, null, null);
					ajustar(e, level.random);
					LugarDoNether.serve(level, ponto, e.getType());
					level.clip(new net.minecraft.world.level.ClipContext(e.getEyePosition(), e.position().add(8.0, 2.0, 8.0),
							net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, e));
				} finally {
					e.discard();
				}
			}
		}
		LugarDoNether.biomas(level).em(ponto.getX(), ponto.getZ());
		LugarDoNether.biomas(level).em(ponto.getX() + 100_000, ponto.getZ() + 100_000);
		LugarDoNether.log(String.format(Locale.ROOT, "o aquecimento dos %d em %.1f ms", Mob.values().length, (System.nanoTime() - t0) / 1e6));
	}

	static DoMundo mundo(ServerLevel level) {
		return MUNDOS.computeIfAbsent(level, l -> new DoMundo());
	}

	/** Os vivos marcados e carregados deste mundo (a cópia; o {@code /dd nether contagem}). */
	public static List<net.minecraft.world.entity.Mob> vivos(ServerLevel level) {
		DoMundo dm = MUNDOS.get(level);
		return dm == null ? List.of() : new ArrayList<>(dm.vivos);
	}

	/** Os últimos alvos calculados para o jogador (ou null). */
	@Nullable
	public static Alvos ultimosAlvos(ServerLevel level, UUID jogador) {
		DoMundo dm = MUNDOS.get(level);
		return dm == null ? null : dm.alvos.get(jogador);
	}

	/** Os alvos do jogador agora (o {@code /dd nether contagem}). */
	public static Alvos alvosDe(ServerLevel level, ServerPlayer jogador) {
		List<Povoado> discos = LugarDoNether.discosPerto(level, jogador.getBlockX(), jogador.getBlockZ());
		return PopulacaoDoNether.alvos(jogador.getX(), jogador.getZ(), discos, LugarDoNether.biomas(level),
				level.getDifficulty() == Difficulty.PEACEFUL, jogador.getUUID(), level.getGameTime());
	}

	/** Quantos de cada tipo o diretor pôs desde que o servidor abriu. */
	public static Map<Mob, Integer> postos(ServerLevel level) {
		DoMundo dm = MUNDOS.get(level);
		return dm == null ? Map.of() : new EnumMap<>(dm.postos);
	}

	static void tique(ServerLevel level) {
		if (level.dimension() != Level.OVERWORLD) {
			return;
		}
		boolean ermo = DevilsDenTerra.ehTipoDoErmo(level);
		if (!ermo && !RegrasDoNether.forcarNosTestes) {
			return;
		}
		long t0 = System.nanoTime();
		DoMundo m = mundo(level);
		if (!m.vivos.isEmpty()) {
			// a noite (a etapa 4): a fuga, o abrigo e o despawn
			FugaDoNether.tique(level, m.vivos);
			lento(t0, "a noite");
		}
		if (!ermo) {
			return;
		}
		boolean noite = NoiteDoNether.noite(NoiteDoNether.relogioDe(level));
		if (noite) {
			// à noite o diretor não põe os 4 (o padrão provisório; a pergunta 5): a fila fica só com o dragão (a especificação 08, A3: ele
			// caça de noite também)
			m.fila.removeIf(e -> e.mob != Mob.DRAGAO);
		}
		if (!pausado && level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
			for (ServerPlayer j : level.players()) {
				if (!j.isSpectator() && j.isAlive() && Math.floorMod(level.getGameTime() + j.getUUID().hashCode(), (long) SEGUNDO) == 0) {
					long a = System.nanoTime();
					passoDoJogador(level, m, j, noite);
					lento(a, "o passo do jogador");
				}
			}
			long b = System.nanoTime();
			buscar(level, m);
			lento(b, "a busca das colunas");
			if (level.getGameTime() % SEGUNDO == 3) {
				esvaziarABolha(level, m);
			}
		} else {
			m.fila.clear();
		}
		long dt = System.nanoTime() - t0;
		m.nanos += dt;
		m.pior = Math.max(m.pior, dt);
		if (++m.tiques >= RELOGIO_A_CADA) {
			LugarDoNether.log(String.format(Locale.ROOT, "o diretor: média %.4f ms, pior %.3f ms em %d tiques; %d vivos marcados; postos %s",
					m.nanos / 1e6 / m.tiques, m.pior / 1e6, m.tiques, m.vivos.size(), m.postos));
			m.nanos = 0;
			m.pior = 0;
			m.tiques = 0;
		}
	}

	/** O tique lento (mais de 50 ms) vai ao log com a parte que o fez: a prova do custo (a régua do diretor, a especificação 7.3). */
	static void lento(long desde, String parte) {
		long dt = System.nanoTime() - desde;
		if (dt > 50_000_000L) {
			LugarDoNether.log(String.format(Locale.ROOT, "tique lento: %.1f ms em %s", dt / 1e6, parte));
		}
	}

	/** A conta de um jogador, uma vez por segundo: os alvos, os vivos perto dele e os eventos. */
	static void passoDoJogador(ServerLevel level, DoMundo m, ServerPlayer j, boolean soDragao) {
		List<Povoado> discos = LugarDoNether.discosPerto(level, j.getBlockX(), j.getBlockZ());
		Biomas biomas = LugarDoNether.biomas(level);
		Alvos alvos = PopulacaoDoNether.alvos(j.getX(), j.getZ(), discos, biomas, level.getDifficulty() == Difficulty.PEACEFUL, j.getUUID(),
				level.getGameTime());
		m.alvos.put(j.getUUID(), alvos);
		int[] perto = contarPerto(m, j.getX(), j.getZ());
		for (Mob mob : Mob.values()) {
			if (soDragao && mob != Mob.DRAGAO || LugarDoNether.tipo(mob) == null) {
				continue;
			}
			if (perto[mob.ordinal()] >= alvos.de(mob) || m.vivos.size() + m.fila.size() >= TETO_GLOBAL || pendente(m, j.getUUID(), mob)) {
				continue;
			}
			m.fila.add(new Evento(j.getUUID(), mob, discos));
		}
	}

	/**
	 * A BOLHA DO INÍCIO SEM INIMIGO (o desvio medido em 02/12/2026: o roteiro topo-nether-e2-criacao achou 1 ghast aos 20 s e 1 piglin aos 60 s a
	 * menos de 100 blocos do ponto, que nasceram fora e entraram andando ou flutuando). Com a bolha ativa, uma vez por segundo, o marcado que
	 * está dentro dela e fora da vista de todos sai do mundo (o despawn, como o do jogo longe do jogador): ninguém o vê sumir. O que está à
	 * vista fica até sair dela.
	 */
	static void esvaziarABolha(ServerLevel level, DoMundo m) {
		if (m.vivos.isEmpty() || !ProtecaoDoInicio.de(level).ativa) {
			return;
		}
		for (net.minecraft.world.entity.Mob e : new ArrayList<>(m.vivos)) {
			if (!e.isRemoved() && ProtecaoDoInicio.bloqueia(level, e.getX(), e.getZ())
					&& LugarDoNether.foraDaVistaDeTodos(level, e.position(), e.getBbHeight())) {
				e.discard();
				m.tiradosDaBolha++;
			}
		}
	}

	/** Os vivos marcados a até 128 blocos (no plano) de (x, z), por tipo. */
	static int[] contarPerto(DoMundo m, double x, double z) {
		int[] n = new int[Mob.values().length];
		double r2 = RAIO_DE_PRESENCA * RAIO_DE_PRESENCA;
		for (net.minecraft.world.entity.Mob e : m.vivos) {
			if (e.isRemoved()) {
				continue;
			}
			double dx = e.getX() - x;
			double dz = e.getZ() - z;
			Mob mob = mobDe(e.getType());
			if (mob != null && dx * dx + dz * dz <= r2) {
				n[mob.ordinal()]++;
			}
		}
		return n;
	}

	@Nullable
	public static Mob mobDe(EntityType<?> tipo) {
		if (tipo == EntityType.PIGLIN) {
			return Mob.PIGLIN;
		}
		if (tipo == EntityType.HOGLIN) {
			return Mob.HOGLIN;
		}
		if (tipo == EntityType.WITHER_SKELETON) {
			return Mob.WITHER;
		}
		if (tipo == EntityType.GHAST) {
			return Mob.GHAST;
		}
		return tipo != null && tipo == LugarDoNether.tipoDoDragao() ? Mob.DRAGAO : null;
	}

	static boolean pendente(DoMundo m, UUID jogador, Mob mob) {
		for (Evento e : m.fila) {
			if (e.mob == mob && e.jogador.equals(jogador)) {
				return true;
			}
		}
		return false;
	}

	/** As colunas do tique: até 6, entre os eventos da fila (um por vez, em rodízio). */
	static void buscar(ServerLevel level, DoMundo m) {
		int orcamento = LUGARES_POR_TIQUE;
		RandomSource r = level.random;
		Biomas biomas = null;
		while (orcamento > 0 && !m.fila.isEmpty()) {
			Evento e = m.fila.poll();
			ServerPlayer j = level.getPlayerByUUID(e.jogador) instanceof ServerPlayer sp ? sp : null;
			if (j == null || !j.isAlive() || j.isSpectator()) {
				continue;
			}
			orcamento--;
			e.tentativas--;
			if (biomas == null) {
				biomas = LugarDoNether.biomas(level);
			}
			BlockPos pes = LugarDoNether.achar(level, j, e.mob, e.discos, biomas, r);
			if (pes != null && regraDaHora.podeNascer(level, LugarDoNether.tipo(e.mob))) {
				int n = e.mob == Mob.HOGLIN ? HOGLIN_GRUPO_MIN + r.nextInt(HOGLIN_GRUPO_MAX - HOGLIN_GRUPO_MIN + 1) : 1;
				n = Math.min(n, TETO_GLOBAL - m.vivos.size());
				for (int i = 0; i < n; i++) {
					double folga = n > 1 ? 0.3 : 0.0;
					criar(level, e.mob, pes, (r.nextDouble() - 0.5) * folga, (r.nextDouble() - 0.5) * folga, MobSpawnType.NATURAL);
				}
				continue;
			}
			if (e.tentativas > 0) {
				m.fila.add(e);
			}
		}
	}

	/**
	 * Cria e põe um mob do Nether nos pés {@code pes} (+ o desvio): o {@code finalizeSpawn} do jogo, os ajustes (adulto e armado, o wither sem
	 * pegar item) e a marca. O {@code /dd nether encher} usa o mesmo caminho. Devolve o mob posto, ou null.
	 */
	@Nullable
	public static net.minecraft.world.entity.Mob criar(ServerLevel level, Mob mob, BlockPos pes, double dx, double dz, MobSpawnType como) {
		EntityType<? extends net.minecraft.world.entity.Mob> tipo = LugarDoNether.tipo(mob);
		net.minecraft.world.entity.Mob e = tipo == null ? null : tipo.create(level);
		if (e == null) {
			return null;
		}
		e.moveTo(pes.getX() + 0.5 + dx, pes.getY(), pes.getZ() + 0.5 + dz, level.random.nextFloat() * 360.0F, 0.0F);
		if (e instanceof Piglin piglin) {
			// a decisão 4 (a correção do crítico): adulto antes do finalizeSpawn...
			piglin.setBaby(false);
		}
		e.finalizeSpawn(level, level.getCurrentDifficultyAt(pes), como, null, null);
		ajustar(e, level.random);
		e.addTag(RegrasDoNether.MARCA);
		if (!level.tryAddFreshEntityWithPassengers(e)) {
			return null;
		}
		DoMundo m = mundo(level);
		m.postos.merge(mob, 1, Integer::sum);
		return e;
	}

	/**
	 * Os ajustes depois do {@code finalizeSpawn}: o piglin e o hoglin adultos (o {@code finalizeSpawn} do jogo sorteia 20% de bebês DEPOIS
	 * de qualquer setBaby de antes; o bebê do piglin também sai sem arma e nunca ataca), o piglin com a arma do jogo (a besta ou a espada de
	 * ouro, meio a meio, o {@code Piglin.createSpawnWeapon}); o wither skeleton sem pegar item do chão.
	 */
	static void ajustar(net.minecraft.world.entity.Mob e, RandomSource r) {
		if (e instanceof Piglin piglin) {
			piglin.setBaby(false);
			if (piglin.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
				piglin.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(r.nextFloat() < 0.5F ? Items.CROSSBOW : Items.GOLDEN_SWORD));
			}
		} else if (e instanceof Hoglin hoglin) {
			hoglin.setBaby(false);
		} else if (e instanceof WitherSkeleton wither) {
			wither.setCanPickUpLoot(false);
		}
	}

	/** O texto do estado (o {@code /dd nether contagem}). */
	public static String estado(ServerLevel level) {
		DoMundo m = MUNDOS.get(level);
		return m == null ? "o diretor ainda não rodou neste mundo" : String.format(Locale.ROOT, "%d vivos marcados, %d eventos na fila, pausado %s, postos %s, tirados da bolha %d",
				m.vivos.size(), m.fila.size(), pausado, m.postos, m.tiradosDaBolha);
	}

	/** É um mob do diretor? (a marca) */
	public static boolean doDiretor(Entity e) {
		return e.getTags().contains(RegrasDoNether.MARCA);
	}
}
