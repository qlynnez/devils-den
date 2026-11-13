package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Volume;

/**
 * Os CÔMODOS de um prédio desenhado (o Volume pronto das Ruínas, já com o estrago e a queda), sem o jogo (a 1ª leva da decoração,
 * 15/10/2026; o plano, seção 3). A regra é a do lugar de guardar das Ruínas (Arquiteto.lugarDeGuardar): a célula do cômodo tem o piso
 * firme embaixo (PISO, LAJE, as lajes com viga), o AR nela e nada sólido em cima, e um teto até 3 andares acima. As células vizinhas
 * (em cruz, no mesmo y) formam o cômodo; a parede, o vidro e a grade separam.
 *
 * A PORTA é o GARGALO: a célula boa com sólido dos dois lados num eixo e livre dos dois lados no outro (o vão da porta na parede, o
 * corredor de 1). Ela fica fora dos cômodos (nada se põe nela) e separa uma sala da outra. As ENTRADAS do cômodo são as células dele
 * coladas numa porta ou num vão que não é cômodo (o buraco do estrago, a beira do lote, o vão da escada): nada se põe nelas, e o caminho
 * dos móveis parte delas.
 *
 * O cômodo A CÉU ABERTO (a praça e o parque): o piso é a calçada, o chão, o piso ou o concreto, só no y 1, sem teto.
 *
 * A 4ª leva (16/10/2026): o BURACO NO TETO (a telha que caiu no galpão, a laje que o estrago abriu) não parte mais o cômodo: a célula
 * sem teto conta quando, nos DOIS rumos de um eixo, a até ALCANCE_DO_BURACO pelo mesmo piso (a parede corta), há uma célula com teto (o
 * terraço da cobertura, sem teto dos dois lados, continua fora). Cada cômodo sabe quantas PORTAS tem (os grupos de vãos colados nele: o banheiro é o de uma porta
 * só) e o mapa das passagens do andar (a distância de um cômodo ao outro: a cozinha perto da sala). E a OFICINA do posto: o piso de
 * concreto conta debaixo do telhado de chapa (comOficina).
 */
public final class Comodos {
	private Comodos() {
	}

	/** Um cômodo: o y (a partir do piso do térreo), as células (x + z * largura do Volume), as entradas e as reservadas. */
	public static final class Comodo {
		public final int y;
		public final int largura;
		public final int[] celulas;
		/** As células do cômodo coladas numa porta ou num vão. */
		public final boolean[] entrada;
		/** As que não recebem móvel: as entradas e as perto da escada (a 1, como o pertoDeEscada das Ruínas). */
		public final boolean[] reservada;
		/** Os lados (bits: 1 norte, 2 leste, 4 sul, 8 oeste) com uma parede de encostar, por célula do Volume. */
		public final byte[] paredes;
		/** Os lados com um VIDRO (a vitrine, a janela; os mesmos bits): as prateleiras e a vitrine da loja encostam nele (a 2ª leva). */
		public final byte[] vidros;
		/** A peça embaixo de cada célula (a praça: a calçada ou o chão). */
		public final Peca[] piso;
		/** Quantas portas (os grupos de vãos e de passagens colados no cômodo; a 4ª leva: o banheiro é o de uma porta só). */
		public int portas;
		/** As PASSAGENS do andar (o gargalo: a porta, o corredor de 1), o mesmo mapa para todos os cômodos do y (a 4ª leva). */
		public boolean[] passagem;
		/**
		 * A ALTURA DO TETO de cada célula (a parte 2, 17/10/2026: a capacidade TETO, a luminária pendurada no bloco debaixo dele): quantos
		 * blocos acima do piso está a primeira peça sólida (de 2 a 12), ou 0 (o buraco no teto, a céu aberto).
		 */
		public final byte[] teto;
		final boolean[] dele;
		/**
		 * A ZONA (a decoração parte 3, a frente 1D, 18/10/2026): o pedaço de um cômodo grande que já sabe o que é (o saguão, a restituição e a
		 * revista do terminal, partidos do térreo dele: InterioresDoAeroporto.comodos); null no cômodo de sempre.
		 */
		public Ambiente zona;
		/**
		 * Os LUGARES do pedaço (a parte 3): no saguão, a fileira do check-in ({x, z, rumo do lado do passageiro}); na restituição, os anéis
		 * das esteiras ({x0, z0, x1, z1}). Vazio no cômodo de sempre.
		 */
		public List<int[]> lugares = List.of();
		/**
		 * Os ANÉIS das esteiras em volta do pedaço (a revisão da 1D, 18/10/2026: os pedaços do térreo do terminal; {x0, z0, x1, z1}): a beira
		 * deles fica livre (InterioresDoAeroporto.beiraLivre). Vazio no cômodo de sempre.
		 */
		public List<int[]> aneis = List.of();
		/**
		 * A CÉU ABERTO (a frente 2A da decoração parte 3, 31/10/2026; o acréscimo do dono, a lista §1.2): o saguão do terminal que perdeu o teto
		 * no corte dos andares (Comodos.aCeuAberto): as células sem teto (o teto 0), os móveis gastos pelo tempo. False no cômodo de sempre.
		 */
		public boolean aCeuAberto;
		/**
		 * A ALA DE ANTES DO CORTE (a frente 4A da decoração parte 3, 06/11/2026: Aeroporto4A.cortar): a ala de cima do terminal de que saíram
		 * a imigração, o free shop e a revistaria; as receitas de sempre leem esta, inteira (Interiores.semCorte), e nada delas anda. Null no
		 * cômodo de sempre.
		 */
		public Comodo antesDoCorte;

		Comodo(int y, int largura, int profundidade, List<Integer> celulas) {
			this.y = y;
			this.largura = largura;
			this.celulas = celulas.stream().mapToInt(Integer::intValue).toArray();
			int n = largura * profundidade;
			this.entrada = new boolean[n];
			this.reservada = new boolean[n];
			this.paredes = new byte[n];
			this.vidros = new byte[n];
			this.piso = new Peca[n];
			this.teto = new byte[n];
			this.dele = new boolean[n];
			for (int c : this.celulas) {
				this.dele[c] = true;
			}
		}

		public boolean contem(int x, int z) {
			return x >= 0 && z >= 0 && x < this.largura && z * this.largura + x < this.dele.length && this.dele[z * this.largura + x];
		}

		public int tamanho() {
			return this.celulas.length;
		}

		public int quantasEntradas() {
			int n = 0;
			for (int c : this.celulas) {
				n += this.entrada[c] ? 1 : 0;
			}
			return n;
		}
	}

	public static final int[] DX = {0, 1, 0, -1};
	public static final int[] DZ = {-1, 0, 1, 0};

	/** Os cômodos de dentro do prédio, andar por andar (o y crescente), cada um na ordem da busca. */
	public static List<Comodo> de(Volume v) {
		return buscar(v, false, false, ALCANCE_DO_TETO);
	}

	/**
	 * Os mesmos, com o teto procurado até 'alcance' blocos acima (a parte 3, 18/10/2026: o HANGAR do aeroporto, de 11 a 22 de pé-direito; com
	 * os 12 de sempre o hangar grande ficava sem cômodo). Os outros tipos não mudam.
	 */
	public static List<Comodo> de(Volume v, int alcance) {
		return buscar(v, false, false, alcance);
	}

	/** Os cômodos com a OFICINA (o posto, a 4ª leva): o piso de concreto também conta, debaixo do telhado de chapa. */
	public static List<Comodo> comOficina(Volume v) {
		return buscar(v, false, true, ALCANCE_DO_TETO);
	}

	/** Os pedaços a céu aberto (a praça, o parque): só no y 1. */
	public static List<Comodo> aoAr(Volume v) {
		return buscar(v, true, false, ALCANCE_DO_TETO);
	}

	/** Até onde se procura o teto em volta da célula sem teto (o buraco do telhado). */
	static final int ALCANCE_DO_BURACO = 16;
	/** Até onde se procura o teto acima da célula (de 2 a 12 blocos: o teto até 3 andares acima). */
	static final int ALCANCE_DO_TETO = 12;

	private static List<Comodo> buscar(Volume v, boolean aoAr, boolean oficina, int alcance) {
		int w = v.largura;
		int d = v.profundidade;
		List<Comodo> saida = new ArrayList<>();
		int yMax = aoAr ? 1 : v.altura - 2;
		for (int y = 1; y <= yMax; y++) {
			boolean[] boa = new boolean[w * d];
			boolean[] porta = new boolean[w * d];
			boolean alguma = false;
			for (int z = 0; z < d; z++) {
				for (int x = 0; x < w; x++) {
					if (aoAr ? boaAoAr(v, x, y, z) : boa(v, x, y, z, oficina, alcance)) {
						boa[z * w + x] = true;
						alguma = true;
					}
				}
			}
			if (!alguma) {
				continue;
			}
			if (!aoAr) {
				// o buraco no teto (a 4ª leva): a célula sem teto, cercada de teto em 3 dos 4 rumos, também conta
				boolean[] tapado = buracos(v, y, boa, oficina);
				for (int z = 0; z < d; z++) {
					for (int x = 0; x < w; x++) {
						boa[z * w + x] |= tapado[z * w + x];
						porta[z * w + x] = boa[z * w + x] && gargalo(v, x, y, z);
					}
				}
			}
			boolean[] visto = new boolean[w * d];
			for (int i = 0; i < w * d; i++) {
				if (!boa[i] || porta[i] || visto[i]) {
					continue;
				}
				List<Integer> celulas = new ArrayList<>();
				int[] fila = new int[w * d];
				int ini = 0;
				int fim = 0;
				fila[fim++] = i;
				visto[i] = true;
				while (ini < fim) {
					int c = fila[ini++];
					celulas.add(c);
					int cx = c % w;
					int cz = c / w;
					for (int k = 0; k < 4; k++) {
						int nx = cx + DX[k];
						int nz = cz + DZ[k];
						if (nx < 0 || nz < 0 || nx >= w || nz >= d) {
							continue;
						}
						int ni = nz * w + nx;
						if (boa[ni] && !porta[ni] && !visto[ni]) {
							visto[ni] = true;
							fila[fim++] = ni;
						}
					}
				}
				Comodo cm = new Comodo(y, w, d, celulas);
				for (int c : cm.celulas) {
					int cx = c % w;
					int cz = c / w;
					cm.piso[c] = v.em(cx, y - 1, cz);
					byte p = 0;
					byte vd = 0;
					for (int k = 0; k < 4; k++) {
						int nx = cx + DX[k];
						int nz = cz + DZ[k];
						Peca vizinha = v.em(nx, y, nz);
						if (encostavel(vizinha)) {
							p |= (byte) (1 << k);
						} else if (vidro(vizinha)) {
							vd |= (byte) (1 << k);
						}
						boolean dentroDoLote = nx >= 0 && nz >= 0 && nx < w && nz < d;
						boolean vao = !vizinha.solida() && (!dentroDoLote || !boa[nz * w + nx] || porta[nz * w + nx]);
						if (vao) {
							cm.entrada[c] = true;
						}
					}
					cm.paredes[c] = p;
					cm.vidros[c] = vd;
					cm.teto[c] = (byte) alturaDoTeto(v, cx, y, cz, alcance);
					cm.reservada[c] = cm.entrada[c] || (!aoAr && pertoDeEscada(v, cx, y, cz));
				}
				cm.passagem = porta;
				cm.portas = contarPortas(v, cm, y);
				saida.add(cm);
			}
		}
		return saida;
	}

	/** A célula de dentro: o piso firme embaixo, o ar nela, nada sólido em cima e um teto até 3 andares acima. */
	static boolean boa(Volume v, int x, int y, int z) {
		return boa(v, x, y, z, false);
	}

	/** A mesma, e com 'oficina' também o piso de concreto debaixo do telhado de CHAPA (a oficina do posto; não a cobertura das bombas). */
	static boolean boa(Volume v, int x, int y, int z, boolean oficina) {
		return boa(v, x, y, z, oficina, ALCANCE_DO_TETO);
	}

	private static boolean boa(Volume v, int x, int y, int z, boolean oficina, int alcance) {
		if (!chao(v, x, y, z, oficina)) {
			return false;
		}
		Peca teto = teto(v, x, y, z, alcance);
		return teto != null && (v.em(x, y - 1, z) != Peca.CONCRETO || teto == Peca.CHAPA);
	}

	/** O piso firme embaixo (com 'oficina', também o concreto), o ar na célula e nada sólido em cima (sem olhar o teto). */
	private static boolean chao(Volume v, int x, int y, int z, boolean oficina) {
		Peca chao = v.em(x, y - 1, z);
		if (oficina && chao == Peca.CONCRETO) {
			// a oficina do posto não desenha o ar de dentro (o NADA: o ar do mundo)
			return !v.em(x, y, z).solida() && !v.em(x, y + 1, z).solida();
		}
		boolean piso = chao == Peca.PISO || chao == Peca.LAJE || chao == Peca.LAJE_VIGA_X || chao == Peca.LAJE_VIGA_Z;
		return piso && v.em(x, y, z) == Peca.AR && !v.em(x, y + 1, z).solida();
	}

	/** A altura do teto da célula (a parte 2): de 2 a 12 blocos acima, a primeira peça sólida; 0 sem teto. */
	static int alturaDoTeto(Volume v, int x, int y, int z) {
		return alturaDoTeto(v, x, y, z, ALCANCE_DO_TETO);
	}

	private static int alturaDoTeto(Volume v, int x, int y, int z, int alcance) {
		for (int k = 2; k <= alcance; k++) {
			if (v.em(x, y + k, z).solida()) {
				return k;
			}
		}
		return 0;
	}

	/** O teto da célula: a primeira peça sólida de 2 a 12 acima, ou null. */
	private static Peca teto(Volume v, int x, int y, int z, int alcance) {
		for (int k = 2; k <= alcance; k++) {
			Peca p = v.em(x, y + k, z);
			if (p.solida()) {
				return p;
			}
		}
		return null;
	}

	/**
	 * O BURACO NO TETO (a 4ª leva): as células com o chão bom e sem teto que, nos dois rumos de um eixo (o norte e o sul, ou o leste e o
	 * oeste), andando pelo chão bom até ALCANCE_DO_BURACO, acham uma célula com teto (a 'boa' do andar): a faixa comprida de telha caída
	 * também (ela tem teto dos dois lados de través). O terraço da cobertura e a beira aberta do prédio ficam fora (a parede e o vazio
	 * cortam a busca); o concreto da oficina também (o pátio do posto não vira oficina).
	 */
	private static boolean[] buracos(Volume v, int y, boolean[] boa, boolean oficina) {
		int w = v.largura;
		int d = v.profundidade;
		boolean[] tapado = new boolean[w * d];
		for (int z = 0; z < d; z++) {
			for (int x = 0; x < w; x++) {
				if (boa[z * w + x] || !chao(v, x, y, z, false)) {
					continue;
				}
				boolean[] achou = new boolean[4];
				for (int k = 0; k < 4; k++) {
					int nx = x;
					int nz = z;
					for (int passo = 1; passo <= ALCANCE_DO_BURACO; passo++) {
						nx += DX[k];
						nz += DZ[k];
						if (nx < 0 || nz < 0 || nx >= w || nz >= d || !chao(v, nx, y, nz, oficina)) {
							break;
						}
						if (boa[nz * w + nx]) {
							achou[k] = true;
							break;
						}
					}
				}
				tapado[z * w + x] = achou[0] && achou[2] || achou[1] && achou[3];
			}
		}
		return tapado;
	}

	/**
	 * As PORTAS do cômodo (a 4ª leva): os vizinhos abertos que não são dele (a passagem, o vão, o buraco da parede), juntos pela vizinhança
	 * (a porta larga e o corredor contam uma vez só).
	 */
	private static int contarPortas(Volume v, Comodo cm, int y) {
		int w = cm.largura;
		int n = cm.dele.length;
		boolean[] fora = new boolean[n];
		List<Integer> lista = new ArrayList<>();
		int[] grupoDe = new int[n];
		for (int c : cm.celulas) {
			for (int k = 0; k < 4; k++) {
				int nx = c % w + DX[k];
				int nz = c / w + DZ[k];
				if (nx < 0 || nz < 0 || nx >= w || nz * w + nx >= n) {
					// a beira do lote também é uma saída
					if (!v.em(nx, y, nz).solida()) {
						lista.add(-1);
					}
					continue;
				}
				int ni = nz * w + nx;
				if (!cm.dele[ni] && !fora[ni] && !v.em(nx, y, nz).solida()) {
					fora[ni] = true;
					lista.add(ni);
				}
			}
		}
		int grupos = lista.contains(-1) ? 1 : 0;
		for (int i : lista) {
			if (i < 0 || grupoDe[i] != 0) {
				continue;
			}
			grupos++;
			List<Integer> fila = new ArrayList<>();
			fila.add(i);
			grupoDe[i] = grupos;
			for (int k = 0; k < fila.size(); k++) {
				int a = fila.get(k);
				for (int j = 0; j < 4; j++) {
					int nx = a % w + DX[j];
					int nz = a / w + DZ[j];
					if (nx < 0 || nz < 0 || nx >= w || nz * w + nx >= n) {
						continue;
					}
					int ni = nz * w + nx;
					if (fora[ni] && grupoDe[ni] == 0) {
						grupoDe[ni] = grupos;
						fila.add(ni);
					}
				}
			}
		}
		return grupos;
	}

	/**
	 * O SAGUÃO A CÉU ABERTO (a frente 2A da decoração parte 3, 31/10/2026; o acréscimo do dono de 25/10/2026, a lista §1.2: "Sim, mobilia o
	 * saguão a céu aberto na onda 2"): o cômodo das células do andar 'y' que têm o chão de dentro (o piso firme embaixo, o ar nela, nada sólido
	 * em cima) e NENHUM teto até ALCANCE_DO_TETO (o alto cortado pelo estrago do Arquiteto), ligadas às células de 'partida' (a fileira do
	 * check-in) pelos rumos, sem passar pelas portas (o gargalo) nem pelas células com teto (as dos outros cômodos). A beira com o que não é
	 * dele vira entrada (o vão aberto); o teto de cada célula é 0. Null se nenhuma célula de partida é assim.
	 */
	static Comodo aCeuAberto(Volume v, int y, List<Integer> partida, boolean[] deOutro) {
		int w = v.largura;
		int d = v.profundidade;
		boolean[] boa = new boolean[w * d];
		// as células dos cômodos de antes (o buraco no teto, cercado de teto, já é de um deles) não entram: vistas desde o começo
		boolean[] visto = deOutro.clone();
		List<Integer> celulas = new ArrayList<>();
		List<Integer> fila = new ArrayList<>();
		for (int i : partida) {
			int x = i % w;
			int z = i / w;
			if (i >= 0 && i < w * d && !visto[i] && semTeto(v, x, y, z)) {
				visto[i] = true;
				fila.add(i);
			}
		}
		for (int q = 0; q < fila.size(); q++) {
			int c = fila.get(q);
			boa[c] = true;
			celulas.add(c);
			for (int k = 0; k < 4; k++) {
				int nx = c % w + DX[k];
				int nz = c / w + DZ[k];
				if (nx < 0 || nz < 0 || nx >= w || nz >= d) {
					continue;
				}
				int ni = nz * w + nx;
				if (!visto[ni] && semTeto(v, nx, y, nz)) {
					visto[ni] = true;
					fila.add(ni);
				}
			}
		}
		if (celulas.isEmpty()) {
			return null;
		}
		java.util.Collections.sort(celulas);
		Comodo cm = new Comodo(y, w, d, celulas);
		cm.aCeuAberto = true;
		boolean[] porta = new boolean[w * d];
		for (int c : cm.celulas) {
			int cx = c % w;
			int cz = c / w;
			cm.piso[c] = v.em(cx, y - 1, cz);
			byte p = 0;
			byte vd = 0;
			for (int k = 0; k < 4; k++) {
				int nx = cx + DX[k];
				int nz = cz + DZ[k];
				Peca vizinha = v.em(nx, y, nz);
				if (encostavel(vizinha)) {
					p |= (byte) (1 << k);
				} else if (vidro(vizinha)) {
					vd |= (byte) (1 << k);
				}
				boolean dentroDoLote = nx >= 0 && nz >= 0 && nx < w && nz < d;
				if (!vizinha.solida() && (!dentroDoLote || !boa[nz * w + nx])) {
					cm.entrada[c] = true;
				}
			}
			cm.paredes[c] = p;
			cm.vidros[c] = vd;
			cm.teto[c] = 0;
			cm.reservada[c] = cm.entrada[c] || pertoDeEscada(v, cx, y, cz);
		}
		cm.passagem = porta;
		cm.portas = contarPortas(v, cm, y);
		return cm;
	}

	/**
	 * Os PEDAÇOS AO AR da 3D (a decoração parte 3, a onda 3, a frente 3D, 05/11/2026: o quintal, a varanda e a laje da casa, a quadra e o pátio
	 * da escola, o piso do coreto, o cofre do banco): as células 'boas' do andar y (no quadro do Volume), em pedaços ligados pelos rumos, cada
	 * pedaço um cômodo com a zona dada (a mesma regra do aCeuAberto: o piso, as paredes de encostar, os vidros, o teto de cada célula, a beira
	 * com o que não é dele como entrada; e as 'reservadas' a mais: o caminho da porta, o portão). Com 'beiraAberta' falso (o quintal: a beira
	 * do lote sem muro não é passagem), as entradas são só as reservadas a mais (o caminho da porta e do portão). Os pedaços de menos de
	 * 'minimo' células ficam de fora.
	 */
	static List<Comodo> pedacosAoAr(Volume v, int y, boolean[] boa, boolean[] reservar, Ambiente zona, int minimo, boolean beiraAberta) {
		int w = v.largura;
		int d = v.profundidade;
		List<Comodo> saida = new ArrayList<>();
		boolean[] visto = new boolean[w * d];
		for (int i = 0; i < w * d; i++) {
			if (!boa[i] || visto[i]) {
				continue;
			}
			List<Integer> celulas = new ArrayList<>();
			List<Integer> fila = new ArrayList<>();
			fila.add(i);
			visto[i] = true;
			for (int q = 0; q < fila.size(); q++) {
				int c = fila.get(q);
				celulas.add(c);
				for (int k = 0; k < 4; k++) {
					int nx = c % w + DX[k];
					int nz = c / w + DZ[k];
					if (nx < 0 || nz < 0 || nx >= w || nz >= d) {
						continue;
					}
					int ni = nz * w + nx;
					if (boa[ni] && !visto[ni]) {
						visto[ni] = true;
						fila.add(ni);
					}
				}
			}
			if (celulas.size() < minimo) {
				continue;
			}
			java.util.Collections.sort(celulas);
			Comodo cm = new Comodo(y, w, d, celulas);
			cm.zona = zona;
			cm.aCeuAberto = true;
			boolean[] dele = new boolean[w * d];
			for (int c : cm.celulas) {
				dele[c] = true;
			}
			for (int c : cm.celulas) {
				int cx = c % w;
				int cz = c / w;
				cm.piso[c] = v.em(cx, y - 1, cz);
				byte p = 0;
				byte vd = 0;
				for (int k = 0; k < 4; k++) {
					int nx = cx + DX[k];
					int nz = cz + DZ[k];
					Peca vizinha = v.em(nx, y, nz);
					if (encostavel(vizinha)) {
						p |= (byte) (1 << k);
					} else if (vidro(vizinha)) {
						vd |= (byte) (1 << k);
					}
					boolean dentroDoLote = nx >= 0 && nz >= 0 && nx < w && nz < d;
					if (beiraAberta && !vizinha.solida() && (!dentroDoLote || !dele[nz * w + nx])) {
						cm.entrada[c] = true;
					}
				}
				cm.entrada[c] |= reservar != null && reservar[c];
				cm.paredes[c] = p;
				cm.vidros[c] = vd;
				cm.teto[c] = (byte) alturaDoTeto(v, cx, y, cz);
				cm.reservada[c] = cm.entrada[c] || pertoDeEscada(v, cx, y, cz);
			}
			cm.passagem = new boolean[w * d];
			cm.portas = contarPortas(v, cm, y);
			saida.add(cm);
		}
		return saida;
	}

	/** A célula do saguão a céu aberto: o chão de dentro, fora do vão da porta, e nenhum teto até ALCANCE_DO_TETO. */
	private static boolean semTeto(Volume v, int x, int y, int z) {
		return chao(v, x, y, z, false) && teto(v, x, y, z, ALCANCE_DO_TETO) == null && !gargalo(v, x, y, z);
	}

	/**
	 * Um PEDAÇO do cômodo (a parte 3, 18/10/2026: o térreo do terminal partido em saguão, revista e restituição): as células dadas, com o piso,
	 * as paredes, os vidros, o teto, as entradas e as reservadas do pai; a beira com o resto do pai vira ENTRADA (o vão aberto entre os dois: o
	 * caminho dos móveis parte dela e nada se põe nela). A zona diz o que o pedaço é.
	 */
	static Comodo pedaco(Comodo pai, List<Integer> celulas, Ambiente zona) {
		int w = pai.largura;
		int n = pai.dele.length;
		Comodo c = new Comodo(pai.y, w, n / w, celulas);
		c.zona = zona;
		for (int i : c.celulas) {
			c.piso[i] = pai.piso[i];
			c.paredes[i] = pai.paredes[i];
			c.vidros[i] = pai.vidros[i];
			c.teto[i] = pai.teto[i];
			boolean beira = false;
			for (int k = 0; k < 4; k++) {
				int nx = i % w + DX[k];
				int nz = i / w + DZ[k];
				beira |= pai.contem(nx, nz) && !c.contem(nx, nz);
			}
			c.entrada[i] = pai.entrada[i] || beira;
			c.reservada[i] = pai.reservada[i] || beira;
		}
		c.passagem = pai.passagem;
		c.portas = pai.portas + 1;
		c.aCeuAberto = pai.aCeuAberto;
		return c;
	}

	/**
	 * A distância (em passos, pelas passagens do andar: a porta, o corredor de 1) do cômodo 'de' até o 'ate', no mesmo y; MAX_VALUE se não
	 * se chega (a 4ª leva: a cozinha perto da sala).
	 */
	public static int distancia(Comodo de, Comodo ate) {
		if (de.y != ate.y || de.passagem == null || de.largura != ate.largura) {
			return Integer.MAX_VALUE;
		}
		int w = de.largura;
		int n = de.dele.length;
		int[] dist = new int[n];
		java.util.Arrays.fill(dist, -1);
		int[] fila = new int[n];
		int ini = 0;
		int fim = 0;
		for (int c : de.celulas) {
			dist[c] = 0;
			fila[fim++] = c;
		}
		while (ini < fim) {
			int a = fila[ini++];
			for (int k = 0; k < 4; k++) {
				int nx = a % w + DX[k];
				int nz = a / w + DZ[k];
				if (nx < 0 || nz < 0 || nx >= w || nz * w + nx >= n) {
					continue;
				}
				int ni = nz * w + nx;
				if (dist[ni] >= 0) {
					continue;
				}
				if (ate.dele[ni]) {
					return dist[a] + 1;
				}
				if (de.passagem[ni]) {
					dist[ni] = dist[a] + 1;
					fila[fim++] = ni;
				}
			}
		}
		return Integer.MAX_VALUE;
	}

	/** A célula a céu aberto (a praça, o parque): a calçada, o chão, o piso ou o concreto embaixo, e nada sólido nela nem em cima. */
	static boolean boaAoAr(Volume v, int x, int y, int z) {
		Peca chao = v.em(x, y - 1, z);
		boolean piso = chao == Peca.CALCADA || chao == Peca.CHAO || chao == Peca.PISO || chao == Peca.CONCRETO || chao == Peca.ENTULHO;
		return piso && !v.em(x, y, z).solida() && !v.em(x, y + 1, z).solida();
	}

	/** O vão da porta (ou o corredor de 1): sólido dos dois lados num eixo, livre dos dois no outro. */
	static boolean gargalo(Volume v, int x, int y, int z) {
		boolean emX = v.em(x - 1, y, z).solida() && v.em(x + 1, y, z).solida();
		boolean emZ = v.em(x, y, z - 1).solida() && v.em(x, y, z + 1).solida();
		return emX != emZ;
	}

	/** Uma parede de verdade, para encostar (a mesma lista das Ruínas: não o vidro, a grade, o portão nem a escada). */
	static boolean encostavel(Peca peca) {
		return switch (peca) {
			case PAREDE, PAREDE_GASTA, BASE, PILAR, FAIXA, CONCRETO, CHAPA, PAINEL_VERMELHO, PAINEL_AZUL, PAINEL_VERDE, PAINEL_AMARELO,
					PAINEL_BRANCO -> true;
			default -> false;
		};
	}

	/** O vidro (inteiro ou quebrado, o fumê): a vitrine e a janela, onde a prateleira também encosta. */
	static boolean vidro(Peca peca) {
		return switch (peca) {
			case VIDRO_X, VIDRO_Z, VIDRO_QUEBRADO_X, VIDRO_QUEBRADO_Z, VIDRO_FUME -> true;
			default -> false;
		};
	}

	/** A escada a 1 bloco (em cima, embaixo, em volta): o caminho de subir fica livre. */
	static boolean pertoDeEscada(Volume v, int x, int y, int z) {
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				for (int dy = -1; dy <= 1; dy++) {
					if (v.em(x + dx, y + dy, z + dz).escada()) {
						return true;
					}
				}
			}
		}
		return false;
	}
}
