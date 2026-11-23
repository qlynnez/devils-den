package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.BlocosDaRua3R;
import com.devilsden.ruinas.bloco.DefensaBlockEntity;
import com.devilsden.ruinas.cidade.RegraDa3R;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A DEFENSA METÁLICA (o guard-rail; a decoração parte 3, a onda 3, a frente 3R, 31/10/2026; a lista §3.17, LA 17; ⚑ os números são proposta
 * do agente, para o dono julgar nas fotos): no acostamento da rodovia, um bloco acima dele, onde a rodovia é PONTE (no lugar da mureta: 80%
 * das pontes), ATERRO ALTO (o asfalto a 3 ou mais do chão: 60%) ou CURVA fechada (a direção virando mais de 25 graus em 40 blocos: 15%), em
 * pedaços de 64 ao longo da estação (o sal próprio, os canais 2460 a 2469); nenhum bloco da pista muda, e nenhum laço pergunta a outros
 * trechos. O estado em pedaços de 8: inteira; AMASSADA para fora (8%: a cena do carro batido nela é do Carros, pelo contrato amassadas);
 * ARRANCADA (6%: de 2 a 6 faltando, os postes que sobraram e um pedaço pendurado na encosta); a LÂMINA NO CHÃO com os postes de pé (5%);
 * os POSTES TORTOS (5%); a ferrugem forte em 25% dos pedaços de 64.
 * <p>
 * A DEFENSA CONTÍNUA (a frente B3 dos ajustes da Alpha, 22/11/2026; o dono: "os guard rails [...] são blocos que não se conectam"): a
 * linha é a do TracadoDaDefensa (a paralela a borda − 0,5, um bloco por pedaço, sem escada: conta pura, as juntas iguais pelos dois
 * vizinhos); a existência é a do pedaço pelo chão do mundo da coluna dona (o que a Estrada lê: a ponte da ravina e da cratera conta); o
 * bloco leva o estado contínuo (o modelo vazio) e a FICHA no block entity, e o cliente desenha a lâmina de junta a junta, na altura
 * contínua (sem o degrau nas subidas), com a ponta decidida pelo vizinho que está (CONTINUA; sem ele, a PONTA descendo ao chão ou o
 * CORTE) e um poste a cada 2 pedaços (o DesenhoDaDefensa). A mureta e o poste de luz perguntam pela mesma regra, com o chão deles.
 */
public final class Defensas {
	/** O sal da defensa (os canais 2460 a 2469). */
	public static final long SAL_DA_DEFENSA = 0xDEFE_45A0_0003_2460L;
	static final long C_TEM = 2460, C_ESTADO = 2461, C_ARRANCADA = 2462, C_FERRUGEM = 2463;
	public static final double NA_PONTE = 0.80, NO_ATERRO = 0.60, NA_CURVA = 0.15;
	/** O aterro alto: o asfalto a isto ou mais acima do chão. */
	public static final int ATERRO_ALTO = 3;

	public enum Onde { PONTE, ATERRO, CURVA }

	/** As amassadas de cada trecho, guardadas no Rodovias (o sitioDaVariacao), e não num mapa estático que só cresce. */
	static final class Amassadas {
		final Map<Long, List<double[]>> porTrecho = new ConcurrentHashMap<>();
	}

	private Defensas() {
	}

	static double dado(long semente, long k, long canal) {
		long h = Povoados.mistura(semente ^ SAL_DA_DEFENSA ^ Povoados.mistura(k * 0x9E3779B97F4A7C15L ^ canal * 0xC2B2AE3D27D4EB4FL));
		return (h >>> 11) * 0x1.0p-53;
	}

	/** A rodovia faz curva fechada na estação s (a direção a 20 para trás e a 20 para a frente, mais de 25 graus)? */
	static boolean curva(Trecho t, double s) {
		double[] a = Povoados.direcaoNaEstacao(t, Math.max(0, s - 20));
		double[] b = Povoados.direcaoNaEstacao(t, Math.min(t.comprimento(), s + 20));
		return a[0] * b[0] + a[1] * b[1] < Math.cos(Math.toRadians(25));
	}

	/** Onde (a ponte, o aterro, a curva) a rodovia pede a defensa nesta coluna (o asfalto h e o chão), ou null. */
	public static Onde onde(Trecho t, double s, int h, int chao, boolean ponte) {
		if (ponte) {
			return Onde.PONTE;
		}
		if (h - chao >= ATERRO_ALTO) {
			return Onde.ATERRO;
		}
		return curva(t, s) ? Onde.CURVA : null;
	}

	/** O pedaço de 64 (o lado conta) tem a defensa, pelo onde? */
	public static boolean temNoPedaco(Trecho t, double s, int lado, Onde onde) {
		long seg = (long) Math.floor(s / 64);
		double chance = onde == Onde.PONTE ? NA_PONTE : onde == Onde.ATERRO ? NO_ATERRO : NA_CURVA;
		return dado(t.semente(), seg * 2 + (lado > 0 ? 1 : 0), C_TEM) < chance;
	}

	/** A forma da defensa na estação s do lado (o estado do pedaço de 8); -1: falta (a arrancada). */
	public static int forma(Trecho t, double s, int lado) {
		long sub = (long) Math.floor(s / 8);
		long k = sub * 2 + (lado > 0 ? 1 : 0);
		double u = dado(t.semente(), k, C_ESTADO);
		if (u < 0.08) {
			return BlocosDaRua3R.DEFENSA_AMASSADA;
		}
		if (u < 0.14) {
			int n = 2 + (int) (dado(t.semente(), k, C_ARRANCADA) * 5);
			int o = (int) (dado(t.semente(), k, C_ARRANCADA + 100) * (8 - n + 1));
			int st = (int) Math.floor(s) - (int) (sub * 8);
			if (st >= o && st < o + n) {
				if (st == o + n / 2) {
					return BlocosDaRua3R.PENDURADA;
				}
				return dado(t.semente(), (long) Math.floor(s) * 2 + (lado > 0 ? 1 : 0), C_ARRANCADA + 200) < 0.45 ? BlocosDaRua3R.SO_O_POSTE : -1;
			}
			return BlocosDaRua3R.DEFENSA_INTEIRA;
		}
		if (u < 0.19) {
			return BlocosDaRua3R.LAMINA_NO_CHAO;
		}
		if (u < 0.24) {
			return BlocosDaRua3R.POSTE_TORTO;
		}
		return BlocosDaRua3R.DEFENSA_INTEIRA;
	}

	// ============================================================================ a defensa contínua (a frente B3 dos ajustes, 22/11/2026)
	/** O NÍVEL da lâmina: o greide contínuo mais isto (a pista com a laje, a ±4 px: o meio-bloco do asfalto em h + 1 ou h + 1,5). */
	public static final double NIVEL = 0.75;

	/** A defensa de uma coluna: o estado do bloco (o contínuo) e a ficha do block entity. */
	public record Defensa(BlockState estado, FichaDaDefensa ficha) {
	}

	/** O que a conta diz de um pedaço da linha: a forma (−1: nenhum bloco) e se a defensa está no PROJETO ali. */
	record Situacao(int forma, boolean projeto) {
	}

	/**
	 * A situação do pedaço pelo CHÃO DA COLUNA QUE PERGUNTA (o h, o chão e a ponte que a Estrada leu do mundo nela: a ravina, o cânion e a
	 * cratera, que o chão cru do greide não vê, fazem a ponte). A revisão da junção 30 (22/11/2026): antes, a conta pura pelo chão cru tirava
	 * a defensa das pontes de carver e media o getBaseHeight (~2 ms) em toda coluna dona. A estação é a do meio do pedaço; fora da faixa de
	 * 8 a comprimento − 8 e na cidade da ponta, nada; a pista destruída, o pedaço sem dono e a arrancada não têm bloco.
	 */
	static Situacao situacao(Rodovias r, Trecho t, int lado, TracadoDaDefensa.Pedaco p, int h, int chao, boolean ponte) {
		double s = p.estacao();
		if (s < 8 || s > t.comprimento() - 8 || naCidadeDaPonta(t, p.meioX(), p.meioZ())) {
			return new Situacao(-1, false);
		}
		if (r.desgaste().destruido(t, s)) {
			return new Situacao(-1, true);
		}
		Onde onde = onde(t, s, h, chao, ponte);
		if (onde == null || !temNoPedaco(t, s, lado, onde)) {
			return new Situacao(-1, false);
		}
		if (!p.temDono()) {
			return new Situacao(-1, true);
		}
		return new Situacao(forma(t, s, lado), true);
	}

	/**
	 * O fim PADRÃO da ponta que dá para o vizinho, o que vale quando o bloco dele não está no mundo (o cliente decide pelo vizinho que está:
	 * o DesenhoDaDefensa.fim): o CORTE se o vizinho é estrago pela conta pura (a arrancada que falta, a pista destruída); a PONTA se não (o
	 * trecho acaba: o chão do vizinho não pediu a defensa, ou ele é de outra estrada). Não lê o chão do vizinho: o chunk dele pode nem existir.
	 */
	static int fimSemVizinho(Rodovias r, Trecho t, int lado, TracadoDaDefensa.Pedaco q) {
		double s = q.estacao();
		if (s >= 8 && s <= t.comprimento() - 8 && !naCidadeDaPonta(t, q.meioX(), q.meioZ())
				&& (r.desgaste().destruido(t, s) || forma(t, s, lado) < 0)) {
			return FichaDaDefensa.CORTE;
		}
		return FichaDaDefensa.PONTA;
	}

	/**
	 * O AMASSADO na estação s do lado (px para fora e para baixo): a amassada (o pedaço de 8 da forma 1, até 3 e 2 px) e o poste torto (a 3,
	 * até 1,5 e 3 px) como um afundamento contínuo, o seno do pedaço de 8 (zero nas bordas dele): as duas pontas de uma emenda no mesmo.
	 */
	public static float[] amassado(Trecho t, double s, int lado) {
		long sub = (long) Math.floor(s / 8);
		double u = dado(t.semente(), sub * 2 + (lado > 0 ? 1 : 0), C_ESTADO);
		double w = Math.sin(Math.PI * (s - sub * 8) / 8);
		if (u < 0.08) {
			return new float[] {(float) (3 * w), (float) (2 * w)};
		}
		if (u >= 0.19 && u < 0.24) {
			return new float[] {(float) (1.5 * w), (float) (3 * w)};
		}
		return new float[] {0, 0};
	}

	/** A coluna está no acostamento de uma rodovia (|lado| em [borda − 1, borda)), com a regra da 3R? O lado dela (±1), ou 0. */
	private static int ladoDoAcostamento(Estrada.Coluna c) {
		Trecho t = c.trecho();
		if (!RegraDa3R.ativa() || t.rua() || t.ferrovia()) {
			return 0;
		}
		double a = Math.abs(c.lado());
		if (a < t.via().borda - 1 || a >= t.via().borda) {
			return 0;
		}
		return c.lado() >= 0 ? 1 : -1;
	}

	/**
	 * A defensa da coluna da Estrada (o trecho, a estação e o lado da coluna (x, z); o asfalto h: o bloco vai em h + 1; o chão e a ponte que
	 * a Estrada leu do mundo nela), ou null: só no acostamento de rodovia, só na coluna DONA de um pedaço da linha (o TracadoDaDefensa: um
	 * bloco por pedaço, sem escada) e só onde o chão dela pede a defensa. A ficha não lê o vizinho: a ponta é decidida no cliente.
	 */
	public static Defensa naColuna(Rodovias r, Estrada.Coluna c, int x, int z, int h, int chao, boolean ponte) {
		Conta k = contaNaColuna(r, c, x, z, h, chao, ponte);
		return k == null ? null : new Defensa(estado(c.trecho(), k.estacao(), k.lado(), k.forma()).setValue(BlocosDaRua3R.CONTINUA, true), k.ficha());
	}

	/** A conta da defensa de um pedaço, sem o bloco (o teste não sobe o registro do jogo): a forma, a ficha, a estação e o lado. */
	record Conta(int forma, FichaDaDefensa ficha, double estacao, int lado) {
	}

	/** A conta do naColuna (sem o bloco), ou null. */
	static Conta contaNaColuna(Rodovias r, Estrada.Coluna c, int x, int z, int h, int chao, boolean ponte) {
		int lado = ladoDoAcostamento(c);
		if (lado == 0) {
			return null;
		}
		TracadoDaDefensa.Vizinhanca v = TracadoDaDefensa.doDono(c.trecho(), lado, x, z, c.estacao());
		return v == null ? null : conta(r, c.trecho(), lado, v, x, z, h, chao, ponte);
	}

	/**
	 * A conta do pedaço da vizinhança no bloco (x, h + 1, z), pelo chão da coluna, ou null (nenhum bloco). A ficha: as juntas e o meio
	 * relativos ao bloco, o nível contínuo, a normal para a pista, o amassado, o fim PADRÃO de cada ponta (o cliente troca pela CONTINUA
	 * quando o vizinho está), os donos dos vizinhos e o poste (a faixa par e o da troca).
	 */
	static Conta conta(Rodovias r, Trecho t, int lado, TracadoDaDefensa.Vizinhanca v, int x, int z, int h, int chao, boolean ponte) {
		TracadoDaDefensa.Pedaco p = v.pedaco();
		Situacao eu = situacao(r, t, lado, p, h, chao, ponte);
		if (eu.forma() < 0) {
			return null;
		}
		int forma = eu.forma();
		boolean dePe = DesenhoDaDefensa.dePe(forma);
		TracadoDaDefensa.Junta ja = p.a();
		TracadoDaDefensa.Junta jb = p.b();
		float[] zero = {0, 0};
		float[] da = dePe ? amassado(t, ja.s(), lado) : zero;
		float[] dm = dePe ? amassado(t, p.estacao(), lado) : zero;
		float[] db = dePe ? amassado(t, jb.s(), lado) : zero;
		Greide g = r.greide();
		int y0 = h + 1;
		boolean poste = !p.comum() || (p.faixa() & 1) == 0;
		FichaDaDefensa f = new FichaDaDefensa((float) (ja.x() - x), (float) (g.altura(t, ja.s()) + NIVEL - y0), (float) (ja.z() - z),
				(float) (p.meioX() - x), (float) (g.altura(t, p.estacao()) + NIVEL - y0), (float) (p.meioZ() - z), (float) (jb.x() - x),
				(float) (g.altura(t, jb.s()) + NIVEL - y0), (float) (jb.z() - z), (float) (-lado * ja.nx()), (float) (-lado * ja.nz()),
				(float) (-lado * jb.nx()), (float) (-lado * jb.nz()), da[0], da[1], dm[0], dm[1], db[0], db[1], fimSemVizinho(r, t, lado, v.antes()),
				fimSemVizinho(r, t, lado, v.depois()), vizinho(r, t, v.antes(), x, z, h), vizinho(r, t, v.depois(), x, z, h), poste);
		return new Conta(forma, f, p.estacao(), lado);
	}

	/** O bloco dono do pedaço vizinho relativo a (x, h, z) (o h dele pela estação da coluna, a conta da Estrada), ou o SEM. */
	private static int vizinho(Rodovias r, Trecho t, TracadoDaDefensa.Pedaco q, int x, int z, int h) {
		if (!q.temDono()) {
			return FichaDaDefensa.SEM;
		}
		int n = t.xs().length;
		Povoados.Posicao pos = Povoados.posicao(t, q.donoX() + 0.5, q.donoZ() + 0.5, Math.max(0, q.a().segmento() - 2),
				Math.min(n - 1, q.b().segmento() + 3));
		int hq = pos == null ? h : (int) Math.floor(r.greide().altura(t, pos.estacao()));
		return FichaDaDefensa.vizinho(q.donoX() - x, hq - h, q.donoZ() - z);
	}

	/** Põe a defensa no lugar (o bloco e a ficha no block entity dele). */
	public static void por(LevelAccessor level, BlockPos pos, Defensa d) {
		level.setBlock(pos, d.estado(), 2);
		if (level.getBlockEntity(pos) instanceof DefensaBlockEntity be) {
			be.guardar(d.ficha());
		}
	}

	/**
	 * A coluna do acostamento na PONTE que não é a dona (o naColuna deu null) fica SEM A MURETA quando o pedaço da linha que passa por ela
	 * tem o bloco da defensa pelo chão dela (a revisão da junção 30, 22/11/2026: a lâmina contínua passa por essa coluna, e o cubo de concreto
	 * da mureta ficava atravessado). Antes da B3, a defensa ia em toda coluna do acostamento do pedaço, e a mureta só nos pedaços sem ela.
	 */
	public static boolean semMureta(Rodovias r, Estrada.Coluna c, int x, int z, int h, int chao) {
		int lado = ladoDoAcostamento(c);
		if (lado == 0) {
			return false;
		}
		TracadoDaDefensa.Vizinhanca v = TracadoDaDefensa.daColuna(c.trecho(), lado, x, z, c.estacao());
		return v != null && situacao(r, c.trecho(), lado, v.pedaco(), h, chao, true).forma() >= 0;
	}

	/**
	 * O POSTE DE LUZ no trecho com a defensa (o pedido do integrador, §3.6: como hoje, some): o poste cujo pedaço da linha (o que passa pela
	 * coluna dele) tem o bloco da defensa pelo chão da coluna do poste (o h e o chão que a Estrada leu nela) não nasce; a lâmina contínua passa
	 * pela coluna vizinha do dono e o atravessaria. A conta dos postes e dos fios não muda.
	 */
	public static boolean tiraOPoste(Rodovias r, Trecho t, PostesDeLuz.Poste p, int h, int chao) {
		if (!RegraDa3R.ativa() || t.rua() || t.ferrovia()) {
			return false;
		}
		TracadoDaDefensa.Vizinhanca v = TracadoDaDefensa.daColuna(t, p.lado(), p.x(), p.z(), p.estacao());
		if (v == null) {
			v = TracadoDaDefensa.naEstacao(t, p.lado(), p.estacao());
		}
		return v != null && situacao(r, t, p.lado(), v.pedaco(), h, chao, Leito.ponte(h, chao)).forma() >= 0;
	}

	/** O estado do bloco: a frente e o ângulo fino para a pista, a forma, a ferrugem do pedaço de 64. */
	public static BlockState estado(Trecho t, double s, int lado, int forma) {
		double[] dir = Povoados.direcaoNaEstacao(t, s);
		// para a pista: o oposto da normal do lado (a normal é (-dirZ, dirX) do lado positivo)
		double vx = dir[1] * lado;
		double vz = -dir[0] * lado;
		double graus = Math.toDegrees(Math.atan2(vx, -vz));
		int k = Math.floorMod((int) Math.round(graus / 22.5), 16);
		int f = ((k + 2) / 4) & 3;
		int j = k - 4 * ((k + 2) / 4) + 2;
		Direction frente = switch (f) {
			case 1 -> Direction.EAST;
			case 2 -> Direction.SOUTH;
			case 3 -> Direction.WEST;
			default -> Direction.NORTH;
		};
		long seg = (long) Math.floor(s / 64);
		boolean ferrugem = dado(t.semente(), seg * 2 + (lado > 0 ? 1 : 0), C_FERRUGEM) < 0.25;
		return BlocosDaRua3R.DEFENSA_METALICA.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
				.setValue(BlocosDaRua3R.ANGULO, Math.max(0, Math.min(3, j))).setValue(BlocosDaRua3R.FORMA_7, forma)
				.setValue(BlocosDaRua3R.FERRUGEM_FORTE, ferrugem);
	}

	/**
	 * O ponto está dentro de uma das cidades das pontas do trecho (o raio e mais 40)? Lá o chão é o da terraplenagem e a coluna é da rua
	 * (a 7ª rodada de fotos achou a amassada da conta numa rua da metrópole, a 335 do centro): nem a defensa nem a cruz nascem.
	 */
	public static boolean naCidadeDaPonta(Trecho t, double x, double z) {
		return Math.hypot(x - t.a().x(), z - t.a().z()) < t.a().raio() + 40 || Math.hypot(x - t.b().x(), z - t.b().z()) < t.b().raio() + 40;
	}

	/**
	 * O CONTRATO amassadas (a 3R expõe, a 3C chama: o carro batido na defensa amassada, no molde do NoPoste): os pedaços amassados do trecho
	 * ({estação do meio, lado}) onde a defensa existe pela conta (o chão cru do greide no meio do pedaço: a ponte ou o aterro alto, ou a
	 * curva); guardados por trecho. O custo: uma medida do chão cru por pedaço amassado candidato (~8% dos pedaços de 8).
	 */
	public static List<double[]> amassadas(Rodovias r, Trecho t) {
		if (!RegraDa3R.ativa() || t.rua() || t.ferrovia()) {
			return List.of();
		}
		return r.sitioDaVariacao(Amassadas.class, x -> new Amassadas()).porTrecho.computeIfAbsent(t.semente(), k -> {
			List<double[]> l = new ArrayList<>();
			for (long sub = 1; (sub + 1) * 8 < t.comprimento() - 8; sub++) {
				for (int lado : new int[] {-1, 1}) {
					double s = sub * 8 + 4;
					if (forma(t, s, lado) != BlocosDaRua3R.DEFENSA_AMASSADA || r.desgaste().destruido(t, s)) {
						continue;
					}
					double[] w = Bloqueios.ponto(t, s, lado * (t.via().borda - 0.5));
					if (naCidadeDaPonta(t, w[0], w[1])) {
						continue;
					}
					int h = (int) Math.floor(r.greide().altura(t, s));
					int chao = (int) Math.floor(r.greide().chaoEm((int) Math.floor(w[0]), (int) Math.floor(w[1])));
					Onde onde = onde(t, s, h, chao, Leito.ponte(h, chao));
					if (onde != null && temNoPedaco(t, s, lado, onde)) {
						l.add(new double[] {s, lado});
					}
				}
			}
			return List.copyOf(l);
		});
	}
}
