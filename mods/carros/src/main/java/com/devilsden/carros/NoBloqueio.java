package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.estrada.Bloqueios.Bloqueio;
import com.devilsden.ruinas.estrada.Bloqueios.Papel;
import com.devilsden.ruinas.estrada.Bloqueios.Veiculo;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * AS VIATURAS DOS BLOQUEIOS POLICIAIS (M4A3, 15/10/2026; o plano do bloqueio é das Ruínas: Bloqueios). Cada veículo do plano vira um carro
 * na pista (Frota.naPista): a VIATURA (POLICIA, a farda da cidade) atravessada no giro do plano, a porta do motorista aberta em 55%, uma
 * BATIDA em 20% dos bloqueios (os amassados de frente); os carros da FILA (os comuns: o hatch, o sedã, a picape, a van) parados antes dos
 * cones, na mão de quem chegava. O sorteio é próprio (o sal 0xCA77_0020L e a semente de cada veículo): nenhum carro de antes muda. Um
 * veículo que encostaria num anterior (a Pegada) ou que não assenta nas rodas fica sem. Conta pura, guardada (NoBloqueioTest).
 */
public final class NoBloqueio {
	private static final Map<Long, List<Carro>> GUARDADOS = new ConcurrentHashMap<>();
	/** Os carros comuns da fila. */
	private static final TipoDeCarro[] DA_FILA = {TipoDeCarro.HATCH, TipoDeCarro.SEDA, TipoDeCarro.SEDA, TipoDeCarro.PICAPE, TipoDeCarro.VAN,
		TipoDeCarro.HATCH, TipoDeCarro.PICAPE_DUPLA};

	private NoBloqueio() {
	}

	/** Esquece os carros guardados (o mundo novo: DevilsDenCarros.esquecerOMundo; os testes). */
	static void esquecer() {
		GUARDADOS.clear();
	}

	/** Os carros dos bloqueios cujo meio fica no retângulo (alargado do alcance de um veículo). */
	public static List<Carro> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		int a = TipoDeCarro.ALCANCE_DA_RUA;
		List<Carro> perto = new ArrayList<>();
		for (Bloqueio b : rodovias.bloqueiosDasCidadesPerto(x0 - 40, z0 - 40, x1 + 40, z1 + 40, 24)) {
			for (Carro c : doBloqueio(b, rodovias)) {
				if (c.x() >= x0 - a && c.x() <= x1 + a + 1 && c.z() >= z0 - a && c.z() <= z1 + a + 1) {
					perto.add(c);
				}
			}
		}
		return perto;
	}

	/** Os carros de um bloqueio, sorteados uma vez e guardados. */
	public static List<Carro> doBloqueio(Bloqueio b, Rodovias rodovias) {
		if (GUARDADOS.size() > 4096) {
			GUARDADOS.clear();
		}
		long chave = b.t().semente() ^ Double.doubleToLongBits(b.estacao()) * 31;
		return GUARDADOS.computeIfAbsent(chave, k -> sortear(b, rodovias.greide(), rodovias.desgaste(), Frota.cidade(rodovias, b.t())));
	}

	/**
	 * A SEMENTE do Carro que o veículo v do plano vira (a mesma conta do sortear: o tipo da fila e o Frota.sorteio), sem pô-lo no lugar. A 2ª
	 * parte da 4C (CarroNaFita, 13/11/2026) acha por ela o carro da fila de cada bloqueio; nenhum sorteio de antes muda (o dado é refeito à parte).
	 */
	static long sementeDe(Veiculo v) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(v.semente() ^ 0xCA77_0020L));
		if (v.papel() == Papel.FILA) {
			r.nextInt(DA_FILA.length);
		}
		return Frota.sorteio(r, 0, false).semente();
	}

	/** Os carros do bloqueio (a conta pura: o teste chama esta). */
	static List<Carro> sortear(Bloqueio b, Greide greide, Desgaste desgaste, Frota.Cidade cidade) {
		List<Carro> carros = new ArrayList<>();
		Set<Long> ocupadas = new HashSet<>();
		Via via = b.t().via();
		Mistura.Lugar lugar = via == Via.AVENIDA ? Mistura.Lugar.AVENIDA
				: cidade != null && cidade.metropole() ? Mistura.Lugar.RUA_METROPOLE : Mistura.Lugar.RUA_VILA;
		for (Veiculo v : b.veiculos()) {
			SplittableRandom r = new SplittableRandom(Povoados.mistura(v.semente() ^ 0xCA77_0020L));
			boolean viatura = v.papel() != Papel.FILA;
			TipoDeCarro tipo = viatura ? TipoDeCarro.POLICIA : DA_FILA[r.nextInt(DA_FILA.length)];
			Frota.Sorteio s = Frota.sorteio(r, 0, false);
			int aberta = viatura ? (v.portaAberta() ? 0 : -1) : s.portaAberta();
			// o giro do plano no lugar do sorteado (a viatura atravessada; o carro da fila, quase reto)
			s = new Frota.Sorteio(s.cor(), s.cor2(), s.ferrugem(), s.vidro(), s.rodas(), aberta, viatura ? -1 : s.portaFaltando(), s.extras(), false,
					v.giro(), s.semente());
			if (v.estacao() < 4 || v.estacao() > b.t().comprimento() - 4) {
				continue;
			}
			Carro c = Frota.naPista(b.t(), greide, desgaste, s, tipo, v.estacao(), v.lado(), v.sentido(), lugar, cidade);
			if (c == null) {
				continue;
			}
			if (v.papel() == Papel.VIATURA_BATIDA) {
				SplittableRandom q = new SplittableRandom(Povoados.mistura(v.semente() ^ 0xA3A5_5AD1L));
				c = Amassado.coerente(c.comAmassado(Frota.juntar(c.amassado(), Amassado.sortear(Amassado.Situacao.DE_FRENTE, q, false))), q);
			}
			Set<Long> minhas = new HashSet<>();
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				minhas.add(((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL));
			}
			boolean encosta = false;
			for (long m : minhas) {
				encosta |= ocupadas.contains(m);
			}
			if (encosta) {
				continue;
			}
			ocupadas.addAll(minhas);
			carros.add(c);
		}
		return carros;
	}
}
