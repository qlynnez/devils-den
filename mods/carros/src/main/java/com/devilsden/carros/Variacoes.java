package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.ruinas.povoado.Povoados;

/**
 * AS VARIAÇÕES RARAS DOS VEÍCULOS (a atualização de variação, a frente 1V, 17/10/2026; o pedido do dono de 16/10/2026, item 6: "a moto com baú
 * de entrega; a picape com moto na caçamba; a bagagem presa no teto; a carga espalhada no chão em volta do veículo; a bicicleta atrelada na
 * traseira ou em cima"; e o item 7: "a variação de veículos deve conversar com a variação de decoração/ambiente"). O plano da variação, §5.2 E
 * e §8.6; o estudo dos veículos, §4. Tudo aqui é PROPOSTA do agente (as chances, as formas); a palavra final é a foto no jogo.
 * <p>
 * Um DECORADOR só, no fim do Estacionar.veiculosDoChunk: a Frota, a rotatória e as vagas saem como antes (as três digitais do
 * RodoviasDeAntesTest, a do FrotaSemAQuedaTest e a do MilitaresTest não mudam) e, depois, cada veículo passa por aqui, pela conta pura da
 * semente dele (o sal SAL): o mesmo veículo sai igual em qualquer chunk. As regras (o estudo, §4.3):
 * <ul>
 * <li>uma variação por veículo; só o hatch, o sedã, a van, a picape dupla, a picape, a moto (e os caminhões virados com carga); nunca a
 * polícia, a ambulância, os da oficina, do presídio, dos bloqueios e da frente dos prédios (esses nem passam por aqui: o Estacionar só decora a
 * Frota, a rotatória e as vagas);</li>
 * <li>o que fica PRESO (os acessórios: o bagageiro com as malas ou a lona, a bicicleta no suporte do teto, a moto na caçamba) só no de rodas e
 * na diagonal (|rolagem| abaixo de ROLAGEM_DO_PRESO); de lado ou capotado, a mesma variação vira o que CAIU (a bicicleta e a moto deitadas ao
 * lado: caidos) e o que se ESPALHOU (as malas no chão: Carga); o teto amassado não leva carga em cima;</li>
 * <li>a moto com o baú de entrega perde o bauleto e fica com o banco fechado; a picape com a moto, a tampa da caçamba aberta (a moto de 30 px
 * não cabe nos 27 da caçamba: a roda de trás fica na tampa baixada);</li>
 * <li>o veículo não sabe se está na rodovia ou na rua: a chance usa o tipo e o engarrafamento (Carro.fila: o êxodo leva mais bagagem);</li>
 * <li>os acessórios novos têm a chance 0 na ficha e não gastam o sorteio da pintura (TipoDeCarro.daVariacao; a crítica, ponto 3).</li>
 * </ul>
 * As FREQUÊNCIAS (o plano, §5.2: cada variação com λ de 0,25 a 0,4 por 10 km do trecho onde vale, o teto 0,5; todas juntas ~1,5 por 10 km de
 * rodovia e ~2,5 de rua, o teto 3) são medidas no VariacoesTest, nas 252 rodovias do mundo 11 e numa metrópole. ⛑ 17/10/2026 (o conserto das
 * raras): a medida que vale é a da CAMINHADA de 10 km (o VariedadeTest cheio: o que o jogador vê a até 64 blocos, com as cidades cortadas),
 * o alvo 0,3 a 0,4 por caminhada; pelo trecho, a bicicleta e a moto ficam abaixo de 0,25.
 */
public final class Variacoes {
	/** O sal das variações (o plano, §9.4). */
	public static final long SAL = 0xCA77_0040L;
	/** A bagagem no teto: fora e dentro do engarrafamento (o êxodo). */
	static final double BAGAGEM = 0.0032;
	static final double BAGAGEM_NA_FILA = 0.015;
	/**
	 * A bicicleta em cima (o hatch, o sedã, a picape dupla; a van não). ⛑ 17/10/2026 (o conserto das raras da autoauditoria 2A; o pedido do
	 * dono, item 8: "as ocorrências raras precisam permanecer raras"): de 0,4% para 0,225% (1,2% para 0,675% na fila); a caminhada de 10 km
	 * do VariedadeTest cheio (o que o jogador vê a até 64, com as ruas e os estacionamentos das cidades cortadas) dava 0,62, acima do teto de
	 * 0,5. A chance de antes fica na regra de antes (naRegraDeAntes: a prova do limite).
	 */
	static final double BICICLETA = 0.00225;
	static final double BICICLETA_NA_FILA = 0.00675;
	static final double BICICLETA_DE_ANTES = 0.004;
	static final double BICICLETA_NA_FILA_DE_ANTES = 0.012;
	/**
	 * A moto na caçamba da picape; de pé (com as cintas) ou tombada. ⛑ 17/10/2026 (o conserto das raras): de 4% para 1,6% (a caminhada dava
	 * 0,67; com 2,1%, 0,45).
	 */
	static final double MOTO_NA_CACAMBA = 0.016;
	static final double MOTO_NA_CACAMBA_DE_ANTES = 0.04;
	static final double MOTO_DE_PE = 0.6;
	/**
	 * O baú de entrega da moto (liso, sem marca). ⛑ 17/10/2026 (a revisão da 1V): de 0,8% para 0,7%; o λ esperado nas ruas (a soma das chances,
	 * o VariacoesTest) dava 0,43, acima do alvo de 0,4; agora ~0,37.
	 */
	static final double ENTREGA = 0.007;
	/** A carga do porta-malas aberto (o porta-malas aberto é 4% dos carros, Frota.sorteio): a mala, a caixa no chão atrás. As chances, medidas no
	 * VariacoesTest (17/10/2026): a bagagem de 0,4% para 0,32% e esta de 8% para 6% (nas ruas passavam do teto de λ 0,5), a bicicleta de 0,25%
	 * para 0,4% (0,8% para 1,2% na fila: ficava abaixo do alvo de λ 0,25). */
	static final double PORTA_MALAS_COM_CARGA = 0.06;
	/** A rolagem (graus) a partir da qual o veículo está de lado ou capotado: o que era preso cai. */
	static final double ROLAGEM_DO_PRESO = 75;
	/** As cores fixas da bicicleta e da moto da carga (as dos acessórios do modelo: lab/veiculos/_carga_no_carro.py). */
	static final int[] COR_DA_BICICLETA = {0xA23A2E, 0x34548C};
	static final int[] COR_DA_MOTO = {0xA23A2E, 0x2E2F31};

	/** As variações (o nome é o rótulo: o IrNasPecas, o roteiro e o medidor da onda 2 leem). */
	public enum Variacao {
		BAGAGEM_NO_TETO("bagagem_no_teto"), BICICLETA_EM_CIMA("bicicleta_em_cima"), MOTO_NA_CACAMBA("moto_na_cacamba"), BAU_DE_ENTREGA("bau_de_entrega"),
		CARGA_ESPALHADA("carga_espalhada");

		public final String nome;

		Variacao(String nome) {
			this.nome = nome;
		}

		/** A variação pelo nome (ou null). */
		public static Variacao pelo(String nome) {
			for (Variacao v : values()) {
				if (v.nome.equals(nome)) {
					return v;
				}
			}
			return null;
		}
	}

	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private Variacoes() {
	}

	/**
	 * A conta na REGRA DE ANTES das chances (o conserto das raras, 17/10/2026): a bicicleta em cima e a moto na caçamba com as chances de antes
	 * (BICICLETA_DE_ANTES, MOTO_NA_CACAMBA_DE_ANTES); a prova do limite (o VariacoesTest): na regra de antes, os veículos decorados são os de
	 * antes. Um ThreadLocal: só a linha que pediu a vê; quem chama esquece os guardados antes e depois.
	 */
	public static <T> T naRegraDeAntes(java.util.function.Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** Na regra de antes das chances (naRegraDeAntes)? */
	static boolean deAntes() {
		return ANTES.get();
	}

	/** O sorteio da variação do veículo (pela semente dele: o mesmo em qualquer chunk). */
	static SplittableRandom sorteio(Carro c) {
		return new SplittableRandom(Povoados.mistura(c.semente() ^ SAL));
	}

	/** De rodas ou na diagonal: o que é preso fica no veículo. */
	static boolean preso(Carro c) {
		return Math.abs(c.rolagem()) < ROLAGEM_DO_PRESO;
	}

	/** O teto amassado (não leva carga em cima: a carga ficaria no ar sobre o teto que desceu). */
	static boolean tetoAmassado(Carro c) {
		return c.amassado(Amassado.Zona.TETO) != Amassado.NADA;
	}

	/** A carga do caminhão (os tambores e os caixotes do aberto, a carga do baú): o virado espalha. */
	static int cargaDoCaminhao(TipoDeCarro t) {
		return switch (t) {
			case CAMINHAO_ABERTO -> t.bit("tambores") | t.bit("caixotes");
			case CAMINHAO_BAU -> t.bit("carga");
			default -> 0;
		};
	}

	/**
	 * A VARIAÇÃO do veículo, ou null: pela semente (dois dados, sempre tirados), pelo tipo, pela fila e, na carga espalhada, pelo porta-malas
	 * aberto e pelo caminhão virado com carga. Só depende do que o decorador não muda (o tipo, a semente, a fila, a rolagem; o porta-malas só
	 * quando nenhuma das de antes saiu): o veículo decorado dá a mesma variação que o de antes.
	 */
	public static Variacao escolha(Carro c) {
		TipoDeCarro t = c.tipo();
		SplittableRandom q = sorteio(c);
		double u = q.nextDouble();
		double w = q.nextDouble();
		boolean fila = c.fila() > 0;
		switch (t) {
			case MOTO:
				return u < ENTREGA ? Variacao.BAU_DE_ENTREGA : null;
			case PICAPE:
				if (u < (deAntes() ? MOTO_NA_CACAMBA_DE_ANTES : MOTO_NA_CACAMBA)) {
					return Variacao.MOTO_NA_CACAMBA;
				}
				break;
			case HATCH, SEDA, VAN, PICAPE_DUPLA: {
				double pb = fila ? BAGAGEM_NA_FILA : BAGAGEM;
				if (u < pb) {
					return Variacao.BAGAGEM_NO_TETO;
				}
				double pc = deAntes() ? (fila ? BICICLETA_NA_FILA_DE_ANTES : BICICLETA_DE_ANTES) : fila ? BICICLETA_NA_FILA : BICICLETA;
				if (t != TipoDeCarro.VAN && u < pb + pc) {
					return Variacao.BICICLETA_EM_CIMA;
				}
				break;
			}
			case CAMINHAO_ABERTO, CAMINHAO_BAU:
				return !preso(c) && (c.extras() & cargaDoCaminhao(t)) != 0 ? Variacao.CARGA_ESPALHADA : null;
			default:
				return null;
		}
		return c.portaAberta() == 2 && w < PORTA_MALAS_COM_CARGA ? Variacao.CARGA_ESPALHADA : null;
	}

	/** O terceiro dado do sorteio (a forma: a combinação das malas, a cor da bicicleta, a moto de pé ou tombada). */
	static double forma(Carro c) {
		SplittableRandom q = sorteio(c);
		q.nextDouble();
		q.nextDouble();
		return q.nextDouble();
	}

	/**
	 * O RÓTULO da variação do veículo DECORADO (o nome, ou null): vale para os que passaram pelo aplicar (Estacionar.DeAntes.comVariacao). Só a
	 * variação que APARECE (aparece): o carro de rodas com o teto amassado sorteia a bagagem ou a bicicleta e fica sem nada em cima (⛑ 17/10/2026,
	 * a revisão da 1V: o rótulo contava esses, e o medidor da onda 2 e o IrNasPecas contariam uma variação que não se vê).
	 */
	public static String rotulo(Carro c) {
		if (c.tipo() == TipoDeCarro.CAMINHAO_DE_LIXO) {
			return "caminhao_de_lixo";
		}
		Variacao v = escolha(c);
		return v == null || !aparece(c, v) ? null : v.nome;
	}

	/**
	 * A variação 'v' do veículo DECORADO aparece? O preso no veículo (o bagageiro, a bicicleta, a moto na caçamba, o baú de entrega), o que caiu
	 * do lado (caidos) ou a carga no chão (Carga): pela conta, antes de o mundo recusar uma célula.
	 */
	public static boolean aparece(Carro d, Variacao v) {
		TipoDeCarro t = d.tipo();
		return switch (v) {
			case BAGAGEM_NO_TETO -> (d.extras() & t.bit("teto_bagageiro")) != 0 || !Carga.doVeiculo(d).pecas().isEmpty();
			case BICICLETA_EM_CIMA -> (d.extras() & (t.bit("teto_bicicleta") | t.bit("teto_bicicleta_b"))) != 0 || !caidos(d).isEmpty();
			case MOTO_NA_CACAMBA -> (d.extras() & (t.bit("cacamba_moto") | t.bit("cacamba_moto_tombada"))) != 0 || !caidos(d).isEmpty();
			case BAU_DE_ENTREGA -> (d.extras() & t.bit("entrega")) != 0;
			case CARGA_ESPALHADA -> !Carga.doVeiculo(d).pecas().isEmpty();
		};
	}

	/** Os veículos decorados, na mesma ordem (o contrato do plano, §8.6). */
	public static List<Carro> aplicar(List<Carro> carros) {
		List<Carro> saida = new ArrayList<>(carros.size());
		for (Carro c : carros) {
			saida.add(decorado(c));
		}
		return saida;
	}

	/**
	 * O VEÍCULO DECORADO: os acessórios da variação ligados (o preso), a tampa da caçamba aberta da picape com a moto, o banco fechado e sem o
	 * bauleto da moto de entrega. O veículo sem variação, ou com a que não fica nele (a caída, a espalhada), sai o mesmo.
	 */
	public static Carro decorado(Carro c) {
		Variacao v = escolha(c);
		if (v == null) {
			return c;
		}
		TipoDeCarro t = c.tipo();
		double f = forma(c);
		switch (v) {
			case BAGAGEM_NO_TETO: {
				if (!preso(c) || tetoAmassado(c)) {
					return c;
				}
				int a = t.bit("teto_malas_a");
				int b = t.bit("teto_malas_b");
				int lona = t.bit("teto_lona");
				int[] combinacoes = {a, b, a | b, lona, lona | b};
				int bits = t.bit("teto_bagageiro") | combinacoes[Math.min(combinacoes.length - 1, (int) (f * combinacoes.length))];
				return c.comPintura(c.cor(), c.cor2(), c.extras() | bits);
			}
			case BICICLETA_EM_CIMA: {
				if (!preso(c) || tetoAmassado(c)) {
					return c;
				}
				return c.comPintura(c.cor(), c.cor2(), c.extras() | t.bit(f < 0.5 ? "teto_bicicleta" : "teto_bicicleta_b"));
			}
			case MOTO_NA_CACAMBA: {
				if (!preso(c)) {
					return c;
				}
				int bits = f < MOTO_DE_PE ? t.bit("cacamba_moto") | t.bit("cacamba_cintas") : t.bit("cacamba_moto_tombada");
				Carro d = c.comPintura(c.cor(), c.cor2(), c.extras() | bits);
				return d.comEstado(d.vidro(), 2, d.portaFaltando(), d.amassado());
			}
			case BAU_DE_ENTREGA: {
				Carro d = c.comPintura(c.cor(), c.cor2(), (c.extras() & ~t.bit("bau")) | t.bit("entrega"));
				return d.portaAberta() == 2 ? d.comEstado(d.vidro(), -1, d.portaFaltando(), d.amassado()) : d;
			}
			default:
				return c;
		}
	}

	/**
	 * O QUE CAIU do veículo virado (de lado ou capotado) com a bicicleta em cima ou a moto na caçamba: a BICICLETA ou a MOTO deitada no chão do
	 * lado dele (os tipos de hoje, na cor do acessório), com os lugares de reserva (o outro lado, mais perto, na frente e atrás): o JuntoDosCarros
	 * põe como as outras peças (um chunk só, o chão de um topo só, as células livres).
	 */
	public static List<JuntoDosCarros.Solta> caidos(Carro c) {
		Variacao v = escolha(c);
		if (v != Variacao.BICICLETA_EM_CIMA && v != Variacao.MOTO_NA_CACAMBA || preso(c)) {
			return List.of();
		}
		boolean bicicleta = v == Variacao.BICICLETA_EM_CIMA;
		double f = forma(c);
		SplittableRandom q = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL ^ 0xCA1D0L));
		TipoDeCarro tipo = bicicleta ? TipoDeCarro.BICICLETA : TipoDeCarro.MOTO;
		int cor = bicicleta ? COR_DA_BICICLETA[f < 0.5 ? 0 : 1] : COR_DA_MOTO[f < MOTO_DE_PE ? 0 : 1];
		int lado = q.nextBoolean() ? 1 : -1;
		double ao = (q.nextDouble() - 0.5) * 1.6;
		double off = 0.9 + 0.8 * q.nextDouble();
		float rumo = c.rumo() + (float) ((q.nextDouble() - 0.5) * 140);
		float rolagem = q.nextBoolean() ? 85 : -85;
		long semente = q.nextLong();
		int ferrugem = Math.max(1, c.ferrugem());
		JuntoDosCarros.Retangulo k = JuntoDosCarros.Retangulo.de(c);
		List<Carro> lugares = new ArrayList<>();
		double meio = (k.a0() + k.a1()) / 2;
		double[][] tentativas = {{ao, lado, off}, {ao, lado, 0.6}, {ao, -lado, off}, {ao, -lado, 0.6}, {k.a1() - meio + 1.3, 0, 0}, {k.a0() - meio - 1.3, 0, 0}};
		for (double[] l : tentativas) {
			double a = meio + l[0];
			double b = l[1] > 0 ? k.b1() + l[2] + tipo.largura / 32.0 + 0.5 : l[1] < 0 ? k.b0() - l[2] - tipo.largura / 32.0 - 0.5 : (k.b0() + k.b1()) / 2;
			double x = k.cx() + k.fx() * a + k.dx() * b;
			double z = k.cz() + k.fz() * a + k.dz() * b;
			lugares.add(JuntoDosCarros.comMeio(new Carro(tipo, x, z, c.chao(), l[1] == 0 ? c.rumo() + 90 : rumo, 0, rolagem, Postura.Apoio.CHAO, cor,
					tipo == TipoDeCarro.MOTO ? 0x2E2F31 : -1, ferrugem, 0, 0, -1, -1, 0, 0, 0, semente)));
		}
		return List.of(new JuntoDosCarros.Solta(lugares));
	}
}
