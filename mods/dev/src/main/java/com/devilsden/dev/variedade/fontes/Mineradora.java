package com.devilsden.dev.variedade.fontes;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.dev.variedade.Fonte;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * A FONTE "mineradora" (a decoração parte 3, a frente 1M, 18/10/2026; a linha reservada no Fontes.TODAS): as minas cujo meio cai no
 * retângulo (MineradorasDoMundo.minas, guardado por mundo). A família "mineradora"; o rótulo, a forma (a pequena ou a grande, as bancadas, a
 * encosta ou o poço e a rocha); a assinatura, a forma com o tamanho (duas iguais na caminhada: a mesma obra duas vezes). A raridade de longe
 * (a rara, com o teto do aterro: até 0,12 por caminhada de 10 km, o MineradorasTest) é do medidor.
 */
public final class Mineradora implements Fonte {
	static final PorMundo<MineradorasDoMundo> MINAS = new PorMundo<>(MineradorasDoMundo::de);

	/** As minas do mundo (o mesmo objeto para o medidor e a fonte). */
	public static MineradorasDoMundo de(Rodovias r) {
		return MINAS.de(r);
	}

	@Override
	public String nome() {
		return "mineradora";
	}

	@Override
	public List<Coisa> coisas(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Coisa> l = new ArrayList<>();
		for (MineradorasDoMundo.Mina m : de(r).minas(x0, z0, x1, z1)) {
			double mx = (m.x0() + m.x1()) / 2.0;
			double mz = (m.z0() + m.z1()) / 2.0;
			if (mx < x0 || mx > x1 + 1 || mz < z0 || mz > z1 + 1) {
				continue;
			}
			String forma = m.assinatura().substring(0, Math.max(0, m.assinatura().lastIndexOf('_')));
			l.add(new Coisa("mineradora", mx, mz, forma, Povoados.mistura(m.assinatura().hashCode())));
		}
		return l;
	}
}
