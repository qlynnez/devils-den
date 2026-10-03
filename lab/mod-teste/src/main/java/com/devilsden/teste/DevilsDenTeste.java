package com.devilsden.teste;

import net.fabricmc.api.ModInitializer;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Mod de teste do ambiente: prova que o build Fabric 1.20.1 compila, empacota e carrega.
 * Não é um mod do Devils Den. Os nomes abaixo são Mojmap (ResourceLocation, BuiltInRegistries,
 * Item.Properties), não Yarn (Identifier, Registries, Item.Settings) como nos tutoriais do wiki.
 */
public class DevilsDenTeste implements ModInitializer {
	public static final String MOD_ID = "devilsden_teste";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final Item ITEM_TESTE = Registry.register(
			BuiltInRegistries.ITEM, id("item_teste"), new Item(new Item.Properties()));

	@Override
	public void onInitialize() {
		LOGGER.info("[devilsden_teste] carregado; item registrado: {}", BuiltInRegistries.ITEM.getKey(ITEM_TESTE));
	}

	public static ResourceLocation id(String path) {
		return new ResourceLocation(MOD_ID, path);
	}
}
