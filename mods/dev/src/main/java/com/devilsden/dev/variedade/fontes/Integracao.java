package com.devilsden.dev.variedade.fontes;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.carros.Carro;
import com.devilsden.carros.Estacionar;
import com.devilsden.carros.TipoDeCarro;
import com.devilsden.dev.variedade.Fonte;
import com.devilsden.ruinas.cidade.PontosDeColeta;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A FONTE "integracao" (a autoauditoria 2A, 17/10/2026; o plano da variação §9.6 e §11, a complementaridade): o PAR veículo e lixo. Cada
 * caminhão de lixo (o NaColeta) no chunk do mestre: "caminhao_na_coleta" se ele está numa rua de cidade (o trecho mais perto a até 12
 * blocos é rua) e a até JUNTO de uma caçamba; "caminhao_fora_da_rua" ou "caminhao_sem_cacamba" no contrário (os dois: o limite é 0).
 */
public final class Integracao implements Fonte {
	/** A distância do caminhão à caçamba mais perto que ainda é "junto" (blocos). */
	public static final double JUNTO = 24;

	@Override
	public String nome() {
		return "integracao";
	}

	@Override
	public List<Coisa> coisas(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Coisa> l = new ArrayList<>();
		for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) {
			for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
				Estacionar.DeAntes d = VeiculosDoChunk.de(r, cx, cz);
				for (Carro c : d.carros()) {
					if (c.tipo() != TipoDeCarro.CAMINHAO_DE_LIXO || c.mestreX() >> 4 != cx || c.mestreZ() >> 4 != cz) {
						continue;
					}
					int x = (int) Math.floor(c.x());
					int z = (int) Math.floor(c.z());
					boolean naRua = false;
					for (Trecho t : r.trechosPerto(x - 12, z - 12, x + 12, z + 12)) {
						naRua |= t.rua();
					}
					double melhor = Double.MAX_VALUE;
					for (PontosDeColeta.Ponto q : PontosDeColeta.perto(r, x - 32, z - 32, x + 32, z + 32)) {
						if (q.tipo() == PontosDeColeta.Tipo.CACAMBA) {
							melhor = Math.min(melhor, Math.hypot(c.x() - q.x(), c.z() - q.z()));
						}
					}
					String f = !naRua ? "caminhao_fora_da_rua" : melhor > JUNTO ? "caminhao_sem_cacamba" : "caminhao_na_coleta";
					l.add(new Coisa(f, c.x(), c.z(), f, c.semente()));
				}
			}
		}
		return l;
	}
}
