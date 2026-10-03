package com.devilsden.atmosfera.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/**
 * Uma partícula levada pelo vento: segue a velocidade com que nasceu (o vento) com pouco atrito e um
 * pouco de peso. Os três jeitos (Jeito): AREIA (grão pequeno e rápido), POEIRA (maior e lenta,
 * quase sem peso), CINZA (floco escuro que cai).
 */
public class ParticulaAoVento extends TextureSheetParticle {
	public enum Jeito {
		AREIA(0.06F, 0.015F, 0.98F, 30, 45),
		POEIRA(0.12F, 0.002F, 0.97F, 40, 70),
		CINZA(0.08F, 0.01F, 0.99F, 60, 90);

		final float tamanho;
		final float peso;
		final float atrito;
		final int vidaMinima;
		final int vidaMaxima;

		Jeito(float tamanho, float peso, float atrito, int vidaMinima, int vidaMaxima) {
			this.tamanho = tamanho;
			this.peso = peso;
			this.atrito = atrito;
			this.vidaMinima = vidaMinima;
			this.vidaMaxima = vidaMaxima;
		}
	}

	protected ParticulaAoVento(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, Jeito jeito, SpriteSet sprites) {
		super(level, x, y, z);
		this.xd = vx;
		this.yd = vy;
		this.zd = vz;
		this.gravity = jeito.peso;
		this.friction = jeito.atrito;
		this.quadSize = jeito.tamanho * (0.7F + this.random.nextFloat() * 0.6F);
		this.lifetime = jeito.vidaMinima + this.random.nextInt(jeito.vidaMaxima - jeito.vidaMinima);
		this.hasPhysics = true;
		this.pickSprite(sprites);
	}

	@Override
	public ParticleRenderType getRenderType() {
		return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
	}

	@Override
	public void tick() {
		super.tick();
		// some aos poucos no fim da vida
		this.alpha = Math.min(1.0F, (this.lifetime - this.age) / 10.0F);
	}

	/** Cria a partícula de um jeito, com as texturas do tipo dela. */
	public record Fabrica(SpriteSet sprites, Jeito jeito) implements ParticleProvider<SimpleParticleType> {
		@Override
		public Particle createParticle(SimpleParticleType tipo, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
			return new ParticulaAoVento(level, x, y, z, vx, vy, vz, this.jeito, this.sprites);
		}
	}
}
