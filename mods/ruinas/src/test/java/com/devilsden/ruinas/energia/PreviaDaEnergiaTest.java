package com.devilsden.ruinas.energia;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.estrada.FichaDosFios;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.PostesDeLuz;
import com.devilsden.ruinas.estrada.RedeDaRodovia;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.Desenhos;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.industria.PreviaDaIndustriaTest;
import com.devilsden.ruinas.industria.PreviaDaIndustriaTest.Celula;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * AS PRÉVIAS DA ENERGIA sem o jogo (a atualização de variação, a frente 1E, 17/10/2026; o plano §2.3, item 5: o agente abre e julga): em
 * isométrica, as subestações da metrópole (3 sementes) e da vila (as 6 formas), as 3 formas da subestação da planta, as torres da linha (a
 * reta e a diagonal, nos 4 estados); de lado, um vão de cada regime da rodovia com os postes e os fios (a curva da FichaDosFios) e um vão da
 * linha com os cabos. Os PNG vão para a pasta DEVILSDEN_PREVIAS (ou o temporário).
 */
class PreviaDaEnergiaTest {
	@Test
	void desenhaASubestacoesETorres() throws IOException {
		Path pasta = PreviaDaIndustriaTest.pasta();
		int feitos = 0;
		for (int k = 0; k < 3; k++) {
			DesenhosDaEnergia.Desenho d = DesenhosDaEnergia.grande(9100 + k * 77L, k == 2 ? 0.4 : 0.9);
			feitos += salvar(pasta, "energia_subestacao_metropole_" + k, d.obra(), d.descricao());
		}
		for (int k = 0, achadas = 0; k < 60 && achadas < 6; k++) {
			DesenhosDaEnergia.Desenho d = DesenhosDaEnergia.daVila(5200 + k, 0.75);
			File f = pasta.resolve("energia_subestacao_vila_" + d.forma() + ".png").toFile();
			if (!f.exists() || k < 6) {
				feitos += salvar(pasta, "energia_subestacao_vila_" + d.forma(), d.obra(), d.descricao());
				achadas++;
			}
		}
		for (Desenhos.FormaDaSubestacao f : Desenhos.FormaDaSubestacao.values()) {
			Obra o = new Obra(22, 30, 18, 3);
			Desenhos.subestacaoPequena(o, 2, 2, f, 0, false, 0.2, new java.util.SplittableRandom(11));
			o.suporte();
			feitos += salvar(pasta, "energia_subestacao_da_planta_" + f.name().toLowerCase(Locale.ROOT), o.compactar(), "a subestação da planta: " + f);
		}
		int i = 0;
		// a diagonal no giro 3, posta como no mundo (virada para o leste; a revisão da 1E, 17/10/2026): na isométrica, a diagonal posta para o
		// norte cai de frente para quem olha e some atrás do corpo; a do giro 3 sai de lado
		for (int giro : new int[] {0, 3}) {
			for (LinhasDeTransmissao.EstadoDaTorre e : LinhasDeTransmissao.EstadoDaTorre.values()) {
				LinhasDeTransmissao.Torre t = new LinhasDeTransmissao.Torre(100, 100, 0, 32, 0, i++, e, giro, false);
				feitos += salvar(pasta, "energia_torre_" + (giro == 0 ? "reta" : "diagonal") + "_" + e.name().toLowerCase(Locale.ROOT), TorresDaLinha.desenho(t),
						"a torre " + e, giro == 3 ? Frente.LESTE : Frente.NORTE);
			}
		}
		assertTrue(feitos >= 15, "prévias: " + feitos);
	}

	private static int salvar(Path pasta, String nome, Obra.Pronta obra, String descricao) throws IOException {
		return salvar(pasta, nome, obra, descricao, Frente.NORTE);
	}

	private static int salvar(Path pasta, String nome, Obra.Pronta obra, String descricao, Frente frente) throws IOException {
		List<Celula> cel = new ArrayList<>();
		for (int u = 0; u < obra.lu(); u++) {
			for (int v = 0; v < obra.lv(); v++) {
				cel.add(new Celula(u, -1, v, 0x8C8A84));
			}
		}
		PreviaDaIndustriaTest.somar(cel, new Colocada(obra, 0, 0, 0, frente));
		File f = pasta.resolve(nome + ".png").toFile();
		ImageIO.write(PreviaDaIndustriaTest.iso(cel, 8), "png", f);
		System.out.println("[medida] prévia: " + f + " (" + descricao + ")");
		return 1;
	}

	/**
	 * De lado, os fios: no mundo 11, o primeiro pedaço de cada regime com fio (a ILUMINADA e a MADEIRA) e uma sequência derrubada; 6 postes
	 * seguidos, o perfil ao longo da rodovia (a estação no x, a altura no y): os postes, os fios (cada pedaço da FichaDosFios em 24 passos) e o
	 * chão. E um vão da linha de alta tensão (as torres e os cabos).
	 */
	@Test
	void desenhaOsFiosDeLado() throws IOException {
		Path pasta = PreviaDaIndustriaTest.pasta();
		Rodovias r = HashDeAntes.comTudo();
		Greide g = r.greide();
		int feitos = 0;
		for (String alvo : new String[] {"ILUMINADA", "MADEIRA", "DERRUBADA"}) {
			boolean achou = false;
			for (Trecho t : com.devilsden.ruinas.estrada.RedeDaRodoviaTest.rodovias(r)) {
				List<RedeDaRodovia.Pedaco> pedacos = RedeDaRodovia.pedacos(t, r.desgaste());
				for (RedeDaRodovia.Pedaco p : pedacos) {
					boolean serve = alvo.equals("DERRUBADA") ? p.derrubada0() >= 0 : p.regime().name().equals(alvo) && p.comFio() && p.s1() - p.s0() > 500;
					if (!serve) {
						continue;
					}
					double s0 = alvo.equals("DERRUBADA") ? p.derrubada0() - 150 : (p.s0() + p.s1()) / 2 - 150;
					List<PostesDeLuz.Poste> postes = PostesDeLuz.entre(t, r.desgaste(), s0, s0 + 300);
					BufferedImage img = new BufferedImage(1200, 260, BufferedImage.TYPE_INT_RGB);
					Graphics2D gr = img.createGraphics();
					gr.setColor(new Color(0xC8D4DC));
					gr.fillRect(0, 0, 1200, 260);
					double y0 = Math.floor(g.altura(t, s0 + 150));
					java.util.function.DoubleUnaryOperator sx = s -> (s - s0) * 4;
					java.util.function.DoubleUnaryOperator sy = y -> 230 - (y - y0) * 16;
					gr.setColor(new Color(0x6E6050));
					for (double s = s0; s < s0 + 300; s += 1) {
						gr.fillRect((int) sx.applyAsDouble(s), (int) sy.applyAsDouble(Math.floor(g.altura(t, s)) + 1), 4, 30);
					}
					for (PostesDeLuz.Poste q : postes) {
						int base = FichaDosFios.base(t, g, q);
						gr.setColor(q.feitio() == PostesDeLuz.Feitio.MADEIRA ? new Color(0x705A44) : new Color(0x55585C));
						int alto = q.estado() == PostesDeLuz.Estado.CAIDO ? 1 : q.toco();
						gr.fillRect((int) sx.applyAsDouble(q.estacao()) - 2, (int) sy.applyAsDouble(base + alto), 5, (int) (alto * 16));
						gr.setColor(new Color(0x202020));
						gr.setStroke(new BasicStroke(1.5f));
						for (FichaDosFios.Fio f : FichaDosFios.doPoste(t, r.desgaste(), g, pedacos, q, base, x -> false)) {
							double[] ant = null;
							for (int k = 0; k <= 24; k++) {
								double tt = f.ta() + (f.tb() - f.ta()) * k / 24.0;
								double[] w = f.em(tt);
								double s = com.devilsden.ruinas.povoado.Povoados.posicao(t, w[0], w[2]).estacao();
								double[] ponto = {sx.applyAsDouble(s), sy.applyAsDouble(w[1])};
								if (ant != null) {
									gr.drawLine((int) ant[0], (int) ant[1], (int) ponto[0], (int) ponto[1]);
								}
								ant = ponto;
							}
						}
					}
					gr.dispose();
					File f = pasta.resolve("energia_fios_" + alvo.toLowerCase(Locale.ROOT) + ".png").toFile();
					ImageIO.write(img, "png", f);
					System.out.println("[medida] prévia: " + f + " (" + alvo + ", " + postes.size() + " postes, " + p.fios() + " fios)");
					feitos++;
					achou = true;
					break;
				}
				if (achou) {
					break;
				}
			}
		}
		assertTrue(feitos >= 2, "as prévias dos fios: " + feitos);
	}
}
