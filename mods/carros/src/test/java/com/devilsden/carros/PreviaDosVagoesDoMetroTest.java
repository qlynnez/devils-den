package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.devilsden.carros.VagoesDoMetro.Cena;
import com.devilsden.carros.VagoesDoMetro.NoMetro;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Linha;
import com.devilsden.ruinas.estrada.PlanoDoMetro;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Coluna;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Faixa;

/**
 * A PRÉVIA dos trens parados do metrô (M4A1c), sem jogo: para um trem de cada cena (e o tombado), o corte ao longo da via dele (na
 * coluna do eixo da via) e o corte de través no meio do vagão da frente, em PNG: os blocos do plano do metrô pintados pelo
 * material (o lastro e o trilho na altura de verdade) e o volume dos vagões (as caixas da colisão na pose) em vermelho por cima.
 * É para o agente conferir o lugar (o trem no trilho, na plataforma, contra o entulho, fora do trilho); quem aprova é a foto no
 * jogo. Os PNG vão para a pasta da variável DEVILSDEN_PREVIAS, ou para java.io.tmpdir/devilsden-previas-vagoes.
 */
class PreviaDosVagoesDoMetroTest {
	private static final int ESCALA = 10;

	private static Color cor(PlanoDoMetro.Material m) {
		return switch (m) {
			case LASTRO, LASTRO_INCLINADO -> new Color(110, 105, 98);
			case TRILHO -> new Color(150, 85, 45);
			case PARA_CHOQUE -> new Color(190, 50, 40);
			case CALCADA, LAJE_DE_CALCADA -> new Color(185, 180, 170);
			case BORDA -> new Color(210, 185, 60);
			case AZULEJO -> new Color(225, 222, 210);
			case ENTULHO, LAJE_DE_ENTULHO -> new Color(140, 120, 100);
			case LUMINARIA, LUMINARIA_DE_TETO -> new Color(250, 250, 120);
			case ESCADA -> new Color(90, 140, 200);
			case POSTE, VIGA, VERGALHAO -> new Color(70, 60, 60);
			case PAINEL -> new Color(200, 40, 40);
			default -> new Color(150, 150, 145);
		};
	}

	private static long chave(int a, int b) {
		return (long) a << 32 ^ (b & 0xFFFFFFFFL);
	}

	@Test
	void osCortesDeUmTremDeCadaCena() throws IOException {
		String pasta = System.getenv("DEVILSDEN_PREVIAS");
		Path destino = pasta != null ? Path.of(pasta) : Path.of(System.getProperty("java.io.tmpdir"), "devilsden-previas-vagoes");
		Files.createDirectories(destino);
		Map<String, Object[]> escolhidos = new TreeMap<>();
		for (VagoesDoMetroTest.Cidade cd : VagoesDoMetroTest.cidades()) {
			Map<Integer, List<NoMetro>> trens = new TreeMap<>();
			for (NoMetro v : cd.conta().vagoes) {
				trens.computeIfAbsent(v.trem(), k -> new ArrayList<>()).add(v);
			}
			for (List<NoMetro> t : trens.values()) {
				Linha l = cd.metro().linhas().get(t.get(0).linha());
				String nome = t.get(0).cena().name().toLowerCase(java.util.Locale.ROOT) + "_" + l.classe().name().toLowerCase(java.util.Locale.ROOT)
						+ (t.get(0).tombado() ? "_tombado" : "");
				escolhidos.putIfAbsent(nome, new Object[] {cd, t});
			}
		}
		int feitas = 0;
		for (Map.Entry<String, Object[]> e : escolhidos.entrySet()) {
			VagoesDoMetroTest.Cidade cd = (VagoesDoMetroTest.Cidade) e.getValue()[0];
			@SuppressWarnings("unchecked")
			List<NoMetro> t = (List<NoMetro>) e.getValue()[1];
			ImageIO.write(aoLongo(cd.metro(), t), "png", new File(destino.toFile(), "vagoes_" + e.getKey() + "_ao_longo.png"));
			ImageIO.write(atraves(cd.metro(), t, t.get(0)), "png", new File(destino.toFile(), "vagoes_" + e.getKey() + "_atraves.png"));
			feitas++;
		}
		assertTrue(feitas >= Cena.values().length, "as prévias: " + escolhidos.keySet());
		System.out.println("[previa] " + feitas * 2 + " cortes dos trens do metrô em " + destino);
	}

	/** O plano por coluna, lido por chunk. */
	private static final class Plano {
		final PlantaDoMetro m;
		final Map<Long, Map<Long, Coluna>> chunks = new HashMap<>();

		Plano(PlantaDoMetro m) {
			this.m = m;
		}

		/** O sólido do bloco: {de, até} em fração e o material; null, o ar. */
		Object[] bloco(int x, int y, int z) {
			int cx = Math.floorDiv(x, 16);
			int cz = Math.floorDiv(z, 16);
			Coluna col = this.chunks.computeIfAbsent(chave(cx, cz), k -> {
				Map<Long, Coluna> mapa = new HashMap<>();
				for (Coluna c : PlanoDoMetro.doChunk(this.m, cx * 16, cz * 16).colunas()) {
					mapa.put(chave(c.x(), c.z()), c);
				}
				return mapa;
			}).get(chave(x, z));
			if (col == null) {
				return new Object[] {0.0, 1.0, null};
			}
			double[] s = VagoesDoMetro.solido(col, y);
			Faixa ultima = null;
			for (Faixa f : col.faixas()) {
				if (f.y0() <= y && y <= f.y1() && f.material() != PlanoDoMetro.Material.LIMPAR_ACIMA) {
					ultima = f;
				}
			}
			return s == null ? null : new Object[] {s[0], s[1], ultima == null ? null : ultima.material()};
		}
	}

	/** O ponto do mundo fica dentro de algum vagão do trem (as caixas da colisão na pose)? */
	private static boolean noVagao(List<NoMetro> t, double x, double y, double z) {
		for (NoMetro v : t) {
			Carro c = v.carro();
			double[] p = Postura.matriz(c).noModelo(x - c.x(), y - c.chao(), z - c.z());
			for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
				if (p[0] >= k[0] && p[0] <= k[3] && p[1] >= k[1] && p[1] <= k[4] && p[2] >= k[2] && p[2] <= k[5]) {
					return true;
				}
			}
		}
		return false;
	}

	/** O pixel (o bloco do plano e, por cima, o vagão em vermelho). */
	private static int pixel(Plano pl, List<NoMetro> t, double x, double y, double z) {
		Object[] b = pl.bloco((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
		double fr = y - Math.floor(y);
		Color base = new Color(215, 228, 238);
		if (b != null && fr >= (double) b[0] && fr <= (double) b[1]) {
			base = b[2] == null ? new Color(92, 72, 52) : cor((PlanoDoMetro.Material) b[2]);
		}
		if (noVagao(t, x, y, z)) {
			base = new Color((base.getRed() + 2 * 220) / 3, (base.getGreen() + 2 * 40) / 3, (base.getBlue() + 2 * 40) / 3);
		}
		return base.getRGB();
	}

	/** O corte ao longo da via do trem (na coluna do eixo da via), do primeiro ao último vagão e 6 blocos além. */
	private static BufferedImage aoLongo(PlantaDoMetro m, List<NoMetro> t) {
		Linha l = m.linhas().get(t.get(0).linha());
		double s0 = Math.min(t.get(0).s(), t.get(t.size() - 1).s()) - 14;
		double s1 = Math.max(t.get(0).s(), t.get(t.size() - 1).s()) + 14;
		double y0 = Math.floor(l.cotaEm((int) Math.floor(t.get(0).s()))) - 2;
		double y1 = y0 + 10;
		int w = (int) Math.ceil((s1 - s0) * ESCALA);
		int h = (int) Math.ceil((y1 - y0) * ESCALA);
		BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
		Plano pl = new Plano(m);
		double lado = t.get(0).via() + 0.01;
		for (int px = 0; px < w; px++) {
			double s = s0 + (px + 0.5) / ESCALA;
			double[] xz = VagoesDoMetro.mundo(l, s, lado);
			for (int py = 0; py < h; py++) {
				double y = y1 - (py + 0.5) / ESCALA;
				img.setRGB(px, py, pixel(pl, t, xz[0], y, xz[1]));
			}
		}
		return img;
	}

	/** O corte de través no meio do vagão, de −8 a 8 do eixo da avenida. */
	private static BufferedImage atraves(PlantaDoMetro m, List<NoMetro> t, NoMetro v) {
		Linha l = m.linhas().get(v.linha());
		double y0 = Math.floor(l.cotaEm((int) Math.floor(v.s()))) - 2;
		double y1 = y0 + 10;
		int w = 17 * ESCALA;
		int h = (int) Math.ceil((y1 - y0) * ESCALA);
		BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
		Plano pl = new Plano(m);
		for (int px = 0; px < w; px++) {
			double lado = -8.5 + (px + 0.5) / ESCALA;
			double[] xz = VagoesDoMetro.mundo(l, v.s() + 0.01, lado);
			for (int py = 0; py < h; py++) {
				double y = y1 - (py + 0.5) / ESCALA;
				img.setRGB(px, py, pixel(pl, t, xz[0], y, xz[1]));
			}
		}
		return img;
	}
}
