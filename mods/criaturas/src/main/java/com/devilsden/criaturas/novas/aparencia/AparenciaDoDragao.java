package com.devilsden.criaturas.novas.aparencia;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.devilsden.criaturas.nether.aparencia.VariacaoDoNether;
import com.devilsden.criaturas.novas.dragao.DragaoDeformado;
import com.devilsden.criaturas.novas.dragao.ParametrosDoDragao;

/**
 * O QUE O UUID DECIDE NA CARA DO DRAGÃO DEFORMADO (a frente {@code novo-dragao}, 04/12/2026; a especificação 08, seção 6.1). A conta pura,
 * sem classe do cliente, pela {@link VariacaoDoNether} com os sais {@code "dragao/..."}: o renderizador a usa no desenho, o
 * {@code /dd tex vitrine dragao} no servidor (para achar o UUID de cada variante) e a entidade no cliente (o som da asa na MESMA batida do
 * desenho).
 * <p>
 * As chances (PROPOSTA, a tabela da 6.1): a textura, 1 de 8 (4 couros × 2 padrões: a variante i usa o couro i ÷ 2 e o padrão i mod 2); as
 * cabeças, 1 (60%) ou 2 meio fundidas (40%: a 2ª no lado sorteado, escala 0,7, girada 25°); o pescoço torto (cada um dos 3 segmentos com o
 * giro e o tombo de −0,5 a 0,5 rad, desde a revisão de 04/12/2026; em 30%, um segmento quebrado a 0,6 rad); cada asa, à parte: inteira (35%), rasgada (35%: o painel de
 * fora desligado e o do meio furado) ou furada (30%: os 3 furados); os chifres: o par (45%), um quebrado (35%) ou nenhum (20%); os 6
 * espinhos do dorso, 55% cada; as costelas expostas, 30% (o lado sorteado); a cauda inteira (75%) ou o cotoco (25%); uma perna atrofiada,
 * 25% (escala 0,6, o lado sorteado); o tamanho do desenho de 0,90 a 1,12 (só o desenho: a caixa é a do registro).
 * <p>
 * Os números do VOO do indivíduo (o raio do círculo, o sentido, a altura sobre o telhado) também saem daqui ({@link #SAL_RAIO}...), para
 * todos os sais do dragão ficarem numa lista só ({@link #SAIS}, que o {@code SaisDasNovasTest} confere).
 */
public record AparenciaDoDragao(int textura, boolean duasCabecas, boolean cabeca2ADireita, float[] pescoco, int pescocoQuebrado,
		Asa asaE, Asa asaD, Chifres chifres, boolean chifreQuebradoADireita, int espinhos, int costelas, boolean cotoco, int pernaAtrofiada,
		float escala, long semente) {

	/** Cada asa, à parte. */
	public enum Asa {
		INTEIRA, RASGADA, FURADA;

		/** Os painéis de membrana visíveis (o de fora sai na rasgada). */
		public int paineis() {
			return this == RASGADA ? 2 : 3;
		}

		/** O painel {@code i} (1 a 3) está na versão furada? */
		public boolean furado(int i) {
			return this == FURADA || (this == RASGADA && i == 2);
		}

		/** O painel {@code i} (1 a 3) aparece? */
		public boolean aparece(int i) {
			return !(this == RASGADA && i == 3);
		}
	}

	/** Os chifres. */
	public enum Chifres { PAR, UM_QUEBRADO, NENHUM }

	public static final int TEXTURAS = 8;
	public static final int COUROS = 4;
	public static final int ESPINHOS = 6;
	public static final double P_DUAS_CABECAS = 0.40;
	public static final float PESCOCO_TORTO = 0.5F;
	public static final double P_PESCOCO_QUEBRADO = 0.30;
	public static final float PESCOCO_QUEBRADO = 0.6F;
	/** Inteira, rasgada, furada. */
	public static final double[] P_ASA = {0.35, 0.35, 0.30};
	/** O par, um quebrado, nenhum. */
	public static final double[] P_CHIFRES = {0.45, 0.35, 0.20};
	public static final double P_ESPINHO = 0.55;
	public static final double P_COSTELAS = 0.30;
	public static final double P_COTOCO = 0.25;
	public static final double P_PERNA_ATROFIADA = 0.25;
	public static final float PERNA_ATROFIADA = 0.6F;
	public static final float ESCALA_MIN = 0.90F;
	public static final float ESCALA_MAX = 1.12F;
	/** O desenho é 2 vezes o modelo (o PNG tem 2 pixels por unidade: a especificação 6.1). */
	public static final float ESCALA_DO_DESENHO = 2.0F;
	/** A 2ª cabeça: a escala e o giro (25°). */
	public static final float CABECA2_ESCALA = 0.7F;
	public static final float CABECA2_GIRO = 0.4363F;

	/**
	 * Os cubos que todo dragão desenha: o corpo, os 3 do pescoço, a cabeça, a mandíbula, a 1ª da cauda, o braço e o antebraço das 2 asas, a
	 * coxa e a canela das 2 pernas (15). Os planos fixos: os 2 dos dentes e as 2 garras.
	 */
	public static final int CUBOS_FIXOS = 15;
	public static final int PLANOS_FIXOS = 4;
	/** A cauda inteira: mais 2 segmentos e a ponta. */
	public static final int CUBOS_DA_CAUDA = 3;
	/** A 2ª cabeça: a cabeça e a mandíbula (cubos) e os 2 dentes (planos). */
	public static final int CUBOS_DA_CABECA2 = 2;
	public static final int PLANOS_DA_CABECA2 = 2;
	public static final int PLANOS_DAS_COSTELAS = 3;
	/** Os chifres curvos (a revisão de 04/12/2026, a crítica 4): cada um é a base e a ponta curvada (2 cubos); o quebrado perde a ponta. */
	public static final int CUBOS_DOS_CHIFRES = 4;
	/** O teto: tudo ligado (30 cubos, 15 planos). */
	public static final int TETO_VERTICES = (CUBOS_FIXOS + CUBOS_DA_CAUDA + CUBOS_DOS_CHIFRES + ESPINHOS + CUBOS_DA_CABECA2) * 24
			+ (PLANOS_FIXOS + 6 + PLANOS_DA_CABECA2 + PLANOS_DAS_COSTELAS) * 4;
	/** O mínimo: nada opcional e as 2 asas rasgadas (15 cubos, 8 planos). */
	public static final int MINIMO_VERTICES = CUBOS_FIXOS * 24 + (PLANOS_FIXOS + 4) * 4;

	// os sais do voo (a entidade os lê)
	public static final String SAL_RAIO = "dragao/voo_raio";
	public static final String SAL_SENTIDO = "dragao/voo_sentido";
	public static final String SAL_SOBRE = "dragao/voo_sobre";

	/** Os sais (únicos: o teste confere). */
	public static final List<String> SAIS = List.of("dragao/textura", "dragao/cabecas", "dragao/cabeca2_lado", "dragao/pescoco_1g",
			"dragao/pescoco_1t", "dragao/pescoco_2g", "dragao/pescoco_2t", "dragao/pescoco_3g", "dragao/pescoco_3t", "dragao/pescoco_quebrado",
			"dragao/pescoco_quebrado_qual", "dragao/pescoco_quebrado_sinal", "dragao/asa_e", "dragao/asa_d", "dragao/chifres",
			"dragao/chifre_lado", "dragao/espinho_0", "dragao/espinho_1", "dragao/espinho_2", "dragao/espinho_3", "dragao/espinho_4",
			"dragao/espinho_5", "dragao/costelas", "dragao/costelas_lado", "dragao/cauda", "dragao/perna", "dragao/perna_lado",
			"dragao/escala", "dragao/planar", SAL_RAIO, SAL_SENTIDO, SAL_SOBRE);

	public static AparenciaDoDragao de(UUID u) {
		float[] p = new float[6];
		String[] sais = {"dragao/pescoco_1g", "dragao/pescoco_1t", "dragao/pescoco_2g", "dragao/pescoco_2t", "dragao/pescoco_3g",
				"dragao/pescoco_3t"};
		for (int i = 0; i < 6; i++) {
			p[i] = VariacaoDoNether.faixa(u, sais[i], -PESCOCO_TORTO, PESCOCO_TORTO);
		}
		int quebrado = -1;
		if (VariacaoDoNether.chance(u, "dragao/pescoco_quebrado", P_PESCOCO_QUEBRADO)) {
			quebrado = VariacaoDoNether.indice(u, "dragao/pescoco_quebrado_qual", 3);
			p[2 * quebrado] = VariacaoDoNether.chance(u, "dragao/pescoco_quebrado_sinal", 0.5) ? PESCOCO_QUEBRADO : -PESCOCO_QUEBRADO;
		}
		int espinhos = 0;
		for (int k = 0; k < ESPINHOS; k++) {
			if (VariacaoDoNether.chance(u, "dragao/espinho_" + k, P_ESPINHO)) {
				espinhos |= 1 << k;
			}
		}
		int costelas = VariacaoDoNether.chance(u, "dragao/costelas", P_COSTELAS)
				? 1 + VariacaoDoNether.indice(u, "dragao/costelas_lado", 2) : 0;
		int perna = VariacaoDoNether.chance(u, "dragao/perna", P_PERNA_ATROFIADA) ? 1 + VariacaoDoNether.indice(u, "dragao/perna_lado", 2) : 0;
		return new AparenciaDoDragao(
				VariacaoDoNether.indice(u, "dragao/textura", TEXTURAS),
				VariacaoDoNether.chance(u, "dragao/cabecas", P_DUAS_CABECAS),
				VariacaoDoNether.chance(u, "dragao/cabeca2_lado", 0.5),
				p,
				quebrado,
				Asa.values()[sorteio(VariacaoDoNether.unidade(u, "dragao/asa_e"), P_ASA)],
				Asa.values()[sorteio(VariacaoDoNether.unidade(u, "dragao/asa_d"), P_ASA)],
				Chifres.values()[sorteio(VariacaoDoNether.unidade(u, "dragao/chifres"), P_CHIFRES)],
				VariacaoDoNether.chance(u, "dragao/chifre_lado", 0.5),
				espinhos,
				costelas,
				VariacaoDoNether.chance(u, "dragao/cauda", P_COTOCO),
				perna,
				VariacaoDoNether.faixa(u, "dragao/escala", ESCALA_MIN, ESCALA_MAX),
				VariacaoDoNether.mistura(u, "dragao/planar"));
	}

	private static int sorteio(double x, double[] p) {
		double acc = 0;
		for (int i = 0; i < p.length; i++) {
			acc += p[i];
			if (x < acc) {
				return i;
			}
		}
		return p.length - 1;
	}

	/** O couro (0 a 3) da textura. */
	public int couro() {
		return textura / 2;
	}

	/** O padrão (0: as cicatrizes e as escamas soltas; 1: as manchas e as feridas). */
	public int padrao() {
		return textura % 2;
	}

	/** O giro ({@code yRot}) do segmento {@code i} (0 a 2) do pescoço. */
	public float pescocoGiro(int i) {
		return pescoco[2 * i];
	}

	/** O tombo ({@code zRot}) do segmento {@code i} (0 a 2) do pescoço. */
	public float pescocoTombo(int i) {
		return pescoco[2 * i + 1];
	}

	public boolean espinho(int k) {
		return (espinhos >> k & 1) != 0;
	}

	public int quantosEspinhos() {
		return Integer.bitCount(espinhos);
	}

	/** A asa da esquerda ({@code true}: a {@code asa_e}) ou da direita. */
	public Asa asa(boolean esquerda) {
		return esquerda ? asaE : asaD;
	}

	/** O tamanho do desenho (o 2 do modelo × o do indivíduo). */
	public float escalaDoDesenho() {
		return ESCALA_DO_DESENHO * escala;
	}

	public int cubos() {
		int c = CUBOS_FIXOS + quantosEspinhos();
		if (!cotoco) {
			c += CUBOS_DA_CAUDA;
		}
		if (chifres == Chifres.PAR) {
			c += CUBOS_DOS_CHIFRES;
		} else if (chifres == Chifres.UM_QUEBRADO) {
			c += CUBOS_DOS_CHIFRES - 1;
		}
		if (duasCabecas) {
			c += CUBOS_DA_CABECA2;
		}
		return c;
	}

	public int planos() {
		int p = PLANOS_FIXOS + asaE.paineis() + asaD.paineis();
		if (duasCabecas) {
			p += PLANOS_DA_CABECA2;
		}
		if (costelas != 0) {
			p += PLANOS_DAS_COSTELAS;
		}
		return p;
	}

	/** Os vértices montados por quadro (24 por cubo, 4 por plano): a conta, não a medida. */
	public int vertices() {
		return cubos() * 24 + planos() * 4;
	}

	// ---------------------------------------------------------------- a deformação contínua (a revisão de 04/12/2026, a crítica 4)
	// Sem sal novo: tudo sai da semente do indivíduo (a mesma do planar), por sub-sementes fixas. Nada disso muda a conta dos vértices.

	private float daSemente(long sub, float a, float b) {
		long z = misturar(semente ^ (sub * 0xD1B54A32D192ED03L));
		double u = (z >>> 11) * 0x1.0p-53;
		return (float) (a + (b - a) * u);
	}

	/** A asa mais curta: {@code true} a da esquerda. */
	public boolean asaCurtaAEsquerda() {
		return daSemente(1, 0F, 1F) < 0.5F;
	}

	/** O tamanho da asa curta (a outra é 1): de 0,78 a 0,93. */
	public float asaCurta() {
		return daSemente(2, 0.78F, 0.93F);
	}

	/** O quanto a asa curta pende (rad): de 0,05 a 0,22. */
	public float asaCaida() {
		return daSemente(3, 0.05F, 0.22F);
	}

	/** A curva de lado da cauda, por segmento (rad): de 0,12 a 0,30, para um lado ou para o outro. */
	public float caudaCurva() {
		float c = daSemente(4, 0.12F, 0.30F);
		return daSemente(5, 0F, 1F) < 0.5F ? c : -c;
	}

	/** A altura do espinho {@code k} (a escala): de 0,55 a 1,75 (os espinhos tortos e desiguais, nada da fileira regular). */
	public float espinhoAltura(int k) {
		return daSemente(10 + k, 0.55F, 1.75F);
	}

	/** O tombo de lado do espinho {@code k} (rad): de −0,45 a 0,45. */
	public float espinhoTombo(int k) {
		return daSemente(20 + k, -0.45F, 0.45F);
	}

	/** A mandíbula torta (rad, o {@code zRot}): de −0,18 a 0,18. */
	public float mandibulaTorta() {
		return daSemente(30, -0.18F, 0.18F);
	}

	// ---------------------------------------------------------------- as asas (o desenho e o som, a mesma conta)

	private static long misturar(long z) {
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		return z ^ (z >>> 31);
	}

	/** Onde começa a série de batidas do bloco {@code n} (de 0 a 21 tiques dentro do bloco de 80). */
	int inicioDaSerie(long n) {
		return (int) Math.floorMod(misturar(semente + n * 0x9E3779B97F4A7C15L), 22L);
	}

	/**
	 * A asa agora: −1 (embaixo) a 1 (em cima); 0 é o planar (as asas abertas e paradas). No CÍRCULO, as batidas vêm em séries de 3 (13
	 * tiques cada) e o planar entre elas dura de 20 a 62 tiques (o começo da série sorteado em cada bloco de 80); na SUBIDA, bate sem parar;
	 * no MERGULHO, 0 (as asas vão fechadas para trás: o desenho cuida).
	 */
	public float asa(float t, DragaoDeformado.Fase fase) {
		int b = ParametrosDoDragao.BATIDA;
		if (fase == DragaoDeformado.Fase.MERGULHO) {
			return 0F;
		}
		if (fase == DragaoDeformado.Fase.SUBIDA) {
			return (float) Math.sin(2 * Math.PI * t / b);
		}
		int bloco = ParametrosDoDragao.BLOCO_DAS_ASAS;
		long n = (long) Math.floor(t / bloco);
		float local = t - n * bloco;
		int o = inicioDaSerie(n);
		float dentro = local - o;
		if (dentro >= 0 && dentro < b * ParametrosDoDragao.BATIDAS_POR_SERIE) {
			return (float) Math.sin(2 * Math.PI * dentro / b);
		}
		return 0F;
	}

	/** A asa desce neste tique (passa do alto para baixo do planar)? O som da batida. */
	public boolean desceAAsa(int tique, DragaoDeformado.Fase fase) {
		return asa(tique, fase) > 0F && asa(tique + 1, fase) <= 0F;
	}

	// ---------------------------------------------------------------- o que se mostra

	/** O que é discreto (para contar as combinações). */
	public String chaveDiscreta() {
		return textura + "/" + duasCabecas + "/" + cabeca2ADireita + "/" + pescocoQuebrado + "/" + asaE + "/" + asaD + "/" + chifres + "/"
				+ chifreQuebradoADireita + "/" + espinhos + "/" + costelas + "/" + cotoco + "/" + pernaAtrofiada;
	}

	/** As partes opcionais e os traços, pelo nome (o {@code /ddc tex estado}). */
	public List<String> ligadas() {
		List<String> l = new ArrayList<>();
		l.add(duasCabecas ? "duas_cabecas(" + (cabeca2ADireita ? "d" : "e") + ")" : "uma_cabeca");
		if (pescocoQuebrado >= 0) {
			l.add("pescoco_quebrado_" + (pescocoQuebrado + 1));
		}
		l.add("asa_e_" + asaE.name().toLowerCase(Locale.ROOT));
		l.add("asa_d_" + asaD.name().toLowerCase(Locale.ROOT));
		l.add("chifres_" + chifres.name().toLowerCase(Locale.ROOT));
		for (int k = 0; k < ESPINHOS; k++) {
			if (espinho(k)) {
				l.add("espinho_" + k);
			}
		}
		if (costelas != 0) {
			l.add("costelas_" + (costelas == 1 ? "e" : "d"));
		}
		l.add(cotoco ? "cauda_cotoco" : "cauda_inteira");
		if (pernaAtrofiada != 0) {
			l.add("perna_atrofiada_" + (pernaAtrofiada == 1 ? "e" : "d"));
		}
		l.add(String.format(Locale.ROOT, "escala x%.3f", escala));
		return l;
	}

	/**
	 * Os traços pedidos pelo {@code /dd tex vitrine}: "maximo" (tudo ligado: o teto de vértices), "minimo" (nada opcional e as 2 asas
	 * rasgadas), "duas_cabecas", "uma_cabeca", "asas_inteiras", "asas_rasgadas", "asas_furadas", "chifres=par|quebrado|nenhum",
	 * "costelas", "cotoco", "atrofiada", "quebrado" (o pescoço), "grande" (≥ 1,08), "pequeno" (≤ 0,94).
	 */
	public boolean cumpre(String traco) {
		return switch (traco) {
			case "maximo" -> vertices() == TETO_VERTICES;
			case "minimo" -> vertices() == MINIMO_VERTICES;
			case "duas_cabecas" -> duasCabecas;
			case "uma_cabeca" -> !duasCabecas;
			case "asas_inteiras" -> asaE == Asa.INTEIRA && asaD == Asa.INTEIRA;
			case "asas_rasgadas" -> asaE == Asa.RASGADA && asaD == Asa.RASGADA;
			case "asas_furadas" -> asaE == Asa.FURADA && asaD == Asa.FURADA;
			case "chifres=par" -> chifres == Chifres.PAR;
			case "chifres=quebrado" -> chifres == Chifres.UM_QUEBRADO;
			case "chifres=nenhum" -> chifres == Chifres.NENHUM;
			case "costelas" -> costelas != 0;
			case "cotoco" -> cotoco;
			case "atrofiada" -> pernaAtrofiada != 0;
			case "quebrado" -> pescocoQuebrado >= 0;
			case "grande" -> escala >= 1.08F;
			case "pequeno" -> escala <= 0.94F;
			default -> true;
		};
	}
}
