package com.devilsden.carros.client;

import com.devilsden.carros.DevilsDenCarros;
import com.devilsden.carros.Mecanismo;
import com.devilsden.carros.OrdemDasPassadas;
import com.devilsden.carros.PinturasDeAviao;
import com.devilsden.carros.Postura;
import com.devilsden.carros.TipoDeCarro;
import com.devilsden.carros.bloco.CarroBlockEntity;
import com.devilsden.nucleo.client.Desenho;
import com.devilsden.ruinas.client.GuardaDoQuadro;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Desenha o veículo inteiro a partir do bloco do meio. Até quatro passadas, com a mesma geometria:
 * 1. a PINTURA, tingida com a cor do carro (a textura é cinza; transparente onde não é pintura);
 * 2. a PINTURA 2, tingida com a cor 2 (o teto do ônibus, o baú do caminhão, a faixa da viatura), se o tipo tem;
 * 3. os DETALHES do vidro do carro (inteiro, trincado ou sem): vidro, pneu, aro, farol, grade, interior e os
 *    decalques das viaturas;
 * 4. a FERRUGEM (se tiver), por cima da pintura; nos aviões, a 4 (o destroço, o &lt;tipo&gt;_ferrugem_4.png) e a 5 (o queimado, o
 *    &lt;tipo&gt;_ferrugem_5.png: a fuligem com a regra dela) são camadas em tons de cinza, tingidas com a ferrugem pesada ou com a
 *    fuligem (PinturasDeAviao.tinta); a camada que falta cai na de baixo (PinturasDeAviao.camada).
 * A camada de cima ganha da de baixo só por vir DEPOIS, na mesma profundidade. ⛑ A G0b da Alpha (20/11/2026): com o Iris (mesmo sem shader),
 * a fila de desenho dele devolvia os tipos de um block entity na ordem INVERSA (a pintura por último, cobrindo a ferrugem, os faróis, as
 * linhas e a pintura 2); as passadas de cada veículo vão agora num GRUPO da fila do Iris, como as entidades (OrdemDasPassadas; sem o Iris,
 * nada muda; -Ddevilsden.semOrdemNoIris=true desliga).
 * Os acessórios (o giroflex, a escada, o baú da moto) aparecem pelo bit de cada um.
 * A pose (o rumo, a inclinação da rua, o assento e a rolagem: de rodas, na diagonal, de lado, capotado) é a
 * mesma conta da colisão (Postura); cada zona mostra a forma dela, a normal ou uma amassada (Amassado). A porta aberta gira na dobradiça (o porta-malas, o quanto o tipo pede:
 * TipoDeCarro.abertura) e a que falta some; deitado, a porta de baixo não abre e a de cima abre para o céu. A porta do
 * ônibus não gira: as duas folhas dela dobram para dentro (TipoDeCarro.portasDobraveis).
 * É desenhado mesmo fora da tela do bloco do meio (o veículo passa dos limites do bloco) e até 128 blocos.
 * Os trens e as máquinas (M4A1b): as peças do Mecanismo da ficha, sempre a partir da pose do arquivo (as partes são do
 * modelo, comuns a todos os veículos do tipo): os truques giram em volta do pivô e o que falta some (e os dois somem sem as
 * rodas); a porta que corre (TipoDeCarro.corre) anda para trás em vez de girar; o garfo sobe; a lança sobe e a garra gira o
 * contrário (fica de nível).
 * <p>
 * AS SEÇÕES DE AVIÃO (M4A2a, 08/10/2026; o plano do M4A2, 2.2): a distância do desenho conta do MEIO DO AVIÃO (o "grupo" da ficha),
 * até DISTANCIA_DO_AVIAO (256; os outros, 128): o avião aparece inteiro de uma vez (até onde os chunks estão carregados: o bloco com a
 * ficha só existe no cliente com o chunk; com o alcance padrão de 12 chunks, ~192 blocos: a crítica, 9). A GUARDA DO QUADRO das Ruínas
 * só nos aviões, atrás da chave (a crítica, 17; -Ddevilsden.semGuardaNosAvioes=true desliga): um desenho por quadro e só no campo de
 * visão; desde a G0 da Alpha (20/11/2026), uma vez por PASSADA (a sombra do Iris e a imagem são duas: a ContaDaGuarda das Ruínas). A
 * LUZ do meio do avião (LUZ_DO_GRUPO) fica desligada até a foto mostrar o degrau de luz entre as seções. O modelo em meia escala (as
 * asas, a deriva) é desenhado x2 (TipoDeCarro.escala); o vidro vem do grupo da ficha ("vidro_inteiro", "vidro_trincado"); as rodas de
 * cada trem ("rodas_*", "aros_*") seguem as rodas da ficha; os grupos "perto_*" somem a mais de DE_PERTO blocos; a pintura 2 é a
 * variante k da ficha (TipoDeCarro.variantePintura2; a 0 é sem a passada).
 */
public class CarroRenderer implements BlockEntityRenderer<CarroBlockEntity> {
	/** A distância do desenho dos aviões (do meio do avião) e a dos outros (do bloco do meio). */
	public static final int DISTANCIA_DO_AVIAO = 256;
	public static final int DISTANCIA = 128;
	/** Os grupos "perto_*" (o interior) só até esta distância (blocos). */
	public static final double DE_PERTO = 48;
	/** A guarda do quadro nos aviões (a crítica, 17: só no AVIAO nesta parte, atrás da chave). */
	public static final boolean GUARDA_NOS_AVIOES = !Boolean.getBoolean("devilsden.semGuardaNosAvioes");
	/** A luz do meio do avião em todas as seções (desligada: liga se a foto mostrar o degrau de luz). */
	public static final boolean LUZ_DO_GRUPO = Boolean.getBoolean("devilsden.luzDoGrupo");
	/**
	 * A ordem das passadas com o Iris (a G0b da Alpha, 20/11/2026): o grupo da fila de desenho dele em volta das passadas de cada veículo
	 * (OrdemDasPassadas). -Ddevilsden.semOrdemNoIris=true desliga: o desenho de antes (o "antes" da prova).
	 */
	public static final boolean ORDEM_NO_IRIS = !Boolean.getBoolean("devilsden.semOrdemNoIris");
	private static final OrdemDasPassadas ORDEM = new OrdemDasPassadas(ORDEM_NO_IRIS ? OrdemDasPassadas.GRUPO_DO_IRIS : null,
			CarroRenderer.class.getClassLoader());

	static {
		DevilsDenCarros.LOGGER.info("[{}] a ordem das passadas no Iris: {}", DevilsDenCarros.MOD_ID,
				ORDEM.ativa() ? "o grupo ligado (o Iris no jogo)" : ORDEM_NO_IRIS ? "nada a agrupar (sem o Iris)" : "desligada pela chave devilsden.semOrdemNoIris");
	}

	private final BlockEntityRenderDispatcher despachante;

	public CarroRenderer(BlockEntityRendererProvider.Context contexto) {
		this.despachante = contexto.getBlockEntityRenderDispatcher();
	}

	/** O meio do avião no mundo (a seção com o grupo), ou o meio do bloco. */
	private static Vec3 meio(CarroBlockEntity be) {
		float[] g = be.grupo();
		BlockPos p = be.getBlockPos();
		return g == null ? Vec3.atCenterOf(p) : new Vec3(p.getX() + g[0], p.getY() + g[1], p.getZ() + g[2]);
	}

	@Override
	public void render(CarroBlockEntity be, float parcial, PoseStack pose, MultiBufferSource buffers, int luz, int overlay) {
		ModeloDoCarro m = ModelosDosCarros.de(be.tipo());
		if (m == null) {
			return;
		}
		boolean aviao = be.tipo().aviao();
		if (aviao && GUARDA_NOS_AVIOES) {
			// a caixa no mundo: o bloco do meio ± o ALCANCE (toda a seção cabe nela: o raio de 10 m)
			BlockPos p = be.getBlockPos();
			int a = TipoDeCarro.ALCANCE;
			if (!GuardaDoQuadro.desenhar(be, new AABB(p.getX() - a, p.getY() - a, p.getZ() - a, p.getX() + a + 1, p.getY() + a + 1, p.getZ() + a + 1))) {
				return;
			}
		}
		if (aviao && LUZ_DO_GRUPO && be.getLevel() != null && be.grupo() != null) {
			Vec3 c = meio(be);
			luz = LevelRenderer.getLightColor(be.getLevel(), BlockPos.containing(c.x, c.y + 1, c.z));
		}
		pose.pushPose();
		pose.translate(be.dx(), be.dy(), be.dz());
		Postura.aplicar(be.tipo(), be.rumo(), be.inclinacao(), be.rolagem(), be.rodas(), be.amassado(), be.extras(), new Postura.Destino() {
			@Override
			public void mover(double x, double y, double z) {
				pose.translate(x, y, z);
			}

			@Override
			public void girarX(double graus) {
				pose.mulPose(Axis.XP.rotationDegrees((float) graus));
			}

			@Override
			public void girarY(double graus) {
				pose.mulPose(Axis.YP.rotationDegrees((float) graus));
			}

			@Override
			public void girarZ(double graus) {
				pose.mulPose(Axis.ZP.rotationDegrees((float) graus));
			}
		});
		int escala = be.tipo().escala;
		if (escala != 1) {
			// o modelo em meia escala (as asas, a deriva: a textura a um quarto), desenhado x2
			pose.scale(escala, escala, escala);
		}
		pose.scale(-1, -1, 1);
		// a forma de cada zona (a normal ou uma amassada): o modelo é um só, e cada carro mostra a dele
		m.amassar(be.amassado());
		for (int i = 0; i < m.extras.length; i++) {
			if (m.extras[i] != null) {
				m.extras[i].visible = (be.extras() >> i & 1) != 0;
			}
			if (m.extrasB9[i] != null) {
				m.extrasB9[i].visible = (be.extras() >> i & 1) != 0;
			}
		}
		for (ModelPart r : m.todasAsRodas) {
			r.visible = be.rodas() == 0;
		}
		for (ModelPart r : m.todosOsAros) {
			r.visible = be.rodas() == 1;
		}
		if (m.vidroInteiro != null) {
			m.vidroInteiro.visible = be.vidro() == 0;
		}
		if (m.vidroTrincado != null) {
			m.vidroTrincado.visible = be.vidro() == 1;
		}
		if (!m.deperto.isEmpty()) {
			Camera camera = this.despachante.camera;
			boolean perto = camera == null || Vec3.atCenterOf(be.getBlockPos()).closerThan(camera.getPosition(), DE_PERTO);
			for (ModelPart p : m.deperto) {
				p.visible = perto;
			}
		}
		if (m.portaEsquerda == null || m.portaDireita == null || m.portaMalas == null) {
			// o modelo sem as portas dos carros (o avião sem um dos grupos): o resto do desenho
			mecanismo(m, be, false, false);
			desenhar(m, be, pose, buffers, luz, overlay);
			pose.popPose();
			return;
		}
		m.portaEsquerda.visible = be.portaFaltando() != 0;
		m.portaDireita.visible = be.portaFaltando() != 1;
		// deitado (rolagem de 30 graus ou mais), a porta do lado de baixo não abre, e a de cima, de lado,
		// abre para o céu (passa da vertical); a rolagem positiva desce o lado direito
		float rol = be.rolagem();
		boolean direitaEmbaixo = rol >= 30 && rol < 150;
		boolean esquerdaEmbaixo = rol <= -30 && rol > -150;
		float abreDeLado = Math.abs(rol) >= 60 && Math.abs(rol) < 120 ? 1.9F : 1.1F;
		// ⛑ 06/10/2026 — com os sinais trocados, as portas abriam para dentro da cabine e sumiam: no modelo (X
		// invertido), a da esquerda abre girando para +Y, a da direita para -Y
		// o ônibus tem as duas portas do lado direito (a do grupo porta_esquerda é a do meio): as duas travam com a
		// direita embaixo
		boolean esquerdaTravada = be.tipo().portasADireita ? direitaEmbaixo : esquerdaEmbaixo;
		if (m.folhas != null) {
			// ⛑ 07/10/2026 — o dono: a porta do ônibus abria como a de um carro, "enquanto um ônibus normalmente abre para
			// dentro, em duas partes". A porta fica no vão e as duas folhas dobram para dentro (o sinal: TipoDeCarro.giroDaFolha)
			m.portaEsquerda.yRot = 0;
			m.portaDireita.yRot = 0;
			for (int porta = 0; porta < 2; porta++) {
				boolean abre = be.portaAberta() == porta && !(porta == 0 ? esquerdaTravada : direitaEmbaixo);
				for (int folha = 0; folha < 2; folha++) {
					m.folhas[porta][folha].yRot = abre ? TipoDeCarro.giroDaFolha(folha) : 0;
				}
			}
		} else {
			m.portaEsquerda.yRot = be.portaAberta() == 0 && !esquerdaTravada ? abreDeLado : 0;
			m.portaDireita.yRot = be.portaAberta() == 1 && !direitaEmbaixo ? -abreDeLado : 0;
		}
		// o porta-malas: sobe, levanta ou desce (em X); a porta de trás da ambulância e a do baú abrem de lado (em Y). ⛑ 22/11/2026 (a B5 dos
		// ajustes da Alpha): o quanto, pelos amassados (o teto pesado emperra a tampa do hatch: TipoDeCarro.aberturaDaTampa)
		float malas = be.portaAberta() == 2 && Math.abs(rol) < 30 ? be.tipo().aberturaDaTampa(be.amassado()) : 0;
		m.portaMalas.xRot = be.tipo().tampaDeLado ? 0 : malas;
		m.portaMalas.yRot = be.tipo().tampaDeLado ? malas : 0;
		mecanismo(m, be, esquerdaTravada, direitaEmbaixo);
		desenhar(m, be, pose, buffers, luz, overlay);
		pose.popPose();
	}

	/**
	 * As passadas do veículo dentro do grupo da fila do Iris (a G0b): aberto antes da 1ª e fechado depois da última, mesmo com erro. Sem o
	 * Iris, o abrir devolve nulo e nada muda.
	 */
	private static void desenhar(ModeloDoCarro m, CarroBlockEntity be, PoseStack pose, MultiBufferSource buffers, int luz, int overlay) {
		Object grupo = ORDEM.abrir(buffers, CarroRenderer::filaPrincipal);
		try {
			passadas(m, be, pose, buffers, luz, overlay);
		} finally {
			ORDEM.fechar(grupo);
		}
	}

	/** A fila principal do jogo (com o Iris, a dele durante o quadro): a que recebe os pedidos da função da rachadura do bloco quebrando. */
	private static Object filaPrincipal() {
		return Minecraft.getInstance().renderBuffers().bufferSource();
	}

	/** As passadas: a pintura, a pintura 2 (a da ficha, ou a variante k do avião), os detalhes do vidro e a ferrugem (a do avião, tingida). */
	private static void passadas(ModeloDoCarro m, CarroBlockEntity be, PoseStack pose, MultiBufferSource buffers, int luz, int overlay) {
		int cor = be.cor();
		float r = ((cor >> 16) & 255) / 255.0F;
		float g = ((cor >> 8) & 255) / 255.0F;
		float b = (cor & 255) / 255.0F;
		m.raiz.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(m.pintura)), luz, overlay, r, g, b, 1);
		net.minecraft.resources.ResourceLocation segunda = m.pintura2;
		if (m.pintura2Variantes != null) {
			int k = TipoDeCarro.variantePintura2(be.extras());
			segunda = k > 0 && k <= m.pintura2Variantes.length ? m.pintura2Variantes[k - 1] : null;
		}
		if (segunda != null) {
			// sem a cor 2 na ficha (a ficha antiga), um cinza claro: a face da pintura 2 nunca fica vazia
			int cor2 = be.cor2() >= 0 ? be.cor2() : 0xB0B2B0;
			m.raiz.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(segunda)), luz, overlay, ((cor2 >> 16) & 255) / 255.0F,
					((cor2 >> 8) & 255) / 255.0F, (cor2 & 255) / 255.0F, 1);
		}
		m.raiz.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(m.detalhes[Math.max(0, Math.min(2, be.vidro()))])), luz, overlay, 1, 1,
				1, 1);
		int ferrugem = be.ferrugem();
		int camada = PinturasDeAviao.camada(ferrugem, m.destroco != null, m.queimado != null);
		if (camada >= PinturasDeAviao.DESTROCO) {
			// o destroço e o queimado dos aviões (⛑ 08/10/2026, o desgaste refeito; a fuligem do queimado com a regra dela desde a
			// revisão): a camada 4 ou a 5, em tons de cinza, tingida com a ferrugem pesada ou com a fuligem (PinturasDeAviao.tinta: a da
			// ferrugem da ficha, então o queimado que caiu na 4 ainda sai sem laranja)
			int t = PinturasDeAviao.tinta(ferrugem);
			net.minecraft.resources.ResourceLocation qual = camada == PinturasDeAviao.QUEIMADO ? m.queimado : m.destroco;
			m.raiz.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(qual)), luz, overlay, ((t >> 16) & 255) / 255.0F,
					((t >> 8) & 255) / 255.0F, (t & 255) / 255.0F, 1);
		} else if (camada > 0) {
			m.raiz.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(m.ferrugem[camada - 1])), luz, overlay, 1, 1, 1, 1);
		}
	}

	/**
	 * As peças que se mexem dos trens e das máquinas (M4A1b). No modelo, o X e o Y são trocados: subir o garfo é o y do
	 * modelo descer; a lança sobe com o xRot do modelo negativo (lição o-modelo-invertido-inverte-a-rotacao). Os sentidos de
	 * cada número estão no Mecanismo (o giro positivo do truque leva a ponta da frente dele para a direita do veículo); o
	 * TrensTest confere a conta.
	 */
	private static void mecanismo(ModeloDoCarro m, CarroBlockEntity be, boolean esquerdaTravada, boolean direitaEmbaixo) {
		Mecanismo mec = be.mecanismo();
		for (int k = 0; k < 2; k++) {
			ModelPart t = m.truques[k];
			if (t != null) {
				t.resetPose();
				t.visible = !mec.solto(k) && be.rodas() != 2;
				t.yRot = (float) Math.toRadians(mec.giro(k));
				// a inclinação positiva sobe a ponta da frente (-z) do truque: no modelo (X e Y trocados), xRot negativo
				t.xRot = (float) -Math.toRadians(mec.inclina(k));
			}
		}
		int corre = be.tipo().corre;
		if (corre > 0 && m.portaEsquerda != null && m.portaDireita != null) {
			// a porta do vagão fechado não gira: corre para trás (+z, que o modelo não troca), o tanto da corrida
			m.portaEsquerda.resetPose();
			m.portaDireita.resetPose();
			if (be.portaAberta() == 0 && !esquerdaTravada) {
				m.portaEsquerda.z += corre * mec.corrida();
			}
			if (be.portaAberta() == 1 && !direitaEmbaixo) {
				m.portaDireita.z += corre * mec.corrida();
			}
		}
		if (m.garfo != null) {
			m.garfo.resetPose();
			m.garfo.y -= mec.garfo();
		}
		if (m.lanca != null) {
			float sobe = (float) Math.toRadians(mec.lanca());
			m.lanca.resetPose();
			m.lanca.xRot -= sobe;
			if (m.spreader != null) {
				m.spreader.resetPose();
				m.spreader.xRot += sobe;
			}
		}
		// a base 9 (a frente 3C, 31/10/2026; os sentidos no Mecanismo.Base9): o giro da casa e a articulação em yRot (+, como o truque), as
		// juntas, a torre e a caçamba basculada em xRot (-, como a lança), por cima da pose do arquivo; a peça que falta some
		Mecanismo.Base9 b9 = mec.base9();
		if (m.casa != null) {
			m.casa.resetPose();
			m.casa.yRot += (float) Math.toRadians(b9.giroCasa());
		}
		if (m.articulada != null) {
			m.articulada.resetPose();
			m.articulada.yRot += (float) Math.toRadians(b9.articulacao());
		}
		float[] juntas = {b9.lanca(), b9.braco(), b9.cacamba()};
		for (int k = 0; k < 3; k++) {
			if (m.juntas[k] != null) {
				m.juntas[k].resetPose();
				m.juntas[k].xRot -= (float) Math.toRadians(juntas[k]);
			}
		}
		if (m.torre != null) {
			m.torre.resetPose();
			m.torre.xRot -= (float) Math.toRadians(b9.torre());
		}
		if (m.basculante != null) {
			m.basculante.resetPose();
			m.basculante.xRot -= (float) Math.toRadians(b9.basculada());
		}
		// a extensão da escada (a frente 4C): cada lance corre um terço dela para a ponta da frente (-z, no espaço do de antes; o z o modelo não
		// troca), a partir da pose do arquivo
		for (ModelPart l : m.lances) {
			if (l != null) {
				l.resetPose();
				l.z -= b9.extensao() / 3.0F;
			}
		}
		for (int k = 0; k < m.faltas.length; k++) {
			if (m.faltas[k] != null) {
				m.faltas[k].visible = !b9.falta(k);
			}
		}
	}

	@Override
	public boolean shouldRenderOffScreen(CarroBlockEntity be) {
		return true;
	}

	/** A distância dos veículos vezes o fator do Desenho do núcleo (a R-A2 da Alpha; hoje 1,0: os 128 de sempre). */
	@Override
	public int getViewDistance() {
		return Desenho.distancia(Desenho.Tipo.VEICULO, DISTANCIA);
	}

	/**
	 * Desenhar? O avião conta do meio dele (o grupo da ficha), até DISTANCIA_DO_AVIAO; os outros, do meio do bloco, até DISTANCIA (o
	 * de antes). Desde a R-A2 da Alpha (19/11/2026), as duas distâncias vezes o fator do tipo no Desenho do núcleo (o AVIAO e o VEICULO; a G3
	 * escreve pelo degrau da qualidade gráfica; hoje 1,0: as distâncias de sempre). A exceção do raio não muda com o fator (é o tamanho do
	 * desenho, não a distância).
	 */
	@Override
	public boolean shouldRender(CarroBlockEntity be, Vec3 camera) {
		if (be.tipo().aviao() && be.grupo() != null) {
			return meio(be).closerThan(camera, Desenho.distancia(Desenho.Tipo.AVIAO, (double) DISTANCIA_DO_AVIAO));
		}
		// a exceção do raio (a base 9): a parte só de desenho que passa dos 10 m aparece de mais longe
		return Vec3.atCenterOf(be.getBlockPos()).closerThan(camera, Desenho.distancia(Desenho.Tipo.VEICULO, (double) DISTANCIA) + be.tipo().desenho / 16.0);
	}
}
