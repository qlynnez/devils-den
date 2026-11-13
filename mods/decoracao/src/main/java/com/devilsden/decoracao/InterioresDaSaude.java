package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;

import com.devilsden.carros.Carga;
import com.devilsden.carros.Carro;
import com.devilsden.carros.NaFrente;
import com.devilsden.carros.NoHospital;
import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * A SAÚDE DA FRENTE 2S (a decoração parte 3, a onda 2, 30/10/2026; a lista §3.4; as fichas SA 4, 7, 8, 13, 14, 15, 19, 24, 26, 36, 37 e 39):
 * <ul>
 * <li>OS SETORES DO HOSPITAL (◆, setores_do_hospital): a regra que dá a cada sala o seu setor, promovida no pós-passe como a área de
 * serviço da 1D (o Interiores.ambientes não muda: a digital das receitas fica a de hoje). No térreo, as 2 salas mais perto da recepção são a
 * TRIAGEM; depois, pela ordem (a ponta do saguão ou a do fundo, pelo dado do hospital), o LABORATORIO (50% dos hospitais), a
 * FARMACIA_INTERNA (60%) e 2 a 4 CONSULTORIOS. Em cada andar de cima, o cômodo grande (o corredor, o hall da escada e as 2 primeiras salas,
 * que o desenho emenda) é o CORREDOR_DO_HOSPITAL; no 1º andar, o CENTRO_CIRURGICO (nos hospitais de 4 andares ou mais; em metade dos de 3)
 * e a UTI (1 a 3 salas perto dele); 15% das salas de cima viram CONSULTORIO; o resto, a ENFERMARIA de hoje. O destruído: só onde o cômodo
 * sobrou. O RAIO_X, a LAVANDERIA_HOSPITALAR e o NECROTERIO nascem na onda 4 (a lista).</li>
 * <li>OS ITENS NOVOS, depois de tudo (o pós-passe da 2S, com o sorteio próprio de cada cômodo: os de antes não andam): a régua de gases na
 * cabeceira das camas, a cortina de trilho (a base 1), os remédios espalhados, a faixa-guia do piso dos corredores, o carrinho da limpeza.</li>
 * <li>AS CENAS (raras, no máximo uma por prédio, o SAL_CENAS com as chaves da 2S): a FARMÁCIA SAQUEADA e o CORREDOR LOTADO.</li>
 * <li>O SOCORRO NA MARQUISE ("+2S"): na mancha SOCORRO que a 2C deixou atrás da ambulância do hospital, a maca de rodas (de pé ou tombada)
 * e o cilindro de oxigênio tombado.</li>
 * </ul>
 * Tudo só com a RegraDa2S ativa. Os números são proposta do agente, para o dono julgar nas fotos.
 */
public final class InterioresDaSaude {
	/** O sal da 2S (o sorteio próprio de cada cômodo e os dados do hospital; único no SaisTest). */
	static final long SAL = 0x5A0D_E2A5_0000_2005L;
	/** As chaves das cenas da 2S no SAL_CENAS (as da 1D vão de 0xD3C0_0001 a 0003). */
	static final long CHAVE_FARMACIA_SAQUEADA = 0xD3C0_0004L;
	static final long CHAVE_CORREDOR_LOTADO = 0xD3C0_0005L;
	/** As chaves dos sorteios da 2S num cômodo (a receita do setor; o pós-passe; a cena). */
	static final long CHAVE_DA_RECEITA = 0x2501L;
	static final long CHAVE_DO_POS_PASSE = 0x2502L;
	static final long CHAVE_DA_CENA = 0x2503L;
	/**
	 * O QUE DEFINE O CÔMODO em DEFINE dos cômodos (a autoauditoria final da decoração parte 3, 13/11/2026: a regra do raro, "até 80% só o que
	 * define o cômodo"; o molde da 4S, Saude4S.DEFINE): a mesa cirúrgica estava em todo centro cirúrgico (33 de 33 na amostra cheia do
	 * medidor), as bancadas em todo laboratório (14 de 14) e a maca de exame em 92,5% dos consultórios. A mesa e as bancadas sorteiam por um
	 * dado do cômodo à parte do sorteio dele (CHAVE_DO_TETO, CHAVE_DA_BANCADA): o resto do sorteio de quem fica com elas não anda.
	 */
	static final double DEFINE = 0.78;
	/** A régua de gases na UTI (o que não define o cômodo, até 60%: estava em 82%, a chance era por leito): a UTI sorteia antes, à parte. */
	static final double REGUA_NA_UTI = 0.55;
	static final long CHAVE_DO_TETO = 0x2504L;
	static final long CHAVE_DA_REGUA = 0x2505L;
	static final long CHAVE_DA_BANCADA = 0x2506L;

	/** Um dado do cômodo à parte do sorteio dele (o lugar do prédio e a chave do cômodo). */
	static double dadoDoComodo(Interiores.Arranjo a, long chave) {
		return Interiores.dado(Povoados.mistura(((long) a.mundoX << 32) ^ (a.mundoZ & 0xFFFFFFFFL)), SAL, chave ^ Interiores.chaveDoComodo(a.c));
	}

	/** Os setores (os ambientes que a regra promove). */
	public static final Set<Ambiente> SETORES = EnumSet.of(Ambiente.CORREDOR_DO_HOSPITAL, Ambiente.TRIAGEM, Ambiente.CONSULTORIO,
			Ambiente.LABORATORIO, Ambiente.FARMACIA_INTERNA, Ambiente.CENTRO_CIRURGICO, Ambiente.UTI);

	/**
	 * Os ambientes de cada móvel da 2S nos prédios (a complementaridade: o teste da frente reprova o móvel fora da lista dele; o
	 * Interiores.ONDE_DA_PARTE_3 junta esta tabela à das outras famílias). A maca de rodas (o desenho é da 1D) também no corredor e na
	 * triagem: é a do corredor_lotado.
	 */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.ofEntries(
			Map.entry(Mobilia.CARRO_DE_LIMPEZA, EnumSet.of(Ambiente.CORREDOR_DO_HOSPITAL, Ambiente.RECEPCAO)),
			Map.entry(Mobilia.REGUA_DE_GASES, EnumSet.of(Ambiente.ENFERMARIA, Ambiente.UTI, Ambiente.TRIAGEM, Ambiente.CENTRO_CIRURGICO)),
			Map.entry(Mobilia.CORTINA_DE_TRILHO, EnumSet.of(Ambiente.ENFERMARIA, Ambiente.UTI, Ambiente.TRIAGEM, Ambiente.CONSULTORIO)),
			Map.entry(Mobilia.MACA_DE_EXAME, EnumSet.of(Ambiente.CONSULTORIO, Ambiente.TRIAGEM)),
			Map.entry(Mobilia.BANCADA_DE_LABORATORIO, EnumSet.of(Ambiente.LABORATORIO, Ambiente.FARMACIA_INTERNA)),
			Map.entry(Mobilia.CAPELA_DE_EXAUSTAO, EnumSet.of(Ambiente.LABORATORIO)),
			Map.entry(Mobilia.MESA_CIRURGICA, EnumSet.of(Ambiente.CENTRO_CIRURGICO)),
			Map.entry(Mobilia.FOCO_CIRURGICO, EnumSet.of(Ambiente.CENTRO_CIRURGICO)),
			Map.entry(Mobilia.REMEDIOS_ESPALHADOS, EnumSet.of(Ambiente.FARMACIA, Ambiente.FARMACIA_INTERNA, Ambiente.ENFERMARIA)),
			Map.entry(Mobilia.FAIXA_GUIA_NO_PISO, EnumSet.of(Ambiente.CORREDOR_DO_HOSPITAL, Ambiente.RECEPCAO)),
			Map.entry(Mobilia.MACA, EnumSet.of(Ambiente.CORREDOR_DO_HOSPITAL, Ambiente.TRIAGEM)));

	/** As peças do teto que o mundo escreve em bloco inteiro (a face de baixo firme: o que pendura no teto só vai debaixo delas). */
	static final Set<Peca> TETO_FIRME = EnumSet.of(Peca.PISO, Peca.LAJE, Peca.LAJE_VIGA_X, Peca.LAJE_VIGA_Z, Peca.PAREDE, Peca.PAREDE_GASTA,
			Peca.PILAR, Peca.CONCRETO);

	// ---------------------------------------------------------------------------------------- as chances (proposta do agente)
	static final double LABORATORIO = 0.5;
	static final double FARMACIA_INTERNA = 0.6;
	static final double CENTRO_NO_DE_3_ANDARES = 0.5;
	static final double CONSULTORIO_EM_CIMA = 0.15;
	static final double FAIXA = 0.4;
	static final double CARRINHO_NO_CORREDOR = 0.25;
	static final double CARRINHO_NA_RECEPCAO = 0.26;
	static final double REMEDIOS_NA_FARMACIA = 0.3;
	static final double REMEDIOS_NA_INTERNA = 0.4;
	static final double REMEDIOS_NA_ENFERMARIA = 0.25;
	static final double CORTINA_NA_ENFERMARIA = 0.3;
	static final double CORTINA_NA_UTI = 0.5;
	static final double CORTINA_NA_TRIAGEM = 0.4;
	static final double CORTINA_NO_CONSULTORIO = 0.6;
	/**
	 * A FARMÁCIA SAQUEADA por salão de farmácia de 12 ou mais (o térreo) e por farmácia interna (⛑ 30/10/2026, a medida: com a metade da
	 * chance na interna, 0 em 200 hospitais).
	 */
	public static final double FARMACIA_SAQUEADA = 0.05;
	/** O CORREDOR LOTADO por corredor de cima (~3 por hospital: ~8% dos hospitais); a triagem do térreo, por recepção. */
	public static final double CORREDOR_LOTADO = 0.028;
	public static final double TRIAGEM_LOTADA = 0.012;

	private InterioresDaSaude() {
	}

	/** O sorteio da 2S num cômodo (a chave diz qual: a receita, o pós-passe, a cena). */
	static SplittableRandom sorteio(long semente, Comodo c, long chave) {
		return new SplittableRandom(Povoados.mistura(semente ^ SAL ^ chave * 0x2545_F491_4F6C_DD1DL ^ Interiores.chaveDoComodo(c) * 0x9E3779B97F4A7C15L));
	}

	// ================================================================================================= a regra dos setores

	/**
	 * Os SETORES de cada cômodo do hospital (na ordem do Interiores.comodos), a partir dos ambientes de base (a recepção e os quartos): conta
	 * pura, o mesmo em qualquer ordem dos chunks (o dev e o teste a leem). Fora do hospital, ou na regra de antes, os de base.
	 */
	public static Ambiente[] setoresDe(Predio p, List<Comodo> comodos, Ambiente[] base) {
		Ambiente[] a = base.clone();
		if (!RegraDa2S.ativa() || p.tipo() != Predio.Tipo.HOSPITAL) {
			return a;
		}
		long semente = p.semente();
		boolean doFundo = Interiores.dado(semente, SAL, 0x5E70_0001L) < 0.5;
		Map<Integer, List<Integer>> porAndar = new TreeMap<>();
		int recepcao = -1;
		for (int k = 0; k < comodos.size(); k++) {
			if (base[k] == Ambiente.RECEPCAO) {
				recepcao = k;
			}
			if (base[k] == Ambiente.ENFERMARIA) {
				porAndar.computeIfAbsent((comodos.get(k).y - 1) / Predio.ALTURA_DO_ANDAR, y -> new ArrayList<>()).add(k);
			}
		}
		for (Map.Entry<Integer, List<Integer>> e : porAndar.entrySet()) {
			int andar = e.getKey();
			List<Integer> salas = new ArrayList<>();
			for (int k : e.getValue()) {
				if (comodos.get(k).tamanho() >= 6) {
					salas.add(k);
				}
			}
			if (salas.isEmpty()) {
				continue;
			}
			if (andar == 0) {
				terreo(semente, comodos, salas, recepcao, doFundo, a);
			} else {
				deCima(p, semente, comodos, salas, andar, a);
			}
		}
		return a;
	}

	/** O térreo: a triagem perto da recepção; depois, pela ordem do hospital, o laboratório, a farmácia interna e os consultórios. */
	private static void terreo(long semente, List<Comodo> comodos, List<Integer> salas, int recepcao, boolean doFundo, Ambiente[] a) {
		List<Integer> ordem = new ArrayList<>(salas);
		if (recepcao >= 0) {
			Comodo r = comodos.get(recepcao);
			ordem.sort(Comparator.comparingInt((Integer k) -> Comodos.distancia(r, comodos.get(k))).thenComparingInt(k -> k));
		}
		int i = 0;
		// a triagem: as 2 salas mais perto da recepção (1, no térreo de menos de 5 salas: o resto dos setores precisa de lugar)
		int triagens = ordem.size() >= 5 ? 2 : 1;
		for (int t = 0; t < triagens && i < ordem.size() && recepcao >= 0; t++, i++) {
			a[ordem.get(i)] = Ambiente.TRIAGEM;
		}
		List<Integer> resto = new ArrayList<>(ordem.subList(i, ordem.size()));
		if (doFundo) {
			java.util.Collections.reverse(resto);
		}
		int j = 0;
		if (j < resto.size() && Interiores.dado(semente, SAL, 0x1AB0_0001L) < LABORATORIO) {
			a[resto.get(j++)] = Ambiente.LABORATORIO;
		}
		if (j < resto.size() && Interiores.dado(semente, SAL, 0xFA2A_0001L) < FARMACIA_INTERNA) {
			a[resto.get(j++)] = Ambiente.FARMACIA_INTERNA;
		}
		int consultorios = 2 + (int) (Interiores.dado(semente, SAL, 0xC025_0001L) * 3);
		for (int k = 0; k < consultorios && j < resto.size(); k++) {
			a[resto.get(j++)] = Ambiente.CONSULTORIO;
		}
	}

	/** Um andar de cima: o corredor (o cômodo grande); no 1º, o centro cirúrgico e a UTI; 15% das salas, o consultório. */
	private static void deCima(Predio p, long semente, List<Comodo> comodos, List<Integer> salas, int andar, Ambiente[] a) {
		int corredor = -1;
		for (int k : salas) {
			if (comodos.get(k).tamanho() >= 30 && (corredor < 0 || comodos.get(k).tamanho() > comodos.get(corredor).tamanho())) {
				corredor = k;
			}
		}
		if (corredor >= 0) {
			a[corredor] = Ambiente.CORREDOR_DO_HOSPITAL;
		}
		List<Integer> quartos = new ArrayList<>(salas);
		quartos.remove(Integer.valueOf(corredor));
		if (andar == 1 && (p.andares() >= 4 || p.andares() == 3 && Interiores.dado(semente, SAL, 0xCC00_0001L) < CENTRO_NO_DE_3_ANDARES)) {
			int centro = -1;
			for (int k : quartos) {
				if (comodos.get(k).tamanho() >= 9 && (centro < 0 || comodos.get(k).tamanho() > comodos.get(centro).tamanho())) {
					centro = k;
				}
			}
			if (centro >= 0) {
				a[centro] = Ambiente.CENTRO_CIRURGICO;
				Comodo c = comodos.get(centro);
				List<Integer> perto = new ArrayList<>(quartos);
				perto.remove(Integer.valueOf(centro));
				perto.sort(Comparator.comparingInt((Integer k) -> Comodos.distancia(c, comodos.get(k))).thenComparingInt(k -> k));
				int utis = 1 + (int) (Interiores.dado(semente, SAL, 0x0710_0001L) * 3);
				for (int k = 0; k < utis && k < perto.size(); k++) {
					a[perto.get(k)] = Ambiente.UTI;
				}
			}
		}
		for (int k : quartos) {
			if (a[k] == Ambiente.ENFERMARIA && Interiores.dado(semente, SAL, 0xC025_1000L ^ Interiores.chaveDoComodo(comodos.get(k))) < CONSULTORIO_EM_CIMA) {
				a[k] = Ambiente.CONSULTORIO;
			}
		}
	}

	/**
	 * Promove os setores (o gancho no Interiores.parteDois, logo depois da área de serviço da 1D): a sala de cada setor é refeita com a receita
	 * dele e o sorteio da 2S (as outras salas não andam).
	 */
	static void setores(Predio p, List<Comodo> comodos, Ambiente[] base, Interiores.Sala[] salas) {
		Ambiente[] setor = setoresDe(p, comodos, base);
		for (int k = 0; k < comodos.size(); k++) {
			if (setor[k] == base[k] || salas[k] == null) {
				continue;
			}
			Comodo c = comodos.get(k);
			Interiores.Arranjo a = new Interiores.Arranjo(c, p.estado(), false, sorteio(p.semente(), c, CHAVE_DA_RECEITA), p.frente(), setor[k]);
			a.mundoX = p.x0();
			a.mundoZ = p.z0();
			Interiores.mobiliar(a, setor[k]);
			salas[k] = new Interiores.Sala(a, p, salas[k].v, setor[k]);
		}
	}

	// ================================================================================================= as receitas dos setores

	/** A receita do setor (chamada pelo Interiores.mobiliar). */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
		switch (amb) {
			case CORREDOR_DO_HOSPITAL -> corredor(a, n);
			case TRIAGEM -> triagem(a, n);
			case CONSULTORIO -> consultorio(a, n);
			case LABORATORIO -> laboratorio(a, n);
			case FARMACIA_INTERNA -> farmaciaInterna(a, n);
			case CENTRO_CIRURGICO -> centroCirurgico(a, n);
			case UTI -> uti(a, n);
			default -> {
			}
		}
	}

	/**
	 * O CORREDOR de cima: o posto de enfermagem (o balcão com a giratória), a espera curta, a maca encostada, a cadeira de rodas largada, o
	 * soro e o cilindro soltos, a papelada. O meio fica livre (o caminho do Arranjo).
	 */
	private static void corredor(Interiores.Arranjo a, int n) {
		a.corridaComCadeiras(Mobilia.BALCAO, 2 + a.r.nextInt(2), Mobilia.CADEIRA_GIRATORIA, 0.8);
		// a espera curta: as cadeiras em fila na parede (a parte 2 as troca pela longarina, como na recepção)
		a.corrida(Mobilia.CADEIRA_DE_ESPERA, 3 + a.r.nextInt(2));
		if (a.r.nextDouble() < 0.6) {
			a.corrida(Mobilia.MACA, 1 + a.r.nextInt(2));
		}
		if (a.r.nextDouble() < 0.5) {
			a.corrida(Mobilia.CADEIRA_DE_RODAS, 1 + a.r.nextInt(2));
		}
		if (a.r.nextDouble() < 0.4) {
			a.corrida(Mobilia.SUPORTE_DE_SORO, 1);
		}
		if (a.r.nextDouble() < 0.3) {
			a.canto(Mobilia.CILINDRO_DE_OXIGENIO);
		}
		if (a.r.nextDouble() < 0.4) {
			a.canto(Mobilia.VASO_DE_PLANTA_SECA);
		}
		for (int k = n / 30; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
	}

	/** A TRIAGEM (a sala de emergência): a maca de exame com a escadinha, a cama com o soro, a maca de rodas, o carrinho, o biombo. */
	private static void triagem(Interiores.Arranjo a, int n) {
		if (a.r.nextDouble() < 0.5) {
			macaDeExame(a, 0.6);
		}
		a.camas(Mobilia.CAMA_HOSPITALAR, 1);
		if (a.r.nextDouble() < 0.6) {
			a.corrida(Mobilia.MACA, 1);
		}
		a.corrida(Mobilia.CARRINHO_DE_EMERGENCIA, 1);
		if (a.r.nextDouble() < 0.5) {
			a.solto(Mobilia.BIOMBO);
		}
		a.canto(Mobilia.CILINDRO_DE_OXIGENIO);
		if (a.r.nextDouble() < 0.4) {
			a.solto(Mobilia.CADEIRA_DE_RODAS);
		}
		if (a.r.nextDouble() < 0.5) {
			a.corrida(Mobilia.ARMARIO_DE_REMEDIOS, 1);
		}
		if (n >= 16 && a.r.nextDouble() < 0.5) {
			a.solto(Mobilia.MONITOR_HOSPITALAR);
		}
	}

	/** O CONSULTÓRIO: a maca de exame (o que o define) com a escadinha, a mesa do médico com a giratória, a cadeira do paciente. */
	private static void consultorio(Interiores.Arranjo a, int n) {
		// a autoauditoria final (13/11/2026): a maca em DEFINE (era 0,9: 92,5% dos consultórios); o mesmo dado
		if (a.r.nextDouble() < (RegraDaAutoauditoria.ativa() ? DEFINE : 0.9)) {
			macaDeExame(a, 0.6);
		}
		if (a.corridaComCadeiras(Mobilia.MESA_DE_ESCRITORIO, 1, Mobilia.CADEIRA_GIRATORIA, 0.9) > 0 && a.r.nextDouble() < 0.7) {
			a.solto(Mobilia.CADEIRA_DE_ESPERA);
		}
		if (a.r.nextDouble() < 0.5) {
			a.corrida(Mobilia.ARMARIO_DE_REMEDIOS, 1);
		}
		if (a.r.nextDouble() < 0.4) {
			a.corrida(Mobilia.ARQUIVO_DE_ACO, 1);
		}
		if (a.r.nextDouble() < 0.3) {
			a.solto(Mobilia.BIOMBO);
		}
		if (a.r.nextDouble() < 0.2) {
			a.canto(Mobilia.VASO_DE_PLANTA_SECA);
		}
		for (int k = n / 20; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
	}

	/** A maca de exame encostada pelo comprido (a variante pelo papel) e, ao pé dela, a escadinha (a variante 4; tombada, a 5). */
	private static void macaDeExame(Interiores.Arranjo a, double escadinha) {
		int[] e = a.corrida(Mobilia.MACA_DE_EXAME, 1);
		if (e == null) {
			return;
		}
		double u = a.r.nextDouble();
		a.variante[e[1] * a.w + e[0]] = u < 0.55 ? 0 : u < 0.75 ? 1 : u < 0.88 ? 2 : 3;
		if (a.r.nextDouble() < escadinha) {
			// ao pé: a célula vizinha na mesma parede, de um lado ou do outro
			for (int lado : new int[] {(e[2] + 1) & 3, (e[2] + 3) & 3}) {
				int x = e[0] + Comodos.DX[lado];
				int z = e[1] + Comodos.DZ[lado];
				if (a.por(x, z, Mobilia.MACA_DE_EXAME, e[2])) {
					a.variante[z * a.w + x] = a.r.nextDouble() < 0.8 ? 4 : 5;
					break;
				}
			}
		}
	}

	/** O LABORATÓRIO: a corrida de bancadas numa ou em duas paredes (o que o define), a capela, as giratórias, o armário, os cacos. */
	private static void laboratorio(Interiores.Arranjo a, int n) {
		// a autoauditoria final (13/11/2026): as bancadas (o que define o laboratório) em DEFINE dos laboratórios, pelo dado do cômodo à parte
		// (estavam em todos: 14 de 14 na amostra cheia); os sorteios de sempre andam igual (o do laboratório com as bancadas não muda)
		boolean comBancadas = !RegraDaAutoauditoria.ativa() || dadoDoComodo(a, CHAVE_DA_BANCADA) < DEFINE;
		int quantas = 2 + a.r.nextInt(3);
		if (comBancadas) {
			bancadas(a, quantas);
		}
		if (n >= 15 && a.r.nextDouble() < 0.5) {
			int mais = 2 + a.r.nextInt(2);
			if (comBancadas) {
				bancadas(a, mais);
			}
		}
		if (a.r.nextDouble() < 0.6) {
			int[] e = a.corrida(Mobilia.CAPELA_DE_EXAUSTAO, 1);
			if (e != null) {
				double u = a.r.nextDouble();
				a.variante[e[1] * a.w + e[0]] = u < 0.5 ? 0 : u < 0.8 ? 1 : 2;
			}
		}
		if (a.r.nextDouble() < 0.4) {
			a.corrida(Mobilia.ARMARIO_DE_REMEDIOS, 1);
		}
		if (a.r.nextDouble() < 0.3) {
			a.solto(Mobilia.CACOS_DE_VIDRO);
		}
	}

	/** Uma corrida de bancadas de laboratório, cada tampo com a variante dele (o microscópio, os tubos, a vidraria, a balança...). */
	private static void bancadas(Interiores.Arranjo a, int quantas) {
		if (a.corridaComCadeiras(Mobilia.BANCADA_DE_LABORATORIO, quantas, Mobilia.CADEIRA_GIRATORIA, 0.35) == 0) {
			return;
		}
		for (int[] e : a.daCorrida) {
			double u = a.r.nextDouble();
			a.variante[e[1] * a.w + e[0]] = u < 0.25 ? 0 : u < 0.5 ? 1 : u < 0.7 ? 2 : u < 0.8 ? 3 : u < 0.9 ? 4 : 5;
		}
	}

	/** A FARMÁCIA INTERNA: as prateleiras de remédio nas paredes, o armário, a bancada (30%), o balcão de entrega, as caixas. */
	private static void farmaciaInterna(Interiores.Arranjo a, int n) {
		// a bancada antes das prateleiras (senão as paredes enchem e ela não cabe)
		if (a.r.nextDouble() < 0.35) {
			int[] e = a.corrida(Mobilia.BANCADA_DE_LABORATORIO, 1);
			if (e != null) {
				a.variante[e[1] * a.w + e[0]] = a.r.nextBoolean() ? 2 : 3;
			}
		}
		for (int k = 2 + n / 20; k > 0; k--) {
			a.corrida(Mobilia.PRATELEIRA_DE_REMEDIOS, 2 + a.r.nextInt(3));
		}
		a.corrida(Mobilia.ARMARIO_DE_REMEDIOS, 1 + a.r.nextInt(2));
		if (n >= 12 && a.r.nextDouble() < 0.5) {
			a.balcao(2, 2, Mobilia.BALCAO, Mobilia.BALCAO, false);
		}
		if (a.r.nextDouble() < 0.5) {
			a.solto(Mobilia.CAIXA_DE_PAPELAO);
		}
		if (a.r.nextDouble() < 0.3) {
			a.solto(Mobilia.CADEIRA_GIRATORIA);
		}
	}

	/** O CENTRO CIRÚRGICO: a mesa cirúrgica no meio (o foco vem no pós-passe, no teto em cima dela), o carrinho, o monitor, o soro, o cilindro. */
	private static void centroCirurgico(Interiores.Arranjo a, int n) {
		// a autoauditoria final (13/11/2026): a mesa em DEFINE dos centros cirúrgicos (era em todos), pelo dado do cômodo à parte
		if ((!RegraDaAutoauditoria.ativa() || dadoDoComodo(a, CHAVE_DO_TETO) < DEFINE) && !a.duploSolto(Mobilia.MESA_CIRURGICA)) {
			a.duploNaParede(Mobilia.MESA_CIRURGICA);
		}
		a.corrida(Mobilia.CARRINHO_DE_EMERGENCIA, 1);
		a.corrida(Mobilia.MONITOR_HOSPITALAR, 1 + a.r.nextInt(2));
		a.solto(Mobilia.SUPORTE_DE_SORO);
		a.canto(Mobilia.CILINDRO_DE_OXIGENIO);
		if (a.r.nextDouble() < 0.5) {
			a.corrida(Mobilia.ARMARIO_DE_REMEDIOS, 1);
		}
		if (a.r.nextDouble() < 0.3) {
			a.solto(Mobilia.BIOMBO);
		}
	}

	/** A UTI: as camas (uma a cada 6 células) com o soro e o monitor, o carrinho, os cilindros, o armário. */
	private static void uti(Interiores.Arranjo a, int n) {
		a.camas(Mobilia.CAMA_HOSPITALAR, Math.max(1, n / 6));
		a.corrida(Mobilia.CARRINHO_DE_EMERGENCIA, 1);
		for (int k = 1 + a.r.nextInt(2); k > 0; k--) {
			a.canto(Mobilia.CILINDRO_DE_OXIGENIO);
		}
		if (a.r.nextDouble() < 0.6) {
			a.corrida(Mobilia.ARMARIO_DE_REMEDIOS, 1);
		}
		if (a.r.nextDouble() < 0.5) {
			a.solto(Mobilia.MONITOR_HOSPITALAR);
		}
	}

	// ================================================================================================= o pós-passe da 2S

	/**
	 * O pós-passe da 2S no cômodo (depois do da 1D, com o sorteio da 2S): a régua de gases na cabeceira das camas, a cortina de trilho, o foco
	 * em cima da mesa cirúrgica, os remédios espalhados e o carrinho da limpeza; a cena, se é a deste cômodo.
	 */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Cena cena) {
		if (!RegraDa2S.ativa()) {
			return;
		}
		Interiores.Arranjo q = new Interiores.Arranjo(s.a, sorteio(p.semente(), s.c, CHAVE_DO_POS_PASSE));
		Ambiente am = s.ambiente;
		if (cena == Interiores.Cena.FARMACIA_SAQUEADA) {
			farmaciaSaqueada(s, new Interiores.Arranjo(s.a, sorteio(p.semente(), s.c, CHAVE_DA_CENA)));
		} else if (cena == Interiores.Cena.CORREDOR_LOTADO) {
			corredorLotado(s, new Interiores.Arranjo(s.a, sorteio(p.semente(), s.c, CHAVE_DA_CENA)));
		}
		reguas(s, q);
		cortinas(s, q);
		if (am == Ambiente.CENTRO_CIRURGICO) {
			foco(s, q);
		}
		double remedios = switch (am) {
			case FARMACIA -> REMEDIOS_NA_FARMACIA;
			case FARMACIA_INTERNA -> REMEDIOS_NA_INTERNA;
			case ENFERMARIA -> REMEDIOS_NA_ENFERMARIA;
			default -> 0;
		};
		if (cena != Interiores.Cena.FARMACIA_SAQUEADA && s.c.tamanho() >= 6 && q.r.nextDouble() < remedios) {
			for (int k = 1 + q.r.nextInt(2); k > 0; k--) {
				remedio(s, q);
			}
		}
		double carrinho = am == Ambiente.CORREDOR_DO_HOSPITAL ? CARRINHO_NO_CORREDOR : am == Ambiente.RECEPCAO ? CARRINHO_NA_RECEPCAO : 0;
		if (q.r.nextDouble() < carrinho) {
			carrinhoDaLimpeza(s, q);
		}
	}

	/** A RÉGUA DE GASES na parede da cabeceira de cada cama (a chance do setor), com a variante pelo estado do prédio. */
	private static void reguas(Interiores.Sala s, Interiores.Arranjo q) {
		double chance = switch (s.ambiente) {
			case ENFERMARIA -> 0.4;
			case UTI -> 0.9;
			case TRIAGEM -> 0.6;
			case CENTRO_CIRURGICO -> 0.6;
			default -> 0;
		};
		if (chance == 0) {
			return;
		}
		// a autoauditoria final (13/11/2026): a UTI sorteia antes, à parte, se tem a régua (a chance por leito dava a régua em 82% das UTIs: o
		// que não define o cômodo vai até 60%); a que tem segue a de sempre, leito a leito
		if (s.ambiente == Ambiente.UTI && RegraDaAutoauditoria.ativa() && dadoDoComodo(s.a, CHAVE_DA_REGUA) >= REGUA_NA_UTI) {
			return;
		}
		boolean alguma = false;
		for (int i : s.onde(Mobilia.CAMA_HOSPITALAR)) {
			if (s.a.pes[i] || q.r.nextDouble() >= chance) {
				continue;
			}
			alguma |= s.naParedeEm(i, Mobilia.REGUA_DE_GASES, s.a.rumo[i], varianteDaRegua(q), q);
		}
		// o centro cirúrgico (sem cama): uma régua numa parede qualquer, perto da mesa
		if (s.ambiente == Ambiente.CENTRO_CIRURGICO && !alguma && q.r.nextDouble() < chance) {
			s.naParedeDaParteTres(Mobilia.REGUA_DE_GASES, q, varianteDaRegua(q));
		}
	}

	private static int varianteDaRegua(Interiores.Arranjo q) {
		double u = q.r.nextDouble() * (0.6 + 0.4 * q.estadoDoPredio);
		return u < 0.08 ? 4 : u < 0.16 ? 3 : u < 0.28 ? 2 : u < 0.45 ? 1 : 0;
	}

	/**
	 * A CORTINA DE TRILHO (a base 1): ao lado das camas (a cortina corre ao longo da cama, nas células livres do lado dela), ou, no
	 * consultório, na frente da maca de exame; só no pé-direito de 3. A cor é a do cômodo; a meio aberta, a caída e a só do trilho, às vezes.
	 */
	private static void cortinas(Interiores.Sala s, Interiores.Arranjo q) {
		double chance = switch (s.ambiente) {
			case ENFERMARIA -> s.onde(Mobilia.CAMA_HOSPITALAR).size() >= 4 ? CORTINA_NA_ENFERMARIA : 0;
			case UTI -> CORTINA_NA_UTI;
			case TRIAGEM -> CORTINA_NA_TRIAGEM;
			case CONSULTORIO -> CORTINA_NO_CONSULTORIO;
			default -> 0;
		};
		if (chance == 0 || q.r.nextDouble() >= chance) {
			return;
		}
		double uc = q.r.nextDouble();
		int cor = uc < 0.4 ? 0 : uc < 0.75 ? 1 : 2;
		List<Integer> perto = new ArrayList<>(s.onde(Mobilia.CAMA_HOSPITALAR));
		perto.addAll(s.onde(Mobilia.MACA_DE_EXAME));
		int postas = 0;
		for (int i : perto) {
			if (postas >= 4) {
				break;
			}
			int rumo = s.a.rumo[i];
			for (int lado : new int[] {(rumo + 1) & 3, (rumo + 3) & 3}) {
				int x = i % s.w + Comodos.DX[lado];
				int z = i / s.w + Comodos.DZ[lado];
				if (!s.c.contem(x, z)) {
					continue;
				}
				double u = q.r.nextDouble();
				int variante = u < 0.15 ? 3 : u < 0.25 ? 4 : u < 0.33 ? 5 : cor;
				// o pano no lado da célula que dá para a cama: a frente virada para ela
				if (s.noTeto(z * s.w + x, Mobilia.CORTINA_DE_TRILHO, (lado + 2) & 3, variante, q)) {
					postas++;
					break;
				}
			}
		}
	}

	/** O FOCO CIRÚRGICO no teto, em cima da cabeceira da mesa cirúrgica (1 ou 2 cúpulas; torto às vezes; caído no chão, o tombado). */
	private static void foco(Interiores.Sala s, Interiores.Arranjo q) {
		for (int i : s.onde(Mobilia.MESA_CIRURGICA)) {
			if (s.a.pes[i]) {
				continue;
			}
			double u = q.r.nextDouble() * (0.5 + 0.5 * q.estadoDoPredio);
			if (u < 0.12) {
				// o foco caído no chão, ao pé da mesa (o tombado)
				int rumo = s.a.rumo[i];
				for (int lado : new int[] {(rumo + 1) & 3, (rumo + 3) & 3}) {
					int x = i % s.w + Comodos.DX[lado];
					int z = i / s.w + Comodos.DZ[lado];
					if (q.por(x, z, Mobilia.FOCO_CIRURGICO, q.r.nextInt(4))) {
						s.a.estado[z * s.w + x] = Mobilia.Estado.TOMBADO;
						return;
					}
				}
			}
			int variante = u < 0.25 ? 2 : u < 0.35 ? 3 : q.r.nextDouble() < 0.55 ? 0 : 1;
			if (!s.noTeto(i, Mobilia.FOCO_CIRURGICO, s.a.rumo[i], variante, q)) {
				// a cabeceira com algo no teto (o buraco, a viga): a célula dos pés
				int px = i % s.w + Comodos.DX[s.a.rumo[i]];
				int pz = i / s.w + Comodos.DZ[s.a.rumo[i]];
				if (s.c.contem(px, pz)) {
					s.noTeto(pz * s.w + px, Mobilia.FOCO_CIRURGICO, s.a.rumo[i], variante, q);
				}
			}
			return;
		}
	}

	/** Uns REMÉDIOS ESPALHADOS: o rastro na frente de uma prateleira de remédios (ou do armário), ou o monte solto. */
	private static boolean remedio(Interiores.Sala s, Interiores.Arranjo q) {
		List<Integer> prateleiras = new ArrayList<>(s.onde(Mobilia.PRATELEIRA_DE_REMEDIOS));
		prateleiras.addAll(s.onde(Mobilia.ARMARIO_DE_REMEDIOS));
		if (!prateleiras.isEmpty() && q.r.nextDouble() < 0.6) {
			int i = prateleiras.get(q.r.nextInt(prateleiras.size()));
			int f = s.a.rumo[i];
			int x = i % s.w + Comodos.DX[f];
			int z = i / s.w + Comodos.DZ[f];
			// o rastro sai da prateleira: a frente do rastro (a beira de onde ele sai) virada para ela
			if (q.por(x, z, Mobilia.REMEDIOS_ESPALHADOS, (f + 2) & 3)) {
				s.a.variante[z * s.w + x] = 1;
				return true;
			}
		}
		for (int t = 0; t < 8; t++) {
			int i = s.c.celulas[q.r.nextInt(s.c.celulas.length)];
			if (q.por(i % s.w, i / s.w, Mobilia.REMEDIOS_ESPALHADOS, q.r.nextInt(4))) {
				double u = q.r.nextDouble();
				s.a.variante[i] = u < 0.45 ? 0 : u < 0.75 ? 3 : 2;
				return true;
			}
		}
		return false;
	}

	/** O CARRINHO DA LIMPEZA encostado (completo ou sem o esfregão) e, em 40%, a placa de piso de pé ao lado; às vezes a placa caída sozinha. */
	private static void carrinhoDaLimpeza(Interiores.Sala s, Interiores.Arranjo q) {
		if (q.r.nextDouble() < 0.15) {
			if (q.solto(Mobilia.CARRO_DE_LIMPEZA)) {
				marcarVariante(s, Mobilia.CARRO_DE_LIMPEZA, 3);
			}
			return;
		}
		int[] e = q.corrida(Mobilia.CARRO_DE_LIMPEZA, 1);
		if (e == null) {
			return;
		}
		s.a.variante[e[1] * s.w + e[0]] = q.r.nextDouble() < 0.6 ? 0 : 1;
		if (q.r.nextDouble() < 0.4) {
			int f = e[2];
			int x = e[0] + Comodos.DX[f];
			int z = e[1] + Comodos.DZ[f];
			if (q.por(x, z, Mobilia.CARRO_DE_LIMPEZA, f)) {
				s.a.variante[z * s.w + x] = 2;
				if (s.a.estado[z * s.w + x] == Mobilia.Estado.TOMBADO) {
					s.a.estado[z * s.w + x] = Mobilia.Estado.GASTO;
				}
			}
		}
	}

	/** A variante do último móvel 'm' posto sem variante no cômodo (o solto: o Arranjo não diz onde pôs). */
	private static void marcarVariante(Interiores.Sala s, Mobilia m, int variante) {
		for (int i : s.c.celulas) {
			if (s.a.ocupa[i] == m && s.a.variante[i] == 0) {
				s.a.variante[i] = variante;
				return;
			}
		}
	}

	// ================================================================================================= a faixa-guia (o hospital inteiro)

	/**
	 * A FAIXA-GUIA do piso, depois de tudo (o hospital inteiro): em FAIXA dos hospitais, nos trechos de corredor de 2 de largo (as duas células
	 * entre as paredes) do corredor de cima e da recepção, a faixa na beira de uma célula, virada para a outra (a linha no meio do corredor);
	 * com duas cores (metade dos hospitais), a outra célula também; a seta na ponta de cada trecho. A entrada (o vão da porta) fica sem
	 * (reservada: o tráfego gastou).
	 */
	static void faixas(Predio p, List<Comodo> comodos, Interiores.Sala[] salas) {
		if (!RegraDa2S.ativa() || p.tipo() != Predio.Tipo.HOSPITAL || Interiores.dado(p.semente(), SAL, 0xFA1A_0001L) >= FAIXA) {
			return;
		}
		int cor = (int) (Interiores.dado(p.semente(), SAL, 0xFA1A_0002L) * 3);
		boolean duas = Interiores.dado(p.semente(), SAL, 0xFA1A_0003L) < 0.5;
		for (int k = 0; k < salas.length; k++) {
			Interiores.Sala s = salas[k];
			if (s == null || s.ambiente != Ambiente.CORREDOR_DO_HOSPITAL && s.ambiente != Ambiente.RECEPCAO) {
				continue;
			}
			SplittableRandom r = sorteio(p.semente(), s.c, 0xFA1AL);
			Interiores.Arranjo q = new Interiores.Arranjo(s.a, r);
			for (int i : s.c.celulas) {
				int x = i % s.w;
				int z = i / s.w;
				for (int lado = 0; lado < 4; lado++) {
					int outro = (lado + 2) & 3;
					int jx = x + Comodos.DX[outro];
					int jz = z + Comodos.DZ[outro];
					// o corredor de 2: a parede deste lado em i, a do outro lado na vizinha j (e só os dois entre elas)
					if ((s.c.paredes[i] & (1 << lado)) == 0 || !s.c.contem(jx, jz) || (s.c.paredes[jz * s.w + jx] & (1 << outro)) == 0) {
						continue;
					}
					// a frente da faixa (a beira dela) virada para a vizinha; a seta na ponta do trecho
					int ao = (outro + 1) & 3;
					int ax = x + Comodos.DX[ao];
					int az = z + Comodos.DZ[ao];
					boolean ponta = !s.c.contem(ax, az) || (s.c.paredes[az * s.w + ax] & (1 << lado)) == 0;
					if (q.por(x, z, Mobilia.FAIXA_GUIA_NO_PISO, outro)) {
						s.a.variante[i] = cor + (ponta ? 3 : 0);
						s.a.estado[i] = q.r.nextDouble() < 0.35 + 0.4 * (1 - q.estadoDoPredio) ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO;
					}
					if (duas && q.por(jx, jz, Mobilia.FAIXA_GUIA_NO_PISO, lado)) {
						int j = jz * s.w + jx;
						s.a.variante[j] = (cor + 1) % 3;
						s.a.estado[j] = q.r.nextDouble() < 0.35 + 0.4 * (1 - q.estadoDoPredio) ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO;
					}
				}
			}
		}
	}

	// ================================================================================================= as cenas

	/**
	 * A CENA DA 2S do cômodo, ou null (depois das cenas da 1D: os dados delas não mudam; no máximo uma por prédio): a farmácia saqueada no
	 * salão da farmácia (e na farmácia interna, a metade), o corredor lotado num corredor de cima (e a triagem lotada na recepção).
	 */
	static Interiores.Cena cena(long semente, Comodo c, Interiores.Sala s) {
		if (!RegraDa2S.ativa()) {
			return null;
		}
		int n = c.tamanho();
		if ((s.ambiente == Ambiente.FARMACIA && c.y == 1 || s.ambiente == Ambiente.FARMACIA_INTERNA) && n >= 12
				&& Interiores.dadoDaCena(semente, CHAVE_FARMACIA_SAQUEADA, c) < FARMACIA_SAQUEADA) {
			return Interiores.Cena.FARMACIA_SAQUEADA;
		}
		if (s.ambiente == Ambiente.CORREDOR_DO_HOSPITAL && Interiores.dadoDaCena(semente, CHAVE_CORREDOR_LOTADO, c) < CORREDOR_LOTADO
				|| s.ambiente == Ambiente.RECEPCAO && n >= 30 && Interiores.dadoDaCena(semente, CHAVE_CORREDOR_LOTADO, c) < TRIAGEM_LOTADA) {
			return Interiores.Cena.CORREDOR_LOTADO;
		}
		return null;
	}

	/**
	 * A FARMÁCIA SAQUEADA (a cena rara): 40% das prateleiras de remédio com um andar caído e 30% tombadas, a gôndola baixa e a balança
	 * tombadas, o armário de remédios aberto e vazio, as cestas no chão e os remédios espalhados em 30 a 50% do chão livre; na ARROMBADA (25%),
	 * os cacos da vitrine no chão por dentro (o vidro é das Ruínas: fica); na MEIO SAQUEADA (15%), só uma parede.
	 */
	static void farmaciaSaqueada(Interiores.Sala s, Interiores.Arranjo q) {
		SplittableRandom r = q.r;
		double u = r.nextDouble();
		boolean arrombada = u < 0.25;
		boolean meio = u >= 0.25 && u < 0.40;
		int parede = r.nextInt(4);
		for (int i : s.c.celulas) {
			Mobilia m = s.emprestada[i] ? null : s.a.ocupa[i];
			if (m == null) {
				continue;
			}
			if (meio && (s.c.paredes[i] & (1 << parede)) == 0) {
				continue;
			}
			if (m == Mobilia.PRATELEIRA_DE_REMEDIOS) {
				double v = r.nextDouble();
				if (v < 0.3) {
					s.a.estado[i] = Mobilia.Estado.TOMBADO;
				} else if (v < 0.7) {
					s.a.variante[i] = 1 + r.nextInt(3);
				}
			} else if (m == Mobilia.GONDOLA || m == Mobilia.BALANCA_DE_FARMACIA || m == Mobilia.CADEIRA_DE_ESPERA) {
				if (m.tomba && r.nextDouble() < 0.7) {
					s.a.estado[i] = Mobilia.Estado.TOMBADO;
				}
			} else if (m == Mobilia.ARMARIO_DE_REMEDIOS) {
				s.a.estado[i] = Mobilia.Estado.ABERTO;
			}
		}
		double fracao = (meio ? 0.15 : 0.3) + 0.2 * r.nextDouble();
		for (int i : s.c.celulas) {
			if (q.livre(i % s.w, i / s.w) && r.nextDouble() < fracao) {
				if (q.por(i % s.w, i / s.w, Mobilia.REMEDIOS_ESPALHADOS, r.nextInt(4))) {
					double v = r.nextDouble();
					s.a.variante[i] = v < 0.5 ? 0 : v < 0.8 ? 3 : 2;
				}
			}
		}
		for (int k = 1 + r.nextInt(2); k > 0; k--) {
			q.solto(Mobilia.CESTA);
		}
		if (arrombada) {
			for (int i : s.c.celulas) {
				if (s.c.vidros[i] != 0 && r.nextDouble() < 0.5) {
					q.por(i % s.w, i / s.w, Mobilia.CACOS_DE_VIDRO, r.nextInt(4));
				}
			}
		}
	}

	/**
	 * O CORREDOR LOTADO (a cena rara): o corredor de um andar com os leitos encostados nas paredes (a maca de rodas no corredor de 2, numa
	 * parede só; a cama hospitalar no hall, onde cabe), cada um com o soro ou o monitor, os biombos entre eles (metade), as cadeiras de rodas
	 * soltas, a papelada; o meio fica livre (o caminho). Na recepção, a triagem lotada (as macas e as camas em fileira).
	 */
	static void corredorLotado(Interiores.Sala s, Interiores.Arranjo q) {
		SplittableRandom r = q.r;
		boolean biombos = r.nextDouble() < 0.5;
		int n = s.c.tamanho();
		q.camas(Mobilia.CAMA_HOSPITALAR, Math.max(2, n / 14));
		for (int k = Math.max(3, n / 9); k > 0; k--) {
			int[] e = q.corrida(Mobilia.MACA, 1);
			if (e == null) {
				break;
			}
			if (r.nextDouble() < 0.6) {
				q.aoLado(e, r.nextBoolean() ? Mobilia.SUPORTE_DE_SORO : Mobilia.MONITOR_HOSPITALAR);
			}
			if (biombos && r.nextDouble() < 0.5) {
				q.aoLado(e, Mobilia.BIOMBO);
			}
		}
		for (int k = 1 + r.nextInt(2); k > 0; k--) {
			q.solto(Mobilia.CADEIRA_DE_RODAS);
		}
		for (int k = 1 + n / 25; k > 0; k--) {
			q.solto(Mobilia.PAPELADA);
		}
	}

	// ================================================================================================= o socorro na marquise (+2S)

	/**
	 * O SOCORRO (o "+2S" da linha socorro_na_marquise, a mancha SOCORRO que a 2C deixou atrás da ambulância do hospital): a maca de rodas no
	 * meio da mancha, de pé (60%) ou tombada, e o cilindro de oxigênio do outro lado da bolsa de resgate da 2C, tombado (70%); em 25%, só a
	 * bolsa e o cilindro (a maca não ficou). O y é o do chão da ambulância (a conta da 2C); o Mobiliar confere o mundo (a face firme embaixo, a
	 * até 1 acima). Conta pura, pelos hospitais perto do chunk. Fora da 2S, nada (a mancha fica como a da bagagem).
	 */
	public static List<Interiores.Movel> socorrosPerto(Rodovias rodovias, int x0, int z0) {
		List<Interiores.Movel> saida = new ArrayList<>();
		if (!RegraDa2S.ativa()) {
			return saida;
		}
		for (Planta planta : rodovias.plantasPerto(x0, z0, x0 + 15, z0 + 15)) {
			for (Predio p : planta.predios()) {
				if (p.tipo() != Predio.Tipo.HOSPITAL || !p.encosta(x0, z0, x0 + 15, z0 + 15, 16)) {
					continue;
				}
				for (Interiores.Movel m : socorroDoHospital(rodovias, planta, p)) {
					if (m.x() >= x0 && m.x() <= x0 + 15 && m.z() >= z0 && m.z() <= z0 + 15) {
						saida.add(m);
					}
				}
			}
		}
		return saida;
	}

	/** O socorro de um hospital (a maca e o cilindro da mancha dele; vazio sem o socorro da 2C ou fora da 2S). */
	public static List<Interiores.Movel> socorroDoHospital(Rodovias rodovias, Planta planta, Predio p) {
		if (!RegraDa2S.ativa()) {
			return List.of();
		}
		NoHospital.Frente f = NoHospital.doPredio(rodovias, planta, p, NaFrente.doPredio(rodovias, p));
		if (f.socorro() == null || f.veiculos().isEmpty()) {
			return List.of();
		}
		return doSocorro(f.socorro(), f.veiculos().get(0));
	}

	/** O que vai na mancha do socorro, atrás da ambulância 'amb' (a maca e o cilindro), pela semente da mancha. */
	public static List<Interiores.Movel> doSocorro(Carga.Mancha mancha, Carro amb) {
		List<Interiores.Movel> l = new ArrayList<>();
		SplittableRandom r = new SplittableRandom(Povoados.mistura(mancha.semente() ^ SAL ^ 0x50C0_0001L));
		double yaw = Math.toRadians(amb.rumo());
		double fx = -Math.sin(yaw);
		double fz = Math.cos(yaw);
		int y = (int) Math.floor(amb.chao() + 0.01);
		int rumo = Math.floorMod(Math.round(amb.rumo() / 90f) + 2, 4);
		if (r.nextDouble() >= 0.25) {
			Mobilia.Estado e = r.nextDouble() < 0.6 ? (r.nextBoolean() ? Mobilia.Estado.INTEIRO : Mobilia.Estado.GASTO) : Mobilia.Estado.TOMBADO;
			l.add(new Interiores.Movel((int) Math.floor(mancha.x()), y, (int) Math.floor(mancha.z()), Mobilia.MACA, rumo, e, false));
		}
		// o cilindro: do outro lado da bolsa da 2C (a bolsa vai em -fz * 0,7, fx * 0,7)
		Mobilia.Estado ec = r.nextDouble() < 0.7 ? Mobilia.Estado.TOMBADO : Mobilia.Estado.GASTO;
		l.add(new Interiores.Movel((int) Math.floor(mancha.x() + fz * 0.9), y, (int) Math.floor(mancha.z() - fx * 0.9), Mobilia.CILINDRO_DE_OXIGENIO,
				r.nextInt(4), ec, false));
		return l;
	}

	/** A mancha é do socorro (a decoração da 2S a enche; fora da 2S, a da bagagem)? */
	static boolean daSaude(Carga.Mancha m) {
		return m.tipo() == Carga.Tipo.SOCORRO && RegraDa2S.ativa();
	}
}
