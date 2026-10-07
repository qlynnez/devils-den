package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * O Leito (o mobiliário das ruas, ajuste do M4a): a coluna em volta de um cruzamento vira o que a Estrada
 * faz dela (a mesma regra), e o quadrado da esquina é sempre calçada, onde fica o poste do semáforo.
 */
class LeitoTest {
	/** As quatro meias-ruas de um nó em (0, 0), na ordem da planta (as norte-sul antes das leste-oeste). */
	private static List<Trecho> cruz(Via norteSul, Via lesteOeste) {
		Povoado no = new Povoado(Povoados.Tipo.CRUZAMENTO, 0, 0, 0, 1);
		Povoado n = new Povoado(Povoados.Tipo.CRUZAMENTO, 0, -48, 0, 2);
		Povoado s = new Povoado(Povoados.Tipo.CRUZAMENTO, 0, 48, 0, 3);
		Povoado o = new Povoado(Povoados.Tipo.CRUZAMENTO, -48, 0, 0, 4);
		Povoado l = new Povoado(Povoados.Tipo.CRUZAMENTO, 48, 0, 0, 5);
		List<Trecho> ruas = new ArrayList<>();
		ruas.add(trecho(n, no, norteSul));
		ruas.add(trecho(no, s, norteSul));
		ruas.add(trecho(o, no, lesteOeste));
		ruas.add(trecho(no, l, lesteOeste));
		return ruas;
	}

	private static Trecho trecho(Povoado a, Povoado b, Via via) {
		return via == Via.AVENIDA ? Povoados.avenida(a, b) : Povoados.rua(a, b);
	}

	private static String mapa(List<Trecho> ruas, int raio) {
		StringBuilder sb = new StringBuilder();
		for (int z = -raio; z <= raio; z++) {
			for (int x = -raio; x <= raio; x++) {
				Leito l = Leito.em(ruas, x, z);
				sb.append(l == null ? ' ' : switch (l.faixa()) {
					case PISTA -> 'a';
					case CALCADA -> 'c';
					case CANTEIRO -> '#';
					case FORA -> '.';
				});
			}
			sb.append('\n');
		}
		return sb.toString();
	}

	@Test
	void oCruzamentoDaRuaComARua() {
		// a vila: o asfalto é a cruz de 5 blocos, a calçada contorna as esquinas
		String esperado = String.join("\n",
				".....ccaaaaacc.....",
				".....ccaaaaacc.....",
				".....ccaaaaacc.....",
				".....ccaaaaacc.....",
				".....ccaaaaacc.....",
				"cccccccaaaaaccccccc",
				"cccccccaaaaaccccccc",
				"aaaaaaaaaaaaaaaaaaa",
				"aaaaaaaaaaaaaaaaaaa",
				"aaaaaaaaaaaaaaaaaaa",
				"aaaaaaaaaaaaaaaaaaa",
				"aaaaaaaaaaaaaaaaaaa",
				"cccccccaaaaaccccccc",
				"cccccccaaaaaccccccc",
				".....ccaaaaacc.....",
				".....ccaaaaacc.....",
				".....ccaaaaacc.....",
				".....ccaaaaacc.....",
				".....ccaaaaacc.....") + "\n";
		String feito = mapa(cruz(Via.RUA, Via.RUA), 9);
		System.out.println("[medida] o cruzamento de rua com rua, pelo Leito:\n" + feito);
		assertEquals(esperado, feito);
	}

	@Test
	void oQuadradoDaEsquinaECalcada() {
		for (Via ns : Via.values()) {
			for (Via lo : Via.values()) {
				// só as ruas da cidade: a rodovia não tem calçada, e a ferrovia (M4A1a) não é rua
				if (!ns.rua() || !lo.rua()) {
					continue;
				}
				List<Trecho> ruas = cruz(ns, lo);
				int ons = (int) Math.ceil(ns.meiaPista);
				int olo = (int) Math.ceil(lo.meiaPista);
				for (int sx = -1; sx <= 1; sx += 2) {
					for (int sz = -1; sz <= 1; sz += 2) {
						for (int dx = 0; dx <= 1; dx++) {
							for (int dz = 0; dz <= 1; dz++) {
								int x = sx * (ons + dx);
								int z = sz * (olo + dz);
								Leito l = Leito.em(ruas, x, z);
								assertNotNull(l);
								assertEquals(Leito.Faixa.CALCADA, l.faixa(), ns + " x " + lo + " em " + x + "," + z);
							}
						}
					}
				}
			}
		}
	}

	@Test
	void aFaixaEAMesmaDaEstrada() {
		assertEquals(Leito.Faixa.CANTEIRO, Leito.faixa(Via.AVENIDA, 1.0));
		assertEquals(Leito.Faixa.PISTA, Leito.faixa(Via.AVENIDA, 1.5));
		assertEquals(Leito.Faixa.PISTA, Leito.faixa(Via.RUA, 2.0));
		assertEquals(Leito.Faixa.CALCADA, Leito.faixa(Via.RUA, 3.0));
		assertEquals(Leito.Faixa.CALCADA, Leito.faixa(Via.RODOVIA, 4.0));
		assertEquals(Leito.Faixa.FORA, Leito.faixa(Via.RUA, 4.5));
		assertEquals(Leito.Faixa.FORA, Leito.faixa(Via.AVENIDA, 7.5));
	}
}
