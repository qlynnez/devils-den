package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.carros.Trens.Caixa;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Onde;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Aeroportos.Medidas;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * OS VEÍCULOS DO PÁTIO DO AEROPORTO (o ajuste do M4A1, 07/10/2026; o dono: "a escada do carrinho parece ridiculamente pequena
 * em relação ao restante da imagem... Gostaria de entender melhor para ajustar isso"). Até aqui, a escada de embarque e a
 * carreta de bagagem eram blocos de 1 m ao lado da pista de 45 m; agora são veículos em escala real (1 bloco = 1 m): o caminhão
 * da ESCADA_DE_EMBARQUE (7,5 x 2,5 m, a plataforma de 2,5 a 3,8 m), o TRATOR_DE_BAGAGEM (2,75 x 1,4 m) e as CARRETAS_DE_BAGAGEM
 * (3,4 x 1,6 m), em fila de 2 a 4. Conta pura, no nível 3 (o mod Carros lê a planta do aeroporto das Ruínas; ela não lê isto):
 * <ul>
 * <li>ONDE: em cada posição de avião do pátio (PlantaDoAeroporto.lugaresDeAviao, Onde.POSICAO: o meio, o rumo do nariz e a
 * largura), em COM_EQUIPAMENTO delas ("nem toda posição"; proposta do agente). Na posição: a ESCADA em ESCADA delas, NA_PORTA
 * (de frente para o casco, a plataforma na porta 1E do avião da posição: desde o M4A2e2, a porta de verdade, abaixo; a escada erguida
 * até a soleira em ERGUIDA delas)
 * ou PARADA na beira da posição (ao longo do eixo, quase sempre abaixada); a FILA de bagagem (o trator e 2 a 4 carretas; sem o
 * trator em SEM_TRATOR) do lado direito do eixo, ao longo dele, ou na faixa de serviço junto do terminal, de través; e, sem
 * nenhuma das duas, às vezes uma carreta ou um trator SOLTO.</li>
 * <li>O ESTADO de cada um (o sorteio próprio): a pintura (Pinturas.daLogistica), a ferrugem (Pinturas.ferrugemDeServico), o vidro,
 * o pneu furado (só os aros: desce 1,5 px) ou sem as rodas, os amassados de parado (os lados do caminhão e do trator), TOMBADO de
 * lado em uma parte deles, os acessórios (o giroflex, a cabine do trator, a lona, as cortinas e as malas da carreta: três montes,
 * sete combinações).</li>
 * <li>O BLOCO DO MEIO: a coluna do meio de cada veículo tem uma célula (comMeio: o tombado desliza até meio bloco; a escada na
 * porta e o de pé na fila, que têm o lugar exato, não deslizam); sem ela, o Estacionar não tinha onde pôr o bloco que desenha.</li>
 * <li>NADA SE ENCOSTA: o retângulo de cada um (Trens.Caixa; o do caminhão da escada alargado até a frente da plataforma, que é
 * só desenho) a FOLGA dos outros, e todas as colunas debaixo dele no pátio e no chão livre (PlantaDoAeroporto.chaoLivre: fora
 * dos lotes, das ruas, das crateras, dos buracos, das dunas e da mobília: os mastros de pé e caídos, os tambores).</li>
 * </ul>
 * O M4A2 (os aviões) lê ALTURA_DA_PLATAFORMA, alturaDaPlataforma, lancaPara e frenteDaPlataforma. Os sorteios: SplittableRandom com
 * o SAL_PATIO e o SAL_VEICULO, pela semente do aeroporto (misturada; nunca a crua). Tudo é guardado pela semente do aeroporto ("get,
 * calcular fora, putIfAbsent"): a ordem dos chunks não muda nada.
 * <p>
 * OS AVIÕES (M4A2e2, 08/10/2026; o plano do M4A2, 6.4, e a crítica, 21): o NoAeroporto lê os aviões das posições (Avioes.dasPosicoes;
 * os aviões nunca leem o NoAeroporto). Onde o nariz para é a conta da planta (PlantaDoAeroporto.paradaDoNariz). A ESCADA NA PORTA vai
 * na porta 1E de verdade do avião da posição (a soleira e o lado de fora pela família dele), só na porta fechada (Avioes.Aviao.portaAberta:
 * a folha aberta e o escorregador não têm colisão) e onde a altura da soleira cabe na faixa da plataforma do caminhão (a lança de 0 a
 * LANCA_DO_LUGAR: de 2,51 a 3,79 m); o avião de escada embutida (COM_ESCADA_EMBUTIDA), o da porta aberta e o widebody (a soleira de ~4,6
 * a 5,4 m) só têm a escada parada, e a posição vazia também. Nada encosta nos aviões: a caixa com a altura
 * de cada veículo (CaixaAlta: a fila de bagagem passa debaixo da asa, nunca debaixo da fuselagem) a FOLGA das caixas das seções e das
 * peças dos aviões (a da escada na porta, a 0: a plataforma encosta na porta), e nenhuma célula dele numa célula de avião.
 */
public final class NoAeroporto {
	// ------------------------------------------------------------------- a escada (lab/veiculos/escada_de_embarque.py)
	/** O pivô da escada (atrás, no suporte do chassi) e o comprimento dela até a plataforma (blocos), o giro do arquivo (graus). */
	static final double PIVO_Y = 12 / 16.0;
	static final double PIVO_Z = 58 / 16.0;
	static final double COMPRIMENTO = 104 / 16.0;
	static final double REPOUSO = 14;
	/** O topo do piso da plataforma acima da linha da escada, e o fundo dela (o piso e o batente) à frente da ponta da escada. */
	static final double TOPO_DO_PISO = 3 / 16.0;
	static final double FUNDO_DA_PLATAFORMA = 25 / 16.0;
	/**
	 * A altura da soleira da porta de um avião de corredor único (blocos = metros: o topo do piso da plataforma com a escada
	 * erguida; proposta do agente, para o M4A2 ler).
	 */
	public static final double ALTURA_DA_PLATAFORMA = 3.4;
	/**
	 * A lança mais alta que o lugar usa (graus acima do REPOUSO; a plataforma a 3,8 m). O modelo depende dela: a haste do cilindro
	 * (da escada) fica de pé no meio do curso, e de 0 a LANCA_DO_LUGAR o pé dela fica dentro da camisa (do chassi), e o eixo
	 * entra pela boca (lab/veiculos/escada_de_embarque.py, HASTE_GIRO; o NoAeroportoTest confere).
	 */
	public static final double LANCA_DO_LUGAR = 12;
	/**
	 * As famílias de escada embutida (o plano do M4A2, 6.4: a porta de trás do turbo-hélice, a porta 1 do jato regional): só a escada
	 * parada na posição delas (proposta do agente; a família nova que tiver a escada embutida entra aqui).
	 */
	static final Set<String> COM_ESCADA_EMBUTIDA = Set.of("turboelice_regional", "jato_regional");
	/**
	 * A meia largura do casco do corredor único (blocos): a escada na porta lê a porta de verdade desde o M4A2e2; o AvioesBaseTest confere a
	 * porta 1E do jato_medio contra ela.
	 */
	static final double MEIA_FUSELAGEM = 2.0;
	/** Os deslizes da escada na porta ao longo do eixo do avião (blocos: a porta tem ~0,8 m; a plataforma ainda encosta nela). */
	static final double[] AO_LONGO_DA_PORTA = {0, 0.25, -0.25, 0.5, -0.5};

	// ---------------------------------------------------------------------------------- as cenas (proposta do agente)
	static final double COM_EQUIPAMENTO = 0.65;
	static final double ESCADA = 0.55;
	static final double NA_PORTA = 0.55;
	static final double ERGUIDA = 0.7;
	static final double FILA = 0.6;
	static final double SEM_TRATOR = 0.3;
	static final double FILA_AO_LONGO = 0.5;
	static final double SOLTO = 0.45;
	/** As chances de tombar de lado: o caminhão da escada (alto, com a escada em cima), a carreta e o trator. */
	static final double ESCADA_TOMBADA = 0.06;
	static final double CARRETA_TOMBADA = 0.10;
	static final double TRATOR_TOMBADO = 0.05;
	/** Os acessórios: o giroflex do caminhão, a cabine do trator, a lona, cada cortina e as malas da carreta. */
	static final double GIROFLEX = 0.6;
	static final double CABINE = 0.45;
	static final double LONA = 0.6;
	static final double CORTINA = 0.35;
	static final double MALAS = 0.25;
	/** A folga entre os retângulos (a do Composicoes) e o vão entre o engate e o olhal da carreta de trás. */
	static final double FOLGA = Composicoes.FOLGA;
	static final double VAO_DA_FILA = 0.45;
	/**
	 * Os deslizes que o comMeio tenta, nessa ordem ({dx, dz}, blocos): de quarto em quarto de bloco até meio, o mais perto
	 * primeiro (o veículo sem célula na coluna do meio; proposta do agente: a sonda do NoAeroportoTest acha um em todas as poses).
	 */
	static final double[][] DESLIZES = deslizes();

	static final long SAL_PATIO = 0xCA77_0010L;
	static final long SAL_VEICULO = 0xCA77_0011L;

	private static final Map<Long, List<NoPatio>> GUARDADOS = new ConcurrentHashMap<>();

	/** O que aconteceu ali: a escada na porta (de frente para o eixo), a escada parada na beira, a fila de bagagem, o solto. */
	public enum Cena {
		ESCADA_NA_PORTA, ESCADA_PARADA, FILA_DE_BAGAGEM, SOLTO
	}

	/**
	 * Um veículo do pátio: a ficha (Carro), as peças que se mexem (a escada: Mecanismo.lanca), a cena, o grupo (a fila e a escada
	 * de cada posição têm o grupo delas) e a posição (o índice dela no pátio).
	 */
	public record NoPatio(Carro carro, Mecanismo mecanismo, Cena cena, int grupo, int posicao) {
	}

	private NoAeroporto() {
	}

	// ======================================================================================= a conta da escada
	/** O topo do piso da plataforma (blocos acima do chão do veículo) com a escada 'lanca' graus acima do REPOUSO. */
	public static double alturaDaPlataforma(double lanca) {
		return PIVO_Y + TOPO_DO_PISO + COMPRIMENTO * Math.sin(Math.toRadians(REPOUSO + lanca));
	}

	/** A lança (graus acima do REPOUSO) que põe o topo do piso da plataforma em 'altura' (blocos acima do chão do veículo). */
	public static double lancaPara(double altura) {
		double s = (altura - PIVO_Y - TOPO_DO_PISO) / COMPRIMENTO;
		return Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, s)))) - REPOUSO;
	}

	/** O quanto a frente da plataforma (o batente) fica à frente do meio do veículo (blocos), com a lança 'lanca'. */
	public static double frenteDaPlataforma(double lanca) {
		return COMPRIMENTO * Math.cos(Math.toRadians(REPOUSO + lanca)) - PIVO_Z + FUNDO_DA_PLATAFORMA;
	}

	/**
	 * A caixa do veículo do pátio: a da colisão (Trens.caixa) e, no caminhão da escada, o que é só desenho: de rodas, até a frente
	 * da plataforma; tombado, a escada deitada para o lado (a largura até a altura da plataforma mais o corrimão).
	 */
	static Caixa caixa(Carro c, Mecanismo m) {
		Caixa k = Trens.caixa(c);
		if (c.tipo() != TipoDeCarro.ESCADA_DE_EMBARQUE) {
			return k;
		}
		if (!c.deRodas()) {
			double meia = Math.max(k.meia(), alturaDaPlataforma(m.lanca()) + 1.1);
			return new Caixa(k.x(), k.z(), k.fx(), k.fz(), k.meio(), meia);
		}
		double alem = frenteDaPlataforma(m.lanca()) - (k.meio() + ((k.x() - c.x()) * k.fx() + (k.z() - c.z()) * k.fz()));
		if (alem <= 0) {
			return k;
		}
		return new Caixa(k.x() + k.fx() * alem / 2, k.z() + k.fz() * alem / 2, k.fx(), k.fz(), k.meio() + alem / 2, k.meia());
	}

	// ======================================================================================== o que o mundo lê
	/** Os veículos dos pátios dos aeroportos com o meio no retângulo (alargado do ALCANCE do maior veículo). */
	public static List<NoPatio> perto(Rodovias r, int x0, int z0, int x1, int z1) {
		int a = TipoDeCarro.ALCANCE;
		List<NoPatio> saida = new ArrayList<>();
		for (PlantaDoAeroporto p : r.aeroportos().perto(x0 - a, z0 - a, x1 + a, z1 + a, 0)) {
			for (NoPatio v : doAeroporto(p)) {
				Carro c = v.carro();
				if (c.x() >= x0 - a && c.x() <= x1 + a + 1 && c.z() >= z0 - a && c.z() <= z1 + a + 1) {
					saida.add(v);
				}
			}
		}
		return saida;
	}

	/** Os veículos do pátio do aeroporto, calculados uma vez e guardados. */
	public static List<NoPatio> doAeroporto(PlantaDoAeroporto p) {
		long chave = p.sitio().semente();
		List<NoPatio> guardados = GUARDADOS.get(chave);
		if (guardados != null) {
			return guardados;
		}
		if (GUARDADOS.size() > 256) {
			GUARDADOS.clear();
		}
		List<NoPatio> feitos = List.copyOf(calcular(p));
		List<NoPatio> antes = GUARDADOS.putIfAbsent(chave, feitos);
		return antes != null ? antes : feitos;
	}

	/** Esquece o que foi guardado (os testes da ordem dos chunks: um mundo novo, outra ordem). */
	static void esquecer() {
		GUARDADOS.clear();
	}

	// ============================================================================================== a conta
	/** O pátio de um aeroporto, sendo posto: os veículos e as caixas deles, e os aviões das posições (Avioes.dasPosicoes). */
	private static final class Patio {
		final PlantaDoAeroporto p;
		final double chao;
		final List<NoPatio> veiculos = new ArrayList<>();
		final List<Caixa> caixas = new ArrayList<>();
		final List<CaixaAlta> dosAvioes;
		final Set<Long> celulasDosAvioes;
		final Map<Integer, Avioes.Aviao> porLugar = new HashMap<>();
		int grupo;

		Patio(PlantaDoAeroporto p) {
			this.p = p;
			this.chao = p.altura() + 1;
			Avioes.Plano avioes = Avioes.dasPosicoes(p);
			this.dosAvioes = avioes.caixasDasPosicoes();
			this.celulasDosAvioes = avioes.celulas();
			for (Avioes.Aviao a : avioes.avioes()) {
				if (a.cena() == Avioes.Cena.POSICAO) {
					this.porLugar.put(a.lugar(), a);
				}
			}
		}

		/** A caixa cabe: longe das já postas e com todas as colunas debaixo dela no pátio e no chão livre? */
		boolean cabe(Caixa k) {
			for (Caixa o : this.caixas) {
				if (k.cruza(o, FOLGA)) {
					return false;
				}
			}
			return colunasLivres(this.p, k);
		}

		/**
		 * O veículo cabe: a caixa dele (cabe) e, com a altura (CaixaAlta: o do caminhão da escada até o alto da plataforma), a
		 * 'folgaDoAviao' das seções e das peças dos aviões; e nenhuma célula dele numa célula de avião (um dono só por célula).
		 */
		boolean cabe(Caixa k, Carro c, Mecanismo m, double folgaDoAviao) {
			if (!this.cabe(k) || encostaNosAvioes(this.dosAvioes, k, c, m, folgaDoAviao)) {
				return false;
			}
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				if (this.celulasDosAvioes.contains(Montagem.chave(cel.x(), cel.y(), cel.z()))) {
					return false;
				}
			}
			return true;
		}

		void por(NoPatio v, Caixa k) {
			this.veiculos.add(v);
			this.caixas.add(k);
		}
	}

	/**
	 * O veículo (a caixa 'k' dele, com a altura: o do caminhão da escada até o alto da plataforma) encosta, a 'folga', numa das caixas
	 * dos aviões das posições ('dosAvioes': Avioes.Plano.caixasDasPosicoes, com as caixas livres do escorregador e da escada embutida)?
	 */
	static boolean encostaNosAvioes(List<CaixaAlta> dosAvioes, Caixa k, Carro c, Mecanismo m, double folga) {
		double alto = CaixaAlta.de(c).y1();
		if (c.tipo() == TipoDeCarro.ESCADA_DE_EMBARQUE) {
			alto = Math.max(alto, c.chao() + alturaDaPlataforma(m.lanca()) + 1.1);
		}
		CaixaAlta ca = new CaixaAlta(k, c.chao(), alto);
		for (CaixaAlta o : dosAvioes) {
			if (ca.cruza(o, folga)) {
				return true;
			}
		}
		return false;
	}

	/** As colunas debaixo da caixa (a cada meio bloco, as bordas um pouco para dentro) ficam no pátio e no chão livre? */
	static boolean colunasLivres(PlantaDoAeroporto p, Caixa k) {
		double rx = -k.fz();
		double rz = k.fx();
		int na = (int) Math.ceil(2 * k.meio());
		int nb = (int) Math.ceil(2 * k.meia());
		for (int i = 0; i <= na; i++) {
			double a = -k.meio() + 0.05 + (2 * k.meio() - 0.1) * i / Math.max(1, na);
			for (int j = 0; j <= nb; j++) {
				double b = -k.meia() + 0.05 + (2 * k.meia() - 0.1) * j / Math.max(1, nb);
				int x = (int) Math.floor(k.x() + k.fx() * a + rx * b);
				int z = (int) Math.floor(k.z() + k.fz() * a + rz * b);
				if (!p.patio(x, z) || !p.chaoLivre(x, z)) {
					return false;
				}
			}
		}
		return true;
	}

	/** A conta do pátio inteiro (sem guardar: os testes comparam duas contas). */
	static List<NoPatio> calcular(PlantaDoAeroporto p) {
		Patio pt = new Patio(p);
		long semente = Povoados.mistura(p.sitio().semente() ^ SAL_PATIO);
		Medidas md = p.sitio().medidas();
		int i = 0;
		List<PlantaDoAeroporto.Lugar> lugares = p.lugaresDeAviao();
		for (int k = 0; k < lugares.size(); k++) {
			PlantaDoAeroporto.Lugar l = lugares.get(k);
			if (l.onde() != Onde.POSICAO) {
				continue;
			}
			SplittableRandom r = new SplittableRandom(Povoados.mistura(semente ^ (i + 1) * 0x9E37_79B9_7F4A_7C15L));
			posicao(pt, md, l, i, r, pt.porLugar.get(k));
			i++;
		}
		return pt.veiculos;
	}

	/**
	 * Uma posição de avião: o referencial dela (o meio, f para o nariz, d para a direita do avião), a escada, a fila e o solto.
	 * Os sorteios da posição saem todos antes de conferir os lugares: a sequência não muda se algo não couber.
	 */
	private static void posicao(Patio pt, Medidas md, PlantaDoAeroporto.Lugar l, int i, SplittableRandom r, Avioes.Aviao aviao) {
		boolean tem = r.nextDouble() < COM_EQUIPAMENTO;
		boolean escada = r.nextDouble() < ESCADA;
		boolean naPorta = r.nextDouble() < NA_PORTA;
		boolean erguida = r.nextDouble() < ERGUIDA;
		boolean fila = r.nextDouble() < FILA;
		boolean semTrator = r.nextDouble() < SEM_TRATOR;
		boolean aoLongo = r.nextDouble() < FILA_AO_LONGO;
		int carretas = 2 + r.nextInt(3);
		boolean solto = r.nextDouble() < SOLTO;
		long sEscada = r.nextLong();
		long sFila = r.nextLong();
		long sSolto = r.nextLong();
		if (!tem) {
			return;
		}
		Referencial q = new Referencial(l, md, nariz(pt.p, l));
		boolean algum = false;
		if (escada) {
			algum |= escada(pt, q, i, naPorta, erguida, new SplittableRandom(sEscada), aviao);
		}
		if (fila) {
			algum |= fila(pt, q, i, semTrator, aoLongo, carretas, new SplittableRandom(sFila));
		}
		if (!algum && solto) {
			solto(pt, q, i, new SplittableRandom(sSolto));
		}
	}

	/**
	 * Onde para o nariz do avião da posição (a partir do meio dela, ao longo de f): a conta é da planta (PlantaDoAeroporto.paradaDoNariz:
	 * a crítica do M4A2, 21; ⛑ 08/10/2026, o M4A2e2: era esta mesma conta aqui, e o avião, que nunca lê o NoAeroporto, precisava dela).
	 */
	static double nariz(PlantaDoAeroporto p, PlantaDoAeroporto.Lugar l) {
		return p.paradaDoNariz(l);
	}

	/**
	 * A porta do avião serve à escada? A família sem a escada embutida, a soleira conhecida (o avião de rodas: D0 ou D1), a porta FECHADA
	 * (a aberta gira a folha para fora, ~0,8 m do casco, e às vezes tem o escorregador até o chão: nenhum dos dois tem caixa da colisão, e a
	 * plataforma ficava dentro deles; ⛑ 08/10/2026, a revisão da e2: 3 das 8 escadas na porta de 60 aeroportos) e a altura dela (do chão
	 * do pátio) na faixa da plataforma (a lança de 0 a LANCA_DO_LUGAR). Devolve a lança que põe a plataforma na soleira, ou NaN (a escada
	 * fica parada).
	 */
	static double lancaDaPorta(Avioes.Aviao a, double chao) {
		if (a == null || a.soleira() == null || a.portaAberta() || COM_ESCADA_EMBUTIDA.contains(a.familia())) {
			return Double.NaN;
		}
		double lanca = lancaPara(a.soleira()[1] - chao);
		return lanca >= -1e-6 && lanca <= LANCA_DO_LUGAR + 1e-6 ? Math.max(0, Math.min(LANCA_DO_LUGAR, lanca)) : Double.NaN;
	}

	/**
	 * O referencial de uma posição: o meio (o do lugar de avião), f (para o nariz: o terminal), d (a direita do avião), a meia
	 * largura, o pedaço de f do pátio (de 'atras' a 'frente', a partir do meio) e onde para o nariz (nariz).
	 */
	record Referencial(double x, double z, double[] f, double[] d, double meiaLargura, double atras, double frente, double nariz) {
		Referencial(PlantaDoAeroporto.Lugar l, Medidas md, double nariz) {
			this(l.x(), l.z(), Trens.frente(l.rumo()), Trens.direita(Trens.frente(l.rumo())), l.tamanho() / 2.0,
					md.vPatio0() + 1 - (md.vPatio0() + md.vTerminal0()) / 2, md.vTerminal0() - 1 - (md.vPatio0() + md.vTerminal0()) / 2, nariz);
		}

		/** O ponto (a ao longo de f, b ao longo de d) no mundo: {x, z}. */
		double[] em(double a, double b) {
			return new double[] {this.x + this.f[0] * a + this.d[0] * b, this.z + this.f[1] * a + this.d[1] * b};
		}

		/** O rumo do vetor (a ao longo de f, b ao longo de d), mais 'torto' graus. */
		float rumo(double a, double b, double torto) {
			return (float) ((Trens.rumo(this.f[0] * a + this.d[0] * b, this.f[1] * a + this.d[1] * b) + torto + 720) % 360);
		}
	}

	// ======================================================================================== a escada
	private static boolean escada(Patio pt, Referencial q, int i, boolean naPorta, boolean erguida, SplittableRandom r, Avioes.Aviao aviao) {
		boolean tombada = r.nextDouble() < ESCADA_TOMBADA;
		int lado = r.nextBoolean() ? 1 : -1;
		double torto = (r.nextDouble() - 0.5) * 12;
		double lancaSolta = r.nextDouble() * LANCA_DO_LUGAR;
		double u = r.nextDouble();
		boolean paraTras = r.nextBoolean();
		long semente = r.nextLong();
		int extras = r.nextDouble() < GIROFLEX ? TipoDeCarro.ESCADA_DE_EMBARQUE.bit("giroflex") : 0;
		int g = pt.grupo++;
		// na porta 1E de verdade do avião da posição (M4A2e2): de frente para o casco, a frente da plataforma a 0,1 dele na soleira; só a
		// porta que serve (lancaDaPorta: sem a escada embutida, a soleira na faixa da plataforma); sem avião, ou com outra porta, a parada
		double daPorta = lancaDaPorta(aviao, pt.chao);
		if (naPorta && !tombada && !Double.isNaN(daPorta)) {
			double lanca = erguida ? daPorta : Math.min(daPorta, lancaSolta);
			double recuo = frenteDaPlataforma(lanca) + 0.1;
			double[] s = aviao.soleira();
			double[] fora = aviao.fora();
			double[] f = Trens.frente(aviao.rumo());
			float rumo = Trens.rumo(-fora[0], -fora[1]);
			Mecanismo m = lanca > 0 ? new Mecanismo(0, 0, 0, 1, 0, (float) lanca) : Mecanismo.REPOUSO;
			for (double ao : AO_LONGO_DA_PORTA) {
				double x = s[0] + fora[0] * recuo + f[0] * ao;
				double z = s[2] + fora[1] * recuo + f[1] * ao;
				Carro c = veiculo(TipoDeCarro.ESCADA_DE_EMBARQUE, semente, x, z, pt.chao, rumo, 0, extras);
				if (!Pegada.temMeio(c)) {
					continue;
				}
				Caixa k = caixa(c, m);
				if (pt.cabe(k, c, m, 0)) {
					pt.por(new NoPatio(c, m, Cena.ESCADA_NA_PORTA, g, i), k);
					return true;
				}
			}
		}
		// parada na beira da posição, ao longo do eixo (quase sempre abaixada); a tombada, de lado
		double lanca = tombada ? 0 : u < 0.6 ? 0 : lancaSolta * 0.5;
		double b = lado * (q.meiaLargura() - 3.5);
		for (int k = 0; k < 5; k++) {
			double a = q.atras() + 6 + (q.frente() - q.atras() - 12) * ((u + 0.37 * k) % 1.0);
			float rumo = q.rumo(paraTras ? -1 : 1, 0, torto * 0.5);
			if (tentar(pt, q, TipoDeCarro.ESCADA_DE_EMBARQUE, semente, a, b, rumo, tombada ? lado * 90 : 0, extras, (float) lanca, Cena.ESCADA_PARADA,
					g, i, true)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Um veículo no ponto (a, b) da posição, se cabe: a ficha (com o bloco do meio: comMeio, deslizando até meio bloco se
	 * 'desliza'), a caixa, a conferência.
	 */
	private static boolean tentar(Patio pt, Referencial q, TipoDeCarro t, long semente, double a, double b, float rumo, float rolagem, int extras,
			float lanca, Cena cena, int g, int i, boolean desliza) {
		double[] w = q.em(a, b);
		Carro c = comMeio(t, semente, w[0], w[1], pt.chao, rumo, rolagem, extras, desliza);
		if (c == null) {
			return false;
		}
		Mecanismo m = lanca > 0 ? new Mecanismo(0, 0, 0, 1, 0, lanca) : Mecanismo.REPOUSO;
		Caixa k = caixa(c, m);
		if (!pt.cabe(k, c, m, FOLGA)) {
			return false;
		}
		pt.por(new NoPatio(c, m, cena, g, i), k);
		return true;
	}

	// ========================================================================================= a fila de bagagem
	/**
	 * A fila: o trator na frente (sem ele, em SEM_TRATOR) e as carretas atrás, cada olhal a VAO_DA_FILA do engate da da frente.
	 * Ao longo do eixo, do lado direito do avião (os porões ficam à direita), ou de través na faixa de serviço junto do terminal.
	 * O que não cabe encurta a fila; nenhuma, a fila não fica.
	 */
	private static boolean fila(Patio pt, Referencial q, int i, boolean semTrator, boolean aoLongo, int carretas, SplittableRandom r) {
		double u = r.nextDouble();
		int sentido = r.nextBoolean() ? 1 : -1;
		long[] sementes = new long[carretas + 1];
		boolean[] tombadas = new boolean[carretas + 1];
		int[] extras = new int[carretas + 1];
		float[] tortos = new float[carretas + 1];
		for (int k = 0; k <= carretas; k++) {
			sementes[k] = r.nextLong();
			tombadas[k] = r.nextDouble() < (k == 0 ? TRATOR_TOMBADO : CARRETA_TOMBADA);
			tortos[k] = (float) ((r.nextDouble() - 0.5) * 6);
			extras[k] = k == 0 ? (r.nextDouble() < CABINE ? TipoDeCarro.TRATOR_DE_BAGAGEM.bit("cabine") : 0) : extrasDaCarreta(r);
		}
		int lado = r.nextBoolean() ? 1 : -1;
		int g = pt.grupo++;
		for (int vez = 0; vez < 2; vez++) {
			boolean longo = aoLongo == (vez == 0);
			// a direção da fila (o trator olha para ela) e o ponto do engate do trator
			double da = longo ? sentido : 0;
			double db = longo ? 0 : sentido;
			double a0 = longo ? q.atras() + 4 + u * Math.max(1, q.frente() - q.atras() - 22) + (sentido > 0 ? 18 : 0)
					: q.frente() - 4 - u * 4;
			// de través, o trator na beira da posição para onde a fila anda, e as carretas atrás dele, atravessando a posição
			double b0 = longo ? (q.meiaLargura() * (0.35 + 0.3 * u)) : sentido * (q.meiaLargura() - 3);
			List<NoPatio> feitos = new ArrayList<>();
			List<Caixa> caixas = new ArrayList<>();
			// a ponta da frente da fila (o nariz do trator, ou o olhal da primeira carreta)
			double ponta = 0;
			for (int k = semTrator ? 1 : 0; k <= carretas; k++) {
				TipoDeCarro t = k == 0 ? TipoDeCarro.TRATOR_DE_BAGAGEM : TipoDeCarro.CARRETA_DE_BAGAGEM;
				// a frente e o fundo do veículo a partir do meio do modelo (px): o trator de -22 a 22, a carreta de -30 a 24
				double frente = (k == 0 ? 22 : 30) / 16.0;
				double fundo = (k == 0 ? 22 : 24) / 16.0;
				double meio = ponta - frente;
				// a tombada caiu para o lado da fila (de través ao rumo dela: em b na fila ao longo do eixo, em a na de través; ⛑
				// 07/10/2026, a revisão do ajuste do M4A1: na de través, o 0,9 andava ao longo da própria fila e a encurtava)
				double lateral = tombadas[k] ? lado * 0.9 : 0;
				double a = a0 + da * meio + (longo ? 0 : lateral);
				double b = b0 + db * meio + (longo ? lateral : 0);
				float rumo = q.rumo(da, db, tortos[k]);
				float rolagem = tombadas[k] ? lado * 90 : 0;
				double[] w = q.em(a, b);
				// a de pé fica onde engata (o lugar é exato); a tombada pode deslizar até a coluna do meio ter uma célula
				Carro c = comMeio(t, sementes[k], w[0], w[1], pt.chao, rumo, rolagem, extras[k], tombadas[k]);
				if (c == null) {
					break;
				}
				Caixa cx = caixa(c, Mecanismo.REPOUSO);
				boolean cabe = pt.cabe(cx, c, Mecanismo.REPOUSO, FOLGA);
				for (Caixa o : caixas) {
					cabe &= !cx.cruza(o, FOLGA);
				}
				if (!cabe) {
					break;
				}
				feitos.add(new NoPatio(c, Mecanismo.REPOUSO, Cena.FILA_DE_BAGAGEM, g, i));
				caixas.add(cx);
				ponta = meio - fundo - VAO_DA_FILA;
			}
			boolean temCarreta = feitos.stream().anyMatch(v -> v.carro().tipo() == TipoDeCarro.CARRETA_DE_BAGAGEM);
			if (temCarreta) {
				for (int k = 0; k < feitos.size(); k++) {
					pt.por(feitos.get(k), caixas.get(k));
				}
				return true;
			}
		}
		return false;
	}

	/**
	 * Os acessórios de uma carreta: a lona, cada cortina e as malas, cada um com a sua chance. As malas são três montes (na
	 * frente, no meio, atrás): a carreta com malas leva uma das sete combinações, para duas da mesma fila raramente ficarem
	 * iguais (⛑ 07/10/2026, a revisão do ajuste do M4A1: era um acessório só, a mesma arrumação em toda carreta). Os sorteios
	 * saem todos, com malas ou sem (a sequência não muda).
	 */
	static int extrasDaCarreta(SplittableRandom r) {
		TipoDeCarro t = TipoDeCarro.CARRETA_DE_BAGAGEM;
		int e = 0;
		e |= r.nextDouble() < LONA ? t.bit("lona") : 0;
		e |= r.nextDouble() < CORTINA ? t.bit("cortina_e") : 0;
		e |= r.nextDouble() < CORTINA ? t.bit("cortina_d") : 0;
		boolean malas = r.nextDouble() < MALAS;
		int montes = 1 + r.nextInt(7);
		if (malas) {
			e |= (montes & 1) != 0 ? t.bit("malas_frente") : 0;
			e |= (montes & 2) != 0 ? t.bit("malas_meio") : 0;
			e |= (montes & 4) != 0 ? t.bit("malas_tras") : 0;
		}
		return e;
	}

	// ============================================================================================== o solto
	/** Uma carreta (70%) ou um trator largado na posição, torto, às vezes tombado. */
	private static void solto(Patio pt, Referencial q, int i, SplittableRandom r) {
		boolean trator = r.nextDouble() < 0.3;
		TipoDeCarro t = trator ? TipoDeCarro.TRATOR_DE_BAGAGEM : TipoDeCarro.CARRETA_DE_BAGAGEM;
		boolean tombado = r.nextDouble() < (trator ? TRATOR_TOMBADO : CARRETA_TOMBADA);
		int lado = r.nextBoolean() ? 1 : -1;
		double giro = r.nextDouble() * 360;
		double u = r.nextDouble();
		double v = r.nextDouble();
		long semente = r.nextLong();
		int extras = trator ? (r.nextDouble() < CABINE ? t.bit("cabine") : 0) : extrasDaCarreta(r);
		int g = pt.grupo++;
		for (int k = 0; k < 6; k++) {
			double a = q.atras() + 4 + (q.frente() - q.atras() - 8) * ((u + 0.29 * k) % 1.0);
			double b = (q.meiaLargura() - 4) * (2 * ((v + 0.41 * k) % 1.0) - 1);
			if (tentar(pt, q, t, semente, a, b, (float) ((giro + 47 * k) % 360), tombado ? lado * 90 : 0, extras, 0, Cena.SOLTO, g, i, true)) {
				return;
			}
		}
	}

	// ============================================================================================ a ficha
	/**
	 * O veículo no ponto, com o bloco do meio garantido: o Estacionar põe o bloco que desenha (com a ficha) numa célula da coluna
	 * do meio, e sem nenhuma ali o veículo vira só pedaços invisíveis (Pegada.temMeio; ⛑ 07/10/2026, a revisão do ajuste do M4A1
	 * mediu 49 de 667 paleteiras e 5 de 438 veículos do pátio, os caminhões da escada tombados, nos mundos de teste). Sem célula
	 * na coluna do meio, o veículo desliza (DESLIZES: até meio bloco em x e em z, o mais perto primeiro) até a primeira posição
	 * em que ela tem uma; o desenho é o mesmo, só a posição muda. Com 'desliza' falso (o lugar é exato: a escada na porta, o
	 * veículo de pé na fila de bagagem, engatado), ou se nenhum deslize serve, null: o lugar não serve.
	 */
	static Carro comMeio(TipoDeCarro t, long semente, double x, double z, double chao, float rumo, float rolagem, int extras, boolean desliza) {
		for (double[] d : DESLIZES) {
			Carro c = veiculo(t, semente, x + d[0], z + d[1], chao, rumo, rolagem, extras);
			if (Pegada.temMeio(c)) {
				return c;
			}
			if (!desliza) {
				return null;
			}
		}
		return null;
	}

	private static double[][] deslizes() {
		List<double[]> d = new ArrayList<>();
		for (int i = -2; i <= 2; i++) {
			for (int j = -2; j <= 2; j++) {
				d.add(new double[] {i * 0.25, j * 0.25});
			}
		}
		// a ordenação é estável: no empate, a ordem dos laços (a mesma em toda máquina)
		d.sort((p, q) -> Double.compare(p[0] * p[0] + p[1] * p[1], q[0] * q[0] + q[1] * q[1]));
		return d.toArray(new double[0][]);
	}

	/**
	 * Um veículo de serviço pela semente dele (o sorteio próprio, SAL_VEICULO): a pintura, a ferrugem, o vidro (inteiro 20%,
	 * trincado 45%, sem 35%), as rodas (com os pneus 55%, só os aros, o pneu furado, 35%, sem as rodas 10%; a paleteira sempre
	 * com as rodas), os amassados de parado (e os do lado de baixo, no tombado) e as coerências. Também a da paleteira
	 * (Paleteiras).
	 */
	static Carro veiculo(TipoDeCarro t, long semente, double x, double z, double chao, float rumo, float rolagem, int extras) {
		SplittableRandom q = new SplittableRandom(Povoados.mistura(semente ^ SAL_VEICULO));
		Pinturas.Pintura p = Pinturas.daLogistica(t, q);
		int ferrugem = Pinturas.ferrugemDeServico(q);
		double uv = q.nextDouble();
		int vidro = uv < 0.2 ? 0 : uv < 0.65 ? 1 : 2;
		double ur = q.nextDouble();
		int rodas = t == TipoDeCarro.PALETEIRA ? 0 : ur < 0.55 ? 0 : ur < 0.9 ? 1 : 2;
		int amassado = t.filtrar(Amassado.sortear(Amassado.Situacao.PARADO, q, q.nextBoolean()));
		if (rolagem != 0) {
			amassado = t.filtrar(Amassado.daPostura(amassado, rolagem, Postura.Apoio.CHAO, q));
		}
		Carro c = new Carro(t, x, z, chao, rumo, 0, rolagem, Postura.Apoio.CHAO, p.cor(), p.cor2(), ferrugem, vidro, rodas, -1, -1, amassado, extras, 0,
				q.nextLong());
		return Amassado.coerente(c, new SplittableRandom(c.semente()));
	}
}
