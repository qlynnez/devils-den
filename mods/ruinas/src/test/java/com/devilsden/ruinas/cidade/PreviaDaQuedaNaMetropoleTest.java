package com.devilsden.ruinas.cidade;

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
import java.util.Locale;
import java.util.Map;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.FaixaDoAviao.Estado;
import com.devilsden.ruinas.cidade.FaixaDoAviao.Golpe;
import com.devilsden.ruinas.cidade.FaixaDoAviao.Medidas;
import com.devilsden.ruinas.cidade.FaixaDoAviao.Parte;
import com.devilsden.ruinas.cidade.FaixaDoAviao.Variante;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Classe;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Corte;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Destroco;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Jeito;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Plano;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Regras;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Zona;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * A PRÉVIA DA QUEDA DE AVIÃO DENTRO DA METRÓPOLE (M4A2h-a, 10/10/2026), sem jogo: o plano da queda visto de cima (os lotes pela classe do
 * corte, os outros pelo estado depois do degradê, as ruas, a praça, o metrô; o núcleo, os montes, as zonas do mobiliário, o fogo, a linha
 * de E a T e o deslize até S, D, os destroços do ar e as explosões que ficaram e as que saíram) e de lado (a linha contra o alto dos prédios
 * golpeados ao longo do caminho, o chão e o fundo e o topo da silhueta), de ao menos 6 quedas de cada jeito; e a silhueta de cada família
 * de frente (o miolo e a casca, inteira e com a asa de um lado quebrada). É para o agente conferir o algoritmo; quem aprova é a foto no
 * jogo (a parte e). A parte b acrescenta a vista das fachadas num método próprio, e a revisão da integração (11/10/2026), o prédio da
 * cauda presa com o leito, de cima e em dois cortes (oLeitoDaCaudaPresa). Os PNG vão para a pasta da variável DEVILSDEN_PREVIAS,
 * ou para java.io.tmpdir/devilsden-previas-queda-na-metropole.
 */
class PreviaDaQuedaNaMetropoleTest {
	static final int POR_JEITO = 6;
	static final Map<Classe, Color> CLASSES = new EnumMap<>(Classe.class);
	/** O arrasado da asa (o E sem armação: a crítica, 1; a segunda revisão, 10/10/2026), mais claro que o arrasado da fuselagem. */
	static final Color DA_ASA = new Color(0xE88A80);

	static {
		// ⛑ 10/10/2026, olhando as 18 prévias: o sopro em amarelo forte era a maior mancha da prancha (a faixa de 30 de cada lado) e
		// apagava os golpes de verdade; agora é o mais claro, e os golpes (B a P) ficam com as cores fortes
		CLASSES.put(Classe.SOPRO, new Color(0xEFE8CC));
		CLASSES.put(Classe.ALTO_CORTADO, new Color(0xF08A24));
		CLASSES.put(Classe.RASGO, new Color(0xD03CC8));
		CLASSES.put(Classe.ARRASADO, new Color(0xC8201E));
		CLASSES.put(Classe.SO_A_ASA, new Color(0x34B8D0));
		CLASSES.put(Classe.PARADA, new Color(0x5A0A50));
	}

	/** A cor do prédio de pé sem golpe: pelos andares e, no degradê, mais vermelha quanto mais o estado caiu ('f': o novo sobre o antigo). */
	static Color dePe(int andares, double f) {
		int base = 0x40 + Math.min(0x90, andares * 6);
		Color cor = new Color(base / 2, base / 2, base);
		return f >= 1 ? cor : new Color((int) (cor.getRed() + (1 - f) * 120), cor.getGreen(), (int) (cor.getBlue() * f));
	}

	/**
	 * A LEGENDA das cores (⛑ 10/10/2026, olhando as prévias: sem ela, a classe de cada prédio e o degradê não se liam), em linhas que cabem
	 * em 'largura', a partir de 'y0'. Devolve a altura usada.
	 */
	static int legenda(Graphics2D g, int largura, int y0) {
		List<Object[]> itens = new ArrayList<>();
		itens.add(new Object[] {"A sopro", CLASSES.get(Classe.SOPRO)});
		itens.add(new Object[] {"B alto cortado", CLASSES.get(Classe.ALTO_CORTADO)});
		itens.add(new Object[] {"C rasgo", CLASSES.get(Classe.RASGO)});
		itens.add(new Object[] {"D arrasado", CLASSES.get(Classe.ARRASADO)});
		itens.add(new Object[] {"D da asa (sem armação)", DA_ASA});
		itens.add(new Object[] {"E só a asa", CLASSES.get(Classe.SO_A_ASA)});
		itens.add(new Object[] {"P parada", CLASSES.get(Classe.PARADA)});
		itens.add(new Object[] {"silhueta", new Color(0x20E020)});
		itens.add(new Object[] {"de pé", dePe(8, 1)});
		itens.add(new Object[] {"degradê (estado × 0,6)", dePe(8, 0.6)});
		itens.add(new Object[] {"núcleo (sulco)", new Color(0x4A2E14)});
		itens.add(new Object[] {"núcleo (terra jogada)", new Color(0x8A5A2A)});
		itens.add(new Object[] {"monte", new Color(0xA07848)});
		itens.add(new Object[] {"reserva do metrô", new Color(0x8A5AC8)});
		itens.add(new Object[] {"explosão que ficou", new Color(0x505050)});
		itens.add(new Object[] {"explosão tirada", new Color(0xFF2020)});
		itens.add(new Object[] {"o voo E-T", new Color(0x1030C0)});
		itens.add(new Object[] {"o deslize T-S", Color.BLACK});
		itens.add(new Object[] {"fogo / bairro", new Color(0xFF6000)});
		itens.add(new Object[] {"motor do ar (cheio: num prédio)", new Color(0x00FF80)});
		itens.add(new Object[] {"asa do ar", new Color(0x00C0FF)});
		g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
		java.awt.FontMetrics fm = g.getFontMetrics();
		int x = 6;
		int y = y0 + 12;
		for (Object[] it : itens) {
			String nome = (String) it[0];
			int w = 14 + fm.stringWidth(nome) + 12;
			if (x + w > largura && x > 6) {
				x = 6;
				y += 16;
			}
			g.setColor((Color) it[1]);
			g.fillRect(x, y - 10, 10, 10);
			g.setColor(Color.BLACK);
			g.drawRect(x, y - 10, 10, 10);
			g.drawString(nome, x + 14, y);
			x += w;
		}
		return y - y0 + 6;
	}

	static Path pasta() throws IOException {
		String e = System.getenv("DEVILSDEN_PREVIAS");
		Path p = e != null ? Path.of(e) : Path.of(System.getProperty("java.io.tmpdir"), "devilsden-previas-queda-na-metropole");
		Files.createDirectories(p);
		return p;
	}

	/** As quedas da prévia: as metrópoles dos mundos 11 e 22, com a chave, até POR_JEITO de cada jeito (na ordem das células). */
	static List<Plano> quedas() {
		List<Plano> saida = new ArrayList<>();
		Map<Jeito, Integer> conta = new EnumMap<>(Jeito.class);
		for (long sal : new long[] {11, 22}) {
			Rodovias r = QuedaNaMetropoleTest.mundo(sal);
			Povoados p = r.povoados();
			for (int cx = 0; cx < 16; cx++) {
				for (int cz = 0; cz < 16; cz++) {
					Povoado m = p.metropoleDaCelula(cx, cz);
					if (m == null) {
						continue;
					}
					Plano q = QuedaNaMetropoleTest.plano(r, m, Regras.PADRAO.comTodas(true));
					if (q.semLugar() || conta.getOrDefault(q.jeito(), 0) >= POR_JEITO) {
						continue;
					}
					conta.merge(q.jeito(), 1, Integer::sum);
					saida.add(q);
				}
			}
		}
		return saida;
	}

	@Test
	void aQuedaDeCimaEDeLado() throws IOException {
		List<Plano> quedas = quedas();
		int feitas = 0;
		Map<Jeito, Integer> n = new EnumMap<>(Jeito.class);
		for (Plano q : quedas) {
			int i = n.merge(q.jeito(), 1, Integer::sum);
			String nome = String.format(Locale.ROOT, "queda_%s_%d_%s", q.jeito().name().toLowerCase(Locale.ROOT), i, q.familia());
			ImageIO.write(deCima(q), "png", pasta().resolve(nome + "_de_cima.png").toFile());
			ImageIO.write(deLado(q), "png", pasta().resolve(nome + "_de_lado.png").toFile());
			feitas++;
		}
		ImageIO.write(silhuetas(), "png", pasta().resolve("queda_silhuetas_das_familias.png").toFile());
		System.out.printf(Locale.ROOT, "[medida] a prévia da queda na metrópole: %d quedas (%s), em %s%n", feitas, n, pasta());
		assertTrue(n.getOrDefault(Jeito.AVENIDA, 0) >= POR_JEITO && n.getOrDefault(Jeito.GRADE, 0) >= POR_JEITO
				&& n.getOrDefault(Jeito.MERGULHO, 0) >= POR_JEITO, "poucas quedas de algum jeito: " + n);
	}

	// ----------------------------------------------------------------------------------------------- de cima
	static BufferedImage deCima(Plano q) {
		PlantaDaMetropole pl = q.cidade().planta;
		int[] ext = q.extensao();
		int esc = 2;
		int w = (ext[2] - ext[0] + 1);
		int h = (ext[3] - ext[1] + 1);
		Graphics2D rascunho = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB).createGraphics();
		int alturaDaLegenda = legenda(rascunho, w * esc, 0);
		rascunho.dispose();
		BufferedImage img = new BufferedImage(w * esc, h * esc + 40 + alturaDaLegenda, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(new Color(0xC9B98F));
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		QuedaNaMetropole.Cidade c = q.cidade();
		for (int x = ext[0]; x <= ext[2]; x++) {
			for (int z = ext[1]; z <= ext[3]; z++) {
				Color cor = null;
				if (c.doCentro(x + 0.5, z + 0.5) > c.raio) {
					cor = new Color(0xA8A080);
				} else if (c.naPraca(x + 0.5, z + 0.5)) {
					cor = new Color(0xD8D8D0);
				} else if (c.rua(x, z)) {
					cor = new Color(0x7C7C82);
				}
				if (c.emReserva(x, z)) {
					cor = new Color(0x8A5AC8);
				}
				Predio p = c.loteEm(x, z);
				if (p != null) {
					Corte co = q.corte(p);
					if (co != null) {
						cor = co.separado() ? DA_ASA : CLASSES.get(co.classe());
						if (co.silhueta()) {
							cor = new Color(0x20E020);
						}
					} else {
						double[] t = q.estadosTrocados().get(p.semente());
						cor = dePe(p.andares(), t == null ? 1 : Math.min(1, t[1] / Math.max(1e-9, t[0])));
					}
				}
				Zona zona = q.zona(x, z);
				if (zona == Zona.NUCLEO) {
					QuedaNaMetropole.Marca mk = q.marca(x, z);
					cor = mk.delta() < 0 ? new Color(0x4A2E14) : new Color(0x8A5A2A);
				} else if (zona == Zona.MONTE) {
					cor = new Color(0xA07848);
				}
				if (cor == null) {
					continue;
				}
				if (zona == Zona.VOO_BAIXO || zona == Zona.ASA_BAIXA) {
					cor = misturar(cor, zona == Zona.VOO_BAIXO ? new Color(0x2040FF) : new Color(0x60A0FF), 0.35);
				}
				if (q.noFogo(x, z)) {
					cor = misturar(cor, new Color(0x201008), 0.5);
				}
				g.setColor(cor);
				g.fillRect((x - ext[0]) * esc, (z - ext[1]) * esc, esc, esc);
			}
		}
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		// as explosões: as que ficaram (cinza) e as que saíram (vermelho)
		g.setStroke(new BasicStroke(1.5f));
		for (Explosao e : pl.explosoes()) {
			g.setColor(new Color(0x505050));
			circulo(g, e.x(), e.z(), e.raio(), ext, esc);
		}
		for (Explosao e : q.explosoesTiradas()) {
			g.setColor(new Color(0xFF2020));
			circulo(g, e.x(), e.z(), e.raio(), ext, esc);
		}
		// a linha: o voo (azul) e o deslize até S (preto); D, T, E e S
		double[] e3 = q.entrada();
		double[] t3 = q.toque();
		double[] s3 = q.parada();
		double[] d = q.planejado();
		g.setStroke(new BasicStroke(2f));
		g.setColor(new Color(0x1030C0));
		linha(g, e3[0], e3[2], t3[0], t3[2], ext, esc);
		g.setColor(Color.BLACK);
		linha(g, t3[0], t3[2], s3[0], s3[2], ext, esc);
		g.setColor(new Color(0xFFFFFF));
		marca(g, d[0], d[1], ext, esc, "D");
		marca(g, t3[0], t3[2], ext, esc, "T");
		marca(g, e3[0], e3[2], ext, esc, "E");
		g.setColor(new Color(0xFFFF00));
		marca(g, s3[0], s3[2], ext, esc, "S");
		// os destroços do ar: onde soltou (o círculo) e onde cai (o x)
		for (Destroco de : q.destrocos()) {
			g.setColor(de.papel() == QuedaNaMetropole.Papel.MOTOR ? new Color(0x00FF80) : new Color(0x00C0FF));
			circulo(g, de.x(), de.z(), 2, ext, esc);
			if (de.papel() == QuedaNaMetropole.Papel.MOTOR && de.predio() != 0) {
				// o motor que saiu no prédio que o arrancou (a segunda revisão, 10/10/2026)
				g.fillOval((int) ((de.x() - 2 - ext[0]) * esc), (int) ((de.z() - 2 - ext[1]) * esc), 4 * esc, 4 * esc);
			}
			if (!Double.isNaN(de.caiX())) {
				linha(g, de.x(), de.z(), de.caiX(), de.caiZ(), ext, esc);
			}
		}
		if (q.fogo().tem()) {
			g.setColor(new Color(0xFF6000));
			circulo(g, q.fogo().x(), q.fogo().z(), q.fogo().raio(), ext, esc);
			g.setColor(new Color(0xFFB060));
			circulo(g, q.fogo().x(), q.fogo().z(), q.fogo().bairro(), ext, esc);
		}
		g.setColor(Color.BLACK);
		g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
		// ⛑ 10/10/2026: a linha dizia "D , parou" (um campo vazio); agora o lugar de D
		g.drawString(String.format(Locale.ROOT, "%s, %s (%d tonéis), D em %s, parou %s, %d golpeados, %d estados trocados, cauda %s%s", q.jeito(),
				q.familia(), q.variante().toneis(), q.lugar(), q.ondeParou(), golpeados(q), q.estadosTrocados().size(), q.cauda().pose(),
				q.quebraDaSilhueta() ? ", asa quebrada para a silhueta" : ""), 6, h * esc + 26);
		legenda(g, w * esc, h * esc + 36);
		g.dispose();
		return img;
	}

	static int golpeados(Plano q) {
		int n = 0;
		for (Corte co : q.cortes()) {
			n += co.classe().golpe() ? 1 : 0;
		}
		return n;
	}

	static Color misturar(Color a, Color b, double t) {
		return new Color((int) (a.getRed() * (1 - t) + b.getRed() * t), (int) (a.getGreen() * (1 - t) + b.getGreen() * t),
				(int) (a.getBlue() * (1 - t) + b.getBlue() * t));
	}

	static void circulo(Graphics2D g, double x, double z, double r, int[] ext, int esc) {
		g.drawOval((int) ((x - r - ext[0]) * esc), (int) ((z - r - ext[1]) * esc), (int) (2 * r * esc), (int) (2 * r * esc));
	}

	static void linha(Graphics2D g, double ax, double az, double bx, double bz, int[] ext, int esc) {
		g.drawLine((int) ((ax - ext[0]) * esc), (int) ((az - ext[1]) * esc), (int) ((bx - ext[0]) * esc), (int) ((bz - ext[1]) * esc));
	}

	static void marca(Graphics2D g, double x, double z, int[] ext, int esc, String nome) {
		int px = (int) ((x - ext[0]) * esc);
		int pz = (int) ((z - ext[1]) * esc);
		g.fillOval(px - 5, pz - 5, 10, 10);
		g.setColor(Color.BLACK);
		g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
		g.drawString(nome, px + 7, pz - 6);
	}

	// ------------------------------------------------------------------------------------------------ de lado
	static BufferedImage deLado(Plano q) {
		QuedaNaMetropole.Cidade c = q.cidade();
		double fim = q.sParada() + 30;
		int escX = 2;
		int escY = 3;
		double[] e3 = q.entrada();
		double yMax = e3[1] + 30;
		double yMin = q.toque()[1] - 25;
		int w = (int) (fim * escX) + 20;
		int h = (int) ((yMax - yMin) * escY) + 40;
		BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(new Color(0xEEF2F8));
		g.fillRect(0, 0, w, h);
		Medidas m = q.medidas();
		Variante va = q.variante();
		// os prédios golpeados e os do sopro: o alto da caixa ao longo do pedaço da linha que passa pelo lote
		for (Corte co : q.cortes()) {
			Predio p = co.predio();
			double alto = p.piso() + p.altura();
			Color cor = misturar(CLASSES.get(co.classe()), Color.WHITE, co.classe() == Classe.SOPRO ? 0.6 : 0.15);
			g.setColor(cor);
			int x0 = (int) (co.sMin() * escX) + 10;
			int x1 = (int) (co.sMax() * escX) + 10;
			int topo = (int) ((yMax - alto) * escY);
			int piso = (int) ((yMax - p.piso()) * escY);
			// ⛑ 10/10/2026, olhando as prévias de lado: o alto cortado e o arrasado saíam inteiros até o alto (parecia que o avião passava
			// através do prédio de pé); agora o que cai acima do fundo da faixa é só o contorno
			if ((co.classe() == Classe.ALTO_CORTADO || co.classe() == Classe.ARRASADO) && co.fundo() < alto) {
				int corte = (int) ((yMax - Math.max(p.piso(), co.fundo())) * escY);
				g.fillRect(x0, corte, Math.max(2, x1 - x0), piso - corte);
				g.drawRect(x0, topo, Math.max(2, x1 - x0), corte - topo);
			} else {
				g.fillRect(x0, topo, Math.max(2, x1 - x0), piso - topo);
			}
			if (co.classe().golpe()) {
				g.setColor(Color.BLACK);
				g.drawLine(x0, (int) ((yMax - co.fundo()) * escY), x1, (int) ((yMax - co.fundo()) * escY));
			}
		}
		// o chão, o eixo, o fundo e o topo da silhueta
		for (double s = 0; s <= fim; s += 1) {
			double[] e = q.eixo(Math.min(s, q.sPlanejado()));
			int px = (int) (s * escX) + 10;
			int chao = c.chao(e[0], e[2]);
			g.setColor(new Color(0x6A5030));
			g.fillRect(px, (int) ((yMax - chao) * escY), escX, h);
			double rol = q.rolagem(s);
			double fundo = e[1] + FaixaDoAviao.fundoGirado(m, va, q.estado(s), rol);
			g.setColor(new Color(0x1030C0));
			g.fillRect(px, (int) ((yMax - e[1]) * escY), escX, 2);
			g.setColor(new Color(0xC02020));
			g.fillRect(px, (int) ((yMax - fundo) * escY), escX, 1);
			g.fillRect(px, (int) ((yMax - (e[1] + m.topoDaDeriva())) * escY), escX, 1);
		}
		g.setColor(Color.BLACK);
		g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
		g.drawString(String.format(Locale.ROOT, "%s %s: o voo %.0f, T em s %.0f, S em s %.0f (%s), a descida %.1f°, a rolagem %.1f°, o primeiro toque %.0f acima "
				+ "da rua", q.jeito(), q.familia(), q.voo(), q.sToque(), q.sParada(), q.ondeParou(), Math.toDegrees(q.descida()), Math.toDegrees(q.rolagem()),
				q.primeiroToque()), 6, h - 10);
		int xt = (int) (q.sToque() * escX) + 10;
		g.drawLine(xt, 0, xt, h);
		g.dispose();
		return img;
	}

	// ---------------------------------------------------------------------------- as fachadas (M4A2h-b, 10/10/2026)
	/** Quantas quedas a vista das fachadas mostra (o plano, 5.3: 10). */
	static final int FACHADAS = 10;

	/**
	 * AS FACHADAS DOS PRÉDIOS CORTADOS (a parte b, 10/10/2026): de 10 quedas (as de cima, de cada jeito), cada prédio golpeado em ordem de τ,
	 * visto de frente olhando no rumo do avião (do lado por onde ele entrou), em cima o desenho depois do estrago (antes do corte) e embaixo o
	 * pronto (o corte, o fogo, o vidro, o balanço). A cor pela peça (o queimado em preto, o vidro em azul, o aço em ferrugem, o entulho em
	 * marrom), mais escura quanto mais para dentro.
	 */
	@Test
	void asFachadas() throws IOException {
		List<Plano> quedas = quedas();
		// as quedas: as que têm a silhueta do dono (até 2), as outras alternadas pelos jeitos (a 1ª, a 3ª, a 5ª de cada um) e as de
		// depois, até 10
		List<Plano> escolhidas = new ArrayList<>();
		for (Plano q : quedas) {
			if (escolhidas.size() < 2 && q.cortes().stream().anyMatch(Corte::silhueta)) {
				escolhidas.add(q);
			}
		}
		Map<Jeito, Integer> n = new EnumMap<>(Jeito.class);
		for (Plano q : quedas) {
			int k = n.merge(q.jeito(), 1, Integer::sum);
			if (k % 2 == 1 && escolhidas.size() < FACHADAS && !escolhidas.contains(q)) {
				escolhidas.add(q);
			}
		}
		for (Plano q : quedas) {
			if (escolhidas.size() < FACHADAS && !escolhidas.contains(q)) {
				escolhidas.add(q);
			}
		}
		int feitas = 0;
		for (Plano q : escolhidas) {
			boolean silhueta = q.cortes().stream().anyMatch(Corte::silhueta);
			String nome = String.format(Locale.ROOT, "queda_fachadas_%02d_%s_%s%s", ++feitas, q.jeito().name().toLowerCase(Locale.ROOT), q.familia(),
					silhueta ? "_silhueta" : "");
			ImageIO.write(fachadas(q), "png", pasta().resolve(nome + ".png").toFile());
		}
		System.out.printf(Locale.ROOT, "[medida] a prévia das fachadas: %d quedas, em %s%n", feitas, pasta());
		assertTrue(feitas >= 6, "poucas quedas nas fachadas: " + feitas);
	}

	static BufferedImage fachadas(Plano q) {
		PlantaDaMetropole pl = q.cidade().planta;
		List<Corte> golpes = new ArrayList<>();
		for (Corte co : q.cortes()) {
			if (co.classe().golpe()) {
				golpes.add(co);
			}
		}
		golpes = golpes.subList(0, Math.min(golpes.size(), 16));
		int esc = 3;
		List<Volume[]> vs = new ArrayList<>();
		int largura = 10;
		int altura = 0;
		for (Corte co : golpes) {
			List<Volume> etapas = new ArrayList<>();
			Volume v = Arquiteto.projetar(co.predio(), pl.explosoes(), Arquiteto.naQueda(q, co.predio()), java.util.Set.of(), etapas);
			vs.add(new Volume[] {etapas.get(0), v});
			int[] vista = vista(q, co);
			largura += (vista[0] != 0 ? v.profundidade : v.largura) * esc + 14;
			altura = Math.max(altura, v.altura);
		}
		int faixa = altura * esc + 34;
		BufferedImage img = new BufferedImage(Math.max(400, largura), 2 * faixa + 30, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(new Color(0xEEF2F8));
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
		int ox = 10;
		for (int i = 0; i < golpes.size(); i++) {
			Corte co = golpes.get(i);
			int[] vista = vista(q, co);
			for (int etapa = 0; etapa < 2; etapa++) {
				Volume v = vs.get(i)[etapa];
				int oy = etapa * faixa + 20 + (altura - v.altura) * esc;
				desenharFachada(g, v, vista, ox, oy, esc);
			}
			Volume v = vs.get(i)[1];
			int w = (vista[0] != 0 ? v.profundidade : v.largura) * esc;
			g.setColor(Color.BLACK);
			g.drawString(co.classe().letra + (co.silhueta() ? " silhueta" : "") + (co.separado() ? " (da asa)" : ""), ox, 14);
			g.drawString(co.predio().tipo().name().toLowerCase(Locale.ROOT) + " " + co.predio().andares(), ox, faixa + 14);
			ox += w + 14;
		}
		g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
		g.drawString(String.format(Locale.ROOT, "%s, %s: em cima, o desenho depois do estrago; embaixo, o pronto (o rumo do avião entra na folha)", q.jeito(),
				q.familia()), 6, img.getHeight() - 8);
		g.dispose();
		return img;
	}

	/** A vista do prédio: {dx, dz} do rumo do avião no lote (o eixo mais perto), para onde a vista olha. */
	static int[] vista(Plano q, Corte co) {
		double[] f = co.tau() >= q.sToque() ? q.rumoDoDeslize() : q.rumoDoVoo();
		return Math.abs(f[0]) >= Math.abs(f[1]) ? new int[] {f[0] < 0 ? -1 : 1, 0} : new int[] {0, f[1] < 0 ? -1 : 1};
	}

	/** A fachada do desenho vista olhando para (dx, dz): a primeira peça sólida de cada raio, mais escura quanto mais para dentro. */
	static void desenharFachada(Graphics2D g, Volume v, int[] vista, int ox, int oy, int esc) {
		int dx = vista[0];
		int dz = vista[1];
		// a direita de quem olha: (−dz, dx)
		int largura = dx != 0 ? v.profundidade : v.largura;
		int fundo = dx != 0 ? v.largura : v.profundidade;
		for (int u = 0; u < largura; u++) {
			for (int y = 0; y < v.altura; y++) {
				Color cor = null;
				for (int k = 0; k < fundo && cor == null; k++) {
					int x;
					int z;
					if (dx != 0) {
						x = dx > 0 ? k : v.largura - 1 - k;
						z = dx > 0 ? u : v.profundidade - 1 - u;
					} else {
						z = dz > 0 ? k : v.profundidade - 1 - k;
						x = dz > 0 ? v.largura - 1 - u : u;
					}
					Peca pc = v.em(x, y, z);
					if (!pc.solida()) {
						continue;
					}
					Color base = corDaPeca(pc);
					double t = 1 - 0.55 * k / Math.max(1, fundo);
					cor = new Color((int) (base.getRed() * t), (int) (base.getGreen() * t), (int) (base.getBlue() * t));
				}
				if (cor != null) {
					g.setColor(cor);
					g.fillRect(ox + u * esc, oy + (v.altura - 1 - y) * esc, esc, esc);
				}
			}
		}
	}

	static Color corDaPeca(Peca p) {
		return switch (p) {
			case QUEIMADO -> new Color(0x1C1A18);
			case VIDRO_X, VIDRO_Z, VIDRO_FUME -> new Color(0x8CC8F0);
			case VIDRO_QUEBRADO_X, VIDRO_QUEBRADO_Z -> new Color(0x4C88B0);
			case VIGA_X, VIGA_Y, VIGA_Z, VERGALHAO -> new Color(0xB0603A);
			case ENTULHO, ENTULHO_LAJE -> new Color(0x8A6A48);
			case TELHA, TELHA_N, TELHA_L, TELHA_S, TELHA_O, TELHA_LAJE -> new Color(0xA04030);
			case LAJE, LAJE_VIGA_X, LAJE_VIGA_Z, PISO, TELHADO, CONCRETO -> new Color(0xA8A8A0);
			case PILAR, FAIXA -> new Color(0xC8C4B8);
			case CHAO, CALCADA, BASE -> new Color(0x9A9080);
			default -> new Color(0xDCD6C8);
		};
	}

	// ------------------------------------------------------------------- o leito da cauda presa (a revisão da integração)
	/** Quantos prédios da cauda presa a prévia mostra (os leitos são raros: ~4 nas 609 quedas dos 5 mundos). */
	static final int LEITOS = 4;

	/**
	 * O PRÉDIO DA CAUDA PRESA (⛑ a revisão da integração do M4A2h, 11/10/2026: nenhuma prévia mostrava o leito, e o leito à faca só apareceu
	 * na sonda): dos mundos dos testes, com a chave, até LEITOS prédios da cauda presa com o leito, cada um de cima (o alto de cada coluna
	 * pela peça, mais claro quanto mais alto; o retângulo do leito do plano em azul, o alcance da beira em verde) e de lado (dois cortes pelo meio do
	 * leito: ao longo do rumo do voo e de través), em três colunas: o desenho depois do estrago (antes do corte), o leito à faca (a regra
	 * BEIRA_DO_LEITO desligada) e o pronto.
	 */
	@Test
	void oLeitoDaCaudaPresa() throws IOException {
		int feitos = 0;
		for (long sal : QuedaNaMetropoleTest.SAIS) {
			if (feitos >= LEITOS) {
				break;
			}
			Rodovias r = QuedaNaMetropoleTest.mundo(sal);
			for (Povoado m : QuedaNaMetropoleTest.metropoles(r)) {
				if (feitos >= LEITOS) {
					break;
				}
				Plano q = QuedaNaMetropoleTest.plano(r, m, Regras.PADRAO.comTodas(true));
				QuedaNaMetropole.Cauda ca = q.semLugar() ? null : q.cauda();
				if (ca == null || ca.pose() != QuedaNaMetropole.PoseDaCauda.PRESA || Double.isNaN(ca.x())) {
					continue;
				}
				Predio p = q.corte(ca.predio()).predio();
				String nome = String.format(Locale.ROOT, "queda_leito_da_cauda_%02d_%s_%d_%s", ++feitos, p.tipo().name().toLowerCase(Locale.ROOT), p.andares(),
						q.familia());
				ImageIO.write(leito(q, p), "png", pasta().resolve(nome + ".png").toFile());
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prévia do leito da cauda presa: %d prédios, em %s%n", feitos, pasta());
		assertTrue(feitos >= 2, "poucos prédios da cauda presa: " + feitos);
	}

	static BufferedImage leito(Plano q, Predio p) {
		PlantaDaMetropole pl = q.cidade().planta;
		QuedaNaMetropole.Cauda ca = q.cauda();
		Arquiteto.NaQueda nq = Arquiteto.naQueda(q, p);
		List<Volume> etapas = new ArrayList<>();
		Volume pronto = Arquiteto.projetar(p, pl.explosoes(), nq, java.util.Set.of(), etapas);
		Volume faca = Arquiteto.projetar(p, pl.explosoes(), nq, java.util.EnumSet.of(Arquiteto.RegraDoCorte.BEIRA_DO_LEITO), null);
		Volume[] vs = {etapas.get(0), faca, pronto};
		String[] titulos = {"depois do estrago (antes do corte)", "o leito à faca (a regra desligada)", "o pronto"};
		int w = pronto.largura;
		int d = pronto.profundidade;
		int h = pronto.altura;
		int alcance = (int) Math.ceil(Math.sqrt(w * w + d * d) / 2) + 2;
		// a escala pelo tamanho do lote (o sobrado pequeno de perto: ⛑ a primeira prévia, 6 px por bloco, não deixava ver a beira)
		int esc = Math.max(6, 420 / Math.max(w, d));
		int escCorte = Math.max(5, 420 / (2 * alcance + 1));
		int larguraDoCorte = (2 * alcance + 1) * escCorte;
		int coluna = Math.max(Math.max(w, d) * esc, larguraDoCorte) + 20;
		int alturaDeCima = Math.max(w, d) * esc + 30;
		int alturaDoCorte = h * escCorte + 30;
		BufferedImage img = new BufferedImage(3 * coluna + 10, alturaDeCima + 2 * alturaDoCorte + 60, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(new Color(0xEEF2F8));
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
		for (int i = 0; i < 3; i++) {
			Volume v = vs[i];
			int ox = 10 + i * coluna;
			int oy = 20;
			g.setColor(Color.BLACK);
			g.drawString(titulos[i], ox, 14);
			// de cima: o alto de cada coluna pela peça, mais claro quanto mais alto
			for (int x = 0; x < w; x++) {
				for (int z = 0; z < d; z++) {
					Color cor = null;
					for (int y = v.altura - 1; y >= 0 && cor == null; y--) {
						Peca pc = v.em(x, y, z);
						if (pc.solida()) {
							Color base = corDaPeca(pc);
							double t = 0.35 + 0.65 * y / Math.max(1, v.altura - 1);
							cor = new Color((int) (base.getRed() * t), (int) (base.getGreen() * t), (int) (base.getBlue() * t));
						}
					}
					g.setColor(cor == null ? new Color(0xC9B98F) : cor);
					g.fillRect(ox + x * esc, oy + z * esc, esc, esc);
				}
			}
			// o retângulo do leito (azul) e o alcance da beira (verde), pelos cantos, só dentro do lote (⛑ a revisão da revisão, 11/10/2026:
			// com a beira de 5, o verde saía do lote e riscava os cortes de baixo)
			g.setStroke(new BasicStroke(1.5f));
			g.setClip(ox, oy, w * esc, d * esc);
			for (int k = 0; k < 2; k++) {
				double mc = ca.meiaComprida() + (k == 1 ? QuedaNaMetropole.BEIRA_DO_LEITO : 0);
				double ml = ca.meiaLarga() + (k == 1 ? QuedaNaMetropole.BEIRA_DO_LEITO : 0);
				g.setColor(k == 0 ? new Color(0x2040FF) : new Color(0x10A010));
				int[] xs = new int[4];
				int[] zs = new int[4];
				double[][] cantos = {{mc, ml}, {mc, -ml}, {-mc, -ml}, {-mc, ml}};
				for (int c = 0; c < 4; c++) {
					double wx = ca.x() + ca.rumoX() * cantos[c][0] - ca.rumoZ() * cantos[c][1];
					double wz = ca.z() + ca.rumoZ() * cantos[c][0] + ca.rumoX() * cantos[c][1];
					xs[c] = ox + (int) Math.round((wx - p.x0()) * esc);
					zs[c] = oy + (int) Math.round((wz - p.z0()) * esc);
				}
				g.drawPolygon(xs, zs, 4);
			}
			g.setClip(null);
			// de lado: os cortes pelo meio do leito, ao longo do rumo e de través (a peça de cada célula da coluna da reta)
			for (int k = 0; k < 2; k++) {
				double rx = k == 0 ? ca.rumoX() : -ca.rumoZ();
				double rz = k == 0 ? ca.rumoZ() : ca.rumoX();
				int oc = oy + alturaDeCima + k * alturaDoCorte;
				g.setColor(Color.BLACK);
				g.drawString(k == 0 ? "corte ao longo do rumo do voo" : "corte de través", ox, oc + 10);
				for (int t = -alcance; t <= alcance; t++) {
					int x = (int) Math.floor(ca.x() + rx * t) - p.x0();
					int z = (int) Math.floor(ca.z() + rz * t) - p.z0();
					if (x < 0 || z < 0 || x >= w || z >= d) {
						continue;
					}
					boolean noLeito = ca.noLeito(p.x0() + x, p.z0() + z);
					for (int y = 0; y < v.altura; y++) {
						Peca pc = v.em(x, y, z);
						Color cor = pc.solida() ? corDaPeca(pc) : noLeito ? new Color(0xDDEEDD) : null;
						if (cor != null) {
							g.setColor(cor);
							g.fillRect(ox + (t + alcance) * escCorte, oc + 16 + (h - 1 - y) * escCorte, escCorte, escCorte);
						}
					}
				}
			}
		}
		g.setColor(Color.BLACK);
		g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
		g.drawString(String.format(Locale.ROOT, "%s, %s: a cauda presa num(a) %s de %d andares; de cima, o leito do plano em azul e o alcance da beira em verde; o aço em "
				+ "ferrugem, o queimado em preto, o entulho em marrom", q.jeito(), q.familia(), p.tipo().name().toLowerCase(Locale.ROOT), p.andares()), 6,
				img.getHeight() - 10);
		g.dispose();
		return img;
	}

	// ------------------------------------------------------------------------------------------- a silhueta
	static BufferedImage silhuetas() {
		int esc = 6;
		int largura = 2 * 32 + 1;
		int altura = 24;
		BufferedImage img = new BufferedImage(largura * esc * 2 + 30, (altura * esc + 30) * FaixaDoAviao.MEDIDAS.size(), BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(Color.WHITE);
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		for (int f = 0; f < FaixaDoAviao.MEDIDAS.size(); f++) {
			Medidas m = FaixaDoAviao.MEDIDAS.get(f);
			List<Variante> vs = FaixaDoAviao.VARIANTES.get(f);
			Variante va = vs.get(vs.size() - 1);
			for (int caso = 0; caso < 2; caso++) {
				Estado e = FaixaDoAviao.inteiro(va);
				if (caso == 1) {
					e = e.comMeia(-1, m.motorLado() + 2);
				}
				int ox = caso * (largura * esc + 30);
				int oy = f * (altura * esc + 30);
				for (int l = -32; l <= 32; l++) {
					for (int hh = -8; hh < altura - 8; hh++) {
						Golpe gp = FaixaDoAviao.em(m, va, e, l, hh);
						Color cor = gp.parte() == Parte.MIOLO ? new Color(0x202020) : gp.parte() == Parte.CASCA ? new Color(0x9A9AA8) : new Color(0xF4F4F4);
						g.setColor(cor);
						g.fillRect(ox + (l + 32) * esc, oy + (altura - 9 - hh) * esc, esc - 1, esc - 1);
					}
				}
				g.setColor(Color.BLACK);
				g.drawString(m.porte() + (caso == 1 ? " (a asa esquerda quebrada)" : " (inteira)"), ox + 4, oy + altura * esc + 14);
			}
		}
		g.dispose();
		return img;
	}
}
