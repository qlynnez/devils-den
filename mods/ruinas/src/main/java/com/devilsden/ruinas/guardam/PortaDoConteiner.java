package com.devilsden.ruinas.guardam;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * A PORTA DO CONTÊINER PELA GEOMETRIA DE VERDADE (a 3ª onda da revisão independente da Alpha, 21/11/2026: o D16 e o D24; a âncora no corpo, o
 * pedido do integrador). O contêiner tem a porta na ponta, de 2 de largura e 2 de altura, e o corpo atrás dela (o Conteiner; as pilhas do
 * pátio, da Construcao, e as da indústria, dos Desenhos: cada contêiner de 2 de alto, empilhado desde a base da pilha, e de 2 de largura,
 * lado a lado desde a beira da fileira). A porta de um bloco clicado sai do CORPO, os blocos logo atrás da porta, que o jogador não quebrou
 * ao quebrar a porta:
 * <ul>
 * <li>a ALTURA, pela pilha desde o chão: a coluna do corpo atrás do bloco, descendo pelos contêineres e pelo ar (o bloco quebrado) até o
 * primeiro bloco que não é nenhum dos dois, o chão; a base é o bloco acima dele, e cada contêiner tem 2 de alto;</li>
 * <li>o LADO, pela fileira no plano do corpo: os blocos de contêiner seguidos à esquerda e à direita do corpo atrás do bloco, na mesma
 * altura; a fileira inteira tem de ser par (contêineres de 2 de largura), e o bloco é a coluna da esquerda se os da esquerda são em par.</li>
 * </ul>
 * O quadrado das âncoras É a porta: ela sorteia só se os 4 blocos são a porta FECHADA, virada para o mesmo lado e da mesma cor. Nunca um
 * quadrado atravessado (meia porta de um contêiner e meia do vizinho, da mesma cor, quando o vizinho tem a coluna quebrada): o atravessado
 * não é o das âncoras. Sem o corpo atrás, sem o chão no alcance ou com a fileira ímpar (o corpo quebrado), a conta é ambígua, e a porta dá
 * "já revirado" (a regra do integrador: antes isso que um quadrado atravessado).
 * <p>
 * Antes, o quadrado saía da paridade da coluna e da fileira no plano da própria porta, e o bloco de porta quebrado embaixo (ou ao lado)
 * deslocava os pares: a porta inteira de cima caía num grupo errado e não sorteava (o D16, o D24). Só a lógica, sem o mundo: o leitor diz o
 * que há em cada posição (o RuinasQueGuardam lê o Level; o PortaDoConteinerTest monta as pilhas à mão).
 */
public final class PortaDoConteiner {
	/** A peça do contêiner num bloco: a parte ("lado", "porta", "aberta"), para onde a ponta olha e a cor. */
	public record Peca(String parte, Direction frente, String cor) {
		boolean fechada() {
			return "porta".equals(this.parte);
		}
	}

	/** A leitura do mundo. */
	public interface Leitor {
		/** A peça do contêiner na posição, ou null se o bloco é outro (ou ar). */
		@Nullable
		Peca peca(BlockPos p);

		/** A posição é ar (o bloco quebrado, ou o vão)? */
		boolean ar(BlockPos p);
	}

	/**
	 * A porta achada.
	 *
	 * @param canto   o bloco de baixo, do lado esquerdo (o anti-horário da frente): a chave do sorteio
	 * @param inteira a porta é a FECHADA inteira de um contêiner só, e as âncoras são certas (senão: quebrada, aberta ou ambígua, "já revirado")
	 */
	public record Porta(BlockPos canto, boolean inteira) {
	}

	/** O máximo que as âncoras descem ou andam (a pilha mais alta tem 4 contêineres, 8 blocos). */
	static final int ALCANCE = 16;

	private PortaDoConteiner() {
	}

	/** As 4 posições da porta de canto 'canto' (o de baixo à esquerda), na ordem: o canto, a direita, o de cima, o de cima à direita. */
	public static List<BlockPos> posicoes(BlockPos canto, Direction frente) {
		Direction direita = frente.getClockWise();
		return List.of(canto.immutable(), canto.relative(direita), canto.above(), canto.relative(direita).above());
	}

	/** A porta do bloco de porta em 'pos', virado para 'frente'. */
	public static Porta achar(Leitor m, BlockPos pos, Direction frente) {
		Direction esquerda = frente.getCounterClockWise();
		BlockPos atras = pos.relative(frente.getOpposite());
		Peca clicada = m.peca(pos);
		if (clicada == null || m.peca(atras) == null) {
			// sem o corpo atrás, nenhuma âncora certa: o quadrado da paridade de antes, só para o canto, e "já revirado"
			return new Porta(cantoDeAntes(m, pos, frente), false);
		}
		Integer base = base(m, atras);
		int[] fileira = fileira(m, atras, esquerda);
		if (base == null || (fileira[0] + 1 + fileira[1]) % 2 != 0) {
			return new Porta(cantoDeAntes(m, pos, frente), false);
		}
		int y = ((pos.getY() - base) & 1) == 0 ? pos.getY() : pos.getY() - 1;
		BlockPos coluna = (fileira[0] & 1) == 0 ? pos : pos.relative(esquerda);
		BlockPos canto = new BlockPos(coluna.getX(), y, coluna.getZ());
		return new Porta(canto, inteira(m, canto, frente, clicada.cor()));
	}

	/** As 4 posições da porta de canto 'canto' são a porta FECHADA, viradas para 'frente' e da cor 'cor' (um contêiner só)? */
	static boolean inteira(Leitor m, BlockPos canto, Direction frente, String cor) {
		for (BlockPos p : posicoes(canto, frente)) {
			Peca q = m.peca(p);
			if (q == null || !q.fechada() || q.frente() != frente || !q.cor().equals(cor)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * A BASE DA PILHA pela coluna do corpo 'atras': desce pelos contêineres e pelo ar até o primeiro bloco que não é nenhum dos dois (o
	 * chão); a base é o y acima dele. Null sem o chão no alcance.
	 */
	@Nullable
	static Integer base(Leitor m, BlockPos atras) {
		for (int n = 1; n <= ALCANCE; n++) {
			BlockPos p = atras.below(n);
			if (m.peca(p) == null && !m.ar(p)) {
				return p.getY() + 1;
			}
		}
		return null;
	}

	/** A FILEIRA no plano do corpo, na altura de 'atras': {os blocos de contêiner seguidos à esquerda, os seguidos à direita}. */
	static int[] fileira(Leitor m, BlockPos atras, Direction esquerda) {
		int[] n = new int[2];
		while (n[0] < ALCANCE && m.peca(atras.relative(esquerda, n[0] + 1)) != null) {
			n[0]++;
		}
		Direction direita = esquerda.getOpposite();
		while (n[1] < ALCANCE && m.peca(atras.relative(direita, n[1] + 1)) != null) {
			n[1]++;
		}
		return n;
	}

	/** O canto pela paridade no plano da porta (a conta de antes): só para o canto da porta ambígua, que dá "já revirado". */
	private static BlockPos cantoDeAntes(Leitor m, BlockPos pos, Direction frente) {
		int abaixo = 0;
		while (abaixo < ALCANCE && m.peca(pos.below(abaixo + 1)) != null) {
			abaixo++;
		}
		Direction esquerda = frente.getCounterClockWise();
		int aEsquerda = 0;
		while (aEsquerda < ALCANCE) {
			Peca q = m.peca(pos.relative(esquerda, aEsquerda + 1));
			if (q == null || q.frente() != frente || !("porta".equals(q.parte()) || "aberta".equals(q.parte()))) {
				break;
			}
			aEsquerda++;
		}
		BlockPos baixo = (abaixo & 1) == 0 ? pos.immutable() : pos.below();
		return (aEsquerda & 1) == 0 ? baixo : baixo.relative(esquerda);
	}
}
