package com.devilsden.criaturas.genoma;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.criaturas.corpo.Ossos;
import com.devilsden.criaturas.genoma.Genoma.Broto;
import com.devilsden.criaturas.genoma.Genoma.Cabeca;
import com.devilsden.criaturas.genoma.Genoma.Direcao;
import com.devilsden.criaturas.genoma.Genoma.Plano;
import com.devilsden.criaturas.genoma.Genoma.Quebra;
import com.devilsden.criaturas.genoma.Genoma.Tumor;

import net.minecraft.nbt.CompoundTag;

import org.jetbrains.annotations.Nullable;

/**
 * O FENÓTIPO: o genoma (e a volta mudada) → as partes, as escalas e os ângulos de base do corpo (a V2, pacote 1, 20/11/2026; o pedido da V2,
 * 4.6). É DADO, conta pura no lado comum: quem desenha é o pacote 2 da V2 ({@code AplicaFenotipo}, no cliente) com a biblioteca de peças da V1
 * (o formato 1, o doc 21, 2.4) e as famílias de partes do lab ({@code lab/criaturas/partes_*.py}).
 * <p>
 * <b>As convenções</b> (as do ModelPart do jogo, conferidas no código do 1.20.1):
 * <ul>
 * <li>o espaço: x para a ESQUERDA da criatura, y para BAIXO, z para TRÁS (a frente em −z); os px do modelo (o pixel do jogador);</li>
 * <li>os graus somam ao {@code xRot}, {@code yRot} e {@code zRot} (a ordem Z, Y, X do {@code ModelPart}); com o osso em pé (os filhos
 * para cima, −y), o {@code xRot} positivo leva os filhos para a FRENTE e o {@code zRot} positivo para a ESQUERDA; com o braço pendurado (os
 * filhos para baixo, +y), o {@code xRot} positivo o leva para TRÁS e o {@code zRot} positivo para a DIREITA;</li>
 * <li>⚑ <b>a escala de um osso passa aos filhos</b> ({@code ModelPart.translateAndRotate} escala o PoseStack antes de desenhar os filhos:
 * {@code ModelPart.java:150-159}): por isso o fenótipo NUNCA pede a escala do osso. A grossura e o comprimento vêm como a escala dos CUBOS do
 * osso (em volta do pivô, na montagem da árvore do indivíduo) e como px;</li>
 * <li>o lugar de uma parte na superfície do osso: {@code aoLongo} de 0 (a base, o pivô) a 1 (a ponta) e {@code emVolta} de 0 a 1 (0 a frente,
 * 0,25 a esquerda, 0,5 trás, 0,75 a direita); o pacote 2 o converte pela caixa do osso.</li>
 * </ul>
 * <b>O que vem:</b> os {@link #ossos()} do trailer que mudam (o tronco, o pescoço, a cabeça, a mandíbula, as pernas, o broto do trailer); os
 * {@link #bracos()} (TODOS: o do trailer que dá para reaproveitar e o que a família monta, com o estado da volta); as {@link #partes()} das
 * famílias (os tumores, a espinha, a 2ª cabeça, as bocas, os brotos, os tocos, as placas da crosta, o vestígio, a massa da arrastada); a pele.
 * Os encaixes do trailer sem braço: {@link #semBraco()} (o {@code braco_<encaixe>_1} escondido). A forma dá só os 47 caroços: o braço
 * {@code c_e} é do fenótipo (visível ou não depois da forma).
 *
 * @param semente   a semente do genoma
 * @param forma     a letra da forma (os caroços da V1: {@code forma_a}, {@code forma_b}, {@code forma_c})
 * @param escala    o tamanho do desenho (× a escala 0,9375 do desenhista)
 * @param ossos     os ossos do trailer que mudam, na ordem (o nome → o ajuste)
 * @param bracos    os braços, na ordem dos encaixes
 * @param partes    as partes novas das famílias, com o nome único
 * @param textura   a textura (0 a 7; o pacote 2 usa o resto pelo número de texturas da V1)
 * @param preto     o preto, de 0 (o mais escuro) a 1
 * @param umidade   a umidade, de 0 a 1 (já com a crosta: a crosta seca)
 * @param crosta    a crosta seca, de 0 a 1 (a volta)
 * @param pescoco   os segmentos do pescoço (0 a 5; os ajustes dos 2 ossos do trailer valem para o comprimento: o pacote 2 refaz se quiser)
 * @param pescocoPx o comprimento do pescoço em px
 */
public record Fenotipo(long semente, char forma, float escala, Map<String, Ajuste> ossos, List<Braco> bracos, List<Parte> partes, int textura,
		float preto, float umidade, float crosta, int pescoco, float pescocoPx) {

	/** As famílias de partes (os arquivos {@code partes_<família>.py} do lab e os {@code .bbmodel} delas; o pacote 2). */
	public static final String TUMORES = "tumores";
	public static final String ESPINHA = "espinha";
	public static final String CABECAS = "cabecas";
	public static final String BOCAS = "bocas";
	public static final String BROTOS = "brotos";
	public static final String TOCOS = "tocos";
	public static final String CROSTA = "crosta";
	public static final String VESTIGIOS = "vestigios";
	public static final String MASSAS = "massas";
	public static final String BRACOS = "bracos";
	public static final List<String> FAMILIAS = List.of(TUMORES, ESPINHA, CABECAS, BOCAS, BROTOS, TOCOS, CROSTA, VESTIGIOS, MASSAS, BRACOS);

	/** A crosta de 100 dá 10 placas (uma a cada 10). */
	public static final int PLACAS_DA_CROSTA = 10;
	/** O broto de 100% mede 7 px (o do trailer, 6,4 px). */
	public static final float BROTO_PX = 7.0F;

	/** Os pivôs do pescoço no {@code corpo_trailer.bbmodel} (o Y do Blockbench, para cima): o pescoco_a 31, o pescoco_b 34, a cabeça 36. */
	static final float PESCOCO_A_ATE_B = 3.0F;
	static final float PESCOCO_B_ATE_CABECA = 2.0F;
	static final float PESCOCO_DO_TRAILER = PESCOCO_A_ATE_B + PESCOCO_B_ATE_CABECA;

	static final long SAL_FENOTIPO = 0xA1FA_0238L;
	static final long SAL_PLACAS = 0xA1FA_0239L;

	/**
	 * O ajuste de um osso do trailer.
	 *
	 * @param visivel  falso esconde o osso E os filhos ({@code ModelPart.visible})
	 * @param semCubos verdadeiro esconde só os cubos do osso, os filhos ficam ({@code ModelPart.skipDraw})
	 * @param rx       os graus somados ao xRot (idem ry, rz)
	 * @param cx       a escala dos CUBOS do osso em x, em volta do pivô (idem cy, cz); nunca a do osso, que passa aos filhos
	 * @param dx       os px somados ao pivô, nos eixos do pai (idem dy, dz)
	 */
	public record Ajuste(boolean visivel, boolean semCubos, float rx, float ry, float rz, float cx, float cy, float cz, float dx, float dy,
			float dz) {
		public static final Ajuste NADA = new Ajuste(true, false, 0, 0, 0, 1, 1, 1, 0, 0, 0);
		public static final Ajuste ESCONDIDO = new Ajuste(false, false, 0, 0, 0, 1, 1, 1, 0, 0, 0);

		Ajuste girado(float drx, float dry, float drz) {
			return new Ajuste(this.visivel, this.semCubos, this.rx + drx, this.ry + dry, this.rz + drz, this.cx, this.cy, this.cz, this.dx, this.dy,
					this.dz);
		}

		Ajuste cubos(float kx, float ky, float kz) {
			return new Ajuste(this.visivel, this.semCubos, this.rx, this.ry, this.rz, this.cx * kx, this.cy * ky, this.cz * kz, this.dx, this.dy,
					this.dz);
		}

		Ajuste deslocado(float ddx, float ddy, float ddz) {
			return new Ajuste(this.visivel, this.semCubos, this.rx, this.ry, this.rz, this.cx, this.cy, this.cz, this.dx + ddx, this.dy + ddy,
					this.dz + ddz);
		}

		Ajuste semOsCubos() {
			return new Ajuste(this.visivel, true, this.rx, this.ry, this.rz, this.cx, this.cy, this.cz, this.dx, this.dy, this.dz);
		}
	}

	/** O estado do braço (a volta). */
	public enum Estado {
		INTEIRO, TOCO, BROTO
	}

	/**
	 * Um segmento do braço.
	 *
	 * @param nome        {@code braco_<encaixe>_<n>} (n de 1 em diante)
	 * @param comprimento px, ao longo do osso (pendurado: +y)
	 * @param grossura    px (a largura e o fundo do segmento)
	 * @param rx          os graus de base (idem ry, rz): o 1º leva a abertura e a direção do encaixe, os outros o zigue-zague das juntas
	 */
	public record Segmento(String nome, float comprimento, float grossura, float rx, float ry, float rz) {
	}

	/** A mão: {@code mao_<encaixe>}, os dedos (2 a 8), o comprimento dos dedos (px), em leque, com unha, a grossura da palma (px). */
	public record Mao(String nome, int dedos, float comprimentoDosDedos, boolean leque, boolean unhas, float grossura) {
	}

	/**
	 * Um braço.
	 *
	 * @param encaixe     o encaixe
	 * @param ancora      o osso onde ele se prende
	 * @param aoLongo     o lugar do encaixe no osso (só informa nos encaixes do trailer, que têm o pivô no {@code .bbmodel})
	 * @param doTrailer   o braço do trailer serve (o encaixe é do trailer, os segmentos são os dele e o braço está inteiro): a cadeia do trailer
	 *                    com os cubos ajustados; senão a cadeia sai da árvore do indivíduo e a família {@value Fenotipo#BRACOS} monta outra com os
	 *                    MESMOS nomes
	 * @param apoio       toca o chão no passo (a V3)
	 * @param estado      inteiro, toco ou broto (a volta); no toco e no broto a cadeia não se desenha: a parte {@code toco_<encaixe>} ou
	 *                    {@code broto_<encaixe>} está nas {@link Fenotipo#partes()}
	 * @param crescimento o broto, de 0 a 1 (0 no inteiro e no toco)
	 */
	public record Braco(String encaixe, String ancora, float aoLongo, float emVolta, boolean doTrailer, boolean apoio, Estado estado,
			float crescimento, List<Segmento> segmentos, Mao mao) {
	}

	/**
	 * Uma parte nova de uma família.
	 *
	 * @param nome    o nome único na árvore do indivíduo
	 * @param familia a família ({@link Fenotipo#FAMILIAS})
	 * @param peca    a peça dentro da família
	 * @param ancora  o osso onde ela se prende
	 * @param tamanho a maior medida, em px
	 * @param giro    o giro em torno da normal da superfície, em graus
	 */
	public record Parte(String nome, String familia, String peca, String ancora, float aoLongo, float emVolta, float tamanho, float giro) {
	}

	/** O fenótipo do genoma sem marcas (a volta vazia). */
	public static Fenotipo de(Genoma g) {
		return de(g, null);
	}

	/** O fenótipo do genoma com a volta mudada (as marcas do formato 2; null é a vazia). */
	public static Fenotipo de(Genoma g, @Nullable CompoundTag volta) {
		CompoundTag v = volta != null ? volta : Marcas.voltaVazia();
		Genomas.Sorteio r = new Genomas.Sorteio(g.semente(), SAL_FENOTIPO);
		Map<String, Ajuste> ossos = new LinkedHashMap<>();
		List<Parte> partes = new ArrayList<>();

		// o tronco: a grossura (a massa) nos cubos do quadril e dos dois troncos
		for (String o : List.of(Ossos.QUADRIL, Ossos.TRONCO_A, Ossos.TRONCO_B)) {
			ossos.put(o, Ajuste.NADA.cubos(g.massa(), 1.0F, g.massa()));
		}
		// a quebra e a torção
		Quebra q = g.quebra();
		switch (q.onde()) {
			case CINTURA -> girar(ossos, Ossos.TRONCO_A, q.direcao(), q.quanto());
			case PEITO -> girar(ossos, Ossos.TRONCO_B, q.direcao(), q.quanto());
			case AS_DUAS -> {
				girar(ossos, Ossos.TRONCO_A, q.direcao(), 0.5F * q.quanto());
				girar(ossos, Ossos.TRONCO_B, q.direcao(), -0.9F * q.quanto());
			}
			case NENHUMA -> {
			}
		}
		String torce = q.onde() == Genoma.Onde.CINTURA ? Ossos.TRONCO_A : Ossos.TRONCO_B;
		ossos.put(torce, ossos.get(torce).girado(0.0F, q.torcao(), 0.0F));
		// as pernas: só o plano do trailer as tem
		if (g.plano() != Plano.TRAILER) {
			ossos.put("coxa_e", Ajuste.ESCONDIDO);
			ossos.put("coxa_d", Ajuste.ESCONDIDO);
		}
		// o broto fixo do trailer sai: os brotos são do genoma (as partes)
		ossos.put(Ossos.broto(1), Ajuste.ESCONDIDO);

		// a cabeça e o pescoço
		Cabeca c = g.cabeca();
		if (c.numero() == 0) {
			ossos.put(Ossos.PESCOCO_A, Ajuste.ESCONDIDO);
		} else {
			Ajuste a = Ajuste.NADA;
			Ajuste b = Ajuste.NADA;
			switch (c.lugar()) {
				case NO_PEITO -> {
					a = a.girado(100.0F, 0.0F, 0.0F);
					b = b.girado(20.0F, 0.0F, 0.0F);
				}
				case NAS_COSTAS -> {
					a = a.girado(-110.0F, 0.0F, 0.0F);
					b = b.girado(-20.0F, 0.0F, 0.0F);
				}
				case PENDURADA -> {
					a = a.girado(150.0F, 0.0F, 0.0F);
					b = b.girado(25.0F, 0.0F, 0.0F);
				}
				case EM_CIMA -> {
				}
			}
			// o comprimento: os cubos dos dois ossos do pescoço e os pivôs dos filhos (o y do jogo é para baixo: o pescoço cresce para −y)
			float k = c.pescocoPx() / PESCOCO_DO_TRAILER;
			Ajuste cabecaAjuste = Ajuste.NADA.girado(0.0F, 0.0F, c.giro());
			if (c.pescoco() == 0 || k < 0.05F) {
				a = a.semOsCubos();
				b = b.semOsCubos().deslocado(0.0F, PESCOCO_A_ATE_B, 0.0F);
				cabecaAjuste = cabecaAjuste.deslocado(0.0F, PESCOCO_B_ATE_CABECA, 0.0F);
			} else {
				a = a.cubos(1.0F, k, 1.0F);
				b = b.cubos(1.0F, k, 1.0F).deslocado(0.0F, -PESCOCO_A_ATE_B * (k - 1.0F), 0.0F);
				cabecaAjuste = cabecaAjuste.deslocado(0.0F, -PESCOCO_B_ATE_CABECA * (k - 1.0F), 0.0F);
			}
			ossos.put(Ossos.PESCOCO_A, a);
			ossos.put(Ossos.PESCOCO_B, b);
			ossos.put(Ossos.CABECA, cabecaAjuste);
			// a boca
			switch (g.boca().tipo()) {
				case PENDURADA -> ossos.put(Ossos.MANDIBULA, Ajuste.NADA.girado(g.boca().angulo(), 0.0F, 0.0F));
				case PARTIDA -> {
					ossos.put(Ossos.MANDIBULA, Ajuste.ESCONDIDO);
					float abre = r.entre(15.0F, 35.0F);
					partes.add(new Parte("mandibula_partida_e", BOCAS, "mandibula_partida_e", Ossos.CABECA, 0.05F, 0.10F, 3.5F, abre));
					partes.add(new Parte("mandibula_partida_d", BOCAS, "mandibula_partida_d", Ossos.CABECA, 0.05F, 0.90F, 3.5F, -abre));
				}
				case NO_PEITO, NENHUMA -> ossos.put(Ossos.MANDIBULA, Ajuste.ESCONDIDO);
			}
			// a 2ª cabeça (atrofiada), no alto do peito, do lado do gene
			if (c.numero() == 2) {
				float emVolta = switch (g.lado()) {
					case ESQUERDA -> 0.20F;
					case DIREITA -> 0.80F;
					default -> r.chance(0.5F) ? 0.20F : 0.80F;
				};
				partes.add(new Parte("cabeca_2", CABECAS, "cabeca_atrofiada", Ossos.TRONCO_B, 0.92F, emVolta, r.entre(3.3F, 4.5F),
						r.entre(-120.0F, 120.0F)));
			}
		}
		if (g.boca().tipo() == Genoma.TipoDeBoca.NO_PEITO) {
			partes.add(new Parte("boca_vertical", BOCAS, "boca_vertical", Ossos.TRONCO_B, 0.45F, 0.0F, r.entre(4.0F, 6.0F), 0.0F));
		}

		// os braços (a volta: o toco e o broto no lugar do braço)
		List<Braco> bracos = new ArrayList<>();
		for (Genoma.Braco gb : g.bracos()) {
			int i = Genoma.indiceDoEncaixe(gb.encaixe());
			byte m = Marcas.membro(v, i);
			Estado estado = m == Marcas.TOCO || m == Marcas.TOCO_NOVO ? Estado.TOCO : m == Marcas.BROTO ? Estado.BROTO : Estado.INTEIRO;
			float crescimento = estado == Estado.BROTO ? Marcas.cresce(v, i) / 100.0F : 0.0F;
			Braco b = braco(g, gb, estado, crescimento);
			bracos.add(b);
			float grossura = b.segmentos().get(0).grossura();
			if (estado == Estado.TOCO) {
				partes.add(new Parte("toco_" + gb.encaixe(), TOCOS, "toco", b.ancora(), b.aoLongo(), b.emVolta(), 1.6F * grossura + 1.0F,
						giroDe(g.semente(), i)));
			} else if (estado == Estado.BROTO) {
				partes.add(new Parte("broto_" + gb.encaixe(), BROTOS, "broto", b.ancora(), b.aoLongo(), b.emVolta(),
						Math.max(0.5F, BROTO_PX * crescimento), giroDe(g.semente(), i)));
			}
		}
		// os brotos do genoma (com o que cresceram) e os que nasceram nas voltas, nos encaixes sem braço
		for (int i = 0; i < Genoma.ENCAIXES.size(); i++) {
			String e = Genoma.ENCAIXES.get(i);
			if (g.temBraco(e)) {
				continue;
			}
			Broto broto = g.broto(e);
			byte m = Marcas.membro(v, i);
			float crescimento;
			if (m == Marcas.BROTO) {
				crescimento = Marcas.cresce(v, i) / 100.0F;
			} else if (broto != null) {
				crescimento = Marcas.crescimentoDoBroto(broto, Marcas.cresce(v, i));
			} else {
				continue;
			}
			partes.add(new Parte("broto_" + e, BROTOS, "broto", Genoma.ancora(e), lugarAoLongo(e), lugarEmVolta(e), Math.max(0.5F, BROTO_PX * crescimento),
					giroDe(g.semente(), i)));
		}

		// os tumores (os do braço perdido caem com ele)
		int n = 0;
		for (Tumor t : g.tumores()) {
			n++;
			float giro = r.entre(0.0F, 360.0F);
			if (!ossoPresente(t.osso(), bracos)) {
				continue;
			}
			partes.add(new Parte("tumor_" + n, TUMORES, "tumor_" + t.peca(), t.osso(), t.aoLongo(), t.emVolta(), t.tamanho(), giro));
		}
		// a espinha: as vértebras desalinhadas pelas costas dos dois troncos, os espinhos, as costelas
		int vertebras = g.espinha().vertebras();
		for (int k = 0; k < vertebras; k++) {
			float t = (k + 0.5F) / vertebras;
			String osso = t < 0.5F ? Ossos.TRONCO_A : Ossos.TRONCO_B;
			float aoLongo = t < 0.5F ? t * 2.0F : (t - 0.5F) * 2.0F;
			float emVolta = 0.5F + r.entre(-0.04F, 0.04F);
			partes.add(new Parte("vertebra_" + (k + 1), ESPINHA, "vertebra", osso, aoLongo, emVolta, r.entre(1.5F, 2.5F), r.entre(-20.0F, 20.0F)));
			if (g.espinha().espinhos() > 0.0F) {
				partes.add(new Parte("espinho_" + (k + 1), ESPINHA, "espinho", osso, aoLongo, emVolta,
						g.espinha().espinhos() * r.entre(0.8F, 1.2F), r.entre(-30.0F, 30.0F)));
			}
		}
		if (g.espinha().costelas()) {
			for (int k = 0; k < 3; k++) {
				float aoLongo = 0.3F + 0.2F * k;
				partes.add(new Parte("costela_" + (k + 1) + "_e", ESPINHA, "costela", Ossos.TRONCO_B, aoLongo, 0.32F, r.entre(3.0F, 5.0F), 0.0F));
				partes.add(new Parte("costela_" + (k + 1) + "_d", ESPINHA, "costela", Ossos.TRONCO_B, aoLongo, 0.68F, r.entre(3.0F, 5.0F), 0.0F));
			}
		}
		// o vestígio do hospedeiro (o do braço perdido passa ao tronco)
		if (g.vestigio().existe()) {
			Genoma.Vestigio ve = g.vestigio();
			String osso = ossoPresente(ve.osso(), bracos) ? ve.osso() : Ossos.TRONCO_A;
			float tamanho = switch (ve.tipo()) {
				case BOTA, CAPACETE -> 5.0F;
				case ALCA -> 6.0F;
				case NENHUM -> 0.0F;
			};
			partes.add(new Parte("vestigio", VESTIGIOS, ve.tipo().name().toLowerCase(java.util.Locale.ROOT), osso, ve.aoLongo(), ve.emVolta(), tamanho,
					ve.giro()));
		}
		// a arrastada: a metade de baixo é massa
		if (g.plano() == Plano.ARRASTADA) {
			partes.add(new Parte("massa_arrastada", MASSAS, "massa_arrastada", Ossos.QUADRIL, 0.2F, 0.5F, 9.0F * g.massa(), 0.0F));
		}
		// a crosta: a placa k sempre no mesmo lugar (as novas se somam às de antes)
		float crosta = Marcas.crosta(v) / 100.0F;
		int placas = Math.round(crosta * PLACAS_DA_CROSTA);
		for (int k = 1; k <= placas; k++) {
			Genomas.Sorteio p = new Genomas.Sorteio(g.semente() ^ k * Genomas.POR_ENCAIXE, SAL_PLACAS);
			int o = p.pesos(new int[] {35, 30, 20, c.numero() > 0 ? 15 : 0});
			String osso = switch (o) {
				case 0 -> Ossos.TRONCO_B;
				case 1 -> Ossos.TRONCO_A;
				case 2 -> Ossos.QUADRIL;
				default -> Ossos.CABECA;
			};
			partes.add(new Parte("crosta_" + k, CROSTA, "placa_" + p.ate(3), osso, p.entre(0.1F, 0.9F), p.unidade(), p.entre(2.0F, 5.0F),
					p.entre(0.0F, 360.0F)));
		}

		float umidade = g.pele().umidade() * (1.0F - 0.8F * crosta);
		return new Fenotipo(g.semente(), g.letraDaForma(), g.escala(), Collections.unmodifiableMap(ossos), List.copyOf(bracos), List.copyOf(partes),
				g.pele().textura(), g.pele().preto(), umidade, crosta, c.pescoco(), c.pescocoPx());
	}

	/** Os encaixes do TRAILER que não têm braço (o pacote 2 esconde o {@code braco_<encaixe>_1} deles). */
	public List<String> semBraco() {
		List<String> l = new ArrayList<>();
		for (String e : Ossos.ENCAIXES) {
			boolean tem = false;
			for (Braco b : this.bracos) {
				if (b.encaixe().equals(e)) {
					tem = true;
					break;
				}
			}
			if (!tem) {
				l.add(e);
			}
		}
		return l;
	}

	/** As partes de uma família. */
	public List<Parte> partes(String familia) {
		List<Parte> l = new ArrayList<>();
		for (Parte p : this.partes) {
			if (p.familia().equals(familia)) {
				l.add(p);
			}
		}
		return l;
	}

	// ---------------------------------------------------------------- as contas

	/** Gira o osso (em pé) para a direção da quebra: a frente é o xRot positivo, a esquerda o zRot positivo. */
	static void girar(Map<String, Ajuste> ossos, String osso, Direcao direcao, float graus) {
		Ajuste a = ossos.getOrDefault(osso, Ajuste.NADA);
		a = switch (direcao) {
			case FRENTE -> a.girado(graus, 0.0F, 0.0F);
			case TRAS -> a.girado(-graus, 0.0F, 0.0F);
			case LADO_ESQUERDO -> a.girado(0.0F, 0.0F, graus);
			case LADO_DIREITO -> a.girado(0.0F, 0.0F, -graus);
		};
		ossos.put(osso, a);
	}

	/**
	 * O braço do fenótipo: os segmentos (o comprimento afina 8% a cada um, com ±10% de cada um, somando o comprimento do genoma; a grossura
	 * afina 8%), a direção de base do encaixe (as costas altas para trás, o quadril para fora, a nuca para trás, o peito para a frente) somada à
	 * abertura, o zigue-zague das juntas (6 a 12°, alternado) e a mão.
	 */
	static Braco braco(Genoma g, Genoma.Braco gb, Estado estado, float crescimento) {
		String e = gb.encaixe();
		int i = Genoma.indiceDoEncaixe(e);
		Genomas.Sorteio r = new Genomas.Sorteio(g.semente() ^ (i + 1) * Genomas.POR_ENCAIXE, SAL_FENOTIPO);
		int n = gb.segmentos();
		float[] pesos = new float[n];
		float soma = 0.0F;
		for (int k = 0; k < n; k++) {
			pesos[k] = (float) StrictMath.pow(0.92, k) * r.entre(0.9F, 1.1F);
			soma += pesos[k];
		}
		float total = gb.comprimentoPx();
		float grossura = gb.grossura() * Genoma.referenciaDaGrossura(e);
		int lado = Genoma.ladoDoEncaixe(e);
		// a direção de base do encaixe (pendurado: o xRot positivo vai para trás, o zRot positivo para a direita)
		float baseX = switch (e.charAt(0)) {
			case 'd' -> 50.0F;
			case 'f' -> 60.0F;
			case 'g' -> -60.0F;
			default -> 0.0F;
		};
		float fora = e.charAt(0) == 'e' ? 40.0F : 0.0F;
		float rz = lado == 0 ? gb.aberturaLado() : -lado * (fora + gb.aberturaLado());
		List<Segmento> segmentos = new ArrayList<>();
		float g0 = grossura;
		int sinal = r.chance(0.5F) ? 1 : -1;
		for (int k = 0; k < n; k++) {
			float rx = k == 0 ? baseX - gb.aberturaFrente() : sinal * r.entre(6.0F, 12.0F);
			if (k > 0) {
				sinal = -sinal;
			}
			segmentos.add(new Segmento(Ossos.braco(e, k + 1), total * pesos[k] / soma, g0, rx, 0.0F, k == 0 ? rz : 0.0F));
			g0 *= 0.92F;
		}
		Genoma.Maos maos = g.maos();
		Mao mao = new Mao(Ossos.mao(e), gb.dedos(), maos.comprimentoDosDedos() * Genoma.referenciaDoComprimento(e) / 21.0F * r.entre(0.9F, 1.1F),
				maos.leque(), maos.unhas(), g0);
		boolean doTrailer = estado == Estado.INTEIRO && n == Genoma.segmentosDoTrailer(e);
		return new Braco(e, gb.ancora(), lugarAoLongo(e), lugarEmVolta(e), doTrailer, gb.apoio(), estado, crescimento, List.copyOf(segmentos), mao);
	}

	/** O lugar do encaixe ao longo do osso (os do trailer pelos pivôs do {@code .bbmodel}; os novos, PROPOSTA). */
	public static float lugarAoLongo(String encaixe) {
		return switch (encaixe) {
			case "a_e", "a_d", "b_e" -> 0.875F;
			case "b_d", "d_e", "d_d" -> 0.75F;
			case "c_d", "e_e", "e_d", "f" -> 0.5F;
			case "c_e" -> 0.625F;
			case "g" -> 0.45F;
			default -> throw new IllegalArgumentException("encaixe desconhecido: " + encaixe);
		};
	}

	/** O lugar do encaixe em volta do osso (0 a frente, 0,25 a esquerda, 0,5 trás, 0,75 a direita). */
	public static float lugarEmVolta(String encaixe) {
		return switch (encaixe) {
			case "a_e", "e_e" -> 0.25F;
			case "a_d", "e_d" -> 0.75F;
			case "b_e", "d_e" -> 0.375F;
			case "b_d", "d_d" -> 0.625F;
			case "c_d" -> 0.875F;
			case "c_e" -> 0.125F;
			case "f" -> 0.5F;
			case "g" -> 0.0F;
			default -> throw new IllegalArgumentException("encaixe desconhecido: " + encaixe);
		};
	}

	/** O osso ainda está no corpo? (o 1º segmento de um braço que virou toco ou broto não está) */
	static boolean ossoPresente(String osso, List<Braco> bracos) {
		if (!osso.startsWith("braco_")) {
			return true;
		}
		for (Braco b : bracos) {
			if (!b.segmentos().isEmpty() && b.segmentos().get(0).nome().equals(osso)) {
				return b.estado() == Estado.INTEIRO;
			}
		}
		return false;
	}

	static float giroDe(long semente, int i) {
		return Genomas.unidade(Genomas.mistura(semente ^ SAL_FENOTIPO ^ (i + 101L) * Genomas.DOURADO)) * 360.0F;
	}
}
