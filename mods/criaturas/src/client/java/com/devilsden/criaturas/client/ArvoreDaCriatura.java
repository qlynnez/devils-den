package com.devilsden.criaturas.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.devilsden.criaturas.corpo.LeitorDePecas;
import com.devilsden.criaturas.corpo.Montagem;
import com.devilsden.criaturas.corpo.Montagem.CuboDoPlano;
import com.devilsden.criaturas.corpo.Montagem.Nivel;
import com.devilsden.criaturas.corpo.Montagem.ParteDoPlano;
import com.devilsden.criaturas.corpo.Peca;
import com.devilsden.criaturas.corpo.Pele;
import com.devilsden.criaturas.corpo.Receita;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.core.Direction;

/**
 * A ÁRVORE de um indivíduo no jogo (a V1, pacote 2, 20/11/2026): o plano da {@link Montagem} em {@code ModelPart}, montado pelos construtores
 * públicos do jogo ({@code ModelPart.java:38} e {@code :207}: sem o {@code PartDefinition}, que troca em silêncio o filho de mesmo nome), mais
 * o que o desenho de cada quadro precisa sem percorrer a árvore:
 * <ul>
 * <li><b>o osso pelo nome</b> num mapa (o "cache do osso mora com a árvore": o {@code getAnyDescendantWithName} do jogo percorre a árvore
 * inteira para cada osso de cada animação, a cada quadro, {@code HierarchicalModel.java:37-41});</li>
 * <li><b>o reinício</b> de todas as partes (o {@code resetPose}, o visible de base e a escala fixa), num vetor;</li>
 * <li><b>os estados do quadro</b> (as poses da biblioteca) já resolvidos para as partes, com os valores do {@code KeyframeAnimations} (o
 * {@code posVec} troca o Y; o {@code degreeVec} em radianos; o {@code scaleVec} menos 1), somados direto nos campos, sem o
 * {@code Vector3f};</li>
 * <li><b>as partes do nível de detalhe</b>: as FINO somem no nível 1 e no 2; as DETALHE, no 2.</li>
 * </ul>
 * A árvore é de uma semente e uma volta ({@link CacheDeArvores}); duas criaturas com a mesma podem dividi-la, porque cada quadro reinicia
 * tudo antes de mexer.
 */
public final class ArvoreDaCriatura {
	/** A parte de cima, sem nome (a raiz da malha; o "root" do {@code KeyframeAnimations}). */
	final ModelPart topo;
	final Receita receita;
	/** A pele do indivíduo (os genes do fenótipo da V2: a base, a camada úmida, a tinta). */
	final Pele pele;
	/** As partes que a edição pôs (os braços novos, as partes das famílias): os estados do quadro da biblioteca não mexem nelas. */
	private final Set<String> daEdicao = new HashSet<>();
	private final Map<String, ModelPart> porNome;
	private final ModelPart[] todas;
	private final boolean[] visivelDeBase;
	private final float[][] escalaFixa;
	private final ModelPart[] finas;
	private final ModelPart[] detalhes;
	private final Map<String, Aplicacao> estados;
	/** Os vértices de UMA passada em cada nível de detalhe (4 por face desenhada). */
	final int[] vertices = new int[3];
	/** As caixas desenhadas em cada nível. */
	final int[] caixas = new int[3];
	final int partes;
	final int cubos;
	final int facesCortadas;
	/** A memória estimada pela conta dos objetos (bytes; {@code Montagem.Plano.memoriaEstimada}). */
	final long memoria;
	/** O nível de detalhe da vez (o desenhista o anda com a histerese; -1 antes do 1º quadro). */
	int nivel = -1;

	/** Um estado do quadro já resolvido: as partes e o que somar em cada uma. */
	private record Aplicacao(ModelPart[] partes, float[][] posicao, float[][] rotacao, float[][] escala) {
	}

	private ArvoreDaCriatura(Montagem.Plano plano, Pele pele) {
		this.receita = plano.receita();
		this.pele = pele;
		Map<String, List<ParteDoPlano>> filhos = new HashMap<>();
		List<ParteDoPlano> deCima = new ArrayList<>();
		for (ParteDoPlano p : plano.partes()) {
			if (!p.daBiblioteca()) {
				this.daEdicao.add(p.nome());
			}
			if (p.pai() == null) {
				deCima.add(p);
			} else {
				filhos.computeIfAbsent(p.pai(), k -> new ArrayList<>()).add(p);
			}
		}
		this.porNome = new HashMap<>();
		Map<String, ModelPart> topoFilhos = new LinkedHashMap<>();
		for (ParteDoPlano p : deCima) {
			topoFilhos.put(p.nome(), this.montar(p, filhos));
		}
		this.topo = new ModelPart(List.of(), topoFilhos);
		int n = this.porNome.size() + 1;
		this.todas = new ModelPart[n];
		this.visivelDeBase = new boolean[n];
		this.escalaFixa = new float[n][];
		this.todas[0] = this.topo;
		this.visivelDeBase[0] = true;
		List<ModelPart> finas = new ArrayList<>();
		List<ModelPart> detalhes = new ArrayList<>();
		int i = 1;
		for (ParteDoPlano p : plano.partes()) {
			ModelPart parte = this.porNome.get(p.nome());
			this.todas[i] = parte;
			this.visivelDeBase[i] = p.visivel();
			this.escalaFixa[i] = p.escala();
			if (p.nivel() == Nivel.FINO) {
				finas.add(parte);
			} else if (p.nivel() == Nivel.DETALHE) {
				detalhes.add(parte);
			}
			i++;
		}
		this.finas = finas.toArray(ModelPart[]::new);
		this.detalhes = detalhes.toArray(ModelPart[]::new);
		this.estados = new HashMap<>();
		for (Peca.Estado e : plano.estados().values()) {
			this.estados.put(e.nome(), this.resolver(e));
		}
		for (int nivel = 0; nivel < 3; nivel++) {
			this.vertices[nivel] = 4 * plano.faces(nivel);
			this.caixas[nivel] = plano.caixas(nivel);
		}
		this.partes = plano.partes().size();
		this.cubos = plano.cubos();
		this.facesCortadas = plano.facesCortadas();
		this.memoria = plano.memoriaEstimada();
	}

	/** Monta a árvore do plano (a conta pura da {@link Montagem}), com a pele do indivíduo. */
	public static ArvoreDaCriatura de(Montagem.Plano plano, Pele pele) {
		return new ArvoreDaCriatura(plano, pele);
	}

	private ModelPart montar(ParteDoPlano p, Map<String, List<ParteDoPlano>> filhos) {
		List<ModelPart.Cube> cubos = new ArrayList<>();
		for (CuboDoPlano c : p.cubos()) {
			Set<Direction> faces = c.faces();
			if (faces.isEmpty()) {
				continue;
			}
			cubos.add(new ModelPart.Cube(c.u(), c.v(), c.x(), c.y(), c.z(), c.w(), c.h(), c.d(), 0.0F, 0.0F, 0.0F, false, LeitorDePecas.TEXTURA,
					LeitorDePecas.TEXTURA, faces));
		}
		Map<String, ModelPart> deste = new LinkedHashMap<>();
		for (ParteDoPlano f : filhos.getOrDefault(p.nome(), List.of())) {
			deste.put(f.nome(), this.montar(f, filhos));
		}
		ModelPart parte = new ModelPart(List.copyOf(cubos), deste);
		PartPose pose = PartPose.offsetAndRotation(p.x(), p.y(), p.z(), p.xRot(), p.yRot(), p.zRot());
		parte.setInitialPose(pose);
		parte.loadPose(pose);
		parte.visible = p.visivel();
		this.porNome.put(p.nome(), parte);
		return parte;
	}

	private Aplicacao resolver(Peca.Estado e) {
		List<ModelPart> partes = new ArrayList<>();
		List<float[]> pos = new ArrayList<>();
		List<float[]> rot = new ArrayList<>();
		List<float[]> esc = new ArrayList<>();
		for (Map.Entry<String, Peca.Canais> c : e.porParte().entrySet()) {
			ModelPart parte = this.porNome.get(c.getKey());
			if (parte == null || this.daEdicao.contains(c.getKey())) {
				// a animação pula o osso que falta (KeyframeAnimations.java:19-21): o indivíduo sem aquela parte; e a pose do trailer não mexe
				// na parte que a edição pôs com o mesmo nome (o braço novo da V2: a V3 o anima)
				continue;
			}
			Peca.Canais k = c.getValue();
			partes.add(parte);
			pos.add(k.posicao() == null ? null : new float[] {k.posicao()[0], -k.posicao()[1], k.posicao()[2]});
			rot.add(k.rotacao() == null ? null
					: new float[] {(float) Math.toRadians(k.rotacao()[0]), (float) Math.toRadians(k.rotacao()[1]), (float) Math.toRadians(k.rotacao()[2])});
			esc.add(k.escala() == null ? null : new float[] {k.escala()[0] - 1.0F, k.escala()[1] - 1.0F, k.escala()[2] - 1.0F});
		}
		return new Aplicacao(partes.toArray(ModelPart[]::new), pos.toArray(float[][]::new), rot.toArray(float[][]::new), esc.toArray(float[][]::new));
	}

	/** A parte pelo nome (o mapa da árvore). */
	public Optional<ModelPart> parte(String nome) {
		return Optional.ofNullable(this.porNome.get(nome));
	}

	/** Os nomes das partes desta árvore (os ossos, os caroços, as partes das famílias e as subpartes {@code __} do desenho). */
	public Set<String> nomes() {
		return this.porNome.keySet();
	}

	/** Os estados do quadro que esta árvore conhece (as poses das peças da receita). */
	public Set<String> estados() {
		return this.estados.keySet();
	}

	/** O reinício do quadro: o PartPose, a escala 1 (ou a fixa) e o visible de base, em todas as partes. */
	void reiniciar() {
		for (int i = 0; i < this.todas.length; i++) {
			ModelPart p = this.todas[i];
			p.resetPose();
			p.visible = this.visivelDeBase[i];
			float[] e = this.escalaFixa[i];
			if (e != null) {
				p.xScale = e[0];
				p.yScale = e[1];
				p.zScale = e[2];
			}
		}
	}

	/** Soma um estado do quadro (uma pose) às partes; a escala que chega a 0 esconde a parte. Falso se a árvore não conhece o estado. */
	boolean aplicar(String nome) {
		Aplicacao a = this.estados.get(nome);
		if (a == null) {
			return false;
		}
		for (int i = 0; i < a.partes.length; i++) {
			ModelPart p = a.partes[i];
			float[] v = a.posicao[i];
			if (v != null) {
				p.x += v[0];
				p.y += v[1];
				p.z += v[2];
			}
			v = a.rotacao[i];
			if (v != null) {
				p.xRot += v[0];
				p.yRot += v[1];
				p.zRot += v[2];
			}
			v = a.escala[i];
			if (v != null) {
				p.xScale += v[0];
				p.yScale += v[1];
				p.zScale += v[2];
				if (Math.abs(p.xScale) < 1e-6F || Math.abs(p.yScale) < 1e-6F || Math.abs(p.zScale) < 1e-6F) {
					p.visible = false;
				}
			}
		}
		return true;
	}

	/** Esconde as partes do nível de detalhe (o último passo do quadro: vale sobre o fenótipo e o animador). */
	void aplicarNivel(int nivel) {
		if (nivel >= 1) {
			for (ModelPart p : this.finas) {
				p.visible = false;
			}
		}
		if (nivel >= 2) {
			for (ModelPart p : this.detalhes) {
				p.visible = false;
			}
		}
	}
}
