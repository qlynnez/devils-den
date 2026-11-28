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
	/**
	 * O bote ao rosto: até ~1,2 bloco dele (de centro a centro, no chão), na velocidade do bote dela (7,0 a 7,5 blocos/s, o genoma); × a escala
	 * dela acima de 1 (a gigante para mais longe: a 6ª rodada, 28/11/2026, achou o olho dele dentro da de cabeça pendurada). A folga também.
	 */
	public static final double ROSTO = 1.2;
	/** O teto do bote (o da investida): sem chegar ao rosto nem ao alcance do golpe nesse tempo, ela volta à investida. */
	public static final int BOTE_TETO = 30;
	/** O alcance em que o bote que não chegou ao rosto ainda vira o susto (o do golpe, com a linha do golpe). */
	public static final double ALCANCE = 2.2;
	/**
	 * O susto, ela de pé no rosto dele: de 8 a 14 tiques (0,4 a 0,7 s). Daqui só o fogo nela salva: a pancada fere e não atordoa (o
	 * {@code Caca.noSusto}), o abrigo não interrompe a meta, e o alvo fica nele.
	 */
	public static final int SUSTO_MIN = 8;
	public static final int SUSTO_MAX = 14;
	/**
	 * O recobrar, de 10 a 20 tiques: depois do bote que não chegou e do susto que não matou (o totem, o modo de medida), o passo RECOBRAR da
	 * meta (ela só segue, na velocidade da caça: sem evento, sem aviso, sem golpe) e, no fim dele, o susto reabre se as condições batem (a
	 * revisão independente, 28/11/2026: antes, a meta parava, e a investida avisava, dava o bote e golpeava no escuro nesse tempo). Depois da
	 * luz, da linha cortada, da fogueira e do abrigo, nenhum susto novo dela nesse tempo (a investida volta, como antes).
	 */
	public static final int RECOBRAR_MIN = 10;
	public static final int RECOBRAR_MAX = 20;
	/**
	 * A folga do abrir (PROPOSTA, 28/11/2026): o susto abre até tanto além do alcance do aviso da investida (7 blocos; 5 contra quem foge; 9
	 * com a presença estourada). A investida tica a cada tique, e o {@code GoalSelector} só troca de meta nos tiques pares: sem a folga, ela
	 * chegava ao alcance num tique ímpar e avisava (o giro, o evento 102: o alarme que todos ouvem) um tique antes de o susto abrir. Com 0,6
	 * bloco, nem a caça mais rápida (5,8 blocos/s) contra quem corre para ela (5,6) fecha a folga num tique.
	 */
	public static final double FOLGA_DO_ABRIR = 0.6;
	/** Com a presença estourada, a investida avisa até 2 blocos além do alcance de sempre (o forçado do {@code MetaDaInvestida.aproximar}). */
	public static final double FORCADO_A_MAIS = 2.0;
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

	/**
	 * A GUARDA DA MIRA (a revisão independente, 28/11/2026; PROPOSTA): a câmera mira o meio da cabeça dela, mas o bote para a 1,2 bloco dele
	 * (de centro a centro) qualquer que seja a escala, e numa gigante (até 1,40), com a cabeça pendurada ou o tronco quebrado para a frente, a
	 * cabeça fica debaixo do olho dele ou passa dele: o giro, a conta de um vetor quase nulo, rodava a imagem, ou a câmera virava para a nuca.
	 * Então a cabeça conta pelo menos {@link #MIRA_FRENTE} à frente do olho, no rumo dela (do olho ao meio do corpo dela, no chão), com o
	 * desvio de lado e a altura de verdade; a inclinação, até ±{@link #MIRA_INCLINA} graus.
	 */
	public static final double MIRA_FRENTE = 0.35;
	public static final float MIRA_INCLINA = 75.0F;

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
	 * O quanto a cabeça dela fica à frente do olho dele, no rumo dela (do olho ao meio do corpo, no chão), em blocos: negativo, a cabeça passou
	 * do olho. {@link Double#NaN} com o corpo dela em cima do olho (sem rumo). Conta pura (a medida da rodada e do teste).
	 */
	public static double cabecaAFrente(double olhoX, double olhoZ, double cabecaX, double cabecaZ, double corpoX, double corpoZ) {
		double bx = corpoX - olhoX;
		double bz = corpoZ - olhoZ;
		double b = Math.sqrt(bx * bx + bz * bz);
		if (b < 1.0E-4) {
			return Double.NaN;
		}
		return ((cabecaX - olhoX) * bx + (cabecaZ - olhoZ) * bz) / b;
	}

	/**
	 * A MIRA DA CÂMERA no rosto dela: o giro e a inclinação do jogo (em graus: o giro 0 olha para +z, a inclinação positiva olha para baixo),
	 * do olho dele à cabeça dela, com a guarda ({@link #MIRA_FRENTE}, {@link #MIRA_INCLINA}). Conta pura.
	 */
	public static float[] mira(double olhoX, double olhoY, double olhoZ, double cabecaX, double cabecaY, double cabecaZ, double corpoX,
			double corpoZ) {
		double dx = cabecaX - olhoX;
		double dy = cabecaY - olhoY;
		double dz = cabecaZ - olhoZ;
		double frente = cabecaAFrente(olhoX, olhoZ, cabecaX, cabecaZ, corpoX, corpoZ);
		if (!Double.isNaN(frente) && frente < MIRA_FRENTE) {
			// a cabeça debaixo do olho ou além dele: o rumo dela com a frente mínima, o desvio de lado e a altura como estão
			double bx = corpoX - olhoX;
			double bz = corpoZ - olhoZ;
			double b = Math.sqrt(bx * bx + bz * bz);
			bx /= b;
			bz /= b;
			double ladoX = dx - bx * frente;
			double ladoZ = dz - bz * frente;
			dx = bx * MIRA_FRENTE + ladoX;
			dz = bz * MIRA_FRENTE + ladoZ;
		}
		float giro = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
		float inclina = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
		return new float[] {giro, Math.max(-MIRA_INCLINA, Math.min(MIRA_INCLINA, inclina))};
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
