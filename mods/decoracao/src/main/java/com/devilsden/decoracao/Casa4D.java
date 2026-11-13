package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.carros.Garagens4C2;
import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Obras4R;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;

/**
 * A CASA DA 4D (a decoração parte 3, a onda 4, a frente 4D, 13/11/2026; a lista §3.14, as fichas CO 22 e CO 32, e a parte da 4D da
 * garagem_da_casa, CO 40, com o corte 8; ⚑ os números são proposta do agente, para o dono julgar nas fotos):
 * <ul>
 * <li>A GAVETA NO CHÃO (CO 32): arrancada, na frente do móvel aberto de gavetas (o estado aberto da 1D: o guarda-roupa e o criado-mudo do
 * quarto, o gaveteiro e o arquivo de aço do escritório, este com a gaveta de aço e as pastas) nos quartos e nos escritórios que o têm; na
 * cozinha (o armário de cozinha aberto é raro) e na sala, que não têm móvel de gaveta, a solta (perto da pia; arrastada de outro cômodo)
 * em 10%. A da registradora fica de fora (a lista não põe a gaveta no caixa: a divergência 7, no relatório);</li>
 * <li>OS CACOS DE LOUÇA (CO 22): perto da pia, do armário, do balcão ou da mesa em 20% das cozinhas, dos restaurantes e dos bares (no bar,
 * mais o copo americano);</li>
 * <li>A GARAGEM DA CASA (a cara da 4R, que nascia vazia; o refazer da 4D, com o sorteio dela: as receitas de sempre pulam a GARAGEM): o
 * carro da 4C enche a garagem de 3 de largo (as três colunas), então a tralha só nasce SEM o carro (o Garagens4C2.sorteouCarro, a conta
 * pura); fora da faixa do carro (a coluna do meio, ao comprido) em toda garagem com o carro possível (o comCarroPossivel: todas menos a
 * depósito) e fora da parede da bicicleta (o Garagens4C2.paredeDaBicicleta). O DEPÓSITO (sem carro nunca): de 2 a 5 coisas; as outras sem
 * o carro: de 1 a 3, nas paredes; a DESABADA sem o carro: nada em metade, senão 1 ou 2 onde o entulho deixa. A tralha: as latas de tinta,
 * as caixas de arquivo, o carrinho de mão e os sacos de cimento da 3D (o corte 8), a prateleira de parede, o pneu, as caixas de papelão;
 * e a mancha de óleo da 2A (sem os calços) na faixa vazia, onde o carro ficava.</li>
 * </ul>
 */
public final class Casa4D {
	/** Os ambientes de cada item novo da casa da 4D (a complementaridade; os da 3D e da 2A na garagem também: a união da parte 3). */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.ofEntries(
			Map.entry(Mobilia.GAVETA_NO_CHAO, EnumSet.of(Ambiente.QUARTO, Ambiente.SALA, Ambiente.COZINHA, Ambiente.ESCRITORIO)),
			Map.entry(Mobilia.CACOS_DE_LOUCA, EnumSet.of(Ambiente.COZINHA, Ambiente.RESTAURANTE, Ambiente.BAR)),
			Map.entry(Mobilia.LATAS_DE_TINTA, EnumSet.of(Ambiente.GARAGEM)),
			Map.entry(Mobilia.CAIXAS_DE_ARQUIVO, EnumSet.of(Ambiente.GARAGEM)),
			Map.entry(Mobilia.CARRINHO_DE_MAO, EnumSet.of(Ambiente.GARAGEM)),
			Map.entry(Mobilia.MATERIAL_DE_OBRA, EnumSet.of(Ambiente.GARAGEM)),
			Map.entry(Mobilia.MANCHA_NA_BAIA, EnumSet.of(Ambiente.GARAGEM)));

	// ---------------------------------------------------------------------------------------- as chances (⚑ proposta do agente)
	/** A gaveta: a chance no cômodo COM o móvel de gaveta aberto (a medida por cômodo fica perto da lista: 15 a 25% dos quartos). */
	static final double GAVETA_NO_QUARTO = 0.55;
	static final double GAVETA_NO_ESCRITORIO = 0.60;
	/** Na cozinha (o armário de cozinha aberto é raro: a receita quase não o põe) e na sala, a gaveta solta (perto da pia, na cozinha). */
	static final double GAVETA_NA_COZINHA = 0.10;
	static final double GAVETA_NA_SALA = 0.10;
	static final double CACOS = 0.20;
	/** A desabada sem o carro: nada em metade. */
	static final double TRALHA_NA_DESABADA = 0.50;
	/** A mancha de óleo na faixa do carro vazia (a garagem sem o carro, que não é a depósito). */
	static final double MANCHA = 0.40;

	private Casa4D() {
	}

	// ============================================================================================ a garagem

	/** A receita da garagem sem o contrato (ninguém a chama: o refazer da 4D usa a garagem dele); a de depósito, sem faixa. */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
		if (amb == Ambiente.GARAGEM) {
			tralha(a, 2 + a.r.nextInt(4));
		}
	}

	/**
	 * O REFAZER DA GARAGEM da casa (o gancho no Interiores4D.refazer): o cômodo da cara GARAGEM (a zona da 4R), refeito com a tralha e o
	 * sorteio da 4D, a regra do mundo (Interiores4S.regraDoMundo); as outras salas não andam.
	 */
	static void garagens(Predio p, Volume v, List<Comodo> comodos, Ambiente[] base, Interiores.Sala[] salas) {
		if (p.tipo() != Predio.Tipo.CASA) {
			return;
		}
		Obras4R.Garagem g = Obras4R.garagem(p, v);
		if (g == null) {
			return;
		}
		for (int k = 0; k < comodos.size(); k++) {
			if (base[k] != Ambiente.GARAGEM) {
				continue;
			}
			Comodo c = comodos.get(k);
			Interiores.Arranjo a = new Interiores.Arranjo(c, p.estado(), false, Interiores4D.sorteio(p.semente(), c, Interiores4D.CHAVE_DA_RECEITA),
					p.frente(), Ambiente.GARAGEM);
			a.mundoX = p.x0();
			a.mundoZ = p.z0();
			garagem(a, v, g, p);
			Interiores4S.regraDoMundo(v, a);
			salas[k] = new Interiores.Sala(a, p, salas[k] != null ? salas[k].v : v, Ambiente.GARAGEM);
			salas[k].semQuadroNoAr();
		}
	}

	/** A faixa do carro: as células da coluna do meio da garagem, ao comprido (no quadro local do Volume). */
	static boolean naFaixa(Obras4R.Garagem g, Predio p, int x, int z) {
		int gx0 = g.x0() - p.x0();
		int gx1 = g.x1() - p.x0();
		int gz0 = g.z0() - p.z0();
		int gz1 = g.z1() - p.z0();
		boolean portaEmZ = (g.rumoDaPorta() & 1) == 0;
		return portaEmZ ? x == (gx0 + gx1) / 2 && z >= gz0 && z <= gz1 : z == (gz0 + gz1) / 2 && x >= gx0 && x <= gx1;
	}

	/**
	 * A parede da bicicleta (a do Garagens4C2.paredeDaBicicleta: ±1 um lado, no sentido do lado do cômodo do Carros, a frente girada 90
	 * graus; 0 o fundo): a célula (no quadro local) é da fileira encostada nela?
	 */
	static boolean naParedeDaBicicleta(Obras4R.Garagem g, Predio p, int parede, int x, int z) {
		if (parede == Integer.MIN_VALUE) {
			return false;
		}
		int[][] frentes = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
		int[] f = frentes[g.rumoDaPorta() & 3];
		// a direção da parede: o lado (s = a frente girada: (-fz, fx)) vezes o sinal, ou o fundo (o contrário da frente)
		int dx = parede == 0 ? -f[0] : -f[1] * parede;
		int dz = parede == 0 ? -f[1] : f[0] * parede;
		int gx0 = g.x0() - p.x0();
		int gx1 = g.x1() - p.x0();
		int gz0 = g.z0() - p.z0();
		int gz1 = g.z1() - p.z0();
		if (x < gx0 || x > gx1 || z < gz0 || z > gz1) {
			return false;
		}
		return dx == 1 && x == gx1 || dx == -1 && x == gx0 || dz == 1 && z == gz1 || dz == -1 && z == gz0;
	}

	/**
	 * A GARAGEM: sem o carro (o carro enche as três colunas: nada); a faixa do carro (em toda garagem com o carro possível) e a parede da
	 * bicicleta reservadas enquanto a tralha é posta (devolvidas no fim: as reservadas de antes ficam); o depósito com 2 a 5 coisas, as outras
	 * com 1 a 3, a desabada com nada em metade (1 ou 2 só no ar do Volume, fora do entulho); a mancha de óleo na faixa vazia.
	 */
	static void garagem(Interiores.Arranjo a, Volume v, Obras4R.Garagem g, Predio p) {
		SplittableRandom r = a.r;
		Obras4R.EstadoDaGaragem e = g.estado();
		boolean possivel = g.comCarroPossivel();
		if (possivel && Garagens4C2.sorteouCarro(p.semente(), e)) {
			return;
		}
		int parede = Garagens4C2.paredeDaBicicleta(p.semente(), e, possivel);
		Comodo c = a.c;
		boolean[] antes = c.reservada.clone();
		for (int i : c.celulas) {
			int x = i % c.largura;
			int z = i / c.largura;
			if (possivel && naFaixa(g, p, x, z) || naParedeDaBicicleta(g, p, parede, x, z) || v.em(x, c.y, z) != Peca.AR) {
				c.reservada[i] = true;
			}
		}
		int quantas = switch (e) {
			case DEPOSITO -> 2 + r.nextInt(4);
			case DESABADA -> r.nextDouble() < TRALHA_NA_DESABADA ? 0 : 1 + r.nextInt(2);
			default -> 1 + r.nextInt(3);
		};
		tralha(a, quantas);
		System.arraycopy(antes, 0, c.reservada, 0, antes.length);
		// a mancha de óleo na faixa vazia (o carro saiu; sem os calços: a variante 1), fora da desabada e do depósito
		if (possivel && e != Obras4R.EstadoDaGaragem.DESABADA && r.nextDouble() < MANCHA) {
			List<Integer> faixa = new ArrayList<>();
			for (int i : c.celulas) {
				if (naFaixa(g, p, i % c.largura, i / c.largura) && a.livre(i % c.largura, i / c.largura)) {
					faixa.add(i);
				}
			}
			if (!faixa.isEmpty()) {
				int i = faixa.get(faixa.size() / 2);
				if (a.por(i % c.largura, i / c.largura, Mobilia.MANCHA_NA_BAIA, (g.rumoDaPorta() + 2) & 3)) {
					a.variante[i] = 1;
					a.estado[i] = Mobilia.Estado.GASTO;
				}
			}
		}
	}

	/**
	 * A TRALHA da garagem ('quantas' coisas, nas células livres do Arranjo): as latas de tinta, as caixas de arquivo, o carrinho de mão e o
	 * saco de cimento da 3D (o corte 8), a prateleira de parede, o pneu, as caixas de papelão; no máximo duas de cada.
	 */
	static void tralha(Interiores.Arranjo a, int quantas) {
		SplittableRandom r = a.r;
		int[] vezes = new int[7];
		for (int k = 0, t = 0; k < quantas && t < quantas * 3; t++) {
			int qual = Interiores4D.pesos(r, 30, 8, 10, 15, 13, 12, 12);
			if (vezes[qual] >= 2) {
				continue;
			}
			vezes[qual]++;
			k++;
			switch (qual) {
				case 0 -> {
					int i = Obra3D.novo(a, Mobilia.LATAS_DE_TINTA, () -> a.corrida(Mobilia.LATAS_DE_TINTA, 1) != null || a.solto(Mobilia.LATAS_DE_TINTA));
					if (i >= 0) {
						a.variante[i] = Interiores4D.pesos(r, 15, 15, 20, 12, 12, 8, 8, 10);
						a.estado[i] = Interiores4D.gastoOuInteiro(a);
					}
				}
				case 1 -> {
					int i = Obra3D.novo(a, Mobilia.CAIXAS_DE_ARQUIVO, () -> a.corrida(Mobilia.CAIXAS_DE_ARQUIVO, 1) != null);
					if (i >= 0) {
						// na garagem, o papelão pardo mofado e a desabada mais que as de polionda
						a.variante[i] = Interiores4D.pesos(r, 15, 12, 35, 23, 15);
						a.estado[i] = Mobilia.Estado.GASTO;
					}
				}
				case 2 -> Obra3D.carrinho(a, r, 0.5);
				case 3 -> {
					int i = Obra3D.novo(a, Mobilia.MATERIAL_DE_OBRA, () -> a.canto(Mobilia.MATERIAL_DE_OBRA) || a.solto(Mobilia.MATERIAL_DE_OBRA));
					if (i >= 0) {
						// os sacos de cimento empedrados (a pilha de 4 camadas, a de 2, o desfeito, o leque)
						a.variante[i] = Interiores4D.pesos(r, 30, 30, 25, 15);
					}
				}
				case 4 -> a.corrida(Mobilia.PRATELEIRA_DE_PAREDE, 1 + r.nextInt(2));
				case 5 -> a.solto(Mobilia.PNEU_SOLTO);
				default -> {
					if (!a.canto(Mobilia.CAIXA_DE_PAPELAO)) {
						a.solto(Mobilia.CAIXA_DE_PAPELAO);
					}
				}
			}
		}
	}

	// ============================================================================================ o pós-passe da casa

	/** O pós-passe da casa da 4D no cômodo (com o sorteio da casa da 4D): a gaveta e os cacos. */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Arranjo q, Interiores.Cena cena) {
		SplittableRandom r = q.r;
		Ambiente am = s.ambiente;
		int n = s.c.tamanho();
		switch (am) {
			case QUARTO -> gaveta(s, q, GAVETA_NO_QUARTO, Mobilia.GUARDA_ROUPA, Mobilia.CRIADO_MUDO);
			case COZINHA -> {
				if (r.nextDouble() < GAVETA_NA_COZINHA && !gaveta(s, q, 1, Mobilia.ARMARIO_DE_COZINHA)) {
					Mobilia.Estado e = Interiores4D.gastoOuInteiro(q);
					int v = varianteDaGaveta(r, false);
					if (Interiores4D.soltoPerto(s, q, Mobilia.GAVETA_NO_CHAO, e, v, Interiores4D.celulasDe(s, Mobilia.PIA_DE_COZINHA,
							Mobilia.ARMARIO_DE_COZINHA, Mobilia.FOGAO), 1) == null) {
						Interiores4D.solto(s, q, Mobilia.GAVETA_NO_CHAO, e, v);
					}
				}
				if (r.nextDouble() < CACOS) {
					cacos(s, q, false, Mobilia.PIA_DE_COZINHA, Mobilia.ARMARIO_DE_COZINHA, Mobilia.FOGAO, Mobilia.MESA_DE_JANTAR);
				}
			}
			case ESCRITORIO -> gaveta(s, q, GAVETA_NO_ESCRITORIO, Mobilia.ARQUIVO_DE_ACO, Mobilia.GAVETEIRO);
			case SALA -> {
				if (n >= 6 && r.nextDouble() < GAVETA_NA_SALA) {
					Interiores4D.solto(s, q, Mobilia.GAVETA_NO_CHAO, Interiores4D.gastoOuInteiro(q), varianteDaGaveta(r, false));
				}
			}
			case RESTAURANTE -> {
				if (r.nextDouble() < CACOS) {
					cacos(s, q, false, Mobilia.MESA_DE_RESTAURANTE, Mobilia.BALCAO, Mobilia.FOGAO_INDUSTRIAL);
				}
			}
			case BAR -> {
				if (r.nextDouble() < CACOS) {
					cacos(s, q, true, Mobilia.BALCAO, Mobilia.BALCAO_COM_CAIXA, Mobilia.MESA_DE_BAR);
				}
			}
			default -> {
			}
		}
	}

	/** A variante da gaveta: de boca para baixo, de lado com a roupa saindo (no quarto), duas empilhadas tortas, a clara; a de aço à parte. */
	private static int varianteDaGaveta(SplittableRandom r, boolean doQuarto) {
		return new int[] {0, 1, 2, 4}[Interiores4D.pesos(r, 30, doQuarto ? 30 : 8, 20, 22)];
	}

	/**
	 * A GAVETA ARRANCADA na frente de um móvel de gaveta ABERTO do cômodo (os 'moveis'; a célula da frente dele livre), na chance dada; a do
	 * arquivo de aço e do gaveteiro é a de aço com as pastas.
	 */
	private static boolean gaveta(Interiores.Sala s, Interiores.Arranjo q, double chance, Mobilia... moveis) {
		List<Integer> abertos = new ArrayList<>();
		for (int i : Interiores4D.celulasDe(s, moveis)) {
			if (s.a.estado[i] == Mobilia.Estado.ABERTO && !s.a.pes[i]) {
				abertos.add(i);
			}
		}
		if (abertos.isEmpty() || q.r.nextDouble() >= chance) {
			return false;
		}
		for (int t = 0; t < 3 && !abertos.isEmpty(); t++) {
			int i = abertos.remove(q.r.nextInt(abertos.size()));
			Mobilia m = s.a.ocupa[i];
			int rumo = s.a.rumo[i];
			int x = i % s.w + Comodos.DX[rumo];
			int z = i / s.w + Comodos.DZ[rumo];
			boolean deAco = m == Mobilia.ARQUIVO_DE_ACO || m == Mobilia.GAVETEIRO;
			int v = deAco ? 3 : varianteDaGaveta(q.r, s.ambiente == Ambiente.QUARTO);
			if (s.c.contem(x, z) && Interiores4D.por(s, q, x, z, Mobilia.GAVETA_NO_CHAO, q.r.nextInt(4), Interiores4D.gastoOuInteiro(q), v)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * OS CACOS DE LOUÇA perto de um dos 'perto' (a pia, o armário, o balcão, a mesa; a até 2 células), senão soltos: o prato em leque (o azul,
	 * o verde), a xícara e os cacos (de pé, deitada), o copo americano (no bar, quase sempre), a pilha de 3 escorregada.
	 */
	private static void cacos(Interiores.Sala s, Interiores.Arranjo q, boolean bar, Mobilia... perto) {
		int v = bar ? new int[] {2, 1, 0, 3}[Interiores4D.pesos(q.r, 55, 15, 15, 15)]
				: Interiores4D.pesos(q.r, 22, 18, 18, 14, 16, 12);
		Mobilia.Estado e = Interiores4D.gastoOuInteiro(q);
		if (Interiores4D.soltoPerto(s, q, Mobilia.CACOS_DE_LOUCA, e, v, Interiores4D.celulasDe(s, perto), 2) == null) {
			Interiores4D.solto(s, q, Mobilia.CACOS_DE_LOUCA, e, v);
		}
	}
}
