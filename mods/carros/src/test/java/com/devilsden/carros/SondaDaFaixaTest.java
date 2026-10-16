package com.devilsden.carros;

import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.QuedaNaMetropole;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Regra;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Regras;
import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/** Sonda temporária da faixa larga (não vai para o commit): o avião posto com e sem a catástrofe, no mundo 11. */
class SondaDaFaixaTest {
	@Test
	void sonda() {
		for (int vez = 0; vez < 2; vez++) {
			Regras regras = Regras.PADRAO.comTodas(true);
			if (vez == 1) {
				regras = regras.sem(Regra.FAIXA_LARGA, Regra.FOGO_ESPALHADO, Regra.DEGRADE_FORTE, Regra.ASA_ARRANCA);
			}
			DevilsDenCarros.esquecerOMundo();
			QuedasNaMetropole.esquecer();
			Rodovias mundo = new Rodovias(HashDeAntes.povoados(HashDeAntes.MUNDO), RelevoDeMentira::chao, HashDeAntes.vulcoes(HashDeAntes.MUNDO),
					(x, z) -> HashDeAntes.PESOS, regras);
			long cores = Avioes.mundo(mundo);
			Map<String, Integer> conta = new TreeMap<>();
			Map<String, Integer> classes = new TreeMap<>();
			int quedas = 0;
			for (Povoado m : QuedasNaMetropoleTest.metropoles(mundo)) {
				PlantaDaMetropole pl = mundo.plantaDaMetropole(m);
				QuedaNaMetropole.Plano q = pl.queda();
				if (q == null) {
					continue;
				}
				quedas++;
				QuedasNaMetropole.Plano p = QuedasNaMetropole.calcular(pl, mundo, cores);
				QuedasNaMetropole.Medidas md = p.medidas();
				String j = q.jeito().name().toLowerCase();
				conta.merge(j + ".pedidas", md.pedidas(), Integer::sum);
				conta.merge(j + ".postas", md.postas(), Integer::sum);
				conta.merge(j + ".quedas", 1, Integer::sum);
				for (QuedasNaMetropole.Posta po : md.onde()) {
					conta.merge(j + ".naCena." + po.naCena(), 1, Integer::sum);
				}
				conta.merge(j + ".cauda." + md.cauda() + "_pedida_" + q.cauda().pose(), 1, Integer::sum);
				for (QuedaNaMetropole.Corte co : q.cortes()) {
					classes.merge(co.classe().letra, 1, Integer::sum);
				}
				conta.merge("ms", (int) md.ms(), Integer::sum);
			}
			System.out.printf("[sonda] vez %d (%s): %d quedas; %s; classes %s%n", vez, vez == 0 ? "com a catástrofe" : "sem", quedas, conta, classes);
		}
	}
}
