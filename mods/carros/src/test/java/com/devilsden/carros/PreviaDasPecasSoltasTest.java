package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A PRÉVIA DE CIMA DAS PEÇAS SOLTAS (16/10/2026, JuntoDosCarros): sem jogo, os carros que ganharam peças nas rodovias e nas ruas da
 * metrópole sintética do JuntoDosCarrosTest, vistos de cima, um quadro de 14 x 14 blocos por carro: o chão da conta (a pista, o
 * acostamento, a calçada, mais claro quanto mais alto; o fundo onde não há estrada), o carro (o retângulo da sombra dele na cor dele, a
 * frente marcada) e as peças postas (o retângulo de cada uma, pela cor do tipo, com a letra: R a roda, P a porta, C o capô, B o
 * para-choque, M as miudezas, G a roda grande). É para o agente olhar a distância e o arranjo; quem aprova é a foto no jogo. O PNG vai
 * para DEVILSDEN_PREVIAS (ou a pasta temporária, devilsden-previas-pecas).
 */
class PreviaDasPecasSoltasTest {
	private static final int ESCALA = 22;
	private static final int QUADRO = 14;
	private static final Map<TipoDeCarro, Color> CORES = Map.of(TipoDeCarro.PECA_RODA_DE_CARRO, new Color(30, 30, 30), TipoDeCarro.PECA_RODA,
			new Color(10, 10, 10), TipoDeCarro.PECA_PORTA_DE_CARRO, new Color(200, 60, 40), TipoDeCarro.PECA_CAPO, new Color(60, 110, 200),
			TipoDeCarro.PECA_PARA_CHOQUE, new Color(120, 60, 160), TipoDeCarro.PECA_MIUDEZAS, new Color(90, 190, 200),
			// 17/10/2026 (a atualização de variação): a frente arrancada, o radiador e as engrenagens
			TipoDeCarro.PECA_FRENTE_DE_CARRO, new Color(220, 150, 40), TipoDeCarro.PECA_RADIADOR, new Color(150, 150, 140), TipoDeCarro.PECA_ENGRENAGENS,
			new Color(80, 80, 70));
	private static final Map<TipoDeCarro, String> LETRAS = Map.of(TipoDeCarro.PECA_RODA_DE_CARRO, "R", TipoDeCarro.PECA_RODA, "G",
			TipoDeCarro.PECA_PORTA_DE_CARRO, "P", TipoDeCarro.PECA_CAPO, "C", TipoDeCarro.PECA_PARA_CHOQUE, "B", TipoDeCarro.PECA_MIUDEZAS, "M",
			TipoDeCarro.PECA_FRENTE_DE_CARRO, "F", TipoDeCarro.PECA_RADIADOR, "D", TipoDeCarro.PECA_ENGRENAGENS, "E");

	private record Cena(Trecho t, Carro carro, List<Carro> vizinhos, List<Carro> pecas) {
	}

	@Test
	void desenhaOsCarrosComAsPecasDeCima() throws IOException {
		Povoados sal = new Povoados(91, (x, z) -> false);
		Greide g = new Greide((x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
		Desgaste d = new Desgaste(sal);
		List<Trecho> trechos = new ArrayList<>();
		for (int i = 0; i < 10; i++) {
			trechos.add(sal.trecho(new Povoado(Povoados.Tipo.VILA, 8000 + i * 3000, -6000 + i * 900, 120, 3 + i),
					new Povoado(Povoados.Tipo.VILA, 8000 + i * 3000 + 2600, -6000 + i * 900 + 1900, 120, 40 + i)));
		}
		Povoado metro = new Povoado(Povoados.Tipo.METROPOLE, 5000, -3000, 460, 777);
		trechos.addAll(PlantaDaMetropole.de(metro, sal, g, List.of(), new double[] {25, 25, 25, 25}).ruas());
		List<Cena> cenas = new ArrayList<>();
		Set<TipoDeCarro> vistos = new HashSet<>();
		for (Trecho t : trechos) {
			List<Carro> carros = t.rua() ? Frota.sortear(t, g, d, new Frota.Cidade(metro.semente(), true)) : Frota.sortear(t, g, d);
			List<JuntoDosCarros.Solta> candidatos = new ArrayList<>();
			for (Carro c : carros) {
				candidatos.addAll(JuntoDosCarros.doCarro(c));
			}
			Set<Long> dosCarros = new HashSet<>();
			for (Carro c : carros) {
				for (Pegada.Celula cel : Pegada.celulas(c)) {
					dosCarros.add(JuntoDosCarros.chave(cel.x(), cel.y(), cel.z()));
				}
			}
			JuntoDosCarros.Chao chao = new JuntoDosCarros.Chao() {
				@Override
				public double topo(int bx, int bz, double perto) {
					return Frota.apoioDaRoda(t, g, d, bx + 0.5, bz + 0.5);
				}

				@Override
				public boolean livre(int x, int y, int z) {
					return !dosCarros.contains(JuntoDosCarros.chave(x, y, z));
				}
			};
			Set<Long> chunks = new LinkedHashSet<>();
			for (JuntoDosCarros.Solta s : candidatos) {
				for (Carro p : s.lugares()) {
					chunks.add(((long) ((int) Math.floor(p.x()) >> 4) << 32) ^ (((int) Math.floor(p.z()) >> 4) & 0xFFFFFFFFL));
				}
			}
			List<Carro> postas = new ArrayList<>();
			for (long ch : chunks) {
				postas.addAll(JuntoDosCarros.noChunk(candidatos, carros, (int) (ch >> 32) << 4, (int) ch << 4, chao));
			}
			for (Carro c : carros) {
				Set<Long> dele = new HashSet<>();
				for (JuntoDosCarros.Solta s : JuntoDosCarros.doCarro(c)) {
					dele.add(s.primeiro().semente());
				}
				List<Carro> suas = new ArrayList<>();
				for (Carro p : postas) {
					if (dele.contains(p.semente())) {
						suas.add(p);
					}
				}
				boolean novo = false;
				for (Carro p : suas) {
					novo |= !vistos.contains(p.tipo());
				}
				if (!suas.isEmpty() && (novo || cenas.size() < 6 || suas.size() > 1 && cenas.size() < 12)) {
					vistos.addAll(suas.stream().map(Carro::tipo).toList());
					cenas.add(new Cena(t, c, carros, suas));
				}
			}
		}
		assertTrue(!cenas.isEmpty(), "nenhum carro com peça");
		int n = Math.min(cenas.size(), 12);
		int colunas = 4;
		int linhas = (n + colunas - 1) / colunas;
		int lado = QUADRO * ESCALA;
		BufferedImage img = new BufferedImage(colunas * (lado + 8) + 8, linhas * (lado + 26) + 8, BufferedImage.TYPE_INT_RGB);
		Graphics2D gr = img.createGraphics();
		gr.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		gr.setColor(new Color(0xE8E4D8));
		gr.fillRect(0, 0, img.getWidth(), img.getHeight());
		gr.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
		for (int i = 0; i < n; i++) {
			Cena cena = cenas.get(i);
			int ox = 8 + (i % colunas) * (lado + 8);
			int oy = 26 + (i / colunas) * (lado + 26);
			double x0 = Math.floor(cena.carro().x()) - QUADRO / 2.0;
			double z0 = Math.floor(cena.carro().z()) - QUADRO / 2.0;
			for (int bx = 0; bx < QUADRO; bx++) {
				for (int bz = 0; bz < QUADRO; bz++) {
					double h = Frota.apoioDaRoda(cena.t(), g, d, x0 + bx + 0.5, z0 + bz + 0.5);
					int v = Double.isNaN(h) ? -1 : (int) Math.round((h - cena.carro().chao()) * 2);
					Color cor = v < -4 ? new Color(0xC8B48C) : Double.isNaN(h) ? new Color(0xD8CCB0)
							: new Color(Math.max(0, Math.min(255, 96 + v * 22)), Math.max(0, Math.min(255, 96 + v * 22)), Math.max(0, Math.min(255, 102 + v * 22)));
					gr.setColor(cor);
					gr.fillRect(ox + bx * ESCALA, oy + bz * ESCALA, ESCALA, ESCALA);
				}
			}
			gr.setColor(new Color(0, 0, 0, 40));
			for (int k = 0; k <= QUADRO; k++) {
				gr.drawLine(ox + k * ESCALA, oy, ox + k * ESCALA, oy + lado);
				gr.drawLine(ox, oy + k * ESCALA, ox + lado, oy + k * ESCALA);
			}
			for (Carro v : cena.vizinhos()) {
				if (Math.abs(v.x() - cena.carro().x()) < QUADRO && Math.abs(v.z() - cena.carro().z()) < QUADRO) {
					desenhar(gr, JuntoDosCarros.Retangulo.de(v), x0, z0, ox, oy, new Color(v.cor()), v == cena.carro() ? "" : null);
				}
			}
			for (Carro p : cena.pecas()) {
				desenhar(gr, JuntoDosCarros.Retangulo.de(p), x0, z0, ox, oy, CORES.getOrDefault(p.tipo(), Color.MAGENTA), LETRAS.getOrDefault(p.tipo(), "?"));
			}
			Carro c = cena.carro();
			gr.setColor(Color.BLACK);
			gr.drawString(String.format("%s rodas %d porta %d vidro %d %s", c.tipo().nome(), c.rodas(), c.portaFaltando(), c.vidro(),
					cena.t().rua() ? "rua" : "rodovia"), ox, oy - 6);
		}
		gr.dispose();
		String e = System.getenv("DEVILSDEN_PREVIAS");
		Path pasta = e != null ? Path.of(e) : Path.of(System.getProperty("java.io.tmpdir"), "devilsden-previas-pecas");
		Files.createDirectories(pasta);
		Path arquivo = pasta.resolve("pecas_soltas_de_cima.png");
		ImageIO.write(img, "png", arquivo.toFile());
		System.out.println("[medida] a prévia de cima das peças soltas: " + arquivo + " (" + n + " carros)");
	}

	/** O retângulo no quadro (a frente marcada com um traço; 'letra' null: o vizinho, só o contorno). */
	private static void desenhar(Graphics2D gr, JuntoDosCarros.Retangulo k, double x0, double z0, int ox, int oy, Color cor, String letra) {
		double[][] cs = {{k.a0(), k.b0()}, {k.a1(), k.b0()}, {k.a1(), k.b1()}, {k.a0(), k.b1()}};
		Polygon p = new Polygon();
		for (double[] c : cs) {
			double x = k.cx() + k.fx() * c[0] + k.dx() * c[1];
			double z = k.cz() + k.fz() * c[0] + k.dz() * c[1];
			p.addPoint(ox + (int) Math.round((x - x0) * ESCALA), oy + (int) Math.round((z - z0) * ESCALA));
		}
		if (letra != null) {
			gr.setColor(cor);
			gr.fillPolygon(p);
		}
		gr.setColor(Color.BLACK);
		gr.setStroke(new BasicStroke(letra == null ? 1 : 2));
		gr.drawPolygon(p);
		double mx = k.cx() + k.fx() * (k.a0() + k.a1()) / 2 + k.dx() * (k.b0() + k.b1()) / 2;
		double mz = k.cz() + k.fz() * (k.a0() + k.a1()) / 2 + k.dz() * (k.b0() + k.b1()) / 2;
		int px = ox + (int) Math.round((mx - x0) * ESCALA);
		int pz = oy + (int) Math.round((mz - z0) * ESCALA);
		if (letra != null && letra.isEmpty()) {
			// o carro: a frente
			double fx = mx + k.fx() * k.a1() * 0.8;
			double fz = mz + k.fz() * k.a1() * 0.8;
			gr.setColor(Color.WHITE);
			gr.drawLine(px, pz, ox + (int) Math.round((fx - x0) * ESCALA), oy + (int) Math.round((fz - z0) * ESCALA));
		} else if (letra != null) {
			gr.setColor(Color.WHITE);
			gr.drawString(letra, px - 4, pz + 5);
		}
	}
}
