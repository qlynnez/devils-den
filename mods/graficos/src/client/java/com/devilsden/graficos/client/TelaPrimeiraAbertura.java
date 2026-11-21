package com.devilsden.graficos.client;

import com.devilsden.graficos.Degrau;
import com.devilsden.graficos.SugestaoDaPlaca;
import com.mojang.blaze3d.platform.GlUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * A 1ª ABERTURA, como um jogo da Steam (a G3, 21/11/2026; o plano da Alpha, 2.4; Q42 e Q43): sem o {@code config/devilsden/graficos.json},
 * "Escolha a qualidade gráfica" sobre o título, com a placa e a sugestão ({@link SugestaoDaPlaca}: a integrada o Baixo, a dedicada o Alto), o
 * "use fones" com o áudio direcional (o padrão do YOSBR o liga) e os 5 degraus. Até a escolha, sem shader (o iris.properties do YOSBR). A
 * escolha é um clique: aplica o degrau inteiro (o {@link AplicaDegrau}), grava o áudio direcional e volta ao título. Não fecha com o Esc.
 */
public class TelaPrimeiraAbertura extends Screen {
	private final Screen pai;
	private final String placa;
	private final SugestaoDaPlaca.Tipo tipo;
	private final Degrau sugestao;
	private boolean audioDirecional;
	private Degrau pendente;
	private int quadrosDesdeOPedido;

	public TelaPrimeiraAbertura(Screen pai) {
		super(Component.translatable("devilsden_graficos.primeira.titulo"));
		this.pai = pai;
		String renderer = texto(GlUtil.getRenderer());
		this.placa = renderer.isBlank() ? "?" : renderer;
		this.tipo = SugestaoDaPlaca.tipo(renderer, texto(GlUtil.getVendor()));
		this.sugestao = SugestaoDaPlaca.sugestao(this.tipo);
	}

	private static String texto(String s) {
		return s == null ? "" : s;
	}

	/** A sugestão desta placa (o log da 1ª abertura). */
	Degrau sugestao() {
		return this.sugestao;
	}

	String placa() {
		return this.placa;
	}

	SugestaoDaPlaca.Tipo tipo() {
		return this.tipo;
	}

	@Override
	protected void init() {
		this.audioDirecional = this.minecraft.options.directionalAudio().get();
		int largura = Math.min(this.width - 20, 5 * 84);
		int cada = (largura - 4 * 4) / 5;
		int x = (this.width - largura) / 2;
		int y = this.height / 2 - 18;
		for (Degrau d : Degrau.values()) {
			MutableComponent nome = Component.translatable(d.chave());
			Component rotulo = d == this.sugestao ? Component.literal("» ").append(nome).append(" «").withStyle(ChatFormatting.YELLOW) : nome;
			this.addRenderableWidget(Button.builder(rotulo, b -> this.pedir(d)).bounds(x, y, cada, 32)
					.tooltip(Tooltip.create(TelaQualidadeGrafica.descricao(d))).build());
			x += cada + 4;
		}
		this.addRenderableWidget(CycleButton.onOffBuilder(this.audioDirecional).create(this.width / 2 - 100, this.height - 52, 200, 20,
				Component.translatable("options.directionalAudio"), (b, v) -> this.audioDirecional = v));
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
			if (this.minecraft.options.directionalAudio().get() != this.audioDirecional) {
				this.minecraft.options.directionalAudio().set(this.audioDirecional);
				this.minecraft.options.save();
			}
			AplicaDegrau.aplicar(this.minecraft, d, "a 1ª abertura (a sugestão era o " + this.sugestao.nome + ")");
			this.minecraft.setScreen(this.pai);
		}
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float parcial) {
		this.renderBackground(g);
		super.render(g, mouseX, mouseY, parcial);
		int largura = Math.min(this.width - 40, 420);
		g.drawCenteredString(this.font, this.title, this.width / 2, 16, 0xFFFFFF);
		int y = 34;
		Component placa = Component.translatable("devilsden_graficos.primeira.placa", this.placa,
				Component.translatable("devilsden_graficos.placa." + this.tipo.name().toLowerCase(java.util.Locale.ROOT)));
		y = MultiLineLabel.create(this.font, placa, largura).renderCentered(g, this.width / 2, y, 10, 0xC0C0C0) + 2;
		y = MultiLineLabel.create(this.font, Component.translatable("devilsden_graficos.primeira.sugestao", Component.translatable(this.sugestao.chave())),
				largura).renderCentered(g, this.width / 2, y, 10, 0xFFFF55) + 2;
		if (this.tipo == SugestaoDaPlaca.Tipo.INTEGRADA) {
			MultiLineLabel.create(this.font, Component.translatable("devilsden_graficos.primeira.medida"), largura).renderCentered(g, this.width / 2, y,
					10, 0x909090);
		}
		int abaixo = this.height / 2 + 22;
		abaixo = MultiLineLabel.create(this.font, Component.translatable("devilsden_graficos.primeira.fones"), largura).renderCentered(g,
				this.width / 2, abaixo, 10, 0xFFFFFF) + 2;
		MultiLineLabel.create(this.font, Component.translatable("devilsden_graficos.primeira.depois"), largura).renderCentered(g, this.width / 2,
				abaixo, 10, 0x909090);
		if (this.pendente != null) {
			this.quadrosDesdeOPedido++;
			g.drawCenteredString(this.font, Component.translatable("devilsden_graficos.tela.aplicando", Component.translatable(this.pendente.chave())),
					this.width / 2, this.height - 66, 0xFFFF55);
		}
	}
}
