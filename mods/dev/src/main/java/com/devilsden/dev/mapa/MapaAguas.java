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
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.imageio.ImageIO;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Tipo;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.terra.agua.AguasDoMundo;
import com.devilsden.terra.agua.Lagoas;
import com.devilsden.terra.agua.Mar;
import com.devilsden.terra.agua.Rios;
import com.devilsden.terra.vulcao.SalDosVulcoes;
import com.devilsden.terra.vulcao.Vulcoes;
import com.google.gson.GsonBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

/**
 * O MAPA DAS ÁGUAS SECAS (a B4 da rota nova, 28/11/2026), SEM gerar terreno: o mar em cada limite das fotos da P21 (o Mar.LIMITES_DAS_FOTOS),
 * as lagoas, o corredor dos rios, os povoados e as rodovias de hoje e a origem das rodadas, pelas contas do jogo (o AguasDoMundo, o
 * Rodovias.de). Serve para o dono escolher o limite do mar (⚑ P21) antes da 8.1a. Salva em {@code saida/<nome>/}:
 * <ul>
 * <li>{@code aguas_limites.png}: os três limites juntos (o mar mais escuro é o de todos os limites; o mais claro, só o de −0,11);</li>
 * <li>{@code aguas_<limite>.png}: um por limite, com o mar, as lagoas e os rios daquele limite, os povoados (um X preto no que tem o centro
 * no mar) e a legenda com as contas;</li>
 * <li>{@code aguas.json}: por limite, a área do mar, os povoados com o centro e com o disco no mar, as lagoas e o corredor dos rios; e
 * {@code PRONTO} no fim.</li>
 * </ul>
 * Nada disto muda o mundo: é só leitura das contas, como o /dd povoados.
 */
public final class MapaAguas {
	static final int[] ORIGEM_DAS_RODADAS = {-2720, -4573};
	static final int FUNDO = 0x1C3347;      // abaixo de −0,455 (o oceano fundo do jogo)
	static final int[] TONS_DO_MAR = {0x24425A, 0x2F5674, 0x3C6B8D, 0x5B8BAA};   // os mares de −0,30, −0,19, −0,11 e o da faixa de cima
	static final int LAGOA = 0x7FA9C0;
	static final int MIOLO = 0x5C8FAD;
	static final int RIO = 0x9CC7DB;
	static final int METROPOLE = 0xE03C31;
	static final int VILA = 0xF5A623;
	static final int RUINA = 0xF2F2F2;

	private MapaAguas() {
	}

	public static String executar(CommandSourceStack fonte, int raio, int passo, String nome) throws IOException {
		long inicio = System.currentTimeMillis();
		ServerLevel level = fonte.getLevel();
		AguasDoMundo.Aguas aguas = AguasDoMundo.de(level);
		long salDosVulcoes = SalDosVulcoes.de(level);
		Povoados povoados = Rodovias.de(level).povoados();
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		int x0 = centro.getX() - raio;
		int z0 = centro.getZ() - raio;
		int x1 = centro.getX() + raio;
		int z1 = centro.getZ() + raio;
		int lado = 2 * raio / passo;

		// o clima de cada pixel (a continentalidade, os picos e vales, a máscara, o vulcão) e o bioma de fundo, uma vez só
		BiomeSource biomas = level.getChunkSource().getGenerator().getBiomeSource();
		Climate.Sampler amostrador = level.getChunkSource().randomState().sampler();
		Map<String, Integer> ordem = new HashMap<>();
		int qy = QuartPos.fromBlock(64);
		float[] c = new float[lado * lado];
		boolean[] vale = new boolean[lado * lado];
		int[] fundo = new int[lado * lado];
		for (int j = 0; j < lado; j++) {
			for (int i = 0; i < lado; i++) {
				int x = x0 + i * passo;
				int z = z0 + j * passo;
				int k = j * lado + i;
				c[k] = (float) aguas.mar().continentalidade(x, z);
				vale[k] = aguas.rios().picosEVales(x, z) < Rios.VARZEA && Rios.forcaDaMascara(aguas.rios().mascara(x, z)) > 0
						&& !Vulcoes.naRegiao(salDosVulcoes, x, z);
				String id = biomas.getNoiseBiome(QuartPos.fromBlock(x), qy, QuartPos.fromBlock(z), amostrador).unwrapKey()
						.map(r -> r.location().toString()).orElse("?");
				fundo[k] = misturar(Cores.deBioma(id, ordem.computeIfAbsent(id, r -> ordem.size())), 0x303030, 0.45);
			}
		}

		// os povoados e as rodovias da área (como o /dd povoados)
		List<Povoado> todos = new ArrayList<>();
		for (int cx = Math.floorDiv(x0, Povoados.CELULA_VILA); cx <= Math.floorDiv(x1, Povoados.CELULA_VILA); cx++) {
			for (int cz = Math.floorDiv(z0, Povoados.CELULA_VILA); cz <= Math.floorDiv(z1, Povoados.CELULA_VILA); cz++) {
				Povoado p = povoados.noDaCelula(cx, cz);
				if (p != null && p.x() >= x0 && p.x() <= x1 && p.z() >= z0 && p.z() <= z1) {
					todos.add(p);
				}
			}
		}
		for (int cx = Math.floorDiv(x0, Povoados.CELULA_RUINA); cx <= Math.floorDiv(x1, Povoados.CELULA_RUINA); cx++) {
			for (int cz = Math.floorDiv(z0, Povoados.CELULA_RUINA); cz <= Math.floorDiv(z1, Povoados.CELULA_RUINA); cz++) {
				Povoado p = povoados.ruinaDaCelula(cx, cz);
				if (p != null && p.x() >= x0 && p.x() <= x1 && p.z() >= z0 && p.z() <= z1) {
					todos.add(p);
				}
			}
		}
		List<Trecho> trechos = povoados.trechosPerto(x0, z0, x1, z1, 0);

		Path pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
		Files.createDirectories(pasta);
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro", Map.of("x", centro.getX(), "z", centro.getZ()));
		json.put("raio_blocos", raio);
		json.put("passo_blocos", passo);
		Map<String, Long> porTipo = new LinkedHashMap<>();
		todos.forEach(p -> porTipo.merge(p.tipo().name(), 1L, Long::sum));
		json.put("povoados", porTipo);
		json.put("rodovias", trechos.size());
		List<Map<String, Object>> porLimite = new ArrayList<>();
		StringBuilder resumo = new StringBuilder();

		// os três limites juntos
		BufferedImage juntos = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_RGB);
		for (int k = 0; k < c.length; k++) {
			juntos.setRGB(k % lado, k / lado, c[k] < -0.455 ? FUNDO : c[k] < -0.30 ? TONS_DO_MAR[0] : c[k] < -0.19 ? TONS_DO_MAR[1]
					: c[k] < -0.11 ? TONS_DO_MAR[3] : fundo[k]);
		}
		desenharPovoados(juntos, todos, trechos, null, x0, z0, passo, lado);
		ImageIO.write(juntos, "png", pasta.resolve("aguas_limites.png").toFile());

		for (double limite : Mar.LIMITES_DAS_FOTOS) {
			AguasDoMundo.Aguas a = aguas.comLimite(limite);
			BufferedImage img = new BufferedImage(lado + 330, Math.max(lado, 300), BufferedImage.TYPE_INT_RGB);
			long mar = 0;
			long corredor = 0;
			for (int j = 0; j < lado; j++) {
				for (int i = 0; i < lado; i++) {
					int k = j * lado + i;
					int x = x0 + i * passo;
					int z = z0 + j * passo;
					int cor;
					if (c[k] < limite) {
						mar++;
						cor = c[k] < -0.455 ? FUNDO : c[k] < -0.30 ? TONS_DO_MAR[0] : c[k] < -0.19 ? TONS_DO_MAR[1] : TONS_DO_MAR[2];
					} else if (a.lagoas().noMiolo(x, z)) {
						cor = MIOLO;
					} else if (a.lagoas().naBacia(x, z)) {
						cor = LAGOA;
					} else if (vale[k]) {
						corredor++;
						cor = RIO;
					} else {
						cor = fundo[k];
					}
					img.setRGB(i, j, cor);
				}
			}
			Map<String, long[]> conta = new LinkedHashMap<>();
			for (Povoado p : todos) {
				long[] n = conta.computeIfAbsent(p.tipo().name(), t -> new long[2]);
				n[0] += a.mar().noMar(p.x(), p.z()) ? 1 : 0;
				n[1] += discoNoMar(p, a.mar()) ? 1 : 0;
			}
			List<Lagoas.Lagoa> lagoas = a.lagoas().perto(x0, z0, x1, z1);
			boolean origemNoMar = a.mar().noMar(ORIGEM_DAS_RODADAS[0], ORIGEM_DAS_RODADAS[1]);
			Povoado daOrigem = todos.stream().filter(p -> p.tipo() == Tipo.METROPOLE).min(java.util.Comparator.comparingDouble(
					p -> Math.hypot(p.x() - ORIGEM_DAS_RODADAS[0], p.z() - ORIGEM_DAS_RODADAS[1]))).orElse(null);
			boolean discoDaOrigemNoMar = daOrigem != null && discoNoMar(daOrigem, a.mar());
			desenharPovoados(img, todos, trechos, a.mar(), x0, z0, passo, lado);
			double area = (double) lado * lado;
			List<String> legenda = new ArrayList<>();
			legenda.add(String.format(Locale.ROOT, "o mar abaixo de %.2f", limite));
			legenda.add(String.format(Locale.ROOT, "área: %.0f x %.0f km", 2 * raio / 1000.0, 2 * raio / 1000.0));
			legenda.add(String.format(Locale.ROOT, "mar: %.1f%% da área", 100 * mar / area));
			conta.forEach((t, n) -> legenda.add(String.format(Locale.ROOT, "%s: %d de %d no mar", t.toLowerCase(Locale.ROOT), n[0], porTipo.get(t))));
			legenda.add(String.format(Locale.ROOT, "lagoas: %d", lagoas.size()));
			legenda.add(String.format(Locale.ROOT, "rios: %.1f%% da área", 100 * corredor / area));
			legenda.add("a metrópole das rodadas (+):");
			legenda.add("   " + (origemNoMar ? "o centro NO MAR" : discoDaOrigemNoMar ? "o centro em terra, o disco no mar" : "em terra"));
			desenharLegenda(img, lado, legenda);
			desenharChave(img, lado, 24 + 22 * legenda.size() + 14);
			String arquivo = String.format(Locale.ROOT, "aguas_%.2f.png", limite);
			ImageIO.write(img, "png", pasta.resolve(arquivo).toFile());
			Map<String, Object> l = new LinkedHashMap<>();
			l.put("limite", limite);
			l.put("mar_pct", Math.round(1000 * mar / area) / 10.0);
			Map<String, Object> pov = new LinkedHashMap<>();
			conta.forEach((t, n) -> pov.put(t, Map.of("centro_no_mar", n[0], "disco_no_mar", n[1], "total", porTipo.get(t))));
			l.put("povoados_no_mar", pov);
			l.put("lagoas", lagoas.size());
			l.put("rios_pct", Math.round(1000 * corredor / area) / 10.0);
			l.put("origem_das_rodadas_no_mar", origemNoMar);
			l.put("disco_da_metropole_das_rodadas_no_mar", discoDaOrigemNoMar);
			l.put("imagem", arquivo);
			porLimite.add(l);
			resumo.append(String.format(Locale.ROOT, " %.2f: mar %.1f%%, %s;", limite, 100 * mar / area, pov));
		}
		json.put("por_limite", porLimite);
		json.put("tempo_ms", System.currentTimeMillis() - inicio);
		Files.writeString(pasta.resolve("aguas.json"), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json),
				StandardCharsets.UTF_8);
		Files.writeString(pasta.resolve("PRONTO"), "ok", StandardCharsets.UTF_8);
		return "[dd] mapa das águas em saida/" + nome + ":" + resumo;
	}

	/** O disco do povoado (o centro, o anel do meio e a borda, a cada 1/16 de volta) encosta no mar? O mesmo do AguasNoMundoTest. */
	static boolean discoNoMar(Povoado p, Mar mar) {
		if (mar.noMar(p.x(), p.z())) {
			return true;
		}
		for (double f : new double[] {0.5, 1.0}) {
			for (int k = 0; k < 16; k++) {
				double ang = 2 * Math.PI * k / 16;
				if (mar.noMar((int) Math.floor(p.x() + f * p.raio() * Math.cos(ang)), (int) Math.floor(p.z() + f * p.raio() * Math.sin(ang)))) {
					return true;
				}
			}
		}
		return false;
	}

	private static void desenharPovoados(BufferedImage img, List<Povoado> todos, List<Trecho> trechos, Mar mar, int x0, int z0, int passo, int lado) {
		Graphics2D g = img.createGraphics();
		try {
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g.setClip(0, 0, lado, lado);
			g.setColor(new Color(0x141414));
			g.setStroke(new BasicStroke(Math.max(1.2F, 9.0F / passo), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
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
				}
				g.draw(linha);
			}
			for (Povoado p : todos) {
				int cor = p.tipo() == Tipo.METROPOLE ? METROPOLE : p.tipo() == Tipo.RUINA ? RUINA : VILA;
				double r = Math.max(p.tipo() == Tipo.RUINA ? 1.5 : 3, p.raio() / (double) passo);
				double px = (p.x() - x0) / (double) passo;
				double pz = (p.z() - z0) / (double) passo;
				g.setColor(new Color(cor));
				g.fill(new java.awt.geom.Ellipse2D.Double(px - r, pz - r, 2 * r, 2 * r));
				if (mar != null && mar.noMar(p.x(), p.z())) {
					g.setColor(Color.BLACK);
					g.setStroke(new BasicStroke(1.5F));
					double s = Math.max(3, r);
					g.draw(new java.awt.geom.Line2D.Double(px - s, pz - s, px + s, pz + s));
					g.draw(new java.awt.geom.Line2D.Double(px - s, pz + s, px + s, pz - s));
				}
			}
			// a origem das rodadas (a cruz magenta) e o centro do mapa (o quadrado branco)
			double ox = (ORIGEM_DAS_RODADAS[0] - x0) / (double) passo;
			double oz = (ORIGEM_DAS_RODADAS[1] - z0) / (double) passo;
			g.setColor(new Color(0xFF00FF));
			g.setStroke(new BasicStroke(2F));
			g.draw(new java.awt.geom.Line2D.Double(ox - 7, oz, ox + 7, oz));
			g.draw(new java.awt.geom.Line2D.Double(ox, oz - 7, ox, oz + 7));
			g.setColor(Color.WHITE);
			g.fillRect(lado / 2 - 2, lado / 2 - 2, 5, 5);
		} finally {
			g.dispose();
		}
	}

	private static void desenharLegenda(BufferedImage img, int lado, List<String> linhas) {
		Graphics2D g = img.createGraphics();
		try {
			g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			g.setColor(new Color(0x202020));
			g.fillRect(lado, 0, img.getWidth() - lado, img.getHeight());
			g.setColor(Color.WHITE);
			g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
			int y = 24;
			for (String l : linhas) {
				g.drawString(l, lado + 12, y);
				y += 22;
			}
		} finally {
			g.dispose();
		}
	}

	/** A chave das cores, debaixo da legenda. */
	private static void desenharChave(BufferedImage img, int lado, int y0) {
		Object[][] chave = {
				{FUNDO, "mar: o fundo do jogo (abaixo de −0,455)"}, {TONS_DO_MAR[0], "mar: −0,455 a −0,30"},
				{TONS_DO_MAR[1], "mar: −0,30 a −0,19"}, {TONS_DO_MAR[2], "mar: −0,19 a −0,11"}, {MIOLO, "lagoa: o miolo"},
				{LAGOA, "lagoa: a borda"}, {RIO, "rio: o corredor"}, {METROPOLE, "metrópole"}, {VILA, "vila"}, {RUINA, "ruína"},
				{0x141414, "rodovia; X: o centro no mar"}};
		Graphics2D g = img.createGraphics();
		try {
			g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
			int y = y0;
			for (Object[] c : chave) {
				g.setColor(new Color((Integer) c[0]));
				g.fillRect(lado + 12, y - 12, 16, 14);
				g.setColor(Color.WHITE);
				g.drawString((String) c[1], lado + 36, y);
				y += 20;
			}
		} finally {
			g.dispose();
		}
	}

	private static int misturar(int a, int b, double parteDeB) {
		int r = (int) (((a >> 16) & 0xFF) * (1 - parteDeB) + ((b >> 16) & 0xFF) * parteDeB);
		int g = (int) (((a >> 8) & 0xFF) * (1 - parteDeB) + ((b >> 8) & 0xFF) * parteDeB);
		int bl = (int) ((a & 0xFF) * (1 - parteDeB) + (b & 0xFF) * parteDeB);
		return (r << 16) | (g << 8) | bl;
	}
}
