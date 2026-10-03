package com.devilsden.atmosfera;

import com.devilsden.atmosfera.chuva.ChuvaAcida;
import com.devilsden.atmosfera.evento.Eventos;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.resources.ResourceLocation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Atmosfera: o clima do Devils Den (o M2, pedido do dono em 03/10/2026). A neblina da manhã, as
 * cinzas e os sons nos biomas; a chuva ácida na Floresta Morta e no Leito Seco; os eventos
 * (tempestade de areia, tempestade de poeira, raios secos, terremoto e a grande erupção).
 * Conversa com a Terra pelas tags de bioma (TagsAtmosfera) e usa os vulcões dela.
 * Como funciona: docs/arquitetura/07-a-atmosfera.md.
 */
public class DevilsDenAtmosfera implements ModInitializer {
	public static final String MOD_ID = "devilsden_atmosfera";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		SonsAtmosfera.iniciar();
		ParticulasAtmosfera.iniciar();
		BiomasAtmosfera.iniciar();
		ChuvaAcida.iniciar();
		Eventos.iniciar();
		CommandRegistrationCallback.EVENT.register((dispatcher, contexto, ambiente) -> ComandoClima.registrar(dispatcher));
		LOGGER.info("[{}] carregado", MOD_ID);
	}

	public static ResourceLocation id(String caminho) {
		return new ResourceLocation(MOD_ID, caminho);
	}
}
