package com.devilsden.carros.client;

import java.io.Reader;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import com.devilsden.carros.DevilsDenCarros;
import com.devilsden.carros.TipoDeCarro;
import com.google.gson.JsonParser;

import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Os modelos dos carros, lidos dos .bbmodel em assets/devilsden_carros/models/carro/ toda vez que o jogo
 * carrega os recursos (F3+T relê). Um modelo que não abrir fica de fora (o carro dele some) e o log diz.
 */
public final class ModelosDosCarros implements SimpleSynchronousResourceReloadListener {
	private static final Map<TipoDeCarro, ModeloDoCarro> MODELOS = new EnumMap<>(TipoDeCarro.class);

	public static ModeloDoCarro de(TipoDeCarro tipo) {
		return MODELOS.get(tipo);
	}

	@Override
	public ResourceLocation getFabricId() {
		return DevilsDenCarros.id("modelos_dos_carros");
	}

	@Override
	public void onResourceManagerReload(ResourceManager recursos) {
		MODELOS.clear();
		for (TipoDeCarro tipo : TipoDeCarro.values()) {
			ResourceLocation id = DevilsDenCarros.id("models/carro/" + tipo.nome() + ".bbmodel");
			Optional<Resource> recurso = recursos.getResource(id);
			if (recurso.isEmpty()) {
				DevilsDenCarros.LOGGER.warn("[{}] não achei o modelo {}", DevilsDenCarros.MOD_ID, id);
				continue;
			}
			try (Reader leitor = recurso.get().openAsReader()) {
				// a pintura 2 só existe nos tipos de duas cores (o gerador não a escreve nos outros)
				boolean temPintura2 = recursos.getResource(DevilsDenCarros.id("textures/carro/" + tipo.nome() + "_pintura2.png")).isPresent();
				// o tipo sem vidro (M4A1b) não tem os detalhes do vidro trincado nem do sem: os três usam o do inteiro
				boolean detalheUnico = recursos.getResource(DevilsDenCarros.id("textures/carro/" + tipo.nome() + "_detalhes_trincado.png")).isEmpty();
				// as variantes da pintura 2 (os aviões, M4A2a: <tipo>_pintura2_<k>.png, de 1 em diante, enquanto houver)
				int variantes = 0;
				while (variantes < 15
						&& recursos.getResource(DevilsDenCarros.id("textures/carro/" + tipo.nome() + "_pintura2_" + (variantes + 1) + ".png")).isPresent()) {
					variantes++;
				}
				// a camada do destroço (os aviões, ⛑ 08/10/2026: o <tipo>_ferrugem_4.png, em meia resolução: o modelo lê a textura pelo u
				// e o v de 0 a 1, e cada texel dela cobre 2 x 2 da pintura) e a do queimado (a revisão do desgaste: o <tipo>_ferrugem_5.png,
				// a fuligem com a regra dela, em um quarto: cada texel cobre 4 x 4)
				boolean temDestroco = recursos.getResource(DevilsDenCarros.id("textures/carro/" + tipo.nome() + "_ferrugem_4.png")).isPresent();
				boolean temQueimado = recursos.getResource(DevilsDenCarros.id("textures/carro/" + tipo.nome() + "_ferrugem_5.png")).isPresent();
				MODELOS.put(tipo, ModeloDoCarro.ler(JsonParser.parseReader(leitor).getAsJsonObject(), tipo, temPintura2, detalheUnico, variantes,
						temDestroco, temQueimado));
			} catch (Exception e) {
				DevilsDenCarros.LOGGER.error("[{}] não deu para ler o modelo {}", DevilsDenCarros.MOD_ID, id, e);
			}
		}
		DevilsDenCarros.LOGGER.info("[{}] {} modelos de carro lidos", DevilsDenCarros.MOD_ID, MODELOS.size());
	}
}
