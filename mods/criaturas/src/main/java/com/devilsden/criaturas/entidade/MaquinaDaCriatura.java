package com.devilsden.criaturas.entidade;

/**
 * A MÁQUINA DE ESTADOS da criatura (o pedido da V0, 4.6; o plano da Alpha, 2.1 "O atordoamento no lugar da morte"; os DEGRAUS da V4,
 * pacote 1): conta pura, um tique por vez, testada sem o jogo ({@code MaquinaDaCriaturaTest} da V0 e {@code DegrausDoAtordoadoTest} da
 * V4). A entidade a guarda e sincroniza a fase com o cliente.
 * <p>
 * As passagens:
 * <ul>
 * <li>EMERGINDO ({@link #TIQUES_EMERGINDO}) → a fase pedida depois (a CACA, se o diretor deu a ordem; senão a ESPREITA);</li>
 * <li><b>o dano acumulado</b> ({@link #pedirAtordoado(int)}): ATORDOADA → LEVANTANDO ({@link #TIQUES_LEVANTANDO}) → de volta: a CACA se tem
 * alvo, senão a PROCURA (quem caçava) ou a ESPREITA. "logo em seguida, ela volta a te perseguir" (o dono,
 * {@code docs/design/03-alpha-jogavel.md:41});</li>
 * <li><b>o dano grande</b> ({@link #pedirAtordoadoGrande}): ATORDOADA (a queda) → ENTERRANDO → SUMIDA → EMERGINDO (perto do alvo) → de
 * volta;</li>
 * <li><b>o fogo</b> ({@link #pedirFuga}): FUGINDO (a IA anda: a fuga) → ENTERRANDO → SUMIDA → EMERGINDO → de volta;</li>
 * <li><b>o enterrar e voltar</b> sem atordoado ({@link #enterrarEVoltar}, o abrigo da V4: a saída de emergência, o túnel, as flechas):
 * ENTERRANDO → SUMIDA → EMERGINDO → a fase de antes;</li>
 * <li>a ordem ENTERRAR → ENTERRANDO ({@link #TIQUES_ENTERRANDO}) → sai do mundo (e cancela a volta pedida); a ordem RECOLHER → sai do
 * mundo na hora.</li>
 * </ul>
 * O DEGRAU do atordoado de agora ({@link #degrau()}) diz à entidade que imunidade começa na volta e que marca da volta mudada se escreve.
 * Os tempos são PROPOSTA (o plano, a tabela dos números; a {@code lista-v4p1.md}); a entidade os sorteia e a máquina só os conta.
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

	/** O degrau do atordoado (a V4): o que o causou. */
	public enum Degrau {
		/** nenhum: ela não está voltando de um atordoado (o sair da terra do diretor, o enterrar e voltar do abrigo) */
		NENHUM,
		/** a barra zerou aos poucos: 4 a 8 s caída e o levantar */
		ACUMULADO,
		/** ≥ 40 de dano em ≤ 5 s, ou explosão: cai, se enterra e sai da terra perto do alvo (15 a 30 s ao todo) */
		GRANDE,
		/** o fogo e o calor: grita, foge, se enterra e some (45 a 120 s, −25% a cada vez na noite, mínimo 20 s) */
		FOGO
	}

	/** O que o tique pede à entidade. Saída nova vai no fim. */
	public enum Saida {
		/** nada mudou */
		NADA,
		/** a fase mudou (sincronizar) */
		MUDOU,
		/** o atordoado acumulado acabou e ela começou a levantar (a vida volta cheia; o evento do levantar; a volta mudada) */
		LEVANTOU,
		/**
		 * voltou a andar depois de um atordoado ou de um enterrar (o levantar ou o sair da terra da volta): a imunidade, se ela foi atordoada,
		 * e o alvo de volta, fora da graça ({@code Caca.aoVoltar})
		 */
		VOLTOU,
		/** sair do mundo (o fim do enterrar sem volta) */
		SUMIR,
		/** (a V4) o enterrar acabou e ela SUMIU (a volta pedida): esconder (invisível, sem fogo) */
		ENTERROU,
		/** (a V4) o tempo sumida acabou: pôr no lugar da volta e sair da terra (o EMERGINDO); a vida cheia e a volta mudada, se atordoada */
		REAPARECEU
	}

	private Fase fase = Fase.ESPREITA;
	private int tiques;
	/** A fase de depois do sair da terra e do levantar, se não houver alvo. */
	private Fase depois = Fase.ESPREITA;
	/** (a V4) Os tiques sumida depois do enterrar (0: o enterrar tira do mundo). */
	private int sumidaDepois;
	/** (a V4) Os tiques de enterrar e de sumida depois da queda do dano grande ou da fuga do fogo. */
	private int enterrarDepois;
	/** (a V4) O degrau do atordoado em curso (NENHUM fora dele). */
	private Degrau degrau = Degrau.NENHUM;
	/** (a V4) O sair da terra de agora é a volta de um enterrar pedido (o atordoado ou o abrigo): no fim, VOLTOU. */
	private boolean voltando;

	public Fase fase() {
		return this.fase;
	}

	/** Os tiques que faltam na fase com tempo (o EMERGINDO, a ATORDOADA, o LEVANTANDO, o ENTERRANDO, a FUGINDO, a SUMIDA); 0 nas outras. */
	public int tiques() {
		return this.tiques;
	}

	public Fase depois() {
		return this.depois;
	}

	/** O degrau do atordoado em curso, até a volta (NENHUM fora dele e no enterrar e voltar do abrigo). */
	public Degrau degrau() {
		return this.degrau;
	}

	/** Os tiques sumida que a volta pedida vai ter (0: o enterrar tira do mundo). */
	public int sumidaDepois() {
		return this.sumidaDepois;
	}

	/** Põe a fase direto (o {@code /dd criatura invocar}, o NBT): nas fases com tempo, os tiques dados (ou o tempo de partida, se ≤ 0). */
	public void definir(Fase nova, int tiquesDados) {
		this.fase = nova;
		this.tiques = switch (nova) {
			case EMERGINDO -> tiquesDados > 0 ? tiquesDados : TIQUES_EMERGINDO;
			case ENTERRANDO -> tiquesDados > 0 ? tiquesDados : TIQUES_ENTERRANDO;
			case LEVANTANDO -> tiquesDados > 0 ? tiquesDados : TIQUES_LEVANTANDO;
			case ATORDOADA -> tiquesDados > 0 ? tiquesDados : ATORDOADO_MIN;
			case FUGINDO -> tiquesDados > 0 ? tiquesDados : 40;
			case SUMIDA -> tiquesDados > 0 ? tiquesDados : 400;
			default -> 0;
		};
		if (nova == Fase.CACA || nova == Fase.PROCURA || nova == Fase.ESPREITA) {
			this.depois = nova;
		}
		if (nova == Fase.SUMIDA) {
			this.voltando = true;
		}
	}

	/** Sair da terra (o diretor, ao pôr a criatura): invulnerável e parada pelo tempo do sair. */
	public void emergir() {
		this.fase = Fase.EMERGINDO;
		this.tiques = TIQUES_EMERGINDO;
	}

	/**
	 * Uma ordem do diretor. Devolve verdadeiro se a criatura deve sair do mundo NA HORA (o RECOLHER). Nas fases ocupadas (as paradas e a fuga),
	 * as ordens de andar (RONDAR, CACAR, PROCURAR) ficam para depois; o ENTERRAR e o RECOLHER valem sempre (o ENTERRAR cancela a volta pedida:
	 * o amanhecer a tira do mundo).
	 */
	public boolean ordenar(Ordem ordem) {
		switch (ordem) {
			case RECOLHER -> {
				return true;
			}
			case ENTERRAR -> {
				this.sumidaDepois = 0;
				this.enterrarDepois = 0;
				if (this.fase == Fase.SUMIDA) {
					// já debaixo da terra: sai do mundo no próximo tique
					this.fase = Fase.ENTERRANDO;
					this.tiques = 1;
				} else if (this.fase != Fase.ENTERRANDO) {
					this.fase = Fase.ENTERRANDO;
					this.tiques = TIQUES_ENTERRANDO;
				}
				return false;
			}
			default -> {
				Fase alvo = ordem == Ordem.CACAR ? Fase.CACA : ordem == Ordem.PROCURAR ? Fase.PROCURA : Fase.ESPREITA;
				this.depois = alvo;
				if (!this.fase.ocupada()) {
					this.fase = alvo;
					this.tiques = 0;
				}
				return false;
			}
		}
	}

	/** Pode ser atordoada agora? Não saindo da terra (invulnerável), se enterrando, sumida, fugindo, nem já caída ou levantando. */
	public boolean podeAtordoar() {
		return !this.fase.ocupada();
	}

	/**
	 * O pedido de atordoado do DANO ACUMULADO (a barra zerou). Não vale saindo da terra, se enterrando, sumida, fugindo, nem já atordoada
	 * ou levantando (a mesma pancada não renova o tempo). Devolve se atordoou.
	 */
	public boolean pedirAtordoado(int duracao) {
		if (!this.podeAtordoar()) {
			return false;
		}
		this.guardarODepois();
		this.fase = Fase.ATORDOADA;
		this.tiques = Math.max(1, duracao);
		this.degrau = Degrau.ACUMULADO;
		this.sumidaDepois = 0;
		this.enterrarDepois = 0;
		return true;
	}

	/**
	 * (a V4) O DANO GRANDE: cai ({@code queda} tiques), se enterra ({@link #TIQUES_ENTERRANDO}), some ({@code sumida} tiques) e sai da terra
	 * perto do alvo. As mesmas recusas do {@link #pedirAtordoado(int)}.
	 */
	public boolean pedirAtordoadoGrande(int queda, int sumida) {
		if (!this.podeAtordoar()) {
			return false;
		}
		this.guardarODepois();
		this.fase = Fase.ATORDOADA;
		this.tiques = Math.max(1, queda);
		this.degrau = Degrau.GRANDE;
		this.enterrarDepois = TIQUES_ENTERRANDO;
		this.sumidaDepois = Math.max(1, sumida);
		return true;
	}

	/**
	 * (a V4) O FOGO: foge ({@code fuga} tiques; a IA anda), se enterra, some ({@code sumida} tiques) e sai da terra perto do alvo. O fogo vale
	 * também sobre a criatura caída ou levantando (é a fraqueza: ela grita e foge); não saindo da terra, se enterrando, sumida nem já fugindo.
	 */
	public boolean pedirFuga(int fuga, int sumida) {
		if (this.fase == Fase.EMERGINDO || this.fase == Fase.ENTERRANDO || this.fase == Fase.SUMIDA || this.fase == Fase.FUGINDO) {
			return false;
		}
		if (this.fase.andando()) {
			this.guardarODepois();
		}
		this.fase = Fase.FUGINDO;
		this.tiques = Math.max(1, fuga);
		this.degrau = Degrau.FOGO;
		this.enterrarDepois = TIQUES_ENTERRANDO;
		this.sumidaDepois = Math.max(1, sumida);
		return true;
	}

	/**
	 * (a V4, o abrigo) Se enterra e volta, sem atordoado: ENTERRANDO, SUMIDA ({@code sumida} tiques) e o sair da terra; a fase de antes
	 * volta no fim. Só andando (nas fases ocupadas, recusa). Devolve se começou.
	 */
	public boolean enterrarEVoltar(int sumida) {
		if (this.fase.ocupada()) {
			return false;
		}
		this.depois = this.fase;
		this.fase = Fase.ENTERRANDO;
		this.tiques = TIQUES_ENTERRANDO;
		this.degrau = Degrau.NENHUM;
		this.enterrarDepois = 0;
		this.sumidaDepois = Math.max(1, sumida);
		return true;
	}

	/** Quem caçava volta procurando (se ainda tiver o alvo, volta caçando); quem espreitava, espreitando. */
	private void guardarODepois() {
		if (this.fase == Fase.CACA || this.fase == Fase.PROCURA) {
			this.depois = Fase.PROCURA;
		} else if (this.fase == Fase.ESPREITA) {
			this.depois = Fase.ESPREITA;
		}
	}

	/** (a V4, os testes) Encurta a fase com tempo de agora para {@code tiques} (o GameTest não espera os 45 a 120 s do fogo). */
	public void encurtar(int tiquesNovos) {
		if (this.tiques > tiquesNovos) {
			this.tiques = Math.max(1, tiquesNovos);
		}
	}

	/** Um tique do servidor. {@code temAlvo}: a criatura tem um alvo vivo agora. */
	public Saida tique(boolean temAlvo) {
		switch (this.fase) {
			case EMERGINDO -> {
				if (--this.tiques <= 0) {
					// a ordem dada enquanto saía (o diretor manda CACAR ao pôr); quem procura e já tem o alvo, caça
					this.fase = temAlvo && this.depois == Fase.PROCURA ? Fase.CACA : this.depois;
					this.tiques = 0;
					if (this.voltando) {
						this.voltando = false;
						return Saida.VOLTOU;
					}
					return Saida.MUDOU;
				}
			}
			case ATORDOADA -> {
				if (--this.tiques <= 0) {
					if (this.degrau == Degrau.GRANDE && this.sumidaDepois > 0) {
						// a queda do dano grande acabou: se enterra
						this.fase = Fase.ENTERRANDO;
						this.tiques = Math.max(1, this.enterrarDepois);
						return Saida.MUDOU;
					}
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
			case FUGINDO -> {
				if (--this.tiques <= 0) {
					this.fase = Fase.ENTERRANDO;
					this.tiques = Math.max(1, this.enterrarDepois > 0 ? this.enterrarDepois : TIQUES_ENTERRANDO);
					return Saida.MUDOU;
				}
			}
			case ENTERRANDO -> {
				if (--this.tiques <= 0) {
					if (this.sumidaDepois > 0) {
						this.fase = Fase.SUMIDA;
						this.tiques = this.sumidaDepois;
						this.sumidaDepois = 0;
						this.enterrarDepois = 0;
						this.voltando = true;
						return Saida.ENTERROU;
					}
					this.tiques = 0;
					return Saida.SUMIR;
				}
			}
			case SUMIDA -> {
				if (--this.tiques <= 0) {
					this.fase = Fase.EMERGINDO;
					this.tiques = TIQUES_EMERGINDO;
					return Saida.REAPARECEU;
				}
			}
			default -> {
			}
		}
		return Saida.NADA;
	}

	/** (a V4) A volta acabou (a entidade já leu o {@link #degrau()} no VOLTOU): o degrau volta a NENHUM. */
	public void fecharAVolta() {
		this.degrau = Degrau.NENHUM;
	}
}
