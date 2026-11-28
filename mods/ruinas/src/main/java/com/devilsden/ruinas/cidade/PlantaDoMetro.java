package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import com.devilsden.ruinas.estrada.Envelope;
import com.devilsden.ruinas.estrada.FioEsticado;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho;
import com.devilsden.ruinas.estrada.PerfilDoTrilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * O METRÔ de uma metrópole grande (M4A1c). O dono, 06/10/2026: "Metrôs: exclusivos das maiores cidades; nas cidades
 * pequenas, não. Nas grandes cidades, os metrôs interligarão a cidade de forma subterrânea." E a decisão D3, 07/10/2026:
 * "Apenas as maiores metrópoles terão metrô e estação; as menores ficarão sem." O desenho é o do estudo
 * (`docs/design/estudos/m4a1/`, o metrô), com a via da ferrovia (a bitola larga, D1). Conta pura, sem nada do Minecraft:
 * feita uma vez, dentro da planta da metrópole (PlantaDaMetropole), antes dos lotes, que desviam dos acessos.
 *
 * - QUEM TEM: a metrópole de raio RAIO_MINIMO (465) ou mais, ~37% delas. Desde a J2 (26/11/2026), o raio SORTEADO (o de antes da
 *   escala dos 30% na área: o porteDoMetro), e a fração fica a aprovada; a rede e as pontas usam o disco.
 * - A REDE: de 1 a 3 linhas retas, sempre debaixo das AVENIDAS da grade (a do centro e cada terceira linha). A linha 1
 *   passa debaixo da praça em 75% das cidades; a 2ª é a perpendicular (a cruz das avenidas do centro em 60%); a 3ª é uma
 *   paralela que cruza alguma perpendicular. As linhas de um eixo são RASAS (a vala de teto reto, 10 blocos abaixo do
 *   asfalto); as do outro, FUNDAS (os dois tubos em arco, 18 abaixo, com o mezanino nas estações): a perpendicular passa
 *   sempre por baixo. Com 1 linha só, ela é funda em 30%.
 * - AS ESTAÇÕES (caixas de 49 blocos ao longo da linha): a da praça, a de cada cruzamento (a BALDEAÇÃO: a rasa em cima da
 *   funda, ligadas por escadas), e as do meio, a cada 2 a 3 quarteirões. A linha acaba RABICHO blocos depois da última,
 *   no para-choque.
 * - O PERFIL: a cota do trilho acompanha a avenida (o asfalto vem da planta, sem medir o chão), plana na estação, com a
 *   subida de até SUBIDA entre elas (o Envelope); a estação que não cabe é recusada. Desde a via contínua (o ajuste do dono
 *   de 07/10/2026), o greide é o fio esticado (FioEsticado) no tubo, a até PerfilDoTrilho.FOLGA_DO_GREIDE da cota que segue
 *   a avenida, com as curvas verticais e as 3 fileiras de cada ponta planas (o para-choque); as BORDAS entre as fileiras
 *   ficam em px inteiros (o bloco dono de cada fileira sobe de uma à outra, como na ferrovia).
 * - OS ACESSOS: a escada de concreto num lote reservado logo depois da calçada da avenida (as colunas 9 a 13 a partir do
 *   eixo); a da estação da praça (desde a rotatória, 07/10/2026) passa coberta debaixo do anel e sobe no canto da praça; a
 *   cobertura, a grade e o totem com o símbolo. A estação sem acesso é recusada (menos a baldeação).
 * - O ESTRAGO: o desabamento que corta o túnel, o monte que deixa passar, o afundamento que abre a pista (só na rasa),
 *   o trilho arrancado, a ponta da estação que caiu. Os cabos, as luminárias e o azulejo, pelo ruído (PlanoDoMetro).
 *
 * Os sorteios usam a semente da metrópole com o sal do metrô (SAL), nos canais 1200 a 1299 (plano do M4A1, §3.1; a tabela
 * CANAIS). ⚑ Todos os números são proposta do agente, para o dono ajustar pelas fotos.
 */
public final class PlantaDoMetro {
	/**
	 * O corte: só a metrópole deste raio SORTEADO para cima tem metrô (o raio sorteado vai de 380 a 520; ~37% das metrópoles). Pelo
	 * sorteado, e não pelo disco (a J2): no disco de 433 a 593, quase toda metrópole passaria (a memória metro-e-aeroportos-aprovados).
	 */
	public static final int RAIO_MINIMO = 465;
	/** O sal do metrô: a semente da metrópole misturada com ele (nunca a semente crua). */
	static final long SAL = 0x6D65_7472_6F00_4D31L;
	/** A meia caixa da estação (ao longo da linha): de s − 24 a s + 24. */
	public static final int MEIA_CAIXA = 24;
	/** A linha continua este tanto depois da última caixa (o rabicho), até o para-choque. */
	public static final int RABICHO = 32;
	static final int DEPOIS_DA_CAIXA = MEIA_CAIXA + RABICHO;
	/** As pontas: a linha do centro vai até raio − 48; as outras, até a ponta da avenida menos 24 (e dentro de raio − 32). */
	static final int FIM_CENTRAL = 48;
	static final int FIM_OUTRA = 24;
	static final int BORDA = 32;
	/** A subida máxima do trilho no túnel (as ruas sobem até 1 em 12; a estação plana perde altura e o túnel recupera). */
	public static final double SUBIDA = 1.0 / 8;
	/** O raio vertical (blocos) das curvas do greide do metrô, e as fileiras planas de cada ponta (o para-choque). Proposta do agente. */
	static final double RAIO_VERTICAL = 400;
	static final int PONTA_PLANA = 3;
	/** A saída do trecho plano preso: a parábola de raio RAIO_DA_SAIDA fileiras, por SAIDA fileiras (1 em 8 em 8 fileiras). */
	static final double RAIO_DA_SAIDA = 64;
	static final int SAIDA = 16;
	/** A distância mínima entre duas estações da mesma linha (a caixa e um pedaço de túnel). */
	static final int ESPACO_MINIMO = 64;
	/** A funda fica debaixo da rasa nas fileiras a até CRUZAMENTO da esquina, com o topo dela DEBAIXO abaixo da cota da rasa. */
	static final int CRUZAMENTO = 9;
	static final int DEBAIXO = 10;
	/**
	 * O lote do acesso na avenida: as colunas 9 a 13 a partir do eixo (o lote da planta começa em 9). Desde a rotatória
	 * (07/10/2026), também o da estação da praça: a escada passa coberta debaixo do anel e sobe no canto da praça (era nas
	 * colunas 4 a 8, dentro da praça de calçada, que virou o anel e a ilha).
	 */
	public static final int LADO_DO_ACESSO = 9;
	public static final int LARGURA_DO_ACESSO = 5;
	/** O acesso da estação da praça: o patamar de baixo desliza de 3 a MEIA_CAIXA − 4 do centro, de dentro para fora. */
	static final int PRACA_DE = 3;
	/** O lote do acesso fica a esta distância da borda do círculo, ou mais (o chão aplainado ali é puro). */
	static final int LONGE_DA_BORDA = 26;
	/** Um patamar de 2 blocos a cada PATAMAR degraus. */
	public static final int PATAMAR = 6;

	// ------------------------------------------------------------------------------------------- os canais
	static final int C_LINHAS = 1200, C_TERCEIRA = 1201, C_EIXO = 1202, C_CENTRAL = 1203, C_SINAL = 1204, C_CRUZ = 1205, C_PARALELA = 1206,
			C_FUNDA_SO = 1207, C_CORES = 1208, C_PONTA = 1209, C_PONTA_ONDE = 1210, C_PASSO = 1211, C_DORMENTE = 1212, C_ORDEM_PARALELA = 1213;
	static final int C_QUANTOS_ACESSOS = 1220, C_ESTILO_DA_COBERTURA = 1221, C_COBERTURA = 1222, C_TOTEM = 1223, C_TOTEM_CAIDO = 1224,
			C_ENTULHADO = 1225, C_ESPALHADO = 1226, C_AREIA = 1227, C_ORDEM_DOS_ACESSOS = 1228;
	static final int C_BANCOS = 1240, C_BILHETERIA = 1241, C_CATRACAS = 1242, C_FAIXA = 1243, C_PONTA_CAIDA = 1244, C_QUAL_PONTA = 1245,
			C_PONTA_COMPRIMENTO = 1246, C_PILARES = 1247, C_AZULEJO = 1248, C_LADO_DA_BILHETERIA = 1249;
	static final int C_DESABAMENTO = 1260, C_TIPO_DO_DESABAMENTO = 1261, C_ONDE_DESABA = 1262, C_TAMANHO_DO_DESABAMENTO = 1263,
			C_ARRANCADO = 1264, C_ONDE_ARRANCA = 1265, C_TAMANHO_DO_ARRANCADO = 1266, C_SO_LASTRO = 1267, C_LADO_DO_AFUNDAMENTO = 1268;
	/** Os ruídos e os dados de coluna (PlanoDoMetro). */
	public static final int R_RACHADO = 1280, R_CABOS = 1281, R_LUZ = 1282, R_ENTULHO = 1283, R_FAIXA = 1284, R_AZULEJO = 1285,
			R_TETO = 1286, R_ADUELA = 1287, R_VIDRO = 1288, R_DEGRAU = 1289, R_MONTE = 1290;
	/** Todos os canais (o PlantaDoMetroTest confere que não se repetem e ficam na faixa 1200-1299 do metrô). */
	public static final int[] CANAIS = {C_LINHAS, C_TERCEIRA, C_EIXO, C_CENTRAL, C_SINAL, C_CRUZ, C_PARALELA, C_FUNDA_SO, C_CORES, C_PONTA,
			C_PONTA_ONDE, C_PASSO, C_DORMENTE, C_ORDEM_PARALELA, C_QUANTOS_ACESSOS, C_ESTILO_DA_COBERTURA, C_COBERTURA, C_TOTEM,
			C_TOTEM_CAIDO, C_ENTULHADO, C_ESPALHADO, C_AREIA, C_ORDEM_DOS_ACESSOS, C_BANCOS, C_BILHETERIA, C_CATRACAS, C_FAIXA,
			C_PONTA_CAIDA, C_QUAL_PONTA, C_PONTA_COMPRIMENTO, C_PILARES, C_AZULEJO, C_LADO_DA_BILHETERIA, C_DESABAMENTO,
			C_TIPO_DO_DESABAMENTO, C_ONDE_DESABA, C_TAMANHO_DO_DESABAMENTO, C_ARRANCADO, C_ONDE_ARRANCA, C_TAMANHO_DO_ARRANCADO,
			C_SO_LASTRO, C_LADO_DO_AFUNDAMENTO, R_RACHADO, R_CABOS, R_LUZ, R_ENTULHO, R_FAIXA, R_AZULEJO, R_TETO, R_ADUELA, R_VIDRO,
			R_DEGRAU, R_MONTE};

	// --------------------------------------------------------------------------------------------- os tipos
	/**
	 * A classe da linha: a profundidade do alvo e as faixas do túnel e da estação, em blocos abaixo do asfalto h (⌊asfalto⌋
	 * da avenida). A cota é o topo do lastro (a regra da ferrovia), em blocos com fração.
	 */
	public enum Classe {
		/** A vala de teto reto: o teto (Y + 7) a 2 ou mais abaixo do asfalto. */
		RASA(10, 9, 22, 9, 15),
		/** Os dois tubos em arco; na estação, o mezanino em cima (até Y + 15). */
		FUNDA(18, 17, 30, 18, 23);

		public final int alvo;
		final int tunelDe;
		final int tunelAte;
		final int estacaoDe;
		final int estacaoAte;

		Classe(int alvo, int tunelDe, int tunelAte, int estacaoDe, int estacaoAte) {
			this.alvo = alvo;
			this.tunelDe = tunelDe;
			this.tunelAte = tunelAte;
			this.estacaoDe = estacaoDe;
			this.estacaoAte = estacaoAte;
		}
	}

	/**
	 * Uma linha: reta, debaixo da avenida k do eixo. s é a coordenada ao longo dela a partir do centro (no norte-sul, z =
	 * base + s e x = eixo + lado; no leste-oeste, x = base + s e z = eixo + lado). A via vai de 'de' a 'ate'; topo[s − de]
	 * é o topo do lastro no meio da fileira em px (de 2 em 2, a regra das camadas: as cascas, as plataformas e as passarelas
	 * contam dele) e asfalto[s − de] a altura do asfalto da avenida ali. bordas[s − de] e bordas[s − de + 1] são o topo do
	 * lastro (px inteiros) nas bordas de trás e da frente da fileira s: o bloco dono dela sobe de uma à outra (a via
	 * contínua). A cor é a do PAINEL (0 vermelho, 1 azul, 2 verde, 3 amarelo).
	 */
	public record Linha(int numero, boolean norteSul, int k, int eixo, int base, int de, int ate, Classe classe, int cor, boolean madeira,
			int[] topo, double[] asfalto, long semente, int[] bordas) {
		public int topoEm(int s) {
			return this.topo[Math.max(0, Math.min(this.topo.length - 1, s - this.de))];
		}

		/** O topo do lastro (px inteiros) na borda de trás (a de s menor) da fileira s. */
		public int bordaAntes(int s) {
			return this.bordas[Math.max(0, Math.min(this.bordas.length - 2, s - this.de))];
		}

		/** O topo do lastro (px inteiros) na borda da frente (a de s maior) da fileira s. */
		public int bordaDepois(int s) {
			return this.bordas[Math.max(1, Math.min(this.bordas.length - 1, s - this.de + 1))];
		}

		/**
		 * ⚑ O topo do lastro contínuo (px, com fração) na coordenada u ao longo da linha (u = s + 0,5 é o meio da fileira s):
		 * em linha reta entre as bordas, o plano que o bloco dono desenha. O topo do trilho é este mais o TOPO_DO_TRILHO.
		 */
		public double topoDoLastro(double u) {
			int s = (int) Math.floor(u);
			double f = u - s;
			if (s < this.de) {
				return this.bordas[0];
			}
			if (s > this.ate) {
				return this.bordas[this.bordas.length - 1];
			}
			return this.bordaAntes(s) + (this.bordaDepois(s) - this.bordaAntes(s)) * f;
		}

		/** O topo do lastro (a cota) em blocos, na fileira s. */
		public double cotaEm(int s) {
			return this.topoEm(s) / 16.0;
		}

		public double asfaltoEm(int s) {
			return this.asfalto[Math.max(0, Math.min(this.asfalto.length - 1, s - this.de))];
		}

		/** O piso do vagão na fileira s (o topo do trilho mais 1,25, a regra dos trens da ferrovia): para os vagões do metrô. */
		public double pisoDoVagao(int s) {
			return (this.topoEm(s) + 3) / 16.0 + 1.25;
		}

		public int x(int s, int lado) {
			return this.norteSul ? this.eixo + lado : this.base + s;
		}

		public int z(int s, int lado) {
			return this.norteSul ? this.base + s : this.eixo + lado;
		}

		public int s(int x, int z) {
			return this.norteSul ? z - this.base : x - this.base;
		}

		public int lado(int x, int z) {
			return this.norteSul ? x - this.eixo : z - this.eixo;
		}
	}

	/**
	 * Uma estação: a linha, o centro s, o topo do lastro (plano na caixa, de 8 em 8 px: a plataforma, 1,5 acima, fica no meio
	 * bloco ou no bloco inteiro) e o que ela tem. 'outra' é a estação da outra linha na baldeação (ou −1). 'pontaCaida':
	 * 0 inteira, −1 a ponta de s menor caiu, +1 a de s maior.
	 */
	public record Estacao(int linha, int s, boolean naPraca, int outra, int topo, boolean pilares, boolean bancos, boolean bilheteria,
			boolean catracas, boolean faixa, int ladoDaBilheteria, int pontaCaida, int pontaComprimento, long semente) {
		public boolean baldeacao() {
			return this.outra >= 0;
		}

		public double cota() {
			return this.topo / 16.0;
		}

		/** O topo da plataforma (a da rasa, a ilha da funda): 1,5 acima do lastro, o piso do vagão. */
		public double plataforma() {
			return this.cota() + 1.5;
		}

		Estacao comOutra(int o) {
			return new Estacao(this.linha, this.s, this.naPraca, o, this.topo, this.pilares, this.bancos, this.bilheteria, this.catracas,
					this.faixa, this.ladoDaBilheteria, this.pontaCaida, this.pontaComprimento, this.semente);
		}
	}

	public enum EstadoDaCobertura { INTEIRA, SEM_TETO, CAIDA, SUMIDA }

	public enum EstadoDoTotem { DE_PE, CAIDO, SEM }

	/**
	 * Um acesso: a escada do lote (na avenida, ou a da estação da praça, 'naPraca', que sobe no canto da praça da rotatória).
	 * Ao longo da linha, u vai de 0 (o patamar de baixo, u = 0 a 2, na fileira s0) até o comprimento − 1, no sentido (s = s0 +
	 * sentido·u); de lado, as colunas lado·(ladoDe + j), j de 0 a 4 (as paredes em j = 0 e 4, a escada em 1 a 3). 'piso' é o
	 * piso de baixo (a plataforma da rasa, o mezanino da funda); o degrau i (de 0) fica na fileira degraus[i], em y = ⌊piso⌋ +
	 * i. 'chao' é o topo do chão de cada coluna (chao[u·5 + j]): o do chão aplainado e, debaixo do círculo da rotatória, um
	 * abaixo do asfalto (Rotatoria.chaoParaOMetro: ali a escada é sempre coberta). O retângulo é o lote no mundo (a reserva).
	 */
	public record Acesso(int linha, int estacao, int lado, int sentido, int s0, boolean naPraca, double piso, int[] degraus, int comprimento,
			int[] chao, EstadoDaCobertura cobertura, EstadoDoTotem totem, boolean entulhado, boolean espalhado, boolean areia, int x0, int z0,
			int x1, int z1, long semente) {
		public int ladoDe() {
			return LADO_DO_ACESSO;
		}

		public int chaoEm(int u, int j) {
			return this.chao[Math.max(0, Math.min(this.comprimento - 1, u)) * LARGURA_DO_ACESSO + j];
		}

		/** O chão no topo da escada (o patamar de cima, no meio): o último degrau fica nele. */
		public int topoDaEscada() {
			return this.chaoEm(this.degraus[this.degraus.length - 1] + 1, 2);
		}

		public int yDoDegrau(int i) {
			return (int) Math.floor(this.piso) + i;
		}
	}

	public enum TipoDeDesabamento { CORTADO, MONTE, AFUNDAMENTO }

	/** Um desabamento no túnel: as fileiras s0 a s1 da linha; no afundamento, o lado da pista onde o buraco abre (+1 ou −1). */
	public record Desabamento(int linha, int s0, int s1, TipoDeDesabamento tipo, int lado, long semente) {
		/** O centro do afundamento, ao longo da linha. */
		public int meio() {
			return (this.s0 + this.s1) / 2;
		}
	}

	/** O trilho arrancado nas fileiras s0 a s1 (levaram o metal): sobram os dormentes ou, com 'soLastro', só o lastro. */
	public record Arrancado(int linha, int s0, int s1, boolean soLastro) {
	}

	// ---------------------------------------------------------------------------------------------- o estado
	private final Povoados povoados;
	private final long semente;
	private final Povoado metropole;
	/** O estado da cidade (de 0,25 a 0,65, a conta da planta): mais destruída, mais estrago. */
	private final double estado;
	/** O azulejo da cidade (0 branco, 1 creme, 2 cinza) e o estilo da cobertura dos acessos. */
	private final int azulejo;
	private final boolean coberturaDeMetal;
	private final List<Linha> linhas = new ArrayList<>();
	private final List<Estacao> estacoes = new ArrayList<>();
	private final List<Acesso> acessos = new ArrayList<>();
	private final List<Desabamento> desabamentos = new ArrayList<>();
	private final List<Arrancado> arrancados = new ArrayList<>();
	/** O retângulo de cada linha no mundo (com os acessos), para o chunk saber se o metrô encosta nele. */
	private final List<int[]> caixas = new ArrayList<>();

	private PlantaDoMetro(Povoados povoados, Povoado metropole) {
		this.povoados = povoados;
		this.metropole = metropole;
		this.semente = Povoados.mistura(metropole.semente() ^ SAL);
		this.estado = 0.25 + 0.4 * povoados.dado(metropole.semente(), 4, 0);
		this.azulejo = (int) (povoados.dado(this.semente, 0, C_AZULEJO) * 3);
		this.coberturaDeMetal = povoados.dado(this.semente, 0, C_ESTILO_DA_COBERTURA) < 0.5;
	}

	public Povoado metropole() {
		return this.metropole;
	}

	public long semente() {
		return this.semente;
	}

	public double estado() {
		return this.estado;
	}

	public int azulejo() {
		return this.azulejo;
	}

	public boolean coberturaDeMetal() {
		return this.coberturaDeMetal;
	}

	/** As linhas (para os vagões do metrô na rodada de integração: a cota e o piso do vagão por fileira). */
	public List<Linha> linhas() {
		return Collections.unmodifiableList(this.linhas);
	}

	/** As estações, de todas as linhas (Estacao.linha é o índice em linhas()). */
	public List<Estacao> estacoes() {
		return Collections.unmodifiableList(this.estacoes);
	}

	public List<Acesso> acessos() {
		return Collections.unmodifiableList(this.acessos);
	}

	public List<Desabamento> desabamentos() {
		return Collections.unmodifiableList(this.desabamentos);
	}

	public List<Arrancado> arrancados() {
		return Collections.unmodifiableList(this.arrancados);
	}

	/** As estações da linha, em ordem de s. */
	public List<Estacao> estacoesDa(int linha) {
		List<Estacao> daLinha = new ArrayList<>();
		for (Estacao e : this.estacoes) {
			if (e.linha() == linha) {
				daLinha.add(e);
			}
		}
		daLinha.sort(Comparator.comparingInt(Estacao::s));
		return daLinha;
	}

	/** A estação da linha cuja caixa tem a fileira s, ou null. */
	public Estacao estacaoEm(int linha, int s) {
		for (Estacao e : this.estacoes) {
			if (e.linha() == linha && Math.abs(s - e.s()) <= MEIA_CAIXA) {
				return e;
			}
		}
		return null;
	}

	/** O trilho arrancado na fileira s da linha, ou null. */
	public Arrancado arrancadoEm(int linha, int s) {
		for (Arrancado a : this.arrancados) {
			if (a.linha() == linha && s >= a.s0() && s <= a.s1()) {
				return a;
			}
		}
		return null;
	}

	/**
	 * Os lotes reservados para os acessos ({x0, z0, x1, z1}): nenhum lote da planta encosta neles (PlantaDaMetropole.cabe).
	 * O aeroporto (M4A1d) não lê o metrô: a cerca dele fica fora da metrópole.
	 */
	public List<int[]> reservas() {
		List<int[]> r = new ArrayList<>();
		for (Acesso a : this.acessos) {
			r.add(new int[] {a.x0(), a.z0(), a.x1(), a.z1()});
		}
		return r;
	}

	/**
	 * Onde o afundamento abre a pista ({x0, z0, x1, z1} e o índice da linha): para os carros desviarem (a Sinalizacao da
	 * metrópole põe nas reservas da avenida).
	 */
	public List<int[]> afundamentos() {
		List<int[]> r = new ArrayList<>();
		for (Desabamento d : this.desabamentos) {
			if (d.tipo() != TipoDeDesabamento.AFUNDAMENTO) {
				continue;
			}
			int[] b = buracoDoAfundamento(this.linhas.get(d.linha()), d.meio(), d.lado());
			r.add(new int[] {b[0], b[1], b[2], b[3], d.linha()});
		}
		return r;
	}

	/**
	 * O retângulo {x0, z0, x1, z1} onde o afundamento de meio 'meio' abre a pista: as fileiras meio − 2 a meio + 2, nas laterais
	 * 2 a 5 do lado dele (o funil do PlanoDoMetro.afundamento).
	 */
	private static int[] buracoDoAfundamento(Linha l, int meio, int lado) {
		int la = lado * 2;
		int lb = lado * 5;
		int xa = l.x(meio - 2, la);
		int xb = l.x(meio + 2, lb);
		int za = l.z(meio - 2, la);
		int zb = l.z(meio + 2, lb);
		return new int[] {Math.min(xa, xb), Math.min(za, zb), Math.max(xa, xb), Math.max(za, zb)};
	}

	/** O metrô tem algo (o túnel, as estações, os acessos) no retângulo? */
	public boolean encosta(int x0, int z0, int x1, int z1) {
		for (int[] c : this.caixas) {
			if (c[2] >= x0 && c[0] <= x1 && c[3] >= z0 && c[1] <= z1) {
				return true;
			}
		}
		return false;
	}

	/** Um número de 0 a 1 do metrô desta cidade (a semente com o sal). */
	public double dado(long a, long b, long canal) {
		return this.povoados.dado(a, b, canal);
	}

	/** Um ruído suave de 0 a 1 em (x, z), com manchas de 'escala' blocos, só desta cidade (como o Desgaste.ruido). */
	public double ruido(int x, int z, double escala, long canal) {
		double gx = x / escala;
		double gz = z / escala;
		long x0 = (long) Math.floor(gx);
		long z0 = (long) Math.floor(gz);
		double fx = suave(gx - x0);
		double fz = suave(gz - z0);
		double a = this.canto(x0, z0, canal);
		double b = this.canto(x0 + 1, z0, canal);
		double c = this.canto(x0, z0 + 1, canal);
		double d = this.canto(x0 + 1, z0 + 1, canal);
		return (a + (b - a) * fx) * (1 - fz) + (c + (d - c) * fx) * fz;
	}

	private double canto(long gx, long gz, long canal) {
		return this.povoados.dado(this.semente ^ gx * 0x632BE59BD9B4E019L, gz, canal);
	}

	private static double suave(double u) {
		return u * u * (3 - 2 * u);
	}

	private static double entre01(double v) {
		return Math.max(0, Math.min(1, v));
	}

	// ------------------------------------------------------------------------------------------ a construção
	/** Um eixo da rede antes do perfil: a avenida (norteSul, k), as pontas (menos é negativo) e se é a do centro. */
	private record Eixo(boolean norteSul, int k, int menos, int mais) {
		boolean central() {
			return this.k == 0;
		}
	}

	/** Uma parada candidata, enquanto o perfil é feito. */
	private static final class Parada {
		int s;
		final boolean praca;
		final boolean obrigatoria;
		/** O eixo da outra linha (o cruzamento), ou −1. */
		int outra = -1;
		boolean aceita;
		int topo;

		Parada(int s, boolean praca, boolean obrigatoria) {
			this.s = s;
			this.praca = praca;
			this.obrigatoria = obrigatoria;
		}
	}

	/**
	 * O metrô da metrópole, ou null se ela é pequena (raio < RAIO_MINIMO) ou nenhuma linha coube. 'cabeLote' diz se um lote
	 * {x0, z0, x1, z1} cabe na planta (a mesma regra dos lotes: o círculo, a praça, os prédios, as ruas e as rodovias).
	 */
	static PlantaDoMetro de(PlantaDaMetropole planta, Povoados povoados, Predicate<int[]> cabeLote) {
		Povoado m = planta.metropole();
		if (!porteDoMetro(m)) {
			return null;
		}
		PlantaDoMetro metro = new PlantaDoMetro(povoados, m);
		List<Eixo> eixos = metro.rede(planta);
		if (eixos.isEmpty()) {
			return null;
		}
		metro.construir(planta, eixos, cabeLote);
		return metro.linhas.isEmpty() ? null : metro;
	}

	/** A metrópole tem o porte do metrô? (o raio SORTEADO a partir do RAIO_MINIMO; a planta ainda pode não caber nenhuma linha) */
	public static boolean porteDoMetro(Povoado m) {
		return m.raioSorteado() >= RAIO_MINIMO;
	}

	/** As linhas da rede (seção 2 do estudo): quantas, quais avenidas e as pontas. */
	private List<Eixo> rede(PlantaDaMetropole planta) {
		long sm = this.semente;
		int raio = this.metropole.raio();
		int q = planta.q();
		// as chances de 2 e 3 linhas pelo raio SORTEADO (a J2: as proporções de antes); a 3ª linha cabe pelo disco (o 0,6 do raio)
		int sorteado = this.metropole.raioSorteado();
		double p2 = 0.3 + 0.7 * entre01((sorteado - 465) / 40.0);
		double p3 = 0.5 * entre01((sorteado - 490) / 30.0);
		int quantas = this.dado(sm, 0, C_LINHAS) < p2 ? (this.dado(sm, 0, C_TERCEIRA) < p3 ? 3 : 2) : 1;
		boolean ns1 = this.dado(sm, 0, C_EIXO) < 0.5;
		List<Eixo> eixos = new ArrayList<>();
		int sinal1 = this.dado(sm, 1, C_SINAL) < 0.5 ? 1 : -1;
		Eixo e1 = this.dado(sm, 0, C_CENTRAL) < 0.75 ? this.eixo(planta, ns1, 0) : this.eixo(planta, ns1, 3 * sinal1);
		if (e1 == null) {
			e1 = this.eixo(planta, ns1, 0);
		}
		if (e1 == null) {
			return eixos;
		}
		eixos.add(e1);
		if (quantas >= 2) {
			int sinal2 = this.dado(sm, 2, C_SINAL) < 0.5 ? 1 : -1;
			int[] ks = this.dado(sm, 0, C_CRUZ) < 0.6 ? new int[] {0, 3 * sinal2, -3 * sinal2} : new int[] {3 * sinal2, -3 * sinal2, 0};
			for (int k : ks) {
				Eixo e = this.eixo(planta, !ns1, k);
				if (e != null && cruzam(e1, e, q)) {
					eixos.add(e);
					break;
				}
			}
		}
		if (quantas == 3 && eixos.size() == 2) {
			boolean ns3 = this.dado(sm, 0, C_PARALELA) < 0.5 ? ns1 : !ns1;
			List<Integer> ks = new ArrayList<>(List.of(3, -3, 6, -6));
			ks.sort(Comparator.comparingDouble(k -> this.dado(sm, k + 10, C_ORDEM_PARALELA)));
			for (int k : ks) {
				boolean usado = false;
				for (Eixo e : eixos) {
					usado |= e.norteSul() == ns3 && e.k() == k;
				}
				Eixo e3 = usado ? null : this.eixo(planta, ns3, k);
				if (e3 == null || planta.meiaDaLinha(ns3, k) < 0.6 * raio) {
					continue;
				}
				boolean cruza = false;
				for (Eixo e : eixos) {
					cruza |= e.norteSul() != ns3 && cruzam(e3, e, q);
				}
				if (cruza) {
					eixos.add(e3);
					break;
				}
			}
		}
		// as pontas: em 30% delas, a linha termina numa esquina entre 45% e 80% da ponta (mas depois dos cruzamentos)
		List<Eixo> aparados = new ArrayList<>();
		for (int i = 0; i < eixos.size(); i++) {
			Eixo e = eixos.get(i);
			int[] fim = {-e.menos(), e.mais()};
			for (int lado = 0; lado < 2; lado++) {
				if (this.dado(sm, i * 2 + lado, C_PONTA) >= 0.3) {
					continue;
				}
				int alvo = (int) Math.round(fim[lado] * (0.45 + 0.35 * this.dado(sm, i * 2 + lado, C_PONTA_ONDE)) / q) * q;
				int precisa = 2 * q;
				for (Eixo o : eixos) {
					if (o.norteSul() != e.norteSul() && cruzam(e, o, q)) {
						int canto = o.k() * q * (lado == 0 ? -1 : 1);
						if (canto > 0) {
							precisa = Math.max(precisa, canto + DEPOIS_DA_CAIXA);
						}
					}
				}
				fim[lado] = Math.min(fim[lado], Math.max(alvo, precisa));
			}
			aparados.add(new Eixo(e.norteSul(), e.k(), -fim[0], fim[1]));
		}
		return aparados;
	}

	/** O eixo da avenida (norteSul, k), com as pontas; null se não há avenida ali ou ela é curta demais. */
	private Eixo eixo(PlantaDaMetropole planta, boolean norteSul, int k) {
		if (!PlantaDaMetropole.avenida(k)) {
			return null;
		}
		int meia = planta.meiaDaLinha(norteSul, k);
		if (meia <= 0) {
			return null;
		}
		int raio = this.metropole.raio();
		int q = planta.q();
		int fim;
		if (k == 0) {
			fim = raio - FIM_CENTRAL;
		} else {
			double corda = (double) (raio - BORDA) * (raio - BORDA) - (double) k * q * k * q;
			fim = corda <= 0 ? 0 : Math.min(meia - FIM_OUTRA, (int) Math.floor(Math.sqrt(corda)));
		}
		return fim < 2 * q ? null : new Eixo(norteSul, k, -fim, fim);
	}

	/** Os eixos a e b (perpendiculares) se cruzam numa esquina com lugar para a caixa da estação e o rabicho dos dois lados? */
	private static boolean cruzam(Eixo a, Eixo b, int q) {
		int sa = b.k() * q;
		int sb = a.k() * q;
		return sa - DEPOIS_DA_CAIXA >= a.menos() && sa + DEPOIS_DA_CAIXA <= a.mais() && sb - DEPOIS_DA_CAIXA >= b.menos()
				&& sb + DEPOIS_DA_CAIXA <= b.mais();
	}

	/** A posição de grade mais perto de s: uma esquina (j·q) ou o meio da quadra (j·q + q/2). */
	private static int encostar(double s, int q) {
		int j = (int) Math.floor(s / q);
		int melhor = j * q;
		for (int c : new int[] {j * q, j * q + q / 2, (j + 1) * q}) {
			if (Math.abs(c - s) < Math.abs(melhor - s)) {
				melhor = c;
			}
		}
		return melhor;
	}

	/** Tudo depois da rede: as paradas, o perfil, as estações, os acessos e o estrago. */
	private void construir(PlantaDaMetropole planta, List<Eixo> eixos, Predicate<int[]> cabeLote) {
		long sm = this.semente;
		int q = planta.q();
		boolean ns1 = eixos.get(0).norteSul();
		// a classe de cada eixo e as cores
		Classe[] classes = new Classe[eixos.size()];
		for (int i = 0; i < eixos.size(); i++) {
			classes[i] = eixos.get(i).norteSul() == ns1 ? Classe.RASA : Classe.FUNDA;
		}
		if (eixos.size() == 1 && this.dado(sm, 0, C_FUNDA_SO) < 0.3) {
			classes[0] = Classe.FUNDA;
		}
		int[] cores = {0, 1, 2, 3};
		for (int i = 3; i > 0; i--) {
			int j = (int) (this.dado(sm, i, C_CORES) * (i + 1));
			int t = cores[i];
			cores[i] = cores[j];
			cores[j] = t;
		}
		// as paradas de cada eixo
		List<List<Parada>> paradas = new ArrayList<>();
		for (int i = 0; i < eixos.size(); i++) {
			paradas.add(this.paradas(eixos, i, q));
		}
		// o perfil: as rasas primeiro (a funda se prende nelas)
		Linha[] feitas = new Linha[eixos.size()];
		List<Integer> ordem = new ArrayList<>();
		for (int i = 0; i < eixos.size(); i++) {
			if (classes[i] == Classe.RASA) {
				ordem.add(i);
			}
		}
		for (int i = 0; i < eixos.size(); i++) {
			if (classes[i] == Classe.FUNDA) {
				ordem.add(i);
			}
		}
		for (int i : ordem) {
			feitas[i] = this.perfil(planta, eixos, i, classes, cores[i], paradas, feitas);
		}
		// as linhas que saíram, renumeradas, e as estações aceitas
		int[] numero = new int[eixos.size()];
		for (int i = 0; i < eixos.size(); i++) {
			numero[i] = -1;
			Linha l = feitas[i];
			if (l == null) {
				continue;
			}
			numero[i] = this.linhas.size();
			this.linhas.add(new Linha(this.linhas.size(), l.norteSul(), l.k(), l.eixo(), l.base(), l.de(), l.ate(), l.classe(), l.cor(),
					l.madeira(), l.topo(), l.asfalto(), l.semente(), l.bordas()));
		}
		for (int i = 0; i < eixos.size(); i++) {
			if (numero[i] < 0) {
				continue;
			}
			Linha l = this.linhas.get(numero[i]);
			for (Parada p : paradas.get(i)) {
				if (p.aceita) {
					this.estacoes.add(this.estacao(l, p));
				}
			}
		}
		// a baldeação: as duas estações do mesmo cruzamento se apontam
		for (int a = 0; a < this.estacoes.size(); a++) {
			Estacao ea = this.estacoes.get(a);
			Linha la = this.linhas.get(ea.linha());
			for (int b = 0; b < this.estacoes.size(); b++) {
				Estacao eb = this.estacoes.get(b);
				Linha lb = this.linhas.get(eb.linha());
				if (la.norteSul() != lb.norteSul() && ea.s() == lb.k() * q && eb.s() == la.k() * q) {
					this.estacoes.set(a, ea.comOutra(b));
					ea = this.estacoes.get(a);
				}
			}
		}
		// os acessos (a estação sem nenhum é recusada, menos a baldeação)
		this.acessos(planta, cabeLote);
		// o estrago
		for (Linha l : this.linhas) {
			this.estrago(planta, l, q);
		}
		// as caixas, para o chunk
		for (Linha l : this.linhas) {
			int xa = l.x(l.de() - 2, -LADO_DO_ACESSO - LARGURA_DO_ACESSO);
			int xb = l.x(l.ate() + 2, LADO_DO_ACESSO + LARGURA_DO_ACESSO);
			int za = l.z(l.de() - 2, -LADO_DO_ACESSO - LARGURA_DO_ACESSO);
			int zb = l.z(l.ate() + 2, LADO_DO_ACESSO + LARGURA_DO_ACESSO);
			this.caixas.add(new int[] {Math.min(xa, xb), Math.min(za, zb), Math.max(xa, xb), Math.max(za, zb)});
		}
		for (Acesso a : this.acessos) {
			this.caixas.add(new int[] {a.x0() - 1, a.z0() - 1, a.x1() + 1, a.z1() + 1});
		}
	}

	/** As paradas candidatas do eixo i (seção 2): a praça, os cruzamentos, as do meio e as de fora. */
	private List<Parada> paradas(List<Eixo> eixos, int i, int q) {
		Eixo e = eixos.get(i);
		long se = Povoados.mistura(this.semente ^ (i + 1) * 0x9E3779B97F4A7C15L);
		List<Parada> lista = new ArrayList<>();
		if (e.central()) {
			lista.add(new Parada(0, true, true));
		}
		for (int j = 0; j < eixos.size(); j++) {
			Eixo o = eixos.get(j);
			if (o.norteSul() == e.norteSul() || !cruzam(e, o, q)) {
				continue;
			}
			int s = o.k() * q;
			Parada achada = null;
			for (Parada p : lista) {
				if (p.s == s) {
					achada = p;
				}
			}
			if (achada == null) {
				achada = new Parada(s, false, true);
				lista.add(achada);
			}
			achada.outra = j;
		}
		lista.sort(Comparator.comparingInt(p -> p.s));
		// entre duas obrigatórias longe, as do meio
		List<Parada> meio = new ArrayList<>();
		for (int k = 0; k + 1 < lista.size(); k++) {
			int a = lista.get(k).s;
			int b = lista.get(k + 1).s;
			int g = b - a;
			if (g > 3 * q) {
				int quantas = (int) Math.round(g / (2.5 * q)) - 1;
				for (int t = 1; t <= quantas; t++) {
					meio.add(new Parada(encostar(a + (double) g * t / (quantas + 1), q), false, false));
				}
			}
		}
		lista.addAll(meio);
		if (lista.isEmpty()) {
			lista.add(new Parada(0, false, false));
		}
		lista.sort(Comparator.comparingInt(p -> p.s));
		// para fora, de 2, 2,5 ou 3 quarteirões, enquanto a caixa e o rabicho cabem
		int passo = 0;
		for (int sentido = -1; sentido <= 1; sentido += 2) {
			int s = sentido > 0 ? lista.get(lista.size() - 1).s : lista.get(0).s;
			while (true) {
				double u = this.dado(se, passo++, C_PASSO);
				double anda = u < 1 / 3.0 ? 2 * q : u < 2 / 3.0 ? 2.5 * q : 3 * q;
				int s2 = encostar(s + sentido * anda, q);
				if (sentido > 0 ? s2 + DEPOIS_DA_CAIXA > e.mais() : s2 - DEPOIS_DA_CAIXA < e.menos()) {
					break;
				}
				lista.add(new Parada(s2, false, false));
				s = s2;
			}
		}
		lista.sort(Comparator.comparingInt(p -> p.s));
		// sem duas caixas coladas: a não obrigatória perto demais de uma obrigatória, ou de uma que já ficou, sai
		List<Parada> limpas = new ArrayList<>();
		for (Parada p : lista) {
			if (p.obrigatoria) {
				limpas.add(p);
			}
		}
		for (Parada p : lista) {
			if (p.obrigatoria) {
				continue;
			}
			boolean perto = false;
			for (Parada o : limpas) {
				perto |= Math.abs(o.s - p.s) < ESPACO_MINIMO;
			}
			if (!perto) {
				limpas.add(p);
			}
		}
		limpas.sort(Comparator.comparingInt(p -> p.s));
		return limpas;
	}

	/**
	 * O perfil do eixo i (seção 3): o alvo, as faixas do túnel, a funda debaixo das rasas nos cruzamentos, e as estações
	 * presas uma a uma (o Envelope). Null se nem o túnel cabe.
	 */
	private Linha perfil(PlantaDaMetropole planta, List<Eixo> eixos, int i, Classe[] classes, int cor, List<List<Parada>> paradas, Linha[] feitas) {
		Eixo e = eixos.get(i);
		Classe c = classes[i];
		int q = planta.q();
		List<Parada> minhas = paradas.get(i);
		int de = minhas.get(0).s - DEPOIS_DA_CAIXA;
		int ate = minhas.get(minhas.size() - 1).s + DEPOIS_DA_CAIXA;
		int n = ate - de + 1;
		int base = e.norteSul() ? this.metropole.z() : this.metropole.x();
		int eixoDoMundo = (e.norteSul() ? this.metropole.x() : this.metropole.z()) + e.k() * q;
		double[] asfalto = new double[n];
		int[] h = new int[n];
		double[] alvo = new double[n];
		double[] lo = new double[n];
		double[] hi = new double[n];
		double[] sub = new double[Math.max(1, n - 1)];
		for (int r = 0; r < n; r++) {
			double a = planta.alturaNaLinha(e.norteSul(), e.k(), base + de + r + 0.5);
			if (Double.isNaN(a)) {
				return null;
			}
			asfalto[r] = a;
			h[r] = (int) Math.floor(a);
			alvo[r] = h[r] - c.alvo;
			lo[r] = h[r] - c.tunelAte;
			hi[r] = h[r] - c.tunelDe;
		}
		java.util.Arrays.fill(sub, SUBIDA);
		// a funda passa debaixo de cada rasa que cruza: o topo dela abaixo da laje de fundo da rasa
		List<int[]> pinos = new ArrayList<>();
		if (c == Classe.FUNDA) {
			for (int j = 0; j < eixos.size(); j++) {
				Linha r = feitas[j];
				if (r == null || classes[j] != Classe.RASA || r.norteSul() == e.norteSul()) {
					continue;
				}
				int sF = r.k() * q;
				int sR = e.k() * q;
				int menor = Integer.MAX_VALUE;
				for (int s = sR - 8; s <= sR + 8; s++) {
					if (s >= r.de() && s <= r.ate()) {
						menor = Math.min(menor, Math.floorDiv(r.topoEm(s), 16));
					}
				}
				if (menor == Integer.MAX_VALUE) {
					continue;
				}
				for (int s = sF - CRUZAMENTO; s <= sF + CRUZAMENTO; s++) {
					if (s >= de && s <= ate) {
						hi[s - de] = Math.min(hi[s - de], menor - DEBAIXO);
					}
				}
				// a baldeação: a rasa tem estação na esquina? então a funda se prende nela
				boolean comEstacao = false;
				for (Parada p : paradas.get(j)) {
					comEstacao |= p.aceita && p.s == sR;
				}
				if (comEstacao) {
					pinos.add(new int[] {sF, menor - DEBAIXO});
				}
			}
		}
		if (!Envelope.envoltoria(lo.clone(), hi.clone(), sub)) {
			return null;
		}
		// as estações, na ordem: (na funda) as baldeações, a praça, e as outras do centro para fora
		List<Parada> ordem = new ArrayList<>(minhas);
		ordem.sort(Comparator.comparingInt((Parada p) -> p.outra >= 0 && c == Classe.FUNDA ? 0 : p.praca ? 1 : 2).thenComparingInt(p -> Math.abs(p.s)));
		List<Integer> aceitas = new ArrayList<>();
		for (Parada p : ordem) {
			int pino = Integer.MIN_VALUE;
			if (c == Classe.FUNDA && p.outra >= 0) {
				for (int[] pn : pinos) {
					if (pn[0] == p.s) {
						pino = pn[1];
					}
				}
				if (pino == Integer.MIN_VALUE) {
					continue;   // a rasa não tem estação ali: a funda só passa por baixo
				}
			}
			int[] tentativas = p.obrigatoria ? new int[] {p.s} : new int[] {p.s, encostar(p.s - q / 2.0, q), encostar(p.s + q / 2.0, q)};
			for (int s : tentativas) {
				if (s - MEIA_CAIXA - 1 < de || s + MEIA_CAIXA + 1 > ate || pertoDeOutra(aceitas, s)) {
					continue;
				}
				if (c == Classe.FUNDA && pino == Integer.MIN_VALUE && cruzamentoPerto(eixos, i, s, q)) {
					continue;   // a caixa funda (com o mezanino) não cabe debaixo de uma rasa
				}
				double[] lo2 = lo.clone();
				double[] hi2 = hi.clone();
				double[] sub2 = sub.clone();
				int r0 = s - MEIA_CAIXA - de;
				int r1 = s + MEIA_CAIXA - de;
				for (int r = r0; r <= r1; r++) {
					if (pino != Integer.MIN_VALUE) {
						lo2[r] = Math.max(lo2[r], pino);
						hi2[r] = Math.min(hi2[r], pino);
					} else {
						lo2[r] = Math.max(lo2[r], h[r] - c.estacaoAte);
						hi2[r] = Math.min(hi2[r], h[r] - c.estacaoDe);
					}
					if (r < r1) {
						sub2[r] = 0;
					}
				}
				double[] lo3 = lo2.clone();
				double[] hi3 = hi2.clone();
				if (!Envelope.envoltoria(lo3, hi3, sub2)) {
					continue;
				}
				int rc = s - de;
				double v = meioBloco(lo3[rc], hi3[rc], alvo[rc]);
				if (Double.isNaN(v)) {
					continue;
				}
				for (int r = r0; r <= r1; r++) {
					lo2[r] = v;
					hi2[r] = v;
				}
				lo = lo2;
				hi = hi2;
				sub = sub2;
				p.s = s;
				p.aceita = true;
				p.topo = (int) Math.round(v * 16);
				aceitas.add(s);
				break;
			}
		}
		double[] lo3 = lo.clone();
		double[] hi3 = hi.clone();
		Envelope.envoltoria(lo3, hi3, sub);
		double[] cota = Envelope.limitar(alvo, lo3, hi3, sub);
		cota = greideLinear(cota, lo3, hi3, sub);
		int[] topo = new int[n];
		for (int r = 0; r < n; r++) {
			topo[r] = 2 * (int) Math.round(8 * cota[r]);
		}
		int[] bordas = new int[n + 1];
		for (int k = 0; k <= n; k++) {
			double b = k == 0 ? cota[0] : k == n ? cota[n - 1] : (cota[k - 1] + cota[k]) / 2;
			bordas[k] = (int) Math.round(16 * b);
		}
		// a rampa de cada fileira cabe no bloco (até 2 px: 1 em 8): o arredondamento de duas bordas com a subida inteira entre
		// elas (2 px) pode dar 3 por um resto de ponto flutuante; uma ida e uma volta acertam (a borda é a mesma dos dois donos)
		int rampaMaxima = GeometriaDoTrilho.RAMPA_DA_RETA;
		for (int k = 1; k <= n; k++) {
			bordas[k] = Math.max(bordas[k - 1] - rampaMaxima, Math.min(bordas[k - 1] + rampaMaxima, bordas[k]));
		}
		for (int k = n - 1; k >= 0; k--) {
			bordas[k] = Math.max(bordas[k + 1] - rampaMaxima, Math.min(bordas[k + 1] + rampaMaxima, bordas[k]));
		}
		long semente = Povoados.mistura(this.semente ^ (i + 1) * 0x632BE59BD9B4E019L);
		boolean madeira = this.dado(semente, 0, C_DORMENTE) < 0.2;
		return new Linha(i, e.norteSul(), e.k(), eixoDoMundo, base, de, ate, c, cor, madeira, topo, asfalto, semente, bordas);
	}

	/**
	 * O GREIDE LINEAR do metrô (a via contínua, o ajuste do dono de 07/10/2026; proposta do agente): a cota que segue a
	 * avenida (de degrau em degrau, com as lombadas de um bloco) vira o fio esticado no tubo [lo, hi] (já apertado pela
	 * envoltória), a até PerfilDoTrilho.FOLGA_DO_GREIDE dela, com as curvas verticais (RAIO_VERTICAL) que cabem no tubo, e
	 * as PONTA_PLANA fileiras de cada ponta planas num múltiplo de 2 px (o para-choque). Se as pontas não couberem, ficam
	 * como estavam. A estação continua plana (o tubo dela é um pino).
	 */
	static double[] greideLinear(double[] cota, double[] lo, double[] hi, double[] sub) {
		int n = cota.length;
		double[] lo4 = lo.clone();
		double[] hi4 = hi.clone();
		double[] base = cota;
		if (n > 2 * PONTA_PLANA + 2) {
			for (int ponta = 0; ponta < 2; ponta++) {
				int r = ponta == 0 ? 0 : n - PONTA_PLANA;
				// o múltiplo de 2 px mais perto da cota que cabe no tubo das fileiras da ponta
				double de = Double.NEGATIVE_INFINITY;
				double ate = Double.POSITIVE_INFINITY;
				for (int k = r; k < r + PONTA_PLANA; k++) {
					de = Math.max(de, lo4[k]);
					ate = Math.min(ate, hi4[k]);
				}
				double perto = Math.round(8 * cota[ponta == 0 ? 1 : n - 2]) / 8.0;
				double v = Double.NaN;
				for (double c : new double[] {perto, perto - 0.125, perto + 0.125, perto - 0.25, perto + 0.25}) {
					if (Double.isNaN(v) && c >= de - 1e-9 && c <= ate + 1e-9) {
						v = c;
					}
				}
				if (Double.isNaN(v)) {
					continue;
				}
				for (int k = r; k < r + PONTA_PLANA; k++) {
					lo4[k] = v;
					hi4[k] = v;
				}
			}
			if (Envelope.envoltoria(lo4, hi4, sub)) {
				base = Envelope.limitar(cota, lo4, hi4, sub);
			} else {
				lo4 = lo.clone();
				hi4 = hi.clone();
				Envelope.envoltoria(lo4, hi4, sub);
			}
		}
		// a saída de cada trecho plano preso (a estação, a ponta): a parábola de raio RAIO_DA_SAIDA em volta da altura dele
		// (k fileiras longe, até k²/2R acima ou abaixo): o greide sai do plano devagar, e o vagão parado na ponta da estação
		// não fica com uma roda dentro do trilho. Onde o tubo não deixa (a avenida cai logo depois), fica como estava
		double[] lo5 = lo4.clone();
		double[] hi5 = hi4.clone();
		for (int r = 0; r < n; r++) {
			if (hi4[r] - lo4[r] > 1e-9) {
				continue;
			}
			boolean preso = r > 0 && hi4[r - 1] - lo4[r - 1] <= 1e-9 || r + 1 < n && hi4[r + 1] - lo4[r + 1] <= 1e-9;
			if (!preso) {
				continue;
			}
			for (int k = 1; k <= SAIDA; k++) {
				for (int q : new int[] {r - k, r + k}) {
					if (q >= 0 && q < n && hi4[q] - lo4[q] > 1e-9) {
						double d = k * k / (2.0 * RAIO_DA_SAIDA);
						lo5[q] = Math.max(lo5[q], lo4[r] - d);
						hi5[q] = Math.min(hi5[q], lo4[r] + d);
					}
				}
			}
		}
		double[] lo6 = lo5.clone();
		double[] hi6 = hi5.clone();
		boolean cabe = Envelope.envoltoria(lo6, hi6, sub);
		for (int r = 0; r < n && cabe; r++) {
			cabe = base[r] >= lo6[r] - 2 && base[r] <= hi6[r] + 2;
		}
		if (cabe) {
			lo4 = lo6;
			hi4 = hi6;
			base = Envelope.limitar(base, lo4, hi4, sub);
		}
		double[] s = new double[n];
		double[] a = new double[n];
		double[] b = new double[n];
		for (int r = 0; r < n; r++) {
			s[r] = r;
			a[r] = Math.min(base[r], Math.max(lo4[r], base[r] - PerfilDoTrilho.FOLGA_DO_GREIDE));
			b[r] = Math.max(base[r], Math.min(hi4[r], base[r] + PerfilDoTrilho.FOLGA_DO_GREIDE));
		}
		double[][] fio = FioEsticado.esticar(s, a, b, base[0], base[n - 1]);
		double[] tLo = lo4;
		double[] tHi = hi4;
		double[][] curvas = FioEsticado.curvas(fio[0], fio[1], RAIO_VERTICAL, 0.5, 4, 1, (s0, s1, f) -> {
			for (int r = (int) Math.ceil(s0); r <= Math.floor(s1); r++) {
				double v = f.applyAsDouble(r);
				if (r >= 0 && r < n && (v < tLo[r] - 1e-9 || v > tHi[r] + 1e-9)) {
					return false;
				}
			}
			return true;
		});
		double[] saida = new double[n];
		for (int r = 0; r < n; r++) {
			saida[r] = Math.max(tLo[r], Math.min(tHi[r], interpolar(curvas[0], curvas[1], r)));
		}
		// a subida de fileira a fileira, por garantia (o fio e a curva já respeitam)
		return Envelope.limitar(saida, tLo, tHi, sub);
	}

	/** O valor em 'x' pela tabela (xs, ys), em linha reta; preso nas pontas. */
	private static double interpolar(double[] xs, double[] ys, double x) {
		if (x <= xs[0]) {
			return ys[0];
		}
		for (int i = 1; i < xs.length; i++) {
			if (x <= xs[i]) {
				return ys[i - 1] + (ys[i] - ys[i - 1]) * (x - xs[i - 1]) / (xs[i] - xs[i - 1]);
			}
		}
		return ys[ys.length - 1];
	}

	/** O valor de meio em meio bloco dentro de [lo, hi] mais perto do alvo; NaN se não há. */
	private static double meioBloco(double lo, double hi, double alvo) {
		double v = Math.max(lo, Math.min(hi, alvo));
		double baixo = Math.floor(v * 2) / 2;
		double cima = Math.ceil(v * 2) / 2;
		boolean b = baixo >= lo - 1e-9 && baixo <= hi + 1e-9;
		boolean c = cima >= lo - 1e-9 && cima <= hi + 1e-9;
		if (b && c) {
			return Math.abs(baixo - alvo) <= Math.abs(cima - alvo) ? baixo : cima;
		}
		return b ? baixo : c ? cima : Double.NaN;
	}

	private static boolean pertoDeOutra(List<Integer> aceitas, int s) {
		for (int a : aceitas) {
			if (Math.abs(a - s) < ESPACO_MINIMO) {
				return true;
			}
		}
		return false;
	}

	/** Alguma linha perpendicular cruza o eixo i a menos de uma caixa e o cruzamento da fileira s? */
	private static boolean cruzamentoPerto(List<Eixo> eixos, int i, int s, int q) {
		Eixo e = eixos.get(i);
		for (Eixo o : eixos) {
			if (o.norteSul() != e.norteSul() && Math.abs(o.k() * q - s) <= MEIA_CAIXA + CRUZAMENTO) {
				return true;
			}
		}
		return false;
	}

	/** A estação aceita, com os detalhes sorteados (seção 5: cada detalhe com chance; nenhum em todas). */
	private Estacao estacao(Linha l, Parada p) {
		long se = Povoados.mistura(l.semente() ^ (p.s * 0x9E3779B97F4A7C15L + 77));
		boolean caiu = !p.praca && this.dado(se, 0, C_PONTA_CAIDA) < 0.12;
		int ponta = caiu ? (this.dado(se, 0, C_QUAL_PONTA) < 0.5 ? -1 : 1) : 0;
		int comprimento = 8 + (int) (this.dado(se, 0, C_PONTA_COMPRIMENTO) * 7);
		return new Estacao(l.numero(), p.s, p.praca, -1, p.topo, this.dado(se, 0, C_PILARES) < 0.7, this.dado(se, 0, C_BANCOS) < 0.6,
				this.dado(se, 0, C_BILHETERIA) < 0.7, this.dado(se, 0, C_CATRACAS) < 0.5, this.dado(se, 0, C_FAIXA) < 0.85,
				this.dado(se, 0, C_LADO_DA_BILHETERIA) < 0.5 ? -1 : 1, ponta, comprimento, se);
	}

	// ----------------------------------------------------------------------------------------------- os acessos
	private void acessos(PlantaDaMetropole planta, Predicate<int[]> cabeLote) {
		int q = planta.q();
		List<int[]> reservadas = new ArrayList<>();
		// a ordem: a praça, as baldeações, e as outras do centro para fora
		List<Integer> ordem = new ArrayList<>();
		for (int k = 0; k < this.estacoes.size(); k++) {
			ordem.add(k);
		}
		ordem.sort(Comparator.comparingInt((Integer k) -> this.estacoes.get(k).naPraca() ? 0 : this.estacoes.get(k).baldeacao() ? 1 : 2)
				.thenComparingInt(k -> Math.abs(this.estacoes.get(k).s())));
		boolean[] recusada = new boolean[this.estacoes.size()];
		for (int k : ordem) {
			Estacao e = this.estacoes.get(k);
			Linha l = this.linhas.get(e.linha());
			if (l.classe() == Classe.FUNDA && e.baldeacao()) {
				continue;   // chega-se pela rasa de cima
			}
			double piso = l.classe() == Classe.RASA ? e.plataforma() : Math.floor(e.cota()) + 10;
			List<int[]> candidatos = new ArrayList<>();   // {lado, sentido, s0, naPraca}
			int querem;
			double u = this.dado(e.semente(), 0, C_QUANTOS_ACESSOS);
			if (e.naPraca()) {
				for (int lado = -1; lado <= 1; lado += 2) {
					for (int sentido = -1; sentido <= 1; sentido += 2) {
						candidatos.add(new int[] {lado, sentido, 0, 1});
					}
				}
				querem = u < 0.4 ? 2 : u < 0.75 ? 3 : 4;
			} else if (e.baldeacao()) {
				for (int lado = -1; lado <= 1; lado += 2) {
					for (int sentido = -1; sentido <= 1; sentido += 2) {
						candidatos.add(new int[] {lado, sentido, e.s() + sentido * LADO_DO_ACESSO, 0});
					}
				}
				querem = u < 0.4 ? 2 : u < 0.75 ? 3 : 4;
			} else {
				for (int lado = -1; lado <= 1; lado += 2) {
					candidatos.add(new int[] {lado, 0, 0, 0});
				}
				querem = u < 0.3 ? 1 : 2;
			}
			candidatos.sort(Comparator.comparingDouble(c -> this.dado(e.semente(), c[0] * 3 + c[1] + 5, C_ORDEM_DOS_ACESSOS)));
			int feitos = 0;
			for (int[] c : candidatos) {
				if (feitos >= querem) {
					break;
				}
				Acesso a = c[1] == 0 ? this.deslizar(planta, l, e, k, c[0], piso, cabeLote, reservadas)
						: c[3] == 1 ? this.naPraca(planta, l, e, k, c[0], c[1], piso, cabeLote, reservadas)
						: this.tentar(planta, l, e, k, c[0], c[1], c[2], false, false, piso, cabeLote, reservadas);
				if (a != null) {
					this.acessos.add(a);
					reservadas.add(new int[] {a.x0(), a.z0(), a.x1(), a.z1()});
					feitos++;
				}
			}
			if (feitos == 0 && e.naPraca()) {
				// a escada da praça não coube (a estação funda demais): a da avenida
				for (int lado = -1; lado <= 1 && feitos < 2; lado += 2) {
					Acesso a = this.deslizar(planta, l, e, k, lado, piso, cabeLote, reservadas);
					if (a != null) {
						this.acessos.add(a);
						reservadas.add(new int[] {a.x0(), a.z0(), a.x1(), a.z1()});
						feitos++;
					}
				}
			}
			recusada[k] = feitos == 0 && !e.baldeacao();
		}
		// as estações recusadas saem (os índices dos acessos e das baldeações são refeitos)
		List<Estacao> ficam = new ArrayList<>();
		int[] novo = new int[this.estacoes.size()];
		for (int k = 0; k < this.estacoes.size(); k++) {
			novo[k] = recusada[k] ? -1 : ficam.size();
			if (!recusada[k]) {
				ficam.add(this.estacoes.get(k));
			}
		}
		this.estacoes.clear();
		for (Estacao e : ficam) {
			this.estacoes.add(e.outra() >= 0 ? e.comOutra(novo[e.outra()]) : e);
		}
		List<Acesso> refeitos = new ArrayList<>();
		for (Acesso a : this.acessos) {
			refeitos.add(new Acesso(a.linha(), novo[a.estacao()], a.lado(), a.sentido(), a.s0(), a.naPraca(), a.piso(), a.degraus(),
					a.comprimento(), a.chao(), a.cobertura(), a.totem(), a.entulhado(), a.espalhado(), a.areia(), a.x0(), a.z0(), a.x1(), a.z1(),
					a.semente()));
		}
		this.acessos.clear();
		this.acessos.addAll(refeitos);
	}

	/**
	 * O acesso da estação da praça (07/10/2026, a rotatória): a escada de lado na avenida (as colunas 9 a 13), com o patamar de
	 * baixo deslizando do centro para fora, e a escada subindo para fora; o primeiro que cabe. Debaixo do círculo da rotatória a
	 * escada é coberta (tentar); ela abre no canto da praça ou, mais longe, no lote logo depois dele.
	 */
	private Acesso naPraca(PlantaDaMetropole planta, Linha l, Estacao e, int k, int lado, int sentido, double piso, Predicate<int[]> cabeLote,
			List<int[]> reservadas) {
		// primeiro a escada curta (sem os patamares do meio, o patamar de cima de 1 fileira: a da praça de antes), que cabe
		// inteira no canto da praça; depois a comprida, que sobe no lote logo depois dele
		for (boolean curta : new boolean[] {true, false}) {
			for (int d = PRACA_DE; d <= MEIA_CAIXA - 4; d++) {
				Acesso a = this.tentar(planta, l, e, k, lado, sentido, e.s() + sentido * d, true, curta, piso, cabeLote, reservadas);
				if (a != null) {
					return a;
				}
			}
		}
		return null;
	}

	/** O chão da coluna para a escada: o chão aplainado; debaixo do círculo da rotatória, um abaixo do asfalto (sempre coberta). */
	private static int chao(PlantaDaMetropole planta, int x, int z) {
		Rotatoria r = planta.rotatoria();
		return r != null ? r.chaoParaOMetro(x, z) : planta.chaoDaPlanta(x, z);
	}

	/**
	 * O acesso de lado na avenida, deslizando ao longo da caixa: o patamar de baixo (u de 0 a 2) dentro da plataforma, a
	 * escada subindo para um dos sentidos; o primeiro que cabe, das pontas da caixa para dentro.
	 */
	private Acesso deslizar(PlantaDaMetropole planta, Linha l, Estacao e, int k, int lado, double piso, Predicate<int[]> cabeLote,
			List<int[]> reservadas) {
		int primeiro = this.dado(e.semente(), lado + 7, C_ORDEM_DOS_ACESSOS) < 0.5 ? 1 : -1;
		for (int d = 0; d <= MEIA_CAIXA - 2; d++) {
			for (int sentido : new int[] {primeiro, -primeiro}) {
				// o patamar perto da ponta da caixa, com a escada subindo para fora dela
				int s0 = e.s() + sentido * (MEIA_CAIXA - 4 - d);
				Acesso a = this.tentar(planta, l, e, k, lado, sentido, s0, false, false, piso, cabeLote, reservadas);
				if (a != null) {
					return a;
				}
			}
		}
		return null;
	}

	/**
	 * Debaixo do círculo da rotatória a escada fica coberta? A mesma conta do PlanoDoMetro.acesso: o primeiro degrau aberto
	 * (o teto dele, y + 4, passaria do chão, na coluna do meio) e, em cada coluna, o piso do degrau (ou do patamar) com o vão
	 * de 3 e o teto abaixo do chão dela. Nenhuma coluna do círculo pode ficar na parte aberta (da fileira antes do primeiro
	 * degrau aberto, a da grade de través, até o totem): ali o PlanoDoMetro abre o céu e põe a grade, a cobertura e o totem.
	 */
	public static boolean coberta(Rotatoria rot, Linha l, int lado, int sentido, int s0, int f, int[] us, int comprimento, int[] chao) {
		if (rot == null) {
			return true;
		}
		int n = us.length;
		int uTopo = us[n - 1];
		int uAberto = uTopo;
		for (int i = 0; i < n; i++) {
			if (f + i + 4 > chao[Math.min(comprimento - 1, us[i]) * LARGURA_DO_ACESSO + 2]) {
				uAberto = us[i];
				break;
			}
		}
		int degrau = 0;
		for (int u = 0; u < comprimento; u++) {
			while (degrau + 1 < n && us[degrau + 1] <= u) {
				degrau++;
			}
			int pisoDaFileira = u < 3 ? f : f + degrau;
			for (int j = 0; j < LARGURA_DO_ACESSO; j++) {
				int s = s0 + sentido * u;
				int lj = lado * (LADO_DO_ACESSO + j);
				if (!rot.naRoda(l.x(s, lj), l.z(s, lj))) {
					continue;
				}
				if (u >= uAberto - 1 || pisoDaFileira + 4 > chao[u * LARGURA_DO_ACESSO + j]) {
					return false;
				}
			}
		}
		return true;
	}

	/** Os degraus (as fileiras u de cada um), com o patamar de 2 a cada PATAMAR degraus ou sem. */
	static int[] degraus(int n, boolean patamares) {
		int[] us = new int[n];
		for (int i = 0; i < n; i++) {
			us[i] = 3 + i + (patamares ? 2 * (i / PATAMAR) : 0);
		}
		return us;
	}

	/**
	 * O acesso, se couber: a escada no lote (lado, sentido, a fileira s0 do patamar de baixo). 'naPraca' marca o da estação da
	 * praça (a marca serve às contagens e às fotos); 'curta' é a escada sem os patamares do meio e com o patamar de cima de 1
	 * fileira (a da praça de antes), para caber no canto da praça. Debaixo do círculo da rotatória (07/10/2026), toda coluna da
	 * escada fica coberta (coberta): ali não há degrau aberto, patamar de cima, grade nem cobertura.
	 */
	private Acesso tentar(PlantaDaMetropole planta, Linha l, Estacao e, int k, int lado, int sentido, int s0, boolean naPraca, boolean curta,
			double piso, Predicate<int[]> cabeLote, List<int[]> reservadas) {
		// o patamar de baixo dentro da plataforma (fora das paredes das pontas da caixa)
		for (int u = 0; u <= 2; u++) {
			if (Math.abs(s0 + sentido * u - e.s()) > MEIA_CAIXA - 2) {
				return null;
			}
		}
		int ladoDe = LADO_DO_ACESSO;
		int f = (int) Math.floor(piso);
		int[] us = null;
		int n = 0;
		int g = chao(planta, l.x(s0 + sentido * 8, lado * (ladoDe + 2)), l.z(s0 + sentido * 8, lado * (ladoDe + 2)));
		for (int volta = 0; volta < 5; volta++) {
			n = g - f + 1;
			if (n < 4 || n > 24) {
				return null;
			}
			us = degraus(n, !curta);
			int uTopo = us[n - 1] + 1;
			int g2 = chao(planta, l.x(s0 + sentido * uTopo, lado * (ladoDe + 2)), l.z(s0 + sentido * uTopo, lado * (ladoDe + 2)));
			if (g2 == g) {
				break;
			}
			g = g2;
		}
		if (n != g - f + 1) {
			return null;
		}
		int comprimento = us[n - 1] + (curta ? 2 : 4);
		// o lote no mundo
		int xa = l.x(s0, lado * ladoDe);
		int xb = l.x(s0 + sentido * (comprimento - 1), lado * (ladoDe + LARGURA_DO_ACESSO - 1));
		int za = l.z(s0, lado * ladoDe);
		int zb = l.z(s0 + sentido * (comprimento - 1), lado * (ladoDe + LARGURA_DO_ACESSO - 1));
		int[] r = {Math.min(xa, xb), Math.min(za, zb), Math.max(xa, xb), Math.max(za, zb)};
		for (int[] o : reservadas) {
			if (r[2] + 1 >= o[0] && r[0] - 1 <= o[2] && r[3] + 1 >= o[1] && r[1] - 1 <= o[3]) {
				return null;
			}
		}
		int praca = PlantaDaMetropole.PRACA;
		if (curta && (r[0] < this.metropole.x() - praca || r[2] > this.metropole.x() + praca || r[1] < this.metropole.z() - praca
				|| r[3] > this.metropole.z() + praca)) {
			return null;   // a escada curta é a que cabe inteira no quadrado da praça (no canto)
		}
		double limite = this.metropole.raio() - LONGE_DA_BORDA;
		for (int[] canto : new int[][] {{r[0], r[1]}, {r[2], r[1]}, {r[0], r[3]}, {r[2], r[3]}}) {
			if (this.metropole.distancia(canto[0] + 0.5, canto[1] + 0.5) > limite) {
				return null;
			}
		}
		if (!cabeLote.test(r)) {
			return null;
		}
		int[] chao = new int[comprimento * LARGURA_DO_ACESSO];
		for (int u = 0; u < comprimento; u++) {
			for (int j = 0; j < LARGURA_DO_ACESSO; j++) {
				int s = s0 + sentido * u;
				int lj = lado * (ladoDe + j);
				chao[u * LARGURA_DO_ACESSO + j] = chao(planta, l.x(s, lj), l.z(s, lj));
			}
		}
		if (!coberta(planta.rotatoria(), l, lado, sentido, s0, f, us, comprimento, chao)) {
			return null;
		}
		long sa = Povoados.mistura(e.semente() ^ (lado * 131L + sentido * 17L + s0 * 0x9E3779B97F4A7C15L));
		double c = this.dado(sa, 0, C_COBERTURA);
		EstadoDaCobertura cobertura = c < 0.3 ? EstadoDaCobertura.INTEIRA : c < 0.55 ? EstadoDaCobertura.SEM_TETO
				: c < 0.75 ? EstadoDaCobertura.CAIDA : EstadoDaCobertura.SUMIDA;
		EstadoDoTotem totem = this.dado(sa, 0, C_TOTEM) >= 0.7 ? EstadoDoTotem.SEM
				: this.dado(sa, 0, C_TOTEM_CAIDO) < 0.25 ? EstadoDoTotem.CAIDO : EstadoDoTotem.DE_PE;
		return new Acesso(l.numero(), k, lado, sentido, s0, naPraca, piso, us, comprimento, chao, cobertura, totem,
				this.dado(sa, 0, C_ENTULHADO) < 0.2, this.dado(sa, 0, C_ESPALHADO) < 0.3, this.dado(sa, 0, C_AREIA) < 0.6, r[0], r[1], r[2], r[3],
				sa);
	}

	// ------------------------------------------------------------------------------------------------- o estrago
	/**
	 * O estrago da linha (seção 6 do estudo): a cada 96 blocos de túnel, um desabamento com a chance 0,12 + 0,3·(0,65 −
	 * estado), de 6 a 14 blocos: na rasa, CORTADO (35%), MONTE (35%) ou AFUNDAMENTO (30%, no meio da quadra; senão, monte);
	 * na funda, CORTADO (55%) ou MONTE (45%). Longe das caixas (8 blocos), das pontas e dos cruzamentos. E a cada 64, 12% de
	 * um pedaço de 6 a 20 sem trilho.
	 */
	private void estrago(PlantaDaMetropole planta, Linha l, int q) {
		double chance = 0.12 + 0.3 * (0.65 - this.estado);
		List<Estacao> daLinha = this.estacoesDa(l.numero());
		for (int w = Math.floorDiv(l.de(), 96); w <= Math.floorDiv(l.ate(), 96); w++) {
			if (this.dado(l.semente(), w, C_DESABAMENTO) >= chance) {
				continue;
			}
			int tamanho = 6 + (int) (this.dado(l.semente(), w, C_TAMANHO_DO_DESABAMENTO) * 9);
			int sorteado = w * 96 + (int) (this.dado(l.semente(), w, C_ONDE_DESABA) * (96 - tamanho));
			// o lugar sorteado na janela; se cai perto de uma caixa, de uma ponta ou de um cruzamento, escorrega pela janela
			// (de 8 em 8) até o primeiro lugar livre
			int s0 = Integer.MIN_VALUE;
			for (int k = 0; k < 96 && s0 == Integer.MIN_VALUE; k += 8) {
				int a = w * 96 + Math.floorMod(sorteado - w * 96 + k, 96 - tamanho + 1);
				if (a >= l.de() + 8 && a + tamanho - 1 <= l.ate() - 8 && longeDasCaixas(daLinha, a, a + tamanho - 1, 8)
						&& !this.pertoDeCruzamento(l, a, a + tamanho - 1, q, 12)) {
					s0 = a;
				}
			}
			if (s0 == Integer.MIN_VALUE) {
				continue;
			}
			int s1 = s0 + tamanho - 1;
			double u = this.dado(l.semente(), w, C_TIPO_DO_DESABAMENTO);
			// na rasa, três em dez abrem a pista (no meio da quadra: o desabamento escorrega até o meio mais perto)
			boolean rasa = l.classe() == Classe.RASA;
			TipoDeDesabamento tipo = u < (rasa ? 0.35 : 0.55) ? TipoDeDesabamento.CORTADO : u < (rasa ? 0.7 : 1) ? TipoDeDesabamento.MONTE
					: TipoDeDesabamento.AFUNDAMENTO;
			int lado = this.dado(l.semente(), w, C_LADO_DO_AFUNDAMENTO) < 0.5 ? -1 : 1;
			if (tipo == TipoDeDesabamento.AFUNDAMENTO) {
				int meio = Math.floorDiv(s0 + s1, 2 * q) * q + q / 2;
				int desliza = meio - (s0 + s1) / 2;
				// ⛑ 07/10/2026, a revisão: na linha do centro sem a estação da praça (nenhuma caixa o afasta), o meio da quadra
				// do centro (q/2) punha o buraco na boca da rotatória; debaixo do círculo dela nada abre o céu: vira monte
				Rotatoria rot = planta.rotatoria();
				int[] buraco = buracoDoAfundamento(l, (s0 + desliza + s1 + desliza) / 2, lado);
				if (meioDaQuadra(planta, l, meio) && s0 + desliza >= l.de() + 8
						&& s1 + desliza <= l.ate() - 8 && longeDasCaixas(daLinha, s0 + desliza, s1 + desliza, 8)
						&& !this.pertoDeCruzamento(l, s0 + desliza, s1 + desliza, q, 12)
						&& (rot == null || !rot.encostaNaRoda(buraco[0], buraco[1], buraco[2], buraco[3]))) {
					s0 += desliza;
					s1 += desliza;
				} else {
					tipo = TipoDeDesabamento.MONTE;
				}
			}
			this.desabamentos.add(new Desabamento(l.numero(), s0, s1, tipo, lado, Povoados.mistura(l.semente() ^ w * 0x632BE59BD9B4E019L)));
		}
		for (int w = Math.floorDiv(l.de(), 64); w <= Math.floorDiv(l.ate(), 64); w++) {
			if (this.dado(l.semente(), w, C_ARRANCADO) >= 0.12) {
				continue;
			}
			int tamanho = 6 + (int) (this.dado(l.semente(), w, C_TAMANHO_DO_ARRANCADO) * 15);
			int s0 = Math.max(l.de() + 1, w * 64 + (int) (this.dado(l.semente(), w, C_ONDE_ARRANCA) * (64 - tamanho)));
			int s1 = Math.min(l.ate() - 1, s0 + tamanho - 1);
			if (s1 >= s0) {
				this.arrancados.add(new Arrancado(l.numero(), s0, s1, this.dado(l.semente(), w, C_SO_LASTRO) < 0.4));
			}
		}
	}

	private static boolean longeDasCaixas(List<Estacao> estacoes, int s0, int s1, int folga) {
		for (Estacao e : estacoes) {
			if (s1 >= e.s() - MEIA_CAIXA - folga && s0 <= e.s() + MEIA_CAIXA + folga) {
				return false;
			}
		}
		return true;
	}

	/** Alguma outra linha cruza esta a menos de 'folga' das fileiras s0 a s1? */
	private boolean pertoDeCruzamento(Linha l, int s0, int s1, int q, int folga) {
		for (Linha o : this.linhas) {
			if (o.norteSul() != l.norteSul()) {
				int canto = o.k() * q;
				if (s1 >= canto - CRUZAMENTO - folga && s0 <= canto + CRUZAMENTO + folga) {
					return true;
				}
			}
		}
		return false;
	}

	/** A fileira s fica no meio da quadra (13 ou mais do eixo de toda rua que cruza: longe das faixas, dos semáforos e das placas)? */
	private static boolean meioDaQuadra(PlantaDaMetropole planta, Linha l, int s) {
		int q = planta.q();
		int j = Math.floorDiv(s, q);
		return s - j * q >= 13 && (j + 1) * q - s >= 13;
	}

	// ===================================================================== a base 10 (a decoração parte 3, a frente 1R; o esboço do commit de reserva da onda 1, 18/10/2026)
	// As consultas puras do metrô para os outros mods, no molde do cotaEm e do arrancadoEm: a decoração (o metro_na_decoracao da 1F) e o
	// Carros (o patinete no patamar, da 1C). A 1R pode acrescentar; trocar, só com o integrador.

	/** O que é cada chão do metrô para os outros mods. */
	public enum Chao {
		PLATAFORMA, ILHA, MEZANINO, PATAMAR, PASSAGEM, LASTRO
	}

	/** Uma célula de chão do metrô: (x, z), o y do bloco do piso (o objeto vai em y + 1), o que é, a linha e a estação (-1: nenhuma). */
	public record ChaoDoMetro(int x, int z, int y, Chao chao, int linha, int estacao) {
	}

	/** Uma parede de azulejo: a célula de ar (x, z) na frente dela, o y do piso, o rumo de quem olha para a parede (0 a 3), a altura livre. */
	public record ParedeDeAzulejo(int x, int z, int y, int rumo, int altura, Chao de) {
	}

	/**
	 * As células de chão do metrô cujo (x, z) cai no retângulo (a base 10: a frente 1R, 18/10/2026; ⚑ proposta do agente), pela conta (nunca
	 * o mundo): a PLATAFORMA da rasa (as colunas 4 a 7), a ILHA da funda (−2 a 2), o MEZANINO (o piso em Y + 9, até a coluna 7), o PATAMAR
	 * de baixo e o de cima de cada acesso (as colunas da escada), a PASSAGEM pela parede (as colunas 8 e 9 do patamar de baixo) e o LASTRO da
	 * via na caixa da estação. Ficam de fora as células com algo do metrô em cima: os bancos, a escada do mezanino e a da baldeação com a
	 * abertura, as catracas, a bilheteria, a laje de entulho, a luminária que pode cair, a ponta caída e o orelhão do mezanino. 'y' é o bloco
	 * do piso; na plataforma de meio bloco é a laje (naLaje: o objeto desenhado meio bloco abaixo); no LASTRO, o bloco do topo do lastro (o
	 * lastro inclinado da beira e o dono dos trilhos: nenhum tem a face de cima cheia), sem os pilares do meio. O conserto do metrô
	 * (30/10/2026): o LASTRO dava o y do ar de cima do lastro (o Y do PlanoDoMetro) e as colunas dos pilares; o PainelDeAnuncioTest agora
	 * confere também o lastro.
	 */
	public List<ChaoDoMetro> chaoEm(int x0, int z0, int x1, int z1) {
		List<ChaoDoMetro> l = new ArrayList<>();
		for (int k = 0; k < this.estacoes.size(); k++) {
			Estacao e = this.estacoes.get(k);
			Linha li = this.linhas.get(e.linha());
			if (!caixaEncosta(li, e.s() - MEIA_CAIXA, e.s() + MEIA_CAIXA, 8, x0, z0, x1, z1)) {
				continue;
			}
			boolean funda = li.classe() == Classe.FUNDA;
			int y = Math.floorDiv(e.topo(), 16);
			int piso = blocoDoPiso(e.plataforma());
			int lastro = blocoDoPiso(e.cota());
			for (int ds = -(MEIA_CAIXA - 1); ds <= MEIA_CAIXA - 1; ds++) {
				int s = e.s() + ds;
				for (int lado = -8; lado <= 8; lado++) {
					int x = li.x(s, lado);
					int z = li.z(s, lado);
					if (x < x0 || x > x1 || z < z0 || z > z1) {
						continue;
					}
					int a = Math.abs(lado);
					if (!funda && a >= 4 && a <= 7 && this.livreNaPlataforma(li, e, ds, lado, x, y, z)) {
						l.add(new ChaoDoMetro(x, z, piso, Chao.PLATAFORMA, e.linha(), k));
					} else if (funda && a <= 2 && this.livreNaIlha(e, ds, lado)) {
						l.add(new ChaoDoMetro(x, z, piso, Chao.ILHA, e.linha(), k));
					} else if ((!funda && a <= 3 || funda && a >= 3 && a <= 5) && (funda || !com.devilsden.ruinas.estrada.PlanoDoMetro.pilarDoMeio(e, ds, lado))) {
						// o bloco do topo do lastro (o conserto do metrô, 30/10/2026): era o y do ar de cima dele (o Y do PlanoDoMetro), um acima;
						// sem o pilar do meio da rasa (o concreto em cima do lastro)
						l.add(new ChaoDoMetro(x, z, lastro, Chao.LASTRO, e.linha(), k));
					}
					if (funda && !e.baldeacao() && a <= 7 && this.livreNoMezanino(li, e, ds, lado)) {
						l.add(new ChaoDoMetro(x, z, y + 9, Chao.MEZANINO, e.linha(), k));
					}
				}
			}
		}
		for (Acesso a : this.acessos) {
			Linha li = this.linhas.get(a.linha());
			int baixo = blocoDoPiso(a.piso());
			int uTopo = a.degraus()[a.degraus().length - 1];
			for (int u = 0; u < a.comprimento(); u++) {
				for (int j = -1; j <= 3; j++) {
					int s = a.s0() + a.sentido() * u;
					int lado = a.lado() * (a.ladoDe() + j);
					int x = li.x(s, lado);
					int z = li.z(s, lado);
					if (x < x0 || x > x1 || z < z0 || z > z1) {
						continue;
					}
					// a 2R (30/10/2026): o portão sanfonado, as catracas e a máquina da rasa ocupam a célula
					if (com.devilsden.ruinas.estrada.PlanoDoMetro.ocupadaNoAcesso2R(this, a, u, j)) {
						continue;
					}
					if (u <= 2 && j <= 0) {
						l.add(new ChaoDoMetro(x, z, baixo, Chao.PASSAGEM, a.linha(), a.estacao()));
					} else if (u <= 2 && j >= 1) {
						l.add(new ChaoDoMetro(x, z, baixo, Chao.PATAMAR, a.linha(), a.estacao()));
					} else if (j >= 1 && u >= uTopo + 2 && u <= a.comprimento() - 2) {
						l.add(new ChaoDoMetro(x, z, a.chaoEm(u, j), Chao.PATAMAR, a.linha(), a.estacao()));
					}
				}
			}
		}
		return l;
	}

	/**
	 * As paredes de azulejo na frente das células do retângulo (a base 10): a célula de ar (x, z) colada na parede, o bloco do piso dela, o
	 * rumo de quem olha para a parede (0 norte, 1 leste, 2 sul, 3 oeste), a altura livre do piso ao teto e o chão de que ela é (a PLATAFORMA
	 * da rasa e a prateleira da funda, as duas como PLATAFORMA; o MEZANINO). Ficam de fora as colunas da parede onde a parte 3 pôs o anúncio,
	 * a faixa do mapa, o número ou o orelhão (PlanoDoMetro.ocupadaNaParte3), as furadas pelos acessos e pela baldeação, e a ponta caída.
	 */
	public List<ParedeDeAzulejo> paredesEm(int x0, int z0, int x1, int z1) {
		List<ParedeDeAzulejo> l = new ArrayList<>();
		for (Estacao e : this.estacoes) {
			Linha li = this.linhas.get(e.linha());
			if (!caixaEncosta(li, e.s() - MEIA_CAIXA, e.s() + MEIA_CAIXA, 8, x0, z0, x1, z1)) {
				continue;
			}
			boolean funda = li.classe() == Classe.FUNDA;
			int y = Math.floorDiv(e.topo(), 16);
			for (int ds = -(MEIA_CAIXA - 1); ds <= MEIA_CAIXA - 1; ds++) {
				int s = e.s() + ds;
				for (int sinal = -1; sinal <= 1; sinal += 2) {
					int rumo = li.norteSul() ? (sinal > 0 ? 1 : 3) : (sinal > 0 ? 2 : 0);
					if (e.pontaCaida() != 0 && ds * e.pontaCaida() > MEIA_CAIXA - 3 - e.pontaComprimento()) {
						continue;
					}
					// a da plataforma: a rasa em ±8 (a célula em ±7), a funda e a baldeação em ±7 (a prateleira em ±6)
					int frente = funda ? 6 * sinal : 7 * sinal;
					int px = li.x(s, frente);
					int pz = li.z(s, frente);
					if (px >= x0 && px <= x1 && pz >= z0 && pz <= z1 && !com.devilsden.ruinas.estrada.PlanoDoMetro.ocupadaNaParte3(this, e, s, sinal, false)
							&& !this.furada(li, e, s, frente + sinal)) {
						int piso = funda ? blocoDoPiso(Math.floor((e.topo() / 16.0 + 1.5) * 2) / 2) : blocoDoPiso(e.plataforma());
						int teto = y + (funda && !e.baldeacao() ? 7 : 5);
						l.add(new ParedeDeAzulejo(px, pz, piso, rumo, teto - piso, Chao.PLATAFORMA));
					}
					// a do mezanino, em ±8 (a célula em ±7)
					if (funda && !e.baldeacao() && Math.abs(ds) <= 15) {
						int mx = li.x(s, 7 * sinal);
						int mz = li.z(s, 7 * sinal);
						if (mx >= x0 && mx <= x1 && mz >= z0 && mz <= z1 && !com.devilsden.ruinas.estrada.PlanoDoMetro.ocupadaNaParte3(this, e, s, sinal, true)
								&& !this.furada(li, e, s, 8 * sinal) && !(e.bancos() && (Math.abs(ds) == 2 || Math.abs(ds) == 3))) {
							l.add(new ParedeDeAzulejo(mx, mz, y + 9, rumo, 4, Chao.MEZANINO));
						}
					}
				}
			}
		}
		return l;
	}

	/** A célula de chão está na laje de meio bloco (a plataforma, a ilha, o patamar e a passagem da estação de piso em meio bloco)? */
	public boolean naLaje(ChaoDoMetro c) {
		if (c.chao() == Chao.MEZANINO || c.chao() == Chao.LASTRO || c.estacao() < 0 || c.estacao() >= this.estacoes.size()) {
			return false;
		}
		double p = this.estacoes.get(c.estacao()).plataforma();
		return p - Math.floor(p) >= 0.5 - 1e-9 && c.y() == (int) Math.floor(p + 1e-9);
	}

	/** O bloco do piso de topo p (de meio em meio bloco): a laje, no meio bloco; o bloco de baixo, no inteiro. */
	static int blocoDoPiso(double p) {
		int f = (int) Math.floor(p + 1e-9);
		return p - f >= 0.5 - 1e-9 ? f : f - 1;
	}

	/** A caixa das fileiras s0 a s1 da linha, até a coluna 'meia' de cada lado, encosta no retângulo? */
	private static boolean caixaEncosta(Linha li, int s0, int s1, int meia, int x0, int z0, int x1, int z1) {
		int xa = Math.min(li.x(s0, -meia), li.x(s1, meia));
		int xb = Math.max(li.x(s0, -meia), li.x(s1, meia));
		int za = Math.min(li.z(s0, -meia), li.z(s1, meia));
		int zb = Math.max(li.z(s0, -meia), li.z(s1, meia));
		return xb >= x0 && xa <= x1 && zb >= z0 && za <= z1;
	}

	/** Algum acesso da linha passa pela coluna (s, lado) (a regra do PlanoDoMetro.noAcesso), ou a baldeação a fura? */
	private boolean furada(Linha li, Estacao e, int s, int lado) {
		for (Acesso a : this.acessos) {
			if (a.linha() != li.numero()) {
				continue;
			}
			int u = (s - a.s0()) * a.sentido();
			int j = lado * a.lado() - a.ladoDe();
			if (u >= -1 && u <= a.comprimento() && j >= -2 && j < LARGURA_DO_ACESSO) {
				return true;
			}
		}
		return e.baldeacao() && Math.abs(s - e.s()) <= 4;
	}

	/** A célula da plataforma da rasa está livre (sem banco, entulho, a luminária que pode cair, o acesso e a ponta caída)? */
	private boolean livreNaPlataforma(Linha li, Estacao e, int ds, int lado, int x, int y, int z) {
		int a = Math.abs(lado);
		if (e.bancos() && a == 7 && (Math.floorMod(ds, 12) == 2 || Math.floorMod(ds, 12) == 3) || a == 5 && Math.floorMod(ds, 4) == 0) {
			return false;
		}
		double p = e.plataforma();
		if (p == Math.floor(p) && this.dado(this.semente ^ (x * 0x632BE59BD9B4E019L + y * 0x9E3779B97F4A7C15L), z, R_ENTULHO) < 0.025) {
			return false;
		}
		if (e.pontaCaida() != 0 && ds * e.pontaCaida() > MEIA_CAIXA - 3 - e.pontaComprimento()) {
			return false;
		}
		return !this.furada(li, e, e.s() + ds, lado);
	}

	/** A célula da ilha da funda está livre (sem as escadas do mezanino nem as da baldeação, a luminária que pode cair e a ponta caída)? */
	private boolean livreNaIlha(Estacao e, int ds, int lado) {
		int a = Math.abs(lado);
		int y = Math.floorDiv(e.topo(), 16);
		int f = (int) Math.floor(e.plataforma());
		int n = e.baldeacao() && e.outra() >= 0 ? (int) Math.floor(this.estacoes.get(e.outra()).plataforma()) - f + 2 : y + 10 - f;
		int de = e.baldeacao() ? 8 : 5;
		if (a <= 2 && Math.abs(ds) >= de && Math.abs(ds) <= de + n + 2 || a == 2 && Math.floorMod(ds, 4) == 2) {
			return false;
		}
		return !(e.pontaCaida() != 0 && ds * e.pontaCaida() > MEIA_CAIXA - 3 - e.pontaComprimento());
	}

	/** A célula do mezanino está livre (sem a escada e a abertura, as catracas, a bilheteria, os bancos, a luminária que pode cair, o orelhão)? */
	private boolean livreNoMezanino(Linha li, Estacao e, int ds, int lado) {
		int a = Math.abs(lado);
		int y = Math.floorDiv(e.topo(), 16);
		int n = y + 10 - (int) Math.floor(e.plataforma());
		if (a <= 2 && Math.abs(ds) >= 5 && Math.abs(ds) <= 6 + n || Math.abs(ds) == 17 || a == 4 && Math.floorMod(ds, 6) == 0) {
			return false;
		}
		if (e.bilheteria() && ds * e.ladoDaBilheteria() >= 18 && ds * e.ladoDaBilheteria() <= 22 && lado * e.ladoDaBilheteria() >= 4) {
			return false;
		}
		if (e.bancos() && a == 7 && (Math.abs(ds) == 2 || Math.abs(ds) == 3)) {
			return false;
		}
		// a 2R (30/10/2026): as máquinas de bilhetes encostadas na parede (e a tombada, uma coluna para dentro)
		if (a >= 6 && com.devilsden.ruinas.estrada.PlanoDoMetro.maquinaNoMezanino(this, e, ds, lado)) {
			return false;
		}
		if (a == 7 && com.devilsden.ruinas.estrada.PlanoDoMetro.ocupadaNaParte3(this, e, e.s() + ds, lado > 0 ? 1 : -1, true)
				&& ds == -1) {
			return false;
		}
		return !this.furada(li, e, e.s() + ds, lado > 0 ? 8 : -8) || a <= 6;
	}
}
