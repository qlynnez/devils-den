package com.devilsden.criaturas.acoes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Uma AÇÃO da criatura (a V3, 20/11/2026; o formato 1 das ações, o doc 21): o que um {@code assets/devilsden_criaturas/acoes/<nome>.json}
 * diz, lido pelo {@link LeitorDeAcoes} (a conta pura, no lado comum, para o teste). O cliente a monta num {@code AnimationDefinition} (o
 * {@code AcoesDaCriatura}).
 * <p>
 * Os valores dos canais são a ENTRADA do {@code KeyframeAnimations} do jogo (a convenção do formato 1 da biblioteca de peças): a rotação em
 * graus (o {@code degreeVec}), a posição pelo {@code posVec} (o jogo troca o sinal do Y), absolutos a partir do esqueleto reto, SOMADOS à pose
 * do quadro. Cada quadro-chave é {@code [t, x, y, z]}, o tempo em segundos.
 *
 * @param nome       o nome (o do arquivo)
 * @param duracao    a duração (s): o tempo do último quadro-chave
 * @param laco       a ação inteira em laço (o rastejar, as esperas, o debater)
 * @param lacoDe     o começo da parte em laço (s; o tremor do atordoado e do recuo), ou −1
 * @param lacoAte    o fim da parte em laço (s), ou −1
 * @param gatilhos   quem a dispara: {@code andar}, {@code espera}, {@code evento:<id>}, {@code fase:<FASE>}, {@code marca:<MARCA>}
 * @param entra      a mistura de entrada (s)
 * @param sai        a mistura de saída (s)
 * @param cabecaLivre a cabeça segue o jogador por cima ({@code "cabeca": "jogador"}); falso: a ação manda na cabeça
 * @param apoios     o IK dos apoios vale por baixo (o rastejar, as esperas, o debater): a ação não traz os ossos das cadeias
 * @param espelhavel pode tocar espelhada (a esquerda pela direita), pela semente
 * @param soma       a camada somada por cima do andar (o debater), em vez de trocar o corpo
 * @param ossos      os canais de cada osso
 * @param alvos      os alvos dos apoios ({@code a_e}, ..., {@code pe_d}) no espaço da raiz do jogo (X para a esquerda, Y para BAIXO, Z para trás,
 *                   a origem no pivô da raiz, no chão), px; para o IK das cadeias que não são as do trailer
 * @param ikDosAlvos as cadeias desta ação vão TODAS pelo IK do jogo até os alvos ({@code "ik": "alvos"}): o JSON não traz a rotação assada
 *                   delas (o IK do Blender sem polo virava a dobra nas chaves novas); com {@code "ik": "assado"}, a rotação do Blender vale
 *                   nas cadeias do trailer
 * @param tremorDe   o começo da parte do TREMOR (s; o {@code "tremor"} do JSON: o atordoado, o recuo, o levantar), ou −1: a amplitude dela
 *                   varia pela semente ({@link JeitoDasAcoes})
 * @param tremorAte  o fim da parte do tremor (s), ou −1
 */
public record Acao(String nome, float duracao, boolean laco, float lacoDe, float lacoAte, List<String> gatilhos, float entra, float sai,
		boolean cabecaLivre, boolean apoios, boolean espelhavel, boolean soma, Map<String, Canais> ossos, Map<String, float[][]> alvos,
		boolean ikDosAlvos, float tremorDe, float tremorAte) {

	/** Tem a parte do tremor. */
	public boolean temTremor() {
		return this.tremorDe >= 0.0F && this.tremorAte > this.tremorDe;
	}

	/** A parte do tremor é a parte em laço (o tremor que repete: o atordoado, o recuo). */
	public boolean tremorEmLaco() {
		return this.temTremor() && this.temLacoNoFim() && Math.abs(this.tremorDe - this.lacoDe) < 1e-4F && Math.abs(this.tremorAte - this.lacoAte) < 1e-4F;
	}

	/** Os canais de um osso (null: o canal não mexe); cada linha {@code [t, x, y, z]}. */
	public record Canais(float[][] rotacao, float[][] posicao) {
	}

	/** Tem a parte em laço (o tremor). */
	public boolean temLacoNoFim() {
		return this.lacoDe >= 0.0F && this.lacoAte > this.lacoDe;
	}

	/**
	 * O tempo da ação depois de {@code decorrido} segundos: no laço inteiro, o resto da divisão; com a parte em laço e {@code segura}
	 * (a fase ou a marca ainda vale), volta ao começo da parte; senão, preso no fim (segura o último quadro).
	 */
	public float tempo(float decorrido, boolean segura) {
		if (decorrido <= 0.0F) {
			return 0.0F;
		}
		if (this.laco) {
			return this.duracao > 0.0F ? decorrido % this.duracao : 0.0F;
		}
		if (segura && this.temLacoNoFim() && decorrido > this.lacoDe) {
			float parte = this.lacoAte - this.lacoDe;
			return this.lacoDe + (decorrido - this.lacoDe) % parte;
		}
		return Math.min(decorrido, this.duracao);
	}

	/** Tem um gatilho. */
	public boolean disparadaPor(String gatilho) {
		return this.gatilhos.contains(gatilho);
	}

	/**
	 * A ação ESPELHADA (a esquerda pela direita): os ossos e os alvos de um lado trocam de nome com os do outro ({@link #outroLado}); a
	 * rotação (x, y, z) vira (x, −y, −z) e a posição (x, y, z) vira (−x, y, z) (o espelho em X: M·R·M com M = diag(−1, 1, 1) troca o sinal
	 * do giro em volta de Y e de Z). As pernas ficam como estão ({@link #perna}). Na ação assada (com os alvos), as cadeias espelhadas vão
	 * pelo IK dos alvos espelhados ({@link #ikDosAlvos} na cópia).
	 */
	public Acao espelhada() {
		Map<String, Canais> ossos = new LinkedHashMap<>();
		for (Map.Entry<String, Canais> e : this.ossos.entrySet()) {
			Canais c = e.getValue();
			if (perna(e.getKey())) {
				ossos.put(e.getKey(), c);
				continue;
			}
			ossos.put(outroLado(e.getKey()), new Canais(espelhar(c.rotacao(), 1.0F, -1.0F, -1.0F), espelhar(c.posicao(), -1.0F, 1.0F, 1.0F)));
		}
		Map<String, float[][]> alvos = new LinkedHashMap<>();
		for (Map.Entry<String, float[][]> e : this.alvos.entrySet()) {
			alvos.put(perna(e.getKey()) ? e.getKey() : outroLado(e.getKey()), perna(e.getKey()) ? e.getValue() : espelhar(e.getValue(), -1.0F, 1.0F, 1.0F));
		}
		boolean ik = this.ikDosAlvos;
		if (!this.ikDosAlvos && !alvos.isEmpty()) {
			// a rotação assada de um braço no outro (o zigue-zague de repouso dos dois lados não é o espelho exato) vira a dobra: a cadeia
			// espelhada sai do JSON e vai pelo IK do jogo até o alvo espelhado
			ossos.keySet().removeIf(o -> alvos.keySet().stream().anyMatch(enc -> daCadeia(o, enc)));
			ik = true;
		}
		return new Acao(this.nome + "#espelho", this.duracao, this.laco, this.lacoDe, this.lacoAte, this.gatilhos, this.entra, this.sai,
				this.cabecaLivre, this.apoios, this.espelhavel, this.soma, ossos, alvos, ik, this.tremorDe, this.tremorAte);
	}

	/** O osso é da cadeia do encaixe ({@code a_e}: {@code braco_a_e_<n>} e {@code mao_a_e}; {@code pe_e}: a coxa, a canela e o pé). */
	public static boolean daCadeia(String osso, String encaixe) {
		if (encaixe.startsWith("pe_")) {
			String l = encaixe.substring(3);
			return osso.equals("coxa_" + l) || osso.equals("canela_" + l) || osso.equals("pe_" + l);
		}
		return osso.equals("mao_" + encaixe) || osso.startsWith("braco_" + encaixe + "_");
	}

	/**
	 * As pernas não espelham: os joelhos do trailer dobram para lados opostos (o esquerdo para trás, o direito para a frente,
	 * {@code criatura.py:55}): a rotação de um lado no outro dobraria o joelho ao contrário.
	 */
	static boolean perna(String nome) {
		return nome.startsWith("coxa_") || nome.startsWith("canela_") || nome.startsWith("pe_");
	}

	private static float[][] espelhar(float[][] chaves, float kx, float ky, float kz) {
		if (chaves == null) {
			return null;
		}
		float[][] s = new float[chaves.length][];
		for (int i = 0; i < chaves.length; i++) {
			float[] c = chaves[i];
			s[i] = new float[] {c[0], kx * c[1], ky * c[2], kz * c[3]};
		}
		return s;
	}

	/**
	 * O nome do outro lado: o último pedaço de lado ({@code _e} ↔ {@code _d}) dos ossos dos braços ({@code braco_<encaixe>_<lado>_<n>},
	 * {@code mao_<encaixe>_<lado>}), das pernas ({@code coxa_<lado>}, {@code canela_<lado>}, {@code pe_<lado>}) e dos alvos
	 * ({@code a_e}, {@code pe_d}); o resto (o tronco, o pescoço, a cabeça, os brotos, os encaixes do meio) fica.
	 */
	public static String outroLado(String nome) {
		String[] p = nome.split("_");
		int lado = -1;
		if (p[0].equals("braco") && p.length == 4) {
			lado = 2;
		} else if (p[0].equals("mao") && p.length == 3) {
			lado = 2;
		} else if (p.length == 2 && (p[0].equals("coxa") || p[0].equals("canela") || p[0].equals("pe") || p[0].length() == 1)) {
			lado = 1;
		}
		if (lado < 0 || !(p[lado].equals("e") || p[lado].equals("d"))) {
			return nome;
		}
		p[lado] = p[lado].equals("e") ? "d" : "e";
		return String.join("_", p);
	}
}
