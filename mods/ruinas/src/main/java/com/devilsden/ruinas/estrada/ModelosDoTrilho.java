package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Caixa;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Peca;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Variante;

/**
 * Os modelos da ferrovia feitos em código (M4A1a): a CHAVE de cada modelo (o que ele desenha), o nome do modelo
 * ("devilsden_ruinas:block/ferrovia/..." — não há arquivo: quem responde é o ModelosDosTrilhos do cliente), as
 * texturas, as variantes com peso do TRILHO e a lista de todas as chaves. Conta pura: o cliente só transforma as caixas
 * em elementos (e inclina os vértices pelo plano da via), e o teste conta as chaves e os quads (a memória).
 *
 * Desde a via contínua (07/10/2026) o dono do trilho tem o nível de 2 a 17 px e a rampa: são 12.032 chaves de trilho e de
 * curva, e mais 3.776 só com o lastro desde o lastro contínuo do trecho sem os trilhos (08/10/2026: as 76 formas em cada
 * nível e rampa), 15.808 ao todo. O jogo NÃO assa todas de uma vez: o bloco do trilho e o da curva têm um modelo só cada,
 * que monta os quads de cada estado na primeira vez que ele aparece na tela e guarda (ModelosDosTrilhos). Os nomes
 * "block/ferrovia/trilho_..." continuam para o item e para o teste.
 */
public final class ModelosDoTrilho {
	/** A pasta (sem arquivo) dos modelos feitos em código. */
	public static final String PASTA = "block/ferrovia/";
	/** O piso da passagem de nível: o asfalto lido na coluna (os quatro do bioma) ou o painel de concreto e borracha. */
	public static final List<String> PISOS = List.of("asfalto", "rachado", "arenoso", "empoeirado", "painel");
	private static final List<String> TEXTURA_DO_PISO = List.of("asfalto", "asfalto_rachado", "asfalto_arenoso", "asfalto_empoeirado", "passagem");

	public enum Tipo { TRILHO, PASSAGEM, PARA_CHOQUE, TRILHO_SOLTO }

	/**
	 * O que um modelo desenha. TRILHO (também o da curva): a forma global, o nível (o topo do lastro mais baixo do passo,
	 * de 2 a 17 px), a rampa (px, saída − entrada), com ou sem os trilhos, o dormente (madeira ou concreto) e a variante;
	 * sem os 'dormentes' (08/10/2026), só o lastro (a laje: GeometriaDoTrilho.soOLastro; sem trilhos, sem variante, e o
	 * dormente não conta). PASSAGEM: a forma, a laje (metade) e o piso. PARA_CHOQUE: o rumo (0-7), a altura (0-7: o topo em
	 * 2 + 2a px) e o dormente. TRILHO_SOLTO: deitado ou erguido (o rumo vai no giro do modelo).
	 */
	public record Chave(Tipo tipo, int forma, int nivel, boolean trilhos, boolean madeira, Variante variante, boolean metade, int piso,
			int rumo, boolean erguido, int rampa, boolean dormentes) {
		public Chave(Tipo tipo, int forma, int nivel, boolean trilhos, boolean madeira, Variante variante, boolean metade, int piso, int rumo,
				boolean erguido, int rampa) {
			this(tipo, forma, nivel, trilhos, madeira, variante, metade, piso, rumo, erguido, rampa, true);
		}

		public Chave(Tipo tipo, int forma, int nivel, boolean trilhos, boolean madeira, Variante variante, boolean metade, int piso, int rumo,
				boolean erguido) {
			this(tipo, forma, nivel, trilhos, madeira, variante, metade, piso, rumo, erguido, 0);
		}

		public static Chave trilho(int forma, int nivel, int rampa, boolean trilhos, boolean madeira, Variante variante) {
			return new Chave(Tipo.TRILHO, forma, nivel, trilhos, madeira, variante, false, 0, 0, false, rampa);
		}

		/**
		 * O dono só com o lastro (o trilho arrancado de todo, 08/10/2026): a laje da via contínua da forma, no nível e na
		 * rampa. Uma chave só por forma, nível e rampa (o dormente de madeira fixo: a laje não depende dele).
		 */
		public static Chave soLastro(int forma, int nivel, int rampa) {
			return new Chave(Tipo.TRILHO, forma, nivel, false, true, Variante.NORMAL, false, 0, 0, false, rampa, false);
		}

		public static Chave passagem(int forma, boolean metade, int piso) {
			return new Chave(Tipo.PASSAGEM, forma, 0, true, false, Variante.NORMAL, metade, piso, 0, false);
		}

		public static Chave paraChoque(int rumo, int altura, boolean madeira) {
			return new Chave(Tipo.PARA_CHOQUE, 0, altura, true, madeira, Variante.NORMAL, false, 0, rumo, false);
		}

		public static Chave trilhoSolto(boolean erguido) {
			return new Chave(Tipo.TRILHO_SOLTO, 0, 0, true, false, Variante.NORMAL, false, 0, 0, erguido);
		}

		/** O caminho do modelo dentro de {@link #PASTA}. */
		public String caminho() {
			String dormente = this.madeira ? "madeira" : "concreto";
			if (this.tipo == Tipo.TRILHO && !this.dormentes) {
				return String.format(Locale.ROOT, "trilho_f%d_n%d_r%d_lastro", this.forma, this.nivel, this.rampa);
			}
			return switch (this.tipo) {
				case TRILHO -> String.format(Locale.ROOT, "trilho_f%d_n%d_r%d_%s_%s_%s", this.forma, this.nivel, this.rampa,
						this.trilhos ? "inteiro" : "dormentes", dormente, this.variante.name().toLowerCase(Locale.ROOT));
				case PASSAGEM -> String.format(Locale.ROOT, "passagem_f%d_%s_%s", this.forma, this.metade ? "meia" : "cheia", PISOS.get(this.piso));
				case PARA_CHOQUE -> String.format(Locale.ROOT, "para_choque_r%d_a%d_%s", this.rumo, this.nivel, dormente);
				case TRILHO_SOLTO -> "trilho_solto_" + (this.erguido ? "erguido" : "deitado");
			};
		}

		/** As caixas que o modelo desenha (px no bloco). */
		public List<Caixa> caixas() {
			return switch (this.tipo) {
				case TRILHO -> this.dormentes ? GeometriaDoTrilho.doDono(this.forma, this.nivel, this.rampa, this.trilhos, this.variante)
						: GeometriaDoTrilho.soOLastro(this.forma, this.nivel, this.rampa);
				case PASSAGEM -> GeometriaDoTrilho.daPassagem(this.forma, this.metade);
				case PARA_CHOQUE -> GeometriaDoTrilho.doParaChoque(this.rumo, this.nivel);
				case TRILHO_SOLTO -> GeometriaDoTrilho.doTrilhoSolto(this.erguido);
			};
		}

		/** As texturas (o nome em textures/block/ do mod) de cada chave de peça, e a da partícula. */
		public Map<String, String> texturas() {
			Map<String, String> t = new LinkedHashMap<>();
			t.put("lastro", "lastro");
			t.put("dormente", this.madeira ? "dormente_madeira" : "dormente_concreto");
			t.put("trilho", "trilho");
			t.put("piso", TEXTURA_DO_PISO.get(this.piso));
			t.put("para_choque", "para_choque");
			t.put("particle", switch (this.tipo) {
				case TRILHO -> "lastro";
				case PASSAGEM -> TEXTURA_DO_PISO.get(this.piso);
				case PARA_CHOQUE -> "para_choque";
				case TRILHO_SOLTO -> "trilho";
			});
			return t;
		}
	}

	/** Uma variante sorteada pelo jogo (pela posição do bloco) e o peso dela. */
	public record Peso(Chave chave, int peso) {
	}

	private static final Pattern TRILHO = Pattern.compile("trilho_f(\\d+)_n(\\d+)_r(-?\\d)_(inteiro|dormentes)_(madeira|concreto)_([a-z]+)");
	private static final Pattern LASTRO = Pattern.compile("trilho_f(\\d+)_n(\\d+)_r(-?\\d)_lastro");
	private static final Pattern PASSAGEM = Pattern.compile("passagem_f(\\d+)_(cheia|meia)_([a-z]+)");
	private static final Pattern PARA_CHOQUE = Pattern.compile("para_choque_r(\\d)_a(\\d)_(madeira|concreto)");
	private static final Pattern TRILHO_SOLTO = Pattern.compile("trilho_solto_(deitado|erguido)");

	private ModelosDoTrilho() {
	}

	/** A chave de um caminho (dentro de {@link #PASTA}), ou null se não for um modelo da ferrovia. */
	public static Chave ler(String caminho) {
		Matcher m = TRILHO.matcher(caminho);
		if (m.matches()) {
			int forma = Integer.parseInt(m.group(1));
			int nivel = Integer.parseInt(m.group(2));
			int rampa = Integer.parseInt(m.group(3));
			Variante v = variante(m.group(6));
			boolean curva = !FormasDoTrilho.eReta(forma);
			if (forma >= FormasDoTrilho.TODAS || v == null || nivel < GeometriaDoTrilho.NIVEL_DO_DONO_DE
					|| nivel >= GeometriaDoTrilho.NIVEL_DO_DONO_DE + GeometriaDoTrilho.NIVEIS_DO_DONO || Math.abs(rampa) > GeometriaDoTrilho.rampaMaxima(curva)) {
				return null;
			}
			return Chave.trilho(forma, nivel, rampa, m.group(4).equals("inteiro"), m.group(5).equals("madeira"), v);
		}
		m = LASTRO.matcher(caminho);
		if (m.matches()) {
			int forma = Integer.parseInt(m.group(1));
			int nivel = Integer.parseInt(m.group(2));
			int rampa = Integer.parseInt(m.group(3));
			if (forma >= FormasDoTrilho.TODAS || nivel < GeometriaDoTrilho.NIVEL_DO_DONO_DE || nivel >= GeometriaDoTrilho.NIVEL_DO_DONO_DE + GeometriaDoTrilho.NIVEIS_DO_DONO
					|| Math.abs(rampa) > GeometriaDoTrilho.rampaMaxima(!FormasDoTrilho.eReta(forma))) {
				return null;
			}
			return Chave.soLastro(forma, nivel, rampa);
		}
		m = PASSAGEM.matcher(caminho);
		if (m.matches()) {
			int forma = Integer.parseInt(m.group(1)), piso = PISOS.indexOf(m.group(3));
			return forma >= FormasDoTrilho.TODAS || piso < 0 ? null : Chave.passagem(forma, m.group(2).equals("meia"), piso);
		}
		m = PARA_CHOQUE.matcher(caminho);
		if (m.matches()) {
			return Chave.paraChoque(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), m.group(3).equals("madeira"));
		}
		m = TRILHO_SOLTO.matcher(caminho);
		if (m.matches()) {
			return Chave.trilhoSolto(m.group(1).equals("erguido"));
		}
		return null;
	}

	private static Variante variante(String nome) {
		for (Variante v : Variante.values()) {
			if (v.name().toLowerCase(Locale.ROOT).equals(nome)) {
				return v;
			}
		}
		return null;
	}

	/**
	 * As variantes do bloco dono, com peso (o jogo sorteia uma pela posição: o mesmo bloco não fica igual ao vizinho).
	 * Só a reta tem o dormente podre (no concreto, trincado), o dormente que falta, a junta e o trilho flambado (proposta
	 * do agente, trilho.md 10): madeira 62/18/10/7/3, concreto 80/8/5/5/2; sem os trilhos, só as três primeiras. A curva
	 * fica com a normal.
	 */
	public static List<Peso> variantes(int forma, int nivel, int rampa, boolean trilhos, boolean madeira) {
		List<Peso> l = new ArrayList<>();
		if (!FormasDoTrilho.eReta(forma)) {
			l.add(new Peso(Chave.trilho(forma, nivel, rampa, trilhos, madeira, Variante.NORMAL), 1));
			return l;
		}
		int[] pesos = madeira ? new int[] {62, 18, 10, 7, 3} : new int[] {80, 8, 5, 5, 2};
		for (Variante v : Variante.values()) {
			if (!trilhos && (v == Variante.JUNTA || v == Variante.FLAMBADO)) {
				continue;
			}
			l.add(new Peso(Chave.trilho(forma, nivel, rampa, trilhos, madeira, v), pesos[v.ordinal()]));
		}
		return l;
	}

	/**
	 * ⚑ As chaves do bloco dono pelo estado dele, a conta que o cliente (ModelosDosTrilhos.ViaAssada) faz com cada estado do
	 * TRILHO e do TRILHO_NA_CURVA: com os dormentes, as variantes com peso ({@link #variantes}); sem eles (o TRILHO de estado
	 * so_lastro, o TRILHO_NA_CURVA de dormente nenhum: o lastro contínuo do trecho sem os trilhos, 08/10/2026), uma chave só,
	 * a laje ({@link Chave#soLastro}), sem dormente nem trilho e sem variante. O teste confere por aqui que o estado novo não
	 * desenha trilho nem dormente.
	 */
	public static List<Peso> doDono(int forma, int nivel, int rampa, boolean trilhos, boolean dormentes, boolean madeira) {
		if (!dormentes) {
			return List.of(new Peso(Chave.soLastro(forma, nivel, rampa), 1));
		}
		return variantes(forma, nivel, rampa, trilhos, madeira);
	}

	/** A chave da textura de cada peça (o "#nome" das faces). */
	public static String texturaDa(Peca peca) {
		return switch (peca) {
			case LASTRO -> "lastro";
			case DORMENTE, DORMENTE_PODRE -> "dormente";
			case TRILHO, TALA, TRILHO_EMBUTIDO, SULCO -> "trilho";
			case LAJE -> "lastro";
			case PISO -> "piso";
			case POSTE, VIGA -> "para_choque";
		};
	}

	/**
	 * Todas as chaves dos blocos da ferrovia feitos em código: as retas com as variantes e as 72 formas de curva, em cada
	 * nível e rampa, e as 76 formas só com o lastro (08/10/2026); as 760 de passagem, os 128 para-choques e os 2 trilhos
	 * soltos. As de trilho e de curva não são assadas todas: o cliente monta só as que aparecem (a classe).
	 */
	public static List<Chave> todas() {
		List<Chave> l = new ArrayList<>();
		for (int nivel = GeometriaDoTrilho.NIVEL_DO_DONO_DE; nivel < GeometriaDoTrilho.NIVEL_DO_DONO_DE + GeometriaDoTrilho.NIVEIS_DO_DONO; nivel++) {
			for (int forma = 0; forma < FormasDoTrilho.TODAS; forma++) {
				int r = GeometriaDoTrilho.rampaMaxima(!FormasDoTrilho.eReta(forma));
				for (int rampa = -r; rampa <= r; rampa++) {
					for (boolean madeira : new boolean[] {true, false}) {
						for (boolean trilhos : FormasDoTrilho.eReta(forma) ? new boolean[] {true, false} : new boolean[] {true}) {
							for (Peso p : variantes(forma, nivel, rampa, trilhos, madeira)) {
								l.add(p.chave());
							}
						}
					}
					l.add(Chave.soLastro(forma, nivel, rampa));
				}
			}
		}
		for (int forma = 0; forma < FormasDoTrilho.TODAS; forma++) {
			for (boolean metade : new boolean[] {false, true}) {
				for (int piso = 0; piso < PISOS.size(); piso++) {
					l.add(Chave.passagem(forma, metade, piso));
				}
			}
		}
		for (int rumo = 0; rumo < 8; rumo++) {
			for (int altura = 0; altura < GeometriaDoTrilho.ALTURAS_DO_PARA_CHOQUE; altura++) {
				for (boolean madeira : new boolean[] {true, false}) {
					l.add(Chave.paraChoque(rumo, altura, madeira));
				}
			}
		}
		l.add(Chave.trilhoSolto(false));
		l.add(Chave.trilhoSolto(true));
		return l;
	}
}
