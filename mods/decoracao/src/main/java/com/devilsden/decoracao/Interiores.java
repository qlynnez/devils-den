package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * OS MÓVEIS DE UM PRÉDIO (a 1ª leva da decoração, 15/10/2026; o plano, seções 2 e 3), sem o jogo: os cômodos do Volume pronto
 * (Comodos), o ambiente de cada um (Ambiente) e as RECEITAS de cada ambiente, com as regras:
 * - nada nas entradas (a célula colada na porta ou no vão) nem a 1 da escada;
 * - o CAMINHO: depois de cada móvel, das entradas se chega a 80% ou mais do piso livre do cômodo (senão o móvel sai);
 * - a DENSIDADE pelo estado do prédio: os móveis que fecham o caminho cobrem até 15% (o destruído) a 40% (o inteiro) do piso;
 * - o ESTADO de cada móvel pelo estado do prédio: o mais destruído tem mais gastos e tombados; a loja saqueada (12% das vendinhas), quase
 *   tudo tombado;
 * - tudo só no AR do Volume (o Mobiliar ainda confere o ar do mundo e desvia dos veículos).
 * As receitas: o ENCOSTADO (a corrida de prateleiras numa parede, virada para dentro), as FILEIRAS (as gôndolas, as baias, as cadeiras de
 * espera, com o corredor), o BALCÃO perto da entrada, as ILHAS (a mesa com a cadeira), os CANTOS e o SOLTO.
 * O sorteio é próprio (SplittableRandom com o SAL da decoração, pela semente do prédio): não mexe no desenho das Ruínas. Os números são
 * proposta do agente.
 */
public final class Interiores {
	/** O sal da decoração (o sorteio próprio, como o do Arquiteto.guardar). */
	static final long SAL = 0xDEC0_7A_C0_1AL;
	/** A fração das vendinhas que já foram saqueadas: as prateleiras no chão. */
	static final double SAQUEADA = 0.12;
	/** O caminho: das entradas se chega a esta fração do piso livre. */
	static final double CAMINHO = 0.8;

	private Interiores() {
	}

	/** Um móvel no mundo: o lugar, o tipo, o rumo (0 norte, 1 leste, 2 sul, 3 oeste: para onde a frente olha), o estado e, na cama, os pés. */
	public record Movel(int x, int y, int z, Mobilia mobilia, int rumo, Mobilia.Estado estado, boolean pes) {
	}

	/** Os móveis do prédio (em coordenadas do mundo), ou a lista vazia (o tipo sem ambiente nesta leva). */
	public static List<Movel> de(Predio p, Volume v) {
		Ambiente base = Ambiente.doTipo(p.tipo());
		if (base == Ambiente.NENHUM) {
			return List.of();
		}
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL));
		boolean saqueada = base == Ambiente.VENDINHA && r.nextDouble() < SAQUEADA;
		List<Comodo> comodos = base == Ambiente.PRACA ? Comodos.aoAr(v) : Comodos.de(v);
		List<Movel> saida = new ArrayList<>();
		for (Comodo c : comodos) {
			int andar = (c.y - 1) / Predio.ALTURA_DO_ANDAR;
			Ambiente a = Ambiente.doComodo(base, andar, c.tamanho());
			Arranjo arr = new Arranjo(c, p.estado(), saqueada, r);
			mobiliar(arr, a);
			for (int i : c.celulas) {
				if (arr.ocupa[i] == null) {
					continue;
				}
				saida.add(new Movel(p.x0() + i % c.largura, p.piso() + c.y, p.z0() + i / c.largura, arr.ocupa[i], arr.rumo[i], arr.estado[i],
						arr.pes[i]));
			}
		}
		return saida;
	}

	/** O ambiente do cômodo (o dev e a prévia: o mesmo sorteio do de). */
	public static Ambiente ambiente(Predio p, Comodo c) {
		return Ambiente.doComodo(Ambiente.doTipo(p.tipo()), (c.y - 1) / Predio.ALTURA_DO_ANDAR, c.tamanho());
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
		} else {
			for (int k = Math.max(1, n / 14); k > 0; k--) {
				a.ilha(Mobilia.MESA_DE_ESCRITORIO, Mobilia.CADEIRA_GIRATORIA);
			}
		}
		for (int k = a.r.nextInt(2 + n / 40); k > 0; k--) {
			a.solto(Mobilia.CADEIRA_GIRATORIA);
		}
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
			a.balcao(2, 1 + a.r.nextInt(3), Mobilia.BALCAO_COM_CAIXA, Mobilia.BALCAO);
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
		}
	}

	private static void mercado(Arranjo a, int n) {
		if (n < 25) {
			a.corrida(Mobilia.PRATELEIRA_DE_PAREDE, 3);
			for (int k = 1 + a.r.nextInt(3); k > 0; k--) {
				a.canto(Mobilia.ENGRADADOS);
			}
			return;
		}
		a.caixas(Mobilia.CAIXA_DE_MERCADO, 2 + Math.min(3, n / 120));
		a.corrida(Mobilia.GELADEIRA_DE_BEBIDAS, 3 + a.r.nextInt(4));
		a.corrida(Mobilia.GELADEIRA_DE_BEBIDAS, 2 + a.r.nextInt(3));
		for (int k = 1 + a.r.nextInt(2); k > 0; k--) {
			a.canto(Mobilia.BANCA_DE_CAIXOTES);
		}
		a.corrida(Mobilia.BANCA_DE_CAIXOTES, 2);
		a.fileiras(Mobilia.GONDOLA, 3, null);
		for (int k = 1 + a.r.nextInt(3); k > 0; k--) {
			a.solto(Mobilia.FREEZER_HORIZONTAL);
		}
		a.corrida(Mobilia.PRATELEIRA_DE_PAREDE, 4);
		for (int k = 2 + a.r.nextInt(4); k > 0; k--) {
			a.solto(Mobilia.CARRINHO_DE_COMPRAS);
		}
		for (int k = 2 + a.r.nextInt(3); k > 0; k--) {
			a.solto(Mobilia.CESTA);
		}
	}

	private static void farmacia(Arranjo a, int n) {
		if (n < 8) {
			a.corrida(Mobilia.PRATELEIRA_DE_REMEDIOS, 3);
			return;
		}
		a.balcao(2 + (n > 40 ? 1 : 0), 2 + a.r.nextInt(2), Mobilia.BALCAO_COM_CAIXA, Mobilia.BALCAO);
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

	private static void recepcao(Arranjo a, int n) {
		a.balcao(3, 3 + a.r.nextInt(2), Mobilia.BALCAO_COM_CAIXA, Mobilia.BALCAO);
		a.fileiras(Mobilia.CADEIRA_DE_ESPERA, 4, null, 6 + n / 25);
		for (int k = 2; k > 0; k--) {
			a.canto(Mobilia.VASO_DE_PLANTA_SECA);
		}
		if (a.r.nextDouble() < 0.6) {
			a.canto(Mobilia.BEBEDOURO_DE_GALAO);
		}
		for (int k = 1 + a.r.nextInt(2); k > 0; k--) {
			a.solto(Mobilia.CADEIRA_DE_RODAS);
		}
		for (int k = n / 25; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
	}

	private static void enfermaria(Arranjo a, int n) {
		if (n < 8) {
			if (a.r.nextDouble() < 0.6) {
				a.canto(a.r.nextBoolean() ? Mobilia.CILINDRO_DE_OXIGENIO : Mobilia.CARRINHO_DE_EMERGENCIA);
			}
			return;
		}
		a.camas(Math.max(1, n / 9));
		a.corrida(Mobilia.ARMARIO_DE_REMEDIOS, 1 + a.r.nextInt(2));
		for (int k = a.r.nextInt(3); k > 0; k--) {
			a.solto(Mobilia.BIOMBO);
		}
		if (a.r.nextDouble() < 0.6) {
			a.solto(Mobilia.CARRINHO_DE_EMERGENCIA);
		}
		for (int k = a.r.nextInt(3); k > 0; k--) {
			a.canto(Mobilia.CILINDRO_DE_OXIGENIO);
		}
		if (a.r.nextDouble() < 0.4) {
			a.solto(Mobilia.CADEIRA_DE_RODAS);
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
	}

	// ----------------------------------------------------------------------------------------------------------- o arranjo

	/** Os móveis de um cômodo, posto a posto, com as regras (o caminho, a densidade, as reservadas). */
	static final class Arranjo {
		final Comodo c;
		final int w;
		final SplittableRandom r;
		final double estadoDoPredio;
		final boolean saqueada;
		final Mobilia[] ocupa;
		final int[] rumo;
		final Mobilia.Estado[] estado;
		final boolean[] pes;
		final int alvo;
		int postos;
		private int[] distancia;

		Arranjo(Comodo c, double estadoDoPredio, boolean saqueada, SplittableRandom r) {
			this.c = c;
			this.w = c.largura;
			this.r = r;
			this.estadoDoPredio = Math.max(0, Math.min(1, estadoDoPredio));
			this.saqueada = saqueada;
			int n = c.reservada.length;
			this.ocupa = new Mobilia[n];
			this.rumo = new int[n];
			this.estado = new Mobilia.Estado[n];
			this.pes = new boolean[n];
			this.alvo = Math.max(1, (int) Math.round(c.tamanho() * densidade(this.estadoDoPredio)));
		}

		/** A fração do piso que os móveis podem cobrir: de 15% (o prédio destruído) a 40% (o inteiro). */
		static double densidade(double estado) {
			return 0.15 + 0.25 * estado;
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

		/** A cama: a cabeceira em (x, z), os pés à frente (no rumo). */
		boolean porDuplo(int x, int z, Mobilia m, int rumo) {
			int px = x + Comodos.DX[rumo];
			int pz = z + Comodos.DZ[rumo];
			if (this.postos + 1 >= this.alvo || !this.livre(x, z) || !this.livre(px, pz)) {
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

		/** As células livres com uma parede de encostar: {x, z, o rumo para dentro}. */
		List<int[]> encostos() {
			List<int[]> lista = new ArrayList<>();
			for (int i : this.c.celulas) {
				int x = i % this.w;
				int z = i / this.w;
				if (!this.livre(x, z) || this.c.paredes[i] == 0) {
					continue;
				}
				for (int k = 0; k < 4; k++) {
					if ((this.c.paredes[i] & (1 << k)) != 0) {
						lista.add(new int[] {x, z, (k + 2) & 3});
					}
				}
			}
			return lista;
		}

		/** A CORRIDA: até 'max' móveis lado a lado ao longo de uma parede, virados para dentro. */
		int corrida(Mobilia m, int max) {
			List<int[]> lista = this.encostos();
			for (int tentativa = 0; tentativa < 6 && !lista.isEmpty(); tentativa++) {
				int[] e = lista.get(this.r.nextInt(lista.size()));
				if (!this.por(e[0], e[1], m, e[2])) {
					continue;
				}
				int postos = 1;
				int parede = 1 << ((e[2] + 2) & 3);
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
			return 0;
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
		 * As FILEIRAS ao longo do lado comprido do cômodo, a cada 'passo' (a fileira e o corredor), longe 2 das paredes, com uma brecha a
		 * cada 5 a 8 (o corredor de través). Com 'cadeira', a cadeira na frente de cada móvel, virada para ele (a baia).
		 */
		void fileiras(Mobilia m, int passo, Mobilia cadeira) {
			this.fileiras(m, passo, cadeira, Integer.MAX_VALUE);
		}

		/** As fileiras com no máximo 'max' móveis (as cadeiras de espera da recepção: umas fileiras, não um auditório). */
		void fileiras(Mobilia m, int passo, Mobilia cadeira, int max) {
			int postos = 0;
			int x0 = Integer.MAX_VALUE;
			int x1 = Integer.MIN_VALUE;
			int z0 = Integer.MAX_VALUE;
			int z1 = Integer.MIN_VALUE;
			for (int i : this.c.celulas) {
				x0 = Math.min(x0, i % this.w);
				x1 = Math.max(x1, i % this.w);
				z0 = Math.min(z0, i / this.w);
				z1 = Math.max(z1, i / this.w);
			}
			boolean aoLongoDeX = x1 - x0 >= z1 - z0;
			int a0 = aoLongoDeX ? x0 : z0;
			int a1 = aoLongoDeX ? x1 : z1;
			int b0 = aoLongoDeX ? z0 : x0;
			int b1 = aoLongoDeX ? z1 : x1;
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

		/** A distância (em passos, pelo cômodo) de cada célula até a entrada mais perto; -1 sem caminho. */
		int[] distancias() {
			if (this.distancia != null) {
				return this.distancia;
			}
			int[] dist = new int[this.ocupa.length];
			java.util.Arrays.fill(dist, -1);
			int[] fila = new int[this.c.celulas.length];
			int ini = 0;
			int fim = 0;
			for (int i : this.c.celulas) {
				if (this.c.entrada[i]) {
					dist[i] = 0;
					fila[fim++] = i;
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
			this.distancia = dist;
			return dist;
		}

		/** O rumo de (x, z) para a entrada (o vizinho mais perto dela). */
		int paraAEntrada(int x, int z) {
			int[] dist = this.distancias();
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
			int[] dist = this.distancias();
			List<Integer> lista = new ArrayList<>();
			for (int i : this.c.celulas) {
				if (dist[i] == d && this.livre(i % this.w, i / this.w)) {
					lista.add(i);
				}
			}
			return lista;
		}

		/** O BALCÃO a 'd' passos da entrada, virado para ela: o primeiro (o da caixa) e os outros de lado, até 'comprimento'. */
		void balcao(int d, int comprimento, Mobilia primeiro, Mobilia resto) {
			List<Integer> lista = this.aDistancia(d);
			for (int tentativa = 0; tentativa < 5 && !lista.isEmpty(); tentativa++) {
				int i = lista.get(this.r.nextInt(lista.size()));
				int x = i % this.w;
				int z = i / this.w;
				int rumo = this.paraAEntrada(x, z);
				if (!this.por(x, z, primeiro, rumo)) {
					continue;
				}
				int postos = 1;
				for (int lado : new int[] {(rumo + 1) & 3, (rumo + 3) & 3}) {
					int bx = x;
					int bz = z;
					while (postos < comprimento) {
						bx += Comodos.DX[lado];
						bz += Comodos.DZ[lado];
						if (!this.por(bx, bz, resto, rumo)) {
							break;
						}
						postos++;
					}
				}
				return;
			}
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

		/** As CAMAS na parede (a cabeceira encostada, os pés para dentro), com o soro ou o monitor ao lado da cabeceira. */
		void camas(int quantas) {
			List<int[]> lista = this.encostos();
			int postas = 0;
			for (int tentativa = 0; tentativa < quantas * 4 && postas < quantas && !lista.isEmpty(); tentativa++) {
				int[] e = lista.get(this.r.nextInt(lista.size()));
				if (!this.porDuplo(e[0], e[1], Mobilia.CAMA_HOSPITALAR, e[2])) {
					continue;
				}
				postas++;
				int lado = this.r.nextBoolean() ? (e[2] + 1) & 3 : (e[2] + 3) & 3;
				double u = this.r.nextDouble();
				if (u < 0.75) {
					this.por(e[0] + Comodos.DX[lado], e[1] + Comodos.DZ[lado], u < 0.45 ? Mobilia.SUPORTE_DE_SORO : Mobilia.MONITOR_HOSPITALAR, e[2]);
				}
			}
		}

		/** Os BANCOS da praça: na beira do caminho (a calçada colada no chão), virados para o caminho; a lixeira às vezes ao lado. */
		void bancos(int quantos) {
			List<int[]> lista = new ArrayList<>();
			for (int i : this.c.celulas) {
				int x = i % this.w;
				int z = i / this.w;
				if (!this.livre(x, z) || this.c.piso[i] != com.devilsden.ruinas.cidade.Peca.CHAO) {
					continue;
				}
				for (int k = 0; k < 4; k++) {
					int nx = x + Comodos.DX[k];
					int nz = z + Comodos.DZ[k];
					if (this.c.contem(nx, nz) && this.c.piso[nz * this.w + nx] == com.devilsden.ruinas.cidade.Peca.CALCADA) {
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
				if (!cabe || tentativa < 15 && this.c.piso[i] != com.devilsden.ruinas.cidade.Peca.CHAO) {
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
