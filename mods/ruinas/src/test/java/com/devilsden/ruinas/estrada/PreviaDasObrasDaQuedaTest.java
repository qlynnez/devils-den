package com.devilsden.ruinas.estrada;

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
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuedaNaMetropole;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Jeito;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Plano;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Zona;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.ObrasDaQueda.Coluna;
import com.devilsden.ruinas.estrada.ObrasDaQueda.Material;
import com.devilsden.ruinas.estrada.ObrasDaQueda.Tipo;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A PRÉVIA DAS OBRAS DA QUEDA (M4A2h-c, 10/10/2026), sem jogo: de cima, o que o chão, os postes e o mobiliário da cidade da queda ficam (as
 * obras de cada chunk pela conta, o ObrasDaQueda.doChunk; os postes pelo ObrasDaQueda.poste; a sinalização pela Sinalizacao.daMetropole):
 * o núcleo pelo material e pela fundura (o fundo do sulco mais escuro) e a laje solta da beira por cima (desde a revisão da integração,
 * 11/10/2026), os montes pela altura, o chão queimado (a pista rachada na cor da
 * pista de antes, com o ponto claro: no jogo, a cor não muda), as ruas, a calçada e o canteiro, os lotes (o prédio no desenho mais
 * escuro que o quintal aberto, o que queima), as árvores do canteiro (inteira, toco, saiu), os postes de luz (de pé, mudado pela queda, não
 * nasceu), o mobiliário (de pé, forçado, não nasceu: as anotações da Sinalizacao.naQueda) e as faixas de pedestre; a linha de E a T e o
 * deslize até S. De 2 quedas de cada jeito dos mundos 11 e 22. É para o agente conferir a conta; quem aprova é a foto no jogo (a parte
 * e). Os PNG vão para a pasta da variável DEVILSDEN_PREVIAS, ou para java.io.tmpdir/devilsden-previas-obras-da-queda.
 */
class PreviaDasObrasDaQuedaTest {
	static final int POR_JEITO = 2;
	static final int PX = 3;
	static final Map<Material, Color> MATERIAIS = new EnumMap<>(Material.class);
	/** A pista de antes; a pista rachada no fogo tem a mesma cor (o asfalto rachado e o asfalto têm a mesma média, 61, 62, 64) e o ponto claro. */
	static final Color PISTA = new Color(0x6E6E72);
	static final Color PONTO_DA_RACHADA = new Color(0xA4A4AA);

	static {
		MATERIAIS.put(Material.ASFALTO_RACHADO, new Color(0x3C3C40));
		MATERIAIS.put(Material.CALCADA, new Color(0xA8A8A0));
		MATERIAIS.put(Material.CHAO, new Color(0xB89A70));
		MATERIAIS.put(Material.TERRA, new Color(0x8A5A2A));
		MATERIAIS.put(Material.COBERTURA, new Color(0xD8C078));
		MATERIAIS.put(Material.CONCRETO_QUEIMADO, new Color(0x202020));
		MATERIAIS.put(Material.CHAO_QUEIMADO, new Color(0x2E2418));
		// a laje solta de asfalto rachado da beira, em cima do topo (a integração; ⛑ a revisão dela, 11/10/2026: a prévia não a pintava)
		MATERIAIS.put(Material.LAJE_RACHADA, new Color(0x7A7A90));
		// o chão da faixa larga (a catástrofe, 11/10/2026): o entulho do lote arrasado e derramado na rua, os riscos de concreto rachado
		MATERIAIS.put(Material.ENTULHO, new Color(0x80726A));
		MATERIAIS.put(Material.CONCRETO_RACHADO, new Color(0x96948E));
	}

	static Path pasta() throws IOException {
		String e = System.getenv("DEVILSDEN_PREVIAS");
		Path p = e != null ? Path.of(e) : Path.of(System.getProperty("java.io.tmpdir"), "devilsden-previas-obras-da-queda");
		Files.createDirectories(p);
		return p;
	}

	static Color escurecer(Color c, double f) {
		return new Color((int) (c.getRed() * f), (int) (c.getGreen() * f), (int) (c.getBlue() * f));
	}

	@Test
	void prevista() throws IOException {
		Path pasta = pasta();
		Map<Jeito, Integer> conta = new EnumMap<>(Jeito.class);
		int feitas = 0;
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ObrasDaQuedaTest.mundo(sal);
			for (Povoado m : ObrasDaQuedaTest.metropoles(r)) {
				PlantaDaMetropole planta = ObrasDaQuedaTest.planta(r, m, ObrasDaQuedaTest.TODAS);
				Plano q = planta.queda();
				if (q == null || conta.getOrDefault(q.jeito(), 0) >= POR_JEITO) {
					continue;
				}
				conta.merge(q.jeito(), 1, Integer::sum);
				desenhar(pasta, sal, r, planta, q, q.extensao(), PX, "inteira");
				// de perto: o núcleo com 20 blocos em volta, até ~2.400 px
				int[] perto = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
				Function<Predio, Volume> desenhos = ObrasDaQuedaTest.volumes(planta);
				for (long k : q.chunks()) {
					for (Coluna c : ObrasDaQueda.doChunk(q, planta, r.greide(), r.desgaste(), r.povoados(), desenhos,
							(int) (k >> 32) * 16, (int) k * 16, Set.of()).colunas()) {
						if (c.tipo() == Tipo.NUCLEO) {
							perto[0] = Math.min(perto[0], c.x() - 20);
							perto[1] = Math.min(perto[1], c.z() - 20);
							perto[2] = Math.max(perto[2], c.x() + 20);
							perto[3] = Math.max(perto[3], c.z() + 20);
						}
					}
				}
				int lado = Math.max(perto[2] - perto[0], perto[3] - perto[1]) + 1;
				desenhar(pasta, sal, r, planta, q, perto, Math.max(4, Math.min(10, 2400 / lado)), "perto");
				feitas++;
			}
			if (feitas >= 3 * POR_JEITO) {
				break;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prévia das obras da queda: %d quedas (%s) em %s%n", feitas, conta, pasta);
		assertTrue(feitas >= 3 * POR_JEITO, "poucas quedas na prévia: " + conta);
	}

	static void desenhar(Path pasta, long sal, Rodovias r, PlantaDaMetropole planta, Plano q, int[] ext, int px, String vista) throws IOException {
		int x0 = ext[0];
		int z0 = ext[1];
		int w = ext[2] - ext[0] + 1;
		int h = ext[3] - ext[1] + 1;
		int topo = 48;
		int legenda = alturaDaLegenda(w * px);
		BufferedImage img = new BufferedImage(w * px, h * px + topo + legenda, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setColor(new Color(0xE8E4D8));
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		// o chão de antes: as ruas (a pista, a calçada, o canteiro) e os lotes
		Function<Predio, Volume> desenhos = ObrasDaQuedaTest.volumes(planta);
		List<Predio> predios = planta.predios();
		Map<Long, List<Trecho>> ruasDoChunk = new HashMap<>();
		for (int z = ext[1]; z <= ext[3]; z++) {
			for (int x = ext[0]; x <= ext[2]; x++) {
				int cx0 = Math.floorDiv(x, 16) * 16;
				int cz0 = Math.floorDiv(z, 16) * 16;
				List<Trecho> ruas = ruasDoChunk.computeIfAbsent(ObrasDaQueda.chave(cx0, cz0), k -> ObrasDaQueda.ruasPerto(planta, cx0, cz0));
				Leito l = ruas.isEmpty() ? null : Leito.em(ruas, x, z);
				Color c = null;
				if (l != null && l.faixa() != Leito.Faixa.FORA) {
					c = switch (l.faixa()) {
						case PISTA -> PISTA;
						case CALCADA -> new Color(0xC8C8C0);
						default -> new Color(0x9AA890);
					};
				} else if (ObrasDaQuedaTest.loteEm(predios, x, z) != null) {
					Predio p = ObrasDaQuedaTest.loteEm(predios, x, z);
					QuedaNaMetropole.Corte co = q.corte(p);
					c = co != null && co.classe() == QuedaNaMetropole.Classe.ARRASADO ? new Color(0xE0B0A8) : new Color(0xD8CCB0);
					// o prédio (no desenho, o Volume de antes do corte da parte b: a coluna coberta, ou o piso, a base e a quadra abertos) mais
					// escuro que o quintal aberto (o que queima): o chão queimado encostado no prédio é o pé dele, não o risco contornando o lote
					String peca = ObrasDaQuedaTest.abertaNoDesenho(desenhos.apply(p), x - p.x0(), z - p.z0());
					if (peca == null || !ObrasDaQuedaTest.QUINTAL.contains(peca)) {
						c = escurecer(c, 0.84);
					}
				}
				if (c != null) {
					g.setColor(c);
					g.fillRect((x - x0) * px, (z - z0) * px + topo, px, px);
				}
			}
		}
		// as obras de cada chunk
		int nucleo = 0;
		int montes = 0;
		int queimadas = 0;
		int lajes = 0;
		for (long k : q.chunks()) {
			int cx = (int) (k >> 32);
			int cz = (int) k;
			for (Coluna c : ObrasDaQueda.doChunk(q, planta, r.greide(), r.desgaste(), r.povoados(), desenhos,
					cx * 16, cz * 16, Set.of()).colunas()) {
				Color cor;
				boolean rachada = false;
				boolean laje = false;
				if (c.tipo() == Tipo.NUCLEO) {
					nucleo++;
					int delta = q.marca(c.x(), c.z()).delta();
					cor = MATERIAIS.get(c.faixas().get(1).material());
					cor = delta < 0 ? escurecer(cor, Math.max(0.35, 1 + 0.12 * delta)) : delta > 0 ? brighter(cor, 0.18 * delta) : cor;
					// a laje solta em cima do topo: a cor dela, com a borda da cor do topo de baixo
					laje = c.faixas().stream().anyMatch(f -> f.material() == Material.LAJE_RACHADA);
					if (laje) {
						lajes++;
						g.setColor(cor);
						g.fillRect((c.x() - x0) * px, (c.z() - z0) * px + topo, px, px);
						cor = MATERIAIS.get(Material.LAJE_RACHADA);
					}
				} else if (c.tipo() == Tipo.MONTE) {
					montes++;
					double alto = q.monte(c.x(), c.z());
					cor = escurecer(new Color(0xC8A070), Math.max(0.45, 1 - alto * 0.1));
				} else {
					// o que o escritor faz, pela conta (a revisão de 10/10/2026: a faixa decide, nunca o formato do bloco): o tom da faixa QUEIMAR,
					// o preto (o queimado: o chão, o lote que não está de pé, o quintal aberto, a pista sem laje no fogo) ou o rachado (a pista em
					// rampa: o bloco e a laje), pintado na cor da pista de antes (⛑ a segunda revisão de 10/10/2026: o cinza mais escuro de antes
					// lia como fogo, e no jogo a cor não muda: o asfalto rachado e o asfalto têm a mesma média) com o ponto claro, de perto; a
					// calçada e o canteiro não têm a faixa
					rachada = (c.faixas().get(0).v() & ObrasDaQueda.RACHADO) != 0;
					cor = rachada ? PISTA : new Color(0x4A4038);
					queimadas++;
				}
				g.setColor(cor);
				if (laje && px >= 4) {
					// a laje: o quadrado de dentro (meio bloco, por cima do topo)
					g.fillRect((c.x() - x0) * px + 1, (c.z() - z0) * px + topo + 1, px - 2, px - 2);
				} else {
					g.fillRect((c.x() - x0) * px, (c.z() - z0) * px + topo, px, px);
				}
				if (rachada && px >= 4) {
					int d = Math.max(1, px / 3);
					g.setColor(PONTO_DA_RACHADA);
					g.fillRect((c.x() - x0) * px + (px - d) / 2, (c.z() - z0) * px + topo + (px - d) / 2, d, d);
				}
			}
		}
		// as árvores do canteiro nas zonas
		for (long k : q.chunks()) {
			int cx = (int) (k >> 32);
			int cz = (int) k;
			List<Trecho> ruas = ObrasDaQueda.ruasPerto(planta, cx * 16, cz * 16);
			for (int z = cz * 16; z < cz * 16 + 16; z++) {
				for (int x = cx * 16; x < cx * 16 + 16; x++) {
					Leito l = ruas.isEmpty() ? null : Leito.em(ruas, x, z);
					if (l == null || l.faixa() != Leito.Faixa.CANTEIRO) {
						continue;
					}
					int natural = Leito.arvoreDoCanteiro(l.rua(), l.estacao(), l.lado(), r.desgaste());
					if (natural == 0) {
						continue;
					}
					int altura = ObrasDaQueda.arvore(List.of(q), x, z, natural, Set.of());
					g.setColor(altura == natural ? new Color(0x2E7A28) : altura == 1 ? new Color(0x8AC060) : new Color(0xD04040));
					int ox = (x - x0) * px;
					int oz = (z - z0) * px + topo;
					g.fillOval(ox - 2, oz - 2, px + 4, px + 4);
				}
			}
		}
		// as faixas de pedestre e o mobiliário
		Sinalizacao s = ObrasDaQuedaTest.sinalizacao(r, planta, Set.of());
		g.setColor(Color.WHITE);
		for (Sinalizacao.Pintura p : s.pinturas()) {
			if (p.x() >= ext[0] && p.x() <= ext[2] && p.z() >= ext[1] && p.z() <= ext[3]) {
				g.fillRect((p.x() - x0) * px + 1, (p.z() - z0) * px + topo + 1, px - 1, px - 1);
			}
		}
		Map<Long, Sinalizacao.NaQueda> forcados = new HashMap<>();
		for (Sinalizacao.NaQueda nq : s.naQueda()) {
			forcados.put(ObrasDaQueda.chave(nq.x(), nq.z()), nq);
		}
		int objetos = 0;
		for (Sinalizacao.Objeto o : s.objetos()) {
			if (o.x() < ext[0] || o.x() > ext[2] || o.z() < ext[1] || o.z() > ext[3] || o.tipo() == Sinalizacao.Tipo.CRUZAMENTO
					|| o.tipo() == Sinalizacao.Tipo.FAIXA) {
				continue;
			}
			objetos++;
			boolean mudado = q.zona(o.x(), o.z()) != Zona.FORA;
			Color cor = switch (o.tipo()) {
				case SEMAFORO -> new Color(0x1050E0);
				case PONTO_METROPOLE -> new Color(0x9030C0);
				default -> new Color(0x10B0C0);
			};
			for (Sinalizacao.Bloco b : o.blocos()) {
				g.setColor(mudado ? new Color(0xF08020) : cor);
				g.fillRect((b.x() - x0) * px, (b.z() - z0) * px + topo, px, px);
			}
			g.setColor(cor);
			g.drawRect((o.x() - x0) * px - 2, (o.z() - z0) * px + topo - 2, px + 3, px + 3);
		}
		g.setStroke(new BasicStroke(2f));
		for (Sinalizacao.NaQueda nq : s.naQueda()) {
			if (!nq.depois().startsWith("nao_nasce") || nq.x() < ext[0] || nq.x() > ext[2] || nq.z() < ext[1] || nq.z() > ext[3]) {
				continue;
			}
			g.setColor(new Color(0xE01010));
			int ox = (nq.x() - x0) * px + px / 2;
			int oz = (nq.z() - z0) * px + topo + px / 2;
			g.drawLine(ox - 4, oz - 4, ox + 4, oz + 4);
			g.drawLine(ox - 4, oz + 4, ox + 4, oz - 4);
		}
		// os postes de luz: de pé, mudado pela queda (o caído deitado), não nasceu
		int postes = 0;
		int apagados = 0;
		for (Trecho t : planta.ruas()) {
			if (!ObrasDaQuedaTest.encosta(t, ext)) {
				continue;
			}
			for (PostesDeLuz.Poste p : PostesDeLuz.doTrecho(t, r.desgaste())) {
				if (p.x() < ext[0] || p.x() > ext[2] || p.z() < ext[1] || p.z() > ext[3]) {
					continue;
				}
				PostesDeLuz.Poste d = ObrasDaQueda.poste(List.of(q), p, Set.of());
				int ox = (p.x() - x0) * px;
				int oz = (p.z() - z0) * px + topo;
				if (d == null) {
					apagados++;
					g.setColor(new Color(0xE01010));
					g.drawLine(ox - 3, oz - 3, ox + px + 3, oz + px + 3);
					g.drawLine(ox - 3, oz + px + 3, ox + px + 3, oz - 3);
					continue;
				}
				postes++;
				g.setColor(d != p ? new Color(0xF0A020) : new Color(0x303030));
				for (PostesDeLuz.Peca pc : PostesDeLuz.pecas(d)) {
					g.fillRect((p.x() + pc.dx() - x0) * px, (p.z() + pc.dz() - z0) * px + topo, px, px);
				}
			}
		}
		// a linha: E → T (o voo, azul) e T → S (o deslize, preto)
		double[] e = q.entrada();
		double[] t = q.toque();
		double[] sp = q.parada();
		g.setStroke(new BasicStroke(1.5f));
		g.setColor(new Color(0x1030C0));
		g.drawLine((int) ((e[0] - x0) * px), (int) ((e[2] - z0) * px) + topo, (int) ((t[0] - x0) * px), (int) ((t[2] - z0) * px) + topo);
		g.setColor(Color.BLACK);
		g.drawLine((int) ((t[0] - x0) * px), (int) ((t[2] - z0) * px) + topo, (int) ((sp[0] - x0) * px), (int) ((sp[2] - z0) * px) + topo);
		// o título e a legenda
		g.setColor(Color.BLACK);
		g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
		String titulo = String.format(Locale.ROOT, "%s, %s, mundo %d: %d colunas do núcleo (%d com a laje solta), %d de monte, %d queimadas; %d postes de pé "
				+ "(%d não nascem), %d objetos", q.jeito(), q.familia(), sal, nucleo, lajes, montes, queimadas, postes, apagados, objetos);
		g.drawString(titulo, 6, 18);
		g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
		g.drawString(String.format(Locale.ROOT, "%s em (%d, %d); E→T azul, T→S preto; 1 bloco = %d px", q.metropole().tipo(), q.metropole().x(),
				q.metropole().z(), px), 6, 36);
		legenda(g, img.getWidth(), img.getHeight() - legenda);
		g.dispose();
		String nome = String.format(Locale.ROOT, "obras_%s_%d_%d_%d_%s.png", q.jeito().name().toLowerCase(Locale.ROOT), sal, q.metropole().x(), q.metropole().z(), vista);
		ImageIO.write(img, "png", pasta.resolve(nome).toFile());
	}

	static Color brighter(Color c, double f) {
		return new Color(Math.min(255, (int) (c.getRed() + (255 - c.getRed()) * f)), Math.min(255, (int) (c.getGreen() + (255 - c.getGreen()) * f)),
				Math.min(255, (int) (c.getBlue() + (255 - c.getBlue()) * f)));
	}

	/** A altura que a legenda pede nesta largura (a legenda desenhada numa imagem de rascunho: as linhas dependem do texto). */
	static int alturaDaLegenda(int largura) {
		BufferedImage rascunho = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = rascunho.createGraphics();
		int y = legenda(g, largura, 0);
		g.dispose();
		return y + 10;
	}

	/** Desenha a legenda a partir de y0; devolve o y da última linha. */
	static int legenda(Graphics2D g, int largura, int y0) {
		List<Object[]> itens = new ArrayList<>();
		itens.add(new Object[] {"asfalto rachado", MATERIAIS.get(Material.ASFALTO_RACHADO)});
		itens.add(new Object[] {"calçada esmagada", MATERIAIS.get(Material.CALCADA)});
		itens.add(new Object[] {"chão do lote", MATERIAIS.get(Material.CHAO)});
		itens.add(new Object[] {"terra revirada (mais escura: mais funda)", MATERIAIS.get(Material.TERRA)});
		itens.add(new Object[] {"areia da idade", MATERIAIS.get(Material.COBERTURA)});
		itens.add(new Object[] {"concreto queimado", MATERIAIS.get(Material.CONCRETO_QUEIMADO)});
		itens.add(new Object[] {"chão queimado (núcleo)", MATERIAIS.get(Material.CHAO_QUEIMADO)});
		itens.add(new Object[] {"laje solta de asfalto rachado (na beira; a borda, o topo de baixo)", MATERIAIS.get(Material.LAJE_RACHADA)});
		itens.add(new Object[] {"entulho (o lote arrasado e a rua da faixa larga)", MATERIAIS.get(Material.ENTULHO)});
		itens.add(new Object[] {"concreto rachado (os riscos no lote arrasado)", MATERIAIS.get(Material.CONCRETO_RACHADO)});
		itens.add(new Object[] {"monte (mais escuro: mais alto)", new Color(0xC8A070)});
		itens.add(new Object[] {"queimado fora do núcleo (o chão, o lote aberto, o quintal aberto, a pista preta)", new Color(0x4A4038)});
		itens.add(new Object[] {"pista (a rachada no fogo tem a mesma cor: no bioma comum, nada muda)", PISTA});
		itens.add(new Object[] {"ponto claro, de perto: a pista rachada no fogo", PONTO_DA_RACHADA});
		itens.add(new Object[] {"calçada", new Color(0xC8C8C0)});
		itens.add(new Object[] {"canteiro", new Color(0x9AA890)});
		itens.add(new Object[] {"lote: o quintal aberto", new Color(0xD8CCB0)});
		itens.add(new Object[] {"lote: o prédio (o coberto, o piso, a base, a quadra)", escurecer(new Color(0xD8CCB0), 0.84)});
		itens.add(new Object[] {"lote arrasado (o quintal; o prédio, mais escuro)", new Color(0xE0B0A8)});
		itens.add(new Object[] {"árvore inteira", new Color(0x2E7A28)});
		itens.add(new Object[] {"árvore toco", new Color(0x8AC060)});
		itens.add(new Object[] {"árvore saiu", new Color(0xD04040)});
		itens.add(new Object[] {"poste de pé", new Color(0x303030)});
		itens.add(new Object[] {"poste mudado", new Color(0xF0A020)});
		itens.add(new Object[] {"objeto forçado", new Color(0xF08020)});
		itens.add(new Object[] {"semáforo", new Color(0x1050E0)});
		itens.add(new Object[] {"placa", new Color(0x10B0C0)});
		itens.add(new Object[] {"abrigo", new Color(0x9030C0)});
		itens.add(new Object[] {"não nasceu (x)", new Color(0xE01010)});
		g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
		java.awt.FontMetrics fm = g.getFontMetrics();
		int x = 6;
		int y = y0 + 14;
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
		return y;
	}
}
