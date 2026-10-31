package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.ruinas.BlocosDaEnergia;
import com.devilsden.ruinas.BlocosDaRua;
import com.devilsden.ruinas.BlocosDaRua3R;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.bloco.FiosBlockEntity;
import com.devilsden.ruinas.estrada.CalcadaDosLotes;
import com.devilsden.ruinas.estrada.FichaDosFios;
import com.devilsden.ruinas.povoado.Povoados;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * As obras da FRENTE 3R no desenho dos prédios (a decoração parte 3, a onda 3, 31/10/2026; ⚑ os números são proposta do agente, para o dono
 * julgar nas fotos). Tudo com o sal próprio (SAL_DAS_OBRAS_3R, os canais 2400 a 2419), nada com o sorteio do desenho: o resto do prédio sai o
 * de antes, célula a célula; na RegraDa3R de antes, nada daqui nasce.
 * <ul>
 * <li>o ANDAIME COM A TELA (LA 5 ◆), no fim do desenho do ESQUELETO: os quadros de tubo a 1 bloco da fachada da rua (a fileira do quintal),
 * a prancha a cada 2 de altura, a tela de fora; o jeito (inteiro com a tela, a tela só em cima com as tiras, sem a tela, desabado em parte
 * com os tubos, as pranchas e a tela embolada no chão, só os dois primeiros níveis) e a cor da tela (verde, azul, laranja);</li>
 * <li>o TAPUME de obra na frente do MURO (a casa derrubada), com o portão aberto no meio; o cartaz no tapume pela posição;</li>
 * <li>o CORETO (RU 38) no centro da praça da vila (a chance pela vocação dela: PlantaDaVila marca a praça) e do parque da metrópole: a
 * plataforma octogonal de 7 × 7 erguida 1 bloco (a base de pedra, o piso de ladrilho ou de pedra portuguesa), a escada de um ou dos dois
 * lados, as 8 colunas de ferro pintadas com o capitel, o guarda-corpo e o telhado em pirâmide de telha ou de chapa com o pináculo; o estado
 * (inteiro com as falhas, sem o telhado com ele caído dentro, meio desabado, faltando colunas, a grade arrancada, a escada quebrada);</li>
 * <li>o CARTAZ COLADO (RU 35) no fim do projetar, numa lista à parte do Volume (os colados: nenhuma célula do desenho muda, e nenhum
 * leitor do desenho os vê): nas faces cegas do muro e das paredes de fora do térreo, longe das janelas e das portas;</li>
 * <li>o X da FITA ZEBRADA na porta da delegacia (EM 5): a marca da porta no desenho dela (a Volume.PORTA, que não muda célula nenhuma) e,
 * na Construcao, o nó dos fios no vão com as duas fitas.</li>
 * </ul>
 */
public final class Obras3R {
	/** O sal das obras da 3R no desenho (os canais 2400 a 2419). */
	public static final long SAL_DAS_OBRAS_3R = 0x0B3A_3E00_0003_2400L;
	static final long C_ANDAIME = 2400, C_JEITO = 2401, C_COR = 2402, C_TAPUME = 2403, C_CORETO = 2404, C_CORETO_JEITO = 2405, C_CARTAZ = 2406,
			C_IMAGEM = 2407, C_FITA = 2408, C_POSICAO = 2409, C_PISO = 2410, C_TAPUME_COLADO = 2411;

	/** As chances (⚑): o andaime no esqueleto de 3 andares ou mais e no de 2; o tapume no muro; o coreto no parque e na praça por vocação. */
	public static final double ANDAIME_ALTO = 0.42, ANDAIME_BAIXO = 0.22, TAPUME_NO_MURO = 0.35, CORETO_NO_PARQUE = 0.20;
	/** O coreto na praça da vila pela vocação (a da estrada, a da igreja, a da feira, a da escola): a praça da matriz é a da igreja. */
	public static final double[] CORETO_POR_VOCACAO = {0.20, 0.60, 0.40, 0.35};

	public enum JeitoDoAndaime { INTEIRO, TELA_EM_CIMA, SEM_TELA, DESABADO, DOIS_NIVEIS }

	public enum EstadoDoCoreto { INTEIRO, SEM_TELHADO, MEIO_DESABADO, FALTANDO_COLUNAS, GRADE_ARRANCADA, ESCADA_QUEBRADA }

	private Obras3R() {
	}

	public static double dado(long semente, long k, long canal) {
		long h = Povoados.mistura(semente ^ SAL_DAS_OBRAS_3R ^ Povoados.mistura(k * 0x9E3779B97F4A7C15L ^ canal * 0xC2B2AE3D27D4EB4FL));
		return (h >>> 11) * 0x1.0p-53;
	}

	private static long posicao(int x, int y, int z) {
		return ((long) x * 73856093L) ^ ((long) y * 19349663L) ^ ((long) z * 83492791L);
	}

	// ============================================================================================ o andaime e o tapume
	/** O jeito do andaime do esqueleto (null: sem andaime); fora da 3R, nunca. */
	public static JeitoDoAndaime andaime(Predio p) {
		if (!RegraDa3R.ativa() || p.tipo() != Predio.Tipo.ESQUELETO || p.andares() < 2) {
			return null;
		}
		if (dado(p.semente(), 0, C_ANDAIME) >= (p.andares() >= 3 ? ANDAIME_ALTO : ANDAIME_BAIXO)) {
			return null;
		}
		double u = dado(p.semente(), 0, C_JEITO);
		return u < 0.32 ? JeitoDoAndaime.INTEIRO : u < 0.52 ? JeitoDoAndaime.TELA_EM_CIMA : u < 0.66 ? JeitoDoAndaime.SEM_TELA
				: u < 0.83 ? JeitoDoAndaime.DESABADO : JeitoDoAndaime.DOIS_NIVEIS;
	}

	/** A cor da tela do prédio: 0 verde (55%), 1 azul (30%), 2 laranja (15%). */
	public static int corDaTela(long semente) {
		double u = dado(semente, 1, C_COR);
		return u < 0.55 ? 0 : u < 0.85 ? 1 : 2;
	}

	/**
	 * Depois de todo o estrago do projetar (o Arquiteto o chama por último): o andaime, o tapume, o coreto e os cartazes, com o sal próprio,
	 * no Volume já girado (o desenho de frente para o norte, w0 × d0, vai para o lote pelo girar). Na regra de antes, o Volume de antes.
	 */
	static Volume depoisDoEstrago(Volume v, Predio p) {
		if (!RegraDa3R.ativa()) {
			return v;
		}
		switch (p.tipo()) {
			case ESQUELETO -> andaimeNoFim(v, p);
			case MURO -> tapumeNoFim(v, p);
			case PRACA -> {
				if (p.andares() >= 1) {
					coreto(v, v.largura / 2, v.profundidade / 2, p.semente(), p.andares() == 2);
				}
			}
			case PARQUE -> {
				if (coretoNoParque(p)) {
					coreto(v, v.largura / 2, v.profundidade / 2, p.semente(), dado(p.semente(), 1, C_CORETO) < 0.35);
				}
			}
			default -> {
			}
		}
		cartazes(v, p);
		return v;
	}

	/** A cópia do Volume com 'altura' de alto (as células e os rumos; as marcas e os números da praça e do parque não existem). */
	static Volume maisAlto(Volume v, int altura) {
		if (v.altura >= altura) {
			return v;
		}
		Volume m = new Volume(v.largura, altura, v.profundidade);
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					m.por(x, y, z, v.em(x, y, z), v.rumo(x, y, z));
				}
			}
		}
		for (Volume.Marca k : v.marcas()) {
			m.marcar(k.x(), k.y(), k.z(), k.rumo(), k.tipo(), k.valor());
		}
		return m;
	}

	/** As medidas do desenho de frente para o norte (w0, d0), as do Arquiteto.desenho. */
	static int[] medidas(Predio p) {
		boolean troca = p.frente() == Predio.Frente.LESTE || p.frente() == Predio.Frente.OESTE;
		return new int[] {troca ? p.profundidade() : p.largura(), troca ? p.largura() : p.profundidade()};
	}

	/** A célula (x, z) do desenho de frente para o norte no Volume girado (a conta do Volume.girado). */
	static int[] girar(Predio p, int w0, int d0, int x, int z) {
		return switch (p.frente()) {
			case LESTE -> new int[] {d0 - 1 - z, x};
			case SUL -> new int[] {w0 - 1 - x, d0 - 1 - z};
			case OESTE -> new int[] {z, w0 - 1 - x};
			default -> new int[] {x, z};
		};
	}

	/** As voltas do giro (o rumo do norte do desenho no lote). */
	static int voltas(Predio p) {
		return switch (p.frente()) {
			case LESTE -> 1;
			case SUL -> 2;
			case OESTE -> 3;
			default -> 0;
		};
	}

	private static boolean vazia(Peca e) {
		return e == Peca.AR || e == Peca.NADA;
	}

	/**
	 * O ANDAIME na fileira do quintal da frente do esqueleto (a 1 da fachada), depois do estrago: em cada coluna, até 1 acima do mais alto da
	 * fachada que ficou de pé ali (a fachada cortada leva o andaime junto); só nas células vazias. O jeito pelo sorteio dele.
	 */
	static void andaimeNoFim(Volume v, Predio p) {
		JeitoDoAndaime jeito = andaime(p);
		if (jeito == null) {
			return;
		}
		int[] wd = medidas(p);
		int w0 = wd[0];
		int d0 = wd[1];
		int bx0 = w0 >= 11 ? 1 : 0;
		int bx1 = w0 - 1 - bx0;
		int topo = p.andares() * Arquiteto.A;
		int alto = jeito == JeitoDoAndaime.DOIS_NIVEIS ? 4 : topo + 1;
		int rumo = voltas(p);
		SplittableRandom q = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL_DAS_OBRAS_3R ^ C_POSICAO));
		int largura = bx1 - bx0 + 1;
		int caidos = jeito == JeitoDoAndaime.DESABADO ? Math.max(2, largura / 3 + q.nextInt(Math.max(1, largura / 6 + 1))) : 0;
		boolean daEsquerda = q.nextBoolean();
		int corte = alto / 2 + q.nextInt(2);
		for (int x = bx0; x <= bx1; x++) {
			int[] c = girar(p, w0, d0, x, 0);
			// a fachada de pé perto desta coluna: o mais alto sólido da fileira dela (z 1), de x - 1 a x + 1
			int h = 0;
			for (int dx = -1; dx <= 1; dx++) {
				int[] f = girar(p, w0, d0, Math.max(0, Math.min(w0 - 1, x + dx)), 1);
				for (int y = 1; y < v.altura; y++) {
					if (v.em(f[0], y, f[1]).solida()) {
						h = Math.max(h, y);
					}
				}
			}
			int ate = Math.min(alto, h + 1);
			boolean caiu = caidos > 0 && (daEsquerda ? x - bx0 < caidos : bx1 - x < caidos);
			double u = q.nextDouble();
			double uToco = q.nextDouble();
			if (caiu) {
				Peca noChao = u < 0.38 ? Peca.ANDAIME_TUBOS_NO_CHAO : u < 0.7 ? Peca.ANDAIME_PRANCHAS_NO_CHAO : u < 0.92 ? Peca.ANDAIME_TELA_EMBOLADA : null;
				if (vazia(v.em(c[0], 1, c[1]))) {
					v.por(c[0], 1, c[1], noChao != null ? noChao : uToco < 0.5 ? Peca.ANDAIME : Peca.ANDAIME_TUBOS_NO_CHAO, rumo);
				}
				continue;
			}
			if (ate < 2) {
				continue;
			}
			for (int y = 1; y <= ate; y++) {
				if (!vazia(v.em(c[0], y, c[1]))) {
					continue;
				}
				double uy = q.nextDouble();
				Peca peca = switch (jeito) {
					case SEM_TELA -> Peca.ANDAIME;
					case TELA_EM_CIMA -> y > corte ? Peca.ANDAIME_TELA : y >= corte - 1 ? Peca.ANDAIME_TIRAS : Peca.ANDAIME;
					case DOIS_NIVEIS -> uy < 0.5 ? Peca.ANDAIME_TELA : Peca.ANDAIME;
					case DESABADO -> uy < 0.35 ? Peca.ANDAIME_TIRAS : Peca.ANDAIME_TELA;
					default -> uy < 0.12 ? Peca.ANDAIME_FURADA : Peca.ANDAIME_TELA;
				};
				v.por(c[0], y, c[1], peca, rumo);
			}
		}
	}

	/** O TAPUME de obra na frente do muro (a fileira do quintal), depois do estrago: só onde o chão está e as duas células estão vazias. */
	static void tapumeNoFim(Volume v, Predio p) {
		if (dado(p.semente(), 0, C_TAPUME) >= TAPUME_NO_MURO) {
			return;
		}
		int[] wd = medidas(p);
		int w0 = wd[0];
		int d0 = wd[1];
		int rumo = voltas(p);
		int vao0 = w0 / 2 - 1 + (int) (dado(p.semente(), 1, C_TAPUME) * 2);
		boolean semVao = dado(p.semente(), 2, C_TAPUME) < 0.3;
		for (int x = 0; x < w0; x++) {
			if (!semVao && x >= vao0 && x <= vao0 + 1) {
				continue;
			}
			// o pedaço arrancado: falta a chapa inteira em 8%
			if (dado(p.semente(), x, C_TAPUME + 100) < 0.08) {
				continue;
			}
			int[] c = girar(p, w0, d0, x, 0);
			if (!v.em(c[0], 0, c[1]).solida() || !vazia(v.em(c[0], 1, c[1])) || !vazia(v.em(c[0], 2, c[1]))) {
				continue;
			}
			v.por(c[0], 1, c[1], Peca.TAPUME, rumo);
			v.por(c[0], 2, c[1], Peca.TAPUME_CIMA, rumo);
		}
	}

	/** O material do tapume do prédio: 0 o compensado (45%), 1 o zinco (35%), 2 o compensado pintado (20%). */
	public static int materialDoTapume(long semente) {
		double u = dado(semente, 3, C_TAPUME);
		return u < 0.45 ? 0 : u < 0.8 ? 1 : 2;
	}

	/** O tapume com cartaz (o resto, sem nenhum): 92% dos tapumes saíam com algum, acima do teto de 80% (31/10/2026, o julgamento). */
	public static final double TAPUME_COLADO = 0.55;

	/** O cartaz no tapume da coluna (x, z) do mundo: 0 nenhum, ou 1 a 12 (a imagem + 1); os vizinhos repetem a imagem (o lambe-lambe). */
	public static int cartazNoTapume(long semente, int x, int z) {
		if (dado(semente, 0, C_TAPUME_COLADO) >= TAPUME_COLADO) {
			return 0;
		}
		int par = Math.floorDiv(x + z, 3);
		if (dado(semente, par, C_CARTAZ) >= 0.45) {
			return 0;
		}
		return 1 + (int) (dado(semente, par, C_IMAGEM) * BlocosDaRua3R.IMAGENS_DO_PAINEL);
	}

	// ============================================================================================ o coreto
	public static boolean coretoNoParque(Predio p) {
		return RegraDa3R.ativa() && p.tipo() == Predio.Tipo.PARQUE && dado(p.semente(), 0, C_CORETO) < CORETO_NO_PARQUE;
	}

	/** A praça da vila tem o coreto (pela vocação dela)? 0 não; 1 o de telha; 2 o de chapa (a marca nos andares da praça). */
	public static int coretoDaPraca(long sementeDaVila, int vocacao) {
		if (dado(sementeDaVila, 2, C_CORETO) >= CORETO_POR_VOCACAO[vocacao]) {
			return 0;
		}
		return dado(sementeDaVila, 3, C_CORETO) < 0.35 ? 2 : 1;
	}

	/** O estado do coreto (o sorteio dele). */
	public static EstadoDoCoreto estadoDoCoreto(long semente) {
		double u = dado(semente, 0, C_CORETO_JEITO);
		return u < 0.30 ? EstadoDoCoreto.INTEIRO : u < 0.48 ? EstadoDoCoreto.SEM_TELHADO : u < 0.66 ? EstadoDoCoreto.MEIO_DESABADO
				: u < 0.82 ? EstadoDoCoreto.FALTANDO_COLUNAS : u < 0.92 ? EstadoDoCoreto.GRADE_ARRANCADA : EstadoDoCoreto.ESCADA_QUEBRADA;
	}

	/** A cor das colunas: 0 verde (50%), 1 branca (30%), 2 vermelho-óxido (20%). */
	public static int corDoCoreto(long semente) {
		double u = dado(semente, 1, C_CORETO_JEITO);
		return u < 0.5 ? 0 : u < 0.8 ? 1 : 2;
	}

	private static boolean noOctogono(int dx, int dz) {
		return Math.abs(dx) <= 3 && Math.abs(dz) <= 3 && Math.abs(dx) + Math.abs(dz) <= 5;
	}

	private static boolean naBeira(int dx, int dz) {
		return noOctogono(dx, dz) && (Math.abs(dx) == 3 || Math.abs(dz) == 3 || Math.abs(dx) + Math.abs(dz) == 5);
	}

	private static boolean vertice(int dx, int dz) {
		return Math.abs(dx) == 3 && Math.abs(dz) == 2 || Math.abs(dx) == 2 && Math.abs(dz) == 3;
	}

	/** O coreto no centro (cx, cz) do desenho: limpa o que havia no meio (o monumento, a fonte) e desenha (o desenho olha para o norte). */
	static void coreto(Volume v, int cx, int cz, long semente, boolean chapa) {
		SplittableRandom q = new SplittableRandom(Povoados.mistura(semente ^ SAL_DAS_OBRAS_3R ^ C_CORETO_JEITO));
		EstadoDoCoreto estado = estadoDoCoreto(semente);
		boolean gradeArrancada = estado == EstadoDoCoreto.GRADE_ARRANCADA || q.nextDouble() < 0.12;
		boolean escadaQuebrada = estado == EstadoDoCoreto.ESCADA_QUEBRADA || q.nextDouble() < 0.10;
		int lado = q.nextInt(4);
		boolean doisLados = q.nextDouble() < 0.4;
		int[][] vertices = {{-2, -3}, {2, -3}, {3, -2}, {3, 2}, {2, 3}, {-2, 3}, {-3, 2}, {-3, -2}};
		java.util.Set<Integer> semColuna = new java.util.HashSet<>();
		if (estado == EstadoDoCoreto.FALTANDO_COLUNAS) {
			int k0 = q.nextInt(8);
			int n = 2 + q.nextInt(2);
			for (int k = 0; k < n; k++) {
				semColuna.add((k0 + k) % 8);
			}
		}
		// o lado que caiu (o meio desabado): 0 norte, 1 leste, 2 sul, 3 oeste
		int ladoCaido = q.nextInt(4);
		// limpa o meio (o monumento da praça, a fonte do parque) e as árvores perto
		for (int dx = -4; dx <= 4; dx++) {
			for (int dz = -4; dz <= 4; dz++) {
				for (int y = 1; y < v.altura; y++) {
					v.por(cx + dx, y, cz + dz, Peca.AR);
				}
				if (noOctogono(dx, dz) || Math.abs(dx) <= 1 && Math.abs(dz) == 4 || Math.abs(dz) <= 1 && Math.abs(dx) == 4) {
					v.por(cx + dx, 0, cz + dz, Peca.CALCADA);
				}
			}
		}
		// a base de pedra (a beira) e o piso da plataforma
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				if (!noOctogono(dx, dz)) {
					continue;
				}
				v.por(cx + dx, 1, cz + dz, naBeira(dx, dz) ? (q.nextDouble() < 0.25 ? Peca.PEDRA_RACHADA : Peca.PEDRA) : Peca.CORETO_PISO);
			}
		}
		// a escada: no meio de um lado (ou dos dois opostos), do lado de fora da beira, subindo para o coreto
		List<int[]> escadas = new ArrayList<>();
		escadas.add(meioDoLado(lado));
		if (doisLados) {
			escadas.add(meioDoLado((lado + 2) & 3));
		}
		for (int[] e : escadas) {
			int ex = cx + e[0] * 4;
			int ez = cz + e[1] * 4;
			Peca degrau = e[1] < 0 ? Peca.ESCADA_S : e[1] > 0 ? Peca.ESCADA_N : e[0] < 0 ? Peca.ESCADA_L : Peca.ESCADA_O;
			if (escadaQuebrada && q.nextDouble() < 0.6) {
				degrau = q.nextBoolean() ? Peca.ENTULHO_LAJE : Peca.AR;
			}
			v.por(ex, 1, ez, degrau);
		}
		// as colunas nos 8 vértices (o capitel no alto), o toco das que quebraram
		for (int k = 0; k < 8; k++) {
			int x = cx + vertices[k][0];
			int z = cz + vertices[k][1];
			if (semColuna.contains(k)) {
				if (q.nextDouble() < 0.55) {
					v.por(x, 2, z, Peca.CORETO_TOCO);
				}
				continue;
			}
			for (int y = 2; y <= 3; y++) {
				v.por(x, y, z, Peca.CORETO_COLUNA);
			}
			v.por(x, 4, z, Peca.CORETO_CAPITEL);
		}
		// o guarda-corpo nas beiras, menos nos vértices e no vão da escada
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				if (!naBeira(dx, dz) || vertice(dx, dz)) {
					continue;
				}
				boolean vaoDaEscada = false;
				for (int[] e : escadas) {
					vaoDaEscada |= dx == e[0] * 3 && dz == e[1] * 3;
				}
				if (vaoDaEscada || gradeArrancada && q.nextDouble() < 0.7) {
					continue;
				}
				v.por(cx + dx, 2, cz + dz, Math.abs(dz) == 3 ? Peca.GRADE_X : Math.abs(dx) == 3 ? Peca.GRADE_Z : Peca.GRADE_X);
			}
		}
		// o telhado em pirâmide: o anel de 3 (o octógono) em y 5, o de 2 em y 6, o de 1 e o meio em y 7, e o pináculo em 8 onde cabe (o Volume
		// da praça tem 8 de alto: o coreto cabe nele, e o Volume não muda de tamanho)
		if (estado != EstadoDoCoreto.SEM_TELHADO) {
			// o forro de tábuas (y 5, por dentro da beira) e o miolo do telhado (y 6, por dentro do anel de 2): cada fiada assenta na de baixo
			for (int dx = -2; dx <= 2; dx++) {
				for (int dz = -2; dz <= 2; dz++) {
					boolean forro = noOctogono(dx, dz) && !naBeira(dx, dz);
					boolean miolo = Math.max(Math.abs(dx), Math.abs(dz)) <= 1;
					boolean tirado = estado == EstadoDoCoreto.MEIO_DESABADO && caido(ladoCaido, dx, dz)
							|| estado == EstadoDoCoreto.FALTANDO_COLUNAS && pertoDasQueCairam(semColuna, vertices, dx, dz, 3);
					if (forro && !tirado) {
						v.por(cx + dx, 5, cz + dz, Peca.TABUAS_NO_FURO);
					}
					if (miolo && !tirado) {
						v.por(cx + dx, 6, cz + dz, Peca.TABUAS_NO_FURO);
					}
				}
			}
			for (int r = 3; r >= 0; r--) {
				int y = Math.min(7, 8 - r);
				for (int dx = -r; dx <= r; dx++) {
					for (int dz = -r; dz <= r; dz++) {
						boolean naRoda = r == 3 ? naBeira(dx, dz) : Math.max(Math.abs(dx), Math.abs(dz)) == r;
						if (!naRoda) {
							continue;
						}
						if (estado == EstadoDoCoreto.MEIO_DESABADO && caido(ladoCaido, dx, dz)) {
							continue;
						}
						if (estado == EstadoDoCoreto.FALTANDO_COLUNAS && pertoDasQueCairam(semColuna, vertices, dx, dz, r)) {
							continue;
						}
						if (estado == EstadoDoCoreto.INTEIRO && r > 0 && q.nextDouble() < 0.10) {
							continue;
						}
						v.por(cx + dx, y, cz + dz, chapa ? Peca.CHAPA : telha(dx, dz, r));
					}
				}
			}
			if (estado != EstadoDoCoreto.MEIO_DESABADO || !caido(ladoCaido, 0, 0)) {
				v.por(cx, 8, cz, Peca.VERGALHAO);
			}
		}
		// o que caiu do telhado: as telhas e o entulho no piso do coreto e no chão do lado que caiu
		if (estado == EstadoDoCoreto.SEM_TELHADO || estado == EstadoDoCoreto.MEIO_DESABADO || estado == EstadoDoCoreto.FALTANDO_COLUNAS) {
			for (int dx = -4; dx <= 4; dx++) {
				for (int dz = -4; dz <= 4; dz++) {
					boolean dentro = noOctogono(dx, dz) && !naBeira(dx, dz);
					boolean fora = !noOctogono(dx, dz) && Math.abs(dx) <= 4 && Math.abs(dz) <= 4;
					boolean doLado = estado == EstadoDoCoreto.SEM_TELHADO || estado == EstadoDoCoreto.MEIO_DESABADO && caido(ladoCaido, dx, dz)
							|| estado == EstadoDoCoreto.FALTANDO_COLUNAS && pertoDasQueCairam(semColuna, vertices, dx, dz, 3);
					if (!doLado) {
						continue;
					}
					if (dentro && q.nextDouble() < 0.5) {
						v.por(cx + dx, 2, cz + dz, chapa ? (q.nextBoolean() ? Peca.CHAPA : Peca.ENTULHO_LAJE) : (q.nextDouble() < 0.6 ? Peca.TELHA_LAJE : Peca.ENTULHO_LAJE));
					} else if (fora && estado != EstadoDoCoreto.SEM_TELHADO && q.nextDouble() < 0.3 && !v.em(cx + dx, 1, cz + dz).solida()) {
						v.por(cx + dx, 1, cz + dz, q.nextBoolean() ? Peca.TELHA_LAJE : Peca.ENTULHO_LAJE);
					}
				}
			}
		}
	}

	private static int[] meioDoLado(int lado) {
		return switch (lado) {
			case 0 -> new int[] {0, -1};
			case 1 -> new int[] {1, 0};
			case 2 -> new int[] {0, 1};
			default -> new int[] {-1, 0};
		};
	}

	/** A metade do lado que caiu (o meio desabado). */
	private static boolean caido(int lado, int dx, int dz) {
		return switch (lado) {
			case 0 -> dz < 0;
			case 1 -> dx > 0;
			case 2 -> dz > 0;
			default -> dx < 0;
		};
	}

	private static boolean pertoDasQueCairam(java.util.Set<Integer> semColuna, int[][] vertices, int dx, int dz, int r) {
		for (int k : semColuna) {
			double d = Math.hypot(dx - vertices[k][0], dz - vertices[k][1]);
			if (d <= 2.2 && r >= 2) {
				return true;
			}
		}
		return false;
	}

	/** A telha da roda r do telhado em pirâmide: a escada de telha virada para o meio (o alto para dentro), a laje nos cantos, a inteira no meio. */
	private static Peca telha(int dx, int dz, int r) {
		if (r == 0) {
			return Peca.TELHA;
		}
		boolean canto = Math.abs(dx) == Math.abs(dz) || r == 3 && Math.abs(dx) + Math.abs(dz) == 5 && Math.abs(dx) != 3 && Math.abs(dz) != 3;
		if (canto) {
			return Peca.TELHA_LAJE;
		}
		if (Math.abs(dz) == r) {
			return dz < 0 ? Peca.TELHA_S : Peca.TELHA_N;
		}
		return dx < 0 ? Peca.TELHA_L : Peca.TELHA_O;
	}

	// ============================================================================================ os cartazes (no fim do projetar)
	/** Os tipos com muro ou fachada cega onde o lambe-lambe cola (o muro, as casas, os prédios, a loja, o galpão, o esqueleto). */
	static boolean colaCartaz(Predio.Tipo t) {
		return switch (t) {
			case MURO, CASA, SOBRADO, EDIFICIO, LOJA, OFICINA, GALPAO, ESQUELETO, ESCOLA, MERCADO -> true;
			default -> false;
		};
	}

	/** A face onde o cartaz cola: a parede (wx, y, wz) e a célula de ar de fora (ox, y, oz), o rumo para fora. */
	record Face(int wx, int y, int wz, int ox, int oz, int rumo) {
	}

	/**
	 * Os CARTAZES do prédio, no fim do projetar (depois do estrago): as faces cegas no térreo (y 1 e 2), com a célula de fora ao ar e
	 * nada sólido em cima dela no Volume, longe (2) de uma janela, de uma porta ou de uma grade na mesma parede. O prédio tem 1 grupo com a
	 * chance 1 − e^(−n / 60) (n: as faces; ⚑ "1 grupo a cada 40 a 80 blocos de muro"), às vezes 2; o grupo é solitário (35%) ou de 3 a 8.
	 */
	static void cartazes(Volume v, Predio p) {
		if (!RegraDa3R.ativa() || !colaCartaz(p.tipo())) {
			return;
		}
		List<Face> faces = new ArrayList<>();
		for (int y = 1; y <= 2; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (!parede(v.em(x, y, z), p.tipo())) {
						continue;
					}
					for (int rumo = 0; rumo < 4; rumo++) {
						int ox = x + (rumo == 1 ? 1 : rumo == 3 ? -1 : 0);
						int oz = z + (rumo == 2 ? 1 : rumo == 0 ? -1 : 0);
						if (v.dentro(ox, y, oz) && aoAr(v, ox, y, oz) && cega(v, x, y, z, rumo) && (y == 1 || !v.em(x, 1, z).equals(Peca.AR))) {
							faces.add(new Face(x, y, z, ox, oz, rumo));
						}
					}
				}
			}
		}
		if (faces.isEmpty()) {
			return;
		}
		double por = p.tipo() == Predio.Tipo.MURO ? 80.0 : p.tipo() == Predio.Tipo.CASA || p.tipo() == Predio.Tipo.SOBRADO ? 22.0 : 60.0;
		double lambda = Math.min(0.9, faces.size() / por);
		int grupos = dado(p.semente(), 0, C_CARTAZ) < 1 - Math.exp(-lambda) ? 1 + (dado(p.semente(), 1, C_CARTAZ) < 0.25 * lambda ? 1 : 0) : 0;
		java.util.Set<Long> usadas = new java.util.HashSet<>();
		for (int g = 0; g < grupos; g++) {
			Face f = faces.get((int) (dado(p.semente(), 10 + g, C_POSICAO) * faces.size()));
			boolean solitario = dado(p.semente(), 20 + g, C_CARTAZ) < 0.35;
			int tamanho = solitario ? 1 : 3 + (int) (dado(p.semente(), 30 + g, C_CARTAZ) * 6);
			int imagemA = (int) (dado(p.semente(), 40 + g, C_IMAGEM) * BlocosDaRua3R.IMAGENS_DO_PAINEL);
			int imagemB = dado(p.semente(), 50 + g, C_IMAGEM) < 0.5 ? imagemA : (int) (dado(p.semente(), 60 + g, C_IMAGEM) * BlocosDaRua3R.IMAGENS_DO_PAINEL);
			int postos = 0;
			for (Face o : faces) {
				if (postos >= tamanho) {
					break;
				}
				// o grupo: as faces da mesma parede e do mesmo rumo, a até 4 da escolhida
				if (o.rumo() != f.rumo() || Math.abs(o.wx() - f.wx()) + Math.abs(o.wz() - f.wz()) > (solitario ? 0 : 4)
						|| (o.rumo() % 2 == 0 ? o.wz() != f.wz() : o.wx() != f.wx())) {
					continue;
				}
				long k = ((long) o.ox() << 40) ^ ((long) o.y() << 20) ^ o.oz();
				if (!usadas.add(k)) {
					continue;
				}
				int imagem = (o.wx() + o.wz() + o.y()) % 2 == 0 ? imagemA : imagemB;
				v.colar(o.ox(), o.y(), o.oz(), o.rumo(), imagem | formaDoCartaz(p.semente(), o.ox(), o.y(), o.oz()) << 5);
				postos++;
			}
		}
	}

	/** A forma do cartaz pela altura (o rasgado é o da altura da mão, o y 1) e pela posição. */
	static int formaDoCartaz(long semente, int x, int y, int z) {
		double u = dado(semente, posicao(x, y, z), C_CARTAZ + 1);
		if (y <= 1) {
			return u < 0.42 ? BlocosDaRua3R.CARTAZ_RASGADO : u < 0.62 ? BlocosDaRua3R.CARTAZ_CAMADAS : u < 0.82 ? BlocosDaRua3R.CARTAZ_INTEIRO
					: u < 0.94 ? BlocosDaRua3R.CARTAZ_DESBOTADO : BlocosDaRua3R.CARTAZ_ENRUGADO;
		}
		return u < 0.32 ? BlocosDaRua3R.CARTAZ_INTEIRO : u < 0.47 ? BlocosDaRua3R.CARTAZ_GIRADO : u < 0.62 ? BlocosDaRua3R.CARTAZ_CAMADAS
				: u < 0.84 ? BlocosDaRua3R.CARTAZ_DESBOTADO : BlocosDaRua3R.CARTAZ_ENRUGADO;
	}

	private static boolean parede(Peca peca, Predio.Tipo tipo) {
		return switch (peca) {
			case PAREDE, PAREDE_GASTA, BASE, CONCRETO, PEDRA_MURO -> true;
			case PILAR -> tipo == Predio.Tipo.ESQUELETO || tipo == Predio.Tipo.MURO;
			default -> false;
		};
	}

	/** A célula está ao ar: vazia e sem nada sólido em cima dela no desenho (fora do prédio, não debaixo de uma laje ou de um beiral). */
	private static boolean aoAr(Volume v, int x, int y, int z) {
		for (int yy = y; yy < v.altura; yy++) {
			if (v.em(x, yy, z).solida()) {
				return false;
			}
		}
		return true;
	}

	/** A parede de (x, y, z) é cega na face 'rumo': nenhuma janela, porta ou grade na mesma parede a até 2 de lado, do térreo ao y 3. */
	private static boolean cega(Volume v, int x, int y, int z, int rumo) {
		boolean emX = rumo % 2 == 0;
		for (int d = -2; d <= 2; d++) {
			int px = emX ? x + d : x;
			int pz = emX ? z : z + d;
			for (int yy = 1; yy <= 3; yy++) {
				Peca e = v.em(px, yy, pz);
				if (e == Peca.VIDRO_X || e == Peca.VIDRO_Z || e == Peca.VIDRO_QUEBRADO_X || e == Peca.VIDRO_QUEBRADO_Z || e == Peca.GRADE_X
						|| e == Peca.GRADE_Z || e == Peca.VIDRO_FUME || e == Peca.PORTAO || e == Peca.ALAMBRADO) {
					return false;
				}
			}
			// a porta: o vão (o ar) na linha da parede, com parede dos dois lados da linha
			if (d != 0 && v.em(px, 1, pz) == Peca.AR && v.em(px, 2, pz) == Peca.AR && parede(v.em(px, 3, pz), Predio.Tipo.CASA)) {
				return false;
			}
		}
		return true;
	}

	// ============================================================================================ a Construcao (as peças da 3R no mundo)
	/** É peça da 3R (a Construcao pede o estado pela posição)? */
	static boolean minha(Peca peca) {
		return peca.ordinal() >= Peca.ANDAIME.ordinal() && peca.ordinal() <= Peca.POSTE_DA_PLACA_DEITADO.ordinal();
	}

	/** O bloco do jogo da peça da 3R na célula (lx, ly, lz) do desenho do prédio p, na coluna (x, z) do mundo. */
	static BlockState estado(Volume v, int lx, int ly, int lz, Peca peca, int rumo, Predio p, int x, int y, int z) {
		Direction frente = switch (rumo & 3) {
			case 1 -> Direction.EAST;
			case 2 -> Direction.SOUTH;
			case 3 -> Direction.WEST;
			default -> Direction.NORTH;
		};
		return switch (peca) {
			case ANDAIME, ANDAIME_TELA, ANDAIME_TIRAS, ANDAIME_FURADA -> {
				int tela = peca == Peca.ANDAIME_TELA ? BlocosDaRua3R.TELA_INTEIRA : peca == Peca.ANDAIME_TIRAS ? BlocosDaRua3R.TELA_TIRAS
						: peca == Peca.ANDAIME_FURADA ? BlocosDaRua3R.TELA_FURADA : BlocosDaRua3R.SEM_TELA;
				// o tubo de pé de 2 em 2 ao longo do andaime e nas duas pontas; a prancha a cada 2 de altura
				boolean emX = (rumo & 1) == 0;
				int ao = emX ? lx : lz;
				int[] lado = emX ? new int[] {1, 0} : new int[] {0, 1};
				boolean ponta = !andaime(v.em(lx - lado[0], ly, lz - lado[1])) || !andaime(v.em(lx + lado[0], ly, lz + lado[1]));
				yield BlocosDaRua3R.ANDAIME.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
						.setValue(BlocosDaRua3R.TUBO, ao % 2 == 0 || ponta).setValue(BlocosDaRua3R.PRANCHA, ly >= 2 && ly % 2 == 0)
						.setValue(BlocosDaRua3R.TELA, tela).setValue(BlocosDaRua3R.COR_3, corDaTela(p.semente()));
			}
			case ANDAIME_TUBOS_NO_CHAO, ANDAIME_PRANCHAS_NO_CHAO, ANDAIME_TELA_EMBOLADA -> BlocosDaRua3R.ANDAIME_CAIDO.defaultBlockState()
					.setValue(HorizontalDirectionalBlock.FACING, Direction.from2DDataValue((int) (dado(p.semente(), posicao(x, y, z), C_POSICAO) * 4)))
					.setValue(BlocosDaRua3R.FORMA_3, peca.ordinal() - Peca.ANDAIME_TUBOS_NO_CHAO.ordinal())
					.setValue(BlocosDaRua3R.COR_3, corDaTela(p.semente()));
			case TAPUME, TAPUME_CIMA -> BlocosDaRua3R.TAPUME.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
					.setValue(BlocosDaRua.CIMA, peca == Peca.TAPUME_CIMA).setValue(BlocosDaRua3R.MATERIAL_3, materialDoTapume(p.semente()))
					.setValue(BlocosDaRua3R.ESTADO_2, dado(p.semente(), posicao(x, 0, z), C_TAPUME + 7) < 0.12 ? 1 : 0)
					.setValue(BlocosDaRua3R.CARTAZ_NO_TAPUME, cartazNoTapume(p.semente(), x, z));
			case CORETO_COLUNA, CORETO_CAPITEL, CORETO_TOCO -> BlocosDaRua3R.COLUNA_DO_CORETO.defaultBlockState()
					.setValue(BlocosDaRua3R.FORMA_3, peca == Peca.CORETO_COLUNA ? BlocosDaRua3R.COLUNA : peca == Peca.CORETO_CAPITEL
							? BlocosDaRua3R.CAPITEL : BlocosDaRua3R.TOCO)
					.setValue(BlocosDaRua3R.COR_3, corDoCoreto(p.semente()));
			case CORETO_PISO -> {
				// o ladrilho hidráulico (60%: um dos 12, o mesmo no coreto inteiro) ou a pedra portuguesa (40%)
				double u = dado(p.semente(), 0, C_PISO);
				int material = u < 0.6 ? (int) (dado(p.semente(), 1, C_PISO) * 12) : u < 0.8 ? CalcadaDosLotes.PEDRA_ONDAS : CalcadaDosLotes.PEDRA_GEOMETRICA;
				double ud = dado(p.semente(), posicao(x, y, z), C_PISO + 1);
				yield CalcadaDosLotes.bloco(BlocosRuinas.CALCADA.defaultBlockState(), material, ud < 0.6 ? 0 : ud < 0.8 ? 1 : ud < 0.93 ? 2 : 3);
			}
			case PNEU_PLACA, POSTE_DA_PLACA, PNEU_PLACA_CAIDO, POSTE_DA_PLACA_DEITADO -> BlocosDaRua3R.PNEU_PLACA.defaultBlockState()
					.setValue(HorizontalDirectionalBlock.FACING, frente).setValue(BlocosDaRua3R.FORMA_4, peca.ordinal() - Peca.PNEU_PLACA.ordinal());
			default -> BlocosRuinas.ENTULHO.defaultBlockState();
		};
	}

	private static boolean andaime(Peca peca) {
		return peca == Peca.ANDAIME || peca == Peca.ANDAIME_TELA || peca == Peca.ANDAIME_TIRAS || peca == Peca.ANDAIME_FURADA;
	}

	/** O cartaz colado (a lista à parte do Volume) no estado do bloco: a imagem, a forma e a frente (para fora da parede). */
	static BlockState cartaz(Volume.Marca c) {
		Direction frente = switch (c.rumo() & 3) {
			case 1 -> Direction.EAST;
			case 2 -> Direction.SOUTH;
			case 3 -> Direction.WEST;
			default -> Direction.NORTH;
		};
		return BlocosDaRua3R.CARTAZ_COLADO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
				.setValue(BlocosDaRua3R.IMAGEM, c.valor() & 31).setValue(BlocosDaRua3R.FORMA_6, c.valor() >> 5 & 7);
	}

	// ============================================================================================ o X da fita na porta da delegacia
	/** A delegacia tem a porta lacrada com o X da fita (10%; ⚑ a ficha)? */
	public static boolean portaLacrada(Predio p) {
		return RegraDa3R.ativa() && p.tipo() == Predio.Tipo.DELEGACIA && dado(p.semente(), 0, C_FITA) < 0.10;
	}

	/**
	 * O X na porta (a marca PORTA do desenho: a célula de baixo da folha da esquerda de quem olha a porta de fora, o rumo para fora): o nó dos
	 * fios no alto da folha da esquerda guarda as duas fitas, e o de baixo da folha da direita é a ponta de lá (o cliente confere). Cada nó
	 * entra na coluna dele (a porta pode cruzar a beira do chunk).
	 */
	static void fitaNaPorta(WorldGenLevel level, BlockPos.MutableBlockPos pos, Predio p, Volume v, int lx, int lz, int x, int z) {
		if (!portaLacrada(p)) {
			return;
		}
		for (Volume.Marca m : v.marcas()) {
			if (m.tipo() != Volume.PORTA) {
				continue;
			}
			int rumo = m.rumo() & 3;
			// a marca é a folha do oeste do desenho (o rumo para fora); a outra folha fica um passo para o lado (o leste do desenho girado)
			int[] fora = com.devilsden.ruinas.estrada.Sinalizacao.passo(rumo);
			int[] lado = com.devilsden.ruinas.estrada.Sinalizacao.passo(rumo + 1);
			int ex = m.x();
			int ez = m.z();
			int[] outra = {ex + lado[0], ez + lado[1]};
			int y0 = p.piso() + m.y();
			double[] a = canto(p, ex, ez, outra[0], outra[1], fora, y0, true, false);
			double[] b = canto(p, ex, ez, outra[0], outra[1], fora, y0, false, true);
			double[] c = canto(p, ex, ez, outra[0], outra[1], fora, y0, false, false);
			double[] d = canto(p, ex, ez, outra[0], outra[1], fora, y0, true, true);
			boolean amarela = dado(p.semente(), 1, C_FITA) < 0.4;
			boolean desbotada = dado(p.semente(), 2, C_FITA) < 0.3;
			FichaDosFios.Material mat = amarela ? FichaDosFios.Material.FITA_AMARELA : FichaDosFios.Material.FITA_VERMELHA;
			int[] la = {p.x0() + outra[0], y0, p.z0() + outra[1]};
			if (lx == ex && lz == ez) {
				if (!level.getBlockState(pos.set(x, y0 + 1, z)).isAir()) {
					return;
				}
				level.setBlock(pos, BlocosDaEnergia.NO_DOS_FIOS.defaultBlockState(), 2);
				if (level.getBlockEntity(pos) instanceof FiosBlockEntity be) {
					List<FichaDosFios.Fio> fios = new ArrayList<>();
					fios.add(FichaDosFios.fita(a, b, mat, 0.01, desbotada, la).relativo(x, y0 + 1, z));
					fios.add(FichaDosFios.fita(c, d, mat, 0.01, desbotada, la).relativo(x, y0 + 1, z));
					be.guardar(fios);
				}
			} else if (lx == outra[0] && lz == outra[1] && level.getBlockState(pos.set(x, y0, z)).isAir()) {
				level.setBlock(pos, BlocosDaEnergia.NO_DOS_FIOS.defaultBlockState(), 2);
			}
		}
	}

	/**
	 * Um canto do vão da porta (as duas folhas: a da marca e a 'outra'), no mundo, na face de fora: o lado da marca ou o da outra, o alto ou o
	 * baixo.
	 */
	private static double[] canto(Predio p, int mx, int mz, int ox, int oz, int[] fora, int y0, boolean daMarca, boolean alto) {
		double cx = (daMarca ? mx : ox) + 0.5;
		double cz = (daMarca ? mz : oz) + 0.5;
		// o canto de fora da folha: meio bloco para fora da porta e meio bloco para o lado de fora do vão
		double sx = (daMarca ? mx - ox : ox - mx) * 0.45;
		double sz = (daMarca ? mz - oz : oz - mz) * 0.45;
		return new double[] {p.x0() + cx + sx + fora[0] * 0.52, y0 + (alto ? 1.85 : 0.15), p.z0() + cz + sz + fora[1] * 0.52};
	}

	// ============================================================================================ as contagens (os testes e o /dd)
	/** As peças da 3R no desenho (o teste da prova do limite): as células com peça da 3R. */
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
}
