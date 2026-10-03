package com.devilsden.terra;

import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Terra: o chão do mundo do Devils Den — tipo de mundo, terreno sem água, biomas, blocos de base e
 * árvores mortas. No M0 só existe e carrega; o conteúdo chega no M1.
 */
public class DevilsDenTerra implements ModInitializer {
	public static final String MOD_ID = "devilsden_terra";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("[{}] carregado", MOD_ID);
	}
}
