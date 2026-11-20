package com.devilsden.criaturas.corpo;

import java.util.List;
import java.util.Map;

/**
 * Uma PEÇA da biblioteca de peças da criatura (a V1, pacote 2, 20/11/2026; o formato 1 está no doc 21, 2.4): um arquivo {@code .bbmodel} de
 * {@code assets/devilsden_criaturas/models/criatura/}, lido por {@link LeitorDePecas} sem o jogo (a conta pura, no lado comum, para o teste).
 * <p>
 * Tudo aqui está como o Blockbench guarda: as posições ABSOLUTAS em pixels do modelo (X para a direita da criatura, Y para cima, Z para trás,
 * o chão em Y = 0) e a rotação do grupo em graus. Quem troca os eixos para o {@code ModelPart} é a {@link Montagem}.
 *
 * @param nome    o nome da peça (o {@code "devilsden"."peca"}; a 1ª é o {@code corpo_trailer})
 * @param formato a versão do formato (1)
 * @param familia a família (a V2 escreve as dela; o corpo não tem: null)
 * @param grupos  os grupos de cima do {@code outliner}: no corpo, a {@code raiz}; numa peça de família, os ossos onde ela encaixa
 * @param estados os estados de um quadro (as animações de um quadro: as formas e as poses), pelo nome
 */
public record Peca(String nome, int formato, String familia, List<Grupo> grupos, Map<String, Estado> estados) {

	/**
	 * Um grupo do {@code outliner}: uma parte da árvore (um {@code ModelPart}).
	 *
	 * @param origem  o pivô (absoluto, px)
	 * @param rotacao a rotação do grupo (graus, no espaço do Blockbench); o corpo do trailer não tem (o repouso é o esqueleto reto)
	 */
	public record Grupo(String nome, float[] origem, float[] rotacao, List<Cubo> cubos, List<Grupo> filhos) {
	}

	/**
	 * Um cubo (o formato 1 não gira o cubo: o que gira é o grupo).
	 *
	 * @param nome o nome do cubo ({@code bloco_<n>} no corpo do trailer); o começo {@code fino}, {@code detalhe} ou {@code sempre} escolhe o nível
	 *             de detalhe dele (a {@link Montagem})
	 * @param de   o canto de menor X, Y e Z (absoluto, px)
	 * @param ate  o canto de maior X, Y e Z
	 * @param u    o {@code uv_offset} (o texOffs da UV de caixa)
	 */
	public record Cubo(String nome, float[] de, float[] ate, int u, int v) {
		public float largura() {
			return this.ate[0] - this.de[0];
		}

		public float altura() {
			return this.ate[1] - this.de[1];
		}

		public float fundo() {
			return this.ate[2] - this.de[2];
		}
	}

	/**
	 * Um estado de um quadro (uma forma, uma pose): por parte, os valores do quadro no tempo 0, que são a ENTRADA do
	 * {@code KeyframeAnimations} do jogo (a rotação em graus pelo {@code degreeVec}, a posição pelo {@code posVec}, que troca o sinal do Y, a
	 * escala pelo {@code scaleVec}, menos 1), somados ao estado da parte.
	 */
	public record Estado(String nome, Map<String, Canais> porParte) {
	}

	/** Os canais de uma parte num estado (null: o canal não mexe). */
	public record Canais(float[] posicao, float[] rotacao, float[] escala) {
	}
}
