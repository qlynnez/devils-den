package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * O CARRO PARTIDO AO MEIO (a decoração parte 3, a frente 1C, 18/10/2026; a pendência da variação aprovada pelo dono em 17/10/2026, "o carro
 * cortado ao meio", o plano da variação §5.2). O SEDÃ da Frota de uma RODOVIA, de rodas, sozinho (fora do engarrafamento), com a FRENTE BATIDA
 * PESADA (a parede, uma quina ou a parede torta), em CHANCE deles: no mundo ele dá lugar às duas METADES (os tipos PECA_METADE_DIANTEIRA e
 * PECA_METADE_TRASEIRA, o sedã cortado pela função do lab/veiculos/_metade.py): a dianteira no lugar da frente dele, quase reta; a traseira
 * ARRANCADA para trás e girada. As duas na cor, na ferrugem e nas rodas dele, o vidro estourado, assentadas na pista. Proposta do agente; a
 * meta do plano: λ ≈ 0,15 por caminhada de 10 km de rodovia (o teto 0,3; medido no CarroPartidoTest).
 * <p>
 * ⚑ A Frota NÃO muda (o Frota.daEstrada e as peças da ficha do RodoviasDeAntesTest saem iguais): a troca é só no Estacionar.veiculosDoChunk (o
 * carro sai da lista do chunk e as metades entram, antes dos filtros). As peças soltas do carro (o para-choque, as miudezas) saem com ele.
 * Conta pura pela semente do carro (o sal SAL): os dois chunks concordam.
 */
public final class CarroPartido {
	/** O sal do carro partido (o plano da variação §9.4, reservado; o plano-onda1 §2.4). */
	public static final long SAL = 0xCA77_0044L;
	/** A chance do sedã batido de frente pesada, sozinho, na rodovia (proposta; o λ medido no CarroPartidoTest). */
	static final double CHANCE = 0.25;
	/** O deslocamento do meio de cada metade em relação ao meio do carro (px; o modelo da metade é centrado: lab/veiculos/_metade.py). */
	static final double FRENTE = 15;
	static final double TRAS = 19;

	private CarroPartido() {
	}

	/** O que o chunk troca: as sementes dos carros que partem e as metades deles. */
	public record Troca(Set<Long> partidos, List<Carro> metades) {
	}

	/** O carro (da Frota de uma rodovia) parte ao meio? O sedã de rodas, sozinho, com a frente batida pesada, em CHANCE deles. */
	public static boolean partido(Carro c) {
		if (c.tipo() != TipoDeCarro.SEDA || !c.deRodas() || c.fila() > 0) {
			return false;
		}
		int f = c.amassado(Amassado.Zona.FRENTE);
		if (f != Amassado.PAREDE && f != Amassado.QUINA_E && f != Amassado.QUINA_D && f != 7) {
			return false;
		}
		return (Povoados.mistura(c.semente() ^ SAL) >>> 11) * 0x1.0p-53 < CHANCE;
	}

	/**
	 * As duas metades do carro partido: a DIANTEIRA com o meio FRENTE px à frente do meio do carro, girada até 5 graus; a TRASEIRA com o meio
	 * TRAS px atrás, mais o ARRANCO de 0,6 a 1,6 bloco, girada de 12 a 40 graus para um lado. Na cor, na ferrugem e nas rodas do carro, o vidro
	 * estourado (2), sem amassado (a batida é o corte); assentadas na pista do trecho.
	 */
	public static List<Carro> metades(Carro c, Trecho t, Greide greide, Desgaste desgaste) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL ^ 0x3E7A_DE5L));
		double yaw = Math.toRadians(c.rumo());
		double fx = -Math.sin(yaw);
		double fz = Math.cos(yaw);
		double giroD = (r.nextDouble() - 0.5) * 10;
		double arranco = 0.6 + r.nextDouble();
		double giroT = (12 + r.nextDouble() * 28) * (r.nextBoolean() ? 1 : -1);
		double frente = FRENTE / 16.0;
		double tras = TRAS / 16.0 + arranco;
		Carro d = new Carro(TipoDeCarro.PECA_METADE_DIANTEIRA, c.x() + fx * frente, c.z() + fz * frente, c.chao(), (float) (c.rumo() + giroD),
				c.inclinacao(), 0, Postura.Apoio.CHAO, c.cor(), -1, c.ferrugem(), 2, c.rodas(), -1, -1, 0, 0, 0, Povoados.mistura(c.semente() ^ 0xD1A7L));
		d = Frota.assentarNaPista(d, t, greide, desgaste);
		Set<Long> daDianteira = new HashSet<>();
		for (Pegada.Celula cel : Pegada.celulas(d)) {
			daDianteira.add(((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL));
		}
		// a traseira não divide coluna com a dianteira: arrancada mais 0,4 bloco de cada vez, até 6 vezes (o giro a joga contra a outra)
		Carro tr = null;
		for (int k = 0; k <= 6; k++) {
			tr = Frota.assentarNaPista(new Carro(TipoDeCarro.PECA_METADE_TRASEIRA, c.x() - fx * tras, c.z() - fz * tras, c.chao(),
					(float) (c.rumo() + giroT), c.inclinacao(), 0, Postura.Apoio.CHAO, c.cor(), -1, c.ferrugem(), 2, c.rodas(), -1, -1, 0, 0, 0,
					Povoados.mistura(c.semente() ^ 0x7A5EL)), t, greide, desgaste);
			boolean divide = false;
			for (Pegada.Celula cel : Pegada.celulas(tr)) {
				divide |= daDianteira.contains(((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL));
			}
			if (!divide) {
				break;
			}
			tras += 0.4;
		}
		return List.of(d, tr);
	}

	/**
	 * A troca do chunk (o retângulo da Frota.perto, com a mesma janela e o mesmo pedaço de pé da rodovia que termina numa metrópole): os
	 * carros das rodovias perto que partem e as metades deles.
	 */
	public static Troca perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		Set<Long> partidos = new HashSet<>();
		List<Carro> metades = new ArrayList<>();
		int a = TipoDeCarro.ALCANCE_DA_RUA;
		for (Trecho t : rodovias.trechosPerto(x0, z0, x1, z1)) {
			if (t.rua() || t.ferrovia()) {
				continue;
			}
			double[] dePe = null;
			for (Carro c : Frota.daEstrada(rodovias, t)) {
				if (!partido(c) || c.x() < x0 - a || c.x() > x1 + a + 1 || c.z() < z0 - a || c.z() > z1 + a + 1) {
					continue;
				}
				if (dePe == null) {
					dePe = rodovias.faixaConstruida(t, x0, z0, x1, z1);
					if (dePe == null) {
						dePe = new double[] {-Double.MAX_VALUE, Double.MAX_VALUE};
					}
				}
				double s = Povoados.posicao(t, c.x(), c.z()).estacao();
				if (s < dePe[0] || s > dePe[1]) {
					continue;
				}
				partidos.add(c.semente());
				metades.addAll(metades(c, t, rodovias.greide(), rodovias.desgaste()));
			}
		}
		return new Troca(partidos, metades);
	}
}
