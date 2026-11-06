package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.ruinas.BlocosDa4R;
import com.devilsden.ruinas.BlocosDoAeroporto;
import com.devilsden.ruinas.bloco.Biruta;
import com.devilsden.ruinas.bloco.LuzDePista;
import com.devilsden.ruinas.povoado.Povoados;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * As obras da FRENTE 4R no desenho dos prédios (a decoração parte 3, a onda 4, 06/11/2026; ⚑ os números são proposta do agente, para o dono
 * julgar nas fotos). Tudo DEPOIS do estrago e de todo o sorteio do prédio (o Arquiteto o chama depois do Obras3R e antes da varanda larga
 * da 3D), com o sal próprio (SAL_DAS_OBRAS_4R, os canais 2500 a 2559): o desenho cru e o sorteio do estrago ficam os de antes, e só as
 * células da 4R mudam (a prova do limite); no prédio que a queda de avião pegou, nada (como a 3R); na RegraDa4R de antes, nada.
 * <ul>
 * <li>a GARAGEM DA CASA (CO 40 ◆): o cômodo de 3 de largo por 4 ou 5 de fundo num lado do corpo da casa de 10 ou mais de largo, a parede de
 * dentro, a porta de aço de enrolar na fachada (fechada, meio aberta, sem a porta; virada depósito; desabada, o teto caído com o entulho),
 * o piso de dentro, a rampa de concreto até a rua e o portão largo no muro; o contrato garagem() para o Carros (o carro) e a decoração
 * (a cara GARAGEM, pela zona do cômodo);</li>
 * <li>a PORTA GIRATÓRIA do banco (LA 21 ◆) e o porta-objetos; a GAIOLA DE BOTIJÕES (LA 15) no posto, na loja e no mercado; a TERESA (EM
 * 22) na delegacia e no presídio; a ESCADA PROLONGÁVEL (EM 27), as MANGUEIRAS e a CORDA (EM 31) na torre de treino; o HELIPONTO COMPLETO
 * (SA 38) no hospital; a TABELA DE BASQUETE (LA 27 ◆) nas quadras; a CABINE DA POLÍCIA (EM 8) na praça e no parque; a PISTA DE SKATE
 * (RU 39) no parque.</li>
 * </ul>
 * Cada peça é uma célula do Volume com a Peca da 4R e a marca da célula (Volume.MARCA_4R) com o código da forma, da parte, do estado e da
 * cor; a Construcao lê os dois (estado()).
 */
public final class Obras4R {
	/** O sal das obras da 4R no desenho (os canais 2500 a 2559). */
	public static final long SAL_DAS_OBRAS_4R = 0x0B3A_4E00_0004_2500L;
	static final long C_GARAGEM = 2500, C_GARAGEM_ESTADO = 2501, C_GARAGEM_LADO = 2502, C_GARAGEM_ENTULHO = 2503;
	/** A marca da garagem (as duas pontas do cômodo de dentro: o valor é o estado). */
	public static final int MARCA_GARAGEM = 41;

	/** A chance da garagem na casa (⚑: o sorteio; o desenho recusa a casa estreita, rasa ou de fachada caída: o medido fica em ~20%). */
	public static final double GARAGEM = 0.36;

	/** Os estados da garagem (a lista: fechada, meio aberta, sem a porta, virada depósito, desabada). */
	public enum EstadoDaGaragem { FECHADA, MEIO_ABERTA, SEM_PORTA, DEPOSITO, DESABADA }

	private Obras4R() {
	}

	public static double dado(long semente, long k, long canal) {
		long h = Povoados.mistura(semente ^ SAL_DAS_OBRAS_4R ^ Povoados.mistura(k * 0x9E3779B97F4A7C15L ^ canal * 0xC2B2AE3D27D4EB4FL));
		return (h >>> 11) * 0x1.0p-53;
	}

	static long posicao(int x, int y, int z) {
		return ((long) x * 73856093L) ^ ((long) y * 19349663L) ^ ((long) z * 83492791L);
	}

	/** O código da marca: a (a forma ou a parte), b (o estado), c (a cor, o material, quantas), d (as chaves). */
	static int codigo(int a, int b, int c, int d) {
		return (a & 0xFF) | (b & 0xFF) << 8 | (c & 0xFF) << 16 | (d & 0x7F) << 24;
	}

	static int a(int k) {
		return k & 0xFF;
	}

	static int b(int k) {
		return k >>> 8 & 0xFF;
	}

	static int c(int k) {
		return k >>> 16 & 0xFF;
	}

	static int d(int k) {
		return k >>> 24 & 0x7F;
	}

	/** O Volume girado lido e escrito no quadro do desenho de frente para o norte (o rumo do desenho gira junto). */
	record Quadro(Volume v, Predio p, int w0, int d0) {
		static Quadro de(Volume v, Predio p) {
			int[] wd = Obras3R.medidas(p);
			return new Quadro(v, p, wd[0], wd[1]);
		}

		Peca em(int x, int y, int z) {
			if (x < 0 || z < 0 || x >= this.w0 || z >= this.d0) {
				return Peca.NADA;
			}
			int[] c = Obras3R.girar(this.p, this.w0, this.d0, x, z);
			return this.v.em(c[0], y, c[1]);
		}

		boolean dentro(int x, int y, int z) {
			return x >= 0 && z >= 0 && x < this.w0 && z < this.d0 && y >= 0 && y < this.v.altura;
		}

		void por(int x, int y, int z, Peca peca) {
			this.por(x, y, z, peca, 0);
		}

		/** A peça com o rumo do desenho (0 norte, a rua; 1 leste, 2 sul, 3 oeste). */
		void por(int x, int y, int z, Peca peca, int rumo) {
			if (!this.dentro(x, y, z)) {
				return;
			}
			int[] c = Obras3R.girar(this.p, this.w0, this.d0, x, z);
			this.v.por(c[0], y, c[1], peca, rumo + Obras3R.voltas(this.p));
		}

		/** A peça da 4R com o código dela (a marca na célula). */
		void por4R(int x, int y, int z, Peca peca, int rumo, int codigo) {
			if (!this.dentro(x, y, z)) {
				return;
			}
			int[] c = Obras3R.girar(this.p, this.w0, this.d0, x, z);
			this.v.por(c[0], y, c[1], peca, rumo + Obras3R.voltas(this.p));
			this.v.marcar(c[0], y, c[1], 0, Volume.MARCA_4R, codigo);
		}

		void marcar(int x, int y, int z, int tipo, int valor) {
			int[] c = Obras3R.girar(this.p, this.w0, this.d0, x, z);
			this.v.marcar(c[0], y, c[1], Obras3R.voltas(this.p), tipo, valor);
		}
	}

	private static boolean vazia(Peca e) {
		return e == Peca.AR || e == Peca.NADA;
	}

	// ============================================================================================ o fim do projetar
	/**
	 * Depois do estrago e das obras da 3R (o Arquiteto o chama antes da varanda larga da 3D: a rampa de concreto da garagem não recebe a
	 * varanda), no Volume já girado. Na regra de antes, o Volume de antes.
	 */
	static Volume depoisDoEstrago(Volume v, Predio p) {
		if (!RegraDa4R.ativa()) {
			return v;
		}
		switch (p.tipo()) {
			case CASA -> garagemNoFim(v, p);
			default -> {
			}
		}
		return v;
	}

	// ============================================================================================ a garagem da casa
	/** A casa sorteou a garagem (fora da 4R, nunca)? O desenho ainda recusa (a casa estreita, rasa, a fachada caída, a escada no caminho). */
	public static boolean garagemSorteada(Predio p) {
		return RegraDa4R.ativa() && p.tipo() == Predio.Tipo.CASA && dado(p.semente(), 0, C_GARAGEM) < GARAGEM;
	}

	/** O estado da garagem da casa: fechada 30%, meio aberta 20%, sem a porta 15%, virada depósito 20%, desabada 15% (⚑). */
	public static EstadoDaGaragem estadoDaGaragem(long semente) {
		double u = dado(semente, 1, C_GARAGEM_ESTADO);
		return u < 0.30 ? EstadoDaGaragem.FECHADA : u < 0.50 ? EstadoDaGaragem.MEIO_ABERTA : u < 0.65 ? EstadoDaGaragem.SEM_PORTA
				: u < 0.85 ? EstadoDaGaragem.DEPOSITO : EstadoDaGaragem.DESABADA;
	}

	/** O contorno do corpo da casa no quadro do norte: {bx0, bz0, bx1, bz1}, ou null (a fachada não está de pé). */
	static int[] corpoDaCasa(Quadro q) {
		int cx = q.w0() / 2;
		int bz0 = -1;
		for (int z = 1; z <= Math.min(4, q.d0() - 2) && bz0 < 0; z++) {
			if (q.em(cx, 0, z) == Peca.BASE) {
				bz0 = z;
			}
		}
		if (bz0 < 1) {
			return null;
		}
		int bx0 = cx;
		while (bx0 - 1 >= 0 && q.em(bx0 - 1, 0, bz0) == Peca.BASE) {
			bx0--;
		}
		int bx1 = cx;
		while (bx1 + 1 < q.w0() && q.em(bx1 + 1, 0, bz0) == Peca.BASE) {
			bx1++;
		}
		int bz1 = bz0;
		while (bz1 + 1 < q.d0() && q.em(bx0, 0, bz1 + 1) == Peca.BASE) {
			bz1++;
		}
		return new int[] {bx0, bz0, bx1, bz1};
	}

	/** O que não pode estar no caminho da garagem (a escada, a chaminé, o guardado com o loot). */
	private static boolean impede(Peca e) {
		return e.escada() || e == Peca.CHAMINE || e == Peca.BAU || e == Peca.BARRIL || e == Peca.BARRIL_DEITADO;
	}

	/**
	 * A GARAGEM no fim do desenho da casa: num lado do corpo (o lado sorteado, depois o outro), o cômodo de 3 de largo e 4 ou 5 de fundo, a
	 * parede de dentro (e a do fundo, quando o corpo é mais fundo), a porta de aço na fachada no lugar das janelas, o piso de concreto da
	 * rampa até a rua e o portão largo no muro; o estado pelo sorteio dele. A casa de corpo estreito, rasa, de fachada caída ou com a escada,
	 * a chaminé ou um guardado no caminho fica sem (a recusa).
	 */
	static void garagemNoFim(Volume v, Predio p) {
		if (!garagemSorteada(p)) {
			return;
		}
		Quadro q = Quadro.de(v, p);
		int[] corpo = corpoDaCasa(q);
		if (corpo == null) {
			return;
		}
		int bx0 = corpo[0];
		int bz0 = corpo[1];
		int bx1 = corpo[2];
		int bz1 = corpo[3];
		if (bx1 - bx0 + 1 < 10) {
			return;
		}
		int fundo = Math.min(5, bz1 - bz0 - 2);
		if (fundo < 4) {
			return;
		}
		boolean direitaPrimeiro = dado(p.semente(), 2, C_GARAGEM_LADO) < 0.5;
		for (int tentativa = 0; tentativa < 2; tentativa++) {
			boolean direita = direitaPrimeiro == (tentativa == 0);
			int ix0 = direita ? bx1 - 3 : bx0 + 1;
			int ix1 = ix0 + 2;
			int parede = direita ? ix0 - 1 : ix1 + 1;
			if (cabeGaragem(q, ix0, ix1, parede, bz0, bz1, fundo)) {
				fazerGaragem(q, p, ix0, ix1, parede, bz0, bz1, fundo, estadoDaGaragem(p.semente()));
				return;
			}
		}
	}

	private static boolean cabeGaragem(Quadro q, int ix0, int ix1, int parede, int bz0, int bz1, int fundo) {
		// a fachada de pé onde fica a porta (o y 3 sólido em cima dela) e nenhuma porta da casa nas colunas da garagem e da parede
		for (int x = Math.min(ix0, parede); x <= Math.max(ix1, parede); x++) {
			if (!q.em(x, 3, bz0).solida()) {
				return false;
			}
			if (vazia(q.em(x, 1, bz0)) && vazia(q.em(x, 2, bz0))) {
				return false;
			}
		}
		// dentro, a parede de dentro e a do fundo: nada que impeça (a escada, a chaminé, o guardado)
		for (int z = bz0 + 1; z <= bz0 + fundo + 1 && z <= bz1; z++) {
			for (int x = Math.min(ix0, parede); x <= Math.max(ix1, parede); x++) {
				for (int y = 1; y <= 3; y++) {
					if (impede(q.em(x, y, z))) {
						return false;
					}
				}
				if (q.em(x, 0, z) != Peca.PISO && q.em(x, 0, z) != Peca.BASE) {
					return false;
				}
			}
		}
		// o teto de pé em cima do cômodo (a laje do andar de cima ou o telhado): a garagem é um cômodo coberto
		for (int z = bz0 + 1; z <= bz0 + fundo; z++) {
			for (int x = ix0; x <= ix1; x++) {
				boolean teto = false;
				for (int y = 4; y <= Math.min(q.v().altura - 1, 9) && !teto; y++) {
					teto = q.em(x, y, z).solida();
				}
				if (!teto) {
					return false;
				}
			}
		}
		// a rampa até a rua: o quintal da frente de chão (sem a varanda pequena de hoje no caminho)
		for (int z = 0; z < bz0; z++) {
			for (int x = ix0; x <= ix1; x++) {
				Peca chao = q.em(x, 0, z);
				if (chao != Peca.CHAO && chao != Peca.CALCADA && chao != Peca.CONCRETO) {
					return false;
				}
				if (q.em(x, 1, z) == Peca.PILAR || q.em(x, 3, z) == Peca.TELHA_LAJE) {
					return false;
				}
			}
		}
		return true;
	}

	private static void fazerGaragem(Quadro q, Predio p, int ix0, int ix1, int parede, int bz0, int bz1, int fundo, EstadoDaGaragem estado) {
		int zFundo = bz0 + fundo + 1;
		// dentro: as paredes de dentro e as janelas que caíam no cômodo viram ar (os outros cômodos ficam)
		for (int z = bz0 + 1; z <= bz0 + fundo; z++) {
			for (int x = ix0; x <= ix1; x++) {
				for (int y = 1; y <= 3; y++) {
					Peca e = q.em(x, y, z);
					if (e == Peca.PAREDE || e == Peca.PAREDE_GASTA || e == Peca.BASE) {
						q.por(x, y, z, Peca.AR);
					}
				}
			}
		}
		// a parede de dentro, do lado da casa, e a do fundo (quando o corpo vai mais fundo que a garagem)
		for (int z = bz0 + 1; z <= Math.min(zFundo, bz1); z++) {
			for (int y = 1; y <= 3; y++) {
				q.por(parede, y, z, Peca.PAREDE);
			}
		}
		if (zFundo < bz1) {
			for (int x = ix0; x <= ix1; x++) {
				for (int y = 1; y <= 3; y++) {
					q.por(x, y, zFundo, Peca.PAREDE);
				}
			}
		}
		// a porta de aço na fachada (as janelas daquele trecho somem); o y 3 fica de parede
		for (int x = ix0; x <= ix1; x++) {
			Peca baixo = switch (estado) {
				case MEIO_ABERTA, SEM_PORTA -> Peca.AR;
				default -> Peca.PORTAO;
			};
			Peca cima = estado == EstadoDaGaragem.SEM_PORTA ? Peca.AR : Peca.PORTAO;
			q.por(x, 1, bz0, baixo, baixo == Peca.PORTAO ? 1 : 0);
			q.por(x, 2, bz0, cima, cima == Peca.PORTAO ? 1 : 0);
			if (!q.em(x, 3, bz0).solida() || Arquiteto.vidro(q.em(x, 3, bz0))) {
				q.por(x, 3, bz0, Peca.PAREDE);
			}
		}
		// a rampa de concreto da porta até a rua, e o portão largo no muro (onde o muro passa)
		for (int z = 0; z < bz0; z++) {
			for (int x = ix0; x <= ix1; x++) {
				q.por(x, 0, z, Peca.CONCRETO);
				boolean muro = z == 0 && (q.em(x, 1, z) == Peca.BASE || Arquiteto.vidro(q.em(x, 2, z)) || q.em(x, 2, z) == Peca.GRADE_X
						|| q.em(x, 2, z) == Peca.GRADE_Z);
				for (int y = 1; y <= 3; y++) {
					if (muro && y <= 2) {
						q.por(x, y, z, estado == EstadoDaGaragem.SEM_PORTA || estado == EstadoDaGaragem.DESABADA ? Peca.AR : Peca.PORTAO, 1);
					} else if (!q.em(x, y, z).escada()) {
						q.por(x, y, z, Peca.AR);
					}
				}
			}
		}
		// desabada: o teto em cima do cômodo cai (a laje ou o telhado logo acima) e vira o entulho no piso
		if (estado == EstadoDaGaragem.DESABADA) {
			for (int z = bz0 + 1; z <= bz0 + fundo; z++) {
				for (int x = ix0; x <= ix1; x++) {
					for (int y = 4; y <= Math.min(q.v().altura - 1, 9); y++) {
						Peca e = q.em(x, y, z);
						if (e == Peca.LAJE || e == Peca.LAJE_VIGA_X || e == Peca.LAJE_VIGA_Z || e == Peca.TELHADO || e == Peca.TELHA || e == Peca.TELHA_N
								|| e == Peca.TELHA_L || e == Peca.TELHA_S || e == Peca.TELHA_O || e == Peca.TELHA_LAJE) {
							q.por(x, y, z, Peca.AR);
						}
					}
					double u = dado(p.semente(), posicao(x, 1, z), C_GARAGEM_ENTULHO);
					q.por(x, 1, z, u < 0.45 ? Peca.ENTULHO : u < 0.8 ? Peca.ENTULHO_LAJE : Peca.AR);
				}
			}
		}
		// a marca: as duas pontas do cômodo de dentro, com o estado (o contrato garagem())
		q.marcar(ix0, 1, bz0 + 1, MARCA_GARAGEM, estado.ordinal());
		q.marcar(ix1, 1, bz0 + fundo, MARCA_GARAGEM, estado.ordinal());
		// os cartazes colados da 3R nas colunas da porta aberta (a célula de ar da frente da fachada) caem junto com a parede
		if (estado == EstadoDaGaragem.MEIO_ABERTA || estado == EstadoDaGaragem.SEM_PORTA) {
			java.util.Set<Long> porta = new java.util.HashSet<>();
			for (int x = ix0; x <= ix1; x++) {
				int[] c = Obras3R.girar(p, q.w0(), q.d0(), x, bz0 - 1);
				porta.add(((long) c[0] << 32) ^ c[1]);
			}
			q.v().colados().removeIf(m -> m.y() <= 2 && porta.contains(((long) m.x() << 32) ^ m.z()));
		}
	}

	/**
	 * A GARAGEM de uma casa (o CONTRATO para o Carros, a 4C: o carro de frente para a porta em 35% delas, menos a depósito; e para a
	 * decoração, a 4D: os móveis da cara GARAGEM): o cômodo de dentro no mundo [x0, x1] × [z0, z1], o y do chão (o primeiro bloco de ar,
	 * em cima do piso), o rumo da porta (para fora: 0 norte, 1 leste, 2 sul, 3 oeste) e o estado. Null: a casa sem garagem (ou fora da 4R).
	 */
	public record Garagem(int x0, int z0, int x1, int z1, int y, int rumoDaPorta, EstadoDaGaragem estado) {
		/** O carro cabe (a porta deixa sair e o teto não caiu em cima)? O depósito é cheio de tralha, sem carro. */
		public boolean comCarroPossivel() {
			return this.estado != EstadoDaGaragem.DEPOSITO;
		}
	}

	/** A garagem da casa p no Volume dela (o pronto, o do Rodovias.volume), ou null. */
	public static Garagem garagem(Predio p, Volume v) {
		if (p.tipo() != Predio.Tipo.CASA) {
			return null;
		}
		int x0 = Integer.MAX_VALUE;
		int z0 = Integer.MAX_VALUE;
		int x1 = Integer.MIN_VALUE;
		int z1 = Integer.MIN_VALUE;
		int estado = -1;
		int rumo = 0;
		for (Volume.Marca m : v.marcas()) {
			if (m.tipo() != MARCA_GARAGEM) {
				continue;
			}
			x0 = Math.min(x0, m.x());
			z0 = Math.min(z0, m.z());
			x1 = Math.max(x1, m.x());
			z1 = Math.max(z1, m.z());
			estado = m.valor();
			rumo = m.rumo();
		}
		if (estado < 0) {
			return null;
		}
		return new Garagem(p.x0() + x0, p.z0() + z0, p.x0() + x1, p.z0() + z1, p.piso() + 1, rumo, EstadoDaGaragem.values()[estado]);
	}

	/** O retângulo da garagem no Volume (o local do lote: {x0, z0, x1, z1}), ou null: a decoração marca o cômodo de dentro como GARAGEM. */
	public static int[] garagemNoVolume(Predio p, Volume v) {
		Garagem g = garagem(p, v);
		return g == null ? null : new int[] {g.x0() - p.x0(), g.z0() - p.z0(), g.x1() - p.x0(), g.z1() - p.z0()};
	}

	// ============================================================================================ a Construcao
	/** É peça da 4R (a Construcao pede o bloco aqui)? */
	static boolean minha(Peca peca) {
		return peca.ordinal() >= Peca.TERESA.ordinal();
	}

	private static Direction direcao(int rumo) {
		return switch (rumo & 3) {
			case 1 -> Direction.EAST;
			case 2 -> Direction.SOUTH;
			case 3 -> Direction.WEST;
			default -> Direction.NORTH;
		};
	}

	private static BlockState virado(Block bloco, int rumo) {
		return bloco.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direcao(rumo));
	}

	/** O bloco do jogo da peça da 4R na célula (lx, ly, lz) do desenho, pelo código da marca dela. */
	static BlockState estado(Volume v, int lx, int ly, int lz, Peca peca, int rumo) {
		Volume.Marca m = v.marcaEm(lx, ly, lz, Volume.MARCA_4R);
		int k = m == null ? 0 : m.valor();
		return switch (peca) {
			case TERESA -> virado(BlocosDa4R.TERESA, rumo).setValue(BlocosDa4R.FORMA_6, Math.min(5, a(k))).setValue(BlocosDa4R.COR_3, Math.min(2, c(k)));
			case ESCADA_PROLONGAVEL -> virado(BlocosDa4R.ESCADA_PROLONGAVEL, rumo).setValue(BlocosDa4R.FORMA_4, Math.min(3, a(k)))
					.setValue(BlocosDa4R.MATERIAL_2, Math.min(1, c(k))).setValue(BlocosDa4R.QUEBRADA, (d(k) & 1) != 0)
					.setValue(BlocosDa4R.DUAS, (d(k) & 2) != 0);
			case MANGUEIRA_DA_TORRE -> virado(BlocosDa4R.MANGUEIRA_DA_TORRE, rumo).setValue(BlocosDa4R.FORMA_4, Math.min(3, a(k)))
					.setValue(BlocosDa4R.QUANTAS_3, Math.max(1, Math.min(3, c(k))));
			case CORDA_DE_RAPEL -> virado(BlocosDa4R.CORDA_DE_RAPEL, rumo).setValue(BlocosDa4R.FORMA_5, Math.min(4, a(k)))
					.setValue(BlocosDa4R.COR_3, Math.min(2, c(k))).setValue(BlocosDa4R.DUAS, (d(k) & 1) != 0);
			case PORTA_GIRATORIA -> virado(BlocosDa4R.PORTA_GIRATORIA, rumo).setValue(BlocosDa4R.PARTE_12, Math.min(11, a(k)))
					.setValue(BlocosDa4R.ESTADO_6, Math.min(5, b(k)));
			case PORTA_OBJETOS -> virado(BlocosDa4R.PORTA_OBJETOS, rumo).setValue(BlocosDa4R.ESTADO_2, Math.min(1, b(k)));
			case GAIOLA_DE_BOTIJOES -> virado(BlocosDa4R.GAIOLA_DE_BOTIJOES, rumo).setValue(BlocosDa4R.PARTE_2, Math.min(1, a(k)))
					.setValue(BlocosDa4R.ESTADO_6, Math.min(5, b(k))).setValue(BlocosDa4R.COR_3, Math.min(2, c(k)));
			case TABELA_DE_BASQUETE -> virado(BlocosDa4R.TABELA_DE_BASQUETE, rumo).setValue(BlocosDa4R.PARTE_4, Math.min(3, a(k)))
					.setValue(BlocosDa4R.ESTADO_6, Math.min(5, b(k))).setValue(BlocosDa4R.MATERIAL_3, Math.min(2, c(k)));
			case PAREDE_DA_CABINE -> virado(BlocosDa4R.PAREDE_DA_CABINE, rumo).setValue(BlocosDa4R.FORMA_10, Math.min(9, a(k)))
					.setValue(BlocosDa4R.COR_4, Math.min(3, c(k)));
			case GIROFLEX -> virado(BlocosDa4R.GIROFLEX, rumo).setValue(BlocosDa4R.FORMA_4, Math.min(3, a(k)));
			case RAMPA_DE_SKATE -> virado(BlocosDa4R.RAMPA_DE_SKATE, rumo).setValue(BlocosDa4R.FORMA_9, Math.min(8, a(k)))
					.setValue(BlocosDa4R.FERRUGEM, (d(k) & 1) != 0);
			case LETREIRO_DO_POSTO -> virado(BlocosDa4R.LETREIRO_DO_POSTO, rumo).setValue(BlocosDa4R.PARTE_2, Math.min(1, a(k)))
					.setValue(BlocosDa4R.ESTADO_2, Math.min(1, b(k)));
			case BIRUTA_DO_HELIPONTO -> virado(BlocosDoAeroporto.BIRUTA, rumo).setValue(Biruta.ESTADO, Biruta.Estado.values()[Math.min(2, a(k))]);
			case LUZ_DO_HELIPONTO -> BlocosDoAeroporto.LUZ_DE_PISTA.defaultBlockState().setValue(LuzDePista.ESTADO,
					LuzDePista.Estado.values()[Math.min(1, a(k))]);
			default -> net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
		};
	}

	/** Quantas células da 4R o Volume tem (as provas). */
	public static int pecas(Volume v) {
		int n = 0;
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (minha(v.em(x, y, z))) {
						n++;
					}
				}
			}
		}
		return n;
	}

	/** As células da 4R do Volume, uma lista {x, y, z, ordinal da peça} (as provas e as buscas do dev). */
	public static List<int[]> celulas(Volume v, Peca peca) {
		List<int[]> l = new ArrayList<>();
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (v.em(x, y, z) == peca) {
						l.add(new int[] {x, y, z});
					}
				}
			}
		}
		return l;
	}
}
