package com.devilsden.ruinas.cidade;

import java.util.SplittableRandom;
import java.util.function.Supplier;

import com.devilsden.ruinas.cidade.Arquiteto.Desenho;
import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * OS ESTABELECIMENTOS (M3c2, pedido do dono de 06/10/2026): "estruturas que realmente lembrem
 * estabelecimentos da vida real, postos de gasolina, lojas de conveniência, mercados, hospitais,
 * delegacias, escolas, shoppings e outras construções que fazem parte da sociedade", diferentes das
 * casas na largura, no tamanho e no material.
 *
 * Cada um tem a cara do que era, para o jogador reconhecer de longe:
 * - LOJA, FARMÁCIA e CONVENIÊNCIA (num lote de casa): a vitrine, a porta de aço, o toldo e a faixa de
 *   painel colorido com o letreiro; a farmácia com a cruz verde para fora, na quina;
 * - POSTO: a cobertura com a faixa da bandeira, as ilhas com as bombas, a loja de conveniência no
 *   fundo, o totem na beira da estrada e, às vezes, a oficina com os pneus;
 * - MERCADO: a caixa grande de pé-direito alto, a frente de vidro com a faixa e os letreiros, a
 *   marquise da entrada, o estacionamento, a doca de carga e o estoque (desde o ajuste do M4A1, 07/10/2026, com os pallets:
 *   Logistica);
 * - HOSPITAL: 3 a 5 andares, janelas em fita, a marquise das ambulâncias, a cruz vermelha na
 *   fachada, o corredor com os quartos e o heliponto na laje;
 * - DELEGACIA: a faixa azul, a estrela, as grades no térreo, as celas, o pátio murado e o mastro;
 * - ESCOLA: as salas em fila com a galeria aberta no fundo, a quadra com as traves e o alambrado
 *   (às vezes coberta), a grade na frente e o mastro;
 * - SHOPPING: o vidro fumê no meio da fachada, os lados revestidos de painel, as lojas por dentro
 *   com as portas de aço, o átrio vazado com o guarda-corpo, a marquise e o estacionamento;
 * - IGREJA: a nave alta de duas águas, as janelas compridas, a rosácea, a torre com o sino e a cruz,
 *   o altar;
 * - BOMBEIROS: as portas largas da garagem, a faixa vermelha com a chama e a torre de treino;
 * - GALPÃO: a chapa ondulada sobre a parede baixa, as treliças de aço, o portão grande, às vezes o
 *   mezanino, e os tambores.
 * Tudo sorteado pela semente do prédio (tamanhos, cores, posições, o que tem e o que não tem):
 * dois estabelecimentos do mesmo tipo não saem iguais. O desenho sai de frente para o norte (a rua);
 * o Arquiteto gira e estraga. ⚑ As medidas e as chances são proposta do agente.
 */
public final class Estabelecimentos {
	static final int A = Predio.ALTURA_DO_ANDAR;
	/** Os rumos (Volume.rumo): o norte é a rua, no desenho. */
	static final int N = 0;
	static final int L = 1;
	static final int S = 2;
	static final int O = 3;

	private Estabelecimentos() {
	}

	static Desenho desenhar(Tipo tipo, int w, int d, int andares, double estado, long semente, SplittableRandom r) {
		return switch (tipo) {
			case LOJA, FARMACIA, CONVENIENCIA -> lojinha(tipo, w, d, andares, estado, r);
			case POSTO -> posto(w, d, estado, semente, r);
			case MERCADO -> mercado(w, d, estado, semente, r);
			case HOSPITAL -> hospital(w, d, andares, estado, r);
			case DELEGACIA -> delegacia(w, d, andares, estado, semente, r);
			case ESCOLA -> escola(w, d, andares, estado, r);
			case SHOPPING -> shopping(w, d, andares, estado, r);
			case IGREJA -> igreja(w, d, estado, r);
			case BOMBEIROS -> bombeiros(w, d, estado, semente, r);
			case GALPAO -> galpao(w, d, estado, r);
			default -> throw new IllegalArgumentException("não é estabelecimento: " + tipo);
		};
	}

	// ------------------------------------------------------------------------ a ficha (para as plantas)
	/**
	 * De que é feito o estabelecimento. Não segue sempre o estilo da vila: o hospital é branco, o
	 * galpão é de concreto, a escola é de tijolo ou reboco; a igreja e a loja de rua seguem a vila.
	 */
	static Estilo estilo(Tipo tipo, Estilo daVila, double sorteio) {
		return switch (tipo) {
			case HOSPITAL -> sorteio < 0.7 ? Estilo.REBOCO : Estilo.CONCRETO;
			case POSTO, MERCADO, SHOPPING, CONVENIENCIA -> sorteio < 0.5 ? Estilo.REBOCO : Estilo.CONCRETO;
			case GALPAO -> Estilo.CONCRETO;
			case DELEGACIA, BOMBEIROS -> sorteio < 0.5 ? Estilo.REBOCO : sorteio < 0.8 ? Estilo.CONCRETO : Estilo.TIJOLO;
			case PRESIDIO -> sorteio < 0.7 ? Estilo.CONCRETO : Estilo.REBOCO;
			// o comércio (16/10/2026): o banco sóbrio (a fachada é de pedra), a oficina de alvenaria simples, a feira no largo de calçada
			case BANCO -> sorteio < 0.55 ? Estilo.CONCRETO : Estilo.REBOCO;
			case OFICINA -> sorteio < 0.6 ? Estilo.CONCRETO : Estilo.REBOCO;
			case FEIRA -> Estilo.CONCRETO;
			case ESCOLA -> sorteio < 0.4 ? Estilo.TIJOLO : sorteio < 0.85 ? Estilo.REBOCO : Estilo.CONCRETO;
			case FARMACIA -> daVila == Estilo.MADEIRA || sorteio < 0.6 ? Estilo.REBOCO : daVila;
			default -> daVila;
		};
	}

	/** Quantos andares (de 4 blocos) tem o estabelecimento. O de 1 andar pode ter o pé-direito mais alto. */
	static int andares(Tipo tipo, double sorteio) {
		return switch (tipo) {
			case HOSPITAL -> 3 + (int) (sorteio * 3);
			case ESCOLA, SHOPPING -> 2 + (int) (sorteio * 2);
			case DELEGACIA -> sorteio < 0.65 ? 2 : 1;
			case BOMBEIROS -> 2;
			case LOJA -> sorteio < 0.55 ? 2 : 1;
			case FARMACIA -> sorteio < 0.35 ? 2 : 1;
			default -> 1;
		};
	}

	/** O lote do estabelecimento solto ou da beira da estrada: {largura na fachada, profundidade}. */
	static int[] lote(Tipo tipo, double a, double b) {
		return switch (tipo) {
			case LOJA, FARMACIA, CONVENIENCIA -> new int[] {10 + (int) (a * 4), 9 + (int) (b * 3)};
			case POSTO -> new int[] {18 + (int) (a * 9), 16 + (int) (b * 5)};
			case MERCADO -> new int[] {22 + (int) (a * 9), 20 + (int) (b * 9)};
			case HOSPITAL -> new int[] {22 + (int) (a * 7), 18 + (int) (b * 9)};
			case DELEGACIA, BOMBEIROS -> new int[] {18 + (int) (a * 7), 16 + (int) (b * 7)};
			case ESCOLA -> new int[] {24 + (int) (a * 7), 24 + (int) (b * 7)};
			case SHOPPING -> new int[] {30 + (int) (a * 11), 32 + (int) (b * 9)};
			case IGREJA -> new int[] {16 + (int) (a * 5), 22 + (int) (b * 6)};
			case GALPAO -> new int[] {18 + (int) (a * 11), 16 + (int) (b * 11)};
			default -> new int[] {12, 12};
		};
	}

	/** O tipo do estabelecimento solto no meio do nada, pelos pesos (proposta do agente). */
	static Tipo solto(double sorteio) {
		Tipo[] tipos = {Tipo.CONVENIENCIA, Tipo.POSTO, Tipo.MERCADO, Tipo.HOSPITAL, Tipo.ESCOLA, Tipo.DELEGACIA, Tipo.SHOPPING, Tipo.IGREJA,
				Tipo.BOMBEIROS, Tipo.GALPAO, Tipo.FARMACIA};
		double[] pesos = {14, 12, 12, 10, 10, 9, 7, 8, 6, 10, 4};
		double total = 0;
		for (double p : pesos) {
			total += p;
		}
		double soma = 0;
		for (int i = 0; i < tipos.length; i++) {
			soma += pesos[i] / total;
			if (sorteio < soma) {
				return tipos[i];
			}
		}
		return tipos[tipos.length - 1];
	}

	// -------------------------------------------------------------------- as lojas de rua (lote de casa)
	/**
	 * A LOJA de rua, a FARMÁCIA e a loja de CONVENIÊNCIA, num lote de casa: o prédio vai até a calçada.
	 * No térreo, uma ou duas frentes de loja (vitrine com a porta, porta de aço fechada ou meio
	 * aberta, ou arrombada); em cima delas, a faixa de painel com o letreiro e, às vezes, o toldo. Com 2
	 * andares, a casa de cima tem janelas e a escada; a farmácia pode ter a cruz verde na fachada.
	 */
	private static Desenho lojinha(Tipo tipo, int w, int d, int andares, double estado, SplittableRandom r) {
		boolean farmacia = tipo == Tipo.FARMACIA;
		boolean conveniencia = tipo == Tipo.CONVENIENCIA;
		int bx0 = w >= 11 && r.nextBoolean() ? 1 : 0;
		int bx1 = w - 1 - (w >= 12 && r.nextBoolean() ? 1 : 0);
		int bz0 = 1;
		int bz1 = d - 1 - (d >= 10 ? r.nextInt(3) : 0);
		if (andares >= 2 && bz1 - bz0 < 7) {
			andares = 1;
		}
		int topo = andares * A;
		Peca cor = farmacia ? (r.nextBoolean() ? Peca.PAINEL_VERDE : Peca.PAINEL_BRANCO) : corDePainel(r);
		Volume v = new Volume(w, topo + (bx1 - bx0) / 2 + 5, d);
		Arquiteto.quintal(v, w, d);
		for (int x = 0; x < w; x++) {
			v.por(x, 0, 0, Peca.CALCADA);
		}
		Arquiteto.corpo(v, bx0, bz0, bx1, bz1, topo, false);
		for (int k = 1; k < andares; k++) {
			Arquiteto.laje(v, bx0, bz0, bx1, bz1, k * A, null);
		}
		Arquiteto.janelas(v, r, bx0, bz0, bx1, bz1, andares, r.nextInt(3), estado);
		if (andares >= 2 && r.nextDouble() < 0.45) {
			Arquiteto.duasAguas(v, bx0, bz0, bx1, bz1, topo, true);
		} else {
			Arquiteto.lajeComMureta(v, bx0, bz0, bx1, bz1, topo, r);
			if (r.nextDouble() < 0.5) {
				v.porSeVazio(bx0 + 1 + r.nextInt(Math.max(1, bx1 - bx0 - 2)), topo + 1, bz1 - 1, Peca.AR_CONDICIONADO);
			}
		}
		// a frente de loja no térreo: uma, ou duas lado a lado (a loja larga vira galeria)
		int meio = (bx0 + bx1) / 2;
		int[][] vaos = tipo == Tipo.LOJA && bx1 - bx0 >= 10 && r.nextBoolean() ? new int[][] {{bx0 + 1, meio - 1}, {meio + 1, bx1 - 1}}
				: new int[][] {{bx0 + 1, bx1 - 1}};
		if (vaos.length == 2) {
			for (int y = 1; y <= 3; y++) {
				v.por(meio, y, bz0, Peca.PILAR);
			}
		}
		for (int[] vao : vaos) {
			double s = r.nextDouble();
			if (tipo != Tipo.LOJA || s < 0.5) {
				int porta = r.nextBoolean() ? (vao[0] + vao[1]) / 2 : r.nextBoolean() ? vao[0] : vao[1] - 1;
				vitrine(v, vao[0], vao[1], bz0, porta, Math.min(vao[1], porta + 1), false, estado, r);
			} else if (s < 0.85) {
				portaDeAco(v, vao[0], vao[1], bz0, 3, true, r);
			} else {
				for (int x = vao[0]; x <= vao[1]; x++) {
					for (int y = 1; y <= 3; y++) {
						v.por(x, y, bz0, Peca.AR);
					}
				}
			}
		}
		// a faixa de painel em cima: com 1 andar, a parede de cima e a mureta; com 2, a linha da laje
		int faixa = andares == 1 ? 2 : 1;
		for (int x = bx0; x <= bx1; x++) {
			for (int y = A; y < A + faixa; y++) {
				v.por(x, y, bz0, cor);
			}
		}
		if (andares >= 2 && !farmacia && r.nextDouble() < 0.25) {
			// a fachada de cima revestida de painel, em volta das janelas
			for (int x = bx0 + 1; x < bx1; x++) {
				for (int y = A + 1; y < topo; y++) {
					if (v.em(x, y, bz0) == Peca.PAREDE) {
						v.por(x, y, bz0, cor);
					}
				}
			}
		}
		if (farmacia || conveniencia || r.nextDouble() < 0.45) {
			v.por(meio, A, bz0, farmacia ? Peca.LETREIRO_FARMACIA : Peca.LETREIRO_LOJA, N);
		}
		if (farmacia) {
			// a cruz para fora, na quina, à vista de quem vem pela rua
			v.por(bx1, 3, bz0 - 1, Peca.LETREIRO_FARMACIA, L);
			if (andares >= 2 && r.nextDouble() < 0.6) {
				int cx = bx1 - 2;
				int cy = A + 2;
				for (int[] c : new int[][] {{0, 0}, {0, 1}, {0, -1}, {1, 0}, {-1, 0}}) {
					v.por(cx + c[0], cy + c[1], bz0, Peca.PAINEL_VERDE);
				}
			}
		} else if (r.nextDouble() < (conveniencia ? 0.35 : 0.6)) {
			Peca toldo = corDeToldo(r);
			for (int[] vao : vaos) {
				for (int x = vao[0]; x <= vao[1]; x++) {
					if (r.nextDouble() < 0.88) {
						v.por(x, 3, bz0 - 1, toldo, N);
					}
				}
			}
		}
		// a escada (2 andares), a porta dos fundos e o estoque
		if (andares >= 2) {
			Arquiteto.escadaria(v, bx0 + 1, bz1 - 2, 0, -1, 1, 0, 1);
		}
		v.por(meio, 1, bz1, Peca.AR);
		v.por(meio, 2, bz1, Peca.AR);
		if (bz1 - bz0 >= 8 && bx1 - bx0 >= 6) {
			int pz = bz1 - 3;
			for (int x = bx0 + (andares >= 2 ? 4 : 1); x < bx1; x++) {
				for (int y = 1; y < A; y++) {
					v.por(x, y, pz, x == bx1 - 2 && y <= 2 ? Peca.AR : Peca.PAREDE);
				}
			}
		}
		return new Desenho(v, false);
	}

	// ----------------------------------------------------------------------------------- o posto
	/**
	 * OS ARRANJOS DO POSTO (a atualização de variação, frente 2P, 17/10/2026; o pedido do dono de 16/10/2026: "nunca ver a mesma situação,
	 * cidade ou estrutura duas vezes andando mais de 10 km"; o estudo da repetição, ER §4 e §8: com os 4 arranjos de antes, o mesmo arranjo
	 * aparecia 2,23 vezes por caminhada de 10 km). Oito arranjos: o CLASSICO (o de antes), a cobertura DE_LADO (funda, da frente para o fundo,
	 * a loja no fundo do outro lado), a LOJA_NA_FRENTE (a loja e a cobertura lado a lado na beira, o pátio no fundo), DUAS_COBERTURAS (duas
	 * pequenas na frente, a loja no fundo), o de CAMINHONEIRO (a cobertura alta das carretas, o pátio pintado, o restaurante comprido no fundo),
	 * o PEQUENO (uma ilha só, a casinha do frentista, o chão de terra), o INTEGRADO (a cobertura colada na frente da loja: um teto só) e o
	 * SOBRADO (a casa do dono em cima da loja, às vezes a oficina do lado). Os novos saem desenhados com a loja à esquerda e, em metade, no
	 * espelho. O lugar, o lote e a frente do posto não mudam (a PlantaDaRodovia e o estabelecimento solto são os de antes): só o desenho.
	 * <p>
	 * O arranjo sai da semente do prédio com o SAL_ARRANJO_DO_POSTO (canal 2040; o plano da variação, §9.4), fora do sorteio do desenho: o
	 * CLASSICO é o desenho de antes, sorteio a sorteio, e na regra de antes (naRegraDeAntes, só as provas das digitais) todo posto é o
	 * CLASSICO: o mundo de antes. O lote menor que 18 × 16 (só nos testes sintéticos) fica no CLASSICO. ⚑ Os arranjos, as medidas e as
	 * chances são proposta do agente.
	 */
	public enum Arranjo { CLASSICO, DE_LADO, LOJA_NA_FRENTE, DUAS_COBERTURAS, CAMINHONEIRO, PEQUENO, INTEGRADO, SOBRADO }

	/** O sal do arranjo do posto (o plano da variação, §9.4: de 2040 a 2059 os canais do arranjo). */
	public static final long SAL_ARRANJO_DO_POSTO = 0x9057_0A22_A410_2040L;
	static final long C_ARRANJO = 2040;
	/** Os canais do arranjo (o teste: nenhum repetido nem de outra tabela). */
	public static final long[][] CANAIS = {{SAL_ARRANJO_DO_POSTO, C_ARRANJO}};
	/** Os pesos dos arranjos, na ordem do enum (o CLASSICO tem 4 caras: a loja de um lado ou do outro, com ou sem a oficina). */
	static final double[] PESOS_DOS_ARRANJOS = {16, 12, 12, 12, 12, 12, 12, 12};
	/** O lote mínimo dos arranjos novos (na fachada × de fundo, no desenho). */
	static final int MENOR_LARGURA = 18;
	static final int MENOR_FUNDO = 16;
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	/** O arranjo do posto (o desenho de frente para o norte: a largura na fachada e o fundo). */
	static Arranjo arranjo(long semente, int w, int d) {
		if (ANTES.get() || w < MENOR_LARGURA || d < MENOR_FUNDO) {
			return Arranjo.CLASSICO;
		}
		double total = 0;
		for (double p : PESOS_DOS_ARRANJOS) {
			total += p;
		}
		double u = dado(semente, C_ARRANJO) * total;
		double soma = 0;
		for (Arranjo a : Arranjo.values()) {
			soma += PESOS_DOS_ARRANJOS[a.ordinal()];
			if (u < soma) {
				return a;
			}
		}
		return Arranjo.SOBRADO;
	}

	/** O arranjo de um posto do mundo (o mesmo do desenho dele: o lote de frente para a rua). Para o medidor de repetição e as câmeras. */
	public static Arranjo arranjoDoPosto(Predio p) {
		boolean troca = p.frente() == Predio.Frente.LESTE || p.frente() == Predio.Frente.OESTE;
		return arranjo(p.semente(), troca ? p.profundidade() : p.largura(), troca ? p.largura() : p.profundidade());
	}

	/**
	 * A REGRA DE ANTES (só as provas das digitais: o plano da variação, §10): a conta roda com todo posto no CLASSICO, o desenho de antes.
	 * Um ThreadLocal: só a linha que pediu a vê. Quem chama esquece os guardados que dependem do desenho do posto (os carros das bombas e as
	 * pilhas de pneus do mod Carros) antes e depois.
	 */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** O dado de 0 a 1 do prédio (a semente dele) e do canal, com o SAL_ARRANJO_DO_POSTO. */
	static double dado(long semente, long canal) {
		long h = Povoados.mistura(semente ^ SAL_ARRANJO_DO_POSTO ^ Povoados.mistura(canal * 0xC2B2AE3D27D4EB4FL));
		return (h >>> 11) * 0x1.0p-53;
	}

	/** O POSTO: o arranjo pela semente; o CLASSICO é o de antes. */
	private static Desenho posto(int w, int d, double estado, long semente, SplittableRandom r) {
		Arranjo a = arranjo(semente, w, d);
		if (a == Arranjo.CLASSICO) {
			return postoClassico(w, d, estado, r);
		}
		Peca cor = corDePainel(r);
		Peca cor2 = r.nextBoolean() ? Peca.PAINEL_BRANCO : outraCor(r, cor);
		Volume v = new Volume(w, 10, d);
		switch (a) {
			case DE_LADO -> postoDeLado(v, w, d, cor, cor2, estado, r);
			case LOJA_NA_FRENTE -> postoComALojaNaFrente(v, w, d, cor, cor2, estado, r);
			case DUAS_COBERTURAS -> postoComDuasCoberturas(v, w, d, cor, cor2, estado, r);
			case CAMINHONEIRO -> postoDeCaminhoneiro(v, w, d, cor, cor2, estado, r);
			case PEQUENO -> postoPequeno(v, w, d, cor, cor2, estado, r);
			case INTEGRADO -> postoIntegrado(v, w, d, cor, cor2, estado, r);
			default -> postoSobrado(v, w, d, cor, cor2, estado, r);
		}
		return new Desenho(r.nextBoolean() ? espelhado(v) : v, true);
	}

	/** A cobertura DE LADO: funda, da frente para o fundo, à direita; a loja no fundo da esquerda; o totem na frente da loja. */
	private static void postoDeLado(Volume v, int w, int d, Peca cor, Peca cor2, double estado, SplittableRandom r) {
		chaoDoPosto(v, w, d, 2, 0.07, r);
		int cw = w < 21 ? 7 : 9 + 2 * r.nextInt(2);
		int cx1 = w - 2;
		int cx0 = cx1 - cw + 1;
		int cz1 = d - 3 - r.nextInt(2);
		cobertura(v, cx0, 2, cx1, cz1, 5, true, 4, cor, cor2, true, r);
		int sw = Math.min(w - cw - 4, 7 + r.nextInt(4));
		int sd = Math.min(7, Math.max(5, d - 10));
		loja(v, 1, d - 1 - sd, sw, d - 2, 1, cor, cor2, estado, r);
		tambores(v, sw + 1, d - 1 - sd, d - 2, 0.35, r);
		totem(v, 1, 5, cor, cor2);
		muroDoFundo(v, w, d, r);
	}

	/** A LOJA NA FRENTE: a loja na beira, à esquerda, e a cobertura do lado; no fundo, o pátio com os tambores e os pneus. */
	private static void postoComALojaNaFrente(Volume v, int w, int d, Peca cor, Peca cor2, double estado, SplittableRandom r) {
		chaoDoPosto(v, w, d, 3, 0.10, r);
		int sw = Math.min(w / 2 - 1, 8 + r.nextInt(3));
		int sz0 = 2;
		int sz1 = sz0 + 5 + r.nextInt(2);
		loja(v, 1, sz0, sw, sz1, 1, cor, cor2, estado, r);
		cobertura(v, sw + 3, 2, w - 2, 2 + 5 + r.nextInt(3), 5, true, 4, cor, cor2, true, r);
		// o pátio do fundo: os tambores encostados no muro e as pilhas de pneus
		for (int x = 1; x < w - 1; x++) {
			if (r.nextDouble() < 0.12) {
				v.porSeVazio(x, 1, d - 2, Peca.TAMBOR);
			}
		}
		for (int k = 0; k < 1 + r.nextInt(2); k++) {
			int x = 2 + r.nextInt(Math.max(1, w - 4));
			int z = sz1 + 2 + r.nextInt(Math.max(1, d - sz1 - 4));
			for (int y = 1; y <= 1 + r.nextInt(2); y++) {
				v.porSeVazio(x, y, z, Peca.PNEUS);
			}
		}
		totem(v, w - 2, 5, cor, cor2);
		muroDoFundo(v, w, d, r);
	}

	/** DUAS COBERTURAS pequenas na frente, com o totem no meio; a loja no fundo da esquerda. */
	private static void postoComDuasCoberturas(Volume v, int w, int d, Peca cor, Peca cor2, double estado, SplittableRandom r) {
		chaoDoPosto(v, w, d, 2, 0.07, r);
		int vao = 2 + r.nextInt(2);
		int cw = Math.min(9, (w - 4 - vao) / 2);
		int a0 = (w - 2 * cw - vao) / 2;
		int b0 = a0 + cw + vao;
		cobertura(v, a0, 2, a0 + cw - 1, 2 + 4 + r.nextInt(3), 5, true, 4, cor, cor2, true, r);
		cobertura(v, b0, 2, b0 + cw - 1, 2 + 4 + r.nextInt(3), 5, true, 4, cor, cor2, true, r);
		int sw = Math.min(w - 4, 7 + r.nextInt(4));
		int sd = Math.min(6, Math.max(5, d - 11));
		loja(v, 1, d - 1 - sd, sw, d - 2, 1, cor, cor2, estado, r);
		tambores(v, sw + 1, d - 1 - sd, d - 2, 0.35, r);
		totem(v, a0 + cw + vao / 2, 5, cor, cor2);
		muroDoFundo(v, w, d, r);
	}

	/**
	 * O de CAMINHONEIRO: a cobertura alta (o teto no 7) à direita, as ilhas largas das carretas; o pátio de asfalto pintado à esquerda; no
	 * fundo, o restaurante comprido e baixo; o totem alto.
	 */
	private static void postoDeCaminhoneiro(Volume v, int w, int d, Peca cor, Peca cor2, double estado, SplittableRandom r) {
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				v.por(x, 0, z, z >= d - 1 || r.nextDouble() < 0.04 ? Peca.CHAO : Peca.ASFALTO);
			}
		}
		int cw = w >= 24 ? 11 : 9;
		int cx1 = w - 2;
		int cx0 = cx1 - cw + 1;
		cobertura(v, cx0, 2, cx1, Math.min(d - 5, 2 + 9 + r.nextInt(3)), 7, true, 5, cor, cor2, true, r);
		// as faixas das vagas das carretas, apagadas aqui e ali
		int sd = 6;
		for (int x = 2; x < cx0 - 2; x += 4) {
			for (int z = 3; z < d - 2 - sd; z++) {
				if (r.nextDouble() < 0.8) {
					v.por(x, 0, z, Peca.VAGA, N);
				}
			}
		}
		int sw = Math.min(cx0 - 2, 10 + r.nextInt(4));
		loja(v, 1, d - 1 - sd, sw, d - 2, 1, cor, cor2, estado, r);
		for (int k = 0; k < 1 + r.nextInt(3); k++) {
			v.porSeVazio(sw + 1, 1, d - 2 - k, Peca.TAMBOR);
		}
		totem(v, 1, 7, cor, cor2);
		muroDoFundo(v, w, d, r);
	}

	/** O PEQUENO: uma ilha só debaixo da cobertura curta, a casinha do frentista, o chão de terra; o totem no poste. */
	private static void postoPequeno(Volume v, int w, int d, Peca cor, Peca cor2, double estado, SplittableRandom r) {
		chaoDoPosto(v, w, d, 3, 0.45, r);
		int cw = 5 + r.nextInt(2);
		int cx1 = w - 3 - r.nextInt(3);
		int cx0 = cx1 - cw + 1;
		cobertura(v, cx0, 2, cx1, 6, 5, true, 4, cor, cor2, true, r);
		int sw = 5 + r.nextInt(2);
		int sx0 = 1 + r.nextInt(2);
		int sz0 = 3;
		loja(v, sx0, sz0, sx0 + sw - 1, sz0 + 3 + r.nextInt(2), 1, cor, cor2, estado, r);
		if (r.nextDouble() < 0.6) {
			v.porSeVazio(sx0 + sw, 1, sz0 + 1, Peca.TAMBOR);
		}
		for (int y = 1; y <= 1 + r.nextInt(2); y++) {
			v.porSeVazio(sx0 + sw + 2, y, sz0 + 6, Peca.PNEUS);
		}
		totem(v, cx1, 5, cor, cor2);
		if (r.nextDouble() < 0.3) {
			muroDoFundo(v, w, d, r);
		}
	}

	/** O INTEGRADO: a loja no fundo da esquerda, e a cobertura colada na frente dela (um teto só da beira até a vitrine). */
	private static void postoIntegrado(Volume v, int w, int d, Peca cor, Peca cor2, double estado, SplittableRandom r) {
		chaoDoPosto(v, w, d, 2, 0.07, r);
		int sw = Math.min(w - 7, 9 + r.nextInt(4));
		int sd = Math.min(7, Math.max(5, d - 11));
		int sz0 = d - 1 - sd;
		loja(v, 1, sz0, sw, d - 2, 1, cor, cor2, estado, r);
		cobertura(v, 1, 2, Math.min(w - 2, sw + 3 + r.nextInt(3)), sz0 - 1, 5, true, 4, cor, cor2, true, r);
		tambores(v, sw + 1, sz0, d - 2, 0.35, r);
		totem(v, w - 2, 5, cor, cor2);
		muroDoFundo(v, w, d, r);
	}

	/** O SOBRADO: a cobertura na frente, a loja de dois andares no fundo da esquerda (a casa do dono em cima) e, às vezes, a oficina. */
	private static void postoSobrado(Volume v, int w, int d, Peca cor, Peca cor2, double estado, SplittableRandom r) {
		chaoDoPosto(v, w, d, 2, 0.07, r);
		int sw = Math.min(w - 9, 8 + r.nextInt(4));
		int sd = Math.min(7, Math.max(6, d - 11));
		int sz0 = d - 1 - sd;
		int cw = Math.min(w - 4, 10 + 2 * r.nextInt(2));
		int cx0 = (w - cw) / 2;
		cobertura(v, cx0, 2, cx0 + cw - 1, Math.max(6, Math.min(9, sz0 - 3)), 5, true, 4, cor, cor2, true, r);
		loja(v, 1, sz0, sw, d - 2, 2, cor, cor2, estado, r);
		int livre = w - sw - 3;
		if (livre >= 6 && r.nextDouble() < 0.5) {
			oficina(v, w - 1 - Math.min(8, livre), sz0, w - 2, d - 2, sd, r);
		} else {
			tambores(v, sw + 1, sz0, d - 2, 0.35, r);
		}
		totem(v, w - 2, 5, cor, cor2);
		muroDoFundo(v, w, d, r);
	}

	/** O chão do posto: o asfalto, com o chão de terra nas 'fundo' últimas fileiras e, aqui e ali, na chance 'terra'. */
	private static void chaoDoPosto(Volume v, int w, int d, int fundo, double terra, SplittableRandom r) {
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				v.por(x, 0, z, z >= d - fundo || r.nextDouble() < terra ? Peca.CHAO : Peca.ASFALTO);
			}
		}
	}

	/**
	 * A COBERTURA de (cx0, cz0) a (cx1, cz1): o concreto no chão; as ilhas (emZ: da frente para o fundo; senão, ao longo da rua) a cada
	 * 'passo', centradas; o pilar no meio de cada ilha (dois na ilha comprida); as bombas nas pontas (algumas levaram; com 'garante', a
	 * primeira fica); a laje no alto 'alto' com a faixa da bandeira e o letreiro na frente (às vezes também atrás).
	 */
	private static void cobertura(Volume v, int cx0, int cz0, int cx1, int cz1, int alto, boolean emZ, int passo, Peca cor, Peca cor2,
			boolean garante, SplittableRandom r) {
		for (int x = cx0; x <= cx1; x++) {
			for (int z = cz0; z <= cz1; z++) {
				v.por(x, 0, z, Peca.CONCRETO);
			}
		}
		int a0 = emZ ? cx0 : cz0;
		int a1 = emZ ? cx1 : cz1;
		int b0 = emZ ? cz0 : cx0;
		int b1 = emZ ? cz1 : cx1;
		int ultima = a0 + 2;
		while (ultima + passo <= a1 - 2) {
			ultima += passo;
		}
		int desvio = Math.max(0, (a1 - 2 - ultima) / 2);
		boolean primeira = true;
		for (int a = a0 + 2 + desvio; a <= a1 - 2; a += passo) {
			int[] pilares = b1 - b0 >= 10 ? new int[] {b0 + 3, b1 - 3} : new int[] {(b0 + b1) / 2};
			for (int b = b0 + 1; b <= b1 - 1; b++) {
				v.por(emZ ? a : b, 1, emZ ? b : a, Peca.CONCRETO);
			}
			for (int b : pilares) {
				for (int y = 2; y < alto; y++) {
					v.por(emZ ? a : b, y, emZ ? b : a, Peca.PILAR);
				}
			}
			for (int b : new int[] {b0 + 1, b1 - 1}) {
				boolean pilar = false;
				for (int pb : pilares) {
					pilar |= pb == b;
				}
				if (!pilar && (primeira && garante || r.nextDouble() < 0.85)) {
					int rumo = emZ ? (r.nextBoolean() ? L : O) : (r.nextBoolean() ? N : S);
					v.por(emZ ? a : b, 2, emZ ? b : a, Peca.BOMBA_BAIXO, rumo);
					v.por(emZ ? a : b, 3, emZ ? b : a, Peca.BOMBA_CIMA, rumo);
					primeira = false;
				}
			}
		}
		for (int x = cx0; x <= cx1; x++) {
			for (int z = cz0; z <= cz1; z++) {
				boolean borda = x == cx0 || x == cx1 || z == cz0 || z == cz1;
				v.por(x, alto, z, borda ? cor : Peca.LAJE);
				if (borda) {
					v.por(x, alto + 1, z, cor2);
				}
			}
		}
		v.por((cx0 + cx1) / 2, alto + 1, cz0, Peca.LETREIRO_POSTO, N);
		if (r.nextBoolean()) {
			v.por((cx0 + cx1) / 2, alto + 1, cz1, Peca.LETREIRO_POSTO, S);
		}
	}

	/**
	 * A LOJA de conveniência de (sx0, sz0) a (sx1, sz1), de frente para a rua (a vitrine em sz0), com 1 ou 2 andares (o de cima, a casa
	 * do dono: as janelas e a escada), a faixa da bandeira e o letreiro em cima da porta, a porta do lado e o ar-condicionado na laje.
	 */
	private static void loja(Volume v, int sx0, int sz0, int sx1, int sz1, int andares, Peca cor, Peca cor2, double estado, SplittableRandom r) {
		int topo = andares * A;
		Arquiteto.corpo(v, sx0, sz0, sx1, sz1, topo, false);
		if (andares >= 2) {
			Arquiteto.laje(v, sx0, sz0, sx1, sz1, A, null);
			Arquiteto.janelas(v, r, sx0, sz0, sx1, sz1, andares, r.nextInt(3), estado);
		}
		Arquiteto.lajeComMureta(v, sx0, sz0, sx1, sz1, topo, r);
		int porta = (sx0 + sx1) / 2;
		vitrine(v, sx0 + 1, sx1 - 1, sz0, porta, porta + 1, false, estado, r);
		for (int x = sx0; x <= sx1; x++) {
			v.por(x, A, sz0, cor);
			if (andares == 1) {
				v.por(x, A + 1, sz0, cor2);
			}
		}
		v.por(porta, A, sz0, Peca.LETREIRO_LOJA, N);
		v.por(sx1, 1, sz1 - 1, Peca.AR);
		v.por(sx1, 2, sz1 - 1, Peca.AR);
		if (andares >= 2) {
			// ao longo do fundo (a loja do posto é rasa para a escada de frente para o fundo), encostada na parede cheia (sem a janela atrás dos
			// degraus: o degrau só se apoia na parede)
			Arquiteto.escadaria(v, sx0 + 1, sz1 - 1, 1, 0, 0, -1, 1);
			for (int x = sx0 + 1; x <= sx0 + A; x++) {
				for (int y = 1; y < A; y++) {
					v.por(x, y, sz1, Peca.PAREDE);
				}
			}
		}
		if (r.nextDouble() < 0.6 && sx1 - sx0 >= 3) {
			v.porSeVazio(sx0 + 1 + r.nextInt(Math.max(1, sx1 - sx0 - 2)), topo + 1, sz1 - 1, Peca.AR_CONDICIONADO);
		}
	}

	/** A OFICINA aberta de (ox0, oz0) a (ox1, oz1): o concreto, as paredes dos lados e do fundo, a chapa no teto, às vezes o portão, os pneus. */
	private static void oficina(Volume v, int ox0, int oz0, int ox1, int oz1, int fundo, SplittableRandom r) {
		for (int x = ox0; x <= ox1; x++) {
			for (int z = oz0; z <= oz1; z++) {
				v.por(x, 0, z, Peca.CONCRETO);
				if (x == ox0 || x == ox1 || z == oz1) {
					for (int y = 1; y <= 3; y++) {
						v.por(x, y, z, Peca.PAREDE);
					}
				}
				v.por(x, 4, z, Peca.CHAPA);
			}
		}
		if (r.nextBoolean()) {
			for (int x = ox0 + 1; x < ox1; x++) {
				v.por(x, 3, oz0, Peca.PORTAO, L);
			}
		}
		int ow = ox1 - ox0 + 1;
		for (int k = 0; k < 1 + r.nextInt(3); k++) {
			int x = ox0 + 1 + r.nextInt(Math.max(1, ow - 2));
			int z = oz0 + 1 + r.nextInt(Math.max(1, fundo - 2));
			for (int y = 1; y <= 1 + r.nextInt(2); y++) {
				v.porSeVazio(x, y, z, Peca.PNEUS);
			}
		}
	}

	/** O TOTEM na beira da estrada, em tx: o pilar até 'alto' − 1, a placa nas cores da bandeira e o letreiro (o de antes, com o alto 5). */
	private static void totem(Volume v, int tx, int alto, Peca cor, Peca cor2) {
		for (int y = 1; y < alto; y++) {
			v.por(tx, y, 0, Peca.PILAR);
		}
		for (int z = 0; z <= 1; z++) {
			v.por(tx, alto, z, cor);
			v.por(tx, alto + 1, z, cor);
			v.por(tx, alto + 2, z, cor2);
		}
		v.por(tx, alto + 1, 0, Peca.LETREIRO_POSTO, L);
	}

	/** Os tambores na coluna x, de z0 a z1, na chance dada. */
	private static void tambores(Volume v, int x, int z0, int z1, double chance, SplittableRandom r) {
		for (int z = z0; z <= z1; z++) {
			if (r.nextDouble() < chance) {
				v.porSeVazio(x, 1, z, Peca.TAMBOR);
			}
		}
	}

	/** O muro baixo do fundo, com falhas. */
	private static void muroDoFundo(Volume v, int w, int d, SplittableRandom r) {
		for (int x = 0; x < w; x++) {
			if (r.nextDouble() < 0.6) {
				v.porSeVazio(x, 1, d - 1, Peca.BASE);
			}
		}
	}

	/** O desenho no espelho (a esquerda vira a direita): o leste e o oeste trocam nos rumos, nas escadas e nas telhas. */
	static Volume espelhado(Volume v) {
		Volume e = new Volume(v.largura, v.altura, v.profundidade);
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					Peca p = switch (v.em(x, y, z)) {
						case ESCADA_L -> Peca.ESCADA_O;
						case ESCADA_O -> Peca.ESCADA_L;
						case TELHA_L -> Peca.TELHA_O;
						case TELHA_O -> Peca.TELHA_L;
						default -> v.em(x, y, z);
					};
					int rumo = v.rumo(x, y, z);
					e.por(v.largura - 1 - x, y, z, p, rumo == L ? O : rumo == O ? L : rumo);
				}
			}
		}
		return e;
	}

	/**
	 * O POSTO CLÁSSICO (o de antes da atualização de variação, sorteio a sorteio): na frente, o pátio de asfalto e a cobertura (a laje fina
	 * sobre os pilares, com a faixa funda nas duas cores da bandeira e o letreiro); debaixo dela, as ilhas de concreto, cada uma com o
	 * pilar e as bombas nas pontas (algumas levaram). No fundo, a loja de conveniência e, às vezes, a
	 * oficina aberta com os pneus. Na beira da estrada, o totem com o letreiro.
	 */
	private static Desenho postoClassico(int w, int d, double estado, SplittableRandom r) {
		Peca cor = corDePainel(r);
		Peca cor2 = r.nextBoolean() ? Peca.PAINEL_BRANCO : outraCor(r, cor);
		Volume v = new Volume(w, 10, d);
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				v.por(x, 0, z, z >= d - 2 || r.nextDouble() < 0.07 ? Peca.CHAO : Peca.ASFALTO);
			}
		}
		// a loja no fundo, num dos lados
		int sw = Math.min(w - 2, 8 + r.nextInt(5));
		int sd = Math.min(7, Math.max(5, d - 12));
		boolean esquerda = r.nextBoolean();
		int sx0 = esquerda ? 1 : w - 1 - sw;
		int sx1 = sx0 + sw - 1;
		int sz1 = d - 2;
		int sz0 = sz1 - sd + 1;
		// a cobertura, entre a estrada e a loja
		int cd = Math.max(5, Math.min(8, sz0 - 4));
		int cw = Math.min(w - 4, 10 + 2 * r.nextInt(3));
		int cx0 = (w - cw) / 2;
		int cx1 = cx0 + cw - 1;
		int cz0 = 2;
		int cz1 = cz0 + cd - 1;
		for (int x = cx0; x <= cx1; x++) {
			for (int z = cz0; z <= cz1; z++) {
				v.por(x, 0, z, Peca.CONCRETO);
			}
		}
		int zm = (cz0 + cz1) / 2;
		for (int x = cx0 + 2; x <= cx1 - 2; x += 4) {
			for (int z = cz0 + 1; z <= cz1 - 1; z++) {
				v.por(x, 1, z, Peca.CONCRETO);
			}
			for (int y = 2; y <= 4; y++) {
				v.por(x, y, zm, Peca.PILAR);
			}
			for (int z : new int[] {cz0 + 1, cz1 - 1}) {
				if (z != zm && r.nextDouble() < 0.85) {
					int rumo = r.nextBoolean() ? L : O;
					v.por(x, 2, z, Peca.BOMBA_BAIXO, rumo);
					v.por(x, 3, z, Peca.BOMBA_CIMA, rumo);
				}
			}
		}
		for (int x = cx0; x <= cx1; x++) {
			for (int z = cz0; z <= cz1; z++) {
				boolean borda = x == cx0 || x == cx1 || z == cz0 || z == cz1;
				v.por(x, 5, z, borda ? cor : Peca.LAJE);
				if (borda) {
					v.por(x, 6, z, cor2);
				}
			}
		}
		v.por((cx0 + cx1) / 2, 6, cz0, Peca.LETREIRO_POSTO, N);
		if (r.nextBoolean()) {
			v.por((cx0 + cx1) / 2, 6, cz1, Peca.LETREIRO_POSTO, S);
		}
		// a loja de conveniência, de vidro na frente, com a faixa da bandeira
		Arquiteto.corpo(v, sx0, sz0, sx1, sz1, A, false);
		Arquiteto.lajeComMureta(v, sx0, sz0, sx1, sz1, A, r);
		int porta = (sx0 + sx1) / 2;
		vitrine(v, sx0 + 1, sx1 - 1, sz0, porta, porta + 1, false, estado, r);
		for (int x = sx0; x <= sx1; x++) {
			v.por(x, A, sz0, cor);
			v.por(x, A + 1, sz0, cor2);
		}
		v.por(porta, A, sz0, Peca.LETREIRO_LOJA, N);
		int lateral = esquerda ? sx1 : sx0;
		v.por(lateral, 1, sz1 - 1, Peca.AR);
		v.por(lateral, 2, sz1 - 1, Peca.AR);
		if (r.nextDouble() < 0.6) {
			v.porSeVazio(sx0 + 1 + r.nextInt(Math.max(1, sw - 2)), A + 1, sz1 - 1, Peca.AR_CONDICIONADO);
		}
		// os tambores do lado da loja
		int xt = esquerda ? sx1 + 1 : sx0 - 1;
		for (int z = sz0; z <= sz1; z++) {
			if (r.nextDouble() < 0.35) {
				v.porSeVazio(xt, 1, z, Peca.TAMBOR);
			}
		}
		// a oficina aberta, do outro lado
		int livre = w - sw - 3;
		if (livre >= 6 && r.nextDouble() < 0.65) {
			int ow = Math.min(8, livre);
			int ox0 = esquerda ? w - 1 - ow : 1;
			int ox1 = ox0 + ow - 1;
			for (int x = ox0; x <= ox1; x++) {
				for (int z = sz0; z <= sz1; z++) {
					v.por(x, 0, z, Peca.CONCRETO);
					if (x == ox0 || x == ox1 || z == sz1) {
						for (int y = 1; y <= 3; y++) {
							v.por(x, y, z, Peca.PAREDE);
						}
					}
					v.por(x, 4, z, Peca.CHAPA);
				}
			}
			if (r.nextBoolean()) {
				for (int x = ox0 + 1; x < ox1; x++) {
					v.por(x, 3, sz0, Peca.PORTAO, L);
				}
			}
			for (int k = 0; k < 1 + r.nextInt(3); k++) {
				int x = ox0 + 1 + r.nextInt(Math.max(1, ow - 2));
				int z = sz0 + 1 + r.nextInt(Math.max(1, sd - 2));
				for (int y = 1; y <= 1 + r.nextInt(2); y++) {
					v.porSeVazio(x, y, z, Peca.PNEUS);
				}
			}
		}
		// o totem na beira da estrada, do lado oposto ao da loja
		int tx = esquerda ? w - 2 : 1;
		for (int y = 1; y <= 4; y++) {
			v.por(tx, y, 0, Peca.PILAR);
		}
		for (int z = 0; z <= 1; z++) {
			v.por(tx, 5, z, cor);
			v.por(tx, 6, z, cor);
			v.por(tx, 7, z, cor2);
		}
		v.por(tx, 6, 0, Peca.LETREIRO_POSTO, L);
		// o muro baixo do fundo, com falhas
		for (int x = 0; x < w; x++) {
			if (r.nextDouble() < 0.6) {
				v.porSeVazio(x, 1, d - 1, Peca.BASE);
			}
		}
		return new Desenho(v, true);
	}

	// ---------------------------------------------------------------------------------- o mercado
	/**
	 * O MERCADO: a caixa grande de 5 ou 6 de pé-direito, com colunas por dentro a cada 6. A frente de
	 * vidro entre pilares, a entrada larga, a faixa da bandeira até a mureta com os letreiros e, se há
	 * estacionamento na frente, a marquise. Num lado, a doca de carga com a porta de aço; no fundo, o
	 * estoque; no telhado, os aparelhos de ar.
	 */
	private static Desenho mercado(int w, int d, double estado, long semente, SplittableRandom r) {
		Peca cor = corDePainel(r);
		int pk = d >= 24 ? 7 + r.nextInt(3) : d >= 19 ? 5 : 0;
		int bx0 = 1;
		int bx1 = w - 2;
		int bz0 = pk + 1;
		int bz1 = d - 2;
		int topo = 5 + r.nextInt(2);
		Volume v = new Volume(w, topo + 4, d);
		Arquiteto.quintal(v, w, d);
		Arquiteto.corpo(v, bx0, bz0, bx1, bz1, topo, r.nextBoolean());
		Arquiteto.lajeComMureta(v, bx0, bz0, bx1, bz1, topo, r);
		for (int x = bx0 + 6; x < bx1 - 2; x += 6) {
			for (int z = bz0 + 6; z < bz1 - 2; z += 6) {
				for (int y = 1; y < topo; y++) {
					v.por(x, y, z, Peca.PILAR);
				}
			}
		}
		// a frente de vidro, a entrada e a faixa
		int ent0 = r.nextBoolean() ? (bx0 + bx1) / 2 - 1 : bx0 + 3 + r.nextInt(Math.max(1, bx1 - bx0 - 8));
		int ent1 = ent0 + 2;
		boolean fume = r.nextDouble() < 0.3;
		for (int x = bx0 + 1; x < bx1; x++) {
			boolean pilar = (x - bx0) % 5 == 0 && (x < ent0 - 1 || x > ent1 + 1);
			for (int y = 1; y <= 3; y++) {
				if (pilar) {
					v.por(x, y, bz0, Peca.PILAR);
				} else if (x >= ent0 && x <= ent1 && y <= 2) {
					v.por(x, y, bz0, Peca.AR);
				} else {
					vidraca(v, x, y, bz0, true, fume, estado, r);
				}
			}
		}
		boolean listra = cor != Peca.PAINEL_BRANCO && r.nextBoolean();
		for (int x = bx0; x <= bx1; x++) {
			for (int y = 4; y <= topo + 1; y++) {
				v.por(x, y, bz0, listra && y == topo + 1 ? Peca.PAINEL_BRANCO : cor);
			}
		}
		int ly = 5;
		v.por((bx0 + bx1) / 2, ly, bz0, Peca.LETREIRO_MERCADO, N);
		if (bx1 - bx0 >= 20) {
			v.por(bx0 + 4, ly, bz0, Peca.LETREIRO_MERCADO, N);
			v.por(bx1 - 4, ly, bz0, Peca.LETREIRO_MERCADO, N);
		}
		if (pk >= 3) {
			// a marquise da entrada
			for (int x = ent0 - 1; x <= ent1 + 1; x++) {
				for (int z = bz0 - 2; z < bz0; z++) {
					v.por(x, 4, z, z == bz0 - 2 ? cor : Peca.LAJE);
					v.por(x, 0, z, Peca.CONCRETO);
				}
			}
			for (int y = 1; y <= 3; y++) {
				v.por(ent0 - 1, y, bz0 - 2, Peca.PILAR);
				v.por(ent1 + 1, y, bz0 - 2, Peca.PILAR);
			}
		}
		// a doca de carga, no estoque do fundo, com o pátio de concreto do lado de fora
		int doca = r.nextBoolean() ? bx1 : bx0;
		int fora = doca == bx1 ? doca + 1 : doca - 1;
		portaDeAco(v, bz1 - 3, bz1 - 1, doca, 3, false, r);
		for (int z = bz1 - 4; z <= bz1; z++) {
			v.por(fora, 0, z, Peca.CONCRETO);
		}
		for (int z = bz0 + 2; z < bz1 - 4; z += 3) {
			vidraca(v, bx0, topo - 1, z, false, false, estado, r);
			vidraca(v, bx1, topo - 1, z, false, false, estado, r);
		}
		if (bz1 - bz0 >= 12) {
			int pz = bz1 - 4;
			int meio = (bx0 + bx1) / 2;
			for (int x = bx0 + 1; x < bx1; x++) {
				if (v.em(x, 1, pz) == Peca.PILAR) {
					continue;
				}
				for (int y = 1; y < topo; y++) {
					v.por(x, y, pz, Math.abs(x - meio) <= 1 && y <= 2 ? Peca.AR : Peca.PAREDE);
				}
			}
		}
		for (int k = 0; k < 3 + r.nextInt(4); k++) {
			v.porSeVazio(bx0 + 2 + r.nextInt(Math.max(1, bx1 - bx0 - 3)), topo + 1, bz0 + 2 + r.nextInt(Math.max(1, bz1 - bz0 - 3)),
					Peca.AR_CONDICIONADO);
		}
		if (pk >= 5) {
			estacionamento(v, 0, 0, w - 1, pk - 1, ent0 - 2, ent1 + 2, r);
		}
		// os pallets (o ajuste do M4A1, 07/10/2026): no estoque, no pátio da porta de carga e no canto do estacionamento (o
		// sorteio próprio, pela semente do prédio: a sequência do desenho não muda)
		Logistica.noMercado(v, w, d, bx0, bx1, bz0, bz1, bz1 - bz0 >= 12 ? bz1 - 4 : -1, doca, fora, pk, semente);
		return new Desenho(v, true);
	}

	// --------------------------------------------------------------------------------- o hospital
	/**
	 * O HOSPITAL: a estrutura de concreto com as faixas e as janelas em fita (vidro sujo ou fumê); na
	 * frente, a marquise das ambulâncias com o letreiro, e a cruz vermelha grande num quadrado branco na
	 * fachada. Por dentro, em cada andar, o corredor de ponta a ponta com os quartos dos dois lados; a
	 * escada sobe até a laje, onde ficam o heliponto, a caixa d'água e o ar-condicionado.
	 */
	private static Desenho hospital(int w, int d, int andares, double estado, SplittableRandom r) {
		int bx0 = 1;
		int bx1 = w - 2;
		int bz0 = d >= 18 ? 4 : 2;
		int bz1 = d - 2;
		int vao = 4;
		int topo = andares * A;
		boolean fume = r.nextDouble() < 0.5;
		Volume v = new Volume(w, topo + 6, d);
		Arquiteto.quintal(v, w, d);
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < bz0; z++) {
				v.por(x, 0, z, Peca.CONCRETO);
			}
		}
		Arquiteto.corpo(v, bx0, bz0, bx1, bz1, topo, false);
		estrutura(v, bx0, bz0, bx1, bz1, topo, vao);
		for (int k = 1; k <= andares; k++) {
			Arquiteto.laje(v, bx0, bz0, bx1, bz1, k * A, new int[] {vao});
		}
		janelasEmFita(v, r, bx0, bz0, bx1, bz1, andares, vao, fume, estado);
		int meio = (bx0 + bx1) / 2;
		for (int x = bx0 + 1; x < bx1; x++) {
			if (Arquiteto.linha(x, bx0, bx1, vao) && Math.abs(x - meio) > 2) {
				continue;
			}
			for (int y = 1; y <= 3; y++) {
				if (Math.abs(x - meio) <= 1 && y <= 2) {
					v.por(x, y, bz0, Peca.AR);
				} else {
					vidraca(v, x, y, bz0, true, fume, estado, r);
				}
			}
		}
		// a marquise das ambulâncias, com o letreiro
		if (bz0 >= 3) {
			for (int x = meio - 3; x <= meio + 3; x++) {
				for (int z = 0; z < bz0; z++) {
					v.por(x, 4, z, z == 0 ? Peca.PAINEL_VERMELHO : Peca.LAJE);
				}
			}
			v.por(meio, 4, 0, Peca.LETREIRO_HOSPITAL, N);
			for (int y = 1; y <= 3; y++) {
				v.por(meio - 3, y, 0, Peca.PILAR);
				v.por(meio + 3, y, 0, Peca.PILAR);
			}
		} else {
			v.por(meio, A, bz0, Peca.LETREIRO_HOSPITAL, N);
		}
		// a cruz vermelha num quadrado branco, no alto da fachada
		int cy = topo - 3;
		int cx = r.nextBoolean() ? meio : r.nextBoolean() ? bx0 + 3 : bx1 - 3;
		for (int dx = -2; dx <= 2; dx++) {
			for (int dy = -2; dy <= 2; dy++) {
				boolean cruz = dx == 0 && Math.abs(dy) <= 1 || dy == 0 && Math.abs(dx) <= 1;
				v.por(cx + dx, cy + dy, bz0, cruz ? Peca.PAINEL_VERMELHO : Peca.PAINEL_BRANCO);
			}
		}
		// o corredor e os quartos, em cada andar (no térreo da frente, o saguão)
		int zc = (bz0 + bz1) / 2;
		for (int k = 0; k < andares; k++) {
			int y0 = k * A + 1;
			for (int x = bx0 + 4; x < bx1; x++) {
				boolean saguao = k == 0 && Math.abs(x - meio) <= 3;
				for (int y = y0; y < y0 + 3; y++) {
					boolean porta = (x - bx0) % 4 == 2 && y < y0 + 2;
					v.por(x, y, zc - 1, porta || saguao ? Peca.AR : Peca.PAREDE);
					v.por(x, y, zc + 2, porta ? Peca.AR : Peca.PAREDE);
				}
			}
			for (int x = bx0 + 8; x < bx1 - 1; x += 4) {
				if (k == 0 && Math.abs(x - meio) <= 3) {
					continue;
				}
				for (int y = y0; y < y0 + 3; y++) {
					for (int z = bz0 + 1; z < zc - 1; z++) {
						v.por(x, y, z, Peca.PAREDE);
					}
					for (int z = zc + 3; z < bz1; z++) {
						v.por(x, y, z, Peca.PAREDE);
					}
				}
			}
		}
		// a laje: a mureta, a escada até ela e a casinha; o heliponto pintado; a caixa d'água e o ar
		Arquiteto.lajeComMureta(v, bx0, bz0, bx1, bz1, topo, r);
		int[] escada = {bx0 + 1, bz1 - 2, 0, -1, 1, 0};
		Arquiteto.escadaria(v, escada[0], escada[1], escada[2], escada[3], escada[4], escada[5], andares);
		int[] casinha = Arquiteto.casinha(v, escada, andares, topo);
		int hx = bx1 - 4;
		int hz = zc;
		boolean heliponto = andares >= 3 && bx1 - bx0 >= 16 && bz1 - bz0 >= 9;
		if (heliponto) {
			for (int dx = -3; dx <= 3; dx++) {
				for (int dz = -3; dz <= 3; dz++) {
					int x = hx + dx;
					int z = hz + dz;
					if (x <= bx0 || x >= bx1 || z <= bz0 || z >= bz1 || !v.em(x, topo, z).solida()) {
						continue;
					}
					boolean borda = Math.max(Math.abs(dx), Math.abs(dz)) == 3;
					boolean h = Math.abs(dx) == 2 && Math.abs(dz) <= 2 || dz == 0 && Math.abs(dx) <= 1;
					if (borda) {
						v.por(x, topo, z, Peca.PAINEL_AMARELO);
					} else if (h) {
						v.por(x, topo, z, Peca.PAINEL_BRANCO);
					}
				}
			}
		}
		Arquiteto.caixaDagua(v, bx0 + 6, bz0 + 1, topo, casinha);
		for (int k = 0; k < 2 + r.nextInt(4); k++) {
			int x = bx0 + 2 + r.nextInt(Math.max(1, bx1 - bx0 - 3));
			int z = bz0 + 1 + r.nextInt(Math.max(1, bz1 - bz0 - 2));
			if (!Arquiteto.dentroDe(casinha, x, z) && !(heliponto && Math.abs(x - hx) <= 3 && Math.abs(z - hz) <= 3)) {
				v.porSeVazio(x, topo + 1, z, Peca.AR_CONDICIONADO);
			}
		}
		return new Desenho(v, true);
	}

	// -------------------------------------------------------------------------------- a delegacia
	/**
	 * A DELEGACIA: o prédio de 1 ou 2 andares na frente do lote, com a faixa azul e a mureta branca, a
	 * porta com a marquise e a estrela; no térreo, as janelas pequenas com grade e, no fundo, as celas.
	 * Na frente, o mastro com a bandeira; o resto do lote é o pátio, murado com alambrado em cima e o
	 * portão de aço.
	 */
	private static Desenho delegacia(int w, int d, int andares, double estado, long semente, SplittableRandom r) {
		int bw = Math.min(w - 2, 12 + r.nextInt(6));
		int bd = Math.min(d - 4, 9 + r.nextInt(3));
		boolean centro = r.nextBoolean();
		int bx0 = centro ? (w - bw) / 2 : 1;
		int bx1 = bx0 + bw - 1;
		int bz0 = 2;
		int bz1 = bz0 + bd - 1;
		if (andares >= 2 && bd < 8) {
			andares = 1;
		}
		int topo = andares * A;
		Volume v = new Volume(w, Math.max(topo + 6, 11), d);
		Arquiteto.quintal(v, w, d);
		for (int x = bx0; x <= bx1; x++) {
			for (int z = 0; z < bz0; z++) {
				v.por(x, 0, z, Peca.CONCRETO);
			}
		}
		Arquiteto.corpo(v, bx0, bz0, bx1, bz1, topo, true);
		for (int k = 1; k < andares; k++) {
			Arquiteto.laje(v, bx0, bz0, bx1, bz1, k * A, null);
		}
		Arquiteto.lajeComMureta(v, bx0, bz0, bx1, bz1, topo, r);
		for (int k = 0; k < andares; k++) {
			for (int lado = 0; lado < 4; lado++) {
				boolean emX = lado < 2;
				int comprimento = emX ? bx1 - bx0 : bz1 - bz0;
				for (int u = 2; u < comprimento - 1; u += 3) {
					int x = emX ? bx0 + u : lado == 2 ? bx0 : bx1;
					int z = emX ? lado == 0 ? bz0 : bz1 : bz0 + u;
					Peca vidro = Arquiteto.vidro(r, emX, estado);
					for (int y = k * A + 2; y <= k * A + 3; y++) {
						v.por(x, y, z, k == 0 ? emX ? Peca.GRADE_X : Peca.GRADE_Z : vidro);
					}
				}
			}
		}
		for (int x = bx0; x <= bx1; x++) {
			v.por(x, A, bz0, Peca.PAINEL_AZUL);
			v.por(x, topo + 1, bz0, Peca.PAINEL_BRANCO);
		}
		int meio = (bx0 + bx1) / 2;
		Arquiteto.porta(v, meio, bz0, true);
		// a marca da porta (a 3R, 31/10/2026: o X da fita zebrada da porta lacrada; nenhuma célula muda)
		v.marcar(meio, 1, bz0, N, Volume.PORTA, 0);
		for (int x = meio - 1; x <= meio + 2; x++) {
			v.por(x, 3, bz0 - 1, Peca.LAJE);
		}
		v.por(meio, A, bz0, Peca.LETREIRO_DELEGACIA, N);
		int mx = meio + 4 <= bx1 - 1 ? meio + 4 : bx0 + 1;
		mastro(v, mx, 0, 8, L, r);
		if (bd >= 9) {
			// as celas no fundo do térreo: paredes entre elas e as grades na frente (uma arrombada)
			int cz = bz1 - 3;
			int cx0 = bx0 + 5;
			for (int x = cx0; x < bx1; x++) {
				for (int y = 1; y <= 3; y++) {
					if ((x - cx0) % 4 == 0) {
						for (int z = cz; z < bz1; z++) {
							v.por(x, y, z, Peca.PAREDE);
						}
					} else {
						v.por(x, y, cz, y == 3 || r.nextDouble() < 0.9 ? Peca.GRADE_X : Peca.AR);
					}
				}
			}
		}
		if (andares >= 2) {
			Arquiteto.escadaria(v, bx0 + 1, bz0 + 1, 0, 1, 1, 0, 1);
		}
		// o pátio murado: muro com alambrado em cima nos lados e no fundo; o portão de aço na frente
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				boolean dentroDoPredio = x >= bx0 - 1 && x <= bx1 + 1 && z <= bz1;
				boolean borda = x == 0 || x == w - 1 || z == d - 1 || z == 0;
				if (!borda || dentroDoPredio || v.em(x, 1, z).solida()) {
					continue;
				}
				if (z == 0) {
					for (int y = 1; y <= 3; y++) {
						v.por(x, y, z, Peca.PORTAO, L);
					}
					continue;
				}
				boolean emX = z == d - 1;
				v.por(x, 1, z, Peca.BASE);
				v.por(x, 2, z, Peca.BASE);
				if (r.nextDouble() < 0.85) {
					v.por(x, 3, z, Peca.ALAMBRADO, emX ? L : N);
				}
			}
		}
		espalhar(v, Peca.TAMBOR, 2 + r.nextInt(4), 1, bz1 + 2, w - 2, d - 2, 1, r);
		espalhar(v, Peca.PNEUS, 1 + r.nextInt(3), 1, bz1 + 2, w - 2, d - 2, 2, r);
		// a 2R (30/10/2026): as paredes de dentro do andar de cima (a base 11 ◆), no fim, sem sortear com o r do desenho
		QuartelEDelegacia.naDelegacia(v, semente, bx0, bz0, bx1, bz1, andares);
		return new Desenho(v, true);
	}

	// ----------------------------------------------------------------------------------- a escola
	/**
	 * A ESCOLA: o bloco das salas na frente, com as janelas grandes, a faixa colorida em cada andar, a
	 * entrada com a marquise e o letreiro. No fundo do bloco, o corredor aberto em galeria (pilares e,
	 * em cima, o guarda-corpo); a escada sobe até a laje. Atrás, a quadra com as faixas, as traves e o
	 * alambrado, às vezes coberta. Na frente, a grade com o portão e o mastro.
	 */
	private static Desenho escola(int w, int d, int andares, double estado, SplittableRandom r) {
		Peca cor = r.nextDouble() < 0.4 ? Peca.PAINEL_AMARELO : corDePainel(r);
		int bx0 = 1;
		int bx1 = w - 2;
		int bz0 = 2;
		// ⛑ 06/10/2026 — no quarteirão de 21 de fundo (rodada m3c2), as salas de 4 não deixavam lugar para a
		// quadra: no lote raso, as salas têm 3 de fundo
		int bz1 = Math.min(d - 2, bz0 + (d < 24 ? 7 : 8));
		if (andares >= 2 && bz1 - bz0 < 7) {
			andares = 1;
		}
		int topo = andares * A;
		Volume v = new Volume(w, Math.max(topo + 6, 10), d);
		Arquiteto.quintal(v, w, d);
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < bz0; z++) {
				v.por(x, 0, z, Peca.CALCADA);
			}
		}
		Arquiteto.corpo(v, bx0, bz0, bx1, bz1, topo, true);
		for (int k = 1; k < andares; k++) {
			Arquiteto.laje(v, bx0, bz0, bx1, bz1, k * A, null);
		}
		Arquiteto.lajeComMureta(v, bx0, bz0, bx1, bz1, topo, r);
		for (int k = 0; k < andares; k++) {
			for (int x = bx0 + 1; x < bx1; x++) {
				if ((x - bx0) % 4 == 0) {
					continue;
				}
				Peca vidro = Arquiteto.vidro(r, true, estado);
				for (int y = k * A + 2; y <= k * A + 3; y++) {
					v.por(x, y, bz0, vidro);
				}
			}
		}
		for (int k = 1; k <= andares; k++) {
			for (int x = bx0; x <= bx1; x++) {
				v.por(x, k * A, bz0, cor);
			}
		}
		// a galeria no fundo e o corredor com as portas das salas
		for (int k = 0; k < andares; k++) {
			for (int x = bx0 + 1; x < bx1; x++) {
				boolean pilar = (x - bx0) % 3 == 0;
				for (int y = k * A + 1; y < (k + 1) * A; y++) {
					v.por(x, y, bz1, pilar ? Peca.PILAR : k > 0 && y == k * A + 1 ? Peca.GRADE_X : Peca.AR);
				}
			}
		}
		int meio = (bx0 + bx1) / 2;
		int pz = bz1 - 3;
		for (int k = 0; k < andares; k++) {
			for (int x = bx0 + 4; x < bx1; x++) {
				for (int y = k * A + 1; y < (k + 1) * A; y++) {
					boolean porta = ((x - bx0) % 6 == 5 || k == 0 && Math.abs(x - meio) <= 1) && y <= k * A + 2;
					v.por(x, y, pz, porta ? Peca.AR : Peca.PAREDE);
				}
			}
			for (int x = bx0 + 4; x < bx1; x += 6) {
				if (k == 0 && Math.abs(x - meio) <= 1) {
					continue;
				}
				for (int z = bz0 + 1; z < pz; z++) {
					for (int y = k * A + 1; y < (k + 1) * A; y++) {
						v.por(x, y, z, Peca.PAREDE);
					}
				}
			}
		}
		int[] escada = {bx0 + 1, bz1 - 2, 0, -1, 1, 0};
		Arquiteto.escadaria(v, escada[0], escada[1], escada[2], escada[3], escada[4], escada[5], andares);
		Arquiteto.casinha(v, escada, andares, topo);
		// a entrada, o letreiro, o mastro e a grade da frente
		for (int x = meio - 1; x <= meio + 1; x++) {
			for (int y = 1; y <= 2; y++) {
				v.por(x, y, bz0, Peca.AR);
			}
		}
		for (int x = meio - 2; x <= meio + 2; x++) {
			v.por(x, 3, bz0 - 1, Peca.LAJE);
		}
		v.por(meio, A, bz0, Peca.LETREIRO_ESCOLA, N);
		int mx = meio + 5 < bx1 ? meio + 5 : bx0 + 2;
		mastro(v, mx, 1, 9, L, r);
		for (int x = 0; x < w; x++) {
			if (Math.abs(x - meio) <= 2 || r.nextDouble() < 0.08) {
				continue;
			}
			v.porSeVazio(x, 1, 0, Peca.BASE);
			v.porSeVazio(x, 2, 0, Peca.GRADE_X);
		}
		// a quadra no fundo (se couber), cercada de alambrado; às vezes coberta
		int qx0 = 2;
		int qx1 = w - 3;
		int qz0 = bz1 + 3;
		int qz1 = d - 3;
		if (qz1 - qz0 >= 6 && qx1 - qx0 >= 10) {
			quadra(v, qx0, qz0, qx1, qz1);
			cercaDeAlambrado(v, qx0 - 1, qz0 - 1, qx1 + 1, qz1 + 1, 3, meio - 1, meio, r);
			if (r.nextDouble() < 0.35) {
				quadraCoberta(v, qx0 - 1, qz0 - 1, qx1 + 1, qz1 + 1, 8);
			}
		} else {
			for (int x = 1; x < w - 1; x++) {
				for (int z = bz1 + 1; z < d - 1; z++) {
					v.por(x, 0, z, Peca.CONCRETO);
				}
			}
		}
		return new Desenho(v, true);
	}

	// ---------------------------------------------------------------------------------- o shopping
	/**
	 * O SHOPPING: a caixa de 2 ou 3 andares de estrutura aparente; no meio da fachada, o vidro fumê de
	 * alto a baixo, e os lados revestidos de painel em cores diferentes (as lojas âncora). A entrada
	 * larga com a marquise e os letreiros; por dentro, o átrio vazado com o guarda-corpo (em cima dele,
	 * só a armação de aço: o vidro caiu) e as lojas dos dois lados, cada uma com a vitrine ou a porta de
	 * aço e a faixa do nome. A escada sobe até a laje; na frente, o estacionamento.
	 */
	private static Desenho shopping(int w, int d, int andares, double estado, SplittableRandom r) {
		int pk = d >= 30 ? 6 + r.nextInt(3) : 0;
		int bx0 = 1;
		int bx1 = w - 2;
		int bz0 = pk + 1;
		int bz1 = d - 2;
		int vao = 4;
		int topo = andares * A;
		Volume v = new Volume(w, topo + 6, d);
		Arquiteto.quintal(v, w, d);
		if (pk == 0) {
			for (int x = 0; x < w; x++) {
				v.por(x, 0, 0, Peca.CALCADA);
			}
		}
		Arquiteto.corpo(v, bx0, bz0, bx1, bz1, topo, false);
		estrutura(v, bx0, bz0, bx1, bz1, topo, vao);
		for (int k = 1; k <= andares; k++) {
			Arquiteto.laje(v, bx0, bz0, bx1, bz1, k * A, new int[] {vao});
		}
		int meio = (bx0 + bx1) / 2;
		int terco = (bx1 - bx0) / 3;
		Peca corA = corDePainel(r);
		Peca corB = outraCor(r, corA);
		for (int x = bx0 + 1; x < bx1; x++) {
			if (Arquiteto.linha(x, bx0, bx1, vao)) {
				continue;
			}
			for (int y = 1; y <= topo; y++) {
				if (y % A == 0) {
					continue;
				}
				if (Math.abs(x - meio) <= terco / 2 + 1 || y < A) {
					vidraca(v, x, y, bz0, true, Math.abs(x - meio) <= terco / 2 + 1, estado, r);
				} else {
					v.por(x, y, bz0, x < meio ? corA : corB);
				}
			}
		}
		// a entrada com a marquise e os letreiros
		for (int x = meio - 2; x <= meio + 2; x++) {
			for (int y = 1; y <= 2; y++) {
				v.por(x, y, bz0, Peca.AR);
			}
		}
		int marquise = Math.min(3, bz0);
		for (int x = meio - 4; x <= meio + 4; x++) {
			for (int z = bz0 - marquise; z < bz0; z++) {
				v.por(x, 4, z, z == bz0 - marquise ? Peca.PAINEL_BRANCO : Peca.LAJE);
			}
		}
		v.por(meio - 2, 4, bz0 - marquise, Peca.LETREIRO_LOJA, N);
		v.por(meio + 2, 4, bz0 - marquise, Peca.LETREIRO_LOJA, N);
		if (marquise >= 3) {
			for (int y = 1; y <= 3; y++) {
				v.por(meio - 4, y, bz0 - marquise, Peca.PILAR);
				v.por(meio + 4, y, bz0 - marquise, Peca.PILAR);
			}
		}
		v.por(meio, topo - 1, bz0, Peca.LETREIRO_LOJA, N);
		v.por(meio - 1, topo - 1, bz0, Peca.PAINEL_BRANCO);
		v.por(meio + 1, topo - 1, bz0, Peca.PAINEL_BRANCO);
		// o átrio vazado no meio, com o guarda-corpo em cada andar
		int ax0 = meio - 2 - r.nextInt(2);
		int ax1 = meio + 2 + r.nextInt(2);
		int az0 = bz0 + 6;
		int az1 = bz1 - 5;
		boolean atrio = az1 - az0 >= 3;
		if (atrio) {
			for (int k = 1; k < andares; k++) {
				int y = k * A;
				for (int x = ax0; x <= ax1; x++) {
					for (int z = az0; z <= az1; z++) {
						v.por(x, y, z, Peca.AR);
					}
				}
				for (int x = ax0 - 1; x <= ax1 + 1; x++) {
					v.por(x, y + 1, az0 - 1, Peca.GRADE_X);
					v.por(x, y + 1, az1 + 1, Peca.GRADE_X);
				}
				for (int z = az0; z <= az1; z++) {
					v.por(ax0 - 1, y + 1, z, Peca.GRADE_Z);
					v.por(ax1 + 1, y + 1, z, Peca.GRADE_Z);
				}
			}
		}
		// as lojas dos dois lados, em cada andar
		int fundo = w >= 24 ? 4 : 3;
		for (int k = 0; k < andares; k++) {
			int y0 = k * A + 1;
			for (int lado = 0; lado < 2; lado++) {
				int fx = lado == 0 ? bx0 + fundo + 1 : bx1 - fundo - 1;
				if (lado == 0 ? fx >= ax0 - 2 : fx <= ax1 + 2) {
					continue;
				}
				int zIni = bz0 + 6;
				Peca placa = corDePainel(r);
				int tipoDaLoja = 0;
				for (int z = zIni; z < bz1; z++) {
					int u = (z - zIni) % 5;
					if (u == 0) {
						int xa = lado == 0 ? bx0 + 1 : fx;
						int xb = lado == 0 ? fx : bx1 - 1;
						for (int x = xa; x <= xb; x++) {
							for (int y = y0; y < y0 + 3; y++) {
								v.por(x, y, z, Peca.PAREDE);
							}
						}
						placa = corDePainel(r);
						double s = r.nextDouble();
						tipoDaLoja = s < 0.55 ? 0 : s < 0.85 ? 1 : 2;
						continue;
					}
					v.por(fx, y0 + 2, z, placa);
					for (int y = y0; y < y0 + 2; y++) {
						if (tipoDaLoja == 1) {
							v.por(fx, y, z, Peca.PORTAO, N);
						} else if (tipoDaLoja == 2 || u == 2 || u == 3) {
							v.por(fx, y, z, Peca.AR);
						} else {
							vidraca(v, fx, y, z, false, false, estado, r);
						}
					}
				}
			}
		}
		// a laje: a mureta, a escada e a casinha; sobre o átrio, a armação de aço; o ar-condicionado
		Arquiteto.lajeComMureta(v, bx0, bz0, bx1, bz1, topo, r);
		int[] escada = {bx0 + 1, bz0 + 1, 0, 1, 1, 0};
		Arquiteto.escadaria(v, escada[0], escada[1], escada[2], escada[3], escada[4], escada[5], andares);
		int[] casinha = Arquiteto.casinha(v, escada, andares, topo);
		if (atrio) {
			for (int x = ax0; x <= ax1; x++) {
				for (int z = az0; z <= az1; z++) {
					v.por(x, topo, z, (z - az0) % 2 == 0 ? Peca.VIGA_X : Peca.AR);
				}
			}
		}
		for (int k = 0; k < 4 + r.nextInt(5); k++) {
			int x = bx0 + 2 + r.nextInt(Math.max(1, bx1 - bx0 - 3));
			int z = bz0 + 1 + r.nextInt(Math.max(1, bz1 - bz0 - 2));
			boolean sobreOAtrio = atrio && x >= ax0 - 1 && x <= ax1 + 1 && z >= az0 - 1 && z <= az1 + 1;
			if (!Arquiteto.dentroDe(casinha, x, z) && !sobreOAtrio) {
				v.porSeVazio(x, topo + 1, z, Peca.AR_CONDICIONADO);
			}
		}
		if (pk >= 5) {
			estacionamento(v, 0, 0, w - 1, pk - 1, meio - 5, meio + 5, r);
		}
		return new Desenho(v, true);
	}

	// ------------------------------------------------------------------------------------ a igreja
	/**
	 * A IGREJA: a nave alta de duas águas, com a cumeeira ao longo dela, pilastras nos lados e as
	 * janelas compridas entre elas; na frente, a porta grande e a rosácea. A torre do sino na frente
	 * (no meio) ou do lado, com os vãos do sino, o sino e a cruz no alto. Por dentro, o altar e a cruz
	 * na parede do fundo. Na frente, o adro de calçada; em volta, a grade.
	 */
	private static Desenho igreja(int w, int d, double estado, SplittableRandom r) {
		int nw = Math.min(w - 4, 9 + 2 * r.nextInt(3));
		if (nw % 2 == 0) {
			nw--;
		}
		int tl = nw >= 11 && r.nextBoolean() ? 5 : 3;
		int nx0 = (w - nw) / 2;
		int nx1 = nx0 + nw - 1;
		int meio = (nx0 + nx1) / 2;
		boolean torreNaFrente = r.nextDouble() < 0.55 || nx0 < tl + 1;
		int bz0 = torreNaFrente ? tl + 1 : 3;
		int nd = Math.max(8, Math.min(d - bz0 - 2, 14 + r.nextInt(8)));
		int bz1 = Math.min(d - 2, bz0 + nd - 1);
		int h = 6 + r.nextInt(3);
		int th = h + 5 + r.nextInt(5);
		Volume v = new Volume(w, Math.max(th + 5, h + nw / 2 + 3), d);
		Arquiteto.quintal(v, w, d);
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < bz0; z++) {
				v.por(x, 0, z, Peca.CALCADA);
			}
		}
		Arquiteto.corpo(v, nx0, bz0, nx1, bz1, h, true);
		for (int z = bz0 + 4; z < bz1; z += 4) {
			for (int y = 1; y <= h; y++) {
				v.por(nx0, y, z, Peca.PILAR);
				v.por(nx1, y, z, Peca.PILAR);
			}
		}
		for (int z = bz0 + 2; z < bz1 - 1; z += 4) {
			for (int y = 2; y <= h - 2; y++) {
				Peca vidro = Arquiteto.vidro(r, false, estado);
				v.por(nx0, y, z, vidro);
				v.por(nx1, y, z, vidro);
			}
		}
		Arquiteto.duasAguas(v, nx0, bz0, nx1, bz1, h, false);
		for (int x = meio - 1; x <= meio + 1; x++) {
			for (int y = 1; y <= 3; y++) {
				v.por(x, y, bz0, Peca.AR);
			}
		}
		for (int[] c : new int[][] {{0, 0}, {0, 1}, {0, -1}, {1, 0}, {-1, 0}}) {
			v.por(meio + c[0], h + 1 + c[1], bz0, Arquiteto.vidro(r, true, estado));
		}
		// a torre do sino
		int tx0;
		int tz0;
		if (torreNaFrente) {
			tx0 = meio - tl / 2;
			tz0 = bz0 - tl;
		} else {
			tx0 = nx0 - tl;
			tz0 = bz0;
		}
		int tx1 = tx0 + tl - 1;
		int tz1 = tz0 + tl - 1;
		int tcx = (tx0 + tx1) / 2;
		int tcz = (tz0 + tz1) / 2;
		Arquiteto.corpo(v, tx0, tz0, tx1, tz1, th, false);
		for (int x = tx0 + 1; x < tx1; x++) {
			for (int z = tz0 + 1; z < tz1; z++) {
				v.por(x, th, z, Peca.TELHADO);
			}
		}
		for (int y = th - 3; y <= th - 2; y++) {
			for (int k = -(tl / 2 - 1); k <= tl / 2 - 1; k++) {
				v.por(tcx + k, y, tz0, Peca.AR);
				v.por(tcx + k, y, tz1, Peca.AR);
				v.por(tx0, y, tcz + k, Peca.AR);
				v.por(tx1, y, tcz + k, Peca.AR);
			}
		}
		v.por(tcx, th - 1, tcz, Peca.CHAPA);
		for (int y = th + 1; y <= th + 3; y++) {
			v.por(tcx, y, tcz, Peca.POSTE);
		}
		v.por(tcx - 1, th + 2, tcz, Peca.CANO, L);
		v.por(tcx + 1, th + 2, tcz, Peca.CANO, L);
		for (int y = 1; y <= 3; y++) {
			v.por(tcx, y, tz0, Peca.AR);
			if (torreNaFrente) {
				v.por(tcx, y, tz1, Peca.AR);
			}
		}
		// o altar e a cruz da parede do fundo
		for (int x = nx0 + 1; x < nx1; x++) {
			for (int z = bz1 - 3; z < bz1; z++) {
				v.por(x, 1, z, Peca.BASE);
			}
		}
		for (int y = 2; y <= 5; y++) {
			v.por(meio, y, bz1 - 1, Peca.POSTE);
		}
		v.por(meio - 1, 4, bz1 - 1, Peca.CANO, L);
		v.por(meio + 1, 4, bz1 - 1, Peca.CANO, L);
		cerca(v, w, d, meio - 2, meio + 2, r);
		return new Desenho(v, false);
	}

	// ---------------------------------------------------------------------------------- os bombeiros
	/**
	 * O CORPO DE BOMBEIROS: a garagem com 2 ou 3 portas largas (de aço, fechadas, meio abertas ou sem
	 * nada) entre pilares, a faixa vermelha com a chama, o escritório do lado; em cima, o alojamento,
	 * com a escada no fundo da garagem. No canto do fundo, a torre de treino passa do telhado.
	 */
	private static Desenho bombeiros(int w, int d, double estado, long semente, SplittableRandom r) {
		int baias = w >= 19 ? 3 : 2;
		int gw = baias * 5 + 1;
		int ow = Math.min(7, w - 2 - gw);
		if (ow < 4) {
			ow = 0;
		}
		int bx0 = 1;
		int bx1 = bx0 + gw + ow - 1;
		int bz0 = 3;
		int bz1 = Math.min(d - 2, bz0 + 10 + r.nextInt(3));
		int topo = 2 * A;
		int th = topo + 4 + r.nextInt(5);
		Volume v = new Volume(w, th + 3, d);
		Arquiteto.quintal(v, w, d);
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < bz0; z++) {
				v.por(x, 0, z, Peca.CONCRETO);
			}
		}
		Arquiteto.corpo(v, bx0, bz0, bx1, bz1, topo, false);
		Arquiteto.laje(v, bx0, bz0, bx1, bz1, A, null);
		Arquiteto.lajeComMureta(v, bx0, bz0, bx1, bz1, topo, r);
		Arquiteto.janelas(v, r, bx0, bz0, bx1, bz1, 2, 1, estado);
		for (int b = 0; b < baias; b++) {
			for (int y = 1; y <= 3; y++) {
				v.por(bx0 + 5 * b, y, bz0, Peca.PILAR);
			}
			portaDeAco(v, bx0 + 1 + 5 * b, bx0 + 4 + 5 * b, bz0, 3, true, r);
		}
		for (int y = 1; y <= 3; y++) {
			v.por(bx0 + 5 * baias, y, bz0, Peca.PILAR);
		}
		if (ow > 0) {
			int px = bx0 + gw - 1;
			for (int z = bz0 + 1; z < bz1; z++) {
				for (int y = 1; y < A; y++) {
					v.por(px, y, z, z == bz0 + 2 && y <= 2 ? Peca.AR : Peca.PAREDE);
				}
			}
			Arquiteto.porta(v, (px + bx1) / 2, bz0, false);
		}
		for (int x = bx0; x <= bx1; x++) {
			v.por(x, A, bz0, Peca.PAINEL_VERMELHO);
			v.por(x, topo + 1, bz0, Peca.PAINEL_VERMELHO);
		}
		v.por(bx0 + gw / 2, A, bz0, Peca.LETREIRO_BOMBEIROS, N);
		int[] escada = {bx0 + 1, bz1 - 2, 0, -1, 1, 0};
		Arquiteto.escadaria(v, escada[0], escada[1], escada[2], escada[3], escada[4], escada[5], 2);
		Arquiteto.casinha(v, escada, 2, topo);
		// a torre de treino no canto do fundo, do outro lado, com as janelas abertas
		int tx0 = bx1 - 2;
		int tz0 = bz1 - 2;
		for (int x = tx0; x <= bx1; x++) {
			for (int z = tz0; z <= bz1; z++) {
				boolean borda = x == tx0 || x == bx1 || z == tz0 || z == bz1;
				boolean janela = (x == tx0 + 1 || z == tz0 + 1) && borda;
				for (int y = topo + 1; y < th; y++) {
					v.por(x, y, z, borda ? janela && y % 4 == 2 ? Peca.AR : Peca.PAREDE : Peca.AR);
				}
				v.por(x, th, z, borda ? Peca.PAREDE : Peca.TELHADO);
			}
		}
		if (bx1 + 2 < w) {
			mastro(v, bx1 + 1, 1, 8, O, r);
		}
		espalhar(v, Peca.TAMBOR, 1 + r.nextInt(3), 0, bz1 + 1, w - 1, d - 1, 1, r);
		// a 2R (30/10/2026): o poste de descida (◆) e a sirene na torre, no fim, sem sortear com o r do desenho
		QuartelEDelegacia.noQuartel(v, semente, bx0, bz0, bx1, bz1, th);
		return new Desenho(v, true);
	}

	// ----------------------------------------------------------------------------------- o galpão
	/**
	 * O GALPÃO: a parede baixa de alvenaria e a chapa ondulada até o alto, pilares a cada 5, o telhado
	 * de chapa sobre as treliças de aço (no vão menor), o portão grande e a porta pequena, as janelas
	 * altas; às vezes o mezanino no fundo, com a escada e o guarda-corpo. Tambores e pneus dentro e no
	 * pátio.
	 */
	private static Desenho galpao(int w, int d, double estado, SplittableRandom r) {
		int bx0 = 1;
		int bx1 = w - 2;
		int bz0 = d >= 18 ? 3 : 1;
		int bz1 = d - 2;
		int h = 6 + r.nextInt(3);
		int baixa = 2 + r.nextInt(2);
		Volume v = new Volume(w, h + 2, d);
		Arquiteto.quintal(v, w, d);
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < bz0; z++) {
				v.por(x, 0, z, Peca.CONCRETO);
			}
		}
		Arquiteto.corpo(v, bx0, bz0, bx1, bz1, h, false);
		for (int x = bx0; x <= bx1; x++) {
			for (int z = bz0; z <= bz1; z++) {
				for (int y = baixa + 1; y <= h; y++) {
					if (v.em(x, y, z) == Peca.PAREDE) {
						v.por(x, y, z, Peca.CHAPA);
					}
				}
			}
		}
		for (int x = bx0; x <= bx1; x++) {
			for (int z = bz0; z <= bz1; z++) {
				boolean ladoX = (x == bx0 || x == bx1) && (z - bz0) % 5 == 0;
				boolean ladoZ = (z == bz0 || z == bz1) && (x - bx0) % 5 == 0;
				if (ladoX || ladoZ) {
					for (int y = 1; y <= h; y++) {
						v.por(x, y, z, Peca.PILAR);
					}
				}
			}
		}
		for (int x = bx0 + 1; x < bx1; x++) {
			for (int z = bz0 + 1; z < bz1; z++) {
				v.por(x, h, z, Peca.CHAPA);
			}
		}
		if (bx1 - bx0 <= bz1 - bz0) {
			for (int z = bz0 + 5; z < bz1; z += 5) {
				for (int x = bx0 + 1; x < bx1; x++) {
					v.por(x, h - 1, z, Peca.VIGA_X);
				}
			}
		} else {
			for (int x = bx0 + 5; x < bx1; x += 5) {
				for (int z = bz0 + 1; z < bz1; z++) {
					v.por(x, h - 1, z, Peca.VIGA_Z);
				}
			}
		}
		int meio = (bx0 + bx1) / 2;
		int pw = Math.min(6, Math.max(4, (bx1 - bx0) / 3));
		int px0 = meio - pw / 2;
		int px1 = px0 + pw - 1;
		portaDeAco(v, px0, px1, bz0, Math.min(h - 1, 5), true, r);
		if (px1 + 2 < bx1) {
			v.por(px1 + 2, 1, bz0, Peca.AR);
			v.por(px1 + 2, 2, bz0, Peca.AR);
		}
		for (int z = bz0 + 2; z < bz1 - 1; z += 3) {
			if ((z - bz0) % 5 != 0) {
				vidraca(v, bx0, h - 2, z, false, false, estado, r);
				vidraca(v, bx1, h - 2, z, false, false, estado, r);
			}
		}
		if (bz1 - bz0 >= 12 && r.nextDouble() < 0.45) {
			int mz0 = bz1 - 4;
			for (int x = bx0 + 1; x < bx1; x++) {
				for (int z = mz0; z < bz1; z++) {
					v.por(x, A, z, Peca.LAJE);
				}
			}
			int sx = bx0 + 2;
			Arquiteto.lance(v, sx, mz0 - 3, 0, 1, 0);
			for (int x = bx0 + 1; x < bx1; x++) {
				if (x != sx) {
					v.porSeVazio(x, A + 1, mz0, Peca.GRADE_X);
				}
			}
		}
		espalhar(v, Peca.TAMBOR, 4 + r.nextInt(7), bx0 + 1, bz0 + 1, bx1 - 1, bz1 - 6, 2, r);
		espalhar(v, Peca.PNEUS, 2 + r.nextInt(4), 0, 0, w - 1, d - 1, 3, r);
		return new Desenho(v, true);
	}

	// ------------------------------------------------------------------------------------ as partes
	/** Os pilares e as faixas de concreto na fachada (os pilares a cada 'vao', as faixas na altura das lajes). */
	private static void estrutura(Volume v, int bx0, int bz0, int bx1, int bz1, int topo, int vao) {
		for (int x = bx0; x <= bx1; x++) {
			for (int z = bz0; z <= bz1; z++) {
				if (x != bx0 && x != bx1 && z != bz0 && z != bz1) {
					continue;
				}
				boolean pilar = Arquiteto.linha(x, bx0, bx1, vao) && Arquiteto.linha(z, bz0, bz1, vao);
				for (int y = 1; y <= topo; y++) {
					if (pilar) {
						v.por(x, y, z, Peca.PILAR);
					} else if (y % A == 0) {
						v.por(x, y, z, Peca.FAIXA);
					}
				}
			}
		}
	}

	/** Uma vidraça: o vidro sujo ou o fumê inteiro, o quebrado, ou o vão sem nada (como Arquiteto.vidro). */
	static void vidraca(Volume v, int x, int y, int z, boolean emX, boolean fume, double estado, SplittableRandom r) {
		double s = r.nextDouble();
		double inteiro = 0.12 + 0.3 * estado;
		if (s < inteiro) {
			if (fume) {
				v.por(x, y, z, Peca.VIDRO_FUME, emX ? L : N);
			} else {
				v.por(x, y, z, emX ? Peca.VIDRO_X : Peca.VIDRO_Z);
			}
		} else if (s < inteiro + 0.35) {
			v.por(x, y, z, emX ? Peca.VIDRO_QUEBRADO_X : Peca.VIDRO_QUEBRADO_Z);
		} else {
			v.por(x, y, z, Peca.AR);
		}
	}

	/** A vitrine na parede da frente (z), de x0 a x1, do chão ao 3: vidro, menos a porta (de p0 a p1, 2 de altura). */
	private static void vitrine(Volume v, int x0, int x1, int z, int p0, int p1, boolean fume, double estado, SplittableRandom r) {
		for (int x = x0; x <= x1; x++) {
			for (int y = 1; y <= 3; y++) {
				if (x >= p0 && x <= p1 && y <= 2) {
					v.por(x, y, z, Peca.AR);
				} else {
					vidraca(v, x, y, z, true, fume, estado, r);
				}
			}
		}
	}

	/** As janelas em fita entre os pilares, em todo o andar; o térreo da frente fica para a entrada. */
	private static void janelasEmFita(Volume v, SplittableRandom r, int bx0, int bz0, int bx1, int bz1, int andares, int vao, boolean fume,
			double estado) {
		for (int k = 0; k < andares; k++) {
			for (int lado = 0; lado < 4; lado++) {
				if (k == 0 && lado == 0) {
					continue;
				}
				boolean emX = lado < 2;
				int inicio = emX ? bx0 : bz0;
				int fim = emX ? bx1 : bz1;
				for (int c = inicio + 1; c < fim; c++) {
					if (Arquiteto.linha(c, inicio, fim, vao)) {
						continue;
					}
					int x = emX ? c : lado == 2 ? bx0 : bx1;
					int z = emX ? lado == 0 ? bz0 : bz1 : c;
					for (int y = k * A + 2; y <= k * A + 3; y++) {
						vidraca(v, x, y, z, emX, fume, estado, r);
					}
				}
			}
		}
	}

	/**
	 * A porta de aço de enrolar, ao longo de x (emX, na parede z = fixo) ou de z (na parede x = fixo),
	 * de a0 a a1, do chão até 'alto': fechada (40%), meio aberta (35%) ou arrancada, com um pedaço
	 * pendurado em cima (25%).
	 */
	static void portaDeAco(Volume v, int a0, int a1, int fixo, int alto, boolean emX, SplittableRandom r) {
		double s = r.nextDouble();
		int desce = s < 0.4 ? alto : s < 0.75 ? 1 + r.nextInt(Math.max(1, alto - 1)) : 0;
		for (int a = a0; a <= a1; a++) {
			for (int y = 1; y <= alto; y++) {
				boolean fechado = y > alto - desce || desce == 0 && y == alto && r.nextBoolean();
				int x = emX ? a : fixo;
				int z = emX ? fixo : a;
				v.por(x, y, z, fechado ? Peca.PORTAO : Peca.AR, emX ? L : N);
			}
		}
	}

	/**
	 * O estacionamento: asfalto (com rachas onde o chão aparece), as faixas das vagas a cada 3 na
	 * fileira junto do prédio (o fundo, z1), menos de livre0 a livre1, e os postes nas pontas da frente.
	 */
	private static void estacionamento(Volume v, int x0, int z0, int x1, int z1, int livre0, int livre1, SplittableRandom r) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				if (v.em(x, 0, z) != Peca.CONCRETO) {
					v.por(x, 0, z, r.nextDouble() < 0.06 ? Peca.CHAO : Peca.ASFALTO);
				}
			}
		}
		for (int x = x0 + 2; x <= x1 - 2; x += 3) {
			if (x >= livre0 && x <= livre1) {
				continue;
			}
			for (int z = Math.max(z0, z1 - 4); z <= z1; z++) {
				if (v.em(x, 0, z) == Peca.ASFALTO && r.nextDouble() < 0.85) {
					v.por(x, 0, z, Peca.VAGA, N);
				}
			}
		}
		poste(v, x0 + 1, z0, L, r);
		poste(v, x1 - 1, z0, O, r);
	}

	/** O poste do estacionamento, com o braço (rumo) e a luminária: inteiro, quebrado ou sumido. */
	private static void poste(Volume v, int x, int z, int braco, SplittableRandom r) {
		double s = r.nextDouble();
		int altura = s < 0.55 ? 5 : s < 0.85 ? 2 + r.nextInt(2) : 0;
		if (altura > 0 && altura < 5) {
			postePartido(v, x, z, altura, braco);
			return;
		}
		for (int y = 1; y <= altura; y++) {
			v.por(x, y, z, Peca.POSTE);
		}
		if (altura == 5) {
			v.por(x + dx(braco), 5, z + dz(braco), Peca.CANO, braco);
			v.por(x + dx(braco), 4, z + dz(braco), Peca.LUMINARIA);
		}
	}

	/**
	 * O poste partido dos lotes (a revisão das juntas do poste, 07/10/2026): o cano de 'altura' blocos a partir do piso, com
	 * o alto rasgado (o TOCO_DO_POSTE, as lascas para o lado 'rumo'), como o toco dos postes de luz das ruas e dos
	 * semáforos; antes acabava cortado reto. Debaixo de alguma coisa (o telhado do abrigo da plataforma), o cano chega
	 * inteiro até ela e a segura: fica sem as lascas. Não sorteia nada (o desenho do resto do lote não muda).
	 */
	static void postePartido(Volume v, int x, int z, int altura, int rumo) {
		boolean segura = v.em(x, altura + 1, z).solida();
		for (int y = 1; y < altura; y++) {
			v.por(x, y, z, Peca.POSTE);
		}
		if (segura) {
			v.por(x, altura, z, Peca.POSTE);
		} else {
			v.por(x, altura, z, Peca.TOCO_DO_POSTE, rumo);
		}
	}

	/** O mastro (o poste) com a bandeira rasgada no alto, para o lado 'rumo'; às vezes o vento levou a bandeira. */
	static void mastro(Volume v, int x, int z, int altura, int rumo, SplittableRandom r) {
		for (int y = 1; y <= altura; y++) {
			v.por(x, y, z, Peca.POSTE);
		}
		if (r.nextDouble() < 0.75) {
			v.por(x + dx(rumo), altura, z + dz(rumo), Peca.BANDEIRA, rumo);
			if (r.nextBoolean()) {
				v.por(x + dx(rumo), altura - 1, z + dz(rumo), Peca.BANDEIRA, rumo);
			}
		}
	}

	/** O piso da quadra com as faixas (a borda e o meio) e as traves nas pontas do lado comprido. */
	static void quadra(Volume v, int x0, int z0, int x1, int z1) {
		boolean emX = x1 - x0 >= z1 - z0;
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				v.por(x, 0, z, Peca.QUADRA);
			}
		}
		for (int x = x0; x <= x1; x++) {
			v.por(x, 0, z0, Peca.QUADRA_FAIXA, L);
			v.por(x, 0, z1, Peca.QUADRA_FAIXA, L);
		}
		for (int z = z0; z <= z1; z++) {
			v.por(x0, 0, z, Peca.QUADRA_FAIXA, N);
			v.por(x1, 0, z, Peca.QUADRA_FAIXA, N);
		}
		int xm = (x0 + x1) / 2;
		int zm = (z0 + z1) / 2;
		if (emX) {
			for (int z = z0; z <= z1; z++) {
				v.por(xm, 0, z, Peca.QUADRA_FAIXA, N);
			}
			trave(v, x0 + 1, zm, true, -1);
			trave(v, x1 - 1, zm, true, 1);
		} else {
			for (int x = x0; x <= x1; x++) {
				v.por(x, 0, zm, Peca.QUADRA_FAIXA, L);
			}
			trave(v, xm, z0 + 1, false, -1);
			trave(v, xm, z1 - 1, false, 1);
		}
	}

	/** A trave do gol: os dois paus (abertura de 3), o travessão no 3 e a rede de alambrado atrás (fundo: -1 ou 1). */
	private static void trave(Volume v, int x, int z, boolean bocaEmZ, int fundo) {
		for (int k = -2; k <= 2; k++) {
			int px = x + (bocaEmZ ? 0 : k);
			int pz = z + (bocaEmZ ? k : 0);
			if (Math.abs(k) == 2) {
				v.por(px, 1, pz, Peca.POSTE);
				v.por(px, 2, pz, Peca.POSTE);
			} else {
				int rx = px + (bocaEmZ ? fundo : 0);
				int rz = pz + (bocaEmZ ? 0 : fundo);
				v.por(rx, 1, rz, Peca.ALAMBRADO, bocaEmZ ? N : L);
				v.por(rx, 2, rz, Peca.ALAMBRADO, bocaEmZ ? N : L);
			}
			v.por(px, 3, pz, Peca.CANO, bocaEmZ ? N : L);
		}
	}

	/** O alambrado em volta do retângulo, com os postes a cada 5 e a abertura (de a0 a a1) no lado de z0. */
	static void cercaDeAlambrado(Volume v, int x0, int z0, int x1, int z1, int altura, int a0, int a1, SplittableRandom r) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				boolean borda = x == x0 || x == x1 || z == z0 || z == z1;
				if (!borda || z == z0 && x >= a0 && x <= a1) {
					continue;
				}
				boolean emX = z == z0 || z == z1;
				boolean canto = (x == x0 || x == x1) && (z == z0 || z == z1);
				boolean poste = canto || (emX ? (x - x0) % 5 == 0 : (z - z0) % 5 == 0);
				for (int y = 1; y <= altura; y++) {
					if (poste) {
						v.por(x, y, z, Peca.POSTE);
					} else if (r.nextDouble() < 0.93) {
						v.por(x, y, z, Peca.ALAMBRADO, emX ? L : N);
					}
				}
			}
		}
	}

	/** A quadra coberta: pilares nos cantos e a cada 5 no lado comprido, vigas atravessando no alto e o telhado de chapa. */
	private static void quadraCoberta(Volume v, int x0, int z0, int x1, int z1, int altura) {
		boolean emX = x1 - x0 >= z1 - z0;
		int inicio = emX ? x0 : z0;
		int fim = emX ? x1 : z1;
		for (int a = inicio; a <= fim; a++) {
			if ((a - inicio) % 5 != 0 && a != fim) {
				continue;
			}
			for (int y = 1; y < altura - 1; y++) {
				v.por(emX ? a : x0, y, emX ? z0 : a, Peca.PILAR);
				v.por(emX ? a : x1, y, emX ? z1 : a, Peca.PILAR);
			}
			int b0 = emX ? z0 : x0;
			int b1 = emX ? z1 : x1;
			for (int b = b0; b <= b1; b++) {
				v.por(emX ? a : b, altura - 1, emX ? b : a, emX ? Peca.VIGA_Z : Peca.VIGA_X);
			}
		}
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				v.por(x, altura, z, Peca.CHAPA);
			}
		}
	}

	/** A grade em volta do lote (base e grade, com falhas) e o portão aberto na frente, de p0 a p1. */
	private static void cerca(Volume v, int w, int d, int p0, int p1, SplittableRandom r) {
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				boolean borda = x == 0 || x == w - 1 || z == 0 || z == d - 1;
				if (!borda || z == 0 && x >= p0 && x <= p1 || r.nextDouble() < 0.1 || v.em(x, 1, z).solida()) {
					continue;
				}
				v.por(x, 1, z, Peca.BASE);
				v.porSeVazio(x, 2, z, z == 0 || z == d - 1 ? Peca.GRADE_X : Peca.GRADE_Z);
			}
		}
	}

	/** Espalha 'quantos' montes da peça (de 1 até 'pilha' de altura) no retângulo, em cima de chão e longe das escadas. */
	static void espalhar(Volume v, Peca peca, int quantos, int x0, int z0, int x1, int z1, int pilha, SplittableRandom r) {
		if (x1 < x0 || z1 < z0) {
			return;
		}
		for (int n = 0; n < quantos; n++) {
			int x = x0 + r.nextInt(x1 - x0 + 1);
			int z = z0 + r.nextInt(z1 - z0 + 1);
			Peca chao = v.em(x, 0, z);
			if (!(chao == Peca.CHAO || chao == Peca.CONCRETO || chao == Peca.PISO || chao == Peca.ASFALTO) || v.em(x, 1, z).solida()) {
				continue;
			}
			if (v.em(x + 1, 1, z).escada() || v.em(x - 1, 1, z).escada() || v.em(x, 1, z + 1).escada() || v.em(x, 1, z - 1).escada()) {
				continue;
			}
			int altura = 1 + r.nextInt(pilha);
			for (int y = 1; y <= altura && !v.em(x, y, z).solida(); y++) {
				v.por(x, y, z, peca);
			}
		}
	}

	/** A cor do painel: a bandeira da loja (proposta do agente: mais vermelho e azul, pouco branco). */
	static Peca corDePainel(SplittableRandom r) {
		double s = r.nextDouble();
		return s < 0.3 ? Peca.PAINEL_VERMELHO : s < 0.55 ? Peca.PAINEL_AZUL : s < 0.75 ? Peca.PAINEL_VERDE : s < 0.95 ? Peca.PAINEL_AMARELO
				: Peca.PAINEL_BRANCO;
	}

	private static Peca outraCor(SplittableRandom r, Peca cor) {
		Peca outra = corDePainel(r);
		while (outra == cor) {
			outra = corDePainel(r);
		}
		return outra;
	}

	private static Peca corDeToldo(SplittableRandom r) {
		double s = r.nextDouble();
		return s < 0.45 ? Peca.TOLDO_VERMELHO : s < 0.75 ? Peca.TOLDO_VERDE : Peca.TOLDO_AZUL;
	}

	static int dx(int rumo) {
		return rumo == L ? 1 : rumo == O ? -1 : 0;
	}

	static int dz(int rumo) {
		return rumo == S ? 1 : rumo == N ? -1 : 0;
	}
}
