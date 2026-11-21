package com.devilsden.criaturas.client;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.TreeMap;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.acoes.Acao;
import com.devilsden.criaturas.acoes.JeitoDasAcoes;
import com.devilsden.criaturas.acoes.LeitorDeAcoes;
import com.google.gson.JsonParser;

import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * As AÇÕES DA CRIATURA no jogo (a V3, 20/11/2026; o formato 1 das ações, o doc 21): todo {@code assets/devilsden_criaturas/acoes/*.json},
 * lido toda vez que o jogo carrega os recursos (o F3+T relê sem build), pelo {@link LeitorDeAcoes} (a conta pura), e montado com o
 * {@code AnimationDefinition.Builder}: um canal ROTATION ({@code degreeVec}) e um POSITION ({@code posVec}) por osso, os quadros-chave em
 * CATMULLROM. Nunca código gerado (o limite de 64 KB por método).
 * <p>
 * O {@code AnimationDefinition} sai SEM o laço: o {@link AnimadorDaCriatura} dá o tempo (a fase do passo no rastejar, a parte em laço do
 * tremor, a escala da semente). A ação {@code espelhavel} ganha a cópia espelhada ({@link Acao#espelhada()}). A recusada fica de fora e o log
 * diz o porquê em voz alta.
 */
public final class AcoesDaCriatura implements SimpleSynchronousResourceReloadListener {
	private static final String EXTENSAO = ".json";

	/**
	 * Uma ação pronta: a pura e a do jogo; a espelhada (ou null); e o FUNDO da parte do tremor, o dela e o da espelhada (ou null: a
	 * amplitude do tremor pela semente, {@code JeitoDasAcoes.media}).
	 */
	public record Pronta(Acao acao, AnimationDefinition definicao, @Nullable Acao espelho, @Nullable AnimationDefinition definicaoDoEspelho,
			@Nullable Acao media, @Nullable AnimationDefinition definicaoDaMedia, @Nullable Acao mediaDoEspelho,
			@Nullable AnimationDefinition definicaoDaMediaDoEspelho) {
		public AnimationDefinition definicao(boolean espelhada) {
			return espelhada && this.definicaoDoEspelho != null ? this.definicaoDoEspelho : this.definicao;
		}

		public Acao acao(boolean espelhada) {
			return espelhada && this.espelho != null ? this.espelho : this.acao;
		}

		@Nullable
		public Acao media(boolean espelhada) {
			return espelhada && this.espelho != null ? this.mediaDoEspelho : this.media;
		}

		@Nullable
		public AnimationDefinition definicaoDaMedia(boolean espelhada) {
			return espelhada && this.espelho != null ? this.definicaoDaMediaDoEspelho : this.definicaoDaMedia;
		}
	}

	private static volatile Map<String, Pronta> porNome = Map.of();
	private static volatile Map<String, List<Pronta>> porGatilho = Map.of();

	/** As ações lidas, pelo nome. */
	public static Map<String, Pronta> todas() {
		return porNome;
	}

	/** As ações de um gatilho ({@code andar}, {@code espera}, {@code evento:100}, {@code fase:EMERGINDO}, {@code marca:DE_PE}), na ordem do nome. */
	public static List<Pronta> por(String gatilho) {
		return porGatilho.getOrDefault(gatilho, List.of());
	}

	/** A 1ª ação do gatilho, ou null. */
	@Nullable
	public static Pronta primeira(String gatilho) {
		List<Pronta> l = por(gatilho);
		return l.isEmpty() ? null : l.get(0);
	}

	/** Alguma ação foi lida (sem nenhuma, o modelo fica na pose de partida da biblioteca). */
	public static boolean prontas() {
		return !porNome.isEmpty();
	}

	@Override
	public ResourceLocation getFabricId() {
		return DevilsDenCriaturas.id("acoes");
	}

	@Override
	public void onResourceManagerReload(ResourceManager recursos) {
		Map<String, Pronta> lidas = new TreeMap<>();
		int recusadas = 0;
		for (Map.Entry<ResourceLocation, Resource> e : recursos.listResources(LeitorDeAcoes.PASTA, id -> id.getPath().endsWith(EXTENSAO)).entrySet()) {
			ResourceLocation id = e.getKey();
			if (!id.getNamespace().equals(DevilsDenCriaturas.MOD_ID)) {
				continue;
			}
			String caminho = id.getPath();
			String arquivo = caminho.substring(caminho.lastIndexOf('/') + 1, caminho.length() - EXTENSAO.length());
			try (Reader leitor = e.getValue().openAsReader()) {
				Acao a = LeitorDeAcoes.ler(JsonParser.parseReader(leitor).getAsJsonObject(), arquivo);
				Acao esp = a.espelhavel() ? a.espelhada() : null;
				Acao m = JeitoDasAcoes.media(a);
				Acao me = esp == null ? null : JeitoDasAcoes.media(esp);
				Pronta p = new Pronta(a, montar(a), esp, esp == null ? null : montar(esp), m, m == null ? null : montar(m), me, me == null ? null : montar(me));
				if (lidas.putIfAbsent(a.nome(), p) != null) {
					throw new IllegalArgumentException("a ação " + a.nome() + " está em dois arquivos");
				}
			} catch (Exception ex) {
				recusadas++;
				DevilsDenCriaturas.LOGGER.error("[{}] a ação {} foi RECUSADA: {}", DevilsDenCriaturas.MOD_ID, id, ex.getMessage());
			}
		}
		Map<String, List<Pronta>> gat = new HashMap<>();
		for (Pronta p : lidas.values()) {
			for (String g : p.acao().gatilhos()) {
				gat.computeIfAbsent(g, k -> new ArrayList<>()).add(p);
			}
		}
		gat.replaceAll((k, v) -> List.copyOf(v));
		porNome = Map.copyOf(lidas);
		porGatilho = Map.copyOf(gat);
		// o contrato com a V2 (pacote 2, 20/11/2026): com as ações lidas, o animador posa a criatura inteira e a pose de partida do fenótipo
		// sai (a conta dela, o assento e o jeito dos braços soltos, o animador reaproveita sobre o rastejar dele)
		AplicaFenotipo.posaAPartida(primeira("andar") == null);
		StringJoiner quais = new StringJoiner(", ");
		for (Pronta p : lidas.values()) {
			quais.add(p.acao().nome() + " " + String.format(java.util.Locale.ROOT, "%.2f", p.acao().duracao()) + " s");
		}
		DevilsDenCriaturas.LOGGER.info("[{}] as ações da criatura: {} lidas ({}), {} recusadas", DevilsDenCriaturas.MOD_ID, lidas.size(), quais,
				recusadas);
	}

	/** O {@code AnimationDefinition} da ação (sem o laço: o animador dá o tempo). */
	static AnimationDefinition montar(Acao a) {
		AnimationDefinition.Builder b = AnimationDefinition.Builder.withLength(a.duracao());
		for (Map.Entry<String, Acao.Canais> e : a.ossos().entrySet()) {
			Acao.Canais c = e.getValue();
			if (c.rotacao() != null) {
				b.addAnimation(e.getKey(), new AnimationChannel(AnimationChannel.Targets.ROTATION, quadros(c.rotacao(), true)));
			}
			if (c.posicao() != null) {
				b.addAnimation(e.getKey(), new AnimationChannel(AnimationChannel.Targets.POSITION, quadros(c.posicao(), false)));
			}
		}
		return b.build();
	}

	private static Keyframe[] quadros(float[][] chaves, boolean rotacao) {
		Keyframe[] k = new Keyframe[chaves.length];
		for (int i = 0; i < chaves.length; i++) {
			float[] q = chaves[i];
			k[i] = new Keyframe(q[0], rotacao ? KeyframeAnimations.degreeVec(q[1], q[2], q[3]) : KeyframeAnimations.posVec(q[1], q[2], q[3]),
					AnimationChannel.Interpolations.CATMULLROM);
		}
		return k;
	}
}
