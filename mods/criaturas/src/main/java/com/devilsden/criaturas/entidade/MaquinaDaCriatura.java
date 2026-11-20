package com.devilsden.criaturas.entidade;

/**
 * A MÁQUINA DE ESTADOS mínima da criatura (o pedido da V0, 4.6; o plano da Alpha, 2.1 "O atordoamento no lugar da morte"): conta pura, um
 * tique por vez, testada sem o jogo ({@code MaquinaDaCriaturaTest}). A entidade a guarda e sincroniza a fase com o cliente.
 * <p>
 * As passagens:
 * <ul>
 * <li>EMERGINDO ({@link #TIQUES_EMERGINDO}) → a fase pedida depois (a CACA, se o diretor deu a ordem; senão a ESPREITA);</li>
 * <li>qualquer fase andando → ATORDOADA quando a barra zera ({@link #pedirAtordoado(int)}); ATORDOADA → LEVANTANDO
 * ({@link #TIQUES_LEVANTANDO}) → de volta: a CACA se tem alvo, senão a PROCURA (quem caçava) ou a ESPREITA. "logo em seguida, ela volta
 * a te perseguir" (o dono, {@code docs/design/03-alpha-jogavel.md:41});</li>
 * <li>a ordem ENTERRAR → ENTERRANDO ({@link #TIQUES_ENTERRANDO}) → sai do mundo; a ordem RECOLHER → sai do mundo na hora.</li>
 * </ul>
 * Os tempos são PROPOSTA (o plano, a tabela dos números); a V4 põe os degraus do atordoado (o dano grande, o fogo, o sol) e a imunidade.
 */
public final class MaquinaDaCriatura {
	/** Sair da terra: 2,46 s (a ação do trailer, o plano 2.1 "As animações"). */
	public static final int TIQUES_EMERGINDO = 49;
	/** Se enterrar: 2 s. */
	public static final int TIQUES_ENTERRANDO = 40;
	/** O levantar de 1 s antes de voltar. */
	public static final int TIQUES_LEVANTANDO = 20;
	/** O atordoado do dano acumulado: de 4 a 8 s. */
	public static final int ATORDOADO_MIN = 80;
	public static final int ATORDOADO_MAX = 160;

	/** O que o tique pede à entidade. */
	public enum Saida {
		/** nada mudou */
		NADA,
		/** a fase mudou (sincronizar) */
		MUDOU,
		/** o atordoado acabou e ela começou a levantar (a vida volta cheia; o evento do levantar) */
		LEVANTOU,
		/** levantou e voltou a andar */
		VOLTOU,
		/** sair do mundo (o fim do enterrar) */
		SUMIR
	}

	private Fase fase = Fase.ESPREITA;
	private int tiques;
	/** A fase de depois do sair da terra e do levantar, se não houver alvo. */
	private Fase depois = Fase.ESPREITA;

	public Fase fase() {
		return this.fase;
	}

	/** Os tiques que faltam na fase com tempo (o EMERGINDO, a ATORDOADA, o LEVANTANDO, o ENTERRANDO); 0 nas outras. */
	public int tiques() {
		return this.tiques;
	}

	public Fase depois() {
		return this.depois;
	}

	/** Põe a fase direto (o {@code /dd criatura invocar}, o NBT): nas fases com tempo, os tiques dados (ou o tempo de partida, se ≤ 0). */
	public void definir(Fase nova, int tiquesDados) {
		this.fase = nova;
		this.tiques = switch (nova) {
			case EMERGINDO -> tiquesDados > 0 ? tiquesDados : TIQUES_EMERGINDO;
			case ENTERRANDO -> tiquesDados > 0 ? tiquesDados : TIQUES_ENTERRANDO;
			case LEVANTANDO -> tiquesDados > 0 ? tiquesDados : TIQUES_LEVANTANDO;
			case ATORDOADA -> tiquesDados > 0 ? tiquesDados : ATORDOADO_MIN;
			default -> 0;
		};
		if (nova == Fase.CACA || nova == Fase.PROCURA || nova == Fase.ESPREITA) {
			this.depois = nova;
		}
	}

	/** Sair da terra (o diretor, ao pôr a criatura): invulnerável e parada pelo tempo do sair. */
	public void emergir() {
		this.fase = Fase.EMERGINDO;
		this.tiques = TIQUES_EMERGINDO;
	}

	/**
	 * Uma ordem do diretor. Devolve verdadeiro se a criatura deve sair do mundo NA HORA (o RECOLHER). Nas fases paradas, as ordens de andar
	 * (RONDAR, CACAR, PROCURAR) ficam para depois; o ENTERRAR e o RECOLHER valem sempre.
	 */
	public boolean ordenar(Ordem ordem) {
		switch (ordem) {
			case RECOLHER -> {
				return true;
			}
			case ENTERRAR -> {
				if (this.fase != Fase.ENTERRANDO) {
					this.fase = Fase.ENTERRANDO;
					this.tiques = TIQUES_ENTERRANDO;
				}
				return false;
			}
			default -> {
				Fase alvo = ordem == Ordem.CACAR ? Fase.CACA : ordem == Ordem.PROCURAR ? Fase.PROCURA : Fase.ESPREITA;
				this.depois = alvo;
				if (!this.fase.parada()) {
					this.fase = alvo;
					this.tiques = 0;
				}
				return false;
			}
		}
	}

	/**
	 * O pedido de atordoado (a barra zerou). Não vale saindo da terra (invulnerável), se enterrando, nem já atordoada (a mesma pancada não
	 * renova o tempo: a V4 põe a imunidade de 8 a 15 s). Devolve se atordoou.
	 */
	public boolean pedirAtordoado(int duracao) {
		if (this.fase == Fase.EMERGINDO || this.fase == Fase.ENTERRANDO || this.fase == Fase.ATORDOADA) {
			return false;
		}
		if (this.fase == Fase.CACA || this.fase == Fase.PROCURA) {
			// quem caçava volta procurando (se ainda tiver o alvo, volta caçando)
			this.depois = Fase.PROCURA;
		} else if (this.fase == Fase.ESPREITA) {
			this.depois = Fase.ESPREITA;
		}
		this.fase = Fase.ATORDOADA;
		this.tiques = Math.max(1, duracao);
		return true;
	}

	/** Um tique do servidor. {@code temAlvo}: a criatura tem um alvo vivo agora. */
	public Saida tique(boolean temAlvo) {
		switch (this.fase) {
			case EMERGINDO -> {
				if (--this.tiques <= 0) {
					// a ordem dada enquanto saía (o diretor manda CACAR ao pôr); quem procura e já tem o alvo, caça
					this.fase = temAlvo && this.depois == Fase.PROCURA ? Fase.CACA : this.depois;
					this.tiques = 0;
					return Saida.MUDOU;
				}
			}
			case ATORDOADA -> {
				if (--this.tiques <= 0) {
					this.fase = Fase.LEVANTANDO;
					this.tiques = TIQUES_LEVANTANDO;
					return Saida.LEVANTOU;
				}
			}
			case LEVANTANDO -> {
				if (--this.tiques <= 0) {
					this.fase = temAlvo ? Fase.CACA : this.depois;
					this.tiques = 0;
					return Saida.VOLTOU;
				}
			}
			case ENTERRANDO -> {
				if (--this.tiques <= 0) {
					this.tiques = 0;
					return Saida.SUMIR;
				}
			}
			default -> {
			}
		}
		return Saida.NADA;
	}
}
