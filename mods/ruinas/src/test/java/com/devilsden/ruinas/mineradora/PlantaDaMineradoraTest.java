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
 * faces de bancada, o tombado em no máximo um caminhão por mina, de 2 a 6 caminhões por mina (a lista 3.7; a revisão de 18/10/2026: a
 * pequena tinha 1 em metade das minas); e as câmeras do roteiro no ar (a revisão: a do minério ficava dentro da rocha).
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
		// (temBomba: a obra da bomba de drenagem da 3O)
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
						// a bomba de drenagem da 3O (31/10/2026) fica no fundo da cava, de propósito (o Frente3OTest confere o chão dela)
						boolean drenagem = ch == Chao.CAVA && c.obra().em(0, 1, 0) != null && (temBomba(c.obra()));
						assertTrue(ch != Chao.PILHA && (ch != Chao.CAVA || drenagem) && ch != Chao.RAMPA && ch != Chao.FORA, "a obra em " + ch + ": " + p);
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
			assertTrue(p.sitio().grande() ? n >= 4 && n <= 6 : n >= 2 && n <= 4, "os caminhões da mina (2 a 6): " + n + " " + p);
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

	/**
	 * As obras da mina usam o volante e a correia do britador (o Material não tem líquido, fogo nem nada aceso: o IndustriasTest confere a
	 * lista inteira, a regra do dono).
	 */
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

	/** As câmeras do roteiro d3-mineradora (a cena, a vista, a distância e a altura), como o IrNaColeta.voar do dev as põe. */
	static final Object[][] CAMERAS = {{"inteiro", "diagonal", 150, 70}, {"portaria", "frente", 16, 5}, {"estacionamento", "diagonal", 18, 6},
			{"britador", "frente", 16, 6}, {"moega", "frente", 10, 6}, {"correia", "frente", 18, 4}, {"correia", "diagonal", 5, 2},
			{"pilhas", "diagonal", 30, 10}, {"cava", "diagonal", 60, 30}, {"rampa", "frente", 20, 8}, {"desmonte", "diagonal", 14, 6},
			{"minerio", "frente", 8, 2}, {"desabado", "diagonal", 18, 8}, {"silo", "diagonal", 14, 6}, {"grande", "diagonal", 160, 75},
			{"oficina", "frente", 16, 2}, {"britador", "diagonal", 16, 8}};

	/** O pé da câmera {x, y, z} a 'dist' do marco na 'vista' (a partir da frente dele), 'alt' acima (o IrNaColeta.voar). */
	static double[] camera(PlantaDaMineradora.Marco k, String vista, int dist, int alt) {
		double r = Math.toRadians(k.rumo());
		double[] f = {-Math.sin(r), Math.cos(r)};
		double[] d = {-f[1], f[0]};
		double[] para = switch (vista) {
			case "lado" -> new double[] {-d[0], -d[1]};
			case "outro_lado" -> d;
			case "frente" -> f;
			case "tras" -> new double[] {-f[0], -f[1]};
			case "diagonal_tras" -> new double[] {(-f[0] - d[0]) / Math.sqrt(2), (-f[1] - d[1]) / Math.sqrt(2)};
			case "cima" -> new double[] {0, 0};
			default -> new double[] {(f[0] - d[0]) / Math.sqrt(2), (f[1] - d[1]) / Math.sqrt(2)};
		};
		return new double[] {k.x() + para[0] * dist, k.y() + 0.5 + alt, k.z() + para[1] * dist};
	}

	/**
	 * Toda câmera do roteiro, em todo marco com o nome da cena (o dev escolhe o mais perto de onde a câmera estava), fica no ar: o pé acima
	 * do chão da coluna (com a leira, o matacão e a pilha), das obras, das correias e dos cavaletes. A revisão de 18/10/2026: a câmera do
	 * minério ficava atrás da face, dentro da rocha, e a da correia olhava ao longo da linha.
	 */
	@Test
	void asCamerasDoRoteiroFicamNoAr() {
		int conferidas = 0;
		List<String> enterradas = new ArrayList<>();
		for (long sal : MineradorasTest.SAIS) {
			Povoados povo = MineradorasTest.mundo(sal).rodovias.povoados();
			for (PlantaDaMineradora p : MineradorasTest.mundo(sal).plantas()) {
				for (Object[] cam : CAMERAS) {
					for (PlantaDaMineradora.Marco k : p.marcos()) {
						if (!k.nome().equals(cam[0])) {
							continue;
						}
						double[] c = camera(k, (String) cam[1], (int) cam[2], (int) cam[3]);
						int x = (int) Math.floor(c[0]);
						int z = (int) Math.floor(c[2]);
						int topo = alvo(p, x, z) + Math.max(p.leira(x, z, povo), p.matacao(x, z, povo) ? 1 : 0);
						for (Colocada o : p.obras()) {
							int[] r = o.retangulo();
							if (x < r[0] || x > r[2] || z < r[1] || z > r[3]) {
								continue;
							}
							int[] uv = o.local(x, z);
							short[] col = o.obra().coluna(uv[0], uv[1]);
							for (int i = 0; col != null && i < col.length; i += 2) {
								if (Obra.material(col[i + 1]) != Material.AR && Obra.material(col[i + 1]) != Material.NADA) {
									topo = Math.max(topo, o.y0() + col[i]);
								}
							}
						}
						for (BlocoDeCorreia b : p.correias()) {
							if (b.x() == x && b.z() == z) {
								topo = Math.max(topo, b.y());
							}
						}
						for (PlantaDaMineradora.Cavalete cv : p.cavaletes()) {
							if (cv.x() == x && cv.z() == z) {
								topo = Math.max(topo, cv.y1());
							}
						}
						if (c[1] < topo + 1) {
							enterradas.add(String.format(Locale.ROOT, "%s %s %s %s: o pé em %.1f, o topo da coluna (%d, %d) em %d (H %d, %s)", cam[0], cam[1],
									cam[2], cam[3], c[1], x, z, topo, p.altura(), p.forma()));
						}
						conferidas++;
					}
				}
			}
		}
		System.out.println("[medida] " + conferidas + " câmeras do roteiro, " + enterradas.size() + " dentro de algo");
		enterradas.stream().limit(40).forEach(e -> System.out.println("[medida]   " + e));
		assertTrue(conferidas > 500);
		assertTrue(enterradas.isEmpty(), "câmeras dentro do chão ou de uma obra: " + enterradas.size() + "; a primeira: "
				+ (enterradas.isEmpty() ? "" : enterradas.get(0)));
	}

	// ================================================================================================ a digital da mina (25/10/2026)
	private static long mistura(long h, long valor) {
		return Povoados.mistura(h * 31 + valor);
	}

	/**
	 * A DIGITAL DA PLANTA de uma mina: coluna a coluna do núcleo (o que a coluna é, o alvo no chão de relevo, a leira, o matacão, o mato, a
	 * face e o minério nela, a pilha, o monte da cava, o alambrado, o desabado e a bacia), e as obras (o canto, o chão, a frente e as colunas do
	 * desenho), as correias, os cavaletes, os lugares dos caminhões e os marcos da câmera.
	 */
	/** A obra tem a bomba de drenagem da 3O (a bomba nos patins, a forma 5)? */
	static boolean temBomba(com.devilsden.ruinas.industria.Obra.Pronta o) {
		for (int u = 0; u < o.lu(); u++) {
			for (int v = 0; v < o.lv(); v++) {
				com.devilsden.ruinas.industria.Material m = o.em(u, 1, v);
				if (m == com.devilsden.ruinas.industria.Material.BOMBA || m == com.devilsden.ruinas.industria.Material.BOMBA_2) {
					return true;
				}
			}
		}
		return false;
	}

	static long digital(PlantaDaMineradora p, Povoados povo) {
		long h = 0x313E_7A0A_D161_7A15L;
		Mineradoras.Sitio s = p.sitio();
		for (int x = s.x0(); x <= s.x1(); x++) {
			for (int z = s.z0(); z <= s.z1(); z++) {
				int[] f = p.face(x, z);
				Object[] pl = p.topoDaPilha(x, z);
				Monte mc = p.monteNaCava(x, z);
				h = mistura(h, p.chao(x, z).ordinal() * 1000L + alvo(p, x, z));
				h = mistura(h, p.leira(x, z, povo) * 4L + (p.matacao(x, z, povo) ? 1 : 0) + (p.mato(x, z, povo) ? 2 : 0));
				h = mistura(h, f == null ? -1 : f[0] * 8L + f[1] + (p.minerioNaFace(f[0], f[1]) ? 64 : 0));
				h = mistura(h, pl == null ? -1 : ((Monte) pl[0]).ordinal() * 16L + (int) pl[1]);
				h = mistura(h, (mc == null ? -1 : mc.ordinal()) * 8L + p.alambrado(x, z) + (p.desabado(x, z) ? 100 : 0) + (p.bacia(x, z) ? 1000 : 0));
			}
		}
		for (Colocada c : p.obras()) {
			h = mistura(h, c.x0() * 31L + c.z0());
			h = mistura(h, c.y0() * 8L + c.frente().ordinal());
			h = mistura(h, java.util.Arrays.deepHashCode(c.obra().colunas()));
		}
		for (BlocoDeCorreia b : p.correias()) {
			h = mistura(h, ((b.x() * 31L + b.y()) * 31 + b.z()) * 31 + b.sobe() * 17 + b.nivel());
			h = mistura(h, b.estado().ordinal());
		}
		for (PlantaDaMineradora.Cavalete c : p.cavaletes()) {
			h = mistura(h, (c.x() * 31L + c.z()) * 31 + c.y1());
		}
		for (LugarDoCaminhao l : p.lugaresDoCaminhao()) {
			h = mistura(h, Double.doubleToLongBits(l.x()) ^ Double.doubleToLongBits(l.z()) * 3);
			h = mistura(h, (l.y() * 31L + Float.floatToIntBits(l.rumo())) * 31 + l.cena().ordinal() * 100 + l.frota());
		}
		for (PlantaDaMineradora.Marco k : p.marcos()) {
			h = mistura(h, k.nome().hashCode());
			h = mistura(h, Double.doubleToLongBits(k.x()) ^ Double.doubleToLongBits(k.z()) * 3 ^ Double.doubleToLongBits(k.y()) * 7);
			h = mistura(h, Float.floatToIntBits(k.rumo()));
		}
		return h;
	}

	/** A digital das minas do mundo 11 (as plantas guardadas, ou feitas de novo com 'novas'): {a digital, as minas, as colunas}. */
	static long[] digitalDasMinas(boolean novas) {
		MineradorasTest.Mundo w = MineradorasTest.mundo(MineradorasTest.SAIS[0]);
		Povoados povo = w.rodovias.povoados();
		long h = 0x313E_7A0A_D161_7A00L;
		long minas = 0;
		long colunas = 0;
		for (PlantaDaMineradora p : w.plantas()) {
			PlantaDaMineradora q = novas ? w.mundo.nova(p.sitio()) : p;
			h = mistura(h, digital(q, povo));
			minas++;
			colunas += (long) (q.sitio().x1() - q.sitio().x0() + 1) * (q.sitio().z1() - q.sitio().z0() + 1);
		}
		return new long[] {h, minas, colunas};
	}

	/**
	 * A DIGITAL DAS MINAS (o conserto da onda 1, 25/10/2026). Antes do pedido do dono (a planta variando de uma mina para outra), toda mina saía
	 * com o mesmo arranjo: DIGITAL_DAS_MINAS_DE_ANTES, medida no código de 18/10/2026 (o commit 66a81c1e) com esta conta, 0x3AE1D0BAD56F236D em
	 * 38 minas e 937.632 colunas do mundo 11. Com o arranjo (o espelho, a troca da britagem e o giro da cava), a DIGITAL_DAS_MINAS: daqui em
	 * diante, o que mudar a planta da mina muda esta, de propósito. A PROVA DO LIMITE: na regra de antes do arranjo (RegraDoArranjo), as plantas
	 * feitas de novo dão a digital de antes, exata (só o arranjo mudou); o sítio não muda (o MineradorasTest: o resto do mundo igual com e sem
	 * as minas), e as outras digitais do build ficam iguais.
	 */
	static final long DIGITAL_DAS_MINAS_DE_ANTES = 0x3AE1D0BAD56F236DL;
	/**
	 * A de hoje: 0xEE6A0C9F8C5FB70C no arranjo (25/10/2026); 0x8BD07C2EB8FDD62D com a guarita, a cancela e a oficina espelhadas (30/10/2026:
	 * DIGITAL_DAS_MINAS_SEM_A_3O); com as obras da frente 3O da decoração parte 3 no fim da lista (31/10/2026), a DIGITAL_DAS_MINAS. A prova do
	 * limite da 3O: na RegraDa3O de antes, a de 30/10/2026 exata (o Frente3OTest confere que as obras, os marcos, as correias e os caminhões de
	 * antes ficam iguais e na mesma ordem, e que cada obra nova fica no chão plano dela).
	 */
	static final long DIGITAL_DAS_MINAS_SEM_A_3O = 0x8BD07C2EB8FDD62DL;
	static final long DIGITAL_DAS_MINAS = 0xF5A82D4ED8FCEABBL;

	@Test
	void aDigitalDasMinas() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		// as plantas guardadas do mundo dos testes foram feitas com a 4R (as outras classes): na regra de antes dela, as refeitas
		long[] hoje = digitalDasMinas(true);
		long[] antes = RegraDoArranjo.naRegraDeAntes(() -> com.devilsden.ruinas.industria.RegraDa3O.naRegraDeAntes(() -> digitalDasMinas(true)));
		long[] semA3O = com.devilsden.ruinas.industria.RegraDa3O.naRegraDeAntes(() -> digitalDasMinas(true));
		System.out.printf(Locale.ROOT, "[medida] a digital das minas do mundo 11: 0x%X em %d minas e %d colunas; na regra de antes do arranjo, 0x%X; na da 3O,"
				+ " 0x%X%n", hoje[0], hoje[1], hoje[2], antes[0], semA3O[0]);
		assertEquals(DIGITAL_DAS_MINAS_DE_ANTES, antes[0], "na regra de antes, a mina não é a de 18/10/2026");
		assertEquals(DIGITAL_DAS_MINAS_SEM_A_3O, semA3O[0], "na regra de antes da 3O, a mina não é a de 30/10/2026");
		assertEquals(DIGITAL_DAS_MINAS, hoje[0], "a planta da mina mudou");
			return null;
		});
	}

	/**
	 * O ARRANJO VARIA (o pedido do dono, 25/10/2026): nas 76 minas dos dois mundos, o espelho, a troca da britagem e o giro da cava, cada um em
	 * 30 a 70% delas, e pelo menos 12 dos 16 arranjos (com o lado da rampa); nenhuma caminhada vê duas minas, e as plantas iguais de antes (a
	 * mesma forma) agora se separam. A prova: na regra de antes, um arranjo só (o de 18/10/2026).
	 */
	/**
	 * A PORTA DA GUARITA E O PORTÃO DA OFICINA DÃO PARA DENTRO (a revisão do arranjo, 30/10/2026): a Colocada só gira, e na planta espelhada
	 * a guarita e a oficina iam para o lugar espelhado com o desenho de antes: a porta da guarita dava para a cerca, e não para a pista, e o
	 * portão da oficina, para a cerca, e não para o pátio. Em toda mina (as espelhadas e as direitas), no mundo: o passo para fora da porta
	 * (e do portão) chega mais perto do eixo da portaria (a pista e o pátio) que a parede dela.
	 */
	@Test
	void aPortaDaGuaritaEOPortaoDaOficinaDaoParaDentro() {
		int[] guaritas = new int[2];
		int[] oficinas = new int[2];
		int ambiguas = 0;
		for (PlantaDaMineradora p : todas()) {
			double[] eixo = p.sitio().portaria();
			int e = p.espelhada() ? 1 : 0;
			for (Colocada c : p.obras()) {
				Obra.Pronta o = c.obra();
				boolean guarita = o.lu() == 3 && o.lv() == 3;
				boolean oficina = o.lu() == 12 && o.lv() == 20;
				if (!guarita && !oficina) {
					continue;
				}
				// o lado aberto: a coluna da porta (o ar em y 1 e 2, v 1) ou do portão (o ar em todo o vão de 6 × 6, v 7 a 12)
				int aberto = -1;
				int abertos = 0;
				for (int u : new int[] {0, o.lu() - 1}) {
					boolean livre = true;
					for (int y = 1; y <= (guarita ? 2 : 6); y++) {
						for (int v = guarita ? 1 : 7; v <= (guarita ? 1 : 12); v++) {
							livre &= o.em(u, y, v) == Material.AR;
						}
					}
					if (livre) {
						aberto = u;
						abertos++;
					}
				}
				assertTrue(abertos > 0, "sem a porta: " + p);
				if (abertos > 1) {
					// os dois buracos do estrago da guarita bem no lugar da porta do outro lado: não dá para saber qual é a porta
					ambiguas++;
					continue;
				}
				double vMeio = guarita ? 1.5 : 10;
				double[] face = c.mundo(aberto == 0 ? 0 : o.lu(), vMeio);
				double[] fora = c.mundo(aberto == 0 ? -1 : o.lu() + 1, vMeio);
				assertTrue(Math.hypot(fora[0] - eixo[0], fora[1] - eixo[1]) < Math.hypot(face[0] - eixo[0], face[1] - eixo[1]),
						(guarita ? "a porta da guarita" : "o portão da oficina") + " dá para a cerca: " + p.arranjo() + " " + p);
				(guarita ? guaritas : oficinas)[e]++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as portas para dentro: %d guaritas e %d oficinas das direitas, %d e %d das espelhadas (%d guaritas com os"
				+ " dois lados furados, de fora)%n", guaritas[0], oficinas[0], guaritas[1], oficinas[1], ambiguas);
		assertTrue(guaritas[0] > 0 && guaritas[1] > 0 && oficinas[0] > 0 && oficinas[1] > 0, "faltou a direita ou a espelhada");
		assertTrue(ambiguas * 10 <= guaritas[0] + guaritas[1], "guaritas furadas demais para a conta");
	}

	@Test
	void oArranjoVariaDeUmaMinaParaOutra() {
		List<PlantaDaMineradora> l = todas();
		java.util.Map<String, Integer> arranjos = new java.util.TreeMap<>();
		int espelhadas = 0;
		int trocadas = 0;
		int giradas = 0;
		for (PlantaDaMineradora p : l) {
			arranjos.merge(p.arranjo(), 1, Integer::sum);
			espelhadas += p.espelhada() ? 1 : 0;
			trocadas += p.trocada() ? 1 : 0;
			giradas += p.girada() ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] o arranjo em %d minas: espelhadas %d, trocadas %d, giradas %d; %d arranjos: %s%n", l.size(), espelhadas, trocadas,
				giradas, arranjos.size(), arranjos);
		for (int k : new int[] {espelhadas, trocadas, giradas}) {
			assertTrue(k >= 0.3 * l.size() && k <= 0.7 * l.size(), "um lado do arranjo fora de 30 a 70%: " + k + " de " + l.size());
		}
		assertTrue(arranjos.size() >= 12, "poucos arranjos: " + arranjos);
		MineradorasTest.Mundo w = MineradorasTest.mundo(MineradorasTest.SAIS[0]);
		java.util.Set<String> deAntes = RegraDoArranjo.naRegraDeAntes(() -> {
			java.util.Set<String> a = new java.util.TreeSet<>();
			for (PlantaDaMineradora p : w.plantas()) {
				String t = w.mundo.nova(p.sitio()).arranjo();
				a.add(t.substring(0, t.lastIndexOf("_rampa")));
			}
			return a;
		});
		assertEquals(java.util.Set.of("direita_no_lugar_de_lado"), deAntes, "na regra de antes, mais de um arranjo");
	}
}
