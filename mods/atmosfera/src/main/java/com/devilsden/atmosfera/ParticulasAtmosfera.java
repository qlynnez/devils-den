package com.devilsden.atmosfera;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.SimpleParticleType;

/**
 * As partículas das tempestades: areia e poeira levadas pelo vento, e a cinza que cai na grande
 * erupção. O jeito de cada uma (cor, peso, tamanho) está no cliente (ParticulaAoVento); as
 * texturas, nossas, em assets/devilsden_atmosfera/textures/particle/.
 */
public final class ParticulasAtmosfera {
	public static final SimpleParticleType AREIA = registrar("areia");
	public static final SimpleParticleType POEIRA = registrar("poeira");
	public static final SimpleParticleType CINZA = registrar("cinza");

	private ParticulasAtmosfera() {
	}

	private static SimpleParticleType registrar(String nome) {
		return Registry.register(BuiltInRegistries.PARTICLE_TYPE, DevilsDenAtmosfera.id(nome), FabricParticleTypes.simple());
	}

	/** Chamado no início do mod: carrega a classe (registrando as partículas). */
	public static void iniciar() {
	}
}
