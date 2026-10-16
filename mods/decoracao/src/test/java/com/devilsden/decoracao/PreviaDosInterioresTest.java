package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.TreeMap;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.cidade.Volume;

/**
 * A PRÉVIA dos interiores (a 1ª leva da decoração, 15/10/2026), sem o jogo: a planta baixa de um andar mobiliado de cada ambiente, vista de
 * cima (a parede escura, o vidro azul, o piso bege, as entradas marcadas, a escada vermelha; cada móvel pintado pela cor dele, com o traço da
 * frente; o tombado com um X; a legenda ao lado). É para o agente conferir se o andar lê como o ambiente; quem aprova é a foto no jogo. Os PNG
 * vão para a pasta da variável DEVILSDEN_PREVIAS, ou para java.io.tmpdir/devilsden-previas-decoracao.
 */
class PreviaDosInterioresTest {
	private static final int E = 18;
	private static final Map<Mobilia, Color> CORES = new EnumMap<>(Mobilia.class);

	static {
		Object[][] t = {
				{Mobilia.MESA_DE_ESCRITORIO, 0xA07850}, {Mobilia.MESA_DE_BAIA, 0x8A6A48}, {Mobilia.CADEIRA_GIRATORIA, 0x303034},
				{Mobilia.ARQUIVO_DE_ACO, 0xB8AA88}, {Mobilia.BEBEDOURO_DE_GALAO, 0x90B8D0}, {Mobilia.COPIADORA, 0xD0C8A8},
				{Mobilia.VASO_DE_PLANTA_SECA, 0x6A5030}, {Mobilia.QUADRO_BRANCO, 0xF0F0F0}, {Mobilia.PAPELADA, 0xE8E4C8},
				{Mobilia.BALCAO, 0xB08A5A}, {Mobilia.BALCAO_COM_CAIXA, 0x7A5A30}, {Mobilia.PRATELEIRA_DE_PAREDE, 0x707478},
				{Mobilia.FREEZER_HORIZONTAL, 0xD8E0E8}, {Mobilia.GELADEIRA_DE_BEBIDAS, 0xC03030}, {Mobilia.ENGRADADOS, 0xD0A030},
				{Mobilia.BANQUINHO, 0x9A8A70}, {Mobilia.GONDOLA, 0x4A70B0}, {Mobilia.CAIXA_DE_MERCADO, 0x202020},
				{Mobilia.CARRINHO_DE_COMPRAS, 0xA0A8B0}, {Mobilia.CESTA, 0xE04040}, {Mobilia.BANCA_DE_CAIXOTES, 0x50A040},
				{Mobilia.PRATELEIRA_DE_REMEDIOS, 0xE0E8F0}, {Mobilia.BALANCA_DE_FARMACIA, 0x90A0A0}, {Mobilia.CADEIRA_DE_ESPERA, 0x2C5AA0},
				{Mobilia.CAMA_HOSPITALAR, 0x58A0A8}, {Mobilia.CADEIRA_DE_RODAS, 0x404850}, {Mobilia.SUPORTE_DE_SORO, 0xC8C8D0},
				{Mobilia.BIOMBO, 0x80C0B0}, {Mobilia.ARMARIO_DE_REMEDIOS, 0xF8F8F8}, {Mobilia.CARRINHO_DE_EMERGENCIA, 0xB02020},
				{Mobilia.CILINDRO_DE_OXIGENIO, 0x306040}, {Mobilia.MONITOR_HOSPITALAR, 0xC8B890}, {Mobilia.BANCO_DE_PRACA, 0x6A4A2A},
				{Mobilia.LIXEIRA_DE_POSTE, 0xE07020}, {Mobilia.BALANCO, 0x3050A0}, {Mobilia.ESCORREGADOR, 0xE0C030},
				{Mobilia.GANGORRA, 0xA06A40}, {Mobilia.MESA_DE_JOGOS, 0x909090}, {Mobilia.BEBEDOURO_SECO, 0xB0B0A8}};
		for (Object[] l : t) {
			CORES.put((Mobilia) l[0], new Color((Integer) l[1]));
		}
	}

	private static Path pasta() throws IOException {
		String e = System.getenv("DEVILSDEN_PREVIAS");
		Path p = e != null ? Path.of(e) : Path.of(System.getProperty("java.io.tmpdir"), "devilsden-previas-decoracao");
		Files.createDirectories(p);
		return p;
	}

	@Test
	void cadaMovelTemCor() {
		for (Mobilia m : Mobilia.values()) {
			assertTrue(CORES.containsKey(m), m + " sem cor na prévia");
		}
	}

	/** O prédio do tipo com mais móveis entre uns sorteados (o estado alto: a prévia mostra a receita cheia). */
	private static Predio escolher(Tipo tipo, long semente) {
		SplittableRandom r = new SplittableRandom(semente);
		Predio melhor = null;
		int mais = -1;
		for (int k = 0; k < 12; k++) {
			Predio p = InterioresTest.predio(tipo, r);
			p = new Predio(p.tipo(), p.x0(), p.z0(), p.x1(), p.z1(), p.andares(), p.piso(), p.estilo(), p.frente(), 0.75 + 0.2 * r.nextDouble(),
					p.semente());
			int n = Interiores.de(p, Arquiteto.projetar(p, List.of())).size();
			if (n > mais) {
				mais = n;
				melhor = p;
			}
		}
		return melhor;
	}

	@Test
	void asPlantasBaixasDeCadaAmbiente() throws IOException {
		Object[][] casos = {{"mercado", Tipo.MERCADO, 1}, {"farmacia", Tipo.FARMACIA, 1}, {"vendinha", Tipo.LOJA, 1}, {"conveniencia", Tipo.CONVENIENCIA, 1},
				{"hospital_terreo", Tipo.HOSPITAL, 1}, {"hospital_quartos", Tipo.HOSPITAL, 5}, {"escritorio", Tipo.TORRE, 5}, {"parque", Tipo.PARQUE, 1},
				{"praca", Tipo.PRACA, 1}};
		Path saida = pasta();
		int feitas = 0;
		for (Object[] caso : casos) {
			Predio p = escolher((Tipo) caso[1], 4242 + feitas);
			Volume v = Arquiteto.projetar(p, List.of());
			int y = (Integer) caso[2];
			List<Interiores.Movel> moveis = new ArrayList<>();
			for (Interiores.Movel m : Interiores.de(p, v)) {
				if (m.y() - p.piso() == y) {
					moveis.add(m);
				}
			}
			ImageIO.write(desenhar(p, v, y, moveis, (String) caso[0]), "png", saida.resolve("decoracao_" + caso[0] + ".png").toFile());
			feitas++;
		}
		System.out.println("[PreviaDosInterioresTest] " + feitas + " plantas em " + saida);
	}

	private static BufferedImage desenhar(Predio p, Volume v, int y, List<Interiores.Movel> moveis, String titulo) {
		int legenda = 230;
		BufferedImage img = new BufferedImage(v.largura * E + legenda + 20, Math.max(v.profundidade * E + 40, 400), BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setColor(new Color(0x2A2A2A));
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		boolean aoAr = Ambiente.doTipo(p.tipo()) == Ambiente.PRACA;
		List<Comodos.Comodo> comodos = aoAr ? Comodos.aoAr(v) : Comodos.de(v);
		for (int x = 0; x < v.largura; x++) {
			for (int z = 0; z < v.profundidade; z++) {
				Peca aqui = v.em(x, y, z);
				Peca baixo = v.em(x, y - 1, z);
				Color c;
				if (aqui.escada()) {
					c = new Color(0xB04040);
				} else if (aqui == Peca.VIDRO_X || aqui == Peca.VIDRO_Z || aqui == Peca.VIDRO_QUEBRADO_X || aqui == Peca.VIDRO_QUEBRADO_Z
						|| aqui == Peca.VIDRO_FUME) {
					c = new Color(0x7AA8C8);
				} else if (aqui == Peca.TRONCO) {
					c = new Color(0x4A3A2A);
				} else if (aqui.solida()) {
					c = aqui == Peca.ENTULHO || aqui == Peca.ENTULHO_LAJE ? new Color(0x7A6A5A) : new Color(0x505050);
				} else if (baixo == Peca.CHAO) {
					c = new Color(0x8A7A50);
				} else if (baixo.solida()) {
					c = new Color(0xD8CCB0);
				} else {
					c = new Color(0x1A1A1A);
				}
				g.setColor(c);
				g.fillRect(x * E, z * E, E, E);
			}
		}
		for (Comodos.Comodo c : comodos) {
			if (c.y != y) {
				continue;
			}
			for (int i : c.celulas) {
				if (c.entrada[i]) {
					g.setColor(new Color(0x60C060));
					g.fillRect((i % c.largura) * E + E / 2 - 2, (i / c.largura) * E + E / 2 - 2, 4, 4);
				}
			}
		}
		Map<Mobilia, Integer> conta = new TreeMap<>();
		g.setStroke(new BasicStroke(2));
		for (Interiores.Movel m : moveis) {
			int x = (m.x() - p.x0()) * E;
			int z = (m.z() - p.z0()) * E;
			g.setColor(CORES.get(m.mobilia()));
			g.fillRect(x + 2, z + 2, E - 4, E - 4);
			g.setColor(Color.BLACK);
			int cx = x + E / 2;
			int cz = z + E / 2;
			g.drawLine(cx, cz, cx + Comodos.DX[m.rumo()] * (E / 2 - 1), cz + Comodos.DZ[m.rumo()] * (E / 2 - 1));
			if (m.estado() == Mobilia.Estado.TOMBADO) {
				g.setColor(new Color(0xFF3030));
				g.drawLine(x + 3, z + 3, x + E - 3, z + E - 3);
				g.drawLine(x + E - 3, z + 3, x + 3, z + E - 3);
			}
			conta.merge(m.mobilia(), 1, Integer::sum);
		}
		g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
		int lx = v.largura * E + 12;
		int ly = 16;
		g.setColor(Color.WHITE);
		g.drawString(titulo + " (" + p.tipo() + ", y " + y + ", estado " + String.format("%.2f", p.estado()) + ")", lx, ly);
		ly += 18;
		for (Map.Entry<Mobilia, Integer> e : conta.entrySet()) {
			g.setColor(CORES.get(e.getKey()));
			g.fillRect(lx, ly - 10, 12, 12);
			g.setColor(Color.WHITE);
			g.drawString(e.getKey().id() + " x" + e.getValue(), lx + 18, ly);
			ly += 16;
		}
		g.dispose();
		return img;
	}
}
