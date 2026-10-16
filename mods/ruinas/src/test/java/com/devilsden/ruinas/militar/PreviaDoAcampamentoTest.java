package com.devilsden.ruinas.militar;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.militar.Bases.Porte;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * AS PRÉVIAS DAS RESSALVAS DO DONO (16/10/2026) sem o jogo, para o agente conferir (quem aprova é a foto no jogo): o ACAMPAMENTO dos
 * soldados em perspectiva (o desenho sozinho, com uma e com duas barracas, novo e estragado; o dos bloqueios das entradas e o do acesso de
 * uma base dos mundos de teste, e o de dentro de uma base), os bloqueios com o acampamento de cima, e a BASE AÉREA nova: o desenho inteiro
 * de cima (os caças em fila, os hangares, a torre, os helicópteros, o transporte) e o pedaço dos hangares e da torre em perspectiva. Os
 * PNG vão para a pasta da variável DEVILSDEN_PREVIAS (ou java.io.tmpdir/devilsden-previas-militar).
 */
class PreviaDoAcampamentoTest {
	private static File salvar(BufferedImage img, String nome) throws IOException {
		Path pasta = PreviaDaBaseTest.pasta();
		File f = pasta.resolve(nome + ".png").toFile();
		ImageIO.write(img, "png", f);
		System.out.println("[medida] prévia: " + f);
		return f;
	}

	@Test
	void oAcampamentoSozinho() throws IOException {
		int[][] casos = {{2, 0, 1}, {2, 1, 7}, {1, 0, 3}};
		double[] faltas = {0.2, 0.8, 0.5};
		for (int i = 0; i < casos.length; i++) {
			int barracas = casos[i][0];
			int lu = barracas == 2 ? Acampamento.COM_DUAS : Acampamento.COM_UMA;
			Obra o = new Obra(lu, Acampamento.ALTURA, Acampamento.FUNDO, casos[i][2]);
			Acampamento.desenhar(o, 0, 0, lu, Acampamento.FUNDO, barracas, i % 2 == 0, casos[i][1], faltas[i], new SplittableRandom(casos[i][2]));
			assertTrue(o.suporte() == 0, "o acampamento com blocos voando");
			Obra.Pronta p = o.compactar();
			assertTrue(PlantaDaBaseTest.soltas(p) == 0);
			assertTrue(salvar(PreviaIso.desenhar(p, 0, 0, lu - 1, Acampamento.FUNDO - 1, 16, List.of()), "acampamento_iso_" + i).length() > 0);
		}
	}

	/** O desenho de uma base de cima, 'px' pixels por bloco (o topo de cada coluna e os veículos pedidos). */
	static BufferedImage desenhoDeCima(DesenhosDaBase.Desenho d, int px) {
		Obra.Pronta o = d.obra();
		BufferedImage img = new BufferedImage(o.lu() * px, o.lv() * px, BufferedImage.TYPE_INT_RGB);
		for (int u = 0; u < o.lu(); u++) {
			for (int v = 0; v < o.lv(); v++) {
				int cor = 0x7E7466;
				int y = 0;
				short[] col = o.coluna(u, v);
				if (col != null) {
					for (int i = 0; i < col.length; i += 2) {
						Material m = Obra.material(col[i + 1]);
						if (m.solido()) {
							y = col[i];
							cor = PreviaDaBaseTest.corDe(m, Obra.extra(col[i + 1]));
						}
					}
				}
				int k = PreviaDaBaseTest.escurecer(cor, 0.8 + Math.min(0.5, y / 20.0));
				for (int dx = 0; dx < px; dx++) {
					for (int dz = 0; dz < px; dz++) {
						img.setRGB(px * u + dx, px * v + dz, k);
					}
				}
			}
		}
		for (DesenhosDaBase.Veiculo v : d.veiculos()) {
			float yaw = PlantaDaIndustria.yaw(v.face()) + v.giro();
			PreviaDaBaseTest.veiculo(img, 0, 0, px, v.tipo(), v.u(), v.v(), yaw, v.grau(), false);
		}
		return img;
	}

	/** As caixas dos veículos pedidos no retângulo (a pegada aproximada, alinhada ao u ou ao v pela frente). */
	static List<PreviaIso.Caixa> caixas(DesenhosDaBase.Desenho d, int u0, int v0, int u1, int v1) {
		List<PreviaIso.Caixa> l = new ArrayList<>();
		for (DesenhosDaBase.Veiculo v : d.veiculos()) {
			if (v.u() < u0 || v.u() > u1 || v.v() < v0 || v.v() > v1) {
				continue;
			}
			double[] t = PreviaDaBaseTest.tamanho(v.tipo());
			boolean emU = (v.face() & 1) == 1;
			int cor = v.grau() == 2 ? 0x2A2E1E : v.grau() == 1 ? 0x6B7040 : 0x556B2F;
			double alto = v.tipo().equals("CACA") ? 1.6 : v.tipo().equals("TRANSPORTE") ? 3 : 2.2;
			double du = emU ? t[0] : t[1];
			double dv = emU ? t[1] : t[0];
			l.add(new PreviaIso.Caixa(v.u() - du / 2, v.v() - dv / 2, du, dv, alto, cor));
			if (v.tipo().equals("CACA")) {
				// as asas de través, mais baixas
				l.add(new PreviaIso.Caixa(v.u() - (emU ? 1.5 : 4.75), v.v() - (emU ? 4.75 : 1.5), emU ? 3 : 9.5, emU ? 9.5 : 3, 1.2, cor));
			}
		}
		return l;
	}

	@Test
	void aBaseAereaNova() throws IOException {
		Porte p = Porte.BASE_AEREA;
		for (int k = 0; k < 2; k++) {
			DesenhosDaBase.Desenho d = DesenhosDaBase.desenhar(p, p.largura, p.comprimento, p.largura / 2, 7000L * 3 + k, k == 0 ? 0.8 : 0.35);
			System.out.println("[medida] " + d.descricao());
			salvar(desenhoDeCima(d, 3), "base_aerea_desenho_" + k);
			DesenhosDaBase.Parte hangar = null;
			DesenhosDaBase.Parte torre = null;
			DesenhosDaBase.Parte linha = null;
			for (DesenhosDaBase.Parte q : d.partes()) {
				if (q.nome().equals("hangar_do_caca") && hangar == null) {
					hangar = q;
				}
				torre = q.nome().equals("torre_de_controle") ? q : torre;
				linha = q.nome().equals("linha_de_voo") ? q : linha;
			}
			assertTrue(hangar != null && torre != null && linha != null, "faltou o hangar, a torre ou a linha de voo: " + d.partes());
			int u0 = hangar.u0() - 2;
			int u1 = linha.u1() + 2;
			int v0 = hangar.v0() - 6;
			int v1 = hangar.v1() + 30;
			salvar(PreviaIso.desenhar(d.obra(), u0, v0, u1, v1, 6, caixas(d, u0, v0, u1, v1)), "base_aerea_hangar_iso_" + k);
			int tv0 = torre.v0() - 6;
			int tv1 = torre.v1() + 6;
			salvar(PreviaIso.desenhar(d.obra(), torre.u0() - 4, tv0, torre.u1() + 4, tv1, 8, List.of()), "base_aerea_torre_iso_" + k);
			for (DesenhosDaBase.Parte q : d.partes()) {
				if (q.nome().equals("acampamento")) {
					salvar(PreviaIso.desenhar(d.obra(), q.u0() - 1, q.v0() - 1, q.u1() + 1, q.v1() + 1, 14, List.of()), "base_acampamento_iso_" + k);
					break;
				}
			}
		}
	}

	@Test
	void osBloqueiosComOAcampamento() throws IOException {
		MundoDaBase w = MundoDaBase.de(BasesTest.SAIS[0]);
		int entradas = 0;
		int com = 0;
		for (Povoado m : w.metropoles) {
			for (BloqueiosMilitares.Bloqueio b : w.mundo.bloqueios(m).lista()) {
				entradas++;
				if (b.acampamentos().isEmpty()) {
					continue;
				}
				if (com < 3) {
					salvar(PreviaDaBaseTest.bloqueio(b, null), "bloqueio_com_acampamento_" + com);
					Colocada a = b.acampamentos().get(0);
					salvar(PreviaIso.desenhar(a.obra(), 0, 0, a.obra().lu() - 1, a.obra().lv() - 1, 14, List.of()), "bloqueio_acampamento_iso_" + com);
				}
				com++;
			}
		}
		int dasBases = 0;
		int comNaBase = 0;
		for (PlantaDaBase p : w.plantas()) {
			if (p.bloqueio() == null) {
				continue;
			}
			dasBases++;
			if (!p.bloqueio().acampamentos().isEmpty()) {
				if (comNaBase == 0) {
					salvar(PreviaDaBaseTest.bloqueio(p.bloqueio(), p), "bloqueio_acesso_com_acampamento");
				}
				comNaBase++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o mundo %d: %d de %d bloqueios das entradas com o acampamento; %d de %d nos acessos das bases%n",
				BasesTest.SAIS[0], com, entradas, comNaBase, dasBases);
		assertTrue(com > 0 && comNaBase > 0, "nenhum acampamento");
	}
}
