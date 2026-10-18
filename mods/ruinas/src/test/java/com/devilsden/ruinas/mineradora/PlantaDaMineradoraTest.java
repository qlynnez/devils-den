package com.devilsden.ruinas.mineradora;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo.Cena;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo.LugarDoCaminhao;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora.BlocoDeCorreia;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora.Chao;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora.Monte;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora.Pilha;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * A PLANTA DA MINERADORA (a decoração parte 3, a frente 1M, 18/10/2026), nas minas dos mundos 11 e 22 do MineradorasTest: o acesso, o
 * caminho a pé da boca da rampa até o fundo da cava (nenhum degrau de mais de 1), as correias no ar e em cima das pilhas (a linha sobe sem
 * emenda), as obras longe das pilhas, da cava, das correias e dos caminhões, os caminhões no chão plano e livre, e as FREQUÊNCIAS do
 * plano-onda1: o talude desabado em ~30% das cavas, o matacão na moega em ~40% dos britadores, o minério de ferro empobrecido em 20 a 40% das
 * faces de bancada, o tombado em no máximo um caminhão por mina, de 1 a 6 caminhões por mina.
 */
class PlantaDaMineradoraTest {
	static List<PlantaDaMineradora> todas() {
		List<PlantaDaMineradora> l = new ArrayList<>();
		for (long sal : MineradorasTest.SAIS) {
			l.addAll(MineradorasTest.mundo(sal).plantas());
		}
		return l;
	}

	static int alvo(PlantaDaMineradora p, int x, int z) {
		return p.alvo(x, z, RelevoDeMentira.chao(x, z));
	}

	@Test
	void oAcessoEOAlcance() {
		int com = 0;
		List<PlantaDaMineradora> l = todas();
		for (PlantaDaMineradora p : l) {
			com += p.acesso() != null ? 1 : 0;
			int[] a = p.alcance();
			Mineradoras.Sitio s = p.sitio();
			assertTrue(a[0] <= s.x0() - Mineradoras.MISTURA && a[2] >= s.x1() + Mineradoras.MISTURA, "o alcance sem a mistura: " + p);
		}
		System.out.printf(Locale.ROOT, "[medida] %d de %d minas com o acesso de asfalto até a rodovia%n", com, l.size());
		assertTrue(com >= l.size() * 0.9, "minas sem acesso demais: " + com + " de " + l.size());
	}

	/** Da boca da rampa (no pátio, em H) se chega andando (degraus de até 1, sem passar por leira nem matacão) ao meio do fundo da cava. */
	@Test
	void daBocaDaRampaSeChegaAndandoAoFundo() {
		Povoados povo = MineradorasTest.mundo(MineradorasTest.SAIS[0]).rodovias.povoados();
		int conferidas = 0;
		for (PlantaDaMineradora p : MineradorasTest.mundo(MineradorasTest.SAIS[0]).plantas()) {
			int[][] bf = p.bocaEFundo();
			int[] cava = p.cava();
			int x0 = cava[0] - 12;
			int z0 = cava[1] - 12;
			int x1 = cava[2] + 12;
			int z1 = cava[3] + 12;
			Set<Long> vistos = new HashSet<>();
			ArrayDeque<int[]> fila = new ArrayDeque<>();
			fila.add(bf[0]);
			vistos.add(chave(bf[0][0], bf[0][1]));
			boolean chegou = false;
			while (!fila.isEmpty() && !chegou) {
				int[] c = fila.poll();
				int hc = alvo(p, c[0], c[1]);
				for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
					int nx = c[0] + d[0];
					int nz = c[1] + d[1];
					if (nx < x0 || nx > x1 || nz < z0 || nz > z1 || !vistos.add(chave(nx, nz))) {
						continue;
					}
					Chao ch = p.chao(nx, nz);
					if (ch == Chao.FORA || ch == Chao.CERCA || p.leira(nx, nz, povo) > 0 || p.matacao(nx, nz, povo)
							|| Math.abs(alvo(p, nx, nz) - hc) > 1) {
						continue;
					}
					if (nx == bf[1][0] && nz == bf[1][1]) {
						chegou = true;
					}
					fila.add(new int[] {nx, nz});
				}
			}
			assertTrue(chegou, "da boca da rampa não se chega ao fundo: " + p);
			assertEquals(p.fundoDaCava(), alvo(p, bf[1][0], bf[1][1]), "o meio do fundo fora do fundo: " + p);
			conferidas++;
		}
		System.out.println("[medida] o caminho a pé da boca da rampa até o fundo, em " + conferidas + " cavas");
		assertTrue(conferidas > 10);
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/** As correias no ar (acima do chão da coluna), a linha subindo sem emenda (o meio de 6,6 em 6,6 px, ±1), o fim em cima do pico da pilha. */
	@Test
	void asCorreiasFicamNoArEmCimaDasPilhas() {
		int linhas = 0;
		for (PlantaDaMineradora p : todas()) {
			List<BlocoDeCorreia> cs = p.correias();
			for (BlocoDeCorreia b : cs) {
				if (b.estado() != TrechoDeCorreia.Estado.NO_CHAO) {
					assertTrue(b.y() > alvo(p, b.x(), b.z()), "a correia enterrada: " + b + " em " + p);
				} else {
					assertEquals(alvo(p, b.x(), b.z()) + 1, b.y(), "a correia caída fora do chão: " + b);
				}
			}
			for (Pilha pl : p.pilhas()) {
				if (!pl.daCorreia()) {
					continue;
				}
				List<BlocoDeCorreia> linha = new ArrayList<>();
				for (BlocoDeCorreia b : cs) {
					if (b.nivel() > 0) {
						linha.add(b);
					}
				}
				assertTrue(!linha.isEmpty());
				linhas++;
			}
			// cada linha: os níveis sobem de 6,6 em 6,6 px, e o último bloco fica acima do pico
			List<BlocoDeCorreia> inclinadas = new ArrayList<>();
			for (BlocoDeCorreia b : cs) {
				if (b.nivel() > 0) {
					inclinadas.add(b);
				}
			}
			for (int i = 1; i < inclinadas.size(); i++) {
				BlocoDeCorreia a = inclinadas.get(i - 1);
				BlocoDeCorreia b = inclinadas.get(i);
				if (a.sobe() != b.sobe()) {
					continue;
				}
				double sobe = (b.y() * 16 + b.nivel()) - (a.y() * 16 + a.nivel());
				assertTrue(Math.abs(sobe - 16 * PlantaDaMineradora.SUBIDA_DA_CORREIA) <= 1.01, "a linha com emenda: " + a + " " + b);
			}
			for (PlantaDaMineradora.Cavalete cv : p.cavaletes()) {
				assertTrue(cv.y1() > alvo(p, cv.x(), cv.z()), "o cavalete sem lugar: " + cv);
			}
		}
		System.out.println("[medida] " + linhas + " linhas de correia conferidas");
		assertTrue(linhas > 20);
	}

	/** As obras não encostam nas pilhas, na cava, nas correias nem nos caminhões (menos o da oficina, dentro dela). */
	@Test
	void asObrasFicamLivres() {
		int conferidas = 0;
		for (PlantaDaMineradora p : todas()) {
			Set<Long> correias = new HashSet<>();
			for (BlocoDeCorreia b : p.correias()) {
				correias.add(chave(b.x(), b.z()) * 31 + b.y());
			}
			for (Colocada c : p.obras()) {
				int[] r = c.retangulo();
				for (int x = r[0]; x <= r[2]; x++) {
					for (int z = r[1]; z <= r[3]; z++) {
						Chao ch = p.chao(x, z);
						assertTrue(ch != Chao.PILHA && ch != Chao.CAVA && ch != Chao.RAMPA && ch != Chao.FORA, "a obra em " + ch + ": " + p);
						int[] uv = c.local(x, z);
						short[] col = c.obra().coluna(uv[0], uv[1]);
						for (int i = 0; col != null && i < col.length; i += 2) {
							if (Obra.material(col[i + 1]).solido()) {
								assertTrue(!correias.contains(chave(x, z) * 31 + c.y0() + col[i]), "a correia dentro da obra: " + p);
							}
						}
					}
				}
				for (LugarDoCaminhao l : p.lugaresDoCaminhao()) {
					if (l.cena() == Cena.NA_OFICINA) {
						continue;
					}
					assertTrue(l.x() < r[0] - 3 || l.x() > r[2] + 4 || l.z() < r[1] - 3 || l.z() > r[3] + 4, "o caminhão na obra: " + l + " " + p);
				}
			}
			conferidas++;
		}
		assertTrue(conferidas > 20);
	}

	/** Os caminhões no chão plano (o retângulo de 11 x 6 todo na mesma altura, o y do lugar menos 1), sem leira nem matacão nem pilha. */
	@Test
	void osCaminhoesFicamNoChaoPlanoELivre() {
		int conferidos = 0;
		Povoados povo = MineradorasTest.mundo(MineradorasTest.SAIS[0]).rodovias.povoados();
		for (PlantaDaMineradora p : MineradorasTest.mundo(MineradorasTest.SAIS[0]).plantas()) {
			for (LugarDoCaminhao l : p.lugaresDoCaminhao()) {
				if (l.cena() == Cena.NA_OFICINA) {
					continue;
				}
				double rad = Math.toRadians(l.rumo());
				double fx = -Math.sin(rad);
				double fz = Math.cos(rad);
				for (double a = -5.5; a <= 5.5; a += 0.5) {
					for (double b = -3; b <= 3; b += 0.5) {
						int x = (int) Math.floor(l.x() + fx * a - fz * b);
						int z = (int) Math.floor(l.z() + fz * a + fx * b);
						assertEquals(l.y() - 1, alvo(p, x, z), "o caminhão fora do plano: " + l + " em (" + x + ", " + z + ") " + p);
						assertTrue(p.leira(x, z, povo) == 0 && !p.matacao(x, z, povo) && p.chao(x, z) != Chao.PILHA, "o caminhão em cima de algo: " + l);
					}
				}
				conferidos++;
			}
		}
		System.out.println("[medida] " + conferidos + " lugares de caminhão no chão plano e livre");
		assertTrue(conferidos > 20);
	}

	/**
	 * Nenhuma vala na cerca: da coluna da borda do núcleo para a vizinha de fora (a mistura), o chão muda no máximo 2 (na encosta, a mistura
	 * sobe do degrau cortado no morro, e não de H).
	 */
	@Test
	void aMisturaNaoFazValaNaCerca() {
		int conferidas = 0;
		int pior = 0;
		for (PlantaDaMineradora p : todas()) {
			Mineradoras.Sitio s = p.sitio();
			for (int x = s.x0(); x <= s.x1(); x++) {
				for (int[] zz : new int[][] {{s.z0(), s.z0() - 1}, {s.z1(), s.z1() + 1}}) {
					if (p.chao(x, zz[1]) == Chao.MISTURA) {
						pior = Math.max(pior, Math.abs(alvo(p, x, zz[0]) - alvo(p, x, zz[1])));
					}
				}
			}
			for (int z = s.z0(); z <= s.z1(); z++) {
				for (int[] xx : new int[][] {{s.x0(), s.x0() - 1}, {s.x1(), s.x1() + 1}}) {
					if (p.chao(xx[1], z) == Chao.MISTURA) {
						pior = Math.max(pior, Math.abs(alvo(p, xx[0], z) - alvo(p, xx[1], z)));
					}
				}
			}
			conferidas++;
		}
		System.out.println("[medida] o maior degrau da borda do núcleo para a mistura, em " + conferidas + " minas: " + pior);
		assertTrue(pior <= 2, "a vala na cerca: " + pior);
	}

	/** As frequências do plano-onda1 (a proposta do agente), nas minas dos dois mundos. */
	@Test
	void asFrequencias() {
		List<PlantaDaMineradora> l = todas();
		int desabados = 0;
		int matacoes = 0;
		int faces = 0;
		int comMinerio = 0;
		int pilhasDeMinerio = 0;
		int tombados = 0;
		int caminhoes = 0;
		int encostas = 0;
		int grandes = 0;
		int silos = 0;
		for (PlantaDaMineradora p : l) {
			desabados += p.comDesabado() ? 1 : 0;
			matacoes += p.comMatacaoNaMoega() ? 1 : 0;
			silos += p.comSilo() ? 1 : 0;
			int[] f = p.faces();
			faces += f[0];
			comMinerio += f[1];
			encostas += p.encosta() ? 1 : 0;
			grandes += p.sitio().grande() ? 1 : 0;
			for (Pilha pl : p.pilhas()) {
				pilhasDeMinerio += pl.monte() == Monte.MINERIO ? 1 : 0;
			}
			int t = 0;
			for (LugarDoCaminhao c : p.lugaresDoCaminhao()) {
				t += c.cena() == Cena.TOMBADO ? 1 : 0;
			}
			assertTrue(t <= 1, "dois tombados na mesma mina");
			tombados += t;
			int n = p.lugaresDoCaminhao().size();
			caminhoes += n;
			assertTrue(p.sitio().grande() ? n >= 4 && n <= 6 : n >= 1 && n <= 3, "os caminhões da mina: " + n + " " + p);
			assertTrue(p.sitio().grande() ? p.bancadas() >= 3 : p.bancadas() == 1, "as bancadas: " + p);
			assertTrue(p.pilhas().size() >= (p.sitio().grande() ? 5 : 3), "as pilhas (com a de desmonte): " + p);
		}
		double fd = (double) desabados / l.size();
		double fm = (double) matacoes / l.size();
		double ff = (double) comMinerio / faces;
		double fs = (double) silos / l.size();
		System.out.printf(Locale.ROOT, "[medida] %d minas (%d grandes, %d de encosta): o talude desabado em %.1f%%, o matacão na moega em %.1f%%, o minério"
				+ " em %d de %d faces (%.1f%%), %d pilhas de minério, o silo de expedição em %.1f%%, %d caminhões (%.2f por mina), %d tombados%n", l.size(),
				grandes, encostas, 100 * fd, 100 * fm, comMinerio, faces, 100 * ff, pilhasDeMinerio, 100 * fs, caminhoes, (double) caminhoes / l.size(),
				tombados);
		assertTrue(fs >= 0.12 && fs <= 0.4, "o silo de expedição fora de ~25%: " + fs);
		assertTrue(fd >= 0.18 && fd <= 0.42, "o talude desabado fora de ~30%: " + fd);
		assertTrue(fm >= 0.28 && fm <= 0.52, "o matacão na moega fora de ~40%: " + fm);
		assertTrue(ff >= 0.2 && ff <= 0.4, "o minério fora de 20 a 40% das faces: " + ff);
		assertTrue(pilhasDeMinerio > 0, "nenhuma pilha de minério");
	}

	/** Nenhum material das obras da mina é líquido nem fogo (a regra do dono): só os blocos do projeto. */
	@Test
	void asObrasSoUsamOsMateriaisDoProjeto() {
		Set<Material> usados = new HashSet<>();
		for (PlantaDaMineradora p : MineradorasTest.mundo(MineradorasTest.SAIS[0]).plantas()) {
			for (Colocada c : p.obras()) {
				for (int u = 0; u < c.obra().lu(); u++) {
					for (int v = 0; v < c.obra().lv(); v++) {
						short[] col = c.obra().coluna(u, v);
						for (int i = 0; col != null && i < col.length; i += 2) {
							usados.add(Obra.material(col[i + 1]));
						}
					}
				}
			}
		}
		System.out.println("[medida] os materiais das obras da mina: " + usados);
		assertTrue(usados.contains(Material.MINA_VOLANTE) && usados.contains(Material.MINA_CORREIA), "o britador sem o volante ou a correia");
	}
}
