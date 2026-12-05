package com.devilsden.criaturas.novas.aparencia;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.devilsden.criaturas.nether.aparencia.VariacaoDoNether;

/**
 * O QUE O UUID DECIDE NO ANJO ADORMECIDO (as criaturas novas, 04/12/2026; a especificação 08, seção 6.3; a frente {@code novo-anjo}). A conta
 * pura, sem classe do cliente: o renderizador a usa no desenho e o {@code /dd tex vitrine anjo} a usa no servidor para achar o UUID de cada
 * variante. A mesma conta da retexturização ({@link VariacaoDoNether}), com os sais {@code "anjo/..."}.
 * <p>
 * As chances (PROPOSTA; o dono pode mudar):
 * <ul>
 * <li>a textura: 8 (4 pedras × 2 níveis de musgo seco);</li>
 * <li>as asas: inteiras (30%), uma quebrada (35%, o lado sorteado), as duas quebradas (20%) ou só os tocos (15%);</li>
 * <li>o rosto: o sereno gasto (40%), o rachado (35%) ou SEM rosto (25%). O susto de todos é o rosto que RACHA AO MEIO na pose do golpe (a
 * fenda), nunca a boca com presas;</li>
 * <li>a pose do sono (de dia): as mãos cobrindo os olhos (20%), as mãos juntas no peito com a cabeça baixa (30%), os braços caídos com as
 * asas fechadas por cima (30%), um braço estendido para baixo com a palma aberta (20%, o lado sorteado);</li>
 * <li>um antebraço quebrado (20%, o lado sorteado): o toco no cotovelo;</li>
 * <li>o véu (35%; sem ele, o cabelo em cachos da textura);</li>
 * <li>a cabeça inclinada de −0,30 a 0,30 rad; o tamanho do desenho de 0,95 a 1,08.</li>
 * </ul>
 * Design original: nada de nome, fala ou texto; a pose das mãos nos olhos é a da estatuária fúnebre comum e só aparece em 1 de 5.
 */
public record AparenciaDoAnjo(int textura, Asas asas, boolean quebradaAEsquerda, Rosto rosto, Sono sono, boolean estendidoAEsquerda,
		int antebracoQuebrado, boolean veu, float cabecaZ, float tamanho) {

	public enum Asas { INTEIRAS, UMA_QUEBRADA, DUAS_QUEBRADAS, TOCOS }

	public enum Rosto { SERENO, RACHADO, SEM_ROSTO }

	public enum Sono { MAOS_NOS_OLHOS, MAOS_NO_PEITO, BRACOS_CAIDOS, BRACO_ESTENDIDO }

	/** O estado de uma asa só. */
	public enum Asa { INTEIRA, QUEBRADA, TOCO }

	public static final int TEXTURAS = 8;
	public static final double P_INTEIRAS = 0.30;
	public static final double P_UMA_QUEBRADA = 0.35;
	public static final double P_DUAS_QUEBRADAS = 0.20;
	public static final double P_SERENO = 0.40;
	public static final double P_RACHADO = 0.35;
	public static final double P_MAOS_NOS_OLHOS = 0.20;
	public static final double P_MAOS_NO_PEITO = 0.30;
	public static final double P_BRACOS_CAIDOS = 0.30;
	public static final double P_ANTEBRACO = 0.20;
	public static final double P_VEU = 0.35;
	public static final float CABECA_MAX = 0.30F;
	/** Abaixo disto, a cabeça conta como reta (para as combinações e o {@code /dd tex vitrine}). */
	public static final float CABECA_RETA = 0.10F;
	public static final float TAMANHO_MIN = 0.95F;
	public static final float TAMANHO_MAX = 1.08F;

	/**
	 * Os cubos que todo anjo desenha: a cabeça, o torso, a túnica de cima e a de baixo, os 2 braços, os 2 antebraços (a mão na ponta) e os 2
	 * pés. O antebraço quebrado troca o antebraço pelo toco (o mesmo número). Os planos de todo anjo: as 2 metades da face e a fenda (desde
	 * 05/12/2026, a fenda só é desenhada com o rosto aberto, no golpe: a conta fica como o teto).
	 */
	public static final int CUBOS_FIXOS = 10;
	public static final int PLANOS_FIXOS = 3;
	/** O véu: 1 cubo. A asa inteira: o osso e 2 planos de penas; a quebrada: o osso e 1 plano (as penas rasgadas); o toco: 1 cubo. */
	public static final int MINIMO_VERTICES = (CUBOS_FIXOS + 2) * 24 + PLANOS_FIXOS * 4;
	public static final int TETO_VERTICES = (CUBOS_FIXOS + 3) * 24 + (PLANOS_FIXOS + 4) * 4;
	/** A régua da especificação (6.3). */
	public static final int REGUA_VERTICES = 430;

	/** Os sais (únicos: o {@code SaisDasNovasTest} confere com os das outras aparências). */
	public static final List<String> SAIS = List.of("anjo/textura", "anjo/asas", "anjo/asas_lado", "anjo/rosto", "anjo/sono",
			"anjo/sono_lado", "anjo/antebraco", "anjo/antebraco_lado", "anjo/veu", "anjo/cabeca", "anjo/tamanho");

	public static AparenciaDoAnjo de(UUID u) {
		double a = VariacaoDoNether.unidade(u, "anjo/asas");
		Asas asas = a < P_INTEIRAS ? Asas.INTEIRAS
				: a < P_INTEIRAS + P_UMA_QUEBRADA ? Asas.UMA_QUEBRADA
				: a < P_INTEIRAS + P_UMA_QUEBRADA + P_DUAS_QUEBRADAS ? Asas.DUAS_QUEBRADAS : Asas.TOCOS;
		double r = VariacaoDoNether.unidade(u, "anjo/rosto");
		Rosto rosto = r < P_SERENO ? Rosto.SERENO : r < P_SERENO + P_RACHADO ? Rosto.RACHADO : Rosto.SEM_ROSTO;
		double s = VariacaoDoNether.unidade(u, "anjo/sono");
		Sono sono = s < P_MAOS_NOS_OLHOS ? Sono.MAOS_NOS_OLHOS
				: s < P_MAOS_NOS_OLHOS + P_MAOS_NO_PEITO ? Sono.MAOS_NO_PEITO
				: s < P_MAOS_NOS_OLHOS + P_MAOS_NO_PEITO + P_BRACOS_CAIDOS ? Sono.BRACOS_CAIDOS : Sono.BRACO_ESTENDIDO;
		int antebraco = !VariacaoDoNether.chance(u, "anjo/antebraco", P_ANTEBRACO) ? 0
				: VariacaoDoNether.chance(u, "anjo/antebraco_lado", 0.5) ? 1 : -1;
		return new AparenciaDoAnjo(
				VariacaoDoNether.indice(u, "anjo/textura", TEXTURAS),
				asas,
				VariacaoDoNether.chance(u, "anjo/asas_lado", 0.5),
				rosto, sono,
				VariacaoDoNether.chance(u, "anjo/sono_lado", 0.5),
				antebraco,
				VariacaoDoNether.chance(u, "anjo/veu", P_VEU),
				VariacaoDoNether.faixa(u, "anjo/cabeca", -CABECA_MAX, CABECA_MAX),
				VariacaoDoNether.faixa(u, "anjo/tamanho", TAMANHO_MIN, TAMANHO_MAX));
	}

	/** A asa de um lado ({@code esquerda}: o +x do modelo). */
	public Asa asa(boolean esquerda) {
		return switch (asas) {
			case INTEIRAS -> Asa.INTEIRA;
			case UMA_QUEBRADA -> esquerda == quebradaAEsquerda ? Asa.QUEBRADA : Asa.INTEIRA;
			case DUAS_QUEBRADAS -> Asa.QUEBRADA;
			case TOCOS -> Asa.TOCO;
		};
	}

	/** O antebraço deste lado está quebrado? ({@code antebracoQuebrado}: 1 o esquerdo, −1 o direito, 0 nenhum) */
	public boolean antebracoQuebrado(boolean esquerda) {
		return antebracoQuebrado == (esquerda ? 1 : -1);
	}

	public int cubos() {
		// cada asa é 1 cubo: o osso (a inteira e a quebrada) ou o toco
		return CUBOS_FIXOS + 2 + (veu ? 1 : 0);
	}

	public int planos() {
		int p = PLANOS_FIXOS;
		for (boolean e : new boolean[] {true, false}) {
			p += switch (asa(e)) {
				case INTEIRA -> 2;
				case QUEBRADA -> 1;
				case TOCO -> 0;
			};
		}
		return p;
	}

	/** Os vértices montados por quadro (24 por cubo, 4 por plano): a conta, não a medida. */
	public int vertices() {
		return cubos() * 24 + planos() * 4;
	}

	/** A cabeça inclinada: −1, 0 (reta) ou 1. */
	public int inclinacao() {
		return Math.abs(cabecaZ) < CABECA_RETA ? 0 : cabecaZ > 0 ? 1 : -1;
	}

	/** O que é discreto (para contar as combinações). */
	public String chaveDiscreta() {
		String lado = asas == Asas.UMA_QUEBRADA ? (quebradaAEsquerda ? "e" : "d") : "";
		String braco = sono == Sono.BRACO_ESTENDIDO ? (estendidoAEsquerda ? "e" : "d") : "";
		return textura + "/" + asas + lado + "/" + rosto + "/" + sono + braco + "/" + antebracoQuebrado + "/" + veu + "/" + inclinacao();
	}

	/** As partes opcionais ligadas, pelo nome (o {@code /ddc tex estado}). */
	public List<String> ligadas() {
		List<String> l = new ArrayList<>();
		l.add("asa_e:" + asa(true).name().toLowerCase(Locale.ROOT));
		l.add("asa_d:" + asa(false).name().toLowerCase(Locale.ROOT));
		l.add("rosto:" + rosto.name().toLowerCase(Locale.ROOT));
		l.add("sono:" + sono.name().toLowerCase(Locale.ROOT) + (sono == Sono.BRACO_ESTENDIDO ? (estendidoAEsquerda ? "_e" : "_d") : ""));
		if (antebracoQuebrado != 0) {
			l.add(antebracoQuebrado > 0 ? "antebraco_quebrado_e" : "antebraco_quebrado_d");
		}
		if (veu) {
			l.add("veu");
		}
		if (inclinacao() != 0) {
			l.add(inclinacao() > 0 ? "cabeca_inclinada_e" : "cabeca_inclinada_d");
		}
		return l;
	}

	/** Os traços pedidos pelo {@code /dd tex vitrine anjo} ("maximo", "minimo", "veu", "sem_rosto", "tocos", "maos_nos_olhos"...). */
	public boolean cumpre(String traco) {
		return switch (traco.toLowerCase(Locale.ROOT)) {
			case "maximo" -> vertices() == TETO_VERTICES;
			case "minimo" -> vertices() == MINIMO_VERTICES;
			case "inteiras" -> asas == Asas.INTEIRAS;
			case "uma_quebrada" -> asas == Asas.UMA_QUEBRADA;
			case "duas_quebradas" -> asas == Asas.DUAS_QUEBRADAS;
			case "tocos" -> asas == Asas.TOCOS;
			case "sereno" -> rosto == Rosto.SERENO;
			case "rachado" -> rosto == Rosto.RACHADO;
			case "sem_rosto" -> rosto == Rosto.SEM_ROSTO;
			case "maos_nos_olhos" -> sono == Sono.MAOS_NOS_OLHOS;
			case "maos_no_peito" -> sono == Sono.MAOS_NO_PEITO;
			case "bracos_caidos" -> sono == Sono.BRACOS_CAIDOS;
			case "braco_estendido" -> sono == Sono.BRACO_ESTENDIDO;
			case "antebraco" -> antebracoQuebrado != 0;
			case "sem_antebraco" -> antebracoQuebrado == 0;
			case "veu" -> veu;
			case "sem_veu" -> !veu;
			case "reta" -> inclinacao() == 0;
			case "inclinada" -> inclinacao() != 0;
			default -> true;
		};
	}
}
