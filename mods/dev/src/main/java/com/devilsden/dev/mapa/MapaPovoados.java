package com.devilsden.dev.mapa;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Tipo;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.google.gson.GsonBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

/**
 * O mapa dos povoados e das rodovias, SEM gerar terreno: os biomas vêm da fonte de biomas (como o
 * /dd biomas) e os povoados e as estradas vêm da conta das Ruínas. Serve para o dono julgar a
 * distribuição ("sem sobrecarregar nem deixar espaços vazios") de cima, em segundos. Salva em
 * {@code saida/<nome>/}:
 * <ul>
 * <li>{@code povoados.png}: os biomas apagados, as rodovias em preto, as metrópoles em vermelho, as
 * vilas em laranja e as ruínas em branco, com a legenda; desde o M4A1a, também a malha ferroviária
 * (MalhaFerroviaria: as linhas, os ramais e os pátios);</li>
 * <li>{@code povoados.json}: quantos de cada, os km de rodovia e a distância de cada ponto até a
 * coisa mais perto (povoado ou estrada): a média, o 95º percentil e o maior vazio; e a contagem da ferrovia.</li>
 * </ul>
 */
public final class MapaPovoados {
	private static final int METROPOLE = 0xE03C31;
	private static final int VILA = 0xF5A623;
	private static final int RUINA = 0xF2F2F2;
	private static final int ESTRADA = 0x141414;

	private MapaPovoados() {
	}

	public static String executar(CommandSourceStack fonte, int raio, int passo, String nome) throws IOException {
		long inicio = System.currentTimeMillis();
		ServerLevel level = fonte.getLevel();
		Povoados povoados = Rodovias.de(level).povoados();
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		int x0 = centro.getX() - raio;
		int z0 = centro.getZ() - raio;
		int x1 = centro.getX() + raio;
		int z1 = centro.getZ() + raio;
		int lado = 2 * raio / passo;

		// os povoados e as rodovias da área
		List<Povoado> nos = new ArrayList<>();
		for (int cx = Math.floorDiv(x0, Povoados.CELULA_VILA); cx <= Math.floorDiv(x1, Povoados.CELULA_VILA); cx++) {
			for (int cz = Math.floorDiv(z0, Povoados.CELULA_VILA); cz <= Math.floorDiv(z1, Povoados.CELULA_VILA); cz++) {
				Povoado no = povoados.noDaCelula(cx, cz);
				if (no != null && dentro(no.x(), no.z(), x0, z0, x1, z1)) {
					nos.add(no);
				}
			}
		}
		List<Povoado> ruinas = new ArrayList<>();
		for (int cx = Math.floorDiv(x0, Povoados.CELULA_RUINA); cx <= Math.floorDiv(x1, Povoados.CELULA_RUINA); cx++) {
			for (int cz = Math.floorDiv(z0, Povoados.CELULA_RUINA); cz <= Math.floorDiv(z1, Povoados.CELULA_RUINA); cz++) {
				Povoado r = povoados.ruinaDaCelula(cx, cz);
				if (r != null && dentro(r.x(), r.z(), x0, z0, x1, z1)) {
					ruinas.add(r);
				}
			}
		}
		List<Trecho> trechos = povoados.trechosPerto(x0, z0, x1, z1, 0);
		double metrosDeEstrada = 0;
		for (Trecho t : trechos) {
			for (int i = 0; i + 1 < t.xs().length; i++) {
				if (dentro((t.xs()[i] + t.xs()[i + 1]) / 2, (t.zs()[i] + t.zs()[i + 1]) / 2, x0, z0, x1, z1)) {
					metrosDeEstrada += t.s()[i + 1] - t.s()[i];
				}
			}
		}

		// a malha ferroviária (M4A1a)
		Ferrovias ferrovias = Rodovias.de(level).ferrovias();
		List<Ferrovias.Trilho> trilhos = ferrovias.trilhosPerto(x0, z0, x1, z1, 0);
		Map<String, Object> malha;
		Map<String, Object> aeroportos;

		// o fundo: os biomas, apagados
		BiomeSource biomas = level.getChunkSource().getGenerator().getBiomeSource();
		Climate.Sampler amostrador = level.getChunkSource().randomState().sampler();
		Map<String, Integer> ordem = new HashMap<>();
		int painel = 300;
		BufferedImage img = new BufferedImage(lado + painel, Math.max(lado, 260), BufferedImage.TYPE_INT_RGB);
		int qy = QuartPos.fromBlock(64);
		for (int j = 0; j < lado; j++) {
			for (int i = 0; i < lado; i++) {
				int qx = QuartPos.fromBlock(x0 + i * passo);
				int qz = QuartPos.fromBlock(z0 + j * passo);
				String id = biomas.getNoiseBiome(qx, qy, qz, amostrador).unwrapKey().map(k -> k.location().toString()).orElse("?");
				int cor = Cores.deBioma(id, ordem.computeIfAbsent(id, k -> ordem.size()));
				img.setRGB(i, j, misturar(cor, 0x303030, 0.45));
			}
		}

		// o que está ocupado (povoado ou estrada), para medir os vazios
		boolean[] ocupado = new boolean[lado * lado];
		Graphics2D g = img.createGraphics();
		try {
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			g.setClip(0, 0, lado, lado);
			g.setColor(new Color(ESTRADA));
			g.setStroke(new BasicStroke(Math.max(1.5F, 9.0F / passo), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			for (Trecho t : trechos) {
				Path2D.Double linha = new Path2D.Double();
				for (int i = 0; i < t.xs().length; i += 2) {
					double px = (t.xs()[i] - x0) / passo;
					double pz = (t.zs()[i] - z0) / passo;
					if (i == 0) {
						linha.moveTo(px, pz);
					} else {
						linha.lineTo(px, pz);
					}
					marcar(ocupado, lado, px, pz, 4.5 / passo);
				}
				g.draw(linha);
			}
			// os trilhos por cima das rodovias e debaixo dos povoados
			malha = MalhaFerroviaria.desenhar(g, ferrovias, trilhos, nos, x0, z0, x1, z1, passo);
			// os aeroportos (M4A1d), só pelo sítio: a cerca, a pista e o acesso
			aeroportos = AeroportosNoMapa.desenhar(g, Rodovias.de(level).aeroportos().aeroportos(), nos, x0, z0, x1, z1, passo);
			for (Povoado r : ruinas) {
				circulo(g, r, x0, z0, passo, RUINA, 1.5);
				marcar(ocupado, lado, (r.x() - x0) / (double) passo, (r.z() - z0) / (double) passo, r.raio() / (double) passo);
			}
			for (Povoado n : nos) {
				circulo(g, n, x0, z0, passo, n.tipo() == Tipo.METROPOLE ? METROPOLE : VILA, 3);
				marcar(ocupado, lado, (n.x() - x0) / (double) passo, (n.z() - z0) / (double) passo, n.raio() / (double) passo);
			}
			g.setColor(Color.WHITE);
			g.fillRect(lado / 2 - 2, lado / 2 - 2, 5, 5);
		} finally {
			g.dispose();
		}

		double[] vazio = distanciaAteOcupado(ocupado, lado);
		double[] ordenado = vazio.clone();
		Arrays.sort(ordenado);
		double media = Arrays.stream(vazio).average().orElse(0) * passo;
		double p95 = ordenado[(int) (ordenado.length * 0.95)] * passo;
		double maior = ordenado[ordenado.length - 1] * passo;
		long metropoles = nos.stream().filter(n -> n.tipo() == Tipo.METROPOLE).count();
		long vilas = nos.size() - metropoles;
		double km2 = (2.0 * raio) * (2.0 * raio) / 1e6;

		List<String> legenda = List.of(
				String.format("área: %.0f x %.0f km (%d blocos por pixel)", 2 * raio / 1000.0, 2 * raio / 1000.0, passo),
				String.format("metrópoles: %d", metropoles),
				String.format("vilas: %d", vilas),
				String.format("ruínas: %d", ruinas.size()),
				String.format("rodovias: %.1f km", metrosDeEstrada / 1000),
				String.format("até a coisa mais perto:"),
				String.format("  média %.0f blocos", media),
				String.format("  95%% dos pontos: até %.0f", p95),
				String.format("  maior vazio: %.0f", maior),
				String.format("ferrovia: %.1f km de linha, %.1f de ramal", (Double) malha.get("linha_km"), (Double) malha.get("ramal_km")),
				String.format("pátios: %d (%d de %d metrópoles)", (Integer) malha.get("patios"), (Integer) malha.get("metropoles_com_patio"),
						(Integer) malha.get("metropoles")),
				String.format("aeroportos: %d (%d metrópoles grandes)", (Integer) aeroportos.get("aeroportos"),
						(Integer) aeroportos.get("metropoles_grandes")));
		desenharLegenda(img, lado, legenda);

		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", centro.getX(), "z", centro.getZ()));
		json.put("raio_blocos", raio);
		json.put("passo_blocos", passo);
		json.put("metropoles", metropoles);
		json.put("vilas", vilas);
		json.put("ruinas", ruinas.size());
		json.put("por_100_km2", Map.of("metropoles", Math.round(100 * metropoles / km2 * 10) / 10.0, "vilas",
				Math.round(100 * vilas / km2 * 10) / 10.0, "ruinas", Math.round(100 * ruinas.size() / km2 * 10) / 10.0));
		json.put("rodovias_km", Math.round(metrosDeEstrada / 100) / 10.0);
		json.put("ferrovia", malha);
		json.put("aeroportos", aeroportos);
		json.put("distancia_ate_algo_blocos", Map.of("media", Math.round(media), "p95", Math.round(p95), "maior", Math.round(maior)));
		List<Map<String, Object>> lista = new ArrayList<>();
		for (Povoado n : nos) {
			lista.add(Map.of("tipo", n.tipo().name(), "x", n.x(), "z", n.z(), "raio", n.raio()));
		}
		json.put("povoados", lista);
		json.put("tempo_ms", System.currentTimeMillis() - inicio);

		Path pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
		Files.createDirectories(pasta);
		ImageIO.write(img, "png", pasta.resolve("povoados.png").toFile());
		Files.writeString(pasta.resolve("povoados.json"), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json),
				StandardCharsets.UTF_8);
		return String.format("[dd] povoados '%s': %d metrópoles, %d vilas, %d ruínas, %.1f km de rodovia, %.1f km de linha férrea, maior vazio %.0f blocos, %.1f s",
				nome, metropoles, vilas, ruinas.size(), metrosDeEstrada / 1000, (Double) malha.get("linha_km"), maior,
				(System.currentTimeMillis() - inicio) / 1000.0);
	}

	private static boolean dentro(double x, double z, int x0, int z0, int x1, int z1) {
		return x >= x0 && x <= x1 && z >= z0 && z <= z1;
	}

	private static void circulo(Graphics2D g, Povoado p, int x0, int z0, int passo, int cor, double minimo) {
		double r = Math.max(minimo, p.raio() / (double) passo);
		double cx = (p.x() - x0) / (double) passo;
		double cz = (p.z() - z0) / (double) passo;
		g.setColor(new Color(cor));
		g.fill(new java.awt.geom.Ellipse2D.Double(cx - r, cz - r, 2 * r, 2 * r));
		g.setColor(new Color(0x101010));
		g.setStroke(new BasicStroke(1));
		g.draw(new java.awt.geom.Ellipse2D.Double(cx - r, cz - r, 2 * r, 2 * r));
	}

	/** Marca os pixels a até 'raio' pixels de (px, pz) como ocupados. */
	private static void marcar(boolean[] ocupado, int lado, double px, double pz, double raio) {
		double r = Math.max(0.5, raio);
		for (int j = (int) Math.floor(pz - r); j <= (int) Math.ceil(pz + r); j++) {
			for (int i = (int) Math.floor(px - r); i <= (int) Math.ceil(px + r); i++) {
				if (i >= 0 && j >= 0 && i < lado && j < lado && (i - px) * (i - px) + (j - pz) * (j - pz) <= r * r) {
					ocupado[j * lado + i] = true;
				}
			}
		}
	}

	/** A distância (em pixels) de cada pixel até o ocupado mais perto: chanfro em duas passadas (1 e √2). */
	static double[] distanciaAteOcupado(boolean[] ocupado, int lado) {
		double[] d = new double[lado * lado];
		double longe = 1e9;
		for (int i = 0; i < d.length; i++) {
			d[i] = ocupado[i] ? 0 : longe;
		}
		double diag = Math.sqrt(2);
		for (int j = 0; j < lado; j++) {
			for (int i = 0; i < lado; i++) {
				int k = j * lado + i;
				if (i > 0) {
					d[k] = Math.min(d[k], d[k - 1] + 1);
				}
				if (j > 0) {
					d[k] = Math.min(d[k], d[k - lado] + 1);
					if (i > 0) {
						d[k] = Math.min(d[k], d[k - lado - 1] + diag);
					}
					if (i + 1 < lado) {
						d[k] = Math.min(d[k], d[k - lado + 1] + diag);
					}
				}
			}
		}
		for (int j = lado - 1; j >= 0; j--) {
			for (int i = lado - 1; i >= 0; i--) {
				int k = j * lado + i;
				if (i + 1 < lado) {
					d[k] = Math.min(d[k], d[k + 1] + 1);
				}
				if (j + 1 < lado) {
					d[k] = Math.min(d[k], d[k + lado] + 1);
					if (i + 1 < lado) {
						d[k] = Math.min(d[k], d[k + lado + 1] + diag);
					}
					if (i > 0) {
						d[k] = Math.min(d[k], d[k + lado - 1] + diag);
					}
				}
			}
		}
		return d;
	}

	private static int misturar(int a, int b, double parteDeB) {
		int r = (int) (((a >> 16) & 0xFF) * (1 - parteDeB) + ((b >> 16) & 0xFF) * parteDeB);
		int g = (int) (((a >> 8) & 0xFF) * (1 - parteDeB) + ((b >> 8) & 0xFF) * parteDeB);
		int bl = (int) ((a & 0xFF) * (1 - parteDeB) + (b & 0xFF) * parteDeB);
		return (r << 16) | (g << 8) | bl;
	}

	private static void desenharLegenda(BufferedImage img, int lado, List<String> linhas) {
		try {
			Graphics2D g = img.createGraphics();
			g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			g.setColor(new Color(0x202020));
			g.fillRect(lado, 0, img.getWidth() - lado, img.getHeight());
			g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
			int[][] amostras = {{METROPOLE, 1}, {VILA, 2}, {RUINA, 3}, {ESTRADA, 4}, {MalhaFerroviaria.LINHA, 9}, {MalhaFerroviaria.PATIO, 10}};
			for (int[] a : amostras) {
				g.setColor(new Color(a[0] == ESTRADA ? 0x5A5A5A : a[0]));
				g.fillRect(lado + 10, 12 + 20 * a[1] - 11, 12, 12);
			}
			g.setColor(Color.WHITE);
			for (int i = 0; i < linhas.size(); i++) {
				g.drawString(linhas.get(i), lado + 28, 12 + 20 * i);
			}
			g.dispose();
		} catch (Throwable t) {
			// sem fonte de texto no sistema: o mapa sai sem a legenda (os números estão no JSON)
		}
	}
}
