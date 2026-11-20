package com.devilsden.graficos.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.resources.ResourceLocation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Os gráficos do Devils Den (a Alpha jogável, 19/11/2026): a qualidade gráfica configurável, do Mínimo ao Ultra (o plano da Alpha, 2.4). SÓ
 * CLIENTE: o mod inteiro mora no conjunto client (o fabric.mod.json com "environment": "client"; no servidor ele nem carrega). O casco nasceu
 * na R-A1 vazio: só carrega. A G3 põe o menu "Qualidade gráfica", os degraus e o fator de distância dos desenhistas (o Desenho do núcleo).
 */
public class DevilsDenGraficosClient implements ClientModInitializer {
	public static final String MOD_ID = "devilsden_graficos";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		LOGGER.info("[{}] carregado", MOD_ID);
	}

	public static ResourceLocation id(String caminho) {
		return new ResourceLocation(MOD_ID, caminho);
	}
}
