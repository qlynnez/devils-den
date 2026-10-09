package com.devilsden.dev;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.Carro;
import com.devilsden.carros.DesenhoDoModelo;
import com.devilsden.carros.Montagem;
import com.devilsden.carros.Pegada;

import net.minecraft.core.BlockPos;

/**
 * As cenas da vitrine do intermunicipal (M4A2b, 08/10/2026), pela conta, sem o jogo: cada seção tem o bloco do meio numa célula dela,
 * as células ficam no quadro da cena (do fundo do buraco do pilonado até AR blocos acima), nada do DESENHO (os cantos dos cubos dos
 * .bbmodel que o CarroRenderer mostra: DesenhoDoModelo) entra no chão da cena mais que 0,06 bloco, nem fica no ar mais que 0,25 (o
 * avião apoiado), e nenhum par de seções se cruza (as caixas da colisão). O capotado fica de rodas para cima e o pilonado de nariz para
 * baixo (a crítica do M4A2, 10).
 */
class VitrineIntermunicipalTest {
	@AfterAll
	static void soltar() {
		DesenhoDoModelo.soltar();
	}

	@Test
	void asCenasCabemEncostamNoChaoENaoSeCruzam() {
		List<String> problemas = new ArrayList<>();
		double y = 64;
		for (int k = 0; k < VitrineIntermunicipal.CENAS.length; k++) {
			VitrineIntermunicipal.Spec s = VitrineIntermunicipal.CENAS[k];
			double cx = s.cx(100);
			double cz = s.cz(200);
			long t0 = System.nanoTime();
			VitrineIntermunicipal.Cena c = VitrineIntermunicipal.cena(k, cx, y, cz);
			int[] ordens = c.ordens.stream().mapToInt(Integer::intValue).toArray();
			List<Set<Long>> donos = Montagem.donos(c.secoes, ordens);
			double ms = (System.nanoTime() - t0) / 1e6;
			problemas.addAll(cabe(k, c, donos, cx, y, cz, s));
			double[] fundo = fundo(c);
			if (fundo[0] < -0.06) {
				problemas.add(k + ": o desenho entra no chão " + fundo[0]);
			}
			if (fundo[0] > 0.25) {
				problemas.add(k + ": o avião no ar " + fundo[0]);
			}
			problemas.addAll(cruzam(k, c.secoes));
			System.out.println(String.format(Locale.ROOT, "[vitrine intermunicipal] cena %d (%s): %d seções, o desenho a %.3f do chão; %s; %.1f ms", k,
					s.nome(), c.secoes.size(), fundo[0], c.pose, ms));
		}
		// o capotado (4) de rodas para cima e o pilonado (5) de nariz para baixo
		VitrineIntermunicipal.Cena capotado = VitrineIntermunicipal.cena(4, 500, y, 500);
		assertTrue(Math.abs(((capotado.secoes.get(0).rolagem() % 360) + 540) % 360 - 180) > 150, "o capotado: " + capotado.pose);
		VitrineIntermunicipal.Cena pilonado = VitrineIntermunicipal.cena(5, 500, y, 500);
		assertTrue(pilonado.secoes.get(0).inclinacao() <= -40, "o pilonado: " + pilonado.pose);
		assertEquals(List.of(), problemas);
		// a prova: a cena 0 conferida no quadro da cena 1, e duas seções no mesmo lugar
		VitrineIntermunicipal.Spec s1 = VitrineIntermunicipal.CENAS[1];
		VitrineIntermunicipal.Cena c0 = VitrineIntermunicipal.cena(0, VitrineIntermunicipal.CENAS[0].cx(100), y, VitrineIntermunicipal.CENAS[0].cz(200));
		List<Set<Long>> d0 = Montagem.donos(c0.secoes, c0.ordens.stream().mapToInt(Integer::intValue).toArray());
		assertTrue(!cabe(0, c0, d0, s1.cx(100), y, s1.cz(200), s1).isEmpty(), "a prova do quadro");
		assertTrue(!cruzam(0, List.of(c0.secoes.get(0), c0.secoes.get(0))).isEmpty(), "a prova das seções");
	}

	/** As células no quadro da cena (do fundo do buraco até AR acima) e o bloco do meio de cada seção numa célula dela. */
	private static List<String> cabe(int k, VitrineIntermunicipal.Cena c, List<Set<Long>> donos, double cx, double y, double cz,
			VitrineIntermunicipal.Spec s) {
		List<String> p = new ArrayList<>();
		for (int i = 0; i < c.secoes.size(); i++) {
			Carro sec = c.secoes.get(i);
			boolean meio = false;
			for (long q : donos.get(i)) {
				int x = BlockPos.getX(q);
				int z = BlockPos.getZ(q);
				int cy = BlockPos.getY(q);
				meio |= x == sec.mestreX() && z == sec.mestreZ();
				if (Math.abs(x + 0.5 - cx) > s.sx() / 2.0 || Math.abs(z + 0.5 - cz) > s.sz() / 2.0) {
					p.add(k + " " + sec.tipo() + ": a célula " + x + "," + z + " fora do quadro da cena");
					break;
				}
				if (cy < y - 1 - VitrineIntermunicipal.BURACO || cy > y + VitrineIntermunicipal.AR) {
					p.add(k + " " + sec.tipo() + ": a célula na altura " + cy);
					break;
				}
			}
			if (!meio || !Pegada.temMeio(sec)) {
				p.add(k + " " + sec.tipo() + ": sem o bloco do meio");
			}
		}
		return p;
	}

	/** O desenho mais fundo da cena em relação ao chão dela (blocos; negativo entra). */
	private static double[] fundo(VitrineIntermunicipal.Cena c) {
		double fundo = Double.MAX_VALUE;
		for (Carro s : c.secoes) {
			for (DesenhoDoModelo.Canto k : DesenhoDoModelo.cantosDesenhados(s)) {
				fundo = Math.min(fundo, k.p()[1] - c.chao.altura(k.p()[0], k.p()[2]));
			}
		}
		return new double[] {fundo};
	}

	/** Os pares de seções da cena cujas caixas da colisão se cruzam (mais que 0,02 px). */
	private static List<String> cruzam(int k, List<Carro> secoes) {
		List<String> p = new ArrayList<>();
		for (int i = 0; i < secoes.size(); i++) {
			for (int j = i + 1; j < secoes.size(); j++) {
				for (DesenhoDoModelo.Caixa3 a : DesenhoDoModelo.caixas(secoes.get(i))) {
					for (DesenhoDoModelo.Caixa3 b : DesenhoDoModelo.caixas(secoes.get(j))) {
						if (DesenhoDoModelo.cruzam(a, b, 0.02 / 16)) {
							p.add(k + ": " + a.dono() + " e " + b.dono());
							return p;
						}
					}
				}
			}
		}
		return p;
	}
}
