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
	static final long C_GARAGEM = 2500, C_GARAGEM_ESTADO = 2501, C_GARAGEM_LADO = 2502, C_GARAGEM_ENTULHO = 2503, C_GIRATORIA = 2504,
			C_GIRATORIA_ESTADO = 2505, C_OBJETOS = 2506, C_GAIOLA = 2507, C_GAIOLA_ESTADO = 2508, C_GAIOLA_LUGAR = 2509, C_TERESA = 2510,
			C_TERESA_JEITO = 2511, C_MANGUEIRA = 2513, C_CORDA = 2514, C_ESCADA = 2515, C_BIRUTA = 2517, C_LUZES = 2518, C_TELA = 2519,
			C_TABELA = 2520, C_TABELA_ESTADO = 2521, C_CABINE = 2522, C_CABINE_JEITO = 2523, C_SKATE = 2524, C_SKATE_JEITO = 2525, C_POSICAO = 2526,
			C_COR = 2527;
	/** A marca da garagem (as duas pontas do cômodo de dentro: o valor é o estado). */
	public static final int MARCA_GARAGEM = 41;
	/** As marcas dos contratos: o heliponto (o meio; o valor, o meio lado livre), a cabine (o cômodo de dentro), a pista de skate (as pontas). */
	public static final int MARCA_HELIPONTO = 42, MARCA_CABINE = 43, MARCA_SKATE = 44;

	/** As chances (⚑): a porta giratória no banco, a gaiola no posto e no mercado, a teresa na delegacia e no presídio. */
	public static final double GIRATORIA = 0.60, GAIOLA_NO_POSTO = 0.45, GAIOLA_NO_MERCADO = 0.10, TERESA_NA_DELEGACIA = 0.05,
			TERESA_NO_PRESIDIO = 0.25;
	/** A torre de treino: as mangueiras, a corda, a escada encostada (⚑: a ficha pede 70% com uma das duas). */
	public static final double MANGUEIRAS = 0.50, CORDA = 0.35, ESCADA_NA_TORRE = 0.30;
	/** O heliponto: a biruta, as luzes de borda, a tela (⚑ a ficha: 70%, 60%, 30%). */
	public static final double BIRUTA = 0.70, LUZES = 0.60, TELA = 0.30;
	/** A tabela por ponta de quadra (a escola; o presídio); a cabine na praça e no parque; a pista de skate no parque (⚑). */
	public static final double TABELA_NA_ESCOLA = 0.45, TABELA_NO_PRESIDIO = 0.50, CABINE_NA_PRACA = 0.20, CABINE_NO_PARQUE = 0.35, SKATE = 0.30;

	/** A chance da garagem na casa (⚑: o sorteio; o desenho recusa a casa estreita, rasa ou de fachada caída: o medido fica em ~20%). */
	public static final double GARAGEM = 0.62;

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
			// o cartaz colado da 3R na célula (a face da parede atrás da peça) fica escondido atrás dela: sai
			this.v.colados().removeIf(m -> m.x() == c[0] && m.y() == y && m.z() == c[1]);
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
			case BANCO -> portaGiratoria(v, p);
			case POSTO -> gaiola(v, p, GAIOLA_NO_POSTO);
			case MERCADO -> gaiola(v, p, GAIOLA_NO_MERCADO);
			case DELEGACIA -> teresaNaDelegacia(v, p);
			case PRESIDIO -> {
				teresaNoPresidio(v, p);
				tabelas(v, p, TABELA_NO_PRESIDIO, true);
			}
			case BOMBEIROS -> torreDeTreino(v, p);
			case HOSPITAL -> heliponto(v, p);
			case ESCOLA -> tabelas(v, p, TABELA_NA_ESCOLA, false);
			case PRACA -> {
				cabineNaPraca(v, p);
				fradesNaPraca(v, p);
				pipaNaArvore(v, p);
			}
			case PARQUE -> parque(v, p);
			default -> {
			}
		}
		// o cartaz colado da 3R numa célula que a 4R ocupou (a rampa, o portão do muro, a parede da cabine, o entulho da garagem desabada) sai: o
		// cartaz fica na face da parede, sempre no ar
		v.colados().removeIf(m -> v.dentro(m.x(), m.y(), m.z()) && v.em(m.x(), m.y(), m.z()).solida());
		return v;
	}

	// ============================================================================================ os ajudantes
	static final int[] DX = {0, 1, 0, -1};
	static final int[] DZ = {-1, 0, 1, 0};

	static boolean parede(Peca e) {
		return e == Peca.PAREDE || e == Peca.PAREDE_GASTA || e == Peca.BASE || e == Peca.PILAR || e == Peca.PEDRA_LISA || e == Peca.CONCRETO
				|| e.name().startsWith("PAINEL_");
	}

	static boolean chaoFirme(Peca e) {
		return e == Peca.CONCRETO || e == Peca.CALCADA || e == Peca.ASFALTO || e == Peca.CHAO || e == Peca.PISO || e == Peca.QUADRA || e == Peca.QUADRA_FAIXA;
	}

	/** A peça da 4R na célula do Volume (o quadro do lote), com o rumo do bloco e o código. */
	static void por4R(Volume v, int x, int y, int z, Peca peca, int rumo, int codigo) {
		if (!v.dentro(x, y, z)) {
			return;
		}
		v.por(x, y, z, peca, rumo & 3);
		v.marcar(x, y, z, 0, Volume.MARCA_4R, codigo);
	}

	private static boolean colunaLivre(Volume v, int x, int z, int y0, int y1) {
		if (!v.dentro(x, 0, z) || !v.em(x, 0, z).solida()) {
			return false;
		}
		for (int y = y0; y <= y1; y++) {
			if (v.em(x, y, z).solida()) {
				return false;
			}
		}
		return true;
	}

	/** Tira a árvore morta da coluna (x, z) do quadro e os galhos dela nas vizinhas (o galho sem nada embaixo; nada fica voando). */
	private static void tirarArvore(Quadro q, int x, int z) {
		if (q.em(x, 1, z) != Peca.TRONCO) {
			return;
		}
		for (int y = 1; y < q.v().altura; y++) {
			if (q.em(x, y, z) == Peca.TRONCO) {
				q.por(x, y, z, Peca.AR);
			}
		}
		for (int d = 0; d < 4; d++) {
			for (int y = 2; y < q.v().altura; y++) {
				if (q.em(x + DX[d], y, z + DZ[d]) == Peca.TRONCO && !q.em(x + DX[d], y - 1, z + DZ[d]).solida()) {
					q.por(x + DX[d], y, z + DZ[d], Peca.AR);
				}
			}
		}
	}

	// ============================================================================================ a porta giratória do banco
	/** O estado da porta giratória (⚑ inteira e travada 30%, o vidro trincado 20%, estilhaçado 15%, só o cilindro 12%, caída 10%, arrombada 13%). */
	public static int estadoDaGiratoria(long semente) {
		double u = dado(semente, 1, C_GIRATORIA_ESTADO);
		return u < 0.30 ? 0 : u < 0.50 ? 1 : u < 0.65 ? 2 : u < 0.77 ? 3 : u < 0.87 ? 4 : 5;
	}

	/**
	 * A PORTA GIRATÓRIA (LA 21 ◆) no lugar da porta de vidro do banco (60%): o tambor de 2 × 2 e 3 de alto, metade na fachada e metade dentro do
	 * salão (a cobertura no lugar da bandeira de vidro); o porta-objetos na parede de dentro, do lado (70%). A porta de hoje se acha pelas duas
	 * pilastras (o PILAR) dos lados dela; sem ela (o estrago), nada.
	 */
	static void portaGiratoria(Volume v, Predio p) {
		if (dado(p.semente(), 0, C_GIRATORIA) >= GIRATORIA) {
			return;
		}
		Quadro q = Quadro.de(v, p);
		int bz0 = 1;
		int porta = -1;
		for (int x = 1; x + 2 < q.w0() && porta < 0; x++) {
			if (q.em(x - 1, 1, bz0) == Peca.PILAR && q.em(x + 2, 1, bz0) == Peca.PILAR && !q.em(x, 1, bz0).solida()
					&& (!q.em(x + 1, 1, bz0).solida() || Arquiteto.vidro(q.em(x + 1, 1, bz0)))) {
				porta = x;
			}
		}
		if (porta < 0) {
			return;
		}
		for (int px = 0; px < 2; px++) {
			for (int y = 1; y <= 3; y++) {
				Peca dentro = q.em(porta + px, y, bz0 + 1);
				if (dentro.solida() && dentro != Peca.ENTULHO && dentro != Peca.ENTULHO_LAJE) {
					return;
				}
			}
		}
		int estado = estadoDaGiratoria(p.semente());
		for (int py = 0; py < 3; py++) {
			for (int pz = 0; pz < 2; pz++) {
				for (int px = 0; px < 2; px++) {
					q.por4R(porta + px, py + 1, bz0 + pz, Peca.PORTA_GIRATORIA, 0, codigo(py * 4 + pz * 2 + px, estado, 0, 0));
				}
			}
		}
		// o porta-objetos: na parede de dentro, do lado da porta (a fachada fica ao norte dele: a parede do modelo no sul, o rumo para o sul)
		if (dado(p.semente(), 2, C_OBJETOS) < 0.70 && !q.em(porta - 1, 1, bz0 + 1).solida() && q.em(porta - 1, 1, bz0).solida()) {
			q.por4R(porta - 1, 1, bz0 + 1, Peca.PORTA_OBJETOS, 2, codigo(0, dado(p.semente(), 3, C_OBJETOS) < 0.5 ? 1 : 0, 0, 0));
		}
	}

	// ============================================================================================ a gaiola de botijões
	/** O estado da gaiola (⚑ cheia 25%, pela metade 25%, vazia sem a porta 20%, aberta com os tombados 12%, tombada 8%, amassada 10%). */
	public static int estadoDaGaiola(long semente) {
		double u = dado(semente, 1, C_GAIOLA_ESTADO);
		return u < 0.25 ? 0 : u < 0.50 ? 1 : u < 0.70 ? 2 : u < 0.82 ? 3 : u < 0.90 ? 4 : 5;
	}

	/**
	 * A GAIOLA DE BOTIJÕES (LA 15) encostada numa parede de fora (a loja do posto, o mercado), no chão firme do pátio: os dois blocos ao longo da
	 * parede, o de cima livre, a frente livre (a porta), longe das bombas e dos portões. Uma por prédio; o lugar pelo sorteio dela.
	 */
	static void gaiola(Volume v, Predio p, double chance) {
		if (dado(p.semente(), 0, C_GAIOLA) >= chance) {
			return;
		}
		List<int[]> lugares = new ArrayList<>();
		for (int z = 1; z < v.profundidade - 1; z++) {
			for (int x = 1; x < v.largura - 1; x++) {
				for (int d = 0; d < 4; d++) {
					int f = (d + 2) & 3;
					int ox = DX[(f + 1) & 3];
					int oz = DZ[(f + 1) & 3];
					boolean serve = true;
					for (int k = 0; k < 2 && serve; k++) {
						int cx = x + ox * k;
						int cz = z + oz * k;
						serve = !v.em(cx, 1, cz).solida() && !v.em(cx, 2, cz).solida() && chaoFirme(v.em(cx, 0, cz))
								&& v.em(cx, 0, cz) != Peca.PISO && aCeuAberto(v, cx, cz) && parede(v.em(cx + DX[d], 1, cz + DZ[d]))
								&& parede(v.em(cx + DX[d], 2, cz + DZ[d])) && v.dentro(cx + DX[f], 1, cz + DZ[f]) && !v.em(cx + DX[f], 1, cz + DZ[f]).solida();
					}
					if (serve && longeDasBombas(v, x, z, 3)) {
						lugares.add(new int[] {x, z, f});
					}
				}
			}
		}
		if (lugares.isEmpty()) {
			return;
		}
		int[] l = lugares.get((int) (dado(p.semente(), 2, C_GAIOLA_LUGAR) * lugares.size()));
		int f = l[2];
		int estado = estadoDaGaiola(p.semente());
		double u = dado(p.semente(), 3, C_COR);
		int cor = u < 0.5 ? 0 : u < 0.75 ? 1 : 2;
		for (int k = 0; k < 2; k++) {
			por4R(v, l[0] + DX[(f + 1) & 3] * k, 1, l[1] + DZ[(f + 1) & 3] * k, Peca.GAIOLA_DE_BOTIJOES, f, codigo(k, estado, cor, 0));
		}
	}

	/** Nada sólido em cima da célula, do y 3 até o alto do Volume (fora do prédio e da cobertura das bombas). */
	static boolean aCeuAberto(Volume v, int x, int z) {
		for (int y = 3; y < v.altura; y++) {
			if (v.em(x, y, z).solida()) {
				return false;
			}
		}
		return true;
	}

	private static boolean longeDasBombas(Volume v, int x, int z, int r) {
		for (int dz = -r; dz <= r; dz++) {
			for (int dx = -r; dx <= r; dx++) {
				Peca e = v.em(x + dx, 1, z + dz);
				if (e == Peca.BOMBA_BAIXO || Math.abs(dx) + Math.abs(dz) <= 1 && (e == Peca.PORTAO || e == Peca.PORTAO_AMASSADO)) {
					return false;
				}
			}
		}
		return true;
	}

	// ============================================================================================ a teresa
	/** O jeito da teresa: até o chão 40%, curta (não chegou) 20%, partida (o resto no pé) 20%, duas lado a lado 20%. */
	public static int jeitoDaTeresa(long semente) {
		double u = dado(semente, 1, C_TERESA_JEITO);
		return u < 0.40 ? 0 : u < 0.60 ? 1 : u < 0.80 ? 2 : 3;
	}

	/**
	 * A teresa numa coluna de ar colada numa parede (a parede no rumo 'parede' da coluna): do y 'alto' até o chão, pelo jeito (0 até o chão, 1
	 * curta, 2 partida com o monte no pé); a cor de cada pedaço alterna (o lençol, o cobertor, o colchão).
	 */
	static void teresaNaColuna(Volume v, Predio p, int x, int z, int alto, int parede, int jeito, int coluna) {
		int f = (parede + 2) & 3;
		int fim = jeito == 1 ? 3 : jeito == 2 ? Math.max(2, alto - 2) : 1;
		for (int y = alto; y >= fim; y--) {
			int cor = (int) (((y + coluna) & 0xFF) + (p.semente() & 0xFF)) % 3;
			int forma = y == alto ? BlocosDa4R.TERESA_ALTO : y == fim && jeito == 1 ? BlocosDa4R.TERESA_PONTA
					: y == fim && jeito == 2 ? BlocosDa4R.TERESA_PARTIDA : BlocosDa4R.TERESA_MEIO;
			por4R(v, x, y, z, Peca.TERESA, f, codigo(forma, 0, cor, 0));
		}
		if (jeito == 2 && !v.em(x, 1, z).solida()) {
			por4R(v, x, 1, z, Peca.TERESA, f, codigo(BlocosDa4R.TERESA_MONTE, 0, 0, 0));
		}
	}

	/**
	 * A TERESA na DELEGACIA (5%, raríssima): da janela de cima da parede do fundo (a delegacia de 2 andares) até o pátio; sem ela, do alto do
	 * muro do fundo (amarrada no alambrado) pelo lado de dentro.
	 */
	static void teresaNaDelegacia(Volume v, Predio p) {
		if (dado(p.semente(), 0, C_TERESA) >= TERESA_NA_DELEGACIA) {
			return;
		}
		Quadro q = Quadro.de(v, p);
		int jeito = jeitoDaTeresa(p.semente());
		List<int[]> lugares = new ArrayList<>();
		// a janela de cima de uma parede do fundo (o y 6 ou 7; a coluna de fora, ao sul, livre até o chão)
		for (int z = 3; z < q.d0() - 2; z++) {
			for (int x = 1; x < q.w0() - 1; x++) {
				for (int y = 7; y >= 6; y--) {
					Peca e = q.em(x, y, z);
					boolean janela = (Arquiteto.vidro(e) || e == Peca.AR) && parede(q.em(x - 1, y, z)) && parede(q.em(x + 1, y, z))
							&& parede(q.em(x, y - 2, z));
					if (!janela || q.em(x, y, z + 1).solida() || !q.em(x, 0, z + 1).solida()) {
						continue;
					}
					boolean livre = true;
					for (int yy = 1; yy <= y; yy++) {
						livre &= !q.em(x, yy, z + 1).solida();
					}
					if (livre) {
						lugares.add(new int[] {x, z + 1, y, 0});
					}
				}
			}
		}
		// o muro do fundo (a base de 2 e o alambrado em cima): a coluna de dentro, encostada nele
		if (lugares.isEmpty()) {
			int zm = q.d0() - 1;
			for (int x = 2; x < q.w0() - 2; x++) {
				if (q.em(x, 1, zm) == Peca.BASE && q.em(x, 2, zm) == Peca.BASE && q.em(x, 3, zm) == Peca.ALAMBRADO && q.em(x, 0, zm - 1).solida()
						&& !q.em(x, 1, zm - 1).solida() && !q.em(x, 2, zm - 1).solida() && !q.em(x, 3, zm - 1).solida()) {
					lugares.add(new int[] {x, zm - 1, 3, 1});
				}
			}
		}
		if (lugares.isEmpty()) {
			return;
		}
		int[] l = lugares.get((int) (dado(p.semente(), 2, C_TERESA) * lugares.size()));
		int[] c = Obras3R.girar(p, q.w0(), q.d0(), l[0], l[1]);
		// a parede: a do prédio fica ao norte da coluna da janela; o muro do fundo, ao sul da coluna dele
		int parede = ((l[3] == 0 ? 0 : 2) + Obras3R.voltas(p)) & 3;
		int jeitoDaColuna = jeito == 3 ? 0 : jeito == 1 && l[2] < 5 ? 0 : jeito;
		teresaNaColuna(v, p, c[0], c[1], l[2], parede, jeitoDaColuna, 0);
		if (jeito == 3) {
			int[] c2 = Obras3R.girar(p, q.w0(), q.d0(), l[0] + 1, l[1]);
			boolean apoio = l[3] == 1 ? q.em(l[0] + 1, 3, l[1] + 1) == Peca.ALAMBRADO : parede(q.em(l[0] + 1, l[2], l[1] - 1))
					|| Arquiteto.vidro(q.em(l[0] + 1, l[2], l[1] - 1));
			if (apoio && colunaLivre(v, c2[0], c2[1], 1, l[2])) {
				teresaNaColuna(v, p, c2[0], c2[1], l[2], parede, 0, 1);
			}
		}
	}

	/**
	 * A TERESA no PRESÍDIO (25%): do alto da muralha (a concertina em cima) pela face de fora, até a faixa de segurança; às vezes (35%) com o
	 * colchão dobrado sobre a concertina (o da corda de lençóis). A muralha se acha pela concertina com a parede embaixo e a coluna de fora livre.
	 */
	static void teresaNoPresidio(Volume v, Predio p) {
		if (dado(p.semente(), 0, C_TERESA) >= TERESA_NO_PRESIDIO) {
			return;
		}
		List<int[]> lugares = lugaresDaTeresaNoPresidio(v);
		if (lugares.isEmpty()) {
			return;
		}
		int[] l = lugares.get((int) (dado(p.semente(), 2, C_TERESA) * lugares.size()));
		int jeito = jeitoDaTeresa(p.semente());
		teresaNaColuna(v, p, l[0], l[1], l[2], l[3], jeito == 3 ? 0 : jeito, 0);
		if (dado(p.semente(), 3, C_TERESA) < 0.35) {
			por4R(v, l[4], l[5], l[6], Peca.TERESA, l[3], codigo(BlocosDa4R.TERESA_COLCHAO, 0, 2, 0));
		}
	}

	/** Os lugares da teresa na muralha do presídio (a coluna de fora livre até o chão, colada na muralha com a concertina em cima). */
	static List<int[]> lugaresDaTeresaNoPresidio(Volume v) {
		List<int[]> lugares = new ArrayList<>();
		int mx = v.largura / 2;
		int mz = v.profundidade / 2;
		for (int z = 1; z < v.profundidade - 1; z++) {
			for (int x = 1; x < v.largura - 1; x++) {
				for (int y = 6; y < v.altura - 1; y++) {
					if (v.em(x, y, z) != Peca.CONCERTINA || !parede(v.em(x, y - 1, z)) || !parede(v.em(x, y - 2, z))) {
						continue;
					}
					for (int d = 0; d < 4; d++) {
						int ox = x + DX[d];
						int oz = z + DZ[d];
						// para fora: a coluna do lado de lá da muralha, mais longe do meio do presídio
						boolean fora = Math.abs(ox - mx) + Math.abs(oz - mz) > Math.abs(x - mx) + Math.abs(z - mz);
						if (fora && colunaLivre(v, ox, oz, 1, y - 1)) {
							lugares.add(new int[] {ox, oz, y - 1, (d + 2) & 3, x, y, z});
						}
					}
				}
			}
		}
		return lugares;
	}

	// ============================================================================================ a torre de treino dos bombeiros
	/**
	 * A TORRE DE TREINO do quartel (o poço de 1 × 1 com as paredes, no canto do fundo, em cima do telhado): as MANGUEIRAS penduradas no poço
	 * (do teto até 1 do chão dela, de 1 a 3; às vezes amontoadas no pé), a CORDA DE RAPEL pela face de fora que é a parede do prédio (da janela
	 * de cima até o chão do quintal: inteira, partida no meio, enrolada no pé; uma ou duas) e a ESCADA PROLONGÁVEL encostada na torre, no
	 * telhado. A ficha: 70% das torres com uma das duas (as mangueiras 50%, a corda 35%).
	 */
	static void torreDeTreino(Volume v, Predio p) {
		// o poço: a célula de ar no nível do telhado (y 8 ou mais) com o chão firme embaixo e as paredes nos quatro lados, com 3 ou mais de ar
		// em cima; o teto é a primeira peça sólida acima (ou nenhum: o alto da torre caiu no estrago, e as mangueiras ficam amontoadas no pé)
		int[] poco = null;
		for (int z = 1; z < v.profundidade - 1 && poco == null; z++) {
			for (int x = 1; x < v.largura - 1 && poco == null; x++) {
				for (int fundo = 8; fundo < v.altura - 4 && poco == null; fundo++) {
					if (v.em(x, fundo, z).solida() || !v.em(x, fundo - 1, z).solida() || !parede(v.em(x + 1, fundo, z)) || !parede(v.em(x - 1, fundo, z))
							|| !parede(v.em(x, fundo, z + 1)) || !parede(v.em(x, fundo, z - 1))) {
						continue;
					}
					int teto = fundo;
					while (teto < v.altura && !v.em(x, teto, z).solida()) {
						teto++;
					}
					if (teto - fundo >= 4 && parede(v.em(x, fundo + 2, z + 1)) && parede(v.em(x, fundo + 2, z - 1))) {
						poco = new int[] {x, z, fundo, teto < v.altura ? teto : -1, Math.min(teto, v.altura)};
					}
				}
			}
		}
		if (poco == null) {
			return;
		}
		int px = poco[0];
		int pz = poco[1];
		int fundo = poco[2];
		int teto = poco[4];
		if (dado(p.semente(), 0, C_MANGUEIRA) < MANGUEIRAS) {
			int quantas = 1 + (int) (dado(p.semente(), 1, C_MANGUEIRA) * 3);
			if (poco[3] < 0 || dado(p.semente(), 2, C_MANGUEIRA) < 0.25) {
				por4R(v, px, fundo, pz, Peca.MANGUEIRA_DA_TORRE, 0, codigo(BlocosDa4R.MANGUEIRA_CAIDA, 0, quantas, 0));
			} else {
				for (int y = teto - 1; y >= fundo + 1; y--) {
					int forma = y == teto - 1 ? BlocosDa4R.MANGUEIRA_ALTO : y == fundo + 1 ? BlocosDa4R.MANGUEIRA_FIM : BlocosDa4R.MANGUEIRA_MEIO;
					por4R(v, px, y, pz, Peca.MANGUEIRA_DA_TORRE, 0, codigo(forma, 0, quantas, 0));
				}
			}
		}
		if (dado(p.semente(), 0, C_CORDA) < CORDA) {
			// a janela mais alta da torre com a coluna de fora livre até o chão do lote (a face que é a parede de fora do prédio)
			int[] achada = null;
			for (int y = teto - 1; y > fundo && achada == null; y--) {
				for (int d = 0; d < 4 && achada == null; d++) {
					int wx = px + DX[d];
					int wz = pz + DZ[d];
					int ox = px + 2 * DX[d];
					int oz = pz + 2 * DZ[d];
					if (!v.em(wx, y, wz).solida() && parede(v.em(wx, y - 1, wz)) && colunaLivre(v, ox, oz, 1, y)) {
						achada = new int[] {ox, oz, y, d};
					}
				}
			}
			if (achada != null) {
				double u = dado(p.semente(), 1, C_CORDA);
				int jeito = u < 0.45 ? 0 : u < 0.70 ? 1 : u < 0.85 ? 2 : 3;
				int cor = (int) (dado(p.semente(), 2, C_CORDA) * 3);
				int f = achada[3];
				if (jeito == 2) {
					por4R(v, achada[0], 1, achada[1], Peca.CORDA_DE_RAPEL, f, codigo(BlocosDa4R.CORDA_ENROLADA, 0, cor, 0));
				} else {
					int fim = jeito == 1 ? Math.max(2, achada[2] / 2) : 1;
					for (int y = achada[2]; y >= fim; y--) {
						int forma = y == achada[2] ? BlocosDa4R.CORDA_ALTO : y == fim ? (jeito == 1 ? BlocosDa4R.CORDA_PARTIDA : BlocosDa4R.CORDA_PONTA)
								: BlocosDa4R.CORDA_MEIO;
						por4R(v, achada[0], y, achada[1], Peca.CORDA_DE_RAPEL, f, codigo(forma, 0, cor, jeito == 3 ? 1 : 0));
					}
				}
			}
		}
		if (dado(p.semente(), 0, C_ESCADA) < ESCADA_NA_TORRE) {
			// no telhado, encostada numa parede de fora da torre (o rumo para longe dela), com o de cima livre
			for (int d = 0; d < 4; d++) {
				int cx = px + 2 * DX[d];
				int cz = pz + 2 * DZ[d];
				if (v.dentro(cx, fundo + 1, cz) && !v.em(cx, fundo, cz).solida() && !v.em(cx, fundo + 1, cz).solida() && v.em(cx, fundo - 1, cz).solida()
						&& parede(v.em(px + DX[d], fundo, pz + DZ[d]))) {
					int mat = dado(p.semente(), 1, C_ESCADA) < 0.7 ? 0 : 1;
					por4R(v, cx, fundo, cz, Peca.ESCADA_PROLONGAVEL, d, codigo(BlocosDa4R.ESCADA_ENCOSTADA, 0, mat, dado(p.semente(), 2, C_ESCADA) < 0.2 ? 1 : 0));
					break;
				}
			}
		}
	}

	// ============================================================================================ o heliponto do hospital
	/**
	 * O HELIPONTO COMPLETO (SA 38) no H pintado da laje do hospital (o quadrado de 7 × 7 de borda amarela): a BIRUTA no mastro, na quina de fora
	 * do quadrado (às vezes caída: o mastro deitado), as LUZES DE BORDA apagadas nos cantos e no meio dos lados (inteiras ou quebradas) e, às
	 * vezes, a TELA em volta (o alambrado, com a abertura). A marca do meio (MARCA_HELIPONTO) é o contrato do pouso (o helicóptero é do Carros).
	 */
	static void heliponto(Volume v, Predio p) {
		int x0 = Integer.MAX_VALUE;
		int z0 = Integer.MAX_VALUE;
		int x1 = Integer.MIN_VALUE;
		int z1 = Integer.MIN_VALUE;
		int yh = -1;
		for (int y = v.altura - 2; y > 4 && yh < 0; y--) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (v.em(x, y, z) == Peca.PAINEL_AMARELO && !v.em(x, y + 1, z).solida()) {
						x0 = Math.min(x0, x);
						z0 = Math.min(z0, z);
						x1 = Math.max(x1, x);
						z1 = Math.max(z1, z);
						yh = y;
					}
				}
			}
		}
		if (yh < 0 || x1 - x0 != 6 || z1 - z0 != 6) {
			return;
		}
		int hx = (x0 + x1) / 2;
		int hz = (z0 + z1) / 2;
		int y = yh + 1;
		v.marcar(hx, yh, hz, 0, MARCA_HELIPONTO, 3);
		if (dado(p.semente(), 0, C_LUZES) < LUZES) {
			int k = 0;
			for (int[] c : new int[][] {{-3, -3}, {0, -3}, {3, -3}, {3, 0}, {3, 3}, {0, 3}, {-3, 3}, {-3, 0}}) {
				int lx = hx + c[0];
				int lz = hz + c[1];
				if (v.em(lx, yh, lz).solida() && !v.em(lx, y, lz).solida()) {
					por4R(v, lx, y, lz, Peca.LUZ_DO_HELIPONTO, 0, codigo(dado(p.semente(), 10 + k, C_LUZES) < 0.3 ? 1 : 0, 0, 0, 0));
				}
				k++;
			}
		}
		if (dado(p.semente(), 0, C_BIRUTA) < BIRUTA) {
			int q0 = (int) (dado(p.semente(), 1, C_BIRUTA) * 4);
			boolean caida = dado(p.semente(), 2, C_BIRUTA) < 0.15;
			int estado = dado(p.semente(), 3, C_BIRUTA) < 0.6 ? 0 : dado(p.semente(), 4, C_BIRUTA) < 0.6 ? 1 : 2;
			int vento = (int) (dado(p.semente(), 5, C_BIRUTA) * 4);
			for (int dq = 0; dq < 4; dq++) {
				int qd = (q0 + dq) & 3;
				int bx = hx + (qd == 0 || qd == 3 ? -5 : 5);
				int bz = hz + (qd < 2 ? -5 : 5);
				if (!v.em(bx, yh, bz).solida() || v.em(bx, y, bz).solida() || v.em(bx, y + 1, bz).solida()) {
					continue;
				}
				if (caida) {
					// caída: o mastro deitado no chão da laje (o cano) e a biruta rasgada na ponta dele
					int dx = bx < hx ? 1 : -1;
					if (!v.em(bx + dx, yh, bz).solida() || v.em(bx + dx, y, bz).solida()) {
						continue;
					}
					v.por(bx, y, bz, Peca.CANO, 1);
					por4R(v, bx + dx, y, bz, Peca.BIRUTA_DO_HELIPONTO, vento, codigo(1, 0, 0, 0));
				} else {
					v.por(bx, y, bz, Peca.POSTE);
					por4R(v, bx, y + 1, bz, Peca.BIRUTA_DO_HELIPONTO, vento, codigo(estado, 0, 0, 0));
				}
				break;
			}
		}
		if (dado(p.semente(), 0, C_TELA) < TELA) {
			// a tela: o anel a 4 do meio, com a abertura de 3 no lado sorteado
			int lado = (int) (dado(p.semente(), 1, C_TELA) * 4);
			for (int dz = -4; dz <= 4; dz++) {
				for (int dx = -4; dx <= 4; dx++) {
					if (Math.max(Math.abs(dx), Math.abs(dz)) != 4) {
						continue;
					}
					boolean abertura = switch (lado) {
						case 0 -> dz == -4 && Math.abs(dx) <= 1;
						case 1 -> dx == 4 && Math.abs(dz) <= 1;
						case 2 -> dz == 4 && Math.abs(dx) <= 1;
						default -> dx == -4 && Math.abs(dz) <= 1;
					};
					int tx = hx + dx;
					int tz = hz + dz;
					if (abertura || !v.em(tx, yh, tz).solida() || v.em(tx, y, tz).solida()) {
						continue;
					}
					v.por(tx, y, tz, Peca.ALAMBRADO, Math.abs(dz) == 4 ? 1 : 0);
				}
			}
		}
	}

	/**
	 * O HELIPONTO de um hospital (o CONTRATO para o Carros, a 4C: o helicóptero de resgate pousado no H, raríssimo): o meio do H no mundo (x, z),
	 * o y do pouso (o primeiro de ar em cima da laje) e o meio lado livre (3: o quadrado de 7 × 7). Null: o hospital sem o H (ou fora da 4R).
	 */
	public record Heliponto(int x, int y, int z, int meioLado) {
	}

	public static Heliponto heliponto(Predio p, Volume v) {
		if (p.tipo() != Predio.Tipo.HOSPITAL) {
			return null;
		}
		for (Volume.Marca m : v.marcas()) {
			if (m.tipo() == MARCA_HELIPONTO) {
				return new Heliponto(p.x0() + m.x(), p.piso() + m.y() + 1, p.z0() + m.z(), m.valor());
			}
		}
		return null;
	}

	// ============================================================================================ a tabela de basquete
	/** O estado da tabela (⚑ inteira sem rede 45%, o aro torto 15%, partida 15%, o poste torto 10%, caída 15%); a do presídio é a de chapa. */
	public static int estadoDaTabela(long semente, long k) {
		double u = dado(semente, k, C_TABELA_ESTADO);
		return u < 0.45 ? 0 : u < 0.60 ? 1 : u < 0.75 ? 2 : u < 0.85 ? 3 : 4;
	}

	/**
	 * A TABELA DE BASQUETE (LA 27 ◆) nas pontas da quadra (a da escola; a do pátio do banho de sol do presídio, de chapa furada com a rede de
	 * corrente): o poste na linha da cerca atrás do gol (no lugar do alambrado), de 4 de alto, o braço por cima da rede do gol e a tabela com o
	 * aro virada para a quadra; caída, o toco no lugar e o poste deitado na quadra, além do gol. Cada ponta pelo sorteio dela.
	 */
	static void tabelas(Volume v, Predio p, double chance, boolean presidio) {
		int x0 = Integer.MAX_VALUE;
		int z0 = Integer.MAX_VALUE;
		int x1 = Integer.MIN_VALUE;
		int z1 = Integer.MIN_VALUE;
		for (int z = 0; z < v.profundidade; z++) {
			for (int x = 0; x < v.largura; x++) {
				Peca e = v.em(x, 0, z);
				if (e == Peca.QUADRA || e == Peca.QUADRA_FAIXA) {
					x0 = Math.min(x0, x);
					z0 = Math.min(z0, z);
					x1 = Math.max(x1, x);
					z1 = Math.max(z1, z);
				}
			}
		}
		if (x0 > x1 || Math.max(x1 - x0, z1 - z0) < 8 || Math.min(x1 - x0, z1 - z0) < 5) {
			return;
		}
		boolean emX = x1 - x0 >= z1 - z0;
		int meio = emX ? (z0 + z1) / 2 : (x0 + x1) / 2;
		for (int ponta = 0; ponta < 2; ponta++) {
			if (dado(p.semente(), ponta, C_TABELA) >= chance) {
				continue;
			}
			// o rumo para dentro da quadra; o poste a 1 da linha de fundo, para fora (na linha da cerca); a tabela em cima da linha, no y 4
			int f = emX ? (ponta == 0 ? 1 : 3) : (ponta == 0 ? 2 : 0);
			int linha = emX ? (ponta == 0 ? x0 : x1) : (ponta == 0 ? z0 : z1);
			int tx = emX ? linha : meio;
			int tz = emX ? meio : linha;
			int px = tx - DX[f];
			int pz = tz - DZ[f];
			// o poste toma o lugar da cerca (o alambrado e os postes dela, do y 1 ao 4; a concertina do presídio fica em cima); a tabela, livre
			boolean cabe = v.dentro(px, 5, pz) && v.em(px, 0, pz).solida() && !v.em(tx, 4, tz).solida();
			for (int y = 1; y <= 4 && cabe; y++) {
				Peca e = v.em(px, y, pz);
				cabe = !e.solida() || e == Peca.ALAMBRADO || e == Peca.POSTE;
			}
			if (!cabe || v.em(px, 5, pz).solida() && v.em(px, 5, pz) != Peca.CONCERTINA) {
				continue;
			}
			int estado = presidio ? BlocosDa4R.TABELA_DO_PRESIDIO : estadoDaTabela(p.semente(), ponta);
			int mat = presidio ? 2 : dado(p.semente(), ponta + 4, C_TABELA) < 0.65 ? 0 : 1;
			if (estado == BlocosDa4R.TABELA_CAIDA) {
				// caída: o toco no lugar do poste e o poste deitado na quadra (a 2 do meio, além do gol), a tabela de cara para o céu na ponta
				por4R(v, px, 1, pz, Peca.TABELA_DE_BASQUETE, f, codigo(BlocosDa4R.TABELA_PE, estado, mat, 0));
				for (int k = 1; k <= 3; k++) {
					int cx = emX ? linha + DX[f] * (k + 1) : meio + 2;
					int cz = emX ? meio + 2 : linha + DZ[f] * (k + 1);
					if (v.em(cx, 1, cz).solida() || !v.em(cx, 0, cz).solida()) {
						break;
					}
					por4R(v, cx, 1, cz, Peca.TABELA_DE_BASQUETE, (f + 2) & 3, codigo(k, estado, mat, 0));
				}
				continue;
			}
			for (int y = 1; y <= 4; y++) {
				int parte = y == 1 ? BlocosDa4R.TABELA_PE : y == 4 ? BlocosDa4R.TABELA_ALTO : BlocosDa4R.TABELA_MEIO;
				por4R(v, px, y, pz, Peca.TABELA_DE_BASQUETE, f, codigo(parte, estado, mat, 0));
			}
			por4R(v, tx, 4, tz, Peca.TABELA_DE_BASQUETE, f, codigo(BlocosDa4R.TABELA_TABELA, estado, mat, 0));
		}
	}

	// ============================================================================================ a cabine da polícia
	/** A cabine de contêiner (40%; a de chapa, 60%)? */
	public static boolean cabineDeConteiner(long semente) {
		return dado(semente, 1, C_CABINE_JEITO) < 0.40;
	}

	/**
	 * A CABINE DA POLÍCIA (a base comunitária, EM 8) no quadro do desenho, a partir do canto (ox, oz) (i ao longo da frente, de 0 a 2; j para o
	 * fundo, de 0 a 3), a frente para o rumo f do desenho: o piso de concreto, as paredes de 2 (a faixa da farda embaixo, as janelas gradeadas em
	 * cima, algumas arrombadas), a porta no meio da frente (fechada 45%, aberta 30%, arrancada no chão 25%), o teto com a estrela em cima da
	 * porta, o giroflex (inteiro, sem a lente, caído no chão do lado) e a antena; a de contêiner (40%) com a chapa da farda inteira. As árvores
	 * mortas do lugar saem. Devolve se coube.
	 */
	static boolean cabine(Quadro q, Predio p, int ox, int oz, int f) {
		int[] ao = {DX[(f + 1) & 3], DZ[(f + 1) & 3]};
		int[] tras = {DX[(f + 2) & 3], DZ[(f + 2) & 3]};
		for (int i = -1; i <= 3; i++) {
			for (int j = -1; j <= 4; j++) {
				int x = ox + ao[0] * i + tras[0] * j;
				int z = oz + ao[1] * i + tras[1] * j;
				boolean dentro = i >= 0 && i <= 2 && j >= 0 && j <= 3;
				if (dentro && (!q.dentro(x, 5, z) || !chaoFirme(q.em(x, 0, z)) && q.em(x, 0, z) != Peca.ENTULHO)) {
					return false;
				}
				for (int y = 1; y <= (dentro ? 5 : 2); y++) {
					Peca e = q.em(x, y, z);
					if (e.solida() && e != Peca.TRONCO && (dentro || j == -1 && i == 1)) {
						return false;
					}
				}
			}
		}
		for (int i = 0; i <= 2; i++) {
			for (int j = 0; j <= 3; j++) {
				tirarArvore(q, ox + ao[0] * i + tras[0] * j, oz + ao[1] * i + tras[1] * j);
			}
		}
		long s = p.semente();
		boolean conteiner = cabineDeConteiner(s);
		double u = dado(s, 2, C_CABINE_JEITO);
		int porta = u < 0.45 ? BlocosDa4R.CABINE_PORTA : u < 0.75 ? BlocosDa4R.CABINE_PORTA_ABERTA : BlocosDa4R.CABINE_VAO;
		int cor = (int) (dado(s, 3, C_CABINE_JEITO) * 4);
		double g = dado(s, 4, C_CABINE_JEITO);
		int giroflex = g < 0.40 ? BlocosDa4R.GIROFLEX_INTEIRO : g < 0.75 ? BlocosDa4R.GIROFLEX_SEM_LENTE : BlocosDa4R.GIROFLEX_CAIDO;
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 4; j++) {
				int x = ox + ao[0] * i + tras[0] * j;
				int z = oz + ao[1] * i + tras[1] * j;
				q.por(x, 0, z, Peca.CONCRETO);
				boolean dentro = i == 1 && (j == 1 || j == 2);
				for (int y = 1; y <= 2; y++) {
					if (dentro) {
						q.por(x, y, z, Peca.AR);
						continue;
					}
					// o rumo de fora da parede: a frente, o fundo ou o lado
					int r = j == 0 ? f : j == 3 ? (f + 2) & 3 : i == 0 ? (f + 3) & 3 : (f + 1) & 3;
					int forma;
					if (j == 0 && i == 1) {
						forma = porta;
					} else if (y == 1) {
						forma = BlocosDa4R.CABINE_FAIXA;
					} else if (!conteiner && ((i == 0 || i == 2) && (j == 1 || j == 2) || j == 0)) {
						forma = dado(s, posicao(x, y, z), C_POSICAO) < 0.3 ? BlocosDa4R.CABINE_JANELA_ARROMBADA : BlocosDa4R.CABINE_JANELA;
					} else {
						forma = conteiner ? BlocosDa4R.CABINE_FAIXA : BlocosDa4R.CABINE_LISA;
					}
					q.por4R(x, y, z, Peca.PAREDE_DA_CABINE, r, codigo(forma, 0, cor, 0));
				}
				q.por4R(x, 3, z, Peca.PAREDE_DA_CABINE, f, codigo(j == 0 && i == 1 ? BlocosDa4R.CABINE_LETREIRO : BlocosDa4R.CABINE_TETO, 0, cor, 0));
			}
		}
		// o giroflex no teto (atrás da estrela) ou caído no chão do lado; a antena no canto de trás
		if (giroflex == BlocosDa4R.GIROFLEX_CAIDO) {
			int cx = ox - ao[0] + tras[0];
			int cz = oz - ao[1] + tras[1];
			if (q.dentro(cx, 1, cz) && !q.em(cx, 1, cz).solida() && q.em(cx, 0, cz).solida()) {
				q.por4R(cx, 1, cz, Peca.GIROFLEX, f, codigo(giroflex, 0, 0, 0));
			}
		} else {
			q.por4R(ox + ao[0] + tras[0], 4, oz + ao[1] + tras[1], Peca.GIROFLEX, (f + 1) & 3, codigo(giroflex, 0, 0, 0));
		}
		q.por4R(ox + ao[0] * 2 + tras[0] * 3, 4, oz + ao[1] * 2 + tras[1] * 3, Peca.GIROFLEX, f, codigo(BlocosDa4R.ANTENA_DA_CABINE, 0, 0, 0));
		// a porta arrancada: a folha no chão da frente
		if (porta == BlocosDa4R.CABINE_VAO) {
			int fx = ox + ao[0] - tras[0];
			int fz = oz + ao[1] - tras[1];
			if (q.dentro(fx, 1, fz) && !q.em(fx, 1, fz).solida() && q.em(fx, 0, fz).solida()) {
				q.por4R(fx, 1, fz, Peca.PAREDE_DA_CABINE, f, codigo(BlocosDa4R.CABINE_PORTA_CAIDA, 0, cor, 0));
			}
		}
		// a marca do contrato: o cômodo de dentro (as duas células; o rumo da frente)
		q.marcar(ox + ao[0] + tras[0], 1, oz + ao[1] + tras[1], MARCA_CABINE, f);
		q.marcar(ox + ao[0] + tras[0] * 2, 1, oz + ao[1] + tras[1] * 2, MARCA_CABINE, f);
		return true;
	}

	/**
	 * A cabine na PRAÇA da vila (20%): num canto (o sorteado, depois os outros), ao longo do lado que começa nele de 1 a 3 e para dentro de 2 a
	 * 5: longe da banca e da sirene da 2R e do mototáxi da 3R (que ficam a 3 ou mais do canto, na 2ª e na 3ª fileira); a frente para o meio.
	 */
	static void cabineNaPraca(Volume v, Predio p) {
		if (dado(p.semente(), 0, C_CABINE) >= CABINE_NA_PRACA) {
			return;
		}
		Quadro q = Quadro.de(v, p);
		int w = q.w0();
		int d = q.d0();
		int c0 = (int) (dado(p.semente(), 1, C_CABINE) * 4);
		for (int dc = 0; dc < 4; dc++) {
			int c = (c0 + dc) & 3;
			// o canto (o i 0, o j 0) e a frente: noroeste (ao longo de x, para dentro em z), nordeste (ao longo de z), sudeste, sudoeste
			int[] o = switch (c) {
				case 0 -> new int[] {3, 2, 1};
				case 1 -> new int[] {w - 3, 3, 2};
				case 2 -> new int[] {w - 4, d - 3, 3};
				default -> new int[] {2, d - 4, 0};
			};
			if (cabine(q, p, o[0], o[1], o[2])) {
				return;
			}
		}
	}

	/** Os frades e a pipa na praça da vila (⚑ a ficha: os frades em 30% das praças; a pipa presa na árvore morta em 15%). */
	public static final double FRADES_NA_PRACA = 0.30, PIPA_NA_PRACA = 0.15;
	static final long C_FRADES = 2528, C_PIPA = 2529;

	/**
	 * Os FRADES de concreto na beira da praça da vila (30%): um lado sorteado, na fileira de fora, a cada 2 (longe dos cantos dos postes); o
	 * jeito da praça (o tronco de cone, a meia bola, o cilindro), o rachado (15%) e o rolado (a meia bola um bloco para dentro, 10%).
	 */
	static void fradesNaPraca(Volume v, Predio p) {
		if (dado(p.semente(), 0, C_FRADES) >= FRADES_NA_PRACA) {
			return;
		}
		Quadro q = Quadro.de(v, p);
		int w = q.w0();
		int d = q.d0();
		int lado = (int) (dado(p.semente(), 1, C_FRADES) * 4);
		double u = dado(p.semente(), 2, C_FRADES);
		int jeito = u < 0.4 ? BlocosDa4R.FRADE_CONE : u < 0.7 ? BlocosDa4R.FRADE_BOLA : BlocosDa4R.FRADE_CILINDRO;
		int n = lado % 2 == 0 ? w : d;
		for (int i = 3; i <= n - 4; i += 2) {
			// a fileira de fora do lado (x ao longo de z = 0, z ao longo de x = w - 1, ...) e o passo para dentro
			int[] c = switch (lado) {
				case 0 -> new int[] {i, 0, 0, 1};
				case 1 -> new int[] {w - 1, i, -1, 0};
				case 2 -> new int[] {w - 1 - i, d - 1, 0, -1};
				default -> new int[] {0, d - 1 - i, 1, 0};
			};
			double r = dado(p.semente(), 10 + i, C_FRADES);
			int forma = r < 0.15 ? BlocosDa4R.FRADE_RACHADO : jeito;
			int x = c[0];
			int z = c[1];
			if (jeito == BlocosDa4R.FRADE_BOLA && r > 0.90) {
				forma = BlocosDa4R.FRADE_ROLADO;
				x += c[2];
				z += c[3];
			}
			if (!q.em(x, 0, z).solida() || !vazia(q.em(x, 1, z))) {
				continue;
			}
			q.por4R(x, 1, z, Peca.FRADE, lado, codigo(forma, 0, 0, 0));
		}
	}

	/** A PIPA presa na árvore morta da praça (15%): no alto do tronco mais alto, de costas para ele, do lado livre (a pipa inteira ou só a armação). */
	static void pipaNaArvore(Volume v, Predio p) {
		if (dado(p.semente(), 0, C_PIPA) >= PIPA_NA_PRACA) {
			return;
		}
		Quadro q = Quadro.de(v, p);
		int[] melhor = null;
		for (int x = 0; x < q.w0(); x++) {
			for (int z = 0; z < q.d0(); z++) {
				for (int y = 1; y < v.altura - 1; y++) {
					if (q.em(x, y, z) == Peca.TRONCO && q.em(x, y + 1, z) != Peca.TRONCO && (melhor == null || y > melhor[1])) {
						melhor = new int[] {x, y, z};
					}
				}
			}
		}
		if (melhor == null) {
			return;
		}
		int r0 = (int) (dado(p.semente(), 1, C_PIPA) * 4);
		int forma = dado(p.semente(), 2, C_PIPA) < 0.55 ? BlocosDa4R.PIPA_INTEIRA : BlocosDa4R.PIPA_ARMACAO;
		for (int k = 0; k < 4; k++) {
			int r = (r0 + k) & 3;
			int x = melhor[0] + DX[r];
			int z = melhor[2] + DZ[r];
			if (q.dentro(x, melhor[1], z) && vazia(q.em(x, melhor[1], z))) {
				q.por4R(x, melhor[1], z, Peca.PIPA_NA_ARVORE, r, codigo(forma, 0, 0, 0));
				return;
			}
		}
	}

	// ============================================================================================ o parque: a pista de skate e a cabine
	static void parque(Volume v, Predio p) {
		Quadro q = Quadro.de(v, p);
		int w = q.w0();
		int d = q.d0();
		int cx = w / 2;
		int cz = d / 2;
		int ax = Math.max(3, w / 2 - 4) - 2;
		int az = Math.max(3, d / 2 - 4) - 2;
		int usado = -1;
		if (dado(p.semente(), 0, C_SKATE) < SKATE) {
			int k0 = (int) (dado(p.semente(), 1, C_SKATE) * 4);
			for (int dk = 0; dk < 4 && usado < 0; dk++) {
				int k = (k0 + dk) & 3;
				// o quadrante entre a cruz e o anel, longe do meio (a fonte e o coreto: a 5 ou mais)
				boolean oeste = k == 0 || k == 3;
				boolean norte = k < 2;
				int[] r = {oeste ? cx - ax : cx + 5, norte ? cz - az : cz + 5, oeste ? cx - 5 : cx + ax, norte ? cz - 5 : cz + az};
				if (pistaDeSkate(q, p, r)) {
					usado = k;
				}
			}
		}
		if (dado(p.semente(), 0, C_CABINE) < CABINE_NO_PARQUE) {
			int k0 = (int) (dado(p.semente(), 1, C_CABINE) * 4);
			for (int dk = 0; dk < 4; dk++) {
				int k = (k0 + dk) & 3;
				if (k == usado) {
					continue;
				}
				// colada na cruz de norte a sul, a frente para ela, de 3 a 6 do meio no z (fora dos bancos da cruz)
				int f = k == 0 || k == 3 ? 1 : 3;
				int ox = f == 1 ? cx - 3 : cx + 3;
				int oz = switch (k) {
					case 0 -> cz - 6;
					case 1 -> cz - 4;
					case 2 -> cz + 6;
					default -> cz + 4;
				};
				if (cabine(q, p, ox, oz, f)) {
					return;
				}
			}
		}
	}

	/**
	 * A PISTA DE SKATE (RU 39) num quadrante do parque (o retângulo r do quadro do desenho, de 7 ou mais de lado): o piso de concreto (rachado
	 * às vezes), o quarter no fundo (a curva e a parede com o coping, o deque de concreto atrás), o funbox no meio (os caixotes e as rampas), o
	 * corrimão e o caixote do lado; os estados (o coping enferrujado, a rampa quebrada com o caco, o corrimão torto ou arrancado, a areia no pé
	 * da curva). As árvores do quadrante saem (a pista é um canto do parque que não é banco nem árvore). A marca do contrato: as pontas do piso.
	 */
	static boolean pistaDeSkate(Quadro q, Predio p, int[] r) {
		if (r[2] - r[0] + 1 < 7 || r[3] - r[1] + 1 < 7) {
			return false;
		}
		for (int z = r[1]; z <= r[3]; z++) {
			for (int x = r[0]; x <= r[2]; x++) {
				Peca chao = q.em(x, 0, z);
				if (chao != Peca.CHAO && chao != Peca.CALCADA || !q.dentro(x, 3, z)) {
					return false;
				}
				for (int y = 1; y < 4; y++) {
					Peca e = q.em(x, y, z);
					if (e.solida() && e != Peca.TRONCO) {
						return false;
					}
				}
			}
		}
		long s = p.semente();
		int fe = dado(s, 2, C_SKATE_JEITO) < 0.55 ? 1 : 0;
		boolean quebrada = dado(s, 3, C_SKATE_JEITO) < 0.25;
		double c = dado(s, 4, C_SKATE_JEITO);
		int corrimao = c < 0.55 ? BlocosDa4R.CORRIMAO : c < 0.80 ? BlocosDa4R.CORRIMAO_TORTO : BlocosDa4R.CORRIMAO_ARRANCADO;
		boolean areia = dado(s, 5, C_SKATE_JEITO) < 0.5;
		boolean rachada = dado(s, 6, C_SKATE_JEITO) < 0.5;
		for (int z = r[1]; z <= r[3]; z++) {
			for (int x = r[0]; x <= r[2]; x++) {
				tirarArvore(q, x, z);
			}
		}
		for (int z = r[1]; z <= r[3]; z++) {
			for (int x = r[0]; x <= r[2]; x++) {
				q.por(x, 0, z, rachada && dado(s, posicao(x, 0, z), C_POSICAO) < 0.08 ? Peca.ENTULHO_LAJE : Peca.CONCRETO);
			}
		}
		// o quarter no fundo do retângulo: a curva no y 1 e a parede com o coping no y 2, a face para o norte; o deque de concreto atrás
		int zq = r[3] - 1;
		for (int x = r[0] + 1; x <= r[2] - 1; x++) {
			boolean pedaco = quebrada && x == r[0] + 2;
			q.por4R(x, 1, zq, Peca.RAMPA_DE_SKATE, 0, codigo(pedaco ? BlocosDa4R.QUARTER_QUEBRADO : BlocosDa4R.QUARTER_BAIXO, 0, 0, fe));
			if (!pedaco) {
				q.por4R(x, 2, zq, Peca.RAMPA_DE_SKATE, 0, codigo(BlocosDa4R.QUARTER_ALTO, 0, 0, fe));
			}
			q.por(x, 1, r[3], Peca.CONCRETO);
			q.por(x, 2, r[3], Peca.CONCRETO);
			if (areia && x % 2 == 0) {
				q.por4R(x, 1, zq - 1, Peca.RAMPA_DE_SKATE, 0, codigo(BlocosDa4R.AREIA_NO_PE, 0, 0, fe));
			}
		}
		if (quebrada && !q.em(r[0] + 2, 1, zq - 2).solida()) {
			q.por(r[0] + 2, 1, zq - 2, Peca.ENTULHO_LAJE);
		}
		// o funbox no meio (ao longo de x): a rampa, dois caixotes, a rampa
		int zf = r[1] + 2;
		int xm = (r[0] + r[2]) / 2;
		q.por4R(xm - 2, 1, zf, Peca.RAMPA_DE_SKATE, 1, codigo(BlocosDa4R.RAMPA_DO_FUNBOX, 0, 0, fe));
		q.por4R(xm - 1, 1, zf, Peca.RAMPA_DE_SKATE, 0, codigo(BlocosDa4R.CAIXOTE, 0, 0, fe));
		q.por4R(xm, 1, zf, Peca.RAMPA_DE_SKATE, 0, codigo(BlocosDa4R.CAIXOTE, 0, 0, fe));
		q.por4R(xm + 1, 1, zf, Peca.RAMPA_DE_SKATE, 3, codigo(BlocosDa4R.RAMPA_DO_FUNBOX, 0, 0, fe));
		// o corrimão (3) na beira da frente e o caixote do lado
		for (int k = 0; k < 3; k++) {
			q.por4R(r[0] + 1 + k, 1, r[1], Peca.RAMPA_DE_SKATE, 0, codigo(corrimao, 0, 0, fe));
		}
		q.por4R(r[2], 1, r[1] + 1, Peca.RAMPA_DE_SKATE, 1, codigo(BlocosDa4R.CAIXOTE, 0, 0, fe));
		q.por4R(r[2], 1, r[1] + 2, Peca.RAMPA_DE_SKATE, 1, codigo(BlocosDa4R.CAIXOTE, 0, 0, fe));
		q.marcar(r[0], 0, r[1], MARCA_SKATE, 0);
		q.marcar(r[2], 0, r[3], MARCA_SKATE, 0);
		return true;
	}

	/** Um retângulo no mundo (o contrato da cabine e da pista de skate): [x0, x1] × [z0, z1], o y do chão (o primeiro de ar) e o rumo. */
	public record Retangulo4R(int x0, int z0, int x1, int z1, int y, int rumo) {
	}

	private static Retangulo4R retangulo(Predio p, Volume v, int tipo, int dy) {
		int x0 = Integer.MAX_VALUE;
		int z0 = Integer.MAX_VALUE;
		int x1 = Integer.MIN_VALUE;
		int z1 = Integer.MIN_VALUE;
		int y = 0;
		int rumo = 0;
		for (Volume.Marca m : v.marcas()) {
			if (m.tipo() == tipo) {
				x0 = Math.min(x0, m.x());
				z0 = Math.min(z0, m.z());
				x1 = Math.max(x1, m.x());
				z1 = Math.max(z1, m.z());
				y = m.y();
				rumo = m.rumo() + m.valor();
			}
		}
		return x0 > x1 ? null : new Retangulo4R(p.x0() + x0, p.z0() + z0, p.x0() + x1, p.z0() + z1, p.piso() + y + dy, rumo & 3);
	}

	/** O cômodo de dentro da CABINE da polícia (o CONTRATO para a decoração: o plantão da base comunitária), ou null. */
	public static Retangulo4R cabine(Predio p, Volume v) {
		return p.tipo() == Predio.Tipo.PRACA || p.tipo() == Predio.Tipo.PARQUE ? retangulo(p, v, MARCA_CABINE, 0) : null;
	}

	/** O piso da PISTA DE SKATE (o CONTRATO para a decoração, a 4D: o skate largado, os patins, o capacete), ou null. */
	public static Retangulo4R pistaDeSkate(Predio p, Volume v) {
		return p.tipo() == Predio.Tipo.PARQUE ? retangulo(p, v, MARCA_SKATE, 1) : null;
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
			case PIPA_NA_ARVORE -> virado(BlocosDa4R.PIPA_PRESA, rumo).setValue(BlocosDa4R.FORMA_5, Math.min(4, a(k)));
			case FRADE -> virado(BlocosDa4R.PILARETE, rumo).setValue(BlocosDa4R.FORMA_10, Math.min(9, a(k)));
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
