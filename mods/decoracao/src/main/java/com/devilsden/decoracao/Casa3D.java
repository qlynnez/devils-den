package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;

/**
 * A CASA DA 3D (a decoração parte 3, a onda 3, a frente 3D, 05/11/2026; a lista §3.14; as fichas CO 29, 33 a 39; ⚑ os números são proposta do
 * agente, para o dono julgar nas fotos):
 * <ul>
 * <li>O QUARTO DE CRIANÇA (◆, quarto_de_crianca): o menor quarto (de 6 células ou mais) das casas e dos sobrados com 2 quartos ou mais (e de
 * cada andar do edifício), em 25% deles, é promovido e refeito: a cama de solteiro com a COLCHA infantil (a base 6: as estrelas, os
 * quadrados, as listras), o BAÚ DE BRINQUEDOS, os BRINQUEDOS NO CHÃO e o tapete de EVA, a MESINHA infantil, a estante, o berço no do bebê;
 * o arrumado, o revirado, o de dois, o meio esvaziado. O baú do loot do quarto vira o baú de brinquedos em metade deles (o Guardados,
 * fechado);</li>
 * <li>O QUINTAL E A VARANDA (◆, quintal_e_varanda): os pedaços ao ar do lote (aoAr): o QUINTAL (o CHAO do Arquiteto.quintal, a frente, o
 * corredor do lado, o fundo; o caminho da porta reservado), a VARANDA larga (a laje de telha das Ruínas, Varandas3D: os lados da porta) e a
 * LAJE do sobrado (o terraço dentro da mureta); 40 a 60% dos quintais vazios; e a cadeira na calçada da frente da casa da vila (a base 3);</li>
 * <li>o ARMÁRIO AÉREO (CO 29) na parede da cozinha, acima da pia e do fogão; a CADEIRA DE FIO (CO 37), a REDE DE DORMIR (CO 38, de parede a
 * parede, do pilar ao pilar), a CHURRASQUEIRA (CO 39, fria, apagada).</li>
 * </ul>
 */
public final class Casa3D {
	/** Os ambientes de cada item novo da casa (a complementaridade). */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.ofEntries(
			Map.entry(Mobilia.ARMARIO_AEREO, EnumSet.of(Ambiente.COZINHA, Ambiente.QUITINETE, Ambiente.AREA_DE_SERVICO, Ambiente.LANCHONETE)),
			Map.entry(Mobilia.CADEIRA_DE_FIO, EnumSet.of(Ambiente.VARANDA, Ambiente.QUINTAL, Ambiente.LAJE_DA_CASA, Ambiente.SALA, Ambiente.MECANICA,
					Ambiente.OFICINA)),
			Map.entry(Mobilia.REDE_DE_DORMIR, EnumSet.of(Ambiente.SALA, Ambiente.QUARTO, Ambiente.QUITINETE, Ambiente.VARANDA, Ambiente.QUINTAL)),
			Map.entry(Mobilia.CHURRASQUEIRA, EnumSet.of(Ambiente.QUINTAL, Ambiente.VARANDA, Ambiente.LAJE_DA_CASA)),
			Map.entry(Mobilia.BAU_DE_BRINQUEDOS, EnumSet.of(Ambiente.QUARTO_DE_CRIANCA, Ambiente.SALA)),
			Map.entry(Mobilia.BRINQUEDOS_NO_CHAO, EnumSet.of(Ambiente.QUARTO_DE_CRIANCA, Ambiente.SALA, Ambiente.QUINTAL, Ambiente.VARANDA)),
			Map.entry(Mobilia.MESINHA_INFANTIL, EnumSet.of(Ambiente.QUARTO_DE_CRIANCA)),
			Map.entry(Mobilia.BERCO, EnumSet.of(Ambiente.QUARTO_DE_CRIANCA)),
			Map.entry(Mobilia.CARRINHO_DE_MAO, EnumSet.of(Ambiente.QUINTAL)),
			Map.entry(Mobilia.MATERIAL_DE_OBRA, EnumSet.of(Ambiente.QUINTAL)),
			// o quarto de criança tem o colchão da 1D no meio esvaziado (o de antes do quarto)
			Map.entry(Mobilia.COLCHAO_NO_CHAO, EnumSet.of(Ambiente.QUARTO_DE_CRIANCA)));

	// ---------------------------------------------------------------------------------------- as chances (⚑ proposta do agente)
	/** O quarto de criança: 25% das casas com 2 quartos ou mais (é uma cara, não uma rara). */
	static final double QUARTO_DE_CRIANCA = 0.25;
	/** O baú do loot do quarto de criança vira o baú de brinquedos (fechado: o do loot nunca abre). */
	static final double BAU_NO_LOOT = 0.5;
	static final double BAU = 0.6;
	static final double BRINQUEDOS = 0.7;
	static final double MESINHA = 0.5;
	static final double ARMARIO_NA_COZINHA = 0.5;
	static final double ARMARIO_NA_QUITINETE = 0.4;
	static final double ARMARIO_NA_AREA = 0.6;
	static final double ARMARIO_NA_LANCHONETE = 0.15;
	/**
	 * A rede: o sorteio é a ficha (3 a 20%) dividida pela parte dos cômodos que têm o lugar (os dois ganchos de 2 a 4 células um do outro;
	 * medido: ~8% das salas e dos quartos, ~10% das quitinetes, ~25% das varandas, ~3% dos quintais).
	 */
	static final double REDE_NA_SALA = 0.35;
	static final double REDE_NA_QUITINETE = 0.30;
	static final double REDE_NA_VARANDA = 0.50;
	static final double REDE_NO_QUINTAL = 0.30;
	static final double CADEIRA_NA_VARANDA = 0.55;
	static final double CADEIRA_NO_QUINTAL = 0.12;
	static final double CADEIRA_NA_LAJE = 0.15;
	static final double CADEIRA_NA_SALA = 0.05;
	static final double CADEIRA_NA_OFICINA = 0.15;
	static final double CHURRASQUEIRA_NO_QUINTAL = 0.05;
	static final double CHURRASQUEIRA_NA_VARANDA = 0.06;
	static final double CHURRASQUEIRA_NA_LAJE = 0.10;
	/** O quintal vazio: o chão morto (a ficha: 40 a 60% dos quintais seguem vazios). */
	static final double QUINTAL_VAZIO = 0.45;
	/** A cadeira na calçada da frente da casa da vila (a base 3; a ficha CO 37: "depois, a calçada da frente das casas de vila"). */
	static final double CADEIRA_NA_CALCADA = 0.04;
	static final long CHAVE_DO_QUARTO = 0x3DCC_0001L;
	static final long CHAVE_DA_CALCADA = 0x3DCC_0002L;

	private Casa3D() {
	}

	// ============================================================================================ o quarto de criança

	/**
	 * As ÁREAS DE SERVIÇO da 1D (conta pura: a mesma regra do InterioresDaCasa.areasDeServico, que refaz a sala): o quarto pequeno colado na
	 * cozinha não é um quarto de criança.
	 */
	static boolean[] areasDeServico(Predio p, List<Comodo> comodos, Ambiente[] base) {
		boolean[] area = new boolean[base.length];
		for (int k = 0; k < comodos.size(); k++) {
			if (base[k] != Ambiente.COZINHA) {
				continue;
			}
			Comodo cozinha = comodos.get(k);
			if (Interiores.dado(p.semente(), Interiores.SAL_PARTE_3, 0xA5E5_0000L ^ Interiores.chaveDoComodo(cozinha)) >= InterioresDaCasa.AREA_DE_SERVICO) {
				continue;
			}
			int melhor = -1;
			int perto = Integer.MAX_VALUE;
			int quartos = 0;
			for (int j = 0; j < comodos.size(); j++) {
				Comodo c = comodos.get(j);
				if (base[j] != Ambiente.QUARTO || p.tipo() == Predio.Tipo.EDIFICIO && c.y != cozinha.y) {
					continue;
				}
				quartos++;
				if (c.y != cozinha.y || c.tamanho() < InterioresDaCasa.AREA_MINIMA || c.tamanho() > InterioresDaCasa.AREA_MAXIMA) {
					continue;
				}
				int d = Comodos.distancia(cozinha, c);
				if (d <= 3 && (d < perto || d == perto && c.tamanho() < comodos.get(melhor).tamanho())) {
					perto = d;
					melhor = j;
				}
			}
			if (melhor >= 0 && quartos >= 2) {
				area[melhor] = true;
			}
		}
		return area;
	}

	/**
	 * OS QUARTOS DE CRIANÇA do prédio (conta pura; o refazer, o Guardados, o dev e o teste a leem): na casa e no sobrado inteiros (e em cada andar
	 * do edifício), com 2 quartos de 6 células ou mais (fora a área de serviço da 1D), em QUARTO_DE_CRIANCA deles, o menor (o empate, o
	 * primeiro). Fora da 3D, nenhum.
	 */
	public static List<Integer> quartosDeCrianca(Predio p, List<Comodo> comodos, Ambiente[] base) {
		List<Integer> saida = new ArrayList<>();
		Predio.Tipo t = p.tipo();
		if (!RegraDa3D.ativa() || t != Predio.Tipo.CASA && t != Predio.Tipo.SOBRADO && t != Predio.Tipo.EDIFICIO) {
			return saida;
		}
		boolean[] area = areasDeServico(p, comodos, base);
		Map<Integer, List<Integer>> grupos = new TreeMap<>();
		for (int k = 0; k < comodos.size(); k++) {
			if (base[k] == Ambiente.QUARTO && !area[k] && comodos.get(k).tamanho() >= 6) {
				grupos.computeIfAbsent(t == Predio.Tipo.EDIFICIO ? comodos.get(k).y : 0, y -> new ArrayList<>()).add(k);
			}
		}
		for (Map.Entry<Integer, List<Integer>> e : grupos.entrySet()) {
			List<Integer> q = e.getValue();
			if (q.size() < 2 || Interiores3D.dado(p.semente(), CHAVE_DO_QUARTO + e.getKey()) >= QUARTO_DE_CRIANCA) {
				continue;
			}
			int menor = q.get(0);
			for (int k : q) {
				if (comodos.get(k).tamanho() < comodos.get(menor).tamanho()) {
					menor = k;
				}
			}
			saida.add(menor);
		}
		return saida;
	}

	/** A receita da casa da 3D (o quarto de criança; o quintal, a varanda e a laje). */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
		switch (amb) {
			case QUARTO_DE_CRIANCA -> quartoDeCrianca(a, n);
			case QUINTAL -> quintal(a, n);
			case VARANDA -> varanda(a, n);
			case LAJE_DA_CASA -> laje(a, n);
			default -> {
			}
		}
	}

	/** A variante da colcha na cama de solteiro (as duas metades): 1 as estrelas, 2 os quadrados, 3 as listras; 4 o estrado sem o colchão. */
	private static void colcha(Interiores.Arranjo a, int[] cama, int variante) {
		if (cama == null) {
			return;
		}
		a.variante[cama[1] * a.w + cama[0]] = variante;
		int px = cama[0] + Comodos.DX[cama[2]];
		int pz = cama[1] + Comodos.DZ[cama[2]];
		if (a.c.contem(px, pz) && a.ocupa[pz * a.w + px] == Mobilia.CAMA_DE_SOLTEIRO) {
			a.variante[pz * a.w + px] = variante;
		}
	}

	/**
	 * O QUARTO DE CRIANÇA (a cena da lista, que é uma cara: o menor quarto): o do bebê (20%: o berço da 1D no lugar da cama), o de dois (15% dos
	 * de 12 ou mais: duas camas de solteiro), o revirado (30%: o baú tombado ou aberto, os brinquedos espalhados, a cadeirinha tombada), o meio
	 * esvaziado (15%: a cama sem o colchão, o baú aberto e vazio, as caixas de papelão, o colchão no chão) e o arrumado (o resto: a cama feita,
	 * o baú fechado). A colcha infantil (a mesma nas duas camas em 70%), o baú (60%; as 4 cores), os brinquedos (70%), a mesinha (50%), a
	 * estante (35%), o quadro e a cortina.
	 */
	static void quartoDeCrianca(Interiores.Arranjo a, int n) {
		SplittableRandom r = a.r;
		double jeito = r.nextDouble();
		boolean bebe = jeito < 0.2;
		boolean dois = !bebe && n >= 12 && r.nextDouble() < 0.15;
		boolean revirado = !bebe && jeito < 0.5;
		boolean esvaziado = !bebe && !revirado && jeito < 0.65;
		int colcha = 1 + r.nextInt(3);
		if (bebe) {
			int[] b = a.corrida(Mobilia.BERCO, 1);
			if (b != null) {
				double u = r.nextDouble();
				a.variante[b[1] * a.w + b[0]] = u < 0.6 ? 0 : u < 0.8 ? 1 : 2;
			}
		} else {
			colcha(a, a.camas(Mobilia.CAMA_DE_SOLTEIRO, 1), esvaziado ? 4 : colcha);
			if (dois) {
				colcha(a, a.camas(Mobilia.CAMA_DE_SOLTEIRO, 1), r.nextDouble() < 0.7 ? colcha : 1 + r.nextInt(3));
			}
		}
		int cor = r.nextInt(4);
		if (r.nextDouble() < BAU) {
			int i = Obra3D.novo(a, Mobilia.BAU_DE_BRINQUEDOS, () -> a.canto(Mobilia.BAU_DE_BRINQUEDOS) || a.corrida(Mobilia.BAU_DE_BRINQUEDOS, 1) != null);
			if (i >= 0) {
				double u = r.nextDouble();
				a.variante[i] = esvaziado ? 8 + cor : revirado ? (u < 0.6 ? 4 + cor : 8 + cor) : u < 0.55 ? cor : 4 + cor;
				if (revirado && r.nextDouble() < 0.35) {
					a.estado[i] = Mobilia.Estado.TOMBADO;
				} else if (a.estado[i] == Mobilia.Estado.TOMBADO) {
					a.estado[i] = Mobilia.Estado.GASTO;
				}
			}
		}
		if (!esvaziado && r.nextDouble() < BRINQUEDOS) {
			for (int k = revirado ? 2 + r.nextInt(3) : 1 + r.nextInt(2); k > 0; k--) {
				InterioresDoComercio.soltoComVariante(new Interiores.Sala(a, null, null, Ambiente.QUARTO_DE_CRIANCA), a, Mobilia.BRINQUEDOS_NO_CHAO,
						brinquedo(r, bebe));
			}
		}
		if (!esvaziado && n >= 8 && r.nextDouble() < MESINHA) {
			int i = Obra3D.novo(a, Mobilia.MESINHA_INFANTIL, () -> a.solto(Mobilia.MESINHA_INFANTIL));
			if (i >= 0) {
				a.variante[i] = r.nextInt(3);
				if (revirado && r.nextDouble() < 0.4) {
					a.estado[i] = Mobilia.Estado.TOMBADO;
				}
			}
		}
		if (r.nextDouble() < 0.35) {
			a.corrida(Mobilia.ESTANTE_DE_LIVROS, 1);
		}
		if (esvaziado) {
			for (int k = 2 + r.nextInt(2); k > 0; k--) {
				a.solto(Mobilia.CAIXA_DE_PAPELAO);
			}
			if (r.nextDouble() < 0.4) {
				int i = Obra3D.novo(a, Mobilia.COLCHAO_NO_CHAO, () -> a.solto(Mobilia.COLCHAO_NO_CHAO));
				if (i >= 0) {
					a.variante[i] = r.nextInt(2);
				}
			}
		}
		if (r.nextDouble() < 0.5) {
			a.naParede(Mobilia.QUADRO_NA_PAREDE, 1);
		}
		if (r.nextDouble() < 0.7) {
			a.naJanela(Mobilia.CORTINA_RASGADA, 1);
		}
	}

	/** O brinquedo do chão: a bola (vermelha ou azul), os blocos, o carrinho com o xilofone, o tapete de EVA (inteiro, faltando a peça), as misturas. */
	private static int brinquedo(SplittableRandom r, boolean bebe) {
		double u = r.nextDouble();
		if (bebe) {
			return u < 0.4 ? 4 : u < 0.6 ? 5 : u < 0.8 ? 0 : 2;
		}
		return u < 0.15 ? 0 : u < 0.28 ? 1 : u < 0.45 ? 2 : u < 0.6 ? 3 : u < 0.7 ? 4 : u < 0.8 ? 5 : u < 0.9 ? 6 : 7;
	}

	// ============================================================================================ o quintal, a varanda e a laje

	/** A cor da cadeira de fio da casa (as da mesma casa iguais em 70%; a armação nua em 15%). */
	private static int corDaCadeira(SplittableRandom r, int daCasa) {
		double u = r.nextDouble();
		return u < 0.15 ? 4 : u < 0.85 ? daCasa : r.nextInt(4);
	}

	/** A cadeira de fio virada para a rua (o rumo da fachada), solta no pedaço; devolve a célula, ou -1. */
	private static int cadeira(Interiores.Arranjo a, int cor) {
		int rumo = a.rumoDaFrente();
		for (int t = 0; t < 10; t++) {
			int i = a.c.celulas[a.r.nextInt(a.c.celulas.length)];
			if (a.por(i % a.w, i / a.w, Mobilia.CADEIRA_DE_FIO, rumo)) {
				a.variante[i] = cor;
				return i;
			}
		}
		return -1;
	}

	/** A churrasqueira do quintal: no canto (a de alvenaria nos quintais fundos), senão encostada; a forma pelo tamanho do quintal. */
	private static void churrasqueira(Interiores.Arranjo a, int n, boolean deFerro) {
		SplittableRandom r = a.r;
		int i = Obra3D.novo(a, Mobilia.CHURRASQUEIRA, () -> a.canto(Mobilia.CHURRASQUEIRA) || a.corrida(Mobilia.CHURRASQUEIRA, 1) != null
				|| a.solto(Mobilia.CHURRASQUEIRA));
		if (i < 0) {
			return;
		}
		double u = r.nextDouble();
		int v;
		if (deFerro) {
			v = u < 0.7 ? 6 : 7;
		} else if (n >= 10 && a.c.paredes[i] != 0) {
			v = u < 0.45 ? 0 : u < 0.65 ? 1 : u < 0.8 ? 8 : u < 0.9 ? 2 : 3;
		} else {
			v = u < 0.3 ? 4 : u < 0.45 ? 5 : u < 0.65 ? 3 : u < 0.85 ? 6 : 7;
		}
		a.variante[i] = v;
	}

	/**
	 * O QUINTAL (um pedaço do CHAO do lote): vazio em QUINTAL_VAZIO deles (o chão morto); nos outros, de 1 a 2 coisas: a churrasqueira, a
	 * cadeira de fio virada para a rua, a bola, a obra parada no quintal (o material e o carrinho de mão juntos), o carrinho sozinho.
	 */
	static void quintal(Interiores.Arranjo a, int n) {
		SplittableRandom r = a.r;
		if (n < 3 || r.nextDouble() < QUINTAL_VAZIO) {
			return;
		}
		int cor = r.nextInt(4);
		boolean algo = false;
		if (r.nextDouble() < CHURRASQUEIRA_NO_QUINTAL / (1 - QUINTAL_VAZIO)) {
			churrasqueira(a, n, false);
			algo = true;
		}
		if (r.nextDouble() < CADEIRA_NO_QUINTAL / (1 - QUINTAL_VAZIO)) {
			algo |= cadeira(a, corDaCadeira(r, cor)) >= 0;
		}
		if (r.nextDouble() < 0.05 / (1 - QUINTAL_VAZIO)) {
			algo |= InterioresDoComercio.soltoComVariante(new Interiores.Sala(a, null, null, Ambiente.QUINTAL), a, Mobilia.BRINQUEDOS_NO_CHAO,
					r.nextBoolean() ? 0 : 1);
		}
		if (r.nextDouble() < 0.03 / (1 - QUINTAL_VAZIO)) {
			// a obra parada no quintal: os sacos, os tijolos e o carrinho de mão juntos
			for (int k = 1 + r.nextInt(2); k > 0; k--) {
				int v = Obra3D.varianteDoMaterial(r, false);
				int i = Obra3D.novo(a, Mobilia.MATERIAL_DE_OBRA, () -> a.canto(Mobilia.MATERIAL_DE_OBRA) || a.solto(Mobilia.MATERIAL_DE_OBRA));
				if (i >= 0) {
					a.variante[i] = v;
				}
			}
			Obra3D.carrinho(a, r, 0.3);
			algo = true;
		} else if (r.nextDouble() < 0.03 / (1 - QUINTAL_VAZIO)) {
			algo |= Obra3D.carrinho(a, r, 0.5);
		}
		if (!algo) {
			// o pedaço que o sorteio não deixou vazio não fica vazio por azar (o vazio é o QUINTAL_VAZIO): uma coisa da lista
			double u = r.nextDouble();
			if (u < 0.45) {
				cadeira(a, corDaCadeira(r, cor));
			} else if (u < 0.65) {
				InterioresDoComercio.soltoComVariante(new Interiores.Sala(a, null, null, Ambiente.QUINTAL), a, Mobilia.BRINQUEDOS_NO_CHAO,
						r.nextBoolean() ? 0 : 1);
			} else if (u < 0.90) {
				Obra3D.carrinho(a, r, 0.5);
			} else {
				churrasqueira(a, n, false);
			}
		}
	}

	/**
	 * A VARANDA LARGA (os lados da porta, debaixo da laje de telha): a cadeira de fio (55%: uma ou duas lado a lado, viradas para a rua, da
	 * mesma cor), a churrasqueira de ferro (6%), a bola (3%); a rede entre os pilares vem do Volume (redeAoAr).
	 */
	static void varanda(Interiores.Arranjo a, int n) {
		SplittableRandom r = a.r;
		int cor = r.nextInt(4);
		if (r.nextDouble() < CADEIRA_NA_VARANDA) {
			int i = cadeira(a, corDaCadeira(r, cor));
			if (i >= 0 && r.nextDouble() < 0.5) {
				// a segunda ao lado (o lado da fachada: as duas viradas para a rua)
				int f = a.rumoDaFrente();
				for (int lado : new int[] {(f + 1) & 3, (f + 3) & 3}) {
					int x = i % a.w + Comodos.DX[lado];
					int z = i / a.w + Comodos.DZ[lado];
					if (a.por(x, z, Mobilia.CADEIRA_DE_FIO, f)) {
						a.variante[z * a.w + x] = corDaCadeira(r, cor);
						break;
					}
				}
			}
		}
		if (r.nextDouble() < CHURRASQUEIRA_NA_VARANDA) {
			churrasqueira(a, n, true);
		}
		if (r.nextDouble() < 0.03) {
			InterioresDoComercio.soltoComVariante(new Interiores.Sala(a, null, null, Ambiente.VARANDA), a, Mobilia.BRINQUEDOS_NO_CHAO, 0);
		}
	}

	/** A LAJE do sobrado (o terraço dentro da mureta): a churrasqueira (10%), a cadeira de fio (15%: uma ou duas). */
	static void laje(Interiores.Arranjo a, int n) {
		SplittableRandom r = a.r;
		if (n < 4) {
			return;
		}
		if (r.nextDouble() < CHURRASQUEIRA_NA_LAJE) {
			churrasqueira(a, n, r.nextBoolean());
		}
		if (r.nextDouble() < CADEIRA_NA_LAJE) {
			int cor = r.nextInt(4);
			for (int k = r.nextDouble() < 0.5 ? 2 : 1; k > 0; k--) {
				cadeira(a, corDaCadeira(r, cor));
			}
		}
	}

	// ============================================================================================ a rede de dormir

	/** A peça do Volume segura o gancho da rede (a parede, o pilar, o muro de 2: Comodos.encostavel)? */
	static boolean gancho(Peca p) {
		return Comodos.encostavel(p);
	}

	/**
	 * A REDE DE PAREDE A PAREDE no pedaço ou no cômodo (de 2 a 4 células em linha reta, todas livres no chão e no bloco de cima, e as duas pontas
	 * com o gancho no bloco de cima do piso: a parede, o pilar, o muro): a ponta (o gancho, a corda, o pano descendo), o meio (a barriga), a
	 * outra ponta; a rasgada (o meio rasgado), a da outra cor (a verde e branca), a solta de uma ponta (a ponta presa com o pano até o chão e o
	 * resto no chão) e a caída (o monte). Devolve se pôs.
	 */
	static boolean rede(Interiores.Sala s, Interiores.Arranjo q) {
		SplittableRandom r = q.r;
		List<int[]> linhas = new ArrayList<>();
		for (int i : s.c.celulas) {
			int x = i % s.w;
			int z = i / s.w;
			for (int d = 0; d < 4; d++) {
				// o começo: o gancho do lado d (o bloco de cima do piso)
				if (!gancho(s.v.em(x + Comodos.DX[d], s.c.y + 1, z + Comodos.DZ[d]))) {
					continue;
				}
				int anda = (d + 2) & 3;
				int len = 0;
				int cx = x;
				int cz = z;
				boolean fecha = false;
				while (len < 4 && q.livre(cx, cz) && s.livreEmCima(cx, cz, true) && !s.v.em(cx, s.c.y + 1, cz).solida()) {
					len++;
					int nx = cx + Comodos.DX[anda];
					int nz = cz + Comodos.DZ[anda];
					if (gancho(s.v.em(nx, s.c.y + 1, nz))) {
						fecha = true;
						break;
					}
					cx = nx;
					cz = nz;
				}
				if (fecha && len >= 2 && (d == 0 || d == 3)) {
					linhas.add(new int[] {x, z, anda, len});
				}
			}
		}
		if (linhas.isEmpty()) {
			return false;
		}
		int[] l = linhas.get(r.nextInt(linhas.size()));
		int anda = l[2];
		int len = l[3];
		double u = r.nextDouble();
		boolean verde = u < 0.25;
		boolean rasgada = !verde && u < 0.4;
		boolean solta = u >= 0.75 && u < 0.92;
		boolean caida = u >= 0.92;
		for (int k = 0; k < len; k++) {
			int x = l[0] + k * Comodos.DX[anda];
			int z = l[1] + k * Comodos.DZ[anda];
			int i = z * s.w + x;
			boolean ponta = k == 0 || k == len - 1;
			// o gancho de cada ponta: o da primeira fica do lado oposto ao que a rede anda; o da última, do lado que ela anda
			int lado = k == 0 ? (anda + 2) & 3 : anda;
			int v;
			int rumo;
			if (caida) {
				if (k != len / 2) {
					continue;
				}
				v = 7;
				rumo = r.nextInt(4);
			} else if (solta) {
				// a ponta da primeira continua presa (o pano até o chão); o resto no chão
				v = k == 0 ? 5 : 6;
				rumo = k == 0 ? (lado + 1) & 3 : (anda & 1) == 0 ? 1 : 0;
			} else if (ponta) {
				v = verde ? 3 : 0;
				rumo = (lado + 1) & 3;
			} else {
				v = verde ? 4 : rasgada && k == len / 2 ? 2 : 1;
				rumo = (anda & 1) == 0 ? 1 : 0;
			}
			if (!q.por(x, z, Mobilia.REDE_DE_DORMIR, rumo)) {
				continue;
			}
			s.a.variante[i] = v;
			s.a.estado[i] = s.a.estado[i] == Mobilia.Estado.TOMBADO ? Mobilia.Estado.GASTO : s.a.estado[i];
			s.naParede[i] = true;
		}
		return true;
	}

	/** A rede da varanda (entre dois pilares) e do quintal (do muro de 2 à fachada), depois da receita (o Volume). */
	static void redeAoAr(Interiores.Sala s) {
		double chance = s.ambiente == Ambiente.VARANDA ? REDE_NA_VARANDA : REDE_NO_QUINTAL;
		if (s.a.r.nextDouble() < chance) {
			rede(s, s.a);
		}
	}

	// ============================================================================================ o armário aéreo

	/**
	 * O ARMÁRIO AÉREO na parede da cozinha (CO 29): acima da pia (senão do fogão, senão de uma parede qualquer), de 1 a 3 módulos lado a lado
	 * na mesma parede, todos da mesma fórmica (a bege ou a madeira clara); cada um fechado, com uma porta pendurada (15%), sem as portas com a
	 * louça (15%) ou despencado de um lado (6%); o caído no chão com os cacos (5%, na célula da frente da pia: o chão livre).
	 */
	static void armarioAereo(Interiores.Sala s, Interiores.Arranjo q) {
		SplittableRandom r = q.r;
		List<Integer> embaixo = new ArrayList<>(s.onde(Mobilia.PIA_DE_COZINHA));
		embaixo.addAll(s.onde(Mobilia.FOGAO));
		embaixo.addAll(s.onde(Mobilia.TANQUE_DE_LAVAR));
		boolean madeira = r.nextDouble() < 0.4;
		int quantos = 1 + r.nextInt(3);
		int postos = 0;
		for (int i : embaixo) {
			int rumo = s.a.rumo[i];
			if (postos > 0 || !s.naParedeDa3D(i, Mobilia.ARMARIO_AEREO, rumo, varianteDoArmario(r, madeira), q)) {
				continue;
			}
			postos++;
			// os vizinhos na mesma parede
			for (int lado : new int[] {(rumo + 1) & 3, (rumo + 3) & 3}) {
				int x = i % s.w;
				int z = i / s.w;
				for (int k = 0; k < 2 && postos < quantos; k++) {
					x += Comodos.DX[lado];
					z += Comodos.DZ[lado];
					if (!s.c.contem(x, z) || !s.naParedeDa3D(z * s.w + x, Mobilia.ARMARIO_AEREO, rumo, varianteDoArmario(r, madeira), q)) {
						break;
					}
					postos++;
				}
			}
			// o caído no chão da frente da pia (5%)
			if (r.nextDouble() < 0.05) {
				int fx = i % s.w + Comodos.DX[rumo];
				int fz = i / s.w + Comodos.DZ[rumo];
				if (q.por(fx, fz, Mobilia.ARMARIO_AEREO, rumo)) {
					s.a.variante[fz * s.w + fx] = 6;
					s.a.estado[fz * s.w + fx] = Mobilia.Estado.GASTO;
				}
			}
		}
		if (postos == 0) {
			// sem a pia na parede: uma parede qualquer da cozinha (a regra do relógio)
			for (int t = 0; t < 12; t++) {
				int i = s.c.celulas[r.nextInt(s.c.celulas.length)];
				for (int k = 0; k < 4; k++) {
					if ((s.c.paredes[i] & (1 << k)) != 0 && s.naParedeDa3D(i, Mobilia.ARMARIO_AEREO, (k + 2) & 3, varianteDoArmario(r, madeira), q)) {
						return;
					}
				}
			}
		}
	}

	private static int varianteDoArmario(SplittableRandom r, boolean madeira) {
		double u = r.nextDouble();
		return u < 0.15 ? 2 : u < 0.3 ? (madeira ? 4 : 3) : u < 0.36 ? 5 : madeira ? 1 : 0;
	}

	// ============================================================================================ o pós-passe

	/** O pós-passe da casa da 3D no cômodo (com o sorteio da 3D): o armário aéreo, a rede, a cadeira, os brinquedos e o baú na sala. */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Arranjo q) {
		SplittableRandom r = q.r;
		Ambiente am = s.ambiente;
		int n = s.c.tamanho();
		double armario = switch (am) {
			case COZINHA -> ARMARIO_NA_COZINHA;
			case QUITINETE -> ARMARIO_NA_QUITINETE;
			case AREA_DE_SERVICO -> ARMARIO_NA_AREA;
			case LANCHONETE -> ARMARIO_NA_LANCHONETE;
			default -> 0;
		};
		// a área de serviço é pequena (o cômodo colado na cozinha, o tanque): de 2 células
		if (n >= (am == Ambiente.AREA_DE_SERVICO ? 2 : 4) && r.nextDouble() < armario) {
			armarioAereo(s, q);
		}
		double rede = am == Ambiente.SALA || am == Ambiente.QUARTO ? REDE_NA_SALA : am == Ambiente.QUITINETE ? REDE_NA_QUITINETE : 0;
		if (n >= 6 && r.nextDouble() < rede) {
			rede(s, q);
		}
		if ((am == Ambiente.SALA && r.nextDouble() < CADEIRA_NA_SALA || (am == Ambiente.MECANICA || am == Ambiente.OFICINA) && r.nextDouble() < CADEIRA_NA_OFICINA)
				&& n >= 6) {
			int i = Obra3D.novo(q, Mobilia.CADEIRA_DE_FIO, () -> q.solto(Mobilia.CADEIRA_DE_FIO));
			if (i >= 0) {
				s.a.variante[i] = corDaCadeira(r, r.nextInt(4));
			}
		}
		if (am == Ambiente.SALA && n >= 6) {
			if (r.nextDouble() < 0.08) {
				InterioresDoComercio.soltoComVariante(s, q, Mobilia.BRINQUEDOS_NO_CHAO, brinquedo(r, false));
			}
			if (r.nextDouble() < 0.05) {
				int i = Obra3D.novo(q, Mobilia.BAU_DE_BRINQUEDOS, () -> q.canto(Mobilia.BAU_DE_BRINQUEDOS));
				if (i >= 0) {
					s.a.variante[i] = r.nextInt(8);
					if (s.a.estado[i] == Mobilia.Estado.TOMBADO) {
						s.a.estado[i] = Mobilia.Estado.GASTO;
					}
				}
			}
		}
	}

	// ============================================================================================ os pedaços ao ar do lote

	private static boolean vazia(Peca e) {
		return e == Peca.AR || e == Peca.NADA;
	}

	/**
	 * OS PEDAÇOS AO AR DO LOTE DA CASA E DO SOBRADO (a capacidade nova: o quintal e a varanda; lê o lote no Volume): no y 1, as células com o
	 * CHAO embaixo (o Arquiteto.quintal) e o vazio no y 1 e no 2 (o AR e o NADA: o quintal é quase todo NADA); debaixo da laje de telha (a
	 * TELHA_LAJE no y 3: a varanda larga das Ruínas e a pequena de hoje) é a VARANDA; o resto, o QUINTAL. O CAMINHO DA PORTA (da célula do
	 * quintal colada na porta da fachada até a beira do lote, em linha reta) e o PORTÃO (o vão do muro) ficam reservados (as entradas). E a LAJE
	 * do sobrado: no y do alto (o andar de cima mais 1), dentro da mureta, o telhado de laje embaixo e o vazio em cima.
	 */
	static List<Comodo> aoAr(Predio p, Volume v) {
		int w = v.largura;
		int d = v.profundidade;
		boolean[] quintal = new boolean[w * d];
		boolean[] varanda = new boolean[w * d];
		boolean[] chao = new boolean[w * d];
		for (int z = 0; z < d; z++) {
			for (int x = 0; x < w; x++) {
				if (v.em(x, 0, z) != Peca.CHAO || !vazia(v.em(x, 1, z)) || !vazia(v.em(x, 2, z))) {
					continue;
				}
				chao[z * w + x] = true;
				if (v.em(x, 3, z) == Peca.TELHA_LAJE) {
					varanda[z * w + x] = true;
				} else {
					quintal[z * w + x] = true;
				}
			}
		}
		// o caminho de cada porta: a porta é o vão da fachada (o vazio com a BASE do contorno embaixo) entre a célula de dentro (o PISO
		// embaixo) e a do quintal; dela, em linha reta para longe da casa, enquanto for chão do quintal
		boolean[] caminho = new boolean[w * d];
		for (int z = 0; z < d; z++) {
			for (int x = 0; x < w; x++) {
				if (v.em(x, 0, z) != Peca.BASE || !vazia(v.em(x, 1, z)) || !vazia(v.em(x, 2, z))) {
					continue;
				}
				for (int k = 0; k < 4; k++) {
					int fx = x + Comodos.DX[k];
					int fz = z + Comodos.DZ[k];
					int tx = x - Comodos.DX[k];
					int tz = z - Comodos.DZ[k];
					if (!v.dentro(fx, 0, fz) || !v.dentro(tx, 0, tz) || v.em(tx, 0, tz) != Peca.PISO || !chao[fz * w + fx]) {
						continue;
					}
					int cx = fx;
					int cz = fz;
					while (v.dentro(cx, 0, cz) && chao[cz * w + cx]) {
						caminho[cz * w + cx] = true;
						cx += Comodos.DX[k];
						cz += Comodos.DZ[k];
					}
				}
			}
		}
		// o portão (o vão do muro da beira do lote: a célula do chão na beira com o muro dos dois lados dela)
		for (int z = 0; z < d; z++) {
			for (int x = 0; x < w; x++) {
				boolean beira = x == 0 || z == 0 || x == w - 1 || z == d - 1;
				if (!beira || !chao[z * w + x]) {
					continue;
				}
				boolean emX = v.em(x - 1, 1, z) == Peca.BASE || v.em(x + 1, 1, z) == Peca.BASE;
				boolean emZ = v.em(x, 1, z - 1) == Peca.BASE || v.em(x, 1, z + 1) == Peca.BASE;
				if (emX || emZ) {
					caminho[z * w + x] = true;
				}
			}
		}
		List<Comodo> saida = new ArrayList<>(Comodos.pedacosAoAr(v, 1, quintal, caminho, Ambiente.QUINTAL, 3, false));
		saida.addAll(Comodos.pedacosAoAr(v, 1, varanda, caminho, Ambiente.VARANDA, 2, false));
		{
			// a laje do alto (o sobrado: a laje do último andar, LAJE e as vigas; a casa de laje com mureta, 40% delas: o TELHADO), por dentro da
			// mureta, a CÉU ABERTO (nada até o alto do Volume: o sótão debaixo das duas águas e a casinha da escada não são a laje)
			int y = p.andares() * Predio.ALTURA_DO_ANDAR + 1;
			boolean[] laje = new boolean[w * d];
			for (int z = 0; z < d; z++) {
				for (int x = 0; x < w; x++) {
					Peca e = v.em(x, y - 1, z);
					boolean piso = e == Peca.TELHADO || e == Peca.LAJE || e == Peca.LAJE_VIGA_X || e == Peca.LAJE_VIGA_Z;
					boolean ceu = piso;
					for (int yy = y; yy < v.altura && ceu; yy++) {
						ceu = vazia(v.em(x, yy, z));
					}
					if (ceu) {
						laje[z * w + x] = true;
					}
				}
			}
			saida.addAll(Comodos.pedacosAoAr(v, y, laje, null, Ambiente.LAJE_DA_CASA, 4, true));
		}
		return saida;
	}

	// ============================================================================================ a cadeira na calçada (no mundo)

	/**
	 * A CADEIRA NA CALÇADA DA FRENTE da casa da vila (a base 3 da 3I; o "depois" da ficha CO 37): uma ou duas cadeiras de fio encostadas no lote
	 * (a coluna colada), lado a lado, viradas para a rua, fora do meio-fio e das células da 3I.
	 */
	static void cadeirasNaCalcada(Predio p, List<Rua3I.Frente> frente, Set<Long> usadas, List<Interiores.Movel> saida) {
		long s = p.semente();
		Rua3I.Frente f = Interiores3D.achar(frente, usadas, 0, true, Interiores3D.dado(s, CHAVE_DA_CALCADA + 1));
		if (f == null) {
			return;
		}
		int cor = (int) (Interiores3D.dado(s, CHAVE_DA_CALCADA + 2) * 4);
		Mobilia.Estado e = Interiores3D.dado(s, CHAVE_DA_CALCADA + 3) < 0.15 ? Mobilia.Estado.TOMBADO : Mobilia.Estado.GASTO;
		Interiores3D.naCalcada(saida, usadas, f, Mobilia.CADEIRA_DE_FIO, f.rumo(), e, cor);
		if (Interiores3D.dado(s, CHAVE_DA_CALCADA + 4) < 0.6) {
			for (Rua3I.Frente g : frente) {
				if (g.coluna() == f.coluna() && Math.abs(g.ao() - f.ao()) == 1 && g.inteira() && !g.meioFio() && !usadas.contains(Interiores3D.chave(g.x(), g.z()))) {
					Interiores3D.naCalcada(saida, usadas, g, Mobilia.CADEIRA_DE_FIO, g.rumo(), Mobilia.Estado.GASTO,
							Interiores3D.dado(s, CHAVE_DA_CALCADA + 5) < 0.7 ? cor : (cor + 1) & 3);
					break;
				}
			}
		}
	}
}
