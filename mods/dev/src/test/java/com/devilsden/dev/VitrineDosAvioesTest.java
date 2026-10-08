package com.devilsden.dev;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.carros.Carro;
import com.devilsden.carros.DesenhoDoModelo;
import com.devilsden.carros.FamiliaDeAviao;
import com.devilsden.carros.FamiliasDeAviao;
import com.devilsden.carros.Montagem;
import com.devilsden.carros.Pegada;
import com.devilsden.carros.PinturasDeAviao;
import com.devilsden.carros.Postura;

import net.minecraft.core.BlockPos;

/**
 * As cenas da vitrine dos aviões (M4A2a, 08/10/2026), pela conta, sem o jogo: cada seção tem o bloco do meio numa célula dela (a
 * crítica do M4A2, 5), nada fica fora do pátio que a vitrine limpa (a cena no quadro dela, até AR blocos de altura, as células até um
 * bloco abaixo do chão), o caminhão da escada não entra no avião. E o DESENHO (a revisão do M4A2a, pelo DesenhoDoModelo dos testes do
 * Carros: os cantos dos cubos dos .bbmodel que o CarroRenderer mostra): nada entra no chão, nada fica solto fora das caixas da seção,
 * e nenhum par de seções se cruza. O tempo da conta de cada cena (as partes, a pose, os donos) sai no relatório do teste (a medida do
 * M4A2a).
 */
class VitrineDosAvioesTest {
	@Test
	void asCenasDaVitrineCabemEGanhamOBlocoDoMeio() {
		FamiliaDeAviao f = FamiliasDeAviao.porId("jato_medio");
		assertNotNull(f);
		List<String> problemas = new ArrayList<>();
		double y = 64;
		for (int k = 0; k < VitrineDosAvioes.CENAS.length; k++) {
			double cx = 100.5 + k * VitrineDosAvioes.SX;
			double cz = 200.5;
			long t0 = System.nanoTime();
			VitrineDosAvioes.Cena c = VitrineDosAvioes.cena(k, f, cx, y, cz);
			int[] ordens = c.ordens.stream().mapToInt(Integer::intValue).toArray();
			List<Set<Long>> donos = Montagem.donos(c.secoes, ordens);
			double ms = (System.nanoTime() - t0) / 1e6;
			problemas.addAll(cabe(k, c, donos, cx, y, cz));
			int celulas = 0;
			for (Set<Long> d : donos) {
				celulas += d.size();
			}
			System.out.println(String.format(Locale.ROOT, "[vitrine] cena %d (%s): %d seções, %d células, a conta em %.1f ms", k, VitrineDosAvioes.CENAS[k],
					c.secoes.size(), celulas, ms));
		}
		assertEquals(List.of(), problemas);
		// a prova: a cena 1 conferida no quadro da cena do lado (as células fora do quadro), e sem os donos (sem o bloco do meio)
		VitrineDosAvioes.Cena c = VitrineDosAvioes.cena(1, f, 100.5, y, 200.5);
		List<Set<Long>> donos = Montagem.donos(c.secoes, c.ordens.stream().mapToInt(Integer::intValue).toArray());
		assertTrue(!cabe(1, c, donos, 100.5 + VitrineDosAvioes.SX, y, 200.5).isEmpty(), "a prova do quadro");
		List<Set<Long>> vazios = new ArrayList<>();
		for (int i = 0; i < c.secoes.size(); i++) {
			vazios.add(Set.of());
		}
		assertTrue(!cabe(1, c, vazios, 100.5, y, 200.5).isEmpty(), "a prova do bloco do meio");
	}

	/**
	 * A cena cabe no quadro dela (as células de cada seção, as do dono, dentro dos 60 x 72 blocos em volta de cx, cz, de um bloco abaixo
	 * do chão até AR acima), cada seção tem o bloco do meio numa célula dela, e o caminhão da escada não entra no avião?
	 */
	private static List<String> cabe(int k, VitrineDosAvioes.Cena c, List<Set<Long>> donos, double cx, double y, double cz) {
		List<String> problemas = new ArrayList<>();
		Set<Long> doAviao = new HashSet<>();
		for (int i = 0; i < c.secoes.size(); i++) {
			Carro s = c.secoes.get(i);
			boolean meio = false;
			for (long q : donos.get(i)) {
				int x = BlockPos.getX(q);
				int z = BlockPos.getZ(q);
				int cy = BlockPos.getY(q);
				meio |= x == s.mestreX() && z == s.mestreZ();
				if (Math.abs(x + 0.5 - cx) > VitrineDosAvioes.SX / 2.0 || Math.abs(z + 0.5 - cz) > VitrineDosAvioes.SZ / 2.0) {
					problemas.add(k + " " + s.tipo() + ": a célula " + x + "," + z + " fora do quadro da cena");
					break;
				}
				if (cy < y - 1 || cy > y + VitrineDosAvioes.AR) {
					problemas.add(k + " " + s.tipo() + ": a célula na altura " + cy);
					break;
				}
				doAviao.add(q);
			}
			if (!meio || !Pegada.temMeio(s)) {
				problemas.add(k + " " + s.tipo() + ": sem o bloco do meio");
			}
		}
		for (Carro v : c.veiculos) {
			if (!Pegada.temMeio(v)) {
				problemas.add(k + " " + v.tipo() + ": sem o bloco do meio");
			}
			for (Pegada.Celula cel : Pegada.celulas(v)) {
				if (doAviao.contains(Montagem.chave(cel.x(), cel.y(), cel.z()))) {
					problemas.add(k + " " + v.tipo() + ": entra no avião em " + cel);
					break;
				}
			}
		}
		return problemas;
	}

	/**
	 * A ferrugem das cenas (⛑ 08/10/2026, o desgaste refeito): as fixas (VitrineDosAvioes.FERRUGEM_DAS_CENAS: o parado pouca, média e
	 * muita, o partido no destroço, o queimado), o destroçado no destroço, os outros parados (de 1 a 3: a pesada só nos destroços), e a
	 * cor do queimado sem laranja (a desbotada pelo calor).
	 */
	@Test
	void aFerrugemDeCadaCena() {
		FamiliaDeAviao f = FamiliasDeAviao.porId("jato_medio");
		List<String> problemas = new ArrayList<>();
		for (int k = 0; k < VitrineDosAvioes.CENAS.length; k++) {
			problemas.addAll(ferrugem(k, VitrineDosAvioes.cena(k, f, 100.5 + k * VitrineDosAvioes.SX, 64, 200.5), VitrineDosAvioes.FERRUGEM_DAS_CENAS[k]));
		}
		assertEquals(List.of(), problemas);
		// a prova: a cena 1 (a média) conferida com a ferrugem da cena 2 (a muita)
		assertTrue(!ferrugem(1, VitrineDosAvioes.cena(1, f, 100.5, 64, 200.5), VitrineDosAvioes.FERRUGEM_DAS_CENAS[2]).isEmpty(), "a prova da ferrugem");
	}

	private static List<String> ferrugem(int k, VitrineDosAvioes.Cena c, int pedida) {
		List<String> p = new ArrayList<>();
		for (Carro s : c.secoes) {
			int f = s.ferrugem();
			boolean certa = pedida > 0 ? f == pedida : k == 6 ? f == PinturasDeAviao.DESTROCO : f >= 1 && f <= 3;
			if (!certa) {
				p.add(k + " " + s.tipo() + ": a ferrugem " + f + " (a cena pede " + (pedida > 0 ? pedida : k == 6 ? "o destroço" : "o parado") + ")");
				break;
			}
			int r = (s.cor() >> 16) & 255;
			int g = (s.cor() >> 8) & 255;
			int b = s.cor() & 255;
			if (f == PinturasDeAviao.QUEIMADO && r >= 60 && r * 10 >= 14 * g && g * 10 >= 11 * b) {
				p.add(k + " " + s.tipo() + ": o queimado laranja " + Integer.toHexString(s.cor()));
				break;
			}
		}
		return p;
	}

	/**
	 * O quanto o desenho pode entrar no chão (blocos, 1 px): as guardas da pose (as caixas) seguem o desenho a ~0,5 px, e a seção solta do
	 * destroçado fica VitrineDosAvioes.ENTERRADA abaixo do chão.
	 */
	static final double ABAIXO = 0.06;
	/**
	 * O quanto o desenho de um ACESSÓRIO pode sair das caixas da colisão da seção (blocos: o toco do trem que entra na asa, as
	 * carenagens debaixo da asa). O acessório sem caixa (o trem quebrado de antes, o escorregador) fica solto no ar quando a seção gira;
	 * as formas amassadas e as peças da seção (a carenagem aberta, a antena) são do corpo dela e não contam.
	 */
	static final double FORA = 0.5;

	/** O pior de cada medida da cena (o relatório): {o mais fundo do desenho, o mais fora das caixas, a maior entrada entre seções}. */
	private static final double[] PIOR = new double[3];

	/** Os cantos do desenho das seções que entram no chão mais que ABAIXO. */
	private static List<String> noChao(int k, List<Carro> secoes, double chao) {
		List<String> p = new ArrayList<>();
		for (Carro s : secoes) {
			for (DesenhoDoModelo.Canto c : DesenhoDoModelo.cantosDesenhados(s)) {
				double f = c.p()[1] - chao;
				PIOR[0] = Math.min(PIOR[0], f);
				if (f < -ABAIXO) {
					p.add(k + " " + s.tipo() + "/" + c.cubo() + ": " + String.format(Locale.ROOT, "%.3f", f) + " do chão");
					break;
				}
			}
		}
		return p;
	}

	/** Os pontos do desenho dos acessórios de cada seção que saem das caixas da colisão dela (no espaço dela) mais que FORA: o solto. */
	private static List<String> soltos(int k, List<Carro> secoes) {
		List<String> p = new ArrayList<>();
		for (Carro s : secoes) {
			double[] lo = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
			double[] hi = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
			for (double[] b : s.tipo().caixas(s.rodas(), s.amassado(), s.extras())) {
				for (int i = 0; i < 3; i++) {
					lo[i] = Math.min(lo[i], b[i]);
					hi[i] = Math.max(hi[i], b[i + 3]);
				}
			}
			Postura.Matriz m = Postura.matriz(s);
			for (DesenhoDoModelo.Canto c : DesenhoDoModelo.cantosDesenhados(s)) {
				if (!c.acessorio()) {
					continue;
				}
				double[] q = m.noModelo(c.p()[0] - s.x(), c.p()[1] - s.chao(), c.p()[2] - s.z());
				double fora = 0;
				for (int i = 0; i < 3; i++) {
					fora = Math.max(fora, Math.max(lo[i] - q[i], q[i] - hi[i]));
				}
				PIOR[1] = Math.max(PIOR[1], fora);
				if (fora > FORA) {
					p.add(k + " " + s.tipo() + "/" + c.cubo() + ": " + String.format(Locale.ROOT, "%.2f", fora) + " fora das caixas da seção");
					break;
				}
			}
		}
		return p;
	}

	/** Os pares de seções da cena cujas caixas se cruzam (mais que 0,02 px: as vizinhas do mesmo avião só se encostam na junta). */
	private static List<String> cruzadas(int k, List<Carro> secoes) {
		List<String> p = new ArrayList<>();
		List<List<DesenhoDoModelo.Caixa3>> caixas = new ArrayList<>();
		for (Carro s : secoes) {
			caixas.add(DesenhoDoModelo.caixas(s));
		}
		for (int i = 0; i < secoes.size(); i++) {
			for (int j = i + 1; j < secoes.size(); j++) {
				double d = DesenhoDoModelo.penetracao(caixas.get(i), caixas.get(j));
				PIOR[2] = Math.max(PIOR[2], d);
				if (d > 0.02 / 16) {
					p.add(k + " " + secoes.get(i).tipo() + " e " + secoes.get(j).tipo() + ": " + String.format(Locale.ROOT, "%.3f", d) + " uma na outra");
				}
			}
		}
		return p;
	}

	@Test
	void nadaDoDesenhoEntraNoChaoNemFicaSoltoEAsSecoesNaoSeCruzam() {
		// a revisão do M4A2a: no destroçado, as seções soltas se atravessavam (a deriva no profundor 0,93 m) e o trem quebrado da seção
		// girada ficava no ar (1,1 a 1,7 m acima das caixas dela) ou dentro do chão; no de nariz no chão, no partido e no queimado, a
		// boca das naceles e as rodas quebradas entravam no chão (0,3 a 0,4 m). Agora, em toda cena: nenhum ponto do desenho (o
		// contorno do opaco de cada face dos .bbmodel, o que o CarroRenderer mostra) entra no chão mais que ABAIXO, nenhum acessório sai
		// das caixas da seção mais que FORA, e nenhum par de seções se cruza
		FamiliaDeAviao f = FamiliasDeAviao.porId("jato_medio");
		List<String> problemas = new ArrayList<>();
		double y = 64;
		for (int k = 0; k < VitrineDosAvioes.CENAS.length; k++) {
			VitrineDosAvioes.Cena c = VitrineDosAvioes.cena(k, f, 100.5 + k * VitrineDosAvioes.SX, y, 200.5);
			java.util.Arrays.fill(PIOR, 0);
			problemas.addAll(noChao(k, c.secoes, y));
			problemas.addAll(soltos(k, c.secoes));
			problemas.addAll(cruzadas(k, c.secoes));
			System.out.println(String.format(Locale.ROOT, "[vitrine] cena %d: o desenho a %.3f do chão, os acessórios até %.2f fora das caixas, as seções"
					+ " %.3f uma na outra", k, PIOR[0], PIOR[1], PIOR[2]));
		}
		assertEquals(List.of(), problemas);
		// as provas: o nariz no chão 0,3 bloco mais baixo, o escorregador ligado (o desenho dele não tem caixa) e duas seções no mesmo
		// lugar
		VitrineDosAvioes.Cena nariz = VitrineDosAvioes.cena(4, f, 100.5, y, 200.5);
		List<Carro> baixas = new ArrayList<>();
		for (Carro s : nariz.secoes) {
			baixas.add(s.comLugar(s.x(), s.z(), s.chao() - 0.3));
		}
		assertTrue(!noChao(4, baixas, y).isEmpty(), "a prova do chão");
		Carro bico = nariz.secoes.get(0);
		Carro comEscorregador = new Carro(bico.tipo(), bico.x(), bico.z(), bico.chao(), bico.rumo(), bico.inclinacao(), bico.rolagem(), bico.apoio(),
				bico.cor(), bico.cor2(), bico.ferrugem(), bico.vidro(), bico.rodas(), bico.portaAberta(), bico.portaFaltando(), bico.amassado(),
				bico.extras() | bico.tipo().bit("escorregador"), 0, 0);
		assertTrue(!soltos(4, List.of(comEscorregador)).isEmpty(), "a prova do solto");
		VitrineDosAvioes.Cena destrocado = VitrineDosAvioes.cena(6, f, 100.5, y, 200.5);
		Carro uma = destrocado.secoes.get(0);
		assertTrue(!cruzadas(6, List.of(uma, uma.comLugar(uma.x() + 0.5, uma.z(), uma.chao()))).isEmpty(), "a prova das seções cruzadas");
	}

	@Test
	void aContaDeUmAviao() {
		// a medida do M4A2a: o tempo da conta de um avião (as partes, o Carro de cada seção e o dono de cada célula), depois do
		// aquecimento (o primeiro avião carrega as classes); sai no relatório do teste
		FamiliaDeAviao f = FamiliasDeAviao.porId("jato_medio");
		for (int n : f.comprimentos()) {
			for (int vez = 0; vez < 30; vez++) {
				conta(f, n, vez);
			}
			long t0 = System.nanoTime();
			int celulas = 0;
			for (int vez = 0; vez < 200; vez++) {
				celulas += conta(f, n, 1000 + vez);
			}
			double ms = (System.nanoTime() - t0) / 1e6 / 200;
			System.out.println(String.format(Locale.ROOT, "[conta] %d tonéis: %.2f ms por avião (%d células em média)", n, ms, celulas / 200));
			assertTrue(ms < 200, "a conta de um avião: " + ms + " ms");
		}
	}

	private static int conta(FamiliaDeAviao f, int n, long semente) {
		Montagem.Pose pose = new Montagem.Pose(100.3 + semente, 64, -50.7, (semente * 37) % 360, 0, 0);
		List<Montagem.Parte> partes = Montagem.partes(f, n, true, semente);
		List<Carro> secoes = new ArrayList<>();
		int[] ordens = new int[partes.size()];
		for (int i = 0; i < partes.size(); i++) {
			secoes.add(Montagem.carro(partes.get(i), pose, Montagem.Acabamento.simples(0xD8D6CE, -1, 0, 1, 0), semente));
			ordens[i] = partes.get(i).ordem();
		}
		int c = 0;
		for (Set<Long> d : Montagem.donos(secoes, ordens)) {
			c += d.size();
		}
		return c;
	}
}
