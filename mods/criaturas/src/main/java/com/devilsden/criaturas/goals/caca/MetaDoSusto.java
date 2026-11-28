package com.devilsden.criaturas.goals.caca;

import java.util.EnumSet;
import java.util.Locale;
import java.util.UUID;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.EventosDaCriatura;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.entidade.Visao;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Marcas;
import com.devilsden.criaturas.noite.ContextoDaNoite;
import com.devilsden.criaturas.noite.DanoDaCriatura;
import com.devilsden.criaturas.noite.DiretorDaNoite;
import com.devilsden.criaturas.noite.ModoDeMedida;
import com.devilsden.criaturas.noite.ParametrosDoSusto;
import com.devilsden.criaturas.noite.RegraDoSusto;
import com.devilsden.criaturas.percepcao.Percepcao;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/**
 * O SUSTO QUE MATA NO ESCURO (a J3 da jogabilidade, 26/11/2026; a família Cr-caca). O pedido do dono, de 22/11/2026: "Caso o cara fique no
 * escuro ou andando durante a noite sem iluminação nenhuma e tiver uma criatura por perto, ela nem ataque ele. Ela deu um jump scare, ou
 * seja, assusta o jogador, e aí ele morra" ({@code docs/design/04-ajustes-da-alpha.md}); a decisão dele: "desde a 1ª noite". O pedido da
 * frente: {@code docs/design/estudos/alpha-jogavel/ajustes-22-11/pedidos/J3.md}; o escopo, a seção G3.
 * <p>
 * <b>A regra em uma linha:</b> na caçada, se o jogador está sem iluminação nenhuma ({@link Percepcao#semLuz(LivingEntity)}) e a criatura que o
 * caça chega perto (o alcance de hoje do aviso e do bote), ela não faz o aviso, o bote nem o golpe da investida: faz o susto, e ele morre.
 * <p>
 * <b>Onde abre</b> ({@link #abre}): onde a investida abriria o aviso ou daria o golpe ({@code MetaDaInvestida.aproximar}): vendo-o, de 3 a 7
 * blocos (encostada também: a investida golpearia), até 5 contra quem foge, com a linha do golpe (a parede, a porta fechada e o vidro a
 * cortam), fora da fogueira acesa; a que espreita, vista a mais de 6 blocos, e a paciente, vista a menos de 10, não abrem (o jeito delas,
 * como na investida, salvo a presença estourada). E só com o escuro, com a permissão do diretor ({@link ContextoDaNoite#podeAssustar}: as
 * encenadas nunca; o ensino sim) e com a regra de jogo {@code sustoNoEscuro} ligada. A revisão (28/11/2026): o alcance tem a folga
 * {@link ParametrosDoSusto#FOLGA_DO_ABRIR} (o susto abre antes de a investida, que tica a cada tique, chegar ao aviso num tique ímpar), e o
 * "vendo-o" vale pela percepção guardada ou pela de agora.
 * <p>
 * <b>Os passos</b> (os números no {@link ParametrosDoSusto}; a cena pela semente no {@link CenaDoSusto}):
 * <ol>
 * <li><b>O AVISO</b> (12 a 20 tiques): ela para (ou anda atrás de quem foge, na velocidade da caça), e a respiração dela soa no ouvido dele (o
 * pacote só à vítima); o vento morre de vez (o Medo 1,0, pelo diretor). Quem acende a luz, entra na luz, corta a linha (fecha a porta) ou a
 * atordoa nesse tempo escapa, e a investida volta.</li>
 * <li><b>O BOTE AO ROSTO</b>: a 7,0 a 7,5 blocos/s (a do genoma) em linha reta, sem teleporte, até ~1,2 bloco dele (× a escala dela acima de
 * 1: a gigante para mais longe; a 6ª rodada) (a FRENTE: o ponto
 * diante do rosto dele; os outros lados: direto a ele). PROPOSTA do agente: a luz ainda salva no bote. Sem chegar ao rosto nem ao alcance do
 * golpe no teto do bote, o RECOBRAR.</li>
 * <li><b>O SUSTO</b> (8 a 14 tiques): o evento 108 e a marca {@code DE_PE} (só se cabe de pé ali; DE BAIXO, na metade), de frente, no rosto
 * dele; a cena vai só à vítima. Daqui só o fogo nela salva: o fogo a faz fugir (a fase muda e a meta para); a pancada fere e não a atordoa
 * (o {@code Caca.noSusto}), o abrigo não a interrompe ({@link #isInterruptable}) e o alvo fica nele.</li>
 * <li><b>A MORTE</b>: o tipo de dano {@code devilsden_criaturas:susto} ({@link DanoDaCriatura#SUSTO}), com ela como a fonte (a graça, pelo
 * caminho de hoje: o {@code MorteNaNoite} e o {@code DiretorDaNoite.morteDeNoite}). Sem a morte (o totem; o modo de medida, que conta a
 * morte virtual), o RECOBRAR.</li>
 * <li><b>O RECOBRAR</b> (10 a 20 tiques; a revisão independente, 28/11/2026): depois do bote que não chegou e do susto que não matou, o FIM
 * vai à vítima e ela só segue, na velocidade da caça, sem evento, sem aviso e sem golpe (a meta segura o andar e o olhar: a investida não
 * entra). A luz, a linha cortada, a fogueira e a fase ainda param a meta (a investida volta); no fim dele, a meta acaba sem outro recobrar, e
 * o susto reabre no mesmo tique do {@code GoalSelector} se as condições batem (ela vem antes da investida na lista).</li>
 * </ol>
 * Fica na prioridade 3 do {@link MetasDaCaca} (acima da investida, 4; abaixo do abrigo, 1 e 2): à parte da investida, que já passou por muitos
 * consertos. A trava da vida dos golpes do ensino (o {@code ContextoDaNoite.golpe}) não vale aqui: o susto não é golpe. O log: a linha
 * {@code [noite] susto} (a luz, as mãos, a distância, o lado, os tempos) e {@code [noite] susto_escapou} (o porquê).
 */
public final class MetaDoSusto extends Goal {
	/** Os passos do susto. */
	public enum Passo {
		AVISO, BOTE, SUSTO, RECOBRAR
	}

	private final CriaturaDoVirus c;
	private Passo passo = Passo.AVISO;
	/** O tique em que o passo de agora acaba. */
	private long ate;
	/** O tique do começo do susto. */
	private long sustoDesde;
	/** Nenhum susto novo dela antes deste tique (o recobrar). */
	private long livreEm = Long.MIN_VALUE;
	@Nullable
	private ServerPlayer vitima;
	@Nullable
	private CenaDoSusto cena;
	private boolean avisoAndando;
	private long trocaDePonto;
	private boolean dePe;
	private boolean acabou;
	@Nullable
	private String porqueParou;

	public MetaDoSusto(CriaturaDoVirus criatura) {
		this.c = criatura;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	// ---------------------------------------------------------------- abrir

	@Override
	public boolean canUse() {
		if (this.c.level().getGameTime() < this.livreEm) {
			return false;
		}
		ServerPlayer j = this.vitimaPossivel();
		return j != null && this.abre(j);
	}

	/** O alvo de agora, se é um jogador que o susto pode pegar: vivo, no mesmo mundo, em sobrevivência, fora da graça; com a regra e a permissão. */
	@Nullable
	private ServerPlayer vitimaPossivel() {
		if (!(this.c.level() instanceof ServerLevel level) || this.c.fase() != Fase.CACA || !this.c.caca().livre()) {
			return null;
		}
		LivingEntity alvo = this.c.getTarget();
		if (!(alvo instanceof ServerPlayer j) || !alvo.isAlive() || alvo.level() != level || !Percepcao.alvoValido(j)) {
			return null;
		}
		if (!RegraDoSusto.ligado(level) || !ContextoDaNoite.podeAssustar(this.c) || DiretorDaNoite.emGraca(level, j.getUUID())) {
			// a graça: quem ela já pegou nesta noite não é escolhido como alvo (o Caca.acharQuemVe); aqui, a mesma regra pelo alvo posto
			return null;
		}
		return j;
	}

	/**
	 * Abre o susto? Onde a investida abriria o aviso ou daria o golpe ({@code MetaDaInvestida.aproximar}), no escuro: vendo-o; de 3 a 7 blocos
	 * (e encostada), até 5 contra quem foge; os jeitos da que espreita e da paciente como na investida (salvo a presença estourada); a linha do
	 * golpe; fora da fogueira acesa.
	 */
	boolean abre(ServerPlayer j) {
		Caca caca = this.c.caca();
		// vendo-o: o que a percepção guardou OU o que ela vê agora (a percepção roda a cada 4 tiques, depois das metas; a investida lê o
		// guardado no tique seguinte, que pode ser ímpar, e avisaria antes de o susto abrir)
		if (!Percepcao.semLuz(j) || !(caca.alvoVisto() || Percepcao.ve(this.c, j))) {
			return false;
		}
		double dist = this.c.distanceTo(j);
		double ate = caca.alvoFoge() ? MetaDaInvestida.BOTE_EM_QUEM_FOGE
				: MetaDaInvestida.BOTE_ATE + (caca.presencaEstourou() ? ParametrosDoSusto.FORCADO_A_MAIS : 0.0);
		if (dist > ate + ParametrosDoSusto.FOLGA_DO_ABRIR) {
			return false;
		}
		if (!caca.presencaEstourou()) {
			JeitoDaCaca jeito = caca.jeito();
			boolean vista = Visao.viu(j, this.c);
			if (jeito == JeitoDaCaca.QUE_ESPREITA && vista && dist > MetaDaInvestida.ESPREITA_DE) {
				return false;
			}
			if (jeito == JeitoDaCaca.PACIENTE && vista && dist < MetaDaInvestida.PACIENTE_PERTO) {
				return false;
			}
		}
		return Percepcao.linhaDoGolpe(this.c, j) && !caca.fogueiraSegura(j) && !caca.noRaioDaFogueira(this.c.position());
	}

	// ---------------------------------------------------------------- seguir

	@Override
	public boolean canContinueToUse() {
		this.porqueParou = this.porqueParar();
		return this.porqueParou == null;
	}

	/** O porquê de parar agora (null: segue). */
	@Nullable
	private String porqueParar() {
		ServerPlayer j = this.vitima;
		if (this.acabou) {
			return "acabou";
		}
		if (j == null || !j.isAlive() || j.isRemoved() || j.level() != this.c.level() || !Percepcao.alvoValido(j)) {
			return "o alvo saiu";
		}
		Fase f = this.c.fase();
		if (this.passo == Passo.SUSTO) {
			// daqui só o fogo nela salva (o pedido, 5.3): param a fuga do fogo, o enterrar (o sol, o diretor) e o sumir. A pancada não a
			// atordoa (o Caca.noSusto), o abrigo não a interrompe (o isInterruptable) e o alvo fica nele (o tick); a regra desligada (o admin)
			// também para
			if (f == Fase.FUGINDO || f == Fase.ENTERRANDO || f == Fase.SUMIDA || f.parada()) {
				return "ela saiu da caça (" + f + ")";
			}
			if (!(this.c.level() instanceof ServerLevel level) || !RegraDoSusto.ligado(level)) {
				return "a regra desligada";
			}
			return null;
		}
		if (this.c.getTarget() != j) {
			return "o alvo saiu";
		}
		if (f != Fase.CACA) {
			// o atordoar, o fogo (a fraqueza: grita, foge e se enterra), o sol, o enterrar do diretor
			return "ela saiu da caça (" + f + ")";
		}
		if (!this.c.caca().livre() || !(this.c.level() instanceof ServerLevel level) || !RegraDoSusto.ligado(level)) {
			return "a regra ou o diretor";
		}
		if (!Percepcao.semLuz(j)) {
			return "a luz";
		}
		if (!Percepcao.linhaDoGolpe(this.c, j)) {
			return "a linha do golpe cortada";
		}
		if (this.c.caca().fogueiraSegura(j) || this.c.caca().noRaioDaFogueira(this.c.position())) {
			return "a fogueira";
		}
		return null;
	}

	/** No susto, nada a interrompe (nem o abrigo, nas prioridades 1 e 2): daqui só o fogo nela salva. Nos outros passos, como toda meta. */
	@Override
	public boolean isInterruptable() {
		return this.passo != Passo.SUSTO;
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void start() {
		ServerPlayer j = this.vitimaPossivel();
		this.vitima = j;
		this.acabou = false;
		this.porqueParou = null;
		this.dePe = false;
		if (j == null) {
			this.acabou = true;
			return;
		}
		long t = this.agora();
		UUID u = j.getUUID();
		Genoma g = this.c.genoma();
		this.cena = CenaDoSusto.de(CenaDoSusto.semente(this.c.getSemente(), t, u.getMostSignificantBits(), u.getLeastSignificantBits()),
				g.escalador());
		Caca caca = this.c.caca();
		this.avisoAndando = caca.alvoFoge();
		caca.setEmBote(false);
		caca.setNoSusto(false);
		caca.pararANavegacao();
		this.passo = Passo.AVISO;
		this.ate = t + this.cena.aviso();
		this.trocaDePonto = t;
		RedeDoSusto.aviso(j, this.c, this.cena);
		DiretorDaNoite.silencioDoSusto(j, this.cena.aviso() + ParametrosDoSusto.BOTE_TETO + this.cena.susto() + ParametrosDoSusto.SEM_MORTE);
		DiretorDaNoite.doSusto(j, "susto_aviso", this.c.distanceTo(j), String.format(Locale.ROOT,
				"o aviso do susto (%d tiques%s): a respiração no ouvido; o lado pedido %s; a semente %d", this.cena.aviso(),
				this.avisoAndando ? ", andando: ele foge" : "", this.cena.lado(), this.c.getSemente()));
	}

	@Override
	public void stop() {
		ServerPlayer j = this.vitima;
		Caca caca = this.c.caca();
		caca.setEmBote(false);
		caca.setNoSusto(false);
		caca.pararANavegacao();
		if (this.dePe) {
			this.c.setDePe(false);
			this.dePe = false;
		}
		// sem o porquê, outra meta a interrompeu (o abrigo, nas prioridades 1 e 2): a cena também se desfaz
		String porque = this.porqueParou == null ? "outra meta a interrompeu" : this.porqueParou;
		if (this.passo == Passo.RECOBRAR) {
			// o recobrar já mandou o FIM e marcou o livreEm (o fim dele): no fim, nada de outro recobrar, e o susto reabre no mesmo tique se as
			// condições batem; parado antes (a luz, a linha, a fogueira, a fase, o abrigo), a investida volta
			if (j != null && !"acabou".equals(porque)) {
				DiretorDaNoite.doSusto(j, "susto_escapou", this.c.distanceTo(j), String.format(Locale.ROOT,
						"no recobrar: %s; a investida volta; a luz de bloco nos olhos %d, %s", porque, Percepcao.luzDeBlocoNosOlhos(j), maos(j)));
			}
		} else {
			this.livreEm = this.agora() + ParametrosDoSusto.RECOBRAR_MIN
					+ this.c.getRandom().nextInt(ParametrosDoSusto.RECOBRAR_MAX - ParametrosDoSusto.RECOBRAR_MIN + 1);
			if (j != null && this.cena != null && !"acabou".equals(porque)) {
				// ela não matou: a cena (ou a respiração) se desfaz no cliente da vítima
				RedeDoSusto.fim(j, this.c, this.cena);
				DiretorDaNoite.doSusto(j, "susto_escapou", this.c.distanceTo(j), String.format(Locale.ROOT, "no %s: %s; a luz de bloco nos olhos %d, %s",
						this.passo.name().toLowerCase(Locale.ROOT), porque, Percepcao.luzDeBlocoNosOlhos(j), maos(j)));
			}
		}
		this.vitima = null;
		this.passo = Passo.AVISO;
		this.porqueParou = null;
	}

	// ---------------------------------------------------------------- o tique

	@Override
	public void tick() {
		ServerPlayer j = this.vitima;
		CenaDoSusto x = this.cena;
		if (j == null || x == null || this.acabou) {
			return;
		}
		Caca caca = this.c.caca();
		long t = this.agora();
		switch (this.passo) {
			case AVISO -> {
				this.c.getLookControl().setLookAt(j, 30.0F, 30.0F);
				if (this.avisoAndando) {
					// quem foge: o aviso andando, atrás dele, na velocidade da caça (como a investida)
					if (t >= this.trocaDePonto) {
						this.c.getNavigation().moveTo(j, caca.modificadorDaCaca());
						this.trocaDePonto = t + 4;
					}
				} else {
					caca.pararANavegacao();
				}
				if (t >= this.ate) {
					this.passo = Passo.BOTE;
					this.ate = t + ParametrosDoSusto.BOTE_TETO;
					caca.zerarPresenca();
				}
			}
			case BOTE -> {
				this.c.getLookControl().setLookAt(j, 30.0F, 30.0F);
				// o bote em linha reta, sem nada da navegação por baixo, A CADA TIQUE (a lição do 11º expresso na investida: a sonda do abrigo
				// guarda o destino na navegação, e o tick dela reapontava o controle na velocidade da caça)
				caca.pararANavegacao();
				double h = this.horizontal(j);
				if (h <= this.rosto()) {
					this.comecarSusto(j, x, t);
					return;
				}
				if (t >= this.ate) {
					if (this.c.distanceTo(j) <= ParametrosDoSusto.ALCANCE && Percepcao.linhaDoGolpe(this.c, j)) {
						this.comecarSusto(j, x, t);
					} else {
						this.recobrar(j, x, t, "no bote: o bote não chegou ao rosto");
					}
					return;
				}
				Vec3 p = this.pontoDoRosto(j, x);
				this.c.getMoveControl().setWantedPosition(p.x, p.y, p.z, caca.modificador(caca.numeros().bote()));
			}
			case SUSTO -> {
				if (this.c.getTarget() != j) {
					// o alvo fica nele até o fim (a percepção do grupo não o troca no susto)
					this.c.setTarget(j);
				}
				// de frente, no rosto dele; se ele andou, ela volta ao rosto na velocidade do bote
				this.c.getLookControl().setLookAt(j.getX(), j.getEyeY(), j.getZ(), 90.0F, 90.0F);
				float giro = (float) (Mth.atan2(j.getZ() - this.c.getZ(), j.getX() - this.c.getX()) * Mth.RAD_TO_DEG) - 90.0F;
				this.c.setYRot(giro);
				this.c.setYBodyRot(giro);
				this.c.setYHeadRot(giro);
				caca.pararANavegacao();
				if (this.horizontal(j) > this.folga()) {
					Vec3 p = this.pontoDoRosto(j, x);
					this.c.getMoveControl().setWantedPosition(p.x, p.y, p.z, caca.modificador(caca.numeros().bote()));
				} else {
					this.c.setDeltaMovement(this.c.getDeltaMovement().multiply(0.0, 1.0, 0.0));
				}
				if (!this.dePe && t >= this.sustoDesde + x.dePeDesde()) {
					this.ficarDePe();
				}
				if (t >= this.ate) {
					this.matar(j, x, t);
				}
			}
			case RECOBRAR -> {
				// ela só segue, na velocidade da caça: sem evento, sem aviso e sem golpe (a meta segura o andar e o olhar: a investida não entra)
				this.c.getLookControl().setLookAt(j, 30.0F, 30.0F);
				if (this.horizontal(j) > this.folga()) {
					if (t >= this.trocaDePonto) {
						this.c.getNavigation().moveTo(j, caca.modificadorDaCaca());
						this.trocaDePonto = t + 4;
					}
				} else {
					caca.pararANavegacao();
				}
				if (t >= this.ate) {
					// o fim: a meta acaba (o stop não marca outro recobrar) e o susto reabre no mesmo tique do GoalSelector, se as condições batem
					this.porqueParou = "acabou";
					this.acabou = true;
				}
			}
		}
	}

	/**
	 * O RECOBRAR (o bote que não chegou, o susto que não matou): o FIM à vítima (a cena ou a respiração se desfaz) e, até o {@code livreEm},
	 * ela só segue (o passo RECOBRAR do {@link #tick}).
	 */
	private void recobrar(ServerPlayer j, CenaDoSusto x, long t, String onde) {
		Caca caca = this.c.caca();
		caca.setNoSusto(false);
		caca.pararANavegacao();
		if (this.dePe) {
			this.c.setDePe(false);
			this.dePe = false;
		}
		int tiques = ParametrosDoSusto.RECOBRAR_MIN + this.c.getRandom().nextInt(ParametrosDoSusto.RECOBRAR_MAX - ParametrosDoSusto.RECOBRAR_MIN + 1);
		this.passo = Passo.RECOBRAR;
		this.ate = t + tiques;
		this.livreEm = this.ate;
		this.trocaDePonto = t;
		RedeDoSusto.fim(j, this.c, x);
		DiretorDaNoite.doSusto(j, "susto_escapou", this.c.distanceTo(j), String.format(Locale.ROOT,
				"%s; o recobrar de %d tiques (ela só segue: sem aviso, sem bote, sem golpe) e o susto pode voltar", onde, tiques));
	}

	/** O começo do susto: o evento 108, a marca de pé (se cabe), a cena à vítima e o log. */
	private void comecarSusto(ServerPlayer j, CenaDoSusto pedida, long t) {
		CenaDoSusto x = pedida.comLado(CenaDoSusto.ladoNoMundo(pedida.lado(), Percepcao.anguloNoChao(j, this.c.position())));
		this.cena = x;
		this.passo = Passo.SUSTO;
		this.sustoDesde = t;
		this.ate = t + x.susto();
		this.c.caca().pararANavegacao();
		this.c.caca().setNoSusto(true);
		this.c.setDeltaMovement(this.c.getDeltaMovement().multiply(0.0, 1.0, 0.0));
		if (x.dePeDesde() <= 0) {
			this.ficarDePe();
		}
		this.c.emitir(EventosDaCriatura.SUSTO);
		RedeDoSusto.cena(j, this.c, x);
		DiretorDaNoite.doSusto(j, "susto", this.c.distanceTo(j), String.format(Locale.ROOT,
				"o susto: o lado %s, %d tiques, de pé %s; a luz de bloco nos olhos %d, %s; a semente da criatura %d, a da cena %d",
				x.lado(), x.susto(), this.dePe ? "já" : x.dePeDesde() > 0 ? "na metade" : "sem espaço", Percepcao.luzDeBlocoNosOlhos(j), maos(j),
				this.c.getSemente(), x.semente()));
	}

	/**
	 * A morte: o tipo de dano do susto, com ela como a fonte (a graça). O dano é a vida cheia, a absorção e mais um pouco (finito). Sem a morte
	 * de verdade (o totem; o modo de medida, que conta a morte virtual como "o susto"), o RECOBRAR: o FIM desfaz a cena no cliente.
	 */
	private void matar(ServerPlayer j, CenaDoSusto x, long t) {
		this.acabou = true;
		this.porqueParou = "acabou";
		this.c.caca().setNoSusto(false);
		DamageSource fonte = this.c.damageSources().source(DanoDaCriatura.SUSTO, this.c);
		float dano = j.getMaxHealth() + j.getAbsorptionAmount() + ParametrosDoSusto.DANO_A_MAIS;
		double dist = this.c.distanceTo(j);
		boolean medida = ModoDeMedida.ligado();
		boolean feriu = j.hurt(fonte, dano);
		boolean morto = j.isDeadOrDying();
		DiretorDaNoite.doSusto(j, "susto_morte", dist, String.format(Locale.ROOT, "%s (o dano %.1f, %s)", morto ? "ele morreu de medo no escuro"
				: medida ? "a morte virtual (o modo de medida): ele fica no lugar" : "ele não morreu (o totem, ou outra proteção)", dano,
				feriu ? "feriu" : "não feriu"));
		if (!morto && j.isAlive() && !j.isRemoved()) {
			this.acabou = false;
			this.porqueParou = null;
			this.recobrar(j, x, t, medida ? "no susto: a morte virtual" : "no susto: ele não morreu");
		}
	}

	/** Fica de pé, se a caixa de pé cabe ali (o vão de 1 bloco e o teto baixo: ela segue rastejando, e a cena vale igual). */
	private void ficarDePe() {
		if (Marcas.tem(this.c.marcas(), Marcas.DE_PE)) {
			this.dePe = true;
			return;
		}
		Genoma g = this.c.genoma();
		AABB caixa = EntityDimensions.scalable(g.largura(), g.altura(true)).makeBoundingBox(this.c.position());
		if (this.c.level().noCollision(this.c, caixa)) {
			this.c.setDePe(true);
			this.dePe = true;
		}
	}

	/** O ponto do bote: na FRENTE (e no DO ALTO), diante do rosto dele (o olhar, no chão); nos outros, ele mesmo (ela para a ~1,2 bloco). */
	private Vec3 pontoDoRosto(ServerPlayer j, CenaDoSusto x) {
		if (!x.naFrente()) {
			return j.position();
		}
		double giro = Math.toRadians(j.getYHeadRot());
		double rosto = this.rosto();
		return j.position().add(-Math.sin(giro) * rosto, 0.0, Math.cos(giro) * rosto);
	}

	/**
	 * O rosto: até onde o bote a leva (de centro a centro, no chão), × a escala dela acima de 1. A 6ª rodada (28/11/2026): a gigante de cabeça
	 * pendurada (a escala 1,344), parada a 1,2 bloco, punha o olho dele dentro dela (a câmera via os planos de dentro); a de escala até 1 fica
	 * onde a cena foi aprovada (a 5ª rodada).
	 */
	private double rosto() {
		return ParametrosDoSusto.ROSTO * Math.max(1.0, this.c.genoma().escala());
	}

	/** A folga do rosto no susto e no recobrar, na mesma conta da escala. */
	private double folga() {
		return ParametrosDoSusto.ROSTO_FOLGA * Math.max(1.0, this.c.genoma().escala());
	}

	/** A distância no chão, de centro a centro. */
	private double horizontal(ServerPlayer j) {
		double dx = j.getX() - this.c.getX();
		double dz = j.getZ() - this.c.getZ();
		return Math.sqrt(dx * dx + dz * dz);
	}

	private long agora() {
		return this.c.level().getGameTime();
	}

	/** O passo de agora (o {@code /dd} e os testes). */
	public Passo passo() {
		return this.passo;
	}

	/** O que ele tem em cada mão e a emissão (o log). */
	static String maos(LivingEntity j) {
		return "a mão " + item(j.getMainHandItem()) + ", a outra " + item(j.getOffhandItem());
	}

	private static String item(ItemStack s) {
		return s.isEmpty() ? "vazia" : BuiltInRegistries.ITEM.getKey(s.getItem()) + " (luz " + Percepcao.emissao(s) + ")";
	}
}
