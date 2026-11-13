package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;

/**
 * O COMÉRCIO DA 4D (a decoração parte 3, a onda 4, a frente 4D, 13/11/2026; a lista §3.12; as fichas CO 5, 9, 11, 12, 15, 18, 19, 20, 21 e
 * LA 24; ⚑ os números são proposta do agente, para o dono julgar nas fotos), no pós-passe da 4D (Interiores4D.parteTres), com o sorteio do
 * comércio da 4D no cômodo e a regra do mundo no pôr (Interiores4D.por: o pôr da 4A). Nada aceso, nada molhado: a chopeira, a cafeteira e a
 * moenda secas; a tinta é crosta; a coifa e o fogão só com a fuligem velha.
 * <ul>
 * <li>OS CARRINHOS ENCAIXADOS (CO 5, a variante do carrinho de compras de hoje): a fila na parede junto da entrada do salão do mercado
 * (45%; a segunda nos de 200 ou mais, metade), de 1 a 3 blocos (a fila de 3, a de 2 com o vão, a torta), tombada ainda encaixada em 12%;
 * e o carrinho solto das receitas trocado no lugar (30%: com as compras, sem uma roda, amassado). Nunca no mercado saqueado da 1D (ele
 * fica igual) nem na vendinha;</li>
 * <li>O TRILHO DE GANCHOS (CO 9): na parede do fundo de 70% dos açougues (o segundo em 35% dos de 30 ou mais), vazio, sem carne; os
 * ganchos caídos no chão (a variante do chão, encostada);</li>
 * <li>O EXPOSITOR DE PÃES (CO 11): atrás do balcão de 78% das padarias (o que a define: até o teto de 80%; de 1 a 3, lado a lado na
 * parede) e de 12% das vendinhas e das lanchonetes;</li>
 * <li>O CARRINHO DE ASSADEIRAS (CO 12): perto do forno de 60% das padarias, perto do fogão de 15% das cozinhas do restaurante (o cômodo do
 * restaurante com o fogão industrial: a ficha) e com as bandejas do bandejão em 35% dos refeitórios (o do presídio aqui; o da base e o da
 * indústria pelos ganchos deles: noRefeitorio);</li>
 * <li>AS LATAS DE TINTA (CO 15): em 80% das lojas de material de construção (o que as define), junto das prateleiras, e em 15% dos cômodos
 * da obra (a ficha: os andares do esqueleto); a garagem é da Casa4D;</li>
 * <li>A BANCADA DE INOX (CO 19): ao lado do fogão de 50% das cozinhas do restaurante; perto do fogão ou atrás do balcão de 30% das
 * lanchonetes; perto do forno de 60% das padarias; no fundo de 50% dos açougues;</li>
 * <li>A COIFA (CO 20): em cima de 55% dos fogões industriais do restaurante, presa na parede atrás dele no bloco debaixo do teto (a base 2,
 * a parede no alto: o Sala.naParedeAlta e o Mobiliar.porNaParedeAlta; só com o teto a 3 do piso; o rumo do fogão), e caída no chão ao lado
 * do fogão em 15% delas;</li>
 * <li>A MOENDA DE CANA (LA 24): uma em 50% das feiras (a ficha), solta;</li>
 * <li>A CHOPEIRA E A CAFETEIRA NO BALCÃO (CO 21, as variantes 4 a 7 do balcão): um balcão liso (a variante 0) troca no lugar; a meta é a da ficha
 * por cômodo (35% dos bares com a chopeira, 50% das padarias e 25% das lanchonetes com a máquina de café), e como nem todo cômodo tem o
 * liso, a chance vai pelo cômodo que o tem (70%, 90% e 55%); as outras variantes (a estufa, o baleiro, a recepção) ficam;</li>
 * <li>AS ROUPAS NO CHÃO (CO 18): em 35% das lojas de roupa, 15% dos quartos (metade na frente do guarda-roupa aberto: o
 * monte encostado) e 20% das lavanderias.</li>
 * </ul>
 */
public final class Comercio4D {
	/** Os ambientes de cada item novo do comércio da 4D (a complementaridade: o Frente4DTest reprova o item fora da lista dele). */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.ofEntries(
			Map.entry(Mobilia.TRILHO_DE_GANCHOS, EnumSet.of(Ambiente.ACOUGUE)),
			Map.entry(Mobilia.EXPOSITOR_DE_PAES, EnumSet.of(Ambiente.PADARIA, Ambiente.VENDINHA, Ambiente.LANCHONETE)),
			Map.entry(Mobilia.CARRINHO_DE_ASSADEIRAS, EnumSet.of(Ambiente.PADARIA, Ambiente.RESTAURANTE, Ambiente.REFEITORIO)),
			Map.entry(Mobilia.LATAS_DE_TINTA, EnumSet.of(Ambiente.MATERIAL_DE_CONSTRUCAO, Ambiente.OBRA)),
			Map.entry(Mobilia.BANCADA_DE_INOX, EnumSet.of(Ambiente.RESTAURANTE, Ambiente.LANCHONETE, Ambiente.PADARIA, Ambiente.ACOUGUE)),
			Map.entry(Mobilia.COIFA, EnumSet.of(Ambiente.RESTAURANTE)),
			Map.entry(Mobilia.MOENDA_DE_CANA, EnumSet.of(Ambiente.FEIRA)),
			Map.entry(Mobilia.ROUPAS_NO_CHAO, EnumSet.of(Ambiente.LOJA_DE_ROUPA, Ambiente.QUARTO, Ambiente.LAVANDERIA)));

	// ---------------------------------------------------------------------------------------- as chances (⚑ proposta do agente)
	static final double FILA_NO_MERCADO = 0.45;
	static final double SEGUNDA_FILA = 0.50;
	static final double FILA_TOMBADA = 0.12;
	/** Os carrinhos soltos das receitas trocados no lugar: em 55% dos salões, cada um em 45% (~25% dos carrinhos: a ficha). */
	static final double SALAO_COM_SOLTOS = 0.55;
	static final double SOLTO_TROCADO = 0.45;
	static final double TRILHO_NO_ACOUGUE = 0.70;
	static final double SEGUNDO_TRILHO = 0.35;
	static final double EXPOSITOR_NA_PADARIA = 0.78;
	static final double EXPOSITOR_FORA = 0.12;
	static final double ASSADEIRAS_NA_PADARIA = 0.60;
	static final double ASSADEIRAS_NA_COZINHA = 0.15;
	static final double ASSADEIRAS_NO_REFEITORIO = 0.35;
	/** O que define o lugar fica até o teto de 80% (a medida passa da chance pelo sorteio: a chance fica abaixo). */
	static final double LATAS_NO_MATERIAL = 0.75;
	static final double LATAS_NA_OBRA = 0.15;
	static final double BANCADA_NA_COZINHA = 0.50;
	static final double BANCADA_NA_LANCHONETE = 0.30;
	static final double BANCADA_NA_PADARIA = 0.60;
	static final double BANCADA_NO_ACOUGUE = 0.50;
	static final double COIFA_NO_FOGAO = 0.55;
	static final double COIFA_CAIDA = 0.15;
	static final double MOENDA_NA_FEIRA = 0.50;
	/**
	 * A chopeira e a cafeteira: a troca só num balcão liso (a variante 0; a estufa, o baleiro e a recepção ficam), que nem todo cômodo tem: a
	 * chance é pelo cômodo COM o balcão liso, para a medida por cômodo ficar perto da lista (35% dos bares, 50% das padarias, 25% das
	 * lanchonetes; a padaria da 3D tem poucos lisos: o medido vale).
	 */
	static final double CHOPEIRA_NO_BAR = 0.70;
	static final double CAFE_NA_PADARIA = 0.90;
	static final double CAFE_NA_LANCHONETE = 0.55;
	/** As roupas na loja de roupa (a ficha dá 80% na loja saqueada, que não existe no código: a loja de rua não é saqueada). */
	static final double ROUPAS_NA_LOJA = 0.35;
	static final double ROUPAS_NO_QUARTO = 0.15;
	static final double ROUPAS_NA_LAVANDERIA = 0.20;
	static final double NO_GUARDA_ROUPA = 0.50;

	private Comercio4D() {
	}

	// ============================================================================================ o pós-passe

	/** O pós-passe do comércio da 4D no cômodo (com o sorteio do comércio da 4D): cada item nos lugares da lista dele. */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Arranjo q, Interiores.Cena cena) {
		SplittableRandom r = q.r;
		int n = s.c.tamanho();
		switch (s.ambiente) {
			case MERCADO -> {
				if (n >= 25 && cena != Interiores.Cena.MERCADO_SAQUEADO) {
					carrinhos(s, q, n);
				}
			}
			case ACOUGUE -> {
				if (r.nextDouble() < TRILHO_NO_ACOUGUE) {
					trilho(s, q);
					if (n >= 30 && r.nextDouble() < SEGUNDO_TRILHO) {
						trilho(s, q);
					}
				}
				if (r.nextDouble() < BANCADA_NO_ACOUGUE) {
					bancada(s, q, List.of(), true);
				}
			}
			case PADARIA -> {
				if (r.nextDouble() < EXPOSITOR_NA_PADARIA) {
					expositores(s, q, 1 + (n >= 15 && r.nextDouble() < 0.5 ? 1 : 0) + (n >= 30 && r.nextDouble() < 0.25 ? 1 : 0));
				}
				List<Integer> forno = Interiores4D.celulasDe(s, Mobilia.FORNO_DE_PADARIA);
				if (n >= 8 && r.nextDouble() < ASSADEIRAS_NA_PADARIA) {
					assadeiras(s, q, forno, false);
				}
				if (n >= 8 && r.nextDouble() < BANCADA_NA_PADARIA) {
					bancada(s, q, forno, false);
				}
				if (r.nextDouble() < CAFE_NA_PADARIA) {
					noBalcao(s, q, r.nextDouble() < 0.65 ? 6 : 7);
				}
			}
			case VENDINHA -> {
				if (n >= 8 && r.nextDouble() < EXPOSITOR_FORA) {
					expositores(s, q, 1);
				}
			}
			case LANCHONETE -> {
				if (n >= 8 && r.nextDouble() < EXPOSITOR_FORA) {
					expositores(s, q, 1);
				}
				if (r.nextDouble() < BANCADA_NA_LANCHONETE) {
					bancada(s, q, Interiores4D.celulasDe(s, Mobilia.FOGAO_INDUSTRIAL), false);
				}
				if (r.nextDouble() < CAFE_NA_LANCHONETE) {
					noBalcao(s, q, r.nextDouble() < 0.65 ? 6 : 7);
				}
			}
			case BAR -> {
				if (r.nextDouble() < CHOPEIRA_NO_BAR) {
					noBalcao(s, q, r.nextDouble() < 0.7 ? 4 : 5);
				}
			}
			case RESTAURANTE -> {
				// a cozinha do restaurante: o cômodo com o fogão industrial (a cozinha do fundo e o salão que tem o fogão na corrida)
				List<Integer> fogoes = Interiores4D.celulasDe(s, Mobilia.FOGAO_INDUSTRIAL);
				if (!fogoes.isEmpty()) {
					// o carrinho antes da bancada (o mais raro primeiro: a densidade do mundo deixa um ou dois a mais por cômodo)
					if (r.nextDouble() < ASSADEIRAS_NA_COZINHA) {
						assadeiras(s, q, fogoes, false);
					}
					if (r.nextDouble() < BANCADA_NA_COZINHA) {
						bancada(s, q, fogoes, false);
					}
					for (int i : fogoes) {
						if (r.nextDouble() < COIFA_NO_FOGAO) {
							coifa(s, q, i);
						}
					}
				}
			}
			case MATERIAL_DE_CONSTRUCAO -> {
				if (r.nextDouble() < LATAS_NO_MATERIAL) {
					latas(s, q, 1 + (n >= 20 ? 1 : 0) + (n >= 40 && r.nextDouble() < 0.5 ? 1 : 0), true);
				}
			}
			case OBRA -> {
				if (n >= 6 && r.nextDouble() < LATAS_NA_OBRA) {
					latas(s, q, 1, false);
				}
			}
			case FEIRA -> {
				if (n >= 10 && r.nextDouble() < MOENDA_NA_FEIRA) {
					Interiores4D.solto(s, q, Mobilia.MOENDA_DE_CANA, Interiores4D.gastoOuInteiro(q), varianteDaMoenda(r));
				}
			}
			case LOJA_DE_ROUPA -> {
				if (r.nextDouble() < ROUPAS_NA_LOJA) {
					for (int k = 1 + (n >= 12 ? r.nextInt(2) : 0); k > 0; k--) {
						roupasSoltas(s, q);
					}
				}
			}
			case QUARTO -> {
				if (r.nextDouble() < ROUPAS_NO_QUARTO) {
					if (r.nextDouble() >= NO_GUARDA_ROUPA || !roupasNoGuardaRoupa(s, q)) {
						roupasSoltas(s, q);
					}
				}
			}
			case LAVANDERIA -> {
				if (r.nextDouble() < ROUPAS_NA_LAVANDERIA) {
					roupasSoltas(s, q);
				}
			}
			case REFEITORIO -> {
				if (p.tipo() == Predio.Tipo.PRESIDIO) {
					noRefeitorio(s, q, s.v, Set.of());
				}
			}
			default -> {
			}
		}
	}

	// ============================================================================================ os carrinhos encaixados

	/**
	 * OS CARRINHOS DO MERCADO: a fila encaixada na parede junto da entrada (de 1 a 3 blocos lado a lado: o de dentro é a fila de 3, a ponta
	 * é a de 2 com o vão ou a torta; tombada, ainda encaixada, inteira de uma vez) e os carrinhos soltos das receitas trocados no lugar.
	 */
	private static void carrinhos(Interiores.Sala s, Interiores.Arranjo q, int n) {
		SplittableRandom r = q.r;
		// os soltos das receitas (a variante 0 de hoje), trocados no lugar: com as compras, sem uma roda, amassado
		boolean soltos = r.nextDouble() < SALAO_COM_SOLTOS;
		for (int i : Interiores4D.celulasDe(s, Mobilia.CARRINHO_DE_COMPRAS)) {
			if (soltos && s.a.variante[i] == 0 && r.nextDouble() < SOLTO_TROCADO) {
				s.a.variante[i] = Interiores4D.pesos(r, 0, 0, 0, 0, 50, 25, 25);
			}
		}
		if (r.nextDouble() < FILA_NO_MERCADO) {
			fila(s, q);
			if (n >= 200 && r.nextDouble() < SEGUNDA_FILA) {
				fila(s, q);
			}
		}
	}

	/** Uma fila de carrinhos encaixados na parede, a até 4 passos da entrada (senão em qualquer parede). */
	private static void fila(Interiores.Sala s, Interiores.Arranjo q) {
		SplittableRandom r = q.r;
		int blocos = Interiores4D.pesos(r, 0, 35, 40, 25);
		boolean tombada = r.nextDouble() < FILA_TOMBADA;
		Mobilia.Estado e = tombada ? Mobilia.Estado.TOMBADO : Interiores4D.gastoOuInteiro(q);
		// a ponta da fila: a de 2 com o vão (40%), a torta (25%), ou a de 3 (35%)
		int ponta = Interiores4D.pesos(r, 0, 35, 40, 25);
		int[] posto = Interiores4D.encostado(s, q, Mobilia.CARRINHO_DE_COMPRAS, e, blocos == 1 ? ponta : 1, 4);
		if (posto == null || blocos == 1) {
			return;
		}
		Interiores4D.aoLongo(s, q, posto, Mobilia.CARRINHO_DE_COMPRAS, blocos - 1, e, k -> k == blocos - 1 ? ponta : 1);
	}

	// ============================================================================================ o açougue, a padaria, a cozinha

	/** O TRILHO DE GANCHOS na parede do fundo (os ganchos caídos no chão: a variante do chão, encostada). */
	private static void trilho(Interiores.Sala s, Interiores.Arranjo q) {
		int v = Interiores4D.pesos(q.r, 25, 15, 18, 14, 12, 8, 8);
		Mobilia.Estado e = Interiores4D.gastoOuInteiro(q);
		if (Mobilia.TRILHO_DE_GANCHOS.noChaoNaVariante(v)) {
			Interiores4D.encostadoPerto(s, q, Mobilia.TRILHO_DE_GANCHOS, e, v, List.of(), 0, fundo(q));
			return;
		}
		Interiores4D.naParedeDoFundo(s, q, Mobilia.TRILHO_DE_GANCHOS, e, v);
	}

	/** A distância da entrada a partir da qual é o fundo do cômodo (a metade da maior). */
	private static int fundo(Interiores.Arranjo q) {
		int longe = 0;
		for (int i : q.c.celulas) {
			longe = Math.max(longe, q.distancias()[i]);
		}
		return Math.max(2, longe / 2);
	}

	/** As células dos balcões do cômodo (o liso, o com a caixa, o refrigerado, o de vidro). */
	private static List<Integer> balcoes(Interiores.Sala s) {
		return Interiores4D.celulasDe(s, Mobilia.BALCAO, Mobilia.BALCAO_COM_CAIXA, Mobilia.BALCAO_REFRIGERADO, Mobilia.BALCAO_DE_VIDRO);
	}

	/**
	 * OS EXPOSITORES DE PÃES atrás do balcão (na parede a até 2 de um balcão, a 3 ou mais passos da entrada; senão numa parede do fundo), de
	 * 1 a 3 lado a lado: os três cestos, um faltando, o cesto caído; tombado (8%, mais no prédio destruído).
	 */
	private static void expositores(Interiores.Sala s, Interiores.Arranjo q, int quantos) {
		SplittableRandom r = q.r;
		Mobilia.Estado e = Interiores4D.tombadoOu(q, 0.08);
		int v = Interiores4D.pesos(r, 55, 25, 20);
		Mobilia m = Mobilia.EXPOSITOR_DE_PAES;
		int[] posto = Interiores4D.encostadoPerto(s, q, m, e, v, balcoes(s), 2, 3);
		if (posto == null) {
			posto = Interiores4D.encostadoPerto(s, q, m, e, v, List.of(), 0, fundo(q));
		}
		if (posto == null) {
			posto = Interiores4D.encostado(s, q, m, e, v, -1);
		}
		if (posto == null) {
			// o cômodo cheio (a densidade do mundo): o expositor no lugar de uma prateleira de parede (a mesma parede, o mesmo rumo: a prateleira
			// dos biscoitos vira a dos pães; a mais longe da entrada)
			posto = noLugarDaPrateleira(s, q, e, v);
		}
		if (posto == null || quantos <= 1) {
			return;
		}
		Interiores4D.aoLongo(s, q, posto, m, quantos - 1, e == Mobilia.Estado.TOMBADO ? Interiores4D.gastoOuInteiro(q) : e,
				k -> Interiores4D.pesos(r, 55, 25, 20));
	}

	/**
	 * O EXPOSITOR NO LUGAR DA PRATELEIRA DE PAREDE (o cômodo cheio: a troca no lugar, o mesmo rumo; a densidade não muda): a prateleira mais
	 * longe da entrada (fora das emprestadas). O estado é o do expositor. Devolve {x, z, rumo}, ou null.
	 */
	static int[] noLugarDaPrateleira(Interiores.Sala s, Interiores.Arranjo q, Mobilia.Estado e, int v) {
		int[] dist = q.distancias();
		int melhor = -1;
		for (int i : Interiores4D.celulasDe(s, Mobilia.PRATELEIRA_DE_PAREDE)) {
			if (melhor < 0 || dist[i] > dist[melhor]) {
				melhor = i;
			}
		}
		if (melhor < 0) {
			return null;
		}
		s.a.ocupa[melhor] = Mobilia.EXPOSITOR_DE_PAES;
		s.a.estado[melhor] = e;
		s.a.variante[melhor] = v;
		return new int[] {melhor % s.w, melhor / s.w, s.a.rumo[melhor]};
	}

	/**
	 * O CARRINHO DE ASSADEIRAS perto dos 'alvos' (o forno da padaria, o fogão da cozinha), encostado: cheio, metade, vazio, tombado com as
	 * assadeiras em leque, adernado sem uma roda; ou, no refeitório ('bandejas'), com as bandejas do bandejão (cheio, metade, tombado).
	 */
	private static void assadeiras(Interiores.Sala s, Interiores.Arranjo q, List<Integer> alvos, boolean bandejas) {
		int v = bandejas ? varianteDoBandejao(q.r) : Interiores4D.pesos(q.r, 30, 22, 14, 17, 17);
		Mobilia.Estado e = Interiores4D.gastoOuInteiro(q);
		Mobilia m = Mobilia.CARRINHO_DE_ASSADEIRAS;
		// o tombado em leque e o adernado avançam na célula da frente: sem ela livre, o de pé (o cheio, a metade, as bandejas cheias)
		for (int vez = 0; vez < 2; vez++) {
			int var = vez == 0 ? v : bandejas ? 5 : q.r.nextInt(3);
			if (Interiores4D.encostadoPerto(s, q, m, e, var, alvos, alvos.isEmpty() ? 0 : 3, alvos.isEmpty() ? fundo(q) : -1) != null
					|| Interiores4D.encostado(s, q, m, e, var, -1) != null || !m.avancaNaFrente(v)) {
				return;
			}
		}
	}

	/** A variante do carrinho do bandejão: cheio de bandejas, metade, tombado com as bandejas, adernado. */
	static int varianteDoBandejao(SplittableRandom r) {
		return new int[] {5, 6, 7, 4}[Interiores4D.pesos(r, 45, 30, 12, 13)];
	}

	/**
	 * O CARRINHO DO BANDEJÃO no refeitório (o do presídio pelo pós-passe; o da base e o da indústria pelos ganchos deles, sem a sala): encostado
	 * perto do balcão do bandejão ou do fogão (senão numa parede qualquer), em 35% dos refeitórios de 8 ou mais.
	 */
	static void noRefeitorio(Interiores.Sala s, Interiores.Arranjo q, Volume v, Set<Integer> deParede) {
		if (q.c.tamanho() < 8 || q.r.nextDouble() >= ASSADEIRAS_NO_REFEITORIO) {
			return;
		}
		List<Integer> cozinha = new ArrayList<>();
		for (int i : q.c.celulas) {
			Mobilia m = s != null && s.emprestada[i] ? null : q.ocupa[i];
			if (m == Mobilia.BALCAO || m == Mobilia.FOGAO_INDUSTRIAL || m == Mobilia.CALDEIRAO_BASCULANTE) {
				cozinha.add(i);
			}
		}
		if (s != null) {
			assadeiras(s, q, cozinha, true);
			return;
		}
		int var = varianteDoBandejao(q.r);
		Mobilia.Estado e = Interiores4D.gastoOuInteiro(q);
		// sem a sala (a base, a indústria): os encostos do Arranjo, os mais perto da cozinha primeiro, com o pôr sem a sala
		List<int[]> lista = new ArrayList<>();
		for (int[] x : q.encostos(false)) {
			int perto = cozinha.isEmpty() ? 0 : Integer.MAX_VALUE;
			for (int a : cozinha) {
				perto = Math.min(perto, Math.max(Math.abs(a % q.w - x[0]), Math.abs(a / q.w - x[1])));
			}
			lista.add(new int[] {x[0], x[1], x[2], perto, q.r.nextInt(1 << 16)});
		}
		lista.sort((a, b) -> a[3] != b[3] ? Integer.compare(a[3], b[3]) : Integer.compare(a[4], b[4]));
		for (int t = 0; t < Math.min(10, lista.size()); t++) {
			int[] x = lista.get(t);
			if (Interiores4D.porSemSala(q, v, deParede, x[0], x[1], Mobilia.CARRINHO_DE_ASSADEIRAS, x[2], e, var)) {
				return;
			}
		}
	}

	/**
	 * A BANCADA DE INOX: ao lado de um dos 'alvos' na mesma parede (o fogão, o forno), senão encostada perto dele; sem alvos, atrás do balcão
	 * ou ('noFundo') no fundo do cômodo: com as panelas, vazia, com a tábua e o escorredor, a prateleira de baixo caída, a panela no chão (o
	 * gasto).
	 */
	private static void bancada(Interiores.Sala s, Interiores.Arranjo q, List<Integer> alvos, boolean noFundo) {
		int v = Interiores4D.pesos(q.r, 35, 20, 20, 12, 13);
		Mobilia.Estado e = v == 4 ? Mobilia.Estado.GASTO : Interiores4D.gastoOuInteiro(q);
		Mobilia m = Mobilia.BANCADA_DE_INOX;
		for (int i : alvos) {
			if (Interiores4D.aoLado(s, q, i, m, e, v, true) != null) {
				return;
			}
		}
		if (!alvos.isEmpty() && Interiores4D.encostadoPerto(s, q, m, e, v, alvos, 3, -1) != null) {
			return;
		}
		if (noFundo) {
			Interiores4D.encostadoPerto(s, q, m, e, v, List.of(), 0, fundo(q));
		} else {
			Interiores4D.encostadoPerto(s, q, m, e, v, balcoes(s), 3, 3);
		}
	}

	/**
	 * A COIFA em cima do fogão industrial da célula i: pendurada no teto (a base 1, o Sala.noTeto: o bloco debaixo do teto, com o teto a 3 do
	 * piso; o rumo do fogão, as costas na parede dele); caída no chão ao lado do fogão (15%: o tombado). Inteira, torta, sem os filtros, a
	 * gordura escorrida.
	 */
	private static void coifa(Interiores.Sala s, Interiores.Arranjo q, int i) {
		int v = Interiores4D.pesos(q.r, 45, 20, 15, 20);
		if (q.r.nextDouble() < COIFA_CAIDA) {
			Interiores4D.aoLado(s, q, i, Mobilia.COIFA, Mobilia.Estado.TOMBADO, v, false);
			return;
		}
		// no bloco debaixo do teto (o teto a 3 do piso: a boca a 28 px do chão, 12 acima do fogão), presa na parede atrás do fogão (a base 2:
		// o Sala.naParedeAlta; o mundo, o Mobiliar.porNaParedeAlta); o bloco de baixo livre de outro de parede (o modelo desce 4 px nele)
		int x = i % s.w;
		int z = i / s.w;
		if (s.c.teto[i] == 3 && !s.naParede[i] && !s.v.em(x, s.c.y + 1, z).solida() && s.naParedeAlta(i, Mobilia.COIFA, s.a.rumo[i], v, 2, q)) {
			s.naParede[i] = true;
		}
	}

	// ============================================================================================ as lojas, a obra, a feira

	/** AS LATAS DE TINTA: junto das prateleiras (na loja) ou numa parede, senão soltas; a variante pelos pesos da ficha. */
	private static void latas(Interiores.Sala s, Interiores.Arranjo q, int quantas, boolean daLoja) {
		List<Integer> prateleiras = daLoja ? Interiores4D.celulasDe(s, Mobilia.PRATELEIRA_DE_PAREDE, Mobilia.PRATELEIRA_PORTA_PALLET) : List.of();
		for (int k = 0; k < quantas; k++) {
			int v = Interiores4D.pesos(q.r, 15, 15, 20, 12, 12, 8, 8, 10);
			Mobilia.Estado e = Interiores4D.gastoOuInteiro(q);
			Mobilia m = Mobilia.LATAS_DE_TINTA;
			if (!prateleiras.isEmpty() && Interiores4D.encostadoPerto(s, q, m, e, v, prateleiras, 2, -1) != null) {
				continue;
			}
			if (q.r.nextDouble() < 0.6 ? Interiores4D.encostado(s, q, m, e, v, -1) == null : true) {
				Interiores4D.solto(s, q, m, e, v);
			}
		}
	}

	/** A variante da moenda: verde com o feixe, vermelha sem o motor, tombada, a manual, o bagaço; as cores e o motor sem padrão. */
	private static int varianteDaMoenda(SplittableRandom r) {
		return Interiores4D.pesos(r, 18, 15, 10, 14, 18, 13, 12);
	}

	/** A chopeira ou a máquina de café num balcão liso do cômodo (a variante 0: a estufa, o baleiro e a recepção ficam), trocada no lugar. */
	private static void noBalcao(Interiores.Sala s, Interiores.Arranjo q, int variante) {
		List<Integer> lisos = new ArrayList<>();
		for (int i : Interiores4D.celulasDe(s, Mobilia.BALCAO)) {
			if (s.a.variante[i] == 0) {
				lisos.add(i);
			}
		}
		if (!lisos.isEmpty()) {
			s.a.variante[lisos.get(q.r.nextInt(lisos.size()))] = variante;
		}
	}

	// ============================================================================================ as roupas

	/** AS ROUPAS NO CHÃO soltas: só os cabides, o monte com os cabides (quente ou frio), a blusa aberta, os cabides e a blusa. */
	private static void roupasSoltas(Interiores.Sala s, Interiores.Arranjo q) {
		int v = new int[] {0, 1, 2, 3, 5}[Interiores4D.pesos(q.r, 25, 20, 15, 20, 20)];
		Interiores4D.solto(s, q, Mobilia.ROUPAS_NO_CHAO, Interiores4D.gastoOuInteiro(q), v);
	}

	/** O MONTE ENCOSTADO no guarda-roupa aberto (o estado aberto da 1D): na célula da frente dele. Devolve se pôs. */
	private static boolean roupasNoGuardaRoupa(Interiores.Sala s, Interiores.Arranjo q) {
		for (int i : Interiores4D.celulasDe(s, Mobilia.GUARDA_ROUPA)) {
			if (s.a.estado[i] != Mobilia.Estado.ABERTO) {
				continue;
			}
			int rumo = s.a.rumo[i];
			int x = i % s.w + Comodos.DX[rumo];
			int z = i / s.w + Comodos.DZ[rumo];
			// o monte encostado no guarda-roupa: as costas para ele (o rumo dele)
			if (s.c.contem(x, z) && Interiores4D.por(s, q, x, z, Mobilia.ROUPAS_NO_CHAO, rumo, Interiores4D.gastoOuInteiro(q), 4)) {
				return true;
			}
		}
		return false;
	}
}
