package com.devilsden.dev.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;

/**
 * A entrada do jogador vinda do roteiro ou do jogador de teste, no lugar do teclado (a E1 da Alpha, 19/11/2026).
 * <p>
 * O jogo lê o movimento do {@code LocalPlayer.input} uma vez por tique, dentro do {@code aiStep} (o {@code Input.tick}); o teclado é o
 * {@code KeyboardInput}. Esta classe toma o lugar dele enquanto alguém pede: quem controla chama {@link #pedir} a cada tique, no começo do
 * tique (o {@code START_CLIENT_TICK}, antes do {@code aiStep}); o pedido vale para aquele tique só. Sem pedido, o jogador para; o
 * {@link #soltar} devolve o teclado. Assim o movimento, o pulo e a corrida passam pelas regras do jogo como os de uma pessoa: o correr
 * segura a tecla de correr (o jogo só corre com a fome acima de 6, sem cegueira, sem usar item).
 * <p>
 * ⚠ O {@code ExecutorRoteiro.ignorarTecladoEMouse} solta todas as teclas no começo de cada tique: a tecla de correr é apertada de novo
 * aqui dentro, no {@code tick}, depois dele, e ele não conta essa tecla como teclado do dono ({@link #correndo}).
 */
public final class EntradaDoRoteiro extends Input {
	private final Minecraft mc;
	private float frente;
	private float lado;
	private boolean pular;
	private boolean correr;
	private boolean pedido;
	private static boolean apertouCorrer;

	private EntradaDoRoteiro(Minecraft mc) {
		this.mc = mc;
	}

	/**
	 * O movimento deste tique: {@code frente} e {@code lado} de -1 a 1 (o lado positivo é a esquerda, como no jogo), o pulo e a corrida.
	 * Põe esta entrada no lugar do teclado do jogador, se ainda não estiver (o jogador renascido vem com um teclado novo).
	 */
	public static void pedir(Minecraft mc, float frente, float lado, boolean pular, boolean correr) {
		LocalPlayer p = mc.player;
		if (p == null) {
			return;
		}
		EntradaDoRoteiro e;
		if (p.input instanceof EntradaDoRoteiro minha) {
			e = minha;
		} else {
			e = new EntradaDoRoteiro(mc);
			p.input = e;
		}
		e.frente = frente;
		e.lado = lado;
		e.pular = pular;
		e.correr = correr;
		e.pedido = true;
	}

	/** Devolve o teclado ao jogador (e solta a tecla de correr, se foi apertada aqui). */
	public static void soltar(Minecraft mc) {
		LocalPlayer p = mc.player;
		if (p != null && p.input instanceof EntradaDoRoteiro) {
			p.input = new KeyboardInput(mc.options);
		}
		soltarCorrer(mc);
	}

	/** A tecla de correr está apertada por esta entrada (o ExecutorRoteiro não a conta como teclado do dono). */
	public static boolean correndo() {
		return apertouCorrer;
	}

	@Override
	public void tick(boolean lento, float fator) {
		if (!this.pedido) {
			this.forwardImpulse = 0;
			this.leftImpulse = 0;
			this.up = this.down = this.left = this.right = false;
			this.jumping = false;
			this.shiftKeyDown = false;
			soltarCorrer(this.mc);
			return;
		}
		this.pedido = false;
		this.forwardImpulse = this.frente;
		this.leftImpulse = this.lado;
		this.up = this.frente > 0;
		this.down = this.frente < 0;
		this.left = this.lado > 0;
		this.right = this.lado < 0;
		this.jumping = this.pular;
		this.shiftKeyDown = false;
		if (lento) {
			this.forwardImpulse *= fator;
			this.leftImpulse *= fator;
		}
		if (this.correr) {
			KeyMapping tecla = this.mc.options.keySprint;
			if (!tecla.isDown()) {
				tecla.setDown(true);
			}
			apertouCorrer = true;
		} else {
			soltarCorrer(this.mc);
		}
	}

	private static void soltarCorrer(Minecraft mc) {
		if (apertouCorrer) {
			apertouCorrer = false;
			KeyMapping tecla = mc.options.keySprint;
			if (tecla.isDown()) {
				tecla.setDown(false);
			}
		}
	}
}
