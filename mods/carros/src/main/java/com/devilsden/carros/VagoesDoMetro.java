package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.carros.Trens.Caixa;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Arrancado;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Classe;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Desabamento;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Estacao;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Linha;
import com.devilsden.ruinas.estrada.CantosDoLastro;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho;
import com.devilsden.ruinas.estrada.PlanoDoMetro;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Coluna;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Faixa;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * OS TRENS PARADOS DO METRÔ (M4A1c, a parte que faltava; o mod Carros lê a planta do metrô das Ruínas, e ninguém das Ruínas lê
 * isto). O pedido do dono (06/10/2026, [[transportes-m4a1]]): o metrô "só nas maiores metrópoles, as linhas subterrâneas sob as
 * avenidas, as estações..., os túneis escuros e desabados em partes, alguns trens parados"; e, para tudo, a decadência (a
 * ferrugem "da mesma forma que temos nos veículos", o vidro quebrado, nada com cara de padrão). O resto é proposta do agente:
 * <ul>
 * <li>QUANTOS: por linha, nenhum trem (20%), um (60%) ou dois (20%); de 2 a 6 vagões do metrô (VAGAO_DO_METRO) engatados, o
 * da frente e o de trás com a cabine para fora, os do meio com a passagem.</li>
 * <li>ONDE (a cena): PARADO NA_ESTACAO (50%: na plataforma de uma estação, as portas do lado da plataforma abertas em parte), ou
 * no túnel entre as estações: PARADO NO_TUNEL (30% dos do túnel), DESCARRILADO (35%: na rasa, o vagão da frente, às vezes os
 * dois, fora do trilho, escorregado de lado para o meio da linha, de preferência com o truque da frente num pedaço de trilho
 * arrancado, a causa; na funda, só no arrancado, o truque da frente caído nos dormentes) e NO_DESABAMENTO (35%: o
 * trem parou contra o entulho de um desabamento; o que ficava além dele simplesmente acaba; na rasa, em 40% deles, o vagão da
 * frente tombou de lado no espaço entre as duas vias). A cena que não cabe vira outra.</li>
 * <li>NO TRILHO: a via é a da ferrovia, com o eixo a ±2 (a rasa) ou ±4 (a funda) do eixo da avenida, a da direita do sentido
 * do trem. Os pivôs dos truques ficam no topo do trilho debaixo de cada um (a via contínua, 07/10/2026: o topo do lastro
 * em linha reta entre as bordas da fileira, PlantaDoMetro.Linha.topoDoLastro, a mesma conta do bloco dono, mais o
 * TOPO_DO_TRILHO); o rumo é o da linha (as linhas são retas) e a inclinação sai das duas alturas (a subida do túnel, até 1
 * em 8; a estação é plana).</li>
 * <li>O VÃO: nenhum vagão encosta num bloco cheio do metrô. A conta confere cada vagão contra o plano das colunas
 * (PlanoDoMetro.doChunk: o mesmo que as Ruínas constroem), com a altura de verdade de cada bloco (o lastro em camadas, o
 * trilho, as lajes, a luminária pendurada): a caixa da colisão (com a PELE em cima) entra no máximo 6 px no lastro e no trilho
 * (AFUNDA_NO_TRILHO), medidos até o topo da pilha da via na coluna (o lastro cheio de baixo e o trilho ou o lastro em camadas
 * de cima), e a do vagão fora do trilho, até 10 px (AFUNDA_DO_DESCARRILADO). Nunca no desabamento, nem na ponta da estação que
 * caiu, nem com um truque em cima do trilho arrancado (menos o do descarrilado, de propósito), nem a menos de 2 fileiras do
 * para-choque; nunca encostado noutro vagão (o retângulo e a altura, com a FOLGA).</li>
 * </ul>
 * OS SORTEIOS: SplittableRandom com os sais novos do Carros, 0xCA77_0010 (os trens de cada linha: quantos, a cena, a composição
 * e o lugar) e 0xCA77_0011 (a ficha de cada vagão), pela semente do metrô (a da metrópole com o sal do metrô; nunca a crua).
 * Tudo é guardado pela semente do metrô ("get, calcular fora, putIfAbsent"): a ordem dos chunks não muda nada.
 */
public final class VagoesDoMetro {
	// ----------------------------------------------------------------------------------------- quantos (proposta do agente)
	static final double SEM_TREM = 0.20;
	static final double DOIS_TRENS = 0.20;
	static final int MENOS_VAGOES = 2;
	static final int MAIS_VAGOES = 6;
	// ----------------------------------------------------------------------------------------- onde (proposta do agente)
	static final double NA_ESTACAO = 0.50;
	/** No túnel: PARADO até 0,30, DESCARRILADO até 0,65, NO_DESABAMENTO no resto. */
	static final double NO_TUNEL = 0.30;
	static final double DESCARRILADO = 0.35;
	/** No desabamento da rasa, o vagão da frente tomba de lado nesta parte das vezes (onde houver lugar). */
	static final double TOMBA = 0.40;
	/** A folga (blocos) entre o engate da frente e a fileira de fora do desabamento: de FOLGA_DO_ENTULHO a + 0,55. */
	static final double FOLGA_DO_ENTULHO = 0.05;
	// ------------------------------------------------------------------------------------------------ as medidas
	/** O eixo de cada via, a partir do eixo da avenida: ±2 na rasa, ±4 na funda (PlanoDoMetro). */
	public static final int VIA_RASA = 2;
	public static final int VIA_FUNDA = 4;
	/** O tipo dos vagões (o único do metrô). */
	static final TipoDeCarro TIPO = TipoDeCarro.VAGAO_DO_METRO;
	/** O passo (blocos, de engate a engate) e a meia distância entre os pivôs dos truques. */
	static final double PASSO = TIPO.passo / 16.0;
	static final double MEIA_BASE = TIPO.truque / 16.0;
	/** O truque ocupa isto (blocos) de cada lado do pivô: o eixo (13 px) e a roda (7 px). */
	static final double MEIO_TRUQUE = 20 / 16.0;
	/** O topo do trilho acima do topo do lastro (blocos: o dormente e o boleto, 3 px). */
	static final double TOPO = GeometriaDoTrilho.TOPO_DO_TRILHO / 16.0;
	/** O truque fora do trilho afunda isto abaixo do topo do trilho (px): nos dormentes, 1 px dentro do lastro. */
	public static final double AFUNDA_FORA = 4;
	/**
	 * O quanto a caixa da colisão do vagão pode afundar no lastro e no trilho (blocos): no trilho, 6 px. A caixa vai do topo do
	 * trilho para cima na largura toda, mas o vagão de verdade só desce até ali nas rodas (e as rodas ficam a até um degrau do
	 * trilho, 2 px: a conta põe os pivôs no topo do trilho de cada fileira); o quadro do truque fica a 2 px, as caixas de
	 * equipamento e o engate a 6 (o limite: o trilho nunca passa do fundo delas), a saia a 12. Na rampa (o trilho sobe 2 px por
	 * bloco, em degraus) e onde ela muda (de −1/8 a +1/8 de uma vez: a lombada debaixo do meio do vagão, a beira do truque, a
	 * ponta), a caixa fica até 6 px abaixo do trilho da fileira. Fora do trilho, mais o AFUNDA_FORA.
	 */
	public static final double AFUNDA_NO_TRILHO = 6.01 / 16;
	public static final double AFUNDA_DO_DESCARRILADO = (AFUNDA_FORA + 6.01) / 16;
	/**
	 * O que o desenho passa da caixa da colisão, por cima (blocos): o vinco do teto amassado (o teto leve, 7% dos vagões e metade
	 * dos da frente contra o entulho) é um adesivo a 0,3 px da chapa (lab/amassados.py, ADESIVO). Nos lados e nas pontas, o
	 * modelo fica dentro da caixa em todas as formas (os lados 0,3 px para dentro dos cantos, a cornija sem amassar: o CarrosTest
	 * confere). A trava confere a caixa com esta pele em cima.
	 */
	public static final double PELE = 0.3 / 16;
	/** A folga entre dois vagões (blocos: o teste dos eixos separados e a altura). */
	static final double FOLGA = 0.3;
	/** As fileiras livres entre o vagão e o para-choque do fim da linha. */
	static final int LONGE_DO_FIM = 2;
	/** Quantos lugares a busca de cada cena experimenta, no máximo. */
	static final int TENTATIVAS = 40;

	static final long SAL_TRENS = 0xCA77_0010L;
	static final long SAL_VAGAO = 0xCA77_0011L;

	private static final Map<Long, List<NoMetro>> CIDADES = new ConcurrentHashMap<>();

	private VagoesDoMetro() {
	}

	/** A cena do trem (proposta do agente; ver o começo da classe). */
	public enum Cena {
		NA_ESTACAO, NO_TUNEL, DESCARRILADO, NO_DESABAMENTO
	}

	/**
	 * UM VAGÃO DO METRÔ NO MUNDO: a ficha (Carro) e as peças que se mexem (Mecanismo: os truques), que o bloco do meio guarda; a
	 * cena, a linha (o índice em PlantaDoMetro.linhas()), o trem (o índice na cidade) e o lugar do vagão nele (0, o da frente); a
	 * via (o lado do eixo dela a partir do eixo da avenida), o sentido do trem (+1: para as fileiras maiores), a fileira do meio
	 * do vagão (s, com fração) e se ele está com as rodas nos trilhos (o descarrilado e o tombado, não).
	 */
	public record NoMetro(Carro carro, Mecanismo mecanismo, Cena cena, int linha, int trem, int indice, int via, int sentido, double s, boolean noTrilho) {
		/** O vagão está deitado de lado (o tombado no desabamento)? */
		public boolean tombado() {
			return !this.carro.deRodas();
		}

		/** Tem a cabine na ponta da frente (o da frente e o de trás do trem)? */
		public boolean cabine() {
			return (this.carro.extras() & TIPO.bit("cabine")) != 0;
		}
	}

	// ========================================================================================== o que o mundo lê
	/**
	 * Os vagões do metrô cujo meio fica no retângulo, alargado do ALCANCE (os pedaços de um vagão ficam a até ALCANCE do meio): os
	 * das metrópoles que encostam nele (as mesmas do ObrasDoMetro, que já fez a planta delas).
	 */
	public static List<NoMetro> perto(Rodovias r, int x0, int z0, int x1, int z1) {
		List<NoMetro> saida = new ArrayList<>();
		for (PlantaDaMetropole p : r.metropolesPerto(x0, z0, x1, z1, 0)) {
			saida.addAll(doRetangulo(p.metro(), x0, z0, x1, z1));
		}
		return saida;
	}

	/** Os vagões do metrô desta planta cujo meio fica no retângulo alargado do ALCANCE (o teste da ordem dos chunks usa direto). */
	static List<NoMetro> doRetangulo(PlantaDoMetro m, int x0, int z0, int x1, int z1) {
		int a = TipoDeCarro.ALCANCE;
		if (m == null || !m.encosta(x0 - a, z0 - a, x1 + a, z1 + a)) {
			return List.of();
		}
		List<NoMetro> saida = new ArrayList<>();
		for (NoMetro v : daMetropole(m)) {
			Carro c = v.carro();
			if (c.x() >= x0 - a && c.x() <= x1 + a + 1 && c.z() >= z0 - a && c.z() <= z1 + a + 1) {
				saida.add(v);
			}
		}
		return saida;
	}

	/** Os vagões do metrô da metrópole, calculados uma vez e guardados pela semente do metrô. */
	public static List<NoMetro> daMetropole(PlantaDoMetro m) {
		long chave = m.semente();
		List<NoMetro> guardados = CIDADES.get(chave);
		if (guardados != null) {
			return guardados;
		}
		if (CIDADES.size() > 256) {
			CIDADES.clear();
		}
		List<NoMetro> feitos = List.copyOf(conta(m).vagoes);
		List<NoMetro> antes = CIDADES.putIfAbsent(chave, feitos);
		return antes != null ? antes : feitos;
	}

	/** Esquece o que foi guardado (o teste da ordem dos chunks: um mundo novo, outra ordem). */
	static void esquecer() {
		CIDADES.clear();
	}

	/** A conta inteira de uma metrópole (os vagões e as medidas), sem guardar. */
	public static Conta conta(PlantaDoMetro m) {
		Conta c = new Conta(m);
		for (int i = 0; i < m.linhas().size(); i++) {
			c.linha(i);
		}
		return c;
	}

	// =============================================================================================== a conta
	/**
	 * A conta de uma metrópole: os vagões já postos (o retângulo e a altura de cada um, para nada se encostar), o vão do metrô
	 * (as colunas do plano, por chunk) e as medidas (quantos trens cada linha pediu e quantos ficaram, as cenas que trocaram, os
	 * trens encurtados).
	 */
	public static final class Conta {
		final PlantaDoMetro m;
		final Vao vao;
		public final List<NoMetro> vagoes = new ArrayList<>();
		final List<Volume> volumes = new ArrayList<>();
		/** As medidas: os trens pedidos, os que não acharam lugar, as trocas de cena e os encurtados. */
		public int pedidos;
		public int semLugar;
		public int trocas;
		public int encurtados;
		/**
		 * Por que um vagão não serviu (as medidas, de todas as tentativas): 0 as fileiras (o fim da linha, o desabamento, a ponta
		 * caída, o trilho arrancado), 1 outro vagão, 2 o vão do metrô (um bloco no caminho).
		 */
		public final int[] falhas = new int[3];
		int trens;

		Conta(PlantaDoMetro m) {
			this.m = m;
			this.vao = new Vao(m);
		}

		/** Os trens da linha i. */
		void linha(int i) {
			Linha l = this.m.linhas().get(i);
			SplittableRandom r = new SplittableRandom(Povoados.mistura(this.m.semente() ^ SAL_TRENS ^ (i + 1) * 0x9E37_79B9_7F4A_7C15L));
			double u = r.nextDouble();
			int quantos = u < SEM_TREM ? 0 : u < 1 - DOIS_TRENS ? 1 : 2;
			for (int t = 0; t < quantos; t++) {
				this.pedidos++;
				double meio = (r.nextDouble() + r.nextDouble()) / 2;
				int n = MENOS_VAGOES + (int) (meio * (MAIS_VAGOES - MENOS_VAGOES + 1));
				double uc = r.nextDouble();
				Cena cena = uc < NA_ESTACAO ? Cena.NA_ESTACAO : (uc - NA_ESTACAO) / (1 - NA_ESTACAO) < NO_TUNEL ? Cena.NO_TUNEL
						: (uc - NA_ESTACAO) / (1 - NA_ESTACAO) < NO_TUNEL + DESCARRILADO ? Cena.DESCARRILADO : Cena.NO_DESABAMENTO;
				long sementeDoTrem = r.nextLong();
				Cena[] ordem = switch (cena) {
					case NA_ESTACAO -> new Cena[] {Cena.NA_ESTACAO, Cena.NO_TUNEL};
					case NO_TUNEL -> new Cena[] {Cena.NO_TUNEL, Cena.NA_ESTACAO};
					case DESCARRILADO -> new Cena[] {Cena.DESCARRILADO, Cena.NO_TUNEL, Cena.NA_ESTACAO};
					case NO_DESABAMENTO -> new Cena[] {Cena.NO_DESABAMENTO, Cena.NO_TUNEL, Cena.NA_ESTACAO};
				};
				boolean feito = false;
				for (int k = 0; k < ordem.length && !feito; k++) {
					SplittableRandom rc = new SplittableRandom(Povoados.mistura(sementeDoTrem ^ (ordem[k].ordinal() + 1) * 0x51A7_C0DEL));
					List<NoMetro> trem = switch (ordem[k]) {
						case NA_ESTACAO -> this.naEstacao(l, n, rc);
						case NO_TUNEL -> this.noTunel(l, n, rc);
						case DESCARRILADO -> this.descarrilado(l, n, rc);
						case NO_DESABAMENTO -> this.noDesabamento(l, n, rc);
					};
					if (trem != null) {
						this.por(trem);
						this.trocas += k > 0 ? 1 : 0;
						this.encurtados += trem.size() < n ? 1 : 0;
						feito = true;
					}
				}
				if (!feito) {
					this.semLugar++;
				}
			}
		}

		/** Põe os vagões de um trem (já conferidos). */
		private void por(List<NoMetro> trem) {
			this.trens++;
			for (NoMetro v : trem) {
				this.vagoes.add(v);
				this.volumes.add(Volume.de(v.carro()));
			}
		}

		// ---------------------------------------------------------------------------------------------- as cenas
		/** A via da direita do sentido do trem (anda-se pela direita, como nas ruas): o lado do eixo dela. */
		private static int via(Linha l, int sentido) {
			int v = l.classe() == Classe.RASA ? VIA_RASA : VIA_FUNDA;
			// no norte-sul, o +s é o sul e a direita é o oeste (o lado negativo); no leste-oeste, o +s é o leste e a direita é o sul
			return l.norteSul() ? -sentido * v : sentido * v;
		}

		/** PARADO NA_ESTACAO: o trem no meio da plataforma de uma estação (deslizando um pouco, se sobra plataforma). */
		List<NoMetro> naEstacao(Linha l, int n, SplittableRandom r) {
			List<Estacao> estacoes = new ArrayList<>(this.m.estacoesDa(l.numero()));
			Composicoes.embaralhar(estacoes, r);
			int sentido = r.nextBoolean() ? 1 : -1;
			double desliza = r.nextDouble() * 2 - 1;
			for (int k = n; k >= MENOS_VAGOES; k--) {
				double comprimento = k * PASSO;
				double sobra = Math.max(0, 2 * (PlantaDoMetro.MEIA_CAIXA - 1) + 1 - comprimento - 1);
				for (Estacao e : estacoes) {
					for (int sv : new int[] {sentido, -sentido}) {
						double cabeca = e.s() + 0.5 + sv * comprimento / 2 + desliza * sobra / 2;
						List<NoMetro> t = this.trem(l, sv, cabeca, k, Cena.NA_ESTACAO, r, false);
						if (t != null) {
							return t;
						}
					}
				}
			}
			return null;
		}

		/** As cabeças candidatas no túnel (fora das caixas das estações), embaralhadas: de 6 em 6 fileiras, até TENTATIVAS. */
		private List<double[]> cabecasNoTunel(Linha l, double comprimento, SplittableRandom r) {
			List<double[]> saida = new ArrayList<>();
			for (int s = l.de() + LONGE_DO_FIM; s <= l.ate() - LONGE_DO_FIM; s += 6) {
				for (int sv = -1; sv <= 1; sv += 2) {
					double cabeca = s + 0.5 + r.nextDouble() * 4;
					double a = sv > 0 ? cabeca - comprimento : cabeca;
					if (this.foraDasEstacoes(l, a, a + comprimento)) {
						saida.add(new double[] {cabeca, sv});
					}
				}
			}
			Composicoes.embaralhar(saida, r);
			return saida.size() > TENTATIVAS ? saida.subList(0, TENTATIVAS) : saida;
		}

		/** O pedaço [a, b] (s com fração) da linha fica fora das caixas das estações? */
		private boolean foraDasEstacoes(Linha l, double a, double b) {
			for (Estacao e : this.m.estacoesDa(l.numero())) {
				if (b > e.s() - PlantaDoMetro.MEIA_CAIXA && a < e.s() + PlantaDoMetro.MEIA_CAIXA + 1) {
					return false;
				}
			}
			return true;
		}

		/** PARADO NO_TUNEL: o trem nos trilhos, entre as estações. */
		List<NoMetro> noTunel(Linha l, int n, SplittableRandom r) {
			for (double[] c : this.cabecasNoTunel(l, n * PASSO, r)) {
				List<NoMetro> t = this.trem(l, (int) c[1], c[0], n, Cena.NO_TUNEL, r, true);
				if (t != null) {
					return t;
				}
			}
			return null;
		}

		/**
		 * DESCARRILADO: na rasa, o vagão da frente (às vezes os dois da frente) fora do trilho, escorregado de lado para o meio da
		 * linha, de preferência com o truque da frente num pedaço de trilho arrancado do túnel (a causa); senão, em qualquer lugar
		 * do túnel. Na funda, o tubo não deixa o vagão sair de lado: só no pedaço arrancado, o truque da frente caído nos
		 * dormentes, no lugar (sem o trilho debaixo dele).
		 */
		List<NoMetro> descarrilado(Linha l, int n, SplittableRandom r) {
			boolean rasa = l.classe() == Classe.RASA;
			List<double[]> candidatos = new ArrayList<>();
			List<Arrancado> arrancados = new ArrayList<>();
			for (Arrancado a : this.m.arrancados()) {
				if (a.linha() == l.numero() && this.foraDasEstacoes(l, a.s0(), a.s1() + 1)) {
					arrancados.add(a);
				}
			}
			Composicoes.embaralhar(arrancados, r);
			for (Arrancado a : arrancados) {
				// o pivô da frente do primeiro vagão dentro do pedaço arrancado
				double pivo = a.s0() + 0.3 + r.nextDouble() * Math.max(0, a.s1() - a.s0() + 0.4);
				for (int sv = -1; sv <= 1; sv += 2) {
					candidatos.add(new double[] {pivo + sv * (PASSO / 2 - MEIA_BASE), sv});
				}
			}
			if (rasa) {
				candidatos.addAll(this.cabecasNoTunel(l, n * PASSO, r));
			}
			int fora = rasa && r.nextDouble() >= 0.7 ? 2 : 1;
			for (double[] c : candidatos) {
				double desvio = rasa ? 0.25 + 0.35 * r.nextDouble() : 0;
				Descarrilou d = new Descarrilou(fora, desvio, (float) ((r.nextBoolean() ? 1 : -1) * (4 + 8 * r.nextDouble())));
				List<NoMetro> t = this.trem(l, (int) c[1], c[0], n, Cena.DESCARRILADO, r, true, d, false);
				if (t != null) {
					return t;
				}
			}
			return null;
		}

		/**
		 * NO_DESABAMENTO: o trem parado contra o entulho (o cortado, o monte ou o do afundamento), o engate da frente a um palmo da
		 * fileira de fora; o que ficava além dele acabou ali. Na rasa, o vagão da frente às vezes tombou de lado entre as vias.
		 */
		List<NoMetro> noDesabamento(Linha l, int n, SplittableRandom r) {
			List<Desabamento> lista = new ArrayList<>();
			for (Desabamento d : this.m.desabamentos()) {
				if (d.linha() == l.numero()) {
					lista.add(d);
				}
			}
			Composicoes.embaralhar(lista, r);
			boolean tomba = l.classe() == Classe.RASA && r.nextDouble() < TOMBA;
			for (Desabamento d : lista) {
				int primeiro = r.nextBoolean() ? 1 : -1;
				for (int sv : new int[] {primeiro, -primeiro}) {
					double folga = FOLGA_DO_ENTULHO + 0.55 * r.nextDouble();
					// o engate da frente antes da fileira de fora (s0 − 1 no sentido +, s1 + 1 no −)
					double cabeca = sv > 0 ? d.s0() - 1 - folga : d.s1() + 2 + folga;
					for (boolean t : tomba ? new boolean[] {true, false} : new boolean[] {false}) {
						List<NoMetro> trem = this.trem(l, sv, cabeca, n, Cena.NO_DESABAMENTO, r, true, null, t);
						if (trem != null) {
							return trem;
						}
					}
				}
			}
			return null;
		}

		// ---------------------------------------------------------------------------------------------- o trem
		/** O descarrilado: quantos vagões da frente saíram do trilho, o desvio (blocos) do pivô da frente e o giro do truque torto. */
		record Descarrilou(int fora, double desvio, float giro) {
		}

		List<NoMetro> trem(Linha l, int sentido, double cabeca, int n, Cena cena, SplittableRandom r, boolean encurta) {
			return this.trem(l, sentido, cabeca, n, cena, r, encurta, null, false);
		}

		/**
		 * O trem de n vagões na linha, o engate da frente do primeiro na fileira 'cabeca' (s com fração) e a frente para o
		 * 'sentido'; os outros atrás, de passo em passo. Cada vagão é conferido (as fileiras proibidas, o vão do metrô e os outros
		 * vagões); o primeiro que não serve encurta o trem ('encurta': os que ficaram, refeitos com a cabine no novo último, se são
		 * 2 ou mais) ou recusa o lugar (null).
		 */
		List<NoMetro> trem(Linha l, int sentido, double cabeca, int n, Cena cena, SplittableRandom r, boolean encurta, Descarrilou d,
				boolean tombaOPrimeiro) {
			int via = via(l, sentido);
			long sementeDoTrem = Povoados.mistura(this.m.semente() ^ SAL_VAGAO ^ (long) (cabeca * 1024) * 0x632B_E59B_D9B4_E019L ^ l.numero());
			List<NoMetro> saida = new ArrayList<>();
			List<Volume> meus = new ArrayList<>();
			// o tombado deixa um vão a mais atrás dele (o engate partiu)
			double vaoDoTombado = tombaOPrimeiro ? 0.5 + 1.5 * r.nextDouble() : 0;
			for (int k = 0; k < n; k++) {
				boolean ultimo = k == n - 1 && n > 1;
				int sv = ultimo ? -sentido : sentido;
				double meio = cabeca - sentido * (k * PASSO + PASSO / 2 + (k > 0 ? vaoDoTombado : 0));
				Ficha f = ficha(l, sementeDoTrem, k, n, cena, sv, via);
				NoMetro v;
				if (k == 0 && tombaOPrimeiro) {
					v = this.tombado(l, via, sentido, meio, f, cena, k, r);
				} else if (d != null && k < d.fora()) {
					double desvio = d.desvio() * (k == 0 ? 1 : 0.5);
					v = this.foraDoTrilho(l, via, sv, meio, f, cena, k, desvio, k == 0 ? d.giro() : -d.giro() * 0.5f);
				} else {
					v = this.noTrilho(l, via, sv, meio, f, cena, k);
				}
				if (v == null || !this.serve(l, v, meus)) {
					if (k >= MENOS_VAGOES && encurta) {
						return this.trem(l, sentido, cabeca, k, cena, r, false, d, tombaOPrimeiro);
					}
					return null;
				}
				saida.add(v);
				meus.add(Volume.de(v.carro()));
			}
			return saida;
		}

		/** O vagão serve: as fileiras dele fora das proibidas, dentro do vão do metrô e longe dos outros vagões? */
		private boolean serve(Linha l, NoMetro v, List<Volume> meus) {
			if (!this.fileirasLivres(l, v)) {
				this.falhas[0]++;
				return false;
			}
			Volume vol = Volume.de(v.carro());
			for (List<Volume> lista : List.of(this.volumes, meus)) {
				for (Volume o : lista) {
					if (vol.encosta(o)) {
						this.falhas[1]++;
						return false;
					}
				}
			}
			if (!this.vao.cabe(v.carro(), v.noTrilho() || v.tombado() ? AFUNDA_NO_TRILHO : AFUNDA_DO_DESCARRILADO)) {
				this.falhas[2]++;
				return false;
			}
			return true;
		}

		/**
		 * As fileiras do vagão (a caixa dele ao longo da linha) ficam longe do fim da linha, do desabamento (com a fileira de fora,
		 * a do vergalhão) e da ponta da estação que caiu; e os truques de quem está no trilho, fora do trilho arrancado.
		 */
		private boolean fileirasLivres(Linha l, NoMetro v) {
			double[] faixa = aoLongo(l, v.carro());
			int a = (int) Math.floor(faixa[0]);
			int b = (int) Math.floor(faixa[1] - 1e-9);
			if (a < l.de() + LONGE_DO_FIM || b > l.ate() - LONGE_DO_FIM) {
				return false;
			}
			for (Desabamento d : this.m.desabamentos()) {
				if (d.linha() == l.numero() && b >= d.s0() - 1 && a <= d.s1() + 1) {
					return false;
				}
			}
			for (Estacao e : this.m.estacoesDa(l.numero())) {
				if (e.pontaCaida() != 0) {
					int de = e.s() + e.pontaCaida() * (PlantaDoMetro.MEIA_CAIXA - e.pontaComprimento());
					int ate = e.s() + e.pontaCaida() * (PlantaDoMetro.MEIA_CAIXA - 1);
					if (b >= Math.min(de, ate) - 1 && a <= Math.max(de, ate) + 1) {
						return false;
					}
				}
			}
			if (v.noTrilho()) {
				for (double pivo : new double[] {v.s() - MEIA_BASE, v.s() + MEIA_BASE}) {
					for (int s = (int) Math.floor(pivo - MEIO_TRUQUE); s <= (int) Math.floor(pivo + MEIO_TRUQUE); s++) {
						if (this.m.arrancadoEm(l.numero(), s) != null) {
							return false;
						}
					}
				}
			}
			return true;
		}

		// --------------------------------------------------------------------------------------------- os vagões
		/** O vagão nos trilhos, com o meio na fileira 'meio' (s com fração) e a frente para 'sv'. */
		NoMetro noTrilho(Linha l, int via, int sv, double meio, Ficha f, Cena cena, int k) {
			double[] p = pivos(l, meio, sv);
			Carro c = carro(f, l, meio, via, p[2], rumo(l, sv), (float) p[3], 0);
			Mecanismo m = new Mecanismo(0, 0, 0, 1, 0, 0, inclinaDoTruque(l, p[0], sv) - (float) p[3], inclinaDoTruque(l, p[1], sv) - (float) p[3]);
			return new NoMetro(c, m, cena, l.numero(), this.trens, k, via, sv, meio, true);
		}

		/**
		 * O vagão fora do trilho. Com 'desvio' (a rasa): os dois truques saíram para o meio da linha (o vão entre as vias, até o
		 * outro trilho), o da frente 'desvio' blocos do eixo da via e o de trás 0,4 disso (o vagão escorregou de lado e ficou torto;
		 * com o de trás no trilho, a ponta de trás iria para fora, na passarela), os dois AFUNDA_FORA abaixo do topo do trilho (nos
		 * dormentes). Sem desvio (a funda, no pedaço arrancado): só o da frente caiu, no lugar; o de trás fica no trilho inteiro. O
		 * truque da frente fica torto ('giro', graus); o de trás, meio torto para o outro lado (no trilho, reto).
		 */
		NoMetro foraDoTrilho(Linha l, int via, int sv, double meio, Ficha f, Cena cena, int k, double desvio, float giro) {
			double paraOMeio = -Math.signum(via) * desvio;
			boolean ambos = desvio > 0;
			double sA = meio + sv * MEIA_BASE;
			double sB = meio - sv * MEIA_BASE;
			if (!ambos) {
				// o de trás no trilho: num trilho inteiro (no pedaço arrancado, ele ficaria no ar, acima dos dormentes)
				for (int s = (int) Math.floor(sB - MEIO_TRUQUE); s <= (int) Math.floor(sB + MEIO_TRUQUE); s++) {
					if (this.m.arrancadoEm(l.numero(), s) != null) {
						return null;
					}
				}
			}
			double hA = trilho(l, sA) - AFUNDA_FORA / 16.0;
			double hB = ambos ? trilho(l, sB) - AFUNDA_FORA / 16.0 : truque(l, sB);
			double[] pa = mundo(l, sA, via + paraOMeio);
			double[] pb = mundo(l, sB, via + 0.4 * paraOMeio);
			double dx = pa[0] - pb[0];
			double dz = pa[1] - pb[1];
			double comprimento = Math.hypot(dx, dz);
			double[] fr = {dx / comprimento, dz / comprimento};
			float inclinacao = (float) Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, (hA - hB) / (2 * MEIA_BASE)))));
			Carro c = new Carro(TIPO, (pa[0] + pb[0]) / 2, (pa[1] + pb[1]) / 2, (hA + hB) / 2, Trens.rumo(fr[0], fr[1]), inclinacao, 0,
					Postura.Apoio.CHAO, f.cor(), f.cor2(), f.ferrugem(), f.vidro(), 0, -1, -1, f.amassado(), f.extras(), 0, f.semente());
			c = Amassado.coerente(c, new SplittableRandom(f.semente()));
			Mecanismo m = new Mecanismo(giro, ambos ? -giro * 0.4f : 0, 0, 1, 0, 0, 0, ambos ? 0 : inclinaDoTruque(l, sB, sv) - inclinacao);
			return new NoMetro(c, m, cena, l.numero(), this.trens, k, via, sv, meio, false);
		}

		/**
		 * O vagão TOMBADO de lado, para o meio da linha (o espaço entre as passarelas da rasa: a outra via), deitado em cima dos
		 * trilhos, um pouco torto (até 4 graus); a frente para o sentido do trem.
		 */
		NoMetro tombado(Linha l, int via, int sentido, double meio, Ficha f, Cena cena, int k, SplittableRandom r) {
			double[] u = lateral(l);
			double[] fr = direcao(l, sentido);
			double[] dir = Trens.direita(fr);
			// tomba para o lado que olha para o meio da linha: a direita, se ela aponta para o meio (o lado de sinal contrário à via)
			boolean direitaParaOMeio = (dir[0] * u[0] + dir[1] * u[1]) * -Math.signum(via) > 0;
			float rolagem = direitaParaOMeio ? 90 : -90;
			double lado = via * 0.15;
			double[] p = pivos(l, meio, sentido);
			float torto = (float) ((r.nextBoolean() ? 1 : -1) * 4 * r.nextDouble());
			Carro c = carro(f, l, meio, lado, p[2] + 1 / 16.0, (rumo(l, sentido) + torto + 360) % 360, (float) p[3], rolagem);
			c = c.comAmassado(TIPO.filtrar(Amassado.daPostura(c.amassado(), rolagem, Postura.Apoio.CHAO, new SplittableRandom(f.semente() ^ 0x70B0))));
			return new NoMetro(c, new Mecanismo(0, 0, 0, 1, 0, 0), cena, l.numero(), this.trens, k, via, sentido, meio, false);
		}
	}

	// ============================================================================================= a geometria
	/** A frente (x, z) da linha no sentido (+1: as fileiras maiores). */
	static double[] direcao(Linha l, int sentido) {
		return l.norteSul() ? new double[] {0, sentido} : new double[] {sentido, 0};
	}

	/** O lado (x, z) da linha: a direção do +lado (o +x no norte-sul, o +z no leste-oeste). */
	static double[] lateral(Linha l) {
		return l.norteSul() ? new double[] {1, 0} : new double[] {0, 1};
	}

	/** O ponto do mundo (x, z) da fileira s (com fração: a fileira r vai de r a r + 1) e do lado (do eixo, que passa no meio do bloco). */
	static double[] mundo(Linha l, double s, double lado) {
		return l.norteSul() ? new double[] {l.eixo() + 0.5 + lado, l.base() + s} : new double[] {l.base() + s, l.eixo() + 0.5 + lado};
	}

	/** A fileira s (com fração) do ponto do mundo (x, z) na linha. */
	static double fileira(Linha l, double x, double z) {
		return l.norteSul() ? z - l.base() : x - l.base();
	}

	/** O rumo do vagão com a frente para o sentido (o rumo do jogo: 0 sul, 90 oeste). */
	static float rumo(Linha l, int sentido) {
		double[] f = direcao(l, sentido);
		return Trens.rumo(f[0], f[1]);
	}

	/**
	 * O topo do trilho (blocos) na posição s ao longo da linha (com fração): o topo do lastro contínuo da via (o plano que o
	 * bloco dono da fileira desenha, de uma borda à outra: PlantaDoMetro.Linha.topoDoLastro) mais o TOPO_DO_TRILHO.
	 */
	public static double trilho(Linha l, double s) {
		return l.topoDoLastro(s) / 16.0 + TOPO;
	}

	/**
	 * A altura (blocos) do pivô do truque na posição s, apoiado nos dois eixos (a ±13 px: Trens.eixosDoTruque): a média do
	 * topo do trilho debaixo de cada um (a via contínua: as rodas a menos de 1 px do trilho também onde a rampa muda).
	 */
	static double truque(Linha l, double s) {
		double soma = 0;
		double[] eixos = Trens.eixosDoTruque(TIPO);
		for (double e : eixos) {
			soma += trilho(l, s + e / 16.0);
		}
		return soma / eixos.length;
	}

	/**
	 * A inclinação (graus, positiva sobe para o 'sentido') do trilho entre os dois eixos do truque na posição s (a reta de um ao
	 * outro: o truque apoiado nos dois). A do Mecanismo é esta menos a do corpo.
	 */
	static float inclinaDoTruque(Linha l, double s, int sentido) {
		double[] eixos = Trens.eixosDoTruque(TIPO);
		double e = eixos[eixos.length - 1] / 16.0;
		return (float) Math.toDegrees(Math.atan((trilho(l, s + sentido * e) - trilho(l, s - sentido * e)) / (2 * e)));
	}

	/**
	 * Os pivôs do vagão no trilho, com o meio em 'meio' e a frente para 'sv': {s do da frente, s do de trás, o chão (a média das
	 * duas alturas), a inclinação (graus)}. Cada pivô fica no topo do trilho da fileira dele, onde ele fica de verdade: o vagão
	 * inclinado encurta a distância deles no chão (2b·cos), e a conta refaz as fileiras até parar (duas voltas bastam).
	 */
	static double[] pivos(Linha l, double meio, int sv) {
		double meia = MEIA_BASE;
		double hA = 0;
		double hB = 0;
		double inclinacao = 0;
		for (int volta = 0; volta < 4; volta++) {
			hA = truque(l, meio + sv * meia);
			hB = truque(l, meio - sv * meia);
			inclinacao = Math.asin(Math.max(-1, Math.min(1, (hA - hB) / (2 * MEIA_BASE))));
			meia = MEIA_BASE * Math.cos(inclinacao);
		}
		return new double[] {meio + sv * meia, meio - sv * meia, (hA + hB) / 2, Math.toDegrees(inclinacao)};
	}

	/** O Carro do vagão no lugar (o meio na fileira 'meio' e no 'lado' do eixo), com as coerências dos amassados. */
	static Carro carro(Ficha f, Linha l, double meio, double lado, double chao, float rumo, float inclinacao, float rolagem) {
		double[] p = mundo(l, meio, lado);
		Carro c = new Carro(TIPO, p[0], p[1], chao, rumo, inclinacao, rolagem, Postura.Apoio.CHAO, f.cor(), f.cor2(), f.ferrugem(), f.vidro(), 0, -1,
				-1, f.amassado(), f.extras(), 0, f.semente());
		return Amassado.coerente(c, new SplittableRandom(f.semente()));
	}

	/** A faixa {de, até} (s com fração) que a caixa do vagão ocupa ao longo da linha. */
	static double[] aoLongo(Linha l, Carro c) {
		double[] e = Trens.caixa(c).envelope();
		return l.norteSul() ? new double[] {e[1] - l.base(), e[3] - l.base()} : new double[] {e[0] - l.base(), e[2] - l.base()};
	}

	// ================================================================================================ a ficha
	/** O estado sorteado de um vagão (antes do lugar): a pintura, a ferrugem, o vidro, os amassados e os acessórios (as portas, a ponta). */
	record Ficha(int cor, int cor2, int ferrugem, int vidro, int amassado, int extras, long semente) {
	}

	/**
	 * A ficha do vagão k de n do trem (sorteio próprio, SAL_VAGAO): a caixa e a faixa da cor da linha (Pinturas.doMetro), a
	 * ferrugem dos veículos (Pinturas.ferrugemDoMetro), o vidro (inteiro 10%, trincado 45%, sem 45%; o da frente contra o entulho,
	 * sem em 65%), os amassados (nada 70%; um lado leve ou raspado 18%; um lado e o teto leve 7%; um lado pesado 5%; o da frente
	 * contra o entulho, um lado pesado em 60% e o teto leve em 50%), a ponta (a cabine no primeiro e no último; a passagem nos do
	 * meio) e as portas (portas: proposta do agente).
	 */
	static Ficha ficha(Linha l, long sementeDoTrem, int k, int n, Cena cena, int sv, int via) {
		long semente = Povoados.mistura(sementeDoTrem ^ (k + 1) * 0x7E3A_5EEDL);
		SplittableRandom q = new SplittableRandom(semente);
		Pinturas.Pintura p = Pinturas.doMetro(l.cor(), q);
		int ferrugem = Pinturas.ferrugemDoMetro(q);
		boolean contraOEntulho = cena == Cena.NO_DESABAMENTO && k == 0;
		double uv = q.nextDouble();
		int vidro = contraOEntulho ? (uv < 0.65 ? 2 : 1) : uv < 0.10 ? 0 : uv < 0.55 ? 1 : 2;
		int amassado = 0;
		double ua = q.nextDouble();
		boolean direita = q.nextBoolean();
		Amassado.Zona lado = direita ? Amassado.Zona.LADO_D : Amassado.Zona.LADO_E;
		if (contraOEntulho) {
			if (ua < 0.60) {
				amassado = Amassado.com(amassado, lado, q.nextBoolean() ? Amassado.PESADA_FRENTE : Amassado.PESADA_TRAS);
			}
			if (q.nextDouble() < 0.50) {
				amassado = Amassado.com(amassado, Amassado.Zona.TETO, Amassado.LEVE);
			}
		} else if (ua >= 0.70) {
			int forma = ua < 0.88 ? (q.nextBoolean() ? Amassado.leve(lado, q) : Amassado.raspada(q))
					: ua < 0.95 ? Amassado.leve(lado, q) : q.nextBoolean() ? Amassado.PESADA_FRENTE : Amassado.PESADA_TRAS;
			amassado = Amassado.com(amassado, lado, forma);
			if (ua >= 0.88 && ua < 0.95) {
				amassado = Amassado.com(amassado, Amassado.Zona.TETO, Amassado.LEVE);
			}
		}
		int extras = (k == 0 || k == n - 1) && n > 1 || n == 1 ? TIPO.bit("cabine") : TIPO.bit("testa");
		extras |= portas(l, cena, contraOEntulho, sv, via, q);
		return new Ficha(p.cor(), p.cor2(), ferrugem, vidro, TIPO.filtrar(amassado), extras, q.nextLong());
	}

	/** O estado de uma porta: a folha fechada, meio aberta, caída no piso, ou o vão aberto (a folha corrida ou levada). */
	public enum Porta {
		FECHADA, MEIA, CAIDA, ABERTA
	}

	/**
	 * As portas do vagão (os bits dos acessórios), porta a porta (proposta do agente): do lado da plataforma, na estação,
	 * abertas 48% (corridas ou levadas), meio abertas 20%, fechadas 25% e caídas 7%; do outro lado e no túnel, fechadas 78%, meio
	 * abertas 7%, caídas 6% e abertas 9%; o vagão da frente contra o entulho, fechadas 50%, meio 10%, caídas 20% e abertas 20%.
	 * As duas folhas da mesma porta não caem juntas (deitadas no piso, uma entraria na outra).
	 */
	static int portas(Linha l, Cena cena, boolean contraOEntulho, int sv, int via, SplittableRandom q) {
		// o lado da plataforma (na estação): a direita do vagão olha para ela?
		int plataforma = 0;
		if (cena == Cena.NA_ESTACAO) {
			double[] fr = direcao(l, sv);
			double[] dir = Trens.direita(fr);
			double[] u = lateral(l);
			// a plataforma da rasa fica do lado de fora da via; a ilha da funda, do lado de dentro
			double paraAPlataforma = l.classe() == Classe.RASA ? Math.signum(via) : -Math.signum(via);
			plataforma = (dir[0] * u[0] + dir[1] * u[1]) * paraAPlataforma > 0 ? 1 : -1;
		}
		int bits = 0;
		Porta[][] estados = new Porta[2][3];
		for (int lado = 0; lado < 2; lado++) {
			int sinal = lado == 0 ? -1 : 1;
			for (int i = 0; i < 3; i++) {
				double u = q.nextDouble();
				Porta p;
				if (contraOEntulho) {
					p = u < 0.50 ? Porta.FECHADA : u < 0.60 ? Porta.MEIA : u < 0.80 ? Porta.CAIDA : Porta.ABERTA;
				} else if (plataforma == sinal) {
					p = u < 0.48 ? Porta.ABERTA : u < 0.68 ? Porta.MEIA : u < 0.93 ? Porta.FECHADA : Porta.CAIDA;
				} else {
					p = u < 0.78 ? Porta.FECHADA : u < 0.85 ? Porta.MEIA : u < 0.91 ? Porta.CAIDA : Porta.ABERTA;
				}
				if (p == Porta.CAIDA && lado == 1 && estados[0][i] == Porta.CAIDA) {
					p = Porta.ABERTA;
				}
				estados[lado][i] = p;
				String nome = (lado == 0 ? "e" : "d") + i;
				bits |= switch (p) {
					case FECHADA -> TIPO.bit("porta_" + nome);
					case MEIA -> TIPO.bit("meia_" + nome);
					case CAIDA -> TIPO.bit("caida_" + nome);
					case ABERTA -> 0;
				};
			}
		}
		return bits;
	}

	/** O estado da porta i do lado ('e' ou 'd') pelos acessórios do vagão. */
	public static Porta porta(Carro c, char lado, int i) {
		int e = c.extras();
		String nome = "" + lado + i;
		if ((e & TIPO.bit("porta_" + nome)) != 0) {
			return Porta.FECHADA;
		}
		if ((e & TIPO.bit("meia_" + nome)) != 0) {
			return Porta.MEIA;
		}
		return (e & TIPO.bit("caida_" + nome)) != 0 ? Porta.CAIDA : Porta.ABERTA;
	}

	// ============================================================================================= o volume
	/** O retângulo do vagão no chão (Trens.Caixa) e a altura dele (do mais baixo ao mais alto das caixas da colisão, no mundo). */
	record Volume(Caixa caixa, double y0, double y1) {
		static Volume de(Carro c) {
			double y0 = Double.MAX_VALUE;
			double y1 = -Double.MAX_VALUE;
			for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
				for (int i = 0; i < 8; i++) {
					double[] w = Trens.noMundo(c, k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
					y0 = Math.min(y0, w[1]);
					y1 = Math.max(y1, w[1]);
				}
			}
			return new Volume(Trens.caixa(c), y0, y1);
		}

		/** Os dois se encostam, a menos de FOLGA (no chão e na altura: a rasa passa por cima da funda)? */
		boolean encosta(Volume o) {
			return this.y1 + FOLGA > o.y0 && o.y1 + FOLGA > this.y0 && this.caixa.cruza(o.caixa, FOLGA);
		}
	}

	// ================================================================================================= o vão
	/**
	 * O VÃO DO METRÔ: as colunas do plano (PlanoDoMetro.doChunk, o mesmo que o ObrasDoMetro escreve), por chunk, guardadas na conta
	 * da cidade; e a altura de verdade do que é sólido em cada bloco. Serve para conferir que o vagão não encosta em nada.
	 */
	static final class Vao {
		private final PlantaDoMetro m;
		private final Map<Long, Map<Long, Coluna>> chunks = new HashMap<>();

		Vao(PlantaDoMetro m) {
			this.m = m;
		}

		private static long chave(int a, int b) {
			return (long) a << 32 ^ (b & 0xFFFFFFFFL);
		}

		/** A coluna (x, z) do plano, ou null (o metrô não passa ali). */
		Coluna coluna(int x, int z) {
			int cx = Math.floorDiv(x, 16);
			int cz = Math.floorDiv(z, 16);
			Map<Long, Coluna> doChunk = this.chunks.computeIfAbsent(chave(cx, cz), k -> {
				Map<Long, Coluna> mapa = new HashMap<>();
				for (Coluna c : PlanoDoMetro.doChunk(this.m, cx * 16, cz * 16).colunas()) {
					mapa.put(chave(c.x(), c.z()), c);
				}
				return mapa;
			});
			return doChunk.get(chave(x, z));
		}

		/**
		 * O vagão cabe no vão: os pontos do volume dele (as caixas da colisão postas na pose, com a PELE em cima, de 1/4 em 1/4
		 * de bloco ao comprido e de lado e de 1/8 na altura, com as faces de fora) só ficam em bloco de ar do plano, ou afundam no
		 * máximo 'afunda' (blocos) na via (AFUNDA_NO_TRILHO), medidos até o topo da pilha dela. O ponto numa coluna fora do plano
		 * (a terra do mundo) não serve.
		 */
		boolean cabe(Carro c, double afunda) {
			Postura.Matriz mt = Postura.matriz(c);
			for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
				double alto = k[4] + PELE;
				int nx = Math.max(1, (int) Math.ceil((k[3] - k[0]) * 4));
				int ny = Math.max(1, (int) Math.ceil((alto - k[1]) * 8));
				int nz = Math.max(1, (int) Math.ceil((k[5] - k[2]) * 4));
				for (int i = 0; i <= nx; i++) {
					double mx = k[0] + 1e-4 + (k[3] - k[0] - 2e-4) * i / nx;
					for (int q = 0; q <= nz; q++) {
						double mz = k[2] + 1e-4 + (k[5] - k[2] - 2e-4) * q / nz;
						for (int j = 0; j <= ny; j++) {
							double my = k[1] + 1e-4 + (alto - k[1] - 2e-4) * j / ny;
							double[] w = mt.noMundo(mx, my, mz);
							if (!this.livre(c.x() + w[0], c.chao() + w[1], c.z() + w[2], afunda)) {
								return false;
							}
						}
					}
				}
			}
			return true;
		}

		/** O ponto (x, y, z) do mundo fica no ar do plano (ou afunda até 'afunda' no lastro e no trilho)? */
		private boolean livre(double x, double y, double z, double afunda) {
			int bx = (int) Math.floor(x);
			int by = (int) Math.floor(y);
			int bz = (int) Math.floor(z);
			Coluna col = this.coluna(bx, bz);
			if (col == null) {
				return false;
			}
			double[] s = solido(col, by);
			if (s == null || y < by + s[0] - 1e-9 || y > by + s[1] + 1e-9) {
				return true;
			}
			// o lastro e o trilho debaixo do vagão: ele pode afundar até 'afunda' abaixo do topo da via na coluna
			return s[2] == 1 && topoDaVia(col, by, s) - y <= afunda + 1e-9;
		}
	}

	/**
	 * O topo da via (y do mundo) na coluna, a partir do bloco y dela (s: o sólido dele, que é a via): o lastro cheio de baixo
	 * segue no bloco de cima quando ele também é a via, começando no pé (o trilho de qualquer nível, o lastro em camadas). ⛑
	 * 07/10/2026, a revisão: a trava media só até o topo do próprio bloco, e o ponto no lastro cheio debaixo do trilho de nível
	 * 0 ou 1 parecia raso (o vagão posto meio bloco abaixo, 8 px dentro da via, passava em cerca de metade dos 315 vagões no
	 * trilho do VagoesDoMetroTest).
	 */
	static double topoDaVia(Coluna col, int y, double[] s) {
		double topo = y + s[1];
		for (int k = y + 1; topo >= k - 1e-9; k++) {
			double[] acima = solido(col, k);
			if (acima == null || acima[2] != 1 || acima[0] > 1e-9) {
				break;
			}
			topo = k + acima[1];
		}
		return topo;
	}

	/**
	 * O que é sólido no bloco y da coluna do plano: {de, até (fração do bloco), 1 se é a via (o lastro, o trilho), 0 se não}, ou
	 * null (o ar). A última faixa que cobre o y vence (o ObrasDoMetro escreve na ordem); o LIMPAR_ACIMA abre o céu dali para
	 * cima; o y que nenhuma faixa cobre é a terra do mundo (cheio). A altura de cada um é a do bloco do jogo: o lastro em camadas,
	 * o trilho (o lastro, o dormente e o boleto), as lajes, a luminária velha (de 11 a 16 px) e a de teto (inteira, pendurada,
	 * caída); o resto, cheio.
	 */
	static double[] solido(Coluna col, int y) {
		Faixa ultima = null;
		boolean coberto = false;
		for (Faixa f : col.faixas()) {
			if (f.material() == PlanoDoMetro.Material.LIMPAR_ACIMA) {
				if (y >= f.y0()) {
					ultima = null;
					coberto = true;
				}
				continue;
			}
			if (y >= f.y0() && y <= f.y1()) {
				ultima = f;
				coberto = true;
			}
		}
		if (!coberto) {
			return new double[] {0, 1, 0};
		}
		if (ultima == null) {
			return null;
		}
		int v = ultima.v();
		return switch (ultima.material()) {
			case AR, LIMPAR_ACIMA -> null;
			case LASTRO -> new double[] {0, Math.max(1, Math.min(8, v)) / 8.0, 1};
			// a beira da via (08/10/2026): o lastro inclinado até o canto mais alto
			case LASTRO_INCLINADO -> new double[] {0, CantosDoLastro.topo(PlanoDoMetro.nivelDoInclinado(v), PlanoDoMetro.cantosDoInclinado(v)) / 16.0, 1};
			// a via contínua: o topo do lastro sobe de uma borda à outra; a conta usa a borda mais alta (o trilho de qualquer nível),
			// mais o trilho, o dormente ou nada (o só o lastro, 08/10/2026)
			case TRILHO -> new double[] {0, (GeometriaDoTrilho.nivelDaAltura(false, PlanoDoMetro.alturaDoTrilho(v))
					+ Math.abs(GeometriaDoTrilho.rampaDaAltura(false, PlanoDoMetro.alturaDoTrilho(v))) + PlanoDoMetro.acimaDoLastro(PlanoDoMetro.estadoDoTrilho(v)))
					/ 16.0, 1};
			case LAJE_DE_CALCADA, BORDA, LAJE_DE_CONCRETO, LAJE_DE_ENTULHO -> v == 1 ? new double[] {0.5, 1, 0} : v == 2 ? new double[] {0, 1, 0}
					: new double[] {0, 0.5, 0};
			case LUMINARIA -> new double[] {11 / 16.0, 1, 0};
			case LUMINARIA_DE_TETO -> switch (Math.min(2, v >> 1)) {
				case 0 -> new double[] {13 / 16.0, 1, 0};
				case 1 -> new double[] {7 / 16.0, 1, 0};
				default -> new double[] {0, 3 / 16.0, 0};
			};
			default -> new double[] {0, 1, 0};
		};
	}
}
