package com.devilsden.ruinas.nether;

import static com.devilsden.ruinas.nether.ParametrosDoNether.*;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

import com.devilsden.ruinas.nether.AbrigoDoNether.Candidato;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.terra.NoiteDoNether;
import com.devilsden.terra.NoiteDoNether.Estado;
import com.devilsden.terra.NoiteDoNether.Info;
import com.devilsden.terra.RegrasDoNether;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/**
 * O CONDUTOR DA NOITE DOS MOBS DO NETHER (o Topo do Nether, etapa 4, 02/12/2026; a especificação 04-etapa4, seções 3 e 7, com o quadro das
 * decisões e as correções dos críticos). A cada tique, para cada mob marcado e carregado (os {@code vivos} do diretor, no máximo 60):
 * <ul>
 * <li>a hora ({@link NoiteDoNether#pelaHora}): a rampa dele chegou, BUSCANDO (o ghast, SUBINDO); o relógio saiu da janela por qualquer
 * caminho, SAINDO na hora (a reserva solta, o {@code HUNTED_RECENTLY} da noite apagado);</li>
 * <li>BUSCANDO: o som do recuo (70% dos mobs, uma vez por noite), sem luta nova, e o pedido de abrigo na fila (as colunas da
 * {@link AbrigoDoNether}, no máximo {@link ParametrosDoNether#ABRIGO_CELULAS_POR_TIQUE} células por tique entre todas as buscas);</li>
 * <li>FUGINDO: corre ao abrigo (o {@code WALK_TARGET} do piglin e do hoglin; a {@link MetaDoAbrigoDoNether} do wither) na velocidade dele
 * (1,15 a 1,40 pelo UUID); desiste em 30 s ou com o caminho sem alcance;</li>
 * <li>ABRIGADO: o destino REPOSTO A CADA TIQUE (a correção: o passeio do ocioso o levaria para fora), salvo com a luta permitida (o acuado,
 * o revide); o lugar conferido uma vez por segundo;</li>
 * <li>SEM_ABRIGO: foge do pesadelo; anda para a PISTA mais perto (o lugar que um vizinho achou, a até 48); o piglin na cidade anda 16 para
 * outro lado, o de fora e o hoglin ao povoado; busca de novo a cada 2 s, enquanto anda;</li>
 * <li>o alvo do wither e do ghast filtrado ({@link NoiteDoNether#alvoPermitido}): sem briga entre os 4, sem o pesadelo, com o revide;</li>
 * <li>uma vez por segundo, na janela, o {@link DespawnDaNoite}.</li>
 * </ul>
 * O custo vai ao log a cada 60 s ("[nether] a noite: ..."); o tique acima de 50 ms sai na hora.
 */
public final class FugaDoNether {
	/** Uma busca de abrigo na fila. */
	static final class Busca {
		final Mob mob;
		final Info info;
		final List<Povoado> discos;
		/** A geração do Info no pedido (a revisão de 03/12/2026): outra no Info, a busca é velha e sai da fila. */
		final int geracao;
		int colunas;
		/**
		 * O plano das colunas (a revisão da busca, 03/12/2026), feito na 1ª coluna lida: {x, z} juntos; a própria coluna, as em volta das
		 * pistas, a grade. Achou até {@code fimDasPistas} (as pistas lidas), conclui sem a grade.
		 */
		@Nullable
		int[] plano;
		int fimDasPistas;
		/** As pistas olhadas (a busca sem lugar as recusa: o SEM_ABRIGO não volta a andar para elas). */
		final List<BlockPos> pistasOlhadas = new ArrayList<>();
		/** As melhores candidatas (no máximo {@link ParametrosDoNether#CANDIDATAS_POR_BUSCA}), pela nota. */
		final List<Candidato> melhores = new ArrayList<>();
		/** As colunas acabaram; falta concluir (a conferência do caminho espera o orçamento do tique). */
		boolean pronta;

		Busca(Mob mob, Info info, List<Povoado> discos) {
			this.mob = mob;
			this.info = info;
			this.discos = discos;
			this.geracao = info.geracao;
		}
	}

	/** Um lugar que um mob achou nesta noite (a revisão da busca, 03/12/2026): a pista para os vizinhos do mesmo tipo. */
	record Pista(BlockPos pes, net.minecraft.world.entity.EntityType<?> tipo, long noite) {
	}

	/** O estado do condutor num mundo. */
	static final class DoMundo {
		final ArrayDeque<Busca> fila = new ArrayDeque<>();
		/** As pistas, das mais velhas às mais novas (no máximo {@link ParametrosDoNether#PISTAS_GUARDADAS}). */
		final ArrayDeque<Pista> pistas = new ArrayDeque<>();
		/** As buscas concluídas e as que acharam pela pista (o log de 60 s). */
		int buscas;
		int pelaPista;
		int colunasLidas;
		/** Os caminhos conferidos na conclusão e os que não chegavam (o log de 60 s). */
		int conferidos;
		int semCaminho;
		/** As conferências de caminho que ainda cabem neste tique. */
		int conferencias;
		long nanos;
		long pior;
		int tiques;
		int caminhos;
	}

	private static final Map<ServerLevel, DoMundo> MUNDOS = new WeakHashMap<>();
	/** A tag do piglin com o {@code HUNTED_RECENTLY} posto pela noite (vai ao disco; o {@link #esquecerACaca} a lê no ENTITY_LOAD). */
	public static final String CACA_DA_NOITE = "devilsden_caca_da_noite";

	private FugaDoNether() {
	}

	static DoMundo mundo(ServerLevel level) {
		return MUNDOS.computeIfAbsent(level, l -> new DoMundo());
	}

	static void limpar() {
		MUNDOS.clear();
		REMOVIDOS.clear();
		CAUSAS.clear();
		DespawnDaNoite.limpar();
	}

	// ---------------------------------------------------------------- a conta pura

	/** A velocidade da corrida deste mob (1,15 a 1,40 pelo hash: nada com cara de padrão). */
	public static float velocidade(int hash) {
		return (float) (VELOCIDADE_MIN + (VELOCIDADE_MAX - VELOCIDADE_MIN) * Math.floorMod(hash * 31 + 7, 1000) / 999.0);
	}

	/** Este mob toca o som do recuo (70% pelo hash)? */
	public static boolean tocaOSom(int hash) {
		return Math.floorMod(hash * 17 + 3, 100) < SOM_EM_CEM;
	}

	// ---------------------------------------------------------------- o tique

	static void tique(ServerLevel level, Collection<Mob> vivosDoDiretor) {
		long t0 = System.nanoTime();
		DoMundo m = mundo(level);
		long t = level.getGameTime();
		long dia = NoiteDoNether.relogioDe(level);
		List<Mob> vivos = new ArrayList<>(vivosDoDiretor);
		m.caminhos = CAMINHOS_POR_TIQUE;
		for (Mob mob : vivos) {
			if (!mob.isRemoved() && mob.isAlive() && RegrasDoNether.marcado(mob)) {
				conduzir(level, m, mob, t, dia);
			}
		}
		buscar(level, m, t);
		if (t % SEGUNDO == 7 && NoiteDoNether.noite(dia)) {
			DespawnDaNoite.passo(level, vivos);
		}
		long dt = System.nanoTime() - t0;
		if (dt > 50_000_000L) {
			LugarDoNether.log(String.format(Locale.ROOT, "tique lento: %.1f ms na noite (%d vivos, %d buscas)", dt / 1e6, vivos.size(),
					m.fila.size()));
		}
		m.nanos += dt;
		m.pior = Math.max(m.pior, dt);
		if (++m.tiques >= RELOGIO_A_CADA) {
			if (NoiteDoNether.noite(dia)) {
				int[] n = new int[Estado.values().length];
				for (Mob mob : vivos) {
					n[NoiteDoNether.estado(mob).ordinal()]++;
				}
				LugarDoNether.log(String.format(Locale.ROOT, "a noite: média %.4f ms, pior %.3f ms; abrigados %d de %d; buscando %d; fugindo %d; sem"
						+ " abrigo %d; subindo %d; descartados %s; soltos %d; buscas %d (pela pista %d), colunas %d, pistas %d, caminhos conferidos %d (sem chegar %d)", m.nanos / 1e6 / m.tiques,
						m.pior / 1e6, n[Estado.ABRIGADO.ordinal()], vivos.size(), n[Estado.BUSCANDO.ordinal()], n[Estado.FUGINDO.ordinal()],
						n[Estado.SEM_ABRIGO.ordinal()], n[Estado.SUBINDO.ordinal()], DespawnDaNoite.descartados(), DespawnDaNoite.soltos(), m.buscas,
						m.pelaPista, m.colunasLidas, m.pistas.size(), m.conferidos, m.semCaminho));
			}
			m.nanos = 0;
			m.pior = 0;
			m.tiques = 0;
			m.buscas = 0;
			m.pelaPista = 0;
			m.colunasLidas = 0;
			m.conferidos = 0;
			m.semCaminho = 0;
		}
	}

	/** Um mob, um tique. */
	static void conduzir(ServerLevel level, DoMundo m, Mob mob, long t, long dia) {
		if (DiretorDoNether.mobDe(mob.getType()) == PopulacaoDoNether.Mob.DRAGAO) {
			// o dragão deformado fica fora da fuga (as criaturas novas, 04/12/2026; a especificação 08, 5): ele caça de noite
			return;
		}
		int hash = mob.getUUID().hashCode();
		boolean panico = NoiteDoNether.emPanico(hash, dia);
		Info i = panico ? NoiteDoNether.info(mob) : NoiteDoNether.infoSeHouver(mob);
		if (i == null) {
			return;
		}
		Estado novo = NoiteDoNether.pelaHora(i.estado, panico, mob instanceof Ghast);
		if (novo != i.estado) {
			entrar(level, mob, i, novo, t, dia, hash);
		}
		boolean porSegundo = Math.floorMod(t + hash, (long) SEGUNDO) == 0;
		if (i.estado.daFuga()) {
			filtrarOAlvo(mob, i);
		}
		switch (i.estado) {
			case BUSCANDO -> {
				if (!i.emBusca && t >= i.proximaBusca) {
					pedirBusca(level, m, mob, i);
				}
				if (porSegundo) {
					fugirDoPesadelo(level, m, mob, i);
				}
			}
			case FUGINDO -> fugindo(level, m, mob, i, t);
			case ABRIGADO -> abrigado(level, m, mob, i, t, porSegundo);
			case SEM_ABRIGO -> {
				if (!i.emBusca && t >= i.proximaBusca) {
					i.proximaBusca = t + SEM_ABRIGO_REBUSCA;
					pedirBusca(level, m, mob, i);
				}
				if (porSegundo) {
					semAbrigo(level, m, mob, i);
				}
			}
			case SAINDO -> {
				if (i.destino == null || NoiteDoNether.pertoDoLugar(mob, i.destino) || t - i.desde > SAIDA_TETO) {
					NoiteDoNether.esquecer(mob);
				} else {
					andar(m, mob, i, i.destino, VELOCIDADE_QUIETO);
				}
			}
			default -> {
			}
		}
	}

	/** A passagem de estado pela hora. */
	static void entrar(ServerLevel level, Mob mob, Info i, Estado novo, long t, long dia, int hash) {
		Estado antes = i.estado;
		i.estado = novo;
		i.desde = t;
		if (novo == Estado.SAINDO) {
			// a correção: por qualquer caminho, a reserva solta e a memória da noite apagada
			i.soltar();
			i.geracao++;
			i.emBusca = false;
			if (i.cacaPresa && mob instanceof Piglin p) {
				p.getBrain().eraseMemory(MemoryModuleType.HUNTED_RECENTLY);
			}
			i.cacaPresa = false;
			mob.removeTag(CACA_DA_NOITE);
			i.destino = ceuAbertoPerto(level, mob);
			if (temCerebro(mob)) {
				mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
			}
			return;
		}
		if (antes == Estado.DIA || antes == Estado.SAINDO) {
			// o começo da noite deste mob
			i.panicoEm = t;
			i.abrigouEm = -1;
			i.buscasSemLugar = 0;
			i.presoTrocas = 0;
			i.recusados.clear();
			i.velocidade = velocidade(hash);
			i.proximaBusca = t;
			i.emBusca = false;
			pararALuta(mob, i, dia);
			long noite = NoiteDoNether.numero(dia);
			if (i.somNaNoite != noite && tocaOSom(hash)) {
				i.somNaNoite = noite;
				if (mob instanceof Piglin) {
					level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.PIGLIN_RETREAT, SoundSource.HOSTILE, 1.0F,
							0.9F + mob.getRandom().nextFloat() * 0.2F);
				} else if (mob instanceof Hoglin) {
					level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.HOGLIN_RETREAT, SoundSource.HOSTILE, 1.0F,
							0.9F + mob.getRandom().nextFloat() * 0.2F);
				}
			}
		}
	}

	/** Sem luta nova: o alvo que não é jogador sai, a caça ao hoglin espera até o fim da noite, o recuo do jogo sai. */
	static void pararALuta(Mob mob, Info i, long dia) {
		if (temCerebro(mob)) {
			Brain<?> b = mob.getBrain();
			b.eraseMemory(MemoryModuleType.WALK_TARGET);
			Optional<LivingEntity> alvo = b.getMemoryInternal(MemoryModuleType.ATTACK_TARGET);
			if (alvo != null && alvo.isPresent() && !(alvo.get() instanceof Player)) {
				b.eraseMemory(MemoryModuleType.ATTACK_TARGET);
			}
			Optional<java.util.UUID> raiva = b.getMemoryInternal(MemoryModuleType.ANGRY_AT);
			if (raiva != null && raiva.isPresent() && mob.level().getPlayerByUUID(raiva.get()) == null) {
				b.eraseMemory(MemoryModuleType.ANGRY_AT);
			}
			if (b.checkMemory(MemoryModuleType.AVOID_TARGET, net.minecraft.world.entity.ai.memory.MemoryStatus.REGISTERED)) {
				b.eraseMemory(MemoryModuleType.AVOID_TARGET);
			}
			if (mob instanceof Piglin) {
				long ate = Math.max(SEGUNDO, NoiteDoNether.SAIDA_INICIO + NoiteDoNether.SAIDA_RAMPA - NoiteDoNether.relogio(dia));
				b.setMemoryWithExpiry(MemoryModuleType.HUNTED_RECENTLY, true, ate);
				i.cacaPresa = true;
				// a revisão de 03/12/2026: a memória vai ao disco com o piglin (o Codec.BOOL), o Info não; a tag lembra quem a pôs
				mob.addTag(CACA_DA_NOITE);
			}
		} else if (mob.getTarget() != null && !NoiteDoNether.alvoPermitido(mob, mob.getTarget())) {
			mob.setTarget(null);
		}
	}

	/** O alvo de agora só se permitido (o wither e o ghast pelo {@code setTarget}; o piglin e o hoglin pelo {@code ATTACK_TARGET}). */
	static void filtrarOAlvo(Mob mob, Info i) {
		if (temCerebro(mob)) {
			Optional<LivingEntity> alvo = mob.getBrain().getMemoryInternal(MemoryModuleType.ATTACK_TARGET);
			if (alvo != null && alvo.isPresent() && !NoiteDoNether.alvoPermitido(mob, alvo.get())) {
				mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
			}
		} else {
			LivingEntity alvo = mob.getTarget();
			if (alvo != null && !NoiteDoNether.alvoPermitido(mob, alvo)) {
				mob.setTarget(null);
			}
			// o wither e o ghast não têm o wasHurtBy do cérebro: o golpe do pesadelo e o do jogador se leem aqui
			LivingEntity quem = mob.getLastHurtByMob();
			if (quem != null && mob.getLastHurtByMobTimestamp() != i.golpeVisto) {
				i.golpeVisto = mob.getLastHurtByMobTimestamp();
				if (quem instanceof Player jogador) {
					NoiteDoNether.feridoPorJogador(mob, jogador);
				} else if (RegrasDoNether.pesadelo(quem) && !(mob instanceof Ghast)) {
					NoiteDoNether.feridoPorPesadelo(mob, quem);
				}
			}
		}
	}

	static boolean temLutaPermitida(Mob mob) {
		LivingEntity alvo;
		if (temCerebro(mob)) {
			Optional<LivingEntity> o = mob.getBrain().getMemoryInternal(MemoryModuleType.ATTACK_TARGET);
			alvo = o == null ? null : o.orElse(null);
		} else {
			alvo = mob.getTarget();
		}
		return alvo != null && alvo.isAlive() && NoiteDoNether.alvoPermitido(mob, alvo);
	}

	static boolean temCerebro(Mob mob) {
		return mob instanceof Piglin || mob instanceof Hoglin;
	}

	// ---------------------------------------------------------------- os estados

	static void fugindo(ServerLevel level, DoMundo m, Mob mob, Info i, long t) {
		if (i.abrigo == null) {
			i.estado = Estado.BUSCANDO;
			return;
		}
		if (NoiteDoNether.pertoDoLugar(mob, i.abrigo)) {
			i.estado = Estado.ABRIGADO;
			i.abrigouEm = t;
			i.desde = t;
			return;
		}
		boolean semAlcance = false;
		if (temCerebro(mob)) {
			Optional<Long> desde = mob.getBrain().getMemoryInternal(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
			semAlcance = desde != null && desde.isPresent() && t - desde.get() > SEM_ALCANCE;
		}
		// preso: sem andar 0,5 bloco em 3 s (a luta permitida não conta: ela segura o mob de propósito)
		double dx = mob.getX() - i.ultimoX;
		double dz = mob.getZ() - i.ultimoZ;
		if (dx * dx + dz * dz > 0.25 || i.progressoEm < i.desde || temLutaPermitida(mob)) {
			i.ultimoX = mob.getX();
			i.ultimoZ = mob.getZ();
			i.progressoEm = t;
		}
		boolean preso = t - i.progressoEm > PRESO;
		if (preso && presoSemSair(i, mob)) {
			// a revisão de 03/12/2026 (o roteiro do pânico: o piglin no telhado a y 130 trocou de abrigo 3 vezes em 50 s sem sair do bloco): o
			// lugar não tem caminho daqui; sem abrigo, sem pedir outro a cada 3 s
			recusar(mob, i, t);
			i.estado = Estado.SEM_ABRIGO;
			i.proximaBusca = t + SEM_ABRIGO_REBUSCA;
			return;
		}
		if (t - i.desde > FUGA_TETO || semAlcance || preso) {
			recusar(mob, i, t);
			return;
		}
		if (!temLutaPermitida(mob)) {
			andar(m, mob, i, i.abrigo, i.velocidade);
		}
	}

	/**
	 * O preso de agora soma uma troca: a troca conta se ele está a até {@link ParametrosDoNether#PRESO_MESMO_LUGAR} de onde a 1ª troca o achou
	 * (senão, a conta recomeça ali). Devolve se as trocas chegaram a {@link ParametrosDoNether#PRESO_TROCAS}.
	 */
	static boolean presoSemSair(Info i, Mob mob) {
		double dx = mob.getX() - i.presoX;
		double dz = mob.getZ() - i.presoZ;
		if (i.presoTrocas == 0 || dx * dx + dz * dz > PRESO_MESMO_LUGAR * PRESO_MESMO_LUGAR) {
			i.presoTrocas = 1;
			i.presoX = mob.getX();
			i.presoZ = mob.getZ();
		} else {
			i.presoTrocas++;
		}
		return i.presoTrocas >= PRESO_TROCAS;
	}

	static void abrigado(ServerLevel level, DoMundo m, Mob mob, Info i, long t, boolean porSegundo) {
		if (i.abrigo == null) {
			i.estado = Estado.BUSCANDO;
			return;
		}
		if (porSegundo && !AbrigoDoNether.aindaServe(level, mob, i.abrigo)) {
			// o teto quebrado, a parede aberta: outro abrigo
			recusar(mob, i, t);
			return;
		}
		if (temLutaPermitida(mob)) {
			// o acuado e o revide: a luta, sem puxar de volta
			return;
		}
		// a correção dos críticos: o destino reposto a cada tique (o passeio do ocioso o levaria para fora)
		andar(m, mob, i, i.abrigo, NoiteDoNether.pertoDoLugar(mob, i.abrigo) ? VELOCIDADE_QUIETO : (float) i.velocidade);
	}

	/** O abrigo não deu: volta a buscar, sem aquele lugar. */
	static void recusar(Mob mob, Info i, long t) {
		if (i.abrigo != null) {
			i.recusados.add(i.abrigo);
		}
		i.soltar();
		i.estado = Estado.BUSCANDO;
		i.desde = t;
		i.proximaBusca = t;
		i.geracao++;
		i.emBusca = false;
		if (temCerebro(mob)) {
			mob.getBrain().eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
		}
	}

	static void semAbrigo(ServerLevel level, DoMundo m, Mob mob, Info i) {
		if (fugirDoPesadelo(level, m, mob, i)) {
			return;
		}
		// a revisão da busca (03/12/2026): o lugar que um vizinho achou a até 48 puxa o sem abrigo (aos pedaços de 16; a busca de 2 em 2 s,
		// em volta de onde ele estiver, olha as colunas da pista quando ela chega a 16)
		Pista pista = pistaMaisPerto(m, mob, i, NoiteDoNether.numero(NoiteDoNether.relogioDe(level)), PISTA_LONGE);
		if (pista != null) {
			BlockPos alvo = pista.pes();
			double dx = alvo.getX() + 0.5 - mob.getX();
			double dz = alvo.getZ() + 0.5 - mob.getZ();
			double d = Math.sqrt(dx * dx + dz * dz);
			if (d > ABRIGO_RAIO) {
				int x = Mth.floor(mob.getX() + dx / d * ABRIGO_RAIO);
				int z = Mth.floor(mob.getZ() + dz / d * ABRIGO_RAIO);
				if (level.isPositionEntityTicking(new BlockPos(x, mob.getBlockY(), z))) {
					alvo = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
				}
			}
			boolean chegouOuParou = i.destino == null || NoiteDoNether.pertoDoLugar(mob, i.destino)
					|| mob instanceof PathfinderMob pm && pm.getNavigation().isDone();
			andar(m, mob, i, chegouOuParou ? alvo : i.destino, (float) i.velocidade);
			return;
		}
		if (mob instanceof Piglin && mob instanceof PathfinderMob pm && PopulacaoDoNether.cidadeEm(mob.getX(), mob.getZ(),
				LugarDoNether.discosPerto(level, mob.getBlockX(), mob.getBlockZ())) != null) {
			// dentro da cidade e sem abrigo a 16 (a praça aberta: a 3ª rodada do pânico, 03/12/2026, 6 piglins parados no meio dela): anda 16
			// blocos para outro lado e busca de novo (a busca seguinte é em volta de onde ele estiver)
			Vec3 outro = i.destino == null || NoiteDoNether.pertoDoLugar(mob, i.destino) || mob.getNavigation().isDone()
					? DefaultRandomPos.getPos(pm, ABRIGO_RAIO, 7) : null;
			if (outro != null) {
				andar(m, mob, i, BlockPos.containing(outro), (float) i.velocidade);
			}
			return;
		}
		if (mob instanceof Piglin || mob instanceof Hoglin) {
			Povoado p = povoadoMaisPerto(level, mob, mob instanceof Piglin ? Double.MAX_VALUE : POVOADO_DO_HOGLIN);
			if (p != null && p.distancia(mob.getX(), mob.getZ()) > 8.0) {
				// em direção ao centro, aos pedaços de 16 (o caminho de 256 nós)
				Vec3 rumo = new Vec3(p.x() + 0.5 - mob.getX(), 0.0, p.z() + 0.5 - mob.getZ()).normalize().scale(ABRIGO_RAIO);
				int x = Mth.floor(mob.getX() + rumo.x);
				int z = Mth.floor(mob.getZ() + rumo.z);
				if (level.isPositionEntityTicking(new BlockPos(x, mob.getBlockY(), z))) {
					int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
					andar(m, mob, i, new BlockPos(x, y, z), (float) i.velocidade);
				}
			}
		}
	}

	/** Foge do pesadelo mais perto (o que o feriu, ou o que está a até 24). Devolve se fugiu. */
	static boolean fugirDoPesadelo(ServerLevel level, DoMundo m, Mob mob, Info i) {
		if (!(mob instanceof PathfinderMob pm)) {
			return false;
		}
		Entity pesadelo = null;
		if (i.longeDe != null) {
			pesadelo = level.getEntity(i.longeDe);
			if (pesadelo == null || !pesadelo.isAlive() || pesadelo.distanceToSqr(mob) > LONGE_DO_PESADELO * LONGE_DO_PESADELO) {
				i.longeDe = null;
				pesadelo = null;
			}
		}
		if (pesadelo == null) {
			List<Mob> perto = level.getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(LONGE_DO_PESADELO), RegrasDoNether::pesadelo);
			double melhor = Double.MAX_VALUE;
			for (Mob p : perto) {
				double d = p.distanceToSqr(mob);
				if (d < melhor) {
					melhor = d;
					pesadelo = p;
				}
			}
		}
		if (pesadelo == null) {
			return false;
		}
		Vec3 longe = DefaultRandomPos.getPosAway(pm, FUGA_DO_PESADELO, 7, pesadelo.position());
		if (longe != null) {
			andar(m, mob, i, BlockPos.containing(longe), (float) i.velocidade);
			return true;
		}
		return false;
	}

	/** A pista mais perto deste mob (o mesmo tipo, esta noite, fora dos recusados dele), a até {@code ate} no plano, ou null. */
	@Nullable
	static Pista pistaMaisPerto(DoMundo m, Mob mob, Info i, long noite, double ate) {
		Pista melhor = null;
		double d = ate * ate;
		for (Pista p : m.pistas) {
			if (p.noite() != noite || p.tipo() != mob.getType() || AbrigoDoNether.recusado(i.recusados, p.pes())) {
				continue;
			}
			double dx = p.pes().getX() + 0.5 - mob.getX();
			double dz = p.pes().getZ() + 0.5 - mob.getZ();
			double dd = dx * dx + dz * dz;
			if (dd < d) {
				d = dd;
				melhor = p;
			}
		}
		return melhor;
	}

	@Nullable
	static Povoado povoadoMaisPerto(ServerLevel level, Mob mob, double ate) {
		Povoado melhor = null;
		double d = ate;
		for (Povoado p : LugarDoNether.discosPerto(level, mob.getBlockX(), mob.getBlockZ())) {
			if (p.tipo() == com.devilsden.ruinas.povoado.Povoados.Tipo.RUINA) {
				continue;
			}
			double dp = Math.max(0.0, p.distancia(mob.getX(), mob.getZ()) - p.raio());
			if (dp < d) {
				d = dp;
				melhor = p;
			}
		}
		return melhor;
	}

	/** O céu aberto mais perto, a até 16 blocos e a até 6 de altura (a saída), ou null. */
	@Nullable
	static BlockPos ceuAbertoPerto(ServerLevel level, Mob mob) {
		RandomSource r = mob.getRandom();
		BlockPos melhor = null;
		double d = Double.MAX_VALUE;
		for (int k = 0; k < 8; k++) {
			int x = mob.getBlockX() + r.nextInt(2 * SAIDA_RAIO + 1) - SAIDA_RAIO;
			int z = mob.getBlockZ() + r.nextInt(2 * SAIDA_RAIO + 1) - SAIDA_RAIO;
			BlockPos p = new BlockPos(x, mob.getBlockY(), z);
			if (!level.isPositionEntityTicking(p)) {
				continue;
			}
			int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
			if (Math.abs(y - mob.getY()) > 6) {
				continue;
			}
			double dd = mob.distanceToSqr(x + 0.5, y, z + 0.5);
			if (dd < d) {
				d = dd;
				melhor = new BlockPos(x, y, z);
			}
		}
		return melhor;
	}

	/**
	 * Anda até o destino: o {@code WALK_TARGET} do piglin e do hoglin (reposto se sumiu ou mudou), o {@code destino} da meta do wither. Um
	 * destino NOVO gasta 1 dos {@link ParametrosDoNether#CAMINHOS_POR_TIQUE}; repor o mesmo, não.
	 */
	static void andar(DoMundo m, Mob mob, Info i, BlockPos destino, double velocidade) {
		boolean novo = !destino.equals(i.destino);
		if (novo) {
			if (m.caminhos <= 0) {
				return;
			}
			m.caminhos--;
			i.destino = destino;
		}
		i.velocidadeAgora = velocidade;
		if (!temCerebro(mob)) {
			return;
		}
		Brain<?> b = mob.getBrain();
		Optional<WalkTarget> agora = b.getMemoryInternal(MemoryModuleType.WALK_TARGET);
		if (agora != null && agora.isPresent() && agora.get().getTarget().currentBlockPosition().equals(destino)
				&& Math.abs(agora.get().getSpeedModifier() - velocidade) < 1e-3) {
			return;
		}
		b.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(destino, (float) velocidade, 0));
	}

	// ---------------------------------------------------------------- a busca

	static void pedirBusca(ServerLevel level, DoMundo m, Mob mob, Info i) {
		if (mob instanceof Ghast) {
			return;
		}
		i.emBusca = true;
		i.buscandoDesde = level.getGameTime();
		m.fila.add(new Busca(mob, i, LugarDoNether.discosPerto(level, mob.getBlockX(), mob.getBlockZ())));
	}

	/**
	 * As colunas do tique, até o orçamento de células, uma busca por vez. A revisão da busca (03/12/2026): o plano da busca é a coluna do
	 * mob, as colunas em volta das pistas mais perto e a GRADE de passo 5 numa fase sorteada, do perto para o longe (o
	 * {@link AbrigoDoNether#grade}); antes, 12 colunas sorteadas no disco.
	 */
	static void buscar(ServerLevel level, DoMundo m, long t) {
		int[] celulas = {0};
		RandomSource r = level.random;
		long noite = NoiteDoNether.numero(NoiteDoNether.relogioDe(level));
		m.conferencias = CONFERENCIAS_POR_TIQUE;
		while (celulas[0] < ABRIGO_CELULAS_POR_TIQUE && !m.fila.isEmpty()) {
			Busca b = m.fila.peek();
			if (b.geracao != b.info.geracao) {
				// a busca velha (o golpe do pesadelo, a recusa, a saída): a nova é de outra geração e é ela que segura o emBusca
				m.fila.poll();
				continue;
			}
			if (b.mob.isRemoved() || !b.mob.isAlive() || (b.info.estado != Estado.BUSCANDO && b.info.estado != Estado.SEM_ABRIGO)) {
				m.fila.poll();
				b.info.emBusca = false;
				continue;
			}
			if (b.pronta) {
				// as colunas acabaram num tique sem conferência de caminho: conclui agora (ou espera o próximo tique)
				int fim = concluir(level, m, b, t, noite, !acabouOPlano(b));
				if (fim == ESPERA) {
					return;
				}
				if (fim == CONCLUIU) {
					m.fila.poll();
				} else {
					b.pronta = false;
				}
				continue;
			}
			if (b.plano == null) {
				// o plano, na hora da 1ª coluna (a busca pode ter esperado na fila: o mob andou)
				b.plano = plano(m, b.mob, b.info, noite, r.nextInt(ABRIGO_PASSO), r.nextInt(ABRIGO_PASSO), b.pistasOlhadas);
				b.fimDasPistas = b.plano[0];
			}
			int k = 1 + 2 * b.colunas;
			int x = b.plano[k];
			int z = b.plano[k + 1];
			int antes = celulas[0];
			Candidato c = AbrigoDoNether.melhorDaColuna(level, b.mob, x, z, b.discos, b.info.recusados, celulas);
			m.colunasLidas++;
			b.colunas++;
			if (celulas[0] == antes) {
				celulas[0]++;
			}
			if (c != null) {
				guardar(b.melhores, c);
			}
			boolean acabou = acabouOPlano(b);
			boolean pelaPista = b.colunas == b.fimDasPistas && b.colunas > 1 && !b.melhores.isEmpty();
			if (acabou || pelaPista) {
				b.pronta = true;
				if (pelaPista) {
					m.pelaPista++;
				}
				int fim = concluir(level, m, b, t, noite, !acabou);
				if (fim == ESPERA) {
					return;
				}
				if (fim == CONCLUIU) {
					m.fila.poll();
				} else {
					// as candidatas das pistas não tinham caminho: a grade segue
					b.pronta = false;
					m.pelaPista--;
				}
			}
		}
	}

	/**
	 * O plano de uma busca: {n, x0, z0, x1, z1, ...}, com n = as colunas até o fim das pistas (a própria e as em volta das pistas). A própria
	 * coluna primeiro (o mob que já está debaixo de um teto fica); depois as {@link ParametrosDoNether#PISTAS_POR_BUSCA} pistas mais perto
	 * (o mesmo tipo, esta noite, a até {@link ParametrosDoNether#ABRIGO_RAIO}, a 4 ou mais uma da outra); depois a grade.
	 */
	static int[] plano(DoMundo m, Mob mob, Info i, long noite, int fx, int fz, List<BlockPos> olhadas) {
		int bx = mob.getBlockX();
		int bz = mob.getBlockZ();
		List<Pista> perto = new ArrayList<>();
		double r2 = (double) ABRIGO_RAIO * ABRIGO_RAIO;
		for (Pista p : m.pistas) {
			if (p.noite() != noite || p.tipo() != mob.getType() || AbrigoDoNether.recusado(i.recusados, p.pes())) {
				continue;
			}
			double dx = p.pes().getX() - bx;
			double dz = p.pes().getZ() - bz;
			if (dx * dx + dz * dz <= r2) {
				perto.add(p);
			}
		}
		perto.sort(java.util.Comparator.comparingDouble(p -> {
			double dx = p.pes().getX() - bx;
			double dz = p.pes().getZ() - bz;
			return dx * dx + dz * dz;
		}));
		List<int[]> escolhidas = new ArrayList<>();
		for (Pista p : perto) {
			if (escolhidas.size() >= PISTAS_POR_BUSCA) {
				break;
			}
			boolean junto = false;
			for (int[] e : escolhidas) {
				int dx = e[0] - p.pes().getX();
				int dz = e[1] - p.pes().getZ();
				junto |= dx * dx + dz * dz < 16;
			}
			if (!junto) {
				escolhidas.add(new int[] {p.pes().getX(), p.pes().getZ()});
				olhadas.add(p.pes());
			}
		}
		int[] grade = AbrigoDoNether.grade(bx, bz, fx, fz);
		int[] plano = new int[1 + 2 + 2 * escolhidas.size() * AbrigoDoNether.EM_VOLTA_DA_PISTA.length + grade.length];
		int n = 1;
		plano[n++] = bx;
		plano[n++] = bz;
		for (int[] e : escolhidas) {
			for (int[] o : AbrigoDoNether.EM_VOLTA_DA_PISTA) {
				plano[n++] = e[0] + o[0];
				plano[n++] = e[1] + o[1];
			}
		}
		plano[0] = (n - 1) / 2;
		System.arraycopy(grade, 0, plano, n, grade.length);
		return plano;
	}

	/** Guarda a candidata entre as melhores (a nota menor primeiro; no máximo {@link ParametrosDoNether#CANDIDATAS_POR_BUSCA}). */
	static void guardar(List<Candidato> melhores, Candidato c) {
		int k = 0;
		while (k < melhores.size() && melhores.get(k).nota() <= c.nota()) {
			k++;
		}
		if (k < CANDIDATAS_POR_BUSCA) {
			melhores.add(k, c);
			while (melhores.size() > CANDIDATAS_POR_BUSCA) {
				melhores.remove(melhores.size() - 1);
			}
		}
	}

	/**
	 * A busca acabou. A revisão da busca (03/12/2026): a candidata só vale com o CAMINHO que chega (o {@code createPath} do próprio mob e o
	 * {@code canReach}; a 9ª rodada do pânico: com a busca nova, os SEM_ABRIGO caíram e os FUGINDO que não chegavam subiram: o lugar achado
	 * do outro lado da parede, no andar sem escada). Cada caminho conferido gasta 1 das {@link ParametrosDoNether#CONFERENCIAS_POR_TIQUE};
	 * sem orçamento no tique, devolve ESPERA e a busca espera na cabeça da fila (as candidatas já recusadas saem da lista). A que não chega vai
	 * aos recusados; a que chega vira PISTA para os vizinhos. Nenhuma chegou e o plano tem mais colunas (a parada pelas pistas): SEGUE.
	 */
	static final int CONCLUIU = 0;
	static final int ESPERA = 1;
	static final int SEGUE = 2;

	static boolean acabouOPlano(Busca b) {
		return b.plano != null && 1 + 2 * b.colunas >= b.plano.length;
	}

	static int concluir(ServerLevel level, DoMundo m, Busca b, long t, long noite, boolean podeSeguir) {
		Info i = b.info;
		while (!b.melhores.isEmpty()) {
			Candidato c = b.melhores.get(0);
			if (NoiteDoNether.abrigoOcupadoPerto(level, c.pes(), ABRIGO_ENTRE, b.mob)) {
				b.melhores.remove(0);
				continue;
			}
			if (m.conferencias <= 0) {
				return ESPERA;
			}
			m.conferencias--;
			m.conferidos++;
			net.minecraft.world.level.pathfinder.Path caminho = b.mob.getNavigation().createPath(c.pes(), 0);
			b.melhores.remove(0);
			if (caminho == null || !caminho.canReach()) {
				m.semCaminho++;
				i.recusados.add(c.pes());
				continue;
			}
			i.emBusca = false;
			m.buscas++;
			m.pistas.addLast(new Pista(c.pes(), b.mob.getType(), noite));
			while (m.pistas.size() > PISTAS_GUARDADAS) {
				m.pistas.pollFirst();
			}
			i.abrigo = c.pes();
			i.ceuDoAbrigo = c.ceu();
			i.blocoDoAbrigo = c.bloco();
			i.estado = Estado.FUGINDO;
			i.desde = t;
			i.buscasSemLugar = 0;
			return CONCLUIU;
		}
		if (podeSeguir) {
			return SEGUE;
		}
		i.emBusca = false;
		m.buscas++;
		i.buscasSemLugar++;
		// as pistas olhadas não deram (cheias, longe do caminho): o sem abrigo não volta a andar para elas nesta noite
		i.recusados.addAll(b.pistasOlhadas);
		if (i.buscasSemLugar >= BUSCAS_ATE_SEM_ABRIGO) {
			i.estado = Estado.SEM_ABRIGO;
			i.proximaBusca = t + SEM_ABRIGO_REBUSCA;
		} else {
			i.estado = Estado.BUSCANDO;
			i.proximaBusca = t + SEGUNDO;
		}
		return CONCLUIU;
	}

	/**
	 * O piglin carregado do disco com a caça da noite (a revisão de 03/12/2026: descarregado à noite, de volta de dia, o Info se perdeu e a
	 * memória não): a memória e a tag saem. Se ainda for noite, o condutor as põe de novo ao entrar no pânico.
	 */
	static void esquecerACaca(Mob mob) {
		if (mob.getTags().contains(CACA_DA_NOITE) && NoiteDoNether.infoSeHouver(mob) == null) {
			mob.removeTag(CACA_DA_NOITE);
			if (mob instanceof Piglin p) {
				p.getBrain().eraseMemory(MemoryModuleType.HUNTED_RECENTLY);
			}
		}
	}

	/** Um marcado que saiu do mundo à noite (a revisão de 03/12/2026: o destino de cada um da coorte, pelo UUID). */
	public record Removido(java.util.UUID uuid, String tipo, String motivo, String causa, double x, double y, double z, long tique,
			double distJogador) {
	}

	private static final ArrayDeque<Removido> REMOVIDOS = new ArrayDeque<>();
	private static final Map<Mob, String> CAUSAS = new WeakHashMap<>();

	/** A morte de um marcado (o AFTER_DEATH): a causa espera o ENTITY_UNLOAD. */
	static void morreu(Mob mob, net.minecraft.world.damagesource.DamageSource fonte) {
		Entity quem = fonte.getEntity();
		CAUSAS.put(mob, fonte.getMsgId() + (quem == null ? "" : "/" + net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(
				quem.getType()).getPath()));
	}

	/** O ENTITY_UNLOAD de um marcado: à noite (a janela), o destino vai para a lista (no máximo 512). */
	static void saiu(ServerLevel level, Mob mob) {
		if (!RegrasDoNether.marcado(mob) || !NoiteDoNether.noite(NoiteDoNether.relogioDe(level))) {
			return;
		}
		Entity.RemovalReason r = mob.getRemovalReason();
		Player j = level.getNearestPlayer(mob, -1.0);
		String causa = CAUSAS.remove(mob);
		REMOVIDOS.addLast(new Removido(mob.getUUID(), net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getPath(),
				r == null ? "?" : r.name(), causa == null ? "" : causa, mob.getX(), mob.getY(), mob.getZ(), level.getGameTime(),
				j == null ? -1.0 : Math.sqrt(j.distanceToSqr(mob))));
		while (REMOVIDOS.size() > 512) {
			REMOVIDOS.pollFirst();
		}
	}

	/** Os removidos à noite desde o começo do servidor (a cópia; o {@code /dd nether noite estado}). */
	public static List<Removido> removidos() {
		return new ArrayList<>(REMOVIDOS);
	}

	/** Os da fila agora (o {@code /dd nether noite estado}). */
	public static int naFila(ServerLevel level) {
		DoMundo m = MUNDOS.get(level);
		return m == null ? 0 : m.fila.size();
	}

	/** Uma caixa do tamanho da busca (o {@code /dd}). */
	static AABB caixa(Mob mob) {
		return mob.getBoundingBox().inflate(ABRIGO_RAIO);
	}
}
