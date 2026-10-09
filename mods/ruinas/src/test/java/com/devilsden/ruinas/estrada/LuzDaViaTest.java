package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.bloco.Trilho;
import com.devilsden.ruinas.bloco.TrilhoNaCurva;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Caixa;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Lado;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Peca;
import com.devilsden.ruinas.estrada.ModelosDoTrilho.Chave;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A LUZ DA VIA (⛑ 07/10/2026, as fotos da divisa em docs/design/fotos/ajustes-m4a2/conferencia: conf_divisa.png e
 * zoom_divisa.png, um retângulo preto no lado da laje, o lado dos trilhos e as pontas dos dormentes pretos onde o dono troca
 * de bloco; os dormentes escuros à direita do zoom são o dormente podre, aceso normalmente: a textura). O modelo da via não
 * usa a oclusão de ambiente, e o jogo acende cada face com a luz de uma posição só: a do dono, ou a do vizinho para onde a
 * face olha, quando ela é "rente" (ModelBlockRenderer.calculateShape e renderModelFaceFlat do 1.20.1, portados aqui). Este
 * teste monta os quads de todas as chaves da via contínua como o cliente monta (o FaceBakery do jogo em float, conta por
 * conta, a subida de GeometriaDoTrilho.deformar e a inclinação de GeometriaDoTrilho.inclinarParaALuz) e confere: nenhuma
 * face que não olha para cima lê a luz de um vizinho, mesmo com a colisão cheia; a inclinação não se vê e não abre fresta
 * (para dentro da caixa); o cliente não esconde face da via; nenhuma olha para baixo; o dono deixa a luz do céu descer. E
 * reproduz o defeito sem a inclinação: falha se ela sair.
 */
class LuzDaViaTest {
	/** As direções na ordem do jogo (Direction.values(), o get3DDataValue). */
	private static final int PARA_BAIXO = 0, PARA_CIMA = 1, PARA_NORTE = 2, PARA_SUL = 3, PARA_OESTE = 4, PARA_LESTE = 5;
	private static final int[][] NORMAL = {{0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};
	/** O eixo (0 x, 1 y, 2 z) e o sentido de cada direção. */
	private static final int[] EIXO = {1, 1, 2, 2, 0, 0}, SENTIDO = {-1, 1, -1, 1, -1, 1};
	/**
	 * A ordem dos vértices de cada face (FaceInfo do 1.20.1): por vértice, se x, y e z são o máximo (1) ou o mínimo (0) da
	 * caixa.
	 */
	private static final int[][][] FACE_INFO = {
			{{0, 0, 1}, {0, 0, 0}, {1, 0, 0}, {1, 0, 1}},
			{{0, 1, 0}, {0, 1, 1}, {1, 1, 1}, {1, 1, 0}},
			{{1, 1, 0}, {1, 0, 0}, {0, 0, 0}, {0, 1, 0}},
			{{0, 1, 1}, {0, 0, 1}, {1, 0, 1}, {1, 1, 1}},
			{{0, 1, 0}, {0, 0, 0}, {0, 0, 1}, {0, 1, 1}},
			{{1, 1, 1}, {1, 0, 1}, {1, 0, 0}, {1, 1, 0}}};

	/** A direção (o índice acima) de cada lado da caixa, como o ModelosDosTrilhos.DIRECAO. */
	private static int direcao(Lado l) {
		return switch (l) {
			case BAIXO -> PARA_BAIXO;
			case CIMA -> PARA_CIMA;
			case NORTE -> PARA_NORTE;
			case SUL -> PARA_SUL;
			case OESTE -> PARA_OESTE;
			case LESTE -> PARA_LESTE;
		};
	}

	/** Um quad: os 4 vértices em bloco (float, como o jogo guarda) e a direção dele. */
	private record Quad(float[][] v, int direcao, boolean inclinado) {
	}

	/** FaceBakery.calculateFacing (1.20.1): a direção mais perto da normal dos vértices 0, 1 e 2. */
	private static int facing(float[][] v) {
		Vector3f a = new Vector3f(v[0][0], v[0][1], v[0][2]).sub(v[1][0], v[1][1], v[1][2]);
		Vector3f b = new Vector3f(v[2][0], v[2][1], v[2][2]).sub(v[1][0], v[1][1], v[1][2]);
		Vector3f n = new Vector3f(b).cross(a).normalize();
		if (!n.isFinite()) {
			return PARA_CIMA;
		}
		int melhor = -1;
		float maior = 0;
		for (int d = 0; d < 6; d++) {
			float g = n.dot(NORMAL[d][0], NORMAL[d][1], NORMAL[d][2]);
			if (g >= 0 && g > maior) {
				maior = g;
				melhor = d;
			}
		}
		return melhor < 0 ? PARA_CIMA : melhor;
	}

	/** FaceBakery.rotateVertexBy: o vértice girado pela matriz em volta da origem. */
	private static void girar(Vector3f v, Vector3f origem, Matrix4f m) {
		Vector4f r = m.transform(new Vector4f(v.x() - origem.x(), v.y() - origem.y(), v.z() - origem.z(), 1.0F));
		r.mul(new Vector4f(new Vector3f(1.0F, 1.0F, 1.0F), 1.0F));
		v.set(r.x() + origem.x(), r.y() + origem.y(), r.z() + origem.z());
	}

	/**
	 * A face da caixa como o FaceBakery.bakeQuad do 1.20.1 a assa, conta por conta em float (setupShape, FaceInfo, o giro
	 * do elemento do ModelosDosTrilhos.giro em volta de +y, o giro do modelo X0_Y0 em volta do meio do bloco, a direção, e o
	 * recalculateWinding da caixa sem giro). Devolve os vértices (bloco) e a direção.
	 */
	private static Quad doFaceBakery(Caixa c, Lado l) {
		assertEquals(0, c.inclinacao(), "a via não tem caixa inclinada (só o trilho solto)");
		float m = (float) c.comprimento() / 2, w = (float) c.largura() / 2;
		float[] min = {((float) c.cx() - m) / 16.0F, (float) c.y0() / 16.0F, ((float) c.cz() - w) / 16.0F};
		float[] max = {((float) c.cx() + m) / 16.0F, (float) (c.y0() + c.altura()) / 16.0F, ((float) c.cz() + w) / 16.0F};
		int d = direcao(l);
		boolean giro = !c.alinhada();
		Matrix4f doElemento = new Matrix4f()
				.rotation(new Quaternionf().rotationAxis(c.anguloDoJogo() * (float) (Math.PI / 180.0), new Vector3f(0.0F, 1.0F, 0.0F)));
		Vector3f origem = new Vector3f((float) c.cx() / 16, (float) c.y0() / 16, (float) c.cz() / 16);
		Matrix4f doModelo = new Matrix4f().rotate(new Quaternionf().rotateYXZ(0.0F, 0.0F, 0.0F));
		float[][] v = new float[4][];
		for (int i = 0; i < 4; i++) {
			int[] f = FACE_INFO[d][i];
			Vector3f p = new Vector3f(f[0] == 1 ? max[0] : min[0], f[1] == 1 ? max[1] : min[1], f[2] == 1 ? max[2] : min[2]);
			if (giro) {
				girar(p, origem, doElemento);
			}
			girar(p, new Vector3f(0.5F, 0.5F, 0.5F), doModelo);
			v[i] = new float[] {p.x(), p.y(), p.z()};
		}
		int direcao = facing(v);
		if (!giro) {
			// recalculateWinding: os vértices voltam aos extremos da caixa, na ordem da direção
			float[] lo = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE}, hi = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
			for (float[] p : v) {
				for (int e = 0; e < 3; e++) {
					lo[e] = Math.min(lo[e], p[e]);
					hi[e] = Math.max(hi[e], p[e]);
				}
			}
			for (int i = 0; i < 4; i++) {
				int[] f = FACE_INFO[direcao][i];
				v[i] = new float[] {f[0] == 1 ? hi[0] : lo[0], f[1] == 1 ? hi[1] : lo[1], f[2] == 1 ? hi[2] : lo[2]};
			}
		}
		return new Quad(v, direcao, false);
	}

	/**
	 * O quad como o cliente o monta (ModelosDosTrilhos.assar): o do FaceBakery, cada vértice pela subida da via
	 * (deformar, em px) e, se 'luz', a inclinação da luz da via. A direção é a do FaceBakery na caixa plana e a do quad
	 * inclinado pela via na outra.
	 */
	private static Quad comoOCliente(Caixa c, Lado l, boolean luz) {
		Quad q = doFaceBakery(c, l);
		double[][] p = new double[4][];
		float[][] v = new float[4][];
		for (int i = 0; i < 4; i++) {
			double x = 16 * q.v()[i][0], y = 16 * q.v()[i][1], z = 16 * q.v()[i][2];
			p[i] = c.plana() ? new double[] {x, y, z} : GeometriaDoTrilho.deformar(c, x, y, z);
			v[i] = new float[] {(float) (p[i][0] / 16), (float) (p[i][1] / 16), (float) (p[i][2] / 16)};
		}
		int d = c.plana() ? q.direcao() : facing(v);
		boolean inclinado = luz && GeometriaDoTrilho.inclinarParaALuz(p, EIXO[d], SENTIDO[d]);
		if (inclinado) {
			for (int i = 0; i < 4; i++) {
				v[i] = new float[] {(float) (p[i][0] / 16), (float) (p[i][1] / 16), (float) (p[i][2] / 16)};
			}
		}
		return new Quad(v, d, inclinado);
	}

	/**
	 * ModelBlockRenderer.calculateShape (1.20.1), o bit 0: a face é "rente" (o jogo a acende pela luz do vizinho para onde
	 * ela olha) quando é paralela ao eixo da direção (o mínimo e o máximo daquele eixo iguais, exato) e fica no lado do
	 * bloco ou além dele, ou quando a colisão do bloco é o cubo cheio ('cheio'), onde estiver.
	 */
	private static boolean rente(float[][] v, int direcao, boolean cheio) {
		float f = 32, g = 32, h = 32, i = -32, j = -32, k = -32;
		for (float[] p : v) {
			f = Math.min(f, p[0]);
			g = Math.min(g, p[1]);
			h = Math.min(h, p[2]);
			i = Math.max(i, p[0]);
			j = Math.max(j, p[1]);
			k = Math.max(k, p[2]);
		}
		return switch (direcao) {
			case PARA_BAIXO -> g == j && (g < 1.0E-4F || cheio);
			case PARA_CIMA -> g == j && (j > 0.9999F || cheio);
			case PARA_NORTE -> h == k && (h < 1.0E-4F || cheio);
			case PARA_SUL -> h == k && (k > 0.9999F || cheio);
			case PARA_OESTE -> f == i && (f < 1.0E-4F || cheio);
			default -> f == i && (i > 0.9999F || cheio);
		};
	}

	/** Quanto (px) a face se espalha ao longo do eixo dela: 0 na paralela exata. */
	private static double espessura(float[][] v, int eixo) {
		float min = Float.MAX_VALUE, max = -Float.MAX_VALUE;
		for (float[] p : v) {
			min = Math.min(min, p[eixo]);
			max = Math.max(max, p[eixo]);
		}
		return 16.0 * (max - min);
	}

	/** A colisão do dono é o cubo cheio? A caixa do lastro (Trilho.lastro) vai até min(16, nível) px. */
	private static boolean colisaoCheia(int nivel) {
		return Math.min(16, nivel) == 16;
	}

	/** As chaves da via contínua (o TRILHO e o TRILHO_NA_CURVA: retas, diagonais, cordas, dobras, todas as alturas e variantes). */
	private static List<Chave> daVia() {
		return ModelosDoTrilho.todas().stream().filter(k -> k.tipo() == ModelosDoTrilho.Tipo.TRILHO).toList();
	}

	/**
	 * A luz da via vem do dono: em toda chave da via contínua, nenhuma face que não olha para cima é rente, nem supondo a
	 * colisão cheia em todas (só o nível 16 e o 17 a têm): o jogo acende todas pela posição do dono, que nunca é opaca
	 * (GeometriaDoTrilhoTest.nenhumDonoEOpaco). As de cima, rentes ou não, leem o dono ou o bloco de cima (o ar da via).
	 * Sem a inclinação, o defeito das fotos volta: no nível 17 o lado da laje, as pontas dos dormentes e os lados dos
	 * trilhos leem a coluna vizinha (a camada cheia, opaca: aVizinhaDaDivisaEOpaca), e no 16 e no 17 (a colisão cheia) também
	 * os lados de dentro.
	 */
	@Test
	void aLuzDaViaVemDoDono() {
		long quads = 0, inclinados = 0, deLado = 0, antes = 0, antes17 = 0, lajeAntes17 = 0, dormenteAntes = 0, trilhoAntes = 0, antesSemCheia = 0;
		long quaseParalelas = 0, quadsDoLastro = 0, deLadoDoLastro = 0, lastroAntes17 = 0;
		double ruido = 0;
		for (Chave k : daVia()) {
			boolean cheia = colisaoCheia(k.nivel());
			for (Caixa c : k.caixas()) {
				for (Lado l : Lado.values()) {
					if (GeometriaDoTrilho.uv(c, l) == null) {
						continue;
					}
					Quad sem = comoOCliente(c, l, false), com = comoOCliente(c, l, true);
					assertEquals(sem.direcao(), com.direcao());
					quads++;
					inclinados += com.inclinado() ? 1 : 0;
					// o só o lastro (08/10/2026): a mesma regra, nas chaves do estado novo (a laje só)
					quadsDoLastro += k.dormentes() ? 0 : 1;
					if (!k.dormentes() && com.direcao() != PARA_CIMA) {
						deLadoDoLastro++;
						lastroAntes17 += k.nivel() == 17 && rente(sem.v(), sem.direcao(), cheia) ? 1 : 0;
					}
					if (com.direcao() == PARA_CIMA) {
						assertFalse(com.inclinado(), "a face de cima foi inclinada: " + k.caminho());
						continue;
					}
					deLado++;
					double espessura = espessura(sem.v(), EIXO[sem.direcao()]);
					if (espessura > 0 && espessura < GeometriaDoTrilho.INCLINACAO_DA_LUZ / 2) {
						quaseParalelas++;
						ruido = Math.max(ruido, espessura);
					}
					assertFalse(rente(com.v(), com.direcao(), true),
							"a face " + l + " da " + c.peca() + " de " + k.caminho() + " lê a luz do vizinho " + com.direcao());
					if (rente(sem.v(), sem.direcao(), cheia)) {
						antes++;
						antes17 += k.nivel() == 17 ? 1 : 0;
						lajeAntes17 += k.nivel() == 17 && c.peca() == Peca.LAJE && (l == Lado.NORTE || l == Lado.SUL) ? 1 : 0;
						dormenteAntes += c.peca() == Peca.DORMENTE || c.peca() == Peca.DORMENTE_PODRE ? 1 : 0;
						trilhoAntes += c.peca() == Peca.TRILHO ? 1 : 0;
						antesSemCheia += rente(sem.v(), sem.direcao(), false) ? 1 : 0;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a luz da via: %d quads de %d chaves, %d de lado (não olham para cima), %d inclinados (%d quase paralelas,"
				+ " com até %.1e px de espessura no eixo); sem a inclinação, %d liam a luz do vizinho (%d no nível 17, %d deles o lado da"
				+ " laje; %d de dormente, %d de trilho; %d mesmo sem a colisão cheia, por ficarem além do lado do bloco); agora 0. O só o lastro:"
				+ " %d quads, %d de lado; sem a inclinação, %d do nível 17 liam o vizinho; agora 0%n", quads, daVia().size(), deLado, inclinados,
				quaseParalelas, ruido, antes, antes17, lajeAntes17, dormenteAntes, trilhoAntes, antesSemCheia, quadsDoLastro, deLadoDoLastro, lastroAntes17);
		// o defeito das fotos, reproduzido sem a inclinação: o retângulo preto (o lado da laje no nível 17) e os dormentes
		assertTrue(lajeAntes17 > 0 && dormenteAntes > 0 && trilhoAntes > 0 && antesSemCheia > 0 && antes > antesSemCheia,
				antes + " " + lajeAntes17 + " " + dormenteAntes + " " + trilhoAntes + " " + antesSemCheia);
		assertTrue(inclinados > 0 && inclinados <= deLado);
		// o estado novo passa pela mesma conta (as chaves dele estão na via) e, sem a inclinação, teria o mesmo retângulo preto
		assertTrue(quadsDoLastro > 0 && deLadoDoLastro > 0 && lastroAntes17 > 0, quadsDoLastro + " " + deLadoDoLastro + " " + lastroAntes17);
	}

	/**
	 * A inclinação não se vê e não mexe na via: só as faces de lado paralelas, cada vértice anda no máximo INCLINACAO_DA_LUZ
	 * (1/128 px), só ao longo do eixo da face e para dentro da caixa (aInclinacaoNaoAbreFresta diz por quê); a face continua
	 * plana (os 4 vértices no mesmo plano) e com a mesma direção; as de cima (o topo da laje, dos dormentes e dos trilhos: a
	 * continuidade) ficam exatamente iguais.
	 */
	@Test
	void aInclinacaoNaoSeVe() {
		double maior = 0, foraDoPlano = 0;
		int conferidas = 0;
		for (Chave k : daVia()) {
			if (k.nivel() % 5 != 2) {
				continue; // os níveis 2, 7, 12 e 17: todas as formas, rampas e variantes, em menos tempo
			}
			for (Caixa c : k.caixas()) {
				for (Lado l : Lado.values()) {
					if (GeometriaDoTrilho.uv(c, l) == null) {
						continue;
					}
					Quad sem = comoOCliente(c, l, false), com = comoOCliente(c, l, true);
					int eixo = EIXO[com.direcao()];
					for (int i = 0; i < 4; i++) {
						for (int e = 0; e < 3; e++) {
							double d = 16.0 * (com.v()[i][e] - sem.v()[i][e]);
							if (e != eixo || !com.inclinado()) {
								assertEquals(0, d, 0, k.caminho() + " " + c.peca() + " " + l + ": o vértice " + i + " andou fora do eixo da face");
							} else {
								assertTrue(d * SENTIDO[com.direcao()] <= 0, "a face saiu da caixa (inclinada para fora): " + k.caminho());
								maior = Math.max(maior, Math.abs(d));
							}
						}
					}
					assertEquals(com.direcao(), facing(com.v()), "a direção mudou: " + k.caminho() + " " + c.peca() + " " + l);
					if (com.inclinado()) {
						// a torção que a inclinação acrescenta (o topo da laje da dobra já sai torcido da meia-esquadria, até 0,2 px,
						// e não é inclinado: olha para cima)
						foraDoPlano = Math.max(foraDoPlano, foraDoPlano(com.v()) - foraDoPlano(sem.v()));
					}
					conferidas++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a inclinação da luz: %d faces conferidas, o vértice anda até %.5f px, a face inclinada torce"
				+ " até %.1e px (o quarto vértice fora do plano dos outros três)%n", conferidas, maior, foraDoPlano);
		assertTrue(maior <= GeometriaDoTrilho.INCLINACAO_DA_LUZ + 1e-4 && maior >= GeometriaDoTrilho.INCLINACAO_DA_LUZ - 1e-4, "andou " + maior);
		assertTrue(foraDoPlano < 1e-4, "a face torceu " + foraDoPlano + " px");
	}

	/** A distância (px) do vértice 3 ao plano dos vértices 0, 1 e 2. */
	private static double foraDoPlano(float[][] v) {
		double[] a = new double[3], b = new double[3], c = new double[3];
		for (int e = 0; e < 3; e++) {
			a[e] = 16.0 * (v[1][e] - v[0][e]);
			b[e] = 16.0 * (v[2][e] - v[0][e]);
			c[e] = 16.0 * (v[3][e] - v[0][e]);
		}
		double nx = a[1] * b[2] - a[2] * b[1], ny = a[2] * b[0] - a[0] * b[2], nz = a[0] * b[1] - a[1] * b[0];
		double n = Math.sqrt(nx * nx + ny * ny + nz * nz);
		return n == 0 ? 0 : Math.abs(nx * c[0] + ny * c[1] + nz * c[2]) / n;
	}

	/**
	 * A inclinação não abre fresta (⛑ 08/10/2026, a revisão da luz da via). Os vértices 0 e 1 de toda face de lado são uma
	 * aresta vertical da caixa (FaceInfo do 1.20.1), e cada canto da caixa é o 0-1 de uma face só: a outra face daquela
	 * aresta (os vértices 2 e 3 dela) fica parada. A primeira versão levava a aresta para fora: a face movida se afastava da
	 * vizinha (uma fresta de δ/√2, vista de onde as duas aparecem) e do topo (uma cunha de 0 a δ), e o raio passava para
	 * dentro do dormente e do trilho (as faces de trás são cortadas, e eles não têm a de baixo): pontos que piscam nas
	 * arestas, de perto. Para dentro, a aresta afunda atrás da vizinha e debaixo do topo. Confere em cada caixa de toda chave:
	 * todo vértice movido fica dentro da caixa (entre o menor e o maior de cada eixo dos vértices dela sem a inclinação; para
	 * fora, reprova) e nenhum canto é movido por duas faces (a vizinha da aresta movida fica parada ali, cobrindo; mover a
	 * aresta de baixo, por exemplo, abriria o canto de baixo, e reprova).
	 */
	@Test
	void aInclinacaoNaoAbreFresta() {
		long caixas = 0, movidos = 0;
		double maisFina = Double.MAX_VALUE;
		for (Chave k : daVia()) {
			for (Caixa c : k.caixas()) {
				List<Quad> sem = new ArrayList<>(), com = new ArrayList<>();
				for (Lado l : Lado.values()) {
					if (GeometriaDoTrilho.uv(c, l) != null) {
						sem.add(comoOCliente(c, l, false));
						com.add(comoOCliente(c, l, true));
					}
				}
				// a caixa como o jogo a desenha sem a inclinação: o menor e o maior de cada eixo
				float[] lo = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE}, hi = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
				for (Quad q : sem) {
					for (float[] p : q.v()) {
						for (int e = 0; e < 3; e++) {
							lo[e] = Math.min(lo[e], p[e]);
							hi[e] = Math.max(hi[e], p[e]);
						}
					}
				}
				Map<String, Integer> cantos = new HashMap<>();
				for (int f = 0; f < com.size(); f++) {
					Quad q = com.get(f);
					if (!q.inclinado()) {
						continue;
					}
					int eixo = EIXO[q.direcao()];
					maisFina = Math.min(maisFina, 16.0 * (hi[eixo] - lo[eixo]));
					for (int i = 0; i < 4; i++) {
						float[] antes = sem.get(f).v()[i], depois = q.v()[i];
						if (Arrays.equals(antes, depois)) {
							continue;
						}
						movidos++;
						for (int e = 0; e < 3; e++) {
							assertTrue(depois[e] >= lo[e] && depois[e] <= hi[e], k.caminho() + " " + c.peca() + ": o vértice " + i
									+ " da face que olha para " + q.direcao() + " saiu da caixa no eixo " + e + " (a fresta na aresta)");
						}
						cantos.merge(Arrays.toString(antes), 1, Integer::sum);
					}
				}
				for (Map.Entry<String, Integer> canto : cantos.entrySet()) {
					assertEquals(1, canto.getValue(), k.caminho() + " " + c.peca() + ": o canto " + canto.getKey() + " movido por "
							+ canto.getValue() + " faces (o canto abre)");
				}
				caixas++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a inclinação para dentro: %d caixas, %d vértices movidos, todos dentro da caixa e cada"
				+ " canto por uma face só; a caixa inclinada mais fina tem %.2f px no eixo da face (a inclinação, %.4f px)%n", caixas,
				movidos, maisFina, GeometriaDoTrilho.INCLINACAO_DA_LUZ);
		assertTrue(movidos > 0 && maisFina > 2 * GeometriaDoTrilho.INCLINACAO_DA_LUZ, movidos + " " + maisFina);
	}

	/**
	 * Nenhuma caixa da via é "colada" nem tem a face de baixo. A colada (GeometriaDoTrilho.colada) é a face que o caminho do
	 * JSON (ModelosDosTrilhos.elemento: o item, a passagem, o para-choque) manda para a lista de lado, que o jogo esconde
	 * quando o vizinho a cobre. A via contínua não passa por ali (quem garante que o cliente não esconde face dela é a
	 * ViaAssada.getQuads: o oClienteNaoEscondeFaceDaVia); se voltasse a passar, nenhuma face da laje e dos dormentes, que
	 * passam para as colunas vizinhas, sumiria (o vizinho cheio esconderia a face inteira: um buraco). E nenhuma face olha
	 * para baixo (nenhuma leria a luz do chão debaixo do dono).
	 */
	@Test
	void nenhumaCaixaDaViaEColadaNemOlhaParaBaixo() {
		int caixas = 0;
		for (Chave k : daVia()) {
			for (Caixa c : k.caixas()) {
				for (Lado l : Lado.values()) {
					assertFalse(GeometriaDoTrilho.colada(c, l), k.caminho() + " " + c.peca() + " " + l);
				}
				assertNull(GeometriaDoTrilho.uv(c, Lado.BAIXO), k.caminho() + " " + c.peca());
				caixas++;
			}
		}
		assertTrue(caixas > 100000, "caixas " + caixas);
	}

	/** O cliente da via contínua (no conjunto client, que os testes não carregam: o teste lê o código). */
	private static final Path CLIENTE = Path.of("src/client/java/com/devilsden/ruinas/client/ModelosDosTrilhos.java");

	/**
	 * O cliente não esconde nenhuma face da via contínua, e a garantia é estrutural: o jogo só esconde pelo vizinho os quads
	 * das listas de lado (ModelBlockRenderer.tesselateWithoutAO e tesselateWithAO perguntam o Block.shouldRenderFace só para
	 * elas; a lista sem lado é sempre desenhada), e o FaceBakery não lê a face de corte do BlockElementFace (só a UV e a cor:
	 * conferido no código do 1.20.1 com lab/fonte_mc.py). A única porta é a ViaAssada.getQuads, que devolve a lista vazia
	 * para todo lado não nulo. O teste lê o código do cliente e reprova se essa primeira instrução mudar: a laje e os
	 * dormentes passam para as colunas vizinhas, e o vizinho cheio esconderia a face inteira (um buraco no lugar da face).
	 */
	@Test
	void oClienteNaoEscondeFaceDaVia() throws IOException {
		String fonte = Files.readString(CLIENTE, StandardCharsets.UTF_8).replace("\r\n", "\n");
		int via = fonte.indexOf("class ViaAssada");
		assertTrue(via >= 0, "a ViaAssada sumiu de " + CLIENTE);
		Matcher assinatura = Pattern.compile("public\\s+List<BakedQuad>\\s+getQuads\\(\\s*BlockState\\s+\\w+\\s*,\\s*Direction\\s+(\\w+)\\s*,[^)]*\\)\\s*\\{")
				.matcher(fonte);
		assertTrue(assinatura.find(via), "a ViaAssada.getQuads sumiu de " + CLIENTE);
		// a primeira instrução, depois dos comentários: o lado não nulo devolve a lista vazia
		Matcher vazia = Pattern.compile("(?:\\s*//[^\\n]*)*\\s*if\\s*\\(\\s*" + Pattern.quote(assinatura.group(1))
				+ "\\s*!=\\s*null\\s*\\)\\s*\\{\\s*return\\s+List\\.of\\(\\);\\s*\\}").matcher(fonte);
		vazia.region(assinatura.end(), fonte.length());
		assertTrue(vazia.lookingAt(), "a ViaAssada.getQuads não começa devolvendo a lista vazia para o lado não nulo: o jogo"
				+ " esconderia pelo vizinho os quads que ela pusesse numa lista de lado (a laje e os dormentes que passam do bloco)");
	}

	/**
	 * A posição do dono guarda a luz do ar: o jogo (Block.propagatesSkylightDown) segura a luz do céu no bloco cujo contorno
	 * é o bloco cheio, e o contorno do dono (GeometriaDoTrilho.topoDoContorno, a caixa do Trilho) dá 16 px em 8 estados (o
	 * nível 13 plano, o 12 com 1 px de rampa e o 11 com 2, na reta; os dois primeiros na curva). Ali a luz do dono seria 14 a
	 * céu aberto, e as faces da via (todas acesas por ela desde a inclinação) sairiam um tom mais escuras: por isso o Trilho e
	 * o TrilhoNaCurva deixam a luz descer sempre. A conta do cheio é a do jogo (Block.isShapeFullBlock). Este teste mede a
	 * razão (quais estados); quem reprova se a sobrescrita sair é o oDonoDeixaALuzDoCeuDescer.
	 */
	@Test
	void oContornoCheioSeguraALuzDoCeu() {
		int cheios = 0;
		for (boolean curva : new boolean[] {false, true}) {
			for (int a = 0; a < GeometriaDoTrilho.alturas(curva); a++) {
				int nivel = GeometriaDoTrilho.nivelDaAltura(curva, a), rampa = GeometriaDoTrilho.rampaDaAltura(curva, a);
				double topo = GeometriaDoTrilho.topoDoContorno(nivel, rampa);
				net.minecraft.world.phys.shapes.VoxelShape caixa = net.minecraft.world.phys.shapes.Shapes.box(0, 0, 0, 1, topo / 16.0, 1);
				boolean cheio = !net.minecraft.world.phys.shapes.Shapes.joinIsNotEmpty(net.minecraft.world.phys.shapes.Shapes.block(), caixa,
						net.minecraft.world.phys.shapes.BooleanOp.NOT_SAME);
				assertEquals(nivel + Math.abs(rampa) == 13, cheio, "nível " + nivel + ", rampa " + rampa);
				assertTrue(topo >= nivel + GeometriaDoTrilho.TOPO_DO_TRILHO || topo == 24);
				cheios += cheio ? 1 : 0;
			}
		}
		assertEquals(5 + 3, cheios);
	}

	/**
	 * O TRILHO e o TRILHO_NA_CURVA deixam a luz do céu descer sempre (a razão: oContornoCheioSeguraALuzDoCeu). Sem o jogo
	 * carregado, o teste não cria o bloco: confere por reflexão que as duas classes declaram a sobrescrita
	 * propagatesSkylightDown(BlockState, BlockGetter, BlockPos), sem inicializar a classe. Reprova se ela sair.
	 */
	@Test
	void oDonoDeixaALuzDoCeuDescer() {
		for (Class<?> dono : List.of(Trilho.class, TrilhoNaCurva.class)) {
			Method m = assertDoesNotThrow(() -> dono.getDeclaredMethod("propagatesSkylightDown", BlockState.class, BlockGetter.class, BlockPos.class),
					"o " + dono.getSimpleName() + " não sobrescreve o propagatesSkylightDown: o contorno de 16 px seguraria a luz do céu no dono");
			assertEquals(boolean.class, m.getReturnType());
			assertTrue(Modifier.isPublic(m.getModifiers()) && !Modifier.isAbstract(m.getModifiers()), dono.getSimpleName());
		}
	}

	/**
	 * Por que a divisa: a coluna vizinha da coroa (GeometriaDoTrilho.topoDaVizinha) só chega ao topo do bloco do dono, a
	 * camada cheia de 16 px (o bloco cheio: opaco, a luz 0 guardada nele), quando o dono tem o nível 17, o último antes de
	 * a via passar para o bloco de cima. Em todo outro nível a vizinha ao lado do dono é uma camada parcial ou o ar.
	 */
	@Test
	void aVizinhaDaDivisaEOpaca() {
		int cheias = 0;
		for (int s = -64; s <= 2000; s++) {
			int vizinha = GeometriaDoTrilho.topoDaVizinha(s) - 16 * GeometriaDoTrilho.linhaDoDono(s);
			boolean cheia = vizinha == 16;
			assertEquals(GeometriaDoTrilho.nivelDoDono(s) == 17, cheia, "o topo " + s + ": a vizinha em " + vizinha + " px do bloco do dono");
			assertTrue(vizinha >= 0 && vizinha <= 16);
			cheias += cheia ? 1 : 0;
		}
		assertTrue(cheias > 100);
	}
}
