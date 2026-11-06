package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;

/**
 * O COMÉRCIO DA 3D (a decoração parte 3, a onda 3, a frente 3D, 05/11/2026; a lista §3.12 e §3.13; as fichas CO 8, 10, 13, 17 e LA 22; ⚑ os
 * números são proposta do agente, para o dono julgar nas fotos):
 * <ul>
 * <li>AS CARAS NOVAS DA LOJA (◆, caras_novas_da_loja): em 12% das lojas de rua (caraNova, o dado próprio: as outras 88% não andam), o salão
 * do térreo vira a PADARIA (metade delas: a de esquina, com as banquetas e as mesas, ou a pequena de vila, com o forno de uma porta), o
 * AÇOUGUE (um quarto: o balcão refrigerado em fila de frente para a porta) ou o MATERIAL DE CONSTRUÇÃO (um quarto: as prateleiras, os
 * sacos de cimento, os tijolos, os carrinhos de mão); a sala é refeita (Interiores3D.refazer);</li>
 * <li>OS CANTOS DO MERCADO: o do açougue (o balcão refrigerado no lugar de 3 a 6 geladeiras do fundo, em 35% dos salões) e o da padaria (o
 * forno e a estufa no salão de 120 ou mais, em 25%);</li>
 * <li>O BALCÃO REFRIGERADO (CO 8) e o FORNO DE PADARIA (CO 10): os blocos novos, nas receitas e nos cantos;</li>
 * <li>O MANEQUIM DESMONTADO (CO 17): o tronco, a cabeça e o braço no chão da loja de roupa (30%) e do corredor do shopping (15%); o tronco
 * caído contra o vidro da vitrine;</li>
 * <li>AS CÉDULAS ESPALHADAS (LA 22): no cofre do banco (o pedaço ao ar: cofre, a exceção), no pé do caixa eletrônico, nos caixas, na agência
 * saqueada e em volta da caixa registradora arrombada (o desenho compartilhado da lista §4: a nota da 3C, com o número do valor);</li>
 * <li>O RASTRO DO MERCADO SAQUEADO na calçada da frente (o acréscimo: a 1D o deixou para a base 3).</li>
 * </ul>
 */
public final class Comercio3D {
	/** Os ambientes de cada item novo do comércio da 3D (a complementaridade: o Frente3DTest reprova o item fora da lista dele). */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.ofEntries(
			Map.entry(Mobilia.BALCAO_REFRIGERADO, EnumSet.of(Ambiente.PADARIA, Ambiente.ACOUGUE, Ambiente.MERCADO)),
			Map.entry(Mobilia.FORNO_DE_PADARIA, EnumSet.of(Ambiente.PADARIA, Ambiente.MERCADO)),
			Map.entry(Mobilia.MANEQUIM_DESMONTADO, EnumSet.of(Ambiente.LOJA_DE_ROUPA, Ambiente.SHOPPING)),
			Map.entry(Mobilia.CEDULAS_ESPALHADAS, EnumSet.of(Ambiente.COFRE, Ambiente.CAIXAS, Ambiente.AGENCIA, Ambiente.VENDINHA, Ambiente.MERCADO,
					Ambiente.FARMACIA, Ambiente.LOJA_DE_ROUPA, Ambiente.ELETRONICOS, Ambiente.BAR, Ambiente.RESTAURANTE, Ambiente.LANCHONETE,
					Ambiente.PRACA_DE_ALIMENTACAO, Ambiente.PADARIA, Ambiente.ACOUGUE, Ambiente.MATERIAL_DE_CONSTRUCAO)),
			Map.entry(Mobilia.CARRINHO_DE_MAO, EnumSet.of(Ambiente.MATERIAL_DE_CONSTRUCAO, Ambiente.FEIRA)),
			Map.entry(Mobilia.MATERIAL_DE_OBRA, EnumSet.of(Ambiente.MATERIAL_DE_CONSTRUCAO, Ambiente.DEPOSITO)),
			Map.entry(Mobilia.CHURRASQUEIRA, EnumSet.of(Ambiente.RESTAURANTE, Ambiente.BAR)));

	/** Os ambientes da caixa registradora com as notas em volta (o comércio e o banco). */
	static final Set<Ambiente> COM_NOTAS = ONDE.get(Mobilia.CEDULAS_ESPALHADAS);

	// ---------------------------------------------------------------------------------------- as chances (⚑ proposta do agente)
	/** As caras novas: 12% das lojas de rua (a padaria a metade, o açougue e o material de construção um quarto cada: 6, 3 e 3%). */
	static final double CARAS_NOVAS = 0.12;
	static final double FORNO_NA_PADARIA = 0.78;
	/** O açougue de bairro sem o balcão refrigerado e a loja de ferragem sem as pilhas (o teto de 80% do que define o lugar). */
	static final double ACOUGUE_SEM_REFRIGERADO = 0.30;
	static final double SEM_PILHAS = 0.25;
	static final double REFRIGERADO_NA_PADARIA = 0.30;
	/** A padaria de vila (a pequena e 30% das outras): o forno pequeno de uma porta e o balcão dos frios de um módulo só. */
	static final double PADARIA_DE_VILA = 0.30;
	static final double CANTO_DO_ACOUGUE = 0.35;
	static final double CANTO_DA_PADARIA = 0.25;
	static final double MANEQUIM_NA_LOJA = 0.36;
	static final double MANEQUIM_NO_SHOPPING = 0.15;
	static final double CEDULAS_NO_COFRE = 0.35;
	static final double CEDULAS_NO_CAIXA_ELETRONICO = 0.20;
	static final double CEDULAS_NOS_CAIXAS = 0.15;
	/** As notas soltas no chão da agência que não foi saqueada (a saqueada: espalhadas pelo salão). */
	static final double CEDULAS_NA_AGENCIA = 0.15;
	/** As notas em volta de cada caixa arrombada (a gaveta puxada, caída, a registradora arrancada; o caixa de mercado cortado). */
	static final double NOTAS_NA_ARROMBADA = 0.5;
	static final double CHURRASCARIA = 0.40;
	static final double CHURRASQUEIRA_NO_BAR = 0.40;
	static final double MATERIAL_NO_DEPOSITO = 0.12;
	/** Os carrinhos de mão na loja de material de construção (nenhum detalhe que não a define acima de 60%). */
	static final double CARRINHOS_NO_MATERIAL = 0.55;
	static final double CARRINHO_NA_FEIRA = 0.40;
	/** O rastro na calçada do mercado saqueado (a cena já é rara: 3% dos mercados). */
	static final double RASTRO = 0.85;
	static final long CHAVE_DA_CARA = 0x3DCA_0001L;
	static final long CHAVE_DO_RASTRO = 0x3DCA_0002L;

	private Comercio3D() {
	}

	// ============================================================================================ as caras novas da loja

	/** A cara nova da loja (a padaria, o açougue, o material de construção), ou null (as 88% de antes; fora da loja e da 3D, nunca). */
	public static Ambiente caraNova(Predio p) {
		if (!RegraDa3D.ativa() || p.tipo() != Predio.Tipo.LOJA || Interiores3D.dado(p.semente(), CHAVE_DA_CARA) >= CARAS_NOVAS) {
			return null;
		}
		double u = Interiores3D.dado(p.semente(), CHAVE_DA_CARA + 1);
		return u < 0.5 ? Ambiente.PADARIA : u < 0.75 ? Ambiente.ACOUGUE : Ambiente.MATERIAL_DE_CONSTRUCAO;
	}

	/** O salão da loja (o maior cômodo do térreo com a cara; a casa do dono em cima não), ou -1. */
	static int salaoDaLoja(Predio p, List<Comodo> comodos, Ambiente[] base) {
		int melhor = -1;
		for (int k = 0; k < comodos.size(); k++) {
			Comodo c = comodos.get(k);
			if (c.y != 1 || c.tamanho() < 6 || base[k] == Ambiente.NENHUM || base[k].aoArDa3D() || base[k].daCasa()) {
				continue;
			}
			if (melhor < 0 || c.tamanho() > comodos.get(melhor).tamanho()) {
				melhor = k;
			}
		}
		return melhor;
	}

	// ============================================================================================ as receitas

	/** A receita do cômodo do comércio da 3D (as caras novas; o cofre). */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
		switch (amb) {
			case PADARIA -> padaria(a, n);
			case ACOUGUE -> acougue(a, n);
			case MATERIAL_DE_CONSTRUCAO -> materialDeConstrucao(a, n);
			case COFRE -> cofreDoBanco(a, n);
			default -> {
			}
		}
	}

	/** A variante do forno: a padaria pequena (a de vila) tem o forno de uma porta; a grande, o de três portas. */
	private static int varianteDoForno(SplittableRandom r, boolean pequeno) {
		double u = r.nextDouble();
		if (pequeno) {
			return u < 0.75 ? 4 : 5;
		}
		return u < 0.55 ? 0 : u < 0.75 ? 1 : u < 0.9 ? 2 : 3;
	}

	/**
	 * A PADARIA: o balcão a 2 da entrada com a caixa e a estufa de salgados (60% dos balcões lisos) ou o baleiro, as banquetas na de esquina
	 * (60%); o FORNO DE LASTRO no fundo (85%: o que a define; a pequena de vila, de menos de 20 células, o de uma porta; a grande, às vezes dois
	 * lado a lado), o BALCÃO REFRIGERADO dos frios (30%), a geladeira de bebidas, a prateleira dos biscoitos, as mesinhas da de esquina, os
	 * engradados.
	 */
	static void padaria(Interiores.Arranjo a, int n) {
		SplittableRandom r = a.r;
		if (n < 8) {
			int[] f = a.corrida(Mobilia.FORNO_DE_PADARIA, 1);
			if (f != null) {
				a.variante[f[1] * a.w + f[0]] = varianteDoForno(r, true);
			}
			a.canto(Mobilia.ENGRADADOS);
			return;
		}
		boolean pequena = n < 20;
		boolean deVila = pequena || r.nextDouble() < PADARIA_DE_VILA;
		List<int[]> balcao = a.balcao(2, 2 + r.nextInt(2), Mobilia.BALCAO_COM_CAIXA, Mobilia.BALCAO, false);
		for (int[] b : balcao) {
			int i = b[1] * a.w + b[0];
			if (a.ocupa[i] == Mobilia.BALCAO) {
				double u = r.nextDouble();
				a.variante[i] = u < 0.6 ? 1 : u < 0.8 ? 2 : 0;
			}
		}
		if (!pequena) {
			a.banquetas(balcao, Mobilia.BANQUINHO, 0.6);
		}
		if (r.nextDouble() < FORNO_NA_PADARIA) {
			int[] f = a.longeDaFrente(Mobilia.FORNO_DE_PADARIA);
			if (f == null) {
				f = a.corrida(Mobilia.FORNO_DE_PADARIA, 1);
			}
			if (f != null) {
				a.variante[f[1] * a.w + f[0]] = varianteDoForno(r, deVila);
				if (!deVila && r.nextDouble() < 0.3) {
					int lado = (f[2] + 1) & 3;
					int x = f[0] + Comodos.DX[lado];
					int z = f[1] + Comodos.DZ[lado];
					if (a.c.contem(x, z) && (a.c.paredes[z * a.w + x] & (1 << ((f[2] + 2) & 3))) != 0 && a.por(x, z, Mobilia.FORNO_DE_PADARIA, f[2])) {
						a.variante[z * a.w + x] = varianteDoForno(r, false);
					}
				}
			}
		}
		if (r.nextDouble() < REFRIGERADO_NA_PADARIA) {
			refrigeradoNaParede(a, deVila ? 1 : 2 + r.nextInt(2));
		}
		a.corrida(Mobilia.GELADEIRA_DE_BEBIDAS, 1 + r.nextInt(2));
		a.corrida(Mobilia.PRATELEIRA_DE_PAREDE, 1 + r.nextInt(2));
		if (!pequena) {
			for (int k = Math.max(1, n / 25); k > 0; k--) {
				a.mesaComCadeiras(Mobilia.MESA_DE_LANCHONETE, Mobilia.CADEIRA_DE_PLASTICO, 0.5);
			}
		}
		if (r.nextDouble() < 0.5) {
			a.canto(Mobilia.ENGRADADOS);
		}
		if (r.nextDouble() < 0.3) {
			a.solto(Mobilia.LIXO_ESPALHADO);
		}
	}

	/**
	 * O AÇOUGUE: o BALCÃO REFRIGERADO em fila (de 3 a 5 módulos emendados) a 2 ou 3 da entrada, virado para ela (o que o define: todo
	 * açougue), com as chapas nas pontas; a caixa na ponta da fila (ou num balcão com caixa perto da porta); atrás, a bancada de corte na
	 * parede do fundo, o freezer, a geladeira, os engradados.
	 */
	static void acougue(Interiores.Arranjo a, int n) {
		SplittableRandom r = a.r;
		if (n < 8) {
			refrigeradoNaParede(a, 2);
			a.corrida(Mobilia.FREEZER_HORIZONTAL, 1);
			return;
		}
		// o açougue de bairro (25%: sem o balcão refrigerado, o teto de 80% do que define o lugar): o balcão de vidro com a caixa e os freezers
		if (r.nextDouble() < ACOUGUE_SEM_REFRIGERADO) {
			a.balcao(2, 2 + r.nextInt(2), Mobilia.BALCAO_COM_CAIXA, Mobilia.BALCAO_DE_VIDRO, false);
			a.corrida(Mobilia.FREEZER_HORIZONTAL, 2 + r.nextInt(2));
			a.corrida(Mobilia.GELADEIRA_DE_BEBIDAS, 1);
			a.canto(Mobilia.ENGRADADOS);
			return;
		}
		List<int[]> fila = a.balcao(2 + (n > 30 ? 1 : 0), 3 + r.nextInt(3), Mobilia.BALCAO_REFRIGERADO, Mobilia.BALCAO_REFRIGERADO, false);
		if (fila.isEmpty()) {
			refrigeradoNaParede(a, 3);
		} else {
			pontas(a, fila, estadoDoRefrigerado(r));
			// a caixa na ponta da fila (ao lado do último módulo, no mesmo rumo), senão perto da porta
			int f0 = fila.get(0)[2];
			boolean caixa = false;
			for (int k = 0; k < fila.size() && !caixa; k++) {
				int[] e = fila.get(k);
				for (int lado : new int[] {(f0 + 1) & 3, (f0 + 3) & 3}) {
					if (!caixa && a.por(e[0] + Comodos.DX[lado], e[1] + Comodos.DZ[lado], Mobilia.BALCAO_COM_CAIXA, e[2])) {
						caixa = true;
					}
				}
			}
			if (!caixa) {
				a.balcao(2, 1, Mobilia.BALCAO_COM_CAIXA, Mobilia.BALCAO, false);
			}
			// a fila mudou de vizinhos (a caixa na ponta): as chapas de novo
			pontas(a, fila, a.variante[fila.get(0)[1] * a.w + fila.get(0)[0]] / 4);
		}
		int[] bancada = a.longeDaFrente(Mobilia.BALCAO);
		if (bancada != null) {
			a.continuar(bancada, Mobilia.BALCAO, 1 + r.nextInt(2));
		}
		a.corrida(Mobilia.FREEZER_HORIZONTAL, 1 + r.nextInt(2));
		a.corrida(Mobilia.GELADEIRA_DE_BEBIDAS, 1);
		if (r.nextDouble() < 0.4) {
			a.canto(Mobilia.ENGRADADOS);
		}
		if (r.nextDouble() < 0.3) {
			a.solto(Mobilia.LIXO_ESPALHADO);
		}
	}

	/**
	 * O MATERIAL DE CONSTRUÇÃO: o balcão com a caixa a 2 da entrada; as prateleiras de parede (as ferramentas, as caixas) e a porta-pallet no
	 * de 20 ou mais; as PILHAS DE MATERIAL (os sacos de cimento empedrados, os tijolos, os blocos, as telhas, às vezes no pallet), soltas e
	 * nos cantos; os CARRINHOS DE MÃO (de pé, encostados de pé ou de cabeça para baixo na parede); os engradados e as caixas.
	 */
	static void materialDeConstrucao(Interiores.Arranjo a, int n) {
		SplittableRandom r = a.r;
		a.balcao(2, 2, Mobilia.BALCAO_COM_CAIXA, Mobilia.BALCAO, false);
		for (int k = 1 + n / 25; k > 0; k--) {
			a.corrida(Mobilia.PRATELEIRA_DE_PAREDE, 2 + r.nextInt(3));
		}
		if (n > 20) {
			a.corrida(Mobilia.PRATELEIRA_PORTA_PALLET, 2 + r.nextInt(2));
		}
		// a loja de ferragem (25%: sem as pilhas de material, o teto de 80% do que define o lugar): as prateleiras, os carrinhos e as caixas
		boolean ferragem = r.nextDouble() < SEM_PILHAS;
		for (int k = ferragem ? 0 : 2 + n / 15; k > 0; k--) {
			int v = Obra3D.varianteDoMaterial(r, true);
			boolean noCanto = k % 2 == 0;
			int i = Obra3D.novo(a, Mobilia.MATERIAL_DE_OBRA, () -> noCanto ? a.canto(Mobilia.MATERIAL_DE_OBRA) : a.solto(Mobilia.MATERIAL_DE_OBRA));
			if (i >= 0) {
				a.variante[i] = v;
			}
		}
		// os carrinhos de mão em parte das lojas (nenhum detalhe em todas)
		for (int k = r.nextDouble() < CARRINHOS_NO_MATERIAL ? 1 + r.nextInt(2) : 0; k > 0; k--) {
			Obra3D.carrinho(a, r, 0.5);
		}
		a.canto(Mobilia.ENGRADADOS);
		for (int k = r.nextInt(3); k > 0; k--) {
			a.solto(Mobilia.CAIXA_DE_PAPELAO);
		}
	}

	/** O estado do balcão refrigerado (o estado × 4 da variante): inteiro 45%, sem as bandejas 25%, estourado 15%, com a borracha 15%. */
	static int estadoDoRefrigerado(SplittableRandom r) {
		double u = r.nextDouble();
		return u < 0.45 ? 0 : u < 0.7 ? 1 : u < 0.85 ? 2 : 3;
	}

	/** O balcão refrigerado numa parede (a corrida de 'quantos'), com as pontas. */
	static void refrigeradoNaParede(Interiores.Arranjo a, int quantos) {
		if (a.corrida(Mobilia.BALCAO_REFRIGERADO, quantos) != null) {
			// o módulo sozinho (a padaria de vila, a corrida que só coube um): os quatro estados por igual
			pontas(a, new ArrayList<>(a.daCorrida), a.daCorrida.size() == 1 ? a.r.nextInt(4) : estadoDoRefrigerado(a.r));
		}
	}

	/**
	 * As PONTAS da fila de balcões refrigerados (os postos {x, z, rumo}): cada módulo sabe se o vizinho da esquerda e o da direita (do ponto
	 * de vista de quem olha a frente dele) também são balcão; sem vizinho, a chapa fecha aquele lado. A variante: o estado × 4 + a ponta (0 o
	 * do meio, 1 a chapa à esquerda, 2 à direita, 3 as duas).
	 */
	static void pontas(Interiores.Arranjo a, List<int[]> fila, int estado) {
		for (int[] e : fila) {
			int i = e[1] * a.w + e[0];
			if (a.ocupa[i] != Mobilia.BALCAO_REFRIGERADO) {
				continue;
			}
			int f = a.rumo[i];
			boolean esquerda = !vizinhoRefrigerado(a, e[0], e[1], (f + 3) & 3, f);
			boolean direita = !vizinhoRefrigerado(a, e[0], e[1], (f + 1) & 3, f);
			a.variante[i] = estado * 4 + (esquerda && direita ? 3 : esquerda ? 1 : direita ? 2 : 0);
		}
	}

	private static boolean vizinhoRefrigerado(Interiores.Arranjo a, int x, int z, int lado, int rumo) {
		int nx = x + Comodos.DX[lado];
		int nz = z + Comodos.DZ[lado];
		return a.c.contem(nx, nz) && a.ocupa[nz * a.w + nx] == Mobilia.BALCAO_REFRIGERADO && a.rumo[nz * a.w + nx] == rumo;
	}

	/**
	 * O COFRE do banco (o pedaço ao ar da 3D: o chão de concreto atrás da porta redonda) e o PÉ DO CAIXA ELETRÔNICO (a célula da calçada do
	 * lote na frente dele): as CÉDULAS espalhadas. No cofre (35%): cobrindo o chão (as muitas, em 35% deles), os maços empilhados (25%), ou
	 * poucas e algumas; no caixa eletrônico (20%), poucas.
	 */
	static void cofreDoBanco(Interiores.Arranjo a, int n) {
		SplittableRandom r = a.r;
		boolean caixaEletronico = a.c.piso[a.c.celulas[0]] == Peca.CALCADA;
		if (caixaEletronico) {
			if (r.nextDouble() < CEDULAS_NO_CAIXA_ELETRONICO) {
				int i = a.c.celulas[0];
				a.por(i % a.w, i / a.w, Mobilia.CEDULAS_ESPALHADAS, r.nextInt(4));
				a.variante[i] = r.nextDouble() < 0.6 ? 0 : 1;
			}
			return;
		}
		if (r.nextDouble() >= CEDULAS_NO_COFRE) {
			return;
		}
		double jeito = r.nextDouble();
		double chance = jeito < 0.35 ? 0.95 : jeito < 0.6 ? 0.6 : 0.35;
		boolean alguma = false;
		for (int i : a.c.celulas) {
			int x = i % a.w;
			int z = i / a.w;
			double u = r.nextDouble();
			int v = jeito < 0.35 ? (u < 0.7 ? 2 : u < 0.85 ? 4 : 5) : jeito < 0.6 ? (u < 0.5 ? 3 : u < 0.8 ? 4 : 1) : (u < 0.5 ? 0 : 1);
			if (r.nextDouble() < chance && a.por(x, z, Mobilia.CEDULAS_ESPALHADAS, r.nextInt(4))) {
				a.variante[i] = v;
				alguma = true;
			}
		}
		// o cofre sorteado nunca fica sem nota (o pedaço pequeno: um zero na medida é defeito)
		if (!alguma) {
			int i = a.c.celulas[r.nextInt(a.c.celulas.length)];
			if (a.por(i % a.w, i / a.w, Mobilia.CEDULAS_ESPALHADAS, r.nextInt(4))) {
				a.variante[i] = jeito < 0.6 ? 3 : 1;
			}
		}
	}

	// ============================================================================================ o pós-passe

	/** O pós-passe do comércio da 3D no cômodo (com o sorteio da 3D): os cantos, o manequim, as cédulas, a churrascaria. */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Arranjo tres, Interiores.Cena cena) {
		SplittableRandom r = tres.r;
		Ambiente am = s.ambiente;
		int n = s.c.tamanho();
		if (am == Ambiente.MERCADO && n >= 25 && cena != Interiores.Cena.MERCADO_SAQUEADO) {
			if (r.nextDouble() < CANTO_DO_ACOUGUE) {
				cantoDoAcougue(s, tres);
			}
			if (n >= 120 && r.nextDouble() < CANTO_DA_PADARIA) {
				cantoDaPadaria(s, tres);
			}
		}
		if (am == Ambiente.LOJA_DE_ROUPA && n >= 8 && r.nextDouble() < MANEQUIM_NA_LOJA
				|| am == Ambiente.SHOPPING && r.nextDouble() < MANEQUIM_NO_SHOPPING) {
			manequins(s, tres, am == Ambiente.LOJA_DE_ROUPA && r.nextDouble() < 0.3 ? 2 : 1);
		}
		if (am == Ambiente.CAIXAS && n >= 6 && r.nextDouble() < CEDULAS_NOS_CAIXAS) {
			for (int k = 1 + r.nextInt(3); k > 0; k--) {
				soltas(s, tres, r.nextDouble() < 0.5 ? 0 : r.nextDouble() < 0.6 ? 1 : 4);
			}
		}
		if (am == Ambiente.AGENCIA && s.saqueada) {
			for (int i : s.c.celulas) {
				if (tres.livre(i % s.w, i / s.w) && r.nextDouble() < 0.2 && tres.por(i % s.w, i / s.w, Mobilia.CEDULAS_ESPALHADAS, r.nextInt(4))) {
					s.a.variante[i] = r.nextDouble() < 0.5 ? 0 : r.nextDouble() < 0.5 ? 1 : 5;
				}
			}
		} else if (am == Ambiente.AGENCIA && n >= 6 && r.nextDouble() < CEDULAS_NA_AGENCIA) {
			// a agência de pé: as notas que caíram no chão do salão (poucas, a papelada junto)
			for (int k = 1 + r.nextInt(2); k > 0; k--) {
				soltas(s, tres, r.nextDouble() < 0.6 ? 0 : 5);
			}
		}
		if (COM_NOTAS.contains(am)) {
			notasNasArrombadas(s, tres, cena == Interiores.Cena.MERCADO_SAQUEADO ? 0.8 : NOTAS_NA_ARROMBADA);
		}
		if (am == Ambiente.RESTAURANTE && n >= 16 && r.nextDouble() < CHURRASCARIA) {
			int[] e = tres.longeDaFrente(Mobilia.CHURRASQUEIRA);
			if (e != null) {
				s.a.variante[e[1] * s.w + e[0]] = r.nextDouble() < 0.7 ? 0 : 1;
			}
		}
		if (am == Ambiente.BAR && n >= 8 && r.nextDouble() < CHURRASQUEIRA_NO_BAR) {
			int i = Obra3D.novo(tres, Mobilia.CHURRASQUEIRA, () -> tres.canto(Mobilia.CHURRASQUEIRA) || tres.solto(Mobilia.CHURRASQUEIRA));
			if (i >= 0) {
				s.a.variante[i] = r.nextDouble() < 0.5 ? 4 : 6;
			}
		}
		if (am == Ambiente.DEPOSITO && n >= 6 && r.nextDouble() < MATERIAL_NO_DEPOSITO) {
			int i = Obra3D.novo(tres, Mobilia.MATERIAL_DE_OBRA, () -> tres.canto(Mobilia.MATERIAL_DE_OBRA) || tres.solto(Mobilia.MATERIAL_DE_OBRA));
			if (i >= 0) {
				s.a.variante[i] = r.nextDouble() < 0.6 ? 0 : 1;
			}
		}
		if (am == Ambiente.FEIRA && n >= 20 && r.nextDouble() < CARRINHO_NA_FEIRA) {
			Obra3D.carrinho(tres, r, 0.0);
		}
	}

	/**
	 * O CANTO DO AÇOUGUE no mercado: a fileira de geladeiras de bebidas do fundo (as de 3 ou mais, lado a lado no mesmo rumo, a mais longe da
	 * frente) troca de 3 a 6 delas, no lugar e no rumo, pelo balcão refrigerado (as pontas fechadas com a chapa).
	 */
	static void cantoDoAcougue(Interiores.Sala s, Interiores.Arranjo tres) {
		List<List<Integer>> filas = filas(s, Mobilia.GELADEIRA_DE_BEBIDAS);
		int[] dist = s.a.distancias();
		List<Integer> melhor = null;
		int longe = -1;
		for (List<Integer> f : filas) {
			int d = dist[f.get(0)];
			if (f.size() >= 3 && d > longe) {
				longe = d;
				melhor = f;
			}
		}
		if (melhor == null) {
			return;
		}
		int quantos = Math.min(melhor.size(), 3 + tres.r.nextInt(4));
		int ini = tres.r.nextInt(melhor.size() - quantos + 1);
		List<int[]> postos = new ArrayList<>();
		for (int k = ini; k < ini + quantos; k++) {
			int i = melhor.get(k);
			s.a.ocupa[i] = Mobilia.BALCAO_REFRIGERADO;
			s.a.estado[i] = s.a.estado[i] == Mobilia.Estado.TOMBADO || s.a.estado[i] == Mobilia.Estado.ABERTO ? Mobilia.Estado.GASTO : s.a.estado[i];
			postos.add(new int[] {i % s.w, i / s.w, s.a.rumo[i]});
		}
		pontas(s.a, postos, estadoDoRefrigerado(tres.r));
	}

	/** As fileiras do móvel no cômodo (as células lado a lado na mesma parede, no mesmo rumo), cada uma na ordem ao longo da parede. */
	static List<List<Integer>> filas(Interiores.Sala s, Mobilia m) {
		List<List<Integer>> saida = new ArrayList<>();
		boolean[] visto = new boolean[s.a.ocupa.length];
		for (int i : s.c.celulas) {
			if (visto[i] || !s.de(i, m)) {
				continue;
			}
			int rumo = s.a.rumo[i];
			int lado = (rumo + 1) & 3;
			// volta até o começo da fila
			int x = i % s.w;
			int z = i / s.w;
			while (s.c.contem(x - Comodos.DX[lado], z - Comodos.DZ[lado]) && s.de((z - Comodos.DZ[lado]) * s.w + x - Comodos.DX[lado], m)
					&& s.a.rumo[(z - Comodos.DZ[lado]) * s.w + x - Comodos.DX[lado]] == rumo) {
				x -= Comodos.DX[lado];
				z -= Comodos.DZ[lado];
			}
			List<Integer> f = new ArrayList<>();
			while (s.c.contem(x, z) && s.de(z * s.w + x, m) && s.a.rumo[z * s.w + x] == rumo) {
				visto[z * s.w + x] = true;
				f.add(z * s.w + x);
				x += Comodos.DX[lado];
				z += Comodos.DZ[lado];
			}
			saida.add(f);
		}
		return saida;
	}

	/** O CANTO DA PADARIA no mercado grande: o forno numa parede (onde a densidade e o caminho deixam) e o balcão da estufa ao lado. */
	static void cantoDaPadaria(Interiores.Sala s, Interiores.Arranjo tres) {
		int[] f = tres.corrida(Mobilia.FORNO_DE_PADARIA, 1);
		if (f == null) {
			return;
		}
		s.a.variante[f[1] * s.w + f[0]] = varianteDoForno(tres.r, false);
		int i = Obra3D.novo(tres, Mobilia.BALCAO, () -> tres.aoLado(f, Mobilia.BALCAO));
		if (i >= 0) {
			s.a.variante[i] = 1;
		}
	}

	/** O MANEQUIM DESMONTADO: o tronco caído contra o vidro da vitrine (30%) ou as peças soltas no chão; a cor da blusa pela posição. */
	static void manequins(Interiores.Sala s, Interiores.Arranjo tres, int quantos) {
		SplittableRandom r = tres.r;
		for (int k = 0; k < quantos; k++) {
			int cor = r.nextInt(3);
			if (r.nextDouble() < 0.3) {
				int i = Obra3D.novo(tres, Mobilia.MANEQUIM_DESMONTADO, () -> tres.vitrine(Mobilia.MANEQUIM_DESMONTADO, 1) > 0);
				if (i >= 0) {
					s.a.variante[i] = cor < 2 ? 7 + cor : 7;
					continue;
				}
			}
			double u = r.nextDouble();
			int v = u < 0.45 ? cor : u < 0.85 ? 3 + cor : 6;
			soltas(s, tres, -1 - v);
		}
	}

	/** Um solto do chão (o manequim, as cédulas) numa célula livre, com a variante (a de -1 - v é a do manequim; a outra, a da cédula). */
	private static void soltas(Interiores.Sala s, Interiores.Arranjo tres, int variante) {
		Mobilia m = variante < 0 ? Mobilia.MANEQUIM_DESMONTADO : Mobilia.CEDULAS_ESPALHADAS;
		int v = variante < 0 ? -1 - variante : variante;
		if (InterioresDoComercio.soltoComVariante(s, tres, m, v)) {
			return;
		}
	}

	/**
	 * As NOTAS EM VOLTA DA CAIXA ARROMBADA (o desenho compartilhado: as cédulas da 3D; a 1D deixou o "com as notas em volta" para a onda 3):
	 * cada balcão com caixa arrombado (a gaveta puxada, caída, a registradora arrancada) e cada caixa de mercado cortado, em 'chance', as notas
	 * (poucas ou algumas) na célula de trás (o lado do caixa) ou ao lado.
	 */
	static void notasNasArrombadas(Interiores.Sala s, Interiores.Arranjo tres, double chance) {
		SplittableRandom r = tres.r;
		for (int i : s.c.celulas) {
			Mobilia m = s.emprestada[i] ? null : s.a.ocupa[i];
			boolean arrombada = m == Mobilia.BALCAO_COM_CAIXA && s.a.variante[i] >= 1 && s.a.variante[i] <= 3
					|| m == Mobilia.CAIXA_DE_MERCADO && s.a.variante[i] == 1;
			if (!arrombada || r.nextDouble() >= chance) {
				continue;
			}
			int f = s.a.rumo[i];
			for (int lado : new int[] {(f + 2) & 3, (f + 1) & 3, (f + 3) & 3, f}) {
				int x = i % s.w + Comodos.DX[lado];
				int z = i / s.w + Comodos.DZ[lado];
				if (tres.por(x, z, Mobilia.CEDULAS_ESPALHADAS, r.nextInt(4))) {
					s.a.variante[z * s.w + x] = r.nextDouble() < 0.6 ? 0 : 1;
					break;
				}
			}
		}
	}

	// ============================================================================================ o pedaço do cofre

	/**
	 * O COFRE DO BANCO como pedaço ao ar (a exceção que a lista pede: o chão de concreto não é cômodo): as células do y 1 com o concreto
	 * embaixo, o ar no y 1 e no 2 e o teto até 4 acima (o cofre fica debaixo da laje: o corredor de concreto do lado de fora do corpo não tem
	 * teto); e o PÉ DO CAIXA ELETRÔNICO (a célula da calçada do lote na frente de cada caixa, com a calçada embaixo e o ar), cada uma um
	 * pedaço de 1.
	 */
	static List<Comodo> cofre(Volume v) {
		int w = v.largura;
		int d = v.profundidade;
		boolean[] boa = new boolean[w * d];
		boolean[] caixa = new boolean[w * d];
		for (int z = 0; z < d; z++) {
			for (int x = 0; x < w; x++) {
				int i = z * w + x;
				boolean vazio = !v.em(x, 1, z).solida() && !v.em(x, 2, z).solida();
				if (v.em(x, 0, z) == Peca.CONCRETO && vazio && Comodos.alturaDoTeto(v, x, 1, z) > 0 && Comodos.alturaDoTeto(v, x, 1, z) <= 4) {
					boa[i] = true;
				}
				if (v.em(x, 1, z) == Peca.CAIXA_ELETRONICO) {
					int r = v.rumo(x, 1, z) & 3;
					int fx = x + Comodos.DX[r];
					int fz = z + Comodos.DZ[r];
					if (v.dentro(fx, 1, fz) && v.em(fx, 0, fz) == Peca.CALCADA && !v.em(fx, 1, fz).solida() && !v.em(fx, 2, fz).solida()) {
						caixa[fz * w + fx] = true;
					}
				}
			}
		}
		// sem entrada (a camada passa por cima, e o caminho do cofre é a porta redonda): as notas podem cobrir o chão inteiro
		List<Comodo> saida = new ArrayList<>(Comodos.pedacosAoAr(v, 1, boa, null, Ambiente.COFRE, 2, false));
		for (int i = 0; i < w * d; i++) {
			if (caixa[i]) {
				boolean[] so = new boolean[w * d];
				so[i] = true;
				saida.addAll(Comodos.pedacosAoAr(v, 1, so, null, Ambiente.COFRE, 1, false));
			}
		}
		return saida;
	}

	// ============================================================================================ o rastro do saque (no mundo)

	/**
	 * O RASTRO DO MERCADO SAQUEADO na calçada da frente (a base 3 da 3I; o acréscimo da 3D): de 4 a 8 coisas largadas por quem fugiu, nas
	 * células da calçada mais perto da porta (a coluna da fachada perto do meio dela) até o meio-fio: os produtos no chão, a sacola rasgada, a
	 * caixa de papelão e um carrinho de compras tombado.
	 */
	static void rastro(Predio p, List<Rua3I.Frente> frente, Set<Long> usadas, List<Interiores.Movel> saida) {
		List<Rua3I.Frente> perto = new ArrayList<>(frente);
		int meio = (p.frente() == Predio.Frente.NORTE || p.frente() == Predio.Frente.SUL ? p.largura() : p.profundidade()) / 2;
		perto.removeIf(f -> !f.inteira() || usadas.contains(Interiores3D.chave(f.x(), f.z())));
		perto.sort(java.util.Comparator.comparingInt((Rua3I.Frente f) -> Math.abs(f.ao() - meio) + f.coluna()));
		long s = p.semente();
		int quantos = 4 + (int) (Interiores3D.dado(s, CHAVE_DO_RASTRO + 1) * 5);
		boolean carrinho = false;
		for (int k = 0; k < perto.size() && quantos > 0; k++) {
			Rua3I.Frente f = perto.get(k);
			double u = Interiores3D.dado(s, CHAVE_DO_RASTRO + 10 + k);
			if (u < 0.25) {
				continue;
			}
			double q = Interiores3D.dado(s, CHAVE_DO_RASTRO + 40 + k);
			int rumo = (int) (Interiores3D.dado(s, CHAVE_DO_RASTRO + 70 + k) * 4);
			if (!carrinho && q < 0.2) {
				carrinho = true;
				Interiores3D.naCalcada(saida, usadas, f, Mobilia.CARRINHO_DE_COMPRAS, rumo, Mobilia.Estado.TOMBADO, 0);
			} else if (q < 0.7) {
				Interiores3D.naCalcada(saida, usadas, f, Mobilia.PRODUTOS_NO_CHAO, rumo, Mobilia.Estado.GASTO, (int) (q * 13) % 5);
			} else if (q < 0.85) {
				Interiores3D.naCalcada(saida, usadas, f, Mobilia.SACOLA_RASGADA, rumo, Mobilia.Estado.GASTO, 0);
			} else {
				Interiores3D.naCalcada(saida, usadas, f, Mobilia.CAIXA_DE_PAPELAO, rumo, Mobilia.Estado.GASTO, 0);
			}
			quantos--;
		}
	}
}
