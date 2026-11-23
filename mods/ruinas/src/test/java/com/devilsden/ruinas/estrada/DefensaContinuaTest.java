package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.BlocosDaRua3R;
import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A DEFENSA CONTÍNUA (a frente B3 dos ajustes da Alpha, 22/11/2026; a lista lista-b3.md), sem o jogo, nas rodovias do mundo do hash (o
 * HashDeAntes): o traçado sem escada (um dono por pedaço, todos no acostamento, nenhum repetido, a troca de eixo), a junta igual pelos dois
 * vizinhos em janelas diferentes (o chunk de cada um), a ficha pelo NBT, os fins pelo vizinho que está, e o CONJUNTO com a Estrada (a
 * revisão da junção 30): as colunas de verdade da Estrada (o Estrada.colunas) numa PONTE em toda a rodovia (o chão do mundo 10 abaixo do
 * asfalto), a defensa só nas donas, nenhum cubo da mureta e nenhum poste de luz onde a lâmina passa, as emendas sem degrau e sem canto
 * aberto, e nenhuma medida do chão cru (o custo da geração: o Rodovias.custo).
 */
class DefensaContinuaTest {
	private static Rodovias mundo;
	private static List<Trecho> rodovias;

	@AfterAll
	static synchronized void soltar() {
		mundo = null;
		rodovias = null;
	}

	static synchronized Rodovias mundo() {
		if (mundo == null) {
			mundo = HashDeAntes.comTudo();
			rodovias = new ArrayList<>();
			Set<Long> vistas = new HashSet<>();
			for (Povoado c : HashDeAntes.cidades(mundo)) {
				for (Trecho t : mundo.rodoviasDaCidade(c)) {
					if (!t.rua() && !t.ferrovia() && vistas.add(t.semente())) {
						rodovias.add(t);
					}
				}
			}
		}
		return mundo;
	}

	/** A estação da coluna (a conta da Estrada: o meio do bloco no trecho). */
	private static double estacao(Trecho t, int x, int z) {
		return Povoados.posicao(t, x + 0.5, z + 0.5).estacao();
	}

	/** As medidas do chão cru do mundo até agora (o "N medidas do chão em T ms" do Rodovias.custo). */
	private static long medidas(Rodovias r) {
		String c = r.custo();
		return Long.parseLong(c.substring(0, c.indexOf(' ')));
	}

	private static long chave(int x, int z) {
		return (long) x << 32 ^ z & 0xFFFFFFFFL;
	}

	@Test
	void aFichaVaiEVoltaPeloNbt() {
		Random a = new Random(22112026);
		for (int i = 0; i < 200; i++) {
			FichaDaDefensa f = new FichaDaDefensa(a.nextFloat(), a.nextFloat() - 0.5F, a.nextFloat(), a.nextFloat(), a.nextFloat(), a.nextFloat(),
					a.nextFloat(), a.nextFloat(), a.nextFloat(), a.nextFloat(), a.nextFloat(), a.nextFloat(), a.nextFloat(), a.nextFloat() * 3,
					a.nextFloat() * 2, a.nextFloat(), a.nextFloat(), a.nextFloat(), a.nextFloat(), a.nextInt(3), a.nextInt(3),
					i % 7 == 0 ? FichaDaDefensa.SEM : FichaDaDefensa.vizinho(a.nextInt(5) - 2, a.nextInt(5) - 2, a.nextInt(5) - 2), FichaDaDefensa.SEM,
					a.nextBoolean());
			assertEquals(f, FichaDaDefensa.decodificar(f.codificar()), "a ficha pelo NBT");
		}
		assertEquals(-2, FichaDaDefensa.doVizinho(FichaDaDefensa.vizinho(-2, 3, 1))[0]);
		assertEquals(3, FichaDaDefensa.doVizinho(FichaDaDefensa.vizinho(-2, 3, 1))[1]);
		assertNull(FichaDaDefensa.doVizinho(FichaDaDefensa.SEM));
		assertNull(FichaDaDefensa.decodificar(new int[] {1, 2, 3}), "o tamanho errado");
		int[] r = new FichaDaDefensa(0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, true).codificar();
		r[0] = 99;
		assertNull(FichaDaDefensa.decodificar(r), "a versão errada");
	}

	@Test
	void oFimEhPeloVizinhoQueEsta() {
		int inteira = BlocosDaRua3R.DEFENSA_INTEIRA;
		int amassada = BlocosDaRua3R.DEFENSA_AMASSADA;
		int torto = BlocosDaRua3R.POSTE_TORTO;
		int chao = BlocosDaRua3R.LAMINA_NO_CHAO;
		int poste = BlocosDaRua3R.SO_O_POSTE;
		int pendurada = BlocosDaRua3R.PENDURADA;
		assertEquals(FichaDaDefensa.CONTINUA, DesenhoDaDefensa.fim(inteira, amassada, FichaDaDefensa.PONTA));
		assertEquals(FichaDaDefensa.CONTINUA, DesenhoDaDefensa.fim(torto, inteira, FichaDaDefensa.CORTE));
		// a deitada fica no chão do próprio bloco: nunca continua (na subida, o vizinho está um bloco acima)
		assertEquals(FichaDaDefensa.CORTE, DesenhoDaDefensa.fim(chao, chao, FichaDaDefensa.PONTA));
		assertEquals(FichaDaDefensa.CORTE, DesenhoDaDefensa.fim(inteira, poste, FichaDaDefensa.PONTA));
		assertEquals(FichaDaDefensa.CORTE, DesenhoDaDefensa.fim(inteira, pendurada, FichaDaDefensa.PONTA));
		assertEquals(FichaDaDefensa.CORTE, DesenhoDaDefensa.fim(chao, inteira, FichaDaDefensa.PONTA));
		assertEquals(FichaDaDefensa.PONTA, DesenhoDaDefensa.fim(inteira, -1, FichaDaDefensa.PONTA));
		assertEquals(FichaDaDefensa.CORTE, DesenhoDaDefensa.fim(inteira, -1, FichaDaDefensa.CORTE));
		// a simetria: os dois lados de uma emenda continuam juntos ou não continuam
		int[] formas = {inteira, amassada, chao, torto, poste, pendurada};
		for (int a : formas) {
			for (int b : formas) {
				assertEquals(DesenhoDaDefensa.fim(a, b, FichaDaDefensa.PONTA) == FichaDaDefensa.CONTINUA,
						DesenhoDaDefensa.fim(b, a, FichaDaDefensa.PONTA) == FichaDaDefensa.CONTINUA, "a emenda de " + a + " com " + b);
			}
		}
	}

	@Test
	void oTracadoNaoTemEscada() {
		mundo();
		int pedacos = 0;
		int semDono = 0;
		int daTroca = 0;
		int fora = 0;
		int repetidos = 0;
		double pior = 0;
		for (Trecho t : rodovias) {
			double l = t.via().borda - 0.5;
			for (int lado : new int[] {-1, 1}) {
				List<TracadoDaDefensa.Pedaco> ps = TracadoDaDefensa.pedacos(t, lado, 0, t.xs().length - 2);
				Set<Long> donos = new HashSet<>();
				for (int i = 1; i + 1 < ps.size(); i++) {
					TracadoDaDefensa.Pedaco p = ps.get(i);
					assertEquals(ps.get(i - 1).b(), p.a(), "a saída de um é a entrada do seguinte");
					assertTrue(p.b().s() > p.a().s(), "o pedaço anda para a frente");
					if (p.a().s() < 8 || p.b().s() > t.comprimento() - 8) {
						continue;
					}
					pedacos++;
					pior = Math.max(pior, Math.abs(Povoados.posicao(t, p.a().x(), p.a().z()).lado() * lado - l));
					if (!p.comum()) {
						daTroca++;
					}
					if (!p.temDono()) {
						semDono++;
						continue;
					}
					if (!donos.add(chave(p.donoX(), p.donoZ()))) {
						repetidos++;
					}
					double a = Povoados.posicao(t, p.donoX() + 0.5, p.donoZ() + 0.5).lado() * lado;
					if (a < t.via().borda - 1 || a >= t.via().borda) {
						fora++;
					}
				}
			}
		}
		System.out.printf("[B3] o traçado: %d pedaços em %d rodovias; %d da troca de eixo; %d sem dono; %d repetidos; %d fora do acostamento; "
				+ "a junta a no máximo %.4f da linha%n", pedacos, rodovias.size(), daTroca, semDono, repetidos, fora, pior);
		assertTrue(pedacos > 2000, "poucos pedaços: " + pedacos);
		assertTrue(daTroca > 0, "nenhuma troca de eixo (perto de 45°)");
		assertEquals(0, repetidos, "dois pedaços com o mesmo dono");
		assertEquals(0, fora, "um dono fora do acostamento");
		assertTrue(semDono * 1000 <= pedacos, "pedaços sem dono demais: " + semDono);
		assertTrue(pior < 0.02, "a junta longe da linha: " + pior);
	}

	@Test
	void aJuntaEhAMesmaPelosDoisVizinhos() {
		mundo();
		int conferidas = 0;
		for (Trecho t : rodovias) {
			for (int lado : new int[] {-1, 1}) {
				List<TracadoDaDefensa.Pedaco> ps = TracadoDaDefensa.pedacos(t, lado, 0, t.xs().length - 2);
				for (int i = 1; i + 2 < ps.size(); i++) {
					TracadoDaDefensa.Pedaco p = ps.get(i);
					TracadoDaDefensa.Pedaco q = ps.get(i + 1);
					if (!p.temDono() || !q.temDono() || p.a().s() < 24 || q.b().s() > t.comprimento() - 24) {
						continue;
					}
					// cada um pela janela da própria coluna (o chunk dele): a mesma junta, a mesma conta
					TracadoDaDefensa.Vizinhanca vp = TracadoDaDefensa.doDono(t, lado, p.donoX(), p.donoZ(), estacao(t, p.donoX(), p.donoZ()));
					TracadoDaDefensa.Vizinhanca vq = TracadoDaDefensa.doDono(t, lado, q.donoX(), q.donoZ(), estacao(t, q.donoX(), q.donoZ()));
					assertNotNull(vp, "o dono não achou o pedaço dele");
					assertNotNull(vq, "o dono não achou o pedaço dele");
					assertEquals(p, vp.pedaco(), "o pedaço pela janela da coluna");
					assertEquals(q, vq.pedaco(), "o pedaço pela janela da coluna");
					assertEquals(vp.pedaco().b(), vq.pedaco().a(), "a junta pelos dois vizinhos");
					assertEquals(vp.depois(), vq.pedaco(), "o de depois");
					assertEquals(vq.antes(), vp.pedaco(), "o de antes");
					assertEquals(vp.pedaco(), TracadoDaDefensa.daColuna(t, lado, p.donoX(), p.donoZ(), estacao(t, p.donoX(), p.donoZ())).pedaco(),
							"o pedaço da coluna dona");
					conferidas++;
				}
			}
		}
		System.out.println("[B3] as juntas pelos dois vizinhos: " + conferidas);
		assertTrue(conferidas > 2000, "poucas juntas conferidas: " + conferidas);
	}

	/** Uma defensa posta pela Estrada no teste: a coluna, o bloco em h + 1, a conta e a coluna da Estrada. */
	private record Posta(int x, int z, int h, Defensas.Conta conta, Estrada.Coluna coluna) {
	}

	/**
	 * O CONJUNTO com a Estrada (a revisão da junção 30): os chunks ao longo de todas as rodovias, as colunas de verdade da Estrada, e o chão do
	 * mundo 10 abaixo do asfalto em toda a rodovia (a ponte). No acostamento, cada coluna é DONA (a defensa), SEM MURETA (a outra coluna de um
	 * pedaço com a defensa) ou da MURETA. Nenhum cubo da mureta onde a lâmina passa; nenhum poste de luz no pedaço com a defensa nem onde a
	 * lâmina passa; as emendas da lâmina com o canto fechado e sem degrau; e nenhuma medida do chão cru (o custo da geração).
	 */
	@Test
	void naPonteALaminaNaoPassaPorMuretaNemPoste() {
		Rodovias r = mundo();
		Map<Long, Posta> donas = new HashMap<>();
		Set<Long> muretas = new HashSet<>();
		Set<Long> semMureta = new HashSet<>();
		Map<Long, Integer> hDaMureta = new HashMap<>();
		Set<Long> chunks = new HashSet<>();
		long medidasDaDefensa = 0;
		for (Trecho t : rodovias) {
			for (double s = 16; s < t.comprimento() - 16; s += 12) {
				for (int lado : new int[] {-1, 1}) {
					double[] w = Bloqueios.ponto(t, s, lado * (t.via().borda - 0.5));
					int x0 = Math.floorDiv((int) Math.floor(w[0]), 16) * 16;
					int z0 = Math.floorDiv((int) Math.floor(w[1]), 16) * 16;
					if (!chunks.add(chave(x0, z0))) {
						continue;
					}
					Estrada.Coluna[] colunas = colunas(r, r.trechosPerto(x0, z0, x0 + 15, z0 + 15), x0, z0);
					long antes = medidas(r);
					for (int i = 0; i < 256; i++) {
						Estrada.Coluna c = colunas[i];
						if (c == null || c.trecho().rua() || c.trecho().ferrovia() || Leito.faixa(c.trecho().via(), Math.abs(c.lado())) != Leito.Faixa.CALCADA) {
							continue;
						}
						int x = x0 + (i & 15);
						int z = z0 + (i >> 4);
						int h = (int) Math.floor(c.altura());
						int chao = h - 10;
						Defensas.Conta k = Defensas.contaNaColuna(r, c, x, z, h, chao, true);
						if (k != null) {
							donas.put(chave(x, z), new Posta(x, z, h, k, c));
						} else if (Defensas.semMureta(r, c, x, z, h, chao)) {
							semMureta.add(chave(x, z));
						} else {
							muretas.add(chave(x, z));
							hDaMureta.put(chave(x, z), h);
						}
					}
					medidasDaDefensa += medidas(r) - antes;
				}
			}
		}
		// a lâmina de cada dona: os pontos das faces de frente e de trás, de 0,05 em 0,05 ao longo, na altura dela (o fim pelo vizinho dono)
		int atravessadas = 0;
		int encostadas = 0;
		Set<Long> sobALamina = new HashSet<>();
		Map<String, Integer> conta = new TreeMap<>();
		double piorCanto = 0;
		double piorInclinacao = 0;
		for (Posta d : donas.values()) {
			FichaDaDefensa f = d.conta().ficha();
			int forma = d.conta().forma();
			int fa = DesenhoDaDefensa.fim(forma, formaDoVizinho(donas, d, f.vizA()), f.fimA());
			int fb = DesenhoDaDefensa.fim(forma, formaDoVizinho(donas, d, f.vizB()), f.fimB());
			conta.merge("forma " + forma, 1, Integer::sum);
			conta.merge("fim " + fa, 1, Integer::sum);
			conta.merge("fim " + fb, 1, Integer::sum);
			FichaDaDefensa visto = f.comFins(fa, fb);
			DesenhoDaDefensa.Secao[] s = DesenhoDaDefensa.secoes(visto, forma);
			if (s == null || forma == BlocosDaRua3R.PENDURADA) {
				continue;
			}
			piorInclinacao = Math.max(piorInclinacao, Math.abs(f.by() - f.ay()) / Math.max(0.5, Math.hypot(f.bx() - f.ax(), f.bz() - f.az())));
			for (int metade = 0; metade < 2; metade++) {
				for (double u = 0; u <= 1.0001; u += 0.05) {
					for (double[][] lado : new double[][][] {{s[metade].ab(), s[metade + 1].ab()}, {s[metade].fb(), s[metade + 1].fb()}}) {
						double px = d.x() + lado[0][0] + (lado[1][0] - lado[0][0]) * u;
						double py = d.h() + 1 + lado[0][1] + (lado[1][1] - lado[0][1]) * u;
						double pz = d.z() + lado[0][2] + (lado[1][2] - lado[0][2]) * u;
						int cx = (int) Math.floor(px);
						int cz = (int) Math.floor(pz);
						long ck = chave(cx, cz);
						if (cx == d.x() && cz == d.z()) {
							continue;
						}
						// a lâmina por dentro da coluna (a mais de 0,02 da beira) ou encostada (a seção da junta fica na linha da faixa)
						double dentro = Math.min(Math.min(px - cx, cx + 1 - px), Math.min(pz - cz, cz + 1 - pz));
						if (dentro > 0.02) {
							sobALamina.add(ck);
						}
						if (muretas.contains(ck)) {
							int hm = hDaMureta.get(ck);
							// o cubo da mureta vai de hm + 1 a hm + 2
							if (py > hm + 1 && py < hm + 2 + 0.3) {
								if (dentro > 0.02) {
									atravessadas++;
									if (atravessadas <= 6) {
										System.out.printf("[B3] atravessa: a dona (%d, %d, %d) forma %d, fins %d %d, u %.2f metade %d, o ponto (%.2f, %.2f, %.2f) dentro %.2f, a mureta h %d%n",
												d.x(), d.h() + 1, d.z(), forma, fa, fb, u, metade, px, py, pz, dentro, hm);
									}
								} else {
									encostadas++;
								}
							}
						}
					}
				}
			}
			// a emenda com a dona de depois (o canto da seção pelos dois lados, no mundo)
			int[] vb = FichaDaDefensa.doVizinho(f.vizB());
			Posta seguinte = vb == null ? null : donas.get(chave(d.x() + vb[0], d.z() + vb[2]));
			if (seguinte != null && fb == FichaDaDefensa.CONTINUA) {
				FichaDaDefensa g = seguinte.conta().ficha();
				int ga = DesenhoDaDefensa.fim(seguinte.conta().forma(), forma, g.fimA());
				assertEquals(FichaDaDefensa.CONTINUA, ga, "a emenda continua de um lado e não do outro");
				DesenhoDaDefensa.Secao sb = s[2];
				DesenhoDaDefensa.Secao sa = DesenhoDaDefensa.secoes(g.comFins(ga, g.fimB()), seguinte.conta().forma())[0];
				double[][] cb = {sb.ab(), sb.fb(), sb.ft(), sb.at()};
				double[][] ca = {sa.ab(), sa.fb(), sa.ft(), sa.at()};
				int[] ob = {d.x(), d.h() + 1, d.z()};
				int[] oa = {seguinte.x(), seguinte.h() + 1, seguinte.z()};
				double canto = 0;
				for (int k = 0; k < 4; k++) {
					for (int e = 0; e < 3; e++) {
						canto = Math.max(canto, Math.abs(cb[k][e] + ob[e] - (ca[k][e] + oa[e])));
					}
				}
				if (canto > 1e-4 && canto > piorCanto) {
					System.out.printf("[B3] canto aberto %.3f: (%d, %d, %d) com (%d, %d, %d); os trechos %d e %d; o vizinho dele aponta %s%n", canto, d.x(), d.h() + 1,
							d.z(), seguinte.x(), seguinte.h() + 1, seguinte.z(), d.coluna().trecho().semente(), seguinte.coluna().trecho().semente(),
							java.util.Arrays.toString(FichaDaDefensa.doVizinho(g.vizA())));
					System.out.printf("[B3]   b de um (%.4f, %.4f, %.4f) a do outro (%.4f, %.4f, %.4f); as formas %d e %d; os cantos %s / %s%n", f.bx() + d.x(),
							f.by() + d.h() + 1, f.bz() + d.z(), g.ax() + seguinte.x(), g.ay() + seguinte.h() + 1, g.az() + seguinte.z(), forma,
							seguinte.conta().forma(), java.util.Arrays.toString(cb[1]), java.util.Arrays.toString(ca[1]));
				}
				piorCanto = Math.max(piorCanto, canto);
				conta.merge("emendas", 1, Integer::sum);
			}
		}
		// os postes de luz: o tirado e o que nasce (nenhum onde a lâmina passa, nenhum numa dona)
		int tirados = 0;
		int postes = 0;
		int naLamina = 0;
		for (Trecho t : rodovias) {
			for (PostesDeLuz.Poste p : PostesDeLuz.doTrecho(t, r.desgaste())) {
				int x0 = Math.floorDiv(p.x(), 16) * 16;
				int z0 = Math.floorDiv(p.z(), 16) * 16;
				if (!chunks.contains(chave(x0, z0))) {
					continue;
				}
				postes++;
				int h = (int) Math.floor(r.greide().altura(t, estacao(t, p.x(), p.z())));
				long antes = medidas(r);
				boolean tira = Defensas.tiraOPoste(r, t, p, h, h - 10);
				medidasDaDefensa += medidas(r) - antes;
				if (tira) {
					tirados++;
				} else if (donas.containsKey(chave(p.x(), p.z())) || sobALamina.contains(chave(p.x(), p.z()))) {
					naLamina++;
				}
			}
		}
		System.out.printf("[B3] a ponte em %d chunks: %d donas, %d sem a mureta, %d com a mureta; a lâmina atravessa %d pontos de mureta e encosta "
				+ "em %d; %s; o pior canto de emenda %.2e bloco; a maior inclinação %.3f; os postes de luz: %d de %d tirados, %d na lâmina; "
				+ "as medidas do chão cru pela defensa: %d%n", chunks.size(), donas.size(), semMureta.size(), muretas.size(), atravessadas, encostadas, conta,
				piorCanto, piorInclinacao, tirados, postes, naLamina, medidasDaDefensa);
		assertTrue(donas.size() > 1000, "poucas defensas na ponte: " + donas.size());
		assertTrue(semMureta.size() > 20, "nenhuma coluna não dona num pedaço com a defensa (a diagonal)");
		assertEquals(0, atravessadas, "a lâmina atravessa o cubo da mureta");
		assertEquals(0, naLamina, "um poste de luz onde a lâmina passa");
		assertTrue(tirados > 0, "nenhum poste tirado");
		assertEquals(0, medidasDaDefensa, "a defensa mediu o chão cru (o getBaseHeight, ~2 ms cada)");
		assertTrue(conta.getOrDefault("emendas", 0) > 500, "poucas emendas");
		assertTrue(piorCanto < 1e-4, "o canto da emenda abre: " + piorCanto);
		// a linha do lado de dentro da curva é mais curta que o eixo (a 4 dele): a folga de 10%
		assertTrue(piorInclinacao <= Greide.INCLINACAO_MAXIMA * 1.1, "a lâmina mais inclinada que o greide: " + piorInclinacao);
		assertTrue(conta.getOrDefault("fim " + FichaDaDefensa.PONTA, 0) > 0, "nenhuma ponta");
		assertTrue(conta.getOrDefault("fim " + FichaDaDefensa.CORTE, 0) > 0, "nenhum corte");
		assertTrue(conta.getOrDefault("forma " + BlocosDaRua3R.DEFENSA_AMASSADA, 0) > 0, "nenhuma amassada");
	}

	/**
	 * As colunas do chunk como a Estrada as acha: a cópia fiel do Estrada.colunas (a rodovia mais perto a até a borda + o talude, só o pedaço
	 * de pé). Carregar a classe Estrada (uma Feature) pede o registro do jogo, que os testes das Ruínas não sobem.
	 */
	private static Estrada.Coluna[] colunas(Rodovias r, List<Trecho> trechos, int x0, int z0) {
		int[][] faixas = new int[trechos.size()][];
		double[][] dePe = new double[trechos.size()][];
		for (int i = 0; i < trechos.size(); i++) {
			faixas[i] = Povoados.indicesPerto(trechos.get(i), x0, z0, x0 + 15, z0 + 15, Rodovias.ALCANCE + Povoados.PASSO);
			dePe[i] = faixas[i] == null ? null : r.faixaConstruida(trechos.get(i), x0, z0, x0 + 15, z0 + 15);
		}
		Estrada.Coluna[] colunas = new Estrada.Coluna[256];
		for (int lz = 0; lz < 16; lz++) {
			for (int lx = 0; lx < 16; lx++) {
				Trecho melhorTrecho = null;
				Povoados.Posicao melhor = null;
				for (int i = 0; i < trechos.size(); i++) {
					if (faixas[i] == null) {
						continue;
					}
					Povoados.Posicao p = Povoados.posicao(trechos.get(i), x0 + lx + 0.5, z0 + lz + 0.5, faixas[i][0], faixas[i][1]);
					if (p != null && dePe[i] != null && (p.estacao() < dePe[i][0] || p.estacao() > dePe[i][1])) {
						continue;
					}
					if (p != null && Math.abs(p.lado()) < trechos.get(i).via().borda + Estrada.TALUDE
							&& (melhor == null || Math.abs(p.lado()) < Math.abs(melhor.lado()))) {
						melhor = p;
						melhorTrecho = trechos.get(i);
					}
				}
				if (melhor != null) {
					colunas[lz * 16 + lx] = new Estrada.Coluna(melhorTrecho, melhor.estacao(), melhor.lado(), r.greide().altura(melhorTrecho, melhor.estacao()));
				}
			}
		}
		return colunas;
	}

	/** A forma da dona vizinha (pelo vizinho da ficha, um bloco para cima ou para baixo como o cliente), ou −1 sem ela. */
	private static int formaDoVizinho(Map<Long, Posta> donas, Posta d, int vizinho) {
		int[] v = FichaDaDefensa.doVizinho(vizinho);
		if (v == null) {
			return -1;
		}
		Posta q = donas.get(chave(d.x() + v[0], d.z() + v[2]));
		return q != null && Math.abs(q.h() - (d.h() + v[1])) <= 1 ? q.conta().forma() : -1;
	}
}
