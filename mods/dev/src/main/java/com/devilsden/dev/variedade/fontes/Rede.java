package com.devilsden.dev.variedade.fontes;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.dev.variedade.Fonte;
import com.devilsden.ruinas.energia.LinhasDeTransmissao;
import com.devilsden.ruinas.energia.LinhasDoMundo;
import com.devilsden.ruinas.energia.SubestacoesDasCidades;
import com.devilsden.ruinas.energia.SubestacoesDoMundo;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * A FONTE "rede" (a autoauditoria 2A, 17/10/2026; o plano da variação §9.6 e §11): as subestações das cidades (o meio da cerca no
 * retângulo; a família "subestacao", o rótulo e a assinatura pela FORMA do desenho, DesenhosDaEnergia.Desenho.forma: a catraca "a forma da
 * subestação ≤ 0,8 repetição por caminhada") e as torres das linhas de alta tensão (a família "torre"; o rótulo, o estado; a assinatura, o
 * estado com o giro). Guardadas por mundo (o de(Rodovias) das frentes).
 */
public final class Rede implements Fonte {
	static final PorMundo<SubestacoesDoMundo> SUBESTACOES = new PorMundo<>(SubestacoesDoMundo::de);
	static final PorMundo<LinhasDoMundo> LINHAS = new PorMundo<>(LinhasDoMundo::de);

	@Override
	public String nome() {
		return "rede";
	}

	@Override
	public List<Coisa> coisas(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Coisa> l = new ArrayList<>();
		for (SubestacoesDasCidades.Sitio s : SUBESTACOES.de(r).subestacoes(x0, z0, x1, z1)) {
			int[] q = s.retangulo();
			double mx = (q[0] + q[2]) / 2.0;
			double mz = (q[1] + q[3]) / 2.0;
			if (mx < x0 || mx > x1 + 1 || mz < z0 || mz > z1 + 1) {
				continue;
			}
			String forma = s.desenho().forma();
			l.add(new Coisa("subestacao", mx, mz, forma, Povoados.mistura(forma.hashCode())));
		}
		for (LinhasDoMundo.TorreNaLinha tl : LINHAS.de(r).torres(x0, z0, x1, z1)) {
			LinhasDeTransmissao.Torre t = tl.linha().torres().get(tl.indice());
			if (t.x() < x0 || t.x() > x1 || t.z() < z0 || t.z() > z1) {
				continue;
			}
			l.add(new Coisa("torre", t.x() + 0.5, t.z() + 0.5, t.estado().name(), Povoados.mistura(t.estado().ordinal() * 31L + t.giro())));
		}
		return l;
	}
}
