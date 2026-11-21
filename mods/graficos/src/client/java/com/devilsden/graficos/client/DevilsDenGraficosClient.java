package com.devilsden.graficos.client;

import java.util.Optional;

import com.devilsden.graficos.DevilsDenGraficos;
import com.devilsden.graficos.Preferencias;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;

/**
 * Os gráficos do Devils Den (a Alpha jogável, 19/11/2026): a qualidade gráfica configurável, do Mínimo ao Ultra (o plano da Alpha, 2.4). SÓ
 * CLIENTE: o mod inteiro mora no conjunto client (o fabric.mod.json com "environment": "client"; no servidor ele nem carrega). O casco nasceu
 * na R-A1 vazio; a G3 (21/11/2026) pôs o menu "Qualidade gráfica" ({@link TelaQualidadeGrafica}, pelo {@link BotaoNasOpcoes}), os 5 degraus
 * (o {@code Degrau} e o {@link AplicaDegrau}), a 1ª abertura ({@link PrimeiraAbertura}), as pontes do Sodium e do Iris, a entrega do shader no
 * {@code preLaunch} ({@link EntregaNoPreLaunch}) e o comando {@code ddc graficos} ({@link ComandoGraficos}). Na abertura, o fator do Desenho
 * volta ao do degrau guardado; sem escolha, fica em 1,0.
 */
public class DevilsDenGraficosClient implements ClientModInitializer {
	public static final String MOD_ID = DevilsDenGraficos.MOD_ID;

	@Override
	public void onInitializeClient() {
		Optional<Preferencias> p = Preferencias.ler(FabricLoader.getInstance().getConfigDir());
		p.ifPresent(pref -> AplicaDegrau.fatores(pref.degrau()));
		BotaoNasOpcoes.registrar();
		PrimeiraAbertura.registrar();
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, contexto) -> ComandoGraficos.registrar(dispatcher));
		DevilsDenGraficos.LOGGER.info("[{}] carregado; o degrau guardado: {}; o Sodium {}, o Iris {}", MOD_ID,
				p.map(pref -> pref.degrau().nome + " (" + pref.escolhidoEm() + ")").orElse("nenhum (a 1ª abertura pergunta)"),
				ModsDeFora.SODIUM ? "carregado" : "ausente", ModsDeFora.IRIS ? "carregado" : "ausente");
	}

	public static ResourceLocation id(String caminho) {
		return new ResourceLocation(MOD_ID, caminho);
	}
}
