package com.devilsden.dev.mapa;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;

import com.google.gson.GsonBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

/**
 * Amostra os biomas numa área ENORME sem gerar terreno: pergunta direto à fonte de biomas, ponto a
 * ponto, a cada {@code passo} blocos. Serve para acertar a proporção dos biomas em segundos (o mapa
 * de blocos de 1 km² leva minutos e mostra poucos biomas, porque cada bioma é grande). Salva em
 * {@code saida/<nome>/}: {@code biomas_amplo.png} (1 pixel por amostra, com legenda) e
 * {@code biomas_amplo.json} (área de cada bioma e a distância do centro até o mais próximo de cada um).
 */
public final class AmostraBiomas {
	private AmostraBiomas() {
	}

	public static String executar(CommandSourceStack fonte, int raio, int passo, String nome) throws IOException {
		long inicio = System.currentTimeMillis();
		ServerLevel level = fonte.getLevel();
		BiomeSource biomas = level.getChunkSource().getGenerator().getBiomeSource();
		Climate.Sampler amostrador = level.getChunkSource().randomState().sampler();
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		int lado = 2 * raio / passo;
		int[] indice = new int[lado * lado];
		List<String> ids = new ArrayList<>();
		Map<String, Integer> idx = new HashMap<>();
		long[] contagem = new long[64];
		double[] maisPerto = new double[64];
		java.util.Arrays.fill(maisPerto, Double.MAX_VALUE);
		int qy = QuartPos.fromBlock(64);
		// O clima cru de cada ponto, para acertar os limites dos biomas fora do jogo, em segundos
		// (lab/gera_terra.py lê este CSV): x, z, temperatura, umidade, continentalidade, erosão, estranheza.
		StringBuilder csv = new StringBuilder("x,z,t,h,c,e,w\n");
		for (int j = 0; j < lado; j++) {
			for (int i = 0; i < lado; i++) {
				int x = centro.getX() - raio + i * passo;
				int z = centro.getZ() - raio + j * passo;
				int qx = QuartPos.fromBlock(x);
				int qz = QuartPos.fromBlock(z);
				Climate.TargetPoint p = amostrador.sample(qx, qy, qz);
				csv.append(x).append(',').append(z).append(',')
						.append(Climate.unquantizeCoord(p.temperature())).append(',')
						.append(Climate.unquantizeCoord(p.humidity())).append(',')
						.append(Climate.unquantizeCoord(p.continentalness())).append(',')
						.append(Climate.unquantizeCoord(p.erosion())).append(',')
						.append(Climate.unquantizeCoord(p.weirdness())).append('\n');
				String id = biomas.getNoiseBiome(qx, qy, qz, amostrador)
						.unwrapKey().map(k -> k.location().toString()).orElse("?");
				int b = idx.computeIfAbsent(id, k -> {
					ids.add(k);
					return ids.size() - 1;
				});
				indice[j * lado + i] = b;
				contagem[b]++;
				double d = Math.hypot(x - centro.getX(), z - centro.getZ());
				maisPerto[b] = Math.min(maisPerto[b], d);
			}
		}

		Path pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
		Files.createDirectories(pasta);
		int painel = 320;
		BufferedImage img = new BufferedImage(lado + painel, Math.max(lado, 24 + 20 * ids.size()), BufferedImage.TYPE_INT_RGB);
		for (int j = 0; j < lado; j++) {
			for (int i = 0; i < lado; i++) {
				img.setRGB(i, j, Cores.deBioma(ids.get(indice[j * lado + i]), indice[j * lado + i]));
			}
		}
		int total = lado * lado;
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", centro.getX(), "z", centro.getZ()));
		json.put("raio_blocos", raio);
		json.put("passo_blocos", passo);
		Map<String, Object> porBioma = new LinkedHashMap<>();
		Graphics2D g = img.createGraphics();
		try {
			g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			g.setColor(new Color(0x202020));
			g.fillRect(lado, 0, painel, img.getHeight());
			g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
			for (int b = 0; b < ids.size(); b++) {
				double pct = 100.0 * contagem[b] / total;
				porBioma.put(ids.get(b), Map.of("area", String.format("%.1f%%", pct), "mais_perto_blocos", (long) maisPerto[b]));
				int y = 12 + 20 * b;
				g.setColor(new Color(Cores.deBioma(ids.get(b), b)));
				g.fillRect(lado + 10, y, 14, 14);
				g.setColor(Color.WHITE);
				g.drawString(String.format("%s  %.1f%%  (%.0f m)", ids.get(b), pct, maisPerto[b]), lado + 30, y + 12);
			}
			g.setColor(Color.WHITE);
			g.fillRect(lado / 2 - 2, lado / 2 - 2, 5, 5);
		} finally {
			g.dispose();
		}
		json.put("biomas", porBioma);
		json.put("tempo_ms", System.currentTimeMillis() - inicio);
		ImageIO.write(img, "png", pasta.resolve("biomas_amplo.png").toFile());
		Files.writeString(pasta.resolve("clima_amplo.csv"), csv, StandardCharsets.UTF_8);
		Files.writeString(pasta.resolve("biomas_amplo.json"),
				new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json), StandardCharsets.UTF_8);
		return String.format("[dd] biomas '%s': %d amostras, %d bioma(s), %.1f s", nome, total, ids.size(),
				(System.currentTimeMillis() - inicio) / 1000.0);
	}
}
