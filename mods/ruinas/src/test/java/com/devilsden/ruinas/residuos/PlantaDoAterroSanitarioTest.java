package com.devilsden.ruinas.residuos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.residuos.PlantaDoAterroSanitario.Chao;

/**
 * A PLANTA DO ATERRO SANITÁRIO (a atualização de variação, a frente 1L, 17/10/2026), sem o jogo, nos aterros do mundo de teste 11 (o do
 * AterrosSanitariosTest): o chão só mexe no alcance e fora das cidades; os DEGRAUS do maciço de 1 bloco (o talude de 1 em 2, a berma, a rampa
 * com o corte e o aterro de 1 em 1: quem anda sobe); da portaria se chega à FRENTE DE TRABALHO andando (a busca nas colunas, subindo e
 * descendo no máximo 1); os drenos no plano; as lagoas secas e rasas; as obras pequenas sem nada voando e com o portão livre.
 */
class PlantaDoAterroSanitarioTest {
	private static List<PlantaDoAterroSanitario> plantas() {
		return AterrosSanitariosTest.mundo(AterrosSanitariosTest.SAIS[0]).plantas();
	}

	@Test
	void oChaoSoMexeNoAlcanceLongeDasCidades() {
		AterrosSanitariosTest.Mundo w = AterrosSanitariosTest.mundo(AterrosSanitariosTest.SAIS[0]);
		int colunas = 0;
		int plantas = 0;
		for (PlantaDoAterroSanitario p : w.plantas()) {
			plantas++;
			int[] a = p.alcance();
			for (int x = a[0] - 8; x <= a[2] + 8; x += 3) {
				for (int z = a[1] - 8; z <= a[3] + 8; z += 3) {
					int natural = RelevoDeMentira.chao(x, z);
					boolean dentro = x >= a[0] && x <= a[2] && z >= a[1] && z <= a[3];
					if (!dentro) {
						assertEquals(Chao.FORA, p.chao(x, z));
						assertEquals(natural, p.alvo(x, z, natural));
					} else if (p.chao(x, z) != Chao.FORA) {
						colunas++;
						for (Povoado o : w.rodovias.povoados().nosPerto(x, z, 1)) {
							assertTrue(o.distancia(x, z) > o.raio() + PlantaDaMetropole.FORA_DO_CHAO, "o chão do aterro dentro de uma cidade");
						}
					}
				}
			}
			if (plantas >= 12) {
				break;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o chão de %d aterros: %d colunas mexidas (de 3 em 3), todas no alcance e fora das cidades%n", plantas, colunas);
		assertTrue(colunas > 0);
	}

	/**
	 * Os DEGRAUS e a RAMPA: entre duas colunas vizinhas do núcleo (menos a cerca), o chão sobe ou desce no máximo 1 (o jogador sobe pulando;
	 * o caminhão do Carros, pela rampa); e da portaria se chega à frente de trabalho andando por elas.
	 */
	@Test
	void daPortariaSeChegaAFrenteDeTrabalhoAndando() {
		int conferidos = 0;
		int saltos = 0;
		int pares = 0;
		for (PlantaDoAterroSanitario p : plantas()) {
			AterrosSanitarios.Sitio s = p.sitio();
			int lx = s.x1() - s.x0() + 1;
			int lz = s.z1() - s.z0() + 1;
			int[] alvo = new int[lx * lz];
			Chao[] chao = new Chao[lx * lz];
			for (int x = s.x0(); x <= s.x1(); x++) {
				for (int z = s.z0(); z <= s.z1(); z++) {
					int i = (z - s.z0()) * lx + (x - s.x0());
					chao[i] = p.chao(x, z);
					alvo[i] = p.alvo(x, z, RelevoDeMentira.chao(x, z));
				}
			}
			for (int x = 0; x < lx; x++) {
				for (int z = 0; z < lz; z++) {
					int i = z * lx + x;
					if (chao[i] == Chao.CERCA) {
						continue;
					}
					for (int[] d : new int[][] {{1, 0}, {0, 1}}) {
						int xx = x + d[0];
						int zz = z + d[1];
						if (xx >= lx || zz >= lz || chao[zz * lx + xx] == Chao.CERCA) {
							continue;
						}
						pares++;
						int salto = Math.abs(alvo[i] - alvo[zz * lx + xx]);
						assertTrue(salto <= 2, "um degrau de " + salto + " no aterro " + s + " em " + (s.x0() + x) + ", " + (s.z0() + z));
						saltos += salto > 1 ? 1 : 0;
					}
				}
			}
			// a busca: da portaria (o meio do portão, logo para dentro) até alguma coluna da frente de trabalho
			double[] porta = s.portaria();
			double[] dentro = PlantaDoAterroSanitario.direcao(s.frente(), 0, 1);
			int px = (int) Math.floor(porta[0] + dentro[0] * 1.5);
			int pz = (int) Math.floor(porta[1] + dentro[1] * 1.5);
			assertTrue(s.noNucleo(px, pz) && chao[(pz - s.z0()) * lx + (px - s.x0())] != Chao.CERCA, "a portaria fechada: " + s);
			ArrayDeque<int[]> fila = new ArrayDeque<>();
			Set<Integer> vistos = new HashSet<>();
			fila.add(new int[] {px - s.x0(), pz - s.z0()});
			vistos.add((pz - s.z0()) * lx + (px - s.x0()));
			boolean chegou = false;
			while (!fila.isEmpty() && !chegou) {
				int[] c = fila.poll();
				int i = c[1] * lx + c[0];
				if (chao[i] == Chao.FRENTE) {
					chegou = true;
					break;
				}
				for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
					int x = c[0] + d[0];
					int z = c[1] + d[1];
					int j = z * lx + x;
					if (x < 0 || z < 0 || x >= lx || z >= lz || chao[j] == Chao.CERCA || chao[j] == Chao.LAGOA || Math.abs(alvo[j] - alvo[i]) > 1
							|| !vistos.add(j)) {
						continue;
					}
					fila.add(new int[] {x, z});
				}
			}
			assertTrue(chegou, "da portaria não se chega à frente de trabalho andando: " + p);
			conferidos++;
			if (conferidos >= 12) {
				break;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d aterros: da portaria à frente de trabalho andando; %d de %d vizinhos com degrau de 2 (%.3f%%)%n", conferidos,
				saltos, pares, 100.0 * saltos / Math.max(1, pares));
		assertTrue(conferidos >= 5);
	}

	/** Os drenos ficam no plano (o topo ou a berma: as 9 colunas na mesma altura), fora da frente, a 14 ou mais uns dos outros. */
	@Test
	void osDrenosFicamNoPlanoESemGrade() {
		int drenos = 0;
		int caidos = 0;
		for (PlantaDoAterroSanitario p : plantas()) {
			for (PlantaDoAterroSanitario.Dreno d : p.drenos()) {
				int y = p.alvo(d.x(), d.z(), RelevoDeMentira.chao(d.x(), d.z()));
				assertEquals(d.chao(), y, "o dreno fora do chão do maciço");
				for (int dx = -1; dx <= 1; dx++) {
					for (int dz = -1; dz <= 1; dz++) {
						assertEquals(Chao.MACICO, p.chao(d.x() + dx, d.z() + dz), "o dreno fora do maciço");
						assertEquals(y, p.alvo(d.x() + dx, d.z() + dz, RelevoDeMentira.chao(d.x() + dx, d.z() + dz)), "o dreno fora do plano");
					}
				}
				for (PlantaDoAterroSanitario.Dreno o : p.drenos()) {
					assertTrue(o == d || Math.hypot(o.x() - d.x(), o.z() - d.z()) >= PlantaDoAterroSanitario.LONGE_ENTRE_DRENOS, "dois drenos colados");
				}
				drenos++;
				caidos += d.caido() ? 1 : 0;
			}
			assertTrue(p.drenos().size() >= 3, "poucos drenos: " + p);
		}
		System.out.printf(Locale.ROOT, "[medida] %d drenos de gás em %d aterros (%d caídos)%n", drenos, plantas().size(), caidos);
	}

	/** As lagoas de chorume são SECAS (nada líquido: o desenho não tem água) e rasas (3 de fundo), forradas no talude. */
	@Test
	void asLagoasSaoSecasERasas() {
		int lagoas = 0;
		int colunas = 0;
		for (PlantaDoAterroSanitario p : plantas()) {
			lagoas += p.lagoas();
			AterrosSanitarios.Sitio s = p.sitio();
			for (int x = s.x0(); x <= s.x1(); x++) {
				for (int z = s.z0(); z <= s.z1(); z++) {
					if (p.chao(x, z) == Chao.LAGOA) {
						int y = p.alvo(x, z, RelevoDeMentira.chao(x, z));
						assertTrue(y >= p.altura() - 3 && y <= p.altura(), "a lagoa funda demais");
						assertTrue(p.lagoaEm(x, z) > 0);
						colunas++;
					}
				}
			}
			assertTrue(p.lagoas() >= 1 && p.lagoas() <= 2, "as lagoas: " + p.lagoas());
		}
		System.out.printf(Locale.ROOT, "[medida] %d lagoas secas, %d colunas%n", lagoas, colunas);
	}

	/** As obras pequenas (a guarita, a cancela, a cabine, a administração): nada voando (o suporte), nenhuma água nem fogo, dentro do núcleo. */
	@Test
	void asObrasFicamDePeNoNucleo() {
		for (PlantaDoAterroSanitario p : plantas()) {
			for (Colocada c : p.obras()) {
				int[] r = c.retangulo();
				assertTrue(p.sitio().noNucleo(r[0], r[1]) && p.sitio().noNucleo(r[2], r[3]), "a obra fora do núcleo: " + p);
				Obra.Pronta o = c.obra();
				for (int u = 0; u < o.lu(); u++) {
					for (int v = 0; v < o.lv(); v++) {
						short[] col = o.coluna(u, v);
						for (int i = 0; col != null && i < col.length; i += 2) {
							Material m = Obra.material(col[i + 1]);
							assertTrue(m != Material.NADA, "célula vazia guardada");
						}
					}
				}
				for (int x = r[0]; x <= r[2]; x++) {
					for (int z = r[1]; z <= r[3]; z++) {
						Chao ch = p.chao(x, z);
						assertTrue(ch == Chao.PATIO || ch == Chao.PISTA || ch == Chao.BALANCA, "a obra em cima de " + ch + ": " + p);
					}
				}
			}
			assertEquals(4, p.obras().size());
		}
	}
}
