package com.devilsden.carros;

import java.util.List;

import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.PassagensDaRodovia;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * OS CARROS E O TRILHO (M4A1a, rodada 2; plano §3.12 e critica 3.6): nenhum veículo em cima da via, a não ser na
 * passagem de nível o carro "de rodas no asfalto" (a cena do carro parado entre as cancelas): o enterrado na areia, o do
 * barranco, o virado e a moto deitada não ficam ali, porque a célula do meio deles "entra sempre" (Estacionar) e
 * apagaria o trilho embutido (o TRILHO_NA_PASSAGEM, no bloco do asfalto, ou no da laje na pista de meio bloco). O de rodas
 * fica, se a célula do meio dele ficar acima desse bloco (a Pegada: o chão dele é o topo da pista). Também sai o carro
 * batido num poste de luz que não nasce (PassagensDaRodovia.apagaPoste: o poste a menos de meia largura + 2,5 do trilho,
 * ou em cima da cancela). Só geometria e o greide da rodovia: os trilhos que passam perto dela e as colunas do carro
 * (Pegada). Conta pura (NoTrilhoTest).
 */
public final class NoTrilho {
	/** Uma coluna do carro a menos disto do eixo do trilho está em cima da via (a berma inteira e meio bloco). */
	static final double CORREDOR = Ferrovias.MEIA_LARGURA + 0.5;

	private NoTrilho() {
	}

	/** O carro encosta na via de algum dos trilhos (alguma coluna dele a menos de CORREDOR do eixo)? */
	static boolean naVia(Carro c, List<Trilho> trilhos) {
		if (trilhos.isEmpty()) {
			return false;
		}
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			if (PassagensDaRodovia.distancia(trilhos, cel.x() + 0.5, cel.z() + 0.5, CORREDOR) < CORREDOR) {
				return true;
			}
		}
		return false;
	}

	/**
	 * O bloco do trilho embutido na coluna (x, z) da rodovia: o do asfalto, ou o da laje onde o greide pede meio bloco (o
	 * Trilhos troca a laje pelo TRILHO_NA_PASSAGEM de meia altura).
	 */
	static int blocoDoTrilho(Trecho t, Greide greide, int x, int z) {
		Posicao p = Povoados.posicao(t, x + 0.5, z + 0.5);
		double h = greide.altura(t, Math.max(0, Math.min(t.comprimento(), p.estacao())));
		int y = (int) Math.floor(h);
		return h - y >= 0.5 ? y + 1 : y;
	}

	/** O carro pode ficar onde está: longe da via, ou nela de rodas no asfalto, com a célula do meio acima do trilho embutido. */
	static boolean pode(Carro c, Trecho t, Greide greide, List<Trilho> trilhos) {
		if (!naVia(c, trilhos)) {
			return true;
		}
		return c.deRodas() && c.apoio() == Postura.Apoio.CHAO && !c.tipo().categoria.duasRodas()
				&& c.mestreY() > blocoDoTrilho(t, greide, c.mestreX(), c.mestreZ());
	}

	/** Tira dos carros da rodovia os que não podem ficar na via e os batidos num poste que não nasce. */
	static void conferir(Trecho t, Greide greide, PassagensDaRodovia passagens, List<Carro> carros) {
		if (passagens == null || passagens.trilhos().isEmpty()) {
			return;
		}
		carros.removeIf(c -> {
			if (NoPoste.batidoNoPoste(c)) {
				int[] p = NoPoste.poste(c);
				if (passagens.apagaPoste(p[0], p[1], null, 0)) {
					return true;
				}
			}
			return !pode(c, t, greide, passagens.trilhos());
		});
	}
}
