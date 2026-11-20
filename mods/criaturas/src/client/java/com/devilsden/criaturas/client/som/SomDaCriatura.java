package com.devilsden.criaturas.client.som;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;

/**
 * Um som da criatura que ANDA com ela (o molde do {@code EntityBoundSoundInstance}: a posição a cada tique; para quando ela sai do mundo) e
 * com a ENTRADA escolhida: o {@code WeighedSoundEvents.getSound} sorteia a entrada pelo 1º {@code nextInt(total)} do sorteio da instância
 * ({@code WeighedSoundEvents.java:34-44}), e aqui esse 1º número é a entrada que a voz dela pediu (o subconjunto da faixa, o alarme só dela).
 * As entradas do {@code sounds.json} desses eventos têm o peso 1 (o script não põe outro): a entrada k é a k-ésima.
 */
final class SomDaCriatura extends AbstractTickableSoundInstance {
	private final CriaturaDoVirus criatura;

	/**
	 * @param entrada a entrada do evento (0 a n − 1), ou −1 para o sorteio comum
	 * @param semente a semente do sorteio do resto (o tom e o volume das entradas são constantes; a referência a outro evento sorteia)
	 */
	SomDaCriatura(SoundEvent evento, float volume, float tom, CriaturaDoVirus criatura, int entrada, long semente) {
		super(evento, SoundSource.HOSTILE, new Escolha(entrada, semente));
		this.volume = volume;
		this.pitch = tom;
		this.criatura = criatura;
		this.x = criatura.getX();
		this.y = criatura.getY() + criatura.getBbHeight() * 0.5;
		this.z = criatura.getZ();
	}

	@Override
	public boolean canPlaySound() {
		return !this.criatura.isSilent();
	}

	@Override
	public void tick() {
		if (this.criatura.isRemoved()) {
			this.stop();
		} else {
			this.x = this.criatura.getX();
			this.y = this.criatura.getY() + this.criatura.getBbHeight() * 0.5;
			this.z = this.criatura.getZ();
		}
	}

	/** O sorteio cujo 1º {@code nextInt(n)} é a entrada pedida; o resto é um sorteio comum da semente. */
	static final class Escolha implements RandomSource {
		private final RandomSource resto;
		private int entrada;

		Escolha(int entrada, long semente) {
			this.entrada = entrada;
			this.resto = new LegacyRandomSource(semente);
		}

		@Override
		public int nextInt(int n) {
			if (this.entrada >= 0) {
				int e = Math.floorMod(this.entrada, n);
				this.entrada = -1;
				return e;
			}
			return this.resto.nextInt(n);
		}

		@Override
		public RandomSource fork() {
			return this.resto.fork();
		}

		@Override
		public PositionalRandomFactory forkPositional() {
			return this.resto.forkPositional();
		}

		@Override
		public void setSeed(long semente) {
			this.resto.setSeed(semente);
		}

		@Override
		public int nextInt() {
			return this.resto.nextInt();
		}

		@Override
		public long nextLong() {
			return this.resto.nextLong();
		}

		@Override
		public boolean nextBoolean() {
			return this.resto.nextBoolean();
		}

		@Override
		public float nextFloat() {
			return this.resto.nextFloat();
		}

		@Override
		public double nextDouble() {
			return this.resto.nextDouble();
		}

		@Override
		public double nextGaussian() {
			return this.resto.nextGaussian();
		}
	}
}
