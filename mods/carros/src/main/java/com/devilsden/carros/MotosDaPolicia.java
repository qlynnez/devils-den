package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.PrediosDoPresidio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Bloqueios.Bloqueio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.presidio.PlantaDoPresidio;

/**
 * AS MOTOS DA POLÍCIA (a decoração parte 3, a frente 1C, 18/10/2026; o pedido do dono: a moto de patrulha, a trail alta, com os batedores; a
 * linha moto_da_policia da lista, EM 1, e o plano-onda1 §4.3). A moto (TipoDeCarro.MOTO_DA_POLICIA, MAQUINA: a Mistura nunca a sorteia) na
 * farda da cidade (Pinturas.motoDaPolicia), com os acessórios sorteados aqui e a pose em que ela para sozinha (as medidas do modelo,
 * lab/veiculos/moto_da_policia.py: no descanso, deitada de um lado ou do outro, ou em pé no cavalete central). Os lugares (proposta do agente;
 * ~4 por metrópole):
 * <ul>
 * <li>a FRENTE DA DELEGACIA (NA_DELEGACIA): na calçada da fachada, de 3 a 8 blocos do meio dela; a dupla dos batedores em DUPLA delas;</li>
 * <li>os BLOQUEIOS POLICIAIS (NO_BLOQUEIO): na calçada junto do bloqueio, de 6 a 12 blocos dele; a dupla em DUPLA_NO_BLOQUEIO;</li>
 * <li>o PÁTIO DO PRESÍDIO (NO_PRESIDIO): uma, no primeiro lugar do pátio dos veículos que cabe no desenho;</li>
 * <li>a CALÇADA DA METRÓPOLE: 1 em ~150 motos da calçada (NaCalcada.daParte3); nunca na vila.</li>
 * </ul>
 * Num sorteio à parte (o SAL, o plano-onda1 §2.4): nenhum veículo de antes muda; cada moto confere os de antes do lugar e não encosta neles. A
 * da calçada passa pelas travas da calçada (NaCalcada.naCalcadaDaParte3); a do presídio, pelo desenho (Vagas.cabe). Conta pura, guardada.
 * Ficam para depois (o corte do plano-onda1): as pinturas de resgate dos bombeiros e do trânsito, o alforje aberto e o guidão torto.
 */
public final class MotosDaPolicia {
	/** O sal das motos da polícia (o plano-onda1 §2.4). */
	public static final long SAL = 0xCA77_0050L;
	static final double NA_DELEGACIA = 0.30;
	static final double NO_BLOQUEIO = 0.35;
	static final double NO_PRESIDIO = 0.15;
	/** A dupla dos batedores: na frente da delegacia e no bloqueio. */
	static final double DUPLA = 0.25;
	static final double DUPLA_NO_BLOQUEIO = 0.6;
	/** A pose: em pé no cavalete (só no chão plano), no descanso; o resto, deitada. */
	static final double CAVALETE = 0.25;
	static final double NO_DESCANSO = 0.5;
	/** As rolagens em que ela para sozinha (lab/veiculos/moto_da_policia.py, o META "poses"). */
	static final float DESCANSO = -13.7F;
	static final float DEITADA_ESQUERDA = -87.2F;
	static final float DEITADA_DIREITA = 80.5F;
	private static final Map<Long, List<Carro>> GUARDADAS = new ConcurrentHashMap<>();

	private MotosDaPolicia() {
	}

	/** Esquece as motos guardadas (o mundo novo: DevilsDenCarros.esquecerOMundo; os testes). */
	static void esquecer() {
		GUARDADAS.clear();
	}

	/**
	 * A MOTO (o molde: o lugar é de quem a põe): a farda da cidade, os acessórios, as rodas (o pneu no aro em 15%) e a pose. 'r': o sorteio do
	 * lugar (tira dele o sorteio de um veículo); 'cavalete': se o lugar é plano o bastante para ela ficar em pé no cavalete central.
	 */
	static Carro moto(SplittableRandom r, Frota.Cidade cidade, boolean cavalete) {
		Frota.Sorteio so = Frota.sorteio(r, 0, false);
		SplittableRandom q = new SplittableRandom(Povoados.mistura(so.semente() ^ SAL));
		Pinturas.Pintura pp = Pinturas.motoDaPolicia(cidade != null ? cidade.semente() : so.semente(), cidade != null && cidade.metropole(), q);
		double u = q.nextDouble();
		double folga = (q.nextDouble() - 0.5) * 1.5;
		boolean esquerda = q.nextDouble() < 0.6;
		boolean noCavalete = cavalete && u < CAVALETE;
		float rolagem;
		Postura.Apoio apoio;
		if (noCavalete) {
			rolagem = 0;
			apoio = Postura.Apoio.CHAO;
		} else if (u < CAVALETE + NO_DESCANSO) {
			rolagem = (float) (DESCANSO + folga);
			apoio = Postura.Apoio.DESCANSO;
		} else {
			rolagem = (float) ((esquerda ? DEITADA_ESQUERDA : DEITADA_DIREITA) + folga);
			apoio = Postura.Apoio.CHAO;
		}
		int extras = acessorios(q, noCavalete);
		int rodas = q.nextDouble() < 0.15 ? 1 : 0;
		return new Carro(TipoDeCarro.MOTO_DA_POLICIA, 0, 0, 0, 0, 0, rolagem, apoio, pp.cor(), pp.cor2(), so.ferrugem(), so.vidro(), rodas, -1, -1, 0,
				extras, 0, so.semente());
	}

	/**
	 * Os acessórios (a chance da ficha é 0: quem sorteia é daqui; proposta do agente): o para-brisa (70%), o giroflex (75%, apagado), a sirene
	 * (50%), os ALFORJES (65%; cada um arrancado em 12% deles: o lado que falta), o bauleto (35%), a antena (30%) e o cavalete (só a que está em
	 * pé nele).
	 */
	static int acessorios(SplittableRandom q, boolean cavalete) {
		TipoDeCarro t = TipoDeCarro.MOTO_DA_POLICIA;
		int e = 0;
		e |= q.nextDouble() < 0.7 ? t.bit("para_brisa") : 0;
		e |= q.nextDouble() < 0.75 ? t.bit("giroflex") : 0;
		e |= q.nextDouble() < 0.5 ? t.bit("sirene") : 0;
		boolean alforjes = q.nextDouble() < 0.65;
		double ue = q.nextDouble();
		double ud = q.nextDouble();
		e |= alforjes && ue >= 0.12 ? t.bit("alforje_e") : 0;
		e |= alforjes && ud >= 0.12 ? t.bit("alforje_d") : 0;
		e |= q.nextDouble() < 0.35 ? t.bit("bauleto") : 0;
		e |= q.nextDouble() < 0.3 ? t.bit("antena") : 0;
		e |= cavalete ? t.bit("cavalete") : 0;
		return e;
	}

	/** As motos da polícia cujo meio fica no retângulo (alargado do alcance da rua): as das delegacias, dos presídios e dos bloqueios perto. */
	public static List<Carro> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		int a = TipoDeCarro.ALCANCE_DA_RUA;
		List<Carro> todas = new ArrayList<>();
		for (Planta planta : rodovias.plantasPerto(x0, z0, x1, z1)) {
			for (Predio p : planta.predios()) {
				if (p.tipo() == Predio.Tipo.DELEGACIA && p.encosta(x0, z0, x1, z1, 24 + a)) {
					todas.addAll(daDelegacia(rodovias, p));
				}
				if (p.tipo() == Predio.Tipo.PRESIDIO && p.encosta(x0, z0, x1, z1, a)) {
					todas.addAll(doPresidio(rodovias, planta, p));
				}
			}
		}
		for (Bloqueio b : rodovias.bloqueiosDasCidadesPerto(x0 - 40, z0 - 40, x1 + 40, z1 + 40, 24)) {
			todas.addAll(doBloqueio(rodovias, b));
		}
		List<Carro> perto = new ArrayList<>();
		for (Carro c : todas) {
			if (c.x() >= x0 - a && c.x() <= x1 + a + 1 && c.z() >= z0 - a && c.z() <= z1 + a + 1) {
				perto.add(c);
			}
		}
		return perto;
	}

	/** As motos da frente da delegacia (a calçada da fachada), sorteadas uma vez e guardadas. */
	public static List<Carro> daDelegacia(Rodovias rodovias, Predio p) {
		return guardadas(p.semente() ^ 0xDE1E_6AC1AL, () -> sortearNaDelegacia(rodovias, p));
	}

	static List<Carro> sortearNaDelegacia(Rodovias rodovias, Predio p) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL));
		if (r.nextDouble() >= NA_DELEGACIA) {
			return List.of();
		}
		boolean dupla = r.nextDouble() < DUPLA;
		double desvio = (3 + r.nextDouble() * 5) * (r.nextBoolean() ? 1 : -1);
		// a rua da fachada: a mais perto e paralela a ela (como o NaFrente e o NaColeta)
		int[] m = NaFrente.fachada(p);
		Trecho rua = null;
		Povoados.Posicao pos = null;
		for (Trecho t : rodovias.trechosPerto(m[0] - 12, m[1] - 12, m[0] + 12, m[1] + 12)) {
			Povoados.Posicao q = Povoados.posicao(t, m[0] + 0.5, m[1] + 0.5);
			if (!t.rua() || q == null || Math.abs(q.lado()) > 12) {
				continue;
			}
			double[] dir = Povoados.direcaoNaEstacao(t, q.estacao());
			if (Math.abs(dir[0] * m[2] + dir[1] * m[3]) > 0.3) {
				continue;
			}
			if (pos == null || Math.abs(q.lado()) < Math.abs(pos.lado())) {
				rua = t;
				pos = q;
			}
		}
		if (rua == null) {
			return List.of();
		}
		List<Carro> outros = new ArrayList<>(NaFrente.doPredio(rodovias, p));
		outros.addAll(NaCalcada.daParte3(rodovias, rua));
		// o lugar sorteado e, se a calçada dali não serve, o outro lado do meio da fachada
		for (int k : new int[] {1, -1}) {
			SplittableRandom q = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL ^ k));
			List<Carro> l = naCalcada(rodovias, rua, pos.estacao() + k * desvio, pos.lado() >= 0 ? 1 : -1, dupla, q, outros);
			if (!l.isEmpty()) {
				return l;
			}
		}
		return List.of();
	}

	/** As motos do bloqueio policial (na calçada junto dele), sorteadas uma vez e guardadas. */
	public static List<Carro> doBloqueio(Rodovias rodovias, Bloqueio b) {
		long chave = b.t().semente() ^ Double.doubleToLongBits(b.estacao()) * 31;
		return guardadas(chave ^ 0xB10C_0E10L, () -> sortearNoBloqueio(rodovias, b, chave));
	}

	static List<Carro> sortearNoBloqueio(Rodovias rodovias, Bloqueio b, long chave) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(chave ^ SAL));
		if (r.nextDouble() >= NO_BLOQUEIO) {
			return List.of();
		}
		boolean dupla = r.nextDouble() < DUPLA_NO_BLOQUEIO;
		double d = 6 + r.nextDouble() * 6;
		int antes = r.nextBoolean() ? 1 : -1;
		int lado = r.nextBoolean() ? 1 : -1;
		List<Carro> outros = new ArrayList<>(NoBloqueio.doBloqueio(b, rodovias));
		outros.addAll(NaCalcada.daParte3(rodovias, b.t()));
		// o lugar sorteado e, se a calçada dali não serve (o poste, o mobiliário, a esquina), o outro lado da rua e o outro lado do bloqueio
		for (int[] k : new int[][] {{antes, lado}, {antes, -lado}, {-antes, lado}, {-antes, -lado}}) {
			SplittableRandom q = new SplittableRandom(Povoados.mistura(chave ^ SAL ^ (k[0] * 3L + k[1])));
			List<Carro> l = naCalcada(rodovias, b.t(), b.estacao() + k[0] * d, k[1], dupla, q, outros);
			if (!l.isEmpty()) {
				return l;
			}
		}
		return List.of();
	}

	/**
	 * Uma moto (ou a dupla: a segunda 1,3 bloco adiante, no mesmo sentido) na calçada do lado 'lado' da rua, perto da estação 's', pelas travas
	 * da calçada (NaCalcada.naCalcadaDaParte3), sem encostar na Frota da rua nem em 'outros'.
	 */
	private static List<Carro> naCalcada(Rodovias rodovias, Trecho rua, double s, int lado, boolean dupla, SplittableRandom r, List<Carro> outros) {
		NaCalcada.Bairro b = NaCalcada.bairro(rodovias, rua);
		if (b == null) {
			return List.of();
		}
		Frota.Cidade cidade = Frota.cidade(rodovias, rua);
		List<Carro> todos = new ArrayList<>(Frota.daEstrada(rodovias, rua));
		todos.addAll(outros);
		int sentido = r.nextBoolean() ? 1 : -1;
		double giro = (r.nextDouble() * 2 - 1) * 8;
		List<Carro> motos = new ArrayList<>();
		for (int k = 0; k < (dupla ? 2 : 1); k++) {
			Carro molde = moto(r, cidade, true);
			double meio = 0.3 + r.nextDouble() * 0.4;
			Carro c = NaCalcada.naCalcadaDaParte3(rodovias, rua, b, s + k * 1.3 * sentido, lado, sentido, giro, meio, molde, todos);
			if (c != null) {
				motos.add(c);
				todos.add(c);
			}
		}
		return List.copyOf(motos);
	}

	/** A moto do pátio dos veículos do presídio, sorteada uma vez e guardada. */
	public static List<Carro> doPresidio(Rodovias rodovias, Planta planta, Predio p) {
		Supplier<Volume> desenho = () -> rodovias.volume(p, planta.explosoes());
		return guardadas(p.semente() ^ 0x9E51_D10AL, () -> sortearNoPresidio(planta, p, desenho, NoPresidio.doPredio(planta, p, desenho)));
	}

	/**
	 * A moto no PÁTIO DOS VEÍCULOS do presídio (NO_PRESIDIO deles): ao comprido do pátio, na primeira posição (de bloco em bloco, junto das duas
	 * beiras e no meio) que cabe no desenho (Vagas.cabe) sem encostar nos veículos do presídio ('doPresidio'). O desenho só é pedido se ela vem.
	 */
	static List<Carro> sortearNoPresidio(Planta planta, Predio p, Supplier<Volume> desenho, List<Carro> doPresidio) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL ^ 0x9E51_D10AL));
		if (r.nextDouble() >= NO_PRESIDIO) {
			return List.of();
		}
		long cidade = planta instanceof PlantaDoPresidio pp ? pp.cidade().semente() : p.semente();
		Carro molde = moto(r, new Frota.Cidade(cidade, true), true);
		int[] patio = PrediosDoPresidio.patioDosVeiculos(p);
		boolean emX = patio[4] == 0;
		double longo0 = emX ? patio[0] : patio[1];
		double longo1 = (emX ? patio[2] : patio[3]) + 1;
		double curto0 = emX ? patio[1] : patio[0];
		double curto1 = (emX ? patio[3] : patio[2]) + 1;
		boolean deFrente = r.nextBoolean();
		float rumo = (float) ((emX ? (deFrente ? 90 : 270) : (deFrente ? 0 : 180)) + (r.nextDouble() - 0.5) * 16);
		Volume v = desenho.get();
		for (double curto : new double[] {curto0 + 1.0, curto1 - 1.0, (curto0 + curto1) / 2}) {
			for (double longo = longo1 - 1.5; longo > longo0 + 1; longo -= 1) {
				double x = emX ? longo : curto;
				double z = emX ? curto : longo;
				Carro c = new Carro(molde.tipo(), x, z, p.piso() + 1, rumo, 0, molde.rolagem(), molde.apoio(), molde.cor(), molde.cor2(),
						molde.ferrugem(), molde.vidro(), molde.rodas(), -1, -1, 0, molde.extras(), 0, molde.semente());
				if (Pegada.temMeio(c) && Vagas.cabe(c, p, v, List.of()) && !NaFrente.encostaEmAlgum(c, doPresidio)) {
					return List.of(c);
				}
			}
		}
		return List.of();
	}

	private static List<Carro> guardadas(long chave, Supplier<List<Carro>> sortear) {
		if (GUARDADAS.size() > 4096) {
			GUARDADAS.clear();
		}
		List<Carro> g = GUARDADAS.get(chave);
		if (g != null) {
			return g;
		}
		List<Carro> novas = sortear.get();
		List<Carro> antes = GUARDADAS.putIfAbsent(chave, novas);
		return antes != null ? antes : novas;
	}
}
