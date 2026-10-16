package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.QuedaNaMetropole.Corte;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Plano;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Regra;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Regras;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/** Sonda temporária (não vai para o commit): as paredes sozinhas dos golpeados com cada regra da catástrofe desligada. */
class SondaDasParedesTest {
	@Test
	void sonda() {
		Regra[][] variantes = {{}, {Regra.DEGRADE_FORTE}, {Regra.FOGO_ESPALHADO}, {Regra.FAIXA_LARGA}, {Regra.FAIXA_LARGA, Regra.FOGO_ESPALHADO,
				Regra.DEGRADE_FORTE, Regra.ASA_ARRANCA, Regra.CAMA_DA_CAUDA}};
		for (Regra[] sem : variantes) {
			Regras regras = Regras.PADRAO.comTodas(true).sem(sem);
			int quedas = 0;
			int paredes = 0;
			int predios = 0;
			List<String> ex = new ArrayList<>();
			Rodovias r = QuedaNaMetropoleTest.mundo(11);
			for (Povoado m : QuedaNaMetropoleTest.metropoles(r)) {
				if (quedas >= 110) {
					break;
				}
				PlantaDaMetropole pl = QuedaNaMetropoleTest.planta(r, m, regras);
				Plano q = pl.queda();
				if (q == null) {
					continue;
				}
				quedas++;
				for (Corte co : q.cortes()) {
					if (!co.classe().golpe()) {
						continue;
					}
					List<Volume> etapas = new ArrayList<>();
					Volume v = Arquiteto.projetar(co.predio(), pl.explosoes(), Arquiteto.naQueda(q, co.predio()), Set.of(), etapas);
					int[] f = Balanco.finos(v, etapas.get(0));
					if (f[1] > 0) {
						paredes += f[1];
						predios++;
						if (ex.size() < 4) {
							ex.add(quedas + ":" + co.classe() + ":" + co.predio().tipo() + ":" + f[1]);
						}
					}
				}
			}
			System.out.printf("[sonda] sem %s: %d quedas, %d paredes sozinhas em %d prédios %s%n", java.util.Arrays.toString(sem), quedas, paredes, predios, ex);
		}
	}
}
