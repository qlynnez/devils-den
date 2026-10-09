package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.Paleteiras.Paleteira;
import com.devilsden.carros.Trens.Caixa;
import com.devilsden.ruinas.cidade.Logistica;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoTerminal;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * AS PALETEIRAS E OS PALLETS NO MUNDO (o ajuste do M4A1, 07/10/2026; Paleteiras e, nas Ruínas, Logistica): nos terminais de carga e
 * nos mercados das metrópoles dos mundos de teste do ComposicoesTest, confere o contrato e imprime as medidas ([medida], em
 * docs/arquitetura/09-os-carros.md e 10-a-ferrovia.md):
 * - cada paleteira fica no lote dela, onde o desenho não tem nada de pé (nem pallet, nem parede), em cima do chão inteiro (no cais,
 *   da laje), fora das pilhas de contêineres, e não encosta nos trens, nas máquinas, nos caminhões das docas, nos carros das vagas
 *   nem nas outras paleteiras; a coluna do meio dela tem uma célula (o bloco que desenha), e a tombada não tem o pallet nos garfos;
 * - nenhum pallet numa pilha de contêineres, nem debaixo de um veículo (os trens, as máquinas, os caminhões: célula a célula), e o
 *   do cais nunca na fileira de fora (junto do vagão);
 * - as contagens por lugar; a ordem dos chunks não muda nada.
 */
class PaleteirasTest {
	private static final long[] SAIS = {11, 33};
	private static final List<Rodovias> MUNDOS = new ArrayList<>();
	private static final List<PlantaDoTerminal> TERMINAIS = new ArrayList<>();
	private static final List<Rodovias> DO_TERMINAL = new ArrayList<>();
	private static final List<List<Paleteira>> PALETEIRAS = new ArrayList<>();
	/** Os mercados das metrópoles: o prédio, o desenho e as paleteiras. */
	private record Mercado(Predio p, Volume v, List<Paleteira> paleteiras) {
	}

	private static final List<Mercado> MERCADOS = new ArrayList<>();

	/** Solta os mundos, os terminais e os mercados no fim (a classe fica carregada até o fim dos testes do mod; a integração do M4A2). */
	@AfterAll
	static void soltar() {
		MUNDOS.clear();
		TERMINAIS.clear();
		DO_TERMINAL.clear();
		PALETEIRAS.clear();
		MERCADOS.clear();
		Paleteiras.esquecer();
	}

	@BeforeAll
	static void medir() {
		for (long sal : SAIS) {
			Rodovias r = ComposicoesTest.mundo(sal);
			MUNDOS.add(r);
			for (int cx = 0; cx < 16; cx++) {
				for (int cz = 0; cz < 16; cz++) {
					Povoado m = r.povoados().metropoleDaCelula(cx, cz);
					if (m == null) {
						continue;
					}
					PlantaDoTerminal p = r.plantaDoTerminal(m);
					if (p != null && TERMINAIS.size() < 40) {
						TERMINAIS.add(p);
						DO_TERMINAL.add(r);
						PALETEIRAS.add(Paleteiras.doTerminalSemGuardar(r, p));
					}
					if (MERCADOS.size() < 60) {
						PlantaDaMetropole pm = r.plantaDaMetropole(m);
						for (Predio q : pm.predios()) {
							if (q.tipo() == Predio.Tipo.MERCADO && MERCADOS.size() < 60) {
								Volume v = r.volume(q, pm.explosoes());
								MERCADOS.add(new Mercado(q, v, Paleteiras.doMercadoSemGuardar(q, v)));
							}
						}
					}
				}
			}
		}
		assertTrue(TERMINAIS.size() >= 10 && MERCADOS.size() >= 10, "os lugares de teste: " + TERMINAIS.size() + " terminais, " + MERCADOS.size()
				+ " mercados");
	}

	@Test
	void aPaleteiraCabeNoLoteENaoEncostaEmNada() {
		int n = 0;
		int perto = 0;
		Map<String, Integer> porLote = new TreeMap<>();
		Map<String, Integer> comPallet = new TreeMap<>();
		for (int i = 0; i < TERMINAIS.size(); i++) {
			PlantaDoTerminal p = TERMINAIS.get(i);
			Rodovias r = DO_TERMINAL.get(i);
			List<Caixa> outros = new ArrayList<>();
			for (NaFerrovia v : Composicoes.doLugar(r, p)) {
				outros.add(Trens.caixa(v.carro()));
			}
			for (Predio lote : p.predios()) {
				Volume v = r.volume(lote, p.explosoes());
				for (Carro c : Vagas.doPredio(lote, () -> v)) {
					outros.add(Trens.caixa(c));
				}
			}
			List<Caixa> delas = new ArrayList<>();
			for (Paleteira pa : PALETEIRAS.get(i)) {
				conferir(pa, r.volume(pa.lote(), p.explosoes()), PlantaDoTerminal.pilhasDoLote(pa.lote(), null), outros, delas);
				porLote.merge(pa.lote().tipo().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
				comPallet.merge((pa.carro().extras() & TipoDeCarro.PALETEIRA.bit("pallet")) != 0 ? "com_pallet" : "sem", 1, Integer::sum);
				perto += pertoDeUmPallet(pa, r.volume(pa.lote(), p.explosoes())) ? 1 : 0;
				n++;
			}
		}
		int noMercado = 0;
		int mercadosCom = 0;
		for (Mercado m : MERCADOS) {
			List<Caixa> outros = new ArrayList<>();
			for (Carro c : Vagas.doPredio(m.p(), m::v)) {
				outros.add(Trens.caixa(c));
			}
			List<Caixa> delas = new ArrayList<>();
			for (Paleteira pa : m.paleteiras()) {
				conferir(pa, m.v(), List.of(), outros, delas);
				perto += pertoDeUmPallet(pa, m.v()) ? 1 : 0;
				noMercado++;
			}
			mercadosCom += m.paleteiras().isEmpty() ? 0 : 1;
		}
		System.out.printf(Locale.ROOT, "[medida] paleteiras: %d em %d terminais %s (%s), %d em %d de %d mercados; %d ao lado de um pallet%n", n,
				TERMINAIS.size(), porLote, comPallet, noMercado, mercadosCom, MERCADOS.size(), perto);
		assertTrue(n > TERMINAIS.size(), "as paleteiras dos terminais: " + n);
		assertTrue(mercadosCom > 0 && mercadosCom < MERCADOS.size(), "nem todo mercado: " + mercadosCom + " de " + MERCADOS.size());
		assertTrue(perto > (n + noMercado) / 2, "a maioria ao lado de um pallet: " + perto);
	}

	private static void conferir(Paleteira pa, Volume v, List<PlantaDoTerminal.Pilha> pilhas, List<Caixa> outros, List<Caixa> delas) {
		Carro c = pa.carro();
		Predio lote = pa.lote();
		Caixa k = Paleteiras.caixa(c);
		// o bloco do meio (o que desenha) tem onde entrar: sem célula na coluna do meio, só os pedaços invisíveis
		assertTrue(Pegada.temMeio(c), "a paleteira" + (c.deRodas() ? "" : " tombada") + " sem célula na coluna do meio (invisível), no lote "
				+ lote.tipo() + ", o chão " + c.chao());
		// tombada, sem o pallet nos garfos (o de 1,2 m passa da seção de 0,56 m e entraria no chão)
		assertFalse(!c.deRodas() && (c.extras() & TipoDeCarro.PALETEIRA.bit("pallet")) != 0, "a paleteira tombada com o pallet nos garfos");
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			int x = cel.x() - lote.x0();
			int y = cel.y() - lote.piso();
			int z = cel.z() - lote.z0();
			assertTrue(x >= 0 && z >= 0 && x < v.largura && z < v.profundidade, "a paleteira fora do lote " + lote);
			assertFalse(v.em(x, y, z).solida(), "a paleteira dentro de " + v.em(x, y, z) + " no lote " + lote.tipo());
			for (PlantaDoTerminal.Pilha ph : pilhas) {
				assertFalse(cel.x() >= ph.x0() && cel.x() <= ph.x1() && cel.z() >= ph.z0() && cel.z() <= ph.z1(), "a paleteira numa pilha");
			}
		}
		for (Caixa o : outros) {
			assertFalse(k.cruza(o, Paleteiras.FOLGA - 1e-6), "a paleteira encosta num veículo no lote " + lote.tipo());
		}
		for (Caixa o : delas) {
			assertFalse(k.cruza(o, Paleteiras.FOLGA - 1e-6), "duas paleteiras encostadas");
		}
		delas.add(k);
	}

	private static boolean pertoDeUmPallet(Paleteira pa, Volume v) {
		for (int[] p : Paleteiras.pallets(pa.lote(), v)) {
			if (Math.hypot(p[0] + 0.5 - pa.carro().x(), p[1] + 0.5 - pa.carro().z()) < 2.8) {
				return true;
			}
		}
		return false;
	}

	@Test
	void nenhumPalletNumaPilhaNemDebaixoDeUmVeiculo() {
		int pallets = 0;
		int noCais = 0;
		Map<String, Integer> formas = new TreeMap<>();
		Map<String, Integer> porLote = new TreeMap<>();
		int lotes = 0;
		for (int i = 0; i < TERMINAIS.size(); i++) {
			PlantaDoTerminal p = TERMINAIS.get(i);
			Rodovias r = DO_TERMINAL.get(i);
			// as células de todos os veículos do lugar (os trens, as máquinas, os caminhões das docas, as paleteiras)
			Set<Long> ocupadas = new HashSet<>();
			List<Carro> veiculos = new ArrayList<>();
			for (NaFerrovia v : Composicoes.doLugar(r, p)) {
				veiculos.add(v.carro());
			}
			for (Paleteira pa : PALETEIRAS.get(i)) {
				veiculos.add(pa.carro());
			}
			for (Predio lote : p.predios()) {
				veiculos.addAll(Vagas.doPredio(lote, () -> r.volume(lote, p.explosoes())));
			}
			for (Carro c : veiculos) {
				for (Pegada.Celula cel : Pegada.celulas(c)) {
					ocupadas.add(chave(cel.x(), cel.y(), cel.z()));
				}
			}
			// a fileira de fora do cais de cada armazém (a do lado do trilho)
			Set<Long> foraDoCais = new HashSet<>();
			for (PlantaDoTerminal.Doca d : p.docas()) {
				int[] q = d.deque();
				int[] passo = {d.rumoDoTrilho() == 1 ? 1 : d.rumoDoTrilho() == 3 ? -1 : 0, d.rumoDoTrilho() == 2 ? 1 : d.rumoDoTrilho() == 0 ? -1 : 0};
				for (int x = q[0]; x <= q[2]; x++) {
					for (int z = q[1]; z <= q[3]; z++) {
						if (!(x + passo[0] >= q[0] && x + passo[0] <= q[2] && z + passo[1] >= q[1] && z + passo[1] <= q[3])) {
							foraDoCais.add(chave(x, 0, z));
						}
					}
				}
			}
			for (Predio lote : p.predios()) {
				Volume v = r.volume(lote, p.explosoes());
				List<PlantaDoTerminal.Pilha> pilhas = PlantaDoTerminal.pilhasDoLote(lote, null);
				int deste = 0;
				for (int[] c : Paleteiras.pallets(lote, v)) {
					Peca peca = v.em(c[0] - lote.x0(), 1, c[1] - lote.z0());
					for (PlantaDoTerminal.Pilha ph : pilhas) {
						assertFalse(c[0] >= ph.x0() && c[0] <= ph.x1() && c[1] >= ph.z0() && c[1] <= ph.z1(), "um pallet numa pilha de contêineres");
					}
					assertFalse(ocupadas.contains(chave(c[0], lote.piso() + 1, c[1])), "um pallet debaixo de um veículo no lote " + lote.tipo());
					if (peca == Peca.PALLET_NA_LAJE) {
						assertFalse(foraDoCais.contains(chave(c[0], 0, c[1])), "um pallet na fileira do cais junto do trilho");
						noCais++;
					}
					formas.merge(Logistica.forma(peca, lote.semente(), c[0], lote.piso() + 1, c[1]).name().toLowerCase(Locale.ROOT), 1, Integer::sum);
					deste++;
					pallets++;
				}
				porLote.merge(lote.tipo().name().toLowerCase(Locale.ROOT), deste, Integer::sum);
				lotes++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] pallets: %d em %d lotes de %d terminais (por tipo de lote %s), %d no cais; as formas %s%n", pallets, lotes,
				TERMINAIS.size(), porLote, noCais, formas);
		assertTrue(pallets > 0 && noCais > 0, "os pallets dos terminais");
	}

	private static long chave(int x, int y, int z) {
		return ((long) x << 38) ^ ((long) (y & 0xFFF) << 26) ^ (z & 0x3FFFFFFL);
	}

	@Test
	void aOrdemDosChunksNaoMudaNada() {
		// outro mundo (o mesmo sal), o guardado esquecido, as paleteiras pedidas chunk a chunk (do terminal com mais paleteiras)
		int i0 = 0;
		for (int i = 0; i < TERMINAIS.size(); i++) {
			if (DO_TERMINAL.get(i) == MUNDOS.get(0) && PALETEIRAS.get(i).size() > PALETEIRAS.get(i0).size()) {
				i0 = i;
			}
		}
		PlantaDoTerminal p0 = TERMINAIS.get(i0);
		Paleteiras.esquecer();
		Composicoes.esquecer();
		Rodovias r = ComposicoesTest.mundo(SAIS[0]);
		PlantaDoTerminal p = r.plantaDoTerminal(p0.terminal().metropole());
		Set<Carro> achados = new HashSet<>();
		for (Predio lote : p.predios()) {
			for (int cx = Math.floorDiv(lote.x1(), 16); cx >= Math.floorDiv(lote.x0(), 16); cx--) {
				for (int cz = Math.floorDiv(lote.z0(), 16); cz <= Math.floorDiv(lote.z1(), 16); cz++) {
					for (Paleteira pa : Paleteiras.dosTerminaisPerto(r, cx * 16, cz * 16, cx * 16 + 15, cz * 16 + 15)) {
						if (p.predios().contains(pa.lote())) {
							achados.add(pa.carro());
						}
					}
				}
			}
		}
		Set<Carro> esperados = new HashSet<>();
		for (Paleteira pa : PALETEIRAS.get(i0)) {
			esperados.add(pa.carro());
		}
		assertFalse(esperados.isEmpty(), "um terminal sem paleteira");
		assertEquals(esperados, achados, "outras paleteiras noutra ordem");
	}
}
