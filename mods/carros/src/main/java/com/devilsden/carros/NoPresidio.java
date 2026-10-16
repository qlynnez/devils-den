package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.PrediosDoPresidio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.presidio.PlantaDoPresidio;

/**
 * OS VEÍCULOS DO PRESÍDIO (M4A3, 15/10/2026; o pedido do dono: "incluir o ônibus dos presidiários"; desde 16/10/2026 o presídio fica fora
 * da cidade, e o lote dele é o sítio inteiro: PrediosDoPresidio):
 * <ul>
 * <li>o PÁTIO DOS VEÍCULOS atrás da portaria do miolo (PrediosDoPresidio.patioDosVeiculos), ao comprido, em duas fileiras: o ÔNIBUS DE
 * PRESOS (a pintura de presídio com as grades, Pinturas.presidio) em 60% dos presídios (1 ou 2) e de 1 a 3 VIATURAS (a farda da cidade)
 * nos lugares que sobram, cada uma em 70% (o sorteio de antes, o sal 0xCA77_0021L);</li>
 * <li>as VIATURAS DO BLOQUEIO POLICIAL na pista da esplanada (PrediosDoPresidio.bloqueio: o lugar, o giro, a porta aberta, a batida), o
 * que antes ficava na rua da fachada (o sal 0xCA77_0022L);</li>
 * <li>os CARROS LARGADOS no estacionamento dos visitantes (PrediosDoPresidio.estacionados: os comuns, o hatch, o sedã, a picape, a van; o
 * sal 0xCA77_0023L).</li>
 * </ul>
 * Só onde cabe no desenho do prédio (Vagas.cabe: nada de pé, o chão inteiro) e sem encostar num veículo anterior (a Pegada). Conta pura,
 * guardada.
 */
public final class NoPresidio {
	private static final Map<Long, List<Carro>> GUARDADOS = new ConcurrentHashMap<>();
	/** Os carros comuns largados no estacionamento dos visitantes. */
	private static final TipoDeCarro[] DOS_VISITANTES = {TipoDeCarro.HATCH, TipoDeCarro.SEDA, TipoDeCarro.SEDA, TipoDeCarro.PICAPE, TipoDeCarro.VAN,
		TipoDeCarro.HATCH, TipoDeCarro.PICAPE_DUPLA};

	private NoPresidio() {
	}

	/** Esquece os carros guardados (o mundo novo: DevilsDenCarros.esquecerOMundo; os testes). */
	static void esquecer() {
		GUARDADOS.clear();
	}

	/**
	 * Os veículos do presídio (o prédio PRESIDIO da planta), sorteados uma vez e guardados (o desenho só é pedido na primeira vez). A farda
	 * é a da metrópole dona (a PlantaDoPresidio); sem ela, a do próprio prédio.
	 */
	public static List<Carro> doPredio(Planta planta, Predio p, Supplier<Volume> desenho) {
		if (p.tipo() != Predio.Tipo.PRESIDIO) {
			return List.of();
		}
		if (GUARDADOS.size() > 1024) {
			GUARDADOS.clear();
		}
		long cidade = planta instanceof PlantaDoPresidio pp ? pp.cidade().semente() : p.semente();
		return GUARDADOS.computeIfAbsent(p.semente(), k -> sortear(p, desenho.get(), cidade));
	}

	/** Os veículos do presídio (a conta pura; 'cidade': a semente da metrópole, que escolhe a farda). */
	static List<Carro> sortear(Predio p, Volume v, long cidade) {
		List<Carro> carros = new ArrayList<>();
		Set<Long> ocupadas = new HashSet<>();
		Frota.Cidade daCidade = new Frota.Cidade(cidade, true);
		for (Carro c : doPatio(p, v, cidade, daCidade)) {
			if (cabe(c, ocupadas)) {
				carros.add(c);
			}
		}
		for (PrediosDoPresidio.Veiculo q : PrediosDoPresidio.bloqueio(p).viaturas()) {
			Carro c = viatura(p, q, daCidade);
			if (Vagas.cabe(c, p, v, List.of()) && cabe(c, ocupadas)) {
				carros.add(c);
			}
		}
		for (PrediosDoPresidio.Veiculo q : PrediosDoPresidio.estacionados(p)) {
			Carro c = doVisitante(p, q, daCidade);
			if (Vagas.cabe(c, p, v, List.of()) && cabe(c, ocupadas)) {
				carros.add(c);
			}
		}
		return carros;
	}

	/** O ônibus de presos e as viaturas do pátio dos veículos (o sorteio de antes do M4A3, igual). */
	private static List<Carro> doPatio(Predio p, Volume v, long cidade, Frota.Cidade daCidade) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ 0xCA77_0021L));
		int[] patio = PrediosDoPresidio.patioDosVeiculos(p);
		boolean emX = patio[4] == 0;
		double longo0 = emX ? patio[0] : patio[1];
		double longo1 = (emX ? patio[2] : patio[3]) + 1;
		double curto0 = emX ? patio[1] : patio[0];
		double curto1 = (emX ? patio[3] : patio[2]) + 1;
		// as duas fileiras, a 2 blocos de cada beira do pátio
		double[] fileiras = {curto0 + 2.0, curto1 - 2.0};
		boolean comOnibus = r.nextDouble() < 0.6;
		int onibus = comOnibus ? 1 + (r.nextDouble() < 0.35 ? 1 : 0) : 0;
		List<Carro> carros = new ArrayList<>();
		for (int f = 0; f < 2; f++) {
			double cursor = longo0 + 1 + r.nextDouble() * 2;
			boolean deOnibus = f < onibus;
			for (int vaga = 0; vaga < 4 && cursor < longo1 - 2; vaga++) {
				TipoDeCarro tipo = deOnibus && vaga == 0 ? TipoDeCarro.ONIBUS : TipoDeCarro.POLICIA;
				double comprimento = tipo.comprimento / 16.0;
				double meio = cursor + comprimento / 2;
				boolean ocupa = tipo == TipoDeCarro.ONIBUS || r.nextDouble() < 0.7;
				boolean deFrente = r.nextBoolean();
				Frota.Sorteio s = Frota.sorteio(r, 0, false).doTipo(tipo, Mistura.Lugar.VAGA, daCidade, p.semente());
				cursor += comprimento + 1 + r.nextDouble() * 2;
				if (!ocupa || meio + comprimento / 2 > longo1 - 0.5) {
					continue;
				}
				double x = emX ? meio : fileiras[f];
				double z = emX ? fileiras[f] : meio;
				float rumo = (float) ((emX ? (deFrente ? 90 : 270) : (deFrente ? 0 : 180)) + s.giro() * 0.3);
				SplittableRandom q = new SplittableRandom(Povoados.mistura(s.semente() ^ 0xA3A5_5AD0L));
				int amassado = Amassado.daPostura(Amassado.sortear(Amassado.Situacao.VAGA, q, false), 0, Postura.Apoio.CHAO, q);
				Carro c = Amassado.coerente(s.em(tipo, x, z, p.piso() + 1, rumo, 0, 0, Postura.Apoio.CHAO, amassado, 0), q);
				if (tipo == TipoDeCarro.ONIBUS) {
					Pinturas.Pintura pp = Pinturas.presidio(tipo, cidade, new SplittableRandom(Povoados.mistura(s.semente() ^ 0x7147_0003L)));
					c = c.comPintura(pp.cor(), pp.cor2(), pp.extras());
				}
				if (Vagas.cabe(c, p, v, List.of())) {
					carros.add(c);
				}
			}
		}
		return carros;
	}

	/** A viatura do bloqueio da esplanada: atravessada no giro do plano, a porta do motorista aberta ou não, a batida com a frente amassada. */
	private static Carro viatura(Predio p, PrediosDoPresidio.Veiculo q, Frota.Cidade daCidade) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(q.semente() ^ 0xCA77_0022L));
		Frota.Sorteio s = Frota.sorteio(r, 0, false).doTipo(TipoDeCarro.POLICIA, Mistura.Lugar.VAGA, daCidade, p.semente());
		s = new Frota.Sorteio(s.cor(), s.cor2(), s.ferrugem(), s.vidro(), s.rodas(), q.portaAberta() ? 0 : -1, -1, s.extras(), false, 0, s.semente());
		SplittableRandom a = new SplittableRandom(Povoados.mistura(s.semente() ^ 0xA3A5_5AD2L));
		int amassado = Amassado.daPostura(Amassado.sortear(Amassado.Situacao.VAGA, a, false), 0, Postura.Apoio.CHAO, a);
		if (q.papel() == PrediosDoPresidio.Papel.VIATURA_BATIDA) {
			amassado = Frota.juntar(amassado, Amassado.sortear(Amassado.Situacao.DE_FRENTE, a, false));
		}
		return Amassado.coerente(s.em(TipoDeCarro.POLICIA, q.x(), q.z(), p.piso() + 1, q.rumo(), 0, 0, Postura.Apoio.CHAO, amassado, 0), a);
	}

	/** O carro largado no estacionamento dos visitantes: um dos comuns, a pintura do lugar, os amassados da vaga. */
	private static Carro doVisitante(Predio p, PrediosDoPresidio.Veiculo q, Frota.Cidade daCidade) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(q.semente() ^ 0xCA77_0023L));
		TipoDeCarro tipo = DOS_VISITANTES[r.nextInt(DOS_VISITANTES.length)];
		Frota.Sorteio s = Frota.sorteio(r, 0, false).doTipo(tipo, Mistura.Lugar.VAGA, daCidade, p.semente());
		SplittableRandom a = new SplittableRandom(Povoados.mistura(s.semente() ^ 0xA3A5_5AD3L));
		int amassado = Amassado.daPostura(Amassado.sortear(Amassado.Situacao.VAGA, a, false), 0, Postura.Apoio.CHAO, a);
		return Amassado.coerente(s.em(tipo, q.x(), q.z(), p.piso() + 1, q.rumo(), 0, 0, Postura.Apoio.CHAO, amassado, 0), a);
	}

	/** A pegada do veículo não encosta em nenhuma das ocupadas? (e, se não encosta, passa a ocupar) */
	private static boolean cabe(Carro c, Set<Long> ocupadas) {
		Set<Long> minhas = new HashSet<>();
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			minhas.add(((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL));
		}
		for (long m : minhas) {
			if (ocupadas.contains(m)) {
				return false;
			}
		}
		ocupadas.addAll(minhas);
		return true;
	}
}
