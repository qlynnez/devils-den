package com.devilsden.criaturas.noite;

import java.util.Locale;

import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SonsDosMateriais;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/**
 * OS SINAIS DO MUNDO (a V5, pacote 1, 20/11/2026; o pedido da V5, 4.6): o que o mundo tem soa perto de onde ela está (o sinal de verdade) ou
 * longe do jogador (o alarme falso, o mundo se assentando): a porta que range, os cacos do vidro, o metal de um veículo, o móvel de madeira que
 * cai. É o som do próprio jogo (o do bloco), não o da criatura: o som orgânico dela é da V6 ({@link SonsDoDiretor}). Lê só em chunk que tica.
 * <p>
 * O volume cobre a distância até o jogador (o alcance de um som é 16 × o volume), sempre baixo de perto: o sinal é um sussurro do mundo, não
 * um susto.
 */
final class SinaisDaNoite {
	/** Um toque: o nome (o registro), o som, o volume de base e o tom. */
	record Toque(String nome, SoundEvent som, float volume, float tomMin, float tomMax) {
	}

	static final Toque PORTA = new Toque("a porta que range", SoundEvents.WOODEN_DOOR_OPEN, 0.8F, 0.45F, 0.65F);
	static final Toque PORTA_DE_FERRO = new Toque("a porta de ferro que range", SoundEvents.IRON_DOOR_OPEN, 0.8F, 0.45F, 0.6F);
	static final Toque CACOS = new Toque("os cacos", SoundEvents.GLASS_BREAK, 0.35F, 0.6F, 0.9F);
	static final Toque METAL = new Toque("o metal", SoundEvents.ANVIL_LAND, 0.25F, 0.45F, 0.7F);
	static final Toque MOVEL = new Toque("o móvel que cai", SoundEvents.WOOD_BREAK, 0.7F, 0.5F, 0.7F);

	private SinaisDaNoite() {
	}

	/**
	 * Um sinal do mundo perto de {@code centro} (40 tentativas num cubo de 11 × 7 × 11). Devolve o que tocou, ou null (nada ali soa: o diretor
	 * pede o som longe da V6).
	 */
	@Nullable
	static String doMundo(ServerLevel level, ServerPlayer jogador, Vec3 centro, RandomSource r) {
		for (int i = 0; i < 40; i++) {
			BlockPos p = BlockPos.containing(centro.x + r.nextInt(11) - 5, centro.y + r.nextInt(7) - 3, centro.z + r.nextInt(11) - 5);
			if (!level.isPositionEntityTicking(p)) {
				continue;
			}
			BlockState s = level.getBlockState(p);
			if (s.isAir()) {
				continue;
			}
			Toque t = toque(s);
			if (t == null) {
				continue;
			}
			double dist = Math.sqrt(jogador.distanceToSqr(Vec3.atCenterOf(p)));
			float volume = (float) Math.max(t.volume(), t.volume() * (dist / 16.0 + 0.3));
			float tom = Mth.lerp(r.nextFloat(), t.tomMin(), t.tomMax());
			level.playSound(null, p, t.som(), SoundSource.BLOCKS, volume, tom);
			return String.format(Locale.ROOT, "%s em (%d, %d, %d), a %.0f blocos", t.nome(), p.getX(), p.getY(), p.getZ(), dist);
		}
		return null;
	}

	/**
	 * O toque de um bloco, pelo que ele é (a porta) ou pelo som dele (o vidro, o metal, a madeira); null se não soa. O vidro é o do jogo (a
	 * vidraça das Ruínas) e o nosso da S0 ({@code SonsDosMateriais.tipo(Material.VIDRO)}: os cacos de vidro, as garrafas, o balcão de vidro,
	 * o box, os espelhos; a revisão independente, 21/11/2026).
	 */
	@Nullable
	static Toque toque(BlockState s) {
		if (s.is(BlockTags.DOORS) || s.is(BlockTags.TRAPDOORS) || s.is(BlockTags.FENCE_GATES)) {
			return s.getSoundType() == SoundType.METAL ? PORTA_DE_FERRO : PORTA;
		}
		SoundType t = s.getSoundType();
		if (t == SoundType.GLASS || t == SonsDosMateriais.tipo(Material.VIDRO)) {
			return CACOS;
		}
		if (t == SoundType.METAL || t == SoundType.ANVIL || t == SoundType.CHAIN || t == SoundType.LANTERN || t == SoundType.COPPER
				|| t == SoundType.NETHERITE_BLOCK) {
			return METAL;
		}
		if (t == SoundType.WOOD || t == SoundType.BAMBOO_WOOD || t == SoundType.NETHER_WOOD || t == SoundType.CHERRY_WOOD
				|| t == SoundType.LADDER || t == SoundType.SCAFFOLDING) {
			return MOVEL;
		}
		return null;
	}

	/** Um ponto ao acaso a {@code perto} a {@code longe} blocos do jogador, perto da altura dele. */
	static Vec3 longeDo(ServerPlayer jogador, RandomSource r, double perto, double longe) {
		double a = r.nextDouble() * Math.PI * 2.0;
		double d = perto + r.nextDouble() * (longe - perto);
		return new Vec3(jogador.getX() + Math.cos(a) * d, jogador.getY() + r.nextInt(5) - 2, jogador.getZ() + Math.sin(a) * d);
	}
}
