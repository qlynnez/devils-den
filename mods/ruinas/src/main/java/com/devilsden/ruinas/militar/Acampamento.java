package com.devilsden.ruinas.militar;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;

/**
 * O ACAMPAMENTO DOS SOLDADOS (16/10/2026; a ressalva do dono depois da corrida: "Bloqueios militares em rodovias: senti a falta da adição
 * de algumas tendas improvisadas dos soldados, onde apenas colocar um veículo blindado estacionado deu a impressão de ser muito
 * superficial"; o pedido do orquestrador: as tendas também nas bases; tudo aqui é PROPOSTA do agente). O desenho, numa Obra (a do
 * pacote industria), de um retângulo de lu (ao longo da via) × lv (para longe dela: v = 0 é a beira de quem chega da via), y = 0 a camada
 * do chão e y ≥ 1 o que fica de pé:
 * <ul>
 * <li>as BARRACAS de lona (verde-oliva ou areia) de duas águas, de 4 de largura e 5 ou 6 de fundo, a cumeeira a 2 do chão (as rampas de
 * 45 graus da Lona), a entrada virada para a via (as duas VARAS de pé que seguram a cumeeira; às vezes uma aba fechada) e o fundo fechado
 * pela parede de lona; RASGADAS pelo estado (a rampa com os furos; um pedaço da água que caiu: o vão no teto); dentro, os CATRES, uma
 * caixa, os galões, o lixo;</li>
 * <li>o NINHO DE METRALHADORA VAZIO (sem arma: só o U de sacos de areia de 2 de altura, a frente para quem chega, uma caixa de munição
 * vazia e o lixo dentro), na ponta de quem chega; em SEGUNDO_NINHO, outro na outra ponta, virado para quem sai;</li>
 * <li>a MESA dobrável com as CAIXAS e os GALÕES na frente, o VARAL entre duas varas atrás das barracas (os panos pendurados) e o LIXO
 * espalhado (latas, papel, embalagens).</li>
 * </ul>
 * Sem fogo (nenhuma fogueira, a regra do dono), sem água, sem palavra, sem insígnia. O mesmo desenho serve ao bloqueio da rodovia e do
 * acesso da base (a obra própria dele, ao lado da via, BloqueiosMilitares.acampamento) e às bases (dentro da obra do núcleo,
 * DesenhosDaBase).
 */
public final class Acampamento {
	/** A altura da obra do acampamento do bloqueio (a cumeeira e o varal ficam em y = 2). */
	public static final int ALTURA = 4;
	/** O fundo do acampamento (para longe da via) e o comprimento ao longo dela, com uma barraca e com duas. */
	public static final int FUNDO = 12;
	public static final int COM_UMA = 12;
	public static final int COM_DUAS = 18;
	/** A largura da barraca (de través da cumeeira). */
	public static final int LARGURA_DA_BARRACA = 4;
	/** O segundo ninho de metralhadora, na outra ponta (proposta do agente). */
	static final double SEGUNDO_NINHO = 0.4;

	private Acampamento() {
	}

	/**
	 * O QUADRO de um pedaço do desenho: (a, b) locais dele, b = 0 a frente, para a (u, v) da obra (troca: a vai para v e b para u; vira: b
	 * corre para trás, de lb − 1 a 0). Os rumos locais (0 −b, a frente; 1 +a; 2 +b; 3 −a) viram o dir da obra (0 −v, 1 +u, 2 +v, 3 −u).
	 */
	record Quadro(int u0, int v0, boolean troca, boolean vira, int lb) {
		int u(int a, int b) {
			int bb = this.vira ? this.lb - 1 - b : b;
			return this.troca ? this.u0 + bb : this.u0 + a;
		}

		int v(int a, int b) {
			int bb = this.vira ? this.lb - 1 - b : b;
			return this.troca ? this.v0 + a : this.v0 + bb;
		}

		int dir(int local) {
			int da = local == 1 ? 1 : local == 3 ? -1 : 0;
			int db = local == 2 ? 1 : local == 0 ? -1 : 0;
			if (this.vira) {
				db = -db;
			}
			int du = this.troca ? db : da;
			int dv = this.troca ? da : db;
			return dv < 0 ? 0 : du > 0 ? 1 : dv > 0 ? 2 : 3;
		}

		void por(Obra o, int a, int y, int b, Material m, int local, int extra) {
			o.por(this.u(a, b), y, this.v(a, b), m, m.jeito == Material.Jeito.EIXO ? eixo(local) : this.dir(local), extra);
		}

		/** O eixo da obra (0 u, 1 y, 2 v) do eixo local (0 a, 1 y, 2 b). */
		int eixo(int local) {
			if (local == 1) {
				return 1;
			}
			return (local == 0) != this.troca ? 0 : 2;
		}

		boolean vazio(Obra o, int a, int y, int b) {
			return !o.em(this.u(a, b), y, this.v(a, b)).solido();
		}
	}

	/**
	 * A BARRACA de duas águas no quadro q (a de 0 a 3, de través; b de 0, a entrada, a 'fundo' − 1, o fundo fechado): as rampas de lona
	 * (a 0 e 3 em y 1, a 1 e 2 em y 2, todas subindo para a cumeeira entre a 1 e a 2), as duas varas de pé na entrada (às vezes uma aba
	 * fechada no lugar de uma), a parede de lona no fundo, as rasgadas e os vãos pelo estrago ('falta', de 0 a 1), o remendo da outra cor;
	 * dentro, os catres ao comprido, uma caixa, os galões e o lixo.
	 */
	static void barraca(Obra o, Quadro q, int fundo, int cor, double falta, SplittableRandom r) {
		int ultimo = fundo - 1;
		boolean remendo = r.nextDouble() < 0.3;
		int bRemendo = 1 + r.nextInt(Math.max(1, fundo - 2));
		for (int b = 0; b < fundo; b++) {
			for (int a = 0; a < LARGURA_DA_BARRACA; a++) {
				int y = a == 0 || a == 3 ? 1 : 2;
				int sobe = a <= 1 ? 1 : 3;
				double u = r.nextDouble();
				double w = r.nextDouble();
				boolean vao = y == 2 && b != 0 && b != ultimo && u < 0.03 + 0.12 * falta;
				if (vao) {
					continue;
				}
				int forma = w < 0.08 + 0.32 * falta ? 1 : 0;
				int c = remendo && b == bRemendo && a == 0 ? 1 - cor : cor;
				q.por(o, a, y, b, Material.LONA, sobe, Material.lona(c, forma));
			}
		}
		// a entrada: as duas varas de pé debaixo da cumeeira; às vezes uma aba de lona fechada no lugar de uma delas
		boolean aba = r.nextDouble() < 0.35;
		int ladoDaAba = r.nextBoolean() ? 1 : 2;
		for (int a = 1; a <= 2; a++) {
			if (aba && a == ladoDaAba) {
				q.por(o, a, 1, 0, Material.LONA, 0, Material.lona(cor, 2));
			} else {
				q.por(o, a, 1, 0, Material.VARA, 1, 0);
			}
		}
		// o fundo fechado (a parede corre de través, ao longo de a: o rumo local 2, para fora); rasgado às vezes (a rampa rasgada no lugar)
		for (int a = 1; a <= 2; a++) {
			boolean rasgado = r.nextDouble() < 0.1 + 0.3 * falta;
			q.por(o, a, 1, ultimo, Material.LONA, rasgado ? (a == 1 ? 1 : 3) : 2, Material.lona(cor, rasgado ? 1 : 2));
		}
		// dentro: os catres ao comprido (o catre corre ao longo de a com o rumo 0: ao longo de b, o rumo 1), a caixa, os galões, o lixo
		for (int b = 1; b < ultimo; b++) {
			for (int a = 1; a <= 2; a++) {
				double u = r.nextDouble();
				if (u < 0.55) {
					q.por(o, a, 1, b, Material.CATRE, 1, 0);
				} else if (u < 0.67) {
					q.por(o, a, 1, b, Material.CAIXA_MILITAR, r.nextInt(4), 0);
				} else if (u < 0.75) {
					q.por(o, a, 1, b, Material.GALOES, r.nextInt(4), 0);
				} else if (u < 0.85) {
					q.por(o, a, 1, b, Material.LIXO_DE_ACAMPAMENTO, r.nextInt(4), 0);
				}
			}
		}
	}

	/**
	 * O NINHO DE METRALHADORA VAZIO no quadro q (a de 0 a 3, b de 0 a 2; a frente em b = 0, para quem chega): a parede de sacos de areia de
	 * 2 de altura na frente, os lados de 2 na ponta da frente e de 1 atrás, o fundo aberto; dentro, a caixa de munição vazia às vezes e o
	 * lixo (sem arma nenhuma).
	 */
	static void ninho(Obra o, Quadro q, SplittableRandom r) {
		for (int y = 1; y <= 2; y++) {
			for (int a = 0; a < 4; a++) {
				q.por(o, a, y, 0, Material.SACOS_DE_AREIA, 0, 0);
			}
		}
		for (int a : new int[] {0, 3}) {
			q.por(o, a, 1, 1, Material.SACOS_DE_AREIA, 1, 0);
			q.por(o, a, 2, 1, Material.SACOS_DE_AREIA, 1, 0);
			q.por(o, a, 1, 2, Material.SACOS_DE_AREIA, 1, 0);
		}
		if (r.nextDouble() < 0.6) {
			q.por(o, 1 + r.nextInt(2), 1, 1 + r.nextInt(2), Material.CAIXA_MILITAR, r.nextInt(4), 0);
		}
		int a = 1 + r.nextInt(2);
		int b = 1 + r.nextInt(2);
		if (q.vazio(o, a, 1, b)) {
			q.por(o, a, 1, b, Material.LIXO_DE_ACAMPAMENTO, r.nextInt(4), 0);
		}
	}

	/** O acampamento com o segundo ninho permitido (o de dentro das bases: o jeito de antes). */
	public static Campanha.Feito desenhar(Obra o, int u0, int v0, int lu, int lv, int barracas, boolean chegaPeloInicio, int cor, double falta,
			SplittableRandom r) {
		return desenhar(o, u0, v0, lu, lv, barracas, chegaPeloInicio, cor, falta, true, true, r);
	}

	/** O do bloqueio (o de antes: 'segundoNinho' sem a rampa). */
	public static Campanha.Feito desenhar(Obra o, int u0, int v0, int lu, int lv, int barracas, boolean chegaPeloInicio, int cor, double falta,
			boolean segundoNinho, SplittableRandom r) {
		return desenhar(o, u0, v0, lu, lv, barracas, chegaPeloInicio, cor, falta, segundoNinho, false, r);
	}

	/**
	 * O ACAMPAMENTO no retângulo (u0, v0)-(u0 + lu − 1, v0 + lv − 1) da obra: a beira da via em v0 (a frente das barracas), quem chega pela
	 * via vem do lado de u0 ('chegaPeloInicio') ou do de u0 + lu − 1. Uma barraca (lu ≥ COM_UMA) ou duas (lu ≥ COM_DUAS), o ninho de
	 * metralhadora na ponta de quem chega, a mesa, as caixas e os galões na frente, o varal no fundo, o lixo espalhado. A cor (0 a verde, 1 a
	 * areia), o estrago 'falta' (de 0 a 1) e o sorteio r. Sem 'segundoNinho' (17/10/2026: a ponta de quem sai é a entrada da rampa da
	 * pista), só o ninho de quem chega.
	 * <p>
	 * ⛑ 17/10/2026 (a frente 1C; o dono: "a tenda aparece literalmente enfincada dentro dos blocos de areia"): a barraca começava na fileira
	 * de trás do ninho (encostada nos sacos); agora começa uma fileira depois (o vão de 1 entre a lona e o saco), e o varal vai para a última
	 * fileira (a barraca de 6 de fundo chega à penúltima). Nenhuma célula de lona, vara, catre ou mesa fica no ninho nem em cima dele
	 * (BloqueiosMilitaresTest.nenhumaBarracaEncostaNoNinho).
	 */
	public static Campanha.Feito desenhar(Obra o, int u0, int v0, int lu, int lv, int barracas, boolean chegaPeloInicio, int cor, double falta,
			boolean segundoNinho, boolean naBase, SplittableRandom r) {
		int n = Math.max(1, Math.min(2, barracas));
		int fundo = lv >= 12 ? 5 + r.nextInt(2) : 5;
		int vb = v0 + 5;
		// a frente 2B da decoração parte 3 (30/10/2026): os quadros dos ninhos e das barracas, para o que vem no fim (nenhum sorteio)
		List<Quadro> ninhos = new ArrayList<>();
		List<Campanha.Barraca> feitas = new ArrayList<>();
		// o ninho na ponta de quem chega, na beira da via (b para longe de quem chega: a frente para ele)
		Quadro qn = chegaPeloInicio ? new Quadro(u0, v0, true, false, 3) : new Quadro(u0 + lu - 3, v0, true, true, 3);
		ninho(o, qn, r);
		ninhos.add(qn);
		// às vezes o segundo, na outra ponta, virado para o outro lado da via (quem sai da cidade)
		if (r.nextDouble() < SEGUNDO_NINHO && segundoNinho) {
			Quadro q2 = chegaPeloInicio ? new Quadro(u0 + lu - 3, v0, true, true, 3) : new Quadro(u0, v0, true, false, 3);
			ninho(o, q2, r);
			ninhos.add(q2);
		}
		// as barracas: a cumeeira para longe da via, a entrada virada para ela
		int[] us = n == 2 ? new int[] {u0 + 2, u0 + lu - 2 - LARGURA_DA_BARRACA} : new int[] {chegaPeloInicio ? u0 + lu - 2 - LARGURA_DA_BARRACA : u0 + 2};
		for (int ub : us) {
			Quadro qb = new Quadro(ub, vb, false, false, fundo);
			barraca(o, qb, fundo, cor, falta, r);
			feitas.add(new Campanha.Barraca(qb, fundo));
		}
		// a mesa dobrável na frente, entre as barracas (ou do lado da única), com a caixa e os galões
		int um = n == 2 ? u0 + lu / 2 - 1 : chegaPeloInicio ? u0 + 5 : u0 + lu - 7;
		int vm = v0 + 1 + r.nextInt(2);
		int giro = r.nextInt(2) * 2;
		o.por(um, 1, vm, Material.MESA_DOBRAVEL, giro);
		o.por(um + 1, 1, vm, Material.CAIXA_MILITAR, r.nextInt(4));
		if (r.nextDouble() < 0.5) {
			o.por(um + 1, 2, vm, Material.CAIXA_MILITAR, r.nextInt(4));
		}
		o.por(um - 1, 1, vm + (r.nextBoolean() ? 0 : 1), Material.GALOES, r.nextInt(4));
		// o varal no fundo (a última fileira: a barraca vai até a penúltima): duas varas de 2 e a corda em cima, entre elas
		int vv = v0 + lv - 1;
		int largura = 3 + r.nextInt(2);
		int uv0 = u0 + 2 + r.nextInt(Math.max(1, lu - largura - 5));
		for (int y = 1; y <= 2; y++) {
			o.por(uv0, y, vv, Material.VARA, 1);
			o.por(uv0 + largura + 1, y, vv, Material.VARA, 1);
		}
		for (int u = uv0 + 1; u <= uv0 + largura; u++) {
			o.por(u, 2, vv, Material.VARAL, r.nextBoolean() ? 0 : 2);
		}
		// os galões encostados numa barraca e o lixo espalhado (latas, papel, embalagens) no chão livre
		int ug = us[us.length - 1] + LARGURA_DA_BARRACA;
		if (ug < u0 + lu && !o.em(ug, 1, vb + 1).solido()) {
			o.por(ug, 1, vb + 1, Material.GALOES, r.nextInt(4));
		}
		int lixos = 3 + r.nextInt(4);
		for (int k = 0; k < lixos * 3 && lixos > 0; k++) {
			int u = u0 + r.nextInt(lu);
			int v = v0 + r.nextInt(lv);
			if (!o.em(u, 1, v).solido() && !o.em(u, 2, v).solido()) {
				o.por(u, 1, v, Material.LIXO_DE_ACAMPAMENTO, r.nextInt(4));
				lixos--;
			}
		}
		// a frente 2B (30/10/2026): a cena do desmontado, a barraca arriada, os miúdos, as caixas, o gerador e o ninho (o sorteio próprio,
		// depois de tudo: o de antes não muda; nada na regra de antes)
		Campanha.Feito feito = Campanha.noAcampamento(o, new Campanha.NoAcampamento(u0, v0, lu, lv, List.copyOf(ninhos), List.copyOf(feitas), um, vm, cor,
				falta, naBase));
		// a frente 4R (10/11/2026): a cadeira de campanha na mesa e no ninho, depois da 2B (o sorteio próprio; nada na regra de antes)
		Militar4R.noAcampamento(o, u0, v0, lu, lv, ninhos, um, vm, cor);
		return feito;
	}
}
