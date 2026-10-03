package com.devilsden.atmosfera;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

/**
 * Os sons da Atmosfera, nossos, gerados por código (lab/gera_sons.py), como as texturas: vento
 * (o fundo dos biomas), rajada (as tempestades) e tremor (terremoto e grande erupção). Os arquivos
 * estão em assets/devilsden_atmosfera/sounds/, e sounds.json liga cada evento a eles.
 */
public final class SonsAtmosfera {
	public static final Holder<SoundEvent> VENTO = registrar("ambiente.vento");
	public static final Holder<SoundEvent> RAJADA = registrar("tempestade.rajada");
	public static final Holder<SoundEvent> TREMOR = registrar("terremoto.tremor");

	private SonsAtmosfera() {
	}

	private static Holder<SoundEvent> registrar(String nome) {
		ResourceLocation id = DevilsDenAtmosfera.id(nome);
		return Registry.registerForHolder(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	/** Chamado no início do mod: carrega a classe (registrando os sons). */
	public static void iniciar() {
	}
}
