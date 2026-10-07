package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.CorredorDoTrilho;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.ObrasDoTrilho;
import com.devilsden.ruinas.estrada.PerfilDoTrilho;
import com.devilsden.ruinas.povoado.Estacoes;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Terminais;
import com.devilsden.ruinas.povoado.Terminais.Lado;
import com.devilsden.ruinas.povoado.Terminais.Reserva;
import com.devilsden.ruinas.povoado.Terminais.Terminal;

/**
 * O TERMINAL DE CARGA (M4A1b: Terminais, nível 1, e PlantaDoTerminal, nível 2) confere com os pedidos do dono ("Galpões junto
 * às ferrovias, como destino final da mercadoria"; "a cada 10 galpões de estoque, 2 trens e 2 maquinários"; D4: os galpões
 * na borda da metrópole, perto do trem) e com o contrato técnico: nenhum lote na coluna de um trilho nem na cidade, a fila
 * contínua com o cais no trilho, as ruas ligadas e com as alturas fixadas na planta, a proporção por lugar, a ordem dos chunks,
 * as pilhas e as docas nos lotes, a variedade, o pórtico contado, os desenhos sem peça solta, as reservas e os canais. Os
 * números medidos (impressos como [medida]) ficam em docs/arquitetura/10-a-ferrovia.md.
 *
 * Desde 07/10/2026 (a terraplenagem do terminal), os mundos têm o CHÃO DE RELEVO (MundoDaFerrovia.relevo, o RelevoDeMentira):
 * no chão ondulado de antes (±3) quase todo lote cabia no chão cru (4,67 galpões por terminal, 2 de 145 sem galpão), e no jogo a
 * mesma regra deu 1,0 e 12 de 19. O oChaoDeRelevoEDoJogo confere a calibração (o desvio dos aeroportos e a regra antiga).
 */
class PlantaDoTerminalTest {
	private static final long[] SAIS = {11, 22, 33, 44, 55};
	/** A área de cada mundo: CELULAS × CELULAS quadrados de metrópole (98 × 98 km). */
	private static final int CELULAS = 16;
	private static final List<MundoDaFerrovia> MUNDOS = new ArrayList<>();
	private static final List<List<PlantaDoTerminal>> PLANTAS = new ArrayList<>();

	@BeforeAll
	static void medir() {
		for (long sal : SAIS) {
			MundoDaFerrovia w = new MundoDaFerrovia(sal, MundoDaFerrovia::relevo);
			List<PlantaDoTerminal> plantas = new ArrayList<>();
			for (Povoado m : w.metropoles(CELULAS)) {
				PlantaDoTerminal p = w.terminal(m);
				if (p != null) {
					plantas.add(p);
				}
			}
			MUNDOS.add(w);
			PLANTAS.add(plantas);
		}
	}

	/** Os mundos de relevo ocupam bastante memória: soltos no fim, para as classes de teste seguintes (a mesma JVM). */
	@AfterAll
	static void soltar() {
		MUNDOS.clear();
		PLANTAS.clear();
	}

	private static List<PlantaDoTerminal> todas() {
		List<PlantaDoTerminal> saida = new ArrayList<>();
		PLANTAS.forEach(saida::addAll);
		return saida;
	}

	/** Os trilhos (todos: os do pátio, as linhas, os ramais) a até 'folga' do retângulo. */
	private static List<Trilho> trilhos(MundoDaFerrovia w, int[] r, double folga) {
		return w.ferrovias.trilhosPerto(r[0], r[1], r[2], r[3], folga);
	}

	// ------------------------------------------------------------------------------------ as medidas
	@Test
	void aMedidaDoTerminal() {
		int metropoles = 0;
		int comPatio = 0;
		int diagonais = 0;
		int terminais = 0;
		Map<Integer, Integer> porG = new TreeMap<>();
		Map<Integer, Integer> porCota = new TreeMap<>();
		int lados = 0;
		int filasCurtas = 0;
		int g = 0;
		int trens = 0;
		int maquinas = 0;
		int porticos = 0;
		int pilhas = 0;
		int conteineres = 0;
		int docas = 0;
		int lotes = 0;
		int testas = 0;
		int escritorios = 0;
		int vazios = 0;
		int semFrente = 0;
		int semFrenteComGalpao = 0;
		int cotas = 0;
		Map<PlantaDoTerminal.Fim, Integer> fins = new TreeMap<>();
		Map<PlantaDoTerminal.Fim, Integer> finsDosVazios = new TreeMap<>();
		// os terminais que ficaram abaixo da cota: pelo desnível (algum lado parou nele) ou pela reta (os lados cheios até o fim)
		Map<String, Integer> curtosPor = new TreeMap<>();
		// a distribuição da fração da cota que a fila alcançou (em décimos: 10 = a cota inteira)
		Map<Integer, Integer> fracao = new TreeMap<>();
		List<Integer> medidas = new ArrayList<>();
		for (int i = 0; i < MUNDOS.size(); i++) {
			MundoDaFerrovia w = MUNDOS.get(i);
			for (Povoado m : w.metropoles(CELULAS)) {
				metropoles++;
				Ferrovias.Patio pt = w.ferrovias.patio(m);
				if (pt != null) {
					comPatio++;
					diagonais += pt.rumo() & 1;
				}
			}
			for (PlantaDoTerminal p : PLANTAS.get(i)) {
				terminais++;
				porG.merge(p.galpoes(), 1, Integer::sum);
				porCota.merge(p.terminal().cota(), 1, Integer::sum);
				lados += p.terminal().lados().size();
				filasCurtas += p.galpoes() < p.terminal().cota() ? 1 : 0;
				vazios += p.galpoes() == 0 ? 1 : 0;
				semFrente += p.frente() ? 0 : 1;
				semFrenteComGalpao += !p.frente() && p.galpoes() > 0 ? 1 : 0;
				cotas += p.terminal().cota();
				fracao.merge(Math.min(10, 10 * p.galpoes() / p.terminal().cota()), 1, Integer::sum);
				medidas.add(p.medidasDoChao());
				boolean desnivel = false;
				boolean pontilhao = false;
				for (int k = 0; k < p.terminal().lados().size(); k++) {
					desnivel |= p.fim(k) == PlantaDoTerminal.Fim.DESNIVEL;
					pontilhao |= p.fim(k) == PlantaDoTerminal.Fim.PONTILHAO;
				}
				if (p.galpoes() < p.terminal().cota()) {
					curtosPor.merge(pontilhao ? "pontilhao" : desnivel ? "desnivel" : "reta", 1, Integer::sum);
				}
				for (int k = 0; k < p.terminal().lados().size(); k++) {
					fins.merge(p.fim(k), 1, Integer::sum);
					if (p.galpoes() == 0) {
						finsDosVazios.merge(p.fim(k), 1, Integer::sum);
						// o terminal sem galpão só por um limite de verdade: o desnível ou o pontilhão do pátio (o fim da reta sempre
						// cabe um lote)
						assertTrue(p.fim(k) == PlantaDoTerminal.Fim.DESNIVEL || p.fim(k) == PlantaDoTerminal.Fim.PONTILHAO,
								"terminal sem galpão parado por " + p.fim(k));
					}
				}
				g += p.galpoes();
				trens += p.trens();
				maquinas += p.maquinas();
				porticos += p.portico() != null ? 1 : 0;
				pilhas += p.pilhas().size();
				for (PlantaDoTerminal.Pilha pi : p.pilhas()) {
					conteineres += pi.cores().length;
				}
				docas += p.docas().size();
				for (Predio pr : p.predios()) {
					lotes++;
					testas += pr.tipo() == Tipo.ESTACIONAMENTO || pr.tipo() == Tipo.SOBRADO ? 1 : 0;
					escritorios += pr.tipo() == Tipo.SOBRADO ? 1 : 0;
				}
			}
		}
		double area = SAIS.length * Math.pow(CELULAS * Povoados.CELULA_METROPOLE / 1000.0, 2);
		System.out.printf(Locale.ROOT, "[medida] %d metrópoles, %d com pátio (%d diagonais, %.1f%%), %d com terminal (%.1f%% das com pátio); %.2f lados "
				+ "por terminal; cotas %s; galpões por terminal %s; %d filas pararam antes da cota (o chão ou o fim da reta)%n", metropoles, comPatio,
				diagonais, 100.0 * diagonais / comPatio, terminais, 100.0 * terminais / comPatio, (double) lados / terminais, porCota, porG, filasCurtas);
		System.out.printf(Locale.ROOT, "[medida] %d galpões (%.2f por 100 km², %.2f por terminal), %d trens (%.3f por galpão), %d maquinários (%.3f por "
				+ "galpão), %d pórticos; %d lotes, %d de testa (%d escritórios); %d docas, %d pilhas com %d contêineres%n", g, 100 * g / area,
				(double) g / terminais, trens, (double) trens / g, maquinas, (double) maquinas / g, porticos, lotes, testas, escritorios, docas, pilhas,
				conteineres);
		Collections.sort(medidas);
		System.out.printf(Locale.ROOT, "[medida] a terraplenagem: %d terminais sem galpão (%.1f%%), %.2f galpões por terminal contra a cota de %.2f (%.0f%%); "
				+ "a fração da cota alcançada (décimos) %s; abaixo da cota %s; os fins das filas %s (nos sem galpão %s); medidas do chão cru por terminal: "
				+ "mediana %d, maior %d; %d terminais sem a frente (o recuo), %d deles com galpão%n", vazios, 100.0 * vazios / terminais, (double) g / terminais, (double) cotas / terminais, 100.0 * g / cotas, fracao,
				curtosPor, fins, finsDosVazios, medidas.get(medidas.size() / 2), medidas.get(medidas.size() - 1), semFrente, semFrenteComGalpao);
		assertTrue(terminais > 50, "só " + terminais + " terminais");
		assertTrue(g > 200, "só " + g + " galpões");
		// a terraplenagem: o terminal sem galpão é raro (só no desnível de verdade), e a fila chega perto da cota
		assertTrue(vazios <= 0.08 * terminais, vazios + " de " + terminais + " terminais sem galpão");
		assertTrue(g >= 0.85 * cotas, "só " + g + " galpões para a cota de " + cotas);
	}

	/**
	 * O CHÃO DE RELEVO É O DO JOGO (a calibração, 07/10/2026; a contagem do jogo é a referência):
	 * - o desvio do chão cru até H em 400 cercas do tamanho das dos aeroportos (1.100 × 407, H a mediana numa grade de 64, o
	 *   desvio numa de 32, como o /dd aeroporto contar): os dois aeroportos do jogo (média 3,8 e 10,7; p90 8 e 23) ficam entre o
	 *   décimo e o nonagésimo percentil daqui;
	 * - a REGRA ANTIGA (Regra.CHAO_CRU: o chão cru a ±4 do piso) nos mesmos mundos deixa a maioria dos terminais sem galpão, como no
	 *   jogo (12 de 19; 1,0 galpão por terminal); a terraplenagem, quase nenhum.
	 * Falha se o chão ficar suave como o ondulado de antes (lá, a regra antiga deixava 2 de 145 sem galpão).
	 */
	@Test
	void oChaoDeRelevoEDoJogo() {
		Random r = new Random(1);
		List<Double> medias = new ArrayList<>();
		List<Integer> p90s = new ArrayList<>();
		List<Integer> maiores = new ArrayList<>();
		for (int n = 0; n < 400; n++) {
			int x0 = r.nextInt(CELULAS * Povoados.CELULA_METROPOLE);
			int z0 = r.nextInt(CELULAS * Povoados.CELULA_METROPOLE);
			int w = n % 2 == 0 ? 1100 : 407;
			int d = n % 2 == 0 ? 407 : 1100;
			List<Integer> chao = new ArrayList<>();
			for (int x = x0; x <= x0 + w; x += 64) {
				for (int z = z0; z <= z0 + d; z += 64) {
					chao.add(MundoDaFerrovia.relevo(x, z));
				}
			}
			Collections.sort(chao);
			int h = chao.get(chao.size() / 2);
			List<Integer> desvios = new ArrayList<>();
			for (int x = x0; x <= x0 + w; x += 32) {
				for (int z = z0; z <= z0 + d; z += 32) {
					desvios.add(Math.abs(MundoDaFerrovia.relevo(x, z) - h));
				}
			}
			Collections.sort(desvios);
			medias.add(desvios.stream().mapToInt(Integer::intValue).average().orElse(0));
			p90s.add(desvios.get(desvios.size() * 9 / 10));
			maiores.add(desvios.get(desvios.size() - 1));
		}
		Collections.sort(medias);
		Collections.sort(p90s);
		Collections.sort(maiores);
		System.out.printf(Locale.ROOT, "[medida] o chão de relevo, 400 cercas de aeroporto: a média do desvio p10 %.1f, p25 %.1f, p50 %.1f, p75 %.1f, p90 %.1f; "
				+ "o p90 %d, %d, %d, %d, %d; o maior %d, %d, %d, %d, %d (no jogo: médias 3,8 e 10,7, p90 8 e 23, maiores 17 e 67)%n", medias.get(40),
				medias.get(100), medias.get(200), medias.get(300), medias.get(360), p90s.get(40), p90s.get(100), p90s.get(200), p90s.get(300), p90s.get(360),
				maiores.get(40), maiores.get(100), maiores.get(200), maiores.get(300), maiores.get(360));
		for (double jogo : new double[] {3.8, 10.7}) {
			assertTrue(jogo >= medias.get(40) && jogo <= medias.get(360), "a média do desvio do jogo (" + jogo + ") fora do chão de relevo");
		}
		for (int jogo : new int[] {8, 23}) {
			assertTrue(jogo >= p90s.get(40) && jogo <= p90s.get(360), "o p90 do desvio do jogo (" + jogo + ") fora do chão de relevo");
		}
		// a regra antiga nos mesmos mundos (uma instância nova de cada: o greide guarda as alturas fixadas)
		int terminais = 0;
		int vaziosAntes = 0;
		int vaziosAgora = 0;
		int gAntes = 0;
		int gAgora = 0;
		for (int i = 0; i < SAIS.length; i++) {
			MundoDaFerrovia w = new MundoDaFerrovia(SAIS[i], MundoDaFerrovia::relevo);
			for (PlantaDoTerminal agora : PLANTAS.get(i)) {
				PlantaDoTerminal antes = w.terminal(agora.terminal().metropole(), PlantaDoTerminal.Regra.CHAO_CRU);
				terminais++;
				vaziosAntes += antes.galpoes() == 0 ? 1 : 0;
				vaziosAgora += agora.galpoes() == 0 ? 1 : 0;
				gAntes += antes.galpoes();
				gAgora += agora.galpoes();
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a regra antiga (o chão cru a ±4) no chão de relevo: %d de %d terminais sem galpão (%.0f%%), %.2f galpões por "
				+ "terminal (no jogo, 12 de 19 e 1,0); com a terraplenagem: %d sem galpão (%.1f%%), %.2f por terminal%n", vaziosAntes, terminais,
				100.0 * vaziosAntes / terminais, (double) gAntes / terminais, vaziosAgora, 100.0 * vaziosAgora / terminais, (double) gAgora / terminais);
		assertTrue(vaziosAntes >= 0.45 * terminais, "a regra antiga deixou só " + vaziosAntes + " de " + terminais + " sem galpão: o chão ficou suave");
		assertTrue((double) gAntes / terminais <= 2, "a regra antiga deu " + gAntes + " galpões: o chão ficou suave");
		assertTrue(vaziosAgora * 5 < vaziosAntes, "a terraplenagem não tirou os terminais vazios");
	}

	// --------------------------------------------------------------------------- os lotes e os trilhos
	@Test
	void nenhumLoteNumTrilhoNemNaCidade() {
		int colunas = 0;
		for (int i = 0; i < MUNDOS.size(); i++) {
			MundoDaFerrovia w = MUNDOS.get(i);
			for (PlantaDoTerminal p : PLANTAS.get(i)) {
				Povoado m = p.terminal().metropole();
				for (Predio pr : p.predios()) {
					int[] r = {pr.x0(), pr.z0(), pr.x1(), pr.z1()};
					// fora da cidade: o canto mais perto do centro a raio + 16 ou mais (o chão aplainado vai até lá)
					double dx = Math.max(0, Math.max(r[0] - m.x(), m.x() - r[2]));
					double dz = Math.max(0, Math.max(r[1] - m.z(), m.z() - r[3]));
					assertTrue(Math.hypot(dx, dz) >= m.raio() + 16, "lote dentro da cidade: " + pr);
					// o contorno do lote basta (o eixo que entra no lote cruza o contorno) e o meio, pelos pontos perto de cada trilho
					for (Trilho t : trilhos(w, r, 4)) {
						int[] ind = Povoados.indicesPerto(t.trecho(), r[0], r[1], r[2] + 1, r[3] + 1, 8);
						if (ind == null) {
							continue;
						}
						for (int x = r[0]; x <= r[2]; x++) {
							for (int z = r[1]; z <= r[3]; z++) {
								boolean contorno = x == r[0] || x == r[2] || z == r[1] || z == r[3] || x == (r[0] + r[2]) / 2 && z == (r[1] + r[3]) / 2;
								if (!contorno) {
									continue;
								}
								colunas++;
								Povoados.Posicao pos = Povoados.posicao(t.trecho(), x + 0.5, z + 0.5, ind[0], ind[1]);
								assertTrue(Math.abs(pos.lado()) >= 1.5 - 1e-9, "lote na coroa do trilho " + t.papel() + " em " + x + "," + z + ": " + pr);
								if (t.papel() != Papel.PATIO) {
									assertTrue(Math.abs(pos.lado()) >= Ferrovias.MEIA_LARGURA + 4, "linha ou ramal em cima do terminal em " + x + "," + z);
								}
							}
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d colunas de lote conferidas contra os trilhos perto%n", colunas);
	}

	@Test
	void aFilaEContinuaComOCaisNoTrilho() {
		int filas = 0;
		for (PlantaDoTerminal p : todas()) {
			Terminal t = p.terminal();
			for (int i = 0; i < t.lados().size(); i++) {
				Lado l = t.lados().get(i);
				List<Predio> fila = p.fila(i);
				if (fila.isEmpty()) {
					continue;
				}
				filas++;
				// a fila começa no início do lado (TESTA_DE com a frente; sem ela, onde o cais sai do pontilhão do pátio)
				int esperado = p.inicio(i);
				assertTrue(esperado == Terminais.TESTA_DE || !p.frente(), "a fila recuou num terminal com a frente");
				for (Predio pr : fila) {
					int[] a = t.local(pr.x0(), pr.z0());
					int[] b = t.local(pr.x1(), pr.z1());
					int s0 = Math.min(a[0], b[0]);
					int s1 = Math.max(a[0], b[0]);
					int t0 = Math.min(a[1], b[1]);
					int t1 = Math.max(a[1], b[1]);
					assertEquals(esperado, s0, "a fila tem um vão antes de " + pr);
					esperado = s1 + 1;
					assertTrue(s1 <= l.sFim(), "lote depois do fim da reta da via de carga: " + pr);
					// o fundo no cais (a 2 colunas do eixo da via de carga) e a frente a 6 do eixo da rua de carga
					int cais = l.t(l.tCais());
					int fundo = l.t(l.tCais() + l.fundura() - 1);
					assertEquals(Math.min(cais, fundo), t0, "o lote fora da faixa da fila: " + pr);
					assertEquals(Math.max(cais, fundo), t1, "o lote fora da faixa da fila: " + pr);
					assertEquals(t.altura(), pr.piso(), "o piso do lote fora de H");
					assertEquals(PlantaDoTerminal.frente(t.rumoDoLado(l.sigma())), pr.frente(), "a frente do lote não olha para a rua de carga");
					assertTrue(pr.tipo() == Tipo.ARMAZEM || pr.tipo() == Tipo.PATIO_DE_CARGA || pr.tipo() == Tipo.PORTICO);
				}
				// o cais fica a 2 colunas (1,5 da borda) do eixo da via de carga, que corre reta ao lado da fila
				Trilho carga = l.carga();
				assertNotNull(carga);
				Predio primeiro = fila.get(0);
				int[] c = t.bloco(Math.max(0, t.local(primeiro.x0(), primeiro.z0())[0]), l.t(l.tCais()));
				Povoados.Posicao pos = Povoados.posicao(carga.trecho(), c[0] + 0.5, c[1] + 0.5);
				assertEquals(Terminais.CAIS, Math.abs(pos.lado()), 1e-6, "o cais longe da via de carga");
			}
		}
		assertTrue(filas > 50, "só " + filas + " filas");
		// nenhum lote do terminal sobrepõe outro (a testa, o escritório, as filas)
		for (PlantaDoTerminal p : todas()) {
			List<Predio> ps = p.predios();
			for (int a = 0; a < ps.size(); a++) {
				for (int b = a + 1; b < ps.size(); b++) {
					Predio pa = ps.get(a);
					Predio pb = ps.get(b);
					boolean sobrepoe = pa.x0() <= pb.x1() && pb.x0() <= pa.x1() && pa.z0() <= pb.z1() && pb.z0() <= pa.z1();
					assertTrue(!sobrepoe, "lotes sobrepostos: " + pa + " e " + pb);
				}
			}
		}
	}

	// ------------------------------------------------------------------------------------- as ruas
	@Test
	void asRuasLigamEAsAlturasFicamNaPlanta() {
		int ruas = 0;
		for (int i = 0; i < MUNDOS.size(); i++) {
			MundoDaFerrovia w = MUNDOS.get(i);
			for (PlantaDoTerminal p : PLANTAS.get(i)) {
				Terminal t = p.terminal();
				if (p.ruas().isEmpty()) {
					continue;
				}
				// sem a frente (o recuo: a frente no pontilhão do pátio ou longe demais do chão da cidade), nem J nem a rua J→K
				if (p.frente()) {
					assertNotNull(p.noJ());
					int[] j = t.bloco(Terminais.RUA_DA_TESTA, 0);
					assertEquals(j[0], p.noJ().x());
					assertEquals(j[1], p.noJ().z());
				} else {
					assertEquals(null, p.noJ(), "J sem a frente");
				}
				for (Trecho r : p.ruas()) {
					ruas++;
					assertTrue(r.rua(), "a rua de carga não é rua");
					// os nós fixados em H − 1: o asfalto no topo do lastro
					for (double s = 0; s <= r.comprimento(); s += 4) {
						assertEquals(t.altura() - 1, w.greide.altura(r, s), 1e-9, "a rua fora de H − 1");
					}
				}
				// J→K, K→L por lado (sem a frente, só K→L, com K a 6 antes do primeiro lote): a rua de carga vai até depois do último lote
				if (p.frente()) {
					for (int k = 0; k < p.ruas().size(); k += 2) {
						Trecho jk = p.ruas().get(k);
						Trecho kl = p.ruas().get(k + 1);
						assertEquals(p.noJ(), jk.a());
						assertEquals(jk.b(), kl.a(), "a rua de carga não sai de K");
					}
				} else {
					int k = 0;
					for (int lado = 0; lado < t.lados().size(); lado++) {
						if (p.fila(lado).isEmpty()) {
							continue;
						}
						int[] noK = t.local(p.ruas().get(k).a().x(), p.ruas().get(k).a().z());
						assertEquals(p.inicio(lado) - (Terminais.TESTA_DE - Terminais.RUA_DA_TESTA), noK[0], "o K do recuo fora do lugar");
						k++;
					}
					assertEquals(k, p.ruas().size(), "rua a mais no terminal sem a frente");
				}
			}
		}
		assertTrue(ruas > 50, "só " + ruas + " ruas");
		// a altura pedida ANTES da planta não vaza para a rua (critica 3.2): num greide novo, pedir a altura dos nós das ruas (o
		// Greide guarda o valor cru, a mediana do chão); depois da planta, a rua tem de estar em H − 1, e não no valor cru. Sem o
		// fixarAltura por cima do guardado (um putIfAbsent, ou a rua entregue antes de fixar), a rua ficaria no cru e isto falha
		MundoDaFerrovia w = new MundoDaFerrovia(SAIS[0], MundoDaFerrovia::relevo);
		int conferidas = 0;
		int nos = 0;
		int crusDiferentes = 0;
		for (PlantaDoTerminal p : PLANTAS.get(0)) {
			double h = p.terminal().altura() - 1;
			for (Trecho r : p.ruas()) {
				for (Povoado no : List.of(r.a(), r.b())) {
					nos++;
					crusDiferentes += Math.abs(w.greide.alturaDoNo(no) - h) > 1e-9 ? 1 : 0;
				}
			}
		}
		for (PlantaDoTerminal antes : PLANTAS.get(0)) {
			PlantaDoTerminal depois = w.terminal(antes.terminal().metropole());
			assertEquals(antes.ruas().size(), depois.ruas().size());
			double h = depois.terminal().altura() - 1;
			for (Trecho r : depois.ruas()) {
				for (double s = 0; s <= r.comprimento(); s += 8) {
					assertEquals(h, w.greide.altura(r, s), 1e-9, "a altura pedida antes da planta vazou para a rua do terminal");
					conferidas++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d ruas do terminal; pedindo a altura dos %d nós antes da planta, %d deles com o chão cru fora de "
				+ "H − 1; %d alturas da rua conferidas em H − 1 depois dela%n", ruas, nos, crusDiferentes, conferidas);
		assertTrue(crusDiferentes > 0, "o chão cru é H − 1 em todos os nós: a conferência não pegaria o vazamento");
	}

	/**
	 * A FRENTE (a testa, J e a rua J→K) só existe onde a rua da cidade (E→J) chega: a subida de E (a ponta da avenida da cruz, na
	 * planta da metrópole) a J cabe (1 em 3 nos 24 blocos). Sem ela, o terminal fica sem a frente (o recuo), e não sobra uma rua
	 * J→K de frente para o barranco. Confere nos terminais do primeiro mundo, com uma planta da metrópole nova (a mesma conta).
	 */
	@Test
	void aFrenteSoExisteComARuaDaCidade() {
		MundoDaFerrovia w = MUNDOS.get(0);
		int comFrente = 0;
		int semFrenteSemRua = 0;
		int semFrenteComRua = 0;
		for (PlantaDoTerminal p : PLANTAS.get(0)) {
			Povoado m = p.terminal().metropole();
			int r = m.raio() + 32;
			PlantaDaMetropole cidade = PlantaDaMetropole.de(m, w.povoados, w.greide, w.povoados.trechosPerto(m.x() - r, m.z() - r, m.x() + r, m.z() + r, 0),
					MundoDaFerrovia.PESOS);
			int[] e = p.terminal().pontaDaCruz();
			Povoado noE = cidade.esquina(e[0], e[1]);
			boolean cabe = noE != null && Math.abs(w.greide.alturaDoNo(noE) - (p.terminal().altura() - 1)) <= (Ferrovias.PORTA + Terminais.RUA_DA_TESTA)
					* Greide.INCLINACAO_MAXIMA;
			if (p.frente()) {
				comFrente++;
				assertTrue(cabe, "a frente sem a rua da cidade em " + m.x() + "," + m.z());
				assertNotNull(p.noJ());
			} else {
				assertEquals(null, p.noJ(), "J sem a frente");
				semFrenteSemRua += cabe ? 0 : 1;
				semFrenteComRua += cabe ? 1 : 0;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a frente e a rua da cidade (E→J), no primeiro mundo: %d terminais com a frente (todos com a rua); sem a frente, %d "
				+ "sem a rua (o barranco) e %d com a subida cabendo (o pontilhão do pátio ou o chão longe da cidade)%n", comFrente, semFrenteSemRua, semFrenteComRua);
		assertTrue(comFrente > 0 && semFrenteSemRua > 0, "a conferência não pega nada");
	}

	// ------------------------------------------------------------------------------- a proporção do dono
	@Test
	void aProporcaoDoDono() {
		// a regra pura, em 200.000 lugares de mentira (G de 0 a 12): a esperança é 0,2 por galpão, e nenhum lugar erra por 1
		SplittableRandom r = new SplittableRandom(7);
		long somaG = 0;
		long somaN = 0;
		for (int k = 0; k < 200_000; k++) {
			int g = r.nextInt(13);
			int n = PlantaDoTerminal.quantos(g, r.nextDouble());
			assertTrue(Math.abs(n - PlantaDoTerminal.POR_GALPAO * g) < 1, "o lugar errou por 1 ou mais");
			somaG += g;
			somaN += n;
		}
		double puro = (double) somaN / somaG;
		assertEquals(0.2, puro, 0.003, "a regra pura não dá 0,2 por galpão");
		// os terminais dos mundos: em cada lugar, o erro é menor que 1; no total, perto de 0,2
		int g = 0;
		int trens = 0;
		int maquinas = 0;
		for (PlantaDoTerminal p : todas()) {
			assertTrue(Math.abs(p.trens() - PlantaDoTerminal.POR_GALPAO * p.galpoes()) < 1, "trens fora da regra num lugar");
			assertTrue(Math.abs(p.maquinas() - PlantaDoTerminal.POR_GALPAO * p.galpoes()) < 1, "maquinários fora da regra num lugar");
			g += p.galpoes();
			trens += p.trens();
			maquinas += p.maquinas();
		}
		System.out.printf(Locale.ROOT, "[medida] a regra pura: %.4f por galpão em 200.000 lugares; nos mundos: %d galpões, %.3f trem e %.3f maquinário por "
				+ "galpão%n", puro, g, (double) trens / g, (double) maquinas / g);
		assertEquals(0.2, (double) trens / g, 0.05, "trens por galpão nos mundos");
		assertEquals(0.2, (double) maquinas / g, 0.05, "maquinários por galpão nos mundos");
	}

	@Test
	void oPorticoEUmMaquinario() {
		int porticos = 0;
		for (PlantaDoTerminal p : todas()) {
			if (p.portico() != null) {
				porticos++;
				assertTrue(p.maquinas() >= 1, "pórtico sem maquinário");
				assertEquals(p.maquinas() - 1, p.maquinasSoltas());
				assertEquals(Tipo.PORTICO, p.portico().tipo());
				assertTrue(p.predios().contains(p.portico()));
			} else {
				assertEquals(p.maquinas(), p.maquinasSoltas());
			}
			int g = 0;
			for (Predio pr : p.predios()) {
				g += pr.tipo() == Tipo.ARMAZEM ? 1 : 0;
			}
			assertEquals(g, p.galpoes(), "G não é o número de armazéns");
		}
		assertTrue(porticos > 0, "nenhum pórtico");
	}

	// --------------------------------------------------------------------------------- a ordem dos chunks
	@Test
	void aOrdemNaoImporta() {
		List<Povoado> metropoles = new ArrayList<>();
		for (PlantaDoTerminal p : PLANTAS.get(1)) {
			metropoles.add(p.terminal().metropole());
		}
		Collections.shuffle(metropoles, new Random(3));
		MundoDaFerrovia w = new MundoDaFerrovia(SAIS[1], MundoDaFerrovia::relevo);
		// uma instância nova, em outra ordem, depois de pedir os trilhos de umas regiões soltas
		Random r = new Random(5);
		for (int k = 0; k < 40; k++) {
			int x = r.nextInt(CELULAS * Povoados.CELULA_METROPOLE);
			int z = r.nextInt(CELULAS * Povoados.CELULA_METROPOLE);
			w.ferrovias.trilhosPerto(x, z, x + 15, z + 15, 21.5);
			w.ferrovias.reservasPerto(x, z, x + 15, z + 15, 8);
		}
		Map<Long, PlantaDoTerminal> novas = new TreeMap<>();
		for (Povoado m : metropoles) {
			novas.put(m.semente(), w.terminal(m));
		}
		for (PlantaDoTerminal a : PLANTAS.get(1)) {
			PlantaDoTerminal b = novas.get(a.terminal().metropole().semente());
			assertEquals(a.predios(), b.predios(), "os lotes mudaram com a ordem");
			assertEquals(a.galpoes(), b.galpoes());
			assertEquals(a.trens(), b.trens());
			assertEquals(a.maquinas(), b.maquinas());
			assertEquals(a.ruas().size(), b.ruas().size());
			for (int k = 0; k < a.ruas().size(); k++) {
				assertEquals(a.ruas().get(k).semente(), b.ruas().get(k).semente());
			}
			assertEquals(a.terminal().reservas(), b.terminal().reservas());
			assertEquals(a.pilhas().size(), b.pilhas().size());
		}
	}

	// ----------------------------------------------------------------- as pilhas, as docas, os corredores
	@Test
	void asPilhasAsDocasEOsCorredoresFicamNosLotes() {
		int pilhas = 0;
		int caidos = 0;
		int abertas = 0;
		int conteineres = 0;
		for (PlantaDoTerminal p : todas()) {
			for (PlantaDoTerminal.Pilha pi : p.pilhas()) {
				pilhas++;
				caidos += pi.caido() ? 1 : 0;
				conteineres += pi.cores().length;
				for (boolean b : pi.abertas()) {
					abertas += b ? 1 : 0;
				}
				Predio lote = pi.lote();
				assertTrue(lote.tipo() == Tipo.PATIO_DE_CARGA || lote.tipo() == Tipo.PORTICO);
				assertTrue(lote.contem(pi.x0(), pi.z0()) && lote.contem(pi.x1(), pi.z1()), "a pilha sai do lote");
				assertEquals(lote.piso() + 1, pi.base());
				int comprimento = pi.emX() ? pi.x1() - pi.x0() + 1 : pi.z1() - pi.z0() + 1;
				int largura = pi.emX() ? pi.z1() - pi.z0() + 1 : pi.x1() - pi.x0() + 1;
				assertTrue((comprimento == 6 || comprimento == 12) && largura == 2, "contêiner de " + comprimento + " por " + largura);
				assertTrue(pi.cores().length >= 1 && pi.cores().length <= 4);
				// a ponta da porta fica numa ponta do comprimento
				boolean portaEmX = (pi.portas() & 1) == 1;
				assertEquals(pi.emX(), portaEmX, "a porta não fica na ponta do contêiner");
			}
			List<PlantaDoTerminal.Pilha> ps = p.pilhas();
			for (int a = 0; a < ps.size(); a++) {
				for (int b = a + 1; b < ps.size(); b++) {
					PlantaDoTerminal.Pilha pa = ps.get(a);
					PlantaDoTerminal.Pilha pb = ps.get(b);
					assertTrue(pa.x1() < pb.x0() || pb.x1() < pa.x0() || pa.z1() < pb.z0() || pb.z1() < pa.z0(), "pilhas sobrepostas");
				}
			}
			for (PlantaDoTerminal.Doca d : p.docas()) {
				assertEquals(Tipo.ARMAZEM, d.armazem().tipo());
				assertTrue(d.armazem().contem(d.deque()[0], d.deque()[1]) && d.armazem().contem(d.deque()[2], d.deque()[3]), "o deque sai do lote");
				assertEquals(d.armazem().piso() + 1.5, d.topoDoDeque(), 1e-9);
				// o deque encosta na via de carga: a coluna mais de fora a 2 do eixo dela (o cais)
				Lado l = p.terminal().lados().stream().filter(x -> x.sigma() == d.sigma()).findFirst().orElseThrow();
				double menor = Double.MAX_VALUE;
				for (int x = d.deque()[0]; x <= d.deque()[2]; x++) {
					for (int z = d.deque()[1]; z <= d.deque()[3]; z++) {
						menor = Math.min(menor, Math.abs(Povoados.posicao(l.carga().trecho(), x + 0.5, z + 0.5).lado()));
					}
				}
				assertEquals(Terminais.CAIS, menor, 1e-6, "o deque longe do trilho");
			}
			for (PlantaDoTerminal.Corredor c : p.corredores()) {
				assertTrue(c.lote().contem(c.x0(), c.z0()) && c.lote().contem(c.x1(), c.z1()), "o corredor sai do lote");
				for (PlantaDoTerminal.Pilha pi : p.pilhas()) {
					if (!pi.caido()) {
						assertTrue(pi.x1() < c.x0() || c.x1() < pi.x0() || pi.z1() < c.z0() || c.z1() < pi.z0(), "pilha no corredor");
					}
				}
			}
			for (PlantaDoTerminal.ViaLivre v : p.vias()) {
				assertTrue(v.s0() < v.s1() && v.s1() <= v.trilho().trecho().comprimento(), "via livre sem reta");
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d pilhas (%d contêineres, %.0f%% com a porta aberta), %d caídos%n", pilhas, conteineres,
				100.0 * abertas / Math.max(1, conteineres), caidos);
		assertTrue(pilhas > 20, "só " + pilhas + " pilhas");
	}

	// ----------------------------------------------------------------------------------- a variedade
	@Test
	void aFilaNaoTemCaraDePadrao() {
		int filas = 0;
		int comecaArmazem = 0;
		int doisArmazens = 0;
		int acabaEmPatio = 0;
		int tijolo = 0;
		int armazens = 0;
		Set<Integer> comprimentos = new HashSet<>();
		for (PlantaDoTerminal p : todas()) {
			for (int i = 0; i < p.terminal().lados().size(); i++) {
				List<Predio> f = p.fila(i);
				if (f.isEmpty()) {
					continue;
				}
				filas++;
				comecaArmazem += f.get(0).tipo() == Tipo.ARMAZEM ? 1 : 0;
				acabaEmPatio += f.get(f.size() - 1).tipo() != Tipo.ARMAZEM ? 1 : 0;
				for (int k = 0; k + 1 < f.size(); k++) {
					doisArmazens += f.get(k).tipo() == Tipo.ARMAZEM && f.get(k + 1).tipo() == Tipo.ARMAZEM ? 1 : 0;
				}
				for (Predio pr : f) {
					if (pr.tipo() == Tipo.ARMAZEM) {
						armazens++;
						tijolo += pr.estilo() == Estilo.TIJOLO ? 1 : 0;
						comprimentos.add(PlantaDoTerminal.comprimento(p.terminal(), pr));
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d filas: começa no armazém %.0f%%, acaba no pátio de carga %.0f%%; %d pares de armazéns seguidos; %d "
				+ "armazéns, %.0f%% de tijolo, %d comprimentos diferentes%n", filas, 100.0 * comecaArmazem / filas, 100.0 * acabaEmPatio / filas, doisArmazens,
				armazens, 100.0 * tijolo / armazens, comprimentos.size());
		assertTrue(comecaArmazem > 0 && comecaArmazem < filas, "a fila sempre começa igual");
		assertTrue(acabaEmPatio > 0 && acabaEmPatio < filas, "a fila sempre acaba igual");
		assertTrue(doisArmazens > 0, "nunca dois armazéns seguidos");
		assertTrue(tijolo > 0 && tijolo < armazens);
		assertTrue(comprimentos.size() > 15);
	}

	// ----------------------------------------------------------------------------------- os desenhos
	/** Toda peça sólida ligada ao chão (y 0) pelas seis faces (a conta do ArquitetoTest). */
	private static int soltas(Volume v) {
		boolean[] preso = new boolean[v.largura * v.altura * v.profundidade];
		ArrayDeque<int[]> fila = new ArrayDeque<>();
		for (int x = 0; x < v.largura; x++) {
			for (int z = 0; z < v.profundidade; z++) {
				if (v.em(x, 0, z).solida()) {
					preso[z * v.largura + x] = true;
					fila.add(new int[] {x, 0, z});
				}
			}
		}
		int[][] vizinhos = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
		while (!fila.isEmpty()) {
			int[] c = fila.poll();
			for (int[] n : vizinhos) {
				int x = c[0] + n[0];
				int y = c[1] + n[1];
				int z = c[2] + n[2];
				if (v.dentro(x, y, z) && v.em(x, y, z).solida() && !preso[(y * v.profundidade + z) * v.largura + x]) {
					preso[(y * v.profundidade + z) * v.largura + x] = true;
					fila.add(new int[] {x, y, z});
				}
			}
		}
		int soltas = 0;
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (v.em(x, y, z).solida() && !preso[(y * v.profundidade + z) * v.largura + x]) {
						soltas++;
					}
				}
			}
		}
		return soltas;
	}

	@Test
	void osDesenhosDaFerroviaNaoTemPecaSoltaETemACaraDoQueEram() {
		SplittableRandom r = new SplittableRandom(21);
		Tipo[] tipos = {Tipo.ARMAZEM, Tipo.PATIO_DE_CARGA, Tipo.PORTICO, Tipo.ESTACAO, Tipo.PLATAFORMA};
		int telhados = 0;
		int relogios = 0;
		int letreiros = 0;
		int comVagasEPilhas = 0;
		for (int i = 0; i < 1000; i++) {
			Tipo tipo = tipos[i % tipos.length];
			int largura;
			int fundo;
			switch (tipo) {
				case ARMAZEM -> {
					largura = 28 + r.nextInt(33);
					fundo = 24 + 2 * r.nextInt(5);
				}
				case PATIO_DE_CARGA -> {
					largura = r.nextBoolean() ? 8 + r.nextInt(13) : 24 + r.nextInt(13);
					fundo = 24 + 2 * r.nextInt(5);
				}
				case PORTICO -> {
					largura = 24 + r.nextInt(13);
					fundo = 24 + 2 * r.nextInt(5);
				}
				case ESTACAO -> {
					largura = 14 + r.nextInt(17);
					fundo = 11 + r.nextInt(19);
				}
				default -> {
					largura = 40 + r.nextInt(64);
					fundo = 4 + r.nextInt(4);
				}
			}
			Frente frente = Frente.values()[r.nextInt(4)];
			boolean troca = frente == Frente.LESTE || frente == Frente.OESTE;
			int lx = troca ? fundo : largura;
			int lz = troca ? largura : fundo;
			double estado = 0.3 + 0.67 * r.nextDouble();
			int andares = tipo == Tipo.ARMAZEM || tipo == Tipo.ESTACAO ? 1 + (tipo == Tipo.ESTACAO && r.nextDouble() < 0.3 ? 1 : 0) : 0;
			Predio p = new Predio(tipo, 100, 200, 100 + lx - 1, 200 + lz - 1, andares, 70, Estilo.values()[r.nextInt(4)], frente, estado, r.nextLong());
			List<Explosao> explosoes = r.nextBoolean() ? List.of()
					: List.of(new Explosao(100 + r.nextInt(lx), 72 + r.nextInt(8), 200 + r.nextInt(lz), 4 + r.nextInt(8)));
			Volume v = Arquiteto.projetar(p, explosoes);
			assertEquals(0, soltas(v), "peças soltas em " + p);
			switch (tipo) {
				case ARMAZEM -> {
					assertTrue(v.contar(Peca.LAJE_DE_CONCRETO) > largura, "o armazém sem o cais: " + p);
					telhados += v.contar(Peca.CHAPA) + v.contar(Peca.TELHA) > 0 ? 1 : 0;
				}
				case PORTICO -> assertTrue(v.contar(Peca.VIGA_Y) > 10 && v.contar(Peca.VIGA_Z) > 10, "o pórtico sem as pernas e as vigas: " + p);
				case ESTACAO -> {
					relogios += v.contar(Peca.RELOGIO) > 0 ? 1 : 0;
					letreiros += v.contar(Peca.LETREIRO_ESTACAO) > 0 ? 1 : 0;
				}
				case PLATAFORMA -> assertTrue(v.contar(Peca.CONCRETO) + v.contar(Peca.PAINEL_AMARELO) > largura, "a plataforma sem deque: " + p);
				default -> {
				}
			}
			// as pilhas do desenho ficam livres (só o chão): a Construcao escreve os contêineres em cima
			if (tipo == Tipo.PATIO_DE_CARGA || tipo == Tipo.PORTICO) {
				int[] wd = PrediosDaFerrovia.tamanho(p);
				boolean vagas = PrediosDaFerrovia.temVagas(tipo, p.semente());
				List<PrediosDaFerrovia.PilhaNoDesenho> pds = PrediosDaFerrovia.pilhas(tipo, wd[0], wd[1], p.semente(), new ArrayList<>());
				comVagasEPilhas += vagas && !pds.isEmpty() ? 1 : 0;
				for (PrediosDaFerrovia.PilhaNoDesenho pd : pds) {
					// as vagas de caminhão (de 2 a VAGAS_ATE, o caminhão de 1 a VAGAS_ATE + 1) ficam livres das pilhas e do caído
					assertTrue(!vagas || pd.z0() > PrediosDaFerrovia.VAGAS_ATE + 1, "a pilha nas vagas de caminhão em " + p);
					for (int x = pd.x0(); x <= pd.x1(); x++) {
						for (int z = pd.z0(); z <= pd.z1(); z++) {
							int[] m = PrediosDaFerrovia.noMundo(p, wd[0], wd[1], x, z);
							Peca chao = v.em(m[0] - p.x0(), 0, m[1] - p.z0());
							assertTrue(chao.solida(), "a pilha sem chão em " + p);
							Peca acima = v.em(m[0] - p.x0(), 1, m[1] - p.z0());
							assertTrue(!acima.solida() || acima == Peca.ENTULHO || acima == Peca.ENTULHO_LAJE || acima == Peca.VIGA_X
									|| acima == Peca.VIGA_Y || acima == Peca.CORRENTE, "a pilha em cima de " + acima + " em " + p);
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] desenhos: %d armazéns com telhado; estações com relógio %d, com letreiro %d (de 200); %d pátios de "
				+ "carga com as vagas de caminhão e as pilhas%n", telhados, relogios, letreiros, comVagasEPilhas);
		assertTrue(comVagasEPilhas > 0, "nenhum pátio de carga com vagas e pilhas: a conferência não pega nada");
		assertTrue(relogios > 40 && relogios < 200, "o relógio em todas ou em nenhuma");
		assertTrue(letreiros > 40 && letreiros < 200, "o letreiro em todas ou em nenhuma");
	}

	// ----------------------------------------------------------------------------------- as reservas
	@Test
	void asReservasFicamLongeDasOutrasViasEAchamOTerminal() {
		int reservas = 0;
		double menor = Double.MAX_VALUE;
		for (int i = 0; i < MUNDOS.size(); i++) {
			MundoDaFerrovia w = MUNDOS.get(i);
			for (PlantaDoTerminal p : PLANTAS.get(i)) {
				Terminal t = p.terminal();
				Set<Long> doPatio = new HashSet<>();
				t.patio().trilhos().forEach(x -> doPatio.add(x.semente()));
				Ferrovias.Patio pf = w.ferrovias.patio(t.metropole());
				pf.trilhos().forEach(x -> doPatio.add(x.semente()));
				for (Reserva r : t.reservas()) {
					reservas++;
					// a Ferrovias acha a reserva pelo retângulo dela (a conta que as ruínas, os postos e o aeroporto pedem)
					assertTrue(w.ferrovias.reservasPerto(r.x0(), r.z0(), r.x0(), r.z0(), 0).contains(r), "a reserva não é achada");
					for (Trilho tr : w.ferrovias.trilhosPerto(r.x0(), r.z0(), r.x1(), r.z1(), 64)) {
						if (doPatio.contains(tr.semente())) {
							continue;
						}
						for (int k = 0; k < tr.trecho().xs().length; k++) {
							double d = r.distancia(tr.trecho().xs()[k], tr.trecho().zs()[k]);
							menor = Math.min(menor, d);
							assertTrue(d >= Ferrovias.MEIA_LARGURA + 4, tr.papel() + " a " + d + " de uma reserva do terminal");
						}
					}
				}
				// os lotes ficam dentro das reservas (o que os outros evitam cobre o que o terminal constrói)
				for (Predio pr : p.predios()) {
					boolean dentro = false;
					for (Reserva r : t.reservas()) {
						dentro |= r.x0() <= pr.x0() && pr.x1() <= r.x1() && r.z0() <= pr.z0() && pr.z1() <= r.z1();
					}
					assertTrue(dentro, "lote fora das reservas: " + pr);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d reservas de terminal; a linha ou o ramal mais perto de uma delas, a %.0f blocos (até 64)%n", reservas,
				menor);
	}

	/** Os postos e as ruínas de perto dos terminais (a fonte do corredor com as reservas, como o Rodovias monta) ficam a mais de 8 delas. */
	@Test
	void osPostosEAsRuinasFicamLongeDasReservas() {
		MundoDaFerrovia w = MUNDOS.get(0);
		PerfilDoTrilho.FonteDeTrilhos comReservas = new PerfilDoTrilho.FonteDeTrilhos() {
			@Override
			public List<Trilho> perto(int x0, int z0, int x1, int z1, double folga) {
				return w.ferrovias.trilhosPerto(x0, z0, x1, z1, folga);
			}

			@Override
			public boolean reservado(int x0, int z0, int x1, int z1, double folga) {
				return w.ferrovias.reservado(x0, z0, x1, z1, folga);
			}
		};
		PerfilDoTrilho.FonteDeTrilhos semReservas = w.ferrovias::trilhosPerto;
		Desgaste desgaste = new Desgaste(w.povoados);
		Set<Long> rodovias = new HashSet<>();
		Set<Long> ruinas = new HashSet<>();
		List<Trecho> vistas = new ArrayList<>();
		List<Povoado> ruinasVistas = new ArrayList<>();
		List<List<Trecho>> pertos = new ArrayList<>();
		int postos = 0;
		int predios = 0;
		int tirados = 0;
		for (PlantaDoTerminal p : PLANTAS.get(0)) {
			for (Reserva r : p.terminal().reservas()) {
				for (Trecho t : w.povoados.trechosPerto(r.x0() - 80, r.z0() - 80, r.x1() + 80, r.z1() + 80, 0)) {
					if (!rodovias.add(t.semente())) {
						continue;
					}
					vistas.add(t);
					for (Predio x : PlantaDaRodovia.de(t, w.povoados, w.greide, desgaste, comReservas).predios()) {
						postos++;
						assertTrue(!w.ferrovias.reservado(x.x0(), x.z0(), x.x1(), x.z1(), CorredorDoTrilho.LONGE_DA_RESERVA - 1), "posto na reserva: " + x);
					}
					for (Predio x : PlantaDaRodovia.de(t, w.povoados, w.greide, desgaste, semReservas).predios()) {
						tirados += w.ferrovias.reservado(x.x0(), x.z0(), x.x1(), x.z1(), CorredorDoTrilho.LONGE_DA_RESERVA - 1) ? 1 : 0;
					}
				}
				for (int cx = Math.floorDiv(r.x0() - 120, Povoados.CELULA_RUINA); cx <= Math.floorDiv(r.x1() + 120, Povoados.CELULA_RUINA); cx++) {
					for (int cz = Math.floorDiv(r.z0() - 120, Povoados.CELULA_RUINA); cz <= Math.floorDiv(r.z1() + 120, Povoados.CELULA_RUINA); cz++) {
						Povoado ruina = w.povoados.ruinaDaCelula(cx, cz);
						if (ruina == null || !ruinas.add(ruina.semente())) {
							continue;
						}
						int raio = ruina.raio() + 32;
						List<Trecho> perto = w.povoados.trechosPerto(ruina.x() - raio, ruina.z() - raio, ruina.x() + raio, ruina.z() + raio, 0);
						ruinasVistas.add(ruina);
						pertos.add(perto);
						for (Predio x : PlantaDaRuina.de(ruina, w.povoados, w.greide, perto, MundoDaFerrovia.PESOS, comReservas).predios()) {
							predios++;
							assertTrue(!w.ferrovias.reservado(x.x0(), x.z0(), x.x1(), x.z1(), CorredorDoTrilho.LONGE_DA_RESERVA - 1), "ruína na reserva: " + x);
						}
						for (Predio x : PlantaDaRuina.de(ruina, w.povoados, w.greide, perto, MundoDaFerrovia.PESOS, semReservas).predios()) {
							tirados += w.ferrovias.reservado(x.x0(), x.z0(), x.x1(), x.z1(), CorredorDoTrilho.LONGE_DA_RESERVA - 1) ? 1 : 0;
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] perto dos terminais de um mundo: %d postos e %d prédios de ruína, nenhum nas reservas; sem as reservas, %d "
				+ "entrariam nelas%n", postos, predios, tirados);
		// a fiação, que os mundos não pegam (as faixas já ficam longe das rodovias: nenhum lote entraria nelas). O CorredorDoTrilho
		// recusa o lote dentro de uma reserva de verdade (e aceita sem a reserva, sem trilho nenhum); e com uma fonte que reserva
		// tudo, nenhum posto nem prédio de ruína nasce (as duas plantas passam a fonte ao corredor)
		PerfilDoTrilho.FonteDeTrilhos soAsReservas = new PerfilDoTrilho.FonteDeTrilhos() {
			@Override
			public List<Trilho> perto(int x0, int z0, int x1, int z1, double folga) {
				return List.of();
			}

			@Override
			public boolean reservado(int x0, int z0, int x1, int z1, double folga) {
				return w.ferrovias.reservado(x0, z0, x1, z1, folga);
			}
		};
		PerfilDoTrilho.FonteDeTrilhos tudoReservado = new PerfilDoTrilho.FonteDeTrilhos() {
			@Override
			public List<Trilho> perto(int x0, int z0, int x1, int z1, double folga) {
				return List.of();
			}

			@Override
			public boolean reservado(int x0, int z0, int x1, int z1, double folga) {
				return true;
			}
		};
		PerfilDoTrilho.FonteDeTrilhos semNada = (x0, z0, x1, z1, folga) -> List.of();
		int lotes = 0;
		for (PlantaDoTerminal p : PLANTAS.get(0)) {
			for (Reserva r : p.terminal().reservas()) {
				int[] lote = {r.x0(), r.z0(), Math.min(r.x1(), r.x0() + 9), Math.min(r.z1(), r.z0() + 9)};
				assertFalse(CorredorDoTrilho.longe(lote, soAsReservas), "o corredor aceitou um lote dentro da reserva " + r);
				assertTrue(CorredorDoTrilho.longe(lote, semNada), "o corredor recusou o lote sem reserva nem trilho");
				lotes++;
			}
		}
		int livres = 0;
		for (Trecho t : vistas) {
			assertTrue(PlantaDaRodovia.de(t, w.povoados, w.greide, desgaste, tudoReservado).predios().isEmpty(), "um posto com tudo reservado");
			livres += PlantaDaRodovia.de(t, w.povoados, w.greide, desgaste, semNada).predios().size();
		}
		for (int k = 0; k < ruinasVistas.size(); k++) {
			Povoado ruina = ruinasVistas.get(k);
			assertTrue(PlantaDaRuina.de(ruina, w.povoados, w.greide, pertos.get(k), MundoDaFerrovia.PESOS, tudoReservado).predios().isEmpty(),
					"uma ruína com tudo reservado");
			livres += PlantaDaRuina.de(ruina, w.povoados, w.greide, pertos.get(k), MundoDaFerrovia.PESOS, semNada).predios().size();
		}
		System.out.printf(Locale.ROOT, "[medida] a fiação das reservas: %d lotes dentro de reservas recusados pelo corredor; com tudo reservado, nenhum "
				+ "dos %d postos e prédios de ruína (sem fonte) nasce%n", lotes, livres);
		assertTrue(lotes > 0 && livres > 0, "a fiação não foi exercitada");
	}

	@Test
	void osCanaisSaoUnicosENaFaixaDoM4A1b() {
		Set<String> vistos = new HashSet<>();
		List<long[]> todos = new ArrayList<>();
		todos.addAll(List.of(Ferrovias.CANAIS));
		todos.addAll(List.of(ObrasDoTrilho.CANAIS));
		List<long[]> novos = new ArrayList<>();
		novos.addAll(List.of(Terminais.CANAIS));
		novos.addAll(List.of(PlantaDoTerminal.CANAIS));
		novos.addAll(List.of(Estacoes.CANAIS));
		novos.addAll(List.of(PlantaDaEstacao.CANAIS));
		todos.addAll(novos);
		for (long[] par : todos) {
			assertTrue(vistos.add(par[0] + ":" + par[1]), "par (sal, canal) repetido: " + par[1]);
		}
		for (long[] par : novos) {
			assertTrue(par[1] >= 1150 && par[1] <= 1199, "canal fora da faixa do M4A1b: " + par[1]);
		}
		Set<Long> canais = new HashSet<>();
		for (long[] par : novos) {
			assertTrue(canais.add(par[1]), "canal repetido no M4A1b: " + par[1]);
		}
	}
}
