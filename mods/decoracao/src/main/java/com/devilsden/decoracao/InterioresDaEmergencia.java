package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.carros.NoQuartel;
import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuartelEDelegacia;
import com.devilsden.ruinas.cidade.QuartelEDelegacia.Retangulo;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * A EMERGÊNCIA DA FRENTE 2A (a decoração parte 3, a onda 2, 31/10/2026; a lista §3.1 e §3.2; as fichas EM 10, 12, 13, 17, 23, 25 e 40 e LA
 * 33): os cômodos da delegacia, do quartel e do presídio e as peças deles. Tudo é proposta do agente; a palavra final é a foto no jogo.
 * <ul>
 * <li>OS CÔMODOS (◆, comodos_do_quartel_e_da_delegacia e comodos_do_presidio): a regra (promocao, conta pura) dá a cada sala o que ela é, e
 * a sala promovida é REFEITA com a receita dela e o sorteio da 2A, como os setores da 2S (o Interiores.ambientes não muda: a digital das
 * receitas fica a de hoje). A DELEGACIA de 2 andares (as paredes de cima são a base 11 da 2R): a menor das salas de cima de uma porta só é o
 * INTERROGATORIO; as outras, a sala dos investigadores (a DELEGACIA, refeita: as mesas, os arquivos). A de 1 andar: a mesa da ilha da sala
 * grande vira a mesa chumbada (o pós-passe, doPredio). O QUARTEL: o cômodo do térreo das baias (a base 11) é a GARAGEM_DOS_BOMBEIROS; o maior
 * dos outros do térreo, o PLANTAO; o maior do andar de cima, o ALOJAMENTO_DOS_BOMBEIROS. O PRESÍDIO (a resposta 7 do dono: "vale o código";
 * o corredor, a administração e a revista não ficam vazios): pelos retângulos da base 11, o térreo da administração é a ADMINISTRACAO e o
 * andar de cima dela, a ENFERMARIA (em metade dos presídios; senão também a administração); a sala da revista, a REVISTA (a mesma do
 * terminal: InterioresDoAeroporto.revista2A, com o pórtico e o raio-x); o térreo grande do 2º pavilhão, a OFICINA_DO_PRESIDIO (a de
 * marcenaria, em 70%). A SALA_DE_PROVAS e o CARTORIO nascem na onda 4.</li>
 * <li>AS PEÇAS (no pós-passe, com o sorteio da 2A em cada cômodo: as de antes não andam): a mesa de interrogatório, a central de rádio (e o
 * rádio de base na mesa: o 7º desenho), o quadro da investigação, os riscos na parede da cela (e as marcas de altura na casa), o EPI de
 * prontidão e a roupa de produtos perigosos na garagem, a mancha da baia vazia (o contrato das baias da 2C, no mundo: manchasNasBaias).</li>
 * </ul>
 * Tudo só com a RegraDa2A ativa.
 */
public final class InterioresDaEmergencia {
	/** O sal da 2A (o sorteio próprio de cada cômodo e os dados de cada prédio; único no SaisTest). */
	static final long SAL = 0x2AE3_DEC0_0000_2A01L;
	/** As chaves dos sorteios da 2A num cômodo (a receita do cômodo promovido; o pós-passe). */
	static final long CHAVE_DA_RECEITA = 0x2A01L;
	static final long CHAVE_DO_POS_PASSE = 0x2A02L;

	/** Os ambientes novos da 2A (os que a regra promove). */
	public static final Set<Ambiente> NOVOS = EnumSet.of(Ambiente.GARAGEM_DOS_BOMBEIROS, Ambiente.PLANTAO, Ambiente.ALOJAMENTO_DOS_BOMBEIROS,
			Ambiente.INTERROGATORIO, Ambiente.ADMINISTRACAO, Ambiente.OFICINA_DO_PRESIDIO);

	/** Os ambientes de cada peça da emergência (a complementaridade: o Frente2ATest reprova a peça fora da lista dela). */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.ofEntries(
			Map.entry(Mobilia.MESA_DE_INTERROGATORIO, EnumSet.of(Ambiente.INTERROGATORIO, Ambiente.DELEGACIA)),
			Map.entry(Mobilia.CENTRAL_DE_RADIO, EnumSet.of(Ambiente.DELEGACIA, Ambiente.PLANTAO, Ambiente.ESCRITORIO_DA_INDUSTRIA)),
			Map.entry(Mobilia.QUADRO_DE_INVESTIGACAO, EnumSet.of(Ambiente.DELEGACIA, Ambiente.PLANTAO)),
			Map.entry(Mobilia.RISCOS_NA_PAREDE, EnumSet.of(Ambiente.CELA, Ambiente.QUARTO, Ambiente.QUARTO_DE_CRIANCA)),
			Map.entry(Mobilia.EPI_DE_PRONTIDAO, EnumSet.of(Ambiente.GARAGEM_DOS_BOMBEIROS)),
			Map.entry(Mobilia.ROUPA_DE_PROTECAO_QUIMICA, EnumSet.of(Ambiente.GARAGEM_DOS_BOMBEIROS)),
			Map.entry(Mobilia.MANCHA_NA_BAIA, EnumSet.of(Ambiente.GARAGEM_DOS_BOMBEIROS)),
			// a maca de rodas da 1D (a lista: "e a maca já aprovada", na garagem do quartel)
			Map.entry(Mobilia.MACA, EnumSet.of(Ambiente.GARAGEM_DOS_BOMBEIROS)));

	// ---------------------------------------------------------------------------------------- as chances (proposta do agente)
	/** A delegacia de 1 andar (sem o interrogatório em cima): a mesa da ilha vira a mesa chumbada (a ficha: em 60%). */
	static final double MESA_CHUMBADA_NA_ILHA = 0.6;
	static final double CENTRAL_NA_DELEGACIA = 0.7;
	static final double CENTRAL_NO_PLANTAO = 0.7;
	static final double RADIO_NA_MESA = 0.5;
	static final double QUADRO_NA_DELEGACIA = 0.4;
	static final double QUADRO_NOS_INVESTIGADORES = 0.6;
	static final double QUADRO_NO_PLANTAO = 0.4;
	/** Os 2 ou 3 quadros emendados, por quadro posto (a ficha: 3% das delegacias). */
	static final double EMENDADOS = 0.08;
	static final double RISCOS_NA_CELA = 0.35;
	/** As marcas de altura no quarto das crianças (o menor quarto da casa de 2 quartos ou mais). */
	static final double MARCAS_DE_ALTURA = 0.25;
	static final double CABIDEIRO = 0.6;
	static final double KITS = 0.4;
	static final double ROUPA = 0.3;
	static final double MACA_NA_GARAGEM = 0.38;
	static final double DESENCARCERADOR_NA_GARAGEM = 0.4;
	static final double ENFERMARIA_NO_PRESIDIO = 0.5;
	static final double OFICINA_NO_PRESIDIO = 0.7;

	private InterioresDaEmergencia() {
	}

	/** A mesa chumbada no interrogatório (o que define a sala: até 80%; a autoauditoria final, 13/11/2026) e a chave do dado dela. */
	static final double MESA_NO_INTERROGATORIO = 0.78;
	static final long CHAVE_DA_MESA = 0x2A03L;
	/**
	 * O EPI DE PRONTIDÃO na garagem dos bombeiros (o cabideiro e a fila de kits: o mesmo bloco, um item só, "ocasional" na lista; o teto de
	 * 60%) e a chave do dado dele (a autoauditoria final, a volta do integrador, 13/11/2026).
	 */
	static final double EPI_NA_GARAGEM = 0.78;
	static final long CHAVE_DO_EPI = 0x2A04L;

	/** Um dado do cômodo à parte do sorteio dele (o lugar do prédio e a chave do cômodo). */
	static double dadoDoComodo(Interiores.Arranjo a, long chave) {
		return Interiores.dado(Povoados.mistura(((long) a.mundoX << 32) ^ (a.mundoZ & 0xFFFFFFFFL)), SAL, chave ^ Interiores.chaveDoComodo(a.c));
	}

	/** O sorteio da 2A num cômodo (a chave diz qual: a receita, o pós-passe). */
	static SplittableRandom sorteio(long semente, Comodo c, long chave) {
		return new SplittableRandom(Povoados.mistura(semente ^ SAL ^ chave * 0x2545_F491_4F6C_DD1DL ^ Interiores.chaveDoComodo(c) * 0x9E3779B97F4A7C15L));
	}

	/** A célula i do Volume (no quadro do prédio) está dentro do retângulo do mundo? */
	private static boolean dentro(Predio p, int w, int i, Retangulo r) {
		return r != null && r.contem(p.x0() + i % w, p.z0() + i / w);
	}

	/** Quantas células do cômodo caem no retângulo. */
	private static int quantasDentro(Predio p, Comodo c, Retangulo r) {
		int n = 0;
		for (int i : c.celulas) {
			n += dentro(p, c.largura, i, r) ? 1 : 0;
		}
		return n;
	}

	// ================================================================================================= a regra dos cômodos

	/** A promoção de um prédio: o ambiente final de cada cômodo e quais são refeitos (a sala dos investigadores fica DELEGACIA, mas refeita). */
	public record Promocao(Ambiente[] ambientes, boolean[] refazer) {
	}

	/**
	 * A REGRA DOS CÔMODOS (conta pura, o mesmo em qualquer ordem dos chunks; o dev e o teste a leem): o ambiente de cada cômodo da delegacia, do
	 * quartel e do presídio, a partir dos de base (o Interiores.ambientes), e quais são refeitos; a REVISTA do terminal também é refeita (o
	 * raio-x e o pórtico). Fora deles, ou na regra de antes, os de base, nenhum refeito.
	 */
	public static Promocao promocao(Predio p, Volume v, List<Comodo> comodos, Ambiente[] base) {
		Ambiente[] a = base.clone();
		boolean[] refazer = new boolean[a.length];
		if (!RegraDa2A.ativa()) {
			return new Promocao(a, refazer);
		}
		int andarDeCima = 1 + Predio.ALTURA_DO_ANDAR;
		switch (p.tipo()) {
			case DELEGACIA -> {
				// as salas de cima de uma porta só (o hall da escada tem mais): a menor em que a mesa chumbada cabe no meio (9 células ou mais,
				// uma longe da parede) é o interrogatório, as outras, os investigadores
				List<Integer> salas = new ArrayList<>();
				for (int k = 0; k < comodos.size(); k++) {
					Comodo c = comodos.get(k);
					if (c.y == andarDeCima && c.portas <= 1 && c.tamanho() >= 6 && c.tamanho() <= 80 && base[k] != Ambiente.NENHUM) {
						salas.add(k);
					}
				}
				salas.sort(Comparator.comparingInt((Integer k) -> comodos.get(k).tamanho()).thenComparingInt(k -> k));
				int interrogatorio = -1;
				for (int k : salas) {
					if (comodos.get(k).tamanho() >= 9 && temMeio(comodos.get(k))) {
						interrogatorio = k;
						break;
					}
				}
				for (int k : salas) {
					a[k] = k == interrogatorio ? Ambiente.INTERROGATORIO : Ambiente.DELEGACIA;
					refazer[k] = true;
				}
			}
			case BOMBEIROS -> {
				List<Retangulo> baias = QuartelEDelegacia.baiasDoQuartel(p, v);
				int garagem = -1;
				int melhor = 0;
				for (int k = 0; k < comodos.size(); k++) {
					Comodo c = comodos.get(k);
					if (c.y != 1) {
						continue;
					}
					int n = 0;
					for (Retangulo b : baias) {
						n += quantasDentro(p, c, b);
					}
					if (n > melhor) {
						melhor = n;
						garagem = k;
					}
				}
				if (garagem < 0) {
					for (int k = 0; k < comodos.size(); k++) {
						Comodo c = comodos.get(k);
						if (c.y == 1 && c.tamanho() >= 30 && (garagem < 0 || c.tamanho() > comodos.get(garagem).tamanho())) {
							garagem = k;
						}
					}
				}
				int plantao = -1;
				int alojamento = -1;
				for (int k = 0; k < comodos.size(); k++) {
					Comodo c = comodos.get(k);
					if (k == garagem || base[k] == Ambiente.NENHUM) {
						continue;
					}
					if (c.y == 1 && c.tamanho() >= 6 && (plantao < 0 || c.tamanho() > comodos.get(plantao).tamanho())) {
						plantao = k;
					}
					if (c.y == andarDeCima && c.tamanho() >= 12 && (alojamento < 0 || c.tamanho() > comodos.get(alojamento).tamanho())) {
						alojamento = k;
					}
				}
				promover(a, refazer, garagem, Ambiente.GARAGEM_DOS_BOMBEIROS);
				promover(a, refazer, plantao, Ambiente.PLANTAO);
				promover(a, refazer, alojamento, Ambiente.ALOJAMENTO_DOS_BOMBEIROS);
			}
			case PRESIDIO -> {
				Retangulo adm = QuartelEDelegacia.administracaoDoPresidio(p, v);
				Retangulo rev = QuartelEDelegacia.revistaDoPresidio(p, v);
				List<Retangulo> pav = QuartelEDelegacia.pavilhoesDoPresidio(p, v);
				boolean enfermaria = Interiores.dado(p.semente(), SAL, 0x2AE0_0001L) < ENFERMARIA_NO_PRESIDIO;
				boolean oficina = pav.size() >= 2 && Interiores.dado(p.semente(), SAL, 0x2AE0_0002L) < OFICINA_NO_PRESIDIO;
				int daOficina = -1;
				for (int k = 0; k < comodos.size(); k++) {
					Comodo c = comodos.get(k);
					int n = c.tamanho();
					if (n < 6 || base[k] == Ambiente.NENHUM) {
						continue;
					}
					if (2 * quantasDentro(p, c, adm) >= n) {
						promover(a, refazer, k, c.y == 1 || !enfermaria ? Ambiente.ADMINISTRACAO : Ambiente.ENFERMARIA);
					} else if (c.y == 1 && 2 * quantasDentro(p, c, rev) >= n) {
						promover(a, refazer, k, Ambiente.REVISTA);
					} else if (oficina && c.y == 1 && n > 20 && 2 * quantasDentro(p, c, pav.get(1)) >= n
							&& (daOficina < 0 || n > comodos.get(daOficina).tamanho())) {
						daOficina = k;
					}
				}
				promover(a, refazer, daOficina, Ambiente.OFICINA_DO_PRESIDIO);
			}
			default -> {
				// o terminal: a revista refeita (o raio-x, o pórtico e as bandejas da 2A) e a espera com o portão (o balcão antes das fileiras)
				if (Ambiente.doTipo(p.tipo()) == Ambiente.SAGUAO) {
					for (int k = 0; k < a.length; k++) {
						refazer[k] = a[k] == Ambiente.REVISTA || a[k] == Ambiente.ESPERA && !InterioresDoAeroporto.portoesDo(p, comodos.get(k)).isEmpty();
					}
				}
			}
		}
		return new Promocao(a, refazer);
	}

	private static void promover(Ambiente[] a, boolean[] refazer, int k, Ambiente amb) {
		if (k >= 0) {
			a[k] = amb;
			refazer[k] = true;
		}
	}

	/**
	 * Promove os cômodos (o gancho no Interiores.parteDois, depois dos setores da 2S): a sala de cada cômodo promovido é refeita com a receita
	 * dele e o sorteio da 2A (as outras salas não andam). Na garagem, as células das baias (a base 11) ficam reservadas: o caminhão e a mancha.
	 */
	static void comodos(Predio p, Volume v, List<Comodo> comodos, Ambiente[] base, Interiores.Sala[] salas) {
		if (!RegraDa2A.ativa()) {
			return;
		}
		Promocao pr = promocao(p, v, comodos, base);
		List<Retangulo> baias = null;
		for (int k = 0; k < comodos.size(); k++) {
			if (!pr.refazer()[k] || salas[k] == null) {
				continue;
			}
			Comodo c = comodos.get(k);
			Ambiente amb = pr.ambientes()[k];
			Interiores.Arranjo a = new Interiores.Arranjo(c, p.estado(), false, sorteio(p.semente(), c, CHAVE_DA_RECEITA), p.frente(), amb);
			a.mundoX = p.x0();
			a.mundoZ = p.z0();
			int n = c.tamanho();
			switch (amb) {
				case GARAGEM_DOS_BOMBEIROS -> {
					if (baias == null) {
						baias = QuartelEDelegacia.baiasDoQuartel(p, v);
					}
					boolean[] baia = new boolean[c.reservada.length];
					for (int i : c.celulas) {
						for (Retangulo b : baias) {
							if (dentro(p, c.largura, i, b)) {
								baia[i] = true;
								c.reservada[i] = true;
							}
						}
					}
					garagem(a, n, baia);
				}
				case DELEGACIA -> investigadores(a, n);
				case REVISTA -> InterioresDoAeroporto.revista2A(a, n, p.tipo() == Predio.Tipo.PRESIDIO);
				case ESPERA -> InterioresDoAeroporto.espera2A(a, n, p);
				case ENFERMARIA -> Interiores.mobiliar(a, Ambiente.ENFERMARIA);
				default -> receita(a, amb, n);
			}
			salas[k] = new Interiores.Sala(a, p, salas[k].v, amb);
		}
	}

	// ================================================================================================= as receitas

	/** A receita do cômodo promovido (chamada pelo Interiores.mobiliar; a garagem sem as baias). */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
		switch (amb) {
			case GARAGEM_DOS_BOMBEIROS -> garagem(a, n, null);
			case PLANTAO -> plantao(a, n);
			case ALOJAMENTO_DOS_BOMBEIROS -> alojamento(a, n);
			case INTERROGATORIO -> interrogatorio(a, n);
			case ADMINISTRACAO -> administracao(a, n);
			case OFICINA_DO_PRESIDIO -> oficina(a, n);
			default -> {
			}
		}
	}

	/**
	 * A GARAGEM DOS BOMBEIROS: as baias livres (reservadas: o caminhão, a mancha e os calços); do lado da baia, nunca dentro, o EPI de prontidão
	 * (em EPI_NA_GARAGEM das garagens, pelo dado do cômodo: o CABIDEIRO de prontidão, 60%, e a fila de 2 a 4 KITS de saída rápida, 40%); o
	 * vestiário na parede (os armários vermelhos, os capacetes no gancho), a
	 * ROUPA de produtos perigosos (30%), as mangueiras enroladas, a maca (38%), a bancada, o banco, a papelada.
	 */
	static void garagem(Interiores.Arranjo a, int n, boolean[] baia) {
		if (n < 8) {
			a.corrida(Mobilia.ARMARIO_DE_BOMBEIRO, 2);
			return;
		}
		// a autoauditoria final (a volta do integrador, 13/11/2026): o cabideiro (60%) e a fila de kits (40%) põem o mesmo bloco, o EPI de
		// prontidão, por dois sorteios à parte: ele saía em até 1 - 0,4 x 0,6 = 76% das garagens com baia (14 de 15 na amostra cheia), acima do
		// teto de 60%. O dado do cômodo à parte decide se a garagem tem o bloco (EPI_NA_GARAGEM: 0,78 x 0,76 = 0,59); a que não tem pula os
		// dois sorteios (o resto da garagem anda), a que tem segue com os de hoje
		boolean epi = !RegraDaAutoauditoria.ativa() || dadoDoComodo(a, CHAVE_DO_EPI) < EPI_NA_GARAGEM;
		if (epi && a.r.nextDouble() < CABIDEIRO) {
			for (int k = a.r.nextDouble() < 0.35 ? 2 : 1; k > 0; k--) {
				cabideiro(a, baia);
			}
		}
		if (epi && baia != null && a.r.nextDouble() < KITS) {
			kits(a, baia, 2 + a.r.nextInt(3));
		}
		a.corrida(Mobilia.ARMARIO_DE_BOMBEIRO, 3 + a.r.nextInt(4));
		a.corrida(Mobilia.CAPACETES_NO_GANCHO, 1 + a.r.nextInt(3));
		if (a.r.nextDouble() < ROUPA) {
			roupa(a);
		}
		for (int k = 1 + n / 60; k > 0; k--) {
			a.corrida(Mobilia.MANGUEIRA_ENROLADA, 1 + a.r.nextInt(2));
		}
		a.canto(Mobilia.MANGUEIRA_ENROLADA);
		if (a.r.nextDouble() < MACA_NA_GARAGEM) {
			a.corrida(Mobilia.MACA, 1);
		}
		if (a.r.nextDouble() < 0.5) {
			a.corrida(Mobilia.BANCADA_DE_FERRAMENTAS, 1);
		}
		a.corrida(Mobilia.BANCO_DE_SHOPPING, 1 + a.r.nextInt(2));
		for (int k = n / 40; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
	}

	/** As células livres do cômodo coladas numa baia (fora dela): {x, z, o rumo para a baia}. */
	private static List<int[]> beiraDaBaia(Interiores.Arranjo a, boolean[] baia) {
		List<int[]> l = new ArrayList<>();
		for (int i : a.c.celulas) {
			int x = i % a.w;
			int z = i / a.w;
			if (baia[i] || !a.livre(x, z)) {
				continue;
			}
			for (int k = 0; k < 4; k++) {
				int nx = x + Comodos.DX[k];
				int nz = z + Comodos.DZ[k];
				if (a.c.contem(nx, nz) && baia[nz * a.w + nx]) {
					l.add(new int[] {x, z, k});
					break;
				}
			}
		}
		return l;
	}

	/**
	 * O CABIDEIRO DE PRONTIDÃO (o cheio 50%, o meio vazio 30%, o vazio com o capacete 20%): na beira da baia, de costas para a parede se há uma
	 * (virado para a baia), senão de frente para ela; sem baia, na parede (a corrida).
	 */
	private static void cabideiro(Interiores.Arranjo a, boolean[] baia) {
		double u = a.r.nextDouble();
		int variante = u < 0.5 ? 0 : u < 0.8 ? 1 : 2;
		if (baia != null) {
			List<int[]> beira = beiraDaBaia(a, baia);
			List<int[]> comParede = new ArrayList<>();
			for (int[] e : beira) {
				int p = a.c.paredes[e[1] * a.w + e[0]];
				for (int k = 0; k < 4; k++) {
					if ((p & (1 << k)) != 0) {
						comParede.add(new int[] {e[0], e[1], (k + 2) & 3});
						break;
					}
				}
			}
			for (List<int[]> l : List.of(comParede, beira)) {
				for (int t = 0; t < 8 && !l.isEmpty(); t++) {
					int[] e = l.get(a.r.nextInt(l.size()));
					if (a.por(e[0], e[1], Mobilia.EPI_DE_PRONTIDAO, e[2])) {
						a.variante[e[1] * a.w + e[0]] = variante;
						return;
					}
				}
			}
		}
		int[] e = a.corrida(Mobilia.EPI_DE_PRONTIDAO, 1);
		if (e != null) {
			a.variante[e[1] * a.w + e[0]] = variante;
		}
	}

	/**
	 * A FILA DE KITS de saída rápida (as botas com a calça arriada): de 2 a 4 em fila ao longo da baia, do lado de fora, o bico virado para ela;
	 * o kit inteiro (60%), com uma bota tombada (20%), com o casaco jogado em cima (20%); nunca tombados (o estado inteiro ou o gasto).
	 */
	private static void kits(Interiores.Arranjo a, boolean[] baia, int quantos) {
		List<int[]> beira = beiraDaBaia(a, baia);
		for (int t = 0; t < 6 && !beira.isEmpty(); t++) {
			int[] e = beira.get(a.r.nextInt(beira.size()));
			int lado = (e[2] + 1) & 3;
			int postos = 0;
			for (int s : new int[] {lado, (lado + 2) & 3}) {
				int x = e[0];
				int z = e[1];
				boolean primeiro = s == lado;
				while (postos < quantos) {
					if (!primeiro) {
						x += Comodos.DX[s];
						z += Comodos.DZ[s];
					}
					primeiro = false;
					int nx = x + Comodos.DX[e[2]];
					int nz = z + Comodos.DZ[e[2]];
					if (!a.c.contem(x, z) || !a.c.contem(nx, nz) || !baia[nz * a.w + nx] || !a.por(x, z, Mobilia.EPI_DE_PRONTIDAO, e[2])) {
						break;
					}
					int i = z * a.w + x;
					double u = a.r.nextDouble();
					a.variante[i] = u < 0.6 ? 3 : u < 0.8 ? 4 : 5;
					if (a.estado[i] == Mobilia.Estado.TOMBADO) {
						a.estado[i] = Mobilia.Estado.GASTO;
					}
					postos++;
					x += 0;
				}
			}
			if (postos > 0) {
				return;
			}
		}
	}

	/** A ROUPA DE PRODUTOS PERIGOSOS no cabide da parede (a amarela, a laranja, a rasgada, duas lado a lado, o cabide com o contador). */
	private static void roupa(Interiores.Arranjo a) {
		int[] e = a.corrida(Mobilia.ROUPA_DE_PROTECAO_QUIMICA, a.r.nextDouble() < 0.2 ? 2 : 1);
		if (e == null) {
			return;
		}
		for (int[] d : a.daCorrida) {
			double u = a.r.nextDouble();
			a.variante[d[1] * a.w + d[0]] = u < 0.4 ? 0 : u < 0.6 ? 1 : u < 0.7 ? 2 : u < 0.8 ? 3 : u < 0.9 ? 4 : 5;
		}
	}

	/** O PLANTÃO do quartel: a mesa com a giratória, a CENTRAL DE RÁDIO (70%), os arquivos, o armário, o bebedouro, a papelada. */
	static void plantao(Interiores.Arranjo a, int n) {
		if (n < 6) {
			a.corrida(Mobilia.ARQUIVO_DE_ACO, 1);
			return;
		}
		a.ilha(Mobilia.MESA_DE_ESCRITORIO, Mobilia.CADEIRA_GIRATORIA);
		if (a.r.nextDouble() < CENTRAL_NO_PLANTAO) {
			central(a, false);
		}
		a.corrida(Mobilia.ARQUIVO_DE_ACO, 1 + a.r.nextInt(2));
		if (a.r.nextDouble() < 0.5) {
			a.corrida(Mobilia.ARMARIO_DE_BOMBEIRO, 1);
		}
		if (a.r.nextDouble() < 0.4) {
			a.canto(Mobilia.BEBEDOURO_DE_GALAO);
		}
		for (int k = 1 + n / 15; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
	}

	/** A CENTRAL DE RÁDIO na parede (a cheia 45%, os nichos vazios 30%, o microfone pendurado 25%). Devolve se pôs. */
	static boolean central(Interiores.Arranjo a, boolean militar) {
		int[] e = a.corrida(Mobilia.CENTRAL_DE_RADIO, 1);
		if (e == null) {
			return false;
		}
		double u = a.r.nextDouble();
		a.variante[e[1] * a.w + e[0]] = militar ? (u < 0.6 ? 3 : 4) : u < 0.45 ? 0 : u < 0.75 ? 1 : 2;
		return true;
	}

	/** O ALOJAMENTO DOS BOMBEIROS: os beliches de ferro (as variantes do quartel no pós-passe), os armários, a mesa, o sofá e a TV de tubo. */
	static void alojamento(Interiores.Arranjo a, int n) {
		a.corrida(Mobilia.BELICHE, 2 + a.r.nextInt(3));
		if (n >= 30) {
			a.corrida(Mobilia.BELICHE, 2);
		}
		a.corrida(Mobilia.ARMARIO_DE_BOMBEIRO, 2 + a.r.nextInt(3));
		if (n >= 20) {
			a.mesaComCadeiras(Mobilia.MESA_DE_JANTAR, Mobilia.CADEIRA_DE_MADEIRA, 0.6);
		}
		if (n >= 16 && a.r.nextDouble() < 0.6) {
			a.corrida(Mobilia.SOFA, 1 + a.r.nextInt(2));
			a.canto(Mobilia.TV_DE_TUBO);
		}
		a.solto(Mobilia.LIXO_ESPALHADO);
		for (int k = n / 30; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
	}

	/**
	 * O INTERROGATÓRIO (a sala de cima da delegacia de 2 andares): a MESA CHUMBADA no meio (só a argola 30%, as algemas abertas na argola 30%,
	 * a pasta e o copinho 30%, os dois 10%), as duas cadeiras frente a frente (a de lá tombada em 25%), o arquivo (50%), a papelada.
	 */
	static void interrogatorio(Interiores.Arranjo a, int n) {
		if (n < 6) {
			a.canto(Mobilia.CADEIRA_DE_MADEIRA);
			return;
		}
		Mobilia cadeira = a.r.nextDouble() < 0.6 ? Mobilia.CADEIRA_DE_MADEIRA : Mobilia.CADEIRA_FIXA;
		// a autoauditoria final (13/11/2026): a mesa chumbada (o que define o interrogatório) em MESA_NO_INTERROGATORIO das salas, pelo dado do
		// cômodo à parte (estava em todas: 17 de 17 na amostra cheia; o teto de 80% do que define); a sala sem ela fica com as cadeiras soltas
		if (RegraDaAutoauditoria.ativa() && dadoDoComodo(a, CHAVE_DA_MESA) >= MESA_NO_INTERROGATORIO) {
			a.solto(cadeira);
			if (a.r.nextDouble() < 0.5) {
				a.solto(cadeira);
			}
		} else if (mesaNoMeio(a, Mobilia.MESA_DE_INTERROGATORIO, cadeira)) {
			for (int i : a.c.celulas) {
				if (a.ocupa[i] != Mobilia.MESA_DE_INTERROGATORIO) {
					continue;
				}
				a.variante[i] = varianteDaMesa(a.r);
				// a outra cadeira, do outro lado da mesa
				int f = a.rumo[i];
				int x = i % a.w - Comodos.DX[f];
				int z = i / a.w - Comodos.DZ[f];
				if (a.por(x, z, cadeira, f) && a.r.nextDouble() < 0.25) {
					a.estado[z * a.w + x] = Mobilia.Estado.TOMBADO;
				}
			}
		}
		if (a.r.nextDouble() < 0.5) {
			a.corrida(Mobilia.ARQUIVO_DE_ACO, 1);
		}
		for (int k = 1 + n / 12; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
	}

	/** Tem uma célula longe da parede (a mesa chumbada cabe no meio, com uma cadeira de cada lado). */
	static boolean temMeio(Comodo c) {
		for (int i : c.celulas) {
			if (c.paredes[i] == 0) {
				return true;
			}
		}
		return false;
	}

	/**
	 * A MESA NO MEIO, certa (a ilha do Arranjo tenta 10 células ao acaso e erra na sala de 3 por 3): cada célula longe da parede, a partir
	 * de uma sorteada, em cada rumo, a partir de um sorteado; a cadeira na frente, virada para a mesa.
	 */
	static boolean mesaNoMeio(Interiores.Arranjo a, Mobilia mesa, Mobilia cadeira) {
		List<Integer> meio = new ArrayList<>();
		for (int i : a.c.celulas) {
			if (a.c.paredes[i] == 0) {
				meio.add(i);
			}
		}
		if (meio.isEmpty()) {
			return false;
		}
		int k0 = a.r.nextInt(meio.size());
		int f0 = a.r.nextInt(4);
		for (int k = 0; k < meio.size(); k++) {
			int i = meio.get((k0 + k) % meio.size());
			int x = i % a.w;
			int z = i / a.w;
			for (int j = 0; j < 4; j++) {
				int f = (f0 + j) & 3;
				int cx = x + Comodos.DX[f];
				int cz = z + Comodos.DZ[f];
				if (a.livre(cx, cz) && a.por(x, z, mesa, f)) {
					a.por(cx, cz, cadeira, (f + 2) & 3);
					return true;
				}
			}
		}
		return false;
	}

	/** A variante da mesa chumbada: só a argola 30%, as algemas abertas 30%, a pasta e o copinho 30%, as algemas e a pasta 10%. */
	static int varianteDaMesa(SplittableRandom r) {
		double u = r.nextDouble();
		return u < 0.3 ? 0 : u < 0.6 ? 1 : u < 0.9 ? 2 : 3;
	}

	/** OS INVESTIGADORES (as outras salas de cima da delegacia): os arquivos, as mesas agrupadas com as giratórias, o armário de armas, a papelada. */
	static void investigadores(Interiores.Arranjo a, int n) {
		if (n < 8) {
			a.corrida(Mobilia.ARQUIVO_DE_ACO, 2);
			return;
		}
		a.corrida(Mobilia.ARQUIVO_DE_ACO, 1 + a.r.nextInt(3));
		for (int k = Math.max(1, n / 40); k > 0; k--) {
			if (!a.grupoDeMesas(Mobilia.MESA_DE_ESCRITORIO, Mobilia.CADEIRA_GIRATORIA)) {
				a.ilha(Mobilia.MESA_DE_ESCRITORIO, Mobilia.CADEIRA_GIRATORIA);
			}
		}
		if (a.r.nextDouble() < 0.3) {
			a.corrida(Mobilia.ARMARIO_DE_ARMAS, 1);
		}
		if (a.r.nextDouble() < 0.4) {
			a.canto(Mobilia.BEBEDOURO_DE_GALAO);
		}
		for (int k = 1 + n / 12; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
	}

	/**
	 * A ADMINISTRAÇÃO do presídio: o escritório (os arquivos, as mesas agrupadas) e a DIRETORIA (60%: a mesa com a cadeira de diretor e as
	 * fixas de visita), o bebedouro, o vaso seco, a papelada; a sala saqueada é a da parte 2 (o Interiores.DA_SALA_SAQUEADA).
	 */
	static void administracao(Interiores.Arranjo a, int n) {
		if (n < 8) {
			a.corrida(Mobilia.ARQUIVO_DE_ACO, 2);
			return;
		}
		a.corrida(Mobilia.ARQUIVO_DE_ACO, 2 + a.r.nextInt(3));
		if (a.r.nextDouble() < 0.6 && a.ilha(Mobilia.MESA_DE_ESCRITORIO, Mobilia.CADEIRA_DE_DIRETOR)) {
			for (int i : a.c.celulas) {
				if (a.ocupa[i] == Mobilia.MESA_DE_ESCRITORIO) {
					int f = a.rumo[i];
					a.por(i % a.w - Comodos.DX[f], i / a.w - Comodos.DZ[f], Mobilia.CADEIRA_FIXA, f);
					break;
				}
			}
		}
		for (int k = Math.max(1, n / 45); k > 0; k--) {
			a.grupoDeMesas(Mobilia.MESA_DE_ESCRITORIO, Mobilia.CADEIRA_GIRATORIA);
		}
		if (a.r.nextDouble() < 0.5) {
			a.canto(Mobilia.BEBEDOURO_DE_GALAO);
		}
		if (a.r.nextDouble() < 0.4) {
			a.canto(Mobilia.VASO_DE_PLANTA_SECA);
		}
		for (int k = 1 + n / 12; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
	}

	/** A OFICINA do presídio (a de marcenaria): as bancadas em corridas e em fileiras, os engradados, os tambores, as caixas, a cadeira de plástico. */
	static void oficina(Interiores.Arranjo a, int n) {
		for (int k = 1 + n / 50; k > 0; k--) {
			a.corrida(Mobilia.BANCADA_DE_FERRAMENTAS, 2 + a.r.nextInt(3));
		}
		if (n >= 40) {
			a.fileiras(Mobilia.BANCADA_DE_FERRAMENTAS, 3, Mobilia.CADEIRA_DE_PLASTICO, 2 + n / 40);
		}
		for (int k = 1 + a.r.nextInt(2); k > 0; k--) {
			if (!a.canto(Mobilia.ENGRADADOS)) {
				a.corrida(Mobilia.ENGRADADOS, 2);
			}
		}
		a.corrida(Mobilia.TAMBOR, 1 + a.r.nextInt(2));
		if (a.r.nextDouble() < 0.6) {
			a.corrida(Mobilia.CAIXA_DE_PAPELAO, 1 + a.r.nextInt(2));
		}
		a.solto(Mobilia.ENTULHO_SOLTO);
		for (int k = n / 40; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
	}

	// ================================================================================================= o pós-passe da 2A

	/**
	 * O pós-passe da emergência no cômodo (depois do da 2S, com o sorteio da 2A): a central de rádio, o rádio de base na mesa e o quadro da
	 * investigação na delegacia e no plantão; os riscos na parede da cela; as roupas de cama dos beliches do alojamento dos bombeiros.
	 */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Cena cena) {
		if (!RegraDa2A.ativa() || s.ambiente == Ambiente.NENHUM || s.c.tamanho() < 4) {
			return;
		}
		Interiores.Arranjo q = new Interiores.Arranjo(s.a, sorteio(p.semente(), s.c, CHAVE_DO_POS_PASSE));
		switch (s.ambiente) {
			case DELEGACIA -> {
				if (p.tipo() != Predio.Tipo.DELEGACIA) {
					return;
				}
				boolean deCima = s.c.y > 1;
				if (!deCima && q.r.nextDouble() < CENTRAL_NA_DELEGACIA && !central(q, false)) {
					// a parede cheia: a central no lugar de um arquivo (a troca no lugar)
					trocar(s, q, Mobilia.ARQUIVO_DE_ACO, Mobilia.CENTRAL_DE_RADIO, q.r.nextDouble() < 0.5 ? 0 : 1);
				}
				if (q.r.nextDouble() < RADIO_NA_MESA) {
					radioNaMesa(s, q);
				}
				if (q.r.nextDouble() < (deCima ? QUADRO_NOS_INVESTIGADORES : QUADRO_NA_DELEGACIA)) {
					quadros(s, q, false);
				}
			}
			case PLANTAO -> {
				if (q.r.nextDouble() < QUADRO_NO_PLANTAO) {
					quadros(s, q, true);
				}
				if (q.r.nextDouble() < 0.6) {
					radioNaMesa(s, q);
				}
			}
			case CELA -> {
				if (q.r.nextDouble() < RISCOS_NA_CELA) {
					riscos(s, q);
				}
			}
			case GARAGEM_DOS_BOMBEIROS -> {
				// o DESENCARCERADOR da 2C (a lista: "a garagem do quartel (a decoração empresta)"), encostado numa parede: o alargador, o
				// cortador ou o conjunto (as formas do Miudos2C)
				if (q.r.nextDouble() < DESENCARCERADOR_NA_GARAGEM) {
					List<int[]> encostos = q.encostos(false);
					for (int t = 0; t < 8 && !encostos.isEmpty(); t++) {
						int[] e = encostos.get(q.r.nextInt(encostos.size()));
						int forma = q.r.nextInt(3);
						if (s.emprestarNoChao(e[0], e[1], Interiores.Emprestimo.MIUDO_DOS_CARROS, e[2],
								com.devilsden.carros.Miudos2C.Coisa.DESENCARCERADOR.ordinal() * 16 + forma * 4)) {
							break;
						}
					}
				}
			}
			case ALOJAMENTO_DOS_BOMBEIROS -> {
				for (int i : s.onde(Mobilia.BELICHE)) {
					double u = q.r.nextDouble();
					s.a.variante[i] = u < 0.4 ? 1 : u < 0.6 ? 2 : u < 0.9 ? 3 : 4;
				}
			}
			default -> {
			}
		}
	}

	/** A troca no lugar: o primeiro 'de' do cômodo vira 'para' (o mesmo rumo e estado), com a variante dada. Devolve se trocou. */
	private static boolean trocar(Interiores.Sala s, Interiores.Arranjo q, Mobilia de, Mobilia para, int variante) {
		List<Integer> l = s.onde(de);
		if (l.isEmpty()) {
			return false;
		}
		int i = l.get(q.r.nextInt(l.size()));
		s.a.ocupa[i] = para;
		s.a.variante[i] = variante;
		if (s.a.estado[i] == Mobilia.Estado.ABERTO || s.a.estado[i] == Mobilia.Estado.QUEBRADO || s.a.estado[i] == Mobilia.Estado.TOMBADO && !para.tomba) {
			s.a.estado[i] = Mobilia.Estado.GASTO;
		}
		return true;
	}

	/** O RÁDIO DE BASE numa mesa de escritório (o 7º desenho, a variante 6): a mesa do monitor de hoje mais perto da porta. */
	private static void radioNaMesa(Interiores.Sala s, Interiores.Arranjo q) {
		List<Integer> mesas = new ArrayList<>();
		for (int i : s.onde(Mobilia.MESA_DE_ESCRITORIO)) {
			if (s.a.variante[i] == 0 && s.a.estado[i] != Mobilia.Estado.TOMBADO) {
				mesas.add(i);
			}
		}
		if (!mesas.isEmpty()) {
			s.a.variante[mesas.get(q.r.nextInt(mesas.size()))] = 6;
		}
	}

	/**
	 * O QUADRO DA INVESTIGAÇÃO na parede (o mapa só 20%, com os alfinetes 25%, as fotos e o barbante 35%, meio despencado 8%, rasgado 7%,
	 * despencado com as fotos caídas no chão 5%: só onde o chão embaixo está livre); no plantão, só o mapa (com ou sem os alfinetes); às vezes
	 * 2 ou 3 emendados na mesma parede.
	 */
	private static void quadros(Interiores.Sala s, Interiores.Arranjo q, boolean soOMapa) {
		List<int[]> paredes = new ArrayList<>();
		for (int i : s.c.celulas) {
			for (int k = 0; k < 4; k++) {
				if ((s.c.paredes[i] & (1 << k)) != 0) {
					paredes.add(new int[] {i, (k + 2) & 3});
				}
			}
		}
		for (int t = 0; t < 10 && !paredes.isEmpty(); t++) {
			int[] e = paredes.get(q.r.nextInt(paredes.size()));
			double u = q.r.nextDouble();
			int v = soOMapa ? (u < 0.6 ? 0 : 1) : u < 0.2 ? 0 : u < 0.45 ? 1 : u < 0.8 ? 2 : u < 0.88 ? 3 : u < 0.95 ? 4 : 5;
			if (!naParede(s, q, e[0], Mobilia.QUADRO_DE_INVESTIGACAO, e[1], v)) {
				continue;
			}
			if (v == 5) {
				// as fotos caídas no chão embaixo do despencado: os papéis espalhados da parte 2 (a camada passável)
				q.por(e[0] % s.w, e[0] / s.w, Mobilia.PAPEIS_ESPALHADOS, q.r.nextInt(4));
			}
			if (q.r.nextDouble() < EMENDADOS && !soOMapa) {
				// os emendados: ao longo da mesma parede, para os dois lados
				for (int lado : new int[] {(e[1] + 1) & 3, (e[1] + 3) & 3}) {
					int x = e[0] % s.w + Comodos.DX[lado];
					int z = e[0] / s.w + Comodos.DZ[lado];
					if (s.c.contem(x, z)) {
						naParede(s, q, z * s.w + x, Mobilia.QUADRO_DE_INVESTIGACAO, e[1], q.r.nextDouble() < 0.5 ? 1 : 2);
					}
				}
			}
			return;
		}
	}

	/**
	 * O de parede da 2A na célula i, no rumo dado (a parede atrás), com a variante: a regra do CIMA da parte 2 (a parede de verdade atrás, no
	 * bloco de cima do piso; o bloco de cima livre); a variante 5 do quadro (as fotos caídas no chão) só com o chão da célula livre.
	 */
	static boolean naParede(Interiores.Sala s, Interiores.Arranjo q, int i, Mobilia m, int rumo, int variante) {
		int x = i % s.w;
		int z = i / s.w;
		if (!s.c.contem(x, z) || s.c.reservada[i] || s.naParede[i] || (s.c.paredes[i] & (1 << ((rumo + 2) & 3))) == 0
				|| !s.livreEmCima(x, z, true) || !s.paredeEmCima(x, z, (rumo + 2) & 3)) {
			return false;
		}
		if (m == Mobilia.QUADRO_DE_INVESTIGACAO && variante == 5 && (s.a.ocupa[i] != null && !s.emprestada[i])) {
			return false;
		}
		s.naParede[i] = true;
		s.deParede.add(new Interiores.Movel(s.p.x0() + x, s.p.piso() + s.c.y, s.p.z0() + z, m, rumo & 3, q.sortear(m), false, variante));
		return true;
	}

	/**
	 * OS RISCOS na parede da cela (poucos 30%, a parede cheia 20%, o sol e a casinha 15%, a contagem riscada 15%, a carvão 10%, apagados pela
	 * metade 10%): na cela pequena, numa parede qualquer; na sala das celas de grade (o corredor do presídio, a sala grande), na parede de trás
	 * de um beliche (dentro da cela de grade).
	 */
	private static void riscos(Interiores.Sala s, Interiores.Arranjo q) {
		double u = q.r.nextDouble();
		int v = u < 0.3 ? 0 : u < 0.5 ? 1 : u < 0.65 ? 2 : u < 0.8 ? 3 : u < 0.9 ? 4 : 5;
		List<Integer> beliches = s.onde(Mobilia.BELICHE);
		if (s.c.tamanho() > 20) {
			for (int t = 0; t < 4 && !beliches.isEmpty(); t++) {
				int i = beliches.get(q.r.nextInt(beliches.size()));
				if (naParede(s, q, i, Mobilia.RISCOS_NA_PAREDE, s.a.rumo[i], v)) {
					return;
				}
			}
			return;
		}
		List<int[]> paredes = new ArrayList<>();
		for (int i : s.c.celulas) {
			for (int k = 0; k < 4; k++) {
				if ((s.c.paredes[i] & (1 << k)) != 0) {
					paredes.add(new int[] {i, (k + 2) & 3});
				}
			}
		}
		for (int t = 0; t < 10 && !paredes.isEmpty(); t++) {
			int[] e = paredes.get(q.r.nextInt(paredes.size()));
			if (naParede(s, q, e[0], Mobilia.RISCOS_NA_PAREDE, e[1], v)) {
				return;
			}
		}
	}

	/**
	 * O do prédio inteiro, depois do pós-passe de cada cômodo: na DELEGACIA sem o interrogatório (a de 1 andar), a MESA CHUMBADA no lugar da
	 * mesa da ilha da sala grande (a mesa de escritório com a cadeira de madeira, em 60%; a cadeira de lá tombada em 25%); na CASA de 2 quartos
	 * ou mais, as MARCAS DE ALTURA na parede do menor quarto (o das crianças, 25%).
	 */
	static void doPredio(Predio p, List<Comodo> comodos, Interiores.Sala[] salas) {
		if (!RegraDa2A.ativa()) {
			return;
		}
		if (p.tipo() == Predio.Tipo.DELEGACIA) {
			for (Interiores.Sala s : salas) {
				if (s != null && s.ambiente == Ambiente.INTERROGATORIO) {
					return;
				}
			}
			if (Interiores.dado(p.semente(), SAL, 0x2A0C_0001L) >= MESA_CHUMBADA_NA_ILHA) {
				return;
			}
			for (int k = 0; k < salas.length; k++) {
				Interiores.Sala s = salas[k];
				if (s == null || s.ambiente != Ambiente.DELEGACIA || s.c.y != 1) {
					continue;
				}
				SplittableRandom r = sorteio(p.semente(), s.c, 0x2A0C_0002L);
				for (int i : s.onde(Mobilia.MESA_DE_ESCRITORIO)) {
					int cadeira = -1;
					for (int d = 0; d < 4; d++) {
						int x = i % s.w + Comodos.DX[d];
						int z = i / s.w + Comodos.DZ[d];
						if (s.c.contem(x, z) && s.de(z * s.w + x, Mobilia.CADEIRA_DE_MADEIRA)) {
							cadeira = z * s.w + x;
						}
					}
					if (cadeira < 0) {
						continue;
					}
					s.a.ocupa[i] = Mobilia.MESA_DE_INTERROGATORIO;
					s.a.variante[i] = varianteDaMesa(r);
					if (s.a.estado[i] != Mobilia.Estado.INTEIRO) {
						s.a.estado[i] = Mobilia.Estado.GASTO;
					}
					if (r.nextDouble() < 0.25) {
						s.a.estado[cadeira] = Mobilia.Estado.TOMBADO;
					}
					return;
				}
			}
			return;
		}
		if (p.tipo() == Predio.Tipo.CASA || p.tipo() == Predio.Tipo.SOBRADO) {
			int menor = -1;
			int quartos = 0;
			for (int k = 0; k < salas.length; k++) {
				Interiores.Sala s = salas[k];
				// a 3D (05/11/2026): o quarto de criança (o menor quarto, promovido) segue contando como quarto: as marcas não andam
				if (s != null && (s.ambiente == Ambiente.QUARTO || s.ambiente == Ambiente.QUARTO_DE_CRIANCA) && s.c.tamanho() >= 6) {
					quartos++;
					if (menor < 0 || s.c.tamanho() < salas[menor].c.tamanho()) {
						menor = k;
					}
				}
			}
			if (quartos < 2 || Interiores.dado(p.semente(), SAL, 0x2A0C_0003L) >= MARCAS_DE_ALTURA) {
				return;
			}
			Interiores.Sala s = salas[menor];
			Interiores.Arranjo q = new Interiores.Arranjo(s.a, sorteio(p.semente(), s.c, 0x2A0C_0004L));
			List<int[]> paredes = new ArrayList<>();
			for (int i : s.c.celulas) {
				for (int k = 0; k < 4; k++) {
					if ((s.c.paredes[i] & (1 << k)) != 0) {
						paredes.add(new int[] {i, (k + 2) & 3});
					}
				}
			}
			for (int t = 0; t < 12 && !paredes.isEmpty(); t++) {
				int[] e = paredes.get(q.r.nextInt(paredes.size()));
				if (naParede(s, q, e[0], Mobilia.RISCOS_NA_PAREDE, e[1], 6)) {
					return;
				}
			}
		}
	}

	// ================================================================================================= a mancha da baia (no mundo)

	/**
	 * A MANCHA DE ÓLEO E OS CALÇOS da baia vazia (o contrato das baias da 2C: NoQuartel.baias, o estado VAZIA_COM_MANCHA): no meio da baia, a
	 * mancha com os dois calços amarelos (60%), só a mancha (25%) ou um calço caído (15%), pela semente do quartel. A conta do mundo (o
	 * Mobiliar a põe, e o dev a procura); vazia fora da 2A.
	 */
	public static List<Interiores.Movel> manchasNasBaias(Rodovias rodovias, Planta planta, Predio p) {
		List<Interiores.Movel> l = new ArrayList<>();
		if (!RegraDa2A.ativa() || p.tipo() != Predio.Tipo.BOMBEIROS) {
			return l;
		}
		int k = 0;
		for (NoQuartel.Baia b : NoQuartel.baias(rodovias, planta, p)) {
			k++;
			if (b.estado() != NoQuartel.EstadoDaBaia.VAZIA_COM_MANCHA) {
				continue;
			}
			Retangulo r = b.retangulo();
			int x = (r.x0() + r.x1()) / 2;
			int z = (r.z0() + r.z1()) / 2;
			double u = Interiores.dado(p.semente(), SAL, 0x2AB0_0000L + k);
			int variante = u < 0.6 ? 0 : u < 0.85 ? 1 : 2;
			int rumo = r.eixo() == 0 ? 1 : 0;
			l.add(new Interiores.Movel(x, r.y(), z, Mobilia.MANCHA_NA_BAIA, rumo, Mobilia.Estado.GASTO, false, variante));
		}
		return l;
	}
}
