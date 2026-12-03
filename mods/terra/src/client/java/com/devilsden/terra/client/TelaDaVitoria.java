package com.devilsden.terra.client;

import com.devilsden.terra.CoresDaVitoria;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;

/**
 * A TELA DA VITÓRIA (o Topo do Nether, etapa 5, 03/12/2026; a especificação 05-etapa5, 5.3). Abre quando o servidor manda o pacote
 * {@code devilsden_terra:vitoria} (o jogador entrou no portal dos bosses aceso; o {@code VitoriaDoDevilsDen}). É a NOSSA tela no lugar do
 * {@code WinScreen} do jogo (o poema do End, texto do jogo e de outra história). PROPOSTA inteira: os textos (as chaves de lang são
 * provisórias; o texto final é do dono), as cores ({@link CoresDaVitoria}, o contraste por número) e o tempo do botão.
 * <p>
 * O botão "Continuar" aparece depois de {@value #TIQUES_ATE_O_BOTAO} tiques (ninguém pula a tela sem querer); antes dele o Esc não fecha. Ao
 * fechar, o pedido de renascer do jogo ({@code PERFORM_RESPAWN}), como o {@code WinScreen} ({@code ClientPacketListener}, l. 1345-1348): o
 * servidor (com o {@code wonGame}) devolve o jogador com tudo no ponto de renascer dele. Sem som e sem música.
 */
public class TelaDaVitoria extends Screen {
	public static final int TIQUES_ATE_O_BOTAO = 60;
	private final long dia;
	private int tiques;
	private boolean fechada;

	public TelaDaVitoria(long dia, int vitorias) {
		super(Component.translatable("devilsden_terra.vitoria.titulo"));
		this.dia = dia;
	}

	@Override
	public void tick() {
		if (++this.tiques == TIQUES_ATE_O_BOTAO) {
			this.addRenderableWidget(Button.builder(Component.translatable("devilsden_terra.vitoria.continuar"), b -> this.onClose())
					.bounds(this.width / 2 - 100, this.height / 2 + 48, 200, 20).build());
		}
	}

	@Override
	protected void init() {
		this.clearWidgets();
		if (this.tiques >= TIQUES_ATE_O_BOTAO) {
			this.addRenderableWidget(Button.builder(Component.translatable("devilsden_terra.vitoria.continuar"), b -> this.onClose())
					.bounds(this.width / 2 - 100, this.height / 2 + 48, 200, 20).build());
		}
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return this.tiques >= TIQUES_ATE_O_BOTAO;
	}

	@Override
	public void onClose() {
		if (this.fechada) {
			return;
		}
		this.fechada = true;
		if (this.minecraft.player != null) {
			this.minecraft.player.connection.send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));
		}
		this.minecraft.setScreen(null);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float parcial) {
		g.fill(0, 0, this.width, this.height, CoresDaVitoria.FUNDO);
		g.pose().pushPose();
		g.pose().translate(this.width / 2.0F, this.height / 2.0F - 52.0F, 0.0F);
		g.pose().scale(2.0F, 2.0F, 1.0F);
		g.drawCenteredString(this.font, this.title, 0, 0, CoresDaVitoria.TITULO);
		g.pose().popPose();
		g.drawCenteredString(this.font, Component.translatable("devilsden_terra.vitoria.subtitulo"), this.width / 2, this.height / 2 - 12,
				CoresDaVitoria.LINHA);
		g.drawCenteredString(this.font, Component.translatable("devilsden_terra.vitoria.dia", this.dia), this.width / 2, this.height / 2 + 6,
				CoresDaVitoria.LINHA);
		super.render(g, mouseX, mouseY, parcial);
	}
}
