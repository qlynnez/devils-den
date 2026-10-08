package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import com.devilsden.carros.Trens.Caixa;
import com.devilsden.ruinas.cidade.Logistica;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.PlantaDoTerminal;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * AS PALETEIRAS (o ajuste do M4A1, 07/10/2026; o dono: "as paleteiras e os blocos de pallet, já que ambos estão ligados à
 * logística [...] a paleteira pode ser considerada um veículo"). A transpaleteira manual (PALETEIRA, 1,6 x 0,56 m, o timão de
 * 1,2 m), largada onde a carga parou: nos terminais de carga (no armazém, no cais, no pátio de manobra, nos corredores do pátio de
 * carga) e, menos, nos mercados (o estoque, a porta de carga). Conta pura, no nível 3 (lê o desenho dos lotes, o Volume, que já tem
 * os pallets: Logistica, das Ruínas). Proposta do agente:
 * <ul>
 * <li>QUANTAS: em cada ARMAZEM, nenhuma (35%), uma (40%) ou duas (25%); em cada PATIO_DE_CARGA e PORTICO, uma em NO_PATIO; em cada
 * MERCADO, uma em NO_MERCADO (e duas em 15% desses). Pelo sorteio do lote (SAL), nada com cara de padrão.</li>
 * <li>ONDE: em PERTO_DO_PALLET das vezes, ao lado de um pallet do lote (de 1,6 a 2,2 blocos dele, os garfos virados para ele, um
 * pouco torta: a carga que parou ali); senão, num lugar livre qualquer do lote. No cais, em cima do deque (o topo da laje).</li>
 * <li>COMO: o pallet nos garfos em COM_PALLET (e, nesses, a carga: as caixas ou os sacos, em COM_CARGA); tombada de lado em
 * TOMBADA, e essa sem o pallet (o de 1,2 m é mais largo que a seção de 0,56 m e entraria no chão); a pintura e a ferrugem dos
 * veículos de serviço (NoAeroporto.veiculo).</li>
 * <li>O BLOCO DO MEIO: a coluna do meio sempre com uma célula (NoAeroporto.comMeio: a tombada e a do cais deslizam até meio
 * bloco); sem ela, o Estacionar não tinha onde pôr o bloco que desenha, e a paleteira virava só a colisão invisível.</li>
 * <li>NADA SE ENCOSTA: os blocos dela ficam no lote, onde o desenho não tem nada de pé (as paredes, os pallets, os baús, as pilhas
 * de contêineres), em cima do chão inteiro (no cais, em cima da laje); o retângulo (com o pallet dos garfos) a FOLGA dos trens e
 * das máquinas do terminal (Composicoes), dos caminhões e dos carros das vagas (Vagas) e das outras paleteiras.</li>
 * </ul>
 * Tudo é guardado pela semente do lugar (o terminal: a da metrópole; o mercado: a do prédio), "get, calcular fora, putIfAbsent":
 * a ordem dos chunks não muda nada.
 */
public final class Paleteiras {
	static final long SAL = 0xCA77_0012L;
	static final double[] POR_ARMAZEM = {0.35, 0.75};
	static final double NO_PATIO = 0.35;
	static final double NO_MERCADO = 0.45;
	static final double DUAS_NO_MERCADO = 0.15;
	static final double PERTO_DO_PALLET = 0.8;
	static final double COM_PALLET = 0.4;
	static final double COM_CARGA = 0.5;
	static final double TOMBADA = 0.12;
	/** A folga entre os retângulos (a do Composicoes). */
	static final double FOLGA = Composicoes.FOLGA;
	/** O pallet nos garfos (lab/veiculos/paleteira.py): a meia largura e o quanto passa da ponta dos garfos (blocos). */
	static final double MEIA_DO_PALLET = 6.4 / 16;
	static final double PALLET_ALEM = 0.8 / 16;

	private static final Map<Long, List<Paleteira>> DOS_TERMINAIS = new ConcurrentHashMap<>();
	private static final Map<Long, List<Paleteira>> DOS_MERCADOS = new ConcurrentHashMap<>();

	/** Uma paleteira no mundo: a ficha e o lote em que ela fica. */
	public record Paleteira(Carro carro, Predio lote) {
	}

	private Paleteiras() {
	}

	// ======================================================================================== o que o mundo lê
	/**
	 * As paleteiras dos terminais de carga com o meio no retângulo (alargado de 2). As dos mercados vêm pelo prédio (doMercado: o
	 * Estacionar já anda pelos prédios perto do chunk).
	 */
	public static List<Paleteira> dosTerminaisPerto(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Paleteira> saida = new ArrayList<>();
		for (PlantaDoTerminal p : r.terminaisPerto(x0, z0, x1, z1, 4)) {
			dentro(doTerminal(r, p), x0, z0, x1, z1, saida);
		}
		return saida;
	}

	/** As paleteiras do mercado com o meio no retângulo (alargado de 2). */
	public static List<Paleteira> doMercadoPerto(Predio p, Supplier<Volume> desenho, int x0, int z0, int x1, int z1) {
		List<Paleteira> saida = new ArrayList<>();
		dentro(doMercado(p, desenho), x0, z0, x1, z1, saida);
		return saida;
	}

	private static void dentro(List<Paleteira> todas, int x0, int z0, int x1, int z1, List<Paleteira> saida) {
		for (Paleteira pa : todas) {
			Carro c = pa.carro();
			if (c.x() >= x0 - 2 && c.x() <= x1 + 3 && c.z() >= z0 - 2 && c.z() <= z1 + 3) {
				saida.add(pa);
			}
		}
	}

	/** As paleteiras do terminal de carga (os lotes da planta), calculadas uma vez e guardadas pela semente da metrópole. */
	public static List<Paleteira> doTerminal(Rodovias r, PlantaDoTerminal p) {
		long chave = p.terminal().metropole().semente();
		List<Paleteira> guardadas = DOS_TERMINAIS.get(chave);
		if (guardadas != null) {
			return guardadas;
		}
		if (DOS_TERMINAIS.size() > 1024) {
			DOS_TERMINAIS.clear();
		}
		List<Paleteira> feitas = List.copyOf(doTerminalSemGuardar(r, p));
		List<Paleteira> antes = DOS_TERMINAIS.putIfAbsent(chave, feitas);
		return antes != null ? antes : feitas;
	}

	/** As paleteiras do mercado, calculadas uma vez e guardadas pela semente do prédio; o desenho só é pedido na primeira vez. */
	public static List<Paleteira> doMercado(Predio p, Supplier<Volume> desenho) {
		List<Paleteira> guardadas = DOS_MERCADOS.get(p.semente());
		if (guardadas != null) {
			return guardadas;
		}
		if (DOS_MERCADOS.size() > 4096) {
			DOS_MERCADOS.clear();
		}
		List<Paleteira> feitas = List.copyOf(doMercadoSemGuardar(p, desenho.get()));
		List<Paleteira> antes = DOS_MERCADOS.putIfAbsent(p.semente(), feitas);
		return antes != null ? antes : feitas;
	}

	/** Esquece o que foi guardado (os testes da ordem dos chunks). */
	static void esquecer() {
		DOS_TERMINAIS.clear();
		DOS_MERCADOS.clear();
	}

	// ============================================================================================== a conta
	/** A conta do terminal: os retângulos dos trens, das máquinas e dos caminhões; depois, as paleteiras de cada lote, em ordem. */
	static List<Paleteira> doTerminalSemGuardar(Rodovias r, PlantaDoTerminal p) {
		List<Caixa> ocupadas = new ArrayList<>();
		for (NaFerrovia v : Composicoes.doLugar(r, p)) {
			ocupadas.add(Trens.caixa(v.carro()));
		}
		List<Paleteira> saida = new ArrayList<>();
		for (Predio lote : p.predios()) {
			Predio.Tipo t = lote.tipo();
			if (t != Predio.Tipo.ARMAZEM && t != Predio.Tipo.PATIO_DE_CARGA && t != Predio.Tipo.PORTICO) {
				continue;
			}
			Volume v = r.volume(lote, p.explosoes());
			for (Carro c : Vagas.doPredio(lote, () -> v)) {
				ocupadas.add(Trens.caixa(c));
			}
			SplittableRandom q = new SplittableRandom(Povoados.mistura(lote.semente() ^ SAL));
			double u = q.nextDouble();
			int n = t == Predio.Tipo.ARMAZEM ? (u < POR_ARMAZEM[0] ? 0 : u < POR_ARMAZEM[1] ? 1 : 2) : (u < NO_PATIO ? 1 : 0);
			List<PlantaDoTerminal.Pilha> pilhas = PlantaDoTerminal.pilhasDoLote(lote, null);
			for (int k = 0; k < n; k++) {
				Paleteira pa = uma(lote, v, pilhas, q.nextLong(), ocupadas);
				if (pa != null) {
					saida.add(pa);
					ocupadas.add(caixa(pa.carro()));
				}
			}
		}
		return saida;
	}

	/** A conta do mercado: os carros das vagas (Vagas) e, em NO_MERCADO dos mercados, uma paleteira (às vezes duas). */
	static List<Paleteira> doMercadoSemGuardar(Predio p, Volume v) {
		List<Caixa> ocupadas = new ArrayList<>();
		for (Carro c : Vagas.doPredio(p, () -> v)) {
			ocupadas.add(Trens.caixa(c));
		}
		SplittableRandom q = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL));
		double u = q.nextDouble();
		int n = u < NO_MERCADO * DUAS_NO_MERCADO ? 2 : u < NO_MERCADO ? 1 : 0;
		List<Paleteira> saida = new ArrayList<>();
		for (int k = 0; k < n; k++) {
			Paleteira pa = uma(p, v, List.of(), q.nextLong(), ocupadas);
			if (pa != null) {
				saida.add(pa);
				ocupadas.add(caixa(pa.carro()));
			}
		}
		return saida;
	}

	/** Os pallets do desenho do lote, no mundo: {x, z} de cada um (no térreo, y = 1, no chão ou no lugar da laje do cais). */
	static List<int[]> pallets(Predio lote, Volume v) {
		List<int[]> saida = new ArrayList<>();
		for (int z = 0; z < v.profundidade; z++) {
			for (int x = 0; x < v.largura; x++) {
				if (Logistica.pallet(v.em(x, 1, z))) {
					saida.add(new int[] {lote.x0() + x, lote.z0() + z});
				}
			}
		}
		return saida;
	}

	/**
	 * Uma paleteira no lote, pela semente dela: os sorteios antes do lugar (a sequência não muda se ele não servir), e o primeiro
	 * lugar que serve, entre 16: ao lado de um pallet (em PERTO_DO_PALLET) ou um ponto qualquer do lote. Null se nenhum serve.
	 */
	static Paleteira uma(Predio lote, Volume v, List<PlantaDoTerminal.Pilha> pilhas, long semente, List<Caixa> ocupadas) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(semente ^ SAL));
		TipoDeCarro t = TipoDeCarro.PALETEIRA;
		boolean comPallet = r.nextDouble() < COM_PALLET;
		boolean comCarga = r.nextDouble() < COM_CARGA;
		boolean caixas = r.nextBoolean();
		boolean tombada = r.nextDouble() < TOMBADA;
		int lado = r.nextBoolean() ? 1 : -1;
		long sVeiculo = r.nextLong();
		// tombada, sem o pallet (⛑ 07/10/2026, a revisão do ajuste do M4A1: o de 1,2 x 0,8 m passa 1,9 px de cada lado da seção de
		// 0,56 m, e a Postura assenta a seção: a beira do pallet entrava 0,12 m no chão ou na laje do cais)
		int extras = comPallet && !tombada ? t.bit("pallet") | (comCarga ? t.bit(caixas ? "caixas" : "sacos") : 0) : 0;
		List<int[]> pallets = pallets(lote, v);
		for (int k = 0; k < 16; k++) {
			double x;
			double z;
			float rumo;
			if (!pallets.isEmpty() && r.nextDouble() < PERTO_DO_PALLET) {
				int[] pp = pallets.get(r.nextInt(pallets.size()));
				int d = r.nextInt(4);
				double[] f = {d == 1 ? 1 : d == 3 ? -1 : 0, d == 2 ? 1 : d == 0 ? -1 : 0};
				double afasta = 1.6 + 0.6 * r.nextDouble();
				x = pp[0] + 0.5 + f[0] * afasta;
				z = pp[1] + 0.5 + f[1] * afasta;
				// os garfos (a frente) virados para o pallet, um pouco tortos
				rumo = (float) ((Trens.rumo(-f[0], -f[1]) + (r.nextDouble() - 0.5) * 30 + 360) % 360);
			} else {
				x = lote.x0() + 1 + r.nextDouble() * Math.max(0, lote.x1() - lote.x0() - 1);
				z = lote.z0() + 1 + r.nextDouble() * Math.max(0, lote.z1() - lote.z0() - 1);
				rumo = (float) (r.nextDouble() * 360);
			}
			int lx = (int) Math.floor(x) - lote.x0();
			int lz = (int) Math.floor(z) - lote.z0();
			if (lx < 0 || lz < 0 || lx >= v.largura || lz >= v.profundidade) {
				continue;
			}
			boolean noCais = v.em(lx, 1, lz) == Peca.LAJE_DE_CONCRETO;
			double chao = lote.piso() + (noCais ? 1.5 : 1);
			// com o bloco do meio: a tombada e a do cais (os garfos de 2 px no meio bloco não dão célula) deslizam até meio bloco
			Carro c = NoAeroporto.comMeio(t, sVeiculo, x, z, chao, rumo, tombada ? lado * 90 : 0, extras, true);
			if (c == null) {
				continue;
			}
			Caixa cx = caixa(c);
			if (!cabe(c, cx, lote, v, pilhas, noCais) || encosta(cx, ocupadas)) {
				continue;
			}
			return new Paleteira(c, lote);
		}
		return null;
	}

	/** O retângulo da paleteira, com o pallet dos garfos (mais largo, e passa da ponta deles). */
	static Caixa caixa(Carro c) {
		Caixa k = Trens.caixa(c);
		if ((c.extras() & TipoDeCarro.PALETEIRA.bit("pallet")) == 0 || !c.deRodas()) {
			return k;
		}
		return new Caixa(k.x() + k.fx() * PALLET_ALEM / 2, k.z() + k.fz() * PALLET_ALEM / 2, k.fx(), k.fz(), k.meio() + PALLET_ALEM / 2,
				Math.max(k.meia(), MEIA_DO_PALLET));
	}

	private static boolean encosta(Caixa k, List<Caixa> outras) {
		for (Caixa o : outras) {
			if (k.cruza(o, FOLGA)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Os blocos da paleteira cabem no lote: dentro dele, nada de pé no desenho (nem pallet, nem parede, nem baú) nem numa pilha de
	 * contêineres, o chão inteiro embaixo (no cais, a laje em cada coluna); e as colunas do retângulo (o pallet dos garfos, que é
	 * só desenho) livres no térreo.
	 */
	static boolean cabe(Carro c, Caixa k, Predio lote, Volume v, List<PlantaDoTerminal.Pilha> pilhas, boolean noCais) {
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			int x = cel.x() - lote.x0();
			int y = cel.y() - lote.piso();
			int z = cel.z() - lote.z0();
			if (x < 0 || z < 0 || x >= v.largura || z >= v.profundidade || v.em(x, y, z).solida()) {
				return false;
			}
			if (noCais ? v.em(x, 1, z) != Peca.LAJE_DE_CONCRETO : !v.em(x, 0, z).solida() || v.em(x, 1, z).solida()) {
				return false;
			}
			for (PlantaDoTerminal.Pilha ph : pilhas) {
				if (cel.x() >= ph.x0() && cel.x() <= ph.x1() && cel.z() >= ph.z0() && cel.z() <= ph.z1()) {
					return false;
				}
			}
		}
		for (double[] p : k.cantos()) {
			int x = (int) Math.floor(p[0]) - lote.x0();
			int z = (int) Math.floor(p[1]) - lote.z0();
			if (x < 0 || z < 0 || x >= v.largura || z >= v.profundidade || v.em(x, noCais ? 2 : 1, z).solida()
					|| (noCais ? v.em(x, 1, z) != Peca.LAJE_DE_CONCRETO : !v.em(x, 0, z).solida())) {
				return false;
			}
		}
		return true;
	}
}
