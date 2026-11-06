package com.devilsden.carros;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora.Chao;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo.LugarDoCaminhao;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * A MINA DA FRENTE 4C (a decoração parte 3, a onda 4, 05/11/2026; a lista §3.7), num sorteio à parte pelo canto do sítio, depois dos caminhões de
 * antes e das máquinas da 3C (as pegadas deles ocupadas), na REGRA DO CHÃO DA OBRA (a da 3C: NaMineradora3C.Ocupado, cada coluna do chão pedido,
 * o topo no chão do veículo, sem obra, correia, leira, matacão, mato, pilha nem outro veículo). Proposta do agente, os números das fichas:
 * <ul>
 * <li>A PERFURATRIZ (`perfuratriz`, IN 39 ⚑: o objeto que o dono pediu): uma por mina (COM_PERFURATRIZ; a grande, a segunda em SEGUNDA), na
 * BANCADA DA CAVA (o degrau plano da cava, fora da rampa: as colunas dela e as da frente, onde o pé da torre e a malha de furos ficam, no
 * mesmo degrau): a torre EM PÉ na malha de furos (55%: as hastes no carrossel, a malha na frente), DEITADA ao longo do carro (o transporte:
 * 25%; as hastes no chão do lado em metade) ou TORTA, caída para um lado (20%: a casa de lado e a torre a 15 a 30 graus).</li>
 * <li>O CAMINHÃO-PIPA (`caminhao_pipa`, IN 40: os acessórios rega_* do caminhão-tanque): em PIPA das minas, no pátio, na estrada ou na pista
 * da mina (o chão de H): a barra inteira (55%), torta (25%) ou caída (20%); o canhão para a frente (45%), de lado (35%) ou o pivô vazio
 * (20%); a mangueira de enchimento caída em 30%; o pó de pedra; o amarelo ou o branco. Vazio e seco: nada de água.</li>
 * </ul>
 * O raro no aterro do pipa ficou de fora (o relatório da 4C). Conta pura, guardada pela mina.
 */
public final class NaMineradora4C {
	public static final long SAL = 0xCA77_0088L;
	static final double COM_PERFURATRIZ = 0.85;
	static final double SEGUNDA = 0.5;
	static final double PIPA = 0.70;
	static final int ALCANCE = 12;
	private static final Set<Chao> DA_CAVA = EnumSet.of(Chao.CAVA);
	private static final Set<Chao> DO_PATIO = EnumSet.of(Chao.PATIO, Chao.ESTRADA, Chao.PISTA, Chao.ESTACIONAMENTO);

	private static final Map<Long, List<NaMineradora3C.Maquina>> GUARDADAS = new ConcurrentHashMap<>();

	private NaMineradora4C() {
	}

	static void esquecer() {
		GUARDADAS.clear();
	}

	/** As máquinas da 4C das minas que encostam no retângulo. */
	static List<NaMineradora3C.Maquina> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<NaMineradora3C.Maquina> l = new ArrayList<>();
		if (!RegraDa4C.ativa()) {
			return l;
		}
		MineradorasDoMundo minas = MineradorasDoMundo.de(rodovias);
		for (PlantaDaMineradora p : minas.perto(x0 - ALCANCE, z0 - ALCANCE, x1 + ALCANCE, z1 + ALCANCE, 0)) {
			for (NaMineradora3C.Maquina m : daMina(minas, p)) {
				Carro c = m.carro();
				if (c.x() >= x0 - ALCANCE && c.x() <= x1 + ALCANCE + 1 && c.z() >= z0 - ALCANCE && c.z() <= z1 + ALCANCE + 1) {
					l.add(m);
				}
			}
		}
		return l;
	}

	/** As máquinas da 4C de uma mina, guardadas. */
	public static List<NaMineradora3C.Maquina> daMina(MineradorasDoMundo minas, PlantaDaMineradora p) {
		if (GUARDADAS.size() > 512) {
			GUARDADAS.clear();
		}
		long k = ((long) p.sitio().x0() << 32) ^ (p.sitio().z0() & 0xFFFFFFFFL);
		return GUARDADAS.computeIfAbsent(k, q -> calcular(minas, p));
	}

	static List<NaMineradora3C.Maquina> calcular(MineradorasDoMundo minas, PlantaDaMineradora p) {
		long semente = Povoados.mistura(((long) p.sitio().x0() << 32) ^ (p.sitio().z0() & 0xFFFFFFFFL) ^ SAL);
		SplittableRandom r = new SplittableRandom(semente);
		NaMineradora3C.Ocupado oc = new NaMineradora3C.Ocupado(p, minas.povoados());
		for (LugarDoCaminhao l : p.lugaresDoCaminhao()) {
			oc.veiculo(NaMineradora.caminhao(l, NaMineradora.daMina(minas, l)));
		}
		if (RegraDa3C.ativa()) {
			NaMineradora3C.DaMina d3 = NaMineradora3C.daMina(minas, p);
			for (NaMineradora3C.Maquina m : d3.maquinas()) {
				oc.veiculo(m.carro());
				// o giro da casa da escavadeira e a lança da pá: o círculo em volta
				oc.circulo(m.carro().x(), m.carro().z(), 4);
			}
		}
		boolean comPerfuratriz = r.nextDouble() < COM_PERFURATRIZ;
		boolean segunda = p.sitio().grande() && r.nextDouble() < SEGUNDA;
		boolean comPipa = r.nextDouble() < PIPA;
		long sp = r.nextLong();
		long sq = r.nextLong();
		// as colunas candidatas (a cada 2 do núcleo, a ordem pela semente): as da cava e as do pátio
		List<int[]> cava = new ArrayList<>();
		List<int[]> patio = new ArrayList<>();
		var s = p.sitio();
		for (int x = s.x0() + 2; x <= s.x1() - 2; x += 2) {
			for (int z = s.z0() + 2; z <= s.z1() - 2; z += 2) {
				Chao c = p.chao(x, z);
				if (c == Chao.CAVA) {
					cava.add(new int[] {x, z});
				} else if (DO_PATIO.contains(c)) {
					patio.add(new int[] {x, z});
				}
			}
		}
		List<NaMineradora3C.Maquina> saida = new ArrayList<>();
		Pinturas.Pintura frota = Pinturas.foraDeEstrada(NaMineradora3C.frotaDaMina(minas, p), new SplittableRandom(semente ^ 0xF407AL));
		if (comPerfuratriz) {
			SplittableRandom q = new SplittableRandom(Povoados.mistura(sp));
			for (int n = 0; n < (segunda ? 2 : 1); n++) {
				NaMineradora3C.Maquina m = perfuratriz(p, oc, cava, frota, q);
				if (m != null) {
					saida.add(m);
				}
			}
		}
		if (comPipa) {
			NaMineradora3C.Maquina m = pipa(p, oc, patio, new SplittableRandom(Povoados.mistura(sq)));
			if (m != null) {
				saida.add(m);
			}
		}
		return List.copyOf(saida);
	}

	/** A perfuratriz na bancada da cava (a primeira coluna sorteada que serve), na pose sorteada; null se nenhuma serve. */
	static NaMineradora3C.Maquina perfuratriz(PlantaDaMineradora p, NaMineradora3C.Ocupado oc, List<int[]> cava, Pinturas.Pintura frota,
			SplittableRandom q) {
		TipoDeCarro t = TipoDeCarro.PERFURATRIZ;
		double pose = q.nextDouble();
		boolean hastesNoChao = q.nextDouble() < 0.5;
		int cor = new int[] {0xC8A030, 0xD07A2A, 0xD8D6CE}[q.nextDouble() < 0.55 ? 0 : q.nextDouble() < 0.67 ? 1 : 2];
		int numero = 1 + q.nextInt(40);
		if (cava.isEmpty()) {
			return null;
		}
		int inicio = q.nextInt(cava.size());
		for (int i = 0; i < Math.min(cava.size(), 400); i++) {
			int[] k = cava.get((inicio + i * 7919) % cava.size());
			int chao = p.alvo(k[0], k[1], p.altura()) + 1;
			float rumo = (float) (q.nextInt(4) * 90 + (q.nextDouble() - 0.5) * 16);
			int e = numero > 20 ? t.bit("numero") : 0;
			String cena;
			Mecanismo.Base9 b;
			if (pose < 0.55) {
				cena = "em_pe";
				e |= t.bit("hastes") | t.bit("malha");
				b = Mecanismo.Base9.NADA;
			} else if (pose < 0.80) {
				cena = "deitada";
				e |= hastesNoChao ? t.bit("hastes_no_chao") : t.bit("hastes");
				b = new Mecanismo.Base9(0, 0, 0, 0, 0, 90, 0, 0, 84);
			} else {
				cena = "torta";
				e |= t.bit("hastes");
				b = new Mecanismo.Base9((q.nextBoolean() ? 1 : -1) * 90, 0, 0, 0, 0, (float) (15 + q.nextDouble() * 15), 0, 0);
			}
			Carro c = new Carro(t, k[0] + 0.5, k[1] + 0.5, chao, rumo, 0, 0, Postura.Apoio.CHAO, Veiculos3C.tom(cor, q), -1, 1 + q.nextInt(3),
					q.nextDouble() < 0.4 ? 2 : 1, 0, -1, -1, 0, e, 0, q.nextLong());
			if (!oc.livre(c, chao, 0, DA_CAVA) || !frenteLivre(p, oc, c, chao, cena)) {
				continue;
			}
			oc.veiculo(c);
			return new NaMineradora3C.Maquina(c, Mecanismo.daBase9(b), cena);
		}
		return null;
	}

	/**
	 * Na frente da perfuratriz em pé (o pé da torre e a malha de furos: até 7,5 blocos à frente do meio) e do lado das hastes no chão, as colunas
	 * da cava no mesmo degrau, livres; a torta, o lado para onde ela cai (até 6 blocos).
	 */
	static boolean frenteLivre(PlantaDaMineradora p, NaMineradora3C.Ocupado oc, Carro c, int chao, String cena) {
		Postura.Matriz m = Postura.matriz(c);
		List<double[]> pontos = new ArrayList<>();
		if (cena.equals("em_pe")) {
			for (double z = -4.5; z >= -7.5; z -= 0.5) {
				for (double x = -2.0; x <= 2.0; x += 1.0) {
					pontos.add(new double[] {x, z});
				}
			}
		}
		if ((c.extras() & c.tipo().bit("hastes_no_chao")) != 0) {
			for (double z = -3; z <= 3.5; z += 1) {
				pontos.add(new double[] {1.8, z});
			}
		}
		for (double[] pt : pontos) {
			double[] w = m.noMundo(pt[0], 0, pt[1]);
			int x = (int) Math.floor(c.x() + w[0]);
			int z = (int) Math.floor(c.z() + w[2]);
			if (p.chao(x, z) != Chao.CAVA || p.alvo(x, z, chao - 1) != chao - 1 || oc.deVeiculo(x, z) || oc.daObra(x, z) || !oc.chaoLivre(x, z)) {
				return false;
			}
		}
		return true;
	}

	/** O pipa no chão de H da mina (o pátio, a estrada, a pista), na pose e com os acessórios sorteados; null se nenhum lugar serve. */
	static NaMineradora3C.Maquina pipa(PlantaDaMineradora p, NaMineradora3C.Ocupado oc, List<int[]> patio, SplittableRandom q) {
		TipoDeCarro t = TipoDeCarro.CAMINHAO_TANQUE;
		if (patio.isEmpty()) {
			return null;
		}
		double ub = q.nextDouble();
		double uc = q.nextDouble();
		int e = t.bit(ub < 0.55 ? "rega_barra" : ub < 0.80 ? "rega_barra_torta" : "rega_barra_caida");
		if (uc < 0.80) {
			e |= t.bit("rega_pivo") | t.bit(uc < 0.45 ? "rega_canhao" : "rega_canhao_lado");
		} else {
			e |= t.bit("rega_pivo");
		}
		e |= q.nextDouble() < 0.3 ? t.bit("rega_mangueira") : 0;
		e |= q.nextDouble() < 0.7 ? t.bit("rega_po") : 0;
		e |= q.nextDouble() < 0.8 ? t.bit("espelhos") : 0;
		boolean amarelo = q.nextDouble() < 0.6;
		int cor = Veiculos3C.tom(amarelo ? 0xC8A030 : 0xD8D6CE, q);
		int cor2 = Veiculos3C.tom(amarelo ? 0xD8D6CE : 0xC8A030, q);
		int chao = p.altura() + 1;
		int inicio = q.nextInt(patio.size());
		for (int i = 0; i < Math.min(patio.size(), 300); i++) {
			int[] k = patio.get((inicio + i * 7919) % patio.size());
			float rumo = (float) (q.nextInt(4) * 90 + (q.nextDouble() - 0.5) * 20);
			Carro c = new Carro(t, k[0] + 0.5, k[1] + 0.5, chao, rumo, 0, 0, Postura.Apoio.CHAO, cor, cor2, 2 + q.nextInt(2), q.nextDouble() < 0.5 ? 2 : 1,
					q.nextDouble() < 0.2 ? 1 : 0, -1, -1, 0, e, 0, q.nextLong());
			if (!oc.livre(c, chao, 0, DO_PATIO)) {
				continue;
			}
			// a mangueira caída do lado esquerdo e a barra caída na frente: o chão até 2 blocos em volta livre
			if (!emVolta(p, oc, c, chao)) {
				continue;
			}
			oc.veiculo(c);
			return new NaMineradora3C.Maquina(c, Mecanismo.REPOUSO, "pipa");
		}
		return null;
	}

	/** O chão em volta do pipa (a mangueira caída à esquerda, a barra caída atrás) é do pátio, livre? */
	static boolean emVolta(PlantaDaMineradora p, NaMineradora3C.Ocupado oc, Carro c, int chao) {
		Postura.Matriz m = Postura.matriz(c);
		for (double[] pt : new double[][] {{-2.2, -1.5}, {-2.2, -1.0}, {0, 5.4}, {-1, 5.4}, {1, 5.4}}) {
			double[] w = m.noMundo(pt[0], 0, pt[1]);
			int x = (int) Math.floor(c.x() + w[0]);
			int z = (int) Math.floor(c.z() + w[2]);
			if (!DO_PATIO.contains(p.chao(x, z)) || oc.deVeiculo(x, z) || oc.daObra(x, z) || !oc.chaoLivre(x, z)) {
				return false;
			}
		}
		return true;
	}
}
