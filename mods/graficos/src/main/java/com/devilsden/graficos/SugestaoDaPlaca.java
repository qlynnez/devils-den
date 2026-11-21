package com.devilsden.graficos;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * A SUGESTÃO PELA PLACA na 1ª abertura (a G3, 21/11/2026; o plano da Alpha, 2.4: "a integrada sugere Baixo, a dedicada Alto"): o texto que o
 * driver dá ao OpenGL ({@code GlUtil.getRenderer()} e {@code getVendor()}, GlUtil.java:19-29) diz se a placa é integrada, dedicada ou de
 * software. <b>MEDIDO:</b> a Radeon 680M da máquina do dono (o Ryzen 7 7735HS) diz "AMD Radeon(TM) Graphics", sem o modelo (o latest.log das
 * rodadas da G0, 20/11/2026: "OpenGL Renderer: AMD Radeon(TM) Graphics"). Na dúvida, o Baixo (o degrau que a placa fraca aguenta). Conta pura.
 */
public final class SugestaoDaPlaca {
	/** O que a placa é. */
	public enum Tipo {
		INTEGRADA,
		DEDICADA,
		SOFTWARE,
		DESCONHECIDA
	}

	/** A AMD dedicada: RX, Pro, FirePro, R9/R7 com o modelo (a "R7 Graphics" é APU) e as HD antigas, Vega 56/64, VII. */
	private static final Pattern AMD_DEDICADA = Pattern.compile(
			"\\brx\\s*\\d|radeon\\s*pro|firepro|\\br[79]\\s*\\d{3}|\\bhd\\s*[5-8]\\d{3}\\b|vega\\s*(56|64|frontier)|radeon\\s*vii");
	/** A AMD integrada (a APU): "Radeon(TM) Graphics", "Radeon Vega 8 Graphics", "Radeon R7 Graphics", as 610M a 890M. */
	private static final Pattern AMD_INTEGRADA = Pattern.compile(
			"radeon(\\(tm\\))?\\s*graphics|vega\\s*\\d+\\s*graphics|\\br[2-7]\\s*graphics|\\b\\d{3}m\\b");
	/** A Intel Arc dedicada (A310 a A770, B570, B580); a "Intel(R) Arc(TM) Graphics" sem modelo é a integrada do Core Ultra. */
	private static final Pattern INTEL_ARC_DEDICADA = Pattern.compile("arc(\\(tm\\))?\\s*[ab]\\d{3}");
	private static final Pattern SOFTWARE = Pattern.compile("llvmpipe|softpipe|swiftshader|basic render|gdi generic|software");

	private SugestaoDaPlaca() {
	}

	public static Tipo tipo(String renderer, String vendor) {
		String r = renderer == null ? "" : renderer.toLowerCase(Locale.ROOT);
		String v = vendor == null ? "" : vendor.toLowerCase(Locale.ROOT);
		if (r.isBlank()) {
			return Tipo.DESCONHECIDA;
		}
		if (SOFTWARE.matcher(r).find()) {
			return Tipo.SOFTWARE;
		}
		if (r.contains("nvidia") || r.contains("geforce") || r.contains("quadro") || r.contains("rtx") || v.contains("nvidia")) {
			return Tipo.DEDICADA;
		}
		if (r.contains("intel") || v.contains("intel")) {
			return INTEL_ARC_DEDICADA.matcher(r).find() ? Tipo.DEDICADA : Tipo.INTEGRADA;
		}
		if (r.contains("radeon") || r.contains("amd") || v.contains("ati technologies") || v.contains("amd")) {
			if (AMD_DEDICADA.matcher(r).find()) {
				return Tipo.DEDICADA;
			}
			return AMD_INTEGRADA.matcher(r).find() ? Tipo.INTEGRADA : Tipo.DESCONHECIDA;
		}
		if (r.contains("apple") || r.contains("mali") || r.contains("adreno")) {
			return Tipo.INTEGRADA;
		}
		return Tipo.DESCONHECIDA;
	}

	/** O degrau sugerido: a integrada o Baixo, a dedicada o Alto, a de software o Mínimo; na dúvida, o Baixo. */
	public static Degrau sugestao(Tipo tipo) {
		return switch (tipo) {
			case DEDICADA -> Degrau.ALTO;
			case SOFTWARE -> Degrau.MINIMO;
			default -> Degrau.BAIXO;
		};
	}

	public static Degrau sugestao(String renderer, String vendor) {
		return sugestao(tipo(renderer, vendor));
	}
}
