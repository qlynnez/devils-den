package com.devilsden.ruinas.estrada;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.devilsden.ruinas.BlocosDa4R;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Linha;
import com.devilsden.ruinas.cidade.RegraDa4R;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Coluna;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Faixa;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Plano;
import com.devilsden.ruinas.povoado.Povoados;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A VIA DO METRÔ DA 4R (a decoração parte 3, a onda 4, a frente 4R, RU 27, 10/11/2026; ⚑ proposta do agente), depois do plano do chunk
 * (o ObrasDoMetro chama com o mesmo plano: nada se conta duas vezes), só no mundo (o plano do metrô não muda: as digitais dele ficam):
 * <ul>
 * <li>o TERCEIRO TRILHO na beira de fora da coroa de cada via (a coluna ao lado do trilho, do lado longe do meio da linha, no lugar do
 * lastro inclinado da beira): o estado por trecho de 16 (inteiro com a tábua 50%, sem a tábua, a tábua caída no lastro, torto) e ARRANCADO
 * nos trechos arrancados do metrô (os isoladores nus) e em 13% dos outros;</li>
 * <li>o SINAL DO TÚNEL na parede de fora, na altura dos olhos, na saída de cada estação e a cada 160 da linha: inteiro, com uma lente quebrada,
 * torto pendurado ou caído no chão, de 2 ou 3 lentes;</li>
 * <li>o CONTRATO autoDeLinha para a 4C (o AUTO_DE_LINHA parado no túnel): em 15% das metrópoles com metrô, uma via reta longe das estações.</li>
 * </ul>
 */
public final class Metro4R {
	static final long SAL = 0x0B3A_4E00_0004_2621L;
	/** O sinal a cada SINAL_A_CADA da linha; o auto de linha em AUTO_DE_LINHA das metrópoles com metrô (⚑ a ficha). */
	public static final int SINAL_A_CADA = 160;
	public static final double AUTO_DE_LINHA = 0.15;

	/** O CONTRATO autoDeLinha: a linha, a fileira s, o lado da via, a coluna (x, z), o y do trilho e o rumo da linha (0 norte-sul, 1 leste-oeste). */
	public record AutoDeLinha(int linha, int s, int lado, int x, int z, int y, int rumo) {
	}

	private static final Map<PlantaDoMetro, AutoDeLinha[]> AUTOS = new WeakHashMap<>();

	private Metro4R() {
	}

	static double dado(long semente, long k, long canal) {
		long h = Povoados.mistura(semente ^ SAL ^ Povoados.mistura(k * 0x9E3779B97F4A7C15L ^ canal * 0xC2B2AE3D27D4EB4FL));
		return (h >>> 11) * 0x1.0p-53;
	}

	/** A linha do metrô dona da coluna (x, z) de trilho: a que tem a fileira nela e o lado a até 8; null se nenhuma. */
	static Linha linhaDe(PlantaDoMetro m, int x, int z) {
		for (Linha l : m.linhas()) {
			int s = l.s(x, z);
			int lado = l.lado(x, z);
			if (s >= l.de() && s <= l.ate() && Math.abs(lado) <= 8 && lado != 0) {
				return l;
			}
		}
		return null;
	}

	/** O estado do terceiro trilho no trecho de 16 da fileira s (o arrancado onde o metrô foi arrancado). */
	static int forma(PlantaDoMetro m, Linha l, int s) {
		if (m.arrancadoEm(l.numero(), s) != null) {
			return BlocosDa4R.TERCEIRO_ARRANCADO;
		}
		double u = dado(l.semente(), Math.floorDiv(s, 16), 1);
		return u < 0.50 ? BlocosDa4R.TERCEIRO_INTEIRO : u < 0.70 ? BlocosDa4R.TERCEIRO_SEM_TABUA : u < 0.82 ? BlocosDa4R.TERCEIRO_TABUA_NO_LASTRO
				: u < 0.87 ? BlocosDa4R.TERCEIRO_TORTO : BlocosDa4R.TERCEIRO_ARRANCADO;
	}

	/** O rumo (0 norte, 1 leste, 2 sul, 3 oeste) de quem anda para fora da linha no lado 'sinal'. */
	static int paraFora(Linha l, int sinal) {
		return l.norteSul() ? (sinal > 0 ? 1 : 3) : (sinal > 0 ? 2 : 0);
	}

	/**
	 * Os lugares do terceiro trilho do plano do chunk, pela conta (os testes e o mundo): a coluna de fora de cada trilho (no mesmo chunk), em
	 * cima do lastro da beira (a camada inclinada dela fica no lugar do terceiro trilho; em cima do lastro cheio, o bloco de cima), a até 2 abaixo
	 * do trilho: {x, y, z, forma, s, linha, rumo para fora, lado, sinal, nivel}. O NÍVEL (a autoauditoria final da decoração parte 3,
	 * 13/11/2026, o item B.5): o desenho sobe até o trilho da via ao lado (o lastro dela fica de 2 a 17 px no bloco, pelo greide; o
	 * desenho de antes só batia com o nível 2, e na maioria das linhas, no nível 16, o terceiro trilho ficava afundado 12 a 14 px na beira):
	 * o nível do lastro da via no meio do bloco (o da altura mais a meia rampa) menos 2, de 0 a 15. Na RegraDaAutoauditoria de antes, o 0.
	 * O LUGAR na coluna (a volta do integrador, 13/11/2026): o trilho de fora da via (o do bloco dono, de bitola larga) corre de 11 a 13 px
	 * do eixo dela, na coluna da beira, onde o desenho de antes punha o terceiro trilho (de 11 a 14 px no desenho, o lado da via); com o
	 * nível do B.5, ele subia para cima do trilho de fora (a tábua por cima dele, as rodas do auto de linha nele). O desenho novo (o
	 * lab/r4_transporte.py, terceiro) põe as peças do lado de fora dele, de 5 a 10 px no desenho.
	 */
	public static List<int[]> terceirosDoPlano(PlantaDoMetro m, Plano plano) {
		List<int[]> l = new java.util.ArrayList<>();
		if (!RegraDa4R.ativa()) {
			return l;
		}
		Map<Long, Coluna> porColuna = new java.util.HashMap<>();
		for (Coluna c : plano.colunas()) {
			porColuna.put(((long) c.x() << 32) ^ (c.z() & 0xFFFFFFFFL), c);
		}
		for (Coluna c : plano.colunas()) {
			for (Faixa f : c.faixas()) {
				if (f.material() != PlanoDoMetro.Material.TRILHO) {
					continue;
				}
				Linha li = linhaDe(m, c.x(), c.z());
				if (li == null) {
					continue;
				}
				int s = li.s(c.x(), c.z());
				int lado = li.lado(c.x(), c.z());
				int sinal = Integer.signum(lado);
				int x = li.x(s, lado + sinal);
				int z = li.z(s, lado + sinal);
				Coluna viz = porColuna.get(((long) x << 32) ^ (z & 0xFFFFFFFFL));
				if (viz == null) {
					continue;
				}
				// o que fica em cada y da beira é a última faixa que passa por ele (a casca, o ar de dentro, o lastro: na ordem do plano); o terceiro
				// trilho vai na altura do trilho, em cima do lastro da beira (cheio ou a camada inclinada), no lugar do ar ou da camada
				PlanoDoMetro.Material noTrilho = efetivo(viz, f.y0());
				PlanoDoMetro.Material embaixo = efetivo(viz, f.y0() - 1);
				int yt = f.y0();
				boolean livre = (noTrilho == PlanoDoMetro.Material.AR || noTrilho == PlanoDoMetro.Material.LASTRO_INCLINADO)
						&& (embaixo == PlanoDoMetro.Material.LASTRO || embaixo == PlanoDoMetro.Material.LASTRO_INCLINADO);
				if (livre) {
					// o nível só com a autoauditoria (o B.5); na regra de antes dela, o 0 (o desenho de antes)
					l.add(new int[] {x, yt, z, forma(m, li, s), s, li.numero(), paraFora(li, sinal), lado + sinal, sinal,
							com.devilsden.ruinas.RegraDaAutoauditoria.ativa() ? nivel(f.v()) : 0});
				}
			}
		}
		return l;
	}

	/**
	 * O nível do terceiro trilho (px; o BlocosDa4R.NIVEL_16) pela variante do TRILHO da via ao lado: o lastro no meio do bloco, menos 2. O dono
	 * grava o nível da borda MAIS BAIXA (o GeometriaDoTrilho.dono: a entrada e a saída são o nível mais a rampa quando ela é positiva de cada
	 * lado), e o meio é o nível mais a metade da rampa sem o sinal. ⛑ A reverificação do integrador (14/11/2026): com a rampa com o sinal, na
	 * rampa de descida (-2) o terceiro trilho ficava 2 px baixo no meio do bloco.
	 */
	static int nivel(int variante) {
		int altura = PlanoDoMetro.alturaDoTrilho(variante);
		double meio = GeometriaDoTrilho.nivelDaAltura(false, altura) + Math.abs(GeometriaDoTrilho.rampaDaAltura(false, altura)) / 2.0;
		return Math.max(0, Math.min(15, (int) Math.round(meio) - 2));
	}

	/** O material que fica em y na coluna do plano (a última faixa que passa por ele), ou null. */
	static PlanoDoMetro.Material efetivo(Coluna c, int y) {
		PlanoDoMetro.Material m = null;
		for (Faixa g : c.faixas()) {
			if (g.y0() <= y && g.y1() >= y) {
				m = g.material();
			}
		}
		return m;
	}

	/** O terceiro trilho e o sinal do túnel do chunk (x0, z0), pelo plano já posto; diz se pôs algo. */
	static boolean depoisDoPlano(WorldGenLevel level, BlockPos.MutableBlockPos pos, PlantaDoMetro m, Plano plano, int x0, int z0) {
		if (!RegraDa4R.ativa()) {
			return false;
		}
		boolean fez = false;
		for (int[] t : terceirosDoPlano(m, plano)) {
			int x = t[0];
			int y = t[1];
			int z = t[2];
			if (x < x0 || x > x0 + 15 || z < z0 || z > z0 + 15) {
				continue;
			}
			BlockState ali = level.getBlockState(pos.set(x, y, z));
			if (!ali.isAir() && !ali.is(BlocosRuinas.LASTRO_INCLINADO) || level.getBlockState(pos.set(x, y - 1, z)).isAir()) {
				continue;
			}
			level.setBlock(pos.set(x, y, z), BlocosDa4R.TERCEIRO_TRILHO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Rua3R.frente(t[6]))
					.setValue(BlocosDa4R.FORMA_5, t[3]).setValue(BlocosDa4R.NIVEL_16, t[9]), 2);
			fez = true;
			Linha l = null;
			for (Linha li : m.linhas()) {
				if (li.numero() == t[5]) {
					l = li;
				}
			}
			int s = t[4];
			boolean saida = false;
			for (PlantaDoMetro.Estacao e : m.estacoesDa(t[5])) {
				saida |= Math.abs(s - e.s()) == PlantaDoMetro.MEIA_CAIXA + 3;
			}
			if (l != null && (saida || Math.floorMod(s - l.de(), SINAL_A_CADA) == SINAL_A_CADA / 2)) {
				fez |= sinal(level, pos, m, l, s, t[7], t[8], y, x0, z0);
			}
		}
		return fez;
	}

	/** O sinal na parede de fora: a primeira célula de ar antes do sólido, andando para fora a partir de 'lado' (até 4), na altura y + 2. */
	static boolean sinal(WorldGenLevel level, BlockPos.MutableBlockPos pos, PlantaDoMetro m, Linha l, int s, int lado, int sinal, int y, int x0, int z0) {
		for (int k = 1; k <= 4; k++) {
			int x = l.x(s, lado + sinal * k);
			int z = l.z(s, lado + sinal * k);
			if (x < x0 || x > x0 + 15 || z < z0 || z > z0 + 15) {
				return false;
			}
			if (level.getBlockState(pos.set(x, y + 2, z)).isAir()) {
				continue;
			}
			// o sólido: a parede; o sinal fica na célula de antes, virado para a via
			int xa = l.x(s, lado + sinal * (k - 1));
			int za = l.z(s, lado + sinal * (k - 1));
			int dentro = paraFora(l, -sinal);
			double u = dado(l.semente(), s, 2);
			int forma = u < 0.55 ? BlocosDa4R.SINAL_INTEIRO : u < 0.78 ? BlocosDa4R.SINAL_LENTE_QUEBRADA : u < 0.90 ? BlocosDa4R.SINAL_TORTO
					: BlocosDa4R.SINAL_CAIDO;
			boolean tres = dado(l.semente(), s, 3) < 0.6;
			int ys = y + 2;
			if (forma == BlocosDa4R.SINAL_CAIDO) {
				// caído no chão, ao pé da parede
				ys = y;
				if (!level.getBlockState(pos.set(xa, y - 1, za)).isFaceSturdy(level, pos, Direction.UP)) {
					return false;
				}
			}
			BlockState alvo = level.getBlockState(pos.set(xa, ys, za));
			if (!alvo.isAir() && !alvo.is(BlocosRuinas.LASTRO_INCLINADO)) {
				return false;
			}
			level.setBlock(pos, BlocosDa4R.SINAL_DO_TUNEL.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Rua3R.frente(dentro))
					.setValue(BlocosDa4R.FORMA_4, forma).setValue(BlocosDa4R.TRES, tres), 2);
			return true;
		}
		return false;
	}

	/**
	 * O CONTRATO autoDeLinha (a 4R expõe, a 4C chama: o AUTO_DE_LINHA parado no túnel, com as ferramentas e os cones dela): em AUTO_DE_LINHA
	 * das metrópoles com metrô, a primeira fileira sorteada de uma linha, a 40 ou mais das estações e das pontas, fora dos desabamentos e dos
	 * arrancados, onde o plano tem o trilho (o lado e o y dele); null nas outras e fora da 4R.
	 */
	public static AutoDeLinha autoDeLinha(PlantaDoMetro m) {
		if (!RegraDa4R.ativa() || m == null || m.linhas().isEmpty()) {
			return null;
		}
		synchronized (AUTOS) {
			AutoDeLinha[] feito = AUTOS.get(m);
			if (feito != null) {
				return feito[0];
			}
		}
		AutoDeLinha a = calcular(m);
		synchronized (AUTOS) {
			AUTOS.put(m, new AutoDeLinha[] {a});
		}
		return a;
	}

	static AutoDeLinha calcular(PlantaDoMetro m) {
		if (dado(m.semente(), 0, 4) >= AUTO_DE_LINHA) {
			return null;
		}
		for (int tentativa = 0; tentativa < 24; tentativa++) {
			Linha l = m.linhas().get((int) (dado(m.semente(), tentativa, 5) * m.linhas().size()));
			if (l.ate() - l.de() < 120) {
				continue;
			}
			int s = l.de() + 40 + (int) (dado(m.semente(), tentativa, 6) * (l.ate() - l.de() - 80));
			boolean longe = m.arrancadoEm(l.numero(), s) == null;
			for (PlantaDoMetro.Estacao e : m.estacoesDa(l.numero())) {
				longe &= Math.abs(s - e.s()) >= PlantaDoMetro.MEIA_CAIXA + 40;
			}
			for (PlantaDoMetro.Desabamento d : m.desabamentos()) {
				longe &= d.linha() != l.numero() || s < d.s0() - 20 || s > d.s1() + 20;
			}
			if (!longe) {
				continue;
			}
			// a coluna do trilho na fileira s: o plano do chunk dela diz o lado e o y
			for (int lado = -6; lado <= 6; lado++) {
				int x = l.x(s, lado);
				int z = l.z(s, lado);
				Plano p = PlanoDoMetro.doChunk(m, x & ~15, z & ~15);
				for (Coluna c : p.colunas()) {
					if (c.x() != x || c.z() != z) {
						continue;
					}
					for (Faixa f : c.faixas()) {
						if (f.material() == PlanoDoMetro.Material.TRILHO) {
							return new AutoDeLinha(l.numero(), s, lado, x, z, f.y0(), l.norteSul() ? 0 : 1);
						}
					}
				}
			}
		}
		return null;
	}
}
