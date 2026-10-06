package com.devilsden.carros;

import com.devilsden.ruinas.estrada.Estrada;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Carros: os carros abandonados nas estradas e nas ruas do ermo (o M4 do capítulo 1; o pedido do dono,
 * 03/10/2026: "carros enferrujados e abandonados no meio da estrada"). Onde ficam: Frota; os blocos que
 * ocupam: Pegada; como entram no mundo: Estacionar, pelo gancho das Ruínas (Estrada.DEPOIS), logo depois
 * das estradas e dos prédios. O desenho é do cliente (CarroRenderer), a partir dos modelos do Blockbench
 * que lab/gera_carros.py escreve. Como funciona: docs/arquitetura/09-os-carros.md.
 */
public class DevilsDenCarros implements ModInitializer {
	public static final String MOD_ID = "devilsden_carros";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		BlocosCarros.iniciar();
		Estrada.DEPOIS.add(new Estacionar());
		LOGGER.info("[{}] carregado", MOD_ID);
	}

	public static ResourceLocation id(String caminho) {
		return new ResourceLocation(MOD_ID, caminho);
	}
}
