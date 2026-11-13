package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.decoracao.InterioresDaIndustria.DeQue;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.povoado.Povoados;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A INDÚSTRIA POR DENTRO DA 3I (a decoração parte 3, a onda 3, a frente 3I, 05/11/2026; a lista §3.6; as fichas IN 3, 4, 7, 21, 22, 24 e 26;
 * ⚑ tudo é proposta do agente, para o dono julgar nas fotos). Um PÓS-PASSE com o sorteio próprio (o SAL daqui), depois das receitas da
 * indústria (o InterioresDaIndustria.local, que não mudam): ele só TROCA no lugar (a variante da prateleira porta-pallet com o andar caído e o
 * dominó; no turno interrompido, o estado e a variante do que já estava) e ACRESCENTA (a prensa, o posto de solda, a esteira de roletes, os
 * EPIs, o relógio de ponto e a placa de segurança emprestada da 3O). A chave é a RegraDa3I: na regra de antes e no mundo sem a parte 3,
 * nada daqui, e as digitais de antes saem exatas.
 * <ul>
 * <li>a USINAGEM (a metalúrgica): a PRENSA EXCÊNTRICA em PRENSA delas (de 1 a 3, encostada na parede, as 2 células da frente livres: o
 * corredor do operador), o POSTO DE SOLDA em POSTO (a corrida de 4 na parede: a cortina, a máquina, a bancada de hoje e a cortina, as duas
 * cortinas de través fechando os lados; o carrinho de oxicorte na frente da máquina em CARRINHO dos postos), a ESTEIRA DE ROLETES em ESTEIRA
 * (a linha de 4 a 12 trechos, a ponta com o batente, a carga parada), os EPIs em EPIS;</li>
 * <li>o GALPÃO dos lotes: a esteira (a química com as bombonas, o envase; os silos com os sacos, o ensacamento; o armazém com as caixas, da
 * doca para dentro), os EPIs nos galpões de planta (não no armazém);</li>
 * <li>a PRATELEIRA PORTA-PALLET com o ANDAR CAÍDO em ANDAR_CAIDO das que têm a frente livre (nunca duas vizinhas; a variante desenha o
 * estrado e as caixas no chão da célula da frente, que fica reservada) e o DOMINÓ em DOMINO dos galpões de 120 ou mais com a fileira (de 3 a
 * 6 inclinadas no mesmo rumo, a última de pé; o tapete de caixas no corredor). ⚑ Sem a empilhadeira: a 3C não publicou o contrato dela
 * dentro do galpão, e ninguém lê a decoração;</li>
 * <li>a ENTRADA do distrito: o RELÓGIO DE PONTO na parede (um por distrito em RELOGIO), perto da porta do refeitório ou do corredor, com o
 * porta-cartões; os cartões e o relógio arrancado no chão debaixo dele (a variante do chão);</li>
 * <li>a PLACA DE SEGURANÇA (o "+3I" da 3O: o bloco das Ruínas, emprestado dentro) nas paredes dos galpões, perto das portas (o EPI, a
 * seta) e do quadro elétrico (o raio);</li>
 * <li>o TURNO INTERROMPIDO (a cena IN 26, a única sem saque; ~1 em 8 distritos, um só galpão de planta, inteiro ou gasto): a esteira com a
 * carga em todos os trechos, a peça presa nos tornos, a chapa debaixo do martelo da prensa, a cortina de pé e a máquina com os cabos, os
 * EPIs ao lado das bancadas, nada tombado nem caído.</li>
 * </ul>
 * Os móveis voltam no quadro LOCAL da obra (como o InterioresDaIndustria.local); os de parede, numa lista à parte (daParede), porque o
 * Mobiliar.industria só põe os do chão. No mundo, o retoque (construir) põe as variantes e os de parede e faz o turno.
 */
public final class Industria3I {
	/** O sal da 3I na indústria (o sorteio próprio do pós-passe, à parte do das receitas). */
	static final long SAL = 0x31DE_C0D3_0000_3101L;
	static final double PRENSA = 0.35;
	static final double POSTO = 0.40;
	static final double CARRINHO = 0.30;
	static final double ESTEIRA = 0.50;
	static final double EPIS = 0.35;
	static final double ANDAR_CAIDO = 0.16;
	static final double DOMINO = 0.04;
	static final double RELOGIO = 0.60;
	/**
	 * A chance do turno interrompido por distrito (a ficha IN 26: ~1 em 8 distritos): só o distrito com um galpão de planta de pé (a
	 * metalúrgica, a química, os silos, no estado 0,45 ou mais) o tem, ~3 em 4 deles (medido, 05/11/2026); o sorteio a 0,18 dá ~1 em 8.
	 */
	static final double TURNO = 0.18;
	static final double PLACA_NA_PORTA = 0.5;
	static final double PLACA_NO_QUADRO = 0.3;

	private Industria3I() {
	}

	/** Um de parede da 3I na indústria, no quadro LOCAL da obra: o y do ar de cima do piso (o bloco do CIMA é o de cima dele, y + 1). */
	public record NaParede(int x, int y, int z, int rumo, Mobilia mobilia, int variante, Mobilia.Estado estado, int pictograma, int estadoDaPlaca) {
		/** É a placa de segurança da 3O (o bloco das Ruínas)? */
		public boolean placa() {
			return this.mobilia == null;
		}
	}

	static long chave(int x, int y, int z) {
		return ((long) x << 40) ^ ((long) y << 20) ^ (z & 0xFFFFF);
	}

	// ================================================================================================ o pós-passe (a conta pura)

	/**
	 * O PÓS-PASSE da 3I numa obra (o que o InterioresDaIndustria.local devolve com a 3I): os móveis de antes, na mesma ordem (só as trocas no
	 * lugar mudam o estado e a variante), e depois os novos, cômodo a cômodo. 'turno' é o turno interrompido (o distrito escolhe o lote).
	 */
	static List<Interiores.Movel> posPasse(DeQue de, long semente, double estado, Volume v, List<Comodo> comodos, Ambiente[] amb,
			List<Interiores.Movel> antes, boolean turno) {
		return posPasse(de, semente, estado, v, comodos, amb, antes, turno, null);
	}

	/**
	 * O mesmo, com os ganchos da 4A (06/11/2026; 'ctx' é o contexto dela, ou null): os novos dela em cada cômodo depois dos da 3I e antes do
	 * turno (Industria4A.noGalpao e noComodo, com o sorteio dela: o desta não anda), e os do pé dos silos antes dos do turno (o retoque no
	 * mundo lê a conta sem o turno e a com ele alinhadas).
	 */
	static List<Interiores.Movel> posPasse(DeQue de, long semente, double estado, Volume v, List<Comodo> comodos, Ambiente[] amb,
			List<Interiores.Movel> antes, boolean turno, Industria4A.Contexto ctx) {
		List<Interiores.Movel> saida = new ArrayList<>(antes);
		Map<Long, Integer> porCelula = new HashMap<>();
		for (int i = 0; i < antes.size(); i++) {
			Interiores.Movel m = antes.get(i);
			porCelula.put(chave(m.x(), m.y(), m.z()), i);
		}
		SplittableRandom r = new SplittableRandom(Povoados.mistura(semente ^ SAL));
		boolean turnoAqui = turno && estado >= 0.45;
		// os EPIs do turno vão no fim (a conta sem o turno é o começo da conta com ele: só o estado e a variante trocam no lugar)
		List<Interiores.Movel> doTurno = new ArrayList<>();
		for (int k = 0; k < comodos.size(); k++) {
			Comodo c = comodos.get(k);
			Ambiente a = amb[k];
			if (a == Ambiente.REFEITORIO || a == Ambiente.ESCRITORIO_DA_INDUSTRIA) {
				if (de == DeQue.ENTRADA && c.y == 1) {
					relogioNoChao(c, k, comodos, amb, semente, v, porCelula, saida);
				}
				if (ctx != null) {
					saida.addAll(Industria4A.noComodo(de, semente, v, c, k, ctx.ambientes()[k], saida));
				}
				continue;
			}
			if (a != Ambiente.USINAGEM && a != Ambiente.GALPAO) {
				continue;
			}
			Interiores.Arranjo arr = new Interiores.Arranjo(c, estado, false, r, Predio.Frente.NORTE, Ambiente.GALPAO);
			arr.semDuplo = true;
			int[] indice = new int[c.reservada.length];
			java.util.Arrays.fill(indice, -1);
			for (int i : c.celulas) {
				Integer idx = porCelula.get(chave(i % c.largura, c.y, i / c.largura));
				if (idx == null) {
					continue;
				}
				Interiores.Movel m = antes.get(idx);
				indice[i] = idx;
				arr.ocupa[i] = m.mobilia();
				arr.rumo[i] = m.rumo();
				arr.estado[i] = m.estado();
				arr.variante[i] = m.variante();
				if (!m.mobilia().passavel()) {
					arr.postos++;
				}
			}
			boolean[] novo = new boolean[c.reservada.length];
			int n = c.tamanho();
			if (n >= 12) {
				if (a == Ambiente.USINAGEM) {
					if (r.nextDouble() < PRENSA) {
						for (int q = 1 + (n >= 300 ? r.nextInt(3) : 0); q > 0; q--) {
							prensa(arr, novo);
						}
					}
					if (r.nextDouble() < POSTO) {
						postoDeSolda(arr, novo);
					}
				}
				if (r.nextDouble() < ESTEIRA && de != DeQue.SUBESTACAO) {
					esteira(arr, novo, de);
				}
				if (de != DeQue.ARMAZEM && r.nextDouble() < EPIS) {
					for (int q = 1 + r.nextInt(2); q > 0; q--) {
						epi(arr, novo, -1);
					}
				}
				andarCaido(arr, novo);
				if (n >= 120 && r.nextDouble() < DOMINO) {
					domino(arr, novo);
				}
			}
			// a 4A: os dela no galpão, depois dos daqui e antes do turno, com o sorteio dela
			if (ctx != null) {
				Industria4A.noGalpao(arr, novo, de, ctx, v, semente, k);
			}
			boolean[] novoDoTurno = new boolean[c.reservada.length];
			if (turnoAqui && de != DeQue.ARMAZEM) {
				turno(arr, novoDoTurno, de, new SplittableRandom(Povoados.mistura(semente ^ SAL ^ 0x7E2A1L ^ (long) k << 20)));
			}
			// as trocas no lugar (os de antes) e os novos, na ordem das células
			for (int i : c.celulas) {
				if (arr.ocupa[i] == null) {
					continue;
				}
				Interiores.Movel m = new Interiores.Movel(i % c.largura, c.y, i / c.largura, arr.ocupa[i], arr.rumo[i], arr.estado[i], false,
						arr.variante[i]);
				if (novoDoTurno[i]) {
					doTurno.add(m);
				} else if (novo[i]) {
					saida.add(m);
				} else if (indice[i] >= 0 && !m.equals(antes.get(indice[i]))) {
					saida.set(indice[i], m);
				}
			}
		}
		// a 4A: o pé dos silos (ao ar, fora dos cômodos), antes dos do turno
		if (ctx != null) {
			Set<Long> ocupadas = new java.util.HashSet<>();
			for (Interiores.Movel m : saida) {
				ocupadas.add(chave(m.x(), m.y(), m.z()));
			}
			for (Interiores.Movel m : ctx.aoAr()) {
				if (ocupadas.add(chave(m.x(), m.y(), m.z()))) {
					saida.add(m);
				}
			}
		}
		saida.addAll(doTurno);
		return saida;
	}

	/** Põe sem a conta da densidade (o pós-passe acrescenta ao galpão cheio): a célula livre, o caminho aberto. */
	static boolean por(Interiores.Arranjo a, boolean[] novo, int x, int z, Mobilia m, int rumo, Mobilia.Estado e, int variante) {
		if (!a.livre(x, z)) {
			return false;
		}
		int i = z * a.w + x;
		a.ocupa[i] = m;
		a.rumo[i] = rumo & 3;
		if (!m.passavel()) {
			if (!a.caminho()) {
				a.ocupa[i] = null;
				return false;
			}
			a.postos++;
		}
		a.estado[i] = e;
		a.variante[i] = variante;
		novo[i] = true;
		return true;
	}

	/** Tira o que este pós-passe pôs (a peça que não entrou inteira). */
	static void tirar(Interiores.Arranjo a, boolean[] novo, List<Integer> postas) {
		for (int i : postas) {
			if (a.ocupa[i] != null && !a.ocupa[i].passavel()) {
				a.postos--;
			}
			a.ocupa[i] = null;
			novo[i] = false;
		}
	}

	/** O estado do que não tomba: o gasto pelo estado do lote, senão o de sempre. */
	static Mobilia.Estado gastoOuInteiro(Interiores.Arranjo a) {
		return a.r.nextDouble() < 0.3 + 0.5 * (1 - a.estadoDoPredio) ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO;
	}

	/** A célula (x, z) está no cômodo, livre e não reservada? */
	private static boolean vaga(Interiores.Arranjo a, int x, int z) {
		return a.livre(x, z);
	}

	private static void reservar(Interiores.Arranjo a, int x, int z) {
		if (a.c.contem(x, z)) {
			a.c.reservada[z * a.w + x] = true;
		}
	}

	/** A variante da prensa (a lista §3.6: o corpo em C 70%, as duas colunas 30%; as 3 cores; a correia, sem a correia, sem o volante). */
	static int varianteDaPrensa(double u) {
		return u < 0.20 ? 0 : u < 0.32 ? 1 : u < 0.42 ? 2 : u < 0.50 ? 3 : u < 0.60 ? 4 : u < 0.70 ? 7 : u < 0.85 ? 5 : 6;
	}

	/** A PRENSA encostada na parede, virada para dentro, com as 2 células da frente livres (o corredor do operador). */
	static boolean prensa(Interiores.Arranjo a, boolean[] novo) {
		List<int[]> lista = a.encostos(false);
		for (int t = 0; t < 10 && !lista.isEmpty(); t++) {
			int[] e = lista.get(a.r.nextInt(lista.size()));
			int fx = e[0] + Comodos.DX[e[2]];
			int fz = e[1] + Comodos.DZ[e[2]];
			if (!vaga(a, fx, fz) || !vaga(a, fx + Comodos.DX[e[2]], fz + Comodos.DZ[e[2]])) {
				continue;
			}
			if (por(a, novo, e[0], e[1], Mobilia.PRENSA_EXCENTRICA, e[2], gastoOuInteiro(a), varianteDaPrensa(a.r.nextDouble()))) {
				reservar(a, fx, fz);
				reservar(a, fx + Comodos.DX[e[2]], fz + Comodos.DZ[e[2]]);
				return true;
			}
		}
		return false;
	}

	/** A cor da cortina do posto: o vermelho-escuro 60%, o âmbar 25%, o verde-escuro 15%; a rasgada (as tiras faltando) em 30% (não no verde). */
	static int varianteDaCortina(double cor, double rasgada) {
		int v = cor < 0.60 ? 0 : cor < 0.85 ? 1 : 2;
		return rasgada < 0.30 && v < 2 ? 3 + v : v;
	}

	/** A máquina de solda: azul ou laranja com os cabos (35 e 35%), azul sem os cabos (20%: o cobre levado), laranja aberta (10%). */
	static int varianteDaMaquina(double u) {
		return u < 0.35 ? 6 : u < 0.70 ? 7 : u < 0.90 ? 8 : 9;
	}

	/**
	 * O POSTO DE SOLDA: a corrida de 4 numa parede (a cortina de través, a máquina virada para dentro, a bancada de ferramentas de hoje, a
	 * cortina de través: as duas cortinas fecham os lados do posto); uma das cortinas caída em 10%; o carrinho de oxicorte na frente da
	 * máquina em CARRINHO. Entra inteiro (as 2 cortinas e a máquina) ou não entra.
	 */
	static boolean postoDeSolda(Interiores.Arranjo a, boolean[] novo) {
		List<int[]> lista = a.encostos(false);
		for (int t = 0; t < 10 && !lista.isEmpty(); t++) {
			int[] e = lista.get(a.r.nextInt(lista.size()));
			int lado = (e[2] + 1) & 3;
			int parede = 1 << ((e[2] + 2) & 3);
			boolean cabe = true;
			for (int q = 0; q < 4 && cabe; q++) {
				int x = e[0] + q * Comodos.DX[lado];
				int z = e[1] + q * Comodos.DZ[lado];
				cabe = vaga(a, x, z) && (a.c.paredes[z * a.w + x] & parede) != 0;
			}
			if (!cabe) {
				continue;
			}
			int cortina = varianteDaCortina(a.r.nextDouble(), a.r.nextDouble());
			boolean caida = a.r.nextDouble() < 0.10;
			Mobilia[] qual = {Mobilia.POSTO_DE_SOLDA, Mobilia.POSTO_DE_SOLDA, Mobilia.BANCADA_DE_FERRAMENTAS, Mobilia.POSTO_DE_SOLDA};
			int[] variante = {caida ? 5 : cortina, varianteDaMaquina(a.r.nextDouble()), 0, cortina};
			int[] rumo = {lado, e[2], e[2], lado};
			List<Integer> postas = new ArrayList<>();
			boolean inteiro = true;
			for (int q = 0; q < 4; q++) {
				int x = e[0] + q * Comodos.DX[lado];
				int z = e[1] + q * Comodos.DZ[lado];
				Mobilia.Estado est = qual[q] == Mobilia.BANCADA_DE_FERRAMENTAS ? gastoOuInteiro(a) : gastoOuInteiro(a);
				if (por(a, novo, x, z, qual[q], rumo[q], est, variante[q])) {
					postas.add(z * a.w + x);
				} else if (q != 2) {
					inteiro = false;
					break;
				}
			}
			if (!inteiro) {
				tirar(a, novo, postas);
				continue;
			}
			if (a.r.nextDouble() < CARRINHO) {
				int mx = e[0] + Comodos.DX[lado] + Comodos.DX[e[2]];
				int mz = e[1] + Comodos.DZ[lado] + Comodos.DZ[e[2]];
				double u = a.r.nextDouble();
				por(a, novo, mx, mz, Mobilia.POSTO_DE_SOLDA, (e[2] + 2) & 3, gastoOuInteiro(a), u < 0.60 ? 10 : u < 0.85 ? 11 : 12);
			}
			return true;
		}
		return false;
	}

	/** A carga da esteira pelo galpão: a usinagem (a caixa, o saco), o envase da química (a bombona), o ensacamento dos silos (o saco). */
	static int cargaDaEsteira(DeQue de, double u, boolean sempre) {
		return switch (de) {
			case QUIMICA -> u < (sempre ? 1.0 : 0.45) ? 3 : 0;
			case SILOS -> u < (sempre ? 1.0 : 0.5) ? 2 : 0;
			case ARMAZEM -> u < 0.5 ? 1 : 0;
			default -> sempre ? (u < 0.6 ? 1 : 2) : u < 0.30 ? 1 : u < 0.50 ? 2 : 0;
		};
	}

	/**
	 * A ESTEIRA DE ROLETES: a linha reta de 4 a 12 trechos (ao longo de x ou de z), cada um virado no eixo da linha (o perfil corre o bloco:
	 * as vizinhas emendam); a ponta com o batente numa das pontas (60%); a carga pelo galpão; os gastos (15%: os roletes faltando); a caída
	 * numa ponta (10% das linhas); a caixa caída do lado (10%); o trecho solto largado de lado perto (15%). Entra com 3 trechos ou mais.
	 */
	static boolean esteira(Interiores.Arranjo a, boolean[] novo, DeQue de) {
		int[] celulas = a.c.celulas;
		for (int t = 0; t < 12; t++) {
			int i = celulas[a.r.nextInt(celulas.length)];
			int x0 = i % a.w;
			int z0 = i / a.w;
			int eixo = a.r.nextInt(2);
			int dx = eixo == 0 ? 1 : 0;
			int dz = eixo == 0 ? 0 : 1;
			int quer = 4 + a.r.nextInt(9);
			List<int[]> linha = new ArrayList<>();
			for (int q = 0; q < quer; q++) {
				int x = x0 + q * dx;
				int z = z0 + q * dz;
				// a linha fica longe da parede (o corredor de 1 dos dois lados) e das reservadas
				if (!vaga(a, x, z) || a.c.paredes[z * a.w + x] != 0) {
					break;
				}
				linha.add(new int[] {x, z});
			}
			if (linha.size() < 3) {
				continue;
			}
			boolean ponta = a.r.nextDouble() < 0.6;
			boolean caida = a.r.nextDouble() < 0.10;
			List<Integer> postas = new ArrayList<>();
			for (int q = 0; q < linha.size(); q++) {
				int[] c = linha.get(q);
				int rumo = eixo == 0 ? 0 : 1;
				int v = cargaDaEsteira(de, a.r.nextDouble(), false);
				double u = a.r.nextDouble();
				if (q == linha.size() - 1 && ponta) {
					v = 5;
				} else if (q == 0 && caida) {
					v = 7;
					rumo = eixo == 0 ? 2 : 3;
				} else if (u < 0.15) {
					v = 6;
				} else if (u < 0.25) {
					v = 8;
				}
				if (!por(a, novo, c[0], c[1], Mobilia.ESTEIRA_DE_ROLETES, rumo, gastoOuInteiro(a), v)) {
					break;
				}
				postas.add(c[1] * a.w + c[0]);
			}
			if (postas.size() < 3) {
				tirar(a, novo, postas);
				continue;
			}
			// a CURVA de 90 graus no fim (40% das linhas sem a ponta): o último trecho vira a curva, e a linha segue de través de 2 a 4
			if (!ponta && a.r.nextDouble() < 0.4) {
				int[] ult = linha.get(postas.size() - 1);
				int perp = eixo == 0 ? (a.r.nextBoolean() ? 0 : 2) : (a.r.nextBoolean() ? 1 : 3);
				int iu = ult[1] * a.w + ult[0];
				a.variante[iu] = 4;
				a.rumo[iu] = rumoDaCurva(eixo == 0 ? 3 : 0, perp);
				for (int q = 1, mais = 2 + a.r.nextInt(3); q <= mais; q++) {
					int x = ult[0] + q * Comodos.DX[perp];
					int z = ult[1] + q * Comodos.DZ[perp];
					if (!vaga(a, x, z) || a.c.paredes[z * a.w + x] != 0
							|| !por(a, novo, x, z, Mobilia.ESTEIRA_DE_ROLETES, (perp & 1) == 0 ? 1 : 0, gastoOuInteiro(a), cargaDaEsteira(de, a.r.nextDouble(), false))) {
						break;
					}
				}
			}
			if (a.r.nextDouble() < 0.15) {
				int[] c = linha.get(a.r.nextInt(postas.size()));
				int lado = eixo == 0 ? (a.r.nextBoolean() ? 0 : 2) : (a.r.nextBoolean() ? 1 : 3);
				por(a, novo, c[0] + 2 * Comodos.DX[lado], c[1] + 2 * Comodos.DZ[lado], Mobilia.ESTEIRA_DE_ROLETES, a.r.nextInt(4), Mobilia.Estado.GASTO, 9);
			}
			return true;
		}
		return false;
	}

	/**
	 * O rumo da CURVA da esteira que liga os rumos 'de' e 'para' (o desenho, de frente para o norte, liga o oeste e o sul: a do rumo r liga
	 * (r + 3) e (r + 2)).
	 */
	static int rumoDaCurva(int de, int para) {
		for (int r = 0; r < 4; r++) {
			int a = (r + 3) & 3;
			int b = (r + 2) & 3;
			if (a == de && b == para || a == para && b == de) {
				return r;
			}
		}
		return 0;
	}

	/** A variante dos EPIs: as botinas 12%, o capacete emborcado nas 5 cores 35%, as luvas 10%, o abafador 13%, as combinações 25%, o gasto 5%. */
	static int varianteDoEpi(double u) {
		return u < 0.12 ? 0 : u < 0.47 ? 1 + (int) ((u - 0.12) / 0.07) : u < 0.57 ? 6 : u < 0.64 ? 7 : u < 0.70 ? 8 : u < 0.78 ? 9 : u < 0.87 ? 10
				: u < 0.95 ? 11 : 12;
	}

	/**
	 * Os EPIs LARGADOS numa célula livre ao lado de uma bancada, de uma máquina, do armário ou da porta-pallet (a variante dada, ou sorteada
	 * com -1); as que encostam neles, na ordem sorteada.
	 */
	static boolean epi(Interiores.Arranjo a, boolean[] novo, int variante) {
		List<int[]> perto = new ArrayList<>();
		for (int i : a.c.celulas) {
			Mobilia m = a.ocupa[i];
			if (m != Mobilia.BANCADA_DE_FERRAMENTAS && m != Mobilia.TORNO_MECANICO && m != Mobilia.PRENSA_EXCENTRICA && m != Mobilia.POSTO_DE_SOLDA
					&& m != Mobilia.ARMARIO_DE_ACO && m != Mobilia.PRATELEIRA_PORTA_PALLET && m != Mobilia.TAMBOR) {
				continue;
			}
			for (int k = 0; k < 4; k++) {
				int x = i % a.w + Comodos.DX[k];
				int z = i / a.w + Comodos.DZ[k];
				if (vaga(a, x, z)) {
					perto.add(new int[] {x, z});
				}
			}
		}
		for (int t = 0; t < 8 && !perto.isEmpty(); t++) {
			int[] c = perto.get(a.r.nextInt(perto.size()));
			if (por(a, novo, c[0], c[1], Mobilia.EPIS_LARGADOS, a.r.nextInt(4), a.r.nextDouble() < 0.6 ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO,
					variante >= 0 ? variante : varianteDoEpi(a.r.nextDouble()))) {
				return true;
			}
		}
		return false;
	}

	/** A variante do andar caído: o de baixo com as caixas 35%, o de cima 25%, a longarina caída inteira 10%, o de baixo com os sacos 20%, o de cima vazio 10%. */
	static int varianteDoAndarCaido(double u) {
		return u < 0.35 ? 1 : u < 0.60 ? 2 : u < 0.70 ? 3 : u < 0.90 ? 4 : 5;
	}

	/**
	 * O ANDAR CAÍDO (a troca no lugar): cada prateleira porta-pallet com a frente livre, em ANDAR_CAIDO, nunca duas vizinhas; a célula da
	 * frente fica reservada (o estrado e as caixas caídas estão desenhados nela).
	 */
	static void andarCaido(Interiores.Arranjo a, boolean[] novo) {
		for (int i : a.c.celulas) {
			if (a.ocupa[i] != Mobilia.PRATELEIRA_PORTA_PALLET || a.variante[i] != 0) {
				continue;
			}
			double u = a.r.nextDouble();
			double qual = a.r.nextDouble();
			if (u >= ANDAR_CAIDO) {
				continue;
			}
			int x = i % a.w;
			int z = i / a.w;
			boolean vizinha = false;
			for (int k = 0; k < 4; k++) {
				int nx = x + Comodos.DX[k];
				int nz = z + Comodos.DZ[k];
				vizinha |= a.c.contem(nx, nz) && a.ocupa[nz * a.w + nx] == Mobilia.PRATELEIRA_PORTA_PALLET && a.variante[nz * a.w + nx] != 0;
			}
			int fx = x + Comodos.DX[a.rumo[i]];
			int fz = z + Comodos.DZ[a.rumo[i]];
			if (vizinha || !vaga(a, fx, fz)) {
				continue;
			}
			a.variante[i] = varianteDoAndarCaido(qual);
			reservar(a, fx, fz);
		}
	}

	/**
	 * O DOMINÓ: a primeira fileira de 3 ou mais prateleiras porta-pallet de pé (o mesmo rumo, ponta com ponta) cai em cadeia: de 3 a 6 no
	 * mesmo sentido, cada tombada (22,5 graus, de pé na beira de baixo do lado para onde cai, o pé escorregado) com o canto de cima apoiado
	 * na seguinte, a última de pé (a que segurou); o pé da primeira escorrega para a célula de trás dela, que tem de estar livre no cômodo
	 * (senão, o outro sentido; senão, a fileira seguinte). E o tapete de 2 a 4 caixas e engradados no corredor da frente delas. Sem a
	 * empilhadeira (o corte: a 3C não publicou o contrato).
	 */
	static boolean domino(Interiores.Arranjo a, boolean[] novo) {
		for (int i : a.c.celulas) {
			if (a.ocupa[i] != Mobilia.PRATELEIRA_PORTA_PALLET) {
				continue;
			}
			int rumo = a.rumo[i];
			int lado = (rumo + 1) & 3;
			int x = i % a.w;
			int z = i / a.w;
			int px = x - Comodos.DX[lado];
			int pz = z - Comodos.DZ[lado];
			if (a.c.contem(px, pz) && a.ocupa[pz * a.w + px] == Mobilia.PRATELEIRA_PORTA_PALLET && a.rumo[pz * a.w + px] == rumo) {
				continue;
			}
			List<Integer> fila = new ArrayList<>();
			int qx = x;
			int qz = z;
			while (a.c.contem(qx, qz) && a.ocupa[qz * a.w + qx] == Mobilia.PRATELEIRA_PORTA_PALLET && a.rumo[qz * a.w + qx] == rumo) {
				fila.add(qz * a.w + qx);
				qx += Comodos.DX[lado];
				qz += Comodos.DZ[lado];
			}
			if (fila.size() < 3) {
				continue;
			}
			int quantas = Math.min(fila.size(), 3 + a.r.nextInt(4));
			boolean primeiro = a.r.nextBoolean();
			List<Integer> elas = null;
			int para = -1;
			for (int t = 0; t < 2 && elas == null; t++) {
				boolean paraOLado = primeiro ^ t == 1;
				// tombam no sentido 'para', a partir da ponta da fileira de onde ele vem; a de trás da primeira, livre
				List<Integer> estas = new ArrayList<>(paraOLado ? fila.subList(0, quantas) : fila.subList(fila.size() - quantas, fila.size()));
				if (!paraOLado) {
					java.util.Collections.reverse(estas);
				}
				int sentido = paraOLado ? lado : (lado + 2) & 3;
				int c0 = estas.get(0);
				if (vaga(a, c0 % a.w - Comodos.DX[sentido], c0 / a.w - Comodos.DZ[sentido])) {
					elas = estas;
					para = sentido;
				}
			}
			if (elas == null) {
				continue;
			}
			boolean leste = para == ((rumo + 1) & 3);
			for (int q = 0; q < elas.size() - 1; q++) {
				a.variante[elas.get(q)] = leste ? 6 : 7;
			}
			a.variante[elas.get(elas.size() - 1)] = 0;
			int c0 = elas.get(0);
			reservar(a, c0 % a.w - Comodos.DX[para], c0 / a.w - Comodos.DZ[para]);
			// o tapete no corredor da frente
			int postas = 0;
			for (int q = 0; q < elas.size() - 1 && postas < 4; q++) {
				int c = elas.get(q);
				int fx = c % a.w + Comodos.DX[rumo];
				int fz = c / a.w + Comodos.DZ[rumo];
				Mobilia m = a.r.nextBoolean() ? Mobilia.CAIXA_DE_PAPELAO : Mobilia.ENGRADADOS;
				if (por(a, novo, fx, fz, m, a.r.nextInt(4), a.r.nextDouble() < 0.5 ? Mobilia.Estado.TOMBADO : Mobilia.Estado.GASTO, 0)) {
					postas++;
				}
			}
			return true;
		}
		return false;
	}

	/**
	 * O TURNO INTERROMPIDO no cômodo (a troca no lugar e os EPIs nas bancadas): nada tombado (o tombado vira o gasto); a peça presa em todo
	 * torno; a chapa debaixo do martelo da prensa; a carga em todo trecho da esteira; a cortina de pé e a máquina com os cabos; nenhuma
	 * prateleira caída; os EPIs ao lado de metade das bancadas.
	 */
	static void turno(Interiores.Arranjo a, boolean[] novo, DeQue de, SplittableRandom r) {
		List<Integer> bancadas = new ArrayList<>();
		for (int i : a.c.celulas) {
			Mobilia m = a.ocupa[i];
			if (m == null) {
				continue;
			}
			if (a.estado[i] == Mobilia.Estado.TOMBADO) {
				a.estado[i] = Mobilia.Estado.GASTO;
			}
			switch (m) {
				case TORNO_MECANICO -> a.variante[i] = 4;
				case PRENSA_EXCENTRICA -> a.variante[i] = a.variante[i] == 5 || a.variante[i] == 6 ? 6 : 4;
				case ESTEIRA_DE_ROLETES -> {
					if (a.variante[i] != 5 && a.variante[i] != 9 && a.variante[i] != 4) {
						a.variante[i] = cargaDaEsteira(de, r.nextDouble(), true);
					}
				}
				case POSTO_DE_SOLDA -> {
					int v = a.variante[i];
					a.variante[i] = v == 5 ? 0 : v == 3 ? 0 : v == 4 ? 1 : v == 8 ? 6 : v == 9 ? 7 : v == 12 ? 10 : v;
				}
				case PRATELEIRA_PORTA_PALLET -> a.variante[i] = 0;
				case BANCADA_DE_FERRAMENTAS -> bancadas.add(i);
				default -> {
				}
			}
		}
		for (int b : bancadas) {
			if (r.nextDouble() >= 0.5) {
				continue;
			}
			for (int k = 0; k < 4; k++) {
				int x = b % a.w + Comodos.DX[k];
				int z = b / a.w + Comodos.DZ[k];
				if (por(a, novo, x, z, Mobilia.EPIS_LARGADOS, r.nextInt(4), Mobilia.Estado.INTEIRO, r.nextBoolean() ? 10 : 1 + r.nextInt(5))) {
					break;
				}
			}
		}
	}

	// ================================================================================================ o relógio de ponto e as placas

	/** A peça do Volume é uma parede de encostar no bloco de cima (não o vidro, a grade, o portão, o ar)? */
	static boolean paredeDeVerdade(Peca p) {
		return p != null && p != Peca.AR && p != Peca.VIDRO_X && p != Peca.VIDRO_QUEBRADO_X && p != Peca.PORTAO && p != Peca.ALAMBRADO
				&& p != Peca.TAMBOR && p != Peca.PNEUS && (p == Peca.PAREDE || p == Peca.CONCRETO || p == Peca.CHAPA || p == Peca.LAJE || p == Peca.ENTULHO
						|| p == Peca.PISO || p == Peca.TELHADO);
	}

	/** O de parede cabe na célula (x, z) do cômodo virado para 'rumo': a parede de verdade atrás no bloco de cima (y + 1) no Volume. */
	static boolean paredeAtras(Volume v, Comodo c, int x, int z, int rumo) {
		int px = x - Comodos.DX[rumo];
		int pz = z - Comodos.DZ[rumo];
		if (!v.dentro(px, c.y + 1, pz) || !v.dentro(x, c.y + 1, z)) {
			return false;
		}
		return paredeDeVerdade(v.em(px, c.y + 1, pz)) && v.em(x, c.y + 1, z) == Peca.AR;
	}

	/** A variante do relógio de ponto na parede (bege 60%, cinza 40%; sem o vidro 20%; arrancado 10%; o porta-cartões cheio, pela metade, vazio). */
	static int varianteDoRelogio(double u) {
		return u < 0.22 ? 0 : u < 0.40 ? 1 : u < 0.55 ? 2 : u < 0.65 ? 3 : u < 0.76 ? 4 : u < 0.85 ? 5 : u < 0.92 ? 6 : 7;
	}

	/** O que cai no chão debaixo do relógio (a variante do chão, de 8 a 11), ou -1: os cartões e o relógio arrancado. */
	static int doChao(int variante, double u) {
		return switch (variante) {
			case 1, 5 -> 8;
			case 3 -> 9;
			case 6 -> 10;
			case 7 -> 11;
			default -> u < 0.3 ? 8 : -1;
		};
	}

	/**
	 * Os lugares do relógio de ponto na entrada (a conta: as células do térreo do refeitório e do escritório coladas numa parede de verdade
	 * no bloco de cima, a até 3 de uma entrada do cômodo; a primeira pela ordem sorteada).
	 */
	static int[] lugarDoRelogio(Volume v, List<Comodo> comodos, Ambiente[] amb, long semente) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(semente ^ SAL ^ 0x2E10_6100L));
		if (r.nextDouble() >= RELOGIO) {
			return null;
		}
		List<int[]> lugares = new ArrayList<>();
		for (int k = 0; k < comodos.size(); k++) {
			Comodo c = comodos.get(k);
			if (c.y != 1 || amb[k] != Ambiente.REFEITORIO && amb[k] != Ambiente.ESCRITORIO_DA_INDUSTRIA) {
				continue;
			}
			for (int i : c.celulas) {
				int x = i % c.largura;
				int z = i / c.largura;
				if (c.paredes[i] == 0 || !pertoDaEntrada(c, x, z, 3)) {
					continue;
				}
				for (int lado = 0; lado < 4; lado++) {
					if ((c.paredes[i] & (1 << lado)) != 0 && paredeAtras(v, c, x, z, (lado + 2) & 3)) {
						lugares.add(new int[] {x, c.y, z, (lado + 2) & 3, k});
					}
				}
			}
		}
		return lugares.isEmpty() ? null : lugares.get(r.nextInt(lugares.size()));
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

	/** O do chão do relógio (os cartões e o relógio arrancado) no pós-passe da entrada: só se a célula está vazia. */
	private static void relogioNoChao(Comodo c, int k, List<Comodo> comodos, Ambiente[] amb, long semente, Volume v, Map<Long, Integer> porCelula,
			List<Interiores.Movel> saida) {
		int[] l = lugarDoRelogio(v, comodos, amb, semente);
		if (l == null || l[4] != k) {
			return;
		}
		SplittableRandom r = new SplittableRandom(Povoados.mistura(semente ^ SAL ^ 0x2E10_6101L));
		int variante = varianteDoRelogio(r.nextDouble());
		int chao = doChao(variante, r.nextDouble());
		if (chao < 0 || porCelula.containsKey(chave(l[0], l[1], l[2]))) {
			return;
		}
		saida.add(new Interiores.Movel(l[0], l[1], l[2], Mobilia.RELOGIO_DE_PONTO, l[3], Mobilia.Estado.GASTO, false, chao));
	}

	/**
	 * Os DE PAREDE da 3I numa obra (no quadro local): o relógio de ponto na entrada e as placas de segurança nos galpões (perto das portas: o
	 * EPI e a seta; ao lado do quadro elétrico: o raio), cada um com a parede de verdade atrás no bloco de cima, sem móvel alto embaixo.
	 */
	static List<NaParede> daParede(DeQue de, long semente, double estado, Volume v, List<Comodo> comodos, Ambiente[] amb, List<Interiores.Movel> moveis) {
		List<NaParede> saida = new ArrayList<>(daParedeDa3I(de, semente, estado, v, comodos, amb, moveis));
		// a 4A (06/11/2026): o extintor e o relógio de parede (o corte da 1F), no fim, fora das paredes daqui; na regra de antes, nenhum
		if (RegraDa4A.ativa()) {
			Set<Long> usadas = new java.util.HashSet<>();
			for (NaParede w : saida) {
				usadas.add(chave(w.x(), w.y(), w.z()));
			}
			saida.addAll(Industria4A.naParede(de, semente, estado, v, comodos, amb, moveis, usadas));
		}
		// a 4S (13/11/2026): o abrigo de mangueira nos galpões (a lista: "a indústria pelo pós-passe do galpao_pela_planta"), no fim, fora das
		// paredes de antes; na regra de antes da 4S, nenhum
		if (RegraDa4S.ativa()) {
			Set<Long> usadas = new java.util.HashSet<>();
			for (NaParede w : saida) {
				usadas.add(chave(w.x(), w.y(), w.z()));
			}
			saida.addAll(Emergencia4S.naParedeDaIndustria(de, semente, estado, v, comodos, amb, moveis, usadas));
		}
		return saida;
	}

	private static List<NaParede> daParedeDa3I(DeQue de, long semente, double estado, Volume v, List<Comodo> comodos, Ambiente[] amb,
			List<Interiores.Movel> moveis) {
		List<NaParede> saida = new ArrayList<>();
		Map<Long, Mobilia> embaixo = new HashMap<>();
		for (Interiores.Movel m : moveis) {
			embaixo.put(chave(m.x(), m.y(), m.z()), m.mobilia());
		}
		if (de == DeQue.ENTRADA) {
			int[] l = lugarDoRelogio(v, comodos, amb, semente);
			if (l != null) {
				SplittableRandom r = new SplittableRandom(Povoados.mistura(semente ^ SAL ^ 0x2E10_6101L));
				int variante = varianteDoRelogio(r.nextDouble());
				Mobilia m = embaixo.get(chave(l[0], l[1], l[2]));
				if (m == null || m == Mobilia.RELOGIO_DE_PONTO || !m.passaDoBloco()) {
					saida.add(new NaParede(l[0], l[1], l[2], l[3], Mobilia.RELOGIO_DE_PONTO, variante,
							estado < 0.45 ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO, 0, 0));
				}
			}
			return saida;
		}
		SplittableRandom r = new SplittableRandom(Povoados.mistura(semente ^ SAL ^ 0x91AC_A000L));
		for (int k = 0; k < comodos.size(); k++) {
			Comodo c = comodos.get(k);
			if (amb[k] != Ambiente.USINAGEM && amb[k] != Ambiente.GALPAO) {
				continue;
			}
			List<int[]> perto = new ArrayList<>();
			List<int[]> doQuadro = new ArrayList<>();
			for (int i : c.celulas) {
				int x = i % c.largura;
				int z = i / c.largura;
				if (c.paredes[i] == 0) {
					continue;
				}
				Mobilia m = embaixo.get(chave(x, c.y, z));
				if (m != null && m.passaDoBloco()) {
					continue;
				}
				for (int lado = 0; lado < 4; lado++) {
					int rumo = (lado + 2) & 3;
					if ((c.paredes[i] & (1 << lado)) == 0 || !paredeAtras(v, c, x, z, rumo)) {
						continue;
					}
					if (pertoDaEntrada(c, x, z, 2)) {
						perto.add(new int[] {x, z, rumo});
					}
					for (int q = 0; q < 4; q++) {
						if (embaixo.get(chave(x + Comodos.DX[q], c.y, z + Comodos.DZ[q])) == Mobilia.QUADRO_ELETRICO) {
							doQuadro.add(new int[] {x, z, rumo});
						}
					}
				}
			}
			java.util.Set<Long> postas = new java.util.HashSet<>();
			if (!perto.isEmpty() && r.nextDouble() < PLACA_NA_PORTA) {
				int[] p = perto.get(r.nextInt(perto.size()));
				// a fileira dos EPIs (1 a 3) ao lado da porta; ou a seta da saída (20%)
				boolean seta = r.nextDouble() < 0.2;
				int quantas = seta ? 1 : 1 + r.nextInt(3);
				int lado = (p[2] + 1) & 3;
				for (int q = 0; q < quantas; q++) {
					int x = p[0] + q * Comodos.DX[lado];
					int z = p[1] + q * Comodos.DZ[lado];
					if (q > 0 && (!c.contem(x, z) || !paredeAtras(v, c, x, z, p[2]) || embaixo.get(chave(x, c.y, z)) != null
							&& embaixo.get(chave(x, c.y, z)).passaDoBloco())) {
						break;
					}
					if (postas.add(chave(x, c.y, z))) {
						saida.add(new NaParede(x, c.y, z, p[2], null, 0, null, seta ? 5 : 1 + r.nextInt(4), estadoDaPlaca(r.nextDouble(), estado)));
					}
				}
			}
			if (!doQuadro.isEmpty() && r.nextDouble() < PLACA_NO_QUADRO) {
				int[] p = doQuadro.get(r.nextInt(doQuadro.size()));
				if (postas.add(chave(p[0], c.y, p[1]))) {
					saida.add(new NaParede(p[0], c.y, p[1], p[2], null, 0, null, r.nextDouble() < 0.8 ? 0 : 7, estadoDaPlaca(r.nextDouble(), estado)));
				}
			}
		}
		return saida;
	}

	/** O estado da placa (a variante da 3O): 0 inteira, 1 desbotada, 2 furada de bala, 3 torta; o lote destruído desbota e entorta mais. */
	static int estadoDaPlaca(double u, double estado) {
		double ruim = estado < 0.45 ? 0.2 : 0;
		return u < 0.40 - ruim ? 0 : u < 0.75 - ruim / 2 ? 1 : u < 0.85 ? 2 : 3;
	}

	// ================================================================================================ o turno do distrito

	/** O lote do turno interrompido no distrito (o índice em p.lotes(), um galpão de planta), ou -1 (~1 em 8 distritos). */
	public static int loteDoTurno(PlantaDaIndustria p) {
		PlantaDaIndustria.Colocada e = p.entrada();
		long s = Povoados.mistura(((long) e.x0() << 32) ^ (e.z0() & 0xFFFFFFFFL) ^ SAL ^ 0x7E2A0L);
		SplittableRandom r = new SplittableRandom(s);
		if (r.nextDouble() >= TURNO) {
			return -1;
		}
		List<Integer> plantas = new ArrayList<>();
		for (int k = 0; k < p.lotes().size(); k++) {
			DeQue de = InterioresDaIndustria.deQue(p.lotes().get(k).tipo());
			if ((de == DeQue.METALURGICA || de == DeQue.QUIMICA || de == DeQue.SILOS) && p.lotes().get(k).estado() >= 0.45) {
				plantas.add(k);
			}
		}
		return plantas.isEmpty() ? -1 : plantas.get(r.nextInt(plantas.size()));
	}

	// ================================================================================================ no mundo

	/**
	 * O RETOQUE da 3I no chunk de canto (x0, z0) (chamado pelo InterioresDaBase.construir, o gancho da 1F, depois do retoque do torno): o
	 * Mobiliar.industria pôs os móveis do chão sem a variante; aqui, cada um da 3I (e a porta-pallet trocada) ganha a variante dele; o lote
	 * do turno troca o estado e a variante (a conta com o turno); e os de parede (o relógio de ponto, a placa de segurança) entram no bloco de
	 * cima do piso, com o ar ali e a parede firme atrás dentro do chunk. Diz se mexeu em algo.
	 */
	static boolean construir(WorldGenLevel level, int x0, int z0) {
		if (!RegraDa3I.ativa()) {
			return false;
		}
		IndustriasDoMundo mundo = IndustriasDoMundo.de(level.getLevel());
		List<PlantaDaIndustria> perto = mundo.perto(x0, z0, x0 + 15, z0 + 15, 0);
		if (perto.isEmpty()) {
			return false;
		}
		Set<Long> veiculos = new java.util.HashSet<>();
		for (com.devilsden.carros.Carro c : com.devilsden.carros.NaIndustria.perto(mundo, x0, z0, x0 + 15, z0 + 15)) {
			Mobiliar.marcar(veiculos, c);
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (PlantaDaIndustria p : perto) {
			int turno = loteDoTurno(p);
			List<Object[]> obras = new ArrayList<>();
			obras.add(new Object[] {p.entrada(), DeQue.ENTRADA, 0.6, false});
			for (int k = 0; k < p.lotes().size(); k++) {
				PlantaDaIndustria.LoteNoMundo l = p.lotes().get(k);
				obras.add(new Object[] {l.colocada(), InterioresDaIndustria.deQue(l.tipo()), l.estado(), k == turno});
			}
			for (Object[] o : obras) {
				PlantaDaIndustria.Colocada c = (PlantaDaIndustria.Colocada) o[0];
				int[] ret = c.retangulo();
				if (ret[0] > x0 + 15 || ret[2] < x0 || ret[1] > z0 + 15 || ret[3] < z0) {
					continue;
				}
				DeQue de = (DeQue) o[1];
				double estado = (Double) o[2];
				List<Interiores.Movel> postos = Mobiliar.daObra(c, de, estado);
				List<Interiores.Movel> alvo = (Boolean) o[3] ? InterioresDaIndustria.noMundo(c, de, estado, true) : postos;
				for (int i = 0; i < alvo.size(); i++) {
					Interiores.Movel m = alvo.get(i);
					if (m.x() < x0 || m.x() > x0 + 15 || m.z() < z0 || m.z() > z0 + 15) {
						continue;
					}
					Interiores.Movel antes = i < postos.size() ? postos.get(i) : null;
					// o que só o turno acrescenta (os EPIs largados ao lado das bancadas, no fim da lista): o Mobiliar.industria põe a lista sem o
					// turno; aqui, o de depois dela, só onde o mundo tem ar e a face firme embaixo (a 1ª rodada de fotos achou o EPI do turno na
					// conta e o chão vazio no jogo: o retoque só trocava a variante de quem já estava lá)
					if (antes == null) {
						if (!m.mobilia().duplo()) {
							int y = Mobiliar.ondePor(level, pos, m.mobilia(), m.x(), m.y(), m.z(), veiculos);
							if (y != Integer.MIN_VALUE) {
								level.setBlock(pos.set(m.x(), y, m.z()), BlocosDaDecoracao.bloco(m.mobilia()).estado(m.rumo(), m.estado(), m.variante()), 2);
								fez = true;
							}
						}
						continue;
					}
					boolean mudouOEstado = antes.estado() != m.estado() && antes.x() == m.x() && antes.z() == m.z();
					if (m.variante() == 0 && !mudouOEstado && antes.variante() == 0) {
						continue;
					}
					BlockState s = level.getBlockState(pos.set(m.x(), m.y(), m.z()));
					if (s.getBlock() != BlocosDaDecoracao.bloco(m.mobilia())) {
						continue;
					}
					BlockState novo = s;
					if (s.hasProperty(com.devilsden.decoracao.bloco.BlocoMovelComVariante.VARIANTE)) {
						novo = novo.setValue(com.devilsden.decoracao.bloco.BlocoMovelComVariante.VARIANTE, Math.min(m.variante(), m.mobilia().variantes() - 1));
					}
					if (mudouOEstado) {
						novo = novo.setValue(com.devilsden.decoracao.bloco.BlocoMovel.ESTADO, com.devilsden.decoracao.bloco.BlocoMovel.EstadoDoMovel.de(m.estado()));
					}
					// o andar caído desenha o estrado e as caixas na célula da frente: só com o ar ali (o mundo pode ter o veículo, o entulho)
					if (m.mobilia() == Mobilia.PRATELEIRA_PORTA_PALLET && m.variante() >= 1 && m.variante() <= 5
							&& !frenteLivre(level, pos, m, veiculos)) {
						continue;
					}
					if (novo != s) {
						level.setBlock(pos.set(m.x(), m.y(), m.z()), novo, 2);
						fez = true;
					}
				}
				for (NaParede w : daParedeNoMundo(c, de, estado)) {
					if (w.x() < x0 || w.x() > x0 + 15 || w.z() < z0 || w.z() > z0 + 15) {
						continue;
					}
					fez |= porNaParede(level, pos, w, veiculos, x0, z0);
				}
			}
		}
		return fez;
	}

	/** A célula da frente da prateleira (o rumo dela) tem ar no mundo e nenhum veículo. */
	private static boolean frenteLivre(WorldGenLevel level, BlockPos.MutableBlockPos pos, Interiores.Movel m, Set<Long> veiculos) {
		Direction d = com.devilsden.decoracao.bloco.BlocoMovel.direcao(m.rumo());
		int fx = m.x() + d.getStepX();
		int fz = m.z() + d.getStepZ();
		return !veiculos.contains(BlockPos.asLong(fx, m.y(), fz)) && level.getBlockState(pos.set(fx, m.y(), fz)).isAir();
	}

	/** Os de parede de uma obra colocada, no quadro do MUNDO (girados pela colocada). */
	public static List<NaParede> daParedeNoMundo(PlantaDaIndustria.Colocada c, DeQue de, double estado) {
		long semente = Povoados.mistura(((long) c.x0() << 32) ^ (c.z0() & 0xFFFFFFFFL) ^ (long) c.y0() * 0x9E3779B97F4A7C15L);
		List<NaParede> saida = new ArrayList<>();
		for (NaParede w : InterioresDaIndustria.daParede(c.obra(), de, semente, estado)) {
			double[] p = c.mundo(w.x() + 0.5, w.z() + 0.5);
			saida.add(new NaParede((int) Math.floor(p[0]), c.y0() + w.y(), (int) Math.floor(p[1]), c.rumo(w.rumo()), w.mobilia(), w.variante(), w.estado(),
					w.pictograma(), w.estadoDaPlaca()));
		}
		return saida;
	}

	/** Põe o de parede (o y é o do ar de cima do piso: ele vai no bloco de cima) com o ar ali e a parede firme atrás (dentro do chunk). */
	static boolean porNaParede(WorldGenLevel level, BlockPos.MutableBlockPos pos, NaParede w, Set<Long> veiculos, int x0, int z0) {
		if (!w.placa()) {
			return Mobiliar.porNaParede(level, pos, new Interiores.Movel(w.x(), w.y(), w.z(), w.mobilia(), w.rumo(), w.estado(), false, w.variante()),
					veiculos, x0, z0);
		}
		int y = w.y() + 1;
		pos.set(w.x(), y, w.z());
		if (level.isOutsideBuildHeight(pos) || veiculos.contains(BlockPos.asLong(w.x(), y, w.z())) || !level.getBlockState(pos).isAir()) {
			return false;
		}
		Direction frente = com.devilsden.decoracao.bloco.BlocoMovel.direcao(w.rumo());
		int px = w.x() - frente.getStepX();
		int pz = w.z() - frente.getStepZ();
		if (px >= x0 && px <= x0 + 15 && pz >= z0 && pz <= z0 + 15 && !level.getBlockState(pos.set(px, y, pz)).isFaceSturdy(level, pos, frente)) {
			return false;
		}
		BlockState s = com.devilsden.ruinas.BlocosDaIndustria.PLACA_DE_SEGURANCA.defaultBlockState()
				.setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, frente)
				.setValue(com.devilsden.ruinas.bloco.PecaComForma.FORMA, w.pictograma())
				.setValue(com.devilsden.ruinas.bloco.PecaComVariante.VARIANTE, w.estadoDaPlaca())
				.setValue(com.devilsden.ruinas.bloco.PlacaDeSeguranca.SUPORTE, com.devilsden.ruinas.bloco.PlacaDeSeguranca.Suporte.PAREDE);
		level.setBlock(pos.set(w.x(), y, w.z()), s, 2);
		return true;
	}
}
