package com.devilsden.criaturas.genoma;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.devilsden.criaturas.corpo.Ossos;
import com.devilsden.criaturas.genoma.Genoma.Andar;
import com.devilsden.criaturas.genoma.Genoma.Boca;
import com.devilsden.criaturas.genoma.Genoma.Braco;
import com.devilsden.criaturas.genoma.Genoma.Broto;
import com.devilsden.criaturas.genoma.Genoma.Cabeca;
import com.devilsden.criaturas.genoma.Genoma.Direcao;
import com.devilsden.criaturas.genoma.Genoma.Espinha;
import com.devilsden.criaturas.genoma.Genoma.FaixaDaVoz;
import com.devilsden.criaturas.genoma.Genoma.Idade;
import com.devilsden.criaturas.genoma.Genoma.Lado;
import com.devilsden.criaturas.genoma.Genoma.Lugar;
import com.devilsden.criaturas.genoma.Genoma.Maos;
import com.devilsden.criaturas.genoma.Genoma.Onde;
import com.devilsden.criaturas.genoma.Genoma.Passo;
import com.devilsden.criaturas.genoma.Genoma.Pele;
import com.devilsden.criaturas.genoma.Genoma.Plano;
import com.devilsden.criaturas.genoma.Genoma.Quebra;
import com.devilsden.criaturas.genoma.Genoma.SomDoPasso;
import com.devilsden.criaturas.genoma.Genoma.TipoDeBoca;
import com.devilsden.criaturas.genoma.Genoma.TipoDeVestigio;
import com.devilsden.criaturas.genoma.Genoma.Tumor;
import com.devilsden.criaturas.genoma.Genoma.Vestigio;
import com.devilsden.criaturas.genoma.Genoma.Voz;
import com.devilsden.criaturas.genoma.Temperamentos.Temperamento;

/**
 * O SORTEIO do genoma pela semente (a Alpha jogável; o plano da Alpha, 2.1 "O genoma"; o genoma da Alpha é da V2, pacote 1, 20/11/2026: a
 * lista em {@code docs/design/estudos/alpha-jogavel/lista-v2.md}): conta pura, determinística, sem o mundo, a mesma em qualquer máquina.
 * <p>
 * O CONTRATO da V0, que fica: {@link #sortear(long)} dá o genoma e {@link #assinatura(long)} a assinatura grossa ({@link Assinaturas#de}); o
 * {@link #sementeDoUuid(UUID)} e o {@link #mistura(long)}. Toda semente em {@code long}.
 * <p>
 * <b>O sorteio:</b> cada grupo de genes tem o seu sal (a faixa da V2, {@code 0xA1FA_02NNL}, o SaisTest) e o seu fluxo (um SplitMix64), então
 * um gene novo, depois, não muda os outros; cada braço tem o fluxo do encaixe dele. <b>A idade puxa o resto</b> (a jovem pequena, de poucos
 * braços e rápida; a velha grande, de muitos braços e lenta). <b>A noite não entra aqui</b>: o cliente só recebe a semente e refaz o genoma
 * igual; o crescer pelas noites mora na escolha da semente ({@link Assinaturas#escolher}).
 * <p>
 * <b>As perguntas ao dono</b> que seguem o padrão do plano até a resposta, cada uma numa linha ({@code Q14_...} a {@code Q31_...}).
 */
public final class Genomas {
	// ---------------------------------------------------------------- as respostas do dono (o padrão do plano; trocável numa linha)

	/** Q14 (1ª parte): ela volta a MESMA na mesma noite, mas mudada a cada atordoamento (o toco, o broto, a crosta). Padrão: sim. */
	public static final boolean Q14_VOLTA_MUDADA = true;
	/** Q14 (2ª parte): as criaturas das noites tardias crescem (maiores, mais braços). Padrão: sim. */
	public static final boolean Q14_CRESCER_PELAS_NOITES = true;
	/** Q26: os 5 temperamentos. Padrão: sim (desligado, o sorteio fica e a V4 e a V6 os ignoram). */
	public static final boolean Q26_TEMPERAMENTOS = true;
	/** Q27: o timbre de alarme da família como chance (60 a 80%), as outras com o alarme só delas. Padrão: sim (desligado: todas o têm). */
	public static final boolean Q27_TIMBRE_COMO_CHANCE = true;
	/** Q30: os planos do corpo da Alpha (o trailer, a aranha e a arrastada). Padrão: sim (desligado: só o do trailer). */
	public static final boolean Q30_PLANOS = true;
	/** Q30: as cabeças raras (nenhuma ou duas). Padrão: sim (desligado: sempre uma). */
	public static final boolean Q30_CABECAS_RARAS = true;
	/** Q31: o vestígio do hospedeiro (a bota, o capacete, a alça), preto e raro. Padrão: sim. */
	public static final boolean Q31_VESTIGIO = true;

	// ---------------------------------------------------------------- os sais (a V0: 0xA1FA_00NN; a V2: 0xA1FA_02NN, de 00 a 7F)

	static final long SAL_UUID = 0xA1FA_0002L;
	static final long SAL_IDADE = 0xA1FA_0200L;
	static final long SAL_PLANO = 0xA1FA_0201L;
	static final long SAL_TAMANHO = 0xA1FA_0202L;
	static final long SAL_VELOCIDADE = 0xA1FA_0203L;
	static final long SAL_BRACOS = 0xA1FA_0204L;
	static final long SAL_BRACO = 0xA1FA_0205L;
	static final long SAL_MAOS = 0xA1FA_0206L;
	static final long SAL_QUEBRA = 0xA1FA_0207L;
	static final long SAL_CABECA = 0xA1FA_0208L;
	static final long SAL_BOCA = 0xA1FA_0209L;
	static final long SAL_MASSA = 0xA1FA_020AL;
	static final long SAL_TUMORES = 0xA1FA_020BL;
	static final long SAL_LADO = 0xA1FA_020CL;
	static final long SAL_FORMA = 0xA1FA_020DL;
	static final long SAL_PASSO = 0xA1FA_020EL;
	static final long SAL_ESPINHA = 0xA1FA_020FL;
	static final long SAL_BROTOS = 0xA1FA_0210L;
	static final long SAL_PELE = 0xA1FA_0211L;
	static final long SAL_VOZ = 0xA1FA_0212L;
	static final long SAL_TEMPERAMENTO = 0xA1FA_0213L;
	static final long SAL_ESCALADOR = 0xA1FA_0214L;
	static final long SAL_CAVADORA = 0xA1FA_0215L;
	static final long SAL_VESTIGIO = 0xA1FA_0216L;

	/** O passo do SplitMix64 (a razão áurea em 64 bits). */
	static final long DOURADO = 0x9E3779B97F4A7C15L;
	/** O espalhador do fluxo de cada encaixe (uma constante ímpar qualquer, longe da áurea). */
	static final long POR_ENCAIXE = 0x632BE59BD9B4E019L;

	// ---------------------------------------------------------------- os limites (o contrato da V0 e o da V2)

	public static final float ESCALA_MIN = Genoma.ESCALA_MIN;
	public static final float ESCALA_MAX = Genoma.ESCALA_MAX;
	public static final float VELOCIDADE_MIN = 0.92F;
	public static final float VELOCIDADE_MAX = 1.08F;
	public static final int BRACOS_MIN = 2;
	public static final int BRACOS_MAX = 9;
	public static final int TUMORES_MAX = 12;
	public static final int BROTOS_MAX = 3;

	// ---------------------------------------------------------------- os pesos (em %, PROPOSTA; a lista da V2 diz o mínimo e o teto de cada um)

	static final int[] PESOS_IDADE = {30, 45, 25};
	static final int[] PESOS_PLANO = {62, 21, 17};
	static final int[] PESOS_LADO = {30, 30, 20, 20};
	/** As 5 faixas do tamanho: pequena, média-pequena, média, grande, gigante (por idade). */
	static final float[] FAIXAS_DO_TAMANHO = {0.70F, 0.85F, 0.95F, 1.10F, 1.25F, 1.40F};
	static final int[][] PESOS_TAMANHO = {{28, 32, 30, 9, 1}, {8, 20, 44, 24, 4}, {3, 10, 32, 45, 10}};
	static final float[][] VELOCIDADE_POR_IDADE = {{1.00F, 1.08F}, {0.95F, 1.05F}, {0.92F, 1.00F}};
	/** O trailer: de 2 a 9 braços. */
	static final int[] PESOS_BRACOS_TRAILER = {6, 10, 17, 20, 19, 13, 9, 6};
	/** Os apoios da aranha (6, 7, 8) e da arrastada (2, 3, 4). */
	static final int[] PESOS_APOIOS = {35, 40, 25};
	static final float CHANCE_IDADE_NOS_BRACOS = 0.30F;
	static final float CHANCE_IDADE_NOS_APOIOS = 0.25F;
	static final float CHANCE_EXTRA_ARANHA = 0.25F;
	static final float CHANCE_EXTRA_ARRASTADA = 0.30F;
	/** Os pesos dos 12 encaixes (na ordem de {@link Genoma#ENCAIXES}) por plano; 0 é "não pode". */
	static final int[] ENCAIXES_TRAILER = {10, 10, 8, 8, 6, 6, 4, 4, 3, 3, 2, 2};
	static final int[] ENCAIXES_ARANHA = {9, 9, 9, 9, 4, 4, 4, 4, 9, 9, 0, 0};
	static final int[] ENCAIXES_ARANHA_EXTRA = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1};
	static final int[] ENCAIXES_ARRASTADA = {10, 10, 0, 0, 6, 6, 0, 0, 0, 0, 0, 4};
	static final int[] ENCAIXES_ARRASTADA_EXTRA = {0, 0, 4, 4, 0, 0, 3, 3, 0, 0, 3, 0};
	static final int[] PESOS_SEGMENTOS = {10, 22, 33, 22, 13};
	/** As 3 faixas do comprimento do braço (curto, médio, longo), por idade. */
	static final float[] FAIXAS_DO_COMPRIMENTO = {0.60F, 0.85F, 1.20F, 1.60F};
	static final int[][] PESOS_COMPRIMENTO = {{30, 50, 20}, {22, 50, 28}, {15, 45, 40}};
	static final int[] PESOS_DEDOS = {8, 17, 25, 22, 15, 8, 5};
	static final int[] PESOS_ONDE = {8, 37, 33, 22};
	/** A frente 45, o lado 35 (a esquerda e a direita, metade cada), trás 20 (em meios por cento). */
	static final int[] PESOS_DIRECAO = {90, 35, 35, 40};
	static final int[] PESOS_NUMERO_DE_CABECAS = {3, 94, 3};
	static final int[] PESOS_LUGAR = {52, 16, 16, 16};
	/** As 4 faixas do giro: 60-90, 90-120, 120-150, 150-180. */
	static final int[] PESOS_GIRO = {20, 28, 28, 24};
	static final int[] PESOS_PESCOCO = {8, 16, 30, 22, 15, 9};
	static final int[] PESOS_BOCA = {45, 20, 15, 20};
	/** As 3 faixas da massa (magra, média, inchada), por idade. */
	static final float[] FAIXAS_DA_MASSA = {0.75F, 0.90F, 1.10F, 1.35F};
	static final int[][] PESOS_MASSA = {{35, 50, 15}, {22, 48, 30}, {15, 45, 40}};
	static final int[] PESOS_TUMORES = {14, 8, 9, 9, 9, 9, 8, 7, 7, 6, 5, 4, 5};
	static final float CHANCE_IDADE_NOS_TUMORES = 0.40F;
	/** O passo: curto (3-6 px), médio (6-9), longo (9-12). */
	static final int[] PESOS_PASSO = {33, 40, 27};
	static final float CHANCE_MANCO = 0.15F;
	static final int[] PESOS_VERTEBRAS = {22, 38, 40};
	static final float CHANCE_ESPINHOS = 0.65F;
	static final float CHANCE_COSTELAS = 0.30F;
	static final int[] PESOS_BROTOS = {28, 36, 24, 12};
	static final int[] PESOS_FAIXA_DA_VOZ = {27, 26, 25, 22};
	static final float[][] TOM_POR_IDADE = {{0.95F, 1.25F}, {0.85F, 1.15F}, {0.75F, 1.05F}};
	static final int[] PESOS_SOM_DO_PASSO = {40, 30, 30};
	/** O timbre de alarme da família (60 a 80%; o pedido da V2, 4.3). */
	static final float CHANCE_TIMBRE = 0.70F;
	static final int ALARMES = 16;
	static final float[] CHANCE_ESCALADOR = {0.30F, 0.70F, 0.15F};
	static final float[] CHANCE_CAVADORA = {0.40F, 0.15F, 0.70F};
	/** O vestígio: nenhum, a bota, o capacete, a alça (em décimos de por cento: 4% ao todo). */
	static final int[] PESOS_VESTIGIO = {960, 15, 15, 10};

	private Genomas() {
	}

	// ---------------------------------------------------------------- o sorteio

	/** O genoma da semente (o mesmo para a mesma semente, em qualquer máquina). */
	public static Genoma sortear(long semente) {
		Idade idade = Idade.values()[new Sorteio(semente, SAL_IDADE).pesos(PESOS_IDADE)];
		Plano plano = Q30_PLANOS ? Plano.values()[new Sorteio(semente, SAL_PLANO).pesos(PESOS_PLANO)] : Plano.TRAILER;
		Lado lado = Lado.values()[new Sorteio(semente, SAL_LADO).pesos(PESOS_LADO)];
		int forma = switch (lado) {
			case NENHUM -> 0;
			case ESQUERDA -> 1;
			case DIREITA -> 2;
			case OS_DOIS -> new Sorteio(semente, SAL_FORMA).ate(Genoma.FORMAS);
		};

		Sorteio r = new Sorteio(semente, SAL_TAMANHO);
		float escala = r.faixa(FAIXAS_DO_TAMANHO, r.pesos(PESOS_TAMANHO[idade.ordinal()]));
		r = new Sorteio(semente, SAL_VELOCIDADE);
		float velocidade = r.entre(VELOCIDADE_POR_IDADE[idade.ordinal()][0], VELOCIDADE_POR_IDADE[idade.ordinal()][1]);

		r = new Sorteio(semente, SAL_MAOS);
		Maos maos = new Maos(2 + r.pesos(PESOS_DEDOS), r.entre(1.5F, 6.0F), r.chance(0.60F), r.chance(0.50F));
		List<Braco> bracos = sortearBracos(semente, plano, idade, lado, maos);

		Quebra quebra = sortearQuebra(semente);
		Cabeca cabeca = sortearCabeca(semente);
		r = new Sorteio(semente, SAL_BOCA);
		TipoDeBoca tipoDeBoca = TipoDeBoca.values()[r.pesos(PESOS_BOCA)];
		float anguloDaBoca = r.entre(10.0F, 60.0F);
		Boca boca = cabeca.numero() == 0 ? new Boca(TipoDeBoca.NO_PEITO, 0.0F)
				: new Boca(tipoDeBoca, tipoDeBoca == TipoDeBoca.PENDURADA ? anguloDaBoca : 0.0F);

		r = new Sorteio(semente, SAL_MASSA);
		float massa = r.faixa(FAIXAS_DA_MASSA, r.pesos(PESOS_MASSA[idade.ordinal()]));
		List<Tumor> tumores = sortearTumores(semente, idade, lado, bracos, cabeca);
		Passo passo = sortearPasso(semente, plano, bracos);
		Espinha espinha = sortearEspinha(semente);
		List<Broto> brotos = sortearBrotos(semente, lado, bracos);

		r = new Sorteio(semente, SAL_PELE);
		Pele pele = new Pele(r.ate(8), r.unidade(), r.unidade(), 10 + r.ate(31));

		r = new Sorteio(semente, SAL_VOZ);
		FaixaDaVoz faixa = FaixaDaVoz.values()[r.pesos(PESOS_FAIXA_DA_VOZ)];
		float tom = r.entre(TOM_POR_IDADE[idade.ordinal()][0], TOM_POR_IDADE[idade.ordinal()][1]);
		float ritmo = r.entre(0.7F, 1.3F);
		SomDoPasso somDoPasso = SomDoPasso.values()[r.pesos(PESOS_SOM_DO_PASSO)];
		boolean timbre = r.chance(CHANCE_TIMBRE) || !Q27_TIMBRE_COMO_CHANCE;
		Voz voz = new Voz(faixa, tom, ritmo, somDoPasso, timbre, r.ate(ALARMES));

		Temperamento temperamento = Temperamento.values()[new Sorteio(semente, SAL_TEMPERAMENTO).pesos(Temperamentos.PESOS)];
		boolean escalador = new Sorteio(semente, SAL_ESCALADOR).chance(CHANCE_ESCALADOR[plano.ordinal()]);
		boolean cavadora = new Sorteio(semente, SAL_CAVADORA).chance(CHANCE_CAVADORA[plano.ordinal()]);
		Vestigio vestigio = sortearVestigio(semente, bracos);

		float maior = 0.0F;
		for (Braco b : bracos) {
			maior = Math.max(maior, b.comprimento());
		}
		float alcance = (1.0F + 0.8F * Math.max(0.0F, maior - 1.0F) + (plano == Plano.ARANHA ? 0.3F : 0.0F)) * escala;

		return new Genoma(semente, forma, escala, velocidade, alcance, escalador, plano, idade, bracos, quebra, cabeca, boca, massa, tumores, lado,
				passo, maos, espinha, brotos, pele, voz, temperamento, cavadora, vestigio);
	}

	/** Os braços: o número e os encaixes pelo plano (e a idade, e o lado), cada braço do fluxo do encaixe dele; na ordem dos encaixes. */
	static List<Braco> sortearBracos(long semente, Plano plano, Idade idade, Lado lado, Maos maos) {
		Sorteio r = new Sorteio(semente, SAL_BRACOS);
		int velha = idade == Idade.VELHA ? 1 : idade == Idade.JOVEM ? -1 : 0;
		boolean[] escolhidos = new boolean[Genoma.ENCAIXES.size()];
		boolean[] apoio = new boolean[Genoma.ENCAIXES.size()];
		switch (plano) {
			case TRAILER -> {
				int n = BRACOS_MIN + r.pesos(PESOS_BRACOS_TRAILER);
				if (velha != 0 && r.chance(CHANCE_IDADE_NOS_BRACOS)) {
					n = Math.max(BRACOS_MIN, Math.min(BRACOS_MAX, n + velha));
				}
				escolher(r, ENCAIXES_TRAILER, lado, n, escolhidos);
				for (int i = 0; i < escolhidos.length; i++) {
					char c = Genoma.ENCAIXES.get(i).charAt(0);
					apoio[i] = escolhidos[i] && (c == 'a' || c == 'b' || c == 'e');
				}
			}
			case ARANHA -> {
				int n = 6 + r.pesos(PESOS_APOIOS);
				if (velha != 0 && r.chance(CHANCE_IDADE_NOS_APOIOS)) {
					n = Math.max(6, Math.min(8, n + velha));
				}
				escolher(r, ENCAIXES_ARANHA, lado, n, escolhidos);
				System.arraycopy(escolhidos, 0, apoio, 0, escolhidos.length);
				if (r.chance(CHANCE_EXTRA_ARANHA)) {
					escolher(r, ENCAIXES_ARANHA_EXTRA, lado, 1, escolhidos);
				}
			}
			case ARRASTADA -> {
				int n = 2 + r.pesos(PESOS_APOIOS);
				if (velha != 0 && r.chance(CHANCE_IDADE_NOS_APOIOS)) {
					n = Math.max(2, Math.min(4, n + velha));
				}
				escolher(r, ENCAIXES_ARRASTADA, lado, n, escolhidos);
				System.arraycopy(escolhidos, 0, apoio, 0, escolhidos.length);
				if (r.chance(CHANCE_EXTRA_ARRASTADA)) {
					escolher(r, ENCAIXES_ARRASTADA_EXTRA, lado, 1, escolhidos);
				}
			}
		}
		List<Braco> bracos = new ArrayList<>();
		for (int i = 0; i < escolhidos.length; i++) {
			if (escolhidos[i]) {
				bracos.add(sortearBraco(semente, i, idade, maos, apoio[i]));
			}
		}
		return List.copyOf(bracos);
	}

	/** Escolhe {@code n} encaixes ainda livres pelos pesos (× 1,5 do lado do gene, × 0,75 do outro), sem repetir. */
	static void escolher(Sorteio r, int[] pesosDoPlano, Lado lado, int n, boolean[] escolhidos) {
		int[] pesos = new int[pesosDoPlano.length];
		for (int i = 0; i < pesos.length; i++) {
			if (escolhidos[i]) {
				continue;
			}
			int l = Genoma.ladoDoEncaixe(Genoma.ENCAIXES.get(i));
			int fator = 4;
			if (lado == Lado.ESQUERDA && l != 0) {
				fator = l > 0 ? 6 : 3;
			} else if (lado == Lado.DIREITA && l != 0) {
				fator = l < 0 ? 6 : 3;
			}
			pesos[i] = pesosDoPlano[i] * fator;
		}
		for (int k = 0; k < n; k++) {
			int total = 0;
			for (int p : pesos) {
				total += p;
			}
			if (total == 0) {
				return;
			}
			int i = r.pesos(pesos);
			escolhidos[i] = true;
			pesos[i] = 0;
		}
	}

	/** Um braço, do fluxo do encaixe dele (o mesmo encaixe dá o mesmo braço, qualquer que seja o número de braços). */
	static Braco sortearBraco(long semente, int indice, Idade idade, Maos maos, boolean apoio) {
		Sorteio r = new Sorteio(semente ^ (indice + 1) * POR_ENCAIXE, SAL_BRACO);
		int segmentos = 2 + r.pesos(PESOS_SEGMENTOS);
		float comprimento = r.faixa(FAIXAS_DO_COMPRIMENTO, r.pesos(PESOS_COMPRIMENTO[idade.ordinal()]));
		float grossura = r.entre(0.70F, 1.40F);
		float frente = r.entre(-25.0F, 25.0F);
		float ladoDoBraco = r.entre(-20.0F, 20.0F);
		int dedos = Math.max(2, Math.min(8, maos.dedos() + (r.pesos(new int[] {25, 50, 25}) - 1)));
		return new Braco(Genoma.ENCAIXES.get(indice), segmentos, comprimento, grossura, frente, ladoDoBraco, dedos, apoio);
	}

	static Quebra sortearQuebra(long semente) {
		Sorteio r = new Sorteio(semente, SAL_QUEBRA);
		Onde onde = Onde.values()[r.pesos(PESOS_ONDE)];
		float quanto = r.entre(20.0F, 110.0F);
		Direcao direcao = Direcao.values()[r.pesos(PESOS_DIRECAO)];
		float torcao = r.entre(0.0F, 60.0F) * (r.chance(0.5F) ? 1 : -1);
		return onde == Onde.NENHUMA ? new Quebra(onde, 0.0F, Direcao.FRENTE, torcao) : new Quebra(onde, quanto, direcao, torcao);
	}

	static Cabeca sortearCabeca(long semente) {
		Sorteio r = new Sorteio(semente, SAL_CABECA);
		int numero = r.pesos(PESOS_NUMERO_DE_CABECAS);
		if (!Q30_CABECAS_RARAS) {
			numero = 1;
		}
		Lugar lugar = Lugar.values()[r.pesos(PESOS_LUGAR)];
		int faixaDoGiro = r.pesos(PESOS_GIRO);
		float giro = r.entre(60.0F + 30.0F * faixaDoGiro, 90.0F + 30.0F * faixaDoGiro) * (r.chance(0.5F) ? 1 : -1);
		int pescoco = r.pesos(PESOS_PESCOCO);
		float pescocoPx = Math.min(12.0F, pescoco * r.entre(1.6F, 2.8F));
		if (numero == 0) {
			return new Cabeca(0, Lugar.EM_CIMA, 0.0F, 0, 0.0F);
		}
		return new Cabeca(numero, lugar, giro, pescoco, pescocoPx);
	}

	/** Os tumores: o número pela idade; cada um num osso (do lado do gene em 70%), com o tamanho e a peça. */
	static List<Tumor> sortearTumores(long semente, Idade idade, Lado lado, List<Braco> bracos, Cabeca cabeca) {
		Sorteio r = new Sorteio(semente, SAL_TUMORES);
		int n = r.pesos(PESOS_TUMORES);
		if (idade != Idade.ADULTA && r.chance(CHANCE_IDADE_NOS_TUMORES)) {
			n = Math.max(0, Math.min(TUMORES_MAX, n + (idade == Idade.VELHA ? 2 : -2)));
		}
		boolean temCabeca = cabeca.numero() > 0;
		int[] pesosDoOsso = {30, 30, 15, temCabeca ? 8 : 0, temCabeca ? 7 : 0, bracos.isEmpty() ? 0 : 10};
		List<Tumor> tumores = new ArrayList<>();
		for (int i = 0; i < n; i++) {
			int o = r.pesos(pesosDoOsso);
			String osso = switch (o) {
				case 0 -> Ossos.TRONCO_B;
				case 1 -> Ossos.TRONCO_A;
				case 2 -> Ossos.QUADRIL;
				case 3 -> Ossos.PESCOCO_A;
				case 4 -> Ossos.CABECA;
				default -> Ossos.braco(bracos.get(r.ate(bracos.size())).encaixe(), 1);
			};
			float aoLongo = r.entre(0.1F, 0.9F);
			float emVolta = emVoltaDoLado(r, lado);
			tumores.add(new Tumor(osso, aoLongo, emVolta, r.entre(1.5F, 6.0F), r.ate(4)));
		}
		return List.copyOf(tumores);
	}

	/** Em volta do osso, do lado do gene em 70% (a esquerda em 0,25, a direita em 0,75, ±0,2); senão ao acaso. */
	static float emVoltaDoLado(Sorteio r, Lado lado) {
		boolean doLado = r.chance(0.70F);
		float u = r.unidade();
		float desvio = r.entre(-0.2F, 0.2F);
		float centro = switch (lado) {
			case ESQUERDA -> 0.25F;
			case DIREITA -> 0.75F;
			case OS_DOIS -> u < 0.5F ? 0.25F : 0.75F;
			case NENHUM -> -1.0F;
		};
		if (!doLado || centro < 0.0F) {
			return u;
		}
		float v = centro + desvio;
		return v - (float) Math.floor(v);
	}

	static Passo sortearPasso(long semente, Plano plano, List<Braco> bracos) {
		Sorteio r = new Sorteio(semente, SAL_PASSO);
		int ordem = r.ate(720);
		float noChao = r.entre(0.5F, 0.8F);
		int faixa = r.pesos(PESOS_PASSO);
		float comprimento = r.entre(3.0F + 3.0F * faixa, 6.0F + 3.0F * faixa);
		float altura = r.entre(2.0F, 6.0F);
		float cadencia = switch (faixa) {
			case 0 -> r.entre(1.00F, 1.25F);
			case 1 -> r.entre(0.90F, 1.10F);
			default -> r.entre(0.80F, 1.00F);
		};
		int apoios = plano == Plano.TRAILER ? 2 : 0;
		for (Braco b : bracos) {
			if (b.apoio()) {
				apoios++;
			}
		}
		boolean manca = r.chance(CHANCE_MANCO);
		int qual = r.ate(Math.max(1, apoios));
		return new Passo(ordem, noChao, comprimento, altura, cadencia, manca && apoios > 2 ? qual : -1);
	}

	static Espinha sortearEspinha(long semente) {
		Sorteio r = new Sorteio(semente, SAL_ESPINHA);
		int faixa = r.pesos(PESOS_VERTEBRAS);
		int vertebras = faixa == 0 ? 0 : faixa == 1 ? 1 + r.ate(4) : 5 + r.ate(6);
		boolean espinhos = r.chance(CHANCE_ESPINHOS);
		float comprimento = r.entre(1.0F, 4.0F);
		boolean costelas = r.chance(CHANCE_COSTELAS);
		return new Espinha(vertebras, vertebras > 0 && espinhos ? comprimento : 0.0F, costelas);
	}

	/** Os brotos: nos encaixes sem braço, × 2 do lado do gene; o crescimento de partida. */
	static List<Broto> sortearBrotos(long semente, Lado lado, List<Braco> bracos) {
		Sorteio r = new Sorteio(semente, SAL_BROTOS);
		int n = r.pesos(PESOS_BROTOS);
		int[] pesos = new int[Genoma.ENCAIXES.size()];
		for (int i = 0; i < pesos.length; i++) {
			String e = Genoma.ENCAIXES.get(i);
			boolean livre = true;
			for (Braco b : bracos) {
				if (b.encaixe().equals(e)) {
					livre = false;
					break;
				}
			}
			int l = Genoma.ladoDoEncaixe(e);
			boolean doLado = (lado == Lado.ESQUERDA && l > 0) || (lado == Lado.DIREITA && l < 0) || (lado == Lado.OS_DOIS && l != 0);
			pesos[i] = livre ? (doLado ? 2 : 1) : 0;
		}
		boolean[] escolhidos = new boolean[pesos.length];
		float[] crescimento = new float[pesos.length];
		for (int k = 0; k < n; k++) {
			int total = 0;
			for (int p : pesos) {
				total += p;
			}
			if (total == 0) {
				break;
			}
			int i = r.pesos(pesos);
			escolhidos[i] = true;
			pesos[i] = 0;
			crescimento[i] = r.entre(0.10F, 0.90F);
		}
		List<Broto> brotos = new ArrayList<>();
		for (int i = 0; i < escolhidos.length; i++) {
			if (escolhidos[i]) {
				brotos.add(new Broto(Genoma.ENCAIXES.get(i), crescimento[i]));
			}
		}
		return List.copyOf(brotos);
	}

	static Vestigio sortearVestigio(long semente, List<Braco> bracos) {
		Sorteio r = new Sorteio(semente, SAL_VESTIGIO);
		TipoDeVestigio tipo = TipoDeVestigio.values()[r.pesos(PESOS_VESTIGIO)];
		int o = r.pesos(new int[] {40, 25, 20, bracos.isEmpty() ? 0 : 15});
		String osso = switch (o) {
			case 0 -> Ossos.TRONCO_A;
			case 1 -> Ossos.QUADRIL;
			case 2 -> Ossos.TRONCO_B;
			default -> Ossos.braco(bracos.get(r.ate(bracos.size())).encaixe(), 1);
		};
		float aoLongo = r.entre(0.2F, 0.8F);
		float emVolta = r.unidade();
		float giro = r.entre(0.0F, 360.0F);
		if (!Q31_VESTIGIO || tipo == TipoDeVestigio.NENHUM) {
			return Vestigio.NENHUM;
		}
		return new Vestigio(tipo, osso, aoLongo, emVolta, giro);
	}

	// ---------------------------------------------------------------- a assinatura (o contrato da V0)

	/**
	 * A assinatura grossa da semente: duas sementes com a mesma assinatura são lidas como "a mesma criatura" (a memória do jogador: nunca a
	 * mesma duas vezes). Os 9 eixos da silhueta, do andar, do temperamento e da voz ({@link Assinaturas#de(Genoma)}).
	 */
	public static long assinatura(long semente) {
		return Assinaturas.de(sortear(semente));
	}

	/** A semente padrão de quem nasce sem semente dada (o {@code /summon}, o ovo): sai do UUID dela. */
	public static long sementeDoUuid(UUID uuid) {
		return mistura(uuid.getMostSignificantBits() ^ Long.rotateLeft(uuid.getLeastSignificantBits(), 29) ^ SAL_UUID);
	}

	/** O misturador do SplitMix64 (o finalizador de Stafford, a variante 13): espalha os bits de um {@code long}. */
	public static long mistura(long z) {
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		return z ^ (z >>> 31);
	}

	/** Um número em [0, 1) dos 24 bits altos. */
	static float unidade(long h) {
		return (h >>> 40) / (float) (1L << 24);
	}

	// ---------------------------------------------------------------- as faixas (a assinatura e o medidor)

	/** A faixa do tamanho: 0 pequena, 1 média-pequena, 2 média, 3 grande, 4 gigante. */
	public static int faixaDoTamanho(float escala) {
		for (int i = FAIXAS_DO_TAMANHO.length - 2; i > 0; i--) {
			if (escala >= FAIXAS_DO_TAMANHO[i]) {
				return i;
			}
		}
		return 0;
	}

	/** A faixa do número de braços: 0 (2-3), 1 (4-5), 2 (6-7), 3 (8-9). */
	public static int faixaDosBracos(int bracos) {
		return Math.max(0, Math.min(3, (bracos - 2) / 2));
	}

	/** A faixa do giro da cabeça: 0 (60-90), 1 (90-120), 2 (120-150), 3 (150-180); 0 sem cabeça. */
	public static int faixaDoGiro(float giro) {
		float g = Math.abs(giro);
		return g < 60.0F ? 0 : Math.max(0, Math.min(3, (int) ((g - 60.0F) / 30.0F)));
	}

	/** A faixa do quanto quebra: 0 (20-50), 1 (50-80), 2 (80-110). */
	public static int faixaDoQuanto(float quanto) {
		return Math.max(0, Math.min(2, (int) ((quanto - 20.0F) / 30.0F)));
	}

	/** A faixa do comprimento do braço: 0 curto, 1 médio, 2 longo. */
	public static int faixaDoComprimento(float comprimento) {
		return comprimento >= FAIXAS_DO_COMPRIMENTO[2] ? 2 : comprimento >= FAIXAS_DO_COMPRIMENTO[1] ? 1 : 0;
	}

	/** A faixa da massa: 0 magra, 1 média, 2 inchada. */
	public static int faixaDaMassa(float massa) {
		return massa >= FAIXAS_DA_MASSA[2] ? 2 : massa >= FAIXAS_DA_MASSA[1] ? 1 : 0;
	}

	/**
	 * A forma da cabeça, o traço junto (o medidor e a assinatura): 0 em cima, 1 no peito, 2 nas costas, 3 pendurada, 4 duas cabeças, 5 nenhuma.
	 */
	public static int formaDaCabeca(Cabeca c) {
		return c.numero() == 0 ? 5 : c.numero() == 2 ? 4 : c.lugar().ordinal();
	}

	/** O andar grosso pelo número (a ordem do {@link Andar}). */
	public static int andar(Genoma g) {
		return g.andar().ordinal();
	}

	// ---------------------------------------------------------------- o fluxo do sorteio

	/** Um fluxo SplitMix64 de um grupo de genes: o estado parte da semente misturada com o sal do grupo. */
	static final class Sorteio {
		private long estado;

		Sorteio(long semente, long sal) {
			this.estado = mistura(semente ^ sal);
		}

		long proximo() {
			this.estado += DOURADO;
			return mistura(this.estado);
		}

		/** Em [0, 1), dos 24 bits altos. */
		float unidade() {
			// qualificado: o unidade() daqui esconde o de fora pelo nome (a regra do Java), qualquer que seja o argumento
			return Genomas.unidade(this.proximo());
		}

		/** De 0 a {@code n} − 1. */
		int ate(int n) {
			return (int) Long.remainderUnsigned(this.proximo(), n);
		}

		float entre(float min, float max) {
			return min + (max - min) * this.unidade();
		}

		boolean chance(float p) {
			return this.unidade() < p;
		}

		/** O índice sorteado pelos pesos (inteiros, ≥ 0; ao menos um > 0). */
		int pesos(int[] pesos) {
			int total = 0;
			for (int p : pesos) {
				total += p;
			}
			int x = this.ate(total);
			for (int i = 0; i < pesos.length; i++) {
				x -= pesos[i];
				if (x < 0) {
					return i;
				}
			}
			return pesos.length - 1;
		}

		/** Uniforme dentro da faixa {@code i} (de {@code limites[i]} a {@code limites[i + 1]}). */
		float faixa(float[] limites, int i) {
			return this.entre(limites[i], limites[i + 1]);
		}
	}
}
