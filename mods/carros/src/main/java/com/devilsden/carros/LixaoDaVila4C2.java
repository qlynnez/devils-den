package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Lixao4R;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;

/**
 * O LIXÃO DA VILA E A CARROÇA SEM RODA (a 2ª parte da frente 4C, a seção J, 13/11/2026; a RegraDa4C2): as CARCAÇAS do Carros no lixão que a 4R
 * desenha nas vilas (a linha lixao_da_vila da lista, LA 14, "+4C": "a carcaça do Carros"; o contrato Lixao4R.lixao, com a clareira da carcaça) e a
 * CARROÇA DE CATADOR SEM UMA RODA (o corte da 3C: a cena "sem_roda" nunca cabia na calçada e virava a descansando; a lição
 * a-variante-que-procura-o-lugar-muda-a-chance), tombada no eixo, no lixão, onde ela cabe. ⚑ Os números são proposta do agente (a medida é a do
 * LixaoDaVila4C2Test); a palavra final é a foto no jogo.
 * <ul>
 * <li>AS CARCAÇAS (CARCACAS dos lixões; de 1 a 3: DUAS, TRES): o hatch, o sedã ou a picape DESPIDOS: sem as rodas (o carro desce até a lataria),
 * sem uma porta (a outra porta ou o porta-malas às vezes aberto), os vidros estourados ou trincados, a ferrugem forte, a pintura desbotada pelo
 * sol (desbotar), os amassados de carro largado; sem fogo (o carro comum não tem o queimado: só o chão queimado do lixão queimado da 4R). De
 * rodas para baixo, CAPOTADA ou DE LADO (o lugar se acha com a de rodas). A 1ª vai à clareira que a 4R deixa para ela (o chão do bioma sem monte
 * nem nada em cima); as outras, a um chão plano do lixão, no chão ou EM CIMA DO LIXO (o topo plano de um monte). EM CIMA DA OUTRA (EMPILHADA das
 * cenas de 2 ou mais): a 2ª deitada no teto da 1ª, que afundou com o peso (a forma AFUNDADO: a chapa em V), nas duas beiras do V
 * (TETO_AFUNDADO, do .bbmodel), quase alinhada; só onde assenta de verdade. As PEÇAS SOLTAS de cada uma (o JuntoDosCarros: as rodas largadas, a
 * porta caída, o para-choque, o capô, os cacos) em volta, no chão de verdade; a porta caída com lugares a mais em volta e nas pontas, no chão do
 * lixão (maisLugares); as da de cima, no chão da de baixo.</li>
 * <li>A CARROÇA SEM RODA (CARROCA dos lixões): a de hoje (Calcada3C.carroca: a cor, a madeira, a carga; sem o caixote; vazia em VAZIA) sem a roda
 * esquerda (o falta_0 da base 9), TOMBADA NO EIXO: a caixa inclinada para a frente (JUNTA) e o carro rolado para o lado sem a roda (ROLAGEM) até
 * a ponta esquerda do eixo, a roda direita e a pega encostarem no chão juntas (a conta do .bbmodel, conferida pelo teste); o assento da Postura
 * pela seção (o retângulo) a deixaria AFUNDA acima do chão, e o carro desce isso. A RODA CAÍDA ao lado, do lado sem a roda (RODA_CAIDA; a peça
 * da roda de carro, que é a roda da carroça: a arte comum do pneu), ou sumida.</li>
 * </ul>
 * O MUNDO DECIDE (o molde das peças soltas, JuntoDosCarros): o lixão fica no chão do bioma, que a conta não conhece por inteiro (a cratera, o
 * espinho de rocha e a árvore morta de um chunk vizinho, a ravina; o monte que parou num galho). Cada coisa tem um CHUNK DONO e os LUGARES dela,
 * todos dentro dele (a sombra inteira, com a folga), na ordem: no chunk dono, o Estacionar (o construir, depois das peças soltas de antes) põe o
 * primeiro que serve no chão do mundo: um topo só em toda a sombra, perto do da conta, a coluna do meio, as células livres, nada encostado. Assim
 * cada coisa sai uma vez só, gere-se primeiro o chunk que for, e nada flutua nem entra no chão. A conta dos lugares (o chão cru do greide, o monte
 * e o que fica em cima, a mesma do Lixao4R: Conta) só os escolhe e ordena; o teste confere a conta contra o Lixao4R.contar.
 * <p>
 * Nada na regra de antes (RegraDa4C2) nem sem o lixão (a regra de antes da 4R: o contrato vem vazio). Os veículos de antes não mudam: nada daqui
 * entra no veiculosDoChunk (a prova do Frente4C2Test fica como estava); os sorteios são só daqui (os sais 0xCA77_00A8 a 0xCA77_00AB).
 */
public final class LixaoDaVila4C2 {
	/** O sal das carcaças (a cena e cada carcaça). */
	public static final long SAL_DAS_CARCACAS = 0xCA77_00A8L;
	/** O sal da pilha (a de cima em cima da de baixo: o sorteio e a pose dela). */
	public static final long SAL_DA_PILHA = 0xCA77_00A9L;
	/** O sal da carroça sem roda (a cena, o molde e a roda caída). */
	public static final long SAL_DA_CARROCA = 0xCA77_00AAL;
	/** O sal dos lugares (o chunk dono e a ordem dos lugares de cada coisa). */
	public static final long SAL_DOS_LUGARES = 0xCA77_00ABL;

	/** Os lixões com as carcaças (a ficha: "a carcaça de um carro sem rodas"; a 4R deixa a clareira em todos). */
	static final double CARCACAS = 0.75;
	/** Das cenas, as de 2 e as de 3 carcaças (o resto, uma). */
	static final double DUAS = 0.30;
	static final double TRES = 0.15;
	/** Das cenas de 2 ou mais, a 2ª em cima da 1ª (só onde assenta). */
	static final double EMPILHADA = 0.45;
	/** As carcaças soltas capotadas e de lado (a de baixo e a de cima da pilha ficam de rodas). */
	static final double CAPOTADA = 0.14;
	static final double DE_LADO = 0.08;
	/** Os lixões com a carroça sem roda. */
	static final double CARROCA = 0.25;
	/** A carroça vazia (o resto, com a carga de hoje da carroça) e a roda caída ao lado (o resto, sumida). */
	static final double VAZIA = 0.4;
	static final double RODA_CAIDA = 0.6;
	/** Os lugares de cada coisa (no chunk dono, na conta): até tantos. */
	static final int LUGARES = 12;

	/**
	 * A POSE DA CARROÇA SEM RODA (a conta do .bbmodel no espaço do jogo, 13/11/2026; o LixaoDaVila4C2Test confere): a junta da caixa (graus; a frente
	 * desce, como a descansando) e a rolagem (graus; o lado esquerdo, o da roda que falta, desce) em que a roda direita, a ponta esquerda do eixo e a
	 * pega ficam a 0,003 px uma da outra, e o resto a 0,14 px ou mais acima; AFUNDA (blocos) é o quanto o ponto mais baixo do desenho fica acima do
	 * chão pelo assento da Postura (o retângulo da seção): o carro desce isso.
	 */
	public static final float JUNTA = -9.60F;
	public static final float ROLAGEM = -12.38F;
	public static final double AFUNDA = 4.7141 / 16;

	/**
	 * O TETO AFUNDADO do carro de baixo da pilha (px, no espaço do modelo: a frente em -z), do .bbmodel (a forma teto_2; o teste confere): {o começo e
	 * o fim em z da chapa, o alto dela}. A chapa caiu no meio (o V: as duas beiras, junto das colunas, a 20 px; o meio, a ~17,5), e o de cima deita
	 * nas duas beiras, a VAO_DA_PILHA delas: acima dos adesivos do vinco (a 0,3 px da chapa: nenhuma face no mesmo plano, nenhum adesivo dentro
	 * dele), com o meio dele no trecho da chapa, a até MARGEM_DO_TETO das pontas.
	 */
	static final Map<TipoDeCarro, double[]> TETO_AFUNDADO = Map.of(TipoDeCarro.HATCH, new double[] {-8, 24, 20}, TipoDeCarro.SEDA,
			new double[] {-10, 17, 20});
	static final double VAO_DA_PILHA = 0.35 / 16;
	static final double MARGEM_DO_TETO = 4 / 16.0;
	/** O trecho das pontas da de cima (o para-choque e a ponta da chapa) que fica além das pontas do teto da de baixo (blocos). */
	static final double PONTA_DA_PILHA = 4 / 16.0;

	/** O cinza-areia do sol e da poeira (a pintura desbotada da carcaça). */
	private static final int SOL = 0xB9B3A6;

	/**
	 * O sal do lixão da 4R (o Lixao4R.SAL, do pacote dela): a conta do monte, do queimado e do que fica em cima, repetida aqui pela API pública
	 * (o Povoados) e conferida pelo LixaoDaVila4C2Test contra o Lixao4R.contar (se a 4R mudar a conta, o teste acusa).
	 */
	private static final long SAL_DO_LIXAO = com.devilsden.ruinas.estrada.Lixao4R.SAL;
	/** O que a 4R põe em cima da coluna do lixão (a conta). */
	static final int NADA = 0;
	static final int PNEUS = 1;
	static final int ENTULHO = 2;
	static final int LAJE = 3;
	static final int TAMBOR = 4;
	static final int FARDO = 5;

	/** O jeito da coisa: a carcaça solta (a 1ª ou outra), a de cima da pilha, a carroça sem roda. */
	public enum Jeito {
		CARCACA, DE_CIMA, CARROCA
	}

	/**
	 * Uma coisa do lixão para o mundo decidir: o lixão, o índice na cena, o jeito, o molde (o veículo sem o lugar: a de cima da pilha sai dele), a
	 * pose (a base 9 da carroça), o chunk dono (JuntoDosCarros.chunk), os LUGARES (o veículo pronto em cada um, com o chão da conta, na ordem; todos
	 * no chunk dono), a base (a de cima: o índice da de baixo; senão -1) e o quanto o veículo desce do topo do chão (a carroça: AFUNDA).
	 */
	public record Plano(Lixao4R.Lixao lixao, int indice, Jeito jeito, Carro molde, Mecanismo pose, long dono, List<Carro> lugares, int base,
			double afunda) {
	}

	/** Um veículo que o lixão põe no chunk (a carcaça, a de cima, a carroça, uma peça solta): o Carro, a pose e a cena (o nome para a câmera). */
	public record Posto(Carro carro, Mecanismo mecanismo, String cena) {
	}

	private static final Map<Long, List<Plano>> PLANOS = new ConcurrentHashMap<>();

	private LixaoDaVila4C2() {
	}

	/** Esquece os planos guardados (o mundo novo: Veiculos4C2.esquecer; os testes). */
	static void esquecer() {
		PLANOS.clear();
		DA_VITRINE.clear();
	}

	// ============================================================================================== o gancho do Estacionar
	/**
	 * As coisas do lixão cujo chunk dono é o de (x0, z0) (a conta pura; o Estacionar as pede antes do "nada a pôr": o lixão fica longe das ruas,
	 * e o chunk dele quase nunca tem outro veículo). Vazio fora da RegraDa4C2 e sem o lixão (a regra de antes da 4R).
	 */
	public static List<Plano> doChunk(Rodovias r, int x0, int z0) {
		if (!RegraDa4C2.ativa()) {
			return List.of();
		}
		List<Plano> l = null;
		long este = JuntoDosCarros.chunk(x0, z0);
		for (Lixao4R.Lixao lx : Lixao4R.perto(r, x0, z0, x0 + 15, z0 + 15, 0)) {
			for (Plano p : planos(r, lx)) {
				if (p.dono() == este) {
					if (l == null) {
						l = new ArrayList<>();
					}
					l.add(p);
				}
			}
		}
		return l == null ? List.of() : l;
	}

	/**
	 * O QUE O MUNDO PÕE das coisas 'planos' do chunk de (x0, z0), no chão 'chao' (o do mundo, ChaoDoMundo do Estacionar; o da conta nos testes), na
	 * ordem de pôr: de cada coisa, o primeiro lugar que serve (um topo só em toda a sombra, a até 1 bloco do da conta, a coluna do meio, as células
	 * livres, nada encostado nos veículos 'carros' do chunk nem nas coisas já aceitas); a de cima em cima da de baixo, se ela foi posta e a de cima
	 * assenta (senão, num lugar dela); a de cima vem ANTES da de baixo (as células que as duas dividem, as do teto da de baixo, ficam com a de cima,
	 * de altura cheia). Depois, as peças soltas de cada carcaça (o JuntoDosCarros, no mesmo chão) e a roda caída da carroça, só neste chunk.
	 */
	public static List<Posto> noChunk(List<Plano> planos, List<Carro> carros, int x0, int z0, JuntoDosCarros.Chao chao) {
		if (planos.isEmpty()) {
			return List.of();
		}
		Set<Long> ocupadas = new HashSet<>();
		List<JuntoDosCarros.Retangulo> retangulos = new ArrayList<>();
		for (Carro v : carros) {
			if (v.x() < x0 - 12 || v.x() > x0 + 28 || v.z() < z0 - 12 || v.z() > z0 + 28) {
				continue;
			}
			retangulos.add(JuntoDosCarros.Retangulo.de(v));
			for (Pegada.Celula cel : Pegada.celulas(v)) {
				ocupadas.add(JuntoDosCarros.chave(cel.x(), cel.y(), cel.z()));
			}
		}
		List<Posto> postos = new ArrayList<>();
		Map<Integer, Carro> postas = new HashMap<>();
		Map<Integer, Set<Long>> celulasDe = new HashMap<>();
		List<Carro> comPecas = new ArrayList<>();
		List<Carro> veiculos = new ArrayList<>(carros);
		List<JuntoDosCarros.Solta> rodas = new ArrayList<>();
		for (Plano p : planos) {
			Carro posta = null;
			int sobre = -1;
			if (p.jeito() == Jeito.DE_CIMA && postas.containsKey(p.base())) {
				Carro a = postas.get(p.base());
				Carro b = empilhada(p, a);
				if (b != null && cabeEmCima(b, a, celulasDe.get(p.base()), x0, z0, chao, ocupadas, retangulos)) {
					posta = b;
					sobre = p.base();
				}
			}
			for (int i = 0; posta == null && i < p.lugares().size(); i++) {
				posta = noMundo(p.lugares().get(i), p.afunda(), x0, z0, chao, ocupadas, retangulos);
			}
			if (posta == null) {
				continue;
			}
			Set<Long> minhas = new HashSet<>();
			for (Pegada.Celula cel : Pegada.celulas(posta)) {
				minhas.add(JuntoDosCarros.chave(cel.x(), cel.y(), cel.z()));
			}
			ocupadas.addAll(minhas);
			celulasDe.put(p.indice(), minhas);
			retangulos.add(JuntoDosCarros.Retangulo.de(posta));
			postas.put(p.indice(), posta);
			veiculos.add(posta);
			String cena = cena(p, posta, sobre >= 0);
			Posto posto = new Posto(posta, p.pose(), cena);
			if (sobre >= 0) {
				// a de cima antes da de baixo (a célula do teto da de baixo fica com a de cima)
				Carro a = postas.get(sobre);
				int k = 0;
				while (k < postos.size() && postos.get(k).carro() != a) {
					k++;
				}
				postos.add(k, posto);
				// as peças da de cima, no chão da de baixo
				comPecas.add(posta.comChao(a.chao()));
			} else {
				postos.add(posto);
				if (p.jeito() != Jeito.CARROCA) {
					comPecas.add(posta);
				}
			}
			if (p.jeito() == Jeito.CARROCA) {
				JuntoDosCarros.Solta roda = rodaCaida(posta);
				if (roda != null) {
					rodas.add(roda);
				}
			}
		}
		// as peças soltas das carcaças e a roda da carroça: o JuntoDosCarros no mesmo chão (só os lugares deste chunk; nada em cima das coisas); a
		// porta caída com mais lugares em volta, no chão do lixão (maisLugares)
		List<JuntoDosCarros.Solta> soltas = new ArrayList<>();
		for (Carro c : comPecas) {
			for (JuntoDosCarros.Solta s : JuntoDosCarros.doCarro(c)) {
				soltas.add(s.primeiro().tipo() == TipoDeCarro.PECA_PORTA_DE_CARRO ? maisLugares(s, c, x0, z0, chao) : s);
			}
		}
		soltas.addAll(rodas);
		for (Carro p : JuntoDosCarros.noChunk(soltas, veiculos, x0, z0, chao)) {
			postos.add(new Posto(p, Mecanismo.REPOUSO, "peca_do_lixao"));
		}
		return postos;
	}

	/** Os lugares a mais da porta caída: {o lado (1 o dela, -1 o outro), o quanto ao longo do carro (a fração do comprido, do meio), o vão}. */
	private static final double[][] MAIS_DA_PORTA = {{1, 0, 0.15}, {1, 0.25, 0.15}, {1, -0.25, 0.15}, {1, 0, 0.6}, {1, 0.3, 0.6}, {1, -0.3, 0.6},
		{1, 0, 1.1}, {1, 0.15, 1.6}, {-1, 0, 0.15}, {-1, 0.25, 0.6}, {-1, -0.25, 0.6}};

	/**
	 * A PORTA CAÍDA da carcaça 'c' com mais lugares (a peça do JuntoDosCarros é a mesma: o sorteio dela, a cor, o rumo, a semente): os lugares dela
	 * deste chunk (o de outro chunk faria o JuntoDosCarros parar ali, sem tentar os daqui) e, depois, os de MAIS_DA_PORTA, do lado dela primeiro, cada
	 * um no chão do mundo da coluna do meio dele (o lixão sobe e desce em volta da carcaça; a pista dos lugares de antes é plana): o JuntoDosCarros
	 * confere o topo único da sombra, as células e os encostos.
	 */
	static JuntoDosCarros.Solta maisLugares(JuntoDosCarros.Solta s, Carro c, int x0, int z0, JuntoDosCarros.Chao chao) {
		long este = JuntoDosCarros.chunk(x0, z0);
		List<Carro> lugares = new ArrayList<>();
		for (Carro p : s.lugares()) {
			if (JuntoDosCarros.chunk(JuntoDosCarros.Retangulo.de(p)) == este) {
				lugares.add(p);
			}
		}
		Carro porta = s.primeiro();
		JuntoDosCarros.Retangulo k = JuntoDosCarros.Retangulo.de(c);
		int lado = (porta.x() - k.cx()) * k.dx() + (porta.z() - k.cz()) * k.dz() >= 0 ? 1 : -1;
		double comprido = k.a1() - k.a0();
		double meio = (k.a0() + k.a1()) / 2;
		List<Carro> mais = new ArrayList<>();
		for (double[] m : MAIS_DA_PORTA) {
			mais.add(aoLado(c, porta, (int) m[0] * lado, meio + m[1] * comprido, m[2]));
		}
		// nas pontas (a clareira da 4R tem mais folga ao comprido do carro que de lado): a porta atravessada na frente e atrás
		for (double[] m : PONTAS_DA_PORTA) {
			mais.add(naPonta(c, porta.comGiro(porta.rumo() + 90, porta.inclinacao(), porta.rolagem()), (int) m[0], m[1] * lado, m[2]));
		}
		for (Carro p : mais) {
			double topo = chao.topo(p.mestreX(), p.mestreZ(), c.chao());
			if (Double.isNaN(topo) || JuntoDosCarros.chunk(JuntoDosCarros.Retangulo.de(p)) != este) {
				continue;
			}
			lugares.add(p.comChao(topo));
		}
		return lugares.isEmpty() ? s : new JuntoDosCarros.Solta(List.copyOf(lugares));
	}

	/** Os lugares da porta nas pontas: {a ponta (1 a frente, -1 a traseira), o desvio de lado (blocos, para o lado dela), o vão}. */
	private static final double[][] PONTAS_DA_PORTA = {{-1, 0.2, 0.15}, {1, 0.2, 0.15}, {-1, -0.2, 0.5}, {1, -0.2, 0.5}};

	/**
	 * A peça 'p' na ponta 'sinal' (1 a frente do veículo 'c', -1 a traseira), 'lat' blocos para a direita dele e 'vao' blocos FORA da sombra dele
	 * (o retângulo dos dois, como o aoLado), com a coluna do meio.
	 */
	static Carro naPonta(Carro c, Carro p, int sinal, double lat, double vao) {
		JuntoDosCarros.Retangulo k = JuntoDosCarros.Retangulo.de(c);
		double ponta = sinal > 0 ? k.a1() : k.a0();
		Carro q = p.comLugar(k.cx() + k.dx() * lat, k.cz() + k.dz() * lat, p.chao());
		JuntoDosCarros.Retangulo kp = JuntoDosCarros.Retangulo.de(q);
		double meia = 0;
		for (double[] canto : kp.cantos()) {
			meia = Math.max(meia, Math.abs((canto[0] - q.x()) * k.fx() + (canto[1] - q.z()) * k.fz()));
		}
		double a = ponta + sinal * (meia + vao);
		return JuntoDosCarros.comMeio(q.comLugar(q.x() + k.fx() * a, q.z() + k.fz() * a, q.chao()));
	}

	/** A cena da coisa posta (o nome da câmera e do teste). */
	private static String cena(Plano p, Carro c, boolean empilhada) {
		if (p.jeito() == Jeito.CARROCA) {
			return c.extras() == 0 ? "carroca_sem_roda_vazia" : "carroca_sem_roda";
		}
		String jeito = c.capotado() ? "capotada" : c.deRodas() ? "de_rodas" : "de_lado";
		return empilhada ? "carcaca_em_cima" : "carcaca_" + jeito;
	}

	/**
	 * O lugar 'p' no chão do mundo, ou null: a sombra inteira (com a folga) no chunk, um topo só em todas as colunas que ela toca, a até 1 bloco do da
	 * conta (o da cratera, o do galho e o de cima da árvore ficam de fora), o veículo 'afunda' abaixo dele (a carroça), a coluna do meio, as células
	 * do chunk, livres no mundo e fora das 'ocupadas', e nenhum encosto (com a folga) nos 'retangulos'.
	 */
	static Carro noMundo(Carro p, double afunda, int x0, int z0, JuntoDosCarros.Chao chao, Set<Long> ocupadas, List<JuntoDosCarros.Retangulo> retangulos) {
		JuntoDosCarros.Retangulo k = JuntoDosCarros.Retangulo.de(p);
		double[] caixa = k.limites(JuntoDosCarros.FOLGA);
		int bx0 = (int) Math.floor(caixa[0]);
		int bz0 = (int) Math.floor(caixa[1]);
		int bx1 = (int) Math.floor(caixa[2]);
		int bz1 = (int) Math.floor(caixa[3]);
		if (bx0 < x0 || bz0 < z0 || bx1 > x0 + 15 || bz1 > z0 + 15) {
			return null;
		}
		double perto = p.chao() + afunda;
		double topo = Double.NaN;
		for (int bx = bx0; bx <= bx1; bx++) {
			for (int bz = bz0; bz <= bz1; bz++) {
				if (!k.tocaColuna(bx, bz, JuntoDosCarros.FOLGA)) {
					continue;
				}
				double h = chao.topo(bx, bz, perto);
				if (Double.isNaN(h) || !Double.isNaN(topo) && Math.abs(h - topo) > 1e-6) {
					return null;
				}
				topo = h;
			}
		}
		if (Double.isNaN(topo) || Math.abs(topo - perto) > 1 + 1e-9) {
			return null;
		}
		Carro q = p.comChao(topo - afunda);
		if (!Pegada.temMeio(q)) {
			return null;
		}
		for (Pegada.Celula cel : Pegada.celulas(q)) {
			if (cel.x() < x0 || cel.x() > x0 + 15 || cel.z() < z0 || cel.z() > z0 + 15 || ocupadas.contains(JuntoDosCarros.chave(cel.x(), cel.y(), cel.z()))
					|| !chao.livre(cel.x(), cel.y(), cel.z())) {
				return null;
			}
		}
		JuntoDosCarros.Retangulo kq = JuntoDosCarros.Retangulo.de(q);
		for (JuntoDosCarros.Retangulo o : retangulos) {
			if (kq.encosta(o, JuntoDosCarros.FOLGA)) {
				return null;
			}
		}
		return q;
	}

	// ============================================================================================== a pilha
	/** O desvio de lado (blocos, para cada lado) e o giro (graus) da de cima: as duas beiras do teto em V (a ±13 px) debaixo dela (±14 px). */
	static final double DESVIO_DA_PILHA = 0.5 / 16;
	static final double GIRO_DA_PILHA = 8;

	/**
	 * A de cima do plano 'p' deitada no teto afundado da de baixo 'a' (a conta: a pose da de cima, sem o mundo), ou null (a de baixo capotada, de
	 * lado ou sem o teto da tabela). O meio da de cima no trecho da chapa (a MARGEM_DO_TETO das pontas, até DESVIO_DA_PILHA de lado), o rumo a até
	 * GIRO_DA_PILHA graus do da de baixo (ou do contrário): as duas beiras do V ficam debaixo dela perto do meio (o meio dela dentro do apoio),
	 * o fundo dela a VAO_DA_PILHA da chapa.
	 */
	static Carro empilhada(Plano p, Carro a) {
		double[] teto = TETO_AFUNDADO.get(a.tipo());
		if (teto == null || !a.deRodas() || Math.abs(a.rolagem()) > 1e-3 || Math.abs(a.inclinacao()) > 1e-3) {
			return null;
		}
		Carro molde = p.molde();
		SplittableRandom q = new SplittableRandom(Povoados.mistura(molde.semente() ^ SAL_DA_PILHA));
		// o meio da de cima a até 'folga' do meio do teto: a MARGEM_DO_TETO das pontas do teto, e as pontas dela (o trecho do para-choque,
		// PONTA_DA_PILHA) além das pontas do teto
		double centro = (teto[0] + teto[1]) / 32;
		double meiaDoTeto = (teto[1] - teto[0]) / 32;
		double folga = Math.max(0, Math.min(meiaDoTeto - MARGEM_DO_TETO, molde.tipo().comprimento / 32.0 - PONTA_DA_PILHA - meiaDoTeto));
		double dz = centro + (q.nextDouble() * 2 - 1) * folga;
		double dx = (q.nextDouble() * 2 - 1) * DESVIO_DA_PILHA;
		boolean contrario = q.nextBoolean();
		float giro = (float) ((q.nextDouble() * 2 - 1) * GIRO_DA_PILHA);
		// o ponto do teto no mundo: a pose da de baixo (de rodas, sem inclinação), o meio dela no chão
		double[] w = Postura.matriz(a).noMundo(dx, 0, dz);
		double chao = a.chao() + (teto[2] - a.tipo().fundo(a.rodas())) / 16 + VAO_DA_PILHA;
		float rumo = a.rumo() + (contrario ? 180 : 0) + giro;
		return new Carro(molde.tipo(), a.x() + w[0], a.z() + w[2], chao, rumo, 0, 0, Postura.Apoio.CHAO, molde.cor(), molde.cor2(), molde.ferrugem(),
				molde.vidro(), molde.rodas(), molde.portaAberta(), molde.portaFaltando(), molde.amassado(), molde.extras(), 0, molde.semente());
	}

	/**
	 * A de cima 'b' cabe em cima da de baixo 'a' no mundo? A sombra inteira no chunk, a coluna do meio, as células do chunk livres no mundo (ou as da
	 * de baixo, que ela divide no teto), fora das ocupadas de outras coisas, e nenhum encosto nos retângulos de outras coisas (o da de baixo pode).
	 */
	static boolean cabeEmCima(Carro b, Carro a, Set<Long> daDeBaixo, int x0, int z0, JuntoDosCarros.Chao chao, Set<Long> ocupadas,
			List<JuntoDosCarros.Retangulo> retangulos) {
		JuntoDosCarros.Retangulo kb = JuntoDosCarros.Retangulo.de(b);
		double[] caixa = kb.limites(JuntoDosCarros.FOLGA);
		if (Math.floor(caixa[0]) < x0 || Math.floor(caixa[1]) < z0 || Math.floor(caixa[2]) > x0 + 15 || Math.floor(caixa[3]) > z0 + 15 || !Pegada.temMeio(b)) {
			return false;
		}
		for (Pegada.Celula cel : Pegada.celulas(b)) {
			long ch = JuntoDosCarros.chave(cel.x(), cel.y(), cel.z());
			if (cel.x() < x0 || cel.x() > x0 + 15 || cel.z() < z0 || cel.z() > z0 + 15) {
				return false;
			}
			if (daDeBaixo != null && daDeBaixo.contains(ch)) {
				continue;
			}
			if (ocupadas.contains(ch) || !chao.livre(cel.x(), cel.y(), cel.z())) {
				return false;
			}
		}
		JuntoDosCarros.Retangulo ka = JuntoDosCarros.Retangulo.de(a);
		for (JuntoDosCarros.Retangulo o : retangulos) {
			if (o.equals(ka)) {
				continue;
			}
			if (kb.encosta(o, JuntoDosCarros.FOLGA)) {
				return false;
			}
		}
		return true;
	}

	// ============================================================================================== a roda caída da carroça
	/** A distância (blocos) da beira esquerda da sombra da carroça à roda caída, e o deslocamento dela ao longo da carroça, de cada lugar. */
	private static final double[][] LUGARES_DA_RODA = {{0.2, 0}, {0.12, -0.4}, {0.12, 0.5}, {0.5, 0.2}, {0.1, 0.9}, {0.35, -0.9}};
	/** O eixo da carroça no modelo (px; o .bbmodel: z 7, atrás do meio): ao longo da frente, -7/16 de bloco. */
	private static final double EIXO_DA_CARROCA = -7 / 16.0;

	/**
	 * A RODA CAÍDA da carroça sem roda posta 'c' (RODA_CAIDA delas; senão null, a roda sumida): a peça da roda de carro (a da carroça) deitada no
	 * chão do lado esquerdo, o da roda que falta, perto do eixo, fora da sombra dela (a tombada é mais larga do lado que desce); o lugar sorteado e
	 * as reservas (o JuntoDosCarros põe o primeiro que serve).
	 */
	static JuntoDosCarros.Solta rodaCaida(Carro c) {
		SplittableRandom q = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL_DA_CARROCA ^ 0x52L));
		boolean caida = q.nextDouble() < RODA_CAIDA;
		int rodas = q.nextDouble() < 0.5 ? 1 : 0;
		float rumo = (float) (q.nextDouble() * 360);
		float rolagem = q.nextBoolean() ? 90 : -90;
		double longe = q.nextDouble() * 0.3;
		long s = q.nextLong();
		if (!caida) {
			return null;
		}
		List<Carro> lugares = new ArrayList<>();
		for (double[] l : LUGARES_DA_RODA) {
			Carro roda = new Carro(TipoDeCarro.PECA_RODA_DE_CARRO, 0, 0, c.chao() + AFUNDA, rumo, 0, rolagem, Postura.Apoio.CHAO, 0, -1,
					Math.max(2, c.ferrugem()), 0, rodas, -1, -1, 0, 0, 0, s);
			lugares.add(aoLado(c, roda, -1, EIXO_DA_CARROCA + l[1], l[0] + longe));
		}
		return new JuntoDosCarros.Solta(List.copyOf(lugares));
	}

	/**
	 * A peça 'p' do lado 'lado' (1 a direita do veículo 'c', a do +x do modelo; -1 a esquerda), a 'ao' blocos ao longo dele (a frente, +) e 'vao'
	 * blocos FORA da sombra dele: a sombra da peça começa na beira da sombra do veículo mais o vão (o retângulo dos dois, como o JuntoDosCarros), com a
	 * coluna do meio (JuntoDosCarros.comMeio).
	 */
	static Carro aoLado(Carro c, Carro p, int lado, double ao, double vao) {
		JuntoDosCarros.Retangulo k = JuntoDosCarros.Retangulo.de(c);
		double beira = lado > 0 ? k.b1() : k.b0();
		Carro q = p.comLugar(k.cx() + k.fx() * ao, k.cz() + k.fz() * ao, p.chao());
		JuntoDosCarros.Retangulo kp = JuntoDosCarros.Retangulo.de(q);
		// a meia largura da peça na direção do lado do veículo (o retângulo dela projetado na direita dele)
		double meia = 0;
		for (double[] canto : kp.cantos()) {
			meia = Math.max(meia, Math.abs((canto[0] - q.x()) * k.dx() + (canto[1] - q.z()) * k.dz()));
		}
		double lat = beira + lado * (meia + vao);
		return JuntoDosCarros.comMeio(q.comLugar(q.x() + k.dx() * lat, q.z() + k.dz() * lat, q.chao()));
	}

	// ============================================================================================== os planos (a conta)
	/** As coisas do lixão 'l' (as carcaças e a carroça), sorteadas uma vez e guardadas (Get, calcular fora, putIfAbsent). */
	public static List<Plano> planos(Rodovias r, Lixao4R.Lixao l) {
		List<Plano> p = PLANOS.get(l.semente());
		if (p != null) {
			return p;
		}
		List<Plano> novos = planejar(r.greide(), l);
		if (PLANOS.size() > 512) {
			PLANOS.clear();
		}
		List<Plano> antes = PLANOS.putIfAbsent(l.semente(), novos);
		return antes != null ? antes : novos;
	}

	/** Os planos, sem guardar (a conta de cada lixão). */
	static List<Plano> planejar(Greide g, Lixao4R.Lixao l) {
		Conta conta = new Conta(g, l);
		List<Plano> planos = new ArrayList<>();
		SplittableRandom q = new SplittableRandom(Povoados.mistura(l.semente() ^ SAL_DAS_CARCACAS));
		boolean comCarcacas = q.nextDouble() < CARCACAS;
		double un = q.nextDouble();
		int n = un < TRES ? 3 : un < TRES + DUAS ? 2 : 1;
		SplittableRandom qp = new SplittableRandom(Povoados.mistura(l.semente() ^ SAL_DA_PILHA));
		boolean empilhada = n >= 2 && qp.nextDouble() < EMPILHADA;
		if (comCarcacas) {
			long dono0 = Long.MIN_VALUE;
			for (int k = 0; k < n; k++) {
				SplittableRandom qk = new SplittableRandom(Povoados.mistura(l.semente() ^ SAL_DAS_CARCACAS ^ (k + 1) * 0x9E37_79B9_7F4A_7C15L));
				boolean base = empilhada && k == 0;
				boolean deCima = empilhada && k == 1;
				Carro molde = carcaca(qk, base, deCima);
				// O LUGAR SE ACHA COM A CARCAÇA DE RODAS e a pose dela (capotada, de lado) entra depois, no mesmo lugar (a lição da variante que procura
				// o lugar: a de lado, mais estreita, cabe em mais lugares e sairia mais do que o sorteio)
				Carro deRodas = molde.rolagem() == 0 ? molde : molde.comGiro(0, 0, 0);
				SplittableRandom ql = new SplittableRandom(Povoados.mistura(l.semente() ^ SAL_DOS_LUGARES ^ (k + 1) * 0xC2B2_AE3D_27D4_EB4FL));
				long dono;
				List<Carro> lugares;
				if (k == 0 || deCima) {
					// a 1ª: a clareira da carcaça que a 4R deixa (o chão do bioma, sem monte nem nada em cima), o carro ao comprido dela (os 7 de x);
					// a de cima: no chunk da de baixo (em cima dela, se ela for posta e a de cima assentar; senão, num lugar daqui). Depois, os
					// lugares do resto do chunk dono, na conta
					Lugares na = k == 0 ? lugaresNaClareira(conta, deRodas, ql) : new Lugares(dono0, List.of());
					dono = na.dono();
					lugares = new ArrayList<>(na.lugares());
					dono0 = k == 0 ? dono : dono0;
					lugares.addAll(noChunkDono(conta, deRodas, dono, ql, 0, LUGARES - lugares.size()));
				} else {
					dono = Long.MIN_VALUE;
					lugares = new ArrayList<>();
					for (int tenta = 0; tenta < 3 && lugares.isEmpty(); tenta++) {
						dono = chunkDaMancha(l, ql);
						lugares = new ArrayList<>(noChunkDono(conta, deRodas, dono, ql, 0, LUGARES));
					}
				}
				if (molde.rolagem() != 0) {
					List<Carro> naPose = new ArrayList<>();
					for (Carro c : lugares) {
						Carro v = conta.cabe(c.comGiro(c.rumo(), molde.inclinacao(), molde.rolagem()), dono, 0);
						if (v != null) {
							naPose.add(v);
						}
					}
					lugares = naPose;
				}
				if (dono == Long.MIN_VALUE || lugares.isEmpty() && !deCima) {
					continue;
				}
				planos.add(new Plano(l, k, deCima ? Jeito.DE_CIMA : Jeito.CARCACA, molde, Mecanismo.REPOUSO, dono, List.copyOf(lugares), deCima ? 0 : -1,
						0));
			}
		}
		// a carroça sem roda
		SplittableRandom qc = new SplittableRandom(Povoados.mistura(l.semente() ^ SAL_DA_CARROCA));
		if (qc.nextDouble() < CARROCA) {
			Carro molde = carroca(qc);
			Mecanismo pose = Mecanismo.daBase9(new Mecanismo.Base9(0, JUNTA, 0, 0, 0, 0, 0, 1));
			SplittableRandom ql = new SplittableRandom(Povoados.mistura(l.semente() ^ SAL_DOS_LUGARES ^ 0xCA77_0CA0L));
			long dono = Long.MIN_VALUE;
			List<Carro> lugares = List.of();
			for (int tenta = 0; tenta < 3 && lugares.isEmpty(); tenta++) {
				dono = chunkDaMancha(l, ql);
				lugares = noChunkDono(conta, molde, dono, ql, AFUNDA, LUGARES);
			}
			if (dono != Long.MIN_VALUE && !lugares.isEmpty()) {
				planos.add(new Plano(l, 9, Jeito.CARROCA, molde, pose, dono, List.copyOf(lugares), -1, AFUNDA));
			}
		}
		return List.copyOf(planos);
	}

	/** O chunk dono de uma coisa e os lugares dela (todos nele). */
	record Lugares(long dono, List<Carro> lugares) {
	}

	/**
	 * Os lugares da 1ª carcaça na CLAREIRA da 4R (a coluna (carcacaX, carcacaZ) e de -3 a +3 em x, de -2 a +2 em z: o chão do bioma sem monte nem
	 * nada em cima): o meio dela e os deslocamentos, o carro ao comprido de x (o rumo 90 ou 270, até 10 graus torto) e, depois, de z; o dono é o
	 * chunk do primeiro que cabe inteiro num chunk na conta, e só ficam os desse chunk (sem nenhum, o chunk da coluna da clareira).
	 */
	static Lugares lugaresNaClareira(Conta conta, Carro molde, SplittableRandom q) {
		Lixao4R.Lixao l = conta.lixao;
		double cx = l.carcacaX() + 0.5;
		double cz = l.carcacaZ() + 0.5;
		float rx = (q.nextBoolean() ? 90 : 270) + (float) ((q.nextDouble() - 0.5) * 20);
		float rz = (q.nextBoolean() ? 0 : 180) + (float) ((q.nextDouble() - 0.5) * 20);
		double[][] desvios = {{0, 0}, {0.5, 0}, {-0.5, 0}, {0, 0.4}, {0, -0.4}, {1, 0}, {-1, 0}, {0.5, 0.4}, {-0.5, -0.4}, {1.5, 0}, {-1.5, 0}, {1, -0.4},
			{-1, 0.4}};
		long dono = Long.MIN_VALUE;
		List<Carro> lugares = new ArrayList<>();
		for (float rumo : new float[] {rx, rz}) {
			for (double[] d : desvios) {
				Carro c = molde.comLugar(cx + d[0], cz + d[1], 0).comGiro(rumo, molde.inclinacao(), molde.rolagem());
				long ch = JuntoDosCarros.chunk(JuntoDosCarros.Retangulo.de(c));
				if (ch == JuntoDosCarros.FORA || dono != Long.MIN_VALUE && ch != dono) {
					continue;
				}
				Carro naConta = conta.cabe(c, ch, 0);
				if (naConta == null) {
					continue;
				}
				dono = ch;
				lugares.add(naConta);
			}
		}
		if (dono == Long.MIN_VALUE) {
			dono = JuntoDosCarros.chunk(Math.floorDiv(l.carcacaX(), 16) * 16, Math.floorDiv(l.carcacaZ(), 16) * 16);
		}
		return new Lugares(dono, List.copyOf(lugares));
	}

	/** O chunk de uma coluna sorteada da mancha do lixão (até 64 tentativas no retângulo dele), ou Long.MIN_VALUE. */
	static long chunkDaMancha(Lixao4R.Lixao l, SplittableRandom q) {
		for (int i = 0; i < 64; i++) {
			int x = l.x0() + q.nextInt(l.x1() - l.x0() + 1);
			int z = l.z0() + q.nextInt(l.z1() - l.z0() + 1);
			if (l.dentro(x, z)) {
				return JuntoDosCarros.chunk(Math.floorDiv(x, 16) * 16, Math.floorDiv(z, 16) * 16);
			}
		}
		return Long.MIN_VALUE;
	}

	/**
	 * Até 'quantos' lugares do molde no chunk 'dono', nas colunas da mancha dele (embaralhadas, um rumo sorteado cada), os que cabem na conta (a
	 * sombra inteira no chunk, um topo só, nada que não saia em cima: Conta.cabe), na ordem.
	 */
	static List<Carro> noChunkDono(Conta conta, Carro molde, long dono, SplittableRandom q, double afunda, int quantos) {
		Lixao4R.Lixao l = conta.lixao;
		int x0 = (int) (dono >> 32) * 16;
		int z0 = (int) dono * 16;
		List<int[]> colunas = new ArrayList<>();
		for (int x = Math.max(x0, l.x0()); x <= Math.min(x0 + 15, l.x1()); x++) {
			for (int z = Math.max(z0, l.z0()); z <= Math.min(z0 + 15, l.z1()); z++) {
				if (l.dentro(x, z)) {
					colunas.add(new int[] {x, z});
				}
			}
		}
		// o embaralhado de Fisher-Yates pelo sorteio dos lugares
		for (int i = colunas.size() - 1; i > 0; i--) {
			int j = q.nextInt(i + 1);
			int[] t = colunas.get(i);
			colunas.set(i, colunas.get(j));
			colunas.set(j, t);
		}
		List<Carro> l2 = new ArrayList<>();
		for (int[] c : colunas) {
			if (l2.size() >= quantos) {
				break;
			}
			float rumo = (float) (q.nextDouble() * 360);
			double dx = q.nextDouble();
			double dz = q.nextDouble();
			Carro v = molde.comLugar(c[0] + dx, c[1] + dz, 0).comGiro(rumo, molde.inclinacao(), molde.rolagem());
			Carro naConta = conta.cabe(v, dono, afunda);
			if (naConta != null) {
				l2.add(naConta);
			}
		}
		return l2;
	}

	/**
	 * O MOLDE DA CARCAÇA (sem o lugar): o tipo, a pose (de rodas; capotada ou de lado, só as soltas), o carro despido (sem as rodas, sem uma porta,
	 * a outra ou o porta-malas às vezes aberto, os vidros estourados ou trincados, a ferrugem forte), a pintura desbotada, os amassados de carro
	 * largado e os coerentes (Amassado.daPostura, Amassado.coerente). 'base': a de baixo da pilha (o hatch ou o sedã, o teto AFUNDADO, nada aberto
	 * para cima); 'deCima': a de cima (de rodas). Todos os dados tirados na mesma ordem.
	 */
	static Carro carcaca(SplittableRandom q, boolean base, boolean deCima) {
		double ut = q.nextDouble();
		double up = q.nextDouble();
		double uv = q.nextDouble();
		double ux = q.nextDouble();
		double uab = q.nextDouble();
		boolean esquerda = q.nextBoolean();
		float torto = (float) ((q.nextDouble() - 0.5) * 8);
		boolean ladoDireito = q.nextBoolean();
		TipoDeCarro t = ut < 0.45 ? TipoDeCarro.HATCH : ut < 0.80 ? TipoDeCarro.SEDA : TipoDeCarro.PICAPE;
		if (base && t == TipoDeCarro.PICAPE) {
			// a picape tem o teto curto (só a cabine): a de baixo da pilha é o hatch ou o sedã
			t = ut < 0.9 ? TipoDeCarro.HATCH : TipoDeCarro.SEDA;
		}
		float rolagem = 0;
		if (!base && !deCima) {
			rolagem = up < CAPOTADA ? 180 + torto : up < CAPOTADA + DE_LADO ? (ladoDireito ? 1 : -1) * (90 + torto) : 0;
		}
		int cor = desbotar(Pinturas.civil(q, t == TipoDeCarro.PICAPE ? 1.5 : 1, 1), q);
		int vidro = uv < 0.75 ? 2 : 1;
		int faltando = ux < 0.85 ? esquerda ? 0 : 1 : -1;
		if (faltando >= 0 && (t.portas >> faltando & 1) == 0) {
			faltando = -1;
		}
		int aberta = -1;
		if (uab < 0.25) {
			aberta = faltando >= 0 ? 1 - faltando : esquerda ? 1 : 0;
		} else if (uab < 0.45 && !base) {
			aberta = 2;
		}
		if (aberta >= 0 && (t.portas >> aberta & 1) == 0) {
			aberta = -1;
		}
		int amassado = amassado(q, base);
		if (rolagem != 0) {
			amassado = Amassado.daPostura(amassado, rolagem, Postura.Apoio.CHAO, q);
		}
		long semente = q.nextLong();
		Carro c = new Carro(t, 0, 0, 0, 0, 0, rolagem, Postura.Apoio.CHAO, cor, -1, 3, vidro, 2, aberta, faltando, amassado, 0, 0, semente);
		c = Amassado.coerente(c, q);
		if (base && Amassado.forma(c.amassado(), Amassado.Zona.TETO) != Amassado.AFUNDADO) {
			c = c.comAmassado(Amassado.com(c.amassado(), Amassado.Zona.TETO, Amassado.AFUNDADO));
		}
		return c;
	}

	/**
	 * Os amassados da carcaça (proposta do agente: o carro largado, batido antes e depois): a frente (a parede 40%, o poste 20%), a traseira (a parede
	 * 55%), cada lado (raspado 30%, leve 10%, pesado 10%) e o teto (leve 25%, torto 10%; AFUNDADO na de baixo da pilha). Na frente e na traseira, só
	 * as formas que não baixam o para-choque (o .bbmodel: na leve e nas quinas, o para-choque solto desce a 1 e a 1,5 px, abaixo do fundo do sem
	 * rodas, 3 px; a carcaça, sempre sem rodas, o enfiaria no chão ou no teto da de baixo da pilha); o teste confere no desenho.
	 */
	static int amassado(SplittableRandom q, boolean base) {
		double uf = q.nextDouble();
		double ut = q.nextDouble();
		double ue = q.nextDouble();
		double ud = q.nextDouble();
		double uteto = q.nextDouble();
		int a = 0;
		Amassado.Zona fr = Amassado.Zona.FRENTE;
		Amassado.Zona tr = Amassado.Zona.TRASEIRA;
		if (uf >= 0.40) {
			a = Amassado.com(a, fr, uf < 0.80 ? Amassado.parede(fr, q) : Amassado.POSTE);
		}
		if (ut >= 0.45) {
			a = Amassado.com(a, tr, Amassado.parede(tr, q));
		}
		Amassado.Zona[] lados = {Amassado.Zona.LADO_E, Amassado.Zona.LADO_D};
		double[] us = {ue, ud};
		for (int i = 0; i < 2; i++) {
			if (us[i] >= 0.50) {
				int f = us[i] < 0.80 ? Amassado.raspada(q) : us[i] < 0.90 ? Amassado.leve(lados[i], q) : q.nextBoolean() ? Amassado.PESADA_FRENTE : Amassado.PESADA_TRAS;
				a = Amassado.com(a, lados[i], f);
			}
		}
		Amassado.Zona teto = Amassado.Zona.TETO;
		if (base) {
			a = Amassado.com(a, teto, Amassado.AFUNDADO);
		} else if (uteto >= 0.65) {
			a = Amassado.com(a, teto, uteto < 0.90 ? Amassado.leve(teto, q) : q.nextBoolean() ? Amassado.TETO_E : Amassado.TETO_D);
		}
		return a;
	}

	/** A pintura desbotada pelo sol: a cor misturada de 30% a 50% no cinza-areia (SOL), mais ±3 por canal. */
	static int desbotar(int cor, SplittableRandom q) {
		double f = 0.30 + 0.20 * q.nextDouble();
		int r = 0;
		for (int k = 16; k >= 0; k -= 8) {
			int c = (cor >> k) & 255;
			int s = (SOL >> k) & 255;
			int v = (int) Math.round(c * (1 - f) + s * f) + q.nextInt(7) - 3;
			r = (r << 8) | Math.max(0, Math.min(255, v));
		}
		return r;
	}

	/**
	 * O MOLDE DA CARROÇA SEM RODA (sem o lugar): a de hoje (Calcada3C.carroca: a cor no tom, a madeira, a ferrugem, a carga, a semente), sem o
	 * caixote, vazia em VAZIA, a ferrugem de pelo menos 2, na pose da tombada no eixo (ROLAGEM; a JUNTA vai na base 9 do plano).
	 */
	static Carro carroca(SplittableRandom q) {
		Carro de = (Carro) Calcada3C.carroca(q)[0];
		TipoDeCarro t = TipoDeCarro.CARROCA_DE_CATADOR;
		int extras = q.nextDouble() < VAZIA ? 0 : de.extras() & ~t.bit("caixote");
		return new Carro(t, 0, 0, 0, 0, 0, ROLAGEM, Postura.Apoio.CHAO, de.cor(), de.cor2(), Math.max(2, de.ferrugem()), 2, 0, -1, -1, 0, extras, 0,
				de.semente());
	}

	// ============================================================================================== a conta do lixão
	/**
	 * O CHÃO DA CONTA do lixão (o que a 4R constrói, pela conta dela: o Lixao4R.coluna): o chão cru do greide (guardado por coluna), o monte de lixo
	 * de cada coluna (0 a 4; 0 na clareira da carcaça) e o que fica em cima (os pneus, o tambor e o fardo não deixam: o topo é NaN; o entulho e a
	 * laje o veículo toma, como no Estacionar). Fora da mancha, o chão do bioma. Os lugares se escolhem por ela; nos testes, ela faz o papel do
	 * mundo (o ChaoDoMundo): a janela da altura é a dele (de 2 abaixo a 3 acima do bloco pedido).
	 */
	public static final class Conta implements JuntoDosCarros.Chao {
		final Greide greide;
		final Lixao4R.Lixao lixao;
		private final Map<Long, Integer> cru = new HashMap<>();

		public Conta(Greide greide, Lixao4R.Lixao lixao) {
			this.greide = greide;
			this.lixao = lixao;
		}

		int cru(int x, int z) {
			return this.cru.computeIfAbsent(((long) x << 32) ^ (z & 0xFFFFFFFFL), k -> this.greide.chaoEm(x, z));
		}

		/** O y do primeiro bloco de cima livre da coluna (o topo do monte, ou do chão), sem o que fica em cima. */
		int base(int x, int z) {
			int h = monte(this.lixao, x, z);
			return this.cru(x, z) + 1 + Math.max(0, h);
		}

		/** O topo firme da coluna (blocos), ou NaN (os pneus, o tambor ou o fardo em cima). */
		public double topo(int x, int z) {
			int e = emCima(this.lixao, x, z);
			return e == PNEUS || e == TAMBOR || e == FARDO ? Double.NaN : this.base(x, z);
		}

		@Override
		public double topo(int bx, int bz, double perto) {
			double t = this.topo(bx, bz);
			int b = (int) Math.floor(perto);
			return Double.isNaN(t) || t < b - 2 || t > b + 3 ? Double.NaN : t;
		}

		@Override
		public boolean livre(int x, int y, int z) {
			int b = this.base(x, z);
			if (y < b) {
				return false;
			}
			int e = emCima(this.lixao, x, z);
			return y != b || e != PNEUS && e != TAMBOR && e != FARDO;
		}

		/**
		 * O veículo 'c' cabe na conta no chunk 'dono'? A sombra inteira (com a folga) no chunk, um topo só em todas as colunas que ela toca (o
		 * veículo desce 'afunda' dele), a coluna do meio, as células no chunk e livres. O veículo com o chão da conta, ou null.
		 */
		public Carro cabe(Carro c, long dono, double afunda) {
			JuntoDosCarros.Retangulo k = JuntoDosCarros.Retangulo.de(c);
			if (JuntoDosCarros.chunk(k) != dono) {
				return null;
			}
			double[] caixa = k.limites(JuntoDosCarros.FOLGA);
			double topo = Double.NaN;
			for (int bx = (int) Math.floor(caixa[0]); bx <= (int) Math.floor(caixa[2]); bx++) {
				for (int bz = (int) Math.floor(caixa[1]); bz <= (int) Math.floor(caixa[3]); bz++) {
					if (!k.tocaColuna(bx, bz, JuntoDosCarros.FOLGA)) {
						continue;
					}
					double h = this.topo(bx, bz);
					if (Double.isNaN(h) || !Double.isNaN(topo) && Math.abs(h - topo) > 1e-6) {
						return null;
					}
					topo = h;
				}
			}
			if (Double.isNaN(topo)) {
				return null;
			}
			Carro q = c.comChao(topo - afunda);
			if (!Pegada.temMeio(q)) {
				return null;
			}
			int x0 = (int) (dono >> 32) * 16;
			int z0 = (int) dono * 16;
			for (Pegada.Celula cel : Pegada.celulas(q)) {
				if (cel.x() < x0 || cel.x() > x0 + 15 || cel.z() < z0 || cel.z() > z0 + 15 || !this.livre(cel.x(), cel.y(), cel.z())) {
					return null;
				}
			}
			return q;
		}
	}

	static double dado(long semente, long k, long canal) {
		long h = Povoados.mistura(semente ^ SAL_DO_LIXAO ^ Povoados.mistura(k * 0x9E3779B97F4A7C15L ^ canal * 0xC2B2AE3D27D4EB4FL));
		return (h >>> 11) * 0x1.0p-53;
	}

	static double ruido(long semente, int a, int b) {
		return dado(semente, ((long) a << 32) ^ (b & 0xFFFFFFFFL), 7);
	}

	/** O quanto a coluna fica para o meio da mancha (1 no meio, 0 na beira): o Lixao4R.Lixao.meio. */
	static double meio(Lixao4R.Lixao l, int x, int z) {
		Posicao p = Povoados.posicao(l.rodovia(), x + 0.5, z + 0.5);
		double u = (p.estacao() - l.estacao()) / (l.comprimento() / 2.0);
		double v = (Math.abs(p.lado()) - (Lixao4R.DO_EIXO + l.fundo() / 2.0)) / (l.fundo() / 2.0);
		return Math.max(0, 1 - (u * u + v * v));
	}

	/** A coluna é da clareira da carcaça (o Lixao4R.coluna: de -3 a +3 em x, de -2 a +2 em z)? */
	static boolean naClareira(Lixao4R.Lixao l, int x, int z) {
		return Math.abs(x - l.carcacaX()) <= 3 && Math.abs(z - l.carcacaZ()) <= 2;
	}

	/** A altura do monte da coluna na conta da 4R (0 a 4; 0 na clareira), ou -1 fora da mancha. */
	static int monte(Lixao4R.Lixao l, int x, int z) {
		if (!l.dentro(x, z)) {
			return -1;
		}
		if (naClareira(l, x, z)) {
			return 0;
		}
		int h = (int) Math.floor(meio(l, x, z) * 4.2 * (0.55 + 0.45 * ruido(l.semente() ^ 0x77L, x / 4, z / 4)));
		return Math.max(0, Math.min(4, h));
	}

	/** O que a 4R põe em cima da coluna (NADA, PNEUS, ENTULHO, LAJE, TAMBOR, FARDO; nada fora da mancha nem na clareira). */
	static int emCima(Lixao4R.Lixao l, int x, int z) {
		if (!l.dentro(x, z) || naClareira(l, x, z)) {
			return NADA;
		}
		double u = dado(l.semente(), ((long) x << 32) ^ (z & 0xFFFFFFFFL), 8);
		return u < 0.03 ? PNEUS : u < 0.06 ? ENTULHO : u < 0.08 ? LAJE : u < 0.092 ? TAMBOR : l.grande() && u < 0.11 ? FARDO : NADA;
	}

	/** A coluna tem o chão queimado (o lixão queimado; o Lixao4R.coluna)? */
	static boolean queimado(Lixao4R.Lixao l, int x, int z) {
		return l.dentro(x, z) && l.queimado() && ruido(l.semente() ^ 0x51L, x / 3, z / 3) < 0.42;
	}

	// ============================================================================================== a busca (Busca4C2)
	/**
	 * Os alvos da coisa ("lixao_da_vila": a 1ª carcaça de cada lixão com elas; "carcacas_empilhadas": a de baixo das pilhas; "carroca_sem_roda": a
	 * carroça) dos lixões das vilas que encostam no retângulo, as vilas célula a célula (a lição da busca larga): o primeiro lugar de cada uma (o
	 * mundo põe o primeiro que serve no chão de verdade: a coisa pode cair num dos outros, no mesmo chunk).
	 */
	static void achar(Rodovias r, String coisa, int x0, int z0, int x1, int z1, List<Busca4C2.Achado> l) {
		int celula = Povoados.CELULA_VILA;
		Set<Long> vistas = new HashSet<>();
		for (int cx = Math.floorDiv(x0, celula) - 1; cx <= Math.floorDiv(x1, celula) + 1; cx++) {
			for (int cz = Math.floorDiv(z0, celula) - 1; cz <= Math.floorDiv(z1, celula) + 1; cz++) {
				Povoado v = r.povoados().noDaCelula(cx, cz);
				if (v == null || v.tipo() != Povoados.Tipo.VILA || !vistas.add(v.semente())) {
					continue;
				}
				Lixao4R.Lixao lx = Lixao4R.lixao(r, v);
				if (lx == null || lx.x1() < x0 || lx.x0() > x1 || lx.z1() < z0 || lx.z0() > z1) {
					continue;
				}
				List<Plano> planos = planos(r, lx);
				for (Plano p : planos) {
					Carro alvo = null;
					String cena = null;
					if (coisa.equals("lixao_da_vila") && p.jeito() == Jeito.CARCACA && p.indice() == 0 && !p.lugares().isEmpty()) {
						alvo = p.lugares().get(0);
						cena = "carcaca_1_de_" + quantas(planos);
					} else if (coisa.equals("carcacas_empilhadas") && p.jeito() == Jeito.DE_CIMA) {
						for (Plano b : planos) {
							if (b.indice() == p.base() && !b.lugares().isEmpty()) {
								alvo = b.lugares().get(0);
								cena = "a_de_baixo_da_pilha";
							}
						}
					} else if (coisa.equals("carroca_sem_roda") && p.jeito() == Jeito.CARROCA && !p.lugares().isEmpty()) {
						alvo = p.lugares().get(0);
						cena = alvo.extras() == 0 ? "vazia" : "carregada";
					}
					if (alvo != null) {
						l.add(new Busca4C2.Achado(new Veiculos4C.Alvo(alvo.x(), alvo.chao(), alvo.z(), alvo.rumo(), String.format(Locale.ROOT,
								"%s (%s) em (%.1f, %.1f, %.1f)", alvo.tipo().nome(), cena, alvo.x(), alvo.chao(), alvo.z())), alvo, null, null));
					}
				}
			}
		}
	}

	/** Quantas carcaças a cena planeja. */
	private static int quantas(List<Plano> planos) {
		int n = 0;
		for (Plano p : planos) {
			n += p.jeito() == Jeito.CARROCA ? 0 : 1;
		}
		return n;
	}

	// ============================================================================================== a vitrine do /dd (VitrineDa4C)
	/** Um item da vitrine: o veículo do lugar, a pose e a cena (o nome). */
	public record NaVitrine(Carro carro, Mecanismo pose, String cena) {
	}

	/** O que vai junto de cada item da vitrine (a de cima da pilha, a roda caída, a porta e a roda largadas), pelo veículo do item. */
	private static final Map<Carro, List<Posto>> DA_VITRINE = new ConcurrentHashMap<>();

	/**
	 * Os itens da vitrine do /dd veiculos4c (o devilsden_dev, VitrineDa4C), um a cada 'passo' blocos a partir de (x, z), no chão 'y', com o rumo
	 * 'rumo': o hatch despido (a porta caída e uma roda largada do lado), o sedã capotado, a picape de lado, a pilha (o sedã deitado no teto
	 * afundado do hatch), a carroça sem roda tombada no eixo com a carga (a roda caída do lado) e a vazia (a roda sumida). O que vai junto, pelo
	 * porDaVitrine.
	 */
	public static List<NaVitrine> vitrine(double x, double passo, double z, int y, float rumo) {
		List<NaVitrine> l = new ArrayList<>();
		TipoDeCarro h = TipoDeCarro.HATCH;
		TipoDeCarro s = TipoDeCarro.SEDA;
		TipoDeCarro p = TipoDeCarro.PICAPE;
		int ferrugem = 3;
		// o hatch despido: sem rodas, sem a porta da esquerda, o porta-malas aberto, sem os vidros; a porta e uma roda no chão
		int a0 = Amassado.com(Amassado.com(0, Amassado.Zona.FRENTE, Amassado.PAREDE), Amassado.Zona.LADO_E, Amassado.RASPADA);
		Carro hatch = new Carro(h, x, z, y, rumo, 0, 0, Postura.Apoio.CHAO, 0xA2675C, -1, ferrugem, 2, 2, 2, 0, a0, 0, 0, 0xD15C_A001L);
		List<Posto> doHatch = new ArrayList<>();
		doHatch.add(new Posto(aoLado(hatch, peca(TipoDeCarro.PECA_PORTA_DE_CARRO, hatch, rumo + 25, 0, hatch.cor()), -1, 0.3, 0.35), Mecanismo.REPOUSO,
				"a porta"));
		doHatch.add(new Posto(aoLado(hatch, peca(TipoDeCarro.PECA_RODA_DE_CARRO, hatch, rumo + 60, 90, 0), 1, -0.9, 0.25), Mecanismo.REPOUSO, "a roda"));
		DA_VITRINE.put(hatch, List.copyOf(doHatch));
		l.add(new NaVitrine(hatch, Mecanismo.REPOUSO, "carcaça do hatch: sem rodas, sem a porta da esquerda (caída do lado), o porta-malas aberto, sem os "
				+ "vidros, a ferrugem forte, desbotado"));
		// o sedã capotado: o teto afundado, os vidros estourados
		int a1 = Amassado.com(Amassado.com(0, Amassado.Zona.TETO, Amassado.AFUNDADO), Amassado.Zona.LADO_D, Amassado.RASPADA);
		l.add(new NaVitrine(new Carro(s, x + passo, z, y, rumo, 0, 180, Postura.Apoio.CHAO, 0xA9AAA6, -1, ferrugem, 2, 2, -1, 1, a1, 0, 0, 0xD15C_A002L),
				Mecanismo.REPOUSO, "carcaça do sedã capotada, sem rodas, o teto afundado"));
		// a picape de lado
		int a2 = Amassado.com(Amassado.com(0, Amassado.Zona.LADO_D, Amassado.PESADA_TRAS), Amassado.Zona.TRASEIRA, Amassado.PAREDE);
		l.add(new NaVitrine(new Carro(p, x + 2 * passo, z, y, rumo, 0, 90, Postura.Apoio.CHAO, 0xC9C5BA, -1, ferrugem, 1, 2, -1, 0, a2, 0, 0, 0xD15C_A003L),
				Mecanismo.REPOUSO, "carcaça da picape deitada de lado, sem rodas, trincada"));
		// a pilha: o hatch de baixo com o teto afundado e o sedã deitado em cima (a conta do empilhada, com um plano de mentira)
		int a3 = Amassado.com(Amassado.com(0, Amassado.Zona.TETO, Amassado.AFUNDADO), Amassado.Zona.FRENTE, Amassado.POSTE);
		Carro deBaixo = new Carro(h, x + 3 * passo, z, y, rumo, 0, 0, Postura.Apoio.CHAO, 0x4F6F86, -1, ferrugem, 2, 2, -1, 1, a3, 0, 0, 0xD15C_A004L);
		int a4 = Amassado.com(0, Amassado.Zona.TRASEIRA, Amassado.PAREDE);
		Carro moldeDeCima = new Carro(s, x + 3 * passo, z, y, rumo, 0, 0, Postura.Apoio.CHAO, 0x8E6A4A, -1, ferrugem, 2, 2, -1, 0, a4, 0, 0, 0xD15C_A005L);
		Plano pilha = new Plano(null, 1, Jeito.DE_CIMA, moldeDeCima, Mecanismo.REPOUSO, 0, List.of(), 0, 0);
		Carro deCima = empilhada(pilha, deBaixo);
		if (deCima != null) {
			DA_VITRINE.put(deBaixo, List.of(new Posto(deCima, Mecanismo.REPOUSO, "a de cima")));
		}
		l.add(new NaVitrine(deBaixo, Mecanismo.REPOUSO, "a pilha: o sedã deitado no teto afundado do hatch (o meio em cima do teto, quase alinhados)"));
		// a carroça sem roda tombada no eixo: com o bag e as latinhas (a roda caída do lado) e vazia (a roda sumida)
		TipoDeCarro ca = TipoDeCarro.CARROCA_DE_CATADOR;
		Mecanismo pose = Mecanismo.daBase9(new Mecanismo.Base9(0, JUNTA, 0, 0, 0, 0, 0, 1));
		Carro cheia = new Carro(ca, x + 4 * passo, z, y - AFUNDA, rumo, 0, ROLAGEM, Postura.Apoio.CHAO, 0x4A78A2, 0x82664A, 2, 2, 0, -1, -1, 0,
				ca.bit("bag") | ca.bit("latinhas"), 0, 0xD15C_A006L);
		DA_VITRINE.put(cheia, List.of(new Posto(aoLado(cheia, peca(TipoDeCarro.PECA_RODA_DE_CARRO, cheia, rumo + 35, 90, 0), -1, EIXO_DA_CARROCA, 0.3),
				Mecanismo.REPOUSO, "a roda caída")));
		l.add(new NaVitrine(cheia, pose, "carroça sem roda tombada no eixo, com o bag e as latinhas; a roda caída do lado"));
		Carro vazia = new Carro(ca, x + 5 * passo, z, y - AFUNDA, rumo, 0, ROLAGEM, Postura.Apoio.CHAO, 0x9A3A30, 0x75583A, 3, 2, 0, -1, -1, 0, 0, 0,
				0xD15C_A007L);
		l.add(new NaVitrine(vazia, pose, "carroça sem roda tombada no eixo, vazia; a roda sumida"));
		return l;
	}

	/** Uma peça deitada da vitrine (o lugar é do aoLado), no chão do veículo 'c' (o da carroça, mais o quanto ela desceu), na ferrugem dele. */
	private static Carro peca(TipoDeCarro t, Carro c, float rumo, float rolagem, int cor) {
		double chao = c.tipo() == TipoDeCarro.CARROCA_DE_CATADOR ? c.chao() + AFUNDA : c.chao();
		return new Carro(t, c.x(), c.z(), chao, rumo, 0, rolagem, Postura.Apoio.CHAO, cor, -1, Math.max(2, c.ferrugem()), 0, 0, -1, -1, 0, 0, 0,
				c.semente() ^ 0x5EA5L);
	}

	/**
	 * O que vai junto do item 'c' da vitrine (a de cima da pilha, a roda, a porta), antes dele (o VitrineDa4C.montar o põe depois: a célula do teto
	 * da de baixo fica com a de cima, como no mundo), em todos os chunks que cada um toca.
	 */
	public static void porDaVitrine(WorldGenLevel level, Carro c, BlockPos.MutableBlockPos pos) {
		List<Posto> junto = c == null ? null : DA_VITRINE.get(c);
		if (junto == null) {
			return;
		}
		for (Posto p : junto) {
			Carro v = p.carro();
			JuntoDosCarros.Retangulo k = JuntoDosCarros.Retangulo.de(v);
			double[] caixa = k.limites(0.5);
			for (int chx = Math.floorDiv((int) Math.floor(caixa[0]), 16); chx <= Math.floorDiv((int) Math.floor(caixa[2]), 16); chx++) {
				for (int chz = Math.floorDiv((int) Math.floor(caixa[1]), 16); chz <= Math.floorDiv((int) Math.floor(caixa[3]), 16); chz++) {
					Estacionar.colocar(level, v, p.mecanismo(), chx * 16, chz * 16, pos, null);
				}
			}
		}
	}

	/** O que vai junto do item 'c' da vitrine (o teste: a de cima da pilha, a porta, as rodas), ou vazio. */
	static List<Posto> daVitrine(Carro c) {
		return DA_VITRINE.getOrDefault(c, List.of());
	}
}
