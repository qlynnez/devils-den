package com.devilsden.nucleo;

import com.devilsden.nucleo.som.SonsDosMateriais;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Núcleo do Devils Den: o que os outros mods compartilham e o caminho por onde eles conversam.
 * No M0 ele só existia e carregava. Na Alpha jogável (a R-A1, 19/11/2026) ganhou os contratos que várias frentes usam (o plano da Alpha,
 * 4.1, a família N): o {@link Medo} (o pacote do diretor da noite ao cliente; o receptor e o nível no cliente, em
 * {@code com.devilsden.nucleo.client}), o {@code Desenho} (o fator da distância dos desenhistas, no cliente), o
 * {@link com.devilsden.nucleo.som.Material} e o {@link SonsDosMateriais} (o som de cada material).
 */
public class DevilsDenNucleo implements ModInitializer {
	public static final String MOD_ID = "devilsden_nucleo";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		SonsDosMateriais.iniciar();
		LOGGER.info("[{}] carregado", MOD_ID);
	}

	public static ResourceLocation id(String caminho) {
		return new ResourceLocation(MOD_ID, caminho);
	}
}
