package com.devilsden.graficos.client;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.devilsden.graficos.Degrau;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.VideoSettingsScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * A TELA "QUALIDADE GRÁFICA" (a G3, 21/11/2026; o pedido do dono: "do mais realista ao mais básico", como um jogo da Steam): os 5 degraus em
 * botões grandes, o atual marcado ("Personalizado" se o jogador mexeu à mão), o FPS do momento, "Mais opções de vídeo..." (a tela do Sodium;
 * sem ele, a do jogo), "Ajustes finos do shader..." (a do Iris; sem ele, apagado) e "Concluído". O clique pede o degrau, a tela desenha
 * "Aplicando..." e o aplicar roda no tique seguinte (o Iris recompila: alguns segundos de tela parada). Aplica sem reiniciar.
 */
public class TelaQualidadeGrafica extends Screen {
	private static final int ALTURA_DO_DEGRAU = 32;
	private final Screen pai;
	private final Map<Degrau, Button> botoes = new EnumMap<>(Degrau.class);
	private EstadoAtual.Estado estado;
	private List<Component> avisos = List.of();
	private Degrau pendente;
	private int quadrosDesdeOPedido;

	public TelaQualidadeGrafica(Screen pai) {
		super(Component.translatable("devilsden_graficos.tela.titulo"));
		this.pai = pai;
	}

	@Override
	protected void init() {
		this.estado = EstadoAtual.ler(this.minecraft);
		this.botoes.clear();
		int largura = Math.min(this.width - 20, 5 * 84);
		int cada = (largura - 4 * 4) / 5;
		int x = (this.width - largura) / 2;
		int y = this.alturaDosDegraus();
		for (Degrau d : Degrau.values()) {
			Button b = Button.builder(this.rotulo(d), botao -> this.pedir(d)).bounds(x, y, cada, ALTURA_DO_DEGRAU).tooltip(Tooltip.create(descricao(d)))
					.build();
			this.botoes.put(d, this.addRenderableWidget(b));
			x += cada + 4;
		}
		int baixo = this.height - 28;
		Button video = Button.builder(Component.translatable("devilsden_graficos.tela.mais_video"), botao -> this.minecraft.setScreen(
				ModsDeFora.SODIUM ? PonteSodium.tela(this) : new VideoSettingsScreen(this, this.minecraft.options)))
				.bounds(this.width / 2 - 155, baixo - 24, 150, 20).build();
		this.addRenderableWidget(video);
		Button shader = Button.builder(Component.translatable("devilsden_graficos.tela.shader"), botao -> {
			if (ModsDeFora.IRIS) {
				this.minecraft.setScreen(PonteIris.tela(this));
			}
		}).bounds(this.width / 2 + 5, baixo - 24, 150, 20).build();
		if (!ModsDeFora.IRIS) {
			shader.active = false;
			shader.setTooltip(Tooltip.create(Component.translatable("devilsden_graficos.tela.shader.sem_iris")));
		}
		this.addRenderableWidget(shader);
		this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, botao -> this.onClose()).bounds(this.width / 2 - 100, baixo, 200, 20).build());
	}

	private int alturaDosDegraus() {
		return Math.max(48, this.height / 4);
	}

	/** O nome do degrau; o atual com as marcas e em amarelo. */
	private Component rotulo(Degrau d) {
		boolean atual = this.estado.guardado().isPresent() && this.estado.guardado().get() == d && !this.estado.personalizado();
		MutableComponent nome = Component.translatable(d.chave());
		return atual ? Component.literal("» ").append(nome).append(" «").withStyle(ChatFormatting.YELLOW) : nome;
	}

	/** A dica do degrau: o que ele liga, a distância; o Ultra com o aviso. */
	static Component descricao(Degrau d) {
		MutableComponent c = Component.translatable(d.chave() + ".desc").append(" ")
				.append(Component.translatable("devilsden_graficos.tela.distancia", d.chunks));
		if (d.pedePlacaForte()) {
			c.append("\n").append(Component.translatable("devilsden_graficos.degrau.ultra.aviso").withStyle(ChatFormatting.GOLD));
		}
		return c;
	}

	private void pedir(Degrau d) {
		if (this.pendente == null) {
			this.pendente = d;
			this.quadrosDesdeOPedido = 0;
		}
	}

	@Override
	public void tick() {
		if (this.pendente != null && this.quadrosDesdeOPedido >= 2) {
			Degrau d = this.pendente;
			this.pendente = null;
			this.avisos = AplicaDegrau.aplicar(this.minecraft, d, "a tela").avisos();
			this.rebuildWidgets();
		}
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float parcial) {
		this.renderBackground(g);
		super.render(g, mouseX, mouseY, parcial);
		g.drawCenteredString(this.font, this.title, this.width / 2, 12, 0xFFFFFF);
		Component agora = this.estado.guardado().isEmpty() ? Component.translatable("devilsden_graficos.tela.nenhum")
				: this.estado.personalizado() ? Component.translatable("devilsden_graficos.tela.personalizado", Component.translatable(this.estado.guardado().get().chave()))
						: Component.translatable(this.estado.guardado().get().chave());
		g.drawCenteredString(this.font, Component.translatable("devilsden_graficos.tela.agora", agora).append("  ·  ")
				.append(Component.translatable("devilsden_graficos.tela.fps", this.minecraft.getFps())), this.width / 2, 26, 0xC0C0C0);
		Degrau mostrado = null;
		for (Map.Entry<Degrau, Button> e : this.botoes.entrySet()) {
			if (e.getValue().isHoveredOrFocused()) {
				mostrado = e.getKey();
			}
		}
		if (mostrado == null && this.estado.guardado().isPresent()) {
			mostrado = this.estado.guardado().get();
		}
		int y = this.alturaDosDegraus() + ALTURA_DO_DEGRAU + 10;
		if (mostrado != null) {
			MultiLineLabel texto = MultiLineLabel.create(this.font, descricao(mostrado), Math.min(this.width - 40, 400));
			y = texto.renderCentered(g, this.width / 2, y) + 4;
		}
		g.drawCenteredString(this.font, Component.translatable("devilsden_graficos.tela.noite"), this.width / 2, y + 4, 0x909090);
		y += 18;
		List<Component> linhas = new ArrayList<>(this.avisos);
		if (this.pendente != null) {
			this.quadrosDesdeOPedido++;
			linhas.add(0, Component.translatable("devilsden_graficos.tela.aplicando", Component.translatable(this.pendente.chave())).withStyle(ChatFormatting.YELLOW));
		}
		for (Component l : linhas) {
			MultiLineLabel texto = MultiLineLabel.create(this.font, l, Math.min(this.width - 40, 400));
			y = texto.renderCentered(g, this.width / 2, y, 10, l.getStyle().getColor() == null ? 0xFF7070 : l.getStyle().getColor().getValue()) + 2;
		}
	}

	@Override
	public void onClose() {
		this.minecraft.setScreen(this.pai);
	}
}
