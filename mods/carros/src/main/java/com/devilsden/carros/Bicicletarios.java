package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * AS BICICLETAS PRESAS NO BICICLETÁRIO (o pedido do dono de 07/10/2026: "bicicletários (estruturas de ferro) nas cidades
 * menores"; os números são proposta do agente). Parte dos bicicletários das vilas (Sinalizacao.bicicletarios: 45%) tem uma
 * bicicleta parada, ou duas no de 3 arcos (40% deles): quase em pé, ao longo da rua, na coluna do meio-fio ao lado do arco,
 * inclinada de 6 a 10 graus para ele, com o guidão encostado no cano (Postura.Apoio.BICICLETARIO). A bicicleta solta
 * (Frota.duasRodas) continua deitada: ninguém a segura em pé.
 * - Só encosta em arco inteiro (o torto e o caído não seguram), e só na altura dele: o chão dela no pé do arco ou meio
 *   bloco abaixo (o guidão encosta no cano). Mais baixa que isso, mais alta que o pé do arco (o guidão por cima dele),
 *   ou com uma roda num degrau, fica sem.
 * - O bloco do meio dela (o que o Estacionar sempre escreve) fica na coluna dela, nunca no arco.
 * - Num sorteio à parte, pela semente do trecho e pela estação do bicicletário: o mesmo trecho dá as mesmas bicicletas.
 * Conta pura (BicicletariosTest).
 */
public final class Bicicletarios {
	/** A chance de o bicicletário ter bicicleta; e, no de 3 arcos com bicicleta, a de ter duas. ⚑ */
	static final double COM_BICICLETA = 0.45;
	static final double DUAS = 0.40;
	/** A inclinação para o arco (graus), sorteada entre as duas. ⚑ */
	static final double INCLINACAO_MINIMA = 6;
	static final double INCLINACAO_MAXIMA = 10;
	/** O cano do arco fica a 3 pixels da frente do bloco (lab/gera_mobiliario.py, _arco): é ali que a bicicleta encosta. */
	static final double FRENTE_DO_ARCO = 3 / 16.0;
	/** O vão (blocos) entre o volume da bicicleta e o cano: encostada, sem entrar nele. */
	static final double VAO = 0.02;
	/** O vão (blocos) entre as duas bicicletas do mesmo bicicletário. */
	static final double ENTRE_DUAS = 0.1;

	private Bicicletarios() {
	}

	/** A bicicleta está presa num bicicletário (e não solta, deitada na rua)? */
	public static boolean presa(Carro c) {
		return c.tipo() == TipoDeCarro.BICICLETA && c.apoio() == Postura.Apoio.BICICLETARIO;
	}

	/**
	 * As bicicletas presas nos bicicletários do trecho. A reserva do próprio bicicletário fica ao lado da bicicleta, de
	 * propósito: só as outras contam; a que encostaria noutra peça ou num veículo da rua ('carros') fica sem.
	 */
	static List<Carro> doTrecho(Trecho t, Greide greide, Desgaste desgaste, Frota.Cidade cidade, List<Sinalizacao.Bicicletario> bicicletarios,
			List<double[]> reservas, List<Carro> carros) {
		List<Carro> presas = new ArrayList<>();
		for (Sinalizacao.Bicicletario b : bicicletarios) {
			List<double[]> outras = new ArrayList<>();
			for (double[] r : reservas) {
				boolean doProprio = r[1] > b.estacao() - 0.5 && r[0] < b.estacao() + b.comprimento() - 0.5 && Math.signum(r[2] + r[3]) == b.lado()
						&& Math.min(Math.abs(r[2]), Math.abs(r[3])) >= b.coluna() - 0.5 - 1e-6;
				if (!doProprio) {
					outras.add(r);
				}
			}
			List<Carro> doBicicletario = new ArrayList<>();
			for (Carro c : noBicicletario(t, greide, desgaste, cidade, b)) {
				if (!Frota.encosta(c, t, outras) && !NaFrente.encostaEmAlgum(c, carros) && !NaFrente.encostaEmAlgum(c, presas)) {
					doBicicletario.add(c);
				}
			}
			presas.addAll(doBicicletario);
		}
		return presas;
	}

	/**
	 * As bicicletas (nenhuma, uma ou duas) do bicicletário 'b': todos os sorteios primeiro (a sequência não muda se uma
	 * não couber), depois o lugar de cada uma, no meio do bicicletário (a de um só, deslocada um pouco).
	 */
	static List<Carro> noBicicletario(Trecho t, Greide greide, Desgaste desgaste, Frota.Cidade cidade, Sinalizacao.Bicicletario b) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(t.semente() ^ 0xCA77_0009L ^ (b.estacao() * 0x9E37_79B9L + b.lado())));
		double u = r.nextDouble();
		double uDuas = r.nextDouble();
		double uDesvio = r.nextDouble();
		int[] sentido = new int[2];
		double[] giro = new double[2];
		double[] inclinacao = new double[2];
		Frota.Sorteio[] sorteio = new Frota.Sorteio[2];
		for (int k = 0; k < 2; k++) {
			sentido[k] = r.nextBoolean() ? 1 : -1;
			giro[k] = (r.nextDouble() - 0.5) * 3;
			inclinacao[k] = INCLINACAO_MINIMA + (INCLINACAO_MAXIMA - INCLINACAO_MINIMA) * r.nextDouble();
			sorteio[k] = Frota.sorteio(r, 0, false);
		}
		if (u >= COM_BICICLETA) {
			return List.of();
		}
		int quantas = b.comprimento() >= 3 && uDuas < DUAS ? 2 : 1;
		double comprimento = TipoDeCarro.BICICLETA.comprimento / 16.0;
		double meio = b.estacao() + (b.comprimento() - 1) / 2.0;
		double[] centros = quantas == 2 ? new double[] {meio - (comprimento + ENTRE_DUAS) / 2, meio + (comprimento + ENTRE_DUAS) / 2}
				: new double[] {meio + (uDesvio - 0.5) * Math.max(0, b.comprimento() - comprimento - 0.2)};
		List<Carro> bicicletas = new ArrayList<>();
		for (int k = 0; k < centros.length; k++) {
			Carro c = bicicleta(t, greide, desgaste, cidade, b, centros[k], sentido[k], giro[k], inclinacao[k], sorteio[k]);
			if (c != null) {
				bicicletas.add(c);
			}
		}
		return bicicletas;
	}

	/** Os arcos debaixo da bicicleta com o meio na estação s (os que ela cobre por mais de um quarto de bloco) estão inteiros? */
	static boolean emArcosInteiros(Sinalizacao.Bicicletario b, double s) {
		double meia = TipoDeCarro.BICICLETA.comprimento / 32.0;
		for (int i = 0; i < b.comprimento(); i++) {
			double cobre = Math.min(s + meia, b.estacao() + i + 0.5) - Math.max(s - meia, b.estacao() + i - 0.5);
			if (cobre > 0.25 && !b.inteiro(i)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Uma bicicleta presa: ao longo da rua na estação s, no sentido dado (com o giro pequeno), inclinada para o arco e
	 * encostada nele (o volume chega a VAO do cano), em pé na calçada da coluna do meio-fio. Null se ali não serve.
	 */
	private static Carro bicicleta(Trecho t, Greide greide, Desgaste desgaste, Frota.Cidade cidade, Sinalizacao.Bicicletario b, double s, int sentido,
			double giro, double inclinacao, Frota.Sorteio sorteio) {
		if (!emArcosInteiros(b, s)) {
			return null;
		}
		TipoDeCarro tipo = TipoDeCarro.BICICLETA;
		Frota.Sorteio so = sorteio.doTipo(tipo, Mistura.Lugar.RUA_VILA, cidade, t.semente());
		double[] p = Povoados.pontoNaEstacao(t, s);
		double[] dir = Povoados.direcaoNaEstacao(t, s);
		float rumo = (float) (Math.toDegrees(Math.atan2(-dir[0] * sentido, dir[1] * sentido)) + giro);
		// primeiro no meio da coluna do meio-fio, para achar o lado da inclinação e o quanto ela chega para o arco
		double lado = b.lado() * (b.coluna() - 1.0);
		Carro c = so.em(tipo, p[0] - dir[1] * lado, p[1] + dir[0] * lado, 0, rumo, 0, (float) inclinacao, Postura.Apoio.BICICLETARIO, 0, 0);
		if (paraFora(c, t, 0, 1, b.lado()) < paraFora(c, t, 0, 0, b.lado())) {
			// a rolagem positiva desce a direita (Postura): virada para o outro lado, a inclinação troca de sinal
			c = c.comAngulos(0, (float) -inclinacao);
		}
		double cano = b.coluna() - 0.5 + FRENTE_DO_ARCO - VAO;
		lado += b.lado() * (cano - alcanceParaFora(c, t, b.lado()));
		c = c.comLugar(p[0] - dir[1] * lado, p[1] + dir[0] * lado, 0);
		// o bloco do meio fica na coluna do meio-fio (nunca no arco) e a bicicleta inteira na calçada
		Povoados.Posicao mestre = Povoados.posicao(t, c.mestreX() + 0.5, c.mestreZ() + 0.5);
		if (Math.abs(Math.abs(mestre.lado()) - (b.coluna() - 1)) > 1e-6 || alcanceParaDentro(c, t, b.lado()) < t.via().meiaPista + 0.05) {
			return null;
		}
		// o chão: a calçada debaixo das duas rodas e do meio (o bloco do meio não entra na laje), na mesma altura, e na do
		// pé do arco ou meio bloco abaixo dele
		double chao = Double.NaN;
		for (double eixo : new double[] {tipo.eixoFrente / 16.0, 0, tipo.eixoTras / 16.0}) {
			double[] w = Postura.matriz(c).noMundo(0, 0, eixo);
			int bx = (int) Math.floor(c.x() + w[0]);
			int bz = (int) Math.floor(c.z() + w[2]);
			Povoados.Posicao q = Povoados.posicao(t, bx + 0.5, bz + 0.5);
			if (Leito.faixa(t.via(), Math.abs(q.lado())) != Leito.Faixa.CALCADA) {
				return null;
			}
			double topo = Leito.topoDaCalcada(desgaste, bx, bz, greide.altura(t, q.estacao()));
			if (!Double.isNaN(chao) && Math.abs(topo - chao) > 1e-9) {
				return null;
			}
			chao = topo;
		}
		// o pé do arco mais perto (a sapata de concreto, ou a calçada sem a laje: Sinalizacao, a base da peça em pé)
		int i = (int) Math.max(0, Math.min(b.comprimento() - 1, Math.round(s - b.estacao())));
		double[] pa = Povoados.pontoNaEstacao(t, b.estacao() + i);
		int ax = (int) Math.floor(pa[0] - dir[1] * b.lado() * b.coluna());
		int az = (int) Math.floor(pa[1] + dir[0] * b.lado() * b.coluna());
		double peDoArco = Math.ceil(Leito.topoDaCalcada(desgaste, ax, az, greide.altura(t, b.estacao() + i)) - 1e-9);
		// mais baixa, o guidão passa por baixo do cano; mais alta (a calçada com a laje e o arco sem ela), ele passa por
		// cima do arco de 13 pixels e ela encosta no ar (⛑ 07/10/2026, a revisão: 10 de 119 bicicletas presas, meio
		// bloco ou um bloco acima do pé do arco)
		if (chao < peDoArco - 0.5 - 1e-9 || chao > peDoArco + 1e-9) {
			return null;
		}
		return c.comChao(chao);
	}

	/** O quanto o ponto (0, y, z) do modelo (blocos) fica para fora (para o lado do arco) no trecho. */
	private static double paraFora(Carro c, Trecho t, double z, double y, int lado) {
		double[] w = Postura.matriz(c).noMundo(0, y, z);
		return lado * Povoados.posicao(t, c.x() + w[0], c.z() + w[2]).lado();
	}

	/** O ponto do volume (os cantos das caixas) que vai mais para fora, para o lado do arco ('lado' com o sinal do trecho). */
	static double alcanceParaFora(Carro c, Trecho t, int lado) {
		return extremo(c, t, lado, true);
	}

	/** O ponto do volume que fica mais para dentro (para a pista). */
	static double alcanceParaDentro(Carro c, Trecho t, int lado) {
		return extremo(c, t, lado, false);
	}

	private static double extremo(Carro c, Trecho t, int lado, boolean fora) {
		Postura.Matriz m = Postura.matriz(c);
		double e = fora ? -Double.MAX_VALUE : Double.MAX_VALUE;
		for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			for (int i = 0; i < 8; i++) {
				double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
				double v = lado * Povoados.posicao(t, c.x() + w[0], c.z() + w[2]).lado();
				e = fora ? Math.max(e, v) : Math.min(e, v);
			}
		}
		return e;
	}
}
