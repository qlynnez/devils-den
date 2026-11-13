package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.industria.Industrias.TipoDePlanta;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * OS INTERIORES DA INDÚSTRIA (a 3ª leva da decoração, 16/10/2026; as plantas do M4A5, docs/arquitetura/15-a-industria.md), sem o jogo: a
 * obra pronta de cada lote (Obra.Pronta, no quadro local u, y, v) vira um Volume (o piso, as paredes, as lajes, o telhado, o vidro), e a
 * mesma conta dos cômodos e das receitas da cidade (Comodos, Interiores) mobilia o que tem teto:
 * <ul>
 * <li>a ENTRADA: o escritório (de 2 a 3 andares) e o REFEITÓRIO (o prédio de 1 andar: o cômodo do térreo de 6 a 80 células); a guarita
 * (pequena demais) fica vazia;</li>
 * <li>os LOTES: os galpões (o simples do preenchimento e do armazém, o de dente de serra da metalúrgica) viram o GALPÃO (as prateleiras
 * porta-pallet, as bancadas, os tambores); a casa de comando da subestação, o escritório. O cômodo redondo (o silo, o tanque: menos de 85%
 * da caixa dele) e o pequeno (menos de 12) ficam vazios.</li>
 * </ul>
 * Os móveis voltam no quadro do MUNDO (girados pela colocada). Nada de dois blocos (o Arranjo não sabe a divisa de chunk da obra girada).
 * Não muda as Ruínas: só lê a obra.
 */
public final class InterioresDaIndustria {
	/** O sal da indústria (o sorteio próprio, à parte do da cidade). */
	static final long SAL = 0x1D0_57A1AL;
	/** A altura do Volume (o escritório de 3 andares e o teto a até 12 do último piso cabem). */
	static final int ALTURA = 26;

	private InterioresDaIndustria() {
	}

	/** O que a obra é (a entrada do distrito, ou um lote de planta). */
	public enum DeQue {
		ENTRADA, LOTE, SUBESTACAO,
		/** O lote da METALÚRGICA (a decoração parte 3, a frente 1F, 18/10/2026: o galpão pela planta): o galpão dela é a USINAGEM. */
		METALURGICA,
		/**
		 * Os lotes da QUÍMICA, dos SILOS e do ARMAZÉM (a 3I, 05/11/2026): o galpão de hoje, igual ao LOTE nas receitas (o GALPÃO); a 3I os
		 * separa para a carga da esteira (a bombona do envase, o saco do ensacamento, a caixa do armazém) e os EPIs (não no armazém).
		 */
		QUIMICA, SILOS, ARMAZEM
	}

	/**
	 * O quê de um lote do tipo. Desde a decoração parte 3 (o galpão pela planta, 18/10/2026), a metalúrgica é a USINAGEM; a química e os silos
	 * continuam o GALPÃO de hoje até as máquinas deles (o envase, onda 3; o ensacamento, onda 4); o armazém fica o galpão. Desde a 3I
	 * (05/11/2026), cada um com o seu quê (o mesmo GALPÃO: as receitas e as digitais iguais).
	 */
	public static DeQue deQue(TipoDePlanta tipo) {
		return switch (tipo) {
			case SUBESTACAO -> DeQue.SUBESTACAO;
			case METALURGICA -> DeQue.METALURGICA;
			case QUIMICA -> DeQue.QUIMICA;
			case SILOS -> DeQue.SILOS;
			case ARMAZEM -> DeQue.ARMAZEM;
		};
	}

	/** A obra como Volume (no quadro local: x = u, z = v): o y 0 sólido é o PISO; o concreto nos y múltiplos de 4, a LAJE; o resto pelo jeito. */
	public static Volume volume(Obra.Pronta o) {
		Volume v = new Volume(o.lu(), ALTURA, o.lv());
		for (int u = 0; u < o.lu(); u++) {
			for (int w = 0; w < o.lv(); w++) {
				for (int y = 0; y < ALTURA; y++) {
					v.por(u, y, w, Peca.AR);
				}
				short[] c = o.coluna(u, w);
				if (c == null) {
					continue;
				}
				for (int i = 0; i < c.length; i += 2) {
					int y = c[i];
					if (y < 0 || y >= ALTURA) {
						continue;
					}
					v.por(u, y, w, peca(o.em(u, y, w), y));
				}
			}
		}
		return v;
	}

	/** A peça do Volume para o material da obra no y dado. */
	static Peca peca(Material m, int y) {
		if (!m.solido()) {
			return Peca.AR;
		}
		if (y == 0) {
			return Peca.PISO;
		}
		return switch (m) {
			case CONCRETO, CONCRETO_RACHADO, LAJE_CONCRETO -> y % 4 == 0 ? Peca.LAJE : Peca.CONCRETO;
			case REBOCO, REBOCO_RACHADO, TIJOLO -> Peca.PAREDE;
			case CHAPA, CONTEINER, CONTEINER_PORTA -> Peca.CHAPA;
			case TELHA, ESCADA_TELHA, LAJE_TELHA -> Peca.TELHADO;
			case ENTULHO, LAJE_ENTULHO -> Peca.ENTULHO;
			case VIDRO -> Peca.VIDRO_X;
			case VIDRO_QUEBRADO -> Peca.VIDRO_QUEBRADO_X;
			case PORTAO -> Peca.PORTAO;
			case ALAMBRADO, GRADE, GRADE_DE_PISO -> Peca.ALAMBRADO;
			case VIGA -> Peca.VIGA_X;
			case ESCADA_CONCRETO -> Peca.ESCADA_N;
			case TAMBOR -> Peca.TAMBOR;
			case PNEUS -> Peca.PNEUS;
			default -> Peca.CONCRETO;
		};
	}

	/** O ambiente de cada cômodo da obra. */
	static Ambiente[] ambientes(DeQue de, List<Comodo> comodos) {
		Ambiente[] a = new Ambiente[comodos.size()];
		for (int k = 0; k < a.length; k++) {
			Comodo c = comodos.get(k);
			int n = c.tamanho();
			a[k] = switch (de) {
				case ENTRADA -> n < 6 ? Ambiente.NENHUM : c.y == 1 && n <= 80 ? Ambiente.REFEITORIO : Ambiente.ESCRITORIO_DA_INDUSTRIA;
				case SUBESTACAO -> n < 6 ? Ambiente.NENHUM : Ambiente.ESCRITORIO_DA_INDUSTRIA;
				case LOTE, QUIMICA, SILOS, ARMAZEM -> n < 12 || !retangular(c) ? Ambiente.NENHUM : Ambiente.GALPAO;
				case METALURGICA -> n < 12 || !retangular(c) ? Ambiente.NENHUM : Ambiente.USINAGEM;
			};
		}
		return a;
	}

	/**
	 * O cômodo enche 85% ou mais da caixa dele (o galpão, não o silo redondo)? Desde a 4ª leva (16/10/2026), o que está cercado por ele dos
	 * quatro lados (a máquina, o pilar, o entulho do telhado caído, o tanque dentro do pavilhão) conta como dele: o galpão da metalúrgica,
	 * cheio de máquinas, ficava vazio. O canto de fora do silo redondo não é cercado: o silo continua vazio.
	 */
	static boolean retangular(Comodo c) {
		int x0 = Integer.MAX_VALUE;
		int x1 = Integer.MIN_VALUE;
		int z0 = Integer.MAX_VALUE;
		int z1 = Integer.MIN_VALUE;
		for (int i : c.celulas) {
			x0 = Math.min(x0, i % c.largura);
			x1 = Math.max(x1, i % c.largura);
			z0 = Math.min(z0, i / c.largura);
			z1 = Math.max(z1, i / c.largura);
		}
		int cheias = 0;
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				cheias += c.contem(x, z) || dentro(c, x, z) ? 1 : 0;
			}
		}
		return cheias >= 0.85 * (x1 - x0 + 1) * (z1 - z0 + 1);
	}

	/** A célula tem o cômodo nos quatro rumos, a até 8 (a máquina no meio do galpão, e não o canto de fora do silo)? */
	private static boolean dentro(Comodo c, int x, int z) {
		boolean[] achou = new boolean[4];
		for (int k = 0; k < 4; k++) {
			for (int p = 1; p <= 8 && !achou[k]; p++) {
				achou[k] = c.contem(x + p * Comodos.DX[k], z + p * Comodos.DZ[k]);
			}
		}
		return achou[0] && achou[2] && achou[1] && achou[3];
	}

	/**
	 * Os móveis da obra no quadro LOCAL (x = u, y, z = v), pelo quê e pela semente. A metalúrgica (a decoração parte 3) pelo mesmo caminho,
	 * com a densidade do galpão na usinagem (de 25 a 50% do piso: o Arranjo a toma pelo ambiente) e a variante do torno; as outras obras,
	 * a conta de antes, igual (a prova no InterioresDaIndustriaTest).
	 */
	public static List<Interiores.Movel> local(Obra.Pronta o, DeQue de, long semente, double estado) {
		return local(o, de, semente, estado, false);
	}

	/**
	 * O mesmo, com o TURNO INTERROMPIDO da 3I (o distrito escolhe o lote: Industria3I.loteDoTurno) ou sem. Desde a 3I (05/11/2026), o
	 * pós-passe dela depois das receitas (Industria3I.posPasse: só troca no lugar e acrescenta; na regra de antes, nada).
	 */
	public static List<Interiores.Movel> local(Obra.Pronta o, DeQue de, long semente, double estado, boolean turno) {
		Volume v = volume(o);
		List<Comodo> comodos = Comodos.de(v);
		Ambiente[] ambientes = ambientes(de, comodos);
		List<Interiores.Movel> antes = receitas(comodos, ambientes, de, semente, estado);
		if (!RegraDa3I.ativa()) {
			return antes;
		}
		// a 4A (06/11/2026): o vestiário e o laboratório refeitos (os outros cômodos não andam) e o contexto do pós-passe; na regra de antes, null
		Industria4A.Contexto ctx = Industria4A.contexto(o, de, semente, comodos, ambientes);
		List<Interiores.Movel> depois = Industria3I.posPasse(de, semente, estado, v, comodos, ambientes,
				Industria4A.refazer(ctx, ambientes, comodos, antes, semente, estado), turno, ctx);
		// a onda 4 (a frente 4D, 13/11/2026): o carrinho do bandejão no refeitório da entrada, no fim da lista (a entrada não tem turno)
		return de == DeQue.ENTRADA ? Interiores4D.naIndustria(semente, estado, v, comodos, ctx != null ? ctx.ambientes() : ambientes, depois) : depois;
	}

	/** Os DE PAREDE da 3I numa obra (o relógio de ponto, as placas de segurança), no quadro local; na regra de antes, nenhum. */
	static List<Industria3I.NaParede> daParede(Obra.Pronta o, DeQue de, long semente, double estado) {
		if (!RegraDa3I.ativa()) {
			return List.of();
		}
		Volume v = volume(o);
		List<Comodo> comodos = Comodos.de(v);
		Ambiente[] ambientes = ambientes(de, comodos);
		return Industria3I.daParede(de, semente, estado, v, comodos, ambientes, local(o, de, semente, estado));
	}

	/** As receitas da obra (a conta de antes da 3I, igual: a prova no InterioresDaIndustriaTest). */
	private static List<Interiores.Movel> receitas(List<Comodo> comodos, Ambiente[] ambientes, DeQue de, long semente, double estado) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(semente ^ SAL));
		if (de != DeQue.METALURGICA) {
			return Interiores.mobiliarComodos(comodos, ambientes, r, estado, false, Predio.Frente.NORTE, 0, 0, 0, true);
		}
		List<Interiores.Movel> saida = new ArrayList<>();
		for (int k = 0; k < comodos.size(); k++) {
			Comodo c = comodos.get(k);
			Ambiente a = ambientes[k];
			Interiores.Arranjo arr = new Interiores.Arranjo(c, estado, false, r, Predio.Frente.NORTE, a == Ambiente.USINAGEM ? Ambiente.GALPAO : a);
			arr.semDuplo = true;
			Interiores.mobiliar(arr, a);
			for (int i : c.celulas) {
				if (arr.ocupa[i] != null) {
					saida.add(new Interiores.Movel(i % c.largura, c.y, i / c.largura, arr.ocupa[i], arr.rumo[i], arr.estado[i], arr.pes[i], arr.variante[i]));
				}
			}
		}
		return saida;
	}

	/** A obra por dentro no quadro local: os cômodos, o ambiente final de cada um (com o da 4A), os móveis e os de parede. */
	public record PorDentro(List<Comodo> comodos, Ambiente[] ambientes, List<Interiores.Movel> moveis, List<Industria3I.NaParede> daParede) {
	}

	/**
	 * A OBRA POR DENTRO, CÔMODO A CÔMODO (o medidor; a autoauditoria final da decoração parte 3, 13/11/2026: o censo conta a fração de cada
	 * item pelos cômodos do ambiente dele, e a obra não publicava os cômodos): as mesmas contas do noMundo e do daParedeNoMundo, no quadro local.
	 */
	public static PorDentro porDentro(Colocada c, DeQue de, double estado, boolean turno) {
		long semente = Povoados.mistura(((long) c.x0() << 32) ^ (c.z0() & 0xFFFFFFFFL) ^ (long) c.y0() * 0x9E3779B97F4A7C15L);
		Obra.Pronta o = c.obra();
		List<Comodo> comodos = Comodos.de(volume(o));
		Ambiente[] ambientes = ambientes(de, comodos);
		if (RegraDa3I.ativa()) {
			Industria4A.Contexto ctx = Industria4A.contexto(o, de, semente, comodos, ambientes);
			if (ctx != null) {
				ambientes = ctx.ambientes();
			}
		}
		return new PorDentro(comodos, ambientes, local(o, de, semente, estado, turno), daParede(o, de, semente, estado));
	}

	/** Os móveis da obra colocada, no quadro do MUNDO (o y do chão da colocada mais o y local; o rumo girado pela frente dela). */
	public static List<Interiores.Movel> noMundo(Colocada c, DeQue de, double estado) {
		return noMundo(c, de, estado, false);
	}

	/** O mesmo, com o turno interrompido da 3I ou sem. */
	public static List<Interiores.Movel> noMundo(Colocada c, DeQue de, double estado, boolean turno) {
		long semente = Povoados.mistura(((long) c.x0() << 32) ^ (c.z0() & 0xFFFFFFFFL) ^ (long) c.y0() * 0x9E3779B97F4A7C15L);
		List<Interiores.Movel> saida = new ArrayList<>();
		for (Interiores.Movel m : local(c.obra(), de, semente, estado, turno)) {
			double[] p = c.mundo(m.x() + 0.5, m.z() + 0.5);
			saida.add(new Interiores.Movel((int) Math.floor(p[0]), c.y0() + m.y(), (int) Math.floor(p[1]), m.mobilia(), c.rumo(m.rumo()), m.estado(),
					m.pes(), m.variante()));
		}
		return saida;
	}

	// ===================================================================== a decoração parte 3 (a frente 1F, 18/10/2026): o galpão pela planta
	/**
	 * Os ambientes de cada móvel novo da indústria (o Interiores.ONDE_DA_PARTE_3): o torno só na USINAGEM nesta onda (o da MECÂNICA grande
	 * da cidade pede o pós-passe do Interiores, da 1D: fica para a costura).
	 */
	static final java.util.Map<Mobilia, java.util.Set<Ambiente>> ONDE = java.util.Map.of(Mobilia.TORNO_MECANICO, java.util.EnumSet.of(Ambiente.USINAGEM));
	/** A chance da fileira de tornos na usinagem (o que define a sala: até 80%; a ficha IN 2, "em ~60% delas"). */
	static final double FILEIRA_DE_TORNOS = 0.8;

	/** A receita da USINAGEM (o galpão pela planta), chamada pelo Interiores.mobiliar. */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
		if (amb == Ambiente.USINAGEM) {
			usinagem(a, n);
		}
	}

	/**
	 * A USINAGEM (a metalúrgica por dentro; as fichas IN 1 e IN 2): as FILEIRAS de tornos parados (2 a 5, ponta com ponta, com o vão de 1
	 * entre eles e o corredor do operador na frente; 1 a 3 fileiras pelo tamanho) e, em ~30% da receita, o FUNDO do galpão de hoje (a
	 * porta-pallet na parede, a bancada, o quadro elétrico, o armário, os tambores nos cantos, os capacetes, os engradados, as caixas); o
	 * cavaco no chão é a variante do torno. O lote destruído tem menos (a densidade) e mais gastos (o estado).
	 */
	private static void usinagem(Interiores.Arranjo a, int n) {
		if (n < 12) {
			a.corrida(Mobilia.BANCADA_DE_FERRAMENTAS, 1);
			return;
		}
		if (a.r.nextDouble() < FILEIRA_DE_TORNOS) {
			for (int k = Math.max(1, Math.min(12, n / 150)); k > 0; k--) {
				tornos(a, 2 + a.r.nextInt(4));
			}
		}
		// o fundo do galpão de hoje: nas paredes e, no galpão grande, solto perto das máquinas (o meio não fica vazio)
		for (int k = 1 + Math.min(5, n / 150); k > 0; k--) {
			a.corrida(Mobilia.PRATELEIRA_PORTA_PALLET, 2 + a.r.nextInt(4));
		}
		a.corrida(Mobilia.BANCADA_DE_FERRAMENTAS, 1 + a.r.nextInt(3));
		a.corrida(Mobilia.QUADRO_ELETRICO, 1 + a.r.nextInt(2));
		a.corrida(Mobilia.ARMARIO_DE_ACO, 1 + a.r.nextInt(2));
		for (int k = 2 + a.r.nextInt(3); k > 0; k--) {
			a.canto(Mobilia.TAMBOR);
		}
		for (int k = Math.min(12, n / 150); k > 0; k--) {
			a.solto(Mobilia.BANCADA_DE_FERRAMENTAS);
		}
		for (int k = 1 + Math.min(8, n / 150); k > 0; k--) {
			a.solto(Mobilia.CARRINHO_DE_FERRAMENTAS);
		}
		for (int k = Math.min(12, n / 120); k > 0; k--) {
			a.solto(Mobilia.TAMBOR);
		}
		if (a.r.nextDouble() < 0.5) {
			a.corrida(Mobilia.CAPACETES_NO_GANCHO, 1);
		}
		for (int k = 1 + Math.min(8, n / 200); k > 0; k--) {
			a.solto(a.r.nextBoolean() ? Mobilia.ENGRADADOS : Mobilia.CAIXA_DE_PAPELAO);
		}
		for (int k = 1 + Math.min(3, n / 300); k > 0; k--) {
			a.solto(Mobilia.LIXO_ESPALHADO);
		}
	}

	/**
	 * Uma FILEIRA de até 'quantos' tornos ponta com ponta (o comprido do torno no eixo da fileira, de 2 em 2: o vão de 1 entre eles), todos
	 * virados para o mesmo lado (o do operador), com as 2 células da frente livres (o corredor); longe da parede. A variante de cada um (a
	 * cor, a bandeja, a peça presa, o cavaco: lab/decoracao3_fora.py) pelo mesmo sorteio. Devolve quantos pôs.
	 */
	static int tornos(Interiores.Arranjo a, int quantos) {
		int[] celulas = a.c.celulas;
		for (int tentativa = 0; tentativa < 12; tentativa++) {
			int i = celulas[a.r.nextInt(celulas.length)];
			int x = i % a.w;
			int z = i / a.w;
			int frente = a.r.nextInt(4);
			int lado = (frente + 1) & 3;
			int postos = 0;
			for (int k = 0; k < quantos; k++) {
				int tx = x + 2 * k * Comodos.DX[lado];
				int tz = z + 2 * k * Comodos.DZ[lado];
				if (!a.c.contem(tx, tz) || a.c.paredes[tz * a.w + tx] != 0 || !a.livre(tx + Comodos.DX[frente], tz + Comodos.DZ[frente])
						|| !a.livre(tx + 2 * Comodos.DX[frente], tz + 2 * Comodos.DZ[frente]) || !a.por(tx, tz, Mobilia.TORNO_MECANICO, frente)) {
					break;
				}
				a.variante[tz * a.w + tx] = varianteDoTorno(a.r.nextDouble(), a.estadoDoPredio);
				// o corredor do operador fica livre (nada se põe nas 2 da frente)
				for (int d = 1; d <= 2; d++) {
					a.c.reservada[(tz + d * Comodos.DZ[frente]) * a.w + tx + d * Comodos.DX[frente]] = true;
				}
				postos++;
			}
			if (postos > 0) {
				return postos;
			}
		}
		return 0;
	}

	/**
	 * A variante do torno (o lab/decoracao3_fora.py): 0 o verde-máquina inteiro (20%), 1 o cinza-azulado (15%), 2 sem a manivela com a
	 * bandeja cheia (15%), 3 desmontado (10%), 4 a peça presa, cinza (25%), 5 o cavaco no chão (15%): o verde 60%, o cinza 40%. O lote
	 * destruído (o estado abaixo de 0,45) puxa para o gasto e o desmontado.
	 */
	static int varianteDoTorno(double u, double estado) {
		if (estado < 0.45) {
			u = 0.35 + 0.5 * u;
		}
		return u < 0.20 ? 0 : u < 0.35 ? 1 : u < 0.50 ? 2 : u < 0.60 ? 3 : u < 0.85 ? 4 : 5;
	}

	/**
	 * O RETOQUE do torno no mundo (chamado pelo InterioresDaBase.construir, o gancho da 1F no Mobiliar): o Mobiliar.industria põe o móvel
	 * sem a variante (a 0); aqui, no mesmo chunk, cada torno da usinagem posto ganha a variante dele (a mesma conta: o Mobiliar.daObra). Só
	 * troca o torno que está lá (o bloco do torno); diz se trocou algum.
	 */
	static boolean retocar(net.minecraft.world.level.WorldGenLevel level, int x0, int z0) {
		com.devilsden.ruinas.industria.IndustriasDoMundo mundo = com.devilsden.ruinas.industria.IndustriasDoMundo.de(level.getLevel());
		net.minecraft.core.BlockPos.MutableBlockPos pos = new net.minecraft.core.BlockPos.MutableBlockPos();
		boolean fez = false;
		for (com.devilsden.ruinas.industria.PlantaDaIndustria p : mundo.perto(x0, z0, x0 + 15, z0 + 15, 0)) {
			for (com.devilsden.ruinas.industria.PlantaDaIndustria.LoteNoMundo l : p.lotes()) {
				if (deQue(l.tipo()) != DeQue.METALURGICA) {
					continue;
				}
				int[] r = l.colocada().retangulo();
				if (r[0] > x0 + 15 || r[2] < x0 || r[1] > z0 + 15 || r[3] < z0) {
					continue;
				}
				for (Interiores.Movel m : Mobiliar.daObra(l.colocada(), DeQue.METALURGICA, l.estado())) {
					if (m.variante() == 0 || m.x() < x0 || m.x() > x0 + 15 || m.z() < z0 || m.z() > z0 + 15) {
						continue;
					}
					net.minecraft.world.level.block.state.BlockState s = level.getBlockState(pos.set(m.x(), m.y(), m.z()));
					if (s.getBlock() == BlocosDaDecoracao.bloco(m.mobilia()) && s.hasProperty(com.devilsden.decoracao.bloco.BlocoMovelComVariante.VARIANTE)) {
						level.setBlock(pos, s.setValue(com.devilsden.decoracao.bloco.BlocoMovelComVariante.VARIANTE, m.variante()), 2);
						fez = true;
					}
				}
			}
		}
		return fez;
	}
}
