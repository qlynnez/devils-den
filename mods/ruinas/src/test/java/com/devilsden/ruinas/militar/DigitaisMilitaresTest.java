package com.devilsden.ruinas.militar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.militar.Bases.Porte;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * AS DIGITAIS DA FRENTE 2B DA DECORAÇÃO PARTE 3 (30/10/2026) E A PROVA DO LIMITE. Os ◆ da frente (as antenas e a barraca grande) mudam o
 * desenho da base de propósito; o resto da frente (o acampamento desmontado, as caixas, os sacos, a rede, os miúdos, os ouriços, o bloqueio
 * rompido) muda o acampamento e o bloqueio. As digitais de ANTES foram tiradas no main (15810e67, 30/10/2026, antes de tocar no código):
 * <ul>
 * <li>os DESENHOS das bases (os 180 do PlantaDaBaseTest: as células da obra, as partes, os veículos, os marcos);</li>
 * <li>os ACAMPAMENTOS dos bloqueios dos mundos 11 e 22 (o retângulo, o nível e as células de cada um) e os SACOS dos ninhos (o lugar, o rumo,
 * a pilha e o nível);</li>
 * <li>os BLOQUEIOS sem o acampamento e sem os sacos (a DIGITAL_DOS_BLOQUEIOS de antes do BloqueiosMilitaresTest).</li>
 * </ul>
 * A PROVA: na regra de antes (Campanha.naRegraDeAntes, num mundo novo), as quatro saem exatas. O LIMITE: no desenho, só mudam as células
 * dentro das partes que a frente põe ou mexe (as antenas, a sala de rádio, a parabólica, o radar, a barraca grande, o acampamento, a
 * casamata, os sacos da guarita e da chicana, a fileira da frente da portaria, o pátio), as partes de antes ficam iguais e na mesma ordem
 * (as novas no fim), os veículos iguais; no bloqueio, o acampamento fica no mesmo lugar e no mesmo nível (só o que tem dentro muda), a
 * caixa e as reservas iguais, e o bloqueio que não rompeu tem as peças de antes (as novas são só da frente) e os mesmos veículos.
 */
class DigitaisMilitaresTest {
	static final long DESENHOS_DE_ANTES = 0xF5DF4DB569C1C83AL;
	static final long ACAMPAMENTOS_DE_ANTES = 0xCCC76E41A9A4360BL;
	static final long SACOS_DE_ANTES = 0x7D9FFDD38492E18DL;
	/** As digitais com a frente 2B (30/10/2026). */
	static final long DESENHOS_2B = 0x52C360851207243DL;
	static final long ACAMPAMENTOS_2B = 0xEE5214D62E345597L;
	static final long SACOS_2B = 0x63C76F2A6E8AC4A8L;
	/** As peças novas da frente (as que o bloqueio de antes não tinha). */
	static final Set<Material> DA_FRENTE = Set.of(Material.OURICO, Material.REDE, Material.CUNHETES, Material.RADIO_DE_CAMPANHA, Material.EQUIPAMENTO,
			Material.GERADOR, Material.CONCERTINA_CORTADA, Material.BARREIRA_TOMBADA);

	static DesenhosDaBase.Desenho desenho(Porte p, int k) {
		double estado = k % 2 == 0 ? 0.3 : 0.9;
		int uMeio = p.largura / 2 + (k % 3) - 1;
		return DesenhosDaBase.desenhar(p, p.largura, p.comprimento, uMeio, 7000L * (p.ordinal() + 1) + k, estado);
	}

	static String celulas(Obra.Pronta o) {
		StringBuilder s = new StringBuilder();
		for (int u = 0; u < o.lu(); u++) {
			for (int v = 0; v < o.lv(); v++) {
				short[] c = o.coluna(u, v);
				if (c == null) {
					continue;
				}
				s.append(u).append(',').append(v).append(':');
				for (int i = 0; i < c.length; i += 2) {
					s.append(c[i]).append('=').append(c[i + 1] & 0xFFFF).append(' ');
				}
			}
		}
		return s.toString();
	}

	/** As quatro digitais: os desenhos, os acampamentos, os sacos e os bloqueios sem o acampamento (num mundo novo). */
	static long[] digitais() {
		List<Object> desenhos = new ArrayList<>();
		for (Porte p : Porte.values()) {
			for (int k = 0; k < 60; k++) {
				DesenhosDaBase.Desenho d = desenho(p, k);
				desenhos.add(celulas(d.obra()));
				desenhos.add(d.partes().toString());
				desenhos.add(d.veiculos().toString());
				desenhos.add(d.marcos().toString());
			}
		}
		List<Object> acampamentos = new ArrayList<>();
		List<Object> sacos = new ArrayList<>();
		List<Object> bloqueios = new ArrayList<>();
		for (long sal : BasesTest.SAIS) {
			MundoDaBase w = MundoDaBase.novo(sal);
			for (Povoado m : w.metropoles) {
				List<BloqueiosMilitares.Bloqueio> l = new ArrayList<>(w.mundo.bloqueios(m).lista());
				PlantaDaBase p = w.mundo.planta(m);
				for (BloqueiosMilitares.Bloqueio b : w.mundo.bloqueios(m).lista()) {
					bloqueios.add(BloqueiosMilitaresTest.retratoSemOAcampamento(b));
				}
				if (p != null && p.bloqueio() != null) {
					l.add(p.bloqueio());
					bloqueios.add(BloqueiosMilitaresTest.retratoSemOAcampamento(p.bloqueio()));
				}
				for (BloqueiosMilitares.Bloqueio b : l) {
					for (Colocada a : b.acampamentos()) {
						acampamentos.add(Arrays.toString(a.retangulo()) + " " + a.y0() + " " + celulas(a.obra()));
					}
					for (BloqueiosMilitares.Peca q : b.pecas()) {
						if (q.m() == Material.SACOS_DE_AREIA) {
							sacos.add(q.x() + "," + q.z() + " " + q.rumo() + " " + q.pilha() + " " + q.nivel() + (q.extra() != 0 ? " f" + q.extra() : ""));
						}
					}
				}
			}
		}
		return new long[] {HashDeAntes.hash(desenhos), HashDeAntes.hash(acampamentos), HashDeAntes.hash(sacos), HashDeAntes.hash(bloqueios)};
	}

	@Test
	void naRegraDeAntesAsDigitaisSaoAsDeAntes() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		long[] d = Campanha.naRegraDeAntes(DigitaisMilitaresTest::digitais);
		System.out.printf(Locale.ROOT, "[medida] na regra de antes: os desenhos 0x%016XL, os acampamentos 0x%016XL, os sacos 0x%016XL, os bloqueios 0x%016XL%n", d[0],
				d[1], d[2], d[3]);
		assertEquals(DESENHOS_DE_ANTES, d[0], "os desenhos das bases na regra de antes");
		assertEquals(ACAMPAMENTOS_DE_ANTES, d[1], "os acampamentos na regra de antes");
		assertEquals(SACOS_DE_ANTES, d[2], "os sacos na regra de antes");
		assertEquals(BloqueiosMilitaresTest.DIGITAL_DOS_BLOQUEIOS_DE_ANTES, d[3], "os bloqueios na regra de antes");
			return null;
		});
	}

	@Test
	void asDigitaisComAFrente() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		long[] d = digitais();
		System.out.printf(Locale.ROOT, "[medida] com a frente 2B: os desenhos 0x%016XL, os acampamentos 0x%016XL, os sacos 0x%016XL, os bloqueios 0x%016XL%n", d[0],
				d[1], d[2], d[3]);
		assertEquals(DESENHOS_2B, d[0], "os desenhos das bases");
		assertEquals(ACAMPAMENTOS_2B, d[1], "os acampamentos");
		assertEquals(SACOS_2B, d[2], "os sacos");
		assertEquals(BloqueiosMilitaresTest.DIGITAL_DOS_BLOQUEIOS, d[3], "os bloqueios");
			return null;
		});
	}

	/** As partes onde a frente pode mudar uma célula do desenho (a fileira da portaria e os sacos da chicana vão à parte). */
	static final Set<String> MEXIDAS = Set.of("antenas", "sala_de_radio", "parabolica", "radar", "barraca_grande", "acampamento", "casamata", "patio");

	@Test
	void noDesenhoSoMudaOQueEDaFrente() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		int mudadas = 0;
		int desenhos = 0;
		for (Porte p : Porte.values()) {
			for (int k = 0; k < 60; k++) {
				final int kk = k;
				DesenhosDaBase.Desenho antes = Campanha.naRegraDeAntes(() -> desenho(p, kk));
				DesenhosDaBase.Desenho agora = desenho(p, k);
				desenhos++;
				assertEquals(antes.veiculos(), agora.veiculos(), p + " " + k + ": os veículos mudaram");
				assertEquals(antes.partes(), agora.partes().subList(0, antes.partes().size()), p + " " + k + ": as partes de antes mudaram");
				assertTrue(agora.marcos().containsAll(antes.marcos()), p + " " + k + ": um marco de antes sumiu");
				List<DesenhosDaBase.Parte> onde = new ArrayList<>();
				for (DesenhosDaBase.Parte q : agora.partes()) {
					if (MEXIDAS.contains(q.nome())) {
						onde.add(q);
					}
				}
				Obra.Pronta a = antes.obra();
				Obra.Pronta b = agora.obra();
				int m = p.largura / 2 + (k % 3) - 1;
				for (int u = 0; u < b.lu(); u++) {
					for (int v = 0; v < b.lv(); v++) {
						if (Arrays.equals(a.coluna(u, v), b.coluna(u, v))) {
							continue;
						}
						mudadas++;
						boolean dentro = false;
						for (DesenhosDaBase.Parte q : onde) {
							dentro |= u >= q.u0() - 1 && u <= q.u1() + 1 && v >= q.v0() - 1 && v <= q.v1() + 1;
						}
						// os ouriços da portaria (a fileira de fora, v = 0) e os sacos da guarita e da chicana (só a forma: o mesmo material)
						dentro |= v == 0;
						dentro |= soAFormaDosSacos(a.coluna(u, v), b.coluna(u, v));
						assertTrue(dentro, p + " " + k + ": a coluna (" + u + ", " + v + ") mudou fora do que é da frente (a rua em " + m + ")");
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d desenhos: %d colunas mudadas, todas nas partes da frente%n", desenhos, mudadas);
		assertTrue(mudadas > 0);
			return null;
		});
	}

	/** O bloqueio sem as peças da frente 2B e com os sacos na forma de antes. */
	static BloqueiosMilitares.Bloqueio semAFrente(BloqueiosMilitares.Bloqueio b) {
		List<BloqueiosMilitares.Peca> l = new ArrayList<>();
		for (BloqueiosMilitares.Peca q : b.pecas()) {
			if (!DA_FRENTE.contains(q.m())) {
				l.add(q.m() == Material.SACOS_DE_AREIA ? q.comExtra(0) : q);
			}
		}
		return new BloqueiosMilitares.Bloqueio(b.onde(), b.cidade(), b.t(), b.estacao(), l, b.veiculos(), b.reservas(), b.x(), b.z(), b.y(), b.acampamentos(),
				b.rampa(), b.rompido());
	}

	/** Os veículos do bloqueio num texto (o trecho pela semente: o record do trecho guarda os vetores, que não se comparam entre dois mundos). */
	static String veiculos(BloqueiosMilitares.Bloqueio b) {
		StringBuilder s = new StringBuilder();
		for (BloqueiosMilitares.Veiculo v : b.veiculos()) {
			s.append(String.format(Locale.ROOT, "[%s %d %d %b %s %.3f %.3f %d %.2f %.3f %.3f %.2f %.2f %b]", v.tipo(), v.grau(), v.semente(), v.civil(),
					v.t() == null ? "-" : Long.toString(v.t().semente()), v.s(), v.lado(), v.sentido(), v.giro(), v.x(), v.z(), v.chao(), v.rumo(), v.batido()));
		}
		return s.toString();
	}

	/** A coluna mudou só na forma dos sacos (o extra do SACOS_DE_AREIA)? */
	static boolean soAFormaDosSacos(short[] a, short[] b) {
		if (a == null || b == null || a.length != b.length) {
			return false;
		}
		for (int i = 0; i < a.length; i += 2) {
			int ca = a[i + 1] & 0xFFFF;
			int cb = b[i + 1] & 0xFFFF;
			if (a[i] != b[i] || ca != cb && (Obra.material(ca) != Material.SACOS_DE_AREIA || Obra.material(cb) != Material.SACOS_DE_AREIA
					|| Obra.dir(ca) != Obra.dir(cb))) {
				return false;
			}
		}
		return true;
	}

	@Test
	void noBloqueioSoMudaOQueEDaFrente() {
		int bloqueios = 0;
		int rompidos = 0;
		int comPecaNova = 0;
		for (long sal : BasesTest.SAIS) {
			MundoDaBase antes = Campanha.naRegraDeAntes(() -> MundoDaBase.novo(sal));
			MundoDaBase agora = MundoDaBase.novo(sal);
			for (int i = 0; i < agora.metropoles.size(); i++) {
				Povoado m = agora.metropoles.get(i);
				List<BloqueiosMilitares.Bloqueio> la = new ArrayList<>(Campanha.naRegraDeAntes(() -> antes.mundo.bloqueios(m).lista()));
				List<BloqueiosMilitares.Bloqueio> lb = new ArrayList<>(agora.mundo.bloqueios(m).lista());
				PlantaDaBase pa = Campanha.naRegraDeAntes(() -> antes.mundo.planta(m));
				PlantaDaBase pb = agora.mundo.planta(m);
				if (pa != null && pa.bloqueio() != null) {
					la.add(pa.bloqueio());
					lb.add(pb.bloqueio());
				}
				assertEquals(la.size(), lb.size(), "o número de bloqueios mudou");
				int rompidosAqui = 0;
				for (int j = 0; j < la.size(); j++) {
					BloqueiosMilitares.Bloqueio a = la.get(j);
					BloqueiosMilitares.Bloqueio b = lb.get(j);
					bloqueios++;
					assertTrue(Arrays.equals(a.caixa(), b.caixa()), "a caixa do bloqueio mudou");
					assertEquals(a.reservas().size(), b.reservas().size());
					for (int r = 0; r < a.reservas().size(); r++) {
						assertTrue(Arrays.equals(a.reservas().get(r), b.reservas().get(r)), "a reserva da Frota mudou");
					}
					assertEquals(a.acampamentos().size(), b.acampamentos().size());
					for (int c = 0; c < a.acampamentos().size(); c++) {
						assertTrue(Arrays.equals(a.acampamentos().get(c).retangulo(), b.acampamentos().get(c).retangulo()), "o acampamento mudou de lugar");
						assertEquals(a.acampamentos().get(c).y0(), b.acampamentos().get(c).y0(), "o acampamento mudou de nível");
					}
					assertEquals(a.rampa().size(), b.rampa().size(), "a rampa mudou");
					if (b.rompido()) {
						rompidos++;
						rompidosAqui++;
						assertEquals("entrada", b.onde(), "um bloqueio do acesso da base rompido");
						continue;
					}
					assertEquals(veiculos(a), veiculos(b), "os veículos de um bloqueio que não rompeu mudaram");
					List<BloqueiosMilitares.Peca> semAsNovas = new ArrayList<>();
					boolean nova = false;
					for (BloqueiosMilitares.Peca q : b.pecas()) {
						if (DA_FRENTE.contains(q.m())) {
							nova = true;
							continue;
						}
						semAsNovas.add(q.m() == Material.SACOS_DE_AREIA ? q.comExtra(0) : q);
					}
					comPecaNova += nova ? 1 : 0;
					assertEquals(a.pecas(), semAsNovas, "as peças de antes de um bloqueio que não rompeu mudaram");
				}
				assertTrue(rompidosAqui <= 1, "mais de um bloqueio rompido na metrópole");
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d bloqueios: %d rompidos (no máximo um por metrópole), %d com peça nova da frente; a caixa, as reservas e o"
				+ " lugar do acampamento iguais em todos%n", bloqueios, rompidos, comPecaNova);
		assertTrue(rompidos > 0 && comPecaNova > 0);
	}
}
