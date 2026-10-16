package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.PrediosDoPresidio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * OS VEÍCULOS DO PÁTIO DO PRESÍDIO (M4A3, 15/10/2026; o pedido do dono: "incluir o ônibus dos presidiários"): no asfalto atrás da portaria
 * (PrediosDoPresidio.patioDosVeiculos), ao comprido do pátio, em duas fileiras: o ÔNIBUS DE PRESOS (a pintura de presídio com as grades,
 * Pinturas.presidio) em 60% dos presídios (1 ou 2), e de 1 a 3 VIATURAS (a farda da cidade) nos lugares que sobram, cada uma em 70%. O
 * sorteio é próprio (a semente do presídio e o sal 0xCA77_0021L). Só onde cabe no desenho do prédio (Vagas.cabe: nada de pé, o chão
 * inteiro). Conta pura, guardada.
 */
public final class NoPresidio {
	private static final Map<Long, List<Carro>> GUARDADOS = new ConcurrentHashMap<>();

	private NoPresidio() {
	}

	/** Esquece os carros guardados (o mundo novo: DevilsDenCarros.esquecerOMundo; os testes). */
	static void esquecer() {
		GUARDADOS.clear();
	}

	/** Os veículos do pátio do presídio, sorteados uma vez e guardados (o desenho só é pedido na primeira vez). */
	public static List<Carro> doPredio(Rodovias rodovias, Predio p, Supplier<Volume> desenho) {
		if (p.tipo() != Predio.Tipo.PRESIDIO) {
			return List.of();
		}
		if (GUARDADOS.size() > 1024) {
			GUARDADOS.clear();
		}
		return GUARDADOS.computeIfAbsent(p.semente(), k -> {
			long cidade = p.semente();
			int x = (p.x0() + p.x1()) / 2;
			int z = (p.z0() + p.z1()) / 2;
			for (PlantaDaMetropole m : rodovias.metropolesPerto(x, z, x, z, 0)) {
				if (m.presidio() != null && m.presidio().semente() == p.semente()) {
					cidade = m.metropole().semente();
				}
			}
			return sortear(p, desenho.get(), cidade);
		});
	}

	/** Os veículos do pátio (a conta pura; 'cidade': a semente da metrópole, que escolhe a farda). */
	static List<Carro> sortear(Predio p, Volume v, long cidade) {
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
		Frota.Cidade daCidade = new Frota.Cidade(cidade, true);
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
}
