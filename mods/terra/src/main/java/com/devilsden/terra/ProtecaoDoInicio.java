package com.devilsden.terra;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * OS 100 BLOCOS SEM INIMIGO, "SÓ AO CRIAR O MUNDO" (o Topo do Nether, etapa 2, 02/12/2026; o pedido do dono, "O início"; a especificação,
 * seção 5.1, e a decisão 3). Um {@code SavedData} ({@value #NOME}) no overworld com a bolha {@code ativa} e o tique {@code ateODia}:
 * <ul>
 * <li>{@link #marcar}: o {@code NascerPelaDificuldadeMixin} chama no mundo NOVO (o {@code setInitialSpawn} só roda nele), e só no tipo do
 * ermo; um save existente nunca passa por ali;</li>
 * <li>{@link #bloqueia}: com a bolha ativa, nenhum mob do Nether nasce a menos de {@value #RAIO_DO_INICIO} blocos (no plano) do ponto de
 * nascer do mundo ({@code getSharedSpawnPos}: com o spawnRadius 0, o lugar exato do 1º nascer). A decisão 3: a bolha vale SÓ para os
 * mobs do Nether; os pesadelos da 1ª noite seguem as regras deles (o ensino N1 assusta e não mata);</li>
 * <li>{@link #iniciar}: a vigia, uma vez por segundo, desliga a bolha de vez quando o primeiro jogador (fora o espectador) passa de 100
 * blocos do ponto, ou no primeiro amanhecer (o tique {@code ateODia}: o começo do dia seguinte ao da criação), o que vier antes. Daí em
 * diante, renascer não protege mais.</li>
 * </ul>
 * Na criação o mundo já está limpo de inimigos (o jogo não gera monstro no worldgen, os biomas não têm lista e as criaturas da noite não se
 * salvam no disco): não é preciso varrer nada. O mob que nasce fora dos 100 e anda para dentro: o DiretorDoNether (as Ruínas) nasce a 116
 * ou mais durante a bolha ({@link #bloqueia(Level, double, double, double)}) e tira do mundo o marcado que entra nela fora da vista de todos
 * (o desvio medido em 02/12/2026: 1 ghast e 1 piglin no 1º minuto, sem isso).
 */
public final class ProtecaoDoInicio extends SavedData {
	public static final String NOME = "devilsden_inicio";
	/** O raio da bolha (o dono: "nenhum inimigo a menos de 100 blocos do ponto de nascer"). */
	public static final double RAIO_DO_INICIO = 100.0;
	/** Um dia do jogo, em tiques (o amanhecer seguinte ao da criação: o próximo múltiplo disto). */
	public static final long DIA = 24000L;

	public boolean ativa;
	/** A bolha acaba quando o dayTime chega aqui (o primeiro amanhecer). */
	public long ateODia = Long.MAX_VALUE;

	public ProtecaoDoInicio() {
	}

	static ProtecaoDoInicio carregar(CompoundTag tag) {
		ProtecaoDoInicio p = new ProtecaoDoInicio();
		p.ativa = tag.getBoolean("ativa");
		p.ateODia = tag.contains("ate_o_dia") ? tag.getLong("ate_o_dia") : Long.MAX_VALUE;
		return p;
	}

	@Override
	public CompoundTag save(CompoundTag tag) {
		tag.putBoolean("ativa", this.ativa);
		tag.putLong("ate_o_dia", this.ateODia);
		return tag;
	}

	/** O estado do mundo (no overworld do servidor). */
	public static ProtecaoDoInicio de(ServerLevel level) {
		return level.getServer().overworld().getDataStorage().computeIfAbsent(ProtecaoDoInicio::carregar, ProtecaoDoInicio::new, NOME);
	}

	/** O mundo novo (o {@code NascerPelaDificuldadeMixin}): liga a bolha, só no tipo do ermo. */
	public static void marcar(ServerLevel level) {
		if (!DevilsDenTerra.ehTipoDoErmo(level)) {
			return;
		}
		ProtecaoDoInicio p = de(level);
		p.ativa = true;
		p.ateODia = proximoAmanhecer(level.getDayTime());
		p.setDirty();
		DevilsDenTerra.LOGGER.info("[inicio] a bolha de {} blocos ligada (até o tique {} ou o 1º jogador sair dela)", (int) RAIO_DO_INICIO, p.ateODia);
	}

	/** A bolha recusa um mob do Nether nesta posição? (fora do tipo do ermo, nunca) */
	public static boolean bloqueia(Level level, BlockPos pos) {
		return bloqueia(level, pos.getX() + 0.5, pos.getZ() + 0.5);
	}

	public static boolean bloqueia(Level level, double x, double z) {
		return bloqueia(level, x, z, 0.0);
	}

	/** A bolha com a folga além dos 100 (o diretor nasce longe da borda: o mob anda). */
	public static boolean bloqueia(Level level, double x, double z, double folga) {
		if (!(level instanceof ServerLevel sl) || !DevilsDenTerra.ehTipoDoErmo(level) || level.dimension() != Level.OVERWORLD) {
			return false;
		}
		ProtecaoDoInicio p = de(sl);
		BlockPos ponto = sl.getSharedSpawnPos();
		return dentro(p.ativa, x - (ponto.getX() + 0.5), z - (ponto.getZ() + 0.5), folga);
	}

	/** A conta pura: com a bolha ativa, (dx, dz) do ponto está a menos de 100 blocos? */
	public static boolean dentro(boolean ativa, double dx, double dz) {
		return dentro(ativa, dx, dz, 0.0);
	}

	/** A conta pura com a folga: a menos de 100 + folga. */
	public static boolean dentro(boolean ativa, double dx, double dz, double folga) {
		double r = RAIO_DO_INICIO + folga;
		return ativa && dx * dx + dz * dz < r * r;
	}

	/** O primeiro amanhecer depois de {@code dayTime}: o começo do dia seguinte (o próximo múltiplo de 24.000). */
	public static long proximoAmanhecer(long dayTime) {
		return (Math.floorDiv(dayTime, DIA) + 1) * DIA;
	}

	/**
	 * A conta pura da vigia: a bolha ativa desliga? Quando algum jogador está a ≥ 100 blocos (no plano; {@code distancias2}, as distâncias
	 * ao quadrado dos jogadores fora o espectador) ou quando o dayTime chegou ao amanhecer.
	 */
	public static boolean desliga(boolean ativa, double[] distancias2, long dayTime, long ateODia) {
		if (!ativa) {
			return false;
		}
		if (dayTime >= ateODia) {
			return true;
		}
		for (double d2 : distancias2) {
			if (d2 >= RAIO_DO_INICIO * RAIO_DO_INICIO) {
				return true;
			}
		}
		return false;
	}

	/** A vigia (no {@code onInitialize} do Terra): uma vez por segundo, no overworld do tipo do ermo. */
	public static void iniciar() {
		ServerTickEvents.END_WORLD_TICK.register(level -> {
			if (level.dimension() != Level.OVERWORLD || level.getGameTime() % 20 != 7 || !DevilsDenTerra.ehTipoDoErmo(level)) {
				return;
			}
			ProtecaoDoInicio p = de(level);
			if (!p.ativa) {
				return;
			}
			BlockPos ponto = level.getSharedSpawnPos();
			double[] d2 = level.players().stream().filter(j -> !j.isSpectator()).mapToDouble(j -> quadrado(j, ponto)).toArray();
			if (desliga(p.ativa, d2, level.getDayTime(), p.ateODia)) {
				p.ativa = false;
				p.setDirty();
				DevilsDenTerra.LOGGER.info("[inicio] a bolha desligada no tique {} ({})", level.getDayTime(),
						level.getDayTime() >= p.ateODia ? "o 1º amanhecer" : "um jogador saiu dos 100 blocos");
			}
		});
	}

	private static double quadrado(ServerPlayer j, BlockPos ponto) {
		double dx = j.getX() - (ponto.getX() + 0.5);
		double dz = j.getZ() - (ponto.getZ() + 0.5);
		return dx * dx + dz * dz;
	}
}
