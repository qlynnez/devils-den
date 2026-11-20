package com.devilsden.criaturas;

import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

import com.devilsden.criaturas.acoes.Acao;
import com.devilsden.criaturas.acoes.Esqueleto;
import com.devilsden.criaturas.acoes.LeitorDeAcoes;
import com.devilsden.criaturas.corpo.Montagem;
import com.devilsden.criaturas.corpo.Montagem.ParteDoPlano;
import com.devilsden.criaturas.corpo.Ossos;
import com.google.gson.JsonParser;

/**
 * O esqueleto puro da árvore do jogo montada do plano da {@code Montagem} (o corpo do trailer numa forma), com as ações somadas como o
 * {@code KeyframeAnimations} soma (a rotação em graus vira radianos e soma; a posição pelo {@code posVec}: o Y troca de sinal): o que os
 * testes da V3 medem é o que o jogo desenha. As subpartes do nível de detalhe ({@code __}) ficam de fora (só têm cubos).
 */
final class EsqueletoDoPlano {
	static final String PASTA = "/assets/devilsden_criaturas/acoes/";
	/** O px do modelo em cm na escala 1 (o 0,9375/16 m do desenhista). */
	static final double CM = 0.9375 / 16.0 * 100.0;

	final Esqueleto esq;
	final double[][] repouso;

	EsqueletoDoPlano(Montagem.Plano plano) {
		List<String> nomes = new ArrayList<>();
		List<String> pais = new ArrayList<>();
		for (ParteDoPlano p : plano.partes()) {
			if (p.nome().contains("__")) {
				continue;
			}
			nomes.add(p.nome());
			pais.add(p.pai());
		}
		this.esq = Esqueleto.de(nomes, pais);
		this.repouso = new double[this.esq.tamanho()][];
		for (ParteDoPlano p : plano.partes()) {
			int i = this.esq.indice(p.nome());
			if (i < 0) {
				continue;
			}
			float[] e = p.escala();
			this.repouso[i] = new double[] {p.x(), p.y(), p.z(), p.xRot(), p.yRot(), p.zRot(), e == null ? 1 : e[0], e == null ? 1 : e[1],
					e == null ? 1 : e[2], p.visivel() ? 1 : 0};
		}
	}

	/** O reinício (o resetPose): o PartPose de cada parte. */
	void reiniciar() {
		for (int i = 0; i < this.repouso.length; i++) {
			double[] r = this.repouso[i];
			this.esq.local(i, r[0], r[1], r[2], r[3], r[4], r[5], r[6], r[7], r[8]);
		}
	}

	boolean visivel(String nome) {
		int i = this.esq.indice(nome);
		return i >= 0 && this.repouso[i][9] > 0;
	}

	/** Soma a ação no tempo t (s) com o peso, como o {@code KeyframeAnimations.animate}. */
	void somar(Acao a, float t, double peso) {
		float[] v = new float[3];
		for (Map.Entry<String, Acao.Canais> e : a.ossos().entrySet()) {
			int i = this.esq.indice(e.getKey());
			if (i < 0) {
				continue;
			}
			Acao.Canais c = e.getValue();
			if (c.rotacao() != null) {
				LeitorDeAcoes.avaliar(c.rotacao(), t, v);
				this.esq.rx[i] += Math.toRadians(v[0]) * peso;
				this.esq.ry[i] += Math.toRadians(v[1]) * peso;
				this.esq.rz[i] += Math.toRadians(v[2]) * peso;
			}
			if (c.posicao() != null) {
				LeitorDeAcoes.avaliar(c.posicao(), t, v);
				this.esq.x[i] += v[0] * peso;
				this.esq.y[i] -= v[1] * peso;
				this.esq.z[i] += v[2] * peso;
			}
		}
	}

	/** A cadeia de um encaixe ({@code a_e}; a perna {@code pe_e}): os segmentos, ou null. */
	int[] cadeia(String enc) {
		if (enc.startsWith("pe_")) {
			String l = enc.substring(3);
			int a = this.esq.indice("coxa_" + l);
			int b = this.esq.indice("canela_" + l);
			return a < 0 || b < 0 ? null : new int[] {a, b};
		}
		List<Integer> s = new ArrayList<>();
		for (int n = 1; this.esq.indice(Ossos.braco(enc, n)) >= 0; n++) {
			s.add(this.esq.indice(Ossos.braco(enc, n)));
		}
		return s.isEmpty() ? null : s.stream().mapToInt(Integer::intValue).toArray();
	}

	int punho(String enc) {
		return enc.startsWith("pe_") ? this.esq.indice("pe_" + enc.substring(3)) : this.esq.indice(Ossos.mao(enc));
	}

	/** As ações dos recursos (a pasta {@code acoes}), pelo nome; e o tamanho de cada arquivo (bytes). */
	static Map<String, Acao> acoes(Map<String, Long> tamanhos) throws Exception {
		URL u = EsqueletoDoPlano.class.getResource(PASTA);
		if (u == null) {
			throw new IllegalStateException("não achei " + PASTA);
		}
		Map<String, Acao> s = new TreeMap<>();
		try (Stream<Path> l = Files.list(Path.of(u.toURI()))) {
			for (Path p : l.filter(x -> x.toString().endsWith(".json")).toList()) {
				String arq = p.getFileName().toString().replace(".json", "");
				try (InputStreamReader r = new InputStreamReader(Files.newInputStream(p), StandardCharsets.UTF_8)) {
					s.put(arq, LeitorDeAcoes.ler(JsonParser.parseReader(r).getAsJsonObject(), arq));
				}
				if (tamanhos != null) {
					tamanhos.put(arq, Files.size(p));
				}
			}
		}
		return s;
	}
}
