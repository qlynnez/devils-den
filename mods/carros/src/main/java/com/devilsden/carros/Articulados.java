package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.estrada.Estrada;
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
 * <p>
 * AS VARIAÇÕES (a frente F6 da rota nova, 28/11/2026; o C5 da decoração 3, a lista aprovada: "o canivete (as caixas a 20 a 60 graus, a avenida
 * fechada); a sanfona rasgada; a caixa de trás desengatada; tombado (só a de trás)"): sob a RegraDaF6, ENTRE OS ARTICULADOS QUE JÁ CABEM (o de
 * antes, reto ou dobrado: os 8,7% ficam), um sorteio à parte (SAL_DA_VARIACAO, pela chave do ônibus) escolhe a variação; a que não cabe volta
 * à pose de antes, e o ônibus que vira articulado é o mesmo com e sem ela. As quatro (proposta do agente nos pesos e nas medidas):
 * <ul>
 * <li>o CANIVETE: o ângulo entre as caixas de 20 a 60 graus, as duas pontas para o meio da rua e o pivô do lado do ônibus (a avenida
 * fechada), a caixa da frente com uma parte do ângulo; o V escorrega de lado até caber na pista (desvioParaCaber); tenta o sorteado e desce
 * de 5 em 5 até 20: a pista decide (as quinas das caixas na pista e, na avenida, fora do canteiro; o V cabe até ~37 graus na rua e ~22 na
 * pista da avenida). A sanfona rasgada em RASGADA_NO_CANIVETE deles (o limite dela é o GIRO_MAXIMO);</li>
 * <li>a SANFONA RASGADA: na pose de antes, a inteira some (o bit 0 das peças que faltam, o "falta_0" da casa) e entram os restos (o acessório
 * "sanfona_rasgada"), com os pedaços que faltam sorteados (os bits 1 a 4 e o toco, o bit 5) e a regra da pose (pedacosNaPose: a aba só onde
 * cabe; as duas tiras no canivete aberto);</li>
 * <li>a DESENGATADA: a junta quebrou; a de trás recua no rumo dela e gira em volta da ponta da frente, a ponta da frente no chão (a arfagem
 * que leva a soleira até o chão, as rodas de trás no lugar); a sanfona rasgada;</li>
 * <li>a TOMBADA: a junta quebrou e a de trás deitou de lado (a rolagem de 90 graus, o lado sorteado e, se não couber, o outro), recuada até
 * sair da da frente e deslocada para o lado da queda (e de volta, até caber na pista); a sanfona rasgada.</li>
 * </ul>
 * Todas passam pelas mesmas contas do articulado de antes (a pista de pé, o mobiliário, os veículos dos chunks das caixas, a queda e a coleta),
 * menos uma: o carro SOLTO DA FROTA que ficaria dentro delas sai com elas (Corrente.tirados; a "colisão da Frota" do plano da rota nova: "o
 * canivete que fecha a avenida não pode pôr outro carro dentro dele"); o veículo que outra conta pôs ou trocou as recusa. A CORRENTE: as caixas, cada uma com o pivô da frente no pivô de trás da de antes (montarCorrente, a
 * conta de 2 para N caixas: o de 3 partes da vitrine, com a CAIXA DO MEIO, e o da megalópole, na 8.18b).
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

	/** O pivô de trás da caixa do meio (blocos, atrás do meio dela: os 69 px do lab/veiculos/onibus_articulado_meio.py; a F6). */
	static final double PIVO_DE_TRAS_DO_MEIO = 69 / 16.0;

	// ============================================================================================== as variações (a frente F6 da rota nova)
	/** O sorteio da variação (a F6 da rota nova, 28/11/2026), pela chave do ônibus: a faixa da F6, 0xA1FA_76NN (o SaisTest). */
	public static final long SAL_DA_VARIACAO = 0xA1FA_7600L;
	/** As chances de cada variação entre os articulados que cabem (proposta do agente): o resto fica reto ou dobrado. */
	static final double CANIVETE = 0.14;
	static final double RASGADA = 0.16;
	static final double DESENGATADA = 0.10;
	static final double TOMBADA = 0.08;
	/** O canivete com a sanfona rasgada (proposta do agente: passou do limite dela, o GIRO_MAXIMO). */
	static final double RASGADA_NO_CANIVETE = 0.65;
	/**
	 * A parte do ângulo do canivete que fica com a caixa da frente quando a sorteada não cabe: a do V mais estreito (as pontas das duas caixas
	 * no mesmo recuo de lado: 9,6 blocos do pivô ao nariz e 8,4 à cauda; ~4,2 blocos de largura a 20 graus, a pista de uma mão da avenida).
	 */
	static final double FRACAO_JUSTA = 0.45;
	/** O ângulo entre as caixas do canivete (graus: a lista, "as caixas a 20 a 60 graus") e o passo das tentativas. */
	static final double CANIVETE_MINIMO = 20;
	static final double CANIVETE_MAXIMO = 60;
	static final double PASSO_DO_CANIVETE = 5;
	/** A desengatada: o recuo da de trás (blocos) e o giro em volta da ponta da frente (graus). */
	static final double RECUO_MINIMO = 0.6;
	static final double RECUO_MAXIMO = 2.5;
	static final double GIRO_DA_DESENGATADA = 12;
	/** A tombada: o recuo (blocos), o giro (graus) e o deslocamento para o lado da queda (blocos: a caixa cai em volta da quina de baixo). */
	static final double RECUO_DA_TOMBADA = 0.8;
	static final double GIRO_DA_TOMBADA = 15;
	static final double QUEDA_DA_TOMBADA = 1.2;
	/** O quanto o recuo cresce até a de trás sair da da frente (blocos), e até onde. */
	static final double PASSO_DO_RECUO = 0.25;
	static final double RECUO_LIMITE = 3.5;
	/** A soleira da ponta da frente da caixa de trás e da do meio (blocos: 3 px acima do chão de rodas) e a ponta (blocos: o anel, 65 px). */
	static final double SOLEIRA = 3 / 16.0;
	static final double PONTA_DA_FRENTE = 65 / 16.0;
	/** O nariz da desengatada no chão: até isto (blocos, 2 px) acima ou abaixo do chão debaixo dele. */
	static final double NARIZ_NO_CHAO = 2 / 16.0;
	/**
	 * As peças da sanfona que faltam (Mecanismo.Base9.faltando): o bit 0 esconde a inteira; os bits 1 a 4 tiram os pedaços da rasgada (a tira
	 * da esquerda, a ABA da direita, a tira da direita, o pedaço de trás do teto); o bit 5, o TOCO da dobra no alto da direita (a revisão da F6,
	 * 28/11/2026: nenhum detalhe em toda rasgada, a regra 6 do dono).
	 */
	static final int SEM_A_SANFONA = 1;
	static final int PEDACOS_DA_RASGADA = 4;
	static final int TIRA_DA_ESQUERDA = 1 << 1;
	static final int ABA = 1 << 2;
	static final int TIRA_DA_DIREITA = 1 << 3;
	static final int TOCO = 1 << 5;
	/** A chance de cada pedaço da rasgada faltar (proposta do agente). */
	static final double PEDACO_FALTA = 0.4;
	/** O sorteio do toco (à parte: o bit 5 entrou depois, e o sorteio das variações segue o mesmo). */
	public static final long SAL_DO_TOCO = 0xA1FA_7601L;
	/**
	 * A aba fica na direita, o lado de fora das dobras do mundo (o giro do mundo é positivo: a ponta de trás vai para a esquerda), aberta para
	 * DENTRO (a reverificação da F6, 28/11/2026: aberta para fora, ela passava do meio-fio, sobre a calçada e o banco do ponto): com o giro
	 * abaixo de -ABA_ATE graus ela entraria na caixa de trás (a conta S·R·S do modelo), e na tombada ela entraria no asfalto ou ficaria em pé.
	 * Ali ela falta (o bit 2).
	 */
	static final double ABA_ATE = 1;
	/**
	 * O canivete acima disto (graus): do lado de fora, as faixas da rasgada deixam de encostar nas caixas (a 28,4 graus) e a de baixo fica presa
	 * só pela tira daquele lado; as duas tiras ficam (os bits 1 e 3 limpos: nada solto no ar). Com o CANIVETE_ATE, uma guarda para quando o
	 * dono decidir o ângulo.
	 */
	static final double TIRAS_PRESAS = 27;
	/**
	 * O ângulo do canivete ATÉ O DONO DECIDIR (graus; a reverificação da F6, 28/11/2026): a lista pede de 20 a 60 (CANIVETE_MAXIMO), a pista
	 * deixa ~33, e a junta fecha bem só até ~27 (a parede de fora da sanfona inteira sai do anel a 27,2 graus; as faixas da rasgada, a 28,4).
	 * O sorteio vai de CANIVETE_MINIMO a isto.
	 */
	static final double CANIVETE_ATE = 27;
	/** As quinas de dentro das duas caixas se cruzam acima disto (graus: o pivô a 4 px da ponta, 40 px de largura). */
	static final double QUINAS_SE_CRUZAM = 22.6;
	/**
	 * Acima de QUINAS_SE_CRUZAM, a caixa da FRENTE sobe isto (blocos, 1/8 de px): os tetos, as testeiras, as vigas e as soleiras das duas
	 * caixas, na mesma altura na rua plana, se cruzam na cunha das quinas e brigariam no mesmo plano (o z-fighting); com 1/8 de px, nenhuma
	 * face de cima ou de baixo das duas, a casa inclusa, fica no plano da outra de 20 a 37 graus. Só onde as células da caixa ficam as mesmas
	 * (a reverificação da F6: a descida de 1/4 de px da de trás punha o bloco do meio na laje do asfalto).
	 */
	static final double SEPARACAO_DOS_TETOS = 1 / 128.0;
	/** A arfagem de uma caixa em relação à outra acima da qual o canivete leva a rasgada (graus: a sanfona inteira gira só no giro). */
	static final double ARFAGEM_DA_INTEIRA = 1;

	/**
	 * As tentativas das variações que não couberam, por motivo (a F6: a medida do ArticuladosTest, o porquê da raridade de cada uma; só conta,
	 * nada decide).
	 */
	static final Map<String, java.util.concurrent.atomic.AtomicLong> MOTIVOS = new ConcurrentHashMap<>();

	private static void motivo(String m) {
		MOTIVOS.computeIfAbsent(m, k -> new java.util.concurrent.atomic.AtomicLong()).incrementAndGet();
	}

	/** Os motivos contados até aqui (o /dd articulados motivos do devilsden_dev: a mesma medida no mundo do jogo). */
	public static java.util.SortedMap<String, Long> motivos() {
		java.util.SortedMap<String, Long> m = new java.util.TreeMap<>();
		MOTIVOS.forEach((k, v) -> m.put(k, v.get()));
		return m;
	}

	/** A variação do articulado (a F6): NENHUMA é o de antes (reto ou dobrado). */
	public enum Variacao {
		NENHUMA, CANIVETE, RASGADA, DESENGATADA, TOMBADA
	}

	/**
	 * A CORRENTE (o Par de antes, a F6: a conta de 2 para N caixas): as caixas da frente para trás, a pose de cada uma (a base 9 da sanfona; a da
	 * frente sem: REPOUSO), o giro de cada pivô (graus: o rumo da de trás menos o da de antes), a cena ("reto", "dobrado" ou o nome da
	 * variação), a chave do ônibus que saiu, a variação e os CARROS TIRADOS (a F6: os carros soltos da Frota que ficariam dentro do canivete, da
	 * desengatada ou da tombada e saem com ela: "o canivete que fecha a avenida não pode pôr outro carro dentro dele"; vazio no de antes).
	 */
	public record Corrente(List<Carro> caixas, List<Mecanismo> poses, List<Float> giros, String cena, long chave, Variacao variacao,
			List<Carro> tirados) {
		/** A caixa da frente. */
		public Carro frente() {
			return this.caixas.get(0);
		}

		/** A caixa de trás (a última). */
		public Carro tras() {
			return this.caixas.get(this.caixas.size() - 1);
		}

		/** O giro do primeiro pivô. */
		public float giro() {
			return this.giros.get(0);
		}

		/** A pose da caixa de trás (a sanfona dela). */
		public Mecanismo pose() {
			return this.poses.get(this.poses.size() - 1);
		}
	}

	/**
	 * A CHAVE do ônibus: a semente e o lugar (⛑ 12/11/2026, o teste: os dois ônibus dos pontos dos dois lados na mesma estação têm a mesma
	 * semente, a do sorteio do ponto, Frota.noPonto; pela semente só, o articulado de um ia para o lugar do outro, na outra mão).
	 */
	static long chave(Carro c) {
		return Povoados.mistura(c.semente() ^ Povoados.mistura(Double.doubleToLongBits(c.x()) * 31 + Double.doubleToLongBits(c.z())));
	}

	private static final Map<Long, Optional<Corrente>> DOS_ONIBUS = new ConcurrentHashMap<>();
	/** As de antes da F6 (a RegraDaF6.naRegraDeAntes dos testes e da busca): guardadas à parte, nunca misturadas. */
	private static final Map<Long, Optional<Corrente>> DOS_ONIBUS_DE_ANTES = new ConcurrentHashMap<>();
	/** A conta de um articulado pede a lista dos chunks dele (o Estacionar), e ela não pede de volta os articulados. */
	private static final ThreadLocal<Boolean> CALCULANDO = ThreadLocal.withInitial(() -> false);

	private Articulados() {
	}

	/** Esquece os articulados guardados (o mundo novo: o Veiculos4C2.esquecer; os testes). */
	static void esquecer() {
		DOS_ONIBUS.clear();
		DOS_ONIBUS_DE_ANTES.clear();
	}

	private static Map<Long, Optional<Corrente>> guardados() {
		return RegraDaF6.ativa() ? DOS_ONIBUS : DOS_ONIBUS_DE_ANTES;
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
		List<Corrente> pares = perto(rodovias, x0, z0, x0 + 15, z0 + 15);
		if (pares.isEmpty()) {
			return;
		}
		Set<Long> saem = new HashSet<>();
		for (Corrente p : pares) {
			saem.add(p.chave());
		}
		carros.removeIf(c -> c.tipo() == TipoDeCarro.ONIBUS && saem.contains(chave(c)));
		// os carros soltos da Frota que ficariam dentro de uma variação saem com ela (a F6; a margem do perto cobre os chunks deles)
		Set<Carro> tirados = new HashSet<>();
		for (Corrente p : pares) {
			tirados.addAll(p.tirados());
		}
		if (!tirados.isEmpty()) {
			carros.removeIf(tirados::contains);
		}
		int a = TipoDeCarro.ALCANCE_DA_RUA;
		for (Corrente p : pares) {
			for (Carro c : p.caixas()) {
				if (c.x() >= x0 - a && c.x() <= x0 + 15 + a + 1 && c.z() >= z0 - a && c.z() <= z0 + 15 + a + 1 && !carros.contains(c)) {
					carros.add(c);
				}
			}
			// a pose de cada caixa depois da 1ª (a sanfona dela; a F6: a corrente)
			for (int k = 1; k < p.caixas().size(); k++) {
				poses.put(p.caixas().get(k), p.poses().get(k));
			}
		}
	}

	/**
	 * A margem do perto (blocos, do meio do ônibus, em cada eixo): o chunk tem de conferir todo ônibus cuja variação mexe na lista dele: as
	 * caixas (cada uma entra na lista do chunk a até o alcance da rua do meio dela) e os carros que ela tira (cada um está na lista de todo chunk
	 * a até o alcance da rua do meio dele, Frota.perto, e só sai se o chunk enxerga o ônibus). A conta (a F6; refeita na revisão de 28/11/2026,
	 * com os escorregões): a rua da metrópole segue os eixos; ao longo dela, a quina mais longe é a da de trás solta (o pivô de antes a 0,625 do
	 * meio do ônibus, o recuo até RECUO_LIMITE, a caixa girada até 35 graus, de rodas, de nariz no chão ou de lado com a queda): 12,9 blocos; de
	 * lado, a pista (5,2: o escorregão de lado, até 1 bloco na desengatada e até a queda, ~1,4, na tombada, só a põe de volta nela); o carro
	 * tirado divide uma coluna com a caixa (até √2) e tem o meio a até a meia diagonal do maior tipo da rua (o ônibus, 5,6): 20,0 por eixo, e o
	 * alcance (7) dá 27,0. O AlcanceDoEnumTest refaz a conta com as constantes e trava a margem acima dela. Ela cobre só o de 2 partes; o de 3
	 * partes com carro tirado (a 8.18b: a caixa de trás 8,6 blocos mais longe pela corrente) pede ~33 ou mais, e a conta é dela. Era o alcance mais 12 (as duas caixas de antes). Ela só
	 * decide quais ônibus o chunk confere: os pares saem os mesmos.
	 */
	static final int MARGEM_DO_PERTO = TipoDeCarro.ALCANCE_DA_RUA + 22;

	/** Os articulados dos ônibus cujo meio fica perto do retângulo (a margem cobre as caixas de todas as variações: MARGEM_DO_PERTO). */
	static List<Corrente> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Corrente> l = new ArrayList<>();
		int m = MARGEM_DO_PERTO;
		for (Trecho t : rodovias.trechosPerto(x0 - m, z0 - m, x1 + m, z1 + m)) {
			if (!t.rua()) {
				continue;
			}
			for (Carro c : Frota.daEstrada(rodovias, t)) {
				if (c.tipo() != TipoDeCarro.ONIBUS || c.x() < x0 - m || c.x() > x1 + m + 1 || c.z() < z0 - m || c.z() > z1 + m + 1) {
					continue;
				}
				Corrente p = doOnibus(rodovias, t, c);
				if (p != null) {
					l.add(p);
				}
			}
		}
		return l;
	}

	/** O articulado no lugar do ônibus 'onibus' da Frota do trecho 't', ou null (o sorteio, ou não cabe), guardado pela chave do ônibus. */
	static Corrente doOnibus(Rodovias rodovias, Trecho t, Carro onibus) {
		if (!RegraDa4C2.ativa() || onibus.tipo() != TipoDeCarro.ONIBUS) {
			return null;
		}
		long k = chave(onibus);
		Map<Long, Optional<Corrente>> guardados = guardados();
		Optional<Corrente> o = guardados.get(k);
		if (o == null) {
			o = Optional.ofNullable(calcular(rodovias, t, onibus));
			if (guardados.size() > 4096) {
				guardados.clear();
			}
			guardados.putIfAbsent(k, o);
		}
		return o.orElse(null);
	}

	/** O ônibus virou articulado (o guardado: a prova do limite, o ônibus cujas caixas estão na lista de outro chunk)? */
	static boolean virou(Carro onibus) {
		Optional<Corrente> o = guardados().get(chave(onibus));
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

	/**
	 * O articulado do ônibus: o de antes (reto ou dobrado) e, sob a RegraDaF6, a variação sorteada entre os que cabem (a que não cabe volta ao
	 * de antes: o ônibus que vira articulado é o mesmo com e sem a F6).
	 */
	private static Corrente calcular(Rodovias rodovias, Trecho t, Carro onibus) {
		Corrente antes = calcularDeAntes(rodovias, t, onibus);
		if (antes == null || !RegraDaF6.ativa()) {
			return antes;
		}
		Corrente v = variacao(rodovias, t, onibus, antes);
		return v != null ? v : antes;
	}

	/** O articulado de antes da F6 (a 4C2: reto ou dobrado), ou null. */
	private static Corrente calcularDeAntes(Rodovias rodovias, Trecho t, Carro onibus) {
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
			Corrente p = montar(rodovias, t, onibus, (float) g, trasAberta);
			if (p != null) {
				return p;
			}
		}
		return null;
	}

	/** As duas caixas no lugar do ônibus, com o giro 'giro' no pivô, ou null se não cabem (as regras na doc da classe). */
	static Corrente montar(Rodovias rodovias, Trecho t, Carro bus, float giro, boolean trasAberta) {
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
		return new Corrente(List.of(f, tr), List.of(Mecanismo.REPOUSO, pose), List.of(giroTotal), Math.abs(giro) >= 4 ? "dobrado" : "reto", chave(bus),
				Variacao.NENHUMA, List.of());
	}

	// ============================================================================================== as variações (a F6)
	/** A variação sorteada do articulado 'antes' do ônibus 'bus' (o sorteio à parte, pela chave), ou null: nenhuma, ou não cabe. */
	private static Corrente variacao(Rodovias rodovias, Trecho t, Carro bus, Corrente antes) {
		SplittableRandom q = new SplittableRandom(Povoados.mistura(antes.chave() ^ SAL_DA_VARIACAO));
		Variacao v = qual(q.nextDouble());
		int faltas = pedacosQueFaltam(q) | tocoQueFalta(antes.chave());
		return switch (v) {
			case RASGADA -> rasgada(antes, faltas);
			case CANIVETE -> canivete(new Lugar(rodovias, t, bus), antes, q, faltas);
			case DESENGATADA -> desengatada(new Lugar(rodovias, t, bus), antes, q, faltas);
			case TOMBADA -> tombada(new Lugar(rodovias, t, bus), antes, q, faltas);
			default -> null;
		};
	}

	/** A variação do número 'u' (de 0 a 1) pelas chances. */
	static Variacao qual(double u) {
		if (u < CANIVETE) {
			return Variacao.CANIVETE;
		}
		if (u < CANIVETE + RASGADA) {
			return Variacao.RASGADA;
		}
		if (u < CANIVETE + RASGADA + DESENGATADA) {
			return Variacao.DESENGATADA;
		}
		return u < CANIVETE + RASGADA + DESENGATADA + TOMBADA ? Variacao.TOMBADA : Variacao.NENHUMA;
	}

	/** As peças da sanfona que faltam na rasgada: a inteira (o bit 0) e cada pedaço (os bits 1 a 4) com a chance PEDACO_FALTA. */
	static int pedacosQueFaltam(SplittableRandom q) {
		int faltas = SEM_A_SANFONA;
		for (int k = 1; k <= PEDACOS_DA_RASGADA; k++) {
			if (q.nextDouble() < PEDACO_FALTA) {
				faltas |= 1 << k;
			}
		}
		return faltas;
	}

	/** O toco da dobra (o bit 5) falta com a chance PEDACO_FALTA, pelo sorteio dele (SAL_DO_TOCO, pela chave do ônibus). */
	static int tocoQueFalta(long chave) {
		return new SplittableRandom(Povoados.mistura(chave ^ SAL_DO_TOCO)).nextDouble() < PEDACO_FALTA ? TOCO : 0;
	}

	/**
	 * As peças da rasgada que cabem na pose (a revisão da F6, 28/11/2026): a aba falta com o giro abaixo de -ABA_ATE e na de lado; acima de
	 * TIRAS_PRESAS graus, as duas tiras ficam. A sanfona inteira (sem o bit 0) fica como está.
	 */
	static int pedacosNaPose(int faltas, float giro, boolean deLado) {
		if ((faltas & SEM_A_SANFONA) == 0) {
			return faltas;
		}
		if (deLado || giro < -ABA_ATE) {
			faltas |= ABA;
		}
		if (Math.abs(giro) > TIRAS_PRESAS) {
			faltas &= ~(TIRA_DA_ESQUERDA | TIRA_DA_DIREITA);
		}
		return faltas;
	}

	/** A caixa com o acessório da sanfona rasgada (os restos; a inteira some pela pose: poseDaSanfona). */
	static Carro comARasgada(Carro c) {
		return c.comPintura(c.cor(), c.cor2(), c.extras() | c.tipo().bit("sanfona_rasgada"));
	}

	/** A pose da sanfona da caixa: o giro da casa e as peças que faltam (0: a inteira). */
	static Mecanismo poseDaSanfona(float giroCasa, int faltas) {
		return Mecanismo.daBase9(new Mecanismo.Base9(giroCasa, 0, 0, 0, 0, 0, 0, faltas));
	}

	private static float rumo(double r) {
		return (float) ((r % 360 + 360) % 360);
	}

	private static float diferenca(float a, float b) {
		return (float) (((a - b) % 360 + 540) % 360 - 180);
	}

	/** A SANFONA RASGADA: a pose de antes, a de trás com o acessório e a inteira escondida. */
	private static Corrente rasgada(Corrente antes, int faltas) {
		return new Corrente(List.of(antes.frente(), comARasgada(antes.tras())),
				List.of(Mecanismo.REPOUSO, poseDaSanfona(-antes.giro() / 2, pedacosNaPose(faltas, antes.giro(), false))),
				antes.giros(), "rasgada", antes.chave(), Variacao.RASGADA, List.of());
	}

	/** Os ângulos que o canivete tenta: o sorteado e, de PASSO_DO_CANIVETE em PASSO_DO_CANIVETE, até o mínimo. */
	static List<Double> angulosDoCanivete(double sorteado) {
		List<Double> l = new ArrayList<>();
		for (double a = sorteado; a > CANIVETE_MINIMO + 1e-9; a -= PASSO_DO_CANIVETE) {
			l.add(a);
		}
		l.add(CANIVETE_MINIMO);
		return l;
	}

	/**
	 * O CANIVETE: o ângulo entre as caixas de 20 a 60 graus (tentado do sorteado para baixo), as duas pontas para o meio da rua; a caixa da
	 * frente gira 'fracao' do ângulo (o nariz para o meio), a de trás o resto (a ponta de trás para o meio), em volta do pivô de antes, desviado
	 * para o lado do ônibus (DESVIOS_DO_CANIVETE). A junta inteira (o pivô das duas junto, como o de antes).
	 */
	static Corrente canivete(Lugar l, Corrente antes, SplittableRandom q, int faltas) {
		// o ângulo até o dono decidir (CANIVETE_ATE: a junta fecha bem só até ~27 graus); o mesmo número do sorteio, na faixa nova
		double sorteado = CANIVETE_MINIMO + (CANIVETE_ATE - CANIVETE_MINIMO) * q.nextDouble();
		double fracao = 0.3 + 0.4 * q.nextDouble();
		boolean rasga = q.nextDouble() < RASGADA_NO_CANIVETE;
		Carro f0 = antes.frente();
		Carro t0 = antes.tras();
		Povoados.Posicao pb = Povoados.posicao(l.t, l.bus.x(), l.bus.z());
		if (pb == null) {
			return null;
		}
		// o meio da rua, do lado do ônibus para o eixo do trecho: -lado vezes a normal (-dirZ, dirX) da Povoados.posicao
		double[] dir = Povoados.direcaoNaEstacao(l.t, pb.estacao());
		double s = pb.lado() >= 0 ? 1 : -1;
		double nx = s * dir[1];
		double nz = -s * dir[0];
		double rf = Math.toRadians(f0.rumo());
		// o rumo cresce girando a frente (-sen, cos) no sentido anti-horário do plano (x, z): o sinal que leva o nariz para o meio
		int sgn = -Math.sin(rf) * nz - Math.cos(rf) * nx >= 0 ? 1 : -1;
		double[] pivo = ponto(f0, PIVO_NA_FRENTE);
		for (double th : angulosDoCanivete(sorteado)) {
			// a parte da caixa da frente: a sorteada e, se não couber, a justa (FRACAO_JUSTA: o V mais estreito, o da pista de 4 blocos da avenida)
			for (double fr : Math.abs(fracao - FRACAO_JUSTA) < 0.02 ? new double[] {fracao} : new double[] {fracao, FRACAO_JUSTA}) {
				float rumoF = rumo(f0.rumo() + sgn * fr * th);
				float giro = (float) (-sgn * th);
				float rumoT = rumo(rumoF + giro);
				double hfx = -Math.sin(Math.toRadians(rumoF));
				double hfz = Math.cos(Math.toRadians(rumoF));
				double htx = -Math.sin(Math.toRadians(rumoT));
				double htz = Math.cos(Math.toRadians(rumoT));
				{
					double px = pivo[0];
					double pz = pivo[2];
					Carro f = f0.comGiro(rumoF, l.bus.inclinacao(), 0).comLugar(px + hfx * PIVO_NA_FRENTE, pz + hfz * PIVO_NA_FRENTE, l.bus.chao());
					Carro tr = t0.comGiro(rumoT, l.bus.inclinacao(), 0).comLugar(px - htx * PIVO_NA_TRAS, pz - htz * PIVO_NA_TRAS, l.bus.chao());
					// o V escorrega de lado até caber na pista (o menor desvio): o ônibus que deu o canivete saiu da faixa dele
					double d = desvioParaCaber(l.t, l.bus, List.of(f, tr));
					if (Double.isNaN(d)) {
						motivo("canivete/largura");
						continue;
					}
					f = f.comLugar(f.x() + d * nx * -s, f.z() + d * nz * -s, f.chao());
					tr = tr.comLugar(tr.x() + d * nx * -s, tr.z() + d * nz * -s, tr.chao());
					if (!naPistaToda(l.t, f, l.bus) || !naPistaToda(l.t, tr, l.bus)) {
						motivo("canivete/pista");
						continue;
					}
					f = l.deRodas(f);
					if (f == null) {
						motivo("canivete/rodas");
						continue;
					}
					// a de trás pendurada no anel giratório da da frente (o pivô dela no da frente) e com as rodas de trás no chão: no canivete as duas
					// caixas pisam em estações diferentes da rua em degraus, e o assento de cada uma separava o pivô
					tr = penduradaNoPivo(tr, ponto(f, PIVO_NA_FRENTE), l);
					if (tr == null) {
						motivo("canivete/pendurada");
						continue;
					}
					// assentadas, as quinas de cima andam com a rolagem e a arfagem (um a dois px): escorrega de novo (de lado, pela normal da rua: a
					// estação de cada roda não muda) e confere
					double d2 = desvioParaCaber(l.t, l.bus, List.of(f, tr));
					if (Double.isNaN(d2)) {
						motivo("canivete/largura");
						continue;
					}
					f = f.comLugar(f.x() + d2 * nx * -s, f.z() + d2 * nz * -s, f.chao());
					tr = tr.comLugar(tr.x() + d2 * nx * -s, tr.z() + d2 * nz * -s, tr.chao());
					if (!naPistaToda(l.t, f, l.bus) || !naPistaToda(l.t, tr, l.bus)) {
						motivo("canivete/pista_assentado");
						continue;
					}
					// as DUAS rodas de trás no asfalto (a revisão da F6, 28/11/2026): o penduradaNoPivo assenta o meio do eixo, e a caixa girada em
					// relação à rua pisa com cada roda numa estação; o degrau de meio bloco entre elas deixava uma 8 px no ar ou 8 px no degrau (a folga
					// das duas, em valor absoluto: o folgaDasRodas só pega a do ar)
					if (!rodasDeTrasNoChao(tr, l)) {
						motivo("canivete/rodas_de_tras");
						continue;
					}
					// e a LATARIA dela fora do degrau (a reverificação da F6: com o degrau de cima logo atrás do eixo, o balanço de trás entrava nele até
					// 7,7 px; a conta do apoiarNasRodas, até os 3 px que não se veem)
					if (Frota.latariaNoDegrau(tr, l.t, l.rodovias.greide())) {
						motivo("canivete/lataria");
						continue;
					}
					// os tetos fora do mesmo plano onde as quinas se cruzam: a da frente sobe 1/8 de px, se as células dela ficam as mesmas
					if (Math.abs(giro) > QUINAS_SE_CRUZAM) {
						Carro alta = f.comChao(f.chao() + SEPARACAO_DOS_TETOS);
						if (mesmasCelulas(f, alta)) {
							f = alta;
						}
					}
					// a sanfona inteira só gira no giro: com a de trás pendurada no degrau (a arfagem dela diferente da da frente), a parede de fora
					// abria no alto da ponta da frente; ali vai a rasgada (a reverificação da F6)
					boolean rasgaAqui = rasga || Math.abs(tr.inclinacao() - f.inclinacao()) > ARFAGEM_DA_INTEIRA;
					if (rasgaAqui) {
						tr = comARasgada(tr);
					}
					double[] jf = ponto(f, PIVO_NA_FRENTE);
					double[] jt = ponto(tr, -PIVO_NA_TRAS);
					if (Math.sqrt(Math.pow(jf[0] - jt[0], 2) + Math.pow(jf[1] - jt[1], 2) + Math.pow(jf[2] - jt[2], 2)) > JUNTA_MAXIMA) {
						motivo("canivete/junta");
						continue;
					}
					List<Carro> tirados = l.cabem(List.of(f, tr));
					if (tirados == null) {
						motivo("canivete/" + l.porque);
						continue;
					}
					return new Corrente(List.of(f, tr), List.of(Mecanismo.REPOUSO, poseDaSanfona(-giro / 2, rasgaAqui ? pedacosNaPose(faltas, giro, false) : 0)),
							List.of(giro), "canivete", antes.chave(), Variacao.CANIVETE, tirados);
				}
			}
		}
		return null;
	}

	/**
	 * A DESENGATADA: a de trás recua no rumo dela (de RECUO_MINIMO a RECUO_MAXIMO, e mais, até sair da da frente) e gira em volta da ponta da
	 * frente (até GIRO_DA_DESENGATADA), com o nariz no chão; a sanfona rasgada. A da frente fica a de antes.
	 */
	private static Corrente desengatada(Lugar l, Corrente antes, SplittableRandom q, int faltas) {
		double recuo = RECUO_MINIMO + (RECUO_MAXIMO - RECUO_MINIMO) * q.nextDouble();
		float giro = (float) ((q.nextDouble() * 2 - 1) * GIRO_DA_DESENGATADA);
		Carro f = antes.frente();
		Carro t0 = antes.tras();
		double[] pivo = ponto(t0, -PIVO_NA_TRAS);
		double hx = -Math.sin(Math.toRadians(t0.rumo()));
		double hz = Math.cos(Math.toRadians(t0.rumo()));
		float rumoT = rumo(t0.rumo() + giro);
		double htx = -Math.sin(Math.toRadians(rumoT));
		double htz = Math.cos(Math.toRadians(rumoT));
		for (double r = recuo; r <= RECUO_LIMITE + 1e-9; r += PASSO_DO_RECUO) {
			double px = pivo[0] - hx * r;
			double pz = pivo[2] - hz * r;
			Carro tr = comARasgada(t0.comGiro(rumoT, l.bus.inclinacao(), 0).comLugar(px - htx * PIVO_NA_TRAS, pz - htz * PIVO_NA_TRAS, l.bus.chao()));
			// a de trás solta escorrega de lado até caber na pista (até 1 bloco: ela saiu da faixa do ônibus com o tranco)
			double d = desvioParaCaber(l.t, l.bus, List.of(tr));
			if (Double.isNaN(d) || Math.abs(d) > 1) {
				motivo("desengatada/largura");
				return null;
			}
			double[] nt = normal(l.t, l.bus);
			tr = tr.comLugar(tr.x() + d * nt[0], tr.z() + d * nt[1], tr.chao());
			if (!naPistaToda(l.t, tr, l.bus)) {
				motivo("desengatada/pista");
				return null;
			}
			tr = l.deRodas(tr);
			if (tr == null) {
				motivo("desengatada/rodas");
				return null;
			}
			tr = narizNoChao(tr);
			if (!atras(f, tr)) {
				continue;
			}
			double[] nariz = noMundo(tr, 0, SOLEIRA, -PONTA_DA_FRENTE);
			double chao = Frota.apoioDaRoda(l.t, l.rodovias.greide(), l.rodovias.desgaste(), nariz[0], nariz[2]);
			if (Double.isNaN(chao) || Math.abs(nariz[1] - chao) > NARIZ_NO_CHAO) {
				motivo("desengatada/nariz");
				return null;
			}
			List<Carro> tirados = l.cabem(List.of(tr));
			if (tirados == null) {
				motivo("desengatada/" + l.porque);
				return null;
			}
			return new Corrente(List.of(f, tr), List.of(Mecanismo.REPOUSO, poseDaSanfona(0, faltas)), List.of(diferenca(tr.rumo(), f.rumo())),
					"desengatada", antes.chave(), Variacao.DESENGATADA, tirados);
		}
		motivo("desengatada/longe");
		return null;
	}

	/**
	 * A TOMBADA: a de trás deitada de lado (a rolagem de 90 graus; o lado sorteado e, se não couber, o outro), recuada (de RECUO_DA_TOMBADA, e
	 * mais, até sair da da frente), girada até GIRO_DA_TOMBADA e deslocada para o lado da queda (QUEDA_DA_TOMBADA); a sanfona rasgada.
	 */
	private static Corrente tombada(Lugar l, Corrente antes, SplittableRandom q, int faltas) {
		int s0 = q.nextBoolean() ? 1 : -1;
		double recuo = RECUO_DA_TOMBADA + 0.8 * q.nextDouble();
		float giro = (float) ((q.nextDouble() * 2 - 1) * GIRO_DA_TOMBADA);
		double queda = QUEDA_DA_TOMBADA * (0.85 + 0.3 * q.nextDouble());
		Carro f = antes.frente();
		Carro t0 = antes.tras();
		double[] pivo = ponto(t0, -PIVO_NA_TRAS);
		double hx = -Math.sin(Math.toRadians(t0.rumo()));
		double hz = Math.cos(Math.toRadians(t0.rumo()));
		float rumoT = rumo(t0.rumo() + giro);
		double htx = -Math.sin(Math.toRadians(rumoT));
		double htz = Math.cos(Math.toRadians(rumoT));
		for (int s : new int[] {s0, -s0}) {
			for (double r = recuo; r <= RECUO_LIMITE + 1e-9; r += PASSO_DO_RECUO) {
				double px = pivo[0] - hx * r;
				double pz = pivo[2] - hz * r;
				Carro tr = deLado(comARasgada(t0.comGiro(rumoT, l.bus.inclinacao(), 0).comLugar(px - htx * PIVO_NA_TRAS, pz - htz * PIVO_NA_TRAS,
						l.bus.chao())), s, queda);
				// a de lado escorrega até caber na pista (o menor desvio, nunca mais que a queda: senão, o outro lado)
				double d = desvioParaCaber(l.t, l.bus, List.of(tr));
				if (Double.isNaN(d) || Math.abs(d) > queda) {
					motivo("tombada/largura");
					break;
				}
				double[] nt = normal(l.t, l.bus);
				tr = tr.comLugar(tr.x() + d * nt[0], tr.z() + d * nt[1], tr.chao());
				if (!naPistaToda(l.t, tr, l.bus)) {
					motivo("tombada/pista");
					break;
				}
				Carro nosDegraus = deLadoNosDegraus(tr, l);
				if (nosDegraus == null) {
					motivo("tombada/" + l.porque);
					if (l.porque.equals("assento")) {
						break;
					}
					continue;
				}
				tr = nosDegraus;
				if (!atras(f, tr)) {
					continue;
				}
				List<Carro> tirados = l.cabem(List.of(tr));
				if (tirados == null) {
					motivo("tombada/" + l.porque);
					break;
				}
				return new Corrente(List.of(f, tr), List.of(Mecanismo.REPOUSO, poseDaSanfona(0, pedacosNaPose(faltas, 0, true))),
						List.of(diferenca(tr.rumo(), f.rumo())), "tombada", antes.chave(), Variacao.TOMBADA, tirados);
			}
		}
		return null;
	}

	/**
	 * A caixa de trás PENDURADA NO PIVÔ (o canivete): o pivô dela (PIVO_NA_TRAS à frente do meio, na ALTURA_DA_JUNTA) no ponto 'pivo' e o
	 * contato das rodas de trás (no eixo de trás, no chão de rodas) no chão da pista debaixo dele: a arfagem e a altura que fazem as duas
	 * coisas (como a caixa de trás de verdade, que se apoia no anel giratório e no eixo dela). Null se o chão debaixo das rodas não é de pista ou
	 * a arfagem passa de 15 graus.
	 */
	static Carro penduradaNoPivo(Carro tr, double[] pivo, Lugar l) {
		double zw = tr.tipo().eixoTras / 16.0;
		Carro c = tr.comGiro(tr.rumo(), 0, 0);
		double[] w = noMundo(c, 0, 0, zw);
		double chaoDasRodas = Frota.apoioDaRoda(l.t, l.rodovias.greide(), l.rodovias.desgaste(), w[0], w[2]);
		if (Double.isNaN(chaoDasRodas)) {
			return null;
		}
		// y = chao + y_modelo * cos(phi) - z_modelo * sin(phi) (Postura: o girarX da inclinação; a frente em -z sobe com o +)
		double hj = ALTURA_DA_JUNTA;
		double zj = -PIVO_NA_TRAS;
		double d = zw - zj;
		double delta = pivo[1] - chaoDasRodas;
		double raio = Math.hypot(hj, d);
		if (Math.abs(delta) > raio) {
			return null;
		}
		double phi = Math.asin(delta / raio) - Math.atan2(hj, d);
		if (Math.abs(Math.toDegrees(phi)) > 15) {
			return null;
		}
		Carro p = c.comGiro(tr.rumo(), (float) Math.toDegrees(phi), 0);
		p = p.comChao(chaoDasRodas + zw * Math.sin(phi));
		// o meio do eixo de trás no chão pela conta; as duas rodas, o canivete confere depois do escorregão (rodasDeTrasNoChao: a caixa girada em
		// relação à rua pisa com cada roda numa estação). O "eixo da frente" da ficha é o anel giratório, que a da frente segura: a folga do
		// assento não vale para ele
		return Pegada.temMeio(p) ? p : null;
	}

	/**
	 * As duas rodas de trás da caixa (as folgas 2 e 3 da Frota.folgas: os contatos do eixo de trás) no asfalto: nem no ar nem dentro dele mais
	 * que a Frota.FOLGA_TOLERAVEL (a revisão da F6, 28/11/2026).
	 */
	static boolean rodasDeTrasNoChao(Carro tr, Lugar l) {
		double[] fo = Frota.folgas(tr, l.t, l.rodovias.greide(), l.rodovias.desgaste());
		return fo != null && Math.abs(fo[2]) <= Frota.FOLGA_TOLERAVEL && Math.abs(fo[3]) <= Frota.FOLGA_TOLERAVEL;
	}

	/** As duas caixas ocupam as mesmas células (x, y, z) da Pegada (a separação dos tetos não mexe em bloco nenhum do mundo)? */
	static boolean mesmasCelulas(Carro a, Carro b) {
		Set<List<Integer>> ca = new HashSet<>();
		for (Pegada.Celula c : Pegada.celulas(a)) {
			ca.add(List.of(c.x(), c.y(), c.z()));
		}
		Set<List<Integer>> cb = new HashSet<>();
		for (Pegada.Celula c : Pegada.celulas(b)) {
			cb.add(List.of(c.x(), c.y(), c.z()));
		}
		return ca.equals(cb);
	}

	/** A arfagem maior da tombada assentada nos degraus (graus) e o passo da amostra da face de baixo dela (blocos). */
	static final double ARFAGEM_DA_TOMBADA = 10;
	static final double PASSO_DA_FACE = 1 / 16.0;
	/** A ponta da tombada sobre um degrau mais baixo que isto (blocos) em relação ao apoio mais perto dela fica no ar: a caixa na quina. */
	static final double DEGRAU_DA_PONTA = 0.25;

	/**
	 * A FACE DE BAIXO da caixa de lado, de PASSO_DA_FACE em PASSO_DA_FACE ao longo dela: u (o z do modelo), a altura mais baixa da face e o
	 * topo mais alto do que a apoia debaixo dela (o Frota.apoio, o do assento de todo carro virado; NaN: sem apoio).
	 */
	record FaceDeBaixo(double[] u, double[] face, double[] apoio) {
	}

	static FaceDeBaixo faceDeBaixo(Carro c, Trecho t, com.devilsden.ruinas.estrada.Greide greide) {
		Postura.Matriz m = Postura.matriz(c);
		double[][] caixas = c.tipo().caixas(c.rodas(), c.amassado(), c.extras());
		double x0 = Double.MAX_VALUE;
		double x1 = -Double.MAX_VALUE;
		double z0 = Double.MAX_VALUE;
		double z1 = -Double.MAX_VALUE;
		for (double[] k : caixas) {
			x0 = Math.min(x0, k[0]);
			x1 = Math.max(x1, k[3]);
			z0 = Math.min(z0, k[2]);
			z1 = Math.max(z1, k[5]);
		}
		// o lado que ficou embaixo: o x do modelo com o mundo mais baixo
		boolean deMenos = m.noMundo(x0, 1, 0)[1] < m.noMundo(x1, 1, 0)[1];
		double xb = deMenos ? x0 : x1;
		int n = (int) Math.floor((z1 - z0) / PASSO_DA_FACE + 1e-9) + 1;
		double[] u = new double[n];
		double[] face = new double[n];
		double[] apoio = new double[n];
		for (int i = 0; i < n; i++) {
			double z = Math.min(z1, z0 + i * PASSO_DA_FACE);
			double baixo = Double.MAX_VALUE;
			double alto = Double.NaN;
			for (double[] k : caixas) {
				if (z < k[2] - 1e-9 || z > k[5] + 1e-9 || Math.abs((deMenos ? k[0] : k[3]) - xb) > 1e-6) {
					continue;
				}
				for (double v = k[1]; v <= k[4] + 1e-9; v += 2 * PASSO_DA_FACE) {
					double[] w = m.noMundo(xb, v, z);
					baixo = Math.min(baixo, c.chao() + w[1]);
					double a = Frota.apoio(t, greide, (int) Math.floor(c.x() + w[0]), (int) Math.floor(c.z() + w[2]), false);
					if (!Double.isNaN(a)) {
						alto = Double.isNaN(alto) ? a : Math.max(alto, a);
					}
				}
			}
			u[i] = z;
			face[i] = baixo;
			apoio[i] = alto;
		}
		return new FaceDeBaixo(u, face, apoio);
	}

	/**
	 * A TOMBADA NOS DEGRAUS (a reverificação da F6, 28/11/2026; o padrão da regra do dono, "nada flutuando"): a de lado assentada como corpo
	 * rígido, pelos dois apoios mais altos ao longo dela (a aresta do fecho de cima dos apoios que passa por cima do meio dela: a tábua na
	 * escada, com a cunha de cada degrau), e depois o assento de todo carro virado. Antes, ela herdava a arfagem do ônibus e só descia até o
	 * ponto mais alto encostar: na rua em rampa, até 76% da face ficava a meio bloco do asfalto. Null, com o porquê no Lugar: "ponta" se ela
	 * fica equilibrada numa quina (os dois apoios não ficam um de cada lado do meio dela, ou uma das pontas fica sobre um degrau mais baixo que o
	 * apoio mais perto dela: a ponta no ar), "arfagem" acima de ARFAGEM_DA_TOMBADA, "apoio" sem apoio, "assento" se o assento falha.
	 */
	static Carro deLadoNosDegraus(Carro tr, Lugar l) {
		Carro plana = tr.comGiro(tr.rumo(), 0, tr.rolagem());
		FaceDeBaixo fb = faceDeBaixo(plana, l.t, l.rodovias.greide());
		List<double[]> fecho = new ArrayList<>();
		for (int i = 0; i < fb.u().length; i++) {
			if (Double.isNaN(fb.apoio()[i])) {
				continue;
			}
			double[] p = {fb.u()[i], fb.apoio()[i]};
			while (fecho.size() >= 2) {
				double[] o = fecho.get(fecho.size() - 2);
				double[] a = fecho.get(fecho.size() - 1);
				if ((a[0] - o[0]) * (p[1] - o[1]) - (a[1] - o[1]) * (p[0] - o[0]) >= 0) {
					fecho.remove(fecho.size() - 1);
				} else {
					break;
				}
			}
			fecho.add(p);
		}
		if (fecho.size() < 2) {
			l.porque = "apoio";
			return null;
		}
		double[] a = null;
		double[] b = null;
		for (int j = 0; j + 1 < fecho.size(); j++) {
			if (fecho.get(j)[0] <= 0 && fecho.get(j + 1)[0] >= 0) {
				a = fecho.get(j);
				b = fecho.get(j + 1);
				break;
			}
		}
		if (a == null || a[0] > -PASSO_DA_FACE || b[0] < PASSO_DA_FACE) {
			l.porque = "ponta";
			return null;
		}
		// as pontas: nenhuma sobre um degrau mais baixo que o apoio mais perto dela
		double primeira = Double.NaN;
		double ultima = Double.NaN;
		for (int i = 0; i < fb.u().length; i++) {
			if (!Double.isNaN(fb.apoio()[i])) {
				ultima = fb.apoio()[i];
				primeira = Double.isNaN(primeira) ? fb.apoio()[i] : primeira;
			}
		}
		if (primeira < a[1] - DEGRAU_DA_PONTA || ultima < b[1] - DEGRAU_DA_PONTA) {
			l.porque = "ponta";
			return null;
		}
		// a arfagem da aresta: no modelo, o ponto em z sobe -z·sen(arfagem) (a Postura)
		double arfagem = -Math.toDegrees(Math.atan((b[1] - a[1]) / (b[0] - a[0])));
		if (Math.abs(arfagem) > ARFAGEM_DA_TOMBADA) {
			l.porque = "arfagem";
			return null;
		}
		Carro p = Frota.assentarNaPista(tr.comGiro(tr.rumo(), (float) arfagem, tr.rolagem()), l.t, l.rodovias.greide(), l.rodovias.desgaste());
		if (p == null || !Pegada.temMeio(p)) {
			l.porque = "assento";
			return null;
		}
		return p;
	}

	/**
	 * A caixa de NARIZ NO CHÃO (a desengatada: sem o pivô, a ponta da frente cai até a soleira, 3 px acima do chão de rodas, encostar nele): a
	 * arfagem em volta das rodas de trás, que ficam na mesma altura.
	 */
	public static Carro narizNoChao(Carro c) {
		double eixo = c.tipo().eixoTras / 16.0;
		float phi = (float) Math.toDegrees(Math.atan2(SOLEIRA, eixo + PONTA_DA_FRENTE));
		Carro n = c.comGiro(c.rumo(), c.inclinacao() - phi, c.rolagem());
		double antes = Postura.matriz(c).noMundo(0, 0, eixo)[1];
		double depois = Postura.matriz(n).noMundo(0, 0, eixo)[1];
		return n.comChao(c.chao() + antes - depois);
	}

	/** A caixa DE LADO (a tombada): a rolagem de 90 graus para o lado 's' (+1, o direito desce) e o meio deslocado 'queda' blocos para ele. */
	public static Carro deLado(Carro c, int s, double queda) {
		Postura.Matriz m = Postura.matriz(c.comAngulos(c.inclinacao(), 0));
		double[] o = m.noMundo(0, 0, 0);
		double[] d = m.noMundo(1, 0, 0);
		double rx = d[0] - o[0];
		double rz = d[2] - o[2];
		double n = Math.hypot(rx, rz);
		return c.comAngulos(c.inclinacao(), s * 90).comLugar(c.x() + s * queda * rx / n, c.z() + s * queda * rz / n, c.chao());
	}

	/** O ponto do modelo (blocos, no espaço do gerador) no mundo. */
	static double[] noMundo(Carro c, double x, double y, double z) {
		double[] w = Postura.matriz(c).noMundo(x, y, z);
		return new double[] {c.x() + w[0], c.chao() + w[1], c.z() + w[2]};
	}

	/** A caixa 'tras' fica toda atrás da ponta de trás da 'frente' (a 1 px dela, no rumo da da frente)? Nada de uma dentro da outra. */
	static boolean atras(Carro frente, Carro tras) {
		double rf = Math.toRadians(frente.rumo());
		double hx = -Math.sin(rf);
		double hz = Math.cos(rf);
		double fim = -Double.MAX_VALUE;
		for (double[] k : frente.tipo().caixas(frente.rodas(), frente.amassado(), frente.extras())) {
			fim = Math.max(fim, k[5]);
		}
		double limite = -fim - 1 / 16.0;
		Postura.Matriz m = Postura.matriz(tras);
		for (double[] k : tras.tipo().caixas(tras.rodas(), tras.amassado(), tras.extras())) {
			for (int i = 0; i < 8; i++) {
				double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
				if ((tras.x() + w[0] - frente.x()) * hx + (tras.z() + w[2] - frente.z()) * hz > limite) {
					return false;
				}
			}
		}
		return true;
	}

	/** A normal do trecho na estação do ônibus (o sentido do lado + da Povoados.posicao: (-dirZ, dirX)). */
	static double[] normal(Trecho t, Carro bus) {
		Povoados.Posicao pb = Povoados.posicao(t, bus.x(), bus.z());
		double[] dir = Povoados.direcaoNaEstacao(t, pb != null ? pb.estacao() : 0);
		return new double[] {-dir[1], dir[0]};
	}

	/**
	 * O DESVIO LATERAL (blocos, no sentido do lado + do trecho) que põe todas as quinas das caixas na pista do ônibus (a rua inteira; na avenida,
	 * a pista do lado dele, entre o canteiro e o meio-fio), o menor possível (0 se já cabem); NaN se não cabem na largura (a F6: o canivete e a
	 * tombada escorregam até caber).
	 */
	static double desvioParaCaber(Trecho t, Carro bus, List<Carro> caixas) {
		Povoados.Posicao pb = Povoados.posicao(t, bus.x(), bus.z());
		if (pb == null) {
			return Double.NaN;
		}
		double lo = -t.via().meiaPista - 0.1;
		double hi = t.via().meiaPista + 0.1;
		if (t.via() == Via.AVENIDA) {
			if (pb.lado() >= 0) {
				lo = Estrada.CANTEIRO - 0.1;
			} else {
				hi = -(Estrada.CANTEIRO - 0.1);
			}
		}
		double min = Double.MAX_VALUE;
		double max = -Double.MAX_VALUE;
		for (Carro c : caixas) {
			Postura.Matriz m = Postura.matriz(c);
			for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
				for (int i = 0; i < 8; i++) {
					double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
					Povoados.Posicao p = Povoados.posicao(t, c.x() + w[0], c.z() + w[2]);
					if (p == null) {
						return Double.NaN;
					}
					min = Math.min(min, p.lado());
					max = Math.max(max, p.lado());
				}
			}
		}
		double de = lo + 0.005 - min;
		double ate = hi - 0.005 - max;
		if (de > ate) {
			return Double.NaN;
		}
		return Math.max(de, Math.min(ate, 0));
	}

	/**
	 * Todas as quinas da caixa (as 8 de cada caixa da colisão: a de lado também) dentro da pista e entre as margens da rua e, na avenida, do
	 * lado do canteiro em que o ônibus está, fora dele (a pista das variações: o canivete atravessa a pista inteira).
	 */
	static boolean naPistaToda(Trecho t, Carro c, Carro bus) {
		Povoados.Posicao pb = Povoados.posicao(t, bus.x(), bus.z());
		if (pb == null) {
			return false;
		}
		double lado = pb.lado() >= 0 ? 1 : -1;
		Postura.Matriz m = Postura.matriz(c);
		double de = margem(t.a(), t.via());
		double ate = t.comprimento() - margem(t.b(), t.via());
		for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			for (int i = 0; i < 8; i++) {
				double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
				Povoados.Posicao p = Povoados.posicao(t, c.x() + w[0], c.z() + w[2]);
				if (p == null || Math.abs(p.lado()) > t.via().meiaPista + 0.1 || p.estacao() < de || p.estacao() > ate
						|| t.via() == Via.AVENIDA && p.lado() * lado < Estrada.CANTEIRO - 0.1) {
					return false;
				}
			}
		}
		return true;
	}

	/**
	 * O carro SOLTO DA FROTA (o que a variação pode tirar): um veículo da rua (Categoria.daRua) da Frota de uma rua perto dele, igual ao que a
	 * Frota sorteou (nenhuma conta depois dela o trocou: o carro decorado, a viatura da 4C, o carro da frente do prédio, o carro da fita, a
	 * ambulância de caixa e a moto de trânsito ficam, e a variação que encosta neles não cabe). O ônibus perto não é articulado (dois
	 * articulados ficam a VIZINHO um do outro).
	 */
	static boolean soltoDaFrota(Rodovias rodovias, Carro o) {
		if (!o.tipo().categoria.daRua()) {
			return false;
		}
		for (Trecho t2 : rodovias.trechosPerto((int) Math.floor(o.x()) - 2, (int) Math.floor(o.z()) - 2, (int) Math.floor(o.x()) + 2,
				(int) Math.floor(o.z()) + 2)) {
			if (t2.rua() && Frota.daEstrada(rodovias, t2).contains(o)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * A caixa encosta (com os 0,3 de folga do Frota.encosta) num retângulo reservado do trecho, pelas 8 quinas de cada caixa da colisão (a
	 * revisão da F6, 28/11/2026: o Frota.encosta lê as 4 de baixo, e na de lado elas caem numa borda só; o corpo deitado ficava de fora).
	 */
	static boolean encostaNoCorpo(Carro c, Trecho t, List<double[]> reservas) {
		if (reservas.isEmpty()) {
			return false;
		}
		Postura.Matriz m = Postura.matriz(c);
		double s0 = Double.MAX_VALUE;
		double s1 = -Double.MAX_VALUE;
		double l0 = Double.MAX_VALUE;
		double l1 = -Double.MAX_VALUE;
		for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			for (int i = 0; i < 8; i++) {
				double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
				Povoados.Posicao p = Povoados.posicao(t, c.x() + w[0], c.z() + w[2]);
				if (p == null) {
					return true;
				}
				s0 = Math.min(s0, p.estacao());
				s1 = Math.max(s1, p.estacao());
				l0 = Math.min(l0, p.lado());
				l1 = Math.max(l1, p.lado());
			}
		}
		for (double[] r : reservas) {
			if (s0 < r[1] + 0.3 && s1 > r[0] - 0.3 && l0 < r[3] + 0.3 && l1 > r[2] - 0.3) {
				return true;
			}
		}
		return false;
	}

	/** As contas do lugar do ônibus que as variações repetem (o mobiliário, a pista de pé, os veículos dos chunks, a queda e a coleta). */
	static final class Lugar {
		final Rodovias rodovias;
		final Trecho t;
		final Carro bus;
		private List<double[]> reservas;
		private final Map<Long, List<Carro>> outros = new HashMap<>();
		private final Map<Long, QuedasNaMetropole.NoChunk> quedas = new HashMap<>();
		private final Map<Long, Set<Long>> coletas = new HashMap<>();
		/** O porquê do último "não cabe" (a medida: MOTIVOS). */
		String porque = "";

		Lugar(Rodovias rodovias, Trecho t, Carro bus) {
			this.rodovias = rodovias;
			this.t = t;
			this.bus = bus;
		}

		/** A caixa de rodas no chão da pista (o assento do articulado de antes), ou null: sem rodas no chão, sem meio ou com a roda no ar. */
		Carro deRodas(Carro c) {
			Carro a = Frota.assentarNaPista(c, this.t, this.rodovias.greide(), this.rodovias.desgaste());
			if (a == null || !a.deRodas() || !Pegada.temMeio(a)
					|| Frota.folgaDasRodas(a, this.t, this.rodovias.greide(), this.rodovias.desgaste()) > Frota.FOLGA_TOLERAVEL) {
				return null;
			}
			return a;
		}

		/**
		 * As caixas (assentadas) cabem: a pista de pé debaixo delas, nada do mobiliário, a queda, a coleta e nenhum veículo dos chunks delas que não
		 * seja um carro solto da Frota (daFrota). Devolve os carros soltos da Frota que encostam nelas (saem com a variação: a colisão da Frota do
		 * plano), ou null: não cabe.
		 */
		List<Carro> cabem(List<Carro> caixas) {
			if (this.reservas == null) {
				this.reservas = Articulados.reservas(this.rodovias, this.t, this.bus);
			}
			for (Carro c : caixas) {
				if (destruida(c)) {
					this.porque = "destruida";
					return null;
				}
				if (encostaNoCorpo(c, this.t, this.reservas)) {
					this.porque = "mobiliario";
					return null;
				}
			}
			List<Carro> tirados = new ArrayList<>();
			Set<Long> chunks = new java.util.TreeSet<>();
			for (Carro c : caixas) {
				for (Pegada.Celula cel : Pegada.celulas(c)) {
					chunks.add(((long) Math.floorDiv(cel.x(), 16) << 32) ^ (Math.floorDiv(cel.z(), 16) & 0xFFFFFFFFL));
				}
			}
			boolean antes = CALCULANDO.get();
			CALCULANDO.set(true);
			try {
				for (long k : chunks) {
					int cx = (int) (k >> 32) * 16;
					int cz = (int) k * 16;
					QuedasNaMetropole.NoChunk queda = this.quedas.computeIfAbsent(k, x -> QuedasNaMetropole.perto(this.rodovias, cx, cz, cx + 15, cz + 15));
					Set<Long> coleta = this.coletas.computeIfAbsent(k, x -> Estacionar.colunasDaColeta(this.rodovias, cx, cz));
					for (Carro c : caixas) {
						if (queda.engole(c) || !coleta.isEmpty() && Estacionar.encostaNaColeta(c, coleta)) {
							this.porque = "queda_ou_coleta";
							return null;
						}
					}
					List<Carro> os = this.outros.get(k);
					if (os == null) {
						os = new ArrayList<>();
						for (Carro o : Estacionar.veiculosDoChunk(this.rodovias, cx, cz, queda, false).carros()) {
							if (!(o.tipo() == TipoDeCarro.ONIBUS && chave(o) == chave(this.bus))) {
								os.add(o);
							}
						}
						for (NaFerrovia v : Composicoes.perto(this.rodovias, cx, cz, cx + 15, cz + 15)) {
							os.add(v.carro());
						}
						this.outros.put(k, os);
					}
					for (Carro o : os) {
						if (tirados.contains(o)) {
							continue;
						}
						List<Carro> um = List.of(o);
						for (Carro c : caixas) {
							if (NaFrente.encostaEmAlgum(c, um)) {
								if (!soltoDaFrota(this.rodovias, o)) {
									this.porque = "veiculo_" + o.tipo().nome();
									return null;
								}
								tirados.add(o);
								break;
							}
						}
					}
				}
			} finally {
				CALCULANDO.set(antes);
			}
			return List.copyOf(tirados);
		}

		/** Algum pedaço da pista debaixo da caixa (as estações das quinas dela, de bloco em bloco) está destruído? */
		private boolean destruida(Carro c) {
			double s0 = Double.MAX_VALUE;
			double s1 = -Double.MAX_VALUE;
			Postura.Matriz m = Postura.matriz(c);
			for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
				for (int i = 0; i < 4; i++) {
					double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], 0, k[(i & 2) == 0 ? 2 : 5]);
					Povoados.Posicao p = Povoados.posicao(this.t, c.x() + w[0], c.z() + w[2]);
					if (p != null) {
						s0 = Math.min(s0, p.estacao());
						s1 = Math.max(s1, p.estacao());
					}
				}
			}
			for (double s = Math.floor(s0); s <= s1 + 1; s += 1) {
				if (this.rodovias.desgaste().destruido(this.t, Math.max(0, Math.min(this.t.comprimento(), s)))) {
					return true;
				}
			}
			return false;
		}
	}

	// ============================================================================================== a corrente (a conta de 2 para N caixas)
	/**
	 * A CORRENTE MONTADA (a F6: a conta de 2 para N caixas; o de 3 partes da vitrine e o da megalópole, na 8.18b): a caixa da frente 'frente' (no
	 * lugar e no rumo dela) e, atrás, uma caixa de cada tipo de 'atras' (a do meio, ONIBUS_ARTICULADO_MEIO, ou a de trás), cada uma com o pivô da
	 * frente (PIVO_NA_TRAS à frente do meio dela) no pivô de trás da de antes (PIVO_NA_FRENTE atrás do meio da da frente; PIVO_DE_TRAS_DO_MEIO
	 * atrás do da do meio), girada de giros[k] graus em relação a ela e recuada folgas[k] blocos no rumo dela (0: a junta inteira). No chão
	 * plano da frente, de rodas, sem o assento na pista (a vitrine; a 8.18b vai pedir a conta com o assento); a pintura, a ferrugem e o vidro da
	 * frente; a semente de cada uma, a chave da frente (a semente e o lugar dela, como a caixa de trás do mundo) misturada com a ordem dela.
	 */
	public static List<Carro> montarCorrente(Carro frente, List<TipoDeCarro> atras, float[] giros, double[] folgas) {
		List<Carro> l = new ArrayList<>();
		l.add(frente);
		Carro antes = frente;
		for (int k = 0; k < atras.size(); k++) {
			double pivoAtras = antes.tipo() == TipoDeCarro.ONIBUS_ARTICULADO ? PIVO_NA_FRENTE : PIVO_DE_TRAS_DO_MEIO;
			double ra = Math.toRadians(antes.rumo());
			double px = antes.x() + Math.sin(ra) * pivoAtras;
			double pz = antes.z() - Math.cos(ra) * pivoAtras;
			float r = rumo(antes.rumo() + giros[k]);
			double rt = Math.toRadians(r);
			double d = PIVO_NA_TRAS + folgas[k];
			Carro c = new Carro(atras.get(k), px + Math.sin(rt) * d, pz - Math.cos(rt) * d, frente.chao(), r, 0, 0, Postura.Apoio.CHAO, frente.cor(),
					frente.cor2(), frente.ferrugem(), frente.vidro(), 0, -1, -1, 0, 0, 0, Povoados.mistura(chave(frente) ^ (k + 1)));
			l.add(c);
			antes = c;
		}
		return l;
	}

	// ============================================================================================== a vitrine montada (o /dd articulados)
	/** Um articulado montado da vitrine dos articulados (a F6): as caixas, a pose de cada uma (REPOUSO na da frente) e o nome. */
	public record Montado(List<Carro> caixas, List<Mecanismo> poses, String cena) {
	}

	/**
	 * A VITRINE DOS ARTICULADOS (a F6, o /dd articulados vitrine): o de 2 partes e o de 3 partes MONTADOS, nas poses do mundo e nas da F6 (o
	 * reto, o dobrado, o canivete, a sanfona rasgada, a desengatada e a tombada), cada um com a caixa da frente em (x + k * passo, y, z), no
	 * 'rumo'. As poses são as das contas do mundo (montarCorrente, poseDaSanfona, narizNoChao, deLado); as medidas, proposta do agente.
	 */
	public static List<Montado> vitrineMontada(double x, double passo, double z, int y, float rumo) {
		TipoDeCarro tm = TipoDeCarro.ONIBUS_ARTICULADO_MEIO;
		TipoDeCarro tt = TipoDeCarro.ONIBUS_ARTICULADO_TRAS;
		int s = SEM_A_SANFONA;
		List<Montado> l = new ArrayList<>();
		// o de 2 partes
		l.add(montado(l.size(), x, passo, z, y, rumo, 0, List.of(tt), new float[] {1.5F}, new double[] {0}, new int[] {0}, 0, "2 partes: reto"));
		l.add(montado(l.size(), x, passo, z, y, rumo, 1, List.of(tt), new float[] {14}, new double[] {0}, new int[] {0}, 0, "2 partes: dobrado de 14 graus"));
		l.add(montado(l.size(), x, passo, z, y, rumo, 2, List.of(tt), new float[] {25}, new double[] {0}, new int[] {0}, 0,
				"2 partes: canivete de 25 graus, a sanfona inteira"));
		l.add(montado(l.size(), x, passo, z, y, rumo, 0, List.of(tt), new float[] {27}, new double[] {0}, new int[] {s | 1 << 4}, 0,
				"2 partes: canivete de 27 graus (o teto até o dono decidir), a sanfona rasgada (a aba na direita, para dentro)"));
		l.add(montado(l.size(), x, passo, z, y, rumo, 1, List.of(tt), new float[] {2}, new double[] {0}, new int[] {s | 1 << 1 | 1 << 3 | 1 << 5}, 0,
				"2 partes: a sanfona rasgada, reto (sem a tira da esquerda, a do meio da direita e o toco)"));
		l.add(montado(l.size(), x, passo, z, y, rumo, 2, List.of(tt), new float[] {14}, new double[] {0}, new int[] {s}, 0,
				"2 partes: a sanfona rasgada, dobrado de 14 graus (com todos os pedaços: a aba na direita, do lado de fora)"));
		l.add(montado(l.size(), x, passo, z, y, rumo, 0, List.of(tt), new float[] {6}, new double[] {1.4}, new int[] {s | 1 << 3}, 1,
				"2 partes: a de trás desengatada (o nariz no chão)"));
		l.add(montado(l.size(), x, passo, z, y, rumo, 1, List.of(tt), new float[] {-8}, new double[] {1.3}, new int[] {s | 1 << 1 | 1 << 4}, 2,
				"2 partes: a de trás tombada"));
		// o de 3 partes (a caixa do meio)
		l.add(montado(l.size(), x, passo, z, y, rumo, 2, List.of(tm, tt), new float[] {1, -1.5F}, new double[] {0, 0}, new int[] {0, 0}, 0,
				"3 partes: reto"));
		l.add(montado(l.size(), x, passo, z, y, rumo, 0, List.of(tm, tt), new float[] {12, -9}, new double[] {0, 0}, new int[] {0, 0}, 0,
				"3 partes: dobrado (12 e -9 graus)"));
		l.add(montado(l.size(), x, passo, z, y, rumo, 1, List.of(tm, tt), new float[] {6, 27}, new double[] {0, 0}, new int[] {0, s | 1 << 5}, 0,
				"3 partes: canivete de 27 graus na 2ª junta, a sanfona dela rasgada (sem o toco)"));
		l.add(montado(l.size(), x, passo, z, y, rumo, 2, List.of(tm, tt), new float[] {3, 2}, new double[] {0, 0}, new int[] {s | 1 << 4, 0}, 0,
				"3 partes: a sanfona da 1ª junta rasgada"));
		l.add(montado(l.size(), x, passo, z, y, rumo, 0, List.of(tm, tt), new float[] {4, 8}, new double[] {0, 1.6}, new int[] {0, s | 1 << 1}, 1,
				"3 partes: a de trás desengatada da do meio"));
		l.add(montado(l.size(), x, passo, z, y, rumo, 1, List.of(tm, tt), new float[] {5, -6}, new double[] {0, 1.2}, new int[] {0, s | 1 << 3 | 1 << 4},
				-2, "3 partes: a de trás tombada"));
		return l;
	}

	/** As pinturas da vitrine (a cor 1 e a 2 de três cidades; proposta do agente: as das metrópoles, Pinturas). */
	private static final int[][] CORES_DA_VITRINE = {{0x3E5E8E, 0xD8D2C0}, {0x4E6E3E, 0xD0CCBC}, {0x8A3A32, 0xC8C4B8}};

	/**
	 * Um articulado da vitrine: a corrente montada, as sanfonas (o giro da casa a -giro/2 nas juntas inteiras, 0 nas soltas; as peças que
	 * faltam e o acessório da rasgada) e o fim: 0 nada, 1 a de trás de nariz no chão, ±2 a de trás de lado (o sinal é o lado).
	 */
	private static Montado montado(int k, double x, double passo, double z, int y, float rumo, int cor, List<TipoDeCarro> atras, float[] giros, double[] folgas,
			int[] faltas, int fim, String cena) {
		TipoDeCarro tf = TipoDeCarro.ONIBUS_ARTICULADO;
		int[] c = CORES_DA_VITRINE[cor];
		Carro f = new Carro(tf, x + k * passo, z, y, rumo, 0, 0, Postura.Apoio.CHAO, c[0], c[1], 1, 0, 0, k % 3 == 0 ? 1 : -1, -1, 0,
				tf.bit("ar") | tf.bit("espelho_e") | tf.bit("espelho_d"), 0, 0x0A47_0F60L + k);
		List<Carro> caixas = new ArrayList<>(montarCorrente(f, atras, giros, folgas));
		List<Mecanismo> poses = new ArrayList<>();
		poses.add(Mecanismo.REPOUSO);
		for (int i = 1; i < caixas.size(); i++) {
			Carro cx = caixas.get(i);
			cx = cx.comPintura(cx.cor(), cx.cor2(), cx.tipo().bit("ar") | (faltas[i - 1] != 0 ? cx.tipo().bit("sanfona_rasgada") : 0));
			if (i == caixas.size() - 1 && fim == 1) {
				cx = narizNoChao(cx);
			} else if (i == caixas.size() - 1 && Math.abs(fim) == 2) {
				cx = deLado(cx, fim > 0 ? 1 : -1, QUEDA_DA_TOMBADA);
			}
			caixas.set(i, cx);
			// a pose do mundo: os tetos fora do mesmo plano onde as quinas se cruzam (a de antes da junta sobe SEPARACAO_DOS_TETOS)
			if (folgas[i - 1] == 0 && Math.abs(giros[i - 1]) > QUINAS_SE_CRUZAM) {
				Carro alta = caixas.get(i - 1).comChao(caixas.get(i - 1).chao() + SEPARACAO_DOS_TETOS);
				if (mesmasCelulas(caixas.get(i - 1), alta)) {
					caixas.set(i - 1, alta);
				}
			}
			// as peças da rasgada que cabem na pose: a mesma regra do mundo (pedacosNaPose)
			float giro = folgas[i - 1] > 0 ? 0 : giros[i - 1];
			poses.add(poseDaSanfona(-giro / 2, pedacosNaPose(faltas[i - 1], giro, i == caixas.size() - 1 && Math.abs(fim) == 2)));
		}
		return new Montado(List.copyOf(caixas), List.copyOf(poses), cena);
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
	/** As coisas da busca das variações (a F6): o nome no /dd veiculos4c ir e a variação. */
	static final Map<String, Variacao> NA_BUSCA = Map.of("articulado_canivete", Variacao.CANIVETE, "articulado_rasgado", Variacao.RASGADA,
			"articulado_desengatado", Variacao.DESENGATADA, "articulado_tombado", Variacao.TOMBADA);

	/**
	 * Os articulados das ruas das metrópoles que passam perto do retângulo (o meio da caixa da frente nele): a mesma conta do mundo. A coisa
	 * "onibus_articulado" acha todos (o de hoje); as da F6 (NA_BUSCA) só os da variação, sorteada com a F6 ligada mesmo na rodada de ANTES (a
	 * RegraDaF6.naRegraDeHoje), e o alvo é a caixa da frente de antes da F6: a câmera vai ao mesmo lugar nas duas rodadas de fotos.
	 */
	static void achados(Rodovias r, String coisa, int x0, int z0, int x1, int z1, List<Busca4C2.Achado> l) {
		Variacao quer = NA_BUSCA.get(coisa);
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
					// a busca das variações pula o ônibus na região de um vulcão (a 1ª rodada de fotos da F6, 28/11/2026: o canivete e a desengatada
					// achados em (-15473, -6881) e (-15387, -7127), a parte da metrópole que a região vulcânica cobre, e o mundo não tem a rua ali)
					if (quer != null && noVulcao(r, c)) {
						continue;
					}
					Corrente par = quer == null ? doOnibus(r, t, c) : RegraDaF6.naRegraDeHoje(() -> doOnibus(r, t, c));
					if (par == null || quer != null && par.variacao() != quer) {
						continue;
					}
					Corrente deAntes = quer == null ? par : RegraDaF6.naRegraDeAntes(() -> doOnibus(r, t, c));
					Carro f = deAntes.frente();
					if (f.x() >= x0 && f.x() <= x1 + 1 && f.z() >= z0 && f.z() <= z1 + 1) {
						l.add(new Busca4C2.Achado(new Veiculos4C.Alvo(f.x(), f.chao(), f.z(), f.rumo(), String.format(java.util.Locale.ROOT,
								"%s (%s, %.0f graus) em (%.1f, %.1f, %.1f)", f.tipo().nome(), par.cena(), par.giro(), f.x(), f.chao(), f.z())), par.frente(),
								null, null));
					}
				}
			}
		}
	}

	/**
	 * O ônibus fica na região de um vulcão (Vulcoes.RAIO_REGIAO com as ondas, do centro mais perto)? A metrópole nasce fora dela (o 'proibido'
	 * do Povoados é o centro), mas o corpo dela pode encostar, e o mundo não tem a rua ali.
	 */
	static boolean noVulcao(Rodovias r, Carro c) {
		double max = com.devilsden.terra.vulcao.Vulcoes.RAIO_REGIAO * 1.12;
		for (double[] v : r.vulcoes().centros(c.x() - max, c.z() - max, c.x() + max, c.z() + max)) {
			if (Math.hypot(v[0] - c.x(), v[1] - c.z()) < max) {
				return true;
			}
		}
		return false;
	}

	/** Os articulados das ruas das metrópoles que passam perto do retângulo (o de antes do nome: a busca "onibus_articulado"). */
	static void achados(Rodovias r, int x0, int z0, int x1, int z1, List<Busca4C2.Achado> l) {
		achados(r, "onibus_articulado", x0, z0, x1, z1, l);
	}
}
