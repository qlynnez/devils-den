package com.devilsden.ruinas.nether;

import static com.devilsden.ruinas.nether.ParametrosDoNether.*;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.ruinas.DevilsDenRuinas;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.nether.PopulacaoDoNether.Bioma;
import com.devilsden.ruinas.nether.PopulacaoDoNether.Biomas;
import com.devilsden.ruinas.nether.PopulacaoDoNether.Mob;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.terra.ProtecaoDoInicio;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/**
 * O LUGAR DE UM MOB DO NETHER (o Topo do Nether, etapa 2, 02/12/2026; a especificação, seção 4.2). Uma coluna por tentativa, ao acaso no
 * anel de 24 a 128 blocos do jogador; a zona pelo tipo (a conta pura do {@link PopulacaoDoNether}); SÓ em chunk que tica (o
 * {@code isPositionEntityTicking} antes de ler qualquer bloco, a regra da noite); a altura pelo tipo:
 * <ul>
 * <li><b>o piglin</b>, dentro de um disco de cidade: do heightmap {@code MOTION_BLOCKING_NO_LEAVES} até 48 abaixo, todos os lugares válidos
 * (o {@code NaturalSpawner.isSpawnPositionOk} ON_GROUND e a caixa livre), um deles por igual: o telhado, um andar ou a rua; nunca em cima
 * do {@code nether_wart_block} (a regra do {@code Piglin.checkPiglinSpawnRules});</li>
 * <li><b>o hoglin</b>, fora dos discos mais 16, no topo da coluna e a céu aberto;</li>
 * <li><b>o wither skeleton</b>, no vulcão ou nos arredores, no topo (o líquido fica fora pelo ON_GROUND);</li>
 * <li><b>o ghast</b>, no topo, com a caixa 4 x 4 livre;</li>
 * <li><b>o dragão deformado</b> (as criaturas novas, 04/12/2026; a especificação 08, 2.6): em {@link ParametrosDoNether#DRAGAO_NA_CIDADE}
 * das tentativas a coluna sai de dentro de um disco de cidade a até 128 (se houver), senão do anel; os pés a +24 a +40 do
 * {@code MOTION_BLOCKING}, com a caixa livre (no ar: sem a regra do chão). O tipo sai do registro pelo id
 * ({@code devilsden_criaturas:dragao_deformado}, o {@code getOptional}: o registro tem padrão e o {@code get} devolveria o porco); sem o
 * mod criaturas, o dragão fica desligado.</li>
 * </ul>
 * E sempre: fora da vista de todos (a cópia pequena do {@code LugarDeNascer.foraDaVistaDeTodos} das criaturas, que as Ruínas não
 * enxergam), a 24 ou mais de todo jogador e do ponto de nascer do mundo, e fora da bolha do início ({@link ProtecaoDoInicio#bloqueia}).
 */
public final class LugarDoNether {
	public static final ResourceKey<Biome> VULCAO = ResourceKey.create(Registries.BIOME, new ResourceLocation("devilsden_terra", "terras_vulcanicas"));
	public static final ResourceKey<Biome> DESERTO = ResourceKey.create(Registries.BIOME, new ResourceLocation("devilsden_terra", "deserto_queimado"));
	/** A altura em que o bioma se lê (o clima do ermo não varia com a altura que importa aqui). */
	static final int ALTURA_DO_BIOMA = 64;
	/** A vista: o cone da tela da noite (80 graus para cada lado do olhar) até 96 blocos (a {@code Visao} das criaturas). */
	static final double COS_DO_CONE = Math.cos(Math.toRadians(80.0));
	static final double VISTA_QUADRADA = 96.0 * 96.0;
	/** Com a bolha do início ativa, o nascer fica a tanto ALÉM dos 100 (o mob anda: o desvio medido em 02/12/2026). */
	static final double FOLGA_DA_BOLHA = 16.0;

	private LugarDoNether() {
	}

	/** O bioma do diretor em (x, z) ({@link #bioma}). */
	public static Biomas biomas(ServerLevel level) {
		return (x, z) -> classe(bioma(level, x, z));
	}

	/**
	 * O bioma em (x, z) SEM ESPERAR CHUNK (o conserto medido em 02/12/2026: o {@code level.getNoiseBiome} do jogo, no fio do servidor, pede o
	 * chunk com o {@code getChunk(..., BIOMES, false)}, e o chunk que está sendo gerado faz o servidor ESPERAR a geração chegar aos biomas: o
	 * diretor teve tiques de 250 a 810 ms logo depois de cada viagem nas rodadas). O chunk inteiro carregado ({@code getChunkNow}) dá o bioma
	 * dele; o resto sai da conta do clima da fonte dos biomas, a mesma que o gerador usa, sem tocar em chunk.
	 */
	public static Holder<Biome> bioma(ServerLevel level, int x, int z) {
		int qx = QuartPos.fromBlock(x);
		int qy = QuartPos.fromBlock(ALTURA_DO_BIOMA);
		int qz = QuartPos.fromBlock(z);
		net.minecraft.world.level.chunk.LevelChunk chunk = level.getChunkSource().getChunkNow(x >> 4, z >> 4);
		if (chunk != null) {
			return chunk.getNoiseBiome(qx, qy, qz);
		}
		return level.getChunkSource().getGenerator().getBiomeSource().getNoiseBiome(qx, qy, qz, level.getChunkSource().randomState().sampler());
	}

	public static Bioma classe(Holder<Biome> bioma) {
		if (bioma.is(VULCAO)) {
			return Bioma.VULCAO;
		}
		return bioma.is(DESERTO) ? Bioma.DESERTO : Bioma.OUTRO;
	}

	/** Os discos de cidade perto de (x, z): as vilas e as metrópoles das 9 células (cacheadas) e as ruínas das 9 células de ruína. */
	public static List<Povoado> discosPerto(ServerLevel level, int x, int z) {
		Povoados povoados = Rodovias.de(level).povoados();
		List<Povoado> discos = new ArrayList<>(povoados.nosPerto(x, z, 1));
		int cx = Math.floorDiv(x, Povoados.CELULA_RUINA);
		int cz = Math.floorDiv(z, Povoados.CELULA_RUINA);
		for (int i = -1; i <= 1; i++) {
			for (int j = -1; j <= 1; j++) {
				Povoado ruina = povoados.ruinaDaCelula(cx + i, cz + j);
				if (ruina != null) {
					discos.add(ruina);
				}
			}
		}
		return discos;
	}

	/** O id do dragão deformado (o tipo é do mod criaturas; as Ruínas não dependem dele). */
	public static final ResourceLocation ID_DO_DRAGAO = new ResourceLocation("devilsden_criaturas", "dragao_deformado");
	/** O tipo do dragão lido do registro (null: ainda não lido; vazio: sem o mod criaturas). */
	@Nullable
	private static volatile java.util.Optional<EntityType<?>> dragao;

	/**
	 * O tipo do jogo de cada mob; null se o tipo não existe (o dragão sem o mod criaturas: o {@code BuiltInRegistries.ENTITY_TYPE} tem o
	 * porco como padrão, e por isso a leitura é pelo {@code getOptional}; a correção A1 da crítica).
	 */
	@Nullable
	@SuppressWarnings("unchecked")
	public static EntityType<? extends net.minecraft.world.entity.Mob> tipo(Mob mob) {
		return switch (mob) {
			case PIGLIN -> EntityType.PIGLIN;
			case HOGLIN -> EntityType.HOGLIN;
			case WITHER -> EntityType.WITHER_SKELETON;
			case GHAST -> EntityType.GHAST;
			case DRAGAO -> (EntityType<? extends net.minecraft.world.entity.Mob>) tipoDoDragao();
		};
	}

	@Nullable
	static EntityType<?> tipoDoDragao() {
		java.util.Optional<EntityType<?>> d = dragao;
		if (d == null) {
			d = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getOptional(ID_DO_DRAGAO);
			dragao = d;
			if (d.isEmpty()) {
				log("o dragão deformado não está no registro (sem o mod criaturas?): o tipo DRAGAO fica desligado");
			}
		}
		return d.orElse(null);
	}

	/** Uma tentativa: os pés do mob, ou null se a coluna não serve. */
	@Nullable
	public static BlockPos achar(ServerLevel level, ServerPlayer jogador, Mob mob, List<Povoado> discos, Biomas biomas, RandomSource r) {
		double angulo = r.nextDouble() * Math.PI * 2.0;
		// por igual na área do anel
		double d = Math.sqrt(NASCER_PERTO * NASCER_PERTO + r.nextDouble() * (NASCER_LONGE * NASCER_LONGE - NASCER_PERTO * NASCER_PERTO));
		int x = Mth.floor(jogador.getX() + Math.cos(angulo) * d);
		int z = Mth.floor(jogador.getZ() + Math.sin(angulo) * d);
		if (mob == Mob.DRAGAO && r.nextDouble() < DRAGAO_NA_CIDADE) {
			// o céu sobre as cidades: a coluna dentro de um disco de cidade a até 128, se houver (e ainda no anel)
			Povoado cidade = cidadePerto(jogador.getX(), jogador.getZ(), discos, r);
			if (cidade != null) {
				double ac = r.nextDouble() * Math.PI * 2.0;
				double dc = Math.sqrt(r.nextDouble()) * cidade.raio();
				int cx = Mth.floor(cidade.x() + Math.cos(ac) * dc);
				int cz = Mth.floor(cidade.z() + Math.sin(ac) * dc);
				double ddx = cx + 0.5 - jogador.getX();
				double ddz = cz + 0.5 - jogador.getZ();
				double d2 = ddx * ddx + ddz * ddz;
				if (d2 >= (double) NASCER_PERTO * NASCER_PERTO && d2 <= (double) NASCER_LONGE * NASCER_LONGE) {
					x = cx;
					z = cz;
				}
			}
		}
		boolean naZona = switch (mob) {
			case PIGLIN -> PopulacaoDoNether.cidadeEm(x + 0.5, z + 0.5, discos) != null;
			case HOGLIN -> PopulacaoDoNether.zonaDoHoglin(x + 0.5, z + 0.5, discos);
			case WITHER -> PopulacaoDoNether.zonaDoWither(biomas, x, z);
			case GHAST, DRAGAO -> true;
		};
		if (!naZona || ProtecaoDoInicio.bloqueia(level, x + 0.5, z + 0.5, FOLGA_DA_BOLHA)) {
			return null;
		}
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, jogador.getBlockY(), z);
		if (!level.isPositionEntityTicking(p)) {
			return null;
		}
		EntityType<?> tipo = tipo(mob);
		if (tipo == null) {
			return null;
		}
		int topo = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
		BlockPos pes;
		if (mob == Mob.DRAGAO) {
			// no ar: a +24 a +40 do MOTION_BLOCKING (o telhado da torre conta), a caixa livre
			int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) + DRAGAO_ALTURA_MIN + r.nextInt(DRAGAO_ALTURA_MAX - DRAGAO_ALTURA_MIN + 1);
			if (y + tipo.getHeight() >= level.getMaxBuildHeight()) {
				return null;
			}
			p.set(x, y, z);
			if (!level.noCollision(tipo.getAABB(x + 0.5, y, z + 0.5))) {
				return null;
			}
			pes = p.immutable();
		} else if (mob == Mob.PIGLIN) {
			List<BlockPos> lugares = new ArrayList<>();
			for (int y = topo; y >= Math.max(level.getMinBuildHeight() + 1, topo - DESCIDA_DO_PIGLIN); y--) {
				p.set(x, y, z);
				if (serve(level, p, tipo) && !level.getBlockState(p.below()).is(Blocks.NETHER_WART_BLOCK)) {
					lugares.add(p.immutable());
				}
			}
			if (lugares.isEmpty()) {
				return null;
			}
			pes = lugares.get(r.nextInt(lugares.size()));
		} else {
			p.set(x, topo, z);
			if (!serve(level, p, tipo) || (mob == Mob.HOGLIN && !level.canSeeSky(p))) {
				return null;
			}
			pes = p.immutable();
		}
		Vec3 centro = Vec3.atBottomCenterOf(pes);
		if (level.getSharedSpawnPos().closerToCenterThan(centro, LONGE_DO_PONTO_DE_NASCER)) {
			return null;
		}
		net.minecraft.world.entity.player.Player maisPerto = level.getNearestPlayer(centro.x, centro.y, centro.z, -1.0, false);
		if (maisPerto == null || !PopulacaoDoNether.cabeNoDespawn(maisPerto.distanceToSqr(centro))) {
			return null;
		}
		return foraDaVistaDeTodos(level, centro, tipo.getHeight()) ? pes : null;
	}

	/** Um disco de cidade (o tipo com CHEIO) a até 128 do jogador, sorteado entre os que servem; null se nenhum. */
	@Nullable
	static Povoado cidadePerto(double px, double pz, List<Povoado> discos, RandomSource r) {
		List<Povoado> perto = new ArrayList<>();
		for (Povoado p : discos) {
			if (PopulacaoDoNether.cheio(p.tipo()) > 0 && p.distancia(px, pz) - p.raio() <= NASCER_LONGE) {
				perto.add(p);
			}
		}
		return perto.isEmpty() ? null : perto.get(r.nextInt(perto.size()));
	}

	/** O lugar segura o mob: a regra do jogo (ON_GROUND: o chão firme, o bloco vazio e seco, sem perigo) e a caixa do tipo livre. */
	static boolean serve(ServerLevel level, BlockPos p, EntityType<?> tipo) {
		if (p.getY() <= level.getMinBuildHeight() || p.getY() + tipo.getHeight() >= level.getMaxBuildHeight()) {
			return false;
		}
		return NaturalSpawner.isSpawnPositionOk(SpawnPlacements.Type.ON_GROUND, level, p, tipo)
				&& level.noCollision(tipo.getAABB(p.getX() + 0.5, p.getY(), p.getZ() + 0.5));
	}

	/** Fora da vista: a 24 ou mais de todo jogador e fora da tela de todos (o cone de 80 graus até 96 blocos, com a linha livre). */
	public static boolean foraDaVistaDeTodos(ServerLevel level, Vec3 pes, double altura) {
		double min = (double) NASCER_PERTO * NASCER_PERTO;
		for (ServerPlayer j : level.players()) {
			if (j.isSpectator()) {
				continue;
			}
			if (j.distanceToSqr(pes) < min || naTelaDe(level, j, pes.add(0.0, 0.5, 0.0)) || naTelaDe(level, j, pes.add(0.0, Math.max(1.0,
					altura * 0.85), 0.0))) {
				return false;
			}
		}
		return true;
	}

	static boolean naTelaDe(ServerLevel level, ServerPlayer j, Vec3 ponto) {
		Vec3 olho = j.getEyePosition();
		Vec3 ate = ponto.subtract(olho);
		double d2 = ate.lengthSqr();
		if (d2 > VISTA_QUADRADA) {
			return false;
		}
		double d = Math.sqrt(d2);
		if (d > 1.0E-6 && ate.dot(j.getViewVector(1.0F)) / d < COS_DO_CONE) {
			return false;
		}
		return level.clip(new ClipContext(olho, ponto, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, j)).getType() == HitResult.Type.MISS;
	}

	static void log(String texto) {
		DevilsDenRuinas.LOGGER.info("[nether] {}", texto);
	}
}
