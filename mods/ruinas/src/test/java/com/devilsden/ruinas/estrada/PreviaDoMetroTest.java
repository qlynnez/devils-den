package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Acesso;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Classe;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Estacao;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Linha;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Coluna;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Faixa;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Material;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * A PRÉVIA do metrô (M4A1c), sem jogo: os cortes do plano (PlanoDoMetro) em PNG, cada bloco pintado pelo material, com a
 * linha do asfalto da avenida e o chão aplainado em cima. Os cortes de través (a vala e a estação da rasa, o tubo e o
 * mezanino da funda), os de ao longo (a plataforma, a escada do acesso, a escada do mezanino, a baldeação) e o desabamento.
 * É para o agente conferir a geometria; quem aprova é a foto no jogo. Os PNG vão para a pasta da variável
 * DEVILSDEN_PREVIAS, ou para java.io.tmpdir/devilsden-previas-metro.
 */
class PreviaDoMetroTest {
	private static final int ESCALA = 14;
	private static final Map<Material, Color> CORES = new EnumMap<>(Material.class);

	static {
		CORES.put(Material.AR, new Color(205, 225, 240));
		CORES.put(Material.CONCRETO, new Color(150, 150, 145));
		CORES.put(Material.CONCRETO_RACHADO, new Color(120, 118, 112));
		CORES.put(Material.ADUELA, new Color(130, 128, 120));
		CORES.put(Material.AZULEJO, new Color(225, 222, 210));
		CORES.put(Material.LASTRO, new Color(110, 105, 98));
		CORES.put(Material.LASTRO_INCLINADO, new Color(110, 105, 98));
		CORES.put(Material.TRILHO, new Color(140, 80, 45));
		CORES.put(Material.PARA_CHOQUE, new Color(190, 50, 40));
		CORES.put(Material.CALCADA, new Color(175, 170, 160));
		CORES.put(Material.LAJE_DE_CALCADA, new Color(195, 190, 180));
		CORES.put(Material.BORDA, new Color(210, 185, 60));
		CORES.put(Material.LAJE_DE_CONCRETO, new Color(170, 170, 165));
		CORES.put(Material.LAJE_DE_ENTULHO, new Color(160, 150, 140));
		CORES.put(Material.ESCADA, new Color(90, 140, 200));
		CORES.put(Material.POSTE, new Color(60, 60, 70));
		// as juntas em toda parte (07/10/2026): o pé partido do totem caído e o cano deitado no patamar
		CORES.put(Material.PECA_DO_POSTE, new Color(75, 75, 88));
		CORES.put(Material.POSTE_CAIDO, new Color(48, 48, 58));
		CORES.put(Material.VIGA, new Color(120, 70, 40));
		CORES.put(Material.LUMINARIA, new Color(250, 250, 120));
		CORES.put(Material.LUMINARIA_DE_TETO, new Color(255, 240, 80));
		CORES.put(Material.PAINEL, new Color(200, 40, 40));
		CORES.put(Material.PLACA, new Color(30, 50, 150));
		CORES.put(Material.GRADE, new Color(40, 40, 40));
		CORES.put(Material.VIDRO_SUJO, new Color(150, 200, 200));
		CORES.put(Material.VIDRO_QUEBRADO, new Color(120, 170, 170));
		CORES.put(Material.ENTULHO, new Color(140, 120, 100));
		CORES.put(Material.VERGALHAO, new Color(100, 50, 30));
		CORES.put(Material.CHAPA, new Color(130, 75, 45));
		CORES.put(Material.ATERRO, new Color(120, 90, 60));
		CORES.put(Material.COBERTURA, new Color(210, 190, 120));
		// a decoração parte 3 (a frente 1R, 18/10/2026): o painel de anúncio, a faixa do mapa, o número pintado e o orelhão
		CORES.put(Material.ANUNCIO, new Color(200, 60, 160));
		CORES.put(Material.MAPA, new Color(240, 240, 230));
		CORES.put(Material.NUMERO, new Color(250, 220, 40));
		CORES.put(Material.ORELHAO, new Color(230, 110, 30));
		// a frente 2R (30/10/2026): a catraca, o portão de serviço, a máquina de bilhetes, o guichê e o portão sanfonado
		CORES.put(Material.CATRACA, new Color(190, 196, 202));
		CORES.put(Material.PORTAO_DE_SERVICO, new Color(150, 200, 220));
		CORES.put(Material.MAQUINA, new Color(60, 140, 200));
		CORES.put(Material.GUICHE, new Color(170, 210, 220));
		CORES.put(Material.SANFONADO, new Color(90, 110, 90));
		CORES.put(Material.LIMPAR_ACIMA, new Color(240, 240, 255));
	}

	private static final Color TERRA = new Color(92, 72, 52);
	private static final Color CEU = new Color(235, 245, 255);

	/** O material final de cada (x, y, z), lendo o plano do chunk (guardado). */
	private static final class Mundo {
		final PlantaDaMetropole p;
		final Map<Long, Map<Long, Coluna>> chunks = new HashMap<>();

		Mundo(PlantaDaMetropole p) {
			this.p = p;
		}

		Coluna coluna(int x, int z) {
			int cx = Math.floorDiv(x, 16);
			int cz = Math.floorDiv(z, 16);
			long k = ((long) cx << 32) ^ (cz & 0xFFFFFFFFL);
			Map<Long, Coluna> c = this.chunks.computeIfAbsent(k, kk -> {
				Map<Long, Coluna> m = new HashMap<>();
				for (Coluna col : PlanoDoMetro.doChunk(this.p.metro(), cx * 16, cz * 16).colunas()) {
					m.put(((long) col.x() << 32) ^ (col.z() & 0xFFFFFFFFL), col);
				}
				return m;
			});
			return c.get(((long) x << 32) ^ (z & 0xFFFFFFFFL));
		}

		/** A cor de (x, y, z): o último material do plano ali; sem plano, a terra até o chão aplainado e o céu em cima. */
		Color cor(int x, int y, int z) {
			Coluna c = this.coluna(x, z);
			Material m = null;
			if (c != null) {
				for (Faixa f : c.faixas()) {
					if (f.material() == Material.LIMPAR_ACIMA) {
						if (y >= f.y0()) {
							m = Material.AR;
						}
					} else if (y >= f.y0() && y <= f.y1()) {
						m = f.material();
					}
				}
			}
			if (m != null) {
				// o material sem cor sai no MAGENTA de alerta (o get dava null, e o setColor(null) deixava a cor do pixel anterior)
				return CORES.getOrDefault(m, Color.MAGENTA);
			}
			// o chão aplainado; no canto da praça, o calçamento dele (Rotatoria.chaoDaPraca, a altura do canto)
			return y <= this.p.rotatoria().chaoDaPraca(x, z) ? TERRA : CEU;
		}
	}

	private static Path pasta() throws IOException {
		String e = System.getenv("DEVILSDEN_PREVIAS");
		Path p = e != null ? Path.of(e) : Path.of(System.getProperty("java.io.tmpdir"), "devilsden-previas-metro");
		Files.createDirectories(p);
		return p;
	}

	/**
	 * Um corte da linha: de través (na fileira s, l de −largura a +largura) ou ao longo (no lado l, s de s0 a s1), de y0 a
	 * y1. A linha vermelha fina é o topo do asfalto da avenida.
	 */
	private static File corte(Mundo w, Linha l, boolean deTraves, int fixo, int de, int ate, int y0, int y1, String nome) throws IOException {
		int largura = ate - de + 1;
		int altura = y1 - y0 + 1;
		BufferedImage img = new BufferedImage(largura * ESCALA, altura * ESCALA, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		for (int i = 0; i < largura; i++) {
			int s = deTraves ? fixo : de + i;
			int lado = deTraves ? de + i : fixo;
			int x = l.x(s, lado);
			int z = l.z(s, lado);
			for (int y = y0; y <= y1; y++) {
				g.setColor(w.cor(x, y, z));
				g.fillRect(i * ESCALA, (y1 - y) * ESCALA, ESCALA, ESCALA);
			}
			g.setColor(Color.RED);
			int h = (int) Math.floor(l.asfaltoEm(s)) + 1;
			g.fillRect(i * ESCALA, (y1 - h) * ESCALA, ESCALA, 1);
		}
		g.setColor(new Color(0, 0, 0, 40));
		for (int i = 0; i <= largura; i++) {
			g.drawLine(i * ESCALA, 0, i * ESCALA, altura * ESCALA);
		}
		g.dispose();
		File f = pasta().resolve(nome + ".png").toFile();
		ImageIO.write(img, "png", f);
		return f;
	}

	/** A cidade vista de cima, 2 px por bloco: as ruas, os prédios (contorno), as linhas do metrô, as caixas e os acessos. */
	private static void vistaDeCima(PlantaDaMetropole p, String nome) throws IOException {
		Povoado c = p.metropole();
		int r = c.raio() + 10;
		int esc = 2;
		BufferedImage img = new BufferedImage(2 * r * esc, 2 * r * esc, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(new Color(58, 54, 50));
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		int x0 = c.x() - r;
		int z0 = c.z() - r;
		g.setColor(new Color(110, 106, 100));
		for (Povoados.Trecho t : p.ruas()) {
			int m = t.via() == Povoados.Via.AVENIDA ? 7 : 4;
			int xa = Math.min(t.a().x(), t.b().x()) - m;
			int xb = Math.max(t.a().x(), t.b().x()) + m;
			int za = Math.min(t.a().z(), t.b().z()) - m;
			int zb = Math.max(t.a().z(), t.b().z()) + m;
			g.fillRect((xa - x0) * esc, (za - z0) * esc, (xb - xa + 1) * esc, (zb - za + 1) * esc);
		}
		g.setColor(new Color(150, 130, 100));
		for (com.devilsden.ruinas.cidade.Predio pr : p.predios()) {
			g.drawRect((pr.x0() - x0) * esc, (pr.z0() - z0) * esc, (pr.x1() - pr.x0() + 1) * esc - 1, (pr.z1() - pr.z0() + 1) * esc - 1);
		}
		PlantaDoMetro m = p.metro();
		Color[] cores = {new Color(210, 60, 50), new Color(60, 120, 220), new Color(70, 180, 90), new Color(240, 200, 60)};
		for (Linha l : m.linhas()) {
			g.setColor(cores[l.cor() & 3]);
			int largura = l.classe() == Classe.RASA ? 5 : 7;
			int xa = Math.min(l.x(l.de(), -largura), l.x(l.ate(), largura));
			int xb = Math.max(l.x(l.de(), -largura), l.x(l.ate(), largura));
			int za = Math.min(l.z(l.de(), -largura), l.z(l.ate(), largura));
			int zb = Math.max(l.z(l.de(), -largura), l.z(l.ate(), largura));
			g.fillRect((xa - x0) * esc, (za - z0) * esc, (xb - xa + 1) * esc, (zb - za + 1) * esc);
		}
		for (Estacao e : m.estacoes()) {
			Linha l = m.linhas().get(e.linha());
			int xa = Math.min(l.x(e.s() - 24, -8), l.x(e.s() + 24, 8));
			int xb = Math.max(l.x(e.s() - 24, -8), l.x(e.s() + 24, 8));
			int za = Math.min(l.z(e.s() - 24, -8), l.z(e.s() + 24, 8));
			int zb = Math.max(l.z(e.s() - 24, -8), l.z(e.s() + 24, 8));
			g.setColor(e.baldeacao() ? Color.WHITE : Color.BLACK);
			g.drawRect((xa - x0) * esc, (za - z0) * esc, (xb - xa + 1) * esc, (zb - za + 1) * esc);
		}
		g.setColor(Color.WHITE);
		for (int[] q : m.reservas()) {
			g.fillRect((q[0] - x0) * esc, (q[1] - z0) * esc, (q[2] - q[0] + 1) * esc, (q[3] - q[1] + 1) * esc);
		}
		g.setColor(new Color(255, 140, 0));
		for (PlantaDoMetro.Desabamento d : m.desabamentos()) {
			Linha l = m.linhas().get(d.linha());
			g.fillOval((l.x(d.meio(), 0) - x0 - 6) * esc, (l.z(d.meio(), 0) - z0 - 6) * esc, 12 * esc, 12 * esc);
		}
		g.dispose();
		ImageIO.write(img, "png", pasta().resolve(nome + ".png").toFile());
	}

	private static PlantaDaMetropole planta(int raio, long semente) {
		Povoado m = new Povoado(Povoados.Tipo.METROPOLE, 5000, -3000, raio, semente);
		Greide g = new Greide((x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
		return PlantaDaMetropole.de(m, new Povoados(91, (x, z) -> false), g, List.of(), new double[] {25, 25, 25, 25});
	}

	/** Cada material do plano tem a sua cor: o material novo sem cor reprova aqui, em vez de sair calado na prévia. */
	@Test
	void cadaMaterialDoPlanoTemCor() {
		for (Material m : Material.values()) {
			assertTrue(CORES.containsKey(m), "o material " + m + " sem cor na prévia do metrô");
		}
	}

	@Test
	void osCortesDoMetro() throws IOException {
		// uma cidade com a rasa e a funda (com o mezanino) e a baldeação
		PlantaDaMetropole p = null;
		for (long semente = 1; semente < 400 && p == null; semente++) {
			PlantaDaMetropole c = planta(512, semente);
			PlantaDoMetro m = c.metro();
			if (m == null) {
				continue;
			}
			boolean rasa = false;
			boolean mezanino = false;
			boolean baldeacao = false;
			for (Estacao e : m.estacoes()) {
				Classe k = m.linhas().get(e.linha()).classe();
				rasa |= k == Classe.RASA && !e.baldeacao();
				mezanino |= k == Classe.FUNDA && !e.baldeacao();
				baldeacao |= e.baldeacao();
			}
			if (rasa && mezanino && baldeacao) {
				p = c;
			}
		}
		assertNotNull(p, "nenhuma cidade com rasa, funda e baldeação");
		PlantaDoMetro m = p.metro();
		Mundo w = new Mundo(p);
		int feitos = 0;
		for (Estacao e : m.estacoes()) {
			Linha l = m.linhas().get(e.linha());
			int y = Math.floorDiv(e.topo(), 16);
			int h = (int) Math.floor(l.asfaltoEm(e.s()));
			String classe = l.classe().name().toLowerCase();
			if (e.baldeacao() && l.classe() == Classe.FUNDA) {
				corte(w, l, false, 0, e.s() - 30, e.s() + 30, y - 4, h + 6, "metro_baldeacao_ao_longo");
				corte(w, l, true, e.s() + 14, -12, 12, y - 4, h + 6, "metro_baldeacao_traves");
				feitos += 2;
				continue;
			}
			if (e.baldeacao()) {
				continue;
			}
			corte(w, l, true, e.s() + 10, -16, 16, y - 4, h + 6, "metro_estacao_" + classe + "_traves");
			corte(w, l, false, l.classe() == Classe.RASA ? 5 : 0, e.s() - 34, e.s() + 34, y - 4, h + 6, "metro_estacao_" + classe + "_ao_longo");
			feitos += 2;
		}
		// os túneis (o meio entre duas estações)
		for (Linha l : m.linhas()) {
			List<Estacao> es = m.estacoesDa(l.numero());
			if (es.size() >= 2) {
				int s = (es.get(0).s() + es.get(1).s()) / 2;
				int y = Math.floorDiv(l.topoEm(s), 16);
				int h = (int) Math.floor(l.asfaltoEm(s));
				corte(w, l, true, s, -10, 10, y - 4, h + 4, "metro_tunel_" + l.classe().name().toLowerCase() + "_traves");
				corte(w, l, false, l.classe() == Classe.RASA ? 2 : 4, es.get(0).s() - 30, es.get(1).s() + 30, y - 14, h + 4,
						"metro_perfil_" + l.classe().name().toLowerCase());
				feitos += 2;
			}
		}
		// um acesso de cada tipo, ao longo da escada (no meio dela) e de través
		boolean avenida = false;
		boolean praca = false;
		for (Acesso a : m.acessos()) {
			if (a.naPraca() ? praca : avenida) {
				continue;
			}
			Linha l = m.linhas().get(a.linha());
			int f = (int) Math.floor(a.piso());
			int fim = a.s0() + a.sentido() * (a.comprimento() + 2);
			String n = a.naPraca() ? "praca" : "avenida";
			corte(w, l, false, a.lado() * (a.ladoDe() + 2), Math.min(a.s0() - a.sentido() * 4, fim), Math.max(a.s0() - a.sentido() * 4, fim), f - 4,
					a.topoDaEscada() + 7, "metro_acesso_" + n + "_ao_longo");
			corte(w, l, true, a.s0() + a.sentido(), -16, 16, f - 4, a.topoDaEscada() + 7, "metro_acesso_" + n + "_traves");
			feitos += 2;
			if (a.naPraca()) {
				praca = true;
			} else {
				avenida = true;
			}
		}
		// um desabamento de cada tipo (de outras cidades, se esta não tem), o acesso da praça, as escadas com a cobertura
		// inteira (na praça e na avenida), a fileira da viga numa estação rasa sem pilares e a ponta caída da baldeação funda:
		// 5 + 1 + 2 + 1 + 1 cortes
		java.util.Set<String> vistos = new java.util.HashSet<>();
		for (long semente = 1; semente < 300 && vistos.size() < 10; semente++) {
			PlantaDaMetropole c = semente == p.metropole().semente() ? p : planta(500 + (int) (semente % 20), semente);
			if (c.metro() == null) {
				continue;
			}
			Mundo wc = c == p ? w : new Mundo(c);
			for (PlantaDoMetro.Desabamento d : c.metro().desabamentos()) {
				Linha l = c.metro().linhas().get(d.linha());
				if (!vistos.add(d.tipo().name() + l.classe())) {
					continue;
				}
				int y = Math.floorDiv(l.topoEm(d.meio()), 16);
				int h = (int) Math.floor(l.asfaltoEm(d.meio()));
				String n = "metro_desabamento_" + d.tipo().name().toLowerCase() + "_" + l.classe().name().toLowerCase();
				corte(wc, l, false, l.classe() == Classe.RASA ? d.lado() * 3 : 4, d.s0() - 6, d.s1() + 6, y - 3, h + 4, n + "_ao_longo");
				corte(wc, l, true, d.meio(), -8, 8, y - 3, h + 4, n + "_traves");
				feitos += 2;
			}
			for (Acesso a : c.metro().acessos()) {
				if (a.naPraca() && vistos.add("praca")) {
					Linha l = c.metro().linhas().get(a.linha());
					int f = (int) Math.floor(a.piso());
					int fim = a.s0() + a.sentido() * (a.comprimento() + 2);
					corte(wc, l, false, a.lado() * (a.ladoDe() + 2), Math.min(a.s0() - a.sentido() * 4, fim), Math.max(a.s0() - a.sentido() * 4, fim),
							f - 4, a.topoDaEscada() + 7, "metro_acesso_praca_ao_longo_" + l.classe().name().toLowerCase());
					feitos++;
				}
				// a escada com a cobertura inteira e o totem de pé, na praça e na avenida: o corte no meio e o da parede do
				// totem (o pilar do canto da cobertura e o totem não dividem a coluna)
				String n = a.naPraca() ? "praca" : "avenida";
				if (a.cobertura() == PlantaDoMetro.EstadoDaCobertura.INTEIRA && a.totem() == PlantaDoMetro.EstadoDoTotem.DE_PE
						&& vistos.add("inteira_" + n)) {
					Linha l = c.metro().linhas().get(a.linha());
					int f = (int) Math.floor(a.piso());
					int fim = a.s0() + a.sentido() * (a.comprimento() + 2);
					int ini = a.s0() - a.sentido() * 4;
					for (int j : new int[] {2, a.naPraca() ? 4 : 0}) {
						corte(wc, l, false, a.lado() * (a.ladoDe() + j), Math.min(ini, fim), Math.max(ini, fim), f - 4, a.topoDaEscada() + 7,
								"metro_acesso_" + n + "_inteira_j" + j);
						feitos++;
					}
				}
			}
			for (Estacao e : c.metro().estacoes()) {
				Linha l = c.metro().linhas().get(e.linha());
				int y = Math.floorDiv(e.topo(), 16);
				int h = (int) Math.floor(l.asfaltoEm(e.s()));
				// a fileira da viga (a cada 8, no meio de cada 8) da estação rasa sem pilares: pendurada nas plataformas,
				// encaixada no teto por cima das vias
				if (l.classe() == Classe.RASA && !e.pilares() && !e.baldeacao() && vistos.add("vigas")) {
					corte(wc, l, true, e.s() + 4, -10, 10, y - 3, y + 9, "metro_estacao_rasa_vigas_traves");
					feitos++;
				}
				// a ponta caída da baldeação funda (o salão até Y + 5): a rampa, o vergalhão e o teto rachado no teto dela
				if (l.classe() == Classe.FUNDA && e.baldeacao() && e.pontaCaida() != 0 && vistos.add("ponta_baldeacao")) {
					int ponta = e.s() + e.pontaCaida() * PlantaDoMetro.MEIA_CAIXA;
					corte(wc, l, false, 0, Math.min(e.s(), ponta + e.pontaCaida() * 4), Math.max(e.s(), ponta + e.pontaCaida() * 4), y - 3, h + 4,
							"metro_ponta_caida_baldeacao_ao_longo");
					feitos++;
				}
			}
		}
		vistaDeCima(p, "metro_de_cima");
		System.out.printf("[medida] prévia do metrô: %d cortes em %s (metrópole de raio %d, semente %d)%n", feitos, pasta(), p.metropole().raio(),
				p.metropole().semente());
		assertTrue(feitos >= 6);
	}
}
