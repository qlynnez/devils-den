package com.devilsden.ruinas.militar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.BlocosDa4R;
import com.devilsden.ruinas.cidade.RegraDa4R;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.militar.Bases.Porte;

/**
 * A FRENTE 4R NAS BASES MILITARES (a decoração parte 3, a onda 4, 10/11/2026): a pista de obstáculos, a maca, o extintor e a cadeira de
 * campanha nos desenhos das bases (os três portes, 60 sementes cada), com o mínimo de cada um e do que define as variantes (o pórtico caído,
 * a maca de pé, a cadeira tombada...); e a prova do limite (◆): na regra de antes, nada da 4R; com ela, só mudam as células da pista (o
 * retângulo da parte) e as dos materiais da 4R. Nenhuma checagem é de tempo.
 */
class Militar4RTest {
	static final Set<Material> DA_4R = Set.of(Material.OBSTACULO, Material.MACA, Material.CADEIRA_DE_CAMPANHA, Material.EXTINTOR);

	static DesenhosDaBase.Desenho desenho(Porte p, int k) {
		double estado = 0.35 + (k % 5) * 0.15;
		return DesenhosDaBase.desenhar(p, p.largura, p.comprimento, p.largura / 2 + (k % 3) - 1, 9100L * (p.ordinal() + 1) + k, estado);
	}

	/** Conta os materiais da 4R da obra, por "material forma". */
	static void contar(Obra.Pronta o, Map<String, Integer> conta) {
		for (int v = 0; v < o.lv(); v++) {
			for (int u = 0; u < o.lu(); u++) {
				short[] c = o.coluna(u, v);
				if (c == null) {
					continue;
				}
				for (int i = 0; i + 1 < c.length; i += 2) {
					int codigo = c[i + 1] & 0xFFFF;
					Material m = Obra.material(codigo);
					if (DA_4R.contains(m)) {
						conta.merge(m.name(), 1, Integer::sum);
						conta.merge(m.name() + " " + (Obra.extra(codigo) & 7), 1, Integer::sum);
					}
				}
			}
		}
	}

	@Test
	void asPecasNasBases() {
		Map<String, Integer> conta = new TreeMap<>();
		Map<String, Integer> partes = new TreeMap<>();
		int[] bases = new int[3];
		for (Porte p : Porte.values()) {
			for (int k = 0; k < 60; k++) {
				DesenhosDaBase.Desenho d = desenho(p, k);
				bases[p.ordinal()]++;
				contar(d.obra(), conta);
				for (DesenhosDaBase.Parte parte : d.partes()) {
					if (parte.nome().equals("pista_de_obstaculos")) {
						partes.merge("pista no " + p.name(), 1, Integer::sum);
					}
				}
				for (DesenhosDaBase.Marco m : d.marcos()) {
					if (Set.of("portico_caido", "macas", "extintor_no_heliponto", "extintor_nos_tanques").contains(m.nome())) {
						partes.merge(m.nome(), 1, Integer::sum);
					}
				}
			}
		}
		System.out.println("[4R militar] as partes " + partes + " em " + bases[0] + "/" + bases[1] + "/" + bases[2] + " bases; as células " + conta);
		for (String onde : List.of("pista no BATALHAO", "pista no BASE_AEREA", "portico_caido", "macas", "extintor_no_heliponto", "extintor_nos_tanques")) {
			assertTrue(partes.getOrDefault(onde, 0) >= 1, "nenhum: " + onde);
		}
		assertEquals(0, partes.getOrDefault("pista no POSTO", 0), "a pista no posto (falta lugar)");
		for (String onde : List.of("OBSTACULO 0", "OBSTACULO 1", "OBSTACULO 2", "OBSTACULO 3", "OBSTACULO 4", "OBSTACULO 5", "OBSTACULO 6",
				"MACA " + BlocosDa4R.MACA_NO_CHAO, "MACA " + BlocosDa4R.MACA_NOS_CAVALETES, "MACA " + BlocosDa4R.MACA_DE_PE,
				"CADEIRA_DE_CAMPANHA " + BlocosDa4R.CADEIRA_ABERTA, "CADEIRA_DE_CAMPANHA " + BlocosDa4R.CADEIRA_TOMBADA,
				"EXTINTOR " + BlocosDa4R.EXTINTOR_DE_PE, "EXTINTOR " + BlocosDa4R.EXTINTOR_MANGUEIRA_CAIDA)) {
			assertTrue(conta.getOrDefault(onde, 0) >= 1, "nenhuma célula: " + onde);
		}
		// a raridade da pista: ~60% dos batalhões e ~40% das bases aéreas (menos as sem lugar)
		double noBatalhao = partes.getOrDefault("pista no BATALHAO", 0) / 60.0;
		assertTrue(noBatalhao > 0.3 && noBatalhao <= 0.75, "a pista em " + noBatalhao + " dos batalhões");
	}

	@Test
	void soAPistaEAsPecasDa4RMudamOsDesenhos() {
		int mudaram = 0;
		for (Porte p : Porte.values()) {
			for (int k = 0; k < 30; k++) {
				int kk = k;
				DesenhosDaBase.Desenho antes = RegraDa4R.naRegraDeAntes(() -> desenho(p, kk));
				DesenhosDaBase.Desenho depois = desenho(p, k);
				Obra.Pronta a = antes.obra();
				Obra.Pronta b = depois.obra();
				assertEquals(a.lu(), b.lu());
				assertEquals(a.lv(), b.lv());
				List<DesenhosDaBase.Parte> pistas = depois.partes().stream().filter(x -> x.nome().equals("pista_de_obstaculos")).toList();
				for (int v = 0; v < a.lv(); v++) {
					for (int u = 0; u < a.lu(); u++) {
						for (int y = 0; y < Math.max(a.la(), b.la()); y++) {
							Material ma = a.em(u, y, v);
							Material mb = b.em(u, y, v);
							if (ma == mb) {
								continue;
							}
							boolean naPista = false;
							for (DesenhosDaBase.Parte q : pistas) {
								naPista |= u >= q.u0() && u <= q.u1() && v >= q.v0() && v <= q.v1();
							}
							assertTrue(naPista || DA_4R.contains(mb) && ma == Material.NADA, "mudou fora da 4R: " + p + " " + k + " (" + u + ", " + y + ", " + v
									+ "): " + ma + " -> " + mb);
							mudaram++;
						}
					}
				}
				// na regra de antes, nenhuma peça da 4R
				Map<String, Integer> c = new TreeMap<>();
				contar(a, c);
				assertTrue(c.isEmpty(), "uma peça da 4R na regra de antes: " + c);
			}
		}
		assertTrue(mudaram > 0, "a 4R não mudou nada nas bases");
		System.out.println("[4R militar] o limite: " + mudaram + " células mudaram, todas da 4R");
	}
}
