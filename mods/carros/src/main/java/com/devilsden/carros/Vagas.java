package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.PlantaDoTerminal;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * OS CARROS PARADOS NOS LOTES (M4a; a proposta do agente, no roteiro do capítulo 1: "nos estacionamentos
 * e nos postos"). Os números são proposta do agente.
 * - Nas VAGAS (as faixas pintadas no chão do estacionamento da metrópole e do da frente do mercado e do
 *   shopping): cada lote tem a sua lotação, de 10% a 45% das vagas, sorteada pela semente do prédio (um
 *   quase vazio, outro cheio: [[nada-com-cara-de-padrao]]). O carro fica no meio da vaga, ao comprido
 *   dela, de frente para um lado ou para o outro, um pouco torto.
 * - Nos POSTOS: 35% das bombas têm um carro do lado, na pista entre as ilhas.
 * O carro só fica onde não há nada de pé no caminho (o poste, a pilha de pneus, a guarita, a ilha), onde
 * o chão do lote está inteiro e sem passar da cerca. O estado (a cor, a ferrugem, as rodas...) é sorteado
 * como o dos carros da estrada (Frota.sorteio), com 1% de capotados.
 * Conta pura, a partir do desenho do prédio (o Volume, já virado para a rua): CarrosTest.
 */
public final class Vagas {
	private static final Map<Long, List<Carro>> GUARDADOS = new ConcurrentHashMap<>();

	private Vagas() {
	}

	/** Esquece os carros guardados (o mundo novo: DevilsDenCarros.esquecerOMundo; os testes). */
	static void esquecer() {
		GUARDADOS.clear();
	}

	/**
	 * Os tipos de prédio que podem ter carros: os que têm vagas pintadas e o posto (as bombas). Desde o M4A1b, o armazém e o
	 * pátio de carga do terminal (as vagas dos caminhões, na DOCA da Mistura: caminhões ~70% e picapes).
	 */
	public static boolean temCarros(Predio.Tipo tipo) {
		return switch (tipo) {
			case ESTACIONAMENTO, MERCADO, SHOPPING, POSTO, ARMAZEM, PATIO_DE_CARGA -> true;
			default -> false;
		};
	}

	/** Os carros do prédio, sorteados uma vez e guardados; o desenho só é pedido na primeira vez. */
	public static List<Carro> doPredio(Predio p, Supplier<Volume> desenho) {
		if (!temCarros(p.tipo())) {
			return List.of();
		}
		if (GUARDADOS.size() > 4096) {
			GUARDADOS.clear();
		}
		return GUARDADOS.computeIfAbsent(p.semente(), k -> sortear(p, desenho.get()));
	}

	/** Um lugar para um carro, em coordenadas do desenho: o meio e se o comprido dele corre em x (senão, em z). */
	record Lugar(double x, double z, boolean emX) {
	}

	static List<Carro> sortear(Predio p, Volume v) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ 0xCA77_0002L));
		List<Carro> carros = new ArrayList<>();
		boolean posto = p.tipo() == Predio.Tipo.POSTO;
		double lotacao = posto ? 0.35 : 0.10 + 0.35 * r.nextDouble();
		// as pilhas de contêineres do pátio de carga (M4A1b): blocos da Construcao, fora do Volume do desenho
		List<PlantaDoTerminal.Pilha> pilhas = PlantaDoTerminal.pilhasDoLote(p, null);
		for (Lugar lugar : posto ? bombas(v, r) : vagas(v)) {
			// os sorteios antes de conferir o lugar: a sequência não muda se este carro não couber
			boolean ocupada = r.nextDouble() < lotacao;
			boolean doca = p.tipo() == Predio.Tipo.ARMAZEM || p.tipo() == Predio.Tipo.PATIO_DE_CARGA;
			Mistura.Lugar ondeFica = posto ? Mistura.Lugar.BOMBA : doca ? Mistura.Lugar.DOCA : Mistura.Lugar.VAGA;
			TipoDeCarro tipo = Mistura.sortear(ondeFica, r.nextDouble());
			boolean deFrente = r.nextBoolean();
			double folga = (r.nextDouble() - 0.5) * 0.4;
			Frota.Sorteio sorteio = Frota.sorteio(r, 0.01 * Frota.fatorDeVirar(tipo), false);
			if (!ocupada) {
				continue;
			}
			sorteio = sorteio.doTipo(tipo, ondeFica, null, p.semente());
			double x = p.x0() + lugar.x() + (lugar.emX() ? folga : 0);
			double z = p.z0() + lugar.z() + (lugar.emX() ? 0 : folga);
			// o rumo como o do jogo: 0 olha para +z, 90 para -x, 180 para -z, 270 para +x
			float rumo = (float) ((lugar.emX() ? (deFrente ? 90 : 270) : (deFrente ? 0 : 180)) + sorteio.giro());
			// o que virou no lote fica capotado ou de lado (sem apoio para a diagonal), num sorteio à parte
			float rolagem = 0;
			Postura.Apoio apoio = Postura.Apoio.CHAO;
			SplittableRandom rp = new SplittableRandom(Povoados.mistura(sorteio.semente() ^ 0xCA77_0004L));
			double u = rp.nextDouble();
			if (tipo.categoria.duasRodas()) {
				// a moto e a bicicleta: no descanso ou deitadas (Frota.duasRodas)
				float[] pose = Frota.duasRodas(tipo, u, rp.nextDouble(), rp.nextDouble());
				rolagem = pose[0];
				apoio = Postura.Apoio.values()[(int) pose[1]];
			} else if (sorteio.virou()) {
				rolagem = u < 0.5 ? 180 : u < 0.75 ? 90 : -90;
			}
			// os amassados de quem ficou no lote (pouco: as batidas de manobra), num sorteio à parte
			SplittableRandom q = new SplittableRandom(Povoados.mistura(sorteio.semente() ^ 0xA3A5_5AD0L));
			int amassado = Amassado.daPostura(Amassado.sortear(Amassado.Situacao.VAGA, q, false), rolagem, apoio, q);
			Carro c = Amassado.coerente(sorteio.em(tipo, x, z, p.piso() + 1, rumo, 0, rolagem, apoio, amassado, 0), q);
			if (cabe(c, p, v, pilhas)) {
				carros.add(c);
			}
		}
		return carros;
	}

	/**
	 * As vagas: entre duas faixas pintadas (Peca.VAGA, de 3 em 3), no meio da fileira. A faixa corre para o
	 * rumo dela (norte ou sul: em z; leste ou oeste: em x); uma célula apagada no meio não a corta.
	 */
	static List<Lugar> vagas(Volume v) {
		// por linha: a coordenada da faixa (x se corre em z) -> as células dela ao longo da faixa
		Map<Integer, List<Integer>> emZ = new TreeMap<>();
		Map<Integer, List<Integer>> emX = new TreeMap<>();
		for (int z = 0; z < v.profundidade; z++) {
			for (int x = 0; x < v.largura; x++) {
				if (v.em(x, 0, z) != Peca.VAGA) {
					continue;
				}
				if (v.rumo(x, 0, z) % 2 == 0) {
					emZ.computeIfAbsent(x, k -> new ArrayList<>()).add(z);
				} else {
					emX.computeIfAbsent(z, k -> new ArrayList<>()).add(x);
				}
			}
		}
		List<Lugar> lugares = new ArrayList<>();
		juntar(emZ, false, lugares);
		juntar(emX, true, lugares);
		return lugares;
	}

	/** Cada pedaço de faixa (um buraco de uma célula não corta) com o pedaço da faixa 3 adiante: uma vaga entre eles. */
	private static void juntar(Map<Integer, List<Integer>> faixas, boolean emX, List<Lugar> lugares) {
		Map<Integer, List<int[]>> pedacos = new TreeMap<>();
		for (Map.Entry<Integer, List<Integer>> e : faixas.entrySet()) {
			List<Integer> celulas = e.getValue();
			celulas.sort(null);
			List<int[]> dela = new ArrayList<>();
			int de = celulas.get(0);
			int ate = de;
			for (int i = 1; i < celulas.size(); i++) {
				if (celulas.get(i) - ate > 2) {
					dela.add(new int[] {de, ate});
					de = celulas.get(i);
				}
				ate = celulas.get(i);
			}
			dela.add(new int[] {de, ate});
			pedacos.put(e.getKey(), dela);
		}
		for (Map.Entry<Integer, List<int[]>> e : pedacos.entrySet()) {
			List<int[]> vizinha = pedacos.get(e.getKey() + 3);
			if (vizinha == null) {
				continue;
			}
			for (int[] a : e.getValue()) {
				for (int[] b : vizinha) {
					if (a[1] < b[0] || b[1] < a[0]) {
						continue;
					}
					// o meio: entre as duas faixas (as células a+1 e a+2), no meio do comprido da vaga
					double ao = e.getKey() + 2.0;
					double comprido = (Math.min(a[0], b[0]) + Math.max(a[1], b[1]) + 1) / 2.0;
					lugares.add(emX ? new Lugar(comprido, ao, true) : new Lugar(ao, comprido, false));
				}
			}
		}
	}

	/**
	 * O lugar ao lado de cada bomba do posto: a ilha (o concreto em y = 1) corre para onde ela continua;
	 * o carro fica na pista do lado (2 blocos do meio da ilha, de um lado ou do outro), com o meio 1
	 * bloco para dentro da ilha.
	 */
	static List<Lugar> bombas(Volume v, SplittableRandom r) {
		List<Lugar> lugares = new ArrayList<>();
		for (int z = 0; z < v.profundidade; z++) {
			for (int x = 0; x < v.largura; x++) {
				if (v.em(x, 2, z) != Peca.BOMBA_BAIXO) {
					continue;
				}
				boolean emZ = v.em(x, 1, z - 1) == Peca.CONCRETO || v.em(x, 1, z + 1) == Peca.CONCRETO;
				int dentro = emZ ? (v.em(x, 1, z + 1) == Peca.CONCRETO ? 1 : -1) : (v.em(x + 1, 1, z) == Peca.CONCRETO ? 1 : -1);
				int lado = r.nextBoolean() ? 1 : -1;
				lugares.add(emZ ? new Lugar(x + 0.5 + 2.0 * lado, z + 0.5 + dentro, false) : new Lugar(x + 0.5 + dentro, z + 0.5 + 2.0 * lado, true));
			}
		}
		return lugares;
	}

	/**
	 * O carro cabe ali? Dentro do lote, sobre o chão inteiro, sem nada de pé nos blocos que ele ocupa: nem no Volume, nem nas
	 * pilhas de contêineres do lote (PlantaDoTerminal.pilhasDoLote).
	 */
	static boolean cabe(Carro c, Predio p, Volume v, List<PlantaDoTerminal.Pilha> pilhas) {
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			int x = cel.x() - p.x0();
			int y = cel.y() - p.piso();
			int z = cel.z() - p.z0();
			if (x < 0 || z < 0 || x >= v.largura || z >= v.profundidade) {
				return false;
			}
			if (v.em(x, y, z).solida() || !v.em(x, 0, z).solida()) {
				return false;
			}
			for (PlantaDoTerminal.Pilha ph : pilhas) {
				if (cel.x() >= ph.x0() && cel.x() <= ph.x1() && cel.z() >= ph.z0() && cel.z() <= ph.z1() && cel.y() >= ph.base()
						&& cel.y() < ph.base() + ph.altura()) {
					return false;
				}
			}
		}
		return true;
	}
}
