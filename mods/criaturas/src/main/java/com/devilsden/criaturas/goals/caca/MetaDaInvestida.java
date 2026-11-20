package com.devilsden.criaturas.goals.caca;

import java.util.EnumSet;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.EventosDaCriatura;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.entidade.Visao;
import com.devilsden.criaturas.noite.ConquistasDaNoite;
import com.devilsden.criaturas.percepcao.Percepcao;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * A INVESTIDA: a caça de perto (a V4, pacote 1, a família V-e; o plano da Alpha, 2.1 "A noite como jogo", item 4; a crítica do terror, A4;
 * a {@code lista-v4p1.md}, M-01, M-05 a M-10). Roda na fase CACA, com um alvo vivo. Os passos:
 * <ul>
 * <li><b>APROXIMAR:</b> vendo, segue o jogador na velocidade da caça (freada na luz); sem ver, vai ao último ponto conhecido e procura em
 * volta. De 3 a 7 blocos, com a linha livre e fora do facho: o AVISO. Encostada: o golpe, 1 a cada 20 a 30 tiques.</li>
 * <li><b>O FACHO:</b> a luz na mão afasta só no cone de ±35° do olhar e a ≤ 8 blocos: RECUAR (20 a 40 tiques, a marca RECUANDO, o evento
 * 104), depois o FLANQUEAR. Quem a encara com a luz a ≤ 12 blocos é flanqueado sem ela entrar no facho.</li>
 * <li><b>FLANQUEAR:</b> circula a 4 a 6 blocos dele, sempre fora do cone, para as costas (≥ 100° do olhar); nas costas, o AVISO.</li>
 * <li><b>AVISO</b> (12 a 20 tiques: 0,6 a 1,0 s): parada, de frente, o evento 102 (o giro); então o BOTE (o evento 100): a 7,0 a 7,5
 * blocos/s em linha reta por 20 a 30 tiques ou até encostar; o golpe do bote desarma o escudo ({@code canDisableShield}). A corredora dá
 * dois botes seguidos. Depois, RECOBRAR (10 a 20 tiques).</li>
 * <li><b>A PRESENÇA</b> estourada (20 a 40 s à vista a menos de 12 blocos): o aviso e o bote mesmo no facho.</li>
 * <li><b>Os temperamentos:</b> a que espreita, vista a mais de 6 blocos, recua para fora da vista e flanqueia; a paciente, vista, fica a 10
 * a 14 blocos e só chega quando ele não a vê (ou a presença estoura).</li>
 * </ul>
 * Os números são PROPOSTA; a V5 os calibra pelo medido.
 */
public final class MetaDaInvestida extends Goal {
	/** Os passos da investida. */
	public enum Passo {
		APROXIMAR, RECUAR, FLANQUEAR, AVISO, BOTE, RECOBRAR
	}

	public static final double BOTE_DE = 3.0;
	public static final double BOTE_ATE = 7.0;
	/**
	 * Contra quem FOGE (a calibração da V5-p2, 20/11/2026): o aviso ANDANDO (ela segue na velocidade da caça; o giro, o evento 102, avisa do
	 * mesmo jeito) a até 5 blocos, e nenhum recobrar parado depois do bote. O aviso parado e o recobrar, só contra quem não foge.
	 */
	public static final double BOTE_EM_QUEM_FOGE = 5.0;
	/**
	 * Quem foge e é alcançado (o bote ou o golpe encostou): ela SOLTA a presa ferida por 1 a 2 s e volta à caça (o pico e o bastidor). Sem
	 * isso, contra o corredor cansado (a fome em 6: anda a 4,3 blocos/s) os golpes vinham em série, a cada 1 a 1,5 s, e o corredor morria em
	 * 36% das caçadas (a meta, 10 a 25%; a arena da V5-p2, 20/11/2026).
	 */
	public static final int SOLTAR_MIN = 20;
	public static final int SOLTAR_MAX = 40;
	public static final int AVISO_MIN = 12;
	public static final int AVISO_MAX = 20;
	public static final int BOTE_MIN = 20;
	public static final int BOTE_MAX = 30;
	public static final int RECOBRAR_MIN = 10;
	public static final int RECOBRAR_MAX = 20;
	public static final int RECUO_MIN = 20;
	public static final int RECUO_MAX = 40;
	/** Entre um recuo do facho e outro: de 3 a 5 s. */
	public static final int RECUO_INTERVALO_MIN = 60;
	public static final int RECUO_INTERVALO_MAX = 100;
	/** O raio do flanco (4 a 6 blocos) e o "nas costas" (≥ 100° do olhar dele). */
	public static final double FLANCO_RAIO = 5.0;
	public static final double NAS_COSTAS = 100.0;
	/** Ainda na frente dele (a menos de 70° do olhar), ela passa pelo lado a 9 blocos, fora do alcance do facho (8). */
	public static final double FLANCO_LADO_DESDE = 70.0;
	public static final double FLANCO_RAIO_DE_FORA = 9.0;
	public static final int FLANCO_TETO = 200;
	/** Quem a encara com a luz a até 12 blocos é flanqueado. */
	public static final double ENCARA_ATE = 12.0;
	/** O alcance do golpe (o corpo passa da caixa). */
	public static final double ALCANCE_DO_GOLPE = 2.2;
	public static final int GOLPE_MIN = 20;
	public static final int GOLPE_MAX = 30;
	/** A que espreita: vista a mais de 6 blocos, sai da vista. */
	public static final double ESPREITA_DE = 6.0;
	/** A paciente: vista, fica a 10 a 14 blocos. */
	public static final double PACIENTE_PERTO = 10.0;
	public static final int PACIENTE_LONGE = 14;

	private final CriaturaDoVirus c;
	private Passo passo = Passo.APROXIMAR;
	private long ate;
	private long proximoGolpe;
	private int botesSeguidos;
	private long trocaDePonto;
	private boolean forcado;
	/** O aviso de agora é andando (o alvo foge). */
	private boolean avisoAndando;
	/** O lado do flanco escolhido (+1, −1; 0 antes do 1º). */
	private double lado;

	public MetaDaInvestida(CriaturaDoVirus criatura) {
		this.c = criatura;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	@Override
	public boolean canUse() {
		LivingEntity alvo = this.c.getTarget();
		return this.c.caca().livre() && this.c.fase() == Fase.CACA && alvo != null && alvo.isAlive() && alvo.level() == this.c.level();
	}

	@Override
	public boolean canContinueToUse() {
		return this.canUse();
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void start() {
		this.mudar(Passo.APROXIMAR, 0);
		this.botesSeguidos = 0;
		this.lado = 0.0;
	}

	@Override
	public void stop() {
		this.c.caca().setEmBote(false);
		this.c.caca().pararANavegacao();
		this.passo = Passo.APROXIMAR;
	}

	/** O passo de agora (o {@code /dd} e os testes). */
	public Passo passo() {
		return this.passo;
	}

	private long agora() {
		return this.c.level().getGameTime();
	}

	private void mudar(Passo novo, int tiques) {
		this.passo = novo;
		this.ate = this.agora() + tiques;
	}

	@Override
	public void tick() {
		LivingEntity alvo = this.c.getTarget();
		if (alvo == null) {
			return;
		}
		Caca caca = this.c.caca();
		RandomSource r = this.c.getRandom();
		long t = this.agora();
		Player jogador = alvo instanceof Player p ? p : null;
		boolean ve = caca.alvoVisto();
		double dist = this.c.distanceTo(alvo);
		if (ve || this.passo == Passo.AVISO || this.passo == Passo.BOTE) {
			this.c.getLookControl().setLookAt(alvo, 30.0F, 30.0F);
		}
		switch (this.passo) {
			case APROXIMAR -> this.aproximar(alvo, jogador, ve, dist, caca, r, t);
			case RECUAR -> {
				if (t >= this.ate) {
					this.mudar(Passo.FLANQUEAR, FLANCO_TETO);
				} else if (this.c.getNavigation().isDone()) {
					this.fugirDe(alvo.position(), caca.modificadorDaCaca());
				}
			}
			case FLANQUEAR -> this.flanquear(alvo, jogador, dist, caca, r, t);
			case AVISO -> {
				if (this.avisoAndando) {
					// quem foge: o aviso andando, atrás dele, na velocidade da caça
					if (t >= this.trocaDePonto) {
						this.c.getNavigation().moveTo(alvo, caca.modificadorDaCaca());
						this.trocaDePonto = t + 4;
					}
				} else {
					this.c.caca().pararANavegacao();
				}
				if (t >= this.ate) {
					this.comecarBote(caca, r);
				}
			}
			case BOTE -> {
				this.c.getMoveControl().setWantedPosition(alvo.getX(), alvo.getY(), alvo.getZ(), caca.modificador(caca.numeros().bote()));
				if (dist <= ALCANCE_DO_GOLPE) {
					this.golpear(alvo, t, r, true);
					this.botesSeguidos++;
					if (caca.alvoFoge()) {
						// quem foge e foi alcançado: ela solta a presa ferida
						this.soltar(caca, r);
					} else if (caca.jeito() == JeitoDaCaca.CORREDORA && this.botesSeguidos < 2) {
						// a corredora: o 2º bote logo em seguida, com um aviso curto
						caca.setEmBote(false);
						this.avisoAndando = caca.alvoFoge();
						this.mudar(Passo.AVISO, AVISO_MIN / 2);
						caca.marcarAviso();
						this.c.emitir(EventosDaCriatura.GIRO);
					} else {
						this.recobrar(caca, r);
					}
				} else if (t >= this.ate) {
					this.recobrar(caca, r);
				}
			}
			case RECOBRAR -> {
				this.c.caca().pararANavegacao();
				if (t >= this.ate) {
					this.botesSeguidos = 0;
					this.mudar(Passo.APROXIMAR, 0);
				}
			}
		}
	}

	private void aproximar(LivingEntity alvo, Player jogador, boolean ve, double dist, Caca caca, RandomSource r, long t) {
		this.forcado = caca.presencaEstourou();
		if (!ve) {
			// sem ver: o último ponto conhecido, e em volta dele
			Vec3 ponto = caca.ultimaPosicao() != null ? caca.ultimaPosicao() : alvo.position();
			if (dist <= ALCANCE_DO_GOLPE) {
				this.golpear(alvo, t, r, false);
			}
			if (this.c.getNavigation().isDone() || t >= this.trocaDePonto) {
				Vec3 destino = ponto;
				if (this.c.position().distanceToSqr(ponto) < 4.0) {
					destino = ponto.add((r.nextDouble() - 0.5) * 12.0, 0.0, (r.nextDouble() - 0.5) * 12.0);
				}
				this.c.getNavigation().moveTo(destino.x, destino.y, destino.z, caca.modificadorDaCaca());
				this.trocaDePonto = t + 40 + r.nextInt(40);
			}
			return;
		}
		ServerPlayer sp = jogador instanceof ServerPlayer s ? s : null;
		boolean nofacho = jogador != null && Percepcao.noFacho(jogador, this.c);
		if (nofacho && caca.podeRecuar() && !this.forcado) {
			this.comecarRecuo(alvo, caca, r);
			return;
		}
		JeitoDaCaca jeito = caca.jeito();
		boolean vista = sp != null && Visao.viu(sp, this.c);
		if (jeito == JeitoDaCaca.QUE_ESPREITA && vista && dist > ESPREITA_DE && !this.forcado) {
			// a que espreita: vista, sai da vista e volta por outro lado
			this.mudar(Passo.RECUAR, RECUO_MIN + r.nextInt(RECUO_MAX - RECUO_MIN + 1));
			this.fugirDe(alvo.position(), caca.modificadorDaCaca());
			return;
		}
		if (jogador != null && Percepcao.temLuzNaMao(jogador) && Percepcao.anguloNoChao(jogador, this.c.position()) < Percepcao.FACHO_GRAUS
				&& dist <= ENCARA_ATE && !this.forcado) {
			// ele a encara com a luz: o flanco, sem entrar no facho
			this.mudar(Passo.FLANQUEAR, FLANCO_TETO);
			return;
		}
		if (jeito == JeitoDaCaca.PACIENTE && vista && dist < PACIENTE_PERTO && !this.forcado) {
			// a paciente: vista, fica longe
			if (this.c.getNavigation().isDone()) {
				this.fugirDe(alvo.position(), caca.modificadorDaCaca());
			}
			return;
		}
		boolean linhaLivre = Percepcao.linhaLivre(this.c, this.c.getEyePosition(), alvo.getEyePosition());
		boolean foge = caca.alvoFoge();
		if (dist <= ALCANCE_DO_GOLPE) {
			if (!foge) {
				this.c.caca().pararANavegacao();
				this.golpear(alvo, t, r, false);
				return;
			}
			if (this.golpear(alvo, t, r, false)) {
				// quem foge e foi alcançado: ela solta a presa ferida
				this.soltar(caca, r);
				return;
			}
		}
		if (foge) {
			// quem foge: o aviso andando, de mais perto (o bote o alcança), e a caça não para
			if (linhaLivre && dist <= BOTE_EM_QUEM_FOGE) {
				this.comecarAviso(r, true);
				return;
			}
		} else if (linhaLivre && (this.forcado ? dist <= BOTE_ATE + 2.0 : dist >= BOTE_DE && dist <= BOTE_ATE)) {
			this.comecarAviso(r, false);
			return;
		}
		if (this.c.getNavigation().isDone() || t >= this.trocaDePonto) {
			this.c.getNavigation().moveTo(alvo, caca.modificadorDaCaca());
			this.trocaDePonto = t + 10;
		}
	}

	private void flanquear(LivingEntity alvo, Player jogador, double dist, Caca caca, RandomSource r, long t) {
		if (jogador == null) {
			this.mudar(Passo.APROXIMAR, 0);
			return;
		}
		if (Percepcao.noFacho(jogador, this.c) && caca.podeRecuar() && !caca.presencaEstourou()) {
			this.comecarRecuo(alvo, caca, r);
			return;
		}
		double angulo = Percepcao.anguloNoChao(jogador, this.c.position());
		if (angulo >= NAS_COSTAS && dist <= BOTE_ATE + 1.0) {
			this.comecarAviso(r, caca.alvoFoge());
			return;
		}
		if (t >= this.ate) {
			this.mudar(Passo.APROXIMAR, 0);
			return;
		}
		if (this.c.getNavigation().isDone() || t >= this.trocaDePonto) {
			// pelo lado em que ela já está: na frente, o ponto do lado a 100° e a 9 blocos (o caminho até lá fica fora do cone e do alcance
			// do facho); do lado ou atrás, o ponto das costas a 115° e a 4 a 6 blocos
			double lado = this.ladoDoFlanco(jogador, r);
			boolean naFrente = angulo < FLANCO_LADO_DESDE;
			double giro = Math.toRadians(jogador.getYHeadRot() + lado * (naFrente ? NAS_COSTAS : NAS_COSTAS + 15.0));
			double raio = naFrente ? FLANCO_RAIO_DE_FORA : FLANCO_RAIO + (r.nextDouble() - 0.5) * 2.0;
			Vec3 ponto = alvo.position().add(-Math.sin(giro) * raio, 0.0, Math.cos(giro) * raio);
			this.c.getNavigation().moveTo(ponto.x, ponto.y, ponto.z, caca.modificadorDaCaca());
			this.trocaDePonto = t + 8;
		}
	}

	/** De que lado do olhar dele ela está (+1 à direita do giro, −1 à esquerda); bem na frente ou atrás, o lado guardado ou um ao acaso. */
	private double ladoDoFlanco(Player jogador, RandomSource r) {
		double dx = this.c.getX() - jogador.getX();
		double dz = this.c.getZ() - jogador.getZ();
		double para = Math.toDegrees(Math.atan2(-dx, dz));
		double diferenca = ((para - jogador.getYHeadRot()) % 360.0 + 540.0) % 360.0 - 180.0;
		if (Math.abs(diferenca) > 10.0) {
			this.lado = diferenca > 0 ? 1.0 : -1.0;
		} else if (this.lado == 0.0) {
			this.lado = r.nextBoolean() ? 1.0 : -1.0;
		}
		return this.lado;
	}

	private void comecarRecuo(LivingEntity alvo, Caca caca, RandomSource r) {
		if (alvo instanceof ServerPlayer sp) {
			// a conquista que ensina o facho (a V5: "A luz", o 1º recuo)
			ConquistasDaNoite.recuouDoFacho(sp);
		}
		int tiques = RECUO_MIN + r.nextInt(RECUO_MAX - RECUO_MIN + 1);
		caca.recuar(tiques, RECUO_INTERVALO_MIN + r.nextInt(RECUO_INTERVALO_MAX - RECUO_INTERVALO_MIN + 1));
		this.mudar(Passo.RECUAR, tiques);
		this.fugirDe(alvo.position(), caca.modificadorDaCaca());
	}

	private void comecarAviso(RandomSource r, boolean andando) {
		this.avisoAndando = andando;
		if (!andando) {
			this.c.caca().pararANavegacao();
		}
		this.mudar(Passo.AVISO, AVISO_MIN + r.nextInt(AVISO_MAX - AVISO_MIN + 1));
		this.c.caca().marcarAviso();
		this.c.emitir(EventosDaCriatura.GIRO);
	}

	private void comecarBote(Caca caca, RandomSource r) {
		caca.setEmBote(true);
		caca.zerarPresenca();
		this.mudar(Passo.BOTE, BOTE_MIN + r.nextInt(BOTE_MAX - BOTE_MIN + 1));
		this.c.emitir(EventosDaCriatura.BOTE);
	}

	private void recobrar(Caca caca, RandomSource r) {
		caca.setEmBote(false);
		if (caca.alvoFoge()) {
			// quem foge: nada de recobrar parado (ela perderia a distância que o bote ganhou)
			this.botesSeguidos = 0;
			this.mudar(Passo.APROXIMAR, 0);
			return;
		}
		this.c.caca().pararANavegacao();
		this.mudar(Passo.RECOBRAR, RECOBRAR_MIN + r.nextInt(RECOBRAR_MAX - RECOBRAR_MIN + 1));
	}

	/** Anda para longe do ponto (o recuo, a que espreita, a paciente). */
	private void fugirDe(Vec3 de, double modificador) {
		Vec3 longe = DefaultRandomPos.getPosAway(this.c, PACIENTE_LONGE, 7, de);
		if (longe != null) {
			this.c.getNavigation().moveTo(longe.x, longe.y, longe.z, modificador);
		}
	}

	/**
	 * O golpe, se o intervalo deixa (o do bote não espera). Devolve se o golpe saiu (o encostar: com o escudo, a armadura ou o golpe virtual da
	 * medida, o dano pode não entrar, mas ela alcançou).
	 */
	private boolean golpear(LivingEntity alvo, long t, RandomSource r, boolean doBote) {
		if (!doBote && t < this.proximoGolpe) {
			return false;
		}
		this.c.swing(InteractionHand.MAIN_HAND);
		this.c.doHurtTarget(alvo);
		this.proximoGolpe = t + GOLPE_MIN + r.nextInt(GOLPE_MAX - GOLPE_MIN + 1);
		return true;
	}

	/** Solta a presa ferida que foge: parada de 1 a 2 s (o recobrar mais longo), e depois a caça de novo. */
	private void soltar(Caca caca, RandomSource r) {
		caca.setEmBote(false);
		this.botesSeguidos = 0;
		this.c.caca().pararANavegacao();
		this.mudar(Passo.RECOBRAR, SOLTAR_MIN + r.nextInt(SOLTAR_MAX - SOLTAR_MIN + 1));
	}
}
