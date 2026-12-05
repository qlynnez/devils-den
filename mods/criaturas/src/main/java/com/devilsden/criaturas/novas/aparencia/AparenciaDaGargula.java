package com.devilsden.criaturas.novas.aparencia;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.devilsden.criaturas.nether.aparencia.VariacaoDoNether;

/**
 * O QUE O UUID DECIDE NA CARA DE UMA GÁRGULA (as criaturas novas, 04/12/2026; o pedido do dono: "variações: chifres, asas, rostos e pedras de
 * cores diferentes"; a especificação 08, seção 6.2). A conta pura, sem classe do cliente, pela {@link VariacaoDoNether} com os sais
 * {@code "gargula/..."}: o renderizador a usa no desenho e o {@code /dd tex vitrine gargula} a usa no servidor para achar o UUID de cada
 * variante. O mesmo UUID dá a mesma cara no servidor, em todos os clientes e depois de salvar (a estátua da geração tem o UUID da posição e da
 * semente: a mesma semente mostra a mesma gárgula no mesmo lugar).
 * <p>
 * As chances (PROPOSTA, a tabela da 6.2):
 * <ul>
 * <li>a textura, 1 de 8 (4 pedras × 2 padrões de rachadura: a variante i usa a pedra i ÷ 2 e o padrão i mod 2), cada uma com a irmã
 * {@code _acordada};</li>
 * <li>os chifres: nenhum 15%, curtos e retos 25%, curvos para trás 25%, de bode em espiral 20%, um quebrado 15% (o lado sorteado);</li>
 * <li>o rosto: o focinho comprido 40% (senão o achatado); as orelhas de morcego 35%; a barba de bode 20%; a língua pendurada 25%; a face
 * numa de 3 versões (a careta, a boca escancarada, os olhos vazios);</li>
 * <li>as asas: abertas 40%, fechadas como capa 35%, uma quebrada 25% (o toco; o lado sorteado);</li>
 * <li>a cauda: inteira 60%, o cotoco 25%, sem 15%;</li>
 * <li>a pose de pedra: 1 de 4 ({@link PoseDaGargula}): de quatro na beirada, de cócoras com as mãos nos joelhos, debruçada para a rua com a
 * boca aberta, de pé com as asas fechadas;</li>
 * <li>os olhos que brilham no escuro, acordada: 1 de 3 (nunca na pedra: é a entidade, não um bloco gerado aceso);</li>
 * <li>o tamanho do desenho, de 0,90 a 1,10 (só o desenho: a caixa de colisão é a do registro); o giro da cabeça na pedra, de −0,35 a 0,35
 * rad (as estátuas da mesma rua não olham todas para o mesmo lado).</li>
 * </ul>
 * Os vértices pela CONTA (24 por cubo; 4 pela face, o plano de 1 face; 8 pelos outros planos, que têm as costas desde a crítica de
 * 04/12/2026): o máximo 24 cubos e 11 planos (660; eram 620), o mínimo 15 cubos e 5 planos (396; eram 380).
 */
public record AparenciaDaGargula(int textura, int chifres, boolean chifreQuebradoAEsquerda, boolean focinhoComprido, boolean orelhas,
		boolean barba, boolean lingua, int face, int asas, boolean asaQuebradaAEsquerda, int cauda, int pose, boolean olhos, float escala,
		float giroDaCabeca) {

	public static final int TEXTURAS = 8;
	/** As 4 pedras (a textura i usa a pedra i ÷ 2). */
	public static final List<String> PEDRAS = List.of("Basalto-sujo", "Pedra-de-telhado", "Arenito-encardido", "Calcário-claro");

	/** Os chifres. */
	public static final int SEM_CHIFRES = 0, CHIFRES_CURTOS = 1, CHIFRES_CURVOS = 2, CHIFRES_DE_BODE = 3, CHIFRE_QUEBRADO = 4;
	public static final List<String> NOMES_DOS_CHIFRES = List.of("nenhum", "curtos", "curvos", "bode", "quebrado");
	public static final double[] P_CHIFRES = {0.15, 0.25, 0.25, 0.20, 0.15};
	/** As asas. */
	public static final int ASAS_ABERTAS = 0, ASAS_CAPA = 1, ASA_QUEBRADA = 2;
	public static final List<String> NOMES_DAS_ASAS = List.of("abertas", "capa", "quebrada");
	public static final double[] P_ASAS = {0.40, 0.35, 0.25};
	/** A cauda. */
	public static final int CAUDA_INTEIRA = 0, CAUDA_COTOCO = 1, SEM_CAUDA = 2;
	public static final List<String> NOMES_DA_CAUDA = List.of("inteira", "cotoco", "sem");
	public static final double[] P_CAUDA = {0.60, 0.25, 0.15};
	/** As 3 faces em plano. */
	public static final List<String> NOMES_DAS_FACES = List.of("careta", "boca", "vazios");
	public static final double P_FOCINHO_COMPRIDO = 0.40;
	public static final double P_ORELHAS = 0.35;
	public static final double P_BARBA = 0.20;
	public static final double P_LINGUA = 0.25;
	public static final double P_OLHOS = 1.0 / 3.0;
	public static final float ESCALA_MIN = 0.90F;
	public static final float ESCALA_MAX = 1.10F;
	public static final float GIRO_DA_CABECA = 0.35F;

	/** Os cubos que toda gárgula desenha: o corpo, a cabeça, a mandíbula, o focinho, os 2 braços, os 2 antebraços, as 2 coxas, as 2 canelas. */
	public static final int CUBOS_FIXOS = 12;
	/** Os planos que toda gárgula desenha: a face e as 2 garras. */
	public static final int PLANOS_FIXOS = 3;
	public static final int TETO_VERTICES = 24 * 24 + 4 + 10 * 8;
	public static final int MINIMO_VERTICES = 15 * 24 + 4 + 4 * 8;

	/** Os sais (únicos: o {@code SaisDasNovasTest} confere com os do Nether e os das outras novas). */
	public static final List<String> SAIS = List.of("gargula/textura", "gargula/chifres", "gargula/chifre_lado", "gargula/focinho",
			"gargula/orelhas", "gargula/barba", "gargula/lingua", "gargula/face", "gargula/asas", "gargula/asa_lado", "gargula/cauda",
			"gargula/pose", "gargula/olhos", "gargula/escala", "gargula/giro_da_cabeca",
			// os do comportamento (o ParametrosDaGargula)
			"gargula/recuo", "gargula/espera", "gargula/espiral_raio", "gargula/espiral_lado");

	public static AparenciaDaGargula de(UUID u) {
		return new AparenciaDaGargula(
				VariacaoDoNether.indice(u, "gargula/textura", TEXTURAS),
				sorteio(VariacaoDoNether.unidade(u, "gargula/chifres"), P_CHIFRES),
				VariacaoDoNether.chance(u, "gargula/chifre_lado", 0.5),
				VariacaoDoNether.chance(u, "gargula/focinho", P_FOCINHO_COMPRIDO),
				VariacaoDoNether.chance(u, "gargula/orelhas", P_ORELHAS),
				VariacaoDoNether.chance(u, "gargula/barba", P_BARBA),
				VariacaoDoNether.chance(u, "gargula/lingua", P_LINGUA),
				VariacaoDoNether.indice(u, "gargula/face", NOMES_DAS_FACES.size()),
				sorteio(VariacaoDoNether.unidade(u, "gargula/asas"), P_ASAS),
				VariacaoDoNether.chance(u, "gargula/asa_lado", 0.5),
				sorteio(VariacaoDoNether.unidade(u, "gargula/cauda"), P_CAUDA),
				VariacaoDoNether.indice(u, "gargula/pose", PoseDaGargula.POSES_DE_PEDRA),
				VariacaoDoNether.chance(u, "gargula/olhos", P_OLHOS),
				VariacaoDoNether.faixa(u, "gargula/escala", ESCALA_MIN, ESCALA_MAX),
				VariacaoDoNether.faixa(u, "gargula/giro_da_cabeca", -GIRO_DA_CABECA, GIRO_DA_CABECA));
	}

	static int sorteio(double x, double[] p) {
		double acc = 0;
		for (int i = 0; i < p.length; i++) {
			acc += p[i];
			if (x < acc) {
				return i;
			}
		}
		return p.length - 1;
	}

	/** A pedra (0 a 3) da textura. */
	public int pedra() {
		return textura / 2;
	}

	/** O padrão de rachadura (0 ou 1) da textura. */
	public int padrao() {
		return textura % 2;
	}

	/** Quantos segmentos de chifre cada lado desenha (esquerdo, direito). */
	public int segmentosDoChifre(boolean esquerdo) {
		return switch (chifres) {
			case CHIFRES_CURTOS -> 1;
			case CHIFRES_CURVOS -> 2;
			case CHIFRES_DE_BODE -> 3;
			case CHIFRE_QUEBRADO -> esquerdo == chifreQuebradoAEsquerda ? 1 : 2;
			default -> 0;
		};
	}

	/** A asa deste lado está quebrada (o toco)? */
	public boolean asaQuebrada(boolean esquerda) {
		return asas == ASA_QUEBRADA && esquerda == asaQuebradaAEsquerda;
	}

	public int segmentosDaCauda() {
		return cauda == CAUDA_INTEIRA ? 2 : cauda == CAUDA_COTOCO ? 1 : 0;
	}

	public int cubos() {
		int asasCubos = asas == ASA_QUEBRADA ? 3 : 4;
		return CUBOS_FIXOS + segmentosDoChifre(true) + segmentosDoChifre(false) + asasCubos + segmentosDaCauda();
	}

	public int planos() {
		int membranas = asas == ASA_QUEBRADA ? 2 : 4;
		return PLANOS_FIXOS + membranas + (orelhas ? 2 : 0) + (barba ? 1 : 0) + (lingua ? 1 : 0);
	}

	/** Os vértices montados por quadro (24 por cubo, 4 pela face, 8 pelos planos com as costas): a conta, não a medida. */
	public int vertices() {
		return cubos() * 24 + 4 + (planos() - 1) * 8;
	}

	/** O que é discreto (para contar as combinações). */
	public String chaveDiscreta() {
		return textura + "/" + chifres + (chifres == CHIFRE_QUEBRADO ? (chifreQuebradoAEsquerda ? "e" : "d") : "") + "/" + (focinhoComprido ? 1 : 0)
				+ (orelhas ? 1 : 0) + (barba ? 1 : 0) + (lingua ? 1 : 0) + "/" + face + "/" + asas
				+ (asas == ASA_QUEBRADA ? (asaQuebradaAEsquerda ? "e" : "d") : "") + "/" + cauda + "/" + pose + "/" + (olhos ? 1 : 0);
	}

	/** As partes e os traços pelo nome (o {@code /ddc tex estado} e a legenda das fotos). */
	public List<String> ligadas() {
		List<String> l = new ArrayList<>();
		l.add("pedra " + PEDRAS.get(pedra()) + ", padrão " + (padrao() + 1));
		l.add("chifres " + NOMES_DOS_CHIFRES.get(chifres) + (chifres == CHIFRE_QUEBRADO ? (chifreQuebradoAEsquerda ? " (o esquerdo)" : " (o direito)")
				: ""));
		l.add(focinhoComprido ? "focinho comprido" : "focinho achatado");
		if (orelhas) {
			l.add("orelhas de morcego");
		}
		if (barba) {
			l.add("barba de bode");
		}
		if (lingua) {
			l.add("língua pendurada");
		}
		l.add("face " + NOMES_DAS_FACES.get(face));
		l.add("asas " + NOMES_DAS_ASAS.get(asas) + (asas == ASA_QUEBRADA ? (asaQuebradaAEsquerda ? " (a esquerda)" : " (a direita)") : ""));
		l.add("cauda " + NOMES_DA_CAUDA.get(cauda));
		l.add("pose " + PoseDaGargula.NOMES_DAS_POSES.get(pose));
		if (olhos) {
			l.add("olhos que brilham");
		}
		l.add(String.format(Locale.ROOT, "escala x%.3f", escala));
		return l;
	}

	/**
	 * Os traços pedidos pelo {@code /dd tex vitrine}: {@code maximo} (os vértices do teto), {@code minimo} (os do mínimo), {@code chifres=X},
	 * {@code asas=X}, {@code cauda=X}, {@code face=X} (pelos nomes), {@code pose=N} (0 a 3), {@code olhos}, {@code sem_olhos},
	 * {@code comprido}, {@code achatado}, {@code orelhas}, {@code barba}, {@code lingua}.
	 */
	public boolean cumpre(String traco) {
		if (traco.startsWith("chifres=")) {
			return NOMES_DOS_CHIFRES.get(chifres).equals(traco.substring(8));
		}
		if (traco.startsWith("asas=")) {
			return NOMES_DAS_ASAS.get(asas).equals(traco.substring(5));
		}
		if (traco.startsWith("cauda=")) {
			return NOMES_DA_CAUDA.get(cauda).equals(traco.substring(6));
		}
		if (traco.startsWith("face=")) {
			return NOMES_DAS_FACES.get(face).equals(traco.substring(5));
		}
		if (traco.startsWith("pose=")) {
			return String.valueOf(pose).equals(traco.substring(5));
		}
		return switch (traco) {
			case "maximo" -> vertices() == TETO_VERTICES;
			case "minimo" -> vertices() == MINIMO_VERTICES;
			case "olhos" -> olhos;
			case "sem_olhos" -> !olhos;
			case "comprido" -> focinhoComprido;
			case "achatado" -> !focinhoComprido;
			case "orelhas" -> orelhas;
			case "barba" -> barba;
			case "lingua" -> lingua;
			default -> true;
		};
	}
}
