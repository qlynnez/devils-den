package com.devilsden.criaturas;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * As criaturas do Devils Den (a Alpha jogável, 19/11/2026): a criatura do vírus noturno (docs/design/03-alpha-jogavel.md). O casco nasceu
 * na R-A1 vazio: só carrega. A V0 põe o tronco (a entidade, o "não morre", a noite, o sono, o diretor mínimo); as frentes V1 a V6 vêm
 * depois, cada uma nos seus arquivos (o plano da Alpha, 4.1). Depende do núcleo e da Terra.
 */
public class DevilsDenCriaturas implements ModInitializer {
	public static final String MOD_ID = "devilsden_criaturas";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("[{}] carregado", MOD_ID);
	}

	public static ResourceLocation id(String caminho) {
		return new ResourceLocation(MOD_ID, caminho);
	}
}
