package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

import com.devilsden.ruinas.povoado.Desenho;
import com.devilsden.ruinas.povoado.Estacoes;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * O PERFIL DO TRILHO (M4A1a, juiz.md seção 7 e cancela.md seções 1 a 3, com as correções da critica.md): a altura do
 * topo do lastro ao longo de cada linha e ramal, os cruzamentos com as rodovias e o tipo de cada passagem. O trilho LÊ o
 * greide BASE das rodovias (Greide.alturaBase, o nível 0) e o chão debaixo dele; nunca o greide final. Desde 07/10/2026 (o
 * ajuste do dono, "a cota do trilho manda"), a altura de cada passagem de NÍVEL sai daqui (Passagem.asfalto, o topo do
 * asfalto onde o trilho cruza) e é ela que a rodovia encontra: o Greide lê as exigências por {@link #exigencias} (as cotas,
 * e desde a revisão de 08/10/2026 os trechos fixos debaixo do POR_CIMA e em cima do POR_BAIXO) antes de dar o greide final.
 * Desde a revisão, cada cruzamento com rodovia vê a rodovia como os trilhos de MAIS prioridade a deixam ali ({@link #vista}:
 * o perfil deles e as exigências deles perto), e escolhe a cota, mede o vão e a ponte nela.
 *
 * A altura ("altura", em blocos com fração) é o TOPO DO LASTRO, a superfície onde os dormentes apoiam: o chão cru em
 * (x, z) é o bloco y, e a superfície dele é y + 1. Em px, topoDoTrilho = 2·round(8·altura): o lastro sobe em camadas de
 * 2 px (trilho.md seção 2). É A função da altura do trilho (plano §3.2): os trens do M4A1b a usam no lugar do Frota.degrau.
 *
 * O CÁLCULO (proposta do agente):
 * 1. o NATURAL: o chão cru (mais 1) a cada PASSO = 32 blocos, com o espelho nas pontas (como o Greide), a mediana das
 *    7 em volta (±96) e a média com peso no meio em ±4 estações (±128);
 * 2. as PONTAS: a linha fica plana no H do pátio nos Ferrovias.PONTA_PLANA = 16 blocos de cada ponta (na chave, os
 *    dormentes dela ainda tocam os do tronco); o ramal, na altura da linha mãe na agulha e 16 blocos
 *    depois (ele segue a mãe enquanto os dormentes se tocam), e plano na plataforma (o H dela, a mediana de 9 medidas);
 * 3. os CRUZAMENTOS com as rodovias (só geometria: as polilinhas, em caixas de 32 pontos), e o tipo de cada um, pela
 *    regra da cancela (critica 2.4), com Δ = natural − topo do asfalto, na rodovia como o trilho a vê (a vista: o greide
 *    base com as exigências dos trilhos de mais prioridade perto; sem eles, o base):
 *    - POR_BAIXO, só debaixo de uma ponte que a rodovia já tem (nos 3 pontos que o lastro cobre): o topo do lastro em
 *      ⌊asfalto mínimo⌋ − 6 ou menos (o vão de 5 blocos debaixo do tabuleiro);
 *    - NIVEL, sem ponte, com θ ≥ 25° e a rodovia que alcança o trilho (07/10/2026, "a cota do trilho manda"): os topos
 *      de asfalto A (inteiros, sem laje) que a rodovia alcança sem passar de Greide.AJUSTE_NA_PASSAGEM no trecho plano
 *      dela, com a rampa que acaba em Greide.ALCANCE_DA_RAMPA, sem virar ponte, e (a revisão de 08/10/2026) sem encostar
 *      nos fixos nem sair do cone das cotas dos trilhos de mais prioridade (Greide.Montagem.cabe, na vista), viram a faixa
 *      do topo do lastro no trecho plano do trilho, [A_min − EMBUTIDO, A_max − EMBUTIDO], com o natural a −10 ≤ Δ ≤ 8 dela. Depois do
 *      greide linear, o trilho escolhe A (o mais perto do greide dele) e o trecho plano fica nele: a segunda passada
 *      ({@link #planos}). Com o trilhoManda falso (só nos testes, para medir o antes), a regra de antes: a rampa R ≤ 1
 *      bloco e o topo do lastro PRESO no topo do asfalto da rodovia;
 *    - POR_CIMA, com θ ≥ 15° e até 10 de ajuste: o topo do lastro em topo do asfalto máximo + 6 na zona do tabuleiro;
 *      o POR_CIMA e o POR_BAIXO viram o trecho FIXO da rodovia (exigencias, a revisão de 08/10/2026): ela fica ali como o
 *      trilho a viu, e nenhuma cota de trilho de menos prioridade encosta;
 *    - CORTADA: o resto, e toda restrição que não cabe com as já aceitas (o teste aos pares, exato). O trilho com
 *      menos prioridade (Desenho.PRIORIDADE) que cruza outro trilho também fica CORTADA ali;
 * 4. a SOMA DA DIFERENÇA ([[emendar-somando-a-diferenca]]) em cada pino, sumindo em max(64, 1,5·|dif|/subida), e o
 *    ENVELOPE: as restrições viram bordas [lo*, hi*] que respeitam a subida, e uma ida e uma volta de "no máximo a
 *    subida do vizinho" acertam o perfil (a subida máxima, 1 em 40 na linha e 1 em 30 no ramal, vale entre toda
 *    estação, com os espaços irregulares das inseridas);
 * 4b. o GREIDE LINEAR (o ajuste do dono de 07/10/2026, {@link #linearizar}): o fio esticado num corredor de
 *    ±FOLGA_DO_GREIDE em volta do greide de cima, preso nas restrições, com as curvas verticais: retas longas de subida
 *    constante, sem lombada curta (o "63, 64, 63" do dono);
 * 4c. a COTA de cada passagem de NÍVEL (o ajuste do dono de 07/10/2026, {@link #planos}): a cota inteira mais perto do
 *    greide de 4b, o trecho plano do trilho nela (cota − EMBUTIDO: o topo do trilho de lastro no do trilho embutido) e os
 *    passos 4 e 4b de novo. A rodovia vai até a cota (Greide, pelas {@link #exigencias}): nenhuma lombada presa entre passagens;
 * 5. as OBRAS pelo chão cru de cada estação regular: TÚNEL onde o corte passa de 16 em 2 estações seguidas ou mais
 *    (as bocas onde o corte vale 16), VIADUTO onde o aterro passa de 10 (mais uma estação de cada lado se ali passar de
 *    6), e na zona de POR_CIMA; LEITO no resto (e sempre na zona de NIVEL). O pátio é todo PATIO, plano em H.
 *
 * Os perfis ficam guardados pela semente do trilho ("get, calcular fora, putIfAbsent": o do ramal pede o da mãe no
 * mesmo mapa, e a vista pede o dos trilhos de mais prioridade). Conta pura: o chão e as rodovias vêm do Greide e das fontes
 * dadas. A ordem de leitura, sem ciclo: as rodovias (o greide base, nível 0) e a malha (Ferrovias, nível 1) → o perfil de
 * cada trilho, pela prioridade (Desenho.PRIORIDADE: o perfil só lê o de MAIS prioridade, a mãe do ramal também, que só lê o
 * de mais ainda) → as exigências → o greide final das rodovias → o resto.
 */
public final class PerfilDoTrilho {
	/** As estações regulares (blocos). */
	public static final int PASSO = 32;
	static final int MEIA_MEDIANA = 3;
	static final int JANELA = 4;
	/** A diferença até a altura das pontas some em tantos blocos (a linha e o ramal). */
	static final double PONTA_LINHA = 160;
	static final double PONTA_RAMAL = 96;
	/** O ramal segue a altura da mãe nestes primeiros blocos (a 14°, os dormentes só se separam com ~11). */
	public static final double SEGUE_A_MAE = 16;
	/** As obras (proposta do agente): mais que ATERRO_MAXIMO de aterro vira viaduto; mais que CORTE_MAXIMO de corte, túnel. */
	public static final double ATERRO_MAXIMO = 10;
	public static final double CORTE_MAXIMO = 16;
	static final double ATERRO_DA_BORDA = 6;
	/** A passagem de nível (cancela.md seção 2): Δ de DELTA_DE a DELTA_ATE, θ ≥ ANGULO_NIVEL, rampa até RAMPA_MAXIMA. */
	static final double DELTA_DE = -10;
	static final double DELTA_ATE = 8;
	static final double ANGULO_NIVEL = 25;
	static final double RAMPA_MAXIMA = 1;
	/** Por cima: θ ≥ ANGULO_CIMA e o topo do lastro em topo do asfalto + VAO_POR_CIMA (4 blocos livres sob um tabuleiro de 1 e o lastro). */
	static final double ANGULO_CIMA = 15;
	public static final double VAO_POR_CIMA = 6;
	/** Por baixo (só sob a ponte que existe): o topo do lastro em ⌊asfalto mínimo⌋ − VAO_POR_BAIXO (5 blocos até o tabuleiro). */
	public static final double VAO_POR_BAIXO = 6;
	/** Nenhum pino entorta o natural mais que isto (blocos). */
	static final double AJUSTE_MAXIMO = 10;
	/**
	 * O greide linear (o ajuste do dono de 07/10/2026; proposta do agente): o fio esticado anda até isto (blocos) acima ou
	 * abaixo do greide que segue o chão. A lombada mais curta fica com 2·FOLGA/subida entre duas dobras soltas (160 blocos
	 * na linha, 120 no ramal) e FOLGA/subida quando uma é um pino (80 e 60). Perto de um pino (a até 2·FOLGA/subida), o
	 * corredor também contém a altura dele (a revisão de 08/10/2026: a dobra de uma fração de bloco logo depois dele).
	 */
	public static final double FOLGA_DO_GREIDE = 2;
	/** O raio vertical (blocos): a curva de cada dobra tem raio·|Δg| de comprimento (Δg de 1/40 dá 40 blocos). */
	public static final double RAIO_VERTICAL = 1600;
	public static final double RAIO_VERTICAL_RAMAL = 1000;
	/** A curva vertical não afasta o greide mais que isto (blocos) da dobra, e menor que CURVA_MINIMA (blocos) não entra. */
	static final double DESVIO_DA_CURVA = 0.5;
	static final double CURVA_MINIMA = 8;
	/** Os pontos da curva vertical, a cada isto (blocos). */
	static final double PASSO_DA_CURVA = 4;
	/** A lombada mais curta que o teste aceita (blocos) entre duas viradas que não são duas passagens presas. Proposta do agente. */
	public static final double LOMBADA_MINIMA = 64;
	/** Mais perfis guardados que isto, e o mais velho sai. */
	private static final int GUARDADOS = 4096;

	public enum Obra { LEITO, TUNEL, VIADUTO, PATIO }

	public enum Tipo { NIVEL, POR_CIMA, POR_BAIXO, CORTADA }

	/**
	 * Onde o trilho cruza outra via: a outra (a rodovia, ou o Trecho do outro trilho, com 'trilho' true), a estação no
	 * trilho e na outra, o ponto e o ângulo θ entre as duas (de 0 a 90°).
	 */
	public record Cruzamento(Trecho outro, boolean trilho, double sTrilho, double sOutro, double x, double z, double teta) {
	}

	/**
	 * A passagem: o cruzamento, o tipo, o topo do asfalto onde o trilho cruza (NaN no cruzamento com trilho) e a meia largura
	 * da zona em estações do trilho (a rampa do NIVEL, o tabuleiro do POR_CIMA, o vão do POR_BAIXO). No NIVEL, o topo do
	 * asfalto é a COTA da passagem, inteira (07/10/2026: o trilho a escolhe e a rodovia vai até ela; o topo do lastro fica em
	 * cota − EMBUTIDO no trecho plano, planoNoTrilho); nos outros tipos, o do greide base da rodovia.
	 */
	public record Passagem(Cruzamento cruzamento, Tipo tipo, double asfalto, double zona) {
	}

	/** Uma restrição da altura: no intervalo de estações [s0, s1], de lo a hi. */
	record Restricao(double s0, double s1, double lo, double hi) {
	}

	/** Um trecho de obra: de s0 a s1. */
	public record TrechoDeObra(double s0, double s1, Obra obra) {
	}

	/**
	 * O perfil de um trilho: as estações, a altura (o topo do lastro), o natural, as obras e as passagens. Desde o M4A1b, as
	 * PARADAS aceitas ({a estação C, a altura plana}: o trecho plano da plataforma da parada ao lado, Estacoes).
	 */
	public record Perfil(long semente, double[] s, double[] h, double[] natural, List<TrechoDeObra> obras, List<Passagem> passagens,
			List<double[]> paradas) {
		/** A altura do topo do lastro na estação (interpolada; presa nas pontas). */
		public double altura(double estacao) {
			return interpolar(this.s, this.h, estacao);
		}

		/** A altura plana da parada aceita na estação C (a menos de 1 bloco), ou NaN se ela não coube. */
		public double parada(double estacao) {
			for (double[] p : this.paradas) {
				if (Math.abs(p[0] - estacao) < 1) {
					return p[1];
				}
			}
			return Double.NaN;
		}

		public double natural(double estacao) {
			return interpolar(this.s, this.natural, estacao);
		}

		/** A obra na estação. */
		public Obra obra(double estacao) {
			for (TrechoDeObra o : this.obras) {
				if (estacao >= o.s0() && estacao <= o.s1()) {
					return o.obra();
				}
			}
			return this.obras.isEmpty() ? Obra.LEITO : this.obras.get(this.obras.size() - 1).obra();
		}
	}

	/** As rodovias perto do retângulo (Povoados.trechosPerto). */
	@FunctionalInterface
	public interface FonteDeRodovias {
		List<Trecho> perto(int x0, int z0, int x1, int z1, double folga);
	}

	/** Os outros trilhos perto do retângulo (Ferrovias.trilhosPerto). */
	@FunctionalInterface
	public interface FonteDeTrilhos {
		List<Trilho> perto(int x0, int z0, int x1, int z1, double folga);

		/**
		 * Alguma reserva do M4A1b (o terminal de carga, a estação: Ferrovias.reservasPerto) a até 'folga' do retângulo? As
		 * plantas de fora das cidades (CorredorDoTrilho) recusam o lote que encosta numa. Sem a ferrovia, nenhuma.
		 */
		default boolean reservado(int x0, int z0, int x1, int z1, double folga) {
			return false;
		}
	}

	/** As paradas candidatas da linha (Estacoes.paradasDaLinha): {a estação C, a meia extensão do trecho plano}. */
	@FunctionalInterface
	public interface FonteDeParadas {
		List<double[]> daLinha(Trilho linha);
	}

	/** Sem paradas (os testes do perfil num chão de mentira). */
	public static final FonteDeParadas SEM_PARADAS = linha -> List.of();

	private final Greide greide;
	private final FonteDeRodovias rodovias;
	private final FonteDeTrilhos trilhos;
	private final FonteDeParadas paradas;
	/** O greide linear (o fio esticado e as curvas verticais); falso só nos testes, para medir o antes. */
	boolean linear = true;
	/**
	 * A cota do trilho manda na passagem de nível (07/10/2026: a rodovia vai até o trilho); falso só nos testes, para medir o
	 * antes (o trilho preso no topo do asfalto da rodovia, sem cota nenhuma para ela).
	 */
	boolean trilhoManda = true;
	/**
	 * A vista (a revisão de 08/10/2026): cada cruzamento com rodovia vê o que os trilhos de mais prioridade exigem dela perto;
	 * falso só nos testes, para medir o antes (o trilho escolhe pelo greide base, sem ver as cotas e os fixos dos outros).
	 */
	boolean vista = true;
	private final Map<Long, Perfil> perfis = new LinkedHashMap<>(256, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, Perfil> mais) {
			return this.size() > GUARDADOS;
		}
	};
	/** Os cortes de cada rodovia pelos trilhos (só geometria), pela semente dela. */
	private final Map<Long, List<Corte>> cortes = new LinkedHashMap<>(256, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, List<Corte>> mais) {
			return this.size() > GUARDADOS;
		}
	};

	/**
	 * O do mundo: as rodovias, os trilhos e as paradas candidatas (Estacoes) da malha. É o dono das exigências do greide (as
	 * cotas das passagens de nível e os trechos fixos): liga-se nele aqui, antes de qualquer rodovia ser pedida
	 * (Greide.ligarCotas, crítica 3.2).
	 */
	public PerfilDoTrilho(Greide greide, Povoados povoados, Ferrovias ferrovias) {
		this(greide, povoados::trechosPerto, ferrovias::trilhosPerto, linha -> {
			List<double[]> saida = new ArrayList<>();
			for (Estacoes.Estacao e : ferrovias.estacoes().paradasDaLinha(linha)) {
				saida.add(new double[] {e.estacao(), e.comprimento() / 2.0 + Estacoes.PLANO_ALEM});
			}
			return saida;
		});
		greide.ligarCotas(this::exigencias);
	}

	public PerfilDoTrilho(Greide greide, FonteDeRodovias rodovias, FonteDeTrilhos trilhos) {
		this(greide, rodovias, trilhos, SEM_PARADAS);
	}

	public PerfilDoTrilho(Greide greide, FonteDeRodovias rodovias, FonteDeTrilhos trilhos, FonteDeParadas paradas) {
		this.greide = greide;
		this.rodovias = rodovias;
		this.trilhos = trilhos;
		this.paradas = paradas;
	}

	// ============================================================================= o que os outros leem
	/** O perfil do trilho, calculado uma vez e guardado. */
	public Perfil perfil(Trilho t) {
		synchronized (this.perfis) {
			Perfil guardado = this.perfis.get(t.semente());
			if (guardado != null) {
				return guardado;
			}
		}
		Perfil p = this.calcular(t);
		synchronized (this.perfis) {
			Perfil antes = this.perfis.putIfAbsent(t.semente(), p);
			return antes != null ? antes : p;
		}
	}

	/** O topo do lastro (blocos, com fração) na estação s do trilho. */
	public double altura(Trilho t, double s) {
		return this.perfil(t).altura(s);
	}

	/**
	 * O topo do lastro do PERFIL em px (16 por bloco), de 2 em 2. ⚠ Desde a via contínua (07/10/2026) não é mais a altura
	 * do trilho construído: essa é a ObrasDoTrilho.topoDoLastro (as bordas de cada passo em px inteiros, a rampa da
	 * passagem de nível), que o chunk, o modelo e os trens usam. Esta fica para as medidas do perfil (a chave, os testes).
	 */
	public int topoDoTrilho(Trilho t, double s) {
		return topo(this.altura(t, s));
	}

	/** A altura (blocos) em px, de 2 em 2 (trilho.md seção 2: T_px = 2·round(8·altura)): a regra dos px, a única. */
	public static int topo(double altura) {
		return 2 * (int) Math.round(8 * altura);
	}

	public List<Passagem> passagens(Trilho t) {
		return this.perfil(t).passagens();
	}

	/**
	 * ⚑ AS EXIGÊNCIAS À RODOVIA (o ajuste do dono de 07/10/2026, "a cota do trilho manda", e a revisão de 08/10/2026): o
	 * greide final dela lê daqui (Greide.ligarCotas), e só daqui. De todo trilho que a corta (menos o do pátio), trilho a
	 * trilho na ordem da prioridade (Desenho.PRIORIDADE): primeiro os trechos FIXOS (cada POR_CIMA e POR_BAIXO, de
	 * sR − larguraNaRodovia a sR + larguraNaRodovia: a rodovia fica como o trilho a viu e mediu o vão), depois as COTAS (cada
	 * passagem de NÍVEL, o trecho plano [sR − planoNaRodovia, sR + planoNaRodovia] no greide da cota), cada grupo pela
	 * estação na rodovia. O perfil de cada trilho lê o greide BASE e as exigências dos de mais prioridade (a vista): o que
	 * ele escolheu cabe na mesma ordem aqui, e nada lê o greide final: sem ciclo. Vazia na rua, na ferrovia e com o
	 * trilhoManda falso.
	 */
	public List<Greide.Cota> exigencias(Trecho r) {
		if (!this.trilhoManda || r.rua() || r.ferrovia()) {
			return List.of();
		}
		return this.exigenciasDe(r, this.cortesDaRodovia(r), null);
	}

	/** Um trilho que corta uma rodovia, e o corte (Ferrovias.cortes: {estação no trilho, estação na rodovia, x, z, θ}). */
	private record Corte(Trilho trilho, double[] corte) {
		double sR() {
			return this.corte[1];
		}

		double teta() {
			return this.corte[4];
		}
	}

	/**
	 * Os cortes da rodovia por todos os trilhos a até PassagensDaRodovia.FOLGA dela (menos os do pátio), na ordem da
	 * prioridade dos trilhos e, em cada um, da estação na rodovia. Só geometria; guardados pela semente da rodovia.
	 */
	private List<Corte> cortesDaRodovia(Trecho r) {
		synchronized (this.cortes) {
			List<Corte> guardado = this.cortes.get(r.semente());
			if (guardado != null) {
				return guardado;
			}
		}
		List<Trilho> perto = new ArrayList<>(PassagensDaRodovia.trilhosPerto(r, this.trilhos));
		perto.sort(Desenho.PRIORIDADE);
		List<Corte> saida = new ArrayList<>();
		for (Trilho t : perto) {
			if (t.papel() == Papel.PATIO) {
				continue;
			}
			List<double[]> doTrilho = new ArrayList<>(Ferrovias.cortes(t.trecho(), r));
			doTrilho.sort(Comparator.comparingDouble(c -> c[1]));
			for (double[] c : doTrilho) {
				saida.add(new Corte(t, c));
			}
		}
		List<Corte> pronto = List.copyOf(saida);
		synchronized (this.cortes) {
			List<Corte> antes = this.cortes.putIfAbsent(r.semente(), pronto);
			return antes != null ? antes : pronto;
		}
	}

	/**
	 * As exigências dos cortes marcados (todos, com 'marcados' null), na ordem do greide final: trilho a trilho, os fixos e
	 * depois as cotas. Pede o perfil só dos trilhos com algum corte marcado.
	 */
	private List<Greide.Cota> exigenciasDe(Trecho r, List<Corte> lista, boolean[] marcados) {
		double borda = r.via().borda;
		List<Greide.Cota> saida = new ArrayList<>();
		int i = 0;
		while (i < lista.size()) {
			Trilho t = lista.get(i).trilho();
			int j = i;
			boolean algum = false;
			while (j < lista.size() && lista.get(j).trilho().semente() == t.semente()) {
				algum |= marcados == null || marcados[j];
				j++;
			}
			if (algum) {
				List<Greide.Cota> fixos = new ArrayList<>();
				List<Greide.Cota> cotas = new ArrayList<>();
				List<Passagem> passagens = this.perfil(t).passagens();
				for (int k = i; k < j; k++) {
					if (marcados != null && !marcados[k]) {
						continue;
					}
					Corte corte = lista.get(k);
					for (Passagem p : passagens) {
						Cruzamento c = p.cruzamento();
						if (c.trilho() || c.outro().semente() != r.semente() || Math.abs(c.sOutro() - corte.sR()) > 1e-6) {
							continue;
						}
						if (p.tipo() == Tipo.NIVEL) {
							double meia = planoNaRodovia(c.teta(), borda);
							cotas.add(new Greide.Cota(c.sOutro() - meia, c.sOutro() + meia, greideNaCota(p.asfalto())));
						} else if (p.tipo() == Tipo.POR_CIMA || p.tipo() == Tipo.POR_BAIXO) {
							double largura = larguraNaRodovia(c.teta(), borda);
							fixos.add(Greide.Cota.fixo(c.sOutro() - largura, c.sOutro() + largura));
						}
					}
				}
				saida.addAll(fixos);
				saida.addAll(cotas);
			}
			i = j;
		}
		return saida;
	}

	/**
	 * ⚑ A VISTA (a revisão de 08/10/2026; proposta do agente): a rodovia r como o trilho t a vê no corte dele (a estação sR,
	 * o ângulo θ): o greide base com as exigências dos trilhos de MAIS prioridade (Desenho.PRIORIDADE) perto, na ordem do
	 * greide final (Greide.Montagem). "Perto" é o fecho: os cortes cuja região (o alcance: a rampa da cota ou o fixo) encosta
	 * na deste ou na de um que já entrou; as regiões longe não se tocam (a conta da Montagem é só de perto), então a vista é
	 * o greide final ali, antes das exigências deste trilho. O de menos prioridade não entra: é ele que vê este. Sem ciclo:
	 * o perfil só pede o dos de mais prioridade. Com a vista ou o trilhoManda falsos (só nos testes), o greide base.
	 */
	private Greide.Montagem vista(Trilho t, Trecho r, double sR, double teta) {
		Greide.Montagem m = this.greide.montagem(r);
		if (!this.vista || !this.trilhoManda) {
			return m;
		}
		double borda = r.via().borda;
		List<Corte> deCima = new ArrayList<>();
		for (Corte k : this.cortesDaRodovia(r)) {
			if (k.trilho().semente() != t.semente() && Desenho.PRIORIDADE.compare(k.trilho(), t) < 0) {
				deCima.add(k);
			}
		}
		if (deCima.isEmpty()) {
			return m;
		}
		boolean[] marcados = new boolean[deCima.size()];
		List<double[]> uniao = new ArrayList<>();
		double a0 = alcanceNaRodovia(teta, borda);
		uniao.add(new double[] {sR - a0, sR + a0});
		boolean algum = false;
		for (boolean mudou = true; mudou;) {
			mudou = false;
			for (int i = 0; i < deCima.size(); i++) {
				if (marcados[i]) {
					continue;
				}
				double a = alcanceNaRodovia(deCima.get(i).teta(), borda);
				double de = deCima.get(i).sR() - a;
				double ate = deCima.get(i).sR() + a;
				for (double[] u : uniao) {
					if (de <= u[1] + 2 * Greide.ENCOSTA && ate >= u[0] - 2 * Greide.ENCOSTA) {
						marcados[i] = true;
						uniao.add(new double[] {de, ate});
						mudou = true;
						algum = true;
						break;
					}
				}
			}
		}
		if (algum) {
			for (Greide.Cota c : this.exigenciasDe(r, deCima, marcados)) {
				m.por(c);
			}
		}
		return m;
	}

	public Obra obra(Trilho t, double s) {
		return this.perfil(t).obra(s);
	}

	/** O topo do asfalto onde o greide é h: o bloco inteiro, ou a laje se a fração passa de meio (a regra da Estrada; Frota.degrau). */
	public static double degrau(double h) {
		return Math.floor(h) + 1 + (h - Math.floor(h) >= 0.5 ? 0.5 : 0);
	}

	// ======================================================================================= a conta
	private Perfil calcular(Trilho t) {
		Trecho tr = t.trecho();
		double comprimento = tr.comprimento();
		if (t.papel() == Papel.PATIO) {
			double h = t.alturaA();
			return new Perfil(t.semente(), new double[] {0, comprimento}, new double[] {h, h}, new double[] {h, h},
					List.of(new TrechoDeObra(0, comprimento, Obra.PATIO)), List.of(), List.of());
		}
		boolean ramal = t.papel() == Papel.RAMAL;
		double sub = ramal ? Ferrovias.SUBIDA_RAMAL : Ferrovias.SUBIDA_LINHA;
		double ponta = ramal ? PONTA_RAMAL : PONTA_LINHA;

		// 1. o natural, nas estações regulares
		int n = Math.max(1, (int) Math.ceil(comprimento / PASSO));
		double passo = comprimento / n;
		double[] sReg = new double[n + 1];
		double[] cru = new double[n + 1];
		for (int i = 0; i <= n; i++) {
			sReg[i] = i == n ? comprimento : i * passo;
			double[] p = Povoados.pontoNaEstacao(tr, sReg[i]);
			cru[i] = this.greide.chaoEm((int) Math.floor(p[0]), (int) Math.floor(p[1])) + 1;
		}
		double[] natReg = natural(cru);

		// 2. as pontas
		List<Restricao> aceitas = new ArrayList<>();
		List<double[]> somas = new ArrayList<>();   // {centro s0, s1, valor, alcance}
		double hA;
		if (ramal) {
			Perfil mae = this.perfil(t.mae());
			hA = mae.altura(t.agulha());
			double hA16 = mae.altura(t.agulha() + t.sentido() * SEGUE_A_MAE);
			aceitas.add(new Restricao(0, 0, hA, hA));
			somas.add(new double[] {0, 0, hA, ponta});
			Restricao segue = new Restricao(SEGUE_A_MAE, SEGUE_A_MAE, hA16, hA16);
			if (compativel(segue, aceitas, sub)) {
				aceitas.add(segue);
				somas.add(new double[] {SEGUE_A_MAE, SEGUE_A_MAE, hA16, 64});
			}
		} else {
			// a linha: plana em H nos primeiros PONTA_PLANA blocos (na chave, os dormentes dela ainda tocam os do tronco)
			hA = t.alturaA();
			aceitas.add(new Restricao(0, Ferrovias.PONTA_PLANA, hA, hA));
			somas.add(new double[] {0, Ferrovias.PONTA_PLANA, hA, ponta});
		}
		double fimB = ramal ? Math.max(SEGUE_A_MAE + 1, comprimento - Ferrovias.PLATAFORMA) : comprimento - Ferrovias.PONTA_PLANA;
		double hB = alcancavel(t.alturaB(), fimB, comprimento, aceitas, sub);
		if (ramal) {
			// a plataforma do ramal acaba no para-choque, que só tem as alturas de 2 em 2 px (GeometriaDoTrilho.nivelDoParaChoque)
			hB = noPar(hB, fimB, comprimento, aceitas, sub);
		}
		aceitas.add(new Restricao(fimB, comprimento, hB, hB));
		somas.add(new double[] {fimB, comprimento, hB, ponta});

		// 3. os cruzamentos e as passagens
		List<Passagem> passagens = new ArrayList<>();
		List<double[]> zonasDeCima = new ArrayList<>();
		List<double[]> zonasDeNivel = new ArrayList<>();
		List<Nivel> niveis = new ArrayList<>();
		List<Opcoes> fila = new ArrayList<>();
		for (Cruzamento c : this.cruzamentos(t)) {
			if (c.trilho()) {
				passagens.add(new Passagem(c, Tipo.CORTADA, Double.NaN, zonaDaCortada(c)));
				continue;
			}
			fila.add(this.opcoes(t, c, sReg, natReg, comprimento));
		}
		fila.sort(Comparator.comparingDouble(Opcoes::ajuste).thenComparingDouble(o -> o.cruzamento().sTrilho()));
		for (Opcoes o : fila) {
			Passagem feita = null;
			for (int k = 0; k < o.tipos().size() && feita == null; k++) {
				Restricao r = o.restricoes().get(k);
				if (!compativel(r, aceitas, sub)) {
					continue;
				}
				aceitas.add(r);
				Tipo tipo = o.tipos().get(k);
				double meio = (r.s0() + r.s1()) / 2;
				double nat = interpolar(sReg, natReg, meio);
				// o NÍVEL com a cota do trilho: o natural trazido para dentro da faixa que a rodovia alcança (dentro dela, nada)
				double alvo = tipo == Tipo.NIVEL ? (o.faixa() != null ? Math.max(r.lo(), Math.min(r.hi(), nat)) : r.lo())
						: tipo == Tipo.POR_CIMA ? Math.max(nat, r.lo()) : Math.min(nat, r.hi());
				somas.add(new double[] {r.s0(), r.s1(), alvo, Math.max(64, 1.5 * Math.abs(alvo - nat) / sub)});
				feita = new Passagem(o.cruzamento(), tipo, o.asfalto(), o.zonas()[k]);
				if (tipo == Tipo.POR_CIMA) {
					zonasDeCima.add(new double[] {r.s0(), r.s1()});
				} else if (tipo == Tipo.NIVEL) {
					zonasDeNivel.add(new double[] {o.cruzamento().sTrilho() - o.zonas()[k], o.cruzamento().sTrilho() + o.zonas()[k]});
					if (o.faixa() != null) {
						niveis.add(new Nivel(o.cruzamento(), aceitas.size() - 1, somas.size() - 1, o.faixa()[0], o.faixa()[1], r.s0(), r.s1(),
								interpolar(sReg, natReg, o.cruzamento().sTrilho())));
					}
				}
			}
			passagens.add(feita != null ? feita : new Passagem(o.cruzamento(), Tipo.CORTADA, o.asfalto(), o.zonaDaCortada()));
		}

		// 3b. as paradas ao lado (M4A1b, Estacoes): o trecho plano da plataforma na altura do natural arredondada, depois das
		// passagens; longe de qualquer cruzamento e das pontas. A que não couber com as já aceitas fica sem parada.
		List<double[]> paradas = new ArrayList<>();
		if (!ramal) {
			for (double[] pa : this.paradas.daLinha(t)) {
				double sc = pa[0];
				double hp = Math.round(interpolar(sReg, natReg, sc));
				Restricao r = new Restricao(sc - pa[1], sc + pa[1], hp, hp);
				boolean longe = r.s0() > ponta && r.s1() < comprimento - ponta;
				for (Passagem p : passagens) {
					longe &= p.cruzamento().sTrilho() + p.zona() + 20 < r.s0() || p.cruzamento().sTrilho() - p.zona() - 20 > r.s1();
				}
				if (!longe || !compativel(r, aceitas, sub)) {
					continue;
				}
				aceitas.add(r);
				somas.add(new double[] {r.s0(), r.s1(), hp, Math.max(64, 1.5 * Math.abs(hp - interpolar(sReg, natReg, sc)) / sub)});
				paradas.add(new double[] {sc, hp});
			}
		}

		// 4 e 4b. o greide: a soma da diferença, o envelope e o greide linear
		double[][] g = this.greide(sReg, natReg, aceitas, somas, comprimento, sub, ramal);
		// 4c. a cota de cada passagem de NÍVEL (07/10/2026, "a cota do trilho manda"): o trecho plano na cota inteira mais perto
		// do greide da primeira passada, e o greide de novo com ele
		if (!niveis.isEmpty()) {
			planos(niveis, aceitas, somas, g, sub);
			g = this.greide(sReg, natReg, aceitas, somas, comprimento, sub, ramal);
			for (Nivel nv : niveis) {
				if (!nv.plano) {
					// nenhuma cota coube plana: a mais perto do greide, e a rampa do ObrasDoTrilho emenda a diferença
					nv.cota = Math.max(nv.de, Math.min(nv.ate, (int) Math.round(interpolar(g[0], g[1], nv.sTrilho()) + ObrasDoTrilho.EMBUTIDO)));
				}
			}
			for (int i = 0; i < passagens.size(); i++) {
				Passagem p = passagens.get(i);
				for (Nivel nv : niveis) {
					if (nv.cruzamento == p.cruzamento()) {
						passagens.set(i, new Passagem(p.cruzamento(), Tipo.NIVEL, nv.cota, p.zona()));
					}
				}
			}
		}
		passagens.sort(Comparator.comparingDouble(p -> p.cruzamento().sTrilho()));
		double[] s = g[0];
		double[] h = g[1];
		double[] nat = new double[s.length];
		for (int i = 0; i < s.length; i++) {
			nat[i] = interpolar(sReg, natReg, s[i]);
		}

		// 5. as obras
		List<TrechoDeObra> obras = obras(s, h, sReg, cru, comprimento, zonasDeCima, zonasDeNivel);
		return new Perfil(t.semente(), s, h, nat, List.copyOf(obras), List.copyOf(passagens), List.copyOf(paradas));
	}

	/**
	 * Os passos 4 e 4b: as estações finais (as regulares e as pontas das restrições), a soma da diferença, o envelope e o
	 * greide linear (o ajuste do dono de 07/10/2026: o fio esticado no corredor de ±FOLGA_DO_GREIDE em volta do greide de
	 * cima, preso nas restrições, com as curvas verticais; a ida e a volta do envelope de novo, por garantia). {estações, alturas}.
	 */
	private double[][] greide(double[] sReg, double[] natReg, List<Restricao> aceitas, List<double[]> somas, double comprimento, double sub,
			boolean ramal) {
		TreeSet<Double> conjunto = new TreeSet<>();
		for (double s : sReg) {
			conjunto.add(s);
		}
		for (Restricao r : aceitas) {
			conjunto.add(Math.max(0, Math.min(comprimento, r.s0())));
			conjunto.add(Math.max(0, Math.min(comprimento, r.s1())));
		}
		double[] s = new double[conjunto.size()];
		int k = 0;
		for (double v : conjunto) {
			s[k++] = v;
		}
		double[] h = new double[s.length];
		for (int i = 0; i < s.length; i++) {
			h[i] = interpolar(sReg, natReg, s[i]);
		}
		for (double[] soma : somas) {
			double centro = interpolar(s, h, (soma[0] + soma[1]) / 2);
			double dif = soma[2] - centro;
			for (int i = 0; i < s.length; i++) {
				double fora = Math.max(0, Math.max(soma[0] - s[i], s[i] - soma[1]));
				h[i] += dif * (1 - Greide.suave(fora / soma[3]));
			}
		}
		limitar(s, h, sub, aceitas);
		if (this.linear) {
			double[][] linear = linearizar(s, h, sub, aceitas, ramal ? RAIO_VERTICAL_RAMAL : RAIO_VERTICAL);
			s = linear[0];
			h = linear[1];
			limitar(s, h, sub, aceitas);
		}
		return new double[][] {s, h};
	}

	/**
	 * Uma passagem de NÍVEL com a cota do trilho: o cruzamento, onde ficam a restrição e a soma dela (nas listas), a faixa de
	 * cotas que a rodovia alcança [de, ate], o trecho plano no trilho [s0, s1], o natural ali e, depois da segunda passada, a
	 * cota escolhida e se o trecho ficou plano nela.
	 */
	private static final class Nivel {
		final Cruzamento cruzamento;
		final int restricao;
		final int soma;
		final int de;
		final int ate;
		final double s0;
		final double s1;
		final double natural;
		int cota;
		boolean plano;

		Nivel(Cruzamento cruzamento, int restricao, int soma, int de, int ate, double s0, double s1, double natural) {
			this.cruzamento = cruzamento;
			this.restricao = restricao;
			this.soma = soma;
			this.de = de;
			this.ate = ate;
			this.s0 = s0;
			this.s1 = s1;
			this.natural = natural;
		}

		double sTrilho() {
			return this.cruzamento.sTrilho();
		}
	}

	/**
	 * A SEGUNDA PASSADA da passagem de NÍVEL (07/10/2026, "a cota do trilho manda"; proposta do agente): cada uma, na ordem em
	 * que entrou, escolhe a cota (o topo inteiro do asfalto, dentro da faixa que a rodovia alcança) mais perto do greide da
	 * primeira passada (g) e troca a faixa pelo trecho plano em cota − EMBUTIDO (o topo do trilho de lastro no do trilho
	 * embutido), se ele couber com todas as outras restrições (o teste aos pares); senão, a cota seguinte mais perto. Nenhuma
	 * cabe: fica a faixa (o trilho não fica plano ali, e a rampa do ObrasDoTrilho emenda a diferença até a pista).
	 */
	private static void planos(List<Nivel> niveis, List<Restricao> aceitas, List<double[]> somas, double[][] g, double sub) {
		for (Nivel nv : niveis) {
			double alvo = interpolar(g[0], g[1], nv.sTrilho()) + ObrasDoTrilho.EMBUTIDO;
			List<Integer> cotas = new ArrayList<>();
			for (int c = nv.de; c <= nv.ate; c++) {
				cotas.add(c);
			}
			cotas.sort(Comparator.comparingDouble((Integer c) -> Math.abs(c - alvo)).thenComparingInt(c -> c));
			List<Restricao> outras = new ArrayList<>(aceitas);
			outras.remove(nv.restricao);
			for (int c : cotas) {
				double lastro = c - ObrasDoTrilho.EMBUTIDO;
				Restricao plano = new Restricao(nv.s0, nv.s1, lastro, lastro);
				if (compativel(plano, outras, sub)) {
					aceitas.set(nv.restricao, plano);
					somas.set(nv.soma, new double[] {nv.s0, nv.s1, lastro, Math.max(64, 1.5 * Math.abs(lastro - nv.natural) / sub)});
					nv.cota = c;
					nv.plano = true;
					break;
				}
			}
		}
	}

	/**
	 * O GREIDE LINEAR (o ajuste do dono de 07/10/2026, antes do M4A2: "poderíamos tornar a linha mais linear"; proposta do
	 * agente): o greide (s, h) já respeita as restrições e a subida, mas segue o chão de perto e faz lombadas curtas. Aqui:
	 * 1. o corredor: em cada estação, de h − FOLGA_DO_GREIDE a h + FOLGA_DO_GREIDE, alargado até a altura de cada trecho
	 *    plano (o pino: a cota do NÍVEL, a parada, a ponta) a até 2·FOLGA_DO_GREIDE/subida dele (a revisão de 08/10/2026:
	 *    sem isso, onde o natural sobe depois do trecho plano, a borda do corredor passava uma fração de bloco acima dele e o
	 *    fio subia 1 px até ela e voltava), e apertado pelas restrições aceitas (as pontas e as plataformas planas, os pinos
	 *    do NÍVEL, o vão do POR_CIMA e do POR_BAIXO);
	 * 2. o FIO ESTICADO nele (FioEsticado.esticar): retas longas de subida constante, que só dobram encostadas numa borda; a
	 *    subida máxima continua valendo (o greide de cima cabe no corredor) e a lombada mais curta passa de
	 *    FOLGA_DO_GREIDE / subida dos dois lados (80 blocos na linha) a não ser entre duas passagens presas;
	 * 3. as CURVAS VERTICAIS (FioEsticado.curvas): a parábola em cada dobra, de raio·|Δg| blocos, que só fica onde não sai de
	 *    nenhuma restrição (num pino, a dobra fica seca).
	 * Devolve {estações, alturas}: os vértices, as curvas e as estações de antes (as pontas de cada restrição continuam).
	 */
	static double[][] linearizar(double[] s, double[] h, double sub, List<Restricao> aceitas, double raio) {
		int n = s.length;
		double[] lo = new double[n];
		double[] hi = new double[n];
		double perto = 2 * FOLGA_DO_GREIDE / sub;
		for (int i = 0; i < n; i++) {
			lo[i] = h[i] - FOLGA_DO_GREIDE;
			hi[i] = h[i] + FOLGA_DO_GREIDE;
			// perto de um trecho plano (o pino: a cota, a parada, a ponta), o corredor contém a altura dele: o fio pode seguir
			// reto do pino em vez de subir (ou descer) uma fração de bloco até a borda do corredor e voltar (a revisão de
			// 08/10/2026: a lombada de 1 px que sobrava no chão áspero)
			Restricao aqui = new Restricao(s[i], s[i], 0, 0);
			for (Restricao r : aceitas) {
				if (r.lo() == r.hi() && dist(aqui, r) <= perto) {
					lo[i] = Math.min(lo[i], r.lo());
					hi[i] = Math.max(hi[i], r.hi());
				}
			}
			for (Restricao r : aceitas) {
				if (s[i] >= r.s0() - 1e-9 && s[i] <= r.s1() + 1e-9) {
					lo[i] = Math.max(lo[i], r.lo());
					hi[i] = Math.min(hi[i], r.hi());
				}
			}
			// o greide de cima está no corredor (a conta do fio precisa disso)
			lo[i] = Math.min(lo[i], h[i]);
			hi[i] = Math.max(hi[i], h[i]);
		}
		double[][] fio = FioEsticado.esticar(s, lo, hi, h[0], h[n - 1]);
		double[][] curvas = FioEsticado.curvas(fio[0], fio[1], raio, DESVIO_DA_CURVA, CURVA_MINIMA, PASSO_DA_CURVA, (s0, s1, f) -> {
			for (Restricao r : aceitas) {
				double de = Math.max(s0, r.s0());
				double ate = Math.min(s1, r.s1());
				if (de > ate + 1e-9) {
					continue;
				}
				for (double e = de;; e = Math.min(ate, e + 0.5)) {
					double v = f.applyAsDouble(e);
					if (v < r.lo() - 1e-9 || v > r.hi() + 1e-9) {
						return false;
					}
					if (e >= ate) {
						break;
					}
				}
			}
			return true;
		});
		// as estações de antes (as pontas das restrições, as regulares) entram com a altura do greide linear
		TreeSet<Double> todas = new TreeSet<>();
		for (double v : curvas[0]) {
			todas.add(v);
		}
		for (double v : s) {
			todas.add(v);
		}
		double[] ss = new double[todas.size()];
		double[] hh = new double[ss.length];
		int k = 0;
		for (double v : todas) {
			ss[k] = v;
			hh[k] = interpolar(curvas[0], curvas[1], v);
			k++;
		}
		return new double[][] {ss, hh};
	}

	/** O valor desejado na ponta B, trazido para dentro do que a subida alcança a partir das restrições aceitas. */
	private static double alcancavel(double desejado, double s0, double s1, List<Restricao> aceitas, double sub) {
		double lo = Double.NEGATIVE_INFINITY;
		double hi = Double.POSITIVE_INFINITY;
		Restricao aqui = new Restricao(s0, s1, 0, 0);
		for (Restricao r : aceitas) {
			double d = dist(aqui, r);
			lo = Math.max(lo, r.lo() - sub * d);
			hi = Math.min(hi, r.hi() + sub * d);
		}
		return Math.max(lo, Math.min(hi, desejado));
	}

	/** A altura h levada para o múltiplo de 1/8 de bloco (2 px) mais perto que a subida alcança; se nenhum couber, h. */
	private static double noPar(double h, double s0, double s1, List<Restricao> aceitas, double sub) {
		double lo = alcancavel(Double.NEGATIVE_INFINITY, s0, s1, aceitas, sub);
		double hi = alcancavel(Double.POSITIVE_INFINITY, s0, s1, aceitas, sub);
		double perto = Math.round(8 * h) / 8.0;
		for (double c : new double[] {perto, perto - 0.125, perto + 0.125}) {
			if (c >= lo - 1e-9 && c <= hi + 1e-9) {
				return c;
			}
		}
		return h;
	}

	/** O natural: a mediana das 7 em volta e a média com peso no meio em ±JANELA, com o espelho nas pontas. */
	static double[] natural(double[] cru) {
		int n = cru.length - 1;
		int borda = MEIA_MEDIANA + JANELA;
		double[] estendido = new double[n + 1 + 2 * borda];
		System.arraycopy(cru, 0, estendido, borda, n + 1);
		for (int j = 1; j <= borda; j++) {
			estendido[borda - j] = 2 * cru[0] - cru[Math.min(n, j)];
			estendido[borda + n + j] = 2 * cru[n] - cru[n - Math.min(n, j)];
		}
		double[] mediana = new double[n + 1 + 2 * JANELA];
		double[] janela = new double[2 * MEIA_MEDIANA + 1];
		for (int i = -JANELA; i <= n + JANELA; i++) {
			for (int j = -MEIA_MEDIANA; j <= MEIA_MEDIANA; j++) {
				janela[j + MEIA_MEDIANA] = estendido[i + j + borda];
			}
			Arrays.sort(janela);
			mediana[i + JANELA] = janela[MEIA_MEDIANA];
		}
		double[] h = new double[n + 1];
		for (int i = 0; i <= n; i++) {
			double soma = 0;
			double pesos = 0;
			for (int j = -JANELA; j <= JANELA; j++) {
				double peso = 1 - Math.abs(j) / (JANELA + 1.0);
				soma += peso * mediana[i + j + JANELA];
				pesos += peso;
			}
			h[i] = soma / pesos;
		}
		return h;
	}

	/**
	 * As opções de um cruzamento com rodovia, na ordem de tentar, e o que precisa para cada uma. 'faixa': no NÍVEL com a cota
	 * do trilho, as cotas {de, até} que a rodovia alcança (null sem ele, ou na regra de antes).
	 */
	private record Opcoes(Cruzamento cruzamento, List<Tipo> tipos, List<Restricao> restricoes, double[] zonas, double ajuste, double asfalto,
			double zonaDaCortada, int[] faixa) {
	}

	/**
	 * O TRECHO PLANO DA PASSAGEM DE NÍVEL no trilho (a meia extensão, em estações do trilho; 07/10/2026): a pista e o acostamento
	 * da rodovia mais 1 bloco, na largura da seção do trilho (Ferrovias.MEIA_LARGURA). Aí o topo do lastro fica na cota − EMBUTIDO.
	 */
	public static double planoNoTrilho(double teta, double borda) {
		double sen = StrictMath.sin(StrictMath.toRadians(Math.max(1e-3, teta)));
		double cot = StrictMath.cos(StrictMath.toRadians(Math.max(1e-3, teta))) / sen;
		return (borda + 1) / sen + Ferrovias.MEIA_LARGURA * Math.abs(cot);
	}

	/**
	 * O TRECHO PLANO DA PASSAGEM DE NÍVEL na rodovia (a meia extensão, em estações dela): por onde a seção do trilho (mais 1
	 * bloco) atravessa a rodovia de borda a borda (mais 1). Cobre a projeção do trecho plano do trilho: o asfalto em volta do
	 * trilho embutido fica todo no bloco da cota.
	 */
	public static double planoNaRodovia(double teta, double borda) {
		double sen = StrictMath.sin(StrictMath.toRadians(Math.max(1e-3, teta)));
		double cot = StrictMath.cos(StrictMath.toRadians(Math.max(1e-3, teta))) / sen;
		return (Ferrovias.MEIA_LARGURA + 1) / sen + (borda + 1) * Math.abs(cot);
	}

	/** O topo do lastro no trecho plano da passagem de NÍVEL de cota dada: o topo do trilho de lastro no do trilho embutido. */
	public static double lastroNaCota(double cota) {
		return cota - ObrasDoTrilho.EMBUTIDO;
	}

	/** O greide da rodovia no trecho plano da cota (o bloco inteiro do asfalto com o topo nela, sem laje). */
	public static double greideNaCota(double cota) {
		return cota - 1 + Greide.NO_BLOCO;
	}

	/**
	 * A meia extensão (em estações da rodovia) por onde a seção do trilho (Ferrovias.MEIA_LARGURA) passa sobre ou sob a pista
	 * e o acostamento mais 1 bloco: onde o POR_CIMA e o POR_BAIXO medem a rodovia, e o trecho FIXO dela (a revisão de 08/10/2026).
	 */
	public static double larguraNaRodovia(double teta, double borda) {
		double sen = StrictMath.sin(StrictMath.toRadians(Math.max(1e-3, teta)));
		double cot = StrictMath.cos(StrictMath.toRadians(Math.max(1e-3, teta))) / sen;
		return Ferrovias.MEIA_LARGURA / sen + (borda + 1) * Math.abs(cot);
	}

	/**
	 * Até onde (em estações da rodovia, de cada lado do corte) a exigência de um corte de ângulo θ pode mexer nela: a rampa da
	 * cota (o trecho plano e o ALCANCE_DA_RAMPA) ou o fixo, o maior, mais 1 bloco. O fecho da vista anda por isto.
	 */
	static double alcanceNaRodovia(double teta, double borda) {
		return Math.max(planoNaRodovia(teta, borda) + Greide.ALCANCE_DA_RAMPA, larguraNaRodovia(teta, borda)) + 1;
	}

	/**
	 * As cotas (os topos inteiros do asfalto) que a rodovia alcança na passagem: o trecho plano dela [sR − meia, sR + meia] no
	 * greide da cota, que cabe na rodovia como o trilho a vê (Greide.Montagem.cabe: o ajuste, a rampa que acaba, dentro da
	 * rodovia, longe dos fixos e no cone das cotas dos trilhos de mais prioridade) e sem virar ponte ali (a conta da Estrada,
	 * pelo chão cru no meio da pista); a faixa contínua delas que tem a mais perto de 'alvo', {de, até}, ou null.
	 */
	private int[] cotasPossiveis(Trecho r, Greide.Montagem m, double sR, double meia, double alvo) {
		double s0 = sR - meia;
		double s1 = sR + meia;
		if (s0 < 0 || s1 > r.comprimento()) {
			return null;
		}
		// o chão cru a cada 4 blocos (cada medida custa ~2 ms no jogo; o greide base já é a média de ±32)
		int chao = Integer.MAX_VALUE;
		for (double u = s0;; u = Math.min(s1, u + 4)) {
			chao = Math.min(chao, this.greide.chaoNoMeio(r, u));
			if (u >= s1) {
				break;
			}
		}
		double a = m.altura(sR);
		int de = (int) Math.floor(a - Greide.AJUSTE_NA_PASSAGEM);
		int ate = (int) Math.ceil(a + Greide.AJUSTE_NA_PASSAGEM) + 2;
		boolean[] cabe = new boolean[ate - de + 1];
		int melhor = -1;
		for (int i = 0; i < cabe.length; i++) {
			int cota = de + i;
			// a Estrada faz ponte onde ⌊greide⌋ − chão − 1 > VAO_DA_PONTE: na cota, ⌊greide⌋ = cota − 1
			cabe[i] = cota - 1 - chao - 1 <= Estrada.VAO_DA_PONTE && m.cabe(new Greide.Cota(s0, s1, greideNaCota(cota)));
			if (cabe[i] && (melhor < 0 || Math.abs(cota - alvo) < Math.abs(de + melhor - alvo))) {
				melhor = i;
			}
		}
		if (melhor < 0) {
			return null;
		}
		int i0 = melhor;
		int i1 = melhor;
		while (i0 > 0 && cabe[i0 - 1]) {
			i0--;
		}
		while (i1 + 1 < cabe.length && cabe[i1 + 1]) {
			i1++;
		}
		return new int[] {de + i0, de + i1};
	}

	/**
	 * O tipo pela regra da cancela (critica 2.4): os números de Δ, θ, a rampa e a ponte, na rodovia como o trilho t a vê (a
	 * vista: o greide base com as exigências dos trilhos de mais prioridade perto; a revisão de 08/10/2026). O POR_CIMA e o
	 * POR_BAIXO medem o vão nela, e ela não muda mais ali: vira o trecho fixo (exigencias).
	 */
	private Opcoes opcoes(Trilho t, Cruzamento c, double[] sReg, double[] natReg, double comprimento) {
		Trecho r = c.outro();
		double sR = c.sOutro();
		double teta = Math.max(1e-3, c.teta());
		Greide.Montagem m = this.vista(t, r, sR, teta);
		double a = m.altura(sR);
		double topo = degrau(a);
		double nat = interpolar(sReg, natReg, c.sTrilho());
		double delta = nat - topo;
		double sen = StrictMath.sin(StrictMath.toRadians(teta));
		double cot = StrictMath.cos(StrictMath.toRadians(teta)) / sen;
		double borda = r.via().borda;
		double rampa = Math.abs(m.altura(sR + borda * cot) - m.altura(sR - borda * cot));
		boolean ponteAqui = this.ponte(r, m, sR);
		boolean pontes = ponteAqui && this.ponte(r, m, sR + Ferrovias.MEIA_LARGURA / sen) && this.ponte(r, m, sR - Ferrovias.MEIA_LARGURA / sen);
		double largura = larguraNaRodovia(teta, borda);
		// o maior e o menor greide debaixo da seção do trilho, exatos (nas pontas e onde a linha dobra)
		double[] extremos = m.extremos(sR - largura, sR + largura);
		double maximo = degrau(extremos[1]);
		double minimo = extremos[0];
		double sT = c.sTrilho();
		double absCot = Math.abs(cot);
		List<Tipo> tipos = new ArrayList<>();
		List<Restricao> restricoes = new ArrayList<>();
		List<Double> zonas = new ArrayList<>();
		List<Double> ajustes = new ArrayList<>();
		if (pontes) {
			double hi = Math.floor(minimo) - VAO_POR_BAIXO;
			double ajuste = Math.max(0, nat - hi);
			double zona = (borda + 2) / sen + Ferrovias.MEIA_LARGURA * absCot;
			if (ajuste <= AJUSTE_MAXIMO) {
				tipos.add(Tipo.POR_BAIXO);
				restricoes.add(new Restricao(Math.max(0, sT - zona), Math.min(comprimento, sT + zona), Double.NEGATIVE_INFINITY, hi));
				zonas.add(zona);
				ajustes.add(ajuste);
			}
		}
		int[] faixa = null;
		if (this.trilhoManda) {
			// a cota do trilho manda (07/10/2026): a faixa de cotas que a rodovia alcança, e o trilho a até Δ dela
			if (!ponteAqui && teta >= ANGULO_NIVEL) {
				int[] cotas = this.cotasPossiveis(r, m, sR, planoNaRodovia(teta, borda), nat + ObrasDoTrilho.EMBUTIDO);
				double lo = cotas == null ? 0 : lastroNaCota(cotas[0]);
				double hi = cotas == null ? 0 : lastroNaCota(cotas[1]);
				double d = nat > hi ? nat - hi : nat < lo ? nat - lo : 0;
				if (cotas != null && d >= DELTA_DE && d <= DELTA_ATE) {
					double meia = planoNoTrilho(teta, borda);
					tipos.add(Tipo.NIVEL);
					restricoes.add(new Restricao(Math.max(0, sT - meia), Math.min(comprimento, sT + meia), lo, hi));
					zonas.add((borda + Estrada.TALUDE) / sen + Ferrovias.MEIA_LARGURA * absCot + 2);
					ajustes.add(Math.abs(d));
					faixa = cotas;
				}
			}
		} else if (!ponteAqui && teta >= ANGULO_NIVEL && rampa <= RAMPA_MAXIMA && delta >= DELTA_DE && delta <= DELTA_ATE) {
			// a regra de antes (só para a medida): o topo do lastro preso no topo do asfalto da rodovia
			tipos.add(Tipo.NIVEL);
			restricoes.add(new Restricao(sT, sT, topo, topo));
			zonas.add((borda + Estrada.TALUDE) / sen + Ferrovias.MEIA_LARGURA * absCot + 2);
			ajustes.add(Math.abs(delta));
		}
		double lo = maximo + VAO_POR_CIMA;
		double ajusteCima = Math.max(0, lo - nat);
		if (teta >= ANGULO_CIMA && ajusteCima <= AJUSTE_MAXIMO) {
			double zona = (borda + 1) / sen + Ferrovias.MEIA_LARGURA * absCot;
			tipos.add(Tipo.POR_CIMA);
			restricoes.add(new Restricao(Math.max(0, sT - zona), Math.min(comprimento, sT + zona), lo, Double.POSITIVE_INFINITY));
			zonas.add(zona);
			ajustes.add(ajusteCima);
		}
		double[] z = new double[zonas.size()];
		for (int i = 0; i < z.length; i++) {
			z[i] = zonas.get(i);
		}
		double ajuste = ajustes.isEmpty() ? Double.MAX_VALUE : ajustes.get(0);
		return new Opcoes(c, tipos, restricoes, z, ajuste, topo, (borda + Estrada.TALUDE) / sen + Ferrovias.MEIA_LARGURA * absCot, faixa);
	}

	/** A zona da passagem cortada por outro trilho: a largura dele mais a berma, de cada lado. */
	private static double zonaDaCortada(Cruzamento c) {
		double sen = Math.max(0.05, StrictMath.sin(StrictMath.toRadians(c.teta())));
		return (Ferrovias.MEIA_LARGURA + 8) / sen;
	}

	/**
	 * A rodovia (como o trilho a vê: a montagem m) está em ponte na estação? A conta da Estrada.construir: o asfalto
	 * arredondado para baixo (o bloco dele), e o vão até o chão cru passa do VAO_DA_PONTE. ⛑ 07/10/2026, a revisão: a
	 * cancela.md (seção 2) dava a conta com a fração (a − chão − 1 > 4); com o asfalto em 70,6 sobre o chão 65, o perfil via
	 * ponte (4,6) onde a Estrada faz aterro (70 − 65 − 1 = 4), recusava o NIVEL e podia pôr o POR_BAIXO numa vala debaixo do
	 * aterro maciço.
	 */
	private boolean ponte(Trecho r, Greide.Montagem m, double s) {
		double e = Math.max(0, Math.min(r.comprimento(), s));
		return Math.floor(m.altura(e)) - this.greide.chaoNoMeio(r, e) - 1 > Estrada.VAO_DA_PONTE;
	}

	/**
	 * Os cruzamentos do trilho com as rodovias e com os outros trilhos (só os de prioridade maior: o de menor prioridade
	 * fica CORTADA; a mãe e o filho na agulha não contam), pela estação no trilho. Só geometria: o trilho em pedaços de
	 * 1.024 blocos, as rodovias perto de cada pedaço (pela semente, sem repetir) e Ferrovias.cortes.
	 */
	public List<Cruzamento> cruzamentos(Trilho t) {
		Trecho tr = t.trecho();
		Map<Long, Trecho> rodovias = new TreeMap<>();
		Map<Long, Trilho> outros = new TreeMap<>();
		double comprimento = tr.comprimento();
		for (double s0 = 0; s0 < comprimento; s0 += 1024) {
			double[] cx = caixa(tr, s0, Math.min(comprimento, s0 + 1024));
			int x0 = (int) Math.floor(cx[0]);
			int z0 = (int) Math.floor(cx[1]);
			int x1 = (int) Math.ceil(cx[2]);
			int z1 = (int) Math.ceil(cx[3]);
			for (Trecho r : this.rodovias.perto(x0, z0, x1, z1, 8)) {
				if (!r.rua() && !r.ferrovia()) {
					rodovias.putIfAbsent(r.semente(), r);
				}
			}
			for (Trilho o : this.trilhos.perto(x0, z0, x1, z1, 8)) {
				if (o.semente() != t.semente() && o.papel() != Papel.PATIO && Desenho.PRIORIDADE.compare(o, t) < 0) {
					outros.putIfAbsent(o.semente(), o);
				}
			}
		}
		List<Cruzamento> saida = new ArrayList<>();
		for (Trecho r : rodovias.values()) {
			for (double[] c : Ferrovias.cortes(tr, r)) {
				saida.add(new Cruzamento(r, false, c[0], c[1], c[2], c[3], c[4]));
			}
		}
		for (Trilho o : outros.values()) {
			for (double[] c : Ferrovias.cortes(tr, o.trecho())) {
				boolean naAgulha = t.mae() != null && t.mae().semente() == o.semente() && c[0] < SEGUE_A_MAE + 64;
				if (!naAgulha) {
					saida.add(new Cruzamento(o.trecho(), true, c[0], c[1], c[2], c[3], c[4]));
				}
			}
		}
		saida.sort(Comparator.comparingDouble(Cruzamento::sTrilho));
		return saida;
	}

	/** A caixa {x0, z0, x1, z1} dos pontos do trecho entre as estações s0 e s1. */
	private static double[] caixa(Trecho t, double s0, double s1) {
		double[] c = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		for (int i = 0; i < t.xs().length; i++) {
			boolean dentro = t.s()[i] >= s0 && t.s()[i] <= s1 || i + 1 < t.xs().length && t.s()[i] < s0 && t.s()[i + 1] > s0;
			if (dentro) {
				c[0] = Math.min(c[0], t.xs()[i]);
				c[1] = Math.min(c[1], t.zs()[i]);
				c[2] = Math.max(c[2], t.xs()[i]);
				c[3] = Math.max(c[3], t.zs()[i]);
			}
		}
		double[] p = Povoados.pontoNaEstacao(t, s1);
		c[0] = Math.min(c[0], p[0]);
		c[1] = Math.min(c[1], p[1]);
		c[2] = Math.max(c[2], p[0]);
		c[3] = Math.max(c[3], p[1]);
		return c;
	}

	// =================================================================================== as restrições
	/** A distância entre os intervalos de estação de a e b (0 se se tocam). */
	static double dist(Restricao a, Restricao b) {
		return Math.max(0, Math.max(a.s0() - b.s1(), b.s0() - a.s1()));
	}

	/**
	 * A restrição c cabe com todas as aceitas? O teste aos pares é exato: uma restrição de subida com faixas por
	 * intervalo tem solução se e só se cada par tem (juiz.md seção 7).
	 */
	static boolean compativel(Restricao c, List<Restricao> aceitas, double sub) {
		if (c.lo() > c.hi()) {
			return false;
		}
		for (Restricao j : aceitas) {
			double d = dist(c, j);
			if (c.lo() - sub * d > j.hi() + 1e-9 || j.lo() - sub * d > c.hi() + 1e-9) {
				return false;
			}
		}
		return true;
	}

	/**
	 * O envelope: as bordas lo* e hi* de cada estação (as restrições espalhadas pela subida), e uma ida e uma volta de
	 * "no máximo a subida desde o vizinho", com o espaço de cada intervalo. As bordas já respeitam a subida, então a ida
	 * deixa cada passo certo para trás e a volta fecha cada par vizinho sem sair das bordas.
	 */
	static void limitar(double[] s, double[] h, double sub, List<Restricao> aceitas) {
		int n = h.length;
		double[] lo = new double[n];
		double[] hi = new double[n];
		for (int i = 0; i < n; i++) {
			lo[i] = Double.NEGATIVE_INFINITY;
			hi[i] = Double.POSITIVE_INFINITY;
			Restricao aqui = new Restricao(s[i], s[i], 0, 0);
			for (Restricao r : aceitas) {
				double d = dist(aqui, r);
				lo[i] = Math.max(lo[i], r.lo() - sub * d);
				hi[i] = Math.min(hi[i], r.hi() + sub * d);
			}
		}
		for (int i = 0; i < n; i++) {
			if (i > 0) {
				double degrau = sub * (s[i] - s[i - 1]);
				h[i] = Math.max(h[i - 1] - degrau, Math.min(h[i - 1] + degrau, h[i]));
			}
			h[i] = Math.max(lo[i], Math.min(hi[i], h[i]));
		}
		for (int i = n - 2; i >= 0; i--) {
			double degrau = sub * (s[i + 1] - s[i]);
			h[i] = Math.max(h[i + 1] - degrau, Math.min(h[i + 1] + degrau, h[i]));
			h[i] = Math.max(lo[i], Math.min(hi[i], h[i]));
		}
	}

	// ========================================================================================= as obras
	/**
	 * As obras ao longo do trilho, pelo chão cru das estações regulares: TÚNEL, VIADUTO e LEITO (seção 5 do comentário
	 * da classe), cobrindo de 0 ao comprimento sem buraco.
	 */
	private static List<TrechoDeObra> obras(double[] s, double[] h, double[] sReg, double[] cru, double comprimento, List<double[]> zonasDeCima,
			List<double[]> zonasDeNivel) {
		int n = sReg.length - 1;
		double[] corte = new double[n + 1];
		double[] aterro = new double[n + 1];
		for (int i = 0; i <= n; i++) {
			double hi = interpolar(s, h, sReg[i]);
			corte[i] = cru[i] - hi;
			aterro[i] = hi - cru[i];
		}
		List<double[]> tuneis = new ArrayList<>();
		for (int i = 0; i <= n; i++) {
			if (corte[i] <= CORTE_MAXIMO) {
				continue;
			}
			int j = i;
			while (j + 1 <= n && corte[j + 1] > CORTE_MAXIMO) {
				j++;
			}
			if (j > i) {
				double de = i > 0 ? boca(sReg[i - 1], corte[i - 1], sReg[i], corte[i]) : sReg[i];
				double ate = j < n ? boca(sReg[j], corte[j], sReg[j + 1], corte[j + 1]) : sReg[j];
				tuneis.add(new double[] {de, ate});
			}
			i = j;
		}
		List<double[]> viadutos = new ArrayList<>(zonasDeCima);
		for (int i = 0; i <= n; i++) {
			if (aterro[i] <= ATERRO_MAXIMO) {
				continue;
			}
			int j = i;
			while (j + 1 <= n && aterro[j + 1] > ATERRO_MAXIMO) {
				j++;
			}
			int de = i > 0 && aterro[i - 1] > ATERRO_DA_BORDA ? i - 1 : i;
			int ate = j < n && aterro[j + 1] > ATERRO_DA_BORDA ? j + 1 : j;
			viadutos.add(new double[] {sReg[de], sReg[ate]});
			i = j;
		}
		// as fronteiras, e cada pedaço entre duas com a obra de maior prioridade: NIVEL (leito) > POR_CIMA > TÚNEL > VIADUTO > LEITO
		TreeSet<Double> cortes = new TreeSet<>();
		cortes.add(0.0);
		cortes.add(comprimento);
		for (List<double[]> lista : List.of(tuneis, viadutos, zonasDeNivel)) {
			for (double[] z : lista) {
				cortes.add(Math.max(0, Math.min(comprimento, z[0])));
				cortes.add(Math.max(0, Math.min(comprimento, z[1])));
			}
		}
		List<TrechoDeObra> saida = new ArrayList<>();
		Double antes = null;
		for (double c : cortes) {
			if (antes != null && c > antes) {
				double meio = (antes + c) / 2;
				Obra o = dentro(zonasDeNivel, meio) ? Obra.LEITO
						: dentro(zonasDeCima, meio) ? Obra.VIADUTO : dentro(tuneis, meio) ? Obra.TUNEL : dentro(viadutos, meio) ? Obra.VIADUTO : Obra.LEITO;
				if (!saida.isEmpty() && saida.get(saida.size() - 1).obra() == o) {
					TrechoDeObra ultimo = saida.remove(saida.size() - 1);
					saida.add(new TrechoDeObra(ultimo.s0(), c, o));
				} else {
					saida.add(new TrechoDeObra(antes, c, o));
				}
			}
			antes = c;
		}
		return saida;
	}

	/** Onde o corte vale CORTE_MAXIMO entre duas estações (a boca do túnel). */
	private static double boca(double s0, double c0, double s1, double c1) {
		if (Math.abs(c1 - c0) < 1e-9) {
			return (s0 + s1) / 2;
		}
		double u = (CORTE_MAXIMO - c0) / (c1 - c0);
		return s0 + (s1 - s0) * Math.max(0, Math.min(1, u));
	}

	private static boolean dentro(List<double[]> zonas, double s) {
		for (double[] z : zonas) {
			if (s >= z[0] && s <= z[1]) {
				return true;
			}
		}
		return false;
	}

	/** O valor em 'estacao' pela tabela (s, v), em linha reta entre as estações; preso nas pontas. */
	static double interpolar(double[] s, double[] v, double estacao) {
		int n = s.length;
		if (estacao <= s[0]) {
			return v[0];
		}
		if (estacao >= s[n - 1]) {
			return v[n - 1];
		}
		int i = Arrays.binarySearch(s, estacao);
		if (i >= 0) {
			return v[i];
		}
		i = -i - 2;
		double u = (estacao - s[i]) / (s[i + 1] - s[i]);
		return v[i] + (v[i + 1] - v[i]) * u;
	}
}
