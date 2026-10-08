package com.devilsden.dev;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.carros.Carro;
import com.devilsden.carros.FamiliaDeAviao;
import com.devilsden.carros.FamiliasDeAviao;
import com.devilsden.carros.Montagem;
import com.devilsden.carros.Pegada;

import net.minecraft.core.BlockPos;

/**
 * As cenas da vitrine dos aviões (M4A2a, 08/10/2026), pela conta, sem o jogo: cada seção tem o bloco do meio numa célula dela (a
 * crítica do M4A2, 5), nada fica fora do pátio que a vitrine limpa (a cena no quadro dela, até AR blocos de altura, nada mais de um
 * bloco abaixo do chão), o caminhão da escada não entra no avião. O tempo da conta de cada cena (as partes, a pose, os donos) sai
 * no relatório do teste (a medida do M4A2a).
 */
class VitrineDosAvioesTest {
	@Test
	void asCenasDaVitrineCabemEGanhamOBlocoDoMeio() {
		FamiliaDeAviao f = FamiliasDeAviao.porId("jato_medio");
		assertNotNull(f);
		List<String> problemas = new ArrayList<>();
		double y = 64;
		for (int k = 0; k < VitrineDosAvioes.CENAS.length; k++) {
			double cx = 100.5 + k * VitrineDosAvioes.SX;
			double cz = 200.5;
			long t0 = System.nanoTime();
			VitrineDosAvioes.Cena c = VitrineDosAvioes.cena(k, f, cx, y, cz);
			int[] ordens = c.ordens.stream().mapToInt(Integer::intValue).toArray();
			List<Set<Long>> donos = Montagem.donos(c.secoes, ordens);
			double ms = (System.nanoTime() - t0) / 1e6;
			int celulas = 0;
			Set<Long> doAviao = new HashSet<>();
			for (int i = 0; i < c.secoes.size(); i++) {
				Carro s = c.secoes.get(i);
				boolean meio = false;
				for (long q : donos.get(i)) {
					int x = BlockPos.getX(q);
					int z = BlockPos.getZ(q);
					int cy = BlockPos.getY(q);
					meio |= x == s.mestreX() && z == s.mestreZ();
					if (Math.abs(x + 0.5 - cx) > VitrineDosAvioes.SX / 2.0 || Math.abs(z + 0.5 - cz) > VitrineDosAvioes.SZ / 2.0) {
						problemas.add(k + " " + s.tipo() + ": a célula " + x + "," + z + " fora do quadro da cena");
					}
					if (cy < y - 1 || cy > y + VitrineDosAvioes.AR) {
						problemas.add(k + " " + s.tipo() + ": a célula na altura " + cy);
					}
					doAviao.add(q);
				}
				celulas += donos.get(i).size();
				if (!meio || !Pegada.temMeio(s)) {
					problemas.add(k + " " + s.tipo() + ": sem o bloco do meio");
				}
			}
			for (Carro v : c.veiculos) {
				assertTrue(Pegada.temMeio(v), k + " " + v.tipo() + ": sem o bloco do meio");
				for (Pegada.Celula cel : Pegada.celulas(v)) {
					if (doAviao.contains(Montagem.chave(cel.x(), cel.y(), cel.z()))) {
						problemas.add(k + " " + v.tipo() + ": entra no avião em " + cel);
						break;
					}
				}
			}
			System.out.println(String.format(Locale.ROOT, "[vitrine] cena %d (%s): %d seções, %d células, a conta em %.1f ms", k, VitrineDosAvioes.CENAS[k],
					c.secoes.size(), celulas, ms));
		}
		assertEquals(List.of(), problemas);
	}

	@Test
	void aContaDeUmAviao() {
		// a medida do M4A2a: o tempo da conta de um avião (as partes, o Carro de cada seção e o dono de cada célula), depois do
		// aquecimento (o primeiro avião carrega as classes); sai no relatório do teste
		FamiliaDeAviao f = FamiliasDeAviao.porId("jato_medio");
		for (int n : f.comprimentos()) {
			for (int vez = 0; vez < 30; vez++) {
				conta(f, n, vez);
			}
			long t0 = System.nanoTime();
			int celulas = 0;
			for (int vez = 0; vez < 200; vez++) {
				celulas += conta(f, n, 1000 + vez);
			}
			double ms = (System.nanoTime() - t0) / 1e6 / 200;
			System.out.println(String.format(Locale.ROOT, "[conta] %d tonéis: %.2f ms por avião (%d células em média)", n, ms, celulas / 200));
			assertTrue(ms < 200, "a conta de um avião: " + ms + " ms");
		}
	}

	private static int conta(FamiliaDeAviao f, int n, long semente) {
		Montagem.Pose pose = new Montagem.Pose(100.3 + semente, 64, -50.7, (semente * 37) % 360, 0, 0);
		List<Montagem.Parte> partes = Montagem.partes(f, n, true, semente);
		List<Carro> secoes = new ArrayList<>();
		int[] ordens = new int[partes.size()];
		for (int i = 0; i < partes.size(); i++) {
			secoes.add(Montagem.carro(partes.get(i), pose, Montagem.Acabamento.simples(0xD8D6CE, -1, 0, 1, 0), semente));
			ordens[i] = partes.get(i).ordem();
		}
		int c = 0;
		for (Set<Long> d : Montagem.donos(secoes, ordens)) {
			c += d.size();
		}
		return c;
	}
}
