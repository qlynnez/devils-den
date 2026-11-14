package com.devilsden.dev.variedade.fontes;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.devilsden.carros.Carro;
import com.devilsden.carros.Estacionar;
import com.devilsden.carros.NoAterroSanitario;
import com.devilsden.dev.variedade.Assinaturas;
import com.devilsden.dev.variedade.Fonte;
import com.devilsden.ruinas.estrada.Rodovias;

/**
 * A FONTE "veiculos3" (a decoração parte 3, a frente 1C, 18/10/2026; o plano-onda1 §2.6): os veículos novos da frente, contados no chunk do
 * mestre, pelos mesmos veículos que o mundo põe (Estacionar.veiculosDoChunk, pelo VeiculosDoChunk). As famílias: "moto_da_policia",
 * "patinete", "fora_de_estrada", "carro_partido" (a metade da frente: um por carro) e "caminhao_no_aterro" (o NoAterroSanitario; o mesmo
 * caminhão conta também nos veiculos_raros, como o caminhão de lixo, e na integracao, como o do aterro). O rótulo: a família e a pose; a
 * assinatura: a ficha idêntica do veículo (Assinaturas.veiculo, o nível 0) com a família. Os tipos novos são MAQUINA e PECA: a família
 * "veiculo" do medidor (só os da rua e os militares) não os vê, e é aqui que eles se contam.
 */
public final class Veiculos3 implements Fonte {
	@Override
	public String nome() {
		return "veiculos3";
	}

	@Override
	public List<Coisa> coisas(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Coisa> l = new ArrayList<>();
		for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) {
			for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
				Estacionar.DeAntes d = VeiculosDoChunk.de(r, cx, cz);
				List<Carro> doAterro = null;
				Set<String> vistos = new HashSet<>();
				for (Carro c : d.carros()) {
					if (c.mestreX() >> 4 != cx || c.mestreZ() >> 4 != cz) {
						continue;
					}
					String familia = switch (c.tipo()) {
						case MOTO_DA_POLICIA -> "moto_da_policia";
						case PATINETE -> "patinete";
						case CAMINHAO_FORA_DE_ESTRADA -> "fora_de_estrada";
						case PECA_METADE_DIANTEIRA -> "carro_partido";
						case CAMINHAO_DE_LIXO -> {
							if (doAterro == null) {
								doAterro = NoAterroSanitario.perto(r, cx << 4, cz << 4, (cx << 4) + 15, (cz << 4) + 15);
							}
							yield doAterro.stream().anyMatch(a -> a.semente() == c.semente()) ? "caminhao_no_aterro" : null; // pela semente: o da rampa da 4C2 é outro Carro com a mesma (13/11/2026)
						}
						default -> null;
					};
					if (familia == null || !vistos.add(c.semente() + ":" + c.mestreX() + ":" + c.mestreZ())) {
						continue;
					}
					l.add(new Coisa(familia, c.x(), c.z(), familia + "_" + pose(c), Assinaturas.veiculo(c)[0] * 31 + familia.hashCode()));
				}
			}
		}
		return l;
	}

	/** A pose para o rótulo: de pé (de rodas, no cavalete), no descanso (a rolagem pequena das duas rodas) ou deitado (de lado). */
	static String pose(Carro c) {
		float r = Math.abs(c.rolagem());
		return r == 0 ? "de_pe" : r < 20 ? "no_descanso" : "deitado";
	}
}
