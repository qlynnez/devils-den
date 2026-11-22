package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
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
 * A DEFENSA CONTÍNUA (a frente B3 dos ajustes da Alpha, 22/11/2026; a lista lista-b3.md, B3-1 a B3-9 e B3-16), sem o jogo, nas rodovias do
 * mundo do hash (o HashDeAntes): o traçado sem escada (um dono por pedaço, todos no acostamento, nenhum repetido, a troca de eixo), a junta
 * igual pelos dois vizinhos em janelas diferentes (o chunk de cada um), a emenda da lâmina (os cantos da seção, a altura sem degrau, o
 * amassado), os fins (a PONTA e o CORTE nas pontas de cada trecho), o poste a cada 2, a ficha pelo NBT e o poste de luz que some.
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

	/** O h da Estrada na coluna (o asfalto; o bloco da defensa vai em h + 1). */
	private static int h(Rodovias r, Trecho t, int x, int z) {
		return (int) Math.floor(r.greide().altura(t, estacao(t, x, z)));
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
					if (!donos.add((long) p.donoX() << 32 ^ p.donoZ() & 0xFFFFFFFFL)) {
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
					conferidas++;
				}
			}
		}
		System.out.println("[B3] as juntas pelos dois vizinhos: " + conferidas);
		assertTrue(conferidas > 2000, "poucas juntas conferidas: " + conferidas);
	}

	@Test
	void aLaminaEmendaSemDegrau() {
		Rodovias r = mundo();
		Map<String, Integer> conta = new TreeMap<>();
		double piorCanto = 0;
		double piorSubida = 0;
		for (Trecho t : rodovias) {
			for (int lado : new int[] {-1, 1}) {
				List<TracadoDaDefensa.Pedaco> ps = TracadoDaDefensa.pedacos(t, lado, 0, t.xs().length - 2);
				Defensas.Conta antes = null;
				int[] origemAntes = null;
				int semPoste = 0;
				for (int i = 1; i + 1 < ps.size(); i++) {
					TracadoDaDefensa.Pedaco p = ps.get(i);
					Defensas.Conta c = null;
					int[] origem = null;
					if (p.temDono()) {
						int hp = h(r, t, p.donoX(), p.donoZ());
						c = Defensas.conta(r, t, lado, new TracadoDaDefensa.Vizinhanca(ps.get(i - 1), p, ps.get(i + 1)), p.donoX(), p.donoZ(), hp);
						origem = new int[] {p.donoX(), hp + 1, p.donoZ()};
					}
					if (c != null) {
						FichaDaDefensa f = c.ficha();
						conta.merge("forma " + c.forma(), 1, Integer::sum);
						conta.merge("fim " + f.fimA(), 1, Integer::sum);
						conta.merge("fim " + f.fimB(), 1, Integer::sum);
						// a inclinação da lâmina no pedaço (o da troca de eixo chega a 2,8 de comprido): a do greide, no máximo 1 em 3
						piorSubida = Math.max(piorSubida, Math.abs(f.by() - f.ay()) / Math.max(0.5, Math.hypot(f.bx() - f.ax(), f.bz() - f.az())));
						for (double[] k : DesenhoDaDefensa.caixas(f, c.forma())) {
							assertTrue(k[0] >= -0.99 && k[3] <= 1.99 && k[2] >= -0.99 && k[5] <= 1.99 && k[1] >= 0 && k[4] <= 1.99, "a caixa fora do alcance");
						}
						if (DesenhoDaDefensa.dePe(c.forma())) {
							assertTrue(!DesenhoDaDefensa.caixas(f, c.forma()).isEmpty(), "a lâmina sem colisão");
							semPoste = f.poste() ? 0 : semPoste + 1;
							assertTrue(semPoste < 2, "dois pedaços de pé seguidos sem poste");
						} else {
							semPoste = 0;
						}
					} else {
						semPoste = 0;
					}
					if (antes != null && c != null) {
						// a simetria dos fins: um continua no outro, e o outro nele
						assertEquals(antes.ficha().fimB() == FichaDaDefensa.CONTINUA, c.ficha().fimA() == FichaDaDefensa.CONTINUA, "os fins de uma emenda");
						if (c.ficha().fimA() == FichaDaDefensa.CONTINUA && DesenhoDaDefensa.dePe(antes.forma()) && DesenhoDaDefensa.dePe(c.forma())) {
							DesenhoDaDefensa.Secao sb = DesenhoDaDefensa.secoes(antes.ficha(), antes.forma())[2];
							DesenhoDaDefensa.Secao sa = DesenhoDaDefensa.secoes(c.ficha(), c.forma())[0];
							double[][] cb = {sb.ab(), sb.fb(), sb.ft(), sb.at()};
							double[][] ca = {sa.ab(), sa.fb(), sa.ft(), sa.at()};
							for (int k = 0; k < 4; k++) {
								for (int e = 0; e < 3; e++) {
									piorCanto = Math.max(piorCanto, Math.abs(cb[k][e] + origemAntes[e] - (ca[k][e] + origem[e])));
								}
							}
							conta.merge("emendas", 1, Integer::sum);
						}
					} else if (antes != null && DesenhoDaDefensa.dePe(antes.forma())) {
						assertTrue(antes.ficha().fimB() != FichaDaDefensa.CONTINUA, "a lâmina continua num vizinho sem bloco");
					} else if (c != null && DesenhoDaDefensa.dePe(c.forma()) && i > 1) {
						assertTrue(c.ficha().fimA() != FichaDaDefensa.CONTINUA, "a lâmina continua num vizinho sem bloco");
					}
					antes = c;
					origemAntes = origem;
				}
			}
		}
		System.out.printf("[B3] a lâmina: %s; o pior canto de emenda %.2e bloco; a maior inclinação num pedaço %.3f%n", conta, piorCanto, piorSubida);
		assertTrue(conta.getOrDefault("emendas", 0) > 200, "poucas emendas");
		assertTrue(piorCanto < 1e-4, "o canto da emenda abre: " + piorCanto);
		// a linha do lado de dentro da curva é mais curta que o eixo (a 4 dele): a folga de 10%
		assertTrue(piorSubida <= Greide.INCLINACAO_MAXIMA * 1.1, "a lâmina mais inclinada que o greide: " + piorSubida);
		assertTrue(conta.getOrDefault("forma " + BlocosDaRua3R.PONTA, 0) > 0, "nenhuma ponta");
		assertTrue(conta.getOrDefault("fim " + FichaDaDefensa.PONTA, 0) > 0, "nenhum fim em ponta");
		assertTrue(conta.getOrDefault("fim " + FichaDaDefensa.CORTE, 0) > 0, "nenhum corte");
		assertTrue(conta.getOrDefault("forma " + BlocosDaRua3R.DEFENSA_AMASSADA, 0) > 0, "nenhuma amassada");
	}

	@Test
	void oPosteDeLuzSomeNoTrechoComDefensa() {
		Rodovias r = mundo();
		int tirados = 0;
		int postes = 0;
		for (Trecho t : rodovias) {
			for (PostesDeLuz.Poste p : PostesDeLuz.doTrecho(t, r.desgaste())) {
				postes++;
				if (Defensas.tiraOPoste(r, t, p)) {
					tirados++;
					TracadoDaDefensa.Vizinhanca v = TracadoDaDefensa.naEstacao(t, p.lado(), p.estacao());
					assertNotNull(v);
					assertTrue(Defensas.situacao(r, t, p.lado(), v.pedaco()).forma() >= 0, "o poste tirado sem a defensa no pedaço");
				}
			}
		}
		System.out.println("[B3] os postes de luz: " + tirados + " de " + postes + " somem no trecho com a defensa");
		assertTrue(tirados > 0 && tirados < postes, "a regra do poste");
	}
}
