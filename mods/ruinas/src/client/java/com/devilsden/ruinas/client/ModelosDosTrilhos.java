package com.devilsden.ruinas.client;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.DevilsDenRuinas;
import com.devilsden.ruinas.bloco.CamadaInclinada;
import com.devilsden.ruinas.bloco.ParaChoque;
import com.devilsden.ruinas.bloco.Trilho;
import com.devilsden.ruinas.bloco.TrilhoNaCurva;
import com.devilsden.ruinas.bloco.TrilhoNaPassagem;
import com.devilsden.ruinas.bloco.TrilhoSolto;
import com.devilsden.ruinas.estrada.CantosDoLastro;
import com.devilsden.ruinas.estrada.FormasDoTrilho;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Caixa;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Lado;
import com.devilsden.ruinas.estrada.ModelosDoTrilho;
import com.devilsden.ruinas.estrada.ModelosDoTrilho.Chave;
import com.devilsden.ruinas.estrada.ModelosDoTrilho.Peso;
import com.mojang.datafixers.util.Either;
import com.mojang.math.Transformation;

import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockElementRotation;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.MultiVariant;
import net.minecraft.client.renderer.block.model.Variant;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Os modelos da ferrovia feitos em código (M4A1a), pelo fabric-model-loading-api-v1 da Fabric API 0.92.12 (conferido no
 * jar fonte, 1.0.4: ModelLoadingPlugin, BlockStateResolver, ModelResolver). O JSON não serve: o leitor dele só aceita os
 * giros de −45/−22,5/0/22,5/45 graus e coordenadas de −16 a 32 (BlockElement.Deserializer); o construtor do BlockElement
 * e o FaceBakery aceitam qualquer ângulo e qualquer posição. Sai um modelo de bloco comum (o mesmo caminho do JSON):
 * nada de FabricBakedModel, nada de Indium.
 *
 * - O ModelResolver responde pelos ids "devilsden_ruinas:block/ferrovia/..." (ModelosDoTrilho): cada um vira um BlockModel
 *   com as caixas de GeometriaDoTrilho, UV explícita em toda face (a automática leria fora do desenho, no atlas), o pai
 *   minecraft:block/block (as posições de item) e a oclusão de ambiente desligada (calculada no dono, ficaria errada
 *   sobre a coluna vizinha). Servem ao item do trilho (a reta plana) e aos blocos da passagem, do para-choque e do trilho
 *   solto, que o BlockStateResolver deles põe em cada estado num MultiVariant (o jogo assa cada id uma vez só). O
 *   TRILHO_SOLTO gira o modelo inteiro pelo rumo (o giro do Variant), com o sinal de GeometriaDoTrilho.
 * - A VIA CONTÍNUA (o ajuste do dono de 07/10/2026): o TRILHO e o TRILHO_NA_CURVA têm um modelo só por bloco
 *   ({@link ViaContinua}), que monta os quads de cada estado na primeira vez que ele aparece (e guarda): as caixas do
 *   GeometriaDoTrilho.doDono pelo nível e pela rampa, assadas pelo FaceBakery do jogo e depois inclinadas vértice a vértice
 *   (GeometriaDoTrilho.deformar: a subida pelo plano da via, a laje da dobra na meia-esquadria). São 1.920 estados de
 *   reta e 10.368 de curva desde o só o lastro (08/10/2026; antes, 1.280 e 6.912) e 15.808 chaves (12.032 com as variantes
 *   da reta, mais 3.776 só com o lastro): assar todas de uma vez seriam ~120 MB (a conta do
 *   GeometriaDoTrilhoTest.aContaDosModelos); assim, só os que estão no mundo. O TRILHO sorteia as variantes com peso pela
 *   posição (o podre, o que falta, a junta, o flambado), a mesma conta do WeightedBakedModel do jogo; o só o lastro (o
 *   estado so_lastro da reta, o dormente nenhum da curva) é a laje só, sem sorteio (ModelosDoTrilho.doDono). O cache dos
 *   quads: get, montar fora, putIfAbsent (as threads da montagem dos chunks não esperam umas pelas outras).
 * - A LUZ DA VIA (⛑ 07/10/2026, as fotos da divisa): sem a oclusão de ambiente, o jogo acende a face "rente" pela luz do
 *   vizinho, e chama de rente a face de lado paralela que fica além do lado do bloco (o lado da laje, as pontas dos
 *   dormentes) e, no dono de colisão cheia (nível 16 e 17), toda face paralela; na divisa o vizinho é opaco e a face saía
 *   preta. Toda face paralela da via que não olha para cima sai inclinada 1/128 px para dentro da caixa
 *   (GeometriaDoTrilho.inclinarParaALuz; para fora abria frestas nas arestas) e é acesa pela posição do dono.
 * - NENHUMA FACE DA VIA CONTÍNUA É ESCONDIDA PELO VIZINHO, e a garantia é estrutural: a ViaAssada.getQuads devolve os quads
 *   só na lista sem lado (o jogo esconde só os das listas de lado: ModelBlockRenderer.tesselateWithoutAO pergunta o
 *   Block.shouldRenderFace só para elas), e o FaceBakery nem lê a face de corte do BlockElementFace do assar. O
 *   LuzDaViaTest.oClienteNaoEscondeFaceDaVia lê este arquivo e reprova se a getQuads passar a devolver quads num lado.
 * - A BEIRA DA VIA (08/10/2026, o pendente das fotos finais do teste_m4n): o LASTRO_INCLINADO e o CASCALHO_INCLINADO têm um
 *   modelo só por bloco ({@link LastroInclinado}), que monta os quads de cada estado (o nível e o padrão dos cantos) pela conta
 *   pura CantosDoLastro.faces: o topo pelos 4 cantos e os 4 lados do pé à aresta de cima, os lados já inclinados pela luz da
 *   via. Sem a oclusão de ambiente (a face de cima acesa como a laje do dono: as camadas, com a do jogo, saíam mais escuras
 *   que ela) e nada nas listas de lado, como a via.
 */
public final class ModelosDosTrilhos implements ModelLoadingPlugin {
	private static final Map<Lado, Direction> DIRECAO = new EnumMap<>(Map.of(Lado.CIMA, Direction.UP, Lado.BAIXO, Direction.DOWN, Lado.NORTE,
			Direction.NORTH, Lado.SUL, Direction.SOUTH, Lado.OESTE, Direction.WEST, Lado.LESTE, Direction.EAST));
	private static final FaceBakery FACES = new FaceBakery();

	@Override
	public void onInitializeModelLoader(Context contexto) {
		contexto.resolveModel().register(c -> {
			ResourceLocation id = c.id();
			if (!id.getNamespace().equals(DevilsDenRuinas.MOD_ID) || !id.getPath().startsWith(ModelosDoTrilho.PASTA)) {
				return null;
			}
			Chave k = ModelosDoTrilho.ler(id.getPath().substring(ModelosDoTrilho.PASTA.length()));
			return k == null ? null : modelo(k);
		});
		ViaContinua reta = new ViaContinua(false);
		contexto.registerBlockStateResolver(BlocosRuinas.TRILHO, r -> {
			for (BlockState s : r.block().getStateDefinition().getPossibleStates()) {
				r.setModel(s, reta);
			}
		});
		ViaContinua curva = new ViaContinua(true);
		contexto.registerBlockStateResolver(BlocosRuinas.TRILHO_NA_CURVA, r -> {
			for (BlockState s : r.block().getStateDefinition().getPossibleStates()) {
				r.setModel(s, curva);
			}
		});
		for (Block b : List.of(BlocosRuinas.LASTRO_INCLINADO, BlocosRuinas.CASCALHO_INCLINADO)) {
			LastroInclinado m = new LastroInclinado(b == BlocosRuinas.CASCALHO_INCLINADO ? "cascalho" : "lastro");
			contexto.registerBlockStateResolver(b, r -> {
				for (BlockState s : r.block().getStateDefinition().getPossibleStates()) {
					r.setModel(s, m);
				}
			});
		}
		contexto.registerBlockStateResolver(BlocosRuinas.TRILHO_NA_PASSAGEM, r -> {
			for (BlockState s : r.block().getStateDefinition().getPossibleStates()) {
				r.setModel(s, um(Chave.passagem(s.getValue(TrilhoNaPassagem.FORMA), s.getValue(TrilhoNaPassagem.METADE),
						s.getValue(TrilhoNaPassagem.PISO).ordinal()), Transformation.identity()));
			}
		});
		contexto.registerBlockStateResolver(BlocosRuinas.PARA_CHOQUE, r -> {
			for (BlockState s : r.block().getStateDefinition().getPossibleStates()) {
				r.setModel(s, um(Chave.paraChoque(s.getValue(ParaChoque.RUMO), s.getValue(ParaChoque.ALTURA),
						s.getValue(Trilho.DORMENTE) == Trilho.Dormente.MADEIRA), Transformation.identity()));
			}
		});
		contexto.registerBlockStateResolver(BlocosRuinas.TRILHO_SOLTO, r -> {
			for (BlockState s : r.block().getStateDefinition().getPossibleStates()) {
				float giro = GeometriaDoTrilho.rumoDoTrilhoSolto(s.getValue(TrilhoSolto.RUMO));
				r.setModel(s, um(Chave.trilhoSolto(s.getValue(TrilhoSolto.POSE) == TrilhoSolto.Pose.ERGUIDO),
						new Transformation(new Matrix4f().rotationY((float) Math.toRadians(giro)))));
			}
		});
	}

	private static ResourceLocation id(Chave k) {
		return DevilsDenRuinas.id(ModelosDoTrilho.PASTA + k.caminho());
	}

	/** Um modelo só (sem sorteio), girado pelo 'giro' do modelo inteiro em volta do meio do bloco. */
	private static MultiVariant um(Chave k, Transformation giro) {
		return new MultiVariant(List.of(new Variant(id(k), giro, false, 1)));
	}

	/** O material (a textura no atlas dos blocos) do nome de textura do mod. */
	private static Material material(String textura) {
		return new Material(TextureAtlas.LOCATION_BLOCKS, DevilsDenRuinas.id("block/" + textura));
	}

	/**
	 * O modelo da chave pelo caminho do JSON (as caixas viram elementos, com as texturas do mod): o do item, a passagem, o
	 * para-choque e o trilho solto. A caixa inclinada sai plana aqui (só a reta plana do item chega neste caminho; o bloco
	 * usa a {@link ViaContinua}).
	 */
	static UnbakedModel modelo(Chave k) {
		List<BlockElement> elementos = new ArrayList<>();
		for (Caixa c : k.caixas()) {
			elementos.add(elemento(c));
		}
		Map<String, Either<Material, String>> texturas = new HashMap<>();
		k.texturas().forEach((nome, textura) -> texturas.put(nome, Either.left(material(textura))));
		return new BlockModel(new ResourceLocation("minecraft", "block/block"), elementos, texturas, false, null, ItemTransforms.NO_TRANSFORMS,
				List.of());
	}

	/** O giro do elemento da caixa: em volta de +y pelo meio da base (o sinal de GeometriaDoTrilho), ou em z (o erguido). */
	private static BlockElementRotation giro(Caixa c) {
		if (c.inclinacao() != 0) {
			float m = (float) c.comprimento() / 2;
			return new BlockElementRotation(new Vector3f(((float) c.cx() - m) / 16, (float) c.y0() / 16, (float) c.cz() / 16), Direction.Axis.Z,
					(float) c.inclinacao(), false);
		}
		if (!c.alinhada()) {
			return new BlockElementRotation(new Vector3f((float) c.cx() / 16, (float) c.y0() / 16, (float) c.cz() / 16), Direction.Axis.Y,
					c.anguloDoJogo(), false);
		}
		return null;
	}

	/** Os cantos de baixo e de cima da caixa ao longo de +x (antes do giro), em px. */
	private static Vector3f[] cantos(Caixa c) {
		float m = (float) c.comprimento() / 2, w = (float) c.largura() / 2;
		return new Vector3f[] {new Vector3f((float) c.cx() - m, (float) c.y0(), (float) c.cz() - w),
				new Vector3f((float) c.cx() + m, (float) (c.y0() + c.altura()), (float) c.cz() + w)};
	}

	/**
	 * A caixa vira um elemento ao longo de +x, girado em volta de +y pelo meio da base, pelo ângulo de
	 * GeometriaDoTrilho.anguloDoJogo (o único lugar do sinal). A inclinada (o trilho solto erguido) gira em volta de +z
	 * pela aresta de baixo da ponta de trás.
	 */
	static BlockElement elemento(Caixa c) {
		Vector3f[] k = cantos(c);
		Map<Direction, BlockElementFace> faces = new EnumMap<>(Direction.class);
		for (Lado l : Lado.values()) {
			float[] uv = GeometriaDoTrilho.uv(c, l);
			if (uv != null) {
				Direction d = DIRECAO.get(l);
				faces.put(d, new BlockElementFace(GeometriaDoTrilho.colada(c, l) ? d : null, -1, "#" + ModelosDoTrilho.texturaDa(c.peca()),
						new BlockFaceUV(uv, 0)));
			}
		}
		return new BlockElement(k[0], k[1], faces, giro(c), true);
	}

	/**
	 * Os quads da chave, inclinados (a via contínua): cada face de cada caixa assada pelo FaceBakery do jogo (a mesma UV, o
	 * mesmo giro dos elementos) e cada vértice levado por GeometriaDoTrilho.deformar; a direção da face é a do quad
	 * inclinado (FaceBakery.calculateFacing). Nenhuma face é escondida pelo vizinho (a laje e os dormentes passam para as
	 * colunas vizinhas): a face de corte do BlockElementFace é nula, mas quem garante é a ViaAssada.getQuads (os quads só
	 * na lista sem lado). A LUZ DA VIA (⛑ 07/10/2026): a face de lado paralela ao eixo dela sai inclinada 1/128 px para
	 * dentro da caixa (GeometriaDoTrilho.inclinarParaALuz), para o jogo a acender pela posição do dono e não pela coluna
	 * vizinha (opaca na divisa: a face saía preta).
	 */
	static List<BakedQuad> assar(Chave k, Function<String, TextureAtlasSprite> sprites, ResourceLocation nome) {
		List<BakedQuad> saida = new ArrayList<>();
		Map<String, String> texturas = k.texturas();
		for (Caixa c : k.caixas()) {
			Vector3f[] cantos = cantos(c);
			BlockElementRotation giro = giro(c);
			TextureAtlasSprite sprite = sprites.apply(texturas.get(ModelosDoTrilho.texturaDa(c.peca())));
			for (Lado l : Lado.values()) {
				float[] uv = GeometriaDoTrilho.uv(c, l);
				if (uv == null) {
					continue;
				}
				BlockElementFace face = new BlockElementFace(null, -1, "#" + ModelosDoTrilho.texturaDa(c.peca()), new BlockFaceUV(uv, 0));
				BakedQuad q = FACES.bakeQuad(new Vector3f(cantos[0]), new Vector3f(cantos[1]), face, sprite, DIRECAO.get(l), BlockModelRotation.X0_Y0, giro,
						true, nome);
				int[] v = q.getVertices().clone();
				double[][] p = new double[4][];
				for (int i = 0; i < 4; i++) {
					int j = i * 8;
					double x = 16 * Float.intBitsToFloat(v[j]), y = 16 * Float.intBitsToFloat(v[j + 1]), z = 16 * Float.intBitsToFloat(v[j + 2]);
					p[i] = c.plana() ? new double[] {x, y, z} : GeometriaDoTrilho.deformar(c, x, y, z);
				}
				gravar(v, p);
				Direction d = c.plana() ? q.getDirection() : FaceBakery.calculateFacing(v);
				if (GeometriaDoTrilho.inclinarParaALuz(p, d.getAxis().ordinal(), d.getAxisDirection().getStep())) {
					gravar(v, p);
				}
				saida.add(new BakedQuad(v, q.getTintIndex(), d, q.getSprite(), q.isShade()));
			}
		}
		return List.copyOf(saida);
	}

	/** Os vértices (px no bloco) de volta para os dados do quad (em bloco, float). A caixa plana sem inclinação volta igual. */
	private static void gravar(int[] v, double[][] p) {
		for (int i = 0; i < 4; i++) {
			int j = i * 8;
			v[j] = Float.floatToRawIntBits((float) (p[i][0] / 16));
			v[j + 1] = Float.floatToRawIntBits((float) (p[i][1] / 16));
			v[j + 2] = Float.floatToRawIntBits((float) (p[i][2] / 16));
		}
	}

	/**
	 * O modelo do TRILHO (a reta) ou do TRILHO_NA_CURVA na via contínua: um só para todos os estados do bloco. Assa uma vez
	 * (a {@link ViaAssada}, com as texturas), e ela monta os quads de cada estado quando ele aparece.
	 */
	static final class ViaContinua implements UnbakedModel {
		private final boolean curva;
		private ViaAssada assada;

		ViaContinua(boolean curva) {
			this.curva = curva;
		}

		@Override
		public Collection<ResourceLocation> getDependencies() {
			return List.of();
		}

		@Override
		public void resolveParents(Function<ResourceLocation, UnbakedModel> pais) {
		}

		@Override
		public synchronized BakedModel bake(ModelBaker baker, Function<Material, TextureAtlasSprite> sprites, ModelState estado, ResourceLocation nome) {
			if (this.assada == null) {
				Map<String, TextureAtlasSprite> s = new HashMap<>();
				for (String t : new String[] {"lastro", "dormente_madeira", "dormente_concreto", "trilho"}) {
					s.put(t, sprites.apply(material(t)));
				}
				this.assada = new ViaAssada(this.curva, s, nome);
			}
			return this.assada;
		}
	}

	/** Os quads de cada estado da via contínua, montados na primeira vez (as threads da montagem dos chunks dividem o mapa). */
	static final class ViaAssada implements BakedModel {
		private final boolean curva;
		private final Map<String, TextureAtlasSprite> sprites;
		private final ResourceLocation nome;
		private final Map<Chave, List<BakedQuad>> quads = new ConcurrentHashMap<>();

		ViaAssada(boolean curva, Map<String, TextureAtlasSprite> sprites, ResourceLocation nome) {
			this.curva = curva;
			this.sprites = sprites;
			this.nome = nome;
		}

		@Override
		public List<BakedQuad> getQuads(BlockState estado, Direction lado, RandomSource sorte) {
			// nada nas listas de lado, as únicas que o jogo esconde pelo vizinho: a laje e os dormentes passam para as colunas
			// vizinhas, e o vizinho cheio esconderia a face inteira (um buraco). O LuzDaViaTest.oClienteNaoEscondeFaceDaVia confere
			if (lado != null) {
				return List.of();
			}
			Chave k = this.chave(estado, sorte);
			// get, montar fora, putIfAbsent: o computeIfAbsent seguraria as outras threads da montagem dos chunks no mesmo
			// pedaço do mapa enquanto o FaceBakery monta os quads; duas montando a mesma chave ficam com a que entrou primeiro
			List<BakedQuad> q = this.quads.get(k);
			if (q == null) {
				List<BakedQuad> novos = assar(k, this.sprites::get, this.nome);
				q = this.quads.putIfAbsent(k, novos);
				if (q == null) {
					q = novos;
				}
			}
			return q;
		}

		/**
		 * A chave do estado (a forma, o nível, a rampa, os trilhos, os dormentes, o dormente) pela conta pura
		 * ModelosDoTrilho.doDono; na reta com os dormentes, a variante sorteada pela posição. O só o lastro (08/10/2026: o TRILHO
		 * de estado so_lastro, o TRILHO_NA_CURVA de dormente nenhum) é uma chave só, a laje.
		 */
		private Chave chave(BlockState estado, RandomSource sorte) {
			if (estado == null) {
				return Chave.trilho(this.curva ? FormasDoTrilho.PRIMEIRA_CORDA : 0, 16, 0, true, true, GeometriaDoTrilho.Variante.NORMAL);
			}
			List<Peso> v;
			if (this.curva) {
				int a = estado.getValue(TrilhoNaCurva.ALTURA);
				Trilho.Dormente d = estado.getValue(TrilhoNaCurva.DORMENTE);
				v = ModelosDoTrilho.doDono(FormasDoTrilho.global(estado.getValue(TrilhoNaCurva.FORMA)), GeometriaDoTrilho.nivelDaAltura(true, a),
						GeometriaDoTrilho.rampaDaAltura(true, a), true, d != Trilho.Dormente.NENHUM, d == Trilho.Dormente.MADEIRA);
			} else {
				int a = estado.getValue(Trilho.ALTURA);
				Trilho.Estado e = estado.getValue(Trilho.ESTADO);
				v = ModelosDoTrilho.doDono(estado.getValue(Trilho.RUMO).forma(), GeometriaDoTrilho.nivelDaAltura(false, a), GeometriaDoTrilho.rampaDaAltura(false, a),
						e == Trilho.Estado.INTEIRO, e != Trilho.Estado.SO_LASTRO, estado.getValue(Trilho.DORMENTE) == Trilho.Dormente.MADEIRA);
			}
			if (v.size() == 1) {
				// a curva e o só o lastro: sem sorteio
				return v.get(0).chave();
			}
			int total = 0;
			for (Peso p : v) {
				total += p.peso();
			}
			// a conta do WeightedBakedModel do jogo
			int r = Math.abs((int) sorte.nextLong()) % total;
			for (Peso p : v) {
				r -= p.peso();
				if (r < 0) {
					return p.chave();
				}
			}
			return v.get(0).chave();
		}

		@Override
		public boolean useAmbientOcclusion() {
			return false;
		}

		@Override
		public boolean isGui3d() {
			return true;
		}

		@Override
		public boolean usesBlockLight() {
			return true;
		}

		@Override
		public boolean isCustomRenderer() {
			return false;
		}

		@Override
		public TextureAtlasSprite getParticleIcon() {
			return this.sprites.get("lastro");
		}

		@Override
		public ItemTransforms getTransforms() {
			return ItemTransforms.NO_TRANSFORMS;
		}

		@Override
		public ItemOverrides getOverrides() {
			return ItemOverrides.EMPTY;
		}
	}

	/**
	 * O modelo do lastro (ou do cascalho) inclinado, a beira da via (08/10/2026): um só para todos os estados do bloco. Assa
	 * uma vez (o {@link LastroAssado}, com a textura), e ele monta os quads de cada estado quando ele aparece.
	 */
	static final class LastroInclinado implements UnbakedModel {
		private final String textura;
		private LastroAssado assado;

		LastroInclinado(String textura) {
			this.textura = textura;
		}

		@Override
		public Collection<ResourceLocation> getDependencies() {
			return List.of();
		}

		@Override
		public void resolveParents(Function<ResourceLocation, UnbakedModel> pais) {
		}

		@Override
		public synchronized BakedModel bake(ModelBaker baker, Function<Material, TextureAtlasSprite> sprites, ModelState estado, ResourceLocation nome) {
			if (this.assado == null) {
				this.assado = new LastroAssado(sprites.apply(material(this.textura)));
			}
			return this.assado;
		}
	}

	/**
	 * Os quads de cada estado do inclinado (o nível × o padrão dos cantos), montados na primeira vez pela conta pura
	 * CantosDoLastro.faces (a mesma que o BeiraDaViaTest confere): a posição, a UV na textura (com o encolhimento do FaceBakery,
	 * para a borda do atlas não vazar) e a direção (a de cima, pela conta do jogo: FaceBakery.calculateFacing).
	 */
	static final class LastroAssado implements BakedModel {
		private final TextureAtlasSprite sprite;
		private final Map<Integer, List<BakedQuad>> quads = new ConcurrentHashMap<>();

		LastroAssado(TextureAtlasSprite sprite) {
			this.sprite = sprite;
		}

		@Override
		public List<BakedQuad> getQuads(BlockState estado, Direction lado, RandomSource sorte) {
			// nada nas listas de lado, como a via: os lados sobem até a aresta de cima, e o vizinho cheio esconderia a face inteira
			if (lado != null) {
				return List.of();
			}
			int nivel = estado == null ? 16 : estado.getValue(CamadaInclinada.NIVEL);
			int cantos = estado == null ? 0 : estado.getValue(CamadaInclinada.CANTOS);
			int k = nivel * CantosDoLastro.PADROES + cantos;
			List<BakedQuad> q = this.quads.get(k);
			if (q == null) {
				List<BakedQuad> novos = this.montar(nivel, cantos);
				q = this.quads.putIfAbsent(k, novos);
				if (q == null) {
					q = novos;
				}
			}
			return q;
		}

		private List<BakedQuad> montar(int nivel, int cantos) {
			List<BakedQuad> saida = new ArrayList<>();
			float f = this.sprite.uvShrinkRatio();
			for (CantosDoLastro.Face face : CantosDoLastro.faces(nivel, cantos)) {
				double u0 = Double.MAX_VALUE, u1 = -Double.MAX_VALUE, v0 = Double.MAX_VALUE, v1 = -Double.MAX_VALUE;
				for (double[] uv : face.uv()) {
					u0 = Math.min(u0, uv[0]);
					u1 = Math.max(u1, uv[0]);
					v0 = Math.min(v0, uv[1]);
					v1 = Math.max(v1, uv[1]);
				}
				float uc = (float) (u0 + u1) / 2, vc = (float) (v0 + v1) / 2;
				int[] v = new int[32];
				for (int i = 0; i < 4; i++) {
					int j = i * 8;
					double[] p = face.v()[i];
					v[j] = Float.floatToRawIntBits((float) (p[0] / 16));
					v[j + 1] = Float.floatToRawIntBits((float) (p[1] / 16));
					v[j + 2] = Float.floatToRawIntBits((float) (p[2] / 16));
					v[j + 3] = -1;
					v[j + 4] = Float.floatToRawIntBits(this.sprite.getU(Mth.lerp(f, (float) face.uv()[i][0], uc)));
					v[j + 5] = Float.floatToRawIntBits(this.sprite.getV(Mth.lerp(f, (float) face.uv()[i][1], vc)));
				}
				Direction d = face.direcao() == CantosDoLastro.CIMA ? FaceBakery.calculateFacing(v) : Direction.from3DDataValue(face.direcao());
				saida.add(new BakedQuad(v, -1, d, this.sprite, true));
			}
			return List.copyOf(saida);
		}

		@Override
		public boolean useAmbientOcclusion() {
			return false;
		}

		@Override
		public boolean isGui3d() {
			return true;
		}

		@Override
		public boolean usesBlockLight() {
			return true;
		}

		@Override
		public boolean isCustomRenderer() {
			return false;
		}

		@Override
		public TextureAtlasSprite getParticleIcon() {
			return this.sprite;
		}

		@Override
		public ItemTransforms getTransforms() {
			return ItemTransforms.NO_TRANSFORMS;
		}

		@Override
		public ItemOverrides getOverrides() {
			return ItemOverrides.EMPTY;
		}
	}
}
