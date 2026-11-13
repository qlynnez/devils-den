package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PontosDeColeta;
import com.devilsden.ruinas.cidade.PostosDeSaude;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Rua4R;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;

/**
 * A RUA DA 4D (a decoração parte 3, a onda 4, a frente 4D, 13/11/2026; ⚑ os números são proposta do agente): os miúdos de fora dos prédios.
 * <ul>
 * <li>A OBRA PARADA (a parte da 4D da cena_obra_parada, RU 36, e o corte 9): nas células livres da obra da 4R (o contrato Rua4R.obrasParadas:
 * na vala, a calçada da coluna da manilha e do monte que sobraram; no tapume, a 2ª fileira do lote atrás dele), de 1 a 3 miúdos da 3D por
 * obra: o CARRINHO DE MÃO (40%: de pé, com o entulho, a massa, o saco, sem a roda) e o MATERIAL DE OBRA (os sacos de cimento empedrados, o
 * tijolo, o bloco, as telhas, a pilha desmoronada); e junto da CAÇAMBA DE ENTULHO da 3R (a LA 3: "na calçada da casa em reforma, junto da
 * caçamba"), os sacos de cimento em 40% delas, 1 ou 2 na calçada em volta. O y: na vala e na caçamba, o topo da calçada pela conta da rua
 * (Mobiliar.topo, sem ler o mundo); no tapume, o piso do lote vazio, conferido no mundo (o chão firme embaixo, o ar no bloco);</li>
 * <li>O CORTE 10, O BOTA-FORA GRANDE DO TERRENO BALDIO (a cena_bota_fora, RU 12, da 3I: a mesma cena do Rua3I.botaFora da calçada, o λ
 * conta junto): em BOTA_FORA_NO_LOTE dos lotes vazios da vila e da metrópole (os da 4R: o lotesVazios das plantas), fora dos que viraram
 * posto de saúde e dos que têm o tapume, de 8 a 15 coisas espalhadas no lote (a mudança, a reforma, a limpeza de casa) e de 2 a 4 pneus; o
 * y é o piso do lote, conferido no mundo;</li>
 * <li>O CORTE 5, O LIXO ACUMULADO NO TÉRREO ABERTO (da 3I; a ficha RU 9: o saguão da torre, o corredor do shopping): em 15% das torres e
 * dos shoppings, o lixo que o vento empurrou pela vitrine estilhaçada (o vidro quebrado no Volume, na fachada virada contra o vento da
 * cidade: a base 8) amontoado por dentro, nas células do térreo coladas nela e livres (o alto e o baixo, o chão de pó), de 1 a 4; no
 * Mobiliar.construir, depois da calçada da 4A (a conta: noTerreo).</li>
 * </ul>
 * A conta (miudos) é pura e guardada por cidade no contrato da 4R; o mundo (construir, chamado pelo LixoNasRuas.daCidade depois da rua da
 * 3I) só põe o que cai no chunk, onde o Mobiliar.cabe deixa (o ar, a face firme, nenhum veículo). Na regra de antes, nada.
 */
public final class Rua4D {
	/** Um miúdo da rua: a célula, o móvel, o rumo, o estado, a variante e o y pela conta (Integer.MIN_VALUE: o do lote, conferido no mundo). */
	public record Miudo(int x, int z, Mobilia mobilia, int rumo, Mobilia.Estado estado, int variante, int y, String de) {
	}

	static final long CHAVE_DA_OBRA = 0x4DB0_0B4AL;
	static final long CHAVE_DA_CACAMBA = 0x4DCA_CA3BL;
	/** O carrinho de mão (o resto, o material de obra) entre os miúdos da obra. */
	static final double CARRINHO_NA_OBRA = 0.40;
	/** Os sacos junto da caçamba de entulho (por caçamba). */
	static final double SACOS_NA_CACAMBA = 0.40;
	/** O lixo acumulado no térreo aberto (por torre e por shopping com a vitrine estilhaçada do lado do vento). */
	static final double LIXO_NO_TERREO = 0.15;
	static final long CHAVE_DO_TERREO = 0x4D7E_44E0L;
	/** O bota-fora grande por lote vazio (a cena rara: o λ medido no Frente4DTest, com o da calçada da 3I). */
	static final double BOTA_FORA_NO_LOTE = 0.01;
	static final long CHAVE_DO_BOTA_FORA = 0x4DB0_7AF0L;
	/** As coisas do bota-fora (a mudança, a reforma, a limpeza de casa: as do Rua3I.botaFora) e a variante de cada uma. */
	private static final Object[][] DO_BOTA_FORA = {{Mobilia.COLCHAO_NO_CHAO, 0}, {Mobilia.CAIXA_DE_PAPELAO, 0}, {Mobilia.SOFA, 0},
			{Mobilia.CADEIRA_DE_MADEIRA, 0}, {Mobilia.SACOS_DE_LIXO, 0}, {Mobilia.ENTULHO_SOLTO, 0}, {Mobilia.PRIVADA, 0}, {Mobilia.PIA_DE_BANHEIRO, 0},
			{Mobilia.VASO_DE_PLANTA_SECA, 0}, {Mobilia.TV_DE_TUBO, 0}, {Mobilia.TAPETE_SUJO, 1}, {Mobilia.SACO_DE_LIXO_RASGADO, -1},
			{Mobilia.SACO_DE_LIXO, 0}, {Mobilia.POLTRONA, 0}, {Mobilia.CAIXA_DE_PAPELAO, 0}, {Mobilia.ENTULHO_SOLTO, 0}};

	private Rua4D() {
	}

	private static double dado(long a, long b, long chave) {
		return Interiores.dado(Povoados.mistura(a * 0x9E3779B97F4A7C15L ^ b), Interiores4D.SAL, chave);
	}

	/** A variante do carrinho de mão na rua (de pé, o entulho, a massa, o saco; sem a roda: o encostado não, sem a parede). */
	static int varianteDoCarrinho(double u) {
		return u < 0.3 ? 0 : u < 0.55 ? 1 : u < 0.72 ? 2 : u < 0.88 ? 3 : 6;
	}

	/**
	 * OS MIÚDOS DA OBRA PARADA E DA CAÇAMBA de uma cidade (a conta pura, para o teste e o mundo): os das obras (de 1 a 3 por obra, nas células
	 * livres dela, sem repetir) e os da caçamba de entulho (só as do retângulo dado, para não varrer a cidade: x0..x1, z0..z1).
	 */
	public static List<Miudo> miudos(Rodovias r, Povoado c, int x0, int z0, int x1, int z1) {
		List<Miudo> l = new ArrayList<>();
		if (!RegraDa4D.ativa()) {
			return l;
		}
		PlantaDaMetropole metro = null;
		for (Rua4R.ObraParada o : Rua4R.obrasParadas(r, c)) {
			if (o.livres().isEmpty() || o.x1() + 4 < x0 || o.x0() - 4 > x1 || o.z1() + 4 < z0 || o.z0() - 4 > z1) {
				continue;
			}
			boolean tapume = o.tipo() == Rua4R.TipoDaObra.TAPUME;
			int piso = Integer.MIN_VALUE;
			if (tapume) {
				if (metro == null && c.tipo() == Povoados.Tipo.METROPOLE) {
					metro = r.plantaDaMetropole(c);
				}
				piso = pisoDoLote(metro, o.livres().get(0));
				if (piso == Integer.MIN_VALUE) {
					continue;
				}
			}
			// na vala, só as livres na calçada pela conta da rua (o topo inteiro: a meia-laje e a beira da esquina, não; o mundo usa a mesma conta)
			List<int[]> livres = new ArrayList<>();
			List<Trecho> vias = tapume ? null : r.trechosPerto(o.x0() - 4, o.z0() - 4, o.x1() + 4, o.z1() + 4);
			for (int[] cel : o.livres()) {
				if (tapume || naCalcada(r, vias, cel[0], cel[1]) != null) {
					livres.add(cel);
				}
			}
			int n = Math.min(livres.size(), 1 + (int) (dado(o.x0(), o.z0(), CHAVE_DA_OBRA) * 3));
			for (int k = 0; k < n && !livres.isEmpty(); k++) {
				int[] cel = livres.remove((int) (dado(o.x0() + k, o.z0(), CHAVE_DA_OBRA + 1) * livres.size()));
				double u = dado(cel[0], cel[1], CHAVE_DA_OBRA + 2);
				double w = dado(cel[1], cel[0], CHAVE_DA_OBRA + 3);
				int rumo = (int) (dado(cel[0], cel[1], CHAVE_DA_OBRA + 4) * 4);
				Mobilia m = u < CARRINHO_NA_OBRA ? Mobilia.CARRINHO_DE_MAO : Mobilia.MATERIAL_DE_OBRA;
				int v = m == Mobilia.CARRINHO_DE_MAO ? varianteDoCarrinho(w) : Obra3D.varianteDoMaterial(new java.util.SplittableRandom(
						Povoados.mistura((long) cel[0] << 32 ^ cel[1] ^ Interiores4D.SAL)), false);
				// (o material de obra no pallet fica na obra de dentro: na calçada e no lote, os soltos e a pilha desmoronada)
				if (m == Mobilia.MATERIAL_DE_OBRA && v >= 9) {
					v = (int) (w * 4);
				}
				Mobilia.Estado e = w < 0.75 ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO;
				l.add(new Miudo(cel[0], cel[1], m, rumo, e, v, tapume ? piso : Integer.MIN_VALUE + 1, tapume ? "tapume" : "vala"));
			}
		}
		// o bota-fora grande no lote vazio (o corte 10)
		l.addAll(botaFora(r, c, x0, z0, x1, z1));
		// junto da caçamba de entulho (a 3R): os sacos de cimento na calçada em volta
		for (PontosDeColeta.Ponto p : PontosDeColeta.perto(r, x0 - 4, z0 - 4, x1 + 4, z1 + 4)) {
			if (p.tipo() != PontosDeColeta.Tipo.ENTULHO || dado(p.x(), p.z(), CHAVE_DA_CACAMBA) >= SACOS_NA_CACAMBA) {
				continue;
			}
			Set<Long> dela = new HashSet<>();
			for (int[] cel : PontosDeColeta.celulas(p)) {
				dela.add(chave(cel[0], cel[1]));
			}
			// a calçada em volta (pela conta da rua: a coluna de calçada com o topo inteiro), cada célula uma vez
			List<Trecho> vias = r.trechosPerto(p.x() - 4, p.z() - 4, p.x() + 4, p.z() + 4);
			Set<Long> vistas = new HashSet<>();
			List<int[]> volta = new ArrayList<>();
			for (int[] cel : PontosDeColeta.celulas(p)) {
				for (Direction d : Direction.Plane.HORIZONTAL) {
					int x = cel[0] + d.getStepX();
					int z = cel[1] + d.getStepZ();
					if (!dela.contains(chave(x, z)) && vistas.add(chave(x, z)) && naCalcada(r, vias, x, z) != null) {
						volta.add(new int[] {x, z});
					}
				}
			}
			int n = 1 + (int) (dado(p.x(), p.z(), CHAVE_DA_CACAMBA + 1) * 2);
			for (int k = 0; k < n && !volta.isEmpty(); k++) {
				int[] cel = volta.remove((int) (dado(p.x() + k, p.z(), CHAVE_DA_CACAMBA + 2) * volta.size()));
				int v = (int) (dado(cel[0], cel[1], CHAVE_DA_CACAMBA + 3) * 4);
				l.add(new Miudo(cel[0], cel[1], Mobilia.MATERIAL_DE_OBRA, (int) (dado(cel[0], cel[1], CHAVE_DA_CACAMBA + 4) * 4), Mobilia.Estado.GASTO, v,
						Integer.MIN_VALUE + 1, "cacamba"));
			}
		}
		return l;
	}

	/**
	 * O LIXO ACUMULADO NO TÉRREO ABERTO (o corte 5) do prédio (a torre, o shopping): no térreo (os cômodos do y 1), as células coladas num
	 * vidro quebrado da fachada virada contra o vento (o lado de onde ele vem), livres de móvel; de 1 a 4, o alto e o baixo, o chão de pó (a
	 * variante 4 + a forma). O vento é o da cidade da coluna (Rua3I.ventoEm); fora da cidade, nada.
	 */
	public static List<Interiores.Movel> noTerreo(Rodovias r, com.devilsden.ruinas.cidade.Planta planta, com.devilsden.ruinas.cidade.Predio p,
			Interiores.Mobiliado mob) {
		List<Interiores.Movel> l = new ArrayList<>();
		if (!RegraDa4D.ativa() || p.tipo() != com.devilsden.ruinas.cidade.Predio.Tipo.TORRE && p.tipo() != com.devilsden.ruinas.cidade.Predio.Tipo.SHOPPING
				|| Interiores.dado(p.semente(), Interiores4D.SAL, CHAVE_DO_TERREO) >= LIXO_NO_TERREO) {
			return l;
		}
		int vento = Rua3I.ventoEm(r, (p.x0() + p.x1()) / 2, (p.z0() + p.z1()) / 2);
		if (vento < 0) {
			return l;
		}
		return noTerreo(p, r.volume(p, planta.explosoes()), mob, vento);
	}

	/** A conta do lixo no térreo com o Volume e o vento dados (o teste a lê sem o Rodovias). */
	static List<Interiores.Movel> noTerreo(com.devilsden.ruinas.cidade.Predio p, com.devilsden.ruinas.cidade.Volume v, Interiores.Mobiliado mob, int vento) {
		List<Interiores.Movel> l = new ArrayList<>();
		// o lado da fachada de onde o vento vem (a normal para fora oposta ao rumo dele)
		int lado = (vento + 2) & 3;
		Set<Long> ocupadas = new HashSet<>();
		for (Interiores.Movel m : mob.moveis()) {
			ocupadas.add(chave(m.x(), m.z()) ^ (long) m.y() << 52);
		}
		List<int[]> boas = new ArrayList<>();
		for (Comodos.Comodo c : Interiores.comodos(p, v)) {
			if (c.y != 1) {
				continue;
			}
			for (int i : c.celulas) {
				int x = i % c.largura;
				int z = i / c.largura;
				com.devilsden.ruinas.cidade.Peca f = v.em(x + Comodos.DX[lado], c.y, z + Comodos.DZ[lado]);
				boolean quebrado = f == com.devilsden.ruinas.cidade.Peca.VIDRO_QUEBRADO_X || f == com.devilsden.ruinas.cidade.Peca.VIDRO_QUEBRADO_Z;
				if (quebrado && !c.reservada[i] && !c.entrada[i] && v.em(x, c.y, z) == com.devilsden.ruinas.cidade.Peca.AR
						&& !ocupadas.contains(chave(p.x0() + x, p.z0() + z) ^ (long) (p.piso() + c.y) << 52)) {
					boas.add(new int[] {x, c.y, z});
				}
			}
		}
		int n = Math.min(boas.size(), 1 + (int) (Interiores.dado(p.semente(), Interiores4D.SAL, CHAVE_DO_TERREO + 1) * 4));
		for (int k = 0; k < n; k++) {
			int[] cel = boas.remove((int) (Interiores.dado(p.semente(), Interiores4D.SAL, CHAVE_DO_TERREO + 2 + k) * boas.size()));
			int forma = Interiores.dado(p.semente(), Interiores4D.SAL, CHAVE_DO_TERREO + 10 + k) < 0.45 ? 0 : 1;
			// encostado no vidro: as costas para ele (o lixo amontoado contra a vitrine), o chão de pó (a variante 4 + a forma)
			l.add(new Interiores.Movel(p.x0() + cel[0], p.piso() + cel[1], p.z0() + cel[2], Mobilia.LIXO_ACUMULADO, (lado + 2) & 3,
					Mobilia.Estado.INTEIRO, false, 4 + forma));
		}
		return l;
	}

	/** Os lotes vazios da cidade (os da 4R: a vila e a metrópole). */
	static List<PostosDeSaude.LoteVazio> lotesVazios(Rodovias r, Povoado c) {
		return c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c).lotesVazios() : r.planta(c).lotesVazios();
	}

	/**
	 * O BOTA-FORA GRANDE (o corte 10) nos lotes vazios da cidade que tocam o retângulo: o lote sorteado (BOTA_FORA_NO_LOTE), fora do posto de
	 * saúde (um prédio da planta no lote) e do tapume (uma obra da 4R no lote); de 8 a 15 coisas e de 2 a 4 pneus, cada uma numa célula de
	 * dentro do lote (fora da beira), sem repetir.
	 */
	static List<Miudo> botaFora(Rodovias r, Povoado c, int x0, int z0, int x1, int z1) {
		List<Miudo> l = new ArrayList<>();
		List<Rua4R.ObraParada> obras = null;
		for (PostosDeSaude.LoteVazio lote : lotesVazios(r, c)) {
			if (lote.x1() < x0 || lote.x0() > x1 || lote.z1() < z0 || lote.z0() > z1 || lote.x1() - lote.x0() < 4 || lote.z1() - lote.z0() < 4
					|| dado(lote.semente(), 0, CHAVE_DO_BOTA_FORA) >= BOTA_FORA_NO_LOTE) {
				continue;
			}
			if (obras == null) {
				obras = Rua4R.obrasParadas(r, c);
			}
			if (ocupado(r, c, lote, obras)) {
				continue;
			}
			int coisas = 8 + (int) (dado(lote.semente(), 1, CHAVE_DO_BOTA_FORA) * 8);
			int pneus = 2 + (int) (dado(lote.semente(), 2, CHAVE_DO_BOTA_FORA) * 3);
			List<int[]> celulas = new ArrayList<>();
			for (int x = lote.x0() + 1; x < lote.x1(); x++) {
				for (int z = lote.z0() + 1; z < lote.z1(); z++) {
					celulas.add(new int[] {x, z});
				}
			}
			for (int k = 0; k < coisas + pneus && !celulas.isEmpty(); k++) {
				int[] cel = celulas.remove((int) (dado(lote.semente(), 10 + k, CHAVE_DO_BOTA_FORA) * celulas.size()));
				double u = dado(cel[0], cel[1], CHAVE_DO_BOTA_FORA + 1);
				Mobilia m;
				int v;
				if (k >= coisas) {
					m = Mobilia.PNEU_SOLTO;
					v = 0;
				} else {
					Object[] q = DO_BOTA_FORA[(int) (u * DO_BOTA_FORA.length)];
					m = (Mobilia) q[0];
					v = (Integer) q[1] < 0 ? (int) (dado(cel[1], cel[0], CHAVE_DO_BOTA_FORA + 2) * 12) : (Integer) q[1];
				}
				double e = dado(cel[0], cel[1], CHAVE_DO_BOTA_FORA + 3);
				Mobilia.Estado est = m.tomba && e < 0.3 ? Mobilia.Estado.TOMBADO : m.quebra() && e < 0.45 ? Mobilia.Estado.QUEBRADO : Mobilia.Estado.GASTO;
				l.add(new Miudo(cel[0], cel[1], m, (int) (dado(cel[0], cel[1], CHAVE_DO_BOTA_FORA + 4) * 4), est, v, lote.piso(), "bota_fora"));
			}
		}
		return l;
	}

	/** O lote vazio virou posto de saúde (um prédio da planta nele) ou tem o tapume (uma obra da 4R nele)? */
	static boolean ocupado(Rodovias r, Povoado c, PostosDeSaude.LoteVazio lote, List<Rua4R.ObraParada> obras) {
		for (Rua4R.ObraParada o : obras) {
			if (o.tipo() == Rua4R.TipoDaObra.TAPUME && o.x1() >= lote.x0() && o.x0() <= lote.x1() && o.z1() >= lote.z0() && o.z0() <= lote.z1()) {
				return true;
			}
		}
		com.devilsden.ruinas.cidade.Planta planta = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c) : r.planta(c);
		for (com.devilsden.ruinas.cidade.Predio p : planta.predios()) {
			if (p.x1() >= lote.x0() && p.x0() <= lote.x1() && p.z1() >= lote.z0() && p.z0() <= lote.z1()) {
				return true;
			}
		}
		return false;
	}

	/** O piso do lote vazio que contém a célula (o y do primeiro ar, pela planta da metrópole), ou Integer.MIN_VALUE. */
	static int pisoDoLote(PlantaDaMetropole metro, int[] cel) {
		if (metro == null) {
			return Integer.MIN_VALUE;
		}
		for (PostosDeSaude.LoteVazio l : metro.lotesVazios()) {
			if (cel[0] >= l.x0() && cel[0] <= l.x1() && cel[1] >= l.z0() && cel[1] <= l.z1()) {
				return l.piso();
			}
		}
		return Integer.MIN_VALUE;
	}

	static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/** O y da calçada pela conta (o topo inteiro na calçada da rua; null: fora da calçada ou na meia-laje). */
	static Integer naCalcada(Rodovias r, List<Trecho> vias, int x, int z) {
		Leito l = Leito.em(vias, x, z);
		if (l == null || !l.rua().rua() || l.faixa() != Leito.Faixa.CALCADA) {
			return null;
		}
		double topo = Mobiliar.topo(r, l, x, z);
		if (Math.abs(topo - Math.rint(topo)) > 1e-6) {
			return null;
		}
		return (int) Math.rint(topo);
	}

	/**
	 * O MUNDO no chunk de canto (x0, z0) (chamado pelo LixoNasRuas.daCidade, depois da rua da 3I): os miúdos da conta que caem no chunk, na
	 * calçada pela conta da rua (a vala e a caçamba) ou no piso do lote conferido no mundo (o tapume: o chão firme embaixo, o ar no bloco), só
	 * onde o Mobiliar.cabe deixa (o ar, a face firme, nenhum veículo). Diz se pôs algo.
	 */
	static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		if (!RegraDa4D.ativa()) {
			return false;
		}
		Povoado c = Rua3I.cidadeEm(rodovias, x0 + 8, z0 + 8);
		if (c == null) {
			return false;
		}
		List<Miudo> l = miudos(rodovias, c, x0, z0, x0 + 15, z0 + 15);
		if (l.isEmpty()) {
			return false;
		}
		List<Trecho> vias = rodovias.trechosPerto(x0, z0, x0 + 15, z0 + 15);
		Set<Long> veiculos = null;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (Miudo m : l) {
			if (m.x() < x0 || m.x() > x0 + 15 || m.z() < z0 || m.z() > z0 + 15) {
				continue;
			}
			Integer y = m.y() > Integer.MIN_VALUE + 1 ? noLote(level, pos, m.x(), m.y(), m.z()) : naCalcada(rodovias, vias, m.x(), m.z());
			if (y == null) {
				continue;
			}
			if (veiculos == null) {
				veiculos = Mobiliar.veiculos(rodovias, x0, z0);
			}
			if (!Mobiliar.cabe(level, pos, m.x(), y, m.z(), veiculos)) {
				continue;
			}
			level.setBlock(pos.set(m.x(), y, m.z()), BlocosDaDecoracao.bloco(m.mobilia()).estado(m.rumo(), m.estado(), m.variante()), 2);
			fez = true;
		}
		return fez;
	}

	/** O y do miúdo no lote vazio (o piso da planta, conferido no mundo: de 2 acima a 2 abaixo, o primeiro ar com o sólido embaixo), ou null. */
	static Integer noLote(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int piso, int z) {
		for (int y = piso + 2; y >= piso - 2; y--) {
			if (level.getBlockState(pos.set(x, y, z)).isAir() && level.getBlockState(pos.set(x, y - 1, z)).isFaceSturdy(level, pos, Direction.UP)) {
				return y;
			}
		}
		return null;
	}
}
