package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * O ÔNIBUS ARTICULADO (a 2ª parte da frente 4C, 12/11/2026; a lista, a linha `onibus_articulado`, RU 19; o dono: "o articulado vai para a 2ª
 * parte"): DOIS TIPOS LIGADOS como os vagões, a CAIXA DA FRENTE (ONIBUS_ARTICULADO, com o motorista) e a CAIXA DE TRÁS (ONIBUS_ARTICULADO_TRAS,
 * com a SANFONA no grupo "casa" da base 9), cada uma com a colisão dela no rumo dela, a de trás com o pivô dela (z -69) no pivô da da frente
 * (z +79), girada de 'giro' graus (o positivo leva a ponta de trás para a ESQUERDA do ônibus: o meio da rua); a sanfona, de -giro/2 em relação
 * à de trás (a pose da base 9 dela): fica no meio do ângulo. Os modelos e a junta: lab/veiculos/_articulado.py.
 * <p>
 * Onde (proposta do agente): NO LUGAR do ônibus da Frota das ruas e das avenidas da METRÓPOLE (a troca no lugar: a mesma semente na caixa da
 * frente, a pintura da cidade, a ferrugem, o vidro, o ar e os espelhos dele), em ARTICULADO deles, pelo sorteio do ônibus (o sal
 * SAL_DO_ARTICULADO), só o ônibus parado e inteiro (de rodas no chão, com as rodas, fora da fila, alinhado com a faixa: o batido não; o escolar
 * não), e só onde o articulado, 112 px mais comprido, CABE: o meio dele no meio do ônibus (3,5 m a mais na frente e atrás), as duas caixas
 * assentadas nas rodas pela pista (Frota.assentarNaPista), o pivô das duas no mesmo ponto (até JUNTA_MAXIMA), dentro da pista (rente ao
 * meio-fio: até 0,1 bloco além da beira) e das margens da rua, fora das reservas do mobiliário (menos as do próprio ponto, como o ônibus do
 * ponto) e sem encostar em NENHUM veículo dos chunks que as duas caixas ocupam (a lista do Estacionar.veiculosDoChunk de cada um, a mesma que o
 * mundo põe, sem o próprio ônibus, e os trens do Composicoes), fora da coleta e da queda na metrópole (os filtros únicos do Estacionar: sem
 * isto, uma caixa sairia e a outra ficaria). Dois articulados nunca a menos de VIZINHO blocos um do outro (o de maior prioridade fica: a conta
 * de um não vê a caixa de trás do outro).
 * <p>
 * As poses: RETO (o giro de 0 a 2,5 graus) ou DOBRADO (na avenida, 55%, de 6 a 20 graus; na rua, mais estreita, 30%, de 4 a 10), a ponta de trás
 * para o meio da rua; o dobrado que não cabe tenta a metade do giro e depois reto. As duas caixas vão ALINHADAS com a faixa do ônibus (a
 * estação, o lado e o sentido dele; a de trás no rumo da faixa no meio dela, mais o giro: na rua em curva, ela segue a faixa), até GIRO_MAXIMO
 * entre as duas. As portas: a do ônibus (a da frente, a do meio ou a tampa do motor, que é a da caixa de trás) e, com uma porta aberta, a da
 * caixa de trás em 40%. Sob a RegraDa4C2; fora dela, nada.
 */
public final class Articulados {
	/** O sorteio do articulado (a chance, a pose, as portas), pela semente do ônibus: a faixa da seção D (0xCA77_0098 a 0x009B). */
	public static final long SAL_DO_ARTICULADO = 0xCA77_0098L;
	/** A semente da caixa de trás (a da frente fica com a do ônibus). */
	public static final long SAL_DA_CAIXA_DE_TRAS = 0xCA77_0099L;
	/** O desempate dos vizinhos (dois articulados perto: fica o de maior prioridade). */
	public static final long SAL_DO_VIZINHO = 0xCA77_009AL;
	/**
	 * O articulado no lugar do ônibus parado e inteiro da rua da metrópole (proposta do agente: o raro, 20% dos lugares no sorteio; medido, 12/11/2026,
	 * os que cabem são ~8% dos ônibus aptos, ~0,47 por 10 km de rua de metrópole: o teto da cena, 0,5).
	 */
	static final double ARTICULADO = 0.20;
	/** O dobrado (a ponta de trás para o meio da rua): na avenida e na rua, mais estreita. */
	static final double DOBRADO_NA_AVENIDA = 0.55;
	static final double DOBRADO_NA_RUA = 0.30;
	/** O pivô (blocos): atrás do meio da caixa da frente e à frente do meio da de trás (os 79 e 69 px do lab/veiculos/_articulado.py). */
	static final double PIVO_NA_FRENTE = 79 / 16.0;
	static final double PIVO_NA_TRAS = 69 / 16.0;
	/** O meio da caixa da frente à frente do meio do ônibus (blocos): o meio do articulado (288 px) no meio do ônibus. */
	static final double DO_MEIO = 69 / 16.0;
	/** O giro maior entre as duas caixas (graus: o sorteado mais a curva da rua). */
	static final double GIRO_MAXIMO = 20;
	/** O pivô das duas caixas no mesmo ponto, até isto (blocos: 1,5 px), na altura do piso. */
	static final double JUNTA_MAXIMA = 1.5 / 16.0;
	static final double ALTURA_DA_JUNTA = 6 / 16.0;
	/** Dois articulados nunca a menos disto (blocos, do meio de um ônibus ao do outro). */
	static final double VIZINHO = 32;
	/** A cor 2 do ônibus escolar (Pinturas.PRETO_DO_ESCOLAR): o escolar não vira articulado. */
	static final int PRETO_DO_ESCOLAR = 0x2E2C2A;

	/** As duas caixas, o giro do pivô, a pose da de trás (a sanfona na base 9), a cena (reto ou dobrado) e a chave do ônibus que saiu. */
	public record Par(Carro frente, Carro tras, float giro, Mecanismo pose, String cena, long chave) {
	}

	/**
	 * A CHAVE do ônibus: a semente e o lugar (⛑ 12/11/2026, o teste: os dois ônibus dos pontos dos dois lados na mesma estação têm a mesma
	 * semente, a do sorteio do ponto, Frota.noPonto; pela semente só, o articulado de um ia para o lugar do outro, na outra mão).
	 */
	static long chave(Carro c) {
		return Povoados.mistura(c.semente() ^ Povoados.mistura(Double.doubleToLongBits(c.x()) * 31 + Double.doubleToLongBits(c.z())));
	}

	private static final Map<Long, Optional<Par>> DOS_ONIBUS = new ConcurrentHashMap<>();
	/** A conta de um articulado pede a lista dos chunks dele (o Estacionar), e ela não pede de volta os articulados. */
	private static final ThreadLocal<Boolean> CALCULANDO = ThreadLocal.withInitial(() -> false);

	private Articulados() {
	}

	/** Esquece os articulados guardados (o mundo novo: o Veiculos4C2.esquecer; os testes). */
	static void esquecer() {
		DOS_ONIBUS.clear();
	}

	/**
	 * A conta de quem confere a lista dos chunks dele SEM os articulados (a seção H, o CarroNaFita, 13/11/2026): dentro dela nenhum articulado
	 * entra nem se calcula, como na conta de um articulado. O articulado confere depois o carro de quem chamou (a lista dele tem o carro), e nunca
	 * o contrário: a ordem dos chunks não muda nada.
	 */
	static <T> T semOsArticulados(java.util.function.Supplier<T> conta) {
		boolean antes = CALCULANDO.get();
		CALCULANDO.set(true);
		try {
			return conta.get();
		} finally {
			CALCULANDO.set(antes);
		}
	}

	/**
	 * O gancho do Estacionar (a 2ª parte da 4C): os ônibus da Frota que viraram articulado saem de 'carros' e entram as caixas cujo meio fica na
	 * margem do chunk (a do Frota.perto: ALCANCE_DA_RUA), com a pose da sanfona em 'poses'.
	 */
	static void noChunk(Rodovias rodovias, int x0, int z0, List<Carro> carros, Map<Carro, Mecanismo> poses) {
		if (CALCULANDO.get() || !RegraDa4C2.ativa()) {
			return;
		}
		List<Par> pares = perto(rodovias, x0, z0, x0 + 15, z0 + 15);
		if (pares.isEmpty()) {
			return;
		}
		Set<Long> saem = new HashSet<>();
		for (Par p : pares) {
			saem.add(p.chave());
		}
		carros.removeIf(c -> c.tipo() == TipoDeCarro.ONIBUS && saem.contains(chave(c)));
		int a = TipoDeCarro.ALCANCE_DA_RUA;
		for (Par p : pares) {
			for (Carro c : new Carro[] {p.frente(), p.tras()}) {
				if (c.x() >= x0 - a && c.x() <= x0 + 15 + a + 1 && c.z() >= z0 - a && c.z() <= z0 + 15 + a + 1 && !carros.contains(c)) {
					carros.add(c);
				}
			}
			poses.put(p.tras(), p.pose());
		}
	}

	/** Os articulados dos ônibus cujo meio fica perto do retângulo (a margem cobre as duas caixas: 9 blocos de cada lado, mais o alcance). */
	static List<Par> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Par> l = new ArrayList<>();
		int m = TipoDeCarro.ALCANCE_DA_RUA + 12;
		for (Trecho t : rodovias.trechosPerto(x0 - m, z0 - m, x1 + m, z1 + m)) {
			if (!t.rua()) {
				continue;
			}
			for (Carro c : Frota.daEstrada(rodovias, t)) {
				if (c.tipo() != TipoDeCarro.ONIBUS || c.x() < x0 - m || c.x() > x1 + m + 1 || c.z() < z0 - m || c.z() > z1 + m + 1) {
					continue;
				}
				Par p = doOnibus(rodovias, t, c);
				if (p != null) {
					l.add(p);
				}
			}
		}
		return l;
	}

	/** O articulado no lugar do ônibus 'onibus' da Frota do trecho 't', ou null (o sorteio, ou não cabe), guardado pela chave do ônibus. */
	static Par doOnibus(Rodovias rodovias, Trecho t, Carro onibus) {
		if (!RegraDa4C2.ativa() || onibus.tipo() != TipoDeCarro.ONIBUS) {
			return null;
		}
		long k = chave(onibus);
		Optional<Par> o = DOS_ONIBUS.get(k);
		if (o == null) {
			o = Optional.ofNullable(calcular(rodovias, t, onibus));
			if (DOS_ONIBUS.size() > 4096) {
				DOS_ONIBUS.clear();
			}
			DOS_ONIBUS.putIfAbsent(k, o);
		}
		return o.orElse(null);
	}

	/** O ônibus virou articulado (o guardado: a prova do limite, o ônibus cujas caixas estão na lista de outro chunk)? */
	static boolean virou(Carro onibus) {
		Optional<Par> o = DOS_ONIBUS.get(chave(onibus));
		return o != null && o.isPresent();
	}

	/**
	 * O ônibus pode virar articulado (sem a conta do lugar): o ônibus parado e inteiro da rua ou da avenida da metrópole (de rodas no chão, com as
	 * rodas, fora da fila, alinhado com a faixa até 4 graus, não escolar), e o sorteio (ARTICULADO, pela semente dele).
	 */
	static boolean candidato(Rodovias rodovias, Trecho t, Carro c) {
		return apto(rodovias, t, c) && new SplittableRandom(Povoados.mistura(c.semente() ^ SAL_DO_ARTICULADO)).nextDouble() < ARTICULADO;
	}

	/** O ônibus parado e inteiro da rua da metrópole (o candidato sem o sorteio: a régua da frequência no teste). */
	static boolean apto(Rodovias rodovias, Trecho t, Carro c) {
		if (c.tipo() != TipoDeCarro.ONIBUS || !t.rua() || c.fila() > 0 || !c.deRodas() || c.rodas() != 0 || c.apoio() != Postura.Apoio.CHAO
				|| Math.abs(c.rolagem()) > 6 || c.cor2() == PRETO_DO_ESCOLAR) {
			return false;
		}
		Frota.Cidade cidade = Frota.cidade(rodovias, t);
		if (cidade == null || !cidade.metropole()) {
			return false;
		}
		Povoados.Posicao p = Povoados.posicao(t, c.x(), c.z());
		if (p == null) {
			return false;
		}
		double[] dir = Povoados.direcaoNaEstacao(t, p.estacao());
		double daRua = Math.toDegrees(Math.atan2(-dir[0], dir[1]));
		double d = Math.abs(((c.rumo() - daRua) % 360 + 540) % 360 - 180);
		return Math.min(d, 180 - d) <= 4;
	}

	private static long prioridade(Carro c) {
		return Povoados.mistura(chave(c) ^ SAL_DO_VIZINHO);
	}

	private static Par calcular(Rodovias rodovias, Trecho t, Carro onibus) {
		if (!candidato(rodovias, t, onibus)) {
			return null;
		}
		// o vizinho: outro candidato a menos de VIZINHO blocos, de prioridade maior, fica com o lugar
		int v = (int) Math.ceil(VIZINHO);
		for (Trecho t2 : rodovias.trechosPerto((int) onibus.x() - v, (int) onibus.z() - v, (int) onibus.x() + v, (int) onibus.z() + v)) {
			if (!t2.rua()) {
				continue;
			}
			for (Carro o : Frota.daEstrada(rodovias, t2)) {
				if (o.tipo() == TipoDeCarro.ONIBUS && chave(o) != chave(onibus) && Math.hypot(o.x() - onibus.x(), o.z() - onibus.z()) < VIZINHO
						&& prioridade(o) > prioridade(onibus) && candidato(rodovias, t2, o)) {
					return null;
				}
			}
		}
		SplittableRandom q = new SplittableRandom(Povoados.mistura(onibus.semente() ^ SAL_DO_ARTICULADO));
		q.nextDouble();
		boolean avenida = t.via() == Via.AVENIDA;
		boolean dobrado = q.nextDouble() < (avenida ? DOBRADO_NA_AVENIDA : DOBRADO_NA_RUA);
		double giro = dobrado ? avenida ? 6 + 14 * q.nextDouble() : 4 + 6 * q.nextDouble() : 2.5 * q.nextDouble();
		boolean trasAberta = q.nextDouble() < 0.4;
		double[] tentativas = dobrado ? new double[] {giro, giro / 2, 0} : new double[] {giro};
		for (double g : tentativas) {
			Par p = montar(rodovias, t, onibus, (float) g, trasAberta);
			if (p != null) {
				return p;
			}
		}
		return null;
	}

	/** As duas caixas no lugar do ônibus, com o giro 'giro' no pivô, ou null se não cabem (as regras na doc da classe). */
	static Par montar(Rodovias rodovias, Trecho t, Carro bus, float giro, boolean trasAberta) {
		// a FAIXA do ônibus: a estação, o lado e o sentido dele (a frente de quem anda é (-sen rumo, cos rumo): o -z do modelo, Frota.carroEm);
		// o articulado vai ALINHADO com a faixa (o ônibus parado tem até 1,5 grau de torto: nos 18 m, a ponta sairia da pista), a caixa da frente
		// no rumo da faixa no meio dela, a de trás no rumo da faixa no meio dela mais o giro (a rua em curva: a de trás segue a faixa)
		Povoados.Posicao pb = Povoados.posicao(t, bus.x(), bus.z());
		if (pb == null) {
			return null;
		}
		double[] db = Povoados.direcaoNaEstacao(t, pb.estacao());
		double rb = Math.toRadians(bus.rumo());
		int sentido = -Math.sin(rb) * db[0] + Math.cos(rb) * db[1] >= 0 ? 1 : -1;
		double sf = pb.estacao() + sentido * DO_MEIO;
		double st = pb.estacao() - sentido * (PIVO_NA_FRENTE + PIVO_NA_TRAS - DO_MEIO);
		if (sf < 0 || sf > t.comprimento() || st < 0 || st > t.comprimento()) {
			return null;
		}
		// a pista de pé debaixo do articulado inteiro (o Frota.carroEm só olha a estação do ônibus: os 3,5 m a mais de cada lado podem cair no
		// pedaço destruído da rua)
		for (double s = pb.estacao() - 9.5; s <= pb.estacao() + 9.5; s += 1) {
			if (rodovias.desgaste().destruido(t, Math.max(0, Math.min(t.comprimento(), s)))) {
				return null;
			}
		}
		double[] pf = Povoados.pontoNaEstacao(t, sf);
		double[] df = Povoados.direcaoNaEstacao(t, sf);
		// o lado da Povoados.posicao é o da normal (-dirZ, dirX) do Frota.carroEm: a caixa no mesmo lado do ônibus
		double cfx = pf[0] - df[1] * pb.lado();
		double cfz = pf[1] + df[0] * pb.lado();
		float rumoF = (float) (((Math.toDegrees(Math.atan2(-df[0] * sentido, df[1] * sentido))) % 360 + 360) % 360);
		double[] dt = Povoados.direcaoNaEstacao(t, st);
		double curva = ((Math.toDegrees(Math.atan2(-dt[0] * sentido, dt[1] * sentido)) - rumoF) % 360 + 540) % 360 - 180;
		float giroTotal = (float) (curva + giro);
		if (Math.abs(giroTotal) > GIRO_MAXIMO) {
			return null;
		}
		double fx = -Math.sin(Math.toRadians(rumoF));
		double fz = Math.cos(Math.toRadians(rumoF));
		double px = cfx - fx * PIVO_NA_FRENTE;
		double pz = cfz - fz * PIVO_NA_FRENTE;
		float rumoTras = (float) (((rumoF + giroTotal) % 360 + 360) % 360);
		double rt = Math.toRadians(rumoTras);
		double ctx = px + Math.sin(rt) * PIVO_NA_TRAS;
		double ctz = pz - Math.cos(rt) * PIVO_NA_TRAS;
		TipoDeCarro to = TipoDeCarro.ONIBUS;
		TipoDeCarro tf = TipoDeCarro.ONIBUS_ARTICULADO;
		TipoDeCarro tt = TipoDeCarro.ONIBUS_ARTICULADO_TRAS;
		boolean comAr = (bus.extras() & to.bit("ar")) != 0;
		int exF = (comAr ? tf.bit("ar") : 0) | ((bus.extras() & to.bit("espelho_e")) != 0 ? tf.bit("espelho_e") : 0)
				| ((bus.extras() & to.bit("espelho_d")) != 0 ? tf.bit("espelho_d") : 0);
		int exT = comAr ? tt.bit("ar") : 0;
		// as portas: a da frente (1) e a do meio (0) são da caixa da frente; a tampa do motor (2), da de trás; com uma porta aberta, a da de
		// trás também em 40%
		int portaF = bus.portaAberta() == 0 || bus.portaAberta() == 1 ? bus.portaAberta() : -1;
		int portaT = bus.portaAberta() == 2 ? 2 : portaF >= 0 && trasAberta ? 1 : -1;
		Carro f = new Carro(tf, cfx, cfz, bus.chao(), rumoF, bus.inclinacao(), 0, Postura.Apoio.CHAO, bus.cor(), bus.cor2(), bus.ferrugem(),
				bus.vidro(), 0, portaF, -1, 0, exF, 0, bus.semente());
		Carro tr = new Carro(tt, ctx, ctz, bus.chao(), rumoTras, bus.inclinacao(), 0, Postura.Apoio.CHAO, bus.cor(), bus.cor2(), bus.ferrugem(),
				bus.vidro(), 0, portaT, -1, 0, exT, 0, Povoados.mistura(chave(bus) ^ SAL_DA_CAIXA_DE_TRAS));
		// dentro da pista e das margens da rua (antes do assento: a conta do lugar é a do chão)
		if (!naPista(t, f) || !naPista(t, tr)) {
			return null;
		}
		f = Frota.assentarNaPista(f, t, rodovias.greide(), rodovias.desgaste());
		tr = Frota.assentarNaPista(tr, t, rodovias.greide(), rodovias.desgaste());
		if (f == null || tr == null || !f.deRodas() || !tr.deRodas() || !Pegada.temMeio(f) || !Pegada.temMeio(tr)
				|| Frota.folgaDasRodas(f, t, rodovias.greide(), rodovias.desgaste()) > Frota.FOLGA_TOLERAVEL
				|| Frota.folgaDasRodas(tr, t, rodovias.greide(), rodovias.desgaste()) > Frota.FOLGA_TOLERAVEL) {
			return null;
		}
		// o pivô das duas no mesmo ponto (a junta sem buraco: a sanfona entra 5 px em cada caixa)
		double[] jf = ponto(f, PIVO_NA_FRENTE);
		double[] jt = ponto(tr, -PIVO_NA_TRAS);
		if (Math.sqrt(Math.pow(jf[0] - jt[0], 2) + Math.pow(jf[1] - jt[1], 2) + Math.pow(jf[2] - jt[2], 2)) > JUNTA_MAXIMA) {
			return null;
		}
		// o mobiliário (menos o do próprio ponto de ônibus, como o ônibus do ponto: Frota.sortear)
		if (Frota.encosta(f, t, reservas(rodovias, t, bus)) || Frota.encosta(tr, t, reservas(rodovias, t, bus))) {
			return null;
		}
		// os veículos dos chunks das duas caixas (a lista que o mundo põe, sem este ônibus, e os trens), a coleta e a queda
		Set<Long> chunks = new HashSet<>();
		for (Carro c : new Carro[] {f, tr}) {
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				chunks.add(((long) Math.floorDiv(cel.x(), 16) << 32) ^ (Math.floorDiv(cel.z(), 16) & 0xFFFFFFFFL));
			}
		}
		List<Carro> outros = new ArrayList<>();
		boolean antes = CALCULANDO.get();
		CALCULANDO.set(true);
		try {
			for (long k : chunks) {
				int cx = (int) (k >> 32) * 16;
				int cz = (int) k * 16;
				QuedasNaMetropole.NoChunk queda = QuedasNaMetropole.perto(rodovias, cx, cz, cx + 15, cz + 15);
				if (queda.engole(f) || queda.engole(tr)) {
					return null;
				}
				Set<Long> coleta = Estacionar.colunasDaColeta(rodovias, cx, cz);
				if (!coleta.isEmpty() && (Estacionar.encostaNaColeta(f, coleta) || Estacionar.encostaNaColeta(tr, coleta))) {
					return null;
				}
				for (Carro o : Estacionar.veiculosDoChunk(rodovias, cx, cz, queda, false).carros()) {
					if (!(o.tipo() == TipoDeCarro.ONIBUS && chave(o) == chave(bus))) {
						outros.add(o);
					}
				}
				// os trens (o da passagem de nível): vêm por outra lista no construir
				for (NaFerrovia v : Composicoes.perto(rodovias, cx, cz, cx + 15, cz + 15)) {
					outros.add(v.carro());
				}
			}
		} finally {
			CALCULANDO.set(antes);
		}
		if (NaFrente.encostaEmAlgum(f, outros) || NaFrente.encostaEmAlgum(tr, outros)) {
			return null;
		}
		Mecanismo pose = Mecanismo.daBase9(new Mecanismo.Base9(-giroTotal / 2, 0, 0, 0, 0, 0, 0, 0));
		return new Par(f, tr, giroTotal, pose, Math.abs(giro) >= 4 ? "dobrado" : "reto", chave(bus));
	}

	/** O pivô da caixa no mundo (o ponto do eixo dela a 'z' blocos do meio, no espaço do gerador: + para trás, na altura do piso). */
	static double[] ponto(Carro c, double z) {
		double[] w = Postura.matriz(c).noMundo(0, ALTURA_DA_JUNTA, z);
		return new double[] {c.x() + w[0], c.chao() + w[1], c.z() + w[2]};
	}

	/** Os quatro cantos de baixo da caixa dentro da pista (a meia pista) e entre as margens da rua (as pontas que chegam na praça e nas esquinas). */
	private static boolean naPista(Trecho t, Carro c) {
		Postura.Matriz m = Postura.matriz(c);
		double w = c.tipo().largura / 32.0;
		double frente = Double.MAX_VALUE;
		double tras = -Double.MAX_VALUE;
		for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			frente = Math.min(frente, k[2]);
			tras = Math.max(tras, k[5]);
		}
		double de = margem(t.a(), t.via());
		double ate = t.comprimento() - margem(t.b(), t.via());
		for (double x : new double[] {-w, w}) {
			for (double z : new double[] {frente, tras}) {
				double[] p = m.noMundo(x, 0, z);
				Povoados.Posicao q = Povoados.posicao(t, c.x() + p[0], c.z() + p[2]);
				if (q == null || Math.abs(q.lado()) > t.via().meiaPista + 0.1 || q.estacao() < de || q.estacao() > ate) {
					return false;
				}
			}
		}
		return true;
	}

	/** A margem da ponta da rua (a do Frota.margem: a praça do centro cobre a pista; nas esquinas, 9). */
	private static double margem(Povoados.Povoado no, Via via) {
		return switch (no.tipo()) {
			case METROPOLE -> PlantaDaMetropole.PRACA * Math.sqrt(2) + 4;
			case VILA -> PlantaDaVila.PRACA * Math.sqrt(2) + 4;
			default -> 9;
		};
	}

	/** As reservas do mobiliário do trecho e dos bloqueios, menos as do ponto de ônibus em que o ônibus está (o abrigo e a placa ficam ao lado). */
	private static List<double[]> reservas(Rodovias rodovias, Trecho t, Carro bus) {
		Sinalizacao s = rodovias.sinalizacaoDe(t);
		List<double[]> todas = new ArrayList<>(s != null ? s.reservas(t) : List.of());
		todas.addAll(rodovias.reservasDosBloqueios(t));
		Povoados.Posicao pb = Povoados.posicao(t, bus.x(), bus.z());
		Sinalizacao.Ponto ponto = null;
		if (s != null && pb != null) {
			for (Sinalizacao.Ponto p : s.pontosDeOnibus(t)) {
				if (Math.signum(pb.lado()) == p.lado() && pb.estacao() >= p.estacao() - 2 && pb.estacao() <= p.estacao() + p.comprimento() + 2) {
					ponto = p;
				}
			}
		}
		if (ponto == null) {
			return todas;
		}
		List<double[]> outras = new ArrayList<>();
		for (double[] r : todas) {
			if (r[1] < ponto.estacao() - 1 || r[0] > ponto.estacao() + ponto.comprimento() + 1 || Math.signum(r[2] + r[3]) != ponto.lado()) {
				outras.add(r);
			}
		}
		return outras;
	}

	// ============================================================================================== a vitrine (o /dd veiculos4c vitrine)
	/** Um item da vitrine: a caixa, a pose (a sanfona da de trás) e o nome. */
	public record NaVitrine(Carro carro, Mecanismo pose, String cena) {
	}

	/**
	 * Os itens do articulado na vitrine da 4C (VitrineDa4C, no fim da fila; cada caixa no seu lugar, a 'passo' blocos em x a partir de 'x'): a
	 * caixa da frente na pintura de uma cidade, com o ar, os espelhos e a porta da frente aberta; a de trás com a sanfona girada de -8 graus (o
	 * dobrado de 16), o ar e a porta aberta. O articulado montado se vê no mundo (o /dd veiculos4c ir onibus_articulado).
	 */
	public static List<NaVitrine> vitrine(double x, int passo, double z, int y, float rumo) {
		TipoDeCarro tf = TipoDeCarro.ONIBUS_ARTICULADO;
		TipoDeCarro tt = TipoDeCarro.ONIBUS_ARTICULADO_TRAS;
		Carro f = new Carro(tf, x, z, y, rumo, 0, 0, Postura.Apoio.CHAO, 0x3E5E8E, 0xD8D2C0, 1, 0, 0, 1, -1, 0,
				tf.bit("ar") | tf.bit("espelho_e") | tf.bit("espelho_d"), 0, 0x0A47_0001L);
		Carro t = new Carro(tt, x + passo, z, y, rumo, 0, 0, Postura.Apoio.CHAO, 0x3E5E8E, 0xD8D2C0, 1, 0, 0, 1, -1, 0, tt.bit("ar"), 0, 0x0A47_0002L);
		return List.of(new NaVitrine(f, Mecanismo.REPOUSO, "ônibus articulado: a caixa da frente, a porta da frente aberta"),
				new NaVitrine(t, Mecanismo.daBase9(new Mecanismo.Base9(-8, 0, 0, 0, 0, 0, 0, 0)),
						"ônibus articulado: a caixa de trás com a sanfona (girada de -8 graus: o dobrado de 16), a porta aberta"));
	}

	// ============================================================================================== a câmera (Busca4C2)
	/** Os articulados das ruas das metrópoles que passam perto do retângulo (o meio da caixa da frente nele): a mesma conta do mundo. */
	static void achados(Rodovias r, int x0, int z0, int x1, int z1, List<Busca4C2.Achado> l) {
		Set<Long> vistos = new HashSet<>();
		for (com.devilsden.ruinas.cidade.Planta p : Busca4C2.cidades(r, x0, z0, x1, z1)) {
			if (!(p instanceof PlantaDaMetropole m)) {
				continue;
			}
			for (Trecho t : m.ruas()) {
				if (Povoados.indicesPerto(t, x0, z0, x1, z1, TipoDeCarro.ALCANCE_DA_RUA + 24) == null || !vistos.add(t.semente())) {
					continue;
				}
				for (Carro c : Frota.daEstrada(r, t)) {
					// o meio da caixa da frente fica a DO_MEIO do meio do ônibus: o ônibus longe do retângulo nem faz a conta
					if (c.tipo() != TipoDeCarro.ONIBUS || c.x() < x0 - 6 || c.x() > x1 + 7 || c.z() < z0 - 6 || c.z() > z1 + 7) {
						continue;
					}
					Par par = doOnibus(r, t, c);
					if (par != null && par.frente().x() >= x0 && par.frente().x() <= x1 + 1 && par.frente().z() >= z0 && par.frente().z() <= z1 + 1) {
						Carro f = par.frente();
						l.add(new Busca4C2.Achado(new Veiculos4C.Alvo(f.x(), f.chao(), f.z(), f.rumo(), String.format(java.util.Locale.ROOT,
								"%s (%s, %.0f graus) em (%.1f, %.1f, %.1f)", f.tipo().nome(), par.cena(), par.giro(), f.x(), f.chao(), f.z())), f, null, null));
					}
				}
			}
		}
	}
}
