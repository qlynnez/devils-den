package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Predio;

/**
 * O ESCRITÓRIO E O BANCO DA 4D (a decoração parte 3, a onda 4, a frente 4D, 13/11/2026; a lista §3.13; as fichas CO 24 a 28; ⚑ os números
 * são proposta do agente, para o dono julgar nas fotos), no pós-passe da 4D (Interiores4D.parteTres), com o sorteio do escritório da 4D no
 * cômodo e a regra do mundo no pôr (Interiores4D.por):
 * <ul>
 * <li>A PERSIANA (CO 24): troca 45% das cortinas rasgadas do escritório, da diretoria e da agência no lugar (a mesma janela, o mesmo rumo:
 * a cortina só nasce pelo Interiores.enfeites, ~30% dos escritórios e ~20% das agências; o medido vale). Os CAIXAS ficam de fora: não têm
 * janela nenhuma (medido em 13/11/2026: 106 de 106 cômodos dos caixas sem vidro na amostra do banco), e a persiana nova não teria onde
 * ficar presa. Baixada, a meia altura, torta (uma cordinha partida), caída (o trilho solto de uma ponta); a torta e a caída em 30% delas,
 * mais no prédio destruído;</li>
 * <li>AS CAIXAS DE ARQUIVO (CO 27): encostadas perto do arquivo de aço em 30% das salas do escritório, 15% das diretorias, 25% das agências
 * e dos caixas; a desabada com os papéis espalhados ao lado (60%);</li>
 * <li>O COFRE ARROMBADO (CO 28): um por prédio no máximo (doPredio), na diretoria (15%), na agência (20%, perto da mesa do gerente), na
 * vendinha (8%, no fundo) e no estoque (10%); o fechado (o guardado intacto, para o loot overhaul) em 1 de 10 cofres;</li>
 * <li>O FORRO CAÍDO (CO 25): as placas no chão do escritório, da diretoria, da agência, dos caixas e do corredor do shopping, em 35% dos
 * cômodos do prédio destruído (o estado do prédio abaixo de 0,5) e 10% do inteiro; a placa pendurada no teto (a base 1) em 40% deles, perto
 * das caídas;</li>
 * <li>O COMPUTADOR NO CHÃO (CO 26): ao lado de uma mesa em 28% das salas do escritório e da diretoria, 20% das agências e dos caixas e 30%
 * dos eletrônicos; 60% na sala saqueada.</li>
 * </ul>
 */
public final class Escritorio4D {
	/** Os ambientes do escritório e do banco (a persiana, as caixas de arquivo, o computador). */
	static final Set<Ambiente> DO_ESCRITORIO = EnumSet.of(Ambiente.ESCRITORIO, Ambiente.DIRETORIA, Ambiente.AGENCIA, Ambiente.CAIXAS);

	/** Os ambientes de cada item novo do escritório e do banco da 4D (a complementaridade). */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.ofEntries(
			Map.entry(Mobilia.PERSIANA, EnumSet.of(Ambiente.ESCRITORIO, Ambiente.DIRETORIA, Ambiente.AGENCIA)),
			Map.entry(Mobilia.CAIXAS_DE_ARQUIVO, EnumSet.copyOf(DO_ESCRITORIO)),
			Map.entry(Mobilia.COFRE_ARROMBADO, EnumSet.of(Ambiente.DIRETORIA, Ambiente.AGENCIA, Ambiente.VENDINHA, Ambiente.DEPOSITO)),
			Map.entry(Mobilia.FORRO_CAIDO, EnumSet.of(Ambiente.ESCRITORIO, Ambiente.DIRETORIA, Ambiente.AGENCIA, Ambiente.CAIXAS, Ambiente.SHOPPING)),
			Map.entry(Mobilia.FORRO_PENDURADO, EnumSet.of(Ambiente.ESCRITORIO, Ambiente.DIRETORIA, Ambiente.AGENCIA, Ambiente.CAIXAS,
					Ambiente.SHOPPING)),
			Map.entry(Mobilia.COMPUTADOR_NO_CHAO, EnumSet.of(Ambiente.ESCRITORIO, Ambiente.DIRETORIA, Ambiente.AGENCIA, Ambiente.CAIXAS,
					Ambiente.ELETRONICOS)));
	// (os papéis espalhados de hoje em volta da pilha desabada: um bloco de antes, fora da tabela; o Frente4DTest confere que só saem ao lado
	// das caixas desabadas)

	// ---------------------------------------------------------------------------------------- as chances (⚑ proposta do agente)
	static final double PERSIANA_NA_CORTINA = 0.45;
	static final double TORTA_OU_CAIDA = 0.30;
	static final double CAIXAS_NO_ESCRITORIO = 0.30;
	static final double CAIXAS_NA_DIRETORIA = 0.15;
	static final double CAIXAS_NO_BANCO = 0.25;
	static final double PAPEIS_NA_DESABADA = 0.60;
	static final double COFRE_NA_DIRETORIA = 0.15;
	static final double COFRE_NA_AGENCIA = 0.20;
	static final double COFRE_NA_VENDINHA = 0.08;
	static final double COFRE_NO_ESTOQUE = 0.10;
	static final double COFRE_FECHADO = 0.10;
	static final double FORRO_NO_DESTRUIDO = 0.35;
	static final double FORRO_NO_INTEIRO = 0.10;
	/** O estado do prédio abaixo do qual ele é o destruído (o forro). */
	static final double DESTRUIDO = 0.5;
	static final double FORRO_PENDURADO = 0.40;
	static final double COMPUTADOR_NO_ESCRITORIO = 0.28;
	static final double COMPUTADOR_NO_BANCO = 0.20;
	static final double COMPUTADOR_NOS_ELETRONICOS = 0.30;
	static final double COMPUTADOR_NA_SAQUEADA = 0.60;
	static final long CHAVE_DO_COFRE = 0x4DC0_F0E1L;

	private Escritorio4D() {
	}

	/** O pós-passe do escritório e do banco da 4D no cômodo (com o sorteio do escritório da 4D). */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Arranjo q, Interiores.Cena cena) {
		Ambiente am = s.ambiente;
		SplittableRandom r = q.r;
		int n = s.c.tamanho();
		boolean escritorio = DO_ESCRITORIO.contains(am);
		if (!escritorio && am != Ambiente.SHOPPING && am != Ambiente.ELETRONICOS) {
			return;
		}
		if (escritorio) {
			if (am != Ambiente.CAIXAS) {
				persianasNaCortina(s, q);
			}
			double caixas = am == Ambiente.ESCRITORIO ? CAIXAS_NO_ESCRITORIO : am == Ambiente.DIRETORIA ? CAIXAS_NA_DIRETORIA : CAIXAS_NO_BANCO;
			if (n >= 6 && r.nextDouble() < caixas) {
				caixasDeArquivo(s, q);
			}
		}
		double forro = q.estadoDoPredio < DESTRUIDO ? FORRO_NO_DESTRUIDO : FORRO_NO_INTEIRO;
		// ⛑ 13/11/2026 (a autoauditoria final, a complementaridade): no cômodo da cena do TETO CAÍDO da 1D, o forro caído contava o mesmo teto
		// caído duas vezes (a 1ª medida cheia achou 2 em 60 caminhadas): ali não; o dado segue tirado (o resto do sorteio do cômodo não anda)
		if ((escritorio || am == Ambiente.SHOPPING) && n >= 6 && r.nextDouble() < forro
				&& (cena != Interiores.Cena.TETO_CAIDO || !RegraDaAutoauditoria.ativa())) {
			forro(s, q);
		}
		double computador = s.saqueada ? COMPUTADOR_NA_SAQUEADA : am == Ambiente.ELETRONICOS ? COMPUTADOR_NOS_ELETRONICOS
				: am == Ambiente.ESCRITORIO || am == Ambiente.DIRETORIA ? COMPUTADOR_NO_ESCRITORIO : COMPUTADOR_NO_BANCO;
		if (am != Ambiente.SHOPPING && n >= 4 && r.nextDouble() < computador) {
			computadores(s, q, s.saqueada ? 1 + r.nextInt(2) : 1);
		}
	}

	// ============================================================================================ a persiana

	/** A variante da persiana: baixada (a bege ou a branca), a meia altura (a branca ou a cinza), torta (a cinza), caída (a bege). */
	private static int varianteDaPersiana(Interiores.Arranjo q) {
		SplittableRandom r = q.r;
		if (r.nextDouble() < TORTA_OU_CAIDA * (1.5 - 0.5 * q.estadoDoPredio)) {
			return r.nextBoolean() ? 2 : 3;
		}
		return r.nextDouble() < 0.55 ? (r.nextBoolean() ? 0 : 4) : (r.nextBoolean() ? 1 : 5);
	}

	/** A PERSIANA NO LUGAR DA CORTINA rasgada (45% delas): a mesma célula e o mesmo rumo (os dois sem colisão, os dois pedem o de cima). */
	private static void persianasNaCortina(Interiores.Sala s, Interiores.Arranjo q) {
		for (int i : Interiores4D.celulasDe(s, Mobilia.CORTINA_RASGADA)) {
			if (q.r.nextDouble() < PERSIANA_NA_CORTINA) {
				s.a.ocupa[i] = Mobilia.PERSIANA;
				s.a.variante[i] = varianteDaPersiana(q);
				s.a.estado[i] = Interiores4D.gastoOuInteiro(q);
			}
		}
	}

	// ============================================================================================ as caixas de arquivo

	/** AS CAIXAS DE ARQUIVO perto do arquivo de aço (senão numa parede): a azul, a amarela, a parda mofada, a mista, a desabada (os papéis). */
	private static void caixasDeArquivo(Interiores.Sala s, Interiores.Arranjo q) {
		int v = Interiores4D.pesos(q.r, 25, 22, 18, 15, 20);
		Mobilia.Estado e = Interiores4D.gastoOuInteiro(q);
		Mobilia m = Mobilia.CAIXAS_DE_ARQUIVO;
		List<Integer> arquivos = Interiores4D.celulasDe(s, Mobilia.ARQUIVO_DE_ACO, Mobilia.ARQUIVO_REVIRADO, Mobilia.GAVETEIRO);
		int[] posto = arquivos.isEmpty() ? null : Interiores4D.encostadoPerto(s, q, m, e, v, arquivos, 2, -1);
		if (posto == null) {
			posto = Interiores4D.encostado(s, q, m, e, v, -1);
		}
		if (posto != null && v == 3 && q.r.nextDouble() < PAPEIS_NA_DESABADA) {
			// os papéis e as pastas que saíram da caixa aberta: numa vizinha livre (a da frente primeiro)
			for (int k : new int[] {posto[2], (posto[2] + 1) & 3, (posto[2] + 3) & 3}) {
				int x = posto[0] + Comodos.DX[k];
				int z = posto[1] + Comodos.DZ[k];
				if (s.c.contem(x, z) && Interiores4D.por(s, q, x, z, Mobilia.PAPEIS_ESPALHADOS, q.r.nextInt(4), Mobilia.Estado.GASTO, 0)) {
					break;
				}
			}
		}
	}

	// ============================================================================================ o forro e o computador

	/** O FORRO CAÍDO: 1 ou 2 grupos de placas no chão; e a placa pendurada no teto (a base 1) perto deles, em 40%. */
	private static void forro(Interiores.Sala s, Interiores.Arranjo q) {
		SplittableRandom r = q.r;
		List<int[]> caidos = new ArrayList<>();
		for (int k = 1 + (s.c.tamanho() >= 20 && r.nextBoolean() ? 1 : 0); k > 0; k--) {
			int[] e = Interiores4D.solto(s, q, Mobilia.FORRO_CAIDO, Interiores4D.gastoOuInteiro(q), Interiores4D.pesos(r, 25, 20, 20, 15, 20));
			if (e != null) {
				caidos.add(e);
			}
		}
		if (caidos.isEmpty() || r.nextDouble() >= FORRO_PENDURADO) {
			return;
		}
		// a placa pendurada perto de uma caída (a até 2: a que caiu e a que ficou presa), no teto firme (o Sala.noTeto)
		int[] c = caidos.get(0);
		List<Integer> perto = new ArrayList<>();
		for (int i : s.c.celulas) {
			if (Math.max(Math.abs(i % s.w - c[0]), Math.abs(i / s.w - c[1])) <= 2) {
				perto.add(i);
			}
		}
		int v = Interiores4D.pesos(r, 40, 30, 30);
		for (int t = 0; t < 6 && !perto.isEmpty(); t++) {
			int i = perto.remove(r.nextInt(perto.size()));
			if (s.noTeto(i, Mobilia.FORRO_PENDURADO, r.nextInt(4), v, q)) {
				return;
			}
		}
	}

	/**
	 * O COMPUTADOR NO CHÃO ao lado de uma mesa (o de escritório, a baia, o balcão de vidro dos eletrônicos), senão solto: o gabinete de pé
	 * aberto, deitado com o monitor de bruços, a tela estourada, o teclado e o estabilizador, os dois arranjos.
	 */
	private static void computadores(Interiores.Sala s, Interiores.Arranjo q, int quantos) {
		List<Integer> mesas = Interiores4D.celulasDe(s, Mobilia.MESA_DE_ESCRITORIO, Mobilia.MESA_DE_BAIA, Mobilia.BALCAO_DE_VIDRO);
		for (int k = 0; k < quantos; k++) {
			int v = Interiores4D.pesos(q.r, 22, 20, 15, 15, 14, 14);
			Mobilia.Estado e = Interiores4D.gastoOuInteiro(q);
			boolean pos = false;
			for (int t = 0; t < 4 && !mesas.isEmpty() && !pos; t++) {
				int i = mesas.get(q.r.nextInt(mesas.size()));
				pos = Interiores4D.aoLado(s, q, i, Mobilia.COMPUTADOR_NO_CHAO, e, v, false) != null;
			}
			if (!pos) {
				Interiores4D.solto(s, q, Mobilia.COMPUTADOR_NO_CHAO, e, v);
			}
		}
	}

	// ============================================================================================ o cofre

	/**
	 * O COFRE ARROMBADO, um por prédio no máximo (o molde do Obra3D.doPredio, a betoneira): cada cômodo do lugar dele tira o dado dele (a
	 * chance da ficha), e o primeiro que passa recebe o cofre, encostado (na agência e na diretoria, perto da mesa; na vendinha, no fundo).
	 * A porta aberta e a arrancada avançam na célula da frente (o pôr confere e a reserva); sem lugar, o de porta fechada.
	 */
	static void doPredio(Predio p, List<Comodo> comodos, Interiores.Sala[] salas) {
		for (int k = 0; k < salas.length; k++) {
			Interiores.Sala s = salas[k];
			if (s == null || s.c.tamanho() < 4) {
				continue;
			}
			double chance = switch (s.ambiente) {
				case DIRETORIA -> COFRE_NA_DIRETORIA;
				case AGENCIA -> COFRE_NA_AGENCIA;
				case VENDINHA -> COFRE_NA_VENDINHA;
				case DEPOSITO -> COFRE_NO_ESTOQUE;
				default -> 0;
			};
			if (chance == 0 || Interiores4D.dado(p.semente(), CHAVE_DO_COFRE ^ Interiores.chaveDoComodo(s.c) * 0x9E3779B97F4A7C15L) >= chance) {
				continue;
			}
			Interiores.Arranjo q = new Interiores.Arranjo(s.a, Interiores4D.sorteio(p.semente(), s.c, Interiores4D.CHAVE_DO_PREDIO));
			if (cofre(s, q)) {
				return;
			}
		}
	}

	/** O cofre no cômodo: a variante (a porta aberta, a arrancada, virado, sem o dial, o fechado em 10%), o lugar pelo ambiente. */
	private static boolean cofre(Interiores.Sala s, Interiores.Arranjo q) {
		SplittableRandom r = q.r;
		int v = r.nextDouble() < COFRE_FECHADO ? 4 : Interiores4D.pesos(r, 38, 22, 20, 20);
		Mobilia.Estado e = v == 3 ? Mobilia.Estado.GASTO : Interiores4D.gastoOuInteiro(q);
		Mobilia m = Mobilia.COFRE_ARROMBADO;
		List<Integer> mesas = s.ambiente == Ambiente.AGENCIA || s.ambiente == Ambiente.DIRETORIA
				? Interiores4D.celulasDe(s, Mobilia.MESA_DE_ESCRITORIO) : List.of();
		for (int var : m.avancaNaFrente(v) ? new int[] {v, 2 + r.nextInt(2)} : new int[] {v}) {
			int[] posto = !mesas.isEmpty() ? Interiores4D.encostadoPerto(s, q, m, e, var, mesas, 3, -1)
					: s.ambiente == Ambiente.VENDINHA ? Interiores4D.encostadoPerto(s, q, m, e, var, List.of(), 0, 3) : null;
			if (posto == null) {
				posto = Interiores4D.encostado(s, q, m, e, var, -1);
			}
			if (posto != null) {
				return true;
			}
		}
		return false;
	}
}
