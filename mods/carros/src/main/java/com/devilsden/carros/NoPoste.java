package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.function.Supplier;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.QuedaNaMetropole;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.PostesDeLuz;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * O CARRO BATIDO NO POSTE (pedido do dono, 07/10/2026: "Insira veículos batidos nos postes como detalhe adicional").
 * Cada poste de luz BATIDO (PostesDeLuz: 3,5% dos postes, tirados dos inteiros; ~1 por km de rodovia) tem o carro que
 * bateu nele:
 * - um veículo de quatro rodas, sem os compridos: o hatch, o sedã, a picape, a van, a picape dupla e, raros, a viatura e
 *   a ambulância (os pesos da Mistura do lugar);
 * - o meio da frente encostado no poste: a frente amassa na forma do poste (Amassado.POSTE: o meio recua 7 pixels, os
 *   cantos 2) e o poste fica dentro do amassado, quase na linha das rodas da frente;
 * - torto, de 45 a 70 graus da rua, o nariz para o lado do poste; veio da faixa daquele lado (75%; anda-se pela
 *   direita) ou atravessou a rua. ⛑ 07/10/2026, medido no NoPosteTest: com menos de ~45 graus (o pedido era de 20 a 50),
 *   o poste fica na beira de fora da calçada e a roda da frente de fora sai dela, por cima do quintal (no ar, ou
 *   dentro do chão): quase nenhum carro cabia;
 * - de rodas, assentado pela suspensão (Frota.assentarNaPista): as rodas da frente em cima da calçada (ou do
 *   acostamento), as de trás na pista; as quatro dentro da via e encostadas no chão (FOLGA_MAXIMA);
 * - às vezes (30%) mais um amassado leve antigo (a traseira ou um lado); o vidro trinca com a frente pesada e a porta
 *   do lado pesado emperra (Amassado.coerente). A cor, a ferrugem, as rodas e as portas, como os outros (Frota.sorteio).
 * Se no ângulo sorteado não cabe, tenta outros, de 5 em 5 graus, e depois o outro sentido. Os carros comuns que
 * encostariam nele saem, como os do ônibus no ponto; se ele encostaria num da fila, num ônibus, no mobiliário das ruas
 * (as reservas da Sinalizacao) ou noutro batido, se sai das margens (a praça; a rua que cruza), ou na ponte, fica só o
 * poste dobrado. Num sorteio à parte (o sal 0xCA77_000A, pela semente do trecho e pela estação do poste): os outros
 * carros do trecho não mudam. ⚑ Os números são proposta do agente. Conta pura (NoPosteTest).
 * <p>
 * O POSTE DE MADEIRA (a atualização de variação, a frente 1E, 17/10/2026: a rede da rodovia, o PostesDeLuz.Feitio.MADEIRA): o batido de
 * madeira também tem o carro, com o sorteio próprio (SAL_DA_MADEIRA) e o tronco mais grosso (RAIO_DA_MADEIRA); o tipo, o amassado (o
 * Amassado.POSTE de hoje) e o resto, a mesma conta.
 */
public final class NoPoste {
	/** O ângulo do carro com a rua (graus), de MENOR a MAIOR. */
	static final double MENOR = 45;
	static final double MAIOR = 70;
	/** A chance de o carro ter vindo da faixa do lado do poste; senão, atravessou a rua. */
	static final double DA_FAIXA_DO_LADO = 0.75;
	/** Na esquina, o volume fica a pelo menos isto do nó: a borda da avenida que cruza (7,5) e meio bloco. */
	static final double LONGE_DA_ESQUINA = 8;
	/** A meia grossura do poste (o cano de 4 pixels), em blocos. */
	private static final double RAIO_DO_POSTE = 2 / 16.0;
	/** A meia grossura do poste de madeira da rede da rodovia (o tronco de 6 pixels; a atualização de variação, 17/10/2026). */
	private static final double RAIO_DA_MADEIRA = 3 / 16.0;
	/**
	 * O sal do sorteio do carro no poste de MADEIRA (a atualização de variação, a frente 1E: o plano §9.4 reserva de 0xCA77_0048 a 0x004B):
	 * um sorteio à parte, para o carro do poste de metal (0xCA77_000A) ficar o mesmo; o tipo sai da mesma conta (o tipo, intacto).
	 */
	static final long SAL_DA_MADEIRA = 0xCA77_0048L;

	private NoPoste() {
	}

	/**
	 * O veículo é o que bateu num poste? Nos carros, a frente na forma do poste só sai daqui; o comprido (a frente reta)
	 * também a tem quando está virado ou sem rodas (Amassado.frenteSemChao), e nunca bate no poste.
	 */
	public static boolean batidoNoPoste(Carro c) {
		return !c.tipo().categoria.duasRodas() && !c.tipo().frenteReta && c.amassado(Amassado.Zona.FRENTE) == Amassado.POSTE;
	}

	/**
	 * Põe na lista ('carros', os do trecho) o carro de cada poste batido do trecho que cabe, tirando os comuns que
	 * encostariam nele ('reservas': as do mobiliário das ruas).
	 */
	static void bater(Trecho t, Greide greide, Desgaste desgaste, Frota.Cidade cidade, List<double[]> reservas, List<Carro> carros) {
		for (PostesDeLuz.Poste p : PostesDeLuz.doTrecho(t, desgaste)) {
			if (p.estado() != PostesDeLuz.Estado.BATIDO) {
				continue;
			}
			Carro c = noPoste(t, greide, desgaste, cidade, reservas, p);
			if (c == null) {
				continue;
			}
			Set<Long> vizinhanca = vizinhanca(c);
			List<Carro> sair = new ArrayList<>();
			boolean cabe = true;
			for (Carro o : carros) {
				if (!encostam(c, vizinhanca, o, t)) {
					continue;
				}
				// o da fila (engavetado com o vizinho), o ônibus (o do ponto) e o outro batido ficam: este não cabe
				if (o.fila() > 0 || o.tipo() == TipoDeCarro.ONIBUS || batidoNoPoste(o)) {
					cabe = false;
					break;
				}
				sair.add(o);
			}
			if (cabe) {
				carros.removeAll(sair);
				carros.add(c);
			}
		}
	}

	/**
	 * Tira da lista o carro batido no poste que a rede da rodovia apagou no mundo (a revisão da 1E, 17/10/2026: RedeDaRodovia.apagaNoMundo, o
	 * bloqueio militar e o alcance de um sítio: o poste não nasce, e o carro ficaria batido no nada; 11 dos 199 batidos do mundo 11). Só na
	 * rodovia, fora da regra de antes. Quem chama é o Frota.daEstrada, logo depois do NoTrilho.conferir (a costura da integração da onda 1,
	 * 17/10/2026: o Frota não era da frente 1E, o plano da variação §7.1); com os aterros sanitários da 1L e as caixas dos bloqueios da 1C,
	 * 14 dos 199 batidos do mundo 11.
	 */
	public static void semPosteNoMundo(com.devilsden.ruinas.estrada.Rodovias rodovias, Trecho t, List<Carro> carros) {
		if (t.rua() || t.ferrovia() || com.devilsden.ruinas.estrada.RedeDaRodovia.naRegraDeAntes() || SEM_CONFERIR_O_MUNDO.get()) {
			return;
		}
		List<PostesDeLuz.Poste> apagados = new ArrayList<>();
		for (PostesDeLuz.Poste p : PostesDeLuz.doTrecho(t, rodovias.desgaste())) {
			if (p.estado() == PostesDeLuz.Estado.BATIDO && com.devilsden.ruinas.estrada.RedeDaRodovia.apagaNoMundo(rodovias, p)) {
				apagados.add(p);
			}
		}
		if (apagados.isEmpty()) {
			return;
		}
		// o poste(c) é a conta do cano de metal; o tronco de madeira é 1/16 mais grosso: a coluna pode sair 1 bloco ao lado (os batidos ficam a
		// 36 ou mais um do outro)
		carros.removeIf(c -> {
			if (!batidoNoPoste(c)) {
				return false;
			}
			int[] q = poste(c);
			for (PostesDeLuz.Poste p : apagados) {
				if (Math.abs(p.x() - q[0]) <= 1 && Math.abs(p.z() - q[1]) <= 1) {
					return true;
				}
			}
			return false;
		});
	}

	private static final ThreadLocal<Boolean> SEM_CONFERIR_O_MUNDO = ThreadLocal.withInitial(() -> false);

	/**
	 * Só nas provas (a costura da integração da onda 1, 17/10/2026: o RodoviasDeAntesTest e o NoPosteTest): a conta com o semPosteNoMundo
	 * desligado nesta linha (a Frota de antes da costura, a do ramo da 1E), e volta no fim. Quem chama esquece a Frota antes e depois (ela guarda
	 * os carros por trecho).
	 */
	static <T> T semConferirOMundo(Supplier<T> conta) {
		boolean antes = SEM_CONFERIR_O_MUNDO.get();
		SEM_CONFERIR_O_MUNDO.set(true);
		try {
			return conta.get();
		} finally {
			SEM_CONFERIR_O_MUNDO.set(antes);
		}
	}

	/** A coluna {x, z} do poste em que o carro bateu: logo à frente do meio da frente amassada (a conta de noAngulo, ao contrário). */
	static int[] poste(Carro c) {
		double r = Math.toRadians(c.rumo());
		double recua = c.tipo().comprimento / 32.0 - Amassado.recuo(Amassado.Zona.FRENTE, Amassado.POSTE, 1) / 16.0 + RAIO_DO_POSTE;
		return new int[] {(int) Math.floor(c.x() - Math.sin(r) * recua), (int) Math.floor(c.z() + Math.cos(r) * recua)};
	}

	/**
	 * Na cidade, tira o batido cujo poste não nasce na calçada da rua dele: a Estrada dá cada coluna à via mais perto, e
	 * perto de uma rodovia, ou na boca de uma rua que chega no meio desta (o T fora das esquinas da rua), a coluna do poste
	 * é da outra. A Frota.sortear não conhece as outras ruas: quem chama isto é o daEstrada, com o bairro (NaCalcada).
	 */
	static void conferir(Trecho t, NaCalcada.Bairro b, List<Carro> carros) {
		conferir(t, b, carros, null);
	}

	/**
	 * O mesmo; na cidade da queda (o bairro com ela; M4A2h-d), com o desgaste (os postes do trecho), também o batido cujo poste a queda
	 * apaga ou derruba (batidoDePe). Sem o desgaste (os testes antigos), só a regra de antes.
	 */
	static void conferir(Trecho t, NaCalcada.Bairro b, List<Carro> carros, Desgaste desgaste) {
		if (b == null || !t.rua()) {
			return;
		}
		List<Trecho> vizinhas = b.vizinhas(t);
		carros.removeIf(c -> {
			if (!batidoNoPoste(c)) {
				return false;
			}
			int[] p = poste(c);
			Leito l = Leito.em(vizinhas, p[0], p[1]);
			return l == null || l.rua().semente() != t.semente() || l.faixa() != Leito.Faixa.CALCADA || b.pertoDeRodovia(p[0] + 0.5, p[1] + 0.5, 8)
					|| b.queda() != null && desgaste != null && !batidoDePe(t, desgaste, b.queda(), p);
		});
	}

	/**
	 * Na cidade da queda (M4A2h-d, 10/10/2026; o plano do M4A2h, 3.7: "o NoPoste do Carros lê o mesmo"): o poste batido da coluna 'p' nasce
	 * ainda batido (QuedaNaMetropole.Plano.estadoDoPoste: nem apagado nem tocado pela queda)? Senão, o carro batido nele sai (como o
	 * NoTrilho faz com a ferrovia); o filtro do Estacionar tira os outros carros do caminho da queda.
	 */
	static boolean batidoDePe(Trecho t, Desgaste desgaste, QuedaNaMetropole.Plano queda, int[] p) {
		for (PostesDeLuz.Poste poste : PostesDeLuz.doTrecho(t, desgaste)) {
			if (poste.estado() == PostesDeLuz.Estado.BATIDO && poste.x() == p[0] && poste.z() == p[1]) {
				PostesDeLuz.Poste e = queda.estadoDoPoste(poste);
				return e != null && e.estado() == PostesDeLuz.Estado.BATIDO;
			}
		}
		return false;
	}

	/** O lugar do trecho, para os pesos da Mistura e a pintura. */
	static Mistura.Lugar lugar(Trecho t, Frota.Cidade cidade) {
		return switch (t.via()) {
			case RODOVIA -> Mistura.Lugar.RODOVIA;
			case AVENIDA -> Mistura.Lugar.AVENIDA;
			case RUA -> cidade != null && cidade.metropole() ? Mistura.Lugar.RUA_METROPOLE : Mistura.Lugar.RUA_VILA;
			case FERROVIA -> throw new IllegalArgumentException("trilho não tem carro");
		};
	}

	/** Pode ser o que bateu no poste: carro ou de serviço, de quatro rodas, sem os compridos, com a forma do poste no modelo. */
	static boolean podeBater(TipoDeCarro t) {
		return (t.categoria == TipoDeCarro.Categoria.CARRO || t.categoria == TipoDeCarro.Categoria.SERVICO) && !t.comprido()
				&& t.temForma(Amassado.Zona.FRENTE, Amassado.POSTE);
	}

	/** O tipo sorteado pelos pesos da Mistura no lugar, só entre os que podem bater (u de 0 a 1). */
	static TipoDeCarro tipo(Mistura.Lugar lugar, double u) {
		int total = 0;
		for (TipoDeCarro t : TipoDeCarro.values()) {
			total += podeBater(t) ? Mistura.peso(t, lugar) : 0;
		}
		double alvo = u * total;
		for (TipoDeCarro t : TipoDeCarro.values()) {
			if (podeBater(t)) {
				alvo -= Mistura.peso(t, lugar);
				if (alvo < 0) {
					return t;
				}
			}
		}
		return TipoDeCarro.HATCH;
	}

	/**
	 * Até onde o volume do carro chega de cada ponta do trecho: na praça do centro, o canto dela (a diagonal); nas
	 * esquinas, LONGE_DA_ESQUINA; na rodovia, 40 (a margem da Frota; os postes ficam a 80 dos povoados).
	 */
	private static double margem(Povoados.Povoado no, Via via) {
		if (via == Via.RODOVIA) {
			return 40;
		}
		return switch (no.tipo()) {
			case METROPOLE -> PlantaDaMetropole.PRACA * Math.sqrt(2);
			case VILA -> PlantaDaVila.PRACA * Math.sqrt(2);
			default -> LONGE_DA_ESQUINA;
		};
	}

	/**
	 * O carro batido no poste 'p', ou null se não cabe ali. Todos os sorteios antes da conta; o ângulo sorteado e, se
	 * ali não cabe, outros perto dele (de 5 em 5 graus para cada lado, de MENOR a MAIOR), no sentido sorteado e no outro.
	 */
	private static Carro noPoste(Trecho t, Greide greide, Desgaste desgaste, Frota.Cidade cidade, List<double[]> reservas, PostesDeLuz.Poste p) {
		return noPoste(t, greide, desgaste, cidade, reservas, p, p.feitio() == PostesDeLuz.Feitio.MADEIRA ? SAL_DA_MADEIRA : 0xCA77_000AL);
	}

	/**
	 * A mesma conta com o sal dado (a 2ª parte da 4C, 10/11/2026: o carro no HIDRANTE torto, Veiculos4C2, pelo poste de mentira no lugar do
	 * hidrante e o sal dele; os postes de antes, com os sais de antes, saem os mesmos).
	 */
	static Carro noPoste(Trecho t, Greide greide, Desgaste desgaste, Frota.Cidade cidade, List<double[]> reservas, PostesDeLuz.Poste p, long sal) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(t.semente() ^ sal ^ Povoados.mistura(p.k())));
		Mistura.Lugar lugar = lugar(t, cidade);
		TipoDeCarro tipo = tipo(lugar, r.nextDouble());
		double uAngulo = r.nextDouble();
		int sentido = r.nextDouble() < DA_FAIXA_DO_LADO ? p.lado() : -p.lado();
		double uMais = r.nextDouble();
		Frota.Sorteio sorteio = Frota.sorteio(r, 0, false).doTipo(tipo, lugar, cidade, t.semente());
		// na ponte, o poste fica na mureta: sem o carro (a mureta entraria nas rodas). Na metrópole, o chão é aplainado
		if ((cidade == null || !cidade.metropole())
				&& greide.altura(t, p.estacao()) - greide.chaoEm(p.x(), p.z()) - 1 > Estrada.VAO_DA_PONTE) {
			return null;
		}
		// a frente amassada no poste e, às vezes, um amassado leve antigo (num sorteio à parte, o do próprio carro)
		SplittableRandom q = new SplittableRandom(Povoados.mistura(sorteio.semente() ^ 0xA3A5_5AD0L));
		int amassado = Amassado.com(0, Amassado.Zona.FRENTE, Amassado.POSTE);
		if (uMais < 0.3) {
			Amassado.Zona z = q.nextDouble() < 0.4 ? Amassado.Zona.TRASEIRA : q.nextBoolean() ? Amassado.Zona.LADO_E : Amassado.Zona.LADO_D;
			amassado = Amassado.mais(amassado, z, Amassado.leve(z, q));
		}
		double alfa0 = MENOR + (MAIOR - MENOR) * uAngulo;
		double de = margem(t.a(), t.via());
		double ate = t.comprimento() - margem(t.b(), t.via());
		for (int veio : new int[] {sentido, -sentido}) {
			for (double mais : new double[] {0, 5, -5, 10, -10, 15, -15, 20, -20, 25, -25}) {
				double alfa = alfa0 + mais;
				if (alfa < MENOR - 1e-9 || alfa > MAIOR + 1e-9) {
					continue;
				}
				Carro c = noAngulo(t, greide, desgaste, reservas, p, tipo, sorteio, amassado, veio, alfa, de, ate);
				if (c != null) {
					return c;
				}
			}
		}
		return null;
	}

	/** O carro no ângulo 'alfa' (graus) com a rua, ou null se ali não serve. */
	private static Carro noAngulo(Trecho t, Greide greide, Desgaste desgaste, List<double[]> reservas, PostesDeLuz.Poste p, TipoDeCarro tipo,
			Frota.Sorteio sorteio, int amassado, int sentido, double alfa, double de, double ate) {
		// a frente: ao longo da rua (no sentido de quem vinha) e para o lado do poste
		double a = Math.toRadians(alfa);
		double fx = Math.cos(a) * p.dirX() * sentido + Math.sin(a) * p.foraX();
		double fz = Math.cos(a) * p.dirZ() * sentido + Math.sin(a) * p.foraZ();
		// o meio da frente amassada (o recuo do meio da forma do poste) encosta na superfície do poste
		double raio = p.feitio() == PostesDeLuz.Feitio.MADEIRA ? RAIO_DA_MADEIRA : RAIO_DO_POSTE;
		double recua = tipo.comprimento / 32.0 - Amassado.recuo(Amassado.Zona.FRENTE, Amassado.POSTE, 1) / 16.0 + raio;
		double x = p.x() + 0.5 - fx * recua;
		double z = p.z() + 0.5 - fz * recua;
		float rumo = (float) Math.toDegrees(Math.atan2(-fx, fz));
		double s = Povoados.posicao(t, x, z).estacao();
		double nominal = Frota.degrau(greide.altura(t, Math.max(0, Math.min(t.comprimento(), s))));
		SplittableRandom q = new SplittableRandom(Povoados.mistura(sorteio.semente() ^ 0xA3A5_5AD1L));
		Carro c = Amassado.coerente(sorteio.em(tipo, x, z, nominal, rumo, 0, 0, Postura.Apoio.CHAO, amassado, 0), q);
		c = Frota.assentarNaPista(c, t, greide, desgaste);
		if (!c.deRodas() || !dentro(c, t, desgaste, de, ate)) {
			return null;
		}
		// as quatro rodas na via (nenhuma por cima do quintal, NaN) e encostadas no chão (nenhuma no ar, nenhuma dentro dele)
		double[] f = Frota.folgas(c, t, greide, desgaste);
		if (f == null) {
			return null;
		}
		for (double v : f) {
			if (Double.isNaN(v) || v > Frota.FOLGA_MAXIMA || v < -0.02) {
				return null;
			}
		}
		if (Frota.encosta(c, t, reservas)) {
			return null;
		}
		// o bloco do meio (que o Estacionar põe sempre) fica acima do que está debaixo dele: não come a calçada
		double topo = Frota.apoioDaRoda(t, greide, desgaste, c.mestreX() + 0.5, c.mestreZ() + 0.5);
		if (!Double.isNaN(topo) && c.mestreY() < Math.ceil(topo - 1e-9)) {
			return null;
		}
		return c;
	}

	/**
	 * O volume do carro fica na via ('de' a 'ate' ao longo dela; para o lado, até meio bloco além da borda: o canto da
	 * frente passa da calçada) e fora do trecho destruído?
	 */
	private static boolean dentro(Carro c, Trecho t, Desgaste desgaste, double de, double ate) {
		Postura.Matriz m = Postura.matriz(c);
		for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			for (int i = 0; i < 4; i++) {
				double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[1], k[(i & 2) == 0 ? 2 : 5]);
				Povoados.Posicao p = Povoados.posicao(t, c.x() + w[0], c.z() + w[2]);
				if (p.estacao() < de || p.estacao() > ate || Math.abs(p.lado()) > t.via().borda + 0.5 || desgaste.destruido(t, p.estacao())) {
					return false;
				}
			}
		}
		return true;
	}

	/** As colunas do carro e as vizinhas delas (a 1 bloco, também na diagonal). */
	private static Set<Long> vizinhanca(Carro c) {
		Set<Long> v = new HashSet<>();
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					v.add(chave(cel.x() + dx, cel.z() + dz));
				}
			}
		}
		return v;
	}

	/**
	 * O outro carro encosta no batido? Uma coluna dele a 1 bloco das do batido, ou o meio dele mais perto que os dois
	 * meios comprimentos sem estar numa faixa ao lado (a 2 blocos ou mais, de lado: o critério do CarrosTest).
	 */
	private static boolean encostam(Carro c, Set<Long> vizinhanca, Carro o, Trecho t) {
		double dist = Math.hypot(o.x() - c.x(), o.z() - c.z());
		if (dist > 16) {
			return false;
		}
		double ladoC = Povoados.posicao(t, c.x(), c.z()).lado();
		double ladoO = Povoados.posicao(t, o.x(), o.z()).lado();
		if (dist < (c.tipo().comprimento + o.tipo().comprimento) / 32.0 && Math.abs(ladoO - ladoC) <= 2) {
			return true;
		}
		for (Pegada.Celula cel : Pegada.celulas(o)) {
			if (vizinhanca.contains(chave(cel.x(), cel.z()))) {
				return true;
			}
		}
		return false;
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}
}
