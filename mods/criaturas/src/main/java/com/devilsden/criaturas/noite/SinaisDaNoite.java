package com.devilsden.criaturas.noite;

import java.util.Locale;

import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SonsDosMateriais;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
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
 * O som vai SÓ ao jogador da noite (o pacote direto, não o mundo inteiro), no nível do SUSSURRO a qualquer distância (o
 * {@code ParametrosDaNoite.SUSSURRO_*}: o pico de cada toque no ouvido no nível do vento calmo; o volume que cobre a distância pelo
 * {@link VolumeDoDiretor#doSinal}, com e sem o Sound Physics): o sinal é um sussurro do mundo, não um susto. ⚑ Até 21/11/2026, o volume ia
 * de 0,25 a 0,8 × (d/16 + 0,3) pelo {@code level.playSound}, e o alcance de um som é 16 × o volume: além de ~16 a 28 blocos, o jogador nem
 * recebia o pacote (o pedido V5, item 6, quer os sinais OUVIDOS; o integrador aprovou o conserto).
 */
final class SinaisDaNoite {
	/** Um toque: o nome (o registro), o som, o nível do sussurro no ouvido (o {@code ParametrosDaNoite.SUSSURRO_*}) e o tom. */
	record Toque(String nome, SoundEvent som, float nivel, float tomMin, float tomMax) {
	}

	static final Toque PORTA = new Toque("a porta que range", SoundEvents.WOODEN_DOOR_OPEN, ParametrosDaNoite.SUSSURRO_PORTA, 0.45F, 0.65F);
	static final Toque PORTA_DE_FERRO = new Toque("a porta de ferro que range", SoundEvents.IRON_DOOR_OPEN, ParametrosDaNoite.SUSSURRO_PORTA_DE_FERRO,
			0.45F, 0.6F);
	static final Toque CACOS = new Toque("os cacos", SoundEvents.GLASS_BREAK, ParametrosDaNoite.SUSSURRO_CACOS, 0.6F, 0.9F);
	static final Toque METAL = new Toque("o metal", SoundEvents.ANVIL_LAND, ParametrosDaNoite.SUSSURRO_METAL, 0.45F, 0.7F);
	static final Toque MOVEL = new Toque("o móvel que cai", SoundEvents.WOOD_BREAK, ParametrosDaNoite.SUSSURRO_MOVEL, 0.5F, 0.7F);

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
			Vec3 onde = Vec3.atCenterOf(p);
			double dist = jogador.getEyePosition().distanceTo(onde);
			// só ao jogador (o pacote direto: sem o corte do servidor em 16 × o volume), no sussurro a qualquer distância
			float volume = VolumeDoDiretor.doSinal(t.nivel(), dist);
			float tom = Mth.lerp(r.nextFloat(), t.tomMin(), t.tomMax());
			jogador.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(t.som()), SoundSource.BLOCKS, onde.x, onde.y,
					onde.z, volume, tom, r.nextLong()));
			return String.format(Locale.ROOT, "%s em (%d, %d, %d), a %.0f blocos, o volume %.2f (o sussurro %.3f no ouvido)", t.nome(), p.getX(),
					p.getY(), p.getZ(), dist, volume, t.nivel());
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
