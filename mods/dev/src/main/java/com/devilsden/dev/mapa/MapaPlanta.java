package com.devilsden.dev.mapa;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

import javax.imageio.ImageIO;

import com.devilsden.ruinas.cidade.Explosao;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.google.gson.GsonBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * A planta da vila mais perto de quem chamou, SEM gerar terreno (M3b): as ruas, a praça, os lotes
 * coloridos pelo tipo de prédio (cada estabelecimento do M3c2 com a sua cor), as explosões e as
 * rodovias que chegam. Serve para acertar o traçado
 * em segundos. Salva em {@code saida/<nome>/}: {@code planta.png} (2 pixels por bloco) e
 * {@code planta.json} (quantos de cada tipo, de cada estilo, e onde fica a vila).
 */
public final class MapaPlanta {
	private static final int ESCALA = 2;
	private static final Map<Predio.Tipo, Integer> CORES = Map.ofEntries(Map.entry(Predio.Tipo.CASA, 0xD9B38C),
			Map.entry(Predio.Tipo.SOBRADO, 0xE07B39), Map.entry(Predio.Tipo.ESQUELETO, 0x9A9A9A), Map.entry(Predio.Tipo.MURO, 0x7A5A3A),
			Map.entry(Predio.Tipo.PRACA, 0xC8C8C8), Map.entry(Predio.Tipo.LOJA, 0xC77DD6), Map.entry(Predio.Tipo.FARMACIA, 0x5FCB6E),
			Map.entry(Predio.Tipo.CONVENIENCIA, 0xF2D35B), Map.entry(Predio.Tipo.POSTO, 0xFF5A3C), Map.entry(Predio.Tipo.MERCADO, 0x3FAF5A),
			Map.entry(Predio.Tipo.HOSPITAL, 0xFFFFFF), Map.entry(Predio.Tipo.DELEGACIA, 0x3C64D2), Map.entry(Predio.Tipo.ESCOLA, 0xF0B428),
			Map.entry(Predio.Tipo.SHOPPING, 0xB43CB4), Map.entry(Predio.Tipo.IGREJA, 0x8C5A3C), Map.entry(Predio.Tipo.BOMBEIROS, 0xC8281E),
			Map.entry(Predio.Tipo.GALPAO, 0x6E7882));

	private MapaPlanta() {
	}

	public static String executar(CommandSourceStack fonte, String nome) throws IOException {
		ServerLevel level = fonte.getLevel();
		Rodovias rodovias = Rodovias.de(level);
		BlockPos aqui = BlockPos.containing(fonte.getPosition());
		Povoado vila = null;
		for (Povoado no : rodovias.povoados().nosPerto(aqui.getX(), aqui.getZ(), 3)) {
			if (no.tipo() == Povoados.Tipo.VILA && (vila == null || no.distancia(aqui.getX(), aqui.getZ()) < vila.distancia(aqui.getX(), aqui.getZ()))) {
				vila = no;
			}
		}
		if (vila == null) {
			return "[dd] nenhuma vila por perto";
		}
		PlantaDaVila planta = rodovias.planta(vila);
		int margem = 30;
		int x0 = vila.x() - vila.raio() - margem;
		int z0 = vila.z() - vila.raio() - margem;
		int lado = 2 * (vila.raio() + margem);
		BufferedImage img = new BufferedImage(lado * ESCALA, lado * ESCALA, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		Map<String, Integer> tipos = new TreeMap<>();
		Map<String, Integer> estilos = new TreeMap<>();
		try {
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g.setColor(new Color(0x3A3632));
			g.fillRect(0, 0, img.getWidth(), img.getHeight());
			g.setColor(new Color(0x4A4540));
			g.fill(new Ellipse2D.Double(margem * ESCALA, margem * ESCALA, 2 * vila.raio() * ESCALA, 2 * vila.raio() * ESCALA));
			// as rodovias que passam (7 blocos de pista) e as ruas (9 com a calçada)
			g.setColor(new Color(0x111111));
			g.setStroke(new BasicStroke(9 * ESCALA, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			for (Trecho t : rodovias.povoados().trechosPerto(x0, z0, x0 + lado, z0 + lado, 0)) {
				g.draw(linha(t, x0, z0));
			}
			g.setColor(new Color(0x6E6A64));
			g.setStroke(new BasicStroke(9 * ESCALA, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));
			for (Trecho rua : planta.ruas()) {
				g.draw(linha(rua, x0, z0));
			}
			g.setColor(new Color(0x26231F));
			g.setStroke(new BasicStroke(5 * ESCALA, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));
			for (Trecho rua : planta.ruas()) {
				g.draw(linha(rua, x0, z0));
			}
			for (Predio p : planta.predios()) {
				g.setColor(new Color(CORES.get(p.tipo())));
				g.fillRect((p.x0() - x0) * ESCALA, (p.z0() - z0) * ESCALA, (p.x1() - p.x0() + 1) * ESCALA, (p.z1() - p.z0() + 1) * ESCALA);
				g.setColor(new Color(0x1A1A1A));
				g.setStroke(new BasicStroke(1));
				g.drawRect((p.x0() - x0) * ESCALA, (p.z0() - z0) * ESCALA, (p.x1() - p.x0() + 1) * ESCALA - 1, (p.z1() - p.z0() + 1) * ESCALA - 1);
				tipos.merge(p.tipo().name(), 1, Integer::sum);
				if (p.tipo() != Predio.Tipo.PRACA) {
					estilos.merge(p.estilo().name(), 1, Integer::sum);
				}
			}
			g.setColor(new Color(0xE03C31));
			g.setStroke(new BasicStroke(2));
			for (Explosao e : planta.explosoes()) {
				g.draw(new Ellipse2D.Double((e.x() - e.raio() - x0) * ESCALA, (e.z() - e.raio() - z0) * ESCALA, 2 * e.raio() * ESCALA,
						2 * e.raio() * ESCALA));
			}
		} finally {
			g.dispose();
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("vila", Map.of("x", vila.x(), "z", vila.z(), "raio", vila.raio()));
		json.put("ruas", planta.ruas().size());
		json.put("tipos", tipos);
		json.put("estilos", estilos);
		json.put("explosoes", planta.explosoes().size());
		Path pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
		Files.createDirectories(pasta);
		ImageIO.write(img, "png", pasta.resolve("planta.png").toFile());
		Files.writeString(pasta.resolve("planta.json"), new GsonBuilder().setPrettyPrinting().create().toJson(json), StandardCharsets.UTF_8);
		return String.format("[dd] planta '%s': vila em (%d, %d), raio %d, %d ruas, prédios %s, estilos %s", nome, vila.x(), vila.z(),
				vila.raio(), planta.ruas().size(), tipos, estilos);
	}

	private static Path2D.Double linha(Trecho t, int x0, int z0) {
		Path2D.Double caminho = new Path2D.Double();
		for (int i = 0; i < t.xs().length; i++) {
			double px = (t.xs()[i] - x0) * ESCALA;
			double pz = (t.zs()[i] - z0) * ESCALA;
			if (i == 0) {
				caminho.moveTo(px, pz);
			} else {
				caminho.lineTo(px, pz);
			}
		}
		return caminho;
	}
}
