package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo.Cena;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo.LugarDoCaminhao;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora;
import com.devilsden.ruinas.povoado.Povoados;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * O FORA DE ESTRADA NA OFICINA DA MINA (a 2ª parte da frente 4C, 12/11/2026; o corte da 1C: a lista, `caminhao_fora_de_estrada`, "na oficina
 * sem os pneus de trás, nos cavaletes"). A mina é das Ruínas (a 1M; a 3O pôs as obras: a guarita, a cancela e, na grande, a OFICINA de 12 x 20
 * com o portão de um lado); o contrato dela já dá o lugar NA_OFICINA (o caminhão de dentro da oficina da grande, que o NaMineradora põe de
 * rodas, parado, desde a 1C). Daqui, em NOS_CAVALETES dessas oficinas (pela semente do caminhão e o SAL: a troca NO LUGAR, a mesma pose, a
 * mesma pintura, o mesmo número), ele fica:
 * <ul>
 * <li>SEM OS PNEUS DE TRÁS: a base 9 esconde o "falta_1" do modelo (os quatro pneus da dupla de trás e as caixas de roda deles:
 * lab/veiculos/caminhao_fora_de_estrada.py);</li>
 * <li>NOS CAVALETES: o acessório "tras_nos_cavaletes" (os dois cavaletes debaixo do eixo de trás, no lugar do pneu de dentro, a sela no eixo, e
 * os cubos das rodas à mostra); o caminhão não desce (o eixo fica na altura em que o pneu o segurava);</li>
 * <li>com os PNEUS GIGANTES DE PÉ encostados na parede de dentro da oficina, perto do eixo de trás (1 ou 2, DOIS_PNEUS: o com o aro ou o
 * gasto; o bloco da 3O, BlocosDaMineradora.PNEU_GIGANTE, de pé, 2 x 2, a face para dentro da oficina): só onde a parede atrás é de chapa ou
 * de viga (não no portão nem no buraco do estrago), o piso é o concreto da oficina, as duas colunas e as duas alturas são o ar da obra e há
 * uma coluna livre entre o pneu e o caminhão. O primeiro na parede mais perto do eixo; o segundo, na outra parede (ou na mesma, com uma coluna
 * de folga).</li>
 * </ul>
 * OS AMASSADOS: o fora de estrada não amassa (o "amassa" do modelo é falso desde a 1C, e fica: as formas do lab/amassados.py nascem das peças
 * dos carros e da frente reta, e a caçamba dele é da base 9; ligar mudaria o tombado de antes, que hoje filtra a raspada). A ferrugem é a de
 * hoje (o sorteio da Frota). Conta pura, guardada pela mina; fora da RegraDa4C2, nada (o caminhão de rodas de antes).
 */
public final class OficinaDaMina4C2 {
	public static final long SAL = 0xCA77_0094L;
	/** As oficinas (o lugar NA_OFICINA, uma por mina grande) com o caminhão nos cavaletes (proposta do agente; raro: até 60% dos lugares). */
	static final double NOS_CAVALETES = 0.55;
	/** Os pneus gigantes de pé: 2 em DOIS_PNEUS das oficinas com o caminhão nos cavaletes, senão 1. */
	static final double DOIS_PNEUS = 0.55;
	/** A base 9 do caminhão nos cavaletes: o bit do "falta_1" (os pneus de trás e as caixas de roda deles). */
	static final int SEM_OS_PNEUS_DE_TRAS = 1 << 1;
	/** O alcance da busca das minas (o do caminhão e o dos pneus encostados: a oficina inteira fica a até 7 do meio dele). */
	static final int ALCANCE = NaMineradora.ALCANCE + 2;
	/** O tamanho da oficina da grande (a obra da 3O, DesenhosDaMineradora.oficina). */
	static final int LU_DA_OFICINA = 12;
	static final int LV_DA_OFICINA = 20;

	/** Uma parte do pneu gigante de pé: a célula, a parte (a VARIANTE: 0 e 1 embaixo, 2 e 3 em cima, a coluna 1 à direita da FACING), a forma (0 com o aro, 2 gasto) e a FACING (para dentro da oficina). */
	public record ParteDoPneu(int x, int y, int z, int parte, int forma, Direction facing) {
	}

	/** A oficina com o caminhão nos cavaletes: o de antes (que sai), o de agora (que entra no lugar), a pose e as partes dos pneus encostados. */
	public record Oficina(Carro sai, Carro entra, Mecanismo pose, List<ParteDoPneu> pneus) {
	}

	private static final Map<Long, Optional<Oficina>> GUARDADAS = new ConcurrentHashMap<>();

	private OficinaDaMina4C2() {
	}

	static void esquecer() {
		GUARDADAS.clear();
	}

	// ============================================================================================ os ganchos do Estacionar
	/** O gancho do veiculosDoChunk: o caminhão da oficina de antes troca pelo dos cavaletes (no lugar), com a pose da base 9. */
	static void noChunk(Rodovias rodovias, int x0, int z0, List<Carro> carros, Map<Carro, Mecanismo> poses) {
		for (Oficina o : perto(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			int i = carros.indexOf(o.sai());
			if (i >= 0) {
				carros.set(i, o.entra());
				poses.put(o.entra(), o.pose());
			}
		}
	}

	/**
	 * O gancho do construir (depois dos pneus da 3C): as partes dos pneus de pé das oficinas perto que caem no chunk; cada uma só na célula livre
	 * (o ar, nunca um pedaço de veículo), a de baixo com a face de cima firme embaixo (o piso) e a de cima com a de baixo já posta (nada flutua).
	 */
	public static boolean porPneus(WorldGenLevel level, Rodovias rodovias, int x0, int z0, BlockPos.MutableBlockPos pos) {
		if (!RegraDa4C2.ativa()) {
			return false;
		}
		boolean fez = false;
		for (Oficina o : perto(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			for (ParteDoPneu p : o.pneus()) {
				if (p.x() < x0 || p.x() > x0 + 15 || p.z() < z0 || p.z() > z0 + 15) {
					continue;
				}
				BlockState aqui = level.getBlockState(pos.set(p.x(), p.y(), p.z()));
				if (!(aqui.isAir() || aqui.canBeReplaced()) || aqui.is(BlocosCarros.PARTE) || aqui.is(BlocosCarros.CARRO)) {
					continue;
				}
				BlockState baixo = level.getBlockState(pos.set(p.x(), p.y() - 1, p.z()));
				boolean apoiado = p.parte() < 2 ? baixo.isFaceSturdy(level, pos, Direction.UP) : baixo.is(com.devilsden.ruinas.BlocosDaMineradora.PNEU_GIGANTE);
				if (!apoiado) {
					continue;
				}
				BlockState pneu = com.devilsden.ruinas.BlocosDaMineradora.PNEU_GIGANTE.defaultBlockState()
						.setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, p.facing())
						.setValue(com.devilsden.ruinas.bloco.PecaComForma.FORMA, p.forma())
						.setValue(com.devilsden.ruinas.bloco.PecaComVariante.VARIANTE, p.parte());
				level.setBlock(pos.set(p.x(), p.y(), p.z()), pneu, 2);
				fez = true;
			}
		}
		return fez;
	}

	// ============================================================================================ a conta
	/** As oficinas com o caminhão nos cavaletes das minas que encostam no retângulo (alargado do alcance). */
	public static List<Oficina> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		return perto(MineradorasDoMundo.de(rodovias), x0, z0, x1, z1);
	}

	/** O mesmo, com as minas dadas (o teste). */
	static List<Oficina> perto(MineradorasDoMundo minas, int x0, int z0, int x1, int z1) {
		List<Oficina> l = new ArrayList<>();
		if (!RegraDa4C2.ativa()) {
			return l;
		}
		for (PlantaDaMineradora p : minas.perto(x0 - ALCANCE, z0 - ALCANCE, x1 + ALCANCE, z1 + ALCANCE, 0)) {
			daMina(minas, p).ifPresent(l::add);
		}
		return l;
	}

	/** Os caminhões nos cavaletes das minas que encostam no retângulo (a busca do /dd). */
	public static List<Carro> caminhoesPerto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Carro> l = new ArrayList<>();
		for (Oficina o : perto(rodovias, x0, z0, x1, z1)) {
			l.add(o.entra());
		}
		return l;
	}

	/** A oficina da mina 'p' com o caminhão nos cavaletes (guardada pelo canto do sítio), ou vazio: a pequena, sem o lugar ou o sorteio. */
	public static Optional<Oficina> daMina(MineradorasDoMundo minas, PlantaDaMineradora p) {
		if (GUARDADAS.size() > 512) {
			GUARDADAS.clear();
		}
		long k = ((long) p.sitio().x0() << 32) ^ (p.sitio().z0() & 0xFFFFFFFFL);
		Optional<Oficina> g = GUARDADAS.get(k);
		if (g == null) {
			g = Optional.ofNullable(calcular(minas, p));
			GUARDADAS.putIfAbsent(k, g);
		}
		return g;
	}

	/** O caminhão de antes do lugar NA_OFICINA da mina (o mesmo do NaMineradora.perto), ou null (a mina pequena não tem). */
	static Carro deAntes(MineradorasDoMundo minas, PlantaDaMineradora p) {
		for (LugarDoCaminhao l : p.lugaresDoCaminhao()) {
			if (l.cena() == Cena.NA_OFICINA) {
				return NaMineradora.caminhao(l, NaMineradora.daMina(minas, l));
			}
		}
		return null;
	}

	static Oficina calcular(MineradorasDoMundo minas, PlantaDaMineradora p) {
		Carro c = deAntes(minas, p);
		if (c == null) {
			return null;
		}
		SplittableRandom q = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL));
		if (q.nextDouble() >= NOS_CAVALETES) {
			return null;
		}
		Carro entra = c.comPintura(c.cor(), c.cor2(), c.extras() | c.tipo().bit("tras_nos_cavaletes"));
		Mecanismo pose = Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, SEM_OS_PNEUS_DE_TRAS));
		return new Oficina(c, entra, pose, pneusEncostados(p, entra, q));
	}

	/** A oficina da mina (a obra de 12 x 20 que tem o meio do caminhão), ou null. */
	static Colocada oficina(PlantaDaMineradora p, Carro c) {
		for (Colocada o : p.obras()) {
			int[] r = o.retangulo();
			if (o.obra().lu() == LU_DA_OFICINA && o.obra().lv() == LV_DA_OFICINA && c.x() >= r[0] && c.x() <= r[2] + 1 && c.z() >= r[1]
					&& c.z() <= r[3] + 1) {
				return o;
			}
		}
		return null;
	}

	/** A coluna (u, v) da oficina é de encostar: o piso firme, o ar nas duas alturas do pneu e a parede ('uParede') de chapa ou viga atrás. */
	private static boolean deEncostar(Obra.Pronta ob, int u, int v, int uParede) {
		return ob.em(u, 0, v).solido() && ob.em(u, 1, v) == Material.AR && ob.em(u, 2, v) == Material.AR && ob.em(uParede, 1, v).solido();
	}

	/** Nenhuma das 9 colunas em volta de (x, z) é do caminhão (uma coluna livre entre o pneu e ele)? */
	private static boolean longe(Set<Long> doCaminhao, int x, int z) {
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (doCaminhao.contains(Estacionar.coluna(x + dx, z + dz))) {
					return false;
				}
			}
		}
		return true;
	}

	/**
	 * Os pneus gigantes de pé encostados na parede de dentro da oficina, perto do eixo de trás do caminhão 'c' (1 ou 2): as partes de cada um
	 * (as duas colunas ao longo da parede, as duas alturas do chão do caminhão para cima). Nenhum se a oficina não tem um lugar de encostar.
	 */
	static List<ParteDoPneu> pneusEncostados(PlantaDaMineradora p, Carro c, SplittableRandom q) {
		int quantos = q.nextDouble() < DOIS_PNEUS ? 2 : 1;
		int[] formas = {q.nextBoolean() ? 0 : 2, q.nextBoolean() ? 0 : 2};
		Colocada of = oficina(p, c);
		if (of == null) {
			return List.of();
		}
		Obra.Pronta ob = of.obra();
		// as colunas do mundo de cada coluna local da oficina (a volta do Colocada.local)
		Map<Long, int[]> doMundo = new HashMap<>();
		int[] r = of.retangulo();
		for (int x = r[0]; x <= r[2]; x++) {
			for (int z = r[1]; z <= r[3]; z++) {
				int[] uv = of.local(x, z);
				doMundo.put(Estacionar.coluna(uv[0], uv[1]), new int[] {x, z});
			}
		}
		Set<Long> doCaminhao = new HashSet<>();
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			doCaminhao.add(Estacionar.coluna(cel.x(), cel.z()));
		}
		// o eixo de trás no local da oficina (o +z do modelo é a traseira)
		double[] eixo = NaMineradora3C.noMundo(c, new double[] {0, 0, c.tipo().eixoTras});
		int[] le = of.local((int) Math.floor(eixo[0]), (int) Math.floor(eixo[2]));
		// os lugares de encostar: a coluna de dentro de cada parede comprida (u 1 e lu - 2), duas colunas ao longo dela (v0 e v0 + 1)
		List<int[]> lugares = new ArrayList<>();
		for (int uParede : new int[] {0, ob.lu() - 1}) {
			int u = uParede == 0 ? 1 : ob.lu() - 2;
			for (int v0 = 1; v0 + 1 <= ob.lv() - 2; v0++) {
				if (!deEncostar(ob, u, v0, uParede) || !deEncostar(ob, u, v0 + 1, uParede)) {
					continue;
				}
				int[] a = doMundo.get(Estacionar.coluna(u, v0));
				int[] b = doMundo.get(Estacionar.coluna(u, v0 + 1));
				int[] w = doMundo.get(Estacionar.coluna(uParede, v0));
				if (a == null || b == null || w == null || !longe(doCaminhao, a[0], a[1]) || !longe(doCaminhao, b[0], b[1])) {
					continue;
				}
				// a distância (x 100) do meio do pneu (v0 + 1) ao meio da coluna do eixo
				lugares.add(new int[] {u, v0, uParede, (int) Math.round(Math.abs(v0 + 1 - (le[1] + 0.5)) * 100 + Math.abs(u - le[0]) * 10)});
			}
		}
		lugares.sort((x, y) -> Integer.compare(x[3], y[3]));
		List<int[]> escolhidos = new ArrayList<>();
		if (!lugares.isEmpty()) {
			int[] primeiro = lugares.get(0);
			escolhidos.add(primeiro);
			if (quantos == 2) {
				// o segundo: o melhor da outra parede; sem lugar nela, o melhor da mesma com uma coluna de folga entre os dois
				int[] outra = null;
				int[] mesma = null;
				for (int[] l : lugares) {
					if (l[2] != primeiro[2]) {
						outra = outra == null ? l : outra;
					} else if (Math.abs(l[1] - primeiro[1]) >= 3) {
						mesma = mesma == null ? l : mesma;
					}
				}
				int[] segundo = outra != null ? outra : mesma;
				if (segundo != null) {
					escolhidos.add(segundo);
				}
			}
		}
		List<ParteDoPneu> partes = new ArrayList<>();
		int y = of.y0() + 1;
		for (int k = 0; k < escolhidos.size(); k++) {
			int[] l = escolhidos.get(k);
			int[] a = doMundo.get(Estacionar.coluna(l[0], l[1]));
			int[] b = doMundo.get(Estacionar.coluna(l[0], l[1] + 1));
			int[] w = doMundo.get(Estacionar.coluna(l[2], l[1]));
			// a face para dentro da oficina: da parede para a coluna do pneu
			int dx = Integer.signum(a[0] - w[0]);
			int dz = Integer.signum(a[1] - w[1]);
			if (Math.abs(dx) + Math.abs(dz) != 1) {
				continue;
			}
			Direction f = dx > 0 ? Direction.EAST : dx < 0 ? Direction.WEST : dz > 0 ? Direction.SOUTH : Direction.NORTH;
			// a coluna 0 é a da esquerda: a 1 fica à direita da FACING
			Direction direita = f.getClockWise();
			boolean aPrimeiro = b[0] - a[0] == direita.getStepX() && b[1] - a[1] == direita.getStepZ();
			int[] c0 = aPrimeiro ? a : b;
			int[] c1 = aPrimeiro ? b : a;
			for (int parte = 0; parte < 4; parte++) {
				int[] col = (parte & 1) == 0 ? c0 : c1;
				partes.add(new ParteDoPneu(col[0], y + (parte >> 1), col[1], parte, formas[k], f));
			}
		}
		return List.copyOf(partes);
	}
}
