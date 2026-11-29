package com.devilsden.ruinas.estrada;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Volume;

import java.util.List;

/**
 * O peso em bytes dos valores dos guardados do Rodovias (a frente B1 da rota nova, 28/11/2026): uma conta barata do que cada valor guarda,
 * calibrada pelo peso MEDIDO (o heap depois de um GC completo com o guardado cheio e vazio: o PesoDosGuardadosTest). Os números são da JVM
 * de 64 bits com os ponteiros comprimidos (o jogo e os testes): o cabeçalho de 12 bytes, a referência de 4, tudo alinhado em 8.
 */
public final class PesoDosGuardados {
	private PesoDosGuardados() {
	}

	/**
	 * O volume de um prédio: as células (a peça, uma referência de 4 bytes, e o rumo, 1 byte) e as marcas (o registro de 40 bytes na lista,
	 * e o índice das marcas, um HashMap com a chave Long, quando alguém procura uma).
	 */
	public static long volume(Volume v) {
		long celulas = (long) v.largura * v.altura * v.profundidade;
		long marcas = v.marcas().size() + v.numeros().size() + v.colados().size();
		return 200 + 5 * celulas + 100 * marcas;
	}

	/**
	 * A sinalização de uma cidade ou de uma rodovia: os objetos (cada um com os blocos dele), as pinturas, as tampas e os hidrantes. A
	 * pintura, a tampa e o hidrante levam também o que a cidade guarda por chunk e por rua junto deles (os mapas com a chave Long). Calibrado
	 * no mapa do jogo (a revisão da B1, 29/11/2026): as cidades com a razão 1,03 e as rodovias (só objetos e blocos) com 1,24.
	 */
	public static long sinalizacao(Sinalizacao s) {
		long n = 256 + 200L * s.pinturas().size() + 160L * s.tampas().size() + 120L * s.hidrantes().size();
		for (List<Sinalizacao.Objeto> l : List.of(s.objetos(), s.parte3(), s.parte2R())) {
			for (Sinalizacao.Objeto o : l) {
				n += 120 + 56L * o.blocos().size();
			}
		}
		return n;
	}

	/**
	 * Os bloqueios de uma cidade: cada bloqueio com os blocos, os veículos e as reservas dele, e as barricadas dos moradores (a 3R: as peças,
	 * os carros, os móveis e as reservas; a revisão da B1).
	 */
	public static long bloqueios(Bloqueios b) {
		long n = 256;
		for (Bloqueios.Bloqueio k : b.lista()) {
			n += 256 + 56L * k.blocos().size() + 64L * k.veiculos().size() + 48L * k.reservas().size();
		}
		for (Bloqueios.Barricada k : b.barricadas()) {
			n += 256 + 40L * k.pecas().size() + 64L * k.carros().size() + 40L * k.moveis().size() + 48L * k.reservas().size();
		}
		return n;
	}

	/**
	 * A planta de uma cidade, de uma ruína ou de um posto: o peso por prédio (o prédio, o lote e a parte dele das ruas, das alturas e do chão
	 * da planta). A da metrópole e a da vila, ~480 bytes por prédio (a razão 1,1 no mapa do jogo, 29/11/2026); a da ruína e a do posto, que
	 * não têm ruas nem alturas, ~150 (a revisão da B1: a conta de cidade pesava 5,8 vezes o medido nelas).
	 */
	public static long planta(Planta p) {
		if (p instanceof com.devilsden.ruinas.cidade.PlantaDaRuina) {
			return 200 + 150L * p.predios().size();
		}
		if (p instanceof com.devilsden.ruinas.cidade.PlantaDaRodovia) {
			return 96 + 150L * p.predios().size();
		}
		return 2048 + 480L * p.predios().size();
	}
}
