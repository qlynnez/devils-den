package com.devilsden.ruinas.militar;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.BlocosDoAeroporto;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.ObrasDaIndustria;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A QUEDA DO HELICÓPTERO NO ERMO (a decoração parte 3, a frente 2B, 30/10/2026; a ficha MI 40; tudo PROPOSTA do agente): raríssima, 1 a cada
 * ~6 bases (pela semente da base), no ermo a 180 a 360 blocos do núcleo dela, perto de uma rodovia (a até 160) e nunca nela (a 40 ou mais), longe
 * das cidades, dos trilhos e de todo sítio de antes. O SÍTIO (no molde do QuedasDoMundo, pequeno): o ASSENTO do helicóptero no chão aplainado
 * (a mediana do chão cru, a volta em smoothstep), o SULCO de 10 a 18 blocos atrás dele (o fundo revirado, a terra jogada dos lados), o CHÃO
 * QUEIMADO debaixo e em manchas (o queimado estático: nada aceso), e o jeito: DE LADO no fim do sulco, CAPOTADO com os esquis para cima, DE
 * NARIZ contra a rocha (o afloramento de pedra que o sítio põe) ou, perto do bloqueio da base, COM A REDE de camuflagem caída ao lado;
 * em 30%, o rádio de campanha largado perto (a tripulação saiu: ninguém à vista). O helicóptero é do mod Carros (Militares.montar no grau 2,
 * NaBase.daQueda), no ponto e no chão desta conta. É o NÍVEL 8 da ordem de leitura: lê todos os sítios de antes (as bases, os bloqueios, os
 * presídios, os aterros, a energia, as minas) e nenhum de antes a lê; a Terra não põe a cratera nem o espinho dela no sítio (o terreno
 * reservado). Na regra de antes da Campanha, nenhuma.
 */
public final class QuedasDeHelicoptero {
	/** A chance de uma base ter a queda perto (1 em ~6). */
	static final double CHANCE = 1 / 6.0;
	/** O raio do assento (o chão aplainado) e o da volta ao chão de antes. */
	static final int ASSENTO = 6;
	static final int VOLTA = 10;
	/** O rádio de campanha largado perto em 30%. */
	static final double RADIO = 0.30;

	public enum Jeito {
		DE_LADO, CAPOTADO, DE_NARIZ, COM_REDE
	}

	/**
	 * Uma queda: o meio do helicóptero (x, z), o y do topo do chão do assento, o rumo do jogo (o nariz para o fim do sulco), o passo (dx, dz)
	 * do sulco para a frente, o comprimento do sulco, o jeito, se tem o rádio, a semente e a semente da base (a pintura).
	 */
	public record Queda(int x, int z, int y, float rumo, double dx, double dz, int sulco, Jeito jeito, boolean radio, long semente, long base) {
		/** O retângulo {x0, z0, x1, z1} do sítio (o assento com a volta e o sulco com a terra jogada). */
		public int[] caixa() {
			double sx = this.x + 0.5 - this.dx * (this.sulco + 4);
			double sz = this.z + 0.5 - this.dz * (this.sulco + 4);
			int x0 = (int) Math.floor(Math.min(this.x - VOLTA, sx - 3));
			int z0 = (int) Math.floor(Math.min(this.z - VOLTA, sz - 3));
			int x1 = (int) Math.ceil(Math.max(this.x + VOLTA, sx + 3));
			int z1 = (int) Math.ceil(Math.max(this.z + VOLTA, sz + 3));
			return new int[] {x0, z0, x1, z1};
		}

		/** A distância da coluna ao meio do assento. */
		double doMeio(int px, int pz) {
			return Math.hypot(px + 0.5 - (this.x + 0.5), pz + 0.5 - (this.z + 0.5));
		}

		/** A coluna está no sulco? (a fração ao longo dele, de 0 o começo a 1 o assento, e o lado de través) */
		double[] noSulco(int px, int pz) {
			double ax = this.x + 0.5 - this.dx * (this.sulco + 3);
			double az = this.z + 0.5 - this.dz * (this.sulco + 3);
			double rx = px + 0.5 - ax;
			double rz = pz + 0.5 - az;
			double t = rx * this.dx + rz * this.dz;
			double l = -rx * this.dz + rz * this.dx;
			return new double[] {t / (this.sulco + 3), l};
		}

	}

	/** Os motivos das recusas dos candidatos (o teste e o /dd campanha contar). */
	public static final Map<String, Integer> MOTIVOS = new ConcurrentHashMap<>();

	private final BasesDoMundo bases;
	private final Rodovias rodovias;
	private final Map<Long, Optional<Queda>> porBase = new ConcurrentHashMap<>();

	private QuedasDeHelicoptero(Rodovias r) {
		this.rodovias = r;
		this.bases = r.bases();
	}

	/** As quedas do mundo do Rodovias (feitas uma vez e guardadas nele: o sitioDaVariacao). */
	public static QuedasDeHelicoptero de(Rodovias r) {
		return r.sitioDaVariacao(QuedasDeHelicoptero.class, QuedasDeHelicoptero::new);
	}

	/** A queda perto de uma base (ou null), feita uma vez. */
	public Queda daBase(PlantaDaBase p) {
		if (Campanha.deAntes()) {
			return null;
		}
		long chave = p.sitio().cidade().semente();
		Optional<Queda> q = this.porBase.get(chave);
		if (q == null) {
			if (this.porBase.size() > 512) {
				this.porBase.clear();
			}
			q = Optional.ofNullable(this.escolher(p));
			this.porBase.putIfAbsent(chave, q);
		}
		return q.orElse(null);
	}

	/** As quedas cujo sítio encosta no retângulo (com a folga). */
	public List<Queda> perto(int x0, int z0, int x1, int z1, double folga) {
		List<Queda> saida = new ArrayList<>();
		if (Campanha.deAntes()) {
			return saida;
		}
		for (PlantaDaBase p : this.bases.perto(x0 - 420, z0 - 420, x1 + 420, z1 + 420, 0)) {
			Queda q = this.daBase(p);
			if (q == null) {
				continue;
			}
			int[] c = q.caixa();
			if (c[0] - folga <= x1 && c[2] + folga >= x0 && c[1] - folga <= z1 && c[3] + folga >= z0) {
				saida.add(q);
			}
		}
		return saida;
	}

	/** O terreno reservado (a Terra não põe a cratera nem o espinho dela no sítio). */
	public boolean reservado(int x0, int z0, int x1, int z1) {
		return !this.perto(x0, z0, x1, z1, 0).isEmpty();
	}

	/** O lugar da queda da base: o primeiro candidato que serve, a 180 a 360 do meio do núcleo, nos 24 rumos a partir do sorteado. */
	Queda escolher(PlantaDaBase p) {
		Bases.Sitio s = p.sitio();
		Povoados povoados = this.bases.povoados();
		long semente = Povoados.mistura(s.semente() ^ Campanha.SAL ^ Campanha.C_QUEDA * 0x9E37_79B9_7F4A_7C15L);
		SplittableRandom r = new SplittableRandom(semente);
		if (r.nextDouble() >= CHANCE) {
			return null;
		}
		MOTIVOS.merge("sorteada", 1, Integer::sum);
		BloqueiosMilitares.Leitura ler = this.bases.leitura();
		double cx = (s.x0() + s.x1()) / 2.0;
		double cz = (s.z0() + s.z1()) / 2.0;
		double giro = r.nextDouble() * Math.PI * 2;
		double rumoDoSulco = r.nextDouble() * Math.PI * 2;
		double dx = Math.cos(rumoDoSulco);
		double dz = Math.sin(rumoDoSulco);
		int sulco = 10 + r.nextInt(9);
		double uJeito = r.nextDouble();
		boolean radio = r.nextDouble() < RADIO;
		for (int d : new int[] {180, 240, 300, 360}) {
			for (int k = 0; k < 24; k++) {
				double a = giro + k * Math.PI * 2 / 24;
				int x = (int) Math.floor(cx + Math.cos(a) * d);
				int z = (int) Math.floor(cz + Math.sin(a) * d);
				Queda q = new Queda(x, z, 0, 0, dx, dz, sulco, Jeito.DE_LADO, radio, semente, s.semente());
				Integer h = this.serve(q, ler, povoados);
				if (h == null) {
					continue;
				}
				// o jeito: perto do bloqueio do acesso, às vezes com a rede; senão de lado, capotado ou de nariz
				boolean pertoDoBloqueio = p.bloqueio() != null && Math.hypot(p.bloqueio().x() - x, p.bloqueio().z() - z) < 300;
				Jeito j = pertoDoBloqueio && uJeito < 0.35 ? Jeito.COM_REDE : uJeito < 0.45 ? Jeito.DE_LADO : uJeito < 0.72 ? Jeito.CAPOTADO : Jeito.DE_NARIZ;
				float rumo = (float) Math.toDegrees(Math.atan2(-dx, dz));
				return new Queda(x, z, h, rumo, dx, dz, sulco, j, radio, semente, s.semente());
			}
		}
		return null;
	}

	/** O sítio serve? (o y do assento, a mediana do chão cru; null se não) */
	private static Integer recusa(String motivo) {
		MOTIVOS.merge(motivo, 1, Integer::sum);
		return null;
	}

	Integer serve(Queda q, BloqueiosMilitares.Leitura ler, Povoados povoados) {
		int[] c = q.caixa();
		double px = q.x() + 0.5;
		double pz = q.z() + 0.5;
		// longe das cidades, dos trilhos e de todo sítio de antes
		for (Povoados.Povoado o : ler.cidadesPerto(px, pz)) {
			if (o.distancia(px, pz) < o.raio() + 80) {
				return recusa("cidade");
			}
		}
		if (ler.trilhoPerto(px, pz, 40)) {
			return recusa("trilho");
		}
		// as bases: o núcleo (a 40) e o acesso (a 30) de cada uma (a caixa do alcance de cada base, com o acesso, é grande demais: o ermo em
		// volta dela ficaria todo de fora); os acampamentos e as peças dos bloqueios (a caixa deles, a 16)
		for (PlantaDaBase o : this.bases.perto(c[0] - 64, c[1] - 64, c[2] + 64, c[3] + 64, 0)) {
			Bases.Sitio s = o.sitio();
			double[] a = o.acesso();
			for (int[] k : new int[][] {{c[0], c[1]}, {c[2], c[1]}, {c[0], c[3]}, {c[2], c[3]}, {q.x(), q.z()}}) {
				if (com.devilsden.ruinas.industria.Industrias.distancia(s.x0(), s.z0(), s.x1(), s.z1(), k[0], k[1]) < 40) {
					return recusa("base");
				}
				if (a != null && com.devilsden.ruinas.povoado.Roteador.distanciaAoSegmento(k[0], k[1], a[0], a[1], a[2], a[3]) < 30) {
					return recusa("acesso da base");
				}
			}
		}
		List<int[]> evitar = new ArrayList<>(ler.evitar(c[0], c[1], c[2], c[3], 16));
		evitar.removeIf(e -> {
			for (Bases.Sitio s : this.bases.bases().sitiosPerto(c[0], c[1], c[2], c[3], 16)) {
				if (java.util.Arrays.equals(e, s.alcance())) {
					return true;
				}
			}
			return false;
		});
		if (!evitar.isEmpty() || !this.bases.bloqueiosPerto(c[0], c[1], c[2], c[3], 16).isEmpty()) {
			return recusa("sítio ou bloqueio");
		}
		Rodovias r = this.rodovias;
		if (r.presidios().reservado(c[0] - 16, c[1] - 16, c[2] + 16, c[3] + 16)
				|| com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo.de(r).reservado(c[0] - 16, c[1] - 16, c[2] + 16, c[3] + 16)
				|| com.devilsden.ruinas.energia.SubestacoesDoMundo.de(r).reservado(c[0] - 16, c[1] - 16, c[2] + 16, c[3] + 16)
				|| com.devilsden.ruinas.energia.LinhasDoMundo.de(r).reservado(c[0] - 16, c[1] - 16, c[2] + 16, c[3] + 16)
				|| com.devilsden.ruinas.mineradora.MineradorasDoMundo.de(r).reservado(c[0] - 16, c[1] - 16, c[2] + 16, c[3] + 16)) {
			return recusa("sítio de depois");
		}
		// perto de uma rodovia (a até 160 do meio) e longe de todas (40 de cada canto do sítio)
		boolean perto = false;
		for (Trecho t : ler.rodoviasPerto(c[0] - 160, c[1] - 160, c[2] + 160, c[3] + 160, 0)) {
			for (int[] k : new int[][] {{c[0], c[1]}, {c[2], c[1]}, {c[0], c[3]}, {c[2], c[3]}, {q.x(), q.z()}}) {
				Povoados.Posicao pos = Povoados.posicao(t, k[0] + 0.5, k[1] + 0.5);
				if (pos != null && Math.abs(pos.lado()) < 40) {
					return recusa("na rodovia");
				}
			}
			Povoados.Posicao pos = Povoados.posicao(t, px, pz);
			perto |= pos != null && Math.abs(pos.lado()) < 160;
		}
		if (!perto) {
			return recusa("longe da rodovia");
		}
		// o chão do assento varia até 3 (a mediana fica o y)
		List<Integer> chaos = new ArrayList<>();
		for (int du = -ASSENTO; du <= ASSENTO; du += 3) {
			for (int dv = -ASSENTO; dv <= ASSENTO; dv += 3) {
				chaos.add(ler.chao(q.x() + du, q.z() + dv));
			}
		}
		chaos.sort(Integer::compare);
		if (chaos.get(chaos.size() - 1) - chaos.get(0) > 3) {
			return recusa("chão torto");
		}
		return chaos.get(chaos.size() / 2);
	}

	// ================================================================================================ no chunk
	/** As quedas neste chunk: o assento aplainado, o sulco, o chão queimado, a rocha, o rádio e a rede; diz se mexeu em algo. */
	public static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		// a folga de 4: a rocha do de nariz passa da caixa do sítio na frente (30/10/2026); a coluna e os miúdos só mexem no que é deles
		List<Queda> perto = de(rodovias).perto(x0, z0, x0 + 15, z0 + 15, 4);
		if (perto.isEmpty()) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (Queda q : perto) {
			for (int x = x0; x <= x0 + 15; x++) {
				for (int z = z0; z <= z0 + 15; z++) {
					fez |= coluna(level, pos, q, x, z);
				}
			}
			fez |= miudos(level, pos, q, x0, z0);
		}
		return fez;
	}

	/** O dado de 0 a 1 da coluna (a semente da queda e o canal). */
	static double dado(Queda q, int x, int z, int canal) {
		long h = Povoados.mistura(q.semente() ^ (x * 0x9E3779B97F4A7C15L) ^ (z * 0xC2B2AE3D27D4EB4FL) ^ canal);
		return (h >>> 11) * 0x1.0p-53;
	}

	private static boolean coluna(WorldGenLevel level, BlockPos.MutableBlockPos pos, Queda q, int x, int z) {
		double d = q.doMeio(x, z);
		double[] s = q.noSulco(x, z);
		boolean noSulco = s[0] >= 0 && s[0] <= 1 && Math.abs(s[1]) <= 2.6;
		if (d > VOLTA && !noSulco) {
			return false;
		}
		int natural = Estrada.chao(level, pos, x, z);
		if (!level.getFluidState(pos.set(x, natural + 1, z)).isEmpty()) {
			return false;
		}
		BlockState topo = level.getBlockState(pos.set(x, natural, z));
		if (topo.isAir() || !topo.getFluidState().isEmpty()) {
			topo = Blocks.COARSE_DIRT.defaultBlockState();
		}
		BlockState embaixo = level.getBlockState(pos.set(x, natural - 1, z));
		BlockState aterro = embaixo.isAir() || !embaixo.getFluidState().isEmpty() ? topo : embaixo;
		BlockState revirada = Blocks.COARSE_DIRT.defaultBlockState();
		int alvo = natural;
		if (d <= ASSENTO) {
			alvo = q.y();
		} else if (d <= VOLTA) {
			double t = (d - ASSENTO) / (VOLTA - ASSENTO);
			double suave = t * t * (3 - 2 * t);
			alvo = (int) Math.round(q.y() + (natural - q.y()) * suave);
		}
		for (int y = natural; y < alvo; y++) {
			level.setBlock(pos.set(x, y, z), aterro, 2);
		}
		Estrada.limparAcima(level, pos, x, alvo + 1, z);
		boolean queimado = d <= 4.5 && dado(q, x, z, 1) < 0.75 || noSulco && dado(q, x, z, 2) < 0.35 + 0.3 * s[0];
		BlockState queima = BlocosDoAeroporto.CHAO_QUEIMADO.defaultBlockState();
		if (noSulco && d > 3) {
			// o sulco: o fundo um abaixo (dois no meio da segunda metade), revirado; a terra jogada dos lados
			double l = Math.abs(s[1]);
			if (l <= 1.4) {
				int fundo = s[0] > 0.5 && l < 0.6 ? 2 : 1;
				for (int y = alvo - fundo + 1; y <= alvo; y++) {
					level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), 2);
				}
				level.setBlock(pos.set(x, alvo - fundo, z), queimado ? queima : revirada, 2);
				return true;
			}
			level.setBlock(pos.set(x, alvo, z), topo, 2);
			if (dado(q, x, z, 3) < 0.7 && level.getBlockState(pos.set(x, alvo + 1, z)).canBeReplaced()) {
				level.setBlock(pos, revirada, 2);
			}
			return true;
		}
		level.setBlock(pos.set(x, alvo, z), queimado ? queima : topo, 2);
		return true;
	}

	/** A rocha (o de nariz), o rádio largado perto e a rede caída (o perto do bloqueio), só nas colunas do chunk. */
	private static boolean miudos(WorldGenLevel level, BlockPos.MutableBlockPos pos, Queda q, int x0, int z0) {
		boolean fez = false;
		if (q.jeito() == Jeito.DE_NARIZ) {
			fez |= rocha(level, pos, q, x0, z0);
		}
		SplittableRandom r = new SplittableRandom(q.semente() ^ 0x2B0B_0001L);
		if (q.radio()) {
			double a = r.nextDouble() * Math.PI * 2;
			int x = (int) Math.floor(q.x() + 0.5 + Math.cos(a) * 5.5);
			int z = (int) Math.floor(q.z() + 0.5 + Math.sin(a) * 5.5);
			fez |= porNoChao(level, pos, x, z, x0, z0, Material.RADIO_DE_CAMPANHA, r.nextInt(4), Campanha.formaDoRadio(r));
		}
		if (q.jeito() == Jeito.COM_REDE) {
			// a rede caída ao lado (30/10/2026, a revisão do integrador: as 4 trouxas de antes, baixas e da cor do chão, não apareciam na foto):
			// o pano estendido no chão de través do helicóptero, de 3 a 5 do eixo e 3 para cada lado ao longo dele, a borda comida, uma ou
			// outra trouxa; o lado e a cor pela semente
			int cor = r.nextBoolean() ? 1 : 0;
			double lado = r.nextBoolean() ? 1 : -1;
			for (int ao = -3; ao <= 3; ao++) {
				for (int at = 3; at <= 5; at++) {
					double borda = Math.abs(ao) / 3.5 + (at - 3) / 3.0;
					boolean tem = r.nextDouble() < 0.97 - 0.4 * borda;
					int jeito = r.nextDouble() < 0.2 ? 3 : 0;
					int rumo = r.nextInt(4);
					if (!tem) {
						continue;
					}
					double px = q.x() + 0.5 + q.dx() * ao - q.dz() * at * lado;
					double pz = q.z() + 0.5 + q.dz() * ao + q.dx() * at * lado;
					fez |= porNoChao(level, pos, (int) Math.floor(px), (int) Math.floor(pz), x0, z0, Material.REDE, rumo, Material.rede(cor, jeito));
				}
			}
		}
		return fez;
	}

	/**
	 * A ROCHA do de nariz (30/10/2026, a revisão do integrador: a coluna lisa de 2 × 2 parecia um pilar de concreto): o afloramento natural
	 * na frente do nariz, a face de cá a ~5,8 do meio do assento (onde o nariz encosta). A base larga e irregular (de 4 a 6 de diâmetro, a
	 * elipse torta, a borda comida), afinando até o topo (de 4 a 6 de alto, o topo fora do meio: os degraus tortos), cada coluna no chão dela;
	 * a pedra misturada (a pedra, o pedregulho, o andesito; o cascalho no pé; a pedra do chão do lugar, se o chão é de pedra) e um ou outro
	 * bloco faltando no alto. Tudo pela semente da queda: uma rocha diferente em cada queda.
	 */
	private static boolean rocha(WorldGenLevel level, BlockPos.MutableBlockPos pos, Queda q, int x0, int z0) {
		SplittableRandom r = new SplittableRandom(q.semente() ^ 0x2B0B_0002L);
		double rt = 2.0 + r.nextDouble();
		double rl = 2.0 + r.nextDouble();
		int alto = 4 + r.nextInt(3);
		double giro = (r.nextDouble() - 0.5) * 0.9;
		double topoT = (r.nextDouble() - 0.5) * 1.2;
		double topoL = (r.nextDouble() - 0.5) * 1.2;
		double cx = q.x() + 0.5 + q.dx() * (5.8 + rt);
		double cz = q.z() + 0.5 + q.dz() * (5.8 + rt);
		BlockState[] pedras = {Blocks.STONE.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), Blocks.ANDESITE.defaultBlockState(),
				Blocks.STONE.defaultBlockState(), Blocks.ANDESITE.defaultBlockState()};
		double cos = Math.cos(giro);
		double sin = Math.sin(giro);
		boolean fez = false;
		for (int x = (int) Math.floor(cx - 5); x <= (int) Math.ceil(cx + 5); x++) {
			for (int z = (int) Math.floor(cz - 5); z <= (int) Math.ceil(cz + 5); z++) {
				if (x < x0 || x > x0 + 15 || z < z0 || z > z0 + 15) {
					continue;
				}
				double ex = x + 0.5 - cx;
				double ez = z + 0.5 - cz;
				double t = ex * q.dx() + ez * q.dz();
				double l = -ex * q.dz() + ez * q.dx();
				double t2 = t * cos - l * sin;
				double l2 = t * sin + l * cos;
				double rr = Math.hypot(t2 / rt, l2 / rl);
				if (rr > 0.9 + dado(q, x, z, 5) * 0.3) {
					continue;
				}
				double rTopo = Math.hypot((t2 - topoT) / rt, (l2 - topoL) / rl);
				int h = (int) Math.round(alto * (1 - 0.8 * rTopo) + (dado(q, x, z, 6) - 0.5) * 1.8);
				h = Math.max(1, Math.min(alto, h));
				int chao = Estrada.chao(level, pos, x, z);
				BlockState local = level.getBlockState(pos.set(x, chao, z));
				boolean dePedra = local.getMapColor(level, pos) == net.minecraft.world.level.material.MapColor.STONE
						&& local.isCollisionShapeFullBlock(level, pos);
				for (int y = 1; y <= h; y++) {
					double u = dado(q, x, z, 10 + y);
					BlockState s;
					if (y == 1 && u < 0.3) {
						s = Blocks.GRAVEL.defaultBlockState();
					} else if (dePedra && u > 0.7) {
						s = local;
					} else {
						s = pedras[(int) (dado(q, x, z, 20 + y) * pedras.length)];
					}
					level.setBlock(pos.set(x, chao + y, z), s, 2);
				}
				fez = true;
			}
		}
		return fez;
	}

	private static boolean porNoChao(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int x0, int z0, Material m, int rumo, int extra) {
		if (x < x0 || x > x0 + 15 || z < z0 || z > z0 + 15) {
			return false;
		}
		int topo = Estrada.chao(level, pos, x, z);
		if (!level.getBlockState(pos.set(x, topo, z)).isFaceSturdy(level, pos, net.minecraft.core.Direction.UP)
				|| !level.getBlockState(pos.set(x, topo + 1, z)).canBeReplaced()) {
			return false;
		}
		level.setBlock(pos.set(x, topo + 1, z), ObrasDaIndustria.estado(m, rumo, extra, new com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada(
				new com.devilsden.ruinas.industria.Obra.Pronta(1, 1, 1, new short[1][]), 0, 0, 0, com.devilsden.ruinas.cidade.Predio.Frente.NORTE)), 2);
		return true;
	}
}
