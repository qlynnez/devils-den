package com.devilsden.criaturas.client;

import java.io.Reader;
import java.util.Map;
import java.util.StringJoiner;
import java.util.TreeMap;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.corpo.LeitorDePecas;
import com.devilsden.criaturas.corpo.Peca;
import com.google.gson.JsonParser;

import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * A BIBLIOTECA DE PEÇAS da criatura no jogo (a V1, pacote 2, 20/11/2026; o formato 1 do doc 21, 2.4): todo {@code *.bbmodel} de
 * {@code assets/devilsden_criaturas/models/criatura/}, lido toda vez que o jogo carrega os recursos (o F3+T relê, como o
 * {@code ModelosDosCarros} do Carros), pelo {@link LeitorDePecas} (a conta pura, no lado comum).
 * <p>
 * A peça recusada (o nome repetido, o cubo girado, o formato errado: o javadoc do leitor) fica de fora e o log diz o porquê em voz alta. Cada
 * leitura limpa as árvores guardadas ({@link CacheDeArvores}): as criaturas se remontam no quadro seguinte com as peças novas.
 */
public final class BibliotecaDePecas implements SimpleSynchronousResourceReloadListener {
	private static final String EXTENSAO = ".bbmodel";
	private static volatile Map<String, Peca> pecas = Map.of();

	/** As peças lidas, pelo nome. */
	public static Map<String, Peca> pecas() {
		return pecas;
	}

	@Override
	public ResourceLocation getFabricId() {
		return DevilsDenCriaturas.id("biblioteca_de_pecas");
	}

	@Override
	public void onResourceManagerReload(ResourceManager recursos) {
		Map<String, Peca> lidas = new TreeMap<>();
		int recusadas = 0;
		for (Map.Entry<ResourceLocation, Resource> e : recursos.listResources(LeitorDePecas.PASTA, id -> id.getPath().endsWith(EXTENSAO)).entrySet()) {
			ResourceLocation id = e.getKey();
			if (!id.getNamespace().equals(DevilsDenCriaturas.MOD_ID)) {
				continue;
			}
			String caminho = id.getPath();
			String arquivo = caminho.substring(caminho.lastIndexOf('/') + 1, caminho.length() - EXTENSAO.length());
			try (Reader leitor = e.getValue().openAsReader()) {
				Peca p = LeitorDePecas.ler(JsonParser.parseReader(leitor).getAsJsonObject(), arquivo);
				if (lidas.putIfAbsent(p.nome(), p) != null) {
					throw new IllegalArgumentException("a peça " + p.nome() + " está em dois arquivos");
				}
			} catch (Exception ex) {
				recusadas++;
				DevilsDenCriaturas.LOGGER.error("[{}] a peça {} foi RECUSADA: {}", DevilsDenCriaturas.MOD_ID, id, ex.getMessage());
			}
		}
		pecas = Map.copyOf(lidas);
		CacheDeArvores.limpar();
		MedidorDoDesenho.reler();
		StringJoiner quais = new StringJoiner(", ");
		for (Peca p : lidas.values()) {
			quais.add(p.nome() + " (" + p.estados().size() + " estados)");
		}
		DevilsDenCriaturas.LOGGER.info("[{}] a biblioteca de peças: {} lidas ({}), {} recusadas", DevilsDenCriaturas.MOD_ID, lidas.size(), quais,
				recusadas);
	}
}
