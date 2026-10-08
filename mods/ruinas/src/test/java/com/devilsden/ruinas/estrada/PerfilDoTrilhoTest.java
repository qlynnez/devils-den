package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.PerfilDoTrilho.Cruzamento;
import com.devilsden.ruinas.estrada.PerfilDoTrilho.Obra;
import com.devilsden.ruinas.estrada.PerfilDoTrilho.Passagem;
import com.devilsden.ruinas.estrada.PerfilDoTrilho.Perfil;
import com.devilsden.ruinas.estrada.PerfilDoTrilho.Tipo;
import com.devilsden.ruinas.povoado.Desenho;
import com.devilsden.ruinas.povoado.Desenho.Perna;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;
import com.devilsden.ruinas.povoado.Roteador;

/**
 * O perfil do trilho (M4A1a), com chão de mentira e rodovias retas: a subida nunca passa do limite, no NÍVEL o trilho fica
 * plano na cota e a rodovia vai até ela (07/10/2026, "a cota do trilho manda"), POR CIMA e POR BAIXO com o vão, a ponte é a
 * mesma da Estrada, o trilho de menos prioridade fica CORTADA no outro (e a agulha não conta), o pino que não cabe vira
 * CORTADA, o morro vira túnel e o vale viaduto, o ramal sai na altura da linha mãe, o pátio é plano, 8 threads sem recursão
 * (também com as cotas), o greide base da rodovia não muda e o final é o mesmo em qualquer ordem, e a linha fica em H na
 * chave do tronco.
 */
class PerfilDoTrilhoTest {
	private static final Povoados POVOADOS = new Povoados(42, (x, z) -> false);

	/** Uma linha (ou ramal) pelos vértices, com as alturas presas nas pontas. */
	static Trilho trilho(long semente, Papel papel, Trilho mae, double agulha, double alturaA, double alturaB, double[] fixo, int... xz) {
		List<int[]> v = new ArrayList<>();
		for (int i = 0; i < xz.length; i += 2) {
			v.add(new int[] {xz[i], xz[i + 1]});
		}
		List<Perna> pernas = Roteador.desenhar(v, fixo, 224, 300, semente, 1003, POVOADOS);
		assertNotNull(pernas);
		Povoado a = new Povoado(Povoados.Tipo.CRUZAMENTO, xz[0], xz[1], 0, semente ^ 1);
		Povoado b = new Povoado(Povoados.Tipo.CRUZAMENTO, xz[xz.length - 2], xz[xz.length - 1], 0, semente ^ 2);
		return new Trilho(Roteador.trecho(a, b, semente, pernas), papel, 0, pernas, 3.5, 3.5, mae, agulha, mae == null ? 0 : 1, alturaA, alturaB);
	}

	/** A linha reta de (0, 0) a (6000, 0). */
	static Trilho reta(double alturaA, double alturaB) {
		return trilho(901, Papel.LINHA, null, 0, alturaA, alturaB, null, 0, 0, 6000, 0);
	}

	/** Uma rodovia reta, de norte a sul, em x, de z = −2000 a 2000 (ou girada: de (x0, z0) a (x1, z1)). */
	static Trecho rodovia(long semente, double x0, double z0, double x1, double z1) {
		double l = Math.hypot(x1 - x0, z1 - z0);
		int n = (int) Math.ceil(l / 4) + 1;
		double[] xs = new double[n];
		double[] zs = new double[n];
		double[] s = new double[n];
		for (int i = 0; i < n; i++) {
			double u = (double) i / (n - 1);
			xs[i] = x0 + (x1 - x0) * u;
			zs[i] = z0 + (z1 - z0) * u;
			s[i] = l * u;
		}
		Povoado a = new Povoado(Povoados.Tipo.VILA, (int) x0, (int) z0, 100, semente ^ 7);
		Povoado b = new Povoado(Povoados.Tipo.VILA, (int) x1, (int) z1, 100, semente ^ 9);
		return new Trecho(a, b, semente, xs, zs, s, Via.RODOVIA);
	}

	static PerfilDoTrilho perfil(Greide g, Trecho... rodovias) {
		List<Trecho> lista = List.of(rodovias);
		return new PerfilDoTrilho(g, (x0, z0, x1, z1, folga) -> lista, (x0, z0, x1, z1, folga) -> List.of());
	}

	/**
	 * O perfil com os trilhos e as rodovias dados, dono das cotas do greide, como o do mundo (07/10/2026: a rodovia vai até
	 * o trilho na passagem de nível). Um greide só aceita um dono: cada teste usa um greide novo.
	 */
	static PerfilDoTrilho ligado(Greide g, List<Trilho> trilhos, Trecho... rodovias) {
		List<Trecho> lista = List.of(rodovias);
		PerfilDoTrilho pt = new PerfilDoTrilho(g, (x0, z0, x1, z1, folga) -> lista, (x0, z0, x1, z1, folga) -> trilhos);
		g.ligarCotas(pt::exigencias);
		return pt;
	}

	/**
	 * A passagem de NÍVEL com a cota do trilho (o ajuste do dono de 07/10/2026): a cota é inteira; o trilho fica plano em
	 * cota − EMBUTIDO no trecho plano dele; a rodovia fica plana no greide da cota (o topo do asfalto na cota, sem laje) no
	 * dela; a subida da rodovia nunca passa de 1 em 3, nenhum degrau de mais de meio bloco no topo do asfalto, e longe da
	 * rampa a rodovia é o greide base. Devolve {a maior subida da rodovia perto da passagem, o maior ajuste dela}.
	 */
	static double[] conferirPassagem(Greide g, Trecho r, Perfil p, Passagem pa) {
		Cruzamento c = pa.cruzamento();
		double cota = pa.asfalto();
		assertEquals(Math.rint(cota), cota, 0, "a cota não é inteira");
		double zt = PerfilDoTrilho.planoNoTrilho(c.teta(), r.via().borda);
		for (double s = Math.max(0, c.sTrilho() - zt); s <= c.sTrilho() + zt; s += 0.25) {
			assertEquals(PerfilDoTrilho.lastroNaCota(cota), p.altura(s), 1e-9, "o trilho fora do plano da cota em " + s);
		}
		double zr = PerfilDoTrilho.planoNaRodovia(c.teta(), r.via().borda);
		for (double s = c.sOutro() - zr; s <= c.sOutro() + zr; s += 0.25) {
			double a = g.altura(r, s);
			assertEquals(PerfilDoTrilho.greideNaCota(cota), a, 1e-9, "a rodovia fora da cota em " + s);
			assertEquals(cota, PerfilDoTrilho.degrau(a), 1e-12, "o asfalto fora da cota (ou na laje) em " + s);
		}
		double longe = zr + Greide.ALCANCE_DA_RAMPA + 1;
		double maior = 0;
		double ajuste = 0;
		for (double s = 0; s + 1 <= r.comprimento(); s += 1) {
			double a0 = g.altura(r, s);
			double a1 = g.altura(r, s + 1);
			assertTrue(Math.abs(a1 - a0) <= Greide.INCLINACAO_MAXIMA + 1e-9, "a rodovia sobe mais que 1 em 3 em " + s);
			assertTrue(Math.abs(PerfilDoTrilho.degrau(a1) - PerfilDoTrilho.degrau(a0)) <= 0.5, "um degrau no asfalto em " + s);
			if (Math.abs(s - c.sOutro()) > longe) {
				assertEquals(g.alturaBase(r, s), a0, 1e-12, "a rodovia mexeu longe da passagem, em " + s);
			} else {
				maior = Math.max(maior, Math.abs(a1 - a0));
				ajuste = Math.max(ajuste, Math.abs(a0 - g.alturaBase(r, s)));
			}
		}
		return new double[] {maior, ajuste};
	}

	/** Um chão acidentado: ondas de vários tamanhos. */
	static int acidentado(int x, int z) {
		return 64 + (int) Math.round(25 * Math.sin(x / 210.0) + 12 * Math.sin(x / 47.0 + 1) + 6 * Math.cos(z / 33.0) + 8 * Math.sin((x + z) / 97.0));
	}

	/**
	 * Um chão mais parecido com o do jogo (94% das colunas entre Y 48 e 79, docs/arquitetura/06-o-chao-do-mundo.md): ondas
	 * longas de ±12 e ±8 e morrotes de ±4. É só para a contagem dos tipos; a medida de verdade é o /dd ferrovia perfil.
	 */
	static int suave(int x, int z) {
		return 64 + (int) Math.round(12 * Math.sin(x / 530.0) + 8 * Math.sin(z / 410.0 + 2) + 4 * Math.sin((x - z) / 170.0) + 2 * Math.sin(x / 41.0));
	}

	private static void subidaAte(Perfil p, double sub) {
		for (int i = 0; i + 1 < p.s().length; i++) {
			double d = Math.abs(p.h()[i + 1] - p.h()[i]);
			assertTrue(d <= sub * (p.s()[i + 1] - p.s()[i]) + 1e-9, "subida de " + d + " em " + (p.s()[i + 1] - p.s()[i]) + " blocos");
		}
		for (double s = 0; s + 1 <= p.s()[p.s().length - 1]; s += 1) {
			assertTrue(Math.abs(p.altura(s + 1) - p.altura(s)) <= sub + 1e-9, "subida por bloco em " + s);
		}
	}

	@Test
	void aSubidaNuncaPassaDoLimite() {
		Greide g = new Greide(PerfilDoTrilhoTest::acidentado);
		Trilho linha = trilho(902, Papel.LINHA, null, 0, acidentado(0, 0) + 1, acidentado(6000, 0) + 1, null, 0, 0, 6000, 0);
		subidaAte(perfil(g).perfil(linha), Ferrovias.SUBIDA_LINHA);
		Trilho curva = trilho(903, Papel.LINHA, null, 0, 70, 80, null, 0, 0, 2000, 0, 3500, 1500, 3500, 4000);
		subidaAte(perfil(g).perfil(curva), Ferrovias.SUBIDA_LINHA);
		Trilho ramal = ramal(mae(g), 0);
		subidaAte(perfil(g).perfil(ramal), Ferrovias.SUBIDA_RAMAL);
	}

	/** A linha mãe dos ramais de teste: reta, de (0, 0) a (6000, 0), presa no chão das pontas. */
	static Trilho mae(Greide g) {
		return trilho(904, Papel.LINHA, null, 0, g.chaoEm(0, 0) + 1, g.chaoEm(6000, 0) + 1, null, 0, 0, 6000, 0);
	}

	/** Um ramal saindo da mãe na estação 3000 (+ 'mais'), para o sul, pela corda (a curva da agulha começa no ponto da agulha). */
	static Trilho ramal(Trilho mae, int mais) {
		int ax = 3000 + mais;
		int corte = Roteador.corteNoEixo(Roteador.cordas(224));
		double[] fixo = {Double.NaN, 224, Double.NaN, Double.NaN};
		return trilho(905 + mais, Papel.RAMAL, mae, ax, Double.NaN, 66, fixo, ax, 0, ax + corte, 0, ax + corte + 800, 800, ax + corte + 800, 2200);
	}

	/**
	 * A cota do trilho manda (o ajuste do dono de 07/10/2026): no NÍVEL, o trilho fica plano na cota e a rodovia vai até ela
	 * (conferirPassagem). E, para provar que o teste separa: com a regra de antes (trilhoManda falso), o trilho fica preso no
	 * topo do asfalto da rodovia, que é de meio em meio bloco, e a rodovia não muda.
	 */
	@Test
	void noNivelARodoviaVaiAteOTrilho() {
		int contados = 0;
		double maior = 0;
		double ajuste = 0;
		for (int xr : new int[] {1500, 2400, 3333, 4100}) {
			// o chão sobe devagar (o asfalto base fica com fração, e às vezes na laje)
			Greide g = new Greide((x, z) -> 64 + Math.floorDiv(x + z, 61));
			Trecho r = rodovia(xr, xr, -2000, xr + 300, 2000);
			Trilho linha = reta(g.chaoEm(0, 0) + 1, g.chaoEm(6000, 0) + 1);
			Perfil p = ligado(g, List.of(linha), r).perfil(linha);
			assertEquals(1, p.passagens().size());
			Passagem pa = p.passagens().get(0);
			assertEquals(Tipo.NIVEL, pa.tipo(), "o cruzamento em " + xr);
			double[] m = conferirPassagem(g, r, p, pa);
			maior = Math.max(maior, m[0]);
			ajuste = Math.max(ajuste, m[1]);
			// a regra de antes: o trilho no topo do asfalto base
			Greide antes = new Greide((x, z) -> 64 + Math.floorDiv(x + z, 61));
			PerfilDoTrilho velho = ligado(antes, List.of(linha), r);
			velho.trilhoManda = false;
			Passagem pv = velho.perfil(linha).passagens().get(0);
			assertEquals(Tipo.NIVEL, pv.tipo());
			assertEquals(PerfilDoTrilho.degrau(antes.alturaBase(r, pv.cruzamento().sOutro())), velho.perfil(linha).altura(pv.cruzamento().sTrilho()), 1e-9);
			assertEquals(antes.alturaBase(r, pv.cruzamento().sOutro()), antes.altura(r, pv.cruzamento().sOutro()), 0, "a regra de antes mexeu na rodovia");
			contados++;
		}
		assertEquals(4, contados);
		System.out.printf(Locale.ROOT, "[medida] a rodovia vai até o trilho (4 passagens na subida): a maior subida dela perto da passagem %.3f "
				+ "(o limite, %.3f), o maior ajuste %.2f blocos%n", maior, Greide.INCLINACAO_MAXIMA, ajuste);
	}

	@Test
	void porCimaEPorBaixoComOVao() {
		// a rodovia num vale estreito (50 de largura, 12 de fundo) ao longo dela: o trilho passa por cima
		Greide vale = new Greide((x, z) -> Math.abs(x - 3000) < 25 ? 52 : 64);
		Trecho r = rodovia(31, 3000, -2000, 3000, 2000);
		Perfil p = perfil(vale, r).perfil(reta(65, 65));
		Passagem cima = p.passagens().get(0);
		assertEquals(Tipo.POR_CIMA, cima.tipo());
		double topo = PerfilDoTrilho.degrau(vale.altura(r, cima.cruzamento().sOutro()));
		for (double s = cima.cruzamento().sTrilho() - cima.zona(); s <= cima.cruzamento().sTrilho() + cima.zona(); s += 0.5) {
			assertTrue(p.altura(s) >= topo + PerfilDoTrilho.VAO_POR_CIMA - 1e-9, "o viaduto do trilho baixo demais em " + s);
		}
		assertEquals(Obra.VIADUTO, p.obra(cima.cruzamento().sTrilho()));
		// o trilho numa vala ao longo dele (30 de largura): a rodovia passa nela de ponte, e o trilho passa por baixo
		Greide vala = new Greide((x, z) -> Math.abs(z) < 15 ? 58 : 64);
		Trecho r2 = rodovia(32, 3000, -2000, 3000, 2000);
		Perfil p2 = perfil(vala, r2).perfil(reta(59, 59));
		Passagem baixo = p2.passagens().get(0);
		assertEquals(Tipo.POR_BAIXO, baixo.tipo());
		double asfalto = vala.altura(r2, baixo.cruzamento().sOutro());
		assertTrue(Math.floor(asfalto) - vala.chaoNoMeio(r2, baixo.cruzamento().sOutro()) - 1 > Estrada.VAO_DA_PONTE, "a rodovia não ficou em ponte");
		for (double s = baixo.cruzamento().sTrilho() - baixo.zona(); s <= baixo.cruzamento().sTrilho() + baixo.zona(); s += 0.5) {
			assertTrue(p2.altura(s) <= Math.floor(asfalto) - PerfilDoTrilho.VAO_POR_BAIXO + 1e-9, "o trilho alto demais debaixo da ponte em " + s);
		}
	}

	/**
	 * DOIS TRILHOS NA MESMA RODOVIA, PERTO (a revisão de 08/10/2026): a rampa da cota de um não aperta o vão do outro, e as
	 * duas cotas cabem juntas. Três cenários montados, cada um num greide novo (o RevisaoLombadasTest da revisão):
	 * - POR_CIMA: a rodovia a 65°; o trilho A (mais prioridade) de NÍVEL num dique de 3 blocos (a cota sobe a rodovia), e o
	 *   B (menos) a 45° (θ = 20°: POR_CIMA) a 20, 30 e 40 blocos dele: o viaduto do B vê a rodovia com a rampa do A;
	 * - POR_BAIXO: o B (mais prioridade) num vale de chão 57 debaixo da ponte da rodovia, e o A (menos) a 90° numa vala a
	 *   12, 14, 16 e 18 blocos: a cota do A não encosta no trecho fixo da rodovia em cima do B (a ponte fica);
	 * - as PARALELAS: duas linhas a 9, 12 e 16 blocos, o natural de uma 4 acima do da outra: a de menos prioridade escolhe a
	 *   cota no cone da outra, e a rodovia chega nas duas.
	 * Em cada POR_CIMA e POR_BAIXO, o vão contra a rodovia FINAL (o lastro na zona inteira, a rodovia de 1/4 em 1/4 de bloco
	 * debaixo da seção); no POR_BAIXO, cada coluna da rodovia na faixa do trilho que era ponte continua ponte; em cada NÍVEL,
	 * a rodovia na cota e a rampa de antes (a do ObrasDoTrilho) zero. E, para provar que o teste separa: sem a vista (o trilho
	 * escolhe pelo greide base, o jeito do commit dbc2abc), o vão aperta e a rodovia não chega na cota.
	 */
	@Test
	void doisTrilhosNaMesmaRodoviaPerto() {
		int[] agora = new int[7];
		int[] antes = new int[7];
		for (int vista = 0; vista < 2; vista++) {
			int[] soma = vista == 1 ? agora : antes;
			// POR_CIMA perto da cota
			double fi = Math.toRadians(65);
			double ux = Math.cos(fi);
			double uz = Math.sin(fi);
			for (int dB : new int[] {20, 30, 40}) {
				Greide g = new Greide((x, z) -> Math.abs(z) < 6 ? 67 : 64);
				Trecho r = rodovia(41, 3000 - 2000 * ux, -2000 * uz, 3000 + 2000 * ux, 2000 * uz);
				Trilho a = trilho(9101, Papel.LINHA, null, 0, 68, 68, null, 0, 0, 6000, 0);
				int px = (int) Math.round(3000 + ux * dB);
				int pz = (int) Math.round(uz * dB);
				Trilho b = trilho(9102 + dB, Papel.LINHA, null, 0, 65, 65, null, px - 1500, pz - 1500, px + 1500, pz + 1500);
				somar(soma, conferirDois(g, r, ligadoComVista(g, List.of(a, b), r, vista == 1), a, b));
			}
			// POR_BAIXO perto da cota
			for (int zA : new int[] {-12, -14, -16, -18}) {
				Greide g = new Greide((x, z) -> Math.abs(z) < 8 ? 57 : Math.abs(z - zA) < 3 ? 61 : 64);
				Trecho r = rodovia(43, 3000, -2000, 3000, 2000);
				Trilho b = trilho(9201, Papel.LINHA, null, 0, 58, 58, null, 0, 0, 6000, 0);
				Trilho a = trilho(9202, Papel.LINHA, null, 0, 62, 62, null, 0, zA, 6000, zA);
				somar(soma, conferirDois(g, r, ligadoComVista(g, List.of(a, b), r, vista == 1), b, a));
			}
			// as paralelas
			for (int gap : new int[] {9, 12, 16}) {
				Greide g = new Greide((x, z) -> Math.abs(z - gap) < 3 ? 66 : Math.abs(z) < 3 ? 62 : 64);
				Trecho r = rodovia(45, 3000, -2000, 3000, 2000);
				Trilho a = trilho(9301, Papel.LINHA, null, 0, 63, 63, null, 0, 0, 6000, 0);
				Trilho b = trilho(9302, Papel.LINHA, null, 0, 67, 67, null, 0, gap, 6000, gap);
				somar(soma, conferirDois(g, r, ligadoComVista(g, List.of(a, b), r, vista == 1), a, b));
			}
		}
		System.out.printf(Locale.ROOT, "[medida] dois trilhos na mesma rodovia, perto (10 cenários): agora %d vãos conferidos contra a rodovia final "
				+ "(%d por cima, %d por baixo), %d apertados, %d colunas da ponte em cima do trilho, %d viraram aterro; %d de NÍVEL, %d sem a rodovia "
				+ "na cota (com a rampa de antes); sem a vista (o jeito de antes): %d vãos, %d apertados, %d colunas viraram aterro, %d de NÍVEL, %d sem "
				+ "a rodovia na cota%n", agora[0] + agora[1], agora[0], agora[1], agora[2], agora[3], agora[4], agora[5], agora[6], antes[0] + antes[1],
				antes[2], antes[4], antes[5], antes[6]);
		assertTrue(agora[0] >= 3 && agora[1] >= 4, "o cenário não montou o POR_CIMA e o POR_BAIXO: " + Arrays.toString(agora));
		assertTrue(agora[3] > 0 && agora[5] >= 8, "o cenário não montou a ponte e os NÍVEIS: " + Arrays.toString(agora));
		assertEquals(0, agora[2], "o vão apertado pela rodovia final");
		assertEquals(0, agora[4], "a ponte da rodovia virou aterro em cima do trilho");
		assertEquals(0, agora[6], "a rodovia não chegou na cota (a outra exigência a recusou)");
		assertTrue(antes[2] + antes[4] > 0 && antes[6] > 0, "sem a vista o cenário não aperta nada: o teste não separa " + Arrays.toString(antes));
	}

	/** O perfil ligado ao greide com a vista ligada ou não (sem ela: o trilho escolhe pelo greide base). */
	private static PerfilDoTrilho ligadoComVista(Greide g, List<Trilho> trilhos, Trecho r, boolean vista) {
		PerfilDoTrilho pt = ligado(g, trilhos, r);
		pt.vista = vista;
		return pt;
	}

	private static void somar(int[] soma, int[] parte) {
		for (int i = 0; i < soma.length; i++) {
			soma[i] += parte[i];
		}
	}

	/**
	 * Confere as passagens dos trilhos na rodovia r contra o greide FINAL: {vãos POR_CIMA conferidos, vãos POR_BAIXO
	 * conferidos, vãos apertados, colunas da faixa do POR_BAIXO que eram ponte no base, quantas viraram aterro, passagens de
	 * NÍVEL, NÍVEL sem a rodovia na cota ou com a rampa de antes}.
	 */
	private static int[] conferirDois(Greide g, Trecho r, PerfilDoTrilho pt, Trilho... trilhos) {
		int[] saida = new int[7];
		double borda = r.via().borda;
		for (Trilho t : trilhos) {
			Perfil p = pt.perfil(t);
			for (Passagem pa : p.passagens()) {
				Cruzamento c = pa.cruzamento();
				if (c.trilho()) {
					continue;
				}
				if (pa.tipo() == Tipo.NIVEL) {
					saida[5]++;
					boolean naCota = true;
					double zr = PerfilDoTrilho.planoNaRodovia(c.teta(), borda);
					for (double s = c.sOutro() - zr; s <= c.sOutro() + zr; s += 0.5) {
						naCota &= Math.abs(g.altura(r, s) - PerfilDoTrilho.greideNaCota(pa.asfalto())) <= 1e-9;
					}
					for (int lado : new int[] {-1, 1}) {
						naCota &= Math.abs(ObrasDoTrilho.diferenca(t, p, g, c, lado) - ObrasDoTrilho.EMBUTIDO) <= 1e-6;
					}
					saida[6] += naCota ? 0 : 1;
					continue;
				}
				if (pa.tipo() != Tipo.POR_CIMA && pa.tipo() != Tipo.POR_BAIXO) {
					continue;
				}
				boolean cima = pa.tipo() == Tipo.POR_CIMA;
				saida[cima ? 0 : 1]++;
				double largura = PerfilDoTrilho.larguraNaRodovia(c.teta(), borda);
				double maximo = Double.NEGATIVE_INFINITY;
				double minimo = Double.POSITIVE_INFINITY;
				for (double u = -largura; u <= largura + 1e-9; u += 0.25) {
					double a = g.altura(r, c.sOutro() + u);
					maximo = Math.max(maximo, PerfilDoTrilho.degrau(a));
					minimo = Math.min(minimo, a);
				}
				boolean apertado = false;
				for (double s = c.sTrilho() - pa.zona(); s <= c.sTrilho() + pa.zona(); s += 0.5) {
					double h = p.altura(s);
					apertado |= cima ? h < maximo + PerfilDoTrilho.VAO_POR_CIMA - 1e-9 : h > Math.floor(minimo) - PerfilDoTrilho.VAO_POR_BAIXO + 1e-9;
				}
				saida[2] += apertado ? 1 : 0;
				if (!cima) {
					// a faixa do trilho debaixo da rodovia, coluna a coluna: a ponte do base continua ponte no final (a Estrada)
					double sen = Math.sin(Math.toRadians(c.teta()));
					for (double u = -Ferrovias.MEIA_LARGURA / sen; u <= Ferrovias.MEIA_LARGURA / sen + 1e-9; u += 1) {
						double s = c.sOutro() + u;
						int chao = g.chaoNoMeio(r, s);
						if (Math.floor(g.alturaBase(r, s)) - chao - 1 > Estrada.VAO_DA_PONTE) {
							saida[3]++;
							saida[4] += Math.floor(g.altura(r, s)) - chao - 1 > Estrada.VAO_DA_PONTE ? 0 : 1;
						}
					}
				}
			}
		}
		return saida;
	}

	@Test
	void aPonteEAMesmaDaEstrada() {
		// ⛑ 07/10/2026, a revisão: a ponte é a conta da Estrada.construir, com o asfalto arredondado para baixo. A rodovia
		// sobe devagar (o asfalto fica com fração) e cruza um vale estreito ao longo do trilho (que a mediana do greide
		// apaga): o asfalto em x,5 ou mais, com ⌊asfalto⌋ a 5 blocos do chão cru. Pela fração seria ponte (4,5 > 4); a
		// Estrada faz aterro (4), então o trilho tem de passar no NIVEL, e nunca POR_BAIXO numa vala debaixo do aterro.
		Trecho r = rodovia(81, 3000, -2000, 3000, 2000);
		double sR = Ferrovias.cortes(reta(65, 65).trecho(), r).get(0)[1];
		Greide g = null;
		double a = Double.NaN;
		int chao = 0;
		// a subida de 1 em k (de 8 a 60, com o degrau deslocado de o) e o fundo d do vale: o primeiro que dá o caso
		procura:
		for (int k = 8; k <= 60; k++) {
			for (int o = 0; o < k; o += 3) {
				for (int d = 2; d <= 12; d++) {
					int subida = k;
					int desloca = o;
					int fundo = d;
					Greide tentativa = new Greide((x, z) -> 64 + Math.floorDiv(z + desloca, subida) - (Math.abs(z) < 15 ? fundo : 0));
					// o greide base (o final, pedido antes de ligar as cotas, travaria o greide: crítica 3.2)
					double asfalto = tentativa.alturaBase(r, sR);
					int c = tentativa.chaoNoMeio(r, sR);
					if (Math.floor(asfalto) - c - 1 == Estrada.VAO_DA_PONTE && asfalto - Math.floor(asfalto) >= 0.5) {
						g = tentativa;
						a = asfalto;
						chao = c;
						break procura;
					}
				}
			}
		}
		assertNotNull(g, "nenhum chão de teste com o asfalto em x,5 ou mais e ⌊asfalto⌋ a 5 do chão");
		assertTrue(a - chao - 1 > Estrada.VAO_DA_PONTE, "o caso não separa as duas contas");
		Trilho linha = reta(chao + 1, chao + 1);
		Perfil p = ligado(g, List.of(linha), r).perfil(linha);
		assertEquals(1, p.passagens().size());
		Passagem pa = p.passagens().get(0);
		assertEquals(Tipo.NIVEL, pa.tipo(), "o aterro da Estrada (asfalto " + a + ", chão " + chao + ") virou " + pa.tipo());
		// a cota do trilho (07/10/2026): o trilho plano nela, a rodovia vai até ela, e ali a Estrada não faz ponte
		conferirPassagem(g, r, p, pa);
		assertTrue(Math.floor(PerfilDoTrilho.greideNaCota(pa.asfalto())) - chao - 1 <= Estrada.VAO_DA_PONTE, "a rodovia virou ponte na cota");
		System.out.printf(Locale.ROOT, "[medida] a ponte da Estrada: asfalto %.3f sobre o chão %d, %s%n", a, chao, pa.tipo());
	}

	@Test
	void oTrilhoContraTrilhoFicaCortadoSoNoDeMenosPrioridade() {
		// duas linhas que se cruzam perto de (3000, 0): a de menos prioridade (a semente maior) fica CORTADA ali, e a outra
		// não ganha passagem nenhuma
		Greide g = new Greide((x, z) -> 64);
		Trilho alta = reta(65, 65);
		Trilho baixa = trilho(950, Papel.LINHA, null, 0, 65, 65, null, 3000, -3000, 3000, 3000);
		assertTrue(Desenho.PRIORIDADE.compare(alta, baixa) < 0, "a de semente menor tem de ter mais prioridade");
		PerfilDoTrilho pt = trilhos(g, alta, baixa);
		assertTrue(pt.passagens(alta).isEmpty(), "a linha de mais prioridade ganhou passagem: " + pt.passagens(alta));
		List<double[]> cortes = Ferrovias.cortes(baixa.trecho(), alta.trecho());
		assertEquals(1, cortes.size());
		List<Passagem> passagens = pt.passagens(baixa);
		assertEquals(1, passagens.size());
		Passagem pa = passagens.get(0);
		assertEquals(Tipo.CORTADA, pa.tipo());
		assertTrue(pa.cruzamento().trilho());
		assertEquals(alta.semente(), pa.cruzamento().outro().semente());
		assertEquals(cortes.get(0)[0], pa.cruzamento().sTrilho(), 1e-9);
		assertEquals(3000, pa.cruzamento().sTrilho(), 2);
		assertTrue(Double.isNaN(pa.asfalto()) && pa.zona() > 0);

		// o ramal que cruza a própria mãe a menos de SEGUE_A_MAE + 64 = 80 blocos do começo não conta (a agulha)...
		Trilho perto = trilho(960, Papel.RAMAL, alta, 3000, Double.NaN, 65, null, 2996, -4, 3796, 796, 3796, 2196);
		List<double[]> naAgulha = Ferrovias.cortes(perto.trecho(), alta.trecho());
		assertEquals(1, naAgulha.size());
		assertTrue(naAgulha.get(0)[0] < PerfilDoTrilho.SEGUE_A_MAE + 64, "o ramal de teste cruza a mãe em " + naAgulha.get(0)[0]);
		PerfilDoTrilho ptPerto = trilhos(g, alta, perto);
		assertTrue(ptPerto.passagens(perto).isEmpty(), "a agulha virou passagem: " + ptPerto.passagens(perto));
		assertTrue(ptPerto.passagens(alta).isEmpty(), "a mãe ganhou passagem do filho");
		// ... e o que cruza mais longe conta, e fica CORTADA (o ramal tem menos prioridade que a linha)
		Trilho longe = trilho(961, Papel.RAMAL, alta, 3000, Double.NaN, 65, null, 3000, -200, 3800, 600, 3800, 2000);
		List<double[]> depois = Ferrovias.cortes(longe.trecho(), alta.trecho());
		assertEquals(1, depois.size());
		assertTrue(depois.get(0)[0] >= PerfilDoTrilho.SEGUE_A_MAE + 64, "o ramal de teste cruza a mãe em " + depois.get(0)[0]);
		PerfilDoTrilho ptLonge = trilhos(g, alta, longe);
		List<Passagem> doRamal = ptLonge.passagens(longe);
		assertEquals(1, doRamal.size());
		assertEquals(Tipo.CORTADA, doRamal.get(0).tipo());
		assertEquals(alta.semente(), doRamal.get(0).cruzamento().outro().semente());
		assertEquals(depois.get(0)[0], doRamal.get(0).cruzamento().sTrilho(), 1e-9);
		assertTrue(ptLonge.passagens(alta).isEmpty(), "a linha ganhou passagem do ramal");
	}

	/** O perfil sem rodovias, com só estes trilhos por perto. */
	static PerfilDoTrilho trilhos(Greide g, Trilho... trilhos) {
		List<Trilho> lista = List.of(trilhos);
		return new PerfilDoTrilho(g, (x0, z0, x1, z1, folga) -> List.of(), (x0, z0, x1, z1, folga) -> lista);
	}

	@Test
	void doisPinosQueNaoCabemOSegundoViraCortada() {
		// duas rodovias a 40 blocos uma da outra, a segunda numa crista 6 blocos acima: o trilho não sobe 6 em 40
		Greide g = new Greide((x, z) -> x >= 3030 && x < 3050 ? 70 : 64);
		Trecho a = rodovia(41, 3000, -2000, 3000, 2000);
		Trecho b = rodovia(42, 3040, -2000, 3040, 2000);
		Perfil p = perfil(g, a, b).perfil(reta(65, 65));
		assertEquals(2, p.passagens().size());
		assertEquals(Tipo.NIVEL, p.passagens().get(0).tipo());
		assertEquals(Tipo.CORTADA, p.passagens().get(1).tipo());
		// e a conta da compatibilidade, direto
		List<PerfilDoTrilho.Restricao> aceitas = new ArrayList<>(List.of(new PerfilDoTrilho.Restricao(0, 0, 65, 65)));
		assertTrue(PerfilDoTrilho.compativel(new PerfilDoTrilho.Restricao(40, 40, 66, 66), aceitas, 1.0 / 40));
		assertTrue(!PerfilDoTrilho.compativel(new PerfilDoTrilho.Restricao(40, 40, 66.01, 66.01), aceitas, 1.0 / 40));
		assertTrue(!PerfilDoTrilho.compativel(new PerfilDoTrilho.Restricao(30, 50, 67, Double.POSITIVE_INFINITY), aceitas, 1.0 / 40));
	}

	@Test
	void oCruzamentoMuitoObliquoNaoENivel() {
		// a 12° a rodovia não vira passagem de nível (θ < 25°) nem viaduto (θ < 15°): CORTADA
		Greide g = new Greide((x, z) -> 64);
		double ang = Math.toRadians(12);
		Trecho r = rodovia(51, 3000 - 2000 * Math.cos(ang), -2000 * Math.sin(ang), 3000 + 2000 * Math.cos(ang), 2000 * Math.sin(ang));
		Perfil p = perfil(g, r).perfil(reta(65, 65));
		assertEquals(Tipo.CORTADA, p.passagens().get(0).tipo());
	}

	@Test
	void oMorroViraTunelEOValeViaduto() {
		Greide morro = new Greide((x, z) -> x >= 2000 && x < 2300 ? 104 : 64);
		Perfil p = perfil(morro).perfil(reta(65, 65));
		assertEquals(Obra.TUNEL, p.obra(2150), "o morro de 40 × 300");
		assertEquals(Obra.LEITO, p.obra(500));
		Greide vale = new Greide((x, z) -> x >= 2000 && x < 2300 ? 34 : 64);
		Perfil v = perfil(vale).perfil(reta(65, 65));
		assertEquals(Obra.VIADUTO, v.obra(2150), "o vale de 30 × 300");
		Greide crista = new Greide((x, z) -> x >= 2000 && x < 2020 ? 104 : 64);
		Perfil c = perfil(crista).perfil(reta(65, 65));
		for (double s = 1900; s <= 2100; s += 4) {
			assertTrue(c.obra(s) != Obra.TUNEL, "a crista de uma estação virou túnel em " + s);
		}
		int tuneis = (int) p.obras().stream().filter(o -> o.obra() == Obra.TUNEL).count();
		assertEquals(1, tuneis);
		// as obras cobrem o trilho inteiro, sem buraco
		double fim = 0;
		for (PerfilDoTrilho.TrechoDeObra o : p.obras()) {
			assertEquals(fim, o.s0(), 1e-9);
			fim = o.s1();
		}
		assertEquals(6000, fim, 1e-6);
	}

	@Test
	void oRamalSaiNaAlturaDaLinhaMae() {
		Greide g = new Greide((x, z) -> 64 + x / 100);
		PerfilDoTrilho pt = perfil(g);
		Trilho mae = mae(g);
		Trilho r = ramal(mae, 0);
		Perfil pm = pt.perfil(mae);
		Perfil pr = pt.perfil(r);
		assertEquals(pm.altura(r.agulha()), pr.altura(0), 1e-9, "o ramal sai fora da altura da mãe");
		assertEquals(pm.altura(r.agulha() + PerfilDoTrilho.SEGUE_A_MAE), pr.altura(PerfilDoTrilho.SEGUE_A_MAE), 1e-9);
		// a plataforma é plana
		double l = r.trecho().comprimento();
		for (double s = l - Ferrovias.PLATAFORMA; s <= l; s += 4) {
			assertEquals(pr.altura(l), pr.altura(s), 1e-9, "a plataforma não é plana");
		}
	}

	@Test
	void oPatioEPlano() {
		Greide g = new Greide(PerfilDoTrilhoTest::acidentado);
		Trilho patio = new Trilho(reta(70, 70).trecho(), Papel.PATIO, 1, reta(70, 70).pernas(), 3.5, 3.5, null, 0, 0, 70, 70);
		Perfil p = perfil(g).perfil(patio);
		for (double s = 0; s <= 6000; s += 7) {
			assertEquals(70, p.altura(s), 1e-12);
			assertEquals(Obra.PATIO, p.obra(s));
		}
		assertEquals(1120, PerfilDoTrilho.topo(70));
		assertEquals(1120, PerfilDoTrilho.topo(70.06));
		assertEquals(1122, PerfilDoTrilho.topo(70.07));
	}

	@Test
	void oitoThreadsSemRecursaoEOMesmoValor() throws Exception {
		Greide g = new Greide(PerfilDoTrilhoTest::acidentado);
		PerfilDoTrilho pt = perfil(g, rodovia(61, 1000, -2000, 1000, 2000), rodovia(62, 3500, -2000, 3600, 2000));
		Trilho mae = mae(g);
		Trilho r = ramal(mae, 7);
		ExecutorService exec = Executors.newFixedThreadPool(8);
		try {
			List<Future<double[]>> fs = new ArrayList<>();
			for (int i = 0; i < 8; i++) {
				fs.add(exec.submit(() -> pt.perfil(r).h()));
			}
			double[] primeiro = fs.get(0).get();
			for (Future<double[]> f : fs) {
				assertArrayEquals(primeiro, f.get());
			}
		} finally {
			exec.shutdownNow();
		}
		// e o mesmo valor de uma instância nova, pedida só uma vez
		double[] sozinho = perfil(new Greide(PerfilDoTrilhoTest::acidentado), rodovia(61, 1000, -2000, 1000, 2000),
				rodovia(62, 3500, -2000, 3600, 2000)).perfil(r).h();
		assertArrayEquals(sozinho, pt.perfil(r).h());

		// com as cotas (07/10/2026): 8 threads pedindo a rodovia (o greide final pede o perfil do trilho) e o trilho (que pede o
		// greide base) ao mesmo tempo, sem recursão nem trava, e o mesmo valor de uma instância pedida numa thread só
		Trecho r1 = rodovia(61, 1000, -2000, 1000, 2000);
		Trecho r2 = rodovia(62, 3500, -2000, 3600, 2000);
		Trilho linha = reta(acidentado(0, 0) + 1, acidentado(6000, 0) + 1);
		Greide g2 = new Greide(PerfilDoTrilhoTest::acidentado);
		PerfilDoTrilho ligado = ligado(g2, List.of(linha), r1, r2);
		ExecutorService exec2 = Executors.newFixedThreadPool(8);
		try {
			List<Future<double[]>> fs = new ArrayList<>();
			for (int i = 0; i < 8; i++) {
				int k = i;
				fs.add(exec2.submit(() -> k % 3 == 0 ? ligado.perfil(linha).h() : amostrar(g2, k % 3 == 1 ? r1 : r2)));
			}
			Greide g3 = new Greide(PerfilDoTrilhoTest::acidentado);
			PerfilDoTrilho sozinha = ligado(g3, List.of(linha), r1, r2);
			for (int i = 0; i < 8; i++) {
				double[] esperado = i % 3 == 0 ? sozinha.perfil(linha).h() : amostrar(g3, i % 3 == 1 ? r1 : r2);
				assertArrayEquals(esperado, fs.get(i).get(), "a thread " + i);
			}
		} finally {
			exec2.shutdownNow();
		}
	}

	/**
	 * A ordem de quem pergunta (crítica 3.2): o greide BASE da rodovia nunca muda quando o trilho pergunta; o FINAL (com a cota
	 * da passagem de nível) é o mesmo pedido antes ou depois do perfil do trilho; e ligar as cotas depois de alguém ler o
	 * greide final (ou ligar duas vezes) é recusado.
	 */
	@Test
	void aRodoviaEAMesmaPedidaAntesOuDepoisDoTrilho() {
		Trecho r = rodovia(71, 2500, -2000, 2900, 2000);
		Trilho linha = reta(acidentado(0, 0) + 1, acidentado(6000, 0) + 1);
		Greide antes = new Greide(PerfilDoTrilhoTest::acidentado);
		double[] a = amostrarBase(antes, r);
		Greide depois = new Greide(PerfilDoTrilhoTest::acidentado);
		Perfil p = perfil(depois, r).perfil(linha);
		assertEquals(1, p.passagens().size());
		assertArrayEquals(a, amostrarBase(depois, r), "o greide base da rodovia mudou");
		// o final: a rodovia primeiro, ou o trilho primeiro
		Greide g1 = new Greide(PerfilDoTrilhoTest::acidentado);
		PerfilDoTrilho p1 = ligado(g1, List.of(linha), r);
		double[] f1 = amostrar(g1, r);
		Passagem pa = p1.perfil(linha).passagens().get(0);
		Greide g2 = new Greide(PerfilDoTrilhoTest::acidentado);
		PerfilDoTrilho p2 = ligado(g2, List.of(linha), r);
		assertEquals(pa.tipo(), p2.perfil(linha).passagens().get(0).tipo());
		double[] f2 = amostrar(g2, r);
		assertArrayEquals(f1, f2, "a rodovia depende de quem perguntou primeiro");
		if (pa.tipo() == Tipo.NIVEL) {
			conferirPassagem(g1, r, p1.perfil(linha), pa);
		}
		// ligar tarde, ou duas vezes: recusado
		Greide tarde = new Greide(PerfilDoTrilhoTest::acidentado);
		tarde.altura(r, 100);
		assertThrows(IllegalStateException.class, () -> tarde.ligarCotas(t -> List.of()), "ligou as cotas depois de ler a rodovia");
		assertThrows(IllegalStateException.class, () -> g1.ligarCotas(t -> List.of()), "ligou um segundo dono");
		System.out.printf(Locale.ROOT, "[medida] a passagem no chão acidentado: %s (o asfalto base %.2f, a cota %.0f)%n", pa.tipo(),
				g1.alturaBase(r, pa.cruzamento().sOutro()), pa.asfalto());
	}

	private static double[] amostrar(Greide g, Trecho r) {
		double[] v = new double[(int) (r.comprimento() / 3) + 1];
		for (int i = 0; i < v.length; i++) {
			v[i] = g.altura(r, i * 3);
		}
		return v;
	}

	private static double[] amostrarBase(Greide g, Trecho r) {
		double[] v = new double[(int) (r.comprimento() / 3) + 1];
		for (int i = 0; i < v.length; i++) {
			v[i] = g.alturaBase(r, i * 3);
		}
		return v;
	}

	/**
	 * Os tipos de passagem e as obras na malha de verdade (5 mundos de 49 × 49 km, sem vulcões), num chão de mentira; e quantos
	 * cruzamentos mudaram de tipo com a cota do trilho (07/10/2026), contra a regra de antes (o trilho preso no asfalto) no
	 * mesmo mundo.
	 */
	@Test
	void osTiposNaMalhaDeTeste() {
		int[] tipos = new int[Tipo.values().length];
		int[] tiposAntes = new int[Tipo.values().length];
		int[][] mudaram = new int[Tipo.values().length][Tipo.values().length];
		double[] obras = new double[Obra.values().length];
		int tuneis = 0;
		double km = 0;
		for (long sal : new long[] {11, 22, 33, 44, 55}) {
			Povoados p = new Povoados(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> false);
			Greide g = new Greide(PerfilDoTrilhoTest::suave);
			Ferrovias f = new Ferrovias(p, (x, z) -> g.chaoEm(x, z), Ferrovias.SEM_VULCOES);
			PerfilDoTrilho pt = new PerfilDoTrilho(g, p, f);
			PerfilDoTrilho antes = new PerfilDoTrilho(new Greide(PerfilDoTrilhoTest::suave), p, f);
			antes.trilhoManda = false;
			for (Trilho t : f.trilhosPerto(0, 0, 49152, 49152, 0)) {
				if (t.papel() == Papel.PATIO) {
					continue;
				}
				Perfil perfil = pt.perfil(t);
				subidaAte(perfil, t.papel() == Papel.RAMAL ? Ferrovias.SUBIDA_RAMAL : Ferrovias.SUBIDA_LINHA);
				List<Passagem> velhas = antes.perfil(t).passagens();
				assertEquals(velhas.size(), perfil.passagens().size());
				for (int i = 0; i < velhas.size(); i++) {
					Passagem pa = perfil.passagens().get(i);
					Passagem pv = velhas.get(i);
					assertEquals(pv.cruzamento().sTrilho(), pa.cruzamento().sTrilho(), 1e-9);
					tipos[pa.tipo().ordinal()]++;
					tiposAntes[pv.tipo().ordinal()]++;
					mudaram[pv.tipo().ordinal()][pa.tipo().ordinal()]++;
					if (pa.tipo() == Tipo.NIVEL) {
						assertEquals(PerfilDoTrilho.lastroNaCota(pa.asfalto()), perfil.altura(pa.cruzamento().sTrilho()), 1e-9);
					}
				}
				for (PerfilDoTrilho.TrechoDeObra o : perfil.obras()) {
					obras[o.obra().ordinal()] += o.s1() - o.s0();
					tuneis += o.obra() == Obra.TUNEL ? 1 : 0;
				}
				km += t.trecho().comprimento() / 1000;
			}
		}
		int total = Arrays.stream(tipos).sum();
		StringBuilder trocas = new StringBuilder();
		int trocadas = 0;
		for (Tipo de : Tipo.values()) {
			for (Tipo para : Tipo.values()) {
				int n = mudaram[de.ordinal()][para.ordinal()];
				if (de != para && n > 0) {
					trocadas += n;
					trocas.append(trocas.length() == 0 ? "" : ", ").append(de).append(" para ").append(para).append(' ').append(n);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %.0f km de trilho; %d cruzamentos (%.2f por km): NIVEL %d, POR_CIMA %d, POR_BAIXO %d, CORTADA %d; "
				+ "obras: leito %.1f%%, túnel %.1f%%, viaduto %.1f%%; %.2f túneis por km%n", km, total, total / km, tipos[0], tipos[1], tipos[2], tipos[3],
				100 * obras[0] / (km * 1000), 100 * obras[1] / (km * 1000), 100 * obras[2] / (km * 1000), tuneis / km);
		System.out.printf(Locale.ROOT, "[medida] a cota do trilho contra a regra de antes (o trilho preso no asfalto): antes NIVEL %d, POR_CIMA %d, "
				+ "POR_BAIXO %d, CORTADA %d; %d cruzamentos mudaram de tipo%s%n", tiposAntes[0], tiposAntes[1], tiposAntes[2], tiposAntes[3], trocadas,
				trocadas == 0 ? "" : " (" + trocas + ")");
		assertTrue(total > 20, "só " + total + " cruzamentos");
		assertTrue(tipos[Tipo.NIVEL.ordinal()] >= 0.5 * total, "pouco NIVEL");
	}

	/**
	 * Na chave, a linha fica em H enquanto os dormentes dela tocam os do tronco (⛑ 07/10/2026, a revisão: presa em H só
	 * no ponto da ponta, a linha já subia ou descia a 1 em 40 em cima do tronco, e 35 das 84 pontas ficavam com um degrau
	 * de 2 ou 4 px na junção). Na malha de teste (5 mundos de 49 × 49 km, sem vulcões, o chão suave): de cada ponta de linha, que fica em cima
	 * de um trilho do pátio (o tronco, ou a principal na garganta), a linha andando enquanto passa a menos de 2,5 do eixo
	 * dele (os dormentes de 2,5 blocos se tocam) fica a no máximo 2 px de H (o degrau normal da rampa).
	 */
	@Test
	void aLinhaFicaEmHNaChave() {
		// a conta, direto: a linha fica plana em H nos PONTA_PLANA blocos de cada ponta, mesmo no chão acidentado
		Perfil plana = perfil(new Greide(PerfilDoTrilhoTest::acidentado)).perfil(reta(70, 75));
		for (double s = 0; s <= Ferrovias.PONTA_PLANA; s += 0.5) {
			assertEquals(70, plana.altura(s), 1e-9, "a ponta A fora de H em " + s);
			assertEquals(75, plana.altura(6000 - s), 1e-9, "a ponta B fora de H em " + (6000 - s));
		}
		subidaAte(plana, Ferrovias.SUBIDA_LINHA);
		int pontas = 0;
		int deLado = 0;
		int foraDeH = 0;
		int maior = 0;
		for (long sal : new long[] {11, 22, 33, 44, 55}) {
			Povoados p = new Povoados(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> false);
			Greide g = new Greide(PerfilDoTrilhoTest::suave);
			Ferrovias f = new Ferrovias(p, (x, z) -> g.chaoEm(x, z), Ferrovias.SEM_VULCOES);
			PerfilDoTrilho pt = new PerfilDoTrilho(g, p, f);
			List<Trilho> todos = f.trilhosPerto(0, 0, 49152, 49152, 0);
			List<Trilho> doPatio = todos.stream().filter(t -> t.papel() == Papel.PATIO && t.ordem() <= 1).toList();
			for (Trilho t : todos) {
				if (t.papel() != Papel.LINHA) {
					continue;
				}
				double l = t.trecho().comprimento();
				for (boolean a : new boolean[] {true, false}) {
					double[] q = Povoados.pontoNaEstacao(t.trecho(), a ? 0 : l);
					Trilho base = null;
					for (Trilho o : doPatio) {
						if (Math.abs(Povoados.posicao(o.trecho(), q[0], q[1]).lado()) < 0.5) {
							base = o;
							break;
						}
					}
					if (base == null && (q[0] < 0 || q[0] > 49152 || q[1] < 0 || q[1] > 49152)) {
						// a ponta fora da área: o pátio dela não veio na lista
						continue;
					}
					assertNotNull(base, "a ponta da linha em " + q[0] + "," + q[1] + " fora do pátio");
					pontas++;
					int h = PerfilDoTrilho.topo(base.alturaA());
					int juntos = 0;
					int desta = 0;
					for (double d = 0; d <= l; d += 0.5) {
						double s = a ? d : l - d;
						double[] r = Povoados.pontoNaEstacao(t.trecho(), s);
						if (Math.abs(Povoados.posicao(base.trecho(), r[0], r[1]).lado()) >= 2.5) {
							break;
						}
						desta = Math.max(desta, Math.abs(pt.topoDoTrilho(t, s) - h));
						juntos++;
					}
					// mais de 5 blocos juntos: a chave de lado (na reta e na garganta a linha se afasta do eixo em 2,5)
					deLado += juntos > 10 ? 1 : 0;
					foraDeH += desta > 0 ? 1 : 0;
					maior = Math.max(maior, desta);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a linha na chave: %d pontas (%d de lado), %d fora de H com os dormentes juntos, a maior diferença %d px%n",
				pontas, deLado, foraDeH, maior);
		assertTrue(deLado > 20, "só " + deLado + " chaves de lado");
		assertTrue(maior <= 2, "um degrau de " + maior + " px na junção da linha com o tronco");
	}
}
