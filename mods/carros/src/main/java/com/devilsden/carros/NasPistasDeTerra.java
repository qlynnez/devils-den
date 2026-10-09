package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import com.devilsden.carros.Avioes.Cena;
import com.devilsden.ruinas.cidade.PlantaDaPista;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Lugar;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Onde;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * OS TECO-TECOS DAS PISTAS DE TERRA (M4A2g, 09/10/2026; o pedido do dono de 08/10/2026: "Sim, pistas de terra", perto de algumas cidades
 * sem aeroporto, "com 1 a 3 teco-tecos e um hangarzinho"): conta pura no nível 3, como os aviões dos aeroportos (Avioes), lendo a planta
 * da pista (PlantaDaPista, das Ruínas: os lugares de avião, o chão, a mobília, o hangarzinho e o desenho dele pelo Volume do Rodovias); a
 * planta nunca lê o mod Carros.
 * <p>
 * As CENAS são as dos aeroportos (CenasDosAvioes), numa mesa com o chão da pista (ChaoDaPistaDeTerra: o mesmo contrato, nada flutua, nada
 * entra no chão, um dono por célula, nada encosta na mobília): o avião do PÁTIO é o da aviação geral (Cena.AVIACAO_GERAL: D0 amarrado,
 * D1 de nariz no chão, de perna quebrada ou sentado na cauda, D2 o capotado pelo vento ou o partido), o do HANGARZINHO (Cena.HANGAR: o
 * esmagado no hangarzinho desabado) e o da PISTA (Cena.PISTA: o que se acidentou no pouso, D1 a D3). Só o teco-teco (o triciclo e o de
 * bequilha, de nariz para cima) e o bimotor. Às vezes a pista fica vazia. O avião do hangarzinho que não cabe nele (o desenho tem os
 * tambores, os pneus e o entulho) vai para o primeiro lugar do pátio que não sorteou avião.
 * <p>
 * OS SORTEIOS: o sal 0xCA77_0022 (SAL_PISTAS: quantos aviões, quais lugares, e cada lugar o dele, pela semente da pista, misturada); a ficha
 * e os destroços pelos sais de sempre (Montagem.SAL_FICHA, Avioes.SAL_DESTROCOS). ⛑ 09/10/2026, a integração do M4A2f e g: era o
 * 0xCA77_0020, o mesmo do Quedas.SAL_CENA (as duas partes correram em paralelo e pegaram o primeiro livre); as quedas ficaram com o
 * 0x0020 e o 0x0021, e as pistas com o 0x0022. Cada lugar sorteia tudo antes de conferir: a sequência não
 * muda com o que não cabe. Tudo é calculado uma vez por pista e guardado ("get, calcular fora, putIfAbsent"); cada chunk põe só as células
 * dele (o Estacionar, junto dos aviões dos aeroportos: somar). Os números são proposta do agente.
 */
public final class NasPistasDeTerra {
	public static final long SAL_PISTAS = 0xCA77_0022L;

	// ---------------------------------------------------------------------------------------- as chances (proposta do agente)
	/** Quantos aviões (acumulado): nenhum (a pista vazia) 25%, 1 35%, 2 25%, 3 15%. */
	static final double[] QUANTOS = {0.25, 0.60, 0.85};
	/** O peso de cada lugar na escolha (sem repetir): o do pátio, o hangarzinho e a pista. */
	static final double PESO_DO_PATIO = 1.0;
	static final double PESO_DO_HANGAR = 0.6;
	static final double PESO_DA_PISTA = 0.5;
	/** As famílias ({id, peso}) e o modelo do teco-teco: o triciclo 45%, o de bequilha 55% (o Avioes.comprimento: curto, médio, longo). */
	static final Object[][] FAMILIAS = {{"teco_teco", 0.70}, {"bimotor", 0.30}};
	static final double[] MODELOS = {0.45, 0.55, 0};
	/** Os graus (D0, D1, D2, D3) de cada lugar; o D2 e o D3 vezes (1,5 - o estado da pista). */
	static final double[] GRAUS_DO_PATIO = {0.55, 0.30, 0.15, 0};
	static final double[] GRAUS_DO_HANGAR = {0.70, 0.30, 0, 0};
	static final double[] GRAUS_DA_PISTA = {0, 0.30, 0.45, 0.25};
	/** O fogo: no D2 e no D3 do pátio, da pista, e no esmagado. */
	static final double FOGO_DO_PATIO = 0.10;
	static final double FOGO_DA_PISTA = 0.20;
	static final double FOGO_ESMAGADO = 0.30;

	private static final Map<Long, Avioes.Plano> GUARDADOS = new ConcurrentHashMap<>();

	private NasPistasDeTerra() {
	}

	/** O plano dos aviões da pista, calculado uma vez e guardado (o hangarzinho pelo desenho de verdade: o Volume do Rodovias). */
	public static Avioes.Plano daPista(PlantaDaPista p, Rodovias r) {
		long mundo = Avioes.mundo(r);
		long chave = p.sitio().semente() ^ mundo * 0x9E3779B97F4A7C15L;
		Avioes.Plano guardado = GUARDADOS.get(chave);
		if (guardado != null) {
			return guardado;
		}
		if (GUARDADOS.size() > 256) {
			GUARDADOS.clear();
		}
		Avioes.Plano feito = calcular(p, mundo, q -> r.volume(q, p.explosoes()));
		Avioes.Plano antes = GUARDADOS.putIfAbsent(chave, feito);
		return antes != null ? antes : feito;
	}

	/** Esquece o que foi guardado (o fim de cada classe de teste). */
	static void esquecer() {
		GUARDADOS.clear();
	}

	/** A mesa da pista (o chão dela, a semente com o sal, o estado, a cidade). */
	static Avioes.Mesa mesa(PlantaDaPista p, long mundo, Function<Predio, Volume> volumes) {
		return new Avioes.Mesa(new ChaoDaPistaDeTerra(p), Povoados.mistura(p.sitio().semente() ^ SAL_PISTAS), mundo, p.estado(),
				p.sitio().cidade().semente(), volumes);
	}

	/** O peso do lugar na escolha. */
	static double peso(Lugar l) {
		return l.onde() == Onde.HANGAR ? PESO_DO_HANGAR : l.onde() == Onde.PISTA ? PESO_DA_PISTA : PESO_DO_PATIO;
	}

	/**
	 * Quais lugares têm avião: quantos (QUANTOS), e a escolha sem repetir pelo peso de cada lugar (a chave u^(1/peso) de cada um, as
	 * maiores). Todos os sorteios saem sempre (a sequência não muda com quantos lugares a planta deu).
	 */
	static boolean[] escolhidos(Avioes.Mesa m, List<Lugar> lugares) {
		SplittableRandom geral = m.sorteio(SAL_PISTAS, -1);
		double u = geral.nextDouble();
		int quantos = u < QUANTOS[0] ? 0 : u < QUANTOS[1] ? 1 : u < QUANTOS[2] ? 2 : 3;
		double[] chaves = new double[lugares.size()];
		for (int i = 0; i < chaves.length; i++) {
			chaves[i] = Math.pow(geral.nextDouble(), 1 / peso(lugares.get(i)));
		}
		boolean[] tem = new boolean[lugares.size()];
		for (int k = 0; k < Math.min(quantos, chaves.length); k++) {
			int melhor = -1;
			for (int i = 0; i < chaves.length; i++) {
				if (!tem[i] && (melhor < 0 || chaves[i] > chaves[melhor])) {
					melhor = i;
				}
			}
			tem[melhor] = true;
		}
		return tem;
	}

	/** O plano inteiro de uma pista (sem guardar: os testes comparam duas contas). */
	static Avioes.Plano calcular(PlantaDaPista p, long mundo, Function<Predio, Volume> volumes) {
		long t0 = System.nanoTime();
		Avioes.Mesa m = mesa(p, mundo, volumes);
		List<Lugar> lugares = p.lugaresDeAviao();
		boolean[] tem = escolhidos(m, lugares);
		boolean[] tomado = new boolean[lugares.size()];
		for (int i = 0; i < lugares.size(); i++) {
			Lugar l = lugares.get(i);
			SplittableRandom r = m.sorteio(SAL_PISTAS, i);
			String id = Avioes.sortear(FAMILIAS, r.nextDouble());
			double uModelo = r.nextDouble();
			double[] graus = l.onde() == Onde.HANGAR ? GRAUS_DO_HANGAR : l.onde() == Onde.PISTA ? GRAUS_DA_PISTA : GRAUS_DO_PATIO;
			int grau = Avioes.grau(graus, m.fatorDoEstado, r.nextDouble());
			double uFogo = r.nextDouble();
			boolean uEsmagado = r.nextDouble() < 0.5;
			int escombros = 2 + r.nextInt(3);
			long semente = r.nextLong();
			if (!tem[i]) {
				continue;
			}
			String onde = l.onde() == Onde.HANGAR ? "hangar" : l.onde() == Onde.PISTA ? "pista" : "patio";
			m.sorteado(onde);
			FamiliaDeAviao f = FamiliasDeAviao.porId(id);
			if (f == null) {
				m.recusa(onde + "_sem_familia");
				continue;
			}
			int n = Avioes.comprimento(f, MODELOS, uModelo);
			boolean posto;
			if (l.onde() == Onde.HANGAR) {
				Predio hangar = p.hangar();
				boolean desabado = p.desabado();
				int g = desabado ? (uEsmagado ? 1 : 2) : grau;
				CenasDosAvioes.Ficha ficha = CenasDosAvioes.ficha(m, f, n, false, semente, g, desabado && uFogo < FOGO_ESMAGADO, Cena.HANGAR, i);
				ficha.esmagado = desabado;
				ficha.escombros = desabado ? escombros : 0;
				posto = volumes != null && CenasDosAvioes.porNoHangar(m, ficha, l, hangar, volumes.apply(hangar), 0, 1);
				if (!posto) {
					// o hangarzinho cheio (os tambores, os pneus, o entulho do desenho dele): o avião fica no primeiro lugar livre do pátio
					m.recusa("hangar_cheio");
					int j = livreNoPatio(lugares, tem, tomado);
					if (j >= 0) {
						tomado[j] = true;
						m.sorteado("hangar_para_o_patio");
						Lugar lp = lugares.get(j);
						CenasDosAvioes.Ficha fp = CenasDosAvioes.ficha(m, f, n, false, semente, grau, false, Cena.AVIACAO_GERAL, j);
						posto = CenasDosAvioes.porNoLugar(m, fp, lp.x(), lp.z(), (float) lp.rumo(), null, false);
						onde = "hangar_para_o_patio";
					}
				}
			} else if (l.onde() == Onde.PISTA) {
				int g = Math.max(1, grau);
				CenasDosAvioes.Ficha ficha = CenasDosAvioes.ficha(m, f, n, false, semente, g, g >= 2 && uFogo < FOGO_DA_PISTA, Cena.PISTA, i);
				posto = CenasDosAvioes.porNoLugar(m, ficha, l.x(), l.z(), (float) l.rumo(), null, false);
			} else {
				CenasDosAvioes.Ficha ficha = CenasDosAvioes.ficha(m, f, n, false, semente, grau, grau >= 2 && uFogo < FOGO_DO_PATIO, Cena.AVIACAO_GERAL, i);
				posto = CenasDosAvioes.porNoLugar(m, ficha, l.x(), l.z(), (float) l.rumo(), null, false);
			}
			if (!posto) {
				m.recusa(onde);
			}
		}
		Map<String, Double> tempos = new TreeMap<>();
		double ms = (System.nanoTime() - t0) / 1e6;
		tempos.put("pista", ms);
		return Avioes.plano(m, ms, tempos);
	}

	/** O primeiro lugar do pátio que não sorteou avião nem foi tomado (o avião que não coube no hangarzinho), ou -1. */
	static int livreNoPatio(List<Lugar> lugares, boolean[] tem, boolean[] tomado) {
		for (int j = 0; j < lugares.size(); j++) {
			if (lugares.get(j).onde() == Onde.AVIACAO_GERAL && !tem[j] && !tomado[j]) {
				return j;
			}
		}
		return -1;
	}

	// ============================================================================================== o que o mundo lê

	/** O que os aviões das pistas perto põem no chunk de (x0, z0) a (x1, z1). */
	public static Avioes.NoChunk perto(Rodovias r, int x0, int z0, int x1, int z1) {
		int a = TipoDeCarro.ALCANCE + 16;
		List<Avioes.Secao> secoes = new ArrayList<>();
		List<Avioes.PecaSolta> pecas = new ArrayList<>();
		List<Avioes.Miudo> miudos = new ArrayList<>();
		List<int[]> queimar = new ArrayList<>();
		for (PlantaDaPista p : r.pistas().perto(x0 - a, z0 - a, x1 + a, z1 + a, 0)) {
			Avioes.NoChunk n = noChunk(p, daPista(p, r), x0, z0, x1, z1);
			secoes.addAll(n.secoes());
			pecas.addAll(n.pecas());
			miudos.addAll(n.miudos());
			queimar.addAll(n.queimar());
		}
		return new Avioes.NoChunk(secoes, pecas, miudos, queimar);
	}

	/** Os aviões dos aeroportos ('a') mais os das pistas de terra no chunk (o Estacionar põe os dois juntos). */
	public static Avioes.NoChunk somar(Avioes.NoChunk a, Rodovias r, int x0, int z0, int x1, int z1) {
		Avioes.NoChunk b = perto(r, x0, z0, x1, z1);
		if (b.vazio()) {
			return a;
		}
		List<Avioes.Secao> secoes = new ArrayList<>(a.secoes());
		secoes.addAll(b.secoes());
		List<Avioes.PecaSolta> pecas = new ArrayList<>(a.pecas());
		pecas.addAll(b.pecas());
		List<Avioes.Miudo> miudos = new ArrayList<>(a.miudos());
		miudos.addAll(b.miudos());
		List<int[]> queimar = new ArrayList<>(a.queimar());
		queimar.addAll(b.queimar());
		return new Avioes.NoChunk(secoes, pecas, miudos, queimar);
	}

	/** O que o plano de uma pista põe no chunk de (x0, z0) a (x1, z1) (o teste confere a ordem dos chunks por aqui). */
	static Avioes.NoChunk noChunk(PlantaDaPista p, Avioes.Plano pl, int x0, int z0, int x1, int z1) {
		List<Avioes.Secao> secoes = new ArrayList<>();
		List<Avioes.PecaSolta> pecas = new ArrayList<>();
		List<Avioes.Miudo> miudos = new ArrayList<>();
		List<int[]> queimar = new ArrayList<>();
		long k = Avioes.chunk(x0, z0);
		for (Avioes.Secao s : pl.secoes()) {
			if (s.chunks().contains(k)) {
				secoes.add(s);
			}
		}
		for (Avioes.PecaSolta s : pl.pecas()) {
			if (s.chunks().contains(k)) {
				pecas.add(s);
			}
		}
		for (Avioes.Miudo m : pl.miudos()) {
			if (m.x() >= x0 && m.x() <= x1 && m.z() >= z0 && m.z() <= z1) {
				miudos.add(m);
			}
		}
		ChaoDaPistaDeTerra chao = null;
		for (Avioes.Fogo f : pl.fogos()) {
			if (f.x() + f.raio() * 1.3 < x0 || f.x() - f.raio() * 1.3 > x1 + 1 || f.z() + f.raio() * 1.3 < z0 || f.z() - f.raio() * 1.3 > z1 + 1) {
				continue;
			}
			chao = chao == null ? new ChaoDaPistaDeTerra(p) : chao;
			queimar.addAll(queimadas(chao, f, x0, z0, x1, z1));
		}
		return new Avioes.NoChunk(secoes, pecas, miudos, queimar);
	}

	/**
	 * As colunas do chunk que o fogo queima (a regra do aeroporto, Avioes.queimadas): no círculo dele (a beira irregular), só no chão que a
	 * conta conhece e firme nas duas hipóteses, fora do lote e fora da duna (a areia fica por cima); no esmagado, o piso do hangarzinho
	 * (o concreto queimado). {x, y do bloco de cima, z, 1 no piso do hangar ou 0 na terra (o chão queimado)}.
	 */
	static List<int[]> queimadas(ChaoDaPistaDeTerra chao, Avioes.Fogo f, int x0, int z0, int x1, int z1) {
		List<int[]> saida = new ArrayList<>();
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				double d = Math.hypot(x + 0.5 - f.x(), z + 0.5 - f.z());
				if (d > f.raio() * 1.25 || d > f.raio() * (0.7 + 0.55 * Avioes.ruido(x, z, f.semente()))) {
					continue;
				}
				if (f.hangar() != null) {
					if (f.hangar().contem(x, z) && x > f.hangar().x0() && x < f.hangar().x1() && z > f.hangar().z0() && z < f.hangar().z1()) {
						saida.add(new int[] {x, f.hangar().piso(), z, 1});
					}
					continue;
				}
				int[] c = chao.coluna(x, z);
				if (c == null || c[0] != c[1] || chao.proibida(x, z, null, false) || chao.naDuna(x, z)) {
					continue;
				}
				saida.add(new int[] {x, c[1], z, 0});
			}
		}
		return saida;
	}
}
