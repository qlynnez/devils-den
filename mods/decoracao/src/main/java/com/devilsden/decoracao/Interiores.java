package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * OS MÓVEIS DE UM PRÉDIO (a 1ª leva da decoração, 15/10/2026; a 2ª leva no mesmo dia; o plano, seções 2 e 3), sem o jogo: os cômodos do
 * Volume pronto (Comodos), o ambiente de cada um (ambientes) e as RECEITAS de cada ambiente, com as regras:
 * - nada nas entradas (a célula colada na porta ou no vão) nem a 1 da escada;
 * - o CAMINHO: depois de cada móvel, das entradas se chega a 80% ou mais do piso livre do cômodo (senão o móvel sai);
 * - a DENSIDADE pelo estado do prédio: os móveis que fecham o caminho cobrem até 15% (o destruído) a 40% (o inteiro) do piso;
 * - o ESTADO de cada móvel pelo estado do prédio: o mais destruído tem mais gastos e tombados; a loja saqueada (12% das vendinhas), quase
 *   tudo tombado;
 * - tudo só no AR do Volume (o Mobiliar ainda confere o ar do mundo e desvia dos veículos).
 * As receitas: o ENCOSTADO (a corrida de prateleiras numa parede, virada para dentro; as prateleiras também no vidro), as FILEIRAS (as
 * gôndolas, as baias, as carteiras, os bancos de igreja, as cadeiras de espera, com o corredor), o BALCÃO perto da entrada (na recepção,
 * perto da porta da FRENTE), as ILHAS e os GRUPOS de mesas, as MESAS com as cadeiras em volta, os CANTOS, a VITRINE e o SOLTO.
 * O sorteio é próprio (SplittableRandom com o SAL da decoração, pela semente do prédio): não mexe no desenho das Ruínas. Os números são
 * proposta do agente.
 */
public final class Interiores {
	/** O sal da decoração (o sorteio próprio, como o do Arquiteto.guardar). */
	static final long SAL = 0xDEC0_7A_C0_1AL;
	/** O sal das CARAS (o que a loja era, o que cada loja do shopping era): um sorteio à parte, que não mexe no dos móveis. */
	static final long SAL_DAS_CARAS = 0xCA2A_5DA_10AL;
	/** A fração das vendinhas que já foram saqueadas: as prateleiras no chão. */
	static final double SAQUEADA = 0.12;
	/** O caminho: das entradas se chega a esta fração do piso livre. */
	static final double CAMINHO = 0.8;
	/** O corredor do shopping: o cômodo deste tamanho para cima (o resto são as lojas). */
	static final int CORREDOR_DO_SHOPPING = 120;

	private Interiores() {
	}

	/**
	 * Um móvel no mundo: o lugar, o tipo, o rumo (0 norte, 1 leste, 2 sul, 3 oeste: para onde a frente olha), o estado, no duplo os pés e,
	 * desde a parte 2 (17/10/2026), a VARIANTE desenhada (0: o desenho de antes; o BlocoMovelComVariante). Os de parede (Mobilia.naParede)
	 * têm o y do piso do cômodo, como todos, e vão no bloco de cima dele: podem dividir a célula com o móvel do chão.
	 */
	public record Movel(int x, int y, int z, Mobilia mobilia, int rumo, Mobilia.Estado estado, boolean pes, int variante) {
		/** O móvel sem variante (a 0: o desenho de antes). */
		public Movel(int x, int y, int z, Mobilia mobilia, int rumo, Mobilia.Estado estado, boolean pes) {
			this(x, y, z, mobilia, rumo, estado, pes, 0);
		}
	}

	/** Os cômodos do prédio: os de dentro, ou os pedaços a céu aberto (a praça, o parque). */
	public static List<Comodo> comodos(Predio p, Volume v) {
		Ambiente base = Ambiente.doTipo(p.tipo());
		List<Comodo> l;
		// a 3D (05/11/2026): os RESTOS do muro são ao ar, como a praça e a feira
		// a 4D (13/11/2026): a PLATAFORMA da estação também (a cara nova dela, pelo Ambiente.doNome)
		if (base == Ambiente.PRACA || base == Ambiente.FEIRA || base == Ambiente.RESTOS || base == Ambiente.PLATAFORMA_DA_ESTACAO) {
			l = Comodos.aoAr(v);
		} else if (base == Ambiente.SAGUAO) {
			// a parte 3 (a 1D, 18/10/2026): o térreo do terminal partido em saguão, revista e restituição; o hangar com o teto procurado mais alto
			l = InterioresDoAeroporto.comodos(p, v);
		} else if (base == Ambiente.HANGAR) {
			l = Comodos.de(v, InterioresDoAeroporto.ALCANCE_DO_HANGAR);
		} else {
			// o posto (a 4ª leva) e a oficina mecânica (16/10/2026): a oficina de piso de concreto debaixo da chapa também é cômodo
			l = p.tipo() == Predio.Tipo.POSTO || base == Ambiente.MECANICA ? Comodos.comOficina(v) : Comodos.de(v);
		}
		// a 4R (06/11/2026): a garagem da casa e as salas do posto de saúde (a zona do cômodo; nenhuma célula muda)
		Comodos4R.marcar(p, v, l);
		// a 3D (05/11/2026): os pedaços AO AR no FIM (o quintal, a varanda e a laje da casa; a quadra e o pátio da escola; o coreto; o cofre):
		// as receitas e os sorteios dos de antes não andam
		l = Interiores3D.comAoAr(p, v, l);
		// a 4A (06/11/2026): os pedaços das ALAS DE CIMA do terminal (a imigração, o free shop, a revistaria) no FIM, cortados da ala (que
		// fica no lugar dela, menor); as receitas de sempre leem a lista sem o corte (semCorte): nada delas anda
		return Aeroporto4A.cortar(p, v, l);
	}

	/**
	 * A lista de antes do corte da 4A (as receitas de sempre leem esta: as alas de cima inteiras, sem os pedaços da 4A), ou a mesma lista
	 * (nada cortado).
	 */
	static List<Comodo> semCorte(List<Comodo> comodos) {
		return Aeroporto4A.semCorte(comodos);
	}

	/** As receitas de sempre (a 4A: o terminal cortado lê a lista sem o corte, e nada das receitas anda). */
	private static List<Movel> receitasDeAntes(Predio p, List<Comodo> comodos, Ambiente[] ambientes) {
		List<Comodo> antes = semCorte(comodos);
		return antes == comodos ? receitas(p, comodos, ambientes) : receitas(p, antes, ambientes(p, antes));
	}

	/**
	 * Os móveis do prédio (em coordenadas do mundo), ou a lista vazia (o tipo sem ambiente): as receitas e, desde a parte 2 (17/10/2026), o
	 * pós-passe (as variantes, a diretoria, os de parede, os novos do chão e a cena rara; os emprestados ficam no Mobiliado).
	 */
	public static List<Movel> de(Predio p, Volume v) {
		return mobiliado(p, v).moveis();
	}

	/**
	 * Os móveis das RECEITAS, antes do pós-passe da parte 2 (o de antes de 17/10/2026, igual: a prova da frente 2D é a digital destes no
	 * InterioresTest).
	 */
	public static List<Movel> deAntes(Predio p, Volume v) {
		Ambiente base = Ambiente.doTipo(p.tipo());
		if (base == Ambiente.NENHUM) {
			return List.of();
		}
		List<Comodo> comodos = comodos(p, v);
		return receitasDeAntes(p, comodos, ambientes(p, comodos));
	}

	/** O prédio mobiliado inteiro (as receitas e o pós-passe da parte 2). */
	public static Mobiliado mobiliado(Predio p, Volume v) {
		Ambiente base = Ambiente.doTipo(p.tipo());
		if (base == Ambiente.NENHUM) {
			return new Mobiliado(List.of(), List.of(), List.of(), null, -1);
		}
		List<Comodo> comodos = comodos(p, v);
		Ambiente[] ambientes = ambientes(p, comodos);
		return parteDois(p, v, comodos, ambientes, receitasDeAntes(p, comodos, ambientes));
	}

	/** As receitas de cada cômodo (o sorteio de sempre: o SAL pela semente do prédio; as caras e os cômodos não o usam). */
	private static List<Movel> receitas(Predio p, List<Comodo> comodos, Ambiente[] ambientes) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL));
		boolean saqueada = Ambiente.doTipo(p.tipo()) == Ambiente.VENDINHA && r.nextDouble() < SAQUEADA;
		return mobiliarComodos(comodos, ambientes, r, p.estado(), saqueada, p.frente(), p.x0(), p.piso(), p.z0(), false);
	}

	/**
	 * Os móveis dos cômodos, cada um pelo ambiente dele, em coordenadas do mundo (o canto em x0, y0, z0); 'semDuplo': nada de dois blocos
	 * (a obra girada da indústria: o Arranjo não sabe a divisa de chunk dela).
	 */
	static List<Movel> mobiliarComodos(List<Comodo> comodos, Ambiente[] ambientes, SplittableRandom r, double estado, boolean saqueada,
			Predio.Frente frente, int x0, int y0, int z0, boolean semDuplo) {
		List<Movel> saida = new ArrayList<>();
		for (int k = 0; k < comodos.size(); k++) {
			Comodo c = comodos.get(k);
			Ambiente a = ambientes[k];
			// a 3D (05/11/2026): os ambientes dela (os pedaços ao ar, a obra, os restos) não têm receita de sempre: são refeitos no pós-passe,
			// com o sorteio dela (o sorteio das receitas não anda)
			// a 4D (13/11/2026): os dela (a cabine, a plataforma, o armazém) e a GARAGEM da 4R (que nascia vazia: a receita dela é da 4D, no
			// refazer dela, com o sorteio dela; aqui, nada, como antes)
			if (a.da3D() || a.da4A() || a.da4D() || a == Ambiente.GARAGEM) {
				continue;
			}
			Arranjo arr = new Arranjo(c, estado, saqueada && a == Ambiente.VENDINHA, r, frente, a);
			arr.mundoX = x0;
			arr.mundoZ = z0;
			arr.semDuplo = semDuplo;
			mobiliar(arr, a);
			for (int i : c.celulas) {
				if (arr.ocupa[i] == null) {
					continue;
				}
				saida.add(new Movel(x0 + i % c.largura, y0 + c.y, z0 + i / c.largura, arr.ocupa[i], arr.rumo[i], arr.estado[i], arr.pes[i]));
			}
		}
		return saida;
	}

	// ----------------------------------------------------------------------------------------------------- o ambiente de cada cômodo

	/**
	 * A cara da LOJA de rua (o plano, seção 2; proposta do agente): a vendinha 26%, a roupa 17%, o bar 17%, o restaurante 13%, a lanchonete
	 * 13% e, desde a 4ª leva (16/10/2026), a lavanderia 7% e o cabeleireiro 7%.
	 */
	static Ambiente caraDaLoja(double u) {
		return u < 0.26 ? Ambiente.VENDINHA : u < 0.43 ? Ambiente.LOJA_DE_ROUPA : u < 0.60 ? Ambiente.BAR : u < 0.73 ? Ambiente.RESTAURANTE
				: u < 0.86 ? Ambiente.LANCHONETE : u < 0.93 ? Ambiente.LAVANDERIA : Ambiente.CABELEIREIRO;
	}

	/** A cara de uma loja do shopping (e do térreo do edifício): a roupa 40%, a lanchonete 20%, os eletrônicos 20%, a vendinha 20%. */
	static Ambiente caraDoShopping(double u) {
		return u < 0.40 ? Ambiente.LOJA_DE_ROUPA : u < 0.60 ? Ambiente.LANCHONETE : u < 0.80 ? Ambiente.ELETRONICOS : Ambiente.VENDINHA;
	}

	/**
	 * O ambiente de cada cômodo (na ordem da lista). O hospital: o maior cômodo do térreo é a recepção, o resto os quartos. A loja: o térreo tem a cara
	 * sorteada e o andar de cima é a casa do dono. O shopping e o terminal: o cômodo grande é o corredor; os outros, as lojas (cada uma com a
	 * cara dela); o maior de cima (fora do térreo), a praça de alimentação. A casa, o sobrado e o edifício: andar a andar, o maior é a
	 * sala, o segundo a cozinha, o menor pequeno o banheiro e o resto os quartos (o andar de cima da casa e do sobrado é só de quartos); o
	 * cômodo único é a quitinete; o térreo grande do edifício é uma loja.
	 */
	public static Ambiente[] ambientes(Predio p, List<Comodo> comodos) {
		Ambiente base = Ambiente.doTipo(p.tipo());
		Ambiente[] a = new Ambiente[comodos.size()];
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL_DAS_CARAS));
		Ambiente cara = p.tipo() == Predio.Tipo.LOJA ? caraDaLoja(r.nextDouble()) : base;
		boolean[] daCasa = new boolean[a.length];
		int yMax = 0;
		for (Comodo c : comodos) {
			yMax = Math.max(yMax, c.y);
		}
		// a recepção do hospital é UMA: o maior cômodo do térreo (com mais de 30 células); os outros do térreo são quartos. Do mesmo jeito,
		// a sala da frente da delegacia (o maior do térreo) e o refeitório do presídio (o maior do térreo, de 40 ou mais: a 3ª leva)
		int minimo = base == Ambiente.RECEPCAO ? 31 : base == Ambiente.CELA ? 40
				: base == Ambiente.DELEGACIA || base == Ambiente.MERCADO || base == Ambiente.MECANICA ? 0 : Integer.MAX_VALUE;
		// o salão da agência (16/10/2026): o cômodo do térreo mais perto da fachada (o balcão dos caixas o separa da área de trás)
		int salao = base == Ambiente.AGENCIA ? maisPertoDaFachada(p, comodos) : -1;
		int recepcao = -1;
		for (int k = 0; k < a.length; k++) {
			Comodo c = comodos.get(k);
			if (c.y == 1 && c.tamanho() >= minimo && !aoArDa3D(c) && (recepcao < 0 || c.tamanho() > comodos.get(recepcao).tamanho())) {
				recepcao = k;
			}
		}
		for (int k = 0; k < a.length; k++) {
			Comodo c = comodos.get(k);
			// a 3D (05/11/2026): o pedaço ao ar já sabe o que é (a zona: o quintal, a varanda, a laje, a quadra, o pátio, o coreto, o cofre)
			if (aoArDa3D(c)) {
				a[k] = c.zona;
				continue;
			}
			// a 4R (06/11/2026): a garagem da casa e as salas do posto de saúde (a zona que o Comodos4R marcou)
			if (Comodos4R.daZona(p, c)) {
				a[k] = c.zona;
				continue;
			}
			int andar = (c.y - 1) / Predio.ALTURA_DO_ANDAR;
			int n = c.tamanho();
			long hash = Povoados.mistura(p.semente() ^ SAL_DAS_CARAS ^ ((long) c.y << 32) ^ c.celulas[0]);
			double u = (hash >>> 11) * 0x1.0p-53;
			switch (base) {
				case RECEPCAO -> a[k] = k == recepcao ? Ambiente.RECEPCAO : Ambiente.ENFERMARIA;
				// a delegacia: a sala da frente; as salas pequenas (até 20) são as celas; as outras, mais salas de mesas
				case DELEGACIA -> a[k] = k == recepcao ? Ambiente.DELEGACIA : n < 4 ? Ambiente.NENHUM : n <= 20 ? Ambiente.CELA : Ambiente.DELEGACIA;
				// o presídio (quando o M4A3 trouxer o tipo): o refeitório e as celas
				case CELA -> a[k] = k == recepcao ? Ambiente.REFEITORIO : n < 4 ? Ambiente.NENHUM : Ambiente.CELA;
				// o mercado (a 4ª leva): o salão é o maior do térreo; os outros, o estoque do fundo
				case MERCADO -> a[k] = k == recepcao ? Ambiente.MERCADO : Ambiente.DEPOSITO;
				// o banco (16/10/2026): o salão da frente; os outros do térreo, a área dos caixas; os de cima, os escritórios
				case AGENCIA -> a[k] = k == salao ? Ambiente.AGENCIA : n < 4 ? Ambiente.NENHUM : c.y == 1 ? Ambiente.CAIXAS : Ambiente.ESCRITORIO;
				// a oficina mecânica (16/10/2026): o galpão é o maior do térreo; o resto (o escritório da frente), escritório
				case MECANICA -> a[k] = k == recepcao ? Ambiente.MECANICA : n < 4 ? Ambiente.NENHUM : Ambiente.ESCRITORIO;
				case VENDINHA -> {
					// o andar de cima da loja e o do sobrado do posto (o arranjo SOBRADO da 2P, 17/10/2026): a casa do dono
					if ((p.tipo() == Predio.Tipo.LOJA || p.tipo() == Predio.Tipo.POSTO) && andar > 0) {
						daCasa[k] = true;
					} else if (p.tipo() == Predio.Tipo.POSTO && c.piso[c.celulas[0]] == com.devilsden.ruinas.cidade.Peca.CONCRETO) {
						// a oficina do posto (a 4ª leva): o piso de concreto debaixo da chapa
						a[k] = Ambiente.OFICINA;
					} else {
						a[k] = cara;
					}
				}
				case SHOPPING -> a[k] = n >= CORREDOR_DO_SHOPPING ? Ambiente.SHOPPING : n >= 8 ? caraDoShopping(u) : Ambiente.NENHUM;
				// a parte 3 (a 1D): o terminal e o hangar do aeroporto, depois do laço (InterioresDoAeroporto.ambientes)
				case SAGUAO, HANGAR -> a[k] = Ambiente.NENHUM;
				case SALA -> {
					if (p.tipo() == Predio.Tipo.EDIFICIO && andar == 0 && n > 40) {
						a[k] = caraDoShopping(u);
					} else {
						daCasa[k] = true;
					}
				}
				default -> a[k] = base;
			}
		}
		if (base == Ambiente.SAGUAO || base == Ambiente.HANGAR) {
			InterioresDoAeroporto.ambientes(p, comodos, a);
		}
		if (base == Ambiente.SHOPPING && yMax > 1) {
			// a praça de alimentação: o maior cômodo de cima (fora do térreo), se tem 40 células ou mais
			int melhor = -1;
			for (int k = 0; k < a.length; k++) {
				Comodo c = comodos.get(k);
				if (c.y > 1 && c.tamanho() >= 40 && (melhor < 0 || c.tamanho() > comodos.get(melhor).tamanho())) {
					melhor = k;
				}
			}
			if (melhor >= 0) {
				a[melhor] = Ambiente.PRACA_DE_ALIMENTACAO;
			}
		}
		// a casa, andar a andar
		Map<Integer, List<Integer>> porAndar = new HashMap<>();
		for (int k = 0; k < a.length; k++) {
			if (daCasa[k]) {
				porAndar.computeIfAbsent(comodos.get(k).y, y -> new ArrayList<>()).add(k);
			}
		}
		for (Map.Entry<Integer, List<Integer>> e : porAndar.entrySet()) {
			boolean deCima = (e.getKey() - 1) / Predio.ALTURA_DO_ANDAR > 0 && p.tipo() != Predio.Tipo.EDIFICIO;
			casaDoAndar(comodos, e.getValue(), deCima, a);
		}
		return a;
	}

	/**
	 * A casa, andar a andar (a 4ª leva, 16/10/2026: antes era só pelo tamanho): o maior é a SALA; o BANHEIRO é o menor de até 12 com UMA porta
	 * só (sem nenhum assim, o menor de até 12); a COZINHA é o mais perto da sala pelas passagens do andar (de 6 ou mais; o empate, o maior);
	 * o resto, quartos. O andar de cima da casa e do sobrado: os quartos e o banheiro.
	 */
	private static void casaDoAndar(List<Comodo> comodos, List<Integer> indices, boolean deCima, Ambiente[] a) {
		List<Integer> bons = new ArrayList<>();
		for (int k : indices) {
			if (comodos.get(k).tamanho() < 4) {
				a[k] = Ambiente.NENHUM;
			} else {
				bons.add(k);
			}
		}
		bons.sort(Comparator.comparingInt((Integer k) -> -comodos.get(k).tamanho()).thenComparingInt(k -> k));
		if (bons.isEmpty()) {
			return;
		}
		if (bons.size() == 1) {
			int k = bons.get(0);
			a[k] = deCima ? Ambiente.QUARTO : comodos.get(k).tamanho() >= 12 ? Ambiente.QUITINETE : Ambiente.QUARTO;
			return;
		}
		int banheiro = -1;
		for (int i = bons.size() - 1; i >= 1 && banheiro < 0; i--) {
			Comodo c = comodos.get(bons.get(i));
			if (c.tamanho() <= 12 && c.portas == 1) {
				banheiro = bons.get(i);
			}
		}
		if (banheiro < 0 && comodos.get(bons.get(bons.size() - 1)).tamanho() <= 12) {
			banheiro = bons.get(bons.size() - 1);
		}
		int sala = bons.get(0);
		int cozinha = -1;
		if (!deCima) {
			int melhor = Integer.MAX_VALUE;
			for (int i = 1; i < bons.size(); i++) {
				int k = bons.get(i);
				if (k == banheiro || comodos.get(k).tamanho() < 6) {
					continue;
				}
				int d = Comodos.distancia(comodos.get(sala), comodos.get(k));
				if (d < melhor) {
					melhor = d;
					cozinha = k;
				}
			}
			for (int i = 1; i < bons.size() && cozinha < 0; i++) {
				if (bons.get(i) != banheiro) {
					cozinha = bons.get(i);
				}
			}
		}
		for (int k : bons) {
			a[k] = deCima ? Ambiente.QUARTO : k == sala ? Ambiente.SALA : k == cozinha ? Ambiente.COZINHA : Ambiente.QUARTO;
		}
		if (banheiro >= 0) {
			a[banheiro] = Ambiente.BANHEIRO;
		}
	}

	/**
	 * O cômodo do térreo mais perto da fachada (a menor profundidade de uma célula dele, no rumo da frente; no empate, o maior), ou -1: o
	 * salão da agência do banco (16/10/2026).
	 */
	static int maisPertoDaFachada(Predio p, List<Comodo> comodos) {
		int rumo = switch (p.frente()) {
			case NORTE -> 0;
			case LESTE -> 1;
			case SUL -> 2;
			case OESTE -> 3;
		};
		int melhor = -1;
		int menor = Integer.MAX_VALUE;
		for (int k = 0; k < comodos.size(); k++) {
			Comodo c = comodos.get(k);
			if (c.y != 1 || c.tamanho() < 4 || aoArDa3D(c)) {
				continue;
			}
			int d = Integer.MAX_VALUE;
			for (int i : c.celulas) {
				d = Math.min(d, Arranjo.profundidade(rumo, i % c.largura, i / c.largura));
			}
			if (d < menor || d == menor && c.tamanho() > comodos.get(melhor).tamanho()) {
				menor = d;
				melhor = k;
			}
		}
		return melhor;
	}

	/** O ambiente de um cômodo do prédio (o dev e a prévia: a mesma conta do de). */
	public static Ambiente ambiente(Predio p, List<Comodo> comodos, Comodo c) {
		return ambientes(p, comodos)[comodos.indexOf(c)];
	}

	/** O cômodo é um pedaço ao ar da 3D (a zona dele diz o que é)? */
	static boolean aoArDa3D(Comodo c) {
		return c.zona != null && c.zona.aoArDa3D();
	}

	// ----------------------------------------------------------------------------------------------------------- as receitas

	static void mobiliar(Arranjo a, Ambiente amb) {
		int n = a.c.tamanho();
		switch (amb) {
			case ESCRITORIO -> escritorio(a, n);
			case VENDINHA -> vendinha(a, n);
			case MERCADO -> mercado(a, n);
			case FARMACIA -> farmacia(a, n);
			case RECEPCAO -> recepcao(a, n);
			case ENFERMARIA -> enfermaria(a, n);
			case PRACA -> praca(a, n);
			case LOJA_DE_ROUPA -> lojaDeRoupa(a, n);
			case ELETRONICOS -> eletronicos(a, n);
			case BAR -> bar(a, n);
			case RESTAURANTE -> restaurante(a, n);
			case LANCHONETE -> lanchonete(a, n);
			case SHOPPING -> corredorDoShopping(a, n);
			case PRACA_DE_ALIMENTACAO -> pracaDeAlimentacao(a, n);
			case ESCOLA -> escola(a, n);
			case IGREJA -> igreja(a, n);
			case SALA -> sala(a, n);
			case QUARTO -> quarto(a, n);
			case COZINHA -> cozinha(a, n);
			case BANHEIRO -> banheiro(a, n);
			case QUITINETE -> quitinete(a, n);
			case DELEGACIA -> delegacia(a, n);
			case CELA -> cela(a, n);
			case BOMBEIROS -> bombeiros(a, n);
			case REFEITORIO -> refeitorio(a, n);
			case GALPAO -> galpao(a, n);
			case ESCRITORIO_DA_INDUSTRIA -> escritorioDaIndustria(a, n);
			case OFICINA -> oficina(a, n);
			case LAVANDERIA -> lavanderia(a, n);
			case CABELEIREIRO -> cabeleireiro(a, n);
			case DEPOSITO -> deposito(a, n);
			case AGENCIA -> agencia(a, n);
			case CAIXAS -> caixas(a, n);
			case MECANICA -> mecanica(a, n);
			case FEIRA -> feira(a, n);
			// a decoração parte 3 (o commit de reserva da onda 1 da decoração parte 3, 18/10/2026; a lista §7.4): as receitas novas nas classes por família
			case SAGUAO, ESPERA, RESTITUICAO, REVISTA, HANGAR -> InterioresDoAeroporto.receita(a, amb, n);
			case AREA_DE_SERVICO -> InterioresDaCasa.receita(a, amb, n);
			case ALOJAMENTO, SALA_DE_RADIO, PAIOL, GARAGEM_MILITAR, HANGAR_DO_CACA, TORRE_DA_BASE, GUARITA_MILITAR -> InterioresDaBase.receita(a, amb, n);
			case USINAGEM -> InterioresDaIndustria.receita(a, amb, n);
			case PLATAFORMA_DO_METRO, MEZANINO_DO_METRO, ACESSO_DO_METRO, VIA_DO_METRO -> InterioresDoMetro.receita(a, amb, n);
			// a onda 2 (a frente 2S, 30/10/2026): os setores do hospital
			case CORREDOR_DO_HOSPITAL, TRIAGEM, CONSULTORIO, LABORATORIO, FARMACIA_INTERNA, CENTRO_CIRURGICO, UTI -> InterioresDaSaude.receita(a, amb, n);
			// a onda 2 (a frente 2A, 31/10/2026): os cômodos do quartel, da delegacia e do presídio
			case GARAGEM_DOS_BOMBEIROS, PLANTAO, ALOJAMENTO_DOS_BOMBEIROS, INTERROGATORIO, ADMINISTRACAO, OFICINA_DO_PRESIDIO -> InterioresDaEmergencia.receita(a, amb, n);
			// a onda 3 (a frente 3D, 05/11/2026): as caras novas da loja, o quarto de criança, os pedaços ao ar, a obra e os restos (só no
			// refazer da 3D: as receitas de sempre não os chamam)
			case PADARIA, ACOUGUE, MATERIAL_DE_CONSTRUCAO, COFRE -> Comercio3D.receita(a, amb, n);
			case QUARTO_DE_CRIANCA, QUINTAL, VARANDA, LAJE_DA_CASA -> Casa3D.receita(a, amb, n);
			case OBRA, RESTOS -> Obra3D.receita(a, amb, n);
			case QUADRA, PATIO_DA_ESCOLA, CORETO -> Praca3D.receita(a, amb, n);
			// a onda 4 (a frente 4A, 06/11/2026): os pedaços das alas de cima do terminal e o vestiário da indústria (só no refazer da 4A)
			case IMIGRACAO, FREE_SHOP, REVISTARIA -> Aeroporto4A.receita(a, amb, n);
			case VESTIARIO -> Industria4A.receita(a, amb, n);
			// a onda 4 (a frente 4S, 12/11/2026): os setores e os cômodos promovidos da 4S (só no refazer da 4S)
			case RAIO_X, LAVANDERIA_HOSPITALAR, NECROTERIO -> Saude4S.receita(a, amb, n);
			case SALA_DE_PROVAS, CARTORIO, OFICINA_DE_COSTURA, LAVANDERIA_DO_PRESIDIO -> Emergencia4S.receita(a, amb, n);
			// a onda 4 (a frente 4D, 13/11/2026): a garagem da casa (a cara da 4R), a cabine da polícia, a plataforma e o armazém (só no refazer
			// da 4D: as receitas de sempre os pulam)
			case GARAGEM -> Casa4D.receita(a, amb, n);
			case BASE_COMUNITARIA, PLATAFORMA_DA_ESTACAO, ARMAZEM -> Praca4D.receita(a, amb, n);
			case NENHUM -> {
			}
		}
	}

	private static void escritorio(Arranjo a, int n) {
		if (n < 6) {
			if (a.r.nextDouble() < 0.5) {
				a.canto(a.r.nextBoolean() ? Mobilia.VASO_DE_PLANTA_SECA : Mobilia.ARQUIVO_DE_ACO);
			}
			return;
		}
		boolean baias = n >= 30 && a.r.nextDouble() < 0.55;
		a.corrida(Mobilia.ARQUIVO_DE_ACO, 1 + a.r.nextInt(3));
		if (a.r.nextDouble() < 0.6) {
			a.canto(Mobilia.BEBEDOURO_DE_GALAO);
		}
		for (int k = 1 + n / 60; k > 0; k--) {
			a.canto(Mobilia.VASO_DE_PLANTA_SECA);
		}
		if (n > 20 && a.r.nextDouble() < 0.5) {
			a.corrida(Mobilia.COPIADORA, 1);
		}
		if (a.r.nextDouble() < 0.4) {
			a.corrida(Mobilia.QUADRO_BRANCO, 1 + a.r.nextInt(2));
		}
		if (baias) {
			a.fileiras(Mobilia.MESA_DE_BAIA, 4, Mobilia.CADEIRA_GIRATORIA);
		} else if (n >= 16) {
			// a SALA (o retoque da 1ª leva): as mesas agrupadas, frente a frente, com as cadeiras de fora
			for (int k = Math.max(1, n / 30); k > 0; k--) {
				a.grupoDeMesas(Mobilia.MESA_DE_ESCRITORIO, Mobilia.CADEIRA_GIRATORIA);
			}
		} else {
			a.ilha(Mobilia.MESA_DE_ESCRITORIO, Mobilia.CADEIRA_GIRATORIA);
		}
		for (int k = a.r.nextInt(2 + n / 40); k > 0; k--) {
			a.solto(Mobilia.CADEIRA_GIRATORIA);
		}
		enfeites(a, 0.5, 0.2, 0.3);
		for (int k = n / 10; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
	}

	private static void vendinha(Arranjo a, int n) {
		if (n < 8) {
			// o depósito do fundo: os engradados e uma prateleira
			a.corrida(Mobilia.PRATELEIRA_DE_PAREDE, 2);
			a.canto(Mobilia.ENGRADADOS);
			return;
		}
		if (!a.saqueada) {
			a.balcao(2, 1 + a.r.nextInt(3), Mobilia.BALCAO_COM_CAIXA, Mobilia.BALCAO, false);
		}
		a.corrida(Mobilia.GELADEIRA_DE_BEBIDAS, 1 + a.r.nextInt(3));
		for (int k = 2 + n / 25; k > 0; k--) {
			a.corrida(Mobilia.PRATELEIRA_DE_PAREDE, 2 + a.r.nextInt(4));
		}
		if (n > 15 && a.r.nextDouble() < 0.6) {
			a.solto(Mobilia.FREEZER_HORIZONTAL);
		}
		if (n > 45) {
			a.fileiras(Mobilia.GONDOLA, 3, null);
		}
		for (int k = 1 + a.r.nextInt(2); k > 0; k--) {
			a.canto(Mobilia.ENGRADADOS);
		}
		if (a.r.nextDouble() < 0.6) {
			a.solto(Mobilia.BANQUINHO);
		}
		if (a.saqueada) {
			for (int k = 2 + n / 15; k > 0; k--) {
				a.solto(Mobilia.ENGRADADOS);
			}
			a.solto(Mobilia.CAIXA_DE_PAPELAO);
		}
	}

	/**
	 * O MERCADO (a 4ª leva, 16/10/2026: as fotos mostraram pouca gôndola): os CAIXAS em fila na frente (a 3 da fachada, de 3 em 3, a esteira
	 * no rumo de quem sai), as GÔNDOLAS em corredores do fundo até os caixas (as fileiras de través da fachada, a cada 3: a gôndola e o
	 * corredor de 2, com o corredor do meio nas fileiras compridas), as geladeiras e as prateleiras nas paredes, a banca do hortifrúti no
	 * canto, os carrinhos e as cestas largados perto dos caixas. A densidade do mercado é maior (Arranjo.densidade).
	 */
	private static void mercado(Arranjo a, int n) {
		if (n < 25) {
			a.corrida(Mobilia.PRATELEIRA_DE_PAREDE, 3);
			for (int k = 1 + a.r.nextInt(3); k > 0; k--) {
				a.canto(Mobilia.ENGRADADOS);
			}
			return;
		}
		int caixas = a.caixasNaFrente(Mobilia.CAIXA_DE_MERCADO, 2 + Math.min(4, n / 90));
		if (caixas == 0) {
			a.caixas(Mobilia.CAIXA_DE_MERCADO, 2 + Math.min(3, n / 120));
		}
		// as geladeiras no fundo (o encosto mais longe da porta) e numa parede do lado
		int[] fundo = a.longeDaFrente(Mobilia.GELADEIRA_DE_BEBIDAS);
		if (fundo != null) {
			a.continuar(fundo, Mobilia.GELADEIRA_DE_BEBIDAS, 4 + a.r.nextInt(6));
		}
		a.corrida(Mobilia.GELADEIRA_DE_BEBIDAS, 2 + a.r.nextInt(3));
		a.canto(Mobilia.BANCA_DE_CAIXOTES);
		a.corrida(Mobilia.BANCA_DE_CAIXOTES, 2);
		int gondolas = a.corredores(Mobilia.GONDOLA, 5, 3);
		if (gondolas < n / 12) {
			a.fileiras(Mobilia.GONDOLA, 3, null);
		}
		for (int k = 2 + n / 120; k > 0; k--) {
			a.corrida(Mobilia.PRATELEIRA_DE_PAREDE, 3 + a.r.nextInt(4));
		}
		for (int k = a.r.nextInt(3); k > 0; k--) {
			a.solto(Mobilia.FREEZER_HORIZONTAL);
		}
		for (int k = 2 + a.r.nextInt(4); k > 0; k--) {
			a.pertoDaFrente(Mobilia.CARRINHO_DE_COMPRAS, 6);
		}
		for (int k = 2 + a.r.nextInt(3); k > 0; k--) {
			a.solto(Mobilia.CESTA);
		}
		for (int k = n / 80; k > 0; k--) {
			a.solto(a.r.nextBoolean() ? Mobilia.CAIXA_DE_PAPELAO : Mobilia.LIXO_ESPALHADO);
		}
	}

	/** O ESTOQUE do fundo do mercado (a 4ª leva): as prateleiras porta-pallet nas paredes, os engradados, as caixas, o freezer, o carrinho. */
	private static void deposito(Arranjo a, int n) {
		if (n < 8) {
			a.corrida(Mobilia.PRATELEIRA_DE_PAREDE, 2);
			a.canto(Mobilia.ENGRADADOS);
			return;
		}
		for (int k = 1 + n / 30; k > 0; k--) {
			a.corrida(a.r.nextDouble() < 0.6 ? Mobilia.PRATELEIRA_PORTA_PALLET : Mobilia.PRATELEIRA_DE_PAREDE, 2 + a.r.nextInt(4));
		}
		for (int k = 2 + a.r.nextInt(3); k > 0; k--) {
			a.canto(Mobilia.ENGRADADOS);
		}
		for (int k = 2 + n / 25; k > 0; k--) {
			a.solto(a.r.nextDouble() < 0.7 ? Mobilia.CAIXA_DE_PAPELAO : Mobilia.ENGRADADOS);
		}
		if (a.r.nextDouble() < 0.5) {
			a.solto(Mobilia.FREEZER_HORIZONTAL);
		}
		if (a.r.nextDouble() < 0.5) {
			a.solto(Mobilia.CARRINHO_DE_COMPRAS);
		}
		a.solto(Mobilia.LIXO_ESPALHADO);
	}

	private static void farmacia(Arranjo a, int n) {
		if (n < 8) {
			a.corrida(Mobilia.PRATELEIRA_DE_REMEDIOS, 3);
			return;
		}
		a.balcao(2 + (n > 40 ? 1 : 0), 2 + a.r.nextInt(2), Mobilia.BALCAO_COM_CAIXA, Mobilia.BALCAO, false);
		a.corrida(Mobilia.CADEIRA_DE_ESPERA, 2 + a.r.nextInt(2));
		for (int k = 3 + n / 20; k > 0; k--) {
			a.corrida(Mobilia.PRATELEIRA_DE_REMEDIOS, 3 + a.r.nextInt(4));
		}
		if (n > 30) {
			a.fileiras(Mobilia.GONDOLA, 3, null);
		}
		a.canto(Mobilia.BALANCA_DE_FARMACIA);
		if (a.r.nextDouble() < 0.4) {
			a.solto(Mobilia.CESTA);
		}
	}

	static void recepcao(Arranjo a, int n) {
		// o retoque da 1ª leva: o balcão a 2 passos da porta da FRENTE (a fachada), virado para ela, e as fileiras de cadeiras viradas para
		// o balcão, atrás dele, com o corredor no meio
		// o retoque da 3ª leva (16/10/2026): as cadeiras VIRADAS PARA O BALCÃO (o rumo do meio do cômodo para ele), em fileiras a partir de 2
		// atrás dele, e o balcão virado para elas (o atendente de costas para a porta da frente, a espera de frente para o atendente)
		List<int[]> balcao = a.balcao(2, 3 + a.r.nextInt(2), Mobilia.BALCAO_COM_CAIXA, Mobilia.BALCAO, true);
		if (balcao.isEmpty()) {
			int rumo = a.rumoDaFrente();
			a.bancada(Mobilia.CADEIRA_DE_ESPERA, rumo, a.linhaDaFrente(), 4, 2, a.meioLateral(rumo), 1, 6 + n / 25);
		} else {
			int rumo = a.rumoPara(balcao);
			int linha = Integer.MIN_VALUE;
			double lat = 0;
			for (int[] b : balcao) {
				linha = Math.max(linha, Arranjo.profundidade(rumo, b[0], b[1]));
				lat += Arranjo.lateral(rumo, b[0], b[1]);
				a.virar(b[0], b[1], (rumo + 2) & 3);
			}
			a.bancada(Mobilia.CADEIRA_DE_ESPERA, rumo, linha, 2, 2, (int) Math.round(lat / balcao.size()), 1, 6 + n / 25);
		}
		for (int k = 2; k > 0; k--) {
			a.canto(Mobilia.VASO_DE_PLANTA_SECA);
		}
		if (a.r.nextDouble() < 0.6) {
			a.canto(Mobilia.BEBEDOURO_DE_GALAO);
		}
		for (int k = 1 + a.r.nextInt(2); k > 0; k--) {
			a.solto(Mobilia.CADEIRA_DE_RODAS);
		}
		enfeites(a, 0.8, 0.6, 0);
		for (int k = n / 25; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
	}

	/**
	 * A ENFERMARIA (a 4ª leva: a foto mostrou o quarto vazio): as camas na parede, mais juntas (uma a cada 7 células), cada uma com o soro
	 * ou o monitor ao lado da cabeceira (às vezes os dois) e, entre elas, o biombo; o armário de remédios, o carrinho, os cilindros, a
	 * cadeira do acompanhante, a cadeira de rodas, a cortina rasgada na janela e a papelada.
	 */
	private static void enfermaria(Arranjo a, int n) {
		if (n < 8) {
			a.canto(a.r.nextBoolean() ? Mobilia.CILINDRO_DE_OXIGENIO : Mobilia.CARRINHO_DE_EMERGENCIA);
			if (n >= 5 && a.r.nextDouble() < 0.6) {
				a.corrida(Mobilia.ARMARIO_DE_REMEDIOS, 1);
			}
			return;
		}
		a.camas(Mobilia.CAMA_HOSPITALAR, Math.max(1, n / 7));
		a.corrida(Mobilia.ARMARIO_DE_REMEDIOS, 1 + a.r.nextInt(3));
		for (int k = 1 + n / 25; k > 0; k--) {
			a.solto(Mobilia.BIOMBO);
		}
		a.solto(Mobilia.CARRINHO_DE_EMERGENCIA);
		for (int k = 1 + a.r.nextInt(3); k > 0; k--) {
			a.canto(Mobilia.CILINDRO_DE_OXIGENIO);
		}
		for (int k = 1 + n / 30; k > 0; k--) {
			a.solto(Mobilia.CADEIRA_DE_ESPERA);
		}
		if (a.r.nextDouble() < 0.6) {
			a.solto(Mobilia.CADEIRA_DE_RODAS);
		}
		if (a.r.nextDouble() < 0.5) {
			a.solto(Mobilia.SUPORTE_DE_SORO);
		}
		a.naJanela(Mobilia.CORTINA_RASGADA, 1 + n / 20);
		for (int k = n / 20; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
	}

	private static void praca(Arranjo a, int n) {
		if (n < 10) {
			return;
		}
		a.bancos(Math.max(2, n / 45));
		a.parquinho();
		for (int k = 1 + n / 250; k > 0; k--) {
			a.solto(Mobilia.MESA_DE_JOGOS);
		}
		a.solto(Mobilia.BEBEDOURO_SECO);
		for (int k = n / 120; k > 0; k--) {
			a.solto(Mobilia.LIXO_ESPALHADO);
		}
	}

	// ------------------------------------------------------------------------------------------------------- a 2ª leva: as lojas

	private static void lojaDeRoupa(Arranjo a, int n) {
		if (n < 8) {
			a.corrida(Mobilia.ARARA_DE_ROUPAS, 2);
			a.canto(Mobilia.CAIXA_DE_PAPELAO);
			return;
		}
		// os manequins na vitrine, virados para a rua
		a.vitrine(Mobilia.MANEQUIM, 1 + a.r.nextInt(3));
		a.balcao(2 + a.r.nextInt(2), 2, Mobilia.BALCAO_COM_CAIXA, Mobilia.BALCAO, false);
		for (int k = 2 + n / 20; k > 0; k--) {
			a.corrida(Mobilia.ARARA_DE_ROUPAS, 2 + a.r.nextInt(3));
		}
		if (n > 20) {
			a.fileiras(Mobilia.ARARA_DE_ROUPAS, 3, null, 3 + n / 15);
		}
		a.corrida(Mobilia.PRATELEIRA_DE_PAREDE, 1 + a.r.nextInt(2));
		if (a.r.nextDouble() < 0.5) {
			a.canto(Mobilia.MANEQUIM);
		}
		if (a.r.nextDouble() < 0.5) {
			a.solto(Mobilia.BANQUINHO);
		}
		for (int k = a.r.nextInt(3); k > 0; k--) {
			a.solto(Mobilia.CAIXA_DE_PAPELAO);
		}
	}

	private static void eletronicos(Arranjo a, int n) {
		if (n < 8) {
			a.corrida(Mobilia.PRATELEIRA_DE_PAREDE, 2);
			a.canto(Mobilia.CAIXA_DE_PAPELAO);
			return;
		}
		a.balcao(2, 2 + a.r.nextInt(2), Mobilia.BALCAO_COM_CAIXA, Mobilia.BALCAO_DE_VIDRO, false);
		a.corrida(Mobilia.TV_DE_TUBO, 2 + a.r.nextInt(3));
		a.corrida(Mobilia.PRATELEIRA_DE_PAREDE, 2 + a.r.nextInt(3));
		a.fileiras(Mobilia.BALCAO_DE_VIDRO, 4, null, 2 + n / 15);
		for (int k = 1 + a.r.nextInt(3); k > 0; k--) {
			a.solto(Mobilia.CAIXA_DE_PAPELAO);
		}
	}

	private static void bar(Arranjo a, int n) {
		if (n < 8) {
			a.canto(Mobilia.ENGRADADOS);
			a.canto(Mobilia.CADEIRAS_EMPILHADAS);
			return;
		}
		List<int[]> balcao = a.balcao(3, 2 + a.r.nextInt(3), Mobilia.BALCAO_COM_CAIXA, Mobilia.BALCAO, false);
		a.banquetas(balcao, Mobilia.BANQUINHO, 0.7);
		a.corrida(Mobilia.GELADEIRA_DE_BEBIDAS, 1 + a.r.nextInt(2));
		a.corrida(Mobilia.PRATELEIRA_DE_PAREDE, 1 + a.r.nextInt(2));
		if (n > 30 && a.r.nextDouble() < 0.55) {
			a.duploSolto(Mobilia.MESA_DE_SINUCA);
		}
		for (int k = Math.max(1, n / 12); k > 0; k--) {
			a.mesaComCadeiras(Mobilia.MESA_DE_BAR, Mobilia.CADEIRA_DE_PLASTICO, 0.6);
		}
		for (int k = 1 + a.r.nextInt(2); k > 0; k--) {
			a.canto(Mobilia.CADEIRAS_EMPILHADAS);
		}
		a.canto(Mobilia.ENGRADADOS);
		for (int k = 1 + a.r.nextInt(3); k > 0; k--) {
			a.solto(Mobilia.GARRAFAS_QUEBRADAS);
		}
	}

	private static void restaurante(Arranjo a, int n) {
		if (n < 8) {
			// a cozinha do fundo
			a.corrida(Mobilia.FOGAO_INDUSTRIAL, 2);
			a.corrida(Mobilia.GELADEIRA_DE_BEBIDAS, 1);
			return;
		}
		a.corrida(Mobilia.FOGAO_INDUSTRIAL, 1 + a.r.nextInt(2));
		a.balcao(2, 2, Mobilia.BALCAO_COM_CAIXA, Mobilia.BALCAO, false);
		a.corrida(Mobilia.GELADEIRA_DE_BEBIDAS, 1);
		for (int k = Math.max(1, n / 10); k > 0; k--) {
			a.mesaComCadeiras(Mobilia.MESA_DE_RESTAURANTE, Mobilia.CADEIRA_DE_MADEIRA, 0.65);
		}
		a.canto(Mobilia.CADEIRAS_EMPILHADAS);
		a.canto(Mobilia.VASO_DE_PLANTA_SECA);
		enfeites(a, 0.9, 0.5, 0.4);
		if (a.r.nextDouble() < 0.5) {
			a.solto(Mobilia.GARRAFAS_QUEBRADAS);
		}
	}

	private static void lanchonete(Arranjo a, int n) {
		if (n < 8) {
			a.corrida(Mobilia.FOGAO_INDUSTRIAL, 1);
			a.canto(Mobilia.ENGRADADOS);
			return;
		}
		List<int[]> balcao = a.balcao(2, 3 + a.r.nextInt(2), Mobilia.BALCAO_COM_CAIXA, Mobilia.BALCAO, false);
		a.banquetas(balcao, Mobilia.BANQUINHO, 0.6);
		a.corrida(Mobilia.FOGAO_INDUSTRIAL, 1 + a.r.nextInt(2));
		a.corrida(Mobilia.GELADEIRA_DE_BEBIDAS, 1 + a.r.nextInt(2));
		for (int k = n / 14; k > 0; k--) {
			a.mesaComCadeiras(Mobilia.MESA_DE_LANCHONETE, Mobilia.CADEIRA_DE_PLASTICO, 0.5);
		}
		a.solto(Mobilia.LIXO_ESPALHADO);
	}

	private static void corredorDoShopping(Arranjo a, int n) {
		for (int k = 1 + n / 400; k > 0; k--) {
			a.duploNaParede(Mobilia.ESCADA_ROLANTE);
		}
		for (int k = Math.max(2, n / 45); k > 0; k--) {
			a.solto(Mobilia.BANCO_DE_SHOPPING);
		}
		for (int k = 2 + n / 120; k > 0; k--) {
			a.canto(Mobilia.VASO_DE_PLANTA_SECA);
		}
		for (int k = 1 + n / 150; k > 0; k--) {
			a.solto(Mobilia.LIXEIRA_DE_POSTE);
		}
		if (a.r.nextDouble() < 0.5) {
			a.solto(Mobilia.MANEQUIM);
		}
		for (int k = n / 50; k > 0; k--) {
			a.solto(a.r.nextBoolean() ? Mobilia.LIXO_ESPALHADO : Mobilia.PAPELADA);
		}
		if (a.r.nextDouble() < 0.4) {
			a.solto(Mobilia.CARRINHO_DE_COMPRAS);
		}
		for (int k = 1 + n / 200; k > 0; k--) {
			a.canto(Mobilia.VASO_DECORATIVO);
		}
	}

	private static void pracaDeAlimentacao(Arranjo a, int n) {
		a.corrida(Mobilia.BALCAO_COM_CAIXA, 1);
		a.corrida(Mobilia.BALCAO, 3);
		a.corrida(Mobilia.FOGAO_INDUSTRIAL, 2);
		for (int k = Math.max(2, n / 12); k > 0; k--) {
			a.mesaComCadeiras(Mobilia.MESA_DE_LANCHONETE, Mobilia.CADEIRA_DE_PLASTICO, 0.55);
		}
		for (int k = 1 + n / 120; k > 0; k--) {
			a.canto(Mobilia.LIXEIRA_DE_POSTE);
		}
		for (int k = n / 30; k > 0; k--) {
			a.solto(Mobilia.LIXO_ESPALHADO);
		}
	}

	// ----------------------------------------------------------------------------------------------- a escola e a igreja

	private static void escola(Arranjo a, int n) {
		if (n < 8) {
			a.corrida(Mobilia.ESTANTE_DE_LIVROS, 2);
			return;
		}
		if (n >= 100) {
			// o pátio coberto, a galeria: os bancos nas paredes, o bebedouro seco, o lixo
			for (int k = 2 + n / 80; k > 0; k--) {
				a.corrida(Mobilia.BANCO_DE_SHOPPING, 2 + a.r.nextInt(3));
			}
			a.canto(Mobilia.BEBEDOURO_SECO);
			for (int k = n / 60; k > 0; k--) {
				a.solto(Mobilia.LIXO_ESPALHADO);
			}
			return;
		}
		// a sala de aula: o quadro numa parede, a mesa do professor na frente dele e as carteiras em fileiras viradas para o quadro
		int[] quadro = a.corrida(Mobilia.QUADRO_NEGRO, 3);
		if (quadro != null) {
			int rb = quadro[2];
			int virada = (rb + 2) & 3;
			// as carteiras primeiro (a sala é pequena: a densidade acaba logo), a partir de 3 do quadro, fileira colada em fileira (a carteira já
			// tem a cadeira), com o corredor a cada 3 colunas; a mesa do professor entre elas e o quadro
			int lat = Arranjo.lateral(rb, quadro[0], quadro[1]);
			a.bancada(Mobilia.CARTEIRA, virada, Arranjo.profundidade(virada, quadro[0], quadro[1]), 3, 1, lat + 1, 3, Integer.MAX_VALUE);
			a.por(quadro[0] + Comodos.DX[rb], quadro[1] + Comodos.DZ[rb], Mobilia.MESA_DO_PROFESSOR, virada);
		} else {
			a.fileiras(Mobilia.CARTEIRA, 2, null);
		}
		a.corrida(Mobilia.ARMARIO_DE_ACO, 1 + a.r.nextInt(3));
		if (a.r.nextDouble() < 0.6) {
			a.corrida(Mobilia.ESTANTE_DE_LIVROS, 1 + a.r.nextInt(2));
		}
		for (int k = n / 20; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
	}

	private static void igreja(Arranjo a, int n) {
		if (n < 25) {
			// a sacristia
			a.corrida(Mobilia.ARMARIO_DE_ACO, 1);
			a.canto(Mobilia.CASTICAL);
			if (a.r.nextDouble() < 0.6) {
				a.solto(Mobilia.CADEIRA_DE_MADEIRA);
			}
			return;
		}
		// o altar no fundo (o encosto mais longe da porta da frente), virado para a porta; o ambão e os castiçais do lado; os bancos em
		// fileiras virados para o altar, com o corredor no meio
		int[] altar = a.longeDaFrente(Mobilia.ALTAR);
		int rumoDosBancos;
		int linha;
		int meio;
		if (altar != null) {
			int ra = altar[2];
			int lado = (ra + 1) & 3;
			a.por(altar[0] + Comodos.DX[lado], altar[1] + Comodos.DZ[lado], Mobilia.CASTICAL, ra);
			a.por(altar[0] - Comodos.DX[lado], altar[1] - Comodos.DZ[lado], Mobilia.CASTICAL, ra);
			a.por(altar[0] + 3 * Comodos.DX[lado] + Comodos.DX[ra], altar[1] + 3 * Comodos.DZ[lado] + Comodos.DZ[ra], Mobilia.AMBAO, ra);
			rumoDosBancos = (ra + 2) & 3;
			linha = Arranjo.profundidade(rumoDosBancos, altar[0], altar[1]);
			meio = Arranjo.lateral(ra, altar[0], altar[1]);
			a.bancada(Mobilia.BANCO_DE_IGREJA, rumoDosBancos, linha, 3, 2, meio, 1, Integer.MAX_VALUE);
		} else {
			a.fileiras(Mobilia.BANCO_DE_IGREJA, 2, null);
		}
		a.canto(Mobilia.PIA_BATISMAL);
		if (a.r.nextDouble() < 0.5) {
			a.canto(Mobilia.CASTICAL);
		}
	}

	// ------------------------------------------------------------------------------------------------------------ a casa

	private static void sala(Arranjo a, int n) {
		int[] tv = a.corrida(Mobilia.TV_DE_TUBO, 1);
		if (tv != null) {
			// o sofá de frente para a TV, a 3 ou 4 passos, e a mesa de centro no meio
			int rt = tv[2];
			int d = 3 + a.r.nextInt(2);
			int sx = tv[0] + d * Comodos.DX[rt];
			int sz = tv[1] + d * Comodos.DZ[rt];
			int lado = (rt + 1) & 3;
			int virado = (rt + 2) & 3;
			if (a.por(sx, sz, Mobilia.SOFA, virado)) {
				a.por(sx + Comodos.DX[lado], sz + Comodos.DZ[lado], Mobilia.SOFA, virado);
				if (a.r.nextDouble() < 0.5) {
					a.por(sx - Comodos.DX[lado], sz - Comodos.DZ[lado], Mobilia.SOFA, virado);
				}
			}
			a.por(tv[0] + 2 * Comodos.DX[rt], tv[1] + 2 * Comodos.DZ[rt], Mobilia.MESA_DE_CENTRO, rt);
			a.por(tv[0] + (d - 1) * Comodos.DX[rt] + 2 * Comodos.DX[lado], tv[1] + (d - 1) * Comodos.DZ[rt] + 2 * Comodos.DZ[lado], Mobilia.POLTRONA,
					(lado + 2) & 3);
		} else {
			a.corrida(Mobilia.SOFA, 3);
		}
		a.solto(Mobilia.TAPETE_SUJO);
		if (a.r.nextDouble() < 0.5) {
			a.corrida(Mobilia.ESTANTE_DE_LIVROS, 1 + a.r.nextInt(2));
		}
		if (a.r.nextDouble() < 0.4) {
			a.canto(Mobilia.VASO_DE_PLANTA_SECA);
		}
		enfeites(a, 0.8, 0.4, 0.7);
		lixoDeCasa(a, n);
	}

	private static void quarto(Arranjo a, int n) {
		boolean casal = n >= 12 && a.r.nextDouble() < 0.6;
		int[] cama = a.camas(casal ? Mobilia.CAMA_DE_CASAL : Mobilia.CAMA_DE_SOLTEIRO, 1);
		if (!casal && n >= 16 && a.r.nextDouble() < 0.5) {
			a.camas(Mobilia.CAMA_DE_SOLTEIRO, 1);
		}
		if (cama != null) {
			int lado = a.r.nextBoolean() ? (cama[2] + 1) & 3 : (cama[2] + 3) & 3;
			a.por(cama[0] + Comodos.DX[lado], cama[1] + Comodos.DZ[lado], Mobilia.CRIADO_MUDO, cama[2]);
		}
		a.corrida(Mobilia.GUARDA_ROUPA, 1 + (n > 14 ? a.r.nextInt(2) : 0));
		if (a.r.nextDouble() < 0.3) {
			a.solto(Mobilia.TAPETE_SUJO);
		}
		enfeites(a, 0.5, 0.1, 0.7);
		lixoDeCasa(a, n);
	}

	private static void cozinha(Arranjo a, int n) {
		// a parede da cozinha: o fogão, a pia e a geladeira lado a lado
		int[] pia = a.corrida(Mobilia.PIA_DE_COZINHA, 1 + a.r.nextInt(2));
		if (pia != null) {
			a.aoLado(pia, Mobilia.FOGAO);
			a.aoLado(pia, Mobilia.GELADEIRA);
		} else {
			a.corrida(Mobilia.FOGAO, 1);
			a.corrida(Mobilia.GELADEIRA, 1);
		}
		if (n >= 10) {
			a.mesaComCadeiras(Mobilia.MESA_DE_JANTAR, Mobilia.CADEIRA_DE_MADEIRA, 0.7);
		}
		enfeites(a, 0.3, 0, 0.5);
		lixoDeCasa(a, n);
	}

	private static void banheiro(Arranjo a, int n) {
		a.corrida(Mobilia.PRIVADA, 1);
		a.corrida(Mobilia.PIA_DE_BANHEIRO, 1);
		if (n >= 6) {
			a.canto(Mobilia.BOX_DE_BANHEIRO);
		}
	}

	private static void quitinete(Arranjo a, int n) {
		a.camas(n >= 20 && a.r.nextBoolean() ? Mobilia.CAMA_DE_CASAL : Mobilia.CAMA_DE_SOLTEIRO, 1);
		int[] pia = a.corrida(Mobilia.PIA_DE_COZINHA, 1);
		if (pia != null) {
			a.aoLado(pia, Mobilia.FOGAO);
		}
		a.corrida(Mobilia.GELADEIRA, 1);
		if (n >= 16) {
			a.corrida(Mobilia.SOFA, 2);
			a.corrida(Mobilia.TV_DE_TUBO, 1);
		}
		if (n >= 24) {
			a.mesaComCadeiras(Mobilia.MESA_DE_JANTAR, Mobilia.CADEIRA_DE_MADEIRA, 0.5);
		}
		enfeites(a, 0.6, 0.2, 0.7);
		lixoDeCasa(a, n);
	}

	// ----------------------------------------------------------------------- a 3ª leva: a delegacia, a cela, os bombeiros, a indústria

	private static void delegacia(Arranjo a, int n) {
		if (n < 8) {
			a.corrida(Mobilia.ARQUIVO_DE_ACO, 2);
			return;
		}
		// o balcão de atendimento perto da porta da frente; a cela de grade num canto da sala grande; o armário de armas (vazio, fechado)
		a.balcao(2, 2 + a.r.nextInt(2), Mobilia.BALCAO, Mobilia.BALCAO, true);
		if (n >= 40 && a.r.nextDouble() < 0.7) {
			a.cela();
		}
		a.corrida(Mobilia.ARMARIO_DE_ARMAS, 1 + a.r.nextInt(2));
		a.corrida(Mobilia.ARQUIVO_DE_ACO, 2 + a.r.nextInt(3));
		for (int k = Math.max(1, n / 45); k > 0; k--) {
			a.grupoDeMesas(Mobilia.MESA_DE_ESCRITORIO, Mobilia.CADEIRA_GIRATORIA);
		}
		a.ilha(Mobilia.MESA_DE_ESCRITORIO, Mobilia.CADEIRA_DE_MADEIRA);
		a.corrida(Mobilia.CADEIRA_DE_ESPERA, 2 + a.r.nextInt(2));
		if (a.r.nextDouble() < 0.5) {
			a.canto(Mobilia.BEBEDOURO_DE_GALAO);
		}
		for (int k = 1 + n / 12; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
	}

	private static void cela(Arranjo a, int n) {
		if (n <= 20) {
			// a sala pequena é a própria cela: o beliche e a privada de aço (a porta é a da sala)
			a.corrida(Mobilia.BELICHE, n >= 10 ? 2 : 1);
			a.canto(Mobilia.PRIVADA_DE_ACO);
			if (n >= 8 && a.r.nextDouble() < 0.5) {
				a.solto(Mobilia.LIXO_ESPALHADO);
			}
			return;
		}
		// a sala grande (o bloco de celas do presídio): as celas de grade nos cantos e o corredor no meio
		for (int k = Math.min(4, Math.max(1, n / 24)); k > 0; k--) {
			a.cela();
		}
		a.solto(Mobilia.LIXO_ESPALHADO);
		if (a.r.nextDouble() < 0.4) {
			a.solto(Mobilia.CADEIRA_DE_PLASTICO);
		}
	}

	private static void bombeiros(Arranjo a, int n) {
		if (n < 8) {
			a.corrida(Mobilia.ARMARIO_DE_BOMBEIRO, 2);
			return;
		}
		// o vestiário (os armários vermelhos, os capacetes no gancho), as mangueiras enroladas e secas, o banco e a mesa da prontidão
		a.corrida(Mobilia.ARMARIO_DE_BOMBEIRO, 3 + a.r.nextInt(4));
		a.corrida(Mobilia.CAPACETES_NO_GANCHO, 2 + a.r.nextInt(3));
		for (int k = 1 + n / 40; k > 0; k--) {
			a.corrida(Mobilia.MANGUEIRA_ENROLADA, 1 + a.r.nextInt(3));
		}
		a.canto(Mobilia.MANGUEIRA_ENROLADA);
		a.corrida(Mobilia.BANCO_DE_SHOPPING, 2);
		if (n >= 30) {
			a.mesaComCadeiras(Mobilia.MESA_DE_JANTAR, Mobilia.CADEIRA_DE_MADEIRA, 0.6);
		}
		if (a.r.nextDouble() < 0.5) {
			a.corrida(Mobilia.ARMARIO_DE_ACO, 1 + a.r.nextInt(2));
		}
		a.solto(Mobilia.MANGUEIRA_ENROLADA);
		for (int k = n / 30; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
	}

	private static void refeitorio(Arranjo a, int n) {
		if (n < 10) {
			a.corrida(Mobilia.FOGAO_INDUSTRIAL, 1);
			a.corrida(Mobilia.GELADEIRA, 1);
			return;
		}
		// o balcão do bandejão e a cozinha nas paredes; as mesas compridas (com os bancos presos) em fileiras, uma colada na outra
		a.corrida(Mobilia.BALCAO, 3 + a.r.nextInt(3));
		a.corrida(Mobilia.FOGAO_INDUSTRIAL, 1 + a.r.nextInt(2));
		a.corrida(Mobilia.GELADEIRA, 1);
		a.fileiras(Mobilia.MESA_DE_REFEITORIO, 2, null, 6 + n / 4);
		a.canto(Mobilia.LIXEIRA_DE_POSTE);
		if (a.r.nextDouble() < 0.5) {
			a.canto(Mobilia.BEBEDOURO_SECO);
		}
		for (int k = 1 + n / 40; k > 0; k--) {
			a.solto(Mobilia.LIXO_ESPALHADO);
		}
	}

	private static void galpao(Arranjo a, int n) {
		if (n < 12) {
			a.corrida(Mobilia.BANCADA_DE_FERRAMENTAS, 1);
			a.canto(Mobilia.TAMBOR);
			return;
		}
		// as prateleiras porta-pallet nas paredes e, no galpão grande, em fileiras com o corredor da empilhadeira (4); a bancada, o armário,
		// os tambores nos cantos e soltos, os engradados, as caixas, um pneu, o entulho
		for (int k = Math.min(8, 2 + n / 80); k > 0; k--) {
			a.corrida(Mobilia.PRATELEIRA_PORTA_PALLET, 3 + a.r.nextInt(5));
		}
		if (n >= 150) {
			a.fileiras(Mobilia.PRATELEIRA_PORTA_PALLET, 5, null, Math.min(60, n / 12));
		}
		a.corrida(Mobilia.BANCADA_DE_FERRAMENTAS, 1 + a.r.nextInt(3));
		a.corrida(Mobilia.ARMARIO_DE_ACO, 1 + a.r.nextInt(2));
		for (int k = 2 + a.r.nextInt(3); k > 0; k--) {
			a.canto(Mobilia.TAMBOR);
		}
		for (int k = Math.min(10, n / 60); k > 0; k--) {
			a.solto(Mobilia.TAMBOR);
		}
		a.canto(Mobilia.ENGRADADOS);
		for (int k = 1 + Math.min(6, n / 100); k > 0; k--) {
			a.solto(Mobilia.CAIXA_DE_PAPELAO);
		}
		if (a.r.nextDouble() < 0.5) {
			a.solto(Mobilia.PNEU_SOLTO);
		}
		for (int k = Math.min(4, n / 150); k > 0; k--) {
			a.solto(Mobilia.ENTULHO_SOLTO);
		}
		// a 4ª leva: o galpão grande não fica com o meio vazio (as bancadas e os carrinhos perto das máquinas, o quadro elétrico, os capacetes)
		for (int k = Math.min(8, n / 200); k > 0; k--) {
			a.solto(Mobilia.BANCADA_DE_FERRAMENTAS);
		}
		for (int k = Math.min(4, n / 400); k > 0; k--) {
			a.solto(Mobilia.CARRINHO_DE_FERRAMENTAS);
		}
		for (int k = Math.min(6, n / 250); k > 0; k--) {
			a.solto(a.r.nextBoolean() ? Mobilia.ENGRADADOS : Mobilia.CAIXA_DE_PAPELAO);
		}
		a.corrida(Mobilia.QUADRO_ELETRICO, 1 + a.r.nextInt(2));
		if (a.r.nextDouble() < 0.5) {
			a.corrida(Mobilia.CAPACETES_NO_GANCHO, 1);
		}
		a.solto(Mobilia.LIXO_ESPALHADO);
	}

	// ------------------------------------------------------------------- a 4ª leva: a sala de controle, a oficina, as caras novas da loja

	/**
	 * O ESCRITÓRIO DA INDÚSTRIA (a 4ª leva: a foto mostrou o escritório igual ao da cidade): a sala de controle, com os painéis de controle
	 * apagados em fila numa parede (a cadeira giratória na frente de cada um), os quadros elétricos, as bancadas de ferramentas, os
	 * arquivos e o armário de aço, os capacetes no gancho; a mesa (ou o grupo) só na sala grande; a papelada.
	 */
	private static void escritorioDaIndustria(Arranjo a, int n) {
		if (n < 6) {
			a.canto(a.r.nextBoolean() ? Mobilia.QUADRO_ELETRICO : Mobilia.ARQUIVO_DE_ACO);
			return;
		}
		int paineis = a.corridaComCadeiras(Mobilia.PAINEL_DE_CONTROLE, 2 + a.r.nextInt(3 + n / 30), Mobilia.CADEIRA_GIRATORIA, 0.8);
		a.corrida(Mobilia.QUADRO_ELETRICO, 1 + a.r.nextInt(3));
		a.corrida(Mobilia.BANCADA_DE_FERRAMENTAS, 1 + a.r.nextInt(2));
		a.corrida(Mobilia.ARQUIVO_DE_ACO, 1 + a.r.nextInt(3));
		if (a.r.nextDouble() < 0.6) {
			a.corrida(Mobilia.ARMARIO_DE_ACO, 1 + a.r.nextInt(2));
		}
		if (a.r.nextDouble() < 0.6) {
			a.corrida(Mobilia.CAPACETES_NO_GANCHO, 1 + a.r.nextInt(2));
		}
		if (paineis == 0 || n >= 30) {
			if (n >= 60) {
				a.grupoDeMesas(Mobilia.MESA_DE_ESCRITORIO, Mobilia.CADEIRA_GIRATORIA);
			} else {
				a.ilha(Mobilia.MESA_DE_ESCRITORIO, Mobilia.CADEIRA_GIRATORIA);
			}
		}
		if (a.r.nextDouble() < 0.4) {
			a.corrida(Mobilia.QUADRO_BRANCO, 1);
		}
		if (a.r.nextDouble() < 0.5) {
			a.canto(Mobilia.BEBEDOURO_DE_GALAO);
		}
		for (int k = a.r.nextInt(2 + n / 40); k > 0; k--) {
			a.solto(Mobilia.CADEIRA_GIRATORIA);
		}
		for (int k = n / 10; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
	}

	/** A OFICINA do posto (a 4ª leva): a bancada, as prateleiras, as pilhas de pneus nos cantos, o macaco, o carrinho de ferramentas, os tambores. */
	private static void oficina(Arranjo a, int n) {
		a.corrida(Mobilia.BANCADA_DE_FERRAMENTAS, 1 + a.r.nextInt(3));
		for (int k = 1 + a.r.nextInt(3); k > 0; k--) {
			a.canto(Mobilia.PILHA_DE_PNEUS);
		}
		a.corrida(Mobilia.PRATELEIRA_DE_PAREDE, 1 + a.r.nextInt(2));
		if (a.r.nextDouble() < 0.5) {
			a.corrida(Mobilia.QUADRO_ELETRICO, 1);
		}
		a.solto(Mobilia.CARRINHO_DE_FERRAMENTAS);
		a.solto(Mobilia.MACACO_HIDRAULICO);
		a.canto(Mobilia.TAMBOR);
		for (int k = 1 + a.r.nextInt(2); k > 0; k--) {
			a.solto(Mobilia.PNEU_SOLTO);
		}
		if (a.r.nextDouble() < 0.5) {
			a.corrida(Mobilia.ARMARIO_DE_ACO, 1);
		}
		if (a.r.nextDouble() < 0.5) {
			a.solto(Mobilia.ENGRADADOS);
		}
		a.solto(Mobilia.LIXO_ESPALHADO);
	}

	/** A LAVANDERIA (a cara nova da loja, a 4ª leva): as máquinas de lavar (secas) em fila nas paredes, o balcão, os cestos, o banco de espera. */
	private static void lavanderia(Arranjo a, int n) {
		if (n < 8) {
			a.corrida(Mobilia.MAQUINA_DE_LAVAR, 2);
			a.canto(Mobilia.CESTO_DE_ROUPA);
			return;
		}
		a.balcao(2, 2, Mobilia.BALCAO_COM_CAIXA, Mobilia.BALCAO, false);
		for (int k = 2 + n / 30; k > 0; k--) {
			a.corrida(Mobilia.MAQUINA_DE_LAVAR, 3 + a.r.nextInt(4));
		}
		if (n >= 30) {
			a.fileiras(Mobilia.MAQUINA_DE_LAVAR, 4, null, 4 + n / 20);
		}
		a.corrida(Mobilia.BANCO_DE_SHOPPING, 2);
		for (int k = 2 + a.r.nextInt(3); k > 0; k--) {
			a.solto(Mobilia.CESTO_DE_ROUPA);
		}
		if (a.r.nextDouble() < 0.5) {
			a.solto(Mobilia.CADEIRA_DE_PLASTICO);
		}
		a.naParede(Mobilia.QUADRO_NA_PAREDE, a.r.nextInt(2));
		a.solto(a.r.nextBoolean() ? Mobilia.PAPELADA : Mobilia.LIXO_ESPALHADO);
	}

	/**
	 * O CABELEIREIRO (a cara nova da loja, a 4ª leva): as bancadas com o espelho numa parede e, na frente de cada uma, a cadeira de
	 * cabeleireiro virada para o espelho; o secador de capacete, o balcão perto da porta, as cadeiras de espera, o vaso e o quadro.
	 */
	private static void cabeleireiro(Arranjo a, int n) {
		if (n < 8) {
			a.corrida(Mobilia.BANCADA_COM_ESPELHO, 1);
			a.canto(Mobilia.VASO_DECORATIVO);
			return;
		}
		a.balcao(2, 1 + a.r.nextInt(2), Mobilia.BALCAO_COM_CAIXA, Mobilia.BALCAO, false);
		for (int k = 1 + n / 30; k > 0; k--) {
			// a cadeira olha para o espelho (de costas para o meio da loja)
			a.corridaComCadeiras(Mobilia.BANCADA_COM_ESPELHO, 2 + a.r.nextInt(3), Mobilia.CADEIRA_DE_CABELEIREIRO, 0.9);
		}
		a.corrida(Mobilia.SECADOR_DE_CABELO, 1 + a.r.nextInt(2));
		a.corrida(Mobilia.CADEIRA_DE_ESPERA, 2 + a.r.nextInt(2));
		a.canto(Mobilia.VASO_DECORATIVO);
		a.naParede(Mobilia.QUADRO_NA_PAREDE, 1 + a.r.nextInt(2));
		if (a.r.nextDouble() < 0.5) {
			a.solto(Mobilia.CESTO_DE_ROUPA);
		}
		a.solto(a.r.nextBoolean() ? Mobilia.LIXO_ESPALHADO : Mobilia.PAPELADA);
	}

	// ------------------------------------------------------------- o comércio: o banco, a oficina mecânica e a feira (16/10/2026)

	/** A menor profundidade de uma célula do cômodo no rumo (a beira dele do lado para onde o rumo olha). */
	private static int linha(Arranjo a, int rumo) {
		int menor = Integer.MAX_VALUE;
		for (int i : a.c.celulas) {
			menor = Math.min(menor, Arranjo.profundidade(rumo, i % a.w, i / a.w));
		}
		return menor;
	}

	/**
	 * O SALÃO DA AGÊNCIA (16/10/2026; proposta do agente): a fila em frente do balcão dos caixas (duas fileiras de organizadores com a fita,
	 * o corredor da fila entre elas), as fileiras de cadeiras de espera viradas para o balcão, as mesas dos gerentes (a mesa e a cadeira
	 * giratória, a cadeira do cliente), os arquivos, o bebedouro, o vaso seco, o quadro e a papelada.
	 */
	private static void agencia(Arranjo a, int n) {
		if (n < 8) {
			a.corrida(Mobilia.CADEIRA_DE_ESPERA, 2);
			return;
		}
		int frente = a.rumoDaFrente();
		int balcao = (frente + 2) & 3;
		// a fila: os organizadores a 1 e a 3 do balcão (a fita corre de um para o outro), de 3 a 5 seguidos
		int fundo = linha(a, balcao);
		int comprimento = 3 + a.r.nextInt(3);
		for (int d : new int[] {1, 3}) {
			List<int[]> fileira = new ArrayList<>();
			for (int i : a.c.celulas) {
				int x = i % a.w;
				int z = i / a.w;
				if (Arranjo.profundidade(balcao, x, z) - fundo == d) {
					fileira.add(new int[] {x, z, Arranjo.lateral(balcao, x, z)});
				}
			}
			fileira.sort(Comparator.comparingInt(e -> e[2]));
			int postos = 0;
			for (int k = 0; k < fileira.size() && postos < comprimento; k++) {
				int[] e = fileira.get(k);
				if (k > 0 && postos == 0 && a.r.nextDouble() < 0.4) {
					continue;
				}
				postos += a.por(e[0], e[1], Mobilia.ORGANIZADOR_DE_FILA, frente) ? 1 : 0;
			}
		}
		// as cadeiras de espera viradas para o balcão, da 5ª fileira para a frente, com o corredor do meio
		a.bancada(Mobilia.CADEIRA_DE_ESPERA, balcao, fundo, 5, 2, a.meioLateral(balcao), 1, 3 + n / 12);
		for (int k = 1 + n / 35; k > 0; k--) {
			if (a.ilha(Mobilia.MESA_DE_ESCRITORIO, Mobilia.CADEIRA_GIRATORIA) && a.r.nextDouble() < 0.7) {
				a.solto(Mobilia.CADEIRA_DE_ESPERA);
			}
		}
		a.corrida(Mobilia.ARQUIVO_DE_ACO, 1 + a.r.nextInt(2));
		if (a.r.nextDouble() < 0.5) {
			a.canto(Mobilia.BEBEDOURO_DE_GALAO);
		}
		if (a.r.nextDouble() < 0.6) {
			a.canto(Mobilia.VASO_DE_PLANTA_SECA);
		}
		enfeites(a, 0.5, 0.3, 0.2);
		for (int k = 1 + n / 10; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
		if (a.r.nextDouble() < 0.5) {
			a.solto(Mobilia.LIXO_ESPALHADO);
		}
	}

	/** OS CAIXAS (atrás do balcão de vidro, 16/10/2026): as cadeiras giratórias viradas para o balcão, os gaveteiros, os arquivos, a papelada. */
	private static void caixas(Arranjo a, int n) {
		int frente = a.rumoDaFrente();
		a.bancada(Mobilia.CADEIRA_GIRATORIA, frente, a.linhaDaFrente(), 0, 99, a.meioLateral(frente), 2, 2 + n / 12);
		a.corrida(Mobilia.GAVETEIRO, 1 + a.r.nextInt(3));
		a.corrida(Mobilia.ARQUIVO_DE_ACO, 1 + a.r.nextInt(2));
		if (n >= 20 && a.r.nextDouble() < 0.5) {
			a.ilha(Mobilia.MESA_DE_ESCRITORIO, Mobilia.CADEIRA_GIRATORIA);
		}
		if (a.r.nextDouble() < 0.4) {
			a.solto(Mobilia.CADEIRA_GIRATORIA);
		}
		for (int k = 1 + n / 8; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
		if (a.r.nextDouble() < 0.4) {
			a.solto(Mobilia.CAIXA_DE_PAPELAO);
		}
	}

	/**
	 * A OFICINA MECÂNICA (o galpão da rua, 16/10/2026): as bancadas e as prateleiras nas paredes, as pilhas de pneus nos cantos, o compressor,
	 * o motor no cavalete, os macacos e os carrinhos de ferramentas, os tambores, os pneus soltos, o armário; a pequena, a receita do posto.
	 */
	private static void mecanica(Arranjo a, int n) {
		if (n < 16) {
			oficina(a, n);
			return;
		}
		// o compressor num canto (ou encostado numa parede), antes das pilhas de pneus, que ficam com os outros cantos
		if (a.r.nextDouble() < 0.75 && !a.canto(Mobilia.COMPRESSOR_DE_AR)) {
			a.corrida(Mobilia.COMPRESSOR_DE_AR, 1);
		}
		a.corrida(Mobilia.BANCADA_DE_FERRAMENTAS, 2 + Math.min(4, n / 40));
		for (int k = 2 + a.r.nextInt(3); k > 0; k--) {
			a.canto(Mobilia.PILHA_DE_PNEUS);
		}
		a.corrida(Mobilia.PILHA_DE_PNEUS, 1 + a.r.nextInt(3));
		a.corrida(Mobilia.PRATELEIRA_DE_PAREDE, 1 + a.r.nextInt(3));
		if (a.r.nextDouble() < 0.6) {
			a.solto(Mobilia.MOTOR_NO_CAVALETE);
		}
		a.corrida(Mobilia.QUADRO_ELETRICO, 1);
		a.corrida(Mobilia.ARMARIO_DE_ACO, 1 + a.r.nextInt(2));
		for (int k = 1 + a.r.nextInt(2); k > 0; k--) {
			a.solto(Mobilia.CARRINHO_DE_FERRAMENTAS);
		}
		for (int k = 1 + a.r.nextInt(2); k > 0; k--) {
			a.solto(Mobilia.MACACO_HIDRAULICO);
		}
		for (int k = 1 + a.r.nextInt(3); k > 0; k--) {
			a.canto(Mobilia.TAMBOR);
		}
		for (int k = 1 + a.r.nextInt(3); k > 0; k--) {
			a.solto(Mobilia.PNEU_SOLTO);
		}
		if (a.r.nextDouble() < 0.5) {
			a.solto(Mobilia.ENGRADADOS);
		}
		if (a.r.nextDouble() < 0.4) {
			a.solto(Mobilia.CAIXA_DE_PAPELAO);
		}
		a.solto(Mobilia.LIXO_ESPALHADO);
	}

	/**
	 * A FEIRA a céu aberto (16/10/2026): o lixo espalhado, os sacos de lixo, as caixas de papelão e os engradados nos corredores e nos becos,
	 * as cadeiras de plástico e o banquinho dos feirantes, o carrinho de feira largado. As barracas, as bancas e a lona são das Ruínas.
	 */
	private static void feira(Arranjo a, int n) {
		if (n < 10) {
			return;
		}
		for (int k = 1 + n / 40; k > 0; k--) {
			a.solto(Mobilia.LIXO_ESPALHADO);
		}
		for (int k = n / 70; k > 0; k--) {
			a.solto(a.r.nextBoolean() ? Mobilia.SACOS_DE_LIXO : Mobilia.SACO_DE_LIXO);
		}
		for (int k = n / 80; k > 0; k--) {
			a.solto(Mobilia.CAIXA_DE_PAPELAO);
		}
		for (int k = n / 70; k > 0; k--) {
			a.solto(Mobilia.ENGRADADOS);
		}
		for (int k = 1 + a.r.nextInt(3); k > 0; k--) {
			a.solto(Mobilia.CADEIRA_DE_PLASTICO);
		}
		if (a.r.nextDouble() < 0.4) {
			a.solto(Mobilia.BANQUINHO);
		}
		for (int k = a.r.nextInt(3); k > 0; k--) {
			a.solto(Mobilia.CARRINHO_DE_COMPRAS);
		}
	}

	/** O que enfeitava as paredes e as janelas (a 4ª leva): o quadro sem desenho, o vaso, a cortina rasgada; cada um com a chance dada. */
	private static void enfeites(Arranjo a, double quadro, double vaso, double cortina) {
		if (a.r.nextDouble() < quadro) {
			a.naParede(Mobilia.QUADRO_NA_PAREDE, 1 + a.r.nextInt(2));
		}
		if (a.r.nextDouble() < vaso) {
			a.canto(Mobilia.VASO_DECORATIVO);
		}
		if (a.r.nextDouble() < cortina) {
			a.naJanela(Mobilia.CORTINA_RASGADA, 1 + a.r.nextInt(3));
		}
	}

	/** A casa abandonada: a caixa de papelão, a papelada, o lixo. */
	private static void lixoDeCasa(Arranjo a, int n) {
		if (a.r.nextDouble() < 0.3) {
			a.solto(Mobilia.CAIXA_DE_PAPELAO);
		}
		if (n > 10 && a.r.nextDouble() < 0.4) {
			a.solto(a.r.nextBoolean() ? Mobilia.LIXO_ESPALHADO : Mobilia.PAPELADA);
		}
	}

	// ===================================================================================== a PARTE 2 (a atualização de variação, 17/10/2026)
	// O pedido do dono (16/10/2026, item 5): "identificar itens complementares aos já existentes"; no escritório, a impressora, o notebook, os
	// papéis no chão ou empilhados nas mesas, "a cadeira do chefe diferente da dos funcionários"; "o mesmo raciocínio vale para todos os
	// ambientes". O plano (docs/design/estudos/variacao/plano.md §6.2, com o corte 2 do §12): as quatro capacidades num PÓS-PASSE com o sal
	// próprio, depois das receitas (os cômodos aprovados não mudam: a digital do InterioresTest): VAR (a variante desenhada no móvel), CIMA
	// (o de parede no bloco de cima do piso), TETO (o bloco debaixo do teto) e EMP (o empréstimo de um bloco das Ruínas ou dos Carros); a
	// DIRETORIA; uma cena rara, a sala saqueada. Os números são proposta do agente.

	/** O sal do PÓS-PASSE da parte 2 (o plano §9.4): o sorteio próprio de cada cômodo, depois das receitas. */
	public static final long SAL_PARTE_2 = 0xDEC0_2A00_0000_2002L;
	/** O sal das CENAS raras (o plano §9.4): a escolha do cômodo da cena, no máximo uma por prédio. */
	public static final long SAL_CENAS = 0xCE4A_5A2A_0000_2003L;
	/** A chance da cadeira do chefe em cada ESCRITÓRIO (o andar de escritórios): o alvo, 40 a 70% deles (53% medido). */
	static final double CHEFE = 0.55;
	/**
	 * A chance do chefe (o delegado, o gerente) na DELEGACIA e no BANCO, o prédio inteiro: maior, porque em ~1/5 deles nenhuma mesa tem a cadeira
	 * na frente (o alvo é o mesmo, 40 a 70% dos prédios).
	 */
	static final double CHEFE_DO_PREDIO = 0.65;
	/**
	 * A chance da SALA SAQUEADA por cômodo elegível de 16 células ou mais (o escritório, a diretoria, a delegacia, a agência e os caixas; a
	 * crítica, ponto 12): ~47 escritórios de 16+ por caminhada de 10 km na vista de 64 (ER §3) × 0,5% ≈ 0,25, mais os outros: λ ≤ 0,5.
	 * ⛑ 17/10/2026, a autoauditoria 2A (as 60 caminhadas do VariedadeTest cheio, com a fonte decoracao2): com 0,5% saíram 0,52 por
	 * caminhada (acima do teto de 0,5), até 5 numa caminhada que corta o centro de uma metrópole, e duas a até 160 blocos em 6 das 60:
	 * a metade, 0,25%.
	 */
	public static final double SALA_SAQUEADA = 0.0025;

	/** O EMPRÉSTIMO (a capacidade EMP): o bloco de outro mod, posto como ele é (um desenho por objeto real: nada copiado). */
	public enum Emprestimo {
		/** A luminária de teto das estações do metrô (Ruínas, BlocosDoMetro): a forma 0 inteira, 1 pendurada (no bloco debaixo do teto), 2 caída. */
		LUMINARIA_DE_TETO,
		/** O varal com os panos (Ruínas, BlocosMilitares), de parede a parede, no bloco de cima do piso. */
		VARAL,
		/** A mala (Carros, BlocosCarros, o BlocoMiudo): a forma (0 deitada, 1 de pé, 2 aberta) + 3 × a cor (de 0 a 3). */
		MALA,
		/**
		 * Os MIÚDOS NOVOS dos Carros (a frente 2A, 31/10/2026; as malas novas da 2C, um desenho compartilhado da lista §4: a mala rígida de bordo
		 * e a grande, a bolsa de viagem; e o desencarcerador da garagem): a forma é a coisa do Miudos2C × 16 + a forma dela × 4 + a cor.
		 */
		MIUDO_DOS_CARROS
	}

	/**
	 * Um EMPRESTADO no mundo: o lugar (x, o y do PISO do cômodo, z), o bloco, o rumo (a luminária: 1 com o comprido em x, 0 em z), a forma e
	 * quantos blocos ACIMA do piso ele vai (a luminária pendurada: o bloco debaixo do teto; o varal: 1; a caída e a mala: 0).
	 */
	public record Emprestado(int x, int y, int z, Emprestimo qual, int rumo, int forma, int acima) {
	}

	/** As cenas raras da parte 2 (o corte 2 do plano §12: só a sala saqueada; o teto caído e a última rodada ficaram reservados). */
	public enum Cena {
		/** Os arquivos revirados, os papéis em 30 a 50% do chão livre, as cadeiras tombadas. */
		SALA_SAQUEADA,
		// a decoração parte 3, os nomes da 1D (o commit de reserva da onda 1 da decoração parte 3, 18/10/2026): nenhuma ainda nasce
		/** Debaixo do buraco do teto: o entulho e os móveis tombados e gastos (a pendência da parte 2). */
		TETO_CAIDO,
		/** O bar da última rodada: as garrafas e os copos em todas as mesas, as cadeiras tombadas, os cacos (a pendência da parte 2). */
		ULTIMA_RODADA,
		/** O mercado saqueado: as gôndolas, as prateleiras caídas, os produtos, as caixas arrombadas, as portas abertas. */
		MERCADO_SAQUEADO,
		// a onda 2 (a frente 2S, 30/10/2026): as cenas da saúde (InterioresDaSaude.cena)
		/** A farmácia saqueada: as prateleiras de remédio com o andar caído e tombadas, os remédios no chão, o armário aberto, as cestas. */
		FARMACIA_SAQUEADA,
		/** O corredor lotado: os leitos encostados nas paredes de um corredor do hospital (e a triagem lotada na recepção). */
		CORREDOR_LOTADO,
		// a onda 2 (a frente 2A, 31/10/2026): a cena do aeroporto (InterioresDoAeroporto.cena2A)
		/** A fila do último voo: a serpentina do check-in com as malas, as bolsas e os carrinhos de bagagem largados nas voltas, na ordem da fila. */
		FILA_DO_ULTIMO_VOO,
		// a onda 3 (a frente 3D, 05/11/2026): a festa junina que não aconteceu (Praca3D.bandeirinhas)
		/** As bandeirinhas: os cordões de alambrado a alambrado por cima da quadra da escola, as barracas, as cadeiras, a lenha apagada. */
		BANDEIRINHAS
	}

	/**
	 * O prédio MOBILIADO: os móveis (das receitas e do pós-passe), os emprestados, o ambiente de cada cômodo depois do pós-passe (na ordem do
	 * Interiores.comodos: a DIRETORIA aparece aqui, nunca no Interiores.ambientes) e a cena rara com o cômodo dela (-1 sem cena).
	 */
	public record Mobiliado(List<Movel> moveis, List<Emprestado> emprestados, List<Ambiente> ambientes, Cena cena, int comodoDaCena) {
	}

	/**
	 * A COMPLEMENTARIDADE (a auditoria do dono: "a decoração deve ser complementar ao ambiente"): os ambientes onde cada móvel novo da parte 2
	 * pode entrar (a coluna "onde" do EVD B3; o relógio também na sala, do EVD B4). O InterioresTest reprova o móvel fora da lista dele.
	 */
	public static final Map<Mobilia, Set<Ambiente>> ONDE = Map.of(
			Mobilia.CADEIRA_DE_DIRETOR, EnumSet.of(Ambiente.DIRETORIA, Ambiente.ESCRITORIO, Ambiente.DELEGACIA, Ambiente.AGENCIA,
					// a onda 2 (a 2A): a diretoria do presídio
					Ambiente.ADMINISTRACAO),
			Mobilia.CADEIRA_FIXA, EnumSet.of(Ambiente.DIRETORIA, Ambiente.DELEGACIA, Ambiente.AGENCIA,
					// a onda 2 (a 2A): a visita da diretoria do presídio e a cadeira do interrogatório
					Ambiente.ADMINISTRACAO, Ambiente.INTERROGATORIO),
			Mobilia.ARQUIVO_REVIRADO, EnumSet.of(Ambiente.ESCRITORIO, Ambiente.DIRETORIA, Ambiente.DELEGACIA, Ambiente.AGENCIA, Ambiente.CAIXAS,
					// a onda 2 (a 2A): a sala saqueada da administração do presídio
					Ambiente.ADMINISTRACAO),
			Mobilia.PAPEIS_ESPALHADOS, EnumSet.of(Ambiente.ESCRITORIO, Ambiente.DIRETORIA, Ambiente.DELEGACIA, Ambiente.AGENCIA, Ambiente.CAIXAS,
					Ambiente.RECEPCAO, Ambiente.ESCOLA,
					// a onda 2 (a 2S): os setores do hospital ganham o de antes dos públicos (o consultório, a farmácia interna)
					Ambiente.CONSULTORIO,
					// a onda 2 (a 2A): os cômodos novos dos públicos
					Ambiente.PLANTAO, Ambiente.INTERROGATORIO, Ambiente.ADMINISTRACAO,
					// a onda 3 (a 3D): as partituras soltas no piso do coreto
					Ambiente.CORETO,
					// a onda 4 (a 4A): os formulários no chão da imigração do terminal
					Ambiente.IMIGRACAO),
			Mobilia.RELOGIO_DE_PAREDE, EnumSet.of(Ambiente.ESCRITORIO, Ambiente.DIRETORIA, Ambiente.ESCOLA, Ambiente.RECEPCAO, Ambiente.AGENCIA,
					Ambiente.DELEGACIA, Ambiente.COZINHA, Ambiente.REFEITORIO, Ambiente.SALA,
					// a parte 3 (a 1D): o relógio parado do saguão e da sala de embarque
					Ambiente.SAGUAO, Ambiente.ESPERA,
					// a onda 2 (a 2S): o corredor, a triagem e o consultório do hospital
					Ambiente.CORREDOR_DO_HOSPITAL, Ambiente.TRIAGEM, Ambiente.CONSULTORIO,
					// a onda 2 (a 2A): o plantão, o alojamento e a administração
					Ambiente.PLANTAO, Ambiente.ALOJAMENTO_DOS_BOMBEIROS, Ambiente.ADMINISTRACAO,
					// a onda 3 (a 3D): a padaria e o açougue
					Ambiente.PADARIA, Ambiente.ACOUGUE),
			Mobilia.EXTINTOR, EnumSet.of(Ambiente.ESCRITORIO, Ambiente.DIRETORIA, Ambiente.ESCOLA, Ambiente.RECEPCAO, Ambiente.ENFERMARIA,
					Ambiente.AGENCIA, Ambiente.CAIXAS, Ambiente.DELEGACIA, Ambiente.BOMBEIROS, Ambiente.REFEITORIO, Ambiente.MERCADO, Ambiente.DEPOSITO,
					Ambiente.SHOPPING, Ambiente.PRACA_DE_ALIMENTACAO, Ambiente.OFICINA, Ambiente.MECANICA, Ambiente.FARMACIA, Ambiente.VENDINHA,
					Ambiente.LANCHONETE, Ambiente.RESTAURANTE, Ambiente.BAR, Ambiente.LOJA_DE_ROUPA, Ambiente.ELETRONICOS, Ambiente.LAVANDERIA,
					Ambiente.CABELEIREIRO, Ambiente.IGREJA,
					// a parte 3 (a 1D, 18/10/2026): o terminal, o hangar e a sala de controle da torre
					Ambiente.SAGUAO, Ambiente.ESPERA, Ambiente.RESTITUICAO, Ambiente.REVISTA, Ambiente.HANGAR, Ambiente.ESCRITORIO_DA_INDUSTRIA,
					// a onda 2 (a 2S): os setores do hospital
					Ambiente.CORREDOR_DO_HOSPITAL, Ambiente.TRIAGEM, Ambiente.CONSULTORIO, Ambiente.LABORATORIO, Ambiente.FARMACIA_INTERNA,
					Ambiente.CENTRO_CIRURGICO, Ambiente.UTI,
					// a onda 2 (a 2A): os cômodos novos do quartel e do presídio
					Ambiente.GARAGEM_DOS_BOMBEIROS, Ambiente.PLANTAO, Ambiente.ALOJAMENTO_DOS_BOMBEIROS, Ambiente.ADMINISTRACAO,
					Ambiente.OFICINA_DO_PRESIDIO,
					// a onda 3 (a 3D): as caras novas da loja
					Ambiente.PADARIA, Ambiente.ACOUGUE, Ambiente.MATERIAL_DE_CONSTRUCAO),
			Mobilia.ESPELHO_DE_BANHEIRO, EnumSet.of(Ambiente.BANHEIRO),
			Mobilia.BOTIJAO_DE_GAS, EnumSet.of(Ambiente.COZINHA, Ambiente.QUITINETE),
			Mobilia.CADEIRA_EM_LONGARINA, EnumSet.of(Ambiente.RECEPCAO, Ambiente.DELEGACIA, Ambiente.FARMACIA,
					// a onda 2 (a 2S): a espera curta do corredor do hospital
					Ambiente.CORREDOR_DO_HOSPITAL),
			Mobilia.LIVROS_CAIDOS, EnumSet.of(Ambiente.ESCOLA, Ambiente.SALA, Ambiente.IGREJA));

	/**
	 * A COMPLEMENTARIDADE DA PARTE 3 (o commit de reserva da onda 1 da decoração parte 3, 18/10/2026): a união das tabelas de cada família, cada uma na classe
	 * dela (a 1D: InterioresDoAeroporto, InterioresDoComercio, InterioresDaCasa; a 1F: InterioresDaBase, InterioresDoMetro,
	 * InterioresDaIndustria, LixoNasRuas.ONDE_DENTRO). A lista §7.4 propunha que o ONDE de cima virasse a união; ele fica o da parte 2, porque a
	 * fonte decoracao2 do medidor e o InterioresTest o leem como "os móveis da parte 2". O teste de cada frente reprova o móvel fora da lista dele.
	 */
	public static final Map<Mobilia, Set<Ambiente>> ONDE_DA_PARTE_3 = uniao(InterioresDoAeroporto.ONDE, InterioresDoComercio.ONDE,
			InterioresDaCasa.ONDE, InterioresDaBase.ONDE, InterioresDoMetro.ONDE, InterioresDaIndustria.ONDE, LixoNasRuas.ONDE_DENTRO,
			// a onda 2 (a frente 2S, 30/10/2026): a saúde e os interiores da base da 2S
			InterioresDaSaude.ONDE, InterioresDaBase.ONDE_DA_2S,
			// a onda 2 (a frente 2A, 31/10/2026): a emergência e o aeroporto por dentro da 2A
			InterioresDaEmergencia.ONDE, InterioresDoAeroporto.ONDE_DA_2A,
			// a onda 3 (a frente 3D, 05/11/2026): o comércio, a casa, a obra e a praça da 3D
			Comercio3D.ONDE, Casa3D.ONDE, Obra3D.ONDE, Praca3D.ONDE,
			// a onda 4 (a frente 4A, 06/11/2026): o aeroporto, a base, a indústria e a rua da 4A
			Aeroporto4A.ONDE, Base4A.ONDE, Industria4A.ONDE, Rua4A.ONDE,
			// a onda 4 (a frente 4S, 12/11/2026): a saúde e a emergência da 4S
			Saude4S.ONDE, Emergencia4S.ONDE,
			// a onda 4 (a frente 4D, 13/11/2026): o comércio, o escritório e o banco, a casa, a praça, a escola, a igreja e a estação da 4D; e os
			// cortes dentro dos prédios (os miúdos de verdade, o torno)
			Comercio4D.ONDE, Escritorio4D.ONDE, Casa4D.ONDE, Praca4D.ONDE, Cortes4D.ONDE,
			// a autoauditoria final (13/11/2026): o lixo acumulado no térreo aberto da torre e do shopping (o corte 5 da 4D, o Rua4D.noTerreo)
			Rua4D.ONDE_NO_TERREO);

	@SafeVarargs
	private static Map<Mobilia, Set<Ambiente>> uniao(Map<Mobilia, Set<Ambiente>>... tabelas) {
		Map<Mobilia, Set<Ambiente>> u = new java.util.EnumMap<>(Mobilia.class);
		for (Map<Mobilia, Set<Ambiente>> t : tabelas) {
			t.forEach((m, onde) -> u.computeIfAbsent(m, k -> EnumSet.noneOf(Ambiente.class)).addAll(onde));
		}
		return java.util.Collections.unmodifiableMap(u);
	}

	/** Os ambientes de cada empréstimo (a luminária nos públicos e no comércio, e uma no meio da cozinha e da quitinete). */
	public static final Map<Emprestimo, Set<Ambiente>> ONDE_EMPRESTADO = Map.of(
			Emprestimo.LUMINARIA_DE_TETO, EnumSet.of(Ambiente.ESCRITORIO, Ambiente.DIRETORIA, Ambiente.VENDINHA, Ambiente.MERCADO, Ambiente.FARMACIA,
					Ambiente.RECEPCAO, Ambiente.ENFERMARIA, Ambiente.LOJA_DE_ROUPA, Ambiente.ELETRONICOS, Ambiente.BAR, Ambiente.RESTAURANTE,
					Ambiente.LANCHONETE, Ambiente.SHOPPING, Ambiente.PRACA_DE_ALIMENTACAO, Ambiente.ESCOLA, Ambiente.IGREJA, Ambiente.DELEGACIA,
					Ambiente.BOMBEIROS, Ambiente.REFEITORIO, Ambiente.OFICINA, Ambiente.LAVANDERIA, Ambiente.CABELEIREIRO, Ambiente.DEPOSITO,
					Ambiente.AGENCIA, Ambiente.CAIXAS, Ambiente.MECANICA, Ambiente.COZINHA, Ambiente.QUITINETE,
					// a parte 3 (a 1D, 18/10/2026): o terminal (o pé-direito alto do saguão leva a grade inteira)
					Ambiente.SAGUAO, Ambiente.ESPERA, Ambiente.RESTITUICAO, Ambiente.REVISTA,
					// a onda 2 (a 2S): os setores do hospital (o centro cirúrgico não: a luz dele é o foco, no teto)
					Ambiente.CORREDOR_DO_HOSPITAL, Ambiente.TRIAGEM, Ambiente.CONSULTORIO, Ambiente.LABORATORIO, Ambiente.FARMACIA_INTERNA,
					Ambiente.UTI,
					// a onda 2 (a 2A): os cômodos novos do quartel, da delegacia e do presídio
					Ambiente.GARAGEM_DOS_BOMBEIROS, Ambiente.PLANTAO, Ambiente.ALOJAMENTO_DOS_BOMBEIROS, Ambiente.INTERROGATORIO,
					Ambiente.ADMINISTRACAO, Ambiente.OFICINA_DO_PRESIDIO,
					// a onda 3 (a 3D): as caras novas da loja
					Ambiente.PADARIA, Ambiente.ACOUGUE, Ambiente.MATERIAL_DE_CONSTRUCAO),
			// a parte 3 (a 1D): o varal da área de serviço; a mala esquecida no saguão, na espera e na restituição
			Emprestimo.VARAL, EnumSet.of(Ambiente.QUITINETE, Ambiente.LAVANDERIA, Ambiente.AREA_DE_SERVICO),
			Emprestimo.MALA, EnumSet.of(Ambiente.QUARTO, Ambiente.QUITINETE, Ambiente.SAGUAO, Ambiente.ESPERA, Ambiente.RESTITUICAO),
			// a onda 2 (a 2A): as malas novas da 2C na fila do último voo e o desencarcerador na garagem do quartel
			Emprestimo.MIUDO_DOS_CARROS, EnumSet.of(Ambiente.SAGUAO, Ambiente.GARAGEM_DOS_BOMBEIROS));

	/** Os ambientes da sala saqueada (o EVD B5; a sala de controle da indústria não tem o pós-passe). */
	static final Set<Ambiente> DA_SALA_SAQUEADA = EnumSet.of(Ambiente.ESCRITORIO, Ambiente.DIRETORIA, Ambiente.DELEGACIA, Ambiente.AGENCIA,
			Ambiente.CAIXAS,
			// a onda 2 (a 2A): a administração do presídio (a lista: "a sala saqueada na administração"; antes da 2A, nenhum cômodo do presídio era dela)
			Ambiente.ADMINISTRACAO);

	/** Um dado de 0 a 1 pela semente do prédio, o sal e a chave (a conta pura: o mesmo em qualquer ordem dos chunks). */
	static double dado(long semente, long sal, long chave) {
		return (Povoados.mistura(semente ^ sal ^ chave * 0x9E3779B97F4A7C15L) >>> 11) * 0x1.0p-53;
	}

	/** A chave de um cômodo (o y e a primeira célula). */
	static long chaveDoComodo(Comodo c) {
		return ((long) c.y << 32) ^ c.celulas[0];
	}

	/**
	 * O PÓS-PASSE da parte 2 (o plano §6.2): os móveis das receitas não saem do lugar; com o sorteio próprio (SAL_PARTE_2, um por cômodo) a
	 * parte 2 troca no lugar (a cadeira do chefe, a longarina, a variante do tampo, a cor da cadeira; na cena, o arquivo revirado e os
	 * tombados), põe os poucos novos do chão onde a densidade e o caminho ainda deixam (o mesmo Arranjo.por), as camadas passáveis (as folhas,
	 * os livros), os de parede (CIMA), as luminárias (TETO) e os emprestados (EMP).
	 */
	static Mobiliado parteDois(Predio p, Volume v, List<Comodo> comodos, Ambiente[] base, List<Movel> antes) {
		int n = comodos.size();
		if (n == 0) {
			return new Mobiliado(antes, List.of(), java.util.Collections.unmodifiableList(java.util.Arrays.asList(base.clone())), null, -1);
		}
		int w = comodos.get(0).largura;
		// os móveis de cada cômodo (pelo y do piso e pela célula)
		Map<Long, Integer> doComodo = new HashMap<>();
		for (int k = 0; k < n; k++) {
			Comodo c = comodos.get(k);
			for (int i : c.celulas) {
				doComodo.put(((long) c.y << 32) ^ i, k);
			}
		}
		List<List<Movel>> porComodo = new ArrayList<>();
		for (int k = 0; k < n; k++) {
			porComodo.add(new ArrayList<>());
		}
		for (Movel m : antes) {
			Integer k = doComodo.get(((long) (m.y() - p.piso()) << 32) ^ ((m.z() - p.z0()) * w + (m.x() - p.x0())));
			if (k != null) {
				porComodo.get(k).add(m);
			}
		}
		long semente = p.semente();
		// cada cômodo com os móveis das receitas de volta no Arranjo (o sorteio próprio de cada um)
		Sala[] salas = new Sala[n];
		for (int k = 0; k < n; k++) {
			Comodo c = comodos.get(k);
			if (base[k] == Ambiente.NENHUM) {
				continue;
			}
			SplittableRandom r = new SplittableRandom(Povoados.mistura(semente ^ SAL_PARTE_2 ^ chaveDoComodo(c) * 0x9E3779B97F4A7C15L));
			Arranjo a = new Arranjo(c, p.estado(), false, r, p.frente(), base[k]);
			a.mundoX = p.x0();
			a.mundoZ = p.z0();
			salas[k] = new Sala(a, p, v, base[k]);
			salas[k].carregar(porComodo.get(k));
		}
		// a parte 3 (a 1D, 18/10/2026): a ÁREA DE SERVIÇO, promovida antes do resto (o cômodo pequeno colado na cozinha troca a receita de quarto
		// pela dela, com o sorteio da parte 3; os outros cômodos não andam)
		InterioresDaCasa.areasDeServico(p, comodos, base, salas);
		// a onda 2 (a frente 2S, 30/10/2026): os SETORES DO HOSPITAL, promovidos do mesmo jeito (a sala do setor refeita com a receita dele e o
		// sorteio da 2S; as outras não andam)
		InterioresDaSaude.setores(p, comodos, base, salas);
		// a onda 2 (a frente 2A, 31/10/2026): os CÔMODOS da delegacia, do quartel e do presídio e a REVISTA do terminal, promovidos e refeitos
		// do mesmo jeito (o sorteio da 2A; os outros cômodos não andam)
		InterioresDaEmergencia.comodos(p, v, comodos, base, salas);
		// a onda 3 (a frente 3D, 05/11/2026): as CARAS NOVAS da loja e o QUARTO DE CRIANÇA, promovidos e refeitos do mesmo jeito; e os pedaços
		// ao ar, a obra e os restos (os ambientes da 3D, sem móvel nas receitas), refeitos com o sorteio da 3D (os outros cômodos não andam)
		Interiores3D.refazer(p, v, comodos, base, salas);
		// a onda 4 (a frente 4A, 06/11/2026): os pedaços das alas de cima do terminal (a imigração, o free shop, a revistaria), refeitos com o
		// sorteio da 4A (os outros cômodos não andam)
		Interiores4A.refazer(p, v, comodos, base, salas);
		// a onda 4 (a frente 4S, 12/11/2026): os setores do hospital que a 2S deixou (o raio-x, a lavanderia, o necrotério) e os cômodos da
		// delegacia e do presídio que a 2A deixou (a sala de provas, o cartório, a oficina de costura, a lavanderia), refeitos com o sorteio da
		// 4S (os outros cômodos não andam)
		Interiores4S.refazer(p, v, comodos, base, salas);
		// a onda 4 (a frente 4D, 13/11/2026): a garagem da casa (a tralha, fora da faixa do carro), a cabine da polícia, a plataforma e o armazém,
		// refeitos com o sorteio da 4D (os outros cômodos não andam)
		Interiores4D.refazer(p, v, comodos, base, salas);
		// a cadeira do CHEFE em cada andar de escritório (CHEFE dos andares): a sala de uma mesa só vira a DIRETORIA; sem ela, a sala pequena
		// sem mesa ganha a mesa do chefe (também DIRETORIA); sem nenhuma, no salão: a ilha do chefe longe da porta, ou a cadeira de diretor na
		// mesa (ou na baia) mais longe da porta
		Map<Integer, List<Integer>> andares = new java.util.TreeMap<>();
		for (int k = 0; k < n; k++) {
			// ⛑ 13/11/2026 (a autoauditoria final da decoração parte 3): só o cômodo que ainda é escritório (a frente que o promoveu antes, a sala de
			// provas e o cartório da 4S, já o refez: a cadeira de diretor no salão caía nele, fora da lista dela; a 1ª medida cheia achou uma)
			if (base[k] == Ambiente.ESCRITORIO && (salas[k].ambiente == Ambiente.ESCRITORIO || !RegraDaAutoauditoria.ativa())
					&& comodos.get(k).tamanho() >= 6) {
				andares.computeIfAbsent(comodos.get(k).y, y -> new ArrayList<>()).add(k);
			}
		}
		for (Map.Entry<Integer, List<Integer>> e : andares.entrySet()) {
			if (dado(semente, SAL_PARTE_2, 0xD12E_0000L + e.getKey()) >= CHEFE) {
				continue;
			}
			List<Integer> doAndar = new ArrayList<>(e.getValue());
			doAndar.sort(java.util.Comparator.comparingDouble(k -> dado(semente, SAL_PARTE_2, chaveDoComodo(comodos.get(k)))));
			boolean feito = false;
			for (int plano = 0; plano < 2 && !feito; plano++) {
				for (int k : doAndar) {
					int tam = comodos.get(k).tamanho();
					int mesas = salas[k].onde(Mobilia.MESA_DE_ESCRITORIO).size();
					if (tam < 60 && (plano == 0 ? mesas == 1 && salas[k].diretoria() : mesas == 0 && salas[k].diretoriaNova())) {
						salas[k].ambiente = Ambiente.DIRETORIA;
						feito = true;
						break;
					}
				}
			}
			if (!feito) {
				doAndar.sort(java.util.Comparator.comparingInt(k -> -comodos.get(k).tamanho()));
				for (int k : doAndar) {
					if (salas[k].chefeNoSalao()) {
						break;
					}
				}
			}
		}
		// a MESA DO CHEFE da delegacia e do banco (o delegado, o gerente): uma por prédio, a mesa com a cadeira na frente de menor dado
		Ambiente doPredio = Ambiente.doTipo(p.tipo());
		if ((doPredio == Ambiente.DELEGACIA || doPredio == Ambiente.AGENCIA) && dado(semente, SAL_PARTE_2, 0xC4EF_E000L) < CHEFE_DO_PREDIO) {
			double menor = 2;
			int qual = -1;
			int celula = -1;
			for (int k = 0; k < n; k++) {
				if (base[k] != Ambiente.DELEGACIA && base[k] != Ambiente.AGENCIA) {
					continue;
				}
				// ⛑ 13/11/2026 (a autoauditoria final da decoração parte 3): só o cômodo que ainda é o da delegacia ou do banco (a sala de
				// provas e o cartório da 4S, refeitos antes de uma sala da delegacia, ganhavam a mesa do delegado com a cadeira de diretor, fora da
				// lista dela: a medida cheia achou uma em 60 caminhadas)
				if (RegraDaAutoauditoria.ativa() && salas[k].ambiente != base[k]) {
					continue;
				}
				Comodo c = comodos.get(k);
				for (int i : salas[k].onde(Mobilia.MESA_DE_ESCRITORIO)) {
					double u = dado(semente, SAL_PARTE_2, ((long) c.y << 32) ^ i);
					if (salas[k].temCadeiraNaFrente(i) && u < menor) {
						menor = u;
						qual = k;
						celula = i;
					}
				}
			}
			if (qual >= 0) {
				salas[qual].mesaDoChefe(celula);
			}
		}
		// a CENA rara (a sala saqueada): no máximo uma por prédio, o primeiro cômodo elegível que o dado da cena escolhe
		int cena = -1;
		for (int k = 0; k < n && cena < 0; k++) {
			Comodo c = comodos.get(k);
			if (salas[k] != null && DA_SALA_SAQUEADA.contains(salas[k].ambiente) && c.tamanho() >= 16
					&& dado(semente, SAL_CENAS, chaveDoComodo(c)) < SALA_SAQUEADA) {
				cena = k;
				salas[k].salaSaqueada();
			}
		}
		Cena qual = cena >= 0 ? Cena.SALA_SAQUEADA : null;
		// a parte 3 (a 1D): as cenas novas, só sem a sala saqueada (no máximo uma por prédio; a sala saqueada não muda)
		if (cena < 0) {
			for (int k = 0; k < n && qual == null; k++) {
				Cena c3 = salas[k] == null ? null : cenaDaParteTres(semente, comodos.get(k), salas[k]);
				if (c3 != null) {
					qual = c3;
					cena = k;
				}
			}
		}
		for (int k = 0; k < n; k++) {
			if (salas[k] != null) {
				salas[k].completar();
			}
		}
		// a parte 3 (a 1D): o pós-passe dela, depois de tudo, com o sorteio próprio (SAL_PARTE_3): os estados aberto e quebrado, as variantes, os
		// novos, o berço, o carrinho do terminal e a cena nova
		parteTres(p, comodos, salas, qual, cena);
		// a B4 dos ajustes da Alpha (22/11/2026): NADA DENTRO DE NADA, o passe final do prédio, depois de todas as frentes e antes da saída (a
		// caixa real de cada móvel contra a dos vizinhos; o estado volta, senão sai o de menor prioridade; só tira, nenhum sorteio anda)
		if (RegraDaSobreposicao.ativa()) {
			nadaDentroDeNada(salas, antes);
		}
		List<Movel> moveis = new ArrayList<>();
		List<Emprestado> emprestados = new ArrayList<>();
		Ambiente[] fim = base.clone();
		for (int k = 0; k < n; k++) {
			if (salas[k] == null) {
				moveis.addAll(porComodo.get(k));
				continue;
			}
			salas[k].saida(moveis, emprestados);
			fim[k] = salas[k].ambiente;
		}
		return new Mobiliado(moveis, emprestados, java.util.Collections.unmodifiableList(java.util.Arrays.asList(fim)), qual, cena);
	}

	// ===================================================================================== a B4 (os ajustes da Alpha, 22/11/2026)
	// O pedido do dono (o print do extintor dentro da cadeira de pressão da farmácia): "seria preciso colocar uma lógica dentro da geração dos
	// blocos de decoração em que um objeto não pode entrar dentro do outro". A causa era a ordem dos passes: o de parede da parte 2 conferia o
	// móvel do chão que existia NAQUELA hora, e a parte 3 (a 4S) pôs a cadeira depois, sem olhar o de cima. O conserto é um lugar só, no fim:
	// o padrão do integrador (o pedido B4 §3); o dono pode mudar.

	/** O que entra na briga, do mais forte ao mais fraco: o duplo, o móvel do chão, a camada e o miúdo do chão, o de parede, do teto e do ar. */
	static int prioridadeNaBriga(CaixasDaMobilia.Peca p) {
		Mobilia m = p.mobilia;
		if (m.duplo()) {
			return 4;
		}
		return CaixasDaMobilia.noAlto(p) ? 1 : m.passavel() ? 2 : 3;
	}

	/**
	 * Das duas, a que perde a briga: a de menor prioridade; empatadas, a que não é das receitas de sempre (proposta da B4: o que define o
	 * cômodo fica, o acrescentado depois sai); depois a menor (o volume das caixas); por fim, a de depois na lista.
	 */
	static int quemSai(List<CaixasDaMobilia.Peca> pecas, int i, int j) {
		CaixasDaMobilia.Peca a = pecas.get(i);
		CaixasDaMobilia.Peca b = pecas.get(j);
		int pa = prioridadeNaBriga(a);
		int pb = prioridadeNaBriga(b);
		if (pa != pb) {
			return pa < pb ? i : j;
		}
		if (a.daReceita != b.daReceita) {
			return a.daReceita ? j : i;
		}
		double va = a.geometria() == null ? 0 : a.geometria().volume;
		double vb = b.geometria() == null ? 0 : b.geometria().volume;
		if (Math.abs(va - vb) > 1e-6) {
			return va < vb ? i : j;
		}
		return Math.max(i, j);
	}

	/** As peças com que a peça i briga hoje (o índice), as de fora não. */
	private static Set<Integer> brigasDe(List<CaixasDaMobilia.Peca> pecas, int i) {
		Set<Integer> s = new java.util.TreeSet<>();
		CaixasDaMobilia.Peca a = pecas.get(i);
		if (a.fora) {
			return s;
		}
		for (int j = 0; j < pecas.size(); j++) {
			CaixasDaMobilia.Peca b = pecas.get(j);
			if (j != i && !b.fora && Math.abs(b.x - a.x) <= 2 && Math.abs(b.y - a.y) <= 2 && Math.abs(b.z - a.z) <= 2
					&& CaixasDaMobilia.briga(a, b) > CaixasDaMobilia.TOLERANCIA) {
				s.add(j);
			}
		}
		return s;
	}

	/**
	 * O estado que VOLTA (o pedido B4 §3.4): o tombado fica de pé, o aberto fecha e, proposta da B4, o quebrado volta inteiro (a privada sem a
	 * tampa no box); todos gastos (o envelhecimento de 200 anos). Nunca no duplo (as duas metades mudariam juntas) nem no pendurado do teto (o
	 * tombado dele é o caído no chão: o estado muda o bloco dele). Null: nada volta.
	 */
	static Mobilia.Estado estadoQueVolta(CaixasDaMobilia.Peca p) {
		Mobilia.Estado e = p.estado();
		if (p.mobilia.duplo() || p.mobilia.noTeto()) {
			return null;
		}
		return e == Mobilia.Estado.TOMBADO || e == Mobilia.Estado.ABERTO || e == Mobilia.Estado.QUEBRADO ? Mobilia.Estado.GASTO : null;
	}

	/**
	 * Tenta resolver a briga (i, j) VOLTANDO O ESTADO de uma das duas, ou das duas (a de menor prioridade primeiro): vale só se a briga acaba e
	 * nenhuma briga nova nasce (as brigas da peça depois estão entre as de antes). Devolve se resolveu; senão, nada muda.
	 */
	private static boolean voltarEstado(List<CaixasDaMobilia.Peca> pecas, int i, int j) {
		int primeira = quemSai(pecas, i, j);
		int segunda = primeira == i ? j : i;
		int[][] tentativas = {{primeira}, {segunda}, {primeira, segunda}};
		for (int[] t : tentativas) {
			Mobilia.Estado[] antes = new Mobilia.Estado[t.length];
			List<Set<Integer>> brigasAntes = new ArrayList<>();
			boolean pode = true;
			for (int q = 0; q < t.length; q++) {
				CaixasDaMobilia.Peca x = pecas.get(t[q]);
				antes[q] = x.estado;
				pode &= estadoQueVolta(x) != null;
			}
			if (!pode) {
				continue;
			}
			for (int q : t) {
				brigasAntes.add(brigasDe(pecas, q));
			}
			for (int q : t) {
				pecas.get(q).estado = estadoQueVolta(pecas.get(q));
			}
			boolean ok = CaixasDaMobilia.briga(pecas.get(i), pecas.get(j)) <= CaixasDaMobilia.TOLERANCIA;
			for (int q = 0; q < t.length && ok; q++) {
				ok = brigasAntes.get(q).containsAll(brigasDe(pecas, t[q]));
			}
			if (ok) {
				return true;
			}
			for (int q = 0; q < t.length; q++) {
				pecas.get(t[q]).estado = antes[q];
			}
		}
		return false;
	}

	/**
	 * NADA DENTRO DE NADA (a frente B4, 22/11/2026): o PASSE FINAL do prédio, depois de todas as frentes (a parte 2, a parte 3 e as ondas) e
	 * antes da saída, sobre tudo o que foi posto nos cômodos (os do chão, os de parede, os do teto e os do ar; os emprestados das Ruínas e
	 * dos Carros não: outra família). A caixa real de cada móvel (CaixasDaMobilia, a tabela do lab) contra a dos vizinhos: cada par em que um
	 * entra no outro mais de 0,05 px (encostar não conta), fora o de propósito (as metades do duplo, as fileiras que emendam, a cortina de
	 * trilho), se resolve na ordem da lista, sem sortear nada (o "só tira, o sorteio não anda"):
	 * <ol>
	 * <li>primeiro VOLTA O ESTADO: o tombado fica de pé e o aberto fecha (gastos), se a briga acaba sem nascer outra;</li>
	 * <li>senão SAI a de menor prioridade: fica o duplo e o móvel grande do chão, sai o de parede (o do teto, o do ar) ou o miúdo (a camada do
	 * chão); empatadas, sai a menor; o duplo sai inteiro (nunca meia cama). No print: sai o extintor, fica a cadeira de pressão.</li>
	 * </ol>
	 * Conta pura, pelo prédio inteiro (também a briga de dois cômodos): o mesmo em qualquer ordem dos chunks.
	 */
	static void nadaDentroDeNada(Sala[] salas, List<Movel> receitas) {
		// os móveis das receitas de sempre (o lugar e o móvel): no empate de dois do chão, fica o da receita
		Set<String> daReceita = new java.util.HashSet<>();
		for (Movel m : receitas) {
			daReceita.add(m.x() + "," + m.y() + "," + m.z() + "," + m.mobilia());
		}
		List<CaixasDaMobilia.Peca> pecas = new ArrayList<>();
		// de onde veio cada peça: {a sala, o tipo (0 o chão, 1 a parede, 2 o teto, 3 o ar), a célula ou o índice na lista}
		List<int[]> origem = new ArrayList<>();
		for (int k = 0; k < salas.length; k++) {
			Sala s = salas[k];
			if (s == null) {
				continue;
			}
			for (int i : s.c.celulas) {
				if (s.a.ocupa[i] == null || s.emprestada[i]) {
					continue;
				}
				Movel m = s.movelDoChao(i);
				CaixasDaMobilia.Peca x = CaixasDaMobilia.Peca.de(m);
				x.daReceita = daReceita.contains(m.x() + "," + m.y() + "," + m.z() + "," + m.mobilia());
				pecas.add(x);
				origem.add(new int[] {k, 0, i});
			}
			List<List<Movel>> listas = List.of(s.deParede, s.deTeto, s.noAr);
			for (int t = 0; t < 3; t++) {
				for (int i = 0; i < listas.get(t).size(); i++) {
					pecas.add(CaixasDaMobilia.Peca.de(listas.get(t).get(i)));
					origem.add(new int[] {k, t + 1, i});
				}
			}
		}
		List<CaixasDaMobilia.Briga> brigas = CaixasDaMobilia.brigas(pecas);
		if (brigas.isEmpty()) {
			return;
		}
		for (CaixasDaMobilia.Briga b : brigas) {
			int i = b.a();
			int j = b.b();
			if (CaixasDaMobilia.briga(pecas.get(i), pecas.get(j)) <= CaixasDaMobilia.TOLERANCIA || voltarEstado(pecas, i, j)) {
				continue;
			}
			int sai = quemSai(pecas, i, j);
			CaixasDaMobilia.Peca x = pecas.get(sai);
			x.fora = true;
			if (x.mobilia.duplo()) {
				for (CaixasDaMobilia.Peca o : pecas) {
					o.fora |= CaixasDaMobilia.mesmoDuplo(x, o);
				}
			}
		}
		// o que mudou volta para as salas: o estado e o que saiu (as listas refeitas na mesma ordem)
		List<List<Movel>> novas = new ArrayList<>();
		for (int q = 0; q < pecas.size(); q++) {
			int[] o = origem.get(q);
			Sala s = salas[o[0]];
			CaixasDaMobilia.Peca x = pecas.get(q);
			if (o[1] == 0) {
				if (x.fora) {
					s.a.ocupa[o[2]] = null;
				} else {
					s.a.estado[o[2]] = x.estado();
				}
			}
		}
		for (int k = 0; k < salas.length; k++) {
			Sala s = salas[k];
			if (s == null) {
				continue;
			}
			List<List<Movel>> listas = List.of(s.deParede, s.deTeto, s.noAr);
			novas.clear();
			for (int t = 0; t < 3; t++) {
				novas.add(new ArrayList<>());
			}
			for (int q = 0; q < pecas.size(); q++) {
				int[] o = origem.get(q);
				if (o[0] != k || o[1] == 0 || pecas.get(q).fora) {
					continue;
				}
				Movel m = listas.get(o[1] - 1).get(o[2]);
				Mobilia.Estado e = pecas.get(q).estado();
				novas.get(o[1] - 1).add(e == m.estado() ? m : new Movel(m.x(), m.y(), m.z(), m.mobilia(), m.rumo(), e, m.pes(), m.variante()));
			}
			for (int t = 0; t < 3; t++) {
				listas.get(t).clear();
				listas.get(t).addAll(novas.get(t));
			}
		}
	}

	// ===================================================================================== a PARTE 3 (a decoração parte 3, a frente 1D, 18/10/2026)
	// O pedido do dono (17/10/2026, "Os cortes da variação e a decoração parte 3"; 18/10/2026, "Sem restrições inventadas"): o aeroporto por
	// dentro, o mercado quebrado e saqueado, os estados aberto e quebrado, as pendências da parte 2 e o berço. O plano: o plano-onda1 §4.5. Tudo
	// depois do pós-passe da parte 2, com o sorteio próprio de cada cômodo (SAL_PARTE_3): as receitas e a sala saqueada não mudam (a digital do
	// InterioresTest); a área de serviço é promovida antes (InterioresDaCasa.areasDeServico). Os números são proposta do agente.

	/** O sal do pós-passe da parte 3 (o plano-onda1 §2.4): as variantes, os estados aberto e quebrado, os novos, o berço (um sorteio por cômodo). */
	public static final long SAL_PARTE_3 = 0xDEC0_3A00_0000_3001L;
	/** As chaves das cenas novas no SAL_CENAS (o plano-onda1 §2.4; a sala saqueada não muda). */
	static final long CHAVE_TETO_CAIDO = 0xD3C0_0001L;
	static final long CHAVE_ULTIMA_RODADA = 0xD3C0_0002L;
	static final long CHAVE_MERCADO_SAQUEADO = 0xD3C0_0003L;
	/** A chance do MERCADO SAQUEADO por salão de mercado de 25 células ou mais (a lista: 3% dos mercados; ~4,5 mercados por caminhada). */
	public static final double MERCADO_SAQUEADO = 0.03;
	/** A chance da ÚLTIMA RODADA por bar de 8 ou mais com mesa de bar (a lista: 5% dos bares; ~5 bares por caminhada). */
	public static final double ULTIMA_RODADA = 0.05;
	/**
	 * A chance do TETO CAÍDO por cômodo de 6 ou mais com 2 células de buraco no teto ou mais (a lista: "metade dos buracos", com λ ≤ 0,5 por
	 * caminhada de 10 km). ⛑ 18/10/2026, a medida (InterioresTest.asCenasNovasFicamRaras): o buraco não é raro, ~20% dos cômodos o têm; com
	 * 3% saíam ~4 por caminhada (os ~830 cômodos mobiliados a até 64 do estudo da repetição); a "metade dos buracos" daria ~80. A chance da sala
	 * saqueada, 0,25%, dá λ ≈ 0,4: o teto caído fica raro, e não em metade dos buracos (o dono decide pelas fotos).
	 */
	public static final double TETO_CAIDO = 0.0025;
	/** O ABERTO (os que abrem, fora do tombado): de 25% (o prédio inteiro) a 40% (o destruído). */
	static final double ABERTO_MIN = 0.25;
	static final double ABERTO_MAX = 0.40;
	/** O QUEBRADO (os que quebram, fora do tombado): de 5% (o prédio inteiro) a 15% (o destruído), como o tombado. */
	static final double QUEBRADO_MIN = 0.05;
	static final double QUEBRADO_MAX = 0.15;

	/** O sorteio da parte 3 do cômodo (o SAL_PARTE_3 com a chave dele). */
	static SplittableRandom sorteioDaParteTres(long semente, Comodo c) {
		return new SplittableRandom(Povoados.mistura(semente ^ SAL_PARTE_3 ^ chaveDoComodo(c) * 0x9E3779B97F4A7C15L));
	}

	/** O dado de uma cena nova num cômodo (o SAL_CENAS de hoje com a chave da cena: os dados da sala saqueada não mudam). */
	static double dadoDaCena(long semente, long chave, Comodo c) {
		return dado(semente, SAL_CENAS, chave ^ chaveDoComodo(c) * 0x2545_F491_4F6C_DD1DL);
	}

	/** Quantas células de BURACO no teto o cômodo tem (o teto 0: a célula que o Comodos aceita sem teto em cima). */
	static int buracos(Comodo c) {
		int n = 0;
		for (int i : c.celulas) {
			n += c.teto[i] == 0 ? 1 : 0;
		}
		return n;
	}

	/**
	 * A CENA NOVA do cômodo, ou null (a parte 3; no máximo uma por prédio, e só sem a sala saqueada): o mercado saqueado no salão do mercado, a
	 * última rodada no bar com as mesas, o teto caído no cômodo com o buraco no teto. Conta pura (o dado de cada cena).
	 */
	static Cena cenaDaParteTres(long semente, Comodo c, Sala s) {
		int n = c.tamanho();
		if (s.ambiente == Ambiente.MERCADO && n >= 25 && dadoDaCena(semente, CHAVE_MERCADO_SAQUEADO, c) < MERCADO_SAQUEADO) {
			return Cena.MERCADO_SAQUEADO;
		}
		if (s.ambiente == Ambiente.BAR && n >= 8 && !s.onde(Mobilia.MESA_DE_BAR).isEmpty() && dadoDaCena(semente, CHAVE_ULTIMA_RODADA, c) < ULTIMA_RODADA) {
			return Cena.ULTIMA_RODADA;
		}
		// a 3D (05/11/2026): o teto caído nunca nos cômodos novos dela (os pedaços ao ar não têm teto; a obra e os restos são a céu aberto ou
		// furados de propósito); os promovidos (a padaria, o quarto de criança) seguem o dado de sempre do cômodo
		boolean novoDa3D = s.ambiente.aoArDa3D() || s.ambiente == Ambiente.OBRA || s.ambiente == Ambiente.RESTOS;
		if (s.ambiente != Ambiente.NENHUM && !novoDa3D && n >= 6 && buracos(c) >= 2 && dadoDaCena(semente, CHAVE_TETO_CAIDO, c) < TETO_CAIDO) {
			return Cena.TETO_CAIDO;
		}
		// a onda 2 (a frente 2S): as cenas da saúde, depois das da 1D (os dados delas não mudam)
		Cena daSaude = InterioresDaSaude.cena(semente, c, s);
		// a onda 2 (a frente 2A): a fila do último voo, depois das da saúde
		Cena da2A = daSaude != null ? daSaude : InterioresDoAeroporto.cena2A(semente, c, s);
		// a onda 3 (a frente 3D): as bandeirinhas na quadra da escola, depois de todas (os dados delas não mudam)
		return da2A != null ? da2A : Interiores3D.cena(semente, c, s);
	}

	/**
	 * O PÓS-PASSE DA PARTE 3 do prédio (depois do completar da parte 2 de todos os cômodos): em cada cômodo, com o Arranjo do sorteio dele, a
	 * cena nova (se é a dele), os estados aberto e quebrado, os novos dos públicos e do comércio (InterioresDoComercio) e da casa
	 * (InterioresDaCasa); depois, o berço de cada casa e o carrinho de bebê do terminal.
	 */
	static void parteTres(Predio p, List<Comodo> comodos, Sala[] salas, Cena cena, int comodoDaCena) {
		long semente = p.semente();
		Arranjo[] tres = new Arranjo[salas.length];
		for (int k = 0; k < salas.length; k++) {
			Sala s = salas[k];
			if (s == null || s.ambiente == Ambiente.NENHUM) {
				continue;
			}
			tres[k] = new Arranjo(s.a, sorteioDaParteTres(semente, comodos.get(k)));
			Cena aqui = k == comodoDaCena && cena != Cena.SALA_SAQUEADA ? cena : null;
			if (aqui == Cena.MERCADO_SAQUEADO) {
				InterioresDoComercio.mercadoSaqueado(s, tres[k]);
			} else if (aqui == Cena.ULTIMA_RODADA) {
				InterioresDoComercio.ultimaRodada(s, tres[k]);
			} else if (aqui == Cena.TETO_CAIDO) {
				s.tetoCaido(tres[k]);
			}
			s.estadosDaParteTres(tres[k]);
			if (aqui == Cena.ULTIMA_RODADA) {
				// a revisão da 1D (18/10/2026): as garrafas em TODAS as mesas da cena (a mesa de bar quebrada, a manca, não tem as garrafas)
				InterioresDoComercio.mesasDePe(s);
			}
			InterioresDoComercio.parteTres(s, tres[k], aqui);
			InterioresDaCasa.parteTres(s, tres[k]);
			InterioresDoAeroporto.parteTres(s, tres[k]);
			// a onda 2 (a frente 2S, 30/10/2026): o pós-passe da saúde, com o sorteio dela (a régua, a cortina, o foco, os remédios, o
			// carrinho da limpeza e as cenas da 2S)
			InterioresDaSaude.parteTres(p, s, aqui);
			// a onda 2 (a frente 2A, 31/10/2026): o pós-passe da emergência, com o sorteio da 2A
			InterioresDaEmergencia.parteTres(p, s, aqui);
		}
		InterioresDaCasa.bercos(p, comodos, salas, tres);
		InterioresDoAeroporto.carrinhoDeBebe(p, comodos, salas, tres);
		InterioresDaSaude.faixas(p, comodos, salas);
		// a onda 2 (a frente 2A): o pós-passe do aeroporto, com o sorteio da 2A, depois do carrinho de bebê da 1D (ele não anda)
		for (int k = 0; k < salas.length; k++) {
			if (salas[k] != null && salas[k].ambiente != Ambiente.NENHUM) {
				InterioresDoAeroporto.parteTres2A(p, salas[k], k == comodoDaCena && cena != Cena.SALA_SAQUEADA ? cena : null);
			}
		}
		// a onda 2 (a frente 2A): o do prédio inteiro (o painel de palhetas do terminal; a mesa chumbada da delegacia de 1 andar; as marcas de
		// altura da casa)
		InterioresDoAeroporto.doTerminal2A(p, comodos, salas);
		InterioresDaEmergencia.doPredio(p, comodos, salas);
		// a onda 3 (a frente 3D, 05/11/2026): o pós-passe dela, DEPOIS de tudo (o berço, o carrinho, as marcas de altura e os pendurados de
		// antes não andam), com o sorteio da 3D em cada cômodo: o armário aéreo, a rede, o manequim desmontado, as cédulas, os cantos do
		// mercado, a churrasqueira, o parquinho quebrado, o comércio ambulante e a cena das bandeirinhas
		for (int k = 0; k < salas.length; k++) {
			if (salas[k] != null && salas[k].ambiente != Ambiente.NENHUM) {
				Interiores3D.parteTres(p, salas[k], k == comodoDaCena && cena != Cena.SALA_SAQUEADA ? cena : null);
			}
		}
		Interiores3D.doPredio(p, comodos, salas);
		// a onda 4 (a frente 4A, 06/11/2026): o pós-passe dela, DEPOIS de tudo (o da 3D não anda), com o sorteio da 4A em cada cômodo: a máquina
		// de embalar, o guarda-volumes, a passarela, o medidor, a mochila e a caixa despachada no terminal; o macaco e a plataforma no hangar;
		// o console na torre; o caldeirão no refeitório do presídio; a lixeira seletiva na praça, na escola e no shopping; a mochila na escola e
		// no quarto
		for (int k = 0; k < salas.length; k++) {
			if (salas[k] != null && salas[k].ambiente != Ambiente.NENHUM) {
				Interiores4A.parteTres(p, salas[k], k == comodoDaCena && cena != Cena.SALA_SAQUEADA ? cena : null);
			}
		}
		Interiores4A.doPredio(p, comodos, salas, cena, comodoDaCena);
		// a onda 4 (a frente 4S, 12/11/2026): o pós-passe dela, DEPOIS de tudo (o da 4A não anda), com o sorteio da 4S em cada cômodo: os itens
		// da saúde e da emergência, o leito de UTI e a grade arrombada (trocados no lugar), o abrigo de mangueira; e o canto da identificação
		for (int k = 0; k < salas.length; k++) {
			if (salas[k] != null && salas[k].ambiente != Ambiente.NENHUM) {
				Interiores4S.parteTres(p, salas[k], k == comodoDaCena && cena != Cena.SALA_SAQUEADA ? cena : null);
			}
		}
		Interiores4S.doPredio(p, comodos, salas);
		// a onda 4 (a frente 4D, 13/11/2026): o pós-passe dela, DEPOIS de tudo (o da 4S não anda), com o sorteio da 4D em cada cômodo: o comércio,
		// o escritório e o banco, a casa, a praça, a escola, a igreja e a estação; e o cofre arrombado (um por prédio)
		for (int k = 0; k < salas.length; k++) {
			if (salas[k] != null && salas[k].ambiente != Ambiente.NENHUM) {
				Interiores4D.parteTres(p, salas[k], k == comodoDaCena && cena != Cena.SALA_SAQUEADA ? cena : null);
			}
		}
		Interiores4D.doPredio(p, comodos, salas);
	}


	/** Um cômodo no pós-passe: o Arranjo com os móveis das receitas, os de parede, as células dos emprestados e o que o pós-passe pôs. */
	static final class Sala {
		final Arranjo a;
		final Predio p;
		final Volume v;
		final Comodo c;
		final int w;
		Ambiente ambiente;
		final boolean[] naParede;
		final boolean[] emprestada;
		final List<Movel> deParede = new ArrayList<>();
		final List<Emprestado> emprestados = new ArrayList<>();
		/** A BASE 1 (a frente 2S, 30/10/2026): os pendurados no teto (o y de cada um é o do bloco DELE, não o do piso: Mobilia.noTeto). */
		final List<Movel> deTeto = new ArrayList<>();
		/** A célula já tem um pendurado no teto (um por célula). */
		final boolean[] tetoOcupado;
		/** A BASE 2 (a frente 2A, 31/10/2026): os blocos da parede no alto já usados (a célula e a altura). */
		final java.util.Set<Long> altoOcupado = new java.util.HashSet<>();
		/** A 3D (05/11/2026): os do AR (o cordão das bandeirinhas e o pendurado dele: o y de cada um é o do bloco DELE, como o do teto). */
		final List<Movel> noAr = new ArrayList<>();
		boolean saqueada;

		Sala(Arranjo a, Predio p, Volume v, Ambiente ambiente) {
			this.a = a;
			this.p = p;
			this.v = v;
			this.c = a.c;
			this.w = a.w;
			this.ambiente = ambiente;
			this.naParede = new boolean[a.ocupa.length];
			this.emprestada = new boolean[a.ocupa.length];
			this.tetoOcupado = new boolean[a.ocupa.length];
		}

		/**
		 * A BASE 1, O TETO PARA OUTROS BLOCOS (a frente 2S, 30/10/2026; publicada também para a 2A: a placa de pictograma suspensa, o monitor
		 * de voo, o painel de palhetas; e depois o forro caído): pendura o móvel 'm' (Mobilia.noTeto) no teto da célula i, na conta do Volume,
		 * com a regra que o mundo usa (o Mobiliar.porNoTeto). O PENDURADO vai no bloco debaixo do teto, com o pé-direito de 3 ou mais (o
		 * modelo desce até 4 px no bloco de baixo, que fica livre); o DO TRILHO (Mobilia.doTrilho: a cortina) vai no bloco do meio do pé-direito
		 * de 3, e a célula do chão fica livre de móvel (o pano passa por ela) e de parede (o bloco de cima é dele). Em todo caso: a célula do
		 * cômodo, fora das entradas, o ar no Volume de cima a baixo, a peça do teto em bloco inteiro (InterioresDaSaude.TETO_FIRME: a face de
		 * baixo firme), nenhum outro pendurado nem a luminária da parte 2 na célula. Devolve se pendurou.
		 */
		boolean noTeto(int i, Mobilia m, int rumo, int variante, Arranjo quem) {
			if (!m.noTeto() || !this.c.contem(i % this.w, i / this.w) || this.c.reservada[i] || this.tetoOcupado[i] || this.temLuminaria(i)) {
				return false;
			}
			int x = i % this.w;
			int z = i / this.w;
			int teto = this.c.teto[i];
			int acima;
			int de;
			if (m.doTrilho()) {
				if (teto != 3 || !quem.livre(x, z) || this.naParede[i]) {
					return false;
				}
				acima = 1;
				de = 0;
			} else {
				if (teto < 3 || teto - 2 == 1 && this.naParede[i]) {
					return false;
				}
				acima = teto - 1;
				de = teto - 2;
			}
			for (int dy = de; dy < teto; dy++) {
				if (this.v.em(x, this.c.y + dy, z) != Peca.AR) {
					return false;
				}
			}
			if (!InterioresDoAeroporto.tetoFirme(m, this.v.em(x, this.c.y + teto, z))) {
				return false;
			}
			if (m.doTrilho()) {
				// a célula do chão: livre de móvel (o pano passa; nada sai na saída) e do de parede (o bloco de cima é da cortina)
				this.a.ocupa[i] = Mobilia.PAPELADA;
				this.emprestada[i] = true;
				this.naParede[i] = true;
			}
			this.tetoOcupado[i] = true;
			Mobilia.Estado e = quem.sortear(m);
			this.deTeto.add(new Movel(this.p.x0() + x, this.p.piso() + this.c.y + acima, this.p.z0() + z, m, rumo & 3,
					e == Mobilia.Estado.TOMBADO ? Mobilia.Estado.GASTO : e, false, variante));
			return true;
		}

		/**
		 * A BASE 2, A PAREDE NO ALTO (a frente 2A, 31/10/2026; publicada para as frentes seguintes): o pendurado de parede (Mobilia.noTeto com
		 * Mobilia.naParedeNaVariante: o painel de palhetas no alto da parede do saguão, a placa presa na parede) no bloco 'altura' acima do
		 * piso da célula i (o CIMA de hoje é o 1; o saguão de pé-direito duplo dá o 2 e o 3), encostado na parede de trás (no rumo oposto ao da
		 * frente): a parede de verdade nessa altura (Comodos.encostavel), o ar no bloco dele, abaixo do teto da célula (ou sem teto nenhum: o
		 * saguão a céu aberto), a célula do cômodo, fora das entradas e dos outros pendurados. O y do Movel é o do bloco DELE (como o do teto).
		 * No mundo, o Mobiliar.porNaParedeAlta. Devolve se pôs.
		 */
		boolean naParedeAlta(int i, Mobilia m, int rumo, int variante, int altura, Arranjo quem) {
			int x = i % this.w;
			int z = i / this.w;
			if (!m.noTeto() || !m.naParedeNaVariante(variante) || altura < 1 || !this.c.contem(x, z) || this.c.reservada[i]) {
				return false;
			}
			int teto = this.c.teto[i];
			long chave = ((long) i << 8) | altura;
			if (teto != 0 && altura >= teto || altura == 1 && (this.naParede[i] || !this.livreEmCima(x, z, true)) || this.altoOcupado.contains(chave)
					|| teto != 0 && altura == teto - 1 && (this.tetoOcupado[i] || this.temLuminaria(i))) {
				return false;
			}
			int lado = (rumo + 2) & 3;
			if (this.v.em(x, this.c.y + altura, z).solida() || !Comodos.encostavel(this.v.em(x + Comodos.DX[lado], this.c.y + altura, z + Comodos.DZ[lado]))) {
				return false;
			}
			this.altoOcupado.add(chave);
			if (altura == 1) {
				this.naParede[i] = true;
			}
			if (teto != 0 && altura == teto - 1) {
				this.tetoOcupado[i] = true;
			}
			Mobilia.Estado e = quem.sortear(m);
			this.deTeto.add(new Movel(this.p.x0() + x, this.p.piso() + this.c.y + altura, this.p.z0() + z, m, rumo & 3,
					e == Mobilia.Estado.TOMBADO ? Mobilia.Estado.GASTO : e, false, variante));
			return true;
		}

		/** A luminária de teto da parte 2 (o emprestado pendurado) já está na célula i? */
		boolean temLuminaria(int i) {
			int x = this.p.x0() + i % this.w;
			int z = this.p.z0() + i / this.w;
			for (Emprestado e : this.emprestados) {
				if (e.qual() == Emprestimo.LUMINARIA_DE_TETO && e.acima() > 0 && e.x() == x && e.z() == z) {
					return true;
				}
			}
			return false;
		}

		/**
		 * O de parede na célula i, no rumo dado (a parede atrás dele), com a variante e o sorteio dados (a 2S: a régua de gases na cabeceira da
		 * cama): a regra do naParede da parte 2 (a parede de verdade no bloco de cima, o bloco de cima livre), sem contar a cama hospitalar
		 * embaixo, que não passa da altura da régua (o modelo dela fica abaixo de 16 px).
		 */
		boolean naParedeEm(int i, Mobilia m, int rumo, int variante, Arranjo quem) {
			int x = i % this.w;
			int z = i / this.w;
			if (this.c.reservada[i] || this.naParede[i] || (this.c.paredes[i] & (1 << ((rumo + 2) & 3))) == 0
					|| this.v.em(x, this.c.y + 1, z).solida() || !this.paredeEmCima(x, z, (rumo + 2) & 3)) {
				return false;
			}
			Mobilia embaixo = this.emprestada[i] ? null : this.a.ocupa[i];
			if (embaixo != null && embaixo != Mobilia.CAMA_HOSPITALAR && !this.livreEmCima(x, z, true)) {
				return false;
			}
			this.naParede[i] = true;
			this.deParede.add(new Movel(this.p.x0() + x, this.p.piso() + this.c.y, this.p.z0() + z, m, rumo & 3, quem.sortear(m), false, variante));
			return true;
		}

		/**
		 * Os móveis das receitas de volta no Arranjo (o lugar, o rumo, o estado, a variante e a conta da densidade). O quadro (a 4ª leva) só
		 * volta com a parede de verdade atrás DELE, no bloco de cima do piso, onde ele fica: a receita olha a parede do piso, e a janela, o
		 * vidro ou o vão começam no bloco de cima em 35% deles (o quadro ficava no ar, na frente da janela). A conta, no Volume: o mesmo em
		 * qualquer ordem dos chunks (a revisão da 2D, 17/10/2026; antes o Mobiliar o conferia no mundo, também no chunk vizinho).
		 */
		void carregar(List<Movel> moveis) {
			for (Movel m : moveis) {
				int i = (m.z() - this.p.z0()) * this.w + (m.x() - this.p.x0());
				if (m.mobilia().noBlocoDeCima() && !this.paredeEmCima(i % this.w, i / this.w, (m.rumo() + 2) & 3)) {
					continue;
				}
				this.a.ocupa[i] = m.mobilia();
				this.a.rumo[i] = m.rumo();
				this.a.estado[i] = m.estado();
				this.a.pes[i] = m.pes();
				this.a.variante[i] = m.variante();
				if (!m.mobilia().passavel()) {
					this.a.postos++;
				}
			}
		}

		/**
		 * O QUADRO DO CÔMODO REFEITO (a frente 3D, 06/11/2026: o quarto de criança e as caras novas da loja, refeitos pela receita direto no
		 * Arranjo, sem o carregar): a mesma regra do carregar, o quadro só fica com a parede de verdade atrás dele no bloco de cima do piso (a
		 * janela que começa ali o deixava no ar). Só tira: o sorteio não anda.
		 */
		void semQuadroNoAr() {
			for (int i = 0; i < this.a.ocupa.length; i++) {
				Mobilia m = this.emprestada[i] ? null : this.a.ocupa[i];
				if (m != null && m.noBlocoDeCima() && !this.paredeEmCima(i % this.w, i / this.w, (this.a.rumo[i] + 2) & 3)) {
					this.a.ocupa[i] = null;
					if (!m.passavel()) {
						this.a.postos--;
					}
				}
			}
		}

		boolean de(int i, Mobilia m) {
			return this.a.ocupa[i] == m && !this.emprestada[i];
		}

		List<Integer> onde(Mobilia m) {
			List<Integer> lista = new ArrayList<>();
			for (int i : this.c.celulas) {
				if (this.de(i, m)) {
					lista.add(i);
				}
			}
			return lista;
		}

		/** Troca o móvel da célula por outro, no mesmo lugar e no mesmo rumo (o estado sorteado de novo, sem tombar fora da cena). */
		void trocar(int i, Mobilia m) {
			this.a.ocupa[i] = m;
			this.a.variante[i] = 0;
			Mobilia.Estado e = this.a.sortear(m);
			this.a.estado[i] = e == Mobilia.Estado.TOMBADO ? Mobilia.Estado.GASTO : e;
		}

		/**
		 * A DIRETORIA (a sala de uma mesa só): a cadeira de diretor no lugar da giratória (ou na frente da mesa, se não havia cadeira), o
		 * tampo com o telefone, os papéis ou o notebook, e as cadeiras fixas de visita do outro lado da mesa. Devolve se coube.
		 */
		boolean diretoria() {
			List<Integer> mesas = this.onde(Mobilia.MESA_DE_ESCRITORIO);
			if (mesas.size() != 1) {
				return false;
			}
			int i = mesas.get(0);
			if (!this.chefe(i)) {
				return false;
			}
			int f = this.a.rumo[i];
			int x = i % this.w - Comodos.DX[f];
			int z = i / this.w - Comodos.DZ[f];
			if (this.a.r.nextDouble() < 0.85 && this.a.por(x, z, Mobilia.CADEIRA_FIXA, f) && this.a.r.nextDouble() < 0.4) {
				int lado = this.a.r.nextBoolean() ? (f + 1) & 3 : (f + 3) & 3;
				this.a.por(x + Comodos.DX[lado], z + Comodos.DZ[lado], Mobilia.CADEIRA_FIXA, f);
			}
			return true;
		}

		/** A sala pequena sem mesa vira a DIRETORIA: a ilha do chefe (a mesa e a cadeira de diretor) e as visitas. Devolve se coube. */
		boolean diretoriaNova() {
			int i = this.ilhaDoChefe();
			if (i < 0) {
				return false;
			}
			int f = this.a.rumo[i];
			if (this.a.r.nextDouble() < 0.85) {
				this.a.por(i % this.w - Comodos.DX[f], i / this.w - Comodos.DZ[f], Mobilia.CADEIRA_FIXA, f);
			}
			return true;
		}

		/**
		 * O chefe no SALÃO do andar (o escritório aberto, sem sala pequena): a ilha do chefe longe da porta, onde a densidade ainda deixa;
		 * senão a cadeira de diretor na mesa (ou na baia) com a giratória na frente mais longe da porta. Devolve se pôs.
		 */
		boolean chefeNoSalao() {
			if (this.ilhaDoChefe() >= 0) {
				return true;
			}
			int[] dist = this.a.distancias();
			for (Mobilia mesa : new Mobilia[] {Mobilia.MESA_DE_ESCRITORIO, Mobilia.MESA_DE_BAIA}) {
				List<Integer> mesas = this.onde(mesa);
				mesas.sort(java.util.Comparator.comparingInt(i -> -dist[i]));
				for (int i : mesas) {
					int f = this.a.rumo[i];
					int cx = i % this.w + Comodos.DX[f];
					int cz = i / this.w + Comodos.DZ[f];
					if (this.c.contem(cx, cz) && this.de(cz * this.w + cx, Mobilia.CADEIRA_GIRATORIA)) {
						this.trocar(cz * this.w + cx, Mobilia.CADEIRA_DE_DIRETOR);
						if (mesa == Mobilia.MESA_DE_ESCRITORIO) {
							this.a.variante[i] = this.a.r.nextDouble() < 0.5 ? 4 : 2;
						}
						return true;
					}
				}
			}
			return false;
		}

		/**
		 * A ILHA DO CHEFE: a mesa longe da parede e a cadeira de diretor na frente dela, entre as células mais longe da porta (o quarto de cima
		 * da lista); o tampo com o telefone, os papéis ou o notebook. Devolve a célula da mesa, ou -1.
		 */
		private int ilhaDoChefe() {
			int[] dist = this.a.distancias();
			List<int[]> lista = new ArrayList<>();
			for (int i : this.c.celulas) {
				int x = i % this.w;
				int z = i / this.w;
				if (this.c.paredes[i] != 0 || !this.a.livre(x, z) || dist[i] < 2) {
					continue;
				}
				for (int f = 0; f < 4; f++) {
					if (this.a.livre(x + Comodos.DX[f], z + Comodos.DZ[f])) {
						lista.add(new int[] {i, f, dist[i]});
					}
				}
			}
			lista.sort(java.util.Comparator.comparingInt(e -> -e[2]));
			int topo = Math.max(1, lista.size() / 4);
			for (int t = 0; t < 10 && !lista.isEmpty(); t++) {
				int[] e = lista.get(this.a.r.nextInt(Math.min(topo, lista.size())));
				int x = e[0] % this.w;
				int z = e[0] / this.w;
				if (!this.a.por(x, z, Mobilia.MESA_DE_ESCRITORIO, e[1])) {
					continue;
				}
				if (!this.a.por(x + Comodos.DX[e[1]], z + Comodos.DZ[e[1]], Mobilia.CADEIRA_DE_DIRETOR, (e[1] + 2) & 3)) {
					this.a.ocupa[e[0]] = null;
					this.a.postos--;
					continue;
				}
				double u = this.a.r.nextDouble();
				this.a.variante[e[0]] = u < 0.4 ? 4 : u < 0.75 ? 2 : 1;
				return e[0];
			}
			return -1;
		}

		/** A mesa da célula i tem a cadeira (a giratória ou a de madeira) na frente, virada para ela? */
		boolean temCadeiraNaFrente(int i) {
			int f = this.a.rumo[i];
			int cx = i % this.w + Comodos.DX[f];
			int cz = i / this.w + Comodos.DZ[f];
			return this.c.contem(cx, cz) && (this.de(cz * this.w + cx, Mobilia.CADEIRA_GIRATORIA) || this.de(cz * this.w + cx, Mobilia.CADEIRA_DE_MADEIRA));
		}

		/** A cadeira do chefe na mesa da célula i (a giratória ou a de madeira trocadas; sem cadeira, uma na frente) e o tampo dele. */
		private boolean chefe(int i) {
			int f = this.a.rumo[i];
			int cx = i % this.w + Comodos.DX[f];
			int cz = i / this.w + Comodos.DZ[f];
			int ci = cz * this.w + cx;
			if (this.c.contem(cx, cz) && (this.de(ci, Mobilia.CADEIRA_GIRATORIA) || this.de(ci, Mobilia.CADEIRA_DE_MADEIRA))) {
				this.trocar(ci, Mobilia.CADEIRA_DE_DIRETOR);
				this.a.rumo[ci] = (f + 2) & 3;
			} else if (!this.a.por(cx, cz, Mobilia.CADEIRA_DE_DIRETOR, (f + 2) & 3)) {
				return false;
			}
			double u = this.a.r.nextDouble();
			this.a.variante[i] = u < 0.4 ? 4 : u < 0.75 ? 2 : 1;
			return true;
		}

		/** A mesa do delegado ou do gerente (a célula i): a cadeira de diretor e, do outro lado, a cadeira fixa da visita. */
		void mesaDoChefe(int i) {
			if (!this.de(i, Mobilia.MESA_DE_ESCRITORIO) || !this.chefe(i)) {
				return;
			}
			int f = this.a.rumo[i];
			if (this.a.r.nextDouble() < 0.7) {
				this.a.por(i % this.w - Comodos.DX[f], i / this.w - Comodos.DZ[f], Mobilia.CADEIRA_FIXA, f);
			}
		}

		/** A SALA SAQUEADA: os arquivos revirados, as cadeiras e os gaveteiros tombados, os papéis em 30 a 50% do chão livre. */
		void salaSaqueada() {
			this.saqueada = true;
			for (int i : this.c.celulas) {
				Mobilia m = this.emprestada[i] ? null : this.a.ocupa[i];
				if (m == Mobilia.ARQUIVO_DE_ACO) {
					this.a.ocupa[i] = Mobilia.ARQUIVO_REVIRADO;
					this.a.estado[i] = this.a.r.nextDouble() < 0.25 ? Mobilia.Estado.TOMBADO : Mobilia.Estado.GASTO;
				} else if (m == Mobilia.CADEIRA_GIRATORIA || m == Mobilia.CADEIRA_DE_DIRETOR || m == Mobilia.CADEIRA_FIXA || m == Mobilia.CADEIRA_DE_MADEIRA
						|| m == Mobilia.CADEIRA_DE_ESPERA || m == Mobilia.GAVETEIRO) {
					this.a.estado[i] = this.a.r.nextDouble() < 0.7 ? Mobilia.Estado.TOMBADO : Mobilia.Estado.GASTO;
				} else if (m == Mobilia.MESA_DE_ESCRITORIO) {
					this.a.variante[i] = this.a.r.nextDouble() < 0.6 ? 2 : 5;
				}
			}
			double fracao = 0.3 + 0.2 * this.a.r.nextDouble();
			for (int i : this.c.celulas) {
				if (this.a.livre(i % this.w, i / this.w) && this.a.r.nextDouble() < fracao) {
					this.a.por(i % this.w, i / this.w, Mobilia.PAPEIS_ESPALHADOS, this.a.r.nextInt(4));
				}
			}
		}

		/** O resto do pós-passe, pelo ambiente: as variantes, a longarina, os novos do chão, as camadas, os emprestados, a parede e o teto. */
		void completar() {
			Ambiente am = this.ambiente;
			int n = this.c.tamanho();
			SplittableRandom r = this.a.r;
			this.variantes();
			// a longarina no lugar das fileiras de cadeiras de espera (as vizinhas emendam)
			if (ONDE.get(Mobilia.CADEIRA_EM_LONGARINA).contains(am) && r.nextDouble() < (am == Ambiente.RECEPCAO ? 0.45 : 0.6)) {
				this.longarinas();
			}
			// as visitas na frente das mesas dos gerentes e da delegacia (a cadeira fixa): atrás da mesa (do lado de quem é atendido) ou ao lado
			// dela, virada para a mesa
			if (am == Ambiente.AGENCIA || am == Ambiente.DELEGACIA) {
				double chance = am == Ambiente.AGENCIA ? 0.6 : 0.5;
				for (int i : this.onde(Mobilia.MESA_DE_ESCRITORIO)) {
					if (r.nextDouble() < chance) {
						this.visita(i);
					}
				}
			}
			// o botijão junto do fogão (a cozinha, a quitinete; a lanchonete enche a densidade nas receitas e ficou de fora: 19% na medida de
			// 17/10/2026, abaixo da faixa)
			if (ONDE.get(Mobilia.BOTIJAO_DE_GAS).contains(am)) {
				for (int i : this.onde(Mobilia.FOGAO)) {
					if (r.nextDouble() < 0.7) {
						this.aoLado(i, Mobilia.BOTIJAO_DE_GAS);
					}
				}
			}
			// o arquivo revirado fora da cena (raro: um dos arquivos, em 5% dos cômodos com arquivo)
			if (!this.saqueada && ONDE.get(Mobilia.ARQUIVO_REVIRADO).contains(am) && r.nextDouble() < 0.05) {
				List<Integer> arquivos = this.onde(Mobilia.ARQUIVO_DE_ACO);
				if (!arquivos.isEmpty()) {
					int i = arquivos.get(r.nextInt(arquivos.size()));
					this.a.ocupa[i] = Mobilia.ARQUIVO_REVIRADO;
				}
			}
			// as folhas soltas no chão (a papelada de hoje é o monte; estas são poucas)
			if (!this.saqueada && ONDE.get(Mobilia.PAPEIS_ESPALHADOS).contains(am) && n >= 6 && r.nextDouble() < 0.42) {
				for (int k = 1 + r.nextInt(2) + n / 30; k > 0; k--) {
					this.a.solto(Mobilia.PAPEIS_ESPALHADOS);
				}
			}
			// os livros caídos (a sala de aula, a sala com a estante, a igreja: os hinários)
			if (ONDE.get(Mobilia.LIVROS_CAIDOS).contains(am)) {
				this.livros();
			}
			// os emprestados do chão e o varal
			if (ONDE_EMPRESTADO.get(Emprestimo.MALA).contains(am) && r.nextDouble() < 0.32) {
				this.mala();
			}
			if (ONDE_EMPRESTADO.get(Emprestimo.VARAL).contains(am) && r.nextDouble() < (am == Ambiente.LAVANDERIA ? 0.5 : 0.45)) {
				this.varal();
			}
			// a parede: o espelho sobre a pia do banheiro, o relógio, o extintor
			if (am == Ambiente.BANHEIRO) {
				for (int i : this.onde(Mobilia.PIA_DE_BANHEIRO)) {
					if (r.nextDouble() < 0.85 && !this.naParede(i, Mobilia.ESPELHO_DE_BANHEIRO, this.a.rumo[i])) {
						// a janela em cima da pia: o espelho na parede do lado dela, na mesma parede
						int rumo = this.a.rumo[i];
						for (int lado : new int[] {(rumo + 1) & 3, (rumo + 3) & 3}) {
							int x = i % this.w + Comodos.DX[lado];
							int z = i / this.w + Comodos.DZ[lado];
							if (this.c.contem(x, z) && this.naParede(z * this.w + x, Mobilia.ESPELHO_DE_BANHEIRO, rumo)) {
								break;
							}
						}
					}
				}
			}
			if (ONDE.get(Mobilia.RELOGIO_DE_PAREDE).contains(am) && n >= 6 && r.nextDouble() < 0.4) {
				this.naParede(Mobilia.RELOGIO_DE_PAREDE, false);
			}
			if (ONDE.get(Mobilia.EXTINTOR).contains(am) && n >= 8 && r.nextDouble() < (n >= 30 ? 0.48 : 0.32)) {
				this.naParede(Mobilia.EXTINTOR, true);
			}
			// o teto: as luminárias
			if (ONDE_EMPRESTADO.get(Emprestimo.LUMINARIA_DE_TETO).contains(am) && r.nextDouble() < 0.45) {
				this.luminarias(am.daCasa());
			}
			// a decoração parte 3 (o commit de reserva da onda 1 da decoração parte 3, 18/10/2026): os miúdos de verdade da 1F (a latinha, a PET, o jornal) nos
			// cômodos da lista dela, com o sorteio próprio e depois de tudo (os sorteios de antes não andam). Por enquanto, nada
			LixoNasRuas.nosComodos(this);
		}

		/**
		 * As VARIANTES (a capacidade VAR): a mesa de escritório (o monitor de hoje em 62% das comuns: ~55% de todas, com as do chefe e as
		 * da cena), a cor das cadeiras giratórias (a do cômodo em 85% delas), o que fica em cima do balcão (pela cara do cômodo) e a mesa de
		 * bar com as garrafas e os copos.
		 */
		private void variantes() {
			SplittableRandom r = this.a.r;
			int corDoComodo = r.nextDouble() < 0.5 ? 0 : r.nextDouble() < 0.6 ? 1 : 2;
			for (int i : this.c.celulas) {
				if (this.emprestada[i]) {
					continue;
				}
				Mobilia m = this.a.ocupa[i];
				if (m == Mobilia.MESA_DE_ESCRITORIO && this.a.variante[i] == 0 && this.ambiente != Ambiente.DIRETORIA) {
					double u = r.nextDouble();
					this.a.variante[i] = u < 0.62 ? 0 : u < 0.73 ? 1 : u < 0.83 ? 2 : u < 0.9 ? 3 : u < 0.97 ? 4 : 5;
				} else if (m == Mobilia.CADEIRA_GIRATORIA) {
					this.a.variante[i] = r.nextDouble() < 0.85 ? corDoComodo : (corDoComodo + 1 + r.nextInt(2)) % 3;
				} else if (m == Mobilia.MESA_DE_BAR && r.nextDouble() < 0.35) {
					this.a.variante[i] = 1;
				}
			}
			// o balcão: a estufa de salgados (1), o baleiro (2), os papéis e o telefone da recepção (3), cada um num balcão do cômodo
			double estufa = 0;
			double baleiro = 0;
			double recepcao = 0;
			switch (this.ambiente) {
				case LANCHONETE -> {
					estufa = 0.55;
					baleiro = 0.3;
				}
				case BAR -> {
					estufa = 0.3;
					baleiro = 0.3;
				}
				case VENDINHA -> {
					estufa = 0.25;
					baleiro = 0.45;
				}
				case FARMACIA -> baleiro = 0.4;
				case RECEPCAO -> recepcao = 0.55;
				case DELEGACIA -> recepcao = 0.45;
				default -> {
				}
			}
			List<Integer> balcoes = this.onde(Mobilia.BALCAO);
			for (int[] v : new int[][] {{1, (int) (estufa * 100)}, {2, (int) (baleiro * 100)}, {3, (int) (recepcao * 100)}}) {
				if (balcoes.isEmpty() || r.nextInt(100) >= v[1]) {
					continue;
				}
				int i = balcoes.remove(r.nextInt(balcoes.size()));
				this.a.variante[i] = v[0];
				if (v[0] == 3 && !balcoes.isEmpty() && r.nextDouble() < 0.3) {
					this.a.variante[balcoes.remove(r.nextInt(balcoes.size()))] = 3;
				}
			}
		}

		/** As fileiras de cadeiras de espera (de 2 ou mais, lado a lado no mesmo rumo) viram a longarina, cada uma em 85%. */
		private void longarinas() {
			boolean[] visto = new boolean[this.a.ocupa.length];
			for (int i : this.c.celulas) {
				if (visto[i] || !this.de(i, Mobilia.CADEIRA_DE_ESPERA)) {
					continue;
				}
				int rumo = this.a.rumo[i];
				int lado = (rumo + 1) & 3;
				List<Integer> fila = new ArrayList<>();
				fila.add(i);
				visto[i] = true;
				for (int s : new int[] {1, -1}) {
					int x = i % this.w;
					int z = i / this.w;
					while (true) {
						x += s * Comodos.DX[lado];
						z += s * Comodos.DZ[lado];
						int j = z * this.w + x;
						if (!this.c.contem(x, z) || visto[j] || !this.de(j, Mobilia.CADEIRA_DE_ESPERA) || this.a.rumo[j] != rumo) {
							break;
						}
						visto[j] = true;
						fila.add(j);
					}
				}
				if (fila.size() >= 2 && this.a.r.nextDouble() < 0.85) {
					for (int j : fila) {
						this.trocar(j, Mobilia.CADEIRA_EM_LONGARINA);
					}
				}
			}
		}

		/** A cadeira fixa da visita na mesa da célula i: do outro lado dela (virada para a mesa) ou, sem lugar, de lado. */
		private boolean visita(int i) {
			int f = this.a.rumo[i];
			int x = i % this.w;
			int z = i / this.w;
			if (this.a.por(x - Comodos.DX[f], z - Comodos.DZ[f], Mobilia.CADEIRA_FIXA, f)) {
				return true;
			}
			for (int lado : new int[] {(f + 1) & 3, (f + 3) & 3}) {
				if (this.a.por(x + Comodos.DX[lado], z + Comodos.DZ[lado], Mobilia.CADEIRA_FIXA, (lado + 2) & 3)) {
					return true;
				}
			}
			return false;
		}

		/**
		 * Junto do móvel da célula i, na mesma parede (o botijão do fogão): o vizinho de um lado ou do outro, depois o seguinte; sem lugar na
		 * parede dele, um encosto qualquer a até 2 dele.
		 */
		private boolean aoLado(int i, Mobilia m) {
			int rumo = this.a.rumo[i];
			int parede = 1 << ((rumo + 2) & 3);
			int um = this.a.r.nextBoolean() ? 1 : 3;
			for (int passo = 1; passo <= 2; passo++) {
				for (int lado : new int[] {(rumo + um) & 3, (rumo + 4 - um) & 3}) {
					int x = i % this.w + passo * Comodos.DX[lado];
					int z = i / this.w + passo * Comodos.DZ[lado];
					if (this.c.contem(x, z) && (this.c.paredes[z * this.w + x] & parede) != 0 && this.a.por(x, z, m, rumo)) {
						return true;
					}
				}
			}
			for (int[] e : this.a.encostos(false)) {
				if (Math.max(Math.abs(e[0] - i % this.w), Math.abs(e[1] - i / this.w)) <= 3 && this.a.por(e[0], e[1], m, e[2])) {
					return true;
				}
			}
			return false;
		}

		/** Os livros caídos: na frente da estante (a sala), entre as carteiras (a sala de aula), perto dos bancos (a igreja). */
		private void livros() {
			SplittableRandom r = this.a.r;
			List<Integer> estantes = this.onde(Mobilia.ESTANTE_DE_LIVROS);
			double chance = switch (this.ambiente) {
				case SALA -> estantes.isEmpty() ? 0.12 : 0.6;
				case ESCOLA -> 0.35;
				default -> 0.3;
			};
			if (r.nextDouble() >= chance) {
				return;
			}
			int quantos = 1 + r.nextInt(2) + this.c.tamanho() / 40;
			for (int i : estantes) {
				int f = this.a.rumo[i];
				if (quantos > 0 && this.a.por(i % this.w + Comodos.DX[f], i / this.w + Comodos.DZ[f], Mobilia.LIVROS_CAIDOS, r.nextInt(4))) {
					quantos--;
				}
			}
			for (; quantos > 0; quantos--) {
				this.a.solto(Mobilia.LIVROS_CAIDOS);
			}
		}

		/** Marca a célula livre com o emprestado do chão (passável: a mala baixa, a luminária caída) e o guarda. */
		boolean emprestarNoChao(int x, int z, Emprestimo qual, int rumo, int forma) {
			if (!this.a.livre(x, z)) {
				return false;
			}
			int i = z * this.w + x;
			this.a.ocupa[i] = Mobilia.PAPELADA;
			this.emprestada[i] = true;
			this.emprestados.add(new Emprestado(this.p.x0() + x, this.p.piso() + this.c.y, this.p.z0() + z, qual, rumo & 3, forma, 0));
			return true;
		}

		/** A mala (dos Carros) no chão, encostada numa parede ou solta: deitada, de pé ou aberta, numa das 4 cores. */
		private void mala() {
			SplittableRandom r = this.a.r;
			double u = r.nextDouble();
			int forma = (u < 0.5 ? 0 : u < 0.8 ? 1 : 2) + 3 * r.nextInt(4);
			List<int[]> encostos = this.a.encostos(false);
			for (int t = 0; t < 6 && !encostos.isEmpty(); t++) {
				int[] e = encostos.get(r.nextInt(encostos.size()));
				if (this.emprestarNoChao(e[0], e[1], Emprestimo.MALA, e[2], forma)) {
					return;
				}
			}
			for (int t = 0; t < 8; t++) {
				int i = this.c.celulas[r.nextInt(this.c.celulas.length)];
				if (this.emprestarNoChao(i % this.w, i / this.w, Emprestimo.MALA, r.nextInt(4), forma)) {
					return;
				}
			}
		}

		/**
		 * O VARAL (das Ruínas) de parede a parede, no bloco de cima do piso: a linha reta de 2 a 7 células cujas duas pontas encostam numa
		 * parede de verdade (no bloco de cima); embaixo, só o móvel baixo (até 1 bloco: o pano pendurado fica acima dele), nada de parede em cima.
		 */
		private void varal() {
			SplittableRandom r = this.a.r;
			List<int[]> linhas = new ArrayList<>();
			for (int i : this.c.celulas) {
				int x = i % this.w;
				int z = i / this.w;
				for (int eixo = 0; eixo < 2; eixo++) {
					// o começo da linha: a parede do lado de trás do eixo (o oeste em x, o norte em z)
					int tras = eixo == 0 ? 3 : 0;
					int frente = (tras + 2) & 3;
					if (!this.paredeEmCima(x, z, tras)) {
						continue;
					}
					int comprimento = 0;
					int cx = x;
					int cz = z;
					boolean fecha = false;
					while (comprimento < 7 && this.c.contem(cx, cz) && this.livreEmCima(cx, cz, true)) {
						comprimento++;
						if (this.paredeEmCima(cx, cz, frente)) {
							fecha = true;
							break;
						}
						cx += Comodos.DX[frente];
						cz += Comodos.DZ[frente];
					}
					if (fecha && comprimento >= 2) {
						linhas.add(new int[] {x, z, eixo, comprimento});
					}
				}
			}
			if (linhas.isEmpty()) {
				return;
			}
			int[] l = linhas.get(r.nextInt(linhas.size()));
			int frente = l[2] == 0 ? 1 : 2;
			for (int k = 0; k < l[3]; k++) {
				int x = l[0] + k * Comodos.DX[frente];
				int z = l[1] + k * Comodos.DZ[frente];
				int i = z * this.w + x;
				this.naParede[i] = true;
				// a corda do varal corre ao longo do x do modelo virado para o norte: em x, o rumo 0; em z, o 1
				this.emprestados.add(new Emprestado(this.p.x0() + x, this.p.piso() + this.c.y, this.p.z0() + z, Emprestimo.VARAL, l[2] == 0 ? 0 : 1, 0, 1));
			}
		}

		/**
		 * O bloco de cima da célula está livre para um de parede: o ar no Volume, sem outro de parede, sem varal e sem móvel do chão que passe
		 * de 1 bloco; com 'soBaixo' (o que desce até o pé do bloco de cima: o extintor, o espelho, o pano do varal), nem o que passa um pouco
		 * (o monitor, a caixa registradora, a torneira: Mobilia.passaDoBloco). O relógio fica no alto do bloco e aceita esses.
		 */
		boolean livreEmCima(int x, int z, boolean soBaixo) {
			int i = z * this.w + x;
			Mobilia m = this.emprestada[i] ? null : this.a.ocupa[i];
			return !this.naParede[i] && !this.v.em(x, this.c.y + 1, z).solida() && (m == null || m.altura <= 16 && !m.precisaDoDeCima()
					&& !m.noBlocoDeCima() && !m.duplo() && (!soBaixo || !m.passaDoBloco()));
		}

		/** A parede de verdade no bloco de cima do piso, do lado dado da célula (a janela começa no bloco de cima em muitas paredes). */
		boolean paredeEmCima(int x, int z, int lado) {
			return Comodos.encostavel(this.v.em(x + Comodos.DX[lado], this.c.y + 1, z + Comodos.DZ[lado]));
		}

		/** O de parede na célula i, no rumo dado (a parede atrás dele), se a parede está lá e o bloco de cima livre. */
		private boolean naParede(int i, Mobilia m, int rumo) {
			int x = i % this.w;
			int z = i / this.w;
			if (this.c.reservada[i] || (this.c.paredes[i] & (1 << ((rumo + 2) & 3))) == 0 || !this.livreEmCima(x, z, m != Mobilia.RELOGIO_DE_PAREDE)
					|| !this.paredeEmCima(x, z, (rumo + 2) & 3)) {
				return false;
			}
			this.naParede[i] = true;
			this.deParede.add(new Movel(this.p.x0() + x, this.p.piso() + this.c.y, this.p.z0() + z, m, rumo & 3, this.a.sortear(m), false, 0));
			return true;
		}

		/** Um de parede numa parede qualquer do cômodo (com 'pertoDaPorta', a até 3 passos de uma entrada: o extintor). */
		private boolean naParede(Mobilia m, boolean pertoDaPorta) {
			List<int[]> lista = new ArrayList<>();
			int[] dist = pertoDaPorta ? this.a.distancias() : null;
			for (int i : this.c.celulas) {
				if (pertoDaPorta && (dist[i] < 0 || dist[i] > 3)) {
					continue;
				}
				for (int k = 0; k < 4; k++) {
					if ((this.c.paredes[i] & (1 << k)) != 0) {
						lista.add(new int[] {i, (k + 2) & 3});
					}
				}
			}
			for (int t = 0; t < 8 && !lista.isEmpty(); t++) {
				int[] e = lista.get(this.a.r.nextInt(lista.size()));
				if (this.naParede(e[0], m, e[1])) {
					return true;
				}
			}
			return !pertoDaPorta ? false : this.naParede(m, false);
		}

		/**
		 * As LUMINÁRIAS DE TETO (o empréstimo do metrô): no público e no comércio, a grade de uma a cada 6 a 9 células (cada uma em 80%: as
		 * outras caíram e foram levadas), o comprido no eixo longo do cômodo; na casa, uma no meio. O estado pelo do prédio: inteira, pendurada
		 * (a ponta solta) ou caída no chão. Só onde o teto está a 3 blocos ou mais (o bloco debaixo dele fica acima da parede).
		 */
		private void luminarias(boolean daCasa) {
			SplittableRandom r = this.a.r;
			int rumo = this.a.x1 - this.a.x0 >= this.a.z1 - this.a.z0 ? 1 : 0;
			List<Integer> lugares = new ArrayList<>();
			if (daCasa) {
				double mx = (this.a.x0 + this.a.x1) / 2.0;
				double mz = (this.a.z0 + this.a.z1) / 2.0;
				int melhor = -1;
				double perto = Double.MAX_VALUE;
				for (int i : this.c.celulas) {
					double d = Math.hypot(i % this.w - mx, i / this.w - mz);
					if (this.c.teto[i] >= 3 && d < perto) {
						perto = d;
						melhor = i;
					}
				}
				if (melhor >= 0) {
					lugares.add(melhor);
				}
			} else {
				int passoX = rumo == 1 ? 3 : 2 + r.nextInt(2);
				int passoZ = rumo == 0 ? 3 : 2 + r.nextInt(2);
				int ox = r.nextInt(passoX);
				int oz = r.nextInt(passoZ);
				for (int i : this.c.celulas) {
					int x = i % this.w;
					int z = i / this.w;
					if ((x - this.a.x0) % passoX == ox && (z - this.a.z0) % passoZ == oz && this.c.teto[i] >= 3 && r.nextDouble() < 0.8) {
						lugares.add(i);
					}
				}
			}
			double inteira = 0.35 + 0.4 * this.a.estadoDoPredio;
			for (int i : lugares) {
				double u = r.nextDouble();
				int forma = u < inteira ? 0 : u < inteira + 0.25 ? 1 : 2;
				if (forma == 2) {
					this.emprestarNoChao(i % this.w, i / this.w, Emprestimo.LUMINARIA_DE_TETO, rumo, 2);
				} else {
					this.emprestados.add(new Emprestado(this.p.x0() + i % this.w, this.p.piso() + this.c.y, this.p.z0() + i / this.w,
							Emprestimo.LUMINARIA_DE_TETO, rumo, forma, this.c.teto[i] - 1));
				}
			}
		}

		/**
		 * Os ESTADOS da parte 3 (a 1D): o ABERTO nos que abrem (de 25 a 40%, pelo estado do prédio; o espelho do banheiro também) e o QUEBRADO
		 * nos que quebram (de 5 a 15%; a cama nas duas metades); nunca no tombado. Os guardados do loot (o Guardados) ficam fechados: não são
		 * do cômodo.
		 */
		void estadosDaParteTres(Arranjo tres) {
			SplittableRandom r = tres.r;
			double e = this.a.estadoDoPredio;
			double aberto = ABERTO_MIN + (ABERTO_MAX - ABERTO_MIN) * (1 - e);
			double quebrado = QUEBRADO_MIN + (QUEBRADO_MAX - QUEBRADO_MIN) * (1 - e);
			for (int i : this.c.celulas) {
				Mobilia m = this.emprestada[i] ? null : this.a.ocupa[i];
				if (m == null || this.a.pes[i] || this.a.estado[i] == Mobilia.Estado.TOMBADO || this.a.estado[i] == Mobilia.Estado.ABERTO
						|| this.a.estado[i] == Mobilia.Estado.QUEBRADO) {
					continue;
				}
				if (m.abre() && r.nextDouble() < aberto) {
					this.a.estado[i] = Mobilia.Estado.ABERTO;
				} else if (m.quebra() && r.nextDouble() < quebrado) {
					this.a.estado[i] = Mobilia.Estado.QUEBRADO;
					if (m.duplo()) {
						int px = i % this.w + Comodos.DX[this.a.rumo[i]];
						int pz = i / this.w + Comodos.DZ[this.a.rumo[i]];
						int j = pz * this.w + px;
						if (this.c.contem(px, pz) && this.a.ocupa[j] == m && this.a.pes[j]) {
							this.a.estado[j] = Mobilia.Estado.QUEBRADO;
						}
					}
				}
			}
			for (int k = 0; k < this.deParede.size(); k++) {
				Movel m = this.deParede.get(k);
				if (m.mobilia().abre() && m.estado() != Mobilia.Estado.TOMBADO && r.nextDouble() < aberto) {
					this.deParede.set(k, new Movel(m.x(), m.y(), m.z(), m.mobilia(), m.rumo(), Mobilia.Estado.ABERTO, m.pes(), m.variante()));
				}
			}
		}

		/**
		 * O de parede da parte 3 (a TV no suporte) numa parede qualquer do cômodo, no bloco de cima do piso, com a variante dada: a parede de
		 * verdade atrás e o bloco de cima livre (como o naParede da parte 2), com o sorteio da parte 3. Devolve se pôs.
		 */
		boolean naParedeDaParteTres(Mobilia m, Arranjo tres, int variante) {
			List<int[]> lista = new ArrayList<>();
			for (int i : this.c.celulas) {
				for (int k = 0; k < 4; k++) {
					if ((this.c.paredes[i] & (1 << k)) != 0) {
						lista.add(new int[] {i, (k + 2) & 3});
					}
				}
			}
			for (int t = 0; t < 10 && !lista.isEmpty(); t++) {
				int[] e = lista.get(tres.r.nextInt(lista.size()));
				int i = e[0];
				int x = i % this.w;
				int z = i / this.w;
				if (this.c.reservada[i] || !this.livreEmCima(x, z, true) || !this.paredeEmCima(x, z, (e[1] + 2) & 3)) {
					continue;
				}
				this.naParede[i] = true;
				this.deParede.add(new Movel(this.p.x0() + x, this.p.piso() + this.c.y, this.p.z0() + z, m, e[1], tres.sortear(m), false, variante));
				return true;
			}
			return false;
		}

		/**
		 * O TETO CAÍDO (a cena rara da parte 3): debaixo do buraco do teto, o entulho (em 60% das células do buraco, onde a densidade e o caminho
		 * deixam) e o lixo espalhado; os móveis a até 2 do buraco tombados (65% dos que tombam), quebrados (50% dos que quebram) ou gastos.
		 */
		void tetoCaido(Arranjo tres) {
			SplittableRandom r = tres.r;
			List<Integer> buraco = new ArrayList<>();
			for (int i : this.c.celulas) {
				if (this.c.teto[i] == 0) {
					buraco.add(i);
				}
			}
			for (int i : this.c.celulas) {
				Mobilia m = this.emprestada[i] ? null : this.a.ocupa[i];
				if (m == null || m.duplo()) {
					continue;
				}
				boolean perto = false;
				for (int b : buraco) {
					perto |= Math.max(Math.abs(b % this.w - i % this.w), Math.abs(b / this.w - i / this.w)) <= 2;
				}
				if (!perto) {
					continue;
				}
				if (m.tomba && r.nextDouble() < 0.65) {
					this.a.estado[i] = Mobilia.Estado.TOMBADO;
				} else if (m.quebra() && r.nextDouble() < 0.5) {
					this.a.estado[i] = Mobilia.Estado.QUEBRADO;
				} else if (this.a.estado[i] == Mobilia.Estado.INTEIRO) {
					this.a.estado[i] = Mobilia.Estado.GASTO;
				}
			}
			for (int b : buraco) {
				double u = r.nextDouble();
				if (u < 0.6) {
					tres.por(b % this.w, b / this.w, Mobilia.ENTULHO_SOLTO, r.nextInt(4));
				} else if (u < 0.9) {
					tres.por(b % this.w, b / this.w, Mobilia.LIXO_ESPALHADO, r.nextInt(4));
				}
			}
		}


		/** O móvel do chão da célula i, em coordenadas do mundo (o da saída; a B4 o lê antes dela). */
		Movel movelDoChao(int i) {
			return new Movel(this.p.x0() + i % this.w, this.p.piso() + this.c.y, this.p.z0() + i / this.w, this.a.ocupa[i], this.a.rumo[i],
					this.a.estado[i], this.a.pes[i], this.a.variante[i]);
		}

		/** Os móveis do cômodo (os do chão na ordem das células, depois os de parede) e os emprestados. */
		void saida(List<Movel> moveis, List<Emprestado> fora) {
			for (int i : this.c.celulas) {
				if (this.a.ocupa[i] == null || this.emprestada[i]) {
					continue;
				}
				moveis.add(this.movelDoChao(i));
			}
			moveis.addAll(this.deParede);
			// a base 1 (a 2S): os pendurados no teto, depois dos de parede
			moveis.addAll(this.deTeto);
			// a 3D: os do ar (o cordão das bandeirinhas), depois de todos
			moveis.addAll(this.noAr);
			fora.addAll(this.emprestados);
		}

		/**
		 * O DE PAREDE DA 3D (o armário aéreo, 05/11/2026) na célula i, no rumo dado (a parede atrás), com a variante e o sorteio dados: a regra
		 * do relógio da parte 2 (a parede de verdade no bloco de cima do piso, o bloco de cima livre de outro de parede, do varal e do que passa
		 * de 1 bloco; o móvel de baixo pode passar um pouco do bloco, a pia e o fogão: o armário começa a 4 px do bloco de cima, acima da
		 * torneira). Nunca tombado (o caído é a variante do chão). Devolve se pôs.
		 */
		boolean naParedeDa3D(int i, Mobilia m, int rumo, int variante, Arranjo quem) {
			int x = i % this.w;
			int z = i / this.w;
			int atras = (rumo + 2) & 3;
			if (this.c.reservada[i] || this.naParede[i] || (this.c.paredes[i] & (1 << atras)) == 0 || !this.livreEmCima(x, z, false)
					|| !this.paredeEmCima(x, z, atras)) {
				return false;
			}
			this.naParede[i] = true;
			Mobilia.Estado e = quem.sortear(m);
			this.deParede.add(new Movel(this.p.x0() + x, this.p.piso() + this.c.y, this.p.z0() + z, m, rumo & 3,
					e == Mobilia.Estado.TOMBADO ? Mobilia.Estado.GASTO : e, false, variante));
			return true;
		}
	}

	// ----------------------------------------------------------------------------------------------------------- o arranjo

	/** Os móveis de um cômodo, posto a posto, com as regras (o caminho, a densidade, as reservadas). */
	static final class Arranjo {
		final Comodo c;
		final int w;
		final SplittableRandom r;
		final double estadoDoPredio;
		final boolean saqueada;
		final Predio.Frente frente;
		final Mobilia[] ocupa;
		final int[] rumo;
		final Mobilia.Estado[] estado;
		final boolean[] pes;
		/** A variante desenhada de cada célula (a parte 2: só o pós-passe mexe; as receitas deixam a 0). */
		final int[] variante;
		final int alvo;
		final int x0;
		final int x1;
		final int z0;
		final int z1;
		int postos;
		/** O canto do prédio no mundo (o duplo não atravessa a divisa de chunk: o Mobiliar põe as duas metades de uma vez). */
		int mundoX;
		int mundoZ;
		/** Nada de dois blocos (a obra girada da indústria). */
		boolean semDuplo;
		private int[] distancia;
		private int[] daFrente;

		Arranjo(Comodo c, double estadoDoPredio, boolean saqueada, SplittableRandom r) {
			this(c, estadoDoPredio, saqueada, r, Predio.Frente.NORTE);
		}

		Arranjo(Comodo c, double estadoDoPredio, boolean saqueada, SplittableRandom r, Predio.Frente frente) {
			this(c, estadoDoPredio, saqueada, r, frente, Ambiente.NENHUM);
		}

		Arranjo(Comodo c, double estadoDoPredio, boolean saqueada, SplittableRandom r, Predio.Frente frente, Ambiente ambiente) {
			this.c = c;
			this.w = c.largura;
			this.r = r;
			this.estadoDoPredio = Math.max(0, Math.min(1, estadoDoPredio));
			this.saqueada = saqueada;
			this.frente = frente;
			int n = c.reservada.length;
			this.ocupa = new Mobilia[n];
			this.rumo = new int[n];
			this.estado = new Mobilia.Estado[n];
			this.pes = new boolean[n];
			this.variante = new int[n];
			this.alvo = Math.max(1, (int) Math.round(c.tamanho() * densidade(this.estadoDoPredio, ambiente)));
			int ax0 = Integer.MAX_VALUE;
			int ax1 = Integer.MIN_VALUE;
			int az0 = Integer.MAX_VALUE;
			int az1 = Integer.MIN_VALUE;
			for (int i : c.celulas) {
				ax0 = Math.min(ax0, i % this.w);
				ax1 = Math.max(ax1, i % this.w);
				az0 = Math.min(az0, i / this.w);
				az1 = Math.max(az1, i / this.w);
			}
			this.x0 = ax0;
			this.x1 = ax1;
			this.z0 = az0;
			this.z1 = az1;
		}

		/**
		 * O MESMO arranjo (as mesmas células, os mesmos móveis e a mesma conta da densidade) com OUTRO sorteio: o pós-passe da parte 3 (a 1D,
		 * 18/10/2026; o SAL_PARTE_3), sem andar o sorteio da parte 2 do cômodo. Os vetores são os mesmos: o que este põe, a Sala devolve.
		 */
		Arranjo(Arranjo de, SplittableRandom r) {
			this.c = de.c;
			this.w = de.w;
			this.r = r;
			this.estadoDoPredio = de.estadoDoPredio;
			this.saqueada = de.saqueada;
			this.frente = de.frente;
			this.ocupa = de.ocupa;
			this.rumo = de.rumo;
			this.estado = de.estado;
			this.pes = de.pes;
			this.variante = de.variante;
			this.alvo = de.alvo;
			this.x0 = de.x0;
			this.x1 = de.x1;
			this.z0 = de.z0;
			this.z1 = de.z1;
			this.postos = de.postos;
			this.mundoX = de.mundoX;
			this.mundoZ = de.mundoZ;
			this.semDuplo = de.semDuplo;
		}

		/** A fração do piso que os móveis podem cobrir: de 15% (o prédio destruído) a 40% (o inteiro). */
		static double densidade(double estado) {
			return 0.15 + 0.25 * estado;
		}

		/**
		 * A densidade do ambiente (a 4ª leva, 16/10/2026): o MERCADO, de 30% a 55% (as gôndolas em corredores enchem o salão); o estoque e o
		 * galpão, de 25% a 50%; os outros, a de sempre.
		 */
		static double densidade(double estado, Ambiente ambiente) {
			double e = Math.max(0, Math.min(1, estado));
			return switch (ambiente) {
				case MERCADO -> 0.30 + 0.25 * e;
				case DEPOSITO, GALPAO -> 0.25 + 0.25 * e;
				default -> densidade(e);
			};
		}

		boolean livre(int x, int z) {
			if (!this.c.contem(x, z)) {
				return false;
			}
			int i = z * this.w + x;
			return !this.c.reservada[i] && this.ocupa[i] == null;
		}

		Mobilia.Estado sortear(Mobilia m) {
			double u = this.r.nextDouble();
			double tomba = !m.tomba ? 0 : this.saqueada ? 0.5 : 0.05 + 0.3 * (1 - this.estadoDoPredio);
			if (u < tomba) {
				return Mobilia.Estado.TOMBADO;
			}
			return u < tomba + 0.3 + 0.5 * (1 - this.estadoDoPredio) ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO;
		}

		/** Põe o móvel, se a célula está livre, cabe na densidade e o caminho continua aberto. */
		boolean por(int x, int z, Mobilia m, int rumo) {
			if (m.duplo()) {
				return this.porDuplo(x, z, m, rumo);
			}
			if (!m.passavel() && this.postos >= this.alvo || !this.livre(x, z)) {
				return false;
			}
			int i = z * this.w + x;
			this.ocupa[i] = m;
			this.rumo[i] = rumo & 3;
			if (!m.passavel()) {
				if (!this.caminho()) {
					this.ocupa[i] = null;
					return false;
				}
				this.postos++;
			}
			this.estado[i] = this.sortear(m);
			return true;
		}

		/** O de dois blocos: a cabeceira em (x, z), os pés à frente (no rumo). */
		boolean porDuplo(int x, int z, Mobilia m, int rumo) {
			rumo &= 3;
			if (this.semDuplo) {
				return false;
			}
			int px = x + Comodos.DX[rumo];
			int pz = z + Comodos.DZ[rumo];
			if (this.postos + 1 >= this.alvo || !this.livre(x, z) || !this.livre(px, pz)) {
				return false;
			}
			// as duas metades no mesmo chunk: o Mobiliar põe as duas juntas, sem ler o chunk vizinho (nada de meia cama na divisa)
			if ((this.mundoX + x) >> 4 != (this.mundoX + px) >> 4 || (this.mundoZ + z) >> 4 != (this.mundoZ + pz) >> 4) {
				return false;
			}
			int i = z * this.w + x;
			int j = pz * this.w + px;
			this.ocupa[i] = m;
			this.ocupa[j] = m;
			if (!this.caminho()) {
				this.ocupa[i] = null;
				this.ocupa[j] = null;
				return false;
			}
			this.postos += 2;
			Mobilia.Estado e = this.sortear(m) == Mobilia.Estado.INTEIRO ? Mobilia.Estado.INTEIRO : Mobilia.Estado.GASTO;
			this.rumo[i] = rumo;
			this.rumo[j] = rumo;
			this.estado[i] = e;
			this.estado[j] = e;
			this.pes[j] = true;
			return true;
		}

		/** O caminho: das entradas (ou de uma célula livre, sem entrada) se chega a CAMINHO do piso livre. */
		boolean caminho() {
			int[] celulas = this.c.celulas;
			boolean[] visto = new boolean[this.ocupa.length];
			int[] fila = new int[celulas.length];
			int ini = 0;
			int fim = 0;
			int livres = 0;
			for (int i : celulas) {
				if (passa(i)) {
					livres++;
					if (this.c.entrada[i]) {
						visto[i] = true;
						fila[fim++] = i;
					}
				}
			}
			if (livres == 0) {
				return false;
			}
			if (fim == 0) {
				for (int i : celulas) {
					if (passa(i)) {
						visto[i] = true;
						fila[fim++] = i;
						break;
					}
				}
			}
			while (ini < fim) {
				int i = fila[ini++];
				int x = i % this.w;
				int z = i / this.w;
				for (int k = 0; k < 4; k++) {
					int nx = x + Comodos.DX[k];
					int nz = z + Comodos.DZ[k];
					if (!this.c.contem(nx, nz)) {
						continue;
					}
					int ni = nz * this.w + nx;
					if (!visto[ni] && passa(ni)) {
						visto[ni] = true;
						fila[fim++] = ni;
					}
				}
			}
			return fim >= CAMINHO * livres;
		}

		private boolean passa(int i) {
			return this.ocupa[i] == null || this.ocupa[i].passavel();
		}

		/** As prateleiras encostam também no vidro (o retoque da 1ª leva: a prateleira atrás da vitrine). */
		static boolean contraVidro(Mobilia m) {
			return m == Mobilia.PRATELEIRA_DE_PAREDE || m == Mobilia.PRATELEIRA_DE_REMEDIOS || m == Mobilia.ARARA_DE_ROUPAS;
		}

		/** Os lados de encostar da célula: a parede e, para quem encosta no vidro, o vidro. */
		private int encostaveis(int i, boolean vidro) {
			return this.c.paredes[i] | (vidro ? this.c.vidros[i] : 0);
		}

		/** As células livres com um lado de encostar: {x, z, o rumo para dentro}. */
		List<int[]> encostos(boolean vidro) {
			List<int[]> lista = new ArrayList<>();
			for (int i : this.c.celulas) {
				int x = i % this.w;
				int z = i / this.w;
				int lados = this.encostaveis(i, vidro);
				if (!this.livre(x, z) || lados == 0) {
					continue;
				}
				for (int k = 0; k < 4; k++) {
					if ((lados & (1 << k)) != 0) {
						lista.add(new int[] {x, z, (k + 2) & 3});
					}
				}
			}
			return lista;
		}

		/** A CORRIDA: até 'max' móveis lado a lado ao longo de uma parede, virados para dentro. Devolve o primeiro posto, ou null. */
		int[] corrida(Mobilia m, int max) {
			boolean vidro = contraVidro(m);
			List<int[]> lista = this.encostos(vidro);
			this.daCorrida.clear();
			for (int tentativa = 0; tentativa < 6 && !lista.isEmpty(); tentativa++) {
				int[] e = lista.get(this.r.nextInt(lista.size()));
				if (!this.por(e[0], e[1], m, e[2])) {
					continue;
				}
				this.daCorrida.add(new int[] {e[0], e[1], e[2]});
				int postos = 1;
				int parede = 1 << ((e[2] + 2) & 3);
				for (int lado : new int[] {(e[2] + 1) & 3, (e[2] + 3) & 3}) {
					int x = e[0];
					int z = e[1];
					while (postos < max) {
						x += Comodos.DX[lado];
						z += Comodos.DZ[lado];
						if (!this.c.contem(x, z) || (this.encostaveis(z * this.w + x, vidro) & parede) == 0 || !this.por(x, z, m, e[2])) {
							break;
						}
						this.daCorrida.add(new int[] {x, z, e[2]});
						postos++;
					}
				}
				return e;
			}
			return null;
		}

		/** Os postos da última corrida ({x, z, rumo}). */
		final List<int[]> daCorrida = new ArrayList<>();

		/**
		 * A CORRIDA com a CADEIRA na frente de cada móvel (a 4ª leva), virada para ele: o painel de controle com a cadeira giratória, a bancada
		 * com o espelho do cabeleireiro com a cadeira dele (quem senta olha a parede). Devolve quantos móveis pôs.
		 */
		int corridaComCadeiras(Mobilia m, int max, Mobilia cadeira, double chance) {
			if (this.corrida(m, max) == null) {
				return 0;
			}
			List<int[]> postos = new ArrayList<>(this.daCorrida);
			for (int[] e : postos) {
				if (this.r.nextDouble() < chance) {
					this.por(e[0] + Comodos.DX[e[2]], e[1] + Comodos.DZ[e[2]], cadeira, (e[2] + 2) & 3);
				}
			}
			return postos.size();
		}

		/** Continua a corrida de um posto já posto ({x, z, rumo}) pelos dois lados, na mesma parede, até 'max' ao todo. */
		int continuar(int[] e, Mobilia m, int max) {
			int parede = 1 << ((e[2] + 2) & 3);
			int postos = 1;
			for (int lado : new int[] {(e[2] + 1) & 3, (e[2] + 3) & 3}) {
				int x = e[0];
				int z = e[1];
				while (postos < max) {
					x += Comodos.DX[lado];
					z += Comodos.DZ[lado];
					if (!this.c.contem(x, z) || (this.c.paredes[z * this.w + x] & parede) == 0 || !this.por(x, z, m, e[2])) {
						break;
					}
					postos++;
				}
			}
			return postos;
		}

		/**
		 * NA PAREDE (a 4ª leva): até 'quantos' do móvel sem colisão (o quadro) encostados numa parede de verdade (não o vidro), virados para
		 * dentro, longe um do outro (2 ou mais).
		 */
		int naParede(Mobilia m, int quantos) {
			return this.encostado(m, quantos, false);
		}

		/** NA JANELA (a 4ª leva): até 'quantos' do móvel (a cortina rasgada) colados no vidro da janela, virados para dentro. */
		int naJanela(Mobilia m, int quantos) {
			return this.encostado(m, quantos, true);
		}

		private int encostado(Mobilia m, int quantos, boolean vidro) {
			List<int[]> lista = new ArrayList<>();
			for (int i : this.c.celulas) {
				int x = i % this.w;
				int z = i / this.w;
				int lados = vidro ? this.c.vidros[i] : this.c.paredes[i];
				for (int k = 0; k < 4 && this.livre(x, z); k++) {
					if ((lados & (1 << k)) != 0) {
						lista.add(new int[] {x, z, (k + 2) & 3});
					}
				}
			}
			int postos = 0;
			List<int[]> feitos = new ArrayList<>();
			for (int tentativa = 0; tentativa < quantos * 4 && postos < quantos && !lista.isEmpty(); tentativa++) {
				int[] e = lista.get(this.r.nextInt(lista.size()));
				boolean longe = true;
				for (int[] f : feitos) {
					longe &= Math.abs(f[0] - e[0]) + Math.abs(f[1] - e[1]) >= 2;
				}
				if (longe && this.por(e[0], e[1], m, e[2])) {
					feitos.add(e);
					postos++;
				}
			}
			return postos;
		}

		/**
		 * Os CAIXAS do mercado NA FRENTE (a 4ª leva): em fila de través da fachada, a 3 (ou 4) da beira da frente, de 3 em 3 a partir do meio
		 * (o caixa e a passagem de 2), com a esteira no rumo de quem sai (o comprido do caixa ao longo do rumo da fachada). Devolve quantos pôs.
		 */
		int caixasNaFrente(Mobilia m, int quantos) {
			int rumo = this.rumoDaFrente();
			int linha = this.linhaDaFrente();
			int meio = this.meioLateral(rumo);
			for (int d : new int[] {3, 4, 5}) {
				List<int[]> lista = new ArrayList<>();
				for (int i : this.c.celulas) {
					int x = i % this.w;
					int z = i / this.w;
					int l = lateral(rumo, x, z);
					if (profundidade(rumo, x, z) - linha == d && Math.floorMod(l - meio, 3) == 0) {
						lista.add(new int[] {x, z, Math.abs(l - meio)});
					}
				}
				lista.sort(Comparator.<int[]>comparingInt(e -> e[2]));
				int postos = 0;
				for (int[] e : lista) {
					if (postos >= quantos) {
						break;
					}
					if (this.por(e[0], e[1], m, (rumo + 1) & 3)) {
						postos++;
					}
				}
				if (postos > 0) {
					return postos;
				}
			}
			return 0;
		}

		/**
		 * Os CORREDORES de gôndolas (a 4ª leva): as fileiras de través da fachada (do fundo até 'd0' da frente, deixando 1 de corredor no fundo),
		 * a cada 'passo' de lado (a gôndola e o corredor), longe 2 das paredes do lado; as fileiras de mais de 12 têm o corredor do meio. A
		 * gôndola olha para o lado (as duas faces de produto para os corredores). Devolve quantas pôs.
		 */
		int corredores(Mobilia m, int d0, int passo) {
			int rumo = this.rumoDaFrente();
			int linha = this.linhaDaFrente();
			int fundo = Integer.MIN_VALUE;
			int lat0 = Integer.MAX_VALUE;
			int lat1 = Integer.MIN_VALUE;
			for (int i : this.c.celulas) {
				int x = i % this.w;
				int z = i / this.w;
				fundo = Math.max(fundo, profundidade(rumo, x, z));
				lat0 = Math.min(lat0, lateral(rumo, x, z));
				lat1 = Math.max(lat1, lateral(rumo, x, z));
			}
			int ate = fundo - 2;
			int de = linha + d0;
			int meioDaFila = (de + ate) / 2;
			boolean comMeio = ate - de + 1 > 12;
			int virada = (rumo + 1) & 3;
			int postos = 0;
			int inicio = lat0 + 2 + this.r.nextInt(passo);
			for (int l = inicio; l <= lat1 - 2; l += passo) {
				for (int d = de; d <= ate; d++) {
					if (comMeio && Math.abs(d - meioDaFila) <= 0) {
						continue;
					}
					int x = (rumo & 1) == 0 ? l : xDaProfundidade(rumo, d);
					int z = (rumo & 1) == 0 ? zDaProfundidade(rumo, d) : l;
					if (this.por(x, z, m, virada)) {
						postos++;
					}
				}
			}
			return postos;
		}

		/** O x de uma profundidade (o rumo leste ou oeste). */
		static int xDaProfundidade(int rumo, int d) {
			return (rumo & 3) == 1 ? -d : d;
		}

		/** O z de uma profundidade (o rumo norte ou sul). */
		static int zDaProfundidade(int rumo, int d) {
			return (rumo & 3) == 2 ? -d : d;
		}

		/** PERTO DA FRENTE (a 4ª leva): solto, a até 'd' da beira da fachada (o carrinho largado perto dos caixas). */
		boolean pertoDaFrente(Mobilia m, int d) {
			int rumo = this.rumoDaFrente();
			int linha = this.linhaDaFrente();
			List<Integer> lista = new ArrayList<>();
			for (int i : this.c.celulas) {
				if (profundidade(rumo, i % this.w, i / this.w) - linha <= d) {
					lista.add(i);
				}
			}
			for (int tentativa = 0; tentativa < 10 && !lista.isEmpty(); tentativa++) {
				int i = lista.get(this.r.nextInt(lista.size()));
				if (this.por(i % this.w, i / this.w, m, this.r.nextInt(4))) {
					return true;
				}
			}
			return this.solto(m);
		}

		/** Ao lado de um posto encostado ({x, z, rumo}), na mesma parede, de um lado ou do outro: o fogão junto da pia. */
		boolean aoLado(int[] e, Mobilia m) {
			int parede = 1 << ((e[2] + 2) & 3);
			for (int lado : this.r.nextBoolean() ? new int[] {(e[2] + 1) & 3, (e[2] + 3) & 3} : new int[] {(e[2] + 3) & 3, (e[2] + 1) & 3}) {
				int x = e[0];
				int z = e[1];
				for (int passo = 0; passo < 4; passo++) {
					x += Comodos.DX[lado];
					z += Comodos.DZ[lado];
					if (!this.c.contem(x, z) || (this.c.paredes[z * this.w + x] & parede) == 0) {
						break;
					}
					if (this.livre(x, z)) {
						if (this.por(x, z, m, e[2])) {
							return true;
						}
						break;
					}
				}
			}
			return this.corrida(m, 1) != null;
		}

		/** No CANTO (duas paredes em L), virado para longe de uma delas. */
		boolean canto(Mobilia m) {
			List<int[]> lista = new ArrayList<>();
			for (int i : this.c.celulas) {
				int x = i % this.w;
				int z = i / this.w;
				int p = this.c.paredes[i];
				for (int k = 0; k < 4 && this.livre(x, z); k++) {
					if ((p & (1 << k)) != 0 && (p & (1 << ((k + 1) & 3))) != 0) {
						lista.add(new int[] {x, z, (k + 2) & 3});
					}
				}
			}
			for (int tentativa = 0; tentativa < 4 && !lista.isEmpty(); tentativa++) {
				int[] e = lista.get(this.r.nextInt(lista.size()));
				if (this.por(e[0], e[1], m, e[2])) {
					return true;
				}
			}
			return false;
		}

		/** A VITRINE: até 'quantos' colados no vidro, virados para ele (o manequim olhando a rua). */
		int vitrine(Mobilia m, int quantos) {
			List<int[]> lista = new ArrayList<>();
			for (int i : this.c.celulas) {
				int x = i % this.w;
				int z = i / this.w;
				for (int k = 0; k < 4 && this.livre(x, z); k++) {
					if ((this.c.vidros[i] & (1 << k)) != 0) {
						lista.add(new int[] {x, z, k});
					}
				}
			}
			int postos = 0;
			for (int tentativa = 0; tentativa < quantos * 3 && postos < quantos && !lista.isEmpty(); tentativa++) {
				int[] e = lista.get(this.r.nextInt(lista.size()));
				if (this.por(e[0], e[1], m, e[2])) {
					postos++;
				}
			}
			return postos;
		}

		/** SOLTO: numa célula livre qualquer, num rumo qualquer. */
		boolean solto(Mobilia m) {
			int[] celulas = this.c.celulas;
			for (int tentativa = 0; tentativa < 10; tentativa++) {
				int i = celulas[this.r.nextInt(celulas.length)];
				if (this.por(i % this.w, i / this.w, m, this.r.nextInt(4))) {
					return true;
				}
			}
			return false;
		}

		/** O de dois blocos SOLTO, longe da parede (a sinuca no meio do bar). */
		boolean duploSolto(Mobilia m) {
			int[] celulas = this.c.celulas;
			for (int tentativa = 0; tentativa < 12; tentativa++) {
				int i = celulas[this.r.nextInt(celulas.length)];
				if (this.c.paredes[i] == 0 && this.porDuplo(i % this.w, i / this.w, m, this.r.nextInt(4))) {
					return true;
				}
			}
			return false;
		}

		/** O de dois blocos com a cabeceira na parede, os pés para dentro (a escada rolante). */
		boolean duploNaParede(Mobilia m) {
			List<int[]> lista = this.encostos(false);
			for (int tentativa = 0; tentativa < 8 && !lista.isEmpty(); tentativa++) {
				int[] e = lista.get(this.r.nextInt(lista.size()));
				if (this.porDuplo(e[0], e[1], m, e[2])) {
					return true;
				}
			}
			return false;
		}

		/** A ILHA: a mesa longe da parede e a cadeira na frente dela, virada para a mesa. */
		boolean ilha(Mobilia mesa, Mobilia cadeira) {
			int[] celulas = this.c.celulas;
			for (int tentativa = 0; tentativa < 10; tentativa++) {
				int i = celulas[this.r.nextInt(celulas.length)];
				int x = i % this.w;
				int z = i / this.w;
				int rumo = this.r.nextInt(4);
				int cx = x + Comodos.DX[rumo];
				int cz = z + Comodos.DZ[rumo];
				if (this.c.paredes[i] != 0 || !this.livre(cx, cz) || !this.por(x, z, mesa, rumo)) {
					continue;
				}
				if (this.r.nextDouble() < 0.85) {
					this.por(cx, cz, cadeira, (rumo + 2) & 3);
				}
				return true;
			}
			return false;
		}

		/**
		 * O GRUPO de mesas (o retoque do escritório "salas"): 2 ou 3 mesas lado a lado e outras tantas atrás, de costas, frente a frente
		 * com as de cá; cada uma com a cadeira do lado de fora. Só se todas as células do grupo estão livres e longe da parede.
		 */
		boolean grupoDeMesas(Mobilia mesa, Mobilia cadeira) {
			int[] celulas = this.c.celulas;
			for (int tentativa = 0; tentativa < 15; tentativa++) {
				int i = celulas[this.r.nextInt(celulas.length)];
				int x = i % this.w;
				int z = i / this.w;
				int f = this.r.nextInt(4);
				int lado = (f + 1) & 3;
				int tras = (f + 2) & 3;
				int largura = 2 + this.r.nextInt(2);
				boolean cabe = true;
				for (int l = 0; l < largura && cabe; l++) {
					int ax = x + l * Comodos.DX[lado];
					int az = z + l * Comodos.DZ[lado];
					// a fileira das cadeiras da frente, as duas das mesas e a das cadeiras de trás
					for (int d = -1; d <= 2 && cabe; d++) {
						int cx = ax + d * Comodos.DX[tras];
						int cz = az + d * Comodos.DZ[tras];
						cabe = this.livre(cx, cz) && (d < 0 || d > 1 || this.c.paredes[cz * this.w + cx] == 0);
					}
				}
				if (!cabe) {
					continue;
				}
				for (int l = 0; l < largura; l++) {
					int ax = x + l * Comodos.DX[lado];
					int az = z + l * Comodos.DZ[lado];
					int bx = ax + Comodos.DX[tras];
					int bz = az + Comodos.DZ[tras];
					if (this.por(ax, az, mesa, f) && this.r.nextDouble() < 0.85) {
						this.por(ax + Comodos.DX[f], az + Comodos.DZ[f], cadeira, tras);
					}
					if (this.por(bx, bz, mesa, tras) && this.r.nextDouble() < 0.85) {
						this.por(bx + Comodos.DX[tras], bz + Comodos.DZ[tras], cadeira, f);
					}
				}
				return true;
			}
			return false;
		}

		/** A MESA com as cadeiras em volta (2 a 4, cada uma com a chance 'cadeiras'), viradas para ela; a mesa longe da parede. */
		boolean mesaComCadeiras(Mobilia mesa, Mobilia cadeira, double cadeiras) {
			int[] celulas = this.c.celulas;
			for (int tentativa = 0; tentativa < 12; tentativa++) {
				int i = celulas[this.r.nextInt(celulas.length)];
				int x = i % this.w;
				int z = i / this.w;
				if (this.c.paredes[i] != 0 || this.c.vidros[i] != 0 || !this.por(x, z, mesa, this.r.nextInt(4))) {
					continue;
				}
				for (int k = 0; k < 4; k++) {
					if (this.r.nextDouble() < cadeiras) {
						this.por(x + Comodos.DX[k], z + Comodos.DZ[k], cadeira, (k + 2) & 3);
					}
				}
				return true;
			}
			return false;
		}

		/**
		 * As FILEIRAS ao longo do lado comprido do cômodo, a cada 'passo' (a fileira e o corredor), longe 2 das paredes, com uma brecha a
		 * cada 5 a 8 (o corredor de través). Com 'cadeira', a cadeira na frente de cada móvel, virada para ele (a baia).
		 */
		void fileiras(Mobilia m, int passo, Mobilia cadeira) {
			this.fileiras(m, passo, cadeira, Integer.MAX_VALUE);
		}

		/** As fileiras com no máximo 'max' móveis. */
		void fileiras(Mobilia m, int passo, Mobilia cadeira, int max) {
			int postos = 0;
			boolean aoLongoDeX = this.x1 - this.x0 >= this.z1 - this.z0;
			int a0 = aoLongoDeX ? this.x0 : this.z0;
			int a1 = aoLongoDeX ? this.x1 : this.z1;
			int b0 = aoLongoDeX ? this.z0 : this.x0;
			int b1 = aoLongoDeX ? this.z1 : this.x1;
			int frente = aoLongoDeX ? 2 : 1;
			for (int b = b0 + 2; b <= b1 - 2; b += passo) {
				int brecha = a0 + 5 + this.r.nextInt(4);
				for (int a = a0 + 1; a <= a1 - 1; a++) {
					if (a == brecha) {
						brecha = a + 6 + this.r.nextInt(3);
						continue;
					}
					int x = aoLongoDeX ? a : b;
					int z = aoLongoDeX ? b : a;
					int rumo = cadeira != null ? frente : (this.r.nextBoolean() ? frente : (frente + 2) & 3);
					if (postos >= max) {
						return;
					}
					if (!this.por(x, z, m, rumo)) {
						continue;
					}
					postos++;
					if (cadeira != null && this.r.nextDouble() < 0.8) {
						this.por(x + Comodos.DX[frente], z + Comodos.DZ[frente], cadeira, (frente + 2) & 3);
					}
				}
			}
		}

		/** A profundidade de (x, z) no eixo do rumo: cresce no sentido OPOSTO ao rumo (para longe da frente que o rumo olha). */
		static int profundidade(int rumo, int x, int z) {
			return switch (rumo & 3) {
				case 0 -> z;
				case 2 -> -z;
				case 1 -> -x;
				default -> x;
			};
		}

		/** A coordenada de lado (a de través do rumo). */
		static int lateral(int rumo, int x, int z) {
			return (rumo & 1) == 0 ? x : z;
		}

		/**
		 * A BANCADA: as fileiras viradas para o rumo (a frente: o quadro, o altar, o balcão), a partir de 'd0' passos atrás da 'linha' da
		 * frente (a profundidade dela), a cada 'passo'; o corredor de 'meio' (a cada 'corredor' colunas a partir dele; 1 = só o do meio); no
		 * máximo 'max'. As carteiras, os bancos de igreja, as cadeiras da recepção.
		 */
		int bancada(Mobilia m, int rumo, int linha, int d0, int passo, int meio, int corredor, int max) {
			List<int[]> candidatas = new ArrayList<>();
			for (int i : this.c.celulas) {
				int x = i % this.w;
				int z = i / this.w;
				int d = profundidade(rumo, x, z) - linha;
				int l = lateral(rumo, x, z);
				if (d < d0 || (d - d0) % passo != 0) {
					continue;
				}
				if (corredor <= 1 ? l == meio : Math.floorMod(l - meio, corredor) == 0) {
					continue;
				}
				candidatas.add(new int[] {x, z, d, Math.abs(l - meio)});
			}
			candidatas.sort(Comparator.<int[]>comparingInt(e -> e[2]).thenComparingInt(e -> e[3]));
			int postos = 0;
			for (int[] e : candidatas) {
				if (postos >= max) {
					break;
				}
				if (this.por(e[0], e[1], m, rumo)) {
					postos++;
				}
			}
			return postos;
		}

		/** O rumo da fachada (a frente do prédio): o NORTE olha para o norte, e assim por diante. */
		int rumoDaFrente() {
			return switch (this.frente) {
				case NORTE -> 0;
				case LESTE -> 1;
				case SUL -> 2;
				case OESTE -> 3;
			};
		}

		/** A profundidade da beira do cômodo do lado da fachada. */
		int linhaDaFrente() {
			int rumo = this.rumoDaFrente();
			int menor = Integer.MAX_VALUE;
			for (int i : this.c.celulas) {
				menor = Math.min(menor, profundidade(rumo, i % this.w, i / this.w));
			}
			return menor;
		}

		/** O meio do cômodo de través do rumo. */
		int meioLateral(int rumo) {
			return (rumo & 1) == 0 ? (this.x0 + this.x1) / 2 : (this.z0 + this.z1) / 2;
		}

		/** A distância (em passos, pelo cômodo) de cada célula até a entrada mais perto; -1 sem caminho. */
		int[] distancias() {
			if (this.distancia == null) {
				this.distancia = this.busca(false);
			}
			return this.distancia;
		}

		/** A distância até as entradas da FRENTE (as da beira da fachada, a até 2 dela); sem nenhuma, até todas. */
		int[] distanciasDaFrente() {
			if (this.daFrente == null) {
				this.daFrente = this.busca(true);
			}
			return this.daFrente;
		}

		private int[] busca(boolean soDaFrente) {
			int[] dist = new int[this.ocupa.length];
			java.util.Arrays.fill(dist, -1);
			int[] fila = new int[this.c.celulas.length];
			int ini = 0;
			int fim = 0;
			int rumo = this.rumoDaFrente();
			int linha = soDaFrente ? this.linhaDaFrente() : 0;
			for (int vez = 0; vez < 2 && fim == 0; vez++) {
				for (int i : this.c.celulas) {
					boolean serve = this.c.entrada[i]
							&& (!soDaFrente || vez == 1 || profundidade(rumo, i % this.w, i / this.w) - linha <= 2);
					if (serve) {
						dist[i] = 0;
						fila[fim++] = i;
					}
				}
			}
			while (ini < fim) {
				int i = fila[ini++];
				for (int k = 0; k < 4; k++) {
					int nx = i % this.w + Comodos.DX[k];
					int nz = i / this.w + Comodos.DZ[k];
					if (this.c.contem(nx, nz) && dist[nz * this.w + nx] < 0) {
						dist[nz * this.w + nx] = dist[i] + 1;
						fila[fim++] = nz * this.w + nx;
					}
				}
			}
			return dist;
		}

		/** O rumo de (x, z) para a entrada (o vizinho mais perto dela). */
		int paraAEntrada(int x, int z) {
			return this.paraAEntrada(x, z, this.distancias());
		}

		int paraAEntrada(int x, int z, int[] dist) {
			int melhor = 0;
			int menor = Integer.MAX_VALUE;
			for (int k = 0; k < 4; k++) {
				int nx = x + Comodos.DX[k];
				int nz = z + Comodos.DZ[k];
				if (this.c.contem(nx, nz) && dist[nz * this.w + nx] >= 0 && dist[nz * this.w + nx] < menor) {
					menor = dist[nz * this.w + nx];
					melhor = k;
				}
			}
			return melhor;
		}

		/** As células livres a 'd' passos da entrada. */
		List<Integer> aDistancia(int d) {
			return this.aDistancia(d, this.distancias());
		}

		List<Integer> aDistancia(int d, int[] dist) {
			List<Integer> lista = new ArrayList<>();
			for (int i : this.c.celulas) {
				if (dist[i] == d && this.livre(i % this.w, i / this.w)) {
					lista.add(i);
				}
			}
			return lista;
		}

		/**
		 * O BALCÃO a 'd' passos da entrada (com 'daFrente', da porta da fachada), virado para ela: o primeiro (o da caixa) e os outros de
		 * lado, até 'comprimento'. Devolve os postos ({x, z, rumo}).
		 */
		List<int[]> balcao(int d, int comprimento, Mobilia primeiro, Mobilia resto, boolean daFrente) {
			int[] dist = daFrente ? this.distanciasDaFrente() : this.distancias();
			List<Integer> lista = this.aDistancia(d, dist);
			List<int[]> postos = new ArrayList<>();
			for (int tentativa = 0; tentativa < 5 && !lista.isEmpty(); tentativa++) {
				int i = lista.get(this.r.nextInt(lista.size()));
				int x = i % this.w;
				int z = i / this.w;
				int rumo = this.paraAEntrada(x, z, dist);
				if (!this.por(x, z, primeiro, rumo)) {
					continue;
				}
				postos.add(new int[] {x, z, rumo});
				for (int lado : new int[] {(rumo + 1) & 3, (rumo + 3) & 3}) {
					int bx = x;
					int bz = z;
					while (postos.size() < comprimento) {
						bx += Comodos.DX[lado];
						bz += Comodos.DZ[lado];
						if (!this.por(bx, bz, resto, rumo)) {
							break;
						}
						postos.add(new int[] {bx, bz, rumo});
					}
				}
				return postos;
			}
			return postos;
		}

		/** As BANQUETAS na frente do balcão (do lado do freguês), cada uma com a chance dada. */
		void banquetas(List<int[]> balcao, Mobilia banqueta, double chance) {
			for (int[] b : balcao) {
				if (this.r.nextDouble() < chance) {
					this.por(b[0] + Comodos.DX[b[2]], b[1] + Comodos.DZ[b[2]], banqueta, (b[2] + 2) & 3);
				}
			}
		}

		/** O ENCOSTO mais longe da porta da frente, para o móvel virado para ela (o altar no fundo da nave). Devolve {x, z, rumo} ou null. */
		int[] longeDaFrente(Mobilia m) {
			int[] dist = this.distanciasDaFrente();
			List<int[]> lista = this.encostos(false);
			// os do fundo (a até 2 do mais longe da porta), o mais perto do meio da parede primeiro (o altar no meio do fundo, não no canto)
			int meioX = (this.x0 + this.x1) / 2;
			int meioZ = (this.z0 + this.z1) / 2;
			int longe = 0;
			for (int[] e : lista) {
				longe = Math.max(longe, dist[e[1] * this.w + e[0]]);
			}
			int corte = longe - 2;
			lista.removeIf(e -> dist[e[1] * this.w + e[0]] < corte);
			lista.sort(Comparator.<int[]>comparingInt(e -> (e[2] & 1) == 0 ? Math.abs(e[0] - meioX) : Math.abs(e[1] - meioZ))
					.thenComparingInt(e -> -dist[e[1] * this.w + e[0]]));
			for (int k = 0; k < Math.min(6, lista.size()); k++) {
				int[] e = lista.get(k);
				if (this.por(e[0], e[1], m, e[2])) {
					return e;
				}
			}
			return null;
		}

		/** Os CAIXAS do mercado: a 3 passos da entrada, de 2 em 2 (a passagem entre eles), virados para a entrada. */
		void caixas(Mobilia m, int quantos) {
			List<Integer> lista = this.aDistancia(3);
			int postos = 0;
			for (int i : lista) {
				if (postos >= quantos) {
					break;
				}
				int x = i % this.w;
				int z = i / this.w;
				boolean colado = false;
				for (int dx = -1; dx <= 1; dx++) {
					for (int dz = -1; dz <= 1; dz++) {
						colado |= this.c.contem(x + dx, z + dz) && this.ocupa[(z + dz) * this.w + x + dx] == m;
					}
				}
				if (!colado && this.por(x, z, m, this.paraAEntrada(x, z))) {
					postos++;
				}
			}
		}

		/**
		 * As CAMAS na parede (a cabeceira encostada, os pés para dentro); a hospitalar com o soro ou o monitor ao lado da cabeceira.
		 * Devolve a cabeceira da última posta ({x, z, rumo}), ou null.
		 */
		int[] camas(Mobilia cama, int quantas) {
			List<int[]> lista = this.encostos(false);
			int postas = 0;
			int[] ultima = null;
			for (int tentativa = 0; tentativa < quantas * 4 && postas < quantas && !lista.isEmpty(); tentativa++) {
				int[] e = lista.get(this.r.nextInt(lista.size()));
				if (!this.porDuplo(e[0], e[1], cama, e[2])) {
					continue;
				}
				postas++;
				ultima = e;
				if (cama != Mobilia.CAMA_HOSPITALAR) {
					continue;
				}
				// a 4ª leva: o soro ou o monitor ao lado da cabeceira (90%) e, às vezes, o outro do outro lado
				int lado = this.r.nextBoolean() ? (e[2] + 1) & 3 : (e[2] + 3) & 3;
				double u = this.r.nextDouble();
				if (u < 0.9) {
					boolean soro = u < 0.5;
					this.por(e[0] + Comodos.DX[lado], e[1] + Comodos.DZ[lado], soro ? Mobilia.SUPORTE_DE_SORO : Mobilia.MONITOR_HOSPITALAR, e[2]);
					if (this.r.nextDouble() < 0.35) {
						int outro = (lado + 2) & 3;
						this.por(e[0] + Comodos.DX[outro], e[1] + Comodos.DZ[outro], soro ? Mobilia.MONITOR_HOSPITALAR : Mobilia.SUPORTE_DE_SORO, e[2]);
					}
				}
			}
			return ultima;
		}

		/** Os BANCOS da praça: na beira do caminho (a calçada colada no chão), virados para o caminho; a lixeira às vezes ao lado. */
		void bancos(int quantos) {
			List<int[]> lista = new ArrayList<>();
			for (int i : this.c.celulas) {
				int x = i % this.w;
				int z = i / this.w;
				if (!this.livre(x, z) || this.c.piso[i] != Peca.CHAO) {
					continue;
				}
				for (int k = 0; k < 4; k++) {
					int nx = x + Comodos.DX[k];
					int nz = z + Comodos.DZ[k];
					if (this.c.contem(nx, nz) && this.c.piso[nz * this.w + nx] == Peca.CALCADA) {
						lista.add(new int[] {x, z, k});
					}
				}
			}
			if (lista.isEmpty()) {
				// a praça toda de calçada: os bancos a 2 da beira, virados para dentro
				for (int i : this.c.celulas) {
					int x = i % this.w;
					int z = i / this.w;
					int dist = this.distancias()[i];
					if (dist == 2 && this.livre(x, z)) {
						lista.add(new int[] {x, z, (this.paraAEntrada(x, z) + 2) & 3});
					}
				}
			}
			int postos = 0;
			for (int tentativa = 0; tentativa < quantos * 4 && postos < quantos && !lista.isEmpty(); tentativa++) {
				int[] e = lista.get(this.r.nextInt(lista.size()));
				if (!this.por(e[0], e[1], Mobilia.BANCO_DE_PRACA, e[2])) {
					continue;
				}
				postos++;
				if (this.r.nextDouble() < 0.5) {
					int lado = this.r.nextBoolean() ? (e[2] + 1) & 3 : (e[2] + 3) & 3;
					this.por(e[0] + Comodos.DX[lado], e[1] + Comodos.DZ[lado], Mobilia.LIXEIRA_DE_POSTE, e[2]);
				}
			}
		}

		/** Vira o móvel já posto em (x, z) para o rumo (o balcão da recepção, de frente para as cadeiras). */
		void virar(int x, int z, int rumo) {
			if (this.c.contem(x, z) && this.ocupa[z * this.w + x] != null) {
				this.rumo[z * this.w + x] = rumo & 3;
			}
		}

		/** O rumo do meio do cômodo para o meio dos postos dados ({x, z, ...}): o eixo de maior diferença. */
		int rumoPara(List<int[]> postos) {
			double bx = 0;
			double bz = 0;
			for (int[] b : postos) {
				bx += b[0];
				bz += b[1];
			}
			double dx = bx / postos.size() - (this.x0 + this.x1) / 2.0;
			double dz = bz / postos.size() - (this.z0 + this.z1) / 2.0;
			if (Math.abs(dx) < 1e-9 && Math.abs(dz) < 1e-9) {
				return this.rumoDaFrente();
			}
			return Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? 1 : 3) : (dz > 0 ? 2 : 0);
		}

		/** Tira os móveis das células dadas (a cela que não coube inteira). */
		private void desfazer(List<Integer> postas) {
			for (int i : postas) {
				if (this.ocupa[i] != null && !this.ocupa[i].passavel()) {
					this.postos--;
				}
				this.ocupa[i] = null;
				this.estado[i] = null;
			}
		}

		/**
		 * A CELA DE GRADE (a 3ª leva) num canto (duas paredes em L): o miolo de 2 ou 3 por 2 ou 3 colado nas paredes, a grade fechando os dois
		 * lados de dentro (a porta de grade aberta no meio de um deles: o caminho entra por ela), o beliche encostado e a privada de aço no
		 * canto. Entra inteira ou não entra. Devolve se pôs.
		 */
		boolean cela() {
			List<int[]> cantos = new ArrayList<>();
			for (int i : this.c.celulas) {
				int x = i % this.w;
				int z = i / this.w;
				int p = this.c.paredes[i];
				for (int k = 0; k < 4 && this.livre(x, z); k++) {
					if ((p & (1 << k)) != 0 && (p & (1 << ((k + 1) & 3))) != 0) {
						cantos.add(new int[] {x, z, k});
					}
				}
			}
			for (int tentativa = 0; tentativa < 6 && !cantos.isEmpty(); tentativa++) {
				int[] e = cantos.get(this.r.nextInt(cantos.size()));
				int k = e[2];
				int da = (k + 2) & 3;
				int db = (k + 3) & 3;
				int wa = 2 + this.r.nextInt(2);
				int wb = 2 + this.r.nextInt(2);
				// todas as células (o miolo e a grade) livres
				boolean cabe = true;
				for (int i = 0; i <= wa && cabe; i++) {
					for (int j = 0; j <= wb && cabe; j++) {
						cabe = this.livre(e[0] + i * Comodos.DX[da] + j * Comodos.DX[db], e[1] + i * Comodos.DZ[da] + j * Comodos.DZ[db]);
					}
				}
				if (!cabe) {
					continue;
				}
				List<Integer> postas = new ArrayList<>();
				// a porta primeiro (o caminho do miolo passa por ela), no meio do lado de i = wa; a grade nos dois lados de dentro
				int pj = wb / 2;
				boolean ok = this.porNa(e, da, db, wa, pj, Mobilia.PORTA_DE_CELA, da, postas);
				for (int j = 0; j <= wb && ok; j++) {
					if (j != pj) {
						ok = this.porNa(e, da, db, wa, j, Mobilia.GRADE_DE_CELA, da, postas);
					}
				}
				for (int i = 0; i < wa && ok; i++) {
					ok = this.porNa(e, da, db, i, wb, Mobilia.GRADE_DE_CELA, db, postas);
				}
				if (ok) {
					// o miolo: a privada no canto, o beliche encostado na parede do lado de k (virado para dentro)
					this.porNa(e, da, db, 0, 0, Mobilia.PRIVADA_DE_ACO, da, postas);
					this.porNa(e, da, db, 0, wb - 1, Mobilia.BELICHE, da, postas);
					return true;
				}
				this.desfazer(postas);
			}
			return false;
		}

		/** Põe na célula (i, j) da cela (i ao longo de 'da', j de 'db', a partir do canto 'e'), anotando a célula; devolve se pôs. */
		private boolean porNa(int[] e, int da, int db, int i, int j, Mobilia m, int rumo, List<Integer> postas) {
			int x = e[0] + i * Comodos.DX[da] + j * Comodos.DX[db];
			int z = e[1] + i * Comodos.DZ[da] + j * Comodos.DZ[db];
			if (!this.por(x, z, m, rumo)) {
				return false;
			}
			postas.add(z * this.w + x);
			return true;
		}

		/** O PARQUINHO: o balanço, o escorregador e a gangorra juntos, num pedaço de 5 x 5 livre (no chão de terra, se houver). */
		void parquinho() {
			int[] celulas = this.c.celulas;
			for (int tentativa = 0; tentativa < 25; tentativa++) {
				int i = celulas[this.r.nextInt(celulas.length)];
				int x = i % this.w;
				int z = i / this.w;
				boolean cabe = true;
				for (int dx = -2; dx <= 2 && cabe; dx++) {
					for (int dz = -2; dz <= 2 && cabe; dz++) {
						cabe = this.livre(x + dx, z + dz);
					}
				}
				if (!cabe || tentativa < 15 && this.c.piso[i] != Peca.CHAO) {
					continue;
				}
				int rumo = this.r.nextInt(4);
				this.por(x, z, Mobilia.BALANCO, rumo);
				int lado = (rumo + 1) & 3;
				this.por(x + 2 * Comodos.DX[lado], z + 2 * Comodos.DZ[lado], Mobilia.ESCORREGADOR, rumo);
				this.por(x - 2 * Comodos.DX[lado], z - 2 * Comodos.DZ[lado], Mobilia.GANGORRA, lado);
				return;
			}
		}
	}
}
