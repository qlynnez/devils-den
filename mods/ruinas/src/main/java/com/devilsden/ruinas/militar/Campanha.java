package com.devilsden.ruinas.militar;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.function.Supplier;

import com.devilsden.ruinas.estrada.FichaDosFios;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * AS BASES POR FORA, O QUE É DA FRENTE 2B DA DECORAÇÃO PARTE 3 (30/10/2026; a lista em docs/design/estudos/decoracao3/lista.md, 3.3; as
 * fichas MI 4, 6, 13, 15, 17, 18, 29, 30, 31, 32 e 33 em ideias-militar.md; tudo PROPOSTA do agente), em cima do que já estava desenhado:
 * <ul>
 * <li>no ACAMPAMENTO (o dos bloqueios e o das bases, Acampamento.desenhar no fim): o ACAMPAMENTO DESMONTADO (a cena rara: uma barraca só nas
 * varas com a lona dobrada, a outra arriada ou de pé, os catres dobrados ou sem a lona, a mesa fechada ou tombada, as caixas empilhadas
 * para embarcar, os galões em fila), a barraca ARRIADA fora da cena, os COTURNOS e o EQUIPAMENTO nas barracas, as CAIXAS abertas,
 * arrombadas e desmanchadas, o GERADOR de campanha (às vezes com o cabo no chão até a barraca: a base 7) e, no NINHO, a REDE DE CAMUFLAGEM
 * no teto, os SACOS da fiada de cima baixos, rasgados e murchos, o saco solto, os CUNHETES vazios, o RÁDIO ou o telefone e o capacete;</li>
 * <li>nas CASAMATAS e nas GUARITAS da base (DesenhosDaBase, no fim): o mesmo do ninho; os OURIÇOS na frente da portaria; a REDE sobre uma
 * vaga vazia do pátio;</li>
 * <li>nos BLOQUEIOS (BloqueiosMilitares, depois do acampamento): os OURIÇOS e os dentes em fila torta antes das barreiras, os sacos da fiada
 * de cima, a rede em cima da parede do ninho, os miúdos atrás dela, o gerador; e o BLOQUEIO ROMPIDO (no máximo um por metrópole): a
 * concertina cortada e puxada para o acostamento, uma barreira tombada no meio da pista e outra girada, os ouriços arrastados, o carro da
 * fila batido de frente na barreira, o caminhão na diagonal e a fila do outro lado, mais rala (o Carros: NaBase).</li>
 * </ul>
 * O SORTEIO É PRÓPRIO (o SAL e os canais 2200 a 2249; a semente da obra pela posição, Obra.dado: o sorteio de antes não anda) e vem DEPOIS
 * de tudo: os sorteios de antes não mudam. A REGRA DE ANTES (naRegraDeAntes, um ThreadLocal, só nas provas) desliga tudo da frente: as
 * digitais de antes saem exatas (o DigitaisMilitaresTest). Nada aceso, sem fogo, sem palavra, sem estêncil; as armas não estão aqui (as
 * caixas e os cunhetes vazios).
 */
public final class Campanha {
	/** O sal da frente 2B (os canais 2200 a 2249). */
	public static final long SAL = 0xCA3A_2B0B_A5E5_2200L;
	static final int C_ACAMPAMENTO = 2200;
	static final int C_BASE = 2210;
	static final int C_BLOQUEIO = 2220;
	static final int C_ROMPIDO = 2230;
	static final int C_QUEDA = 2240;

	/** O acampamento desmontado (a cena rara, a ficha MI 32: 12% dos acampamentos). */
	static final double DESMONTADO = 0.12;
	/** A barraca arriada fora da cena (10% das barracas, mais no estado ruim). */
	static final double ARRIADA = 0.06;
	static final double ARRIADA_NO_RUIM = 0.10;
	/** A rede de camuflagem sobre o ninho e a casamata (30%), o gerador no acampamento da base (40%) e no do bloqueio (20%). */
	static final double REDE_NO_NINHO = 0.30;
	static final double GERADOR_NA_BASE = 0.40;
	static final double GERADOR_NO_BLOQUEIO = 0.20;
	/** Os miúdos do ninho (a ficha: os cunhetes 30%, o rádio 30 a 40%, o capacete 30%) e os da barraca (1 em 3). */
	static final double CUNHETES_NO_NINHO = 0.30;
	static final double RADIO_NO_NINHO = 0.35;
	static final double CAPACETE_NO_NINHO = 0.30;
	static final double COTURNOS_NA_BARRACA = 0.33;
	static final double EQUIPAMENTO_NA_BARRACA = 0.33;
	/** Os sacos da fiada de cima com a forma nova (15 a 30%, mais no estado ruim) e a esvaziada (5%). */
	static final double SACO_MUDADO = 0.15;
	static final double SACO_MUDADO_NO_RUIM = 0.15;
	static final double SACO_MURCHO = 0.05;
	/** Os ouriços em 60% dos bloqueios e em 40% das portarias das bases. */
	static final double OURICOS_NO_BLOQUEIO = 0.60;
	static final double OURICOS_NA_PORTARIA = 0.40;
	/** A rede sobre 1 ou 2 vagas vazias do pátio em 30% das bases. */
	static final double REDE_NO_PATIO = 0.30;

	private static final ThreadLocal<Boolean> DE_ANTES = ThreadLocal.withInitial(() -> Boolean.FALSE);

	private Campanha() {
	}

	/** A regra de antes está ligada (nada da frente 2B: as provas)? */
	public static boolean deAntes() {
		return DE_ANTES.get();
	}

	/** Roda 'f' na REGRA DE ANTES (só nas provas: a mesma conta sem nada da frente 2B; o que estava guardado de antes precisa de um mundo novo). */
	public static <T> T naRegraDeAntes(Supplier<T> f) {
		boolean antes = DE_ANTES.get();
		DE_ANTES.set(Boolean.TRUE);
		try {
			return f.get();
		} finally {
			DE_ANTES.set(antes);
		}
	}

	/** O sorteio próprio de uma obra num lugar (u, v) e num canal: sai do dado da obra (a semente dela e a posição), sem andar o sorteio dela. */
	static SplittableRandom sorteio(Obra o, int u, int v, int canal) {
		long a = (long) (o.dado(u, 0, v, canal) * (1L << 52));
		long b = (long) (o.dado(u, 1, v, canal + 1) * (1L << 52));
		return new SplittableRandom(Povoados.mistura(a ^ (b << 12) ^ SAL));
	}

	/** Uma escolha pelos pesos. */
	static int escolha(SplittableRandom r, double... pesos) {
		double soma = 0;
		for (double p : pesos) {
			soma += p;
		}
		double u = r.nextDouble() * soma;
		for (int i = 0; i < pesos.length; i++) {
			u -= pesos[i];
			if (u < 0) {
				return i;
			}
		}
		return pesos.length - 1;
	}

	// ================================================================================================ as formas de cada miúdo
	/** A forma dos coturnos (o par de pé o mais comum; o marrom-areia em 1 de cada 5). */
	static int formaDosCoturnos(SplittableRandom r) {
		int f = escolha(r, 30, 20, 15, 12, 0, 8);
		if (r.nextDouble() < 0.2) {
			return f == 1 ? 6 : f == 2 ? 7 : 4;
		}
		return f;
	}

	/** A forma do equipamento: 'capacete' só os capacetes (o ninho), senão a mochila e o saco também. */
	static int formaDoEquipamento(SplittableRandom r, boolean capacete) {
		return capacete ? 3 + escolha(r, 50, 50) : escolha(r, 25, 15, 20, 15, 15, 0);
	}

	/** A forma do rádio de campanha (o aberto e saqueado em ~1 de cada 3). */
	static int formaDoRadio(SplittableRandom r) {
		return escolha(r, 22, 13, 15, 10, 8, 32);
	}

	/** A forma dos cunhetes (a pilha, a de cima aberta, a deitada, as espalhadas, a amassada). */
	static int formaDosCunhetes(SplittableRandom r) {
		return escolha(r, 25, 25, 20, 15, 15);
	}

	/** A forma da caixa militar: na base, a aberta é a mais comum; no bloqueio, a fechada continua a mais comum (a ficha MI 18). */
	static int formaDaCaixa(SplittableRandom r, boolean naBase) {
		return naBase ? escolha(r, 35, 40, 5, 15, 5) : escolha(r, 60, 25, 5, 7, 3);
	}

	/** A forma do gerador de campanha (a cor pela 'amarelo'): o saqueado em metade. */
	static int formaDoGerador(SplittableRandom r, boolean amarelo, boolean comCabo) {
		if (comCabo) {
			return 1;
		}
		int f = escolha(r, 32, 50, 9, 9);
		if (amarelo) {
			return f == 0 ? 5 : f == 1 ? 6 : f == 2 ? 7 : 6;
		}
		return f == 0 ? 0 : f == 1 ? 2 : f == 2 ? 3 : 4;
	}

	/** O saco da fiada de cima: a forma nova (1 a baixa, 2 a rasgada, 4 a murcha) ou 0 (a de antes). */
	static int formaDoSaco(SplittableRandom r, double falta) {
		double u = r.nextDouble();
		if (u < SACO_MURCHO) {
			return 4;
		}
		if (u < SACO_MURCHO + SACO_MUDADO + SACO_MUDADO_NO_RUIM * falta) {
			return r.nextDouble() < 0.55 ? 1 : 2;
		}
		return 0;
	}

	// ================================================================================================ o acampamento
	/** Uma barraca desenhada (o quadro e o fundo) e a leitura dela na cena. */
	record Barraca(Acampamento.Quadro q, int fundo) {
	}

	/** O que o Acampamento.desenhar deixou: os quadros dos ninhos e das barracas, a mesa (u, v) e o retângulo. */
	record NoAcampamento(int u0, int v0, int lu, int lv, List<Acampamento.Quadro> ninhos, List<Barraca> barracas, int um, int vm, int cor, double falta,
			boolean naBase) {
	}

	/** A leitura de uma barraca (a ficha MI 32): de pé, só nas varas (com a lona dobrada) ou arriada sobre os catres. */
	enum Leitura {
		DE_PE, ESQUELETO, ARRIADA
	}

	/** O que a cena e o resto do acampamento puseram (para os testes e o dev): o meio do primeiro ninho com a rede (u, v) ou null. */
	record Feito(boolean desmontado, List<Leitura> leituras, int redes, int geradores, boolean caboNoChao, double[] ninhoComRede) {
		Feito(boolean desmontado, List<Leitura> leituras, int redes, int geradores, boolean caboNoChao) {
			this(desmontado, leituras, redes, geradores, caboNoChao, null);
		}
	}

	/**
	 * A FRENTE 2B NO ACAMPAMENTO (depois de tudo o que o Acampamento.desenhar pôs; o sorteio próprio): a cena do acampamento desmontado, a
	 * barraca arriada, os miúdos das barracas, as caixas, o gerador e o ninho. Devolve o que pôs (nada na regra de antes).
	 */
	static Feito noAcampamento(Obra o, NoAcampamento a) {
		if (deAntes()) {
			return new Feito(false, List.of(), 0, 0, false);
		}
		SplittableRandom r = sorteio(o, a.u0(), a.v0(), C_ACAMPAMENTO);
		boolean cena = r.nextDouble() < DESMONTADO;
		List<Leitura> leituras = new ArrayList<>();
		for (int i = 0; i < a.barracas().size(); i++) {
			Leitura l;
			if (cena) {
				// cada barraca a sua, nunca as duas iguais: a primeira só nas varas; a outra arriada ou de pé
				l = i == 0 ? Leitura.ESQUELETO : r.nextDouble() < 0.5 ? Leitura.ARRIADA : Leitura.DE_PE;
			} else {
				l = r.nextDouble() < ARRIADA + ARRIADA_NO_RUIM * a.falta() ? Leitura.ARRIADA : Leitura.DE_PE;
			}
			leituras.add(l);
		}
		for (int i = 0; i < a.barracas().size(); i++) {
			Barraca b = a.barracas().get(i);
			switch (leituras.get(i)) {
				case ESQUELETO -> esqueleto(o, b, a.cor(), r);
				case ARRIADA -> arriada(o, b, a.cor(), r);
				case DE_PE -> miudosDaBarraca(o, b, r);
			}
		}
		// a mesa: na cena, fechada ou tombada; fora dela, tombada às vezes
		int mesa = Obra.extra(o.codigoEm(a.um(), 1, a.vm()));
		if (o.em(a.um(), 1, a.vm()) == Material.MESA_DOBRAVEL && mesa == 0) {
			int f = cena ? (r.nextDouble() < 0.6 ? 1 : 2) : r.nextDouble() < 0.05 ? 2 : 0;
			if (f != 0) {
				o.por(a.um(), 1, a.vm(), Material.MESA_DOBRAVEL, Obra.dir(o.codigoEm(a.um(), 1, a.vm())), f);
			}
		}
		// as caixas: na cena, todas fechadas e empilhadas para embarcar, os galões em fila; fora dela, as formas da caixa
		for (int u = a.u0(); u < a.u0() + a.lu(); u++) {
			for (int v = a.v0(); v < a.v0() + a.lv(); v++) {
				for (int y = 1; y <= 2; y++) {
					if (o.em(u, y, v) == Material.CAIXA_MILITAR && !cena) {
						int f = formaDaCaixa(r, a.naBase());
						if (f != 0) {
							// a aberta e a arrombada não ficam empilhadas: a de cima vai para o chão ao lado (ou sai)
							o.por(u, y, v, Material.CAIXA_MILITAR, Obra.dir(o.codigoEm(u, y, v)), f);
						}
					}
				}
				// a caixa de cima de uma aberta (a tampa em pé não segura nada): sai
				if (o.em(u, 2, v) == Material.CAIXA_MILITAR && o.em(u, 1, v) == Material.CAIXA_MILITAR && Obra.extra(o.codigoEm(u, 1, v)) != 0) {
					o.tirar(u, 2, v);
				}
			}
		}
		if (cena) {
			embarque(o, a, r);
		}
		// o ninho (e o segundo)
		int redes = 0;
		double[] comRede = null;
		for (Acampamento.Quadro q : a.ninhos()) {
			if (ninho(o, q, a.cor(), a.falta(), r)) {
				redes++;
				if (comRede == null) {
					comRede = new double[] {(q.u(0, 0) + q.u(3, 2)) / 2.0 + 0.5, (q.v(0, 0) + q.v(3, 2)) / 2.0 + 0.5};
				}
			}
		}
		// o gerador de campanha
		int geradores = 0;
		boolean cabo = false;
		if (r.nextDouble() < (a.naBase() ? GERADOR_NA_BASE : GERADOR_NO_BLOQUEIO)) {
			int[] g = lugarDoGerador(o, a, r);
			if (g != null) {
				boolean amarelo = r.nextDouble() < 0.3;
				boolean comCabo = !amarelo && !a.barracas().isEmpty() && r.nextDouble() < 0.3;
				int f = formaDoGerador(r, amarelo, comCabo);
				o.por(g[0], 1, g[1], Material.GERADOR, r.nextInt(4), f);
				geradores++;
				if (comCabo) {
					cabo = caboAteABarraca(o, g[0], g[1], a.barracas().get(0), r);
				}
			}
		}
		return new Feito(cena, List.copyOf(leituras), redes, geradores, cabo, comRede);
	}

	/** A barraca só nas varas (a desmontada): a lona sai, as varas de pé na frente e no fundo, a cumeeira deitada, a lona dobrada ao lado. */
	static void esqueleto(Obra o, Barraca b, int cor, SplittableRandom r) {
		Acampamento.Quadro q = b.q();
		int ultimo = b.fundo() - 1;
		for (int bb = 0; bb < b.fundo(); bb++) {
			for (int a = 0; a < Acampamento.LARGURA_DA_BARRACA; a++) {
				for (int y = 1; y <= 2; y++) {
					if (o.em(q.u(a, bb), y, q.v(a, bb)) == Material.LONA) {
						o.tirar(q.u(a, bb), y, q.v(a, bb));
					}
				}
			}
		}
		for (int a = 1; a <= 2; a++) {
			q.por(o, a, 1, 0, Material.VARA, 1, 0);
			q.por(o, a, 1, ultimo, Material.VARA, 1, 0);
		}
		// a cumeeira deitada em cima das varas (ao longo do fundo: o eixo local de b)
		for (int bb = 0; bb <= ultimo; bb++) {
			q.por(o, 1, 2, bb, Material.VARA, 2, 0);
		}
		// os catres: dobrados de pé (encostados nas varas), sem a lona, ou já levados
		for (int bb = 1; bb < ultimo; bb++) {
			for (int a = 1; a <= 2; a++) {
				Material m = o.em(q.u(a, bb), 1, q.v(a, bb));
				if (m == Material.CATRE) {
					double u = r.nextDouble();
					if (u < 0.45) {
						q.por(o, a, 1, bb, Material.CATRE, 1, 1);
					} else if (u < 0.65) {
						q.por(o, a, 1, bb, Material.CATRE, 1, 2);
					} else {
						o.tirar(q.u(a, bb), 1, q.v(a, bb));
					}
				} else if (m == Material.GALOES || m == Material.LIXO_DE_ACAMPAMENTO) {
					o.tirar(q.u(a, bb), 1, q.v(a, bb));
				}
			}
		}
		// a lona dobrada no chão, de um lado da barraca (o fardo amarrado); às vezes dois
		int lado = r.nextBoolean() ? -1 : Acampamento.LARGURA_DA_BARRACA;
		int fardos = 1 + (r.nextDouble() < 0.4 ? 1 : 0);
		// o fardo num chão livre do lado sorteado (ou do outro, ou dentro, onde os catres saíram): a lona fica no acampamento, dobrada
		for (int[] c : new int[][] {{lado, 1}, {lado, 3}, {lado == -1 ? Acampamento.LARGURA_DA_BARRACA : -1, 1}, {1, 1}, {2, 2}, {1, 3}, {2, 1}}) {
			if (fardos > 0 && c[1] < b.fundo() && q.vazio(o, c[0], 1, c[1])) {
				q.por(o, c[0], 1, c[1], Material.LONA, r.nextInt(4), Material.lona(cor, 4));
				fardos--;
			}
		}
	}

	/** A barraca arriada (as varas tombadas, a lona caída por cima de tudo: sobre o catre, a arriada sobre ele; no chão, a deitada). */
	static void arriada(Obra o, Barraca b, int cor, SplittableRandom r) {
		Acampamento.Quadro q = b.q();
		int ultimo = b.fundo() - 1;
		for (int bb = 0; bb <= ultimo; bb++) {
			for (int a = 0; a < Acampamento.LARGURA_DA_BARRACA; a++) {
				int u = q.u(a, bb);
				int v = q.v(a, bb);
				if (o.em(u, 2, v) == Material.LONA || o.em(u, 2, v) == Material.VARA) {
					o.tirar(u, 2, v);
				}
				Material m = o.em(u, 1, v);
				if (m == Material.CATRE) {
					o.por(u, 1, v, Material.LONA, r.nextInt(4), Material.lona(cor, 6));
				} else if (m == Material.LONA || m == Material.VARA || m == Material.GALOES || m == Material.LIXO_DE_ACAMPAMENTO || m == Material.NADA) {
					if (m == Material.NADA && r.nextDouble() < 0.25) {
						continue;
					}
					o.por(u, 1, v, Material.LONA, r.nextInt(4), Material.lona(cor, 5));
				}
			}
		}
	}

	/** Os miúdos da barraca de pé: os coturnos ao lado de um catre (1 em 3), a mochila ou o saco (1 em 3). */
	static void miudosDaBarraca(Obra o, Barraca b, SplittableRandom r) {
		Acampamento.Quadro q = b.q();
		List<int[]> livres = new ArrayList<>();
		for (int bb = 1; bb < b.fundo() - 1; bb++) {
			for (int a = 1; a <= 2; a++) {
				if (q.vazio(o, a, 1, bb)) {
					livres.add(new int[] {a, bb});
				}
			}
		}
		if (!livres.isEmpty() && r.nextDouble() < COTURNOS_NA_BARRACA) {
			int[] c = livres.remove(r.nextInt(livres.size()));
			q.por(o, c[0], 1, c[1], Material.COTURNOS, r.nextInt(4), formaDosCoturnos(r));
		}
		if (!livres.isEmpty() && r.nextDouble() < EQUIPAMENTO_NA_BARRACA) {
			int[] c = livres.remove(r.nextInt(livres.size()));
			q.por(o, c[0], 1, c[1], Material.EQUIPAMENTO, r.nextInt(4), formaDoEquipamento(r, false));
		}
	}

	/** A cena do embarque: as caixas fechadas empilhadas ao lado da mesa (duas de cada) e os galões em fila. */
	static void embarque(Obra o, NoAcampamento a, SplittableRandom r) {
		int pilhas = 0;
		for (int du = 1; du <= 4 && pilhas < 2; du++) {
			int u = a.um() + du;
			int v = a.vm();
			if (u < a.u0() + a.lu() && !o.em(u, 1, v).solido() && !o.em(u, 2, v).solido()) {
				o.por(u, 1, v, Material.CAIXA_MILITAR, 0, 0);
				o.por(u, 2, v, Material.CAIXA_MILITAR, r.nextInt(2) * 2, 0);
				pilhas++;
			}
		}
		int galoes = 0;
		int v = a.vm() + 1;
		for (int du = -1; du <= 3 && galoes < 3; du++) {
			int u = a.um() + du;
			if (u >= a.u0() && u < a.u0() + a.lu() && v < a.v0() + a.lv() && !o.em(u, 1, v).solido()) {
				o.por(u, 1, v, Material.GALOES, 0);
				galoes++;
			}
		}
	}

	/**
	 * O NINHO (o U de sacos de 4 × 3 do Acampamento.ninho, ou a casamata): a REDE no teto (30%: os sacos de cima ficam inteiros, ela deita
	 * neles; duas varas seguram o fundo aberto), os sacos da fiada de cima com a forma nova, o saco solto dentro, os cunhetes, o rádio e o
	 * capacete. 'q' é o quadro do ninho (a de 0 a la − 1, b de 0 a lb − 1, a frente em b = 0). Diz se pôs a rede.
	 */
	static boolean ninho(Obra o, Acampamento.Quadro q, int cor, double falta, SplittableRandom r) {
		return ninho(o, q, 4, 3, cor, falta, r);
	}

	static boolean ninho(Obra o, Acampamento.Quadro q, int la, int lb, int cor, double falta, SplittableRandom r) {
		boolean rede = r.nextDouble() < REDE_NO_NINHO;
		for (int a = 0; a < la; a++) {
			for (int b = 0; b < lb; b++) {
				int u = q.u(a, b);
				int v = q.v(a, b);
				if (o.em(u, 2, v) == Material.SACOS_DE_AREIA && !rede) {
					int f = formaDoSaco(r, falta);
					if (f != 0) {
						o.por(u, 2, v, Material.SACOS_DE_AREIA, Obra.dir(o.codigoEm(u, 2, v)), f);
					}
				}
			}
		}
		if (rede) {
			// as varas no fundo aberto (em cima do saco de baixo dos lados) e a rede no teto, deitada nos sacos
			for (int a : new int[] {0, la - 1}) {
				for (int y = 1; y <= 2; y++) {
					if (q.vazio(o, a, y, lb - 1)) {
						q.por(o, a, y, lb - 1, Material.VARA, 1, 0);
					}
				}
			}
			int rasgo = r.nextInt(la * lb);
			for (int a = 0; a < la; a++) {
				for (int b = 0; b < lb; b++) {
					if (q.vazio(o, a, 3, b)) {
						int jeito = a * lb + b == rasgo && r.nextDouble() < 0.6 ? 1 : 0;
						q.por(o, a, 3, b, Material.REDE, r.nextInt(4), Material.rede(cor, jeito));
					}
				}
			}
		}
		// os miúdos de dentro
		List<int[]> livres = new ArrayList<>();
		for (int a = 1; a < la - 1; a++) {
			for (int b = 1; b < lb; b++) {
				if (q.vazio(o, a, 1, b)) {
					livres.add(new int[] {a, b});
				}
			}
		}
		if (!livres.isEmpty() && r.nextDouble() < CUNHETES_NO_NINHO) {
			int[] c = livres.remove(r.nextInt(livres.size()));
			q.por(o, c[0], 1, c[1], Material.CUNHETES, r.nextInt(4), formaDosCunhetes(r));
		}
		if (!livres.isEmpty() && r.nextDouble() < RADIO_NO_NINHO) {
			int[] c = livres.remove(r.nextInt(livres.size()));
			q.por(o, c[0], 1, c[1], Material.RADIO_DE_CAMPANHA, r.nextInt(4), formaDoRadio(r));
		}
		if (!livres.isEmpty() && r.nextDouble() < CAPACETE_NO_NINHO) {
			int[] c = livres.remove(r.nextInt(livres.size()));
			q.por(o, c[0], 1, c[1], Material.EQUIPAMENTO, r.nextInt(4), formaDoEquipamento(r, true));
		}
		if (!livres.isEmpty() && r.nextDouble() < 0.12 + 0.1 * falta) {
			int[] c = livres.remove(r.nextInt(livres.size()));
			q.por(o, c[0], 1, c[1], Material.SACOS_DE_AREIA, r.nextInt(4), 3);
		}
		return rede;
	}

	/** O lugar do gerador no acampamento: ao lado da mesa, ou no fundo; null se não houver chão livre. */
	static int[] lugarDoGerador(Obra o, NoAcampamento a, SplittableRandom r) {
		int[][] candidatos = {{a.um() - 2, a.vm()}, {a.um() + 3, a.vm() + 1}, {a.um() - 2, a.vm() + 2}, {a.u0() + 1, a.v0() + a.lv() - 2},
			{a.u0() + a.lu() - 2, a.v0() + a.lv() - 2}};
		int inicio = r.nextInt(candidatos.length);
		for (int k = 0; k < candidatos.length; k++) {
			int[] c = candidatos[(inicio + k) % candidatos.length];
			if (c[0] >= a.u0() && c[0] < a.u0() + a.lu() && c[1] >= a.v0() && c[1] < a.v0() + a.lv() && !o.em(c[0], 1, c[1]).solido()
					&& !o.em(c[0], 2, c[1]).solido()) {
				return c;
			}
		}
		return null;
	}

	// ================================================================================================ o bloqueio
	/** A célula está dentro da caixa {x0, z0, x1, z1}? */
	static boolean naCaixa(int[] c, int x, int z) {
		return x >= c[0] && x <= c[2] && z >= c[1] && z <= c[3];
	}

	/**
	 * A FRENTE 2B NO BLOQUEIO (depois do acampamento: o lugar dele não muda; o sorteio próprio pela semente da composição): os OURIÇOS e os
	 * dentes em fila torta entre a concertina e as barreiras (em 60%), a forma dos SACOS da fiada de cima, a REDE em cima da parede de um ninho
	 * (30% de cada), os CUNHETES, o RÁDIO e o capacete atrás dela, e o GERADOR (20%). Toda peça nova fica dentro da CAIXA de antes (a caixa
	 * lida pelos sítios de antes, os presídios, a rede da rodovia, as subestações: nada deles muda) e numa coluna sem peça (a rede, em cima dos
	 * sacos). 'onde' dá o ponto (t, l) do bloqueio; 'meia', a meia pista. Na regra de antes, o bloqueio de antes.
	 */
	static BloqueiosMilitares.Bloqueio noBloqueio(BloqueiosMilitares.Bloqueio b, BloqueiosMilitares.Onde onde, int rumoDaVia, long semente, double meia) {
		if (deAntes()) {
			return b;
		}
		// um sorteio para cada coisa (os sacos, a rede, os ouriços, os miúdos, o gerador): o número de sacos que o terreno deixa não anda os outros
		SplittableRandom r = new SplittableRandom(Povoados.mistura(semente ^ SAL ^ C_BLOQUEIO * 0x9E37_79B9_7F4A_7C15L));
		double falta = 0.2 + 0.6 * r.nextDouble();
		SplittableRandom rRede = r.split();
		SplittableRandom rOuricos = r.split();
		SplittableRandom rMiudos = r.split();
		SplittableRandom rGerador = r.split();
		// a caixa SEM o acampamento (a dele é maior; sem ele, as peças novas não dependem do lugar do acampamento: o acesso da base refeito com
		// a junção de antes tem o mesmo bloqueio)
		int[] caixa = semOAcampamento(b).caixa();
		List<BloqueiosMilitares.Peca> pecas = new ArrayList<>();
		java.util.Set<Long> ocupadas = new java.util.HashSet<>();
		java.util.Map<Long, Integer> porColuna = new java.util.HashMap<>();
		java.util.Set<Long> comSaco = new java.util.HashSet<>();
		for (BloqueiosMilitares.Peca p : b.pecas()) {
			long ch = BloqueiosMilitares.chave(p.x(), p.z());
			ocupadas.add(ch);
			porColuna.merge(ch, 1, Integer::sum);
			if (p.m() == Material.SACOS_DE_AREIA) {
				comSaco.add(ch);
			}
		}
		// a rede só pousa no saco que é a única peça da coluna (o holofote em cima do saco não segura a rede: ObrasDaBase.peca)
		comSaco.removeIf(ch -> porColuna.get(ch) > 1);
		// as colunas da rampa e do acampamento (com o anel) não recebem peça nova: o chunk põe o chão e a obra deles
		for (int[] c : b.rampa()) {
			ocupadas.add(BloqueiosMilitares.chave(c[0], c[1]));
		}
		for (com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada a : b.acampamentos()) {
			int[] rr = a.retangulo();
			for (int x = rr[0]; x <= rr[2]; x++) {
				for (int z = rr[1]; z <= rr[3]; z++) {
					ocupadas.add(BloqueiosMilitares.chave(x, z));
				}
			}
		}
		// as redes: um ninho de cada lado, cada um em 30%; as colunas da parede (k de −2 a 2) com o saco ficam inteiras
		java.util.Set<Long> comRede = new java.util.HashSet<>();
		List<BloqueiosMilitares.Peca> redes = new ArrayList<>();
		int cor = rRede.nextDouble() < 0.6 ? 0 : 1;
		for (int lado : new int[] {-1, 1}) {
			if (rRede.nextDouble() >= REDE_NO_NINHO) {
				continue;
			}
			double l = lado * (meia + 2);
			int rasgo = rRede.nextInt(5) - 2;
			for (int k = -2; k <= 2; k++) {
				int[] c = celula(onde.em(k, l));
				long ch = BloqueiosMilitares.chave(c[0], c[1]);
				if (comSaco.contains(ch) && !comRede.contains(ch)) {
					comRede.add(ch);
					int jeito = k == rasgo && rRede.nextDouble() < 0.6 ? 1 : 0;
					redes.add(new BloqueiosMilitares.Peca(c[0], c[1], Material.REDE, rRede.nextInt(4), 1, BloqueiosMilitares.NO_CHAO, Material.rede(cor, jeito), 1));
				}
			}
		}
		// os sacos da fiada de cima (o de cima de cada pilha: ObrasDaBase.estado), menos os de baixo da rede
		for (BloqueiosMilitares.Peca p : b.pecas()) {
			if (p.m() == Material.SACOS_DE_AREIA && !comRede.contains(BloqueiosMilitares.chave(p.x(), p.z()))) {
				int f = formaDoSaco(r, falta);
				pecas.add(f == 3 ? p : p.comExtra(f));
			} else {
				pecas.add(p);
			}
		}
		pecas.addAll(redes);
		// os ouriços e os dentes de concreto entre a concertina e as barreiras, de través, com os vãos, nunca alinhados
		if (rOuricos.nextDouble() < OURICOS_NO_BLOQUEIO) {
			for (double l = -meia - 0.5; l <= meia + 0.6; l += 1.15 + 0.3 * rOuricos.nextDouble()) {
				if (rOuricos.nextDouble() < 0.3) {
					continue;
				}
				double t = -6 + (rOuricos.nextDouble() - 0.5) * 1.4;
				int[] c = celula(onde.em(t, l));
				if (novaPeca(caixa, ocupadas, c)) {
					pecas.add(new BloqueiosMilitares.Peca(c[0], c[1], Material.OURICO, rOuricos.nextInt(4), 1, BloqueiosMilitares.NO_CHAO,
							escolha(rOuricos, 52, 22, 10, 10, 6), 1));
				}
			}
		}
		// os miúdos atrás da parede de um ninho (o lado de fora da via) e o gerador na ponta dele
		for (int lado : new int[] {-1, 1}) {
			double l = lado * (meia + 3);
			List<Integer> ks = new ArrayList<>(List.of(-2, -1, 0, 1, 2));
			Material[] miudos = {Material.CUNHETES, Material.RADIO_DE_CAMPANHA, Material.EQUIPAMENTO};
			double[] chances = {CUNHETES_NO_NINHO, RADIO_NO_NINHO, CAPACETE_NO_NINHO};
			for (int i = 0; i < miudos.length; i++) {
				if (rMiudos.nextDouble() >= chances[i] || ks.isEmpty()) {
					continue;
				}
				int k = ks.remove(rMiudos.nextInt(ks.size()));
				int[] c = celula(onde.em(k, l));
				if (!novaPeca(caixa, ocupadas, c)) {
					continue;
				}
				int forma = i == 0 ? formaDosCunhetes(rMiudos) : i == 1 ? formaDoRadio(rMiudos) : formaDoEquipamento(rMiudos, true);
				pecas.add(new BloqueiosMilitares.Peca(c[0], c[1], miudos[i], rMiudos.nextInt(4), 1, BloqueiosMilitares.NO_CHAO, forma, 1));
			}
		}
		if (rGerador.nextDouble() < GERADOR_NO_BLOQUEIO) {
			int lado = rGerador.nextBoolean() ? 1 : -1;
			int[] c = celula(onde.em(rGerador.nextBoolean() ? 3 : -3, lado * (meia + 3)));
			if (novaPeca(caixa, ocupadas, c)) {
				boolean amarelo = rGerador.nextDouble() < 0.3;
				pecas.add(new BloqueiosMilitares.Peca(c[0], c[1], Material.GERADOR, (rumoDaVia + 1) & 3, 1, BloqueiosMilitares.NO_CHAO,
						formaDoGerador(rGerador, amarelo, false), 1));
			}
		}
		return new BloqueiosMilitares.Bloqueio(b.onde(), b.cidade(), b.t(), b.estacao(), List.copyOf(pecas), b.veiculos(), b.reservas(), b.x(), b.z(), b.y(),
				b.acampamentos(), b.rampa(), b.rompido());
	}

	/**
	 * O mesmo bloqueio sem os acampamentos e sem a rampa (a caixa só das peças e dos veículos: as duas dependem da altura do acesso da base, que
	 * a junção de antes muda, e as peças novas não podem depender delas).
	 */
	static BloqueiosMilitares.Bloqueio semOAcampamento(BloqueiosMilitares.Bloqueio b) {
		return new BloqueiosMilitares.Bloqueio(b.onde(), b.cidade(), b.t(), b.estacao(), b.pecas(), b.veiculos(), b.reservas(), b.x(), b.z(), b.y(), List.of(),
				List.of(), b.rompido());
	}

	/** A célula do ponto do mundo. */
	static int[] celula(double[] p) {
		return new int[] {(int) Math.floor(p[0]), (int) Math.floor(p[1])};
	}

	/** A peça nova cabe na célula (dentro da caixa de antes, sem outra peça)? Se cabe, a célula passa a ser dela. */
	static boolean novaPeca(int[] caixa, java.util.Set<Long> ocupadas, int[] c) {
		return naCaixa(caixa, c[0], c[1]) && ocupadas.add(BloqueiosMilitares.chave(c[0], c[1]));
	}

	/** A chance de uma metrópole com bloqueio nas entradas ter UM deles rompido (calibrada no teste para ~15% dos bloqueios das entradas). */
	static final double ROMPIDO = 0.22;

	/**
	 * O BLOQUEIO ROMPIDO (a ficha MI 33; o bloqueio por onde a fila passou à força), de um bloqueio da entrada: a concertina CORTADA (as peças
	 * da pista saem; os rolos abertos e achatados nos dois acostamentos), uma barreira da mão de quem chega TOMBADA no meio da pista e uma da
	 * outra mão GIRADA para fora da chicana, os OURIÇOS da pista arrastados para o acostamento (tombados às vezes), o primeiro carro da fila
	 * BATIDO de frente na barreira (o Carros: o amassado da frente e a porta aberta), o CAMINHÃO militar empurrado na DIAGONAL e a FILA DO
	 * OUTRO LADO, mais rala (1 ou 2 carros depois dos militares, só onde a caixa de antes os cobre). As reservas e a caixa não mudam. O
	 * ninho fica inteiro e vazio.
	 */
	static BloqueiosMilitares.Bloqueio romper(BloqueiosMilitares.Bloqueio b, SplittableRandom r) {
		if (b.t() == null || b.veiculos().isEmpty()) {
			return b;
		}
		int d = b.veiculos().get(0).sentido();
		double s = b.estacao();
		double meia = BloqueiosMilitares.MEIA;
		BloqueiosMilitares.Onde onde = (tt, l) -> BloqueiosMilitares.ponto(b.t(), s + d * tt, d * l);
		double[] dir = Povoados.direcaoNaEstacao(b.t(), s);
		int rumoDaVia = BloqueiosMilitares.rumo(dir[0] * d, dir[1] * d);
		int[] caixa = b.caixa();
		// as peças: a concertina sai da pista; as barreiras; os ouriços da pista para o acostamento
		List<BloqueiosMilitares.Peca> pecas = new ArrayList<>();
		java.util.Set<Long> ocupadas = new java.util.HashSet<>();
		for (int[] c : b.rampa()) {
			ocupadas.add(BloqueiosMilitares.chave(c[0], c[1]));
		}
		for (com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada a : b.acampamentos()) {
			int[] rr = a.retangulo();
			for (int x = rr[0]; x <= rr[2]; x++) {
				for (int z = rr[1]; z <= rr[3]; z++) {
					ocupadas.add(BloqueiosMilitares.chave(x, z));
				}
			}
		}
		int[] tombada = celula(onde.em(-4, 0.5));
		int[] girada = celula(onde.em(0, -2.5));
		List<BloqueiosMilitares.Peca> ouricos = new ArrayList<>();
		for (BloqueiosMilitares.Peca p : b.pecas()) {
			if (p.m() == Material.CONCERTINA) {
				continue;
			}
			if (p.m() == Material.BARREIRA && p.x() == tombada[0] && p.z() == tombada[1]) {
				continue;
			}
			if (p.m() == Material.OURICO) {
				ouricos.add(p);
				continue;
			}
			if (p.m() == Material.BARREIRA && p.x() == girada[0] && p.z() == girada[1]) {
				continue;
			}
			pecas.add(p);
			ocupadas.add(BloqueiosMilitares.chave(p.x(), p.z()));
		}
		for (int lado : new int[] {-1, 1}) {
			for (double t = -9; t <= -7; t += 1) {
				int[] c = celula(onde.em(t, lado * (meia + 0.7)));
				if (novaPeca(caixa, ocupadas, c)) {
					pecas.add(new BloqueiosMilitares.Peca(c[0], c[1], Material.CONCERTINA_CORTADA, rumoDaVia, 1, BloqueiosMilitares.NO_CHAO, 0, 1));
				}
			}
		}
		int[] noMeio = celula(onde.em(-1.5, 0.4));
		if (novaPeca(caixa, ocupadas, noMeio)) {
			pecas.add(new BloqueiosMilitares.Peca(noMeio[0], noMeio[1], Material.BARREIRA_TOMBADA, (rumoDaVia + (r.nextBoolean() ? 1 : 3)) & 3, 1,
					BloqueiosMilitares.NO_CHAO, 0, 1));
		}
		int[] fora = celula(onde.em(1.5, -2.5));
		if (novaPeca(caixa, ocupadas, fora)) {
			pecas.add(new BloqueiosMilitares.Peca(fora[0], fora[1], Material.BARREIRA, (rumoDaVia + 1) & 3, 1, BloqueiosMilitares.NO_CHAO, 0, 1));
		}
		for (BloqueiosMilitares.Peca o : ouricos) {
			// o ouriço arrastado: para o acostamento do lado em que estava, na mesma altura da via
			Povoados.Posicao pos = Povoados.posicao(b.t(), o.x() + 0.5, o.z() + 0.5);
			double l = pos == null ? meia : pos.lado() * d;
			double t = pos == null ? -6 : (pos.estacao() - s) * d;
			int[] c = celula(onde.em(t + (r.nextDouble() - 0.5), Math.signum(l == 0 ? 1 : l) * (BloqueiosMilitares.BORDA + 0.3)));
			if (novaPeca(caixa, ocupadas, c)) {
				pecas.add(new BloqueiosMilitares.Peca(c[0], c[1], Material.OURICO, r.nextInt(4), 1, BloqueiosMilitares.NO_CHAO, r.nextDouble() < 0.5 ? 1 : o.extra(),
						1));
			}
		}
		// os veículos: o primeiro da fila batido na barreira, o caminhão na diagonal, a fila do outro lado
		List<BloqueiosMilitares.Veiculo> veiculos = new ArrayList<>();
		BloqueiosMilitares.Veiculo primeiro = null;
		for (BloqueiosMilitares.Veiculo v : b.veiculos()) {
			if (v.civil() && (primeiro == null || (v.s() - s) * d > (primeiro.s() - s) * d)) {
				primeiro = v;
			}
		}
		for (BloqueiosMilitares.Veiculo v : b.veiculos()) {
			if (v == primeiro) {
				float giro = (float) ((r.nextBoolean() ? 1 : -1) * (6 + 10 * r.nextDouble()));
				veiculos.add(new BloqueiosMilitares.Veiculo(v.tipo(), v.grau(), v.semente(), true, v.t(), s + d * -6.9, v.lado(), v.sentido(), giro, 0, 0, 0, 0,
						true));
			} else if (!v.civil() && v.tipo().equals("CAMINHAO_MILITAR")) {
				float giro = (float) ((r.nextBoolean() ? 1 : -1) * (35 + 20 * r.nextDouble()));
				veiculos.add(new BloqueiosMilitares.Veiculo(v.tipo(), v.grau(), v.semente(), false, v.t(), v.s(), v.lado(), v.sentido(), giro, 0, 0, 0, 0,
						v.batido()));
			} else {
				veiculos.add(v);
			}
		}
		int doOutroLado = 0;
		for (double t = 22; t >= 14 && doOutroLado < 2; t -= 2) {
			for (double l : new double[] {-meia / 2, meia / 2}) {
				if (doOutroLado >= 2 || r.nextDouble() < 0.35) {
					continue;
				}
				double[] p = BloqueiosMilitares.ponto(b.t(), s + d * t, d * l);
				int x = (int) Math.floor(p[0]);
				int z = (int) Math.floor(p[1]);
				if (!naCaixa(caixa, x - 6, z - 6) || !naCaixa(caixa, x + 6, z + 6)) {
					continue;
				}
				boolean longe = true;
				for (BloqueiosMilitares.Veiculo v : veiculos) {
					double vt = (v.s() - s) * d;
					double vl = v.lado() * d;
					longe &= Math.abs(vt - t) >= 6 || Math.abs(vl - l) >= 2.8;
				}
				if (!longe) {
					continue;
				}
				veiculos.add(new BloqueiosMilitares.Veiculo("CIVIL", 0, r.nextLong(), true, b.t(), s + d * t, d * l, d, (float) (r.nextDouble() * 16 - 8), 0, 0, 0,
						0, false));
				doOutroLado++;
			}
		}
		BloqueiosMilitares.Bloqueio rompido = new BloqueiosMilitares.Bloqueio(b.onde(), b.cidade(), b.t(), b.estacao(), List.copyOf(pecas), List.copyOf(veiculos),
				b.reservas(), b.x(), b.z(), b.y(), b.acampamentos(), b.rampa(), true);
		// a caixa não muda (os sítios de antes a leem): o que sairia dela não entra
		return java.util.Arrays.equals(rompido.caixa(), caixa) ? rompido : b;
	}

	/**
	 * O CABO DO GERADOR NO CHÃO até a entrada da barraca (a base 7: o nó dos fios em cima do gerador guarda o cabo deitado, em três pedaços
	 * com uma volta no meio). Diz se pôs.
	 */
	static boolean caboAteABarraca(Obra o, int gu, int gv, Barraca b, SplittableRandom r) {
		if (o.em(gu, 2, gv).solido()) {
			return false;
		}
		Acampamento.Quadro q = b.q();
		double eu = q.u(1, 0) + 0.5 + (q.u(2, 0) - q.u(1, 0)) * 0.5;
		double ev = q.v(1, 0) + 0.5 + (q.v(2, 0) - q.v(1, 0)) * 0.5;
		double chao = 1.03;
		List<double[]> pontos = new ArrayList<>();
		pontos.add(new double[] {gu + 0.5, 1.25, gv + 0.5});
		pontos.add(new double[] {gu + 0.5, chao, gv + 0.5 + (gv < ev ? 0.6 : -0.6)});
		double mu = (gu + 0.5 + eu) / 2 + (r.nextDouble() - 0.5) * 1.6;
		double mv = (gv + 0.5 + ev) / 2 + (r.nextDouble() - 0.5) * 1.6;
		pontos.add(new double[] {mu, chao, mv});
		pontos.add(new double[] {eu, chao, ev});
		o.por(gu, 2, gv, Material.NO_DOS_FIOS);
		for (FichaDosFios.Fio f : FichaDosFios.noChao(pontos, FichaDosFios.Material.CABO)) {
			o.prenderFio(gu, 2, gv, f);
		}
		return true;
	}
}
