package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.devilsden.criaturas.corpo.Montagem;
import com.devilsden.criaturas.corpo.Montagem.Nivel;
import com.devilsden.criaturas.corpo.Montagem.ParteDoPlano;
import com.devilsden.criaturas.corpo.Montagem.Plano;
import com.devilsden.criaturas.corpo.Ossos;
import com.devilsden.criaturas.corpo.Peca;
import com.devilsden.criaturas.corpo.Receitas;
import com.devilsden.criaturas.genoma.Fenotipo;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.genoma.Marcas;

import net.minecraft.nbt.CompoundTag;

import org.junit.jupiter.api.Test;

/**
 * A árvore por indivíduo pronta para o fenótipo da V2 (a nota do integrador de 20/11/2026; a lista da V1, V1.31): 2.000 fenótipos DE VERDADE
 * ({@code Fenotipo.de(genoma, volta)}, o pacote 1 da V2, com a volta mudada em 1 de cada 4) montados pelas chamadas do
 * {@link Montagem.Rascunho}, com CAIXAS no lugar das peças das famílias (que o pacote 2 da V2 ainda vai escrever no lab). É o EXEMPLO para a
 * {@code MontagemDoFenotipo} da V2 (o {@link #editar}) e a medida do tamanho das árvores com o genoma da Alpha (o orçamento de caixas e a
 * memória): nenhuma recusa, nenhum nome repetido, toda parte e todo segmento do fenótipo na árvore.
 */
class MontagemDoFenotipoTest {
	/**
	 * O fenótipo nas chamadas do rascunho (o exemplo): os ajustes dos ossos do trailer; os encaixes do trailer sem braço saem; o braço que a
	 * cadeia do trailer não serve sai e entra outro com os MESMOS nomes (os segmentos em caixa, a palma e os dedos FINO), no lugar do encaixe
	 * ({@code superficie}); o toco e o broto são partes; as partes das famílias, uma caixa do tamanho delas de pé na normal, com o giro.
	 */
	static void editar(Montagem.Rascunho r, Fenotipo f) {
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
		for (Fenotipo.Braco b : f.bracos()) {
			String raiz = Ossos.braco(b.encaixe(), 1);
			boolean doTrailer = b.doTrailer() && r.tem(raiz);
			if (doTrailer) {
				r.mostrar(raiz, true); // o c_e que a forma A escondeu: o fenótipo manda
				continue;
			}
			if (r.tem(raiz)) {
				r.tirar(raiz);
			}
			if (b.estado() != Fenotipo.Estado.INTEIRO || !r.tem(b.ancora())) {
				continue;
			}
			Montagem.Lugar l = r.superficie(b.ancora(), b.aoLongo(), b.emVolta());
			String pai = b.ancora();
			float[] pivo = {l.x(), l.y(), l.z()};
			for (Fenotipo.Segmento s : b.segmentos()) {
				float g = s.grossura();
				r.porCaixa(s.nome(), pai, pivo, new float[] {s.rx(), s.ry(), s.rz()}, new float[] {-g / 2, 0, -g / 2, g, s.comprimento(), g}, null);
				pai = s.nome();
				pivo = new float[] {0, s.comprimento(), 0};
			}
			Fenotipo.Mao m = b.mao();
			float pg = Math.max(0.6F, m.grossura());
			r.porCaixa(m.nome(), pai, pivo, new float[3], new float[] {-pg, 0, -pg / 2, 2 * pg, 2.4F, pg}, null);
			for (int k = 0; k < m.dedos(); k++) {
				float x = -pg + (k + 0.5F) * (2 * pg / m.dedos());
				float leque = m.leque() ? (k - (m.dedos() - 1) / 2.0F) * 8.0F : 0.0F;
				r.porCaixa(m.nome() + "_dedo_" + (k + 1), m.nome(), new float[] {x, 2.4F, 0}, new float[] {0, 0, leque},
						new float[] {-0.32F, 0, -0.32F, 0.64F, m.comprimentoDosDedos(), 0.64F}, Nivel.FINO);
			}
		}
		for (Fenotipo.Parte p : f.partes()) {
			if (!r.tem(p.ancora())) {
				continue;
			}
			Montagem.Lugar l = r.superficie(p.ancora(), p.aoLongo(), p.emVolta());
			float[] graus = Montagem.grausParaNormal(l.nx(), l.ny(), l.nz(), p.giro());
			float t = Math.max(0.3F, p.tamanho());
			Nivel nivel = t < Montagem.FINO_PX ? Nivel.FINO : t < Montagem.SILHUETA_PX ? Nivel.DETALHE : Nivel.SEMPRE;
			r.porCaixa(p.nome(), p.ancora(), new float[] {l.x(), l.y(), l.z()}, graus, new float[] {-t / 2, -t, -t / 2, t, t, t}, nivel);
		}
	}

	@Test
	void doisMilFenotiposMontam() throws Exception {
		Map<String, Peca> bib = MontagemTest.biblioteca();
		int n = 2000;
		int[] cubos = new int[n];
		int[][] caixas = new int[3][n];
		int[] vertices = new int[n];
		long[] memoria = new long[n];
		int bracosNovos = 0;
		int bracosDoTrailer = 0;
		int partes = 0;
		for (int i = 0; i < n; i++) {
			long semente = i * 0x9E37_79B9_7F4A_7C15L + 20261120L;
			Genoma g = Genomas.sortear(semente);
			CompoundTag volta = Marcas.voltaVazia();
			if (i % 4 == 3) {
				for (int k = 0; k < 3; k++) {
					volta = Marcas.aoAtordoar(volta, g, k % 2 == 0 ? Marcas.Causa.GRANDE : Marcas.Causa.FOGO);
					volta = Marcas.aoLevantar(volta, g);
				}
			}
			Fenotipo f = Fenotipo.de(g, volta);
			Plano p = Montagem.montar(bib, Receitas.de(g, volta), r -> editar(r, f));
			Set<String> nomes = new HashSet<>();
			for (ParteDoPlano parte : p.partes()) {
				assertTrue(nomes.add(parte.nome()), "o nome repetido " + parte.nome());
			}
			for (Fenotipo.Braco b : f.bracos()) {
				if (b.estado() == Fenotipo.Estado.INTEIRO) {
					for (Fenotipo.Segmento s : b.segmentos()) {
						assertTrue(nomes.contains(s.nome()), "o segmento " + s.nome() + " da semente " + semente);
					}
					assertTrue(nomes.contains(b.mao().nome()), "a mão " + b.mao().nome());
					if (b.doTrailer()) {
						bracosDoTrailer++;
					} else {
						bracosNovos++;
					}
				}
			}
			for (Fenotipo.Parte parte : f.partes()) {
				assertTrue(nomes.contains(parte.nome()), "a parte " + parte.nome() + " (" + parte.familia() + ") da semente " + semente);
				partes++;
			}
			cubos[i] = p.cubos();
			for (int nivel = 0; nivel < 3; nivel++) {
				caixas[nivel][i] = p.caixas(nivel);
			}
			vertices[i] = 4 * p.faces(0);
			memoria[i] = p.memoriaEstimada();
		}
		System.out.printf("[V1-p2] %d fenótipos da V2 montados: %d braços novos e %d do trailer (inteiros), %.1f partes por criatura%n", n,
				bracosNovos, bracosDoTrailer, partes / (double) n);
		System.out.printf("[V1-p2] os cubos: %s; as caixas no nível 0: %s, 1: %s, 2: %s; os vértices de uma passada no nível 0: %s; a memória "
				+ "(KB): %s%n", faixa(cubos), faixa(caixas[0]), faixa(caixas[1]), faixa(caixas[2]), faixa(vertices), faixaKb(memoria));
		assertTrue(bracosNovos > bracosDoTrailer, "a maioria dos braços não é a cadeia do trailer (a V2: 99,4% têm ao menos um)");
	}

	/** A mediana, o p95 e o máximo. */
	static String faixa(int[] v) {
		int[] o = v.clone();
		Arrays.sort(o);
		return "a mediana " + o[o.length / 2] + ", o p95 " + o[(int) (o.length * 0.95)] + ", o máximo " + o[o.length - 1];
	}

	static String faixaKb(long[] v) {
		long[] o = v.clone();
		Arrays.sort(o);
		return "a mediana " + o[o.length / 2] / 1024 + ", o p95 " + o[(int) (o.length * 0.95)] / 1024 + ", o máximo " + o[o.length - 1] / 1024;
	}
}
