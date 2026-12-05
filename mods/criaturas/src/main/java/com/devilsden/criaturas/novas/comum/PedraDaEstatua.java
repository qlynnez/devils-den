package com.devilsden.criaturas.novas.comum;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;

/**
 * A ESTÁTUA DE PEDRA (a gárgula na PEDRA e o anjo DORMENTE; 04/12/2026; a especificação 08, quadro, item 4, e seções 3.2 e 4.2, com as
 * correções B4 e B5 da crítica). Imune a tudo, menos ao que passa pela invulnerabilidade ({@link DamageTypeTags#BYPASSES_INVULNERABILITY}: o
 * {@code /kill}, o vazio) e ao jogador criativo; o golpe do jogador só faz o som e as partículas de pedra.
 */
public final class PedraDaEstatua {
	private PedraDaEstatua() {
	}

	/** A pedra é imune a esta fonte? */
	public static boolean imune(DamageSource fonte) {
		if (fonte.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return false;
		}
		return !(fonte.getEntity() instanceof Player p && p.isCreative());
	}

	/** O golpe do jogador na pedra imune: o som (o provisório) e as partículas do bloco de pedra, no servidor. */
	public static void faisca(LivingEntity estatua, DamageSource fonte, SoundEvent som) {
		if (!(estatua.level() instanceof ServerLevel sl) || !(fonte.getEntity() instanceof Player)) {
			return;
		}
		sl.playSound(null, estatua.getX(), estatua.getY(), estatua.getZ(), som, SoundSource.HOSTILE, 1.0F, 0.9F + sl.random.nextFloat() * 0.2F);
		sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()), estatua.getX(),
				estatua.getY() + estatua.getBbHeight() * 0.6, estatua.getZ(), 8, 0.2, 0.3, 0.2, 0.05);
	}
}
