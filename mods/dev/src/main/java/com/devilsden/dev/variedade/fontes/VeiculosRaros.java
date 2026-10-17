package com.devilsden.dev.variedade.fontes;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.devilsden.carros.Carro;
import com.devilsden.carros.Estacionar;
import com.devilsden.carros.TipoDeCarro;
import com.devilsden.carros.Variacoes;
import com.devilsden.dev.variedade.Assinaturas;
import com.devilsden.dev.variedade.Fonte;
import com.devilsden.ruinas.estrada.Rodovias;

/**
 * A FONTE "veiculos_raros" (a autoauditoria 2A, 17/10/2026; o plano da variação §9.6, o contrato 6 da §8): cada variação rara dos veículos
 * decorados (Variacoes.rotulo: a bagagem no teto, a bicicleta em cima, a moto na caçamba, o baú de entrega, a carga espalhada; só a que
 * aparece) e o caminhão de lixo (o NaColeta, no meio-fio das ruas de comércio), contados no chunk do mestre, pelos mesmos veículos que o
 * mundo põe (Estacionar.veiculosDoChunk). A família e o rótulo: o nome da variação; a assinatura: a ficha idêntica do veículo
 * (Assinaturas.veiculo, o nível 0) com o nome (duas iguais na caminhada: o mesmo veículo raro duas vezes, o que o limite duro reprova).
 */
public final class VeiculosRaros implements Fonte {
	@Override
	public String nome() {
		return "veiculos_raros";
	}

	@Override
	public List<Coisa> coisas(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Coisa> l = new ArrayList<>();
		for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) {
			for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
				Estacionar.DeAntes d = VeiculosDoChunk.de(r, cx, cz);
				Set<String> vistos = new HashSet<>();
				for (Carro c : d.comVariacao()) {
					por(l, vistos, c, cx, cz, Variacoes.rotulo(c));
				}
				for (Carro c : d.carros()) {
					if (c.tipo() == TipoDeCarro.CAMINHAO_DE_LIXO) {
						por(l, vistos, c, cx, cz, "caminhao_de_lixo");
					}
				}
			}
		}
		return l;
	}

	private static void por(List<Coisa> l, Set<String> vistos, Carro c, int cx, int cz, String rotulo) {
		if (rotulo == null || c.mestreX() >> 4 != cx || c.mestreZ() >> 4 != cz || !vistos.add(c.semente() + ":" + c.mestreX() + ":" + c.mestreZ())) {
			return;
		}
		l.add(new Coisa(rotulo, c.x(), c.z(), rotulo, Assinaturas.veiculo(c)[0] * 31 + rotulo.hashCode()));
	}
}
