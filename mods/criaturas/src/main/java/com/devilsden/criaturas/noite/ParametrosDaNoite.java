package com.devilsden.criaturas.noite;

/**
 * OS PARÂMETROS DO DIRETOR DA NOITE (a V5, pacote 1, 20/11/2026; a família V-d): todos os números do diretor num lugar só, cada um uma
 * PROPOSTA (o plano da Alpha, 2.1, a tabela "Os números PROPOSTOS"; a lista {@code lista-v5.md}). O pacote 2 (a calibração) os ajusta pelo CSV
 * do registro e pelo jogador sintético, e a tabela dos degraus ({@link #DEGRAUS}) vira um arquivo de dados (uma linha por degrau). O número
 * medido no jogo vale e se anota no doc 21.
 * <p>
 * Os tempos estão em TIQUES (20 por segundo) e as horas no relógio do dia (o {@code dayTime} módulo 24.000, a {@link JanelaDaNoite}); as
 * distâncias em blocos. As perguntas ao dono que seguem o padrão do plano até a resposta, cada uma trocável aqui: a Q11 (a caçada que não
 * para), a Q20 (a contagem e as conquistas), a Q21 (a 1ª noite encenada e o kit), a Q22 (o que cai de noite dura até o dia) e a Q24 (a noite
 * pesada e a atração por ficar).
 */
public final class ParametrosDaNoite {
	public static final int SEGUNDO = 20;

	// ---------------------------------------------------------------- as horas
	/** A mente do diretor começa a olhar o jogador (antes do chamado). */
	public static final int MENTE_DE = 11_700;
	/** O chamado do crepúsculo: um som longe ~60 s antes das 13.000 (a hora de voltar ao abrigo; o som é da V6). */
	public static final int CHAMADO = 11_800;
	/** O presságio da noite pesada: o Medo manda o vento morrer no pôr do sol. */
	public static final int PRESSAGIO = 12_000;
	public static final int PRESSAGIO_SEGURA = 30 * SEGUNDO;
	/** O evento que passou há mais disto (o salto do relógio, o jogador que entrou depois) não dispara atrasado. */
	public static final int ATRASO_MAXIMO = 10 * SEGUNDO;

	// ---------------------------------------------------------------- a contagem e o degrau
	/** A noite que conta vai de 12.600 a 23.459 (10.860 tiques); a sequência só conta a noite com o jogador presente em ≥ 90% dela. */
	public static final int NOITE_DE = JanelaDaNoite.REVELACAO_INICIO;
	public static final int NOITE_ATE = JanelaDaNoite.FIM;
	public static final int TIQUES_DA_NOITE = NOITE_ATE - NOITE_DE + 1;
	public static final double PRESENCA_MINIMA = 0.90;
	/** O título "Noite N" às 13.000; o "Noite N sobrevivida" às 23.459. */
	public static final int TITULO_COMECO = JanelaDaNoite.CACADAS_INICIO;
	public static final int TITULO_FIM = JanelaDaNoite.FIM;
	/** Depois de uma noite em que ela o pegou, a seguinte vem um degrau abaixo, nunca abaixo deste (a N1 encenada é só a 1ª). */
	public static final int DEGRAU_DEPOIS_DA_MORTE_MIN = 2;
	public static final int DEGRAU_MAX = 99;

	// ---------------------------------------------------------------- a revelação (a N1)
	public static final int REVELACAO_DE = 12_650;
	public static final int REVELACAO_ATE = 13_100;
	public static final int REVELACAO_PERTO = 32;
	public static final int REVELACAO_LONGE = 48;
	/** Quanto tempo ela olha o jogador depois de sair da terra, antes de rastejar para o escuro. */
	public static final int REVELACAO_OLHA_MIN = 2 * SEGUNDO;
	public static final int REVELACAO_OLHA_MAX = 3 * SEGUNDO;

	// ---------------------------------------------------------------- os sinais
	public static final int SINAIS_MIN = 4;
	public static final int SINAIS_MAX = 8;
	/** Entre dois sinais (fora o aviso da caçada, que tem hora certa). */
	public static final int SINAIS_ENTRE = 40 * SEGUNDO;
	/** O alarme falso (nenhuma criatura dele no mundo nem chegando em 60 s): no máximo 1 a cada 2 a 3 min. */
	public static final int FALSO_ENTRE_MIN = 120 * SEGUNDO;
	public static final int FALSO_ENTRE_MAX = 180 * SEGUNDO;
	/** O sinal antes do vulto e da espreitadora (o precursor). */
	public static final int PRECURSOR_MIN = 10 * SEGUNDO;
	public static final int PRECURSOR_MAX = 40 * SEGUNDO;
	/** O sinal com uma criatura chegando dentro disto não é alarme falso. */
	public static final int IMINENTE = 60 * SEGUNDO;
	public static final int SINAIS_ATE = 22_800;
	/** O sinal do mundo nasce a esta distância do jogador (a porta, o metal, os cacos, o móvel que cai). */
	public static final int SINAL_PERTO = 16;
	public static final int SINAL_LONGE = 40;

	// ---------------------------------------------------------------- os vultos
	public static final int VULTO_PERTO = 24;
	public static final int VULTO_LONGE = 64;
	/** À vista de 2 a 8 s: o sair da terra (2,46 s) e o olhar. */
	public static final int VULTO_OLHA_MIN = 0;
	public static final int VULTO_OLHA_MAX = 5 * SEGUNDO + 10;
	public static final int VULTOS_ENTRE = 60 * SEGUNDO;
	/** O 1º vulto vem depois da 1ª pista, e o último ao menos isto antes do aviso da caçada. */
	public static final int VULTO_DEPOIS_DA_PISTA = 10 * SEGUNDO;
	public static final int VULTO_ANTES_DA_CACADA = 20 * SEGUNDO;
	public static final int VULTOS_ATE = 22_000;
	/** A saída andando: se em 10 s ela não saiu da vista, se enterra ali mesmo. */
	public static final int SAIDA_MAX = 10 * SEGUNDO;
	/** Fora da vista de todos por isto, ela sai do mundo (nunca some à vista). */
	public static final int FORA_DA_VISTA = SEGUNDO;
	/** A velocidade da saída (× a velocidade dela): um rastejar devagar. */
	public static final double SAIDA_VELOCIDADE = 0.6;
	/** A busca do lugar da encenação: até tantos tiques. */
	public static final int ENCENAR_BUSCA = 3 * SEGUNDO;

	// ---------------------------------------------------------------- a caçada
	/** O lugar de nascer: a 24 a 64 blocos, fora da vista; nunca a menos de 16 (a regra), e a ≥ 24 do ponto de nascer do mundo. */
	public static final int NASCER_PERTO = 24;
	public static final int NASCER_LONGE = 64;
	public static final int NUNCA_A_MENOS_DE = 16;
	public static final double LONGE_DO_PONTO_DE_NASCER = 24.0;
	/** O aviso antes de ela nascer: ≥ 5 s de pista antes de ela chegar a < 16 (o som longe; o Medo em ~80% das caçadas). */
	public static final int AVISO_MIN = 5 * SEGUNDO;
	public static final int AVISO_MAX = 12 * SEGUNDO;
	public static final double AVISO_COM_MEDO = 0.80;
	public static final float MEDO_AVISO = 0.85F;
	/** O Medo do aviso segura até ela chegar a < 16, ou isto depois de nascer. */
	public static final int AVISO_SEGURA_DEPOIS = 12 * SEGUNDO;
	public static final double CHEGOU = 16.0;
	/** A 2ª e a 3ª caçadoras nascem tanto depois da anterior. */
	public static final int OUTRA_DEPOIS_MIN = 30 * SEGUNDO;
	public static final int OUTRA_DEPOIS_MAX = 90 * SEGUNDO;
	public static final int CACADORAS_TETO = 3;
	/** A espreitadora (da N5) nasce tanto depois das 13.000 (e depois da 1ª pista). */
	public static final int ESPREITA_DE = 60 * SEGUNDO;
	public static final int ESPREITA_ATE = 180 * SEGUNDO;
	/** As duas da N8: nunca as duas a < 24 blocos do jogador; a mais longe fica contida, com a pista a 28 a 40. */
	public static final int CONTIDA_DESDE = 8;
	public static final double CONTIDA_PERTO = 24.0;
	public static final double CONTIDA_PISTA_PERTO = 28.0;
	public static final double CONTIDA_PISTA_LONGE = 40.0;
	/** A que sumiu do mundo (o chunk descarregou, a saída de emergência da V4) volta depois disto × (1 + intensidade/100). */
	public static final int VOLTA_MIN = 10 * SEGUNDO;
	public static final int VOLTA_MAX = 30 * SEGUNDO;
	/** O aviso curto da volta. */
	public static final int REAVISO = 5 * SEGUNDO;
	/** Sem lugar para nascer nisto, o diretor pede de novo. */
	public static final int NASCER_ESPERA = 15 * SEGUNDO;

	// ---------------------------------------------------------------- a caçada de ensino (a N1)
	/** Ela nasce de 180 a 360 s depois das 13.000; dura 15 a 25 s; o golpe de 2 a 3. */
	public static final int ENSINO_DE = 180 * SEGUNDO;
	public static final int ENSINO_ATE = 360 * SEGUNDO;
	public static final int ENSINO_DURA_MIN = 15 * SEGUNDO;
	public static final int ENSINO_DURA_MAX = 25 * SEGUNDO;
	public static final int ENSINO_GOLPE_MIN = 2;
	public static final int ENSINO_GOLPE_MAX = 3;
	/** Acaba quando o jogador quebra a vista: ≥ 4 s sem a linha livre, a ≥ 12 blocos. */
	public static final int ENSINO_VISTA_QUEBRADA = 4 * SEGUNDO;
	public static final double ENSINO_LONGE = 12.0;

	// ---------------------------------------------------------------- a pista dosada
	/** A região que o diretor dá à que perdeu o jogador: a 12 + 12 × intensidade/100 blocos dele (nunca o bloco). */
	public static final double PISTA_PERTO = 12.0;
	public static final double PISTA_LONGE = 24.0;
	/** O intervalo até a pista: de 8 a 20 s × (1 + intensidade/100); renovada a cada 15 a 30 s enquanto ela procura. */
	public static final int PISTA_INTERVALO_MIN = 8 * SEGUNDO;
	public static final int PISTA_INTERVALO_MAX = 20 * SEGUNDO;
	public static final int PISTA_RENOVA_MIN = 15 * SEGUNDO;
	public static final int PISTA_RENOVA_MAX = 30 * SEGUNDO;

	// ---------------------------------------------------------------- a intensidade (0 a 100)
	public static final float INTENSIDADE_MAX = 100F;
	public static final float INT_POR_VIDA = 2F;
	public static final float INT_VISTA_PERTO = 10F;
	public static final float INT_CACADA = 1F;
	public static final float INT_QUASE_GOLPE = 15F;
	public static final float INT_SEM_CRIATURA = -1.5F;
	public static final double INT_PERTO = 16.0;
	public static final double INT_LONGE = 32.0;
	public static final int INT_VISTA_A_CADA = 10 * SEGUNDO;
	public static final int INT_QUASE_A_CADA = 5 * SEGUNDO;
	/** O quase-golpe: a caçadora a ≤ 2,5 blocos e o jogador sem perder vida naquele segundo. */
	public static final double QUASE_GOLPE = 2.5;

	// ---------------------------------------------------------------- o Medo (o nível ao cliente, a S2 lê)
	public static final float MEDO_PRESSAGIO = 0.9F;
	public static final float MEDO_QUEDA = 0.7F;
	public static final int QUEDAS_MAX = 2;
	public static final int QUEDA_MIN = 4 * SEGUNDO;
	public static final int QUEDA_MAX = 8 * SEGUNDO;
	public static final int QUEDAS_ENTRE = 180 * SEGUNDO;
	public static final float MEDO_CACADA_BASE = 0.4F;
	public static final float MEDO_CACADA_INTENSIDADE = 0.6F;
	public static final int MEDO_CACADA_SEGURA = 2 * SEGUNDO;
	/** Só se manda a subida de pelo menos isto; a descida é a queda do próprio cliente. */
	public static final float MEDO_SUBIDA = 0.05F;

	// ---------------------------------------------------------------- os pulsos de Escuridão (só no auge)
	public static final float ESCURIDAO_INTENSIDADE = 85F;
	public static final double ESCURIDAO_PERTO = 12.0;
	public static final int ESCURIDAO_MIN = 3 * SEGUNDO;
	public static final int ESCURIDAO_MAX = 5 * SEGUNDO;
	public static final int ESCURIDAO_ENTRE = 45 * SEGUNDO;

	// ---------------------------------------------------------------- a noite pesada
	public static final int PESADA_DESDE = 4;
	/** A 1ª pesada vem de 0 a 4 noites contadas depois de chegar à N4; depois, 1 a cada 5 a 9 (nunca seguidas). */
	public static final int PESADA_PRIMEIRA_ATE = 4;
	public static final int PESADA_A_CADA_MIN = 5;
	public static final int PESADA_A_CADA_MAX = 9;
	/** O roer 30% mais rápido na noite pesada (a V4 lê). */
	public static final double ROER_NA_PESADA = 1.3;

	// ---------------------------------------------------------------- a dificuldade (o id do Difficulty do jogo)
	public static final int PACIFICO = 0;
	public static final int FACIL = 1;
	public static final int NORMAL = 2;
	public static final int DIFICIL = 3;
	/** O Fácil: −30% de caçadas e +30% de atordoado (a V4 lê); o Difícil: a escalada um degrau à frente. */
	public static final double FACIL_CACADAS = 0.7;
	public static final double FACIL_ATORDOADO = 1.3;
	public static final int DIFICIL_DEGRAUS = 1;

	// ---------------------------------------------------------------- o grupo e a atração por ficar
	public static final double GRUPO_PERTO = 16.0;
	public static final double ATRACAO_PERTO = 64.0;
	public static final int ATRACAO_TETO = 2;

	// ---------------------------------------------------------------- a seleção pelo contexto e a memória
	public static final int CANDIDATAS = 16;
	/** No interior, a pegada (a largura dela) ≤ 1,5 × a largura do corredor. */
	public static final double PEGADA_POR_CORREDOR = 1.5;
	/** A silenciosa nunca na N1 e na N2. */
	public static final int SILENCIOSA_DESDE = 3;
	/** O jogador no alto: os pés ≥ 4 blocos acima do chão em volta. */
	public static final int NO_ALTO = 4;
	/** As assinaturas vistas guardadas por jogador (8 bytes cada). */
	public static final int MEMORIA_TETO = 4096;

	// ---------------------------------------------------------------- o kit da 1ª noite e o que cai de noite
	public static final int KIT_TOCHAS = 4;
	public static final int KIT_PAES = 2;
	/** Os itens que caíram agora (a idade até isto) são os da morte. */
	public static final int ITEM_DA_MORTE_IDADE = 2;
	public static final double ITEM_DA_MORTE_RAIO = 3.0;

	// ---------------------------------------------------------------- as conquistas
	/** Ela voltou e O fogo: os jogadores até esta distância dela. */
	public static final double CONQUISTA_PERTO = 32.0;
	/** No escuro: a caçada que conta tem ao menos isto. */
	public static final int NO_ESCURO_CACADA_MIN = 10 * SEGUNDO;

	/**
	 * Um degrau da escalada (o padrão da 1.2 do plano): a 1ª pista (s depois das 13.000), os vultos, a chance de caçada, o nascer da 1ª
	 * caçadora (s depois das 13.000), quantas caçam e se há a espreitadora. A noite pesada soma uma caçadora (o teto 3).
	 */
	public record Degrau(int n, int primeiraPistaMin, int primeiraPistaMax, int vultosMin, int vultosMax, double chanceDeCacada,
			int cacadaMin, int cacadaMax, int cacadoras, boolean espreita) {
	}

	/**
	 * A tabela dos degraus (o plano, 2.1, "as caçadas"): N1 a de ensino (100%) e a revelação; N2 com caçada em ~70%; da N3, uma por noite; da
	 * N4, a noite pesada (1 em 5 a 9: 2 caçando); da N5, +1 espreitando; da N8, 2 caçando. Acima da N8, a da N8.
	 */
	static final Degrau[] DEGRAUS = {
			new Degrau(1, 60, 150, 1, 2, 0.0, 0, 0, 0, false),
			new Degrau(2, 60, 150, 1, 3, 0.70, 240, 360, 1, false),
			new Degrau(3, 30, 90, 1, 3, 1.0, 180, 300, 1, false),
			new Degrau(4, 30, 90, 1, 3, 1.0, 150, 300, 1, false),
			new Degrau(5, 30, 90, 1, 3, 1.0, 150, 300, 1, true),
			new Degrau(6, 30, 90, 1, 3, 1.0, 150, 300, 1, true),
			new Degrau(7, 30, 90, 1, 3, 1.0, 150, 300, 1, true),
			new Degrau(8, 30, 90, 1, 3, 1.0, 150, 300, 2, true) };

	private ParametrosDaNoite() {
	}

	/** O degrau n (abaixo de 1, o 1; acima do último, o último). */
	public static Degrau degrau(int n) {
		return DEGRAUS[Math.max(1, Math.min(DEGRAUS.length, n)) - 1];
	}
}
