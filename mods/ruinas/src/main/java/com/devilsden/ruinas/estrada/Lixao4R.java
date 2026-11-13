package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.devilsden.ruinas.BlocosDa4R;
import com.devilsden.ruinas.BlocosDoAeroporto;
import com.devilsden.ruinas.BlocosDoAterroSanitario;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.RegraDa4R;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * O LIXÃO DA VILA (a decoração parte 3, a onda 4, a frente 4R, LA 14, 10/11/2026; ⚑ proposta do agente): o par feio da vila (só a metrópole
 * tem o aterro). Em LIXAO_NA_VILA das vilas, nunca a menos de LONGE_DO_ATERRO de um aterro sanitário: o da BEIRA DA RODOVIA (a ficha deixa
 * o lixão sem a estrada de terra), numa rodovia da vila, de 60 a 200 além da borda dela, do lado de fora da cerca (a 24 do eixo), sem
 * terraplenagem: o chão do bioma. A área irregular (a mancha de 28 a 44 por 22 a 34): os MONTES de lixo compactado de 1 a 4 (o meio mais
 * alto), os pneus, os tambores, o entulho e as lajes de entulho por cima; no GRANDE (35%), os FARDOS de reciclável (o desmanchado e o
 * tombado; o queimado no lixão queimado); o QUEIMADO (40% dos lixões: o chão queimado estático em ~40% da mancha, nada aceso). O CONTRATO
 * lixao(r, vila) para a 4C (a carcaça do carro sem rodas, no ponto dela) e a decoração (os descartes); o medidor o conta como rara (o
 * perto). A conta pura e guardada pela vila; nada na regra de antes. Nada no caminho: as outras rodovias, os povoados, os postos, os
 * sítios do mundo (as indústrias, as bases e os bloqueios militares, os presídios, os aterros, as subestações, os aeroportos, as minas).
 */
public final class Lixao4R {
	/** O sal do lixão (público desde 13/11/2026: o LixaoDaVila4C2 do Carros repete a conta do monte pela API pública e lê este sal, sem cópia). */
	public static final long SAL = 0x0B3A_4E00_0004_2630L;
	/** As chances (⚑ a ficha: ~10% das vilas; o grande; o queimado) e a distância mínima de um aterro. */
	public static final double LIXAO_NA_VILA = 0.10, GRANDE = 0.35, QUEIMADO = 0.40;
	public static final int LONGE_DO_ATERRO = 2000;
	/** A beira de perto da mancha, do eixo da rodovia (fora da cerca da 3O, de 13,5 a 17,5). */
	public static final int DO_EIXO = 24;

	/**
	 * O CONTRATO lixao: a vila, a rodovia, a estação do meio e o lado, as medidas (ao longo da rodovia e de través), o retângulo do mundo que
	 * contém a mancha (x0, z0, x1, z1), o grande, o queimado e o lugar da CARCAÇA (cx, cz: o chão livre do lixão, para a 4C).
	 */
	public record Lixao(Povoado vila, Trecho rodovia, double estacao, int lado, int comprimento, int fundo, int x0, int z0, int x1, int z1, boolean grande,
			boolean queimado, int carcacaX, int carcacaZ, long semente) {
		/** A coluna (x, z) é da mancha do lixão (a elipse com a beira irregular)? */
		public boolean dentro(int x, int z) {
			if (x < this.x0 || x > this.x1 || z < this.z0 || z > this.z1) {
				return false;
			}
			Posicao p = Povoados.posicao(this.rodovia, x + 0.5, z + 0.5);
			if (p == null || p.lado() * this.lado <= 0) {
				return false;
			}
			double u = (p.estacao() - this.estacao) / (this.comprimento / 2.0);
			double v = (Math.abs(p.lado()) - (DO_EIXO + this.fundo / 2.0)) / (this.fundo / 2.0);
			return u * u + v * v < 0.85 + 0.3 * (ruido(this.semente, x / 5, z / 5) - 0.5);
		}

		/** O quanto a coluna fica para o meio da mancha (1 no meio, 0 na beira). */
		double meio(int x, int z) {
			Posicao p = Povoados.posicao(this.rodovia, x + 0.5, z + 0.5);
			double u = (p.estacao() - this.estacao) / (this.comprimento / 2.0);
			double v = (Math.abs(p.lado()) - (DO_EIXO + this.fundo / 2.0)) / (this.fundo / 2.0);
			return Math.max(0, 1 - (u * u + v * v));
		}
	}

	static final class Cache {
		final Map<Long, Optional<Lixao>> lixoes = new LinkedHashMap<>(64, 0.75F, true) {
			@Override
			protected boolean removeEldestEntry(Map.Entry<Long, Optional<Lixao>> mais) {
				return this.size() > 512;
			}
		};
	}

	private Lixao4R() {
	}

	static double dado(long semente, long k, long canal) {
		long h = Povoados.mistura(semente ^ SAL ^ Povoados.mistura(k * 0x9E3779B97F4A7C15L ^ canal * 0xC2B2AE3D27D4EB4FL));
		return (h >>> 11) * 0x1.0p-53;
	}

	static double ruido(long semente, int a, int b) {
		return dado(semente, ((long) a << 32) ^ (b & 0xFFFFFFFFL), 7);
	}

	/** O CONTRATO lixao da vila (a 4C: a carcaça; a decoração: os descartes; o medidor): o lixão dela, ou null (fora da 4R, a vila sem lixão). */
	public static Lixao lixao(Rodovias r, Povoado vila) {
		if (!RegraDa4R.ativa() || vila.tipo() != Povoados.Tipo.VILA) {
			return null;
		}
		Cache cache = r.sitioDaVariacao(Cache.class, x -> new Cache());
		synchronized (cache.lixoes) {
			Optional<Lixao> feito = cache.lixoes.get(vila.semente());
			if (feito != null) {
				return feito.orElse(null);
			}
		}
		Lixao l = planejar(r, vila);
		synchronized (cache.lixoes) {
			Optional<Lixao> antes = cache.lixoes.putIfAbsent(vila.semente(), Optional.ofNullable(l));
			return antes != null ? antes.orElse(null) : l;
		}
	}

	/** Os lixões das vilas cujo círculo (mais 'folga') encosta no retângulo (o medidor, o dev). */
	public static List<Lixao> perto(Rodovias r, int x0, int z0, int x1, int z1, double folga) {
		List<Lixao> l = new ArrayList<>();
		if (!RegraDa4R.ativa()) {
			return l;
		}
		for (Povoado no : r.povoados().nosPerto(Math.floorDiv(x0 + x1, 2), Math.floorDiv(z0 + z1, 2), 1)) {
			if (no.tipo() != Povoados.Tipo.VILA) {
				continue;
			}
			Lixao lx = lixao(r, no);
			if (lx != null && lx.x0() <= x1 + folga && lx.x1() >= x0 - folga && lx.z0() <= z1 + folga && lx.z1() >= z0 - folga) {
				l.add(lx);
			}
		}
		return l;
	}

	static Lixao planejar(Rodovias r, Povoado vila) {
		long sv = Povoados.mistura(vila.semente() ^ SAL);
		if (dado(sv, 0, 1) >= LIXAO_NA_VILA) {
			return null;
		}
		int vx = vila.x();
		int vz = vila.z();
		if (!com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo.de(r).perto(vx - LONGE_DO_ATERRO, vz - LONGE_DO_ATERRO, vx + LONGE_DO_ATERRO,
				vz + LONGE_DO_ATERRO, 0).isEmpty()) {
			return null;
		}
		List<Trecho> rodovias = new ArrayList<>();
		for (Trecho t : r.rodoviasDaCidade(vila)) {
			if (!t.rua() && !t.ferrovia() && (t.a().equals(vila) || t.b().equals(vila)) && t.comprimento() >= vila.raio() + 320) {
				rodovias.add(t);
			}
		}
		if (rodovias.isEmpty()) {
			return null;
		}
		boolean grande = dado(sv, 1, 1) < GRANDE;
		boolean queimado = dado(sv, 2, 1) < QUEIMADO;
		int comprimento = grande ? 36 + (int) (dado(sv, 3, 1) * 9) : 28 + (int) (dado(sv, 3, 1) * 9);
		int fundo = grande ? 28 + (int) (dado(sv, 4, 1) * 7) : 22 + (int) (dado(sv, 4, 1) * 7);
		for (int tentativa = 0; tentativa < 12; tentativa++) {
			Trecho t = rodovias.get((int) (dado(sv, 10 + tentativa, 2) * rodovias.size()));
			int lado = dado(sv, 10 + tentativa, 3) < 0.5 ? 1 : -1;
			double d = vila.raio() + 60 + comprimento / 2.0 + dado(sv, 10 + tentativa, 4) * 140;
			double s = t.a().equals(vila) ? d : t.comprimento() - d;
			if (s < comprimento / 2.0 + 20 || s > t.comprimento() - comprimento / 2.0 - 20) {
				continue;
			}
			int[] caixa = caixa(t, s, lado, comprimento, fundo);
			if (!livre(r, t, vila, caixa, s, comprimento)) {
				continue;
			}
			double[] c = Bloqueios.ponto(t, s + comprimento / 6.0, lado * (DO_EIXO + fundo / 3.0));
			return new Lixao(vila, t, s, lado, comprimento, fundo, caixa[0], caixa[1], caixa[2], caixa[3], grande, queimado, (int) Math.floor(c[0]),
					(int) Math.floor(c[1]), Povoados.mistura(sv ^ tentativa));
		}
		return null;
	}

	/** O retângulo do mundo que contém a mancha. */
	static int[] caixa(Trecho t, double s, int lado, int comprimento, int fundo) {
		int x0 = Integer.MAX_VALUE;
		int z0 = Integer.MAX_VALUE;
		int x1 = Integer.MIN_VALUE;
		int z1 = Integer.MIN_VALUE;
		for (double ds : new double[] {-comprimento / 2.0, 0, comprimento / 2.0}) {
			for (double l : new double[] {DO_EIXO, DO_EIXO + fundo / 2.0, DO_EIXO + fundo}) {
				double[] p = Bloqueios.ponto(t, Math.max(0, Math.min(t.comprimento(), s + ds)), lado * l);
				x0 = Math.min(x0, (int) Math.floor(p[0]));
				z0 = Math.min(z0, (int) Math.floor(p[1]));
				x1 = Math.max(x1, (int) Math.floor(p[0]));
				z1 = Math.max(z1, (int) Math.floor(p[1]));
			}
		}
		return new int[] {x0, z0, x1, z1};
	}

	/** Nada no caminho: as outras rodovias e ruas, os povoados (a própria vila: a 30 da borda), os postos da rodovia e os sítios do mundo. */
	static boolean livre(Rodovias r, Trecho t, Povoado vila, int[] c, double s, int comprimento) {
		int x0 = c[0];
		int z0 = c[1];
		int x1 = c[2];
		int z1 = c[3];
		int[][] pontos = {{x0, z0}, {x1, z0}, {x0, z1}, {x1, z1}, {(x0 + x1) / 2, (z0 + z1) / 2}};
		for (Trecho o : r.trechosPerto(x0 - 24, z0 - 24, x1 + 24, z1 + 24)) {
			if (o.semente() == t.semente()) {
				continue;
			}
			for (int[] p : pontos) {
				Posicao q = Povoados.posicao(o, p[0] + 0.5, p[1] + 0.5);
				if (q != null && q.estacao() >= -4 && q.estacao() <= o.comprimento() + 4 && Math.abs(q.lado()) < o.via().borda + 18) {
					return false;
				}
			}
		}
		for (Povoado no : r.povoados().nosPerto((x0 + x1) / 2, (z0 + z1) / 2, 1)) {
			for (int[] p : pontos) {
				if (no.distancia(p[0], p[1]) < no.raio() + (no.equals(vila) ? 30 : 60)) {
					return false;
				}
			}
		}
		for (Predio p : r.plantaDaRodovia(t).predios()) {
			if (p.x0() <= x1 + 12 && p.x1() >= x0 - 12 && p.z0() <= z1 + 12 && p.z1() >= z0 - 12) {
				return false;
			}
		}
		for (double[] res : com.devilsden.ruinas.militar.BasesDoMundo.de(r).reservas(t)) {
			if (res[0] < s + comprimento / 2.0 + 10 && res[1] > s - comprimento / 2.0 - 10) {
				return false;
			}
		}
		for (com.devilsden.ruinas.militar.BloqueiosMilitares.Bloqueio b : com.devilsden.ruinas.militar.BasesDoMundo.de(r).bloqueiosPerto(x0, z0, x1, z1, 16)) {
			int[] k = b.caixa();
			if (k[0] <= x1 + 16 && k[2] >= x0 - 16 && k[1] <= z1 + 16 && k[3] >= z0 - 16) {
				return false;
			}
		}
		return !com.devilsden.ruinas.industria.IndustriasDoMundo.de(r, r.vulcoes()).reservado(x0 - 16, z0 - 16, x1 + 16, z1 + 16)
				&& !com.devilsden.ruinas.militar.BasesDoMundo.de(r).reservado(x0 - 16, z0 - 16, x1 + 16, z1 + 16)
				&& !r.presidios().reservado(x0 - 16, z0 - 16, x1 + 16, z1 + 16)
				&& !com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo.de(r).ocupa(x0 - 16, z0 - 16, x1 + 16, z1 + 16)
				&& !com.devilsden.ruinas.energia.SubestacoesDoMundo.de(r).ocupa(x0 - 16, z0 - 16, x1 + 16, z1 + 16)
				&& r.aeroportos().perto(x0, z0, x1, z1, 24).isEmpty()
				&& com.devilsden.ruinas.mineradora.MineradorasDoMundo.de(r).perto(x0, z0, x1, z1, 24).isEmpty();
	}

	// ============================================================================================ o chunk
	/** O lixão no chunk de canto (x0, z0), coluna a coluna no chão do bioma; diz se pôs algo. */
	static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias r) {
		boolean fez = false;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (Lixao l : perto(r, x0, z0, x0 + 15, z0 + 15, 0)) {
			for (int x = Math.max(x0, l.x0()); x <= Math.min(x0 + 15, l.x1()); x++) {
				for (int z = Math.max(z0, l.z0()); z <= Math.min(z0 + 15, l.z1()); z++) {
					if (l.dentro(x, z)) {
						fez |= coluna(level, pos, l, x, z);
					}
				}
			}
		}
		return fez;
	}

	/** Uma coluna da mancha: o chão queimado, o monte de lixo e o que fica por cima (nada em cima de árvore nem de água). */
	static boolean coluna(WorldGenLevel level, BlockPos.MutableBlockPos pos, Lixao l, int x, int z) {
		int topo = Rua3R.topo(level, pos, x, z);
		if (topo == Integer.MIN_VALUE) {
			return false;
		}
		BlockState chao = level.getBlockState(pos.set(x, topo, z));
		if (chao.is(BlockTags.LOGS) || chao.is(BlockTags.LEAVES) || !chao.isFaceSturdy(level, pos, Direction.UP)) {
			return false;
		}
		long k = ((long) x << 32) ^ (z & 0xFFFFFFFFL);
		boolean carcaca = Math.abs(x - l.carcacaX()) <= 3 && Math.abs(z - l.carcacaZ()) <= 2;
		if (l.queimado() && ruido(l.semente() ^ 0x51L, x / 3, z / 3) < 0.42) {
			level.setBlock(pos.set(x, topo, z), BlocosDoAeroporto.CHAO_QUEIMADO.defaultBlockState(), 2);
		}
		int h = carcaca ? 0 : (int) Math.floor(l.meio(x, z) * 4.2 * (0.55 + 0.45 * ruido(l.semente() ^ 0x77L, x / 4, z / 4)));
		h = Math.max(0, Math.min(4, h));
		int y = topo + 1;
		for (int i = 0; i < h; i++, y++) {
			if (!Rua3R.livre(level.getBlockState(pos.set(x, y, z)))) {
				return true;
			}
			level.setBlock(pos, BlocosDoAterroSanitario.LIXO_COMPACTADO.defaultBlockState(), 2);
		}
		if (carcaca || !Rua3R.livre(level.getBlockState(pos.set(x, y, z)))) {
			return true;
		}
		double u = dado(l.semente(), k, 8);
		Direction f = Direction.from2DDataValue((int) (dado(l.semente(), k, 9) * 4));
		BlockState o = null;
		if (u < 0.03) {
			o = BlocosRuinas.PNEUS.defaultBlockState();
		} else if (u < 0.06) {
			o = BlocosRuinas.ENTULHO.defaultBlockState();
		} else if (u < 0.08) {
			o = BlocosRuinas.LAJE_DE_ENTULHO.defaultBlockState();
		} else if (u < 0.092) {
			o = BlocosRuinas.TAMBOR.defaultBlockState();
		} else if (l.grande() && u < 0.11) {
			double e = dado(l.semente(), k, 10);
			int estado = l.queimado() && e < 0.3 ? BlocosDa4R.FARDO_QUEIMADO : e < 0.55 ? BlocosDa4R.FARDO_INTEIRO : e < 0.8 ? BlocosDa4R.FARDO_DESMANCHADO
					: BlocosDa4R.FARDO_TOMBADO;
			o = BlocosDa4R.FARDO_DE_RECICLAVEL.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f)
					.setValue(BlocosDa4R.MATERIA_5, (int) (dado(l.semente(), k, 11) * 5)).setValue(BlocosDa4R.ESTADO_4, estado);
		}
		if (o != null) {
			level.setBlock(pos.set(x, y, z), o, 2);
		}
		return true;
	}

	/** As contagens de um lixão pela conta (os testes): as colunas da mancha, as do monte de cada altura, as do queimado e os fardos. */
	public static Map<String, Integer> contar(Lixao l) {
		Map<String, Integer> m = new java.util.TreeMap<>();
		for (int x = l.x0(); x <= l.x1(); x++) {
			for (int z = l.z0(); z <= l.z1(); z++) {
				if (!l.dentro(x, z)) {
					continue;
				}
				m.merge("coluna", 1, Integer::sum);
				boolean carcaca = Math.abs(x - l.carcacaX()) <= 3 && Math.abs(z - l.carcacaZ()) <= 2;
				int h = carcaca ? 0 : Math.max(0, Math.min(4, (int) Math.floor(l.meio(x, z) * 4.2 * (0.55 + 0.45 * ruido(l.semente() ^ 0x77L, x / 4, z / 4)))));
				m.merge("monte " + h, 1, Integer::sum);
				if (l.queimado() && ruido(l.semente() ^ 0x51L, x / 3, z / 3) < 0.42) {
					m.merge("queimado", 1, Integer::sum);
				}
				double u = dado(l.semente(), ((long) x << 32) ^ (z & 0xFFFFFFFFL), 8);
				if (!carcaca && l.grande() && u >= 0.092 && u < 0.11) {
					m.merge("fardo", 1, Integer::sum);
				}
			}
		}
		return m;
	}
}
