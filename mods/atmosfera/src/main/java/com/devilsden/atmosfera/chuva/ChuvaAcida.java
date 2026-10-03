package com.devilsden.atmosfera.chuva;

import java.util.HashSet;
import java.util.Set;

import com.devilsden.atmosfera.DevilsDenAtmosfera;
import com.devilsden.atmosfera.TagsAtmosfera;
import com.devilsden.terra.DevilsDenTerra;
import com.devilsden.terra.fluido.FluidosTerra;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A chuva ácida (pedido do dono, 03/10/2026): só chove na Floresta Morta e no Leito Seco (a tag
 * devilsden_atmosfera:chuva_acida liga a chuva nelas, BiomasAtmosfera), e essa chuva:
 * - fere quem estiver nela, jogador ou mob passivo: DANO a cada INTERVALO ticks (um dano próprio,
 *   "chuva ácida"); debaixo de teto, nada;
 * - destrói plantação exposta e contamina a água comum (potável): ChuvaNoChaoMixin, no mesmo
 *   ritmo em que a chuva do jogo enche caldeirões (uma coluna por chunk a cada ~16 ticks).
 * ⚑ O dano e o ritmo são proposta do agente, para o dono ajustar.
 */
public final class ChuvaAcida {
	public static final ResourceKey<DamageType> DANO_DA_CHUVA = ResourceKey.create(Registries.DAMAGE_TYPE, DevilsDenAtmosfera.id("chuva_acida"));
	/** Meio coração a cada 2 s na chuva. */
	static final float DANO = 1.0F;
	static final int INTERVALO = 40;
	/** Mobs passivos feridos até esta distância de algum jogador (onde o mundo está rodando). */
	static final double ALCANCE_DOS_MOBS = 64;

	private ChuvaAcida() {
	}

	public static void iniciar() {
		ServerTickEvents.END_WORLD_TICK.register(ChuvaAcida::tick);
	}

	static void tick(ServerLevel level) {
		if (level.getGameTime() % INTERVALO != 0 || !level.isRaining() || level.dimension() != Level.OVERWORLD
				|| !DevilsDenTerra.ehMundoDevilsDen(level)) {
			return;
		}
		Set<LivingEntity> atingidos = new HashSet<>();
		for (ServerPlayer jogador : level.players()) {
			if (naChuva(level, jogador)) {
				atingidos.add(jogador);
			}
			// mob passivo: qualquer mob que não é inimigo (animais, aldeões); suporte de armadura não conta
			atingidos.addAll(level.getEntitiesOfClass(Mob.class, jogador.getBoundingBox().inflate(ALCANCE_DOS_MOBS),
					mob -> !(mob instanceof Enemy) && naChuva(level, mob)));
		}
		for (LivingEntity vivo : atingidos) {
			vivo.hurt(level.damageSources().source(DANO_DA_CHUVA), DANO);
		}
	}

	static boolean naChuva(ServerLevel level, LivingEntity vivo) {
		BlockPos cabeca = BlockPos.containing(vivo.getEyePosition());
		return level.isRainingAt(cabeca) && level.getBiome(cabeca).is(TagsAtmosfera.CHUVA_ACIDA);
	}

	/**
	 * Uma gota no chão (chamado pelo ChuvaNoChaoMixin, só com chuva, numa coluna sorteada): 'pos' é
	 * o bloco mais alto da coluna que segura a chuva (a terra arada, a água).
	 */
	public static void noChao(ServerLevel level, BlockState estado, BlockPos pos) {
		if (!level.getBiome(pos).is(TagsAtmosfera.CHUVA_ACIDA) || !DevilsDenTerra.ehMundoDevilsDen(level)) {
			return;
		}
		// A água comum parada vira água contaminada.
		if (estado.is(Blocks.WATER) && estado.getFluidState().isSource()) {
			level.setBlockAndUpdate(pos, FluidosTerra.BLOCO_AGUA_CONTAMINADA.defaultBlockState());
			return;
		}
		// A plantação em cima morre (sem drop), com um chiado de ácido.
		BlockPos acima = pos.above();
		if (level.getBlockState(acima).is(BlockTags.CROPS)) {
			level.destroyBlock(acima, false);
			level.levelEvent(1501, acima, 0);
		}
	}
}
