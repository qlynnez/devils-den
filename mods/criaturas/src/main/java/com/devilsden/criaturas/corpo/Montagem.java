package com.devilsden.criaturas.corpo;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.Direction;

/**
 * A MONTAGEM da árvore de um indivíduo (a V1, pacote 2, 20/11/2026): as peças da biblioteca ({@link Peca}) e a {@link Receita} viram o PLANO
 * da árvore, com os números do {@code ModelPart} (o PartPose de cada parte e as caixas do addBox). Conta pura, sem o jogo: o cliente
 * ({@code ArvoreDaCriatura}) só transforma o plano em {@code ModelPart} pelos construtores públicos; o teste confere o plano com a conta do
 * {@code ModelPart} (as alturas do lab).
 * <p>
 * <b>Os eixos</b> (as regras do {@code ModeloDoCarro.grupo} do Carros, com a raiz no chão; o doc 21, 2.4): o X e o Y trocam de sinal (o
 * desenhista desvira com o {@code scale(-1, -1, 1)} do {@code LivingEntityRenderer}); a parte fica no pivô do grupo, relativa ao pai; o grupo de
 * cima tem o Y = 24 − o Y do pivô (o chão do modelo de entidade); a rotação do grupo troca o sinal em X e em Y
 * ([[o-modelo-invertido-inverte-a-rotacao]]); o cubo vai relativo ao pivô: {@code addBox(-(to.x - o.x), -(to.y - o.y), from.z - o.z, w, h, d)}.
 * <p>
 * <b>Os estados assados</b> (os da receita: a forma): somados ao PartPose como o {@code KeyframeAnimations} somaria (a posição pelo
 * {@code posVec}, que troca o sinal do Y; a rotação pelo {@code degreeVec}); a ESCALA da parte sem filhos vai para as caixas (em volta do pivô:
 * o caroço nasce no tamanho da forma, sem escala no {@code PoseStack}); a da parte com filhos fica como escala fixa do quadro; a escala 0 em
 * qualquer eixo é o "não existe": a parte nasce com o {@code visible} falso (nunca o {@code PoseStack.scale(0)}, que divide por zero na normal).
 * <p>
 * <b>O nível de detalhe</b> (pelo TIPO, nunca só pela medida, para não apagar os braços: o doc 21, 2.5): cada cubo ganha um {@link Nivel}. Num
 * osso, o maior cubo (o volume) é SEMPRE; os outros cubos das mãos ({@code mao_*}: os dedos) são FINO; os outros, DETALHE. O caroço (a parte
 * {@code caroco_*}) vai inteiro: FINO abaixo de {@link #FINO_PX} (o maior lado), DETALHE abaixo de {@link #SILHUETA_PX}, SEMPRE acima. O nome
 * do cubo que começa com {@code fino}, {@code detalhe} ou {@code sempre} escolhe o nível (a V2 marca as partes das famílias assim). Os cubos
 * DETALHE e FINO de um osso vão para as subpartes {@code <osso>__detalhe} e {@code <osso>__fino}, com o PartPose zero (o mesmo lugar do osso,
 * que elas seguem): o desenhista as esconde pela distância. <b>Os nomes com {@code __} são do desenho.</b>
 * <p>
 * <b>As faces de dentro</b>: a face de um cubo coberta por outro cubo DO MESMO OSSO (o mesmo lugar em toda pose) sai do conjunto de faces do
 * addBox, desde que quem cobre nunca suma antes de quem é coberto (o nível dele é o mesmo ou mais forte); o caroço é parte própria e não corta
 * nada (a V2 pode escalá-lo no quadro).
 * <p>
 * <b>O RASCUNHO</b> (o fenótipo da V2, a nota do integrador de 20/11/2026): entre os estados assados e o fecho (o nível de detalhe, as faces),
 * a {@link Edicao} da montagem mexe na árvore do indivíduo pelo {@link Rascunho}: {@link Rascunho#ajustar} (os graus de base, os px no pivô e a
 * ESCALA DOS CUBOS do osso em volta do pivô, nunca a do osso, que passaria aos filhos: {@code ModelPart.java:150-159}; o escondido e o "sem
 * cubos"), {@link Rascunho#tirar} (uma cadeia sai: os nomes ficam livres), {@link Rascunho#porCaixa} e {@link Rascunho#porPeca} (as partes e os
 * braços novos, por criatura), {@link Rascunho#superficie} (o lugar {@code aoLongo}/{@code emVolta} na caixa do osso) e
 * {@link #grausParaNormal} (a parte de pé na normal, com o giro). No jogo, a edição é a {@code MontagemDoFenotipo} (o arquivo da V2).
 */
public final class Montagem {
	/** O chão do modelo de entidade (px): o grupo de cima fica em Y = 24 − y. */
	public static final float CHAO = 24.0F;
	/** Os sufixos das subpartes do nível de detalhe. */
	public static final String DETALHE = "__detalhe";
	public static final String FINO = "__fino";
	/** O caroço cujo maior lado fica abaixo disto (px) é FINO: some de meia distância. */
	public static final float FINO_PX = 1.5F;
	/** O caroço cujo maior lado chega a isto (px) fica na silhueta (SEMPRE). */
	public static final float SILHUETA_PX = 3.0F;
	/** As distâncias do nível de detalhe (blocos, já divididas pela escala do genoma) e a histerese. */
	public static final double PERTO = 14.0;
	public static final double LONGE = 32.0;
	public static final double HISTERESE = 1.0;

	private static final float TOLERANCIA = 1e-4F;
	private static final float FORA = 1e-3F;

	/** O nível de detalhe de um cubo ou de uma parte: o SEMPRE nunca some; o DETALHE some no nível 2; o FINO, nos níveis 1 e 2. */
	public enum Nivel {
		SEMPRE, DETALHE, FINO;

		/** A parte deste nível aparece no nível de detalhe {@code n} (0 perto, 1 meia distância, 2 longe)? */
		public boolean apareceNo(int n) {
			return switch (this) {
				case SEMPRE -> true;
				case DETALHE -> n < 2;
				case FINO -> n < 1;
			};
		}
	}

	/** Uma caixa do addBox (relativa ao pivô da parte, em px do modelo), a UV de caixa, as faces que se desenham e o nível. */
	public record CuboDoPlano(String nome, int u, int v, float x, float y, float z, float w, float h, float d, Set<Direction> faces, Nivel nivel) {
	}

	/**
	 * Uma parte do plano.
	 *
	 * @param pai     o nome do pai (null no grupo de cima)
	 * @param x       o PartPose (px, relativo ao pai), com os estados assados
	 * @param xRot    a rotação do PartPose (radianos, a ordem Z, Y, X do {@code ModelPart})
	 * @param visivel o visible de base (falso: a escala 0 de um estado assado)
	 * @param nivel   o nível de detalhe da parte inteira (o caroço e as subpartes; o osso é SEMPRE)
	 * @param escala  a escala fixa do quadro (a parte com filhos escalada por um estado assado), ou null
	 * @param daBiblioteca a parte veio das peças da receita (o corpo e os encaixes pelo nome); falso nas do rascunho ({@code porCaixa},
	 *                {@code porPeca}): os estados do quadro da biblioteca (as poses do trailer) só mexem nas da biblioteca
	 */
	public record ParteDoPlano(String nome, String pai, float x, float y, float z, float xRot, float yRot, float zRot, List<CuboDoPlano> cubos,
			boolean visivel, Nivel nivel, float[] escala, boolean daBiblioteca) {
	}

	/**
	 * O plano de uma árvore: as partes em ordem de árvore (o pai antes do filho), os estados do quadro (os das peças que a receita não assou:
	 * as poses) e as faces cortadas.
	 */
	public record Plano(Receita receita, List<ParteDoPlano> partes, Map<String, Peca.Estado> estados, int facesCortadas) {
		/** Quantos cubos o plano tem (todos, visíveis ou não). */
		public int cubos() {
			int n = 0;
			for (ParteDoPlano p : this.partes) {
				n += p.cubos().size();
			}
			return n;
		}

		/** As partes desenhadas no nível {@code n} de detalhe (o visible de base, o nível da parte e o dos pais). */
		public Map<String, Boolean> desenhadas(int n) {
			Map<String, Boolean> d = new HashMap<>();
			for (ParteDoPlano p : this.partes) {
				boolean pai = p.pai() == null || d.getOrDefault(p.pai(), false);
				d.put(p.nome(), pai && p.visivel() && p.nivel().apareceNo(n));
			}
			return d;
		}

		/** Os cubos das partes visíveis (o nível 0, de perto), com e sem faces: os "blocos visíveis" do lab. */
		public int cubosVisiveis() {
			Map<String, Boolean> d = this.desenhadas(0);
			int n = 0;
			for (ParteDoPlano p : this.partes) {
				if (d.get(p.nome())) {
					n += p.cubos().size();
				}
			}
			return n;
		}

		/** As faces desenhadas no nível {@code n} (uma passada; cada face são 4 vértices). */
		public int faces(int n) {
			Map<String, Boolean> d = this.desenhadas(n);
			int f = 0;
			for (ParteDoPlano p : this.partes) {
				if (d.get(p.nome())) {
					for (CuboDoPlano c : p.cubos()) {
						if (c.nivel().apareceNo(n)) {
							f += c.faces().size();
						}
					}
				}
			}
			return f;
		}

		/** As caixas desenhadas no nível {@code n} (as que têm face). */
		public int caixas(int n) {
			Map<String, Boolean> d = this.desenhadas(n);
			int k = 0;
			for (ParteDoPlano p : this.partes) {
				if (d.get(p.nome())) {
					for (CuboDoPlano c : p.cubos()) {
						if (c.nivel().apareceNo(n) && !c.faces().isEmpty()) {
							k++;
						}
					}
				}
			}
			return k;
		}

		/**
		 * A MEMÓRIA da árvore no jogo, ESTIMADA pela conta dos objetos (o leiaute da JVM de 64 bits com as referências comprimidas): por cubo, o
		 * {@code ModelPart.Cube} (40 B), o vetor dos polígonos, os 8 cantos ({@code Vector3f}, 24 B cada) e, por face, o {@code Polygon}, o vetor
		 * dos 4 vértices, a normal e os 4 {@code Vertex} (176 B); por parte, o {@code ModelPart}, o PartPose, a lista, o mapa dos filhos e as
		 * entradas dos mapas e vetores do desenho (~360 B). Em bytes.
		 */
		public long memoriaEstimada() {
			long b = 0;
			for (ParteDoPlano p : this.partes) {
				b += 360;
				for (CuboDoPlano c : p.cubos()) {
					int f = c.faces().size();
					if (f == 0) {
						continue;
					}
					b += 40 + ((16 + 4L * f + 7) / 8) * 8 + 8 * 24 + 176L * f;
				}
			}
			return b;
		}
	}

	private Montagem() {
	}

	/**
	 * O nível de detalhe pela distância (blocos, já dividida pela escala do genoma), com a histerese: para subir de nível a distância passa do
	 * limite + a histerese; para descer, fica abaixo do limite − a histerese (a criatura parada na divisa não pisca).
	 */
	public static int nivel(int anterior, double distancia) {
		int nivel = anterior < 0 || anterior > 2 ? (distancia < PERTO ? 0 : distancia < LONGE ? 1 : 2) : anterior;
		if (nivel == 0 && distancia > PERTO + HISTERESE) {
			nivel = 1;
		}
		if (nivel == 1 && distancia > LONGE + HISTERESE) {
			nivel = 2;
		}
		if (nivel == 2 && distancia < LONGE - HISTERESE) {
			nivel = 1;
		}
		if (nivel == 1 && distancia < PERTO - HISTERESE) {
			nivel = 0;
		}
		return nivel;
	}

	// ------------------------------------------------------------------------------------------------ a montagem

	private static final class CuboNo {
		final String nome;
		final int u;
		final int v;
		float x;
		float y;
		float z;
		float w;
		float h;
		float d;
		Nivel nivel = Nivel.SEMPRE;
		Set<Direction> faces = EnumSet.allOf(Direction.class);

		CuboNo(String nome, int u, int v, float x, float y, float z, float w, float h, float d) {
			this.nome = nome;
			this.u = u;
			this.v = v;
			this.x = x;
			this.y = y;
			this.z = z;
			this.w = w;
			this.h = h;
			this.d = d;
		}

		float min(int eixo) {
			return eixo == 0 ? this.x : eixo == 1 ? this.y : this.z;
		}

		float max(int eixo) {
			return eixo == 0 ? this.x + this.w : eixo == 1 ? this.y + this.h : this.z + this.d;
		}

		float volume() {
			return this.w * this.h * this.d;
		}

		float maiorLado() {
			return Math.max(this.w, Math.max(this.h, this.d));
		}

		CuboDoPlano plano() {
			return new CuboDoPlano(this.nome, this.u, this.v, this.x, this.y, this.z, this.w, this.h, this.d, Set.copyOf(this.faces), this.nivel);
		}
	}

	private static final class No {
		final String nome;
		final No pai;
		final float[] origem;
		float x;
		float y;
		float z;
		float xr;
		float yr;
		float zr;
		final List<CuboNo> cubos = new ArrayList<>();
		final List<No> filhos = new ArrayList<>();
		boolean visivel = true;
		Nivel nivel = Nivel.SEMPRE;
		Nivel nivelFixo;
		boolean daBiblioteca = true;
		float[] escala;
		final float[] dPos = new float[3];
		final float[] dRot = new float[3];
		final float[] dEsc = new float[3];
		boolean mexido;

		No(String nome, No pai, float[] origem) {
			this.nome = nome;
			this.pai = pai;
			this.origem = origem;
		}
	}

	/**
	 * Monta o plano da receita.
	 *
	 * @param biblioteca as peças lidas, pelo nome
	 * @throws IllegalArgumentException com o porquê: a peça que falta, o encaixe num osso que não existe ou com outro pivô, o nome repetido na
	 *                                  árvore, o estado assado que falta ou que mexe numa parte que não existe
	 */
	public static Plano montar(Map<String, Peca> biblioteca, Receita receita) {
		return montar(biblioteca, receita, Edicao.NADA);
	}

	/**
	 * Monta o plano da receita com a EDIÇÃO do indivíduo (o fenótipo) entre os estados assados e o fecho.
	 *
	 * @throws IllegalArgumentException a peça, o encaixe, o nome, o estado (o javadoc de cima) ou a edição recusada (o nome repetido, a parte que
	 *                                  não existe)
	 */
	public static Plano montar(Map<String, Peca> biblioteca, Receita receita, Edicao edicao) {
		Rascunho rascunho = new Rascunho(biblioteca);
		Map<String, No> porNome = rascunho.porNome;
		List<No> topo = rascunho.topo;
		Map<String, Peca.Estado> estados = new HashMap<>();
		for (int i = 0; i < receita.pecas().size(); i++) {
			String nomeDaPeca = receita.pecas().get(i);
			Peca peca = biblioteca.get(nomeDaPeca);
			if (peca == null) {
				throw new IllegalArgumentException("a receita pede a peça " + nomeDaPeca + ", que não está na biblioteca");
			}
			for (Peca.Grupo g : peca.grupos()) {
				if (i == 0) {
					topo.add(criar(g, null, new float[3], true, porNome, nomeDaPeca));
				} else {
					encaixar(g, porNome, nomeDaPeca);
				}
			}
			for (Peca.Estado e : peca.estados().values()) {
				if (estados.put(e.nome(), e) != null) {
					throw new IllegalArgumentException("o estado " + e.nome() + " aparece em duas peças da receita");
				}
			}
		}
		// os estados assados (a forma), somados como o KeyframeAnimations somaria
		for (String nome : receita.estados()) {
			Peca.Estado e = estados.remove(nome);
			if (e == null) {
				throw new IllegalArgumentException("a receita pede o estado " + nome + ", que nenhuma peça dela tem");
			}
			for (Map.Entry<String, Peca.Canais> c : e.porParte().entrySet()) {
				No n = porNome.get(c.getKey());
				if (n == null) {
					throw new IllegalArgumentException("o estado " + nome + " mexe na parte " + c.getKey() + ", que não está na árvore");
				}
				somar(n, c.getValue());
			}
		}
		for (No n : porNome.values()) {
			if (n.mexido) {
				assar(n);
			}
		}
		// a edição do indivíduo (o fenótipo da V2)
		edicao.editar(rascunho);
		// o nível de detalhe, as faces de dentro e as subpartes
		int cortadas = 0;
		for (No n : List.copyOf(porNome.values())) {
			classificar(n);
			cortadas += cortarFaces(n.cubos);
			dividir(n, porNome);
		}
		List<ParteDoPlano> partes = new ArrayList<>();
		for (No n : topo) {
			emOrdem(n, partes);
		}
		return new Plano(receita, List.copyOf(partes), Map.copyOf(estados), cortadas);
	}

	private static No criar(Peca.Grupo g, No pai, float[] origemDoPai, boolean deCima, Map<String, No> porNome, String peca) {
		if (porNome.containsKey(g.nome())) {
			throw new IllegalArgumentException("a peça " + peca + " repete o nome " + g.nome()
					+ ", que já está na árvore (o addOrReplaceChild trocaria um pelo outro em silêncio)");
		}
		float[] o = g.origem();
		float[] r = g.rotacao();
		No n = new No(g.nome(), pai, o);
		n.x = -(o[0] - origemDoPai[0]);
		n.y = -(o[1] - origemDoPai[1]) + (deCima ? CHAO : 0.0F);
		n.z = o[2] - origemDoPai[2];
		n.xr = (float) Math.toRadians(-r[0]);
		n.yr = (float) Math.toRadians(-r[1]);
		n.zr = (float) Math.toRadians(r[2]);
		for (Peca.Cubo c : g.cubos()) {
			n.cubos.add(cubo(c, o));
		}
		porNome.put(n.nome, n);
		if (pai != null) {
			pai.filhos.add(n);
		}
		for (Peca.Grupo f : g.filhos()) {
			criar(f, n, o, false, porNome, peca);
		}
		return n;
	}

	/** O grupo de cima de uma peça de família: o nome e o pivô de um osso que já existe; os cubos entram nele e os subgrupos viram filhos. */
	private static void encaixar(Peca.Grupo g, Map<String, No> porNome, String peca) {
		No alvo = porNome.get(g.nome());
		if (alvo == null) {
			throw new IllegalArgumentException("a peça " + peca + " encaixa no osso " + g.nome() + ", que não está na árvore");
		}
		for (int i = 0; i < 3; i++) {
			if (Math.abs(g.origem()[i] - alvo.origem[i]) > 1e-3F) {
				throw new IllegalArgumentException("a peça " + peca + " encaixa no osso " + g.nome() + " com outro pivô ("
						+ g.origem()[0] + ", " + g.origem()[1] + ", " + g.origem()[2] + "; o do osso: " + alvo.origem[0] + ", " + alvo.origem[1]
						+ ", " + alvo.origem[2] + ")");
			}
			if (Math.abs(g.rotacao()[i]) > 1e-4F) {
				throw new IllegalArgumentException("a peça " + peca + " gira o osso " + g.nome() + " onde encaixa: quem gira o osso é o corpo");
			}
		}
		for (Peca.Cubo c : g.cubos()) {
			alvo.cubos.add(cubo(c, alvo.origem));
		}
		for (Peca.Grupo f : g.filhos()) {
			criar(f, alvo, alvo.origem, false, porNome, peca);
		}
	}

	private static CuboNo cubo(Peca.Cubo c, float[] o) {
		return new CuboNo(c.nome(), c.u(), c.v(), -(c.ate()[0] - o[0]), -(c.ate()[1] - o[1]), c.de()[2] - o[2], c.largura(), c.altura(),
				c.fundo());
	}

	private static void somar(No n, Peca.Canais c) {
		n.mexido = true;
		if (c.posicao() != null) {
			for (int i = 0; i < 3; i++) {
				n.dPos[i] += c.posicao()[i];
			}
		}
		if (c.rotacao() != null) {
			for (int i = 0; i < 3; i++) {
				n.dRot[i] += c.rotacao()[i];
			}
		}
		if (c.escala() != null) {
			for (int i = 0; i < 3; i++) {
				n.dEsc[i] += c.escala()[i] - 1.0F;
			}
		}
	}

	private static void assar(No n) {
		// o posVec troca o sinal do Y; o degreeVec não troca nada
		n.x += n.dPos[0];
		n.y -= n.dPos[1];
		n.z += n.dPos[2];
		n.xr += (float) Math.toRadians(n.dRot[0]);
		n.yr += (float) Math.toRadians(n.dRot[1]);
		n.zr += (float) Math.toRadians(n.dRot[2]);
		float sx = 1.0F + n.dEsc[0];
		float sy = 1.0F + n.dEsc[1];
		float sz = 1.0F + n.dEsc[2];
		if (Math.abs(sx) < 1e-6F || Math.abs(sy) < 1e-6F || Math.abs(sz) < 1e-6F) {
			n.visivel = false;
		} else if (Math.abs(sx - 1.0F) > 1e-6F || Math.abs(sy - 1.0F) > 1e-6F || Math.abs(sz - 1.0F) > 1e-6F) {
			if (n.filhos.isEmpty()) {
				for (CuboNo c : n.cubos) {
					float x0 = c.x * sx;
					float x1 = (c.x + c.w) * sx;
					float y0 = c.y * sy;
					float y1 = (c.y + c.h) * sy;
					float z0 = c.z * sz;
					float z1 = (c.z + c.d) * sz;
					c.x = Math.min(x0, x1);
					c.w = Math.abs(x1 - x0);
					c.y = Math.min(y0, y1);
					c.h = Math.abs(y1 - y0);
					c.z = Math.min(z0, z1);
					c.d = Math.abs(z1 - z0);
				}
			} else {
				n.escala = new float[] {sx, sy, sz};
			}
		}
	}

	private static boolean ehCaroco(String nome) {
		return nome.startsWith("caroco_");
	}

	private static Nivel prefixo(String nomeDoCubo) {
		if (nomeDoCubo.startsWith("fino")) {
			return Nivel.FINO;
		}
		if (nomeDoCubo.startsWith("detalhe")) {
			return Nivel.DETALHE;
		}
		if (nomeDoCubo.startsWith("sempre")) {
			return Nivel.SEMPRE;
		}
		return null;
	}

	private static void classificar(No n) {
		if (n.cubos.isEmpty()) {
			return;
		}
		if (n.nivelFixo != null) {
			n.nivel = n.nivelFixo;
			return;
		}
		if (ehCaroco(n.nome)) {
			float maior = 0.0F;
			for (CuboNo c : n.cubos) {
				maior = Math.max(maior, c.maiorLado());
			}
			n.nivel = maior < FINO_PX ? Nivel.FINO : maior < SILHUETA_PX ? Nivel.DETALHE : Nivel.SEMPRE;
			return;
		}
		CuboNo maior = null;
		for (CuboNo c : n.cubos) {
			Nivel p = prefixo(c.nome);
			if (p != null) {
				c.nivel = p;
			} else if (maior == null || c.volume() > maior.volume()) {
				maior = c;
			}
		}
		boolean mao = n.nome.startsWith("mao_");
		for (CuboNo c : n.cubos) {
			if (prefixo(c.nome) == null) {
				c.nivel = c == maior ? Nivel.SEMPRE : mao ? Nivel.FINO : Nivel.DETALHE;
			}
		}
	}

	/** Corta as faces cobertas por outro cubo da mesma lista (o mesmo lugar), de nível igual ou mais forte. Devolve quantas. */
	static int cortarFaces(List<CuboNo> cubos) {
		int cortadas = 0;
		for (CuboNo a : cubos) {
			for (int eixo = 0; eixo < 3; eixo++) {
				for (int lado = 0; lado < 2; lado++) {
					for (CuboNo b : cubos) {
						if (b != a && b.nivel.ordinal() <= a.nivel.ordinal() && cobre(b, a, eixo, lado)) {
							if (a.faces.remove(direcao(eixo, lado))) {
								cortadas++;
							}
							break;
						}
					}
				}
			}
		}
		return cortadas;
	}

	/** O cubo b cobre a face (eixo, lado) do cubo a: o lado de fora da face, colado a ela, fica dentro de b. */
	private static boolean cobre(CuboNo b, CuboNo a, int eixo, int lado) {
		if (lado == 1) {
			float c = a.max(eixo);
			if (!(b.min(eixo) <= c + TOLERANCIA && b.max(eixo) >= c + FORA)) {
				return false;
			}
		} else {
			float c = a.min(eixo);
			if (!(b.max(eixo) >= c - TOLERANCIA && b.min(eixo) <= c - FORA)) {
				return false;
			}
		}
		for (int j = 0; j < 3; j++) {
			if (j != eixo && (b.min(j) > a.min(j) + TOLERANCIA || b.max(j) < a.max(j) - TOLERANCIA)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * A face do {@code ModelPart.Cube} no eixo e no lado (no espaço do modelo, o das caixas do addBox; {@code ModelPart.java:248-269}): o X
	 * menor é a WEST e o maior a EAST; o Y menor a DOWN e o maior a UP; o Z menor a NORTH e o maior a SOUTH.
	 */
	public static Direction direcao(int eixo, int lado) {
		return switch (eixo) {
			case 0 -> lado == 0 ? Direction.WEST : Direction.EAST;
			case 1 -> lado == 0 ? Direction.DOWN : Direction.UP;
			default -> lado == 0 ? Direction.NORTH : Direction.SOUTH;
		};
	}

	/** Os cubos DETALHE e FINO de um osso vão para as subpartes {@code __detalhe} e {@code __fino} (o PartPose zero). */
	private static void dividir(No n, Map<String, No> porNome) {
		if (ehCaroco(n.nome) || n.nivelFixo != null || n.cubos.isEmpty()) {
			return;
		}
		for (Nivel nivel : List.of(Nivel.DETALHE, Nivel.FINO)) {
			List<CuboNo> deste = new ArrayList<>();
			for (CuboNo c : n.cubos) {
				if (c.nivel == nivel) {
					deste.add(c);
				}
			}
			if (deste.isEmpty()) {
				continue;
			}
			String nome = n.nome + (nivel == Nivel.DETALHE ? DETALHE : FINO);
			if (porNome.containsKey(nome)) {
				throw new IllegalArgumentException("o nome " + nome + " já está na árvore: os nomes com __ são do desenho");
			}
			No sub = new No(nome, n, n.origem);
			sub.nivel = nivel;
			sub.daBiblioteca = n.daBiblioteca;
			sub.cubos.addAll(deste);
			n.cubos.removeAll(deste);
			n.filhos.add(sub);
			porNome.put(nome, sub);
		}
	}

	private static void emOrdem(No n, List<ParteDoPlano> saida) {
		List<CuboDoPlano> cubos = new ArrayList<>();
		for (CuboNo c : n.cubos) {
			cubos.add(c.plano());
		}
		saida.add(new ParteDoPlano(n.nome, n.pai == null ? null : n.pai.nome, n.x, n.y, n.z, n.xr, n.yr, n.zr, List.copyOf(cubos), n.visivel,
				n.nivel, n.escala, n.daBiblioteca));
		for (No f : n.filhos) {
			emOrdem(f, saida);
		}
	}

	// ------------------------------------------------------------------------------------------------ o rascunho (a edição do indivíduo)

	/** A edição da árvore de um indivíduo (o fenótipo): roda uma vez por árvore, entre os estados assados e o fecho. */
	@FunctionalInterface
	public interface Edicao {
		Edicao NADA = rascunho -> {
		};

		void editar(Rascunho rascunho);
	}

	/**
	 * O AJUSTE de um osso (o mesmo do {@code Fenotipo.Ajuste} da V2, campo a campo), assado na árvore do indivíduo: o resetPose volta a ele.
	 *
	 * @param visivel  falso esconde o osso E os filhos (o visible de base)
	 * @param semCubos verdadeiro tira só os cubos do osso; os filhos ficam
	 * @param rx       os graus somados ao xRot do PartPose (idem ry, rz)
	 * @param cx       a escala dos CUBOS do osso em x, em volta do pivô (idem cy, cz), maior que 0; nunca a do osso (que passaria aos filhos). Os
	 *                 caroços do osso (as partes {@code caroco_*} filhas dele, que moram na superfície dele) vão junto: o lugar deles escala igual
	 * @param dx       os px somados ao pivô, nos eixos do pai (o espaço do modelo: x para a esquerda, y para baixo, z para trás; idem dy, dz)
	 */
	public record Ajuste(boolean visivel, boolean semCubos, float rx, float ry, float rz, float cx, float cy, float cz, float dx, float dy,
			float dz) {
		public static final Ajuste NADA = new Ajuste(true, false, 0, 0, 0, 1, 1, 1, 0, 0, 0);
	}

	/** Um lugar na superfície de um osso (px, no espaço do osso) e a normal de fora (unitária). */
	public record Lugar(float x, float y, float z, float nx, float ny, float nz) {
	}

	/**
	 * O RASCUNHO da árvore de um indivíduo: as partes já com a forma, editáveis antes do fecho. Os nomes seguem únicos na árvore inteira (o
	 * repetido é recusado); os com {@code __} são do desenho. As partes que a edição põe ({@link #porCaixa}, {@link #porPeca}) não recebem os
	 * estados do quadro da biblioteca (as poses do trailer): quem as anima é a V3, pelo nome.
	 */
	public static final class Rascunho {
		/** A faixa da textura das caixas da edição (o corpo do trailer usa até a linha 86). */
		public static final int UV_FAIXA = 88;
		private final Map<String, Peca> biblioteca;
		final Map<String, No> porNome = new LinkedHashMap<>();
		final List<No> topo = new ArrayList<>();
		private int uvU;
		private int uvV = UV_FAIXA;
		private int uvAltura;

		Rascunho(Map<String, Peca> biblioteca) {
			this.biblioteca = biblioteca;
		}

		public boolean tem(String nome) {
			return this.porNome.containsKey(nome);
		}

		/** Os nomes das partes de agora (os ossos, os caroços e o que a edição pôs). */
		public Set<String> nomes() {
			return java.util.Collections.unmodifiableSet(this.porNome.keySet());
		}

		/** O pai da parte (null no grupo de cima). */
		public String pai(String nome) {
			No n = this.exigir(nome);
			return n.pai == null ? null : n.pai.nome;
		}

		/** Os filhos da parte, pelo nome. */
		public List<String> filhos(String nome) {
			List<String> l = new ArrayList<>();
			for (No f : this.exigir(nome).filhos) {
				l.add(f.nome);
			}
			return l;
		}

		private No exigir(String nome) {
			No n = this.porNome.get(nome);
			if (n == null) {
				throw new IllegalArgumentException("a parte " + nome + " não está na árvore");
			}
			return n;
		}

		private void nomeNovo(String nome) {
			if (nome == null || nome.isEmpty() || nome.contains("__")) {
				throw new IllegalArgumentException("o nome " + nome + " não serve (vazio, ou com __, que é do desenho)");
			}
			if (this.porNome.containsKey(nome)) {
				throw new IllegalArgumentException("o nome " + nome + " já está na árvore (o addOrReplaceChild trocaria um pelo outro em silêncio)");
			}
		}

		/** Ajusta um osso (os campos do {@link Ajuste}); dois ajustes no mesmo osso se somam (a escala se multiplica). */
		public void ajustar(String osso, Ajuste a) {
			No n = this.exigir(osso);
			if (a.cx() <= 0 || a.cy() <= 0 || a.cz() <= 0) {
				throw new IllegalArgumentException("a escala dos cubos de " + osso + " tem de ser maior que 0 (para sumir, o visible)");
			}
			if (!a.visivel()) {
				n.visivel = false;
			}
			if (a.semCubos()) {
				n.cubos.clear();
			}
			n.xr += (float) Math.toRadians(a.rx());
			n.yr += (float) Math.toRadians(a.ry());
			n.zr += (float) Math.toRadians(a.rz());
			n.x += a.dx();
			n.y += a.dy();
			n.z += a.dz();
			if (a.cx() != 1.0F || a.cy() != 1.0F || a.cz() != 1.0F) {
				for (CuboNo c : n.cubos) {
					c.x *= a.cx();
					c.w *= a.cx();
					c.y *= a.cy();
					c.h *= a.cy();
					c.z *= a.cz();
					c.d *= a.cz();
				}
				for (No f : n.filhos) {
					if (ehCaroco(f.nome)) {
						f.x *= a.cx();
						f.y *= a.cy();
						f.z *= a.cz();
					}
				}
			}
		}

		/**
		 * O {@code visible} de base da parte, dito (o {@link #ajustar} só esconde): o 6º braço que a {@code forma_a} escondeu e o fenótipo
		 * manda mostrar.
		 */
		public void mostrar(String nome, boolean visivel) {
			this.exigir(nome).visivel = visivel;
		}

		/** Tira a parte e tudo o que pende dela (a cadeia do braço do trailer que não serve): os nomes ficam livres. */
		public void tirar(String nome) {
			No n = this.exigir(nome);
			this.esquecer(n);
			if (n.pai == null) {
				this.topo.remove(n);
			} else {
				n.pai.filhos.remove(n);
			}
		}

		private void esquecer(No n) {
			this.porNome.remove(n.nome);
			for (No f : n.filhos) {
				this.esquecer(f);
			}
		}

		/**
		 * Põe uma CAIXA nova (um segmento de braço, uma palma, um dedo, uma parte provisória): a parte {@code nome}, filha de {@code pai}, com o
		 * pivô em {@code pivo} (px, nos eixos do pai), os graus de base e um cubo ({@code caixa}: x, y, z, largura, altura, fundo, relativo ao pivô).
		 * A UV vai para a faixa de baixo da textura (a pele é ruído: duas caixas podem ler o mesmo pedaço). O nível: null segue a regra do osso
		 * (uma caixa só é SEMPRE); dado, vale para a parte inteira (como o caroço).
		 */
		public void porCaixa(String nome, String pai, float[] pivo, float[] graus, float[] caixa, Nivel nivel) {
			this.nomeNovo(nome);
			No p = this.exigir(pai);
			if (caixa[3] < 0 || caixa[4] < 0 || caixa[5] < 0) {
				throw new IllegalArgumentException("a caixa de " + nome + " tem medida negativa");
			}
			No n = new No(nome, p, null);
			n.daBiblioteca = false;
			n.nivelFixo = nivel;
			n.x = pivo[0];
			n.y = pivo[1];
			n.z = pivo[2];
			n.xr = (float) Math.toRadians(graus[0]);
			n.yr = (float) Math.toRadians(graus[1]);
			n.zr = (float) Math.toRadians(graus[2]);
			int[] uv = this.reservarUv(caixa[3], caixa[4], caixa[5]);
			n.cubos.add(new CuboNo("caixa", uv[0], uv[1], caixa[0], caixa[1], caixa[2], caixa[3], caixa[4], caixa[5]));
			p.filhos.add(n);
			this.porNome.put(nome, n);
		}

		/**
		 * Põe uma INSTÂNCIA de uma peça da biblioteca (as famílias da V2: o tumor, a vértebra, o segmento de braço): a peça tem UM grupo de cima,
		 * que vira a parte {@code nome} (filha de {@code pai}, com o pivô em {@code pivo} e os graus de base somados aos do grupo); os subgrupos
		 * viram {@code <nome>_<subgrupo>}. Os cubos e os deslocamentos da peça se multiplicam por {@code escala} (x, y, z: o tamanho da instância),
		 * em volta do pivô; a UV é a da peça. Os estados da peça não entram.
		 */
		public void porPeca(String nome, String nomeDaPeca, String pai, float[] pivo, float[] graus, float[] escala) {
			Peca peca = this.biblioteca.get(nomeDaPeca);
			if (peca == null) {
				throw new IllegalArgumentException("a peça " + nomeDaPeca + " não está na biblioteca");
			}
			if (peca.grupos().size() != 1) {
				throw new IllegalArgumentException("a peça " + nomeDaPeca + " tem " + peca.grupos().size() + " grupos de cima: a instância pede 1");
			}
			if (escala[0] <= 0 || escala[1] <= 0 || escala[2] <= 0) {
				throw new IllegalArgumentException("a escala da instância " + nome + " tem de ser maior que 0");
			}
			No p = this.exigir(pai);
			this.instancia(peca.grupos().get(0), nome, p, pivo, graus, escala);
		}

		private void instancia(Peca.Grupo g, String nome, No pai, float[] pivo, float[] graus, float[] escala) {
			this.nomeNovo(nome);
			No n = new No(nome, pai, g.origem());
			n.daBiblioteca = false;
			n.x = pivo[0];
			n.y = pivo[1];
			n.z = pivo[2];
			n.xr = (float) Math.toRadians(graus[0] - g.rotacao()[0]);
			n.yr = (float) Math.toRadians(graus[1] - g.rotacao()[1]);
			n.zr = (float) Math.toRadians(graus[2] + g.rotacao()[2]);
			for (Peca.Cubo c : g.cubos()) {
				CuboNo k = cubo(c, g.origem());
				k.x *= escala[0];
				k.w *= escala[0];
				k.y *= escala[1];
				k.h *= escala[1];
				k.z *= escala[2];
				k.d *= escala[2];
				n.cubos.add(k);
			}
			pai.filhos.add(n);
			this.porNome.put(nome, n);
			float[] o = g.origem();
			for (Peca.Grupo f : g.filhos()) {
				float[] so = f.origem();
				float[] p = {-(so[0] - o[0]) * escala[0], -(so[1] - o[1]) * escala[1], (so[2] - o[2]) * escala[2]};
				this.instancia(f, nome + "_" + f.nome(), n, p, new float[3], escala);
			}
		}

		private int[] reservarUv(float w, float h, float d) {
			int largura = (int) Math.ceil(2 * (d + w));
			int altura = (int) Math.ceil(d + h);
			int lado = LeitorDePecas.TEXTURA;
			if (largura > lado || altura > lado - UV_FAIXA) {
				// a caixa grande: no canto de baixo (a pegada dentro do quadro, se couber)
				return new int[] {0, Math.max(0, lado - altura)};
			}
			if (this.uvU + largura > lado) {
				this.uvU = 0;
				this.uvV += this.uvAltura;
				this.uvAltura = 0;
			}
			if (this.uvV + altura > lado) {
				this.uvU = 0;
				this.uvV = UV_FAIXA;
				this.uvAltura = 0;
			}
			int[] uv = {this.uvU, this.uvV};
			this.uvU += largura;
			this.uvAltura = Math.max(this.uvAltura, altura);
			return uv;
		}

		/** A caixa do osso agora (a união dos cubos dele, px no espaço do osso: x0, y0, z0, x1, y1, z1), ou null sem cubo. */
		public float[] caixaDoOsso(String osso) {
			No n = this.exigir(osso);
			if (n.cubos.isEmpty()) {
				return null;
			}
			float[] c = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
			for (CuboNo k : n.cubos) {
				for (int e = 0; e < 3; e++) {
					c[e] = Math.min(c[e], k.min(e));
					c[3 + e] = Math.max(c[3 + e], k.max(e));
				}
			}
			return c;
		}

		/**
		 * O lugar na superfície do osso (a convenção do {@code Fenotipo} da V2): {@code aoLongo} de 0 (a base, do lado do pivô) a 1 (a ponta), ao
		 * longo do Y (o eixo dos ossos do trailer: o tronco sobe, o braço pende); {@code emVolta} de 0 a 1 em volta dele (0 a frente, −z; 0,25 a
		 * esquerda, +x; 0,5 trás; 0,75 a direita), na casca da caixa do osso. O osso sem cubo dá o pivô, com a normal da volta.
		 */
		public Lugar superficie(String osso, float aoLongo, float emVolta) {
			double th = 2.0 * Math.PI * emVolta;
			float dx = (float) Math.sin(th);
			float dz = (float) -Math.cos(th);
			float[] c = this.caixaDoOsso(osso);
			if (c == null) {
				return new Lugar(0, 0, 0, dx, 0, dz);
			}
			float base;
			float ponta;
			if ((c[1] + c[4]) / 2.0F < 0.0F) {
				ponta = c[1];
				base = Math.min(0.0F, c[4]);
			} else {
				ponta = c[4];
				base = Math.max(0.0F, c[1]);
			}
			float y = base + aoLongo * (ponta - base);
			float cx = (c[0] + c[3]) / 2.0F;
			float cz = (c[2] + c[5]) / 2.0F;
			float hx = (c[3] - c[0]) / 2.0F;
			float hz = (c[5] - c[2]) / 2.0F;
			float tx = Math.abs(dx) > 1e-6F ? hx / Math.abs(dx) : Float.MAX_VALUE;
			float tz = Math.abs(dz) > 1e-6F ? hz / Math.abs(dz) : Float.MAX_VALUE;
			float t = Math.min(tx, tz);
			if (tx < tz) {
				return new Lugar(cx + t * dx, y, cz + t * dz, Math.signum(dx), 0, 0);
			}
			return new Lugar(cx + t * dx, y, cz + t * dz, 0, 0, Math.signum(dz));
		}
	}

	/**
	 * Os graus (x, y, z do PartPose; a ordem Z, Y, X do {@code ModelPart}) que põem uma parte DE PÉ na normal (o "para cima" do modelo, −y,
	 * vira a normal) e a giram {@code giro} graus em volta dela: o tumor, o espinho, a placa da crosta no lugar da {@link Rascunho#superficie}.
	 */
	public static float[] grausParaNormal(float nx, float ny, float nz, float giro) {
		double l = Math.sqrt(nx * nx + ny * ny + nz * nz);
		if (l < 1e-9) {
			throw new IllegalArgumentException("a normal nula");
		}
		double[] n = {nx / l, ny / l, nz / l};
		double[] u = {0, -1, 0};
		double[][] r0;
		double cos = u[0] * n[0] + u[1] * n[1] + u[2] * n[2];
		if (cos > 1 - 1e-9) {
			r0 = new double[][] {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};
		} else if (cos < -1 + 1e-9) {
			r0 = rodrigues(new double[] {1, 0, 0}, Math.PI);
		} else {
			double[] eixo = {u[1] * n[2] - u[2] * n[1], u[2] * n[0] - u[0] * n[2], u[0] * n[1] - u[1] * n[0]};
			double le = Math.sqrt(eixo[0] * eixo[0] + eixo[1] * eixo[1] + eixo[2] * eixo[2]);
			r0 = rodrigues(new double[] {eixo[0] / le, eixo[1] / le, eixo[2] / le}, Math.acos(cos));
		}
		double[][] r = vezes(rodrigues(n, Math.toRadians(giro)), r0);
		// R = Rz(c) · Ry(b) · Rx(a): r[2][0] = −sen b; r[2][1] = cos b sen a; r[2][2] = cos b cos a; r[1][0] = sen c cos b; r[0][0] = cos c cos b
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
		return new float[] {(float) Math.toDegrees(a), (float) Math.toDegrees(b), (float) Math.toDegrees(c)};
	}

	private static double[][] rodrigues(double[] k, double angulo) {
		double c = Math.cos(angulo);
		double s = Math.sin(angulo);
		double t = 1 - c;
		return new double[][] {{c + t * k[0] * k[0], t * k[0] * k[1] - s * k[2], t * k[0] * k[2] + s * k[1]},
				{t * k[1] * k[0] + s * k[2], c + t * k[1] * k[1], t * k[1] * k[2] - s * k[0]},
				{t * k[2] * k[0] - s * k[1], t * k[2] * k[1] + s * k[0], c + t * k[2] * k[2]}};
	}

	private static double[][] vezes(double[][] a, double[][] b) {
		double[][] c = new double[3][3];
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				c[i][j] = a[i][0] * b[0][j] + a[i][1] * b[1][j] + a[i][2] * b[2][j];
			}
		}
		return c;
	}
}
