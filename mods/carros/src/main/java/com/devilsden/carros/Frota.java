package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Estrada;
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
	/**
	 * As cores dos carros comuns, como na vida real (pedido do dono, 06/10/2026), desbotadas pelo sol, com o
	 * peso de cada uma em mil: branco, prata, preto e cinza quase sempre (92%); vermelho e azul raros (6%);
	 * verde, laranja, roxo e rosa "infinitamente menos frequentes" (2%, 0,4% cada).
	 */
	static final int[] PALETA = {0xD8D6CE, 0xA9ABAD, 0x2E2F31, 0x6B6E72, 0x8E3328, 0x3F5C80, 0x556B4A, 0xB0652F, 0x5E4870, 0xB9788C};
	static final int[] PESOS = {270, 240, 230, 180, 32, 32, 4, 4, 4, 4};

	/** Uma cor comum sorteada pelos pesos (um sorteio só, como antes: a sequência dos outros sorteios não muda). */
	static int corComum(SplittableRandom r) {
		int u = r.nextInt(1000);
		for (int i = 0; i < PALETA.length; i++) {
			u -= PESOS[i];
			if (u < 0) {
				return PALETA[i];
			}
		}
		return PALETA[0];
	}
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

	/** O topo do asfalto onde o greide é 'h': o bloco inteiro, ou a laje se a fração passa de meio (a regra da Estrada). */
	static double degrau(double h) {
		return Math.floor(h) + 1 + (h - Math.floor(h) >= 0.5 ? 0.5 : 0);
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
	record Sorteio(int cor, int ferrugem, int vidro, int rodas, int portaAberta, int portaFaltando, boolean virou, double giro, long semente) {
		Carro em(TipoDeCarro tipo, double x, double z, double chao, float rumo, float inclinacao, float rolagem, Postura.Apoio apoio, int fila) {
			return new Carro(tipo, x, z, chao, rumo, inclinacao, rolagem, apoio, this.cor, this.ferrugem, this.vidro, this.rodas, this.portaAberta,
					this.portaFaltando, fila, this.semente);
		}
	}

	/** O estado de um carro: a cor, a ferrugem (sempre alguma), os vidros, as rodas, as portas e se virou. */
	static Sorteio sorteio(SplittableRandom r, double chanceDeVirar, boolean batido) {
		int cor = corComum(r);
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
		boolean virou = r.nextDouble() < chanceDeVirar;
		double giro = batido ? r.nextDouble() * 360 : (r.nextDouble() - 0.5) * 10;
		return new Sorteio(cor, ferrugem, vidro, rodas, portaAberta, portaFaltando, virou, giro, r.nextLong());
	}

	/**
	 * A chance de virar (proposta do agente, ajuste do M4a): o batido 25%; na rodovia, o sozinho 5% e o do
	 * engarrafamento 3%; na rua e na avenida, 2%.
	 */
	static double chanceDeVirar(Via via, boolean batido, int fila) {
		if (batido) {
			return 0.25;
		}
		if (via == Via.RODOVIA) {
			return fila > 0 ? 0.03 : 0.05;
		}
		return 0.02;
	}

	/** Um carro na estação s, a lado blocos do meio (do lado da normal), virado para sentido; null se ali não serve. */
	private static Carro carro(Trecho t, Greide greide, Desgaste desgaste, SplittableRandom r, TipoDeCarro tipo, double s, double lado, int sentido,
			boolean batido, int fila) {
		// todos os sorteios antes de conferir o lugar: a sequência não muda se este carro sair
		Sorteio sorteio = sorteio(r, chanceDeVirar(t.via(), batido, fila), batido);
		double giro = sorteio.giro();

		if (desgaste.destruido(t, s)) {
			return null;
		}
		double meio = tipo.comprimento / 32.0;
		double hF = greide.altura(t, Math.max(0, Math.min(t.comprimento(), s + sentido * meio)));
		double hT = greide.altura(t, Math.max(0, Math.min(t.comprimento(), s - sentido * meio)));
		if (Math.abs(hF - hT) > 0.75) {
			return null;
		}
		double[] p = Povoados.pontoNaEstacao(t, s);
		double[] dir = Povoados.direcaoNaEstacao(t, s);
		float rumo = (float) (Math.toDegrees(Math.atan2(-dir[0] * sentido, dir[1] * sentido)) + giro);
		// o lado direito do carro, (-cos rumo, -sen rumo), aponta para fora da pista (o lado do carro, pela normal)?
		int fora = lado >= 0 ? 1 : -1;
		boolean direitaParaFora = -Math.cos(Math.toRadians(rumo)) * -dir[1] * fora - Math.sin(Math.toRadians(rumo)) * dir[0] * fora > 0;
		// a pose (de rodas, capotado, de lado, na diagonal), num sorteio à parte: o principal não muda
		Pose pose = pose(t, greide, desgaste, tipo, s, lado, direitaParaFora, sorteio);
		// a normal é (-dirZ, dirX); do lado positivo dela, anda-se no sentido da estrada (pela direita)
		double x = p[0] - dir[1] * pose.lado;
		double z = p[1] + dir[0] * pose.lado;
		// a inclinação é a da rua ao longo do próprio carro, e o carro torto (o batido) rola o tanto da subida
		// que fica de lado para ele (⛑ 06/10/2026, o dono: na subida o carro parecia "invertido, levitando")
		double sobe = (hF - hT) / (2 * meio);
		double g = Math.toRadians(giro);
		float inclinacao = (float) Math.toDegrees(Math.atan(sobe * Math.cos(g)));
		float rolagemDaRua = (float) Math.toDegrees(Math.atan(-sobe * Math.sin(g) * Math.cos(Math.toRadians(inclinacao))));
		double nominal = degrau(greide.altura(t, s));
		Carro c = sorteio.em(tipo, x, z, nominal, rumo, inclinacao, pose.rolagem + rolagemDaRua, pose.apoio, fila);
		return assentar(c, t, greide, pose.apoio == Postura.Apoio.TALUDE || pose.apoio == Postura.Apoio.CORTE);
	}

	/** A pose escolhida: a rolagem, o apoio e o lado da pista (o carro do barranco vai para a beira). */
	private record Pose(float rolagem, Postura.Apoio apoio, double lado) {
	}

	/**
	 * A pose do carro que virou (proposta do agente, ajuste do M4a): o baixo (o sedã, o hatch: tomba acima de
	 * 50 graus) capota em 45%, deita de lado em 35% e fica na diagonal em 20%; o alto (a van, o ônibus, o
	 * caminhão) capota em 20%, deita em 55% e fica na diagonal em 25%. A diagonal precisa de um apoio: na
	 * pista coberta de areia ou cascalho, meio enterrado (o "sandstorm que o engoliu"); na rodovia sem
	 * areia, no barranco da beira (o aterro que desce ou o corte que sobe); sem apoio, fica de lado.
	 */
	private static Pose pose(Trecho t, Greide greide, Desgaste desgaste, TipoDeCarro tipo, double s, double lado, boolean direitaParaFora,
			Sorteio sorteio) {
		SplittableRandom rp = new SplittableRandom(Povoados.mistura(sorteio.semente() ^ 0xCA77_0004L));
		double uJeito = rp.nextDouble();
		double uLado = rp.nextDouble();
		double uAngulo = rp.nextDouble();
		rp.nextDouble();
		if (!sorteio.virou()) {
			return new Pose(0, Postura.Apoio.CHAO, lado);
		}
		boolean alto = tipo.tombaEm() < 50;
		double capota = alto ? 0.20 : 0.45;
		double deita = alto ? 0.75 : 0.80;
		int lado1 = uLado < 0.5 ? 1 : -1;
		if (uJeito < capota) {
			return new Pose((float) (180 + (uAngulo - 0.5) * 8), Postura.Apoio.CHAO, lado);
		}
		if (uJeito >= deita) {
			// na diagonal: meio enterrado na areia, ou no barranco da rodovia
			if (desgaste.cobertura(t, s) >= 0.5) {
				return new Pose((float) (lado1 * (20 + uAngulo * 15)), Postura.Apoio.AREIA, lado);
			}
			if (t.via() == Via.RODOVIA) {
				Pose barranco = barranco(t, greide, tipo, s, lado, direitaParaFora, uAngulo);
				if (barranco != null) {
					return barranco;
				}
			}
		}
		return new Pose((float) (lado1 * (90 + (uAngulo - 0.5) * 8)), Postura.Apoio.CHAO, lado);
	}

	/**
	 * O carro que caiu no barranco da beira da rodovia: vai para a beira do lado em que está, com o lado de fora
	 * no barranco. No aterro (o barranco desce), deitado de lado na escada (130 a 140 graus, o teto para baixo);
	 * no corte (o barranco sobe), com as rodas de fora no primeiro degrau (30 a 38 graus). Ao lado da ponte não
	 * há barranco: null. O assentar encosta o carro nos degraus.
	 */
	private static Pose barranco(Trecho t, Greide greide, TipoDeCarro tipo, double s, double lado, boolean direitaParaFora, double uAngulo) {
		int fora = lado >= 0 ? 1 : -1;
		// a rolagem positiva desce o lado direito: desce o lado de fora no aterro, sobe no corte
		int desceFora = direitaParaFora ? 1 : -1;
		double[] p = Povoados.pontoNaEstacao(t, s);
		double[] dir = Povoados.direcaoNaEstacao(t, s);
		double beira = fora * (Via.RODOVIA.borda + 1.5);
		int bx = (int) Math.floor(p[0] - dir[1] * beira);
		int bz = (int) Math.floor(p[1] + dir[0] * beira);
		int h = (int) Math.floor(greide.altura(t, s));
		int cru = greide.chaoEm(bx, bz);
		if (h - cru - 1 > Estrada.VAO_DA_PONTE) {
			return null;
		}
		double w = tipo.largura / 32.0;
		if (cru < h) {
			return new Pose((float) (desceFora * (130 + uAngulo * 10)), Postura.Apoio.TALUDE, fora * (Via.RODOVIA.borda + w + 0.3));
		}
		return new Pose((float) (-desceFora * (30 + uAngulo * 8)), Postura.Apoio.CORTE, fora * (Via.RODOVIA.borda - w + 0.2));
	}

	/**
	 * Assenta o carro no chão de verdade: o asfalto em degraus de meio bloco (a regra da Estrada), o
	 * acostamento e, para o carro do barranco, a escada do talude. Em cada coluna debaixo dele, retas verticais
	 * (5 x 5, as das bordas inclusive) cortam o volume; o carro sobe ou desce até a base mais baixa encostar no
	 * topo mais alto do que o apoia. A calçada, o canteiro e o que fica fora da estrada não apoiam o carro da
	 * pista (a ponta pode passar por cima do meio-fio).
	 */
	static Carro assentar(Carro c, Trecho t, Greide greide, boolean barranco) {
		Postura.Matriz m = Postura.matriz(c);
		double[][] caixas = c.tipo().caixas(c.rodas());
		double[] d = m.direcaoNoModelo(0, 1, 0);
		double minX = Double.MAX_VALUE;
		double maxX = -Double.MAX_VALUE;
		double minZ = Double.MAX_VALUE;
		double maxZ = -Double.MAX_VALUE;
		for (double[] k : caixas) {
			for (int i = 0; i < 8; i++) {
				double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
				minX = Math.min(minX, w[0]);
				maxX = Math.max(maxX, w[0]);
				minZ = Math.min(minZ, w[2]);
				maxZ = Math.max(maxZ, w[2]);
			}
		}
		double sobe = -Double.MAX_VALUE;
		for (int bx = (int) Math.floor(c.x() + minX); bx <= (int) Math.floor(c.x() + maxX); bx++) {
			for (int bz = (int) Math.floor(c.z() + minZ); bz <= (int) Math.floor(c.z() + maxZ); bz++) {
				double topo = Double.NaN;
				boolean semApoio = false;
				for (int i = 0; i <= 4 && !semApoio; i++) {
					for (int j = 0; j <= 4 && !semApoio; j++) {
						double[] corte = Pegada.cortar(m.noModelo(bx + i / 4.0 - c.x(), 0, bz + j / 4.0 - c.z()), d, caixas);
						if (corte == null) {
							continue;
						}
						if (Double.isNaN(topo)) {
							topo = apoio(t, greide, bx, bz, barranco);
							if (Double.isNaN(topo)) {
								semApoio = true;
								continue;
							}
						}
						sobe = Math.max(sobe, topo - (c.chao() + corte[0]));
					}
				}
			}
		}
		return sobe == -Double.MAX_VALUE ? c : c.comChao(c.chao() + sobe);
	}

	/** O topo do que apoia o carro na coluna (bx, bz), ou NaN se ali não apoia (a calçada, o canteiro, fora da estrada). */
	static double apoio(Trecho t, Greide greide, int bx, int bz, boolean barranco) {
		Povoados.Posicao p = Povoados.posicao(t, bx + 0.5, bz + 0.5);
		double h = greide.altura(t, Math.max(0, Math.min(t.comprimento(), p.estacao())));
		double a = Math.abs(p.lado());
		Via v = t.via();
		if (v == Via.AVENIDA && a < Estrada.CANTEIRO) {
			return Double.NaN;
		}
		if (a < v.meiaPista) {
			return degrau(h);
		}
		if (v != Via.RODOVIA) {
			return Double.NaN;
		}
		if (a < v.borda) {
			return Math.floor(h) + 1;
		}
		if (!barranco) {
			return Double.NaN;
		}
		int hb = (int) Math.floor(h);
		int cru = greide.chaoEm(bx, bz);
		if (hb - cru - 1 > Estrada.VAO_DA_PONTE) {
			return Double.NaN;
		}
		int degraus = (int) Math.ceil(a - v.borda + 1e-6);
		if (degraus > Estrada.TALUDE) {
			return cru + 1;
		}
		return cru < hb ? Math.max(hb - degraus, cru) + 1 : Math.min(hb + degraus, cru) + 1;
	}
}
