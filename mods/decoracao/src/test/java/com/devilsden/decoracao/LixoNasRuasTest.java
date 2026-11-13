package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PontosDeColeta;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * O lixo nas ruas (a 2ª leva da decoração, 15/10/2026), sem o jogo: só na CALÇADA (nunca na pista nem fora da rua), só nas ruas das cidades
 * (a rodovia fica limpa), o mesmo resultado duas vezes e de tudo um pouco.
 * <p>
 * A ATUALIZAÇÃO DE VARIAÇÃO (a frente 1L, 17/10/2026; o plano da variação §5.3 e §10): as COLUNAS dos montes de hoje idênticas (a digital
 * das posições, tirada no main antes da mudança) e só o tipo mudado (o preto de 42% para 26%); nas cidades do mundo de teste 11 (5 vilas e 2
 * metrópoles), com as lixeiras e as caçambas das Ruínas e os focos em volta delas: a COBERTURA das calçadas (o alvo 5 a 6%, o teto 6%;
 * nenhum lado de quarteirão acima de 10%), o PRETO (no máximo 30%), a COTA de cada célula de 8 blocos, o lixo na pista (no máximo 1%) e os
 * focos fora das entradas, das peças e dos montes.
 */
class LixoNasRuasTest {
	/** A digital das posições dos montes de hoje (o x e o z de cada um, na ordem dos chunks), tirada no main (509614a) antes da mudança. */
	static final long DIGITAL_DAS_COLUNAS = 0x3FC0B7DE6B481FB4L;
	static final int MONTES_DE_ANTES = 8142;

	private static Trecho reta(Via via) {
		return new Trecho(null, null, 7, new double[] {-200, 200}, new double[] {0.5, 0.5}, new double[] {0, 400}, via);
	}

	@Test
	void soNaCalcadaDasRuas() {
		Map<Mobilia, Integer> conta = new EnumMap<>(Mobilia.class);
		int total = 0;
		for (Via via : new Via[] {Via.RUA, Via.AVENIDA}) {
			Trecho t = reta(via);
			for (int cx = -160; cx < 160; cx += 16) {
				for (int cz : new int[] {-16, 0}) {
					List<LixoNasRuas.Lixo> lixo = LixoNasRuas.doChunk(List.of(t), cx, cz);
					assertEquals(lixo, LixoNasRuas.doChunk(List.of(t), cx, cz), "o mesmo resultado duas vezes");
					for (LixoNasRuas.Lixo l : lixo) {
						double lado = Math.abs(l.z() + 0.5 - 0.5);
						assertTrue(lado >= via.meiaPista && lado < via.borda, "fora da calçada: " + l + " a " + lado);
						assertEquals(Leito.Faixa.CALCADA, l.leito().faixa());
						assertTrue(l.x() >= cx && l.x() < cx + 16 && l.z() >= cz && l.z() < cz + 16, "fora do chunk: " + l);
						conta.merge(l.mobilia(), 1, Integer::sum);
						total++;
					}
				}
			}
		}
		assertTrue(total > 20, "lixo de menos: " + total);
		for (Mobilia m : new Mobilia[] {Mobilia.SACO_DE_LIXO, Mobilia.SACOS_DE_LIXO, Mobilia.LIXO_ESPALHADO, Mobilia.ENTULHO_SOLTO,
				Mobilia.CAIXA_DE_PAPELAO, Mobilia.SACOLA_RASGADA}) {
			assertTrue(conta.getOrDefault(m, 0) > 0, "sem " + m + ": " + conta);
		}
		System.out.println("[LixoNasRuasTest] " + total + " montes: " + conta);
	}

	@Test
	void aRodoviaFicaLimpa() {
		Trecho t = reta(Via.RODOVIA);
		for (int cx = -160; cx < 160; cx += 16) {
			assertTrue(LixoNasRuas.doChunk(List.of(t), cx, 0).isEmpty() && LixoNasRuas.doChunk(List.of(t), cx, -16).isEmpty());
		}
	}

	@Test
	void ondeARuaChegaNaRodoviaAPistaGanha() {
		// a rua em z = 0 e a rodovia em x = 0 (perpendicular): nenhum lixo onde a coluna é da rodovia
		Trecho rua = reta(Via.RUA);
		Trecho rodovia = new Trecho(null, null, 9, new double[] {0.5, 0.5}, new double[] {-200, 200}, new double[] {0, 400}, Via.RODOVIA);
		int achados = 0;
		for (int cx = -64; cx < 64; cx += 16) {
			for (int cz : new int[] {-16, 0}) {
				for (LixoNasRuas.Lixo l : LixoNasRuas.doChunk(List.of(rua, rodovia), cx, cz)) {
					assertTrue(Math.abs(l.x() + 0.5 - 0.5) >= Via.RODOVIA.borda || Math.abs(l.x()) >= Math.abs(l.z()),
							"lixo na rodovia: " + l);
					achados++;
				}
			}
		}
		assertTrue(achados > 0, "a rua perto da rodovia ficou sem lixo nenhum");
	}

	@Test
	void naMeiaLajeCadaMonteTemOSeuVolume() {
		// a 4ª leva (16/10/2026): na calçada de meia-laje o saco, os sacos, a caixa, o entulho e o pneu não viram mais a camada fina; os
		// miúdos novos (17/10/2026) viram a camada do lixo espalhado (o corte: os _NA_LAJE novos ficam reservados)
		for (Mobilia m : new Mobilia[] {Mobilia.SACO_DE_LIXO, Mobilia.SACOS_DE_LIXO, Mobilia.CAIXA_DE_PAPELAO, Mobilia.ENTULHO_SOLTO, Mobilia.PNEU_SOLTO,
				Mobilia.LIXO_ESPALHADO, Mobilia.PAPELADA, Mobilia.SACOLA_RASGADA, Mobilia.JORNAL_NO_CHAO, Mobilia.GARRAFA_PET, Mobilia.GARRAFAS_DE_VIDRO,
				Mobilia.LATAS_AMASSADAS, Mobilia.CACOS_DE_VIDRO}) {
			Mobilia l = LixoNasRuas.naLaje(m);
			assertTrue(l.naLaje() && l.passavel(), m + " -> " + l);
			boolean camada = m == Mobilia.LIXO_ESPALHADO || m == Mobilia.PAPELADA || m.miudo();
			assertEquals(camada, l == Mobilia.LIXO_NA_LAJE || l == Mobilia.PAPELADA_NA_LAJE, m + " -> " + l);
		}
	}

	// ======================================================================================== a atualização de variação (17/10/2026)
	static int chao(int x, int z) {
		return 64 + (int) Math.round(4 * Math.sin(x / 700.0) + 3 * Math.cos(z / 900.0) + 3 * Math.sin(x / 61.0 + 0.7) * Math.cos(z / 83.0));
	}

	private static Rodovias rodovias;
	private static List<Povoado> cidades;

	/** As 7 cidades do mundo de teste 11 (5 vilas e 2 metrópoles; a 3I, 05/11/2026, mede a rua nelas). */
	static synchronized List<Povoado> cidades() {
		mundo();
		return cidades;
	}

	/** O mundo de teste 11 no chão de ondas (o das sondas da decoração: a decoração não vê o relevo das Ruínas) e as 7 cidades. */
	static synchronized Rodovias mundo() {
		if (rodovias == null) {
			long sal = 11;
			Povoados p = new Povoados(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(sal, x, z));
			Ferrovias.Vulcoes vulcoes = (x0, z0, x1, z1) -> {
				List<double[]> c = new ArrayList<>();
				for (int cx = (int) Math.floor(x0 / Vulcoes.CELULA); cx <= (int) Math.floor(x1 / Vulcoes.CELULA); cx++) {
					for (int cz = (int) Math.floor(z0 / Vulcoes.CELULA); cz <= (int) Math.floor(z1 / Vulcoes.CELULA); cz++) {
						Vulcoes.Centro v = Vulcoes.centroDaCelula(sal, cx, cz);
						c.add(new double[] {v.x() + 0.5, v.z() + 0.5});
					}
				}
				return c;
			};
			rodovias = new Rodovias(p, LixoNasRuasTest::chao, vulcoes, (x, z) -> new double[] {25, 25, 25, 25}, false);
			cidades = new ArrayList<>();
			for (int cx = 20; cx < 30 && cidades.size() < 5; cx++) {
				for (int cz = 20; cz < 30 && cidades.size() < 5; cz++) {
					Povoado v = p.noDaCelula(cx, cz);
					if (v != null && v.tipo() == Povoados.Tipo.VILA) {
						cidades.add(v);
					}
				}
			}
			for (int cx = 6; cx < 12 && cidades.size() < 7; cx++) {
				for (int cz = 6; cz < 12 && cidades.size() < 7; cz++) {
					Povoado m = p.metropoleDaCelula(cx, cz);
					if (m != null) {
						cidades.add(m);
					}
				}
			}
		}
		return rodovias;
	}

	/**
	 * AS COLUNAS DOS MONTES DE HOJE: as mesmas do main (a digital das posições, o x e o z de cada um na ordem dos chunks das 7 cidades),
	 * tirada antes da mudança; só o tipo mudou (o canal 1).
	 */
	@Test
	void asColunasDosMontesSaoAsDeAntes() {
		Rodovias r = mundo();
		long h = 0x1A0;
		int n = 0;
		for (Povoado c : cidades) {
			int raio = c.raio() + 16;
			for (int x0 = Math.floorDiv(c.x() - raio, 16) * 16; x0 <= c.x() + raio; x0 += 16) {
				for (int z0 = Math.floorDiv(c.z() - raio, 16) * 16; z0 <= c.z() + raio; z0 += 16) {
					for (LixoNasRuas.Lixo l : LixoNasRuas.doChunk(r.trechosPerto(x0, z0, x0 + 15, z0 + 15), x0, z0)) {
						h = Povoados.mistura(h ^ ((long) l.x() << 32) ^ (l.z() & 0xFFFFFFFFL));
						n++;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d montes, a digital das colunas 0x%016XL (a de antes: 0x%016XL, %d montes)%n", n, h, DIGITAL_DAS_COLUNAS,
				MONTES_DE_ANTES);
		assertEquals(MONTES_DE_ANTES, n);
		assertEquals(DIGITAL_DAS_COLUNAS, h, "as colunas dos montes de hoje mudaram");
	}

	/** O PRETO (o saco, os sacos e o pneu) cai de 42% para 26% na divisão nova do canal 1; os miúdos novos entram. */
	@Test
	void oPretoCaiNoSorteioDoMonte() {
		Map<Mobilia, Integer> conta = new EnumMap<>(Mobilia.class);
		int n = 100_000;
		for (int i = 0; i < n; i++) {
			conta.merge(LixoNasRuas.sortear((i + 0.5) / n), 1, Integer::sum);
		}
		double preto = (conta.get(Mobilia.SACO_DE_LIXO) + conta.get(Mobilia.SACOS_DE_LIXO) + conta.get(Mobilia.PNEU_SOLTO)) / (double) n;
		System.out.printf(Locale.ROOT, "[medida] o sorteio do monte: o preto %.1f%% (antes 42%%); %s%n", 100 * preto, conta);
		assertEquals(0.26, preto, 0.005);
		for (Mobilia m : Mobilia.values()) {
			if (m.miudo()) {
				assertTrue(conta.getOrDefault(m, 0) > 0, "o miúdo " + m + " fora do sorteio");
			}
		}
	}

	/**
	 * A COBERTURA, o PRETO, a COTA e a PISTA, nas ruas das 7 cidades: as colunas de calçada de cada lado de cada trecho de rua, os montes de
	 * hoje, as lixeiras e as caçambas (o plano das Ruínas) e os focos (com a cota). O alvo e o teto do plano (§5.3): a calçada de 5 a 6% (teto
	 * 6%), nenhum lado acima de 10%, o preto até 30%; a pista até 0,5% (teto 1%); por célula de 8 estações, o lixo novo só onde cabe.
	 */
	@Test
	void aCoberturaEACotaFicamNoAlvo() {
		Rodovias r = mundo();
		long colunas = 0;
		long ocupadas = 0;
		long colunasDePista = 0;
		long naPista = 0;
		long pretos = 0;
		long lixos = 0;
		int focos = 0;
		int ladosAcima = 0;
		int ladosPeloNovo = 0;
		int lados = 0;
		Map<Mobilia, Integer> dosFocos = new EnumMap<>(Mobilia.class);
		double maiorLado = 0;
		for (Povoado c : cidades) {
			List<Trecho> ruas = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c).ruas() : r.planta(c).ruas();
			Map<Long, PontosDeColeta.Ponto> pontos = new HashMap<>();
			for (PontosDeColeta.Ponto p : PontosDeColeta.plano(r, c).pontos()) {
				pontos.put(LixoNasRuas.chave(p.x(), p.z()), p);
			}
			for (Trecho t : ruas) {
				if (!t.rua() || !LixoNasRuas.reta(t)) {
					continue;
				}
				Map<Long, Mobilia> lixo = new HashMap<>();
				List<LixoNasRuas.Lixo> novos = LixoNasRuas.focosDaRua(r, t);
				for (LixoNasRuas.Lixo l : novos) {
					assertFalse(lixo.containsKey(LixoNasRuas.chave(l.x(), l.z())), "dois miúdos na mesma coluna");
					lixo.put(LixoNasRuas.chave(l.x(), l.z()), l.mobilia());
					dosFocos.merge(l.mobilia(), 1, Integer::sum);
					focos++;
				}
				// as colunas de cada lado: a calçada e a pista, pela conta da Estrada (as vias do chunk de cada coluna)
				long[][] porLado = new long[2][3];
				// [0] as colunas de calçada, [1] com lixo (tudo), [2] com o de antes (os montes) e os pontos (o que nunca sai nem entra na cota)
				Map<Long, int[]> celulas = new HashMap<>();
				Set<Long> vistas = new HashSet<>();
				for (double s = 0.5; s < t.comprimento(); s += 1) {
					double[] p = Povoados.pontoNaEstacao(t, s);
					double[] d = Povoados.direcaoNaEstacao(t, s);
					for (int sinal = -1; sinal <= 1; sinal += 2) {
						for (double o = 0; o <= t.via().borda + 1; o += 0.5) {
							int x = (int) Math.floor(p[0] - d[1] * sinal * o);
							int z = (int) Math.floor(p[1] + d[0] * sinal * o);
							long k = LixoNasRuas.chave(x, z);
							if (!vistas.add(k)) {
								continue;
							}
							List<Trecho> vias = new ArrayList<>();
							for (Trecho q : r.trechosPerto(x & ~15, z & ~15, (x & ~15) + 15, (z & ~15) + 15)) {
								if (!q.ferrovia()) {
									vias.add(q);
								}
							}
							Leito l = Leito.em(vias, x, z);
							if (l == null || l.rua().semente() != t.semente()) {
								continue;
							}
							int lado = l.lado() >= 0 ? 0 : 1;
							boolean monte = l.faixa() == Leito.Faixa.CALCADA && LixoNasRuas.dado(x, z, 0) < LixoNasRuas.CHANCE;
							Mobilia m = monte ? LixoNasRuas.sortear(LixoNasRuas.dado(x, z, 1)) : lixo.get(k);
							boolean ponto = pontos.containsKey(k);
							if (l.faixa() == Leito.Faixa.CALCADA) {
								colunas++;
								porLado[lado][0]++;
								if (monte || ponto) {
									porLado[lado][2]++;
								}
								if (m != null || ponto) {
									ocupadas++;
									porLado[lado][1]++;
									lixos++;
									if (m == Mobilia.SACO_DE_LIXO || m == Mobilia.SACOS_DE_LIXO || m == Mobilia.PNEU_SOLTO) {
										pretos++;
									}
								}
							} else if (l.faixa() == Leito.Faixa.PISTA) {
								colunasDePista++;
								if (lixo.containsKey(k) || ponto) {
									naPista++;
								}
							}
							// a cota: o lixo NOVO só entra na célula que cabe (os montes de hoje contam e nunca saem)
							if (lixo.containsKey(k)) {
								int[] cel = celulas.computeIfAbsent(lado * 0x1_0000_0000L + (long) Math.floor(l.estacao() / LixoNasRuas.CELULA), q -> new int[2]);
								cel[0]++;
							}
						}
					}
				}
				for (int[] cel : celulas.values()) {
					assertTrue(cel[0] <= 2 * LixoNasRuas.LIXO_POR_CELULA, "a cota da célula estourada: " + cel[0] + " miúdos novos");
				}
				for (long[] lado : porLado) {
					if (lado[0] >= 20) {
						lados++;
						double f = (double) lado[1] / lado[0];
						maiorLado = Math.max(maiorLado, f);
						ladosAcima += f > LixoNasRuas.TETO_DO_LADO + 1e-9 ? 1 : 0;
						// o lixo novo nunca leva um lado acima do teto: acima dele, só o lado que os montes de hoje e os pontos já passavam
						ladosPeloNovo += f > LixoNasRuas.TETO_DO_LADO + 1e-9 && lado[1] > Math.max(lado[2], Math.floor(LixoNasRuas.TETO_DO_LADO * lado[0])) ? 1 : 0;
					}
				}
			}
		}
		double cobertura = (double) ocupadas / colunas;
		double daRua = (double) (ocupadas + naPista) / colunas;
		double preto = (double) pretos / lixos;
		double pista = (double) naPista / colunasDePista;
		System.out.printf(Locale.ROOT, "[medida] a calçada: %d de %d colunas com lixo (%.2f%%; antes ~4%%; o teto 6%%); com a sarjeta e a pista, %.2f%% das colunas"
				+ " de calçada (o alvo 5 a 6%%: o ERE §2.4 conta os quatro); o preto %.1f%% (o teto 30%%); %d lados de quarteirão, %d acima de 10%% (o maior"
				+ " %.1f%%); a pista %.3f%% (o alvo 0,5%%, o teto 1%%); %d miúdos novos: %s%n", ocupadas, colunas, 100 * cobertura, 100 * daRua, 100 * preto, lados,
				ladosAcima, 100 * maiorLado, 100 * pista, focos, dosFocos);
		assertTrue(cobertura <= 0.06, "a calçada acima do teto: " + cobertura);
		assertTrue(daRua >= 0.045 && daRua <= 0.06, "o lixo da rua fora do alvo: " + daRua);
		assertTrue(preto <= 0.30, "preto demais: " + preto);
		assertTrue(pista <= 0.01, "lixo demais na pista: " + pista);
		assertTrue(focos > 50, "focos de menos: " + focos);
		// os lados acima de 10% só pelos montes de hoje (que nunca saem) e pelos pontos: o lixo novo nunca passa o teto do lado
		System.out.printf(Locale.ROOT, "[medida] os lados acima de 10%%: %d, todos pelos montes de hoje e pelos pontos (%d pelo lixo novo)%n", ladosAcima,
				ladosPeloNovo);
		assertEquals(0, ladosPeloNovo, "o lixo novo levou um lado de quarteirão acima de 10%");
	}

	/** Os focos ficam fora das entradas dos lotes, longe das peças do mobiliário, nunca em cima de um monte nem de um ponto, nunca igual encostado. */
	@Test
	void osFocosRespeitamAsEntradasEOsVizinhos() {
		Rodovias r = mundo();
		int conferidos = 0;
		for (Povoado c : cidades.subList(0, 3)) {
			List<Trecho> ruas = r.planta(c).ruas();
			Set<Long> pontos = new HashSet<>();
			for (PontosDeColeta.Ponto p : PontosDeColeta.plano(r, c).pontos()) {
				pontos.add(LixoNasRuas.chave(p.x(), p.z()));
			}
			for (Trecho t : ruas) {
				if (!t.rua() || !LixoNasRuas.reta(t)) {
					continue;
				}
				Map<Long, Mobilia> novos = new HashMap<>();
				for (LixoNasRuas.Lixo l : LixoNasRuas.focosDaRua(r, t)) {
					novos.put(LixoNasRuas.chave(l.x(), l.z()), l.mobilia());
				}
				for (LixoNasRuas.Lixo l : LixoNasRuas.focosDaRua(r, t)) {
					assertFalse(pontos.contains(LixoNasRuas.chave(l.x(), l.z())), "o miúdo em cima da lixeira");
					assertFalse(LixoNasRuas.dado(l.x(), l.z(), 0) < LixoNasRuas.CHANCE && l.leito().faixa() == Leito.Faixa.CALCADA, "o miúdo em cima de um monte");
					for (int dx = -1; dx <= 1; dx++) {
						for (int dz = -1; dz <= 1; dz++) {
							if (dx != 0 || dz != 0) {
								assertTrue(novos.get(LixoNasRuas.chave(l.x() + dx, l.z() + dz)) != l.mobilia(), "dois iguais encostados: " + l);
							}
						}
					}
					conferidos++;
				}
			}
		}
		System.out.println("[medida] " + conferidos + " miúdos dos focos conferidos (as entradas, os montes, os pontos e os vizinhos)");
		assertTrue(conferidos > 10);
	}

	@Test
	void osCanaisDoLixoNaoSeRepetem() {
		Set<Integer> vistos = new HashSet<>();
		for (int c : LixoNasRuas.CANAIS) {
			assertTrue(vistos.add(c), "o canal " + c + " repetido");
			// os 20 a 39: a decoração parte 3, a 1F (reservados no plano-onda1)
			assertTrue(c >= 0 && c <= 39, "fora dos canais reservados (0 a 39): " + c);
		}
	}

	// ======================================================================== a decoração parte 3 (a frente 1F, 18/10/2026): os miúdos de verdade

	/** A variante de cada miúdo na rua pelos pesos (a conta pela posição): perto dos pesos; os jornais da porta só na porta (nunca no sorteio). */
	@Test
	void aVarianteDosMiudosPelosPesos() {
		for (Mobilia m : new Mobilia[] {Mobilia.GARRAFA_PET, Mobilia.LATINHA, Mobilia.JORNAL_NO_CHAO, Mobilia.JORNAL_ENROLADO, Mobilia.CARRINHO_DE_BEBE}) {
			int[] conta = new int[m.variantes()];
			int n = 0;
			for (int x = -150; x < 150; x++) {
				for (int z = -150; z < 150; z++) {
					conta[LixoNasRuas.variante(m, x, z)]++;
					n++;
				}
			}
			System.out.println("[LixoNasRuasTest] as variantes de " + m + ": " + java.util.Arrays.toString(conta));
			for (int v = 0; v < conta.length; v++) {
				// a 4D (13/11/2026): a lata de conserva (as variantes 6 a 9 da latinha) é só de dentro (a cozinha, o bar, a lanchonete): nunca na rua
				boolean deDentro = m == Mobilia.LATINHA && v >= 6;
				assertTrue(m == Mobilia.JORNAL_ENROLADO && v == LixoNasRuas.VARIANTE_DA_PORTA || deDentro ? conta[v] == 0 : conta[v] > 0.03 * n, m
						+ " a variante " + v + ": " + conta[v]);
			}
		}
		assertEquals(0, LixoNasRuas.variante(Mobilia.SACO_DE_LIXO, 3, 4), "o que não tem variante fica na 0");
	}

	/**
	 * Os MIÚDOS DE VERDADE nos montes de hoje (a resposta ao pedido do dono): a latinha, o jornal enrolado, as revistas e a pilha de jornais no
	 * sorteio do monte e nos focos, a PET e as latas na mesma conta de antes (a cota de hoje: nenhum monte novo, só o tipo).
	 */
	@Test
	void osMiudosDeVerdadeNosMontesENosFocos() {
		Map<Mobilia, Integer> monte = new EnumMap<>(Mobilia.class);
		Map<Mobilia, Integer> lixeira = new EnumMap<>(Mobilia.class);
		Map<Mobilia, Integer> cacamba = new EnumMap<>(Mobilia.class);
		int n = 100_000;
		for (int i = 0; i < n; i++) {
			double u = (i + 0.5) / n;
			monte.merge(LixoNasRuas.sortear(u), 1, Integer::sum);
			lixeira.merge(LixoNasRuas.doFocoDaLixeira(u), 1, Integer::sum);
			cacamba.merge(LixoNasRuas.doFocoDaCacamba(u), 1, Integer::sum);
		}
		System.out.println("[LixoNasRuasTest] o monte " + monte + "; a lixeira " + lixeira + "; a caçamba " + cacamba);
		for (Mobilia m : new Mobilia[] {Mobilia.LATINHA, Mobilia.JORNAL_ENROLADO, Mobilia.REVISTAS, Mobilia.PILHA_DE_JORNAIS}) {
			assertTrue(monte.getOrDefault(m, 0) > 0, m + " fora do monte");
		}
		assertEquals(0.04, monte.get(Mobilia.GARRAFA_PET) / (double) n, 0.001, "a PET fora da cota de hoje");
		assertEquals(0.035, (monte.get(Mobilia.LATINHA) + monte.get(Mobilia.LATAS_AMASSADAS)) / (double) n, 0.001, "as latas fora da cota de hoje");
		assertTrue(lixeira.getOrDefault(Mobilia.LATINHA, 0) > 0 && cacamba.getOrDefault(Mobilia.LATINHA, 0) > 0, "a latinha fora dos focos");
	}

	/**
	 * O CARRINHO DE BEBÊ (a resposta 5: nas ruas, bem menos que no aeroporto): só na calçada das ruas, nas 7 cidades do mundo de teste;
	 * a conta: as colunas de calçada (pelos montes de hoje: 4% delas) vezes a chance, por cidade, no máximo 0,1 (a meta, λ ≤ 0,1 por
	 * caminhada de 10 km; a fonte decoracao3_fora do medidor conta na caminhada).
	 */
	@Test
	void oCarrinhoDeBebeERaroENaCalcada() {
		Rodovias r = mundo();
		int carrinhos = 0;
		int montes = 0;
		for (Povoado c : cidades) {
			int raio = c.raio() + 16;
			for (int x0 = Math.floorDiv(c.x() - raio, 16) * 16; x0 <= c.x() + raio; x0 += 16) {
				for (int z0 = Math.floorDiv(c.z() - raio, 16) * 16; z0 <= c.z() + raio; z0 += 16) {
					List<Trecho> trechos = r.trechosPerto(x0, z0, x0 + 15, z0 + 15);
					montes += LixoNasRuas.doChunk(trechos, x0, z0).size();
					for (LixoNasRuas.Lixo l : LixoNasRuas.carrinhosDoChunk(trechos, x0, z0)) {
						assertEquals(Leito.Faixa.CALCADA, l.leito().faixa());
						assertTrue(l.leito().rua().rua() && l.mobilia() == Mobilia.CARRINHO_DE_BEBE);
						carrinhos++;
					}
				}
			}
		}
		double calcadas = montes / LixoNasRuas.CHANCE;
		double porCidade = calcadas * LixoNasRuas.CHANCE_DO_CARRINHO / cidades.size();
		System.out.printf(Locale.ROOT, "[medida] o carrinho de bebê: %d nas %d cidades (~%.0f colunas de calçada; o esperado %.2f, %.3f por cidade)%n", carrinhos,
				cidades.size(), calcadas, calcadas * LixoNasRuas.CHANCE_DO_CARRINHO, porCidade);
		assertTrue(porCidade <= 0.1, "o carrinho não é raríssimo: " + porCidade + " por cidade");
		assertTrue(carrinhos <= 4, "carrinhos demais: " + carrinhos);
	}

	/** OS JORNAIS NA PORTA: de 3 a 8% das casas e dos sobrados com a frente na calçada de uma rua, no meio da fachada, virados para a rua. */
	@Test
	void osJornaisNaPortaDasCasas() {
		Rodovias r = mundo();
		int casas = 0;
		int comJornal = 0;
		// a revisão da 1F (18/10/2026): quantos rolos (2, 3 ou 4) e o estado mudam de porta em porta (nada com cara de padrão)
		int[] rolos = new int[Mobilia.JORNAL_ENROLADO.variantes()];
		int gastos = 0;
		for (Povoado c : cidades) {
			List<com.devilsden.ruinas.cidade.Predio> predios = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c).predios() : r.planta(c).predios();
			Set<Long> chunks = new HashSet<>();
			for (com.devilsden.ruinas.cidade.Predio p : predios) {
				if (p.tipo() != com.devilsden.ruinas.cidade.Predio.Tipo.CASA && p.tipo() != com.devilsden.ruinas.cidade.Predio.Tipo.SOBRADO) {
					continue;
				}
				int[] f = LixoNasRuas.fachada(p);
				List<Trecho> vias = new ArrayList<>();
				for (Trecho t : r.trechosPerto(f[0] - 10, f[1] - 10, f[0] + 10, f[1] + 10)) {
					if (!t.ferrovia()) {
						vias.add(t);
					}
				}
				int[] lugar = LixoNasRuas.portaNaCalcada(vias, f);
				if (lugar == null) {
					continue;
				}
				casas++;
				chunks.add(LixoNasRuas.chave(lugar[0] & ~15, lugar[1] & ~15));
			}
			for (long k : chunks) {
				int x0 = (int) (k >> 32);
				int z0 = (int) k;
				for (LixoNasRuas.Lixo l : LixoNasRuas.jornaisNaPorta(r, r.trechosPerto(x0, z0, x0 + 15, z0 + 15), x0, z0)) {
					assertEquals(Mobilia.JORNAL_ENROLADO, l.mobilia());
					assertEquals(Leito.Faixa.CALCADA, l.leito().faixa());
					rolos[LixoNasRuas.varianteDaPorta(l.x(), l.z())]++;
					gastos += LixoNasRuas.estadoDaPorta(l.x(), l.z()) == Mobilia.Estado.GASTO ? 1 : 0;
					comJornal++;
				}
			}
		}
		double f = comJornal / (double) casas;
		System.out.printf(Locale.ROOT, "[medida] os jornais na porta: %d de %d casas com a frente na calçada (%.1f%%); as variantes %s, %d gastos%n", comJornal,
				casas, 100 * f, java.util.Arrays.toString(rolos), gastos);
		assertTrue(casas > 100 && f >= 0.03 && f <= 0.08, "os jornais na porta fora de 3 a 8% das casas: " + f);
		assertTrue(rolos[0] == 0 && rolos[4] == 0, "na porta, só as pilhas de 2, 3 e 4 rolos: " + java.util.Arrays.toString(rolos));
		for (int v = 1; v <= LixoNasRuas.VARIANTE_DA_PORTA; v++) {
			assertTrue(rolos[v] > 0 && rolos[v] <= 0.6 * comJornal, "a pilha de " + (v + 1) + " rolos fora da mistura: " + java.util.Arrays.toString(rolos));
		}
		assertTrue(gastos > 0 && gastos < comJornal, "os jornais na porta todos no mesmo estado: " + gastos + " de " + comJornal);
	}
}
