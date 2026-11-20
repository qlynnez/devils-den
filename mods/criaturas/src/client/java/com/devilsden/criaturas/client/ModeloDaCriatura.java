package com.devilsden.criaturas.client;

import java.util.Optional;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.corpo.Ossos;
import com.devilsden.criaturas.corpo.Pele;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.genoma.Marcas;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;

/**
 * O MODELO da criatura (a V1, pacote 2, 20/11/2026; a família V-c): a ÁRVORE POR INDIVÍDUO, montada da biblioteca de peças
 * ({@link BibliotecaDePecas}) pelo genoma e pela volta ({@code corpo.Receitas}), guardada pela semente ({@link CacheDeArvores}). O
 * {@link #root()} devolve a árvore da criatura da vez.
 * <p>
 * <b>O quadro</b> ({@link #setupAnim}), nesta ordem:
 * <ol>
 * <li>a árvore da criatura e o REINÍCIO de todas as partes: o PartPose (o esqueleto reto, com a forma do genoma e a edição do fenótipo
 * assadas), a escala 1 e o {@code visible} de base (quem a V2 escondeu no quadro anterior volta a aparecer sozinho); a pele da árvore e a pose
 * de partida do quadro;</li>
 * <li>o {@link AplicaFenotipo} (a V2): liga, desliga, move e escala as partes pelo genoma e pelas marcas;</li>
 * <li>o {@link AnimadorDaCriatura} (a V3): o rastejar e as ações;</li>
 * <li>a POSE DE PARTIDA, se o fenótipo e o animador não a trocaram ({@link #pose(String)}): a {@code pose_rastejar} da biblioteca, ou a
 * {@code pose_de_pe} com a marca {@code DE_PE}; como tudo do {@code KeyframeAnimations} SOMA (a posição, a rotação e a escala), aplicá-la
 * depois dá o mesmo que antes; ela só mexe nas partes da biblioteca (não nas que a edição pôs);</li>
 * <li>o NÍVEL DE DETALHE (o desenhista o escolhe pela distância): esconde as partes FINO e DETALHE, por último, sobre o que o fenótipo e o
 * animador mostraram.</li>
 * </ol>
 * <b>Para a V2 e a V3:</b> as partes pelo nome do contrato ({@link #parte(String)}, os nomes de {@link Ossos}); o
 * {@link #getAnyDescendantWithName} usa o mapa da árvore (o {@code KeyframeAnimations.animate(modelo, definicao, ms, 1, vetor)} acha os ossos
 * sem percorrer a árvore); {@link #aplicarEstado(String)} soma um estado de um quadro da biblioteca (as poses); {@link #pose(String)} troca a
 * pose de partida do quadro ({@code null}: nenhuma, o animador posou). Os nomes com {@code __} são as subpartes do nível de detalhe (os dedos e
 * os detalhes de cada osso, no lugar dele). A escala 0 nunca vai ao {@code PoseStack}: esconda pelo {@code visible}.
 * <p>
 * <b>A tinta</b> da 1ª passada (a pele quase preta do indivíduo) entra no {@link #renderToBuffer}; a 2ª passada é a {@link CamadaUmida}.
 */
public class ModeloDaCriatura extends HierarchicalModel<CriaturaDoVirus> {
	/** As poses de partida (os estados do corpo do trailer). */
	public static final String POSE_RASTEJAR = "pose_rastejar";
	public static final String POSE_DE_PE = "pose_de_pe";

	private ArvoreDaCriatura atual = CacheDeArvores.reserva();
	@Nullable
	private String poseDaVez;
	private int nivelDaVez;
	private Pele peleDaVez = Pele.NOMINAL;

	public ModeloDaCriatura() {
		super(RenderType::entityCutoutNoCull);
	}

	@Override
	public ModelPart root() {
		return this.atual.topo;
	}

	/** O osso pelo nome no mapa da árvore da vez (o "root" é a parte de cima), sem percorrer a árvore. */
	@Override
	public Optional<ModelPart> getAnyDescendantWithName(String nome) {
		return nome.equals("root") ? Optional.of(this.root()) : this.atual.parte(nome);
	}

	/** A parte pelo nome do contrato ({@link Ossos}), se existe na árvore da vez. */
	public Optional<ModelPart> parte(String nome) {
		return this.atual.parte(nome);
	}

	/** Os nomes das partes da árvore da vez. */
	public Set<String> partes() {
		return this.atual.nomes();
	}

	/** Os estados de um quadro que a árvore da vez conhece (as poses). */
	public Set<String> estados() {
		return this.atual.estados();
	}

	/** Soma um estado de um quadro da biblioteca às partes (falso se a árvore não o conhece). */
	public boolean aplicarEstado(String estado) {
		return this.atual.aplicar(estado);
	}

	/** Troca a pose de partida deste quadro (a V3, no animador); {@code null}: nenhuma. */
	public void pose(@Nullable String estado) {
		this.poseDaVez = estado;
	}

	/** A pose de partida deste quadro (até aqui). */
	@Nullable
	public String pose() {
		return this.poseDaVez;
	}

	/** O nível de detalhe do quadro (0 perto, 1 meia distância, 2 longe). */
	public int nivel() {
		return this.nivelDaVez;
	}

	void nivel(int nivel) {
		this.nivelDaVez = nivel;
	}

	/** A pele deste quadro (a da árvore; a V2 a troca no {@code AplicaFenotipo}, se quiser). */
	public Pele pele() {
		return this.peleDaVez;
	}

	public void pele(Pele pele) {
		this.peleDaVez = pele;
	}

	/** A pose de partida da criatura: de pé com a marca {@code DE_PE}; senão, rastejando. */
	public static String posePadrao(CriaturaDoVirus criatura) {
		return Marcas.tem(criatura.marcas(), Marcas.DE_PE) ? POSE_DE_PE : POSE_RASTEJAR;
	}

	@Override
	public void setupAnim(CriaturaDoVirus criatura, float passo, float quantoPasso, float idade, float cabecaYaw, float cabecaPitch) {
		this.atual = CacheDeArvores.de(criatura);
		this.atual.reiniciar();
		this.peleDaVez = this.atual.pele;
		this.poseDaVez = posePadrao(criatura);
		AplicaFenotipo.aplicar(this, criatura);
		AnimadorDaCriatura.animar(this, criatura, passo, quantoPasso, idade, cabecaYaw, cabecaPitch);
		if (this.poseDaVez != null) {
			this.atual.aplicar(this.poseDaVez);
		}
		this.atual.aplicarNivel(this.nivelDaVez);
	}

	/** A 1ª passada com a tinta do indivíduo (a pele é cinza: a cor sai daqui). */
	@Override
	public void renderToBuffer(PoseStack pose, VertexConsumer vertices, int luz, int sobreposicao, float r, float g, float b, float a) {
		Pele p = this.peleDaVez;
		this.root().render(pose, vertices, luz, sobreposicao, r * p.r(), g * p.g(), b * p.b(), a);
	}
}
