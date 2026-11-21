package com.devilsden.criaturas.goals.abrigo;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;

/**
 * OS GANCHOS DO SOM DO ABRIGO (a V4, pacote 2; o contrato com a V6, o som): o roer (o estalo molhado, ouvido a 16 blocos), o arranhar, o
 * bater na porta, o rangido da porta que ela abre, a terra antes de ela sair do chão, o cavar e a fogueira que apaga ou ganha lenha.
 * <p>
 * Hoje, os sons do jogo, PROVISÓRIOS ({@link #PROVISORIO}): o som orgânico vem de gravação, nunca do código (o pedido comum, 3.0 item 14). A
 * V6 troca o tocador inteiro ({@link #trocar}) pelos dela, sem mexer nas metas. O volume 1,0 é o alcance de 16 blocos do jogo.
 * <p>
 * <b>QUEM FAZ O SOM</b> (a 3ª onda da revisão independente, 21/11/2026, o D5 e o D6; o pedido do integrador): os sons que são da criatura
 * (o roer, o arranhar, a batida e o rangido da porta, a terra, o cavar) recebem a criatura que os faz ({@code quem}), e o tocador decide por
 * ela, de forma exata (a silenciosa só a menos de 8 blocos), sem procurar quem está perto do lugar. A fogueira não é dela: fica sem.
 */
public final class SonsDoAbrigo {
	/** O que soa. Todos no servidor (o som vai a quem está perto). */
	public interface Tocador {
		/** o roer: um estalo molhado a cada segundo, desde o 1º; {@code quem} rói (null: ninguém, o som do mundo) */
		void roer(Level level, BlockPos pos, BlockState estado, @Nullable CriaturaDoVirus quem);

		/** o arranhar na parede (a N1, o vidro antes de quebrar), de {@code quem} */
		void arranhar(Level level, BlockPos pos, BlockState estado, @Nullable CriaturaDoVirus quem);

		/** a batida na porta, de {@code quem} */
		void bater(Level level, BlockPos pos, BlockState estado, @Nullable CriaturaDoVirus quem);

		/** o rangido da porta que {@code quem} abriu */
		void rangido(Level level, BlockPos pos, @Nullable CriaturaDoVirus quem);

		/** a terra, no lugar onde {@code quem} vai sair, antes de sair */
		void terra(Level level, BlockPos pos, @Nullable CriaturaDoVirus quem);

		/** o cavar, onde {@code quem} se enterra */
		void cavar(Level level, BlockPos pos, @Nullable CriaturaDoVirus quem);

		/** a fogueira apagou sem lenha */
		void apagar(Level level, BlockPos pos);

		/** a lenha entrou na fogueira */
		void lenha(Level level, BlockPos pos);
	}

	/** Os sons do jogo, até a V6. */
	public static final Tocador PROVISORIO = new Tocador() {
		@Override
		public void roer(Level level, BlockPos pos, BlockState estado, @Nullable CriaturaDoVirus quem) {
			level.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.HOSTILE, 1.0F, 0.45F + level.random.nextFloat() * 0.15F);
			level.playSound(null, pos, estado.getSoundType().getHitSound(), SoundSource.HOSTILE, 0.8F, 0.6F);
		}

		@Override
		public void arranhar(Level level, BlockPos pos, BlockState estado, @Nullable CriaturaDoVirus quem) {
			level.playSound(null, pos, estado.getSoundType().getHitSound(), SoundSource.HOSTILE, 1.0F, 0.5F + level.random.nextFloat() * 0.2F);
		}

		@Override
		public void bater(Level level, BlockPos pos, BlockState estado, @Nullable CriaturaDoVirus quem) {
			level.levelEvent(TempoDeRoer.portaDeMadeira(estado) ? LevelEvent.SOUND_ZOMBIE_WOODEN_DOOR : LevelEvent.SOUND_ZOMBIE_IRON_DOOR, pos, 0);
		}

		@Override
		public void rangido(Level level, BlockPos pos, @Nullable CriaturaDoVirus quem) {
			level.playSound(null, pos, SoundEvents.WOODEN_DOOR_OPEN, SoundSource.HOSTILE, 1.0F, 0.5F);
		}

		@Override
		public void terra(Level level, BlockPos pos, @Nullable CriaturaDoVirus quem) {
			level.playSound(null, pos, SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 1.0F, 0.6F);
			level.playSound(null, pos, SoundEvents.GRAVEL_BREAK, SoundSource.HOSTILE, 0.8F, 0.5F);
		}

		@Override
		public void cavar(Level level, BlockPos pos, @Nullable CriaturaDoVirus quem) {
			level.playSound(null, pos, SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 1.0F, 0.5F);
		}

		@Override
		public void apagar(Level level, BlockPos pos) {
			level.levelEvent(LevelEvent.SOUND_EXTINGUISH_FIRE, pos, 0);
		}

		@Override
		public void lenha(Level level, BlockPos pos) {
			level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.0F, 0.8F);
		}
	};

	private static Tocador tocador = PROVISORIO;

	private SonsDoAbrigo() {
	}

	public static Tocador tocador() {
		return tocador;
	}

	/** A V6 põe os sons dela. */
	public static void trocar(Tocador novo) {
		tocador = novo == null ? PROVISORIO : novo;
	}
}
