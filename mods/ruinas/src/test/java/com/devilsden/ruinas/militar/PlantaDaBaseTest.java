package com.devilsden.ruinas.militar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.militar.Bases.Porte;

/**
 * A PLANTA E OS DESENHOS DA BASE (16/10/2026): nada voando em nenhum desenho (60 sementes de cada porte, nos estados alto e baixo: a
 * conferência independente da do Obra.suporte, com a prova), as partes sem se sobrepor e dentro da cerca de dentro, as partes de cada porte
 * (o heliponto e o hangar no batalhão e na base aérea, a pista só na base aérea), a portaria aberta (a rua passa entre a cancela, o portão
 * e a chicana), os veículos no chão livre e dentro da cerca, e nas bases dos mundos de teste: a obra no núcleo (a rua da portaria no meio
 * da ponta de perto da cidade) e os veículos no núcleo.
 */
class PlantaDaBaseTest {
	/** As células sólidas da obra que não chegam ao chão (y ≤ 1) por uma cadeia de células sólidas encostadas (como a da indústria). */
	static int soltas(Obra.Pronta p) {
		int lu = p.lu();
		int la = Math.max(1, p.la());
		int lv = p.lv();
		boolean[] solido = new boolean[lu * la * lv];
		for (int u = 0; u < lu; u++) {
			for (int v = 0; v < lv; v++) {
				short[] c = p.coluna(u, v);
				if (c == null) {
					continue;
				}
				for (int i = 0; i < c.length; i += 2) {
					if (Obra.material(c[i + 1]).solido()) {
						solido[(c[i] * lv + v) * lu + u] = true;
					}
				}
			}
		}
		boolean[] preso = new boolean[solido.length];
		ArrayDeque<int[]> fila = new ArrayDeque<>();
		for (int u = 0; u < lu; u++) {
			for (int v = 0; v < lv; v++) {
				for (int y = 0; y <= Math.min(1, la - 1); y++) {
					int i = (y * lv + v) * lu + u;
					if (solido[i]) {
						preso[i] = true;
						fila.add(new int[] {u, y, v});
					}
				}
			}
		}
		while (!fila.isEmpty()) {
			int[] q = fila.poll();
			int[][] viz = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
			for (int[] d : viz) {
				int u = q[0] + d[0];
				int y = q[1] + d[1];
				int v = q[2] + d[2];
				if (u < 0 || y < 0 || v < 0 || u >= lu || y >= la || v >= lv) {
					continue;
				}
				int i = (y * lv + v) * lu + u;
				if (solido[i] && !preso[i]) {
					preso[i] = true;
					fila.add(new int[] {u, y, v});
				}
			}
		}
		int n = 0;
		for (int i = 0; i < solido.length; i++) {
			if (solido[i] && !preso[i]) {
				n++;
			}
		}
		return n;
	}

	private static DesenhosDaBase.Desenho desenho(Porte p, int k) {
		double estado = k % 2 == 0 ? 0.3 : 0.9;
		int uMeio = p.largura / 2 + (k % 3) - 1;
		return DesenhosDaBase.desenhar(p, p.largura, p.comprimento, uMeio, 7000L * (p.ordinal() + 1) + k, estado);
	}

	@Test
	void nadaVoandoEmNenhumDesenho() {
		for (Porte p : Porte.values()) {
			for (int k = 0; k < 60; k++) {
				assertEquals(0, soltas(desenho(p, k).obra()), p + " " + k + " tem blocos voando");
			}
		}
		Obra o = new Obra(10, 10, 10, 1);
		o.por(5, 6, 5, Material.SACOS_DE_AREIA);
		assertEquals(1, soltas(o.compactar()));
	}

	@Test
	void asPartesNaoSeSobrepoemECabemNaCerca() {
		Map<String, Integer> partes = new TreeMap<>();
		for (Porte p : Porte.values()) {
			int helipontos = 0;
			int hangares = 0;
			int pistas = 0;
			int patios = 0;
			for (int k = 0; k < 60; k++) {
				DesenhosDaBase.Desenho d = desenho(p, k);
				List<DesenhosDaBase.Parte> l = d.partes();
				for (int i = 0; i < l.size(); i++) {
					DesenhosDaBase.Parte a = l.get(i);
					partes.merge(p.name() + "." + a.nome(), 1, Integer::sum);
					helipontos += a.nome().equals("heliponto") ? 1 : 0;
					hangares += a.nome().equals("hangar") ? 1 : 0;
					pistas += a.nome().equals("pista") ? 1 : 0;
					patios += a.nome().equals("patio") ? 1 : 0;
					int lim = DesenhosDaBase.CERCA_DE_DENTRO;
					assertTrue(a.u0() > lim - 1 && a.v0() > lim && a.u1() < p.largura - lim - 1 && a.v1() < p.comprimento - lim - 1,
							p + " " + k + ": " + a + " fora da cerca de dentro");
					for (int j = i + 1; j < l.size(); j++) {
						DesenhosDaBase.Parte b = l.get(j);
						// a sala de rádio (a casinha ao pé do mastro, a frente 2B, 30/10/2026) fica dentro do retângulo das antenas de propósito
						if (a.nome().equals("antenas") && b.nome().equals("sala_de_radio")) {
							assertTrue(b.u0() >= a.u0() && b.u1() <= a.u1() && b.v0() >= a.v0() && b.v1() <= a.v1(), "a sala de rádio fora das antenas");
							continue;
						}
						boolean encosta = a.u0() <= b.u1() && b.u0() <= a.u1() && a.v0() <= b.v1() && b.v0() <= a.v1();
						assertFalse(encosta, p + " " + k + ": " + a + " sobre " + b);
					}
				}
			}
			assertTrue(patios >= 55, p + ": o pátio só em " + patios + " de 60");
			if (p == Porte.POSTO) {
				assertEquals(0, helipontos + hangares + pistas, "o posto com o que não é dele");
			} else {
				assertTrue(helipontos >= 55 && hangares >= 55, p + ": helipontos " + helipontos + ", hangares " + hangares);
				assertEquals(p == Porte.BASE_AEREA ? 60 : 0, pistas, p + ": pistas");
			}
		}
		System.out.println("[medida] as partes em 60 desenhos de cada porte: " + partes);
	}

	@Test
	void aPortariaFicaAbertaEOsVeiculosNoChaoLivre() {
		int veiculos = 0;
		Map<String, Integer> tipos = new TreeMap<>();
		for (Porte p : Porte.values()) {
			for (int k = 0; k < 60; k++) {
				DesenhosDaBase.Desenho d = desenho(p, k);
				Obra.Pronta o = d.obra();
				int m = p.largura / 2 + (k % 3) - 1;
				for (int v = 0; v <= DesenhosDaBase.CERCA_DE_DENTRO + 16; v++) {
					int livres = 0;
					int seguidos = 0;
					for (int u = m - DesenhosDaBase.MEIA_RUA; u <= m + DesenhosDaBase.MEIA_RUA; u++) {
						seguidos = o.em(u, 1, v).solido() && o.em(u, 1, v) != Material.TUBO ? 0 : seguidos + 1;
						livres = Math.max(livres, seguidos);
					}
					assertTrue(livres >= 2, p + " " + k + ": a rua fechada em v = " + v);
				}
				for (DesenhosDaBase.Veiculo c : d.veiculos()) {
					veiculos++;
					tipos.merge(c.tipo(), 1, Integer::sum);
					int u = (int) Math.floor(c.u());
					int v = (int) Math.floor(c.v());
					assertTrue(u > DesenhosDaBase.CERCA_DE_DENTRO && u < p.largura - DesenhosDaBase.CERCA_DE_DENTRO - 1 && v > DesenhosDaBase.CERCA_DE_DENTRO
							&& v < p.comprimento - DesenhosDaBase.CERCA_DE_DENTRO - 1, "o veículo fora da cerca");
					assertFalse(o.em(u, 1, v).solido(), p + " " + k + ": o " + c.tipo() + " em cima de " + o.em(u, 1, v));
				}
			}
		}
		System.out.println("[medida] " + veiculos + " veículos pedidos em 180 desenhos: " + tipos);
		assertTrue(tipos.containsKey("HELICOPTERO") && tipos.containsKey("TRANSPORTE") && tipos.containsKey("JIPE") && tipos.containsKey("CAMINHAO_MILITAR")
				&& tipos.containsKey("BLINDADO"));
	}

	@Test
	void nasBasesDoMundoAObraFicaNoNucleo() {
		int n = 0;
		for (long sal : BasesTest.SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			for (PlantaDaBase p : w.plantas()) {
				Bases.Sitio s = p.sitio();
				int[] r = p.obra().retangulo();
				assertEquals(List.of(s.x0(), s.z0(), s.x1(), s.z1()), List.of(r[0], r[1], r[2], r[3]), "a obra fora do núcleo");
				// a rua da portaria (a coluna b = 0, a = 0) é a do meio da obra na ponta de perto da cidade
				int[] porta = s.noMundo(0, 0);
				int[] uv = p.obra().local(porta[0], porta[1]);
				assertEquals(0, uv[1], "a portaria não está na frente da obra");
				assertEquals(Material.ASFALTO, p.obra().obra().em(uv[0], 0, uv[1]), "sem o asfalto na portaria");
				double perto = s.cidade().distancia(s.portaria()[0], s.portaria()[1]);
				int[] fundo = s.noMundo(s.comprimento() - 1, 0);
				assertTrue(perto < s.cidade().distancia(fundo[0] + 0.5, fundo[1] + 0.5), "a portaria virada para fora da cidade");
				for (PlantaDaBase.Veiculo v : p.veiculos()) {
					assertTrue(s.noNucleo((int) Math.floor(v.x()), (int) Math.floor(v.z())), "o veículo fora do núcleo");
					assertEquals(p.altura() + 1, v.chao(), 1e-9);
				}
				assertNotNull(p.marcos().stream().filter(k -> k.nome().equals("patio")).findFirst().orElse(null), "sem o marco do pátio");
				n++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d bases dos mundos de teste conferidas%n", n);
		assertTrue(n > 10);
	}
}
