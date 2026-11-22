package com.devilsden.ruinas.guardam;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * A PORTA DO CONTÊINER PELA VOTAÇÃO DO PRÓPRIO CONTÊINER (a 4ª onda da revisão independente da Alpha, 21/11/2026: a 3ª volta da porta; o
 * desenho aprovado pelo integrador). O contêiner tem a porta na ponta, de 2 de largura e 2 de altura, e o corpo atrás dela, de 5 ou 11
 * fatias (as pilhas do pátio, da Construcao: contêineres de 6 ou 12, de 2 de alto, empilhados desde a base; as da indústria, dos Desenhos:
 * de 6). A geração dá a MESMA FACING e a MESMA COR à porta e ao corpo de cada contêiner.
 * <p>
 * Para o bloco clicado, cada um dos 4 quadrados 2 × 2 que o contêm é posto à prova:
 * <ul>
 * <li>o quadrado tem de ser INTEIRO: as 4 posições com a porta FECHADA, virada para a mesma frente e da mesma cor do clicado;</li>
 * <li>e CONFIRMADO pela votação: em cada fatia (a da porta e as do corpo atrás do quadrado, enquanto a fatia tiver algum bloco do corpo,
 * até {@link #FATIAS}), cada uma das 2 linhas do quadrado vota no LADO e cada uma das 2 colunas, na ALTURA. O voto é o trecho seguido de
 * blocos da MESMA CLASSE (a mesma frente e a mesma cor; na fatia da porta, só a porta fechada; no corpo, só o lado): se ele tem tamanho par,
 * o par do quadrado é um dos pares do trecho (a favor) ou não é (contra); se é ímpar, não vota. O quadrado passa com ao menos 3 votos a mais
 * a favor do que contra nas duas direções (a {@link #VANTAGEM}), e com ao menos uma fatia de corpo atrás.</li>
 * </ul>
 * A porta é o quadrado que passa, se for só um; nenhum ou dois dão "já revirado" (na dúvida, nunca o quadrado atravessado).
 * <p>
 * POR QUE AGUENTA O JOGADOR MEXENDO EM VOLTA (a meta do integrador: a porta intacta de um contêiner gerado sorteia uma vez):
 * <ul>
 * <li>o CHÃO cavado debaixo do corpo não entra na conta: o trecho para no último contêiner, e o ar não é contêiner (antes, a base descia pelo
 * ar e o buraco deslocava a altura);</li>
 * <li>o bloco de contêiner POSTO pelo jogador nasce marcado (a marca central do Vasculhar), e o leitor não devolve o que tem marca: só o que a
 * geração pôs conta (e a porta já revirada, marcada, também fica fora);</li>
 * <li>o corpo QUEBRADO do vizinho só mexe nas leituras das fatias onde está (cortado no comprimento inteiro, é o limite de um lado só,
 * abaixo), e uma leitura só erra com os DOIS lados do mesmo trecho cortados no meio de um contêiner da mesma classe. O vizinho de outra cor
 * ou de outra frente nunca entra no trecho. No pátio (2 fileiras), o lado de uma porta inteira nunca erra; na pilha de 3 ou 4 da mesma cor,
 * errar a altura pede cortar acima E abaixo, no meio de um contêiner, e calar as outras leituras (um corte de um lado só cala uma): 15
 * blocos ou mais num contêiner de 6, 27 num de 12. A maioria, e não a concordância: o ataque mais barato à atravessada custa quase o mesmo
 * nas duas, mas na concordância 2 blocos quebrados do vizinho já matariam o sorteio da porta inteira.</li>
 * </ul>
 * O LIMITE, que nenhuma regra sem um dado no próprio bloco fecha, tem duas formas:
 * <ul>
 * <li>DOS DOIS LADOS: se o jogador destrói as colunas de fora dos vizinhos dos dois lados (ou acima e abaixo) no comprimento inteiro, o que
 * sobra é igual, bloco a bloco, a contêineres inteiros deslocados de 1, e a leitura segue o que vê (o PortaDoConteinerTest.oLimite prova que
 * os dois mundos dão a mesma resposta);</li>
 * <li>DE UM LADO SÓ, e sem precisar da porta (a 4ª reverificação, 21/11/2026): a camada de fora do CORPO do contêiner da ponta do trecho,
 * tirada no comprimento do corpo (10 blocos no contêiner de 6, 22 no de 12: a camada de cima do topo da pilha, ou a coluna de fora do
 * último da fileira), deixa ímpar o trecho das fatias do corpo dele, que não votam; sobra a fatia da porta, +2, abaixo da VANTAGEM, e dá
 * "já revirado" toda porta intacta da mesma classe no trecho cujo corpo fica TODO ao lado do corpo do da ponta (a pilha inteira; de lado, o
 * vizinho com a porta no mesmo plano e o comprimento igual ou menor, ou com a porta dentro do corpo do da ponta), mesmo as que não encostam
 * no estrago, enquanto o estrago ficar. O alcance é pelas fatias, não pelo comprimento: o vizinho cujo corpo passa do corpo do da ponta (a
 * porta noutro plano, ou o mais comprido) segue sorteando, porque as fatias fora do corpo do da ponta votam por ele (a 5ª reverificação e a
 * conferência da 6ª onda; a geração começa cada fileira por si; cortado o de 12, 22 blocos, os dois param). Com a camada seguinte também
 * tirada (o trecho volta a ser par), as outras voltam a sortear; a da ponta perde o sorteio de vez (sem a camada de fora, o corpo dela
 * nunca vota a favor). No jogo não há bloco de volta: o posto nasce marcado e não vota; com 9 dos 10 blocos tirados, todas ainda sorteiam
 * (o PortaDoConteinerTest.oLimiteDeUmLadoSo... e o oAlcanceDoLimiteDeUmLadoSoEPelasFatias).</li>
 * </ul>
 * Nunca sai loot a mais: cada sorteio gasta 4 portas fechadas sem marca, e o revirar as marca e as abre.
 * <p>
 * Antes (a 3ª onda), a altura saía da base pela coluna do corpo, descendo pelo ar, e o lado da paridade da fileira numa fatia só: o chão
 * cavado, o bloco posto encostado e o corpo quebrado do vizinho deslocavam os pares (os itens 0, 1 e 101 da 3ª reverificação). Só a lógica,
 * sem o mundo: o leitor diz o que há em cada posição (o RuinasQueGuardam lê o Level e a marca; o PortaDoConteinerTest monta as pilhas à mão).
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
		/**
		 * A peça do contêiner na posição, ou null se o bloco é outro (o chão, a terra, o ar) ou se a posição tem a marca do Vasculhar (o bloco
		 * posto pelo jogador, a porta já revirada): só conta o que a geração pôs.
		 */
		@Nullable
		Peca peca(BlockPos p);
	}

	/**
	 * A porta achada.
	 *
	 * @param canto   o bloco de baixo, do lado esquerdo (o anti-horário da frente): a chave do sorteio; na porta que não sorteia, o próprio
	 *                bloco clicado (só a chave da conferência das marcas)
	 * @param inteira a porta é a FECHADA inteira de um contêiner só, confirmada pela votação (senão: quebrada, aberta ou ambígua, "já
	 *                revirado")
	 */
	public record Porta(BlockPos canto, boolean inteira) {
	}

	/** O máximo que um trecho anda para cada lado (gerados da mesma classe: no máximo 4 blocos de lado, as 2 fileiras do pátio, e 8 de alto). */
	static final int ALCANCE = 16;

	/** As fatias do corpo atrás da porta que votam, no máximo: o contêiner mais comprido tem 12 (a porta e 11). */
	static final int FATIAS = 11;

	/**
	 * A vantagem que o quadrado precisa, em cada direção (os votos a favor menos os contra): 3, e não a maioria simples (1). A
	 * VarreduraDaPortaTest (a 4ª onda, 21/11/2026; as linhas [medida]) mede as regras lado a lado nos mesmos 4.000 pátios da mesma cor por
	 * rodada, com estrago aleatório em todo bloco fora de um contêiner alvo intacto. Na ordem maioria simples / vantagem de 2 / vantagem de 3:
	 * <ul>
	 * <li>com 5% de estrago (e com 15% em 3 fileiras), as três acham a porta intacta em 100% dos cliques, e nenhum quadrado atravessado sai;</li>
	 * <li>com 15%, 2 fileiras: a porta intacta em 100 / 100 / 99,98% dos cliques; os cliques que acham um quadrado atravessado, 12 / 8 / 4
	 * em 70.533, e os que levam meia porta inteira (os 4 blocos fechados, que perderia o sorteio), 4 / 4 / 0;</li>
	 * <li>com 20%, 3 fileiras: 100 / 99,95 / 99,78%; atravessados 20 / 4 / 0 em 98.815; com meia porta inteira, 16 / 4 / 0;</li>
	 * <li>com 30%, 3 fileiras: 99,88 / 99,55 / 98,95%; atravessados 240 / 76 / 20 em 89.610.</li>
	 * </ul>
	 * A de 3 é a única que, até 20% de estrago, não deixa sair atravessado com meia porta inteira (as outras: 4, 16 e 16 cliques na maioria
	 * simples; 4, 4 e 4 na de 2), e a única sem atravessado nenhum com 20%; com 15% em 2 fileiras ainda sai 1 quadrado (os 4 cliques) de duas
	 * portas já quebradas, o caso do limite dos dois lados (acima). A escolha do integrador: na dúvida, "já revirado". O preço é a porta
	 * intacta que não sorteia: os 4 blocos dela dão "já revirado" juntos (a votação é do quadrado), em 0,03% dos alvos com 15%, até 0,23% com
	 * 20% e até 1,05% com 30%; sem marca, ela volta a sortear se o estrago em volta mudar. O limite de um lado só (acima) tem esse preço,
	 * sem acaso, para as portas do trecho que voltam com a camada seguinte tirada; a da ponta perde o sorteio de vez. Os atravessados que sobram com 15% (2 fileiras) e com 30% vêm do corpo dos vizinhos destruído no padrão do contêiner
	 * deslocado, o caso do limite dos dois lados: juntam metades de portas já quebradas, ou de portas inteiras com o próprio corpo também
	 * quebrado; a porta do alvo, com o corpo inteiro, só achou outro quadrado com os blocos postos SEM a marca (2 cliques em 16.000; no
	 * jogo o posto nasce marcado e nem entra).
	 */
	static final int VANTAGEM = 3;

	private PortaDoConteiner() {
	}

	/** As 4 posições da porta de canto 'canto' (o de baixo à esquerda), na ordem: o canto, a direita, o de cima, o de cima à direita. */
	public static List<BlockPos> posicoes(BlockPos canto, Direction frente) {
		Direction direita = frente.getClockWise();
		return List.of(canto.immutable(), canto.relative(direita), canto.above(), canto.relative(direita).above());
	}

	/**
	 * A porta do bloco de porta em 'pos', virado para 'frente': o único quadrado inteiro e confirmado que o contém (a classe acima).
	 * <p>
	 * O CUSTO de um clique, em blocos lidos (cada leitura é um getBlockState e, no bloco de contêiner, a conferência da marca), só no clique
	 * numa porta FECHADA (nos outros blocos a forma sai nula antes): 1 (o clicado) + 4 quadrados × (4 do inteiro + 11 fatias de corpo × 4 da
	 * conferência da fatia + 12 fatias × 4 votos × (2 do par + 2 × ALCANCE dos trechos)) = 1 + 4 × (4 + 44 + 12 × 4 × 34) = 6.721 no pior
	 * caso, que pede os 4 quadrados inteiros e trechos de 16 da mesma classe. A geração não passa de 4 de lado e 8 de alto, e o quadrado que
	 * não é inteiro para nas 4 primeiras leituras: o contêiner de 6 sozinho lê perto de 120; a pilha da mesma cor, de 12, perto de 1.000.
	 */
	public static Porta achar(Leitor m, BlockPos pos, Direction frente) {
		return achar(m, pos, frente, VANTAGEM);
	}

	/** O mesmo, com a vantagem dada: a VarreduraDaPortaTest mede a maioria simples (1) ao lado da VANTAGEM. */
	static Porta achar(Leitor m, BlockPos pos, Direction frente, int vantagem) {
		Peca clicada = m.peca(pos);
		if (clicada == null || !clicada.fechada() || clicada.frente() != frente) {
			return new Porta(pos.immutable(), false);
		}
		Direction esquerda = frente.getCounterClockWise();
		BlockPos achado = null;
		for (int lado = 0; lado < 2; lado++) {
			for (int altura = 0; altura < 2; altura++) {
				// o clicado à esquerda ou à direita do quadrado, embaixo ou em cima
				BlockPos canto = pos.relative(esquerda, lado).below(altura);
				if (!inteira(m, canto, frente, clicada.cor()) || !confirmado(m, canto, frente, clicada.cor(), vantagem)) {
					continue;
				}
				if (achado != null) {
					return new Porta(pos.immutable(), false);
				}
				achado = canto.immutable();
			}
		}
		return achado == null ? new Porta(pos.immutable(), false) : new Porta(achado, true);
	}

	/** As 4 posições da porta de canto 'canto' são a porta FECHADA, viradas para 'frente' e da cor 'cor'? */
	static boolean inteira(Leitor m, BlockPos canto, Direction frente, String cor) {
		for (BlockPos p : posicoes(canto, frente)) {
			if (!daClasse(m.peca(p), "porta", frente, cor)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * A VOTAÇÃO do quadrado de canto 'canto': a fatia da porta e as do corpo atrás dele (enquanto a fatia tem algum bloco do corpo da classe,
	 * até FATIAS); em cada uma, as 2 linhas votam no lado e as 2 colunas, na altura. Passa com a vantagem (os votos a favor menos os contra)
	 * nas duas direções e com ao menos uma fatia de corpo (sem o corpo atrás, "já revirado", como antes).
	 */
	static boolean confirmado(Leitor m, BlockPos canto, Direction frente, String cor, int vantagem) {
		Direction direita = frente.getClockWise();
		Direction atras = frente.getOpposite();
		int lado = 0;
		int altura = 0;
		int fatias = 0;
		for (int j = 0; j <= FATIAS; j++) {
			BlockPos c = canto.relative(atras, j);
			String parte = j == 0 ? "porta" : "lado";
			if (j > 0) {
				if (!algum(m, c, frente, cor)) {
					break;
				}
				fatias++;
			}
			lado += voto(m, c, direita, parte, frente, cor) + voto(m, c.above(), direita, parte, frente, cor);
			altura += voto(m, c, Direction.UP, parte, frente, cor) + voto(m, c.relative(direita), Direction.UP, parte, frente, cor);
		}
		return fatias > 0 && lado >= vantagem && altura >= vantagem;
	}

	/**
	 * O VOTO do trecho pelo par {a, a + 1 para 'mais'} (os 2 blocos do quadrado numa linha ou numa coluna da fatia): os blocos seguidos da
	 * mesma classe, a partir de 'a' (ou do a + 1, se o 'a' não é da classe). +1 se o trecho tem tamanho par e emparelha o 'a' com o a + 1 (a
	 * partir do começo do trecho, de 2 em 2); -1 se é par e não emparelha; 0 se é ímpar, se nenhum dos dois é da classe ou se o trecho passa do
	 * ALCANCE.
	 */
	static int voto(Leitor m, BlockPos a, Direction mais, String parte, Direction frente, String cor) {
		boolean temA = daClasse(m.peca(a), parte, frente, cor);
		BlockPos inicio = temA ? a : a.relative(mais);
		if (!temA && !daClasse(m.peca(inicio), parte, frente, cor)) {
			return 0;
		}
		int antes = seguidos(m, inicio, mais.getOpposite(), parte, frente, cor);
		int depois = seguidos(m, inicio, mais, parte, frente, cor);
		if (antes >= ALCANCE || depois >= ALCANCE || ((antes + 1 + depois) & 1) != 0) {
			return 0;
		}
		// sem o 'a', o trecho começa no a + 1, que fica com o seguinte: o quadrado não é um dos pares
		return temA && (antes & 1) == 0 ? 1 : -1;
	}

	/** Os blocos da classe seguidos a partir de 'de' (sem ele) para 'para', até o ALCANCE. */
	private static int seguidos(Leitor m, BlockPos de, Direction para, String parte, Direction frente, String cor) {
		int n = 0;
		while (n < ALCANCE && daClasse(m.peca(de.relative(para, n + 1)), parte, frente, cor)) {
			n++;
		}
		return n;
	}

	/** A fatia de canto 'c' tem algum bloco do corpo (o lado da classe) nas 4 posições do quadrado? */
	private static boolean algum(Leitor m, BlockPos c, Direction frente, String cor) {
		for (BlockPos p : posicoes(c, frente)) {
			if (daClasse(m.peca(p), "lado", frente, cor)) {
				return true;
			}
		}
		return false;
	}

	/** A peça é da classe: a parte dada, a mesma frente e a mesma cor. */
	private static boolean daClasse(@Nullable Peca q, String parte, Direction frente, String cor) {
		return q != null && parte.equals(q.parte()) && q.frente() == frente && cor.equals(q.cor());
	}
}
