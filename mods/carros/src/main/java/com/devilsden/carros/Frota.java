package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * ONDE FICAM OS CARROS (M4a; o pedido do dono, 03/10/2026: "carros enferrujados e abandonados no meio
 * da estrada"). Os números são proposta do agente. Em cada trecho (rodovia, rua ou avenida), sorteado
 * uma vez pela semente do trecho e guardado:
 * - na RODOVIA, um carro a cada ~150 blocos, na faixa da direita do sentido dele (anda-se pela
 *   direita) ou meio no acostamento; e, em 10% dos lugares, um ENGARRAFAMENTO de 3 a 8 carros em
 *   fila, na mesma faixa;
 * - na RUA, um a cada ~75, estacionado junto ao meio-fio (às vezes no meio da rua);
 * - na AVENIDA, um a cada ~60, numa das duas faixas de cada lado do canteiro;
 * - 10% BATIDOS (tortos, em qualquer lugar da pista) e alguns CAPOTADOS (3% na rodovia, 1,5% na rua);
 * - cada um com a sua cor desbotada, a ferrugem (sempre: pouca, média ou muita; o pedido é de carros
 *   enferrujados), os vidros (inteiros, trincados ou sem), as rodas (com pneu, só o aro ou sem roda),
 *   às vezes com uma porta aberta ou faltando ([[nada-com-cara-de-padrao]]);
 * - nunca nos trechos destruídos, nas pontas (os cruzamentos), nas praças do centro (onde a rua chega
 *   no meio da vila ou da metrópole) nem onde a estrada sobe mais de 0,75 bloco ao longo do carro.
 * Os carros dos estacionamentos e dos postos estão em Vagas. Conta pura (CarrosTest).
 */
public final class Frota {
	/** As cores, desbotadas pelo sol: branco, prata, preto, vermelho, azul, verde, bege, amarelo, laranja e cinza-azulado. */
	static final int[] PALETA = {0xD8D4C8, 0xA8AAAC, 0x3C3C3E, 0x9C3A2E, 0x4A6688, 0x5A7050, 0xC2AE86, 0xC8A640, 0xB86A34, 0x6E7A84};
	private static final Map<Long, List<Carro>> GUARDADAS = new ConcurrentHashMap<>();

	private Frota() {
	}

	/** Os carros do trecho, sorteados uma vez e guardados. */
	public static List<Carro> daEstrada(Trecho t, Greide greide, Desgaste desgaste) {
		if (GUARDADAS.size() > 8192) {
			GUARDADAS.clear();
		}
		return GUARDADAS.computeIfAbsent(t.semente(), k -> sortear(t, greide, desgaste));
	}

	/**
	 * Os carros cujo meio fica no retângulo [x0, x1] × [z0, z1] (alargado de 5 blocos, o tamanho de um
	 * carro). Da rodovia que termina numa metrópole, só os do pedaço de pé (Rodovias.faixaConstruida).
	 */
	public static List<Carro> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Carro> perto = new ArrayList<>();
		for (Trecho t : rodovias.trechosPerto(x0, z0, x1, z1)) {
			double[] dePe = rodovias.faixaConstruida(t, x0, z0, x1, z1);
			for (Carro c : daEstrada(t, rodovias.greide(), rodovias.desgaste())) {
				if (c.x() < x0 - 5 || c.x() > x1 + 6 || c.z() < z0 - 5 || c.z() > z1 + 6) {
					continue;
				}
				if (dePe != null) {
					double s = Povoados.posicao(t, c.x(), c.z()).estacao();
					if (s < dePe[0] || s > dePe[1]) {
						continue;
					}
				}
				perto.add(c);
			}
		}
		return perto;
	}

	static List<Carro> sortear(Trecho t, Greide greide, Desgaste desgaste) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(t.semente() ^ 0xCA77_0001L));
		Via via = t.via();
		double comprimento = t.comprimento();
		double espaco = switch (via) {
			case RODOVIA -> 150;
			case AVENIDA -> 60;
			case RUA -> 75;
		};
		double margemA = margem(t.a(), via);
		double margemB = margem(t.b(), via);
		List<Carro> carros = new ArrayList<>();
		double s = margemA + r.nextDouble() * espaco * 0.6;
		while (s < comprimento - margemB) {
			if (via == Via.RODOVIA && r.nextDouble() < 0.1) {
				// o engarrafamento: de 3 a 8 carros em fila, na mesma faixa
				int n = 3 + r.nextInt(6);
				int sentido = r.nextBoolean() ? 1 : -1;
				double si = s;
				for (int k = 0; k < n && si < comprimento - margemB; k++) {
					TipoDeCarro tipo = TipoDeCarro.sortear(r.nextDouble());
					double lado = sentido * (1.75 + (r.nextDouble() - 0.5) * 0.4);
					Carro c = carro(t, greide, desgaste, r, tipo, si, lado, sentido, false, n);
					if (c != null) {
						carros.add(c);
					}
					si += tipo.comprimento / 16.0 + 1.2 + r.nextDouble() * 2.5;
				}
				s = si + espaco * (0.5 + r.nextDouble());
				continue;
			}
			TipoDeCarro tipo = TipoDeCarro.sortear(r.nextDouble());
			boolean batido = r.nextDouble() < 0.1;
			int sentido = r.nextBoolean() ? 1 : -1;
			double lado = switch (via) {
				case RODOVIA -> r.nextDouble() < 0.25 ? sentido * 3.4 : sentido * (1.75 + (r.nextDouble() - 0.5) * 0.5);
				case RUA -> r.nextDouble() < 0.15 ? sentido * 0.6 : sentido * 1.55;
				case AVENIDA -> sentido * (r.nextBoolean() ? 2.6 : 4.4);
			};
			if (batido) {
				lado = (r.nextDouble() * 2 - 1) * (via.meiaPista - 1);
			}
			Carro c = carro(t, greide, desgaste, r, tipo, s, lado, sentido, batido, 0);
			if (c != null) {
				carros.add(c);
			}
			s += Math.max(tipo.comprimento / 16.0 + 2, espaco * (0.3 + 1.4 * r.nextDouble()));
		}
		return carros;
	}

	/** Na ponta da rua que chega no centro da vila ou da metrópole, a praça cobre a pista: os carros ficam antes dela. */
	private static double margem(Povoados.Povoado no, Via via) {
		if (via == Via.RODOVIA) {
			return 40;
		}
		return switch (no.tipo()) {
			case METROPOLE -> PlantaDaMetropole.PRACA * Math.sqrt(2) + 4;
			case VILA -> PlantaDaVila.PRACA * Math.sqrt(2) + 4;
			default -> 9;
		};
	}

	/** Como o carro está, sorteado antes do lugar (a sequência do sorteio não muda se o carro não couber). */
	record Sorteio(int cor, int ferrugem, int vidro, int rodas, int portaAberta, int portaFaltando, boolean capotado, double giro, long semente) {
		Carro em(TipoDeCarro tipo, double x, double z, double chao, float rumo, float inclinacao, int fila) {
			return new Carro(tipo, x, z, chao, rumo, this.capotado ? 0 : inclinacao, this.cor, this.ferrugem, this.vidro, this.rodas, this.portaAberta,
					this.portaFaltando, this.capotado, fila, this.semente);
		}
	}

	/** O estado de um carro: a cor, a ferrugem (sempre alguma), os vidros, as rodas, as portas e se capotou. */
	static Sorteio sorteio(SplittableRandom r, double chanceCapotado, boolean batido) {
		int cor = PALETA[r.nextInt(PALETA.length)];
		double uf = r.nextDouble();
		int ferrugem = uf < 0.35 ? 1 : uf < 0.75 ? 2 : 3;
		double uv = r.nextDouble();
		int vidro = uv < 0.35 ? 0 : uv < 0.75 ? 1 : 2;
		double ur = r.nextDouble();
		int rodas = ur < 0.7 ? 0 : ur < 0.85 ? 1 : 2;
		double ua = r.nextDouble();
		int portaAberta = ua < 0.04 ? 0 : ua < 0.08 ? 1 : ua < 0.12 ? 2 : -1;
		double ux = r.nextDouble();
		int portaFaltando = ux < 0.04 ? 0 : ux < 0.08 ? 1 : -1;
		if (portaFaltando == portaAberta) {
			portaAberta = -1;
		}
		boolean capotado = r.nextDouble() < chanceCapotado;
		double giro = batido ? r.nextDouble() * 360 : (r.nextDouble() - 0.5) * 10;
		return new Sorteio(cor, ferrugem, vidro, rodas, portaAberta, portaFaltando, capotado, giro, r.nextLong());
	}

	/** Um carro na estação 's', a 'lado' blocos do meio (do lado da normal), virado para 'sentido'; null se ali não serve. */
	private static Carro carro(Trecho t, Greide greide, Desgaste desgaste, SplittableRandom r, TipoDeCarro tipo, double s, double lado, int sentido,
			boolean batido, int fila) {
		// todos os sorteios antes de conferir o lugar: a sequência não muda se este carro sair
		Sorteio sorteio = sorteio(r, batido ? 0.15 : t.via() == Via.RODOVIA ? 0.03 : 0.015, batido);
		double giro = sorteio.giro();

		if (desgaste.destruido(t, s)) {
			return null;
		}
		double meio = tipo.comprimento / 32.0;
		double frente = Math.max(0, Math.min(t.comprimento(), s + sentido * meio));
		double tras = Math.max(0, Math.min(t.comprimento(), s - sentido * meio));
		double hFrente = greide.altura(t, frente);
		double hTras = greide.altura(t, tras);
		if (Math.abs(hFrente - hTras) > 0.75) {
			return null;
		}
		double h = greide.altura(t, s);
		double[] p = Povoados.pontoNaEstacao(t, s);
		double[] dir = Povoados.direcaoNaEstacao(t, s);
		// a normal é (-dirZ, dirX); do lado positivo dela, anda-se no sentido da estrada (pela direita)
		double x = p[0] - dir[1] * lado;
		double z = p[1] + dir[0] * lado;
		double chao = Math.floor(h) + 1 + (h - Math.floor(h) >= 0.5 ? 0.5 : 0);
		float rumo = (float) (Math.toDegrees(Math.atan2(-dir[0] * sentido, dir[1] * sentido)) + giro);
		float inclinacao = (float) Math.toDegrees(Math.atan2(hFrente - hTras, 2 * meio));
		return sorteio.em(tipo, x, z, chao, rumo, inclinacao, fila);
	}
}
