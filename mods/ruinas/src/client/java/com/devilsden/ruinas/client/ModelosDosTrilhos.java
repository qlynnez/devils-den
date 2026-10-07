package com.devilsden.ruinas.client;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.DevilsDenRuinas;
import com.devilsden.ruinas.bloco.ParaChoque;
import com.devilsden.ruinas.bloco.Trilho;
import com.devilsden.ruinas.bloco.TrilhoNaCurva;
import com.devilsden.ruinas.bloco.TrilhoNaPassagem;
import com.devilsden.ruinas.bloco.TrilhoSolto;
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
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockElementRotation;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.MultiVariant;
import net.minecraft.client.renderer.block.model.Variant;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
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
 *   sobre a coluna vizinha).
 * - O BlockStateResolver de cada bloco põe em cada estado um MultiVariant: o jogo assa cada id uma vez só (o cache do
 *   ModelBakery é por id e giro). O TRILHO sorteia as variantes com peso pela posição (o podre, o que falta, a junta, o
 *   flambado); o TRILHO_SOLTO gira o modelo inteiro pelo rumo (o giro do Variant), com o sinal de GeometriaDoTrilho.
 */
public final class ModelosDosTrilhos implements ModelLoadingPlugin {
	private static final Map<Lado, Direction> DIRECAO = new EnumMap<>(Map.of(Lado.CIMA, Direction.UP, Lado.BAIXO, Direction.DOWN, Lado.NORTE,
			Direction.NORTH, Lado.SUL, Direction.SOUTH, Lado.OESTE, Direction.WEST, Lado.LESTE, Direction.EAST));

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
		contexto.registerBlockStateResolver(BlocosRuinas.TRILHO, r -> {
			for (BlockState s : r.block().getStateDefinition().getPossibleStates()) {
				List<Variant> v = new ArrayList<>();
				for (Peso p : ModelosDoTrilho.variantes(s.getValue(Trilho.RUMO).forma(), s.getValue(Trilho.NIVEL),
						s.getValue(Trilho.ESTADO) == Trilho.Estado.INTEIRO, s.getValue(Trilho.DORMENTE) == Trilho.Dormente.MADEIRA)) {
					v.add(new Variant(id(p.chave()), Transformation.identity(), false, p.peso()));
				}
				r.setModel(s, new MultiVariant(v));
			}
		});
		contexto.registerBlockStateResolver(BlocosRuinas.TRILHO_NA_CURVA, r -> {
			for (BlockState s : r.block().getStateDefinition().getPossibleStates()) {
				r.setModel(s, um(Chave.trilho(FormasDoTrilho.global(s.getValue(TrilhoNaCurva.FORMA)), s.getValue(Trilho.NIVEL), true,
						s.getValue(Trilho.DORMENTE) == Trilho.Dormente.MADEIRA, GeometriaDoTrilho.Variante.NORMAL), Transformation.identity()));
			}
		});
		contexto.registerBlockStateResolver(BlocosRuinas.TRILHO_NA_PASSAGEM, r -> {
			for (BlockState s : r.block().getStateDefinition().getPossibleStates()) {
				r.setModel(s, um(Chave.passagem(s.getValue(TrilhoNaPassagem.FORMA), s.getValue(TrilhoNaPassagem.METADE),
						s.getValue(TrilhoNaPassagem.PISO).ordinal()), Transformation.identity()));
			}
		});
		contexto.registerBlockStateResolver(BlocosRuinas.PARA_CHOQUE, r -> {
			for (BlockState s : r.block().getStateDefinition().getPossibleStates()) {
				r.setModel(s, um(Chave.paraChoque(s.getValue(ParaChoque.RUMO), s.getValue(Trilho.NIVEL),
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

	/** O modelo da chave: as caixas viram elementos, com as texturas do mod. */
	static UnbakedModel modelo(Chave k) {
		List<BlockElement> elementos = new ArrayList<>();
		for (Caixa c : k.caixas()) {
			elementos.add(elemento(c));
		}
		Map<String, Either<Material, String>> texturas = new HashMap<>();
		k.texturas().forEach((nome, textura) -> texturas.put(nome, Either.left(new Material(TextureAtlas.LOCATION_BLOCKS,
				DevilsDenRuinas.id("block/" + textura)))));
		return new BlockModel(new ResourceLocation("minecraft", "block/block"), elementos, texturas, false, null, ItemTransforms.NO_TRANSFORMS,
				List.of());
	}

	/**
	 * A caixa vira um elemento ao longo de +x, girado em volta de +y pelo meio da base, pelo ângulo de
	 * GeometriaDoTrilho.anguloDoJogo (o único lugar do sinal). A inclinada (o trilho solto erguido) gira em volta de +z
	 * pela aresta de baixo da ponta de trás.
	 */
	static BlockElement elemento(Caixa c) {
		float m = (float) c.comprimento() / 2, w = (float) c.largura() / 2;
		Vector3f de = new Vector3f((float) c.cx() - m, (float) c.y0(), (float) c.cz() - w);
		Vector3f ate = new Vector3f((float) c.cx() + m, (float) (c.y0() + c.altura()), (float) c.cz() + w);
		BlockElementRotation giro = null;
		if (c.inclinacao() != 0) {
			giro = new BlockElementRotation(new Vector3f(de.x() / 16, de.y() / 16, (float) c.cz() / 16), Direction.Axis.Z, (float) c.inclinacao(),
					false);
		} else if (!c.alinhada()) {
			giro = new BlockElementRotation(new Vector3f((float) c.cx() / 16, (float) c.y0() / 16, (float) c.cz() / 16), Direction.Axis.Y,
					c.anguloDoJogo(), false);
		}
		Map<Direction, BlockElementFace> faces = new EnumMap<>(Direction.class);
		for (Lado l : Lado.values()) {
			float[] uv = GeometriaDoTrilho.uv(c, l);
			if (uv != null) {
				Direction d = DIRECAO.get(l);
				faces.put(d, new BlockElementFace(GeometriaDoTrilho.colada(c, l) ? d : null, -1, "#" + ModelosDoTrilho.texturaDa(c.peca()),
						new BlockFaceUV(uv, 0)));
			}
		}
		return new BlockElement(de, ate, faces, giro, true);
	}
}
