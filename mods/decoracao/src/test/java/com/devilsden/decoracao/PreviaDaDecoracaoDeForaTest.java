package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.industria.Desenhos;
import com.devilsden.ruinas.industria.Industrias.TipoDePlanta;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.militar.Bases.Porte;
import com.devilsden.ruinas.militar.DesenhosDaBase;

/**
 * A PRÉVIA da decoração de fora (a decoração parte 3, a frente 1F, 18/10/2026), sem o jogo: a planta baixa de cada parte com interior de 3
 * bases (o posto, o batalhão, a base aérea) e da usinagem de 2 metalúrgicas (o metrô espera a base 10 da 1R), vista de cima (a parede
 * escura, o piso bege, cada móvel na cor dele com o traço da frente; o armário de armas aberto em vermelho vivo; o tombado com o X; o de
 * parede com o anel). É para o agente conferir se a sala lê como o ambiente; quem aprova é a foto no jogo. Os PNG vão para a pasta da
 * variável DEVILSDEN_PREVIAS, ou para java.io.tmpdir/devilsden-previas-decoracao-fora.
 */
class PreviaDaDecoracaoDeForaTest {
	private static final int E = 12;
	private static final Map<Mobilia, Color> CORES = new EnumMap<>(Mobilia.class);

	static {
		Object[][] t = {{Mobilia.BELICHE, 0x4A6A40}, {Mobilia.ARMARIO_DE_ACO, 0x8890A0}, {Mobilia.ARMARIO_DE_ARMAS, 0x2E5A36},
				{Mobilia.PRATELEIRA_PORTA_PALLET, 0xC07020}, {Mobilia.CAIXA_DE_PAPELAO, 0xB89060}, {Mobilia.TAMBOR, 0x3060A0},
				{Mobilia.BANCADA_DE_FERRAMENTAS, 0x806040}, {Mobilia.TORNO_MECANICO, 0x4A6A50}, {Mobilia.QUADRO_ELETRICO, 0x606870},
				{Mobilia.MESA_DE_ESCRITORIO, 0xA07850}, {Mobilia.CADEIRA_GIRATORIA, 0x303034}, {Mobilia.PAINEL_DE_CONTROLE, 0x9AA090},
				{Mobilia.LATINHA, 0xD02020}, {Mobilia.GARRAFA_PET, 0x80D0C0}, {Mobilia.REVISTAS, 0xE040A0}, {Mobilia.JORNAL_NO_CHAO, 0xE8E4D0},
				{Mobilia.JORNAL_ENROLADO, 0xD8D0B0}, {Mobilia.LIXO_ESPALHADO, 0x706050}, {Mobilia.PAPELADA, 0xF0F0E0}, {Mobilia.SACOLA_RASGADA, 0xE0E0F0},
				{Mobilia.MESA_DE_JANTAR, 0x9A7048}, {Mobilia.CADEIRA_DE_MADEIRA, 0x6A4A2A}, {Mobilia.EXTINTOR, 0xFF2020}, {Mobilia.RELOGIO_DE_PAREDE, 0xFFFFFF},
				{Mobilia.MESA_DE_REFEITORIO, 0xA08868}, {Mobilia.CARRINHO_DE_FERRAMENTAS, 0xC03030}, {Mobilia.COMPRESSOR_DE_AR, 0xE0A020},
				{Mobilia.PILHA_DE_PNEUS, 0x202020}, {Mobilia.PNEU_SOLTO, 0x383838}, {Mobilia.CAPACETES_NO_GANCHO, 0xF0D040}, {Mobilia.ENGRADADOS, 0xD0A030}};
		for (Object[] e : t) {
			CORES.put((Mobilia) e[0], new Color((Integer) e[1]));
		}
	}

	private static Color cor(Mobilia m) {
		Color c = CORES.get(m);
		if (c != null) {
			return c;
		}
		int h = m.name().hashCode();
		return new Color(80 + (h & 0x7F), 80 + (h >> 8 & 0x7F), 80 + (h >> 16 & 0x7F));
	}

	private static Path pasta() throws IOException {
		String p = System.getenv("DEVILSDEN_PREVIAS");
		Path d = p != null ? Path.of(p) : Path.of(System.getProperty("java.io.tmpdir"), "devilsden-previas-decoracao-fora");
		Files.createDirectories(d);
		return d;
	}

	/** Um quadro: o retângulo (u0, v0)-(u1, v1) da obra no y do ar, com os móveis daquele y. */
	private record Quadro(String titulo, Volume v, int u0, int v0, int y, List<Interiores.Movel> moveis, java.util.Set<Long> abertos) {
	}

	private static BufferedImage desenhar(List<Quadro> quadros) {
		int w = 0;
		int h = 0;
		for (Quadro q : quadros) {
			w = Math.max(w, q.v().largura * E + 8);
			h += q.v().profundidade * E + 22;
		}
		BufferedImage img = new BufferedImage(Math.max(w, 300), h + 4, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(new Color(0xD6CDBE));
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
		int oy = 2;
		for (Quadro q : quadros) {
			g.setColor(Color.BLACK);
			g.drawString(q.titulo(), 4, oy + 12);
			oy += 16;
			for (int x = 0; x < q.v().largura; x++) {
				for (int z = 0; z < q.v().profundidade; z++) {
					boolean cheio = q.v().em(x, q.y(), z).solida();
					boolean piso = !cheio && q.v().em(x, q.y() - 1, z).solida();
					g.setColor(cheio ? new Color(0x404048) : piso ? new Color(0xE8DCC0) : new Color(0x9AB070));
					g.fillRect(4 + x * E, oy + z * E, E, E);
				}
			}
			for (Interiores.Movel m : q.moveis()) {
				int x = 4 + (m.x() - q.u0()) * E;
				int z = oy + (m.z() - q.v0()) * E;
				boolean aberto = m.mobilia() == Mobilia.ARMARIO_DE_ARMAS && q.abertos().contains(InterioresDaBase.chave(m.x(), m.y(), m.z()));
				g.setColor(aberto ? new Color(0xFF3030) : cor(m.mobilia()));
				if (m.mobilia().naParede()) {
					g.drawOval(x + 2, z + 2, E - 4, E - 4);
					continue;
				}
				int pad = m.mobilia().miudo() ? 3 : 1;
				g.fillRect(x + pad, z + pad, E - 2 * pad, E - 2 * pad);
				g.setColor(Color.BLACK);
				int cx = x + E / 2;
				int cz = z + E / 2;
				g.drawLine(cx, cz, cx + Comodos.DX[m.rumo()] * (E / 2 - 1), cz + Comodos.DZ[m.rumo()] * (E / 2 - 1));
				if (m.estado() == Mobilia.Estado.TOMBADO) {
					g.drawLine(x + 2, z + 2, x + E - 3, z + E - 3);
					g.drawLine(x + E - 3, z + 2, x + 2, z + E - 3);
				}
			}
			oy += q.v().profundidade * E + 6;
		}
		g.dispose();
		return img;
	}

	@Test
	void asPreviasDaBaseDaUsinagemEDoMetro() throws IOException {
		Path d = pasta();
		int escritas = 0;
		for (Porte p : Porte.values()) {
			DesenhosDaBase.Desenho desenho = InterioresDaBaseTest.desenho(p, 3);
			InterioresDaBase.Mobiliada m = InterioresDaBase.local(desenho, 0xBA5EL * 31 + p.ordinal() * 1000 + 3, InterioresDaBaseTest.estado(3));
			List<Quadro> quadros = new ArrayList<>();
			java.util.Set<String> vistas = new java.util.HashSet<>();
			for (DesenhosDaBase.Parte parte : desenho.partes()) {
				if (!InterioresDaBase.PARTES.contains(parte.nome()) || !vistas.add(parte.nome())) {
					continue;
				}
				int u0 = parte.u0() - 1;
				int v0 = parte.v0() - 1;
				Volume vol = InterioresDaBase.volume(desenho.obra(), u0, v0, parte.u1() + 1, parte.v1() + 1);
				for (Comodos.Comodo c : Comodos.de(vol)) {
					Ambiente a = InterioresDaBase.doNome(parte.nome(), c.y, c.tamanho());
					if (a == Ambiente.NENHUM) {
						continue;
					}
					List<Interiores.Movel> deste = new ArrayList<>();
					for (Interiores.Movel x : m.moveis()) {
						if (x.y() == c.y && c.contem(x.x() - u0, x.z() - v0)) {
							deste.add(x);
						}
					}
					quadros.add(new Quadro(p + " " + parte.nome() + " y" + c.y + ": " + a + " (" + c.tamanho() + " células, " + deste.size() + " móveis)", vol, u0, v0,
							c.y, deste, m.abertos()));
				}
			}
			ImageIO.write(desenhar(quadros), "png", d.resolve("d3f_base_" + p.name().toLowerCase(java.util.Locale.ROOT) + ".png").toFile());
			escritas++;
		}
		// a usinagem de duas metalúrgicas (o estado bom e o ruim)
		List<Quadro> usinagem = new ArrayList<>();
		for (double estado : new double[] {0.85, 0.35}) {
			Obra.Pronta o = Desenhos.planta(TipoDePlanta.METALURGICA, 88, 80, 4242 + (long) (estado * 100), estado).obra();
			Volume vol = InterioresDaIndustria.volume(o);
			List<Interiores.Movel> moveis = InterioresDaIndustria.local(o, InterioresDaIndustria.DeQue.METALURGICA, 4242, estado);
			for (Comodos.Comodo c : Comodos.de(vol)) {
				if (InterioresDaIndustria.ambientes(InterioresDaIndustria.DeQue.METALURGICA, List.of(c))[0] != Ambiente.USINAGEM) {
					continue;
				}
				List<Interiores.Movel> deste = new ArrayList<>();
				for (Interiores.Movel x : moveis) {
					if (x.y() == c.y && c.contem(x.x(), x.z())) {
						deste.add(x);
					}
				}
				usinagem.add(new Quadro("a usinagem (o estado " + estado + "): " + c.tamanho() + " células, " + deste.size() + " móveis", vol, 0, 0, c.y, deste,
						java.util.Set.of()));
			}
		}
		ImageIO.write(desenhar(usinagem), "png", d.resolve("d3f_usinagem.png").toFile());
		escritas++;
		System.out.println("[PreviaDaDecoracaoDeForaTest] " + escritas + " prévias em " + d);
		assertTrue(escritas == 4 && !usinagem.isEmpty());
	}
}
