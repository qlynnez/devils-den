package com.devilsden.criaturas.noite;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Ordem;
import com.devilsden.criaturas.entidade.Visao;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.terra.DevilsDenTerra;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/**
 * O DIRETOR DA NOITE, o esqueleto da V0 (o pedido da V0, 4.11; o plano da Alpha, 2.1 "O diretor da noite: nosso, não o nascer dos biomas"). A
 * V5 (a família V-d) o completa: o orçamento e a escalada, a pista dosada, a N1 encenada, os vultos, o {@code Medo}.
 * <p>
 * Roda no fim do tique de cada mundo (o molde da {@code ChuvaAcida}), SÓ no mundo Devils Den (o {@code DevilsDenTerra.ehMundoDevilsDen}) e
 * só no Overworld. Por tique:
 * <ol>
 * <li><b>a faixa:</b> fora de [12.600, 23.459] no relógio ({@link JanelaDaNoite}), ou com a regra {@link #REGRA} desligada, RECOLHE as
 * ativas na hora (por qualquer caminho: o {@code /time set day} no meio da caçada);</li>
 * <li><b>o fim da noite e o Pacífico:</b> de 23.000 a 23.459, ou no Pacífico, todas se ENTERRAM e nada nasce;</li>
 * <li><b>a cada segundo,</b> as ativas: a que saiu do mundo (o chunk descarregou) sai da lista, a viva passa o estado ao registro;</li>
 * <li><b>o nascer,</b> só nas caçadas (de 13.000 a 22.500) e com o {@code doMobSpawning}: UMA criatura por jogador, a 24 a 64 blocos dele,
 * fora da vista de todos, a ≥ 24 de todos, na luz de bloco 0, a ≥ 24 do ponto de nascer do mundo ({@code NaturalSpawner.java:212-216}),
 * SÓ em chunk que tica (o {@code isPositionEntityTicking}, antes de ler qualquer bloco: ler bloco de chunk não carregado o carrega no fio
 * principal). A busca é espalhada: um jogador por tique, até {@link #LUGARES_POR_TIQUE} lugares. A semente é a do registro da noite: a
 * mesma criatura volta se o jogador volta de noite.</li>
 * </ol>
 * O {@code SemMobsComunsMixin} e as listas vazias dos biomas ficam: só as nossas criaturas nascem.
 */
public final class DiretorDaNoite {
	/** A regra {@code /gamerule criaturasDaNoite}: ligada; os roteiros antigos que entram na noite a desligam. */
	public static final GameRules.Key<GameRules.BooleanValue> REGRA = GameRuleRegistry.register("criaturasDaNoite", GameRules.Category.SPAWNING,
			GameRuleFactory.createBooleanRule(true));

	static final long SAL_SEMENTE = 0xA1FA_0003L;

	public static final int DISTANCIA_MIN = 24;
	public static final int DISTANCIA_MAX = 64;
	/** Os lugares tentados por tique (a busca espalhada). */
	public static final int LUGARES_POR_TIQUE = 6;
	/** Perto da altura do jogador primeiro: de +8 a −8 (o metrô, o prédio, a caverna); depois o chão de cima. */
	static final int FAIXA_DA_ALTURA = 8;
	public static final double LONGE_DO_NASCER = 24.0;
	static final int ATUALIZA_A_CADA = 20;
	/** A caixa maior de todas as escalas (a escala até 1,10): o lugar tem de caber nela. */
	static final EntityDimensions CAIXA_MAIOR = EntityDimensions.scalable(0.99F, 1.375F);

	private DiretorDaNoite() {
	}

	public static void iniciar() {
		ServerTickEvents.END_WORLD_TICK.register(DiretorDaNoite::tique);
	}

	static void tique(ServerLevel level) {
		if (level.dimension() != Level.OVERWORLD || !DevilsDenTerra.ehMundoDevilsDen(level)) {
			return;
		}
		EstadoDaNoite estado = EstadoDaNoite.de(level);
		long dia = level.getDayTime();
		if (!JanelaDaNoite.podeHaver(dia) || !level.getGameRules().getBoolean(REGRA)) {
			recolherTodas(level, estado);
			return;
		}
		if (level.getDifficulty() == Difficulty.PEACEFUL || JanelaDaNoite.cavar(dia)) {
			ordenarTodas(level, estado, Ordem.ENTERRAR);
		}
		if (level.getGameTime() % ATUALIZA_A_CADA == 0) {
			estado.atualizar(level);
		}
		if (level.getDifficulty() == Difficulty.PEACEFUL || !JanelaDaNoite.cacadas(dia)
				|| !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
			return;
		}
		List<ServerPlayer> jogadores = new ArrayList<>();
		for (ServerPlayer j : level.players()) {
			if (!j.isSpectator() && j.isAlive()) {
				jogadores.add(j);
			}
		}
		if (jogadores.isEmpty()) {
			return;
		}
		ServerPlayer jogador = jogadores.get((int) Math.floorMod(level.getGameTime(), (long) jogadores.size()));
		if (!estado.temAtiva(jogador.getUUID())) {
			tentarNascer(level, estado, jogador, dia);
		}
	}

	/** Recolhe todas as ativas NA HORA (a ordem RECOLHER) e esquece a lista. */
	public static void recolherTodas(ServerLevel level, EstadoDaNoite estado) {
		if (estado.ativas().isEmpty()) {
			return;
		}
		int n = 0;
		for (UUID jogador : List.copyOf(estado.ativas().keySet())) {
			CriaturaDoVirus c = estado.ativa(level, jogador);
			if (c != null) {
				c.ordenar(Ordem.RECOLHER);
				n++;
			}
		}
		estado.soltarTodas();
		DevilsDenCriaturas.LOGGER.info("[noite] recolhidas {} criaturas (relógio {})", n, JanelaDaNoite.relogio(level.getDayTime()));
	}

	/** Dá a mesma ordem a todas as ativas. */
	public static void ordenarTodas(ServerLevel level, EstadoDaNoite estado, Ordem ordem) {
		for (Map.Entry<UUID, UUID> e : estado.ativas().entrySet()) {
			CriaturaDoVirus c = estado.ativa(level, e.getKey());
			if (c != null) {
				c.ordenar(ordem);
			}
		}
	}

	static void tentarNascer(ServerLevel level, EstadoDaNoite estado, ServerPlayer jogador, long dia) {
		RandomSource r = level.random;
		for (int i = 0; i < LUGARES_POR_TIQUE; i++) {
			double angulo = r.nextDouble() * Math.PI * 2.0;
			double d = DISTANCIA_MIN + r.nextDouble() * (DISTANCIA_MAX - DISTANCIA_MIN);
			int x = Mth.floor(jogador.getX() + Math.cos(angulo) * d);
			int z = Mth.floor(jogador.getZ() + Math.sin(angulo) * d);
			BlockPos lugar = acharLugar(level, jogador, x, Mth.floor(jogador.getY()), z);
			if (lugar != null) {
				nascer(level, estado, jogador, lugar, dia);
				return;
			}
		}
	}

	/** O lugar na coluna (x, z): perto da altura do jogador primeiro, depois o chão de cima; null se não serve. */
	@Nullable
	static BlockPos acharLugar(ServerLevel level, ServerPlayer jogador, int x, int y0, int z) {
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, y0, z);
		if (!level.isPositionEntityTicking(p)) {
			return null;
		}
		for (int dy = FAIXA_DA_ALTURA; dy >= -FAIXA_DA_ALTURA; dy--) {
			p.set(x, y0 + dy, z);
			if (serve(level, p)) {
				return fora(level, jogador, p) ? p.immutable() : null;
			}
		}
		int topo = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
		p.set(x, topo, z);
		return serve(level, p) && fora(level, jogador, p) ? p.immutable() : null;
	}

	/** O lugar segura a criatura: o chão firme embaixo, a caixa livre e seca, a luz de bloco 0. */
	static boolean serve(ServerLevel level, BlockPos p) {
		if (p.getY() <= level.getMinBuildHeight() || p.getY() >= level.getMaxBuildHeight() - 2) {
			return false;
		}
		BlockPos baixo = p.below();
		if (!level.getBlockState(baixo).isFaceSturdy(level, baixo, Direction.UP)) {
			return false;
		}
		AABB caixa = CAIXA_MAIOR.makeBoundingBox(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
		return level.getBrightness(LightLayer.BLOCK, p) == 0 && level.noCollision(caixa) && !level.containsAnyLiquid(caixa);
	}

	/** Fora da vista e longe: a ≥ 24 de todo jogador, a ≥ 24 do ponto de nascer do mundo e fora da vista de todos. */
	static boolean fora(ServerLevel level, ServerPlayer jogador, BlockPos p) {
		Vec3 pes = Vec3.atBottomCenterOf(p);
		if (level.getSharedSpawnPos().closerToCenterThan(pes, LONGE_DO_NASCER)) {
			return false;
		}
		double min = (double) DISTANCIA_MIN * DISTANCIA_MIN;
		for (ServerPlayer outro : level.players()) {
			if (outro.isSpectator()) {
				continue;
			}
			if (outro.distanceToSqr(pes) < min || Visao.viu(outro, pes.add(0.0, 0.6, 0.0)) || Visao.viu(outro, pes.add(0.0, 1.2, 0.0))) {
				return false;
			}
		}
		return true;
	}

	static void nascer(ServerLevel level, EstadoDaNoite estado, ServerPlayer jogador, BlockPos lugar, long dia) {
		CriaturaDoVirus c = CriaturaDoVirus.TIPO.create(level);
		if (c == null) {
			return;
		}
		long noite = JanelaDaNoite.noite(dia);
		EstadoDaNoite.Registro reg = estado.registroDaNoite(jogador.getUUID(), noite, () -> sementeNova(level, jogador.getUUID(), noite));
		double dx = jogador.getX() - (lugar.getX() + 0.5);
		double dz = jogador.getZ() - (lugar.getZ() + 0.5);
		float olhar = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
		c.moveTo(lugar.getX() + 0.5, lugar.getY(), lugar.getZ() + 0.5, olhar, 0.0F);
		c.setYHeadRot(olhar);
		c.setYBodyRot(olhar);
		// a semente ANTES do addFreshEntity: o cliente recebe a semente no 1º pacote e monta o corpo certo
		c.setSemente(reg.semente);
		c.recriar(reg.marcas, reg.volta);
		c.setDono(jogador.getUUID());
		c.setTarget(jogador);
		c.emergir();
		c.ordenar(Ordem.CACAR);
		if (!level.addFreshEntity(c)) {
			return;
		}
		estado.ativar(jogador.getUUID(), c.getUUID());
		DevilsDenCriaturas.LOGGER.info(String.format(Locale.ROOT,
				"[noite] criatura posta para %s a %.1f blocos em (%d, %d, %d): semente %d, noite %d, vez %d, relógio %d",
				jogador.getGameProfile().getName(), Math.sqrt(dx * dx + dz * dz), lugar.getX(), lugar.getY(), lugar.getZ(), reg.semente, noite,
				reg.vezes, JanelaDaNoite.relogio(dia)));
	}

	/** A semente nova da noite: a semente do mundo, o jogador e o número da noite (a V2 troca pela memória do jogador). */
	static long sementeNova(ServerLevel level, UUID jogador, long noite) {
		long j = Genomas.mistura(jogador.getMostSignificantBits() ^ Long.rotateLeft(jogador.getLeastSignificantBits(), 17));
		return Genomas.mistura(level.getSeed() ^ SAL_SEMENTE ^ j ^ Genomas.mistura(noite));
	}

	/** A entidade é uma criatura do diretor? (para o {@code /dd criatura contar}) */
	public static boolean doDiretor(Entity e) {
		return e instanceof CriaturaDoVirus c && c.dono() != null;
	}
}
