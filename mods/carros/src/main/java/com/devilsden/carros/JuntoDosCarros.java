package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * AS PEÇAS SOLTAS JUNTO DOS CARROS (16/10/2026; o pedido do dono de 06/10/2026, a memória props-junto-dos-veiculos: "na fase dos props:
 * rodas, pneus e peças jogados perto, portas caídas"; o plano da decoração, docs/design/estudos/expansao/decoracao.md, a linha
 * C/JuntoDosCarros.java). As peças são VEÍCULOS do mod Carros (os tipos PECA_*_DE_CARRO, PECA_CAPO, PECA_PARA_CHOQUE, PECA_MIUDEZAS,
 * PECA_PNEUS_EMPILHADOS; a roda grande do caminhão e do ônibus é a PECA_RODA dos aviões), e quem as põe é o Estacionar, lendo a FICHA
 * de cada carro:
 * <ul>
 * <li>o carro SEM RODAS (rodas 2): a roda largada do lado dele, DEITADA no chão (a do caminhão e do ônibus, a roda grande; a
 * ressalva do dono de 16/10/2026: "vi uma roda de um carro perpendicular 90 graus em relação ao solo, o que foi bem estranho, já que
 * num cenário real, elas estariam caídas": nenhuma roda solta fica mais de pé, nem a do acostamento nem a do posto);</li>
 * <li>o carro SEM UMA PORTA (portaFaltando): a porta caída no chão do lado dela, na cor dele;</li>
 * <li>o BATIDO (os amassados): o para-choque torto na frente ou atrás (a zona amassada), o capô amassado na frente (a frente pesada) e
 * as MIUDEZAS (os cacos do vidro estourado, o retrovisor do lado amassado, a calota do carro só com os aros);</li>
 * <li>e, fora dos carros, um ou outro PNEU SOLTO no acostamento das rodovias e as PILHAS DE PNEUS encostadas nas paredes do posto (a
 * conveniência, a oficina, os pneus e os tambores do pátio), do lado de fora.</li>
 * </ul>
 * ⚑ Os carros não mudam: as peças são um ACRÉSCIMO, cada uma com o sorteio dela (a semente do carro, do trecho ou do posto misturada
 * com o sal da peça); nenhum sorteio da Frota, das Vagas, da Mistura ou das Pinturas é tocado (o MilitaresTest guarda a impressão
 * digital deles; o JuntoDosCarrosTest confere que a lista dos carros sai igual).
 * <p>
 * A conta tem duas partes. Os CANDIDATOS (doCarro, daRodovia, doPosto) são puros: onde cada peça cairia, com o chão provisório. O
 * noChunk escolhe os do chunk: a peça só entra se toda a sombra dela (o retângulo no chão, com a folga) cai neste chunk (cada peça é de um
 * chunk só: nunca sai pela metade, gere-se primeiro o chunk que for), se o CHÃO debaixo dela é um só (o mesmo topo em todas as colunas:
 * nada flutua nem entra no chão; a parede, o meio-fio, o degrau de meio bloco e o barranco recusam a peça), se todas as células dela
 * estão livres (nada dentro de parede, de poste ou de outro veículo) e se não encosta em nenhum veículo nem noutra peça (o retângulo de
 * cada um, com a folga). Os números (as chances, as distâncias) são PROPOSTA do agente.
 * <p>
 * AS PEÇAS RECONHECÍVEIS (a atualização de variação, 17/10/2026, a frente 1V; o pedido do dono de 16/10/2026: as peças "indistinguíveis —
 * parecem blocos pretos genéricos"; o plano da variação §5.2 B e C): a porta de 2 px com o forro, caída de cara no chão em PORTA_DE_CARA (o
 * forro para cima); o capô em tenda; a FRENTE ARRANCADA (o para-choque na cor do carro com a grade e os faróis) no lugar do para-choque da
 * frente do batido pesado (o para-choque fica o de trás e o da frente leve), de costas ou de cara no chão; as miudezas menores, com o
 * retrovisor na cor do carro; o RADIADOR do lado da frente arrancada da batida na parede; as ENGRENAGENS do diferencial aberto do caminhão sem
 * rodas. Os sorteios novos saem de um sorteio à parte (SAL_DAS_PECAS_NOVAS): os de antes de cada peça não andam, e o que muda nas peças das
 * rodovias de hoje é só o que o plano lista (a prova do RodoviasDeAntesTest, a digital pelo sorteio).
 */
public final class JuntoDosCarros {
	/** Os tipos novos das peças dos carros (a roda grande é a PECA_RODA dos aviões, de antes). */
	public static final List<TipoDeCarro> TIPOS = List.of(TipoDeCarro.PECA_RODA_DE_CARRO, TipoDeCarro.PECA_PORTA_DE_CARRO, TipoDeCarro.PECA_CAPO,
			TipoDeCarro.PECA_PARA_CHOQUE, TipoDeCarro.PECA_MIUDEZAS, TipoDeCarro.PECA_PNEUS_EMPILHADOS, TipoDeCarro.PECA_FRENTE_DE_CARRO, TipoDeCarro.PECA_MOTOR,
			TipoDeCarro.PECA_RADIADOR, TipoDeCarro.PECA_ENGRENAGENS);
	/** O sal do sorteio das peças novas e das escolhas novas das de antes (a atualização de variação, 17/10/2026: o plano, §9.4). */
	static final long SAL_DAS_PECAS_NOVAS = 0xCA77_0045L;
	/** A porta caída de cara no chão (o forro para cima); a frente arrancada de cara no chão (as costas pretas para cima). */
	static final double PORTA_DE_CARA = 0.5;
	static final double FRENTE_DE_CARA = 0.4;
	/** O radiador do lado da frente arrancada da batida na parede; as engrenagens do caminhão sem rodas (o diferencial aberto). */
	static final double RADIADOR = 0.2;
	/** O para-choque pintado na cor do carro (os outros, o plástico velho, cinza de sol: PLASTICO). */
	static final double PARA_CHOQUE_PINTADO = 0.6;
	static final int PLASTICO = 0x6E6A64;
	static final double ENGRENAGENS_DO_CAMINHAO = 0.15;

	// ------------------------------------------------------------------------------- as chances (PROPOSTA do agente, 16/10/2026)
	/** O carro sem rodas tem ao menos uma roda largada perto (o caminhão e o ônibus: RODA_DO_GRANDE); 30% deles, duas. */
	static final double RODA = 0.75;
	static final double SEGUNDA_RODA = 0.3;
	static final double RODA_DO_GRANDE = 0.5;
	/**
	 * A roda largada ficava de pé, encostada na lataria, nesta chance (16/10/2026). ⛑ 16/10/2026 (a ressalva do dono): toda roda solta
	 * fica DEITADA. O dado continua sendo tirado (os sorteios seguintes de cada roda não mudam: a roda que já era deitada sai igual); a
	 * que era de pé deita no mesmo lugar sorteado para a deitada, com o lado da rolagem pelo giro (sem tirar dado novo).
	 */
	static final double RODA_DE_PE = 0.35;
	/** A porta que falta está caída do lado dela. */
	static final double PORTA = 0.65;
	/** O para-choque da zona amassada (a frente ou a traseira) no chão: leve e pesada. */
	static final double PARA_CHOQUE_LEVE = 0.25;
	static final double PARA_CHOQUE_PESADA = 0.6;
	/** O capô arrancado da frente pesada. */
	static final double CAPO = 0.35;
	/** Os cacos: o sem vidro batido ou virado; o trincado batido. */
	static final double CACOS_SEM_VIDRO = 0.5;
	static final double CACOS_TRINCADO = 0.12;
	/** O retrovisor do lado amassado; a calota do carro só com os aros. */
	static final double RETROVISOR = 0.35;
	static final double CALOTA = 0.2;
	/** O pneu solto no acostamento da rodovia: um a cada 250 a 700 blocos de rodovia (dos dois lados). */
	static final double[] ESPACO_NA_RODOVIA = {250, 700};
	/** As pilhas de pneus de cada posto (de 1 a 3) e os pneus soltos (de 0 a 2). */
	static final int PILHAS = 3;
	static final int SOLTOS_NO_POSTO = 2;
	/** A folga (blocos) entre a peça e qualquer veículo ou outra peça. */
	static final double FOLGA = 0.08;
	/**
	 * O quanto o chão da peça pode ficar abaixo do chão do carro (blocos: a peça que rolou para a valeta rasa) e acima dele (o meio-fio
	 * da calçada; nunca em cima de um muro).
	 */
	static final double DESNIVEL = 1.0;
	static final double SUBIDA = 0.5;

	private JuntoDosCarros() {
	}

	/**
	 * O CHÃO onde a peça assenta, no chunk dela: o topo firme da coluna (o y do bloco mais o alto da forma dele: o meio bloco dá ,5), perto
	 * da altura pedida, ou NaN (nada firme ali, ou outro veículo); e se a célula está livre para um pedaço da peça. O Estacionar responde
	 * pelo mundo; os testes, pela conta.
	 */
	public interface Chao {
		double topo(int bx, int bz, double perto);

		boolean livre(int x, int y, int z);
	}

	// =============================================================================================== os candidatos

	/** O sorteio de uma parte (cada peça com o dela: uma a mais ou a menos não muda as outras). */
	private static SplittableRandom sorteio(long semente, long sal) {
		return new SplittableRandom(Povoados.mistura(semente ^ 0x9EC4_5017_0000L ^ sal * 0x9E37_79B9L));
	}

	private static Carro peca(TipoDeCarro t, double x, double z, double chao, float rumo, float rolagem, int cor, int ferrugem, int rodas, int extras,
			long semente) {
		return comMeio(new Carro(t, x, z, chao, rumo, 0, rolagem, Postura.Apoio.CHAO, cor, -1, ferrugem, 0, rodas, -1, -1, 0, extras, 0, semente));
	}

	/** Os empurrões que procuram a coluna do meio (blocos): a peça fina (a roda de pé tem 4 px) pode cair entre as retas da Pegada. */
	private static final double[][] EMPURROES = {{0.07, 0}, {-0.07, 0}, {0, 0.07}, {0, -0.07}, {0.07, 0.07}, {-0.07, -0.07}, {0.07, -0.07},
		{-0.07, 0.07}, {0.14, 0}, {-0.14, 0}, {0, 0.14}, {0, -0.14}};

	/**
	 * A peça com a COLUNA DO MEIO (3 ou mais das 16 retas dela acertam a peça: Pegada), empurrada de até 0,14 bloco se preciso (a conta
	 * só da peça: a mesma em qualquer chunk). Sem nenhuma, a de antes (o noChunk a recusa: sem o bloco do meio, não se desenha).
	 */
	static Carro comMeio(Carro p) {
		if (Pegada.raios(p, p.mestreX(), p.mestreZ()) >= 3) {
			return p;
		}
		for (double[] e : EMPURROES) {
			Carro q = p.comLugar(p.x() + e[0], p.z() + e[1], p.chao());
			if (Pegada.raios(q, q.mestreX(), q.mestreZ()) >= 3) {
				return q;
			}
		}
		return p;
	}

	/** O veículo tem as peças soltas (os de quatro rodas e mais da rua: o carro, o de serviço, o ônibus, o caminhão)? */
	static boolean temPecas(TipoDeCarro t) {
		// o caminhão de lixo (a atualização de variação, 17/10/2026) é MAQUINA, mas é um caminhão da rua: a roda grande do sem rodas, as engrenagens
		return switch (t.categoria) {
			case CARRO, SERVICO, ONIBUS, CAMINHAO -> true;
			default -> t == TipoDeCarro.CAMINHAO_DE_LIXO;
		};
	}

	/** O veículo grande (o ônibus, os caminhões, o bombeiro): a roda grande, sem a porta nem o capô do carro. */
	static boolean grande(TipoDeCarro t) {
		return t.comprimento > 100;
	}

	/**
	 * Uma PEÇA e os LUGARES dela, na ordem de preferência: o sorteado e os de reserva (o outro lado do carro, mais perto, mais para a
	 * frente...: a mesma peça, o mesmo estado, a mesma semente). O noChunk põe o primeiro que serve; um lugar só é tentado no chunk dele, e
	 * a reserva só depois que todos os de antes foram recusados ali mesmo (o que cai em dois chunks é recusado por todos): a peça sai uma
	 * vez só, gere-se primeiro o chunk que for.
	 */
	public record Solta(List<Carro> lugares) {
		public Carro primeiro() {
			return this.lugares.get(0);
		}
	}

	/** Monta o carro da peça num lugar (ao longo da frente e para a direita do carro, blocos) com um rumo. */
	private interface Lugar {
		Carro em(double ao, double lat, float rumo);
	}

	/**
	 * AS PEÇAS DO CARRO (os candidatos, no chão do carro): pela ficha dele. Os lados e as pontas vêm do RETÂNGULO do carro no chão (a
	 * sombra dele na pose: o virado de lado tem outra largura), com a frente e a direita do rumo.
	 */
	public static List<Solta> doCarro(Carro c) {
		TipoDeCarro t = c.tipo();
		if (!temPecas(t)) {
			return List.of();
		}
		boolean grande = grande(t);
		Retangulo k = Retangulo.de(c);
		double ra = Math.toRadians(c.rumo());
		double fx = -Math.sin(ra);
		double fz = Math.cos(ra);
		double dx = -Math.cos(ra);
		double dz = -Math.sin(ra);
		double comprido = k.a1 - k.a0;
		double meio = (k.a0 + k.a1) / 2;
		// o virado de cabeça para baixo tem a direita do modelo do outro lado
		boolean deCabeca = Math.abs(c.rolagem()) > 90;
		List<Solta> pecas = new ArrayList<>();
		// o sorteio das escolhas novas (17/10/2026): sempre os mesmos dados, na mesma ordem (a porta de cara, a frente de cara, o radiador, as
		// engrenagens e os lugares delas), tirados de um sorteio à parte: os de antes de cada peça não andam
		SplittableRandom novas = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL_DAS_PECAS_NOVAS));
		boolean portaDeCara = novas.nextDouble() < PORTA_DE_CARA;
		boolean frenteDeCara = novas.nextDouble() < FRENTE_DE_CARA;
		double uRadiador = novas.nextDouble();
		double uEngrenagens = novas.nextDouble();
		boolean paraChoquePintado = novas.nextDouble() < PARA_CHOQUE_PINTADO;
		// as rodas do sem rodas
		SplittableRandom q = sorteio(c.semente(), 1);
		double uRoda = q.nextDouble();
		boolean segunda = q.nextDouble() < SEGUNDA_RODA;
		if (c.rodas() == 2 && uRoda < (grande ? RODA_DO_GRANDE : RODA)) {
			TipoDeCarro tr = grande ? TipoDeCarro.PECA_RODA : TipoDeCarro.PECA_RODA_DE_CARRO;
			int n = !grande && segunda ? 2 : 1;
			int ladoAnterior = 0;
			for (int i = 0; i < n; i++) {
				double eixo = (q.nextBoolean() ? 1 : -1) * comprido / 2 * (0.35 + 0.3 * q.nextDouble());
				int lado = i > 0 ? -ladoAnterior : q.nextBoolean() ? 1 : -1;
				ladoAnterior = lado;
				// o dado de antes (de pé ou deitada): tirado, para os sorteios seguintes não mudarem; a de pé agora deita (16/10/2026)
				boolean eraDePe = q.nextDouble() < RODA_DE_PE;
				double folga = q.nextDouble();
				float rumoLivre = (float) (q.nextDouble() * 360);
				float torto = (float) ((q.nextDouble() - 0.5) * 24);
				int rodas = q.nextDouble() < 0.45 ? 1 : 0;
				long s = q.nextLong();
				// a deitada de antes tirava o lado da rolagem; a que era de pé o tira do giro (o mesmo número de dados de antes)
				float rolagem = eraDePe ? (torto >= 0 ? 90 : -90) : q.nextBoolean() ? 90 : -90;
				// deitada no chão, um pouco afastada da lataria (o diâmetro dela no chão)
				double off = tr.comprimento / 32.0 + 0.15 + 0.9 * folga;
				double perto = tr.comprimento / 32.0 + 0.15;
				float rumo = rumoLivre;
				Lugar l = (ao, lat, r) -> peca(tr, k.cx + fx * ao + dx * lat, k.cz + fz * ao + dz * lat, c.chao(), r, rolagem, 0,
						Math.max(1, c.ferrugem()), rodas, 0, s);
				double ao = meio + eixo;
				double ao2 = meio - eixo;
				pecas.add(new Solta(List.of(l.em(ao, lateral(k, lado, off), rumo), l.em(ao, lateral(k, lado, perto), rumo),
						l.em(ao, lateral(k, -lado, off), rumo), l.em(ao, lateral(k, -lado, perto), rumo), l.em(ao2, lateral(k, lado, perto), rumo),
						l.em(ao2, lateral(k, -lado, perto), rumo))));
			}
		}
		// a porta que falta: sempre do lado dela (mais perto, mais longe, mais para a frente ou para trás, atravessada)
		q = sorteio(c.semente(), 2);
		double uPorta = q.nextDouble();
		if (!grande && c.portaFaltando() >= 0 && uPorta < PORTA) {
			int lado = c.portaFaltando() == 1 ? 1 : -1;
			if (deCabeca) {
				lado = -lado;
			}
			double ao = meio + comprido * (0.12 + (q.nextDouble() - 0.5) * 0.3);
			double meia = TipoDeCarro.PECA_PORTA_DE_CARRO.largura / 32.0;
			double off = meia + 0.12 + 1.0 * q.nextDouble();
			float rumo = c.rumo() + (q.nextBoolean() ? 0 : 180) + (float) ((q.nextDouble() - 0.5) * 50);
			long s = q.nextLong();
			// a porta de cara no chão (17/10/2026): o forro para cima
			float rolagemDaPorta = portaDeCara ? 180 : 0;
			Lugar l = (a, lat, r) -> peca(TipoDeCarro.PECA_PORTA_DE_CARRO, k.cx + fx * a + dx * lat, k.cz + fz * a + dz * lat, c.chao(), r, rolagemDaPorta,
					c.cor(), c.ferrugem(), 0, 0, s);
			int ld = lado;
			pecas.add(new Solta(List.of(l.em(ao, lateral(k, ld, off), rumo), l.em(ao, lateral(k, ld, meia + 0.12), rumo),
					l.em(ao - 0.5, lateral(k, ld, meia + 0.12), rumo), l.em(ao + 0.5, lateral(k, ld, meia + 0.12), rumo),
					l.em(ao, lateral(k, ld, off + 0.6), rumo), l.em(ao, lateral(k, ld, 0.62), rumo + 90))));
		}
		int frente = Amassado.grau(Amassado.Zona.FRENTE, c.amassado(Amassado.Zona.FRENTE));
		int traseira = Amassado.grau(Amassado.Zona.TRASEIRA, c.amassado(Amassado.Zona.TRASEIRA));
		// o capô da frente pesada: na frente (de lado a lado), mais perto, ou na quina, de lado
		q = sorteio(c.semente(), 3);
		double uCapo = q.nextDouble();
		if (!grande && frente == 2 && uCapo < CAPO) {
			double meia = TipoDeCarro.PECA_CAPO.comprimento / 32.0;
			double ao = k.a1 + meia + 0.15 + 1.0 * q.nextDouble();
			double centro = (k.b0 + k.b1) / 2;
			double lat = centro + (q.nextDouble() - 0.5) * (k.b1 - k.b0) * 0.6;
			float rumo = c.rumo() + (float) ((q.nextDouble() - 0.5) * 70) + (q.nextDouble() < 0.25 ? 180 : 0);
			long s = q.nextLong();
			Lugar l = (a, lt, r) -> peca(TipoDeCarro.PECA_CAPO, k.cx + fx * a + dx * lt, k.cz + fz * a + dz * lt, c.chao(), r, 0, c.cor(), c.ferrugem(), 0,
					0, s);
			double quina = TipoDeCarro.PECA_CAPO.largura / 32.0 + 0.15;
			pecas.add(new Solta(List.of(l.em(ao, lat, rumo), l.em(k.a1 + meia + 0.15, lat, rumo), l.em(k.a1 + meia + 0.15, 2 * centro - lat, rumo),
					l.em(k.a1 - meia, lateral(k, 1, quina), rumo + 90), l.em(k.a1 - meia, lateral(k, -1, quina), rumo + 90))));
		}
		// o para-choque da zona amassada (a frente antes; sem ela, a traseira): atravessado na ponta, ou ao longo do carro, no lado
		q = sorteio(c.semente(), 4);
		double uFrente = q.nextDouble();
		double uTras = q.nextDouble();
		boolean daFrente = frente > 0 && uFrente < (frente == 2 ? PARA_CHOQUE_PESADA : PARA_CHOQUE_LEVE);
		boolean deTras = !daFrente && traseira > 0 && uTras < (traseira == 2 ? PARA_CHOQUE_PESADA : PARA_CHOQUE_LEVE);
		if (!grande && (daFrente || deTras)) {
			// a FRENTE ARRANCADA (17/10/2026) no lugar do para-choque da frente pesada: atravessada na frente (o comprido dela é o x: o rumo do
			// carro), na cor dele, de costas ou de cara no chão; os mesmos dados de antes, as medidas dela
			boolean arrancada = daFrente && frente == 2;
			TipoDeCarro tp = arrancada ? TipoDeCarro.PECA_FRENTE_DE_CARRO : TipoDeCarro.PECA_PARA_CHOQUE;
			double meia = (arrancada ? tp.comprimento : tp.largura) / 32.0;
			double longe = meia + 0.12 + 0.8 * q.nextDouble();
			double centro = (k.b0 + k.b1) / 2;
			double lat = centro + (q.nextDouble() - 0.5) * (k.b1 - k.b0) * 0.7;
			float rumo = c.rumo() + (arrancada ? 0 : 90) + (float) ((q.nextDouble() - 0.5) * 60);
			long s = q.nextLong();
			int sinal = daFrente ? 1 : -1;
			double ponta = daFrente ? k.a1 : k.a0;
			float rolagem = arrancada && frenteDeCara ? 180 : 0;
			int cor = arrancada || paraChoquePintado ? c.cor() : PLASTICO;
			Lugar l = (a, lt, r) -> peca(tp, k.cx + fx * a + dx * lt, k.cz + fz * a + dz * lt, c.chao(), r, rolagem, cor, c.ferrugem(), 0, 0, s);
			double comprimento = (arrancada ? tp.largura : tp.comprimento) / 32.0;
			float aoLongo = arrancada ? c.rumo() + 90 : c.rumo();
			pecas.add(new Solta(List.of(l.em(ponta + sinal * longe, lat, rumo), l.em(ponta + sinal * (meia + 0.12), lat, rumo),
					l.em(ponta + sinal * (meia + 0.12), 2 * centro - lat, rumo),
					l.em(ponta - sinal * comprimento * 0.5, lateral(k, 1, meia + 0.12), aoLongo),
					l.em(ponta - sinal * comprimento * 0.5, lateral(k, -1, meia + 0.12), aoLongo))));
			// o RADIADOR do lado da frente arrancada da batida na parede (17/10/2026; o plano §5.2 C): deitado na frente, do outro lado dela
			if (arrancada && Amassado.base(Amassado.Zona.FRENTE, c.amassado(Amassado.Zona.FRENTE)) == Amassado.PAREDE && uRadiador < RADIADOR) {
				TipoDeCarro tr = TipoDeCarro.PECA_RADIADOR;
				double mr = tr.comprimento / 32.0 + 0.15;
				double latR = 2 * centro - lat + (lat > centro ? -0.4 : 0.4);
				float rumoR = c.rumo() + (float) ((novas.nextDouble() - 0.5) * 80);
				long sr = novas.nextLong();
				Lugar lr = (a, lt, r) -> peca(tr, k.cx + fx * a + dx * lt, k.cz + fz * a + dz * lt, c.chao(), r, 0, 0, c.ferrugem(), 0, 0, sr);
				pecas.add(new Solta(List.of(lr.em(k.a1 + mr + 0.4, latR, rumoR), lr.em(k.a1 + mr, latR, rumoR), lr.em(k.a1 + mr + 0.9, centro, rumoR),
						lr.em(k.a1 + mr, lateral(k, lat > centro ? -1 : 1, 0.3), rumoR + 90))));
			}
		}
		// as miudezas: os cacos do vidro estourado, o retrovisor do lado amassado, a calota do carro só com os aros
		q = sorteio(c.semente(), 5);
		double uCacos = q.nextDouble();
		double uRetrovisor = q.nextDouble();
		double uCalota = q.nextDouble();
		boolean batido = Amassado.algum(c.amassado()) || !c.deRodas();
		boolean cacos = c.vidro() == 2 && batido && uCacos < CACOS_SEM_VIDRO || c.vidro() == 1 && batido && uCacos < CACOS_TRINCADO;
		int ladoE = Amassado.grau(Amassado.Zona.LADO_E, c.amassado(Amassado.Zona.LADO_E));
		int ladoD = Amassado.grau(Amassado.Zona.LADO_D, c.amassado(Amassado.Zona.LADO_D));
		boolean retrovisor = !grande && (ladoE > 0 || ladoD > 0) && uRetrovisor < RETROVISOR;
		boolean calota = !grande && c.rodas() == 1 && uCalota < CALOTA;
		boolean ladoDoRetrovisor = q.nextBoolean();
		boolean ladoLivre = q.nextBoolean();
		double uAo = q.nextDouble();
		double uOff = q.nextDouble();
		float rumoMiudo = (float) (q.nextDouble() * 360);
		long sm = q.nextLong();
		if (cacos || retrovisor || calota) {
			TipoDeCarro tm = TipoDeCarro.PECA_MIUDEZAS;
			int extras = (cacos ? tm.bit("cacos") : 0) | (retrovisor ? tm.bit("retrovisor") : 0) | (calota ? tm.bit("calota") : 0);
			int lado = retrovisor ? (ladoD > 0 && (ladoE == 0 || ladoDoRetrovisor) ? 1 : -1) : ladoLivre ? 1 : -1;
			if (retrovisor && deCabeca) {
				lado = -lado;
			}
			double ao = retrovisor ? k.a0 + comprido * 0.72 : meio + (uAo - 0.3) * comprido * 0.8;
			// a meia medida da peça (17/10/2026: 12 x 12 px, antes 16) e a folga; o retrovisor na cor do carro (a capa tinge)
			double meiaM = tm.largura / 32.0;
			double off = meiaM + 0.08 + 0.6 * uOff;
			double rente = meiaM + 0.08;
			Lugar l = (a, lt, r) -> peca(tm, k.cx + fx * a + dx * lt, k.cz + fz * a + dz * lt, c.chao(), r, 0, c.cor(), c.ferrugem(), 0, extras, sm);
			int ld = lado;
			List<Carro> lugares = new ArrayList<>(List.of(l.em(ao, lateral(k, ld, off), rumoMiudo), l.em(ao, lateral(k, ld, rente), rumoMiudo),
					l.em(ao + 0.6, lateral(k, ld, rente), rumoMiudo), l.em(ao - 0.6, lateral(k, ld, rente), rumoMiudo)));
			if (!retrovisor) {
				lugares.add(l.em(ao, lateral(k, -ld, off), rumoMiudo));
				lugares.add(l.em(ao, lateral(k, -ld, rente), rumoMiudo));
			}
			pecas.add(new Solta(lugares));
		}
		// as ENGRENAGENS do caminhão sem rodas (17/10/2026; o plano §5.2 C): o diferencial aberto, do lado do eixo de trás
		if (grande && c.rodas() == 2 && (t.categoria == TipoDeCarro.Categoria.CAMINHAO || t == TipoDeCarro.CAMINHAO_DE_LIXO)
				&& uEngrenagens < ENGRENAGENS_DO_CAMINHAO) {
			TipoDeCarro te = TipoDeCarro.PECA_ENGRENAGENS;
			int lado = novas.nextBoolean() ? 1 : -1;
			double ao = -t.eixoTras / 16.0 + (novas.nextDouble() - 0.5) * 1.2;
			float rumoE = (float) (novas.nextDouble() * 360);
			long se = novas.nextLong();
			Lugar le = (a, lt, r) -> peca(te, k.cx + fx * a + dx * lt, k.cz + fz * a + dz * lt, c.chao(), r, 0, 0, Math.max(1, c.ferrugem()), 0, 0, se);
			double m = te.largura / 32.0 + 0.12;
			pecas.add(new Solta(List.of(le.em(ao, lateral(k, lado, m + 0.3), rumoE), le.em(ao, lateral(k, lado, m), rumoE), le.em(ao, lateral(k, -lado, m),
					rumoE), le.em(ao + 1, lateral(k, lado, m), rumoE), le.em(ao - 1, lateral(k, lado, m), rumoE))));
		}
		return pecas;
	}

	/** A distância para a direita (lado 1) ou para a esquerda (-1) da beira do retângulo do carro, mais 'off'. */
	private static double lateral(Retangulo k, int lado, double off) {
		return lado > 0 ? k.b1 + off : k.b0 - off;
	}

	/**
	 * OS PNEUS SOLTOS NO ACOSTAMENTO da rodovia (os candidatos, no chão do greide): um a cada 250 a 700 blocos, de um lado ou do outro,
	 * no meio do acostamento (de 3,82 a 4,18 do eixo: o acostamento vai de 3,5 a 4,5), DEITADO (⛑ 16/10/2026, a ressalva do dono: a metade
	 * que ficava de pé ao longo da pista também deita; o dado continua sendo tirado); nunca no trecho destruído. Os lugares de reserva: 2,
	 * 4 e 6 blocos adiante ou atrás, no mesmo lado.
	 */
	public static List<Solta> daRodovia(Trecho t, Greide greide, Desgaste desgaste) {
		return daRodovia(t, greide, desgaste, null);
	}

	/**
	 * O mesmo, só com os pneus cujo ponto sorteado cai na caixa 'perto' (x0, z0, x1, z1; null: todos). ⛑ 16/10/2026 (a revisão): o
	 * chunk montava os 7 lugares (o ponto, o greide, a coluna do meio) de TODOS os pneus de cada rodovia perto, a cada chunk; agora só os
	 * de perto. Os sorteios são os mesmos (todos tirados antes da caixa): o pneu de perto sai igual com ou sem ela.
	 */
	static List<Solta> daRodovia(Trecho t, Greide greide, Desgaste desgaste, double[] perto) {
		if (t.via() != Via.RODOVIA) {
			return List.of();
		}
		SplittableRandom r = new SplittableRandom(Povoados.mistura(t.semente() ^ 0x9EC4_5020L));
		List<Solta> pneus = new ArrayList<>();
		double s = 40 + r.nextDouble() * 300;
		while (s < t.comprimento() - 40) {
			int lado = r.nextBoolean() ? 1 : -1;
			double off = 3.82 + 0.36 * r.nextDouble();
			// o dado de antes (de pé ou deitado): tirado, para os pneus seguintes não mudarem; todos deitam (16/10/2026)
			r.nextDouble();
			float giro = (float) (r.nextDouble() * 360);
			int rodas = r.nextDouble() < 0.45 ? 1 : 0;
			int ferrugem = 1 + r.nextInt(3);
			long semente = r.nextLong();
			double proximo = ESPACO_NA_RODOVIA[0] + (ESPACO_NA_RODOVIA[1] - ESPACO_NA_RODOVIA[0]) * r.nextDouble();
			if (perto != null) {
				double[] p0 = Povoados.pontoNaEstacao(t, Math.max(0, Math.min(t.comprimento(), s)));
				if (p0[0] < perto[0] || p0[0] > perto[2] || p0[1] < perto[1] || p0[1] > perto[3]) {
					s += proximo;
					continue;
				}
			}
			List<Carro> lugares = new ArrayList<>();
			for (double passo : new double[] {0, 2, -2, 4, -4, 6, -6}) {
				double e = s + passo;
				if (e < 20 || e > t.comprimento() - 20 || desgaste.destruido(t, e)) {
					continue;
				}
				double[] p = Povoados.pontoNaEstacao(t, e);
				double[] d = Povoados.direcaoNaEstacao(t, e);
				// o lado positivo é o da normal (-dirZ, dirX) (Povoados.posicao)
				double x = p[0] - d[1] * lado * off;
				double z = p[1] + d[0] * lado * off;
				lugares.add(peca(TipoDeCarro.PECA_RODA_DE_CARRO, x, z, greide.altura(t, e), giro, giro < 180 ? 90 : -90, 0, ferrugem, rodas, 0, semente));
			}
			if (!lugares.isEmpty()) {
				pneus.add(new Solta(lugares));
			}
			s += proximo;
		}
		return pneus;
	}

	/**
	 * AS PILHAS DE PNEUS DO POSTO (os candidatos, no chão do lote): de 1 a 3 pilhas de 2 a 5 pneus e de 0 a 2 pneus soltos, cada um
	 * numa célula do lado de FORA (sem nada em cima até o alto do desenho: nunca debaixo da cobertura, da oficina ou da loja) com o chão
	 * do lote, encostada numa parede (o que tem 2 de altura: a loja, a oficina, o pilar) ou nos pneus e nos tambores do pátio. O rumo
	 * quase reto (a pilha cabe na célula dela).
	 */
	public static List<Solta> doPosto(Predio p, Volume v) {
		if (p.tipo() != Predio.Tipo.POSTO) {
			return List.of();
		}
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ 0x9EC4_5030L));
		List<int[]> lugares = new ArrayList<>();
		for (int z = 1; z < v.profundidade - 1; z++) {
			for (int x = 1; x < v.largura - 1; x++) {
				if (!v.em(x, 0, z).solida() || !aCeuAberto(v, x, z) || !encostado(v, x, z)) {
					continue;
				}
				lugares.add(new int[] {x, z});
			}
		}
		// embaralha (Fisher-Yates, pelo sorteio do posto)
		for (int i = lugares.size() - 1; i > 0; i--) {
			int j = r.nextInt(i + 1);
			int[] a = lugares.get(i);
			lugares.set(i, lugares.get(j));
			lugares.set(j, a);
		}
		int pilhas = 1 + r.nextInt(PILHAS);
		int soltos = r.nextInt(SOLTOS_NO_POSTO + 1);
		List<Solta> pecas = new ArrayList<>();
		List<int[]> usados = new ArrayList<>();
		TipoDeCarro tp = TipoDeCarro.PECA_PNEUS_EMPILHADOS;
		for (int[] l : lugares) {
			if (pecas.size() >= pilhas + soltos) {
				break;
			}
			boolean perto = false;
			for (int[] u : usados) {
				perto |= Math.abs(u[0] - l[0]) <= 1 && Math.abs(u[1] - l[1]) <= 1;
			}
			if (perto) {
				continue;
			}
			usados.add(l);
			double x = p.x0() + l[0] + 0.5 + (r.nextDouble() - 0.5) * 0.1;
			double z = p.z0() + l[1] + 0.5 + (r.nextDouble() - 0.5) * 0.1;
			float rumo = 90 * r.nextInt(4) + (float) ((r.nextDouble() - 0.5) * 20);
			double u = r.nextDouble();
			long semente = r.nextLong();
			if (pecas.size() < pilhas) {
				// de 2 a 5 pneus: 20%, 35%, 30%, 15%
				int quantos = u < 0.2 ? 2 : u < 0.55 ? 3 : u < 0.85 ? 4 : 5;
				int extras = 0;
				for (int n = 3; n <= quantos; n++) {
					extras |= tp.bit("pneu_" + n);
				}
				pecas.add(new Solta(List.of(peca(tp, x, z, p.piso() + 1, rumo, 0, 0, 1, 0, extras, semente))));
			} else {
				// o pneu solto do posto: deitado (⛑ 16/10/2026, a ressalva do dono: os 40% que ficavam de pé também deitam)
				pecas.add(new Solta(List.of(peca(TipoDeCarro.PECA_RODA_DE_CARRO, x, z, p.piso() + 1, rumo, 90, 0, 1 + (int) (u * 2.99), u < 0.7 ? 0 : 1, 0,
						semente))));
			}
		}
		return pecas;
	}

	/** Nada sólido em cima da célula, até o alto do desenho (fora da cobertura, da oficina e da loja). */
	private static boolean aCeuAberto(Volume v, int x, int z) {
		for (int y = 1; y < 12; y++) {
			if (v.em(x, y, z).solida()) {
				return false;
			}
		}
		return true;
	}

	/** Encostada numa parede (2 de altura) ou nos pneus e nos tambores do pátio (os 4 vizinhos). */
	private static boolean encostado(Volume v, int x, int z) {
		int[][] vizinhos = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
		for (int[] d : vizinhos) {
			Peca baixo = v.em(x + d[0], 1, z + d[1]);
			if (baixo == Peca.PNEUS || baixo == Peca.TAMBOR || baixo.solida() && v.em(x + d[0], 2, z + d[1]).solida()) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Os candidatos que podem cair no chunk de (x0, z0): as peças dos carros da lista (os de antes do chunk: a Frota, a rotatória, os
	 * bloqueios, as vagas, a frente dos prédios), os pneus do acostamento das rodovias que passam perto (só o pedaço de pé, como a
	 * Frota) e as pilhas dos postos que encostam no chunk. O noChunk escolhe.
	 */
	public static List<Solta> candidatos(Rodovias rodovias, int x0, int z0, List<Carro> carros) {
		List<Solta> lista = new ArrayList<>();
		for (Carro c : carros) {
			lista.addAll(doCarro(c));
		}
		for (Trecho t : rodovias.trechosPerto(x0, z0, x0 + 15, z0 + 15)) {
			if (t.via() != Via.RODOVIA) {
				continue;
			}
			double[] dePe = null;
			boolean pedido = false;
			// a caixa: a do filtro de baixo (10 blocos) mais os 6 da reserva e a meia largura do acostamento (4,5)
			double[] caixa = {x0 - 21, z0 - 21, x0 + 37, z0 + 37};
			for (Solta pc : daRodovia(t, rodovias.greide(), rodovias.desgaste(), caixa)) {
				Carro p = pc.primeiro();
				if (p.x() < x0 - 10 || p.x() > x0 + 26 || p.z() < z0 - 10 || p.z() > z0 + 26) {
					continue;
				}
				if (!pedido) {
					dePe = rodovias.faixaConstruida(t, x0, z0, x0 + 15, z0 + 15);
					pedido = true;
				}
				if (dePe != null) {
					double s = Povoados.posicao(t, p.x(), p.z()).estacao();
					if (s < dePe[0] || s > dePe[1]) {
						continue;
					}
				}
				lista.add(pc);
			}
		}
		for (Planta planta : rodovias.plantasPerto(x0, z0, x0 + 15, z0 + 15)) {
			for (Predio p : planta.predios()) {
				if (p.tipo() == Predio.Tipo.POSTO && p.encosta(x0, z0, x0 + 15, z0 + 15, 1)) {
					lista.addAll(doPosto(p, rodovias.volume(p, planta.explosoes())));
				}
			}
		}
		return lista;
	}

	// ================================================================================================= o chunk

	/**
	 * AS PEÇAS DO CHUNK de (x0, z0), na ordem dos candidatos: de cada peça, o primeiro lugar que serve (a sombra toda no chunk, o chão de
	 * um topo só, perto do chão do carro, o bloco do meio, as células livres e nenhum encosto, com a FOLGA, nos veículos da lista nem nas
	 * peças já aceitas). O lugar que cai em dois chunks não serve em nenhum; o que cai noutro chunk é decidido lá, e a peça para aqui (as
	 * reservas depois dele também são de lá). A peça sai com o chão de verdade (o topo achado).
	 */
	public static List<Carro> noChunk(List<Solta> candidatos, List<Carro> veiculos, int x0, int z0, Chao chao) {
		List<Carro> postas = new ArrayList<>();
		List<Retangulo> ocupados = null;
		Set<Long> celulas = new HashSet<>();
		long esteChunk = chunk(x0, z0);
		for (Solta peca : candidatos) {
			for (Carro p : peca.lugares()) {
				long dono = chunk(Retangulo.de(p));
				if (dono == FORA) {
					continue;
				}
				if (dono != esteChunk) {
					break;
				}
				if (ocupados == null) {
					// os veículos de perto, só quando algum lugar cai no chunk
					ocupados = new ArrayList<>();
					for (Carro v : veiculos) {
						if (v.x() < x0 - 12 || v.x() > x0 + 28 || v.z() < z0 - 12 || v.z() > z0 + 28) {
							continue;
						}
						ocupados.add(Retangulo.de(v));
						for (Pegada.Celula cel : Pegada.celulas(v)) {
							celulas.add(chave(cel.x(), cel.y(), cel.z()));
						}
					}
				}
				Carro q = assentar(p, x0, z0, chao);
				if (q == null) {
					continue;
				}
				Retangulo k = Retangulo.de(q);
				if (encosta(k, ocupados)) {
					continue;
				}
				List<Pegada.Celula> minhas = Pegada.celulas(q);
				boolean livre = true;
				for (Pegada.Celula cel : minhas) {
					if (celulas.contains(chave(cel.x(), cel.y(), cel.z())) || !chao.livre(cel.x(), cel.y(), cel.z())) {
						livre = false;
						break;
					}
				}
				if (!livre) {
					continue;
				}
				postas.add(q);
				ocupados.add(k);
				for (Pegada.Celula cel : minhas) {
					celulas.add(chave(cel.x(), cel.y(), cel.z()));
				}
				break;
			}
		}
		return postas;
	}

	private static boolean encosta(Retangulo k, List<Retangulo> outros) {
		for (Retangulo o : outros) {
			if (k.encosta(o, FOLGA)) {
				return true;
			}
		}
		return false;
	}

	/** O lugar que cai em dois chunks (a sombra com a folga). */
	static final long FORA = Long.MIN_VALUE;

	/** O chunk da sombra toda do lugar (com a folga), ou FORA. */
	static long chunk(Retangulo k) {
		double[] l = k.limites(FOLGA);
		int cx0 = (int) Math.floor(l[0]) >> 4;
		int cz0 = (int) Math.floor(l[1]) >> 4;
		if (cx0 != (int) Math.floor(l[2]) >> 4 || cz0 != (int) Math.floor(l[3]) >> 4) {
			return FORA;
		}
		return chunk(cx0 << 4, cz0 << 4);
	}

	/** A chave do chunk de (x0, z0). */
	static long chunk(int x0, int z0) {
		return ((long) (x0 >> 4) << 32) ^ ((z0 >> 4) & 0xFFFFFFFFL);
	}

	/**
	 * A peça no chão de verdade, ou null: toda a sombra (o retângulo com a folga) dentro do chunk, o mesmo topo em todas as colunas que
	 * ela toca (o chão plano: nada no ar, nada enterrado; a parede, o degrau e o barranco recusam), perto do chão pedido, e o bloco do meio
	 * com a célula dele.
	 */
	static Carro assentar(Carro p, int x0, int z0, Chao chao) {
		Retangulo k = Retangulo.de(p);
		double[] caixa = k.limites(FOLGA);
		int bx0 = (int) Math.floor(caixa[0]);
		int bz0 = (int) Math.floor(caixa[1]);
		int bx1 = (int) Math.floor(caixa[2]);
		int bz1 = (int) Math.floor(caixa[3]);
		if (bx0 < x0 || bz0 < z0 || bx1 > x0 + 15 || bz1 > z0 + 15) {
			return null;
		}
		double topo = Double.NaN;
		for (int bx = bx0; bx <= bx1; bx++) {
			for (int bz = bz0; bz <= bz1; bz++) {
				if (!k.tocaColuna(bx, bz, FOLGA)) {
					continue;
				}
				double h = chao.topo(bx, bz, p.chao());
				if (Double.isNaN(h) || !Double.isNaN(topo) && Math.abs(h - topo) > 1e-6) {
					return null;
				}
				topo = h;
			}
		}
		if (Double.isNaN(topo) || topo < p.chao() - DESNIVEL - 1e-9 || topo > p.chao() + SUBIDA + 1e-9) {
			return null;
		}
		Carro q = p.comChao(topo);
		if (!Pegada.temMeio(q)) {
			return null;
		}
		for (Pegada.Celula cel : Pegada.celulas(q)) {
			if (cel.x() < x0 || cel.x() > x0 + 15 || cel.z() < z0 || cel.z() > z0 + 15) {
				return null;
			}
		}
		return q;
	}


	static long chave(int x, int y, int z) {
		return ((long) x & 0x3FFFFFFL) << 38 | ((long) z & 0x3FFFFFFL) << 12 | (y & 0xFFFL);
	}

	/**
	 * O RETÂNGULO do veículo no chão (a sombra dele na pose, nos eixos do rumo): o meio (cx, cz), a frente (fx, fz) e a direita (dx, dz),
	 * de a0 a a1 ao longo da frente e de b0 a b1 para a direita (blocos, a partir do meio).
	 */
	public record Retangulo(double cx, double cz, double fx, double fz, double dx, double dz, double a0, double a1, double b0, double b1) {
		public static Retangulo de(Carro c) {
			double ra = Math.toRadians(c.rumo());
			double fx = -Math.sin(ra);
			double fz = Math.cos(ra);
			double dx = -Math.cos(ra);
			double dz = -Math.sin(ra);
			Postura.Matriz m = Postura.matriz(c);
			double a0 = Double.MAX_VALUE;
			double a1 = -Double.MAX_VALUE;
			double b0 = Double.MAX_VALUE;
			double b1 = -Double.MAX_VALUE;
			for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
				for (int i = 0; i < 8; i++) {
					double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
					double a = w[0] * fx + w[2] * fz;
					double b = w[0] * dx + w[2] * dz;
					a0 = Math.min(a0, a);
					a1 = Math.max(a1, a);
					b0 = Math.min(b0, b);
					b1 = Math.max(b1, b);
				}
			}
			return new Retangulo(c.x(), c.z(), fx, fz, dx, dz, a0, a1, b0, b1);
		}

		/** Os quatro cantos no mundo ({x, z}). */
		double[][] cantos() {
			double[][] k = new double[4][];
			double[] as = {this.a0, this.a1};
			double[] bs = {this.b0, this.b1};
			for (int i = 0; i < 4; i++) {
				double a = as[i & 1];
				double b = bs[i >> 1];
				k[i] = new double[] {this.cx + this.fx * a + this.dx * b, this.cz + this.fz * a + this.dz * b};
			}
			return k;
		}

		/** O retângulo de lados retos (x0, z0, x1, z1) que o contém, alargado de 'folga'. */
		double[] limites(double folga) {
			double[] l = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
			for (double[] p : this.cantos()) {
				l[0] = Math.min(l[0], p[0] - folga);
				l[1] = Math.min(l[1], p[1] - folga);
				l[2] = Math.max(l[2], p[0] + folga);
				l[3] = Math.max(l[3], p[1] + folga);
			}
			return l;
		}

		/** O retângulo (alargado de 'folga') toca a coluna (bx, bz)? (os eixos separadores: x, z e os dois dele) */
		public boolean tocaColuna(int bx, int bz, double folga) {
			double[][] eu = this.cantos();
			double[][] ela = {{bx, bz}, {bx + 1, bz}, {bx, bz + 1}, {bx + 1, bz + 1}};
			double[][] eixos = {{1, 0}, {0, 1}, {this.fx, this.fz}, {this.dx, this.dz}};
			for (double[] e : eixos) {
				double m0 = Double.MAX_VALUE;
				double m1 = -Double.MAX_VALUE;
				double n0 = Double.MAX_VALUE;
				double n1 = -Double.MAX_VALUE;
				for (int i = 0; i < 4; i++) {
					double pm = eu[i][0] * e[0] + eu[i][1] * e[1];
					double pn = ela[i][0] * e[0] + ela[i][1] * e[1];
					m0 = Math.min(m0, pm);
					m1 = Math.max(m1, pm);
					n0 = Math.min(n0, pn);
					n1 = Math.max(n1, pn);
				}
				if (m1 + folga <= n0 || n1 + folga <= m0) {
					return false;
				}
			}
			return true;
		}

		/** Os dois retângulos chegam a menos de 'folga' um do outro? (os eixos separadores dos dois) */
		public boolean encosta(Retangulo o, double folga) {
			double[][] eu = this.cantos();
			double[][] ele = o.cantos();
			double[][] eixos = {{this.fx, this.fz}, {this.dx, this.dz}, {o.fx, o.fz}, {o.dx, o.dz}};
			for (double[] e : eixos) {
				double m0 = Double.MAX_VALUE;
				double m1 = -Double.MAX_VALUE;
				double n0 = Double.MAX_VALUE;
				double n1 = -Double.MAX_VALUE;
				for (int i = 0; i < 4; i++) {
					double pm = eu[i][0] * e[0] + eu[i][1] * e[1];
					double pn = ele[i][0] * e[0] + ele[i][1] * e[1];
					m0 = Math.min(m0, pm);
					m1 = Math.max(m1, pm);
					n0 = Math.min(n0, pn);
					n1 = Math.max(n1, pn);
				}
				if (m1 + folga <= n0 || n1 + folga <= m0) {
					return false;
				}
			}
			return true;
		}
	}
}
