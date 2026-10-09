package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Lugar;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Onde;
import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.povoado.Pistas;
import com.devilsden.ruinas.povoado.Pistas.Sitio;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Roteador;

/**
 * A PLANTA DA PISTA DE TERRA (M4A2g, 09/10/2026; o pedido do dono de 08/10/2026: perto de algumas cidades sem aeroporto, "com 1 a 3
 * teco-tecos e um hangarzinho"; tudo é proposta do agente): numa conta pura feita uma vez por pista e guardada (PistasDoMundo, no
 * Rodovias), o que o sítio (Pistas) não diz:
 * - o CHÃO: o núcleo (a faixa, o pátio, o lote) em H e a volta ao natural em Pistas.MISTURA (alvo); o LEITO de cada coluna (leito): a
 *   pista de terra batida com as duas TRILHAS DAS RODAS gastas, o acostamento (o chão de antes, só aplainado), o pátio, o lote e a TRILHA
 *   de terra até a rodovia; o estrago: os BURACOS da pista e do pátio, as DUNAS de areia atravessando a faixa (mais no deserto, com o
 *   monte onde é grossa) e o mato morto (o mundo põe, onde o bloco aguenta);
 * - o HANGARZINHO (o HANGAR de sempre, PrediosDoAeroporto, num lote pequeno: a chapa, o teto plano, o portão de aço fechado, entreaberto
 *   ou caído; o lote onde o arranjo do sítio diz: num canto do pátio ou do outro lado da pista), a frente para a pista; DESABADO em
 *   CHANCE_DESABADO (a explosão no meio do teto, como o hangar grande do aeroporto);
 * - a MOBÍLIA, cada peça uma CHANCE POR PISTA e o lugar sorteado ("nada com cara de padrão": nenhuma em todas, nenhuma sempre no mesmo
 *   lugar; docs/aprendizados/o-detalhe-de-todos-vira-padrao.md): a BIRUTA (o poste e a manga, com as peças da biruta do aeroporto:
 *   inteira, rasgada, sem o pano ou caída; em qualquer beira da faixa, em qualquer ponto ao longo dela), os POSTES da cerca (só os postes:
 *   dos dois lados da faixa ou de um, num trecho sorteado, menos na frente do pátio; sumidos, tocos, de 1 ou 2 blocos), os PNEUS da beira
 *   da pista (o marco da borda, de um lado ou dos dois, o espaço sorteado, alguns sumidos) e os TAMBORES de combustível (no estrado de
 *   tábua ou no chão; ao lado do hangar, perto da porta da trilha, no meio do fundo do pátio ou na beira da faixa);
 * - a TRILHA de terra: a primeira das candidatas do sítio que não passa num lote a evitar (os postos da rodovia: a planta da rodovia, lida
 *   por quem pede esta);
 * - os LUGARES DE AVIÃO (os mesmos Lugar e Onde do aeroporto: o mod Carros põe os aviões): o hangar (o nariz para o portão), os do pátio
 *   (Onde.AVIACAO_GERAL: o teco-teco amarrado num ponto sorteado do pátio, longe do hangar e dos outros, o nariz para a pista ou ao longo
 *   dela) e um na pista (Onde.PISTA);
 * - o CHÃO DOS AVIÕES (chaoDoAviao, firme, cobertaPelaDuna): o topo de cada coluna do núcleo nas duas hipóteses de bioma (a planta não
 *   sabe o bioma: o monte da duna só no deserto), a mesma conta que o ChaoDaPista escreve.
 *
 * A ORDEM DE LEITURA: lê o sítio (nível 1,5) e os lotes a evitar (os postos: nível 2, que nunca lê as pistas); quem lê esta: o
 * ChaoDaPista (o mundo), a Construcao (o hangar, pelo Rodovias.plantasPerto) e o mod Carros (os aviões, nível 3). Os sorteios saem da
 * semente da pista (Pistas.semente) nos canais de Pistas.CANAIS, e os ruídos de coluna, do dado nas coordenadas.
 */
public final class PlantaDaPista implements Planta {
	/** O que vai no topo de uma coluna do núcleo (ou da trilha). */
	public enum Leito { PISTA, RODA, ACOSTAMENTO, PATIO, LOTE, TRILHA }

	/** A mobília: a biruta, o poste da cerca, o pneu da borda, o tambor e o estrado de tábua dos tambores. */
	public enum Coisa { BIRUTA, POSTE, PNEUS, TAMBOR, ESTRADO }

	/**
	 * Um objeto da mobília na coluna (x, z), em cima do chão (H): a altura (a biruta e o poste: quantos blocos de cano; o tambor: 1 no
	 * chão, 2 em cima do estrado; o resto, 1), o estado (a biruta: 0 inteira, 1 rasgada, 2 sem o pano, 3 caída; o poste: 0 inteiro, 1 o
	 * toco com as lascas), o rumo (0 norte, 1 leste, 2 sul, 3 oeste: para onde a biruta aponta, para onde caiu, para onde as lascas olham)
	 * e, na biruta caída, quantas colunas o cano deita além do toco (deitar: a planta decide, e não o chunk).
	 */
	public record Objeto(Coisa coisa, int x, int z, int altura, int estado, int rumo, int deitado) {
	}

	// ------------------------------------------------------------------------------------------- proposta do agente
	/** O estado da pista (de 0 a 1: quanto sobrou); o do hangar varia ± VARIACAO em volta. */
	static final double ESTADO_MINIMO = 0.2;
	static final double ESTADO_MAXIMO = 0.7;
	static final double VARIACAO = 0.3;
	/** O hangarzinho desabado (a explosão no meio do teto, de raio RAIO_DO_DESABAMENTO × o vão). */
	static final double CHANCE_DESABADO = 0.35;
	static final double[] RAIO_DO_DESABAMENTO = {0.45, 0.7};
	/** As trilhas das rodas: de |v| 1,5 a 3,5 na pista; gasta (a terra batida) fora das falhas (o ruído abaixo de FALHA_DA_RODA). */
	static final double[] TRILHA_DA_RODA = {1.5, 3.5};
	static final double FALHA_DA_RODA = 0.22;
	/** Os buracos da pista e do pátio (o ruído de coluna abaixo disto: ~2% das colunas, em manchas de 1 a 3). */
	static final double BURACO = 0.1;
	/** As dunas: por faixa de FAIXA_DA_DUNA blocos ao longo da pista, no deserto e nos outros biomas (o aeroporto: 50% e 20%). */
	static final int FAIXA_DA_DUNA = 48;
	static final double CHANCE_DUNA_NO_DESERTO = 0.45;
	static final double CHANCE_DUNA = 0.12;
	/**
	 * O QUE CADA PISTA TEM (a chance por pista: "nada com cara de padrão", 09/10/2026). O hangarzinho fica em todas (o pedido do dono: "um
	 * hangarzinho"), no lugar que o arranjo do sítio sorteou.
	 */
	static final double CHANCE_BIRUTA = 0.7;
	static final double CHANCE_TAMBORES = 0.6;
	static final double CHANCE_CERCA = 0.5;
	static final double CHANCE_PNEUS = 0.4;
	/** A biruta: a até BIRUTA_DAS_PONTAS das pontas da pista; a altura do poste (4 ou 5) e os estados acumulados (o aeroporto). */
	static final double BIRUTA_DAS_PONTAS = 8;
	static final double[] ESTADOS_DA_BIRUTA = {0.45, 0.75, 0.9};
	/**
	 * Os postes da cerca: dos dois lados em CERCA_DOS_DOIS_LADOS (o resto, de um), cada lado num trecho de TRECHO_DA_CERCA (a fração do
	 * comprimento da faixa) num começo sorteado; a cada ESPACO_DA_CERCA; sumido, toco, ou de 2 blocos (o resto, de 1).
	 */
	static final double CERCA_DOS_DOIS_LADOS = 0.5;
	static final double[] TRECHO_DA_CERCA = {0.35, 1};
	static final int ESPACO_DA_CERCA = 5;
	static final double POSTE_SUMIDO = 0.3;
	static final double POSTE_TOCO = 0.15;
	static final double POSTE_ALTO = 0.3;
	/** Os pneus da beira da pista: dos dois lados em PNEUS_DOS_DOIS_LADOS (o resto, de um), a cada ESPACOS_DOS_PNEUS (sorteado), uns sumidos. */
	static final double PNEUS_DOS_DOIS_LADOS = 0.6;
	static final int[] ESPACOS_DOS_PNEUS = {30, 50};
	static final double PNEU_SUMIDO = 0.35;
	/**
	 * Os tambores: o estrado de tábua (de 2 ou 3, ao longo da pista ou de través) em CHANCE_ESTRADO, com 1 a 3 em cima; de 2 a 6 no chão
	 * em volta (de 1,5 a 4,5 do estrado); nunca na pista. O lugar (Tambores), um dos quatro por igual.
	 */
	static final double CHANCE_ESTRADO = 0.6;
	/** Onde ficam os tambores: ao lado do hangar, perto da porta da trilha, no meio do fundo do pátio ou na beira da faixa. */
	public enum Tambores { HANGAR, PORTA, FUNDO, BEIRA }
	/**
	 * Os lugares do pátio: de 2 a 3, cada um no primeiro de TENTATIVAS_DO_LUGAR pontos sorteados do pátio (o meio a FRENTE_DO_LUGAR da
	 * faixa e a BEIRA_DO_LUGAR das outras beiras) com as 5 × 5 colunas do meio firmes e livres, a LONGE_DO_HANGAR do lote e a
	 * ESPACO_DO_LUGAR dos outros lugares.
	 */
	static final int TENTATIVAS_DO_LUGAR = 16;
	static final int ESPACO_DO_LUGAR = 16;
	static final double FRENTE_DO_LUGAR = 9;
	static final double BEIRA_DO_LUGAR = 9;
	static final double LONGE_DO_HANGAR = 8;
	/** O nariz do avião do pátio ao longo da pista nesta fração (o resto, para a pista), girado até ± GIRO_DO_LUGAR graus. */
	static final double AO_LONGO = 0.35;
	static final double GIRO_DO_LUGAR = 20;
	/** O lugar do pátio tem as colunas a até isto (5 × 5) firmes e livres (o trem do teco-teco), como a aviação geral do aeroporto. */
	static final int MEIO_DO_LUGAR = 2;
	/** A trilha passa a pelo menos isto de um lote a evitar (o posto). */
	static final double LONGE_DO_LOTE = 3;
	/** A meia largura da trilha de terra (3 colunas). */
	public static final double MEIA_DA_TRILHA = 1.5;

	private final Sitio sitio;
	private final Desgaste desgaste;
	private final Povoados povoados;
	private final int h;
	private final double estado;
	private final double[] trilha;
	private final boolean desabado;
	private final List<Predio> predios = new ArrayList<>();
	private final List<Explosao> explosoes = new ArrayList<>();
	private final List<Objeto> objetos = new ArrayList<>();
	private final List<Lugar> lugares = new ArrayList<>();
	private final Set<Long> colunasDeObjeto = new HashSet<>();
	/** Onde o sorteio pôs os tambores (null: a pista sem eles). */
	private Tambores tambores;
	/** As trilhas candidatas que caíram num lote a evitar (o posto): a contagem. */
	int trilhasNoLote;

	private PlantaDaPista(Sitio sitio, Povoados povoados, Desgaste desgaste, List<int[]> lotesAEvitar) {
		this.sitio = sitio;
		this.povoados = povoados;
		this.desgaste = desgaste;
		this.h = sitio.altura();
		this.estado = ESTADO_MINIMO + (ESTADO_MAXIMO - ESTADO_MINIMO) * this.dado(0, Pistas.C_ESTADO);
		double[] escolhida = null;
		for (double[] t : sitio.trilhas()) {
			if (longeDosLotes(t, lotesAEvitar)) {
				escolhida = t.clone();
				break;
			}
			this.trilhasNoLote++;
		}
		this.trilha = escolhida;
		this.desabado = this.dado(2, Pistas.C_HANGAR) < CHANCE_DESABADO;
	}

	private double dado(long k, long canal) {
		return this.povoados.dado(this.sitio.semente(), k, canal);
	}

	/**
	 * A planta da pista do sítio. 'lotesAEvitar': os retângulos {x0, z0, x1, z1} (colunas) que a trilha não pode cortar (os postos da
	 * rodovia, que só a planta dela sabe: o PistasDoMundo os lê).
	 */
	public static PlantaDaPista de(Sitio sitio, Povoados povoados, Desgaste desgaste, List<int[]> lotesAEvitar) {
		PlantaDaPista p = new PlantaDaPista(sitio, povoados, desgaste, lotesAEvitar);
		p.construirHangar();
		p.mobilia();
		p.deitar();
		p.planejarLugares();
		return p;
	}

	/** A reta da trilha {px, pz, jx, jz} fica a LONGE_DO_LOTE (mais a meia largura) de todo lote? */
	static boolean longeDosLotes(double[] t, List<int[]> lotes) {
		for (int[] l : lotes) {
			double ex = Math.max(0, Math.max(l[0] - Math.max(t[0], t[2]), Math.min(t[0], t[2]) - (l[2] + 1)));
			double ez = Math.max(0, Math.max(l[1] - Math.max(t[1], t[3]), Math.min(t[1], t[3]) - (l[3] + 1)));
			if (Math.hypot(ex, ez) > LONGE_DO_LOTE + MEIA_DA_TRILHA + 2) {
				continue;
			}
			double comprimento = Math.hypot(t[2] - t[0], t[3] - t[1]);
			int n = Math.max(1, (int) Math.ceil(comprimento));
			for (int i = 0; i <= n; i++) {
				double x = t[0] + (t[2] - t[0]) * i / n;
				double z = t[1] + (t[3] - t[1]) * i / n;
				double dx = Math.max(0, Math.max(l[0] - x, x - (l[2] + 1)));
				double dz = Math.max(0, Math.max(l[1] - z, z - (l[3] + 1)));
				if (Math.hypot(dx, dz) < LONGE_DO_LOTE + MEIA_DA_TRILHA) {
					return false;
				}
			}
		}
		return true;
	}

	// ============================================================================================== o que entrega
	public Sitio sitio() {
		return this.sitio;
	}

	/** H: o y do topo do chão em todo o núcleo (o piso do hangar também). */
	public int altura() {
		return this.h;
	}

	/** O estado da pista (de 0 a 1). */
	public double estado() {
		return this.estado;
	}

	@Override
	public List<Predio> predios() {
		return Collections.unmodifiableList(this.predios);
	}

	@Override
	public List<Explosao> explosoes() {
		return Collections.unmodifiableList(this.explosoes);
	}

	/** O hangarzinho (o único prédio). */
	public Predio hangar() {
		return this.predios.get(0);
	}

	/** O hangarzinho desabou (a explosão no meio do teto)? */
	public boolean desabado() {
		return this.desabado;
	}

	/** A trilha escolhida {px, pz, jx, jz} (a porta no pátio, a junção na beira da rodovia), ou null (todas caíam num posto). */
	public double[] trilha() {
		return this.trilha == null ? null : this.trilha.clone();
	}

	public List<Objeto> objetos() {
		return Collections.unmodifiableList(this.objetos);
	}

	/** Onde o sorteio pôs os tambores (o /dd pista contar), ou null (a pista sem eles). */
	public Tambores tambores() {
		return this.tambores;
	}

	/** Os lugares de avião (o mod Carros só lê a lista): o hangar, os do pátio e o da pista. */
	public List<Lugar> lugaresDeAviao() {
		return Collections.unmodifiableList(this.lugares);
	}

	// ================================================================================================ o chão
	/** O chão desta coluna é da pista (o núcleo, a mistura ou a trilha)? */
	public boolean noChao(int x, int z) {
		return this.sitio.distanciaAoNucleo(x + 0.5, z + 0.5) < Pistas.MISTURA || this.naTrilha(x, z);
	}

	/** A coluna fica no núcleo (o chão em H)? */
	public boolean noNucleo(int x, int z) {
		return this.sitio.noNucleo(x, z);
	}

	/**
	 * O topo do chão em (x, z), sendo 'natural' o de agora: H no núcleo; fora dele, a diferença sumindo em Pistas.MISTURA blocos
	 * (smoothstep, como o chão do aeroporto); depois (e na trilha de fora da mistura), o natural.
	 */
	public int alvo(int x, int z, int natural) {
		double d = this.sitio.distanciaAoNucleo(x + 0.5, z + 0.5);
		if (d <= 0) {
			return this.h;
		}
		if (d >= Pistas.MISTURA) {
			return natural;
		}
		double u = d / Pistas.MISTURA;
		double volta = u * u * (3 - 2 * u);
		return (int) Math.round(this.h + (natural - this.h) * volta);
	}

	/** A coluna fica na trilha de terra (a reta da porta à junção, alargada de MEIA_DA_TRILHA), fora do núcleo? */
	public boolean naTrilha(int x, int z) {
		if (this.trilha == null) {
			return false;
		}
		double px = x + 0.5;
		double pz = z + 0.5;
		double[] t = this.trilha;
		if (px < Math.min(t[0], t[2]) - 3 || px > Math.max(t[0], t[2]) + 3 || pz < Math.min(t[1], t[3]) - 3 || pz > Math.max(t[1], t[3]) + 3) {
			return false;
		}
		return Roteador.distanciaAoSegmento(px, pz, t[0], t[1], t[2], t[3]) <= MEIA_DA_TRILHA
				&& !this.sitio.noNucleo(x, z);
	}

	/** O leito da coluna: o do núcleo (a pista, as trilhas das rodas, o acostamento, o pátio, o lote) ou a trilha; null no resto. */
	public Leito leito(int x, int z) {
		if (!this.sitio.noNucleo(x, z)) {
			return this.naTrilha(x, z) ? Leito.TRILHA : null;
		}
		if (this.sitio.noLote(x, z)) {
			return Leito.LOTE;
		}
		if (this.sitio.naPista(x, z)) {
			double v = Math.abs(this.sitio.v(x + 0.5, z + 0.5));
			if (v >= TRILHA_DA_RODA[0] && v <= TRILHA_DA_RODA[1] && this.desgaste.ruido(x, z, 3.0, Pistas.R_RODA) >= FALHA_DA_RODA) {
				return Leito.RODA;
			}
			return Leito.PISTA;
		}
		return this.sitio.naFaixa(x, z) ? Leito.ACOSTAMENTO : Leito.PATIO;
	}

	/** Um buraco na pista ou no pátio (o topo um abaixo de H)? Nunca no lote, no acostamento nem na trilha (a mobília foge dele). */
	public boolean buraco(int x, int z) {
		Leito l = this.leito(x, z);
		return (l == Leito.PISTA || l == Leito.RODA || l == Leito.PATIO) && this.desgaste.ruido(x, z, 2.5, Pistas.R_BURACO) < BURACO;
	}

	/**
	 * A duna em (x, z): a cobertura (de 0 a 1) da faixa de FAIXA_DA_DUNA blocos ao longo da pista onde a coluna fica, maior no meio dela;
	 * 0 sem duna e fora da faixa aplainada (a mobília foge dela). 'arenoso': o bioma da coluna é o deserto (mais dunas). A conta do
	 * aeroporto (PlantaDoAeroporto.duna).
	 */
	public double duna(int x, int z, boolean arenoso) {
		if (!this.sitio.naFaixa(x, z) || this.sitio.noLote(x, z)) {
			return 0;
		}
		double uu = this.sitio.u(x + 0.5, z + 0.5) + 100_000;
		long k = (long) Math.floor(uu / FAIXA_DA_DUNA);
		if (this.dado(k, Pistas.C_DUNA) >= (arenoso ? CHANCE_DUNA_NO_DESERTO : CHANCE_DUNA)) {
			return 0;
		}
		double cobertura = 0.2 + 0.6 * this.dado(k + 1_000_000, Pistas.C_DUNA);
		double meia = 10 + 16 * this.dado(k + 2_000_000, Pistas.C_DUNA);
		double centro = k * FAIXA_DA_DUNA + FAIXA_DA_DUNA / 2.0;
		return cobertura * Math.max(0, 1 - Math.abs(uu - centro) / meia);
	}

	/** A duna cobre a coluna nesta hipótese de bioma (a cobertura em H)? */
	public boolean coberta(int x, int z, boolean arenoso) {
		double d = this.duna(x, z, arenoso);
		return d > 0 && this.desgaste.ruido(x, z, 2.0, Pistas.R_DUNA) < d;
	}

	/** O monte da duna em H + 1 (só no deserto: a areia; fora dele, a duna não tem monte)? */
	public boolean monte(int x, int z, boolean arenoso) {
		double d = this.duna(x, z, arenoso);
		return arenoso && this.coberta(x, z, true) && d > 0.5 && this.desgaste.ruido(x, z, 3.0, Pistas.R_MONTE) < d - 0.35;
	}

	/**
	 * O topo do chão (o y do bloco de cima) da coluna do núcleo nesta hipótese de bioma: H; H − 1 no buraco que a duna não cobre; H + 1 no
	 * monte da duna (no deserto). Integer.MIN_VALUE fora do núcleo (a conta não sabe a mistura nem a trilha). O ChaoDaPista escreve o mesmo.
	 */
	public int topo(int x, int z, boolean arenoso) {
		if (!this.sitio.noNucleo(x, z)) {
			return Integer.MIN_VALUE;
		}
		if (this.sitio.noLote(x, z)) {
			return this.h;
		}
		boolean coberta = this.coberta(x, z, arenoso);
		if (this.buraco(x, z) && !coberta) {
			return this.h - 1;
		}
		return this.monte(x, z, arenoso) ? this.h + 1 : this.h;
	}

	/**
	 * O CHÃO DOS AVIÕES (a mesma regra do aeroporto, PlantaDoAeroporto.chaoDoDestroco): {o topo mais baixo, o mais alto} da coluna nas
	 * duas hipóteses de bioma, ou null fora do núcleo (a mistura e a trilha voltam ao chão de antes, que a conta não sabe). No lote, H (o
	 * piso do hangar).
	 */
	public int[] chaoDoAviao(int x, int z) {
		if (!this.sitio.noNucleo(x, z)) {
			return null;
		}
		int a = this.topo(x, z, false);
		int b = this.topo(x, z, true);
		return new int[] {Math.min(a, b), Math.max(a, b)};
	}

	/** A coluna é chão firme para um apoio: a conta sabe o topo, ele é o mesmo nas duas hipóteses, e nenhum objeto está nela? */
	public boolean firme(int x, int z) {
		int[] c = this.chaoDoAviao(x, z);
		return c != null && c[0] == c[1] && !this.objetoNa(x, z);
	}

	/** A duna cobre a coluna em alguma das duas hipóteses de bioma (o fogo do mod Carros não queima ali: a duna fica por cima)? */
	public boolean cobertaPelaDuna(int x, int z) {
		return this.coberta(x, z, false) || this.coberta(x, z, true);
	}

	/** Algum objeto da mobília ocupa a coluna (a dele, o cano deitado da biruta caída, a manga da biruta de pé)? */
	public boolean objetoNa(int x, int z) {
		return this.colunasDeObjeto.contains(chave(x, z));
	}

	/** Os objetos que podem ter algo no retângulo (a biruta caída e a manga passam da coluna dela). */
	public List<Objeto> objetosEm(int x0, int z0, int x1, int z1) {
		List<Objeto> saida = new ArrayList<>();
		for (Objeto o : this.objetos) {
			int r = o.coisa() == Coisa.BIRUTA ? Math.max(1, o.deitado()) : 0;
			if (o.x() + r >= x0 && o.x() - r <= x1 && o.z() + r >= z0 && o.z() - r <= z1) {
				saida.add(o);
			}
		}
		return saida;
	}

	/** As colunas que o objeto ocupa: a dele, a da manga da biruta de pé (no rumo) e as do cano deitado da biruta caída. */
	public static List<int[]> colunas(Objeto o) {
		List<int[]> c = new ArrayList<>();
		c.add(new int[] {o.x(), o.z()});
		if (o.coisa() == Coisa.BIRUTA) {
			int[] d = PlantaDoAeroporto.passo(o.rumo());
			int n = o.estado() == 3 ? o.deitado() : 1;
			for (int k = 1; k <= n; k++) {
				c.add(new int[] {o.x() + d[0] * k, o.z() + d[1] * k});
			}
		}
		return c;
	}

	static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	// =============================================================================================== o hangarzinho
	/**
	 * O HANGARZINHO: o HANGAR de sempre (o desenho do PrediosDoAeroporto: num lote de 14 a 18 de frente, o teto plano), o piso em H, a
	 * frente para a pista, o estado em volta do da pista; desabado (CHANCE_DESABADO), a explosão no meio do teto (o Arquiteto derruba o
	 * resto e a Construcao espalha o entulho).
	 */
	private void construirHangar() {
		int[] l = this.sitio.lote();
		double e = Math.max(0.05, Math.min(0.98, this.estado + (this.dado(4, Pistas.C_HANGAR) - 0.5) * 2 * VARIACAO));
		long semente = Povoados.mistura(this.sitio.semente() ^ 0x4A46A9_0F1CL);
		this.predios.add(new Predio(Tipo.HANGAR, l[0], l[1], l[2], l[3], 1, this.h, Estilo.CONCRETO, Frente.values()[this.sitio.frente()], e, semente));
		if (this.desabado) {
			int vao = Math.min(l[2] - l[0] + 1, l[3] - l[1] + 1);
			double raio = (RAIO_DO_DESABAMENTO[0] + (RAIO_DO_DESABAMENTO[1] - RAIO_DO_DESABAMENTO[0]) * this.dado(3, Pistas.C_HANGAR)) * vao;
			this.explosoes.add(new Explosao((l[0] + l[2] + 1) / 2.0, this.h + 1 + Math.round(vao * 0.35), (l[1] + l[3] + 1) / 2.0, raio));
		}
	}

	// ================================================================================================ a mobília
	/**
	 * A coluna recebe um objeto: no núcleo, fora do lote (com 1 de folga), em H nas duas hipóteses, sem buraco e fora da duna (nas duas
	 * hipóteses: nada cobre o pé dele), e livre.
	 */
	boolean livre(int x, int z) {
		if (!this.sitio.noNucleo(x, z) || this.colunasDeObjeto.contains(chave(x, z))) {
			return false;
		}
		int[] l = this.sitio.lote();
		if (x >= l[0] - 1 && x <= l[2] + 1 && z >= l[1] - 1 && z <= l[3] + 1) {
			return false;
		}
		int[] c = this.chaoDoAviao(x, z);
		return c != null && c[0] == this.h && c[1] == this.h && !this.buraco(x, z) && !this.cobertaPelaDuna(x, z);
	}

	private void objeto(Coisa coisa, int x, int z, int altura, int estado, int rumo) {
		Objeto o = new Objeto(coisa, x, z, altura, estado, rumo, 0);
		this.objetos.add(o);
		for (int[] c : colunas(o)) {
			this.colunasDeObjeto.add(chave(c[0], c[1]));
		}
	}

	/** A coluna do ponto local (u, v). */
	private int[] coluna(double u, double v) {
		double[] p = this.sitio.noMundo(u, v);
		return new int[] {(int) Math.floor(p[0]), (int) Math.floor(p[1])};
	}

	/**
	 * A MOBÍLIA, na ordem (quem vem antes fica com a coluna): os tambores, a biruta, os pneus da beira da pista e os postes da cerca. Cada
	 * peça é uma CHANCE POR PISTA (CHANCE_TAMBORES, CHANCE_BIRUTA, CHANCE_PNEUS, CHANCE_CERCA) com o lugar sorteado ("nada com cara de
	 * padrão": nenhuma em todas, e nenhuma sempre no mesmo lugar em relação à pista e ao pátio). Os sorteios saem do dado indexado (a
	 * sequência não muda com o que não cabe).
	 */
	private void mobilia() {
		Sitio s = this.sitio;
		double[] p = s.patio();
		// o que esta pista tem, e onde (o canal das presenças, C_MOBILIA)
		boolean comTambores = this.dado(0, Pistas.C_MOBILIA) < CHANCE_TAMBORES;
		Tambores[] lugares = Tambores.values();
		Tambores onde = lugares[Math.min(lugares.length - 1, (int) (this.dado(1, Pistas.C_MOBILIA) * lugares.length))];
		double ondeNoLugar = this.dado(2, Pistas.C_MOBILIA);
		boolean estradoEmU = this.dado(3, Pistas.C_MOBILIA) < 0.5;
		boolean comBiruta = this.dado(4, Pistas.C_MOBILIA) < CHANCE_BIRUTA;
		int ladoDaBiruta = this.dado(5, Pistas.C_MOBILIA) < 0.5 ? -1 : 1;
		boolean comPneus = this.dado(6, Pistas.C_MOBILIA) < CHANCE_PNEUS;
		int espaco = ESPACOS_DOS_PNEUS[0] + (int) (this.dado(7, Pistas.C_MOBILIA) * (ESPACOS_DOS_PNEUS[1] - ESPACOS_DOS_PNEUS[0] + 1));
		boolean pneusDosDois = this.dado(8, Pistas.C_MOBILIA) < PNEUS_DOS_DOIS_LADOS;
		int ladoDosPneus = this.dado(9, Pistas.C_MOBILIA) < 0.5 ? -1 : 1;
		double comecoDosPneus = this.dado(10, Pistas.C_MOBILIA) * espaco;
		boolean comCerca = this.dado(11, Pistas.C_MOBILIA) < CHANCE_CERCA;
		boolean cercaDosDois = this.dado(12, Pistas.C_MOBILIA) < CERCA_DOS_DOIS_LADOS;
		int ladoDaCerca = this.dado(13, Pistas.C_MOBILIA) < 0.5 ? -1 : 1;
		// o trecho da cerca de cada lado (de u0 a u1): a fração sorteada da faixa, num começo sorteado
		double total = 2 * s.meioDaFaixa() - 2;
		double[][] trechos = new double[2][];
		for (int i = 0; i < 2; i++) {
			double fracao = TRECHO_DA_CERCA[0] + (TRECHO_DA_CERCA[1] - TRECHO_DA_CERCA[0]) * this.dado(14 + 2 * i, Pistas.C_MOBILIA);
			double comeco = -s.meioDaFaixa() + 1 + (1 - fracao) * total * this.dado(15 + 2 * i, Pistas.C_MOBILIA);
			trechos[i] = new double[] {comeco, comeco + fracao * total};
		}
		// os tambores: o estrado de tábua (de 2 ou 3, ao longo da pista ou de través) com 1 a 3 em cima, e de 2 a 6 no chão em volta
		if (comTambores) {
			Tambores aqui = onde == Tambores.PORTA && this.trilha == null ? Tambores.FUNDO : onde;
			this.tambores = aqui;
			double[] a = this.ancoraDosTambores(aqui, ondeNoLugar);
			boolean estrado = this.dado(0, Pistas.C_TAMBORES) < CHANCE_ESTRADO;
			int tabuas = 2 + (int) (this.dado(1, Pistas.C_TAMBORES) * 2);
			int emCima = 1 + (int) (this.dado(2, Pistas.C_TAMBORES) * 3);
			int noChao = 2 + (int) (this.dado(3, Pistas.C_TAMBORES) * 5);
			double pu = estradoEmU ? 1 : 0;
			double pv = estradoEmU ? 0 : 1;
			int postos = 0;
			if (estrado) {
				for (int i = 0; i < tabuas; i++) {
					int[] c = this.coluna(a[0] + pu * i, a[1] + pv * i);
					if (this.livreForaDaPista(c[0], c[1])) {
						this.objeto(Coisa.ESTRADO, c[0], c[1], 1, 0, 0);
						if (postos < emCima) {
							// o tambor em cima do estrado (a mesma coluna: o objeto do estrado já a guarda)
							this.objetos.add(new Objeto(Coisa.TAMBOR, c[0], c[1], 2, 0, 0, 0));
							postos++;
						}
					}
				}
			}
			double mu = a[0] + pu * (tabuas - 1) / 2.0;
			double mv = a[1] + pv * (tabuas - 1) / 2.0;
			for (int i = 0; i < noChao; i++) {
				double angulo = this.dado(10 + i, Pistas.C_TAMBORES) * 2 * Math.PI;
				double raio = 1.5 + this.dado(20 + i, Pistas.C_TAMBORES) * 3;
				int[] c = this.coluna(mu + raio * Math.cos(angulo), mv + raio * Math.sin(angulo));
				if (this.livreForaDaPista(c[0], c[1])) {
					this.objeto(this.dado(30 + i, Pistas.C_TAMBORES) < 0.2 ? Coisa.PNEUS : Coisa.TAMBOR, c[0], c[1], 1, 0, 0);
				}
			}
		}
		// a biruta: numa das duas beiras da faixa, em qualquer ponto ao longo da pista
		if (comBiruta) {
			double ub = (this.dado(0, Pistas.C_BIRUTA) * 2 - 1) * (s.meioDaPista() - BIRUTA_DAS_PONTAS);
			int altura = 4 + (this.dado(1, Pistas.C_BIRUTA) < 0.5 ? 0 : 1);
			double eb = this.dado(2, Pistas.C_BIRUTA);
			int estadoDaBiruta = eb < ESTADOS_DA_BIRUTA[0] ? 0 : eb < ESTADOS_DA_BIRUTA[1] ? 1 : eb < ESTADOS_DA_BIRUTA[2] ? 2 : 3;
			int vento = (int) (this.dado(3, Pistas.C_BIRUTA) * 4) & 3;
			int[] b = this.coluna(ub, ladoDaBiruta * (s.meiaDaFaixa() - 1.5));
			int[] d = PlantaDoAeroporto.passo(vento);
			if (this.livre(b[0], b[1]) && (estadoDaBiruta == 3 || this.livre(b[0] + d[0], b[1] + d[1]))) {
				this.objeto(Coisa.BIRUTA, b[0], b[1], altura, estadoDaBiruta, vento);
			}
		}
		// os pneus da beira da pista: das pontas para dentro, a cada 'espaco' (a partir de um começo sorteado), de um lado ou dos dois
		if (comPneus) {
			int k = 0;
			for (double u = -s.meioDaPista() + 4 + comecoDosPneus; u <= s.meioDaPista() - 4; u += espaco) {
				for (int lado = -1; lado <= 1; lado += 2) {
					boolean sumido = this.dado(k++, Pistas.C_PNEUS) < PNEU_SUMIDO;
					if (!pneusDosDois && lado != ladoDosPneus) {
						continue;
					}
					int[] c = this.coluna(u, lado * (s.meia() + 1.5));
					if (!sumido && this.livre(c[0], c[1])) {
						this.objeto(Coisa.PNEUS, c[0], c[1], 1, 0, 0);
					}
				}
			}
		}
		// os postes da cerca: na beira da faixa, num trecho de um lado ou dos dois, a cada ESPACO_DA_CERCA; nenhum na frente do pátio (o
		// pátio dá na pista) nem na frente do hangar do outro lado da pista (a porta dele dá na pista)
		if (comCerca) {
			double[] doHangar = s.loteLocal();
			int k = 0;
			for (double u = -s.meioDaFaixa() + 1; u <= s.meioDaFaixa() - 1; u += ESPACO_DA_CERCA) {
				for (int lado = -1; lado <= 1; lado += 2) {
					double r = this.dado(k, Pistas.C_CERCA);
					int lascas = (int) (this.dado(k + 100_000, Pistas.C_CERCA) * 4) & 3;
					k++;
					double[] t = trechos[lado < 0 ? 0 : 1];
					if (!cercaDosDois && lado != ladoDaCerca || u < t[0] || u > t[1] || r < POSTE_SUMIDO) {
						continue;
					}
					if (lado > 0 && u >= p[0] - 2 && u <= p[1] + 2 || lado < 0 && s.hangarDoOutroLado() && u >= doHangar[0] - 2 && u <= doHangar[1] + 2) {
						continue;
					}
					int[] c = this.coluna(u, lado * (s.meiaDaFaixa() - 0.5));
					if (!this.livre(c[0], c[1])) {
						continue;
					}
					boolean toco = r < POSTE_SUMIDO + POSTE_TOCO;
					int alto = !toco && r > 1 - POSTE_ALTO ? 2 : 1;
					this.objeto(Coisa.POSTE, c[0], c[1], alto, toco ? 1 : 0, lascas);
				}
			}
		}
	}

	/** A coluna é livre (livre) e fora da pista (os tambores nunca ficam no leito batido)? */
	private boolean livreForaDaPista(int x, int z) {
		return this.livre(x, z) && !this.sitio.naPista(x, z);
	}

	/**
	 * O ponto local {u, v} dos tambores (o começo do estrado) no lugar sorteado ('f', de 0 a 1, corre o ponto ao longo dele): ao lado do
	 * HANGAR (do lado de dentro do pátio; o do outro lado da pista, no acostamento ao lado dele), perto da PORTA da trilha (6 para dentro
	 * do pátio), no meio do FUNDO do pátio ou na BEIRA da faixa (a frente do pátio).
	 */
	private double[] ancoraDosTambores(Tambores onde, double f) {
		Sitio s = this.sitio;
		double[] p = s.patio();
		double largura = s.larguraDoPatio();
		switch (onde) {
			case HANGAR: {
				double[] l = s.loteLocal();
				if (s.hangarDoOutroLado()) {
					return new double[] {f < 0.5 ? l[0] - 4 : l[1] + 4, -(s.meia() + 2.5)};
				}
				return new double[] {s.ladoDoHangar() > 0 ? l[0] - 5 : l[1] + 5, l[2] + (l[3] - l[2]) * f};
			}
			case PORTA: {
				double pu = s.u(this.trilha[0], this.trilha[1]);
				double pv = s.v(this.trilha[0], this.trilha[1]);
				double du = s.uPatio() - pu;
				double dv = (p[2] + p[3]) / 2 - pv;
				double d = Math.max(1e-9, Math.hypot(du, dv));
				return new double[] {pu + du / d * 6, pv + dv / d * 6};
			}
			case FUNDO:
				return new double[] {s.uPatio() + (f - 0.5) * largura / 3, p[3] - 4};
			default:
				return new double[] {s.uPatio() + (f - 0.5) * (largura - 16), p[2] + 4};
		}
	}

	/**
	 * O comprimento da biruta caída (decidido aqui, depois de toda a mobília: a regra do aeroporto, PlantaDoAeroporto.deitar): anda as
	 * colunas a partir do toco, no rumo, e para na primeira que não é livre (livre); no máximo a altura menos 1.
	 */
	private void deitar() {
		for (int i = 0; i < this.objetos.size(); i++) {
			Objeto o = this.objetos.get(i);
			if (o.coisa() != Coisa.BIRUTA || o.estado() != 3) {
				continue;
			}
			int[] d = PlantaDoAeroporto.passo(o.rumo());
			int n = 0;
			while (n < o.altura() - 1 && this.livre(o.x() + d[0] * (n + 1), o.z() + d[1] * (n + 1))) {
				n++;
			}
			Objeto caido = new Objeto(o.coisa(), o.x(), o.z(), o.altura(), o.estado(), o.rumo(), n);
			this.objetos.set(i, caido);
			for (int[] c : colunas(caido)) {
				this.colunasDeObjeto.add(chave(c[0], c[1]));
			}
		}
	}

	// ========================================================================================== os lugares de avião
	/**
	 * OS LUGARES DE AVIÃO (a ordem é a da lista: o mod Carros sorteia por ela): o HANGAR (se o lote tem 12 × 10 por dentro: o teco-teco
	 * cabe; o nariz para o portão), os do PÁTIO (Onde.AVIACAO_GERAL: de 2 a 3, cada um no primeiro de TENTATIVAS_DO_LUGAR pontos sorteados
	 * do pátio com as 5 × 5 colunas do meio firmes e livres, a LONGE_DO_HANGAR do lote e a ESPACO_DO_LUGAR dos outros: nenhuma fileira de
	 * gabarito; o nariz para a pista ou ao longo dela, girado) e um na PISTA (Onde.PISTA: até 1/3 do comprimento do meio, o nariz ao longo
	 * dela). O tamanho é só uma dica (quem põe o avião confere o chão dele).
	 */
	private void planejarLugares() {
		Sitio s = this.sitio;
		int[] l = s.lote();
		int largura = Math.min(l[2] - l[0] + 1, l[3] - l[1] + 1);
		int comprido = Math.max(l[2] - l[0] + 1, l[3] - l[1] + 1);
		if (comprido - 2 >= 12 && largura - 2 >= 10) {
			// o nariz para o portão (a frente do prédio): o rumo do Carro (0 sul, 90 oeste)
			double rumo = switch (this.hangar().frente()) {
				case NORTE -> 180;
				case SUL -> 0;
				case LESTE -> 270;
				case OESTE -> 90;
			};
			this.lugares.add(new Lugar((l[0] + l[2] + 1) / 2.0, (l[1] + l[3] + 1) / 2.0, rumo, largura - 2, Onde.HANGAR));
		}
		double[] p = s.patio();
		double largoDoPatio = Math.max(0, p[1] - p[0] - 2 * BEIRA_DO_LUGAR);
		double fundoDoPatio = Math.max(0, p[3] - p[2] - FRENTE_DO_LUGAR - BEIRA_DO_LUGAR);
		List<int[]> postos = new ArrayList<>();
		int quantos = 2 + (this.dado(0, Pistas.C_LUGARES) < 0.5 ? 0 : 1);
		for (int k = 0; k < quantos; k++) {
			double ao = this.dado(1 + 3 * k, Pistas.C_LUGARES);
			double giro = (this.dado(2 + 3 * k, Pistas.C_LUGARES) * 2 - 1) * GIRO_DO_LUGAR;
			double sentido = this.dado(3 + 3 * k, Pistas.C_LUGARES) < 0.5 ? 1 : -1;
			for (int t = 0; t < TENTATIVAS_DO_LUGAR; t++) {
				double u = p[0] + BEIRA_DO_LUGAR + largoDoPatio * this.dado(30 + 20 * k + 2 * t, Pistas.C_LUGARES);
				double v = p[2] + FRENTE_DO_LUGAR + fundoDoPatio * this.dado(31 + 20 * k + 2 * t, Pistas.C_LUGARES);
				double[] c = s.noMundo(u, v);
				int cx = (int) Math.floor(c[0]);
				int cz = (int) Math.floor(c[1]);
				if (!this.meioLivre(cx, cz) || this.pertoDoLote(cx, cz) || pertoDeOutro(postos, cx, cz)) {
					continue;
				}
				postos.add(new int[] {cx, cz});
				double[] dir = ao < AO_LONGO ? s.direcao(sentido, 0) : s.direcao(0, -1);
				double rumo = Math.toDegrees(Math.atan2(-dir[0], dir[1])) + giro;
				this.lugares.add(new Lugar(cx + 0.5, cz + 0.5, (rumo + 720) % 360, ESPACO_DO_LUGAR, Onde.AVIACAO_GERAL));
				break;
			}
		}
		double up = (this.dado(20, Pistas.C_LUGARES) * 2 - 1) * s.comprimento() / 3.0;
		double vp = (this.dado(21, Pistas.C_LUGARES) * 2 - 1) * 2;
		double[] c = s.noMundo(up, vp);
		double[] dir = s.direcao(this.dado(22, Pistas.C_LUGARES) < 0.5 ? 1 : -1, 0);
		double rumo = Math.toDegrees(Math.atan2(-dir[0], dir[1]));
		this.lugares.add(new Lugar(Math.floor(c[0]) + 0.5, Math.floor(c[1]) + 0.5, (rumo + 360) % 360, 2 * s.meia() + 1, Onde.PISTA));
	}

	/** O meio da coluna (x, z) fica a menos de LONGE_DO_HANGAR do lote do hangarzinho? */
	private boolean pertoDoLote(int x, int z) {
		int[] l = this.sitio.lote();
		double dx = Math.max(0, Math.max(l[0] - (x + 0.5), x + 0.5 - (l[2] + 1)));
		double dz = Math.max(0, Math.max(l[1] - (z + 0.5), z + 0.5 - (l[3] + 1)));
		return Math.hypot(dx, dz) < LONGE_DO_HANGAR;
	}

	/** A coluna (x, z) fica a menos de ESPACO_DO_LUGAR de um lugar do pátio já posto? */
	private static boolean pertoDeOutro(List<int[]> postos, int x, int z) {
		for (int[] o : postos) {
			if (Math.hypot(o[0] - x, o[1] - z) < ESPACO_DO_LUGAR) {
				return true;
			}
		}
		return false;
	}

	/** As colunas a até MEIO_DO_LUGAR da coluna (x, z) são todas do núcleo, firmes e livres (fora do lote e dos objetos)? */
	private boolean meioLivre(int x, int z) {
		for (int dx = -MEIO_DO_LUGAR; dx <= MEIO_DO_LUGAR; dx++) {
			for (int dz = -MEIO_DO_LUGAR; dz <= MEIO_DO_LUGAR; dz++) {
				if (!this.livre(x + dx, z + dz)) {
					return false;
				}
			}
		}
		return true;
	}

	@Override
	public String toString() {
		return String.format(Locale.ROOT, "PlantaDaPista[%s, H %d, estado %.2f, hangar %s%s, %d objetos, %d lugares, trilha %s]", this.sitio, this.h,
				this.estado, this.hangar().frente(), this.desabado ? " desabado" : "", this.objetos.size(), this.lugares.size(),
				this.trilha == null ? "nenhuma" : String.format(Locale.ROOT, "de %.0f", Math.hypot(this.trilha[2] - this.trilha[0], this.trilha[3] - this.trilha[1])));
	}
}
