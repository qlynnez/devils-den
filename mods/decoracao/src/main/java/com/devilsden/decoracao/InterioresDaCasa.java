package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Predio;

/**
 * OS INTERIORES DA CASA (a decoração parte 3, a frente 1D, 18/10/2026): a ÁREA DE SERVIÇO (a pendência da parte 2: o tanque de lavar, a
 * máquina, o cesto e o varal, no cômodo pequeno colado na cozinha), o BERÇO vazio (a resposta 5 do dono: "o berço nas casas") e o COLCHÃO
 * largado no chão. A área de serviço é promovida no pós-passe, como a diretoria da parte 2 (o Interiores.ambientes não muda: a digital das
 * receitas fica a de hoje), e troca a receita de quarto do cômodo pela dela; o berço e o colchão entram depois de tudo, com o sorteio da
 * parte 3. Os números são proposta do agente.
 */
public final class InterioresDaCasa {
	/**
	 * Os ambientes de cada móvel novo da família (o teste da 1D reprova o móvel fora da lista dele): o colchão no quarto, na sala, na
	 * quitinete e na cela; o tanque na área de serviço e no canto da cozinha; o berço no quarto.
	 */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.of(
			Mobilia.COLCHAO_NO_CHAO, EnumSet.of(Ambiente.QUARTO, Ambiente.SALA, Ambiente.QUITINETE, Ambiente.CELA),
			Mobilia.TANQUE_DE_LAVAR, EnumSet.of(Ambiente.AREA_DE_SERVICO, Ambiente.COZINHA),
			Mobilia.BERCO, EnumSet.of(Ambiente.QUARTO));

	/** A chance da área de serviço em cada cozinha que tem o cômodo pequeno colado nela (e outro quarto no andar). */
	static final double AREA_DE_SERVICO = 0.55;
	/** O tamanho do cômodo da área de serviço (o quarto pequeno colado na cozinha). */
	static final int AREA_MINIMA = 4;
	static final int AREA_MAXIMA = 14;
	/**
	 * A chance do CANTO DE SERVIÇO na cozinha de 10 ou mais (a outra cara da área de serviço, "ou o canto dela"): o tanque na parede e a
	 * máquina de lavar ao lado. ⛑ 18/10/2026, a medida: o quarto pequeno colado na cozinha é raro nas casas desenhadas (42 quartos no andar
	 * de 494 cozinhas da amostra: o quarto fica em cima), e a área de serviço promovida sai em ~1 de 300 casas; o canto é o comum.
	 */
	static final double CANTO_DE_SERVICO = 0.5;
	/** A chance do berço numa casa de dois quartos ou mais: o alvo, 20 a 35% delas. */
	static final double BERCO = 0.3;
	/** A chance do colchão largado no chão (raro, na faixa de todos: 20 a 60% dos cômodos dele). */
	static final double COLCHAO = 0.24;
	/** O tanque de lavar na área de serviço (o que define o cômodo: até 80%; a autoauditoria final, 13/11/2026: era 0,85). */
	static final double TANQUE_NA_AREA = 0.78;

	private InterioresDaCasa() {
	}

	/**
	 * A receita da ÁREA DE SERVIÇO: o tanque de lavar na parede (o que define o cômodo), a máquina de lavar ao lado (65%), o cesto de roupa
	 * no canto (50%), o saco de lixo (20%). O varal (o emprestado das Ruínas) entra com a parte 2.
	 */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
		if (amb != Ambiente.AREA_DE_SERVICO) {
			return;
		}
		// a autoauditoria final (13/11/2026): o tanque (o que define a área de serviço) em TANQUE_NA_AREA (era 0,85: o teto de 80% do que
		// define); o mesmo dado
		int[] tanque = a.r.nextDouble() < (RegraDaAutoauditoria.ativa() ? TANQUE_NA_AREA : 0.85) ? a.corrida(Mobilia.TANQUE_DE_LAVAR, 1) : null;
		if (a.r.nextDouble() < 0.65 && (tanque == null || !a.aoLado(tanque, Mobilia.MAQUINA_DE_LAVAR))) {
			a.corrida(Mobilia.MAQUINA_DE_LAVAR, 1);
		}
		if (a.r.nextDouble() < 0.5) {
			a.canto(Mobilia.CESTO_DE_ROUPA);
		}
		if (a.r.nextDouble() < 0.2) {
			a.canto(Mobilia.SACO_DE_LIXO);
		}
	}

	/**
	 * As ÁREAS DE SERVIÇO do prédio (antes do resto do pós-passe): em cada andar da casa com a cozinha, o quarto pequeno (de 4 a 14 células)
	 * mais perto dela pelas passagens (a até 3 passos), quando a casa tem outro quarto, vira a área de serviço em AREA_DE_SERVICO das cozinhas
	 * (o dado da cozinha): a Sala dele é refeita com a receita nova e o sorteio da parte 3 (os outros cômodos não andam).
	 */
	static void areasDeServico(Predio p, List<Comodo> comodos, Ambiente[] base, Interiores.Sala[] salas) {
		for (int k = 0; k < comodos.size(); k++) {
			if (base[k] != Ambiente.COZINHA || salas[k] == null) {
				continue;
			}
			Comodo cozinha = comodos.get(k);
			if (Interiores.dado(p.semente(), Interiores.SAL_PARTE_3, 0xA5E5_0000L ^ Interiores.chaveDoComodo(cozinha)) >= AREA_DE_SERVICO) {
				continue;
			}
			int melhor = -1;
			int perto = Integer.MAX_VALUE;
			int quartos = 0;
			for (int j = 0; j < comodos.size(); j++) {
				Comodo c = comodos.get(j);
				// os quartos da casa (o edifício: os do andar; a casa e o sobrado: os do prédio inteiro)
				if (base[j] != Ambiente.QUARTO || salas[j] == null || p.tipo() == Predio.Tipo.EDIFICIO && c.y != cozinha.y) {
					continue;
				}
				quartos++;
				if (c.y != cozinha.y || c.tamanho() < AREA_MINIMA || c.tamanho() > AREA_MAXIMA) {
					continue;
				}
				int d = Comodos.distancia(cozinha, c);
				if (d <= 3 && (d < perto || d == perto && c.tamanho() < comodos.get(melhor).tamanho())) {
					perto = d;
					melhor = j;
				}
			}
			if (melhor < 0 || quartos < 2) {
				continue;
			}
			Comodo c = comodos.get(melhor);
			Interiores.Arranjo a = new Interiores.Arranjo(c, p.estado(), false, Interiores.sorteioDaParteTres(p.semente(), c), p.frente(),
					Ambiente.AREA_DE_SERVICO);
			a.mundoX = p.x0();
			a.mundoZ = p.z0();
			Interiores.mobiliar(a, Ambiente.AREA_DE_SERVICO);
			salas[melhor] = new Interiores.Sala(a, p, salas[melhor].v, Ambiente.AREA_DE_SERVICO);
		}
	}

	/** O pós-passe da parte 3 da casa no cômodo: o canto de serviço da cozinha e o colchão largado no chão (largado ou dobrado). */
	static void parteTres(Interiores.Sala s, Interiores.Arranjo tres) {
		if (s.ambiente == Ambiente.COZINHA && s.c.tamanho() >= 10 && tres.r.nextDouble() < CANTO_DE_SERVICO) {
			int[] tanque = tres.corrida(Mobilia.TANQUE_DE_LAVAR, 1);
			if (tanque != null && tres.r.nextDouble() < 0.6) {
				tres.aoLado(tanque, Mobilia.MAQUINA_DE_LAVAR);
			}
		}
		if (ONDE.get(Mobilia.COLCHAO_NO_CHAO).contains(s.ambiente) && s.c.tamanho() >= 6 && tres.r.nextDouble() < COLCHAO) {
			InterioresDoComercio.soltoComVariante(s, tres, Mobilia.COLCHAO_NO_CHAO, tres.r.nextDouble() < 0.7 ? 0 : 1);
		}
	}

	/**
	 * Os BERÇOS (depois de tudo): em cada casa com dois quartos ou mais (a casa e o sobrado inteiros; o edifício andar a andar; a casa do dono
	 * em cima da loja e do posto), em BERCO delas, um berço encostado no quarto do casal (o da cama de casal) ou, sem ele, no segundo quarto;
	 * a variante (inteiro, a ripa faltando, o mosquiteiro rasgado) pelo sorteio da parte 3.
	 */
	static void bercos(Predio p, List<Comodo> comodos, Interiores.Sala[] salas, Interiores.Arranjo[] tres) {
		Map<Integer, List<Integer>> casas = new TreeMap<>();
		for (int k = 0; k < salas.length; k++) {
			// a 3D (05/11/2026): o quarto de criança (o menor quarto, promovido) segue contando como quarto (a conta dos dois quartos não anda)
			if (salas[k] != null && tres[k] != null && (salas[k].ambiente == Ambiente.QUARTO || salas[k].ambiente == Ambiente.QUARTO_DE_CRIANCA)) {
				casas.computeIfAbsent(p.tipo() == Predio.Tipo.EDIFICIO ? comodos.get(k).y : 0, y -> new ArrayList<>()).add(k);
			}
		}
		for (Map.Entry<Integer, List<Integer>> e : casas.entrySet()) {
			List<Integer> quartos = e.getValue();
			if (quartos.size() < 2 || Interiores.dado(p.semente(), Interiores.SAL_PARTE_3, 0xBE2C_0000L + e.getKey()) >= BERCO) {
				continue;
			}
			// a 3D: o quarto do bebê já tem o berço dele (um berço por casa); o quarto de criança fica no fim da ordem (o berço não anda)
			boolean temBerco = false;
			for (int k : quartos) {
				temBerco |= salas[k].ambiente == Ambiente.QUARTO_DE_CRIANCA && !salas[k].onde(Mobilia.BERCO).isEmpty();
			}
			if (temBerco) {
				continue;
			}
			List<Integer> ordem = new ArrayList<>();
			for (int k : quartos) {
				if (!salas[k].onde(Mobilia.CAMA_DE_CASAL).isEmpty()) {
					ordem.add(k);
				}
			}
			List<Integer> outros = new ArrayList<>(quartos);
			outros.removeAll(ordem);
			outros.sort(java.util.Comparator.comparingInt(k -> -comodos.get(k).tamanho()));
			ordem.addAll(outros);
			for (int k : ordem) {
				SplittableRandom r = tres[k].r;
				int[] posto = tres[k].corrida(Mobilia.BERCO, 1);
				if (posto != null) {
					double u = r.nextDouble();
					salas[k].a.variante[posto[1] * salas[k].w + posto[0]] = u < 0.6 ? 0 : u < 0.8 ? 1 : 2;
					break;
				}
			}
		}
	}
}
