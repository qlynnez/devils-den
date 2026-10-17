package com.devilsden.dev.variedade.fontes;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.dev.variedade.Fonte;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.residuos.AterrosSanitarios;
import com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo;
import com.devilsden.ruinas.residuos.PlantaDoAterroSanitario;

/**
 * A FONTE "aterro" (a autoauditoria 2A, 17/10/2026; o plano da variação §9.6 e §11: "o aterro raro como o presídio"): os aterros sanitários
 * cujo meio cai no retângulo (AterrosSanitariosDoMundo, guardado por mundo). A família "aterro_sanitario"; o rótulo, a forma (os níveis, as
 * lagoas e a frente); a assinatura, a forma com o tamanho (dois iguais na caminhada: a mesma obra duas vezes). A raridade de longe (até 1 a
 * 512 por caminhada) e a faixa do censo são do medidor (Medicao.estruturas e Medicao.pontos, pelo AterrosSanitariosDoMundo.perto).
 */
public final class Aterro implements Fonte {
	static final PorMundo<AterrosSanitariosDoMundo> ATERROS = new PorMundo<>(AterrosSanitariosDoMundo::de);

	/** Os aterros do mundo (o mesmo objeto para o medidor e a fonte). */
	public static AterrosSanitariosDoMundo de(Rodovias r) {
		return ATERROS.de(r);
	}

	@Override
	public String nome() {
		return "aterro";
	}

	@Override
	public List<Coisa> coisas(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Coisa> l = new ArrayList<>();
		for (PlantaDoAterroSanitario p : de(r).perto(x0, z0, x1, z1, 0)) {
			AterrosSanitarios.Sitio s = p.sitio();
			double mx = (s.x0() + s.x1()) / 2.0;
			double mz = (s.z0() + s.z1()) / 2.0;
			if (mx < x0 || mx > x1 + 1 || mz < z0 || mz > z1 + 1) {
				continue;
			}
			String forma = s.niveis() + "_niveis_" + p.lagoas() + "_lagoas_" + s.frente();
			long a = Povoados.mistura(Povoados.mistura(forma.hashCode()) * 31 + s.largura() * 1009L + s.fundo());
			l.add(new Coisa("aterro_sanitario", mx, mz, forma, a));
		}
		return l;
	}
}
