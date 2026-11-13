package com.devilsden.decoracao;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.decoracao.InterioresDaIndustria.DeQue;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * A INDÚSTRIA POR DENTRO DA 4A (a decoração parte 3, a onda 4, a frente 4A, 06/11/2026; a lista §3.6; as fichas IN 12, 14, 15, 18 e 25, MI 8 e
 * os cortes da 1F, da 2S e da 3D: o extintor e o relógio, os miúdos de verdade, o laboratório, o carrinho de mão; ⚑ os números são proposta
 * do agente, para o dono julgar nas fotos). A chave é a RegraDa4A (e a da 3I: tudo daqui passa pelo pós-passe dela): na regra de antes e no
 * mundo sem a parte 3, nada daqui. Tudo sai pelas listas que a 3I já leva ao mundo (o Mobiliar.industria põe os do chão, o retoque da 3I dá
 * a variante e põe os de parede), sem gancho novo no mundo:
 * <ul>
 * <li>O REFAZER (refazer, no InterioresDaIndustria.local, antes do pós-passe da 3I): o VESTIÁRIO da entrada (55% dos distritos: o cômodo
 * pequeno do térreo, de 8 a 30, mais perto do refeitório; os bancos com o cabideiro, os armários cinza e bege, o box e a pia) e o
 * LABORATÓRIO (o corte da 2S: 25% das entradas, uma sala de cima do escritório com a receita do laboratório da saúde). Os outros cômodos
 * não andam: as receitas leem os ambientes de antes, e só os promovidos são refeitos, com o sorteio daqui;</li>
 * <li>O PÓS-PASSE (no Industria3I.posPasse, os novos da 4A antes do turno: o retoque da 3I lê as duas listas alinhadas): o REATOR no envase
 * (o galpão da química, 35%: a fileira de 1 a 3 longe da parede), a ENSACADEIRA no ensacamento (o galpão dos silos, 50%: na cabeça da
 * esteira de roletes ou na parede, e o saco empedrado no pé), o BANCO DE BATERIAS na casa de comando da subestação (60%, a fila de 2 a 4) e
 * na sala de controle (20%), o CALDEIRÃO no refeitório (30%), o CARRINHO DE MÃO no galpão (15%) e os MIÚDOS DE VERDADE (a latinha, a PET,
 * o jornal: 30% dos cômodos);</li>
 * <li>O PÉ DOS SILOS (aoAr, no fim do pós-passe, antes do turno): os MIÚDOS DOS SILOS no chão ao ar colado na casca de um silo ou da torre do
 * elevador (o gancho mínimo, pela obra: a célula do y 1 de fora, o chão firme, a casca alta ao lado; sem contrato novo das Ruínas);</li>
 * <li>OS DE PAREDE (naParede, no fim do Industria3I.daParede): o EXTINTOR perto das portas dos galpões e dos cômodos da entrada e o RELÓGIO
 * DE PAREDE no refeitório, no escritório e no vestiário (o corte da 1F), fora das paredes que a 3I usou.</li>
 * </ul>
 */
public final class Industria4A {
	/** O sal da 4A na indústria (o sorteio próprio; único no SaisTest). */
	static final long SAL = 0x1D04_DEC0_3000_4A04L;

	/** Os ambientes de cada item da 4A na indústria (os do chão; o extintor e o relógio de parede são os da parte 2, fora desta tabela). */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.ofEntries(
			Map.entry(Mobilia.REATOR_DE_AGITACAO, EnumSet.of(Ambiente.GALPAO)),
			Map.entry(Mobilia.ENSACADEIRA, EnumSet.of(Ambiente.GALPAO)),
			Map.entry(Mobilia.BANCO_DE_BATERIAS, EnumSet.of(Ambiente.ESCRITORIO_DA_INDUSTRIA)),
			Map.entry(Mobilia.BANCO_DE_VESTIARIO, EnumSet.of(Ambiente.VESTIARIO)),
			Map.entry(Mobilia.MIUDOS_DOS_SILOS, EnumSet.of(Ambiente.GALPAO)),
			Map.entry(Mobilia.CALDEIRAO_BASCULANTE, EnumSet.of(Ambiente.REFEITORIO)),
			// o corte da 3D: o carrinho de mão no galpão
			Map.entry(Mobilia.CARRINHO_DE_MAO, EnumSet.of(Ambiente.GALPAO, Ambiente.USINAGEM)),
			// o EPI da 3I no chão do vestiário (a lista §3.6: "comum no vestiário")
			Map.entry(Mobilia.EPIS_LARGADOS, EnumSet.of(Ambiente.VESTIARIO)),
			// o corte da 1F: os miúdos de verdade dentro dos cômodos da indústria
			Map.entry(Mobilia.LATINHA, EnumSet.of(Ambiente.GALPAO, Ambiente.USINAGEM, Ambiente.REFEITORIO, Ambiente.ESCRITORIO_DA_INDUSTRIA,
					Ambiente.VESTIARIO)),
			Map.entry(Mobilia.GARRAFA_PET, EnumSet.of(Ambiente.GALPAO, Ambiente.USINAGEM, Ambiente.REFEITORIO, Ambiente.VESTIARIO)),
			Map.entry(Mobilia.JORNAL_NO_CHAO, EnumSet.of(Ambiente.GALPAO, Ambiente.USINAGEM, Ambiente.REFEITORIO, Ambiente.ESCRITORIO_DA_INDUSTRIA)));

	// ---------------------------------------------------------------------------------------- as chances (⚑ proposta do agente)
	/** O vestiário por entrada de distrito (a ficha IN 25: "a sala em 40 a 55%"). */
	static final double VESTIARIO = 0.55;
	/** Os bancos no vestiário (com os armários, o que define a sala: até 80%; a autoauditoria final, 13/11/2026: estavam em todos). */
	static final double BANCOS_NO_VESTIARIO = 0.78;
	/** O laboratório por entrada (o corte da 2S). */
	static final double LABORATORIO = 0.25;
	/** O reator no galpão do envase (a ficha IN 12). */
	static final double REATOR = 0.35;
	/** A ensacadeira no galpão do ensacamento (a ficha IN 14). */
	static final double ENSACADEIRA = 0.50;
	static final double SACOS_NO_ENSACAMENTO = 0.40;
	/** O banco de baterias na casa de comando da subestação e na sala de controle (a ficha IN 18: 60%). */
	static final double BATERIAS_NA_SUBESTACAO = 0.60;
	static final double BATERIAS_NA_SALA_DE_CONTROLE = 0.20;
	static final double CALDEIRAO_NA_INDUSTRIA = 0.30;
	static final double CARRINHO_NO_GALPAO = 0.15;
	static final double MIUDOS_DE_VERDADE = 0.30;
	/** O pé dos silos (a ficha IN 15): as baterias com os focos, de 1 a 3 focos. */
	static final double FOCOS_NOS_SILOS = 0.55;
	/** O extintor por galpão e por cômodo da entrada; o relógio de parede por cômodo da entrada (o corte da 1F). */
	static final double EXTINTOR = 0.45;
	static final double RELOGIO = 0.35;

	private Industria4A() {
	}

	/**
	 * O contexto da 4A numa obra: o ambiente de cada cômodo DEPOIS da 4A (o vestiário, o laboratório; os outros, os de antes), se o lote dos
	 * silos é de cimento (o pó cinza da ensacadeira) e os miúdos do pé dos silos (no quadro local, antes do turno).
	 */
	public record Contexto(Ambiente[] ambientes, boolean cimento, List<Interiores.Movel> aoAr) {
	}

	static SplittableRandom sorteio(long semente, Comodo c, long chave) {
		return new SplittableRandom(Povoados.mistura(semente ^ SAL ^ chave * 0x2545_F491_4F6C_DD1DL ^ ((long) c.y << 32 ^ c.celulas[0]) * 0x9E3779B97F4A7C15L));
	}

	static double dado(long semente, long chave) {
		return (Povoados.mistura(semente ^ SAL ^ chave * 0x9E3779B97F4A7C15L) >>> 11) * 0x1.0p-53;
	}

	/** O lote dos silos é o de cimento (o pó cinza no chão: o cascalho no y 0 da obra)? */
	static boolean cimento(Obra.Pronta o) {
		int n = 0;
		for (int u = 0; u < o.lu(); u += 3) {
			for (int w = 0; w < o.lv(); w += 3) {
				n += o.em(u, 0, w) == Material.CASCALHO ? 1 : 0;
			}
		}
		return n >= 6;
	}

	/** O contexto da 4A na obra (os ambientes depois da promoção; o cimento e o pé dos silos). Fora da 4A, null. */
	static Contexto contexto(Obra.Pronta o, DeQue de, long semente, List<Comodo> comodos, Ambiente[] amb) {
		if (!RegraDa4A.ativa()) {
			return null;
		}
		Ambiente[] a = amb.clone();
		if (de == DeQue.ENTRADA) {
			int ve = vestiario(comodos, amb, semente);
			if (ve >= 0) {
				a[ve] = Ambiente.VESTIARIO;
			}
			int lab = laboratorio(comodos, amb, semente, ve);
			if (lab >= 0) {
				a[lab] = Ambiente.LABORATORIO;
			}
		}
		boolean cimento = de == DeQue.SILOS && o != null && cimento(o);
		List<Interiores.Movel> aoAr = de == DeQue.SILOS && o != null ? peDosSilos(o, semente, cimento) : List.of();
		return new Contexto(a, cimento, aoAr);
	}

	// ============================================================================================ o refazer (o vestiário, o laboratório)

	/**
	 * O índice do vestiário na entrada, ou -1: um andar de cima do escritório (de 8 a 150; o mais baixo deles, o 2º andar). A entrada tem o
	 * refeitório num prédio de uma sala só e o escritório de 2 ou 3 andares sem divisão (cada andar uma sala de ~100): o vestiário do pessoal
	 * da fábrica fica no andar de cima da administração (⚑ proposta do agente: medido em 11/2026, a entrada não tem outra sala pequena).
	 */
	static int vestiario(List<Comodo> comodos, Ambiente[] amb, long semente) {
		if (dado(semente, 0x7E57_0001L) >= VESTIARIO) {
			return -1;
		}
		int melhor = -1;
		for (int k = 0; k < comodos.size(); k++) {
			Comodo c = comodos.get(k);
			if (amb[k] != Ambiente.ESCRITORIO_DA_INDUSTRIA || c.y <= 1 || c.tamanho() < 8 || c.tamanho() > 150) {
				continue;
			}
			if (melhor < 0 || c.y < comodos.get(melhor).y) {
				melhor = k;
			}
		}
		return melhor;
	}

	/** O índice do laboratório na entrada (uma sala de cima do escritório, de 8 a 150, que não é o vestiário), ou -1. */
	static int laboratorio(List<Comodo> comodos, Ambiente[] amb, long semente, int vestiario) {
		if (dado(semente, 0x7E57_0002L) >= LABORATORIO) {
			return -1;
		}
		List<Integer> salas = new ArrayList<>();
		for (int k = 0; k < comodos.size(); k++) {
			Comodo c = comodos.get(k);
			if (k != vestiario && amb[k] == Ambiente.ESCRITORIO_DA_INDUSTRIA && c.y > 1 && c.tamanho() >= 8 && c.tamanho() <= 150) {
				salas.add(k);
			}
		}
		return salas.isEmpty() ? -1 : salas.get((int) (dado(semente, 0x7E57_0003L) * salas.size()));
	}

	/**
	 * O REFAZER da 4A na obra: os móveis das receitas dos cômodos promovidos (o vestiário, o laboratório) saem e a receita nova entra, com o
	 * sorteio da 4A, no fim da lista; os dos outros cômodos ficam, na mesma ordem.
	 */
	static List<Interiores.Movel> refazer(Contexto ctx, Ambiente[] amb, List<Comodo> comodos, List<Interiores.Movel> antes, long semente, double estado) {
		if (ctx == null) {
			return antes;
		}
		List<Integer> refeitos = new ArrayList<>();
		for (int k = 0; k < comodos.size(); k++) {
			if (ctx.ambientes()[k] != amb[k]) {
				refeitos.add(k);
			}
		}
		if (refeitos.isEmpty()) {
			return antes;
		}
		Set<Long> deles = new HashSet<>();
		for (int k : refeitos) {
			Comodo c = comodos.get(k);
			for (int i : c.celulas) {
				deles.add(Industria3I.chave(i % c.largura, c.y, i / c.largura));
			}
		}
		List<Interiores.Movel> saida = new ArrayList<>();
		for (Interiores.Movel m : antes) {
			if (!deles.contains(Industria3I.chave(m.x(), m.y(), m.z()))) {
				saida.add(m);
			}
		}
		for (int k : refeitos) {
			Comodo c = comodos.get(k);
			Ambiente a = ctx.ambientes()[k];
			Interiores.Arranjo arr = new Interiores.Arranjo(c, estado, false, sorteio(semente, c, 0x4A10L), Predio.Frente.NORTE, a);
			arr.semDuplo = true;
			// o lugar da obra no dado do cômodo (a autoauditoria final, 13/11/2026: as bancadas do laboratório sorteiam pelo dado do cômodo à parte,
			// que lê o canto; sem ele, toda entrada do mesmo desenho decidia igual); a obra não tem duplo, e o canto só entra nesse dado
			arr.mundoX = (int) semente;
			arr.mundoZ = (int) (semente >>> 32);
			Interiores.mobiliar(arr, a);
			// a autoauditoria final (13/11/2026): os bancos do vestiário (com os armários, o que define a sala: até 80%) em BANCOS_NO_VESTIARIO;
			// estavam em todos (53 de 53 no censo). O vestiário sem eles só perde os bancos: o resto do sorteio dele não anda
			if (a == Ambiente.VESTIARIO && RegraDaAutoauditoria.ativa() && dado(semente, 0x7E57_0005L ^ ((long) c.y << 32 ^ c.celulas[0])) >= BANCOS_NO_VESTIARIO) {
				for (int i : c.celulas) {
					if (arr.ocupa[i] == Mobilia.BANCO_DE_VESTIARIO) {
						arr.ocupa[i] = null;
					}
				}
			}
			for (int i : c.celulas) {
				if (arr.ocupa[i] != null) {
					saida.add(new Interiores.Movel(i % c.largura, c.y, i / c.largura, arr.ocupa[i], arr.rumo[i], arr.estado[i], arr.pes[i], arr.variante[i]));
				}
			}
		}
		return saida;
	}

	/**
	 * O VESTIÁRIO (IN 25): os ARMÁRIOS de veneziana de hoje nas paredes na cor do vestiário (o cinza e o bege de fábrica: as variantes da 4A do
	 * armário de bombeiro), abertos e vazios em 35%; os BANCOS em fileira no meio, ao longo do comprido (de 2 a 6: o banco só ou com o
	 * cabideiro, o macacão, a toalha; o quebrado), o box, a pia e a privada no de 16 ou mais, os EPIs no chão, a lixeira, a papelada.
	 */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
		if (amb != Ambiente.VESTIARIO) {
			return;
		}
		SplittableRandom r = a.r;
		boolean bege = r.nextDouble() < 0.4;
		boolean grande = n >= 60;
		for (int k = grande ? 2 : 1; k > 0; k--) {
			a.corrida(Mobilia.ARMARIO_DE_BOMBEIRO, 2 + r.nextInt(grande ? 5 : 4));
			for (int[] p : a.daCorrida) {
				int i = p[1] * a.w + p[0];
				boolean aberto = r.nextDouble() < 0.35;
				a.variante[i] = (bege ? 2 : 1) + (aberto ? 2 : 0);
				if (a.estado[i] != Mobilia.Estado.INTEIRO) {
					a.estado[i] = Mobilia.Estado.GASTO;
				}
			}
		}
		// os bancos em fileira ao longo do comprido (uma no meio; no grande, duas, a um terço e a dois terços)
		boolean emX = a.x1 - a.x0 >= a.z1 - a.z0;
		int[] meios = grande ? new int[] {emX ? a.z0 + (a.z1 - a.z0) / 3 : a.x0 + (a.x1 - a.x0) / 3, emX ? a.z0 + 2 * (a.z1 - a.z0) / 3
				: a.x0 + 2 * (a.x1 - a.x0) / 3} : new int[] {emX ? (a.z0 + a.z1) / 2 : (a.x0 + a.x1) / 2};
		boolean comCabideiro = r.nextDouble() < 0.6;
		for (int meio : meios) {
			int quantos = 2 + r.nextInt(5);
			int postos = 0;
			for (int t = emX ? a.x0 + 1 : a.z0 + 1; t <= (emX ? a.x1 - 1 : a.z1 - 1) && postos < quantos; t++) {
				int x = emX ? t : meio;
				int z = emX ? meio : t;
				if (Aeroporto4A.por(null, a, x, z, Mobilia.BANCO_DE_VESTIARIO, emX ? 0 : 1, Aeroporto4A.gastoOuInteiro(a),
						varianteDoBanco(r, comCabideiro, bege))) {
					postos++;
				}
			}
		}
		// o canto do banho (o box, a pia, a privada) em parte deles: o vestiário de troca não tem chuveiro
		if (n >= 16 && r.nextDouble() < 0.6) {
			a.canto(Mobilia.BOX_DE_BANHEIRO);
			a.corrida(Mobilia.PIA_DE_BANHEIRO, 1);
			if (r.nextDouble() < 0.6) {
				a.canto(Mobilia.PRIVADA);
			}
		}
		if (r.nextDouble() < 0.5) {
			a.canto(Mobilia.LIXEIRA_DE_POSTE);
		}
		if (r.nextDouble() < 0.6) {
			for (int t = 0; t < 8; t++) {
				int i = a.c.celulas[r.nextInt(a.c.celulas.length)];
				if (Aeroporto4A.por(null, a, i % a.w, i / a.w, Mobilia.EPIS_LARGADOS, r.nextInt(4), Mobilia.Estado.GASTO, Industria3I.varianteDoEpi(r.nextDouble()))) {
					break;
				}
			}
		}
		if (r.nextDouble() < 0.4) {
			a.solto(Mobilia.PAPELADA);
		}
	}

	/**
	 * A variante do banco do vestiário: com o cabideiro (60% dos vestiários), o vazio 45%, o macacão azul-marinho 22%, o cinza 13%, a toalha 12%;
	 * sem ele, o banco cinza ou bege (a cor do vestiário); o quebrado 8% em todos.
	 */
	static int varianteDoBanco(SplittableRandom r, boolean comCabideiro, boolean bege) {
		if (r.nextDouble() < 0.08) {
			return 6;
		}
		if (!comCabideiro) {
			return bege ? 1 : 0;
		}
		return 2 + Aeroporto4A.pesos(r, 45, 22, 13, 12, 8) % 4;
	}

	// ============================================================================================ o pós-passe (no da 3I, antes do turno)

	/**
	 * Os novos da 4A num GALPÃO ou na USINAGEM, no Arranjo do pós-passe da 3I (o 'novo' é o da 3I: a ordem das células), depois dos da 3I e
	 * antes do turno: o reator, a ensacadeira e os sacos, o carrinho de mão e os miúdos de verdade. O sorteio é o daqui (o da 3I não anda).
	 */
	static void noGalpao(Interiores.Arranjo arr, boolean[] novo, DeQue de, Contexto ctx, Volume v, long semente, int k) {
		Comodo c = arr.c;
		Interiores.Arranjo q = new Interiores.Arranjo(arr, sorteio(semente, c, 0x4A20L + k));
		SplittableRandom r = q.r;
		Ambiente a = ctx.ambientes()[k];
		if (c.tamanho() >= 24) {
			if (de == DeQue.QUIMICA && r.nextDouble() < REATOR) {
				reatores(q, novo, v, 1 + r.nextInt(3));
			}
			if (de == DeQue.SILOS && r.nextDouble() < ENSACADEIRA) {
				for (int n = 1 + (c.tamanho() >= 200 && r.nextDouble() < 0.4 ? 1 : 0); n > 0; n--) {
					ensacadeira(q, novo, v, ctx.cimento());
				}
			}
			if (de == DeQue.SILOS && r.nextDouble() < SACOS_NO_ENSACAMENTO) {
				for (int n = 1 + r.nextInt(2); n > 0; n--) {
					miudo(q, novo, Mobilia.MIUDOS_DOS_SILOS, new int[] {0, 1, 2, 6}[r.nextInt(4)]);
				}
			}
			if (r.nextDouble() < CARRINHO_NO_GALPAO) {
				carrinhoDeMao(q, novo, v);
			}
		}
		if (r.nextDouble() < MIUDOS_DE_VERDADE) {
			miudosDeVerdade(q, novo, a, 1 + r.nextInt(2));
		}
	}

	/**
	 * Os novos da 4A num cômodo da ENTRADA ou da SUBESTAÇÃO (o refeitório, o escritório, a sala de controle, a casa de comando, o vestiário, o
	 * laboratório), com o que já está nele (a lista 'saida' até aqui), na ordem das células: o banco de baterias, o caldeirão, os miúdos.
	 */
	static List<Interiores.Movel> noComodo(DeQue de, long semente, Volume v, Comodo c, int k, Ambiente a, List<Interiores.Movel> saida) {
		List<Interiores.Movel> novos = new ArrayList<>();
		if (c.tamanho() < 6 || a == Ambiente.NENHUM) {
			return novos;
		}
		Interiores.Arranjo q = new Interiores.Arranjo(c, 0.6, false, sorteio(semente, c, 0x4A30L + k), Predio.Frente.NORTE, a);
		q.semDuplo = true;
		Set<Long> antes = new HashSet<>();
		for (Interiores.Movel m : saida) {
			if (m.y() == c.y && c.contem(m.x(), m.z())) {
				int i = m.z() * c.largura + m.x();
				antes.add((long) i);
				q.ocupa[i] = m.mobilia();
				q.rumo[i] = m.rumo();
				q.estado[i] = m.estado();
				q.variante[i] = m.variante();
				if (!m.mobilia().passavel()) {
					q.postos++;
				}
			}
		}
		boolean[] novo = new boolean[c.reservada.length];
		SplittableRandom r = q.r;
		if (a == Ambiente.ESCRITORIO_DA_INDUSTRIA) {
			double chance = de == DeQue.SUBESTACAO ? BATERIAS_NA_SUBESTACAO : BATERIAS_NA_SALA_DE_CONTROLE;
			if (c.tamanho() >= 8 && r.nextDouble() < chance) {
				baterias(q, novo, v, de == DeQue.SUBESTACAO ? 2 + r.nextInt(3) : 1);
			}
		} else if (a == Ambiente.REFEITORIO) {
			if (c.tamanho() >= 12 && r.nextDouble() < CALDEIRAO_NA_INDUSTRIA) {
				Base4A.caldeirao(null, q, v, Set.of());
				for (int i : c.celulas) {
					if (q.ocupa[i] != null && !antes.contains((long) i)) {
						novo[i] = true;
					}
				}
			}
		}
		if (a != Ambiente.LABORATORIO && r.nextDouble() < MIUDOS_DE_VERDADE) {
			miudosDeVerdade(q, novo, a, 1 + r.nextInt(2));
		}
		for (int i : c.celulas) {
			if (novo[i] && q.ocupa[i] != null) {
				novos.add(new Interiores.Movel(i % c.largura, c.y, i / c.largura, q.ocupa[i], q.rumo[i], q.estado[i], false, q.variante[i]));
			}
		}
		return novos;
	}

	/** Põe e marca (o 'por' da 4A: sem a densidade, o caminho aberto; o bloco de cima livre no Volume para o que passa do bloco). */
	private static boolean por(Interiores.Arranjo q, boolean[] novo, Volume v, int x, int z, Mobilia m, int rumo, Mobilia.Estado e, int variante) {
		if (!q.c.contem(x, z) || (m.precisaDoDeCima() || m.passaDoBloco()) && v.em(x, q.c.y + 1, z).solida()) {
			return false;
		}
		if (Aeroporto4A.por(null, q, x, z, m, rumo, e, variante)) {
			novo[z * q.w + x] = true;
			return true;
		}
		return false;
	}

	/** A variante do reator: inteiro com a boca aberta 30%, a boca fechada 20%, gasto 25%, sem o motor 15%, sem a escadinha 10%. */
	static int varianteDoReator(SplittableRandom r) {
		return Aeroporto4A.pesos(r, 30, 20, 25, 15, 10);
	}

	/** O REATOR DE AGITAÇÃO (IN 12): a fileira de 'quantos' (de 2 em 2) longe da parede no galpão do envase; não tomba. Devolve quantos pôs. */
	static int reatores(Interiores.Arranjo q, boolean[] novo, Volume v, int quantos) {
		SplittableRandom r = q.r;
		for (int t = 0; t < 12; t++) {
			int i = q.c.celulas[r.nextInt(q.c.celulas.length)];
			int x = i % q.w;
			int z = i / q.w;
			int lado = r.nextInt(2);
			int rumo = r.nextInt(4);
			int postos = 0;
			for (int k = 0; k < quantos; k++) {
				int tx = x + 2 * k * (lado == 0 ? 1 : 0);
				int tz = z + 2 * k * (lado == 1 ? 1 : 0);
				if (!q.c.contem(tx, tz) || q.c.paredes[tz * q.w + tx] != 0
						|| !por(q, novo, v, tx, tz, Mobilia.REATOR_DE_AGITACAO, rumo, Industria3I.gastoOuInteiro(q), varianteDoReator(r))) {
					break;
				}
				postos++;
			}
			if (postos > 0) {
				return postos;
			}
		}
		return 0;
	}

	/** A variante da ensacadeira: o saco no bico 50% (o pó pela cara do lote), sem o saco 20%, o saco caído no pé 12%, gasta 10%, o funil caído 8%. */
	static int varianteDaEnsacadeira(SplittableRandom r, boolean cimento) {
		return switch (Aeroporto4A.pesos(r, 48, 20, 12, 10, 10)) {
			case 0 -> cimento ? 0 : 1;
			case 1 -> 2;
			case 2 -> 3;
			case 3 -> 4;
			default -> 5;
		};
	}

	/**
	 * A ENSACADEIRA (IN 14): na cabeça da esteira de roletes da 3I (a célula depois da ponta dela, no eixo, virada para a esteira: o saco desce
	 * do bico na esteira), ou encostada na parede; o saco empedrado (os miúdos dos silos) ao lado em metade. Devolve se pôs.
	 */
	static boolean ensacadeira(Interiores.Arranjo q, boolean[] novo, Volume v, boolean cimento) {
		SplittableRandom r = q.r;
		List<int[]> lugares = new ArrayList<>();
		for (int i : q.c.celulas) {
			if (q.ocupa[i] != Mobilia.ESTEIRA_DE_ROLETES) {
				continue;
			}
			for (int k = 0; k < 4; k++) {
				int nx = i % q.w + Comodos.DX[k];
				int nz = i / q.w + Comodos.DZ[k];
				int ox = i % q.w - Comodos.DX[k];
				int oz = i / q.w - Comodos.DZ[k];
				// a ponta da linha (do outro lado continua a esteira): a ensacadeira em (nx, nz), virada para a esteira (o rumo oposto a k)
				if (q.c.contem(ox, oz) && q.ocupa[oz * q.w + ox] == Mobilia.ESTEIRA_DE_ROLETES && q.livre(nx, nz)) {
					lugares.add(new int[] {nx, nz, (k + 2) & 3});
				}
			}
		}
		java.util.Collections.shuffle(lugares, new java.util.Random(r.nextLong()));
		if (lugares.isEmpty()) {
			lugares = q.encostos(false);
			java.util.Collections.shuffle(lugares, new java.util.Random(r.nextLong()));
		}
		for (int[] e : lugares) {
			if (por(q, novo, v, e[0], e[1], Mobilia.ENSACADEIRA, e[2], Industria3I.gastoOuInteiro(q), varianteDaEnsacadeira(r, cimento))) {
				if (r.nextDouble() < 0.5) {
					for (int k = 0; k < 4; k++) {
						if (por(q, novo, v, e[0] + Comodos.DX[k], e[1] + Comodos.DZ[k], Mobilia.MIUDOS_DOS_SILOS, r.nextInt(4), Mobilia.Estado.GASTO,
								r.nextBoolean() ? 0 : 1)) {
							break;
						}
					}
				}
				return true;
			}
		}
		return false;
	}

	/** Um miúdo solto numa célula livre (sem colisão: o jogador passa por cima). */
	static boolean miudo(Interiores.Arranjo q, boolean[] novo, Mobilia m, int variante) {
		for (int t = 0; t < 10; t++) {
			int i = q.c.celulas[q.r.nextInt(q.c.celulas.length)];
			if (Aeroporto4A.por(null, q, i % q.w, i / q.w, m, q.r.nextInt(4), Mobilia.Estado.GASTO, variante)) {
				novo[i] = true;
				return true;
			}
		}
		return false;
	}

	/**
	 * O CARRINHO DE MÃO no galpão (o corte da 3D, com o desenho dela): encostado de pé na parede 40% (a variante 4: as alças para cima), ou
	 * solto (vazio, com o entulho, com o saco, sem a roda).
	 */
	static boolean carrinhoDeMao(Interiores.Arranjo q, boolean[] novo, Volume v) {
		SplittableRandom r = q.r;
		if (r.nextDouble() < 0.4) {
			List<int[]> encostos = q.encostos(false);
			java.util.Collections.shuffle(encostos, new java.util.Random(r.nextLong()));
			for (int[] e : encostos) {
				if (por(q, novo, v, e[0], e[1], Mobilia.CARRINHO_DE_MAO, e[2], Mobilia.Estado.GASTO, 4)) {
					return true;
				}
			}
		}
		for (int t = 0; t < 10; t++) {
			int i = q.c.celulas[r.nextInt(q.c.celulas.length)];
			if (por(q, novo, v, i % q.w, i / q.w, Mobilia.CARRINHO_DE_MAO, r.nextInt(4), Mobilia.Estado.GASTO, new int[] {0, 1, 3, 6}[r.nextInt(4)])) {
				return true;
			}
		}
		return false;
	}

	/** OS MIÚDOS DE VERDADE (o corte da 1F: a latinha, a PET, o jornal), soltos, na variante pelos pesos da rua; só os do ambiente (o ONDE). */
	static void miudosDeVerdade(Interiores.Arranjo q, boolean[] novo, Ambiente a, int quantos) {
		for (int k = 0; k < quantos; k++) {
			double u = q.r.nextDouble();
			Mobilia m = u < 0.45 ? Mobilia.LATINHA : u < 0.75 ? Mobilia.GARRAFA_PET : Mobilia.JORNAL_NO_CHAO;
			if (!ONDE.get(m).contains(a)) {
				m = Mobilia.LATINHA;
			}
			if (!ONDE.get(m).contains(a)) {
				return;
			}
			miudo(q, novo, m, LixoNasRuas.varianteDoDado(m, q.r.nextDouble()));
		}
	}

	/** A variante do rack: inteiro 30%, gasto 25%, saqueado 35% (três jeitos, nunca o do vizinho), com dois elementos caídos 10%. */
	static int varianteDaBateria(SplittableRandom r, int anterior) {
		int k = Aeroporto4A.pesos(r, 30, 25, 35, 10);
		if (k == 2) {
			int v = 2 + r.nextInt(3);
			return v == anterior ? 2 + (v - 1) % 3 : v;
		}
		return k == 3 ? 5 : k;
	}

	/** O BANCO DE BATERIAS (IN 18): a fila de 'quantos' racks numa parede, virados para dentro, cada um com a variante. Devolve quantos pôs. */
	static int baterias(Interiores.Arranjo q, boolean[] novo, Volume v, int quantos) {
		SplittableRandom r = q.r;
		List<int[]> encostos = q.encostos(false);
		java.util.Collections.shuffle(encostos, new java.util.Random(r.nextLong()));
		for (int[] e : encostos) {
			int parede = 1 << ((e[2] + 2) & 3);
			int lado = (e[2] + 1) & 3;
			int postos = 0;
			int anterior = -1;
			for (int k = 0; k < quantos; k++) {
				int x = e[0] + k * Comodos.DX[lado];
				int z = e[1] + k * Comodos.DZ[lado];
				if (!q.c.contem(x, z) || (q.c.paredes[z * q.w + x] & parede) == 0) {
					break;
				}
				int va = varianteDaBateria(r, anterior);
				if (!por(q, novo, v, x, z, Mobilia.BANCO_DE_BATERIAS, e[2], Industria3I.gastoOuInteiro(q), va)) {
					break;
				}
				anterior = va;
				postos++;
			}
			if (postos > 0) {
				return postos;
			}
		}
		return 0;
	}

	// ============================================================================================ o pé dos silos (ao ar)

	/**
	 * OS MIÚDOS DOS SILOS no pé da bateria e da torre do elevador (a ficha IN 15; o gancho mínimo, pela obra, no quadro local): as células do y 1
	 * de FORA (alcançadas da beira da obra pelo ar), com o chão firme no y 0 e, ao lado, a casca alta (sólida no y 1 e no y 10: o silo, a torre).
	 * Em 55% dos lotes, de 1 a 3 focos, cada um de 1 ou 2 blocos vizinhos; os de cimento com os sacos e as canecas, os de grãos só com as canecas.
	 */
	static List<Interiores.Movel> peDosSilos(Obra.Pronta o, long semente, boolean cimento) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(semente ^ SAL ^ 0x5110_0001L));
		if (r.nextDouble() >= FOCOS_NOS_SILOS) {
			return List.of();
		}
		int lu = o.lu();
		int lv = o.lv();
		// o ar de fora no y 1: a busca a partir da beira da obra
		boolean[] fora = new boolean[lu * lv];
		ArrayDeque<Integer> fila = new ArrayDeque<>();
		for (int u = 0; u < lu; u++) {
			for (int w = 0; w < lv; w++) {
				if ((u == 0 || w == 0 || u == lu - 1 || w == lv - 1) && !o.em(u, 1, w).solido()) {
					fora[w * lu + u] = true;
					fila.add(w * lu + u);
				}
			}
		}
		while (!fila.isEmpty()) {
			int i = fila.poll();
			for (int k = 0; k < 4; k++) {
				int nu = i % lu + Comodos.DX[k];
				int nw = i / lu + Comodos.DZ[k];
				if (nu < 0 || nw < 0 || nu >= lu || nw >= lv || fora[nw * lu + nu] || o.em(nu, 1, nw).solido()) {
					continue;
				}
				fora[nw * lu + nu] = true;
				fila.add(nw * lu + nu);
			}
		}
		List<int[]> pe = new ArrayList<>();
		for (int w = 1; w < lv - 1; w++) {
			for (int u = 1; u < lu - 1; u++) {
				if (!fora[w * lu + u] || !o.em(u, 0, w).solido() || o.em(u, 2, w).solido()) {
					continue;
				}
				for (int k = 0; k < 4; k++) {
					int nu = u + Comodos.DX[k];
					int nw = w + Comodos.DZ[k];
					if (o.em(nu, 1, nw).solido() && o.em(nu, 10, nw).solido() && o.em(nu, 5, nw).solido()) {
						pe.add(new int[] {u, w, k});
						break;
					}
				}
			}
		}
		if (pe.isEmpty()) {
			return List.of();
		}
		List<Interiores.Movel> saida = new ArrayList<>();
		Set<Long> usadas = new HashSet<>();
		int[] deCimento = {0, 1, 2, 3, 4, 5, 6, 7};
		int[] deGraos = {3, 4, 7};
		for (int f = 1 + r.nextInt(3); f > 0; f--) {
			int[] p = pe.get(r.nextInt(pe.size()));
			for (int b = 0; b < 1 + (r.nextDouble() < 0.4 ? 1 : 0); b++) {
				int u = p[0] + (b == 0 ? 0 : Comodos.DX[(p[2] + 1) & 3]);
				int w = p[1] + (b == 0 ? 0 : Comodos.DZ[(p[2] + 1) & 3]);
				if (u < 1 || w < 1 || u >= lu - 1 || w >= lv - 1 || !fora[w * lu + u] || !o.em(u, 0, w).solido() || !usadas.add(Industria3I.chave(u, 1, w))) {
					continue;
				}
				int[] quais = cimento ? deCimento : deGraos;
				saida.add(new Interiores.Movel(u, 1, w, Mobilia.MIUDOS_DOS_SILOS, r.nextInt(4), Mobilia.Estado.GASTO, false, quais[r.nextInt(quais.length)]));
			}
		}
		return saida;
	}

	// ============================================================================================ os de parede (o corte da 1F)

	/**
	 * O EXTINTOR e o RELÓGIO DE PAREDE da 4A numa obra (o corte da 1F; no fim do Industria3I.daParede, no quadro local): o extintor perto de uma
	 * porta (a até 2 da entrada) em 45% dos galpões e dos cômodos da entrada; o relógio de parede em 35% do refeitório, do escritório e do
	 * vestiário; cada um com a parede de verdade atrás no bloco de cima, sem o que passa do bloco embaixo, fora das paredes da 3I ('usadas').
	 */
	static List<Industria3I.NaParede> naParede(DeQue de, long semente, double estado, Volume v, List<Comodo> comodos, Ambiente[] amb,
			List<Interiores.Movel> moveis, Set<Long> usadas) {
		List<Industria3I.NaParede> saida = new ArrayList<>();
		if (!RegraDa4A.ativa()) {
			return saida;
		}
		Contexto ctx = contexto(null, de, semente, comodos, amb);
		Map<Long, Mobilia> embaixo = new HashMap<>();
		for (Interiores.Movel m : moveis) {
			embaixo.put(Industria3I.chave(m.x(), m.y(), m.z()), m.mobilia());
		}
		SplittableRandom r = new SplittableRandom(Povoados.mistura(semente ^ SAL ^ 0x0E57_1A70L));
		for (int k = 0; k < comodos.size(); k++) {
			Comodo c = comodos.get(k);
			Ambiente a = ctx.ambientes()[k];
			boolean galpao = a == Ambiente.GALPAO || a == Ambiente.USINAGEM;
			boolean daEntrada = a == Ambiente.REFEITORIO || a == Ambiente.ESCRITORIO_DA_INDUSTRIA || a == Ambiente.VESTIARIO || a == Ambiente.LABORATORIO;
			if (!galpao && !daEntrada || c.tamanho() < 6) {
				continue;
			}
			List<int[]> perto = new ArrayList<>();
			List<int[]> todas = new ArrayList<>();
			for (int i : c.celulas) {
				int x = i % c.largura;
				int z = i / c.largura;
				Mobilia m = embaixo.get(Industria3I.chave(x, c.y, z));
				if (c.paredes[i] == 0 || m != null && m.passaDoBloco() || usadas.contains(Industria3I.chave(x, c.y, z))) {
					continue;
				}
				for (int lado = 0; lado < 4; lado++) {
					int rumo = (lado + 2) & 3;
					if ((c.paredes[i] & (1 << lado)) == 0 || !Industria3I.paredeAtras(v, c, x, z, rumo)) {
						continue;
					}
					todas.add(new int[] {x, z, rumo});
					if (pertoDaEntrada(c, x, z, 2)) {
						perto.add(new int[] {x, z, rumo});
					}
				}
			}
			if (r.nextDouble() < EXTINTOR && !(perto.isEmpty() && todas.isEmpty())) {
				List<int[]> de0 = perto.isEmpty() ? todas : perto;
				int[] p = de0.get(r.nextInt(de0.size()));
				if (usadas.add(Industria3I.chave(p[0], c.y, p[1]))) {
					saida.add(new Industria3I.NaParede(p[0], c.y, p[1], p[2], Mobilia.EXTINTOR, 0, estado < 0.45 || r.nextDouble() < 0.5
							? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO, 0, 0));
				}
			}
			if (daEntrada && a != Ambiente.LABORATORIO && r.nextDouble() < RELOGIO && !todas.isEmpty()) {
				int[] p = todas.get(r.nextInt(todas.size()));
				if (usadas.add(Industria3I.chave(p[0], c.y, p[1]))) {
					saida.add(new Industria3I.NaParede(p[0], c.y, p[1], p[2], Mobilia.RELOGIO_DE_PAREDE, 0, Mobilia.Estado.GASTO, 0, 0));
				}
			}
		}
		return saida;
	}

	private static boolean pertoDaEntrada(Comodo c, int x, int z, int d) {
		for (int dx = -d; dx <= d; dx++) {
			for (int dz = -d; dz <= d; dz++) {
				if (c.contem(x + dx, z + dz) && c.entrada[(z + dz) * c.largura + x + dx]) {
					return true;
				}
			}
		}
		return false;
	}
}
