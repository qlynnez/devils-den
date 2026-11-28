package com.devilsden.criaturas.noite;

/**
 * OS NÚMEROS DO SUSTO QUE MATA NO ESCURO (a J3 da jogabilidade, 26/11/2026; o pedido do dono de 22/11/2026: "Caso o cara fique no escuro ou
 * andando durante a noite sem iluminação nenhuma e tiver uma criatura por perto, ela nem ataque ele. Ela deu um jump scare [...] e aí ele
 * morra"; a decisão dele: "desde a 1ª noite"; o pedido da frente: {@code docs/design/estudos/alpha-jogavel/ajustes-22-11/pedidos/J3.md}).
 * Uma classe só do susto: o {@link ParametrosDaNoite} é da J4 nesta leva. Cada número é PROPOSTA (o padrão do escopo, a seção G3), trocável
 * numa linha; o dono muda pelo que vir e ouvir na cena.
 * <p>
 * Só contas e constantes, sem efeito no carregar (o teste sem o jogo as lê): a regra de jogo {@code /gamerule sustoNoEscuro} mora no
 * {@link RegraDoSusto}.
 */
public final class ParametrosDoSusto {
	// ---------------------------------------------------------------- os passos da meta (em tiques)

	/** O aviso do susto: de 12 a 20 tiques (0,6 a 1,0 s), o tempo do aviso da investida. Quem acende a luz ou a atordoa nele escapa. */
	public static final int AVISO_MIN = 12;
	public static final int AVISO_MAX = 20;
	/** O bote ao rosto: até ~1,2 bloco dele (de centro a centro, no chão), na velocidade do bote dela (7,0 a 7,5 blocos/s, o genoma). */
	public static final double ROSTO = 1.2;
	/** O teto do bote (o da investida): sem chegar ao rosto nem ao alcance do golpe nesse tempo, ela volta à investida. */
	public static final int BOTE_TETO = 30;
	/** O alcance em que o bote que não chegou ao rosto ainda vira o susto (o do golpe, com a linha do golpe). */
	public static final double ALCANCE = 2.2;
	/** O susto, ela de pé no rosto dele: de 8 a 14 tiques (0,4 a 0,7 s). Daqui só o fogo nela salva. */
	public static final int SUSTO_MIN = 8;
	public static final int SUSTO_MAX = 14;
	/** Depois do bote que não chegou (ou do susto que não matou: o totem), o recobrar: nenhum susto novo dela por 10 a 20 tiques. */
	public static final int RECOBRAR_MIN = 10;
	public static final int RECOBRAR_MAX = 20;
	/** No susto, mais longe que isto do rosto, ela volta a ele na velocidade do bote (ele andou). */
	public static final double ROSTO_FOLGA = 1.6;

	// ---------------------------------------------------------------- o diretor e a morte

	/** O silêncio antes (o vento morre de vez): o Medo 1,0, segurado do aviso ao fim da cena. */
	public static final float MEDO_DO_SILENCIO = 1.0F;
	/** O que sobra no dano além da vida cheia e da absorção (PROPOSTA: o dano é finito, para o CSV das arenas não ganhar 3,4 × 10^38). */
	public static final float DANO_A_MAIS = 1.0F;

	// ---------------------------------------------------------------- a cena no cliente (a D5 (a))

	/** O puxão da câmera para o rosto dela: de 2 a 4 tiques (~0,15 s). */
	public static final int PUXAO_MIN = 2;
	public static final int PUXAO_MAX = 4;
	/**
	 * A luz de bloco do desenho dela no auge da cena (vale só sem o shader). Desligada (0): a leitura nos 3 degraus é a do emissivo na cor da
	 * pele ({@code CamadaDoSusto}, o cliente), a mesma com e sem o shader. As rodadas: com 11 e sem o emissivo, pálida no Mínimo e preta no
	 * Baixo e no Ultra; com 7 e o emissivo cinza, cinza médio no Mínimo e marrom no Ultra. Fica o botão, para o dono.
	 */
	public static final int LUZ_NO_DESENHO = 0;
	/** O emissivo da pele dela no auge da cena (a {@code CamadaDoSusto} do cliente), em vezes a cor da pele (a tinta). PROPOSTA. */
	public static final float EMISSIVO = 1.5F;
	/**
	 * Com um pacote de shader em uso, a compensação da cor do emissivo (R, G, B): o Devils Den Shaders esquenta o emissivo (a 4ª rodada
	 * j3-susto, 28/11/2026: a mesma cor saía R57 G54 B52 no Mínimo e R77 G50 B38 no Ultra, a luma igual: R × 1,35, G × 0,93, B × 0,73); o
	 * inverso, na mesma luma, a deixa o mesmo carvão neutro.
	 */
	public static final float[] COMPENSA_O_SHADER = {0.74F, 1.08F, 1.37F};

	/** O tremor da câmera no fim do susto, em graus, × o {@code screenEffectScale} do jogo (0 desliga). */
	public static final float TREMOR_MIN = 1.5F;
	public static final float TREMOR_MAX = 3.0F;
	/** Sem a tela de morte até tantos tiques depois do fim do susto (o modo de medida, o totem), a cena se desfaz sozinha. */
	public static final int SEM_MORTE = 30;
	/** O teto da cena inteira no cliente (o pacote do fim perdido): depois disso ela se desfaz. */
	public static final int CENA_TETO = 80;

	private ParametrosDoSusto() {
	}

	/**
	 * A cor do emissivo da pele dela (a {@code CamadaDoSusto}): a tinta da pele × o {@link #EMISSIVO} × a fração da cena, e com o shader a
	 * {@link #COMPENSA_O_SHADER}; cada canal até 1. Conta pura.
	 */
	public static float[] corDoEmissivo(float r, float g, float b, float fracao, boolean comShader) {
		float k = EMISSIVO * Math.max(0.0F, Math.min(1.0F, fracao));
		float[] c = {r * k, g * k, b * k};
		for (int i = 0; i < 3; i++) {
			if (comShader) {
				c[i] *= COMPENSA_O_SHADER[i];
			}
			c[i] = Math.max(0.0F, Math.min(1.0F, c[i]));
		}
		return c;
	}
}
