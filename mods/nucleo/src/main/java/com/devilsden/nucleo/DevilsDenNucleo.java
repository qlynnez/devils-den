package com.devilsden.nucleo;

import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Núcleo do Devils Den: o que os outros mods compartilham e o caminho por onde eles conversam.
 * No M0 ele só existe e carrega. O relógio das estações e o registro de zonas chegam nos marcos
 * que precisarem deles (ver docs/design/02-roteiro-capitulo-1.md).
 */
public class DevilsDenNucleo implements ModInitializer {
	public static final String MOD_ID = "devilsden_nucleo";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("[{}] carregado", MOD_ID);
	}
}
