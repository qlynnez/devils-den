package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.BlocosDa4R;
import com.devilsden.ruinas.cidade.RegraDa4R;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo.LugarDoCaminhao;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora.Chao;
import com.devilsden.ruinas.povoado.Povoados;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;

/**
 * A MALHA DE FUROS QUE NUNCA FOI DETONADA (a decoração parte 3, a onda 4, a frente 4R, IN 35, 10/11/2026; ⚑ proposta do agente): os blocos
 * do furo (o furo com o montinho de pó, com a tampinha, o montinho levado) no topo da bancada da cava, em grade de 3 em 3. Aqui, no Carros,
 * porque a malha PELA METADE se alinha à perfuratriz da 4C (o NaMineradora4C: a torre em pé com os seis furos desenhados na frente): a fileira
 * da torre feita só de um lado (a perfuratriz no meio da linha) e as duas fileiras da frente inteiras, no quadro da máquina; e a malha
 * COMPLETA, sem a perfuratriz, na bancada das minas sem a perfuratriz em pé (de 3 a 5 fileiras por 6 a 10 colunas, nos eixos do mundo). Nada
 * de explosivo nem de fio. O sorteio próprio pela semente da máquina e pelo canto da mina; nada na regra de antes (RegraDa4R) nem sem a 4C.
 */
public final class Malha4R implements Estrada.DepoisDasRuinas {
	static final long SAL = 0x0B3A_4E00_0004_2690L;
	/** ⚑ A ficha: 25% das mineradoras, 60% delas pela metade com a perfuratriz (das em pé, ~32%) e 40% completas (das sem ela, ~12%). */
	public static final double PELA_METADE = 0.32, COMPLETA = 0.12;
	/** O passo da grade. */
	public static final int PASSO = 3;

	/** Um furo no mundo (o y é o do ar em cima da bancada) e a forma do bloco; 'metade' diz se é da malha pela metade. */
	public record Furo(int x, int y, int z, int forma, boolean metade) {
	}

	private static final Map<Long, List<Furo>> GUARDADAS = new ConcurrentHashMap<>();

	static void esquecer() {
		GUARDADAS.clear();
	}

	/** Os furos de uma mina, guardados (vazio fora da 4R). */
	public static List<Furo> daMina(MineradorasDoMundo minas, PlantaDaMineradora p) {
		if (!RegraDa4R.ativa()) {
			return List.of();
		}
		if (GUARDADAS.size() > 512) {
			GUARDADAS.clear();
		}
		long k = ((long) p.sitio().x0() << 32) ^ (p.sitio().z0() & 0xFFFFFFFFL);
		return GUARDADAS.computeIfAbsent(k, q -> calcular(minas, p));
	}

	static int forma(SplittableRandom r) {
		double u = r.nextDouble();
		return u < 0.60 ? BlocosDa4R.FURO_COM_MONTINHO : u < 0.80 ? BlocosDa4R.FURO_COM_TAMPINHA : BlocosDa4R.FURO_LEVADO;
	}

	/** O chão da bancada em (x, z) é o mesmo degrau da cava (o ar em 'chao')? */
	static boolean naBancada(PlantaDaMineradora p, int x, int z, int chao) {
		return p.chao(x, z) == Chao.CAVA && p.alvo(x, z, chao - 1) == chao - 1;
	}

	static List<Furo> calcular(MineradorasDoMundo minas, PlantaDaMineradora p) {
		List<Furo> furos = new ArrayList<>();
		List<double[]> maquinas = new ArrayList<>();
		boolean emPe = false;
		for (NaMineradora3C.Maquina m : NaMineradora4C.daMina(minas, p)) {
			Carro c = m.carro();
			maquinas.add(new double[] {c.x(), c.z()});
			if (c.tipo() != TipoDeCarro.PERFURATRIZ || !m.cena().equals("em_pe")) {
				continue;
			}
			emPe = true;
			SplittableRandom r = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL));
			if (r.nextDouble() >= PELA_METADE) {
				continue;
			}
			// no quadro da máquina (a frente para −z): a fileira da torre (z −5,5) feita do lado −x; as duas da frente (z −8,5 e −11,5) inteiras
			Postura.Matriz mm = Postura.matriz(c);
			int chao = (int) Math.round(c.chao());
			List<double[]> pontos = new ArrayList<>();
			for (int i = 1; i <= 3; i++) {
				pontos.add(new double[] {-PASSO * i - 0.5, -5.5});
			}
			for (double z : new double[] {-8.5, -11.5}) {
				for (int i = -3; i <= 2; i++) {
					pontos.add(new double[] {PASSO * i + 0.5, z});
				}
			}
			Set<Long> vistos = new HashSet<>();
			for (double[] pt : pontos) {
				double[] w = mm.noMundo(pt[0], 0, pt[1]);
				int x = (int) Math.floor(c.x() + w[0]);
				int z = (int) Math.floor(c.z() + w[2]);
				if (vistos.add(((long) x << 32) ^ (z & 0xFFFFFFFFL)) && naBancada(p, x, z, chao)) {
					furos.add(new Furo(x, chao, z, forma(r), true));
				}
			}
		}
		if (RegraDa3CAtiva()) {
			for (NaMineradora3C.Maquina m : NaMineradora3C.daMina(minas, p).maquinas()) {
				maquinas.add(new double[] {m.carro().x(), m.carro().z()});
			}
		}
		for (LugarDoCaminhao l : p.lugaresDoCaminhao()) {
			maquinas.add(new double[] {l.x(), l.z()});
		}
		long sm = Povoados.mistura(((long) p.sitio().x0() << 32) ^ (p.sitio().z0() & 0xFFFFFFFFL) ^ SAL);
		SplittableRandom r = new SplittableRandom(sm);
		if (!emPe && r.nextDouble() < COMPLETA) {
			completa(p, r, maquinas, furos);
		}
		return List.copyOf(furos);
	}

	static boolean RegraDa3CAtiva() {
		return com.devilsden.carros.RegraDa3C.ativa();
	}

	/** A malha completa: o primeiro canto sorteado da cava onde a grade inteira cabe no mesmo degrau, a 7 ou mais de toda máquina e caminhão. */
	static void completa(PlantaDaMineradora p, SplittableRandom r, List<double[]> maquinas, List<Furo> furos) {
		var s = p.sitio();
		int linhas = 3 + r.nextInt(3);
		int colunas = 6 + r.nextInt(5);
		List<int[]> cava = new ArrayList<>();
		for (int x = s.x0() + 2; x <= s.x1() - 2; x += 2) {
			for (int z = s.z0() + 2; z <= s.z1() - 2; z += 2) {
				if (p.chao(x, z) == Chao.CAVA) {
					cava.add(new int[] {x, z});
				}
			}
		}
		if (cava.isEmpty()) {
			return;
		}
		int inicio = r.nextInt(cava.size());
		for (int i = 0; i < Math.min(cava.size(), 300); i++) {
			int[] k = cava.get((inicio + i * 7919) % cava.size());
			int chao = p.alvo(k[0], k[1], p.altura()) + 1;
			boolean cabe = true;
			for (int a = 0; a < colunas && cabe; a++) {
				for (int b = 0; b < linhas && cabe; b++) {
					int x = k[0] + a * PASSO;
					int z = k[1] + b * PASSO;
					cabe = naBancada(p, x, z, chao);
					for (double[] m : maquinas) {
						cabe &= Math.hypot(m[0] - x - 0.5, m[1] - z - 0.5) >= 7;
					}
				}
			}
			if (!cabe) {
				continue;
			}
			for (int a = 0; a < colunas; a++) {
				for (int b = 0; b < linhas; b++) {
					furos.add(new Furo(k[0] + a * PASSO, chao, k[1] + b * PASSO, forma(r), false));
				}
			}
			return;
		}
	}

	@Override
	public boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		if (!RegraDa4R.ativa()) {
			return false;
		}
		MineradorasDoMundo minas = MineradorasDoMundo.de(rodovias);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (PlantaDaMineradora p : minas.perto(x0 - 16, z0 - 16, x0 + 31, z0 + 31, 0)) {
			for (Furo f : daMina(minas, p)) {
				if (f.x() < x0 || f.x() > x0 + 15 || f.z() < z0 || f.z() > z0 + 15) {
					continue;
				}
				pos.set(f.x(), f.y(), f.z());
				if (!level.getBlockState(pos).isAir()) {
					continue;
				}
				BlockPos baixo = pos.below();
				if (!level.getBlockState(baixo).isFaceSturdy(level, baixo, Direction.UP)) {
					continue;
				}
				level.setBlock(pos, BlocosDa4R.FURO_DA_MALHA.defaultBlockState()
						.setValue(HorizontalDirectionalBlock.FACING, Direction.from2DDataValue(Math.floorMod(f.x() * 7 + f.z() * 3, 4)))
						.setValue(BlocosDa4R.FORMA_4, f.forma()), 2);
				fez = true;
			}
		}
		return fez;
	}
}
