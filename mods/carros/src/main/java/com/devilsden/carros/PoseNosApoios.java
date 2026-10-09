package com.devilsden.carros;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * A POSE PELOS 3 APOIOS (M4A2a, 08/10/2026; o plano do M4A2, 4.3; o estudo da destruição, 2.5): o avião (ou um grupo rígido dele) em
 * cima do chão, apoiado em 3 dos pontos que a família lista (FamiliaDeAviao.apoios: as rodas, o radome, a barriga, o fundo das
 * naceles, as pontas das asas, o cone de cauda). A conta acha a inclinação e a rolagem que deixam o triângulo dos 3 apoios paralelo
 * ao chão debaixo deles e a altura que encosta os três (a posição de cada apoio muda com o giro: umas voltas até parar). Se outro ponto
 * fica abaixo do chão, o mais fundo entra no lugar de um dos três (a troca cujo triângulo segura o CENTRO DE MASSA, centroDeMassa:
 * o meio das seções pesado pela massa da ficha), e de novo, até nenhum entrar; se nada entra mas o centro de massa fica fora do
 * triângulo, o grupo TOMBA sobre a aresta do lado dele até o próximo ponto encostar (até TROCAS vezes, as duas coisas). O pneu murcho
 * sobe o apoio da roda no avião (o avião desce). Conta pura; o chão é uma função (no aeroporto, a da planta: a parte e2).
 * <p>
 * AS GUARDAS (⛑ 08/10/2026, a revisão do M4A2a): os pontos da família são poucos (a nacele entra como um ponto só, o fundo do meio
 * dela), e o resto do desenho entrava no chão: no de nariz no chão, a boca das naceles 0,31 m, as rodas do trem do nariz quebrado
 * 0,42 m. Agora a conta confere também os cantos das CAIXAS DA COLISÃO de todas as seções do grupo, com os acessórios que o
 * acabamento liga (guardas: o trem quebrado tem caixa), e troca o apoio por eles do mesmo jeito: as caixas seguem o desenho a menos
 * de ~0,5 px (as das peças planas são mais grossas: o avião fica até 1,5 px acima). O AvioesBaseTest e o VitrineDosAvioesTest
 * conferem os cantos dos cubos do desenho (os .bbmodel) contra o chão.
 * <p>
 * As FAIXAS de ângulo: PARADO (o inteiro e o avariado: a inclinação de -8 a +15 graus, a rolagem de ±12), CAPOTADO (de rodas para
 * cima: a rolagem em volta de 180) e PILONADO (de nariz no chão e a cauda para o alto: a inclinação de -90 a -40). As duas últimas
 * servem às famílias pequenas (o teco-teco virado pelo vento, o capotado de nariz: a crítica, 10); a pose não decompõe ângulo, então
 * qualquer faixa serve; a faixa só escolhe entre duas trocas (a que fica nela ganha).
 */
public final class PoseNosApoios {
	/** O quanto um ponto pode entrar no chão sem trocar de apoio (blocos: 1/3 de px). */
	public static final double FOLGA = 0.02;
	/** As trocas de apoio, no máximo. */
	static final int TROCAS = 12;

	/** O chão (a altura do topo, em blocos, na coluna do ponto). */
	public interface Chao {
		double altura(double x, double z);
	}

	/** Os limites dos ângulos (graus) de uma pose. */
	public record Faixa(float inclinacaoMin, float inclinacaoMax, float rolagemMin, float rolagemMax) {
		public static final Faixa PARADO = new Faixa(-8, 15, -12, 12);
		public static final Faixa CAPOTADO = new Faixa(-15, 15, 160, 200);
		public static final Faixa PILONADO = new Faixa(-90, -40, -25, 25);

		boolean aceita(float incl, float rol) {
			float r = rol;
			while (r < this.rolagemMin - 180) {
				r += 360;
			}
			while (r > this.rolagemMax + 180) {
				r -= 360;
			}
			return incl >= this.inclinacaoMin - 1e-3 && incl <= this.inclinacaoMax + 1e-3 && r >= this.rolagemMin - 1e-3 && r <= this.rolagemMax + 1e-3;
		}

		float rolagemDoMeio() {
			return (this.rolagemMin + this.rolagemMax) / 2;
		}
	}

	/**
	 * O resultado: a pose do grupo, os 3 apoios que ficaram (os nomes da família, ou "caixa N" de uma guarda), o maior vão entre um
	 * deles e o chão (blocos), o ponto mais baixo dos outros pontos em relação ao chão (negativo: entra no chão) e se ficou dentro
	 * da faixa.
	 */
	public record Resultado(Montagem.Pose pose, List<String> apoios, double vao, double folgaDosOutros, boolean naFaixa) {
	}

	private PoseNosApoios() {
	}

	/**
	 * A pose do avião de 'toneis' tonéis no ponto (x, z), no rumo dado, apoiado nos 3 'apoios' (os nomes da família). 'baixar': o
	 * quanto cada apoio sobe no avião (px: o pneu murcho), ou null.
	 */
	public static Resultado resolver(FamiliaDeAviao f, int toneis, List<String> apoios, double[] baixar, Chao chao, double x, double z, float rumo,
			Faixa faixa) {
		return resolver(f, toneis, apoios, List.of(), baixar, List.of(), chao, x, z, rumo, faixa);
	}

	/**
	 * O mesmo, sem os apoios 'ausentes' (os que o avião não tem: a perna do trem quebrada, a ponta da asa arrancada, a metade de trás
	 * do avião partido): eles não entram no chão e nem na troca. ⛑ 08/10/2026 (o AvioesBaseTest): sem eles, o de nariz no chão
	 * achava a roda do nariz (que não está mais lá) dentro do chão e voltava para a pose de rodas.
	 */
	public static Resultado resolver(FamiliaDeAviao f, int toneis, List<String> apoios, Collection<String> ausentes, double[] baixar, Chao chao,
			double x, double z, float rumo, Faixa faixa) {
		return resolver(f, toneis, apoios, ausentes, baixar, List.of(), chao, x, z, rumo, faixa);
	}

	/**
	 * O mesmo, com as GUARDAS: os pontos (px, no espaço do avião) que também não podem entrar no chão e que entram na troca (os
	 * cantos das caixas das seções: guardas). É a pose de quem põe o avião no mundo (a vitrine, a parte e2).
	 * <p>
	 * O CONTRATO (⛑ 08/10/2026, a integração do M4A2): 'apoios' são TRÊS nomes diferentes, todos da família nesse comprimento e nenhum
	 * entre os 'ausentes'; o avião de rodas pede os da família (FamiliaDeAviao.apoiosDeRodas). Fora disso, o erro diz o que veio (antes,
	 * a lista de 2 apoios da bequilha saía como um índice fora da lista no meio da conta).
	 */
	public static Resultado resolver(FamiliaDeAviao f, int toneis, List<String> apoios, Collection<String> ausentes, double[] baixar,
			List<double[]> guardas, Chao chao, double x, double z, float rumo, Faixa faixa) {
		conferir(f.id() + " de " + toneis + " tonéis", apoios);
		for (String n : apoios) {
			if (ausentes != null && ausentes.contains(n)) {
				throw new IllegalArgumentException(f.id() + " de " + toneis + " tonéis: o apoio " + n + " está entre os ausentes " + ausentes);
			}
		}
		Map<String, double[]> pontos = new LinkedHashMap<>();
		for (FamiliaDeAviao.Apoio a : f.apoios(toneis)) {
			int i = apoios.indexOf(a.nome());
			if (i < 0 && ausentes.contains(a.nome())) {
				continue;
			}
			double sobe = baixar != null && i >= 0 && i < baixar.length ? baixar[i] : 0;
			pontos.put(a.nome(), new double[] {a.x(), a.y() + sobe, a.z()});
		}
		for (String n : apoios) {
			if (!pontos.containsKey(n)) {
				throw new IllegalArgumentException(f.id() + ": não tem o apoio " + n);
			}
		}
		guardar(pontos, guardas);
		return assentar(pontos, apoios, centroDeMassa(f, toneis), chao, x, z, rumo, faixa);
	}

	/**
	 * O CENTRO DE MASSA do avião de 'toneis' tonéis (px, no espaço do avião): o meio de cada seção pesado pela massa da ficha dela (o
	 * tonel, pela primeira variante). Fica à frente do trem principal nos 3 comprimentos do jato_medio (o meio do avião, entre a ponta
	 * do nariz e o fim da cauda, fica atrás dele no médio e no longo: com ele, o avião de rodas tombaria para trás).
	 */
	public static double[] centroDeMassa(FamiliaDeAviao f, int toneis) {
		double[] soma = new double[3];
		double massa = 0;
		for (FamiliaDeAviao.Secao s : f.secoes(toneis)) {
			TipoDeCarro t = s.tipo() != null ? s.tipo() : f.toneis().get(0);
			soma[0] += t.massa * s.x();
			soma[1] += t.massa * s.y();
			soma[2] += t.massa * s.z();
			massa += t.massa;
		}
		return new double[] {soma[0] / massa, soma[1] / massa, soma[2] / massa};
	}

	/**
	 * A pose de um GRUPO RÍGIDO (a metade do avião partido, uma seção solta) nos 3 pontos dados ('pontos': px, no espaço do avião; o
	 * 'corpo': o centro de massa do grupo, px, do lado de dentro: o lado de cima do triângulo e o ponto que os apoios seguram;
	 * 'outros': os pontos que não podem entrar no chão, e que entram na troca, como as guardas).
	 */
	public static Resultado resolverPontos(List<String> nomes, double[][] pontos, double[] corpo, List<double[]> outros, Chao chao, double x, double z,
			float rumo, Faixa faixa) {
		conferir("o grupo rígido", nomes);
		if (pontos.length != 3) {
			throw new IllegalArgumentException("o grupo rígido: a pose pede 3 pontos, vieram " + pontos.length);
		}
		Map<String, double[]> todos = new LinkedHashMap<>();
		for (int k = 0; k < 3; k++) {
			todos.put(nomes.get(k), pontos[k].clone());
		}
		guardar(todos, outros == null ? List.of() : outros);
		return assentar(todos, nomes, corpo, chao, x, z, rumo, faixa);
	}

	/** Os apoios da pose são 3 nomes diferentes (o contrato do resolver)? Senão, o erro com o que veio. */
	static void conferir(String quem, List<String> apoios) {
		if (apoios == null || apoios.size() != 3 || Set.copyOf(apoios).size() != 3) {
			throw new IllegalArgumentException(quem + ": a pose pelos 3 apoios pede 3 apoios diferentes, vieram " + apoios);
		}
	}

	/** Põe as guardas no mapa dos pontos ("caixa N"), sem repetir o mesmo ponto. */
	private static void guardar(Map<String, double[]> pontos, List<double[]> guardas) {
		Set<String> vistos = new HashSet<>();
		int n = 0;
		for (double[] g : guardas) {
			String chave = Math.round(g[0] * 100) + "/" + Math.round(g[1] * 100) + "/" + Math.round(g[2] * 100);
			if (vistos.add(chave)) {
				pontos.put("caixa " + n++, g.clone());
			}
		}
	}

	/**
	 * As GUARDAS de um grupo rígido: os cantos das caixas da colisão de cada parte, com os acessórios e o amassado do acabamento (o
	 * trem quebrado, a ponta curva...), no espaço do avião (px): o meio da seção mais a rotação dela no avião (a rolagem a mais; o
	 * tonel virado, 180 graus em y: Montagem.carro).
	 */
	public static List<double[]> guardas(List<Montagem.Parte> partes, Function<Montagem.Parte, Montagem.Acabamento> acabamento) {
		List<double[]> saida = new ArrayList<>();
		for (Montagem.Parte p : partes) {
			Montagem.Acabamento a = acabamento.apply(p);
			int extras = (p.extras() | a.extrasMais()) & ~a.extrasMenos();
			FamiliaDeAviao.Secao s = p.secao();
			Postura.Matriz m = new Postura.Matriz();
			if (p.virada()) {
				m.girarY(180);
			}
			m.girarZ(-s.rolagem());
			for (double[] k : p.tipo().caixas(a.rodas(), a.amassado(), extras)) {
				for (int i = 0; i < 8; i++) {
					double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
					saida.add(new double[] {s.x() + w[0] * 16, s.y() + w[1] * 16, s.z() + w[2] * 16});
				}
			}
		}
		return saida;
	}

	/**
	 * A pose nos 3 pontos 'tres' do mapa, e depois, até nada mudar (ou TROCAS vezes):
	 * <ul>
	 * <li>a TROCA: um ponto de fora entra no chão mais que FOLGA; o mais fundo entra no lugar de um dos três (a troca cujo triângulo
	 * segura o 'corpo', o centro de massa; depois a que fica na faixa; depois a que deixa os outros mais altos; um trio já visto não
	 * volta);</li>
	 * <li>o TOMBO: nada entra, mas o centro de massa (no chão) fica fora do triângulo dos apoios; o grupo tomba sobre a aresta do lado
	 * dele até o próximo ponto encostar (o de menor razão entre a altura e a distância à aresta, do lado do centro de massa).</li>
	 * </ul>
	 * ⛑ 08/10/2026, a revisão do M4A2a: sem o centro de massa, as trocas pelas guardas paravam numa pose que não segura o avião (o de
	 * nariz no chão nivelado na quina da caixa do trem principal; o de barriga nas naceles, com a cauda no ar).
	 */
	private static Resultado assentar(Map<String, double[]> pontos, List<String> tres, double[] corpo, Chao chao, double x, double z, float rumo,
			Faixa faixa) {
		Resultado r = conta(pontos, tres, corpo, chao, x, z, rumo, faixa);
		if (r == null) {
			return null;
		}
		Set<Set<String>> vistos = new HashSet<>();
		vistos.add(Set.copyOf(tres));
		for (int troca = 0; troca < TROCAS; troca++) {
			Resultado novo = null;
			if (r.folgaDosOutros() < -FOLGA) {
				String pior = maisFundo(pontos, r, chao);
				for (int i = 0; i < 3 && pior != null; i++) {
					List<String> novos = new ArrayList<>(r.apoios());
					novos.set(i, pior);
					if (!vistos.add(Set.copyOf(novos))) {
						continue;
					}
					Resultado t = conta(pontos, novos, corpo, chao, x, z, rumo, faixa);
					if (t != null && (novo == null || melhor(t, novo, pontos, corpo))) {
						novo = t;
					}
				}
			} else if (segura(pontos, r, corpo) < 0) {
				novo = tombar(pontos, r, corpo, chao, x, z, rumo, faixa, vistos);
			} else {
				break;
			}
			if (novo == null) {
				break;
			}
			r = novo;
		}
		return r;
	}

	/** 't' é melhor que 'o'? O triângulo que segura o corpo, depois o que fica na faixa, depois o de mais folga. */
	private static boolean melhor(Resultado t, Resultado o, Map<String, double[]> pontos, double[] corpo) {
		boolean st = segura(pontos, t, corpo) >= 0;
		boolean so = segura(pontos, o, corpo) >= 0;
		if (st != so) {
			return st;
		}
		if (t.naFaixa() != o.naFaixa()) {
			return t.naFaixa();
		}
		return t.folgaDosOutros() > o.folgaDosOutros();
	}

	/** O lado de 'p' na reta de 'a' a 'b' (x, z: o produto vetorial; positivo de um lado, negativo do outro). */
	private static double lado(double[] a, double[] b, double[] p) {
		return (b[0] - a[0]) * (p[1] - a[1]) - (b[1] - a[1]) * (p[0] - a[0]);
	}

	/** Os 3 apoios e o corpo na pose, no chão (x, z, blocos): [0..2] os apoios, [3] o corpo. */
	private static double[][] noChao(Map<String, double[]> pontos, Resultado r, double[] corpo) {
		Postura.Matriz m = r.pose().matriz();
		double[][] t = new double[4][];
		for (int k = 0; k < 4; k++) {
			double[] a = k < 3 ? pontos.get(r.apoios().get(k)) : corpo;
			double[] w = m.noMundo(a[0] / 16.0, a[1] / 16.0, a[2] / 16.0);
			t[k] = new double[] {w[0], w[2]};
		}
		return t;
	}

	/**
	 * O quanto o triângulo dos apoios segura o corpo (o menor dos três lados do corpo, com o sinal do triângulo; negativo, o corpo fica
	 * fora: o grupo tomba).
	 */
	private static double segura(Map<String, double[]> pontos, Resultado r, double[] corpo) {
		double[][] t = noChao(pontos, r, corpo);
		double area = lado(t[0], t[1], t[2]);
		if (Math.abs(area) < 1e-12) {
			return -1;
		}
		double s = Math.signum(area);
		return Math.min(s * lado(t[0], t[1], t[3]), Math.min(s * lado(t[1], t[2], t[3]), s * lado(t[2], t[0], t[3])));
	}

	/**
	 * O tombo: o corpo fora do triângulo; o grupo gira sobre a aresta dos dois apoios do lado dele até o próximo ponto encostar. Os
	 * candidatos são os pontos do lado do corpo, pela razão entre a altura deles e a distância à aresta (o que encosta primeiro ao
	 * girar); a primeira pose sem nada no chão serve.
	 */
	private static Resultado tombar(Map<String, double[]> pontos, Resultado r, double[] corpo, Chao chao, double x, double z, float rumo, Faixa faixa,
			Set<Set<String>> vistos) {
		double[][] t = noChao(pontos, r, corpo);
		double area = Math.signum(lado(t[0], t[1], t[2]));
		// a aresta: a dos dois apoios em que o corpo fica mais do lado de fora
		int ia = -1;
		double pior = 0;
		for (int i = 0; i < 3; i++) {
			double l = area * lado(t[i], t[(i + 1) % 3], t[3]);
			if (l < pior) {
				pior = l;
				ia = i;
			}
		}
		if (ia < 0) {
			return null;
		}
		String a = r.apoios().get(ia);
		String b = r.apoios().get((ia + 1) % 3);
		double[] pa = t[ia];
		double[] pb = t[(ia + 1) % 3];
		double comp = Math.hypot(pb[0] - pa[0], pb[1] - pa[1]);
		if (comp < 1e-9) {
			return null;
		}
		double ladoDoCorpo = Math.signum(lado(pa, pb, t[3]));
		Montagem.Pose pose = r.pose();
		Postura.Matriz m = pose.matriz();
		List<Map.Entry<String, Double>> candidatos = new ArrayList<>();
		for (Map.Entry<String, double[]> e : pontos.entrySet()) {
			if (e.getKey().equals(a) || e.getKey().equals(b)) {
				continue;
			}
			double[] q = e.getValue();
			double[] w = m.noMundo(q[0] / 16.0, q[1] / 16.0, q[2] / 16.0);
			double dist = ladoDoCorpo * lado(pa, pb, new double[] {w[0], w[2]}) / comp;
			if (dist <= 1e-6) {
				continue;
			}
			double altura = pose.y() + w[1] - chao.altura(pose.x() + w[0], pose.z() + w[2]);
			candidatos.add(Map.entry(e.getKey(), Math.max(0, altura) / dist));
		}
		candidatos.sort(Map.Entry.comparingByValue());
		for (int i = 0; i < Math.min(8, candidatos.size()); i++) {
			List<String> novos = List.of(a, b, candidatos.get(i).getKey());
			if (!vistos.add(Set.copyOf(novos))) {
				continue;
			}
			Resultado tentado = conta(pontos, novos, corpo, chao, x, z, rumo, faixa);
			if (tentado != null && tentado.folgaDosOutros() >= -FOLGA) {
				return tentado;
			}
		}
		return null;
	}

	/** O ponto (fora dos 3) que mais entra no chão na pose, ou null. */
	private static String maisFundo(Map<String, double[]> pontos, Resultado r, Chao chao) {
		Montagem.Pose pose = r.pose();
		Postura.Matriz m = pose.matriz();
		String pior = null;
		double menor = Double.MAX_VALUE;
		for (Map.Entry<String, double[]> e : pontos.entrySet()) {
			if (r.apoios().contains(e.getKey())) {
				continue;
			}
			double[] a = e.getValue();
			double[] w = m.noMundo(a[0] / 16.0, a[1] / 16.0, a[2] / 16.0);
			double folga = pose.y() + w[1] - chao.altura(pose.x() + w[0], pose.z() + w[2]);
			if (folga < menor) {
				menor = folga;
				pior = e.getKey();
			}
		}
		return pior;
	}

	private static Resultado conta(Map<String, double[]> pontos, List<String> apoios, double[] c, Chao chao, double x, double z, float rumo,
			Faixa faixa) {
		double[][] s = new double[3][];
		for (int k = 0; k < 3; k++) {
			double[] p = pontos.get(apoios.get(k));
			s[k] = new double[] {p[0] / 16.0, p[1] / 16.0, p[2] / 16.0};
		}
		// a normal do triângulo dos apoios, para o lado do meio do avião (o corpo fica "em cima" dos apoios)
		double[] n = cruz(sub(s[1], s[0]), sub(s[2], s[0]));
		double tam = Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
		if (tam < 1e-9) {
			return null;
		}
		double[] meio = {c[0] / 16.0, c[1] / 16.0, c[2] / 16.0};
		double[] centroide = {(s[0][0] + s[1][0] + s[2][0]) / 3, (s[0][1] + s[1][1] + s[2][1]) / 3, (s[0][2] + s[1][2] + s[2][2]) / 3};
		double lado = (meio[0] - centroide[0]) * n[0] + (meio[1] - centroide[1]) * n[1] + (meio[2] - centroide[2]) * n[2];
		for (int i = 0; i < 3; i++) {
			n[i] = n[i] / tam * (lado < 0 ? -1 : 1);
		}
		float incl = 0;
		float rol = faixa.rolagemDoMeio();
		double py = 0;
		for (int volta = 0; volta < 12; volta++) {
			Montagem.Pose pose = new Montagem.Pose(x, 0, z, rumo, incl, rol);
			Postura.Matriz m = pose.matriz();
			double[][] alvo = new double[3][];
			for (int k = 0; k < 3; k++) {
				double[] w = m.noMundo(s[k][0], s[k][1], s[k][2]);
				alvo[k] = new double[] {x + w[0], chao.altura(x + w[0], z + w[2]), z + w[2]};
			}
			double[] g = cruz(sub(alvo[1], alvo[0]), sub(alvo[2], alvo[0]));
			if (g[1] < 0) {
				g = new double[] {-g[0], -g[1], -g[2]};
			}
			double gt = Math.sqrt(g[0] * g[0] + g[1] * g[1] + g[2] * g[2]);
			if (gt < 1e-12) {
				return null;
			}
			for (int i = 0; i < 3; i++) {
				g[i] /= gt;
			}
			float[] ang = alinhar(n, g, rumo, rol);
			if (ang == null) {
				return null;
			}
			float novaIncl = ang[0];
			float novaRol = ang[1];
			Postura.Matriz m2 = new Montagem.Pose(x, 0, z, rumo, novaIncl, novaRol).matriz();
			double soma = 0;
			for (int k = 0; k < 3; k++) {
				double[] w = m2.noMundo(s[k][0], s[k][1], s[k][2]);
				soma += chao.altura(x + w[0], z + w[2]) - w[1];
			}
			double novoPy = soma / 3;
			boolean parou = Math.abs(novaIncl - incl) < 1e-4 && Math.abs(novaRol - rol) < 1e-4 && Math.abs(novoPy - py) < 1e-5;
			incl = novaIncl;
			rol = novaRol;
			py = novoPy;
			if (parou) {
				break;
			}
		}
		Montagem.Pose pose = new Montagem.Pose(x, py, z, rumo, incl, rol);
		Postura.Matriz m = pose.matriz();
		double vao = 0;
		for (int k = 0; k < 3; k++) {
			double[] w = m.noMundo(s[k][0], s[k][1], s[k][2]);
			vao = Math.max(vao, Math.abs(py + w[1] - chao.altura(x + w[0], z + w[2])));
		}
		double folga = Double.MAX_VALUE;
		for (Map.Entry<String, double[]> e : pontos.entrySet()) {
			if (apoios.contains(e.getKey())) {
				continue;
			}
			double[] a = e.getValue();
			double[] w = m.noMundo(a[0] / 16.0, a[1] / 16.0, a[2] / 16.0);
			folga = Math.min(folga, py + w[1] - chao.altura(x + w[0], z + w[2]));
		}
		return new Resultado(pose, List.copyOf(apoios), vao, folga, faixa.aceita(incl, rol));
	}

	/**
	 * A inclinação e a rolagem (graus) que levam a normal 'n' do avião à normal 'g' do chão, no rumo dado: Ry(180 - rumo)·Rx(i)·Rz(-r)·n
	 * = g. Das duas rolagens, a mais perto de 'rolPerto'.
	 */
	static float[] alinhar(double[] n, double[] g, float rumo, float rolPerto) {
		double a = Math.toRadians(180 - rumo);
		// desfaz o rumo: h = Ry(a)ᵀ·g
		double hx = Math.cos(a) * g[0] - Math.sin(a) * g[2];
		double hy = g[1];
		double hz = Math.sin(a) * g[0] + Math.cos(a) * g[2];
		// Rz(θ)·n: o x é n.x·cos θ - n.y·sen θ (o Rx não muda o x): igual a hx
		double A = n[0];
		double B = -n[1];
		double R = Math.hypot(A, B);
		if (R < 1e-9) {
			return null;
		}
		double cosArg = Math.max(-1, Math.min(1, hx / R));
		double phi = Math.atan2(B, A);
		double melhorTheta = 0;
		double melhorDist = Double.MAX_VALUE;
		for (double sinal : new double[] {1, -1}) {
			double theta = phi + sinal * Math.acos(cosArg);
			double rol = Math.toDegrees(-theta);
			double dist = Math.abs(((rol - rolPerto) % 360 + 540) % 360 - 180);
			if (dist < melhorDist) {
				melhorDist = dist;
				melhorTheta = theta;
			}
		}
		double vx = n[0] * Math.cos(melhorTheta) - n[1] * Math.sin(melhorTheta);
		double vy = n[0] * Math.sin(melhorTheta) + n[1] * Math.cos(melhorTheta);
		double vz = n[2];
		// Rx(i)·(vx, vy, vz) = (hx, hy, hz): o ângulo no plano y-z
		double i = Math.atan2(hz, hy) - Math.atan2(vz, vy);
		double incl = Math.toDegrees(i);
		incl = ((incl % 360) + 540) % 360 - 180;
		double rol = Math.toDegrees(-melhorTheta);
		double r = rol;
		while (r - rolPerto > 180) {
			r -= 360;
		}
		while (r - rolPerto < -180) {
			r += 360;
		}
		return new float[] {(float) incl, (float) r};
	}

	private static double[] sub(double[] a, double[] b) {
		return new double[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
	}

	private static double[] cruz(double[] a, double[] b) {
		return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
	}
}
