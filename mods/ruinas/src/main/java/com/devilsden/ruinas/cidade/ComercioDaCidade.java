package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * ONDE FICAM O BANCO, A OFICINA E A FEIRA (a ressalva 5 do dono, 16/10/2026: "gostaria de adicionar bancos e oficinas mecânicas nas
 * cidades, além de adicionar uma estrutura com ocorrência baixa nas cidades menores: as 'feirinhas'"). Conta pura, chamada pela planta da
 * vila (depois dos lotes) e pela da metrópole (depois da queda: o plano dela não muda). Tudo com o SAL próprio, num canal só dele: sem o
 * comércio (Rodovias.semComercio, só nas provas), nada aqui roda, e a planta é a de antes. O LIMITE da mudança: o banco e a oficina são
 * LOTES TROCADOS (o mesmo retângulo, a mesma semente, o mesmo piso e a mesma frente; só o tipo, os andares e o estilo mudam); a feira é um
 * quarteirão que sobrou dos estabelecimentos grandes, e os lotes dele saem (como o presídio). As ruas e as explosões não mudam.
 * <p>
 * ⚑ TODOS OS NÚMEROS SÃO PROPOSTA DO AGENTE, para o dono ajustar pelas fotos:
 * <ul>
 * <li>a VILA média (raio 115 ou mais; a vila vai de 90 a 150) tem a agência em 75% (se houver o lote), num lote de 10 de frente e 9 de fundo ou mais
 * da cruz das ruas principais (senão, perto do centro, até 0,7 do raio); a de raio 135 ou mais, a segunda em 30%;</li>
 * <li>a OFICINA em 65% das vilas, longe do centro (de 0,3 a 0,95 do raio); a vila de raio 120 ou mais, a segunda em 35%;</li>
 * <li>a FEIRA em 15% das vilas (a ocorrência baixa que o dono pediu), num dos três quarteirões livres mais perto do centro;</li>
 * <li>na METRÓPOLE, cada lote de casa (nunca a torre nem os quarteirões inteiros) pode virar banco (3,5% no centro, 2% até 0,55 do raio,
 * 0,7% até 0,8) ou oficina (0,6% até 0,55, 1,5% até 0,8, 2,2% na borda): o sorteio de cada lote é dele (um lote a mais ou a menos não muda
 * os outros), e o lote que a queda de avião toca fica como estava.</li>
 * </ul>
 */
public final class ComercioDaCidade {
	/** O sal do comércio (um canal só dele: 1 a feira, 2 o banco, 3 a oficina, 4 qual quarteirão, 5 os andares, 6 o estilo; os lotes, 10). */
	public static final long SAL = 0x0C03_E2C1_0B4A_7E15L;
	public static final int RAIO_DO_BANCO = 115;
	public static final double BANCO_NA_VILA = 0.75;
	public static final int RAIO_DO_SEGUNDO_BANCO = 135;
	public static final double SEGUNDO_BANCO = 0.3;
	public static final double OFICINA_NA_VILA = 0.65;
	public static final int RAIO_DA_SEGUNDA_OFICINA = 120;
	public static final double SEGUNDA_OFICINA = 0.35;
	public static final double FEIRA_NA_VILA = 0.15;
	/** As chances de cada lote da metrópole, pelas zonas (até 0,28 do raio, 0,55, 0,8 e a borda). */
	public static final double[] BANCO_NA_METROPOLE = {0.035, 0.02, 0.007, 0};
	public static final double[] OFICINA_NA_METROPOLE = {0, 0.006, 0.015, 0.022};
	/** O lote maior que serve (o quarteirão inteiro nunca vira banco nem oficina). */
	static final int LOTE_MAXIMO = 24;

	/** Um quarteirão livre da vila: o retângulo {x0, z0, x1, z1}, a frente e o piso. */
	public record Quarteirao(int[] r, Frente frente, int piso) {
	}

	private ComercioDaCidade() {
	}

	/** O dado do comércio da cidade no canal. */
	static double dado(Povoados povoados, long semente, long canal) {
		return povoados.dado(Povoados.mistura(semente ^ SAL), canal, 0);
	}

	/** A vila tem a feira pelo dado (o quarteirão ainda pode faltar). */
	public static boolean temFeira(Povoados povoados, Povoado vila) {
		return dado(povoados, vila.semente(), 1) < FEIRA_NA_VILA;
	}

	/** A largura na fachada e o fundo do lote, no quadro do desenho (a frente leste ou oeste troca os lados). */
	static int[] noQuadro(Predio p) {
		boolean troca = p.frente() == Frente.LESTE || p.frente() == Frente.OESTE;
		return troca ? new int[] {p.profundidade(), p.largura()} : new int[] {p.largura(), p.profundidade()};
	}

	/**
	 * O lote de casa (não o quarteirão, a praça nem um estabelecimento grande) serve para o tipo: o tipo de antes e o tamanho. O galpão só
	 * na metrópole (o galpão de lote da borda; o da vila é sempre um quarteirão inteiro).
	 */
	static boolean serve(Predio p, Tipo novo, boolean metropole) {
		int[] wd = noQuadro(p);
		if (wd[0] > LOTE_MAXIMO || wd[1] > LOTE_MAXIMO || !PrediosDoComercio.cabe(novo, wd[0], wd[1])) {
			return false;
		}
		return switch (p.tipo()) {
			case CASA, SOBRADO, ESQUELETO, MURO, LOJA -> true;
			case FARMACIA, CONVENIENCIA -> novo == Tipo.BANCO;
			case EDIFICIO -> novo == Tipo.BANCO || p.andares() <= 7;
			case GALPAO -> metropole && novo == Tipo.OFICINA;
			default -> false;
		};
	}

	/** O lote trocado: o mesmo retângulo, a mesma semente, o mesmo piso, a mesma frente e o mesmo estado; o tipo, os andares e o estilo novos. */
	static Predio trocado(Povoados povoados, Predio p, Tipo novo, boolean metropole) {
		double u = dado(povoados, p.semente(), 5);
		// o banco de 2 andares só no lote de 11 de fundo ou mais (a escada atrás do balcão pede 4 de fundo na área dos caixas)
		int andares = novo == Tipo.BANCO && noQuadro(p)[1] >= 11 && u < (metropole ? 0.6 : 0.25) ? 2 : 1;
		Estilo estilo = Estabelecimentos.estilo(novo, p.estilo(), dado(povoados, p.semente(), 6));
		return new Predio(novo, p.x0(), p.z0(), p.x1(), p.z1(), andares, p.piso(), estilo, p.frente(), p.estado(), p.semente());
	}

	// ================================================================================================================= a vila
	/**
	 * O comércio da vila, na lista dos prédios dela (depois dos lotes): a FEIRA primeiro (os lotes do quarteirão dela saem), depois o BANCO
	 * e a OFICINA (os lotes trocados). 'sobras': os quarteirões livres dos estabelecimentos grandes, do mais perto do centro para fora.
	 */
	static void naVila(List<Predio> predios, Povoado vila, Povoados povoados, List<Quarteirao> sobras, double estadoDaVila) {
		long sv = vila.semente();
		// 1. a feira
		if (temFeira(povoados, vila) && !sobras.isEmpty()) {
			List<Quarteirao> boas = new ArrayList<>();
			for (Quarteirao q : sobras) {
				int[] r = q.r();
				boolean troca = q.frente() == Frente.LESTE || q.frente() == Frente.OESTE;
				int w = troca ? r[3] - r[1] + 1 : r[2] - r[0] + 1;
				int d = troca ? r[2] - r[0] + 1 : r[3] - r[1] + 1;
				if (PrediosDoComercio.cabe(Tipo.FEIRA, w, d) && boas.size() < 3) {
					boas.add(q);
				}
			}
			if (!boas.isEmpty()) {
				Quarteirao q = boas.get(Math.min(boas.size() - 1, (int) (dado(povoados, sv, 4) * boas.size())));
				int[] r = q.r();
				predios.removeIf(p -> p.tipo() != Tipo.PRACA && p.encosta(r[0], r[1], r[2], r[3], 0));
				long semente = Povoados.mistura(sv ^ SAL ^ (r[0] * 31L + r[1] * 131L));
				double estado = Math.max(0.25, Math.min(0.95, estadoDaVila + 0.4 * (povoados.dado(semente, 3, 311) - 0.5)));
				predios.add(new Predio(Tipo.FEIRA, r[0], r[1], r[2], r[3], 0, q.piso(), Estilo.CONCRETO, q.frente(), estado, semente));
			}
		}
		// 2. o banco (a vila média) e 3. a oficina; os limiares pelo raio SORTEADO (a J2, 26/11/2026: a fração de vilas com cada um fica a de
		// antes no disco 30% maior)
		int[] centro = {vila.x(), vila.z()};
		if (vila.raioSorteado() >= RAIO_DO_BANCO && dado(povoados, sv, 2) < BANCO_NA_VILA) {
			int quantos = vila.raioSorteado() >= RAIO_DO_SEGUNDO_BANCO && dado(povoados, sv, 7) < SEGUNDO_BANCO ? 2 : 1;
			trocarNaVila(predios, vila, povoados, Tipo.BANCO, quantos, 0, 0.7, 30, centro);
		}
		if (dado(povoados, sv, 3) < OFICINA_NA_VILA) {
			int quantas = vila.raioSorteado() >= RAIO_DA_SEGUNDA_OFICINA && dado(povoados, sv, 8) < SEGUNDA_OFICINA ? 2 : 1;
			trocarNaVila(predios, vila, povoados, Tipo.OFICINA, quantas, 0.3, 0.95, 40, centro);
		}
	}

	/**
	 * Troca até 'quantos' lotes da vila pelo tipo: os que servem, de 'de' a 'ate' do raio, pelo menor dado de cada lote (o banco, primeiro
	 * os da cruz das ruas principais); os escolhidos ficam a 'longe' blocos um do outro.
	 */
	private static void trocarNaVila(List<Predio> predios, Povoado vila, Povoados povoados, Tipo novo, int quantos, double de, double ate,
			int longe, int[] centro) {
		List<Integer> candidatos = new ArrayList<>();
		for (int i = 0; i < predios.size(); i++) {
			Predio p = predios.get(i);
			double dist = Math.hypot((p.x0() + p.x1()) / 2.0 - centro[0], (p.z0() + p.z1()) / 2.0 - centro[1]) / vila.raio();
			if (dist >= de && dist <= ate && serve(p, novo, false)) {
				candidatos.add(i);
			}
		}
		boolean daCruz = novo == Tipo.BANCO && candidatos.stream().anyMatch(i -> naCruz(predios.get(i), centro));
		candidatos.sort(Comparator.comparingDouble(i -> (daCruz && !naCruz(predios.get(i), centro) ? 1 : 0)
				+ dado(povoados, predios.get(i).semente(), novo == Tipo.BANCO ? 10 : 11)));
		List<Predio> escolhidos = new ArrayList<>();
		for (int i : candidatos) {
			if (escolhidos.size() >= quantos) {
				break;
			}
			Predio p = predios.get(i);
			boolean perto = false;
			for (Predio e : escolhidos) {
				perto |= Math.hypot(e.x0() - p.x0(), e.z0() - p.z0()) < longe;
			}
			if (perto) {
				continue;
			}
			Predio t = trocado(povoados, p, novo, false);
			predios.set(i, t);
			escolhidos.add(t);
		}
	}

	/** O lote fica de frente para uma das duas ruas da cruz principal (a rua no meio dela, a RECUO da fachada)? */
	static boolean naCruz(Predio p, int[] centro) {
		int recuo = PlantaDaVila.RECUO;
		return switch (p.frente()) {
			case NORTE -> p.z0() - recuo == centro[1];
			case SUL -> p.z1() + recuo == centro[1];
			case OESTE -> p.x0() - recuo == centro[0];
			case LESTE -> p.x1() + recuo == centro[0];
		};
	}

	// ============================================================================================================ a metrópole
	/** A zona do lote na metrópole (0 o centro, 1 até 0,55, 2 até 0,8, 3 a borda), como a dos prédios. */
	static int zona(Predio p, Povoado m) {
		double d = Math.hypot((p.x0() + p.x1()) / 2.0 - m.x(), (p.z0() + p.z1()) / 2.0 - m.z()) / m.raio();
		return d < 0.28 ? 0 : d < 0.55 ? 1 : d < 0.8 ? 2 : 3;
	}

	/**
	 * O comércio da metrópole, na lista dos prédios dela (o passo 7, depois da queda): cada lote que serve vira banco ou oficina pelo dado DELE
	 * (as chances da zona); o lote que a queda toca ('queda', ou null) fica como estava. Devolve quantos trocou.
	 */
	static int naMetropole(List<Predio> predios, Povoado m, Povoados povoados, QuedaNaMetropole.Plano queda) {
		int trocados = 0;
		for (int i = 0; i < predios.size(); i++) {
			Predio p = predios.get(i);
			int z = zona(p, m);
			double u = dado(povoados, p.semente(), 12);
			Tipo novo = u < BANCO_NA_METROPOLE[z] ? Tipo.BANCO : u < BANCO_NA_METROPOLE[z] + OFICINA_NA_METROPOLE[z] ? Tipo.OFICINA : null;
			if (novo == null || !serve(p, novo, true) || queda != null && Arquiteto.naQueda(queda, p) != null) {
				continue;
			}
			predios.set(i, trocado(povoados, p, novo, true));
			trocados++;
		}
		return trocados;
	}
}
