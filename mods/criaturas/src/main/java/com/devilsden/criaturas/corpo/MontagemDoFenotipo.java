package com.devilsden.criaturas.corpo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.criaturas.genoma.Fenotipo;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genomas;

import net.minecraft.nbt.CompoundTag;

/**
 * A MONTAGEM DO FENÓTIPO na árvore do indivíduo (a V2, pacote 2, 20/11/2026; a família V-c, o arquivo da V2): o fenótipo
 * ({@code Fenotipo.de(genoma, volta)}, o pacote 1 da V2) vira a árvore da criatura, com as PEÇAS DAS FAMÍLIAS do lab
 * ({@code lab/criaturas/partes_*.py}, os {@code .bbmodel} da biblioteca) e os BRAÇOS que a cadeia do trailer não serve. E a POSE DE PARTIDA
 * (a {@link #postura}), a conta pura que o {@code AplicaFenotipo} aplica a cada quadro até a V3 posar.
 * <p>
 * <b>A árvore</b> ({@link #montar}, UMA vez por árvore: a semente e a volta; o rascunho da V1, o doc 21, 2.7):
 * <ol>
 * <li>os ajustes dos ossos do trailer (o {@code Fenotipo.Ajuste} campo a campo: a massa nos cubos, a quebra, a torção, a cabeça, o pescoço,
 * a mandíbula, as pernas escondidas da aranha e da arrastada);</li>
 * <li>os encaixes do trailer sem braço saem ({@code tirar}); o braço que a cadeia do trailer serve fica (o {@code c_e} que a forma A
 * escondeu aparece); o outro sai e a família {@code bracos} monta um com os MESMOS nomes (a V3 os acha): cada segmento uma CAIXA do
 * comprimento e da grossura do gene ({@code porCaixa}), o NÓ na junta em parte das criaturas ({@code no_v<k>}), a ESPORA rara
 * ({@code espora_v<k>}), a PALMA ({@code palma_v<k>}), os DEDOS (caixas FINO, em leque ou não) e as GARRAS das mãos com unha
 * ({@code garra_v<k>});</li>
 * <li>as PARTES das famílias ({@code porPeca}): a peça do gene numa das variantes do lab (sorteada pela semente e pelo nome da parte), na
 * escala do {@code tamanho} ÷ a maior medida da peça-base ({@link #MEDIDAS}), esticada de 0,8 a 1,25 em cada eixo (a "aveia" vira forma),
 * de pé na normal da superfície do osso e girada em volta dela.</li>
 * </ol>
 * <b>A pose de partida</b> ({@link #postura}): o corpo do trailer posto (a pose de rastejar ou de pé da biblioteca, SEM a quebra e o giro da
 * cabeça do trailer: os do genoma ficam no PartPose) e os BRAÇOS do fenótipo num jeito por braço (a PERNA que alcança o chão, o ERGUIDO, o
 * PARA A FRENTE, o CAÍDO que arrasta, o ENCOLHIDO), conta pura sobre os números do {@code ModelPart}; o corpo assenta no chão (nada enterrado,
 * a arrastada deitada). É PROPOSTA da V2 até a V3 (o rastejar procedural) posar: a V3 a desliga no {@code AplicaFenotipo}.
 * <p>
 * Os sais: {@code 0xA1FA_0280L} a {@code 0xA1FA_0284L} (a faixa da V2, pacote 2: até 02FF).
 */
public final class MontagemDoFenotipo {
	static final long SAL_VARIANTE = 0xA1FA_0280L;
	static final long SAL_ESTICA = 0xA1FA_0281L;
	static final long SAL_BRACO = 0xA1FA_0282L;
	static final long SAL_POSTURA = 0xA1FA_0283L;
	static final long SAL_NOS = 0xA1FA_0284L;

	/** A maior medida de cada peça-base (px): a mesma do {@code MEDIDAS} do {@code lab/criaturas/partes_base.py} (o teste confere). */
	public static final Map<String, Float> MEDIDAS = Map.ofEntries(Map.entry("tumor_0", 6.0F), Map.entry("tumor_1", 6.0F),
			Map.entry("tumor_2", 6.0F), Map.entry("tumor_3", 6.0F), Map.entry("vertebra", 2.5F), Map.entry("espinho", 4.8F),
			Map.entry("costela", 5.0F), Map.entry("cabeca_atrofiada", 4.5F), Map.entry("mandibula_partida_e", 3.5F),
			Map.entry("mandibula_partida_d", 3.5F), Map.entry("boca_vertical", 6.0F), Map.entry("broto", 7.0F), Map.entry("toco", 6.0F),
			Map.entry("placa_0", 5.0F), Map.entry("placa_1", 5.0F), Map.entry("placa_2", 5.0F), Map.entry("bota", 5.0F),
			Map.entry("capacete", 5.0F), Map.entry("alca", 6.0F), Map.entry("massa_arrastada", 12.2F), Map.entry("no", 2.0F),
			Map.entry("espora", 2.0F), Map.entry("palma", 2.6F), Map.entry("garra", 1.4F));
	/** Quantas variantes ({@code <base>_v0} a {@code _v<n-1>}) cada peça-base tem no lab (o teste confere com a biblioteca). */
	public static final Map<String, Integer> VARIANTES = Map.ofEntries(Map.entry("tumor_0", 3), Map.entry("tumor_1", 3),
			Map.entry("tumor_2", 3), Map.entry("tumor_3", 3), Map.entry("vertebra", 3), Map.entry("espinho", 3), Map.entry("costela", 3),
			Map.entry("cabeca_atrofiada", 3), Map.entry("mandibula_partida_e", 2), Map.entry("mandibula_partida_d", 2),
			Map.entry("boca_vertical", 3), Map.entry("broto", 4), Map.entry("toco", 3), Map.entry("placa_0", 2), Map.entry("placa_1", 2),
			Map.entry("placa_2", 2), Map.entry("bota", 2), Map.entry("capacete", 2), Map.entry("alca", 2), Map.entry("massa_arrastada", 3),
			Map.entry("no", 3), Map.entry("espora", 2), Map.entry("palma", 3), Map.entry("garra", 2));

	/** As chances do braço da família (PROPOSTA; nenhuma em 100%): a criatura de juntas com nó, a espora num segmento, a garra na unha. */
	public static final float CHANCE_DE_NOS = 0.55F;
	public static final float CHANCE_DE_ESPORA = 0.22F;
	/** A parte da espinha e da crosta que foge do estilo da criatura (PROPOSTA). */
	public static final float DESVIO_DO_ESTILO = 0.2F;

	/** O chão do modelo (px, o y para baixo): a raiz fica nele. */
	static final float CHAO = Montagem.CHAO;

	private MontagemDoFenotipo() {
	}

	// ================================================================================================ a árvore

	/**
	 * Monta o fenótipo na árvore do indivíduo (a chamada da {@link Montagem}, uma vez por árvore).
	 *
	 * @param arvore o rascunho da árvore do indivíduo (o corpo do trailer na forma do genoma)
	 * @param genoma o genoma da criatura
	 * @param volta  a volta mudada (uma cópia)
	 */
	public static void montar(Montagem.Rascunho arvore, Genoma genoma, CompoundTag volta) {
		editar(arvore, Fenotipo.de(genoma, volta));
	}

	/** O que a {@link #montar} faz, com o fenótipo pronto (o teste o chama). */
	public static void editar(Montagem.Rascunho r, Fenotipo f) {
		Orcamento o = orcamento(f);
		for (Map.Entry<String, Fenotipo.Ajuste> e : f.ossos().entrySet()) {
			if (r.tem(e.getKey())) {
				Fenotipo.Ajuste a = e.getValue();
				r.ajustar(e.getKey(), new Montagem.Ajuste(a.visivel(), a.semCubos(), a.rx(), a.ry(), a.rz(), a.cx(), a.cy(), a.cz(), a.dx(), a.dy(),
						a.dz()));
			}
		}
		for (String e : f.semBraco()) {
			if (r.tem(Ossos.braco(e, 1))) {
				r.tirar(Ossos.braco(e, 1));
			}
		}
		boolean semPescoco = !f.ossos().getOrDefault(Ossos.PESCOCO_A, Fenotipo.Ajuste.NADA).visivel();
		Sorte s = new Sorte(f.semente(), SAL_BRACO);
		int noDaCriatura = s.ate(VARIANTES.get("no"));
		int palmaDaCriatura = s.ate(VARIANTES.get("palma"));
		int garraDaCriatura = s.ate(VARIANTES.get("garra"));
		for (Fenotipo.Braco b : f.bracos()) {
			String raiz = Ossos.braco(b.encaixe(), 1);
			if (b.doTrailer() && r.tem(raiz)) {
				r.mostrar(raiz, true); // o c_e que a forma A escondeu: o fenótipo manda
				continue;
			}
			if (r.tem(raiz)) {
				r.tirar(raiz);
			}
			if (b.estado() != Fenotipo.Estado.INTEIRO) {
				continue; // o toco e o broto são partes (as famílias tocos e brotos)
			}
			String ancora = b.ancora();
			float aoLongo = b.aoLongo();
			float emVolta = b.emVolta();
			if (semPescoco && ancora.equals(Ossos.PESCOCO_A)) { // a nuca sem pescoço: o braço sai do alto das costas
				ancora = Ossos.TRONCO_B;
				aoLongo = 0.95F;
				emVolta = 0.5F;
			}
			if (!r.tem(ancora)) {
				continue;
			}
			Sorte sb = sorteDoBraco(f.semente(), b.encaixe());
			Montagem.Lugar l = r.superficie(ancora, aoLongo, emVolta);
			String pai = ancora;
			float[] pivo = {l.x(), l.y(), l.z()};
			for (int k = 0; k < b.segmentos().size(); k++) {
				Fenotipo.Segmento seg = b.segmentos().get(k);
				float g = seg.grossura();
				r.porCaixa(seg.nome(), pai, pivo, new float[] {seg.rx(), seg.ry(), seg.rz()}, new float[] {-g / 2, 0, -g / 2, g, seg.comprimento(), g}, null);
				if (o.nos().contains(seg.nome())) {
					float k0 = g * sb.entre(1.3F, 1.7F) / MEDIDAS.get("no");
					r.porPeca(seg.nome() + "_no", "no_v" + ((noDaCriatura + (sb.chance(0.25F) ? 1 : 0)) % VARIANTES.get("no")), seg.nome(),
							new float[3], new float[] {0, sb.entre(0, 90), 0}, new float[] {k0, k0 * sb.entre(0.8F, 1.2F), k0});
				}
				if (o.esporas().contains(seg.nome())) {
					Montagem.Lugar le = r.superficie(seg.nome(), sb.entre(0.3F, 0.8F), sb.unidade());
					float ke = g * sb.entre(0.8F, 1.3F) / MEDIDAS.get("espora") * 1.6F;
					r.porPeca(seg.nome() + "_espora", "espora_v" + sb.ate(VARIANTES.get("espora")), seg.nome(), new float[] {le.x(), le.y(), le.z()},
							Montagem.grausParaNormal(le.nx(), le.ny(), le.nz(), sb.entre(0, 360)), new float[] {ke, ke, ke});
				}
				pai = seg.nome();
				pivo = new float[] {0, seg.comprimento(), 0};
			}
			mao(r, b.mao(), pai, pivo, sb, palmaDaCriatura, garraDaCriatura, o.dedos().getOrDefault(b.mao().nome(), b.mao().dedos()),
					o.garras().contains(b.mao().nome()));
		}
		for (Fenotipo.Parte p : f.partes()) {
			if (r.tem(p.ancora()) && !o.fora().contains(p.nome())) {
				parte(r, f.semente(), p);
			}
		}
	}

	static Sorte sorteDoBraco(long semente, String encaixe) {
		return new Sorte(semente ^ Genoma.indiceDoEncaixe(encaixe) * 0x632BE59BD9B4E019L, SAL_BRACO);
	}

	/** A mão: a palma (a peça da criatura, na grossura da mão), os dedos desenhados (caixas FINO) e as garras (as mãos com unha). */
	private static void mao(Montagem.Rascunho r, Fenotipo.Mao m, String pai, float[] pivo, Sorte s, int palma, int garra, int dedos,
			boolean garras) {
		float pg = Math.max(0.6F, m.grossura());
		r.porPeca(m.nome(), "palma_v" + palma, pai, pivo, new float[] {0, s.entre(-25, 25), 0}, new float[] {pg, pg * s.entre(0.9F, 1.25F), pg});
		float[] c = r.caixaDoOsso(m.nome());
		float ponta = c != null ? c[4] : 2.4F * pg;
		float x0 = c != null ? c[0] : -pg;
		float largura = c != null ? c[3] - c[0] : 2 * pg;
		float t = Math.max(0.42F, Math.min(0.8F, 0.3F + 0.25F * pg));
		float curva = s.entre(5, 30);
		for (int d = 0; d < dedos; d++) {
			float x = x0 + (d + 0.5F) * (largura / dedos);
			float leque = m.leque() ? (d - (dedos - 1) / 2.0F) * s.entre(7, 13) : s.entre(-4, 4);
			String dedo = m.nome() + "_dedo_" + (d + 1);
			float comprimento = m.comprimentoDosDedos() * s.entre(0.8F, 1.15F);
			r.porCaixa(dedo, m.nome(), new float[] {x, ponta, 0}, new float[] {-curva * s.entre(0.6F, 1.3F), 0, leque},
					new float[] {-t / 2, 0, -t / 2, t, comprimento, t}, Montagem.Nivel.FINO);
			if (garras) {
				float kg = t / 0.45F;
				r.porPeca(dedo + "_garra", "garra_v" + garra, dedo, new float[] {0, comprimento, 0}, new float[] {-s.entre(15, 45), 0, 0},
						new float[] {kg, kg * s.entre(0.9F, 1.4F), kg});
			}
		}
	}

	/** Uma parte de família: a variante pela semente e pelo nome, a escala do tamanho, o esticão, de pé na normal com o giro. */
	private static void parte(Montagem.Rascunho r, long semente, Fenotipo.Parte p) {
		String base = p.peca();
		Float medida = MEDIDAS.get(base);
		if (medida == null) {
			throw new IllegalArgumentException("a peça " + base + " (a parte " + p.nome() + ", família " + p.familia() + ") não tem família no lab");
		}
		int v = variante(semente, p);
		boolean firme = p.familia().equals(Fenotipo.ESPINHA) || p.familia().equals(Fenotipo.CROSTA);
		Sorte e = new Sorte(semente ^ (long) p.nome().hashCode() * 0xBF58476D1CE4E5B9L, SAL_ESTICA);
		float k = Math.max(0.05F, p.tamanho()) / medida;
		float[] escala = firme ? new float[] {k * e.entre(0.9F, 1.1F), k * e.entre(0.9F, 1.1F), k * e.entre(0.9F, 1.1F)}
				: new float[] {k * e.entre(0.8F, 1.25F), k * e.entre(0.75F, 1.3F), k * e.entre(0.8F, 1.25F)};
		Montagem.Lugar l = r.superficie(p.ancora(), p.aoLongo(), p.emVolta());
		float[] graus = Montagem.grausParaNormal(l.nx(), l.ny(), l.nz(), p.giro());
		r.porPeca(p.nome(), base + "_v" + v, p.ancora(), new float[] {l.x(), l.y(), l.z()}, graus, escala);
	}

	// ================================================================================================ o orçamento do desenho de perto

	/**
	 * O ORÇAMENTO de uma criatura (o desenho de perto, o nível 0: ≤ {@link #ORCAMENTO} caixas, ~4.800 vértices por passada, o teto medido da
	 * V1; o doc 21, 2.11): o que fica de fora quando o fenótipo pesa demais e os enfeites que cabem.
	 *
	 * @param fora     as partes das famílias que não se desenham (na ordem do corte: os espinhos, as placas além de 4, os tumores menores além
	 *                 de 4, as costelas, uma vértebra sim e uma não)
	 * @param dedos    os dedos desenhados por mão, quando menos que o gene (o corte depois das partes; nunca menos que 2)
	 * @param garras   as mãos com garra (o gene da unha), quando cabem
	 * @param nos      os segmentos com o nó na junta (a criatura de juntas com nó: {@link #CHANCE_DE_NOS}), quando cabem
	 * @param esporas  os segmentos com a espora, quando cabem
	 * @param caixas   a conta das caixas do nível 0 com tudo isso (a estimativa, por cima: o teste a confere contra o desenho)
	 * @param inteiro  a conta sem corte nenhum (o fenótipo inteiro com os enfeites)
	 */
	public record Orcamento(java.util.Set<String> fora, Map<String, Integer> dedos, java.util.Set<String> garras, java.util.Set<String> nos,
			java.util.Set<String> esporas, int caixas, int inteiro) {
	}

	/** O teto de caixas no nível 0 (o teto medido da V1: ~4.800 vértices por passada; o doc 21, 2.11). */
	public static final int ORCAMENTO = 200;
	/** As caixas desenhadas do corpo do trailer em cada forma sem os 6 braços e sem o broto do trailer (o fenótipo o esconde). */
	static final int[] CORPO = {58, 65, 66};
	/** As caixas das pernas, do pescoço (com a cabeça e a mandíbula) e da mandíbula, por forma. */
	static final int[] PERNAS = {9, 9, 8};
	static final int[] PESCOCO = {10, 11, 12};
	/** As caixas de cada braço do trailer (os segmentos, a mão e os caroços deles), pelo encaixe. */
	static final Map<String, Integer> CADEIAS = Map.of("a_e", 15, "a_d", 15, "b_e", 13, "b_d", 14, "c_d", 9, "c_e", 9);
	/** Os cubos de cada peça-base (todas as variantes de uma base têm o mesmo número: o lab confere). */
	public static final Map<String, Integer> CUBOS = Map.ofEntries(Map.entry("tumor_0", 2), Map.entry("tumor_1", 2), Map.entry("tumor_2", 2),
			Map.entry("tumor_3", 2), Map.entry("vertebra", 1), Map.entry("espinho", 2), Map.entry("costela", 2), Map.entry("cabeca_atrofiada", 3),
			Map.entry("mandibula_partida_e", 2), Map.entry("mandibula_partida_d", 2), Map.entry("boca_vertical", 3), Map.entry("broto", 2),
			Map.entry("toco", 2), Map.entry("placa_0", 1), Map.entry("placa_1", 1), Map.entry("placa_2", 1), Map.entry("bota", 3),
			Map.entry("capacete", 3), Map.entry("alca", 3), Map.entry("massa_arrastada", 3), Map.entry("no", 1), Map.entry("espora", 1),
			Map.entry("palma", 2), Map.entry("garra", 1));

	/** O orçamento da criatura (a mesma conta da montagem; o teste a usa). */
	public static Orcamento orcamento(Fenotipo f) {
		int forma = Math.max(0, Math.min(2, f.forma() - 'a'));
		int corpo = CORPO[forma];
		if (!f.ossos().getOrDefault("coxa_e", Fenotipo.Ajuste.NADA).visivel()) {
			corpo -= PERNAS[forma];
		}
		if (!f.ossos().getOrDefault(Ossos.PESCOCO_A, Fenotipo.Ajuste.NADA).visivel()) {
			corpo -= PESCOCO[forma];
		} else if (!f.ossos().getOrDefault(Ossos.MANDIBULA, Fenotipo.Ajuste.NADA).visivel()) {
			corpo -= 1;
		}
		// o obrigatório: os braços do trailer que ficam, os da família (os segmentos, a palma e os dedos) e as partes
		List<Fenotipo.Braco> daFamilia = new ArrayList<>();
		for (Fenotipo.Braco b : f.bracos()) {
			if (b.doTrailer()) {
				corpo += CADEIAS.getOrDefault(b.encaixe(), 10);
			} else if (b.estado() == Fenotipo.Estado.INTEIRO) {
				daFamilia.add(b);
				corpo += b.segmentos().size() + CUBOS.get("palma") + b.mao().dedos();
			}
		}
		int conta = corpo;
		List<Fenotipo.Parte> partes = f.partes();
		for (Fenotipo.Parte p : partes) {
			conta += CUBOS.getOrDefault(p.peca(), 1);
		}
		// os enfeites que a criatura teria sem o teto
		Sorte s = new Sorte(f.semente(), SAL_NOS);
		boolean comNos = s.chance(CHANCE_DE_NOS);
		List<String> nosPossiveis = new ArrayList<>();
		List<String> esporasPossiveis = new ArrayList<>();
		for (Fenotipo.Braco b : daFamilia) {
			Sorte sb = new Sorte(f.semente() ^ Genoma.indiceDoEncaixe(b.encaixe()) * 0x9E3779B97F4A7C15L, SAL_NOS);
			for (int k = 0; k < b.segmentos().size(); k++) {
				String seg = b.segmentos().get(k).nome();
				if (k > 0 && comNos && sb.chance(0.8F)) {
					nosPossiveis.add(seg);
				}
				if (k < b.segmentos().size() - 1 && sb.chance(CHANCE_DE_ESPORA / 2)) {
					esporasPossiveis.add(seg);
				}
			}
		}
		int garrasPossiveis = 0;
		for (Fenotipo.Braco b : daFamilia) {
			garrasPossiveis += b.mao().unhas() ? b.mao().dedos() : 0;
		}
		int inteiro = conta + nosPossiveis.size() + esporasPossiveis.size() + garrasPossiveis;
		// o corte, na ordem, até caber
		java.util.Set<String> fora = new java.util.LinkedHashSet<>();
		Map<String, Integer> dedos = new LinkedHashMap<>();
		if (conta > ORCAMENTO) {
			List<Fenotipo.Parte> ordem = new ArrayList<>();
			List<Fenotipo.Parte> espinhos = new ArrayList<>();
			List<Fenotipo.Parte> placas = new ArrayList<>();
			List<Fenotipo.Parte> tumores = new ArrayList<>();
			List<Fenotipo.Parte> costelas = new ArrayList<>();
			List<Fenotipo.Parte> vertebras = new ArrayList<>();
			for (Fenotipo.Parte p : partes) {
				switch (p.peca()) {
					case "espinho" -> espinhos.add(p);
					case "costela" -> costelas.add(p);
					case "vertebra" -> vertebras.add(p);
					default -> {
						if (p.familia().equals(Fenotipo.CROSTA)) {
							placas.add(p);
						} else if (p.familia().equals(Fenotipo.TUMORES)) {
							tumores.add(p);
						}
					}
				}
			}
			java.util.Collections.reverse(espinhos);
			ordem.addAll(espinhos);
			for (int i = placas.size() - 1; i >= 4; i--) {
				ordem.add(placas.get(i));
			}
			tumores.sort((a, b) -> Float.compare(a.tamanho(), b.tamanho()));
			for (int i = 0; i < tumores.size() - 4; i++) {
				ordem.add(tumores.get(i));
			}
			java.util.Collections.reverse(costelas);
			ordem.addAll(costelas);
			for (int i = 1; i < vertebras.size(); i += 2) {
				ordem.add(vertebras.get(i));
			}
			for (Fenotipo.Parte p : ordem) {
				if (conta <= ORCAMENTO) {
					break;
				}
				fora.add(p.nome());
				conta -= CUBOS.getOrDefault(p.peca(), 1);
			}
			// os dedos: um a menos por mão, em volta, até caber (nunca menos que 2)
			for (int teto = 7; teto >= 2 && conta > ORCAMENTO; teto--) {
				for (Fenotipo.Braco b : daFamilia) {
					int d = dedos.getOrDefault(b.mao().nome(), b.mao().dedos());
					if (d > teto && conta > ORCAMENTO) {
						dedos.put(b.mao().nome(), teto);
						conta -= d - teto;
					}
				}
			}
		}
		// os enfeites que cabem: as garras (mão inteira ou nada), os nós, as esporas
		java.util.Set<String> garras = new java.util.LinkedHashSet<>();
		for (Fenotipo.Braco b : daFamilia) {
			int d = dedos.getOrDefault(b.mao().nome(), b.mao().dedos());
			if (b.mao().unhas() && conta + d <= ORCAMENTO) {
				garras.add(b.mao().nome());
				conta += d;
			}
		}
		java.util.Set<String> nos = new java.util.LinkedHashSet<>();
		for (String seg : nosPossiveis) {
			if (conta + 1 <= ORCAMENTO) {
				nos.add(seg);
				conta++;
			}
		}
		java.util.Set<String> esporas = new java.util.LinkedHashSet<>();
		for (String seg : esporasPossiveis) {
			if (conta + 1 <= ORCAMENTO) {
				esporas.add(seg);
				conta++;
			}
		}
		return new Orcamento(fora, dedos, garras, nos, esporas, conta, inteiro);
	}

	// ================================================================================================ a pose de partida

	/**
	 * Uma parte do corpo POSTO (os números do {@code ModelPart} depois do reinício, da pose da biblioteca e do desconto): o pai, o
	 * PartPose do quadro (px e radianos), a escala, o visível, o "sem cubos" e as caixas (x0, y0, z0, x1, y1, z1, px no espaço da parte).
	 */
	public record No(String pai, float x, float y, float z, float xr, float yr, float zr, float sx, float sy, float sz, boolean visivel,
			boolean semCubos, List<float[]> caixas) {
	}

	/**
	 * O DESCONTO da pose do trailer (o doc 21, 2.7, o passo 4): a pose de rastejar e a de pé trazem a quebra do tronco ({@code tronco_b}) e o
	 * giro da cabeça do trailer, que se SOMARIAM aos do genoma (o fenótipo já os põe no PartPose). Devolve os radianos a SUBTRAIR da rotação
	 * que a pose somou na parte (o tronco_b inteiro; da cabeça, só o giro em z), ou null nas outras partes.
	 */
	public static float[] desconto(String parte, float[] rotacaoDaPose) {
		if (Ossos.TRONCO_B.equals(parte)) {
			return rotacaoDaPose.clone();
		}
		if (Ossos.CABECA.equals(parte)) {
			return new float[] {0, 0, rotacaoDaPose[2]};
		}
		return null;
	}

	/** A variante da peça de uma parte (a semente e o nome da parte): a mesma conta da montagem (o medidor a usa). */
	public static int variante(long semente, Fenotipo.Parte p) {
		Integer n = VARIANTES.get(p.peca());
		if (n == null) {
			return -1;
		}
		Sorte daParte = new Sorte(semente ^ (long) p.nome().hashCode() * 0x9E3779B97F4A7C15L, SAL_VARIANTE);
		boolean repetida = p.familia().equals(Fenotipo.ESPINHA) || p.familia().equals(Fenotipo.CROSTA);
		if (repetida && !daParte.chance(DESVIO_DO_ESTILO)) {
			// a espinha e a crosta têm o ESTILO da criatura (as vértebras de uma são do mesmo jeito), e uma ou outra parte foge dele
			return new Sorte(semente ^ (long) p.peca().hashCode() * 0xD1B54A32D192ED03L, SAL_VARIANTE).ate(n);
		}
		return daParte.ate(n);
	}

	/** O jeito de cada braço na pose de partida (PROPOSTA). */
	public enum Jeito {
		PERNA, ERGUIDO, PARA_FRENTE, CAIDO, ENCOLHIDO, PENDENTE
	}

	/** O jeito do braço: o apoio é PERNA (de pé, PENDENTE); os outros pela semente e pelo encaixe (o quadril nunca vai PARA A FRENTE). */
	public static Jeito jeito(long semente, Fenotipo.Braco b, boolean dePe) {
		if (b.apoio()) {
			return dePe ? Jeito.PENDENTE : Jeito.PERNA;
		}
		Sorte s = new Sorte(semente ^ (Genoma.indiceDoEncaixe(b.encaixe()) + 1L) * 0xD6E8FEB86659FD93L, SAL_POSTURA);
		float u = s.unidade();
		boolean atras = b.encaixe().charAt(0) == 'e';
		if (u < 0.40F) {
			return Jeito.ERGUIDO;
		}
		if (u < 0.65F) {
			return atras ? Jeito.CAIDO : Jeito.PARA_FRENTE;
		}
		if (u < 0.85F) {
			return dePe ? Jeito.PENDENTE : Jeito.CAIDO;
		}
		return Jeito.ENCOLHIDO;
	}

	/**
	 * A POSE DE PARTIDA do fenótipo: o que somar a cada parte (x, y, z em px; xRot, yRot, zRot em radianos) sobre o corpo posto
	 * ({@code corpo}: a pose da biblioteca SEM a quebra e o giro do trailer). A raiz desce ou sobe para o corpo assentar no chão (nada
	 * enterrado; a arrastada e a sem pernas de pé, deitadas); cada braço inteiro do fenótipo vai para o jeito dele ({@link #jeito}), com a PERNA
	 * alcançando o chão pelo FABRIK a partir do joelho erguido.
	 *
	 * @param corpo  as partes pelo nome (o pai antes ou depois: a ordem não importa)
	 * @param genoma o genoma (o plano: o trailer com as pernas, a aranha, a arrastada)
	 * @param f      o fenótipo
	 * @param dePe   a pose de pé (a marca {@code DE_PE})
	 */
	public static Map<String, float[]> postura(Map<String, No> corpo, Genoma genoma, Fenotipo f, boolean dePe) {
		Map<String, float[]> deltas = new LinkedHashMap<>();
		Map<String, double[][]> m = new HashMap<>();
		Map<String, Boolean> vis = new HashMap<>();
		cinematica(corpo, m, vis, 0.0);
		// o corpo (sem os braços) no chão
		double fundo = fundo(corpo, m, vis, false);
		boolean semPernas = genoma.plano() != Genoma.Plano.TRAILER;
		double dy = 0.0;
		if (fundo > CHAO + 0.05) {
			dy = CHAO - fundo;
		} else if (semPernas && (dePe || genoma.plano() == Genoma.Plano.ARRASTADA)) {
			dy = CHAO - fundo;
		}
		// os braços
		Map<String, double[][]> m2 = new HashMap<>();
		cinematica(corpo, m2, vis, dy);
		for (Fenotipo.Braco b : f.bracos()) {
			if (b.estado() != Fenotipo.Estado.INTEIRO) {
				continue;
			}
			List<String> cadeia = new ArrayList<>();
			for (Fenotipo.Segmento seg : b.segmentos()) {
				cadeia.add(seg.nome());
			}
			if (!b.doTrailer() || corpo.containsKey(b.mao().nome())) {
				cadeia.add(b.mao().nome());
			}
			if (!corpo.containsKey(cadeia.get(0)) || !Boolean.TRUE.equals(vis.get(cadeia.get(0)))) {
				continue;
			}
			boolean completa = true;
			for (int k = 0; k < cadeia.size(); k++) {
				No no = corpo.get(cadeia.get(k));
				completa &= no != null && (k == 0 || cadeia.get(k - 1).equals(no.pai())); // a cadeia é esta (a árvore de reserva do trailer não serve)
			}
			if (!completa) {
				continue;
			}
			braco(corpo, m2, cadeia, b, jeito(f.semente(), b, dePe), f.semente(), deltas);
		}
		// o assento final: com os braços postos, o ponto mais baixo no chão (a perna que não alcança baixa o corpo; nada fura o chão)
		if (!deltas.isEmpty()) {
			Map<String, No> posto = aplicar(corpo, deltas);
			Map<String, double[][]> m3 = new HashMap<>();
			Map<String, Boolean> vis3 = new HashMap<>();
			cinematica(posto, m3, vis3, dy);
			double tudo = fundo(posto, m3, vis3, true);
			if (tudo > CHAO + 0.05 || (tudo < CHAO - 0.05 && temPerna(f, dePe))) {
				dy += CHAO - tudo;
			}
		}
		if (Math.abs(dy) > 1e-6) {
			deltas.put(Ossos.RAIZ, new float[] {0, (float) dy, 0, 0, 0, 0});
		}
		return deltas;
	}

	private static boolean temPerna(Fenotipo f, boolean dePe) {
		if (dePe) {
			return false;
		}
		for (Fenotipo.Braco b : f.bracos()) {
			if (b.apoio() && b.estado() == Fenotipo.Estado.INTEIRO) {
				return true;
			}
		}
		return false;
	}

	/** O corpo com os deltas somados (para medir de novo). */
	public static Map<String, No> aplicar(Map<String, No> corpo, Map<String, float[]> deltas) {
		Map<String, No> saida = new HashMap<>(corpo);
		for (Map.Entry<String, float[]> e : deltas.entrySet()) {
			No n = corpo.get(e.getKey());
			if (n == null) {
				continue;
			}
			float[] d = e.getValue();
			saida.put(e.getKey(), new No(n.pai(), n.x() + d[0], n.y() + d[1], n.z() + d[2], n.xr() + d[3], n.yr() + d[4], n.zr() + d[5], n.sx(), n.sy(),
					n.sz(), n.visivel(), n.semCubos(), n.caixas()));
		}
		return saida;
	}

	/** O braço no jeito dele: as juntas no espaço do modelo, e as rotações locais que as põem lá (o delta sobre o quadro). */
	private static void braco(Map<String, No> corpo, Map<String, double[][]> m, List<String> cadeia, Fenotipo.Braco b, Jeito jeito, long semente,
			Map<String, float[]> deltas) {
		Sorte s = new Sorte(semente ^ (Genoma.indiceDoEncaixe(b.encaixe()) + 7L) * 0x94D049BB133111EBL, SAL_POSTURA);
		String pai = corpo.get(cadeia.get(0)).pai();
		double[][] mp = m.get(pai);
		if (mp == null) {
			return;
		}
		int n = cadeia.size() - 1; // os segmentos; o último da cadeia é a mão
		double[][] off = new double[n + 1][];
		double[] len = new double[n];
		for (int k = 0; k < n; k++) {
			No prox = corpo.get(cadeia.get(k + 1));
			off[k] = new double[] {prox.x(), prox.y(), prox.z()};
			len[k] = Math.max(0.05, norma(off[k]));
		}
		double total = 0;
		for (double l : len) {
			total += l;
		}
		No primeiro = corpo.get(cadeia.get(0));
		double[] p0 = ponto(mp, primeiro.x(), primeiro.y(), primeiro.z());
		int lado = Genoma.ladoDoEncaixe(b.encaixe());
		double rumo = Math.toRadians(rumoDoEncaixe(b.encaixe()) + s.entre(-15, 15));
		// a direção no chão: o lado (o +x é a esquerda) girado para a frente (o -z) pelo rumo
		double[] fora = lado != 0 ? new double[] {lado * Math.cos(rumo), 0, -Math.sin(rumo)}
				: new double[] {Math.sin(rumo) * (s.chance(0.5F) ? 1 : -1) * 0.3, 0, -Math.cos(rumo * 0.3)};
		fora = unit(fora);
		double[] cima = {0, -1, 0};
		double[][] juntas = new double[n + 1][];
		juntas[0] = p0;
		switch (jeito) {
			case PERNA, CAIDO -> {
				double h = CHAO - 0.6 - p0[1];
				int estilo = jeito == Jeito.PERNA ? estiloDaPerna(semente, b.encaixe()) : -1;
				double alcance = total * switch (estilo) {
					case 0 -> s.entre(0.75F, 0.85F);
					case 1 -> s.entre(0.92F, 0.98F);
					case 2 -> s.entre(0.45F, 0.6F);
					default -> 0.92F;
				};
				double horiz = Math.sqrt(Math.max(0.09 * total * total, alcance * alcance - h * h));
				double[] dir = jeito == Jeito.CAIDO ? unit(new double[] {fora[0] * 0.5, 0, Math.abs(fora[2]) * 0.3 + 0.85}) : fora;
				double[] alvo = {p0[0] + dir[0] * horiz, CHAO - 0.6, p0[2] + dir[2] * horiz};
				double joelho = Math.toRadians(switch (estilo) {
					case 0 -> s.entre(35, 60);
					case 1 -> s.entre(0, 12);
					case 2 -> s.entre(55, 80);
					default -> s.entre(-5, 10);
				});
				double[] d1 = unit(soma(escala(dir, Math.cos(joelho)), escala(cima, Math.sin(joelho))));
				juntas[1] = soma(p0, escala(d1, len[0]));
				for (int k = 1; k < n; k++) {
					double[] para = unit(sub(alvo, juntas[k]));
					juntas[k + 1] = soma(juntas[k], escala(para, len[k]));
				}
				fabrik(juntas, len, alvo, 24);
				for (double[] j : juntas) {
					j[1] = Math.min(j[1], CHAO - 0.3);
				}
				refazer(juntas, len);
			}
			case ERGUIDO, PARA_FRENTE, ENCOLHIDO, PENDENTE -> {
				double elev;
				double[] dir;
				double dobra;
				switch (jeito) {
					case ERGUIDO -> {
						// erguido e curvado por cima, como uma garra (a curva de uma junta a outra, no máximo 150° no braço inteiro)
						elev = Math.toRadians(s.entre(30, 65));
						dir = fora;
						dobra = -Math.min(s.entre(20, 38), 150.0F / Math.max(1, n - 1));
					}
					case PARA_FRENTE -> {
						elev = Math.toRadians(s.entre(-5, 22));
						dir = unit(new double[] {fora[0] * 0.35, 0, -1});
						dobra = -s.entre(12, 28);
					}
					case ENCOLHIDO -> {
						elev = Math.toRadians(s.entre(8, 28));
						dir = unit(new double[] {fora[0] * 0.6, 0, 1});
						dobra = s.entre(110, 150);
					}
					default -> {
						elev = Math.toRadians(-s.entre(55, 80));
						dir = fora;
						dobra = s.entre(5, 20);
					}
				}
				double[] d = unit(soma(escala(dir, Math.cos(elev)), escala(cima, Math.sin(elev))));
				double sinal = 1;
				for (int k = 0; k < n; k++) {
					juntas[k + 1] = soma(juntas[k], escala(d, len[k]));
					double[] eixo = unit(cruz(d, cima));
					if (norma(cruz(d, cima)) < 1e-6) {
						eixo = new double[] {1, 0, 0};
					}
					double a = Math.toRadians(jeito == Jeito.ENCOLHIDO ? (k == 0 ? dobra : -dobra * 0.6) * sinal : dobra * sinal);
					d = unit(girar(d, eixo, a));
					if (jeito == Jeito.ENCOLHIDO) {
						sinal = -sinal;
					}
				}
				for (double[] j : juntas) {
					j[1] = Math.min(j[1], CHAO - 0.3);
				}
				refazer(juntas, len);
			}
			default -> {
			}
		}
		// as rotações locais: cada segmento aponta o pivô do próximo para a junta seguinte, com o +z dele o mais para cima possível
		double[][] rpai = rotacao(mp);
		for (int k = 0; k < n; k++) {
			double[] alvo = unit(sub(juntas[k + 1], juntas[k]));
			double[] local = mul(transposta(rpai), alvo);
			double[] dica = mul(transposta(rpai), cima);
			double[][] r = alinhar(unit(off[k]), local, dica);
			trocar(corpo.get(cadeia.get(k)), cadeia.get(k), r, deltas);
			rpai = vezes(rpai, r);
		}
		// a mão: a PERNA a deita no chão, para fora; as outras seguem o último segmento, dobradas
		double[] dn = unit(sub(juntas[n], juntas[n - 1]));
		double[] dm = switch (jeito) {
			case PERNA -> unit(new double[] {dn[0], 0.35, dn[2]});
			default -> unit(girar(dn, unit(norma(cruz(dn, cima)) < 1e-6 ? new double[] {1, 0, 0} : cruz(dn, cima)), Math.toRadians(s.entre(-35, 35))));
		};
		double[] localMao = mul(transposta(rpai), dm);
		double[][] rm = alinhar(new double[] {0, 1, 0}, localMao, mul(transposta(rpai), jeito == Jeito.PERNA ? new double[] {0, -1, 0} : cima));
		trocar(corpo.get(cadeia.get(n)), cadeia.get(n), rm, deltas);
	}

	/** Os ESTILOS DA PERNA de uma criatura (PROPOSTA; a forma que lê no escuro): a ALTA (a aranha: o joelho de 35 a 60°), a BAIXA (o rastejo: o
	 * braço quase reto, esparramado), a DOBRADA (agachada: o joelho de 55 a 80° e as pernas recolhidas) e a TORTA (cada perna de um jeito). */
	public static final String[] ESTILOS_DA_PERNA = {"alta", "baixa", "dobrada", "torta"};

	/** O estilo da criatura (0 a 3: alta 35%, baixa 30%, dobrada 20%, torta 15%). */
	public static int estiloDaCriatura(long semente) {
		float u = new Sorte(semente ^ 0x5DEECE66DL, SAL_POSTURA).unidade();
		return u < 0.35F ? 0 : u < 0.65F ? 1 : u < 0.85F ? 2 : 3;
	}

	/** O estilo de uma perna (0 a 2): o da criatura, ou, na torta, um por perna. */
	public static int estiloDaPerna(long semente, String encaixe) {
		int e = estiloDaCriatura(semente);
		return e < 3 ? e : new Sorte(semente ^ (Genoma.indiceDoEncaixe(encaixe) + 31L) * 0x9E3779B97F4A7C15L, SAL_POSTURA).ate(3);
	}

	/** O rumo de cada encaixe no chão (graus: 0 é para o lado, 90 para a frente, -90 para trás): os ombros à frente, o quadril atrás. */
	static float rumoDoEncaixe(String e) {
		return switch (e.charAt(0)) {
			case 'a' -> 40.0F;
			case 'b' -> 15.0F;
			case 'c' -> 0.0F;
			case 'd' -> -10.0F;
			case 'e' -> -40.0F;
			case 'f' -> 60.0F;
			default -> 90.0F;
		};
	}

	/** O delta que leva a rotação do quadro da parte à rotação r (a ordem Z, Y, X do {@code ModelPart}). */
	private static void trocar(No n, String nome, double[][] r, Map<String, float[]> deltas) {
		float[] zyx = euler(r);
		deltas.put(nome, new float[] {0, 0, 0, zyx[0] - n.xr(), zyx[1] - n.yr(), zyx[2] - n.zr()});
	}

	// ------------------------------------------------------------------------------------------------ a cinemática (o ModelPart em px)

	/** As matrizes (3 x 4: a rotação com a escala e a translação, px) de cada parte no espaço do modelo e o visível herdado. */
	static void cinematica(Map<String, No> corpo, Map<String, double[][]> m, Map<String, Boolean> vis, double dyRaiz) {
		for (String nome : corpo.keySet()) {
			matriz(nome, corpo, m, vis, dyRaiz);
		}
	}

	private static double[][] matriz(String nome, Map<String, No> corpo, Map<String, double[][]> m, Map<String, Boolean> vis, double dyRaiz) {
		double[][] ja = m.get(nome);
		if (ja != null) {
			return ja;
		}
		No n = corpo.get(nome);
		double[][] pai;
		boolean visPai;
		if (n.pai() == null || !corpo.containsKey(n.pai())) {
			pai = identidade();
			visPai = true;
		} else {
			pai = matriz(n.pai(), corpo, m, vis, dyRaiz);
			visPai = vis.get(n.pai());
		}
		double y = n.y() + (Ossos.RAIZ.equals(nome) ? dyRaiz : 0.0);
		double[][] r = rotZYX(n.xr(), n.yr(), n.zr());
		double[][] l = new double[3][4];
		double[] t = ponto(pai, n.x(), y, n.z());
		double[] esc = {n.sx(), n.sy(), n.sz()};
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				double v = 0;
				for (int k = 0; k < 3; k++) {
					v += pai[i][k] * r[k][j];
				}
				l[i][j] = v * esc[j];
			}
			l[i][3] = t[i];
		}
		m.put(nome, l);
		vis.put(nome, visPai && n.visivel());
		return l;
	}

	/** O y mais baixo (o maior: o y do modelo é para baixo) das caixas visíveis; {@code comBracos} falso pula as cadeias dos braços. */
	static double fundo(Map<String, No> corpo, Map<String, double[][]> m, Map<String, Boolean> vis, boolean comBracos) {
		double fundo = -Double.MAX_VALUE;
		for (Map.Entry<String, No> e : corpo.entrySet()) {
			No n = e.getValue();
			if (!Boolean.TRUE.equals(vis.get(e.getKey())) || n.semCubos() || n.caixas().isEmpty()) {
				continue;
			}
			if (!comBracos && doBraco(e.getKey(), corpo)) {
				continue;
			}
			double[][] l = m.get(e.getKey());
			for (float[] c : n.caixas()) {
				for (int i = 0; i < 8; i++) {
					double[] p = ponto(l, (i & 1) == 0 ? c[0] : c[3], (i & 2) == 0 ? c[1] : c[4], (i & 4) == 0 ? c[2] : c[5]);
					fundo = Math.max(fundo, p[1]);
				}
			}
		}
		return fundo == -Double.MAX_VALUE ? CHAO : fundo;
	}

	/** A parte pende de um braço (o nome ou um ancestral começa com {@code braco_} ou {@code mao_})? */
	static boolean doBraco(String nome, Map<String, No> corpo) {
		String n = nome;
		int guarda = 0;
		while (n != null && guarda++ < 64) {
			if (n.startsWith("braco_") || n.startsWith("mao_")) {
				return true;
			}
			No no = corpo.get(n);
			n = no == null ? null : no.pai();
		}
		return false;
	}

	// ------------------------------------------------------------------------------------------------ o FABRIK e a geometria

	/** O FABRIK (a base fixa, a ponta no alvo; as juntas seguem o palpite de partida, o joelho erguido). */
	static void fabrik(double[][] p, double[] len, double[] alvo, int voltas) {
		int n = len.length;
		double total = 0;
		for (double l : len) {
			total += l;
		}
		double[] base = p[0].clone();
		if (norma(sub(alvo, base)) >= total) {
			double[] d = unit(sub(alvo, base));
			for (int k = 0; k < n; k++) {
				p[k + 1] = soma(p[k], escala(d, len[k]));
			}
			return;
		}
		for (int v = 0; v < voltas; v++) {
			p[n] = alvo.clone();
			for (int i = n - 1; i >= 0; i--) {
				double r = Math.max(1e-9, norma(sub(p[i + 1], p[i])));
				double lam = len[i] / r;
				p[i] = soma(escala(p[i + 1], 1 - lam), escala(p[i], lam));
			}
			p[0] = base.clone();
			for (int i = 0; i < n; i++) {
				double r = Math.max(1e-9, norma(sub(p[i + 1], p[i])));
				double lam = len[i] / r;
				p[i + 1] = soma(escala(p[i], 1 - lam), escala(p[i + 1], lam));
			}
			if (norma(sub(p[n], alvo)) < 0.05) {
				break;
			}
		}
	}

	/** Refaz os comprimentos a partir da base (depois de empurrar uma junta para fora do chão). */
	static void refazer(double[][] p, double[] len) {
		for (int i = 0; i < len.length; i++) {
			double[] d = sub(p[i + 1], p[i]);
			double r = norma(d);
			p[i + 1] = r < 1e-9 ? soma(p[i], new double[] {0, len[i], 0}) : soma(p[i], escala(d, len[i] / r));
		}
	}

	/** A rotação que leva o vetor {@code de} (unitário) a {@code para} (unitário), com o +z da parte o mais perto possível de {@code dica}. */
	static double[][] alinhar(double[] de, double[] para, double[] dica) {
		// a base da parte: o eixo e (o "de") e o +z dela tirado do "de"
		double[] zl = unit(ortogonal(new double[] {0, 0, 1}, de));
		double[] xl = cruz(de, zl);
		// a base de destino: o "para" e o z mais perto da dica
		double[] z2 = ortogonal(dica, para);
		if (norma(z2) < 1e-6) {
			z2 = ortogonal(new double[] {0, 0, 1}, para);
			if (norma(z2) < 1e-6) {
				z2 = ortogonal(new double[] {1, 0, 0}, para);
			}
		}
		z2 = unit(z2);
		double[] x2 = cruz(para, z2);
		// R = [x2 para z2] · [xl de zl]^T
		double[][] a = {{x2[0], para[0], z2[0]}, {x2[1], para[1], z2[1]}, {x2[2], para[2], z2[2]}};
		double[][] b = {{xl[0], xl[1], xl[2]}, {de[0], de[1], de[2]}, {zl[0], zl[1], zl[2]}};
		return vezes(a, b);
	}

	private static double[] ortogonal(double[] v, double[] eixo) {
		double d = v[0] * eixo[0] + v[1] * eixo[1] + v[2] * eixo[2];
		double[] o = {v[0] - d * eixo[0], v[1] - d * eixo[1], v[2] - d * eixo[2]};
		if (norma(o) < 1e-6 && Math.abs(eixo[2]) > 0.99) {
			return ortogonal(new double[] {0, 1, 0}, eixo);
		}
		return o;
	}

	/** Os ângulos (x, y, z do {@code ModelPart}, radianos) de R = Rz·Ry·Rx. */
	static float[] euler(double[][] r) {
		double b = Math.asin(Math.max(-1.0, Math.min(1.0, -r[2][0])));
		double a;
		double c;
		if (Math.abs(Math.cos(b)) > 1e-6) {
			a = Math.atan2(r[2][1], r[2][2]);
			c = Math.atan2(r[1][0], r[0][0]);
		} else {
			a = Math.atan2(-r[1][2], r[1][1]);
			c = 0.0;
		}
		return new float[] {(float) a, (float) b, (float) c};
	}

	static double[][] rotZYX(double x, double y, double z) {
		double cx = Math.cos(x);
		double sx = Math.sin(x);
		double cy = Math.cos(y);
		double sy = Math.sin(y);
		double cz = Math.cos(z);
		double sz = Math.sin(z);
		double[][] rx = {{1, 0, 0}, {0, cx, -sx}, {0, sx, cx}};
		double[][] ry = {{cy, 0, sy}, {0, 1, 0}, {-sy, 0, cy}};
		double[][] rz = {{cz, -sz, 0}, {sz, cz, 0}, {0, 0, 1}};
		return vezes(rz, vezes(ry, rx));
	}

	/** A rotação pura de uma matriz 3 x 4 (as colunas normalizadas: tira a escala). */
	static double[][] rotacao(double[][] l) {
		double[][] r = new double[3][3];
		for (int j = 0; j < 3; j++) {
			double s = Math.sqrt(l[0][j] * l[0][j] + l[1][j] * l[1][j] + l[2][j] * l[2][j]);
			for (int i = 0; i < 3; i++) {
				r[i][j] = s < 1e-12 ? (i == j ? 1 : 0) : l[i][j] / s;
			}
		}
		return r;
	}

	static double[] ponto(double[][] l, double x, double y, double z) {
		return new double[] {l[0][0] * x + l[0][1] * y + l[0][2] * z + l[0][3], l[1][0] * x + l[1][1] * y + l[1][2] * z + l[1][3],
				l[2][0] * x + l[2][1] * y + l[2][2] * z + l[2][3]};
	}

	private static double[][] identidade() {
		return new double[][] {{1, 0, 0, 0}, {0, 1, 0, 0}, {0, 0, 1, 0}};
	}

	static double[][] vezes(double[][] a, double[][] b) {
		double[][] c = new double[3][3];
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				c[i][j] = a[i][0] * b[0][j] + a[i][1] * b[1][j] + a[i][2] * b[2][j];
			}
		}
		return c;
	}

	static double[][] transposta(double[][] a) {
		return new double[][] {{a[0][0], a[1][0], a[2][0]}, {a[0][1], a[1][1], a[2][1]}, {a[0][2], a[1][2], a[2][2]}};
	}

	static double[] mul(double[][] a, double[] v) {
		return new double[] {a[0][0] * v[0] + a[0][1] * v[1] + a[0][2] * v[2], a[1][0] * v[0] + a[1][1] * v[1] + a[1][2] * v[2],
				a[2][0] * v[0] + a[2][1] * v[1] + a[2][2] * v[2]};
	}

	static double[] girar(double[] v, double[] k, double a) {
		double c = Math.cos(a);
		double s = Math.sin(a);
		double[] kv = cruz(k, v);
		double d = k[0] * v[0] + k[1] * v[1] + k[2] * v[2];
		return new double[] {v[0] * c + kv[0] * s + k[0] * d * (1 - c), v[1] * c + kv[1] * s + k[1] * d * (1 - c), v[2] * c + kv[2] * s + k[2] * d * (1 - c)};
	}

	static double[] cruz(double[] a, double[] b) {
		return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
	}

	static double[] soma(double[] a, double[] b) {
		return new double[] {a[0] + b[0], a[1] + b[1], a[2] + b[2]};
	}

	static double[] sub(double[] a, double[] b) {
		return new double[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
	}

	static double[] escala(double[] a, double k) {
		return new double[] {a[0] * k, a[1] * k, a[2] * k};
	}

	static double norma(double[] a) {
		return Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]);
	}

	static double[] unit(double[] a) {
		double n = norma(a);
		return n < 1e-12 ? new double[] {0, 1, 0} : escala(a, 1.0 / n);
	}

	// ------------------------------------------------------------------------------------------------ a sorte (SplitMix64 pela semente)

	/** O fluxo da sorte da montagem (o SplitMix64 do {@code Genomas.mistura}), a mesma em qualquer máquina: nada do {@code RandomSource}. */
	static final class Sorte {
		private long estado;

		Sorte(long semente, long sal) {
			this.estado = Genomas.mistura(semente ^ sal);
		}

		long proximo() {
			this.estado += 0x9E3779B97F4A7C15L;
			return Genomas.mistura(this.estado);
		}

		float unidade() {
			return (this.proximo() >>> 40) / (float) (1L << 24);
		}

		float entre(float a, float b) {
			return a + (b - a) * this.unidade();
		}

		boolean chance(float p) {
			return this.unidade() < p;
		}

		int ate(int n) {
			return (int) Math.min(n - 1, (long) (this.unidade() * n));
		}
	}
}
