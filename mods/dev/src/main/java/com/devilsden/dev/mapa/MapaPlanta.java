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
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Rotatoria;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;
import com.google.gson.GsonBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * A planta da vila (ou, desde o M3c3, da metrópole) mais perto de quem chamou, SEM gerar terreno (M3b): as ruas, a praça, os lotes
 * coloridos pelo tipo de prédio (cada estabelecimento do M3c2 com a sua cor), as explosões e as
 * rodovias que chegam; desde o M4A1c, o metrô da metrópole por cima (as linhas, as estações, os acessos e os
 * desabamentos). Serve para acertar o traçado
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
			Map.entry(Predio.Tipo.GALPAO, 0x6E7882), Map.entry(Predio.Tipo.TORRE, 0x5AA0E6), Map.entry(Predio.Tipo.EDIFICIO, 0xA0A0C8),
			Map.entry(Predio.Tipo.ESTACIONAMENTO, 0x505050), Map.entry(Predio.Tipo.PARQUE, 0x6E8C4E), Map.entry(Predio.Tipo.ROTATORIA, 0xE6E6E6),
			// o comércio (17/10/2026): o banco, a oficina mecânica e a feira
			Map.entry(Predio.Tipo.BANCO, 0x1E3CC8), Map.entry(Predio.Tipo.OFICINA, 0xB4501E), Map.entry(Predio.Tipo.FEIRA, 0xF0A000));

	private MapaPlanta() {
	}

	public static String executar(CommandSourceStack fonte, String nome) throws IOException {
		ServerLevel level = fonte.getLevel();
		Rodovias rodovias = Rodovias.de(level);
		BlockPos aqui = BlockPos.containing(fonte.getPosition());
		Povoado vila = null;
		for (Povoado no : rodovias.povoados().nosPerto(aqui.getX(), aqui.getZ(), 3)) {
			boolean povoado = no.tipo() == Povoados.Tipo.VILA || no.tipo() == Povoados.Tipo.METROPOLE;
			if (povoado && (vila == null || no.distancia(aqui.getX(), aqui.getZ()) < vila.distancia(aqui.getX(), aqui.getZ()))) {
				vila = no;
			}
		}
		if (vila == null) {
			return "[dd] nenhuma vila nem metrópole por perto";
		}
		java.util.List<Trecho> ruas;
		java.util.List<Predio> predios;
		java.util.List<Explosao> explosoesDaPlanta;
		if (vila.tipo() == Povoados.Tipo.METROPOLE) {
			PlantaDaMetropole pm = rodovias.plantaDaMetropole(vila);
			ruas = pm.ruas();
			predios = pm.predios();
			explosoesDaPlanta = pm.explosoes();
		} else {
			PlantaDaVila pv = rodovias.planta(vila);
			ruas = pv.ruas();
			predios = pv.predios();
			explosoesDaPlanta = pv.explosoes();
		}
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
				// a rodovia que chega numa metrópole termina na primeira rua dela (M3c3)
				double[] dePe = rodovias.faixaConstruida(t, x0, z0, x0 + lado, z0 + lado);
				g.draw(dePe == null ? linha(t, x0, z0) : linha(t, x0, z0, dePe[0], dePe[1]));
			}
			// as ruas (9 com a calçada, 5 de asfalto) e as avenidas (15 e 11, com o canteiro de 3)
			g.setColor(new Color(0x6E6A64));
			for (Trecho rua : ruas) {
				g.setStroke(new BasicStroke((rua.via() == Via.AVENIDA ? 15 : 9) * ESCALA, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));
				g.draw(linha(rua, x0, z0));
			}
			g.setColor(new Color(0x26231F));
			for (Trecho rua : ruas) {
				g.setStroke(new BasicStroke((rua.via() == Via.AVENIDA ? 11 : 5) * ESCALA, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));
				g.draw(linha(rua, x0, z0));
			}
			g.setColor(new Color(0x6E6A64));
			g.setStroke(new BasicStroke(3 * ESCALA, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));
			for (Trecho rua : ruas) {
				if (rua.via() == Via.AVENIDA) {
					g.draw(linha(rua, x0, z0));
				}
			}
			for (Predio p : predios) {
				g.setColor(new Color(CORES.getOrDefault(p.tipo(), 0x8E7A5A)));
				g.fillRect((p.x0() - x0) * ESCALA, (p.z0() - z0) * ESCALA, (p.x1() - p.x0() + 1) * ESCALA, (p.z1() - p.z0() + 1) * ESCALA);
				g.setColor(new Color(0x1A1A1A));
				g.setStroke(new BasicStroke(1));
				g.drawRect((p.x0() - x0) * ESCALA, (p.z0() - z0) * ESCALA, (p.x1() - p.x0() + 1) * ESCALA - 1, (p.z1() - p.z0() + 1) * ESCALA - 1);
				tipos.merge(p.tipo().name(), 1, Integer::sum);
				if (p.tipo() != Predio.Tipo.PRACA && p.tipo() != Predio.Tipo.ROTATORIA) {
					estilos.merge(p.estilo().name(), 1, Integer::sum);
				}
			}
			g.setColor(new Color(0xE03C31));
			g.setStroke(new BasicStroke(2));
			for (Explosao e : explosoesDaPlanta) {
				g.draw(new Ellipse2D.Double((e.x() - e.raio() - x0) * ESCALA, (e.z() - e.raio() - z0) * ESCALA, 2 * e.raio() * ESCALA,
						2 * e.raio() * ESCALA));
			}
			if (vila.tipo() == Povoados.Tipo.METROPOLE) {
				rotatoria(g, rodovias.plantaDaMetropole(vila).rotatoria(), x0, z0);
				metro(g, rodovias.plantaDaMetropole(vila).metro(), x0, z0);
			}
		} finally {
			g.dispose();
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("vila", Map.of("x", vila.x(), "z", vila.z(), "raio", vila.raio(), "tipo", vila.tipo().name().toLowerCase(java.util.Locale.ROOT)));
		json.put("ruas", ruas.size());
		json.put("avenidas", ruas.stream().filter(t -> t.via() == Via.AVENIDA).count());
		json.put("tipos", tipos);
		json.put("estilos", estilos);
		json.put("explosoes", explosoesDaPlanta.size());
		Path pasta = fonte.getServer().getServerDirectory().toPath().resolve("saida").resolve(nome);
		Files.createDirectories(pasta);
		ImageIO.write(img, "png", pasta.resolve("planta.png").toFile());
		Files.writeString(pasta.resolve("planta.json"), new GsonBuilder().setPrettyPrinting().create().toJson(json), StandardCharsets.UTF_8);
		return String.format("[dd] planta '%s': %s em (%d, %d), raio %d, %d ruas, prédios %s, estilos %s", nome,
				vila.tipo().name().toLowerCase(java.util.Locale.ROOT), vila.x(), vila.z(), vila.raio(), ruas.size(), tipos, estilos);
	}

	/** A rotatória do centro (07/10/2026): o anel de asfalto (cinza escuro), a ilha (o verde seco) e a calçada de fora. */
	private static void rotatoria(Graphics2D g, Rotatoria r, int x0, int z0) {
		if (r == null) {
			return;
		}
		double cx = r.cx() + 0.5 - x0;
		double cz = r.cz() + 0.5 - z0;
		int[][] aneis = {{r.calcada(), 0xBEBEBE}, {r.pista(), 0x3A3A3C}, {r.ilha(), 0x8C8A5A}};
		for (int[] a : aneis) {
			double raio = a[0] + 0.5;
			g.setColor(new Color(a[1]));
			g.fill(new Ellipse2D.Double((cx - raio) * ESCALA, (cz - raio) * ESCALA, 2 * raio * ESCALA, 2 * raio * ESCALA));
		}
		Predio centro = r.centro();
		g.setColor(new Color(0xE6E6E6));
		g.fillRect((centro.x0() - x0) * ESCALA, (centro.z0() - z0) * ESCALA, (centro.x1() - centro.x0() + 1) * ESCALA,
				(centro.z1() - centro.z0() + 1) * ESCALA);
	}

	/**
	 * O metrô por cima da planta (M4A1c): cada linha na cor dela (cheia na rasa, tracejada na funda), as caixas das estações
	 * (com a borda branca na baldeação), os lotes dos acessos em branco e os desabamentos (o afundamento, um círculo).
	 */
	private static void metro(Graphics2D g, PlantaDoMetro m, int x0, int z0) {
		if (m == null) {
			return;
		}
		int[] cores = {0xD23C32, 0x3C78DC, 0x46B45A, 0xF0C83C};
		for (PlantaDoMetro.Linha l : m.linhas()) {
			g.setColor(new Color(cores[l.cor() & 3]));
			g.setStroke(l.classe() == PlantaDoMetro.Classe.RASA ? new BasicStroke(3 * ESCALA)
					: new BasicStroke(3 * ESCALA, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[] {6 * ESCALA, 3 * ESCALA}, 0));
			g.drawLine((l.x(l.de(), 0) - x0) * ESCALA, (l.z(l.de(), 0) - z0) * ESCALA, (l.x(l.ate(), 0) - x0) * ESCALA, (l.z(l.ate(), 0) - z0) * ESCALA);
		}
		g.setStroke(new BasicStroke(2));
		for (PlantaDoMetro.Estacao e : m.estacoes()) {
			PlantaDoMetro.Linha l = m.linhas().get(e.linha());
			int xa = Math.min(l.x(e.s() - PlantaDoMetro.MEIA_CAIXA, -8), l.x(e.s() + PlantaDoMetro.MEIA_CAIXA, 8));
			int za = Math.min(l.z(e.s() - PlantaDoMetro.MEIA_CAIXA, -8), l.z(e.s() + PlantaDoMetro.MEIA_CAIXA, 8));
			int xb = Math.max(l.x(e.s() - PlantaDoMetro.MEIA_CAIXA, -8), l.x(e.s() + PlantaDoMetro.MEIA_CAIXA, 8));
			int zb = Math.max(l.z(e.s() - PlantaDoMetro.MEIA_CAIXA, -8), l.z(e.s() + PlantaDoMetro.MEIA_CAIXA, 8));
			g.setColor(new Color(cores[l.cor() & 3]));
			g.fillRect((xa - x0) * ESCALA, (za - z0) * ESCALA, (xb - xa + 1) * ESCALA, (zb - za + 1) * ESCALA);
			g.setColor(e.baldeacao() ? Color.WHITE : new Color(0x1A1A1A));
			g.drawRect((xa - x0) * ESCALA, (za - z0) * ESCALA, (xb - xa + 1) * ESCALA, (zb - za + 1) * ESCALA);
		}
		g.setColor(Color.WHITE);
		for (int[] r : m.reservas()) {
			g.fillRect((r[0] - x0) * ESCALA, (r[1] - z0) * ESCALA, (r[2] - r[0] + 1) * ESCALA, (r[3] - r[1] + 1) * ESCALA);
		}
		g.setColor(new Color(0xFF8C00));
		for (PlantaDoMetro.Desabamento d : m.desabamentos()) {
			PlantaDoMetro.Linha l = m.linhas().get(d.linha());
			int x = l.x(d.meio(), 0) - x0;
			int z = l.z(d.meio(), 0) - z0;
			if (d.tipo() == PlantaDoMetro.TipoDeDesabamento.AFUNDAMENTO) {
				g.draw(new Ellipse2D.Double((x - 6) * ESCALA, (z - 6) * ESCALA, 12 * ESCALA, 12 * ESCALA));
			} else {
				g.drawLine((x - 5) * ESCALA, (z - 5) * ESCALA, (x + 5) * ESCALA, (z + 5) * ESCALA);
				g.drawLine((x - 5) * ESCALA, (z + 5) * ESCALA, (x + 5) * ESCALA, (z - 5) * ESCALA);
			}
		}
	}

	/** Só o pedaço do trecho entre as estações 'de' e 'ate'. */
	private static Path2D.Double linha(Trecho t, int x0, int z0, double de, double ate) {
		Path2D.Double caminho = new Path2D.Double();
		double[] inicio = Povoados.pontoNaEstacao(t, de);
		caminho.moveTo((inicio[0] - x0) * ESCALA, (inicio[1] - z0) * ESCALA);
		for (int i = 0; i < t.xs().length; i++) {
			if (t.s()[i] > de && t.s()[i] < ate) {
				caminho.lineTo((t.xs()[i] - x0) * ESCALA, (t.zs()[i] - z0) * ESCALA);
			}
		}
		double[] fim = Povoados.pontoNaEstacao(t, ate);
		caminho.lineTo((fim[0] - x0) * ESCALA, (fim[1] - z0) * ESCALA);
		return caminho;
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
