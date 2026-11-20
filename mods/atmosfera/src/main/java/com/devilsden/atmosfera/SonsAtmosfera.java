package com.devilsden.atmosfera;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

/**
 * Os sons da Atmosfera, nossos, gerados por código (lab/gera_sons.py), como as texturas: vento
 * (o fundo dos biomas até a S2), rajada (as tempestades até a S2) e tremor (terremoto e grande erupção). Os arquivos
 * estão em assets/devilsden_atmosfera/sounds/, e sounds.json liga cada evento a eles.
 * <p>
 * Desde a S2 da Alpha jogável (o pacote 2, 20/11/2026), o vento e as rajadas tocam pelo motor do vento do cliente
 * ({@code MotorDoVento}), com os eventos novos do sounds.json ({@code ambient.vento.*} e {@code vento.rajada.*}, tocados pelo id, sem
 * registro). O {@link #VENTO} e o {@link #RAJADA} ficam registrados, sem uso no código: são o "antes" do kit de escuta do dono
 * ({@code /playsound devilsden_atmosfera:ambiente.vento ambient @s}).
 */
public final class SonsAtmosfera {
	public static final Holder<SoundEvent> VENTO = registrar("ambiente.vento");
	public static final Holder<SoundEvent> RAJADA = registrar("tempestade.rajada");
	public static final Holder<SoundEvent> TREMOR = registrar("terremoto.tremor");
	/**
	 * O humor das ruínas (a S2 da Alpha jogável, o pacote 2, a parte 2; 20/11/2026): o estalo da estrutura, o entulho caindo longe e o
	 * vento pela fresta (24 arquivos de ruído, lab/gera_sons.py ruina), no lugar do ambient.cave dos cinco biomas (o mood_sound, pela
	 * BiomasAtmosfera). Sem o prefixo ambient.: tem posição, e o Sound Physics dá o eco da sala.
	 */
	public static final Holder<SoundEvent> HUMOR_DAS_RUINAS = registrar("ruina.humor");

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
