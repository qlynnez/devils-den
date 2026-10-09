package com.devilsden.dev;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.CaixaAlta;
import com.devilsden.carros.Carro;
import com.devilsden.carros.DesenhoDoModelo;
import com.devilsden.carros.FamiliaDeAviao;
import com.devilsden.carros.Montagem;
import com.devilsden.carros.Pegada;
import com.devilsden.carros.PinturasDeAviao;
import com.devilsden.carros.Postura;

import net.minecraft.core.BlockPos;

/**
 * As cenas da vitrine do internacional (M4A2d, 08/10/2026: o jato_largo), pela conta, sem o jogo, como o VitrineDosAvioesTest: cada
 * seção tem o bloco do meio numa célula dela, nada sai do quadro da cena (100 x 84 blocos, até AR de altura, um bloco abaixo do chão),
 * nenhum ponto do desenho entra no chão, nenhum acessório fica solto fora das caixas da seção, nenhum par de seções se cruza, a
 * ferrugem de cada cena é a pedida, e os dois curtos da cena 0 (nas posições de 48 m) não se encostam.
 */
class VitrineInternacionalTest {
	private static final double ABAIXO = VitrineDosAvioesTest.ABAIXO;
	private static final double FORA = VitrineDosAvioesTest.FORA;

	@AfterAll
	static void soltar() {
		DesenhoDoModelo.soltar();
	}

	private static VitrineDosAvioes.Cena cena(int k, double cx) {
		return VitrineInternacional.cena(k, VitrineInternacional.familia(), cx, 64, 200.5);
	}

	@Test
	void asCenasCabemGanhamOBlocoDoMeioENadaEntraNoChaoNemSeCruza() {
		FamiliaDeAviao f = VitrineInternacional.familia();
		assertNotNull(f, "a família jato_largo");
		List<String> problemas = new ArrayList<>();
		for (int k = 0; k < VitrineInternacional.CENAS.length; k++) {
			double cx = 100.5 + k * VitrineInternacional.SX;
			long t0 = System.nanoTime();
			VitrineDosAvioes.Cena c = cena(k, cx);
			List<Set<Long>> donos = Montagem.donos(c.secoes, c.ordens.stream().mapToInt(Integer::intValue).toArray());
			double ms = (System.nanoTime() - t0) / 1e6;
			List<String> p = new ArrayList<>(cabe(k, c, donos, cx, 64, 200.5));
			double[] pior = new double[3];
			p.addAll(desenho(k, c.secoes, 64, pior));
			problemas.addAll(p);
			System.out.println(String.format(Locale.ROOT, "[vitrine internacional] cena %d (%s): %d seções, a conta em %.1f ms; o desenho a %.3f do chão,"
					+ " os acessórios até %.2f fora das caixas, as seções %.3f uma na outra", k, VitrineInternacional.CENAS[k], c.secoes.size(), ms, pior[0],
					pior[1], pior[2]));
		}
		assertEquals(List.of(), problemas);
		// as provas: a cena 1 conferida no quadro da cena do lado; o nariz no chão 0,3 bloco mais baixo
		VitrineDosAvioes.Cena c = cena(1, 100.5);
		List<Set<Long>> donos = Montagem.donos(c.secoes, c.ordens.stream().mapToInt(Integer::intValue).toArray());
		assertTrue(!cabe(1, c, donos, 100.5 + VitrineInternacional.SX, 64, 200.5).isEmpty(), "a prova do quadro");
		List<Carro> baixas = new ArrayList<>();
		for (Carro s : cena(4, 100.5).secoes) {
			baixas.add(s.comLugar(s.x(), s.z(), s.chao() - 0.3));
		}
		assertTrue(!desenho(4, baixas, 64, new double[3]).isEmpty(), "a prova do chão");
	}

	/** As células de cada seção no quadro da cena (e na altura), o bloco do meio de cada uma. */
	private static List<String> cabe(int k, VitrineDosAvioes.Cena c, List<Set<Long>> donos, double cx, double y, double cz) {
		List<String> p = new ArrayList<>();
		for (int i = 0; i < c.secoes.size(); i++) {
			Carro s = c.secoes.get(i);
			boolean meio = false;
			for (long q : donos.get(i)) {
				int x = BlockPos.getX(q);
				int z = BlockPos.getZ(q);
				meio |= x == s.mestreX() && z == s.mestreZ();
				if (Math.abs(x + 0.5 - cx) > VitrineInternacional.SX / 2.0 || Math.abs(z + 0.5 - cz) > VitrineInternacional.SZ / 2.0) {
					p.add(k + " " + s.tipo() + ": a célula " + x + "," + z + " fora do quadro da cena");
					break;
				}
				if (BlockPos.getY(q) < y - 1 || BlockPos.getY(q) > y + VitrineInternacional.AR) {
					p.add(k + " " + s.tipo() + ": a célula na altura " + BlockPos.getY(q));
					break;
				}
			}
			if (!meio || !Pegada.temMeio(s)) {
				p.add(k + " " + s.tipo() + ": sem o bloco do meio");
			}
		}
		return p;
	}

	/** O desenho no chão (ABAIXO), os acessórios soltos (FORA) e as seções cruzadas; 'pior': as medidas. */
	private static List<String> desenho(int k, List<Carro> secoes, double chao, double[] pior) {
		List<String> p = new ArrayList<>();
		List<List<DesenhoDoModelo.Caixa3>> caixas = new ArrayList<>();
		for (Carro s : secoes) {
			double[] lo = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
			double[] hi = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
			for (double[] b : s.tipo().caixas(s.rodas(), s.amassado(), s.extras())) {
				for (int i = 0; i < 3; i++) {
					lo[i] = Math.min(lo[i], b[i]);
					hi[i] = Math.max(hi[i], b[i + 3]);
				}
			}
			Postura.Matriz m = Postura.matriz(s);
			boolean noChao = false;
			boolean solto = false;
			for (DesenhoDoModelo.Canto c : DesenhoDoModelo.cantosDesenhados(s)) {
				double f = c.p()[1] - chao;
				pior[0] = Math.min(pior[0], f);
				if (f < -ABAIXO && !noChao) {
					p.add(k + " " + s.tipo() + "/" + c.cubo() + ": " + String.format(Locale.ROOT, "%.3f", f) + " do chão");
					noChao = true;
				}
				if (c.acessorio()) {
					double[] q = m.noModelo(c.p()[0] - s.x(), c.p()[1] - s.chao(), c.p()[2] - s.z());
					double fora = 0;
					for (int i = 0; i < 3; i++) {
						fora = Math.max(fora, Math.max(lo[i] - q[i], q[i] - hi[i]));
					}
					pior[1] = Math.max(pior[1], fora);
					if (fora > FORA && !solto) {
						p.add(k + " " + s.tipo() + "/" + c.cubo() + ": " + String.format(Locale.ROOT, "%.2f", fora) + " fora das caixas da seção");
						solto = true;
					}
				}
			}
			caixas.add(DesenhoDoModelo.caixas(s));
		}
		for (int i = 0; i < secoes.size(); i++) {
			for (int j = i + 1; j < secoes.size(); j++) {
				double d = DesenhoDoModelo.penetracao(caixas.get(i), caixas.get(j));
				pior[2] = Math.max(pior[2], d);
				if (d > 0.02 / 16) {
					p.add(k + " " + secoes.get(i).tipo() + " e " + secoes.get(j).tipo() + ": " + String.format(Locale.ROOT, "%.3f", d) + " uma na outra");
				}
			}
		}
		return p;
	}

	@Test
	void osDoisCurtosDaCenaZeroNaoSeEncostam() {
		// a regra da vizinha (o dono, P2): os dois curtos (a asa de 47,6 m) nas posições de 48 m, a CaixaAlta com a FOLGA do pátio (0,3)
		VitrineDosAvioes.Cena c = cena(0, 100.5);
		List<CaixaAlta> a = new ArrayList<>();
		List<CaixaAlta> b = new ArrayList<>();
		for (int i = 0; i < c.secoes.size(); i++) {
			(c.centros.get(i)[0] < 100.5 ? a : b).add(CaixaAlta.de(c.secoes.get(i)));
		}
		assertEquals(17, a.size(), "o curto da esquerda");
		assertEquals(17, b.size(), "o curto da direita");
		assertTrue(!CaixaAlta.cruzam(a, b, 0.3), "os dois curtos lado a lado se encostam");
		// a prova: com 1 bloco a menos entre eles, se encostam
		List<CaixaAlta> perto = new ArrayList<>();
		for (int i = 0; i < c.secoes.size(); i++) {
			if (c.centros.get(i)[0] >= 100.5) {
				Carro s = c.secoes.get(i);
				perto.add(CaixaAlta.de(s.comLugar(s.x() - 1, s.z(), s.chao())));
			}
		}
		assertTrue(CaixaAlta.cruzam(a, perto, 0.3), "a prova da vizinha");
	}

	@Test
	void aFerrugemDeCadaCenaEOsDozeEsquemas() {
		List<String> p = new ArrayList<>();
		for (int k = 0; k < VitrineInternacional.CENAS.length; k++) {
			p.addAll(ferrugem(k, cena(k, 100.5 + k * VitrineInternacional.SX).secoes, VitrineInternacional.FERRUGEM_DAS_CENAS[k]));
		}
		assertEquals(List.of(), p);
		// a prova: a cena 1 (a média) conferida com a ferrugem da cena 2 (a muita)
		assertTrue(!ferrugem(1, cena(1, 100.5).secoes, VitrineInternacional.FERRUGEM_DAS_CENAS[2]).isEmpty(), "a prova da ferrugem");
		// a cena 3: os 12 esquemas internacionais, cada um com a deriva e o tonel (24 seções), as 12 cores de corpo e cor 2 diferentes
		VitrineDosAvioes.Cena c = cena(3, 100.5);
		assertEquals(24, c.secoes.size(), "as derivas e os tonéis dos 12 esquemas");
		Set<String> pares = new HashSet<>();
		for (int i = 1; i < c.secoes.size(); i += 2) {
			pares.add(Integer.toHexString(c.secoes.get(i).cor()) + "/" + Integer.toHexString(c.secoes.get(i).cor2()) + "/" + c.secoes.get(i).extras());
		}
		assertEquals(12, pares.size(), "as 12 caudas diferentes: " + pares);
		assertEquals(12, PinturasDeAviao.internacionais().size(), "os 12 esquemas internacionais");
	}

	/** A ferrugem das seções da cena k: a pedida (a 0 dos dois curtos: a pouca e a média; o destroçado: o destroço; os outros: o parado). */
	private static List<String> ferrugem(int k, List<Carro> secoes, int pedida) {
		List<String> p = new ArrayList<>();
		for (Carro s : secoes) {
			int f = s.ferrugem();
			boolean certa = k == 0 ? f == 1 || f == 2 : pedida > 0 ? f == pedida : k == 6 ? f == PinturasDeAviao.DESTROCO : f >= 1 && f <= 3;
			if (!certa) {
				p.add(k + " " + s.tipo() + ": a ferrugem " + f);
				break;
			}
		}
		return p;
	}
}
