package com.devilsden.decoracao;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.ruinas.cidade.Predio;

/**
 * OS CORTES DAS FRENTES DE ANTES DENTRO DOS PRÉDIOS (a frente 4D, 13/11/2026; o pedido do dono de 01/11/2026: "deixe tudo para a onda 4"; ⚑ os
 * números são proposta do agente), no FIM do pós-passe da 4D (Interiores4D.parteTres), com o sorteio dos cortes no cômodo:
 * <ul>
 * <li>O CORTE 1, OS MIÚDOS DE VERDADE DENTRO DOS CÔMODOS DA CIDADE (§3.8, da 1F e da 3I; o molde é o Base4A, MIUDOS_DE_VERDADE = 0,25): a
 * latinha no bar, na lanchonete e na cozinha; a PET na lanchonete, na sala e na escola; o jornal no chão na sala; o casco de garrafa no bar
 * e na cozinha; o copo descartável na lanchonete e no escritório (perto do bebedouro de galão); a embalagem de comida na lanchonete, na
 * quitinete e na escola; os objetos perdidos e o guarda-chuva na sala e no quarto. A variante de cada um pelo peso da rua
 * (LixoNasRuas.varianteDoDado). O gancho reservado da 1F (o LixoNasRuas.nosComodos, chamado no Sala.completar, antes dos pós-passes das
 * frentes de antes) fica vazio: o que ele pusesse tomaria as células delas;</li>
 * <li>O CORTE 2, A LATA DE CONSERVA (a latinha das variantes 6 a 9 da 4D: aberta, deitada, amassada, enferrujada; a arte da lata dos
 * produtos no chão da 1D): na cozinha (20%: a ficha RU 1, 15 a 25%), no bar e na lanchonete (10%);</li>
 * <li>O CORTE 3, A PORTA-PALLET DESABADA NO ESTOQUE DO MERCADO (da 3I, que só a pôs nos galpões): cada prateleira porta-pallet do estoque
 * (a receita Interiores.deposito) com a frente livre troca no lugar para o andar caído (as variantes 1 a 5, a do Industria3I), em 16% (o
 * ANDAR_CAIDO da 3I), nunca duas vizinhas; a célula da frente fica reservada (o estrado e as caixas caídas estão desenhados nela);</li>
 * <li>O CORTE 4, O TORNO NA MECÂNICA GRANDE (da 1F; a ficha IN 2: 15% delas): a MECANICA de 40 células ou mais (o N proposto: onde a receita
 * põe a 3ª bancada, o 2 + n / 40), um torno longe da parede com as duas células da frente livres (o corredor do operador, reservado).</li>
 * </ul>
 */
public final class Cortes4D {
	/** Os ambientes de cada miúdo e do torno nos cômodos da cidade (a união da parte 3 os junta aos da base e da indústria). */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.ofEntries(
			Map.entry(Mobilia.LATINHA, EnumSet.of(Ambiente.BAR, Ambiente.LANCHONETE, Ambiente.COZINHA)),
			Map.entry(Mobilia.GARRAFA_PET, EnumSet.of(Ambiente.LANCHONETE, Ambiente.SALA, Ambiente.ESCOLA)),
			Map.entry(Mobilia.JORNAL_NO_CHAO, EnumSet.of(Ambiente.SALA)),
			Map.entry(Mobilia.CASCO_DE_GARRAFA, EnumSet.of(Ambiente.BAR, Ambiente.COZINHA)),
			Map.entry(Mobilia.COPO_DESCARTAVEL, EnumSet.of(Ambiente.LANCHONETE, Ambiente.ESCRITORIO)),
			Map.entry(Mobilia.EMBALAGEM_DE_COMIDA, EnumSet.of(Ambiente.LANCHONETE, Ambiente.QUITINETE, Ambiente.ESCOLA)),
			Map.entry(Mobilia.OBJETO_PERDIDO, EnumSet.of(Ambiente.SALA, Ambiente.QUARTO)),
			Map.entry(Mobilia.GUARDA_CHUVA, EnumSet.of(Ambiente.SALA, Ambiente.QUARTO)),
			Map.entry(Mobilia.TORNO_MECANICO, EnumSet.of(Ambiente.MECANICA)));

	// ---------------------------------------------------------------------------------------- as chances (⚑ proposta do agente)
	/** Os miúdos de verdade por cômodo (o molde da 4A: a base e a indústria). */
	static final double MIUDOS_DE_VERDADE = 0.25;
	static final double CONSERVA_NA_COZINHA = 0.20;
	static final double CONSERVA_NO_BAR = 0.10;
	/** O andar caído da porta-pallet do estoque (o da 3I nos galpões). */
	static final double ANDAR_CAIDO = Industria3I.ANDAR_CAIDO;
	/** O torno na mecânica grande (a ficha IN 2) e o N dela. */
	static final double TORNO = 0.15;
	static final int MECANICA_GRANDE = 40;

	private Cortes4D() {
	}

	/** Os cortes no cômodo (com o sorteio dos cortes da 4D). */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Arranjo q, Interiores.Cena cena) {
		SplittableRandom r = q.r;
		Ambiente am = s.ambiente;
		int n = s.c.tamanho();
		if (n >= 4 && r.nextDouble() < MIUDOS_DE_VERDADE) {
			miudos(s, q);
		}
		double conserva = am == Ambiente.COZINHA ? CONSERVA_NA_COZINHA : am == Ambiente.BAR || am == Ambiente.LANCHONETE ? CONSERVA_NO_BAR : 0;
		if (conserva > 0 && r.nextDouble() < conserva) {
			Interiores4D.solto(s, q, Mobilia.LATINHA, Mobilia.Estado.GASTO, 6 + Interiores4D.pesos(r, 30, 30, 22, 18));
		}
		if (am == Ambiente.DEPOSITO) {
			portaPalletDesabada(s, q);
		}
		if (am == Ambiente.MECANICA && n >= MECANICA_GRANDE && r.nextDouble() < TORNO) {
			torno(s, q);
		}
	}

	/** Os miúdos do cômodo (os do ONDE que valem no ambiente dele), de 1 a 2; o copo descartável perto do bebedouro de galão. */
	private static void miudos(Interiores.Sala s, Interiores.Arranjo q) {
		SplittableRandom r = q.r;
		List<Mobilia> daqui = new java.util.ArrayList<>();
		for (Map.Entry<Mobilia, Set<Ambiente>> e : ONDE.entrySet()) {
			if (e.getKey() != Mobilia.TORNO_MECANICO && e.getValue().contains(s.ambiente)) {
				daqui.add(e.getKey());
			}
		}
		if (daqui.isEmpty()) {
			return;
		}
		daqui.sort(null);
		for (int k = 1 + r.nextInt(2); k > 0; k--) {
			Mobilia m = daqui.get(r.nextInt(daqui.size()));
			int v = LixoNasRuas.varianteDoDado(m, r.nextDouble());
			if (m == Mobilia.COPO_DESCARTAVEL) {
				List<Integer> bebedouros = Interiores4D.celulasDe(s, Mobilia.BEBEDOURO_DE_GALAO);
				if (Interiores4D.soltoPerto(s, q, m, Mobilia.Estado.GASTO, v, bebedouros, 1) != null) {
					continue;
				}
			}
			Interiores4D.solto(s, q, m, Mobilia.Estado.GASTO, v);
		}
	}

	/** A PORTA-PALLET DESABADA (o andar caído da 3I, a troca no lugar): a frente livre, nunca duas vizinhas, a frente reservada. */
	private static void portaPalletDesabada(Interiores.Sala s, Interiores.Arranjo q) {
		for (int i : Interiores4D.celulasDe(s, Mobilia.PRATELEIRA_PORTA_PALLET)) {
			if (s.a.variante[i] != 0) {
				continue;
			}
			double u = q.r.nextDouble();
			double qual = q.r.nextDouble();
			if (u >= ANDAR_CAIDO) {
				continue;
			}
			int x = i % s.w;
			int z = i / s.w;
			boolean vizinha = false;
			for (int k = 0; k < 4; k++) {
				int nx = x + Comodos.DX[k];
				int nz = z + Comodos.DZ[k];
				vizinha |= s.c.contem(nx, nz) && s.a.ocupa[nz * s.w + nx] == Mobilia.PRATELEIRA_PORTA_PALLET && s.a.variante[nz * s.w + nx] != 0;
			}
			int fx = x + Comodos.DX[s.a.rumo[i]];
			int fz = z + Comodos.DZ[s.a.rumo[i]];
			// a frente: no cômodo, livre, no ar do Volume (o estrado e as caixas caídas desenhados nela)
			if (vizinha || !q.livre(fx, fz) || s.emprestada[fz * s.w + fx] || s.v.em(fx, s.c.y, fz).solida()) {
				continue;
			}
			s.a.variante[i] = Industria3I.varianteDoAndarCaido(qual);
			s.c.reservada[fz * s.w + fx] = true;
		}
	}

	/** O TORNO na mecânica grande: longe da parede, as duas células da frente livres e reservadas (o corredor do operador). */
	private static void torno(Interiores.Sala s, Interiores.Arranjo q) {
		SplittableRandom r = q.r;
		for (int t = 0; t < 12; t++) {
			int i = s.c.celulas[r.nextInt(s.c.celulas.length)];
			int x = i % s.w;
			int z = i / s.w;
			int frente = r.nextInt(4);
			int f1x = x + Comodos.DX[frente];
			int f1z = z + Comodos.DZ[frente];
			int f2x = x + 2 * Comodos.DX[frente];
			int f2z = z + 2 * Comodos.DZ[frente];
			if (s.c.paredes[i] != 0 || !q.livre(f1x, f1z) || !q.livre(f2x, f2z)) {
				continue;
			}
			int v = InterioresDaIndustria.varianteDoTorno(r.nextDouble(), q.estadoDoPredio);
			if (Interiores4D.por(s, q, x, z, Mobilia.TORNO_MECANICO, frente, Interiores4D.gastoOuInteiro(q), v)) {
				s.c.reservada[f1z * s.w + f1x] = true;
				s.c.reservada[f2z * s.w + f2x] = true;
				return;
			}
		}
	}
}
