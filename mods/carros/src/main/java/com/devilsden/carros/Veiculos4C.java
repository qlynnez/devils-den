package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.estrada.Rodovias;

/**
 * A FRENTE 4C NO CHUNK (a decoração parte 3, a onda 4, 05/11/2026; a RegraDa4C): o lugar único por onde o Estacionar chama o que a 4C põe nos
 * veículos dele. No veiculosDoChunk (depois dos de antes, dos da 2C e dos da 3C, antes dos filtros da queda e da coleta):
 * <ul>
 * <li>as TROCAS NO LUGAR: a viatura com os acessórios (Viaturas4C), o caminhão de bombeiro com as persianas abertas (Bombeiros4C), o caminhão
 * do resgate na rodovia que vira o auto-resgate;</li>
 * <li>os veículos NOVOS: a frota nas baias vazias e o auto-escada dos quartéis (Bombeiros4C), a carreta de contêiner na fila de bagagem e o CCI
 * do aeroporto (Aeroporto4C), a perfuratriz e o pipa da mina (NaMineradora4C), a bicicleta infantil da calçada (Calcada4C);</li>
 * <li>os MIÚDOS: o que caiu das persianas abertas, os calços nas rodas do nariz dos aviões (os do chunk).</li>
 * </ul>
 * As bases militares são do NaBase (NaBase4C, pelo NaBase.perto). Cada coisa num sorteio à parte: nada de antes anda.
 */
public final class Veiculos4C {
	private Veiculos4C() {
	}

	static boolean noChunk(int x, int z, int x0, int z0) {
		return x >= x0 && x <= x0 + 15 && z >= z0 && z <= z0 + 15;
	}

	/**
	 * Os veículos da 4C do chunk de (x0, z0): troca no lugar os de antes, soma os novos em 'carros', guarda as poses (a base 9) e os miúdos (só
	 * os do chunk).
	 */
	static void noChunk(Rodovias rodovias, int x0, int z0, List<Carro> carros, Map<Carro, Mecanismo> poses, List<Miudos2C.Miudo> miudos) {
		List<Miudos2C.Miudo> novos = new ArrayList<>();
		// o caminhão do resgate na rodovia (o da 2C) que vira o auto-resgate: pela semente dele, na lista do resgate
		Map<Long, Bombeiros4C.Item> doResgate = new HashMap<>();
		for (Carro c : Resgates.perto(rodovias, x0, z0, x0 + 15, z0 + 15).veiculos()) {
			if (c.tipo() == TipoDeCarro.BOMBEIRO) {
				Bombeiros4C.Item it = Bombeiros4C.doResgate(rodovias, c);
				if (it != null) {
					doResgate.put(c.semente(), it);
				}
			}
		}
		for (int i = 0; i < carros.size(); i++) {
			Carro c = carros.get(i);
			if (c.tipo() == TipoDeCarro.POLICIA) {
				carros.set(i, Viaturas4C.trocada(c));
			} else if (c.tipo() == TipoDeCarro.BOMBEIRO) {
				Bombeiros4C.Item r = doResgate.get(c.semente());
				if (r != null) {
					carros.set(i, r.carro());
					poses.put(r.carro(), r.mecanismo());
					novos.addAll(Bombeiros4C.caidos(r.carro(), r.mecanismo()));
					continue;
				}
				Object[] p = Bombeiros4C.persianas(c);
				if (p != null) {
					Carro n = (Carro) p[0];
					Mecanismo m = (Mecanismo) p[1];
					carros.set(i, n);
					poses.put(n, m);
					novos.addAll(Bombeiros4C.caidos(n, m));
				}
			}
		}
		// a frota nas baias e o auto-escada dos quartéis
		for (Bombeiros4C.Item it : Bombeiros4C.perto(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			carros.add(it.carro());
			if (it.mecanismo() != Mecanismo.REPOUSO) {
				poses.put(it.carro(), it.mecanismo());
			}
			novos.addAll(Bombeiros4C.caidos(it.carro(), it.mecanismo()));
		}
		for (Miudos2C.Miudo m : novos) {
			if (noChunk(m.x(), m.z(), x0, z0)) {
				miudos.add(m);
			}
		}
	}

	/** Esquece o que a 4C guarda (os mundos novos; os testes da regra de antes). */
	static void esquecer() {
		Bombeiros4C.esquecer();
		NaBase4C.esquecer();
	}
}
